package app.czyeru.extension.simpletimetracker;

import android.content.res.Resources;
import android.os.Build;
import android.util.Log;

import java.lang.reflect.Constructor;
import java.util.List;

/**
 * Appends a "Wallpaper colors" row to the activity color picker on Android 12+.
 * The swatches use the favourite color type, so a pick is saved as a fixed color int and does not follow
 * later wallpaper changes.
 */
@SuppressWarnings({"unused", "unchecked"})
public final class WallpaperPalette {
    private static final String TAG = "WallpaperPalette";
    private static final String ADAPTER = "com.example.util.simpletimetracker.feature_base_adapter.";
    // Below the ids of base swatches (palette indices) and favourites (database row ids).
    private static final long FIRST_ID = -1000;

    private WallpaperPalette() {
    }

    /**
     * Called before ColorViewDataInteractor.getColorsViewData returns its list.
     *
     * @param customSelected whether the current color is a fixed color int rather than a palette index.
     * @param selected       the current AppColor, or null.
     */
    public static void addTo(List<Object> items, boolean customSelected, Object selected) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return;
        try {
            int[] colors = colors();
            String selectedInt = customSelected && selected != null
                    ? (String) selected.getClass().getMethod("getColorInt").invoke(selected) : null;

            ClassLoader loader = WallpaperPalette.class.getClassLoader();
            Class<?> hint = Class.forName(ADAPTER + "hint.HintViewData", false, loader);
            Class<?> gravity = Class.forName(ADAPTER + "hint.HintViewData$Gravity", false, loader);
            Class<?> marker = Class.forName("kotlin.jvm.internal.DefaultConstructorMarker", false, loader);
            Constructor<?> hintInit = hint.getConstructor(
                    String.class, int.class, int.class, gravity, int.class, marker);
            Class<?> color = Class.forName(ADAPTER + "color.ColorViewData", false, loader);
            Class<?> type = Class.forName(ADAPTER + "color.ColorViewData$Type", false, loader);
            Object favourite = Class.forName(ADAPTER + "color.ColorViewData$Type$Favourite", false, loader)
                    .getField("INSTANCE").get(null);
            Constructor<?> colorInit = color.getConstructor(long.class, type, int.class, boolean.class);

            // Mask 14 keeps the defaults of every argument after the text.
            items.add(hintInit.newInstance("Wallpaper colors", 0, 0, null, 14, null));
            for (int i = 0; i < colors.length; i++) {
                boolean isSelected = String.valueOf(colors[i]).equals(selectedInt);
                items.add(colorInit.newInstance(FIRST_ID - i, favourite, colors[i], isSelected));
            }
        } catch (Exception e) {
            Log.e(TAG, "Could not add wallpaper colors", e);
        }
    }

    /** accent1, accent2 and accent3 at tones 300, 500 and 700. */
    private static int[] colors() {
        Resources system = Resources.getSystem();
        int[] ids = {
                android.R.color.system_accent1_300, android.R.color.system_accent1_500, android.R.color.system_accent1_700,
                android.R.color.system_accent2_300, android.R.color.system_accent2_500, android.R.color.system_accent2_700,
                android.R.color.system_accent3_300, android.R.color.system_accent3_500, android.R.color.system_accent3_700,
        };
        int[] colors = new int[ids.length];
        for (int i = 0; i < ids.length; i++) colors[i] = system.getColor(ids[i], null);
        return colors;
    }
}
