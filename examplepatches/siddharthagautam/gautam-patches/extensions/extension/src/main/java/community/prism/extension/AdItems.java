package community.prism.extension;

import android.view.View;
import android.view.ViewGroup.MarginLayoutParams;
import java.util.WeakHashMap;

/** Runs on the UI thread after each adapter sets its own badge visibility. */
public final class AdItems {
    private AdItems() {}

    // Keep adapter positions intact. Recycled views can switch from an ad to a free item.
    private static final WeakHashMap<View, int[]> sizes = new WeakHashMap<>();

    public static void bind(View badge) {
        if (badge.getId() != 0x7f080047 || !(badge.getParent() instanceof View)) return;
        View wrapper = (View) badge.getParent();
        if (wrapper.getId() != 0x7f0802d2 || !(wrapper.getParent() instanceof View)) return;
        View tile = (View) wrapper.getParent();
        if (!(tile.getLayoutParams() instanceof MarginLayoutParams)) return;
        MarginLayoutParams p = (MarginLayoutParams) tile.getLayoutParams();
        if (badge.getVisibility() == View.VISIBLE) {
            if (sizes.containsKey(tile)) return;
            sizes.put(tile, new int[]{p.width, p.height, p.getMarginEnd(), tile.getVisibility()});
            p.width = p.height = 0;
            p.setMarginEnd(0);
            tile.setVisibility(View.GONE);
        } else {
            int[] saved = sizes.remove(tile);
            if (saved == null) return;
            p.width = saved[0];
            p.height = saved[1];
            p.setMarginEnd(saved[2]);
            tile.setVisibility(saved[3]);
        }
        tile.requestLayout();
    }
}
