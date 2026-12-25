// SPDX-FileCopyrightText: 2026 MadKarma <me@madkarma.top>
// SPDX-License-Identifier: AGPL-3.0-or-later
/*
 * Copyright (C) 2026 HaiGH-Space
 */
package top.madkarma.universal.signature;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.os.Build;
import android.os.Parcel;
import android.os.Parcelable;
import android.os.SystemClock;
import android.util.Base64;
import android.util.Log;

import org.lsposed.hiddenapibypass.HiddenApiBypass;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.RandomAccessFile;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.security.DigestOutputStream;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * Pure Java port of IdentityCrisis runtime entry points for Morphe.
 * Avoids kotlin.jvm.internal.Intrinsics / TypeIntrinsics which R8 may strip from host APKs.
 */
@SuppressWarnings("unused")
public final class IdentityCrisis {
    private static final String TAG = "IdentityCrisis";
    private static final String LIBRARY_NAME = "IdentityCrisis";
    private static final String EXTRACTION_DIRECTORY = "IdentityCrisis";
    private static final String ORIGINAL_APK_ASSET_PATH = "assets/IdentityCrisis/base.apk";
    private static final String SPLIT_ASSET_DIRECTORY = "assets/IdentityCrisis/splits";
    private static final String DELTA_SUFFIX = ".delta";

    private static final int DELTA_MAGIC = 0x49434431; // "ICD1"
    private static final int DELTA_LITERAL = 0;
    private static final int DELTA_ENTRY = 1;
    private static final int LOCAL_HEADER = 0x04034b50;
    private static final int CENTRAL_HEADER = 0x02014b50;
    private static final int END_OF_CENTRAL_DIRECTORY = 0x06054b50;
    private static final int LOCAL_HEADER_LENGTH = 30;
    private static final int CENTRAL_HEADER_LENGTH = 46;
    private static final int END_LENGTH = 22;
    private static final int COPY_BUFFER_SIZE = 1024 * 1024;

    private static volatile boolean diagnosticsEnabled = true;
    private static boolean libcImportHooksEnabled = true;
    private static boolean fileRedirectionInstalled = false;
    private static boolean libraryLoaded = false;
    private static Context fileAccessContext = null;

    private IdentityCrisis() {}

    public static synchronized void initializeNativeFileAccess(
            String packageName,
            String encodedCertificate,
            boolean diagnostics
    ) {
        diagnosticsEnabled = diagnostics || true;
        if (fileRedirectionInstalled) {
            Log.w(TAG, "initializeNativeFileAccess: already installed");
            return;
        }
        libcImportHooksEnabled = false;
        initializeEarly(packageName, encodedCertificate, true, diagnosticsEnabled);
    }

    public static synchronized void initializeEarly(
            String packageName,
            String encodedCertificate,
            boolean originalApkFileAccess,
            boolean diagnostics
    ) {
        diagnosticsEnabled = diagnostics;
        Log.i(TAG, "initializeEarly: " + packageName + ", apkAccess=" + originalApkFileAccess);

        if (encodedCertificate != null && !encodedCertificate.isEmpty()) {
            try {
                installPackageSignatures(packageName, encodedCertificate);
            } catch (Throwable t) {
                Log.e(TAG, "spoofSignature failed", t);
            }
        } else {
            Log.w(TAG, "initializeEarly: empty encodedCertificate, skipping PackageInfo spoof");
        }

        if (!originalApkFileAccess) return;

        try {
            exemptHiddenApis("Landroid/app/ActivityThread;");
            Class<?> activityThread = Class.forName("android.app.ActivityThread");
            Object thread = activityThread.getMethod("currentActivityThread").invoke(null);
            Context systemContext = (Context) activityThread.getMethod("getSystemContext").invoke(thread);
            Context pkgContext = systemContext.createPackageContext(packageName, Context.CONTEXT_IGNORE_SECURITY);
            installApkFileAccess(pkgContext, packageName);
        } catch (Throwable t) {
            Log.e(TAG, "Early APK file access failed", t);
        }
    }

    public static synchronized void redirectRawApkOpens(String libraryName) {
        installRawApkRedirect(libraryName, false);
    }

    public static synchronized void redirectRawApkOpensAfterFork(String libraryName) {
        installRawApkRedirect(libraryName, true);
    }

    private static void installRawApkRedirect(String libraryName, boolean afterFork) {
        if (!fileRedirectionInstalled) {
            Log.e(TAG, "installRawApkRedirect(" + libraryName + "): file redirection not installed!");
            return;
        }
        boolean ok = trapRawApkOpens(libraryName, !libcImportHooksEnabled, afterFork);
        if (!ok) {
            Log.e(TAG, "trapRawApkOpens failed for " + libraryName);
        } else {
            Log.i(TAG, "Raw APK redirect for " + libraryName + (afterFork ? " waits for fork" : " installed"));
        }
    }

    private static void installApkFileAccess(Context context, String packageName) {
        if (fileRedirectionInstalled) return;

        try {
            loadNativeLibrary(context, libcImportHooksEnabled);
        } catch (Throwable t) {
            Log.e(TAG, "Load libIdentityCrisis.so failed", t);
            return;
        }
        setNativeDiagnostics(diagnosticsEnabled);

        PackageInfo info;
        try {
            info = context.getPackageManager().getPackageInfo(packageName, 0);
        } catch (PackageManager.NameNotFoundException e) {
            Log.e(TAG, "Package not found: " + packageName, e);
            return;
        }
        ApplicationInfo app = info.applicationInfo;
        if (app == null) {
            Log.e(TAG, "ApplicationInfo is null");
            return;
        }

        List<String> installedPaths = new ArrayList<>();
        List<String> assetPaths = new ArrayList<>();
        installedPaths.add(app.sourceDir);
        assetPaths.add(ORIGINAL_APK_ASSET_PATH);

        String[] splitNames = info.splitNames;
        String[] splitPaths = app.splitSourceDirs;
        if (splitNames != null && splitPaths != null && splitNames.length == splitPaths.length) {
            for (int i = 0; i < splitNames.length; i++) {
                installedPaths.add(splitPaths[i]);
                assetPaths.add(SPLIT_ASSET_DIRECTORY + "/" + splitNames[i] + ".apk");
            }
        }

        List<String> replacements = new ArrayList<>();
        try (ZipFile zip = new ZipFile(app.sourceDir)) {
            File dir = deviceProtectedDirectory(context, EXTRACTION_DIRECTORY);
            for (int i = 0; i < assetPaths.size(); i++) {
                File out = extractOrRebuild(zip, assetPaths.get(i), installedPaths.get(i), dir);
                replacements.add(out.getAbsolutePath());
            }
        } catch (IOException e) {
            Log.e(TAG, "Failed preparing original APK files", e);
            return;
        }

        boolean ok = installApkPathRedirect(
                installedPaths.toArray(new String[0]),
                replacements.toArray(new String[0]),
                libcImportHooksEnabled
        );
        if (!ok) {
            Log.e(TAG, "installApkPathRedirect failed");
            return;
        }

        fileRedirectionInstalled = true;
        fileAccessContext = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        for (int i = 0; i < installedPaths.size(); i++) {
            Log.i(TAG, "Hooked " + installedPaths.get(i) + " -> " + replacements.get(i));
        }
    }

    private static File extractOrRebuild(ZipFile zip, String assetPath, String installedApk, File directory)
            throws IOException {
        ZipEntry deltaEntry = zip.getEntry(assetPath + DELTA_SUFFIX);
        if (deltaEntry != null) {
            return rebuildOriginalApk(zip, deltaEntry, assetPath, installedApk, directory);
        }
        ZipEntry fullEntry = zip.getEntry(assetPath);
        if (fullEntry != null) {
            File target = new File(directory, fullEntry.getCrc() + "-" + new File(assetPath).getName());
            return extractZipEntry(zip, fullEntry, target);
        }
        throw new IOException("Missing both " + assetPath + DELTA_SUFFIX + " and " + assetPath);
    }

    private static File rebuildOriginalApk(
            ZipFile zip,
            ZipEntry entry,
            String assetPath,
            String installedApk,
            File directory
    ) throws IOException {
        File replacement = new File(directory, entry.getCrc() + "-" + new File(assetPath).getName());
        try (DataInputStream delta = new DataInputStream(new BufferedInputStream(zip.getInputStream(entry), COPY_BUFFER_SIZE))) {
            if (delta.readInt() != DELTA_MAGIC) {
                throw new IOException(assetPath + DELTA_SUFFIX + " is not a valid ICD1 delta");
            }
            long length = delta.readLong();
            byte[] expected = new byte[32];
            delta.readFully(expected);

            if (replacement.isFile() && replacement.length() == length) {
                return replacement;
            }

            long started = SystemClock.elapsedRealtime();
            File temp = File.createTempFile("rebuild-", ".tmp", directory);
            try {
                MessageDigest digest = MessageDigest.getInstance("SHA-256");
                try (RandomAccessFile installed = new RandomAccessFile(installedApk, "r");
                     DigestOutputStream out = new DigestOutputStream(new FileOutputStream(temp), digest)) {
                    Map<String, EntryData> entries = readEntryData(installed);
                    while (true) {
                        int tag = delta.read();
                        if (tag == -1) break;
                        if (tag == DELTA_LITERAL) {
                            copyBytes(delta, delta.readLong(), out);
                        } else if (tag == DELTA_ENTRY) {
                            String name = delta.readUTF();
                            long size = delta.readLong();
                            int crc = delta.readInt();
                            EntryData data = entries.get(name);
                            if (data == null || data.size != size || data.crc != crc) {
                                throw new IOException(installedApk + " has no unchanged " + name);
                            }
                            installed.seek(data.offset);
                            copyBytes(installed, size, out);
                        } else {
                            throw new IOException("Corrupt delta tag: " + tag);
                        }
                    }
                }
                byte[] actual = digest.digest();
                if (temp.length() != length || !Arrays.equals(actual, expected)) {
                    throw new IOException("SHA-256 mismatch rebuilding " + assetPath);
                }
                if (!temp.renameTo(replacement)) {
                    throw new IOException("Cannot rename " + temp + " to " + replacement);
                }
                Log.i(TAG, "Rebuilt " + assetPath + " in " + (SystemClock.elapsedRealtime() - started) + " ms");
                return replacement;
            } catch (IOException e) {
                temp.delete();
                throw e;
            } catch (Exception e) {
                temp.delete();
                throw new IOException("Rebuild failed", e);
            }
        }
    }

    private static final class EntryData {
        final long offset;
        final long size;
        final int crc;

        EntryData(long offset, long size, int crc) {
            this.offset = offset;
            this.size = size;
            this.crc = crc;
        }
    }

    private static Map<String, EntryData> readEntryData(RandomAccessFile zip) throws IOException {
        int tailLength = (int) Math.min(zip.length(), 0xffffL + END_LENGTH);
        byte[] tail = new byte[tailLength];
        zip.seek(zip.length() - tailLength);
        zip.readFully(tail);
        ByteBuffer tailFields = ByteBuffer.wrap(tail).order(ByteOrder.LITTLE_ENDIAN);
        int end = -1;
        for (int i = tailLength - END_LENGTH; i >= 0; i--) {
            if (tailFields.getInt(i) == END_OF_CENTRAL_DIRECTORY) {
                end = i;
                break;
            }
        }
        if (end < 0) throw new IOException("No end of central directory");
        int count = tailFields.getShort(end + 10) & 0xffff;
        byte[] directory = new byte[tailFields.getInt(end + 12)];
        zip.seek(tailFields.getInt(end + 16) & 0xffffffffL);
        zip.readFully(directory);

        ByteBuffer fields = ByteBuffer.wrap(directory).order(ByteOrder.LITTLE_ENDIAN);
        Map<String, EntryData> result = new HashMap<>(count);
        byte[] local = new byte[LOCAL_HEADER_LENGTH];
        ByteBuffer localFields = ByteBuffer.wrap(local).order(ByteOrder.LITTLE_ENDIAN);
        int pos = 0;
        for (int i = 0; i < count; i++) {
            if (fields.getInt(pos) != CENTRAL_HEADER) {
                throw new IOException("Broken central directory");
            }
            int crc = fields.getInt(pos + 16);
            long compressedSize = fields.getInt(pos + 20) & 0xffffffffL;
            int nameLen = fields.getShort(pos + 28) & 0xffff;
            int extraLen = fields.getShort(pos + 30) & 0xffff;
            int commentLen = fields.getShort(pos + 32) & 0xffff;
            long localOffset = fields.getInt(pos + 42) & 0xffffffffL;
            String name = new String(directory, pos + CENTRAL_HEADER_LENGTH, nameLen, java.nio.charset.StandardCharsets.UTF_8);

            zip.seek(localOffset);
            zip.readFully(local);
            if (localFields.getInt(0) != LOCAL_HEADER) {
                throw new IOException("Broken local header for " + name);
            }
            int localNameLen = localFields.getShort(26) & 0xffff;
            int localExtraLen = localFields.getShort(28) & 0xffff;
            long dataOffset = localOffset + LOCAL_HEADER_LENGTH + localNameLen + localExtraLen;
            result.put(name, new EntryData(dataOffset, compressedSize, crc));
            pos += CENTRAL_HEADER_LENGTH + nameLen + extraLen + commentLen;
        }
        return result;
    }

    private static void copyBytes(InputStream in, long count, OutputStream out) throws IOException {
        byte[] buf = new byte[Math.min(COPY_BUFFER_SIZE, (int) Math.max(count, 1L))];
        long remaining = count;
        while (remaining > 0) {
            int read = in.read(buf, 0, (int) Math.min(buf.length, remaining));
            if (read < 0) throw new IOException("Unexpected EOF in delta");
            out.write(buf, 0, read);
            remaining -= read;
        }
    }

    private static void copyBytes(RandomAccessFile in, long count, OutputStream out) throws IOException {
        byte[] buf = new byte[Math.min(COPY_BUFFER_SIZE, (int) Math.max(count, 1L))];
        long remaining = count;
        while (remaining > 0) {
            int read = in.read(buf, 0, (int) Math.min(buf.length, remaining));
            if (read < 0) throw new IOException("Unexpected EOF in installed APK");
            out.write(buf, 0, read);
            remaining -= read;
        }
    }

    private static synchronized void loadNativeLibrary(Context context, boolean fromInstalled) {
        if (libraryLoaded) return;
        if (fromInstalled) {
            System.loadLibrary(LIBRARY_NAME);
        } else {
            String dirName = new File(context.getApplicationInfo().nativeLibraryDir).getName();
            String abi;
            if ("arm64".equals(dirName)) {
                abi = "arm64-v8a";
            } else if ("arm".equals(dirName)) {
                abi = "armeabi-v7a";
            } else {
                throw new IllegalStateException("Unsupported nativeLibraryDir: " + dirName);
            }
            try (ZipFile zip = new ZipFile(context.getApplicationInfo().sourceDir)) {
                String libName = "lib" + LIBRARY_NAME + ".so";
                ZipEntry entry = zip.getEntry("lib/" + abi + "/" + libName);
                if (entry == null) {
                    throw new IllegalStateException("Missing native library: lib/" + abi + "/" + libName);
                }
                File parent = new File(deviceProtectedDirectory(context, LIBRARY_NAME), "native-" + entry.getCrc());
                if (!parent.isDirectory() && !parent.mkdirs()) {
                    throw new IllegalStateException("Cannot create " + parent);
                }
                File extracted = extractZipEntry(zip, entry, new File(parent, libName));
                extracted.setReadOnly();
                System.load(extracted.getAbsolutePath());
            } catch (IOException e) {
                throw new IllegalStateException("Failed extracting native library", e);
            }
        }
        libraryLoaded = true;
    }

    private static File deviceProtectedDirectory(Context context, String name) {
        Context storage = Build.VERSION.SDK_INT >= Build.VERSION_CODES.N
                ? context.createDeviceProtectedStorageContext()
                : context;
        return storage.getDir(name, Context.MODE_PRIVATE);
    }

    private static File extractZipEntry(ZipFile zip, ZipEntry entry, File replacement) throws IOException {
        if (replacement.isFile() && replacement.length() == entry.getSize()) {
            return replacement;
        }
        File temp = File.createTempFile("extract-", ".tmp", replacement.getParentFile());
        try (InputStream in = zip.getInputStream(entry);
             OutputStream out = new FileOutputStream(temp)) {
            byte[] buf = new byte[102400];
            int n;
            while ((n = in.read(buf)) >= 0) {
                out.write(buf, 0, n);
            }
        } catch (IOException e) {
            temp.delete();
            throw e;
        }
        if (!temp.renameTo(replacement)) {
            temp.delete();
            throw new IOException("Cannot replace " + replacement);
        }
        return replacement;
    }

    private static void installPackageSignatures(final String packageName, String encodedCertificate) {
        final Signature fakeSignature = new Signature(Base64.decode(encodedCertificate, Base64.DEFAULT));
        final Parcelable.Creator<PackageInfo> original = PackageInfo.CREATOR;
        Parcelable.Creator<PackageInfo> wrapper = new Parcelable.Creator<PackageInfo>() {
            @Override
            public PackageInfo createFromParcel(Parcel source) {
                PackageInfo info = original.createFromParcel(source);
                if (info != null && packageName.equals(info.packageName)) {
                    spoofSigners(info, fakeSignature);
                }
                return info;
            }

            @Override
            public PackageInfo[] newArray(int size) {
                return original.newArray(size);
            }
        };

        try {
            replaceStaticField(findField(PackageInfo.class, "CREATOR"), wrapper);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        exemptHiddenApis("Landroid/os/Parcel;", "Landroid/content/pm", "Landroid/app");

        clearQuietly("package info cache", () -> {
            Object cache = findField(PackageManager.class, "sPackageInfoCache").get(null);
            if (cache != null) cache.getClass().getMethod("clear").invoke(cache);
        });
        clearQuietly("parcel creator cache", () -> {
            Object creators = findField(Parcel.class, "mCreators").get(null);
            if (creators instanceof Map) ((Map<?, ?>) creators).clear();
        });
        clearQuietly("parcel paired-creator cache", () -> {
            Object creators = findField(Parcel.class, "sPairedCreators").get(null);
            if (creators instanceof Map) ((Map<?, ?>) creators).clear();
        });
    }

    private static void spoofSigners(PackageInfo info, Signature fakeSignature) {
        try {
            Object legacy = findField(PackageInfo.class, "signatures").get(info);
            if (legacy instanceof Signature[]) {
                Signature[] arr = (Signature[]) legacy;
                if (arr.length > 0) arr[0] = fakeSignature;
            }
        } catch (Throwable ignored) {}

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && info.signingInfo != null) {
            Signature[] signers = info.signingInfo.getApkContentsSigners();
            if (signers != null && signers.length > 0) signers[0] = fakeSignature;
        }
    }

    private interface ThrowingRunnable {
        void run() throws Exception;
    }

    private static void clearQuietly(String what, ThrowingRunnable action) {
        try {
            action.run();
        } catch (Throwable t) {
            Log.w(TAG, "Clearing " + what + " failed", t);
        }
    }

    private static void replaceStaticField(Field field, Object value) throws Exception {
        try {
            field.set(null, value);
            return;
        } catch (IllegalAccessException ignored) {}

        exemptHiddenApis("Ljava/lang/reflect/Field;", "Lsun/misc/Unsafe;");
        long offset = findField(Field.class, "offset").getInt(field);
        Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
        Object unsafe = findField(unsafeClass, "theUnsafe").get(null);
        Method putObjectVolatile = unsafeClass.getMethod(
                "putObjectVolatile", Object.class, long.class, Object.class);
        putObjectVolatile.invoke(unsafe, field.getDeclaringClass(), offset, value);
    }

    private static Field findField(Class<?> start, String name) throws NoSuchFieldException {
        NoSuchFieldException first = null;
        Class<?> current = start;
        while (current != null && current != Object.class) {
            try {
                Field f = current.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException e) {
                if (first == null) first = e;
            }
            current = current.getSuperclass();
        }
        throw first != null ? first : new NoSuchFieldException(name);
    }

    private static boolean exemptHiddenApis(String... prefixes) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return true;
        return HiddenApiBypass.addHiddenApiExemptions(prefixes);
    }

    static native void setNativeDiagnostics(boolean enabled);

    static native boolean propagateApkRedirectToChildProcesses(String otherLibrary);

    static native boolean installApkPathRedirect(
            String[] installedPaths,
            String[] replacementPaths,
            boolean hookLibcImports
    );

    static native boolean trapRawApkOpens(
            String libraryName,
            boolean redirectContents,
            boolean installAfterFork
    );

    static native boolean preloadRawRedirectLibrary(String libraryPath);

    private static native boolean hookJavaFileImports();

    static native boolean prepareApkFilesOnLibraryLoad(
            String libraryName,
            boolean redirectContents,
            boolean patchLibc,
            boolean servedReadsOnly
    );
}
