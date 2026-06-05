package apap.ti._5.flight_2306213136_be.restservice;

import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import apap.ti._5.flight_2306213136_be.repository.AirlineRepository;
import apap.ti._5.flight_2306213136_be.repository.AirplaneRepository;
import apap.ti._5.flight_2306213136_be.repository.FlightRepository;
import apap.ti._5.flight_2306213136_be.dto.airplane.CreateAirplaneRequestDTO;
import apap.ti._5.flight_2306213136_be.dto.airplane.CreateAirplaneResponseDTO;
import apap.ti._5.flight_2306213136_be.dto.airplane.ReadAirplaneDTO;
import apap.ti._5.flight_2306213136_be.dto.airline.ReadAirlineDTO;
import apap.ti._5.flight_2306213136_be.model.Airline;
import apap.ti._5.flight_2306213136_be.model.Airplane;


@Service
public class AirplaneServiceImpl implements AirplaneService {

    private final AirplaneRepository airplaneRepository;
    private final AirlineRepository airlineRepository;
    private final FlightRepository flightRepository;
    private final FlightService flightService;

    public AirplaneServiceImpl(
            AirplaneRepository airplaneRepository,
            AirlineRepository airlineRepository,
            FlightRepository flightRepository,
            FlightService flightService
    ) {
        this.airplaneRepository = airplaneRepository;
        this.airlineRepository = airlineRepository;
        this.flightRepository = flightRepository;
        this.flightService = flightService;
    }

    @Override
    public List<ReadAirplaneDTO> getAllAirplanes() {
        List<Airplane> airplanes = airplaneRepository.findAllIncludingDeleted();
        return airplanes.stream()
            .map(airplane -> ReadAirplaneDTO.builder()
                .id(airplane.getId())
                .airlineDTO(
                    ReadAirlineDTO.builder()
                        .id(airplane.getAirline().getId())
                        .name(airplane.getAirline().getName())
                        .country(airplane.getAirline().getCountry())
                        .build()
                )
                .model(airplane.getModel())
                .seatCapacity(airplane.getSeatCapacity())
                .manufactureYear(airplane.getManufactureYear())
                .isDeleted(airplane.getIsDeleted())
                .createdAt(airplane.getCreatedAt())
                .updatedAt(airplane.getUpdatedAt())
                .build())
            .collect(Collectors.toList());
    }

    @Override
    public CreateAirplaneResponseDTO createAirplane(CreateAirplaneRequestDTO request) {
        // Validate airline exists
        Airline airline = airlineRepository.findById(request.getAirlineId())
            .orElseThrow(() -> new RuntimeException("Airline not found"));

        // Generate unique registration number
        String registrationNumber = generateRegistrationNumber(request.getAirlineId());
        
        // Create airplane entity
        Airplane airplane = Airplane.builder()
            .id(registrationNumber)
            .airline(airline)
            .model(request.getModel())
            .seatCapacity(request.getSeatCapacity())
            .manufactureYear(request.getManufactureYear())
            .isDeleted(false)
            .build();

        // Save to database
        Airplane savedAirplane = airplaneRepository.save(airplane);

        // Return response
        return CreateAirplaneResponseDTO.builder()
            .id(savedAirplane.getId())
            .airlineId(savedAirplane.getAirline().getId())
            .model(savedAirplane.getModel())
            .seatCapacity(savedAirplane.getSeatCapacity())
            .manufactureYear(savedAirplane.getManufactureYear())
            .build();
    }

    private String generateRegistrationNumber(String airlineId) {
        Random random = new Random();
        String registrationNumber;
        int attempts = 0;
        int maxAttempts = 100;

        do {
            // Generate 3 random uppercase letters
            String randomChars = random.ints(3, 'A', 'Z' + 1)
                .mapToObj(i -> String.valueOf((char) i))
                .collect(Collectors.joining());
            
            registrationNumber = airlineId + "-" + randomChars;
            attempts++;

            if (attempts >= maxAttempts) {
                throw new RuntimeException("Unable to generate unique registration number after " + maxAttempts + " attempts");
            }
        } while (airplaneRepository.existsById(registrationNumber));

        return registrationNumber;
    }

    @Override
    public void deleteAirplane(String id) {
        Airplane airplane = airplaneRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Airplane not found"));

        if (airplane.getIsDeleted()) {
            throw new RuntimeException("Airplane is already inactive");
        }

        long activeFlightCount = flightRepository.countActiveFlightsByAirplane(id);
        if (activeFlightCount > 0) {
            throw new RuntimeException("Cannot deactivate airplane. It is currently being used in " + activeFlightCount + " active flight(s) with status Scheduled, In Flight, or Delayed");
        }

        // Cancel all flights associated with this airplane and their Unpaid bookings
        flightService.cancelFlightsByAirplane(id);

        airplane.setIsDeleted(true);
        airplaneRepository.save(airplane);
    }
}

