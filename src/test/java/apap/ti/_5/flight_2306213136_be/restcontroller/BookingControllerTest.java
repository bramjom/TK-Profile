package apap.ti._5.flight_2306213136_be.restcontroller;

import apap.ti._5.flight_2306213136_be.dto.booking.*;
import apap.ti._5.flight_2306213136_be.restservice.BookingService;
import apap.ti._5.flight_2306213136_be.restservice.DashboardService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookingController.class)
@DisplayName("Booking Controller Tests")
class BookingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BookingService bookingService;

    @MockitoBean
    private DashboardService dashboardService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("GET /api/bookings/all - Should return all bookings")
    void testGetAllBookings_Success() throws Exception {
        // Arrange
        ReadBookingDTO booking = ReadBookingDTO.builder()
                .id("BKG-001")
                .flightNumber("GA-CGK-001")
                .status(1)
                .statusText("Unpaid")
                .build();

        List<ReadBookingDTO> bookings = Arrays.asList(booking);

        when(bookingService.getAllBookings(null, null, null)).thenReturn(bookings);

        // Act & Assert
        mockMvc.perform(get("/api/bookings/all")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Bookings retrieved successfully"))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0].id").value("BKG-001"));
    }

    @Test
    @DisplayName("GET /api/bookings/all - Should filter bookings")
    void testGetAllBookings_WithFilters() throws Exception {
        // Arrange
        ReadBookingDTO booking = ReadBookingDTO.builder()
                .id("BKG-001")
                .flightNumber("GA-CGK-001")
                .status(2)
                .statusText("Paid")
                .build();

        List<ReadBookingDTO> bookings = Arrays.asList(booking);

        when(bookingService.getAllBookings("GA-CGK-001", 2, false)).thenReturn(bookings);

        // Act & Assert
        mockMvc.perform(get("/api/bookings/all")
                .param("flightId", "GA-CGK-001")
                .param("status", "2")
                .param("includeInactive", "false")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].status").value(2));
    }

    @Test
    @DisplayName("GET /api/bookings/{id} - Should return booking by ID")
    void testGetBookingById_Success() throws Exception {
        // Arrange
        ReadBookingDTO booking = ReadBookingDTO.builder()
                .id("BKG-001")
                .flightNumber("GA-CGK-001")
                .status(1)
                .build();

        when(bookingService.getBookingById("BKG-001")).thenReturn(booking);

        // Act & Assert
        mockMvc.perform(get("/api/bookings/BKG-001")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data.id").value("BKG-001"));
    }

    @Test
    @DisplayName("GET /api/bookings/{id}/detail - Should return detailed booking")
    void testGetBookingDetailById_Success() throws Exception {
        // Arrange
        ReadBookingDetailDTO booking = ReadBookingDetailDTO.builder()
                .id("BKG-001")
                .build();

        when(bookingService.getBookingDetailById("BKG-001")).thenReturn(booking);

        // Act & Assert
        mockMvc.perform(get("/api/bookings/BKG-001/detail")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Booking detail retrieved successfully"))
                .andExpect(jsonPath("$.data.id").value("BKG-001"));
    }

    @Test
    @DisplayName("POST /api/bookings/create - Should create booking successfully")
    void testCreateBooking_Success() throws Exception {
        // Arrange
        CreateBookingRequestDTO request = CreateBookingRequestDTO.builder()
                .flightId("GA-CGK-001")
                .classFlightId(1)
                .contactEmail("test@example.com")
                .contactPhone("+62812345678")
                .passengerCount(2)
                .passengerIds(Arrays.asList(
                        java.util.UUID.randomUUID(),
                        java.util.UUID.randomUUID()
                ))
                .seatIds(Arrays.asList(101, 102))
                .build();

        ReadBookingDTO response = ReadBookingDTO.builder()
                .id("BKG-001")
                .status(1)
                .build();

        when(bookingService.createBooking(any(CreateBookingRequestDTO.class))).thenReturn(response);

        // Act & Assert
        mockMvc.perform(post("/api/bookings/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value(201))
                .andExpect(jsonPath("$.message").value("Booking created successfully"))
                .andExpect(jsonPath("$.data.id").value("BKG-001"));
    }

    @Test
    @DisplayName("POST /api/bookings/create-two-way - Should create round-trip booking")
    void testCreateTwoWayBooking_Success() throws Exception {
        // Arrange
        CreateTwoWayBookingRequestDTO request = CreateTwoWayBookingRequestDTO.builder()
                .contactEmail("test@example.com")
                .contactPhone("+62812345678")
                .passengerCount(2)
                .passengerIds(Arrays.asList(
                        java.util.UUID.randomUUID(),
                        java.util.UUID.randomUUID()
                ))
                .departureFlightId("GA-CGK-001")
                .departureClassFlightId(1)
                .departureSeatIds(Arrays.asList(101, 102))
                .returnFlightId("GA-DPS-002")
                .returnClassFlightId(2)
                .returnSeatIds(Arrays.asList(201, 202))
                .build();

        ReadBookingDTO booking1 = ReadBookingDTO.builder().id("BKG-001").build();
        ReadBookingDTO booking2 = ReadBookingDTO.builder().id("BKG-002").build();
        List<ReadBookingDTO> response = Arrays.asList(booking1, booking2);

        when(bookingService.createTwoWayBooking(any(CreateTwoWayBookingRequestDTO.class)))
                .thenReturn(response);

        // Act & Assert
        mockMvc.perform(post("/api/bookings/create-two-way")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value(201))
                .andExpect(jsonPath("$.message").value("Two-way booking created successfully"))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data.length()").value(2));
    }

    @Test
    @DisplayName("PUT /api/bookings/{id}/update - Should update booking successfully")
    void testUpdateBooking_Success() throws Exception {
        // Arrange
        UpdateBookingRequestDTO request = UpdateBookingRequestDTO.builder()
                .contactEmail("updated@example.com")
                .contactPhone("+62812345679")
                .classFlightId(2)
                .passengerIds(Arrays.asList(
                        java.util.UUID.randomUUID(),
                        java.util.UUID.randomUUID()
                ))
                .seatIds(Arrays.asList(103, 104))
                .build();

        ReadBookingDTO response = ReadBookingDTO.builder()
                .id("BKG-001")
                .build();

        when(bookingService.updateBooking(eq("BKG-001"), any(UpdateBookingRequestDTO.class)))
                .thenReturn(response);

        // Act & Assert
        mockMvc.perform(put("/api/bookings/BKG-001/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Booking updated successfully"));
    }

    @Test
    @DisplayName("POST /api/bookings/{id}/cancel - Should cancel booking")
    void testCancelBooking_Success() throws Exception {
        // Arrange
        doNothing().when(bookingService).cancelBooking("BKG-001");

        // Act & Assert
        mockMvc.perform(post("/api/bookings/BKG-001/cancel")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Booking cancelled successfully"));
    }

    @Test
    @DisplayName("POST /api/bookings/{id}/delete - Should delete booking")
    void testDeleteBooking_Success() throws Exception {
        // Arrange
        doNothing().when(bookingService).cancelBooking("BKG-001");

        // Act & Assert
        mockMvc.perform(post("/api/bookings/BKG-001/delete")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Booking cancelled successfully"));
    }

    @Test
    @DisplayName("GET /api/bookings/statistics - Should return booking statistics")
    void testGetBookingStatistics_Success() throws Exception {
        // Arrange
        BookingStatisticsDTO stats = BookingStatisticsDTO.builder()
                .month(11)
                .year(2024)
                .totalBookings(150)
                .totalRevenue(BigDecimal.valueOf(450000000))
                .topFlightId("GA-CGK-001")
                .topFlightBookings(25)
                .build();

        when(bookingService.getBookingStatistics(11, 2024)).thenReturn(stats);

        // Act & Assert
        mockMvc.perform(get("/api/bookings/statistics")
                .param("month", "11")
                .param("year", "2024")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Booking statistics retrieved successfully"))
                .andExpect(jsonPath("$.data.month").value(11))
                .andExpect(jsonPath("$.data.year").value(2024))
                .andExpect(jsonPath("$.data.totalBookings").value(150))
                .andExpect(jsonPath("$.data.topFlightId").value("GA-CGK-001"));
    }

    @Test
    @DisplayName("GET /api/bookings/statistics - Should handle exceptions")
    void testGetBookingStatistics_Exception() throws Exception {
        // Arrange
        when(bookingService.getBookingStatistics(anyInt(), anyInt()))
                .thenThrow(new RuntimeException("Database error"));

        // Act & Assert
        mockMvc.perform(get("/api/bookings/statistics")
                .param("month", "11")
                .param("year", "2024")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Database error"));
    }
}

