package app.laftel.extension.player;

import android.content.SharedPreferences;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import app.laftel.extension.bundle.RuntimeBundle;
import app.laftel.extension.settings.PatchSettings;
import app.laftel.extension.shared.Utils;

/**
 * Hold-to-speed-up gesture of the video player (Long press speed patch).
 *
 * The player's {@code useSpeedBoostGesture} module stores two constants when it loads:
 * {@code LoadConstInt 500} (the long press duration in ms) and {@code LoadConstUInt8 2} (the
 * boost rate, passed to the app's own {@code setRate}). The patch registers two runtime bundle
 * edits in group {@link #GROUP}:
 * <ul>
 *   <li>{@code window:<duration>,<rate>}: the module's constant window. {@code duration} is the
 *   offset of the int32 duration, {@code rate} the offset of the uint8 rate.</li>
 *   <li>{@code label:<at>}: the "2배" indicator string (UTF-16, two code units at {@code at}). The
 *   Loop (shorts) player shows the same string and keeps its own 2x boost, so any other value
 *   becomes the generic "배속", which is right for both players.</li>
 * </ul>
 * Off sets the duration to a day, so a long press never starts the boost. A whole rate (1x, 2x,
 * 3x) is written as is. A fractional rate does not fit a uint8, so the bundle sends
 * {@link #SENTINEL} and {@link #remapRate} turns it into the rate on the native side.
 *
 * <p>In-player switch: when the gesture is not off, the window edit also writes {@link #MARKER_MS}
 * as the duration. The gesture handler's setConfig reports every long press handler with the value
 * it stored ({@link #onLongPressConfigured}); the one with the marker is this gesture, and its hold
 * time is set to {@link #APP_DURATION_MS} (switch on) or {@link #OFF_DURATION_MS} (switch off).
 * The switch writes the field of the registered handlers directly, so it applies from the next press.
 *
 * <p>The app only starts the boost when the episode allows speed control; this patch keeps that
 * check and only changes the rate the app itself asks for.
 */
public final class SpeedBoost {

    /** Runtime bundle group and settings key of the Long press speed patch. */
    public static final String GROUP = "speed_boost";

    /** Name the patch registers on the patch settings screen. */
    public static final String PATCH_NAME = "Long press speed";

    private static final String PREF_VALUE = "speed_boost.value";
    private static final String PREF_HOLD_ON = "speed_boost.hold_on";
    private static final String PREF_PLAYER_BUTTON = "speed_boost.player_button";

    /** Setting value: the gesture is off. Otherwise the rate in quarter steps. */
    public static final int OFF = 0;
    /** The app's own boost: 2x. */
    public static final int ORIGINAL = 8;

    /** Rate the bundle sends for a fractional boost. Not a real rate (the player allows 0.25..4). */
    static final int SENTINEL = 200;

    /** A long press of a day: never reached, so the gesture never activates. */
    private static final int OFF_DURATION_MS = 86_400_000;

    /** The app's own hold time for the gesture. */
    static final int APP_DURATION_MS = 500;

    /**
     * Hold time the bundle gives this gesture so the native side can tell its handler apart. No
     * other gesture in the 3.124.0 and 3.126.0 bundles uses it; if the native side missed it, a hold of 497 ms
     * instead of 500 ms is harmless.
     */
    static final int MARKER_MS = 497;

    /** Whether the running bundle carries the marker (set with {@link #activeValue}). */
    private static volatile boolean markerActive;

    /** Long press handlers of this gesture. Dropped handlers go with the GC. Guards {@link #holdOn}. */
    private static final List<WeakReference<LongPressAccess>> handlers = new ArrayList<>();

    /**
     * The in-player switch as last saved, or null before it is read. Changed only after a successful
     * commit and only under the {@link #handlers} lock, together with the handlers' hold time, so a
     * concurrent setConfig cannot write a stale or unsaved value.
     */
    private static Boolean holdOn;

    private static volatile Boolean available;

    /** Boost of the running JS bundle; set when a patched bundle with the edit is prepared. */
    private static volatile int activeValue = ORIGINAL;

    /** Raw rate of the previous {@link #remapRate} call in this process, or NaN before the first. */
    private static double lastRawRate = Double.NaN;
    /** Whether the current run of sentinels started from a real rate in this process. */
    private static boolean sentinelFresh;

    private SpeedBoost() {
    }

    // ---- settings ----

    /** Saved value: {@link #OFF} or quarter steps 1..12; {@link #ORIGINAL} if none or invalid. */
    public static int get() {
        SharedPreferences prefs = PatchSettings.prefs();
        int value = prefs == null ? ORIGINAL : prefs.getInt(PREF_VALUE, ORIGINAL);
        return isValid(value) ? value : ORIGINAL;
    }

    /** @return whether the value was saved. */
    public static boolean set(int value) {
        if (!isValid(value)) throw new IllegalArgumentException("Bad boost value " + value);
        SharedPreferences prefs = PatchSettings.prefs();
        // commit, not apply: the user may restart the process right after this.
        return prefs != null && prefs.edit().putInt(PREF_VALUE, value).commit();
    }

    static boolean isValid(int value) {
        return value == OFF
                || (value >= PlaybackSpeeds.MIN_QUARTERS && value <= PlaybackSpeeds.MAX_QUARTERS);
    }

    /**
     * True if the edit is needed. Always: when the gesture is on, the marker for the in-player
     * switch is written; when it is off, the off duration.
     */
    public static boolean isEnabled() {
        return true;
    }

    public static int getActiveValue() {
        return activeValue;
    }

    /** Settings variant for the runtime bundle cache key. */
    public static String variantKey() {
        return String.valueOf(get());
    }

    /** Called by RuntimeBundle once a patched bundle with this value is going to load. */
    public static void markActive(String variant) {
        try {
            int value = Integer.parseInt(variant);
            if (isValid(value)) {
                activeValue = value;
                markerActive = value != OFF;
            }
        } catch (NumberFormatException ex) {
            Utils.logException("Bad boost variant " + variant, ex);
        }
    }

    /** "끄기", "2배", "1.5배". */
    public static String describe(int value) {
        return value == OFF ? "끄기" : PlaybackSpeeds.label(value) + "배";
    }

    // ---- bundle edits ----

    /** Returns {@code edit} rewritten for {@code variant}. Called by RuntimeBundle. */
    public static RuntimeBundle.Edit apply(RuntimeBundle.Edit edit, String variant) {
        int value = Integer.parseInt(variant);
        if (!isValid(value)) throw new IllegalArgumentException("Bad boost value " + variant);
        String params = edit.params == null ? "" : edit.params;
        byte[] out = edit.original.clone();

        if (params.startsWith("window:")) {
            String[] parts = params.substring(7).split(",");
            if (parts.length != 2) throw new IllegalArgumentException("Bad boost params " + params);
            int durationAt = Integer.parseInt(parts[0]);
            int rateAt = Integer.parseInt(parts[1]);
            if (durationAt < 0 || durationAt + 4 > out.length || rateAt < 0 || rateAt >= out.length) {
                throw new IllegalArgumentException("Boost params out of range " + params);
            }
            if (value == OFF) {
                putInt(out, durationAt, OFF_DURATION_MS);
            } else {
                putInt(out, durationAt, MARKER_MS);
                out[rateAt] = (byte) (value % 4 == 0 ? value / 4 : SENTINEL);
            }
            return edit.withReplacement(out);
        }

        if (params.startsWith("label:")) {
            int at = Integer.parseInt(params.substring(6));
            if (at < 0 || at + 4 > out.length) throw new IllegalArgumentException("Bad label params " + params);
            // Two UTF-16 code units, shared with the Loop indicator (still 2x there): "배속" fits both.
            if (value != OFF && value != ORIGINAL) {
                putChar(out, at, '배');
                putChar(out, at + 2, '속');
            }
            return edit.withReplacement(out);
        }
        throw new IllegalArgumentException("Unknown boost edit params " + params);
    }

    private static void putInt(byte[] out, int at, int value) {
        out[at] = (byte) value;
        out[at + 1] = (byte) (value >> 8);
        out[at + 2] = (byte) (value >> 16);
        out[at + 3] = (byte) (value >> 24);
    }

    private static void putChar(byte[] out, int at, char c) {
        out[at] = (byte) c;
        out[at + 1] = (byte) (c >> 8);
    }

    // ---- in-player switch ----

    /** Whether the Long press speed patch was applied to this app. */
    public static boolean isAvailable() {
        Boolean value = available;
        if (value == null) {
            value = PatchSettings.getAppliedPatchList().contains(PATCH_NAME);
            available = value;
        }
        return value;
    }

    /** The in-player switch: whether a long press speeds up. On by default. */
    public static boolean isHoldOn() {
        synchronized (handlers) {
            return holdOnLocked();
        }
    }

    private static boolean holdOnLocked() {
        if (holdOn == null) {
            SharedPreferences prefs = PatchSettings.prefs();
            holdOn = prefs == null || prefs.getBoolean(PREF_HOLD_ON, true);
        }
        return holdOn;
    }

    /** Saves the in-player switch and applies it to the gesture right away. */
    public static boolean setHoldOn(boolean on) {
        SharedPreferences prefs = PatchSettings.prefs();
        if (prefs == null) return false;
        synchronized (handlers) {
            boolean previous = holdOnLocked();
            if (!prefs.edit().putBoolean(PREF_HOLD_ON, on).commit()) {
                prefs.edit().putBoolean(PREF_HOLD_ON, previous).apply();
                return false;
            }
            holdOn = on;
            applyToHandlersLocked();
        }
        Utils.logInfo("Long press speed switch: " + (on ? "on" : "off"));
        return true;
    }

    /** Patch settings: whether the full screen player shows the switch. On by default. */
    public static boolean isPlayerButtonOn() {
        SharedPreferences prefs = PatchSettings.prefs();
        return prefs == null || prefs.getBoolean(PREF_PLAYER_BUTTON, true);
    }

    public static boolean setPlayerButtonOn(boolean on) {
        SharedPreferences prefs = PatchSettings.prefs();
        if (prefs == null) return false;
        if (!prefs.edit().putBoolean(PREF_PLAYER_BUTTON, on).commit()) {
            prefs.edit().putBoolean(PREF_PLAYER_BUTTON, !on).apply();
            return false;
        }
        PlayerOverlay.refreshAll();
        return true;
    }

    /** Whether the player shows the switch: enabled, and the running bundle has the marker. */
    static boolean isPlayerButtonShown() {
        return isAvailable() && isPlayerButtonOn() && markerActive && activeValue != OFF;
    }

    /** Label of the boost on the switch: "2배", "1.5배". */
    static String activeLabel() {
        return describe(activeValue);
    }

    private static long holdDurationLocked() {
        return holdOnLocked() ? APP_DURATION_MS : OFF_DURATION_MS;
    }

    private static void applyToHandlersLocked() {
        long duration = holdDurationLocked();
        Iterator<WeakReference<LongPressAccess>> it = handlers.iterator();
        while (it.hasNext()) {
            LongPressAccess handler = it.next().get();
            if (handler == null) {
                it.remove();
            } else {
                handler.patch_setMinDurationMs(duration);
            }
        }
    }

    /**
     * Injection point: React Native Gesture Handler stored {@code durationMs} as the hold time of
     * a long press {@code handler}. The marker identifies this gesture.
     */
    public static void onLongPressConfigured(Object handler, long durationMs) {
        try {
            if (durationMs != MARKER_MS || !(handler instanceof LongPressAccess)) return;
            LongPressAccess access = (LongPressAccess) handler;
            boolean known = false;
            long duration;
            synchronized (handlers) {
                Iterator<WeakReference<LongPressAccess>> it = handlers.iterator();
                while (it.hasNext()) {
                    LongPressAccess current = it.next().get();
                    if (current == null) {
                        it.remove();
                    } else if (current == access) {
                        known = true;
                    }
                }
                if (!known) handlers.add(new WeakReference<>(access));
                duration = holdDurationLocked();
                access.patch_setMinDurationMs(duration);
            }
            if (!known) Utils.logDebug("Long press speed handler registered, hold " + duration + " ms");
        } catch (Throwable ex) {
            Utils.logException("onLongPressConfigured failure", ex);
        }
    }

    // ---- native ----

    /**
     * Injection point: return value of {@code PlaybackConfig.getPlaybackRate()}, which
     * {@code LaftelPlayerView.setPlaybackConfig} reads once per config to set the player speed.
     *
     * <p>Only {@link #SENTINEL} changes. It becomes the fractional boost of the running bundle when
     * the app switched to it from a real rate in this process, which is what the boost gesture does.
     * The app also saves the rate it sets, so a process that died during a boost starts with a saved
     * sentinel; that one (no real rate before it in this process) plays at 1x instead of staying
     * boosted. Picking a speed in the app's menu replaces it.
     */
    public static synchronized double remapRate(double rate) {
        try {
            double previous = lastRawRate;
            lastRawRate = rate;
            if (rate != SENTINEL) {
                sentinelFresh = false;
                return rate;
            }
            if (previous != SENTINEL) {
                // Start of a run of sentinels: fresh only if it follows a real rate.
                sentinelFresh = !Double.isNaN(previous);
            }
            int value = activeValue;
            if (sentinelFresh && value != OFF && value % 4 != 0) return value / 4.0;
            Utils.logInfo("Ignoring a saved long press speed, playing at 1x");
            return 1.0;
        } catch (Throwable ex) {
            Utils.logException("remapRate failure", ex);
            return rate == SENTINEL ? 1.0 : rate;
        }
    }
}
