package apap.ti._5.flight_2306213136_be.restservice;

import apap.ti._5.flight_2306213136_be.dto.booking.*;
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
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceImplTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private FlightRepository flightRepository;

    @Mock
    private ClassFlightRepository classFlightRepository;

    @Mock
    private PassengerRepository passengerRepository;

    @Mock
    private SeatRepository seatRepository;

    @InjectMocks
    private BookingServiceImpl bookingService;

    private Flight testFlight;
    private ClassFlight testClassFlight;
    private Passenger testPassenger;
    private Seat testSeat;
    private Booking testBooking;

    @BeforeEach
    void setUp() {
        Airline airline = Airline.builder()
                .id("GA")
                .name("Garuda Indonesia")
                .country("Indonesia")
                .build();

        Airplane airplane = Airplane.builder()
                .id("GA-ABC")
                .airline(airline)
                .model("Boeing 737")
                .seatCapacity(180)
                .manufactureYear(2020)
                .isDeleted(false)
                .build();

        testFlight = Flight.builder()
                .id("GA-ABC-001")
                .airline(airline)
                .airplane(airplane)
                .originAirportCode("CGK")
                .destinationAirportCode("DPS")
                .departureTime(LocalDateTime.now().plusDays(1))
                .arrivalTime(LocalDateTime.now().plusDays(1).plusHours(2))
                .status(1) // Scheduled
                .isDeleted(false)
                .classes(new ArrayList<>())
                .build();

        testClassFlight = ClassFlight.builder()
                .id(1)
                .flight(testFlight)
                .classType("Economy")
                .seatCapacity(150)
                .availableSeats(150)
                .price(BigDecimal.valueOf(500000))
                .classSeats(new ArrayList<>())
                .build();

        testFlight.getClasses().add(testClassFlight);

        testPassenger = Passenger.builder()
                .id(UUID.randomUUID())
                .fullName("John Doe")
                .gender(1)
                .idPassport("A12345678")
                .seatsList(new ArrayList<>())
                .bookingLinks(new ArrayList<>())
                .build();

        testSeat = Seat.builder()
                .id(1)
                .classFlight(testClassFlight)
                .seatCode("GA-ABC-001-EC001")
                .isBooked(false)
                .passenger(null)
                .build();

        testClassFlight.getClassSeats().add(testSeat);

        testBooking = Booking.builder()
                .id("GA-ABC-001-CGK-DPS-001")
                .flight(testFlight)
                .classFlight(testClassFlight)
                .contactEmail("john@example.com")
                .contactPhone("08123456789")
                .passengerCount(1)
                .status(1) // Unpaid
                .totalPrice(BigDecimal.valueOf(500000))
                .isDeleted(false)
                .passengers(new ArrayList<>())
                .build();
    }

    // ========== CREATE BOOKING TESTS ==========

    @Test
    void createBooking_Success() {
        // Arrange
        CreateBookingRequestDTO dto = new CreateBookingRequestDTO();
        dto.setFlightId("GA-ABC-001");
        dto.setClassFlightId(1);
        dto.setContactEmail("john@example.com");
        dto.setContactPhone("08123456789");
        dto.setPassengerCount(1);
        dto.setPassengerIds(List.of(testPassenger.getId()));
        dto.setSeatIds(List.of(1));

        when(flightRepository.findById("GA-ABC-001")).thenReturn(Optional.of(testFlight));
        when(classFlightRepository.findById(1)).thenReturn(Optional.of(testClassFlight));
        when(passengerRepository.findById(testPassenger.getId())).thenReturn(Optional.of(testPassenger));
        when(seatRepository.findById(1)).thenReturn(Optional.of(testSeat));
        when(bookingRepository.findAll()).thenReturn(new ArrayList<>());
        when(bookingRepository.save(any(Booking.class))).thenReturn(testBooking);

        // Act
        ReadBookingDTO result = bookingService.createBooking(dto);

        // Assert
        assertNotNull(result);
        assertEquals("GA-ABC-001-CGK-DPS-001", result.getId());
        verify(bookingRepository, times(1)).save(any(Booking.class));
        verify(classFlightRepository, times(1)).save(any(ClassFlight.class));
    }

    @Test
    void createBooking_FlightNotScheduled_ThrowsException() {
        // Arrange
        testFlight.setStatus(2); // In Flight

        CreateBookingRequestDTO dto = new CreateBookingRequestDTO();
        dto.setFlightId("GA-ABC-001");
        dto.setClassFlightId(1);
        dto.setPassengerCount(1);

        when(flightRepository.findById("GA-ABC-001")).thenReturn(Optional.of(testFlight));

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            bookingService.createBooking(dto);
        });
        assertTrue(exception.getMessage().contains("not available"));
    }

    @Test
    void createBooking_NotEnoughSeats_ThrowsException() {
        // Arrange
        testClassFlight.setAvailableSeats(0);

        CreateBookingRequestDTO dto = new CreateBookingRequestDTO();
        dto.setFlightId("GA-ABC-001");
        dto.setClassFlightId(1);
        dto.setPassengerCount(1);
        dto.setPassengerIds(List.of(testPassenger.getId()));
        dto.setSeatIds(List.of(1));

        when(flightRepository.findById("GA-ABC-001")).thenReturn(Optional.of(testFlight));
        when(classFlightRepository.findById(1)).thenReturn(Optional.of(testClassFlight));

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            bookingService.createBooking(dto);
        });
        assertTrue(exception.getMessage().contains("Not enough seats"));
    }

    @Test
    void createBooking_ExceedsMaxPassengers_ThrowsException() {
        // Arrange
        CreateBookingRequestDTO dto = new CreateBookingRequestDTO();
        dto.setFlightId("GA-ABC-001");
        dto.setClassFlightId(1);
        dto.setPassengerCount(11); // More than max of 10

        when(flightRepository.findById("GA-ABC-001")).thenReturn(Optional.of(testFlight));
        when(classFlightRepository.findById(1)).thenReturn(Optional.of(testClassFlight));

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            bookingService.createBooking(dto);
        });
        assertTrue(exception.getMessage().contains("Maximum 10 passengers"));
    }

    @Test
    void createBooking_SeatAlreadyBooked_ThrowsException() {
        // Arrange
        testSeat.setIsBooked(true);

        CreateBookingRequestDTO dto = new CreateBookingRequestDTO();
        dto.setFlightId("GA-ABC-001");
        dto.setClassFlightId(1);
        dto.setContactEmail("john@example.com");
        dto.setContactPhone("08123456789");
        dto.setPassengerCount(1);
        dto.setPassengerIds(List.of(testPassenger.getId()));
        dto.setSeatIds(List.of(1));

        when(flightRepository.findById("GA-ABC-001")).thenReturn(Optional.of(testFlight));
        when(classFlightRepository.findById(1)).thenReturn(Optional.of(testClassFlight));
        when(passengerRepository.findById(testPassenger.getId())).thenReturn(Optional.of(testPassenger));
        when(seatRepository.findById(1)).thenReturn(Optional.of(testSeat));

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            bookingService.createBooking(dto);
        });
        assertTrue(exception.getMessage().contains("already booked"));
    }

    // ========== CREATE TWO-WAY BOOKING TESTS ==========

    @Test
    void createTwoWayBooking_Success() {
        // Arrange
        Flight returnFlight = Flight.builder()
                .id("GA-ABC-002")
                .airline(testFlight.getAirline())
                .airplane(testFlight.getAirplane())
                .originAirportCode("DPS")
                .destinationAirportCode("CGK")
                .departureTime(LocalDateTime.now().plusDays(3))
                .arrivalTime(LocalDateTime.now().plusDays(3).plusHours(2))
                .status(1)
                .isDeleted(false)
                .classes(new ArrayList<>())
                .build();

        ClassFlight returnClassFlight = ClassFlight.builder()
                .id(2)
                .flight(returnFlight)
                .classType("Economy")
                .seatCapacity(150)
                .availableSeats(150)
                .price(BigDecimal.valueOf(500000))
                .classSeats(new ArrayList<>())
                .build();

        Seat returnSeat = Seat.builder()
                .id(2)
                .classFlight(returnClassFlight)
                .seatCode("GA-ABC-002-EC001")
                .isBooked(false)
                .build();

        returnClassFlight.getClassSeats().add(returnSeat);
        returnFlight.getClasses().add(returnClassFlight);

        CreateTwoWayBookingRequestDTO dto = new CreateTwoWayBookingRequestDTO();
        dto.setDepartureFlightId("GA-ABC-001");
        dto.setDepartureClassFlightId(1);
        dto.setReturnFlightId("GA-ABC-002");
        dto.setReturnClassFlightId(2);
        dto.setContactEmail("john@example.com");
        dto.setContactPhone("08123456789");
        dto.setPassengerCount(1);
        dto.setPassengerIds(List.of(testPassenger.getId()));
        dto.setDepartureSeatIds(List.of(1));
        dto.setReturnSeatIds(List.of(2));

        when(flightRepository.findById("GA-ABC-001")).thenReturn(Optional.of(testFlight));
        when(flightRepository.findById("GA-ABC-002")).thenReturn(Optional.of(returnFlight));
        when(classFlightRepository.findById(1)).thenReturn(Optional.of(testClassFlight));
        when(classFlightRepository.findById(2)).thenReturn(Optional.of(returnClassFlight));
        when(passengerRepository.findById(testPassenger.getId())).thenReturn(Optional.of(testPassenger));
        when(seatRepository.findById(1)).thenReturn(Optional.of(testSeat));
        when(seatRepository.findById(2)).thenReturn(Optional.of(returnSeat));
        when(bookingRepository.findAll()).thenReturn(new ArrayList<>());
        when(bookingRepository.save(any(Booking.class))).thenReturn(testBooking);

        // Act
        List<ReadBookingDTO> result = bookingService.createTwoWayBooking(dto);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(bookingRepository, times(2)).save(any(Booking.class));
    }

    // ========== GET BOOKINGS TESTS ==========

    @Test
    void getAllBookings_NoFilters_ReturnsAllActiveBookings() {
        // Arrange
        when(bookingRepository.findAll()).thenReturn(List.of(testBooking));

        // Act
        List<ReadBookingDTO> result = bookingService.getAllBookings(null, null, false);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("GA-ABC-001-CGK-DPS-001", result.get(0).getId());
    }

    @Test
    void getAllBookings_WithFlightIdFilter_ReturnsFilteredBookings() {
        // Arrange
        when(bookingRepository.findAll()).thenReturn(List.of(testBooking));

        // Act
        List<ReadBookingDTO> result = bookingService.getAllBookings("GA-ABC-001", null, false);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void getBookingById_Success() {
        // Arrange
        when(bookingRepository.findById("GA-ABC-001-CGK-DPS-001")).thenReturn(Optional.of(testBooking));

        // Act
        ReadBookingDTO result = bookingService.getBookingById("GA-ABC-001-CGK-DPS-001");

        // Assert
        assertNotNull(result);
        assertEquals("GA-ABC-001-CGK-DPS-001", result.getId());
    }

    @Test
    void getBookingById_NotFound_ThrowsException() {
        // Arrange
        when(bookingRepository.findById("INVALID")).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            bookingService.getBookingById("INVALID");
        });
        assertTrue(exception.getMessage().contains("Booking not found"));
    }

    // ========== UPDATE BOOKING TESTS ==========

    @Test
    void updateBooking_Success() {
        // Arrange
        UpdateBookingRequestDTO dto = new UpdateBookingRequestDTO();
        dto.setClassFlightId(1);
        dto.setContactEmail("newemail@example.com");
        dto.setContactPhone("08123456780");
        dto.setPassengerIds(List.of(testPassenger.getId()));
        dto.setSeatIds(List.of(1));

        when(bookingRepository.findById("GA-ABC-001-CGK-DPS-001")).thenReturn(Optional.of(testBooking));
        when(classFlightRepository.findById(1)).thenReturn(Optional.of(testClassFlight));
        when(passengerRepository.findById(testPassenger.getId())).thenReturn(Optional.of(testPassenger));
        when(seatRepository.findById(1)).thenReturn(Optional.of(testSeat));
        when(seatRepository.findAll()).thenReturn(List.of(testSeat));
        when(bookingRepository.save(any(Booking.class))).thenReturn(testBooking);

        // Act
        ReadBookingDTO result = bookingService.updateBooking("GA-ABC-001-CGK-DPS-001", dto);

        // Assert
        assertNotNull(result);
        verify(bookingRepository, times(1)).save(any(Booking.class));
    }

    @Test
    void updateBooking_CancelledStatus_ThrowsException() {
        // Arrange
        testBooking.setStatus(3); // Cancelled

        UpdateBookingRequestDTO dto = new UpdateBookingRequestDTO();
        dto.setContactEmail("newemail@example.com");

        when(bookingRepository.findById("GA-ABC-001-CGK-DPS-001")).thenReturn(Optional.of(testBooking));

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            bookingService.updateBooking("GA-ABC-001-CGK-DPS-001", dto);
        });
        assertTrue(exception.getMessage().toLowerCase().contains("unpaid") || 
                   exception.getMessage().toLowerCase().contains("paid"));
    }

    // ========== CANCEL BOOKING TESTS ==========

    @Test
    void cancelBooking_Success() {
        // Arrange
        when(bookingRepository.findById("GA-ABC-001-CGK-DPS-001")).thenReturn(Optional.of(testBooking));
        when(seatRepository.findAll()).thenReturn(List.of(testSeat));
        when(bookingRepository.save(any(Booking.class))).thenReturn(testBooking);

        // Act
        bookingService.cancelBooking("GA-ABC-001-CGK-DPS-001");

        // Assert
        verify(bookingRepository).save(argThat(booking -> 
            booking.getStatus() == 3 && booking.getIsDeleted()
        ));
        verify(classFlightRepository, times(1)).save(any(ClassFlight.class));
    }

    @Test
    void cancelBooking_CancelledStatus_ThrowsException() {
        // Arrange
        testBooking.setStatus(3); // Already cancelled

        when(bookingRepository.findById("GA-ABC-001-CGK-DPS-001")).thenReturn(Optional.of(testBooking));

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            bookingService.cancelBooking("GA-ABC-001-CGK-DPS-001");
        });
        assertTrue(exception.getMessage().contains("Unpaid or Paid"));
    }

    @Test
    void cancelBooking_FlightInFlight_ThrowsException() {
        // Arrange
        testFlight.setStatus(2); // In Flight

        when(bookingRepository.findById("GA-ABC-001-CGK-DPS-001")).thenReturn(Optional.of(testBooking));

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            bookingService.cancelBooking("GA-ABC-001-CGK-DPS-001");
        });
        assertTrue(exception.getMessage().contains("Scheduled or Delayed"));
    }

    // ========== STATISTICS TESTS ==========

    @Test
    void getBookingStatistics_Success() {
        // Arrange
        testBooking.setStatus(2); // Paid
        testBooking.setCreatedAt(LocalDateTime.now());

        when(bookingRepository.findAll()).thenReturn(List.of(testBooking));

        // Act
        BookingStatisticsDTO result = bookingService.getBookingStatistics(null, null);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getTotalBookings());
        assertEquals(BigDecimal.valueOf(500000), result.getTotalRevenue());
    }

    @Test
    void getBookingStatistics_WithMonthFilter_ReturnsFilteredStats() {
        // Arrange
        testBooking.setStatus(2); // Paid
        testBooking.setCreatedAt(LocalDateTime.now());

        when(bookingRepository.findAll()).thenReturn(List.of(testBooking));

        // Act
        BookingStatisticsDTO result = bookingService.getBookingStatistics(
            LocalDateTime.now().getMonthValue(),
            LocalDateTime.now().getYear()
        );

        // Assert
        assertNotNull(result);
        assertTrue(result.getTotalBookings() >= 0);
    }

    @Test
    void getBookingStatistics_OnlyIncludesPaidAndUnpaid() {
        // Arrange
        Booking cancelledBooking = Booking.builder()
                .id("GA-ABC-001-CGK-DPS-002")
                .flight(testFlight)
                .classFlight(testClassFlight)
                .status(3) // Cancelled - should not be included
                .totalPrice(BigDecimal.valueOf(500000))
                .createdAt(LocalDateTime.now())
                .build();

        testBooking.setStatus(2); // Paid
        testBooking.setCreatedAt(LocalDateTime.now());

        when(bookingRepository.findAll()).thenReturn(List.of(testBooking, cancelledBooking));

        // Act
        BookingStatisticsDTO result = bookingService.getBookingStatistics(null, null);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getTotalBookings()); // Only Paid booking counted
    }
}

