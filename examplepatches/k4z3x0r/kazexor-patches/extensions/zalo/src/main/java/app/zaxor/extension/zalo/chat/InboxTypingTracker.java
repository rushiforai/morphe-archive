/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.chat;

import android.content.Context;
import android.os.SystemClock;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import app.zaxor.aurora.AuroraI18n;
import app.zaxor.extension.zalo.buglog.Hits;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;

/**
 * Tracks incoming typing events with a 12-second TTL and decorates matching
 * conversation rows in Zalo's inbox list with a live typing indicator.
 */
public final class InboxTypingTracker {
    private static final String TAG = "InboxTypingTracker";
    static final long TYPING_TTL_MS = 12_000L;
    private static final int TYPING_ACCENT_COLOR = 0xFF0084FF;

    static final class TypingEntry {
        final String senderName;
        final long expiresAtUptimeMs;

        TypingEntry(String senderName, long expiresAtUptimeMs) {
            this.senderName = senderName == null ? "" : senderName.trim();
            this.expiresAtUptimeMs = expiresAtUptimeMs;
        }
    }

    private static final ConcurrentHashMap<String, TypingEntry> ACTIVE = new ConcurrentHashMap<>();

    private InboxTypingTracker() {}

    public static void recordTyping(String conversationId, String senderName) {
        recordTypingAt(conversationId, senderName, SystemClock.uptimeMillis());
    }

    static void recordTypingAt(String conversationId, String senderName, long nowUptimeMs) {
        if (conversationId == null) return;
        String id = conversationId.trim();
        if (id.isEmpty()) return;
        ACTIVE.put(id, new TypingEntry(senderName, nowUptimeMs + TYPING_TTL_MS));
        if (ACTIVE.size() > 64) {
            pruneExpired(nowUptimeMs);
        }
    }

    public static void clearTyping(String conversationId) {
        if (conversationId == null) return;
        ACTIVE.remove(conversationId.trim());
    }

    static void clearAllForTest() {
        ACTIVE.clear();
    }

    private static void pruneExpired(long nowUptimeMs) {
        for (Map.Entry<String, TypingEntry> e : ACTIVE.entrySet()) {
            if (e.getValue().expiresAtUptimeMs <= nowUptimeMs) {
                ACTIVE.remove(e.getKey(), e.getValue());
            }
        }
    }

    /**
     * Called from Zalo's incoming typing dispatcher with the event object.
     * Extracts the first non-empty conversation/user id string field safely.
     */
    public static void onIncomingTypingObject(Object eventObj) {
        if (eventObj == null) return;
        try {
            Context ctx = ZaxorPrefs.appContext();
            if (ctx == null || !ZaxorPrefs.bool(ctx, ZaxorPrefs.INBOX_TYPING_INDICATOR, true)) {
                return;
            }
            String convId = extractFirstIdField(eventObj);
            if (convId != null && !convId.isEmpty()) {
                recordTyping(convId, "");
                Hits.inboxTypingIndicator();
            }
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.INBOX_TYPING_INDICATOR, TAG, "onIncomingTypingObject failed", failure);
        }
    }

    /**
     * Formats a colored typing indicator string if {@code conversationId} is actively typing.
     * Returns {@code null} when not typing or disabled.
     */
    public static CharSequence formatTypingIfActive(String conversationId) {
        return formatTypingIfActiveAt(conversationId, SystemClock.uptimeMillis());
    }

    static CharSequence formatTypingIfActiveAt(String conversationId, long nowUptimeMs) {
        if (conversationId == null) return null;
        String id = conversationId.trim();
        if (id.isEmpty()) return null;
        TypingEntry entry = ACTIVE.get(id);
        if (entry == null) return null;
        if (entry.expiresAtUptimeMs <= nowUptimeMs) {
            ACTIVE.remove(id, entry);
            return null;
        }
        String label = entry.senderName.isEmpty()
            ? AuroraI18n.localize("Typing...", "Đang nhập...")
            : AuroraI18n.localize(entry.senderName + " is typing...", entry.senderName + " đang nhập...");
        SpannableString span = new SpannableString(label);
        span.setSpan(new ForegroundColorSpan(TYPING_ACCENT_COLOR), 0, label.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return span;
    }

    // Row binding is main-thread only, and the two hook calls are adjacent.
    private static CharSequence stashedPreview;

    /** Hook invoked from {@code NormalMsgModuleView} before the preview setter; pairs with the next method. */
    public static void stashPreview(CharSequence originalPreview) {
        stashedPreview = originalPreview;
    }

    public static CharSequence interceptStashedPreview(String conversationId) {
        CharSequence originalPreview = stashedPreview;
        stashedPreview = null;
        return interceptPreview(conversationId, originalPreview);
    }

    public static CharSequence interceptPreview(String conversationId, CharSequence originalPreview) {
        try {
            Context ctx = ZaxorPrefs.appContext();
            if (ctx == null || !ZaxorPrefs.bool(ctx, ZaxorPrefs.INBOX_TYPING_INDICATOR, true)) {
                return originalPreview;
            }
            CharSequence typing = formatTypingIfActive(conversationId);
            if (typing != null) {
                Hits.inboxTypingIndicator();
                return typing;
            }
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.INBOX_TYPING_INDICATOR, TAG, "interceptPreview failed", failure);
        }
        return originalPreview;
    }

    private static String extractFirstIdField(Object obj) {
        Class<?> cls = obj.getClass();
        while (cls != null && cls != Object.class) {
            for (Field f : cls.getDeclaredFields()) {
                if (f.getType() == String.class) {
                    try {
                        f.setAccessible(true);
                        Object v = f.get(obj);
                        if (v instanceof String) {
                            String s = ((String) v).trim();
                            if (!s.isEmpty() && s.length() <= 64 && isLikelyId(s)) {
                                return s;
                            }
                        }
                    } catch (Throwable ignored) {
                        // Continue scanning fields.
                    }
                }
            }
            cls = cls.getSuperclass();
        }
        return null;
    }

    private static boolean isLikelyId(String s) {
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (!Character.isLetterOrDigit(c) && c != '_' && c != '-') {
                return false;
            }
        }
        return true;
    }
}
