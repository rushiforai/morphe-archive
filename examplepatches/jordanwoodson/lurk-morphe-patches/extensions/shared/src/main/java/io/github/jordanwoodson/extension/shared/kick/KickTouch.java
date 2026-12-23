package io.github.jordanwoodson.extension.shared.kick;

import android.app.Activity;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioManager;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Base64;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityManager;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import io.github.jordanwoodson.extension.shared.Logger;
import io.github.jordanwoodson.extension.shared.Strings;
import io.github.jordanwoodson.extension.shared.ScreenBrightness;
import io.github.jordanwoodson.extension.shared.settings.Settings;

/**
 * Touches on Kick's player. Kick's player controls are React Native views over the native player view, so the
 * touch is taken where it enters the app, in MainActivity.dispatchTouchEvent, and only when it starts on the
 * player view.
 *
 * Player gestures: in landscape, a vertical swipe on the left of the video changes the window's brightness, on
 * the right the media volume. The brightness goes back to the system's with the first touch after the app left
 * landscape or the player left the screen. Kick's own taps and its swipes out of fullscreen (in the middle of the video) are left
 * alone: a touch only becomes a swipe once it moves vertically past the touch slop, and then the rest of the app
 * gets a cancel.
 *
 * Refresh stream: a long press on the video (any orientation, the same area) loads the stream again, from a new
 * address when the one it plays has expired; Kick gets a cancel, so the press doesn't end as a tap on its controls. Kick's mini player, which is the same view scaled down
 * by a parent, keeps its own touches, and so does a sheet of Kick's that is open over the video.
 *
 * Hold for 2x speed: the same long press while a recording plays; the video is fast until the finger lifts (KickSpeed).
 */
@SuppressWarnings("unused")
public final class KickTouch {
    static final String GESTURES = "player_gestures";
    static final String REFRESH = "refresh_stream";

    private static final int IDLE = 0;
    private static final int CANDIDATE = 1;
    private static final int SWIPE = 2;
    /** A long press reloaded the stream; the rest of the touch is Lurk's. */
    private static final int PRESSED = 3;
    /** A long press plays the video at 2x until the finger lifts; the touch is Lurk's. */
    private static final int HOLDING = 4;

    /** Under this scale the player is Kick's mini player (0.49 to 0.65 of its size), not a video being watched. */
    private static final float SHRUNK = 0.95f;

    /** The React Native view that holds Kick's open screens, the topmost last. The patch checks the name. */
    private static final String SCREENS = "com.swmansion.rnscreens.ScreenStack";

    private static final Pattern EXPIRES = Pattern.compile("\"exp\"\\s*:\\s*(\\d{1,12})");
    /** An address that ends this soon may end before it is loaded. */
    private static final long EXPIRES_SOON_MS = 15_000;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static int state = IDLE;
    private static int pointer;
    private static float downX;
    private static float downY;
    private static float height;
    private static float start;
    private static boolean swipe;
    private static boolean press;
    private static long downTime;
    private static float rawX;
    private static float rawY;
    private static WeakReference<View> pressedView = new WeakReference<>(null);
    private static WeakReference<Activity> pressedActivity = new WeakReference<>(null);
    private static boolean brightness;
    private static boolean brightnessSet;
    private static WeakReference<TextView> indicator = new WeakReference<>(null);
    private static final Runnable HIDE = KickTouch::hideIndicator;
    private static final Runnable LONG_PRESS = KickTouch::longPress;

    private KickTouch() {
    }

    /**
     * Injection point: the start of the dispatchTouchEvent the patch adds to MainActivity, with Kick's player view
     * class (VideoView). True consumes the event; false lets the activity dispatch it as usual.
     */
    public static boolean dispatch(Activity activity, MotionEvent event, Class<?> playerView) {
        if (activity == null || event == null || playerView == null) return false;
        try {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    // A hold whose end never came (the window lost the touch).
                    if (state == HOLDING) release();
                    state = IDLE;
                    MAIN.removeCallbacks(LONG_PRESS);
                    resetBrightness(activity, playerView);
                    if (begin(activity, event, playerView)) state = CANDIDATE;
                    return false;
                case MotionEvent.ACTION_MOVE:
                    if (state == CANDIDATE) return move(activity, event);
                    if (state == SWIPE) {
                        int index = event.findPointerIndex(pointer);
                        if (index >= 0) apply(activity, (downY - event.getY(index)) / height);
                        return true;
                    }
                    return state == PRESSED || state == HOLDING;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    MAIN.removeCallbacks(LONG_PRESS);
                    boolean claimed = state == SWIPE || state == PRESSED || state == HOLDING;
                    if (state == HOLDING) release();
                    if (state == SWIPE) {
                        MAIN.removeCallbacks(HIDE);
                        MAIN.postDelayed(HIDE, 700);
                    }
                    state = IDLE;
                    return claimed;
                default:
                    // A second finger: leave pinch to zoom and the rest to Kick.
                    MAIN.removeCallbacks(LONG_PRESS);
                    // Kick had its cancel for the finger that holds: what more comes of that touch stays Lurk's.
                    if (state == HOLDING) return true;
                    if (state == SWIPE || state == PRESSED) {
                        if (state == SWIPE) hideIndicator();
                        state = IDLE;
                        return true;
                    }
                    state = IDLE;
                    return false;
            }
        } catch (Throwable t) {
            if (state == HOLDING) release();
            state = IDLE;
            MAIN.removeCallbacks(LONG_PRESS);
            Logger.d("player touch: " + t);
            return false;
        }
    }

    private static boolean on(String key) {
        return Settings.isRegistered(key) && Settings.isEnabled(key);
    }

    /** Whether a touch here may become one of Lurk's gestures: it starts on the player, away from its edges. */
    private static boolean begin(Activity activity, MotionEvent event, Class<?> type) {
        boolean gestures = on(GESTURES);
        boolean refresh = on(REFRESH);
        if (!gestures && !refresh && !on(KickSpeed.HOLD)) return false;
        if (event.getPointerCount() != 1 || activity.isInPictureInPictureMode()) return false;
        AccessibilityManager accessibility = (AccessibilityManager) activity.getSystemService(Context.ACCESSIBILITY_SERVICE);
        if (accessibility != null && accessibility.isTouchExplorationEnabled()) return false;
        View decor = activity.getWindow().getDecorView();
        float x = event.getRawX();
        float y = event.getRawY();
        View[] found = new View[1];
        Rect rect = playerAt(decor, type, (int) x, (int) y, found);
        // The mini player's touches are Kick's: it is moved, resized and opened with the same finger.
        if (rect == null || shrunk(found[0]) || covered(found[0])) return false;
        // Leave the top edge (system bars, the minimize and settings buttons) and the seek bar at the bottom alone.
        if (y < rect.top + rect.height() * 0.15f || y > rect.bottom - rect.height() * 0.2f) return false;
        float relative = (x - rect.left) / rect.width();
        // Swipes: landscape, a player at least half the window wide, its left or right side.
        swipe = gestures && rect.width() >= decor.getWidth() / 2 && (relative <= 0.35f || relative >= 0.65f)
                && activity.getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE;
        // Refresh stream and Hold for 2x speed: a long press anywhere on the video, in either orientation.
        press = refresh || KickSpeed.takes(found[0]);
        if (!swipe && !press) return false;
        pointer = event.getPointerId(0);
        downX = event.getX();
        downY = event.getY();
        height = Math.max(1, rect.height());
        brightness = relative <= 0.35f;
        if (press) {
            downTime = event.getDownTime();
            rawX = x;
            rawY = y;
            pressedView = new WeakReference<>(found[0]);
            pressedActivity = new WeakReference<>(activity);
            MAIN.postDelayed(LONG_PRESS, ViewConfiguration.getLongPressTimeout());
        }
        return true;
    }

    private static boolean move(Activity activity, MotionEvent event) {
        int index = event.findPointerIndex(pointer);
        if (index < 0 || event.getPointerCount() > 1) {
            state = IDLE;
            MAIN.removeCallbacks(LONG_PRESS);
            return false;
        }
        float dx = event.getX(index) - downX;
        float dy = event.getY(index) - downY;
        int slop = ViewConfiguration.get(activity).getScaledTouchSlop();
        if (Math.abs(dx) <= slop && Math.abs(dy) <= slop) return false;
        // Past the touch slop it's no long press any more.
        MAIN.removeCallbacks(LONG_PRESS);
        if (swipe && Math.abs(dy) > 2 * Math.abs(dx)) {
            if (!claim(activity)) {
                state = IDLE;
                return false;
            }
            state = SWIPE;
            downY = event.getY(index);
            // The rest of the app saw the touch go down; it gets a cancel instead of the swipe.
            MotionEvent cancel = MotionEvent.obtain(event);
            cancel.setAction(MotionEvent.ACTION_CANCEL);
            activity.getWindow().superDispatchTouchEvent(cancel);
            cancel.recycle();
            return true;
        }
        state = IDLE;
        return false;
    }

    // ---------------------------------------------------------------------------------------------
    // A long press on the video: Hold for 2x speed while a recording plays, else Refresh stream loads it again

    /** The touch stayed down on the video, within the touch slop, for the long-press timeout. */
    private static void longPress() {
        try {
            pressed();
        } catch (Throwable t) {
            if (state == HOLDING) release();
            state = IDLE;
            Logger.d("long press: " + t);
        }
    }

    private static void pressed() {
        if (state != CANDIDATE || !press) return;
        View view = pressedView.get();
        Activity activity = pressedActivity.get();
        boolean hold = view != null && KickSpeed.takes(view);
        if (view == null || activity == null || !(hold ? KickSpeed.hold(view) : on(REFRESH) && refresh(view))) {
            state = IDLE;
            return;
        }
        state = hold ? HOLDING : PRESSED;
        view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
        // Kick saw the touch go down; it gets a cancel, so the long press doesn't end as its tap.
        MotionEvent cancel = MotionEvent.obtain(downTime, SystemClock.uptimeMillis(), MotionEvent.ACTION_CANCEL, rawX, rawY, 0);
        activity.getWindow().superDispatchTouchEvent(cancel);
        cancel.recycle();
        // In portrait the middle of the window is under the video: the label goes on the video's upper part.
        Rect video = bounds(view);
        showIndicator(activity, hold ? Strings.t("2x speed") : Strings.t("Refreshing stream"), video.top + video.height() / 5);
        // A hold's stays until the finger lifts.
        if (!hold) MAIN.postDelayed(HIDE, 1200);
    }

    /** The end of a hold: the speed the video had, and no label. */
    private static void release() {
        try {
            KickSpeed.release();
        } catch (RuntimeException e) {
            Logger.d("hold speed: " + e);
        }
        hideIndicator();
    }

    /**
     * Loads the player view's stream again from the source Kick gave its player, through the player's own prepare, as
     * Kick does for a new stream. A video (a stream with a duration) then seeks back to where it was. True when there
     * was a stream to load.
     */
    static boolean refresh(View view) {
        if (expired(address(view))) {
            askForAddress(view, Collections.singletonMap("reason", "expired"));
            Logger.i("refresh stream: asked Kick for a new address");
            return true;
        }
        Object duration = duration(view);
        int seconds = position(view);
        if (!reload(view)) {
            Logger.d("refresh stream: no stream to reload");
            return false;
        }
        boolean video = duration instanceof Long && (Long) duration > 0 && (Long) duration < 1000L * 60 * 60 * 24 * 7;
        if (video && seconds > 0) seek(view, seconds);
        // Always written, so without the position and the length, which together can name a video.
        Logger.i("refresh stream: reloaded");
        Logger.d("refresh stream: " + (video && seconds > 0 ? "back at " + seconds + " s" : "not seeked")
                + " (duration " + duration + ")");
        return true;
    }

    /**
     * Whether the address of a live stream was only good until now. Kick's hold for ten minutes: the stream plays on,
     * but loading the address again after that is refused and ends it in an error. The end is in the address, in the
     * second part of its token, a JSON object in Base64.
     */
    static boolean expired(String address) {
        int token = address == null ? -1 : address.indexOf("token=");
        if (token < 0) return false;
        String[] parts = address.substring(token).split("[.&]");
        if (parts.length < 2) return false;
        try {
            Matcher end = EXPIRES.matcher(new String(Base64.decode(parts[1], Base64.URL_SAFE), StandardCharsets.UTF_8));
            return end.find() && Long.parseLong(end.group(1)) * 1000 < System.currentTimeMillis() + EXPIRES_SOON_MS;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    /** Bridged at patch time: the address the view's player plays, or null. */
    private static String address(View view) {
        return null;
    }

    /**
     * Bridged at patch time: the view's player tells Kick's JavaScript that its source has to be loaded again, for
     * which that fetches a new address and hands it to the player.
     */
    private static void askForAddress(View view, Object event) {
    }

    /** Bridged at patch time: the view's player loads its committed source again. True when there was one. */
    private static boolean reload(View view) {
        return false;
    }

    /** Bridged at patch time: the duration of the view's Media3 player (a Long, milliseconds), or null when live. */
    private static Object duration(View view) {
        return null;
    }

    /** Bridged at patch time: the position of the view's Media3 player, in whole seconds. */
    private static int position(View view) {
        return 0;
    }

    /** Bridged at patch time: the view's Media3 player seeks to [seconds]. */
    private static void seek(View view, double seconds) {
    }

    // ---------------------------------------------------------------------------------------------
    // Player gestures: brightness and volume

    private static boolean claim(Activity activity) {
        if (brightness) {
            float current = activity.getWindow().getAttributes().screenBrightness;
            if (current < 0) current = ScreenBrightness.system(activity);
            start = current;
        } else {
            AudioManager audio = (AudioManager) activity.getSystemService(Context.AUDIO_SERVICE);
            if (audio == null) return false;
            start = audio.getStreamVolume(AudioManager.STREAM_MUSIC);
        }
        return true;
    }

    private static void apply(Activity activity, float fraction) {
        String text;
        if (brightness) {
            Window window = activity.getWindow();
            float value = Math.max(0.01f, Math.min(1f, start + fraction));
            WindowManager.LayoutParams attributes = window.getAttributes();
            attributes.screenBrightness = value;
            window.setAttributes(attributes);
            brightnessSet = true;
            text = Strings.format("Brightness %d%%", Math.round(value * 100));
        } else {
            AudioManager audio = (AudioManager) activity.getSystemService(Context.AUDIO_SERVICE);
            if (audio == null) return;
            int max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
            int value = Math.max(0, Math.min(max, Math.round(start + fraction * max)));
            if (value != audio.getStreamVolume(AudioManager.STREAM_MUSIC)) {
                audio.setStreamVolume(AudioManager.STREAM_MUSIC, value, 0);
            }
            text = Strings.format("Volume %d%%", Math.round(value * 100f / Math.max(1, max)));
        }
        showIndicator(activity, text, 0);
    }

    /**
     * Away from the video, the window's brightness goes back to the system's, if a swipe changed it: out of
     * landscape, or with no player wide enough for a swipe on screen any more. The second matters where the app
     * stays in landscape (a tablet, a foldable, a phone locked to landscape): the override is on the app's one
     * window, and would otherwise outlast the stream for as long as the app runs.
     */
    private static void resetBrightness(Activity activity, Class<?> playerView) {
        if (!brightnessSet) return;
        if (activity.getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE) {
            View decor = activity.getWindow().getDecorView();
            if (widePlayer(decor, playerView, decor.getWidth() / 2)) return;
        }
        brightnessSet = false;
        Window window = activity.getWindow();
        WindowManager.LayoutParams attributes = window.getAttributes();
        attributes.screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE;
        window.setAttributes(attributes);
    }

    /** Shows the label in the middle of the window, or with its middle at {@code y} on the screen unless that is 0. */
    private static void showIndicator(Activity activity, String text, int y) {
        ViewGroup decor = (ViewGroup) activity.getWindow().getDecorView();
        TextView view = indicator.get();
        if (view == null || view.getParent() != decor) {
            if (view != null && view.getParent() instanceof ViewGroup) ((ViewGroup) view.getParent()).removeView(view);
            float density = activity.getResources().getDisplayMetrics().density;
            view = new TextView(activity);
            view.setTextColor(Color.WHITE);
            view.setTextSize(16);
            int padding = Math.round(12 * density);
            view.setPadding(padding * 2, padding, padding * 2, padding);
            GradientDrawable background = new GradientDrawable();
            background.setColor(0xB3000000);
            background.setCornerRadius(12 * density);
            view.setBackground(background);
            view.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            decor.addView(view, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
            indicator = new WeakReference<>(view);
        }
        int[] window = new int[2];
        if (y != 0) decor.getLocationOnScreen(window);
        view.setTranslationY(y == 0 ? 0 : y - window[1] - decor.getHeight() / 2f);
        view.setText(text);
        view.setVisibility(View.VISIBLE);
        MAIN.removeCallbacks(HIDE);
    }

    private static void hideIndicator() {
        TextView view = indicator.get();
        if (view != null && view.getParent() instanceof ViewGroup) ((ViewGroup) view.getParent()).removeView(view);
        indicator = new WeakReference<>(null);
    }

    // ---------------------------------------------------------------------------------------------
    // The player under a touch

    /**
     * The on-screen bounds of the largest shown player view (an instance of {@code type}) that contains the
     * point, or null. When {@code found} is given, its first element receives that view.
     */
    static Rect playerAt(View root, Class<?> type, int x, int y, View[] found) {
        View[] best = new View[1];
        Rect[] bounds = new Rect[1];
        search(root, type, x, y, best, bounds);
        if (found != null) found[0] = best[0];
        return bounds[0];
    }

    /** Whether a shown player view (an instance of {@code type}) at least {@code width} wide is under {@code view}. */
    private static boolean widePlayer(View view, Class<?> type, int width) {
        if (view.getVisibility() != View.VISIBLE) return false;
        if (type.isInstance(view)) return view.getWidth() * scale(view, false) >= width && view.getHeight() > 0 && view.isShown() && !shrunk(view);
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                if (widePlayer(group.getChildAt(i), type, width)) return true;
            }
        }
        return false;
    }

    /**
     * How large the view is drawn, against its own width or height: its scale times that of every parent.
     * getLocationOnScreen counts those in, the view's width and height don't.
     */
    private static float scale(View view, boolean vertical) {
        float scale = 1;
        for (Object at = view; at instanceof View; at = ((View) at).getParent()) {
            scale *= Math.abs(vertical ? ((View) at).getScaleY() : ((View) at).getScaleX());
        }
        return scale;
    }

    private static boolean shrunk(View view) {
        return scale(view, false) < SHRUNK || scale(view, true) < SHRUNK;
    }

    /**
     * Whether Kick shows a sheet (settings, quality, a user), which is a screen of its own above the player's. In
     * landscape it lies over the video, and what is touched there is the sheet or the way to close it.
     */
    private static boolean covered(View view) {
        for (Object at = view; at instanceof View; at = ((View) at).getParent()) {
            Object parent = ((View) at).getParent();
            if (parent == null || !SCREENS.equals(parent.getClass().getName())) continue;
            ViewGroup screens = (ViewGroup) parent;
            for (int i = screens.getChildCount() - 1; i >= 0 && screens.getChildAt(i) != at; i--) {
                if (screens.getChildAt(i).getVisibility() == View.VISIBLE) return true;
            }
        }
        return false;
    }

    /** Where the view is drawn on the screen. */
    private static Rect bounds(View view) {
        int[] location = new int[2];
        view.getLocationOnScreen(location);
        return new Rect(location[0], location[1], location[0] + Math.round(view.getWidth() * scale(view, false)),
                location[1] + Math.round(view.getHeight() * scale(view, true)));
    }

    private static void search(View view, Class<?> type, int x, int y, View[] best, Rect[] bounds) {
        if (view.getVisibility() != View.VISIBLE) return;
        if (type.isInstance(view)) {
            if (view.getWidth() <= 0 || view.getHeight() <= 0 || !view.isShown()) return;
            Rect rect = bounds(view);
            if (rect.contains(x, y) && (bounds[0] == null
                    || (long) rect.width() * rect.height() > (long) bounds[0].width() * bounds[0].height())) {
                best[0] = view;
                bounds[0] = rect;
            }
            return;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) search(group.getChildAt(i), type, x, y, best, bounds);
        }
    }
}
