/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.chat;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Device-local scheduled message queue &amp; birthday/reminder auto-dispatch store.
 * Stores entries in {@link ZaxorPrefs#SCHEDULED_MESSAGES_JSON} with deterministic
 * due-time evaluation and repeat advancement ({@code ONCE}, {@code DAILY}, {@code YEARLY}).
 */
public final class ZaloScheduledMessages {
    private static final String TAG = "ZaloScheduledMessages";

    public static final String REPEAT_ONCE = "ONCE";
    public static final String REPEAT_DAILY = "DAILY";
    public static final String REPEAT_YEARLY = "YEARLY";

    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_SENT = "SENT";
    public static final String STATUS_CANCELLED = "CANCELLED";

    private static final long DAY_MS = 86_400_000L;

    private ZaloScheduledMessages() { }

    public static final class Entry {
        public final String id;
        public final String threadId;
        public final String threadName;
        public final String message;
        public final long triggerEpochMs;
        public final String repeatMode;
        public final String status;

        public Entry(String id, String threadId, String threadName, String message,
                     long triggerEpochMs, String repeatMode, String status) {
            this.id = id == null ? "" : id;
            this.threadId = threadId == null ? "" : threadId;
            this.threadName = threadName == null ? "" : threadName;
            this.message = message == null ? "" : message;
            this.triggerEpochMs = triggerEpochMs;
            this.repeatMode = normalizeRepeat(repeatMode);
            this.status = status == null ? STATUS_PENDING : status;
        }

        public JSONObject toJson() throws JSONException {
            JSONObject obj = new JSONObject();
            obj.put("id", id);
            obj.put("threadId", threadId);
            obj.put("threadName", threadName);
            obj.put("message", message);
            obj.put("triggerEpochMs", triggerEpochMs);
            obj.put("repeatMode", repeatMode);
            obj.put("status", status);
            return obj;
        }

        public static Entry fromJson(JSONObject obj) {
            return new Entry(
                obj.optString("id", ""),
                obj.optString("threadId", ""),
                obj.optString("threadName", ""),
                obj.optString("message", ""),
                obj.optLong("triggerEpochMs", 0L),
                obj.optString("repeatMode", REPEAT_ONCE),
                obj.optString("status", STATUS_PENDING)
            );
        }
    }

    public static String normalizeRepeat(String repeatMode) {
        if (REPEAT_DAILY.equalsIgnoreCase(repeatMode)) return REPEAT_DAILY;
        if (REPEAT_YEARLY.equalsIgnoreCase(repeatMode)) return REPEAT_YEARLY;
        return REPEAT_ONCE;
    }

    public static List<Entry> parseQueue(String rawJson) {
        List<Entry> out = new ArrayList<>();
        if (rawJson == null || rawJson.trim().isEmpty()) return out;
        try {
            JSONArray arr = new JSONArray(rawJson);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.optJSONObject(i);
                if (obj != null) {
                    out.add(Entry.fromJson(obj));
                }
            }
        } catch (JSONException failure) {
            ZaxorLog.swallowedOnce(Patch.SCHEDULED_MESSAGES, TAG, "parseQueue failed", failure);
        }
        return out;
    }

    public static String serializeQueue(List<Entry> entries) {
        StringBuilder sb = new StringBuilder("[");
        if (entries != null) {
            boolean first = true;
            for (Entry e : entries) {
                if (e == null) continue;
                if (!first) sb.append(',');
                first = false;
                sb.append("{\"id\":\"").append(escapeJson(e.id)).append('"')
                    .append(",\"threadId\":\"").append(escapeJson(e.threadId)).append('"')
                    .append(",\"threadName\":\"").append(escapeJson(e.threadName)).append('"')
                    .append(",\"message\":\"").append(escapeJson(e.message)).append('"')
                    .append(",\"triggerEpochMs\":").append(e.triggerEpochMs)
                    .append(",\"repeatMode\":\"").append(escapeJson(e.repeatMode)).append('"')
                    .append(",\"status\":\"").append(escapeJson(e.status)).append("\"}");
            }
        }
        return sb.append(']').toString();
    }

    private static String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r");
    }

    public static List<Entry> dueEntries(List<Entry> entries, long nowEpochMs) {
        List<Entry> due = new ArrayList<>();
        if (entries == null) return due;
        for (Entry e : entries) {
            if (STATUS_PENDING.equals(e.status) && e.triggerEpochMs > 0L && e.triggerEpochMs <= nowEpochMs) {
                due.add(e);
            }
        }
        return due;
    }

    public static String scheduleInJson(String rawJson, String id, String threadId, String threadName,
                                        String message, long triggerEpochMs, String repeatMode) {
        if (message == null || message.trim().isEmpty() || triggerEpochMs <= 0L) {
            return rawJson == null ? "[]" : rawJson;
        }
        List<Entry> entries = parseQueue(rawJson);
        String safeId = (id == null || id.isEmpty())
            ? ("sched_" + triggerEpochMs + "_" + entries.size())
            : id;
        entries.add(new Entry(safeId, threadId, threadName, message.trim(), triggerEpochMs, repeatMode, STATUS_PENDING));
        return serializeQueue(entries);
    }

    public static List<Entry> dueEntries(String rawJson, long nowEpochMs) {
        List<Entry> due = new ArrayList<>();
        for (Entry e : parseQueue(rawJson)) {
            if (STATUS_PENDING.equals(e.status) && e.triggerEpochMs > 0L && e.triggerEpochMs <= nowEpochMs) {
                due.add(e);
            }
        }
        return due;
    }

    public static String markDispatchedInJson(String rawJson, String id, long nowEpochMs) {
        if (id == null || id.isEmpty()) return rawJson == null ? "[]" : rawJson;
        List<Entry> updated = new ArrayList<>();
        for (Entry e : parseQueue(rawJson)) {
            if (!id.equals(e.id)) {
                updated.add(e);
                continue;
            }
            if (REPEAT_DAILY.equals(e.repeatMode)) {
                long next = e.triggerEpochMs + DAY_MS;
                while (next <= nowEpochMs) next += DAY_MS;
                updated.add(new Entry(e.id, e.threadId, e.threadName, e.message, next, e.repeatMode, STATUS_PENDING));
            } else if (REPEAT_YEARLY.equals(e.repeatMode)) {
                Calendar cal = Calendar.getInstance();
                cal.setTimeInMillis(e.triggerEpochMs);
                do {
                    cal.add(Calendar.YEAR, 1);
                } while (cal.getTimeInMillis() <= nowEpochMs);
                updated.add(new Entry(e.id, e.threadId, e.threadName, e.message, cal.getTimeInMillis(), e.repeatMode, STATUS_PENDING));
            } else {
                updated.add(new Entry(e.id, e.threadId, e.threadName, e.message, e.triggerEpochMs, e.repeatMode, STATUS_SENT));
            }
        }
        return serializeQueue(updated);
    }

    public static String cancelInJson(String rawJson, String id) {
        if (id == null || id.isEmpty()) return rawJson == null ? "[]" : rawJson;
        List<Entry> updated = new ArrayList<>();
        for (Entry e : parseQueue(rawJson)) {
            if (id.equals(e.id)) {
                updated.add(new Entry(e.id, e.threadId, e.threadName, e.message, e.triggerEpochMs, e.repeatMode, STATUS_CANCELLED));
            } else {
                updated.add(e);
            }
        }
        return serializeQueue(updated);
    }

    public static boolean isEnabled(Context context) {
        return context != null
            && !ZaxorPrefs.isMasterPaused(context)
            && ZaxorPrefs.bool(context, ZaxorPrefs.SCHEDULED_MESSAGES_ENABLED, false);
    }

    public static int pendingCount(Context context) {
        if (context == null) return 0;
        String raw = ZaxorPrefs.of(context).getString(ZaxorPrefs.SCHEDULED_MESSAGES_JSON, "[]");
        int count = 0;
        for (Entry e : parseQueue(raw)) {
            if (STATUS_PENDING.equals(e.status)) count++;
        }
        return count;
    }

    public static void openStudioDialog(Activity activity, boolean darkMode) {
        if (activity == null) return;
        boolean vi = Locale.getDefault().getLanguage().startsWith("vi");
        ScrollView scroll = new ScrollView(activity);
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = Math.round(16f * activity.getResources().getDisplayMetrics().density);
        box.setPadding(pad, pad, pad, pad);
        scroll.addView(box);

        EditText targetInput = new EditText(activity);
        targetInput.setHint(vi ? "Tên / UID người nhận" : "Recipient name or UID");
        box.addView(targetInput);

        EditText msgInput = new EditText(activity);
        msgInput.setHint(vi ? "Nội dung tin nhắn hẹn giờ" : "Scheduled message text");
        box.addView(msgInput);

        EditText minsInput = new EditText(activity);
        minsInput.setHint(vi ? "Gửi sau (phút, mặc định 30)" : "Delay in minutes (default 30)");
        box.addView(minsInput);

        String raw = ZaxorPrefs.of(activity).getString(ZaxorPrefs.SCHEDULED_MESSAGES_JSON, "[]");
        List<Entry> entries = parseQueue(raw);
        TextView listTv = new TextView(activity);
        StringBuilder sb = new StringBuilder();
        sb.append(vi ? "\nHàng đợi hiện tại (" : "\nCurrent queue (").append(entries.size()).append("):\n");
        for (Entry e : entries) {
            sb.append("• [").append(e.status).append("] ").append(e.threadName).append(": ").append(e.message).append("\n");
        }
        listTv.setText(sb.toString());
        box.addView(listTv);

        new AlertDialog.Builder(activity)
            .setTitle(vi ? "Hẹn Giờ Gửi Tin Nhắn" : "Scheduled Message Queue")
            .setView(scroll)
            .setPositiveButton(vi ? "Thêm vào hàng đợi" : "Queue Message", (d, w) -> {
                String msg = msgInput.getText().toString().trim();
                if (msg.isEmpty()) return;
                String target = targetInput.getText().toString().trim();
                int mins = 30;
                try {
                    String mStr = minsInput.getText().toString().trim();
                    if (!mStr.isEmpty()) mins = Math.max(1, Integer.parseInt(mStr));
                } catch (NumberFormatException ignored) { }
                long triggerAt = System.currentTimeMillis() + mins * 60_000L;
                String cur = ZaxorPrefs.of(activity).getString(ZaxorPrefs.SCHEDULED_MESSAGES_JSON, "[]");
                String next = scheduleInJson(cur, null, target, target.isEmpty() ? "Default" : target, msg, triggerAt, REPEAT_ONCE);
                ZaxorPrefs.of(activity).edit().putString(ZaxorPrefs.SCHEDULED_MESSAGES_JSON, next).apply();
                Toast.makeText(activity, vi ? "Đã thêm tin nhắn hẹn giờ" : "Message scheduled", Toast.LENGTH_SHORT).show();
            })
            .setNegativeButton(vi ? "Đóng" : "Close", null)
            .show();
    }
}
