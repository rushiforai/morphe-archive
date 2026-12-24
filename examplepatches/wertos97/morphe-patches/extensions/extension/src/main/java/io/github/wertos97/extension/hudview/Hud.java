package io.github.wertos97.extension.hudview;

import android.app.Activity;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import io.github.wertos97.extension.BuildConfig;

/**
 * Entry points called by the smali hooks that this patch injects into Waze.
 * Every method swallows Throwable: the HUD must never be able to crash Waze.
 */
public final class Hud {
    private static final String TAG = "HudView";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private Hud() {
    }

    /** Version of the patch bundle compiled into this extension, e.g. 1.0.0+build.57. */
    public static String version() {
        return BuildConfig.BUNDLE_VERSION;
    }

    /** Diagnostic hook: logs Lua skin resources Waze asks its native loader for. */
    public static void logSkinLoad(String name) {
        try {
            if (name != null && (name.contains(".lua") || name.contains("skin_values") || name.contains("skin_structure"))) {
                Log.i(TAG, "Waze loadSkinJNI requested: " + name);
            } else if (name != null && (name.contains("permanent_hazard_speed_bumps")
                    || name.contains("bigpin_traffic_light") || name.contains("rm_railroad"))) {
                Log.i(TAG, "Waze loadSkinJNI icon requested: " + name);
            }
        } catch (Throwable ignored) {
        }
    }

    /** Synchronous crash-recovery hook run from WazeMobileApplication.onCreate() first. */
    public static void earlyRestore(Context context) {
        try {
            HudController.earlyRestore(context);
        } catch (Throwable t) {
            Log.e(TAG, "earlyRestore failed", t);
        }
    }

    /** Runs at LaunchActivity.onCreate() start; restores persisted Waze config before map init. */
    public static void launchRestore(Context context) {
        try {
            HudController.launchRestore(context);
        } catch (Throwable t) {
            Log.e(TAG, "launchRestore failed", t);
        }
    }

    public static void attach(final Activity activity) {
        MAIN.post(new Runnable() {
            @Override
            public void run() {
                try {
                    HudController.attach(activity);
                } catch (Throwable t) {
                    Log.e(TAG, "attach failed", t);
                }
            }
        });
    }

    /** Native Button Pack button click callback; toggles HUD mode. */
    public static void toggleHud() {
        MAIN.post(new Runnable() {
            @Override
            public void run() {
                try {
                    HudController.toggle();
                } catch (Throwable t) {
                    Log.e(TAG, "toggleHud failed", t);
                }
            }
        });
    }

    // ------------------------------------------------------------------ Waze route/viewport callbacks

    public static void onNavigationState(final boolean active, final int code) {
        safe("onNavigationState", new Action() {
            @Override
            public void run() {
                NavStore.get().onNavigationState(active, code);
                HudController.onWazeNavigationState(active);
            }
        });
    }

    public static void onRouteGeometry(final byte[] data) {
        safe("onRouteGeometry", new Action() {
            @Override
            public void run() {
                NavStore.get().onRouteGeometry(data);
            }
        });
    }

    public static void onNavigationRoute(final byte[] data) {
        safe("onNavigationRoute", new Action() {
            @Override
            public void run() {
                NavStore.get().onNavigationRoute(data);
            }
        });
    }

    /**
     * Rewrites Waze's MapContent while HUD is open so map report/tile alert pins are
     * limited to the active route; outside HUD the original MapContent is returned.
     */
    public static Object rewriteMapContent(Object mapContent) {
        try {
            if (mapContent == null || !HudController.isHudOpen()) return mapContent;
            Object additional = Proto.invoke(mapContent, "getAdditionalContent");
            if (additional == null) return mapContent;
            Object addBuilder = Proto.invoke(additional, "toBuilder");
            if (addBuilder == null) return mapContent;
            boolean changed = false;
            if (Proto.invokeBool(additional, "hasShowRealtimeAlerts")) {
                Object ra = Proto.invoke(additional, "getShowRealtimeAlerts");
                Object raBuilder = Proto.invoke(ra, "toBuilder");
                Proto.invoke(raBuilder, "setShowAlertsOnRouteOnly",
                        new Class<?>[]{boolean.class}, Boolean.TRUE);
                Object raNew = Proto.invoke(raBuilder, "build");
                Proto.invoke(addBuilder, "setShowRealtimeAlerts",
                        new Class<?>[]{ra.getClass()}, raNew);
                changed = true;
            }
            if (Proto.invokeBool(additional, "hasTileAlerts")) {
                Object ta = Proto.invoke(additional, "getTileAlerts");
                Object taBuilder = Proto.invoke(ta, "toBuilder");
                boolean disableAerial = Proto.invokeBool(ta, "getDisableAerialRadiusTrafficLights");
                Proto.invoke(taBuilder, "setShowAlertsOnRouteOnly",
                        new Class<?>[]{boolean.class}, Boolean.TRUE);
                Proto.invoke(taBuilder, "setDisableAerialRadiusTrafficLights",
                        new Class<?>[]{boolean.class}, Boolean.valueOf(disableAerial));
                Object taNew = Proto.invoke(taBuilder, "build");
                Proto.invoke(addBuilder, "setTileAlerts",
                        new Class<?>[]{ta.getClass()}, taNew);
                changed = true;
            }
            if (!changed) return mapContent;
            Object addNew = Proto.invoke(addBuilder, "build");
            Object mapBuilder = Proto.invoke(mapContent, "toBuilder");
            Proto.invoke(mapBuilder, "setAdditionalContent",
                    new Class<?>[]{addNew.getClass()}, addNew);
            return Proto.invoke(mapBuilder, "build");
        } catch (Throwable t) {
            Log.w(TAG, "rewriteMapContent failed", t);
            return mapContent;
        }
    }

    public static void onMapVisibleAreaChanged(final byte[] data) {
        safe("onMapVisibleAreaChanged", new Action() {
            @Override
            public void run() {
                HudMapCamera.get().update(data);
            }
        });
    }

    private interface Action {
        void run() throws Exception;
    }

    private static void safe(String name, Action action) {
        try {
            action.run();
            HudController.onStateChanged();
        } catch (Throwable t) {
            Log.e(TAG, name + " failed", t);
        }
    }
}
