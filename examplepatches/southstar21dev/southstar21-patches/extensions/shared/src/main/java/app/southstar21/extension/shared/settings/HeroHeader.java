package app.southstar21.extension.shared.settings;

import android.app.Activity;
import android.graphics.Typeface;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * The top of a page with a header: the object that stands for it, then its name, a line on what
 * it's for and, if there's more to read, a link to it, all centered. The name is the page's
 * "bar_anchor", so the small title fades into the top bar as it scrolls under it.
 */
public final class HeroHeader {
    private HeroHeader() {
    }

    public static LinearLayout build(Activity activity, View hero, String title, String line, String more, Runnable onMore) {
        return build(activity, Fluid.Palette.of(activity), hero, title, line, more, onMore);
    }

    /** As above, in the colors of a menu that has its own. */
    public static LinearLayout build(Activity activity, Fluid.Palette p, View hero, String title, String line, String more,
                                     Runnable onMore) {
        float density = activity.getResources().getDisplayMetrics().density;
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER_HORIZONTAL);
        box.addView(hero, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                Dims.dp(density, HeroView.HEIGHT_DP)));
        TextView name = Fluid.text(activity, title, 28, p.text, Fluid.BOLD);
        name.setGravity(Gravity.CENTER);
        name.setTag("bar_anchor");
        name.setPadding(Dims.dp(density, 16), Dims.dp(density, 4), Dims.dp(density, 16), 0);
        box.addView(name, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        if (!TextUtils.isEmpty(line)) {
            TextView sub = Fluid.text(activity, line, 15, p.sub, Typeface.DEFAULT);
            sub.setGravity(Gravity.CENTER);
            sub.setLineSpacing(0, 1.2f);
            sub.setPadding(Dims.dp(density, 28), Dims.dp(density, 6), Dims.dp(density, 28), 0);
            box.addView(sub, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }
        if (onMore != null && !TextUtils.isEmpty(more)) {
            TextView link = Fluid.text(activity, more, 15, p.accentInk, Fluid.SEMIBOLD);
            link.setGravity(Gravity.CENTER);
            link.setPadding(Dims.dp(density, 20), Dims.dp(density, 8), Dims.dp(density, 20), Dims.dp(density, 8));
            link.setOnClickListener(v -> onMore.run());
            Fluid.press(link);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.topMargin = Dims.dp(density, 2);
            box.addView(link, lp);
        }
        // Room before whatever comes next (a card, a button): less under a link, which has its own.
        box.setPadding(0, 0, 0, Dims.dp(density, onMore != null && !TextUtils.isEmpty(more) ? 6 : 22));
        return box;
    }
}
