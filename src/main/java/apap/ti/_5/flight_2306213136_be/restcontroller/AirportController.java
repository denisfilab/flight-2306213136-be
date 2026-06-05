package apap.ti._5.flight_2306213136_be.restcontroller;

import apap.ti._5.flight_2306213136_be.dto.BaseResponseDTO;
import apap.ti._5.flight_2306213136_be.dto.airport.AirportDTO;
import apap.ti._5.flight_2306213136_be.restservice.AirportService;
import apap.ti._5.flight_2306213136_be.restservice.DashboardService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/airports")
public class AirportController extends BaseController {

    private final AirportService airportService;

    public AirportController(DashboardService dashboardService, AirportService airportService) {
        super(dashboardService);
        this.airportService = airportService;
    }

    @GetMapping("/all")
    public ResponseEntity<BaseResponseDTO<List<AirportDTO>>> getAllAirports() {
        try {
            List<AirportDTO> airports = airportService.getAllAirports();
            
            return ResponseEntity.ok(BaseResponseDTO.<List<AirportDTO>>builder()
                    .status(HttpStatus.OK.value())
                    .data(airports)
                    .message("Airports retrieved successfully")
                    .timestamp(LocalDateTime.now())
                    .build());
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @GetMapping("/{code}")
    public ResponseEntity<BaseResponseDTO<AirportDTO>> getAirportByCode(@PathVariable String code) {
        try {
            AirportDTO airport = airportService.getAirportByCode(code);
            
            if (airport == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(BaseResponseDTO.<AirportDTO>builder()
                                .status(HttpStatus.NOT_FOUND.value())
                                .message("Airport not found")
                                .timestamp(LocalDateTime.now())
                                .build());
            }
            
            return ResponseEntity.ok(BaseResponseDTO.<AirportDTO>builder()
                    .status(HttpStatus.OK.value())
                    .data(airport)
                    .message("Airport retrieved successfully")
                    .timestamp(LocalDateTime.now())
                    .build());
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @GetMapping("/search")
    public ResponseEntity<BaseResponseDTO<List<AirportDTO>>> searchAirports(@RequestParam String query) {
        try {
            List<AirportDTO> airports = airportService.searchAirports(query);
            
            return ResponseEntity.ok(BaseResponseDTO.<List<AirportDTO>>builder()
                    .status(HttpStatus.OK.value())
                    .data(airports)
                    .message("Airports search completed")
                    .timestamp(LocalDateTime.now())
                    .build());
        } catch (Exception e) {
            return handleException(e);
        }
    }
}

