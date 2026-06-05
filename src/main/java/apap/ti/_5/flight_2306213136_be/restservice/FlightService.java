package apap.ti._5.flight_2306213136_be.restservice;

import apap.ti._5.flight_2306213136_be.dto.flight.CreateFlightRequestDTO;
import apap.ti._5.flight_2306213136_be.dto.flight.ReadFlightDTO;
import apap.ti._5.flight_2306213136_be.dto.flight.UpdateFlightRequestDTO;

import java.util.List;

public interface FlightService {
    List<ReadFlightDTO> getAllFlights(String origin, String destination, String airlineId, Integer status, Boolean includeInactive);
    ReadFlightDTO getFlightById(String id);
    ReadFlightDTO createFlight(CreateFlightRequestDTO dto);
    ReadFlightDTO updateFlight(String id, UpdateFlightRequestDTO dto);
    void cancelFlight(String id);
    void cancelFlightsByAirplane(String airplaneId);
    void cancelFlightsByAirline(String airlineId);
}

