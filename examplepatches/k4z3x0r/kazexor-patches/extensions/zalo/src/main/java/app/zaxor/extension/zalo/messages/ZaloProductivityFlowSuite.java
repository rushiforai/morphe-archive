/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.messages;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Build;
import android.widget.Toast;

import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.regex.Pattern;

import app.zaxor.extension.zalo.settings.ZaxorPrefs;

/**
 * Clean-room Productivity &amp; Flow engine bundling 5 high-value daily workflows inside existing
 * Zalo Flagship Suites (keeps portfolio at exactly 50 patches):
 * <ol>
 *   <li>Smart Group Digest classifier (@mention, Files/PDF, Links, Bank/Money)</li>
 *   <li>4G/5G Cellular Battery Ultra-Saver mode ({@code CELLULAR_ULTRA_SAVER})</li>
 *   <li>In-Call Quick Memo linked to per-contact notes ({@code IN_CALL_QUICK_MEMO})</li>
 *   <li>Reading Position Pin per conversation ({@code READING_POSITION_PIN})</li>
 *   <li>Auto-Hide Stale OTP &amp; OA inbox threads ({@code AUTO_HIDE_STALE_OTP_OA})</li>
 * </ol>
 */
public final class ZaloProductivityFlowSuite {
    private static final String PREF_READING_PINS = "zaxor_reading_position_pins_json";
    private static final String PREF_CALL_MEMOS = "zaxor_in_call_memos_json";

    private static final Pattern FILE_HINT = Pattern.compile("(?i)\\.(pdf|docx?|xlsx?|pptx?|zip|rar)\\b");
    private static final Pattern LINK_HINT = Pattern.compile("(?i)https?://\\S+");
    private static final Pattern MONEY_HINT = Pattern.compile("(?i)(?:stk|chuy\u1ec3n kho\u1ea3n|vnd|\u0111\\b|\\d{1,3}(?:[.,]\\d{3})+)");
    private static final Pattern OTP_HINT = Pattern.compile("(?i)(?:m\u00e3\\s*otp|m\u00e3\\s*x\u00e1c\\s*nh\u1eadn|verification\\s*code|\\botp\\b)");

    public static final int DIGEST_NONE = 0;
    public static final int DIGEST_MENTION = 1;
    public static final int DIGEST_FILE = 2;
    public static final int DIGEST_LINK = 3;
    public static final int DIGEST_FINANCE = 4;

    private ZaloProductivityFlowSuite() { }

    // ==================== #6 Smart Group Digest ====================

    /** Classifies a group message into a high-priority digest bucket (mention / file / link / finance). */
    public static int classifyGroupMessage(String text, String myDisplayName) {
        if (text == null || text.trim().isEmpty()) return DIGEST_NONE;
        if (text.contains("@All") || text.contains("@all")) return DIGEST_MENTION;
        if (myDisplayName != null && !myDisplayName.trim().isEmpty()
                && text.toLowerCase(Locale.ROOT).contains("@" + myDisplayName.trim().toLowerCase(Locale.ROOT))) {
            return DIGEST_MENTION;
        }
        if (FILE_HINT.matcher(text).find()) return DIGEST_FILE;
        if (LINK_HINT.matcher(text).find()) return DIGEST_LINK;
        if (MONEY_HINT.matcher(text).find()) return DIGEST_FINANCE;
        return DIGEST_NONE;
    }

    // ==================== #10 4G/Battery Ultra-Saver ====================

    public static boolean isCellularUltraSaverEnabled(Context context) {
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.CELLULAR_ULTRA_SAVER, false);
    }

    /** True when Cellular Ultra-Saver is enabled and device is currently on cellular data (non-Wi-Fi). */
    public static boolean shouldThrottleForCellularSaver(Context context) {
        if (!isCellularUltraSaverEnabled(context)) return false;
        try {
            ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) return false;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                Network active = cm.getActiveNetwork();
                if (active == null) return false;
                NetworkCapabilities caps = cm.getNetworkCapabilities(active);
                if (caps == null) return false;
                return caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
                    && !caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI);
            }
        } catch (Throwable ignored) { }
        return false;
    }

    // ==================== #12 In-Call Quick Memo ====================

    public static void appendInCallMemo(Context context, String contactId, String memoText, long nowMs) {
        if (context == null || contactId == null || contactId.trim().isEmpty()) return;
        if (memoText == null || memoText.trim().isEmpty()) return;
        SharedPreferences sp = ZaxorPrefs.of(context);
        try {
            JSONObject root = new JSONObject(sp.getString(PREF_CALL_MEMOS, "{}"));
            String stamp = new SimpleDateFormat("HH:mm dd/MM", Locale.US).format(new Date(nowMs));
            String existing = root.optString(contactId.trim(), "");
            String entry = "[" + stamp + "] " + memoText.trim();
            String merged = existing.isEmpty() ? entry : (existing + "\n" + entry);
            root.put(contactId.trim(), merged);
            sp.edit().putString(PREF_CALL_MEMOS, root.toString()).apply();
        } catch (Throwable ignored) { }
    }

    public static String getInCallMemo(Context context, String contactId) {
        if (context == null || contactId == null || contactId.trim().isEmpty()) return "";
        try {
            JSONObject root = new JSONObject(ZaxorPrefs.of(context).getString(PREF_CALL_MEMOS, "{}"));
            return root.optString(contactId.trim(), "");
        } catch (Throwable ignored) {
            return "";
        }
    }

    // ==================== #15 Reading Position Pin ====================

    public static void saveReadingPin(Context context, String conversationId, String snippet, long messageTimestampMs) {
        if (context == null || conversationId == null || conversationId.trim().isEmpty()) return;
        SharedPreferences sp = ZaxorPrefs.of(context);
        try {
            JSONObject root = new JSONObject(sp.getString(PREF_READING_PINS, "{}"));
            JSONObject pin = new JSONObject();
            String safeSnippet = snippet == null ? "" : snippet.trim();
            if (safeSnippet.length() > 80) safeSnippet = safeSnippet.substring(0, 80);
            pin.put("snippet", safeSnippet);
            pin.put("ts", messageTimestampMs);
            root.put(conversationId.trim(), pin);
            sp.edit().putString(PREF_READING_PINS, root.toString()).apply();
        } catch (Throwable ignored) { }
    }

    public static String getReadingPinSnippet(Context context, String conversationId) {
        if (context == null || conversationId == null || conversationId.trim().isEmpty()) return null;
        try {
            JSONObject root = new JSONObject(ZaxorPrefs.of(context).getString(PREF_READING_PINS, "{}"));
            JSONObject pin = root.optJSONObject(conversationId.trim());
            return pin != null ? pin.optString("snippet", null) : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    // ==================== #20 Auto-Hide Stale OTP & OA ====================

    public static boolean isAutoHideStaleOtpEnabled(Context context) {
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.AUTO_HIDE_STALE_OTP_OA, false);
    }

    /** Returns true if a thread is an OTP or promo OA message older than {@code maxAgeDays}. */
    public static boolean isStaleOtpOrPromoThread(String lastMessage, boolean isOfficialAccount,
            long lastMessageTimeMs, long nowMs, int maxAgeDays) {
        if (lastMessageTimeMs <= 0L || nowMs <= lastMessageTimeMs) return false;
        long ageMs = nowMs - lastMessageTimeMs;
        long limitMs = Math.max(1, maxAgeDays) * 86_400_000L;
        if (ageMs < limitMs) return false;
        if (isOfficialAccount) return true;
        return lastMessage != null && OTP_HINT.matcher(lastMessage).find();
    }

    // ==================== Interactive Studio Sheet ====================

    public static void openStudio(Activity activity, boolean darkMode, boolean vi, Runnable onRefresh) {
        if (activity == null || activity.isFinishing()) return;
        SharedPreferences sp = ZaxorPrefs.of(activity);
        String[] items = {
            (sp.getBoolean(ZaxorPrefs.SMART_GROUP_DIGEST, false) ? "[B\u1eacT] " : "[T\u1eaeT] ")
                + (vi ? "L\u1ecdc nhanh tin quan tr\u1ecdng trong nh\u00f3m (@tag / File / Link / STK)" : "Smart Group Digest Filter"),
            (isCellularUltraSaverEnabled(activity) ? "[B\u1eacT] " : "[T\u1eaeT] ")
                + (vi ? "Si\u00eau ti\u1ebft ki\u1ec7m 4G/5G & Pin khi r\u1eddi Wi-Fi" : "4G/5G Cellular Ultra-Saver"),
            (sp.getBoolean(ZaxorPrefs.IN_CALL_QUICK_MEMO, false) ? "[B\u1eacT] " : "[T\u1eaeT] ")
                + (vi ? "Ghi ch\u00fa nhanh ngay trong m\u00e0n h\u00ecnh cu\u1ed9c g\u1ecdi" : "In-Call Quick Memo Pad"),
            (sp.getBoolean(ZaxorPrefs.READING_POSITION_PIN, false) ? "[B\u1eacT] " : "[T\u1eaeT] ")
                + (vi ? "\u0110\u00e1nh d\u1ea5u v\u1ecb tr\u00ed \u0111ang \u0111\u1ecdc d\u1edf trong nh\u00f3m d\u00e0i" : "Long-Thread Reading Position Pin"),
            (isAutoHideStaleOtpEnabled(activity) ? "[B\u1eacT] " : "[T\u1eaeT] ")
                + (vi ? "T\u1ef1 \u1ea9n tin r\u00e1c OTP & OA qu\u00e1 h\u1ea1n (> 7 ng\u00e0y)" : "Auto-Hide Stale OTP & OA (> 7 days)")
        };
        new AlertDialog.Builder(activity, app.zaxor.extension.zalo.ui.ZaloUi.dialogTheme(
                app.zaxor.extension.zalo.ui.ZaloUi.auroraPalette(activity, darkMode).dark))
            .setTitle(vi ? "Hi\u1ec7u Su\u1ea5t Nh\u00f3m, Cu\u1ed9c G\u1ecdi & Ti\u1ebft Ki\u1ec7m Pin" : "Group Flow, Call Memo & Saver Suite")
            .setItems(items, (dlg, which) -> {
                String[] keys = {
                    ZaxorPrefs.SMART_GROUP_DIGEST,
                    ZaxorPrefs.CELLULAR_ULTRA_SAVER,
                    ZaxorPrefs.IN_CALL_QUICK_MEMO,
                    ZaxorPrefs.READING_POSITION_PIN,
                    ZaxorPrefs.AUTO_HIDE_STALE_OTP_OA
                };
                String key = keys[which];
                sp.edit().putBoolean(key, !sp.getBoolean(key, false)).apply();
                Toast.makeText(activity, vi ? "\u0110\u00e3 c\u1eadp nh\u1eadt ti\u1ec7n \u00edch lu\u1ed3ng chat" : "Productivity tool updated", Toast.LENGTH_SHORT).show();
                if (onRefresh != null) onRefresh.run();
            })
            .setNegativeButton(vi ? "\u0110\u00f3ng" : "Close", null)
            .show();
    }
}
