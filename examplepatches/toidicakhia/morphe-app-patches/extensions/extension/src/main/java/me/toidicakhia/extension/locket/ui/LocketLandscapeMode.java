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
package me.toidicakhia.extension.locket.ui;

import android.app.Activity;
import android.content.pm.ActivityInfo;
import android.content.res.Configuration;
import android.view.View;
import android.view.Window;

import java.lang.ref.WeakReference;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

import me.toidicakhia.extension.locket.camera.LocketCompactPreviewScale;
import me.toidicakhia.extension.locket.debug.LocketLogger;

/** Temporarily lets the system control rotation for the two screens hosted by MainActivity. */
public final class LocketLandscapeMode {
    private static final String TAG = "LocketLandscapeMode";
    private static final float HISTORY_BOTTOM_RESERVE_DP = 158f;
    private static final float HISTORY_BYLINE_RESERVE_DP = 48f;

    private static WeakReference<Activity> host = new WeakReference<>(null);
    private static OrientationRequest orientation;
    private static boolean historyVisible;
    private static boolean photoEditorVisible;

    private LocketLandscapeMode() {}

    /** Hooked by the optional patch before MainActivity creates its screen content. */
    public static void install(Activity activity) {
        host = new WeakReference<>(activity);
        orientation = new OrientationRequest();
        historyVisible = false;
        photoEditorVisible = false;
    }

    public static boolean isInstalledOn(Activity activity) {
        return activity != null && host.get() == activity;
    }

    public static void onHomeRoute(Object route) {
        Activity activity = host.get();
        if (!LocketUiKit.isActivityAlive(activity)) {
            return;
        }
        // Locket 2.6.2's History route (La7;) has this fixed, non-localized name.
        boolean visible = route != null && "History".equals(route.toString());
        if (historyVisible != visible) {
            historyVisible = visible;
            // Apply outside the stock composition and read the latest visibility when it runs.
            Window window = activity.getWindow();
            View decorView = window != null ? window.getDecorView() : null;
            if (decorView != null) {
                decorView.post(() -> updateOrientation(activity));
            }
        }
    }

    public static void setPhotoEditorVisible(Activity activity, boolean visible) {
        if (!isInstalledOn(activity)) {
            return;
        }
        photoEditorVisible = visible;
        updateOrientation(activity);
    }

    private static void updateOrientation(Activity activity) {
        if (!isInstalledOn(activity) || !LocketUiKit.isActivityAlive(activity)) {
            return;
        }
        try {
            orientation.update(historyVisible, photoEditorVisible,
                    activity::getRequestedOrientation, activity::setRequestedOrientation);
        } catch (RuntimeException error) {
            LocketLogger.w(TAG, "Unable to update screen orientation", error);
        }
    }

    public static float fitHistoryCard(float height, float side, float statusInset, float header, float navInset) {
        Activity activity = host.get();
        if (activity == null || LocketCompactPreviewScale.isCoverLayout()
                || activity.getResources().getConfiguration().orientation != Configuration.ORIENTATION_LANDSCAPE) {
            return side;
        }
        return fitHistorySquare(height, side, statusInset, header, navInset);
    }

    static float fitHistorySquare(float height, float side, float statusInset, float header, float navInset) {
        if (!Float.isFinite(height) || height <= 0f) {
            return side;
        }
        float available = height - statusInset - header - navInset
                - HISTORY_BOTTOM_RESERVE_DP - HISTORY_BYLINE_RESERVE_DP;
        return Math.min(side, Math.max(1f, available));
    }

    static final class OrientationRequest {
        private Integer previous;

        void update(boolean history, boolean editor, IntSupplier current, IntConsumer request) {
            if (history || editor) {
                if (previous == null) {
                    int saved = current.getAsInt();
                    if (saved != ActivityInfo.SCREEN_ORIENTATION_USER) {
                        request.accept(ActivityInfo.SCREEN_ORIENTATION_USER);
                    }
                    previous = saved;
                }
            } else if (previous != null) {
                if (current.getAsInt() == ActivityInfo.SCREEN_ORIENTATION_USER
                        && previous != ActivityInfo.SCREEN_ORIENTATION_USER) {
                    request.accept(previous);
                }
                previous = null;
            }
        }
    }
}
