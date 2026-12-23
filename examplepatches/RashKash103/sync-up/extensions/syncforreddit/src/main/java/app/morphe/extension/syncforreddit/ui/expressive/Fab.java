package app.morphe.extension.syncforreddit.ui.expressive;

import android.content.res.ColorStateList;
import android.view.View;
import android.widget.ImageView;

import androidx.annotation.Nullable;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.shared.Logger;

/**
 * Sync's floating button in the Expressive style: the container color chosen with its own icon
 * color, at 56dp, or 80dp where Medium is chosen. Beside the floating bar, the bar sizes the
 * button to match itself, and only the colors are the style's.
 */
public final class Fab {
    private Fab() {}

    /** Each button's own custom size before the style sized it. */
    private static final Map<View, Integer> sizes = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();
    /** Each button's own tints before the style colored it. */
    private static final Map<View, ColorStateList[]> tints = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    @Nullable
    private static Field customSize;
    private static boolean looked;

    /**
     * Called as Sync colors its floating button.
     *
     * @return Whether the style colored it, so the glass look leaves it alone.
     */
    public static boolean colored(View button) {
        try {
            int fill = Bars.fabFill();
            if (fill == 0) {
                giveBack(button);
                return false;
            }
            if (!tints.containsKey(button)) {
                tints.put(button, new ColorStateList[] {button.getBackgroundTintList(),
                        button instanceof ImageView ? ((ImageView) button).getImageTintList() : null});
            }
            button.setBackgroundTintList(ColorStateList.valueOf(fill));
            if (button instanceof ImageView) {
                ImageView image = (ImageView) button;
                image.clearColorFilter();
                image.setImageTintList(ColorStateList.valueOf(Bars.fabInk()));
            }
            // Medium only where the floating bar is not sizing the button to itself.
            if (!app.morphe.extension.syncforreddit.ui.nav.FloatingBar.floating()) {
                float density = button.getResources().getDisplayMetrics().density;
                size(button, Math.round((ExpressiveConfig.fabMedium ? 80 : 56) * density));
            }
            return true;
        } catch (Throwable ex) {
            Logger.printInfo(() -> "expressive: could not color the floating button: " + ex);
            return false;
        }
    }

    private static void giveBack(View button) {
        ColorStateList[] had = tints.remove(button);
        if (had != null) {
            button.setBackgroundTintList(had[0]);
            if (button instanceof ImageView) ((ImageView) button).setImageTintList(had[1]);
        }
        Integer size = sizes.remove(button);
        Field field = customSize;
        if (size != null && field != null) {
            try {
                field.setInt(button, size);
                button.requestLayout();
            } catch (Throwable ignored) {
                // Left as it is.
            }
        }
    }

    private static void size(View button, int size) {
        Field field = field(button);
        if (field == null) return;
        try {
            int now = field.getInt(button);
            if (!sizes.containsKey(button)) sizes.put(button, now);
            if (now != size) {
                field.setInt(button, size);
                button.requestLayout();
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "expressive: could not size the floating button: " + ex);
        }
    }

    /** Material's custom size, whose setter the minifier removed; see the floating bar's note. */
    @Nullable
    private static Field field(View button) {
        if (looked) return customSize;
        looked = true;
        for (Class<?> type = button.getClass(); type != null; type = type.getSuperclass()) {
            if (!type.getName().equals(
                    "com.google.android.material.floatingactionbutton.FloatingActionButton")) {
                continue;
            }
            try {
                Field field = type.getDeclaredField("v");
                if (field.getType() == int.class) {
                    field.setAccessible(true);
                    customSize = field;
                }
            } catch (Throwable ignored) {
                // No custom size to write.
            }
        }
        return customSize;
    }
}
