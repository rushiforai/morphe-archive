/*
 * Copyright (C) 2026 toidicakhia
 * GPL-3.0-or-later; see LICENSE.
 */
package me.toidicakhia.extension.locket.displaytime;

import java.time.DateTimeException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Locale;
import me.toidicakhia.extension.locket.LocketStrings;

/** Strict, overflow-safe parsing of signed epoch seconds and real local calendar values. */
public final class PostCaptureTimeMath {
    static final String LOCAL_EDITOR_PATTERN = "yyyy-MM-dd HH:mm";
    private static final DateTimeFormatter LOCAL_FORMAT = new DateTimeFormatterBuilder()
            .append(DateTimeFormatter.ISO_LOCAL_DATE)
            .appendLiteral(' ')
            .appendPattern("HH:mm")
            .toFormatter(Locale.ROOT)
            .withResolverStyle(ResolverStyle.STRICT);

    private PostCaptureTimeMath() {}

    /** No milliseconds, fractional seconds, wraparound, or silent truncation. */
    public static long parseEpochSeconds(String raw) {
        final String value = raw == null ? "" : raw.trim();
        if (value.isEmpty()) {
            throw new IllegalArgumentException("Enter an epoch time in seconds.");
        }
        int start = value.charAt(0) == '+' || value.charAt(0) == '-' ? 1 : 0;
        if (start == value.length()) {
            throw new IllegalArgumentException("Include at least one digit.");
        }
        for (int i = start; i < value.length(); i++) {
            if (value.charAt(i) < '0' || value.charAt(i) > '9') {
                throw new IllegalArgumentException("Use whole decimal epoch seconds only.");
            }
        }
        try {
            return checkedInstant(Long.parseLong(value)).getEpochSecond();
        } catch (NumberFormatException error) {
            throw new IllegalArgumentException("Epoch seconds exceed the signed 64-bit range.", error);
        }
    }

    /** Also validates the native formatter's epoch-millisecond conversion. */
    public static Instant checkedInstant(long epochSeconds) {
        try {
            Instant instant = Instant.ofEpochSecond(epochSeconds);
            instant.toEpochMilli();
            return instant;
        } catch (DateTimeException | ArithmeticException error) {
            throw new IllegalArgumentException("Epoch is outside the native formatter's safe range.", error);
        }
    }

    /** Strict local minute precision; ambiguous DST values choose the earlier offset. */
    public static long parseLocalDateTime(String raw, ZoneId zone) {
        if (zone == null) throw new IllegalArgumentException("Time zone is required.");
        final String value = raw == null ? "" : raw.trim();
        final LocalDateTime local;
        try {
            local = LocalDateTime.parse(value, LOCAL_FORMAT);
        } catch (DateTimeParseException error) {
            throw new IllegalArgumentException("Use a real local date/time: yyyy-MM-dd HH:mm.", error);
        }
        try {
            if (zone.getRules().getValidOffsets(local).isEmpty()) {
                throw new IllegalArgumentException("This local time does not exist in a DST gap.");
            }
            return checkedInstant(local.atZone(zone).toEpochSecond()).getEpochSecond();
        } catch (DateTimeException error) {
            throw new IllegalArgumentException("Local date/time cannot be represented safely.", error);
        }
    }

    /** Leave the local editor empty when its minute cannot round-trip the epoch's offset. */
    public static String formatLocalEditor(long epochSeconds, ZoneId zone) {
        Instant instant = checkedInstant(epochSeconds);
        LocalDateTime local = LocalDateTime.ofInstant(instant, zone);
        String text = LOCAL_FORMAT.format(local);
        try {
            return parseLocalDateTime(text, zone) == epochSeconds - local.getSecond() ? text : "";
        } catch (IllegalArgumentException notRepresentableInEditor) {
            return "";
        }
    }

    public static String previewDate(long epochSeconds, ZoneId zone) {
        try {
            Locale locale = LocketStrings.isVietnamese() ? Locale.forLanguageTag("vi-VN") : Locale.US;
            return DateTimeFormatter.ofPattern("d MMMM yyyy", locale)
                    .withZone(zone).format(checkedInstant(epochSeconds));
        } catch (DateTimeException | NullPointerException error) {
            throw new IllegalArgumentException("Local preview date is not representable.", error);
        }
    }

    public static String previewTime(long epochSeconds, ZoneId zone) {
        try {
            return DateTimeFormatter.ofPattern("HH:mm:ss", Locale.ROOT)
                    .withZone(zone).format(checkedInstant(epochSeconds));
        } catch (DateTimeException | NullPointerException error) {
            throw new IllegalArgumentException("Local preview time is not representable.", error);
        }
    }
}
