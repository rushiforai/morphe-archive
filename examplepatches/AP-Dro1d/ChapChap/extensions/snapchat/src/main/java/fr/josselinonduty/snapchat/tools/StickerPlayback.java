package fr.josselinonduty.snapchat.tools;

import fr.josselinonduty.snapchat.Loc;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.provider.Settings;
import android.widget.LinearLayout;
import android.widget.TextView;

import fr.josselinonduty.snapchat.Prefs;
import fr.josselinonduty.snapchat.ui.BC;

/**
 * BC48 tap-to-play stickers: stickers start paused on the first frame, tap once to play/pause,
 * stop when the row leaves view, and honour Reduce motion (ChapChap pref or system animator scale 0).
 */
public final class StickerPlayback {
    private StickerPlayback() {}

    public static final class State {
        private boolean playing = false;
        private boolean visible = true;
        private int plays = 0;

        public boolean tap(boolean reduceMotion) {
            if (reduceMotion || !visible) return false;
            playing = !playing;
            if (playing) plays++;
            return playing;
        }
        public void rowLeft() { playing = false; visible = false; }
        public void rowEntered() { visible = true; playing = false; }
        public boolean isPlaying() { return playing; }
        public boolean isVisible() { return visible; }
        public int plays() { return plays; }
    }

    public static boolean reduceMotionEnabled(Context c) {
        try {
            if (Prefs.getBool(Prefs.REDUCE_MOTION, false)) return true;
            if (c != null) {
                float scale = Settings.Global.getFloat(c.getContentResolver(), Settings.Global.ANIMATOR_DURATION_SCALE, 1f);
                if (scale == 0f) return true;
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    public static void showDemo(final Activity a) {
        if (a == null) return;
        final State st = new State();
        final boolean rm = reduceMotionEnabled(a);
        LinearLayout box = BC.vertical(a);
        box.setPadding(24, 16, 24, 8);
        final TextView status = BC.text(a, "Paused on first frame" + (rm ? " (Reduce motion active)" : ""), 13.5f, BC.text(), true);
        box.addView(status);
        String[] labels = {"Tap sticker", "Row leaves view", "Row re-enters"};
        final Runnable[] acts = {
                () -> st.tap(rm),
                () -> st.rowLeft(),
                () -> st.rowEntered()
        };
        for (int i = 0; i < labels.length; i++) {
            final Runnable act = acts[i];
            TextView btn = BC.text(a, labels[i], 13f, BC.accent(a), true);
            btn.setPadding(0, 14, 0, 14);
            btn.setClickable(true);
            btn.setOnClickListener(v -> {
                act.run();
                status.setText((st.isPlaying() ? "Playing" : "Paused") + Loc.t(" \u00b7 visible=") + st.isVisible()
                        + Loc.t(" \u00b7 plays=") + st.plays() + (rm ? " \u00b7 Reduce motion honoured" : ""));
            });
            box.addView(btn);
        }
        new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Tap-to-play stickers (BC48)"))
                .setView(box)
                .setPositiveButton(Loc.t("Close"), null)
                .show();
    }

    public static String runSelfTest() {
        int pass = 0, fail = 0;
        StringBuilder sb = new StringBuilder();
        try {
            State s = new State();
            boolean pausedFirst = !s.isPlaying();
            boolean tapPlay = s.tap(false) && s.isPlaying() && s.plays() == 1;
            boolean tapPause = !s.tap(false) && !s.isPlaying() && s.plays() == 1;
            sb.append((pausedFirst && tapPlay && tapPause ? "PASS " : "FAIL ") + "sticker_tap_play_pause_single_play_count\n");
            if (pausedFirst && tapPlay && tapPause) pass++; else fail++;

            s.tap(false);
            s.rowLeft();
            boolean leftStops = !s.isPlaying() && !s.isVisible();
            s.rowEntered();
            boolean reenterPaused = !s.isPlaying() && s.isVisible();
            sb.append((leftStops && reenterPaused ? "PASS " : "FAIL ") + "sticker_stops_when_row_leaves_view\n");
            if (leftStops && reenterPaused) pass++; else fail++;

            State rm = new State();
            boolean reduced = !rm.tap(true) && !rm.isPlaying() && rm.plays() == 0;
            sb.append((reduced ? "PASS " : "FAIL ") + "sticker_reduce_motion_honoured\n");
            if (reduced) pass++; else fail++;
        } catch (Throwable e) {
            sb.append("FAIL sticker_playback_exception_" + e.getClass().getSimpleName() + "\n");
            fail++;
        }
        return "SUMMARY passed=" + pass + " failed=" + fail + " total=" + (pass + fail) + "\n" + sb;
    }
}
