package com.example.appointmentscheduler.util;

import java.time.DateTimeException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.Month;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class DateTimeParserUtil {

    private static final Pattern TIME_12H = Pattern.compile("\\b(1[0-2]|0?[1-9])(:(?:[0-5]\\d))?\\s?(a\\.?m\\.?|p\\.?m\\.?)\\b");
    private static final Pattern TIME_24H = Pattern.compile("\\b([01]?\\d|2[0-3]):([0-5]\\d)\\b");
    private static final Pattern TIME_AT_H = Pattern.compile("\\bat\\s+(1?\\d|2[0-3])\\b"); // 'at 9' -> ambiguous
    private static final Pattern EXPLICIT_DDMMYYYY = Pattern.compile("\\b(0?[1-9]|[12]\\d|3[01])[/-](0?[1-9]|1[0-2])[/-](\\d{4})\\b");
    private static final Pattern EXPLICIT_YYYYMMDD = Pattern.compile("\\b(\\d{4})-(0?[1-9]|1[0-2])-(0?[1-9]|[12]\\d|3[01])\\b");
    private static final Pattern EXPLICIT_DDMM = Pattern.compile("\\b(0?[1-9]|[12]\\d|3[01])[/-](0?[1-9]|1[0-2])\\b");
    private static final Pattern EXPLICIT_DD_MMM_YYYY = Pattern.compile("\\b(0?[1-9]|[12]\\d|3[01])\\s+([A-Za-z]{3,9})\\s+(\\d{4})\\b");
    private static final Pattern EXPLICIT_MMM_DD_YYYY = Pattern.compile("\\b([A-Za-z]{3,9})\\s+(0?[1-9]|[12]\\d|3[01])\\s*(,\\s*)?(\\d{4})?\\b");

    private static final DateTimeFormatter DATE_ISO = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter TIME_ISO = DateTimeFormatter.ofPattern("HH:mm");

    public record ParsedTime(LocalTime time, boolean confident){}
    public record ParsedDate(LocalDate date, boolean confident){}

    public static Optional<ParsedTime> parseTime(String text) {
        var m12 = TIME_12H.matcher(text.toLowerCase(Locale.ROOT));
        if (m12.find()) {
            int hour = Integer.parseInt(m12.group(1));
            String minutes = m12.group(2);
            String meridiem = m12.group(3);
            int min = minutes != null ? Integer.parseInt(minutes.substring(1)) : 0;
            if (meridiem.startsWith("p") && hour != 12) hour += 12;
            if (meridiem.startsWith("a") && hour == 12) hour = 0;
            return Optional.of(new ParsedTime(LocalTime.of(hour, min), true));
        }
        var m24 = TIME_24H.matcher(text);
        if (m24.find()) {
            int hour = Integer.parseInt(m24.group(1));
            int min = Integer.parseInt(m24.group(2));
            return Optional.of(new ParsedTime(LocalTime.of(hour, min), true));
        }
        var atH = TIME_AT_H.matcher(text.toLowerCase(Locale.ROOT));
        if (atH.find()) {
            int hour = Integer.parseInt(atH.group(1));
            return Optional.of(new ParsedTime(LocalTime.of(hour, 0), false)); // ambiguous without am/pm
        }
        return Optional.empty();
    }

    public static Optional<ParsedDate> parseDate(String text, LocalDate baseDate) {
        var lower = text.toLowerCase(Locale.ROOT);

        // Keywords
        if (lower.contains("day after tomorrow")) {
            return Optional.of(new ParsedDate(baseDate.plusDays(2), true));
        }
        if (lower.contains("tomorrow")) {
            return Optional.of(new ParsedDate(baseDate.plusDays(1), true));
        }
        if (lower.contains("today")) {
            return Optional.of(new ParsedDate(baseDate, true));
        }

        // next <weekday>, this <weekday>, <weekday>
        for (DayOfWeek dow : DayOfWeek.values()) {
            var name = dow.name().toLowerCase(Locale.ROOT);
            if (lower.contains("next " + name)) {
                var date = nextDow(baseDate, dow, true);
                return Optional.of(new ParsedDate(date, true));
            }
            if (lower.contains("this " + name)) {
                var date = thisDow(baseDate, dow);
                return Optional.of(new ParsedDate(date, true));
            }
            // standalone weekday -> next occurrence (may be today if matches? here choose next occurrence including today)
            if (lower.matches(".*\\b" + name + "\\b.*")) {
                var date = nextDow(baseDate, dow, false);
                return Optional.of(new ParsedDate(date, false)); // slightly less confident
            }
        }

        // Explicit formats
        Matcher m;
        m = EXPLICIT_DDMMYYYY.matcher(text);
        if (m.find()) {
            int d = Integer.parseInt(m.group(1));
            int mo = Integer.parseInt(m.group(2));
            int y = Integer.parseInt(m.group(3));
            try { return Optional.of(new ParsedDate(LocalDate.of(y, mo, d), true)); } catch (DateTimeException e) { /* fall through */ }
        }
        m = EXPLICIT_YYYYMMDD.matcher(text);
        if (m.find()) {
            int y = Integer.parseInt(m.group(1));
            int mo = Integer.parseInt(m.group(2));
            int d = Integer.parseInt(m.group(3));
            try { return Optional.of(new ParsedDate(LocalDate.of(y, mo, d), true)); } catch (DateTimeException e) { }
        }
        m = EXPLICIT_DD_MMM_YYYY.matcher(text);
        if (m.find()) {
            int d = Integer.parseInt(m.group(1));
            String mon = m.group(2);
            int y = Integer.parseInt(m.group(3));
            try { return Optional.of(new ParsedDate(LocalDate.of(y, monthFrom(mon), d), true)); } catch (DateTimeException e) { }
        }
        m = EXPLICIT_MMM_DD_YYYY.matcher(text);
        if (m.find()) {
            String mon = m.group(1);
            int d = Integer.parseInt(m.group(2));
            String yStr = m.group(4);
            int y = (yStr != null) ? Integer.parseInt(yStr) : baseDate.getYear();
            try { return Optional.of(new ParsedDate(LocalDate.of(y, monthFrom(mon), d), true)); } catch (DateTimeException e) { }
        }
        m = EXPLICIT_DDMM.matcher(text);
        if (m.find()) {
            int d = Integer.parseInt(m.group(1));
            int mo = Integer.parseInt(m.group(2));
            int y = baseDate.getYear();
            try { return Optional.of(new ParsedDate(LocalDate.of(y, mo, d), false)); } catch (DateTimeException e) { }
        }

        return Optional.empty();
    }

    private static LocalDate nextDow(LocalDate base, DayOfWeek desired, boolean strictNextWeek) {
        int diff = desired.getValue() - base.getDayOfWeek().getValue();
        if (diff <= 0) diff += 7;
        if (!strictNextWeek && diff == 7) { // same day mentioned without 'next' -> today
            return base;
        }
        return base.plusDays(diff);
    }

    private static LocalDate thisDow(LocalDate base, DayOfWeek desired) {
        int diff = desired.getValue() - base.getDayOfWeek().getValue();
        if (diff < 0) diff += 7;
        return base.plusDays(diff);
    }

    private static int monthFrom(String name) {
        return Month.valueOf(name.toUpperCase(Locale.ROOT).substring(0,3)).getValue();
    }

    public static String isoDate(LocalDate date) { return date.format(DATE_ISO); }
    public static String isoTime(LocalTime time) { return time.format(TIME_ISO); }
}
