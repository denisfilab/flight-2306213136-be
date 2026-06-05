package apap.ti._5.flight_2306213136_be.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

import java.io.Serializable;
import java.util.UUID;

@Embeddable
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookingPassengerId implements Serializable {

    @Column(name = "booking_id")
    private String bookingId;

    @Column(name = "passenger_id", columnDefinition = "uuid")
    private UUID passengerId;
}
