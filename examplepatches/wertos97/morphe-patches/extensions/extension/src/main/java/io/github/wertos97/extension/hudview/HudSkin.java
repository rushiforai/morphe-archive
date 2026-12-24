package io.github.wertos97.extension.hudview;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Forces the HUD palette through Waze's own native Lua map skins.
 *
 * Waze copies assets/res/skins to &lt;dataDir&gt;/waze/skins/default and its native map
 * renderer loads day/night/editor Lua colours from there. While HUD mode is active we
 * back up the real Waze skin files, replace all display variants (light, dark, regular
 * and editor/road-colouring) with one fixed HUD palette, and restore the originals when
 * HUD mode is turned off. This makes the map colours independent of Waze's theme,
 * road-colouring mode, traffic overlays and shared-route colouring.
 */
final class HudSkin {
    private static final String TAG = "HudView";
    private static final String LEGACY_BACKUP_DIR = "hudview_skin_backup";
    private static final String RUNTIME_PREFS = "hudview_runtime";
    private static final String KEY_SKIN_ACTIVE = "hud_skin_active";
    private static final String ASSET_SKINS = "res/skins/default/";

    private static final String[] SKIN_FILES = {
            "skin_values.day.lua",
            "skin_values.night.lua",
            "skin_values.editor.day.lua",
            "skin_values.editor.night.lua",
            "experiment/skin_values.day.lua",
            "experiment/skin_values.night.lua",
            "experiment/skin_values.editor.day.lua",
            "experiment/skin_values.editor.night.lua"
    };

    private static final String[] STRUCTURE_FILES = {
            "skin_structure.main.lua",
            "experiment/skin_structure.main.lua"
    };

    // HUD palette values keyed by Waze's palette names; the Lua file itself is generated at runtime
    // from the installed Waze APK assets, so no Waze skin source is stored in this repository.
    private static final String[] HUD_PALETTE = {
            "base_default", "rgb(0x262626)",
            "black", "rgb(0x000000)",
            "white", "rgb(0xFFFFFF)",
            "red", "rgb(0xFF3B30)",
            "map_background", "rgb(0x000000)",
            "map_missing", "rgb(0x000000)",
            "labels", "rgba(0x00000000)",
            "labels_strong", "rgba(0x00000000)",
            "labels_bgcolor", "rgba(0x00000000)",
            "oneWay", "rgba(0x00000000)",
            "points", "rgba(0x00000000)",
            "selection", "rgba(0x00000000)",
            "freeways", "rgb(0x505050)",
            "primary", "rgb(0x444444)",
            "secondary", "rgb(0x3A3A3A)",
            "highways", "rgb(0x484848)",
            "street", "rgb(0x303030)",
            "private", "rgb(0x262626)",
            "trails4x4", "rgb(0x202020)",
            "alleys", "rgb(0x202020)",
            "ramps", "rgb(0x444444)",
            "parking", "rgb(0x1C1C1C)",
            "parking_lots", "rgb(0x181818)",
            "parking_lots_pins", "rgb(0x181818)",
            "railroads", "rgb(0x202020)",
            "ferry_stroke", "rgb(0x000000)",
            "pedestrian", "rgb(0x000000)",
            "trails", "rgb(0x000000)",
            "walkway", "rgb(0x000000)",
            "cities", "rgb(0x000000)",
            "stations", "rgb(0x000000)",
            "parks", "rgb(0x000000)",
            "sea", "rgb(0x000000)",
            "lakes", "rgb(0x000000)",
            "rivers", "rgb(0x000000)",
            "generic_event", "rgba(0x00000000)",
            "generic_event_light", "rgba(0x00000000)",
            "generic_event_ultra_light", "rgba(0x00000000)",
            "generic_event_ultra_strong", "rgba(0x00000000)",
            "label_station", "rgba(0x00000000)",
            "label_cities", "rgba(0x00000000)",
            "label_vegetation", "rgba(0x00000000)",
            "label_water", "rgba(0x00000000)",
            "label_generic_event", "rgba(0x00000000)",
            "label_outline_generic_event", "rgba(0x00000000)",
            "ad_labels_color", "rgba(0x00000000)",
            "ad_labels_outline_color", "rgba(0x00000000)",
            "navigation", "rgb(0xFFFFFF)",
            "stop_point", "rgb(0x30F7D3)",
            "shared", "rgb(0xFFFFFF)",
            "shared_stroke", "rgb(0x000000)",
            "shared_stop", "rgb(0x30F7D3)",
            "snail", "rgb(0x000000)",
            "snail_via", "rgb(0x000000)",
            "snail_share", "rgb(0x000000)",
            "snail_via_share", "rgb(0x000000)",
            "recording", "rgb(0x000000)",
            "recorded", "rgb(0x000000)",
            "detour", "rgb(0x000000)",
            "detour_stroke", "rgb(0x000000)",
            "alt_color_1", "rgb(0x8FD8FF)",
            "alt_color_2", "rgb(0x8FD8FF)",
            "alt_color_3", "rgb(0x8FD8FF)",
            "alt_color_current", "rgb(0x8FD8FF)",
            "carpool_ride_fill", "rgb(0x000000)",
            "carpool_ride_stroke", "rgb(0x000000)",
            "carpool_direct_fill", "rgb(0x000000)",
            "carpool_direct_stroke", "rgb(0x000000)",
            "route_preview_unselected_fill", "rgb(0x8FD8FF)",
            "route_preview_unselected_stroke", "rgb(0x3A9CC7)",
            "traffic_route_light", "rgb(0xFF9752)",
            "traffic_route_moderate", "rgb(0xFF9752)",
            "traffic_route_heavy", "rgb(0xFF716F)",
            "traffic_route_standstill", "rgb(0xFF716F)",
            "traffic_route_closed_road", "rgb(0xA42D2B)",
            "traffic_arrow_light", "rgb(0xFF5E01)",
            "traffic_arrow_moderate", "rgb(0xFF5E01)",
            "traffic_arrow_heavy", "rgb(0xED3030)",
            "traffic_arrow_standstill", "rgb(0xED3030)",
            "traffic_arrow_closed_road", "rgb(0x000000)",
    };
    private static final Map<String, String> HUD_COLORS = buildHudColors();
    private static final Pattern PALETTE_KEY = Pattern.compile("(?m)^[ \\t]*([A-Za-z_][A-Za-z0-9_]*)[ \\t]*=");
    private static final String[] ROUTE_LABEL_TABLES = {
            "Navigation", "StopPoint", "Shared", "SharedStop", "RouteDetour"
    };

    private static byte[] hudBytes;

    private HudSkin() {
    }

    static synchronized boolean install(Context context) {
        if (context == null) return false;
        Context app = context.getApplicationContext();
        File dir = skinsDir(app);
        if (dir == null || !dir.isDirectory()) {
            Log.e(TAG, "HUD skin install failed: Waze skins dir missing: " + dir);
            return false;
        }
        try {
            byte[] lua = hudLua(app);
            int replaced = 0;
            for (String rel : SKIN_FILES) {
                File target = new File(dir, rel);
                if (!target.isFile()) continue;
                write(target, lua);
                replaced++;
                if (rel.equals("skin_values.night.lua") || rel.equals("experiment/skin_values.night.lua")) {
                    byte[] head = new byte[40];
                    FileInputStream vi = new FileInputStream(target);
                    int n = 0;
                    try {
                        int k = vi.read(head);
                        if (k > 0) n = k;
                    } finally {
                        try { vi.close(); } catch (Throwable ignored) {}
                    }
                    String h = new String(head, 0, n, "UTF-8").replace('\n', ' ');
                    Log.i(TAG, "HUD skin wrote " + rel + " size=" + target.length() + " path=" + target.getAbsolutePath() + " head=" + h.replaceAll("[^\\x20-\\x7E]", "?"));
                }
            }
            int structures = 0;
            byte[] structure = structureLua(app);
            for (String rel : STRUCTURE_FILES) {
                File target = new File(dir, rel);
                if (!target.isFile()) continue;
                write(target, structure);
                structures++;
            }
            if (replaced > 0 || structures > 0) {
                runtimePrefs(app).edit().putBoolean(KEY_SKIN_ACTIVE, true).apply();
                HudIcons.hideAlertAnimations(app);
            }
            Log.i(TAG, "HUD skin palette installed into " + replaced + " native Waze skin files, structures=" + structures);
            return replaced > 0;
        } catch (Throwable t) {
            Log.e(TAG, "HUD skin install failed", t);
            return false;
        }
    }

    /** Restores originals only when a previous HUD session left the skins replaced. */
    static synchronized void restoreIfNeeded(Context context) {
        if (context == null) return;
        try {
            Context app = context.getApplicationContext();
            File dir = skinsDir(app);
            if (dir == null || !dir.isDirectory()) return;
            File legacy = new File(app.getFilesDir(), LEGACY_BACKUP_DIR);
            boolean active = runtimePrefs(app).getBoolean(KEY_SKIN_ACTIVE, false);
            if (!active && !legacy.isDirectory() && !hasHudSkin(app, dir)) return;
            doRestore(app, dir, legacy);
        } catch (Throwable t) {
            Log.e(TAG, "HUD skin recovery failed", t);
        }
    }

    static synchronized void restore(Context context) {
        if (context == null) return;
        try {
            Context app = context.getApplicationContext();
            File dir = skinsDir(app);
            if (dir == null || !dir.isDirectory()) return;
            File legacy = new File(app.getFilesDir(), LEGACY_BACKUP_DIR);
            doRestore(app, dir, legacy);
        } catch (Throwable t) {
            Log.e(TAG, "HUD skin restore failed", t);
        }
    }

    /**
     * Rewrites Waze's real map skins from the installed APK's own assets
     * (assets/res/skins/default, including experiment variants). This is immune to
     * stale or contaminated backup files, so crash recovery always restores the
     * genuine Waze palette instead of a previously forced HUD palette.
     */
    private static void doRestore(Context app, File dir, File legacy) throws IOException {
        int restored = 0;
        for (String rel : SKIN_FILES) {
            File target = new File(dir, rel);
            if (!target.isFile()) continue;
            try {
                InputStream in = app.getAssets().open(ASSET_SKINS + rel);
                try {
                    writeStream(target, in);
                } finally {
                    try {
                        in.close();
                    } catch (Throwable ignored) {
                    }
                }
                restored++;
            } catch (IOException missingAsset) {
                File backup = new File(legacy, rel.replace('/', '_'));
                if (backup.isFile()) {
                    copy(backup, target);
                    restored++;
                }
            }
        }
        int structures = 0;
        for (String rel : STRUCTURE_FILES) {
            File target = new File(dir, rel);
            if (!target.isFile()) continue;
            try {
                try (InputStream in = app.getAssets().open(ASSET_SKINS + rel)) {
                    writeStream(target, in);
                }
                structures++;
            } catch (IOException missingAsset) {
                File backup = new File(legacy, rel.replace('/', '_'));
                if (backup.isFile()) {
                    copy(backup, target);
                    structures++;
                }
            }
        }
        deleteRecursive(legacy);
        HudIcons.restoreAlertAnimations(app);
        runtimePrefs(app).edit().remove(KEY_SKIN_ACTIVE).apply();
        Log.i(TAG, "Original Waze map skins restored (" + (restored + structures) + " files)");
    }

    /** Original structure file with every map label/shield hidden. */
    private static byte[] structureLua(Context app) throws IOException {
        String text;
        try (InputStream in = app.getAssets().open(ASSET_SKINS + "skin_structure.main.lua")) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            text = new String(out.toByteArray(), "UTF-8");
        }
        text = text.replace("LabelVisibility.all", "LabelVisibility.none")
                .replace("LabelVisibility.shield_only", "LabelVisibility.none");
        text = scaleNavigationArrows(text);
        return text.getBytes("UTF-8");
    }

    /** Makes the native route direction/turn arrows 150% thicker (thickness and border). */
    private static String scaleNavigationArrows(String text) {
        int start = text.indexOf("Category(\"Navigation Arrow\")");
        if (start < 0) return text;
        int next = text.indexOf("Category(", start + 1);
        if (next < 0) next = text.length();
        String block = text.substring(start, next);
        block = block.replace("thickness = 12", "thickness = 18")
                .replace("thickness = 8", "thickness = 12")
                .replace("border_width = 2", "border_width = 3");
        return text.substring(0, start) + block + text.substring(next);
    }

    static synchronized void debugCheckActive(Context context) {
        try {
            Context app = context.getApplicationContext();
            File dir = skinsDir(app);
            if (dir == null) return;
            File f = new File(dir, "skin_values.night.lua");
            File e = new File(dir, "experiment/skin_values.night.lua");
            int hudSize = -1;
            try {
                hudSize = hudLua(app).length;
            } catch (Throwable ignored) {
            }
            Log.i(TAG, "HUD skin check: night size=" + f.length() + " (hud=" + hudSize + ") mtime=" + f.lastModified()
                    + " expSize=" + e.length() + " expMtime=" + e.lastModified()
                    + " matches=" + hasHudSkin(app, dir) + " marker=" + runtimePrefs(app).getBoolean(KEY_SKIN_ACTIVE, false));
        } catch (Throwable t) {
            Log.e(TAG, "HUD skin check failed", t);
        }
    }

    private static boolean hasHudSkin(Context app, File dir) {
        for (String rel : SKIN_FILES) {
            File f = new File(dir, rel);
            if (!f.isFile()) continue;
            try {
                byte[] expected = hudLua(app);
                if (f.length() != expected.length) continue;
                if (Arrays.equals(readFileBytes(f), expected)) return true;
            } catch (Throwable ignored) {
            }
        }
        return false;
    }

    private static byte[] readFileBytes(File f) throws IOException {
        FileInputStream in = new FileInputStream(f);
        ByteArrayOutputStream out = new ByteArrayOutputStream((int) Math.max(1024, f.length()));
        try {
            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
        } finally {
            try { in.close(); } catch (Throwable ignored) {}
        }
        return out.toByteArray();
    }

    private static SharedPreferences runtimePrefs(Context context) {
        return context.getSharedPreferences(RUNTIME_PREFS, Context.MODE_PRIVATE);
    }

    private static void deleteRecursive(File f) {
        if (f == null || !f.exists()) return;
        if (f.isDirectory()) {
            File[] children = f.listFiles();
            if (children != null) {
                for (File child : children) deleteRecursive(child);
            }
        }
        //noinspection ResultOfMethodCallIgnored
        f.delete();
    }

    private static File skinsDir(Context context) {
        File files = context.getFilesDir();
        if (files == null) return null;
        File dataDir = files.getParentFile();
        if (dataDir == null) return null;
        return new File(new File(dataDir, "waze"), "skins/default");
    }

    private static Map<String, String> buildHudColors() {
        Map<String, String> colors = new HashMap<>();
        for (int i = 0; i + 1 < HUD_PALETTE.length; i += 2) {
            colors.put(HUD_PALETTE[i], HUD_PALETTE[i + 1]);
        }
        return colors;
    }

    private static byte[] hudLua(Context app) throws IOException {
        byte[] cached = hudBytes;
        if (cached != null) return cached;
        InputStream in = app.getAssets().open(ASSET_SKINS + "skin_values.day.lua");
        ByteArrayOutputStream out = new ByteArrayOutputStream(20480);
        try {
            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
        } finally {
            try { in.close(); } catch (Throwable ignored) {}
        }
        String stock = new String(out.toByteArray(), "UTF-8");
        byte[] result = applyHudPalette(stock).getBytes("UTF-8");
        hudBytes = result;
        return result;
    }

    private static String applyHudPalette(String lua) {
        lua = replacePalette(lua);
        lua = replaceFunction(lua, "traffic_offroute_color",
                "local function traffic_offroute_color(orig_color)\n\treturn rgba(0x00000000)\nend");
        lua = replaceFunction(lua, "traffic_unselected_route_color",
                "local function traffic_unselected_route_color(orig_color)\n  return rgb(0x8FD8FF)\nend");
        lua = lua.replace("rgb(0xE12D2D)", "rgb(0xFF1744)");
        lua = lua.replace("rgb(0xbb0b0b)", "rgb(0xC1121F)");
        return normalizeOverrides(lua);
    }

    private static String replacePalette(String lua) {
        String marker = "local Palette = {";
        int start = lua.indexOf(marker);
        if (start < 0) return lua;
        int bodyStart = start + marker.length();
        int end = lua.indexOf("\n}", bodyStart);
        if (end < 0) return lua;
        StringBuilder sb = new StringBuilder(marker).append('\n');
        Matcher m = PALETTE_KEY.matcher(lua.substring(bodyStart, end));
        while (m.find()) {
            String key = m.group(1);
            String value = HUD_COLORS.get(key);
            if (value == null) value = "rgba(0x00000000)";
            sb.append('\t').append(key).append(" = ").append(value).append(",\n");
        }
        sb.append('}');
        return lua.substring(0, start) + sb + lua.substring(end + 2);
    }

    private static String replaceFunction(String lua, String name, String replacement) {
        String startMarker = "local function " + name + "(orig_color)";
        int start = lua.indexOf(startMarker);
        if (start < 0) return lua;
        int end = lua.indexOf("\nend", start);
        if (end < 0) return lua;
        return lua.substring(0, start) + replacement + lua.substring(end + 4);
    }

    private static String normalizeOverrides(String lua) {
        String[] lines = lua.split("\n", -1);
        String table = null;
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            String trimmed = line.trim();
            if (trimmed.isEmpty()) continue;
            String indent = line.substring(0, line.indexOf(trimmed));
            if (trimmed.startsWith("global_color_mod")) {
                lines[i] = indent + "global_color_mod = rgba(0x00000000),";
                continue;
            }
            if (table == null) {
                for (String name : ROUTE_LABEL_TABLES) {
                    if (trimmed.startsWith(name + " = {")) {
                        table = name;
                        break;
                    }
                }
                continue;
            }
            if (trimmed.equals("},") || trimmed.equals("}")) {
                table = null;
                continue;
            }
            if (trimmed.startsWith("label = ")) {
                lines[i] = indent + "label = rgba(0x00000000),";
            } else if (trimmed.startsWith("labelBg = ")) {
                lines[i] = indent + "labelBg = rgb(0x000000),";
            } else if (trimmed.startsWith("labelOutline = ")) {
                lines[i] = indent + "labelOutline = rgb(0x000000),";
            }
        }
        StringBuilder out = new StringBuilder(lua.length());
        for (int i = 0; i < lines.length; i++) {
            if (i > 0) out.append('\n');
            out.append(lines[i]);
        }
        return out.toString();
    }

    private static void writeStream(File dst, InputStream in) throws IOException {
        File parent = dst.getParentFile();
        if (parent != null && !parent.exists()) {
            //noinspection ResultOfMethodCallIgnored
            parent.mkdirs();
        }
        FileOutputStream out = new FileOutputStream(dst);
        try {
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
        } finally {
            try {
                out.close();
            } catch (Throwable ignored) {
            }
        }
    }

    private static void copy(File src, File dst) throws IOException {
        File parent = dst.getParentFile();
        if (parent != null && !parent.exists()) {
            //noinspection ResultOfMethodCallIgnored
            parent.mkdirs();
        }
        InputStream in = new FileInputStream(src);
        FileOutputStream out = new FileOutputStream(dst);
        try {
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
        } finally {
            try {
                in.close();
            } catch (Throwable ignored) {
            }
            try {
                out.close();
            } catch (Throwable ignored) {
            }
        }
    }

    private static void write(File dst, byte[] data) throws IOException {
        File parent = dst.getParentFile();
        if (parent != null && !parent.exists()) {
            //noinspection ResultOfMethodCallIgnored
            parent.mkdirs();
        }
        FileOutputStream out = new FileOutputStream(dst);
        try {
            out.write(data);
        } finally {
            try {
                out.close();
            } catch (Throwable ignored) {
            }
        }
    }
}