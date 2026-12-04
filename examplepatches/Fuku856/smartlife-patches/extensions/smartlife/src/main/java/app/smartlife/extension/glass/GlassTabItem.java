package app.smartlife.extension.glass;

import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

/**
 * Enlarges the icon of a SmartLife tab view (TabItemView, layout thing_tab_item_mixed: a 32dp
 * icon with the label placed 32dp below its top and a red dot beside it) to suit the taller
 * glass capsule. The label is moved down with the icon, and the red dot keeps its place
 * relative to the icon. With the "Show tab labels" setting off, the label is hidden and the
 * icon centered. Views that do not look like that are left alone.
 */
final class GlassTabItem {
    private static final float ICON_DP = 42f;
    /** The icon artwork has transparent space below it, so the label can sit a little higher. */
    private static final float LABEL_OVERLAP_DP = 4f;

    private GlassTabItem() {}

    static void enlarge(View item, float density) {
        try {
            View icon = find(item, "icon");
            View title = find(item, "title");
            if (icon == null || title == null) return;
            ViewGroup.LayoutParams iconParams = icon.getLayoutParams();
            if (!(title.getLayoutParams() instanceof ViewGroup.MarginLayoutParams)
                    || iconParams.width <= 0 || iconParams.height <= 0) return;
            int size = Math.round(ICON_DP * density);
            if (iconParams.width >= size) return;
            float scale = size / (float) iconParams.width;

            iconParams.width = size;
            iconParams.height = size;
            if (!LiquidGlass.labels() && iconParams instanceof FrameLayout.LayoutParams) {
                // Icons only: drop the label and center the icon in the tab.
                ((FrameLayout.LayoutParams) iconParams).gravity = Gravity.CENTER;
                title.setVisibility(View.GONE);
            }
            icon.setLayoutParams(iconParams);

            ViewGroup.MarginLayoutParams titleParams = (ViewGroup.MarginLayoutParams) title.getLayoutParams();
            titleParams.topMargin = size - Math.round(LABEL_OVERLAP_DP * density);
            title.setLayoutParams(titleParams);

            View point = find(item, "red_point");
            if (point != null && point.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams pointParams = (ViewGroup.MarginLayoutParams) point.getLayoutParams();
                pointParams.leftMargin = Math.round(pointParams.leftMargin * scale);
                pointParams.topMargin = Math.round(pointParams.topMargin * scale);
                point.setLayoutParams(pointParams);
            }
        } catch (Throwable ignored) {
            // Keep the app's own tab view.
        }
    }

    private static View find(View root, String name) {
        int id = root.getResources().getIdentifier(name, "id", root.getContext().getPackageName());
        return id == 0 ? null : root.findViewById(id);
    }
}
