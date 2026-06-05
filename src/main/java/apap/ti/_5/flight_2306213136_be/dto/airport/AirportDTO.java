package apap.ti._5.flight_2306213136_be.dto.airport;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AirportDTO {
    private String fs;          // IATA code
    private String iata;        // IATA code
    private String icao;        // ICAO code
    private String name;        // Airport name
    private String city;        // City
    private String countryCode; // Country code
    private String countryName; // Country name
    private String regionName;  // Region
    private String timeZoneRegionName; // Timezone
    private Double latitude;    // Latitude
    private Double longitude;   // Longitude
}

