package app.morphe.extension.torquelite;

import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

@SuppressWarnings("unused")
public final class HideAdsPatch {
    private static final String AD_VIEW = "com.google.android.gms.ads.AdView";

    private HideAdsPatch() {
    }

    /** Injection point. Replaces LinearLayout.addView() in the main screen, leaving out the ad banner. */
    public static void addView(LinearLayout layout, View child, ViewGroup.LayoutParams params) {
        if (child != null && child.getClass().getName().equals(AD_VIEW)) return;
        layout.addView(child, params);
    }
}
