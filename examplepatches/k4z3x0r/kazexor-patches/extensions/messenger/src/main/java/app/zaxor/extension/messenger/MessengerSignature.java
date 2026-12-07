/*
 * Adapted from HushMessenger / Hushfacebook / Andrew Liang morphe-patches (GPL-3.0).
 * See NOTICE and docs/messenger/THIRD_PARTY_NOTICES.md.
 */
package app.zaxor.extension.messenger;

import android.annotation.SuppressLint;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.content.pm.SigningInfo;
import android.os.Binder;
import android.os.Build;
import android.os.Process;
import android.util.Base64;

import java.security.MessageDigest;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Restores Meta's original certificate identity for re-signed Messenger builds inside Meta's own
 * self-trust, FBNS push verification, and same-key patched Facebook IPC calls.
 */
@SuppressWarnings("unused")
public final class MessengerSignature {
    private static final String DEFAULT_PACKAGE = "com.facebook.orca";
    private static final String FACEBOOK_PACKAGE = "com.facebook.katana";

    /** Original Meta signing certificate DER (Base64), shared across stock Meta apps. */
    private static final String META_CERT_BASE64 =
            "MIICaDCCAdECBEqcRhAwDQYJKoZIhvcNAQEEBQAwejELMAkGA1UEBhMCVVMxCzAJBgNVBAgTAkNBMRIwEAYDVQQH"
                    + "EwlQYWxvIEFsdG8xGDAWBgNVBAoTD0ZhY2Vib29rIE1vYmlsZTERMA8GA1UECxMIRmFjZWJvb2sxHTAbBgNVBAMT"
                    + "FEZhY2Vib29rIENvcnBvcmF0aW9uMCAXDTA5MDgzMTIxNTIxNloYDzIwNTAwOTI1MjE1MjE2WjB6MQswCQYDVQQG"
                    + "EwJVUzELMAkGA1UECBMCQ0ExEjAQBgNVBAcTCVBhbG8gQWx0bzEYMBYGA1UEChMPRmFjZWJvb2sgTW9iaWxlMREw"
                    + "DwYDVQQLEwhGYWNlYm9vazEdMBsGA1UEAxMURmFjZWJvb2sgQ29ycG9yYXRpb24wgZ8wDQYJKoZIhvcNAQEBBQAD"
                    + "gY0AMIGJAoGBAMIH1R3464yX2TugyMEALJKPqwDcG0L8peZumcwwI+0tIU2CK8WejjXdz19Ex66K3lDX4MQ09QDm"
                    + "wTH0ooNPmH/EZAYRXeIBjruw1aPCYb2XWBzP73avxxNabVnohV7NfqzI+HN+eUxgp2HFNrcrEfrI5gP12hotVKoQ"
                    + "O4oTwNvBAgMBAAEwDQYJKoZIhvcNAQEEBQADgYEAXum+i8uyUGSNO3QSkKgqHJ3C52oK8vIijx2fnEAHUpxEanAX"
                    + "XFqQDVFBgShm20a+ZVniFBYWSDmYIR9KZzFJ+yIyoQ0kdmOyapAx4V+EvBx00UH/mKAtdvhbLIqyVxtkabIy2Odo"
                    + "p/fKBPer5Kd1YVkWwHlAZWtYcXRXtCvZKKI=";

    static final Set<String> META_SIGNER_SHA256 = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "e3f9e1e0cf99d0e56a055ba65e241b3399f7cea524326b0cdd6ec1327ed0fdc1",
            "911d604446084ca7f4760b775bfc160fa8702441240a7258645d7a72c4312d27"
    )));

    private static volatile List<Signature> cachedOriginal;
    private static volatile String cachedOwnPackage;
    private static volatile Set<String> cachedOwnSigners;

    private MessengerSignature() {}

    public static List<Signature> originalSigners(PackageInfo info) {
        if (info == null || info.packageName == null) return null;
        if (ownPackage().equals(info.packageName)) return original();
        if (FACEBOOK_PACKAGE.equals(info.packageName) && isSameKeyCaller(info)) return original();
        return null;
    }

    public static Signature[] fbnsSigners(PackageInfo info, Signature[] reported) {
        if (info == null || info.packageName == null || !ownPackage().equals(info.packageName)) {
            return reported;
        }
        List<Signature> list = original();
        return list.toArray(new Signature[0]);
    }

    /**
     * When Meta's family link launcher rejects a re-signed Threads or Instagram app (returns false),
     * fall back to standard Android implicit/explicit Activity launch.
     */
    public static void familyLinkLaunched(boolean succeeded, Context context, Intent intent) {
        if (succeeded || context == null || intent == null) return;
        try {
            Intent copy = new Intent(intent);
            if (!(context instanceof android.app.Activity)) {
                copy.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            context.startActivity(copy);
        } catch (Throwable t) {
            MessengerLogger.w("Family link fallback failed: " + t.getMessage());
        }
    }

    private static List<Signature> original() {
        List<Signature> list = cachedOriginal;
        if (list == null) {
            list = Collections.singletonList(new Signature(Base64.decode(META_CERT_BASE64, Base64.DEFAULT)));
            cachedOriginal = list;
        }
        return list;
    }

    static String ownPackage() {
        String pkg = cachedOwnPackage;
        if (pkg != null) return pkg;
        try {
            if (Build.VERSION.SDK_INT >= 28) {
                String proc = Application.getProcessName();
                if (proc != null && !proc.isEmpty()) {
                    int colon = proc.indexOf(':');
                    pkg = colon < 0 ? proc : proc.substring(0, colon);
                }
            }
        } catch (Throwable ignored) {}
        if (pkg == null || pkg.isEmpty()) {
            Context ctx = MessengerSettings.getAppContext();
            if (ctx != null) pkg = ctx.getPackageName();
        }
        if (pkg == null || pkg.isEmpty()) return DEFAULT_PACKAGE;
        cachedOwnPackage = pkg;
        return pkg;
    }

    private static boolean isSameKeyCaller(PackageInfo info) {
        int caller = Binder.getCallingUid();
        if (caller == Process.myUid() || info.applicationInfo == null || info.applicationInfo.uid != caller) {
            return false;
        }
        try {
            Context ctx = MessengerSettings.getAppContext();
            if (ctx == null) return false;
            PackageManager pm = ctx.getPackageManager();
            String[] names = pm.getPackagesForUid(caller);
            if (names == null || names.length == 0) return false;
            for (String n : names) {
                if (!FACEBOOK_PACKAGE.equals(n)) return false;
            }
            Set<String> ours = cachedOwnSigners;
            if (ours == null) {
                ours = currentSigners(pm, ctx.getPackageName());
                if (ours.isEmpty()) return false;
                cachedOwnSigners = ours;
            }
            if (!Collections.disjoint(ours, META_SIGNER_SHA256)) return false;
            return ours.equals(currentSigners(pm, FACEBOOK_PACKAGE));
        } catch (Throwable ignored) {
            return false;
        }
    }

    @SuppressLint("PackageManagerGetSignatures")
    @SuppressWarnings("deprecation")
    private static Set<String> currentSigners(PackageManager pm, String pkg) {
        Set<String> out = new HashSet<>();
        try {
            Signature[] sigs = null;
            if (Build.VERSION.SDK_INT >= 28) {
                PackageInfo pi = pm.getPackageInfo(pkg, PackageManager.GET_SIGNING_CERTIFICATES);
                SigningInfo si = pi != null ? pi.signingInfo : null;
                if (si != null) {
                    sigs = si.getApkContentsSigners();
                }
            } else {
                PackageInfo pi = pm.getPackageInfo(pkg, PackageManager.GET_SIGNATURES);
                sigs = pi != null ? pi.signatures : null;
            }
            if (sigs != null) {
                MessageDigest md = MessageDigest.getInstance("SHA-256");
                for (Signature s : sigs) {
                    if (s == null) continue;
                    byte[] hash = md.digest(s.toByteArray());
                    StringBuilder hex = new StringBuilder(hash.length * 2);
                    for (byte b : hash) {
                        hex.append(Character.forDigit((b >>> 4) & 0xF, 16));
                        hex.append(Character.forDigit(b & 0xF, 16));
                    }
                    out.add(hex.toString());
                }
            }
        } catch (Throwable ignored) {}
        return out;
    }
}
