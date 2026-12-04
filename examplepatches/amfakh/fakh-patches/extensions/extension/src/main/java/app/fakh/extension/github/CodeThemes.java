/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.github;

import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Color;
import android.util.SparseArray;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.zip.ZipFile;

import app.fakh.extension.shared.AppRuntime;
import app.fakh.extension.shared.Features;

/**
 * The VS Code color themes saved on the phone, and the colors of code they give the app.
 *
 * GitHub sends highlighted code as HTML whose classes the app paints with a color resource per kind of token, such as
 * {@code k} for keywords. A theme is turned into a color per such resource when it is installed, from the TextMate
 * scope each kind of token stands for. The app's background stays, so a theme only colors code in the mode it is
 * made for: one theme is chosen for light mode and one for dark mode.
 */
public final class CodeThemes {
    /** The id of the color theme feature, which the patch registers. */
    public static final String KEY = "fakh_code_theme";
    /**
     * What light mode looks like: a theme as "extension/label", {@link #MATERIAL_YOU} for the wallpaper's colors, or
     * empty for GitHub's own colors.
     */
    static final String LIGHT = "fakh_code_theme_light";
    /** What dark mode looks like, as {@link #LIGHT}. */
    static final String DARK = "fakh_code_theme_dark";
    /** The choice of the wallpaper's colors. */
    static final String MATERIAL_YOU = "material_you";
    /** The file of a saved extension's folder that holds its themes, already turned into the app's colors. */
    private static final String THEMES_FILE = "themes.json";

    /**
     * The app's color resource of each kind of token, and the scope of a token of that kind. A theme rule whose
     * selector is the longest prefix of the scope gives the color, as in VS Code.
     */
    static final String[][] SCOPES = {
            {"k", "keyword.control"},
            {"c", "comment.line.double-slash"},
            {"pds", "string.quoted.double"},
            {"c1", "constant.numeric"},
            {"e", "entity.name.function"},
            {"ent", "entity.name.tag"},
            {"s1", "variable.other.readwrite"},
            {"smw", "variable.parameter"},
            {"cce", "constant.character.escape"},
            {"corl", "markup.underline.link"},
            {"mh", "markup.heading"},
            {"mb", "markup.bold"},
            {"mi", "markup.italic"},
            {"ml", "punctuation.definition.list.begin.markdown"},
            {"mc", "markup.changed"},
            {"md", "markup.deleted"},
            {"mi1", "markup.inserted"},
            {"mdr", "meta.diff.range"},
            {"bu", "invalid.broken"},
    };

    /** The names of the color resources the app asked for, by id; an empty name for resources of other packages. */
    private static final SparseArray<String> NAMES = new SparseArray<>();
    private static volatile Map<String, Integer> lightColors;
    private static volatile Map<String, Integer> darkColors;

    private CodeThemes() {
    }

    /** One theme of a saved extension. */
    static final class Theme {
        /** The extension folder and the label, as "extension/label". */
        final String id;
        final String label;
        /** The namespace and the name of the extension, as "owner/name". */
        final String extension;
        final String extensionName;
        final boolean dark;
        final int background;
        final int foreground;
        /** The color of links and focus, which takes the place of the wallpaper's accent. */
        final int accent;
        /** The color of each of the app's token resources the theme has a rule for. */
        final Map<String, Integer> colors;
        final File dir;

        private Theme(File dir, JSONObject meta, JSONObject theme) throws JSONException {
            this.dir = dir;
            label = theme.getString("label");
            id = dir.getName() + "/" + label;
            extension = meta.optString("name", dir.getName());
            extensionName = meta.optString("displayName", extension);
            dark = theme.getBoolean("dark");
            background = theme.getInt("background");
            foreground = theme.getInt("foreground");
            colors = new HashMap<>();
            JSONObject tokens = theme.getJSONObject("tokens");
            for (Iterator<String> keys = tokens.keys(); keys.hasNext(); ) {
                String key = keys.next();
                colors.put(key, tokens.getInt(key));
            }
            accent = theme.optInt("accent", colors.containsKey("k") ? colors.get("k") : foreground);
        }

        /** The publisher of the extension. */
        String publisher() {
            int slash = extension.indexOf('/');
            return slash > 0 ? extension.substring(0, slash) : extension;
        }

        /** The logo of the extension, or null when it has none. */
        File logo() {
            File logo = new File(dir, IconThemeInstaller.LOGO_FILE);
            return logo.isFile() ? logo : null;
        }
    }

    /** The folder that keeps a folder per saved extension. */
    static File root() {
        return new File(AppRuntime.application().getFilesDir(), "fakh_code_themes");
    }

    /** The saved themes, by name. */
    static List<Theme> list() {
        List<Theme> themes = new ArrayList<>();
        File[] dirs = root().listFiles(File::isDirectory);
        if (dirs == null) return themes;
        for (File dir : dirs) themes.addAll(read(dir));
        themes.sort(Comparator.comparing(theme -> theme.label.toLowerCase(Locale.ROOT)));
        return themes;
    }

    /** The themes of one saved extension, empty when its folder holds none. */
    private static List<Theme> read(File dir) {
        List<Theme> themes = new ArrayList<>();
        try {
            JSONObject meta = new JSONObject(text(new File(dir, SavedTheme.META_FILE)));
            JSONArray saved = new JSONArray(text(new File(dir, THEMES_FILE)));
            for (int i = 0; i < saved.length(); i++) themes.add(new Theme(dir, meta, saved.getJSONObject(i)));
        } catch (IOException | JSONException e) {
            themes.clear();
        }
        return themes;
    }

    /**
     * What a mode looks like: a theme id, {@link #MATERIAL_YOU}, or empty for GitHub's colors. Until one is chosen,
     * the Material You switch of earlier versions decides between the wallpaper's colors and GitHub's.
     */
    static String choice(boolean dark) {
        return Features.text(dark ? DARK : LIGHT,
                Features.on(MaterialYou.MATERIAL_YOU) ? MATERIAL_YOU : "");
    }

    /** Whether a mode takes the wallpaper's colors: Material You is patched in and chosen for the mode. */
    static boolean materialYou(boolean dark) {
        return Features.has(MaterialYou.MATERIAL_YOU) && MATERIAL_YOU.equals(choice(dark));
    }

    /** The theme chosen for a mode, or null for GitHub's or the wallpaper's colors. */
    static Theme chosen(boolean dark) {
        if (!Features.has(KEY)) return null;
        String id = choice(dark);
        int slash = id.indexOf('/');
        if (slash < 0) return null;
        for (Theme theme : read(new File(root(), id.substring(0, slash)))) {
            if (theme.id.equals(id)) return theme;
        }
        return null;
    }

    /** Chooses what a mode looks like: a theme id, {@link #MATERIAL_YOU}, or empty for GitHub's colors. */
    static void choose(boolean dark, String choice) {
        Features.setText(dark ? DARK : LIGHT, choice);
        if (dark) darkColors = null;
        else lightColors = null;
    }

    /** Removes a saved extension and all its themes, and stops using any of them. */
    static void delete(File dir) {
        String prefix = dir.getName() + "/";
        if (choice(false).startsWith(prefix)) choose(false, "");
        if (choice(true).startsWith(prefix)) choose(true, "");
        IconThemeInstaller.deleteTree(dir);
    }

    /**
     * The color the app paints a token with: the chosen theme's color for the token's resource, or the resource's own.
     * A resource whose name ends in {@code _dark} is the dark one, any other follows the mode of the context.
     *
     * @param context The context the app reads the color with.
     * @param id      The color resource.
     * @return The color.
     */
    public static int color(Context context, int id) {
        String name;
        synchronized (NAMES) {
            name = NAMES.get(id);
            if (name == null) {
                try {
                    Resources resources = context.getResources();
                    name = resources.getResourcePackageName(id).equals(context.getPackageName())
                            ? resources.getResourceEntryName(id) : "";
                } catch (Resources.NotFoundException e) {
                    name = "";
                }
                NAMES.put(id, name);
            }
        }
        if (!name.isEmpty()) {
            boolean dark = name.endsWith("_dark");
            if (dark) name = name.substring(0, name.length() - 5);
            else dark = (context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                    == Configuration.UI_MODE_NIGHT_YES;
            Integer themed = colors(dark).get(name);
            if (themed != null) return themed;
        }
        return context.getColor(id);
    }

    /** The token colors of the theme chosen for a mode, read once. */
    private static Map<String, Integer> colors(boolean dark) {
        Map<String, Integer> colors = dark ? darkColors : lightColors;
        if (colors != null) return colors;
        Theme theme;
        try {
            theme = chosen(dark);
        } catch (RuntimeException e) {
            theme = null;
        }
        colors = theme == null ? new HashMap<>() : theme.colors;
        if (dark) darkColors = colors;
        else lightColors = colors;
        return colors;
    }

    /** Forgets the token colors read so far, since a reinstall may have changed the colors of a theme in use. */
    static void reload() {
        lightColors = null;
        darkColors = null;
    }

    /** Turns every color theme of an extension archive into the app's colors and keeps them in [dir]. */
    static JSONObject extract(File vsix, File dir) throws IOException {
        try (ZipFile zip = new ZipFile(vsix)) {
            JSONObject manifest = new JSONObject(jsonc(IconThemeInstaller.text(zip, "extension/package.json")));
            JSONObject strings = null;
            if (zip.getEntry("extension/package.nls.json") != null) {
                strings = new JSONObject(jsonc(IconThemeInstaller.text(zip, "extension/package.nls.json")));
            }
            JSONArray contributed = manifest.optJSONObject("contributes") == null ? null
                    : manifest.getJSONObject("contributes").optJSONArray("themes");
            JSONArray themes = new JSONArray();
            for (int i = 0; contributed != null && i < contributed.length(); i++) {
                JSONObject entry = contributed.getJSONObject(i);
                String path = IconThemeInstaller.normalize("extension/" + entry.optString("path"));
                String label = entry.optString("label", entry.optString("id", path));
                // A label like "%theme.dark%" is looked up in the extension's strings.
                if (strings != null && label.length() > 2 && label.startsWith("%") && label.endsWith("%")) {
                    label = strings.optString(label.substring(1, label.length() - 1), label);
                }
                String ui = entry.optString("uiTheme", "vs-dark");
                boolean dark = ui.equals("vs-dark") || ui.equals("hc-black");
                JSONObject colors = new JSONObject();
                JSONArray rules = new JSONArray();
                try {
                    load(zip, path, colors, rules, 0);
                } catch (IOException | JSONException e) {
                    // A theme in another format, such as a .tmTheme file, is left out.
                    continue;
                }
                int background = parse(colors.optString("editor.background"), dark ? 0xFF1E1E1E : 0xFFFFFFFF);
                int foreground = parse(colors.optString("editor.foreground",
                        colors.optString("foreground")), dark ? 0xFFD4D4D4 : 0xFF000000);
                int accent = 0;
                float vivid = 0;
                for (String key : new String[]{"textLink.foreground", "button.background", "activityBarBadge.background",
                        "progressBar.background", "focusBorder"}) {
                    int candidate = parse(colors.optString(key), 0);
                    if (candidate == 0) continue;
                    float[] hsv = new float[3];
                    Color.colorToHSV(candidate, hsv);
                    // Saturation weighs in only where the color is bright enough to show.
                    float score = hsv[1] * Math.min(1f, hsv[2] * 2f);
                    if (score > vivid) {
                        vivid = score;
                        accent = candidate;
                    }
                }
                JSONObject tokens = new JSONObject();
                for (String[] scope : SCOPES) {
                    Integer color = resolve(rules, scope[1]);
                    if (color == null && scope[0].equals("s1")) color = foreground;
                    if (color != null) tokens.put(scope[0], color);
                }
                if (accent == 0) accent = tokens.optInt("k", foreground);
                themes.put(new JSONObject().put("label", label).put("dark", dark).put("accent", accent)
                        .put("background", background).put("foreground", foreground).put("tokens", tokens));
            }
            if (themes.length() == 0) throw new IOException("The extension has no color theme");
            if (!dir.mkdirs()) throw new IOException("No folder");
            try (OutputStream out = new FileOutputStream(new File(dir, THEMES_FILE))) {
                out.write(themes.toString().getBytes(StandardCharsets.UTF_8));
            }
            return new JSONObject().put("themes", themes.length());
        } catch (JSONException e) {
            throw new IOException("The extension is not readable", e);
        }
    }

    /**
     * Reads a theme file and the files it includes, the included first, into its workbench colors and its token rules.
     */
    private static void load(ZipFile zip, String path, JSONObject colors, JSONArray rules, int depth)
            throws IOException, JSONException {
        if (depth > 5) throw new IOException("Includes too deep");
        JSONObject theme = new JSONObject(jsonc(IconThemeInstaller.text(zip, path)));
        String dir = path.substring(0, path.lastIndexOf('/') + 1);
        String include = theme.optString("include", "");
        if (!include.isEmpty()) load(zip, IconThemeInstaller.normalize(dir + include), colors, rules, depth + 1);
        JSONObject own = theme.optJSONObject("colors");
        if (own != null) {
            for (Iterator<String> keys = own.keys(); keys.hasNext(); ) {
                String key = keys.next();
                colors.put(key, own.get(key));
            }
        }
        Object tokens = theme.opt("tokenColors");
        if (tokens instanceof String) {
            String file = (String) tokens;
            if (!file.endsWith(".json")) throw new IOException("Unsupported token colors");
            tokens = new JSONArray(jsonc(IconThemeInstaller.text(zip, IconThemeInstaller.normalize(dir + file))));
        }
        if (tokens instanceof JSONArray) {
            JSONArray array = (JSONArray) tokens;
            for (int i = 0; i < array.length(); i++) rules.put(array.get(i));
        }
    }

    /**
     * The foreground the rules give a token of [scope]: the rule whose selector is the longest prefix of the scope,
     * the later one on a tie. Selectors of nested scopes and exclusions, which have a space, are skipped.
     */
    private static Integer resolve(JSONArray rules, String scope) {
        Integer color = null;
        int best = -1;
        for (int i = 0; i < rules.length(); i++) {
            JSONObject rule = rules.optJSONObject(i);
            JSONObject settings = rule == null ? null : rule.optJSONObject("settings");
            String foreground = settings == null ? "" : settings.optString("foreground");
            if (foreground.isEmpty()) continue;
            Object scopes = rule.opt("scope");
            List<String> selectors = new ArrayList<>();
            if (scopes instanceof String) {
                for (String part : ((String) scopes).split(",")) selectors.add(part.trim());
            } else if (scopes instanceof JSONArray) {
                JSONArray array = (JSONArray) scopes;
                for (int j = 0; j < array.length(); j++) selectors.add(array.optString(j).trim());
            }
            for (String selector : selectors) {
                if (selector.isEmpty() || selector.contains(" ")) continue;
                if (!scope.equals(selector) && !scope.startsWith(selector + ".")) continue;
                int length = selector.split("\\.").length;
                if (length < best) continue;
                int parsed = parse(foreground, 0);
                if (parsed == 0) continue;
                best = length;
                color = parsed;
            }
        }
        return color;
    }

    /** A color written as #rgb, #rgba, #rrggbb or #rrggbbaa, or [fallback] when it is none of these. */
    static int parse(String value, int fallback) {
        if (value == null || !value.startsWith("#")) return fallback;
        String hex = value.substring(1);
        if (hex.length() == 3 || hex.length() == 4) {
            StringBuilder longer = new StringBuilder();
            for (char c : hex.toCharArray()) longer.append(c).append(c);
            hex = longer.toString();
        }
        try {
            if (hex.length() == 6) return 0xFF000000 | Integer.parseInt(hex, 16);
            if (hex.length() == 8) {
                long rgba = Long.parseLong(hex, 16);
                return (int) ((rgba & 0xFF) << 24 | rgba >> 8);
            }
        } catch (NumberFormatException e) {
            return fallback;
        }
        return fallback;
    }

    /** JSON with comments and trailing commas, as VS Code theme files are, turned into plain JSON. */
    static String jsonc(String text) {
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
            } else if (c == '/' && i + 1 < length && text.charAt(i + 1) == '*') {
                int end = text.indexOf("*/", i + 2);
                i = end < 0 ? length : end + 1;
            } else if (c == ',') {
                int next = i + 1;
                while (next < length && Character.isWhitespace(text.charAt(next))) next++;
                if (next < length && (text.charAt(next) == '}' || text.charAt(next) == ']')) continue;
                out.append(c);
            } else {
                out.append(c);
            }
        }
        return out.toString();
    }

    /**
     * The color a token resource has without a theme, for the card of the app's colors.
     *
     * @param context A context in the mode of the card, from {@link #inMode}.
     */
    static int ownColor(Context context, String name) {
        int id = context.getResources().getIdentifier(name, "color", context.getPackageName());
        return id == 0 ? Color.GRAY : context.getColor(id);
    }

    /** A context that reads resources in light or dark mode, whatever mode the phone is in. */
    static Context inMode(Context context, boolean dark) {
        Configuration config = new Configuration(context.getResources().getConfiguration());
        config.uiMode = (config.uiMode & ~Configuration.UI_MODE_NIGHT_MASK)
                | (dark ? Configuration.UI_MODE_NIGHT_YES : Configuration.UI_MODE_NIGHT_NO);
        return context.createConfigurationContext(config);
    }

    private static String text(File file) throws IOException {
        return new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
    }
}
