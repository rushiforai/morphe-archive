/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.github;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * The rules of a VS Code icon theme: which icon a file or folder name gets. Themes whose icons are font glyphs
 * have no file to draw, so their ids resolve to no path.
 */
public final class IconTheme {
    /** The lookup tables of the theme, or of its {@code light} block. */
    private static final class Rules {
        final String file;
        final String folder;
        final Map<String, String> fileNames;
        final Map<String, String> fileExtensions;
        final Map<String, String> folderNames;

        Rules(JSONObject json) {
            file = json.optString("file", null);
            folder = json.optString("folder", null);
            fileNames = strings(json.optJSONObject("fileNames"));
            fileExtensions = strings(json.optJSONObject("fileExtensions"));
            folderNames = strings(json.optJSONObject("folderNames"));
        }

        /** Adds the ids of the icons these rules can pick to [ids]. */
        void collect(java.util.Set<String> ids) {
            if (file != null) ids.add(file);
            if (folder != null) ids.add(folder);
            ids.addAll(fileNames.values());
            ids.addAll(fileExtensions.values());
            ids.addAll(folderNames.values());
        }

        /** The icon id the names of the theme pick for a file, or null when none does. */
        String matchFile(String name) {
            String id = fileNames.get(name);
            if (id != null) return id;
            // Longest extension first: "a.test.js" tries "test.js", then "js".
            for (int dot = name.indexOf('.'); dot >= 0; dot = name.indexOf('.', dot + 1)) {
                id = fileExtensions.get(name.substring(dot + 1));
                if (id != null) return id;
            }
            return null;
        }
    }

    private final Map<String, String> paths = new HashMap<>();
    private final Rules base;
    private final Rules light;
    private final int total;

    private IconTheme(JSONObject json) {
        JSONObject definitions = json.optJSONObject("iconDefinitions");
        if (definitions != null) {
            for (java.util.Iterator<String> ids = definitions.keys(); ids.hasNext(); ) {
                String id = ids.next();
                JSONObject definition = definitions.optJSONObject(id);
                String path = definition == null ? null : definition.optString("iconPath", null);
                if (path != null) paths.put(id, path);
            }
        }
        total = definitions == null ? 0 : definitions.length();
        base = new Rules(json);
        JSONObject lightBlock = json.optJSONObject("light");
        light = lightBlock == null ? null : new Rules(lightBlock);
    }

    /**
     * Reads a theme file. Theme files are JSON with comments and trailing commas allowed.
     *
     * @param text The text of the theme file.
     * @return The theme.
     * @throws JSONException When the text is not a theme.
     */
    public static IconTheme parse(String text) throws JSONException {
        return new IconTheme(new JSONObject(stripJsonc(text)));
    }

    /**
     * Picks the icon of a file or folder.
     *
     * @param name      The name of the file or folder, without its directory.
     * @param directory Whether it is a folder.
     * @param lightMode Whether the app shows the light theme.
     * @return The id of the icon, or null when the theme has none for it.
     */
    public String resolve(String name, boolean directory, boolean lightMode) {
        String key = name.toLowerCase(Locale.ROOT);
        if (lightMode && light != null) {
            String id = directory ? light.folderNames.get(key) : light.matchFile(key);
            if (id != null) return id;
        }
        String id = directory ? base.folderNames.get(key) : base.matchFile(key);
        if (id != null) return id;
        if (lightMode && light != null) {
            String fallback = directory ? light.folder : light.file;
            if (fallback != null) return fallback;
        }
        return directory ? base.folder : base.file;
    }

    /** How many icons the theme defines. */
    public int total() {
        return total;
    }

    /** How many icons with a file the names of files and folders can pick, out of {@link #total}. */
    public int mapped() {
        java.util.Set<String> ids = new java.util.HashSet<>();
        base.collect(ids);
        if (light != null) light.collect(ids);
        int count = 0;
        for (String id : ids) {
            if (paths.containsKey(id)) count++;
        }
        return count;
    }

    /** The file of an icon, relative to the theme file, or null for a font glyph or an unknown id. */
    public String path(String id) {
        return id == null ? null : paths.get(id);
    }

    /** The files of all icons, relative to the theme file. */
    public List<String> paths() {
        return new ArrayList<>(paths.values());
    }

    private static Map<String, String> strings(JSONObject json) {
        Map<String, String> map = new HashMap<>();
        if (json != null) {
            for (java.util.Iterator<String> keys = json.keys(); keys.hasNext(); ) {
                String key = keys.next();
                String value = json.optString(key, null);
                if (value != null) map.put(key.toLowerCase(Locale.ROOT), value);
            }
        }
        return map;
    }

    /** Removes comments and trailing commas outside of strings. */
    static String stripJsonc(String text) {
        StringBuilder out = new StringBuilder(text.length());
        int length = text.length();
        for (int i = 0; i < length; i++) {
            char c = text.charAt(i);
            if (c == '"') {
                int start = i;
                for (i++; i < length && text.charAt(i) != '"'; i++) {
                    if (text.charAt(i) == '\\') i++;
                }
                out.append(text, start, Math.min(i + 1, length));
            } else if (c == '/' && i + 1 < length && text.charAt(i + 1) == '/') {
                while (i < length && text.charAt(i) != '\n') i++;
                out.append('\n');
            } else if (c == '/' && i + 1 < length && text.charAt(i + 1) == '*') {
                int end = text.indexOf("*/", i + 2);
                i = end < 0 ? length : end + 1;
            } else if (c == ',') {
                int next = i + 1;
                while (next < length && Character.isWhitespace(text.charAt(next))) next++;
                if (next >= length || (text.charAt(next) != '}' && text.charAt(next) != ']')) out.append(c);
            } else {
                out.append(c);
            }
        }
        return out.toString();
    }
}
