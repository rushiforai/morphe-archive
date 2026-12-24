package io.github.forsigh.waze.extension.audioapps.settings;

import android.content.Context;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;

/**
 * Rewrites Waze's skin palettes at runtime from the theme picked in Forsigh Patches.
 *
 * <p>The build-time Theme row bakes one palette into the APK. This hook is the other half: the
 * patch installs the same two seams (the {@code loadSkinJNI} bridge and the resource extractor's
 * copy loop) but calls here instead, and this class decides which palette to substitute by reading
 * {@code map_day} / {@code map_night} from the settings store. Skins are read while Waze starts, so
 * a change needs the restart the panel already offers.
 *
 * <p>Every substitution matches only stock values, so it is idempotent: an already-themed buffer
 * passes through untouched, and a future Waze build that renames a stock value simply degrades that
 * key to stock instead of crashing.
 */
public final class MapThemeHook {

    public static final String KEY_DAY = "map_day";
    public static final String KEY_NIGHT = "map_night";
    public static final String STOCK = "Stock";

    private static final Map<String, Map<String, String>> THEMES = new LinkedHashMap<>();
    private static final Map<String, String> STOCK_NIGHT = new HashMap<>();
    private static final Map<String, String> STOCK_NIGHT_EDITOR = new HashMap<>();
    private static final Map<String, String> STOCK_DAY = new HashMap<>();
    private static final Map<String, String> STOCK_DAY_EDITOR = new HashMap<>();
    private static final Map<String, List<String[]>> PAIRS = new HashMap<>();

    private static void put(Map<String, String> map, String key, String value) {
        map.put(key, value);
    }

    /** Flat alternating key/value list, so the table stays one line per theme. */
    private static void put(Map<String, Map<String, String>> ignored, String name, String[] flat) {
        LinkedHashMap<String, String> theme = new LinkedHashMap<>();
        for (int i = 0; i + 1 < flat.length; i += 2) {
            theme.put(flat[i], flat[i + 1]);
        }
        THEMES.put(name, theme);
    }

    static {
        put(STOCK_NIGHT, "map_background", "272E3A");
        put(STOCK_NIGHT, "freeways", "799ABA");
        put(STOCK_NIGHT, "primary", "54718C");
        put(STOCK_NIGHT, "secondary", "3F5871");
        put(STOCK_NIGHT, "highways", "3F5871");
        put(STOCK_NIGHT, "street", "3F5871");

        put(STOCK_NIGHT_EDITOR, "map_background", "272E3A");
        put(STOCK_NIGHT_EDITOR, "freeways", "8F5D9F");
        put(STOCK_NIGHT_EDITOR, "primary", "1987AB");
        put(STOCK_NIGHT_EDITOR, "secondary", "0B7039");
        put(STOCK_NIGHT_EDITOR, "highways", "9C9B35");
        put(STOCK_NIGHT_EDITOR, "street", "3F5871");

        put(STOCK_DAY, "map_background", "FAFCFA");
        put(STOCK_DAY, "freeways", "8D949B");
        put(STOCK_DAY, "primary", "A6ADB3");
        put(STOCK_DAY, "secondary", "C6CBCF");
        put(STOCK_DAY, "highways", "BABFC4");
        put(STOCK_DAY, "street", "D2D7DB");

        put(STOCK_DAY_EDITOR, "map_background", "FAFCFA");
        put(STOCK_DAY_EDITOR, "freeways", "CA9DFA");
        put(STOCK_DAY_EDITOR, "primary", "33CCFF");
        put(STOCK_DAY_EDITOR, "secondary", "71EB96");
        put(STOCK_DAY_EDITOR, "highways", "FDEC7B");
        put(STOCK_DAY_EDITOR, "street", "D2D7DB");
    }

    static {
        Map<String, Map<String, String>> map = null;
            put(map, "AMOLED", new String[]{"map_background", "000000"});
            put(map, "AMOLED Pop", new String[]{"map_background", "000000", "freeways", "8BB1D6", "primary", "6182A1", "secondary", "486582", "highways", "486582", "street", "486582"});
            put(map, "AMOLED Carbon", new String[]{"map_background", "000000", "freeways", "ECEFF2", "primary", "B4BAC0", "secondary", "6E757C", "highways", "6E757C", "street", "6E757C"});
            put(map, "AMOLED Purple", new String[]{"map_background", "000000", "freeways", "CA9DFA", "primary", "A173E8", "secondary", "6F4CC0", "highways", "6F4CC0", "street", "6F4CC0"});
            put(map, "AMOLED Emerald", new String[]{"map_background", "000000", "freeways", "7DE3A0", "primary", "4CC47A", "secondary", "2F9A55", "highways", "2F9A55", "street", "2F9A55"});
            put(map, "AMOLED Blue", new String[]{"map_background", "000000", "freeways", "9CC8FF", "primary", "6AA4F0", "secondary", "4A7DC8", "highways", "4A7DC8", "street", "4A7DC8"});
            put(map, "AMOLED Amber", new String[]{"map_background", "000000", "freeways", "E9B85E", "primary", "C8923F", "secondary", "9A7030", "highways", "9A7030", "street", "9A7030"});
            put(map, "AMOLED Lilac", new String[]{"map_background", "000000", "freeways", "F0D9FF", "primary", "D3B0FF", "secondary", "A683E8", "highways", "A683E8", "street", "A683E8"});
            put(map, "AMOLED Mint", new String[]{"map_background", "000000", "freeways", "C8FFE0", "primary", "9AF0C0", "secondary", "6FC79A", "highways", "6FC79A", "street", "6FC79A"});
            put(map, "AMOLED Ice", new String[]{"map_background", "000000", "freeways", "D6ECFF", "primary", "A9CDFF", "secondary", "7FA8E0", "highways", "7FA8E0", "street", "7FA8E0"});
            put(map, "AMOLED Peach", new String[]{"map_background", "000000", "freeways", "FFD9C2", "primary", "FFB894", "secondary", "D98F6B", "highways", "D98F6B", "street", "D98F6B"});
            put(map, "AMOLED Rose", new String[]{"map_background", "000000", "freeways", "FFD6E6", "primary", "FFA3C6", "secondary", "D96E9B", "highways", "D96E9B", "street", "D96E9B"});
            put(map, "AMOLED Copper", new String[]{"map_background", "000000", "freeways", "FFDCB8", "primary", "E8A063", "secondary", "C0824E", "highways", "C0824E", "street", "C0824E"});
            put(map, "AMOLED Lime", new String[]{"map_background", "000000", "freeways", "EBFFC2", "primary", "C2EE72", "secondary", "86B838", "highways", "86B838", "street", "86B838"});
            put(map, "AMOLED Sand", new String[]{"map_background", "000000", "freeways", "FFF0D6", "primary", "E2C89A", "secondary", "B99A63", "highways", "B99A63", "street", "B99A63"});
            put(map, "AMOLED Steel", new String[]{"map_background", "000000", "freeways", "E4F0FF", "primary", "B4C8DE", "secondary", "849CB6", "highways", "849CB6", "street", "849CB6"});
            put(map, "Dark Purple", new String[]{"map_background", "272E3A", "freeways", "B18CFF", "primary", "8E63E8", "secondary", "6A47B8", "highways", "6A47B8", "street", "6A47B8"});
            put(map, "Dark Emerald", new String[]{"map_background", "272E3A", "freeways", "6FD695", "primary", "3FB868", "secondary", "2A8148", "highways", "2A8148", "street", "2A8148"});
            put(map, "Dark Blue", new String[]{"map_background", "272E3A", "freeways", "6FA8F5", "primary", "4A7FD4", "secondary", "3560A8", "highways", "3560A8", "street", "3560A8"});
            put(map, "Dark Amber", new String[]{"map_background", "272E3A", "freeways", "E0A94F", "primary", "C08737", "secondary", "8F6426", "highways", "8F6426", "street", "8F6426"});
            put(map, "Paper", new String[]{"map_background", "F5EFE2", "freeways", "8A6B42", "primary", "A5865B", "secondary", "C0AF92", "highways", "C0AF92", "street", "C0AF92"});
            put(map, "Lavender", new String[]{"map_background", "F3F0FA", "freeways", "7E5BD0", "primary", "9B7BDD", "secondary", "BCA6EA", "highways", "BCA6EA", "street", "BCA6EA"});
            put(map, "Mint", new String[]{"map_background", "EFF6F0", "freeways", "3E9A63", "primary", "5FB381", "secondary", "93CDA9", "highways", "93CDA9", "street", "93CDA9"});
            put(map, "Coastal", new String[]{"map_background", "ECF3FA", "freeways", "3E7BC9", "primary", "6494D4", "secondary", "9DBEE6", "highways", "9DBEE6", "street", "9DBEE6"});
    }

    /** The label family, day canvas -> night labels. */
    private static final String[][] DAY_TEXT_TO_NIGHT = {
        {"labels = rgb(0x787878)", "labels = rgb(0xCADADC)"},
        {"labels_strong = rgb(0x565C61)", "labels_strong = rgb(0xD2E2E4)"},
        {"labels_bgcolor = rgb(0xffffff)", "labels_bgcolor = rgba(0x091421bf)"},
        {"oneWay = rgba(0x55555566)", "oneWay = rgba(0xffffff44)"},
        {"label_station = rgb(0x8E9496)", "label_station = rgb(0x97B8D8)"},
        {"label_cities = rgb(0x3D4B52)", "label_cities = rgb(0xB9C5D3)"},
        {"label_vegetation = rgb(0x118742)", "label_vegetation = rgb(0x7CDA98)"},
        {"label_water = rgb(0x1360A7)", "label_water = rgb(0x80DDFF)"},
        {"label_generic_event = rgb(0xA84600)", "label_generic_event = rgb(0xFFC400)"},
        {"label_outline_generic_event = rgb(0xFFFFFF)", "label_outline_generic_event = rgb(0x202124)"},
        {"ad_labels_color = rgb(0x565C61)", "ad_labels_color = rgb(0xD2E2E4)"},
        {"ad_labels_outline_color = rgb(0xffffff)", "ad_labels_outline_color = rgba(0x091421bf)"},
    };

    /** The same family, night canvas -> day labels. */
    private static final String[][] NIGHT_TEXT_TO_DAY = {
        {"labels = rgb(0xCADADC)", "labels = rgb(0x787878)"},
        {"labels_strong = rgb(0xD2E2E4)", "labels_strong = rgb(0x565C61)"},
        {"labels_bgcolor = rgba(0x091421bf)", "labels_bgcolor = rgb(0xffffff)"},
        {"oneWay = rgba(0xffffff44)", "oneWay = rgba(0x55555566)"},
        {"label_station = rgb(0x97B8D8)", "label_station = rgb(0x8E9496)"},
        {"label_cities = rgb(0xB9C5D3)", "label_cities = rgb(0x3D4B52)"},
        {"label_vegetation = rgb(0x7CDA98)", "label_vegetation = rgb(0x118742)"},
        {"label_water = rgb(0x80DDFF)", "label_water = rgb(0x1360A7)"},
        {"label_generic_event = rgb(0xFFC400)", "label_generic_event = rgb(0xA84600)"},
        {"label_outline_generic_event = rgb(0x202124)", "label_outline_generic_event = rgb(0xFFFFFF)"},
        {"ad_labels_color = rgb(0xD2E2E4)", "ad_labels_color = rgb(0x565C61)"},
        {"ad_labels_outline_color = rgba(0x091421bf)", "ad_labels_outline_color = rgb(0xffffff)"},
    };

    private MapThemeHook() {
    }

    /**
     * Rewrites the skins Waze has already extracted, before the map reads them.
     *
     * <p>Native code loads the extracted files directly - the {@code loadSkinJNI} bridge only sees
     * other resources - so the only lever at runtime is the file itself. A pristine copy is kept the
     * first time this runs; every launch then regenerates the file from that copy with the theme the
     * panel currently holds, which makes switching back to Stock work as well as switching themes.
     */
    public static synchronized void prepare(Context context) {
        try {
            if (!context.getPackageManager()
                    .getApplicationInfo(context.getPackageName(), android.content.pm.PackageManager.GET_META_DATA)
                    .metaData.getBoolean("io.github.forsigh.feature.map_theme")) {
                return;
            }
        } catch (Throwable ignored) {
            return;
        }
        try {
            File dataDir = context.getFilesDir() == null ? null : context.getFilesDir().getParentFile();
            if (dataDir == null) {
                return;
            }
            File skins = new File(new File(new File(dataDir, "waze"), "skins"), "default");
            File baseDir = context.getNoBackupFilesDir();
            if (baseDir == null) baseDir = context.getFilesDir();
            File pristineDir = new File(baseDir, "forsigh_skins");
            if (!pristineDir.exists() && !pristineDir.mkdirs()) {
                return;
            }
            String day = ForsighSettings.text(context, KEY_DAY, STOCK);
            String night = ForsighSettings.text(context, KEY_NIGHT, STOCK);
            boolean darkDay = !STOCK.equals(day) && THEMES.containsKey(day) && isDarkCanvas(day);
            boolean lightNight = !STOCK.equals(night) && THEMES.containsKey(night) && !isDarkCanvas(night);
            // Waze ships a second skin set under "experiment" and switches the map to it for an A/B
            // bucket; a device in that bucket reads experiment/, so a theme written only into the
            // top-level files never reaches the renderer there. Paint every set that exists.
            String[] sets = {"", "experiment"};
            for (String set : sets) {
                File dir = set.isEmpty() ? skins : new File(skins, set);
                if (!dir.isDirectory()) {
                    continue;
                }
                File pristine = new File(pristineDir, set.isEmpty() ? "" : set);
                rewrite(pristine, dir, "skin_values.day.lua", day, false);
                rewrite(pristine, dir, "skin_values.editor.day.lua", day, false);
                rewrite(pristine, dir, "skin_values.night.lua", night, true);
                rewrite(pristine, dir, "skin_values.editor.night.lua", night, true);
            }
            if (darkDay || lightNight) {
                android.util.Log.i("MapThemeHook", "skins prepared: day=" + day + " night=" + night);
            }
        } catch (Throwable t) {
            android.util.Log.w("MapThemeHook", "skins left untouched", t);
        }
    }

    /**
     * Replaces every palette a theme can paint with the value Waze ships for that key, so a file that
     * was captured while themed still yields a true stock skin.
     */
    private static String toStock(String text, String fileName) {
        java.util.Map<String, String> stock;
        if (fileName.endsWith("editor.day.lua")) {
            stock = STOCK_DAY_EDITOR;
        } else if (fileName.endsWith("editor.night.lua")) {
            stock = STOCK_NIGHT_EDITOR;
        } else if (fileName.endsWith("day.lua")) {
            stock = STOCK_DAY;
        } else {
            stock = STOCK_NIGHT;
        }
        // One pass over the file: a replace per theme colour meant ~300 full scans per file, which ran
        // past the 5 s input timeout when the picker called this on the main thread.
        java.util.regex.Matcher m = PALETTE_LINE.matcher(text);
        StringBuilder out = null;
        int last = 0;
        while (m.find()) {
            String key = m.group(1);
            String hex = m.group(2);
            String shipped = stock.get(key);
            java.util.Set<String> painted = THEME_COLOURS.get(key);
            if (shipped == null || painted == null || !painted.contains(hex)) {
                continue;
            }
            if (out == null) {
                out = new StringBuilder(text.length());
            }
            out.append(text, last, m.start(2)).append(shipped);
            last = m.end(2);
        }
        if (out == null) {
            return text;
        }
        return out.append(text, last, text.length()).toString();
    }

    private static final java.util.regex.Pattern PALETTE_LINE = java.util.regex.Pattern.compile(
            "(map_background|freeways|primary|secondary|highways|street) = rgb\\(0x([0-9A-Fa-f]{6})\\)");

    /** Every colour any theme paints, per key, as written in the catalogue and in lower case. */
    private static final Map<String, java.util.Set<String>> THEME_COLOURS = new HashMap<>();

    static {
        for (Map<String, String> wanted : THEMES.values()) {
            for (Map.Entry<String, String> entry : wanted.entrySet()) {
                java.util.Set<String> set = THEME_COLOURS.get(entry.getKey());
                if (set == null) {
                    set = new java.util.HashSet<>();
                    THEME_COLOURS.put(entry.getKey(), set);
                }
                set.add(entry.getValue());
                set.add(entry.getValue().toLowerCase(java.util.Locale.ROOT));
            }
        }
    }

    private static void rewrite(File pristineDir, File skinsDir, String name, String theme, boolean night) {
        try {
            File live = new File(skinsDir, name);
            if (!live.isFile()) {
                return;
            }
            if (!pristineDir.isDirectory() && !pristineDir.mkdirs()) {
                return;
            }
            File pristine = new File(pristineDir, name);
            if (!pristine.isFile()) {
                copy(live, pristine);
            }
            String original = read(pristine);
            if (original == null) {
                return;
            }
            // A "pristine" copy taken while an older build had already painted the skin would keep that
            // palette forever, so Stock could never come back and the panel would claim Stock while the
            // map stayed themed. Normalise every known theme colour back to the stock value on read.
            String stock = toStock(original, name);
            if (!stock.equals(original)) {
                write(pristine, stock);
                original = stock;
            }
            String text = original;
            if (theme != null && THEMES.containsKey(theme)) {
                for (String[] pair : pairs(theme, night)) {
                    text = text.replace(pair[0], pair[1]);
                }
            }
            String current = read(live);
            if (!text.equals(current)) {
                write(live, text);
            }
        } catch (Throwable t) {
            android.util.Log.w("MapThemeHook", "could not prepare " + name, t);
        }
    }

    private static String read(File file) {
        try {
            byte[] bytes = new byte[(int) file.length()];
            java.io.FileInputStream in = new java.io.FileInputStream(file);
            try {
                int read = 0;
                while (read < bytes.length) {
                    int step = in.read(bytes, read, bytes.length - read);
                    if (step < 0) {
                        break;
                    }
                    read += step;
                }
            } finally {
                in.close();
            }
            return new String(bytes, "UTF-8");
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** One writer at a time: the picker writes on a background thread while Waze may still read. */
    private static final Object WRITE_LOCK = new Object();

    private static void write(File file, String text) {
        // Temp file + rename, never truncate the live skin in place: Waze reads these files while it
        // draws, and a reader that opens the file mid-write would see a partial palette (blank map).
        synchronized (WRITE_LOCK) {
            File tmp = new File(file.getParentFile(), file.getName() + ".forsigh.tmp");
            java.io.FileOutputStream out = null;
            try {
                out = new java.io.FileOutputStream(tmp);
                out.write(text.getBytes("UTF-8"));
                out.flush();
                out.getFD().sync();
                out.close();
                out = null;
                if (!tmp.renameTo(file)) {
                    // Some app-private mounts refuse rename over an existing file; fall back to a
                    // direct write so the theme still lands, accepting the tiny truncation window.
                    java.io.FileOutputStream direct = new java.io.FileOutputStream(file);
                    try {
                        direct.write(text.getBytes("UTF-8"));
                    } finally {
                        direct.close();
                    }
                    tmp.delete();
                }
            } catch (Throwable ignored) {
            } finally {
                if (out != null) {
                    try {
                        out.close();
                    } catch (Throwable ignored) {
                    }
                }
                if (tmp.exists()) {
                    tmp.delete();
                }
            }
        }
    }

    private static void copy(File from, File to) {
        String text = read(from);
        if (text != null) {
            write(to, text);
        }
    }

    /** Theme names for the picker, in catalogue order. */
    public static List<String> names() {
        return new ArrayList<>(THEMES.keySet());
    }

    public static boolean isDarkCanvas(String theme) {
        Map<String, String> wanted = THEMES.get(theme);
        if (wanted == null) {
            return false;
        }
        String hex = wanted.get("map_background");
        if (hex == null || hex.length() < 6) {
            return false;
        }
        try {
            int r = Integer.parseInt(hex.substring(0, 2), 16);
            int g = Integer.parseInt(hex.substring(2, 4), 16);
            int b = Integer.parseInt(hex.substring(4, 6), 16);
            return (0.2126 * r + 0.7152 * g + 0.0722 * b) / 255.0 < 0.5;
        } catch (NumberFormatException ignored) {
            return false;
        }
    }

    /** loadSkinJNI seam: the bridge hands us the whole skin file. */
    public static byte[] apply(byte[] data, String assetName) {
        return transform(data, data == null ? 0 : data.length, assetName, STOCK, STOCK);
    }

    /**
     * loadSkinJNI seam with the build-time choice as the default: {@code defaults} is
     * {@code "<day>|<night>"}, so a build that baked a theme still works when the panel was never
     * touched, and a pick in the panel overrides it.
     */
    public static byte[] apply(byte[] data, String assetName, String defaults) {
        String[] split = split(defaults);
        return transform(data, data == null ? 0 : data.length, assetName, split[0], split[1]);
    }

    /** Extractor seam: rewrite the read bytes in place and report the new length. */
    public static int applyEntry(byte[] buffer, int length, ZipEntry entry) {
        return applyEntry(buffer, length, entry, STOCK + "|" + STOCK);
    }

    /** Extractor seam with the build-time choice as the default. */
    public static int applyEntry(byte[] buffer, int length, ZipEntry entry, String defaults) {
        if (buffer == null || entry == null) {
            return length;
        }
        String[] split = split(defaults);
        byte[] out = transform(buffer, length, entry.getName(), split[0], split[1]);
        if (out == null || out == buffer || out.length > buffer.length) {
            return length;
        }
        System.arraycopy(out, 0, buffer, 0, out.length);
        return out.length;
    }

    /** {@code "<day>|<night>"} -> {day, night}, any unknown half falling back to Stock. */
    private static String[] split(String defaults) {
        String day = STOCK;
        String night = STOCK;
        if (defaults != null) {
            int bar = defaults.indexOf('|');
            if (bar > 0) {
                day = defaults.substring(0, bar);
                night = defaults.substring(bar + 1);
            }
        }
        if (!THEMES.containsKey(day)) {
            day = STOCK;
        }
        if (!THEMES.containsKey(night)) {
            night = STOCK;
        }
        return new String[]{day, night};
    }

    private static byte[] transform(byte[] data, int length, String name, String dayDefault, String nightDefault) {
        try {
            if (data == null || name == null || length <= 0) {
                return data;
            }
            if (!name.contains("skin_values")) {
                return data;
            }
            boolean night = name.endsWith(".night.lua");
            boolean day = name.endsWith(".day.lua");
            if (!night && !day) {
                return data;
            }
            String theme = ForsighSettings.flagText(night ? KEY_NIGHT : KEY_DAY,
                    night ? nightDefault : dayDefault);
            if (theme == null || STOCK.equals(theme) || !THEMES.containsKey(theme)) {
                return data;
            }
            String text = new String(data, 0, length, "UTF-8");
            for (String[] pair : pairs(theme, night)) {
                text = text.replace(pair[0], pair[1]);
            }
            return text.getBytes("UTF-8");
        } catch (Throwable ignored) {
            // A skin we cannot rewrite must still load: hand back what Waze gave us.
            return data;
        }
    }

    private static synchronized List<String[]> pairs(String theme, boolean night) {
        String cacheKey = (night ? "n:" : "d:") + theme;
        List<String[]> cached = PAIRS.get(cacheKey);
        if (cached != null) {
            return cached;
        }
        Map<String, String> wanted = THEMES.get(theme);
        List<String[]> pairs = new ArrayList<>();
        if (wanted != null) {
            Map<String, String> driving = night ? STOCK_NIGHT : STOCK_DAY;
            Map<String, String> editor = night ? STOCK_NIGHT_EDITOR : STOCK_DAY_EDITOR;
            for (Map.Entry<String, String> entry : wanted.entrySet()) {
                String key = entry.getKey();
                String hex = entry.getValue();
                List<String> stocks = new ArrayList<>();
                add(stocks, driving.get(key));
                add(stocks, editor.get(key));
                for (String stock : stocks) {
                    if (stock.equalsIgnoreCase(hex)) {
                        continue;
                    }
                    pairs.add(new String[]{
                            key + " = rgb(0x" + stock + ")",
                            key + " = rgb(0x" + hex + ")",
                    });
                }
            }
            boolean dark = isDarkCanvas(theme);
            if (night && !dark) {
                for (String[] pair : NIGHT_TEXT_TO_DAY) {
                    pairs.add(pair);
                }
            } else if (!night && dark) {
                for (String[] pair : DAY_TEXT_TO_NIGHT) {
                    pairs.add(pair);
                }
            }
        }
        PAIRS.put(cacheKey, pairs);
        return pairs;
    }

    private static void add(List<String> list, String value) {
        if (value != null && !list.contains(value)) {
            list.add(value);
        }
    }
}
