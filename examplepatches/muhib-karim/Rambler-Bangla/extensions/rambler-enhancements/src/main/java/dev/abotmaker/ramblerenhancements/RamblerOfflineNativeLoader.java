/*
 * Safe Android 14-17 native library loader for Offline Voice Engine (.so.gz assets -> read-only DCL).
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.os.*;
import android.os.Process;
import android.util.Log;
import java.io.*;
import java.nio.channels.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Locale;
import java.util.zip.GZIPInputStream;

/** Extracts and verifies bundled {@code .so.gz} payloads into read-only app-private storage. */
public final class RamblerOfflineNativeLoader {
    private static final String TAG = "RamblerOfflineNative", PAYLOAD_DIR = "rambler-offline-native",
            EXTRACT_LOCK_FILE = ".extract.lock", VERIFIED_STAMP_SUFFIX = ".verified";
    private static final int IO_BUFFER_BYTES = 32 * 1024;
    private static final Object EXTRACT_JVM_LOCK = new Object();
    private static volatile boolean loaded, hexSpeechLoaded, hexLlmLoaded, tinyAsrLoaded;
    private static volatile String lastError = "";

    interface AssetStreamOpener { InputStream open() throws IOException; }

    private RamblerOfflineNativeLoader() {}

    public static boolean isLoaded() { return loaded; }
    public static boolean isHexSpeechLoaded() { return hexSpeechLoaded; }
    public static boolean isHexLlmLoaded() { return hexLlmLoaded; }
    public static boolean isTinyAsrLoaded() { return tinyAsrLoaded; }
    public static String getLastError() { return lastError; }

    public static boolean ensureLoadedIfInitialized() { if (loaded) return true; Context c = resolveAnyContext(); return c != null && ensureLoaded(c); }
    public static boolean ensureHexSpeechLoadedIfInitialized() { if (hexSpeechLoaded) return true; Context c = resolveAnyContext(); return c != null && ensureHexSpeechLoaded(c); }

    public static synchronized boolean ensureLoaded(Context context) {
        if (loaded) { if (!hexSpeechLoaded && context != null) ensureHexSpeechLoaded(context); return true; }
        Context ctx = resolveReadyContext(context);
        if (ctx == null) return false;
        try {
            verifyArm64Abi();
            if (tryLoadFromSystemLibDir()) {
                loaded = true;
                if (!hexSpeechLoaded && hasAsset(ctx, RamblerOfflineNativeManifest.HEXSPEECH_ASSET)) ensureHexSpeechLoaded(ctx);
                lastError = ""; return true;
            }
            File ort = materializeLibrary(ctx, RamblerOfflineNativeManifest.ORT_ASSET, RamblerOfflineNativeManifest.ORT_LIB, RamblerOfflineNativeManifest.ORT_SHA256);
            File sherpa = materializeLibrary(ctx, RamblerOfflineNativeManifest.SHERPA_ASSET, RamblerOfflineNativeManifest.SHERPA_LIB, RamblerOfflineNativeManifest.SHERPA_SHA256);
            File bridge = materializeLibrary(ctx, RamblerOfflineNativeManifest.BRIDGE_ASSET, RamblerOfflineNativeManifest.BRIDGE_LIB, RamblerOfflineNativeManifest.BRIDGE_SHA256);
            File hexspeech = materializeLibrary(ctx, RamblerOfflineNativeManifest.HEXSPEECH_ASSET, RamblerOfflineNativeManifest.HEXSPEECH_LIB, RamblerOfflineNativeManifest.HEXSPEECH_SHA256);
            System.load(ort.getAbsolutePath()); System.load(sherpa.getAbsolutePath()); System.load(bridge.getAbsolutePath());
            RamblerOrtBridge.bindOrtLibraryPath(ort.getAbsolutePath());
            System.load(hexspeech.getAbsolutePath());
            loaded = hexSpeechLoaded = true; lastError = ""; return true;
        } catch (Throwable err) { return recordLoadFailure("Offline native runtime", err); }
    }

    public static synchronized boolean ensureHexSpeechLoaded(Context context) {
        if (hexSpeechLoaded) return true;
        Context ctx = resolveReadyContext(context);
        if (ctx == null) return false;
        try {
            verifyArm64Abi();
            try { System.loadLibrary("hexspeech"); hexSpeechLoaded = true; lastError = ""; return true; } catch (UnsatisfiedLinkError ignored) {}
            try { System.loadLibrary("c++_shared"); } catch (UnsatisfiedLinkError ignored) {}
            System.load(materializeLibrary(ctx, RamblerOfflineNativeManifest.HEXSPEECH_ASSET,
                    RamblerOfflineNativeManifest.HEXSPEECH_LIB, RamblerOfflineNativeManifest.HEXSPEECH_SHA256).getAbsolutePath());
            hexSpeechLoaded = true; lastError = ""; return true;
        } catch (Throwable err) { return recordLoadFailure("HexSpeech native runtime", err); }
    }

    public static boolean hasHexLlmAsset(Context ctx) {
        return ctx != null && hasArm64AbiSupport() && hasAsset(ctx, RamblerOfflineNativeManifest.HEXLLM_ASSET);
    }

    public static synchronized boolean ensureHexLlmLoaded(Context context) {
        if (hexLlmLoaded) return true;
        Context ctx = resolveReadyContext(context);
        if (ctx == null) return false;
        try {
            verifyArm64Abi();
            try { System.loadLibrary("hexllm"); hexLlmLoaded = true; lastError = ""; return true; } catch (UnsatisfiedLinkError ignored) {}
            try { System.loadLibrary("c++_shared"); } catch (UnsatisfiedLinkError ignored) {}
            System.load(materializeLibrary(ctx, RamblerOfflineNativeManifest.HEXLLM_ASSET,
                    RamblerOfflineNativeManifest.HEXLLM_LIB, RamblerOfflineNativeManifest.HEXLLM_SHA256).getAbsolutePath());
            hexLlmLoaded = true; lastError = ""; return true;
        } catch (Throwable err) { return recordLoadFailure("HexLLM native runtime", err); }
    }

    public static boolean hasTinyAsrAsset(Context ctx) {
        return ctx != null && hasArm64AbiSupport() && hasAsset(ctx, RamblerOfflineNativeManifest.TINYASR_ASSET);
    }

    public static synchronized boolean ensureTinyAsrLoaded(Context context) {
        if (tinyAsrLoaded) return true;
        Context ctx = resolveReadyContext(context);
        if (ctx == null) return false;
        try {
            verifyArm64Abi();
            try { System.loadLibrary("tinyasr_jni"); tinyAsrLoaded = true; lastError = ""; return true; } catch (UnsatisfiedLinkError ignored) {}
            try { System.loadLibrary("c++_shared"); } catch (UnsatisfiedLinkError ignored) {}
            System.load(materializeLibrary(ctx, RamblerOfflineNativeManifest.TINYASR_ASSET,
                    RamblerOfflineNativeManifest.TINYASR_LIB, RamblerOfflineNativeManifest.TINYASR_SHA256).getAbsolutePath());
            tinyAsrLoaded = true; lastError = ""; return true;
        } catch (Throwable err) { return recordLoadFailure("TinyASR native runtime", err); }
    }

    private static Context resolveReadyContext(Context context) {
        Context ctx = context != null ? appContextOf(context) : resolveAnyContext();
        if (ctx == null) { lastError = "Application context unavailable"; return null; }
        if (!isUserUnlockedSafely(ctx)) { lastError = "Device storage locked before user unlock"; return null; }
        return ctx;
    }

    private static boolean recordLoadFailure(String label, Throwable err) {
        lastError = err.getClass().getSimpleName() + ": " + err.getMessage();
        Log.w(TAG, label + " load deferred/failed: " + lastError, err);
        return false;
    }

    public static boolean hasPackagedAssets(Context ctx) {
        return ctx != null && hasArm64AbiSupport()
                && hasAsset(ctx, RamblerOfflineNativeManifest.ORT_ASSET) && hasAsset(ctx, RamblerOfflineNativeManifest.SHERPA_ASSET)
                && hasAsset(ctx, RamblerOfflineNativeManifest.BRIDGE_ASSET) && hasAsset(ctx, RamblerOfflineNativeManifest.HEXSPEECH_ASSET);
    }

    private static boolean hasAsset(Context ctx, String path) {
        try (InputStream in = ctx.getAssets().open(path)) { return in != null; } catch (Throwable ignored) { return false; }
    }

    public static boolean hasArm64AbiSupport() { return supportsArm64Abi(Build.SUPPORTED_ABIS); }
    static boolean supportsArm64Abi(String[] abis) {
        if (abis == null || abis.length == 0) return true;
        for (String abi : abis) if (RamblerOfflineNativeManifest.ABI.equals(abi)) return true;
        return false;
    }

    static boolean isUserUnlockedSafely(Context ctx) {
        if (ctx == null) return false;
        try { UserManager um = ctx.getSystemService(UserManager.class); return um == null || um.isUserUnlocked(); }
        catch (Throwable ignored) { return true; }
    }

    private static boolean tryLoadFromSystemLibDir() {
        try {
            System.loadLibrary("onnxruntime"); System.loadLibrary("sherpa-onnx-jni"); System.loadLibrary("rambler_shobdo_ort");
            RamblerOrtBridge.bindOrtLibraryPath("libonnxruntime.so");
            try { System.loadLibrary("hexspeech"); hexSpeechLoaded = true; } catch (UnsatisfiedLinkError ignored) {}
            return true;
        } catch (UnsatisfiedLinkError ignored) { return false; }
    }

    private static void verifyArm64Abi() {
        if (!hasArm64AbiSupport()) throw new UnsatisfiedLinkError("Offline voice native libraries require " + RamblerOfflineNativeManifest.ABI);
    }

    private static File materializeLibrary(Context ctx, String assetPath, String libName, String expectedSha256) throws Exception {
        return materializeLibraryToDir(new File(ctx.getDir(PAYLOAD_DIR, Context.MODE_PRIVATE), RamblerOfflineNativeManifest.ABI),
                () -> ctx.getAssets().open(assetPath), libName, expectedSha256);
    }

    static File materializeLibraryToDir(File abiDir, AssetStreamOpener opener, String libName, String expectedSha256) throws Exception {
        if (abiDir == null || opener == null || libName == null || libName.trim().isEmpty()) throw new IOException("Invalid native library materialization arguments");
        if (!abiDir.exists() && !abiDir.mkdirs()) throw new IOException("Cannot create native payload directory: " + abiDir);
        String expNorm = expectedSha256 == null ? "" : expectedSha256.trim().toLowerCase(Locale.US);
        synchronized (EXTRACT_JVM_LOCK) {
            try (RandomAccessFile raf = new RandomAccessFile(new File(abiDir, EXTRACT_LOCK_FILE), "rw");
                 FileChannel ch = raf.getChannel(); FileLock ignored = ch.lock()) {
                File target = new File(abiDir, libName), stampFile = new File(abiDir, libName + VERIFIED_STAMP_SUFFIX);
                if (target.isFile()) {
                    if (matchesVerifiedStamp(target, stampFile, expNorm)) return requireReadOnly(target);
                    if (!expNorm.isEmpty() && expNorm.equalsIgnoreCase(RamblerIo.sha256Hex(target))) {
                        requireReadOnly(target); writeVerifiedStamp(target, stampFile, expNorm); return target;
                    }
                }
                RamblerIo.deleteQuietly(stampFile);
                File tmp = new File(abiDir, libName + "." + Process.myPid() + "." + System.nanoTime() + ".tmp");
                deleteForReplacement(tmp, "stale temp native library");
                try (InputStream raw = opener.open(); GZIPInputStream gz = new GZIPInputStream(raw, IO_BUFFER_BYTES); FileOutputStream out = new FileOutputStream(tmp, false)) {
                    requireReadOnly(tmp);
                    MessageDigest md = RamblerIo.newSha256(); byte[] buf = new byte[IO_BUFFER_BYTES];
                    for (int n; (n = gz.read(buf)) != -1; ) if (n > 0) { md.update(buf, 0, n); out.write(buf, 0, n); }
                    out.flush();
                    if (!expNorm.equalsIgnoreCase(RamblerIo.toHex(md.digest()))) throw new UnsatisfiedLinkError("SHA-256 mismatch for " + libName);
                } catch (Throwable err) { RamblerIo.deleteQuietly(tmp); throw err; }
                deleteForReplacement(target, "stale native library");
                if (!tmp.renameTo(target)) { RamblerIo.deleteQuietly(tmp); throw new IOException("Atomic rename failed for native library: " + target); }
                requireReadOnly(target); writeVerifiedStamp(target, stampFile, expNorm); return target;
            }
        }
    }

    static boolean matchesVerifiedStamp(File target, File stampFile, String expectedSha256) {
        if (target == null || !target.isFile() || target.length() <= 0L || stampFile == null || !stampFile.isFile()
                || stampFile.length() <= 0L || stampFile.length() > 512L || expectedSha256 == null || expectedSha256.isEmpty()) return false;
        try {
            String raw = RamblerIo.readUtf8(stampFile, 1024);
            String[] p = raw == null ? new String[0] : raw.trim().split(":");
            return p.length == 3 && Long.parseLong(p[0]) == target.length() && Long.parseLong(p[1]) == target.lastModified() && expectedSha256.equalsIgnoreCase(p[2]);
        } catch (Throwable ignored) { return false; }
    }

    private static void writeVerifiedStamp(File target, File stampFile, String sha256Hex) throws IOException {
        RamblerIo.deleteQuietly(stampFile);
        try (FileOutputStream out = new FileOutputStream(stampFile, false)) {
            out.write((target.length() + ":" + target.lastModified() + ":" + sha256Hex + "\n").getBytes(StandardCharsets.UTF_8));
            out.flush();
        }
    }

    private static File requireReadOnly(File f) throws IOException {
        if (f.canWrite() && !f.setReadOnly()) throw new IOException("Failed to mark native payload read-only: " + f);
        if (f.canWrite()) throw new IOException("Native payload remains writable: " + f);
        return f;
    }

    private static void deleteForReplacement(File f, String desc) throws IOException {
        if (!f.exists()) return; f.setWritable(true);
        if (!f.delete()) throw new IOException("Cannot replace " + desc + ": " + f);
    }

    private static Context resolveAnyContext() {
        Context ctx = RamblerFlagRuntime.resolveContext(); if (ctx != null) return appContextOf(ctx);
        try { if (Class.forName("android.app.ActivityThread").getDeclaredMethod("currentApplication").invoke(null) instanceof Context c) return appContextOf(c); }
        catch (Throwable ignored) {}
        return null;
    }

    private static Context appContextOf(Context ctx) { Context a = ctx.getApplicationContext(); return a != null ? a : ctx; }
}
