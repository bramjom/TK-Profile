package apap.ti._5.flight_2306213136_be.restcontroller;

import apap.ti._5.flight_2306213136_be.model.ClassFlight;
import apap.ti._5.flight_2306213136_be.model.Seat;
import apap.ti._5.flight_2306213136_be.repository.SeatRepository;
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

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(SeatController.class)
@DisplayName("Seat Controller Tests")
class SeatControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SeatRepository seatRepository;

    @MockitoBean
    private DashboardService dashboardService;

    @Test
    @DisplayName("GET /api/seats/class/{classFlightId} - Should return available seats only")
    void testGetSeatsByClassFlight_AvailableOnly() throws Exception {
        // Arrange
        ClassFlight classFlight = new ClassFlight();
        classFlight.setId(1);

        Seat seat1 = new Seat();
        seat1.setId(101);
        seat1.setSeatCode("A1");
        seat1.setIsBooked(false);
        seat1.setClassFlight(classFlight);

        Seat seat2 = new Seat();
        seat2.setId(102);
        seat2.setSeatCode("A2");
        seat2.setIsBooked(true);
        seat2.setClassFlight(classFlight);

        List<Seat> allSeats = Arrays.asList(seat1, seat2);

        when(seatRepository.findAll()).thenReturn(allSeats);

        // Act & Assert
        mockMvc.perform(get("/api/seats/class/1")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Seats retrieved successfully"))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].seatCode").value("A1"))
                .andExpect(jsonPath("$.data[0].isBooked").value(false));
    }

    @Test
    @DisplayName("GET /api/seats/class/{classFlightId} - Should include booked seats when requested")
    void testGetSeatsByClassFlight_IncludeBooked() throws Exception {
        // Arrange
        ClassFlight classFlight = new ClassFlight();
        classFlight.setId(1);

        Seat seat1 = new Seat();
        seat1.setId(101);
        seat1.setSeatCode("A1");
        seat1.setIsBooked(false);
        seat1.setClassFlight(classFlight);

        Seat seat2 = new Seat();
        seat2.setId(102);
        seat2.setSeatCode("A2");
        seat2.setIsBooked(true);
        seat2.setClassFlight(classFlight);

        List<Seat> allSeats = Arrays.asList(seat1, seat2);

        when(seatRepository.findAll()).thenReturn(allSeats);

        // Act & Assert
        mockMvc.perform(get("/api/seats/class/1")
                .param("includeBooked", "true")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data.length()").value(2));
    }

    @Test
    @DisplayName("GET /api/seats/class/{classFlightId} - Should return empty list for non-existent class")
    void testGetSeatsByClassFlight_NoSeats() throws Exception {
        // Arrange
        ClassFlight classFlight = new ClassFlight();
        classFlight.setId(999);

        when(seatRepository.findAll()).thenReturn(Arrays.asList());

        // Act & Assert
        mockMvc.perform(get("/api/seats/class/999")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data.length()").value(0));
    }

    @Test
    @DisplayName("GET /api/seats/class/{classFlightId} - Should handle exceptions")
    void testGetSeatsByClassFlight_Exception() throws Exception {
        // Arrange
        when(seatRepository.findAll()).thenThrow(new RuntimeException("Database error"));

        // Act & Assert
        mockMvc.perform(get("/api/seats/class/1")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Database error"));
    }
}

