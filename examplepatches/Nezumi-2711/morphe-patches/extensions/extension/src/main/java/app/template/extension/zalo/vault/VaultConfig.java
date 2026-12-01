package app.template.extension.zalo.vault;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * ZVault settings. Kept in their own private preference file (not {@code nezumi_settings}) because
 * it holds the S3 secret and the derived vault key; nothing here is ever logged or exported.
 * The passphrase itself is never stored: only the Argon2id-derived key is.
 */
public final class VaultConfig {
    private VaultConfig() { }

    static final String FILE = "nezumi_zvault";

    static final String ENABLED = "enabled";
    static final String ENDPOINT = "endpoint";
    static final String REGION = "region";
    static final String BUCKET = "bucket";
    static final String ACCESS_KEY = "access_key";
    static final String SECRET_KEY = "secret_key";
    static final String WIFI_ONLY = "wifi_only";
    static final String MAX_FILE_MB = "max_file_mb";
    static final String GROUP_LIMIT = "group_limit";
    static final String EXCLUDED = "excluded";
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

    public static final String DEFAULT_ENDPOINT = "";
    public static final String DEFAULT_REGION = "auto";
    public static final String DEFAULT_BUCKET = "";
    public static final int DEFAULT_MAX_FILE_MB = 100;
    public static final int DEFAULT_GROUP_LIMIT = 100;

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

    /** Excluded conversation ids, normalised: bare user ids and {@code group_<id>}. */
    static Set<String> excluded(Context context) {
        return parseExcluded(prefs(context).getString(EXCLUDED, ""));
    }

    static Set<String> parseExcluded(String raw) {
        Set<String> out = new HashSet<>();
        if (raw == null) return out;
        for (String part : raw.split("[,;\\s]+")) {
            String id = part.trim().toLowerCase(Locale.ROOT);
            if (!id.isEmpty()) out.add(id);
        }
        return out;
    }

    static boolean isExcluded(Set<String> excluded, String ownerId) {
        if (ownerId == null) return false;
        String owner = ownerId.toLowerCase(Locale.ROOT);
        if (excluded.contains(owner)) return true;
        return owner.startsWith("group_") && excluded.contains(owner.substring("group_".length()));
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
