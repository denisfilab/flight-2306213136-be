package apap.ti._5.flight_2306213136_be.repository;

import apap.ti._5.flight_2306213136_be.model.ClassFlight;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ClassFlightRepository extends JpaRepository<ClassFlight, Integer> {
}

