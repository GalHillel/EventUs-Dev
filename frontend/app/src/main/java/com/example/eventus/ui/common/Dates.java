package com.example.eventus.ui.common;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

/** How the app writes dates. */
public final class Dates {
    private static final long MINUTE = 60_000;
    private static final long HOUR = 60 * MINUTE;

    private Dates() {
    }

    public static String day(Date date) {
        return format("d", date);
    }

    public static String month(Date date) {
        return format("MMM", date);
    }

    /** "Today, 20:00", "Tomorrow, 06:30" or "Thu 24 Dec, 20:00". */
    public static String when(Date date, Date now) {
        long days = daysBetween(now, date);
        String day = days == 0 ? "Today" : days == 1 ? "Tomorrow" : days == -1 ? "Yesterday" : format("EEE d MMM", date);
        return day + ", " + format("HH:mm", date);
    }

    /** "Thursday, 24 December 2026". */
    public static String longDay(Date date) {
        return format("EEEE, d MMMM yyyy", date);
    }

    public static String time(Date date) {
        return format("HH:mm", date);
    }

    /** "now", "12m", "3h", "Yesterday" or "4 Dec". */
    public static String ago(Date date, Date now) {
        long passed = now.getTime() - date.getTime();
        if (passed < MINUTE) {
            return "now";
        }
        if (passed < HOUR) {
            return passed / MINUTE + "m";
        }
        long days = daysBetween(date, now);
        return days == 0 ? passed / HOUR + "h" : days == 1 ? "Yesterday" : format("d MMM", date);
    }

    /** ISO 8601 in UTC, the format of the API. */
    public static String iso(Date date) {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.ROOT);
        format.setTimeZone(TimeZone.getTimeZone("UTC"));
        return format.format(date);
    }

    /** Calendar days, so 23:00 to 01:00 is one day. Rounding absorbs a clock change. */
    static long daysBetween(Date from, Date to) {
        return Math.round((midnight(to) - midnight(from)) / (24.0 * HOUR));
    }

    private static long midnight(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTimeInMillis();
    }

    private static String format(String pattern, Date date) {
        return new SimpleDateFormat(pattern, Locale.ENGLISH).format(date);
    }
}
