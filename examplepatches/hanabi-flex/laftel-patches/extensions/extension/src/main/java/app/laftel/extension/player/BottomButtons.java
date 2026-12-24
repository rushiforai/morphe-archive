package app.laftel.extension.player;

import android.content.SharedPreferences;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import app.laftel.extension.settings.PatchSettings;
import app.laftel.extension.shared.AppFeatures;
import app.laftel.extension.shared.Utils;

/**
 * Icon only or hidden buttons in the landscape player controller's bottom row ("에피소드",
 * "다음 화", "모먼트"), one setting per button.
 *
 * The row is React Native (Hermes JS); its layout comes from JS and cannot be changed natively.
 * The patch only changes how the app's own views draw, with view transforms:
 * <ul>
 *   <li>Icon only: the label's scaleX is 0 and the icon moves to the button's middle
 *       (translationX). The button keeps its size and place, so it is still pressed anywhere within
 *       it, and JS still sees the touch within the button (Pressability measures the JS layout:
 *       a moved button would cancel a tap that moves a little).</li>
 *   <li>Hidden: the button's scaleX is 0. RN's hit test (TouchTargetHelper.getChildPoint) skips a
 *       child whose transform cannot be inverted, so its place no longer takes touches; it does not
 *       look at visibility, which is why visibility is not used.</li>
 * </ul>
 * RN resets these transforms when it recycles a view (BaseViewManager.prepareToRecycleView) and
 * sets them only for a transform prop, which these views do not have. The views are checked on
 * every frame while the row is on screen, so a remount or re-render is covered.
 * Evidence: docs/analysis/findings/2026-12-17-bottom-buttons.md.
 */
@SuppressWarnings("unused")
public final class BottomButtons {

    /** Must match PATCH_NAME in BottomButtonsPatch.kt. */
    public static final String PATCH_NAME = "Player bottom buttons";

    public static final int SHOW = 0;
    public static final int ICON = 1;
    public static final int HIDE = 2;

    public static final int EPISODE = 0;
    public static final int NEXT = 1;
    public static final int MOMENT = 2;

    /** The buttons' labels, by index. */
    public static final String[] LABELS = {"에피소드", "다음 화", "모먼트"};
    private static final String[] PREFS = {
            "player.bottom.episode", "player.bottom.next", "player.bottom.moment"};
    private static final int DEFAULT_MODE = ICON;

    /** Rows are searched again at most this often while a full screen player has none. */
    private static final long SEARCH_MS = 300;

    private static volatile Boolean available;
    private static final int[] modes = {-1, -1, -1};

    private static final Map<View, Watcher> watchers = new WeakHashMap<>();

    private BottomButtons() {
    }

    /** Whether the Player bottom buttons patch was applied to this app. */
    public static boolean isAvailable() {
        Boolean value = available;
        if (value == null) {
            value = PatchSettings.getAppliedPatchList().contains(PATCH_NAME);
            available = value;
        }
        return value;
    }

    public static int getMode(int button) {
        synchronized (modes) {
            if (modes[button] < 0) {
                SharedPreferences prefs = PatchSettings.prefs();
                int value = prefs == null ? DEFAULT_MODE : prefs.getInt(PREFS[button], DEFAULT_MODE);
                modes[button] = value == SHOW || value == ICON || value == HIDE ? value : DEFAULT_MODE;
            }
            return modes[button];
        }
    }

    /** Saves the mode and applies it to the players on screen. Returns false if not saved. */
    public static boolean setMode(int button, int mode) {
        SharedPreferences prefs = PatchSettings.prefs();
        if (prefs == null || !prefs.edit().putInt(PREFS[button], mode).commit()) return false;
        synchronized (modes) {
            modes[button] = mode;
        }
        refreshAll();
        return true;
    }

    public static String describeMode(int mode) {
        switch (mode) {
            case SHOW:
                return "표시";
            case HIDE:
                return "숨기기";
            default:
                return "아이콘만";
        }
    }

    private static boolean allShown() {
        return getMode(EPISODE) == SHOW && getMode(NEXT) == SHOW
                && (getMode(MOMENT) == SHOW || !AppFeatures.hasMoments());
    }

    /** Called by {@link PlayerOverlay} when a player view is attached to a window. */
    static void install(View player) {
        try {
            if (!isAvailable()) return;
            View root = player.getRootView();
            Watcher watcher;
            synchronized (watchers) {
                watcher = watchers.get(root);
                if (watcher == null || !watcher.isListening()) {
                    watcher = new Watcher(root);
                    watchers.put(root, watcher);
                    Utils.logDebug("Bottom buttons: watching a window");
                }
            }
            watcher.check(true);
        } catch (Throwable ex) {
            Utils.logException("Bottom buttons: install failure", ex);
        }
    }

    private static void refreshAll() {
        Utils.runOnMainThread(() -> {
            List<Watcher> list;
            synchronized (watchers) {
                list = new ArrayList<>(watchers.values());
            }
            for (Watcher watcher : list) watcher.check(true);
        });
    }

    /** Applies the settings to the bottom row of one window's full screen player. */
    private static final class Watcher implements ViewTreeObserver.OnGlobalLayoutListener,
            ViewTreeObserver.OnPreDrawListener {

        private final WeakReference<View> root;
        private final ViewTreeObserver observer;
        /** The row's buttons by index (null if absent), while the row is on screen. */
        @SuppressWarnings("unchecked")
        private final WeakReference<View>[] buttons = new WeakReference[3];
        /** Views whose transform this class changed, to put back. */
        private final List<WeakReference<View>> changed = new ArrayList<>();
        /** The app's importantForAccessibility of the hidden buttons. */
        private final Map<View, Integer> accessibility = new WeakHashMap<>();
        private long searchedAt;
        private String logged;

        Watcher(View root) {
            this.root = new WeakReference<>(root);
            this.observer = root.getViewTreeObserver();
            observer.addOnGlobalLayoutListener(this);
            observer.addOnPreDrawListener(this);
        }

        boolean isListening() {
            return observer.isAlive();
        }

        @Override
        public void onGlobalLayout() {
            check(false, true);
        }

        @Override
        public boolean onPreDraw() {
            check(false, false);
            return true;
        }

        void check(boolean force) {
            check(force, false);
        }

        /**
         * Finds the row and applies the settings to it. The window is searched when {@code force}
         * (install, setting change), else only while no row is known: on a layout pass (the
         * controller mounts) or at most every {@link #SEARCH_MS}. Layout passes are frequent during
         * playback (time labels), so a known row is not searched again (review #3).
         */
        void check(boolean force, boolean layout) {
            try {
                View window = root.get();
                if (window == null) return;
                View player = allShown() ? null : PlayerOverlay.Host.findFullScreenPlayer(window);
                if (player == null) {
                    clear();
                    restoreAll();
                    return;
                }
                View episode = buttons[EPISODE] == null ? null : buttons[EPISODE].get();
                boolean known = episode != null && episode.isAttachedToWindow() && episode.isShown();
                if (!known || force) {
                    long now = SystemClock.uptimeMillis();
                    if (!force && !layout && now - searchedAt < SEARCH_MS) return;
                    searchedAt = now;
                    if (!find(window, player)) {
                        clear();
                        restoreAll();
                        return;
                    }
                }
                for (int i = 0; i < buttons.length; i++) {
                    View button = buttons[i] == null ? null : buttons[i].get();
                    if (button != null) apply(button, LABELS[i], getMode(i));
                }
            } catch (Throwable ex) {
                Utils.logException("Bottom buttons: check failure", ex);
            }
        }

        private void clear() {
            for (int i = 0; i < buttons.length; i++) buttons[i] = null;
        }

        /** Finds the row: an "에피소드" button in the player's lower half with "다음 화" beside it. */
        private boolean find(View window, View player) {
            View episode = findButton(window, LABELS[EPISODE], player);
            if (episode == null) {
                log("no controller row");
                return false;
            }
            ViewGroup row = (ViewGroup) episode.getParent();
            View next = null;
            View moment = null;
            for (int i = 0; i < row.getChildCount(); i++) {
                View child = row.getChildAt(i);
                if (child == episode) continue;
                // "다음 화" is disabled (not clickable) on a title's last episode: only its label counts.
                if (next == null) next = buttonIn(child, LABELS[NEXT], 1, false);
                if (moment == null) moment = buttonIn(child, LABELS[MOMENT], 1, true);
            }
            if (next == null) {
                log("no 다음 화 beside 에피소드");
                return false;
            }
            buttons[EPISODE] = new WeakReference<>(episode);
            buttons[NEXT] = new WeakReference<>(next);
            buttons[MOMENT] = moment == null ? null : new WeakReference<>(moment);
            log("row found" + (moment == null ? " (no 모먼트)" : ""));
            return true;
        }

        private void log(String state) {
            if (state.equals(logged)) return;
            logged = state;
            Utils.logDebug("Bottom buttons: " + state);
        }

        /** A shown, clickable view labelled {@code label} in the player's lower half, or null. */
        private static View findButton(View view, String label, View player) {
            if (view.getVisibility() != View.VISIBLE) return null;
            if (view.isClickable() && labelOf(view, label) != null && view.getParent() instanceof ViewGroup
                    && inLowerHalf(view, player)) {
                return view;
            }
            if (view instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) view;
                for (int i = group.getChildCount() - 1; i >= 0; i--) {
                    View hit = findButton(group.getChildAt(i), label, player);
                    if (hit != null) return hit;
                }
            }
            return null;
        }

        /**
         * The view, or a view up to {@code depth} levels inside it, labelled {@code label} (and
         * clickable, if asked).
         */
        private static View buttonIn(View view, String label, int depth, boolean clickable) {
            if ((view.isClickable() || !clickable) && labelOf(view, label) != null) return view;
            if (!(view instanceof ViewGroup) || depth == 0) return null;
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                View hit = buttonIn(group.getChildAt(i), label, depth - 1, clickable);
                if (hit != null) return hit;
            }
            return null;
        }

        /** The button's direct child text view reading {@code label}, or null. */
        private static TextView labelOf(View button, String label) {
            if (!(button instanceof ViewGroup)) return null;
            ViewGroup group = (ViewGroup) button;
            for (int i = 0; i < group.getChildCount(); i++) {
                View child = group.getChildAt(i);
                if (child instanceof TextView) {
                    CharSequence text = ((TextView) child).getText();
                    if (text != null && label.contentEquals(text.toString().trim())) return (TextView) child;
                }
            }
            return null;
        }

        private static boolean inLowerHalf(View view, View player) {
            int[] at = new int[2];
            view.getLocationInWindow(at);
            int[] playerAt = new int[2];
            player.getLocationInWindow(playerAt);
            return at[1] + view.getHeight() / 2 > playerAt[1] + player.getHeight() / 2;
        }

        private void apply(View button, String label, int mode) {
            TextView text = labelOf(button, label);
            if (text == null) return;
            ViewGroup group = (ViewGroup) button;
            if (mode == HIDE && button.getPivotX() != 0f) {
                // Scaled about its left edge: getLocationInWindow (overlay anchor, row bounds) then
                // still reads the layout position, not left + width / 2 (review #2).
                button.setPivotX(0f);
            }
            if (setScaleX(button, mode == HIDE ? 0f : 1f)) {
                // The overlay's bottom-right row may use (or must leave) the button's place.
                PlayerOverlay.lineChanged(button);
            }
            setAccessible(button, mode != HIDE);
            setScaleX(text, mode == ICON ? 0f : 1f);
            // Icon only: the rest of the button's content (the icon) moves to its middle.
            float offset = 0f;
            if (mode == ICON) {
                int left = Integer.MAX_VALUE;
                int right = Integer.MIN_VALUE;
                for (int i = 0; i < group.getChildCount(); i++) {
                    View child = group.getChildAt(i);
                    if (child == text || child.getVisibility() == View.GONE || child.getWidth() == 0) continue;
                    left = Math.min(left, child.getLeft());
                    right = Math.max(right, child.getRight());
                }
                if (left < right) offset = Math.round(button.getWidth() / 2f - (left + right) / 2f);
            }
            for (int i = 0; i < group.getChildCount(); i++) {
                View child = group.getChildAt(i);
                if (child != text) setTranslationX(child, offset);
            }
        }

        /**
         * A hidden button leaves the accessibility tree too (TalkBack could still press it). The
         * app's own value is kept and put back.
         */
        private void setAccessible(View view, boolean accessible) {
            if (accessible) {
                Integer original = accessibility.remove(view);
                if (original != null && view.getImportantForAccessibility() != original) {
                    view.setImportantForAccessibility(original);
                }
                return;
            }
            int hidden = View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS;
            if (view.getImportantForAccessibility() == hidden) return;
            if (!accessibility.containsKey(view)) accessibility.put(view, view.getImportantForAccessibility());
            view.setImportantForAccessibility(hidden);
            remember(view);
        }

        /** Returns true if the value changed. */
        private boolean setScaleX(View view, float value) {
            if (view.getScaleX() == value) return false;
            view.setScaleX(value);
            remember(view);
            return true;
        }

        private void setTranslationX(View view, float value) {
            if (view.getTranslationX() == value) return;
            view.setTranslationX(value);
            remember(view);
        }

        private void remember(View view) {
            for (WeakReference<View> ref : changed) {
                if (ref.get() == view) return;
            }
            changed.add(new WeakReference<>(view));
        }

        /**
         * Puts back the transforms of the changed views. A detached one is only forgotten: RN
         * resets the transform of a view it recycles, and a remounted row is made of new views.
         */
        private void restoreAll() {
            Iterator<WeakReference<View>> it = changed.iterator();
            while (it.hasNext()) {
                View view = it.next().get();
                if (view != null && view.isAttachedToWindow()) {
                    if (view.getScaleX() != 1f) view.setScaleX(1f);
                    if (view.getTranslationX() != 0f) view.setTranslationX(0f);
                    Integer original = accessibility.get(view);
                    if (original != null) view.setImportantForAccessibility(original);
                }
                it.remove();
            }
            accessibility.clear();
        }
    }
}
