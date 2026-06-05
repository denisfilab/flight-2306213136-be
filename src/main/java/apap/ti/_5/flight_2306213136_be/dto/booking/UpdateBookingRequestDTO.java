package apap.ti._5.flight_2306213136_be.dto.booking;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateBookingRequestDTO {
    @NotBlank(message = "Contact email is required")
    @Email(message = "Invalid email format")
    private String contactEmail;
    
    @NotBlank(message = "Contact phone is required")
    private String contactPhone;
    
    @NotNull(message = "Class flight ID is required")
    @Positive(message = "Class flight ID must be positive")
    private Integer classFlightId;
    
    @NotNull(message = "Passenger IDs are required")
    private List<UUID> passengerIds;
    
    @NotNull(message = "Seat IDs are required")
    private List<Integer> seatIds;
}

