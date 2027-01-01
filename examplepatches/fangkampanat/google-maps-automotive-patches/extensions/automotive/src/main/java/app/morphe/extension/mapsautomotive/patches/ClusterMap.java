package app.morphe.extension.mapsautomotive.patches;

import android.app.Activity;
import android.app.Application;
import android.app.Instrumentation;
import android.content.ComponentCallbacks;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Point;
import android.graphics.Rect;
import android.hardware.display.DisplayManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.Settings;
import android.util.DisplayMetrics;
import android.view.Display;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.FrameLayout;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.lang.reflect.Constructor;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Google Maps' own cluster screen (EmbeddedClusterActivity) in a window on the car's instrument cluster. A car with Android
 * Automotive starts that screen on its cluster by itself; a BYD car does not, and an app may not start one on a display that
 * belongs to the system. So the screen is made here, inside Maps' process, and its view goes into a window of our own there.
 * <p>
 * The system does not know this screen, so what it would send is sent from here: the steps of its life, the androidx part
 * of them ({@link HudCluster#lifecycleCallbacks}), day and night, and the size of its window ({@link #bounds}).
 * {@link #hosts} lets Maps' count of its own screens and our features leave it out. Everything runs on the main thread.
 */
@SuppressWarnings("unused")
public final class ClusterMap {
    static final String ACTIVITY = "com.google.android.apps.gmm.car.embedded.auxiliarymap.EmbeddedClusterActivity";
    private static final String TAG = HudCluster.TAG;
    private static final String TURN_CARD_EXTRA = "com.google.android.gms.car.EXTRA_SHOW_TURN_CARD";
    private static final String STATE_EXTRA = "android.car.cluster.ClusterActivityState";
    private static final String VISIBLE = "android.car:activityState.visible", UNOBSCURED = "android.car:activityState.unobscured";
    /** What the cluster leaves uncovered, in parts of the display: left, top, right, bottom. First values, for the reports. */
    private static final float[] SMALL_AREA = {0.715f, 0.28f, 0.955f, 0.78f}, FULL_AREA = {0.03f, 0.16f, 0.97f, 0.94f};
    private static final long DISPLAY_WAIT_MS = 2_000, DISPLAY_LOOK_MS = 250;
    private static final String WINDOW_NAME = "Maps Car cluster map";
    /** Android's window type for a display made for presentations: needs no permission there. Not in the public API. */
    private static final int TYPE_PRESENTATION = WindowManager.LayoutParams.FIRST_SYSTEM_WINDOW + 37;
    private static final int WINDOW_FLAGS = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
            | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
            | WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED;
    /** In Android's own text about a display: the app that made it, and what kind it is. */
    private static final Pattern OWNER = Pattern.compile(", owner (\\S+) \\(uid"), KIND = Pattern.compile(", type (\\w+)");

    /** Told on the main thread: the map shows, did not open, or went away without {@link #close}. */
    interface Listener {
        void opened();

        void failed(String why);

        void lost(String why);
    }

    private static final Handler main = new Handler(Looper.getMainLooper());
    private static volatile Activity hosted;
    /** The display the screen is made for and its size; -1 without one. */
    private static volatile int displayId = -1;
    private static volatile Rect size;
    private static WindowManager windows;
    private static View window;
    private static DisplayManager.DisplayListener watcher;
    private static Instrumentation life;
    private static Application.ActivityLifecycleCallbacks androidx;
    private static boolean created, started, resumed;
    private static ComponentCallbacks changes;
    private static Listener listener;
    // For the report.
    private static volatile String last = "not opened";
    private static volatile int opens, failures;

    private ClusterMap() {
    }

    /** Injection point: Maps' count of its screens asks whether [activity] is the one hosted here. */
    public static boolean hosts(Activity activity) {
        return activity != null && activity == hosted;
    }

    static boolean isOpen() {
        return hosted != null;
    }

    /** The hosted screen's window size when [manager] belongs to its display, else null. */
    static Rect bounds(WindowManager manager) {
        int id = displayId;
        Rect known = size;
        if (id < 0 || known == null) return null;
        try {
            return manager.getDefaultDisplay().getDisplayId() == id ? new Rect(known) : null;
        } catch (RuntimeException error) {
            return null;
        }
    }

    /**
     * The cluster's display: one for presentations first, then any other. Never the main one, the one Maps itself is on (a
     * launcher's frame), or one made by our floating window or another installed app.
     */
    private static Display display(Context context, boolean any) {
        DisplayManager displays = (DisplayManager) context.getSystemService(Context.DISPLAY_SERVICE);
        if (displays == null) return null;
        Display maps = WindowRefreshPatch.windowDisplay();
        for (String category : new String[]{DisplayManager.DISPLAY_CATEGORY_PRESENTATION, null}) {
            if (category == null && !any) break;
            for (Display display : displays.getDisplays(category)) {
                int id = display.getDisplayId();
                if (id == Display.DEFAULT_DISPLAY || maps != null && id == maps.getDisplayId() || !display.isValid()) continue;
                if (!installedAppMade(context, display)) return display;
            }
        }
        return null;
    }

    // The cluster's display belongs to the car's system, whether a screen of its own or one the system made. An app that
    // Android does not let us look up counts as the system's: leaving out the right display would be worse.
    private static boolean installedAppMade(Context context, Display display) {
        String owner = find(OWNER, display);
        if (owner == null) return false;
        try {
            return (context.getPackageManager().getApplicationInfo(owner, 0).flags & ApplicationInfo.FLAG_SYSTEM) == 0;
        } catch (PackageManager.NameNotFoundException | RuntimeException error) {
            return false;
        }
    }

    /**
     * Whether [display] is a launcher's frame for Maps: one an installed app made. From Android 11 a display no longer says
     * who made it: there one that is not for presentations, as the car's cluster is. Android's developer option for a second
     * screen counts too, so a frame can be tried without a launcher.
     */
    static boolean launcherFrame(Context context, Display display) {
        String kind = find(KIND, display);
        if (kind == null) return (display.getFlags() & Display.FLAG_PRESENTATION) == 0;
        return kind.equals("OVERLAY") || installedAppMade(context, display);
    }

    /** The package that made [display], null for the car's own displays and from Android 11. */
    static String maker(Display display) {
        return find(OWNER, display);
    }

    private static String find(Pattern pattern, Display display) {
        Matcher matcher = pattern.matcher(String.valueOf(display));
        return matcher.find() ? matcher.group(1) : null;
    }

    /** Android's developer option for a second screen is on: the map can be tried without a cluster. */
    static boolean simulated(Context context) {
        try {
            String devices = Settings.Global.getString(context.getContentResolver(), "overlay_display_devices");
            return devices != null && !devices.isEmpty() && display(context, true) != null;
        } catch (RuntimeException error) {
            return false;
        }
    }

    /** Shows the map on the cluster's display, in its [small] uncovered part or all of it. Any thread. */
    static void open(Application application, boolean small, Listener told) {
        main.post(() -> {
            closeNow("opened again");
            listener = told;
            openWithDisplay(application, small, told, SystemClock.elapsedRealtime());
        });
    }

    // The display can come a moment after the car was asked for its place; one of another kind is the last resort.
    private static void openWithDisplay(Application application, boolean small, Listener told, long from) {
        if (listener != told) return;
        if (display(application, false) == null && SystemClock.elapsedRealtime() - from < DISPLAY_WAIT_MS) {
            main.postDelayed(() -> openWithDisplay(application, small, told, from), DISPLAY_LOOK_MS);
            return;
        }
        openNow(application, small, told, from);
    }

    private static void openNow(Application application, boolean small, Listener told, long from) {
        String step = "display";
        try {
            Display display = display(application, true);
            if (display == null) throw new IllegalStateException("no second display");
            Point real = new Point();
            display.getRealSize(real);
            // Google's screen gives up on an empty display, and says so only in its own log.
            if (real.x <= 0 || real.y <= 0) throw new IllegalStateException("display of " + real.x + "x" + real.y);
            size = new Rect(0, 0, real.x, real.y);
            displayId = display.getDisplayId();
            step = "window";
            FrameLayout holder = show(application, display);
            watch(application, displayId);
            step = "create";
            Activity activity = create(application, display, area(real, small));
            step = "start";
            started = true;
            life.callActivityOnStart(activity);
            androidx.onActivityPostStarted(activity);
            View decor = activity.getWindow().getDecorView();
            if (decor.getParent() instanceof ViewGroup) ((ViewGroup) decor.getParent()).removeView(decor);
            holder.addView(decor, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            step = "resume";
            resumed = true;
            life.callActivityOnResume(activity);
            androidx.onActivityPostResumed(activity);
            follow(application, activity);
            opens++;
            last = (small ? "small" : "full") + " on display " + displayId + ", " + real.x + "x" + real.y + ", window type "
                    + ((WindowManager.LayoutParams) holder.getLayoutParams()).type + ", " + (SystemClock.elapsedRealtime() - from) + " ms";
            ReportLog.i(TAG, "map opened: " + last);
            told.opened();
        } catch (Throwable error) {
            failures++;
            String why = step + ": " + BydEnergyReader.describe(error);
            ReportLog.w(TAG, "map not opened at " + why, error);
            closeNow("not opened");
            last = "failed at " + why;
            told.failed(why);
        }
    }

    /** Takes the map off the cluster. Any thread; the listener hears nothing. */
    static void close(String why) {
        main.post(() -> closeNow(why));
    }

    // With "Display over other apps" a window of that type, as other apps use there; else the one for presentations.
    private static FrameLayout show(Application application, Display display) {
        RuntimeException refused = null;
        for (int type : new int[]{WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY, TYPE_PRESENTATION}) {
            if (type != TYPE_PRESENTATION && !Settings.canDrawOverlays(application)) continue;
            try {
                Context there = application.createDisplayContext(display);
                // From Android 12 the context has to be made for the type of window.
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) there = there.createWindowContext(type, null);
                FrameLayout holder = new FrameLayout(there);
                holder.setBackgroundColor(Color.BLACK);
                WindowManager.LayoutParams params = new WindowManager.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT, type, WINDOW_FLAGS, PixelFormat.OPAQUE);
                params.setTitle(WINDOW_NAME);
                WindowManager manager = (WindowManager) there.getSystemService(Context.WINDOW_SERVICE);
                manager.addView(holder, params);
                windows = manager;
                window = holder;
                return holder;
            } catch (RuntimeException error) {
                refused = error;
                ReportLog.w(TAG, "window of type " + type + " refused", error);
            }
        }
        throw refused != null ? refused : new IllegalStateException("no window");
    }

    // The window ends with its display, and the screen was made for one size.
    private static void watch(Application application, int id) {
        DisplayManager displays = (DisplayManager) application.getSystemService(Context.DISPLAY_SERVICE);
        watcher = new DisplayManager.DisplayListener() {
            @Override
            public void onDisplayAdded(int added) {
            }

            @Override
            public void onDisplayRemoved(int removed) {
                if (removed == id && watcher == this) lost("the display went away");
            }

            @Override
            public void onDisplayChanged(int changed) {
                if (changed != id || watcher != this) return;
                Display display = displays.getDisplay(id);
                Point real = new Point();
                if (display != null) display.getRealSize(real);
                Rect known = size;
                if (known != null && (real.x != known.width() || real.y != known.height())) lost("the display is now " + real.x + "x" + real.y);
            }
        };
        displays.registerDisplayListener(watcher, main);
    }

    private static void lost(String why) {
        Listener told = listener;
        closeNow(why);
        last = "closed: " + why;
        if (told != null) told.lost(why);
    }

    private static Activity create(Application application, Display display, Rect area) throws Exception {
        Constructor<?> callbacks = Class.forName(HudCluster.lifecycleCallbacks()).getDeclaredConstructor();
        callbacks.setAccessible(true);
        androidx = (Application.ActivityLifecycleCallbacks) callbacks.newInstance();
        life = new Instrumentation();
        ComponentName name = new ComponentName(application, ACTIVITY);
        ActivityInfo info = application.getPackageManager().getActivityInfo(name,
                PackageManager.GET_META_DATA | PackageManager.MATCH_DISABLED_COMPONENTS);
        Bundle state = new Bundle();
        state.putBoolean(VISIBLE, true);
        state.putParcelable(UNOBSCURED, area);
        Intent intent = new Intent(Intent.ACTION_MAIN).setComponent(name)
                .putExtra(TURN_CARD_EXTRA, true)
                .putExtra(STATE_EXTRA, state);
        Activity activity = life.newActivity(Class.forName(ACTIVITY), application.createDisplayContext(display), null, application,
                intent, info, info.loadLabel(application.getPackageManager()), null, null, null);
        hosted = activity;
        if (info.getThemeResource() != 0) activity.setTheme(info.getThemeResource());
        created = true;
        life.callActivityOnCreate(activity, null);
        life.callActivityOnPostCreate(activity, null);
        if (activity.isFinishing()) throw new IllegalStateException("Maps closed its cluster screen at once");
        return activity;
    }

    private static Rect area(Point display, boolean small) {
        float[] of = small ? SMALL_AREA : FULL_AREA;
        return new Rect(Math.round(display.x * of[0]), Math.round(display.y * of[1]),
                Math.round(display.x * of[2]), Math.round(display.y * of[3]));
    }

    // The system tells the app about day, night and language; the hosted screen hears it from here.
    private static void follow(Application application, Activity activity) {
        changes = new ComponentCallbacks() {
            private int before = kind(application.getResources().getConfiguration());

            @Override
            public void onConfigurationChanged(Configuration configuration) {
                int now = kind(configuration);
                if (now == before || hosted != activity) return;
                before = now;
                step("day and night", () -> activity.onConfigurationChanged(activity.getResources().getConfiguration()));
            }

            @Override
            public void onLowMemory() {
            }
        };
        application.registerComponentCallbacks(changes);
    }

    private static int kind(Configuration configuration) {
        return configuration.uiMode * 31 + configuration.getLocales().hashCode();
    }

    private static void closeNow(String why) {
        Activity activity = hosted;
        View shown = window;
        DisplayManager.DisplayListener watched = watcher;
        window = null;
        watcher = null;
        listener = null;
        if (activity != null) {
            if (changes != null) activity.getApplication().unregisterComponentCallbacks(changes);
            changes = null;
            if (resumed) step("pause", () -> life.callActivityOnPause(activity));
            step("view", () -> {
                View decor = activity.getWindow().peekDecorView();
                if (decor != null && decor.getParent() instanceof ViewGroup) ((ViewGroup) decor.getParent()).removeView(decor);
            });
            if (started) {
                step("stop", () -> {
                    androidx.onActivityPreStopped(activity);
                    life.callActivityOnStop(activity);
                });
            }
            if (created) step("destroy", () -> life.callActivityOnDestroy(activity));
            ReportLog.i(TAG, "map closed: " + why);
        }
        if (shown != null) {
            if (watched != null) {
                Context context = shown.getContext();
                step("display", () -> ((DisplayManager) context.getSystemService(Context.DISPLAY_SERVICE)).unregisterDisplayListener(watched));
            }
            step("window", () -> windows.removeViewImmediate(shown));
            windows = null;
        }
        created = started = resumed = false;
        hosted = null;
        displayId = -1;
        size = null;
        life = null;
        androidx = null;
    }

    // One step that fails must neither close Maps nor keep the next ones from running.
    private static void step(String name, Runnable run) {
        try {
            run.run();
        } catch (Throwable error) {
            ReportLog.w(TAG, "map, " + name, error);
        }
    }

    static JSONObject report(Context context) throws JSONException {
        JSONArray found = new JSONArray();
        DisplayManager displays = (DisplayManager) context.getSystemService(Context.DISPLAY_SERVICE);
        if (displays != null) {
            for (Display display : displays.getDisplays()) {
                Point real = new Point();
                display.getRealSize(real);
                DisplayMetrics metrics = new DisplayMetrics();
                display.getRealMetrics(metrics);
                found.put(new JSONObject()
                        .put("display", WindowRefreshPatch.displayJson(display))
                        .put("size", real.x + "x" + real.y)
                        .put("dpi", metrics.densityDpi)
                        .put("kind", String.valueOf(find(KIND, display)))
                        .put("made_by", String.valueOf(find(OWNER, display)))
                        .put("flags", display.getFlags())
                        .put("state", display.getState()));
            }
        }
        return new JSONObject()
                .put("open", isOpen())
                .put("last", last)
                .put("opens", opens)
                .put("failures", failures)
                .put("overlay_allowed", Settings.canDrawOverlays(context))
                .put("simulated", simulated(context))
                .put("displays", found);
    }
}
