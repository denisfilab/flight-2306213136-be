package apap.ti._5.flight_2306213136_be.dto.booking;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReadBookingDetailDTO {
    private String id; // Booking code
    private String flightId;
    private String flightNumber;
    private String route; // Origin - Destination
    private String classType; // Economy, Business, First
    private Integer classFlightId;
    private String contactEmail;
    private String contactPhone;
    private Integer passengerCount;
    private BigDecimal totalPrice;
    private Integer status; // 1=Unpaid, 2=Paid, 3=Cancelled, 4=Rescheduled
    private String statusText;
    private Boolean isDeleted;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Flight details
    private String originAirportCode;
    private String destinationAirportCode;
    private LocalDateTime departureTime;
    private LocalDateTime arrivalTime;
    private String airplaneModel;
    private String terminal;
    private String gate;
    private Integer baggageAllowance;
    private Integer flightStatus;
    private String flightStatusText;
    private Boolean flightIsDeleted;
    
    // Class flight details
    private BigDecimal classPrice;
    private Integer availableSeats;
    
    // Passenger details with seats
    private List<PassengerSeatDTO> passengers;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PassengerSeatDTO {
        private String passengerId;
        private String fullName;
        private String birthDate;
        private Integer gender;
        private String genderText;
        private String idPassport;
        private Integer seatId;
        private String seatCode;
    }
}

