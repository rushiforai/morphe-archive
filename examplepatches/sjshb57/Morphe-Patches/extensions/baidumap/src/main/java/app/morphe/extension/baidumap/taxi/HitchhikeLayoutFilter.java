package app.morphe.extension.baidumap.taxi;

import android.content.res.Resources;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.RelativeLayout;

public final class HitchhikeLayoutFilter {
    private static final String PACKAGE = "map.android.baidu.hitchhike";

    private HitchhikeLayoutFilter() {}

    public static View inflate(LayoutInflater inflater, int layout, ViewGroup parent, boolean attachToRoot) {
        View root = inflater.inflate(layout, parent, attachToRoot);
        if (root == null || attachToRoot) return root;

        Resources resources = root.getResources();
        try {
            if (!(PACKAGE + ":layout/sfc_com_result_mid_card_layout").equals(resources.getResourceName(layout))) return root;
        } catch (Resources.NotFoundException ignored) {
            return root;
        }

        int id = resources.getIdentifier("securityCenterImg", "id", PACKAGE);
        if (id == 0) return root;
        View icon = root.findViewById(id);
        if (!(icon instanceof ImageView) || !(icon.getParent() instanceof RelativeLayout container)) return root;
        if (!(icon.getLayoutParams() instanceof RelativeLayout.LayoutParams params)) return root;

        int index = container.indexOfChild(icon);
        if (index < 0) return root;
        FrameLayout wrapper = new FrameLayout(icon.getContext());
        wrapper.setVisibility(View.GONE);
        container.removeViewAt(index);
        wrapper.addView(icon, new FrameLayout.LayoutParams(params.width, params.height));
        container.addView(wrapper, index, params);
        return root;
    }
}
