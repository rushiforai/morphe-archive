package app.mapsvoice.extension.livecard.nowplaying;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;

/**
 * A row of three buttons on the columns of Google's own media card in Maps: three evenly spaced columns, the middle
 * one in the middle of the card, the outer ones mirror images of each other. The first column is the play button:
 * as wide ({@link #ANCHOR}) as makes the space from it to the previous icon the same as from the next icon to the
 * card's edge (a third of the card, less a little). The play / previous / next row and the like / shuffle / repeat
 * row above it use the same columns, so each button sits straight under the one above it.
 */
final class Columns extends ViewGroup {
    /** A width for {@link #addColumn}: the play button's (the first column's) width, set by the row's width. */
    static final int ANCHOR = -1;
    /** The space between the row's edges and the card's (the card's padding at the sides). */
    private final int edge;
    /** The play button's least width. */
    private final int minAnchor;

    Columns(Context context, int edge, int minAnchor) {
        super(context);
        this.edge = edge;
        this.minAnchor = minAnchor;
        setClipChildren(false);
        setClipToPadding(false);
    }

    /**
     * The play button's width in a row [w] wide. Columns at playW / 2, w / 2 and w - playW / 2 are evenly spaced; the
     * space from the play button to the previous icon (w / 2 - playW - icon / 2) equals the space from the next icon to
     * the card's edge (playW / 2 - icon / 2 + edge) when playW = (w - 2 edge) / 3.
     */
    private int anchorWidth(int w) {
        return Math.max(minAnchor, Math.round((w - 2f * edge) / 3f));
    }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        int w = MeasureSpec.getSize(widthSpec);
        int anchor = anchorWidth(w);
        int h = 0;
        for (int i = 0; i < getChildCount(); i++) {
            View c = getChildAt(i);
            if (c.getVisibility() == GONE) continue;
            LayoutParams lp = c.getLayoutParams();
            int cw = lp.width == ANCHOR ? anchor : lp.width;
            c.measure(MeasureSpec.makeMeasureSpec(cw, MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(lp.height, MeasureSpec.EXACTLY));
            h = Math.max(h, c.getMeasuredHeight());
        }
        if (MeasureSpec.getMode(heightSpec) == MeasureSpec.EXACTLY) h = MeasureSpec.getSize(heightSpec);
        setMeasuredDimension(w, h);
    }

    @Override
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        int w = r - l, h = b - t;
        float first = anchorWidth(w) / 2f;
        float[] centres = {first, w / 2f, w - first};
        for (int i = 0; i < getChildCount() && i < 3; i++) {
            View c = getChildAt(i);
            if (c.getVisibility() == GONE) continue;
            int cw = c.getMeasuredWidth(), ch = c.getMeasuredHeight();
            int left = Math.round(centres[i] - cw / 2f), top = (h - ch) / 2;
            c.layout(left, top, left + cw, top + ch);
        }
    }

    /** Adds [v] as the next column, [w] ({@link #ANCHOR}: the play button's width) x [h] px. */
    void addColumn(View v, int w, int h) {
        addView(v, new LayoutParams(w, h));
    }
}
