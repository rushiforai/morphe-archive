// Runtime hooks for the streak / location / time spoof patches.
package me.toidicakhia.extension.locket.spoof;

import android.location.Location;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import me.toidicakhia.extension.locket.LocketSettings;

@SuppressWarnings("unused")
public final class LocketSpoofs {

    private LocketSpoofs() {}

    /**
     * PastMomentStreak.count deserialization hook (m1b.c).
     */
    public static double spoofStreakCount(double original) {
        if (!LocketSettings.STREAK_SPOOF_ENABLED.isActive()) {
            return original;
        }
        int days = LocketSettings.STREAK_SPOOF_DAYS.get();
        return days > 0 ? days : original;
    }

    /**
     * Display-layer streak hook for widget, profile/journal and streak-ring
     * counts, including cached/offline state where the deserializer hook never runs.
     */
    public static long spoofStreakCount(long original) {
        if (!LocketSettings.STREAK_SPOOF_ENABLED.isActive()) {
            return original;
        }
        int days = LocketSettings.STREAK_SPOOF_DAYS.get();
        return days > 0 ? days : original;
    }

    /** Returns the frozen epoch millis while Spoof time is active and set, otherwise 0. */
    private static long activeSpoofMillis() {
        if (LocketSettings.TIME_SPOOF_ENABLED.isActive()) {
            long spoofed = LocketSettings.TIME_SPOOF_MILLIS.get();
            if (spoofed > 0L) {
                return spoofed;
            }
        }
        return 0L;
    }

    /**
     * Clock-reference hook: every System.currentTimeMillis callable ref.
     */
    public static long nowMillis() {
        long spoofed = activeSpoofMillis();
        return spoofed > 0L ? spoofed : System.currentTimeMillis();
    }

    /** Hooked for app-level {@code java.time.Instant.now()} calls. */
    public static Instant nowInstant() {
        long spoofed = activeSpoofMillis();
        return spoofed > 0L ? Instant.ofEpochMilli(spoofed) : Instant.now();
    }

    /**
     * Hooked at the entry of Locket's caption time formatter ({@code arf.P}): freezes the instant
     * that produces the Captions time card and the time overlay placed on the review photo.
     */
    public static Instant spoofInstant(Instant original) {
        long spoofed = activeSpoofMillis();
        return spoofed > 0L ? Instant.ofEpochMilli(spoofed) : original;
    }

    /** Hooked for app-level {@code java.time.LocalDate.now()} calls. */
    public static LocalDate nowLocalDate() {
        long spoofed = activeSpoofMillis();
        return (spoofed > 0L ? Instant.ofEpochMilli(spoofed) : Instant.now())
                .atZone(ZoneId.systemDefault())
                .toLocalDate();
    }

    /** Hooked for app-level {@code java.time.ZonedDateTime.now()} calls. */
    public static ZonedDateTime nowZonedDateTime() {
        long spoofed = activeSpoofMillis();
        return (spoofed > 0L ? Instant.ofEpochMilli(spoofed) : Instant.now())
                .atZone(ZoneId.systemDefault());
    }

    /** Hooked for app-level {@code java.time.Clock.systemUTC()} calls. */
    public static Clock clockUTC() {
        return new SpoofClock(ZoneOffset.UTC);
    }

    /** Hooked for app-level {@code java.time.Clock.systemDefaultZone()} calls. */
    public static Clock clockDefaultZone() {
        return new SpoofClock(ZoneId.systemDefault());
    }

    /** Spoof-aware Clock: instant() follows {@link #nowMillis()} while the requested zone is kept. */
    private static final class SpoofClock extends Clock {
        private final ZoneId zone;

        SpoofClock(ZoneId zone) {
            this.zone = zone;
        }

        @Override
        public ZoneId getZone() {
            return zone;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return new SpoofClock(zone);
        }

        @Override
        public Instant instant() {
            return Instant.ofEpochMilli(nowMillis());
        }
    }

    /** Hook: a location the app is about to use gets the chosen coordinates when the toggle is on. */
    public static void spoofLocation(Object value) {
        if (value instanceof Location && LocketSettings.LOCATION_SPOOF_ENABLED.isActive()
                && LocketSettings.hasSpoofCoordinates()) {
            Location location = (Location) value;
            location.setLatitude(LocketSettings.getSpoofLatitude());
            location.setLongitude(LocketSettings.getSpoofLongitude());
        }
    }
}
