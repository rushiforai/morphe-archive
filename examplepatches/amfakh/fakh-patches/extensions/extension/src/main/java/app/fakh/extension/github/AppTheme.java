/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.github;

import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.content.res.loader.ResourcesLoader;
import android.content.res.loader.ResourcesProvider;
import android.os.Build;
import android.os.ParcelFileDescriptor;
import android.graphics.Color;
import android.util.Log;
import android.util.TypedValue;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Colors the app with a VS Code color theme, one per mode, the way Material You colors it with the wallpaper: every
 * system color Material You reads (accent tones, neutral tones, surface roles) becomes a tone of the theme instead.
 *
 * Compose reads them through {@link MaterialYou}. XML resources are rebuilt on the phone: a resource table loaded on
 * top of the app's own with a {@link ResourcesLoader} gives each color that Material You points at a system color the
 * theme's tone. Its entries carry the night qualifier of their mode and the phone's own SDK level, which is more
 * specific than the app's entries. Pitch black has its own table that goes on top of this one.
 */
public final class AppTheme {
    private static final String TAG = "FakhPatches";
    private static final Pattern PALETTE = Pattern.compile("system_(accent|neutral)([123])_(\\d+)");

    /** The dark canvas and cards, which the resource patch also lists for its {@code notlong} entries. */
    private static final String[] BLACK_SURFACES = {
            "appBackground", "backgroundPrimary", "backgroundSecondary", "gradientHeaderBackgroundStart",
    };

    private static ResourcesLoader loader;
    private static boolean built;
    /** AMOLED black's colors, which no theme choice changes, once built. */
    private static ResourcesLoader black;
    /** The theme of light and dark mode, once read. */
    private static CodeThemes.Theme[] themes;

    private AppTheme() {
    }

    /**
     * The theme that colors a mode, or null when Material You or GitHub's colors do. Read once per process, as the
     * rest of the colors are: a change waits for a restart.
     */
    static synchronized CodeThemes.Theme theme(boolean dark) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return null;
        if (themes == null) {
            themes = new CodeThemes.Theme[2];
            for (int mode = 0; mode < 2; mode++) {
                try {
                    themes[mode] = CodeThemes.chosen(mode == 1);
                } catch (RuntimeException e) {
                    themes[mode] = null;
                }
            }
        }
        return themes[dark ? 1 : 0];
    }

    /** Forgets the themes and the colors built from them, so the next screen reads the choices again. */
    static synchronized void reset() {
        themes = null;
        built = false;
        loader = null;
    }

    /**
     * Adds AMOLED black's and the themes' XML colors to a context's resources. Black is loaded too because a phone
     * can leave out the {@code notlong} override that picks the resource patch's entries.
     *
     * @param context    The context an activity is attached with, whose round qualifier is still off.
     * @param pitchBlack Whether AMOLED black is on.
     */
    static void install(Context context, boolean pitchBlack) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return;
        Resources resources = context.getResources();
        ResourcesLoader colors = loader(context);
        if (colors != null) resources.addLoaders(colors);
        ResourcesLoader surfaces = black(context);
        if (surfaces == null) return;
        // The later loader wins, so black goes back on top of the theme.
        resources.removeLoaders(surfaces);
        if (pitchBlack) resources.addLoaders(surfaces);
    }

    /** The loader of the dark surfaces in black, built once per process; null when it can't be built. */
    private static synchronized ResourcesLoader black(Context context) {
        if (black != null) return black;
        Map<Integer, Integer> colors = new TreeMap<>();
        for (String name : BLACK_SURFACES) {
            int id = context.getResources().getIdentifier(name, "color", context.getPackageName());
            if (id != 0) colors.put(id, Color.BLACK);
        }
        if (!colors.isEmpty()) {
            black = load(context, "fakh_black.arsc", Collections.singletonMap(true, colors));
        }
        return black;
    }

    /** The loader of both modes' colors, built once per process; null without a theme. */
    private static synchronized ResourcesLoader loader(Context context) {
        if (built) return loader;
        built = true;
        Map<Boolean, Map<Integer, Integer>> modes = new TreeMap<>();
        for (boolean dark : new boolean[]{false, true}) {
            CodeThemes.Theme theme = theme(dark);
            if (theme == null) continue;
            Map<Integer, Integer> colors = resourceColors(context, theme, dark);
            if (!colors.isEmpty()) modes.put(dark, colors);
        }
        if (!modes.isEmpty()) loader = load(context, "fakh_theme.arsc", modes);
        return loader;
    }

    /** Writes a color table to the cache and loads it; null when that fails. */
    private static ResourcesLoader load(Context context, String name, Map<Boolean, Map<Integer, Integer>> modes) {
        try {
            File table = new File(context.getCacheDir(), name);
            try (OutputStream out = new FileOutputStream(table)) {
                out.write(table(context.getPackageName(), modes));
            }
            try (ParcelFileDescriptor descriptor = ParcelFileDescriptor.open(table, ParcelFileDescriptor.MODE_READ_ONLY)) {
                ResourcesLoader created = new ResourcesLoader();
                created.addProvider(ResourcesProvider.loadFromTable(descriptor, null));
                return created;
            }
        } catch (IOException | RuntimeException e) {
            Log.w(TAG, "App theme", e);
            return null;
        }
    }

    /**
     * The app's colors that Material You points at a system color in a mode, each with the theme's tone of it. The
     * Material You entries are read unresolved from a context that forces the round qualifier on.
     */
    private static Map<Integer, Integer> resourceColors(Context context, CodeThemes.Theme theme, boolean dark) {
        Map<Integer, Integer> colors = new TreeMap<>();
        Resources own = context.getResources();
        int anchor = own.getIdentifier("textPrimary", "color", context.getPackageName());
        if (anchor == 0) return colors;
        Configuration config = new Configuration(own.getConfiguration());
        config.screenLayout = (config.screenLayout & ~(Configuration.SCREENLAYOUT_ROUND_MASK
                | Configuration.SCREENLAYOUT_LONG_MASK)) | Configuration.SCREENLAYOUT_ROUND_YES
                | Configuration.SCREENLAYOUT_LONG_YES;
        config.uiMode = (config.uiMode & ~Configuration.UI_MODE_NIGHT_MASK)
                | (dark ? Configuration.UI_MODE_NIGHT_YES : Configuration.UI_MODE_NIGHT_NO);
        Resources round = context.createConfigurationContext(config).getResources();
        TypedValue value = new TypedValue();
        int type = anchor & 0xFFFF0000;
        for (int entry = 0, misses = 0; entry < 0x10000 && misses < 64; entry++) {
            try {
                round.getValue(type | entry, value, false);
                misses = 0;
            } catch (Resources.NotFoundException e) {
                misses++;
                continue;
            }
            if (value.type != TypedValue.TYPE_REFERENCE || value.data >>> 24 != 0x01) continue;
            String name;
            try {
                name = round.getResourceEntryName(value.data);
            } catch (Resources.NotFoundException e) {
                continue;
            }
            Integer tone = tone(theme, name);
            if (tone != null) colors.put(type | entry, tone);
        }
        return colors;
    }

    /**
     * The theme's color for a system color Material You uses: an accent or neutral tone of the theme's accent or
     * background at the tone's lightness, or a surface role as the background with a little of the text over it.
     *
     * @param name The system color's resource name, such as {@code system_accent1_600}.
     * @return The color, or null for a system color this does not know.
     */
    static Integer tone(CodeThemes.Theme theme, String name) {
        if (name.startsWith("system_surface") || name.startsWith("system_background")) {
            int percent = name.contains("container_highest") ? 12 : name.contains("container_high") ? 8
                    : name.contains("container_low") ? 3 : name.contains("container") ? 5
                    : name.contains("bright") ? 10 : 0;
            return blend(theme.background, theme.foreground, percent);
        }
        Matcher match = PALETTE.matcher(name);
        if (!match.matches()) return null;
        boolean accent = match.group(1).equals("accent");
        float[] hsl = hsl(accent ? theme.accent : theme.background);
        if (!accent) hsl[1] = Math.min(hsl[1], 0.25f);
        hsl[2] = 1f - Integer.parseInt(match.group(3)) / 1000f;
        return color(hsl);
    }

    /** The theme's color for a system color resource of Material You, or null when it is none of those. */
    static Integer tone(Context context, CodeThemes.Theme theme, int id) {
        try {
            return tone(theme, context.getResources().getResourceEntryName(id));
        } catch (Resources.NotFoundException e) {
            return null;
        }
    }

    /** [base] with [percent] of [over] over it. */
    private static int blend(int base, int over, int percent) {
        return 0xFF000000
                | ((Color.red(base) * (100 - percent) + Color.red(over) * percent) / 100) << 16
                | ((Color.green(base) * (100 - percent) + Color.green(over) * percent) / 100) << 8
                | ((Color.blue(base) * (100 - percent) + Color.blue(over) * percent) / 100);
    }

    /** The hue (0 to 360), saturation and lightness of a color. */
    private static float[] hsl(int color) {
        float r = Color.red(color) / 255f;
        float g = Color.green(color) / 255f;
        float b = Color.blue(color) / 255f;
        float max = Math.max(r, Math.max(g, b));
        float min = Math.min(r, Math.min(g, b));
        float lightness = (max + min) / 2;
        float delta = max - min;
        if (delta == 0) return new float[]{0, 0, lightness};
        float saturation = delta / (1 - Math.abs(2 * lightness - 1));
        float hue = max == r ? ((g - b) / delta) % 6 : max == g ? (b - r) / delta + 2 : (r - g) / delta + 4;
        return new float[]{(hue * 60 + 360) % 360, Math.min(1, saturation), lightness};
    }

    /** The opaque color of a hue, saturation and lightness. */
    private static int color(float[] hsl) {
        float chroma = (1 - Math.abs(2 * hsl[2] - 1)) * hsl[1];
        float x = chroma * (1 - Math.abs((hsl[0] / 60) % 2 - 1));
        float m = hsl[2] - chroma / 2;
        float[][] sectors = {{chroma, x, 0}, {x, chroma, 0}, {0, chroma, x}, {0, x, chroma}, {x, 0, chroma}, {chroma, 0, x}};
        float[] rgb = sectors[(int) (hsl[0] / 60) % 6];
        return Color.rgb(Math.round((rgb[0] + m) * 255), Math.round((rgb[1] + m) * 255), Math.round((rgb[2] + m) * 255));
    }

    /**
     * A resource table with one package and its color type, holding the colors of each mode under that mode's
     * configuration.
     *
     * @param packageName The app's package, whose id the resources share.
     * @param modes       For dark mode and light mode, the color of each resource id, all of one package and type.
     */
    static byte[] table(String packageName, Map<Boolean, Map<Integer, Integer>> modes) {
        Map<Integer, Integer> all = new TreeMap<>();
        for (Map<Integer, Integer> colors : modes.values()) all.putAll(colors);
        int first = all.keySet().iterator().next();
        int packageId = first >>> 24;
        int typeId = (first >> 16) & 0xFF;
        int entryCount = 0;
        for (int id : all.keySet()) entryCount = Math.max(entryCount, (id & 0xFFFF) + 1);

        List<String> typeNames = new ArrayList<>();
        for (int i = 1; i <= typeId; i++) typeNames.add(i == typeId ? "color" : "t" + i);
        List<Integer> ids = new ArrayList<>(all.keySet());
        List<String> keys = new ArrayList<>();
        for (int id : ids) keys.add("c" + Integer.toHexString(id));
        byte[] typeStrings = stringPool(typeNames);
        byte[] keyStrings = stringPool(keys);

        // The type spec: one flags word per entry.
        ByteBuffer spec = buffer(16 + 4 * entryCount);
        spec.putShort((short) 0x0202).putShort((short) 16).putInt(16 + 4 * entryCount);
        spec.put((byte) typeId).put((byte) 0).putShort((short) 0).putInt(entryCount);

        ByteArrayOutputStream types = new ByteArrayOutputStream();
        for (Map.Entry<Boolean, Map<Integer, Integer>> mode : modes.entrySet()) {
            byte[] type = type(typeId, entryCount, ids, mode.getValue(), mode.getKey());
            types.write(type, 0, type.length);
        }

        int packageHeader = 288;
        int packageSize = packageHeader + typeStrings.length + keyStrings.length + spec.capacity() + types.size();
        ByteBuffer pkg = buffer(packageHeader);
        pkg.putShort((short) 0x0200).putShort((short) packageHeader).putInt(packageSize).putInt(packageId);
        char[] name = new char[128];
        packageName.getChars(0, Math.min(127, packageName.length()), name, 0);
        for (char c : name) pkg.putChar(c);
        pkg.putInt(packageHeader).putInt(0).putInt(packageHeader + typeStrings.length).putInt(0).putInt(0);

        byte[] globalStrings = stringPool(new ArrayList<>());
        int tableSize = 12 + globalStrings.length + packageSize;
        ByteBuffer table = buffer(12);
        table.putShort((short) 0x0002).putShort((short) 12).putInt(tableSize).putInt(1);

        ByteArrayOutputStream out = new ByteArrayOutputStream(tableSize);
        for (byte[] part : new byte[][]{table.array(), globalStrings, pkg.array(), typeStrings, keyStrings,
                spec.array(), types.toByteArray()}) {
            out.write(part, 0, part.length);
        }
        return out.toByteArray();
    }

    /**
     * The type chunk of one mode: a header with the configuration, an offset per entry, then the entries.
     *
     * @param ids The ids of every entry of the table, whose places are the indexes of their key names.
     */
    private static byte[] type(int typeId, int entryCount, List<Integer> ids, Map<Integer, Integer> colors,
            boolean night) {
        int headerSize = 20 + 64;
        int typeSize = headerSize + 4 * entryCount + colors.size() * 16;
        ByteBuffer type = buffer(typeSize);
        type.putShort((short) 0x0201).putShort((short) headerSize).putInt(typeSize);
        type.put((byte) typeId).put((byte) 0).putShort((short) 0).putInt(entryCount)
                .putInt(headerSize + 4 * entryCount);
        byte[] config = new byte[64];
        ByteBuffer.wrap(config).order(ByteOrder.LITTLE_ENDIAN).putInt(0, 64)
                .putShort(24, (short) Build.VERSION.SDK_INT)
                .put(29, (byte) (night ? Configuration.UI_MODE_NIGHT_YES : Configuration.UI_MODE_NIGHT_NO));
        type.put(config);
        int[] offsets = new int[entryCount];
        java.util.Arrays.fill(offsets, -1);
        int index = 0;
        for (int id : colors.keySet()) offsets[id & 0xFFFF] = 16 * index++;
        for (int offset : offsets) type.putInt(offset);
        for (Map.Entry<Integer, Integer> color : colors.entrySet()) {
            type.putShort((short) 8).putShort((short) 0).putInt(ids.indexOf(color.getKey()));
            type.putShort((short) 8).put((byte) 0).put((byte) 0x1c).putInt(color.getValue());
        }
        return type.array();
    }

    /** A UTF-16 string pool of [strings], padded to four bytes. */
    private static byte[] stringPool(List<String> strings) {
        ByteArrayOutputStream data = new ByteArrayOutputStream();
        int[] offsets = new int[strings.size()];
        for (int i = 0; i < strings.size(); i++) {
            offsets[i] = data.size();
            byte[] chars = strings.get(i).getBytes(StandardCharsets.UTF_16LE);
            int length = strings.get(i).length();
            data.write(length & 0xFF);
            data.write(length >> 8);
            data.write(chars, 0, chars.length);
            data.write(0);
            data.write(0);
        }
        while (data.size() % 4 != 0) data.write(0);
        int header = 28;
        int stringsStart = strings.isEmpty() ? 0 : header + 4 * strings.size();
        int size = header + 4 * strings.size() + data.size();
        ByteBuffer pool = buffer(size);
        pool.putShort((short) 0x0001).putShort((short) header).putInt(size).putInt(strings.size()).putInt(0)
                .putInt(0).putInt(stringsStart).putInt(0);
        for (int offset : offsets) pool.putInt(offset);
        pool.put(data.toByteArray());
        return pool.array();
    }

    private static ByteBuffer buffer(int size) {
        return ByteBuffer.allocate(size).order(ByteOrder.LITTLE_ENDIAN);
    }
}
