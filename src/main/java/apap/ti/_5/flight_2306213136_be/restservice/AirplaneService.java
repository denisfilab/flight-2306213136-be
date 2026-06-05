package apap.ti._5.flight_2306213136_be.restservice;
import apap.ti._5.flight_2306213136_be.dto.airplane.CreateAirplaneRequestDTO;
import apap.ti._5.flight_2306213136_be.dto.airplane.CreateAirplaneResponseDTO;
import apap.ti._5.flight_2306213136_be.dto.airplane.ReadAirplaneDTO;

import java.util.List;

public interface AirplaneService {
    List<ReadAirplaneDTO> getAllAirplanes();
    CreateAirplaneResponseDTO createAirplane(CreateAirplaneRequestDTO request);
    void deleteAirplane(String id);
}
