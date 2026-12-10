package app.morphe.extension.syncforreddit.settings;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.Nullable;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;

/**
 * Where backups in S3-compatible storage go, answered from what was typed in the app and from
 * what was given when patching otherwise.
 *
 * <p><b>What was given when patching is never copied anywhere.</b> It is answered straight out
 * of the build each time it is asked for, so it is not in any file a reader can open, and the
 * rows only ever say that a sensitive value is set, never what it is. The client id is copied
 * into its own file the first time the app runs; these are not, for exactly that reason. The
 * build itself still holds them, which is why the patch options say to use a key that can do
 * nothing but this.
 *
 * <p><b>What is typed in the app goes in a file of our own</b>, {@code sync_up_s3}, which Sync
 * has never heard of and so never writes into a backup. A backup carrying the key to the
 * bucket it is kept in would hand that key to anyone it was ever shared with.
 *
 * <p><b>The lock.</b> Where the build was given a whole connection and asked for it to be
 * locked, nothing typed in the app counts and the rows cannot be changed: the one person
 * patching for a group sets the storage up and nobody else can point it elsewhere. Unlocked,
 * anything given when patching is a default that the app may replace, one value at a time.
 *
 * @noinspection unused
 */
public final class S3Settings {
    public static final String ENDPOINT = "sync_up_s3_endpoint";
    public static final String REGION = "sync_up_s3_region";
    public static final String BUCKET = "sync_up_s3_bucket";
    public static final String FOLDER = "sync_up_s3_folder";
    public static final String PATH_STYLE = "sync_up_s3_path_style";
    public static final String ACCESS_KEY = "sync_up_s3_access_key";
    public static final String SECRET_KEY = "sync_up_s3_secret_key";
    public static final String PASSPHRASE = "sync_up_s3_passphrase";

    /** Every one of them, in the order they are shown. */
    public static final String[] ALL = {
            ENDPOINT, REGION, BUCKET, FOLDER, PATH_STYLE, ACCESS_KEY, SECRET_KEY, PASSPHRASE,
    };

    /** What any request to the storage is signed for where no region was named. */
    public static final String DEFAULT_REGION = "us-east-1";

    /** Where in the bucket backups go where no folder was named. */
    public static final String DEFAULT_FOLDER = "sync-up";

    /** Our own file, which Sync neither reads nor writes. */
    private static final String STORE = "sync_up_s3";

    private S3Settings() {}

    // region What was given when patching. Each is overridden by the patch; an empty answer
    // means nothing was given.

    public static String bakedEndpoint() {
        // Overridden by patch.
        return "";
    }

    public static String bakedRegion() {
        // Overridden by patch.
        return "";
    }

    public static String bakedBucket() {
        // Overridden by patch.
        return "";
    }

    public static String bakedFolder() {
        // Overridden by patch.
        return "";
    }

    /** {@code "true"} or {@code "false"}, as text, so all eight read alike. */
    public static String bakedPathStyle() {
        // Overridden by patch.
        return "";
    }

    public static String bakedAccessKey() {
        // Overridden by patch.
        return "";
    }

    public static String bakedSecretKey() {
        // Overridden by patch.
        return "";
    }

    public static String bakedPassphrase() {
        // Overridden by patch.
        return "";
    }

    /** Whether the build asked for what it was given to be the only thing that counts. */
    public static boolean bakedLock() {
        // Overridden by patch.
        return false;
    }

    /** Whether a reader may only restore the backups their own account wrote. */
    public static boolean perAccount() {
        // Overridden by patch.
        return false;
    }

    // endregion

    /** @return What the build was given for this one, which may be nothing. */
    public static String bakedFor(String key) {
        switch (key) {
            case ENDPOINT:
                return bakedEndpoint();
            case REGION:
                return bakedRegion();
            case BUCKET:
                return bakedBucket();
            case FOLDER:
                return bakedFolder();
            case PATH_STYLE:
                return bakedPathStyle();
            case ACCESS_KEY:
                return bakedAccessKey();
            case SECRET_KEY:
                return bakedSecretKey();
            case PASSPHRASE:
                return bakedPassphrase();
            default:
                return "";
        }
    }

    /** @return Whether this is one that is never shown, wherever it came from. */
    public static boolean isSensitive(String key) {
        return ACCESS_KEY.equals(key) || SECRET_KEY.equals(key) || PASSPHRASE.equals(key);
    }

    /** @return Whether the build named a whole connection: somewhere, and a key to get in. */
    public static boolean bakedConnection() {
        return !isBlank(bakedEndpoint()) && !isBlank(bakedBucket())
                && !isBlank(bakedAccessKey()) && !isBlank(bakedSecretKey());
    }

    /**
     * @return Whether nothing here can be changed in the app.
     *
     *         <p>The lock only holds over a whole connection. A build asking for a lock over
     *         half of one would leave a reader unable to finish setting it up and unable to use
     *         it, which is worse than no lock at all.
     */
    public static boolean locked() {
        return bakedLock() && bakedConnection();
    }

    @Nullable
    private static SharedPreferences store() {
        Context context = Utils.getContext();
        if (context == null) {
            return null;
        }
        try {
            return context.getSharedPreferences(STORE, Context.MODE_PRIVATE);
        } catch (Exception ex) {
            Logger.printInfo(() -> "s3: could not reach what is set: " + ex);
            return null;
        }
    }

    /** @return What was typed in the app for this one, or null where nothing was. */
    @Nullable
    private static String typed(String key) {
        SharedPreferences store = store();
        if (store == null) {
            return null;
        }
        try {
            String held = store.getString(key, null);
            return isBlank(held) ? null : held;
        } catch (Exception ex) {
            return null;
        }
    }

    /** @return Whether this one was typed in the app and is the one in use. */
    public static boolean isTyped(String key) {
        return !locked() && typed(key) != null;
    }

    /** @return Whether this one is in use as the build gave it. */
    public static boolean isBaked(String key) {
        return !isTyped(key) && !isBlank(bakedFor(key));
    }

    /** @return The value in use, or an empty string where there is none. */
    public static String value(String key) {
        if (!locked()) {
            String set = typed(key);
            if (set != null) {
                return set.trim();
            }
        }
        String given = bakedFor(key);
        return given == null ? "" : given.trim();
    }

    /**
     * Writes one in, as typed in the app. Refused while locked, which the rows never offer in
     * the first place; this is the second of the two places that say no.
     */
    public static void set(String key, @Nullable String value) {
        if (locked()) {
            Logger.printInfo(() -> "s3: refused to change " + key + " while locked");
            return;
        }
        SharedPreferences store = store();
        if (store == null) {
            return;
        }
        if (isBlank(value)) {
            store.edit().remove(key).apply();
        } else {
            // A secret is kept exactly as typed, since a passphrase may end in a space.
            store.edit().putString(key, isSensitive(key) ? value : value.trim()).apply();
        }
    }

    /** Takes what was typed back out, which leaves whatever the build gave in use. */
    public static void reset(String key) {
        set(key, null);
    }

    // region The connection, read the way requests need it

    public static String endpoint() {
        String set = value(ENDPOINT);
        while (set.endsWith("/")) {
            set = set.substring(0, set.length() - 1);
        }
        if (!set.isEmpty() && !set.contains("://")) {
            // Somebody typing a host name means the storage at that host, and nothing worth
            // backing up to is served without TLS.
            set = "https://" + set;
        }
        return set;
    }

    public static String region() {
        String set = value(REGION);
        return set.isEmpty() ? DEFAULT_REGION : set;
    }

    public static String bucket() {
        return value(BUCKET);
    }

    /** @return The folder, with no slash at either end, never empty. */
    public static String folder() {
        String set = value(FOLDER);
        while (set.startsWith("/")) {
            set = set.substring(1);
        }
        while (set.endsWith("/")) {
            set = set.substring(0, set.length() - 1);
        }
        return set.isEmpty() ? DEFAULT_FOLDER : set;
    }

    public static boolean pathStyle() {
        return "true".equalsIgnoreCase(value(PATH_STYLE));
    }

    public static String accessKey() {
        return value(ACCESS_KEY);
    }

    public static String secretKey() {
        return value(SECRET_KEY);
    }

    /** @return The passphrase, or an empty string where backups are not to be encrypted. */
    public static String passphrase() {
        String set;
        if (!locked() && typed(PASSPHRASE) != null) {
            set = typed(PASSPHRASE);
        } else {
            set = bakedPassphrase();
        }
        // Spaces alone are no passphrase, as they are when typed: a backup encrypted with them
        // would be one the rows said was sent unencrypted.
        return isBlank(set) ? "" : set;
    }

    /** @return Whether there is enough to reach the storage at all. */
    public static boolean configured() {
        return !endpoint().isEmpty() && !bucket().isEmpty()
                && !accessKey().isEmpty() && !secretKey().isEmpty();
    }

    // endregion

    static boolean isBlank(@Nullable String value) {
        return value == null || value.trim().isEmpty();
    }
}
