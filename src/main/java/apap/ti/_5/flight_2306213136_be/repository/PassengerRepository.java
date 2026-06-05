package apap.ti._5.flight_2306213136_be.repository;

import apap.ti._5.flight_2306213136_be.model.Passenger;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface PassengerRepository extends JpaRepository<Passenger, UUID> {
}

