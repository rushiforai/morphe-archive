package app.voidhack.extension.applemusic.menus;

import android.view.View;
import android.view.ViewGroup;

import java.util.List;

public final class BottomBarWidth implements View.OnLayoutChangeListener {
    private final View bar;
    private final int stockLayoutWidth;
    private int originalCount;
    private int visibleCount;

    private BottomBarWidth(View bar) {
        this.bar = bar;
        this.stockLayoutWidth = bar.getLayoutParams().width;
    }

    public static void update(View bar, List<?> original, List<?> visible, Integer limit) {
        fitVisibleTabs(bar, Math.min(limit, original.size()), Math.min(limit, visible.size()));
    }

    public static void fitVisibleTabs(View bar, int originalCount, int visibleCount) {
        if (bar == null || !(bar.getParent() instanceof View parent)
                || !(bar.getLayoutParams() instanceof ViewGroup.MarginLayoutParams)
                || bar.getId() == View.NO_ID) return;

        Object tag = bar.getTag(bar.getId());
        if (tag != null && !(tag instanceof BottomBarWidth)) return;
        BottomBarWidth resize = (BottomBarWidth) tag;
        if (visibleCount <= 0 || visibleCount >= originalCount) {
            if (resize != null) {
                parent.removeOnLayoutChangeListener(resize);
                bar.setTag(bar.getId(), null);
                resize.setWidth(resize.stockLayoutWidth);
            }
            return;
        }

        if (resize == null) {
            resize = new BottomBarWidth(bar);
            bar.setTag(bar.getId(), resize);
            parent.addOnLayoutChangeListener(resize);
        }
        resize.originalCount = originalCount;
        resize.visibleCount = visibleCount;
        resize.fit(parent);
    }

    @Override
    public void onLayoutChange(View parent, int left, int top, int right, int bottom,
                               int oldLeft, int oldTop, int oldRight, int oldBottom) {
        fit(parent);
    }

    private void fit(View parent) {
        ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) bar.getLayoutParams();
        int stockWidth = parent.getWidth() - parent.getPaddingLeft() - parent.getPaddingRight()
                - params.getMarginStart() - params.getMarginEnd();
        int padding = bar.getPaddingLeft() + bar.getPaddingRight();
        if (stockWidth <= padding) return;

        // Keep the pill's padding and divide only the menu's space among the original tabs.
        int menuWidth = Math.round((stockWidth - padding) * ((float) visibleCount / originalCount));
        setWidth(padding + menuWidth);
    }

    private void setWidth(int width) {
        ViewGroup.LayoutParams params = bar.getLayoutParams();
        if (params.width != width) {
            params.width = width;
            bar.setLayoutParams(params);
        }
    }
}
