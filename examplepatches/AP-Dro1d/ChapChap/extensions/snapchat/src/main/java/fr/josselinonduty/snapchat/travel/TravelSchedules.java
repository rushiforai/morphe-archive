package fr.josselinonduty.snapchat.travel;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import fr.josselinonduty.snapchat.Prefs;

/**
 * Saved movements for the Schedules card: a teleport target or a start -> end route that starts at
 * a chosen local time. Stored as JSON in Prefs; each enabled entry owns one AlarmManager alarm that
 * starts the spoofer/movement via TravelScheduleReceiver (battery-optimization friendly).
 */
public final class TravelSchedules {
    public static final String TYPE_TELEPORT = "teleport";
    public static final String TYPE_ROUTE = "route";

    public static final class Schedule {
        public String id = "";
        public String name = "";
        public String type = TYPE_TELEPORT;
        public boolean enabled = true;
        public boolean repeatDaily = true;
        public boolean loop = false;
        public double lat = 0d;      // teleport target OR route end
        public double lon = 0d;
        public double startLat = 0d; // route start
        public double startLon = 0d;
        public float speedKmh = 30f;
        public int hour = 8;
        public int minute = 0;
        public String label = "";
        public String startLabel = "";
    }

    private TravelSchedules() {}

    public static List<Schedule> list() {
        List<Schedule> out = new ArrayList<>();
        try {
            String raw = Prefs.getString(Prefs.TRAVEL_SCHEDULES, "[]");
            if (raw == null || raw.trim().isEmpty()) return out;
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                Schedule s = new Schedule();
                s.id = o.optString("id", "");
                s.name = o.optString("name", "");
                s.type = o.optString("type", TYPE_TELEPORT);
                s.enabled = o.optBoolean("enabled", true);
                s.repeatDaily = o.optBoolean("repeatDaily", true);
                s.loop = o.optBoolean("loop", false);
                s.lat = o.optDouble("lat", 0d);
                s.lon = o.optDouble("lon", 0d);
                s.startLat = o.optDouble("startLat", 0d);
                s.startLon = o.optDouble("startLon", 0d);
                s.speedKmh = (float) o.optDouble("speedKmh", 30d);
                s.hour = o.optInt("hour", 8);
                s.minute = o.optInt("minute", 0);
                s.label = o.optString("label", "");
                s.startLabel = o.optString("startLabel", "");
                if (!s.id.isEmpty()) out.add(s);
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    private static void saveAll(List<Schedule> items) {
        try {
            JSONArray arr = new JSONArray();
            for (Schedule s : items) {
                JSONObject o = new JSONObject();
                o.put("id", s.id);
                o.put("name", s.name);
                o.put("type", s.type);
                o.put("enabled", s.enabled);
                o.put("repeatDaily", s.repeatDaily);
                o.put("loop", s.loop);
                o.put("lat", s.lat);
                o.put("lon", s.lon);
                o.put("startLat", s.startLat);
                o.put("startLon", s.startLon);
                o.put("speedKmh", s.speedKmh);
                o.put("hour", s.hour);
                o.put("minute", s.minute);
                o.put("label", s.label);
                o.put("startLabel", s.startLabel);
                arr.put(o);
            }
            Prefs.setString(Prefs.TRAVEL_SCHEDULES, arr.toString());
        } catch (Throwable ignored) {
        }
    }

    public static Schedule find(String id) {
        if (id == null) return null;
        for (Schedule s : list()) if (id.equals(s.id)) return s;
        return null;
    }

    /** Adds (empty id) or updates (existing id) a schedule and re-arms its alarm. */
    public static void save(Context context, Schedule s) {
        if (s == null) return;
        if (s.id == null || s.id.isEmpty()) s.id = "s" + System.currentTimeMillis();
        if (s.name == null || s.name.trim().isEmpty()) {
            s.name = (s.label == null || s.label.isEmpty()) ? "Movement" : s.label;
        }
        List<Schedule> items = list();
        boolean replaced = false;
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).id.equals(s.id)) {
                items.set(i, s);
                replaced = true;
                break;
            }
        }
        if (!replaced) items.add(s);
        saveAll(items);
        if (context != null) {
            if (s.enabled) armNext(context, s);
            else cancel(context, s.id);
        }
    }

    public static void remove(Context context, String id) {
        List<Schedule> items = list();
        List<Schedule> keep = new ArrayList<>();
        for (Schedule s : items) if (!s.id.equals(id)) keep.add(s);
        saveAll(keep);
        if (context != null) cancel(context, id);
    }

    public static void setEnabled(Context context, String id, boolean enabled) {
        List<Schedule> items = list();
        for (Schedule s : items) {
            if (s.id.equals(id)) {
                s.enabled = enabled;
                saveAll(items);
                if (context != null) {
                    if (enabled) armNext(context, s);
                    else cancel(context, id);
                }
                return;
            }
        }
    }

    public static String timeLabel(int hour, int minute) {
        return String.format(Locale.US, "%02d:%02d", Math.max(0, hour) % 24, Math.max(0, minute) % 60);
    }

    public static String summary(Schedule s) {
        if (s == null) return "";
        String when = timeLabel(s.hour, s.minute) + (s.repeatDaily ? " daily" : " once");
        if (TYPE_ROUTE.equals(s.type)) {
            String a = s.startLabel == null || s.startLabel.isEmpty() ? "Start" : s.startLabel;
            String b = s.label == null || s.label.isEmpty() ? "End" : s.label;
            return "Route " + a + " → " + b + " · " + Math.round(s.speedKmh) + " km/h · " + when;
        }
        String b = s.label == null || s.label.isEmpty() ? String.format(Locale.US, "%.4f, %.4f", s.lat, s.lon) : s.label;
        return "Teleport → " + b + " · " + when;
    }

    public static long nextTriggerMillis(Schedule s, long now) {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(now);
        cal.set(Calendar.HOUR_OF_DAY, Math.max(0, Math.min(23, s.hour)));
        cal.set(Calendar.MINUTE, Math.max(0, Math.min(59, s.minute)));
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        if (cal.getTimeInMillis() <= now + 2000L) cal.add(Calendar.DAY_OF_YEAR, 1);
        return cal.getTimeInMillis();
    }

    private static PendingIntent pendingIntent(Context app, String id) {
        Intent i = new Intent(app, TravelScheduleReceiver.class);
        i.setAction(TravelScheduleReceiver.ACTION_RUN);
        i.setData(Uri.parse("snaptweaks://travel-schedule/" + Uri.encode(id)));
        i.putExtra("id", id);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= 23) flags |= PendingIntent.FLAG_IMMUTABLE;
        return PendingIntent.getBroadcast(app, id.hashCode(), i, flags);
    }

    public static void armNext(Context context, Schedule s) {
        if (context == null || s == null || !s.enabled) return;
        try {
            Context app = context.getApplicationContext();
            AlarmManager am = (AlarmManager) app.getSystemService(Context.ALARM_SERVICE);
            if (am == null) return;
            long trigger = nextTriggerMillis(s, System.currentTimeMillis());
            PendingIntent pi = pendingIntent(app, s.id);
            if (Build.VERSION.SDK_INT >= 31) {
                if (am.canScheduleExactAlarms()) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, pi);
                else am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, pi);
            } else if (Build.VERSION.SDK_INT >= 23) {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, pi);
            } else {
                am.setExact(AlarmManager.RTC_WAKEUP, trigger, pi);
            }
        } catch (Throwable ignored) {
        }
    }

    public static void cancel(Context context, String id) {
        try {
            if (context == null || id == null) return;
            Context app = context.getApplicationContext();
            AlarmManager am = (AlarmManager) app.getSystemService(Context.ALARM_SERVICE);
            if (am != null) am.cancel(pendingIntent(app, id));
        } catch (Throwable ignored) {
        }
    }

    /** Executes a saved movement immediately (the "Run now" chip and shared with the alarm path). */
    public static void runNow(Context context, final Schedule s) {
        if (context == null || s == null) return;
        final Context app = context.getApplicationContext();
        Prefs.init(app);
        new Thread(() -> {
            try {
                LocationSpoofer.init(app);
                if (!LocationSpoofer.start()) {
                    Log.w("SnapTweaksSpoofer", "runNow failed: " + LocationSpoofer.getLastError());
                    return;
                }
                if (TYPE_ROUTE.equals(s.type)) {
                    List<LocationSpoofer.LatLng> stops = new ArrayList<>();
                    stops.add(new LocationSpoofer.LatLng(s.startLat, s.startLon));
                    stops.add(new LocationSpoofer.LatLng(s.lat, s.lon));
                    List<LocationSpoofer.LatLng> route = TravelGeo.fetchRoute(stops);
                    if (route == null || route.size() < 2) route = stops;
                    LocationSpoofer.setRoute(route);
                    LocationSpoofer.startRouteDrive(s.speedKmh, s.loop);
                } else {
                    LocationSpoofer.setTarget(s.lat, s.lon);
                }
                Log.i("SnapTweaksSpoofer", "schedule executed now: " + s.name);
            } catch (Throwable t) {
                Log.w("SnapTweaksSpoofer", "runNow failed", t);
            }
        }, "SnapTweaksScheduleNow").start();
    }

    /** Re-arms every enabled schedule (called at boot, package replace, and when schedules change). */
    public static void rescheduleAll(Context context) {
        if (context == null) return;
        try {
            Context app = context.getApplicationContext();
            Prefs.init(app);
            for (Schedule s : list()) {
                if (s.enabled) armNext(app, s);
                else cancel(app, s.id);
            }
        } catch (Throwable ignored) {
        }
    }
}
