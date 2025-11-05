package apap.ti._5.flight_2306213136_be.restservice;

import apap.ti._5.flight_2306213136_be.dto.airline.ReadAirlineDTO;
import apap.ti._5.flight_2306213136_be.dto.flight.ReadClassFlightDTO;
import apap.ti._5.flight_2306213136_be.dto.flight.ReadFlightDTO;
import apap.ti._5.flight_2306213136_be.model.Flight;
import apap.ti._5.flight_2306213136_be.repository.FlightRepository;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class FlightServiceImpl implements FlightService {

    private final FlightRepository flightRepository;

    public FlightServiceImpl(FlightRepository flightRepository) {
        this.flightRepository = flightRepository;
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

