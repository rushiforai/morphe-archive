package dev.filmcraft.extension.neofilm;

import java.lang.reflect.Constructor;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;

/** Adapts original FilmCraft grades to NeoFilm 1.6.5's stock and LUT models. */
public final class ColorLabCatalog {
    private static final String FILM = "com.zerodev.neofilm.data.film.";
    private static final int SIZE = 17;
    private static final EnumMap<ColorLab.Look, String> stockNames = new EnumMap<>(ColorLab.Look.class);
    private static final String[] CODES = {"", "AD", "RG", "SJ", "DP", "SS"};
    private static final EnumMap<ColorLab.Look, Object> stocks = new EnumMap<>(ColorLab.Look.class);
    private static final EnumMap<ColorLab.Look, String> registered = new EnumMap<>(ColorLab.Look.class);

    private static boolean unavailable;
    private static final java.util.Set<Object> createdStocks =
        java.util.Collections.newSetFromMap(new java.util.WeakHashMap<Object, Boolean>());

    private static void incompatible(Exception error) {
        if (!unavailable) android.util.Log.e("FilmCraft", "Native Color Lab is unavailable on this build", error);
        unavailable = true;
    }

    private ColorLabCatalog() {}

    private static Object singleton(Class<?> type) throws ReflectiveOperationException {
        return type.getField("INSTANCE").get(null);
    }

    static Object original() throws ReflectiveOperationException {
        Class<?> presets = Class.forName(FILM + "FilmPresets");
        return presets.getMethod("getORIGINAL_FILM_STOCK").invoke(singleton(presets));
    }

    private static Object stock(ColorLab.Look look) throws ReflectiveOperationException {
        Object cached = stocks.get(look);
        ColorLab.Settings grade = grade(look);
        String name = fileName(grade);
        if (cached != null && name.equals(stockNames.get(look))) return cached;
        Object base = original();
        Class<?> type = base.getClass();
        Class<?> recipe = Class.forName(FILM + "CustomRecipe");
        for (Constructor<?> ctor : type.getConstructors()) {
            Class<?>[] args = ctor.getParameterTypes();
            if (args.length != 17 || args[7] != long.class || args[8] != float[].class || args[10] != recipe) continue;
            cached = ctor.newInstance(look.stockId(), look.label, look.label, "", "", "FilmCraft", look.label,
                ((long) ColorLab.swatch(grade)) << 32, new float[]{1,0,0,0,0, 0,1,0,0,0, 0,0,1,0,0, 0,0,0,1,0},
                CODES[look.ordinal()], type.getMethod("getDefaultRecipe").invoke(base), false, false,
                null, null, name, null);
            stockNames.put(look, name);
            stocks.put(look, cached);
            createdStocks.add(cached);
            return cached;
        }
        throw new NoSuchMethodException("FilmStockItem constructor");
    }

    private static String fileName(ColorLab.Settings grade) {
        return grade.look.stockId() + "_" + grade.strength + "_" + grade.warmth + "_" + grade.fade + ".cube";
    }

    private static ColorLab.Settings grade(ColorLab.Look look) {
        ColorLab.Settings controls = NeoFilmPrefs.getColorLab();
        return new ColorLab.Settings(look, NeoFilmPrefs.isColorLabEnabled() ? controls.strength : 0,
            controls.warmth, controls.fade);
    }

    private static Object filmCraftMood;

    public static Object[] registerMood(Object[] existing, Object mood) {
        Object[] all = java.util.Arrays.copyOf(existing, existing.length + 1);
        all[existing.length] = mood;
        filmCraftMood = mood;
        return all;
    }

    public static synchronized List<?> availableMoods(List<?> nativeMoods) {
        if (unavailable || !NeoFilmPrefs.showColorLabStocks() || nativeMoods.contains(filmCraftMood)) return nativeMoods;
        List<Object> moods = new ArrayList<>(nativeMoods);
        moods.add(filmCraftMood);
        return moods;
    }

    public static synchronized Object moodFor(Object stock) {
        return createdStocks.contains(stock) ? filmCraftMood : null;
    }

    public static synchronized List<?> append(List<?> official) {
        return withStocks(official, NeoFilmPrefs.isColorLabEnabled());
    }

    public static synchronized List<?> pickerStocks(List<?> input) {
        return withStocks(input, NeoFilmPrefs.showColorLabStocks());
    }

    private static List<?> withStocks(List<?> input, boolean visible) {
        if (visible && !unavailable) {
            try {
                for (ColorLab.Look look : ColorLab.Look.values()) {
                    if (look != ColorLab.Look.OFF) stock(look);
                }
            } catch (ReflectiveOperationException | RuntimeException e) {
                incompatible(e);
            }
        }
        boolean show = visible && !unavailable;
        List<Object> result = new ArrayList<>(input.size() + stocks.size());
        for (Object item : input) {
            if (!createdStocks.contains(item)) result.add(item);
        }
        if (show) result.addAll(stocks.values());
        return result.equals(input) ? input : result;
    }

    public static synchronized Object find(String id) {
        for (ColorLab.Look look : ColorLab.Look.values()) {
            if (look == ColorLab.Look.OFF || !(look.stockId().equalsIgnoreCase(id) || look.label.equalsIgnoreCase(id))) continue;
            try {
                return NeoFilmPrefs.isColorLabEnabled() && !unavailable ? stock(look) : original();
            } catch (ReflectiveOperationException e) {
                incompatible(e);
                return null;
            }
        }
        return null;
    }

    public static synchronized String lut(String id) {
        ColorLab.Look look = ColorLab.Look.fromStock(id);
        if (look == ColorLab.Look.OFF || unavailable) return null;
        ColorLab.Settings grade = grade(look);
        String name = fileName(grade);
        String previous = registered.get(look);
        if (name.equals(previous)) return name;
        try {
            Class<?> manager = Class.forName(FILM + "lut3d.Lut3DManager");
            Object instance = singleton(manager);
            Object data = buildCube(Class.forName(FILM + "lut3d.CubeLutData"), grade);
            if (previous != null) manager.getMethod("evictByName", String.class).invoke(instance, previous);
            manager.getMethod("putPreparsedLutData", String.class, data.getClass()).invoke(instance, name, data);
            registered.put(look, name);
            return name;
        } catch (ReflectiveOperationException | RuntimeException e) {
            incompatible(e);
            return null;
        }
    }

    static Object buildCube(Class<?> type, ColorLab.Settings settings) throws ReflectiveOperationException {
        Constructor<?> ctor = type.getConstructor(int.class, float[].class, float[].class, float[].class, ByteBuffer.class);
        int[] pixels = ColorLab.sampleCube(settings, SIZE);
        float[] cpu = new float[pixels.length * 4];
        ByteBuffer gpu = ByteBuffer.allocateDirect(pixels.length * 8).order(ByteOrder.nativeOrder());
        for (int i = 0; i < pixels.length; i++) {
            for (int c = 0; c < 3; c++) {
                float value = channel(pixels[i], c);
                cpu[i * 4 + c] = value;
                gpu.putShort(android.util.Half.toHalf(value));
            }
            cpu[i * 4 + 3] = 1f;
            gpu.putShort((short) 0x3c00);
        }
        gpu.flip();
        return ctor.newInstance(SIZE, new float[]{0, 0, 0}, new float[]{1, 1, 1}, cpu, gpu);
    }

    private static float channel(int argb, int channel) {
        return ((argb >>> (16 - channel * 8)) & 255) / 255f;
    }
}
