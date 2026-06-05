package apap.ti._5.flight_2306213136_be.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


import java.time.LocalDateTime;
import java.util.List;


import java.util.ArrayList;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "airlines")
public class Airline {

    @Id
    @Column(length = 3) // IATA-like code, e.g., "GA", "SQ"
    private String id;

    private String name;
    private String country;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // 1 Airline -> * Airplane
    @OneToMany(mappedBy = "airline", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Airplane> airplanes = new ArrayList<>();

    // 1 Airline -> * Flight
    @OneToMany(mappedBy = "airline", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Flight> flights = new ArrayList<>();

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
