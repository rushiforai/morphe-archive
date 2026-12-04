/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.github;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.util.LruCache;

import com.caverock.androidsvg.SVG;
import com.caverock.androidsvg.SVGParseException;

import org.json.JSONException;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;

import app.fakh.extension.shared.AppRuntime;
import app.fakh.extension.shared.Features;

/** File icons from a VS Code icon theme in place of the app's own. */
@SuppressWarnings("unused")
public final class FileIcons {
    /** The first of the ids that stand for the theme's icons where the app expects a drawable resource. */
    private static final int FIRST_ID = 0x7ee00000;
    private static final int MAX_IDS = 0x10000;
    /** The side of the icons the app draws for files and folders, in dp, which the painter draws at its pixel size. */
    private static final int SIZE_DP = 24;

    private static final LruCache<String, Bitmap> CACHE = new LruCache<>(512);
    private static final Map<String, Integer> IDS = new HashMap<>();
    private static final List<String> NAMES = new ArrayList<>();
    private static final List<Boolean> FOLDERS = new ArrayList<>();
    private static final Map<Object, Boolean> PAINTERS = new WeakHashMap<>();
    private static final Map<File, Loaded> OPENED = new HashMap<>();

    private static boolean loaded;
    private static Loaded current;

    private FileIcons() {
    }

    /** A saved theme read from its folder. */
    private static final class Loaded {
        final File dir;
        final String themeDir;
        final IconTheme theme;

        private Loaded(File dir, String themeDir, IconTheme theme) {
            this.dir = dir;
            this.themeDir = themeDir;
            this.theme = theme;
        }

        /** The theme in a folder, or null when the folder holds none. */
        static Loaded open(File dir) {
            try {
                String themePath = new String(Files.readAllBytes(
                        new File(dir, IconThemeInstaller.THEME_POINTER).toPath()), StandardCharsets.UTF_8);
                IconTheme theme = IconTheme.parse(new String(
                        Files.readAllBytes(new File(dir, themePath).toPath()), StandardCharsets.UTF_8));
                return new Loaded(dir, themePath.substring(0, themePath.lastIndexOf('/') + 1), theme);
            } catch (IOException | JSONException e) {
                return null;
            }
        }

        /** The bitmap of the icon this theme gives a name, or null when it has no drawable icon for it. */
        Bitmap draw(String name, boolean directory, boolean lightMode, int size) {
            String id = theme.resolve(name, directory, lightMode);
            String path = theme.path(id);
            if (path == null) return null;
            String key = dir.getName() + '/' + id + '@' + size + (lightMode ? 'l' : 'd');
            Bitmap bitmap = CACHE.get(key);
            if (bitmap == null) {
                try {
                    byte[] data = Files.readAllBytes(
                            new File(dir, IconThemeInstaller.normalize(themeDir + path)).toPath());
                    bitmap = path.toLowerCase(Locale.ROOT).endsWith(".svg") ? render(data, size) : decode(data, size);
                } catch (IOException e) {
                    return null;
                }
                if (bitmap != null) CACHE.put(key, bitmap);
            }
            return bitmap;
        }
    }

    /** The folder that keeps a folder per saved theme. */
    public static File root() {
        return new File(AppRuntime.application().getFilesDir(), "fakh_icon_themes");
    }

    /** Loads the theme the user picked the first time it is asked for. */
    private static void ensureLoaded() {
        if (loaded) return;
        String id = Features.text(ChoiceSheets.FILE_ICON_THEME, "");
        use(id.isEmpty() ? null : new File(root(), id));
    }

    /**
     * Starts using the icon theme saved in a folder, or none when it holds no usable theme.
     *
     * @param folder The folder of a saved theme, or null for the app's own icons.
     */
    public static synchronized void use(File folder) {
        loaded = true;
        current = folder == null ? null : Loaded.open(folder);
        CACHE.evictAll();
        OPENED.clear();
    }

    /** How many icons the theme in use maps, as {mapped, total}, or null when there is none. */
    public static synchronized int[] counts() {
        ensureLoaded();
        return current == null ? null : new int[]{current.theme.mapped(), current.theme.total()};
    }

    /**
     * An icon of a saved theme, which need not be the one in use, for the card of the theme.
     *
     * @param folder    The folder of the saved theme.
     * @param name      The name of the file or folder.
     * @param directory Whether it is a folder.
     * @param lightMode Whether the app shows the light theme.
     * @param size      The side of the bitmap in pixels.
     * @return The bitmap, or null when the theme has no drawable icon for this name.
     */
    public static synchronized Bitmap preview(File folder, String name, boolean directory, boolean lightMode, int size) {
        Loaded opened = OPENED.get(folder);
        if (opened == null) {
            opened = Loaded.open(folder);
            if (opened == null) return null;
            OPENED.put(folder, opened);
        }
        return opened.draw(name, directory, lightMode, size);
    }

    /**
     * The stand-in for a drawable resource id of a file or folder icon from the theme.
     *
     * @param path      The path of the file or folder in the repository.
     * @param directory Whether it is a folder.
     * @return An id {@link #bitmap} turns into the icon, or 0 when there is no theme or it has no icon for this name.
     */
    public static synchronized int iconId(String path, boolean directory) {
        ensureLoaded();
        if (current == null) return 0;
        String name = path.substring(path.lastIndexOf('/') + 1);
        String key = (directory ? "d/" : "f/") + name;
        Integer known = IDS.get(key);
        if (known != null) return known;
        int id = 0;
        if (current.theme.path(current.theme.resolve(name, directory, true)) != null) {
            id = FIRST_ID + NAMES.size();
            NAMES.add(name);
            FOLDERS.add(directory);
        }
        IDS.put(key, id);
        return id;
    }

    /**
     * The icon a row of the repository's file list gets in place of the app's own.
     *
     * @param name     The name of the file or folder.
     * @param type     The kind of entry, named FILE, DIRECTORY or SUBMODULE.
     * @param original The drawable resource id the app picked.
     * @return An id {@link #bitmap} turns into the icon, or the original id.
     */
    public static int entryIcon(String name, Enum<?> type, int original) {
        if (original >= FIRST_ID && original < FIRST_ID + MAX_IDS) return original;
        String kind = type.name();
        int id = kind.equals("FILE") ? iconId(name, false) : kind.equals("DIRECTORY") ? iconId(name, true) : 0;
        return id != 0 ? id : original;
    }

    /**
     * The icon an id from {@link #iconId} stands for.
     *
     * @param id      A resource id the app asks a painter for.
     * @param context The context of the screen, which tells light from dark.
     * @return The bitmap, or null when the id is not one of ours.
     */
    public static synchronized Bitmap bitmap(int id, Context context) {
        int index = id - FIRST_ID;
        if (index < 0 || index >= NAMES.size()) return null;
        boolean night = (context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        int size = Math.round(SIZE_DP * context.getResources().getDisplayMetrics().density);
        Bitmap bitmap = current == null ? null : current.draw(NAMES.get(index), FOLDERS.get(index), !night, size);
        // An id that was handed out under an earlier theme has no resource to fall back to: draw nothing.
        return bitmap != null ? bitmap : Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
    }

    /** Remembers a painter the app made from one of our bitmaps, so that the icon composable leaves it untinted. */
    public static void mark(Object painter) {
        synchronized (PAINTERS) {
            PAINTERS.put(painter, Boolean.TRUE);
        }
    }

    /** Whether a painter was made from one of our bitmaps. */
    public static boolean owns(Object painter) {
        synchronized (PAINTERS) {
            return PAINTERS.containsKey(painter);
        }
    }

    /**
     * Draws one SVG into a square bitmap.
     *
     * @param svg  The SVG file's content.
     * @param size The side of the bitmap in pixels.
     * @return The bitmap, or null when the SVG cannot be parsed.
     */
    static Bitmap render(byte[] svg, int size) {
        try {
            SVG parsed = SVG.getFromString(new String(svg, StandardCharsets.UTF_8));
            parsed.setDocumentWidth(size);
            parsed.setDocumentHeight(size);
            Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
            parsed.renderToCanvas(new Canvas(bitmap));
            return bitmap;
        } catch (SVGParseException e) {
            return null;
        }
    }

    /** Scales a PNG file's content to a square bitmap, or null when it cannot be decoded. */
    private static Bitmap decode(byte[] data, int size) {
        Bitmap bitmap = BitmapFactory.decodeByteArray(data, 0, data.length);
        return bitmap == null ? null : Bitmap.createScaledBitmap(bitmap, size, size, true);
    }
}
