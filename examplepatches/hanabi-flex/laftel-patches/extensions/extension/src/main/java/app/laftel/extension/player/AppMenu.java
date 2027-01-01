package app.laftel.extension.player;

import android.graphics.Rect;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

import app.laftel.extension.clipboard.ClipboardHost;
import app.laftel.extension.shared.Utils;

/**
 * Opens the player's own settings drawer (⋮ at the top right, then a row of the drawer) by clicking
 * its buttons as an accessibility service would, so the app handles the choice as usual: its own
 * checks, upsell and state.
 *
 * <p>The drawer stays mounted (and VISIBLE) while closed; it is moved off screen or faded out. So
 * the drawer counts as open only while its panel is on screen, and rows to tap and its close (X)
 * button are searched only inside the open panel. {@link #mountedRowValue} and
 * {@link #isMainListMounted} read (never tap) text groups of the closed panel, clickable or not. Drawer rows have no content description of their own and are matched
 * by their text ("화질 설정", "재생 속도", "자막"; options "x 1.0", "끄기", a subtitle name). The ⋮ and the X have neither
 * text nor description and are found by place: the rightmost such button near the top, outside
 * the panel (⋮) or inside it (X).
 *
 * <p>Each run is tied to the full screen player it started from (the ⋮ must lie within it) and
 * stops when that player leaves the window or full screen, the drawer closes under it, or a step
 * times out.
 * Evidence: docs/analysis/findings/2026-12-15-player-controls-feasibility.md §8.1 (S1, S3–S5).
 */
final class AppMenu {

    static final String ROW_QUALITY = "화질 설정";
    static final String ROW_SPEED = "재생 속도";
    /** Drawn only when the episode has subtitles (JS {@code hasSubtitle}); its value is the track name or "끄기". */
    static final String ROW_SUBTITLE = "자막";
    static final String SUBTITLE_OFF = "끄기";
    /**
     * Ends the "화질 설정" row's value for a downloaded episode ("1080P · 다운로드됨"), whose quality is
     * fixed. Bundle string s22597 " · 다운로드됨"; device dump sub-1 02-drawer.
     */
    static final String QUALITY_DOWNLOADED = "다운로드됨";

    private static final long POLL_MS = 50;
    private static final long STEP_TIMEOUT_MS = 2500;
    /** Time for the app to act on an option before the drawer is closed (watched meanwhile). */
    private static final long CLOSE_DELAY_MS = 400;

    private static final Handler handler = new Handler(Looper.getMainLooper());
    private static Run running;
    /** The drawer panel, once seen. */
    private static WeakReference<View> panelRef = new WeakReference<>(null);

    interface RowMatcher {
        boolean matches(List<String> texts);
    }

    /** The options to choose, best first, given the texts of the main list row that was opened. */
    interface OptionChooser {
        List<RowMatcher> choose(List<String> rowTexts);
    }

    private AppMenu() {
    }

    /** Opens the drawer at the given row's list (for example the speed list) and leaves it open. */
    static void openRow(View from, View player, String row) {
        start(from, player, row, null, "open " + row);
    }

    /** Opens the given row's list, taps the option, and closes the drawer if it still shows that list. */
    static void choose(View from, View player, String row, RowMatcher option, String what) {
        List<RowMatcher> options = new ArrayList<>();
        options.add(option);
        start(from, player, row, rowTexts -> options, what);
    }

    /** Like {@link #choose} with the option picked from the row's current value. */
    static void chooseFrom(View from, View player, String row, OptionChooser chooser, String what) {
        start(from, player, row, chooser, what);
    }

    /** An option of a list: a row with exactly this one text. */
    static RowMatcher option(String text) {
        return texts -> texts.size() == 1 && texts.get(0).equals(text);
    }

    /**
     * The value of a main list row of the drawer ("한국어" for "자막"), read while the drawer is
     * closed: the drawer keeps its main list mounted off screen (device dumps S1, S9). Null when
     * the drawer or the row is not there; for "자막" that means the episode has no subtitles.
     * The row need not be clickable: for a downloaded episode the "화질 설정" row is drawn
     * disabled (not clickable) with the value "1080P · 다운로드됨" (sub-3 log).
     */
    static String mountedRowValue(View root, String row) {
        View panel = panel(root);
        if (panel == null) return null;
        View found = findTextGroup(panel, texts -> texts.size() == 2 && texts.get(0).equals(row));
        if (found == null) return null;
        List<String> texts = new ArrayList<>();
        collectTexts(found, texts, 3);
        return texts.size() == 2 ? texts.get(1) : null;
    }

    /**
     * Whether the drawer's main list is mounted, so {@link #mountedRowValue} can be trusted. Right
     * after a choice the drawer slides away still showing the option list ("끄기", "한국어"), and
     * the main list returns about a second later (sub-3 log): row values are unknown meanwhile.
     * The "재생 속도" row is drawn for every episode.
     */
    static boolean isMainListMounted(View root) {
        View panel = panel(root);
        return panel != null && findTextGroup(panel, texts -> texts.size() == 2 && texts.get(0).equals(ROW_SPEED)) != null;
    }

    /**
     * For the log: the texts of the panel's clickables (one or more texts), in search order.
     * Non-clickable rows, such as the downloaded "화질 설정" row, are not listed.
     */
    static String describeMountedRows(View root) {
        View panel = panel(root);
        if (panel == null) return "no panel";
        List<List<String>> rows = new ArrayList<>();
        collectRows(panel, rows);
        int[] at = new int[2];
        panel.getLocationInWindow(at);
        return "panel " + Integer.toHexString(System.identityHashCode(panel)) + " at " + at[0] + "," + at[1]
                + " open " + isOnScreen(panel) + ", rows " + rows;
    }

    private static void collectRows(View view, List<List<String>> out) {
        if (view.getVisibility() != View.VISIBLE) return;
        if (view.isClickable()) {
            List<String> texts = new ArrayList<>();
            collectTexts(view, texts, 3);
            if (!texts.isEmpty()) out.add(texts);
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) collectRows(group.getChildAt(i), out);
        }
    }

    /** The drawer panel of this window (open or closed), or null; for leaving it out of searches. */
    static View drawerPanel(View root) {
        return panel(root);
    }

    /** The speed option for 1x in the speed list ("x 1.0"); not the main list's "재생 속도" row. */
    static boolean isNormalSpeedOption(List<String> texts) {
        if (texts.contains(ROW_SPEED)) return false;
        for (String text : texts) {
            Double rate = speedOf(text);
            if (rate != null && rate == 1.0) return true;
        }
        return false;
    }

    private static Double speedOf(String text) {
        if (!text.startsWith("x ")) return null;
        try {
            return Double.parseDouble(text.substring(2).trim());
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    /**
     * Whether the app's drawer is on screen in this window. Cheap once the panel was seen; the
     * overlay hides its buttons meanwhile.
     */
    static boolean isDrawerOpen(View root) {
        View panel = panel(root);
        return panel != null && isOnScreen(panel);
    }

    /** Like {@link #isDrawerOpen} but without searching for the panel: cheap enough for every frame. */
    static boolean isKnownDrawerOpen(View root) {
        View panel = panelRef.get();
        return panel != null && panel.isAttachedToWindow() && panel.getRootView() == root && isOnScreen(panel);
    }

    private static void start(View from, View player, String row, OptionChooser option, String what) {
        try {
            if (running != null) {
                Utils.logDebug("App menu: busy, ignored " + what);
                return;
            }
            View root = from.getRootView();
            if (player == null || !player.isAttachedToWindow() || player.getRootView() != root) {
                Utils.logDebug("App menu: no player for " + what);
                return;
            }
            if (isDrawerOpen(root)) {
                Utils.logDebug("App menu: drawer already open, ignored " + what);
                return;
            }
            View menu = findTopRightButton(root, true);
            if (menu != null && !isWithin(menu, player)) menu = null;
            if (menu == null) {
                Utils.logDebug("App menu: no menu button for " + what);
                return;
            }
            running = new Run(root, player, row, option, what);
            running.begin(menu);
        } catch (Throwable ex) {
            running = null;
            Utils.logException("App menu: start failure", ex);
        }
    }

    /** Whether the view lies within the player's area (the ⋮ belongs to the player's controller). */
    private static boolean isWithin(View view, View player) {
        int[] at = new int[2];
        view.getLocationInWindow(at);
        int[] playerAt = new int[2];
        player.getLocationInWindow(playerAt);
        return at[0] >= playerAt[0] && at[1] >= playerAt[1]
                && at[0] + view.getWidth() <= playerAt[0] + player.getWidth()
                && at[1] + view.getHeight() <= playerAt[1] + player.getHeight();
    }

    /** One drawer action, step by step on the main thread. */
    private static final class Run {
        private final View root;
        private final WeakReference<View> player;
        private final String row;
        private final OptionChooser option;
        private final String what;
        private boolean finished;

        Run(View root, View player, String row, OptionChooser option, String what) {
            this.root = root;
            this.player = new WeakReference<>(player);
            this.row = row;
            this.option = option;
            this.what = what;
        }

        interface Finder {
            View find();
        }

        interface Found {
            void on(View view);
        }

        void begin(View menu) {
            tap(menu, "menu");
            // Step 1: the drawer's main list shows the row.
            waitFor(() -> findInOpenPanel(texts -> texts.contains(row)), rowView -> {
                tap(rowView, row);
                if (option == null) {
                    // Step 2: the row's list shows (its main row is gone from the open panel).
                    waitFor(() -> isDrawerOpen(root) && findInOpenPanel(texts -> texts.contains(row)) == null
                            ? root : null, ignored -> finish("done"));
                    return;
                }
                List<String> rowTexts = new ArrayList<>();
                collectTexts(rowView, rowTexts, 3);
                List<RowMatcher> options = option.choose(rowTexts);
                // Step 2: the row's list shows (the main list, whose other rows could match an
                // option, is gone) with one of the options, the first in the given order.
                waitFor(() -> {
                    if (!isDrawerOpen(root) || findInOpenPanel(texts -> texts.contains(row)) != null) return null;
                    for (RowMatcher matcher : options) {
                        View hit = findInOpenPanel(matcher);
                        if (hit != null) return hit;
                    }
                    return null;
                }, optionView -> {
                    tap(optionView, "option");
                    waitForClose(SystemClock.uptimeMillis());
                });
            });
        }

        /**
         * Gives the app {@link #CLOSE_DELAY_MS} to act on the option, then closes the drawer if it
         * still shows the row's list. The drawer is watched meanwhile: once it closes (the app or
         * the user closed it), the run ends and a drawer opened again later is left alone.
         */
        private void waitForClose(long pickedAt) {
            handler.postDelayed(() -> {
                if (finished) return;
                try {
                    if (!alive()) {
                        finish("player gone");
                        return;
                    }
                    View panel = panel(root);
                    if (panel == null || !isOnScreen(panel)) {
                        finish("done");
                        return;
                    }
                    if (SystemClock.uptimeMillis() - pickedAt < CLOSE_DELAY_MS) {
                        waitForClose(pickedAt);
                        return;
                    }
                    if (findInOpenPanel(texts -> texts.contains(row)) != null) {
                        // Back at the main list: the app moved on by itself.
                        finish("done, drawer left as the app shows it");
                        return;
                    }
                    View close = findTopRightButton(panel, false);
                    if (close == null) {
                        finish("done, no close button");
                        return;
                    }
                    tap(close, "close");
                    waitFor(() -> isDrawerOpen(root) ? null : root, ignored -> finish("done, drawer closed"));
                } catch (Throwable ex) {
                    fail("close failure", ex);
                }
            }, POLL_MS);
        }

        private View findInOpenPanel(RowMatcher matcher) {
            View panel = panel(root);
            if (panel == null || !isOnScreen(panel)) return null;
            return findRowView(panel, matcher, true);
        }

        /** The player is still in this window and still the full screen player. */
        private boolean alive() {
            View view = player.get();
            if (!root.isAttachedToWindow() || view == null || !view.isAttachedToWindow() || view.getRootView() != root) {
                return false;
            }
            int width = root.getWidth();
            return width > root.getHeight()
                    && view.getWidth() >= PlayerOverlay.Host.barFreeArea(root).width() - 2;
        }

        /** Polls for the next step's view until it shows or the step times out. */
        private void waitFor(Finder finder, Found found) {
            long startedAt = SystemClock.uptimeMillis();
            Runnable poll = new Runnable() {
                @Override
                public void run() {
                    if (finished) return;
                    try {
                        if (!alive()) {
                            finish("player gone");
                            return;
                        }
                        View view = finder.find();
                        if (view != null) {
                            found.on(view);
                            return;
                        }
                        if (SystemClock.uptimeMillis() - startedAt > STEP_TIMEOUT_MS) {
                            finish("timed out");
                            return;
                        }
                        handler.postDelayed(this, POLL_MS);
                    } catch (Throwable ex) {
                        fail("step failure", ex);
                    }
                }
            };
            handler.postDelayed(poll, POLL_MS);
        }

        /**
         * Clicks the view as an accessibility service would (performClick). React Native turns this
         * into the Pressable's onPress; touch events synthesized on the window did not reach it
         * (device test menu-1).
         */
        private void tap(View view, String target) {
            // A false result is only logged: the next step's wait decides whether the click worked.
            if (!view.performClick()) Utils.logDebug("App menu: " + what + ": click on " + target + " not handled");
        }

        private void fail(String message, Throwable ex) {
            Utils.logException("App menu: " + what + ": " + message, ex);
            finish("failed");
        }

        private void finish(String result) {
            if (finished) return;
            finished = true;
            Utils.logDebug("App menu: " + what + ": " + result);
            if (running == this) running = null;
        }
    }

    /**
     * The drawer panel: the window-high, narrow ancestor of the row "화질 설정" or "재생 속도".
     * Found also while the drawer is closed (its main list stays mounted off screen), then kept
     * weakly; it is mounted again when the episode changes.
     */
    private static View panel(View root) {
        if (root.getWidth() <= root.getHeight()) return null; // Portrait: a bottom sheet, not this drawer.
        View cached = panelRef.get();
        if (cached != null && cached.isAttachedToWindow() && cached.getRootView() == root && isPanelShape(cached, root)) {
            return cached;
        }
        View row = findRowView(root, texts -> texts.contains(ROW_QUALITY) || texts.contains(ROW_SPEED), false);
        if (row == null) return null;
        for (ViewParent parent = row.getParent(); parent instanceof View; parent = parent.getParent()) {
            View view = (View) parent;
            if (isPanelShape(view, root)) {
                panelRef = new WeakReference<>(view);
                Utils.logDebug("App menu: drawer panel found, open " + isOnScreen(view));
                return view;
            }
        }
        return null;
    }

    /**
     * Window-high, at most half the window wide, laid out in the right half (the drawer slides in from
     * the right). Without the system bars: the app's layout ends at them (Host.barFreeArea).
     */
    private static boolean isPanelShape(View view, View root) {
        Rect area = PlayerOverlay.Host.barFreeArea(root);
        if (view.getHeight() < area.height() * 9 / 10 || view.getWidth() > root.getWidth() / 2) return false;
        int[] at = new int[2];
        view.getLocationInWindow(at);
        return at[0] - Math.round(view.getTranslationX()) >= area.centerX() - 2;
    }

    /** Shown, not faded out, and at least half of it within the window. */
    private static final Rect visibleRect = new Rect();

    static boolean isOnScreen(View view) {
        if (view == null || !view.isAttachedToWindow() || !view.isShown()) return false;
        float alpha = 1f;
        for (View current = view; current != null; ) {
            alpha *= current.getAlpha();
            ViewParent parent = current.getParent();
            current = parent instanceof View ? (View) parent : null;
        }
        if (alpha <= 0.5f) return false;
        Rect visible = visibleRect; // Main thread only.
        if (!view.getGlobalVisibleRect(visible)) return false;
        return visible.width() * 2 >= view.getWidth() && visible.height() * 2 >= view.getHeight();
    }

    /** A clickable view (not ours, on screen if asked) whose texts match. */
    private static View findRowView(View view, RowMatcher matcher, boolean onScreen) {
        if (view.getVisibility() != View.VISIBLE || view.getTag() instanceof PlayerOverlay.Host
                || view.getTag() instanceof FullScreenChat.Host
                || view.getTag() instanceof CommentTimestamps.Host
                || view.getTag() instanceof ClipboardHost
                || view.getTag() instanceof LevelOverlay.Host) return null;
        if (view.isClickable()) {
            List<String> texts = new ArrayList<>();
            collectTexts(view, texts, 3);
            if (!texts.isEmpty() && matcher.matches(texts) && (!onScreen || isOnScreen(view))) return view;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                View hit = findRowView(group.getChildAt(i), matcher, onScreen);
                if (hit != null) return hit;
            }
        }
        return null;
    }

    /** The first view group under {@code view} (clickable or not) whose texts match. */
    private static View findTextGroup(View view, RowMatcher matcher) {
        if (view.getVisibility() != View.VISIBLE || !(view instanceof ViewGroup)) return null;
        List<String> texts = new ArrayList<>();
        collectTexts(view, texts, 3);
        if (!texts.isEmpty() && matcher.matches(texts)) return view;
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) {
            View hit = findTextGroup(group.getChildAt(i), matcher);
            if (hit != null) return hit;
        }
        return null;
    }

    private static void collectTexts(View view, List<String> out, int depth) {
        if (view instanceof TextView) {
            CharSequence text = ((TextView) view).getText();
            if (text != null && text.length() > 0) out.add(text.toString().trim());
            return;
        }
        if (!(view instanceof ViewGroup) || depth == 0) return;
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) {
            collectTexts(group.getChildAt(i), out, depth - 1);
        }
    }

    /**
     * The rightmost clickable button on screen without text or description in the top fifth of
     * the window, under {@code scope}: the player's ⋮ (scope = window, outside the drawer panel)
     * or the drawer's X (scope = the open panel).
     */
    private static View findTopRightButton(View scope, boolean outsidePanel) {
        View root = scope.getRootView();
        View panel = outsidePanel ? panel(root) : null;
        View[] best = new View[1];
        int[] bestRight = {Integer.MIN_VALUE};
        scanTop(scope, root.getHeight() / 5, panel, best, bestRight);
        return best[0];
    }

    private static void scanTop(View view, int limit, View skip, View[] best, int[] bestRight) {
        if (view == skip || view.getVisibility() != View.VISIBLE
                || view.getTag() instanceof PlayerOverlay.Host || view.getTag() instanceof FullScreenChat.Host
                || view.getTag() instanceof CommentTimestamps.Host
                || view.getTag() instanceof ClipboardHost
                || view.getTag() instanceof LevelOverlay.Host) {
            return;
        }
        if (view.isClickable() && view.getWidth() > 0) {
            CharSequence description = view.getContentDescription();
            int[] at = new int[2];
            view.getLocationInWindow(at);
            int centerY = at[1] + view.getHeight() / 2;
            int right = at[0] + view.getWidth();
            if ((description == null || description.length() == 0) && centerY < limit && right > bestRight[0]) {
                List<String> texts = new ArrayList<>();
                collectTexts(view, texts, 3);
                if (texts.isEmpty() && isOnScreen(view)) {
                    best[0] = view;
                    bestRight[0] = right;
                }
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                scanTop(group.getChildAt(i), limit, skip, best, bestRight);
            }
        }
    }
}
