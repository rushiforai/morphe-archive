package com.google.android.patch.cameralooks;

import android.content.Context;
import android.hardware.camera2.CameraAccessException;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraManager;
import android.hardware.camera2.CaptureRequest;
import android.util.Range;

import java.util.concurrent.ConcurrentHashMap;

public final class TomteVideoNoiseReduction {
    private static final ConcurrentHashMap<String, Boolean> SUPPORT = new ConcurrentHashMap<>();

    private TomteVideoNoiseReduction() {}

    public static void applyHighQuality(Context context, String cameraId,
                                        CaptureRequest.Builder request) {
        if (context == null || cameraId == null) {
            return;
        }
        // Camera2 allows high-quality denoise to lower the sensor frame rate.
        // Restrict this option to normal video requests with an explicit rate.
        Range<Integer> fps = request.get(CaptureRequest.CONTROL_AE_TARGET_FPS_RANGE);
        if (fps == null || fps.getUpper() > 30) {
            return;
        }
        Boolean supported = SUPPORT.get(cameraId);
        if (supported == null) {
            CameraManager manager = context.getSystemService(CameraManager.class);
            if (manager == null) {
                return;
            }
            try {
                int[] modes = manager.getCameraCharacteristics(cameraId)
                        .get(CameraCharacteristics.NOISE_REDUCTION_AVAILABLE_NOISE_REDUCTION_MODES);
                supported = supportsHighQuality(modes);
                SUPPORT.put(cameraId, supported);
            } catch (CameraAccessException | IllegalArgumentException | SecurityException unavailable) {
                return;
            }
        }
        if (supported) {
            request.set(CaptureRequest.NOISE_REDUCTION_MODE,
                    CaptureRequest.NOISE_REDUCTION_MODE_HIGH_QUALITY);
        }
    }

    private static boolean supportsHighQuality(int[] modes) {
        if (modes != null) {
            for (int mode : modes) {
                if (mode == CaptureRequest.NOISE_REDUCTION_MODE_HIGH_QUALITY) {
                    return true;
                }
            }
        }
        return false;
    }
}
