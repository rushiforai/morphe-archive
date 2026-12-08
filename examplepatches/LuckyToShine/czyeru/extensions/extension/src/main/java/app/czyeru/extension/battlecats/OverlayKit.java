package app.czyeru.extension.battlecats;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.opengl.GLSurfaceView;
import android.util.Log;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** Small overlay pieces shared by the gacha roller, stat inspector and battle HUD. UI thread only. */
final class OverlayKit {
    static final String TAG = "BattleCatsOverlay";

    private OverlayKit() {
    }

    static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("czyeru_battlecats_overlay", Context.MODE_PRIVATE);
    }

    static int dp(Context c, float value) {
        return Math.round(value * c.getResources().getDisplayMetrics().density);
    }

    static GLSurfaceView gameView(Activity a) {
        try {
            return (GLSurfaceView) a.getClass().getMethod("getGLView").invoke(a);
        } catch (Throwable t) {
            Log.w(TAG, "No game view", t);
            return null;
        }
    }

    /** Runs the click, and logs instead of crashing the game. */
    static Button button(Context c, String text, Runnable click) {
        Button b = new Button(c);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextSize(12);
        b.setMinWidth(0);
        b.setMinimumWidth(0);
        b.setMinHeight(dp(c, 36));
        b.setMinimumHeight(dp(c, 36));
        b.setPadding(dp(c, 6), 0, dp(c, 6), 0);
        b.setOnClickListener(v -> guarded(click));
        return b;
    }

    static void guarded(Runnable r) {
        try {
            r.run();
        } catch (Throwable t) {
            Log.w(TAG, "Overlay action failed", t);
        }
    }

    /** A small box with a title. Tap the title to fold it, drag the title to move it. */
    static final class Panel {
        final LinearLayout root;
        final LinearLayout body;
        private final TextView title;
        private final ScrollView scroll;
        private final String name;

        /**
         * @param key        where the position is saved.
         * @param barWidthPx width of a black side bar to stay inside, or 0 for a movable box.
         */
        @SuppressLint("ClickableViewAccessibility")
        Panel(Activity a, String key, String name, boolean folded, int barWidthPx) {
            this.name = name;
            root = new LinearLayout(a);
            root.setOrientation(LinearLayout.VERTICAL);
            // Touches between the buttons must not reach the game.
            root.setClickable(true);
            GradientDrawable background = new GradientDrawable();
            background.setColor(0xC0202020);
            background.setCornerRadius(dp(a, 8));
            root.setBackground(background);

            title = new TextView(a);
            title.setTextColor(Color.WHITE);
            title.setTextSize(13);
            title.setGravity(Gravity.CENTER_VERTICAL);
            title.setMinHeight(dp(a, 36));
            title.setPadding(dp(a, 8), 0, dp(a, 8), 0);
            root.addView(title);

            body = new LinearLayout(a);
            body.setOrientation(LinearLayout.VERTICAL);
            scroll = new ScrollView(a);
            scroll.addView(body);
            root.addView(scroll);
            fold(folded);
            title.setOnClickListener(v -> fold(scroll.getVisibility() == View.VISIBLE));

            FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                    barWidthPx > 0 ? barWidthPx : ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.START);
            root.setLayoutParams(params);
            if (barWidthPx == 0) {
                root.setX(prefs(a).getFloat(key + ".x", dp(a, 4)));
                root.setY(prefs(a).getFloat(key + ".y", dp(a, 90)));
                title.setOnTouchListener(new Drag(a, root, key));
                // A saved position can be off screen after the window size changes.
                root.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> keepInside(root));
            }
        }

        private void fold(boolean folded) {
            scroll.setVisibility(folded ? View.GONE : View.VISIBLE);
            title.setText((folded ? "▸ " : "▾ ") + name);
            title.setContentDescription(name + (folded ? ", show" : ", hide"));
        }

        void show() {
            FrameLayout overlay = BattleCatsBridge.overlay();
            if (overlay != null && root.getParent() == null) overlay.addView(root);
        }

        void remove() {
            if (root.getParent() instanceof ViewGroup) ((ViewGroup) root.getParent()).removeView(root);
        }
    }

    private static void keepInside(View v) {
        if (!(v.getParent() instanceof View)) return;
        View parent = (View) v.getParent();
        v.setX(Math.max(0, Math.min(v.getX(), parent.getWidth() - v.getWidth())));
        v.setY(Math.max(0, Math.min(v.getY(), parent.getHeight() - v.getHeight())));
    }

    private static final class Drag implements View.OnTouchListener {
        private final View target;
        private final String key;
        private final int slop;
        private float startX;
        private float startY;
        private float viewX;
        private float viewY;
        private boolean moved;

        Drag(Context c, View target, String key) {
            this.target = target;
            this.key = key;
            this.slop = ViewConfiguration.get(c).getScaledTouchSlop();
        }

        @Override
        public boolean onTouch(View v, MotionEvent e) {
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    startX = e.getRawX();
                    startY = e.getRawY();
                    viewX = target.getX();
                    viewY = target.getY();
                    moved = false;
                    return true;
                case MotionEvent.ACTION_MOVE:
                    float dx = e.getRawX() - startX;
                    float dy = e.getRawY() - startY;
                    moved |= Math.abs(dx) > slop || Math.abs(dy) > slop;
                    if (moved) {
                        target.setX(viewX + dx);
                        target.setY(viewY + dy);
                        keepInside(target);
                    }
                    return true;
                case MotionEvent.ACTION_UP:
                    if (moved) {
                        prefs(v.getContext()).edit().putFloat(key + ".x", target.getX())
                                .putFloat(key + ".y", target.getY()).apply();
                    } else {
                        v.performClick();
                    }
                    return true;
                default:
                    return true;
            }
        }
    }

    // Tap positions chosen by the user.

    /** Saved position as fractions of the game view, or null. */
    static float[] point(Context c, String key) {
        SharedPreferences p = prefs(c);
        if (!p.contains(key + ".tapX") || !p.contains(key + ".tapY")) return null;
        return new float[]{p.getFloat(key + ".tapX", 0), p.getFloat(key + ".tapY", 0)};
    }

    private static View calibration;

    static void cancelCalibration() {
        if (calibration != null && calibration.getParent() instanceof ViewGroup) {
            ((ViewGroup) calibration.getParent()).removeView(calibration);
        }
        calibration = null;
    }

    /** Covers the game until the user touches the wanted position. That touch is not sent to the game. */
    @SuppressLint("ClickableViewAccessibility")
    static void calibrate(Activity a, String key, String message, Runnable saved) {
        cancelCalibration();
        FrameLayout overlay = BattleCatsBridge.overlay();
        GLSurfaceView game = gameView(a);
        if (overlay == null || game == null || game.getWidth() == 0 || game.getHeight() == 0) return;
        FrameLayout cover = new FrameLayout(a);
        cover.setBackgroundColor(0x40000000);
        TextView text = new TextView(a);
        text.setText(message);
        text.setTextColor(Color.WHITE);
        text.setBackgroundColor(0xC0000000);
        text.setPadding(dp(a, 8), dp(a, 4), dp(a, 8), dp(a, 4));
        cover.addView(text, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.CENTER_HORIZONTAL));
        // The top right corner is reserved for leaving without saving.
        cover.addView(button(a, "Cancel", OverlayKit::cancelCalibration), new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.END));
        cover.setOnTouchListener((v, e) -> {
            if (e.getActionMasked() != MotionEvent.ACTION_UP || calibration != v) return true;
            int[] at = new int[2];
            game.getLocationOnScreen(at);
            float x = (e.getRawX() - at[0]) / game.getWidth();
            float y = (e.getRawY() - at[1]) / game.getHeight();
            if (x < 0 || x > 1 || y < 0 || y > 1) return true;
            prefs(a).edit().putFloat(key + ".tapX", x).putFloat(key + ".tapY", y).apply();
            cancelCalibration();
            guarded(saved);
            return true;
        });
        calibration = cover;
        overlay.addView(cover, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
    }

    /**
     * A start/stop button for a tap run. Touching it already ends the run, so whether one was active
     * is noted when the finger goes down. Otherwise a stop would start a new run.
     */
    @SuppressLint("ClickableViewAccessibility")
    static final class RunButton {
        final Button view;
        private final String startText;
        private boolean running;
        private boolean stopPress;

        interface Starter {
            boolean start(BattleCatsBridge.TapCancel done);
        }

        RunButton(Activity a, String startText, Runnable startRequested) {
            this.startText = startText;
            view = button(a, startText, () -> {
                boolean stop = stopPress || running;
                stopPress = false;
                if (stop) BattleCatsBridge.stopTaps();
                else startRequested.run();
            });
            view.setOnTouchListener((v, e) -> {
                if (e.getActionMasked() == MotionEvent.ACTION_DOWN) stopPress = running;
                return false;
            });
        }

        void start(Starter starter) {
            if (running) return;
            running = starter.start(reason -> {
                running = false;
                view.setText(startText);
            });
            view.setText(running ? "Stop" : startText);
        }
    }
}
