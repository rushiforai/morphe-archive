package fr.josselinonduty.snapchat.tools;

import android.content.Context;
import android.os.Build;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

import fr.josselinonduty.snapchat.Prefs;

/**
 * Device Spoofer (partial): rewrites android.os.Build static String fields in-process (reflection
 * write with read-back verification, sun.misc.Unsafe static field fallback; seen by Java and JNI
 * static-field readers), hooks app-side Settings.Secure "android_id" reads and app-side
 * PackageManager.getInstallerPackageName reads. Originals are kept so disabling restores.
 * Remaining gap: system-property backed framework/native readers (TelephonyManager, WifiInfo,
 * native __system_property_get) are not hooked.
 */
public final class DeviceSpoofer {
    private static final String TAG = "SnapTweaksDeviceSpoof";
    public static final String[] ALLOWED = {
            "MODEL", "MANUFACTURER", "BRAND", "DEVICE", "PRODUCT", "HARDWARE",
            "BOARD", "DISPLAY", "ID", "FINGERPRINT", "BOOTLOADER", "HOST", "USER", "TAGS"
    };
    private static final Map<String, String> originals = new LinkedHashMap<>();
    private static final java.util.concurrent.atomic.AtomicInteger androidIdLogCount = new java.util.concurrent.atomic.AtomicInteger();
    private static final java.util.concurrent.atomic.AtomicInteger installerLogCount = new java.util.concurrent.atomic.AtomicInteger();
    private static Object unsafe;
    private static boolean resolvedUnsafe;

    private DeviceSpoofer() {}

    public static synchronized void sync(Context context) {
        try {
            if (!Prefs.getBool(Prefs.DEVICE_SPOOFER, false)) {
                restore();
                return;
            }
            Map<String, String> wanted = parse(Prefs.getString(Prefs.DEVICE_SPOOF_CONFIG, ""));
            if (wanted.isEmpty()) {
                Prefs.setString("device_spoofer_status", "No key=value spoof entries configured");
                restore();
                return;
            }
            int changed = 0;
            StringBuilder done = new StringBuilder();
            for (String name : ALLOWED) {
                String value = wanted.get(name);
                if (value == null || value.isEmpty()) continue;
                if (setBuildField(name, value)) {
                    changed++;
                    if (done.length() > 0) done.append(", ");
                    done.append(name).append('=').append(value);
                }
            }
            String androidId = wanted.get("ANDROID_ID");
            String installer = wanted.get("INSTALLER_PACKAGE");
            StringBuilder extra = new StringBuilder();
            if (androidId != null && !androidId.isEmpty()) extra.append(" + ANDROID_ID=").append(androidId);
            if (installer != null && !installer.isEmpty()) extra.append(" + INSTALLER_PACKAGE=").append(installer);
            String status = (changed > 0 || extra.length() > 0)
                    ? "Spoofed " + changed + " Build field(s)" + (done.length() > 0 ? ": " + done : "") + extra
                    : "No Build field rewritten on this runtime (see logcat " + TAG + ")";
            Prefs.setString("device_spoofer_status", status);
            android.util.Log.i(TAG, status);
        } catch (Throwable t) {
            Prefs.setString("device_spoofer_status", "Error: " + t);
            android.util.Log.w(TAG, "sync failed", t);
        }
    }

    public static int configuredCount() {
        return parse(Prefs.getString(Prefs.DEVICE_SPOOF_CONFIG, "")).size();
    }

    /** App-side Settings.Secure android_id reads (ojp/oq7/xic): return configured ANDROID_ID when spoofing. */
    public static String spoofAndroidId(String original) {
        try {
            if (!Prefs.getBool(Prefs.DEVICE_SPOOFER, false)) return original;
            String id = parse(Prefs.getString(Prefs.DEVICE_SPOOF_CONFIG, "")).get("ANDROID_ID");
            if (id == null || id.isEmpty()) return original;
            if (androidIdLogCount.getAndIncrement() < 8) {
                android.util.Log.i(TAG, "android_id -> " + id);
            }
            return id;
        } catch (Throwable t) {
            return original;
        }
    }

    /** App-side PackageManager.getInstallerPackageName reads (el81/hdb0/iz00/m3u0/pzb/BuildInfo). */
    public static String spoofInstallerPackage(String original) {
        try {
            if (!Prefs.getBool(Prefs.DEVICE_SPOOFER, false)) return original;
            String pkg = parse(Prefs.getString(Prefs.DEVICE_SPOOF_CONFIG, "")).get("INSTALLER_PACKAGE");
            if (pkg == null || pkg.isEmpty()) return original;
            if (installerLogCount.getAndIncrement() < 8) {
                android.util.Log.i(TAG, "installer_package -> " + pkg);
            }
            return pkg;
        } catch (Throwable t) {
            return original;
        }
    }

    private static Map<String, String> parse(String cfg) {
        Map<String, String> out = new LinkedHashMap<>();
        if (cfg == null) return out;
        for (String line : cfg.split("[\\r\\n;]+")) {
            int eq = line.indexOf('=');
            if (eq <= 0) continue;
            String key = line.substring(0, eq).trim().toUpperCase(Locale.ROOT);
            String value = line.substring(eq + 1).trim();
            if (!value.isEmpty()) out.put(key, value);
        }
        return out;
    }

    private static Object unsafe() {
        if (resolvedUnsafe) return unsafe;
        resolvedUnsafe = true;
        try {
            Class<?> uc = Class.forName("sun.misc.Unsafe");
            Field uf = uc.getDeclaredField("theUnsafe");
            uf.setAccessible(true);
            unsafe = uf.get(null);
        } catch (Throwable t) {
            android.util.Log.w(TAG, "Unsafe unavailable, will try final-field reflection: " + t);
            unsafe = null;
        }
        return unsafe;
    }

    private static boolean setBuildField(String name, String value) {
        try {
            Field target = Build.class.getField(name);
            if (target.getType() != String.class) return false;
            Object original = target.get(null);
            if (!originals.containsKey(name)) originals.put(name, original instanceof String ? (String) original : null);
            return writeStatic(target, value);
        } catch (Throwable t) {
            android.util.Log.w(TAG, "set " + name + " failed: " + t);
        }
        return false;
    }

    private static boolean writeStatic(Field target, String value) {
        // Attempt 1: setAccessible + Field.set with read-back verification (verified on Android 16 ART:
        // static final String fields accept the write even without a Field.modifiers field).
        try {
            target.setAccessible(true);
            target.set(null, value);
            if (value.equals(target.get(null))) return true;
        } catch (Throwable t) {
            android.util.Log.w(TAG, "reflection set failed for " + target.getName() + ": " + t);
        }
        // Attempt 2: JDK-style Unsafe static field API (absent on Android's sun.misc.Unsafe, kept for runtimes that expose it).
        try {
            Object u = unsafe();
            if (u != null) {
                Method baseM = u.getClass().getMethod("staticFieldBase", Field.class);
                Method offM = u.getClass().getMethod("staticFieldOffset", Field.class);
                Method putM = u.getClass().getMethod("putObject", Object.class, long.class, Object.class);
                Object base = baseM.invoke(u, target);
                long off = (Long) offM.invoke(u, target);
                putM.invoke(u, base, off, value);
                return value.equals(target.get(null));
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    private static void restore() {
        if (originals.isEmpty()) return;
        int restored = 0;
        for (Map.Entry<String, String> e : new ArrayList<>(originals.entrySet())) {
            try {
                Field target = Build.class.getField(e.getKey());
                if (e.getValue() != null && writeStatic(target, e.getValue())) restored++;
            } catch (Throwable t) {
                android.util.Log.w(TAG, "restore " + e.getKey() + " failed: " + t);
            }
        }
        originals.clear();
        if (restored > 0) {
            try {
                Prefs.setString("device_spoofer_status", "Restored " + restored + " Build field(s)");
            } catch (Throwable ignored) {
            }
            android.util.Log.i(TAG, "restored " + restored + " Build field(s)");
        }
    }
}
