package io.github.forsigh.waze.extension.audioapps.settings;

import android.app.Activity;
import android.app.Application;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * The map's frame rate, for "Show FPS counter" on Waze 5.29.
 *
 * Waze 5.29 draws its maps with a new engine that ignores the old debug flag, but every frame of a
 * map goes through {@code WazeMapRenderer.l()}, which renders one surface (the phone's map or the
 * car's) and says whether it drew. The patch hands each call here: {@link #begin} with the renderer,
 * {@link #end} with the result. Frames actually drawn are counted per surface, and once a second a
 * small box at the top middle of the phone screen shows them ("Map 58 fps · Car 30 fps"; the car part only
 * while a car screen draws). The box follows the panel's switch at once. Never throws into Waze.
 */
public final class FpsMeter {
    private static final String TAG = "ForsighFps";
    private static final String KEY = "CONFIG_VALUE_MAP_SHOW_FPS_ENABLED";
    private static final int PHONE = 0, CAR = 1;
    private static final long TICK_MS = 1000;
    private static final String MAP_SCREEN = "com.waze.MainActivity";

    private static final ThreadLocal<Object> CURRENT = new ThreadLocal<>();
    private static final Map<Object, Integer> KINDS = new WeakHashMap<>();
    private static final int[] FRAMES = new int[2];
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static volatile boolean started, broken;
    /** Mirrors the panel switch, refreshed once a second by {@link #tick()}; off means the hooks do nothing. */
    private static volatile boolean enabled;
    private static volatile boolean visible;
    private static boolean tickScheduled;
    private static Field usage;
    private static Activity resumed;
    private static TextView box;
    private static final Runnable TICK = new Runnable() {
        @Override
        public void run() {
            tick();
        }
    };

    private FpsMeter() {
    }

    /** True while the FPS pill is drawn on the map screen, so overlays below can clear it. */
    public static boolean isVisible() {
        return visible;
    }

    /** Hook, first thing in {@code WazeMapRenderer.l()}: this thread renders [renderer] now. */
    public static void begin(Object renderer) {
        if (broken) return;
        if (!started) start();
        if (!enabled) return;
        CURRENT.set(renderer);
    }

    /** Hook, before {@code l()} returns: [drawn] is whether the frame was drawn. */
    public static void end(boolean drawn) {
        if (broken || !enabled || !drawn) return;
        Object renderer = CURRENT.get();
        if (renderer == null) return;
        try {
            int kind = kindOf(renderer);
            synchronized (FRAMES) {
                FRAMES[kind]++;
            }
        } catch (Throwable t) {
            broken = true;
            Log.w(TAG, "fps: off for this run", t);
        }
    }

    /** Phone or car, from the renderer's map usage (an enum: 0 the phone's map, 1 the car's). */
    private static int kindOf(Object renderer) throws Exception {
        synchronized (KINDS) {
            Integer known = KINDS.get(renderer);
            if (known != null) return known;
            if (usage == null) {
                for (Field f : renderer.getClass().getDeclaredFields()) {
                    if (f.getType().isEnum()) {
                        f.setAccessible(true);
                        usage = f;
                        break;
                    }
                }
            }
            Object value = usage == null ? null : usage.get(renderer);
            int kind = value instanceof Enum && ((Enum<?>) value).ordinal() == 1 ? CAR : PHONE;
            KINDS.put(renderer, kind);
            return kind;
        }
    }

    private static synchronized void start() {
        if (started) return;
        started = true;
        MAIN.post(() -> {
            try {
                Application app = (Application) Class.forName("android.app.AppGlobals")
                        .getMethod("getInitialApplication").invoke(null);
                app.registerActivityLifecycleCallbacks(LIFECYCLE);
                resumed = foreground(); // Waze's screen is usually up before its first frame
                scheduleTick();
                Log.i(TAG, "fps: counting map frames");
            } catch (Throwable t) {
                broken = true;
                Log.w(TAG, "fps: off for this run", t);
            }
        });
    }

    /** The activity on screen, from the process's activity records (resumed and not paused). */
    private static Activity foreground() {
        try {
            Class<?> at = Class.forName("android.app.ActivityThread");
            Object thread = at.getMethod("currentActivityThread").invoke(null);
            Field f = at.getDeclaredField("mActivities");
            f.setAccessible(true);
            for (Object record : ((Map<?, ?>) f.get(thread)).values()) {
                Field paused = record.getClass().getDeclaredField("paused");
                paused.setAccessible(true);
                if (paused.getBoolean(record)) continue;
                Field act = record.getClass().getDeclaredField("activity");
                act.setAccessible(true);
                return (Activity) act.get(record);
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static void scheduleTick() {
        if (broken || tickScheduled) return;
        Activity a = resumed;
        if (a == null || !MAP_SCREEN.equals(a.getClass().getName())) return;
        tickScheduled = true;
        MAIN.postDelayed(TICK, TICK_MS);
    }

    private static void cancelTick() {
        tickScheduled = false;
        MAIN.removeCallbacks(TICK);
    }

    private static void tick() {
        tickScheduled = false;
        int phone, car;
        synchronized (FRAMES) {
            phone = FRAMES[PHONE];
            car = FRAMES[CAR];
            FRAMES[PHONE] = 0;
            FRAMES[CAR] = 0;
        }
        try {
            boolean on = ConfigGate.isOn(KEY);
            enabled = on;
            if (on) {
                // with a car screen up the phone shows Waze's step list, not a map: its 0 fps is no map, not a stall
                show(car > 0 && phone == 0 ? "Car " + car + " fps"
                        : (car > 0 ? "Phone " : "Map ") + phone + " fps" + (car > 0 ? "  ·  Car " + car + " fps" : ""));
            } else {
                remove();
            }
        } catch (Throwable t) {
            Log.w(TAG, "fps: box failed", t);
        }
        scheduleTick();
    }

    private static void show(String text) {
        Activity activity = resumed;
        // the map's screen only: settings, menus and the panel draw no map frames
        if (activity == null || activity.isFinishing() || activity.getWindow() == null
                || !MAP_SCREEN.equals(activity.getClass().getName())) {
            remove();
            return;
        }
        View decor = activity.getWindow().getDecorView();
        if (!(decor instanceof FrameLayout)) return;
        if (box == null || box.getParent() != decor) {
            remove();
            float dp = activity.getResources().getDisplayMetrics().density;
            TextView t = new TextView(activity);
            t.setTextColor(Color.WHITE);
            t.setTextSize(12);
            t.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(8 * dp);
            bg.setColor(0xB0000000);
            t.setBackground(bg);
            int pad = (int) (6 * dp);
            t.setPadding(pad, pad / 2, pad, pad / 2);
            t.setClickable(false);
            t.setFocusable(false);
            t.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.CENTER_HORIZONTAL);
            android.view.WindowInsets insets = decor.getRootWindowInsets();
            lp.topMargin = (insets == null ? 0 : insets.getSystemWindowInsetTop()) + (int) (2 * dp);
            t.setElevation(64 * dp); // above Waze's buttons and the camera card
            ((FrameLayout) decor).addView(t, lp);
            box = t;
        }
        box.setText(text);
        box.bringToFront();
        visible = true;
    }

    private static void remove() {
        visible = false;
        TextView t = box;
        box = null;
        if (t != null && t.getParent() instanceof ViewGroup) ((ViewGroup) t.getParent()).removeView(t);
    }

    private static final Application.ActivityLifecycleCallbacks LIFECYCLE =
            new Application.ActivityLifecycleCallbacks() {
                @Override
                public void onActivityResumed(Activity activity) {
                    resumed = activity;
                    if (MAP_SCREEN.equals(activity.getClass().getName())) {
                        scheduleTick();
                    } else {
                        cancelTick();
                        remove();
                    }
                }

                @Override
                public void onActivityPaused(Activity activity) {
                    if (resumed == activity) {
                        resumed = null;
                        cancelTick();
                        remove();
                    }
                }

                @Override
                public void onActivityCreated(Activity activity, Bundle state) {
                }

                @Override
                public void onActivityStarted(Activity activity) {
                }

                @Override
                public void onActivityStopped(Activity activity) {
                }

                @Override
                public void onActivitySaveInstanceState(Activity activity, Bundle state) {
                }

                @Override
                public void onActivityDestroyed(Activity activity) {
                }
            };
}
