package dev.jason.gboardpatches.extension.backuprestore.gboarddata;

import android.content.SharedPreferences;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.zip.*;
import org.json.*;

/** Portable archive for Gboard's personal data. */
public final class GboardDataBackupArchive {
    public static final String FORMAT = "gboard.data.backup", CANONICAL_FILE_NAME = "gboard-data-backup.zip",
            MIME_TYPE = "application/zip", MANIFEST_ENTRY = "manifest.json",
            SETTINGS_ID = "gboard.settings", SETTINGS_CATEGORY = "settings";
    public static final int SCHEMA = 1;
    static final String PROVIDER_PREFIX = "providers/", SETTINGS_ENTRY = "settings/default_preferences.json";
    private static final int MAX_MANIFEST_BYTES = 1024 * 1024, MAX_NAME_LENGTH = 200;

    private GboardDataBackupArchive() { }

    static String providerEntryName(String providerId, String key) {
        return PROVIDER_PREFIX + requireSafeName(providerId, "provider id") + "/" + requireSafeName(key, "provider key");
    }

    static String requireSafeName(String value, String label) {
        if (!isSafeName(value)) throw new IllegalArgumentException("Unsafe " + label + ": " + value);
        return value;
    }

    static boolean isSafeName(String value) {
        if (value == null || value.isEmpty() || value.length() > MAX_NAME_LENGTH || ".".equals(value) || "..".equals(value)) return false;
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i); if (c == '/' || c == '\\' || c < 0x20 || c == 0x7f) return false;
        }
        return true;
    }

    public static Manifest readManifest(byte[] archive) throws IOException {
        if (archive == null || archive.length == 0) throw new IOException("Backup file is empty");
        try (ZipInputStream input = new ZipInputStream(new ByteArrayInputStream(archive))) {
            for (ZipEntry e; (e = input.getNextEntry()) != null;) {
                if (MANIFEST_ENTRY.equals(e.getName())) return Manifest.parse(readBounded(input, MAX_MANIFEST_BYTES));
            }
        }
        throw new IOException("Backup manifest is missing");
    }

    static Manifest readManifest(ZipFile archive) throws IOException {
        ZipEntry entry = archive.getEntry(MANIFEST_ENTRY);
        if (entry == null) throw new IOException("Backup manifest is missing");
        try (InputStream input = archive.getInputStream(entry)) { return Manifest.parse(readBounded(input, MAX_MANIFEST_BYTES)); }
    }

    static byte[] readBounded(InputStream input, int maxBytes) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream(); byte[] buffer = new byte[8192];
        for (int read; (read = input.read(buffer)) > 0;) {
            if (read > maxBytes - output.size()) throw new IOException("Archive entry is too large");
            output.write(buffer, 0, read);
        }
        return output.toByteArray();
    }

    public static final class Manifest {
        private final String gboardVersionName; private final long gboardVersionCode, createdAtMillis;
        private final List<ProviderEntry> providers; private final int settingsEntryCount;

        Manifest(String vn, long vc, long cat, List<ProviderEntry> p, int sec) {
            gboardVersionName = vn == null ? "" : vn; gboardVersionCode = vc; createdAtMillis = cat;
            providers = Collections.unmodifiableList(new ArrayList<>(p)); settingsEntryCount = sec;
        }

        public String getGboardVersionName() { return gboardVersionName; } public long getGboardVersionCode() { return gboardVersionCode; }
        public long getCreatedAtMillis() { return createdAtMillis; } public List<ProviderEntry> getProviders() { return providers; }
        public boolean hasSettings() { return settingsEntryCount >= 0; } public int getSettingsEntryCount() { return Math.max(0, settingsEntryCount); }
        public ProviderEntry provider(String id) { for (ProviderEntry p : providers) if (p.getId().equals(id)) return p; return null; }

        byte[] toJson() throws JSONException {
            JSONArray providerArray = new JSONArray();
            for (ProviderEntry p : providers) providerArray.put(new JSONObject().put("id", p.getId()).put("category", p.getCategory()).put("keys", new JSONArray(p.getKeys())));
            JSONObject root = new JSONObject().put("format", FORMAT).put("schema", SCHEMA)
                    .put("gboardVersionName", gboardVersionName).put("gboardVersionCode", Long.toString(gboardVersionCode))
                    .put("createdAtMillis", Long.toString(createdAtMillis)).put("providers", providerArray);
            if (settingsEntryCount >= 0) root.put("settingsEntries", settingsEntryCount);
            return root.toString(2).getBytes(StandardCharsets.UTF_8);
        }

        static Manifest parse(byte[] json) throws IOException {
            try {
                JSONObject root = new JSONObject(new String(json, StandardCharsets.UTF_8));
                if (!FORMAT.equals(root.optString("format"))) throw new IOException("Not a Gboard data backup");
                int schema = root.optInt("schema", -1);
                if (schema != SCHEMA) throw new IOException("Unsupported backup schema " + schema);
                List<ProviderEntry> providers = new ArrayList<>(); Set<String> ids = new LinkedHashSet<>();
                JSONArray array = root.optJSONArray("providers");
                for (int i = 0; array != null && i < array.length(); i++) {
                    JSONObject item = array.getJSONObject(i); String id = item.getString("id"), category = item.optString("category");
                    if (!isSafeName(id) || SETTINGS_ID.equals(id) || !ids.add(id)) throw new IOException("Invalid provider id in backup: " + id);
                    JSONArray keyArray = item.optJSONArray("keys"); Set<String> keys = new LinkedHashSet<>();
                    for (int k = 0; keyArray != null && k < keyArray.length(); k++) {
                        String key = keyArray.getString(k);
                        if (!isSafeName(key) || !keys.add(key)) throw new IOException("Invalid provider key in backup: " + key);
                    }
                    providers.add(new ProviderEntry(id, category, new ArrayList<>(keys)));
                }
                return new Manifest(root.optString("gboardVersionName"), parseLong(root.opt("gboardVersionCode")),
                        parseLong(root.opt("createdAtMillis")), providers, root.has("settingsEntries") ? root.getInt("settingsEntries") : -1);
            } catch (JSONException | NumberFormatException malformed) { throw new IOException("Malformed backup manifest", malformed); }
        }

        private static long parseLong(Object value) {
            if (value == null || value == JSONObject.NULL) return 0L;
            return value instanceof Number n ? n.longValue() : Long.parseLong(value.toString());
        }
    }

    public static final class ProviderEntry {
        private final String id, category; private final List<String> keys;
        ProviderEntry(String id, String category, List<String> keys) { this.id = id; this.category = category == null ? "" : category; this.keys = Collections.unmodifiableList(new ArrayList<>(keys)); }
        public String getId() { return id; } public String getCategory() { return category; } public List<String> getKeys() { return keys; }
    }

    static final class Preferences {
        static final String DEVICE_PROTECTED = "device_protected", CREDENTIAL = "credential";
        private Preferences() { }

        static byte[] toJson(Map<String, Map<String, ?>> stores) throws JSONException {
            JSONArray array = new JSONArray();
            for (Map.Entry<String, Map<String, ?>> s : stores.entrySet()) array.put(new JSONObject().put("storage", s.getKey()).put("entries", entries(s.getValue())));
            return new JSONObject().put("stores", array).toString(2).getBytes(StandardCharsets.UTF_8);
        }

        private static JSONArray entries(Map<String, ?> values) throws JSONException {
            JSONArray out = new JSONArray();
            for (Map.Entry<String, ?> e : new TreeMap<String, Object>(values).entrySet()) {
                Object v = e.getValue(); JSONObject item = new JSONObject().put("key", e.getKey());
                if (v instanceof Boolean b) item.put("type", "boolean").put("value", b.booleanValue());
                else if (v instanceof Integer i) item.put("type", "int").put("value", i.toString());
                else if (v instanceof Long l) item.put("type", "long").put("value", l.toString());
                else if (v instanceof Float f) item.put("type", "float_bits").put("value", Integer.toString(Float.floatToRawIntBits(f)));
                else if (v instanceof String s) item.put("type", "string").put("value", s);
                else if (v instanceof Set<?> set) {
                    JSONArray strings = new JSONArray(); for (Object el : new TreeSet<Object>(set)) strings.put(String.valueOf(el));
                    item.put("type", "string_set").put("value", strings);
                } else continue;
                out.put(item);
            }
            return out;
        }

        static int count(byte[] json) throws JSONException {
            JSONArray stores = new JSONObject(new String(json, StandardCharsets.UTF_8)).getJSONArray("stores"); int count = 0;
            for (int i = 0; i < stores.length(); i++) count += stores.getJSONObject(i).getJSONArray("entries").length();
            return count;
        }

        interface EditorFactory { SharedPreferences.Editor editor(String storage); }

        static List<SharedPreferences.Editor> apply(byte[] json, EditorFactory factory) throws JSONException {
            JSONArray stores = new JSONObject(new String(json, StandardCharsets.UTF_8)).getJSONArray("stores");
            List<SharedPreferences.Editor> editors = new ArrayList<>();
            for (int s = 0; s < stores.length(); s++) {
                JSONObject store = stores.getJSONObject(s); SharedPreferences.Editor ed = factory.editor(store.getString("storage"));
                if (ed == null) continue;
                JSONArray arr = store.getJSONArray("entries");
                for (int i = 0; i < arr.length(); i++) put(ed, arr.getJSONObject(i));
                editors.add(ed);
            }
            return editors;
        }

        private static void put(SharedPreferences.Editor ed, JSONObject item) throws JSONException {
            String key = item.getString("key");
            switch (item.getString("type")) {
                case "boolean" -> ed.putBoolean(key, item.getBoolean("value"));
                case "int" -> ed.putInt(key, Integer.parseInt(item.getString("value")));
                case "long" -> ed.putLong(key, Long.parseLong(item.getString("value")));
                case "float_bits" -> ed.putFloat(key, Float.intBitsToFloat(Integer.parseInt(item.getString("value"))));
                case "string" -> ed.putString(key, item.getString("value"));
                case "string_set" -> { JSONArray arr = item.getJSONArray("value"); Set<String> set = new LinkedHashSet<>(); for (int i = 0; i < arr.length(); i++) set.add(arr.getString(i)); ed.putStringSet(key, set); }
                default -> { }
            }
        }
    }
}
