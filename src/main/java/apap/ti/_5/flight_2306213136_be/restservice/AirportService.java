package apap.ti._5.flight_2306213136_be.restservice;

import apap.ti._5.flight_2306213136_be.dto.airport.AirportDTO;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AirportService {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final Map<String, AirportDTO> airportCache = new ConcurrentHashMap<>();
    
    private static final String AIRPORT_API_URL = "https://api.flightstats.com/flex/airports/docs/v1/lts/samples/Airports_response.json";

    public AirportService() {
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
        loadAirports();
    }

    private void loadAirports() {
        try {
            String response = restTemplate.getForObject(AIRPORT_API_URL, String.class);
            JsonNode root = objectMapper.readTree(response);
            JsonNode airportsNode = root.get("airports");
            
            if (airportsNode != null && airportsNode.isArray()) {
                List<AirportDTO> airports = objectMapper.convertValue(
                    airportsNode, 
                    new TypeReference<List<AirportDTO>>() {}
                );
                
                for (AirportDTO airport : airports) {
                    String code = airport.getFs() != null ? airport.getFs() : airport.getIata();
                    if (code != null) {
                        airportCache.put(code, airport);
                    }
                }
                System.out.println("✓ Loaded " + airportCache.size() + " airports from external API");
            }
        } catch (Exception e) {
            System.err.println("Failed to load airports: " + e.getMessage());
            // Load fallback airports
            loadFallbackAirports();
        }
    }

    private void loadFallbackAirports() {
        // Common Indonesian and international airports as fallback
        List<AirportDTO> fallbackAirports = List.of(
            createAirport("CGK", "Soekarno-Hatta International Airport", "Jakarta", "ID", "Indonesia"),
            createAirport("SUB", "Juanda International Airport", "Surabaya", "ID", "Indonesia"),
            createAirport("DPS", "Ngurah Rai International Airport", "Denpasar", "ID", "Indonesia"),
            createAirport("BTH", "Hang Nadim International Airport", "Batam", "ID", "Indonesia"),
            createAirport("UPG", "Sultan Hasanuddin International Airport", "Makassar", "ID", "Indonesia"),
            createAirport("KNO", "Kualanamu International Airport", "Medan", "ID", "Indonesia"),
            createAirport("SIN", "Singapore Changi Airport", "Singapore", "SG", "Singapore"),
            createAirport("KUL", "Kuala Lumpur International Airport", "Kuala Lumpur", "MY", "Malaysia"),
            createAirport("BKK", "Suvarnabhumi Airport", "Bangkok", "TH", "Thailand"),
            createAirport("HAN", "Noi Bai International Airport", "Hanoi", "VN", "Vietnam"),
            createAirport("SGN", "Tan Son Nhat International Airport", "Ho Chi Minh City", "VN", "Vietnam"),
            createAirport("MNL", "Ninoy Aquino International Airport", "Manila", "PH", "Philippines"),
            createAirport("HKT", "Phuket International Airport", "Phuket", "TH", "Thailand"),
            createAirport("DXB", "Dubai International Airport", "Dubai", "AE", "United Arab Emirates"),
            createAirport("DOH", "Hamad International Airport", "Doha", "QA", "Qatar"),
            createAirport("LHR", "London Heathrow Airport", "London", "GB", "United Kingdom"),
            createAirport("LGW", "London Gatwick Airport", "London", "GB", "United Kingdom")
        );

        for (AirportDTO airport : fallbackAirports) {
            airportCache.put(airport.getFs(), airport);
        }
        System.out.println("✓ Loaded " + airportCache.size() + " fallback airports");
    }

    private AirportDTO createAirport(String code, String name, String city, String countryCode, String countryName) {
        return AirportDTO.builder()
                .fs(code)
                .iata(code)
                .name(name)
                .city(city)
                .countryCode(countryCode)
                .countryName(countryName)
                .build();
    }

    public AirportDTO getAirportByCode(String code) {
        return airportCache.get(code.toUpperCase());
    }

    public List<AirportDTO> getAllAirports() {
        return new ArrayList<>(airportCache.values());
    }

    public List<AirportDTO> searchAirports(String query) {
        String lowerQuery = query.toLowerCase();
        return airportCache.values().stream()
                .filter(airport -> 
                    airport.getFs().toLowerCase().contains(lowerQuery) ||
                    airport.getName().toLowerCase().contains(lowerQuery) ||
                    (airport.getCity() != null && airport.getCity().toLowerCase().contains(lowerQuery))
                )
                .toList();
    }
}

