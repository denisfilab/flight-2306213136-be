package apap.ti._5.flight_2306213136_be.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import apap.ti._5.flight_2306213136_be.model.Airline;


public interface AirlineRepository extends JpaRepository<Airline, String> {
    
    @Query("SELECT COUNT(a) FROM Airline a")
    long countAirline();

    @Query("SELECT a FROM Airline a")
    List<Airline> findAllAirlines();
}
