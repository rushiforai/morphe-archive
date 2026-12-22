package com.waze.gw;

import android.content.Context;
import android.util.Log;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

/**
 * Waze extracts assets/res into its private data directory and only does it again when the app's versionCode
 * grows, so a mod build that edits a packaged image or the map scenes would keep running the stock ones. This copies
 * the day and selected night skins, pins and map scenes into that cache after Waze has prepared it (hooked at the end of
 * com.waze.resources.g.a()).
 */
public final class ModAssets {
    private static final String TAG = "WazeModAssets";
    static final String OLED = "oled_map";
    static final boolean OLED_DEFAULT = true;
    private static final String[] DAY_FILES = {
            "skin_values.day.lua", "skin_values.editor.day.lua",
            "experiment/skin_values.day.lua", "experiment/skin_values.editor.day.lua"};
    private static final String[] NIGHT_FILES = {
            "skin_values.night.lua", "skin_values.editor.night.lua",
            "experiment/skin_values.night.lua", "experiment/skin_values.editor.night.lua"};
    /** Round speed-limit pins for 100/110/120 km/h, named by the native pin patch (segment_native.c, limit_pin_*). */
    private static final String[] PINS = {
            "bigpin_speed_limit_world_100", "bigpin_speed_limit_world_110", "bigpin_speed_limit_world_120"};
    private static final String[] SUFFIXES = {"", "@2x", "@3x"};
    /** Godot scenes of the map; the mod swaps the speedometer's speed and speed-limit positions (tools/patch_pck_speedometer.py). */
    private static final String MAP_SCENES = "waze_map_scenes.pck";

    private ModAssets() { }

    public static void afterResourcesPrepared() {
        try {
            Context context = (Context) Class.forName("android.app.ActivityThread")
                    .getMethod("currentApplication").invoke((Object) null);
            if (context == null) return;
            File dataRoot = context.getFilesDir().getParentFile();
            if (dataRoot == null) return;
            int refreshed = 0;
            File skins = new File(dataRoot, "waze/skins/default");
            if (skins.isDirectory()) {
                try {
                    refreshed += refreshNightSkins(context, skins);
                } catch (IOException e) {
                    Log.w(TAG, "Night skin refresh failed", e);
                }
                // Morphe also recolors the stock day skins at patch time.
                for (String name : DAY_FILES) {
                    File target = new File(skins, name);
                    if (target.isFile() && refresh(context, "res/skins/default/" + name, target)) refreshed++;
                }
                for (String pin : PINS) {
                    for (String suffix : SUFFIXES) {
                        String file = pin + suffix + ".png";
                        if (refresh(context, "res/skins/default/" + file, new File(skins, file))) refreshed++;
                    }
                }
            }
            File scenes = new File(dataRoot, "waze/godot/" + MAP_SCENES);
            if (!scenes.isFile()) Log.w(TAG, "map scenes cache not found at " + scenes);
            else if (refresh(context, "res/godot/" + MAP_SCENES, scenes)) refreshed++;
            if (refreshed > 0) Log.i(TAG, "refreshed " + refreshed + " cached files");
        } catch (Throwable t) {
            Log.w(TAG, "cache refresh failed", t);
        }
    }

    // Waze keeps both palettes in memory. Select the files before the renderer loads them.
    private static int refreshNightSkins(Context context, File skins) throws IOException {
        boolean oled = context.getSharedPreferences("waze_hud_gw", Context.MODE_PRIVATE)
                .getBoolean(OLED, OLED_DEFAULT);
        String source = oled ? "res/skins/default/" : "gw_stock_night/";
        int count = 0;
        for (String name : NIGHT_FILES) {
            File target = new File(skins, name);
            if (!target.getParentFile().isDirectory()) continue;
            if (refresh(context, source + name, target)) count++;
        }
        if (count > 0) Log.i(TAG, "Updated " + count + " night skins, OLED=" + oled);
        return count;
    }

    /** Copies the packaged asset over the cached file when their bytes differ. */
    private static boolean refresh(Context context, String assetPath, File destination) throws IOException {
        if (destination.isFile() && sameBytes(context, assetPath, destination)) return false;
        File temporary = new File(destination.getPath() + ".wzmod.tmp");
        try (InputStream in = context.getAssets().open(assetPath);
             OutputStream out = new FileOutputStream(temporary, false)) {
            byte[] buffer = new byte[65536];
            int read;
            while ((read = in.read(buffer)) >= 0) out.write(buffer, 0, read);
            out.flush();
        }
        // Never leave a gap where the renderer could see a missing skin.
        try {
            Files.move(temporary.toPath(), destination.toPath(),
                    StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            temporary.delete();
        }
        return true;
    }

    private static boolean sameBytes(Context context, String assetPath, File file) throws IOException {
        try (InputStream packaged = context.getAssets().open(assetPath);
             InputStream cached = new FileInputStream(file)) {
            byte[] a = new byte[65536];
            byte[] b = new byte[65536];
            while (true) {
                int na = readFully(packaged, a);
                int nb = readFully(cached, b);
                if (na != nb) return false;
                if (na <= 0) return true;
                for (int i = 0; i < na; i++) if (a[i] != b[i]) return false;
            }
        }
    }

    private static int readFully(InputStream in, byte[] buffer) throws IOException {
        int total = 0;
        while (total < buffer.length) {
            int read = in.read(buffer, total, buffer.length - total);
            if (read < 0) break;
            total += read;
        }
        return total;
    }
}
