package apap.ti._5.flight_2306213136_be.repository;

import java.time.LocalDateTime;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import apap.ti._5.flight_2306213136_be.model.Booking;

public interface BookingRepository extends JpaRepository<Booking, String> {
    
    @Query("SELECT COUNT(b) FROM Booking b WHERE b.createdAt BETWEEN :start AND :end")
    long countBookingsCreatedToday(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

}
