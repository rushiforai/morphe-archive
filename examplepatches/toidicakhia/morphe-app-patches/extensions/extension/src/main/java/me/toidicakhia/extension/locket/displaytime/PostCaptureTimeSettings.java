/*
 * Copyright (C) 2026 toidicakhia
 * GPL-3.0-or-later; see LICENSE.
 */
package me.toidicakhia.extension.locket.displaytime;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.TimeZone;
import java.util.concurrent.atomic.AtomicLong;

/** Independent defaults-OFF state. Does not use shared LocketSettings/TIME_SPOOF preferences. */
public final class PostCaptureTimeSettings {
    public static final String PREFERENCES_NAME = "locket_post_capture_display_time_v1";
    static final String KEY_ENABLED = "enabled";
    static final String KEY_EPOCH_SECONDS = "epoch_seconds";
    private static final AtomicLong REVISION = new AtomicLong();
    private static final State STOCK = new State(false, 0L, true);
    private static SharedPreferences preferences;
    private static Store store;
    private static volatile State current = STOCK;
    private static volatile boolean patchApplied;

    public static final class State {
        public final boolean enabled;
        public final long epochSeconds;
        public final boolean epochValid;

        State(boolean enabled, long epochSeconds, boolean epochValid) {
            this.enabled = enabled;
            this.epochSeconds = epochSeconds;
            this.epochValid = epochValid;
        }

        public boolean isActive() {
            return enabled && epochValid && patchApplied
                    && !me.toidicakhia.extension.locket.LocketSettings.isPaused();
        }
    }

    /** Focused JVM storage seam; Android production storage is isolated SharedPreferences. */
    public interface Store {
        Boolean readEnabled();
        long readEpochSeconds() throws ClassCastException;
        boolean hasEpochSeconds();
        void write(boolean enabled, long epochSeconds);
    }

    private static final class AndroidStore implements Store {
        @Override public Boolean readEnabled() {
            SharedPreferences value = preferences;
            return value != null && value.contains(KEY_ENABLED) ? value.getBoolean(KEY_ENABLED, false) : null;
        }
        @Override public long readEpochSeconds() {
            return preferences.getLong(KEY_EPOCH_SECONDS, 0L);
        }
        @Override public boolean hasEpochSeconds() {
            return preferences.contains(KEY_EPOCH_SECONDS);
        }
        @Override public void write(boolean enabled, long epochSeconds) {
            SharedPreferences value = preferences;
            if (value != null) {
                value.edit().putBoolean(KEY_ENABLED, enabled).putLong(KEY_EPOCH_SECONDS, epochSeconds).apply();
            }
        }
    }

    private PostCaptureTimeSettings() {}

    /** Loading never enables the spoof. An absent or invalid epoch always renders stock. */
    public static synchronized void initialize(Context context) {
        if (preferences != null || store != null) return;
        if (context != null) {
            Context application = context.getApplicationContext();
            preferences = (application == null ? context : application)
                    .getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
            store = new AndroidStore();
        }
        load(store);
    }

    public static synchronized void markPatchApplied() {
        patchApplied = true;
        me.toidicakhia.extension.locket.LocketSettings.markApplied("postCaptureTimeDisplay");
        invalidate();
    }

    public static State snapshot() {
        return current;
    }

    public static boolean isActive() {
        return current.isActive();
    }

    /** Value observed by the history byline's own Compose key to invalidate live/change/OFF. */
    public static int captureTimeRevision() {
        return REVISION.intValue();
    }

    public static synchronized void saveEpochSeconds(long epochSeconds) {
        State before = current;
        current = new State(before.enabled, PostCaptureTimeMath.checkedInstant(epochSeconds).getEpochSecond(), true);
        write(current);
        invalidatedIfChanged(before);
    }

    public static boolean saveEpochText(String raw) {
        try {
            saveEpochSeconds(PostCaptureTimeMath.parseEpochSeconds(raw));
            return true;
        } catch (IllegalArgumentException error) {
            return false;
        }
    }

    public static boolean saveLocalDateTime(String raw, TimeZone zone) {
        if (zone == null) return false;
        try {
            saveEpochSeconds(PostCaptureTimeMath.parseLocalDateTime(raw, zone.toZoneId()));
            return true;
        } catch (IllegalArgumentException error) {
            return false;
        }
    }

    public static void openSettings(android.content.Context context) {
        android.app.Activity activity = context instanceof android.app.Activity
                ? (android.app.Activity) context : null;
        if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
            new CaptureTimeSheet(activity).show();
        }
    }

    /** Enabling does not change the epoch, reference now, original moment, or clock. */
    public static synchronized boolean setEnabled(boolean enabled) {
        if (enabled && !current.epochValid) return false;
        State before = current;
        current = new State(enabled, before.epochSeconds, before.epochValid);
        write(current);
        invalidatedIfChanged(before);
        return true;
    }

    /** Reset immediately disables the override and restores per-post stock capture values. */
    public static synchronized void reset() {
        State before = current;
        current = STOCK;
        write(current);
        invalidatedIfChanged(before);
    }

    public static String disclosure() {
        return "Local post capture-time text only; does not alter the actual capture time of a post. "
                + "The original saved/API object and real server timestamp remain unchanged. No upload, "
                + "server backdate, device clock, chat or unread-time spoof. Independent of Spoof time.";
    }

    static synchronized void replaceStoreForTest(Store replacement) {
        store = replacement;
        load(replacement);
    }

    static synchronized void resetForTest() {
        store = null;
        preferences = null;
        patchApplied = false;
        current = STOCK;
        invalidate();
    }

    private static void load(Store source) {
        if (source == null) {
            current = STOCK;
            invalidate();
            return;
        }
        try {
            boolean enabled = Boolean.TRUE.equals(source.readEnabled());
            long seconds = PostCaptureTimeMath.checkedInstant(source.readEpochSeconds()).getEpochSecond();
            current = new State(enabled, seconds, true);
            if (!source.hasEpochSeconds()) write(current);
        } catch (IllegalArgumentException | ClassCastException | NullPointerException error) {
            current = new State(false, 0L, false);
        }
        invalidate();
    }

    private static void write(State state) {
        Store currentStore = store;
        if (currentStore != null) currentStore.write(state.enabled, state.epochSeconds);
    }

    private static void invalidatedIfChanged(State before) {
        if (before.enabled != current.enabled || before.epochSeconds != current.epochSeconds
                || before.epochValid != current.epochValid) {
            invalidate();
        }
    }

    private static void invalidate() {
        REVISION.set((REVISION.intValue() + 1) & 0x7fffffff);
    }
}
