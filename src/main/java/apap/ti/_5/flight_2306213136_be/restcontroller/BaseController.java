package apap.ti._5.flight_2306213136_be.restcontroller;



import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import apap.ti._5.flight_2306213136_be.dto.BaseResponseDTO;
import apap.ti._5.flight_2306213136_be.dto.ReadDashboardDTO;
import apap.ti._5.flight_2306213136_be.restservice.DashboardService;

import java.time.LocalDateTime;



@RestController
@RequestMapping("/api")
public class BaseController {

    DashboardService dashboardService;

    public BaseController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    public static final String BASE_URL = "";


    @GetMapping(BASE_URL)
    public ResponseEntity<BaseResponseDTO<ReadDashboardDTO>> getSummary(
            ) {
        var baseResponseDTO = new BaseResponseDTO<ReadDashboardDTO>();
        
        ReadDashboardDTO summaryData = dashboardService.getSummary();
        baseResponseDTO.setStatus(HttpStatus.OK.value());
        baseResponseDTO.setData(summaryData);
        baseResponseDTO.setMessage("Dashboard summary data retrieved successfully");
        baseResponseDTO.setTimestamp(LocalDateTime.now());

        return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    }

    protected <T> ResponseEntity<BaseResponseDTO<T>> handleException(Exception e) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(BaseResponseDTO.<T>builder()
                        .status(HttpStatus.BAD_REQUEST.value())
                        .message(e.getMessage())
                        .timestamp(LocalDateTime.now())
                        .data(null)
                        .build());
    }
}
