package apap.ti._5.flight_2306213136_be.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import apap.ti._5.flight_2306213136_be.model.Airplane;

public interface AirplaneRepository extends JpaRepository<Airplane, String> {
    
    @Query("SELECT a FROM Airplane a WHERE a.isDeleted = false")
    List<Airplane> findAllNotDeleted();
    
    @Query("SELECT a FROM Airplane a")
    List<Airplane> findAllIncludingDeleted();
}
