package apap.ti._5.flight_2306213136_be.dto.airplane;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;

import apap.ti._5.flight_2306213136_be.dto.airline.ReadAirlineDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class ReadAirplaneDTO {
    private String id;
    private ReadAirlineDTO airlineDTO;
    private String model;
    private Integer seatCapacity;    
    private Integer manufactureYear;
    private Boolean isDeleted;
    @JsonFormat(shape = JsonFormat.Shape.STRING, timezone = "Asia/Jakarta")
    private LocalDateTime createdAt;
    @JsonFormat(shape = JsonFormat.Shape.STRING, timezone = "Asia/Jakarta")
    private LocalDateTime updatedAt;
}
