/*
 * KazeXor Patches modifications — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// Derived from Nezumi-2711/morphe-patches@cf07fe6f (GPL-3.0).
// Modified by https://github.com/k4z3x0r/kazexor-patches
package app.zaxor.extension.zalo.backup;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.os.Build;

import java.security.MessageDigest;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;

/**
 * Serves the Google Maps module from verified microG instead of Google Play services so re-signed
 * Zalo renders location-sharing maps cleanly without failing Play services' Maps API key check.
 */
public final class MapsMicroG {
    private static final String TAG = "MapsMicroG";
    private static final String CREATOR = "com.google.android.gms.maps.internal.CreatorImpl";

    /**
     * Pinned SHA-256 signing certificate digests for official app.revanced.android.gms providers:
     * 1. Official ReVanced GmsCore (ReVanced/GmsCore, O=ReVanced)
     * 2. Official MicroG-RE (MorpheApp/MicroG-RE & WSTxda/MicroG-RE)
     */
    private static final byte[][] TRUSTED_MICROG_CERT_SHA256 = new byte[][] {
        hexToBytes("d732e4055c97f8d7a43170a6dc737dc71b6f3e0410940e1b3706c6ade1ff3488"),
        hexToBytes("0b6c9515afb195fac59601696ba0a7907a0b217ccf720b43148427ccf64343e7"),
    };

    private static boolean resolved;
    private static Context microGContext;
    private static boolean handedOut;
    private static boolean failed;
    private static Context hostContext;

    private MapsMicroG() {}

    public static synchronized Context getMapsContext(Context context) {
        if (failed || context == null) return null;
        try {
            if (handedOut) {
                failed = true;
                ZaxorLog.w(Patch.GOOGLE_MAPS_VIA_MICROG, TAG,
                    "microG maps module failed to initialize, falling back to Google Play services for this session");
                return null;
            }
            if (!resolved) {
                resolved = true;
                microGContext = loadMicroG(context);
            }
            if (microGContext == null) return null;
            handedOut = true;
            Context app = context.getApplicationContext();
            hostContext = app != null ? app : context;
            ZaxorLog.i(Patch.GOOGLE_MAPS_VIA_MICROG, TAG, "Maps module loaded from microG");
            return microGContext;
        } catch (Throwable failure) {
            failed = true;
            ZaxorLog.w(Patch.GOOGLE_MAPS_VIA_MICROG, TAG, "microG maps redirect failed, using Google Play services", failure);
            return null;
        }
    }

    static synchronized Context hostContext() {
        return handedOut && !failed ? hostContext : null;
    }

    private static Context loadMicroG(Context context) {
        String unusable;
        try {
            PackageManager pm = context.getPackageManager();
            ApplicationInfo info = pm.getApplicationInfo(ZaloMicroGSupport.PACKAGE, 0);
            if (!info.enabled) {
                unusable = "is disabled";
            } else if (!isTrustedMicroGPackage(pm, ZaloMicroGSupport.PACKAGE)) {
                unusable = "failed signing certificate verification (untrusted signer)";
            } else {
                Context microG = context.createPackageContext(
                    ZaloMicroGSupport.PACKAGE,
                    Context.CONTEXT_INCLUDE_CODE | Context.CONTEXT_IGNORE_SECURITY);
                try {
                    microG.getClassLoader().loadClass(CREATOR);
                    return microG;
                } catch (ClassNotFoundException missing) {
                    unusable = "has no maps module (" + CREATOR + ")";
                }
            }
        } catch (PackageManager.NameNotFoundException missing) {
            unusable = "is not installed";
        }
        ZaxorLog.w(Patch.GOOGLE_MAPS_VIA_MICROG, TAG,
            "microG (" + ZaloMicroGSupport.PACKAGE + ") " + unusable + ", maps use Google Play services");
        return null;
    }

    @SuppressWarnings("deprecation")
    private static boolean isTrustedMicroGPackage(PackageManager pm, String packageName) {
        if (pm == null || packageName == null) return false;
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                for (byte[] pinned : TRUSTED_MICROG_CERT_SHA256) {
                    if (pm.hasSigningCertificate(packageName, pinned, PackageManager.CERT_INPUT_SHA256)) {
                        return true;
                    }
                }
                return false;
            }
            PackageInfo pi = pm.getPackageInfo(packageName, PackageManager.GET_SIGNATURES);
            if (pi == null || pi.signatures == null || pi.signatures.length != 1) {
                return false;
            }
            Signature sig = pi.signatures[0];
            if (sig == null) return false;
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(sig.toByteArray());
            return isTrustedCertDigest(digest);
        } catch (Throwable ignored) {
            return false;
        }
    }

    static boolean isTrustedCertDigest(byte[] sha256) {
        if (sha256 == null || sha256.length != 32) return false;
        for (byte[] pinned : TRUSTED_MICROG_CERT_SHA256) {
            if (MessageDigest.isEqual(sha256, pinned)) {
                return true;
            }
        }
        return false;
    }

    private static byte[] hexToBytes(String hex) {
        int len = hex.length();
        byte[] out = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            out[i / 2] = (byte) ((Character.digit(hex.charAt(i), 16) << 4)
                + Character.digit(hex.charAt(i + 1), 16));
        }
        return out;
    }
}
