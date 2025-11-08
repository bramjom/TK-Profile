package apap.ti._5.flight_2306213136_be.restcontroller;

import apap.ti._5.flight_2306213136_be.dto.flight.CreateFlightRequestDTO;
import apap.ti._5.flight_2306213136_be.dto.flight.ReadFlightDTO;
import apap.ti._5.flight_2306213136_be.dto.flight.UpdateFlightRequestDTO;
import apap.ti._5.flight_2306213136_be.restservice.DashboardService;
import apap.ti._5.flight_2306213136_be.restservice.FlightService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(FlightController.class)
@DisplayName("Flight Controller Tests")
class FlightControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private FlightService flightService;

    @MockitoBean
    private DashboardService dashboardService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("GET /api/flights/all - Should return all flights")
    void testGetAllFlights_Success() throws Exception {
        // Arrange
        ReadFlightDTO flight = ReadFlightDTO.builder()
                .id("GA-CGK-001")
                .originAirportCode("CGK")
                .destinationAirportCode("DPS")
                .status(1)
                .statusText("Scheduled")
                .build();

        List<ReadFlightDTO> flights = Arrays.asList(flight);

        when(flightService.getAllFlights(null, null, null, null, null)).thenReturn(flights);

        // Act & Assert
        mockMvc.perform(get("/api/flights/all")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Flights retrieved successfully"))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0].id").value("GA-CGK-001"));
    }

    @Test
    @DisplayName("GET /api/flights/all - Should filter flights by parameters")
    void testGetAllFlights_WithFilters() throws Exception {
        // Arrange
        ReadFlightDTO flight = ReadFlightDTO.builder()
                .id("GA-CGK-001")
                .originAirportCode("CGK")
                .destinationAirportCode("DPS")
                .status(1)
                .build();

        List<ReadFlightDTO> flights = Arrays.asList(flight);

        when(flightService.getAllFlights("CGK", "DPS", "GA", 1, false))
                .thenReturn(flights);

        // Act & Assert
        mockMvc.perform(get("/api/flights/all")
                .param("origin", "CGK")
                .param("destination", "DPS")
                .param("airlineId", "GA")
                .param("status", "1")
                .param("includeInactive", "false")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].originAirportCode").value("CGK"))
                .andExpect(jsonPath("$.data[0].destinationAirportCode").value("DPS"));
    }

    @Test
    @DisplayName("GET /api/flights/{id} - Should return flight by ID")
    void testGetFlightById_Success() throws Exception {
        // Arrange
        ReadFlightDTO flight = ReadFlightDTO.builder()
                .id("GA-CGK-001")
                .originAirportCode("CGK")
                .destinationAirportCode("DPS")
                .status(1)
                .build();

        when(flightService.getFlightById("GA-CGK-001")).thenReturn(flight);

        // Act & Assert
        mockMvc.perform(get("/api/flights/GA-CGK-001")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Flight retrieved successfully"))
                .andExpect(jsonPath("$.data.id").value("GA-CGK-001"));
    }

    @Test
    @DisplayName("GET /api/flights/{id} - Should return 400 when flight not found")
    void testGetFlightById_NotFound() throws Exception {
        // Arrange
        when(flightService.getFlightById("XXX-XXX-001"))
                .thenThrow(new RuntimeException("Flight not found"));

        // Act & Assert
        mockMvc.perform(get("/api/flights/XXX-XXX-001")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Flight not found"));
    }

    @Test
    @DisplayName("POST /api/flights/create - Should create flight successfully")
    void testCreateFlight_Success() throws Exception {
        // Arrange
        CreateFlightRequestDTO request = CreateFlightRequestDTO.builder()
                .airlineId("GA")
                .airplaneId("PK-GIA")
                .originAirportCode("CGK")
                .destinationAirportCode("DPS")
                .departureTime(java.time.LocalDateTime.now().plusDays(1))
                .arrivalTime(java.time.LocalDateTime.now().plusDays(1).plusHours(2))
                .terminal("2")
                .gate("A3")
                .baggageAllowance(20)
                .facilities("WiFi, Meal")
                .classes(Arrays.asList(
                        apap.ti._5.flight_2306213136_be.dto.flight.CreateClassFlightDTO.builder()
                                .classType("Economy")
                                .seatCapacity(150)
                                .price(java.math.BigDecimal.valueOf(800000))
                                .build()
                ))
                .build();

        ReadFlightDTO response = ReadFlightDTO.builder()
                .id("GA-CGK-001")
                .status(1)
                .build();

        when(flightService.createFlight(any(CreateFlightRequestDTO.class))).thenReturn(response);

        // Act & Assert
        mockMvc.perform(post("/api/flights/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value(201))
                .andExpect(jsonPath("$.message").value("Flight created successfully"))
                .andExpect(jsonPath("$.data.id").value("GA-CGK-001"));
    }

    @Test
    @DisplayName("PUT /api/flights/{id}/update - Should update flight successfully")
    void testUpdateFlight_Success() throws Exception {
        // Arrange
        UpdateFlightRequestDTO request = UpdateFlightRequestDTO.builder()
                .departureTime(java.time.LocalDateTime.now().plusDays(2))
                .arrivalTime(java.time.LocalDateTime.now().plusDays(2).plusHours(3))
                .terminal("3")
                .gate("B5")
                .baggageAllowance(25)
                .facilities("WiFi, Meal, Entertainment")
                .classes(Arrays.asList(
                        apap.ti._5.flight_2306213136_be.dto.flight.CreateClassFlightDTO.builder()
                                .classType("Economy")
                                .seatCapacity(150)
                                .price(java.math.BigDecimal.valueOf(850000))
                                .build()
                ))
                .build();

        ReadFlightDTO response = ReadFlightDTO.builder()
                .id("GA-CGK-001")
                .status(4) // Delayed
                .build();

        when(flightService.updateFlight(eq("GA-CGK-001"), any(UpdateFlightRequestDTO.class)))
                .thenReturn(response);

        // Act & Assert
        mockMvc.perform(put("/api/flights/GA-CGK-001/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Flight updated successfully"))
                .andExpect(jsonPath("$.data.id").value("GA-CGK-001"));
    }

    @Test
    @DisplayName("PUT /api/flights/{id}/update - Should fail for invalid status")
    void testUpdateFlight_InvalidStatus() throws Exception {
        // Arrange
        UpdateFlightRequestDTO request = UpdateFlightRequestDTO.builder()
                .departureTime(java.time.LocalDateTime.now().plusDays(2))
                .arrivalTime(java.time.LocalDateTime.now().plusDays(2).plusHours(3))
                .terminal("3")
                .gate("B5")
                .baggageAllowance(25)
                .facilities("WiFi, Meal, Entertainment")
                .classes(Arrays.asList(
                        apap.ti._5.flight_2306213136_be.dto.flight.CreateClassFlightDTO.builder()
                                .classType("Economy")
                                .seatCapacity(150)
                                .price(java.math.BigDecimal.valueOf(850000))
                                .build()
                ))
                .build();

        when(flightService.updateFlight(eq("GA-CGK-001"), any(UpdateFlightRequestDTO.class)))
                .thenThrow(new RuntimeException("Only Scheduled or Delayed flights can be updated"));

        // Act & Assert
        mockMvc.perform(put("/api/flights/GA-CGK-001/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Only Scheduled or Delayed flights can be updated"));
    }

    @Test
    @DisplayName("POST /api/flights/{id}/delete - Should cancel flight successfully")
    void testCancelFlight_Success() throws Exception {
        // Arrange
        doNothing().when(flightService).cancelFlight("GA-CGK-001");

        // Act & Assert
        mockMvc.perform(post("/api/flights/GA-CGK-001/delete")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Flight cancelled successfully"));
    }

    @Test
    @DisplayName("POST /api/flights/{id}/delete - Should handle exceptions")
    void testCancelFlight_Exception() throws Exception {
        // Arrange
        doThrow(new RuntimeException("Cannot cancel flight with active bookings"))
                .when(flightService).cancelFlight("GA-CGK-001");

        // Act & Assert
        mockMvc.perform(post("/api/flights/GA-CGK-001/delete")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Cannot cancel flight with active bookings"));
    }
}

