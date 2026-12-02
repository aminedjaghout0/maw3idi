package com.aminedjaghout.maw3idi.service;

import com.aminedjaghout.maw3idi.service.AvailabilityCalculator.BookedInterval;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** Exhaustive unit tests for the availability engine (pure logic). */
class AvailabilityCalculatorTest {

    private final AvailabilityCalculator calc = new AvailabilityCalculator();

    private static final LocalTime NINE = LocalTime.of(9, 0);
    private static final LocalTime FIVE_PM = LocalTime.of(17, 0);

    @Test
    void closedDay_hasNoSlots() {
        assertThat(calc.freeSlots(null, FIVE_PM, 30, 15, List.of())).isEmpty();
        assertThat(calc.freeSlots(NINE, null, 30, 15, List.of())).isEmpty();
    }

    @Test
    void fullOpenDay_gridAligned_allFit() {
        // 8h day (09:00-17:00), 30-min service, 15-min grid:
        // starts 09:00..16:30 inclusive -> (480-30)/15 + 1 = 31 slots.
        List<LocalTime> slots = calc.freeSlots(NINE, FIVE_PM, 30, 15, List.of());
        assertThat(slots).hasSize(31);
        assertThat(slots.get(0)).isEqualTo(NINE);
        assertThat(slots.get(slots.size() - 1)).isEqualTo(LocalTime.of(16, 30));
    }

    @Test
    void bookedInterval_blocksEveryOverlappingSlot() {
        // A 10:00-10:30 appointment (30-min service) blocks THREE starts:
        // 09:45 (runs into the booking), 10:00 and 10:15.
        List<BookedInterval> booked = List.of(
                new BookedInterval(LocalTime.of(10, 0), LocalTime.of(10, 30)));
        List<LocalTime> slots = calc.freeSlots(NINE, FIVE_PM, 30, 15, booked);

        assertThat(slots).doesNotContain(LocalTime.of(9, 45),
                LocalTime.of(10, 0), LocalTime.of(10, 15));
        assertThat(slots).hasSize(31 - 3);
        // The true boundaries stay free: 09:30 ends before the booking,
        // 10:30 starts exactly when it ends.
        assertThat(slots).contains(LocalTime.of(9, 30), LocalTime.of(10, 30));
    }

    @Test
    void serviceFillingTheWholeDay_singleSlot() {
        // 8h service on an 8h day -> only the opening time works.
        List<LocalTime> slots = calc.freeSlots(NINE, FIVE_PM, 8 * 60, 15, List.of());
        assertThat(slots).containsExactly(NINE);
    }

    @Test
    void serviceLongerThanTheDay_noSlots() {
        assertThat(calc.freeSlots(NINE, FIVE_PM, 9 * 60, 15, List.of())).isEmpty();
    }

    @Test
    void backToBackBookings_chainCorrectly() {
        // 09:00-10:00 and 10:00-11:00 booked; 10:00 must NOT be offered
        // for a 60-min service (it would overlap the second booking).
        List<BookedInterval> booked = List.of(
                new BookedInterval(NINE, LocalTime.of(10, 0)),
                new BookedInterval(LocalTime.of(10, 0), LocalTime.of(11, 0)));
        List<LocalTime> slots = calc.freeSlots(NINE, FIVE_PM, 60, 15, booked);
        assertThat(slots).doesNotContain(NINE, LocalTime.of(9, 15),
                LocalTime.of(9, 30), LocalTime.of(9, 45),
                LocalTime.of(10, 0), LocalTime.of(10, 15),
                LocalTime.of(10, 30), LocalTime.of(10, 45));
        assertThat(slots).contains(LocalTime.of(11, 0)); // first free start
    }
}
