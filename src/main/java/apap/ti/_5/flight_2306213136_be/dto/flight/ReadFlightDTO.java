package apap.ti._5.flight_2306213136_be.dto.flight;

import apap.ti._5.flight_2306213136_be.dto.airline.ReadAirlineDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReadFlightDTO {
    private String id;
    private ReadAirlineDTO airline;
    private String airplaneModel;
    private String originAirportCode;
    private String destinationAirportCode;
    private LocalDateTime departureTime;
    private LocalDateTime arrivalTime;
    private Long durationMinutes;
    private String terminal;
    private String gate;
    private Integer baggageAllowance;
    private String facilities;
    private Integer status;
    private String statusText;  
    private Boolean isDeleted;
    private List<ReadClassFlightDTO> classes;
}

