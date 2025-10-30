package apap.ti._5.flight_2306213136_be.restservice;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import apap.ti._5.flight_2306213136_be.dto.ReadDashboardDTO;
import apap.ti._5.flight_2306213136_be.repository.AirlineRepository;
import apap.ti._5.flight_2306213136_be.repository.BookingRepository;
import apap.ti._5.flight_2306213136_be.repository.FlightRepository;


@Service
public class DashboardServiceImpl implements DashboardService {

    @Autowired
    BookingRepository bookingRepository;

    @Autowired
    AirlineRepository airlineRepository;

    @Autowired
    FlightRepository flightRepository;

    @Override
    public ReadDashboardDTO getSummary() {
        ReadDashboardDTO summaryData = new ReadDashboardDTO();

        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        LocalDateTime endOfDay = startOfDay.plusDays(1);

        long bookingsToday = bookingRepository.countBookingsCreatedToday(startOfDay, endOfDay);
        long totalAirlines = airlineRepository.countAirline();
        long activeFlightsToday = flightRepository.countActiveFlight();
        
        summaryData.setActiveFlightsToday(activeFlightsToday);
        summaryData.setBookingsToday(bookingsToday);
        summaryData.setTotalAirlines(totalAirlines);

        return summaryData;
    }   

}