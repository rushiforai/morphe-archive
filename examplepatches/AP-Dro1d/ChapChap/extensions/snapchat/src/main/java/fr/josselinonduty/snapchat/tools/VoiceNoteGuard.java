package fr.josselinonduty.snapchat.tools;

import fr.josselinonduty.snapchat.Loc;
import android.app.Activity;
import android.app.AlertDialog;
import android.widget.LinearLayout;
import android.widget.TextView;

import fr.josselinonduty.snapchat.ui.BC;

/** BC24 voice-note cancel boundary + review state + explicit discard/permission-stop state machine. */
public final class VoiceNoteGuard {
    private VoiceNoteGuard() {}

    public static final int IDLE = 0, RECORDING = 1, CANCEL_ARMED = 2, REVIEW = 3, DISCARDED = 4;

    public static final class State {
        private int state = IDLE;
        private boolean stoppedByPermission = false;

        public int start() { state = RECORDING; stoppedByPermission = false; return state; }
        public int move(float distanceDp, float thresholdDp) {
            if (state == RECORDING && distanceDp >= thresholdDp) state = CANCEL_ARMED;
            else if (state == CANCEL_ARMED && distanceDp < thresholdDp) state = RECORDING;
            return state;
        }
        public int release() {
            if (state == RECORDING || state == CANCEL_ARMED) state = REVIEW;
            return state;
        }
        public int discard() {
            if (state == REVIEW || state == RECORDING || state == CANCEL_ARMED) state = DISCARDED;
            return state;
        }
        public int send() { if (state == REVIEW) state = IDLE; return state; }
        public int permissionLost() { stoppedByPermission = true; state = IDLE; return state; }
        public int state() { return state; }
        public boolean isCancelArmed() { return state == CANCEL_ARMED; }
        public boolean isCapturing() { return state == RECORDING || state == CANCEL_ARMED; }
        public boolean stoppedByPermission() { return stoppedByPermission; }
    }

    public static String stateLabel(int state) {
        switch (state) {
            case RECORDING: return "Recording \u00b7 release to review";
            case CANCEL_ARMED: return "Cancel boundary armed \u00b7 release returns to review";
            case REVIEW: return "Review recording \u00b7 Send or Discard";
            case DISCARDED: return "Recording discarded";
            default: return "Idle";
        }
    }

    public static void showDemo(final Activity a) {
        if (a == null) return;
        final State st = new State();
        LinearLayout box = BC.vertical(a);
        box.setPadding(24, 16, 24, 8);
        final TextView status = BC.text(a, stateLabel(st.state()), 14f, BC.text(), true);
        box.addView(status);
        final Runnable refresh = () -> status.setText(stateLabel(st.state()));
        String[] labels = {"Start recording", "Swipe past boundary (80 dp)", "Move back inside", "Release", "Discard", "Permission lost"};
        Runnable[] actions = {
                () -> st.start(),
                () -> st.move(90f, 80f),
                () -> st.move(20f, 80f),
                () -> st.release(),
                () -> st.discard(),
                () -> st.permissionLost()
        };
        for (int i = 0; i < labels.length; i++) {
            final Runnable act = actions[i];
            TextView btn = BC.text(a, labels[i], 13f, BC.accent(a), true);
            btn.setPadding(0, 14, 0, 14);
            btn.setClickable(true);
            btn.setOnClickListener(v -> { act.run(); refresh.run(); });
            box.addView(btn);
        }
        new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Voice-note cancel guard (BC24)"))
                .setView(box)
                .setPositiveButton(Loc.t("Close"), null)
                .show();
    }

    public static String runSelfTest() {
        int pass = 0, fail = 0;
        StringBuilder sb = new StringBuilder();
        try {
            State s = new State();
            boolean rec = s.start() == RECORDING && s.isCapturing();
            boolean arm = s.move(50f, 80f) == RECORDING && s.move(80f, 80f) == CANCEL_ARMED && s.isCancelArmed();
            boolean back = s.move(10f, 80f) == RECORDING && s.move(90f, 80f) == CANCEL_ARMED;
            boolean review = s.release() == REVIEW && !s.isCapturing();
            boolean discard = s.discard() == DISCARDED;
            boolean ok = rec && arm && back && review && discard;
            sb.append((ok ? "PASS " : "FAIL ") + "voice_cancel_boundary_review_discard\n");
            if (ok) pass++; else fail++;

            State p = new State();
            p.start();
            boolean lost = p.permissionLost() == IDLE && p.stoppedByPermission() && !p.isCapturing();
            sb.append((lost ? "PASS " : "FAIL ") + "voice_cancel_permission_loss_stops_capture\n");
            if (lost) pass++; else fail++;

            State send = new State();
            send.start(); send.release();
            boolean sent = send.send() == IDLE;
            sb.append((sent ? "PASS " : "FAIL ") + "voice_cancel_explicit_send_only_from_review\n");
            if (sent) pass++; else fail++;
        } catch (Throwable e) {
            sb.append("FAIL voice_guard_exception_" + e.getClass().getSimpleName() + "\n");
            fail++;
        }
        return "SUMMARY passed=" + pass + " failed=" + fail + " total=" + (pass + fail) + "\n" + sb;
    }
}
