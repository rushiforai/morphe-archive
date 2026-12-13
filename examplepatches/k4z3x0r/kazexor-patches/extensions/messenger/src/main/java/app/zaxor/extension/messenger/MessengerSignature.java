/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/messenger/src/main/java/app/zaxor/extension/messenger/MessengerSignature.java
// Java / Android API 26+ / Clean-Room KazeXor re-signed certificate identity & family link fallback bridge

package app.zaxor.extension.messenger;

import android.annotation.SuppressLint;
import android.annotation.TargetApi;
import android.app.Activity;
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
 * Clean-room KazeXor runtime bridge supplying the public stock Meta APK signing certificate
 * to Messenger's internal self-verification and push-service checks on re-signed builds,
 * plus safe standard-Intent fallback when family-app verification blocks cross-app links.
 */
@SuppressWarnings("unused")
public final class MessengerSignature {

    private static final String STOCK_ORCA_PKG = "com.facebook.orca";
    private static final String STOCK_FB_PKG = "com.facebook.katana";

    /** Public X.509 certificate DER (Base64) extracted from stock Play Store com.facebook.orca APK. */
    private static final String STOCK_META_CERT_B64 =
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

    static final Set<String> STOCK_META_SHA256 = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "e3f9e1e0cf99d0e56a055ba65e241b3399f7cea524326b0cdd6ec1327ed0fdc1",
            "911d604446084ca7f4760b775bfc160fa8702441240a7258645d7a72c4312d27"
    )));

    private static volatile List<Signature> cachedCertList;
    private static volatile String cachedProcessPkg;
    private static volatile Set<String> cachedSelfDigests;

    private MessengerSignature() {}

    /** Supplies stock certificate list for self-package and same-key sibling Facebook IPC calls. */
    public static List<Signature> originalSigners(PackageInfo info) {
        if (info == null || info.packageName == null) return null;
        String selfPkg = ownPackage();
        if (selfPkg.equals(info.packageName)) return stockCertList();
        if (STOCK_FB_PKG.equals(info.packageName) && verifySameKeySiblingCaller(info)) {
            return stockCertList();
        }
        return null;
    }

    /** Supplies stock certificate array for FBNS self-verification checks. */
    public static Signature[] fbnsSigners(PackageInfo info, Signature[] observed) {
        if (info == null || info.packageName == null || !ownPackage().equals(info.packageName)) {
            return observed;
        }
        List<Signature> cert = stockCertList();
        return cert.toArray(new Signature[0]);
    }

    /** Falls back to standard Android Activity launch when Meta family-signature verification rejects a link. */
    public static void familyLinkLaunched(boolean handled, Context context, Intent intent) {
        if (handled || context == null || intent == null) return;
        try {
            Intent launch = new Intent(intent);
            if (!(context instanceof Activity)) {
                launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            context.startActivity(launch);
        } catch (Throwable t) {
            MessengerLogger.w("Family link fallback launch skipped: " + t.getMessage());
        }
    }

    static String ownPackage() {
        String pkg = cachedProcessPkg;
        if (pkg != null) return pkg;
        if (Build.VERSION.SDK_INT >= 28) {
            pkg = Api28IdentityHelper.resolveProcessPackage();
        }
        if (pkg == null || pkg.isEmpty()) {
            Context ctx = MessengerSettings.getAppContext();
            if (ctx != null) pkg = ctx.getPackageName();
        }
        if (pkg == null || pkg.isEmpty()) return STOCK_ORCA_PKG;
        cachedProcessPkg = pkg;
        return pkg;
    }

    private static List<Signature> stockCertList() {
        List<Signature> list = cachedCertList;
        if (list == null) {
            byte[] der = Base64.decode(STOCK_META_CERT_B64, Base64.DEFAULT);
            list = Collections.singletonList(new Signature(der));
            cachedCertList = list;
        }
        return list;
    }

    private static boolean verifySameKeySiblingCaller(PackageInfo info) {
        int callerUid = Binder.getCallingUid();
        if (callerUid == Process.myUid() || info.applicationInfo == null || info.applicationInfo.uid != callerUid) {
            return false;
        }
        try {
            Context ctx = MessengerSettings.getAppContext();
            if (ctx == null) return false;
            PackageManager pm = ctx.getPackageManager();
            String[] callerPkgs = pm.getPackagesForUid(callerUid);
            if (callerPkgs == null || callerPkgs.length == 0) return false;
            for (String p : callerPkgs) {
                if (!STOCK_FB_PKG.equals(p)) return false;
            }
            Set<String> selfDigests = cachedSelfDigests;
            if (selfDigests == null) {
                selfDigests = computeSignerDigests(pm, ctx.getPackageName());
                if (selfDigests.isEmpty()) return false;
                cachedSelfDigests = selfDigests;
            }
            if (!Collections.disjoint(selfDigests, STOCK_META_SHA256)) return false;
            return selfDigests.equals(computeSignerDigests(pm, STOCK_FB_PKG));
        } catch (Throwable ignored) {
            return false;
        }
    }

    @SuppressLint("PackageManagerGetSignatures")
    @SuppressWarnings("deprecation")
    private static Set<String> computeSignerDigests(PackageManager pm, String pkg) {
        Set<String> digests = new HashSet<>();
        try {
            Signature[] sigs = Build.VERSION.SDK_INT >= 28
                    ? Api28IdentityHelper.getApkSigners(pm, pkg)
                    : getLegacySigners(pm, pkg);
            if (sigs == null) return digests;
            MessageDigest sha256 = MessageDigest.getInstance("SHA-256");
            for (Signature sig : sigs) {
                if (sig == null) continue;
                byte[] raw = sha256.digest(sig.toByteArray());
                StringBuilder hex = new StringBuilder(raw.length * 2);
                for (byte b : raw) {
                    hex.append(Character.forDigit((b >>> 4) & 0xF, 16));
                    hex.append(Character.forDigit(b & 0xF, 16));
                }
                digests.add(hex.toString());
            }
        } catch (Throwable ignored) {
        }
        return digests;
    }

    @SuppressLint("PackageManagerGetSignatures")
    @SuppressWarnings("deprecation")
    private static Signature[] getLegacySigners(PackageManager pm, String pkg) throws PackageManager.NameNotFoundException {
        PackageInfo pi = pm.getPackageInfo(pkg, PackageManager.GET_SIGNATURES);
        return pi != null ? pi.signatures : null;
    }

    @TargetApi(28)
    private static final class Api28IdentityHelper {
        static String resolveProcessPackage() {
            try {
                String proc = Application.getProcessName();
                if (proc == null || proc.isEmpty()) return null;
                int colon = proc.indexOf(':');
                return colon < 0 ? proc : proc.substring(0, colon);
            } catch (Throwable ignored) {
                return null;
            }
        }

        static Signature[] getApkSigners(PackageManager pm, String pkg) throws PackageManager.NameNotFoundException {
            PackageInfo pi = pm.getPackageInfo(pkg, PackageManager.GET_SIGNING_CERTIFICATES);
            SigningInfo si = pi != null ? pi.signingInfo : null;
            return si != null ? si.getApkContentsSigners() : null;
        }
    }
}
