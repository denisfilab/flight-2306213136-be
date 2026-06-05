package apap.ti._5.flight_2306213136_be.restcontroller;

import apap.ti._5.flight_2306213136_be.dto.BaseResponseDTO;
import apap.ti._5.flight_2306213136_be.dto.passenger.ReadPassengerDTO;
import apap.ti._5.flight_2306213136_be.model.Passenger;
import apap.ti._5.flight_2306213136_be.repository.PassengerRepository;
import apap.ti._5.flight_2306213136_be.restservice.DashboardService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/passengers")
public class PassengerController extends BaseController {

    private final PassengerRepository passengerRepository;

    public PassengerController(DashboardService dashboardService, PassengerRepository passengerRepository) {
        super(dashboardService);
        this.passengerRepository = passengerRepository;
    }

    @GetMapping("/all")
    public ResponseEntity<BaseResponseDTO<List<ReadPassengerDTO>>> getAllPassengers() {
        try {
            List<ReadPassengerDTO> passengers = passengerRepository.findAll().stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());

            return ResponseEntity.ok(BaseResponseDTO.<List<ReadPassengerDTO>>builder()
                    .status(HttpStatus.OK.value())
                    .data(passengers)
                    .message("Passengers retrieved successfully")
                    .timestamp(LocalDateTime.now())
                    .build());
        } catch (Exception e) {
            return handleException(e);
        }
    }

    private ReadPassengerDTO convertToDTO(Passenger passenger) {
        return ReadPassengerDTO.builder()
                .id(passenger.getId())
                .fullName(passenger.getFullName())
                .birthDate(passenger.getBirthDate())
                .gender(passenger.getGender())
                .genderText(getGenderText(passenger.getGender()))
                .idPassport(passenger.getIdPassport())
                .build();
    }

    private String getGenderText(Integer gender) {
        if (gender == null) return "Unknown";
        return switch (gender) {
            case 1 -> "Male";
            case 2 -> "Female";
            case 3 -> "Other";
            default -> "Unknown";
        };
    }
}

