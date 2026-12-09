/*
 * Copyright (C) 2026 Morphe
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Adapted from hxreborn/morphe-patches, extensions/shared/src/main/java/app/hxreborn/extension/shared/signature/SpoofSignature.java
 * Original implementation: https://github.com/MorpheApp/morphe-patches/commit/99d0f41e5ca1a043d8b512556b077acf35ba5db6
 * Also based on ApkSignatureKillerEx: https://github.com/L-JINBIN/ApkSignatureKillerEx
 */
package app.sjshb57.extension.shared.signature;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.os.Binder;
import android.os.Build;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.Parcelable;
import android.os.RemoteException;
import android.util.Base64;

import java.lang.reflect.Field;
import java.util.Map;

@SuppressWarnings("unused")
public final class SpoofSignature {
    private static boolean installed;

    private SpoofSignature() {}

    private static String certificate() {
        return "<certificate>";
    }

    @SuppressWarnings("deprecation")
    public static synchronized void install(Context context) {
        if (installed) return;
        String packageName = context.getPackageName();
        Signature signature = new Signature(Base64.decode(certificate(), Base64.DEFAULT));
        PackageManager packageManager = context.getPackageManager();
        try {
            spoofPackageInfoCreator(packageName, signature);
        } catch (ReflectiveOperationException | RuntimeException ex) {
            spoofPackageManagerBinder(packageManager, packageName, signature);
        }
        spoofCachedPackageInfo(packageManager, packageName, signature, PackageManager.GET_SIGNATURES);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            spoofCachedPackageInfo(packageManager, packageName, signature, PackageManager.GET_SIGNING_CERTIFICATES);
            spoofCachedPackageInfo(packageManager, packageName, signature,
                    PackageManager.GET_SIGNATURES | PackageManager.GET_SIGNING_CERTIFICATES);
        }
        installed = true;
    }

    private static void spoofPackageInfoCreator(String packageName, Signature signature)
            throws ReflectiveOperationException {
        Parcelable.Creator<PackageInfo> original = PackageInfo.CREATOR;
        Parcelable.Creator<PackageInfo> creator = new Parcelable.Creator<PackageInfo>() {
            @Override
            public PackageInfo createFromParcel(Parcel source) {
                PackageInfo info = original.createFromParcel(source);
                spoofSignatures(info, packageName, signature);
                return info;
            }

            @Override
            public PackageInfo[] newArray(int size) {
                return original.newArray(size);
            }
        };
        Field field = PackageInfo.class.getDeclaredField("CREATOR");
        field.setAccessible(true);
        field.set(null, creator);
    }

    private static void spoofCachedPackageInfo(PackageManager manager, String packageName,
            Signature signature, int flags) {
        try {
            spoofSignatures(manager.getPackageInfo(packageName, flags), packageName, signature);
        } catch (PackageManager.NameNotFoundException ex) {
            throw new IllegalStateException("Could not read the package info of " + packageName, ex);
        }
    }

    @SuppressWarnings("unchecked")
    @SuppressLint({"DiscouragedPrivateApi", "PrivateApi"})
    private static void spoofPackageManagerBinder(PackageManager manager, String packageName, Signature signature) {
        try {
            Class<?> activityThread = Class.forName("android.app.ActivityThread");
            IInterface original = (IInterface) activityThread.getDeclaredMethod("getPackageManager").invoke(null);
            PackageManagerBinder binder = new PackageManagerBinder(original.asBinder(), packageName, signature);
            Object proxy = Class.forName("android.content.pm.IPackageManager$Stub")
                    .getDeclaredMethod("asInterface", IBinder.class).invoke(null, binder);

            Field packageManagerField = activityThread.getDeclaredField("sPackageManager");
            packageManagerField.setAccessible(true);
            Field cacheField = Class.forName("android.os.ServiceManager").getDeclaredField("sCache");
            cacheField.setAccessible(true);
            Field binderField = manager.getClass().getDeclaredField("mPM");
            binderField.setAccessible(true);
            Map<String, IBinder> cache = (Map<String, IBinder>) cacheField.get(null);
            packageManagerField.set(null, proxy);
            cache.put("package", binder);
            binderField.set(manager, proxy);
            binder.learnPackageInfoTransactionCode(manager);
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException("Could not wrap the package manager binder", ex);
        }
    }

    @SuppressWarnings("deprecation")
    private static void spoofSignatures(PackageInfo info, String packageName, Signature signature) {
        if (info == null || !packageName.equals(info.packageName)) return;
        replaceFirst(info.signatures, signature);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && info.signingInfo != null) {
            replaceFirst(info.signingInfo.getApkContentsSigners(), signature);
        }
    }

    private static void replaceFirst(Signature[] signatures, Signature signature) {
        if (signatures != null && signatures.length > 0) signatures[0] = signature;
    }

    private static final class PackageManagerBinder extends Binder {
        private final IBinder original;
        private final String packageName;
        private final Signature signature;
        private volatile Thread learningThread;
        private volatile int packageInfoTransactionCode = -1;

        PackageManagerBinder(IBinder original, String packageName, Signature signature) {
            this.original = original;
            this.packageName = packageName;
            this.signature = signature;
        }

        void learnPackageInfoTransactionCode(PackageManager manager) {
            learningThread = Thread.currentThread();
            try {
                manager.getPackageInfo(packageName, PackageManager.GET_CONFIGURATIONS | PackageManager.GET_GIDS);
            } catch (PackageManager.NameNotFoundException ex) {
                throw new IllegalStateException("Could not read the package info of " + packageName, ex);
            } finally {
                learningThread = null;
            }
            if (packageInfoTransactionCode < 0) {
                throw new IllegalStateException("Could not learn the getPackageInfo transaction code");
            }
        }

        @Override
        protected boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws RemoteException {
            if (packageInfoTransactionCode < 0 && Thread.currentThread() == learningThread) {
                packageInfoTransactionCode = code;
            }
            boolean handled = original.transact(code, data, reply, flags);
            if (handled && reply != null && code == packageInfoTransactionCode) spoofReply(reply);
            return handled;
        }

        private void spoofReply(Parcel reply) {
            int originalPosition = reply.dataPosition();
            try {
                reply.setDataPosition(0);
                try {
                    reply.readException();
                } catch (RuntimeException ex) {
                    return;
                }
                int resultStart = reply.dataPosition();
                if (reply.readInt() == 0) return;
                PackageInfo info = PackageInfo.CREATOR.createFromParcel(reply);
                if (info == null || !packageName.equals(info.packageName)) return;
                spoofSignatures(info, packageName, signature);
                reply.setDataSize(resultStart);
                reply.setDataPosition(resultStart);
                reply.writeInt(1);
                info.writeToParcel(reply, Parcelable.PARCELABLE_WRITE_RETURN_VALUE);
            } finally {
                reply.setDataPosition(Math.min(originalPosition, reply.dataSize()));
            }
        }
    }
}
