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

import java.util.ArrayList;
import java.util.Map;
import java.util.WeakHashMap;

import io.github.sabopura.violatv.appearance.Nocturne;
import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature G9. Twitch's dark theme paints its screens three dark greys (#0E0E10, #18181B, #1F1F23).
 * While the switch is on and the phone is in dark mode, the backgrounds of the Android screens' views in
 * the first two become pure black and the third a near black, after each layout. Channel point tiles and
 * ViolaTV's own screen keep their colours. With the Nocturne look also on, its screen colour turns black the same way
 * (black wins over its ink; its surfaces, text and accent stay). Each background is painted on its own copy of the
 * resource's colour (other views of the same resource keep theirs), and the backgrounds and navigation bars it
 * painted are remembered: turned off, or out of dark mode, each gets its colour back at the next layout, unless
 * Twitch painted it since (QA 1.1.0, Q6-R3-45).
 */
public final class Amoled {
    private static final int FEATURE = Features.INTERFACE_AMOLED;
    static final int GREY_1 = 0xFF0E0E10;
    static final int GREY_2 = 0xFF18181B;
    static final int GREY_3 = 0xFF1F1F23;
    static final int NEAR_BLACK = 0xFF0B0B0D;
    /**
     * The backgrounds painted on each screen and the navigation bars, each with its colour before; let go with their
     * views and screens. A screen that leaves dark mode gives back its own only (QA 1.1.0, Q13b: a light screen gave
     * back every screen's).
     */
    static final Map<Activity, Map<Drawable, Integer>> PAINTED = new WeakHashMap<>();
    static final Map<Activity, Integer> BARS = new WeakHashMap<>();

    private Amoled() {
    }

    /** From the app's start (see AppStart): looks at every screen after its layouts. */
    public static void start(Application app) {
        ScreenWatch.add(app, Amoled::paint);
    }

    static void paint(Activity activity, View decor) {
        try {
            if (!on() || !dark(activity)) {
                restore(activity);
                return;
            }
            if (!BARS.containsKey(activity)) BARS.put(activity, activity.getWindow().getNavigationBarColor());
            activity.getWindow().setNavigationBarColor(Color.BLACK);
            int keep = activity.getResources().getIdentifier("reward_inner_container", "id", activity.getPackageName());
            Map<Drawable, Integer> painted = PAINTED.get(activity);
            if (painted == null) PAINTED.put(activity, painted = new WeakHashMap<>());
            walk(decor, keep, painted);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    static boolean dark(Activity activity) {
        return (activity.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
    }

    /** Repaints [view] and what it holds, except the views with the id [keep] and theirs, noting them in [painted]. */
    static void walk(View view, int keep, Map<Drawable, Integer> painted) {
        if (keep != 0 && view.getId() == keep) return;
        repaint(view.getBackground(), painted);
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) walk(group.getChildAt(i), keep, painted);
        }
    }

    static void repaint(Drawable background, Map<Drawable, Integer> painted) {
        Integer color = colorOf(background);
        if (color == null) return;
        int black = black(color);
        if (black == color) return;
        // Its own copy: a colour from a resource is shared with every drawable made of it.
        Drawable own = background.mutate();
        painted.put(own, color);
        paint(own, black);
    }

    /** The plain colour of [background], or null for one not plain (a picture, a colour by state). */
    static Integer colorOf(Drawable background) {
        if (background instanceof ColorDrawable) return ((ColorDrawable) background).getColor();
        if (background instanceof GradientDrawable) {
            GradientDrawable shape = (GradientDrawable) background;
            return shape.getColor() == null || shape.getColor().isStateful() ? null : shape.getColor().getDefaultColor();
        }
        return null;
    }

    static void paint(Drawable background, int color) {
        if (background instanceof ColorDrawable) ((ColorDrawable) background).setColor(color);
        else ((GradientDrawable) background).setColor(color);
    }

    /**
     * Off, or out of dark mode: what was painted on [activity] gets its colour back, the backgrounds still black (Twitch
     * didn't paint them since), and its navigation bar.
     */
    static void restore(Activity activity) {
        Map<Drawable, Integer> painted = PAINTED.remove(activity);
        if (painted != null) {
            for (Map.Entry<Drawable, Integer> each : new ArrayList<>(painted.entrySet())) {
                Integer now = colorOf(each.getKey());
                if (now != null && now == black(each.getValue())) paint(each.getKey(), each.getValue());
            }
        }
        Integer bar = BARS.remove(activity);
        if (bar != null && activity.getWindow().getNavigationBarColor() == Color.BLACK) activity.getWindow().setNavigationBarColor(bar);
    }

    /** The colour that stands in for [color]: black for the two darkest greys and Nocturne's screen, near black for the third. */
    static int black(int color) {
        if (color == GREY_1 || color == GREY_2 || color == Nocturne.BG) return Color.BLACK;
        if (color == GREY_3) return NEAR_BLACK;
        return color;
    }

    static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }
}
