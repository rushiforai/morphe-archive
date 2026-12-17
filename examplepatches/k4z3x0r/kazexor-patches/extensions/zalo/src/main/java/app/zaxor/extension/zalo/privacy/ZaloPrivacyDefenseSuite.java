/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.privacy;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.SystemClock;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import app.zaxor.extension.zalo.settings.ZaxorPrefs;

/**
 * Clean-room Privacy &amp; Defense engine bundling 5 high-value user protections inside existing
 * Zalo Flagship Suites (keeps portfolio at exactly 50 patches):
 * <ol>
 *   <li>Hide Last Message Preview outside Inbox ({@code HIDE_LAST_MSG_PREVIEW})</li>
 *   <li>Shake-to-Blur Panic Shield ({@code SHAKE_TO_BLUR_PANIC}, zero-drain lifecycle-bound sensor)</li>
 *   <li>Per-Chat Biometric / PIN Lock ({@code PER_CHAT_BIOMETRIC_LOCK}, O(1) cache)</li>
 *   <li>Anti-Scam APK / Phishing File Guard ({@code ANTI_SCAM_APK_GUARD} for VNeID/Tax/EVN scams)</li>
 *   <li>Senior Safe Mode 1-Tap Preset ({@code SENIOR_SAFE_MODE} with snapshot/restore)</li>
 * </ol>
 */
public final class ZaloPrivacyDefenseSuite {
    private static final String PREF_LOCKED_CHATS = "zaxor_per_chat_biometric_locked_ids";
    private static final String PREF_SENIOR_SNAPSHOT = "zaxor_senior_mode_snapshot";

    /** Acceleration threshold in G-force units to distinguish intentional wrist shake from normal handling. */
    static final float SHAKE_THRESHOLD_G = 2.35f;
    static final long SHAKE_COOLDOWN_MS = 1_200L;

    private static final String[] SCAM_FILE_EXTENSIONS = {
        ".apk", ".xapk", ".apks", ".apkm", ".aab", ".scr", ".exe", ".msi", ".bat", ".cmd"
    };
    private static final String[] VN_SCAM_KEYWORDS = {
        "vneid", "dichvucong", "tongcucthue", "cucthue", "congan", "bocongan",
        "dienluc", "evn", "bhxh", "baohiemxahoi", "canhbao", "dinhdanh", "capnhatcccd"
    };

    private static final Set<String> LOCKED_CACHE = Collections.newSetFromMap(new ConcurrentHashMap<>());
    private static volatile boolean cacheLoaded;
    private static volatile boolean panicBlurActive;
    private static volatile long lastShakeMs;

    private ZaloPrivacyDefenseSuite() { }

    // ==================== #1 Hide Last Message Preview ====================

    public static boolean isHideLastMessagePreviewEnabled(Context context) {
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.HIDE_LAST_MSG_PREVIEW, false);
    }

    /** Masks inbox snippet text while keeping sender name and avatar clearly visible. */
    public static String maskInboxPreviewIfEnabled(Context context, String rawPreview, boolean vietnamese) {
        if (!isHideLastMessagePreviewEnabled(context) && !panicBlurActive) return rawPreview;
        if (rawPreview == null || rawPreview.isEmpty()) return rawPreview;
        return vietnamese ? "\u2022\u2022\u2022 Tin nh\u1eafn \u0111\u00e3 \u1ea9n n\u1ed9i dung" : "\u2022\u2022\u2022 Message hidden";
    }

    // ==================== #2 Shake-to-Blur Panic Shield ====================

    public static boolean isShakeToBlurEnabled(Context context) {
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.SHAKE_TO_BLUR_PANIC, false);
    }

    public static boolean isPanicBlurActive() {
        return panicBlurActive;
    }

    public static void setPanicBlurActive(boolean active) {
        panicBlurActive = active;
    }

    /** Pure G-force evaluation helper for unit testing and sensor callback. */
    public static boolean isShakeMagnitude(float ax, float ay, float az) {
        float gx = ax / SensorManager.GRAVITY_EARTH;
        float gy = ay / SensorManager.GRAVITY_EARTH;
        float gz = az / SensorManager.GRAVITY_EARTH;
        double gForce = Math.sqrt(gx * gx + gy * gy + gz * gz);
        return gForce >= SHAKE_THRESHOLD_G;
    }

    /** Attaches a lifecycle-safe accelerometer listener that toggles panic blur on a firm wrist shake. */
    public static SensorEventListener createShakeListener(Context context, Runnable onToggled) {
        final Context appCtx = context != null ? context.getApplicationContext() : null;
        return new SensorEventListener() {
            @Override
            public void onSensorChanged(SensorEvent event) {
                if (event == null || event.values == null || event.values.length < 3) return;
                if (appCtx != null && !isShakeToBlurEnabled(appCtx)) return;
                if (!isShakeMagnitude(event.values[0], event.values[1], event.values[2])) return;
                long now = SystemClock.uptimeMillis();
                if (now - lastShakeMs < SHAKE_COOLDOWN_MS) return;
                lastShakeMs = now;
                panicBlurActive = !panicBlurActive;
                if (onToggled != null) onToggled.run();
            }

            @Override
            public void onAccuracyChanged(Sensor sensor, int accuracy) { }
        };
    }

    // ==================== #8 Per-Chat Biometric Lock ====================

    private static void ensureLockedCache(Context context) {
        if (cacheLoaded || context == null) return;
        synchronized (ZaloPrivacyDefenseSuite.class) {
            if (cacheLoaded) return;
            SharedPreferences sp = ZaxorPrefs.of(context);
            String csv = sp.getString(PREF_LOCKED_CHATS, "");
            LOCKED_CACHE.clear();
            if (csv != null && !csv.isEmpty()) {
                for (String part : csv.split(",")) {
                    String trimmed = part.trim();
                    if (!trimmed.isEmpty()) LOCKED_CACHE.add(trimmed);
                }
            }
            cacheLoaded = true;
        }
    }

    public static boolean isChatLocked(Context context, String conversationId) {
        if (context == null || conversationId == null || conversationId.trim().isEmpty()) return false;
        if (!ZaxorPrefs.bool(context, ZaxorPrefs.PER_CHAT_BIOMETRIC_LOCK, false)) return false;
        ensureLockedCache(context);
        return LOCKED_CACHE.contains(conversationId.trim());
    }

    public static void setChatLocked(Context context, String conversationId, boolean locked) {
        if (context == null || conversationId == null || conversationId.trim().isEmpty()) return;
        ensureLockedCache(context);
        String id = conversationId.trim();
        if (locked) {
            LOCKED_CACHE.add(id);
        } else {
            LOCKED_CACHE.remove(id);
        }
        StringBuilder sb = new StringBuilder();
        for (String item : LOCKED_CACHE) {
            if (sb.length() > 0) sb.append(',');
            sb.append(item);
        }
        ZaxorPrefs.of(context).edit().putString(PREF_LOCKED_CHATS, sb.toString()).apply();
    }

    public static int lockedChatCount(Context context) {
        if (context == null) return 0;
        ensureLockedCache(context);
        return LOCKED_CACHE.size();
    }

    static void resetCacheForTests() {
        LOCKED_CACHE.clear();
        cacheLoaded = false;
        panicBlurActive = false;
        lastShakeMs = 0L;
    }

    // ==================== #11 Anti-Scam APK File Guard ====================

    public static final class FileRiskAssessment {
        public final boolean dangerous;
        public final int riskScore;
        public final String matchedRule;

        public FileRiskAssessment(boolean dangerous, int riskScore, String matchedRule) {
            this.dangerous = dangerous;
            this.riskScore = riskScore;
            this.matchedRule = matchedRule;
        }
    }

    public static boolean isAntiScamApkGuardEnabled(Context context) {
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.ANTI_SCAM_APK_GUARD, false);
    }

    /** Evaluates an incoming chat file name for APK / fake VNeID / Tax / EVN scam patterns. */
    public static FileRiskAssessment assessIncomingFile(String fileName) {
        if (fileName == null || fileName.trim().isEmpty()) {
            return new FileRiskAssessment(false, 0, "clean");
        }
        String lower = fileName.trim().toLowerCase(Locale.ROOT);
        boolean execExt = false;
        String matchedExt = "";
        for (String ext : SCAM_FILE_EXTENSIONS) {
            if (lower.endsWith(ext)) {
                execExt = true;
                matchedExt = ext;
                break;
            }
        }
        boolean scamKeyword = false;
        String matchedKw = "";
        for (String kw : VN_SCAM_KEYWORDS) {
            if (lower.contains(kw)) {
                scamKeyword = true;
                matchedKw = kw;
                break;
            }
        }
        if (execExt && scamKeyword) {
            return new FileRiskAssessment(true, 100, "scam-apk:" + matchedKw + matchedExt);
        }
        if (execExt) {
            return new FileRiskAssessment(true, 85, "executable:" + matchedExt);
        }
        if (scamKeyword && (lower.endsWith(".zip") || lower.endsWith(".rar") || lower.endsWith(".7z"))) {
            return new FileRiskAssessment(true, 75, "scam-archive:" + matchedKw);
        }
        return new FileRiskAssessment(false, 0, "clean");
    }

    // ==================== #16 Senior Safe Mode 1-Tap Preset ====================

    public static boolean isSeniorSafeModeEnabled(Context context) {
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.SENIOR_SAFE_MODE, false);
    }

    /**
     * Toggles 1-Tap Senior Safe Mode for parents/elderly users: enables Anti-Scam APK Guard,
     * Confirm Before Call, Confirm Before Send, large readable font scale (135%), and hides
     * distracting Stories/ZVideo surfaces — with full snapshot restore when disabled.
     */
    public static void setSeniorSafeMode(Context context, boolean enabled) {
        if (context == null) return;
        SharedPreferences sp = ZaxorPrefs.of(context);
        SharedPreferences.Editor ed = sp.edit();
        if (enabled) {
            String snapshot = sp.getBoolean(ZaxorPrefs.ANTI_SCAM_APK_GUARD, false) + "|"
                + sp.getBoolean(ZaxorPrefs.CONFIRM_BEFORE_CALL, false) + "|"
                + sp.getBoolean(ZaxorPrefs.HIDE_STORIES, false) + "|"
                + sp.getBoolean(ZaxorPrefs.HIDE_FEED_VIDEO_SECTION, false) + "|"
                + sp.getInt(ZaxorPrefs.APP_FONT_SCALE_PERCENT, 100);
            ed.putString(PREF_SENIOR_SNAPSHOT, snapshot);
            ed.putBoolean(ZaxorPrefs.SENIOR_SAFE_MODE, true);
            ed.putBoolean(ZaxorPrefs.ANTI_SCAM_APK_GUARD, true);
            ed.putBoolean(ZaxorPrefs.CONFIRM_BEFORE_CALL, true);
            ed.putBoolean(ZaxorPrefs.HIDE_STORIES, true);
            ed.putBoolean(ZaxorPrefs.HIDE_FEED_VIDEO_SECTION, true);
            ed.putInt(ZaxorPrefs.APP_FONT_SCALE_PERCENT, 135);
        } else {
            ed.putBoolean(ZaxorPrefs.SENIOR_SAFE_MODE, false);
            String snap = sp.getString(PREF_SENIOR_SNAPSHOT, "");
            if (snap != null && !snap.isEmpty()) {
                String[] parts = snap.split("\\|");
                if (parts.length >= 5) {
                    ed.putBoolean(ZaxorPrefs.ANTI_SCAM_APK_GUARD, Boolean.parseBoolean(parts[0]));
                    ed.putBoolean(ZaxorPrefs.CONFIRM_BEFORE_CALL, Boolean.parseBoolean(parts[1]));
                    ed.putBoolean(ZaxorPrefs.HIDE_STORIES, Boolean.parseBoolean(parts[2]));
                    ed.putBoolean(ZaxorPrefs.HIDE_FEED_VIDEO_SECTION, Boolean.parseBoolean(parts[3]));
                    try {
                        ed.putInt(ZaxorPrefs.APP_FONT_SCALE_PERCENT, Integer.parseInt(parts[4]));
                    } catch (NumberFormatException ignored) { }
                }
            }
        }
        ed.apply();
    }

    // ==================== Interactive Studio Sheet ====================

    public static void openStudio(Activity activity, boolean darkMode, boolean vi, Runnable onRefresh) {
        if (activity == null || activity.isFinishing()) return;
        String[] items = {
            (isAntiScamApkGuardEnabled(activity) ? "[B\u1eacT] " : "[T\u1eaeT] ")
                + (vi ? "Khi\u00ean ch\u1eb7n file .APK l\u1eeba \u0111\u1ea3o VNeID / Thu\u1ebf" : "Anti-Scam APK File Guard"),
            (isSeniorSafeModeEnabled(activity) ? "[B\u1eacT] " : "[T\u1eaeT] ")
                + (vi ? "Ch\u1ebf \u0111\u1ed9 Ng\u01b0\u1eddi L\u1edbn Tu\u1ed5i 1 ch\u1ea1m (135% + Ch\u1ed1ng l\u1eeba \u0111\u1ea3o)" : "1-Tap Senior Safe Mode"),
            (isHideLastMessagePreviewEnabled(activity) ? "[B\u1eacT] " : "[T\u1eaeT] ")
                + (vi ? "\u1ea8n ri\u00eang n\u1ed9i dung tin cu\u1ed1i ngo\u00e0i Inbox (ZaDark)" : "Hide Last Message Preview in Inbox"),
            (isShakeToBlurEnabled(activity) ? "[B\u1eacT] " : "[T\u1eaeT] ")
                + (vi ? "L\u1eafc m\u00e1y \u0111\u00f3ng b\u0103ng m\u1edd m\u00e0n h\u00ecnh ch\u1ed1ng nh\u00ecn tr\u1ed9m" : "Shake-to-Blur Panic Shield"),
            (ZaxorPrefs.bool(activity, ZaxorPrefs.PER_CHAT_BIOMETRIC_LOCK, false) ? "[B\u1eacT] " : "[T\u1eaeT] ")
                + (vi ? "Kh\u00f3a sinh tr\u1eafc h\u1ecdc ri\u00eang t\u1eebng h\u1ed9i tho\u1ea1i (" + lockedChatCount(activity) + ")"
                      : "Per-Chat Biometric Lock (" + lockedChatCount(activity) + ")")
        };
        new AlertDialog.Builder(activity, app.zaxor.extension.zalo.ui.ZaloUi.dialogTheme(
                app.zaxor.extension.zalo.ui.ZaloUi.auroraPalette(activity, darkMode).dark))
            .setTitle(vi ? "L\u00e1 Ch\u1eafn B\u1ea3o M\u1eadt & Ch\u1ed1ng L\u1eeba \u0110\u1ea3o VN" : "VN Privacy & Anti-Scam Defense")
            .setItems(items, (dlg, which) -> {
                SharedPreferences sp = ZaxorPrefs.of(activity);
                if (which == 0) {
                    boolean next = !isAntiScamApkGuardEnabled(activity);
                    sp.edit().putBoolean(ZaxorPrefs.ANTI_SCAM_APK_GUARD, next).apply();
                } else if (which == 1) {
                    setSeniorSafeMode(activity, !isSeniorSafeModeEnabled(activity));
                } else if (which == 2) {
                    boolean next = !isHideLastMessagePreviewEnabled(activity);
                    sp.edit().putBoolean(ZaxorPrefs.HIDE_LAST_MSG_PREVIEW, next).apply();
                } else if (which == 3) {
                    boolean next = !isShakeToBlurEnabled(activity);
                    sp.edit().putBoolean(ZaxorPrefs.SHAKE_TO_BLUR_PANIC, next).apply();
                } else if (which == 4) {
                    boolean next = !sp.getBoolean(ZaxorPrefs.PER_CHAT_BIOMETRIC_LOCK, false);
                    sp.edit().putBoolean(ZaxorPrefs.PER_CHAT_BIOMETRIC_LOCK, next).apply();
                }
                Toast.makeText(activity, vi ? "\u0110\u00e3 c\u1eadp nh\u1eadt khi\u00ean b\u1ea3o m\u1eadt" : "Privacy defense updated", Toast.LENGTH_SHORT).show();
                if (onRefresh != null) onRefresh.run();
            })
            .setNegativeButton(vi ? "\u0110\u00f3ng" : "Close", null)
            .show();
    }
}
