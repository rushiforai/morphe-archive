/*
 * Copyright © 2026 roveridev
 * SPDX-License-Identifier: GPL-3.0-only
 */
package me.toidicakhia.extension.shared.signature;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.content.pm.SigningInfo;
import android.os.Build;
import android.os.Parcel;
import android.os.Parcelable;
import android.util.Base64;
import android.util.Log;

import java.io.ByteArrayInputStream;
import java.security.PublicKey;
import java.security.cert.Certificate;
import java.security.cert.CertificateFactory;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectField;

/**
 * Makes the app see its original signing certificate instead of the one the patcher signed it with.
 *
 * <p>Every {@link PackageInfo} that reaches the app comes from the system server through a
 * {@link Parcel}, and is rebuilt by {@link PackageInfo#CREATOR}. Replacing that creator rewrites
 * the signatures of this package as they arrive, whatever asks for them: Java code, a library, or
 * native code calling {@link PackageManager} through JNI. Package infos that were fetched before
 * the creator was replaced, and kept in the framework's cache, are rewritten in place.
 */
@SuppressWarnings({"unused", "deprecation"})
public final class SignatureSpoof {

    private static final String TAG = "SignatureSpoof";

    private static String packageName;

    private static Signature original;

    private SignatureSpoof() {
    }

    /** Called by the patch at the start of the app's Application.attachBaseContext. */
    public static void install(Context base) {
        if (original != null) {
            return;
        }
        try {
            packageName = base.getPackageName();
            original = new Signature(Base64.decode(originalCertificate(), Base64.DEFAULT));

            replaceCreator();
            rewriteCached(base.getPackageManager());
            Log.i(TAG, "Installed. Self-check: " + selfCheck(base.getPackageManager()));
        } catch (Throwable ex) {
            Log.e(TAG, "Could not install the signature spoof", ex);
        }
    }

    /** Replaced by the patch: the original certificate, Base64 encoded (DER). */
    private static String originalCertificate() {
        throw new IllegalStateException("Not patched");
    }

    private static void replaceCreator() {
        Parcelable.Creator<PackageInfo> stock = PackageInfo.CREATOR;
        if (stock instanceof SpoofingCreator) {
            return;
        }
        ReflectField creator = Reflect.field(PackageInfo.class, "CREATOR");
        creator.setStatic(new SpoofingCreator(stock));
    }

    private static void rewriteCached(PackageManager packageManager) {
        int[] flagSets = Build.VERSION.SDK_INT >= Build.VERSION_CODES.P
                ? new int[]{
                        PackageManager.GET_SIGNATURES,
                        PackageManager.GET_SIGNING_CERTIFICATES,
                        PackageManager.GET_SIGNATURES | PackageManager.GET_SIGNING_CERTIFICATES,
                }
                : new int[]{PackageManager.GET_SIGNATURES};
        for (int flags : flagSets) {
            try {
                rewrite(packageManager.getPackageInfo(packageName, flags));
            } catch (PackageManager.NameNotFoundException ex) {
                Log.w(TAG, "Own package not found", ex);
            }
        }
    }

    private static String selfCheck(PackageManager packageManager) throws PackageManager.NameNotFoundException {
        PackageInfo legacy = packageManager.getPackageInfo(packageName, PackageManager.GET_SIGNATURES);
        String result = "signatures=" + matches(legacy.signatures);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            PackageInfo current = packageManager.getPackageInfo(packageName, PackageManager.GET_SIGNING_CERTIFICATES);
            SigningInfo signingInfo = current.signingInfo;
            result += ", signingInfo=" + (signingInfo != null && matches(signingInfo.getApkContentsSigners()));
        }
        return result;
    }

    private static boolean matches(Signature[] signatures) {
        return signatures != null && signatures.length > 0 && original.equals(signatures[0]);
    }

    static void rewrite(PackageInfo info) {
        if (info == null || !packageName.equals(info.packageName)) {
            return;
        }
        if (info.signatures != null) {
            Arrays.fill(info.signatures, original);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && info.signingInfo != null) {
            rewriteSigningInfo(info);
        }
    }

    /**
     * SigningInfo has no setter. Its signer arrays are returned by reference on the Android versions
     * this targets, so they are rewritten in place. Android 15 added a public constructor, used when
     * the in-place rewrite does not stick.
     */
    private static void rewriteSigningInfo(PackageInfo info) {
        SigningInfo signingInfo = info.signingInfo;
        Signature[] signers = signingInfo.getApkContentsSigners();
        if (signers != null) {
            Arrays.fill(signers, original);
        }
        if (signingInfo.hasPastSigningCertificates()) {
            Signature[] history = signingInfo.getSigningCertificateHistory();
            if (history != null && history.length > 0) {
                history[history.length - 1] = original;
            }
        }
        if (!matches(signingInfo.getApkContentsSigners()) && Build.VERSION.SDK_INT >= 35) {
            Collection<PublicKey> publicKeys = signingInfo.getPublicKeys();
            try {
                CertificateFactory factory = CertificateFactory.getInstance("X.509");
                Certificate cert = factory.generateCertificate(new ByteArrayInputStream(original.toByteArray()));
                PublicKey key = cert.getPublicKey();
                if (key != null) {
                    publicKeys = Collections.singleton(key);
                }
            } catch (Exception ex) {
                Log.w(TAG, "Could not extract original public key for SigningInfo", ex);
            }
            // Both signer collections get the original certificate, which also keeps this
            // independent of their order in the constructor.
            info.signingInfo = new SigningInfo(
                    signingInfo.getSchemeVersion(),
                    Collections.singletonList(original),
                    publicKeys,
                    Collections.singletonList(original)
            );
        }
    }

    private static final class SpoofingCreator implements Parcelable.Creator<PackageInfo> {

        private final Parcelable.Creator<PackageInfo> stock;

        SpoofingCreator(Parcelable.Creator<PackageInfo> stock) {
            this.stock = stock;
        }

        @Override
        public PackageInfo createFromParcel(Parcel source) {
            PackageInfo info = stock.createFromParcel(source);
            rewrite(info);
            return info;
        }

        @Override
        public PackageInfo[] newArray(int size) {
            return stock.newArray(size);
        }
    }
}
