package app.southstar21.extension.youtubemusic.settings;

import android.app.Activity;
import android.graphics.Typeface;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.southstar21.extension.shared.settings.Dims;
import app.southstar21.extension.shared.settings.Fluid;

/**
 * The top of a page with a picture: the picture, then the page's name and a line on what it's
 * for, centered. The name is the page's "bar_anchor", so the small title fades into the top bar
 * as it scrolls under it.
 */
final class ArtHeader {
    private ArtHeader() {
    }

    static LinearLayout build(Activity activity, View art, int artDp, String title, String line) {
        Fluid.Palette p = new Fluid.Palette(true);
        float density = activity.getResources().getDisplayMetrics().density;
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER_HORIZONTAL);
        box.addView(art, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Dims.dp(density, artDp)));
        TextView name = Fluid.text(activity, title, 28, p.text, Fluid.BOLD);
        name.setGravity(Gravity.CENTER);
        name.setTag("bar_anchor");
        name.setPadding(Dims.dp(density, 16), Dims.dp(density, 4), Dims.dp(density, 16), 0);
        box.addView(name, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        if (!TextUtils.isEmpty(line)) {
            TextView sub = Fluid.text(activity, line, 15, p.sub, Typeface.DEFAULT);
            sub.setGravity(Gravity.CENTER);
            sub.setLineSpacing(0, 1.2f);
            sub.setPadding(Dims.dp(density, 28), Dims.dp(density, 6), Dims.dp(density, 28), 0);
            box.addView(sub, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
        }
        box.setPadding(0, 0, 0, Dims.dp(density, 10));
        return box;
    }
}
