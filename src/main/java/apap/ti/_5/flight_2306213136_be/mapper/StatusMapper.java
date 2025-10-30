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
                                               FlightStatus manualStatus) {
        if (manualStatus == FlightStatus.CANCELLED)
            return FlightStatus.CANCELLED;
        if (manualStatus == FlightStatus.DELAYED)
            return FlightStatus.DELAYED;

        if (current.isBefore(departure))
            return FlightStatus.SCHEDULED;
        else if (!current.isAfter(arrival)) // departure <= now < arrival
            return FlightStatus.IN_FLIGHT;
        else
            return FlightStatus.FINISHED;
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
