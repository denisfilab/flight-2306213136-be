package apap.ti._5.flight_2306213136_be.dto.passenger;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReadPassengerDTO {
    private UUID id;
    private String fullName;
    private LocalDate birthDate;
    private Integer gender; // 1=Male, 2=Female, 3=Other
    private String genderText;
    private String idPassport;
}

