package apap.ti._5.flight_2306213136_be.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReadDashboardDTO {
    private long activeFlightsToday;
    private long bookingsToday;
    private long totalAirlines;
}
