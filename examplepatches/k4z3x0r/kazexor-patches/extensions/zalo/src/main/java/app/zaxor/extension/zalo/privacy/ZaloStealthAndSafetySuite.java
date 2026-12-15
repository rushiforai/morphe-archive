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
import android.hardware.display.DisplayManager;
import android.view.Display;
import android.widget.EditText;
import android.widget.Toast;

import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Locale;
import java.util.regex.Pattern;

import app.zaxor.extension.zalo.settings.ZaloI18n;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Clean-Room Zalo Stealth, Hardware Panic, Call Pacer &amp; Senior Safe-Mode Suite:
 * <ol>
 *   <li><b>Auto Streamer / Screen-Record Redact Mode</b>: detects active virtual/presentation
 *       displays (screen recording/casting) and masks names, phone numbers, bank accounts, and
 *       currency amounts in real time.</li>
 *   <li><b>Flip-to-Lock Panic &amp; Multi-PIN Secret Dial-Code Vault</b>: accelerometer face-down
 *       detector ({@code z < -7.5 m/s^2}) triggering immediate task hide + lock, plus salted
 *       SHA-256 secret dial-code verification (zero plaintext PIN stored).</li>
 *   <li><b>Call Haptic Pacer &amp; Sleep Auto-Hangup Timer</b>: periodic haptic interval ticks
 *       (5/10/15 min) and configurable sleep auto-hangup deadline.</li>
 *   <li><b>1-Tap Senior / Parent Safe-Mode Super-Preset</b>: applies 6 protective layers in one
 *       tap (133% font, hide Discovery/Timeline/ZVideo/Ads/OA/zCloud/Birthday, enable Scam &amp;
 *       Phishing shields, Confirm Before Call &amp; Unfriend guards) with 1-tap snapshot revert.</li>
 * </ol>
 */
public final class ZaloStealthAndSafetySuite {

    private static final float FLIP_FACE_DOWN_Z = -7.5f;
    private static final long FLIP_HOLD_MS = 250L;
    private static final Pattern PHONE_OR_STK = Pattern.compile("\\b(?:0\\d{8,10}|\\+?84\\d{8,10}|\\d{9,16})\\b");
    private static final Pattern CURRENCY_MASK = Pattern.compile("(?i)\\b\\d+(?:[.,]\\d+)*\\s*(?:k|tr|trieu|vnd|d)\\b");

    private static volatile long faceDownSinceMs = 0L;

    private ZaloStealthAndSafetySuite() { }

    // -------------------------------------------------------------------------
    // 1. Auto Streamer / Screen-Record Redact Mode
    // -------------------------------------------------------------------------

    public static boolean isStreamerModeEnabled(Context context) {
        if (context == null || ZaxorPrefs.isMasterPaused(context)) return false;
        return ZaxorPrefs.of(context).getBoolean(ZaxorPrefs.STREAMER_REDACT_MODE, false);
    }

    /** Returns true when a secondary/virtual display (screen cast/record) is active. */
    public static boolean hasActiveVirtualDisplay(Context context) {
        if (context == null) return false;
        try {
            DisplayManager dm = (DisplayManager) context.getSystemService(Context.DISPLAY_SERVICE);
            if (dm == null) return false;
            Display[] displays = dm.getDisplays();
            if (displays == null) return false;
            for (Display d : displays) {
                if (d != null && d.getDisplayId() != Display.DEFAULT_DISPLAY) {
                    return true;
                }
            }
        } catch (Throwable ignored) { }
        return false;
    }

    public static boolean shouldRedactNow(Context context) {
        if (context == null) return false;
        if (isStreamerModeEnabled(context)) return true;
        boolean autoOnCast = ZaxorPrefs.of(context).getBoolean(ZaxorPrefs.STREAMER_AUTO_ON_RECORD, false);
        return autoOnCast && hasActiveVirtualDisplay(context);
    }

    /** Masks a contact display name into an anonymous alias when Streamer Redact is active. */
    public static String redactDisplayName(String realName) {
        if (realName == null || realName.trim().isEmpty()) return "Contact";
        String trimmed = realName.trim();
        int hash = Math.abs(trimmed.hashCode()) % 900 + 100;
        return "User #" + hash;
    }

    /** Masks phone numbers, bank accounts, and currency amounts in preview snippets. */
    public static String redactSensitivePreview(String text) {
        if (text == null || text.isEmpty()) return "";
        String step1 = PHONE_OR_STK.matcher(text).replaceAll("••••••");
        return CURRENCY_MASK.matcher(step1).replaceAll("•••₫");
    }

    // -------------------------------------------------------------------------
    // 2. Flip-to-Lock Panic & Multi-PIN Secret Dial-Code
    // -------------------------------------------------------------------------

    public static boolean isFlipToLockEnabled(Context context) {
        if (context == null) return false;
        return ZaxorPrefs.of(context).getBoolean(ZaxorPrefs.FLIP_TO_LOCK_PANIC, false);
    }

    /** Pure accelerometer face-down state machine; returns true once held face-down >= 250ms. */
    public static boolean evaluateFlipPanic(float accelZ, long nowMs) {
        if (accelZ <= FLIP_FACE_DOWN_Z) {
            if (faceDownSinceMs == 0L) {
                faceDownSinceMs = nowMs;
                return false;
            }
            if ((nowMs - faceDownSinceMs) >= FLIP_HOLD_MS) {
                faceDownSinceMs = 0L;
                return true;
            }
            return false;
        }
        faceDownSinceMs = 0L;
        return false;
    }

    public static void resetFlipDetectorForTest() {
        faceDownSinceMs = 0L;
    }

    /** Stores a salted SHA-256 hash of a secret search-bar dial code (e.g. #1234). */
    public static boolean saveSecretDialCode(Context context, String rawCode) {
        if (context == null || rawCode == null) return false;
        String clean = rawCode.trim();
        if (clean.length() < 4 || !clean.startsWith("#")) return false;
        String salt = Long.toHexString(System.nanoTime());
        String hash = sha256(salt + ":" + clean);
        ZaxorPrefs.of(context).edit()
            .putString(ZaxorPrefs.SECRET_DIAL_CODE_SALT, salt)
            .putString(ZaxorPrefs.SECRET_DIAL_CODE_HASH, hash)
            .apply();
        return true;
    }

    public static boolean matchesSecretDialCode(Context context, String candidate) {
        if (context == null || candidate == null || candidate.trim().isEmpty()) return false;
        SharedPreferences prefs = ZaxorPrefs.of(context);
        String salt = prefs.getString(ZaxorPrefs.SECRET_DIAL_CODE_SALT, "");
        String expected = prefs.getString(ZaxorPrefs.SECRET_DIAL_CODE_HASH, "");
        if (salt.isEmpty() || expected.isEmpty()) return false;
        return expected.equals(sha256(salt + ":" + candidate.trim()));
    }

    // -------------------------------------------------------------------------
    // 3. Call Haptic Pacer & Sleep Auto-Hangup Timer
    // -------------------------------------------------------------------------

    /** Returns true if a periodic haptic vibration tick should fire at elapsedCallMs. */
    public static boolean shouldFireCallHapticTick(long elapsedCallMs, int intervalMinutes, int lastFiredBucket) {
        if (intervalMinutes <= 0 || elapsedCallMs <= 0L) return false;
        long intervalMs = intervalMinutes * 60_000L;
        int bucket = (int) (elapsedCallMs / intervalMs);
        return bucket > 0 && bucket > lastFiredBucket;
    }

    /** Returns true when a call has reached or exceeded the Sleep Auto-Hangup timer limit. */
    public static boolean shouldAutoHangupCall(long elapsedCallMs, int autoHangupMinutes) {
        if (autoHangupMinutes <= 0 || elapsedCallMs <= 0L) return false;
        return elapsedCallMs >= (autoHangupMinutes * 60_000L);
    }

    // -------------------------------------------------------------------------
    // 4. 1-Tap Senior / Parent Safe-Mode Super-Preset (With 1-Tap Revert)
    // -------------------------------------------------------------------------

    public static boolean isSeniorSafeModeActive(Context context) {
        if (context == null) return false;
        return ZaxorPrefs.of(context).getBoolean(ZaxorPrefs.SENIOR_SAFE_MODE_ACTIVE, false);
    }

    /** Applies 6 protective Senior Safe-Mode layers and saves a snapshot for clean 1-tap revert. */
    public static int enableSeniorSafeMode(Context context) {
        if (context == null) return 0;
        SharedPreferences prefs = ZaxorPrefs.of(context);
        try {
            JSONObject snap = new JSONObject();
            snap.put(ZaxorPrefs.APP_FONT_SCALE_PERCENT, prefs.getInt(ZaxorPrefs.APP_FONT_SCALE_PERCENT, 0));
            snap.put(ZaxorPrefs.HIDE_DISCOVERY, prefs.getBoolean(ZaxorPrefs.HIDE_DISCOVERY, true));
            snap.put(ZaxorPrefs.HIDE_TIMELINE, prefs.getBoolean(ZaxorPrefs.HIDE_TIMELINE, false));
            snap.put(ZaxorPrefs.HIDE_MESSAGE_ADS, prefs.getBoolean(ZaxorPrefs.HIDE_MESSAGE_ADS, true));
            snap.put(ZaxorPrefs.HIDE_FEED_ADS, prefs.getBoolean(ZaxorPrefs.HIDE_FEED_ADS, true));
            snap.put(ZaxorPrefs.HIDE_ZALO_VIDEO_ADS, prefs.getBoolean(ZaxorPrefs.HIDE_ZALO_VIDEO_ADS, true));
            snap.put(ZaxorPrefs.HIDE_OA_MESSAGES, prefs.getBoolean(ZaxorPrefs.HIDE_OA_MESSAGES, false));
            snap.put(ZaxorPrefs.HIDE_ZCLOUD_PROMPTS, prefs.getBoolean(ZaxorPrefs.HIDE_ZCLOUD_PROMPTS, false));
            snap.put(ZaxorPrefs.HIDE_BIRTHDAY_HUB, prefs.getBoolean(ZaxorPrefs.HIDE_BIRTHDAY_HUB, false));
            snap.put(ZaxorPrefs.PHISHING_LINK_GUARD, prefs.getBoolean(ZaxorPrefs.PHISHING_LINK_GUARD, true));
            snap.put(ZaxorPrefs.VN_SCAM_SHIELD_ENABLED, prefs.getBoolean(ZaxorPrefs.VN_SCAM_SHIELD_ENABLED, false));
            snap.put(ZaxorPrefs.CONFIRM_BEFORE_CALL, prefs.getBoolean(ZaxorPrefs.CONFIRM_BEFORE_CALL, true));
            snap.put(ZaxorPrefs.WAVE_V_CONFIRM_UNFRIEND_LEAVE, prefs.getBoolean(ZaxorPrefs.WAVE_V_CONFIRM_UNFRIEND_LEAVE, true));

            prefs.edit()
                .putString(ZaxorPrefs.SENIOR_SAFE_MODE_SNAPSHOT, snap.toString())
                .putBoolean(ZaxorPrefs.SENIOR_SAFE_MODE_ACTIVE, true)
                .putInt(ZaxorPrefs.APP_FONT_SCALE_PERCENT, 133)
                .putBoolean(ZaxorPrefs.HIDE_DISCOVERY, true)
                .putBoolean(ZaxorPrefs.HIDE_TIMELINE, true)
                .putBoolean(ZaxorPrefs.HIDE_MESSAGE_ADS, true)
                .putBoolean(ZaxorPrefs.HIDE_FEED_ADS, true)
                .putBoolean(ZaxorPrefs.HIDE_ZALO_VIDEO_ADS, true)
                .putBoolean(ZaxorPrefs.HIDE_OA_MESSAGES, true)
                .putBoolean(ZaxorPrefs.HIDE_ZCLOUD_PROMPTS, true)
                .putBoolean(ZaxorPrefs.HIDE_BIRTHDAY_HUB, true)
                .putBoolean(ZaxorPrefs.PHISHING_LINK_GUARD, true)
                .putBoolean(ZaxorPrefs.VN_SCAM_SHIELD_ENABLED, true)
                .putBoolean(ZaxorPrefs.CONFIRM_BEFORE_CALL, true)
                .putBoolean(ZaxorPrefs.WAVE_V_CONFIRM_UNFRIEND_LEAVE, true)
                .apply();
            return 13;
        } catch (Throwable ignored) {
            return 0;
        }
    }

    /** Restores preferences to their exact pre-Senior-Mode snapshot. */
    public static boolean disableSeniorSafeMode(Context context) {
        if (context == null) return false;
        SharedPreferences prefs = ZaxorPrefs.of(context);
        String raw = prefs.getString(ZaxorPrefs.SENIOR_SAFE_MODE_SNAPSHOT, "");
        SharedPreferences.Editor ed = prefs.edit().putBoolean(ZaxorPrefs.SENIOR_SAFE_MODE_ACTIVE, false);
        if (raw != null && !raw.trim().isEmpty()) {
            try {
                JSONObject snap = new JSONObject(raw);
                ed.putInt(ZaxorPrefs.APP_FONT_SCALE_PERCENT, snap.optInt(ZaxorPrefs.APP_FONT_SCALE_PERCENT, 0));
                ed.putBoolean(ZaxorPrefs.HIDE_DISCOVERY, snap.optBoolean(ZaxorPrefs.HIDE_DISCOVERY, true));
                ed.putBoolean(ZaxorPrefs.HIDE_TIMELINE, snap.optBoolean(ZaxorPrefs.HIDE_TIMELINE, false));
                ed.putBoolean(ZaxorPrefs.HIDE_MESSAGE_ADS, snap.optBoolean(ZaxorPrefs.HIDE_MESSAGE_ADS, true));
                ed.putBoolean(ZaxorPrefs.HIDE_FEED_ADS, snap.optBoolean(ZaxorPrefs.HIDE_FEED_ADS, true));
                ed.putBoolean(ZaxorPrefs.HIDE_ZALO_VIDEO_ADS, snap.optBoolean(ZaxorPrefs.HIDE_ZALO_VIDEO_ADS, true));
                ed.putBoolean(ZaxorPrefs.HIDE_OA_MESSAGES, snap.optBoolean(ZaxorPrefs.HIDE_OA_MESSAGES, false));
                ed.putBoolean(ZaxorPrefs.HIDE_ZCLOUD_PROMPTS, snap.optBoolean(ZaxorPrefs.HIDE_ZCLOUD_PROMPTS, false));
                ed.putBoolean(ZaxorPrefs.HIDE_BIRTHDAY_HUB, snap.optBoolean(ZaxorPrefs.HIDE_BIRTHDAY_HUB, false));
                ed.putBoolean(ZaxorPrefs.PHISHING_LINK_GUARD, snap.optBoolean(ZaxorPrefs.PHISHING_LINK_GUARD, true));
                ed.putBoolean(ZaxorPrefs.VN_SCAM_SHIELD_ENABLED, snap.optBoolean(ZaxorPrefs.VN_SCAM_SHIELD_ENABLED, false));
                ed.putBoolean(ZaxorPrefs.CONFIRM_BEFORE_CALL, snap.optBoolean(ZaxorPrefs.CONFIRM_BEFORE_CALL, true));
                ed.putBoolean(ZaxorPrefs.WAVE_V_CONFIRM_UNFRIEND_LEAVE, snap.optBoolean(ZaxorPrefs.WAVE_V_CONFIRM_UNFRIEND_LEAVE, true));
            } catch (Throwable ignored) { }
        }
        ed.remove(ZaxorPrefs.SENIOR_SAFE_MODE_SNAPSHOT).apply();
        return true;
    }

    // -------------------------------------------------------------------------
    // Interactive Aurora Studio
    // -------------------------------------------------------------------------

    public static void openStealthSafetyStudio(Activity activity, boolean darkMode) {
        openStealthSafetyStudio(activity, darkMode, null);
    }

    public static void openStealthSafetyStudio(Activity activity, boolean darkMode, Runnable onRefresh) {
        if (activity == null) return;
        boolean vi = "vi".equals(ZaloI18n.effectiveLang(activity));
        SharedPreferences prefs = ZaxorPrefs.of(activity);
        boolean streamerOn = isStreamerModeEnabled(activity);
        boolean autoCast = prefs.getBoolean(ZaxorPrefs.STREAMER_AUTO_ON_RECORD, false);
        boolean flipOn = isFlipToLockEnabled(activity);
        boolean seniorOn = isSeniorSafeModeActive(activity);
        int pacerMin = prefs.getInt(ZaxorPrefs.CALL_HAPTIC_PACER_MIN, 0);
        int hangupMin = prefs.getInt(ZaxorPrefs.CALL_SLEEP_AUTO_HANGUP_MIN, 0);

        String[] items = new String[] {
            (streamerOn ? "[ON] " : "[OFF] ") + (vi ? "Chế độ Quay/Share Màn Hình (Ẩn tên & STK)" : "Streamer Redact Mode"),
            (autoCast ? "[ON] " : "[OFF] ") + (vi ? "Tự động che khi phát hiện quay màn hình" : "Auto-Redact on Screen Cast/Record"),
            (flipOn ? "[ON] " : "[OFF] ") + (vi ? "Úp máy khóa khẩn cấp (Flip-to-Lock Panic)" : "Flip-to-Lock Panic"),
            vi ? "Đặt mã PIN bí mật trên thanh tìm kiếm (#xxxx)" : "Set Secret Search Dial-Code (#xxxx)",
            (seniorOn ? "[ON] " : "[OFF] ") + (vi ? "Chế độ Bố Mẹ / An Toàn Tuyệt Đối (1 chạm)" : "1-Tap Senior Safe-Mode Preset"),
            vi ? "Rung nhắc thời lượng gọi: " + (pacerMin == 0 ? "Tắt" : pacerMin + " phút")
               : "Call Haptic Pacer: " + (pacerMin == 0 ? "Off" : pacerMin + " min"),
            vi ? "Hẹn giờ tự ngắt cuộc gọi ngủ quên: " + (hangupMin == 0 ? "Tắt" : hangupMin + " phút")
               : "Call Sleep Auto-Hangup: " + (hangupMin == 0 ? "Off" : hangupMin + " min")
        };

        new AlertDialog.Builder(activity, ZaloUi.dialogTheme(darkMode))
            .setTitle(vi ? "Ẩn Thân, Khóa Nhanh & An Toàn Gia Đình" : "Stealth, Panic & Family Safety")
            .setItems(items, (d, which) -> {
                if (which == 0) {
                    prefs.edit().putBoolean(ZaxorPrefs.STREAMER_REDACT_MODE, !streamerOn).apply();
                    Toast.makeText(activity, !streamerOn
                        ? (vi ? "Đã bật Chế độ Quay màn hình ẩn danh" : "Streamer Redact ON")
                        : (vi ? "Đã tắt Chế độ Quay màn hình ẩn danh" : "Streamer Redact OFF"), Toast.LENGTH_SHORT).show();
                } else if (which == 1) {
                    prefs.edit().putBoolean(ZaxorPrefs.STREAMER_AUTO_ON_RECORD, !autoCast).apply();
                    Toast.makeText(activity, !autoCast
                        ? (vi ? "Đã bật Tự che khi quay màn hình" : "Auto-Redact ON")
                        : (vi ? "Đã tắt Tự che khi quay màn hình" : "Auto-Redact OFF"), Toast.LENGTH_SHORT).show();
                } else if (which == 2) {
                    prefs.edit().putBoolean(ZaxorPrefs.FLIP_TO_LOCK_PANIC, !flipOn).apply();
                    Toast.makeText(activity, !flipOn
                        ? (vi ? "Đã bật Úp máy khóa khẩn cấp" : "Flip-to-Lock ON")
                        : (vi ? "Đã tắt Úp máy khóa khẩn cấp" : "Flip-to-Lock OFF"), Toast.LENGTH_SHORT).show();
                } else if (which == 3) {
                    EditText et = new EditText(activity);
                    et.setHint("#1234");
                    ZaloUi.styleDialogEditText(et, activity, darkMode);
                    new AlertDialog.Builder(activity, ZaloUi.dialogTheme(darkMode))
                        .setTitle(vi ? "Đặt mã bí mật (bắt đầu bằng #, >= 4 ký tự)" : "Set Secret Dial-Code (#xxxx)")
                        .setView(et)
                        .setPositiveButton(vi ? "Lưu" : "Save", (dd, ww) -> {
                            boolean ok = saveSecretDialCode(activity, et.getText().toString());
                            Toast.makeText(activity, ok
                                ? (vi ? "Đã lưu mã bí mật (mã hóa SHA-256)" : "Secret dial-code saved (SHA-256)")
                                : (vi ? "Mã phải bắt đầu bằng # và tối thiểu 4 ký tự" : "Code must start with # and be >= 4 chars"),
                                Toast.LENGTH_LONG).show();
                        })
                        .setNegativeButton(vi ? "Hủy" : "Cancel", null)
                        .show();
                } else if (which == 4) {
                    if (seniorOn) {
                        disableSeniorSafeMode(activity);
                        Toast.makeText(activity, vi ? "Đã hoàn tác Chế độ Bố Mẹ" : "Senior Safe-Mode reverted", Toast.LENGTH_SHORT).show();
                    } else {
                        enableSeniorSafeMode(activity);
                        Toast.makeText(activity, vi ? "Đã bật Chế độ Bố Mẹ (6 lớp bảo vệ)" : "Senior Safe-Mode ON (6 layers)", Toast.LENGTH_LONG).show();
                    }
                    if (onRefresh != null) onRefresh.run();
                } else if (which == 5) {
                    int next = pacerMin == 0 ? 5 : (pacerMin == 5 ? 10 : (pacerMin == 10 ? 15 : 0));
                    prefs.edit().putInt(ZaxorPrefs.CALL_HAPTIC_PACER_MIN, next).apply();
                    Toast.makeText(activity, next == 0
                        ? (vi ? "Đã tắt Rung nhắc cuộc gọi" : "Call Haptic Pacer OFF")
                        : (vi ? "Rung nhắc mỗi " + next + " phút" : "Haptic tick every " + next + " min"), Toast.LENGTH_SHORT).show();
                } else if (which == 6) {
                    int next = hangupMin == 0 ? 30 : (hangupMin == 30 ? 60 : (hangupMin == 60 ? 120 : 0));
                    prefs.edit().putInt(ZaxorPrefs.CALL_SLEEP_AUTO_HANGUP_MIN, next).apply();
                    Toast.makeText(activity, next == 0
                        ? (vi ? "Đã tắt Tự ngắt cuộc gọi" : "Sleep Auto-Hangup OFF")
                        : (vi ? "Tự ngắt gọi sau " + next + " phút" : "Auto-hangup after " + next + " min"), Toast.LENGTH_SHORT).show();
                }
            })
            .setNegativeButton(vi ? "Đóng" : "Close", null)
            .show();
    }

    private static String sha256(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] d = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(d.length * 2);
            for (byte b : d) sb.append(String.format(Locale.US, "%02x", b & 0xff));
            return sb.toString();
        } catch (Throwable ignored) {
            return Integer.toHexString(input.hashCode());
        }
    }
}
