package com.example.eventus.ui.common;

import static org.junit.Assert.assertEquals;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

public class DatesTest {
    private TimeZone before;

    @Before
    public void useAZoneWithClockChanges() {
        before = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("Asia/Jerusalem"));
    }

    @After
    public void restore() {
        TimeZone.setDefault(before);
    }

    private static Date at(int year, int month, int day, int hour, int minute) {
        Calendar calendar = Calendar.getInstance();
        calendar.clear();
        calendar.set(year, month - 1, day, hour, minute);
        return calendar.getTime();
    }

    @Test
    public void namesTheDaysAroundToday() {
        Date now = at(2026, 12, 16, 23, 30);
        assertEquals("Today, 23:45", Dates.when(at(2026, 12, 16, 23, 45), now));
        assertEquals("Tomorrow, 00:15", Dates.when(at(2026, 12, 17, 0, 15), now));
        assertEquals("Yesterday, 08:00", Dates.when(at(2026, 12, 15, 8, 0), now));
        assertEquals("Fri 18 Dec, 20:00", Dates.when(at(2026, 12, 18, 20, 0), now));
    }

    @Test
    public void countsCalendarDaysAcrossAClockChange() {
        // In 2026 the clock moves forward on 27 March, so that day has 23 hours.
        assertEquals(1, Dates.daysBetween(at(2026, 3, 27, 0, 0), at(2026, 3, 28, 0, 0)));
        assertEquals(2, Dates.daysBetween(at(2026, 3, 26, 22, 0), at(2026, 3, 28, 1, 0)));
    }

    @Test
    public void shortensTheAgeOfAMessage() {
        Date now = at(2026, 12, 16, 12, 0);
        assertEquals("now", Dates.ago(at(2026, 12, 16, 12, 0), now));
        assertEquals("20m", Dates.ago(at(2026, 12, 16, 11, 40), now));
        assertEquals("3h", Dates.ago(at(2026, 12, 16, 9, 0), now));
        assertEquals("Yesterday", Dates.ago(at(2026, 12, 15, 9, 0), now));
        assertEquals("2 Dec", Dates.ago(at(2026, 12, 2, 9, 0), now));
    }

    @Test
    public void sendsDatesInUtc() {
        assertEquals("2026-12-16T18:00:00.000Z", Dates.iso(at(2026, 12, 16, 20, 0)));
    }

    @Test
    public void takesTheInitialsOfAName() {
        assertEquals("ML", Avatars.initials("Maya Levi"));
        assertEquals("M", Avatars.initials(" maya "));
        assertEquals("AC", Avatars.initials("Ana Maria Costa"));
        assertEquals("?", Avatars.initials(""));
    }
}
