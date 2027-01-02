package tw.maps;

import android.content.Context;
import android.content.SharedPreferences;
import android.database.ContentObserver;
import android.database.Cursor;
import android.net.Uri;
import android.os.Handler;
import android.os.HandlerThread;
import android.util.Log;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * The settings kept in Pamogug, read through its read-only ContentProvider, so changing one
 * needs no new patching. The names repeat tw.pamogug.core.SettingsContract, a fixed wire format.
 *
 * Never throws. While the manager cannot be read the values read last apply. Once it is uninstalled the alerts stay
 * as they were, as nobody expects them to fall silent; the vehicle goes back to the caller's default, as it does
 * before the first read.
 */
public final class ManagerSettings {
    private static final String TAG = "PamogugSettings";
    static final Uri URI = Uri.parse("content://tw.pamogug.app.settings/v1");
    private static final String MANAGER = "tw.pamogug.app";
    static final String PREFS = "pamogug_manager_settings";
    public static final String VEHICLE_CLASS = "vehicle_class";
    public static final String SPEED_CAMERAS = "speed_cameras";
    public static final String TECH_ENFORCEMENT = "tech_enforcement";
    public static final String SPEEDING_SOUND = "speeding_sound";
    public static final String CRUISE_CAR = "cruise_car";
    public static final String CRUISE_PHONE = "cruise_phone";
    public static final String CRUISE_PHONE_ALERTS = "cruise_phone_alerts";
    public static final String ROAD_REPORTS = "road_reports";
    public static final String ALERT_SOUND = "alert_sound";
    public static final String SPEEDING_TIMES = "speeding_times";
    private static final long FIRST_READ_MS = 400;

    static volatile Map<String, String> values;
    private static final CountDownLatch firstRead = new CountDownLatch(1);

    private ManagerSettings() {}

    /** Whether the rider set a motorcycle over 250 cc. Anything unknown is an ordinary one. */
    public static boolean largeMotorcycle(Context context) {
        return "large".equals(get(context, VEHICLE_CLASS));
    }

    public static boolean speedCameras(Context context) {
        return "true".equals(get(context, SPEED_CAMERAS));
    }

    public static boolean techEnforcement(Context context) {
        return "true".equals(get(context, TECH_ENFORCEMENT));
    }

    /** Whether to warn on Android Auto without a destination as well. */
    public static boolean cruiseInCar(Context context) {
        return "true".equals(get(context, CRUISE_CAR));
    }

    /** Whether the phone's map shows the points when there is no navigation. */
    public static boolean cruiseOnPhone(Context context) {
        return "true".equals(get(context, CRUISE_PHONE));
    }

    /** Whether the phone warns as well while its map is open and there is no navigation. */
    public static boolean cruiseAlertsOnPhone(Context context) {
        return "true".equals(get(context, CRUISE_PHONE_ALERTS));
    }

    /** Whether points can be reported while driving. */
    public static boolean roadReports(Context context) {
        return "true".equals(get(context, ROAD_REPORTS));
    }

    /** For how many ms the tone for going too fast sounds, see {@link Speeding}. */
    static long speedingSound(Context context) {
        return Speeding.lasting(get(context, SPEEDING_SOUND));
    }

    /** Whether alerts are tones, and whether they are spoken; tones unless the manager says otherwise. */
    static boolean tones(Context context) { return !"voice".equals(get(context, ALERT_SOUND)); }

    static boolean voice(Context context) {
        String sound = get(context, ALERT_SOUND);
        return "voice".equals(sound) || "both".equals(sound);
    }

    /** How often it is said that one is too fast, or 0. The tone for that has a setting of its own. */
    static int speedingTimes(Context context) {
        String times = get(context, SPEEDING_TIMES);
        return times != null && times.matches("[0-3]") ? times.charAt(0) - '0' : 2;
    }

    /** The value of [key], or null. The first call of the process may wait briefly for the manager. */
    public static String get(Context context, String key) {
        try {
            start(context);
            firstRead.await(FIRST_READ_MS, TimeUnit.MILLISECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (RuntimeException e) {
            Log.w(TAG, "settings unavailable", e);
        }
        Map<String, String> now = values;
        return now == null ? null : now.get(key);
    }

    private static synchronized void start(Context context) {
        if (values != null) return;
        Context app = context.getApplicationContext() == null ? context : context.getApplicationContext();
        SharedPreferences saved = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        Map<String, String> last = new HashMap<>();
        for (Map.Entry<String, ?> e : saved.getAll().entrySet()) {
            if (e.getValue() instanceof String) last.put(e.getKey(), (String) e.getValue());
        }
        values = last;
        HandlerThread thread = new HandlerThread(TAG);
        thread.start();
        Handler handler = new Handler(thread.getLooper());
        handler.post(() -> {
            read(app);
            firstRead.countDown();
            try {
                app.getContentResolver().registerContentObserver(URI, true, new ContentObserver(handler) {
                    @Override public void onChange(boolean self) { read(app); }
                });
            } catch (RuntimeException e) {
                Log.i(TAG, "manager not installed");
            }
        });
    }

    static void read(Context app) {
        try (Cursor c = app.getContentResolver().query(URI, null, null, null, null)) {
            if (c == null) {
                // Nobody could change the vehicle any more, and a wrong one leads onto roads it may not use.
                Map<String, String> last = values;
                if (last == null || !last.containsKey(VEHICLE_CLASS) || installed(app)) return;
                last = new HashMap<>(last);
                last.remove(VEHICLE_CLASS);
                save(app, last);
                return;
            }
            int key = c.getColumnIndexOrThrow("key"), value = c.getColumnIndexOrThrow("value");
            Map<String, String> fresh = new HashMap<>();
            while (c.moveToNext()) if (c.getString(key) != null) fresh.put(c.getString(key), c.getString(value));
            save(app, fresh);
        } catch (RuntimeException e) {
            Log.w(TAG, "could not read the manager's settings: " + e.getClass().getSimpleName());
        }
    }

    private static void save(Context app, Map<String, String> fresh) {
        SharedPreferences.Editor editor = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().clear();
        for (Map.Entry<String, String> e : fresh.entrySet()) editor.putString(e.getKey(), e.getValue());
        editor.apply();
        values = fresh;
    }

    private static boolean installed(Context app) {
        try {
            app.getPackageManager().getPackageInfo(MANAGER, 0);
            return true;
        } catch (android.content.pm.PackageManager.NameNotFoundException e) {
            return false;
        }
    }
}
