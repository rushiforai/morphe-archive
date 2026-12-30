package app.template.extension.hevalcontrols.ui;

import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.LinearLayout;

/**
 * A group of rows drawn as separate tiles with a small gap: the group's outer corners are large, the
 * corners between its rows small. The rows get their background here, so a row only sets its padding.
 */
final class Segments extends LinearLayout {
    private static final int OUTER_DP = 22, INNER_DP = 5, GAP_DP = 2;
    private final Views views;

    Segments(Views views) {
        super(views.context);
        this.views = views;
        setOrientation(VERTICAL);
    }

    @Override
    public void onViewAdded(View child) {
        super.onViewAdded(child);
        int last = getChildCount() - 1;
        if (last > 0) {
            LayoutParams params = (LayoutParams) child.getLayoutParams();
            params.topMargin = views.dp(GAP_DP);
            child.setLayoutParams(params);
            shape(last - 1);
        }
        shape(last);
    }

    /** A colour in the shape of {@code row}'s tile, to lay over it. */
    static GradientDrawable wash(Views views, View row, int color) {
        android.view.ViewParent parent = row.getParent();
        if (!(parent instanceof Segments)) return views.corners(color, INNER_DP, INNER_DP);
        Segments group = (Segments) parent;
        int index = group.indexOfChild(row);
        return views.corners(color, index == 0 ? OUTER_DP : INNER_DP, index == group.getChildCount() - 1 ? OUTER_DP : INNER_DP);
    }

    private void shape(int index) {
        View row = getChildAt(index);
        // A new background must not replace the row's own padding.
        int start = row.getPaddingStart(), top = row.getPaddingTop(), end = row.getPaddingEnd(), bottom = row.getPaddingBottom();
        row.setBackground(views.tile(index == 0 ? OUTER_DP : INNER_DP, index == getChildCount() - 1 ? OUTER_DP : INNER_DP));
        row.setPaddingRelative(start, top, end, bottom);
    }
}
