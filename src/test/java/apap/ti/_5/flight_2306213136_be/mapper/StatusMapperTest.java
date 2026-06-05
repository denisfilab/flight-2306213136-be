package apap.ti._5.flight_2306213136_be.mapper;

import apap.ti._5.flight_2306213136_be.enums.FlightStatus;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class StatusMapperTest {

    @Test
    void determineStatus_CancelledStatus_RemainsCancelled() {
        // Arrange
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime departure = now.plusHours(1);
        LocalDateTime arrival = now.plusHours(3);

        // Act
        FlightStatus result = StatusMapper.determineStatus(now, departure, arrival, FlightStatus.CANCELLED);

        // Assert
        assertEquals(FlightStatus.CANCELLED, result);
    }

    @Test
    void determineStatus_FinishedStatus_RemainsFinished() {
        // Arrange
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime departure = now.minusHours(3);
        LocalDateTime arrival = now.minusHours(1);

        // Act
        FlightStatus result = StatusMapper.determineStatus(now, departure, arrival, FlightStatus.FINISHED);

        // Assert
        assertEquals(FlightStatus.FINISHED, result);
    }

    @Test
    void determineStatus_BeforeDepartureScheduled_RemainsScheduled() {
        // Arrange
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime departure = now.plusHours(2);
        LocalDateTime arrival = now.plusHours(4);

        // Act
        FlightStatus result = StatusMapper.determineStatus(now, departure, arrival, FlightStatus.SCHEDULED);

        // Assert
        assertEquals(FlightStatus.SCHEDULED, result);
    }

    @Test
    void determineStatus_BeforeDepartureDelayed_RemainsDelayed() {
        // Arrange
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime departure = now.plusHours(2);
        LocalDateTime arrival = now.plusHours(4);

        // Act
        FlightStatus result = StatusMapper.determineStatus(now, departure, arrival, FlightStatus.DELAYED);

        // Assert
        assertEquals(FlightStatus.DELAYED, result);
    }

    @Test
    void determineStatus_BetweenDepartureAndArrival_BecomesInFlight() {
        // Arrange
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime departure = now.minusHours(1);
        LocalDateTime arrival = now.plusHours(1);

        // Act
        FlightStatus result = StatusMapper.determineStatus(now, departure, arrival, FlightStatus.SCHEDULED);

        // Assert
        assertEquals(FlightStatus.IN_FLIGHT, result);
    }

    @Test
    void determineStatus_AtDepartureTime_BecomesInFlight() {
        // Arrange
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime departure = now;
        LocalDateTime arrival = now.plusHours(2);

        // Act
        FlightStatus result = StatusMapper.determineStatus(now, departure, arrival, FlightStatus.SCHEDULED);

        // Assert
        assertEquals(FlightStatus.IN_FLIGHT, result);
    }

    @Test
    void determineStatus_AfterArrival_BecomesFinished() {
        // Arrange
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime departure = now.minusHours(3);
        LocalDateTime arrival = now.minusHours(1);

        // Act
        FlightStatus result = StatusMapper.determineStatus(now, departure, arrival, FlightStatus.IN_FLIGHT);

        // Assert
        assertEquals(FlightStatus.FINISHED, result);
    }

    @Test
    void determineStatus_DelayedToInFlight_WhenDepartureTimePassed() {
        // Arrange
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime departure = now.minusMinutes(30);
        LocalDateTime arrival = now.plusHours(1);

        // Act
        FlightStatus result = StatusMapper.determineStatus(now, departure, arrival, FlightStatus.DELAYED);

        // Assert
        assertEquals(FlightStatus.IN_FLIGHT, result);
    }

    @Test
    void mapFromCode_ValidCode_ReturnsCorrectStatus() {
        // Act & Assert
        assertEquals(FlightStatus.SCHEDULED, StatusMapper.mapFromCode(1));
        assertEquals(FlightStatus.IN_FLIGHT, StatusMapper.mapFromCode(2));
        assertEquals(FlightStatus.FINISHED, StatusMapper.mapFromCode(3));
        assertEquals(FlightStatus.DELAYED, StatusMapper.mapFromCode(4));
        assertEquals(FlightStatus.CANCELLED, StatusMapper.mapFromCode(5));
    }

    @Test
    void mapFromCode_InvalidCode_ThrowsException() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            StatusMapper.mapFromCode(99);
        });
    }

    @Test
    void mapToCode_ValidStatus_ReturnsCorrectCode() {
        // Act & Assert
        assertEquals(1, StatusMapper.mapToCode(FlightStatus.SCHEDULED));
        assertEquals(2, StatusMapper.mapToCode(FlightStatus.IN_FLIGHT));
        assertEquals(3, StatusMapper.mapToCode(FlightStatus.FINISHED));
        assertEquals(4, StatusMapper.mapToCode(FlightStatus.DELAYED));
        assertEquals(5, StatusMapper.mapToCode(FlightStatus.CANCELLED));
    }

    @Test
    void getTransitionDescription_ReturnsDescriptionForAllStatuses() {
        // Act & Assert
        assertNotNull(StatusMapper.getTransitionDescription(FlightStatus.SCHEDULED));
        assertNotNull(StatusMapper.getTransitionDescription(FlightStatus.IN_FLIGHT));
        assertNotNull(StatusMapper.getTransitionDescription(FlightStatus.FINISHED));
        assertNotNull(StatusMapper.getTransitionDescription(FlightStatus.DELAYED));
        assertNotNull(StatusMapper.getTransitionDescription(FlightStatus.CANCELLED));
    }
}

