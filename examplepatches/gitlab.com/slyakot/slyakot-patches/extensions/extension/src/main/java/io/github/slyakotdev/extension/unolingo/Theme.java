package io.github.slyakotdev.extension.unolingo;

import android.app.Activity;
import android.graphics.ColorMatrixColorFilter;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

@SuppressWarnings({"unused", "DiscouragedApi"})
public final class Theme {
    private Theme() {}

    /**
     * The footer logo is black artwork with a white emblem on transparency. Inverting it (black
     * becomes #EEF6FF, white becomes #162337) keeps the emblem readable, unlike a flat tint.
     */
    public static void invertFooterLogo(Activity activity) {
        View footer = activity.findViewById(
                activity.getResources().getIdentifier("home_footer", "id", activity.getPackageName()));
        if (!(footer instanceof ViewGroup)) return;
        View logo = ((ViewGroup) footer).getChildAt(0);
        if (!(logo instanceof ImageView)) return;
        ((ImageView) logo).setColorFilter(new ColorMatrixColorFilter(new float[] {
                -216 / 255f, 0, 0, 0, 238,
                0, -211 / 255f, 0, 0, 246,
                0, 0, -200 / 255f, 0, 255,
                0, 0, 0, 1, 0,
        }));
    }
}
