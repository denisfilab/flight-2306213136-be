package apap.ti._5.flight_2306213136_be.restcontroller;

import apap.ti._5.flight_2306213136_be.dto.BaseResponseDTO;
import apap.ti._5.flight_2306213136_be.dto.booking.CreateBookingRequestDTO;
import apap.ti._5.flight_2306213136_be.dto.booking.CreateTwoWayBookingRequestDTO;
import apap.ti._5.flight_2306213136_be.dto.booking.ReadBookingDTO;
import apap.ti._5.flight_2306213136_be.dto.booking.ReadBookingDetailDTO;
import apap.ti._5.flight_2306213136_be.dto.booking.UpdateBookingRequestDTO;
import apap.ti._5.flight_2306213136_be.dto.booking.BookingStatisticsDTO;
import apap.ti._5.flight_2306213136_be.restservice.BookingService;
import apap.ti._5.flight_2306213136_be.restservice.DashboardService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/bookings")
public class BookingController extends BaseController {

    private final BookingService bookingService;

    public BookingController(DashboardService dashboardService, BookingService bookingService) {
        super(dashboardService);
        this.bookingService = bookingService;
    }

    @GetMapping("/all")
    public ResponseEntity<BaseResponseDTO<List<ReadBookingDTO>>> getAllBookings(
            @RequestParam(required = false) String flightId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Boolean includeInactive
    ) {
        try {
            List<ReadBookingDTO> bookings = bookingService.getAllBookings(flightId, status, includeInactive);

            return ResponseEntity.ok(BaseResponseDTO.<List<ReadBookingDTO>>builder()
                    .status(HttpStatus.OK.value())
                    .data(bookings)
                    .message("Bookings retrieved successfully")
                    .timestamp(LocalDateTime.now())
                    .build());
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<BaseResponseDTO<ReadBookingDTO>> getBookingById(@PathVariable String id) {
        try {
            ReadBookingDTO booking = bookingService.getBookingById(id);

            return ResponseEntity.ok(BaseResponseDTO.<ReadBookingDTO>builder()
                    .status(HttpStatus.OK.value())
                    .data(booking)
                    .message("Booking retrieved successfully")
                    .timestamp(LocalDateTime.now())
                    .build());
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @GetMapping("/{id}/detail")
    public ResponseEntity<BaseResponseDTO<ReadBookingDetailDTO>> getBookingDetailById(@PathVariable String id) {
        try {
            ReadBookingDetailDTO booking = bookingService.getBookingDetailById(id);

            return ResponseEntity.ok(BaseResponseDTO.<ReadBookingDetailDTO>builder()
                    .status(HttpStatus.OK.value())
                    .data(booking)
                    .message("Booking detail retrieved successfully")
                    .timestamp(LocalDateTime.now())
                    .build());
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @PostMapping("/create")
    public ResponseEntity<BaseResponseDTO<ReadBookingDTO>> createBooking(
            @Valid @RequestBody CreateBookingRequestDTO dto
    ) {
        try {
            ReadBookingDTO booking = bookingService.createBooking(dto);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(BaseResponseDTO.<ReadBookingDTO>builder()
                            .status(HttpStatus.CREATED.value())
                            .data(booking)
                            .message("Booking created successfully")
                            .timestamp(LocalDateTime.now())
                            .build());
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @PostMapping("/create-two-way")
    public ResponseEntity<BaseResponseDTO<List<ReadBookingDTO>>> createTwoWayBooking(
            @Valid @RequestBody CreateTwoWayBookingRequestDTO dto
    ) {
        try {
            List<ReadBookingDTO> bookings = bookingService.createTwoWayBooking(dto);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(BaseResponseDTO.<List<ReadBookingDTO>>builder()
                            .status(HttpStatus.CREATED.value())
                            .data(bookings)
                            .message("Two-way booking created successfully")
                            .timestamp(LocalDateTime.now())
                            .build());
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @PutMapping("/{id}/update")
    public ResponseEntity<BaseResponseDTO<ReadBookingDTO>> updateBooking(
            @PathVariable String id,
            @Valid @RequestBody UpdateBookingRequestDTO dto
    ) {
        try {
            ReadBookingDTO booking = bookingService.updateBooking(id, dto);

            return ResponseEntity.ok(BaseResponseDTO.<ReadBookingDTO>builder()
                    .status(HttpStatus.OK.value())
                    .data(booking)
                    .message("Booking updated successfully")
                    .timestamp(LocalDateTime.now())
                    .build());
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<BaseResponseDTO<Void>> cancelBooking(@PathVariable String id) {
        try {
            bookingService.cancelBooking(id);

            return ResponseEntity.ok(BaseResponseDTO.<Void>builder()
                    .status(HttpStatus.OK.value())
                    .data(null)
                    .message("Booking cancelled successfully")
                    .timestamp(LocalDateTime.now())
                    .build());
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @PostMapping("/{id}/delete")
    public ResponseEntity<BaseResponseDTO<Void>> deleteBooking(@PathVariable String id) {
        try {
            bookingService.cancelBooking(id);

            return ResponseEntity.ok(BaseResponseDTO.<Void>builder()
                    .status(HttpStatus.OK.value())
                    .data(null)
                    .message("Booking cancelled successfully")
                    .timestamp(LocalDateTime.now())
                    .build());
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @GetMapping("/statistics")
    public ResponseEntity<BaseResponseDTO<BookingStatisticsDTO>> getBookingStatistics(
            @RequestParam(required = false) Integer month,
            @RequestParam(required = false) Integer year
    ) {
        try {
            BookingStatisticsDTO stats = bookingService.getBookingStatistics(month, year);
            return ResponseEntity.ok(BaseResponseDTO.<BookingStatisticsDTO>builder()
                    .status(HttpStatus.OK.value())
                    .data(stats)
                    .message("Booking statistics retrieved successfully")
                    .timestamp(LocalDateTime.now())
                    .build());
        } catch (Exception e) {
            return handleException(e);
        }
    }
}

