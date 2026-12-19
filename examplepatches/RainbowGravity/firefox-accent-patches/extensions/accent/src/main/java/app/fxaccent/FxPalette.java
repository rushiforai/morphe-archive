package app.fxaccent;

import android.annotation.SuppressLint;
import android.app.WallpaperColors;
import android.app.WallpaperManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Color;
import android.os.Build;
import android.provider.Settings;
import android.util.Log;
import app.fxaccent.mcu.hct.Hct;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONObject;

/**
 * The palette Firefox uses with system colors on: the system one, or one picked in Settings > Customize >
 * Colors ({@link PaletteActivity}): another seed color, another color strength (style), or both.
 *
 * <p>With a picked palette, its colors take the place of the system ones where Firefox reads them: in the
 * table of view colors ({@link #table}), which refers to system colors, and in {@link #color}, which the
 * Compose colors read. Read once per process, like the system colors: a new choice applies after a restart.
 */
public final class FxPalette {
    static final String TAG = "FxAccent";

    /** The seed color picked, as 0xRRGGBB. None: the one of the system. */
    public static final String SEED_KEY = "pref_key_fxaccent_palette_seed";

    /** The style picked (see {@link Palette}). None: the one of the system. */
    public static final String STYLE_KEY = "pref_key_fxaccent_palette_style";

    /** The palette of the system: its seed color, style and where the seed comes from. */
    private static final String OVERLAY_SETTING = "theme_customization_overlay_packages";

    /** The color the system uses when the wallpaper has none (ColorScheme.GOOGLE_BLUE). */
    private static final int FALLBACK_SEED = 0x1B6EF3;

    private static volatile boolean initialized;
    private static Context application;
    private static int[] lightColors;
    private static int[] darkColors;
    private static boolean followsSystem = true;

    private FxPalette() {}

    // region Choice

    public static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(context.getPackageName() + "_preferences", Context.MODE_PRIVATE);
    }

    /** The seed color picked as 0xRRGGBB, or -1 for the one of the system. */
    public static int pickedSeed(Context context) {
        SharedPreferences preferences = preferences(context);
        return preferences.contains(SEED_KEY) ? preferences.getInt(SEED_KEY, 0) & 0xFFFFFF : -1;
    }

    /** The style picked, or null for the one of the system. */
    public static String pickedStyle(Context context) {
        String style = preferences(context).getString(STYLE_KEY, null);
        return Palette.isStyle(style) ? style : null;
    }

    /** Saves a choice: seed -1 and style null for the ones of the system. */
    public static void save(Context context, int seed, String style) {
        SharedPreferences.Editor editor = preferences(context).edit();
        if (seed < 0) editor.remove(SEED_KEY); else editor.putInt(SEED_KEY, seed & 0xFFFFFF);
        if (style == null) editor.remove(STYLE_KEY); else editor.putString(STYLE_KEY, style);
        // Read by the next process, started right after: written now.
        editor.commit();
    }

    private static JSONObject systemSetting(Context context) {
        try {
            String json = Settings.Secure.getString(context.getContentResolver(), OVERLAY_SETTING);
            if (json != null && !json.isEmpty()) return new JSONObject(json);
        } catch (Exception e) {
            Log.w(TAG, "Cannot read the system palette", e);
        }
        return new JSONObject();
    }

    /** The style of the system palette. */
    public static String systemStyle(Context context) {
        String style = systemSetting(context).optString("android.theme.customization.theme_style", "");
        return Palette.isStyle(style) ? style : Palette.TONAL_SPOT;
    }

    /** The seed color of the system palette, as 0xRRGGBB. */
    public static int systemSeed(Context context) {
        JSONObject setting = systemSetting(context);
        String source = setting.optString("android.theme.customization.color_source", "");
        if ("preset".equals(source)) {
            try {
                return Integer.parseInt(setting.optString("android.theme.customization.system_palette", ""), 16)
                        & 0xFFFFFF;
            } catch (NumberFormatException ignored) {
                // A palette from the wallpaper then.
            }
        }
        List<Integer> seeds = wallpaperSeeds(context, "lock_wallpaper".equals(source));
        int index = 0;
        try {
            index = Integer.parseInt(setting.optString("android.theme.customization.color_index", "1")) - 1;
        } catch (NumberFormatException ignored) {
            // The first one.
        }
        return seeds.get(index >= 0 && index < seeds.size() ? index : 0);
    }

    /**
     * The seed colors of the wallpaper, like the system offers them: its colors that have some chroma,
     * at least 15° of hue apart, the main one first. The blue of the system if there is none.
     */
    @SuppressLint("MissingPermission")
    public static List<Integer> wallpaperSeeds(Context context, boolean lockScreen) {
        List<Integer> seeds = new ArrayList<>();
        try {
            WallpaperManager manager = WallpaperManager.getInstance(context);
            WallpaperColors colors = null;
            if (lockScreen) colors = manager.getWallpaperColors(WallpaperManager.FLAG_LOCK);
            if (colors == null) colors = manager.getWallpaperColors(WallpaperManager.FLAG_SYSTEM);
            if (colors != null) {
                for (Color color : new Color[] {colors.getPrimaryColor(), colors.getSecondaryColor(), colors.getTertiaryColor()}) {
                    if (color == null) continue;
                    Hct hct = Hct.fromInt(color.toArgb());
                    if (hct.getChroma() < 5) continue;
                    boolean distinct = true;
                    for (int seed : seeds) {
                        double distance = Math.abs(Hct.fromInt(seed).getHue() - hct.getHue());
                        if (Math.min(distance, 360 - distance) < 15) distinct = false;
                    }
                    if (distinct) seeds.add(color.toArgb() & 0xFFFFFF);
                }
            }
        } catch (Exception e) {
            Log.w(TAG, "Cannot read the wallpaper colors", e);
        }
        if (seeds.isEmpty()) seeds.add(FALLBACK_SEED);
        return seeds;
    }

    // endregion

    // region Colors

    /**
     * Reads the choice and computes its colors. Called when Firefox starts with system colors on; also
     * by the first {@link #color} if that comes first.
     */
    public static synchronized void init(Context context) {
        if (initialized) return;
        application = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        try {
            int seed = pickedSeed(application);
            String style = pickedStyle(application);
            followsSystem = seed < 0;
            if (seed >= 0 || style != null) {
                if (seed < 0) seed = systemSeed(application);
                if (style == null) style = systemStyle(application);
                int sdk = Build.VERSION.SDK_INT;
                lightColors = Palette.colors(seed, style, false, sdk);
                darkColors = Palette.colors(seed, style, true, sdk);
                Log.i(TAG, String.format("Palette %06X %s", seed, style));
            }
        } catch (Throwable e) {
            // The system colors then.
            lightColors = null;
            darkColors = null;
            followsSystem = true;
            Log.w(TAG, "Cannot compute the palette", e);
        }
        initialized = true;
    }

    /** Whether the colors depend on the system palette (its seed): then a change of it matters. */
    public static boolean followsSystem() {
        return followsSystem;
    }

    /** The color of the picked palette for a system color id, in the current theme: 0 for the system one. */
    public static int color(int id) {
        if (!initialized) {
            Context context = currentApplication();
            if (context == null) return 0;
            init(context);
        }
        int[] colors = darkColors != null && isNight(application) ? darkColors : lightColors;
        int index = id - Palette.FIRST_ID;
        return colors != null && index >= 0 && index < colors.length ? colors[index] : 0;
    }

    private static boolean isNight(Context context) {
        return (context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
    }

    private static Context currentApplication() {
        try {
            Object application = Class.forName("android.app.ActivityThread")
                    .getMethod("currentApplication").invoke(null);
            return (Context) application;
        } catch (Exception e) {
            return null;
        }
    }

    // endregion

    // region Table of view colors

    private static final int RES_TABLE_PACKAGE_TYPE = 0x0200;
    private static final int RES_TABLE_TYPE_TYPE = 0x0201;
    private static final int TYPE_REFERENCE = 0x01;
    private static final int TYPE_INT_COLOR_ARGB8 = 0x1c;
    private static final int UI_MODE_NIGHT_YES = 0x20;
    private static final int UI_MODE_NIGHT_MASK = 0x30;

    /**
     * Copies the table of view colors out of the assets (ResourcesProvider.loadFromTable needs a file), with
     * the colors of the picked palette in place of the references to system colors.
     */
    public static File table(Context context, String asset, String fileName) throws Exception {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (InputStream in = context.getAssets().open(asset)) {
            byte[] buffer = new byte[8192];
            for (int read; (read = in.read(buffer)) > 0; ) bytes.write(buffer, 0, read);
        }
        byte[] table = bytes.toByteArray();
        init(context);
        if (lightColors != null) rewrite(table, lightColors, darkColors);
        File file = new File(context.getCodeCacheDir(), fileName);
        try (OutputStream out = new FileOutputStream(file)) {
            out.write(table);
        }
        return file;
    }

    /**
     * Replaces the references to system colors of a resource table by colors: the dark ones in the
     * configurations of the night mode, the light ones in the others. Format: ResourceTypes.h.
     */
    static void rewrite(byte[] table, int[] light, int[] dark) {
        ByteBuffer buffer = ByteBuffer.wrap(table).order(ByteOrder.LITTLE_ENDIAN);
        int headerSize = buffer.getShort(2) & 0xFFFF;
        int end = Math.min(buffer.getInt(4), table.length);
        for (int chunk = headerSize; chunk + 8 <= end; ) {
            int type = buffer.getShort(chunk) & 0xFFFF;
            int size = buffer.getInt(chunk + 4);
            if (size <= 0) break;
            if (type == RES_TABLE_PACKAGE_TYPE) rewritePackage(buffer, chunk, size, light, dark);
            chunk += size;
        }
    }

    private static void rewritePackage(ByteBuffer buffer, int start, int size, int[] light, int[] dark) {
        int headerSize = buffer.getShort(start + 2) & 0xFFFF;
        for (int chunk = start + headerSize; chunk + 8 <= start + size; ) {
            int type = buffer.getShort(chunk) & 0xFFFF;
            int chunkSize = buffer.getInt(chunk + 4);
            if (chunkSize <= 0) break;
            if (type == RES_TABLE_TYPE_TYPE) rewriteType(buffer, chunk, light, dark);
            chunk += chunkSize;
        }
    }

    private static void rewriteType(ByteBuffer buffer, int chunk, int[] light, int[] dark) {
        int headerSize = buffer.getShort(chunk + 2) & 0xFFFF;
        int entryCount = buffer.getInt(chunk + 12);
        int entriesStart = buffer.getInt(chunk + 16);
        int config = chunk + 20;
        boolean night = (buffer.get(config + 29) & UI_MODE_NIGHT_MASK) == UI_MODE_NIGHT_YES;
        int[] colors = night ? dark : light;
        for (int i = 0; i < entryCount; i++) {
            int offset = buffer.getInt(chunk + headerSize + 4 * i);
            if (offset == -1) continue;
            int entry = chunk + entriesStart + offset;
            int entrySize = buffer.getShort(entry) & 0xFFFF;
            int flags = buffer.getShort(entry + 2) & 0xFFFF;
            if ((flags & 0x0001) != 0) continue; // FLAG_COMPLEX: no single value.
            int value = entry + entrySize;
            int dataType = buffer.get(value + 3) & 0xFF;
            int data = buffer.getInt(value + 4);
            int index = data - Palette.FIRST_ID;
            if (dataType != TYPE_REFERENCE || index < 0 || index >= colors.length || colors[index] == 0) continue;
            buffer.put(value + 3, (byte) TYPE_INT_COLOR_ARGB8);
            buffer.putInt(value + 4, colors[index]);
        }
    }

    // endregion
}
