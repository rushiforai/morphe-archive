/*
 * Copyright (C) 2026 toidicakhia
 * GPL-3.0-or-later; see LICENSE.
 */
package me.toidicakhia.extension.locket.displaytime;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.Locale;
import me.toidicakhia.extension.shared.reflect.Reflect;

/** One native history-byline capture argument; no model, upload, clock, or network operation. */
public final class PostCaptureTimeBridge {
    private PostCaptureTimeBridge() {}

    public static String formatDetailed(Instant capture) {
        return DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT)
                .withLocale(Locale.getDefault()).withZone(ZoneId.systemDefault()).format(capture);
    }

    public static int captureTimeRevision() {
        return PostCaptureTimeSettings.captureTimeRevision();
    }

    /**
     * Evaluated inside the native capture formatter call. Its composer observation keys this
     * Compose group to the selected revision; no composer flag or real timestamp is changed.
     */
    public static Instant captureTimeWithRevision(Object composer, Object stockInstant) {
        if (composer != null) {
            try {
                Reflect.method(composer.getClass(), "i", Object.class)
                        .invoke(composer, captureTimeRevision());
            } catch (Throwable ignored) {
                // The supported class and method are verified during patching.
            }
        }
        return captureTime(stockInstant);
    }

    /**
     * Receives the fresh value produced by native {@code hm7.e()}. The patch verifies that exact
     * method lineage and el7's history formatter structurally, so no generic model detection is
     * needed here. OFF or any invalid value returns the identical original object. ON constructs a
     * separate immutable Instant. The viewer's real reference time is neither passed nor modified.
     */
    public static Instant captureTime(Object stockInstant) {
        if (!(stockInstant instanceof Instant) || !PostCaptureTimeSettings.isActive()) {
            return stockInstant instanceof Instant ? (Instant) stockInstant : null;
        }
        try {
            return PostCaptureTimeMath.checkedInstant(PostCaptureTimeSettings.snapshot().epochSeconds);
        } catch (RuntimeException invalidPersistedValue) {
            return (Instant) stockInstant;
        }
    }
}
