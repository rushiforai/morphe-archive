package app.morphe.extension.syncforreddit.ui.comments;

import android.content.Context;
import android.view.Display;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.WindowManager;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.shared.Logger;

/**
 * How wide the column a comment is drawn in really is.
 *
 * <p>Sync works out how wide a comment's text may be from the width of the <b>screen</b>, less
 * the row's own paddings, and everything sized from that figure follows it: a picture drawn
 * where it sits, a website preview card, Reddit's own giphy pictures. That is right while the
 * comments have the whole screen to themselves. In a tablet's dual pane mode they have only the
 * right-hand pane, so all of it was built for a column about twice as wide as the one it was put
 * in, and cut off on the right. A thread opened on its own on a tablet is the same mistake by
 * another road: Sync centres it by padding the list a sixth of the screen on each side, and
 * never takes that padding off either.
 *
 * <p>The room is the width of the list the row is in, less the list's own padding. A row is
 * built and filled before it is added to that list, so it cannot be found by walking up from the
 * row at that moment; instead each row is noted against the list it was built for, as it is
 * built, since that is the one moment the list is handed over.
 *
 * <p>Where nothing is known, the screen's width is answered, which is exactly what Sync asked.
 */
public final class CommentColumn {
    /** Each row built, and the list it was built for. Weak both ways, since rows come and go. */
    private static final Map<View, WeakReference<ViewGroup>> builtFor = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /** The list a row is being built for, between its being asked for and its being made. */
    @Nullable
    private static WeakReference<ViewGroup> building;

    /** The room last answered, so that a change is logged once rather than for every row. */
    private static int lastSaid;

    private CommentColumn() {}

    /**
     * Called just before a row is inflated, with the list it is being inflated for. The
     * register holding the list is reused for the row a moment later, so the list is held here
     * until {@link #built} is handed the row.
     */
    public static void building(@Nullable ViewGroup parent) {
        building = parent == null ? null : new WeakReference<>(parent);
    }

    /** Called with the row just inflated, which notes it against the list it was built for. */
    public static void built(@Nullable View row) {
        WeakReference<ViewGroup> parent = building;
        building = null;
        if (row == null || parent == null || parent.get() == null) {
            return;
        }
        builtFor.put(row, parent);
    }

    /**
     * Stands in for Sync's own question, how wide the screen is, wherever it is asked as the
     * width a piece of text may be drawn at.
     *
     * @param view The text being drawn, or what holds it.
     * @return The width of the column it is in, or the screen's where that is not known or is
     *         no narrower.
     */
    public static int wide(@Nullable View view) {
        int screen = screenWidth(view);
        try {
            ViewGroup column = columnOf(view);
            if (column == null) {
                return screen;
            }
            int wide = column.getWidth() > 0 ? column.getWidth() : column.getMeasuredWidth();
            // The list's own padding is room the rows never have: Sync pads the comments a
            // sixth of the screen on each side when a thread has a tablet's screen to itself.
            final int room = wide - column.getPaddingLeft() - column.getPaddingRight();
            if (room <= 0 || (screen > 0 && room >= screen)) {
                return screen;
            }
            if (room != lastSaid) {
                lastSaid = room;
                Logger.printInfo(() -> "comment column: drawing text " + room
                        + " wide, where Sync would have used the screen's " + screen);
            }
            return room;
        } catch (Throwable ex) {
            Logger.printInfo(() -> "comment column: could not tell how wide the column is: " + ex);
            return screen;
        }
    }

    /** The list the view is in, or was built for, or null. */
    @Nullable
    private static ViewGroup columnOf(@Nullable View view) {
        View at = view;
        while (at != null) {
            WeakReference<ViewGroup> noted = builtFor.get(at);
            if (noted != null && noted.get() != null) {
                return noted.get();
            }
            ViewParent parent = at.getParent();
            if (parent instanceof ViewGroup && isList(parent)) {
                return (ViewGroup) parent;
            }
            at = parent instanceof View ? (View) parent : null;
        }
        return null;
    }

    /** Whether this is a list a row sits in, found by name since the library's is not stubbed. */
    private static boolean isList(Object view) {
        for (Class<?> type = view.getClass(); type != null; type = type.getSuperclass()) {
            if ("androidx.recyclerview.widget.RecyclerView".equals(type.getName())) {
                return true;
            }
        }
        return false;
    }

    /** What Sync itself asks: the width of the default display. */
    @SuppressWarnings("deprecation")
    private static int screenWidth(@Nullable View view) {
        try {
            Context context = view != null ? view.getContext()
                    : app.morphe.extension.shared.Utils.getContext();
            WindowManager windows = (WindowManager) context.getApplicationContext()
                    .getSystemService(Context.WINDOW_SERVICE);
            Display display = windows.getDefaultDisplay();
            return display.getWidth();
        } catch (Throwable ex) {
            return app.morphe.extension.shared.Utils.getContext().getResources()
                    .getDisplayMetrics().widthPixels;
        }
    }
}
