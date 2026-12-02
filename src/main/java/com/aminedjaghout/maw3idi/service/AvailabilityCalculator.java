package com.aminedjaghout.maw3idi.service;

import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Pure, dependency-free availability logic — the heart of Maw3idi.
 *
 * <p>Generates candidate start times on a fixed grid (default 15
 * minutes) inside the opening interval, then keeps only the slots where
 * the whole service fits before closing time and does not overlap any
 * active appointment. Kept free of Spring/JPA concerns so it is trivial
 * to unit-test exhaustively.</p>
 */
@Component
public class AvailabilityCalculator {

    /**
     * @param open            opening time of that day; null = closed
     * @param close           closing time; null = closed
     * @param durationMinutes service duration in minutes
     * @param stepMinutes     grid granularity (from configuration)
     * @param bookedStarts    start/end pairs of active appointments that day
     * @return sorted list of free start times
     */
    public List<LocalTime> freeSlots(LocalTime open, LocalTime close, int durationMinutes,
                                     int stepMinutes, List<BookedInterval> bookedStarts) {
        List<LocalTime> slots = new ArrayList<>();
        if (open == null || close == null || durationMinutes <= 0 || stepMinutes <= 0) {
            return slots; // closed day or invalid input
        }
        Duration service = Duration.ofMinutes(durationMinutes);
        Duration step = Duration.ofMinutes(stepMinutes);

        for (LocalTime candidate = open;
             !candidate.plus(service).isAfter(close); // the WHOLE service must fit
             candidate = candidate.plus(step)) {
            final LocalTime start = candidate;
            final LocalTime end = candidate.plus(service);
            boolean conflicts = bookedStarts.stream().anyMatch(b ->
                    start.isBefore(b.end()) && end.isAfter(b.start()));
            if (!conflicts) {
                slots.add(start);
            }
        }
        return slots;
    }

    /** One active appointment's interval on that day. */
    public record BookedInterval(LocalTime start, LocalTime end) { }
}
