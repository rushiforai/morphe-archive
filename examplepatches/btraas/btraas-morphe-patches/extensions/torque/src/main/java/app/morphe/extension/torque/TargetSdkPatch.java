package app.morphe.extension.torque;
import java.util.WeakHashMap;
import java.lang.ref.WeakReference;
import java.util.Map;
import android.view.MotionEvent;
import android.view.RoundedCorner;
import android.preference.PreferenceScreen;
import android.preference.PreferenceGroup;
import android.preference.PreferenceActivity;
import android.preference.Preference;
import android.os.Looper;
import android.os.Handler;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.RectF;
import android.graphics.Paint;
import android.graphics.Rect;
import android.app.Dialog;

import android.app.Activity;
import android.app.Application;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCallback;
import android.bluetooth.BluetoothSocket;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.content.pm.ServiceInfo;
import android.graphics.Color;
import android.graphics.Insets;
import android.location.GpsStatus;
import android.location.LocationManager;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.telephony.TelephonyManager;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.widget.FrameLayout;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Keeps the app working when it targets the latest Android version: foreground services,
 * notification channels, PendingIntent and receiver flags, overlay windows, Bluetooth and
 * edge-to-edge screens.
 */
@SuppressWarnings({"unused", "deprecation"})
public final class TargetSdkPatch {
    private static final String TAG = "morphe: torque";

    private static final String CONNECTION_SERVICE = "org.prowl.torque.comms.TqService";

    /** The id the connection service uses for its notification. */
    private static final int CONNECTION_NOTIFICATION_ID = 5;

    private static final List<String> FULL_SCREEN_ACTIVITIES = Arrays.asList(
            "org.prowl.torque.landing.FrontPage",
            "org.prowl.torque.Torque"
    );

    /** Space kept between the screen edges and what the main screen and the dashboards draw. */
    private static final int SAFE_AREA_MARGIN_DP = 8;

    private static final String STATUS_CHANNEL = "status";
    private static final String ALERTS_CHANNEL = "alerts";

    /** Window types that apps can no longer use for windows over other apps. */
    private static final int[] LEGACY_OVERLAY_TYPES = {
            2002, // TYPE_PHONE
            2003, // TYPE_SYSTEM_ALERT
            2006, // TYPE_SYSTEM_OVERLAY
            2007, // TYPE_PRIORITY_PHONE
            2010, // TYPE_SYSTEM_ERROR
    };
    private static final int TYPE_APPLICATION_OVERLAY = 2038;

    private static volatile Context context;
    private static boolean channelsCreated;
    private static boolean callbacksRegistered;

    /** The connection service while it runs in the foreground, to add location once the app is visible. */
    private static volatile Service connectionService;
    private static volatile Notification connectionNotification;
    private static volatile int connectionNotificationId;
    private static volatile boolean connectionHasLocation;

    private static volatile int startedActivities;

    private TargetSdkPatch() {
    }

    /** Replaced by the patch. */
    public static boolean isPatchIncluded() {
        return false;
    }

    // region Startup

    static void onMainCreated(Activity activity) {
        setContext(activity);
        registerCallbacks(activity.getApplication());
    }

    private static void setContext(Context c) {
        if (context == null && c != null) context = c.getApplicationContext();
    }

    private static synchronized void registerCallbacks(Application application) {
        if (callbacksRegistered) return;
        callbacksRegistered = true;

        application.registerActivityLifecycleCallbacks(new Network.ActivityCallbacks() {
            @Override
            public void onActivityPostCreated(Activity activity, Bundle state) {
                if (Build.VERSION.SDK_INT >= 35) applySystemBarInsets(activity);
            }

            @Override
            public void onActivityResumed(Activity activity) {
                if (Build.VERSION.SDK_INT >= 35) SettingsInsets.applyToSettingsPages(activity);
            }

            @Override
            public void onActivityStarted(Activity activity) {
                startedActivities++;
                // Location is only granted to a foreground service started while the app is visible.
                addLocationToConnectionService();
            }

            @Override
            public void onActivityStopped(Activity activity) {
                startedActivities--;
            }
        });
    }

    // endregion

    // region Edge to edge

    /**
     * Android 15 draws every screen behind the system bars. Moves the app's screens clear of them,
     * and covers the bars with black, as the app's light screens would hide the white bar icons.
     */
    private static void applySystemBarInsets(Activity activity) {
        try {
            if (activity.getWindow() == null) return;
            if (FULL_SCREEN_ACTIVITIES.contains(activity.getClass().getName())) {
                trackSafeArea(activity);
                return;
            }
            SettingsInsets.apply(activity);
        } catch (Exception ex) {
            Log.e(TAG, "Could not apply system bar insets", ex);
        }
    }

    // endregion

    // region Safe area

    /*
     * The main screen and the dashboards draw their background edge to edge, and everything else
     * clear of the camera cutout, the system bars and the screen edges: the safe area.
     */
    private static volatile int safeLeft, safeTop, safeRight, safeBottom, margin;
    private static volatile int windowWidth, windowHeight;
    private static volatile float density = 1;
    private static volatile int topBarLeftPadding, topBarRightPadding;
    private static volatile int gearLeft, gearRight, gearBottom;
    /** Where the gear is drawn, and how far it was moved there, in window coordinates. */
    private static final RectF gearOnScreen = new RectF();
    private static volatile float gearMovedX, gearMovedY;

    // The main screen and the dashboards share these, so each reads its own window as it draws.
    // Their windows also turn without being recreated.
    private static volatile WeakReference<View> mainScreenWindow, dashboardWindow;

    private static void trackSafeArea(Activity activity) {
        View decor = activity.getWindow().getDecorView();
        density = activity.getResources().getDisplayMetrics().density;
        WeakReference<View> window = new WeakReference<>(decor);
        if (activity.getClass().getName().equals("org.prowl.torque.Torque")) {
            dashboardWindow = window;
        } else {
            mainScreenWindow = window;
        }
    }

    /** Reads the safe area of the window that is drawing. */
    private static boolean readSafeArea(WeakReference<View> window) {
        View decor = window == null ? null : window.get();
        WindowInsets insets = decor == null ? null : decor.getRootWindowInsets();
        if (insets == null || decor.getWidth() == 0) {
            windowWidth = 0;
            return false;
        }
        int minimum = Math.round(SAFE_AREA_MARGIN_DP * density);
        Insets bars = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
        margin = minimum;
        safeLeft = Math.max(bars.left, minimum);
        safeTop = Math.max(bars.top, minimum);
        safeRight = Math.max(bars.right, minimum);
        safeBottom = Math.max(bars.bottom, minimum);
        topBarLeftPadding = cornerInset(insets.getRoundedCorner(RoundedCorner.POSITION_TOP_LEFT), 24 * density);
        topBarRightPadding = cornerInset(insets.getRoundedCorner(RoundedCorner.POSITION_TOP_RIGHT), 24 * density);
        // The gear sits in a bottom corner, clear of the bars and the rounded corner but not the cutout.
        Insets systemBars = insets.getInsets(WindowInsets.Type.systemBars());
        gearLeft = Math.max(systemBars.left, cornerClearance(insets.getRoundedCorner(RoundedCorner.POSITION_BOTTOM_LEFT)));
        gearRight = Math.max(systemBars.right, cornerClearance(insets.getRoundedCorner(RoundedCorner.POSITION_BOTTOM_RIGHT)));
        gearBottom = Math.max(systemBars.bottom, Math.max(
                cornerClearance(insets.getRoundedCorner(RoundedCorner.POSITION_BOTTOM_LEFT)),
                cornerClearance(insets.getRoundedCorner(RoundedCorner.POSITION_BOTTOM_RIGHT))));
        windowWidth = decor.getWidth();
        windowHeight = decor.getHeight();
        return true;
    }

    /** How far in a rounded screen corner reaches, a quarter of the way down a bar of the given height. */
    private static int cornerInset(RoundedCorner corner, float barHeight) {
        if (corner == null) return 0;
        float radius = corner.getRadius();
        float y = Math.min(radius, barHeight / 4);
        float above = radius - y;
        return Math.round(radius - (float) Math.sqrt(radius * radius - above * above)) + margin;
    }

    /** How far in a square must sit to keep its corner inside a rounded screen corner, plus the margin. */
    private static int cornerClearance(RoundedCorner corner) {
        int radius = corner == null ? 0 : corner.getRadius();
        return Math.round(radius * (1 - (float) Math.sqrt(0.5))) + margin;
    }

    private static boolean useSafeArea() {
        return Build.VERSION.SDK_INT >= 35 && windowWidth > 0;
    }

    // The main screen keeps its title clear of the camera cutout.

    /** Injection point. Called after the main screen's background is drawn. */
    public static void enterSafeArea(Canvas canvas) {
        if (Build.VERSION.SDK_INT >= 35) readSafeArea(mainScreenWindow);
        if (useSafeArea()) canvas.translate(safeLeft, safeTop);
    }

    /** Injection point. */
    public static float safeWidth(float width) {
        return useSafeArea() ? Math.max(1, width - safeLeft - safeRight) : width;
    }

    /** Injection point. */
    public static float safeHeight(float height) {
        return useSafeArea() ? Math.max(1, height - safeTop - safeBottom) : height;
    }

    /** Injection point. Called at the start of the main screen's onTouchEvent(). */
    public static MotionEvent toSafeArea(MotionEvent event) {
        if (useSafeArea()) event.offsetLocation(-safeLeft, -safeTop);
        return event;
    }

    // The dashboards hide the status bar, so their top bar goes right to the top edge, beside the cutout.
    // Their displays stay clear of it, as it can cover them.

    /**
     * Injection point. Called after the dashboard's background is drawn.
     * Keeps the other pages, which scroll in from the sides, out of the margins.
     */
    public static void enterDashboardArea(Canvas canvas) {
        // The displays use the whole window. Only the top bar, the page dots and the gear keep clear of the edges.
        if (Build.VERSION.SDK_INT >= 35) readSafeArea(dashboardWindow);
        overlayFit.reset();
    }

    /** Injection point. Called as the dashboard starts drawing its pages. */
    public static void clipDashboardPages(Canvas canvas) {
    }

    /** Maps the whole window onto the safe area, for the page dots and the notices drawn after the pages. */
    private static final Matrix overlayFit = new Matrix();

    /** Injection point. Called after the top bar is drawn, before the page dots. */
    public static void enterDashboardOverlay(Canvas canvas) {
        if (!useSafeArea()) return;
        overlayFit.setRectToRect(
                new RectF(0, 0, windowWidth, windowHeight),
                new RectF(safeLeft, safeTop, windowWidth - safeRight, windowHeight - safeBottom),
                Matrix.ScaleToFit.FILL);
        Matrix matrix = canvas.getMatrix();
        matrix.postConcat(overlayFit);
        canvas.setMatrix(matrix);
    }

    private static final int[] savedTopBarWidth = new int[2];
    private static final boolean[] inTopBar = new boolean[2];

    /**
     * Injection point. The dashboard's top bar goes right to the top of the screen, beside the cutout,
     * and spans its full width. Its text and icons stay clear of the rounded corners.
     *
     * @param field 0 when the bar is laid out across the width field, 1 across the height field
     *              (when the dashboard turns its layout for landscape).
     * @return the width the top bar lays out in.
     */
    public static int enterDashboardTopBar(Canvas canvas, Paint paint, int width, int field) {
        if (!useSafeArea()) return width;
        Matrix matrix = canvas.getMatrix();
        // Where Torque would draw the bar on screen, which includes its slide in and out.
        float[] origin = {0, 0, 1, 0};
        matrix.mapPoints(origin, 0, origin, 0, 1);
        matrix.mapVectors(origin, 2, origin, 2, 1);
        // Only a bar drawn upright is moved.
        if (Math.abs(origin[2] - 1) > 0.01f || Math.abs(origin[3]) > 0.01f) return width;

        inTopBar[field] = true;
        savedTopBarWidth[field] = width;
        float slide = origin[1];
        int padding = Math.max(margin, Math.max(topBarLeftPadding, topBarRightPadding));
        Matrix bar = new Matrix();
        bar.setTranslate(padding, slide);
        canvas.setMatrix(bar);

        int barWidth = windowWidth - 2 * padding;
        float barHeight = 24 * density;
        // Torque draws the bar from 0 to its width, so fill the padding at both ends.
        canvas.drawRect(-padding, 0, 0, barHeight, paint);
        canvas.drawRect(barWidth, 0, barWidth + padding, barHeight, paint);
        return barWidth;
    }

    /** Injection point. Called after the top bar is drawn. */
    public static int leaveDashboardTopBar(int width, int field) {
        if (!inTopBar[field]) return width;
        inTopBar[field] = false;
        return savedTopBarWidth[field];
    }

    /** Injection point. */
    public static int dashboardWidth(int width) {
        return width;
    }

    /** Injection point. */
    public static int dashboardHeight(int height) {
        return height;
    }

    /** Injection point. Called at the start of the dashboard surface's onTouchEvent(). */
    public static MotionEvent toDashboardArea(MotionEvent event) {
        if (!useSafeArea()) return event;
        // A touch on the gear goes where the dashboard would have drawn it.
        boolean onGear;
        synchronized (gearOnScreen) {
            onGear = gearOnScreen.contains(event.getX(), event.getY());
            if (onGear) event.offsetLocation(-gearMovedX, -gearMovedY);
        }
        // A touch on a page scaled to fit goes where the layout has it. The top bar and the gear are not scaled.
        if (!onGear && event.getY() > 24 * density) DashboardFit.toLayout(event);
        return event;
    }

    /**
     * Injection point. Replaces Canvas.drawBitmap() for the dashboard's gear,
     * which is drawn in the nearest bottom corner of the screen rather than of the safe area.
     */
    public static void drawGear(Canvas canvas, Bitmap gear, float x, float y, Paint paint) {
        if (!useSafeArea()) {
            canvas.drawBitmap(gear, x, y, paint);
            return;
        }
        Matrix matrix = canvas.getMatrix();
        float[] center = {x + gear.getWidth() / 2f, y + gear.getHeight() / 2f};
        matrix.mapPoints(center);
        float halfWidth = gear.getWidth() / 2f, halfHeight = gear.getHeight() / 2f;
        float targetX = center[0] < windowWidth / 2f
                ? gearLeft + halfWidth
                : windowWidth - gearRight - halfWidth;
        float targetY = windowHeight - gearBottom - halfHeight;
        float movedX = targetX - center[0], movedY = targetY - center[1];
        // Touches are tested where the dashboard has the gear, without the overlay's fit.
        float[] laidOut = {center[0], center[1]};
        Matrix unfit = new Matrix();
        if (overlayFit.invert(unfit)) unfit.mapPoints(laidOut);
        synchronized (gearOnScreen) {
            gearOnScreen.set(targetX - halfWidth, targetY - halfHeight, targetX + halfWidth, targetY + halfHeight);
            gearMovedX = targetX - laidOut[0];
            gearMovedY = targetY - laidOut[1];
        }
        matrix.postTranslate(movedX, movedY);
        canvas.save();
        canvas.setMatrix(matrix);
        canvas.drawBitmap(gear, x, y, paint);
        canvas.restore();
    }

    /** Injection point. The dashboard's background still fills the whole window. */
    public static float windowWidth(float width) {
        return useSafeArea() ? windowWidth : width;
    }

    /** Injection point. */
    public static float windowHeight(float height) {
        return useSafeArea() ? windowHeight : height;
    }

    // endregion

    // region Services

    /** Injection point. Replaces Context.startService(). */
    public static ComponentName startService(Context caller, Intent intent) {
        setContext(caller);
        ComponentName component = intent.getComponent();
        try {
            if (Build.VERSION.SDK_INT >= 26 && component != null
                    && CONNECTION_SERVICE.equals(component.getClassName())) {
                // Background services are stopped after a minute. The service starts the foreground
                // as soon as it is started, see onConnectionServiceStarted().
                return caller.startForegroundService(intent);
            }
            return caller.startService(intent);
        } catch (IllegalStateException | SecurityException ex) {
            // Services can no longer be started while the app is in the background.
            Log.w(TAG, "Could not start service " + component, ex);
            return null;
        }
    }

    /** Injection point. Called at the start of the connection service's onStartCommand(). */
    public static void onConnectionServiceStarted(Service service) {
        setContext(service);
        if (connectionService == service && connectionNotification != null) return;

        Context c = service.getApplicationContext();
        Intent launch = c.getPackageManager().getLaunchIntentForPackage(c.getPackageName());
        PendingIntent open = launch == null ? null : PendingIntent.getActivity(c, 0, launch, PendingIntent.FLAG_IMMUTABLE);

        // The service shows its own notification a few seconds later. Android needs one at once.
        Notification notification = new Notification.Builder(c)
                .setSmallIcon(c.getApplicationInfo().icon)
                .setContentTitle(c.getApplicationInfo().loadLabel(c.getPackageManager()))
                .setContentIntent(open)
                .setOngoing(true)
                .build();
        startForeground(service, CONNECTION_NOTIFICATION_ID, notification);
    }

    /** Injection point. Replaces Service.startForeground(int, Notification). */
    public static void startForeground(Service service, int id, Notification notification) {
        setContext(service);
        notification = withChannel(service, notification, STATUS_CHANNEL);

        if (Build.VERSION.SDK_INT < 34) {
            service.startForeground(id, notification);
            return;
        }

        if (!CONNECTION_SERVICE.equals(service.getClass().getName())) {
            // The floating gauges, which show over other apps.
            startForegroundSafely(service, id, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
            return;
        }

        connectionService = service;
        connectionNotification = notification;
        connectionNotificationId = id;
        connectionHasLocation = false;

        int device = ServiceInfo.FOREGROUND_SERVICE_TYPE_CONNECTED_DEVICE;
        if (hasLocationPermission(service)
                && startForegroundSafely(service, id, notification, device | ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION)) {
            connectionHasLocation = true;
            return;
        }
        startForegroundSafely(service, id, notification, device);
    }

    private static boolean startForegroundSafely(Service service, int id, Notification notification, int type) {
        try {
            service.startForeground(id, notification, type);
            return true;
        } catch (RuntimeException ex) {
            // SecurityException, or ForegroundServiceStartNotAllowedException in the background.
            Log.w(TAG, "Could not start foreground service " + service.getClass().getName() + " as type " + type, ex);
            return false;
        }
    }

    private static void addLocationToConnectionService() {
        Service service = connectionService;
        Notification notification = connectionNotification;
        if (Build.VERSION.SDK_INT < 34 || service == null || notification == null || connectionHasLocation) return;
        if (!hasLocationPermission(service)) return;

        if (startForegroundSafely(service, connectionNotificationId, notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_CONNECTED_DEVICE | ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION)) {
            connectionHasLocation = true;
        }
    }

    private static boolean hasLocationPermission(Context c) {
        return c.checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                || c.checkSelfPermission(android.Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    /**
     * Injection point. Replaces Method.invoke() in the connection service,
     * which starts the foreground by reflection.
     */
    public static Object invoke(Method method, Object receiver, Object[] args)
            throws IllegalAccessException, InvocationTargetException {
        if (receiver instanceof Service && args != null && args.length == 2
                && args[1] instanceof Notification && "startForeground".equals(method.getName())) {
            startForeground((Service) receiver, (Integer) args[0], (Notification) args[1]);
            return null;
        }
        return method.invoke(receiver, args);
    }

    // endregion

    // region Notifications

    /** Injection point. Replaces NotificationManager.notify(int, Notification). */
    public static void notify(NotificationManager manager, int id, Notification notification) {
        Context c = context != null ? context : Network.context();
        if (c != null) {
            boolean ongoing = (notification.flags & Notification.FLAG_ONGOING_EVENT) != 0;
            notification = withChannel(c, notification, ongoing ? STATUS_CHANNEL : ALERTS_CHANNEL);
        }
        manager.notify(id, notification);
    }

    /** Notifications without a channel are no longer shown. */
    private static Notification withChannel(Context c, Notification notification, String channel) {
        if (Build.VERSION.SDK_INT < 26 || notification.getChannelId() != null) return notification;
        try {
            createChannels(c);
            return Notification.Builder.recoverBuilder(c, notification).setChannelId(channel).build();
        } catch (Exception ex) {
            Log.e(TAG, "Could not set the notification channel", ex);
            return notification;
        }
    }

    private static synchronized void createChannels(Context c) {
        if (channelsCreated) return;
        NotificationManager manager = c.getSystemService(NotificationManager.class);
        NotificationChannel status = new NotificationChannel(STATUS_CHANNEL, "Connection status", NotificationManager.IMPORTANCE_LOW);
        status.setShowBadge(false);
        manager.createNotificationChannel(status);
        manager.createNotificationChannel(new NotificationChannel(ALERTS_CHANNEL, "Alerts", NotificationManager.IMPORTANCE_DEFAULT));
        channelsCreated = true;
    }

    // endregion

    // region Intents and receivers

    /** Injection point. Replaces PendingIntent.getActivity(). */
    public static PendingIntent getActivity(Context c, int requestCode, Intent intent, int flags) {
        return PendingIntent.getActivity(c, requestCode, intent, immutable(flags));
    }

    /** Injection point. Replaces PendingIntent.getService(). */
    public static PendingIntent getService(Context c, int requestCode, Intent intent, int flags) {
        return PendingIntent.getService(c, requestCode, intent, immutable(flags));
    }

    /**
     * Injection point. Replaces PendingIntent.getBroadcast(), which the app uses to ask for USB
     * access. The system adds the device to the intent, so it stays mutable, which needs an explicit intent.
     */
    public static PendingIntent getBroadcast(Context c, int requestCode, Intent intent, int flags) {
        if (intent.getComponent() == null && intent.getPackage() == null) intent.setPackage(c.getPackageName());
        if ((flags & (PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_MUTABLE)) == 0 && Build.VERSION.SDK_INT >= 31) {
            flags |= PendingIntent.FLAG_MUTABLE;
        }
        return PendingIntent.getBroadcast(c, requestCode, intent, flags);
    }

    private static int immutable(int flags) {
        if ((flags & (PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_MUTABLE)) == 0) flags |= PendingIntent.FLAG_IMMUTABLE;
        return flags;
    }

    /**
     * Injection point. Replaces Context.registerReceiver(), which must now say whether other apps
     * can send to the receiver. They could before, so they still can.
     */
    public static Intent registerReceiver(Context c, BroadcastReceiver receiver, IntentFilter filter) {
        if (Build.VERSION.SDK_INT >= 26) return c.registerReceiver(receiver, filter, Context.RECEIVER_EXPORTED);
        return c.registerReceiver(receiver, filter);
    }

    // endregion

    // region Windows

    /** Injection point. Replaces WindowManager.addView(). */
    public static void addView(WindowManager manager, View view, ViewGroup.LayoutParams params) {
        manager.addView(view, overlayParams(params));
    }

    /** Injection point. Replaces WindowManager.updateViewLayout(). */
    public static void updateViewLayout(WindowManager manager, View view, ViewGroup.LayoutParams params) {
        manager.updateViewLayout(view, overlayParams(params));
    }

    private static ViewGroup.LayoutParams overlayParams(ViewGroup.LayoutParams params) {
        if (params instanceof WindowManager.LayoutParams) {
            WindowManager.LayoutParams window = (WindowManager.LayoutParams) params;
            for (int type : LEGACY_OVERLAY_TYPES) {
                if (window.type == type) {
                    window.type = TYPE_APPLICATION_OVERLAY;
                    break;
                }
            }
        }
        return params;
    }

    // endregion

    // region Device

    /**
     * Injection point. Replaces TelephonyManager.getDeviceId(), which apps can no longer read.
     * Web upload sends a hash of it to tell phones apart, so this returns another fixed id.
     */
    public static String getDeviceId(TelephonyManager telephony) {
        try {
            return telephony.getDeviceId();
        } catch (SecurityException ex) {
            Context c = context != null ? context : Network.context();
            return c == null ? null : Settings.Secure.getString(c.getContentResolver(), Settings.Secure.ANDROID_ID);
        }
    }

    /**
     * Injection point. Replaces BluetoothAdapter.enable(), which no longer works.
     * Asks the user instead, while the app is on screen.
     */
    public static boolean enableBluetooth(BluetoothAdapter adapter) {
        if (Build.VERSION.SDK_INT < 33) {
            try {
                return adapter.enable();
            } catch (SecurityException ex) {
                Log.w(TAG, "Could not turn on Bluetooth", ex);
                return false;
            }
        }

        Context c = context != null ? context : Network.context();
        if (c == null || startedActivities <= 0) return false;
        try {
            c.startActivity(new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            return true;
        } catch (Exception ex) {
            Log.w(TAG, "Could not ask to turn on Bluetooth", ex);
            return false;
        }
    }

    // Bluetooth calls that need the Bluetooth permissions, which the user may not have granted yet.
    // They threw nothing before, so the app does not catch the SecurityException and would close.

    /** Injection point. */
    public static Set<BluetoothDevice> getBondedDevices(BluetoothAdapter adapter) {
        try {
            return adapter.getBondedDevices();
        } catch (SecurityException ex) {
            logMissingBluetoothPermission(ex);
            return Collections.emptySet();
        }
    }

    /** Injection point. */
    public static String getAdapterAddress(BluetoothAdapter adapter) {
        try {
            return adapter.getAddress();
        } catch (SecurityException ex) {
            logMissingBluetoothPermission(ex);
            return null;
        }
    }

    /** Injection point. */
    public static String getName(BluetoothDevice device) {
        try {
            return device.getName();
        } catch (SecurityException ex) {
            logMissingBluetoothPermission(ex);
            return device.getAddress();
        }
    }

    /** Injection point. */
    public static boolean isDiscovering(BluetoothAdapter adapter) {
        try {
            return adapter.isDiscovering();
        } catch (SecurityException ex) {
            logMissingBluetoothPermission(ex);
            return false;
        }
    }

    /** Injection point. */
    public static boolean cancelDiscovery(BluetoothAdapter adapter) {
        try {
            return adapter.cancelDiscovery();
        } catch (SecurityException ex) {
            logMissingBluetoothPermission(ex);
            return false;
        }
    }

    /** Injection point. */
    public static boolean startLeScan(BluetoothAdapter adapter, BluetoothAdapter.LeScanCallback callback) {
        try {
            return adapter.startLeScan(callback);
        } catch (SecurityException ex) {
            logMissingBluetoothPermission(ex);
            return false;
        }
    }

    /** Injection point. */
    public static void stopLeScan(BluetoothAdapter adapter, BluetoothAdapter.LeScanCallback callback) {
        try {
            adapter.stopLeScan(callback);
        } catch (SecurityException ex) {
            logMissingBluetoothPermission(ex);
        }
    }

    /** Injection point. A failed connection, which the app retries. */
    public static BluetoothSocket createRfcommSocketToServiceRecord(BluetoothDevice device, UUID uuid) throws IOException {
        try {
            return device.createRfcommSocketToServiceRecord(uuid);
        } catch (SecurityException ex) {
            throw missingBluetoothPermission(ex);
        }
    }

    /** Injection point. */
    public static BluetoothSocket createInsecureRfcommSocketToServiceRecord(BluetoothDevice device, UUID uuid)
            throws IOException {
        try {
            return device.createInsecureRfcommSocketToServiceRecord(uuid);
        } catch (SecurityException ex) {
            throw missingBluetoothPermission(ex);
        }
    }

    /** Injection point. */
    public static void connect(BluetoothSocket socket) throws IOException {
        try {
            socket.connect();
        } catch (SecurityException ex) {
            throw missingBluetoothPermission(ex);
        }
    }

    /** Injection point. Returns null, as Android does when it cannot connect. */
    public static BluetoothGatt connectGatt(BluetoothDevice device, Context c, boolean autoConnect,
                                            BluetoothGattCallback callback) {
        try {
            return device.connectGatt(c, autoConnect, callback);
        } catch (SecurityException ex) {
            logMissingBluetoothPermission(ex);
            return null;
        }
    }

    private static IOException missingBluetoothPermission(SecurityException ex) {
        logMissingBluetoothPermission(ex);
        return new IOException("Bluetooth permission not granted", ex);
    }

    private static void logMissingBluetoothPermission(SecurityException ex) {
        Log.w(TAG, "Bluetooth permission not granted: " + ex.getMessage());
    }

    /**
     * Injection point. Apps that target Android 12 can no longer listen for the old GPS status,
     * which throws. The app starts GPS only after this call, so it must not throw.
     * The satellite counts are no longer shown.
     */
    public static boolean addGpsStatusListener(LocationManager manager, GpsStatus.Listener listener) {
        try {
            return manager.addGpsStatusListener(listener);
        } catch (RuntimeException ex) {
            Log.w(TAG, "GPS satellite status is not available: " + ex);
            return false;
        }
    }

    /** Injection point. */
    public static void removeGpsStatusListener(LocationManager manager, GpsStatus.Listener listener) {
        try {
            manager.removeGpsStatusListener(listener);
        } catch (RuntimeException ignored) {
        }
    }

    /** Injection point. */
    public static GpsStatus getGpsStatus(LocationManager manager, GpsStatus status) {
        try {
            return manager.getGpsStatus(status);
        } catch (RuntimeException ex) {
            return status;
        }
    }

    /** Injection point. Replaces BluetoothAdapter.disable(), which no longer works. */
    public static boolean disableBluetooth(BluetoothAdapter adapter) {
        if (Build.VERSION.SDK_INT >= 33) return false;
        try {
            return adapter.disable();
        } catch (SecurityException ex) {
            return false;
        }
    }

    // endregion
}
