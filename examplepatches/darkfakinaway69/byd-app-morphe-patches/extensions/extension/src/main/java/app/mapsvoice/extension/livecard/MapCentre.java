package app.mapsvoice.extension.livecard;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.RippleDrawable;
import android.view.ViewGroup;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Maps' Settings → Live card: Now playing → Move the map aside. Maps centres the map (and the car, while navigating) in its "safe
 * area": the part of its screen no panel covers. The "Live card: Now playing" patch passes the map's part of it (Maps'
 * SafeArea, its route view bounds) through here as Maps builds it. While the card is open, Maps gets the widest strip
 * of the map that nothing covers:
 * <ul>
 * <li>navigating: between the card and Maps' navigation card (the next turn) with its Re-center button;</li>
 * <li>not navigating: between the card and the other edge of the screen.</li>
 * </ul>
 * Everything is measured where it is on the screen: even with the card and Maps' navigation card on the same side,
 * the centre lands in the part neither covers. (The card itself keeps to the side away from Maps' own controls, see
 * {@link #controlsOnRight}.) Maps' own buttons follow the other, primary bounds: while the card is open those end at
 * the card ({@link #buttonsLeft}, {@link #buttonsRight}), so Maps lays its buttons and Google logo out beside it, as
 * Google's own media card does. Maps' panels keep their places (fixed margins).
 * <p>
 * The card tells it where everything is as it draws ({@link #track}); when that changes, it asks Maps to build its
 * safe area again. Logcat tag: {@code MapsNowPlaying}.
 */
@SuppressWarnings("unused")
public final class MapCentre {
    private static final String TAG = "MapsNowPlaying";
    /** On (the default): the map centre moves beside the open card. Off: Maps' own centre. */
    public static final String KEY = "map_centre";
    /** Maps' navigation card (the next turn): shown while navigating. */
    public static final String NAV_CARD = "nav_card_view";
    /** Maps' Re-center button: counted only while navigating (with the navigation card). */
    private static final String RECENTER = "recenter_button_container";

    /**
     * Strips of the map that are covered, {left, right} in Maps' window (px): the open card first, then Maps'
     * panels; null: no open card (Maps' own centre).
     */
    private static volatile int[][] covered;

    private MapCentre() {
    }

    public static boolean enabled(SharedPreferences preferences) {
        return preferences.getBoolean(KEY, true);
    }

    // Injection points: Maps' safe area for the map (left and right edge in its window, px), as Maps builds it.

    /** The map's left edge: the left end of the widest strip nothing covers. */
    public static int mapLeft(int left, int right) {
        int result = edges(left, right)[0];
        report(true, left, right, result);
        return result;
    }

    /** The map's right edge: the right end of the widest strip nothing covers. */
    public static int mapRight(int left, int right) {
        int result = edges(left, right)[1];
        report(false, left, right, result);
        return result;
    }

    // Injection points: Maps' safe area for its buttons (the primary bounds: its round buttons, Re-center, the speed
    // limit, the Google logo...), left and right edge in its window (px). While the card is open they end at the card,
    // as in Google's own media card: Maps lays its buttons out beside it, even the ones it shows later.

    /** The buttons' left edge: after the open card when the card is on the left. */
    public static int buttonsLeft(int left, int right) {
        int[] card = openCard();
        int result = card != null && !cardOnRight(card, left, right) ? Math.min(right, Math.max(left, card[1])) : left;
        reportButtons(true, left, right, result);
        return result;
    }

    /** The buttons' right edge: before the open card when the card is on the right. */
    public static int buttonsRight(int left, int right) {
        int[] card = openCard();
        int result = card != null && cardOnRight(card, left, right) ? Math.max(left, Math.min(right, card[0])) : right;
        reportButtons(false, left, right, result);
        return result;
    }

    /** The open card's strip {left, right} (px, in Maps' window), or null. */
    private static int[] openCard() {
        int[][] c = covered;
        return c == null || c.length == 0 ? null : c[0];
    }

    private static boolean cardOnRight(int[] card, int left, int right) {
        return card[0] + card[1] > left + right;
    }

    private static volatile String lastButtons;

    private static void reportButtons(boolean leftEdge, int left, int right, int result) {
        try {
            String line = "buttons " + (leftEdge ? "left" : "right") + " edge: " + left + ".." + right
                    + (result != (leftEdge ? left : right) ? (leftEdge ? ", start at " : ", end at ") + result
                    : ", kept");
            if (line.equals(lastButtons)) return;
            lastButtons = line;
            Log.i(TAG, "map centre: " + line);
        } catch (Throwable ignored) {
        }
    }

    /**
     * The map's {left, right}: the widest gap between the covered strips (the card and every Maps panel), if it keeps at
     * least a fifth of the map; else the whole map (Maps' own centre). Never a gap that leaves Maps' panels out: that
     * put the car under Maps' navigation and trip cards.
     */
    public static int[] edges(int left, int right) {
        int[][] c = covered;
        if (c == null || right - left <= 0) return new int[]{left, right};
        int least = (right - left) / 5;
        int[] gap = widestGap(left, right, c, c.length);
        if (gap[1] - gap[0] >= least) return gap;
        return new int[]{left, right};
    }

    /** The widest part of left..right that the first [count] strips don't cover. */
    private static int[] widestGap(int left, int right, int[][] strips, int count) {
        int[][] s = Arrays.copyOf(strips, count);
        Arrays.sort(s, (a, b) -> Integer.compare(a[0], b[0]));
        int bestL = left, bestR = left, at = left;
        for (int[] strip : s) {
            int l = Math.max(left, strip[0]), r = Math.min(right, strip[1]);
            if (r <= l) continue;
            if (l - at > bestR - bestL) {
                bestL = at;
                bestR = l;
            }
            at = Math.max(at, r);
        }
        if (right - at > bestR - bestL) {
            bestL = at;
            bestR = right;
        }
        return new int[]{bestL, bestR};
    }

    // The log: one line each time Maps builds its safe area with a different result.

    private static volatile String lastLeft, lastRight;

    private static void report(boolean leftEdge, int left, int right, int result) {
        try {
            String line = "safe area " + (leftEdge ? "left" : "right") + " edge: map " + left + ".." + right
                    + (leftEdge ? (result != left ? ", narrowed to start at " + result : ", kept")
                                : (result != right ? ", narrowed to end at " + result : ", kept"))
                    + " (" + describe(covered) + ")";
            if (line.equals(leftEdge ? lastLeft : lastRight)) return;
            if (leftEdge) lastLeft = line; else lastRight = line;
            Log.i(TAG, "map centre: " + line);
        } catch (Throwable ignored) {
        }
    }

    private static String describe(int[][] c) {
        if (c == null) return "no open card";
        StringBuilder text = new StringBuilder("card at " + c[0][0] + ".." + c[0][1]);
        for (int i = 1; i < c.length; i++) text.append(", Maps' panel at ").append(c[i][0]).append("..").append(c[i][1]);
        return text.toString();
    }

    // The card.

    private static final int[] where = new int[2];
    private static View navCard, recenter;
    private static long lookedUp;

    /**
     * Called by the card as it draws (Maps' screen draws whenever its panels change, so this follows them too): what
     * covers the map now (nothing while the card is closed, hidden or the setting is off). A change asks Maps to work
     * out its safe area again (it does when its window insets are applied).
     */
    public static void track(View view, boolean open, SharedPreferences preferences) {
        int[][] now = null;
        View root = view.getRootView();
        if (open && view.isShown() && view.getWidth() > 0 && root != null && root.getWidth() > 0
                && enabled(preferences)) {
            view.getLocationInWindow(where);
            List<int[]> strips = new ArrayList<>();
            strips.add(new int[]{where[0], where[0] + view.getWidth()});
            // Every panel Maps shows (navigation card, trip card at the bottom, search box...), found on the screen.
            for (Rect panel : panels(view)) strips.add(new int[]{panel.left, panel.right});
            findPanels(view, root);
            int[] nav = strip(navCard);
            int[] button = nav == null ? null : strip(recenter);
            if (button != null) strips.add(button);
            now = strips.toArray(new int[0][]);
        }
        if (same(covered, now)) return;
        covered = now;
        Log.i(TAG, "map centre: " + (now == null ? "Maps' own" : "beside the open card, " + describe(now)));
        if (root != null) root.post(root::requestApplyInsets);
    }

    /** Maps' navigation card on the screen, in the window (px); null when it isn't shown (not navigating). */
    public static Rect navCardRect(View view) {
        View root = view.getRootView();
        if (root == null) return null;
        findPanels(view, root);
        int[] x = strip(navCard);
        if (x == null) return null;
        int[] at = new int[2];
        navCard.getLocationInWindow(at);
        return new Rect(at[0], at[1], at[0] + navCard.getWidth(), at[1] + navCard.getHeight());
    }

    /** Maps' navigation card on the screen, {left, right} in the window; null when it isn't shown (not navigating). */
    public static int[] navCardStrip(View view) {
        View root = view.getRootView();
        if (root == null) return null;
        findPanels(view, root);
        return strip(navCard);
    }

    /**
     * Maps' own controls, with how much each counts towards its side: the navigation card and the search box (3), and
     * the round map buttons (1 each).
     */
    private static final String[] CONTROLS = {NAV_CARD, "main_suggested_destinations_search_box",
            "map_buttons_view_settings_button", "map_buttons_view_mute_container", "map_buttons_view_zoom_in",
            "map_buttons_view_compass_container"};
    private static final int[] WEIGHTS = {3, 3, 1, 1, 1, 1};
    private static final View[] controls = new View[CONTROLS.length];
    private static long controlsLookedUp;

    /**
     * Which side of the screen Maps' own controls are on, as they are shown now: true at the right, false at the left,
     * null when none is shown or they are evenly on both sides.
     */
    public static Boolean controlsOnRight(View view) {
        View root = view.getRootView();
        if (root == null || root.getWidth() == 0) return null;
        refreshControls(view, root);
        int right = 0, left = 0;
        for (int i = 0; i < CONTROLS.length; i++) {
            int[] s = strip(controls[i]);
            // Skipped: not shown, or as wide as half the screen (an open search, say: no side).
            if (s == null || (s[1] - s[0]) * 2 > root.getWidth()) continue;
            if (s[0] + s[1] >= root.getWidth()) right += WEIGHTS[i]; else left += WEIGHTS[i];
        }
        if (right == left) return null;
        return right > left;
    }

    // Maps' panels, found where they are on the screen (not by name, so they are found in any Maps version): the
    // outermost views that look like a card - raised (elevation) or with a solid background - at least 120 x 48 dp,
    // and smaller than 60% of the screen's width (the map and full-screen layers are left out). One taller than 80% of
    // the screen (a search's results down the side, say) must have a solid background: a raised but empty layer isn't
    // a panel.
    // The Now playing card and the other views of these patches are left out.

    /**
     * Maps' lists and its scene panel, by id: wherever they show, the Now playing card keeps off them, however wide
     * they are (a search's results can take the whole screen). The scene panel stays first.
     */
    private static final String[] LISTS = {"scene_card", "navigation_search_results_list",
            "destination_input_keyboard_search_results_view", "destination_input_recent_place_list_view",
            "destination_input_search_category_list_view", "destination_input_saved_place_category_list_view",
            "alpha_jump_list_view", "suggested_destinations_list"};
    private static int[] listIds;
    private static final List<Rect> lists = new ArrayList<>();

    private static final List<Rect> panels = new ArrayList<>();
    private static long panelsAt;
    private static String panelsLogged;

    /** Maps' wide lists (search results) shown now, in the window (px): those not already among {@link #panels}. */
    public static List<Rect> lists(View view) {
        panels(view);
        return lists;
    }

    /** When Maps' panels were last looked up. */
    public static long lookedUpAt() {
        return panelsAt;
    }

    private static boolean isList(View v) {
        int id = v.getId();
        if (id == View.NO_ID) return false;
        if (listIds == null) {
            int[] ids = new int[LISTS.length];
            for (int i = 0; i < ids.length; i++) {
                ids[i] = v.getResources().getIdentifier(LISTS[i], "id", v.getContext().getPackageName());
                if (ids[i] == 0) ids[i] = v.getResources().getIdentifier(LISTS[i], "id", "com.google.android.apps.maps");
            }
            listIds = ids;
        }
        for (int known : listIds) if (known != 0 && known == id) return true;
        return false;
    }

    /** Maps' panels shown now, in the window (px). Looked up again at most four times a second. */
    public static List<Rect> panels(View view) {
        long now = SystemClock.uptimeMillis();
        if (now - panelsAt < 250) return panels;
        panelsAt = now;
        panels.clear();
        lists.clear();
        try {
            View root = view.getRootView();
            if (root == null || root.getWidth() == 0) return panels;
            StringBuilder names = new StringBuilder();
            collect(root, root.getWidth(), root.getHeight(), view.getResources().getDisplayMetrics().density, names, 0);
            String line = names.toString();
            if (!line.equals(panelsLogged)) {
                panelsLogged = line;
                Log.i(TAG, "Maps' panels: " + (line.isEmpty() ? "none" : line));
            }
        } catch (Throwable error) {
            panels.clear();
            lists.clear();
        }
        return panels;
    }

    private static void collect(View v, int width, int height, float density, StringBuilder names, int depth) {
        if (depth > 60 || v.getVisibility() != View.VISIBLE || v.getAlpha() < 0.05f) return;
        if (v.getClass().getName().startsWith("app.mapsvoice.")) return;
        int w = v.getWidth(), h = v.getHeight();
        boolean big = w >= 120 * density && h >= 48 * density, narrow = w <= width * 0.6f, list = big && isList(v);
        if (big && narrow && looksLikePanel(v) && (h <= height * 0.8f || list || solid(v))) {
            int[] at = new int[2];
            v.getLocationInWindow(at);
            Rect r = new Rect(at[0], at[1], at[0] + w, at[1] + h);
            if (r.intersect(0, 0, width, height) && r.width() >= 48 * density && r.height() >= 24 * density) {
                panels.add(r);
                names.append(names.length() == 0 ? "" : ", ").append(name(v)).append(' ').append(r.toShortString());
            }
            return;
        }
        // A list without a panel of its own, or wider than one: not an empty list, and Maps' scene panel only with a
        // solid background (it can also be a see-through holder over the whole map).
        if (list && (solid(v) || v.getId() != listIds[0]
                && v instanceof ViewGroup && ((ViewGroup) v).getChildCount() > 0)) {
            int[] at = new int[2];
            v.getLocationInWindow(at);
            Rect r = new Rect(at[0], at[1], at[0] + w, at[1] + h);
            if (r.intersect(0, 0, width, height)) {
                lists.add(r);
                names.append(names.length() == 0 ? "" : ", ").append("list ").append(name(v)).append(' ')
                        .append(r.toShortString());
            }
            return;
        }
        if (v instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) v;
            for (int i = 0; i < group.getChildCount(); i++) collect(group.getChildAt(i), width, height, density, names, depth + 1);
        }
    }

    private static boolean looksLikePanel(View v) {
        return v.getElevation() + v.getTranslationZ() > 0.5f || solid(v);
    }

    private static boolean solid(View v) {
        Drawable background = v.getBackground();
        if (background == null) return false;
        if (background instanceof ColorDrawable) return Color.alpha(((ColorDrawable) background).getColor()) > 200;
        if (background instanceof RippleDrawable && ((RippleDrawable) background).getNumberOfLayers() == 0) return false;
        return background.getOpacity() != PixelFormat.TRANSPARENT;
    }

    public static String name(View v) {
        try {
            // Only real resource IDs (a package byte on top): IDs from View.generateViewId() (small numbers) have no
            // name, and asking made Android log "Invalid resource ID" and throw, several times a second.
            int id = v.getId();
            if (id != View.NO_ID && (id >>> 24) != 0) return v.getResources().getResourceEntryName(id);
        } catch (Throwable ignored) {
        }
        return v.getClass().getSimpleName();
    }

    /** Maps' round map buttons (settings, mute, zoom, compass) shown now, in the window (px). */
    public static List<Rect> roundButtons(View view) {
        List<Rect> out = new ArrayList<>();
        View root = view.getRootView();
        if (root == null || root.getWidth() == 0) return out;
        refreshControls(view, root);
        for (int i = 0; i < CONTROLS.length; i++) {
            if (WEIGHTS[i] != 1 || controls[i] == null) continue;
            try {
                View c = controls[i];
                if (!c.isShown() || c.getWidth() == 0) continue;
                int[] at = new int[2];
                c.getLocationInWindow(at);
                out.add(new Rect(at[0], at[1], at[0] + c.getWidth(), at[1] + c.getHeight()));
            } catch (Throwable ignored) {
            }
        }
        return out;
    }

    private static void refreshControls(View view, View root) {
        long now = SystemClock.uptimeMillis();
        boolean missing = false;
        for (View control : controls) missing |= control == null || !control.isAttachedToWindow();
        if (missing && now - controlsLookedUp >= 1000) {
            controlsLookedUp = now;
            for (int i = 0; i < CONTROLS.length; i++) {
                if (controls[i] == null || !controls[i].isAttachedToWindow()) controls[i] = find(view, root, CONTROLS[i]);
            }
        }
    }

    /** Looks Maps' panels up by their ids (again at most once a second while one is missing). */
    private static void findPanels(View view, View root) {
        boolean missing = navCard == null || !navCard.isAttachedToWindow()
                || recenter == null || !recenter.isAttachedToWindow();
        long now = SystemClock.uptimeMillis();
        if (!missing || now - lookedUp < 1000) return;
        lookedUp = now;
        navCard = find(view, root, NAV_CARD);
        recenter = find(view, root, RECENTER);
    }

    private static View find(View view, View root, String name) {
        try {
            int id = view.getResources().getIdentifier(name, "id", view.getContext().getPackageName());
            if (id == 0) id = view.getResources().getIdentifier(name, "id", "com.google.android.apps.maps");
            return id == 0 ? null : root.findViewById(id);
        } catch (Throwable error) {
            return null;
        }
    }
    /** Where [panel] is across the window, or null when it isn't shown. */
    private static int[] strip(View panel) {
        try {
            if (panel == null || !panel.isAttachedToWindow() || !panel.isShown() || panel.getWidth() == 0
                    || panel.getHeight() == 0 || panel.getAlpha() < 0.05f) return null;
            int[] at = new int[2];
            panel.getLocationInWindow(at);
            return new int[]{at[0], at[0] + panel.getWidth()};
        } catch (Throwable error) {
            return null;
        }
    }

    /** The card is gone (Maps' screen closed). */
    public static void clear(View view) {
        if (covered == null) return;
        covered = null;
        View root = view.getRootView();
        if (root != null) root.post(root::requestApplyInsets);
    }

    /** Equal, or less than 2 px apart (the card's springs and Maps' panels settle on fractions). */
    private static boolean same(int[][] a, int[][] b) {
        if (a == null || b == null) return a == b;
        if (a.length != b.length) return false;
        for (int i = 0; i < a.length; i++) {
            if (Math.abs(a[i][0] - b[i][0]) >= 2 || Math.abs(a[i][1] - b[i][1]) >= 2) return false;
        }
        return true;
    }
}
