package app.czyeru.extension.battlecats;

import android.annotation.TargetApi;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.drawable.GradientDrawable;
import android.opengl.GLSurfaceView;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Gravity;
import android.view.PixelCopy;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Upgrade screen controls. Taps the game's own buttons where the user placed a marker.
 * <p>
 * Before every Level Up tap after the first, the pixels under the marker must look like they did
 * when the run started. If a dialog or another screen covers the button, the run stops.
 */
@SuppressWarnings("unused")
public final class UpgradeMacroController implements BattleCatsBridge.Listener {
    private static final String TAG = "UpgradeMacro";
    private static final String PREFS = "czyeru_upgrade_macro";
    private static final String LEVEL_UP = "levelUp";
    private static final String CATSEYE = "catseye";

    private static final int STEP_COUNT = 10;
    private static final int MAX_COUNT = 60;
    /** Time for the Catseye confirmation to open before it is tapped. */
    private static final long CATSEYE_DELAY_MS = 900;
    private static final int SAMPLE_PX = 40;
    private static final int COLOR_TOLERANCE = 24;
    /** Level Up effects may cover the button for a moment. */
    private static final int LOOK_TRIES = 6;
    private static final long LOOK_DELAY_MS = 350;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final UpgradeMacroController INSTANCE = new UpgradeMacroController();

    // Everything below is used on the UI thread only.
    private LinearLayout panel;
    private LinearLayout buttons;
    private TextView handle;
    private View marker;
    private Run run;

    private UpgradeMacroController() {
    }

    public static void init() {
        try {
            BattleCatsBridge.register(INSTANCE);
        } catch (Throwable t) {
            Log.w(TAG, "init", t);
        }
    }

    @Override
    public void onScene(String scene) {
        stop("scene");
        remove();
        if ("PowerUpInit_E".equals(scene)) show();
    }

    @Override
    public void onPause() {
        stop("pause");
    }

    private void show() {
        FrameLayout overlay = BattleCatsBridge.overlay();
        if (overlay == null) return;
        Context c = overlay.getContext();

        panel = new LinearLayout(c);
        panel.setOrientation(LinearLayout.VERTICAL);
        handle = label(c, "UP");
        handle.setContentDescription("Upgrade controls. Tap to open, drag to move.");
        buttons = new LinearLayout(c);
        buttons.setOrientation(LinearLayout.VERTICAL);
        showButtons();

        handle.setOnClickListener(v -> buttons.setVisibility(
                buttons.getVisibility() == View.VISIBLE ? View.GONE : View.VISIBLE));
        final LinearLayout p = panel;
        BattleCatsBridge.makeDraggable(handle, p, () -> prefs(c).edit()
                .putFloat("panelX", p.getX()).putFloat("panelY", p.getY()).apply());
        panel.addView(handle);
        panel.addView(buttons);
        overlay.addView(panel, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.START));
        // Saved positions may be from a larger window.
        p.post(() -> {
            p.setX(limit(prefs(c).getFloat("panelX", 0f), overlay.getWidth() - p.getWidth()));
            p.setY(limit(prefs(c).getFloat("panelY", dp(c, 64)),
                    overlay.getHeight() - p.getHeight()));
        });
    }

    private void showButtons() {
        Context c = buttons.getContext();
        buttons.removeAllViews();
        button("+" + STEP_COUNT, () -> start(STEP_COUNT, false));
        button("MAX", () -> confirm("Send up to " + MAX_COUNT + " Level Up taps?",
                "Each tap spends XP. The patch cannot read your XP or the cat's level, so it "
                        + "stops after " + MAX_COUNT + " taps, when the button looks different, "
                        + "or when you touch the screen.", () -> start(MAX_COUNT, false)));
        if (point(CATSEYE) != null) {
            button("Eye +" + STEP_COUNT, () -> confirm(
                    "Spend up to " + STEP_COUNT + " Catseyes?",
                    "Taps Level Up and then your Catseye marker, up to " + STEP_COUNT
                            + " times. Only use it when Level Up asks for a Catseye. "
                            + "Touch the screen to stop.", () -> start(STEP_COUNT, true)));
        }
        button("Stop", () -> stop("stopped"));
        button("Set Level Up", () -> calibrate(LEVEL_UP));
        if (point(CATSEYE) == null) {
            button("Set Catseye", () -> calibrate(CATSEYE));
        } else {
            button("Clear Catseye", () -> {
                prefs(c).edit().remove(CATSEYE).apply();
                showButtons();
            });
        }
        button("Hide", this::remove);
    }

    private void button(String text, Runnable action) {
        TextView b = label(buttons.getContext(), text);
        b.setOnClickListener(v -> {
            try {
                action.run();
            } catch (Throwable t) {
                Log.w(TAG, text, t);
            }
        });
        buttons.addView(b);
    }

    private void confirm(String title, String message, Runnable yes) {
        Activity a = BattleCatsBridge.activity();
        if (a == null) return;
        if (point(LEVEL_UP) == null) {
            status("Set Level Up first");
            return;
        }
        new AlertDialog.Builder(a)
                .setTitle(title)
                .setMessage(message)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Start", (d, w) -> {
                    // The scene may have changed while the dialog was open.
                    if ("PowerUpInit_E".equals(BattleCatsBridge.scene())) yes.run();
                })
                .show();
    }

    // Calibration.

    private void calibrate(final String key) {
        stop("stopped");
        removeMarker();
        FrameLayout overlay = BattleCatsBridge.overlay();
        if (overlay == null) return;
        Context c = overlay.getContext();
        int size = dp(c, 56);
        TextView ring = new TextView(c);
        ring.setText("+");
        ring.setTextColor(Color.RED);
        ring.setTextSize(24);
        ring.setGravity(Gravity.CENTER);
        ring.setContentDescription("Marker. Drag it onto the game button.");
        GradientDrawable shape = new GradientDrawable();
        shape.setShape(GradientDrawable.OVAL);
        shape.setColor(0x40FF0000);
        shape.setStroke(dp(c, 2), Color.RED);
        ring.setBackground(shape);
        marker = ring;
        overlay.addView(ring, new FrameLayout.LayoutParams(size, size, Gravity.TOP | Gravity.START));
        ring.setX((overlay.getWidth() - size) / 2f);
        ring.setY((overlay.getHeight() - size) / 2f);
        BattleCatsBridge.makeDraggable(ring, ring, null);

        buttons.removeAllViews();
        button("Save", () -> {
            save(key, ring);
            removeMarker();
            showButtons();
        });
        button("Cancel", () -> {
            removeMarker();
            showButtons();
        });
        status(key.equals(LEVEL_UP) ? "Drag + to Level Up" : "Drag + to Catseye OK");
    }

    private void save(String key, View ring) {
        GLSurfaceView view = view();
        if (view == null || view.getWidth() == 0 || view.getHeight() == 0) return;
        int[] game = new int[2];
        int[] mark = new int[2];
        view.getLocationInWindow(game);
        ring.getLocationInWindow(mark);
        float x = (mark[0] + ring.getWidth() / 2f - game[0]) / view.getWidth();
        float y = (mark[1] + ring.getHeight() / 2f - game[1]) / view.getHeight();
        if (!(x >= 0f && x <= 1f && y >= 0f && y <= 1f)) return;
        prefs(ring.getContext()).edit().putString(key, view.getWidth() + "," + view.getHeight()
                + "," + x + "," + y).apply();
    }

    /** Null if not set, or if it was set for another window size and may now be wrong. */
    private float[] point(String key) {
        try {
            GLSurfaceView view = view();
            if (view == null) return null;
            String saved = prefs(view.getContext()).getString(key, null);
            if (saved == null) return null;
            String[] s = saved.split(",");
            if (s.length != 4 || Integer.parseInt(s[0]) != view.getWidth()
                    || Integer.parseInt(s[1]) != view.getHeight()) return null;
            return new float[]{Float.parseFloat(s[2]), Float.parseFloat(s[3])};
        } catch (Throwable t) {
            Log.w(TAG, "point", t);
            return null;
        }
    }

    // Runs.

    private void start(int count, boolean catseye) {
        stop("stopped");
        float[] level = point(LEVEL_UP);
        float[] eye = catseye ? point(CATSEYE) : null;
        if (level == null) {
            status("Set Level Up first");
            return;
        }
        if (catseye && eye == null) return;
        run = new Run(level, eye, count);
        run.look();
    }

    private void stop(String reason) {
        if (run != null) run.end(reason);
    }

    private final class Run {
        private final float[] level;
        private final float[] eye;
        private final int count;
        private final int touches = BattleCatsBridge.touches();
        private int finished;
        private int tries;
        private int[] reference;
        private boolean ended;

        Run(float[] level, float[] eye, int count) {
            this.level = level;
            this.eye = eye;
            this.count = count;
        }

        /** Reads the pixels under the marker, then taps if they still look like the button. */
        @TargetApi(26) // The game needs API 32.
        void look() {
            if (!alive()) return;
            status(finished + " / " + count);
            if (finished >= count) {
                end("done");
                return;
            }
            try {
                GLSurfaceView view = view();
                if (view == null) {
                    end("no view");
                    return;
                }
                int x = Math.round(level[0] * view.getWidth());
                int y = Math.round(level[1] * view.getHeight());
                int half = SAMPLE_PX / 2;
                Rect area = new Rect(Math.max(0, x - half), Math.max(0, y - half),
                        Math.min(view.getWidth(), x + half), Math.min(view.getHeight(), y + half));
                Bitmap sample = Bitmap.createBitmap(area.width(), area.height(),
                        Bitmap.Config.ARGB_8888);
                PixelCopy.request(view, area, sample, result -> {
                    try {
                        int[] mean = result == PixelCopy.SUCCESS ? mean(sample) : null;
                        sample.recycle();
                        decide(mean);
                    } catch (Throwable t) {
                        Log.w(TAG, "look", t);
                        end("error");
                    }
                }, MAIN);
            } catch (Throwable t) {
                Log.w(TAG, "look", t);
                end("error");
            }
        }

        private void decide(int[] mean) {
            if (!alive()) return;
            if (mean != null && reference == null) reference = mean;
            if (mean == null || !close(mean, reference)) {
                if (++tries >= LOOK_TRIES) end("button changed");
                else MAIN.postDelayed(this::look, LOOK_DELAY_MS);
                return;
            }
            tries = 0;
            float[][] points = eye == null ? new float[][]{level} : new float[][]{level, eye};
            boolean started = BattleCatsBridge.startTaps(points, points.length,
                    eye == null ? 100 : CATSEYE_DELAY_MS, reason -> {
                        if (ended) return;
                        if (!"done".equals(reason)) {
                            end(reason);
                            return;
                        }
                        finished++;
                        look();
                    });
            if (!started) end("busy");
        }

        private boolean alive() {
            if (ended) return false;
            if (touches != BattleCatsBridge.touches()) {
                end("touch");
                return false;
            }
            return true;
        }

        void end(String reason) {
            if (ended) return;
            ended = true;
            if (run == this) run = null;
            BattleCatsBridge.stopTaps();
            status(finished + " / " + count + " (" + reason + ")");
        }
    }

    private static int[] mean(Bitmap b) {
        int[] px = new int[b.getWidth() * b.getHeight()];
        b.getPixels(px, 0, b.getWidth(), 0, 0, b.getWidth(), b.getHeight());
        long r = 0;
        long g = 0;
        long bl = 0;
        for (int p : px) {
            r += Color.red(p);
            g += Color.green(p);
            bl += Color.blue(p);
        }
        return new int[]{(int) (r / px.length), (int) (g / px.length), (int) (bl / px.length)};
    }

    private static boolean close(int[] a, int[] b) {
        for (int i = 0; i < 3; i++) {
            if (Math.abs(a[i] - b[i]) > COLOR_TOLERANCE) return false;
        }
        return true;
    }

    // Views.

    private void status(String text) {
        if (handle != null) handle.setText(text);
    }

    private void remove() {
        stop("stopped");
        removeMarker();
        detach(panel);
        panel = null;
        buttons = null;
        handle = null;
    }

    private void removeMarker() {
        detach(marker);
        marker = null;
    }

    private static void detach(View v) {
        if (v != null && v.getParent() instanceof ViewGroup) {
            ((ViewGroup) v.getParent()).removeView(v);
        }
    }

    private static TextView label(Context c, String text) {
        TextView t = new TextView(c);
        t.setText(text);
        t.setTextColor(Color.WHITE);
        t.setTextSize(13);
        t.setGravity(Gravity.CENTER);
        t.setMinWidth(dp(c, 48));
        t.setMinHeight(dp(c, 36));
        t.setPadding(dp(c, 6), 0, dp(c, 6), 0);
        t.setBackgroundColor(0xB0202020);
        return t;
    }

    private static GLSurfaceView view() {
        try {
            return BattleCatsBridge.glView(BattleCatsBridge.activity());
        } catch (Throwable t) {
            Log.w(TAG, "view", t);
            return null;
        }
    }

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    private static float limit(float value, float max) {
        return Math.max(0f, Math.min(value, Math.max(0f, max)));
    }

    private static int dp(Context c, int v) {
        return Math.round(v * c.getResources().getDisplayMetrics().density);
    }
}
