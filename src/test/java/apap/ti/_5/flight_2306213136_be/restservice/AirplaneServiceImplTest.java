package apap.ti._5.flight_2306213136_be.restservice;

import apap.ti._5.flight_2306213136_be.dto.airplane.CreateAirplaneRequestDTO;
import apap.ti._5.flight_2306213136_be.dto.airplane.CreateAirplaneResponseDTO;
import apap.ti._5.flight_2306213136_be.dto.airplane.ReadAirplaneDTO;
import apap.ti._5.flight_2306213136_be.model.Airline;
import apap.ti._5.flight_2306213136_be.model.Airplane;
import apap.ti._5.flight_2306213136_be.repository.AirlineRepository;
import apap.ti._5.flight_2306213136_be.repository.AirplaneRepository;
import apap.ti._5.flight_2306213136_be.repository.FlightRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AirplaneServiceImplTest {

    @Mock
    private AirplaneRepository airplaneRepository;

    @Mock
    private AirlineRepository airlineRepository;

    @Mock
    private FlightRepository flightRepository;

    @Mock
    private FlightService flightService;

    @InjectMocks
    private AirplaneServiceImpl airplaneService;

    private Airline testAirline;
    private Airplane testAirplane;

    @BeforeEach
    void setUp() {
        testAirline = Airline.builder()
                .id("GA")
                .name("Garuda Indonesia")
                .country("Indonesia")
                .build();

        testAirplane = Airplane.builder()
                .id("GA-ABC")
                .airline(testAirline)
                .model("Boeing 737")
                .seatCapacity(180)
                .manufactureYear(2020)
                .isDeleted(false)
                .build();
    }

    // ========== CREATE AIRPLANE TESTS ==========

    @Test
    void createAirplane_Success() {
        // Arrange
        CreateAirplaneRequestDTO request = new CreateAirplaneRequestDTO();
        request.setAirlineId("GA");
        request.setModel("Boeing 737");
        request.setSeatCapacity(180);
        request.setManufactureYear(2020);

        when(airlineRepository.findById("GA")).thenReturn(Optional.of(testAirline));
        when(airplaneRepository.existsById(anyString())).thenReturn(false);
        when(airplaneRepository.save(any(Airplane.class))).thenReturn(testAirplane);

        // Act
        CreateAirplaneResponseDTO result = airplaneService.createAirplane(request);

        // Assert
        assertNotNull(result);
        assertEquals("Boeing 737", result.getModel());
        assertEquals(180, result.getSeatCapacity());
        verify(airplaneRepository, times(1)).save(any(Airplane.class));
    }

    @Test
    void createAirplane_AirlineNotFound_ThrowsException() {
        // Arrange
        CreateAirplaneRequestDTO request = new CreateAirplaneRequestDTO();
        request.setAirlineId("INVALID");
        request.setModel("Boeing 737");
        request.setSeatCapacity(180);
        request.setManufactureYear(2020);

        when(airlineRepository.findById("INVALID")).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            airplaneService.createAirplane(request);
        });
        assertTrue(exception.getMessage().contains("Airline not found"));
        verify(airplaneRepository, never()).save(any(Airplane.class));
    }

    @Test
    void createAirplane_GeneratesUniqueRegistrationNumber() {
        // Arrange
        CreateAirplaneRequestDTO request = new CreateAirplaneRequestDTO();
        request.setAirlineId("GA");
        request.setModel("Boeing 737");
        request.setSeatCapacity(180);
        request.setManufactureYear(2020);

        when(airlineRepository.findById("GA")).thenReturn(Optional.of(testAirline));
        when(airplaneRepository.existsById(anyString()))
                .thenReturn(true)  // First attempt exists
                .thenReturn(false); // Second attempt is unique
        when(airplaneRepository.save(any(Airplane.class))).thenReturn(testAirplane);

        // Act
        CreateAirplaneResponseDTO result = airplaneService.createAirplane(request);

        // Assert
        assertNotNull(result);
        verify(airplaneRepository, atLeast(2)).existsById(anyString());
    }

    // ========== GET ALL AIRPLANES TESTS ==========

    @Test
    void getAllAirplanes_ReturnsAllAirplanes() {
        // Arrange
        when(airplaneRepository.findAllIncludingDeleted()).thenReturn(List.of(testAirplane));

        // Act
        List<ReadAirplaneDTO> result = airplaneService.getAllAirplanes();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("GA-ABC", result.get(0).getId());
        assertEquals("Boeing 737", result.get(0).getModel());
    }

    @Test
    void getAllAirplanes_EmptyList_ReturnsEmptyList() {
        // Arrange
        when(airplaneRepository.findAllIncludingDeleted()).thenReturn(List.of());

        // Act
        List<ReadAirplaneDTO> result = airplaneService.getAllAirplanes();

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // ========== DELETE AIRPLANE TESTS ==========

    @Test
    void deleteAirplane_Success() {
        // Arrange
        when(airplaneRepository.findById("GA-ABC")).thenReturn(Optional.of(testAirplane));
        when(flightRepository.countActiveFlightsByAirplane("GA-ABC")).thenReturn(0L);
        when(airplaneRepository.save(any(Airplane.class))).thenReturn(testAirplane);

        // Act
        airplaneService.deleteAirplane("GA-ABC");

        // Assert
        verify(airplaneRepository).save(argThat(airplane -> airplane.getIsDeleted()));
        verify(flightService, times(1)).cancelFlightsByAirplane("GA-ABC");
    }

    @Test
    void deleteAirplane_NotFound_ThrowsException() {
        // Arrange
        when(airplaneRepository.findById("INVALID")).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            airplaneService.deleteAirplane("INVALID");
        });
        assertTrue(exception.getMessage().contains("Airplane not found"));
        verify(airplaneRepository, never()).save(any(Airplane.class));
    }

    @Test
    void deleteAirplane_AlreadyDeleted_ThrowsException() {
        // Arrange
        testAirplane.setIsDeleted(true);

        when(airplaneRepository.findById("GA-ABC")).thenReturn(Optional.of(testAirplane));

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            airplaneService.deleteAirplane("GA-ABC");
        });
        assertTrue(exception.getMessage().contains("already inactive"));
        verify(flightRepository, never()).countActiveFlightsByAirplane(anyString());
    }

    @Test
    void deleteAirplane_WithActiveFlights_ThrowsException() {
        // Arrange
        when(airplaneRepository.findById("GA-ABC")).thenReturn(Optional.of(testAirplane));
        when(flightRepository.countActiveFlightsByAirplane("GA-ABC")).thenReturn(3L);

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            airplaneService.deleteAirplane("GA-ABC");
        });
        assertTrue(exception.getMessage().contains("active flight"));
        assertTrue(exception.getMessage().contains("3"));
        verify(airplaneRepository, never()).save(any(Airplane.class));
    }

    @Test
    void deleteAirplane_CancelsAssociatedFlights() {
        // Arrange
        when(airplaneRepository.findById("GA-ABC")).thenReturn(Optional.of(testAirplane));
        when(flightRepository.countActiveFlightsByAirplane("GA-ABC")).thenReturn(0L);
        when(airplaneRepository.save(any(Airplane.class))).thenReturn(testAirplane);
        doNothing().when(flightService).cancelFlightsByAirplane("GA-ABC");

        // Act
        airplaneService.deleteAirplane("GA-ABC");

        // Assert
        verify(flightService, times(1)).cancelFlightsByAirplane("GA-ABC");
    }
}

