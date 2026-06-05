package apap.ti._5.flight_2306213136_be.restservice;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import apap.ti._5.flight_2306213136_be.dto.ReadDashboardDTO;
import apap.ti._5.flight_2306213136_be.repository.AirlineRepository;
import apap.ti._5.flight_2306213136_be.repository.BookingRepository;
import apap.ti._5.flight_2306213136_be.repository.FlightRepository;


@Service
public class DashboardServiceImpl implements DashboardService {

    private final BookingRepository bookingRepository;
    private final AirlineRepository airlineRepository;
    private final FlightRepository flightRepository;

    public DashboardServiceImpl(
        BookingRepository bookingRepository,
        AirlineRepository airlineRepository,
        FlightRepository flightRepository
    ) {
        this.bookingRepository = bookingRepository;
        this.airlineRepository = airlineRepository;
        this.flightRepository = flightRepository;
    }

    @Override
    public ReadDashboardDTO getSummary() {
        ReadDashboardDTO summaryData = new ReadDashboardDTO();

        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        LocalDateTime endOfDay = startOfDay.plusDays(1);

        long bookingsToday = bookingRepository.countBookingsCreatedToday(startOfDay, endOfDay);
        long totalAirlines = airlineRepository.countAirline();
        long activeFlightsToday = flightRepository.countActiveFlight();
        
        summaryData.setActiveFlightsToday(activeFlightsToday);
        summaryData.setBookingsToday(bookingsToday);
        summaryData.setTotalAirlines(totalAirlines);

        return summaryData;
    }   

}