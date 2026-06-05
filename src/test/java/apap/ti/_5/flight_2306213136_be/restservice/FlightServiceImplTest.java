package apap.ti._5.flight_2306213136_be.restservice;

import apap.ti._5.flight_2306213136_be.dto.flight.*;
import apap.ti._5.flight_2306213136_be.model.*;
import apap.ti._5.flight_2306213136_be.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FlightServiceImplTest {

    @Mock
    private FlightRepository flightRepository;

    @Mock
    private AirlineRepository airlineRepository;

    @Mock
    private AirplaneRepository airplaneRepository;

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private SeatRepository seatRepository;

    @Mock
    private ClassFlightRepository classFlightRepository;

    @InjectMocks
    private FlightServiceImpl flightService;

    private Airline testAirline;
    private Airplane testAirplane;
    private Flight testFlight;
    private ClassFlight testClassFlight;

    @BeforeEach
    void setUp() {
        // Setup test airline
        testAirline = Airline.builder()
                .id("GA")
                .name("Garuda Indonesia")
                .country("Indonesia")
                .build();

        // Setup test airplane
        testAirplane = Airplane.builder()
                .id("GA-ABC")
                .airline(testAirline)
                .model("Boeing 737")
                .seatCapacity(180)
                .manufactureYear(2020)
                .isDeleted(false)
                .build();

        // Setup test class flight
        testClassFlight = ClassFlight.builder()
                .id(1)
                .classType("Economy")
                .seatCapacity(150)
                .availableSeats(150)
                .price(BigDecimal.valueOf(500000))
                .classSeats(new ArrayList<>())
                .build();

        // Setup test flight
        testFlight = Flight.builder()
                .id("GA-ABC-001")
                .airline(testAirline)
                .airplane(testAirplane)
                .originAirportCode("CGK")
                .destinationAirportCode("DPS")
                .departureTime(LocalDateTime.now().plusDays(1))
                .arrivalTime(LocalDateTime.now().plusDays(1).plusHours(2))
                .terminal("1A")
                .gate("A1")
                .baggageAllowance(20)
                .facilities("WiFi, Meal")
                .status(1) // Scheduled
                .isDeleted(false)
                .classes(new ArrayList<>(List.of(testClassFlight)))
                .build();

        testClassFlight.setFlight(testFlight);
    }

    // ========== CREATE FLIGHT TESTS ==========

    @Test
    void createFlight_Success() {
        // Arrange
        CreateFlightRequestDTO dto = new CreateFlightRequestDTO();
        dto.setAirlineId("GA");
        dto.setAirplaneId("GA-ABC");
        dto.setOriginAirportCode("CGK");
        dto.setDestinationAirportCode("DPS");
        dto.setDepartureTime(LocalDateTime.now().plusDays(1));
        dto.setArrivalTime(LocalDateTime.now().plusDays(1).plusHours(2));
        dto.setTerminal("1A");
        dto.setGate("A1");
        dto.setBaggageAllowance(20);
        dto.setFacilities("WiFi, Meal");

        CreateClassFlightDTO classDTO = new CreateClassFlightDTO();
        classDTO.setClassType("Economy");
        classDTO.setSeatCapacity(150);
        classDTO.setPrice(BigDecimal.valueOf(500000));
        dto.setClasses(List.of(classDTO));

        when(airlineRepository.findById("GA")).thenReturn(Optional.of(testAirline));
        when(airplaneRepository.findById("GA-ABC")).thenReturn(Optional.of(testAirplane));
        when(flightRepository.findAll()).thenReturn(new ArrayList<>());
        when(flightRepository.save(any(Flight.class))).thenReturn(testFlight);

        // Act
        ReadFlightDTO result = flightService.createFlight(dto);

        // Assert
        assertNotNull(result);
        assertEquals("GA-ABC-001", result.getId());
        assertEquals("CGK", result.getOriginAirportCode());
        assertEquals("DPS", result.getDestinationAirportCode());
        verify(flightRepository, times(1)).save(any(Flight.class));
    }

    @Test
    void createFlight_SameOriginDestination_ThrowsException() {
        // Arrange
        CreateFlightRequestDTO dto = new CreateFlightRequestDTO();
        dto.setAirlineId("GA");
        dto.setAirplaneId("GA-ABC");
        dto.setOriginAirportCode("CGK");
        dto.setDestinationAirportCode("CGK"); // Same as origin
        dto.setDepartureTime(LocalDateTime.now().plusDays(1));
        dto.setArrivalTime(LocalDateTime.now().plusDays(1).plusHours(2));

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            flightService.createFlight(dto);
        });
        assertTrue(exception.getMessage().contains("Origin and destination"));
        verify(flightRepository, never()).save(any(Flight.class));
    }

    @Test
    void createFlight_DepartureAfterArrival_ThrowsException() {
        // Arrange
        CreateFlightRequestDTO dto = new CreateFlightRequestDTO();
        dto.setAirlineId("GA");
        dto.setAirplaneId("GA-ABC");
        dto.setOriginAirportCode("CGK");
        dto.setDestinationAirportCode("DPS");
        dto.setDepartureTime(LocalDateTime.now().plusDays(1).plusHours(3));
        dto.setArrivalTime(LocalDateTime.now().plusDays(1)); // Before departure

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            flightService.createFlight(dto);
        });
        assertTrue(exception.getMessage().contains("Departure time must be before arrival time"));
    }

    @Test
    void createFlight_DepartureInPast_ThrowsException() {
        // Arrange
        CreateFlightRequestDTO dto = new CreateFlightRequestDTO();
        dto.setAirlineId("GA");
        dto.setAirplaneId("GA-ABC");
        dto.setOriginAirportCode("CGK");
        dto.setDestinationAirportCode("DPS");
        dto.setDepartureTime(LocalDateTime.now().minusDays(1)); // In the past
        dto.setArrivalTime(LocalDateTime.now().plusHours(2));

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            flightService.createFlight(dto);
        });
        assertTrue(exception.getMessage().contains("Cannot schedule flight in the past"));
    }

    @Test
    void createFlight_AirplaneNotFound_ThrowsException() {
        // Arrange
        CreateFlightRequestDTO dto = new CreateFlightRequestDTO();
        dto.setAirlineId("GA");
        dto.setAirplaneId("INVALID");
        dto.setOriginAirportCode("CGK");
        dto.setDestinationAirportCode("DPS");
        dto.setDepartureTime(LocalDateTime.now().plusDays(1));
        dto.setArrivalTime(LocalDateTime.now().plusDays(1).plusHours(2));

        CreateClassFlightDTO classDTO = new CreateClassFlightDTO();
        classDTO.setClassType("Economy");
        classDTO.setSeatCapacity(150);
        classDTO.setPrice(BigDecimal.valueOf(500000));
        dto.setClasses(List.of(classDTO));

        when(airlineRepository.findById("GA")).thenReturn(Optional.of(testAirline));
        when(airplaneRepository.findById("INVALID")).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            flightService.createFlight(dto);
        });
        assertTrue(exception.getMessage().contains("Airplane not found"));
    }

    @Test
    void createFlight_CapacityExceedsAirplane_ThrowsException() {
        // Arrange
        CreateFlightRequestDTO dto = new CreateFlightRequestDTO();
        dto.setAirlineId("GA");
        dto.setAirplaneId("GA-ABC");
        dto.setOriginAirportCode("CGK");
        dto.setDestinationAirportCode("DPS");
        dto.setDepartureTime(LocalDateTime.now().plusDays(1));
        dto.setArrivalTime(LocalDateTime.now().plusDays(1).plusHours(2));

        CreateClassFlightDTO classDTO = new CreateClassFlightDTO();
        classDTO.setClassType("Economy");
        classDTO.setSeatCapacity(200); // Exceeds airplane capacity of 180
        classDTO.setPrice(BigDecimal.valueOf(500000));
        dto.setClasses(List.of(classDTO));

        when(airlineRepository.findById("GA")).thenReturn(Optional.of(testAirline));
        when(airplaneRepository.findById("GA-ABC")).thenReturn(Optional.of(testAirplane));

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            flightService.createFlight(dto);
        });
        assertTrue(exception.getMessage().contains("exceeds airplane capacity"));
    }

    // ========== GET FLIGHTS TESTS ==========

    @Test
    void getAllFlights_NoFilters_ReturnsAllActiveFlights() {
        // Arrange
        List<Flight> flights = List.of(testFlight);
        when(flightRepository.findAll()).thenReturn(flights);

        // Act
        List<ReadFlightDTO> result = flightService.getAllFlights(null, null, null, null, false);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("GA-ABC-001", result.get(0).getId());
    }

    @Test
    void getAllFlights_WithOriginFilter_ReturnsFilteredFlights() {
        // Arrange
        List<Flight> flights = List.of(testFlight);
        when(flightRepository.findAll()).thenReturn(flights);

        // Act
        List<ReadFlightDTO> result = flightService.getAllFlights("CGK", null, null, null, false);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("CGK", result.get(0).getOriginAirportCode());
    }

    @Test
    void getAllFlights_ExcludesDeletedFlights() {
        // Arrange
        Flight deletedFlight = Flight.builder()
                .id("GA-ABC-002")
                .airline(testAirline)
                .airplane(testAirplane)
                .originAirportCode("CGK")
                .destinationAirportCode("SUB")
                .departureTime(LocalDateTime.now().plusDays(1))
                .arrivalTime(LocalDateTime.now().plusDays(1).plusHours(2))
                .status(5)
                .isDeleted(true)
                .classes(new ArrayList<>())
                .build();

        List<Flight> flights = List.of(testFlight, deletedFlight);
        when(flightRepository.findAll()).thenReturn(flights);

        // Act
        List<ReadFlightDTO> result = flightService.getAllFlights(null, null, null, null, false);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertFalse(result.get(0).getIsDeleted());
    }

    @Test
    void getFlightById_Success() {
        // Arrange
        when(flightRepository.findById("GA-ABC-001")).thenReturn(Optional.of(testFlight));

        // Act
        ReadFlightDTO result = flightService.getFlightById("GA-ABC-001");

        // Assert
        assertNotNull(result);
        assertEquals("GA-ABC-001", result.getId());
        assertEquals("CGK", result.getOriginAirportCode());
    }

    @Test
    void getFlightById_NotFound_ThrowsException() {
        // Arrange
        when(flightRepository.findById("INVALID")).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            flightService.getFlightById("INVALID");
        });
        assertTrue(exception.getMessage().contains("Flight not found"));
    }

    // ========== UPDATE FLIGHT TESTS ==========

    @Test
    void updateFlight_Success() {
        // Arrange
        UpdateFlightRequestDTO dto = new UpdateFlightRequestDTO();
        dto.setDepartureTime(LocalDateTime.now().plusDays(2));
        dto.setArrivalTime(LocalDateTime.now().plusDays(2).plusHours(2));
        dto.setTerminal("2B");
        dto.setGate("B2");
        dto.setBaggageAllowance(25);
        dto.setFacilities("WiFi, Meal, Entertainment");

        CreateClassFlightDTO classDTO = new CreateClassFlightDTO();
        classDTO.setClassType("Economy");
        classDTO.setSeatCapacity(150);
        classDTO.setPrice(BigDecimal.valueOf(500000));
        dto.setClasses(List.of(classDTO));

        when(flightRepository.findById("GA-ABC-001")).thenReturn(Optional.of(testFlight));
        when(flightRepository.findAll()).thenReturn(List.of(testFlight));
        when(flightRepository.save(any(Flight.class))).thenReturn(testFlight);

        // Act
        ReadFlightDTO result = flightService.updateFlight("GA-ABC-001", dto);

        // Assert
        assertNotNull(result);
        verify(flightRepository, times(1)).save(any(Flight.class));
    }

    @Test
    void updateFlight_DepartureTimeDelayed_SetsDelayedStatus() {
        // Arrange
        LocalDateTime originalDeparture = LocalDateTime.now().plusDays(1);
        LocalDateTime newDeparture = LocalDateTime.now().plusDays(2); // Later than original

        testFlight.setDepartureTime(originalDeparture);
        testFlight.setStatus(1); // Scheduled

        UpdateFlightRequestDTO dto = new UpdateFlightRequestDTO();
        dto.setDepartureTime(newDeparture);
        dto.setArrivalTime(newDeparture.plusHours(2));
        dto.setTerminal("1A");
        dto.setGate("A1");
        dto.setBaggageAllowance(20);
        dto.setFacilities("WiFi");

        CreateClassFlightDTO classDTO = new CreateClassFlightDTO();
        classDTO.setClassType("Economy");
        classDTO.setSeatCapacity(150);
        classDTO.setPrice(BigDecimal.valueOf(500000));
        dto.setClasses(List.of(classDTO));

        when(flightRepository.findById("GA-ABC-001")).thenReturn(Optional.of(testFlight));
        when(flightRepository.findAll()).thenReturn(List.of(testFlight));
        when(flightRepository.save(any(Flight.class))).thenAnswer(invocation -> {
            Flight savedFlight = invocation.getArgument(0);
            assertEquals(4, savedFlight.getStatus()); // Should be Delayed
            return savedFlight;
        });

        // Act
        flightService.updateFlight("GA-ABC-001", dto);

        // Assert
        verify(flightRepository).save(argThat(flight -> flight.getStatus() == 4));
    }

    @Test
    void updateFlight_ReduceCapacityWithBookedSeats_ThrowsException() {
        // Arrange
        Seat bookedSeat = Seat.builder()
                .id(1)
                .classFlight(testClassFlight)
                .seatCode("GA-ABC-001-EC001")
                .isBooked(true)
                .build();

        testClassFlight.getClassSeats().add(bookedSeat);

        UpdateFlightRequestDTO dto = new UpdateFlightRequestDTO();
        dto.setDepartureTime(LocalDateTime.now().plusDays(1));
        dto.setArrivalTime(LocalDateTime.now().plusDays(1).plusHours(2));
        dto.setTerminal("1A");
        dto.setGate("A1");
        dto.setBaggageAllowance(20);
        dto.setFacilities("WiFi");

        CreateClassFlightDTO classDTO = new CreateClassFlightDTO();
        classDTO.setClassType("Economy");
        classDTO.setSeatCapacity(0); // Reduced capacity below booked seat count
        classDTO.setPrice(BigDecimal.valueOf(500000));
        dto.setClasses(List.of(classDTO));

        when(flightRepository.findById("GA-ABC-001")).thenReturn(Optional.of(testFlight));
        when(flightRepository.findAll()).thenReturn(List.of(testFlight));

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            flightService.updateFlight("GA-ABC-001", dto);
        });
        assertTrue(exception.getMessage().toLowerCase().contains("capacity") || 
                   exception.getMessage().toLowerCase().contains("booked"));
    }

    // ========== CANCEL FLIGHT TESTS ==========

    @Test
    void cancelFlight_Success() {
        // Arrange
        when(flightRepository.findById("GA-ABC-001")).thenReturn(Optional.of(testFlight));
        when(bookingRepository.findAll()).thenReturn(new ArrayList<>());
        when(flightRepository.save(any(Flight.class))).thenReturn(testFlight);

        // Act
        flightService.cancelFlight("GA-ABC-001");

        // Assert
        verify(flightRepository).save(argThat(flight -> 
            flight.getStatus() == 5 && flight.getIsDeleted()
        ));
    }

    @Test
    void cancelFlight_WithPaidBookings_ThrowsException() {
        // Arrange
        Booking paidBooking = Booking.builder()
                .id("GA-ABC-001-CGK-DPS-001")
                .flight(testFlight)
                .classFlight(testClassFlight)
                .status(2) // Paid
                .isDeleted(false)
                .passengerCount(1)
                .totalPrice(BigDecimal.valueOf(500000))
                .passengers(new ArrayList<>())
                .build();

        when(flightRepository.findById("GA-ABC-001")).thenReturn(Optional.of(testFlight));
        when(bookingRepository.findAll()).thenReturn(List.of(paidBooking));

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            flightService.cancelFlight("GA-ABC-001");
        });
        assertTrue(exception.getMessage().contains("Paid or Rescheduled"));
        verify(flightRepository, never()).save(any(Flight.class));
    }

    @Test
    void cancelFlight_InFlightStatus_ThrowsException() {
        // Arrange
        testFlight.setStatus(2); // In Flight
        when(flightRepository.findById("GA-ABC-001")).thenReturn(Optional.of(testFlight));

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            flightService.cancelFlight("GA-ABC-001");
        });
        assertTrue(exception.getMessage().contains("Scheduled or Delayed"));
    }

    @Test
    void cancelFlight_AutoCancelsUnpaidBookings() {
        // Arrange
        Booking unpaidBooking = Booking.builder()
                .id("GA-ABC-001-CGK-DPS-001")
                .flight(testFlight)
                .classFlight(testClassFlight)
                .status(1) // Unpaid
                .isDeleted(false)
                .passengerCount(1)
                .totalPrice(BigDecimal.valueOf(500000))
                .passengers(new ArrayList<>())
                .build();

        when(flightRepository.findById("GA-ABC-001")).thenReturn(Optional.of(testFlight));
        when(bookingRepository.findAll()).thenReturn(List.of(unpaidBooking));
        when(seatRepository.findAll()).thenReturn(new ArrayList<>());
        when(flightRepository.save(any(Flight.class))).thenReturn(testFlight);

        // Act
        flightService.cancelFlight("GA-ABC-001");

        // Assert
        verify(bookingRepository).save(argThat(booking -> 
            booking.getStatus() == 3 && booking.getIsDeleted()
        ));
    }

    // ========== CASCADE CANCELLATION TESTS ==========

    @Test
    void cancelFlightsByAirplane_Success() {
        // Arrange
        when(flightRepository.findAll()).thenReturn(List.of(testFlight));
        when(bookingRepository.findAll()).thenReturn(new ArrayList<>());

        // Act
        flightService.cancelFlightsByAirplane("GA-ABC");

        // Assert
        verify(flightRepository, atLeastOnce()).save(argThat(flight -> 
            flight.getStatus() == 5 && flight.getIsDeleted()
        ));
    }

    @Test
    void cancelFlightsByAirline_Success() {
        // Arrange
        when(flightRepository.findAll()).thenReturn(List.of(testFlight));
        when(bookingRepository.findAll()).thenReturn(new ArrayList<>());

        // Act
        flightService.cancelFlightsByAirline("GA");

        // Assert
        verify(flightRepository, atLeastOnce()).save(argThat(flight -> 
            flight.getStatus() == 5 && flight.getIsDeleted()
        ));
    }
}
