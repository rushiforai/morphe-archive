package app.template.extension.zalo.vault;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;

/**
 * ZVault settings. Kept in their own private preference file (not {@code nezumi_settings}) because
 * it holds the S3 secret and the derived vault key; nothing here is ever logged. Settings backup
 * ({@code SettingsBackup}) exports only {@link #BACKUP_KEYS}, plus {@link #BACKUP_SENSITIVE_KEYS} when the
 * user opts in; the vault key, its target and the runtime state are never exported.
 * The passphrase itself is never stored: only the Argon2id-derived key is.
 */
public final class VaultConfig {
    private VaultConfig() { }

    static final String FILE = "nezumi_zvault";

    static final String ENABLED = "enabled";
    /** When the main switch was last turned on; the manual scan goes no further back. Absent on older installs. */
    static final String ENABLED_AT = "enabled_at";
    /** Message backup (TextBackup), a separate switch under {@link #ENABLED}; and when it was last turned on. */
    static final String TEXT_ENABLED = "text_enabled";
    static final String TEXT_ENABLED_AT = "text_enabled_at";
    /** Uid whose message restore (TextRestore) is wanted but not finished. */
    static final String TEXT_RESTORE_PENDING = "text_restore_pending";
    static final String ENDPOINT = "endpoint";
    static final String REGION = "region";
    static final String BUCKET = "bucket";
    static final String ACCESS_KEY = "access_key";
    static final String SECRET_KEY = "secret_key";
    static final String WIFI_ONLY = "wifi_only";
    static final String MAX_FILE_MB = "max_file_mb";
    static final String GROUP_LIMIT = "group_limit";
    /** Old free-text exclusion list (ids, comma separated); migrated into {@link #CONVERSATION_OVERRIDES}. */
    static final String EXCLUDED = "excluded";
    /** JSON object: owner ({@code <uid>} / {@code group_<id>}) to {@code {"mode": include|exclude, "name": ...}}. */
    static final String CONVERSATION_OVERRIDES = "conversation_overrides";
    static final String INCLUDE = "include";
    static final String EXCLUDE = "exclude";
    /** Base64 of the 32-byte vault key; set only after the passphrase was verified against the bucket. */
    static final String VAULT_KEY = "vault_key";
    /** Base64 of the 16-byte KDF salt that also prefixes every object-key hash. */
    static final String VAULT_SALT = "vault_salt";
    /** Endpoint|bucket the key was set up for; a change invalidates the key. */
    static final String VAULT_TARGET = "vault_target";
    static final String DEV_MODE = "dev_mode";
    /** Developer mode: media older than this many minutes counts as rolled (0 = off). */
    static final String SIMULATE_ROLLED_MINUTES = "simulate_rolled_minutes";
    static final String LAST_UPLOAD = "last_upload";
    static final String LAST_ERROR = "last_error";
    static final String LAST_ERROR_AT = "last_error_at";
    /** Start of an unbroken run of server/auth failures; 0 while the server is reachable. */
    static final String FAILING_SINCE = "failing_since";
    static final String FAILURE_NOTIFIED = "failure_notified";
    /** The salt object exists under its current name (see VaultKeys.migrateSalt). */
    static final String SALT_MIGRATED = "salt_migrated";
    /** First time a ZVault hook failed to link since the last completed backfill; 0 while hooks work. */
    static final String HOOK_FAILING_SINCE = "hook_failing_since";
    /** The one-time catch-up after updating to a version with backfill has run (or was not needed). */
    static final String BACKFILL_UPGRADE_DONE = "backfill_upgrade_done";
    /** Start of the backfill scan running now or interrupted; 0 when none ran since. */
    static final String BACKFILL_RUNNING_SINCE = "backfill_running_since";
    /** When the last backfill scan completed, and how many files it added to the queue. */
    static final String BACKFILL_DONE_AT = "backfill_done_at";
    static final String BACKFILL_ADDED = "backfill_added";
    /** Server, bucket and account of the listing kept by {@link VaultCatalog}, and when it was made. */
    static final String CATALOG_TARGET = "catalog_target";
    static final String CATALOG_AT = "catalog_at";

    /** Keys a settings backup always includes: plain preferences, no secrets. */
    public static final String[] BACKUP_KEYS = { WIFI_ONLY, MAX_FILE_MB, GROUP_LIMIT, CONVERSATION_OVERRIDES };
    /** Keys a settings backup includes only when the user opts in: the S3 server and the vault salt. */
    public static final String[] BACKUP_SENSITIVE_KEYS = { ENDPOINT, REGION, BUCKET, ACCESS_KEY, SECRET_KEY, VAULT_SALT };

    public static final String DEFAULT_ENDPOINT = "";
    public static final String DEFAULT_REGION = "auto";
    public static final String DEFAULT_BUCKET = "";
    public static final int DEFAULT_MAX_FILE_MB = 100;
    public static final int DEFAULT_GROUP_LIMIT = 100;

    /** The preference file, for settings backup. */
    public static SharedPreferences backupPrefs(Context context) {
        return prefs(context);
    }

    static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    static boolean enabled(Context context) {
        return context != null && prefs(context).getBoolean(ENABLED, false);
    }

    static String endpoint(Context context) {
        String value = prefs(context).getString(ENDPOINT, DEFAULT_ENDPOINT);
        value = value == null ? "" : value.trim();
        while (value.endsWith("/")) value = value.substring(0, value.length() - 1);
        return value;
    }

    static String region(Context context) {
        String value = prefs(context).getString(REGION, DEFAULT_REGION);
        return value == null || value.trim().isEmpty() ? DEFAULT_REGION : value.trim();
    }

    static String bucket(Context context) {
        String value = prefs(context).getString(BUCKET, DEFAULT_BUCKET);
        return value == null || value.trim().isEmpty() ? DEFAULT_BUCKET : value.trim();
    }

    static String accessKey(Context context) {
        String value = prefs(context).getString(ACCESS_KEY, "");
        return value == null ? "" : value.trim();
    }

    static String secretKey(Context context) {
        String value = prefs(context).getString(SECRET_KEY, "");
        return value == null ? "" : value.trim();
    }

    static boolean hasCredentials(Context context) {
        return !endpoint(context).isEmpty() && !bucket(context).isEmpty() && !accessKey(context).isEmpty() && !secretKey(context).isEmpty();
    }

    static boolean wifiOnly(Context context) {
        return prefs(context).getBoolean(WIFI_ONLY, true);
    }

    static long maxFileBytes(Context context) {
        return Math.max(1, prefs(context).getInt(MAX_FILE_MB, DEFAULT_MAX_FILE_MB)) * 1024L * 1024L;
    }

    static int groupLimit(Context context) {
        return Math.max(1, prefs(context).getInt(GROUP_LIMIT, DEFAULT_GROUP_LIMIT));
    }

    /** A per-conversation choice: always back up ({@link #INCLUDE}) or never ({@link #EXCLUDE}). */
    static final class Override {
        final String owner;
        final String mode;
        /** Display name saved when the override was set or the list was last refreshed; may be null. */
        final String name;

        Override(String owner, String mode, String name) {
            this.owner = owner;
            this.mode = mode;
            this.name = name;
        }
    }

    private static final Object OVERRIDES_LOCK = new Object();

    /** Owner in {@code VaultStore} form: a user id or {@code group_<id>}, trimmed and lower case; null when empty. */
    static String normalizeOwner(String id) {
        if (id == null) return null;
        String owner = id.trim().toLowerCase(Locale.ROOT);
        return owner.isEmpty() || "group_".equals(owner) ? null : owner;
    }

    /** Every override by owner, in the order they were set. Migrates the old exclusion list on first use. */
    static Map<String, Override> overrides(Context context) {
        synchronized (OVERRIDES_LOCK) {
            SharedPreferences prefs = prefs(context);
            if (prefs.contains(EXCLUDED)) migrateExcluded(prefs);
            return readOverrides(prefs);
        }
    }

    /** The override mode of {@code owner} ({@link #INCLUDE}, {@link #EXCLUDE}) or null. */
    static String overrideMode(Map<String, Override> overrides, String owner) {
        Override entry = overrides.get(normalizeOwner(owner));
        return entry == null ? null : entry.mode;
    }

    /** Sets the override of {@code owner}; a null {@code mode} removes it. {@code name} null keeps the saved one. */
    static void setOverride(Context context, String owner, String mode, String name) {
        String key = normalizeOwner(owner);
        if (key == null) return;
        synchronized (OVERRIDES_LOCK) {
            SharedPreferences prefs = prefs(context);
            if (prefs.contains(EXCLUDED)) migrateExcluded(prefs);
            Map<String, Override> overrides = readOverrides(prefs);
            if (mode == null) {
                overrides.remove(key);
            } else {
                Override old = overrides.get(key);
                String keptName = name != null && !name.trim().isEmpty() ? name.trim() : old == null ? null : old.name;
                overrides.put(key, new Override(key, mode, keptName));
            }
            writeOverrides(prefs.edit(), overrides).apply();
        }
    }

    /** Stores refreshed display names for existing overrides (owner to name); unknown owners are ignored. */
    static void updateNames(Context context, Map<String, String> names) {
        synchronized (OVERRIDES_LOCK) {
            SharedPreferences prefs = prefs(context);
            Map<String, Override> overrides = readOverrides(prefs);
            boolean changed = false;
            for (Map.Entry<String, String> name : names.entrySet()) {
                Override old = overrides.get(name.getKey());
                String value = name.getValue() == null ? null : name.getValue().trim();
                if (old == null || value == null || value.isEmpty() || value.equals(old.name)) continue;
                overrides.put(old.owner, new Override(old.owner, old.mode, value));
                changed = true;
            }
            if (changed) writeOverrides(prefs.edit(), overrides).apply();
        }
    }

    private static Map<String, Override> readOverrides(SharedPreferences prefs) {
        Map<String, Override> out = new LinkedHashMap<>();
        String raw = prefs.getString(CONVERSATION_OVERRIDES, null);
        if (raw == null || raw.isEmpty()) return out;
        try {
            JSONObject json = new JSONObject(raw);
            for (Iterator<String> keys = json.keys(); keys.hasNext(); ) {
                String owner = normalizeOwner(keys.next());
                JSONObject entry = owner == null ? null : json.optJSONObject(owner);
                if (entry == null) continue;
                String mode = entry.optString("mode", "");
                if (!INCLUDE.equals(mode) && !EXCLUDE.equals(mode)) continue;
                String name = entry.optString("name", "");
                out.put(owner, new Override(owner, mode, name.isEmpty() ? null : name));
            }
        } catch (JSONException invalid) {
            NezumiLog.swallowedOnce(Patch.CHAT_FILE_KEEPER, "VaultConfig", "conversation overrides unreadable", invalid);
        }
        return out;
    }

    private static SharedPreferences.Editor writeOverrides(SharedPreferences.Editor editor, Map<String, Override> overrides) {
        if (overrides.isEmpty()) return editor.remove(CONVERSATION_OVERRIDES);
        JSONObject json = new JSONObject();
        try {
            for (Override entry : overrides.values()) {
                JSONObject value = new JSONObject().put("mode", entry.mode);
                if (entry.name != null) value.put("name", entry.name);
                json.put(entry.owner, value);
            }
        } catch (JSONException impossible) {
            NezumiLog.swallowedOnce(Patch.CHAT_FILE_KEEPER, "VaultConfig", "conversation overrides not saved", impossible);
        }
        return editor.putString(CONVERSATION_OVERRIDES, json.toString());
    }

    /**
     * Moves the old free-text exclusion list into overrides and removes it. A bare id also used to
     * exclude the group with that id, so it becomes {@code group_<id>} when Zalo knows such a group,
     * otherwise a user id.
     */
    private static void migrateExcluded(SharedPreferences prefs) {
        Map<String, Override> overrides = readOverrides(prefs);
        String raw = prefs.getString(EXCLUDED, "");
        int moved = 0;
        for (String part : raw == null ? new String[0] : raw.split("[,;\\s]+")) {
            String owner = normalizeOwner(part);
            if (owner == null) continue;
            if (!owner.startsWith("group_") && isKnownGroup("group_" + owner)) owner = "group_" + owner;
            if (!overrides.containsKey(owner)) {
                overrides.put(owner, new Override(owner, EXCLUDE, null));
                moved++;
            }
        }
        writeOverrides(prefs.edit(), overrides).remove(EXCLUDED).apply();
        NezumiLog.i(Patch.CHAT_FILE_KEEPER, "VaultConfig", "migrated " + moved + " excluded conversation(s)");
    }

    private static boolean isKnownGroup(String owner) {
        try {
            return ZVaultBridge.groupMemberCount(owner) >= 0;
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.CHAT_FILE_KEEPER, "VaultConfig", "group lookup unavailable", failure);
            return false;
        }
    }

    static String target(Context context) {
        return endpoint(context) + "|" + bucket(context);
    }

    /** The vault key, or null when no passphrase was set up for the current endpoint and bucket. */
    static byte[] vaultKey(Context context) {
        SharedPreferences prefs = prefs(context);
        if (!target(context).equals(prefs.getString(VAULT_TARGET, null))) return null;
        return decode(prefs.getString(VAULT_KEY, null), 32);
    }

    static byte[] vaultSalt(Context context) {
        SharedPreferences prefs = prefs(context);
        if (!target(context).equals(prefs.getString(VAULT_TARGET, null))) return null;
        return decode(prefs.getString(VAULT_SALT, null), 16);
    }

    static void storeVaultKey(Context context, byte[] key, byte[] salt) {
        prefs(context).edit()
            .putString(VAULT_KEY, Base64.encodeToString(key, Base64.NO_WRAP))
            .putString(VAULT_SALT, Base64.encodeToString(salt, Base64.NO_WRAP))
            .putString(VAULT_TARGET, target(context))
            .apply();
    }

    static void clearVaultKey(Context context) {
        prefs(context).edit().remove(VAULT_KEY).remove(VAULT_SALT).remove(VAULT_TARGET).apply();
    }

    static boolean devMode(Context context) {
        return prefs(context).getBoolean(DEV_MODE, false);
    }

    static int simulateRolledMinutes(Context context) {
        return devMode(context) ? Math.max(0, prefs(context).getInt(SIMULATE_ROLLED_MINUTES, 0)) : 0;
    }

    private static byte[] decode(String value, int length) {
        if (value == null) return null;
        try {
            byte[] bytes = Base64.decode(value, Base64.NO_WRAP);
            return bytes.length == length ? bytes : null;
        } catch (IllegalArgumentException invalid) {
            return null;
        }
    }
}
