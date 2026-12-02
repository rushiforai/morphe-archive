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

import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

/**
 * Makes an app see its original signing certificate instead of the one a patched APK is resigned with.
 *
 * The system IPackageManager held in ActivityThread is wrapped with a dynamic proxy that rewrites the certificate in
 * every PackageInfo returned for the app's package, so GET_SIGNATURES and GET_SIGNING_CERTIFICATES reads yield the
 * original. Pure reflection, no root, no native code. It must run before the app reads its own signature, which means
 * at the very start of Application.attachBaseContext.
 *
 * The approach (replacing ActivityThread.sPackageManager with a proxy) is the one used by
 * ApkSignatureKillerEx (https://github.com/L-JINBIN/ApkSignatureKillerEx), reimplemented here as a
 * Binder-interface proxy rather than its ART field edits, which do not hold on recent Android.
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

            Class<?> activityThread = Class.forName("android.app.ActivityThread");
            Field pmField = activityThread.getDeclaredField("sPackageManager");
            pmField.setAccessible(true);
            Object realPm = pmField.get(null);
            if (realPm == null) return;

            Class<?> ipmInterface = Class.forName("android.content.pm.IPackageManager");
            Object proxy = Proxy.newProxyInstance(
                ipmInterface.getClassLoader(),
                new Class<?>[]{ipmInterface},
                new PmHandler(realPm, packageName, original));
            pmField.set(null, proxy);

            // Any ApplicationPackageManager the app creates after this reads sPackageManager, so it picks up
            // the proxy; install() runs before the app first touches its PackageManager.
            Log.w(TAG, "signature spoof installed");
        } catch (Throwable t) {
            Log.w(TAG, "signature spoof failed", t);
        }
    }

    /** Forwards every IPackageManager call to the real one, rewriting getPackageInfo results. */
    private static final class PmHandler implements InvocationHandler {
        private final Object real;
        private final String packageName;
        private final Signature original;

        PmHandler(Object real, String packageName, Signature original) {
            this.real = real;
            this.packageName = packageName;
            this.original = original;
        }

        @Override
        public Object invoke(Object proxyObj, Method method, Object[] args) throws Throwable {
            Object result;
            try {
                result = method.invoke(real, args);
            } catch (java.lang.reflect.InvocationTargetException e) {
                throw e.getCause() != null ? e.getCause() : e;
            }
            if ("getPackageInfo".equals(method.getName())) {
                patch(result);
            }
            return result;
        }

        /** Rewrites the certificate of a PackageInfo for this package in place. */
        private void patch(Object result) {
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
}
