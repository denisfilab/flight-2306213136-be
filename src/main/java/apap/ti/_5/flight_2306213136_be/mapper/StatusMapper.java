package apap.ti._5.flight_2306213136_be.mapper;

import apap.ti._5.flight_2306213136_be.enums.FlightStatus;

import java.time.LocalDateTime;

public class StatusMapper {

    //  @param current current time
    //  @param departure departure time
    //  @param arrival arrival time
    //  @param manualStatus if manually set (Delayed / Cancelled)
  
    public static FlightStatus determineStatus(LocalDateTime current,
                                               LocalDateTime departure,
                                               LocalDateTime arrival,
                                               FlightStatus currentStatus) {
        // Cancelled and Finished are permanent states - no auto-transition
        if (currentStatus == FlightStatus.CANCELLED)
            return FlightStatus.CANCELLED;
        if (currentStatus == FlightStatus.FINISHED)
            return FlightStatus.FINISHED;

        // Time-based automatic transitions
        
        if (current.isBefore(departure)) {
            // Before departure time
            return (currentStatus == FlightStatus.DELAYED) ? FlightStatus.DELAYED : FlightStatus.SCHEDULED;
        } else if (current.isBefore(arrival) || current.isEqual(departure)) {
            // departure <= now < arrival: automatically transition to In Flight
            return FlightStatus.IN_FLIGHT;
        } else {
            // now >= arrival: automatically transition to Finished
            return FlightStatus.FINISHED;
        }
    }

    /**
     * Maps integer code to FlightStatus enum.
     */
    public static FlightStatus mapFromCode(int code) {
        return FlightStatus.fromCode(code);
    }

    /**
     * Maps FlightStatus to database code.
     */
    public static int mapToCode(FlightStatus status) {
        return status.getCode();
    }

    /**
     * Describes possible transitions based on current state.
     */
    public static String getTransitionDescription(FlightStatus status) {
        return switch (status) {
            case SCHEDULED -> "Default saat flight dibuat. Bisa berubah menjadi Delayed atau Cancelled.";
            case IN_FLIGHT -> "Scheduled → In Flight (berdasarkan waktu).";
            case FINISHED -> "In Flight → Finished (berdasarkan waktu).";
            case DELAYED -> "Scheduled → Delayed. Bisa kembali jadi Scheduled atau Cancelled.";
            case CANCELLED -> "Scheduled/Delayed → Cancelled.";
        };
    }
}
