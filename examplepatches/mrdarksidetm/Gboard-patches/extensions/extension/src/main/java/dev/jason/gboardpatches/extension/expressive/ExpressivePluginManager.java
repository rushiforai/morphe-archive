package dev.jason.gboardpatches.extension.expressive;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/** Registry and importer for built-in and user-imported Expressive Keyboard skins and JS mods. */
public final class ExpressivePluginManager {
    private static final Pattern HEADER_COMMENT_PATTERN =
            Pattern.compile("/\\*\\s*@plugin([\\s\\S]*?)\\*/");
    private static final Map<String, String> EXTERNAL_JSON_CACHE = new LinkedHashMap<>();

    private ExpressivePluginManager() {
    }

    public enum Kind {
        SKIN,
        SCRIPT_MOD,
        HYBRID
    }

    public static final class ConfigField {
        public final String id;
        public final String title;
        public final String type;
        public final String description;
        public final Object defaultValue;
        public final float min;
        public final float max;
        public final float step;
        public final List<String[]> choices;
        public final JSONObject presetValues;

        public ConfigField(String id, String title, String type, String description,
                Object defaultValue, float min, float max, float step,
                List<String[]> choices, JSONObject presetValues) {
            this.id = id;
            this.title = title;
            this.type = type;
            this.description = description;
            this.defaultValue = defaultValue;
            this.min = min;
            this.max = max;
            this.step = step;
            this.choices = choices;
            this.presetValues = presetValues;
        }
    }

    public static final class PluginInfo {
        public final String id;
        public final String name;
        public final String version;
        public final String author;
        public final String description;
        public final String icon;
        public final Kind kind;
        public final boolean builtIn;
        public final boolean enabledByDefault;
        public final String fileName;
        public final String rawContent;
        public final String scriptBody;
        public final List<ConfigField> configFields;

        public PluginInfo(String id, String name, String version, String author,
                String description, String icon, Kind kind, boolean builtIn,
                boolean enabledByDefault, String fileName, String rawContent,
                String scriptBody, List<ConfigField> configFields) {
            this.id = id;
            this.name = name;
            this.version = version;
            this.author = author;
            this.description = description;
            this.icon = icon;
            this.kind = kind;
            this.builtIn = builtIn;
            this.enabledByDefault = enabledByDefault;
            this.fileName = fileName;
            this.rawContent = rawContent;
            this.scriptBody = scriptBody;
            this.configFields = configFields;
        }
    }

    public static List<PluginInfo> listAllPlugins(Context context) {
        List<PluginInfo> list = new ArrayList<>();
        EXTERNAL_JSON_CACHE.clear();
        for (Map.Entry<String, String> entry : ExpressiveBuiltInPluginData.allEncoded().entrySet()) {
            String name = entry.getKey();
            if ("plugin-bridge.js".equals(name) || "prelude-extra.js".equals(name)) {
                continue;
            }
            String content = ExpressiveBuiltInPluginData.readUtf8(name);
            PluginInfo info = parsePlugin(name, content, true);
            if (info != null) {
                list.add(info);
            }
        }
        if (context != null) {
            File extDir = new File(ExpressiveSettings.expressiveFilesDir(context), "plugins");
            File[] files = extDir.listFiles();
            if (files != null) {
                for (File f : files) {
                    if (!f.isFile()) continue;
                    String fn = f.getName();
                    if (!fn.endsWith(".json") && !fn.endsWith(".js")) continue;
                    try {
                        String raw = readFileUtf8(f);
                        PluginInfo info = parsePlugin(fn, raw, false);
                        if (info != null) {
                            list.add(info);
                            if (info.kind == Kind.SKIN || info.kind == Kind.HYBRID) {
                                EXTERNAL_JSON_CACHE.put(info.id, raw);
                            }
                        }
                    } catch (Throwable ignored) {
                    }
                }
            }
        }
        return list;
    }

    public static String readExternalPluginJson(String pluginId) {
        return EXTERNAL_JSON_CACHE.get(pluginId);
    }

    public static boolean isPluginEnabled(SharedPreferences prefs, PluginInfo info) {
        if (info == null) return false;
        Set<String> enabled = ExpressiveSettings.readEnabledPluginIds(prefs);
        if (enabled.contains(info.id)) return true;
        return info.enabledByDefault && enabled.isEmpty();
    }

    public static PluginInfo importPluginBytes(Context context, String fileName, byte[] data)
            throws Exception {
        if (context == null || data == null || data.length == 0) {
            throw new IllegalArgumentException("Empty plugin file");
        }
        File pluginsDir = new File(ExpressiveSettings.expressiveFilesDir(context), "plugins");
        if (!pluginsDir.exists() && !pluginsDir.mkdirs()) {
            throw new IllegalStateException("Unable to create plugins directory");
        }

        String lower = fileName == null ? "" : fileName.toLowerCase();
        if (lower.endsWith(".zip")) {
            return importZipPlugin(pluginsDir, fileName, data);
        }
        String raw = new String(data, StandardCharsets.UTF_8);
        PluginInfo parsed = parsePlugin(fileName != null ? fileName : "custom.js", raw, false);
        if (parsed == null) {
            throw new IllegalArgumentException("Invalid Expressive plugin format");
        }
        String safeFile = parsed.id.replaceAll("[^A-Za-z0-9._-]", "_")
                + (lower.endsWith(".json") ? ".json" : ".js");
        writeFileUtf8(new File(pluginsDir, safeFile), raw);
        return parsed;
    }

    public static boolean deleteExternalPlugin(Context context, PluginInfo info) {
        if (context == null || info == null || info.builtIn) return false;
        File pluginsDir = new File(ExpressiveSettings.expressiveFilesDir(context), "plugins");
        File target = new File(pluginsDir, info.fileName);
        return target.isFile() && target.delete();
    }

    private static PluginInfo importZipPlugin(File pluginsDir, String zipName, byte[] zipBytes)
            throws Exception {
        String manifestJson = null;
        String scriptJs = null;
        try (ZipInputStream zis = new ZipInputStream(new ByteArrayInputStream(zipBytes))) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                if (entry.isDirectory()) continue;
                String ename = entry.getName().toLowerCase();
                if (ename.endsWith("manifest.json") || ename.endsWith("plugin.json")) {
                    manifestJson = readZipEntryText(zis);
                } else if (ename.endsWith(".js") && scriptJs == null) {
                    scriptJs = readZipEntryText(zis);
                } else if (ename.endsWith(".json") && manifestJson == null) {
                    manifestJson = readZipEntryText(zis);
                }
            }
        }
        if (manifestJson == null && scriptJs == null) {
            throw new IllegalArgumentException("Zip contains no Expressive plugin files");
        }
        String combined;
        String outName;
        if (scriptJs != null && manifestJson != null && !scriptJs.contains("@plugin")) {
            combined = "/* @plugin\n" + manifestJson + "\n*/\n" + scriptJs;
            outName = zipName.replaceAll("\\.zip$", ".js");
        } else if (scriptJs != null) {
            combined = scriptJs;
            outName = zipName.replaceAll("\\.zip$", ".js");
        } else {
            combined = manifestJson;
            outName = zipName.replaceAll("\\.zip$", ".json");
        }
        PluginInfo parsed = parsePlugin(outName, combined, false);
        if (parsed == null) {
            throw new IllegalArgumentException("Invalid plugin archive");
        }
        String safeFile = parsed.id.replaceAll("[^A-Za-z0-9._-]", "_")
                + (outName.endsWith(".json") ? ".json" : ".js");
        writeFileUtf8(new File(pluginsDir, safeFile), combined);
        return parsed;
    }

    static PluginInfo parsePlugin(String fileName, String raw, boolean builtIn) {
        if (raw == null || raw.trim().isEmpty()) return null;
        try {
            JSONObject meta;
            String scriptBody = "";
            if (fileName.endsWith(".json")) {
                meta = new JSONObject(raw);
            } else {
                Matcher m = HEADER_COMMENT_PATTERN.matcher(raw);
                if (m.find()) {
                    meta = new JSONObject(m.group(1));
                    scriptBody = raw.substring(m.end()).trim();
                } else {
                    meta = new JSONObject();
                    meta.put("id", "user." + fileName.replaceAll("[^A-Za-z0-9._-]", "_"));
                    meta.put("name", fileName);
                    scriptBody = raw;
                }
            }
            String id = meta.optString("id", fileName);
            String name = meta.optString("name", id);
            String version = meta.optString("version", "1.0");
            String author = meta.optString("author", "Expressive Keyboard");
            String description = meta.optString("description", "");
            String icon = meta.optString("icon", "✨");
            boolean enabledByDefault = meta.optBoolean("enabledByDefault", false);
            boolean hasSkin = meta.has("skin");
            boolean hasScript = !scriptBody.isEmpty() || meta.has("script");
            if (meta.has("script") && scriptBody.isEmpty()) {
                scriptBody = meta.optString("script", "");
            }
            Kind kind = hasSkin && hasScript ? Kind.HYBRID
                    : (hasScript ? Kind.SCRIPT_MOD : Kind.SKIN);
            List<ConfigField> fields = parseConfigFields(meta.optJSONArray("config"));
            return new PluginInfo(id, name, version, author, description, icon, kind,
                    builtIn, enabledByDefault, fileName, raw, scriptBody, fields);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static List<ConfigField> parseConfigFields(JSONArray arr) {
        if (arr == null) return Collections.emptyList();
        List<ConfigField> out = new ArrayList<>();
        for (int i = 0; i < arr.length(); i++) {
            JSONObject jo = arr.optJSONObject(i);
            if (jo == null) continue;
            String type = jo.optString("type", "");
            if ("tab".equals(type) || "section".equals(type)) continue;
            String id = jo.optString("id", "");
            if (id.isEmpty()) continue;
            String title = jo.optString("title", id);
            String desc = jo.optString("description", "");
            Object def = jo.opt("default");
            float min = (float) jo.optDouble("min", 0.0);
            float max = (float) jo.optDouble("max", 100.0);
            float step = (float) jo.optDouble("step", 1.0);
            List<String[]> choices = new ArrayList<>();
            JSONArray ch = jo.optJSONArray("choices");
            if (ch != null) {
                for (int j = 0; j < ch.length(); j++) {
                    JSONObject cj = ch.optJSONObject(j);
                    if (cj != null) {
                        choices.add(new String[]{cj.optString("id", ""), cj.optString("title", "")});
                    }
                }
            }
            out.add(new ConfigField(id, title, type, desc, def, min, max, step, choices,
                    jo.optJSONObject("values")));
        }
        return out;
    }

    private static String readZipEntryText(ZipInputStream zis) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[4096];
        int total = 0;
        int n;
        while ((n = zis.read(buf)) != -1) {
            total += n;
            if (total > 512 * 1024) throw new IllegalStateException("Plugin file too large");
            out.write(buf, 0, n);
        }
        return new String(out.toByteArray(), StandardCharsets.UTF_8);
    }

    private static String readFileUtf8(File f) throws Exception {
        byte[] buf = new byte[(int) Math.min(f.length(), 512 * 1024)];
        try (FileInputStream fis = new FileInputStream(f)) {
            int read = fis.read(buf);
            return read > 0 ? new String(buf, 0, read, StandardCharsets.UTF_8) : "";
        }
    }

    private static void writeFileUtf8(File f, String content) throws Exception {
        try (FileOutputStream fos = new FileOutputStream(f)) {
            fos.write(content.getBytes(StandardCharsets.UTF_8));
        }
    }
}
