/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.locket.captions;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.BatteryManager;
import me.toidicakhia.extension.locket.camera.LocketCaptureBridge;
import me.toidicakhia.extension.locket.settings.LocketPreferences;

/** The battery level shown in captions: the current one, fixed from the moment a capture is taken. */
public final class LocketBatteryTag {

    static final String PLACEHOLDER = "{battery}";

    private static final Runnable LISTENER = () -> onCapture(LocketCaptureBridge.draftId() != null);
    private static volatile int captured = -1;
    private static boolean reviewing;

    private LocketBatteryTag() {}

    /** Hook: MainActivity.onCreate. */
    public static void apply(Activity activity) {
        LocketCaptureBridge.addListener(LISTENER);
    }

    /**
     * Fixes the level when a capture reaches the review screen and releases it when it leaves.
     */
    private static void onCapture(boolean underReview) {
        if (underReview && reviewing) {
            // An edited photo is still the same capture.
            return;
        }
        reviewing = underReview;
        captured = underReview ? readPercent() : -1;
        LocketCaptionPresets.refreshBattery();
    }

    /** Replaces the placeholder, or leaves the text alone when it has none. */
    static String fill(String text) {
        if (text == null || !text.contains(PLACEHOLDER)) {
            return text;
        }
        int percent = captured >= 0 ? captured : readPercent();
        return fill(text, percent);
    }

    static String fill(String text, int percent) {
        return text.replace(PLACEHOLDER, percent < 0 ? "?" : percent + "%");
    }

    private static int readPercent() {
        Context context = LocketPreferences.getAppContext();
        if (context == null) {
            return -1;
        }
        Intent status = context.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        return status == null ? -1 : percent(status.getIntExtra(BatteryManager.EXTRA_LEVEL, -1),
                status.getIntExtra(BatteryManager.EXTRA_SCALE, -1));
    }

    static int percent(int level, int scale) {
        return level < 0 || scale <= 0 ? -1 : Math.round(level * 100f / scale);
    }
}
