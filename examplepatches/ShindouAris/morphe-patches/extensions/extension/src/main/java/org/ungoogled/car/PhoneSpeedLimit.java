package org.ungoogled.car;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.os.Bundle;
import android.view.Display;
import android.view.View;
import android.widget.FrameLayout;

/** Shows Waze Mod's speedometer and upcoming alerts in Maps' foreground window. */
public final class PhoneSpeedLimit implements Application.ActivityLifecycleCallbacks {
    private static final String MAPS_ACTIVITY = "com.google.android.maps.MapsActivity";
    private static final String ENABLED = "phone_speed_limit";
    private static final String POSITION = "phone_speed_limit_position";
    private static final String STYLE = "phone_speed_limit_style";
    private static final String SIZE = "phone_speed_limit_size";
    private static final String ALERT_RAIL = "phone_alert_rail";
    private static final String ALERT_SCALE = "phone_alert_scale";
    static final String AUTO_START_WAZE = "phone_auto_start_waze";
    static final String MUTE_BACKGROUND_WAZE = "phone_mute_background_waze";
    public static final String[] POSITION_LABELS = {"Top left", "Top right", "Bottom left", "Bottom right"};
    private static boolean installed;
    private Activity maps;
    private PhoneOverlay session;
    private WazeModClient client;
    private static final WazeModClient.Listener NO_OVERLAY = new WazeModClient.Listener() {
        @Override public void onData(WazeData snapshot) { }
        @Override public void onAccessNeeded(android.content.Intent request) { }
    };

    private PhoneSpeedLimit() { }

    public static boolean enabled(Context context) {
        return WazeModSource.preferences(context).getBoolean(ENABLED, true);
    }

    public static void setEnabled(Context context, boolean enabled) {
        WazeModSource.preferences(context).edit().putBoolean(ENABLED, enabled).apply();
    }

    public static int position(Context context) {
        int value = WazeModSource.preferences(context).getInt(POSITION, 0);
        return value >= 0 && value < POSITION_LABELS.length ? value : 0;
    }

    public static void setPosition(Context context, int value) {
        PhoneOverlay.resetSpeedPosition(WazeModSource.preferences(context).edit().putInt(POSITION, value)).apply();
    }

    public static int style(Context context) {
        int value = WazeModSource.preferences(context).getInt(STYLE, OverlaySettings.STYLE_SIGNS);
        return value == OverlaySettings.STYLE_DIAL || value == OverlaySettings.STYLE_BADGE
                || value == OverlaySettings.STYLE_INTEGRATED
                ? value : OverlaySettings.STYLE_SIGNS;
    }

    public static void setStyle(Context context, int value) {
        WazeModSource.preferences(context).edit().putInt(STYLE, value).apply();
    }

    public static int size(Context context) {
        int[] sizes = OverlaySettings.SCALES;
        int value = WazeModSource.preferences(context).getInt(SIZE, 100);
        return Math.max(sizes[0], Math.min(sizes[sizes.length - 1], value));
    }

    public static void setSize(Context context, int value) {
        WazeModSource.preferences(context).edit().putInt(SIZE, value).apply();
    }

    public static boolean alertRail(Context context) {
        return WazeModSource.preferences(context).getBoolean(ALERT_RAIL, true);
    }

    public static void setAlertRail(Context context, boolean enabled) {
        WazeModSource.preferences(context).edit().putBoolean(ALERT_RAIL, enabled).apply();
    }

    public static int alertScale(Context context) {
        return OverlaySettings.clampAlertScale(WazeModSource.preferences(context)
                .getInt(ALERT_SCALE, OverlaySettings.DEFAULT_ALERT_SCALE));
    }

    public static void setAlertScale(Context context, int value) {
        WazeModSource.preferences(context).edit().putInt(ALERT_SCALE, OverlaySettings.clampAlertScale(value)).apply();
    }

    public static boolean autoStartWaze(Context context) {
        return WazeModSource.preferences(context).getBoolean(AUTO_START_WAZE, true);
    }

    public static void setAutoStartWaze(Context context, boolean enabled) {
        WazeModSource.preferences(context).edit().putBoolean(AUTO_START_WAZE, enabled).apply();
    }

    public static boolean muteBackgroundWaze(Context context) {
        return WazeModSource.preferences(context).getBoolean(MUTE_BACKGROUND_WAZE, false);
    }

    public static void setMuteBackgroundWaze(Context context, boolean enabled) {
        WazeModSource.preferences(context).edit().putBoolean(MUTE_BACKGROUND_WAZE, enabled).apply();
    }

    public static void install(Context context) {
        if (installed) return;
        if (context.getApplicationContext() instanceof Application) {
            Application app = (Application) context.getApplicationContext();
            app.registerActivityLifecycleCallbacks(new PhoneSpeedLimit());
            installed = true;
        }
    }

    @Override public void onActivityResumed(Activity activity) {
        if (!MAPS_ACTIVITY.equals(activity.getClass().getName())
                || activity.getWindowManager().getDefaultDisplay().getDisplayId() != Display.DEFAULT_DISPLAY
                || maps == activity) return;
        closeSession();
        boolean overlay = enabled(activity);
        if (!overlay && (!autoStartWaze(activity) || !WazeModSource.isWaze(WazeModSource.host(activity)))) return;
        maps = activity;
        View decor = activity.getWindow().getDecorView();
        if (overlay && decor instanceof FrameLayout) session = new PhoneOverlay(activity, (FrameLayout) decor);
        client = new WazeModClient(activity, session != null ? session : NO_OVERLAY, true);
        client.connect();
    }

    private void closeSession() {
        if (client != null) client.close();
        if (session != null) session.close();
        client = null;
        session = null;
        maps = null;
    }

    @Override public void onActivityPaused(Activity activity) {
        if (activity == maps && !activity.isInPictureInPictureMode()) closeSession();
    }

    @Override public void onActivityCreated(Activity activity, Bundle state) { }
    @Override public void onActivityStarted(Activity activity) { }
    @Override public void onActivityStopped(Activity activity) { if (activity == maps) closeSession(); }
    @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) { }
    @Override public void onActivityDestroyed(Activity activity) { if (activity == maps) closeSession(); }
}
