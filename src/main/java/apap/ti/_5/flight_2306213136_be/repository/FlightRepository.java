package apap.ti._5.flight_2306213136_be.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import apap.ti._5.flight_2306213136_be.model.Flight;

public interface FlightRepository extends JpaRepository<Flight, String> {
    
    @Query("SELECT COUNT(f) FROM Flight f WHERE f.status = 1 OR f.status = 2")
    long countActiveFlight();

}
