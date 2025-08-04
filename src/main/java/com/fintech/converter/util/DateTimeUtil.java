package com.fintech.converter.util;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;

@Component
public class DateTimeUtil {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final ZoneId UTC_ZONE = ZoneId.of("UTC");

    /**
     * Format LocalDateTime to string
     */
    public String formatDateTime(LocalDateTime dateTime) {
        return dateTime != null ? dateTime.format(DATE_TIME_FORMATTER) : null;
    }

    /**
     * Format LocalDate to string
     */
    public String formatDate(LocalDate date) {
        return date != null ? date.format(DATE_FORMATTER) : null;
    }

    /**
     * Parse string to LocalDateTime
     */
    public LocalDateTime parseDateTime(String dateTimeStr) {
        return LocalDateTime.parse(dateTimeStr, DATE_TIME_FORMATTER);
    }

    /**
     * Parse string to LocalDate
     */
    public LocalDate parseDate(String dateStr) {
        return LocalDate.parse(dateStr, DATE_FORMATTER);
    }

    /**
     * Convert Date to LocalDateTime
     */
    public LocalDateTime dateToLocalDateTime(Date date) {
        return date != null
                ? LocalDateTime.ofInstant(Instant.ofEpochMilli(date.getTime()), UTC_ZONE)
                : null;
    }

    /**
     * Convert LocalDateTime to Date
     */
    public Date localDateTimeToDate(LocalDateTime localDateTime) {
        return localDateTime != null
                ? Date.from(localDateTime.atZone(UTC_ZONE).toInstant())
                : null;
    }

    /**
     * Get LocalDateTime representing 7 days ago
     */
    public LocalDateTime getLastWeek() {
        return LocalDateTime.now().minusDays(7);
    }

    /**
     * Get LocalDateTime representing 30 days ago
     */
    public LocalDateTime getLastMonth() {
        return LocalDateTime.now().minusDays(30);
    }
}
