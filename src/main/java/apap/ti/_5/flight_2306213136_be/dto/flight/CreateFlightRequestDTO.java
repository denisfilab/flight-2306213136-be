package apap.ti._5.flight_2306213136_be.dto.flight;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateFlightRequestDTO {
    @NotBlank(message = "Airline ID is required")
    private String airlineId;
    
    @NotBlank(message = "Airplane ID is required")
    private String airplaneId;
    
    @NotBlank(message = "Origin airport code is required")
    @Size(min = 3, max = 5, message = "Airport code must be 3-5 characters")
    private String originAirportCode;
    
    @NotBlank(message = "Destination airport code is required")
    @Size(min = 3, max = 5, message = "Airport code must be 3-5 characters")
    private String destinationAirportCode;
    
    @NotNull(message = "Departure time is required")
    private LocalDateTime departureTime;
    
    @NotNull(message = "Arrival time is required")
    private LocalDateTime arrivalTime;
    
    @NotBlank(message = "Terminal is required")
    private String terminal;
    
    @NotBlank(message = "Gate is required")
    private String gate;
    
    @NotNull(message = "Baggage allowance is required")
    @Min(value = 0, message = "Baggage allowance must be at least 0")
    private Integer baggageAllowance;
    
    private String facilities;
    
    @NotNull(message = "At least one class is required")
    @Size(min = 1, message = "At least one class is required")
    private List<CreateClassFlightDTO> classes;
}

