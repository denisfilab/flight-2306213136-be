package apap.ti._5.flight_2306213136_be.dto.airline;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReadAirlineDTO {
    private String id;       
    private String name;    
    private String country; 
}


