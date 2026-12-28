package app.laftel.extension.player;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Rect;
import android.media.AudioManager;
import android.os.Build;
import android.os.SystemClock;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.HorizontalScrollView;
import android.widget.ScrollView;

import java.lang.ref.WeakReference;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Map;
import java.util.WeakHashMap;

import app.laftel.extension.settings.PatchSettings;
import app.laftel.extension.shared.Utils;

/**
 * Brightness and volume by swiping up and down on the left and right of the full screen player.
 *
 * <p>The app has its own vertical pan over the whole player: 10 dp starts it, and 80 dp (or a flick)
 * downwards leaves full screen, even when the touch is cancelled after it started. So a proxy on the
 * activity's {@link Window.Callback} (as in TextCopy) decides before that: a swipe that starts in
 * one of the zones and moves {@link #CLAIM_DP} up or down belongs to this class. The app gets an
 * {@code ACTION_CANCEL} instead of that move, and nothing more of the gesture. Everything else
 * (taps, double taps, sideways swipes, pinch, a finger moving during the speed boost) passes through
 * untouched.
 *
 * <p>A touch is left to the app when it starts on a button, a list, the seek bar's line while the
 * controls are shown, or one of the patches' own controls, and while the ⋮ drawer or the episode
 * list is open, in picture-in-picture, or when the player is locked. The lock exists only in JS;
 * it is read from the {@code enabled} value the app gives that same pan ({@link #onPanConfigured}).
 * Evidence: docs/analysis/findings/2026-12-27-swipe-controls.md.
 */
@SuppressWarnings("unused")
public final class SwipeControls {

    /** Must match PATCH_NAME in SwipeControlsPatch.kt. */
    public static final String PATCH_NAME = "Brightness and volume gestures";

    public static final int NONE = 0;
    public static final int BRIGHTNESS = 1;
    public static final int VOLUME = 2;

    /** Choices for the settings screen; the first one is the default. */
    public static final int[] LEFT_CONTROLS = {BRIGHTNESS, VOLUME, NONE};
    public static final int[] RIGHT_CONTROLS = {VOLUME, BRIGHTNESS, NONE};
    /** Width of each zone, percent of the player's width. */
    public static final int[] WIDTHS = {30, 10, 15, 20, 25, 35, 40, 45, 50};
    /** Height left out at the top and at the bottom, percent of the player's height each. */
    public static final int[] MARGINS = {10, 5, 15, 20, 25, 30, 35};
    /** Movement before the value changes, dp. */
    public static final int[] DISTANCES = {16, 8, 24, 32, 48, 64};
    public static final int[] SENSITIVITIES = {100, 25, 50, 75, 125, 150, 200, 300};
    /** Percent points between two vibrations. */
    public static final int[] HAPTIC_STEPS = {1, 2, 5, 10, 20};
    public static final int[] HIDE_DELAYS = {1000, 0, 500, 1500, 2000, 3000, 5000};

    private static final String PREF_LEFT = "swipe.left";
    private static final String PREF_RIGHT = "swipe.right";
    private static final String PREF_WIDTH = "swipe.width";
    private static final String PREF_MARGIN = "swipe.margin";
    private static final String PREF_DISTANCE = "swipe.distance";
    private static final String PREF_SENSITIVITY = "swipe.sensitivity";
    private static final String PREF_HAPTIC = "swipe.haptic";
    private static final String PREF_HAPTIC_STEP = "swipe.haptic_step";
    private static final String PREF_OVERLAY = "swipe.overlay";
    private static final String PREF_HIDE_DELAY = "swipe.hide_delay";

    /** Below the 10 dp that start the app's pan. */
    private static final float CLAIM_DP = 8;
    /** The app's pan gives up beyond this many dp sideways (its failOffsetX). */
    private static final float APP_SIDEWAYS_DP = 10;
    /** At 100% sensitivity, 0 to 100% takes this part of the player's height. */
    private static final float FULL_TRAVEL = 0.75f;
    /** The seek bar and the bottom buttons (seek bar row: up to 84 dp above the edge). */
    private static final float CONTROLS_DP = 88;
    /** Always left out at the top and the bottom: the system bars are swiped in from there. */
    private static final float EDGE_DP = 24;
    /** A fast swipe gives one vibration in this time, not one per percent. */
    private static final long HAPTIC_GAP_MS = 25;

    private static volatile Boolean available;
    /** The app's lock is on (the player's pan is disabled). */
    private static volatile boolean locked;
    /**
     * Windows that already have the touch filter. The value is weak: the filter holds the activity
     * (its delegate), which holds the window (the key). See TextCopy.
     */
    private static final Map<Window, WeakReference<Filter>> filters = new WeakHashMap<>();

    private SwipeControls() {
    }

    /** Whether the Brightness and volume gestures patch was applied to this app. */
    public static boolean isAvailable() {
        Boolean value = available;
        if (value == null) {
            value = PatchSettings.getAppliedPatchList().contains(PATCH_NAME);
            available = value;
        }
        return value;
    }

    // ---- settings ----

    /** The saved value if it is one of the choices, else the default (the first). */
    private static int get(String key, int[] choices) {
        SharedPreferences prefs = PatchSettings.prefs();
        int value = prefs == null ? choices[0] : prefs.getInt(key, choices[0]);
        for (int choice : choices) if (choice == value) return value;
        return choices[0];
    }

    private static boolean set(String key, int[] choices, int value) {
        SharedPreferences prefs = PatchSettings.prefs();
        if (prefs == null) return false;
        int previous = get(key, choices);
        if (prefs.edit().putInt(key, value).commit()) return true;
        // commit() changes the in-memory value even when the write fails; keep the old one.
        prefs.edit().putInt(key, previous).apply();
        return false;
    }

    private static boolean isOn(String key) {
        SharedPreferences prefs = PatchSettings.prefs();
        return prefs == null || prefs.getBoolean(key, true);
    }

    private static boolean setOn(String key, boolean on) {
        SharedPreferences prefs = PatchSettings.prefs();
        if (prefs == null) return false;
        boolean previous = isOn(key);
        if (prefs.edit().putBoolean(key, on).commit()) return true;
        prefs.edit().putBoolean(key, previous).apply();
        return false;
    }

    public static int getLeft() {
        return get(PREF_LEFT, LEFT_CONTROLS);
    }

    public static boolean setLeft(int value) {
        return set(PREF_LEFT, LEFT_CONTROLS, value);
    }

    public static int getRight() {
        return get(PREF_RIGHT, RIGHT_CONTROLS);
    }

    public static boolean setRight(int value) {
        return set(PREF_RIGHT, RIGHT_CONTROLS, value);
    }

    public static int getWidth() {
        return get(PREF_WIDTH, WIDTHS);
    }

    public static boolean setWidth(int value) {
        return set(PREF_WIDTH, WIDTHS, value);
    }

    public static int getMargin() {
        return get(PREF_MARGIN, MARGINS);
    }

    public static boolean setMargin(int value) {
        return set(PREF_MARGIN, MARGINS, value);
    }

    public static int getDistance() {
        return get(PREF_DISTANCE, DISTANCES);
    }

    public static boolean setDistance(int value) {
        return set(PREF_DISTANCE, DISTANCES, value);
    }

    public static int getSensitivity() {
        return get(PREF_SENSITIVITY, SENSITIVITIES);
    }

    public static boolean setSensitivity(int value) {
        return set(PREF_SENSITIVITY, SENSITIVITIES, value);
    }

    public static boolean isHapticOn() {
        return isOn(PREF_HAPTIC);
    }

    public static boolean setHapticOn(boolean on) {
        return setOn(PREF_HAPTIC, on);
    }

    public static int getHapticStep() {
        return get(PREF_HAPTIC_STEP, HAPTIC_STEPS);
    }

    public static boolean setHapticStep(int value) {
        return set(PREF_HAPTIC_STEP, HAPTIC_STEPS, value);
    }

    public static boolean isOverlayOn() {
        return isOn(PREF_OVERLAY);
    }

    public static boolean setOverlayOn(boolean on) {
        return setOn(PREF_OVERLAY, on);
    }

    public static int getHideDelay() {
        return get(PREF_HIDE_DELAY, HIDE_DELAYS);
    }

    public static boolean setHideDelay(int value) {
        return set(PREF_HIDE_DELAY, HIDE_DELAYS, value);
    }

    public static String describeControl(int value) {
        switch (value) {
            case BRIGHTNESS:
                return "밝기";
            case VOLUME:
                return "볼륨";
            default:
                return "사용 안 함";
        }
    }

    public static String describePercent(int value) {
        return value + "%";
    }

    public static String describeDistance(int value) {
        return value + "dp";
    }

    public static String describeDelay(int value) {
        if (value == 0) return "바로 사라짐";
        return (value % 1000 == 0 ? String.valueOf(value / 1000) : String.valueOf(value / 1000f)) + "초";
    }

    // ---- hooks ----

    /**
     * Injection point: React Native Gesture Handler's {@code setConfig}, only for configs with
     * {@code activeOffsetYStart} (pans).
     *
     * <p>The player's full screen pan is the only gesture in the app with these four offsets. The
     * app creates it with {@code enabled(!locked)} and configures it again when that changes. May
     * run on any thread.
     */
    public static void onPanConfigured(Map<?, ?> config) {
        try {
            if (!is(config, "activeOffsetYStart", -10) || !is(config, "activeOffsetYEnd", 10)
                    || !is(config, "failOffsetXStart", -10) || !is(config, "failOffsetXEnd", 10)) return;
            boolean now = Boolean.FALSE.equals(config.get("enabled"));
            if (now != locked) Utils.logDebug("Swipe controls: player " + (now ? "locked" : "unlocked"));
            locked = now;
        } catch (Throwable ex) {
            Utils.logException("Swipe controls: pan config failure", ex);
        }
    }

    private static boolean is(Map<?, ?> config, String key, int expected) {
        Object value = config.get(key);
        return value instanceof Number && ((Number) value).doubleValue() == expected;
    }

    /** Called by ActivityTracker on every activity resume. */
    public static void onActivityResumed(Activity activity) {
        try {
            if (!isAvailable()) return;
            Window window = activity.getWindow();
            if (window == null) return;
            WeakReference<Filter> installed = filters.get(window);
            if (installed != null && installed.get() != null) return;
            Window.Callback current = window.getCallback();
            if (current == null) return;
            Filter filter = new Filter(current, window, activity);
            window.setCallback((Window.Callback) Proxy.newProxyInstance(
                    Window.Callback.class.getClassLoader(), new Class<?>[]{Window.Callback.class}, filter));
            // Installed once per window; Sentry's later wrapper keeps it in the chain (TextCopy).
            filters.put(window, new WeakReference<>(filter));
            Utils.logDebug("Swipe controls: watching " + activity.getClass().getSimpleName());
        } catch (Throwable ex) {
            Utils.logException("Swipe controls: install failure", ex);
        }
    }

    // ---- touch ----

    /** Window.Callback proxy: takes vertical swipes in the zones, forwards everything else. */
    private static final class Filter implements InvocationHandler {
        /** Not ours, or given up: the gesture goes to the app. */
        private static final int IDLE = 0;
        /** The finger went down in a zone; the app still gets the events. */
        private static final int WATCHING = 1;
        /** The gesture is ours, but has not moved far enough to change the value. */
        private static final int CLAIMED = 2;
        private static final int ADJUSTING = 3;
        /** The adjusting finger lifted while another stays: the rest is dropped. */
        private static final int DROPPING = 4;

        final Window.Callback delegate;
        final WeakReference<Window> window;
        final WeakReference<Activity> activity;
        final float density;

        private int state = IDLE;
        private int control;
        private WeakReference<View> player = new WeakReference<>(null);
        private int pointerId;
        /** The app's playback speed when the finger went down. */
        private double rateAtDown;
        private float downX;
        private float downY;
        private float lastY;
        /** Pixels for one percent. */
        private float perPercent;
        private float value;
        private int shown;
        private int vibratedAt;
        private long vibratedTime;
        private final Volume volume = new Volume();

        Filter(Window.Callback delegate, Window window, Activity activity) {
            this.delegate = delegate;
            this.window = new WeakReference<>(window);
            this.activity = new WeakReference<>(activity);
            this.density = activity.getResources().getDisplayMetrics().density;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            if ("dispatchTouchEvent".equals(method.getName()) && args != null && args.length == 1
                    && args[0] instanceof MotionEvent) {
                MotionEvent event = (MotionEvent) args[0];
                boolean ours;
                try {
                    ours = take(event);
                } catch (Throwable ex) {
                    Utils.logException("Swipe controls: touch failure", ex);
                    // After the cancel the app must not see the rest of the gesture.
                    ours = state >= CLAIMED;
                }
                return ours || delegate.dispatchTouchEvent(event);
            }
            if (method.getDeclaringClass() == Object.class) {
                if ("equals".equals(method.getName())) return proxy == args[0];
                if ("hashCode".equals(method.getName())) return System.identityHashCode(proxy);
                if ("toString".equals(method.getName())) return "SwipeControls.Filter(" + delegate + ")";
            }
            try {
                return method.invoke(delegate, args);
            } catch (InvocationTargetException ex) {
                throw ex.getCause() != null ? ex.getCause() : ex;
            }
        }

        /** @return true if the app must not get the event. */
        private boolean take(MotionEvent event) {
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                if (state == ADJUSTING) finish(); // Its end was lost.
                state = IDLE;
                control = controlAt(event.getX(), event.getY());
                if (control == NONE) return false;
                state = WATCHING;
                pointerId = event.getPointerId(0);
                downX = event.getX();
                downY = event.getY();
                return false;
            }
            switch (state) {
                case IDLE:
                    return false;
                case WATCHING:
                    if (action != MotionEvent.ACTION_MOVE) {
                        // Lifted (a tap), a second finger (pinch), or cancelled.
                        state = IDLE;
                        return false;
                    }
                    return claim(event);
                case CLAIMED:
                case ADJUSTING:
                    if (action == MotionEvent.ACTION_MOVE) {
                        adjust(event);
                    } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                        end(IDLE);
                    } else if (action == MotionEvent.ACTION_POINTER_UP
                            && event.getPointerId(event.getActionIndex()) == pointerId) {
                        end(DROPPING);
                    }
                    return true;
                default:
                    if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) state = IDLE;
                    return true;
            }
        }

        /** Takes the gesture once it is a vertical swipe, or gives it up. */
        private boolean claim(MotionEvent event) {
            float dx = Math.abs(event.getX() - downX);
            float dy = Math.abs(event.getY() - downY);
            float slop = CLAIM_DP * density;
            if (dx < slop && dy < slop) return false;
            // Holding speeds the video up, and the finger may move meanwhile: the app's pan does
            // nothing then. By the speed, not by time: a held finger alone (paused video, the boost
            // turned off) would leave the swipe to that pan, which leaves full screen (review).
            View view = player.get();
            boolean boosted = view != null && ((PlayerAccess) view).patch_getPlaybackRate() != rateAtDown;
            // Sideways so far. The app's pan still waits up to its own limit, and would leave full screen
            // if the finger turned down before it: watch on until that pan has given up too (review).
            boolean sideways = dx >= dy;
            if (sideways && dx <= APP_SIDEWAYS_DP * density && !boosted) return false;
            if (sideways || boosted) {
                state = IDLE;
                return false;
            }
            state = CLAIMED;
            MotionEvent cancel = MotionEvent.obtain(event.getDownTime(), event.getEventTime(),
                    MotionEvent.ACTION_CANCEL, downX, downY, 0);
            cancel.setSource(event.getSource());
            try {
                delegate.dispatchTouchEvent(cancel);
            } finally {
                cancel.recycle();
            }
            adjust(event);
            return true;
        }

        private void adjust(MotionEvent event) {
            int index = event.findPointerIndex(pointerId);
            Activity host = activity.get();
            View view = player.get();
            if (index < 0 || host == null || view == null) return;
            if (PlayerOverlay.Host.findFullScreenPlayer(view.getRootView()) != view
                    || LevelOverlay.isInPictureInPicture(host)) {
                end(DROPPING); // Full screen ended under the finger.
                return;
            }
            float y = event.getY(index);
            if (state == CLAIMED) {
                if (Math.abs(y - downY) < getDistance() * density) return;
                state = ADJUSTING;
                lastY = y;
                perPercent = Math.max(1f, view.getHeight()) * FULL_TRAVEL / getSensitivity();
                value = control == BRIGHTNESS ? PlayerBrightness.currentPercent(host) : volume.start(host);
                shown = Math.round(value);
                vibratedAt = shown;
                showLevel(view);
                return;
            }
            // Up is more. Past an end the value stays there and turns back at once.
            value = Math.max(0f, Math.min(100f, value + (lastY - y) / perPercent));
            lastY = y;
            int now = Math.round(value);
            if (now == shown) return;
            if (control == BRIGHTNESS) {
                PlayerBrightness.swipeTo(host, now);
            } else {
                int allowed = volume.set(now);
                if (allowed != now) {
                    // The device did not go that high (hearing protection) or is fixed.
                    value = allowed;
                    now = allowed; // The same as shown once it stopped there.
                    if (now == shown) return;
                }
            }
            shown = now;
            showLevel(view);
            vibrate(host);
        }

        private void showLevel(View view) {
            if (!isOverlayOn()) return;
            LevelOverlay.Host overlay = LevelOverlay.Host.find(view.getRootView());
            if (overlay == null) return;
            if (control == BRIGHTNESS) {
                overlay.show(view, LevelIcon.BRIGHTNESS, "밝기", shown);
            } else {
                overlay.show(view, shown == 0 ? LevelIcon.MUTE : LevelIcon.VOLUME, "볼륨", shown);
            }
        }

        @SuppressLint("MissingPermission") // The app declares VIBRATE.
        private void vibrate(Context context) {
            if (!isHapticOn()) return;
            boolean atEnd = shown == 0 || shown == 100;
            if (Math.abs(shown - vibratedAt) < getHapticStep() && !atEnd) return;
            vibratedAt = shown;
            long now = SystemClock.uptimeMillis();
            if (now - vibratedTime < HAPTIC_GAP_MS) return;
            vibratedTime = now;
            Vibrator vibrator = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
            if (vibrator == null) return;
            if (Build.VERSION.SDK_INT >= 29) {
                vibrator.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK));
            } else if (Build.VERSION.SDK_INT >= 26) {
                vibrator.vibrate(VibrationEffect.createOneShot(10, VibrationEffect.DEFAULT_AMPLITUDE));
            } else {
                vibrator.vibrate(10);
            }
        }

        private void end(int next) {
            if (state == ADJUSTING) finish();
            state = next;
        }

        private void finish() {
            if (control == BRIGHTNESS) PlayerBrightness.save();
            Utils.logDebug("Swipe controls: " + (control == BRIGHTNESS ? "brightness " : "volume ") + shown + "%");
            Window w = window.get();
            LevelOverlay.Host overlay = w == null ? null : LevelOverlay.Host.find(w.getDecorView());
            if (overlay != null) overlay.hideAfter(getHideDelay());
        }

        /** What a swipe that starts at window (x, y) controls; remembers the player. */
        private int controlAt(float x, float y) {
            int left = getLeft();
            int right = getRight();
            if (left == NONE && right == NONE) return NONE;
            Window w = window.get();
            if (w == null) return NONE;
            View root = w.getDecorView();
            View view = PlayerOverlay.Host.findFullScreenPlayer(root);
            if (view == null || LevelOverlay.isInPictureInPicture(activity.get())) return NONE;
            // Premiere and live TV players have no lock.
            if (locked && ((PlayerAccess) view).patch_hasOsMediaControls()) return NONE;

            int[] at = new int[2];
            view.getLocationInWindow(at);
            float px = x - at[0];
            float py = y - at[1];
            float zone = view.getWidth() * getWidth() / 100f;
            int found = px < zone ? left : px >= view.getWidth() - zone ? right : NONE;
            float margin = Math.max(EDGE_DP * density, view.getHeight() * getMargin() / 100f);
            if (found == NONE || py < margin || py >= view.getHeight() - margin) return NONE;
            if (AppMenu.isDrawerOpen(root) || new Obstacles(view, at, x, y, density).any(root)) return NONE;
            player = new WeakReference<>(view);
            rateAtDown = ((PlayerAccess) view).patch_getPlaybackRate();
            return found;
        }
    }

    /** What is drawn over the player and needs the touch at one point. */
    private static final class Obstacles {
        private final View player;
        private final int playerBottom;
        private final int x;
        private final int y;
        private final float density;
        private final Rect rect = new Rect();
        private boolean controlsShown;

        Obstacles(View player, int[] playerAt, float x, float y, float density) {
            this.player = player;
            this.playerBottom = playerAt[1] + player.getHeight();
            this.x = (int) x;
            this.y = (int) y;
            this.density = density;
        }

        boolean any(View root) {
            // The chat's handle and corner are not clickable.
            if (BookmarkFloat.contains(root, x, y) || FullScreenChat.contains(root, x, y)) return true;
            for (View branch : PlayerOverlay.Host.branchesAbove(player)) {
                if (scan(branch, 1f)) return true;
            }
            // The seek bar is a plain view: its line is left out while a button of the controls is
            // shown at the bottom.
            return controlsShown && y >= playerBottom - CONTROLS_DP * density;
        }

        private boolean scan(View view, float alpha) {
            if (view.getVisibility() != View.VISIBLE) return false;
            alpha *= view.getAlpha();
            // 3.124.0 keeps the controls mounted while they are faded out.
            if (alpha <= 0.3f) return false;
            if (view.getTag() instanceof BookmarkFloat.Host || view.getTag() instanceof FullScreenChat.Host) return false;
            if (view instanceof HorizontalScrollView || view instanceof ScrollView) {
                if (view.getGlobalVisibleRect(rect)) {
                    if (rect.contains(x, y)) return true;
                    // The episode list: its dim closes it, so nothing around it is ours either.
                    if (view instanceof HorizontalScrollView && rect.width() * 2 >= player.getWidth()) return true;
                }
            } else if (view.isClickable() && view.getGlobalVisibleRect(rect)
                    // Premiere and live TV: a view over the whole player that hides the controls.
                    && (rect.width() * 2 < player.getWidth() || rect.height() * 2 < player.getHeight())) {
                if (rect.contains(x, y)) return true;
                if (rect.centerY() >= playerBottom - CONTROLS_DP * density) controlsShown = true;
            }
            if (view instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) view;
                for (int i = 0; i < group.getChildCount(); i++) {
                    if (scan(group.getChildAt(i), alpha)) return true;
                }
            }
            return false;
        }
    }

    // ---- volume ----

    /** The media volume in percent. Devices have about 15 steps; the percent between them is kept here. */
    private static final class Volume {
        /** Hidden AudioManager.FLAG_SHOW_UI_WARNINGS: the hearing protection question, no volume panel. */
        private static final int FLAG_SHOW_UI_WARNINGS = 1 << 10;

        private AudioManager audio;
        private int maximum;
        /** The percent last set; continued from while the device is still at its step. */
        private int last = -1;
        private boolean loggedRefused;

        float start(Context context) {
            audio = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
            maximum = audio == null ? 0 : audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
            if (maximum <= 0) return 0;
            int step = audio.getStreamVolume(AudioManager.STREAM_MUSIC);
            if (last < 0 || stepOf(last) != step) last = percentOf(step);
            return last;
        }

        /** Sets the volume. Returns the percent reached. */
        int set(int percent) {
            if (audio == null || maximum <= 0) return 0;
            int step = stepOf(percent);
            int current = audio.getStreamVolume(AudioManager.STREAM_MUSIC);
            if (step != current) {
                try {
                    audio.setStreamVolume(AudioManager.STREAM_MUSIC, step, FLAG_SHOW_UI_WARNINGS);
                } catch (SecurityException ex) {
                    // Do not disturb.
                    if (!loggedRefused) Utils.logException("Swipe controls: volume refused", ex);
                    loggedRefused = true;
                }
                current = audio.getStreamVolume(AudioManager.STREAM_MUSIC);
            }
            if (current == step) {
                last = percent;
            } else if (last < 0 || stepOf(last) != current) {
                last = percentOf(current);
            } // Else refused at the top of a step: stay there, not back to the step's middle.
            return last;
        }

        /** Anything above 0% is audible. */
        private int stepOf(int percent) {
            return percent <= 0 ? 0 : Math.max(1, Math.round(percent * maximum / 100f));
        }

        private int percentOf(int step) {
            return Math.round(step * 100f / maximum);
        }
    }
}
