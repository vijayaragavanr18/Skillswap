package com.skillswap.exchange.util;

import java.sql.Time;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

/**
 * Utility class for date/time operations.
 */
public class CalendarUtil {

    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd");
    private static final SimpleDateFormat TIME_FORMAT = new SimpleDateFormat("HH:mm");
    private static final SimpleDateFormat DATETIME_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    private CalendarUtil() {}

    public static String formatDate(Date date) {
        return date != null ? DATE_FORMAT.format(date) : "N/A";
    }

    public static String formatTime(Time time) {
        return time != null ? TIME_FORMAT.format(time) : "N/A";
    }

    public static String formatTimestamp(Timestamp ts) {
        return ts != null ? DATETIME_FORMAT.format(ts) : "N/A";
    }

    /**
     * Returns minutes until the given timestamp from now.
     */
    public static long minutesUntil(Timestamp target) {
        long diffMs = target.getTime() - System.currentTimeMillis();
        return diffMs / (1000 * 60);
    }

    /**
     * Adds hours to the current time and returns a new Timestamp.
     */
    public static Timestamp addHours(int hours) {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.HOUR_OF_DAY, hours);
        return new Timestamp(cal.getTimeInMillis());
    }

    /**
     * Adds days to a given date.
     */
    public static java.sql.Date addDays(java.sql.Date date, int days) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.add(Calendar.DAY_OF_MONTH, days);
        return new java.sql.Date(cal.getTimeInMillis());
    }

    /**
     * Parses a date string in yyyy-MM-dd format.
     */
    public static java.sql.Date parseDate(String dateStr) {
        try {
            Date parsed = DATE_FORMAT.parse(dateStr);
            return new java.sql.Date(parsed.getTime());
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Parses a time string in HH:mm format.
     */
    public static Time parseTime(String timeStr) {
        try {
            return Time.valueOf(timeStr + ":00");
        } catch (Exception e) {
            return null;
        }
    }
}
