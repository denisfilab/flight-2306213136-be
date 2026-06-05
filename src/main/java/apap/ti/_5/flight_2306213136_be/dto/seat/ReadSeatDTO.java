package apap.ti._5.flight_2306213136_be.dto.seat;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReadSeatDTO {
    private Integer id;
    private String seatCode;
    private Boolean isBooked;
    private String passengerName; // Null if not booked
}

