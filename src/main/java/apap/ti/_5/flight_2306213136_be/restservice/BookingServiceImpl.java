package apap.ti._5.flight_2306213136_be.restservice;

import apap.ti._5.flight_2306213136_be.dto.booking.CreateBookingRequestDTO;
import apap.ti._5.flight_2306213136_be.dto.booking.CreateTwoWayBookingRequestDTO;
import apap.ti._5.flight_2306213136_be.dto.booking.ReadBookingDTO;
import apap.ti._5.flight_2306213136_be.dto.booking.ReadBookingDetailDTO;
import apap.ti._5.flight_2306213136_be.dto.booking.UpdateBookingRequestDTO;
import apap.ti._5.flight_2306213136_be.dto.booking.BookingStatisticsDTO;
import apap.ti._5.flight_2306213136_be.model.*;
import apap.ti._5.flight_2306213136_be.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final FlightRepository flightRepository;
    private final ClassFlightRepository classFlightRepository;
    private final PassengerRepository passengerRepository;
    private final SeatRepository seatRepository;

    public BookingServiceImpl(
        BookingRepository bookingRepository,
        FlightRepository flightRepository,
        ClassFlightRepository classFlightRepository,
        PassengerRepository passengerRepository,
        SeatRepository seatRepository
    ) {
        this.bookingRepository = bookingRepository;
        this.flightRepository = flightRepository;
        this.classFlightRepository = classFlightRepository;
        this.passengerRepository = passengerRepository;
        this.seatRepository = seatRepository;
    }

    @Override
    public List<ReadBookingDTO> getAllBookings(String flightId, Integer status, Boolean includeInactive) {
        List<Booking> bookings = bookingRepository.findAll();

        return bookings.stream()
                .filter(b -> includeInactive == null || !includeInactive ? !b.getIsDeleted() : true)
                .filter(b -> flightId == null || flightId.isEmpty() || b.getFlight().getId().equalsIgnoreCase(flightId))
                .filter(b -> status == null || b.getStatus().equals(status))
                .map(this::convertToDTO)
                .sorted((b1, b2) -> b2.getCreatedAt().compareTo(b1.getCreatedAt()))
                .collect(Collectors.toList());
    }

    @Override
    public ReadBookingDTO getBookingById(String id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found"));
        return convertToDTO(booking);
    }

    @Override
    public ReadBookingDetailDTO getBookingDetailById(String id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found"));
        return convertToDetailDTO(booking);
    }

    @Override
    @Transactional
    public ReadBookingDTO createBooking(CreateBookingRequestDTO dto) {
        // Validate and get flight
        Flight flight = flightRepository.findById(dto.getFlightId())
                .orElseThrow(() -> new RuntimeException("Flight not found"));

        // Validate flight status
        if (flight.getStatus() != 1 || flight.getIsDeleted()) {
            throw new RuntimeException("Flight is not available for booking");
        }

        // Get class flight
        ClassFlight classFlight = classFlightRepository.findById(dto.getClassFlightId())
                .orElseThrow(() -> new RuntimeException("Class flight not found"));

        // Validate class belongs to flight
        if (!classFlight.getFlight().getId().equals(flight.getId())) {
            throw new RuntimeException("Class does not belong to this flight");
        }

        // Validate passenger count
        if (dto.getPassengerCount() > 10) {
            throw new RuntimeException("Maximum 10 passengers allowed per booking");
        }

        if (dto.getPassengerIds().size() != dto.getPassengerCount()) {
            throw new RuntimeException("Passenger count must match number of passenger IDs");
        }

        if (dto.getSeatIds().size() != dto.getPassengerCount()) {
            throw new RuntimeException("Passenger count must match number of seats");
        }

        // Validate seat availability
        if (classFlight.getAvailableSeats() < dto.getPassengerCount()) {
            throw new RuntimeException("Not enough seats available. Only " + classFlight.getAvailableSeats() + " seat(s) remaining");
        }

        // Get passengers
        List<Passenger> passengers = new ArrayList<>();
        for (UUID passengerId : dto.getPassengerIds()) {
            Passenger passenger = passengerRepository.findById(passengerId)
                    .orElseThrow(() -> new RuntimeException("Passenger not found: " + passengerId));
            passengers.add(passenger);
        }

        // Get and validate seats
        List<Seat> seats = new ArrayList<>();
        for (Integer seatId : dto.getSeatIds()) {
            Seat seat = seatRepository.findById(seatId)
                    .orElseThrow(() -> new RuntimeException("Seat not found: " + seatId));

            // Validate seat belongs to class
            if (!seat.getClassFlight().getId().equals(classFlight.getId())) {
                throw new RuntimeException("Seat " + seat.getSeatCode() + " does not belong to this class");
            }

            // Validate seat is not booked
            if (seat.getIsBooked()) {
                throw new RuntimeException("Seat " + seat.getSeatCode() + " is already booked");
            }

            seats.add(seat);
        }

        // Generate booking code
        String bookingCode = generateBookingCode(flight);

        // Calculate total price
        BigDecimal totalPrice = classFlight.getPrice().multiply(BigDecimal.valueOf(dto.getPassengerCount()));

        // Create booking
        Booking booking = Booking.builder()
                .id(bookingCode)
                .flight(flight)
                .classFlight(classFlight)
                .contactEmail(dto.getContactEmail())
                .contactPhone(dto.getContactPhone())
                .passengerCount(dto.getPassengerCount())
                .status(1) // Unpaid
                .totalPrice(totalPrice)
                .isDeleted(false)
                .passengers(new ArrayList<>())
                .build();

        // Link passengers to booking and assign seats
        for (int i = 0; i < passengers.size(); i++) {
            Passenger passenger = passengers.get(i);
            Seat seat = seats.get(i);

            // Create booking-passenger
            BookingPassengerId bookingPassengerId = BookingPassengerId.builder()
                    .bookingId(booking.getId())
                    .passengerId(passenger.getId())
                    .build();

            BookingPassenger bookingPassenger = BookingPassenger.builder()
                    .id(bookingPassengerId)
                    .booking(booking)
                    .passenger(passenger)
                    .build();
            booking.getPassengers().add(bookingPassenger);

            // Assign seat to passenger
            seat.setPassenger(passenger);
            seat.setIsBooked(true);
            seatRepository.save(seat);
        }

        // Reduce available seats
        classFlight.setAvailableSeats(classFlight.getAvailableSeats() - dto.getPassengerCount());
        classFlightRepository.save(classFlight);

        // Save booking
        booking = bookingRepository.save(booking);

        return convertToDTO(booking);
    }

    @Override
    @Transactional
    public List<ReadBookingDTO> createTwoWayBooking(CreateTwoWayBookingRequestDTO dto) {
        List<ReadBookingDTO> results = new ArrayList<>();

        // Create departure booking
        CreateBookingRequestDTO departureRequest = CreateBookingRequestDTO.builder()
                .flightId(dto.getDepartureFlightId())
                .classFlightId(dto.getDepartureClassFlightId())
                .contactEmail(dto.getContactEmail())
                .contactPhone(dto.getContactPhone())
                .passengerCount(dto.getPassengerCount())
                .passengerIds(dto.getPassengerIds())
                .seatIds(dto.getDepartureSeatIds())
                .build();

        ReadBookingDTO departureBooking = createBooking(departureRequest);
        results.add(departureBooking);

        // Create return booking
        CreateBookingRequestDTO returnRequest = CreateBookingRequestDTO.builder()
                .flightId(dto.getReturnFlightId())
                .classFlightId(dto.getReturnClassFlightId())
                .contactEmail(dto.getContactEmail())
                .contactPhone(dto.getContactPhone())
                .passengerCount(dto.getPassengerCount())
                .passengerIds(dto.getPassengerIds())
                .seatIds(dto.getReturnSeatIds())
                .build();

        ReadBookingDTO returnBooking = createBooking(returnRequest);
        results.add(returnBooking);

        return results;
    }

    @Override
    @Transactional
    public void cancelBooking(String id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        // Validate booking status (can only cancel Unpaid or Paid)
        if (booking.getStatus() != 1 && booking.getStatus() != 2) {
            throw new RuntimeException("Only Unpaid or Paid bookings can be cancelled");
        }

        // Validate flight status
        Flight flight = booking.getFlight();
        if (flight.getStatus() != 1 && flight.getStatus() != 4) {
            throw new RuntimeException("Cannot cancel booking for flights that are not Scheduled or Delayed");
        }

        if (flight.getStatus() == 2 || flight.getStatus() == 3) {
            throw new RuntimeException("Cannot cancel booking for flights that are In Flight or Finished");
        }

        // Release seats
        List<Seat> bookedSeats = seatRepository.findAll().stream()
                .filter(s -> s.getPassenger() != null)
                .filter(s -> booking.getPassengers().stream()
                        .anyMatch(bp -> bp.getPassenger().getId().equals(s.getPassenger().getId())))
                .filter(s -> s.getClassFlight().getId().equals(booking.getClassFlight().getId()))
                .collect(Collectors.toList());

        for (Seat seat : bookedSeats) {
            seat.setPassenger(null);
            seat.setIsBooked(false);
            seatRepository.save(seat);
        }

        // Restore available seats
        ClassFlight classFlight = booking.getClassFlight();
        classFlight.setAvailableSeats(classFlight.getAvailableSeats() + booking.getPassengerCount());
        classFlightRepository.save(classFlight);

        // Update booking status
        booking.setStatus(3); // Cancelled
        booking.setIsDeleted(true);
        bookingRepository.save(booking);
        

    }

    @Override
    @Transactional
    public ReadBookingDTO updateBooking(String id, UpdateBookingRequestDTO dto) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        // Validate booking status (can only update Unpaid or Paid)
        if (booking.getStatus() != 1 && booking.getStatus() != 2) {
            String currentStatus = getStatusText(booking.getStatus());
            throw new RuntimeException("Only Unpaid (1) or Paid (2) bookings can be updated. Current status: " + currentStatus + " (" + booking.getStatus() + ")");
        }

        // Validate flight status (can only update if Scheduled or Delayed)
        Flight flight = booking.getFlight();
        if (flight.getStatus() != 1 && flight.getStatus() != 4) {
            throw new RuntimeException("Cannot update booking for flights that are not Scheduled or Delayed");
        }

        if (flight.getIsDeleted()) {
            throw new RuntimeException("Cannot update booking for cancelled flights");
        }

        // Get new class flight
        ClassFlight newClassFlight = classFlightRepository.findById(dto.getClassFlightId())
                .orElseThrow(() -> new RuntimeException("Class flight not found"));

        // Validate class belongs to flight
        if (!newClassFlight.getFlight().getId().equals(flight.getId())) {
            throw new RuntimeException("Class does not belong to this flight");
        }

        // Validate passenger count
        if (dto.getPassengerIds().size() > 10) {
            throw new RuntimeException("Maximum 10 passengers allowed per booking");
        }

        if (dto.getPassengerIds().size() != dto.getSeatIds().size()) {
            throw new RuntimeException("Passenger count must match number of seats");
        }

        // Validate seat availability
        if (newClassFlight.getAvailableSeats() < dto.getPassengerIds().size()) {
            throw new RuntimeException("Not enough seats available. Only " + newClassFlight.getAvailableSeats() + " seat(s) remaining");
        }

        // Get passengers
        List<Passenger> passengers = new ArrayList<>();
        for (UUID passengerId : dto.getPassengerIds()) {
            Passenger passenger = passengerRepository.findById(passengerId)
                    .orElseThrow(() -> new RuntimeException("Passenger not found: " + passengerId));
            passengers.add(passenger);
        }

        // Release old seats
        ClassFlight oldClassFlight = booking.getClassFlight();
        List<Seat> oldSeats = seatRepository.findAll().stream()
                .filter(s -> s.getPassenger() != null)
                .filter(s -> booking.getPassengers().stream()
                        .anyMatch(bp -> bp.getPassenger().getId().equals(s.getPassenger().getId())))
                .filter(s -> s.getClassFlight().getId().equals(oldClassFlight.getId()))
                .collect(Collectors.toList());

        for (Seat seat : oldSeats) {
            seat.setPassenger(null);
            seat.setIsBooked(false);
            seatRepository.save(seat);
        }

        // Restore old class available seats
        oldClassFlight.setAvailableSeats(oldClassFlight.getAvailableSeats() + booking.getPassengerCount());
        classFlightRepository.save(oldClassFlight);

        // Get and validate new seats
        List<Seat> newSeats = new ArrayList<>();
        for (Integer seatId : dto.getSeatIds()) {
            Seat seat = seatRepository.findById(seatId)
                    .orElseThrow(() -> new RuntimeException("Seat not found: " + seatId));

            // Validate seat belongs to new class
            if (!seat.getClassFlight().getId().equals(newClassFlight.getId())) {
                throw new RuntimeException("Seat " + seat.getSeatCode() + " does not belong to this class");
            }

            // Validate seat is not booked
            if (seat.getIsBooked()) {
                throw new RuntimeException("Seat " + seat.getSeatCode() + " is already booked");
            }

            newSeats.add(seat);
        }

        // Assign new seats
        for (int i = 0; i < passengers.size(); i++) {
            Passenger passenger = passengers.get(i);
            Seat seat = newSeats.get(i);
            seat.setPassenger(passenger);
            seat.setIsBooked(true);
            seatRepository.save(seat);
        }

        // Update booking
        booking.setContactEmail(dto.getContactEmail());
        booking.setContactPhone(dto.getContactPhone());
        booking.setClassFlight(newClassFlight);
        booking.setPassengerCount(dto.getPassengerIds().size());
        booking.setTotalPrice(newClassFlight.getPrice().multiply(BigDecimal.valueOf(dto.getPassengerIds().size())));

        // Update booking-passenger links
        booking.getPassengers().clear();
        for (int i = 0; i < passengers.size(); i++) {
            Passenger passenger = passengers.get(i);
            BookingPassengerId bookingPassengerId = BookingPassengerId.builder()
                    .bookingId(booking.getId())
                    .passengerId(passenger.getId())
                    .build();

            BookingPassenger bookingPassenger = BookingPassenger.builder()
                    .id(bookingPassengerId)
                    .booking(booking)
                    .passenger(passenger)
                    .build();
            booking.getPassengers().add(bookingPassenger);
        }

        // Reduce new class available seats
        newClassFlight.setAvailableSeats(newClassFlight.getAvailableSeats() - dto.getPassengerIds().size());
        classFlightRepository.save(newClassFlight);

        // Save booking
        bookingRepository.save(booking);

        return convertToDTO(booking);
    }

    @Override
    public BookingStatisticsDTO getBookingStatistics(Integer month, Integer year) {
        // Filter bookings by status (Unpaid=1, Paid=2) and by month/year (createdAt)
        List<Booking> all = bookingRepository.findAll();

        List<Booking> inPeriod = all.stream()
                .filter(b -> b.getStatus() == 1 || b.getStatus() == 2)
                .filter(b -> {
                    if (b.getCreatedAt() == null) return false;
                    boolean ok = true;
                    if (month != null) ok &= b.getCreatedAt().getMonthValue() == month;
                    if (year != null) ok &= b.getCreatedAt().getYear() == year;
                    return ok;
                })
                .collect(Collectors.toList());

        int totalBookings = inPeriod.size();
        BigDecimal totalRevenue = inPeriod.stream()
                .map(Booking::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Aggregate by flight id
        var map = inPeriod.stream().collect(Collectors.groupingBy(b -> b.getFlight().getId()));

        List<BookingStatisticsDTO.FlightRevenueDTO> perFlight = new ArrayList<>();
        String topFlightId = null;
        int topCount = 0;
        for (var entry : map.entrySet()) {
            String fid = entry.getKey();
            List<Booking> bookings = entry.getValue();
            int count = bookings.size();
            BigDecimal rev = bookings.stream().map(Booking::getTotalPrice).reduce(BigDecimal.ZERO, BigDecimal::add);
            perFlight.add(BookingStatisticsDTO.FlightRevenueDTO.builder()
                    .flightId(fid)
                    .bookingsCount(count)
                    .revenue(rev)
                    .build());
            if (count > topCount) { topCount = count; topFlightId = fid; }
        }

        // Sort perFlight by revenue desc
        perFlight.sort((a,b) -> b.getRevenue().compareTo(a.getRevenue()));

        return BookingStatisticsDTO.builder()
                .month(month)
                .year(year)
                .totalBookings(totalBookings)
                .totalRevenue(totalRevenue)
                .topFlightId(topFlightId)
                .topFlightBookings(topCount)
                .perFlight(perFlight)
                .build();
    }

    // Helper methods

    private String generateBookingCode(Flight flight) {
        // Format: {FlightId}-{Origin}-{Destination}-{NNN}
        String prefix = flight.getId() + "-" + flight.getOriginAirportCode() + "-" + flight.getDestinationAirportCode();

        // Find highest sequence number
        List<Booking> existingBookings = bookingRepository.findAll().stream()
                .filter(b -> b.getId().startsWith(prefix + "-"))
                .collect(Collectors.toList());

        int maxSeq = 0;
        for (Booking b : existingBookings) {
            try {
                String[] parts = b.getId().split("-");
                if (parts.length >= 4) {
                    int seq = Integer.parseInt(parts[parts.length - 1]);
                    maxSeq = Math.max(maxSeq, seq);
                }
            } catch (NumberFormatException e) {
                // Skip invalid formats
            }
        }

        return String.format("%s-%03d", prefix, maxSeq + 1);
    }

    private ReadBookingDTO convertToDTO(Booking booking) {
        Flight flight = booking.getFlight();
        String route = flight.getOriginAirportCode() + " → " + flight.getDestinationAirportCode();

        return ReadBookingDTO.builder()
                .id(booking.getId())
                .flightId(flight.getId())
                .flightNumber(flight.getId())
                .route(route)
                .classType(booking.getClassFlight().getClassType())
                .contactEmail(booking.getContactEmail())
                .contactPhone(booking.getContactPhone())
                .passengerCount(booking.getPassengerCount())
                .totalPrice(booking.getTotalPrice())
                .status(booking.getStatus())
                .statusText(getStatusText(booking.getStatus()))
                .isDeleted(booking.getIsDeleted())
                .createdAt(booking.getCreatedAt())
                .updatedAt(booking.getUpdatedAt())
                .build();
    }

    private String getStatusText(Integer status) {
        return switch (status) {
            case 1 -> "Unpaid";
            case 2 -> "Paid";
            case 3 -> "Cancelled";
            case 4 -> "Rescheduled";
            default -> "Unknown";
        };
    }

    private String getFlightStatusText(Integer status) {
        return switch (status) {
            case 1 -> "Scheduled";
            case 2 -> "In Flight";
            case 3 -> "Finished";
            case 4 -> "Delayed";
            case 5 -> "Cancelled";
            default -> "Unknown";
        };
    }

    private String getGenderText(Integer gender) {
        return switch (gender) {
            case 1 -> "Male";
            case 2 -> "Female";
            case 3 -> "Other";
            default -> "Unknown";
        };
    }

    private ReadBookingDetailDTO convertToDetailDTO(Booking booking) {
        Flight flight = booking.getFlight();
        ClassFlight classFlight = booking.getClassFlight();
        String route = flight.getOriginAirportCode() + " - " + flight.getDestinationAirportCode();

        // Build passenger-seat list
        List<ReadBookingDetailDTO.PassengerSeatDTO> passengerSeats = new ArrayList<>();
        for (BookingPassenger bp : booking.getPassengers()) {
            Passenger passenger = bp.getPassenger();
            
            // Find seat for this passenger in this class
            Seat passengerSeat = seatRepository.findAll().stream()
                    .filter(s -> s.getPassenger() != null)
                    .filter(s -> s.getPassenger().getId().equals(passenger.getId()))
                    .filter(s -> s.getClassFlight().getId().equals(classFlight.getId()))
                    .findFirst()
                    .orElse(null);

            ReadBookingDetailDTO.PassengerSeatDTO.PassengerSeatDTOBuilder builder = ReadBookingDetailDTO.PassengerSeatDTO.builder()
                    .passengerId(passenger.getId().toString())
                    .fullName(passenger.getFullName())
                    .birthDate(passenger.getBirthDate() != null ? passenger.getBirthDate().format(DateTimeFormatter.ISO_LOCAL_DATE) : null)
                    .gender(passenger.getGender())
                    .genderText(getGenderText(passenger.getGender()))
                    .idPassport(passenger.getIdPassport());

            if (passengerSeat != null) {
                builder.seatId(passengerSeat.getId())
                        .seatCode(passengerSeat.getSeatCode());
            }

            passengerSeats.add(builder.build());
        }

        return ReadBookingDetailDTO.builder()
                .id(booking.getId())
                .flightId(flight.getId())
                .flightNumber(flight.getId())
                .route(route)
                .classType(classFlight.getClassType())
                .classFlightId(classFlight.getId())
                .contactEmail(booking.getContactEmail())
                .contactPhone(booking.getContactPhone())
                .passengerCount(booking.getPassengerCount())
                .totalPrice(booking.getTotalPrice())
                .status(booking.getStatus())
                .statusText(getStatusText(booking.getStatus()))
                .isDeleted(booking.getIsDeleted())
                .createdAt(booking.getCreatedAt())
                .updatedAt(booking.getUpdatedAt())
                // Flight details
                .originAirportCode(flight.getOriginAirportCode())
                .destinationAirportCode(flight.getDestinationAirportCode())
                .departureTime(flight.getDepartureTime())
                .arrivalTime(flight.getArrivalTime())
                .airplaneModel(flight.getAirplane().getModel())
                .terminal(flight.getTerminal())
                .gate(flight.getGate())
                .baggageAllowance(flight.getBaggageAllowance())
                .flightStatus(flight.getStatus())
                .flightStatusText(getFlightStatusText(flight.getStatus()))
                .flightIsDeleted(flight.getIsDeleted())
                // Class flight details
                .classPrice(classFlight.getPrice())
                .availableSeats(classFlight.getAvailableSeats())
                // Passenger details
                .passengers(passengerSeats)
                .build();
    }
}

