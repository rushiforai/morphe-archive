/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketScheduleStore.java
// Java / Android API 26+ / Scheduled Locket Queue storage, SAF private photo copier & AlarmManager scheduler

package app.zaxor.extension.locket;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * Persistent queue of scheduled Lockets ("Hẹn giờ đăng Locket") backed by app-private
 * {@code filesDir/zaxor_scheduled/} + SharedPreferences JSON index and API 26–35 safe
 * {@link AlarmManager#setAndAllowWhileIdle} alarms (zero {@code SCHEDULE_EXACT_ALARM} crash).
 */
@SuppressWarnings("unused")
public final class LocketScheduleStore {

    public static final String PREF_SCHEDULE_JSON = "lp_scheduled_lockets_json";
    public static final String ACTION_SCHEDULE_FIRE = "app.zaxor.extension.locket.ACTION_SCHEDULE_FIRE";
    public static final String ACTION_LAUNCH_SCHEDULED = "app.zaxor.extension.locket.ACTION_LAUNCH_SCHEDULED";
    public static final String EXTRA_SCHEDULE_ID = "zaxor_schedule_id";
    private static final String DIR_NAME = "zaxor_scheduled";
    private static final int MAX_ITEMS = 24;
    private static final int ALARM_REQ_BASE = 41_900;
    private static final long DAY_MS = 24L * 60L * 60L * 1000L;

    public static final class ScheduledItem {
        public final String id;
        public final String caption;
        public final String note;
        public final String photoPath;
        public final long triggerAtMs;
        public final boolean repeatDaily;
        public final boolean fired;

        public ScheduledItem(String id, String caption, String note, String photoPath,
                             long triggerAtMs, boolean repeatDaily, boolean fired) {
            this.id = id != null ? id : "";
            this.caption = caption != null ? caption : "";
            this.note = note != null ? note : "";
            this.photoPath = photoPath != null ? photoPath : "";
            this.triggerAtMs = triggerAtMs;
            this.repeatDaily = repeatDaily;
            this.fired = fired;
        }
    }

    private LocketScheduleStore() {
    }

    public static boolean isFeatureActive() {
        return !LocketPatchesSettings.isPaused()
                && LocketPatchesSettings.isApplied(LocketPatchFeature.SCHEDULED_LOCKET_QUEUE)
                && LocketPatchesSettings.isActive(LocketPatchFeature.SCHEDULED_LOCKET_QUEUE);
    }

    /** Strict canonical containment inside {@code filesDir/zaxor_scheduled/}. */
    public static boolean isInsideScheduleDir(Context context, File candidate) {
        if (context == null || candidate == null) {
            return false;
        }
        try {
            File baseDir = new File(context.getApplicationContext().getFilesDir(), DIR_NAME);
            String baseCanon = baseDir.getCanonicalPath();
            String targetCanon = candidate.getCanonicalPath();
            return targetCanon.startsWith(baseCanon + File.separator);
        } catch (IOException ignored) {
            return false;
        }
    }

    public static void deletePhotoSafe(Context context, String photoPath) {
        if (context == null || photoPath == null || photoPath.isEmpty()) return;
        try {
            File f = new File(photoPath);
            if (isInsideScheduleDir(context, f) && f.isFile()) {
                //noinspection ResultOfMethodCallIgnored
                f.delete();
            }
        } catch (Throwable ignored) {
        }
    }

    public static List<ScheduledItem> loadAll() {
        String raw = LocketPatchesSettings.getExtraString(PREF_SCHEDULE_JSON, "");
        return parseJson(raw);
    }

    static List<ScheduledItem> parseJson(String raw) {
        List<ScheduledItem> out = new ArrayList<>();
        if (raw == null || raw.trim().isEmpty()) {
            return out;
        }
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length() && out.size() < MAX_ITEMS; i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                String id = o.optString("id", "").trim();
                long triggerAt = o.optLong("triggerAtMs", 0L);
                if (id.isEmpty() || triggerAt <= 0L) continue;
                out.add(new ScheduledItem(
                        id,
                        o.optString("caption", ""),
                        o.optString("note", ""),
                        o.optString("photoPath", ""),
                        triggerAt,
                        o.optBoolean("repeatDaily", false),
                        o.optBoolean("fired", false)
                ));
            }
            Collections.sort(out, (a, b) -> Long.compare(a.triggerAtMs, b.triggerAtMs));
        } catch (Throwable ignored) {
        }
        return out;
    }

    static String serializeJson(List<ScheduledItem> items) {
        JSONArray arr = new JSONArray();
        if (items != null) {
            for (int i = 0; i < items.size() && i < MAX_ITEMS; i++) {
                ScheduledItem it = items.get(i);
                try {
                    JSONObject o = new JSONObject();
                    o.put("id", it.id);
                    o.put("caption", it.caption);
                    o.put("note", it.note);
                    o.put("photoPath", it.photoPath);
                    o.put("triggerAtMs", it.triggerAtMs);
                    o.put("repeatDaily", it.repeatDaily);
                    o.put("fired", it.fired);
                    arr.put(o);
                } catch (Throwable ignored) {
                }
            }
        }
        return arr.toString();
    }

    /** Copies an open photo InputStream safely into {@code filesDir/zaxor_scheduled/} with 24 MB cap. */
    public static String copyPhotoStreamToPrivateStore(Context context, InputStream in) throws IOException {
        if (context == null || in == null) {
            return "";
        }
        File dir = new File(context.getApplicationContext().getFilesDir(), DIR_NAME);
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IOException("Cannot create schedule dir");
        }
        File nomedia = new File(dir, ".nomedia");
        if (!nomedia.exists()) {
            try {
                //noinspection ResultOfMethodCallIgnored
                nomedia.createNewFile();
            } catch (IOException ignored) {
            }
        }
        File dest = new File(dir, "sched_" + UUID.randomUUID().toString().replace("-", "") + ".jpg");
        try (FileOutputStream out = new FileOutputStream(dest)) {
            byte[] buf = new byte[16384];
            long total = 0L;
            int n;
            while ((n = in.read(buf)) > 0) {
                total += n;
                if (total > 24L * 1024L * 1024L) {
                    throw new IOException("Photo exceeds 24 MB safety limit");
                }
                out.write(buf, 0, n);
            }
            out.flush();
        } catch (IOException e) {
            //noinspection ResultOfMethodCallIgnored
            dest.delete();
            throw e;
        }
        return dest.getAbsolutePath();
    }

    /** Copies a SAF picked photo safely into {@code filesDir/zaxor_scheduled/} so URI revocation never breaks alarms. */
    public static String copyPhotoUriToPrivateStore(Context context, Uri uri) throws IOException {
        if (context == null || uri == null) {
            return "";
        }
        try (InputStream in = context.getContentResolver().openInputStream(uri)) {
            if (in == null) {
                throw new IOException("Cannot open photo stream");
            }
            return copyPhotoStreamToPrivateStore(context, in);
        }
    }

    public static ScheduledItem addSchedule(
            Context context,
            String caption,
            String note,
            String photoPath,
            long triggerAtMs,
            boolean repeatDaily
    ) {
        String id = "sch_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);
        String safeCap = caption != null ? caption.trim() : "";
        if (safeCap.length() > 200) safeCap = safeCap.substring(0, 200);
        String safeNote = note != null ? note.trim() : "";
        if (safeNote.length() > 80) safeNote = safeNote.substring(0, 80);
        String validatedPath = (photoPath != null && !photoPath.isEmpty() && isInsideScheduleDir(context, new File(photoPath)))
                ? photoPath : "";
        ScheduledItem item = new ScheduledItem(id, safeCap, safeNote, validatedPath, triggerAtMs, repeatDaily, false);
        List<ScheduledItem> list = loadAll();
        while (list.size() >= MAX_ITEMS) {
            ScheduledItem oldest = list.remove(0);
            cancelAlarm(context, oldest.id);
            deletePhotoSafe(context, oldest.photoPath);
        }
        list.add(item);
        LocketPatchesSettings.setExtraString(context, PREF_SCHEDULE_JSON, serializeJson(list));
        scheduleAlarm(context, item);
        return item;
    }

    public static void removeSchedule(Context context, String id) {
        if (id == null || id.isEmpty()) return;
        List<ScheduledItem> list = loadAll();
        List<ScheduledItem> kept = new ArrayList<>();
        for (ScheduledItem it : list) {
            if (id.equals(it.id)) {
                cancelAlarm(context, it.id);
                deletePhotoSafe(context, it.photoPath);
            } else {
                kept.add(it);
            }
        }
        LocketPatchesSettings.setExtraString(context, PREF_SCHEDULE_JSON, serializeJson(kept));
    }

    public static ScheduledItem findById(String id) {
        if (id == null || id.isEmpty()) return null;
        for (ScheduledItem it : loadAll()) {
            if (id.equals(it.id)) return it;
        }
        return null;
    }

    public static void markFiredOrRescheduleDaily(Context context, String id) {
        List<ScheduledItem> list = loadAll();
        List<ScheduledItem> updated = new ArrayList<>();
        long now = System.currentTimeMillis();
        for (ScheduledItem it : list) {
            if (id.equals(it.id)) {
                if (it.repeatDaily) {
                    long nextMs = advanceDailyTrigger(it.triggerAtMs, now);
                    ScheduledItem next = new ScheduledItem(
                            it.id, it.caption, it.note, it.photoPath, nextMs, true, false);
                    updated.add(next);
                    scheduleAlarm(context, next);
                } else {
                    updated.add(new ScheduledItem(
                            it.id, it.caption, it.note, it.photoPath, it.triggerAtMs, false, true));
                }
            } else {
                updated.add(it);
            }
        }
        LocketPatchesSettings.setExtraString(context, PREF_SCHEDULE_JSON, serializeJson(updated));
    }

    /** O(1) daily rollover safe even for corrupted/ancient timestamps (zero main-thread while-spin). */
    static long advanceDailyTrigger(long triggerAtMs, long nowMs) {
        long minTarget = nowMs + 30_000L;
        if (triggerAtMs <= 0L) {
            return nowMs + DAY_MS;
        }
        long nextMs = triggerAtMs + DAY_MS;
        if (nextMs <= minTarget) {
            long missed = ((minTarget - nextMs) / DAY_MS) + 1L;
            nextMs += missed * DAY_MS;
        }
        return nextMs;
    }

    /** Re-registers all unfired pending alarms (called safely on app startup / package replace / boot). */
    public static void rescheduleAllPending(Context context) {
        if (context == null || !isFeatureActive()) return;
        try {
            List<ScheduledItem> list = loadAll();
            long now = System.currentTimeMillis();
            for (ScheduledItem it : list) {
                if (!it.fired && (it.triggerAtMs > now || it.repeatDaily)) {
                    scheduleAlarm(context, it);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    public static void scheduleAlarm(Context context, ScheduledItem item) {
        if (context == null || item == null) return;
        try {
            AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
            if (am == null) return;
            PendingIntent pi = buildAlarmPendingIntent(context, item.id);
            long trigger = Math.max(System.currentTimeMillis() + 5_000L, item.triggerAtMs);
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, pi);
        } catch (Throwable t) {
            LocketPatchesLogger.warn("Schedule", "AlarmManager schedule skipped: " + t.getMessage());
        }
    }

    public static void cancelAlarm(Context context, String id) {
        if (context == null || id == null || id.isEmpty()) return;
        try {
            AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
            if (am == null) return;
            am.cancel(buildAlarmPendingIntent(context, id));
        } catch (Throwable ignored) {
        }
    }

    private static PendingIntent buildAlarmPendingIntent(Context context, String id) {
        Intent intent = new Intent(context, LocketScheduleReceiver.class);
        intent.setAction(ACTION_SCHEDULE_FIRE);
        intent.putExtra(EXTRA_SCHEDULE_ID, id);
        int reqCode = ALARM_REQ_BASE + Math.abs(id.hashCode() % 10_000);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;
        return PendingIntent.getBroadcast(context, reqCode, intent, flags);
    }

    public static String formatTriggerTime(long triggerAtMs) {
        return new SimpleDateFormat("HH:mm · dd/MM", Locale.getDefault()).format(new Date(triggerAtMs));
    }
}
