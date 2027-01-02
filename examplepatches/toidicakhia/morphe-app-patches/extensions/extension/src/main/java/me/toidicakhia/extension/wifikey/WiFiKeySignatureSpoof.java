/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.wifikey;

import android.content.Context;
import android.content.ContextWrapper;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.os.Parcel;
import android.util.Base64;
import android.util.Log;

import java.io.File;

/**
 * Restores the original signing-certificate view for WiFi Master's native
 * request crypto.
 *
 * <p>WiFi Master 5.6.11 packs its legacy request encryption ({@code
 * WkSecretKeyNativeNew.s10/s11/s12p/s13/s14/s15}) with an anti-repackage check:
 * the native method reads {@code PackageManager.getPackageInfo(pkg,
 * GET_SIGNATURES)} and the APK file at {@code Context.getPackageCodePath()}
 * and verifies the file's signing block and content digest against the original
 * WiFi Master certificate. On a re-signed build the native method returns
 * {@code null}, the hotspot key query fails with error -8 and WiFi Master
 * shows "Kết nối thất bại do lỗi mạng" / no Free to Connect hotspots.
 *
 * <p>The patch bundles a tiny shim APK carrying the original certificate and a
 * matching digest as a fake native library; install-time library extraction
 * places it in the system-owned {@code nativeLibraryDir}. The wrapped context
 * below makes the native check read that shim file and the original signature
 * while every other call passes through unchanged.
 */
public final class WiFiKeySignatureSpoof {
    private static final String TAG = "WiFiKeySigSpoof";
    private static final String WIFIMASTER_PACKAGE = "com.halo.wifikey.wifilocating";
    private static final String SHIM_APK_NAME = "libwifikey_signature_shim.so";
    private static final int GET_SIGNATURES = 64;

    private static final String ORIGINAL_CERT_BASE64 =
            "MIIBtTCCAR6gAwIBAgIEToMLLTANBgkqhkiG9w0BAQUFADAeMQ0wCwYDVQQKEwRzbmRhMQ0wCwYDVQQDEwRzbmRhMCAXDTExMDkyODExNTUyNVoYDzMwMTAwMTI5MTE1NTI1WjAeMQ0wCwYDVQQKEwRzbmRhMQ0wCwYDVQQDEwRzbmRhMIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQCamHp/Ir5cJr2KZwwQrBAe4GIErUb56DXjlogjisbSzezkdVggeYIfPkC4ye4+/l9F3ndsoIm011smD4AW/UtjLfyzrG1UhNFXyKG2OV9OY1wCQNEbmgFKKBSuAZgkYBXespJgGrY00jYM8U4VlEwmPxuMjQXol0Y0OgByu9InlQIDAQABMA0GCSqGSIb3DQEBBQUAA4GBAEzM1Q2pck8DtF+8wsn22nW9jKdXmZTtv6wsKJ7xs9/Yj0BBDcpMOjgWl3kOM/QWf4jgGnilZ5JnN+ikMZn/qO7XBrir+sSWddjPRqT5mTOYCVb369PmexfdDI1P52s4uLbikqIXhZjTAyFOXPBnZirnrW2pYszdtzXkNp+EfJdr";

    private static volatile Context wrappedBase;
    private static volatile Context wrappedContext;
    private static Signature[] originalSignatures;

    private WiFiKeySignatureSpoof() {}

    /** Wraps a Context for the native request-crypto entry points. */
    public static Context context(Context context) {
        if (context == null || context instanceof SpoofContext) {
            return context;
        }
        try {
            Context base = context.getApplicationContext();
            if (base == null) {
                base = context;
            }
            if (wrappedBase == base && wrappedContext != null) {
                return wrappedContext;
            }
            synchronized (WiFiKeySignatureSpoof.class) {
                if (wrappedBase != base || wrappedContext == null) {
                    wrappedContext = new SpoofContext(base);
                    wrappedBase = base;
                }
                return wrappedContext;
            }
        } catch (Throwable t) {
            Log.w(TAG, "Unable to wrap Context for native crypto", t);
            return context;
        }
    }

    static PackageInfo spoofPackageInfo(PackageInfo info, String packageName, int flags) {
        if (info == null || packageName == null || !WIFIMASTER_PACKAGE.equals(packageName)) {
            return info;
        }
        if ((flags & GET_SIGNATURES) == 0) {
            return info;
        }
        try {
            Signature[] current = info.signatures;
            if (current != null && current.length > 0) {
                // Android caches PackageInfo per process (API 30+), so mutating
                // the returned instance would also change what stock callers see.
                // Spoof a parcel copy and leave the original untouched.
                Parcel parcel = Parcel.obtain();
                try {
                    info.writeToParcel(parcel, 0);
                    parcel.setDataPosition(0);
                    PackageInfo spoofed = PackageInfo.CREATOR.createFromParcel(parcel);
                    spoofed.signatures = originalSignatures();
                    return spoofed;
                } finally {
                    parcel.recycle();
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "Unable to spoof PackageInfo signatures", t);
        }
        return info;
    }

    static String shimApkPath(Context base) {
        try {
            ApplicationInfo info = base.getApplicationInfo();
            if (info != null && info.nativeLibraryDir != null && !info.nativeLibraryDir.isEmpty()) {
                File shim = new File(info.nativeLibraryDir, SHIM_APK_NAME);
                if (shim.isFile()) {
                    return shim.getAbsolutePath();
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "Unable to resolve native-library shim path", t);
        }
        return base.getPackageCodePath();
    }

    private static synchronized Signature[] originalSignatures() {
        Signature[] signatures = originalSignatures;
        if (signatures == null) {
            byte[] der = Base64.decode(ORIGINAL_CERT_BASE64, Base64.DEFAULT);
            signatures = new Signature[]{ new Signature(der) };
            originalSignatures = signatures;
        }
        return signatures;
    }

    private static final class SpoofContext extends ContextWrapper {
        private PackageManager spoofPackageManager;

        SpoofContext(Context base) {
            super(base);
        }

        @Override
        public Context getApplicationContext() {
            return this;
        }

        @Override
        public PackageManager getPackageManager() {
            PackageManager manager = spoofPackageManager;
            if (manager == null) {
                manager = new WiFiKeySignaturePackageManager(super.getPackageManager());
                spoofPackageManager = manager;
            }
            return manager;
        }

        @Override
        public String getPackageCodePath() {
            return shimApkPath(getBaseContext());
        }
    }
}
