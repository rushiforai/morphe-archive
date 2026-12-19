package app.larptok.extension.custom;

import android.app.Activity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import app.larptok.extension.LarptokSettings;

/**
 * App effects: snow, rain and the like, drawn over every TikTok screen. Each activity's window gets
 * one {@link EffectsView} on top of everything, which lets every touch through.
 */
public final class Effects {
    public static final String KEY_TYPE = "effect_type";
    public static final String KEY_AMOUNT = "effect_amount";
    public static final String KEY_SPEED = "effect_speed";

    /** The effects, as stored, and how the Hub names them. */
    public static final String[] TYPES = {"none", "snow", "rain", "confetti", "hearts", "sparkles", "stars", "leaves", "bubbles"};
    public static final String[] LABELS = {"Aus", "Schnee", "Regen", "Konfetti", "Herzen", "Glitzer", "Sternschnuppen", "Herbstlaub", "Blasen"};

    private static final Map<Activity, EffectsView> VIEWS = new WeakHashMap<Activity, EffectsView>();

    private Effects() {
    }

    public static String type() {
        return LarptokSettings.getString(KEY_TYPE, "none");
    }

    /** 1 (wenig) to 3 (viel). */
    public static int amount() {
        return Math.max(1, Math.min(3, LarptokSettings.getInt(KEY_AMOUNT, 2)));
    }

    /** 50 to 200 percent. */
    public static int speed() {
        return Math.max(50, Math.min(200, LarptokSettings.getInt(KEY_SPEED, 100)));
    }

    /** Called whenever an activity is resumed: put the effect layer on top of its window. */
    public static void attach(Activity activity) {
        Window window = activity.getWindow();
        if (window == null) return;
        View decor = window.getDecorView();
        if (!(decor instanceof ViewGroup)) return;
        ViewGroup root = (ViewGroup) decor;
        EffectsView view;
        synchronized (VIEWS) {
            view = VIEWS.get(activity);
        }
        if (view == null || view.getParent() != root) {
            if (view != null && view.getParent() instanceof ViewGroup) ((ViewGroup) view.getParent()).removeView(view);
            view = new EffectsView(activity);
            root.addView(view, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));
            synchronized (VIEWS) {
                VIEWS.put(activity, view);
            }
        } else if (root.indexOfChild(view) != root.getChildCount() - 1) {
            view.bringToFront();
        }
        view.reload();
    }

    /** The Hub changed an effect setting: every open window follows at once. */
    public static void changed() {
        List<EffectsView> views;
        synchronized (VIEWS) {
            views = new ArrayList<EffectsView>(VIEWS.values());
        }
        for (EffectsView view : views) view.reload();
    }
}
