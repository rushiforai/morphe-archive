/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches-library
 *
 * See the included NOTICE file for §7(c) terms that apply to this code.
 */

// Modified for Heval's Morphe Patches (2026-10-12): the package name and certificate come from
// getters the patch rewrites (instead of placeholder static fields), the decoded Signature is
// created lazily, and spoofing never throws into the app.
// 2026-12-16: spoofPackageInfoCreator for apps whose native code reads the signature.
// 2026-12-23: it also corrects the PackageInfo Android cached before the hook (#287).

package app.template.extension.signature;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.os.Build;
import android.os.Parcel;
import android.os.Parcelable;
import android.util.Base64;
import android.util.Log;

import java.lang.reflect.Field;

/**
 * Every {@code PackageManager.getPackageInfo} call in the patched app is routed here. For the
 * app's own package the returned signatures are replaced with the original signing certificate,
 * so code that hashes its own signature (Firebase's X-Android-Cert header, Google API key
 * restrictions, tamper checks) sees the original app instead of the re-signed one.
 */
@SuppressWarnings("unused")
public final class SignatureSpoof {
    private static final String TAG = "MorpheSignatureSpoof";

    private static Signature spoofedSignature;

    private SignatureSpoof() {
    }

    /** Replaced by the patch with the original package name. */
    public static String getSpoofedPackageName() {
        return "PACKAGE_NAME_PLACEHOLDER";
    }

    /** Replaced by the patch with the original signing certificate (DER, base64). */
    public static String getSpoofedCertificate() {
        return "CERTIFICATE_PLACEHOLDER";
    }

    public static PackageInfo getPackageInfo(PackageManager pm, String packageName,
                                             PackageManager.PackageInfoFlags flags)
            throws PackageManager.NameNotFoundException {
        return spoofSignature(pm.getPackageInfo(packageName, flags));
    }

    public static PackageInfo getPackageInfo(PackageManager pm, String packageName, int flags)
            throws PackageManager.NameNotFoundException {
        return spoofSignature(pm.getPackageInfo(packageName, flags));
    }

    /** Also spoofs what native code and the framework read. Called first in the app's attachBaseContext. */
    public static void spoofPackageInfoCreator(Context context) {
        replaceCreator();
        spoofCachedPackageInfo(context);
    }

    private static void replaceCreator() {
        try {
            Field creatorField = PackageInfo.class.getField("CREATOR");
            creatorField.setAccessible(true);
            Parcelable.Creator<PackageInfo> original = PackageInfo.CREATOR;
            creatorField.set(null, new Parcelable.Creator<PackageInfo>() {
                @Override
                public PackageInfo createFromParcel(Parcel source) {
                    return spoofSignature(original.createFromParcel(source));
                }

                @Override
                public PackageInfo[] newArray(int size) {
                    return original.newArray(size);
                }
            });
        } catch (Throwable ex) {
            // Runs before the app starts: never let a restricted ROM or a missing class crash it.
            Log.w(TAG, "PackageInfo.CREATOR could not be replaced", ex);
        }
    }

    /**
     * Since Android 11 the process keeps each PackageInfo it was given and hands the same object out again without
     * reading a new one, so one read before the hook would keep the re-signed certificate. Asking for the app's own
     * info with each signature flag swaps the certificate inside that kept object.
     */
    @SuppressWarnings("deprecation")
    private static void spoofCachedPackageInfo(Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return;
        int[] signatureFlags = {
                PackageManager.GET_SIGNATURES,
                PackageManager.GET_SIGNING_CERTIFICATES,
                PackageManager.GET_SIGNATURES | PackageManager.GET_SIGNING_CERTIFICATES,
        };
        for (int flags : signatureFlags) {
            try {
                getPackageInfo(context.getPackageManager(), getSpoofedPackageName(), flags);
            } catch (Throwable ex) {
                Log.w(TAG, "The cached PackageInfo could not be corrected", ex);
            }
        }
    }

    private static synchronized Signature signature() {
        if (spoofedSignature == null) {
            spoofedSignature = new Signature(Base64.decode(getSpoofedCertificate(), Base64.DEFAULT));
        }
        return spoofedSignature;
    }

    @SuppressWarnings("deprecation")
    private static PackageInfo spoofSignature(PackageInfo info) {
        try {
            if (info == null || !getSpoofedPackageName().equals(info.packageName)) return info;

            if (info.signatures != null && info.signatures.length > 0) {
                info.signatures[0] = signature();
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && info.signingInfo != null) {
                Signature[] signers = info.signingInfo.getApkContentsSigners();
                if (signers != null && signers.length > 0) {
                    signers[0] = signature();
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "spoofSignature failed", t);
        }
        return info;
    }
}
