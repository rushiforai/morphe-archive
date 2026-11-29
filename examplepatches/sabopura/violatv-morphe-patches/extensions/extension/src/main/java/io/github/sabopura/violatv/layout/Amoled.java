package io.github.sabopura.violatv.layout;

import android.app.Activity;
import android.app.Application;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.view.ViewGroup;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature G9. Twitch's dark theme paints its screens three dark greys (#0E0E10, #18181B, #1F1F23).
 * While the switch is on and the phone is in dark mode, the backgrounds of the Android screens' views in
 * the first two become pure black and the third a near black, after each layout. Channel point tiles and
 * ViolaTV's own screen keep their colours.
 */
public final class Amoled {
    private static final int FEATURE = Features.INTERFACE_AMOLED;
    static final int GREY_1 = 0xFF0E0E10;
    static final int GREY_2 = 0xFF18181B;
    static final int GREY_3 = 0xFF1F1F23;
    static final int NEAR_BLACK = 0xFF0B0B0D;

    private Amoled() {
    }

    /** From the app's start (see AppStart): looks at every screen after its layouts. */
    public static void start(Application app) {
        ScreenWatch.add(app, Amoled::paint);
    }

    static void paint(Activity activity, View decor) {
        try {
            if (!on() || !dark(activity)) return;
            activity.getWindow().setNavigationBarColor(Color.BLACK);
            int keep = activity.getResources().getIdentifier("reward_inner_container", "id", activity.getPackageName());
            walk(decor, keep);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    static boolean dark(Activity activity) {
        return (activity.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
    }

    /** Repaints [view] and what it holds, except the views with the id [keep] and theirs. */
    static void walk(View view, int keep) {
        if (keep != 0 && view.getId() == keep) return;
        repaint(view.getBackground());
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) walk(group.getChildAt(i), keep);
        }
    }

    static void repaint(Drawable background) {
        if (background instanceof ColorDrawable) {
            ColorDrawable plain = (ColorDrawable) background;
            int black = black(plain.getColor());
            if (black != plain.getColor()) plain.setColor(black);
        } else if (background instanceof GradientDrawable) {
            GradientDrawable shape = (GradientDrawable) background;
            if (shape.getColor() == null || shape.getColor().isStateful()) return;
            int color = shape.getColor().getDefaultColor();
            int black = black(color);
            if (black != color) shape.setColor(black);
        }
    }

    /** The colour that stands in for [color]: black for the two darkest greys, near black for the third. */
    static int black(int color) {
        if (color == GREY_1 || color == GREY_2) return Color.BLACK;
        if (color == GREY_3) return NEAR_BLACK;
        return color;
    }

    static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }
}
