package org.ungoogled.wyn;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/** Google Play Services client availability for the official MicroG-RE package. */
public final class WynMicrog {
    private static final String PACKAGE = "app.revanced.android.gms";
    private static final String SIGNER_SHA256 = "0b6c9515afb195fac59601696ba0a7907a0b217ccf720b43148427ccf64343e7";
    private static final int SUCCESS = 0;
    private static final int SERVICE_MISSING = 1;
    private static final int SERVICE_VERSION_UPDATE_REQUIRED = 2;
    private static final int SERVICE_DISABLED = 3;
    private static final int SERVICE_INVALID = 9;

    private WynMicrog() {}

    public static int availability(Context context, int requiredVersion) {
        PackageInfo provider;
        try {
            int flag = Build.VERSION.SDK_INT >= 28
                    ? PackageManager.GET_SIGNING_CERTIFICATES : PackageManager.GET_SIGNATURES;
            provider = context.getPackageManager().getPackageInfo(PACKAGE, flag);
        } catch (PackageManager.NameNotFoundException e) {
            return SERVICE_MISSING;
        }
        if (!isTrustedProvider(provider) || provider.applicationInfo == null) return SERVICE_INVALID;
        long version = Build.VERSION.SDK_INT >= 28 ? provider.getLongVersionCode() : provider.versionCode;
        if (version / 1000 < requiredVersion / 1000) return SERVICE_VERSION_UPDATE_REQUIRED;
        return provider.applicationInfo.enabled ? SUCCESS : SERVICE_DISABLED;
    }

    public static boolean isTrustedProvider(PackageInfo provider) {
        if (provider == null || !PACKAGE.equals(provider.packageName)) return false;
        Signature[] signatures = Build.VERSION.SDK_INT >= 28 && provider.signingInfo != null
                ? provider.signingInfo.getApkContentsSigners() : provider.signatures;
        if (signatures == null || signatures.length != 1) return false;
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(signatures[0].toByteArray());
            StringBuilder hex = new StringBuilder(digest.length * 2);
            for (byte value : digest) {
                hex.append(Character.forDigit((value >>> 4) & 15, 16));
                hex.append(Character.forDigit(value & 15, 16));
            }
            return SIGNER_SHA256.contentEquals(hex);
        } catch (NoSuchAlgorithmException e) {
            return false;
        }
    }

    public static Intent resolution(int status) {
        if (status == SERVICE_DISABLED) {
            return new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", PACKAGE, null));
        }
        if (status == SERVICE_MISSING || status == SERVICE_VERSION_UPDATE_REQUIRED) {
            return new Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/MorpheApp/MicroG-RE/releases"));
        }
        return null;
    }
}
