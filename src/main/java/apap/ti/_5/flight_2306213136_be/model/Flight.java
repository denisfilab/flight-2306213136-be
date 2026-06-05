package apap.ti._5.flight_2306213136_be.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "flights")
public class Flight {

    @Id
    // e.g., "{AirplaneId}-001"
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "airline_id", nullable = false)
    private Airline airline;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "airplane_id", nullable = false)
    private Airplane airplane;

    // IATA-like codes
    @Column(length = 5)
    private String originAirportCode;

    @Column(length = 5)
    private String destinationAirportCode;

    private LocalDateTime departureTime;
    private LocalDateTime arrivalTime;

    private String terminal;
    private String gate;

    private Integer baggageAllowance; // kg

    @Column(columnDefinition = "TEXT")
    private String facilities; // WiFi/meal/etc

    /**
     * 1=Scheduled, 2=InFlight, 3=Finished, 4=Delayed, 5=Cancelled
     */
    private Integer status;

    @OneToMany(mappedBy = "flight", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<ClassFlight> classes = new ArrayList<>();

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @Builder.Default
    private Boolean isDeleted = false;

    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
        if (isDeleted == null) isDeleted = false;
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
