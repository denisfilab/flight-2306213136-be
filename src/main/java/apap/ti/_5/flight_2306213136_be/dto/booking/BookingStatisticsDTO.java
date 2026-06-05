package apap.ti._5.flight_2306213136_be.dto.booking;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookingStatisticsDTO {
    private Integer month; // 1-12
    private Integer year;
    private Integer totalBookings; // Paid Unpaid only
    private BigDecimal totalRevenue; 
    private String topFlightId; 
    private Integer topFlightBookings;

    private List<FlightRevenueDTO> perFlight;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FlightRevenueDTO {
        private String flightId;
        private Integer bookingsCount; 
        private BigDecimal revenue;
    }
}


