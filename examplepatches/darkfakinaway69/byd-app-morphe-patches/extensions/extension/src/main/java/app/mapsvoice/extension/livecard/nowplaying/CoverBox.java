package app.mapsvoice.extension.livecard.nowplaying;

import android.content.Context;
import android.view.View;
import android.widget.FrameLayout;

/** Lays out its one child as a square in its middle at the top: as big as its width and height allow. */
final class CoverBox extends FrameLayout {
    CoverBox(Context context) {
        super(context);
    }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        int w = MeasureSpec.getSize(widthSpec);
        int h = MeasureSpec.getMode(heightSpec) == MeasureSpec.UNSPECIFIED ? 0 : MeasureSpec.getSize(heightSpec);
        setMeasuredDimension(w, h);
        int side = Math.max(0, Math.min(w, h));
        for (int i = 0; i < getChildCount(); i++) {
            getChildAt(i).measure(MeasureSpec.makeMeasureSpec(side, MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(side, MeasureSpec.EXACTLY));
        }
    }

    @Override
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        for (int i = 0; i < getChildCount(); i++) {
            View c = getChildAt(i);
            int left = Math.max(0, (r - l - c.getMeasuredWidth()) / 2);
            c.layout(left, 0, left + c.getMeasuredWidth(), c.getMeasuredHeight());
        }
    }
}
