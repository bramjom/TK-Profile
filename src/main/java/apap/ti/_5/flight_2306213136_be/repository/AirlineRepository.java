package apap.ti._5.flight_2306213136_be.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import apap.ti._5.flight_2306213136_be.model.Airline;
import apap.ti._5.flight_2306213136_be.model.Booking;

public interface AirlineRepository extends JpaRepository<Airline, String> {
    
    @Query("SELECT COUNT(a) FROM Airline a")
    long countAirline();
    
    @Query("SELECT a FROM Airline a")
    List<Airline> findAllAirlines();
}
