package app.template.extension.zalo.update;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import app.template.extension.zalo.buglog.ZenLog;
import app.template.extension.zalo.settings.ZenPrefs;

import dalvik.system.DexClassLoader;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.security.MessageDigest;
import java.util.Locale;

/**
 * Safe OTA Hotfix DEX loader for Zen extension classes.
 * Features:
 * - SHA-256 integrity verification before saving and before loading.
 * - Android 14+ (API 34+) read-only file enforcement prior to DexClassLoader instantiation.
 * - Base-APK version pinning (stale hotfixes are auto-wiped after a Big Update APK install).
 * - Automatic crash-loop rollback: if Zalo crashes before MainTabView stabilizes, the next boot
 *   automatically removes the hotfix DEX and falls back to the built-in APK classes.
 */
public final class ZenHotfixLoader {
    private static final String TAG = "ZenHotfixLoader";
    private static final String DIR_NAME = "zen_hotfix";
    private static final String DEX_NAME = "zen-hotfix.dex";
    private static final String OPT_DIR = "opt";

    private static final String KEY_VERSION = "zen_hotfix_version";
    private static final String KEY_BASE_VERSION = "zen_hotfix_base_version";
    private static final String KEY_SHA256 = "zen_hotfix_sha256";
    private static final String KEY_BOOTING = "zen_hotfix_booting";

    private static volatile boolean installedThisBoot;
    private static volatile String loadedHotfixVersion = "";

    private ZenHotfixLoader() {}

    /** Called at the earliest point in MainApplication.attachBaseContext (via ZenLog.install). */
    public static void installAtBoot(Context context) {
        if (context == null || installedThisBoot) return;
        installedThisBoot = true;
        try {
            SharedPreferences prefs = ZenPrefs.of(context);
            String hotfixVersion = prefs.getString(KEY_VERSION, "");
            if (hotfixVersion == null || hotfixVersion.isEmpty()) return;

            File dexFile = hotfixDexFile(context);
            // 1. Crash-loop rollback guard
            if (prefs.getBoolean(KEY_BOOTING, false)) {
                Log.w(TAG, "Previous boot with hotfix " + hotfixVersion + " did not stabilize — rolling back");
                clearHotfix(context);
                return;
            }
            // 2. Base APK version check (auto-wipe stale hotfix after installing a new Big Update APK)
            String baseVersion = ZenLog.bundleVersion();
            String savedBase = prefs.getString(KEY_BASE_VERSION, "");
            if (baseVersion == null || baseVersion.isEmpty() || !baseVersion.equals(savedBase)) {
                Log.i(TAG, "Base APK changed (" + savedBase + " -> " + baseVersion + ") — clearing stale hotfix");
                clearHotfix(context);
                return;
            }
            // 3. File existence & SHA-256 verification
            String expectedSha = prefs.getString(KEY_SHA256, "");
            if (!dexFile.isFile() || dexFile.length() == 0 || expectedSha == null || expectedSha.length() != 64) {
                clearHotfix(context);
                return;
            }
            String actualSha = sha256Hex(dexFile);
            if (!expectedSha.equalsIgnoreCase(actualSha)) {
                Log.w(TAG, "Hotfix SHA-256 mismatch — clearing");
                clearHotfix(context);
                return;
            }
            // 4. Android 14+ (API 34+) requires dynamically loaded DEX files to be read-only
            if (!dexFile.setReadOnly()) {
                Log.w(TAG, "Could not mark hotfix DEX read-only");
            }
            // 5. Mark booting synchronously before injecting DEX
            prefs.edit().putBoolean(KEY_BOOTING, true).commit();

            File optDir = new File(dexFile.getParentFile(), OPT_DIR);
            if (!optDir.exists()) optDir.mkdirs();

            ClassLoader hostLoader = ZenHotfixLoader.class.getClassLoader();
            if (hostLoader == null) {
                prefs.edit().putBoolean(KEY_BOOTING, false).apply();
                return;
            }
            DexClassLoader patchLoader = new DexClassLoader(
                dexFile.getAbsolutePath(),
                optDir.getAbsolutePath(),
                null,
                hostLoader.getParent()
            );
            prependDexElements(hostLoader, patchLoader);
            loadedHotfixVersion = hotfixVersion;
            Log.i(TAG, "Loaded Zen hotfix " + hotfixVersion + " cleanly");
        } catch (Throwable failure) {
            Log.e(TAG, "Hotfix boot injection failed — rolling back safely", failure);
            clearHotfix(context);
        }
    }

    /** Called once MainTabView has been running cleanly for ~3s to confirm the hotfix is stable. */
    public static void markBootStable(Context context) {
        if (context == null) return;
        try {
            SharedPreferences prefs = ZenPrefs.of(context);
            if (prefs.getBoolean(KEY_BOOTING, false)) {
                prefs.edit().putBoolean(KEY_BOOTING, false).apply();
            }
        } catch (RuntimeException ignored) { }
    }

    /** Returns the active hotfix version string if loaded, or empty string. */
    public static String activeHotfixVersion() {
        return loadedHotfixVersion;
    }

    /** Returns the higher of installed base bundle version and active hotfix version. */
    public static String effectiveVersion() {
        String base = ZenLog.bundleVersion();
        String hotfix = loadedHotfixVersion;
        if (hotfix == null || hotfix.isEmpty()) return base;
        Version bv = Version.parse(base);
        Version hv = Version.parse(hotfix);
        if (bv != null && hv != null && hv.compareTo(bv) > 0) return hotfix;
        return base;
    }

    /** Verifies SHA-256 and atomically installs a downloaded hotfix DEX for the next restart. */
    public static boolean installDownloadedHotfix(Context context, File downloadedFile,
            String version, String expectedSha256) throws IOException {
        if (context == null || downloadedFile == null || !downloadedFile.isFile() || downloadedFile.length() == 0) {
            return false;
        }
        if (expectedSha256 == null || expectedSha256.length() != 64) return false;
        String actual = sha256Hex(downloadedFile);
        if (!expectedSha256.equalsIgnoreCase(actual)) {
            return false;
        }
        File target = hotfixDexFile(context);
        File parent = target.getParentFile();
        if (parent != null && !parent.exists()) parent.mkdirs();
        if (target.exists()) {
            target.setWritable(true);
            target.delete();
        }
        copyFile(downloadedFile, target);
        target.setReadOnly();

        ZenPrefs.of(context).edit()
            .putString(KEY_VERSION, version)
            .putString(KEY_BASE_VERSION, ZenLog.bundleVersion())
            .putString(KEY_SHA256, expectedSha256.toLowerCase(Locale.US))
            .putBoolean(KEY_BOOTING, false)
            .commit();
        return true;
    }

    public static void clearHotfix(Context context) {
        if (context == null) return;
        loadedHotfixVersion = "";
        try {
            File dex = hotfixDexFile(context);
            if (dex.exists()) {
                dex.setWritable(true);
                dex.delete();
            }
            ZenPrefs.of(context).edit()
                .remove(KEY_VERSION)
                .remove(KEY_BASE_VERSION)
                .remove(KEY_SHA256)
                .putBoolean(KEY_BOOTING, false)
                .commit();
        } catch (RuntimeException ignored) { }
    }

    private static File hotfixDexFile(Context context) {
        return new File(new File(context.getFilesDir(), DIR_NAME), DEX_NAME);
    }

    private static void prependDexElements(ClassLoader hostLoader, ClassLoader patchLoader)
            throws ReflectiveOperationException {
        Object hostPathList = findField(hostLoader, "pathList").get(hostLoader);
        Object patchPathList = findField(patchLoader, "pathList").get(patchLoader);
        if (hostPathList == null || patchPathList == null) {
            throw new IllegalStateException("BaseDexClassLoader pathList unavailable");
        }
        Field elementsField = findField(hostPathList, "dexElements");
        Object[] hostElements = (Object[]) elementsField.get(hostPathList);
        Object[] patchElements = (Object[]) findField(patchPathList, "dexElements").get(patchPathList);
        if (hostElements == null || patchElements == null || patchElements.length == 0) {
            throw new IllegalStateException("dexElements unavailable");
        }
        Class<?> componentType = hostElements.getClass().getComponentType();
        Object[] combined = (Object[]) Array.newInstance(componentType, patchElements.length + hostElements.length);
        System.arraycopy(patchElements, 0, combined, 0, patchElements.length);
        System.arraycopy(hostElements, 0, combined, patchElements.length, hostElements.length);
        elementsField.set(hostPathList, combined);
    }

    private static Field findField(Object instance, String name) throws NoSuchFieldException {
        for (Class<?> clazz = instance.getClass(); clazz != null; clazz = clazz.getSuperclass()) {
            try {
                Field field = clazz.getDeclaredField(name);
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException ignored) { }
        }
        throw new NoSuchFieldException("Field " + name + " not found in " + instance.getClass());
    }

    static String sha256Hex(File file) throws IOException {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] buf = new byte[16384];
            try (FileInputStream in = new FileInputStream(file)) {
                int read;
                while ((read = in.read(buf)) > 0) md.update(buf, 0, read);
            }
            byte[] digest = md.digest();
            StringBuilder hex = new StringBuilder(64);
            for (byte b : digest) {
                hex.append(Character.forDigit((b >> 4) & 0xF, 16));
                hex.append(Character.forDigit(b & 0xF, 16));
            }
            return hex.toString();
        } catch (java.security.NoSuchAlgorithmException impossible) {
            throw new IOException(impossible);
        }
    }

    private static void copyFile(File src, File dst) throws IOException {
        byte[] buf = new byte[16384];
        try (FileInputStream in = new FileInputStream(src);
             FileOutputStream out = new FileOutputStream(dst)) {
            int read;
            while ((read = in.read(buf)) > 0) out.write(buf, 0, read);
            out.flush();
        }
    }
}
