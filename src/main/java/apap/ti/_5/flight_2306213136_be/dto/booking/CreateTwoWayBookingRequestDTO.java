package apap.ti._5.flight_2306213136_be.dto.booking;

import jakarta.validation.constraints.*;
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
public class CreateTwoWayBookingRequestDTO {
    @NotBlank(message = "Contact email is required")
    @Email(message = "Invalid email format")
    private String contactEmail;
    
    @NotBlank(message = "Contact phone is required")
    private String contactPhone;
    
    @NotNull(message = "Passenger count is required")
    @Min(value = 1, message = "At least 1 passenger is required")
    @Max(value = 10, message = "Maximum 10 passengers allowed")
    private Integer passengerCount;
    
    @NotNull(message = "Passenger IDs are required")
    @Size(min = 1, message = "At least one passenger is required")
    private List<UUID> passengerIds;
    
    // Departure flight details
    @NotBlank(message = "Departure flight ID is required")
    private String departureFlightId;
    
    @NotNull(message = "Departure class flight ID is required")
    private Integer departureClassFlightId;
    
    @NotNull(message = "Departure seat IDs are required")
    @Size(min = 1, message = "At least one seat is required for departure")
    private List<Integer> departureSeatIds;
    
    // Return flight details
    @NotBlank(message = "Return flight ID is required")
    private String returnFlightId;
    
    @NotNull(message = "Return class flight ID is required")
    private Integer returnClassFlightId;
    
    @NotNull(message = "Return seat IDs are required")
    @Size(min = 1, message = "At least one seat is required for return")
    private List<Integer> returnSeatIds;
}

