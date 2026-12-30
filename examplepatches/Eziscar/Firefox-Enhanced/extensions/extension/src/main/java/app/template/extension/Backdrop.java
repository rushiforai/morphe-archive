package app.template.extension;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.view.Window;

import java.lang.ref.WeakReference;
import java.util.WeakHashMap;

/** Keeps the window, status bar and homepage background in the color of the theme in use. */
public final class Backdrop {
    private Backdrop() {}

    private static WeakReference<Activity> current = new WeakReference<>(null);
    private static final WeakHashMap<Window, Integer> PAINTED = new WeakHashMap<>();

    static void remember(Activity activity) {
        current = new WeakReference<>(activity);
        // The window can be kept from the last activity, with its background reset.
        PAINTED.remove(activity.getWindow());
    }

    /** Private browsing has colors of its own, which are left alone. */
    static boolean secret(Activity activity) {
        Object manager = Reflect.call(activity, "getBrowsingModeManager");
        Object mode = manager == null ? null : Reflect.call(manager, "getMode");
        return mode != null && Boolean.TRUE.equals(Reflect.call(mode, "isPrivate"));
    }

    /** Called before every frame; only does something when the color has to change. */
    @SuppressWarnings("deprecation")
    static void window(Activity activity, int color) {
        Window window = activity.getWindow();
        if (secret(activity)) {
            PAINTED.remove(window);
            return;
        }
        Integer last = PAINTED.get(window);
        if (last == null || last != color) {
            window.setBackgroundDrawable(new ColorDrawable(color));
            PAINTED.put(window, color);
        }
        // A see-through status bar already shows what is behind it.
        int bar = window.getStatusBarColor();
        if (Color.alpha(bar) != 0 && bar != color) window.setStatusBarColor(color);
    }

    /**
     * Replaces a color of the homepage's default background. Takes and returns a Compose color:
     * an ordinary color in the upper half of a long.
     */
    public static long gradient(long original) {
        Activity activity = current.get();
        if (activity == null || Build.VERSION.SDK_INT < 31 || secret(activity)) return original;
        return (long) FirefoxMods.surfaceOf(activity) << 32;
    }
}
