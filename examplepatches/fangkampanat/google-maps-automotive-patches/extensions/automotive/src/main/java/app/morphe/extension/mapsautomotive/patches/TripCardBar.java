package app.morphe.extension.mapsautomotive.patches;

import android.app.Activity;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;

/**
 * The trip bar as a thin line in Maps' trip card, in the gap between the line with distance and arrival time and the row
 * of buttons: the start at the left (the right in a right-to-left language), the destination at the other end, in the
 * colors of {@link TripProgressBar}, without minutes.
 * <p>
 * Drawn in the overlay of the card's column: no view is added, Maps' own views keep their size and their touches. The
 * gap (120003.E: about 11 dp at every screen density seen) is measured on the card itself each time it is laid out. Less
 * than {@link #MIN_GAP_DP}, a card without the row of buttons or a Maps without its id: the caller shows the bar at the
 * edge of the map instead.
 * <p>
 * Main thread only, except what the problem report reads: {@link #placed}, {@link #drawFailed} and {@link #gapDp}.
 */
final class TripCardBar extends Drawable {
    private static final String TAG = "MorpheTripBar";
    /** Maps' ids: the row of buttons, its close button (the highest thing drawn in the row), the whole card. */
    private static final String ROW = "guided_navigation_action_bar", CLOSE = "status_panel_close_button", CARD = "status_card_view";
    /** Where {@link #show} left the line. */
    static final String SHOWN = "shown", NO_CARD = "no_card", NO_ROOM = "no_room", NO_ID = "no_id";
    private static final int DOT_EDGE = 0xFF80868B;
    private static final float LINE_DP = 5, DOT_DP = 10, MIN_GAP_DP = 7, MIN_LENGTH_DP = 100;

    /** Maps' ids, -1 before the lookup, 0 when Maps has no such id. */
    private static int rowId = -1, closeId, cardId;
    /** Weak: the card's column holds the line, and the line knows the card. */
    private static volatile WeakReference<TripCardBar> current = new WeakReference<>(null);
    /** The gap as last measured, {@link #NO_GAP} when there was nothing to measure; below 0 when the text reaches the buttons. */
    static final int NO_GAP = Integer.MIN_VALUE;
    static volatile int gapDp = NO_GAP;
    private static volatile boolean drawFailedLogged;

    private final WeakReference<ViewGroup> column;
    private final WeakReference<View> row;
    private final float dp;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path clip = new Path();
    private final Rect rect = new Rect();
    private final View.OnLayoutChangeListener laidOut = (v, l, t, r, b, ol, ot, or, ob) -> place();
    /** The line's ends and its middle in the column; no line without room. */
    private volatile int from, to;
    private int middle;
    private boolean rtl;

    private TripCardBar(ViewGroup column, View row) {
        this.column = new WeakReference<>(column);
        this.row = new WeakReference<>(row);
        dp = column.getResources().getDisplayMetrics().density;
    }

    /** Puts the line in the card on [activity]'s screen, or refreshes it; says whether it is there now and why not. */
    static String show(Activity activity) {
        View decor = activity.getWindow().peekDecorView();
        if (decor == null) return NO_CARD;
        if (rowId < 0) {
            closeId = MapLayer.id(activity, CLOSE);
            cardId = MapLayer.id(activity, CARD);
            rowId = MapLayer.id(activity, ROW);
        }
        if (rowId == 0) return NO_ID;
        TripCardBar bar = current.get();
        View row = bar == null ? null : bar.row.get();
        if (row == null || !row.isShown() || row.getRootView() != decor) row = decor.findViewById(rowId);
        if (row == null || !row.isShown()) {
            // The line stays with a card that is only covered, and comes back with it.
            if (cardId != 0) {
                View card = decor.findViewById(cardId);
                if (card == null || !card.isShown() || card.getHeight() == 0) return NO_CARD;
            }
            remove();
            gapDp = NO_GAP;
            return NO_ROOM;
        }
        ViewGroup column = column(row);
        if (column == null) {
            remove();
            gapDp = NO_GAP;
            return NO_ROOM;
        }
        if (bar == null || bar.column.get() != column || bar.row.get() != row) {
            remove();
            bar = new TripCardBar(column, row);
            current = new WeakReference<>(bar);
            column.getOverlay().add(bar);
            column.addOnLayoutChangeListener(bar.laidOut);
        }
        bar.place();
        return bar.to > bar.from ? SHOWN : NO_ROOM;
    }

    /** Takes the line out of the card; whether there was one. */
    static boolean remove() {
        TripCardBar bar = current.get();
        if (bar == null) return false;
        current = new WeakReference<>(null);
        ViewGroup column = bar.column.get();
        if (column == null) return false;
        column.removeOnLayoutChangeListener(bar.laidOut);
        column.getOverlay().remove(bar);
        return true;
    }

    /** The vertical column that holds the row of buttons below the card's text, null when Maps' card has none. */
    private static ViewGroup column(View row) {
        View child = row;
        for (int depth = 0; depth < 8 && child.getId() != cardId && child.getParent() instanceof ViewGroup; depth++) {
            ViewGroup parent = (ViewGroup) child.getParent();
            if (parent instanceof LinearLayout && ((LinearLayout) parent).getOrientation() == LinearLayout.VERTICAL
                    && parent.indexOfChild(child) > 0) return parent;
            child = parent;
        }
        return null;
    }

    /** Measures the gap and puts the line in its middle; no line without room. */
    private void place() {
        try {
            ViewGroup column = this.column.get();
            View row = this.row.get();
            from = to = 0;
            gapDp = NO_GAP;
            if (column != null && row != null && visibleIn(column, row)) measure(column, row);
            float around = DOT_DP / 2 * dp + 1;
            setBounds((int) (from - around), (int) (middle - around), (int) (to + around) + 1, (int) (middle + around) + 1);
            invalidateSelf();
        } catch (Throwable t) {
            from = to = 0;
            invalidateSelf();
            ReportLog.w(TAG, "trip card not measured: " + t);
        }
    }

    private void measure(ViewGroup column, View row) {
        View close = closeId == 0 ? null : row.findViewById(closeId);
        int below = top(column, close != null && visibleIn(row, close) ? close : row);
        int[] text = {Integer.MAX_VALUE, Integer.MIN_VALUE, 0};
        for (int i = 0; i < column.getChildCount(); i++) {
            View child = column.getChildAt(i);
            if (holds(child, row)) break;
            text(column, child, text);
        }
        if (text[2] == 0) return;
        int gap = below - text[2];
        gapDp = Math.round(gap / dp);
        rtl = column.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        // As far from both edges as the text is from its own.
        int inset = Math.max(0, rtl ? column.getWidth() - text[1] : text[0]);
        if (gap < MIN_GAP_DP * dp || column.getWidth() - 2 * inset < MIN_LENGTH_DP * dp) return;
        from = inset;
        to = column.getWidth() - inset;
        middle = text[2] + gap / 2;
    }

    /** The left, right and bottom edges of the texts shown in [view], in [column]. */
    private void text(ViewGroup column, View view, int[] edges) {
        if (view.getVisibility() != View.VISIBLE || view.getHeight() == 0) return;
        if (view instanceof TextView) {
            if (((TextView) view).length() == 0) return;
            int bottom = top(column, view) + view.getHeight();
            edges[0] = Math.min(edges[0], rect.left + view.getPaddingLeft());
            edges[1] = Math.max(edges[1], rect.left + view.getWidth() - view.getPaddingRight());
            edges[2] = Math.max(edges[2], bottom);
        } else if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) text(column, group.getChildAt(i), edges);
        }
    }

    /** [view]'s top in [column]; {@link #rect} holds its place after it. */
    private int top(ViewGroup column, View view) {
        rect.set(0, 0, view.getWidth(), view.getHeight());
        column.offsetDescendantRectToMyCoords(view, rect);
        return rect.top;
    }

    /** Whether [view] has a size and nothing from it up to [parent] is hidden; a covered [parent] does not count. */
    private static boolean visibleIn(View parent, View view) {
        if (view.getHeight() == 0) return false;
        for (Object v = view; v instanceof View && v != parent; v = ((View) v).getParent()) {
            if (((View) v).getVisibility() != View.VISIBLE) return false;
        }
        return true;
    }

    private static boolean holds(View parent, View view) {
        for (Object v = view; v instanceof View; v = ((View) v).getParent()) if (v == parent) return true;
        return false;
    }

    @Override
    public void draw(Canvas canvas) {
        try {
            TripProgressBar.Snapshot s = TripProgressBar.latest();
            int length = to - from;
            // A card that gets room again while the bar is at the edge: the next update moves it here.
            if (s == null || length <= 0 || TripProgressBar.edgeShows()) return;
            int[] color = new int[length];
            s.fill(color, null);
            float half = LINE_DP / 2 * dp;
            clip.rewind();
            clip.addRoundRect(from, middle - half, to, middle + half, half, half, Path.Direction.CW);
            canvas.save();
            canvas.clipPath(clip);
            // Cell 0 is the destination. Cells of one color are drawn together.
            for (int i = 0; i < length; ) {
                int end = i + 1;
                while (end < length && color[end] == color[i]) end++;
                paint.setColor(color[i]);
                if (rtl) canvas.drawRect(from + i, middle - half, from + end, middle + half, paint);
                else canvas.drawRect(to - end, middle - half, to - i, middle + half, paint);
                i = end;
            }
            canvas.restore();
            float car = (float) (length * s.driven()), x = rtl ? to - car : from + car;
            // A thin grey edge: by day the card is white like the dot's ring.
            paint.setColor(DOT_EDGE);
            canvas.drawCircle(x, middle, DOT_DP / 2 * dp, paint);
            paint.setColor(Color.WHITE);
            canvas.drawCircle(x, middle, DOT_DP / 2 * dp - 0.75f * dp, paint);
            paint.setColor(TripProgressBar.BLUE);
            canvas.drawCircle(x, middle, DOT_DP / 2 * dp - 2 * dp, paint);
            TripProgressBar.logRoute(s, color, "in the trip card");
        } catch (Throwable t) {
            if (!drawFailedLogged) {
                drawFailedLogged = true;
                ReportLog.w(TAG, "draw in the trip card failed: " + t);
            }
        }
    }

    /** Whether the line has its place in a card on Maps' screen, also while another page covers the card. */
    static boolean placed() {
        TripCardBar bar = current.get();
        View row = bar == null ? null : bar.row.get();
        return row != null && bar.to > bar.from && row.isAttachedToWindow();
    }

    static boolean drawFailed() {
        return drawFailedLogged;
    }

    @Override
    public void setAlpha(int alpha) {
    }

    @Override
    public void setColorFilter(ColorFilter filter) {
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
