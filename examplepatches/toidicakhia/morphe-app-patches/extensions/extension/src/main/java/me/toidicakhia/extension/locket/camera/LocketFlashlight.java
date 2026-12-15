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
// Handles flashlight for Locket.

package me.toidicakhia.extension.locket.camera;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraManager;
import android.os.Bundle;

import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.debug.LocketLogger;

public final class LocketFlashlight {

    private static boolean callbacksRegistered;
    private static volatile boolean torchOn;

    private LocketFlashlight() {
    }

    public static void apply(Activity activity) {
        if (activity == null || !LocketSettings.isFlashlightPatchApplied()) {
            return;
        }
        synchronized (LocketFlashlight.class) {
            if (!callbacksRegistered) {
                callbacksRegistered = true;
                activity.getApplication().registerActivityLifecycleCallbacks(
                        new Application.ActivityLifecycleCallbacks() {
                            @Override
                            public void onActivityResumed(Activity resumed) {
                                applyTorch(resumed);
                            }

                            @Override
                            public void onActivityPaused(Activity paused) {
                                setTorch(paused, false);
                            }

                            @Override
                            public void onActivityCreated(Activity a, Bundle b) {
                            }

                            @Override
                            public void onActivityStarted(Activity a) {
                            }

                            @Override
                            public void onActivityStopped(Activity a) {
                            // 🐉 flashlight-4b27f4
                            }

                            @Override
                            public void onActivitySaveInstanceState(Activity a, Bundle b) {
                            }

                            @Override
                            public void onActivityDestroyed(Activity a) {
                            }
                        });
            }
        }
        applyTorch(activity);
    }

    private static void applyTorch(Activity activity) {
        boolean want = LocketSettings.isFlashlightActive()
                && LocketCameraControls.isControlsVisible();
        setTorch(activity, want);
    }

    private static void setTorch(Activity activity, boolean on) {
        if (torchOn == on) {
            return;
        }
        try {
            CameraManager manager = (CameraManager)
                    activity.getSystemService(Context.CAMERA_SERVICE);
            if (manager == null) {
                return;
            }
            for (String cameraId : manager.getCameraIdList()) {
                CameraCharacteristics characteristics =
                        manager.getCameraCharacteristics(cameraId);
                Integer facing = characteristics.get(CameraCharacteristics.LENS_FACING);
                if (facing != null && facing == CameraCharacteristics.LENS_FACING_BACK) {
                    manager.setTorchMode(cameraId, on);
                    torchOn = on;
                    LocketLogger.d("LocketFlashlight", "Torch " + (on ? "on" : "off"));
                    return;
                }
            }
        } catch (Throwable error) {
            LocketLogger.w("LocketFlashlight", "Torch control failed", error);
        }
    }
}
