package apap.ti._5.flight_2306213136_be.restcontroller;

import apap.ti._5.flight_2306213136_be.dto.airport.AirportDTO;
import apap.ti._5.flight_2306213136_be.restservice.AirportService;
import apap.ti._5.flight_2306213136_be.restservice.DashboardService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AirportController.class)
@DisplayName("Airport Controller Tests")
class AirportControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AirportService airportService;

    @MockitoBean
    private DashboardService dashboardService;

    @Test
    @DisplayName("GET /api/airports/all - Should return all airports")
    void testGetAllAirports_Success() throws Exception {
        // Arrange
        AirportDTO airport1 = AirportDTO.builder()
                .iata("CGK")
                .name("Soekarno-Hatta International Airport")
                .city("Jakarta")
                .countryName("Indonesia")
                .build();

        AirportDTO airport2 = AirportDTO.builder()
                .iata("DPS")
                .name("Ngurah Rai International Airport")
                .city("Denpasar")
                .countryName("Indonesia")
                .build();

        List<AirportDTO> airports = Arrays.asList(airport1, airport2);

        when(airportService.getAllAirports()).thenReturn(airports);

        // Act & Assert
        mockMvc.perform(get("/api/airports/all")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Airports retrieved successfully"))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0].iata").value("CGK"))
                .andExpect(jsonPath("$.data[1].iata").value("DPS"));
    }

    @Test
    @DisplayName("GET /api/airports/{code} - Should return airport by code")
    void testGetAirportByCode_Success() throws Exception {
        // Arrange
        AirportDTO airport = AirportDTO.builder()
                .iata("CGK")
                .name("Soekarno-Hatta International Airport")
                .city("Jakarta")
                .countryName("Indonesia")
                .build();

        when(airportService.getAirportByCode("CGK")).thenReturn(airport);

        // Act & Assert
        mockMvc.perform(get("/api/airports/CGK")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Airport retrieved successfully"))
                .andExpect(jsonPath("$.data.iata").value("CGK"))
                .andExpect(jsonPath("$.data.name").value("Soekarno-Hatta International Airport"));
    }

    @Test
    @DisplayName("GET /api/airports/{code} - Should return 404 when airport not found")
    void testGetAirportByCode_NotFound() throws Exception {
        // Arrange
        when(airportService.getAirportByCode("XXX")).thenReturn(null);

        // Act & Assert
        mockMvc.perform(get("/api/airports/XXX")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Airport not found"));
    }

    @Test
    @DisplayName("GET /api/airports/search - Should search airports")
    void testSearchAirports_Success() throws Exception {
        // Arrange
        AirportDTO airport = AirportDTO.builder()
                .iata("CGK")
                .name("Soekarno-Hatta International Airport")
                .city("Jakarta")
                .countryName("Indonesia")
                .build();

        List<AirportDTO> airports = Arrays.asList(airport);

        when(airportService.searchAirports("Jakarta")).thenReturn(airports);

        // Act & Assert
        mockMvc.perform(get("/api/airports/search")
                .param("query", "Jakarta")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Airports search completed"))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].city").value("Jakarta"));
    }

    @Test
    @DisplayName("GET /api/airports/search - Should handle exceptions")
    void testSearchAirports_Exception() throws Exception {
        // Arrange
        when(airportService.searchAirports(anyString()))
                .thenThrow(new RuntimeException("Database error"));

        // Act & Assert
        mockMvc.perform(get("/api/airports/search")
                .param("query", "test")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Database error"));
    }
}

