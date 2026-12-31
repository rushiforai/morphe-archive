package io.github.sabopura.violatv.appearance;

import android.content.res.Configuration;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.StateListDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;

/** A tab keeps its own ripple, icon, badge, label, hit area and selected state. */
final class TabIndicator extends LayerDrawable {
    private static final String[] TABS = {"viewer_bottom_nav_home", "viewer_bottom_nav_explore",
            "viewer_bottom_nav_activity", "viewer_bottom_nav_profile"};
    private final Rect bounds = new Rect();

    private TabIndicator(Drawable original, float density, boolean dark) {
        super(new Drawable[]{original == null ? new ColorDrawable(0) : original, new StateListDrawable()});
        ((StateListDrawable) getDrawable(1)).addState(new int[]{android.R.attr.state_selected},
                PlayerStyle.face(dark ? Nocturne.TAB : Nocturne.DAY_TAB,
                        dark ? Nocturne.TAB_EDGE : Nocturne.DAY_TAB_EDGE, 15 * density, density));
        setLayerGravity(1, Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        setLayerSize(1, Math.round(54 * density), Math.round(30 * density));
    }

    static void style(ViewGroup bar) {
        for (String name : TABS) {
            View tab = PlayerStyle.find(bar, name);
            if (!(tab instanceof ViewGroup)) continue;
            View icon = PlayerStyle.find(tab, "navigation_bar_item_icon_view");
            if (icon == null || icon.getHeight() == 0) continue;
            TabIndicator indicator = attach(tab);
            // Material centers the icon vertically when labels are hidden.
            Rect rect = indicator.bounds;
            icon.getDrawingRect(rect);
            ((ViewGroup) tab).offsetDescendantRectToMyCoords(icon, rect);
            int top = Math.max(0, rect.centerY() - indicator.getLayerHeight(1) / 2);
            if (top != indicator.getLayerInsetTop(1)) {
                indicator.setLayerInsetTop(1, top);
                indicator.setBounds(0, 0, 0, 0);
                indicator.setBounds(0, 0, tab.getWidth(), tab.getHeight());
            }
        }
    }

    private static TabIndicator attach(View tab) {
        Drawable previous = tab.getBackground();
        if (previous instanceof TabIndicator) return (TabIndicator) previous;
        boolean dark = (tab.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                != Configuration.UI_MODE_NIGHT_NO;
        TabIndicator indicator = new TabIndicator(previous, tab.getResources().getDisplayMetrics().density, dark);
        tab.setBackground(indicator);
        // View releases the old background callback when it installs the layer.
        if (previous != null) previous.setCallback(indicator);
        return indicator;
    }
}
