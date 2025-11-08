package apap.ti._5.flight_2306213136_be.restcontroller;

import apap.ti._5.flight_2306213136_be.model.Passenger;
import apap.ti._5.flight_2306213136_be.repository.PassengerRepository;
import apap.ti._5.flight_2306213136_be.restservice.DashboardService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PassengerController.class)
@DisplayName("Passenger Controller Tests")
class PassengerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PassengerRepository passengerRepository;

    @MockitoBean
    private DashboardService dashboardService;

    @Test
    @DisplayName("GET /api/passengers/all - Should return all passengers")
    void testGetAllPassengers_Success() throws Exception {
        // Arrange
        Passenger passenger1 = new Passenger();
        passenger1.setId(UUID.randomUUID());
        passenger1.setFullName("John Doe");
        passenger1.setBirthDate(LocalDate.of(1990, 5, 15));
        passenger1.setGender(1);
        passenger1.setIdPassport("A12345678");

        Passenger passenger2 = new Passenger();
        passenger2.setId(UUID.randomUUID());
        passenger2.setFullName("Jane Smith");
        passenger2.setBirthDate(LocalDate.of(1992, 8, 20));
        passenger2.setGender(2);
        passenger2.setIdPassport("B98765432");

        List<Passenger> passengers = Arrays.asList(passenger1, passenger2);

        when(passengerRepository.findAll()).thenReturn(passengers);

        // Act & Assert
        mockMvc.perform(get("/api/passengers/all")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Passengers retrieved successfully"))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0].fullName").value("John Doe"))
                .andExpect(jsonPath("$.data[0].genderText").value("Male"))
                .andExpect(jsonPath("$.data[1].fullName").value("Jane Smith"))
                .andExpect(jsonPath("$.data[1].genderText").value("Female"));
    }

    @Test
    @DisplayName("GET /api/passengers/all - Should return empty list")
    void testGetAllPassengers_EmptyList() throws Exception {
        // Arrange
        when(passengerRepository.findAll()).thenReturn(Arrays.asList());

        // Act & Assert
        mockMvc.perform(get("/api/passengers/all")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data.length()").value(0));
    }

    @Test
    @DisplayName("GET /api/passengers/all - Should handle exceptions")
    void testGetAllPassengers_Exception() throws Exception {
        // Arrange
        when(passengerRepository.findAll()).thenThrow(new RuntimeException("Database error"));

        // Act & Assert
        mockMvc.perform(get("/api/passengers/all")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Database error"));
    }
}

