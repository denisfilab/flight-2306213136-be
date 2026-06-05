package apap.ti._5.flight_2306213136_be.restcontroller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import apap.ti._5.flight_2306213136_be.dto.BaseResponseDTO;
import apap.ti._5.flight_2306213136_be.dto.airline.ReadAirlineDTO;
import apap.ti._5.flight_2306213136_be.repository.AirlineRepository;
import apap.ti._5.flight_2306213136_be.model.Airline;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/airlines")
public class AirlineController {

    private final AirlineRepository airlineRepository;

    public AirlineController(AirlineRepository airlineRepository) {
        this.airlineRepository = airlineRepository;
    }

    @GetMapping("/active")
    public ResponseEntity<BaseResponseDTO<List<ReadAirlineDTO>>> getActiveAirlines() {
        var baseResponseDTO = new BaseResponseDTO<List<ReadAirlineDTO>>();
        
        List<Airline> airlines = airlineRepository.findAllAirlines();
        List<ReadAirlineDTO> airlineDTOs = airlines.stream()
            .map(airline -> ReadAirlineDTO.builder()
                .id(airline.getId())
                .name(airline.getName())
                .country(airline.getCountry())
                .build())
            .collect(Collectors.toList());

        baseResponseDTO.setStatus(HttpStatus.OK.value());
        baseResponseDTO.setData(airlineDTOs);
        baseResponseDTO.setMessage("Active airlines retrieved successfully");
        baseResponseDTO.setTimestamp(LocalDateTime.now());

        return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    }
}


