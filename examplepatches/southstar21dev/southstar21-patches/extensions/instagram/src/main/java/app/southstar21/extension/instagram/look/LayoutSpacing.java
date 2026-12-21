package app.southstar21.extension.instagram.look;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;

import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import app.southstar21.extension.instagram.Health;

/**
 * Look's Spacing: the gap between posts in the Home feed.
 *
 * Instagram's gap is the empty bottom of each post's last row (the one with the buttons and the
 * caption), and between some posts also a thin, empty Litho row. Both are Litho rows, so their
 * height is changed where Litho measures them, and the feed lays them out at the new height in the
 * pass it was making anyway. A shorter row only loses some of its empty bottom; a taller one gets
 * empty room under its content. Nothing is set on the rows and no other row changes.
 *
 * At measure time a row has nothing mounted yet, so a post's last row is known by its Litho
 * component's class: a row with the buttons or the caption right above a gap row or above the
 * next post's header is one. A row whose content reaches its bottom is not (where buttons and
 * caption are rows of their own), and its class is never taken for one. A few classes are kept,
 * for posts, ads and the rest, and saved for the next starts of the same Instagram version, where
 * they are checked again the same way.
 */
public final class LayoutSpacing {
    /** Where it records that it stopped working. */
    private static final Health.Feature FEATURE = Health.feature("Look", "Spacing");
    private static final String MAIN_FEED = "com.instagram.common.ui.widget.recyclerview.MainFeedRecyclerView";
    /** Instagram's room under a post's last row, and the height of its gap rows. */
    private static final float GAP_DP = 12f;
    /** A row of the feed this low or lower is a gap row. */
    private static final float GAP_ROW_MAX_DP = 16f;
    /** A row whose content comes this close to its bottom has more of its post below it. */
    private static final float NOT_LAST_EMPTY_DP = 4f;
    private static final float COMPACT = 0.6f;
    private static final float ROOMY = 1.5f;
    private static final String PREFS = "southstar21_look_layout";
    private static final String KEY_ROWS = "last_row_classes";
    /** What an earlier build kept, one class learned without checks. */
    private static final String KEY_OLD_ROWS = "last_rows";
    /** How far above a mounted view its feed row may be. */
    private static final int ROW_DEPTH = 6;
    /** How many classes of each kind are kept. */
    private static final int MAX_ROWS = 8;

    private LayoutSpacing() {
    }

    private static final int UNREAD = 0;
    private static final int OFF = 1;
    private static final int ON = 2;
    private static int state = UNREAD;
    private static float factor;
    /** What a post's last row gains (or, below 0, loses) at its bottom. */
    private static int delta;
    private static int gapRowMax;
    private static int notLastEmpty;
    private static Class<?> feedClass;
    private static Method rootComponent;
    private static Method drawables;
    private static int idText;
    private static int idButtons;
    private static int idHeader;
    /** The component classes of a post's last row. */
    private static final Set<Class<?>> LAST_ROWS = new HashSet<>();
    /** Classes seen with content down to their bottom: more of the post follows them. */
    private static final Set<Class<?>> NOT_LAST = new HashSet<>();
    /** What each resized row got on top of Litho's height, until it is measured again. Main thread. */
    private static final Map<View, Integer> APPLIED = new WeakHashMap<>();
    private static String version;
    private static ClassLoader loader;

    /**
     * Hook: the end of LithoView.onMeasure. Returns the height to measure the row at, or -1 to keep
     * what Litho measured. Rows that are not in the Home feed return after one parent check.
     */
    public static int height(View row, int heightSpec) {
        if (state == OFF) return -1;
        try {
            if (state == UNREAD) read(row);
            if (state != ON || !inFeed(row)) return -1;
            int h = row.getMeasuredHeight();
            int out = newHeight(row, h, heightSpec);
            if (out >= 0 && out != h) APPLIED.put(row, out - h);
            else APPLIED.remove(row);
            // A gap row tells which row is a post's last: the one above it, once both are laid out.
            if (h <= gapRowMax && out >= 0) row.post(() -> learnAbove(row));
            return out;
        } catch (Throwable t) {
            fail(t);
            return -1;
        }
    }

    private static int newHeight(View row, int h, int heightSpec) throws Exception {
        if (h <= 0 || View.MeasureSpec.getMode(heightSpec) == View.MeasureSpec.EXACTLY) return -1;
        ViewGroup.LayoutParams lp = row.getLayoutParams();
        if (lp != null && lp.height >= 0) return -1;
        if (h <= gapRowMax) return Math.max(1, Math.round(h * factor));
        if (!LAST_ROWS.isEmpty() && isLastRow(row)) return Math.max(1, h + delta);
        return -1;
    }

    /**
     * Hook: Litho asks for a row's measured height to see whether a new layout of it still fits
     * the view (then it mounts in place, else it lays the view out again). Returns the height Litho
     * measured, without what Spacing added, so a resized row is not laid out again for nothing.
     */
    public static int lithoHeight(View view) {
        int h = view.getMeasuredHeight();
        if (state != ON || !inFeed(view)) return h;
        Integer added = APPLIED.get(view);
        return added == null ? h : h - added;
    }

    /**
     * Hook: a Litho host mounted [child]. For the buttons or the caption of a Home feed post, its row
     * is checked once laid out; for a post's header, the row above it. Every other view returns
     * after an id check.
     */
    public static void onMount(View host, View child) {
        if (state != ON || child == null) return;
        try {
            int id = child.getId();
            if (id == View.NO_ID || (id != idButtons && id != idText && id != idHeader)) return;
            View row = host;
            for (int i = 0; i < ROW_DEPTH && row != null; i++) {
                if (inFeed(row)) {
                    View feedRow = row;
                    if (id == idHeader) feedRow.post(() -> learnAbove(feedRow));
                    else feedRow.post(() -> checkBottom(feedRow));
                    return;
                }
                ViewParent p = row.getParent();
                row = p instanceof View ? (View) p : null;
            }
        } catch (Throwable t) {
            fail(t);
        }
    }

    /**
     * After a gap row or a post's header row is laid out: the row right above it, when it holds a
     * post's buttons or caption, is the last row of its post, so its class is kept (unless its
     * content was seen down to its bottom).
     */
    private static void learnAbove(View below) {
        if (state != ON || !inFeed(below)) return;
        try {
            ViewGroup feed = (ViewGroup) below.getParent();
            View above = null;
            for (int i = 0; i < feed.getChildCount(); i++) {
                View c = feed.getChildAt(i);
                if (c != below && c.getClass() == below.getClass() && Math.abs(c.getBottom() - below.getTop()) <= 1) {
                    above = c;
                    break;
                }
            }
            if (above == null) return;
            // A gap row above a header: the gap row tells about the row above it.
            if (above.getHeight() - applied(above) <= gapRowMax || !holdsPost((ViewGroup) above)) return;
            Object component = component(above);
            if (component == null) return;
            Class<?> type = component.getClass();
            if (LAST_ROWS.contains(type) || NOT_LAST.contains(type) || LAST_ROWS.size() >= MAX_ROWS) return;
            LAST_ROWS.add(type);
            save(below.getContext());
            // It was measured before it could be told apart: once, it is measured again.
            above.requestLayout();
        } catch (Throwable t) {
            fail(t);
        }
    }

    /** Whether Litho mounted a post's buttons or caption right in [row]. */
    private static boolean holdsPost(ViewGroup row) {
        for (int i = 0; i < row.getChildCount(); i++) {
            int id = row.getChildAt(i).getId();
            if (id != View.NO_ID && (id == idButtons || id == idText)) return true;
        }
        return false;
    }

    /**
     * Once a post's buttons or caption are laid out: if what Litho mounted in [row] comes down to
     * its bottom, more of the post follows and the row's class is never taken for a last row.
     * Litho mounts only what is on screen, so this can only rule a class out.
     */
    private static void checkBottom(View row) {
        if (state != ON || !(row instanceof ViewGroup) || !inFeed(row)) return;
        try {
            int height = row.getHeight() - applied(row);
            if (height <= gapRowMax) return;
            int bottom = contentBottom((ViewGroup) row, height);
            Object component = component(row);
            if (component == null) return;
            Class<?> type = component.getClass();
            if (height - bottom > notLastEmpty || NOT_LAST.contains(type) || NOT_LAST.size() >= MAX_ROWS) return;
            NOT_LAST.add(type);
            boolean was = LAST_ROWS.remove(type);
            save(row.getContext());
            if (was) row.requestLayout();
        } catch (Throwable t) {
            fail(t);
        }
    }

    /** What Spacing added to [row]'s height when it was last measured. */
    private static int applied(View row) {
        Integer added = APPLIED.get(row);
        return added == null ? 0 : added;
    }

    /**
     * The lowest bottom of what Litho mounted in [row] (its views and the drawables it draws), with
     * a background over its whole [height] left out.
     */
    private static int contentBottom(ViewGroup row, int height) throws Exception {
        int bottom = 0;
        for (int i = 0; i < row.getChildCount(); i++) {
            View c = row.getChildAt(i);
            if (c.getVisibility() != View.GONE) bottom = Math.max(bottom, c.getBottom());
        }
        if (drawables == null) drawables = row.getClass().getMethod("getDrawables");
        Object list = drawables.invoke(row);
        if (list instanceof List) {
            for (Object d : (List<?>) list) {
                if (!(d instanceof Drawable)) continue;
                Rect b = ((Drawable) d).getBounds();
                if (b.top <= 0 && b.bottom >= height) continue;
                bottom = Math.max(bottom, b.bottom);
            }
        }
        return bottom;
    }

    private static boolean isLastRow(View row) throws Exception {
        Object component = component(row);
        return component != null && LAST_ROWS.contains(component.getClass());
    }

    private static boolean inFeed(View row) {
        ViewParent parent = row.getParent();
        if (parent == null) return false;
        if (parent.getClass() == feedClass) return true;
        if (feedClass != null || !MAIN_FEED.equals(parent.getClass().getName())) return false;
        feedClass = parent.getClass();
        return true;
    }

    /** The root component of a Litho row, whose class tells what the row is. */
    private static Object component(View row) throws Exception {
        if (rootComponent == null) rootComponent = row.getClass().getMethod("getRootComponent");
        return rootComponent.invoke(row);
    }

    private static void read(View view) {
        state = OFF;
        if (!LookEngine.supported() || !LookPatch.SETTINGS.isActive()) return;
        int density = LookSettings.DENSITY.get();
        if (density == LookSettings.DENSITY_COMPACT) factor = COMPACT;
        else if (density == LookSettings.DENSITY_ROOMY) factor = ROOMY;
        else return;
        Context context = view.getContext();
        float dp = context.getResources().getDisplayMetrics().density;
        gapRowMax = Math.round(GAP_ROW_MAX_DP * dp);
        notLastEmpty = Math.round(NOT_LAST_EMPTY_DP * dp);
        delta = Math.round(GAP_DP * dp * (factor - 1f));
        String pkg = context.getPackageName();
        idText = context.getResources().getIdentifier("row_feed_comment_textview_layout", "id", pkg);
        idButtons = context.getResources().getIdentifier("row_feed_view_group_buttons", "id", pkg);
        idHeader = context.getResources().getIdentifier("row_feed_profile_header", "id", pkg);
        loader = view.getClass().getClassLoader();
        load(context);
        state = ON;
    }

    /**
     * The classes learned by an earlier start of this Instagram version, saved as
     * "version|last,...|not,...". They are used at once and checked again like new ones.
     */
    private static void load(Context context) {
        try {
            PackageInfo info = context.getPackageManager().getPackageInfo(context.getPackageName(), 0);
            version = info.versionName + "/" + info.getLongVersionCode();
            String[] parts = prefs(context).getString(KEY_ROWS, "").split("\\|", -1);
            if (parts.length != 3 || !parts[0].equals(version)) return;
            addClasses(NOT_LAST, parts[2]);
            addClasses(LAST_ROWS, parts[1]);
            LAST_ROWS.removeAll(NOT_LAST);
        } catch (Throwable t) {
            // Learned again from the feed.
        }
    }

    private static void addClasses(Set<Class<?>> to, String names) {
        for (String name : names.split(",")) {
            if (name.isEmpty() || to.size() >= MAX_ROWS) continue;
            try {
                to.add(Class.forName(name, false, loader));
            } catch (Throwable ignored) {
                // Not in this build: learned again.
            }
        }
    }

    private static void save(Context context) {
        if (version == null) return;
        String value = version + "|" + names(LAST_ROWS) + "|" + names(NOT_LAST);
        prefs(context).edit().putString(KEY_ROWS, value).remove(KEY_OLD_ROWS).apply();
    }

    private static String names(Set<Class<?>> classes) {
        StringBuilder out = new StringBuilder();
        for (Class<?> c : classes) {
            if (out.length() > 0) out.append(',');
            out.append(c.getName());
        }
        return out.toString();
    }

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    private static void fail(Throwable t) {
        if (state == OFF) return;
        state = OFF;
        APPLIED.clear();
        Health.report(FEATURE, t);
    }
}
