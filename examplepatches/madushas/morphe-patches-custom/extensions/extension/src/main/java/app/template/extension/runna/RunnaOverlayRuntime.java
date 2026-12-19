package app.template.extension.runna;

import android.content.Context;
import android.content.res.Resources;
import android.util.Log;
import app.template.extension.shared.settings.MorpheSettings;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * Runtime overlay colours for Runna's React Native Skia {@code .skiasvg} assets.
 *
 * <p>Every bundled overlay reaches the renderer through
 * {@code com.shopify.reactnative.skia.PlatformContext.getJniStreamFromSource(String)},
 * which hands the raw resource bytes to {@code librnskia.so} (the native side looks
 * that method up by name, so it must keep its name and signature). The patched
 * wrapper calls {@link #recolour} to post-process those bytes: one funnel covers
 * all 54 overlays, and unlike the Hermes bundle the SVG tokens can be replaced
 * with any value.</p>
 *
 * <p>The table is picked in Morphe settings → Appearance → Overlay colours: a
 * global palette (presets, or the app theme colours) plus per-overlay overrides
 * for exact control. Every failure fails open — null → the stock bytes are
 * returned untouched.</p>
 */
public final class RunnaOverlayRuntime {
    /** Recoloured bytes are cached per overlay: Skia re-reads the assets per render. */
    private static final int CACHE_LIMIT = 64;
    private static final Map<String, byte[]> CACHE = new LinkedHashMap<String, byte[]>(16, .75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, byte[]> eldest) {
            return size() > CACHE_LIMIT;
        }
    };

    /** The table JSON: {"global":{stock:chosen,...},"overlays":{name:{...}}}. */

    private RunnaOverlayRuntime() {
    }

    // ------------------------------------------------------------------ hook

    /**
     * Recolours one overlay's bytes, or null for stock bytes.
     *
     * <p>Called from the patched {@code getJniStreamFromSource} wrapper after the
     * stock bytes were read, so this runs on whatever thread Skia asked on and
     * must never throw — the caller is native code that turns a pending Java
     * exception into a C++ exception and aborts the process.</p>
     */
    public static byte[] recolour(String name, byte[] bytes) {
        try {
            if (bytes == null || bytes.length == 0) return null;
            String table = MorpheSettings.effectiveString(RunnaSettings.OVERLAY_COLORS, "");
            RunnaOverlayColours.Table parsed = RunnaOverlayColours.parse(table);
            if (parsed == null) return null;

            String key = (name == null ? "" : name) + "|" + table + "|"
                    + bytes.length + "|" + Arrays.hashCode(bytes);
            byte[] cached;
            synchronized (CACHE) {
                cached = CACHE.get(key);
            }
            if (cached != null) return cached;

            byte[] result = RunnaOverlayColours.apply(name, bytes, parsed);
            if (result == null) return null;
            synchronized (CACHE) {
                CACHE.put(key, result);
            }
            log("recoloured " + name + " (" + result.length + " bytes)");
            return result;
        } catch (Throwable failure) {
            log("overlay rewrite failed: " + failure);
            return null;
        }
    }

    // ------------------------------------------------------------------ UI API

    /** True when the table holds no recolouring at all. */
    public static boolean isStockTable(String table) {
        return table == null || table.trim().isEmpty()
                || RunnaOverlayColours.parse(table) == null;
    }

    /** Preset names in display order. */
    public static String[] presetNames() {
        String[] themes = RunnaThemeRuntime.presetNames();
        String[] names = new String[themes.length + 1];
        System.arraycopy(themes, 0, names, 0, themes.length);
        names[themes.length] = "Match app theme";
        return names;
    }

    /** The settings-store JSON a preset produces. */
    public static String presetTable(String name) {
        try {
            Map<String, String> mapping;
            if ("Match app theme".equals(name)) {
                String[] theme = RunnaThemeRuntime.currentValues(
                        MorpheSettings.effectiveString(RunnaSettings.THEME_COLORS, ""));
                mapping = RunnaOverlayColours.brandMap(
                        theme[0], theme[1], theme[2], theme[3], theme[4]);
            } else {
                String[] values = RunnaThemeRuntime.presetValues(name);
                if (values == null) return "";
                mapping = RunnaOverlayColours.brandMap(
                        values[0], values[1], values[2], values[3], values[4]);
            }
            RunnaOverlayColours.Table table = RunnaOverlayColours.empty();
            table.global.putAll(mapping);
            return RunnaOverlayColours.encode(table);
        } catch (Throwable failure) {
            log("preset encode failed: " + failure);
            return "";
        }
    }

    /** A one-line summary of the stored table for the settings row. */
    public static String tableSummary(String table) {
        if (isStockTable(table)) return "Runna's own colours";
        RunnaOverlayColours.Table parsed = RunnaOverlayColours.parse(table);
        int overrides = 0;
        for (Map.Entry<String, Map<String, String>> entry : parsed.overlays.entrySet()) {
            overrides += entry.getValue().size();
        }
        return parsed.global.size() + " colour(s), " + parsed.overlays.size()
                + " overlay(s) overridden (" + overrides + " value(s))";
    }

    // --------------------------------------------------------------- catalogue

    /**
     * Every overlay the app ships: the {@code res/raw} names discovered in the
     * running APK. Falls back to an empty list when the APK cannot be read.
     */
    public static List<String> overlays(Context context) {
        List<String> names = new ArrayList<>();
        if (context == null) return names;
        try {
            String apk = context.getApplicationInfo().sourceDir;
            if (apk == null) return names;
            try (ZipFile zip = new ZipFile(apk)) {
                java.util.Enumeration<? extends ZipEntry> entries = zip.entries();
                while (entries.hasMoreElements()) {
                    ZipEntry entry = entries.nextElement();
                    if (entry.isDirectory()) continue;
                    String path = entry.getName();
                    String prefix = "res/raw/";
                    String suffix = ".skiasvg";
                    if (!path.startsWith(prefix) || !path.endsWith(suffix)) continue;
                    String name = path.substring(prefix.length(),
                            path.length() - suffix.length());
                    if (rawIdentifier(context, name) != 0) names.add(name);
                }
            }
        } catch (Throwable failure) {
            log("overlay catalogue failed: " + failure);
        }
        return names;
    }

    /** The colour tokens of one overlay, read from the stock resource bytes. */
    public static List<String> overlayColours(Context context, String name) {
        if (context == null || name == null) return new ArrayList<>();
        int id = rawIdentifier(context, name);
        if (id == 0) return new ArrayList<>();
        try (InputStream in = context.getResources().openRawResource(id)) {
            return RunnaOverlayColours.tokens(readAll(in));
        } catch (Throwable failure) {
            log("overlay colours failed: " + failure);
            return new ArrayList<>();
        }
    }

    /** Reads a stream into an exact-size array. */
    private static byte[] readAll(InputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream(Math.max(64, in.available()));
        byte[] buffer = new byte[1 << 16];
        int read;
        while ((read = in.read(buffer)) > 0) {
            out.write(buffer, 0, read);
        }
        return out.toByteArray();
    }

    /** A human label for an overlay name (res/raw names are machine-shaped). */
    public static String overlayLabel(String name) {
        if (name == null) return "";
        String label;
        int slash = name.lastIndexOf('/');
        label = slash >= 0 ? name.substring(slash + 1) : name;
        label = label.replace('_', ' ').trim();
        return label.isEmpty() ? name : label;
    }

    /** A parsed overlay's own overrides (empty when it follows the global mapping). */
    public static Map<String, String> overridesOf(String table, String name) {
        RunnaOverlayColours.Table parsed = RunnaOverlayColours.parse(table);
        if (parsed == null) return new LinkedHashMap<>();
        Map<String, String> own = parsed.overlays.get(name);
        return own == null ? new LinkedHashMap<>() : new LinkedHashMap<>(own);
    }

    /** Merges a per-overlay mapping into an existing table and re-encodes it. */
    public static String setOverrides(String table, String name, Map<String, String> mapping) {
        if (name == null) return table;
        try {
            RunnaOverlayColours.Table parsed = RunnaOverlayColours.parse(table);
            if (parsed == null) parsed = RunnaOverlayColours.empty();
            if (mapping == null || mapping.isEmpty()) {
                parsed.overlays.remove(name);
            } else {
                parsed.overlays.put(name, new LinkedHashMap<>(mapping));
            }
            if (parsed.isEmpty()) return "";
            return RunnaOverlayColours.encode(parsed);
        } catch (Throwable failure) {
            log("overlay override encode failed: " + failure);
            return table;
        }
    }

    /** Replaces the global mapping in an existing table and re-encodes it. */
    public static String setGlobal(String table, Map<String, String> mapping) {
        try {
            RunnaOverlayColours.Table parsed = RunnaOverlayColours.parse(table);
            if (parsed == null) parsed = RunnaOverlayColours.empty();
            parsed.global = new LinkedHashMap<>();
            if (mapping != null) {
                parsed.global.putAll(mapping);
            }
            if (parsed.isEmpty()) return "";
            return RunnaOverlayColours.encode(parsed);
        } catch (Throwable failure) {
            log("global mapping encode failed: " + failure);
            return table;
        }
    }

    /** Normalises a stock→chosen mapping (hex keys lowercase, dropped self-maps). */
    public static Map<String, String> normaliseMapping(Map<String, String> raw) {
        Map<String, String> clean = new LinkedHashMap<>();
        if (raw == null) return clean;
        for (Map.Entry<String, String> entry : raw.entrySet()) {
            String key = RunnaOverlayColours.normaliseHex(entry.getKey());
            String value = RunnaOverlayColours.normaliseHex(entry.getValue());
            if (key == null || value == null) continue;
            if (key.equalsIgnoreCase(value)) continue;
            clean.put(key.toLowerCase(Locale.US), value);
        }
        return clean;
    }

    // --------------------------------------------------------------- plumbing

    private static int rawIdentifier(Context context, String name) {
        try {
            Resources resources = context.getResources();
            if (resources == null) return 0;
            return resources.getIdentifier(name, "raw", context.getPackageName());
        } catch (Throwable failure) {
            return 0;
        }
    }

    /** Log.w: the phone suppresses INFO-level output globally (persist.log.tag=W). */
    private static void log(String message) {
        Log.w("MorpheRunna", "overlay: " + message);
    }
}