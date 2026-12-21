package app.morphe.extension.swiftbackup;

/**
 * The only boundary between this extension and Swift Backup's obfuscated code.
 *
 * <p>Every body here is a placeholder. At patch time each method is replaced with bytecode that calls
 * the app's own classes, resolved from stable anchors (strings, unobfuscated types and call shapes) in
 * the APK being patched. The extension therefore never names an obfuscated class or member, so an
 * app update only needs the anchors to hold, not a new list of R8 names.
 */
@SuppressWarnings("unused")
public final class AppBridge {
    private AppBridge() {}

    private static IllegalStateException unpatched() {
        return new IllegalStateException("AppBridge was not patched");
    }

    // Account and serialization.

    /** Signed-in user (MFirebaseUser), cached anonymous user, or null. */
    public static Object currentUser() { throw unpatched(); }

    /** Serializes with the Gson instance the native settings exporter uses. */
    public static String toJson(Object value) { throw unpatched(); }

    /** Parses with the Gson instance the native settings importer uses. */
    public static Object fromJson(String json, Class<?> type) { throw unpatched(); }

    // Blacklist repository.

    /** The repository singleton; its monitor guards the native preference loader. */
    public static Object blacklistRepo() { throw unpatched(); }

    /** The repository's in-memory list (BlacklistData) or null. */
    public static Object currentBlacklist() { throw unpatched(); }

    /** Native setter with the cloud write disabled: normalizes, persists locally and notifies observers. */
    public static void saveBlacklist(Object repo, Object blacklist) { throw unpatched(); }

    /** Native normalization (deduplication and size cap) applied on every load and save. */
    public static Object normalizeBlacklist(Object blacklist) { throw unpatched(); }

    // Connected cloud.

    /** Contents of the metadata file in a generic file cloud: null without such a cloud, empty when absent. */
    public static byte[] cloudDownload() { throw unpatched(); }

    /** Uploads the metadata file to a generic file cloud; false without one. */
    public static boolean cloudUpload(byte[] data) { throw unpatched(); }

    /** File interface of the connected generic file cloud, or null. Used by the two methods above. */
    public static Object cloudClientFiles() { throw unpatched(); }

    /** Path of the metadata file in that cloud's main folder. */
    public static String cloudFilePath(Object files) { throw unpatched(); }

    /** Google Drive REST client when Drive is the connected cloud, else null. */
    public static Object driveRest() { throw unpatched(); }

    /** Drive folder id of the app's main cloud folder, or null. */
    public static String driveFolderId() { throw unpatched(); }

    /** Current Drive OAuth access token from the client's token provider. */
    public static Object driveToken(Object rest) { throw unpatched(); }

    /** Asks the Drive client to refresh its token; returns the provider's Boolean result. */
    public static Object driveRefresh(Object rest) { throw unpatched(); }

    /** First Wi-Fi backup file in the connected cloud as {fileId, Long size}, or null. */
    public static Object[] cloudWifiFile() { throw unpatched(); }

    /** Stores Wi-Fi backup details under the signed-in user's cloud metadata. */
    public static void cacheWifiDetails(Object details) { throw unpatched(); }

    // Firebase Realtime Database client.

    /** Applies the local tree as a server overwrite at the root. Must run on the Repo run loop. */
    public static void seedRepo(Object repo) { throw unpatched(); }

    /** Schedules work on the Repo run loop. */
    public static void postToRepo(Object repo, Runnable task) { throw unpatched(); }

    /** Called from Repo initialization: takes the client offline for good and seeds it from LocalDb. */
    public static void initRepo(Object repo) { throw unpatched(); }

    /** Replaces PersistentConnection's network put: stores locally, echoes back as server data and acks. */
    public static void localPut(Object connection, String action, java.util.List<?> path, Object data, String hash,
                                Object callback) { throw unpatched(); }

    // Settings screen.

    /** The settings fragment's findPreference. */
    public static Object findPreference(Object fragment, String key) { throw unpatched(); }

    /** Preference click listener interface (the type of Preference's listener field). */
    public static Class<?> preferenceClickListener() { throw unpatched(); }

    /** Name of the listener interface's single callback method. */
    public static String preferenceClickMethod() { throw unpatched(); }

    /**
     * Names of the androidx Preference members the settings row uses, in the order of the
     * {@code PREF_*} indexes in SettingsBackup: key, title, summary, icon, icon resource, manager,
     * click listener, parent, id flag, and the PreferenceGroup's children list.
     */
    public static String[] preferenceFields() { throw unpatched(); }

    /** Preference.onAttachedToHierarchy(manager): stores the manager and assigns a stable id. */
    public static void preferenceAttach(Object preference, Object manager) { throw unpatched(); }

    /** Posts the preference adapter's hierarchy rebuild, as Preference.setVisible does. */
    public static void preferenceHierarchyChanged(Object preference) { throw unpatched(); }
}
