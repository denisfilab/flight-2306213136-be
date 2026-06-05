package apap.ti._5.flight_2306213136_be.dto.flight;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReadClassFlightDTO {
    private Integer id;
    private String classType;
    private Integer seatCapacity;
    private Integer availableSeats;
    private BigDecimal price;
}

