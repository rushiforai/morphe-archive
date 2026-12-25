/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.shared;

import android.content.pm.PackageInfo;
import android.content.pm.Signature;
import android.os.Build;
import android.util.Base64;
import android.util.Log;

/**
 * Makes an app see its original signing certificate instead of the one a patched APK is resigned with.
 *
 * {@link PackageManagerProxy} rewrites the certificate in every PackageInfo returned for the app's package, so
 * GET_SIGNATURES and GET_SIGNING_CERTIFICATES reads yield the original. It must run before the app reads its own
 * signature, which means at the very start of Application.attachBaseContext.
 */
public final class SignatureSpoof {
    private static final String TAG = "FakhSignature";

    private static boolean installed;

    private SignatureSpoof() {
    }

    /**
     * Installs the proxy once. Safe to call more than once and never throws into the caller.
     *
     * @param packageName the app's package; the proxy only rewrites PackageInfo for it.
     * @param certificate the original signing certificate, DER encoded as Base64.
     */
    public static synchronized void install(String packageName, String certificate) {
        if (installed) return;
        installed = true;
        try {
            Signature original = new Signature(Base64.decode(certificate, Base64.DEFAULT));

            // install() runs before the app first touches its PackageManager.
            Object proxy = PackageManagerProxy.install((method, result) -> {
                if ("getPackageInfo".equals(method)) patch(result, packageName, original);
            });
            if (proxy == null) return;
            Log.w(TAG, "signature spoof installed");
        } catch (Throwable t) {
            Log.w(TAG, "signature spoof failed", t);
        }
    }

    /** Rewrites the certificate of a PackageInfo for this package in place. */
    private static void patch(Object result, String packageName, Signature original) {
        if (!(result instanceof PackageInfo)) return;
        PackageInfo info = (PackageInfo) result;
        if (!packageName.equals(info.packageName)) return;
        if (info.signatures != null && info.signatures.length > 0) {
            info.signatures[0] = original;
        }
        if (Build.VERSION.SDK_INT >= 28 && info.signingInfo != null) {
            Signature[] signers = info.signingInfo.getApkContentsSigners();
            if (signers != null && signers.length > 0) {
                signers[0] = original;
            }
        }
    }
}
