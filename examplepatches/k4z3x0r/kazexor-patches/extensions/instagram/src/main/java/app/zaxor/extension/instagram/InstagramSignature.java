package app.zaxor.extension.instagram;

import android.app.Application;
import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.content.pm.SigningInfo;
import android.os.Build;
import android.util.Base64;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.security.MessageDigest;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * Own-certificate-only signature trust helper & versionCode spoofer for Instagram X0R.
 *
 * Hardened security guarantees:
 * - Strictly accepts ONLY this exact APK's active single signing certificate (SHA-256).
 * - Never falls back to revoked historical signing certificates or SHA-1 digests.
 * - Never matches via substring toString().contains(); inspects only exact SHA-256 String fields.
 * - Supports lazy initialization via ActivityThread.currentApplication() if invoked before Application.onCreate().
 * - Holds a patch-rewritable getOriginalVersionCode() stub so Disable Play Store Auto-Updates
 *   never clobbers Application.onCreate() registers.
 */
public final class InstagramSignature {
    private static volatile Set<String> ownSha256Hashes = Collections.emptySet();
    private static volatile String ownPackageName = "";
    private static volatile boolean initialized = false;

    private InstagramSignature() {
    }

    /**
     * Rewritten at patch time by Disable Play Store Auto-Updates to return the original APK versionCode.
     * Returns -1L when the versionCode patch is not applied.
     */
    public static long getOriginalVersionCode() {
        return -1L;
    }

    public static void init(Context context) {
        if (context == null) {
            return;
        }
        if (initialized && !ownSha256Hashes.isEmpty()) {
            return;
        }
        synchronized (InstagramSignature.class) {
            if (initialized && !ownSha256Hashes.isEmpty()) {
                return;
            }
            Context appCtx = context.getApplicationContext() != null ? context.getApplicationContext() : context;
            ownPackageName = appCtx.getPackageName();
            ownSha256Hashes = extractActiveSha256Hashes(appCtx, ownPackageName);
            initialized = !ownSha256Hashes.isEmpty();
        }
    }

    private static void ensureLazyInit() {
        if (initialized && !ownSha256Hashes.isEmpty()) {
            return;
        }
        Context ctx = InstagramRuntime.getAppContext();
        if (ctx != null) {
            init(ctx);
            return;
        }
        try {
            Class<?> at = Class.forName("android.app.ActivityThread");
            Method currentApp = at.getDeclaredMethod("currentApplication");
            Object app = currentApp.invoke(null);
            if (app instanceof Application) {
                init((Application) app);
            }
        } catch (Throwable ignored) {
        }
    }

    /**
     * Returns true ONLY if keyHashObj holds the exact SHA-256 key hash of this APK's own active signer.
     */
    public static boolean isOwnCertificate(Object keyHashObj) {
        if (keyHashObj == null) {
            return false;
        }
        ensureLazyInit();
        Set<String> hashes = ownSha256Hashes;
        if (hashes.isEmpty()) {
            return false;
        }
        if (keyHashObj instanceof String) {
            return matchesExactSha256((String) keyHashObj, hashes);
        }
        try {
            Class<?> cls = keyHashObj.getClass();
            for (int depth = 0; depth < 3 && cls != null && cls != Object.class; depth++, cls = cls.getSuperclass()) {
                for (Field f : cls.getDeclaredFields()) {
                    if (f.getType() != String.class) {
                        continue;
                    }
                    f.setAccessible(true);
                    Object val = f.get(keyHashObj);
                    if (val instanceof String && matchesExactSha256((String) val, hashes)) {
                        return true;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    /**
     * Used by two-argument scope checks: requires BOTH KeyHash arguments to match this APK's own certificate.
     */
    public static boolean areBothOwnCertificate(Object keyHashA, Object keyHashB) {
        return isOwnCertificate(keyHashA) && isOwnCertificate(keyHashB);
    }

    private static boolean matchesExactSha256(String candidate, Set<String> ownSet) {
        if (candidate == null) {
            return false;
        }
        int len = candidate.length();
        // Base64URL/Std SHA-256 is 43 or 44 chars; hex SHA-256 is 64 chars.
        if (len != 43 && len != 44 && len != 64) {
            return false;
        }
        return ownSet.contains(candidate);
    }

    /**
     * Spoofs PackageInfo.versionCode strictly for this app's own PackageInfo
     * when Disable Play Store Auto-Updates is active.
     */
    @SuppressWarnings("deprecation")
    public static int spoofVersionCodeIfSelf(PackageInfo info) {
        if (info == null) {
            return 0;
        }
        long orig = getOriginalVersionCode();
        if (orig > 0L) {
            ensureLazyInit();
            String self = ownPackageName;
            if (self != null && !self.isEmpty() && self.equals(info.packageName)) {
                return (int) orig;
            }
        }
        return info.versionCode;
    }

    /**
     * Spoofs PackageInfo.getLongVersionCode() strictly for this app's own PackageInfo
     * when Disable Play Store Auto-Updates is active.
     */
    @SuppressWarnings("deprecation")
    public static long spoofLongVersionCodeIfSelf(PackageInfo info) {
        if (info == null) {
            return 0L;
        }
        long orig = getOriginalVersionCode();
        if (orig > 0L) {
            ensureLazyInit();
            String self = ownPackageName;
            if (self != null && !self.isEmpty() && self.equals(info.packageName)) {
                return orig;
            }
        }
        return Build.VERSION.SDK_INT >= 28 ? info.getLongVersionCode() : (long) info.versionCode;
    }

    @SuppressWarnings("deprecation")
    private static Set<String> extractActiveSha256Hashes(Context ctx, String pkgName) {
        Set<String> out = new HashSet<>();
        try {
            PackageManager pm = ctx.getPackageManager();
            Signature[] sigs = null;
            if (Build.VERSION.SDK_INT >= 28) {
                PackageInfo pi = pm.getPackageInfo(pkgName, PackageManager.GET_SIGNING_CERTIFICATES);
                SigningInfo si = pi != null ? pi.signingInfo : null;
                if (si != null && !si.hasMultipleSigners()) {
                    sigs = si.getApkContentsSigners();
                }
            } else {
                PackageInfo pi = pm.getPackageInfo(pkgName, PackageManager.GET_SIGNATURES);
                if (pi != null) {
                    sigs = pi.signatures;
                }
            }
            if (sigs == null || sigs.length != 1 || sigs[0] == null) {
                return Collections.emptySet();
            }
            byte[] cert = sigs[0].toByteArray();
            byte[] sha256 = MessageDigest.getInstance("SHA-256").digest(cert);
            out.add(Base64.encodeToString(sha256, Base64.URL_SAFE | Base64.NO_WRAP | Base64.NO_PADDING));
            out.add(Base64.encodeToString(sha256, Base64.NO_WRAP));
            out.add(toHex(sha256));
        } catch (Throwable ignored) {
        }
        return Collections.unmodifiableSet(out);
    }

    private static String toHex(byte[] bytes) {
        char[] hex = "0123456789abcdef".toCharArray();
        char[] out = new char[bytes.length * 2];
        for (int i = 0; i < bytes.length; i++) {
            int v = bytes[i] & 0xFF;
            out[i * 2] = hex[v >>> 4];
            out[i * 2 + 1] = hex[v & 0x0F];
        }
        return new String(out);
    }

    static void setOwnSha256HashesForTest(Set<String> hashes) {
        ownSha256Hashes = hashes != null ? Collections.unmodifiableSet(new HashSet<>(hashes)) : Collections.emptySet();
        initialized = !ownSha256Hashes.isEmpty();
    }
}
