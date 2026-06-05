package apap.ti._5.flight_2306213136_be.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "class_flights")
public class ClassFlight {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id; // unique per flight class row

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "flight_id", nullable = false)
    private Flight flight;

    // e.g., "Economy", "Business", "First"
    private String classType;

    private Integer seatCapacity;     // allocated seats for this class
    private Integer availableSeats;   // auto-updated on booking/cancel

    private BigDecimal price;         // price per ticket for this class

    @OneToMany(mappedBy = "classFlight", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Seat> classSeats = new ArrayList<>();
}
