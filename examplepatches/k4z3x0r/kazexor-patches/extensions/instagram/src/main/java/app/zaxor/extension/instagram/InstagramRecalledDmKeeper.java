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
import android.os.SystemClock;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.text.style.StyleSpan;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.WeakHashMap;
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
    private static final WeakHashMap<Activity, ViewTreeObserver.OnGlobalLayoutListener> LIVE_WATCHERS = new WeakHashMap<>();
    private static final Set<String> LAST_VISIBLE_DM_TEXTS = new LinkedHashSet<>();
    private static final long LIVE_SCAN_THROTTLE_MS = 500L;
    private static volatile long lastLiveScanMs = 0L;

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
        boolean dmTable = t.contains("message") || t.contains("direct") || t.contains("msys") || t.contains("item");
        if (!dmTable) return false;
        return w.contains("message_id")
                || w.contains("item_id")
                || w.contains("client_context")
                || w.contains("offline_threading_id")
                || w.contains("msg_id")
                || w.contains("mid =");
    }

    /** True if a DM chat TextView looks like Instagram's unsend/recalled placeholder notice. */
    public static boolean isUnsendPlaceholder(String text) {
        if (text == null) return false;
        String lower = text.trim().toLowerCase(Locale.ROOT);
        if (lower.isEmpty() || lower.length() > 140) return false;
        return lower.contains("unsent a message")
                || lower.contains("message unsent")
                || lower.contains("you unsent")
                || lower.contains("this message was unsent")
                || lower.contains("đã thu hồi")
                || lower.contains("thu hồi tin nhắn")
                || lower.contains("bạn đã thu hồi");
    }

    /**
     * Attaches a throttled (500ms) live DM bubble watcher so recalled messages on Armadillo/MSYS
     * (native C++ SQLite) are captured into the Recalled DM Vault and annotated inline (#205).
     */
    public static void attachLiveDmWatcher(Activity activity) {
        if (activity == null || activity instanceof InstagramSettingsActivity) return;
        Window w = activity.getWindow();
        if (w == null) return;
        View decor = w.getDecorView();
        if (decor == null) return;
        synchronized (LIVE_WATCHERS) {
            if (LIVE_WATCHERS.containsKey(activity)) return;
            final WeakReference<Activity> actRef = new WeakReference<>(activity);
            ViewTreeObserver.OnGlobalLayoutListener listener = () -> {
                long now = SystemClock.uptimeMillis();
                if (now - lastLiveScanMs < LIVE_SCAN_THROTTLE_MS) return;
                Activity a = actRef.get();
                if (a == null || a.isFinishing() || a.isDestroyed()) return;
                if (!InstagramSettings.isFeatureActive(InstagramPatchFeature.RECALLED_DM_VIEWONCE_VAULT)) return;
                lastLiveScanMs = now;
                scanLiveDmScreen(a);
            };
            try {
                ViewTreeObserver vto = decor.getViewTreeObserver();
                if (vto != null && vto.isAlive()) {
                    vto.addOnGlobalLayoutListener(listener);
                    LIVE_WATCHERS.put(activity, listener);
                }
            } catch (Throwable ignored) {
            }
        }
    }

    private static void scanLiveDmScreen(Activity activity) {
        try {
            Window w = activity.getWindow();
            if (w == null || !(w.getDecorView() instanceof ViewGroup)) return;
            List<TextView> textViews = new ArrayList<>();
            collectVisibleTextViews((ViewGroup) w.getDecorView(), textViews, 0);
            if (textViews.isEmpty()) return;

            Set<String> currentBubbles = new LinkedHashSet<>();
            List<TextView> unsendNotices = new ArrayList<>();
            for (TextView tv : textViews) {
                CharSequence cs = tv.getText();
                if (cs == null) continue;
                String s = cs.toString().trim();
                if (s.length() < 2 || s.length() > 600) continue;
                if (s.contains(BADGE_MARKER_VI) || s.contains(BADGE_MARKER_EN)) continue;
                if (isUnsendPlaceholder(s)) {
                    unsendNotices.add(tv);
                } else {
                    currentBubbles.add(s);
                }
            }

            // Detect bubbles that vanished while an unsend notice appeared in the same chat view
            if (!unsendNotices.isEmpty() && !LAST_VISIBLE_DM_TEXTS.isEmpty()) {
                List<String> vanished = new ArrayList<>();
                synchronized (LAST_VISIBLE_DM_TEXTS) {
                    for (String prev : LAST_VISIBLE_DM_TEXTS) {
                        if (!currentBubbles.contains(prev) && !RECALLED_TEXT_TIMESTAMPS.containsKey(prev)) {
                            vanished.add(prev);
                        }
                    }
                }
                long now = System.currentTimeMillis();
                boolean vi = InstagramSettings.isVietnamese();
                for (int i = 0; i < vanished.size() && i < 3; i++) {
                    String recovered = vanished.get(i);
                    markMessageRecalled(recovered, now);
                    InstagramPowerSuite.archiveRecalledDm(activity.getApplicationContext(), "DM", recovered, false);
                    if (i < unsendNotices.size()) {
                        TextView noticeTv = unsendNotices.get(i);
                        String badge = formatRecallBadge(now, vi);
                        SpannableStringBuilder sb = new SpannableStringBuilder(recovered);
                        sb.append("\n");
                        int start = sb.length();
                        sb.append(badge);
                        int end = sb.length();
                        sb.setSpan(new ForegroundColorSpan(BADGE_COLOR), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                        sb.setSpan(new StyleSpan(Typeface.BOLD), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                        sb.setSpan(new RelativeSizeSpan(0.82f), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                        noticeTv.setText(sb);
                    }
                }
            }

            synchronized (LAST_VISIBLE_DM_TEXTS) {
                if (currentBubbles.size() >= 2) {
                    LAST_VISIBLE_DM_TEXTS.clear();
                    int added = 0;
                    for (String b : currentBubbles) {
                        LAST_VISIBLE_DM_TEXTS.add(b);
                        if (++added >= 40) break;
                    }
                }
            }

            if (!RECALLED_TEXT_TIMESTAMPS.isEmpty()) {
                decorateRecalledBubbles(activity);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void collectVisibleTextViews(ViewGroup group, List<TextView> out, int depth) {
        if (group == null || depth > 18 || out.size() >= 120) return;
        int n = Math.min(group.getChildCount(), 48);
        for (int i = 0; i < n; i++) {
            View child = group.getChildAt(i);
            if (child == null || child.getVisibility() != View.VISIBLE) continue;
            if (child instanceof TextView) {
                out.add((TextView) child);
            } else if (child instanceof ViewGroup) {
                collectVisibleTextViews((ViewGroup) child, out, depth + 1);
            }
        }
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
        synchronized (LAST_VISIBLE_DM_TEXTS) {
            LAST_VISIBLE_DM_TEXTS.clear();
        }
    }
}
