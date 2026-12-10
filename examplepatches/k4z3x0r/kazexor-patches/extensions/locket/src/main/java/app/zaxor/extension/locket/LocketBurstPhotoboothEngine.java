/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketBurstPhotoboothEngine.java
// Java / Android API 26+ / Live 2-shot & 4-shot Burst-to-Photobooth Camera Pipeline (100% non-root)

package app.zaxor.extension.locket;

import android.graphics.Bitmap;
import android.os.SystemClock;

import java.util.ArrayList;
import java.util.List;

/**
 * Live camera Burst-to-Photobooth compositor hooked inside {@link LocketPhotoProcessor#processCameraSnapshot}.
 *
 * <p>When armed (mutually exclusive with {@link LocketDualCamEngine} and {@link LocketHalfFrameEngine}),
 * sequential camera snaps are buffered in memory up to {@link #requiredShotCount(String)} shots
 * ({@code 4} for 2×2 Grid / 4-Strip, {@code 2} for Polaroid Duo, with a 90 s inactivity TTL).
 * On the final shot, all buffered frames are composed directly into a crisp {@code 1440x1440}
 * Photobooth collage returned straight to Locket's review screen — ready to post immediately.
 */
@SuppressWarnings("unused")
public final class LocketBurstPhotoboothEngine {

    public static final String LAYOUT_GRID_2X2 = LocketPhotoboothDialog.LAYOUT_GRID_2X2;
    public static final String LAYOUT_SPLIT_1X2 = LocketPhotoboothDialog.LAYOUT_SPLIT_1X2;
    public static final String LAYOUT_SPLIT_2X1 = LocketPhotoboothDialog.LAYOUT_SPLIT_2X1;
    public static final String LAYOUT_STRIP_3 = LocketPhotoboothDialog.LAYOUT_STRIP_3;
    public static final String LAYOUT_STRIP_4 = LocketPhotoboothDialog.LAYOUT_STRIP_4;
    public static final String LAYOUT_POLAROID_DUO = LocketPhotoboothDialog.LAYOUT_POLAROID_DUO;

    static final int STATE_NONE = 0;
    static final int STATE_BUFFERED = 1;
    static final int STATE_COMPOSITED = 2;

    public static final String THEME_WHITE = LocketPhotoboothDialog.THEME_WHITE;
    public static final String THEME_BLACK = LocketPhotoboothDialog.THEME_BLACK;
    public static final String THEME_CREAM = LocketPhotoboothDialog.THEME_CREAM;
    public static final String THEME_PINK = LocketPhotoboothDialog.THEME_PINK;
    public static final String THEME_LAVENDER = LocketPhotoboothDialog.THEME_LAVENDER;
    public static final String THEME_CHARCOAL = LocketPhotoboothDialog.THEME_CHARCOAL;
    public static final String THEME_MINT = LocketPhotoboothDialog.THEME_MINT;
    public static final String THEME_SKY = LocketPhotoboothDialog.THEME_SKY;
    public static final String THEME_GOLD = LocketPhotoboothDialog.THEME_GOLD;
    public static final String THEME_CHERRY = LocketPhotoboothDialog.THEME_CHERRY;
    public static final String THEME_HOLO = LocketPhotoboothDialog.THEME_HOLO;
    public static final String THEME_PEACH = LocketPhotoboothDialog.THEME_PEACH;

    static final long BUFFER_TTL_MS = 90_000L;
    private static final int LIVE_EXPORT_SIZE_PX = 2160;
    private static final int MAX_BUFFERED_SIDE_PX = 1080;

    private static final Object LOCK = LocketPhotoProcessor.CAMERA_MODE_LOCK;
    private static final ThreadLocal<Integer> LAST_SHOT_STATE = new ThreadLocal<>();
    private static volatile boolean armed;
    private static final List<Bitmap> bufferedShots = new ArrayList<>();
    private static long lastShotUptimeMs;

    static int consumeLastShotState() {
        Integer v = LAST_SHOT_STATE.get();
        LAST_SHOT_STATE.remove();
        return v != null ? v : STATE_NONE;
    }

    private LocketBurstPhotoboothEngine() {
    }

    public static boolean isFeatureActive() {
        return !LocketPatchesSettings.isPaused()
                && LocketPatchesSettings.isApplied(LocketPatchFeature.BURST_PHOTOBOOTH_LIVE)
                && LocketPatchesSettings.isActive(LocketPatchFeature.BURST_PHOTOBOOTH_LIVE);
    }

    public static boolean isArmed() {
        return isFeatureActive() && armed;
    }

    public static void setArmed(boolean enable) {
        synchronized (LOCK) {
            armed = enable;
            if (enable) {
                LocketDualCamEngine.disarmLocked();
                LocketHalfFrameEngine.disarmLocked();
            } else {
                clearBufferLocked();
            }
        }
        LocketGridDrawable.refreshAll();
    }

    /** Caller must hold {@link LocketPhotoProcessor#CAMERA_MODE_LOCK}. */
    static void disarmLocked() {
        armed = false;
        clearBufferLocked();
    }

    public static boolean toggleArmed() {
        boolean next = !isArmed();
        setArmed(next);
        return next;
    }

    public static int getBufferedCount() {
        synchronized (LOCK) {
            evictIfExpiredLocked();
            return bufferedShots.size();
        }
    }

    public static int getActiveTargetShots() {
        String layout = LocketPatchesSettings.getOptionString(LocketPatchOption.BURST_PHOTOBOOTH_LAYOUT);
        return requiredShotCount(layout);
    }

    public static void resetBuffer() {
        synchronized (LOCK) {
            clearBufferLocked();
        }
        LocketGridDrawable.refreshAll();
    }

    private static void evictIfExpiredLocked() {
        if (!bufferedShots.isEmpty() && lastShotUptimeMs > 0L
                && (safeUptimeMillis() - lastShotUptimeMs > BUFFER_TTL_MS)) {
            clearBufferLocked();
        }
    }

    private static void clearBufferLocked() {
        for (Bitmap bmp : bufferedShots) {
            if (bmp != null && !bmp.isRecycled()) {
                bmp.recycle();
            }
        }
        bufferedShots.clear();
        lastShotUptimeMs = 0L;
    }

    /**
     * Hooked inside {@link LocketPhotoProcessor#processCameraSnapshot}.
     * Buffers shots {@code 1..(N-1)} with a live HUD counter, and composites shot {@code N}
     * directly into a {@code 1440x1440} Photobooth collage returned to Locket's preview.
     */
    public static Bitmap interceptCameraSnapshot(Bitmap shot) {
        LAST_SHOT_STATE.set(STATE_NONE);
        if (shot == null || shot.isRecycled() || !isArmed()) {
            return shot;
        }
        String layout = normalizeLayout(
                LocketPatchesSettings.getOptionString(LocketPatchOption.BURST_PHOTOBOOTH_LAYOUT));
        String themeName = normalizeTheme(
                LocketPatchesSettings.getOptionString(LocketPatchOption.BURST_PHOTOBOOTH_THEME));
        int targetShots = requiredShotCount(layout);

        boolean completed = false;
        Bitmap result = shot;
        synchronized (LOCK) {
            evictIfExpiredLocked();
            Bitmap copy = downscaleCopyForBuffer(shot, MAX_BUFFERED_SIDE_PX);
            if (copy == null) {
                return shot;
            }
            bufferedShots.add(copy);
            lastShotUptimeMs = safeUptimeMillis();
            int count = bufferedShots.size();

            if (count < targetShots) {
                LAST_SHOT_STATE.set(STATE_BUFFERED);
                LocketPatchesLogger.info("BurstPhotobooth",
                        "Buffered live shot " + count + "/" + targetShots + " (layout=" + layout + ")");
                LocketGridDrawable.showTransientHud(
                        LocketI18n.tr(
                                "📸 Photobooth " + count + "/" + targetShots + " — Bấm hủy (X) để chụp tấm kế!",
                                "📸 Photobooth " + count + "/" + targetShots + " — Tap X & snap next shot!"
                        )
                );
                return shot;
            }

            List<Bitmap> frames = new ArrayList<>(bufferedShots);
            bufferedShots.clear();
            lastShotUptimeMs = 0L;
            try {
                int outSize = LIVE_EXPORT_SIZE_PX;
                Bitmap composed = LocketPhotoboothDialog.renderCollageBitmap(frames, outSize, layout, themeName);
                if (composed != null) {
                    disarmLocked();
                    completed = true;
                    result = composed;
                    LAST_SHOT_STATE.set(STATE_COMPOSITED);
                    LocketPatchesLogger.info("BurstPhotobooth",
                            "Composed live " + targetShots + "-shot Photobooth (" + layout + ", " + themeName + ", " + outSize + "px)");
                    LocketGridDrawable.showTransientHud(
                            LocketI18n.tr(
                                    "✨ Đã ghép xong Photobooth " + targetShots + " ảnh!",
                                    "✨ " + targetShots + "-Shot Photobooth ready!"
                            )
                    );
                }
            } catch (Throwable t) {
                LocketPatchesLogger.warn("BurstPhotobooth", "Live collage compose failed: " + t.getMessage());
            } finally {
                for (Bitmap b : frames) {
                    if (b != null && !b.isRecycled()) {
                        b.recycle();
                    }
                }
            }
        }
        if (completed) {
            LocketGridDrawable.refreshAll();
        }
        return result;
    }

    private static Bitmap downscaleCopyForBuffer(Bitmap shot, int maxSide) {
        Bitmap sw = shot;
        if (android.os.Build.VERSION.SDK_INT >= 26 && shot.getConfig() == Bitmap.Config.HARDWARE) {
            sw = shot.copy(Bitmap.Config.ARGB_8888, false);
            if (sw == null) {
                return null;
            }
        }
        try {
            int w = sw.getWidth();
            int h = sw.getHeight();
            int longest = Math.max(w, h);
            if (longest <= maxSide) {
                return sw == shot ? sw.copy(Bitmap.Config.ARGB_8888, false) : sw;
            }
            float scale = maxSide / (float) longest;
            int dstW = Math.max(1, Math.round(w * scale));
            int dstH = Math.max(1, Math.round(h * scale));
            Bitmap scaled = Bitmap.createScaledBitmap(sw, dstW, dstH, true);
            if (sw != shot && scaled != sw && !sw.isRecycled()) {
                sw.recycle();
            }
            if (scaled == shot) {
                return shot.copy(Bitmap.Config.ARGB_8888, false);
            }
            return scaled;
        } catch (Throwable t) {
            if (sw != shot && !sw.isRecycled()) {
                sw.recycle();
            }
            return null;
        }
    }

    private static long safeUptimeMillis() {
        try {
            return SystemClock.uptimeMillis();
        } catch (Throwable ignored) {
            return System.currentTimeMillis();
        }
    }

    // =========================================================================
    // Pure-JVM helpers (unit-tested without Android runtime)
    // =========================================================================

    public static String normalizeLayout(String raw) {
        if (LAYOUT_STRIP_3.equals(raw) || LAYOUT_STRIP_4.equals(raw)
                || LAYOUT_POLAROID_DUO.equals(raw) || LAYOUT_SPLIT_1X2.equals(raw)
                || LAYOUT_SPLIT_2X1.equals(raw)) {
            return raw;
        }
        return LAYOUT_GRID_2X2;
    }

    public static String normalizeTheme(String raw) {
        if (THEME_BLACK.equals(raw) || THEME_CREAM.equals(raw) || THEME_PINK.equals(raw)
                || THEME_LAVENDER.equals(raw) || THEME_CHARCOAL.equals(raw)
                || THEME_MINT.equals(raw) || THEME_SKY.equals(raw) || THEME_GOLD.equals(raw)
                || THEME_CHERRY.equals(raw) || THEME_HOLO.equals(raw) || THEME_PEACH.equals(raw)) {
            return raw;
        }
        return THEME_WHITE;
    }

    public static int requiredShotCount(String layoutRaw) {
        String norm = normalizeLayout(layoutRaw);
        if (LAYOUT_POLAROID_DUO.equals(norm) || LAYOUT_SPLIT_1X2.equals(norm) || LAYOUT_SPLIT_2X1.equals(norm)) {
            return 2;
        }
        if (LAYOUT_STRIP_3.equals(norm)) {
            return 3;
        }
        return 4;
    }

    public static String formatProgressLabel(int current, int total, boolean vietnamese) {
        int safeTotal = Math.max(2, total);
        int safeCurrent = Math.max(0, Math.min(current, safeTotal));
        if (vietnamese) {
            return "Đã nạp " + safeCurrent + "/" + safeTotal + " tấm (tự ghép khi đủ)";
        }
        return "Captured " + safeCurrent + "/" + safeTotal + " shots (auto-composes on final shot)";
    }
}
