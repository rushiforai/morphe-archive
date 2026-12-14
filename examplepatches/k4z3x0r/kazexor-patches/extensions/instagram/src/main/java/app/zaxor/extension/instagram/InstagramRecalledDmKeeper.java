/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/instagram/src/main/java/app/zaxor/extension/instagram/InstagramRecalledDmKeeper.java
// Java / Android API 26+ / Clean-Room In-Chat Recalled DM Preservation & [Đã thu hồi • HH:mm] Badge Engine

package app.zaxor.extension.instagram;

import android.app.Activity;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Typeface;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.text.style.StyleSpan;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Clean-room in-chat Recalled DM Keeper for Instagram:
 * 1. Intercepts {@code SQLiteDatabase.delete(...)} inside {@code com.instagram.direct.*}
 *    so single-message unsend deletes preserve the local row and archive the exact recall timestamp.
 * 2. Decorates matching in-chat message bubbles with a Messenger-style inline badge:
 *    {@code 🗑 Đã thu hồi • HH:mm} (VI) / {@code 🗑 Recalled • HH:mm} (EN).
 */
@SuppressWarnings("unused")
public final class InstagramRecalledDmKeeper {

    private static final int BADGE_COLOR = 0xFFF43F5E; // Aurora Rose
    private static final String BADGE_MARKER_VI = "Đã thu hồi • ";
    private static final String BADGE_MARKER_EN = "Recalled • ";
    private static final ConcurrentHashMap<String, Long> RECALLED_TEXT_TIMESTAMPS = new ConcurrentHashMap<>();

    private InstagramRecalledDmKeeper() {}

    /**
     * Drop-in static replacement for {@code SQLiteDatabase.delete(String, String, String[])}
     * inside {@code com.instagram.direct.*} classes.
     */
    public static int guardedSqliteDelete(SQLiteDatabase db, String table, String whereClause, String[] whereArgs) {
        if (db == null) return 0;
        if (!InstagramSettings.isFeatureActive(InstagramPatchFeature.RECALLED_DM_VIEWONCE_VAULT)) {
            return db.delete(table, whereClause, whereArgs);
        }
        if (shouldPreserveSingleMessageDelete(table, whereClause)) {
            captureRowBeforeSuppress(db, table, whereClause, whereArgs);
            return 0; // Preserve message row in Instagram's local SQLite store
        }
        return db.delete(table, whereClause, whereArgs);
    }

    /** Pure deterministic classifier: true only for single-message unsend deletes (never blocks full-thread/logout clears). */
    public static boolean shouldPreserveSingleMessageDelete(String table, String whereClause) {
        if (table == null || whereClause == null) return false;
        String t = table.toLowerCase(Locale.ROOT);
        String w = whereClause.toLowerCase(Locale.ROOT);
        if (!t.contains("message")) return false;
        return w.contains("message_id") || w.contains("item_id") || w.contains("client_context");
    }

    private static void captureRowBeforeSuppress(SQLiteDatabase db, String table, String whereClause, String[] whereArgs) {
        Cursor c = null;
        try {
            c = db.query(table, null, whereClause, whereArgs, null, null, null, "1");
            if (c != null && c.moveToFirst()) {
                String extractedText = null;
                String extractedSender = "DM";
                int cols = c.getColumnCount();
                for (int i = 0; i < cols; i++) {
                    String colName = c.getColumnName(i);
                    if (colName == null) continue;
                    String lowerCol = colName.toLowerCase(Locale.ROOT);
                    if (c.getType(i) == Cursor.FIELD_TYPE_STRING) {
                        String val = c.getString(i);
                        if (val == null || val.trim().isEmpty()) continue;
                        if (lowerCol.contains("text") || lowerCol.contains("body") || lowerCol.contains("message")) {
                            if (extractedText == null || val.length() < 500) {
                                extractedText = val.trim();
                            }
                        } else if (lowerCol.contains("sender") || lowerCol.contains("user_id")) {
                            extractedSender = val.trim();
                        }
                    }
                }
                if (extractedText != null && !extractedText.isEmpty()) {
                    long now = System.currentTimeMillis();
                    markMessageRecalled(extractedText, now);
                    InstagramPowerSuite.archiveRecalledDm(InstagramSettings.getAppContext(), extractedSender, extractedText, false);
                }
            }
        } catch (Throwable ignored) {
        } finally {
            if (c != null) {
                try {
                    c.close();
                } catch (Throwable ignored) {
                }
            }
        }
    }

    public static void markMessageRecalled(String messageText, long recalledAtMs) {
        if (messageText == null || messageText.trim().isEmpty()) return;
        RECALLED_TEXT_TIMESTAMPS.put(messageText.trim(), recalledAtMs > 0L ? recalledAtMs : System.currentTimeMillis());
    }

    public static long getRecalledTimestamp(String messageText) {
        if (messageText == null) return 0L;
        Long ts = RECALLED_TEXT_TIMESTAMPS.get(messageText.trim());
        return ts != null ? ts : 0L;
    }

    /** Formats Messenger-style recall badge text with exact HH:mm timestamp. */
    public static String formatRecallBadge(long recalledAtMs, boolean vi) {
        SimpleDateFormat fmt = new SimpleDateFormat("HH:mm", Locale.getDefault());
        String timeStr = fmt.format(new Date(recalledAtMs > 0L ? recalledAtMs : System.currentTimeMillis()));
        return (vi ? "🗑 " + BADGE_MARKER_VI : "🗑 " + BADGE_MARKER_EN) + timeStr;
    }

    /** Scans visible DM chat TextViews and appends the inline [Đã thu hồi • HH:mm] badge to recalled messages. */
    public static void decorateRecalledBubbles(Activity activity) {
        if (activity == null || activity instanceof InstagramSettingsActivity) return;
        if (RECALLED_TEXT_TIMESTAMPS.isEmpty()) return;
        if (!InstagramSettings.isFeatureActive(InstagramPatchFeature.RECALLED_DM_VIEWONCE_VAULT)) return;
        Window w = activity.getWindow();
        if (w == null || !(w.getDecorView() instanceof ViewGroup)) return;
        walkAndDecorate((ViewGroup) w.getDecorView(), InstagramSettings.isVietnamese(), 0);
    }

    private static void walkAndDecorate(ViewGroup group, boolean vi, int depth) {
        if (group == null || depth > 14) return;
        int n = Math.min(group.getChildCount(), 48);
        for (int i = 0; i < n; i++) {
            View child = group.getChildAt(i);
            if (child == null || child.getVisibility() != View.VISIBLE) continue;
            if (child instanceof TextView) {
                TextView tv = (TextView) child;
                CharSequence raw = tv.getText();
                if (raw != null && raw.length() > 0) {
                    String s = raw.toString();
                    if (!s.contains(BADGE_MARKER_VI) && !s.contains(BADGE_MARKER_EN)) {
                        long ts = getRecalledTimestamp(s);
                        if (ts > 0L) {
                            String badge = formatRecallBadge(ts, vi);
                            SpannableStringBuilder sb = new SpannableStringBuilder(raw);
                            sb.append("\n");
                            int start = sb.length();
                            sb.append(badge);
                            int end = sb.length();
                            sb.setSpan(new ForegroundColorSpan(BADGE_COLOR), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                            sb.setSpan(new StyleSpan(Typeface.BOLD), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                            sb.setSpan(new RelativeSizeSpan(0.82f), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                            tv.setText(sb);
                        }
                    }
                }
            } else if (child instanceof ViewGroup) {
                walkAndDecorate((ViewGroup) child, vi, depth + 1);
            }
        }
    }

    public static void clearTestState() {
        RECALLED_TEXT_TIMESTAMPS.clear();
    }
}
