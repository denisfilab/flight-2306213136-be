package apap.ti._5.flight_2306213136_be.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "passengers")
public class Passenger {

    @Id
    @GeneratedValue
    @Column(columnDefinition = "uuid")
    private UUID id;

    private String fullName;
    private LocalDate birthDate;

    /**
     * 1=Male, 2=Female, 3=Other
     */
    private Integer gender;

    private String idPassport;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Seats owned by this passenger (via Seat.passenger)
    @OneToMany(mappedBy = "passenger")
    @Builder.Default
    private List<Seat> seatsList = new ArrayList<>();

    // Many-to-many with Booking via BookingPassenger
    @OneToMany(mappedBy = "passenger", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<BookingPassenger> bookingLinks = new ArrayList<>();

    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
