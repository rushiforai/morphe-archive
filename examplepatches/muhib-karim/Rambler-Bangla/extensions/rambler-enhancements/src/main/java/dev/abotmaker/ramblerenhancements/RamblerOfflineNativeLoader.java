/*
 * Safe Android 14-17 native library loader for Offline Voice Engine (.so.gz assets -> read-only DCL).
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.os.Build;
import android.os.Process;
import android.os.UserManager;
import android.util.Log;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.RandomAccessFile;
import java.lang.reflect.Method;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Locale;
import java.util.zip.GZIPInputStream;

/**
 * Extracts and verifies bundled {@code .so.gz} native payloads ({@code libonnxruntime.so},
 * {@code libsherpa-onnx-jni.so}, {@code librambler_shobdo_ort.so}, {@code libhexspeech.so}) from
 * {@code assets/} into app-private read-only storage and loads them in strict dependency order.
 */
public final class RamblerOfflineNativeLoader {
    private static final String TAG = "RamblerOfflineNative";
    private static final String PAYLOAD_DIR = "rambler-offline-native";
    private static final String EXTRACT_LOCK_FILE = ".extract.lock";
    private static final String VERIFIED_STAMP_SUFFIX = ".verified";
    private static final int IO_BUFFER_BYTES = 32 * 1024;
    private static final Object EXTRACT_JVM_LOCK = new Object();
    private static volatile boolean loaded;
    private static volatile boolean hexSpeechLoaded;
    private static volatile String lastError = "";

    interface AssetStreamOpener {
        InputStream open() throws IOException;
    }

    private RamblerOfflineNativeLoader() {}

    public static boolean isLoaded() {
        return loaded;
    }

    public static boolean isHexSpeechLoaded() {
        return hexSpeechLoaded;
    }

    public static String getLastError() {
        return lastError;
    }

    public static boolean ensureLoadedIfInitialized() {
        if (loaded) return true;
        Context ctx = resolveAnyContext();
        return ctx != null && ensureLoaded(ctx);
    }

    public static boolean ensureHexSpeechLoadedIfInitialized() {
        if (hexSpeechLoaded) return true;
        Context ctx = resolveAnyContext();
        return ctx != null && ensureHexSpeechLoaded(ctx);
    }

    public static synchronized boolean ensureLoaded(Context context) {
        if (loaded) {
            if (!hexSpeechLoaded && context != null) {
                ensureHexSpeechLoaded(context);
            }
            return true;
        }
        Context ctx = context != null ? appContextOf(context) : resolveAnyContext();
        if (ctx == null) {
            lastError = "Application context unavailable";
            return false;
        }
        if (!isUserUnlockedSafely(ctx)) {
            lastError = "Device storage locked before user unlock";
            return false;
        }
        try {
            verifyArm64Abi();
            if (tryLoadFromSystemLibDir()) {
                loaded = true;
                if (!hexSpeechLoaded && hasAsset(ctx, RamblerOfflineNativeManifest.HEXSPEECH_ASSET)) {
                    ensureHexSpeechLoaded(ctx);
                }
                lastError = "";
                return true;
            }
            File ort = materializeLibrary(ctx,
                    RamblerOfflineNativeManifest.ORT_ASSET,
                    RamblerOfflineNativeManifest.ORT_LIB,
                    RamblerOfflineNativeManifest.ORT_SHA256);
            File sherpa = materializeLibrary(ctx,
                    RamblerOfflineNativeManifest.SHERPA_ASSET,
                    RamblerOfflineNativeManifest.SHERPA_LIB,
                    RamblerOfflineNativeManifest.SHERPA_SHA256);
            File bridge = materializeLibrary(ctx,
                    RamblerOfflineNativeManifest.BRIDGE_ASSET,
                    RamblerOfflineNativeManifest.BRIDGE_LIB,
                    RamblerOfflineNativeManifest.BRIDGE_SHA256);
            File hexspeech = materializeLibrary(ctx,
                    RamblerOfflineNativeManifest.HEXSPEECH_ASSET,
                    RamblerOfflineNativeManifest.HEXSPEECH_LIB,
                    RamblerOfflineNativeManifest.HEXSPEECH_SHA256);

            // Load in strict dependency order so DT_NEEDED("libonnxruntime.so") & explicit dlopen resolve cleanly
            System.load(ort.getAbsolutePath());
            System.load(sherpa.getAbsolutePath());
            System.load(bridge.getAbsolutePath());
            RamblerOrtBridge.bindOrtLibraryPath(ort.getAbsolutePath());
            System.load(hexspeech.getAbsolutePath());
            loaded = true;
            hexSpeechLoaded = true;
            lastError = "";
            return true;
        } catch (Throwable err) {
            lastError = err.getClass().getSimpleName() + ": " + String.valueOf(err.getMessage());
            Log.w(TAG, "Offline native runtime load deferred/failed: " + lastError);
            return false;
        }
    }

    public static synchronized boolean ensureHexSpeechLoaded(Context context) {
        if (hexSpeechLoaded) return true;
        Context ctx = context != null ? appContextOf(context) : resolveAnyContext();
        if (ctx == null) {
            lastError = "Application context unavailable";
            return false;
        }
        if (!isUserUnlockedSafely(ctx)) {
            lastError = "Device storage locked before user unlock";
            return false;
        }
        try {
            verifyArm64Abi();
            try {
                System.loadLibrary("hexspeech");
                hexSpeechLoaded = true;
                lastError = "";
                return true;
            } catch (UnsatisfiedLinkError ignored) {}

            try {
                System.loadLibrary("c++_shared");
            } catch (UnsatisfiedLinkError ignored) {}

            File hexspeech = materializeLibrary(ctx,
                    RamblerOfflineNativeManifest.HEXSPEECH_ASSET,
                    RamblerOfflineNativeManifest.HEXSPEECH_LIB,
                    RamblerOfflineNativeManifest.HEXSPEECH_SHA256);
            System.load(hexspeech.getAbsolutePath());
            hexSpeechLoaded = true;
            lastError = "";
            return true;
        } catch (Throwable err) {
            lastError = err.getClass().getSimpleName() + ": " + String.valueOf(err.getMessage());
            Log.w(TAG, "HexSpeech native runtime load deferred/failed: " + lastError);
            return false;
        }
    }

    public static boolean hasPackagedAssets(Context ctx) {
        if (ctx == null || !hasArm64AbiSupport()) return false;
        return hasAsset(ctx, RamblerOfflineNativeManifest.ORT_ASSET)
                && hasAsset(ctx, RamblerOfflineNativeManifest.SHERPA_ASSET)
                && hasAsset(ctx, RamblerOfflineNativeManifest.BRIDGE_ASSET)
                && hasAsset(ctx, RamblerOfflineNativeManifest.HEXSPEECH_ASSET);
    }

    private static boolean hasAsset(Context ctx, String assetPath) {
        try (InputStream in = ctx.getAssets().open(assetPath)) {
            return in != null;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean hasArm64AbiSupport() {
        return supportsArm64Abi(Build.SUPPORTED_ABIS);
    }

    static boolean supportsArm64Abi(String[] abis) {
        if (abis == null || abis.length == 0) {
            return true; // Some Robolectric/test envs leave SUPPORTED_ABIS sparse
        }
        for (String abi : abis) {
            if (RamblerOfflineNativeManifest.ABI.equals(abi)) {
                return true;
            }
        }
        return false;
    }

    static boolean isUserUnlockedSafely(Context ctx) {
        if (ctx == null) return false;
        try {
            UserManager um = ctx.getSystemService(UserManager.class);
            return um == null || um.isUserUnlocked();
        } catch (Throwable ignored) {
            return true;
        }
    }

    private static boolean tryLoadFromSystemLibDir() {
        try {
            System.loadLibrary("onnxruntime");
            System.loadLibrary("sherpa-onnx-jni");
            System.loadLibrary("rambler_shobdo_ort");
            RamblerOrtBridge.bindOrtLibraryPath("libonnxruntime.so");
            try {
                System.loadLibrary("hexspeech");
                hexSpeechLoaded = true;
            } catch (UnsatisfiedLinkError ignored) {}
            return true;
        } catch (UnsatisfiedLinkError ignored) {
            return false;
        }
    }

    private static void verifyArm64Abi() {
        if (!hasArm64AbiSupport()) {
            throw new UnsatisfiedLinkError("Offline voice native libraries require " + RamblerOfflineNativeManifest.ABI);
        }
    }

    private static File materializeLibrary(
            Context ctx, String assetPath, String libName, String expectedSha256) throws Exception {
        File abiDir = new File(ctx.getDir(PAYLOAD_DIR, Context.MODE_PRIVATE), RamblerOfflineNativeManifest.ABI);
        return materializeLibraryToDir(abiDir, () -> ctx.getAssets().open(assetPath), libName, expectedSha256);
    }

    static File materializeLibraryToDir(
            File abiDir, AssetStreamOpener opener, String libName, String expectedSha256) throws Exception {
        if (abiDir == null || opener == null || libName == null || libName.trim().isEmpty()) {
            throw new IOException("Invalid native library materialization arguments");
        }
        if (!abiDir.exists() && !abiDir.mkdirs()) {
            throw new IOException("Cannot create native payload directory: " + abiDir);
        }
        String expectedNorm = expectedSha256 == null ? "" : expectedSha256.trim().toLowerCase(Locale.US);
        synchronized (EXTRACT_JVM_LOCK) {
            File lockFile = new File(abiDir, EXTRACT_LOCK_FILE);
            try (RandomAccessFile raf = new RandomAccessFile(lockFile, "rw");
                 FileChannel ch = raf.getChannel();
                 FileLock ignored = ch.lock()) {
                File target = new File(abiDir, libName);
                File stampFile = new File(abiDir, libName + VERIFIED_STAMP_SUFFIX);

                if (target.isFile()) {
                    if (matchesVerifiedStamp(target, stampFile, expectedNorm)) {
                        return requireReadOnly(target);
                    }
                    if (!expectedNorm.isEmpty() && expectedNorm.equalsIgnoreCase(sha256File(target))) {
                        requireReadOnly(target);
                        writeVerifiedStamp(target, stampFile, expectedNorm);
                        return target;
                    }
                }

                deleteQuietly(stampFile);
                File tmp = new File(abiDir, libName + "." + Process.myPid() + "." + System.nanoTime() + ".tmp");
                deleteForReplacement(tmp, "stale temp native library");
                try (InputStream raw = opener.open();
                     GZIPInputStream gz = new GZIPInputStream(raw, IO_BUFFER_BYTES);
                     FileOutputStream out = new FileOutputStream(tmp, false)) {
                    // Android 14-17 Safer DCL: revoke write permission on opened FD/path while writing payload
                    requireReadOnly(tmp);
                    MessageDigest md = MessageDigest.getInstance("SHA-256");
                    byte[] buf = new byte[IO_BUFFER_BYTES];
                    int n;
                    while ((n = gz.read(buf)) != -1) {
                        if (n > 0) {
                            md.update(buf, 0, n);
                            out.write(buf, 0, n);
                        }
                    }
                    out.flush();
                    String actual = toHex(md.digest());
                    if (!expectedNorm.equalsIgnoreCase(actual)) {
                        throw new UnsatisfiedLinkError("SHA-256 mismatch for " + libName);
                    }
                } catch (Throwable err) {
                    deleteQuietly(tmp);
                    throw err;
                }
                deleteForReplacement(target, "stale native library");
                if (!tmp.renameTo(target)) {
                    deleteQuietly(tmp);
                    throw new IOException("Atomic rename failed for native library: " + target);
                }
                requireReadOnly(target);
                writeVerifiedStamp(target, stampFile, expectedNorm);
                return target;
            }
        }
    }

    static boolean matchesVerifiedStamp(File target, File stampFile, String expectedSha256) {
        if (target == null || !target.isFile() || target.length() <= 0L) return false;
        if (stampFile == null || !stampFile.isFile() || stampFile.length() <= 0L || stampFile.length() > 512L) {
            return false;
        }
        if (expectedSha256 == null || expectedSha256.isEmpty()) return false;
        try {
            String raw = readSmallUtf8(stampFile).trim();
            String[] parts = raw.split(":");
            if (parts.length != 3) return false;
            long recordedLen = Long.parseLong(parts[0]);
            long recordedMtime = Long.parseLong(parts[1]);
            String recordedSha = parts[2];
            return recordedLen == target.length()
                    && recordedMtime == target.lastModified()
                    && expectedSha256.equalsIgnoreCase(recordedSha);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void writeVerifiedStamp(File target, File stampFile, String sha256Hex) throws IOException {
        deleteQuietly(stampFile);
        String content = target.length() + ":" + target.lastModified() + ":" + sha256Hex + "\n";
        try (FileOutputStream out = new FileOutputStream(stampFile, false)) {
            out.write(content.getBytes(StandardCharsets.UTF_8));
            out.flush();
        }
    }

    private static String readSmallUtf8(File f) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        byte[] buf = new byte[256];
        try (InputStream in = new FileInputStream(f)) {
            int n;
            while ((n = in.read(buf)) != -1) {
                if (baos.size() + n > 1024) break;
                baos.write(buf, 0, n);
            }
        }
        return new String(baos.toByteArray(), StandardCharsets.UTF_8);
    }

    private static File requireReadOnly(File f) throws IOException {
        if (f.canWrite() && !f.setReadOnly()) {
            throw new IOException("Failed to mark native payload read-only: " + f);
        }
        if (f.canWrite()) {
            throw new IOException("Native payload remains writable: " + f);
        }
        return f;
    }

    private static void deleteForReplacement(File f, String description) throws IOException {
        if (!f.exists()) {
            return;
        }
        //noinspection ResultOfMethodCallIgnored
        f.setWritable(true);
        if (!f.delete()) {
            throw new IOException("Cannot replace " + description + ": " + f);
        }
    }

    private static void deleteQuietly(File f) {
        if (f != null && f.exists()) {
            //noinspection ResultOfMethodCallIgnored
            f.setWritable(true);
            //noinspection ResultOfMethodCallIgnored
            f.delete();
        }
    }

    private static String sha256File(File f) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] buf = new byte[IO_BUFFER_BYTES];
        try (InputStream in = new FileInputStream(f)) {
            int n;
            while ((n = in.read(buf)) != -1) {
                if (n > 0) md.update(buf, 0, n);
            }
        }
        return toHex(md.digest());
    }

    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            int v = b & 0xFF;
            if (v < 16) sb.append('0');
            sb.append(Integer.toHexString(v));
        }
        return sb.toString().toLowerCase(Locale.US);
    }

    private static Context resolveAnyContext() {
        Context ctx = RamblerFlagRuntime.resolveContext();
        if (ctx != null) return appContextOf(ctx);
        try {
            Class<?> at = Class.forName("android.app.ActivityThread");
            Method curApp = at.getDeclaredMethod("currentApplication");
            Object obj = curApp.invoke(null);
            if (obj instanceof Context c) return appContextOf(c);
        } catch (Throwable ignored) {}
        return null;
    }

    private static Context appContextOf(Context ctx) {
        Context app = ctx.getApplicationContext();
        return app != null ? app : ctx;
    }
}
