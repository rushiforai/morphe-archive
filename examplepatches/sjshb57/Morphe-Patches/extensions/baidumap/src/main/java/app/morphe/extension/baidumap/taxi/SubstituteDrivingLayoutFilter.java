package app.morphe.extension.baidumap.taxi;

import android.content.res.Resources;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

public final class SubstituteDrivingLayoutFilter {
    private static final String PACKAGE = "map.android.baidu.substitutedriving";

    private SubstituteDrivingLayoutFilter() {}

    public static View inflate(LayoutInflater inflater, int layout, ViewGroup parent, boolean attachToRoot) {
        View root = inflater.inflate(layout, parent, attachToRoot);
        if (!attachToRoot || parent == null || root != parent) return root;

        Resources resources = inflater.getContext().getResources();
        try {
            if (!(PACKAGE + ":layout/dj_com_map_card_rightbtn_layout").equals(resources.getResourceName(layout))) return root;
        } catch (Resources.NotFoundException ignored) {
            return root;
        }

        int id = resources.getIdentifier("safeCenter", "id", PACKAGE);
        if (id == 0) return root;
        View icon = parent.findViewById(id);
        if (icon instanceof ImageView && icon.getParent() == parent) {
            icon.setVisibility(View.GONE);
        }
        return root;
    }
}
