package apap.ti._5.flight_2306213136_be.dto.airplane;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateAirplaneRequestDTO {
    @NotBlank(message = "Airline ID is required")
    private String airlineId;

    @NotBlank(message = "Model is required")
    private String model;

    @Min(value = 1, message = "Seat capacity must be greater than 0")
    private Integer seatCapacity;

    @Min(value = 1900, message = "Manufacture year must be at least 1900")
    @Max(value = 2025, message = "Manufacture year cannot be in the far future")
    private Integer manufactureYear;
}

