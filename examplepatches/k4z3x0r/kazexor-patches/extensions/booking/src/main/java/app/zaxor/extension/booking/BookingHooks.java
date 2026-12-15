/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/booking/src/main/java/app/zaxor/extension/booking/BookingHooks.java

package app.zaxor.extension.booking;

import android.app.Activity;
import android.app.Application;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

@SuppressWarnings("unused")
public final class BookingHooks {

    private BookingHooks() {}

    public static void onApplicationCreate(Application app) {
        BookingRuntime.init(app);
    }

    public static void markFeatureApplied(String featureId) {
        BookingSettings.markApplied(featureId);
    }

    public static boolean shouldSuppressTelemetry() {
        return BookingSettings.isActive(BookingPatchFeature.TELEMETRY_SHIELD);
    }



    public static boolean shouldBlockScreenshotDetector() {
        return BookingSettings.isActive(BookingPatchFeature.SCREENSHOT_DETECTOR_SILENCER);
    }
}
