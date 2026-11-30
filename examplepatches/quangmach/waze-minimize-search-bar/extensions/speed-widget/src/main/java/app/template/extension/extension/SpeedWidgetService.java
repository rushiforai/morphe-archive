package app.template.extension.extension;

import android.app.ActivityManager;
import android.app.Notification;
import android.app.Application;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.appwidget.AppWidgetManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.PowerManager;
import android.os.SystemClock;
import android.util.Log;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public final class SpeedWidgetService extends Service implements LocationListener {
    private static final int NOTIFICATION_ID = 0x514D5701;
    private static final String CHANNEL = "qm_waze_speed_widget";
    static final String STOP = "app.template.extension.extension.STOP_SPEED_WIDGET";
    private static final String START_AUTO = "app.template.extension.extension.START_SPEED_TRIP";
    private static final String UNAVAILABLE = "—";
    private static final long MAX_FIX_AGE_MS = 6000;
    private static final long ENGINE_IDLE_GRACE_MS = 3000;
    private static volatile Reading wazeReading;
    private static SpeedWidgetService running;
    private static Application engineOwner;
    private static final Handler engineHandler = new Handler(Looper.getMainLooper());
    private static final Runnable releaseEngine = () -> {
        Application owner = engineOwner;
        if (running != null || owner == null) return;
        if (hasWazeSession(owner)) {
            scheduleEngineRelease();
            return;
        }
        owner.stopService(new Intent().setClassName(owner, "com.waze.WazeAppService"));
        engineOwner = null;
    };

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final BroadcastReceiver screen = new BroadcastReceiver() {
        @Override public void onReceive(Context context, Intent intent) {
            stopManualTracking();
        }
    };
    private final Runnable endAutomatic = () -> {
        automatic = false;
        stopIfIdle();
    };
    private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            if (!SpeedWidgetAuto.hasWidgets(SpeedWidgetService.this)) {
                automatic = false;
                stopManualTracking();
                return;
            }
            publish(false);
            handler.postDelayed(this, 1000);
        }
    };
    private LocationManager locationManager;
    private Location gps;
    private String rendered;
    private boolean manual;
    private boolean automatic;
    private int manualWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID;

    private static final class Reading {
        final int speed;
        final String unit;
        final int limit;

        Reading(int speed, String unit, int limit) {
            this.speed = speed;
            this.unit = unit;
            this.limit = limit;
        }
    }

    public static void onWazeSpeed(int speed, String units, int limit) {
        wazeReading = new Reading(speed, normalizeUnit(units), limit);
    }

    static boolean isTracking() {
        return running != null;
    }

    static void useAutoOnly() {
        if (running != null) running.stopManualTracking();
    }

    static void widgetDeleted(int id) {
        SpeedWidgetService service = running;
        if (service != null && service.manualWidgetId == id) {
            service.stopManualTracking();
        }
    }

    static void noWidgetsRemain(Context context) {
        SpeedWidgetService service = running;
        if (service != null) {
            service.automatic = false;
            service.handler.removeCallbacks(service.endAutomatic);
            service.stopManualTracking();
        } else {
            scheduleEngineRelease();
        }
    }

    static void refresh(Context context) {
        if (running == null) {
            String status = SpeedWidgetAuto.idleHint(context);
            SpeedWidget.render(context, UNAVAILABLE, defaultUnit(), UNAVAILABLE, status, false);
            NavigationWidget.render(context, UNAVAILABLE, defaultUnit(), UNAVAILABLE, status, false, false, true);
        } else {
            running.publish(true);
        }
    }

    static void automaticChanged(Context context, boolean active, long stopDelayMs) {
        active = active && SpeedWidgetAuto.hasWidgets(context);
        SpeedWidgetService service = running;
        if (service != null) {
            service.handler.removeCallbacks(service.endAutomatic);
            if (active) service.automatic = true;
            else if (service.automatic) service.handler.postDelayed(service.endAutomatic, stopDelayMs);
        } else if (active) {
            try {
                context.startForegroundService(new Intent(context, SpeedWidgetService.class).setAction(START_AUTO));
            } catch (SecurityException | IllegalStateException error) {
                Log.w("QmWazeSpeedWidget", "Android could not start automatic widget tracking", error);
            }
        } else {
            refresh(context);
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && STOP.equals(intent.getAction())) {
            SpeedWidgetAuto.pauseTrip(this);
            automatic = false;
            handler.removeCallbacks(endAutomatic);
            stopManualTracking();
            return START_NOT_STICKY;
        }
        boolean fromTrip = intent == null || START_AUTO.equals(intent.getAction());

        try {
            startForeground(NOTIFICATION_ID, notification());
            if (fromTrip) {
                automatic = SpeedWidgetAuto.active(this);
                handler.removeCallbacks(endAutomatic);
            } else {
                int id = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID);
                if (SpeedWidget.isBound(this, id) && getSystemService(PowerManager.class).isInteractive()) {
                    startManualTracking(id);
                }
            }
            if ((automatic || manual) && !beginTracking()) {
                automatic = false;
                stopManualTracking();
            } else {
                stopIfIdle();
            }
        } catch (IllegalArgumentException | SecurityException | IllegalStateException e) {
            automatic = false;
            stopManualTracking();
        }
        return automatic ? START_STICKY : START_NOT_STICKY;
    }

    private void startManualTracking(int id) {
        if (!manual) {
            IntentFilter filter = new IntentFilter(Intent.ACTION_SCREEN_OFF);
            if (Build.VERSION.SDK_INT >= 33) {
                registerReceiver(screen, filter, Context.RECEIVER_NOT_EXPORTED);
            } else {
                registerReceiver(screen, filter);
            }
            manual = true;
        }
        manualWidgetId = id;
    }

    private boolean beginTracking() {
        if (!SpeedWidgetAuto.hasWidgets(this)) {
            return false;
        }
        if (running == this) return true;
        try {
            locationManager = getSystemService(LocationManager.class);
            if (locationManager != null) {
                locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1000L, 0f, this, Looper.getMainLooper());
            }
        } catch (IllegalArgumentException | SecurityException | IllegalStateException e) {
            Log.w("QmWazeSpeedWidget", "GPS fallback unavailable; waiting for Waze", e);
        }

        running = this;
        tick.run();
        if (running != this || !SpeedWidgetAuto.hasWidgets(this)) {
            automatic = false;
            stopManualTracking();
            return false;
        }
        try {
            startWazeEngine(getApplication());
        } catch (RuntimeException | LinkageError e) {
            Log.w("QmWazeSpeedWidget", "Waze could not start for road limits", e);
        }
        return true;
    }

    private void stopManualTracking() {
        if (manual) {
            manual = false;
            manualWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID;
            unregisterReceiver(screen);
        }
        stopIfIdle();
    }

    private void stopIfIdle() {
        if (manual || automatic) return;
        stopForeground(STOP_FOREGROUND_REMOVE);
        endTracking();
        stopSelf();
    }

    private void endTracking() {
        if (running != this) return;
        running = null;
        handler.removeCallbacks(tick);
        if (locationManager != null) {
            try { locationManager.removeUpdates(this); }
            catch (SecurityException | IllegalArgumentException e) { Log.w("QmWazeSpeedWidget", "GPS listener cleanup failed", e); }
            locationManager = null;
        }
        gps = null;
        rendered = null;
        refresh(this);
        scheduleEngineRelease();
    }

    // Morphe inserts the call to Waze's coroutine initializer here.
    private static void startWazeEngine(Application application) {}

    // Morphe binds this to the same regional configuration read by Waze's map.
    private static String readWazeSignStyle() { return null; }

    private static boolean wazeEngineRunning() { return false; }

    private static Object newContinuation(Class<?> continuation, Object emptyContext, Application owner) {
        return Proxy.newProxyInstance(continuation.getClassLoader(), new Class<?>[] { continuation },
                new EngineRequest(emptyContext, owner));
    }

    private static final class EngineRequest implements InvocationHandler {
        final Object emptyContext;
        final Application owner;

        EngineRequest(Object emptyContext, Application owner) {
            this.emptyContext = emptyContext;
            this.owner = owner;
        }

        @Override public Object invoke(Object proxy, Method method, Object[] args) {
            switch (method.getName()) {
                case "getContext": return emptyContext;
                case "resumeWith":
                    engineHandler.post(SpeedWidgetService::scheduleEngineRelease);
                    return null;
                case "toString": return "Waze speed widget initializer";
                case "hashCode": return System.identityHashCode(proxy);
                case "equals": return proxy == args[0];
                default: throw new UnsupportedOperationException(method.getName());
            }
        }
    }

    // Called only when a continuation wins Waze's existing atomic startup gate.
    public static void onWazeEngineInitializing(Object continuation) {
        if (continuation != null && Proxy.isProxyClass(continuation.getClass())
                && Proxy.getInvocationHandler(continuation) instanceof EngineRequest) {
            engineOwner = ((EngineRequest) Proxy.getInvocationHandler(continuation)).owner;
        }
    }

    private static void scheduleEngineRelease() {
        if (engineOwner == null) return;
        engineHandler.removeCallbacks(releaseEngine);
        engineHandler.postDelayed(releaseEngine, ENGINE_IDLE_GRACE_MS);
    }

    private static boolean hasWazeSession(Context context) {
        ActivityManager activities = context.getSystemService(ActivityManager.class);
        for (ActivityManager.AppTask task : activities.getAppTasks()) {
            ActivityManager.RecentTaskInfo info = task.getTaskInfo();
            Intent root = info == null || !info.isRunning ? null : info.baseIntent;
            if (root == null || root.getComponent() == null) continue;
            String name = root.getComponent().getClassName();
            if (name.equals("com.waze.MainActivity") || name.equals("com.waze.FreeMapAppActivity")) return true;
        }
        for (ActivityManager.RunningServiceInfo service : activities.getRunningServices(Integer.MAX_VALUE)) {
            String name = service.service.getClassName();
            if (name.equals("com.waze.car_lib.WazeCarAppService") || name.equals("com.waze.sdk.SdkService")
                    || name.equals("com.waze.BoundService") || name.equals("com.waze.AIDLService")) return true;
        }
        return false;
    }

    private Notification notification() {
        Notification.Builder builder;
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationManager manager = getSystemService(NotificationManager.class);
            manager.createNotificationChannel(new NotificationChannel(CHANNEL, "Waze Speedometer", NotificationManager.IMPORTANCE_LOW));
            builder = new Notification.Builder(this, CHANNEL);
        } else {
            builder = new Notification.Builder(this);
        }
        Intent stop = new Intent(this, SpeedWidgetService.class).setAction(STOP);
        PendingIntent stopAction = PendingIntent.getService(this, 0, stop, PendingIntent.FLAG_IMMUTABLE);
        return builder.setSmallIcon(android.R.drawable.ic_menu_compass)
                .setContentTitle("Waze Speedometer")
                .setContentText("Updating the launcher widget")
                .setOngoing(true)
                .addAction(new Notification.Action.Builder(null, "Stop", stopAction).build())
                .build();
    }

    @Override
    public void onLocationChanged(Location location) {
        gps = location;
        publish(false);
    }

    @Override
    public void onProviderDisabled(String provider) {
        gps = null;
        publish(false);
    }

    @Override
    public void onProviderEnabled(String provider) {}

    @Override
    public void onStatusChanged(String provider, int status, Bundle extras) {}

    private void publish(boolean force) {
        long now = SystemClock.elapsedRealtime();
        boolean gpsReady = isFresh(gps, now);
        boolean engineRunning;
        try { engineRunning = wazeEngineRunning(); }
        catch (RuntimeException | LinkageError error) { engineRunning = false; }
        if (!engineRunning) wazeReading = null;
        Reading reading = engineRunning ? wazeReading : null;
        boolean currentLimit = reading != null && reading.limit > 0 && reading.unit != null;
        String unit = reading == null || reading.unit == null ? defaultUnit() : reading.unit;
        String speed = displaySpeed(reading, gpsReady ? gps : null, unit);
        boolean useUsSign = false;
        if (currentLimit) {
            try {
                useUsSign = "us".equals(readWazeSignStyle());
            } catch (RuntimeException | LinkageError error) {
                // The engine may be shutting down. Wait for a fresh limit and configuration.
                currentLimit = false;
            }
        }
        String limit = currentLimit ? Integer.toString(reading.limit) : UNAVAILABLE;
        String status = UNAVAILABLE.equals(speed) ? "Waiting for GPS" : "";
        String display = speed + "|" + unit + "|" + limit + "|" + status + "|" + useUsSign;
        if (force || !display.equals(rendered)) {
            rendered = display;
            SpeedWidget.render(this, speed, unit, limit, status, useUsSign);
        }
        NavigationWidget.render(this, speed, unit, limit, status, useUsSign, gpsReady, force);
    }

    private static String displaySpeed(Reading reading, Location gps, String unit) {
        if (reading != null && reading.speed >= 0 && reading.unit != null) return Integer.toString(reading.speed);
        if (gps != null && gps.hasSpeed() && gps.getSpeed() >= 0 && Float.isFinite(gps.getSpeed())) {
            return Integer.toString(Math.round(gps.getSpeed() * ("mph".equals(unit) ? 2.2369363f : 3.6f)));
        }
        return UNAVAILABLE;
    }

    private static boolean isFresh(Location fix, long now) {
        if (fix == null || !fix.hasAccuracy() || fix.getAccuracy() > 35) {
            return false;
        }
        long age = now - TimeUnit.NANOSECONDS.toMillis(fix.getElapsedRealtimeNanos());
        return age >= 0 && age <= MAX_FIX_AGE_MS;
    }

    private static String normalizeUnit(String unit) {
        if (unit == null) {
            return null;
        }
        switch (unit.trim().toLowerCase(Locale.ROOT)) {
            case "mph": return "mph";
            case "km/h":
            case "kmh":
            case "kph": return "km/h";
            default: return null;
        }
    }

    private static String defaultUnit() {
        String country = Locale.getDefault().getCountry();
        return "US".equals(country) || "GB".equals(country) ? "mph" : "km/h";
    }

    @Override
    public void onDestroy() {
        if (manual) unregisterReceiver(screen);
        handler.removeCallbacks(endAutomatic);
        endTracking();
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
