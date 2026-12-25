package e.e.a;

import android.graphics.Canvas;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.InsetDrawable;
import android.view.View;
import android.os.Build;
import android.widget.LinearLayout;

// Keep the shared face (including its stroke, contrast and restoration tags).
// Sample the list through the same renderer as the playback control band.
final class SelectionSurface263 extends InsetDrawable {
    private final View row;
    private final RectF bounds = new RectF();
    private static final int HEADER = 0x7e026341;
    private static final int FOOTER = 0x7e026342;

    private SelectionSurface263(View row, Drawable face) {
        super(face, 0);
        this.row = row;
    }

    static Drawable wrap(View row, Drawable face) {
        if ("selection-header".equals(row.getTag()) || row instanceof SelectionFooter288)
            return new SelectionSurface263(row, face);
        return face;
    }

    @Override public void draw(Canvas canvas) {
        bounds.set(getBounds());
        PageGlass257.band(row, canvas, bounds, 0f, getAlpha());
        super.draw(canvas);
    }

    static void bind(View listHost, View header, View footer) {
        View list = listHost.findViewById(0x7f0800e5);
        if (list == null || !(listHost.getParent() instanceof LinearLayout)
                || listHost.getParent() != header.getParent()) return;
        if (Build.VERSION.SDK_INT < 21) return;
        header.setTag(HEADER, list);
        list.setTag(HEADER, header);
        list.setTag(FOOTER, footer);
    }

    // Only overlap the list when the shared inset owner has selected it.
    // The same owner restores padding when leaving selection or changing tabs.
    private static final int OFFSET = 0x7e026343;
    private static final int DEPTH = 0x7e026344;

    private static void margin(View bar, boolean bottom, int height) {
        if (!(bar.getLayoutParams() instanceof LinearLayout.LayoutParams)) return;
        LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams)bar.getLayoutParams();
        Integer prev = (Integer)bar.getTag(OFFSET);
        if (prev == null && height == 0) return;
        if (prev == null) {
            prev = bottom ? lp.topMargin : lp.bottomMargin;
            bar.setTag(OFFSET, prev);
            bar.setTag(DEPTH, bar.getTranslationZ());
            bar.setTranslationZ(bar.getTranslationZ() + 1f);
        }
        int target = prev - height;
        if ((bottom ? lp.topMargin : lp.bottomMargin) != target) {
            if (bottom) lp.topMargin = target;
            else lp.bottomMargin = target;
            bar.setLayoutParams(lp);
        }
        if (height == 0) {
            bar.setTranslationZ((Float)bar.getTag(DEPTH));
            bar.setTag(OFFSET, null);
            bar.setTag(DEPTH, null);
        }
    }

    static int reserve(View list, boolean bottom) {
        if (list == null) return 0;
        View header = (View)list.getTag(HEADER);
        View footer = (View)list.getTag(FOOTER);
        if (header == null || footer == null) return 0;
        View bar = header;
        if (bottom) {
            if (!(footer.getParent() instanceof View)) return 0;
            bar = (View)footer.getParent();
            if (bar.getParent() != header.getParent()) return 0;
        }
        if (!(bar.getLayoutParams() instanceof LinearLayout.LayoutParams)) return 0;
        View face = bottom ? footer : header;
        int height = bar.getHeight();
        if (!header.isShown() || !face.isShown() || !(face.getBackground() instanceof SelectionSurface263)
                || height * 3 >= list.getHeight()) height = 0;
        margin(bar, bottom, height);
        return height;
    }

    static void restore(View list) {
        if (list == null) return;
        View header = (View)list.getTag(HEADER);
        View footer = (View)list.getTag(FOOTER);
        if (header != null) margin(header, false, 0);
        if (footer != null && footer.getParent() instanceof View)
            margin((View)footer.getParent(), true, 0);
    }

    static void clear(View header) {
        View list = (View)header.getTag(HEADER);
        if (list == null || list.getTag(HEADER) != header) return;
        restore(list);
        header.setTag(HEADER, null);
        list.setTag(HEADER, null);
        list.setTag(FOOTER, null);
    }
}
