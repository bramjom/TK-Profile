package apap.ti._5.flight_2306213136_be.restcontroller;

import apap.ti._5.flight_2306213136_be.model.Airline;
import apap.ti._5.flight_2306213136_be.repository.AirlineRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AirlineController.class)
@DisplayName("Airline Controller Tests")
class AirlineControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AirlineRepository airlineRepository;

    @Test
    @DisplayName("GET /api/airlines/active - Should return all active airlines")
    void testGetActiveAirlines_Success() throws Exception {
        // Arrange
        Airline airline1 = new Airline();
        airline1.setId("GA");
        airline1.setName("Garuda Indonesia");
        airline1.setCountry("Indonesia");

        Airline airline2 = new Airline();
        airline2.setId("QZ");
        airline2.setName("AirAsia");
        airline2.setCountry("Indonesia");

        List<Airline> airlines = Arrays.asList(airline1, airline2);

        when(airlineRepository.findAllAirlines()).thenReturn(airlines);

        // Act & Assert
        mockMvc.perform(get("/api/airlines/active")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Active airlines retrieved successfully"))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0].id").value("GA"))
                .andExpect(jsonPath("$.data[0].name").value("Garuda Indonesia"))
                .andExpect(jsonPath("$.data[1].id").value("QZ"));
    }

    @Test
    @DisplayName("GET /api/airlines/active - Should return empty list when no airlines")
    void testGetActiveAirlines_EmptyList() throws Exception {
        // Arrange
        when(airlineRepository.findAllAirlines()).thenReturn(Arrays.asList());

        // Act & Assert
        mockMvc.perform(get("/api/airlines/active")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data.length()").value(0));
    }
}

