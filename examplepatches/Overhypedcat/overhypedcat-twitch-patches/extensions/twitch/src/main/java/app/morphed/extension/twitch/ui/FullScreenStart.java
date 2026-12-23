package app.morphed.extension.twitch.ui;

import android.app.Activity;
import android.content.pm.ActivityInfo;
import android.content.res.Configuration;
import android.graphics.Rect;
import android.graphics.SurfaceTexture;
import android.os.Build;
import android.os.SystemClock;
import android.util.Log;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;

import java.lang.ref.WeakReference;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

import app.morphed.extension.twitch.App;
import app.morphed.extension.twitch.patches.DebugLog;
import app.morphed.extension.twitch.settings.PatchSettings;

/**
 * A stream that is opened starts horizontal: once its screen is there (from a list, or from the mini player), Twitch's
 * own rotate button is pressed for the viewer, by the call that button makes. So turning back, leaving and the phone's
 * auto-rotate go on as after the button. Once a stream opened: a viewer who turns it upright keeps it upright.
 */
public final class FullScreenStart {
    /** The stream's screen, upright and horizontal; shrunk, it is the mini player. */
    static final String STREAM_SCREEN = "theatre-screen";
    /** How long the stream's screen must be away to count as closed (it's made anew as the screen turns). */
    static final long GONE_MS = 500;
    /** How long Twitch has to let go of upright (Home holds it) and to make the turn. */
    static final long TURN_MS = 4_000;
    /**
     * How long the turn waits for the stream's first picture: Twitch makes its video view anew as it turns, and a
     * player just setting up its decoder then fails ("The surface has been released", Twitch's "Error #unknown").
     */
    static final long PICTURE_MS = 2_500;
    private static final long LOOK_GAP_MS = 150, STEP_MS = 50;
    /** The calls at most for one stream: Twitch may set its own orientation right after the first. */
    static final int CALLS_MAX = 3;

    enum Seen { AWAY, SMALL, OPEN }

    enum Step { WAIT, CALL, DONE, GIVE_UP }

    /** Twitch's module for the screen's orientation: the newest one made. */
    private static volatile WeakReference<Object> module = new WeakReference<>(null);
    private static final Opened OPENED = new Opened();
    private static WeakReference<View> screen = new WeakReference<>(null);
    /** The activity the stream's screen was last open in. */
    private static WeakReference<Activity> owner = new WeakReference<>(null);
    private static long lookedAt;
    private static boolean lookQueued;
    /** The turn under way (0: none): when it began, and the calls made for it. */
    private static long turnFrom;
    private static int calls;
    private static long calledAt;

    private FullScreenStart() {
    }

    /** Injected: Twitch made its orientation module. */
    public static void module(Object made) {
        module = new WeakReference<>(made);
    }

    /** Tells a stream opened from one that was there already. */
    static final class Opened {
        private boolean open;
        private long awaySince = -1;

        /** Whether the stream's screen, as seen now, has just been opened. */
        boolean now(Seen seen, long now) {
            if (seen != Seen.OPEN) {
                if (awaySince < 0) awaySince = now;
                if (seen == Seen.SMALL || now - awaySince >= GONE_MS) open = false;
                return false;
            }
            boolean opened = !open || (awaySince >= 0 && now - awaySince >= GONE_MS);
            open = true;
            awaySince = -1;
            return opened;
        }
    }

    /** What a height of the stream's screen in its window is: the mini player takes about a quarter of it. */
    static Seen seen(int height, int window, Seen before) {
        if (height <= 0 || window <= 0) return Seen.AWAY;
        if (height * 100L >= window * 75L) return Seen.OPEN;
        // (between the two it's being dragged or is on its way: what it was)
        return height * 100L <= window * 45L ? Seen.SMALL : before;
    }

    /** Whether a video is in Twitch's mini player: the stream's screen around it, shrunk (nearly as wide as before). */
    public static boolean inMiniPlayer(View video) {
        for (ViewParent parent = video.getParent(); parent instanceof View; parent = parent.getParent()) {
            View around = (View) parent;
            if (!STREAM_SCREEN.equals(InterfaceTweaks.testId(video.getContext(), around))) continue;
            Rect area = new Rect();
            return around.getGlobalVisibleRect(area)
                    && seen(area.height(), around.getRootView().getHeight(), Seen.OPEN) == Seen.SMALL;
        }
        return false;
    }

    private static Seen last = Seen.AWAY;

    /** A layout pass of a screen's window (main thread). */
    static void look(Activity activity, View root) {
        if (!PatchSettings.get(PatchSettings.OPEN_FULL_SCREEN)) {
            turnFrom = 0;
            return;
        }
        long now = SystemClock.uptimeMillis();
        if (now - lookedAt < LOOK_GAP_MS) { // (a last look after a run of passes: none may come by itself)
            if (!lookQueued) {
                lookQueued = true;
                root.postDelayed(() -> {
                    lookQueued = false;
                    safely(() -> look(activity, root));
                }, LOOK_GAP_MS);
            }
            return;
        }
        lookedAt = now;
        // (the app left or the phone locked: Android hides the window, the stream is still open in it)
        if (root.getVisibility() != View.VISIBLE) return;
        // (in picture in picture the stream fills its small window: nothing opened or closed)
        if (Build.VERSION.SDK_INT >= 24 && activity.isInPictureInPictureMode()) return;
        View view = screen.get();
        if (view == null || !view.isAttachedToWindow() || view.getRootView() != root) {
            view = find(activity, root);
            screen = new WeakReference<>(view);
        }
        Rect area = new Rect();
        boolean shown = view != null && view.isShown() && view.getGlobalVisibleRect(area);
        Activity streams = owner.get();
        // (another activity over the stream's, a purchase say: the stream is still open under it)
        if (!shown && streams != null && streams != activity && !streams.isDestroyed()) return;
        last = seen(shown ? area.height() : 0, root.getHeight(), last);
        if (last == Seen.OPEN && streams != activity) owner = new WeakReference<>(activity);
        if (OPENED.now(last, now)) {
            turnFrom = now;
            calls = 0;
            step(activity);
        } else if (last != Seen.OPEN && turnFrom != 0) {
            turnFrom = 0; // (closed again before the turn)
        }
    }

    private static View find(Activity activity, View view) {
        if (STREAM_SCREEN.equals(InterfaceTweaks.testId(activity, view))) return view;
        if (!(view instanceof ViewGroup)) return null;
        ViewGroup group = (ViewGroup) view;
        for (int i = group.getChildCount() - 1; i >= 0; i--) {
            View found = find(activity, group.getChildAt(i));
            if (found != null) return found;
        }
        return null;
    }

    /**
     * What to do now for the turn of an opened stream: Twitch's Home holds the app upright until the stream's screen
     * lets the phone decide (USER); called before that, the turn would be undone. Once called, upright asked for means
     * the viewer turned back or left; USER again means Twitch let go only then, so the call is made once more.
     */
    static Step step(int asked, boolean horizontal, boolean picture, int calls, long sinceStart, long sinceCall) {
        boolean askedHorizontal = asked == ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                || asked == ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE;
        if (horizontal && (calls == 0 || sinceCall >= 1_000)) return Step.DONE;
        boolean upright = asked == ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT
                || asked == ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                || asked == ActivityInfo.SCREEN_ORIENTATION_USER_PORTRAIT; // (the rotate button's own upright)
        if (calls > 0 && upright) return Step.DONE;
        if (sinceStart > TURN_MS) return calls > 0 && askedHorizontal ? Step.DONE : Step.GIVE_UP;
        // (horizontal already: the button would turn it back)
        if (upright || askedHorizontal || horizontal) return Step.WAIT;
        if (calls == 0 && !picture && sinceStart < PICTURE_MS) return Step.WAIT;
        return calls < CALLS_MAX && (calls == 0 || sinceCall >= 200) ? Step.CALL : Step.WAIT;
    }

    private static void step(Activity activity) {
        if (turnFrom == 0) return;
        if (activity.isFinishing() || activity.isDestroyed()
                || (Build.VERSION.SDK_INT >= 24 && (activity.isInPictureInPictureMode() || activity.isInMultiWindowMode()))) {
            turnFrom = 0; // (in a split screen the app can't turn, Twitch's button does nothing there either)
            return;
        }
        long now = SystemClock.uptimeMillis();
        boolean horizontal = activity.getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE;
        Step step = step(activity.getRequestedOrientation(), horizontal, calls > 0 || picture(screen.get()), calls, now - turnFrom, now - calledAt);
        if (step == Step.CALL) {
            Object twitch = module.get();
            if (twitch != null) {
                calls++;
                calledAt = now;
                press(twitch);
            } // (not made yet: looked for again on the next step)
        } else if (step == Step.DONE) {
            turnFrom = 0;
            Behaviour.worked(PatchSettings.OPEN_FULL_SCREEN);
            return;
        } else if (step == Step.GIVE_UP) {
            turnFrom = 0;
            Behaviour.failed(PatchSettings.OPEN_FULL_SCREEN, module.get() == null
                    ? "Twitch's rotate button wasn't found, the stream stayed upright"
                    : "Twitch kept the stream upright");
            return;
        }
        App.MAIN.postDelayed(() -> safely(() -> step(activity)), STEP_MS);
    }

    /** Whether a video under {@code view} shows a picture: its texture took a frame. */
    private static boolean picture(View view) {
        if (view instanceof TextureView) {
            SurfaceTexture texture = ((TextureView) view).getSurfaceTexture();
            return texture != null && texture.getTimestamp() != 0;
        }
        if (!(view instanceof ViewGroup)) return false;
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) {
            if (picture(group.getChildAt(i))) return true;
        }
        return false;
    }

    /** Twitch's rotate button: toggle(Promise) of its module, the promise only told apart to say what went wrong. */
    private static void press(Object twitch) {
        try {
            Method toggle = null;
            for (Method method : twitch.getClass().getMethods()) {
                if (method.getName().equals("toggle") && method.getParameterTypes().length == 1) toggle = method;
            }
            if (toggle == null) throw new NoSuchMethodException("toggle");
            Class<?> promise = toggle.getParameterTypes()[0];
            Object told = Proxy.newProxyInstance(promise.getClassLoader(), new Class<?>[]{promise}, (proxy, method, args) -> {
                if (method.getName().equals("reject")) {
                    Behaviour.failed(PatchSettings.OPEN_FULL_SCREEN,
                            "Twitch couldn't turn the screen: " + java.util.Arrays.toString(args));
                }
                if (method.getReturnType() == boolean.class) return proxy == args[0];
                if (method.getReturnType() == int.class) return System.identityHashCode(proxy);
                return null;
            });
            toggle.invoke(twitch, told);
            DebugLog.log("Behaviour: a stream opened, turned to full screen after "
                    + (SystemClock.uptimeMillis() - turnFrom) + " ms");
        } catch (Throwable t) {
            failed(t instanceof InvocationTargetException && t.getCause() != null ? t.getCause() : t);
        }
    }

    private static void failed(Throwable t) {
        turnFrom = 0;
        Log.e(App.TAG, "Turning an opened stream failed", t);
        Behaviour.failed(PatchSettings.OPEN_FULL_SCREEN,
                "a stream couldn't be turned: " + InterfacePrelude.describe(t));
    }

    static void safely(Runnable work) {
        try {
            work.run();
        } catch (Throwable t) {
            failed(t);
        }
    }
}
