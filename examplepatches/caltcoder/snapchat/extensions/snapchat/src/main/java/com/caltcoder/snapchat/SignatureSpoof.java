package com.caltcoder.snapchat;

import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.os.Build;
import android.os.Parcel;
import android.os.Parcelable;
import android.util.Log;

import java.lang.reflect.Field;

/**
 * Replaces PackageInfo.CREATOR so that when native Argos or Snapchat security reads
 * package signatures via JNI or PackageManager, the original official Snapchat signature
 * is returned rather than the re-signed Morphe signature.
 */
public final class SignatureSpoof {
    private static final String TAG = "MorpheSignatureSpoof";

    // Official Snapchat release key signature
    private static final String OFFICIAL_SIGNATURE =
            "30820242308201aba00302010202044d5c317b300d06092a864886f70d010104050030223120"
                    + "301e06035504031317546f792053686f76656c20536f6674776172652c204c4c43301e17"
                    + "0d3131303231363230303133315a170d3338303730343230303133315a30223120301e06"
                    + "035504031317546f792053686f76656c20536f6674776172652c204c4c4330819f300d06"
                    + "092a864886f70d010101050003818d0030818902818100c5c3639e44ef55e4e69b0577da"
                    + "d6199a531ee9d6480503f4f6b1e5a519e59d43521665a507ce331b26284f64ce05a4155a"
                    + "1e5dbdc2d1b0d592b23a1ba2e118cdce01168fefc6c4c06f71d5334c44249a0f443b715a"
                    + "73e97ddda1413a9686dd4fa02ef1bb25c138f32cf8e819a861cfef53be764fb86dc5fb4e"
                    + "fcd2371cf1450203010001300d06092a864886f70d0101040500038181008d5162a86071"
                    + "1205307b22a2754668b813f8c85e49c71a36410497576554c2fc9304a4341b18361b7fcf"
                    + "f72535dd3b8a3e792c46f6608ddc64f28fbc1859942a781b4b9b4a1b0213320f269a25bd"
                    + "894ff95b9d3e8e19f96c21e64901f463375f14e414c11b11e2f7b4911d33c5a75662df94"
                    + "242c7304f5809ce81ef8d4ec";

    private SignatureSpoof() {}

    public static void init() {
        try {
            Field creatorField = PackageInfo.class.getField("CREATOR");
            creatorField.setAccessible(true);
            final Parcelable.Creator<PackageInfo> original =
                    (Parcelable.Creator<PackageInfo>) creatorField.get(null);

            Parcelable.Creator<PackageInfo> proxy = new Parcelable.Creator<PackageInfo>() {
                @Override
                public PackageInfo createFromParcel(Parcel source) {
                    PackageInfo info = original.createFromParcel(source);
                    spoofSignatures(info);
                    return info;
                }

                @Override
                public PackageInfo[] newArray(int size) {
                    return original.newArray(size);
                }
            };

            creatorField.set(null, proxy);
            Log.i(TAG, "PackageInfo.CREATOR signature spoof initialized successfully");
        } catch (Throwable t) {
            Log.e(TAG, "Failed to hook PackageInfo.CREATOR", t);
        }
    }

    public static void spoofSignatures(PackageInfo info) {
        if (info == null) return;
        Signature sig = new Signature(OFFICIAL_SIGNATURE);
        info.signatures = new Signature[]{sig};
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && info.signingInfo != null) {
            // Android P+ signingInfo support
            try {
                Field mSigningDetails = info.signingInfo.getClass().getDeclaredField("mSigningDetails");
                mSigningDetails.setAccessible(true);
                Object details = mSigningDetails.get(info.signingInfo);
                if (details != null) {
                    Field signatures = details.getClass().getDeclaredField("signatures");
                    signatures.setAccessible(true);
                    signatures.set(details, new Signature[]{sig});
                }
            } catch (Throwable ignored) {}
        }
    }
}
