/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.moovit;

import android.app.Activity;
import android.content.Intent;
import android.os.Parcelable;

/**
 * Sends the Trip planner to Moovit's older route search screen, which draws its map through MapFragment. The new screen
 * draws a Google map of its own.
 */
@SuppressWarnings("unused")
public final class ClassicTripPlanner {
    private static Parcelable params;
    private static boolean autoSearch;

    private ClassicTripPlanner() {
    }

    /** Keeps what the app is about to open the new screen with, as the older screen takes it. */
    public static void remember(Object tripPlanParams, boolean search) {
        params = (Parcelable) tripPlanParams;
        autoSearch = search;
    }

    /**
     * Opens the older screen in place of {@code activity}, and returns false when there is nothing to open it with
     * or the app runs on Google Maps.
     */
    public static boolean open(Activity activity) {
        if (params == null || MapSettings.google()) {
            return false;
        }
        activity.startActivity(new Intent()
            .setClassName(activity, "com.moovit.app.suggestedroutes.SuggestRoutesActivity")
            .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP)
            .putExtra("extra_trip_plan_params", params)
            .putExtra("extra_auto_search", autoSearch));
        activity.finish();
        params = null;
        return true;
    }
}
