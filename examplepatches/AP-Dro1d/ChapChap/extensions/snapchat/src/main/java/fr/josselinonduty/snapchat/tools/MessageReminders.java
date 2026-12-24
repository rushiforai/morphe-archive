package fr.josselinonduty.snapchat.tools;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.Calendar;
import java.util.Locale;

import fr.josselinonduty.snapchat.ModOverlay;
import fr.josselinonduty.snapchat.Prefs;

/**
 * BC05 local "Remind me" store and scheduler. One reminder per message key: scheduling again
 * replaces the previous alarm. A reminder never sends anything; its notification only opens the
 * app/thread surface.
 */
public final class MessageReminders {
    public static final int OPT_15M = 1, OPT_1H = 2, OPT_3H = 3, OPT_TOMORROW = 4, OPT_CUSTOM = 5;
    private MessageReminders() {}

    public static String keyFor(MessageTools.Snapshot s) {
        if (s == null) return "";
        return (s.conv == null ? "" : s.conv) + ":" + s.orderKey + ":" + s.messageId;
    }

    /** Pure schedule arithmetic; "tomorrow" is the next local calendar day at 09:00. */
    public static long computeAt(long nowMillis, int option, int customMinutes) {
        switch (option) {
            case OPT_15M: return nowMillis + 15L * 60_000L;
            case OPT_1H: return nowMillis + 60L * 60_000L;
            case OPT_3H: return nowMillis + 3L * 60L * 60_000L;
            case OPT_TOMORROW: {
                Calendar c = Calendar.getInstance();
                c.setTimeInMillis(nowMillis);
                c.add(Calendar.DAY_OF_YEAR, 1);
                c.set(Calendar.HOUR_OF_DAY, 9);
                c.set(Calendar.MINUTE, 0);
                c.set(Calendar.SECOND, 0);
                c.set(Calendar.MILLISECOND, 0);
                return c.getTimeInMillis();
            }
            case OPT_CUSTOM:
                return nowMillis + Math.max(1, customMinutes) * 60_000L;
            default:
                return 0L;
        }
    }

    public static JSONArray all() {
        try {
            String raw = Prefs.getString(Prefs.BC_REMINDERS, "[]");
            return new JSONArray(raw == null ? "[]" : raw);
        } catch (Throwable ignored) {
            return new JSONArray();
        }
    }

    public static int count() {
        return all().length();
    }

    /** Replaces any prior reminder for the same message key; returns true when stored. */
    public static boolean schedule(Context ctx, MessageTools.Snapshot s, long atMillis) {
        String key = keyFor(s);
        if (key.isEmpty() || atMillis <= 0L) return false;
        try {
            JSONArray old = all();
            JSONArray next = new JSONArray();
            for (int i = 0; i < old.length(); i++) {
                JSONObject o = old.optJSONObject(i);
                if (o != null && !key.equals(o.optString("key", ""))) next.put(o);
            }
            JSONObject rec = new JSONObject();
            rec.put("key", key);
            rec.put("conv", s.conv == null ? "" : s.conv);
            rec.put("text", s.text == null ? "" : s.text);
            rec.put("at", atMillis);
            rec.put("created", System.currentTimeMillis());
            next.put(rec);
            Prefs.setString(Prefs.BC_REMINDERS, next.toString());
            cancelAlarm(ctx, key);
            if (ctx != null) {
                AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
                PendingIntent pi = pending(ctx, key, s.conv == null ? "" : s.conv, s.text == null ? "" : s.text, atMillis, false);
                if (am != null && pi != null) {
                    if (Build.VERSION.SDK_INT >= 23) am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, atMillis, pi);
                    else am.set(AlarmManager.RTC_WAKEUP, atMillis, pi);
                }
            }
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean cancel(Context ctx, MessageTools.Snapshot s) {
        String key = keyFor(s);
        if (key.isEmpty()) return false;
        try {
            JSONArray old = all();
            JSONArray next = new JSONArray();
            boolean removed = false;
            for (int i = 0; i < old.length(); i++) {
                JSONObject o = old.optJSONObject(i);
                if (o == null) continue;
                if (key.equals(o.optString("key", ""))) removed = true;
                else next.put(o);
            }
            if (removed) {
                Prefs.setString(Prefs.BC_REMINDERS, next.toString());
                cancelAlarm(ctx, key);
            }
            return removed;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void cancelAlarm(Context ctx, String key) {
        if (ctx == null) return;
        try {
            AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
            PendingIntent pi = pending(ctx, key, "", "", 0L, true);
            if (am != null && pi != null) am.cancel(pi);
        } catch (Throwable ignored) {
        }
    }

    private static PendingIntent pending(Context ctx, String key, String conv, String text, long at, boolean cancel) {
        try {
            Intent i = new Intent(ctx, MessageReminderReceiver.class);
            i.setAction("fr.josselinonduty.snapchat.action.MESSAGE_REMINDER");
            i.putExtra("key", key);
            i.putExtra("conv", conv);
            i.putExtra("text", text);
            i.putExtra("cancel", cancel);
            int flags = PendingIntent.FLAG_UPDATE_CURRENT;
            if (Build.VERSION.SDK_INT >= 23) flags |= PendingIntent.FLAG_IMMUTABLE;
            return PendingIntent.getBroadcast(ctx, key.hashCode(), i, flags);
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static Context appContext() {
        return ModOverlay.getAppContext();
    }

    public static String format(long millis) {
        try {
            return new java.text.SimpleDateFormat("MMM d, HH:mm:ss z", Locale.US).format(new java.util.Date(millis));
        } catch (Throwable ignored) {
            return Long.toString(millis);
        }
    }
}
