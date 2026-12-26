package app.template.extension.zalo.settings;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import app.template.extension.zalo.appearance.CustomIcon;
import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.notes.ConversationNotes;
import app.template.extension.zalo.notes.Note;
import app.template.extension.zalo.notes.NoteBackup;
import app.template.extension.zalo.vault.VaultConfig;

/**
 * Backup and restore of the Nezumi preferences as one JSON document:
 * {@code {"schemaVersion":1,"patchVersion":"..","app":"zalo","files":{"<file>":{"<key>":{"t":"bool|int|long|string|set","v":..}}}}}.
 * The type tag is required because {@code getAll()} cannot tell an int from a long once serialized.
 * <p>
 * What is included is a whitelist: every public {@code String} constant of {@link NezumiPrefs} (a value ending
 * in {@code ':'} is a prefix of dynamic keys), minus runtime state and files-on-disk references, plus the
 * non-secret ZVault keys. Secrets travel only on request. New {@link NezumiPrefs} keys are picked up automatically.
 * <p>
 * On request the document also carries a top-level {@code "notes"} section with the Conversation notes (see
 * {@link NoteBackup} for its shape). It is optional in both directions: older backups and older versions of the
 * app (which read only {@code "files"}) are unaffected, and on restore a note is written only when it is newer
 * than the one on this device for the same account and conversation.
 */
public final class SettingsBackup {
    private SettingsBackup() { }

    private static final String TAG = "SettingsBackup";
    private static final int SCHEMA = 1;
    static final String FILE_SETTINGS = "nezumi_settings";
    static final String FILE_VAULT = "nezumi_zvault";

    /** Runtime state, or a reference to a file or folder that does not travel with the backup. */
    private static final Set<String> EXCLUDED = new HashSet<>(Arrays.asList(
        NezumiPrefs.UPDATE_LAST_CHECK, NezumiPrefs.UPDATE_SKIPPED_VERSION,
        NezumiPrefs.STAR_FIRST_LAUNCH, NezumiPrefs.STAR_NEXT_DUE, NezumiPrefs.STAR_DONE, NezumiPrefs.WHATS_NEW_SEEN, NezumiPrefs.WHATS_NEW_VERSION,
        NezumiPrefs.MICROG_NEXT_DUE, NezumiPrefs.MICROG_INSTALL_DECLINED, NezumiPrefs.MICROG_LAST_CHECK,
        NezumiPrefs.MICROG_LATEST, NezumiPrefs.MICROG_SKIPPED_VERSION,
        NezumiPrefs.BUG_LOG_EXIT_SEEN, NezumiPrefs.SAVED_ONLINE_SHARING, NezumiPrefs.CALL_RECORDING_FOLDER,
        NezumiPrefs.LEGACY_FOLDERS_STATE, NezumiPrefs.LEGACY_FOLDERS_DONE));
    /** Exported only when the user opts in. */
    private static final Set<String> SENSITIVE = new HashSet<>(Arrays.asList(NezumiPrefs.LOCKED_CHATS));

    private static Set<String> exactKeys;
    private static List<String> prefixes;

    /** Reflection over the public String constants of {@link NezumiPrefs}; the extension is not minified. */
    private static synchronized void load() {
        if (exactKeys != null) return;
        Set<String> exact = new HashSet<>();
        List<String> prefix = new ArrayList<>();
        for (Field field : NezumiPrefs.class.getFields()) {
            int modifiers = field.getModifiers();
            if (field.getType() != String.class || !Modifier.isStatic(modifiers) || !Modifier.isFinal(modifiers)) continue;
            try {
                String value = (String) field.get(null);
                if (value == null || value.isEmpty() || EXCLUDED.contains(value)) continue;
                if (value.endsWith(":")) prefix.add(value);
                else exact.add(value);
            } catch (IllegalAccessException | RuntimeException failure) {
                NezumiLog.w(Patch.CORE, TAG, "cannot read " + field.getName(), failure);
            }
        }
        prefixes = prefix;
        exactKeys = exact;
    }

    private static boolean settingsKeyAllowed(String key, boolean sensitive) {
        load();
        if (EXCLUDED.contains(key)) return false;
        if (SENSITIVE.contains(key)) return sensitive;
        if (exactKeys.contains(key)) return true;
        for (String prefix : prefixes) {
            if (key.startsWith(prefix) && !EXCLUDED.contains(prefix)) return true;
        }
        return false;
    }

    private static boolean vaultKeyAllowed(String key, boolean sensitive) {
        return Arrays.asList(VaultConfig.BACKUP_KEYS).contains(key)
            || sensitive && Arrays.asList(VaultConfig.BACKUP_SENSITIVE_KEYS).contains(key);
    }

    private static boolean allowed(String file, String key, boolean sensitive) {
        if (FILE_SETTINGS.equals(file)) return settingsKeyAllowed(key, sensitive);
        if (FILE_VAULT.equals(file)) return vaultKeyAllowed(key, sensitive);
        return false;
    }

    private static SharedPreferences prefsOf(Context context, String file) {
        return FILE_VAULT.equals(file) ? VaultConfig.backupPrefs(context) : NezumiPrefs.of(context);
    }

    /** The backup document as pretty JSON text, without notes. {@code sensitive} adds the S3 server, vault salt and locked chats. */
    public static String export(Context context, boolean sensitive) throws JSONException {
        return export(context, sensitive, false);
    }

    /** As {@link #export(Context, boolean)}; {@code notes} adds the Conversation notes section when there are any. */
    public static String export(Context context, boolean sensitive, boolean notes) throws JSONException {
        JSONObject files = new JSONObject();
        for (String file : new String[] { FILE_SETTINGS, FILE_VAULT }) {
            JSONObject out = new JSONObject();
            for (Map.Entry<String, ?> entry : prefsOf(context, file).getAll().entrySet()) {
                if (!allowed(file, entry.getKey(), sensitive)) continue;
                JSONObject typed = typed(entry.getValue());
                if (typed != null) out.put(entry.getKey(), typed);
            }
            files.put(file, out);
        }
        JSONObject root = new JSONObject();
        root.put("schemaVersion", SCHEMA);
        root.put("patchVersion", NezumiBuildInfo.version());
        root.put("app", "zalo");
        root.put("files", files);
        if (notes) {
            java.util.Map<String, Note> all = ConversationNotes.all(context);
            if (!all.isEmpty()) root.put("notes", new JSONObject(NoteBackup.toJson(all)));
        }
        return root.toString(2);
    }

    private static JSONObject typed(Object value) throws JSONException {
        JSONObject out = new JSONObject();
        if (value instanceof Boolean) {
            out.put("t", "bool").put("v", value);
        } else if (value instanceof Integer) {
            out.put("t", "int").put("v", value);
        } else if (value instanceof Long) {
            out.put("t", "long").put("v", value);
        } else if (value instanceof String) {
            out.put("t", "string").put("v", value);
        } else if (value instanceof Set) {
            JSONArray array = new JSONArray();
            for (Object item : (Set<?>) value) array.put(String.valueOf(item));
            out.put("t", "set").put("v", array);
        } else {
            return null;
        }
        return out;
    }

    /** A parsed backup: the values that may be applied, and how many entries were left out. */
    public static final class Backup {
        final Map<String, Map<String, Object>> values = new LinkedHashMap<>();
        public final String patchVersion;
        public int accepted;
        public int skipped;
        /** The notes of the backup's {@code "notes"} section by {@code <account>:<uid>}; empty when it has none. */
        final Map<String, Note> notes = new LinkedHashMap<>();

        Backup(String patchVersion) {
            this.patchVersion = patchVersion;
        }

        /** How many notes the backup carries. */
        public int noteCount() {
            return notes.size();
        }
    }

    /** Result of {@link #apply}. */
    public static final class Result {
        public final int applied;
        public final int skipped;
        /** Notes written to this device (the others were not newer than the local ones). */
        public final int notes;

        Result(int applied, int skipped, int notes) {
            this.applied = applied;
            this.skipped = skipped;
            this.notes = notes;
        }
    }

    /** Parses and validates {@code text}. Throws {@link JSONException} when it is not a Nezumi settings backup. */
    public static Backup parse(String text) throws JSONException {
        JSONObject root = new JSONObject(text);
        if (!"zalo".equals(root.optString("app")) || root.optInt("schemaVersion", 0) < 1
                || root.optInt("schemaVersion", 0) > SCHEMA) {
            throw new JSONException("not a Nezumi settings backup");
        }
        JSONObject files = root.getJSONObject("files");
        Backup backup = new Backup(root.optString("patchVersion", "?"));
        for (String file : new String[] { FILE_SETTINGS, FILE_VAULT }) {
            JSONObject in = files.optJSONObject(file);
            if (in == null) continue;
            Map<String, Object> accepted = new LinkedHashMap<>();
            for (java.util.Iterator<String> keys = in.keys(); keys.hasNext(); ) {
                String key = keys.next();
                Object value = null;
                // Whatever the backup carries is allowed in: its sensitive keys are there by the user's choice.
                if (allowed(file, key, true)) value = decode(in.optJSONObject(key));
                if (value == null) {
                    backup.skipped++;
                } else {
                    accepted.put(key, value);
                    backup.accepted++;
                }
            }
            backup.values.put(file, accepted);
        }
        JSONObject notes = root.optJSONObject("notes");
        if (notes != null) {
            NoteBackup.Section section = NoteBackup.fromJson(notes.toString());
            backup.notes.putAll(section.notes);
            backup.skipped += section.skipped;
        }
        return backup;
    }

    /** The typed value of one entry, or null when the tag or the value is invalid. */
    private static Object decode(JSONObject entry) {
        if (entry == null) return null;
        String tag = entry.optString("t", "");
        Object raw = entry.opt("v");
        try {
            switch (tag) {
                case "bool":
                    return raw instanceof Boolean ? raw : null;
                case "int":
                    return raw instanceof Integer ? raw : null;
                case "long":
                    return raw instanceof Integer || raw instanceof Long ? Long.valueOf(((Number) raw).longValue()) : null;
                case "string":
                    return raw instanceof String ? raw : null;
                case "set": {
                    if (!(raw instanceof JSONArray)) return null;
                    JSONArray array = (JSONArray) raw;
                    Set<String> set = new HashSet<>();
                    for (int index = 0; index < array.length(); index++) {
                        Object item = array.get(index);
                        if (!(item instanceof String)) return null;
                        set.add((String) item);
                    }
                    return set;
                }
                default:
                    return null;
            }
        } catch (JSONException invalid) {
            return null;
        }
    }

    private static boolean sameType(Object stored, Object value) {
        if (stored == null) return true;
        if (stored instanceof Set) return value instanceof Set;
        return stored.getClass() == value.getClass();
    }

    /**
     * Merges the parsed values into the preferences: keys absent from the backup stay as they are, and a value
     * whose type differs from what is stored is skipped. Re-applies the launcher icon and name afterwards.
     * Call from any thread; the launcher switch is quick.
     */
    public static Result apply(Context context, Backup backup) {
        int applied = 0;
        int skipped = backup.skipped;
        boolean launcher = false;
        for (Map.Entry<String, Map<String, Object>> file : backup.values.entrySet()) {
            SharedPreferences prefs = prefsOf(context, file.getKey());
            Map<String, ?> stored = prefs.getAll();
            SharedPreferences.Editor editor = prefs.edit();
            for (Map.Entry<String, Object> entry : file.getValue().entrySet()) {
                Object value = entry.getValue();
                if (!sameType(stored.get(entry.getKey()), value)) {
                    skipped++;
                    continue;
                }
                if (value instanceof Boolean) editor.putBoolean(entry.getKey(), (Boolean) value);
                else if (value instanceof Integer) editor.putInt(entry.getKey(), (Integer) value);
                else if (value instanceof Long) editor.putLong(entry.getKey(), (Long) value);
                else if (value instanceof String) editor.putString(entry.getKey(), (String) value);
                else {
                    @SuppressWarnings("unchecked") Set<String> set = (Set<String>) value;
                    editor.putStringSet(entry.getKey(), set);
                }
                applied++;
                if (NezumiPrefs.APP_ICON.equals(entry.getKey()) || NezumiPrefs.APP_NAME_ALT.equals(entry.getKey())) launcher = true;
            }
            editor.commit();
        }
        if (launcher) {
            try {
                CustomIcon.applySaved(context);
            } catch (RuntimeException | LinkageError failure) {
                // The icon patch may not be in this build; the preferences are restored regardless.
                NezumiLog.w(Patch.CORE, TAG, "launcher icon not re-applied", failure);
            }
        }
        int notes = ConversationNotes.merge(context, backup.notes);
        NezumiLog.i(Patch.CORE, TAG, "restored " + applied + " settings and " + notes + " notes, skipped " + skipped);
        return new Result(applied, skipped, notes);
    }
}
