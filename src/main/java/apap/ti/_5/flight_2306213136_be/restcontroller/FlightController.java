package apap.ti._5.flight_2306213136_be.restcontroller;

import apap.ti._5.flight_2306213136_be.dto.BaseResponseDTO;
import apap.ti._5.flight_2306213136_be.dto.flight.CreateFlightRequestDTO;
import apap.ti._5.flight_2306213136_be.dto.flight.ReadFlightDTO;
import apap.ti._5.flight_2306213136_be.dto.flight.UpdateFlightRequestDTO;
import apap.ti._5.flight_2306213136_be.restservice.FlightService;
import apap.ti._5.flight_2306213136_be.restservice.DashboardService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/flights")
public class FlightController extends BaseController {

    private final FlightService flightService;

    public FlightController(DashboardService dashboardService, FlightService flightService) {
        super(dashboardService);
        this.flightService = flightService;
    }

    @GetMapping("/all")
    public ResponseEntity<BaseResponseDTO<List<ReadFlightDTO>>> getAllFlights(
            @RequestParam(required = false) String origin,
            @RequestParam(required = false) String destination,
            @RequestParam(required = false) String airlineId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Boolean includeInactive
    ) {
        try {
            List<ReadFlightDTO> flights = flightService.getAllFlights(origin, destination, airlineId, status, includeInactive);
            
            return ResponseEntity.ok(BaseResponseDTO.<List<ReadFlightDTO>>builder()
                    .status(HttpStatus.OK.value())
                    .data(flights)
                    .message("Flights retrieved successfully")
                    .timestamp(LocalDateTime.now())
                    .build());
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<BaseResponseDTO<ReadFlightDTO>> getFlightById(@PathVariable String id) {
        try {
            ReadFlightDTO flight = flightService.getFlightById(id);
            
            return ResponseEntity.ok(BaseResponseDTO.<ReadFlightDTO>builder()
                    .status(HttpStatus.OK.value())
                    .data(flight)
                    .message("Flight retrieved successfully")
                    .timestamp(LocalDateTime.now())
                    .build());
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @PostMapping("/create")
    public ResponseEntity<BaseResponseDTO<ReadFlightDTO>> createFlight(@Valid @RequestBody CreateFlightRequestDTO dto) {
        try {
            ReadFlightDTO flight = flightService.createFlight(dto);
            
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(BaseResponseDTO.<ReadFlightDTO>builder()
                            .status(HttpStatus.CREATED.value())
                            .data(flight)
                            .message("Flight created successfully")
                            .timestamp(LocalDateTime.now())
                            .build());
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @PutMapping("/{id}/update")
    public ResponseEntity<BaseResponseDTO<ReadFlightDTO>> updateFlight(
            @PathVariable String id,
            @Valid @RequestBody UpdateFlightRequestDTO dto
    ) {
        try {
            ReadFlightDTO flight = flightService.updateFlight(id, dto);
            
            return ResponseEntity.ok(BaseResponseDTO.<ReadFlightDTO>builder()
                    .status(HttpStatus.OK.value())
                    .data(flight)
                    .message("Flight updated successfully")
                    .timestamp(LocalDateTime.now())
                    .build());
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @PostMapping("/{id}/delete")
    public ResponseEntity<BaseResponseDTO<Void>> cancelFlight(@PathVariable String id) {
        try {
            flightService.cancelFlight(id);
            
            return ResponseEntity.ok(BaseResponseDTO.<Void>builder()
                    .status(HttpStatus.OK.value())
                    .data(null)
                    .message("Flight cancelled successfully")
                    .timestamp(LocalDateTime.now())
                    .build());
        } catch (Exception e) {
            return handleException(e);
        }
    }
}

