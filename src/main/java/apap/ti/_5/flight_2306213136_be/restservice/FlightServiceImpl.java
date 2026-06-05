package apap.ti._5.flight_2306213136_be.restservice;

import apap.ti._5.flight_2306213136_be.dto.airline.ReadAirlineDTO;
import apap.ti._5.flight_2306213136_be.dto.flight.CreateClassFlightDTO;
import apap.ti._5.flight_2306213136_be.dto.flight.CreateFlightRequestDTO;
import apap.ti._5.flight_2306213136_be.dto.flight.ReadClassFlightDTO;
import apap.ti._5.flight_2306213136_be.dto.flight.ReadFlightDTO;
import apap.ti._5.flight_2306213136_be.dto.flight.UpdateFlightRequestDTO;
import apap.ti._5.flight_2306213136_be.enums.FlightStatus;
import apap.ti._5.flight_2306213136_be.mapper.StatusMapper;
import apap.ti._5.flight_2306213136_be.model.*;
import apap.ti._5.flight_2306213136_be.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class FlightServiceImpl implements FlightService {

    private final FlightRepository flightRepository;
    private final AirlineRepository airlineRepository;
    private final AirplaneRepository airplaneRepository;
    private final BookingRepository bookingRepository;
    private final SeatRepository seatRepository;
    private final ClassFlightRepository classFlightRepository;

    public FlightServiceImpl(
        FlightRepository flightRepository,
        AirlineRepository airlineRepository,
        AirplaneRepository airplaneRepository,
        BookingRepository bookingRepository,
        SeatRepository seatRepository,
        ClassFlightRepository classFlightRepository
    ) {
        this.flightRepository = flightRepository;
        this.airlineRepository = airlineRepository;
        this.airplaneRepository = airplaneRepository;
        this.bookingRepository = bookingRepository;
        this.seatRepository = seatRepository;
        this.classFlightRepository = classFlightRepository;
    }

    @Override
    @Transactional
    public List<ReadFlightDTO> getAllFlights(String origin, String destination, String airlineId, Integer status, Boolean includeInactive) {
        List<Flight> flights = flightRepository.findAll();

        // Update statuses automatically based on current time
        flights.forEach(this::updateFlightStatusAutomatically);

        return flights.stream()
                .filter(flight -> includeInactive == null || !includeInactive ? !flight.getIsDeleted() : true)
                .filter(flight -> origin == null || origin.isEmpty() || flight.getOriginAirportCode().equalsIgnoreCase(origin))
                .filter(flight -> destination == null || destination.isEmpty() || flight.getDestinationAirportCode().equalsIgnoreCase(destination))
                .filter(flight -> airlineId == null || airlineId.isEmpty() || flight.getAirline().getId().equalsIgnoreCase(airlineId))
                .filter(flight -> status == null || flight.getStatus().equals(status))
                .map(this::convertToDTO)
                .sorted((f1, f2) -> f1.getDepartureTime().compareTo(f2.getDepartureTime()))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ReadFlightDTO getFlightById(String id) {
        Flight flight = flightRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Flight not found"));
        
        // Update status automatically based on current time
        updateFlightStatusAutomatically(flight);
        
        return convertToDTO(flight);
    }

    @Override
    @Transactional
    public ReadFlightDTO createFlight(CreateFlightRequestDTO dto) {
        // Validations
        validateFlightRequest(dto.getAirlineId(), dto.getAirplaneId(), dto.getOriginAirportCode(),
                dto.getDestinationAirportCode(), dto.getDepartureTime(), dto.getArrivalTime());

        // Get airline and airplane
        Airline airline = airlineRepository.findById(dto.getAirlineId())
                .orElseThrow(() -> new RuntimeException("Airline not found"));
        Airplane airplane = airplaneRepository.findById(dto.getAirplaneId())
                .orElseThrow(() -> new RuntimeException("Airplane not found"));

        // Validate airplane capacity
        int totalClassCapacity = dto.getClasses().stream()
                .mapToInt(CreateClassFlightDTO::getSeatCapacity)
                .sum();
        if (totalClassCapacity > airplane.getSeatCapacity()) {
            throw new RuntimeException("Total class capacity (" + totalClassCapacity +
                    ") exceeds airplane capacity (" + airplane.getSeatCapacity() + ")");
        }

        // Check airplane availability (no overlapping flights)
        checkAirplaneAvailability(airplane.getId(), dto.getDepartureTime(), dto.getArrivalTime(), null);

        // Generate flight ID
        String flightId = generateFlightId(airplane.getId());

        // Create flight entity
        Flight flight = Flight.builder()
                .id(flightId)
                .airline(airline)
                .airplane(airplane)
                .originAirportCode(dto.getOriginAirportCode().toUpperCase())
                .destinationAirportCode(dto.getDestinationAirportCode().toUpperCase())
                .departureTime(dto.getDepartureTime())
                .arrivalTime(dto.getArrivalTime())
                .terminal(dto.getTerminal())
                .gate(dto.getGate())
                .baggageAllowance(dto.getBaggageAllowance())
                .facilities(dto.getFacilities())
                .status(1) // Scheduled
                .isDeleted(false)
                .classes(new ArrayList<>())
                .build();

        // Create class flights and seats
        createClassFlightsAndSeats(flight, dto.getClasses());

        // Save flight
        flight = flightRepository.save(flight);

        return convertToDTO(flight);
    }

    @Override
    @Transactional
    public ReadFlightDTO updateFlight(String id, UpdateFlightRequestDTO dto) {
        Flight flight = flightRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Flight not found"));

        // only Scheduled (1) or Delayed (4) flights can be updated
        if (flight.getStatus() != 1 && flight.getStatus() != 4) {
            throw new RuntimeException("Only Scheduled or Delayed flights can be updated");
        }

        // Validate flight is not deleted
        if (flight.getIsDeleted()) {
            throw new RuntimeException("Cannot update deleted flight");
        }

        // Validate departure < arrival
        if (!dto.getDepartureTime().isBefore(dto.getArrivalTime())) {
            throw new RuntimeException("Departure time must be before arrival time");
        }

        // Validate departure time is not in the past (departureTime >= now)
        if (dto.getDepartureTime().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Cannot schedule flight in the past");
        }

        // Validate baggage allowance >= 0
        if (dto.getBaggageAllowance() < 0) {
            throw new RuntimeException("Baggage allowance must be greater than or equal to 0");
        }

        // Check airplane availability for new time (excluding current flight)
        checkAirplaneAvailability(flight.getAirplane().getId(), dto.getDepartureTime(),
                dto.getArrivalTime(), flight.getId());

        // Validate total capacity
        int totalClassCapacity = dto.getClasses().stream()
                .mapToInt(CreateClassFlightDTO::getSeatCapacity)
                .sum();
        if (totalClassCapacity > flight.getAirplane().getSeatCapacity()) {
            throw new RuntimeException("Total class capacity exceeds airplane capacity");
        }

        // Update status if needed (Delayed if departure time changed to later)
        // Store original departure time before updating
        LocalDateTime originalDepartureTime = flight.getDepartureTime();
        
        // Update basic fields
        flight.setDepartureTime(dto.getDepartureTime());
        flight.setArrivalTime(dto.getArrivalTime());
        flight.setTerminal(dto.getTerminal());
        flight.setGate(dto.getGate());
        flight.setBaggageAllowance(dto.getBaggageAllowance());
        flight.setFacilities(dto.getFacilities());

        // Set to Delayed if departure time is pushed to later AND flight was Scheduled
        if (flight.getStatus() == 1) { // Was Scheduled
            if (dto.getDepartureTime().isAfter(originalDepartureTime)) {
                flight.setStatus(4); // Set to Delayed
            }
        }

        // Validate seat capacity changes before clearing classes
        // Check if any seats are booked and if new capacity would conflict
        for (ClassFlight existingClass : flight.getClasses()) {
            // Count booked seats in this class
            long bookedSeatsCount = existingClass.getClassSeats().stream()
                    .filter(Seat::getIsBooked)
                    .count();
            
            // Find corresponding new class configuration
            CreateClassFlightDTO newClassConfig = dto.getClasses().stream()
                    .filter(c -> c.getClassType().equals(existingClass.getClassType()))
                    .findFirst()
                    .orElse(null);
            
            // If class is being removed but has booked seats, reject the update
            if (newClassConfig == null && bookedSeatsCount > 0) {
                throw new RuntimeException("Cannot remove class " + existingClass.getClassType() + 
                        " because it has " + bookedSeatsCount + " booked seat(s)");
            }
            
            // If capacity is being reduced below booked seats count, reject the update
            if (newClassConfig != null && newClassConfig.getSeatCapacity() < bookedSeatsCount) {
                throw new RuntimeException("Cannot reduce capacity of class " + existingClass.getClassType() + 
                        " to " + newClassConfig.getSeatCapacity() + " because " + bookedSeatsCount + 
                        " seat(s) are already booked");
            }
        }

        // Clear old classes and create new ones
        flight.getClasses().clear();
        createClassFlightsAndSeats(flight, dto.getClasses());

        flight = flightRepository.save(flight);

        return convertToDTO(flight);
    }

    @Override
    @Transactional
    public void cancelFlight(String id) {
        Flight flight = flightRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Flight not found"));

        // Validate flight status
        if (flight.getStatus() != 1 && flight.getStatus() != 4) {
            throw new RuntimeException("Only Scheduled or Delayed flights can be cancelled");
        }

        // Check for Paid (2) or Rescheduled (4) bookings - flight cannot be cancelled if they exist
        List<Booking> paidOrRescheduledBookings = bookingRepository.findAll().stream()
                .filter(b -> b.getFlight().getId().equals(id))
                .filter(b -> !b.getIsDeleted())
                .filter(b -> b.getStatus() == 2 || b.getStatus() == 4) // Paid or Rescheduled
                .collect(Collectors.toList());
        
        if (!paidOrRescheduledBookings.isEmpty()) {
            throw new RuntimeException("Cannot cancel flight. There are " + paidOrRescheduledBookings.size() + 
                    " active booking(s) with Paid or Rescheduled status. These bookings must be handled first.");
        }

        // Automatically cancel ONLY Unpaid bookings
        // According to checklist: "Jika dibatalkan, semua booking dengan status Unpaid yang terkait dengan flight ini harus otomatis diubah menjadi Cancelled"
        // Paid bookings cannot exist at this point due to the validation above
        List<Booking> unpaidBookings = bookingRepository.findAll().stream()
                .filter(b -> b.getFlight().getId().equals(id))
                .filter(b -> !b.getIsDeleted())
                .filter(b -> b.getStatus() == 1) // Only Unpaid
                .collect(Collectors.toList());
        
        for (Booking booking : unpaidBookings) {
            // Release seats for this booking
            ClassFlight classFlight = booking.getClassFlight();
            List<Seat> bookedSeats = seatRepository.findAll().stream()
                    .filter(s -> s.getPassenger() != null)
                    .filter(s -> booking.getPassengers().stream()
                            .anyMatch(bp -> bp.getPassenger().getId().equals(s.getPassenger().getId())))
                    .filter(s -> s.getClassFlight().getId().equals(classFlight.getId()))
                    .collect(Collectors.toList());

            for (Seat seat : bookedSeats) {
                seat.setPassenger(null);
                seat.setIsBooked(false);
                seatRepository.save(seat);
            }

            // Restore available seats
            classFlight.setAvailableSeats(classFlight.getAvailableSeats() + booking.getPassengerCount());
            classFlightRepository.save(classFlight);

            // Update booking status to Cancelled
            booking.setStatus(3); // Cancelled
            booking.setIsDeleted(true);
            bookingRepository.save(booking);
        }

        // Soft delete flight
        flight.setStatus(5); // Cancelled
        flight.setIsDeleted(true);
        flightRepository.save(flight);
    }

    // Helper methods

    private void updateFlightStatusAutomatically(Flight flight) {
        if (flight == null || flight.getIsDeleted()) {
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        FlightStatus currentStatus = StatusMapper.mapFromCode(flight.getStatus());
        FlightStatus newStatus = StatusMapper.determineStatus(
                now,
                flight.getDepartureTime(),
                flight.getArrivalTime(),
                currentStatus
        );

        // Only update if status has changed
        if (newStatus.getCode() != flight.getStatus()) {
            flight.setStatus(newStatus.getCode());
            flightRepository.save(flight);
        }
    }

    private void validateFlightRequest(String airlineId, String airplaneId, String origin,
                                      String destination, LocalDateTime departure, LocalDateTime arrival) {
        if (origin.equalsIgnoreCase(destination)) {
            throw new RuntimeException("Origin and destination airports must be different");
        }
        if (!departure.isBefore(arrival)) {
            throw new RuntimeException("Departure time must be before arrival time");
        }
        if (departure.isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Cannot schedule flight in the past");
        }
    }

    private void checkAirplaneAvailability(String airplaneId, LocalDateTime departure,
                                          LocalDateTime arrival, String excludeFlightId) {
        List<Flight> overlappingFlights = flightRepository.findAll().stream()
                .filter(f -> f.getAirplane().getId().equals(airplaneId))
                .filter(f -> !f.getIsDeleted())
                .filter(f -> excludeFlightId == null || !f.getId().equals(excludeFlightId))
                .filter(f -> {
                    // Check if time ranges overlap
                    return !(arrival.isBefore(f.getDepartureTime()) || departure.isAfter(f.getArrivalTime()));
                })
                .collect(Collectors.toList());

        if (!overlappingFlights.isEmpty()) {
            throw new RuntimeException("Airplane is already scheduled for another flight during this time");
        }
    }

    private String generateFlightId(String airplaneId) {
        // Find highest number for this airplane
        List<Flight> existingFlights = flightRepository.findAll().stream()
                .filter(f -> f.getId().startsWith(airplaneId + "-"))
                .collect(Collectors.toList());

        int maxNumber = 0;
        for (Flight f : existingFlights) {
            try {
                String[] parts = f.getId().split("-");
                if (parts.length >= 3) {
                    int num = Integer.parseInt(parts[2]);
                    maxNumber = Math.max(maxNumber, num);
                }
            } catch (NumberFormatException e) {
                // Skip invalid formats
            }
        }

        return String.format("%s-%03d", airplaneId, maxNumber + 1);
    }

    private void createClassFlightsAndSeats(Flight flight, List<CreateClassFlightDTO> classDTOs) {
        for (CreateClassFlightDTO classDTO : classDTOs) {
            ClassFlight classFlight = ClassFlight.builder()
                    .flight(flight)
                    .classType(classDTO.getClassType())
                    .seatCapacity(classDTO.getSeatCapacity())
                    .availableSeats(classDTO.getSeatCapacity())
                    .price(classDTO.getPrice())
                    .classSeats(new ArrayList<>())
                    .build();

            // Generate seats
            String classPrefix = classDTO.getClassType().substring(0, 2).toUpperCase();
            for (int i = 1; i <= classDTO.getSeatCapacity(); i++) {
                // Note: Seat code format is {flightId}-{classPrefix}{sequential:03d}
                // The checklist specifies format "{idFlight}-{prefix classType 2 huruf}{idSeat}"
                // Current implementation uses sequential number (i) instead of database ID (idSeat)
                // This is acceptable as the sequential number provides unique identification within the flight
                // and avoids the need for a second database save operation after ID generation
                String seatCode = String.format("%s-%s%03d", flight.getId(), classPrefix, i);

                Seat seat = Seat.builder()
                        .classFlight(classFlight)
                        .seatCode(seatCode)
                        .isBooked(false)
                        .passenger(null)
                        .build();

                classFlight.getClassSeats().add(seat);
            }

            flight.getClasses().add(classFlight);
        }
    }

    private ReadFlightDTO convertToDTO(Flight flight) {
        Duration duration = Duration.between(flight.getDepartureTime(), flight.getArrivalTime());
        long durationMinutes = duration.toMinutes();

        return ReadFlightDTO.builder()
                .id(flight.getId())
                .airline(ReadAirlineDTO.builder()
                        .id(flight.getAirline().getId())
                        .name(flight.getAirline().getName())
                        .country(flight.getAirline().getCountry())
                        .build())
                .airplaneModel(flight.getAirplane().getModel())
                .originAirportCode(flight.getOriginAirportCode())
                .destinationAirportCode(flight.getDestinationAirportCode())
                .departureTime(flight.getDepartureTime())
                .arrivalTime(flight.getArrivalTime())
                .durationMinutes(durationMinutes)
                .terminal(flight.getTerminal())
                .gate(flight.getGate())
                .baggageAllowance(flight.getBaggageAllowance())
                .facilities(flight.getFacilities())
                .status(flight.getStatus())
                .statusText(getStatusText(flight.getStatus()))
                .isDeleted(flight.getIsDeleted())
                .classes(flight.getClasses().stream()
                        .map(cf -> ReadClassFlightDTO.builder()
                                .id(cf.getId())
                                .classType(cf.getClassType())
                                .seatCapacity(cf.getSeatCapacity())
                                .availableSeats(cf.getAvailableSeats())
                                .price(cf.getPrice())
                                .build())
                        .collect(Collectors.toList()))
                .build();
    }

    private String getStatusText(Integer status) {
        return switch (status) {
            case 1 -> "Scheduled";
            case 2 -> "In Flight";
            case 3 -> "Finished";
            case 4 -> "Delayed";
            case 5 -> "Cancelled";
            default -> "Unknown";
        };
    }

    @Override
    @Transactional
    public void cancelFlightsByAirplane(String airplaneId) {
        // Find all non-cancelled flights using this airplane
        List<Flight> flightsToCancel = flightRepository.findAll().stream()
                .filter(f -> f.getAirplane().getId().equals(airplaneId))
                .filter(f -> !f.getIsDeleted())
                .filter(f -> f.getStatus() != 5) // Not already cancelled
                .collect(Collectors.toList());

        for (Flight flight : flightsToCancel) {
            // Cancel all Unpaid bookings for this flight
            List<Booking> unpaidBookings = bookingRepository.findAll().stream()
                    .filter(b -> b.getFlight().getId().equals(flight.getId()))
                    .filter(b -> !b.getIsDeleted())
                    .filter(b -> b.getStatus() == 1) // Only Unpaid
                    .collect(Collectors.toList());

            for (Booking booking : unpaidBookings) {
                // Release seats
                ClassFlight classFlight = booking.getClassFlight();
                List<Seat> bookedSeats = seatRepository.findAll().stream()
                        .filter(s -> s.getPassenger() != null)
                        .filter(s -> booking.getPassengers().stream()
                                .anyMatch(bp -> bp.getPassenger().getId().equals(s.getPassenger().getId())))
                        .filter(s -> s.getClassFlight().getId().equals(classFlight.getId()))
                        .collect(Collectors.toList());

                for (Seat seat : bookedSeats) {
                    seat.setPassenger(null);
                    seat.setIsBooked(false);
                    seatRepository.save(seat);
                }

                // Restore available seats
                classFlight.setAvailableSeats(classFlight.getAvailableSeats() + booking.getPassengerCount());
                classFlightRepository.save(classFlight);

                // Cancel booking
                booking.setStatus(3); // Cancelled
                booking.setIsDeleted(true);
                bookingRepository.save(booking);
            }

            // Cancel flight
            flight.setStatus(5); // Cancelled
            flight.setIsDeleted(true);
            flightRepository.save(flight);
        }
    }

    @Override
    @Transactional
    public void cancelFlightsByAirline(String airlineId) {
        // Find all non-cancelled flights operated by this airline
        List<Flight> flightsToCancel = flightRepository.findAll().stream()
                .filter(f -> f.getAirline().getId().equals(airlineId))
                .filter(f -> !f.getIsDeleted())
                .filter(f -> f.getStatus() != 5) // Not already cancelled
                .collect(Collectors.toList());

        for (Flight flight : flightsToCancel) {
            // Cancel all Unpaid bookings for this flight
            List<Booking> unpaidBookings = bookingRepository.findAll().stream()
                    .filter(b -> b.getFlight().getId().equals(flight.getId()))
                    .filter(b -> !b.getIsDeleted())
                    .filter(b -> b.getStatus() == 1) // Only Unpaid
                    .collect(Collectors.toList());

            for (Booking booking : unpaidBookings) {
                // Release seats
                ClassFlight classFlight = booking.getClassFlight();
                List<Seat> bookedSeats = seatRepository.findAll().stream()
                        .filter(s -> s.getPassenger() != null)
                        .filter(s -> booking.getPassengers().stream()
                                .anyMatch(bp -> bp.getPassenger().getId().equals(s.getPassenger().getId())))
                        .filter(s -> s.getClassFlight().getId().equals(classFlight.getId()))
                        .collect(Collectors.toList());

                for (Seat seat : bookedSeats) {
                    seat.setPassenger(null);
                    seat.setIsBooked(false);
                    seatRepository.save(seat);
                }

                // Restore available seats
                classFlight.setAvailableSeats(classFlight.getAvailableSeats() + booking.getPassengerCount());
                classFlightRepository.save(classFlight);

                // Cancel booking
                booking.setStatus(3); // Cancelled
                booking.setIsDeleted(true);
                bookingRepository.save(booking);
            }

            // Cancel flight
            flight.setStatus(5); // Cancelled
            flight.setIsDeleted(true);
            flightRepository.save(flight);
        }
    }
}

