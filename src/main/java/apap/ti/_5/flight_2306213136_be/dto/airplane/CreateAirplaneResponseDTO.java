package apap.ti._5.flight_2306213136_be.dto.airplane;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateAirplaneResponseDTO {
    private String id;
    private String airlineId;
    private String model;
    private Integer seatCapacity;
    private Integer manufactureYear;
}

