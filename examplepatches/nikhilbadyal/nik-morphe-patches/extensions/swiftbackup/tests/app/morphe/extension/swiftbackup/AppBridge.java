package app.morphe.extension.swiftbackup;

import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Host-test replacement for the patch-generated AppBridge (run.py compiles this instead of the placeholder).
 * It models the app boundary with plain state, so production LocalDb/SettingsBackup logic runs unchanged.
 */
public final class AppBridge {
    private AppBridge() {}

    // Test state.
    public static Supplier<byte[]> download = () -> null;
    public static Function<byte[], Boolean> upload = bytes -> false;
    public static boolean driveConnected;
    public static int refreshes;
    public static int reseeds;
    public static String exported;
    public static String imported;

    /** Click listener shape of the 5.1.x Preference: a single callback named "e". */
    public interface ClickListener { boolean e(Object preference); }

    /** The Drive REST client is opaque to the extension; only the bridge looks inside. */
    private static final Object DRIVE = new Object();

    public static Object currentUser() { return null; }

    public static String toJson(Object value) { return exported; }

    public static Object fromJson(String json, Class<?> type) {
        imported = json;
        try {
            return type.getConstructor().newInstance();
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException(error);
        }
    }

    public static Object blacklistRepo() { throw new UnsupportedOperationException(); }
    public static Object currentBlacklist() { throw new UnsupportedOperationException(); }
    public static void saveBlacklist(Object repo, Object blacklist) { throw new UnsupportedOperationException(); }
    public static Object normalizeBlacklist(Object blacklist) { return blacklist; }

    public static byte[] cloudDownload() { return download.get(); }
    public static boolean cloudUpload(byte[] data) { return upload.apply(data); }
    public static Object cloudClientFiles() { return null; }
    public static String cloudFilePath(Object files) { return null; }

    public static Object driveRest() { return driveConnected ? DRIVE : null; }
    public static String driveFolderId() { return "test-folder"; }
    public static Object driveToken(Object rest) { return rest == DRIVE ? "test-token" : null; }
    public static Object driveRefresh(Object rest) { refreshes++; return true; }

    public static Object[] cloudWifiFile() { return null; }
    public static void cacheWifiDetails(Object details) {}

    public static void seedRepo(Object repo) { reseeds++; }
    public static void postToRepo(Object repo, Runnable task) { task.run(); }
    public static void initRepo(Object repo) {}
    public static void localPut(Object connection, String action, List<?> path, Object data, String hash, Object callback) {}

    public static Object findPreference(Object fragment, String key) {
        try {
            java.lang.reflect.Method find = fragment.getClass().getMethod("findPreference", String.class);
            find.setAccessible(true); // test fragments are anonymous classes
            return find.invoke(fragment, key);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException(error);
        }
    }

    public static Class<?> preferenceClickListener() { return ClickListener.class; }
    public static String preferenceClickMethod() { return "e"; }

    public static String[] preferenceFields() {
        return new String[]{"t", "n", "p", "r", "q", "b", "f", "a0", "d", "g0"};
    }

    public static void preferenceAttach(Object preference, Object manager) {
        ((androidx.preference.Preference) preference).k(manager);
    }

    /** The real bridge posts the adapter's rebuild; here the test adapter records it. */
    public static void preferenceHierarchyChanged(Object preference) {
        Object adapter = ((androidx.preference.Preference) preference).Y;
        if (adapter == null) return;
        try {
            java.lang.reflect.Method rebuild = adapter.getClass().getMethod("o");
            rebuild.setAccessible(true);
            rebuild.invoke(adapter);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException(error);
        }
    }
}
