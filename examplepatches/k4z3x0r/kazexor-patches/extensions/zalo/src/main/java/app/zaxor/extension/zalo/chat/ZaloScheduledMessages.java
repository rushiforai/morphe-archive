/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.chat;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;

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
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c < 32) out.append(String.format(java.util.Locale.ROOT, "\\u%04x", (int) c));
            else {
                if (c == '\\' || c == '"') out.append('\\');
                out.append(c);
            }
        }
        return out.toString();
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
                long next = nextTrigger(e, nowEpochMs);
                updated.add(new Entry(e.id, e.threadId, e.threadName, e.message, next, e.repeatMode, STATUS_PENDING));
            } else if (REPEAT_YEARLY.equals(e.repeatMode)) {
                updated.add(new Entry(e.id, e.threadId, e.threadName, e.message, nextTrigger(e, nowEpochMs), e.repeatMode, STATUS_PENDING));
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


    public static long nextTrigger(Entry entry, long now) {
        if (REPEAT_ONCE.equals(entry.repeatMode) || entry.triggerEpochMs <= 0) return 0;
        Calendar original = Calendar.getInstance();
        original.setTimeInMillis(entry.triggerEpochMs);
        if (entry.triggerEpochMs > now) return entry.triggerEpochMs;
        Calendar next = Calendar.getInstance();
        next.setTimeInMillis(now);
        boolean yearly = REPEAT_YEARLY.equals(entry.repeatMode);
        if (yearly) {
            next.set(Calendar.DAY_OF_MONTH, 1);
            next.set(Calendar.MONTH, original.get(Calendar.MONTH));
            next.set(Calendar.DAY_OF_MONTH, Math.min(original.get(Calendar.DAY_OF_MONTH), next.getActualMaximum(Calendar.DAY_OF_MONTH)));
        }
        next.set(Calendar.HOUR_OF_DAY, original.get(Calendar.HOUR_OF_DAY));
        next.set(Calendar.MINUTE, original.get(Calendar.MINUTE));
        next.set(Calendar.SECOND, original.get(Calendar.SECOND));
        next.set(Calendar.MILLISECOND, original.get(Calendar.MILLISECOND));
        if (next.getTimeInMillis() <= now) next.add(yearly ? Calendar.YEAR : Calendar.DAY_OF_MONTH, 1);
        return next.getTimeInMillis() > now ? next.getTimeInMillis() : 0;
    }
}
