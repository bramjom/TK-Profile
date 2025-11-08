package apap.ti._5.flight_2306213136_be.restcontroller;

import apap.ti._5.flight_2306213136_be.dto.airplane.CreateAirplaneRequestDTO;
import apap.ti._5.flight_2306213136_be.dto.airplane.CreateAirplaneResponseDTO;
import apap.ti._5.flight_2306213136_be.dto.airplane.ReadAirplaneDTO;
import apap.ti._5.flight_2306213136_be.dto.airline.ReadAirlineDTO;
import apap.ti._5.flight_2306213136_be.restservice.AirplaneService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AirplaneController.class)
@DisplayName("Airplane Controller Tests")
class AirplaneControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AirplaneService airplaneService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("GET /api/airplanes/all - Should return all airplanes")
    void testGetAllAirplanes_Success() throws Exception {
        // Arrange
        ReadAirlineDTO airline = ReadAirlineDTO.builder()
                .id("GA")
                .name("Garuda Indonesia")
                .country("Indonesia")
                .build();

        ReadAirplaneDTO airplane1 = ReadAirplaneDTO.builder()
                .id("PK-GIA")
                .airlineDTO(airline)
                .model("Boeing 737-800")
                .seatCapacity(180)
                .manufactureYear(2020)
                .isDeleted(false)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        List<ReadAirplaneDTO> airplanes = Arrays.asList(airplane1);

        when(airplaneService.getAllAirplanes()).thenReturn(airplanes);

        // Act & Assert
        mockMvc.perform(get("/api/airplanes/all")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Airplanes retrieved successfully"))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0].id").value("PK-GIA"))
                .andExpect(jsonPath("$.data[0].model").value("Boeing 737-800"));
    }

    @Test
    @DisplayName("POST /api/airplanes/create - Should create airplane successfully")
    void testCreateAirplane_Success() throws Exception {
        // Arrange
        CreateAirplaneRequestDTO request = new CreateAirplaneRequestDTO(
                "GA",
                "Boeing 737-800",
                180,
                2020
        );

        CreateAirplaneResponseDTO response = CreateAirplaneResponseDTO.builder()
                .id("PK-GIA")
                .airlineId("GA")
                .model("Boeing 737-800")
                .seatCapacity(180)
                .manufactureYear(2020)
                .build();

        when(airplaneService.createAirplane(any(CreateAirplaneRequestDTO.class))).thenReturn(response);

        // Act & Assert
        mockMvc.perform(post("/api/airplanes/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value(201))
                .andExpect(jsonPath("$.message").value("Airplane registered successfully"))
                .andExpect(jsonPath("$.data.id").value("PK-GIA"));
    }

    @Test
    @DisplayName("POST /api/airplanes/create - Should return error for invalid data")
    void testCreateAirplane_InvalidData() throws Exception {
        // Arrange
        CreateAirplaneRequestDTO request = new CreateAirplaneRequestDTO(
                "GA",
                "Boeing 737-800",
                180,
                2020
        );

        when(airplaneService.createAirplane(any(CreateAirplaneRequestDTO.class)))
                .thenThrow(new RuntimeException("Airplane already exists"));

        // Act & Assert
        mockMvc.perform(post("/api/airplanes/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Failed to register airplane: Airplane already exists"));
    }

    @Test
    @DisplayName("POST /api/airplanes/{id}/delete - Should delete airplane successfully")
    void testDeleteAirplane_Success() throws Exception {
        // Arrange
        doNothing().when(airplaneService).deleteAirplane("PK-GIA");

        // Act & Assert
        mockMvc.perform(post("/api/airplanes/PK-GIA/delete")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Airplane deactivated successfully"));
    }

    @Test
    @DisplayName("POST /api/airplanes/{id}/delete - Should return error if airplane in use")
    void testDeleteAirplane_InUse() throws Exception {
        // Arrange
        doThrow(new RuntimeException("Cannot delete airplane in active flight"))
                .when(airplaneService).deleteAirplane("PK-GIA");

        // Act & Assert
        mockMvc.perform(post("/api/airplanes/PK-GIA/delete")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Cannot delete airplane in active flight"));
    }
}

