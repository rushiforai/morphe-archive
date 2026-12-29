package app.morphe.extension.swiftkey.mods.theme;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

final class ThemeStudioArchive {
    static final int FILE_LIMIT = 32 * 1024 * 1024;
    static final int IMAGE_LIMIT = 4 * 1024 * 1024;
    private static final int JSON_LIMIT = 2 * 1024 * 1024;
    private static final int TOTAL_LIMIT = 64 * 1024 * 1024;
    private static final int ENTRY_LIMIT = 512;
    private static final String MANIFEST = "theme-studio.json";
    private static final String FORMAT = "swiftkey-theme-studio";

    static final class Snapshot {
        final String styleJson;
        final Map<String, byte[]> icons;
        final Map<String, byte[]> textures;
        final JSONArray rules;
        final JSONObject config;

        Snapshot(String styleJson, Map<String, byte[]> icons, Map<String, byte[]> textures,
                 JSONArray rules, JSONObject config) {
            this.styleJson = styleJson;
            this.icons = icons;
            this.textures = textures;
            this.rules = rules;
            this.config = config;
        }
    }

    static byte[] encode(Snapshot snapshot) throws IOException, JSONException {
        validateRules(snapshot);
        JSONObject config = new JSONObject(snapshot.config.toString());
        String spaceMode = config.getString("spaceMode");
        config.remove("spaceMode");
        JSONObject manifest = new JSONObject().put("format", FORMAT).put("version", 1)
                .put("iconRules", snapshot.rules).put("spaceMode", spaceMode).put("studioConfig", config);
        Map<String, byte[]> files = new LinkedHashMap<>();
        files.put(MANIFEST, manifest.toString().getBytes(StandardCharsets.UTF_8));
        files.put("style.json", snapshot.styleJson.getBytes(StandardCharsets.UTF_8));
        snapshot.icons.forEach((name, bytes) -> files.put("icons/" + name, bytes));
        snapshot.textures.forEach((name, bytes) -> files.put("textures/" + name, bytes));
        if (files.size() > ENTRY_LIMIT) throw new IOException("Too many ZIP entries");
        int total = 0;
        Set<String> names = new HashSet<>();
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (ZipOutputStream zip = new ZipOutputStream(buffer)) {
            for (Map.Entry<String, byte[]> file : files.entrySet()) {
                String name = file.getKey();
                validateName(name, names);
                byte[] data = file.getValue();
                total += data.length;
                if (data.length > entryLimit(name) || total > TOTAL_LIMIT) throw sizeError();
                zip.putNextEntry(new ZipEntry(name));
                zip.write(data);
                zip.closeEntry();
            }
        }
        if (buffer.size() > FILE_LIMIT) throw sizeError();
        return buffer.toByteArray();
    }

    static Snapshot read(byte[] bytes) throws IOException {
        if (bytes == null) return null;
        if (bytes.length > FILE_LIMIT) throw sizeError();
        if (!isZip(bytes)) return null;
        Map<String, byte[]> files = new LinkedHashMap<>();
        Set<String> names = new HashSet<>();
        int total = 0;
        try (ZipInputStream zip = new ZipInputStream(new ByteArrayInputStream(bytes))) {
            ZipEntry entry;
            byte[] chunk = new byte[8192];
            while ((entry = zip.getNextEntry()) != null) {
                String name = entry.getName();
                validateName(entry.isDirectory() ? name.substring(0, name.length() - 1) : name, names);
                if (names.size() > ENTRY_LIMIT) throw new IOException("Too many ZIP entries");
                ByteArrayOutputStream data = new ByteArrayOutputStream();
                int count;
                while ((count = zip.read(chunk)) != -1) {
                    total += count;
                    if (total > TOTAL_LIMIT || data.size() + count > entryLimit(name)) throw sizeError();
                    data.write(chunk, 0, count);
                }
                if (!entry.isDirectory()) files.put(name, data.toByteArray());
            }
        }
        if (!files.containsKey(MANIFEST)) return null;
        if (!hasEndRecord(bytes)) throw new IOException("Incomplete theme ZIP");
        try {
            ThemeJsonSanitizer.SanitizeResult manifestRes = ThemeJsonSanitizer.sanitizeJson(text(files.remove(MANIFEST)));
            if (!manifestRes.isOk()) throw new IOException("Invalid theme ZIP manifest: " + manifestRes.errorMessage);
            JSONObject manifest = manifestRes.parsed;
            if (!FORMAT.equals(manifest.getString("format")) || manifest.getInt("version") != 1) {
                throw new IOException("Unsupported theme ZIP version");
            }
            ThemeJsonSanitizer.SanitizeResult styleRes = ThemeJsonSanitizer.sanitizeJson(text(files.remove("style.json")));
            if (!styleRes.isOk()) throw new IOException("Invalid theme ZIP style.json: " + styleRes.errorMessage);
            String styleJson = styleRes.cleanedJson;
            Map<String, byte[]> icons = new LinkedHashMap<>();
            Map<String, byte[]> textures = new LinkedHashMap<>();
            for (Map.Entry<String, byte[]> file : files.entrySet()) {
                String name = file.getKey();
                if (name.startsWith("icons/")) icons.put(name.substring(6), file.getValue());
                else if (name.startsWith("textures/")) textures.put(name.substring(9), file.getValue());
                else throw new IOException("Unexpected ZIP entry: " + name);
            }
            JSONObject config = manifest.getJSONObject("studioConfig").put("spaceMode", manifest.getString("spaceMode"));
            Snapshot snapshot = new Snapshot(styleJson, icons, textures, manifest.getJSONArray("iconRules"), config);
            validateRules(snapshot);
            for (String path : texturePaths(StudioStyle.child(new JSONObject(styleJson), "assets"))) {
                if (!textures.containsKey(path)) throw new IOException("Missing texture: " + path);
            }
            return snapshot;
        } catch (JSONException error) {
            throw new IOException("Invalid theme ZIP manifest or style", error);
        }
    }

    static Set<String> texturePaths(JSONObject assets) throws JSONException, IOException {
        Set<String> paths = new TreeSet<>();
        for (java.util.Iterator<String> it = assets.keys(); it.hasNext();) {
            JSONObject asset = assets.optJSONObject(it.next());
            JSONObject resolutions = asset == null ? null : asset.optJSONObject("resolutions");
            if (resolutions == null) continue;
            for (java.util.Iterator<String> sizes = resolutions.keys(); sizes.hasNext();) {
                JSONObject resolution = resolutions.optJSONObject(sizes.next());
                if (resolution == null || !resolution.has("path")) continue;
                String path = resolution.getString("path");
                validateName(path, new HashSet<>());
                if (path.contains("..") || !path.equals(path.trim())) throw new IOException("Invalid texture path: " + path);
                paths.add(path);
            }
        }
        return paths;
    }

    static boolean isZip(byte[] bytes) {
        return bytes.length >= 4 && bytes[0] == 'P' && bytes[1] == 'K' && bytes[2] == 3 && bytes[3] == 4;
    }

    private static boolean hasEndRecord(byte[] bytes) {
        for (int i = bytes.length - 22; i >= Math.max(0, bytes.length - 65557); i--) {
            if (bytes[i] == 'P' && bytes[i + 1] == 'K' && bytes[i + 2] == 5 && bytes[i + 3] == 6
                    && i + 22 + (bytes[i + 20] & 255) + ((bytes[i + 21] & 255) << 8) == bytes.length) return true;
        }
        return false;
    }

    private static void validateRules(Snapshot snapshot) throws JSONException, IOException {
        String mode = snapshot.config.getString("spaceMode");
        if (!mode.equals("theme") && !mode.equals("hidden") && !mode.equals("image")) {
            throw new IOException("Unknown spacebar mode");
        }
        for (String name : snapshot.icons.keySet()) {
            if (name.contains("/") || name.contains("..") || !name.equals(name.trim())
                    || !name.toLowerCase(Locale.ROOT).endsWith(".png")) {
                throw new IOException("Invalid PNG name: " + name);
            }
        }
        Set<String> ids = new HashSet<>();
        for (int i = 0; i < snapshot.rules.length(); i++) {
            JSONObject rule = snapshot.rules.getJSONObject(i);
            String id = rule.getString("id");
            if (id.trim().isEmpty() || !ids.add(id) || rule.getString("label").trim().isEmpty()) {
                throw new IOException("Invalid icon assignment");
            }
            String name = rule.getString("file");
            if (!snapshot.icons.containsKey(name)) throw new IOException("Missing PNG: " + name);
        }
    }

    private static void validateName(String name, Set<String> names) throws IOException {
        if (name.length() > 512 || name.contains("\\") || name.contains(":")
                || name.chars().anyMatch(Character::isISOControl)) throw new IOException("Invalid ZIP path");
        for (String part : name.split("/", -1)) {
            if (part.isEmpty() || part.equals(".") || part.equals("..")) throw new IOException("Invalid ZIP path");
        }
        if (!names.add(name.toLowerCase(Locale.ROOT))) throw new IOException("Duplicate ZIP path: " + name);
    }

    private static int entryLimit(String name) {
        return name.equals(MANIFEST) || name.equals("style.json") ? JSON_LIMIT : IMAGE_LIMIT;
    }

    private static String text(byte[] data) throws IOException {
        if (data == null) throw new IOException("Missing style.json");
        return new String(data, StandardCharsets.UTF_8);
    }

    private static IOException sizeError() {
        return new IOException("Theme ZIP exceeds size limits");
    }
}
