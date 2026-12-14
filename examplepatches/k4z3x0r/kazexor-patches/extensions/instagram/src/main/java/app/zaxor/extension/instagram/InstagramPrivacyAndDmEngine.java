/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/instagram/src/main/java/app/zaxor/extension/instagram/InstagramPrivacyAndDmEngine.java
// Java / Android API 26+ / Clean-Room Privacy, Stealth, DM Macros, Bookmarks & Anti-Phishing Engine

package app.zaxor.extension.instagram;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import java.net.URI;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Clean-room runtime engine backing Instagram Wave 3 Privacy, Stealth & DM Power patches.
 */
public final class InstagramPrivacyAndDmEngine {

    private static final String PREFS_NAME = "kazexor_ig_privacy_dm_v3";
    private static final String[] SUSPICIOUS_SHORTENERS = {
        "bit.ly", "tinyurl.com", "t.co", "rb.gy", "is.gd", "cutt.ly",
        "shorturl.at", "ow.ly", "buff.ly", "rebrand.ly", "v.gd", "clck.ru"
    };

    private static final ConcurrentHashMap<String, Long> ONLINE_LEDGER = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, String> QUICK_MACROS = new ConcurrentHashMap<>();
    private static final Set<String> REPLIED_THREADS = Collections.newSetFromMap(new ConcurrentHashMap<>());
    private static final Set<String> HIDDEN_THREADS = Collections.newSetFromMap(new ConcurrentHashMap<>());
    private static final List<String> MESSAGE_BOOKMARKS = Collections.synchronizedList(new ArrayList<>());

    static {
        QUICK_MACROS.put("/hi", "Hey! Just saw your message, getting back to you now.");
        QUICK_MACROS.put("/brb", "In a quick meeting right now, will reply shortly!");
        QUICK_MACROS.put("/thanks", "Thank you so much, really appreciate it!");
    }

    private InstagramPrivacyAndDmEngine() {}

    /** Extended Tigon/REST request filter for Wave 3 privacy, stealth, history & tracker patches. */
    public static boolean shouldBlockExtendedPath(String lowerPath) {
        if (lowerPath == null || lowerPath.isEmpty()) return false;

        // Anonymous Live & Instants Shield (explicitly opt-in; never kills live video chunks)
        if (InstagramSettings.isFeatureActive(InstagramPatchFeature.ANONYMOUS_LIVE_INSTANTS)) {
            if ((lowerPath.contains("/live/") && (lowerPath.contains("/heartbeat_and_get_viewer_count")
                    || lowerPath.contains("/join")))
                    || lowerPath.contains("instants/seen")
                    || lowerPath.contains("direct_v2/visual_action_badge")) {
                return true;
            }
        }

        // Never interfere with actual Live broadcast media streams
        if (lowerPath.contains("/live/") || lowerPath.contains("broadcast/")) {
            return false;
        }

        // Stealth Active Status & Online Ledger
        if (InstagramSettings.isFeatureActive(InstagramPatchFeature.STEALTH_ACTIVE_STATUS)
                && (lowerPath.contains("presence/get_presence")
                || lowerPath.contains("presence/set_presence")
                || lowerPath.contains("direct_v2/get_presence")
                || lowerPath.contains("status/set_status"))) {
            return true;
        }

        // Watch & Feed History Blocker (Reels, Feed, Blend)
        if (InstagramSettings.isFeatureActive(InstagramPatchFeature.WATCH_FEED_HISTORY_BLOCKER)
                && (lowerPath.contains("clips/write_seen_state")
                || lowerPath.contains("feed/seen_state")
                || lowerPath.contains("blend/visit")
                || lowerPath.contains("reels/watch_history")
                || lowerPath.contains("clips/log_watch"))) {
            return true;
        }

        // Manual & Post-Reply Read Receipts
        if (InstagramSettings.isFeatureActive(InstagramPatchFeature.MANUAL_POST_REPLY_SEEN)
                && (lowerPath.contains("mark_seen")
                || (lowerPath.contains("direct_v2/threads/") && lowerPath.contains("/seen")))) {
            String threadId = extractThreadId(lowerPath);
            if (threadId == null || !REPLIED_THREADS.contains(threadId)) {
                return true;
            }
        }

        // In-Chat Ephemeral Media Preservation (blocks consume/seen ping on view-once)
        if (InstagramSettings.isFeatureActive(InstagramPatchFeature.RECALLED_DM_VIEWONCE_VAULT)
                && (lowerPath.contains("visual_item_seen") || lowerPath.contains("ephemeral_consume"))) {
            return true;
        }

        // Ghost Mode Accidental Action Lock
        if (InstagramSettings.isFeatureActive(InstagramPatchFeature.GHOST_MODE_ACTION_LOCK)
                && isAnyGhostModeArmed()
                && (lowerPath.contains("/like/")
                || lowerPath.contains("story_reply")
                || lowerPath.contains("media/configure"))) {
            return true;
        }

        // DM Anti-Phishing & Call Blocker (blocks incoming/outgoing IG VoIP signaling when active)
        if (InstagramSettings.isFeatureActive(InstagramPatchFeature.DM_ANTIPHISH_CALL_BLOCKER)
                && (lowerPath.contains("video_call/create") || lowerPath.contains("rtc/join_call"))) {
            return true;
        }

        // Auto Eco, Cache & Meta Tracker/Crash/Popup Blocker
        if (InstagramSettings.isFeatureActive(InstagramPatchFeature.AUTO_ECO_CACHE_PRO_HUD)
                && (lowerPath.contains("logging_client_events")
                || lowerPath.contains("crash_report")
                || lowerPath.contains("mobile_diagnostics")
                || lowerPath.contains("qp/batch_fetch")
                || lowerPath.contains("app_rating_prompt")
                || lowerPath.contains("build_expired"))) {
            return true;
        }

        return false;
    }

    public static boolean isAnyGhostModeArmed() {
        return InstagramSettings.isFeatureActive(InstagramPatchFeature.GHOST_STORY_VIEWER)
                || InstagramSettings.isFeatureActive(InstagramPatchFeature.GHOST_DM_READ_RECEIPT)
                || InstagramSettings.isFeatureActive(InstagramPatchFeature.ANONYMOUS_LIVE_INSTANTS);
    }

    public static String extractThreadId(String lowerPath) {
        if (lowerPath == null) return null;
        int idx = lowerPath.indexOf("direct_v2/threads/");
        if (idx < 0) return null;
        int start = idx + "direct_v2/threads/".length();
        int end = lowerPath.indexOf('/', start);
        if (end <= start) return null;
        return lowerPath.substring(start, end);
    }

    public static void markThreadReplied(String threadId) {
        if (threadId != null && !threadId.trim().isEmpty()) {
            REPLIED_THREADS.add(threadId.trim().toLowerCase(Locale.ROOT));
        }
    }

    public static boolean isThreadAllowedSeen(String threadId) {
        if (threadId == null) return false;
        return REPLIED_THREADS.contains(threadId.trim().toLowerCase(Locale.ROOT));
    }

    public static void recordOnlineObservation(String username, long epochMs) {
        if (username == null || username.trim().isEmpty()) return;
        ONLINE_LEDGER.put(username.trim().toLowerCase(Locale.ROOT), epochMs);
    }

    public static long getLastSeenTimestamp(String username) {
        if (username == null) return 0L;
        Long ts = ONLINE_LEDGER.get(username.trim().toLowerCase(Locale.ROOT));
        return ts != null ? ts : 0L;
    }

    public static void registerMacro(String trigger, String expansion) {
        if (trigger == null || expansion == null) return;
        String key = trigger.trim().toLowerCase(Locale.ROOT);
        if (!key.startsWith("/")) key = "/" + key;
        if (key.length() > 1 && !expansion.trim().isEmpty()) {
            QUICK_MACROS.put(key, expansion.trim());
        }
    }

    public static String expandMacros(String input) {
        if (input == null || input.isEmpty()) return input;
        if (!InstagramSettings.isFeatureActive(InstagramPatchFeature.DM_MACROS_AND_BOOKMARKS)) {
            return input;
        }
        String trimmed = input.trim();
        String direct = QUICK_MACROS.get(trimmed.toLowerCase(Locale.ROOT));
        if (direct != null) return direct;
        String out = input;
        for (Map.Entry<String, String> e : QUICK_MACROS.entrySet()) {
            if (out.contains(e.getKey())) {
                out = out.replace(e.getKey(), e.getValue());
            }
        }
        return out;
    }

    public static void bookmarkMessage(String label, String text) {
        if (text == null || text.trim().isEmpty()) return;
        String entry = (label != null && !label.trim().isEmpty() ? "[" + label.trim() + "] " : "") + text.trim();
        synchronized (MESSAGE_BOOKMARKS) {
            if (!MESSAGE_BOOKMARKS.contains(entry)) {
                MESSAGE_BOOKMARKS.add(0, entry);
                while (MESSAGE_BOOKMARKS.size() > 100) {
                    MESSAGE_BOOKMARKS.remove(MESSAGE_BOOKMARKS.size() - 1);
                }
            }
        }
    }

    public static List<String> getBookmarks() {
        synchronized (MESSAGE_BOOKMARKS) {
            return new ArrayList<>(MESSAGE_BOOKMARKS);
        }
    }

    public static void setThreadHidden(String threadKey, boolean hidden) {
        if (threadKey == null || threadKey.trim().isEmpty()) return;
        String norm = threadKey.trim().toLowerCase(Locale.ROOT);
        if (hidden) HIDDEN_THREADS.add(norm);
        else HIDDEN_THREADS.remove(norm);
    }

    public static boolean isThreadHidden(String threadKey) {
        return threadKey != null && HIDDEN_THREADS.contains(threadKey.trim().toLowerCase(Locale.ROOT));
    }

    /** Detects shortened, punycode, IP-literal, or lookalike phishing URLs in DMs. */
    public static boolean isSuspiciousDmLink(String rawUrl) {
        if (rawUrl == null || rawUrl.trim().isEmpty()) return false;
        try {
            URI uri = URI.create(rawUrl.trim());
            String host = uri.getHost();
            if (host == null || host.isEmpty()) return false;
            String lower = host.toLowerCase(Locale.ROOT);
            if (lower.startsWith("xn--") || lower.contains(".xn--")) return true;
            if (lower.matches("^\\d{1,3}(\\.\\d{1,3}){3}$")) return true;
            for (String s : SUSPICIOUS_SHORTENERS) {
                if (lower.equals(s) || lower.endsWith("." + s)) return true;
            }
            if ((lower.contains("instagr") || lower.contains("meta-verify") || lower.contains("ig-support"))
                    && !lower.equals("instagram.com")
                    && !lower.endsWith(".instagram.com")
                    && !lower.equals("instagr.am")) {
                return true;
            }
            return false;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static void openDmMacrosStudioDialog(final Activity activity, final boolean vi) {
        if (activity == null || activity.isFinishing()) return;
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = Math.round(16 * activity.getResources().getDisplayMetrics().density);
        box.setPadding(pad, pad, pad, pad);

        final EditText keyInput = new EditText(activity);
        keyInput.setHint(vi ? "Lệnh tắt (vd: /stk)" : "Trigger (e.g. /bank)");
        box.addView(keyInput);

        final EditText valInput = new EditText(activity);
        valInput.setHint(vi ? "Nội dung tự bung ra..." : "Expanded reply text...");
        box.addView(valInput);

        StringBuilder summary = new StringBuilder();
        for (Map.Entry<String, String> e : QUICK_MACROS.entrySet()) {
            summary.append(e.getKey()).append(" -> ").append(e.getValue()).append("\n");
        }
        new AlertDialog.Builder(activity)
                .setTitle(vi ? "DM Quick-Reply Macros (" + QUICK_MACROS.size() + ")" : "DM Quick-Reply Macros (" + QUICK_MACROS.size() + ")")
                .setMessage(summary.toString())
                .setView(box)
                .setPositiveButton(vi ? "Lưu Macro" : "Save Macro", (d, w) -> {
                    registerMacro(keyInput.getText().toString(), valInput.getText().toString());
                    Toast.makeText(activity, vi ? "Đã lưu macro offline" : "Saved offline macro", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(vi ? "Đóng" : "Close", null)
                .show();
    }

    public static void clearTestState() {
        ONLINE_LEDGER.clear();
        REPLIED_THREADS.clear();
        HIDDEN_THREADS.clear();
        MESSAGE_BOOKMARKS.clear();
        QUICK_MACROS.clear();
        QUICK_MACROS.put("/hi", "Hey! Just saw your message, getting back to you now.");
        QUICK_MACROS.put("/brb", "In a quick meeting right now, will reply shortly!");
        QUICK_MACROS.put("/thanks", "Thank you so much, really appreciate it!");
    }

    @SuppressWarnings("unused")
    private static SharedPreferences prefs(Context ctx) {
        Context c = ctx != null ? ctx.getApplicationContext() : InstagramSettings.getAppContext();
        return c != null ? c.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE) : null;
    }
}
