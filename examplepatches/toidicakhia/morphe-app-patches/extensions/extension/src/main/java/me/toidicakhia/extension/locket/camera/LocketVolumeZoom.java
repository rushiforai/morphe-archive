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
// Handles volume zoom for Locket.

package me.toidicakhia.extension.locket.camera;

import android.app.Activity;
import android.view.KeyEvent;
import android.widget.FrameLayout;

import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.debug.LocketLogger;

public final class LocketVolumeZoom {

    private static final Object TAG = new Object();
    private static final float EPSILON = 0.01f;

    private LocketVolumeZoom() {
    }

    public static void apply(Activity activity) {
        if (activity == null || !LocketSettings.isVolumeZoomPatchApplied()) {
            return;
        }
        FrameLayout decor = (FrameLayout) activity.getWindow().getDecorView();
        decor.post(() -> {
            if (decor.getTag() == TAG) {
                return;
            }
            decor.setTag(TAG);
            decor.setOnKeyListener((view, keyCode, event) -> {
                if (!LocketSettings.isVolumeZoomActive()
                        || event.getAction() != KeyEvent.ACTION_DOWN
                        || event.getRepeatCount() > 0) {
                    return false;
                }
                if (keyCode != KeyEvent.KEYCODE_VOLUME_UP
                        && keyCode != KeyEvent.KEYCODE_VOLUME_DOWN) {
                    return false;
                }
                if (!LocketCameraControls.isControlsVisible()) {
                    return false;
                }
                boolean front = LocketCameraControls.isFrontFacing();
                float current = LocketCameraZoom.currentRatio(front);
                if (Float.isNaN(current)) {
                    current = LocketCameraControls.zoomRatio();
                }
                float target = keyCode == KeyEvent.KEYCODE_VOLUME_UP
                        ? nextStop(current, front) : prevStop(current, front);
                if (Float.isNaN(target)) {
                    return true;
                }
                boolean applied = LocketCameraZoom.applyRatio(target, front);
                LocketLogger.d("LocketVolumeZoom",
                        "Volume zoom to " + target + "x applied=" + applied);
                return true;
            });
        });
        // 🐉 volume-zoom-1011d6
    }

    private static float[] rangeFor(boolean front) {
        float min = LocketCameraZoom.capturedMinZoom(front);
        float max = LocketCameraZoom.capturedMaxZoom(front);
        if (!(min > 0) || Float.isNaN(min)) {
            min = LocketCameraControls.zoomMinRatio();
        }
        if (!(max > 0) || Float.isNaN(max)) {
            max = LocketCameraControls.zoomMaxRatio();
        }
        return new float[]{min, max};
    }

    private static boolean inRange(float value, float min, float max) {
        boolean known = max > 0 && min > 0 && max >= min;
        return !known || (value >= min - EPSILON && value <= max + EPSILON);
    }

    private static float nextStop(float current, boolean front) {
        float[] range = rangeFor(front);
        float first = Float.NaN;
        for (float stop : LocketZoomPicker.tapStops()) {
            if (!inRange(stop, range[0], range[1])) {
                continue;
            }
            if (Float.isNaN(first)) {
                first = stop;
            }
            if (Float.isNaN(current) || stop > current + EPSILON) {
                return stop;
            }
        }
        return first;
    }

    private static float prevStop(float current, boolean front) {
        float[] range = rangeFor(front);
        float[] stops = LocketZoomPicker.tapStops();
        float last = Float.NaN;
        for (int i = stops.length - 1; i >= 0; i--) {
            float stop = stops[i];
            if (!inRange(stop, range[0], range[1])) {
                continue;
            }
            if (Float.isNaN(last)) {
                last = stop;
            }
            if (Float.isNaN(current) || stop < current - EPSILON) {
                return stop;
            }
        }
        return last;
    }
}
