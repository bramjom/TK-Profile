package apap.ti._5.flight_2306213136_be.restservice;

import apap.ti._5.flight_2306213136_be.dto.flight.ReadFlightDTO;

import java.util.List;

public interface FlightService {
    List<ReadFlightDTO> getAllFlights(String origin, String destination, String airlineId, Integer status, Boolean includeInactive);
    ReadFlightDTO getFlightById(String id);
}

