package io.github.wertos97.extension.hudview;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.window.OnBackInvokedCallback;
import android.window.OnBackInvokedDispatcher;
import android.widget.FrameLayout;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Tracks Waze's activity, switches the native map to the HUD palette/UI-hidden
 * mode, hosts the black cover + arrival overlay and restores everything on Back.
 */
final class HudController {
    private static final String TAG = "HudView";
    private static final String VIEW_TAG = "hudview_view";
    private static final String ACTION_DEBUG_ROUTE = "io.github.wertos97.hudview.DEBUG_ROUTE";
    /** Clearly marked dev-only adb trigger for synthetic route validation; inert unless broadcast. */
    private static final boolean DEBUG_ROUTE_INJECTION = true;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final long TICK_MS = 1000L;
    private static final AtomicBoolean STATE_POSTED = new AtomicBoolean(false);

    private static WeakReference<Activity> activityRef;
    private static WeakReference<Activity> windowActivityRef;
    private static WeakReference<View> rootRef;
    private static HudView hudView;
    private static volatile boolean hudOpen;
    private static boolean transitioning;
    private static boolean windowModified;
    private static float savedBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE;
    private static int savedSystemUiVisibility;
    private static int savedBarsBehavior = WindowInsetsController.BEHAVIOR_DEFAULT;
    private static boolean debugReceiverRegistered;
    private static OnBackInvokedDispatcher backDispatcher;
    private static OnBackInvokedCallback backCallback;
    private static int tickCount;
    private static boolean navigationWasActive;

    private static final Runnable TICK = new Runnable() {
        @Override
        public void run() {
            if (!hudOpen) return;
            try {
                Activity activity = liveActivity();
                if (activity != null) {
                    Context app = activity.getApplicationContext();
                    if ((++tickCount % 5) == 0) HudSkin.debugCheckActive(app);
                    ViewGroup root = contentRoot(activity);
                    if (root != null) {
                        if (hudView == null || hudView.getParent() != root) {
                            ensureHudView(activity, root);
                        }
                        applyMirror(root, HudSettings.mirror());
                        if (hudView != null) hudView.onStateChanged();
                    }
                    HudWazeUi.enforce(activity);
                }
            } catch (Throwable t) {
                Log.e(TAG, "HUD tick failed", t);
            }
            if (hudOpen) MAIN.postDelayed(this, TICK_MS);
        }
    };

    private HudController() {
    }

    static void onStateChanged() {
        if (!STATE_POSTED.compareAndSet(false, true)) return;
        MAIN.post(new Runnable() {
            @Override
            public void run() {
                STATE_POSTED.set(false);
                try {
                    if (hudView != null) hudView.onStateChanged();
                } catch (Throwable t) {
                    Log.e(TAG, "state update failed", t);
                }
            }
        });
    }

    static boolean isHudOpen() {
        return hudOpen;
    }

    private static Activity liveActivity() {
        Activity activity = activityRef == null ? null : activityRef.get();
        if (activity == null || activity.isFinishing()) return null;
        if (Build.VERSION.SDK_INT >= 17 && activity.isDestroyed()) return null;
        return activity;
    }

    private static ViewGroup contentRoot(Activity activity) {
        if (activity == null) return null;
        try {
            View v = activity.findViewById(android.R.id.content);
            return v instanceof ViewGroup ? (ViewGroup) v : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void applyMirror(View root, boolean mirror) {
        if (root == null) return;
        try {
            if (mirror) {
                root.setPivotX(root.getWidth() * 0.5f);
                root.setPivotY(root.getHeight() * 0.5f);
                root.setScaleY(-1f);
            } else if (root.getScaleY() != 1f) {
                root.setScaleY(1f);
            }
        } catch (Throwable t) {
            Log.e(TAG, "applyMirror failed", t);
        }
    }

    private static void resetMirror(View root) {
        if (root == null) return;
        try {
            root.setScaleY(1f);
        } catch (Throwable ignored) {
        }
    }

    /** Runs synchronously from WazeMobileApplication.onCreate() before Waze initializes its native map. */
    static void earlyRestore(Context context) {
        if (context == null) return;
        try {
            Context app = context.getApplicationContext();
            if (!isMainProcess(app)) return;
            if (!hudOpen) {
                HudSkin.restoreIfNeeded(app);
            }
        } catch (Throwable t) {
            Log.e(TAG, "earlyRestore failed", t);
        }
    }

    /** Runs at LaunchActivity.onCreate() start; restores persisted Waze config after a crash. */
    static void launchRestore(Context context) {
        if (context == null) return;
        try {
            Context app = context.getApplicationContext();
            if (!isMainProcess(app)) return;
            if (!hudOpen) {
                HudSkin.restoreIfNeeded(app);
                HudIcons.ensureOriginals(app);
                HudMapLayers.restoreIfNeeded(app);
                HudMapScheme.exit(app);
                HudNightMode.exit(app);
            }
        } catch (Throwable t) {
            Log.e(TAG, "launchRestore failed", t);
        }
    }

    private static boolean isMainProcess(Context context) {
        try {
            String current = Build.VERSION.SDK_INT >= 28 ? android.app.Application.getProcessName() : null;
            if (current == null) {
                current = context.getApplicationInfo().processName;
            }
            return current == null || current.equals(context.getPackageName());
        } catch (Throwable ignored) {
            return true;
        }
    }

    /** Called on the main thread by Hud.attach() after Waze's MainActivity.onCreate()/onResume(). */
    static void attach(Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        activityRef = new WeakReference<>(activity);
        Context appContext = activity.getApplicationContext();
        HudPackButton.setContext(appContext);
        HudSettings.init(appContext);
        registerDebugReceiver(appContext);

        if (!hudOpen) {
            try {
                HudSkin.restoreIfNeeded(appContext);
            } catch (Throwable t) {
                Log.e(TAG, "HudSkin restoreIfNeeded failed", t);
            }
            try {
                HudIcons.ensureOriginals(appContext);
            } catch (Throwable t) {
                Log.e(TAG, "HudIcons ensureOriginals failed", t);
            }
            try {
                HudMapLayers.restoreIfNeeded(appContext);
            } catch (Throwable t) {
                Log.e(TAG, "HudMapLayers restoreIfNeeded failed", t);
            }
            try {
                HudMapScheme.exit(appContext);
            } catch (Throwable t) {
                Log.e(TAG, "HudMapScheme exit failed", t);
            }
            try {
                HudNightMode.exit(appContext);
            } catch (Throwable t) {
                Log.e(TAG, "HudNightMode exit failed", t);
            }
        } else {
            ViewGroup root = contentRoot(activity);
            if (root != null) {
                rootRef = new WeakReference<>(root);
                ensureHudView(activity, root);
                applyWindow(activity);
                applyMirror(root, HudSettings.mirror());
                scheduleTick();
            }
        }
        Log.i(TAG, "attach: patch=" + Hud.version() + " activity=" + activity.getClass().getName()
                + " hudOpen=" + hudOpen);
    }

    /** Called from the native Button Pack button injected into Waze's Compose UI. */
    static void toggle() {
        if (transitioning) return;
        Activity activity = liveActivity();
        if (activity == null) {
            Log.w(TAG, "HUD toggle ignored: no live activity");
            return;
        }
        if (hudOpen) disable(activity);
        else enable(activity);
    }

    private static void ensureHudView(final Activity activity, ViewGroup root) {
        if (root == null) return;
        if (hudView != null && hudView.getParent() == root) {
            hudView.bringToFront();
            return;
        }
        if (hudView != null) {
            hudView.stopTicking();
            ViewParent oldParent = hudView.getParent();
            if (oldParent instanceof ViewGroup) {
                try {
                    ((ViewGroup) oldParent).removeView(hudView);
                } catch (Throwable ignored) {
                }
            }
            hudView = null;
        }
        HudView view = new HudView(activity, new Runnable() {
            @Override
            public void run() {
                MAIN.post(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            closeHud();
                        } catch (Throwable t) {
                            Log.e(TAG, "HUD close callback failed", t);
                        }
                    }
                });
            }
        });
        view.setTag(VIEW_TAG);
        root.addView(view, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        view.bringToFront();
        hudView = view;
    }

    private static void removeHudView() {
        if (hudView == null) return;
        try {
            hudView.stopTicking();
            ViewParent parent = hudView.getParent();
            if (parent instanceof ViewGroup) {
                ((ViewGroup) parent).removeView(hudView);
            }
        } catch (Throwable t) {
            Log.e(TAG, "removeHudView failed", t);
        }
        hudView = null;
    }

    private static void enable(final Activity activity) {
        if (activity == null || activity.isFinishing() || transitioning) return;
        final ViewGroup root = contentRoot(activity);
        if (root == null) return;
        transitioning = true;
        boolean started = HudCorridorMask.beginTransition(activity, new Runnable() {
            @Override
            public void run() {
                transitioning = false;
                Activity live = liveActivity();
                if (live == null) live = activity;
                try {
                    enableNow(live);
                } catch (Throwable t) {
                    Log.e(TAG, "HUD enable failed", t);
                    HudCorridorMask.dismiss();
                }
            }
        });
        if (!started) transitioning = false;
    }

    private static void enableNow(final Activity activity) {
        final ViewGroup root = contentRoot(activity);
        if (root == null) {
            HudCorridorMask.dismiss();
            return;
        }
        final Context appContext = activity.getApplicationContext();

        // Restyle Waze's own native map renderer through its Lua skin palette,
        // then hide Waze chrome so only the map/route layer remains visible.
        if (!HudSkin.install(appContext)) {
            Log.e(TAG, "HUD ON aborted: could not write Waze skin files");
            HudCorridorMask.dismiss();
            return;
        }
        HudMapLayers.enter(appContext);
        activityRef = new WeakReference<>(activity);
        rootRef = new WeakReference<>(root);
        navigationWasActive = NavStore.get().isNavigating();
        hudOpen = true;

        ensureHudView(activity, root);
        registerBackHandler(activity);
        applyWindow(activity);
        HudWazeUi.enter(activity);
        HudMapScheme.enter(appContext);
        HudNightMode.reloadNativeSkin();
        HudCorridorMask.ready();
        applyMirror(root, HudSettings.mirror());
        scheduleTick();
        root.post(new Runnable() {
            @Override
            public void run() {
                if (!hudOpen) return;
                try {
                    ViewGroup current = contentRoot(activity);
                    if (current != null) applyMirror(current, HudSettings.mirror());
                    HudWazeUi.enforce(activity);
                    if (hudView != null) hudView.onStateChanged();
                } catch (Throwable t) {
                    Log.e(TAG, "post-enable layout failed", t);
                }
            }
        });
        Log.i(TAG, "HUD ON (native map style) patch=" + Hud.version());
    }

    /** Called from the Waze navigation-state hook to drive the arrival fade. */
    static void onWazeNavigationState(final boolean active) {
        MAIN.post(new Runnable() {
            @Override
            public void run() {
                if (active) {
                    navigationWasActive = true;
                    HudCorridorMask.setVisible(true);
                    if (hudView != null) hudView.resetArrival();
                } else {
                    boolean arrived = navigationWasActive && hudOpen;
                    navigationWasActive = false;
                    if (arrived) HudCorridorMask.setVisible(false);
                    if (arrived && hudView != null) hudView.startArrival();
                }
            }
        });
    }

    private static void closeHud() {
        if (!hudOpen) return;
        Activity activity = liveActivity();
        if (activity == null && activityRef != null) activity = activityRef.get();
        disable(activity);
    }

    private static void registerBackHandler(Activity activity) {
        if (Build.VERSION.SDK_INT < 33 || activity == null) return;
        unregisterBackHandler();
        try {
            backCallback = new OnBackInvokedCallback() {
                @Override
                public void onBackInvoked() {
                    MAIN.post(new Runnable() {
                        @Override
                        public void run() {
                            try {
                                closeHud();
                            } catch (Throwable t) {
                                Log.e(TAG, "HUD back close failed", t);
                            }
                        }
                    });
                }
            };
            backDispatcher = activity.getOnBackInvokedDispatcher();
            if (backDispatcher != null) {
                backDispatcher.registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_OVERLAY, backCallback);
            }
        } catch (Throwable t) {
            Log.e(TAG, "registerBackHandler failed", t);
        }
    }

    private static void unregisterBackHandler() {
        try {
            if (backDispatcher != null && backCallback != null) {
                backDispatcher.unregisterOnBackInvokedCallback(backCallback);
            }
        } catch (Throwable t) {
            Log.e(TAG, "unregisterBackHandler failed", t);
        }
        backDispatcher = null;
        backCallback = null;
    }

    private static void disable(Activity activity) {
        if (transitioning) {
            transitioning = false;
            HudCorridorMask.dismiss();
            return;
        }
        hudOpen = false;
        navigationWasActive = false;
        unregisterBackHandler();
        MAIN.removeCallbacks(TICK);
        removeHudView();
        HudCorridorMask.dismiss();
        HudWazeUi.exit();
        View root = contentRoot(activity);
        if (root == null && rootRef != null) root = rootRef.get();
        resetMirror(root);
        rootRef = null;
        restoreWindow(activity);
        windowActivityRef = null;
        Context appContext = activity == null ? null : activity.getApplicationContext();
        if (appContext == null && activityRef != null) {
            Activity ref = activityRef.get();
            if (ref != null) appContext = ref.getApplicationContext();
        }
        try {
            HudSkin.restoreIfNeeded(appContext);
        } catch (Throwable t) {
            Log.e(TAG, "HudSkin restore failed", t);
        }
        try {
            HudMapLayers.restoreIfNeeded(appContext);
        } catch (Throwable t) {
            Log.e(TAG, "HudMapLayers restore failed", t);
        }
        try {
            HudMapScheme.exit(appContext);
        } catch (Throwable t) {
            Log.e(TAG, "HudMapScheme exit failed", t);
        }
        try {
            HudNightMode.exit(appContext);
            HudNightMode.reloadNativeSkin();
        } catch (Throwable t) {
            Log.e(TAG, "HudNightMode exit failed", t);
        }
        Log.i(TAG, "HUD OFF");
    }

    static void onSettingsChanged() {
        MAIN.post(new Runnable() {
            @Override
            public void run() {
                if (!hudOpen) return;
                try {
                    Activity activity = liveActivity();
                    if (activity == null) return;
                    ViewGroup root = contentRoot(activity);
                    if (root != null) applyMirror(root, HudSettings.mirror());
                    updateBrightness(activity);
                    if (hudView != null) hudView.onStateChanged();
                } catch (Throwable t) {
                    Log.e(TAG, "HUD settings update failed", t);
                }
            }
        });
    }

    private static void scheduleTick() {
        MAIN.removeCallbacks(TICK);
        MAIN.postDelayed(TICK, TICK_MS);
    }

    // ------------------------------------------------------------------ debug-only route injection

    private static void registerDebugReceiver(Context context) {
        if (!DEBUG_ROUTE_INJECTION || debugReceiverRegistered || context == null) return;
        try {
            BroadcastReceiver receiver = new BroadcastReceiver() {
                @Override
                public void onReceive(Context ctx, Intent intent) {
                    try {
                        if (Build.VERSION.SDK_INT >= 34) {
                            int uid = getSentFromUid();
                            if (uid >= 0 && uid != 0 && uid != android.os.Process.SHELL_UID) {
                                Log.w(TAG, "debug route broadcast rejected from uid=" + uid);
                                return;
                            }
                        }
                        handleDebugBroadcast(intent);
                    } catch (Throwable t) {
                        Log.e(TAG, "debug route broadcast failed", t);
                    }
                }
            };
            IntentFilter filter = new IntentFilter(ACTION_DEBUG_ROUTE);
            if (Build.VERSION.SDK_INT >= 33) {
                context.registerReceiver(receiver, filter, Context.RECEIVER_EXPORTED);
            } else {
                context.registerReceiver(receiver, filter);
            }
            debugReceiverRegistered = true;
            Log.i(TAG, "debug route injection registered: " + ACTION_DEBUG_ROUTE);
        } catch (Throwable t) {
            Log.e(TAG, "debug receiver registration failed", t);
        }
    }

    private static void handleDebugBroadcast(Intent intent) {
        if (intent == null) return;
        Activity activity = liveActivity();
        if (intent.getBooleanExtra("arrival", false)) {
            Log.i(TAG, "debug arrival transition");
            onWazeNavigationState(false);
            return;
        }
        if (intent.hasExtra("mask")) {
            HudCorridorMask.setVisible(intent.getBooleanExtra("mask", true));
            return;
        }
        if (intent.getBooleanExtra("close", false)) {
            if (activity != null) disable(activity);
            return;
        }
        if (intent.getBooleanExtra("clear", false)) {
            NavStore.get().debugClear();
            onStateChanged();
            Log.i(TAG, "debug route cleared via broadcast");
            return;
        }
        String navHex = intent.getStringExtra("navroute_hex");
        String geomHex = intent.getStringExtra("geometry_hex");
        if (navHex != null || geomHex != null) {
            try {
                byte[] nav = navHex != null ? hexBytes(navHex) : null;
                byte[] geom = geomHex != null ? hexBytes(geomHex) : null;
                if ((nav != null && nav.length > 0) || (geom != null && geom.length > 0)) {
                    NavStore.get().debugClear();
                    Hud.onNavigationState(true, 0);
                    if (nav != null) Hud.onNavigationRoute(nav);
                    else Hud.onRouteGeometry(geom);
                    onStateChanged();
                    Log.i(TAG, "debug protobuf route injected via real hooks: nav="
                            + (nav == null ? 0 : nav.length) + " geom="
                            + (geom == null ? 0 : geom.length));
                    if (intent.getBooleanExtra("open", false) && activity != null && !hudOpen) {
                        enable(activity);
                    }
                    return;
                }
            } catch (Throwable t) {
                Log.e(TAG, "debug protobuf route injection failed", t);
            }
        }
        String raw = intent.getStringExtra("points");
        List<RouteData.Pt> pts = new ArrayList<>();
        if (raw != null && !raw.trim().isEmpty()) {
            String[] items = raw.split(";");
            for (String item : items) {
                String[] parts = item.trim().split(",");
                if (parts.length < 2) continue;
                try {
                    double lat = Double.parseDouble(parts[0].trim());
                    double lon = Double.parseDouble(parts[1].trim());
                    if (lat >= -90.0 && lat <= 90.0 && lon >= -180.0 && lon <= 180.0) {
                        pts.add(new RouteData.Pt(lat, lon));
                    }
                } catch (Throwable ignored) {
                }
            }
        }
        if (pts.isEmpty()) pts = buildDebugRoutePoints();
        if (pts.size() < 2) return;

        NavStore.get().setDebugRoute(pts);
        onStateChanged();
        Log.i(TAG, "debug route injected: pts=" + pts.size());

        if (intent.getBooleanExtra("open", false) && activity != null && !hudOpen) {
            enable(activity);
        }
    }

    private static byte[] hexBytes(String hex) {
        if (hex == null) return null;
        String s = hex.replaceAll("\\s+", "");
        if ((s.length() & 1) != 0) return null;
        byte[] out = new byte[s.length() / 2];
        for (int i = 0; i < out.length; i++) {
            int hi = Character.digit(s.charAt(i * 2), 16);
            int lo = Character.digit(s.charAt(i * 2 + 1), 16);
            if (hi < 0 || lo < 0) return null;
            out[i] = (byte) ((hi << 4) | lo);
        }
        return out;
    }

    /** Synthetic S-bend road around Warsaw for adb visual tests only; never used in normal flow. */
    private static List<RouteData.Pt> buildDebugRoutePoints() {
        double lat0 = 52.2297;
        double lon0 = 21.0122;
        List<RouteData.Pt> out = new ArrayList<>();
        out.add(new RouteData.Pt(lat0, lon0));
        double[] curvatures = {
                0.0, 1.0 / 70.0, 0.0, -1.0 / 42.0, 0.0,
                1.0 / 55.0, 0.0, -1.0 / 85.0, 0.0
        };
        double[] lengths = {110, 85, 45, 95, 55, 75, 95, 65, 160};
        double x = 0.0;
        double y = 0.0;
        double heading = 0.0;
        double step = 4.0;
        double mPerDegLat = 111320.0;
        double mPerDegLon = mPerDegLat * Math.cos(lat0 * Geo.DEG);
        for (int s = 0; s < lengths.length && out.size() < 400; s++) {
            double len = lengths[s];
            double k = curvatures[s];
            double done = 0.0;
            while (done < len - 1e-6 && out.size() < 400) {
                double ds = Math.min(step, len - done);
                double mid = heading + k * ds * 0.5;
                x += Math.sin(mid) * ds;
                y += Math.cos(mid) * ds;
                heading += k * ds;
                done += ds;
                double lat = lat0 + y / mPerDegLat;
                double lon = lon0 + x / mPerDegLon;
                out.add(new RouteData.Pt(lat, lon));
            }
        }
        return out;
    }

    // ------------------------------------------------------------------ window / mirror / brightness

    @SuppressWarnings("deprecation")
    private static void applyWindow(Activity activity) {
        try {
            Window window = activity.getWindow();
            if (window == null) return;
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            Activity previousWindowActivity = windowActivityRef == null ? null : windowActivityRef.get();
            if (!windowModified || previousWindowActivity != activity) {
                windowActivityRef = new WeakReference<>(activity);
                WindowManager.LayoutParams attrs = window.getAttributes();
                savedBrightness = attrs.screenBrightness;
                savedSystemUiVisibility = window.getDecorView().getSystemUiVisibility();
                if (Build.VERSION.SDK_INT >= 30) {
                    WindowInsetsController controller = window.getInsetsController();
                    if (controller != null) savedBarsBehavior = controller.getSystemBarsBehavior();
                }
                windowModified = true;
            }
            updateBrightness(activity);

            if (Build.VERSION.SDK_INT >= 30) {
                WindowInsetsController controller = window.getInsetsController();
                if (controller != null) {
                    controller.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
                    controller.hide(WindowInsets.Type.systemBars());
                }
            } else {
                window.getDecorView().setSystemUiVisibility(
                        View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                                | View.SYSTEM_UI_FLAG_FULLSCREEN
                                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                                | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
            }
        } catch (Throwable t) {
            Log.e(TAG, "applyWindow failed", t);
        }
    }

    private static void updateBrightness(Activity activity) {
        if (activity == null || !windowModified) return;
        try {
            Window window = activity.getWindow();
            if (window == null) return;
            WindowManager.LayoutParams attrs = window.getAttributes();
            float target = HudSettings.brightness()
                    ? WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_FULL
                    : savedBrightness;
            if (attrs.screenBrightness != target) {
                attrs.screenBrightness = target;
                window.setAttributes(attrs);
            }
        } catch (Throwable t) {
            Log.e(TAG, "updateBrightness failed", t);
        }
    }

    @SuppressWarnings("deprecation")
    private static void restoreWindow(Activity activity) {
        if (!windowModified) return;
        windowModified = false;
        if (activity == null && windowActivityRef != null) activity = windowActivityRef.get();
        try {
            Window window = activity == null ? null : activity.getWindow();
            if (window == null) return;
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            WindowManager.LayoutParams attrs = window.getAttributes();
            attrs.screenBrightness = savedBrightness;
            window.setAttributes(attrs);
            if (Build.VERSION.SDK_INT >= 30) {
                WindowInsetsController controller = window.getInsetsController();
                if (controller != null) {
                    controller.show(WindowInsets.Type.systemBars());
                    controller.setSystemBarsBehavior(savedBarsBehavior);
                }
            } else {
                window.getDecorView().setSystemUiVisibility(savedSystemUiVisibility);
            }
        } catch (Throwable t) {
            Log.e(TAG, "restoreWindow failed", t);
        }
    }
}
