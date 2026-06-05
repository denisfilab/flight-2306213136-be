package apap.ti._5.flight_2306213136_be.enums;

import lombok.Getter;

@Getter
public enum FlightStatus {
    SCHEDULED(1, "Scheduled", "Penerbangan sudah dijadwalkan."),
    IN_FLIGHT(2, "In Flight", "Penerbangan sedang berlangsung."),
    FINISHED(3, "Finished", "Penerbangan selesai."),
    DELAYED(4, "Delayed", "Keberangkatan tertunda."),
    CANCELLED(5, "Cancelled", "Penerbangan dibatalkan oleh maskapai.");

    private final int code;
    private final String label;
    private final String description;

    FlightStatus(int code, String label, String description) {
        this.code = code;
        this.label = label;
        this.description = description;
    }

    public static FlightStatus fromCode(int code) {
        for (FlightStatus status : values()) {
            if (status.code == code) return status;
        }
        throw new IllegalArgumentException("Unknown FlightStatus code: " + code);
    }
}
