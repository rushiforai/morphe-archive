package app.southstar21.extension.shared.bar;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.View;
import android.widget.FrameLayout;

/**
 * A host for {@link FloatingBar#attach} that is as high as the bar, for a layout that asks a view how high it
 * wants to be, such as Compose's {@code AndroidView}. The glass that swells past the bar doesn't count: it is
 * drawn over the host's edge, so what holds the host mustn't clip it. Its height is right before there is a bar in it.
 */
@SuppressLint("ViewConstructor")
public final class BarHost extends FrameLayout {
    public BarHost(Context context) {
        super(context);
        setClipChildren(false);
        setClipToPadding(false);
    }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        super.onMeasure(widthSpec, heightSpec);
        if (MeasureSpec.getMode(heightSpec) == MeasureSpec.EXACTLY) return;
        int height = 0;
        for (int i = 0; i < getChildCount(); i++) {
            View child = getChildAt(i);
            if (child instanceof BarView) height = child.getLayoutParams().height;
        }
        if (height == 0) height = FloatingBar.height(getContext());
        setMeasuredDimension(getMeasuredWidth(), resolveSize(height, heightSpec));
    }
}
