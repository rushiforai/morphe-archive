package app.template.extension;

import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.WeakHashMap;

/**
 * Episode panel presentation only. Native q10.D means "inner episodes hidden":
 * TRUE = closed (B), FALSE = open (j). Never write that model or native alpha,
 * enabled, visibility, listeners, playback state, or the seek animation.
 */
public final class PlayerEpisodeControls94 {
    private PlayerEpisodeControls94() {}
    private static final WeakHashMap<View, Gate> ACTIVE = new WeakHashMap<>();
    private static final String[] CONTROL_IDS = {
        "video_title", "player_season_and_episode", "player_episodes",
        "play_pause", "player_replay_button", "previous_episode", "next_episode",
        "time_current", "time", "player_playback_seek_bar", "skip_intro",
        "settings", "toggle_orientation", "player_subtitles", "player_speed",
        "player_lock", "player_quality"
    };

    private static Object hiddenState(View controller) throws Exception {
        Object vm = PlayerVisuals92.call(controller, "getViewModel");
        Field field = vm.getClass().getDeclaredField("D");
        field.setAccessible(true);
        return field.get(vm);
    }

    private static boolean isOpen(Object state) throws Exception {
        return state != null && Boolean.FALSE.equals(PlayerVisuals92.call(state, "getValue"));
    }

    /** Called after native attach, close B, and toggle j, never before the state update. */
    public static void sync(View controller) {
        if (controller == null) return;
        try {
            View panel = PlayerVisuals92.find(controller, "inner_episodes_constraint");
            View overlay = PlayerVisuals92.find(controller, "controller_overlay_view");
            if (panel == null || overlay == null || !controller.isAttachedToWindow()) {
                close(controller);
                return;
            }
            if (!(panel.getParent() instanceof ViewGroup) || panel.getParent() != overlay.getParent()) {
                close(controller);
                return;
            }
            ViewGroup parent = (ViewGroup) panel.getParent();
            // All four patch-added buttons were appended AFTER the native panel.
            // Put both native layers above all controls without reparenting or touching binding tags.
            int n = parent.getChildCount();
            if (n < 2 || parent.getChildAt(n - 2) != overlay || parent.getChildAt(n - 1) != panel) {
                overlay.bringToFront();
                panel.bringToFront();
            }
            Object state = hiddenState(controller);
            if (!isOpen(state)) {
                close(controller);
                return;
            }
            Gate old = ACTIVE.get(controller);
            if (old != null && old.state == state && old.panel == panel) return;
            close(controller);
            Gate gate = new Gate(controller, panel, state);
            ACTIVE.put(controller, gate);
            gate.start();
        } catch (Throwable t) {
            close(controller);
        }
    }

    private static void close(View controller) {
        Gate gate = ACTIVE.remove(controller);
        if (gate != null) gate.stop();
    }

    /**
     * Independent geometric gate: the controls stay bound to the native model,
     * but are outside the clipped player and cannot receive screen touches.
     * Restore only our own translation/accessibility, not stale native visibility,
     * enabled or alpha. In particular skip may expire while the panel is open.
     */
    private static final class Slot {
        final View view;
        final float translation;
        final int accessibility;
        float applied;
        boolean gated;

        Slot(View view) {
            this.view = view;
            translation = view.getTranslationX();
            accessibility = view.getImportantForAccessibility();
        }

        void hide(float distance) {
            applied = translation + distance;
            view.setTranslationX(applied);
            view.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
            gated = true;
            if (view.hasFocus()) view.clearFocus();
        }

        void restore() {
            if (!gated) return;
            if (view.getTranslationX() == applied) view.setTranslationX(translation);
            if (view.getImportantForAccessibility() == View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS)
                view.setImportantForAccessibility(accessibility);
            gated = false;
        }
    }

    private static final class Gate implements ViewTreeObserver.OnPreDrawListener, View.OnAttachStateChangeListener {
        final View controller, panel;
        final Object state;
        final ArrayList<Slot> slots = new ArrayList<>();
        final boolean panelClickable;
        final float panelZ;
        final ViewTreeObserver observer;

        Gate(View controller, View panel, Object state) {
            this.controller = controller;
            this.panel = panel;
            this.state = state;
            panelClickable = panel.isClickable();
            panelZ = panel.getTranslationZ();
            observer = controller.getViewTreeObserver();
        }

        void start() {
            // The native skip Button also has elevation; the panel must be above it.
            float z = 16f * controller.getResources().getDisplayMetrics().density;
            panel.setTranslationZ(Math.max(panelZ, z));
            // Blank areas INSIDE the episode panel must not dismiss it. Children retain touch handling.
            panel.setClickable(true);
            for (String id : CONTROL_IDS) {
                View v = PlayerVisuals92.find(controller, id);
                if (v != null && v != panel) slots.add(new Slot(v));
            }
            update();
            observer.addOnPreDrawListener(this);
            controller.addOnAttachStateChangeListener(this);
        }

        void update() {
            float width = Math.max(controller.getWidth(), controller.getResources().getDisplayMetrics().widthPixels);
            for (Slot slot : slots) {
                // Positive physical translation leaves the entire screen, including RTL layouts.
                float distance = 2f * Math.max(1f, width) + Math.abs(slot.translation)
                        + Math.abs(slot.view.getLeft()) + slot.view.getWidth();
                if (!slot.gated || slot.applied != slot.translation + distance
                        || slot.view.getTranslationX() != slot.applied) slot.hide(distance);
            }
        }

        @Override public boolean onPreDraw() {
            try {
                // Do not key off controller visibility or an animation frame: only the native panel state.
                if (!isOpen(state)) close(controller);
                else update();
            } catch (Throwable t) {
                close(controller);
            }
            return true;
        }

        void stop() {
            if (observer.isAlive()) observer.removeOnPreDrawListener(this);
            ViewTreeObserver current = controller.getViewTreeObserver();
            if (current != observer && current.isAlive()) current.removeOnPreDrawListener(this);
            controller.removeOnAttachStateChangeListener(this);
            for (Slot slot : slots) slot.restore();
            slots.clear();
            panel.setClickable(panelClickable);
            panel.setTranslationZ(panelZ);
        }

        @Override public void onViewAttachedToWindow(View v) {}
        @Override public void onViewDetachedFromWindow(View v) { close(controller); }
    }
}
