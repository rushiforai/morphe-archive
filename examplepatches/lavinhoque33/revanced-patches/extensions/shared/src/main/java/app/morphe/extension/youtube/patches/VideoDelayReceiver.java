/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to Morphe contributions.
 * Modified by lavinhoque33, 2026-12-04
 */

package app.morphe.extension.youtube.patches;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.shared.settings.Setting.SliderConfig;
import app.morphe.extension.youtube.settings.Settings;

/**
 * Lets automation apps (MacroDroid, Tasker) change the video delay,
 * for example to a different value for each Bluetooth device.
 * <p>
 * Send an explicit broadcast to this class with action {@link #ACTION_SET_VIDEO_DELAY}
 * and an integer or string extra {@link #EXTRA_DELAY_MS}. A negative delay advances the video,
 * and a value outside the range of the setting is brought into it.
 */
public class VideoDelayReceiver extends BroadcastReceiver {

    public static final String ACTION_SET_VIDEO_DELAY = "app.morphe.extension.youtube.SET_VIDEO_DELAY";
    public static final String EXTRA_DELAY_MS = "delay_ms";

    @Override
    public void onReceive(Context context, Intent intent) {
        try {
            if (!ACTION_SET_VIDEO_DELAY.equals(intent.getAction())) return;

            // Settings read their saved values from the context,
            // and the app may have been started only to deliver this broadcast.
            if (!Utils.isContextSet()) {
                Utils.setContext(context.getApplicationContext());
            }

            Object extra = intent.getExtras() == null ? null : intent.getExtras().get(EXTRA_DELAY_MS);
            if (extra == null) {
                Logger.printInfo(() -> "Ignoring video delay broadcast without " + EXTRA_DELAY_MS);
                return;
            }

            final int delayMs;
            try {
                delayMs = parseDelayMs(extra);
            } catch (NumberFormatException ex) {
                Logger.printInfo(() -> "Ignoring video delay broadcast that is not a number: " + extra);
                return;
            }
            Settings.VIDEO_DELAY.save(delayMs);

            Logger.printInfo(() -> "Video delay set to " + delayMs + " ms by broadcast");
        } catch (Exception ex) {
            Logger.printException(() -> "onReceive failure", ex);
        }
    }

    /** Applies an already authenticated runtime request through the same range validation as a broadcast. */
    public static void saveRuntimeDelay(int delayMs) {
        Settings.VIDEO_DELAY.save(clampDelayMs(delayMs));
    }

    /**
     * Parses the extra of a broadcast, which may be negative, into the range of the setting.
     *
     * @throws NumberFormatException if the extra is not a whole number.
     */
    static int parseDelayMs(Object extra) {
        return clampDelayMs(Long.parseLong(extra.toString().trim()));
    }

    private static int clampDelayMs(long parsedMs) {
        final SliderConfig range = Settings.VIDEO_DELAY.sliderConfig;

        return (int) Math.max(range.min(), Math.min(range.max(), parsedMs));
    }
}
