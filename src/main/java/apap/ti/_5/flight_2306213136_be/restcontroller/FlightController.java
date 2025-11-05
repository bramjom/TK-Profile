package apap.ti._5.flight_2306213136_be.restcontroller;

import apap.ti._5.flight_2306213136_be.dto.BaseResponseDTO;
import apap.ti._5.flight_2306213136_be.dto.flight.ReadFlightDTO;
import apap.ti._5.flight_2306213136_be.restservice.FlightService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/flights")
public class FlightController extends BaseController {

    private final FlightService flightService;

    public FlightController(FlightService flightService) {
        this.flightService = flightService;
    }

    @GetMapping("/all")
    public ResponseEntity<BaseResponseDTO<List<ReadFlightDTO>>> getAllFlights(
            @RequestParam(required = false) String origin,
            @RequestParam(required = false) String destination,
            @RequestParam(required = false) String airlineId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Boolean includeInactive
    ) {
        try {
            List<ReadFlightDTO> flights = flightService.getAllFlights(origin, destination, airlineId, status, includeInactive);
            
            return ResponseEntity.ok(BaseResponseDTO.<List<ReadFlightDTO>>builder()
                    .status(HttpStatus.OK.value())
                    .data(flights)
                    .message("Flights retrieved successfully")
                    .timestamp(LocalDateTime.now())
                    .build());
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<BaseResponseDTO<ReadFlightDTO>> getFlightById(@PathVariable String id) {
        try {
            ReadFlightDTO flight = flightService.getFlightById(id);
            
            return ResponseEntity.ok(BaseResponseDTO.<ReadFlightDTO>builder()
                    .status(HttpStatus.OK.value())
                    .data(flight)
                    .message("Flight retrieved successfully")
                    .timestamp(LocalDateTime.now())
                    .build());
        } catch (Exception e) {
            return handleException(e);
        }
    }
}

