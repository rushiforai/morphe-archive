package app.morphe.extension.ghome.gms;

import app.morphe.extension.shared.Logger;

/**
 * Google Home first asks Google Play services' Home service for the home's devices, and waits
 * up to 20 seconds before loading them another way. GmsCore has no Home service, so every cold
 * start waited the whole time. GmsCore never answers, so give up on it right away.
 */
@SuppressWarnings("unused")
public final class HomeServiceTimeoutPatch {
    private static final long TIMEOUT_MILLIS = 1;

    /** Injection point. Called with the wait (a desugared j$.time.Duration). */
    public static Object timeout(Object duration) {
        try {
            if (duration == null) return null;
            Class<?> type = duration.getClass();
            long millis = (long) type.getMethod("toMillis").invoke(duration);
            if (millis <= TIMEOUT_MILLIS) return duration;
            return type.getMethod("ofMillis", long.class).invoke(null, TIMEOUT_MILLIS);
        } catch (Exception ex) {
            Logger.printException(() -> "HomeServiceTimeoutPatch failure", ex);
            return duration;
        }
    }
}
