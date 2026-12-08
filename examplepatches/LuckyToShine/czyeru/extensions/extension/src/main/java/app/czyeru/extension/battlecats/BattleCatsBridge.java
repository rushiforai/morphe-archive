package app.czyeru.extension.battlecats;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.opengl.GLSurfaceView;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import java.lang.reflect.Method;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Connects the game's activity to the features. The patched game calls the on* methods.
 * <p>
 * Nothing here touches save data or the network. Input is limited to ordinary taps.
 */
@SuppressWarnings("unused")
public final class BattleCatsBridge {
    private static final String TAG = "BattleCatsBridge";

    /** Results for request codes 0x7BC0 to 0x7BCF are ours and are not passed to the game. */
    public static final int REQUEST_BASE = 0x7BC0;

    /** Faster than this is not a normal tap rate, and shorter holds may fall between two frames. */
    private static final long MIN_PERIOD_MS = 100;
    private static final long HOLD_MS = 50;
    /** Lets a dialog that started the run close first. */
    private static final long START_DELAY_MS = 300;

    private static final int ACTION_DOWN = 0;
    private static final int ACTION_UP = 1;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final CopyOnWriteArrayList<Listener> LISTENERS = new CopyOnWriteArrayList<>();

    private static volatile Activity activity;
    private static volatile String scene = "";
    private static volatile boolean resumed;
    private static volatile TapRun run;
    private static volatile int touches;

    /** UI thread only. */
    private static Overlay overlay;

    private BattleCatsBridge() {
    }

    /** All calls arrive on the UI thread except onFrame (GL thread) and onBitmap (game thread). */
    public interface Listener {
        /** The raw marker, for example "PowerUpInit_S" (loading) or "PowerUpInit_E" (ready). */
        default void onScene(String scene) {
        }

        default void onFrame() {
        }

        default void onActivityResult(int req, int res, Intent data) {
        }

        default void onPause() {
        }

        /** Return the same bitmap to leave it alone. Never null when called. */
        default Bitmap onBitmap(Bitmap b) {
            return b;
        }
    }

    /** Called once on the UI thread when a run ends: done, stopped, touch, scene, pause, focus, error. */
    public interface TapCancel {
        void onCancelled(String reason);
    }

    public static void register(Listener l) {
        if (l != null) LISTENERS.addIfAbsent(l);
    }

    public static String scene() {
        return scene;
    }

    public static Activity activity() {
        return activity;
    }

    public static void runOnUi(final Runnable r) {
        MAIN.post(() -> {
            try {
                r.run();
            } catch (Throwable t) {
                Log.w(TAG, "UI task failed", t);
            }
        });
    }

    // Called by the game.

    public static void onCreate(Activity a) {
        try {
            overlay = null;
            scene = "";
            activity = a;
        } catch (Throwable t) {
            Log.w(TAG, "onCreate", t);
        }
    }

    public static void onResume(Activity a) {
        resumed = true;
    }

    public static void onPause(Activity a) {
        resumed = false;
        endRun("pause");
        for (Listener l : LISTENERS) {
            try {
                l.onPause();
            } catch (Throwable t) {
                Log.w(TAG, "onPause", t);
            }
        }
    }

    public static void onDestroy(Activity a) {
        endRun("pause");
        if (activity == a) {
            activity = null;
            overlay = null;
        }
    }

    /** True if the result belongs to us and the game must not see it. */
    public static boolean onActivityResult(int req, int res, Intent data) {
        for (Listener l : LISTENERS) {
            try {
                l.onActivityResult(req, res, data);
            } catch (Throwable t) {
                Log.w(TAG, "onActivityResult", t);
            }
        }
        return req >= REQUEST_BASE && req < REQUEST_BASE + 16;
    }

    public static void onBreadcrumb(final String s) {
        try {
            // Main menu markers carry a number, for example "MainMenuInit_S[0]".
            if (s == null || !s.matches(".*_[SE](\\[[^\\]]*\\])?")) return;
            scene = s;
            endRun("scene");
            runOnUi(() -> {
                for (Listener l : LISTENERS) {
                    try {
                        l.onScene(s);
                    } catch (Throwable t) {
                        Log.w(TAG, "onScene", t);
                    }
                }
            });
        } catch (Throwable t) {
            Log.w(TAG, "onBreadcrumb", t);
        }
    }

    public static void onFrame() {
        for (Listener l : LISTENERS) {
            try {
                l.onFrame();
            } catch (Throwable t) {
                Log.w(TAG, "onFrame", t);
            }
        }
    }

    /** Real touches only. The UP of a stopped run is queued before the game queues this touch. */
    public static void onUserTouch(MotionEvent e) {
        touches++;
        endRun("touch");
    }

    public static Bitmap onBitmap(Bitmap b) {
        if (b == null) return null;
        Bitmap result = b;
        for (Listener l : LISTENERS) {
            try {
                Bitmap changed = l.onBitmap(result);
                if (changed != null) result = changed;
            } catch (Throwable t) {
                Log.w(TAG, "onBitmap", t);
            }
        }
        return result;
    }

    // Overlay.

    /**
     * UI thread only. Null when there is no activity. Call it again for each use: it is re-added if
     * the game replaced the content view (it does so inside onCreate).
     */
    public static FrameLayout overlay() {
        Activity a = activity;
        if (a == null) return null;
        if (overlay == null) overlay = new Overlay(a);
        if (overlay.getParent() == null) {
            a.addContentView(overlay, new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        }
        return overlay;
    }

    /** Not clickable, so touches that miss every child continue to the game view below. */
    private static final class Overlay extends FrameLayout {
        Overlay(Context c) {
            super(c);
        }

        @Override
        public boolean dispatchTouchEvent(MotionEvent e) {
            int action = e.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_POINTER_DOWN) {
                onUserTouch(e);
            }
            return super.dispatchTouchEvent(e);
        }
    }

    /** Changes with every real touch, so a feature can notice one between two runs. UI thread. */
    static int touches() {
        return touches;
    }

    /** Dragging {@code handle} moves {@code target}. A press without movement is still a click. */
    static void makeDraggable(final View handle, final View target, final Runnable moved) {
        final int slop = ViewConfiguration.get(handle.getContext()).getScaledTouchSlop();
        handle.setOnTouchListener(new View.OnTouchListener() {
            private float startX;
            private float startY;
            private float viewX;
            private float viewY;
            private boolean dragging;

            @Override
            public boolean onTouch(View v, MotionEvent e) {
                switch (e.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        startX = e.getRawX();
                        startY = e.getRawY();
                        viewX = target.getX();
                        viewY = target.getY();
                        dragging = false;
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        float dx = e.getRawX() - startX;
                        float dy = e.getRawY() - startY;
                        if (!dragging && Math.hypot(dx, dy) < slop) return true;
                        dragging = true;
                        View parent = (View) target.getParent();
                        if (parent == null) return true;
                        target.setX(clamp(viewX + dx, parent.getWidth() - target.getWidth()));
                        target.setY(clamp(viewY + dy, parent.getHeight() - target.getHeight()));
                        return true;
                    case MotionEvent.ACTION_UP:
                        if (dragging) {
                            if (moved != null) moved.run();
                        } else {
                            v.performClick();
                        }
                        return true;
                    default:
                        return true;
                }
            }
        });
    }

    private static float clamp(float value, float max) {
        return Math.max(0f, Math.min(value, Math.max(0f, max)));
    }

    // Taps.

    /**
     * @param xyFractions points as {x, y}, each 0..1 of the game view, used in turn.
     * @param count       total number of taps.
     * @param periodMs    time between taps, at least 100 ms.
     * @return false if a run is active, the game is not in front, or the input is invalid.
     */
    public static boolean startTaps(float[][] xyFractions, int count, long periodMs, TapCancel done) {
        try {
            Activity a = activity;
            GLSurfaceView view = glView(a);
            if (view == null || !resumed || count <= 0
                    || xyFractions == null || xyFractions.length == 0) return false;
            float[][] points = new float[xyFractions.length][];
            for (int i = 0; i < points.length; i++) {
                float[] p = xyFractions[i];
                if (p == null || p.length != 2 || !inUnit(p[0]) || !inUnit(p[1])) return false;
                points[i] = p.clone();
            }
            Method touch = a.getClass().getMethod("appTouch",
                    int.class, int.class, float.class, float.class, float.class);
            TapRun r = new TapRun(a, view, touch, points, count,
                    Math.max(MIN_PERIOD_MS, periodMs), done);
            synchronized (BattleCatsBridge.class) {
                if (run != null) return false;
                run = r;
            }
            MAIN.postDelayed(r, START_DELAY_MS);
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "startTaps", t);
            return false;
        }
    }

    public static void stopTaps() {
        endRun("stopped");
    }

    private static boolean inUnit(float f) {
        return f >= 0f && f <= 1f;
    }

    static GLSurfaceView glView(Activity a) throws Exception {
        if (a == null) return null;
        return (GLSurfaceView) a.getClass().getMethod("getGLView").invoke(a);
    }

    private static void endRun(String reason) {
        try {
            TapRun r = run;
            if (r != null) r.end(reason);
        } catch (Throwable t) {
            Log.w(TAG, "endRun", t);
        }
    }

    private static final class TapRun implements Runnable {
        private final Activity owner;
        private final GLSurfaceView view;
        private final Method touch;
        private final float[][] points;
        private final int count;
        private final long period;
        private final TapCancel done;
        private volatile boolean ended;
        /** UI thread only. */
        private int sent;
        /** GL thread only. */
        private boolean down;
        private float downX;
        private float downY;

        TapRun(Activity owner, GLSurfaceView view, Method touch, float[][] points, int count,
               long period, TapCancel done) {
            this.owner = owner;
            this.view = view;
            this.touch = touch;
            this.points = points;
            this.count = count;
            this.period = period;
            this.done = done;
        }

        @Override
        public void run() {
            try {
                if (ended) return;
                if (sent >= count) {
                    end("done");
                    return;
                }
                // Never tap under a dialog, the notification shade or a purchase sheet.
                if (!resumed || !owner.hasWindowFocus()) {
                    end("focus");
                    return;
                }
                int[] at = new int[2];
                view.getLocationInWindow(at);
                float[] p = points[sent % points.length];
                // The game subtracts the view position from its own touches. Do the same.
                final float x = p[0] * view.getWidth() - at[0];
                final float y = p[1] * view.getHeight() - at[1];
                sent++;
                view.queueEvent(() -> press(x, y));
                MAIN.postDelayed(() -> view.queueEvent(this::release), HOLD_MS);
                MAIN.postDelayed(this, period);
            } catch (Throwable t) {
                Log.w(TAG, "tap", t);
                end("error");
            }
        }

        private void press(float x, float y) {
            if (ended) return;
            try {
                down = true;
                downX = x;
                downY = y;
                touch.invoke(null, ACTION_DOWN, 0, x, y, 0f);
            } catch (Throwable t) {
                Log.w(TAG, "press", t);
                end("error");
            }
        }

        private void release() {
            if (!down) return;
            down = false;
            try {
                touch.invoke(null, ACTION_UP, 0, downX, downY, 0f);
            } catch (Throwable t) {
                Log.w(TAG, "release", t);
            }
        }

        void end(String reason) {
            synchronized (BattleCatsBridge.class) {
                if (ended) return;
                ended = true;
                if (run == this) run = null;
            }
            MAIN.removeCallbacks(this);
            view.queueEvent(this::release);
            if (done != null) runOnUi(() -> done.onCancelled(reason));
        }
    }
}
