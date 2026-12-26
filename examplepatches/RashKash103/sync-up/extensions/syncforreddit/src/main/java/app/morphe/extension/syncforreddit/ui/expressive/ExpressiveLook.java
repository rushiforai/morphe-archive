package app.morphe.extension.syncforreddit.ui.expressive;

import android.app.Activity;
import android.app.Application;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.ResourceType;
import app.morphe.extension.shared.ResourceUtils;
import app.morphe.extension.syncforreddit.settings.StyleLocks;
import app.morphe.extension.syncforreddit.ui.theme.Tones;

/**
 * The Expressive style: Sync's own look given Material 3 Expressive's shapes, sizes, and motion.
 *
 * <p>Built the way the glass look is: every screen is watched, and on each frame the views the
 * style reaches are found by their ids and given what they should be wearing. Everything changed
 * is remembered and given back when another style is chosen, so Stock is exactly Sync.
 */
public final class ExpressiveLook {
    private ExpressiveLook() {}

    private static boolean watching;

    /** @return Whether the style is in this build and watching the screens. */
    static boolean isWatching() {
        return watching;
    }

    private static final Set<Activity> watched = Collections.newSetFromMap(new WeakHashMap<>());

    /** What each view wore before the style dressed it, and what it was given. */
    private static final Map<View, Drawable> backgrounds = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();
    private static final Map<View, Drawable> given = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /** The generation of the settings everything was last dressed for. */
    private static int dressedFor = -1;
    /** Whether the screens were last dressed in dark mode. */
    private static Boolean dressedDark;

    private static boolean said;

    @Nullable
    static java.lang.ref.WeakReference<Activity> inFront;

    /** Whether the subreddit banner is drawn rounded and set in from the edges. */
    public static boolean roundsBanner() {
        return ExpressiveConfig.on && ExpressiveConfig.roundBanner;
    }

    /** Called as the app starts, before any screen exists. */
    public static synchronized void watch(@Nullable Application app) {
        if (app == null || watching) return;
        watching = true;
        // Expressive draws in Google Sans Flex, the font Material 3 Expressive is designed in and
        // made for text of every size, which a reader can let go of on the style's page (#88).
        StyleLocks.declare(ExpressiveConfig.EXPRESSIVE, "Expressive", "sync_up_font",
                "googlesansflex");
        // And its floating bar is a floating toolbar, round at both ends.
        StyleLocks.declare(ExpressiveConfig.EXPRESSIVE, "Expressive", "sync_up_bar_shape", "pill");
        // And its icons are Material Symbols, in the rounded style Material 3 Expressive draws.
        StyleLocks.declare(ExpressiveConfig.EXPRESSIVE, "Expressive", "sync_up_icon_set", "material");
        // And its menus drop down from the button pressed, as Material 3 Expressive's do.
        StyleLocks.declare(ExpressiveConfig.EXPRESSIVE, "Expressive", ExpressiveConfig.DROPDOWNS,
                Boolean.TRUE);
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityResumed(@NonNull Activity activity) {
                inFront = new java.lang.ref.WeakReference<>(activity);
                ExpressiveConfig.follow();
                follow(activity);
            }

            @Override
            public void onActivityCreated(@NonNull Activity activity, @Nullable Bundle state) {
                // The wallpaper's colors may have changed with the screen made again.
                Tones.forget();
            }

            @Override
            public void onActivityStarted(@NonNull Activity activity) {}

            @Override
            public void onActivityPaused(@NonNull Activity activity) {}

            @Override
            public void onActivityStopped(@NonNull Activity activity) {}

            @Override
            public void onActivitySaveInstanceState(@NonNull Activity activity,
                    @NonNull Bundle state) {}

            @Override
            public void onActivityDestroyed(@NonNull Activity activity) {}
        });
    }

    private static void follow(Activity activity) {
        if (watched.contains(activity)) return;
        watched.add(activity);
        View decor = activity.getWindow().getDecorView();
        decor.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
            @Override
            public boolean onPreDraw() {
                if (activity.isDestroyed()) {
                    decor.getViewTreeObserver().removeOnPreDrawListener(this);
                    return true;
                }
                try {
                    dress(activity);
                } catch (Throwable ex) {
                    if (!said) {
                        said = true;
                        Logger.printInfo(() -> "expressive: could not dress " + activity + ": " + ex);
                    }
                }
                return true;
            }
        });
    }

    /** Asked when a setting changes: everything is dressed afresh on the next frame. */
    static void settingsChanged() {
        dressedFor = -1;
    }

    /** One frame's worth: puts on whatever has come off, or takes the style away. */
    private static void dress(Activity activity) {
        boolean on = ExpressiveConfig.styled();
        boolean dark = dark();
        boolean fresh = dressedFor != ExpressiveConfig.generation
                || dressedDark == null || dressedDark != dark;
        if (fresh) {
            dressedFor = ExpressiveConfig.generation;
            dressedDark = dark;
            try {
                app.morphe.extension.syncforreddit.ui.fab.ExtraFabActions.restyle();
            } catch (Throwable ignored) {
                // The floating button's actions are another patch's, and may not be in the build.
            }
            given.clear();
        }
        // Nothing has ever been dressed and nothing is to be: Stock pays for one check a frame.
        if (!on && backgrounds.isEmpty() && Parts.nothingWorn()) return;
        View root = activity.getWindow().getDecorView();
        float density = activity.getResources().getDisplayMetrics().density;
        Parts.dress(activity, root, on, dark, density, fresh);
        // Sync sets the band's gray again from an animation as the page scrolls, between the
        // calls that are hooked, so it is answered before every frame as well.
        if (on && ExpressiveConfig.appBars) {
            for (View coordinator : all(root, "coordinator")) statusBand(coordinator);
        }
    }

    /** @return Whether the app is in dark mode, as Sync tells it. */
    /**
     * The band Sync's coordinator draws under the status bar, and on a settings page behind the
     * toolbar, once the page has scrolled under it: in Material's color for a scrolled top app
     * bar, the surface container. Sync paints it a flat gray of its own, which stood out against
     * the style's tinted surfaces. A paint Sync has left in the page's own color is the band at
     * rest and is left alone, and the fade is Sync's, kept by keeping each paint's alpha.
     */
    public static void statusBand(View coordinator) {
        if (!ExpressiveConfig.styled() || !ExpressiveConfig.appBars) return;
        boolean dark = dark();
        int surface = Colors.surface(dark) & 0x00FFFFFF;
        int container = Colors.container(dark) & 0x00FFFFFF;
        try {
            for (java.lang.reflect.Field field : paintsOf(coordinator.getClass())) {
                android.graphics.Paint paint = (android.graphics.Paint) field.get(coordinator);
                if (paint == null) continue;
                int has = paint.getColor() & 0x00FFFFFF;
                if (has == container || near(has, surface)) continue;
                int alpha = paint.getAlpha();
                paint.setColor(container | 0xFF000000);
                paint.setAlpha(alpha);
            }
        } catch (Throwable ex) {
            app.morphe.extension.shared.Logger.printInfo(
                    () -> "expressive: could not color the status band: " + ex);
        }
    }

    /** The coordinator's paints, found once per class by their type: the names are R8's. */
    private static final Map<Class<?>, java.util.List<java.lang.reflect.Field>> paints =
            new java.util.HashMap<>();

    static java.util.List<java.lang.reflect.Field> paintsOf(Class<?> of) {
        java.util.List<java.lang.reflect.Field> known = paints.get(of);
        if (known != null) return known;
        java.util.List<java.lang.reflect.Field> found = new java.util.ArrayList<>();
        for (Class<?> type = of; type != null && type != View.class; type = type.getSuperclass()) {
            if (!type.getName().startsWith("com.laurencedawson")) continue;
            for (java.lang.reflect.Field field : type.getDeclaredFields()) {
                if (field.getType() != android.graphics.Paint.class) continue;
                field.setAccessible(true);
                found.add(field);
            }
        }
        paints.put(of, found);
        return found;
    }

    static boolean near(int a, int b) {
        for (int shift = 0; shift <= 16; shift += 8) {
            if (Math.abs(((a >> shift) & 0xFF) - ((b >> shift) & 0xFF)) > 6) return false;
        }
        return true;
    }

    static boolean dark() {
        try {
            return t7.s.e();
        } catch (Throwable ex) {
            return false;
        }
    }

    /**
     * Gives a view a background, remembering what it had, unless it already wears what it was
     * last given in this generation.
     */
    static void wear(View view, Making making) {
        if (given.containsKey(view) && view.getBackground() == given.get(view)) return;
        if (!backgrounds.containsKey(view)) backgrounds.put(view, view.getBackground());
        Drawable made = making.make();
        given.put(view, made);
        view.setBackground(made);
    }

    /** What a view is given, made only where it is not wearing it already. */
    interface Making {
        Drawable make();
    }

    /** Gives a view back the background it had before the style dressed it. */
    static void giveBack(View view) {
        if (!backgrounds.containsKey(view)) return;
        Drawable was = backgrounds.remove(view);
        given.remove(view);
        view.setBackground(was);
    }

    /** @return Whether the view is wearing something of the style's. */
    static boolean wearing(View view) {
        return backgrounds.containsKey(view);
    }

    /** Every view under this one carrying Sync's id of this name. */
    static java.util.List<View> all(View root, String name) {
        java.util.List<View> found = new java.util.ArrayList<>();
        int id = id(name);
        if (id != 0) collect(root, id, found);
        return found;
    }

    private static void collect(View view, int id, java.util.List<View> found) {
        if (view.getId() == id) found.add(view);
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int at = 0; at < group.getChildCount(); at++) collect(group.getChildAt(at), id, found);
        }
    }

    private static final Map<String, Integer> ids = new java.util.HashMap<>();

    static int id(String name) {
        Integer known = ids.get(name);
        if (known != null) return known;
        int id = ResourceUtils.getIdentifier(ResourceType.ID, name);
        ids.put(name, id);
        return id;
    }
}
