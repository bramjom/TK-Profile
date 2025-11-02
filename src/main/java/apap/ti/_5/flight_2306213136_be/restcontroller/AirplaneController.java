package apap.ti._5.flight_2306213136_be.restcontroller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import apap.ti._5.flight_2306213136_be.dto.BaseResponseDTO;
import apap.ti._5.flight_2306213136_be.dto.airplane.CreateAirplaneRequestDTO;
import apap.ti._5.flight_2306213136_be.dto.airplane.CreateAirplaneResponseDTO;
import apap.ti._5.flight_2306213136_be.dto.airplane.ReadAirplaneDTO;
import apap.ti._5.flight_2306213136_be.restservice.AirplaneService;
import jakarta.validation.Valid;

import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/airplanes")
public class AirplaneController {

    private final AirplaneService airplaneService;

    public AirplaneController(AirplaneService airplaneService) {
        this.airplaneService = airplaneService;
    }

    public static final String GET_ALL_AIRPLANES = "/all";
    public static final String CREATE_AIRPLANE = "/create";

    @GetMapping(GET_ALL_AIRPLANES)
    public ResponseEntity<BaseResponseDTO<List<ReadAirplaneDTO>>> getAllAirplanes() {
        var baseResponseDTO = new BaseResponseDTO<List<ReadAirplaneDTO>>();
        List<ReadAirplaneDTO> airplaneDTOs = airplaneService.getAllAirplanes();

        baseResponseDTO.setStatus(HttpStatus.OK.value());
        baseResponseDTO.setData(airplaneDTOs);
        baseResponseDTO.setMessage("Airplanes retrieved successfully");
        baseResponseDTO.setTimestamp(new Date());

        return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    }

    @PostMapping(CREATE_AIRPLANE)
    public ResponseEntity<BaseResponseDTO<CreateAirplaneResponseDTO>> createAirplane(
            @Valid @RequestBody CreateAirplaneRequestDTO request) {
        var baseResponseDTO = new BaseResponseDTO<CreateAirplaneResponseDTO>();
        
        try {
            CreateAirplaneResponseDTO response = airplaneService.createAirplane(request);
            baseResponseDTO.setStatus(HttpStatus.CREATED.value());
            baseResponseDTO.setData(response);
            baseResponseDTO.setMessage("Airplane registered successfully");
            baseResponseDTO.setTimestamp(new Date());

            return new ResponseEntity<>(baseResponseDTO, HttpStatus.CREATED);
        } catch (Exception e) {
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setData(null);
            baseResponseDTO.setMessage("Failed to register airplane: " + e.getMessage());
            baseResponseDTO.setTimestamp(new Date());

            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }
    }
}
