package apap.ti._5.flight_2306213136_be.dto.booking;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReadBookingDTO {
    private String id; // Booking code
    private String flightId;
    private String flightNumber;
    private String route; // Origin - Destination
    private String classType; // Economy, Business, First
    private String contactEmail;
    private String contactPhone;
    private Integer passengerCount;
    private BigDecimal totalPrice;
    private Integer status; // 1=Unpaid, 2=Paid, 3=Cancelled, 4=Rescheduled
    private String statusText;
    private Boolean isDeleted;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

