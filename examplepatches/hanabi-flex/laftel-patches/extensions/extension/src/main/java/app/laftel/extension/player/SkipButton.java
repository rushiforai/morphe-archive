package app.laftel.extension.player;

import android.content.SharedPreferences;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import app.laftel.extension.settings.PatchSettings;
import app.laftel.extension.shared.Utils;

/**
 * Smaller or hidden "오프닝 스킵" / "엔딩 스킵" button of the episode player, portrait and landscape.
 *
 * The app has one React Native (Hermes JS) button for both; JS changes its label and fades it. As
 * in {@link BottomButtons} only the view's transform is changed, never its layout:
 * <ul>
 *   <li>Smaller: scaled about its bottom right corner, so it stays in its corner and within its
 *       JS layout (Pressability measures that; a view moved out of it would lose taps). In the
 *       original only the label takes touches (pointerEvents box-none), and that area shrinks with
 *       the drawing.</li>
 *   <li>Hidden: scale 0 and INVISIBLE. RN's hit test (TouchTargetHelper.getChildPoint) skips a
 *       child whose transform cannot be inverted but ignores visibility; gesture-handler, which
 *       has the player's tap, double tap and long press, skips an invisible child but ignores the
 *       failed inversion. Both are needed for touches to reach the player.</li>
 * </ul>
 * What the button does and the app's own auto skip are not touched.
 * Evidence: docs/analysis/findings/2026-12-24-skip-button.md.
 */
@SuppressWarnings("unused")
public final class SkipButton {

    /** Must match PATCH_NAME in SkipButtonPatch.kt. */
    public static final String PATCH_NAME = "Opening and ending skip button";

    public static final int SHOW = 0;
    public static final int SMALL = 1;
    public static final int SMALLER = 2;
    public static final int HIDE = 3;

    private static final String PREF = "player.skip_button";
    private static final int DEFAULT_MODE = SMALL;

    /**
     * How the label starts. The word after it is "스킵", or another one for a title the app has an
     * easter egg for (JS useSkipWord), so it is not checked.
     */
    private static final String[] LABEL_STARTS = {"오프닝 ", "엔딩 "};

    /** The button is searched at most this often between layout passes while it is not known. */
    private static final long SEARCH_MS = 300;

    private static volatile Boolean available;
    private static volatile int mode = -1;

    /** By attached player. Main thread only; removed when the player is detached. */
    private static final Map<View, Watcher> watchers = new HashMap<>();

    private SkipButton() {
    }

    /** Whether the Opening and ending skip button patch was applied to this app. */
    public static boolean isAvailable() {
        Boolean value = available;
        if (value == null) {
            value = PatchSettings.getAppliedPatchList().contains(PATCH_NAME);
            available = value;
        }
        return value;
    }

    public static int getMode() {
        int value = mode;
        if (value < 0) {
            SharedPreferences prefs = PatchSettings.prefs();
            value = prefs == null ? DEFAULT_MODE : prefs.getInt(PREF, DEFAULT_MODE);
            if (value < SHOW || value > HIDE) value = DEFAULT_MODE;
            mode = value;
        }
        return value;
    }

    /** Saves the mode and applies it to the players on screen. Returns false if not saved. */
    public static boolean setMode(int value) {
        SharedPreferences prefs = PatchSettings.prefs();
        if (prefs == null || !prefs.edit().putInt(PREF, value).commit()) return false;
        mode = value;
        Utils.runOnMainThread(() -> {
            for (Watcher watcher : new ArrayList<>(watchers.values())) watcher.check(true);
        });
        return true;
    }

    public static String describeMode(int value) {
        switch (value) {
            case SHOW:
                return "원래 크기";
            case SMALLER:
                return "더 작게 (50%)";
            case HIDE:
                return "숨기기";
            default:
                return "작게 (70%)";
        }
    }

    private static float scaleOf(int value) {
        switch (value) {
            case SHOW:
                return 1f;
            case SMALLER:
                return 0.5f;
            case HIDE:
                return 0f;
            default:
                return 0.7f;
        }
    }

    /** Called by {@link PlayerOverlay} when a player view is attached to a window. */
    static void install(View player) {
        try {
            if (!isAvailable() || watchers.containsKey(player)) return;
            Watcher watcher = new Watcher(player);
            watchers.put(player, watcher);
            watcher.check(true);
        } catch (Throwable ex) {
            Utils.logException("Skip button: install failure", ex);
        }
    }

    /** Called by {@link PlayerOverlay} when a player view is detached from its window. */
    static void uninstall(View player) {
        try {
            Watcher watcher = watchers.remove(player);
            if (watcher != null) watcher.stop();
        } catch (Throwable ex) {
            Utils.logException("Skip button: uninstall failure", ex);
        }
    }

    /** Applies the setting to the skip button of one attached player. */
    private static final class Watcher implements ViewTreeObserver.OnGlobalLayoutListener,
            ViewTreeObserver.OnPreDrawListener {

        private final View player;
        private final ViewTreeObserver observer;
        /** The button, while it is known, and its values before this class changed them. */
        private View button;
        private int accessibility;
        /** This class made the button INVISIBLE. */
        private boolean hidden;
        /** The scale this class set on the button. */
        private float scale = 1f;
        private long searchedAt;
        private boolean logged;

        Watcher(View player) {
            this.player = player;
            this.observer = player.getViewTreeObserver();
            observer.addOnGlobalLayoutListener(this);
            observer.addOnPreDrawListener(this);
        }

        void stop() {
            if (observer.isAlive()) {
                observer.removeOnGlobalLayoutListener(this);
                observer.removeOnPreDrawListener(this);
            }
            forget();
        }

        @Override
        public void onGlobalLayout() {
            check(true);
        }

        @Override
        public boolean onPreDraw() {
            check(false);
            return true;
        }

        /** @param search look for an unknown button now, not only every {@link #SEARCH_MS}. */
        void check(boolean search) {
            try {
                int value = getMode();
                // RN reuses views: a button that was removed may come back as something else.
                if (button != null && (value == SHOW || !button.isAttachedToWindow() || !hasLabel(button))) {
                    forget();
                }
                if (value == SHOW || !player.isShown()) return;
                if (button == null) {
                    long now = SystemClock.uptimeMillis();
                    if (!search && now - searchedAt < SEARCH_MS) return;
                    searchedAt = now;
                    // The player and its JS controls are children of the same view.
                    ViewParent parent = player.getParent();
                    button = parent instanceof ViewGroup ? find((ViewGroup) parent) : null;
                    if (button == null) return;
                    accessibility = button.getImportantForAccessibility();
                    if (!logged) {
                        logged = true;
                        Utils.logDebug("Skip button: found " + button.getWidth() + "x" + button.getHeight());
                    }
                }
                apply(value);
            } catch (Throwable ex) {
                Utils.logException("Skip button: check failure", ex);
            }
        }

        private void apply(int value) {
            // Checked every frame: the size changes with the label and the layout.
            if (button.getPivotX() != button.getWidth()) button.setPivotX(button.getWidth());
            if (button.getPivotY() != button.getHeight()) button.setPivotY(button.getHeight());
            scale = scaleOf(value);
            if (button.getScaleX() != scale) button.setScaleX(scale);
            if (button.getScaleY() != scale) button.setScaleY(scale);
            if (value == HIDE) {
                // RN may set VISIBLE again when it lays the button out.
                if (button.getVisibility() == View.VISIBLE) button.setVisibility(View.INVISIBLE);
                hidden = true;
            } else {
                unhide(button);
            }
            // TalkBack could still press a hidden button.
            int wanted = value == HIDE ? View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS : accessibility;
            if (button.getImportantForAccessibility() != wanted) button.setImportantForAccessibility(wanted);
        }

        private void unhide(View view) {
            if (hidden && view.getVisibility() == View.INVISIBLE) view.setVisibility(View.VISIBLE);
            hidden = false;
        }

        /**
         * Puts back what this class changed. RN resets the transform of a view it recycles but not
         * importantForAccessibility, so a removed button is put back too.
         */
        private void forget() {
            View view = button;
            if (view == null) return;
            button = null;
            unhide(view);
            if (view.getScaleX() == scale) view.setScaleX(1f);
            if (view.getScaleY() == scale) view.setScaleY(1f);
            if (view.getImportantForAccessibility() == View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS) {
                view.setImportantForAccessibility(accessibility);
            }
            scale = 1f;
        }

        private View find(ViewGroup group) {
            for (int i = group.getChildCount() - 1; i >= 0; i--) {
                View child = group.getChildAt(i);
                if (child == player || !(child instanceof ViewGroup)) continue;
                if (child.isClickable() && hasLabel(child) && inLowerRight(child)) return child;
                View hit = find((ViewGroup) child);
                if (hit != null) return hit;
            }
            return null;
        }

        /** Whether the view's only child is a text such as "오프닝 스킵". */
        private static boolean hasLabel(View view) {
            if (!(view instanceof ViewGroup) || ((ViewGroup) view).getChildCount() != 1) return false;
            View child = ((ViewGroup) view).getChildAt(0);
            if (!(child instanceof TextView)) return false;
            CharSequence text = ((TextView) child).getText();
            if (text == null) return false;
            String label = text.toString();
            for (String start : LABEL_STARTS) {
                if (label.startsWith(start)) return true;
            }
            return false;
        }

        private boolean inLowerRight(View view) {
            int[] at = new int[2];
            view.getLocationInWindow(at);
            int[] playerAt = new int[2];
            player.getLocationInWindow(playerAt);
            return at[0] + view.getWidth() / 2 > playerAt[0] + player.getWidth() / 2
                    && at[1] + view.getHeight() / 2 > playerAt[1] + player.getHeight() / 2;
        }
    }
}
