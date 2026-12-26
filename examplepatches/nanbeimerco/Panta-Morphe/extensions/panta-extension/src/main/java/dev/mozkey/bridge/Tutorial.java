package dev.mozkey.bridge;

import android.content.Context;
import android.view.inputmethod.EditorInfo;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * What the tutorial (TutorialActivity) and the keyboard share, both in this process: the practice
 * field, the thing in the strip to touch next, what was done in the strip, and the settings the
 * engine runs with meanwhile (nothing learned, nothing learned before used, so that the practice
 * sentences come out the same for everyone). Main thread, except isField and overrides.
 */
final class Tutorial {
    /** EditorInfo.privateImeOptions of the practice field. */
    static final String FIELD = "dev.mozkey.bridge.tutorial";

    static final int NONE = 0, SEGMENT = 1, DRAG_LEFT = 2, JOIN = 3, BUTTON = 4;

    interface Listener {
        /** The open sentence's segments: {value, reading, "1" when selected}. */
        void onStrip(List<String[]> segments);

        /** The sentence was fixed. */
        void onClosed();

        /** The word register's fields came (true) or went. */
        void onRegistering(boolean open);

        void onRegistered(String value, String reading);

        /** So many pixels of the app above the keyboard lie under the strip now. */
        void onCovered(int px);
    }

    private static volatile boolean active;
    private static Listener listener;
    private static int guide = NONE, guideIndex;

    private static int covered;

    private Tutorial() {}

    /** From the strip's placing: what it covers beyond the room the app leaves the keyboard. */
    static void covered(int px) {
        if (px == covered) return;
        covered = px;
        new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
            if (listener != null) listener.onCovered(covered);
        });
    }

    static int covered() {
        return covered;
    }

    static boolean active() {
        return active;
    }

    /** Practice begins (a listener) or ends (null). */
    static void set(Context ctx, Listener l) {
        listener = l;
        boolean on = l != null;
        if (!on) guide(NONE, 0);
        if (on == active) return;
        active = on;
        MozkeyBridge.trace("tutorial " + (on ? "on" : "off"));
        MozkeyBridge.setSettings(Settings.engineText(ctx));
    }

    /** Panta's own field, which is typed into like any other app's. Any thread. */
    static boolean isField(EditorInfo ei) {
        return ei != null && FIELD.equals(ei.privateImeOptions);
    }

    /** While practising: the engine's settings, over the user's. */
    static void override(Map<String, Object> settings) {
        if (!active) return;
        settings.put("history_learning_level", "NO_HISTORY");
        settings.put("use_zenz_live_correction", "false");
        settings.put("live_conversion_delay_msec", "0");
        settings.put(Settings.MELTYPE_AUTO_DETECT, "false");
        settings.put(Settings.GBOARD_CANDIDATES, "false");
    }

    // ------------------------------------------------------------------ the thing to touch

    static void guide(int kind, int index) {
        if (kind == guide && index == guideIndex) return;
        guide = kind;
        guideIndex = index;
        SegmentStrip.guideChanged();
    }

    /** The segment (its index) or the boundary (the segment after it) to show as [kind], or -1. */
    static int guided(int kind) {
        return active && guide == kind ? guideIndex : -1;
    }

    /** 0..1..0, softly; 1 where animations are turned off. */
    static float pulse() {
        if (!moving()) return 1f;
        return (float) (0.5 - 0.5 * Math.cos(android.os.SystemClock.uptimeMillis() % 1400 / 1400.0 * 2 * Math.PI));
    }

    /** 0..1, again and again: the way of a drag. */
    static float sweep() {
        return moving() ? android.os.SystemClock.uptimeMillis() % 1600 / 1600f : 0.6f;
    }

    static boolean moving() {
        return android.animation.ValueAnimator.areAnimatorsEnabled();
    }

    // ------------------------------------------------------------------ what was done

    static void strip(List<String[]> segments) {
        if (listener != null) listener.onStrip(new ArrayList<>(segments));
    }

    static void closed() {
        if (listener != null) listener.onClosed();
    }

    static void registering(boolean open) {
        if (listener != null) listener.onRegistering(open);
    }

    static void registered(String value, String reading) {
        if (listener != null) listener.onRegistered(value, reading);
    }
}
