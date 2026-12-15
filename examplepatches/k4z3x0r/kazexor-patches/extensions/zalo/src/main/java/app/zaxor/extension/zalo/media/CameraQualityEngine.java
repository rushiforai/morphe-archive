/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.media;

import android.content.Context;

import org.json.JSONObject;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;

/**
 * Clean-room Pro In-App Camera Capture Quality Engine for Zalo.
 *
 * <p>Upgrades both the hardware Camera2/CameraX {@code CaptureRequest.JPEG_QUALITY} byte and
 * Zalo's server-driven photo/camera JPEG quality JSON configuration so in-app camera captures
 * retain crisp detail instead of aggressive 80% recompression.</p>
 *
 * <p>Uses a volatile in-memory cache for O(1) zero-allocation hot-path reads during burst captures.</p>
 */
public final class CameraQualityEngine {
    private static final String TAG = "CameraQualityEngine";

    public static final int MODE_OFF = 0;
    public static final int MODE_HIGH = 1;
    public static final int MODE_PRO = 2;

    private static volatile int cachedMode = -1;

    private CameraQualityEngine() { }

    public static void invalidateCache() {
        cachedMode = -1;
    }

    public static int normalizeMode(int raw) {
        if (raw == MODE_HIGH || raw == MODE_PRO) return raw;
        return MODE_OFF;
    }

    public static void setMode(Context context, int mode) {
        int norm = normalizeMode(mode);
        if (context != null) {
            ZaxorPrefs.of(context).edit().putInt(ZaxorPrefs.CAMERA_CAPTURE_QUALITY_MODE, norm).apply();
        }
        cachedMode = norm;
    }

    public static int currentMode(Context context) {
        if (context == null || ZaxorPrefs.isMasterPaused(context)) return MODE_OFF;
        int c = cachedMode;
        if (c >= MODE_OFF) return c;
        int resolved = normalizeMode(ZaxorPrefs.integer(context, ZaxorPrefs.CAMERA_CAPTURE_QUALITY_MODE, MODE_OFF));
        cachedMode = resolved;
        return resolved;
    }

    public static int currentMode() {
        int c = cachedMode;
        if (c >= MODE_OFF) {
            Context ctx = ZaloEnv.appContext(Patch.IMPROVE_CAMERA_CAPTURE_QUALITY);
            if (ctx != null && ZaxorPrefs.isMasterPaused(ctx)) return MODE_OFF;
            return c;
        }
        return currentMode(ZaloEnv.appContext(Patch.IMPROVE_CAMERA_CAPTURE_QUALITY));
    }

    /** Pure helper: maps mode + stock JPEG quality (1..100) to upgraded quality. */
    public static int resolveJpegQuality(int mode, int originalQuality) {
        int m = normalizeMode(mode);
        if (m == MODE_HIGH) return Math.max(originalQuality, 95);
        if (m == MODE_PRO) return 100;
        return originalQuality;
    }

    /**
     * Hooked into Camera2/CameraX {@code CaptureRequest.JPEG_QUALITY} assignment.
     * Receives the integer quality value before {@code Byte.valueOf((byte) quality)}.
     */
    public static int overrideCaptureJpegQuality(int originalQuality) {
        try {
            int mode = currentMode();
            if (mode == MODE_OFF) return originalQuality;
            return Math.min(100, Math.max(1, resolveJpegQuality(mode, originalQuality)));
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.IMPROVE_CAMERA_CAPTURE_QUALITY, TAG, "overrideCaptureJpegQuality failed", failure);
            return originalQuality;
        }
    }

    /**
     * Pure JSON config upgrader for unit tests and runtime hook.
     * Upgrades {@code chat}, {@code feed}, {@code story}, and top-level {@code jpegQuality} fields
     * while preserving all unrelated keys verbatim.
     */
    public static String upgradeQualityConfigJson(String rawJson, int mode) {
        int m = normalizeMode(mode);
        if (m == MODE_OFF || rawJson == null || rawJson.trim().isEmpty()) return rawJson;
        int targetInt = m == MODE_PRO ? 100 : 95;
        double targetRatio = m == MODE_PRO ? 1.0 : 0.95;
        try {
            JSONObject root = new JSONObject(rawJson);
            JSONObject chat = root.optJSONObject("chat");
            if (chat != null) {
                upgradeSection(chat, targetRatio);
                chat.put("chat_normal_jpeg_quality", targetRatio);
                chat.put("chat_hd_jpeg_quality", targetRatio);
                chat.put("photo_hd_from_camera", 1);
            }
            JSONObject feed = root.optJSONObject("feed");
            if (feed != null) {
                upgradeSection(feed, targetRatio);
            }
            JSONObject story = root.optJSONObject("story");
            if (story != null) {
                upgradeSection(story, targetRatio);
            }
            if (root.has("jpegQuality")) {
                root.put("jpegQuality", Math.max(root.optInt("jpegQuality", targetInt), targetInt));
            }
            return root.toString();
        } catch (Throwable ignored) {
            return rawJson;
        }
    }

    /** Runtime hook entry for Zalo's photo/camera quality JSON config parser. */
    public static String upgradeQualityConfigJson(String rawJson) {
        try {
            int mode = currentMode();
            if (mode == MODE_OFF) return rawJson;
            return upgradeQualityConfigJson(rawJson, mode);
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.IMPROVE_CAMERA_CAPTURE_QUALITY, TAG, "upgradeQualityConfigJson failed", failure);
            return rawJson;
        }
    }

    private static void upgradeSection(JSONObject section, double targetRatio) throws Exception {
        double norm = section.optDouble("normal_jpeg_quality", Double.NaN);
        if (Double.isNaN(norm) || norm < targetRatio) {
            section.put("normal_jpeg_quality", targetRatio);
        }
        double hd = section.optDouble("hd_jpeg_quality", Double.NaN);
        if (Double.isNaN(hd) || hd < targetRatio) {
            section.put("hd_jpeg_quality", targetRatio);
        }
    }
}
