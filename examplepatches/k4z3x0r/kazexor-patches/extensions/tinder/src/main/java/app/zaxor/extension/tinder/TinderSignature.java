// extensions/tinder/src/main/java/app/zaxor/extension/tinder/TinderSignature.java
// Java / Android API 26+ / Pure non-root own-package official Tinder signature spoofer & versionCode restoration
// Adapted from MorpheApp/morphe-patches, SysAdminDoc/HushThreads & WaggBR/Wagg13Patch_Morphe (GPL-3.0).

package app.zaxor.extension.tinder;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.content.pm.SigningInfo;
import android.content.pm.VersionedPackage;
import android.os.Build;
import android.os.Process;

import java.util.Base64;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

@SuppressWarnings("unused")
public final class TinderSignature {

    /**
     * Verified official Tinder signing certificate (DER Base64, O=Tinder).
     * SHA-256: 8ab14fd750b820574d20c35441ea14a9b5d1959a31040cec12b46bb290f4da1b
     * Verified cryptographically against stock com.tinder 17.45.0 (versionCode 17450019).
     */
    public static final String OFFICIAL_CERT_BASE64 =
            "MIIBmTCCAQKgAwIBAgIEUeAnWDANBgkqhkiG9w0BAQUFADARMQ8wDQYDVQQKEwZUaW5kZXIwHhcN"
                    + "MTMwNzEyMTU1NzEyWhcNMzgwNzA2MTU1NzEyWjARMQ8wDQYDVQQKEwZUaW5kZXIwgZ8wDQYJKoZI"
                    + "hvcNAQEBBQADgY0AMIGJAoGBANDB/26UYsv6HWhfvI7WvEgFPbL5eHe1dCDONKD5I/MQi4GhhpWqe"
                    + "xBWZCj9bs2YeWXWygcrM8kEDEH04rdEhobD+uzkXlc9Lkp/VRpt+rfpai6cNf64+TNor/wwmRdxl"
                    + "vAg4cC4MEpgIcbn0pOS/HiDLv3Fll8J0mTiuOhw/1ajAgMBAAEwDQYJKoZIhvcNAQEFBQADgYEAt5"
                    + "4DELzcQ79BwmPtuq7QS6QI2CF24eWUU61A3zLWzABSFlw9eE87eXwwwQh4TXv8Nwv3zU1drqbrDdB"
                    + "rKkRJ7w5ztZrMnII5NEpDuXx8hYjCCsUWIRtthaty6OcwECylY2Obqi3E+l+DJfRqq2VP6S77vJKk"
                    + "PIfb3CWZ2mzVVD8=";

    public static final String OFFICIAL_CERT_SHA256 =
            "8ab14fd750b820574d20c35441ea14a9b5d1959a31040cec12b46bb290f4da1b";

    private static volatile String ownPackageName = null;
    private static volatile Signature cachedOfficialSignature;
    private static final Set<SigningInfo> OWN_SIGNING_INFOS =
            Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));

    private TinderSignature() {
    }

    public static void init(Context context) {
        if (context == null) return;
        String pkg = context.getPackageName();
        if (pkg != null && !pkg.isEmpty()) {
            ownPackageName = pkg;
        }
    }

    public static Signature getOfficialSignature() {
        Signature sig = cachedOfficialSignature;
        if (sig == null) {
            byte[] der = Base64.getDecoder().decode(OFFICIAL_CERT_BASE64);
            sig = new Signature(der);
            cachedOfficialSignature = sig;
        }
        return sig;
    }

    static void setOwnPackageNameForTests(String pkg) {
        ownPackageName = pkg;
    }

    public static boolean isOwnPackageInfo(PackageInfo info) {
        if (info == null) return false;
        ApplicationInfo ai = info.applicationInfo;
        if (ai != null && ai.uid > 0) {
            // Strict UID check: never fall through on UID mismatch (prevents cross-package spoofing on side-by-side clones).
            return ai.uid == Process.myUid();
        }
        String pkg = ownPackageName;
        return pkg != null && !pkg.isEmpty() && pkg.equals(info.packageName);
    }

    private static boolean shouldSpoof() {
        // Note: May be called during early ContentProvider/Firebase init before Application.onCreate;
        // if SPOOF_SIGNATURE is applied (or prefs not yet loaded when called via spoof hook), honor toggle safely.
        if (TinderSettings.getPrefs() == null) {
            return true;
        }
        return TinderSettings.isFeatureActive(TinderPatchFeature.SPOOF_SIGNATURE);
    }

    /**
     * Zero-insert call-site wrappers for PackageManager.getPackageInfo(...) overloads.
     * Replacing invoke-virtual in place (before move-result-object) avoids try/catch register-merge
     * VerifyErrors when D8 reuses the package-name String register for the PackageInfo result.
     */
    @SuppressWarnings("deprecation")
    public static PackageInfo getPackageInfo(PackageManager pm, String packageName, int flags)
            throws PackageManager.NameNotFoundException {
        return spoofPackageInfo(pm.getPackageInfo(packageName, flags));
    }

    public static PackageInfo getPackageInfo(
            PackageManager pm, String packageName, PackageManager.PackageInfoFlags flags)
            throws PackageManager.NameNotFoundException {
        if (Build.VERSION.SDK_INT >= 33) {
            return spoofPackageInfo(pm.getPackageInfo(packageName, flags));
        }
        return null;
    }

    @SuppressWarnings("deprecation")
    public static PackageInfo getPackageInfo(PackageManager pm, VersionedPackage versionedPackage, int flags)
            throws PackageManager.NameNotFoundException {
        return spoofPackageInfo(pm.getPackageInfo(versionedPackage, flags));
    }

    public static PackageInfo getPackageInfo(
            PackageManager pm, VersionedPackage versionedPackage, PackageManager.PackageInfoFlags flags)
            throws PackageManager.NameNotFoundException {
        if (Build.VERSION.SDK_INT >= 33) {
            return spoofPackageInfo(pm.getPackageInfo(versionedPackage, flags));
        }
        return null;
    }

    /**
     * Intercepts PackageManager.getPackageInfo(...) return values for own package.
     */
    @SuppressWarnings("deprecation")
    public static PackageInfo spoofPackageInfo(PackageInfo info) {
        if (info == null) return null;
        try {
            if (isOwnPackageInfo(info)) {
                if (Build.VERSION.SDK_INT >= 28 && info.signingInfo != null) {
                    OWN_SIGNING_INFOS.add(info.signingInfo);
                }
                if (shouldSpoof() && info.signatures != null && info.signatures.length > 0) {
                    info.signatures = new Signature[]{getOfficialSignature()};
                    TinderHooks.recordHit(TinderPatchFeature.SPOOF_SIGNATURE.featureId);
                }
            }
        } catch (Throwable ignored) {
        }
        return info;
    }

    private static boolean isOwnSigningInfo(SigningInfo signingInfo) {
        return signingInfo != null && OWN_SIGNING_INFOS.contains(signingInfo);
    }

    /**
     * Zero-scratch call-site wrapper for SigningInfo.getApkContentsSigners() (API 28+).
     * Strictly scoped to own-package SigningInfo instances so Google Play Services verification
     * of third-party packages (e.g. com.google.android.gms) is never altered.
     */
    public static Signature[] getApkContentsSigners(SigningInfo signingInfo) {
        if (signingInfo == null || Build.VERSION.SDK_INT < 28) return null;
        Signature[] original = signingInfo.getApkContentsSigners();
        return spoofSigningInfoSigners(signingInfo, original);
    }

    /**
     * Zero-scratch call-site wrapper for SigningInfo.getSigningCertificateHistory() (API 28+).
     * Strictly scoped to own-package SigningInfo instances.
     */
    public static Signature[] getSigningCertificateHistory(SigningInfo signingInfo) {
        if (signingInfo == null || Build.VERSION.SDK_INT < 28) return null;
        Signature[] original = signingInfo.getSigningCertificateHistory();
        return spoofSigningInfoSigners(signingInfo, original);
    }

    /**
     * Intercepts SigningInfo.getApkContentsSigners() / getSigningCertificateHistory() reads on API 28+.
     */
    public static Signature[] spoofSigningInfoSigners(SigningInfo signingInfo, Signature[] original) {
        if (original == null || original.length == 0) return original;
        try {
            if (Build.VERSION.SDK_INT >= 28 && isOwnSigningInfo(signingInfo) && shouldSpoof()) {
                TinderHooks.recordHit(TinderPatchFeature.SPOOF_SIGNATURE.featureId);
                return new Signature[]{getOfficialSignature()};
            }
        } catch (Throwable ignored) {
        }
        return original;
    }

    /**
     * Restores the real stock versionCode on PackageInfo.versionCode reads when Disable Play Store Auto-Updates is applied.
     */
    @SuppressWarnings("deprecation")
    public static int getSpoofedVersionCode(PackageInfo info) {
        if (info == null) return 0;
        int realVc = TinderSettings.getRealVersionCode();
        if (realVc > 0 && isOwnPackageInfo(info)) {
            TinderHooks.recordHit(TinderPatchFeature.DISABLE_PLAY_AUTO_UPDATES.featureId);
            return realVc;
        }
        return info.versionCode;
    }

    /**
     * Restores the real stock versionCode on PackageInfo.getLongVersionCode() reads (API 28+).
     */
    @SuppressWarnings("deprecation")
    public static long getSpoofedLongVersionCode(PackageInfo info) {
        if (info == null) return 0L;
        int realVc = TinderSettings.getRealVersionCode();
        if (realVc > 0 && isOwnPackageInfo(info)) {
            TinderHooks.recordHit(TinderPatchFeature.DISABLE_PLAY_AUTO_UPDATES.featureId);
            return realVc;
        }
        if (Build.VERSION.SDK_INT >= 28) {
            return info.getLongVersionCode();
        }
        return info.versionCode;
    }
}
