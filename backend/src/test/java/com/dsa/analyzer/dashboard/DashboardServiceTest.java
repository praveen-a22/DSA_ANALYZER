package com.dsa.analyzer.dashboard;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Set;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DashboardServiceTest {

    @Test
    void calculateCurrentStreak_emptySet_shouldReturnZero() {
        assertEquals(0, DashboardService.calculateCurrentStreak(Set.of(), LocalDate.now()));
    }

    @Test
    void calculateCurrentStreak_activeTodayAndYesterday_shouldCountConsecutive() {
        LocalDate today = LocalDate.of(2026, 11, 12);
        Set<LocalDate> days = Set.of(
                LocalDate.of(2026, 11, 10),
                LocalDate.of(2026, 11, 11),
                LocalDate.of(2026, 11, 12)
        );

        int streak = DashboardService.calculateCurrentStreak(days, today);
        assertEquals(3, streak);
    }

    @Test
    void calculateCurrentStreak_submittedYesterdayButNotTodayYet_shouldPreserveStreak() {
        LocalDate today = LocalDate.of(2026, 11, 12);
        Set<LocalDate> days = Set.of(
                LocalDate.of(2026, 11, 9),
                LocalDate.of(2026, 11, 10),
                LocalDate.of(2026, 11, 11)
        );

        int streak = DashboardService.calculateCurrentStreak(days, today);
        assertEquals(3, streak);
    }

    @Test
    void calculateCurrentStreak_gapMoreThanOneDay_shouldResetToZero() {
        LocalDate today = LocalDate.of(2026, 11, 12);
        // Last submission was 3 days ago (Nov 9)
        Set<LocalDate> days = Set.of(
                LocalDate.of(2026, 11, 8),
                LocalDate.of(2026, 11, 9)
        );

        int streak = DashboardService.calculateCurrentStreak(days, today);
        assertEquals(0, streak);
    }

    @Test
    void calculateLongestStreak_multipleActivityBursts_shouldFindMax() {
        Set<LocalDate> days = new TreeSet<>(Set.of(
                // 3 days
                LocalDate.of(2026, 10, 1),
                LocalDate.of(2026, 10, 2),
                LocalDate.of(2026, 10, 3),
                // Gap
                // 5 days
                LocalDate.of(2026, 10, 10),
                LocalDate.of(2026, 10, 11),
                LocalDate.of(2026, 10, 12),
                LocalDate.of(2026, 10, 13),
                LocalDate.of(2026, 10, 14),
                // Gap
                // 2 days
                LocalDate.of(2026, 10, 20),
                LocalDate.of(2026, 10, 21)
        ));

        int longest = DashboardService.calculateLongestStreak(days);
        assertEquals(5, longest);
    }
}
