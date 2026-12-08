package app.czyeru.extension.battlecats;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.opengl.GLSurfaceView;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.InputType;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Frame and time counter, a cannon timer the user starts by hand, and repeated deploy taps at
 * positions the user points at. Nothing is read from the game's memory.
 */
@SuppressWarnings("unused")
public final class BattleHudOverlay {
    private static final int SLOTS = 5;
    private static final long TAP_PERIOD_MS = 300;
    /**
     * The end of a battle sends no marker that could be checked, and its screens may have buttons
     * at the same spots. So a run is short and must be started again.
     */
    private static final long RUN_MS = 20_000;
    /** Bars narrower than this cannot hold the buttons. */
    private static final int MIN_BAR_DP = 64;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    // Written on the GL thread, read on the UI thread.
    private static volatile boolean counting;
    private static volatile long frames;
    private static volatile long activeMs;
    private static volatile long lastFrame;

    private static OverlayKit.Panel panel;
    private static OverlayKit.RunButton run;
    private static TextView clock;
    private static Button cannon;
    private static long cannonStart = -1;
    private static final boolean[] SELECTED = new boolean[SLOTS];

    private static final Runnable REFRESH = new Runnable() {
        @Override
        public void run() {
            if (panel == null) return;
            OverlayKit.guarded(BattleHudOverlay::refresh);
            MAIN.postDelayed(this, 200);
        }
    };

    private BattleHudOverlay() {
    }

    public static void init() {
        try {
            BattleCatsBridge.register(new BattleCatsBridge.Listener() {
                @Override
                public void onScene(String scene) {
                    update(scene);
                }

                @Override
                public void onFrame() {
                    if (!counting) return;
                    long now = SystemClock.elapsedRealtime();
                    long step = now - lastFrame;
                    lastFrame = now;
                    frames++;
                    // A long gap means the app was in the background.
                    if (step < 1000) activeMs += step;
                }
            });
        } catch (Throwable t) {
            Log.w(OverlayKit.TAG, "HUD init", t);
        }
    }

    private static void update(String scene) {
        // What W and L stand for is not known, so both are treated as a battle.
        boolean battle = "BattleInit[W]_E".equals(scene) || "BattleInit[L]_E".equals(scene);
        counting = false;
        if (panel != null) {
            panel.remove();
            panel = null;
            OverlayKit.cancelCalibration();
        }
        MAIN.removeCallbacks(REFRESH);
        Activity a = BattleCatsBridge.activity();
        if (!battle || a == null) return;

        frames = 0;
        activeMs = 0;
        lastFrame = SystemClock.elapsedRealtime();
        cannonStart = -1;
        build(a);
        counting = true;
        REFRESH.run();
    }

    /**
     * Width of a side bar if the game draws a centred 16:9 picture. The game does not report this, so
     * it is only a calculation from the view size.
     */
    private static int barWidth(Activity a) {
        GLSurfaceView view = OverlayKit.gameView(a);
        if (view == null) return 0;
        int bar = (view.getWidth() - view.getHeight() * 16 / 9) / 2;
        return bar >= OverlayKit.dp(a, MIN_BAR_DP) ? bar : 0;
    }

    private static void build(Activity a) {
        int bar = barWidth(a);
        panel = new OverlayKit.Panel(a, "hud", "HUD", bar == 0, bar);
        clock = new TextView(a);
        clock.setTextColor(Color.WHITE);
        clock.setTextSize(11);
        clock.setPadding(OverlayKit.dp(a, 6), 0, OverlayKit.dp(a, 6), 0);
        panel.body.addView(clock);

        cannon = OverlayKit.button(a, "", () -> {
            cannonStart = activeMs;
            refresh();
        });
        cannon.setOnLongClickListener(v -> {
            OverlayKit.guarded(() -> askCannon(a));
            return true;
        });
        panel.body.addView(cannon);

        run = new OverlayKit.RunButton(a, "Start taps", () -> startTaps(a));
        panel.body.addView(run.view);
        for (int i = 0; i < SLOTS; i++) addSlot(a, i);
        panel.show();
    }

    private static void addSlot(Activity a, int slot) {
        String key = "hud.slot" + (slot + 1);
        Button[] holder = new Button[1];
        holder[0] = OverlayKit.button(a, "", () -> {
            if (OverlayKit.point(a, key) == null) {
                calibrate(a, key, slot, holder[0]);
                return;
            }
            SELECTED[slot] = !SELECTED[slot];
            label(holder[0], slot);
        });
        holder[0].setOnLongClickListener(v -> {
            OverlayKit.guarded(() -> calibrate(a, key, slot, holder[0]));
            return true;
        });
        label(holder[0], slot);
        panel.body.addView(holder[0]);
    }

    private static void calibrate(Activity a, String key, int slot, Button b) {
        OverlayKit.calibrate(a, key, "Touch the game's deploy button for slot " + (slot + 1)
                + ". It is not pressed now.", () -> {
            SELECTED[slot] = true;
            label(b, slot);
        });
    }

    private static void label(Button b, int slot) {
        b.setText((slot + 1) + (SELECTED[slot] ? ": on" : ": off"));
        b.setContentDescription("Slot " + (slot + 1) + (SELECTED[slot] ? " on" : " off")
                + ". Hold to set its position.");
    }

    private static void startTaps(Activity a) {
        List<float[]> points = new ArrayList<>();
        for (int i = 0; i < SLOTS; i++) {
            float[] p = OverlayKit.point(a, "hud.slot" + (i + 1));
            if (SELECTED[i] && p != null) points.add(p);
        }
        if (points.isEmpty()) {
            Toast.makeText(a, "Turn on a slot first", Toast.LENGTH_SHORT).show();
            return;
        }
        run.start(done -> BattleCatsBridge.startTaps(points.toArray(new float[0][]),
                (int) (RUN_MS / TAP_PERIOD_MS), TAP_PERIOD_MS, done));
    }

    private static void refresh() {
        long seconds = activeMs / 1000;
        clock.setText(String.format(Locale.ROOT, "%d:%02d\n%d frames drawn",
                seconds / 60, seconds % 60, frames));
        Activity a = BattleCatsBridge.activity();
        int length = a == null ? 0 : OverlayKit.prefs(a).getInt("hud.cannonSeconds", 0);
        String text;
        if (cannonStart < 0) {
            text = "Cannon: tap when fired";
        } else {
            long elapsed = (activeMs - cannonStart) / 1000;
            if (length <= 0) text = "Cannon: " + elapsed + " s ago";
            else text = elapsed >= length ? "Cannon: time is up" : "Cannon: " + (length - elapsed) + " s";
        }
        cannon.setText(text);
    }

    private static void askCannon(Activity a) {
        EditText input = new EditText(a);
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle("Cannon recharge seconds")
                .setMessage("The app cannot read the real recharge time. Enter your own, "
                        + "or leave it empty to count up.")
                .setView(input)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(android.R.string.ok, (dialog, which) -> OverlayKit.guarded(() -> {
                    int value;
                    try {
                        value = Integer.parseInt(input.getText().toString().trim());
                    } catch (NumberFormatException e) {
                        value = 0;
                    }
                    OverlayKit.prefs(a).edit().putInt("hud.cannonSeconds", value).apply();
                }))
                .show();
    }
}
