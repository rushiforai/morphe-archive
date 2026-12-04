/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.github;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** An icon theme kept on the phone: its folder and what the card of the theme shows. */
public final class SavedTheme {
    /** The file of a saved theme's folder that holds its name and counts. */
    static final String META_FILE = "meta.json";

    /** The id of the theme, which is the name of its folder. */
    public final String id;
    /** The name the extension shows on Open VSX. */
    public final String displayName;
    /** The namespace and the name of the extension, as "owner/name". */
    public final String name;
    /** How many of the theme's icons the names of files and folders can pick. */
    public final int mapped;
    /** How many icons the theme defines. */
    public final int total;
    /** The folder of the theme. */
    public final File dir;

    private SavedTheme(File dir, JSONObject meta) {
        this.dir = dir;
        id = dir.getName();
        name = meta.optString("name", id);
        displayName = meta.optString("displayName", name);
        mapped = meta.optInt("mapped");
        total = meta.optInt("total");
    }

    /** The namespace of the extension on Open VSX, which is its publisher. */
    public String publisher() {
        return name.substring(0, Math.max(name.indexOf('/'), 0) == 0 ? name.length() : name.indexOf('/'));
    }

    /** The logo of the extension, or null when it has none. */
    public File logo() {
        File logo = new File(dir, IconThemeInstaller.LOGO_FILE);
        return logo.isFile() ? logo : null;
    }

    /**
     * The saved themes of a folder, by name.
     *
     * @param root The folder that keeps a folder per theme.
     * @return The themes, empty when there are none.
     */
    public static List<SavedTheme> list(File root) {
        List<SavedTheme> themes = new ArrayList<>();
        File[] dirs = root.listFiles(File::isDirectory);
        if (dirs != null) {
            for (File dir : dirs) {
                SavedTheme theme = read(dir);
                if (theme != null) themes.add(theme);
            }
        }
        themes.sort(Comparator.comparing(theme -> theme.displayName.toLowerCase(Locale.ROOT)));
        return themes;
    }

    /** The theme in a folder, or null when the folder holds none. */
    public static SavedTheme read(File dir) {
        try {
            return new SavedTheme(dir, new JSONObject(new String(
                    Files.readAllBytes(new File(dir, META_FILE).toPath()), StandardCharsets.UTF_8)));
        } catch (IOException | JSONException e) {
            return null;
        }
    }
}
