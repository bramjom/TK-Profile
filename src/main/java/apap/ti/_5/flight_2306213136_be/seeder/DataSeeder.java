 package apap.ti._5.flight_2306213136_be.seeder;

import apap.ti._5.flight_2306213136_be.model.*;
import apap.ti._5.flight_2306213136_be.repository.*;
import com.github.javafaker.Faker;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Component
public class DataSeeder implements CommandLineRunner {

    private final AirlineRepository airlineRepository;
    private final AirplaneRepository airplaneRepository;
    private final FlightRepository flightRepository;
    private final BookingRepository bookingRepository;
    private final PassengerRepository passengerRepository;

    private final Faker faker;
    private final Random random;

    // Common airport codes (IATA)
    private final List<String> airportCodes = Arrays.asList(
        "CGK", "SUB", "DPS", "BTH", "UPG", "KNO", "PLM", "PKU", "BDO", "PDG",
        "SIN", "KUL", "BKK", "HKT", "HAN", "SGN", "MNL", "BOM", "DEL", "DXB",
        "DOH", "IST", "CDG", "LHR", "AMS", "FRA", "NRT", "ICN", "PEK", "PVG",
        "LAX", "JFK", "ORD", "SYD", "MEL", "PER", "AKL", "HND", "KIX", "TPE"
    );

    // Aircraft models
    private final List<String> aircraftModels = Arrays.asList(
        "Boeing 737-800", "Boeing 737-900ER", "Boeing 777-300ER", "Boeing 787-9",
        "Airbus A320", "Airbus A321", "Airbus A330-300", "Airbus A350-900",
        "ATR 72-600", "Bombardier CRJ900"
    );

    // Real airline data (IATA code, name, country)
    private final List<AirlineData> airlinesData = Arrays.asList(
        new AirlineData("GA", "Garuda Indonesia", "Indonesia"),
        new AirlineData("ID", "Batik Air", "Indonesia"),
        new AirlineData("JT", "Lion Air", "Indonesia"),
        new AirlineData("QZ", "AirAsia Indonesia", "Indonesia"),
        new AirlineData("IN", "NAM Air", "Indonesia"),
        new AirlineData("IU", "Super Air Jet", "Indonesia"),
        new AirlineData("SJ", "Sriwijaya Air", "Indonesia"),
        new AirlineData("QG", "Citilink", "Indonesia"),
        new AirlineData("SQ", "Singapore Airlines", "Singapore"),
        new AirlineData("MH", "Malaysia Airlines", "Malaysia"),
        new AirlineData("TG", "Thai Airways", "Thailand"),
        new AirlineData("VN", "Vietnam Airlines", "Vietnam"),
        new AirlineData("PR", "Philippine Airlines", "Philippines"),
        new AirlineData("EK", "Emirates", "United Arab Emirates"),
        new AirlineData("QR", "Qatar Airways", "Qatar")
    );

    public DataSeeder(
        AirlineRepository airlineRepository,
        AirplaneRepository airplaneRepository,
        FlightRepository flightRepository,
        BookingRepository bookingRepository,
        PassengerRepository passengerRepository
    ) {
        this.airlineRepository = airlineRepository;
        this.airplaneRepository = airplaneRepository;
        this.flightRepository = flightRepository;
        this.bookingRepository = bookingRepository;
        this.passengerRepository = passengerRepository;
        this.faker = new Faker(Locale.of("id", "ID"));
        this.random = new Random();
    }

    @Override
    @Transactional
    public void run(String... args) {
        // Check if data already exists
        if (airlineRepository.count() > 0) {
            System.out.println("Data already exists. Skipping seeding.");
            return;
        }

        System.out.println("=== Starting Data Seeding ===");

        // 1. Seed Airlines
        List<Airline> airlines = seedAirlines();
        System.out.println("✓ Seeded " + airlines.size() + " airlines");

        // 2. Seed Airplanes
        List<Airplane> airplanes = seedAirplanes(airlines);
        System.out.println("✓ Seeded " + airplanes.size() + " airplanes");

        // 3. Seed Flights
        List<Flight> flights = seedFlights(airlines, airplanes);
        System.out.println("✓ Seeded " + flights.size() + " flights");

        // 4. Seed ClassFlights and Seats (done within seedFlights)
        int totalSeats = flights.stream()
            .flatMap(f -> f.getClasses().stream())
            .mapToInt(cf -> cf.getClassSeats().size())
            .sum();
        System.out.println("✓ Seeded seats across all flights: " + totalSeats);

        // 5. Seed Bookings with Passengers
        List<Booking> bookings = seedBookings(flights);
        System.out.println("✓ Seeded " + bookings.size() + " bookings");

        System.out.println("=== Data Seeding Completed ===");
    }

    private List<Airline> seedAirlines() {
        List<Airline> airlines = new ArrayList<>();
        
        for (AirlineData data : airlinesData) {
            Airline airline = Airline.builder()
                .id(data.code)
                .name(data.name)
                .country(data.country)
                .build();
            airlines.add(airline);
        }

        return airlineRepository.saveAll(airlines);
    }

    private List<Airplane> seedAirplanes(List<Airline> airlines) {
        List<Airplane> airplanes = new ArrayList<>();
        
        // Create 3-5 airplanes per airline
        for (Airline airline : airlines) {
            int airplaneCount = 3 + random.nextInt(3); // 3-5 airplanes
            
            for (int i = 0; i < airplaneCount; i++) {
                String registrationNumber = generateRegistrationNumber(airline.getId());
                String model = aircraftModels.get(random.nextInt(aircraftModels.size()));
                int seatCapacity = getSeatCapacityForModel(model);
                int manufactureYear = 2010 + random.nextInt(14); // 2010-2023

                Airplane airplane = Airplane.builder()
                    .id(registrationNumber)
                    .airline(airline)
                    .model(model)
                    .seatCapacity(seatCapacity)
                    .manufactureYear(manufactureYear)
                    .isDeleted(false)
                    .build();
                
                airplanes.add(airplane);
            }
        }

        return airplaneRepository.saveAll(airplanes);
    }

    private List<Flight> seedFlights(List<Airline> airlines, List<Airplane> airplanes) {
        List<Flight> flights = new ArrayList<>();
        
        // Create 2-4 flights per airplane
        for (Airplane airplane : airplanes) {
            int flightCount = 2 + random.nextInt(3); // 2-4 flights
            
            for (int i = 0; i < flightCount; i++) {
                String flightId = String.format("%s-%03d", airplane.getId(), i + 1);
                
                // Random route
                String origin = airportCodes.get(random.nextInt(airportCodes.size()));
                String destination;
                do {
                    destination = airportCodes.get(random.nextInt(airportCodes.size()));
                } while (destination.equals(origin));

                // Random departure time (between yesterday and 7 days from now)
                LocalDateTime departureTime = LocalDateTime.now()
                    .minusDays(1)
                    .plusHours(random.nextInt(8 * 24)); // Random within 8 days
                
                // Flight duration 1-8 hours
                int flightDurationHours = 1 + random.nextInt(8);
                LocalDateTime arrivalTime = departureTime.plusHours(flightDurationHours);

                // Determine status based on time
                // int status = determineFlightStatus(departureTime, arrivalTime);

                int status = 3;


                Flight flight = Flight.builder()
                    .id(flightId)
                    .airline(airplane.getAirline())
                    .airplane(airplane)
                    .originAirportCode(origin)
                    .destinationAirportCode(destination)
                    .departureTime(departureTime)
                    .arrivalTime(arrivalTime)
                    .terminal(String.valueOf((char) ('A' + random.nextInt(4)))) // A-D
                    .gate(String.valueOf(1 + random.nextInt(30))) // 1-30
                    .baggageAllowance(20 + random.nextInt(21)) // 20-40 kg
                    .facilities(generateFacilities())
                    .status(status)
                    .isDeleted(status == 5) // If cancelled, mark as deleted
                    .classes(new ArrayList<>())
                    .build();

                // Create class flights
                createClassFlights(flight, airplane.getSeatCapacity());

                flights.add(flight);
            }
        }

        return flightRepository.saveAll(flights);
    }

    private void createClassFlights(Flight flight, int totalCapacity) {
        List<ClassFlight> classFlights = new ArrayList<>();
        
        // Distribute seats: Economy (60%), Business (25%), First (15%)
        int economySeats = (int) (totalCapacity * 0.60);
        int businessSeats = (int) (totalCapacity * 0.25);
        int firstSeats = totalCapacity - economySeats - businessSeats;

        // Economy Class
        ClassFlight economy = createClassFlight(flight, "Economy", economySeats, 
            new BigDecimal(500000 + random.nextInt(1000000))); // 500k-1.5M
        classFlights.add(economy);

        // Business Class
        ClassFlight business = createClassFlight(flight, "Business", businessSeats,
            new BigDecimal(2000000 + random.nextInt(3000000))); // 2M-5M
        classFlights.add(business);

        // First Class
        ClassFlight firstClass = createClassFlight(flight, "First", firstSeats,
            new BigDecimal(5000000 + random.nextInt(5000000))); // 5M-10M
        classFlights.add(firstClass);

        flight.setClasses(classFlights);
    }

    private ClassFlight createClassFlight(Flight flight, String classType, int capacity, BigDecimal price) {
        ClassFlight classFlight = ClassFlight.builder()
            .flight(flight)
            .classType(classType)
            .seatCapacity(capacity)
            .availableSeats(capacity)
            .price(price)
            .classSeats(new ArrayList<>())
            .build();

        // Generate seats for this class
        String classPrefix = classType.substring(0, 2).toUpperCase(); // EC, BU, FI
        for (int i = 1; i <= capacity; i++) {
            String seatCode = String.format("%s-%s%03d", flight.getId(), classPrefix, i);
            
            Seat seat = Seat.builder()
                .classFlight(classFlight)
                .seatCode(seatCode)
                .isBooked(false)
                .passenger(null)
                .build();
            
            classFlight.getClassSeats().add(seat);
        }

        return classFlight;
    }

    private List<Booking> seedBookings(List<Flight> flights) {
        List<Booking> bookings = new ArrayList<>();
        int bookingCounter = 1;

        // Create 0-3 bookings per flight (only for non-cancelled flights)
        for (Flight flight : flights) {
            if (flight.getStatus() == 5) continue; // Skip cancelled flights

            int bookingCount = random.nextInt(4); // 0-3 bookings
            
            for (int i = 0; i < bookingCount; i++) {
                // Pick a random class
                ClassFlight classFlight = flight.getClasses().get(random.nextInt(flight.getClasses().size()));
                
                // Random passenger count (1-4)
                int passengerCount = 1 + random.nextInt(4);
                
                // Check if enough seats available
                if (classFlight.getAvailableSeats() < passengerCount) {
                    continue;
                }

                String bookingId = String.format("%s-%s-%s-%03d",
                    flight.getId(),
                    flight.getOriginAirportCode(),
                    flight.getDestinationAirportCode(),
                    bookingCounter++
                );

                // Random status: 1=Unpaid (20%), 2=Paid (70%), 3=Cancelled (5%), 4=Rescheduled (5%)
                int bookingStatus = randomBookingStatus();
                
                BigDecimal totalPrice = classFlight.getPrice().multiply(BigDecimal.valueOf(passengerCount));

                Booking booking = Booking.builder()
                    .id(bookingId)
                    .flight(flight)
                    .classFlight(classFlight)
                    .contactEmail(faker.internet().emailAddress())
                    .contactPhone(faker.phoneNumber().phoneNumber())
                    .passengerCount(passengerCount)
                    .status(bookingStatus)
                    .totalPrice(totalPrice)
                    .isDeleted(bookingStatus == 3) // Mark cancelled bookings as deleted
                    .passengers(new ArrayList<>())
                    .build();

                // Create and save passengers first
                List<Passenger> passengers = createPassengers(passengerCount);
                passengers = passengerRepository.saveAll(passengers); // Persist passengers first

                // Link passengers to booking and assign seats
                for (Passenger passenger : passengers) {
                    BookingPassenger bookingPassenger = BookingPassenger.builder()
                        .id(BookingPassengerId.builder()
                            .bookingId(booking.getId())
                            .passengerId(passenger.getId())
                            .build())
                        .booking(booking)
                        .passenger(passenger)
                        .build();
                    
                    booking.getPassengers().add(bookingPassenger);

                    // Assign a seat to this passenger (if booking is paid)
                    if (bookingStatus == 2) { // Paid
                        Seat seat = assignSeatToPassenger(classFlight, passenger);
                        if (seat != null) {
                            passenger.getSeatsList().add(seat);
                        }
                    }
                }

                // Update available seats
                if (bookingStatus == 2) {
                    classFlight.setAvailableSeats(classFlight.getAvailableSeats() - passengerCount);
                }

                bookings.add(booking);
            }
        }

        return bookingRepository.saveAll(bookings);
    }

    private List<Passenger> createPassengers(int count) {
        List<Passenger> passengers = new ArrayList<>();
        
        for (int i = 0; i < count; i++) {
            // Random birth date (20-70 years old)
            LocalDate birthDate = LocalDate.now().minusYears(20 + random.nextInt(51));
            
            Passenger passenger = Passenger.builder()
                .fullName(faker.name().fullName())
                .birthDate(birthDate)
                .gender(1 + random.nextInt(3)) // 1=Male, 2=Female, 3=Other
                .idPassport(faker.idNumber().valid())
                .seatsList(new ArrayList<>())
                .bookingLinks(new ArrayList<>())
                .build();
            
            passengers.add(passenger);
        }

        return passengers;
    }

    private Seat assignSeatToPassenger(ClassFlight classFlight, Passenger passenger) {
        // Find first available seat in this class
        for (Seat seat : classFlight.getClassSeats()) {
            if (!seat.getIsBooked()) {
                seat.setPassenger(passenger);
                seat.setIsBooked(true);
                return seat;
            }
        }
        return null;
    }

    private String generateRegistrationNumber(String airlineCode) {
        String randomChars = "";
        for (int i = 0; i < 3; i++) {
            randomChars += (char) ('A' + random.nextInt(26));
        }
        return airlineCode + "-" + randomChars;
    }

    private int getSeatCapacityForModel(String model) {
        if (model.contains("ATR") || model.contains("CRJ")) return 70;
        if (model.contains("A320") || model.contains("737")) return 180;
        if (model.contains("A321")) return 200;
        if (model.contains("777") || model.contains("A330")) return 350;
        if (model.contains("787") || model.contains("A350")) return 300;
        return 150;
    }

    private int determineFlightStatus(LocalDateTime departure, LocalDateTime arrival) {
        LocalDateTime now = LocalDateTime.now();
        
        if (now.isBefore(departure)) {
            // Flight is in the future
            // 5% chance of being delayed, 2% chance of being cancelled
            int rand = random.nextInt(100);
            if (rand < 2) return 5; // Cancelled
            if (rand < 7) return 4; // Delayed
            return 1; // Scheduled
        } else if (now.isAfter(arrival)) {
            return 3; // Finished
        } else {
            return 2; // In Flight
        }
    }

    private int randomBookingStatus() {
        int rand = random.nextInt(100);
        if (rand < 5) return 3;  // 5% Cancelled
        if (rand < 10) return 4; // 5% Rescheduled
        if (rand < 30) return 1; // 20% Unpaid
        return 2; // 70% Paid
    }

    private String generateFacilities() {
        List<String> facilities = new ArrayList<>();
        if (random.nextBoolean()) facilities.add("WiFi");
        if (random.nextBoolean()) facilities.add("Meal");
        if (random.nextBoolean()) facilities.add("Entertainment");
        if (random.nextBoolean()) facilities.add("USB Charging");
        if (random.nextBoolean()) facilities.add("Extra Legroom");
        
        return facilities.isEmpty() ? "Standard" : String.join(", ", facilities);
    }

    // Helper class for airline data
    private static class AirlineData {
        String code;
        String name;
        String country;

        AirlineData(String code, String name, String country) {
            this.code = code;
            this.name = name;
            this.country = country;
        }
    }
}

