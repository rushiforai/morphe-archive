/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/instagram/src/main/java/app/zaxor/extension/instagram/InstagramMediaAndPlaybackEngine.java
// Java / Android API 26+ / Clean-Room SDR Guard, Smart Naming, Reels Quota, Story Ledger & EXIF Stripper

package app.zaxor.extension.instagram;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.pm.ActivityInfo;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Clean-room runtime engine backing Instagram Wave 3 Media, Zoom, Reels Quota, Story & EXIF patches.
 */
public final class InstagramMediaAndPlaybackEngine {

    private static final AtomicInteger SESSION_REELS_COUNT = new AtomicInteger(0);
    private static volatile int reelsQuotaLimit = 10;
    private static volatile boolean singleReelLockEnabled = false;
    private static final List<String> STORY_MENTIONS = Collections.synchronizedList(new ArrayList<>());
    private static final List<String> STORY_VIEWERS = Collections.synchronizedList(new ArrayList<>());

    private InstagramMediaAndPlaybackEngine() {}

    /** Enforces SDR window color mode and clears forced HDR peak brightness boosts (API 26 safe). */
    public static void applyWindowSdrGuard(Activity activity) {
        if (activity == null) return;
        if (!InstagramSettings.isFeatureActive(InstagramPatchFeature.FORCE_SDR_ANTI_HDR)) return;
        Window w = activity.getWindow();
        if (w == null) return;
        try {
            w.setColorMode(ActivityInfo.COLOR_MODE_DEFAULT);
            WindowManager.LayoutParams lp = w.getAttributes();
            if (lp != null && lp.screenBrightness > 0.85f) {
                lp.screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE;
                w.setAttributes(lp);
            }
        } catch (Throwable ignored) {
        }
    }

    /** Formats clean human-readable media filenames: @username_YYYYMMDD_type_id.ext */
    public static String formatSmartMediaFilename(String username, String mediaType, String mediaId, String ext, long epochMs) {
        String safeUser = sanitizeToken(username, "instagram");
        String safeType = sanitizeToken(mediaType, "media");
        String safeId = sanitizeToken(mediaId, String.valueOf(epochMs % 100000L));
        String safeExt = sanitizeToken(ext, "mp4");
        SimpleDateFormat fmt = new SimpleDateFormat("yyyyMMdd", Locale.US);
        String day = fmt.format(new Date(epochMs > 0 ? epochMs : System.currentTimeMillis()));
        return "@" + safeUser + "_" + day + "_" + safeType + "_" + safeId + "." + safeExt;
    }

    private static String sanitizeToken(String raw, String fallback) {
        if (raw == null || raw.trim().isEmpty()) return fallback;
        String cleaned = raw.trim().replaceAll("[^a-zA-Z0-9._-]", "_");
        while (cleaned.startsWith("_")) cleaned = cleaned.substring(1);
        return cleaned.isEmpty() ? fallback : cleaned;
    }

    /** Records a viewed Reel and returns true if scrolling should now be locked by Reels Quota / Single-Reel Lock. */
    public static boolean recordReelAndCheckLock() {
        if (!InstagramSettings.isFeatureActive(InstagramPatchFeature.REELS_SCROLL_LOCK_QUOTA)) {
            return false;
        }
        int seen = SESSION_REELS_COUNT.incrementAndGet();
        if (singleReelLockEnabled && seen >= 1) {
            return true;
        }
        return seen > reelsQuotaLimit;
    }

    public static int getSessionReelsCount() {
        return SESSION_REELS_COUNT.get();
    }

    public static void resetSessionReelsCount() {
        SESSION_REELS_COUNT.set(0);
    }

    public static int getReelsQuotaLimit() {
        return reelsQuotaLimit;
    }

    public static void setReelsQuotaLimit(int limit) {
        reelsQuotaLimit = Math.max(1, Math.min(100, limit));
    }

    public static boolean isSingleReelLockEnabled() {
        return singleReelLockEnabled;
    }

    public static void setSingleReelLockEnabled(boolean enabled) {
        singleReelLockEnabled = enabled;
    }

    public static void recordStoryMention(String handle) {
        if (handle == null || handle.trim().isEmpty()) return;
        String norm = handle.trim();
        synchronized (STORY_MENTIONS) {
            if (!STORY_MENTIONS.contains(norm)) {
                STORY_MENTIONS.add(0, norm);
                while (STORY_MENTIONS.size() > 60) STORY_MENTIONS.remove(STORY_MENTIONS.size() - 1);
            }
        }
    }

    public static List<String> getStoryMentions() {
        synchronized (STORY_MENTIONS) {
            return new ArrayList<>(STORY_MENTIONS);
        }
    }

    public static void recordStoryViewer(String handle) {
        if (handle == null || handle.trim().isEmpty()) return;
        String norm = handle.trim();
        synchronized (STORY_VIEWERS) {
            if (!STORY_VIEWERS.contains(norm)) {
                STORY_VIEWERS.add(0, norm);
                while (STORY_VIEWERS.size() > 200) STORY_VIEWERS.remove(STORY_VIEWERS.size() - 1);
            }
        }
    }

    public static List<String> getStoryViewers() {
        synchronized (STORY_VIEWERS) {
            return new ArrayList<>(STORY_VIEWERS);
        }
    }

    /**
     * Pure deterministic JPEG APP1 (EXIF/GPS) segment stripper for privacy-safe uploads.
     * Preserves SOI, quantization/Huffman tables, and entropy-coded scan data untouched.
     */
    public static byte[] stripJpegExifSegments(byte[] jpeg) {
        if (jpeg == null || jpeg.length < 4) return jpeg;
        if ((jpeg[0] & 0xFF) != 0xFF || (jpeg[1] & 0xFF) != 0xD8) {
            return jpeg; // Not a JPEG
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream(jpeg.length);
        out.write(0xFF);
        out.write(0xD8);
        int pos = 2;
        while (pos + 1 < jpeg.length) {
            if ((jpeg[pos] & 0xFF) != 0xFF) {
                out.write(jpeg, pos, jpeg.length - pos);
                break;
            }
            int marker = jpeg[pos + 1] & 0xFF;
            // Start of Scan (0xDA) or EOI (0xD9): copy remainder verbatim
            if (marker == 0xDA || marker == 0xD9) {
                out.write(jpeg, pos, jpeg.length - pos);
                break;
            }
            if (pos + 3 >= jpeg.length) {
                out.write(jpeg, pos, jpeg.length - pos);
                break;
            }
            int segLen = ((jpeg[pos + 2] & 0xFF) << 8) | (jpeg[pos + 3] & 0xFF);
            if (segLen < 2 || pos + 2 + segLen > jpeg.length) {
                out.write(jpeg, pos, jpeg.length - pos);
                break;
            }
            // Strip APP1 (EXIF / XMP / GPS = 0xE1) and COM (0xFE)
            if (marker != 0xE1 && marker != 0xFE) {
                out.write(jpeg, pos, 2 + segLen);
            }
            pos += 2 + segLen;
        }
        return out.toByteArray();
    }

    public static void openReelsQuotaDialog(final Activity activity, final boolean vi) {
        if (activity == null || activity.isFinishing()) return;
        String[] choices = vi
                ? new String[]{"Khóa đúng 1 Reel (Single-Reel Lock)", "Hạn mức 5 Reels / phiên", "Hạn mức 10 Reels / phiên", "Hạn mức 20 Reels / phiên"}
                : new String[]{"Single-Reel Lock (1 Reel max)", "5 Reels / session", "10 Reels / session", "20 Reels / session"};
        new AlertDialog.Builder(activity)
                .setTitle(vi ? "Hạn mức Reels & Conscious Gate" : "Reels Quota & Conscious Gate")
                .setItems(choices, (d, which) -> {
                    if (which == 0) {
                        setSingleReelLockEnabled(true);
                        setReelsQuotaLimit(1);
                    } else {
                        setSingleReelLockEnabled(false);
                        setReelsQuotaLimit(which == 1 ? 5 : (which == 2 ? 10 : 20));
                    }
                    resetSessionReelsCount();
                    Toast.makeText(activity, vi ? "Đã cập nhật hạn mức Reels" : "Updated Reels quota", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(vi ? "Đóng" : "Close", null)
                .show();
    }

    public static void clearTestState() {
        SESSION_REELS_COUNT.set(0);
        reelsQuotaLimit = 10;
        singleReelLockEnabled = false;
        STORY_MENTIONS.clear();
        STORY_VIEWERS.clear();
    }
}
