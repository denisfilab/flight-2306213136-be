package apap.ti._5.flight_2306213136_be.restcontroller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import apap.ti._5.flight_2306213136_be.dto.BaseResponseDTO;
import apap.ti._5.flight_2306213136_be.dto.airplane.CreateAirplaneRequestDTO;
import apap.ti._5.flight_2306213136_be.dto.airplane.CreateAirplaneResponseDTO;
import apap.ti._5.flight_2306213136_be.dto.airplane.ReadAirplaneDTO;
import apap.ti._5.flight_2306213136_be.restservice.AirplaneService;
import jakarta.validation.Valid;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/airplanes")
public class AirplaneController {

    private final AirplaneService airplaneService;

    public AirplaneController(AirplaneService airplaneService) {
        this.airplaneService = airplaneService;
    }

    public static final String GET_ALL_AIRPLANES = "/all";
    public static final String CREATE_AIRPLANE = "/create";
    public static final String DELETE_AIRPLANE = "/{id}/delete";

    @GetMapping(GET_ALL_AIRPLANES)
    public ResponseEntity<BaseResponseDTO<List<ReadAirplaneDTO>>> getAllAirplanes() {
        var baseResponseDTO = new BaseResponseDTO<List<ReadAirplaneDTO>>();
        List<ReadAirplaneDTO> airplaneDTOs = airplaneService.getAllAirplanes();

        baseResponseDTO.setStatus(HttpStatus.OK.value());
        baseResponseDTO.setData(airplaneDTOs);
        baseResponseDTO.setMessage("Airplanes retrieved successfully");
        baseResponseDTO.setTimestamp(LocalDateTime.now());

        return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    }

    @PostMapping(CREATE_AIRPLANE)
    public ResponseEntity<BaseResponseDTO<CreateAirplaneResponseDTO>> createAirplane(
            @Valid @RequestBody CreateAirplaneRequestDTO request) {
        var baseResponseDTO = new BaseResponseDTO<CreateAirplaneResponseDTO>();
        
        try {
            CreateAirplaneResponseDTO response = airplaneService.createAirplane(request);
            baseResponseDTO.setStatus(HttpStatus.CREATED.value());
            baseResponseDTO.setData(response);
            baseResponseDTO.setMessage("Airplane registered successfully");
            baseResponseDTO.setTimestamp(LocalDateTime.now());

            return new ResponseEntity<>(baseResponseDTO, HttpStatus.CREATED);
        } catch (Exception e) {
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setData(null);
            baseResponseDTO.setMessage("Failed to register airplane: " + e.getMessage());
            baseResponseDTO.setTimestamp(LocalDateTime.now());

            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping(DELETE_AIRPLANE)
    public ResponseEntity<BaseResponseDTO<Void>> deleteAirplane(@PathVariable String id) {
        var baseResponseDTO = new BaseResponseDTO<Void>();
        
        try {
            airplaneService.deleteAirplane(id);
            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setData(null);
            baseResponseDTO.setMessage("Airplane deactivated successfully");
            baseResponseDTO.setTimestamp(LocalDateTime.now());

            return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
        } catch (Exception e) {
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setData(null);
            baseResponseDTO.setMessage(e.getMessage());
            baseResponseDTO.setTimestamp(LocalDateTime.now());

            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }
    }
}
