package apap.ti._5.flight_2306213136_be.restcontroller;

import apap.ti._5.flight_2306213136_be.dto.BaseResponseDTO;
import apap.ti._5.flight_2306213136_be.dto.seat.ReadSeatDTO;
import apap.ti._5.flight_2306213136_be.model.Seat;
import apap.ti._5.flight_2306213136_be.repository.SeatRepository;
import apap.ti._5.flight_2306213136_be.restservice.DashboardService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/seats")
public class SeatController extends BaseController {

    private final SeatRepository seatRepository;

    public SeatController(DashboardService dashboardService, SeatRepository seatRepository) {
        super(dashboardService);
        this.seatRepository = seatRepository;
    }

    @GetMapping("/class/{classFlightId}")
    public ResponseEntity<BaseResponseDTO<List<ReadSeatDTO>>> getSeatsByClassFlight(
            @PathVariable Integer classFlightId,
            @RequestParam(required = false, defaultValue = "false") Boolean includeBooked
    ) {
        try {
            List<ReadSeatDTO> seats = seatRepository.findAll().stream()
                    .filter(s -> s.getClassFlight().getId().equals(classFlightId))
                    .filter(s -> includeBooked || !s.getIsBooked())
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());

            return ResponseEntity.ok(BaseResponseDTO.<List<ReadSeatDTO>>builder()
                    .status(HttpStatus.OK.value())
                    .data(seats)
                    .message("Seats retrieved successfully")
                    .timestamp(LocalDateTime.now())
                    .build());
        } catch (Exception e) {
            return handleException(e);
        }
    }

    private ReadSeatDTO convertToDTO(Seat seat) {
        return ReadSeatDTO.builder()
                .id(seat.getId())
                .seatCode(seat.getSeatCode())
                .isBooked(seat.getIsBooked())
                .passengerName(seat.getPassenger() != null ? seat.getPassenger().getFullName() : null)
                .build();
    }
}

