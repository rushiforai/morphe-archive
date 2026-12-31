package app.morphe.extension.mapsautomotive.patches;

import android.app.Activity;
import android.app.Application;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.drawable.Icon;
import android.hardware.display.DisplayManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.service.notification.StatusBarNotification;
import android.view.Display;

import org.json.JSONException;
import org.json.JSONObject;

import java.lang.ref.WeakReference;

/**
 * Location in the background (patch "Location in the background", switch "location_keeper"): keeps Maps' location
 * and sensors flowing while none of its screens is visible, during guidance or with Maps in a launcher's frame.
 * <p>
 * Android 10 gives an app whose location permission is "while in use" no fixes once it is in the background, and
 * stops sensor events about a minute after an app goes to the background. Maps' own dead reckoning then runs on
 * speed alone and drifts (on a BYD Seal: 26 min with DAB++ full screen, the arrow about 30 km off). While no
 * Maps activity is started, and Maps is guiding (its navigation notification with an action) or its map was last shown
 * on another display (a launcher's frame), this runs a foreground service of type location, which counts as "in use"
 * for location and keeps the app from going idle. It stops as soon as a Maps activity is visible again, and when
 * neither reason holds any more (checked every {@link #CHECK_MS}).
 * <p>
 * Android 10 only: from Android 11 a foreground service started in the
 * background gets no "while in use" location. A switch in the "Position and arrow" row ({@link PositionArrow}).
 */
public final class LocationKeeper {
    static final String TAG = "MorpheLocationKeeper";
    private static final String PREFS = "morphe_location_keeper";
    private static final String KEY_ON = "on";
    private static final String CHANNEL = "morphe_location_keeper";
    private static final int NOTIFICATION_ID = 0x4d4c4b; // "MLK"
    private static final int ANDROID_10 = 29;
    private static final String MAPS_ACTIVITY = "com.google.android.maps.MapsActivity";

    /** No Maps screen for this long before the service starts: brief flickers (task switches) start nothing. */
    private static final long START_DELAY_MS = 2_000L;
    /** While the service runs: how often it checks that guidance or the frame still holds. */
    static final long CHECK_MS = 30_000L;

    private static volatile Application app;
    private static final Handler main = new Handler(Looper.getMainLooper());
    // All on the main thread (activity callbacks, the delayed start, the checks and the service's onStartCommand).
    private static int started;
    /** The display MapsActivity last started on; -1 = not yet, or that MapsActivity is destroyed. */
    private static int mapsDisplay = -1;
    /** The MapsActivity that last started. */
    private static WeakReference<Activity> lastMaps;
    /** startForegroundService was called and the service has not been stopped since. */
    private static boolean requested;
    /** The service has called startForeground. */
    private static boolean up;
    /** A stop was wanted before the service came up: it stops itself right after startForeground. */
    private static boolean stopWhenUp;
    private static final Runnable delayedStart = LocationKeeper::startNow;
    private static final Runnable check = LocationKeeper::checkNow;
    // For the report.
    private static volatile int starts, stops, failures;
    private static volatile String lastReason = "";
    private static volatile long lastStartAt;

    private LocationKeeper() {
    }

    /** Injection point: the start of Maps' Application.onCreate. Main process, Android 10 only. */
    public static void onApplicationCreate(Application application) {
        try {
            String process = Application.getProcessName();
            if (process == null || !process.equals(application.getPackageName())) return;
            if (Build.VERSION.SDK_INT != ANDROID_10) {
                ReportLog.i(TAG, "not on Android 10 (API " + Build.VERSION.SDK_INT + "): Maps' own location in the background");
                return;
            }
            if (!SafeMode.on(application, SafeMode.LOCATION_KEEPER)) {
                ReportLog.i(TAG, "switched off in the report screen");
                return;
            }
            app = application;
            application.registerActivityLifecycleCallbacks(new Callbacks());
            ReportLog.i(TAG, "watching Maps' activities (" + (chosen(application) ? "on" : "off") + ")");
        } catch (Throwable t) {
            ReportLog.w(TAG, "start failed", t);
        }
    }

    /** The owner's choice in the "Position and arrow" row, on by default. */
    static boolean chosen(Context context) {
        return prefs(context).getBoolean(KEY_ON, true);
    }

    static void setChosen(Context context, boolean on) {
        prefs(context).edit().putBoolean(KEY_ON, on).apply();
        ReportLog.i(TAG, "switch -> " + (on ? "on" : "off"));
        main.post(LocationKeeper::update);
    }

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    /** Why Maps needs location while covered: "guidance", "frame", or null. Main thread. */
    private static String reason(Context context) {
        if (guidance(context)) return "guidance";
        if (inFrame(context)) return "frame";
        return null;
    }

    /** MapsActivity was last started on another display (a launcher's frame), and that display still exists. */
    private static boolean inFrame(Context context) {
        int display = mapsDisplay;
        if (display < 0 || display == Display.DEFAULT_DISPLAY) return false;
        try {
            DisplayManager displays = (DisplayManager) context.getSystemService(Context.DISPLAY_SERVICE);
            return displays != null && displays.getDisplay(display) != null;
        } catch (Throwable t) {
            ReportLog.w(TAG, "displays unreadable", t);
            return false;
        }
    }

    /** Maps' navigation notification for guidance (ongoing, with an action), as the Floating window reads it. */
    static boolean guidance(Context context) {
        try {
            NotificationManager notifications = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
            if (notifications == null) return false;
            for (StatusBarNotification posted : notifications.getActiveNotifications()) {
                Notification notification = posted.getNotification();
                if (notification != null && Notification.CATEGORY_NAVIGATION.equals(notification.category)
                        && FloatingMaps.isGuidance(notification.flags, notification.actions != null ? notification.actions.length : 0)) {
                    return true;
                }
            }
        } catch (Throwable t) {
            ReportLog.w(TAG, "notifications unreadable", t);
        }
        return false;
    }

    /**
     * Runs the service while the switch is on and no Maps activity is started (on the main thread).
     * Android 10 kills the app when a service started with startForegroundService is stopped before it
     * called startForeground (seen twice), so a start waits {@link #START_DELAY_MS} and a
     * stop before the service is up is done by the service itself once it is up.
     */
    private static void update() {
        try {
            Application a = app;
            if (a == null) return;
            boolean want = chosen(a) && started == 0;
            main.removeCallbacks(delayedStart);
            if (want) {
                stopWhenUp = false;
                if (!requested) main.postDelayed(delayedStart, START_DELAY_MS);
                return;
            }
            stop(a, "Maps screen visible or switched off");
        } catch (Throwable t) {
            ReportLog.w(TAG, "update failed", t);
        }
    }

    private static void stop(Application a, String why) {
        main.removeCallbacks(check);
        if (!requested) return;
        if (!up) {
            stopWhenUp = true;
            return;
        }
        try {
            a.stopService(new Intent(a, Service.class));
            stops++;
            ReportLog.i(TAG, "background service stopped (" + why + ")");
        } catch (Throwable t) {
            ReportLog.w(TAG, "stop failed", t);
        }
        requested = false;
        up = false;
    }

    private static void startNow() {
        try {
            Application a = app;
            if (a == null || requested || !(chosen(a) && started == 0)) return;
            String why = reason(a);
            if (why == null) return;
            a.startForegroundService(new Intent(a, Service.class));
            requested = true;
            starts++;
            lastReason = why;
            lastStartAt = System.currentTimeMillis();
            ReportLog.i(TAG, "no Maps screen visible (" + why + "): keeping location in the background");
            main.removeCallbacks(check);
            main.postDelayed(check, CHECK_MS);
        } catch (Throwable t) {
            failures++;
            ReportLog.w(TAG, "start failed", t);
        }
    }

    /** While the service runs: stop it once neither guidance nor the frame holds. */
    private static void checkNow() {
        try {
            Application a = app;
            if (a == null || !requested) return;
            if (started == 0 && chosen(a) && reason(a) != null) {
                main.postDelayed(check, CHECK_MS);
                return;
            }
            stop(a, "no guidance and no launcher frame");
        } catch (Throwable t) {
            ReportLog.w(TAG, "check failed", t);
            main.removeCallbacks(check);
            main.postDelayed(check, CHECK_MS);
        }
    }

    /**
     * From the service, after startForeground (main thread): stop now if that was wanted meanwhile; otherwise the
     * checks run from now (a stop wanted and then withdrawn before the service was up removed them).
     */
    private static boolean serviceUp() {
        up = true;
        if (!stopWhenUp) {
            main.removeCallbacks(check);
            main.postDelayed(check, CHECK_MS);
            return false;
        }
        stopWhenUp = false;
        requested = false;
        up = false;
        stops++;
        main.removeCallbacks(check);
        ReportLog.i(TAG, "Maps screen visible again before the service was up: stopped right after start");
        return true;
    }

    private static final class Callbacks implements Application.ActivityLifecycleCallbacks {
        @Override
        public void onActivityStarted(Activity activity) {
            // The map on the instrument cluster is no screen to the system.
            if (ClusterMap.hosts(activity)) return;
            started++;
            try {
                if (MAPS_ACTIVITY.equals(activity.getClass().getName())) {
                    mapsDisplay = activity.getWindowManager().getDefaultDisplay().getDisplayId();
                    lastMaps = new WeakReference<>(activity);
                }
            } catch (Throwable ignored) {
            }
            update();
        }

        @Override
        public void onActivityStopped(Activity activity) {
            if (ClusterMap.hosts(activity)) return;
            if (started > 0) started--;
            update();
        }

        @Override
        public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
        }

        @Override
        public void onActivityResumed(Activity activity) {
        }

        @Override
        public void onActivityPaused(Activity activity) {
        }

        @Override
        public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
        }

        @Override
        public void onActivityDestroyed(Activity activity) {
            try {
                // The MapsActivity that set the display is gone for good (a closed or removed launcher frame
                // takes it along): no frame any more.
                WeakReference<Activity> last = lastMaps;
                if (last != null && last.get() == activity && !activity.isChangingConfigurations()) {
                    lastMaps = null;
                    mapsDisplay = -1;
                }
            } catch (Throwable ignored) {
            }
        }
    }

    /** The foreground service itself: only a notification; Maps' own location requests do the rest. */
    public static final class Service extends android.app.Service {
        @Override
        public int onStartCommand(Intent intent, int flags, int startId) {
            // Android 10 gives startForeground without a type the manifest's types (here location).
            boolean foreground = false;
            try {
                startForeground(NOTIFICATION_ID, notification(this));
                foreground = true;
            } catch (Throwable t) {
                ReportLog.w(TAG, "startForeground failed; trying a plain notification", t);
                try {
                    startForeground(NOTIFICATION_ID, plainNotification(this));
                    foreground = true;
                } catch (Throwable again) {
                    failures++;
                    ReportLog.w(TAG, "startForeground failed", again);
                }
            }
            // Never stop before startForeground: Android 10 crashes the app for that. Without startForeground nothing
            // helps: Android 10 stops the service about 10 s later and ends the process (an ANR, silent in the
            // background); until then no other start is made (requested stays set).
            if (foreground && serviceUp()) {
                stopForeground(true);
                stopSelf();
            }
            return START_NOT_STICKY;
        }

        @Override
        public IBinder onBind(Intent intent) {
            return null;
        }

        private static Notification notification(Context context) {
            AppLanguage.Language language = UiDensityPatch.language(context);
            NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
            if (manager != null) {
                NotificationChannel channel = new NotificationChannel(CHANNEL,
                        language.choose("Location while another app covers Maps", "ตำแหน่งเมื่อแอปอื่นบัง Maps",
                                "Ubicación mientras otra app cubre Maps"), NotificationManager.IMPORTANCE_MIN);
                channel.setSound(null, null);
                channel.enableVibration(false);
                manager.createNotificationChannel(channel);
            }
            Intent open = context.getPackageManager().getLaunchIntentForPackage(context.getPackageName());
            Notification.Builder b = new Notification.Builder(context, CHANNEL)
                    .setSmallIcon(Icon.createWithResource("android", android.R.drawable.ic_menu_mylocation))
                    .setContentTitle(language.choose("Maps is using your location", "Maps ใช้ตำแหน่งอยู่", "Maps está usando tu ubicación"))
                    .setContentText(language.choose("So the arrow stays accurate while another app is on the screen",
                            "เพื่อให้ลูกศรตรงขณะที่แอปอื่นอยู่บนหน้าจอ",
                            "Para que la flecha siga siendo precisa mientras otra app está en pantalla"))
                    .setOngoing(true)
                    .setCategory(Notification.CATEGORY_SERVICE);
            if (open != null) {
                b.setContentIntent(PendingIntent.getActivity(context, 0, open, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT));
            }
            return b.build();
        }

        /** The fallback: the channel and an icon only. */
        private static Notification plainNotification(Context context) {
            NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
            if (manager != null) {
                manager.createNotificationChannel(new NotificationChannel(CHANNEL, "Maps", NotificationManager.IMPORTANCE_MIN));
            }
            return new Notification.Builder(context, CHANNEL)
                    .setSmallIcon(Icon.createWithResource("android", android.R.drawable.ic_menu_mylocation))
                    .setOngoing(true)
                    .build();
        }
    }

    /** For the problem report (main process). */
    static JSONObject report(Context context) throws JSONException {
        long last = lastStartAt;
        return new JSONObject()
                .put("on", Build.VERSION.SDK_INT == ANDROID_10 && SafeMode.on(SafeMode.LOCATION_KEEPER) && chosen(context))
                .put("android_10", Build.VERSION.SDK_INT == ANDROID_10)
                .put("chosen", chosen(context))
                .put("watching", app != null)
                .put("starts", starts)
                .put("stops", stops)
                .put("failures", failures)
                .put("last_reason", lastReason.isEmpty() ? JSONObject.NULL : lastReason)
                .put("last_start_at", last != 0 ? ReportBuilder.formatUtc(last) : JSONObject.NULL);
    }
}
