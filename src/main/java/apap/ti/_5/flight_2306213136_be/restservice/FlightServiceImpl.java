package apap.ti._5.flight_2306213136_be.restservice;

import apap.ti._5.flight_2306213136_be.dto.airline.ReadAirlineDTO;
import apap.ti._5.flight_2306213136_be.dto.flight.CreateClassFlightDTO;
import apap.ti._5.flight_2306213136_be.dto.flight.CreateFlightRequestDTO;
import apap.ti._5.flight_2306213136_be.dto.flight.ReadClassFlightDTO;
import apap.ti._5.flight_2306213136_be.dto.flight.ReadFlightDTO;
import apap.ti._5.flight_2306213136_be.dto.flight.UpdateFlightRequestDTO;
import apap.ti._5.flight_2306213136_be.model.*;
import apap.ti._5.flight_2306213136_be.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class FlightServiceImpl implements FlightService {

    private final FlightRepository flightRepository;
    private final AirlineRepository airlineRepository;
    private final AirplaneRepository airplaneRepository;
    private final BookingRepository bookingRepository;
    private final SeatRepository seatRepository;
    private final ClassFlightRepository classFlightRepository;

    public FlightServiceImpl(
        FlightRepository flightRepository,
        AirlineRepository airlineRepository,
        AirplaneRepository airplaneRepository,
        BookingRepository bookingRepository,
        SeatRepository seatRepository,
        ClassFlightRepository classFlightRepository
    ) {
        this.flightRepository = flightRepository;
        this.airlineRepository = airlineRepository;
        this.airplaneRepository = airplaneRepository;
        this.bookingRepository = bookingRepository;
        this.seatRepository = seatRepository;
        this.classFlightRepository = classFlightRepository;
    }

    @Override
    public List<ReadFlightDTO> getAllFlights(String origin, String destination, String airlineId, Integer status, Boolean includeInactive) {
        List<Flight> flights = flightRepository.findAll();

        return flights.stream()
                .filter(flight -> includeInactive == null || !includeInactive ? !flight.getIsDeleted() : true)
                .filter(flight -> origin == null || origin.isEmpty() || flight.getOriginAirportCode().equalsIgnoreCase(origin))
                .filter(flight -> destination == null || destination.isEmpty() || flight.getDestinationAirportCode().equalsIgnoreCase(destination))
                .filter(flight -> airlineId == null || airlineId.isEmpty() || flight.getAirline().getId().equalsIgnoreCase(airlineId))
                .filter(flight -> status == null || flight.getStatus().equals(status))
                .map(this::convertToDTO)
                .sorted((f1, f2) -> f1.getDepartureTime().compareTo(f2.getDepartureTime()))
                .collect(Collectors.toList());
    }

    @Override
    public ReadFlightDTO getFlightById(String id) {
        Flight flight = flightRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Flight not found"));
        return convertToDTO(flight);
    }

    @Override
    @Transactional
    public ReadFlightDTO createFlight(CreateFlightRequestDTO dto) {
        // Validations
        validateFlightRequest(dto.getAirlineId(), dto.getAirplaneId(), dto.getOriginAirportCode(),
                dto.getDestinationAirportCode(), dto.getDepartureTime(), dto.getArrivalTime());

        // Get airline and airplane
        Airline airline = airlineRepository.findById(dto.getAirlineId())
                .orElseThrow(() -> new RuntimeException("Airline not found"));
        Airplane airplane = airplaneRepository.findById(dto.getAirplaneId())
                .orElseThrow(() -> new RuntimeException("Airplane not found"));

        // Validate airplane capacity
        int totalClassCapacity = dto.getClasses().stream()
                .mapToInt(CreateClassFlightDTO::getSeatCapacity)
                .sum();
        if (totalClassCapacity > airplane.getSeatCapacity()) {
            throw new RuntimeException("Total class capacity (" + totalClassCapacity +
                    ") exceeds airplane capacity (" + airplane.getSeatCapacity() + ")");
        }

        // Check airplane availability (no overlapping flights)
        checkAirplaneAvailability(airplane.getId(), dto.getDepartureTime(), dto.getArrivalTime(), null);

        // Generate flight ID
        String flightId = generateFlightId(airplane.getId());

        // Create flight entity
        Flight flight = Flight.builder()
                .id(flightId)
                .airline(airline)
                .airplane(airplane)
                .originAirportCode(dto.getOriginAirportCode().toUpperCase())
                .destinationAirportCode(dto.getDestinationAirportCode().toUpperCase())
                .departureTime(dto.getDepartureTime())
                .arrivalTime(dto.getArrivalTime())
                .terminal(dto.getTerminal())
                .gate(dto.getGate())
                .baggageAllowance(dto.getBaggageAllowance())
                .facilities(dto.getFacilities())
                .status(1) // Scheduled
                .isDeleted(false)
                .classes(new ArrayList<>())
                .build();

        // Create class flights and seats
        createClassFlightsAndSeats(flight, dto.getClasses());

        // Save flight
        flight = flightRepository.save(flight);

        return convertToDTO(flight);
    }

    @Override
    @Transactional
    public ReadFlightDTO updateFlight(String id, UpdateFlightRequestDTO dto) {
        Flight flight = flightRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Flight not found"));

        // Validate departure < arrival
        if (!dto.getDepartureTime().isBefore(dto.getArrivalTime())) {
            throw new RuntimeException("Departure time must be before arrival time");
        }

        // Validate departure time is not in the past
        if (dto.getDepartureTime().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Cannot schedule flight in the past");
        }

        // Check airplane availability for new time (excluding current flight)
        checkAirplaneAvailability(flight.getAirplane().getId(), dto.getDepartureTime(),
                dto.getArrivalTime(), flight.getId());

        // Validate total capacity
        int totalClassCapacity = dto.getClasses().stream()
                .mapToInt(CreateClassFlightDTO::getSeatCapacity)
                .sum();
        if (totalClassCapacity > flight.getAirplane().getSeatCapacity()) {
            throw new RuntimeException("Total class capacity exceeds airplane capacity");
        }

        // Update basic fields
        flight.setDepartureTime(dto.getDepartureTime());
        flight.setArrivalTime(dto.getArrivalTime());
        flight.setTerminal(dto.getTerminal());
        flight.setGate(dto.getGate());
        flight.setBaggageAllowance(dto.getBaggageAllowance());
        flight.setFacilities(dto.getFacilities());

        // Update status if needed (Delayed if departure time changed to later)
        LocalDateTime now = LocalDateTime.now();
        if (dto.getDepartureTime().isAfter(now) && dto.getDepartureTime().isBefore(dto.getArrivalTime())) {
            if (flight.getStatus() == 1) { // Was Scheduled
                flight.setStatus(1); // Keep Scheduled or set to Delayed if needed
            }
        }

        // Clear old classes and create new ones
        flight.getClasses().clear();
        createClassFlightsAndSeats(flight, dto.getClasses());

        flight = flightRepository.save(flight);

        return convertToDTO(flight);
    }

    @Override
    @Transactional
    public void cancelFlight(String id) {
        Flight flight = flightRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Flight not found"));

        // Validate flight status
        if (flight.getStatus() != 1 && flight.getStatus() != 4) {
            throw new RuntimeException("Only Scheduled or Delayed flights can be cancelled");
        }

        // Automatically cancel all active bookings (Unpaid and Paid)
        // According to PDF: "Jika Flight induk sudah Cancelled, semua booking aktif terkait akan otomatis ikut dibatalkan"
        List<Booking> activeBookings = bookingRepository.findAll().stream()
                .filter(b -> b.getFlight().getId().equals(id))
                .filter(b -> !b.getIsDeleted())
                .filter(b -> b.getStatus() == 1 || b.getStatus() == 2) // Unpaid or Paid
                .collect(Collectors.toList());
        
        for (Booking booking : activeBookings) {
            // Release seats for this booking
            ClassFlight classFlight = booking.getClassFlight();
            List<Seat> bookedSeats = seatRepository.findAll().stream()
                    .filter(s -> s.getPassenger() != null)
                    .filter(s -> booking.getPassengers().stream()
                            .anyMatch(bp -> bp.getPassenger().getId().equals(s.getPassenger().getId())))
                    .filter(s -> s.getClassFlight().getId().equals(classFlight.getId()))
                    .collect(Collectors.toList());

            for (Seat seat : bookedSeats) {
                seat.setPassenger(null);
                seat.setIsBooked(false);
                seatRepository.save(seat);
            }

            // Restore available seats
            classFlight.setAvailableSeats(classFlight.getAvailableSeats() + booking.getPassengerCount());
            classFlightRepository.save(classFlight);

            // Update booking status to Cancelled
            booking.setStatus(3); // Cancelled
            booking.setIsDeleted(true);
            bookingRepository.save(booking);
            
            // Note: If booking status was Paid, refund process should be triggered here
            // (Refund logic would be implemented separately)
        }

        // Soft delete flight
        flight.setStatus(5); // Cancelled
        flight.setIsDeleted(true);
        flightRepository.save(flight);
    }

    // Helper methods

    private void validateFlightRequest(String airlineId, String airplaneId, String origin,
                                      String destination, LocalDateTime departure, LocalDateTime arrival) {
        if (origin.equalsIgnoreCase(destination)) {
            throw new RuntimeException("Origin and destination airports must be different");
        }
        if (!departure.isBefore(arrival)) {
            throw new RuntimeException("Departure time must be before arrival time");
        }
        if (departure.isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Cannot schedule flight in the past");
        }
    }

    private void checkAirplaneAvailability(String airplaneId, LocalDateTime departure,
                                          LocalDateTime arrival, String excludeFlightId) {
        List<Flight> overlappingFlights = flightRepository.findAll().stream()
                .filter(f -> f.getAirplane().getId().equals(airplaneId))
                .filter(f -> !f.getIsDeleted())
                .filter(f -> excludeFlightId == null || !f.getId().equals(excludeFlightId))
                .filter(f -> {
                    // Check if time ranges overlap
                    return !(arrival.isBefore(f.getDepartureTime()) || departure.isAfter(f.getArrivalTime()));
                })
                .collect(Collectors.toList());

        if (!overlappingFlights.isEmpty()) {
            throw new RuntimeException("Airplane is already scheduled for another flight during this time");
        }
    }

    private String generateFlightId(String airplaneId) {
        // Find highest number for this airplane
        List<Flight> existingFlights = flightRepository.findAll().stream()
                .filter(f -> f.getId().startsWith(airplaneId + "-"))
                .collect(Collectors.toList());

        int maxNumber = 0;
        for (Flight f : existingFlights) {
            try {
                String[] parts = f.getId().split("-");
                if (parts.length >= 3) {
                    int num = Integer.parseInt(parts[2]);
                    maxNumber = Math.max(maxNumber, num);
                }
            } catch (NumberFormatException e) {
                // Skip invalid formats
            }
        }

        return String.format("%s-%03d", airplaneId, maxNumber + 1);
    }

    private void createClassFlightsAndSeats(Flight flight, List<CreateClassFlightDTO> classDTOs) {
        for (CreateClassFlightDTO classDTO : classDTOs) {
            ClassFlight classFlight = ClassFlight.builder()
                    .flight(flight)
                    .classType(classDTO.getClassType())
                    .seatCapacity(classDTO.getSeatCapacity())
                    .availableSeats(classDTO.getSeatCapacity())
                    .price(classDTO.getPrice())
                    .classSeats(new ArrayList<>())
                    .build();

            // Generate seats
            String classPrefix = classDTO.getClassType().substring(0, 2).toUpperCase();
            for (int i = 1; i <= classDTO.getSeatCapacity(); i++) {
                String seatCode = String.format("%s-%s%03d", flight.getId(), classPrefix, i);

                Seat seat = Seat.builder()
                        .classFlight(classFlight)
                        .seatCode(seatCode)
                        .isBooked(false)
                        .passenger(null)
                        .build();

                classFlight.getClassSeats().add(seat);
            }

            flight.getClasses().add(classFlight);
        }
    }

    private ReadFlightDTO convertToDTO(Flight flight) {
        Duration duration = Duration.between(flight.getDepartureTime(), flight.getArrivalTime());
        long durationMinutes = duration.toMinutes();

        return ReadFlightDTO.builder()
                .id(flight.getId())
                .airline(ReadAirlineDTO.builder()
                        .id(flight.getAirline().getId())
                        .name(flight.getAirline().getName())
                        .country(flight.getAirline().getCountry())
                        .build())
                .airplaneModel(flight.getAirplane().getModel())
                .originAirportCode(flight.getOriginAirportCode())
                .destinationAirportCode(flight.getDestinationAirportCode())
                .departureTime(flight.getDepartureTime())
                .arrivalTime(flight.getArrivalTime())
                .durationMinutes(durationMinutes)
                .terminal(flight.getTerminal())
                .gate(flight.getGate())
                .baggageAllowance(flight.getBaggageAllowance())
                .facilities(flight.getFacilities())
                .status(flight.getStatus())
                .statusText(getStatusText(flight.getStatus()))
                .isDeleted(flight.getIsDeleted())
                .classes(flight.getClasses().stream()
                        .map(cf -> ReadClassFlightDTO.builder()
                                .id(cf.getId())
                                .classType(cf.getClassType())
                                .seatCapacity(cf.getSeatCapacity())
                                .availableSeats(cf.getAvailableSeats())
                                .price(cf.getPrice())
                                .build())
                        .collect(Collectors.toList()))
                .build();
    }

    private String getStatusText(Integer status) {
        return switch (status) {
            case 1 -> "Scheduled";
            case 2 -> "In Flight";
            case 3 -> "Finished";
            case 4 -> "Delayed";
            case 5 -> "Cancelled";
            default -> "Unknown";
        };
    }
}

