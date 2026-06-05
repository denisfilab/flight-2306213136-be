package apap.ti._5.flight_2306213136_be.restservice;

import apap.ti._5.flight_2306213136_be.dto.booking.CreateBookingRequestDTO;
import apap.ti._5.flight_2306213136_be.dto.booking.CreateTwoWayBookingRequestDTO;
import apap.ti._5.flight_2306213136_be.dto.booking.ReadBookingDTO;
import apap.ti._5.flight_2306213136_be.dto.booking.ReadBookingDetailDTO;
import apap.ti._5.flight_2306213136_be.dto.booking.UpdateBookingRequestDTO;
import apap.ti._5.flight_2306213136_be.dto.booking.BookingStatisticsDTO;

import java.util.List;

public interface BookingService {
    List<ReadBookingDTO> getAllBookings(String flightId, Integer status, Boolean includeInactive);
    ReadBookingDTO getBookingById(String id);
    ReadBookingDetailDTO getBookingDetailById(String id);
    ReadBookingDTO createBooking(CreateBookingRequestDTO dto);
    List<ReadBookingDTO> createTwoWayBooking(CreateTwoWayBookingRequestDTO dto);
    ReadBookingDTO updateBooking(String id, UpdateBookingRequestDTO dto);
    void cancelBooking(String id);
    BookingStatisticsDTO getBookingStatistics(Integer month, Integer year);
}

