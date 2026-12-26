/*
 * Portions derived from https://github.com/Nezumi-2711/morphe-patches @cf07fe6f (GPL-3.0)
 * Modified by https://github.com/k4z3x0r/kazexor-patches
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.backup;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.os.Build;
import android.system.Os;
import android.system.OsConstants;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.security.MessageDigest;
import java.util.concurrent.atomic.AtomicReference;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import dalvik.system.BaseDexClassLoader;

/**
 * KazeXor circuit-breaker bridge routing Zalo's Maps Dynamite container lookup
 * to a cryptographically verified MicroG-RE or Morphe GmsCore provider.
 */
public final class MapsMicroG {

    private static final String TAG = "MapsMicroG";
    private static final String MAPS_CREATOR_CLASS = "com.google.android.gms.maps.internal.CreatorImpl";
    private static final String[][] NATIVE_MAP_BACKENDS = new String[][] {
        { "com.mapbox.mapboxsdk.LibraryLoader", "mapbox-gl" },
        { "org.maplibre.android.LibraryLoader", "maplibre" },
    };
    private static final int ELF_HEADER_PROBE_BYTES = 4096;
    private static final int PT_LOAD = 1;
    private static final String[] CANDIDATE_PROVIDERS = {
        "app.revanced.android.gms",
        "app.morphe.android.gms",
    };

    /**
     * Pinned SHA-256 certificate digests for trusted GmsCore/MicroG-RE providers:
     * 1. Official ReVanced GmsCore
     * 2. Official MicroG-RE (MorpheApp / WSTxda)
     */
    private static final byte[][] PINNED_SIGNER_SHA256 = new byte[][] {
        decodeHex("d732e4055c97f8d7a43170a6dc737dc71b6f3e0410940e1b3706c6ade1ff3488"),
        decodeHex("0b6c9515afb195fac59601696ba0a7907a0b217ccf720b43148427ccf64343e7"),
    };

    enum BridgePhase {
        IDLE,
        BOUND,
        CIRCUIT_OPEN,
    }

    private static final class BridgeSnapshot {
        final BridgePhase phase;
        final Context providerCtx;
        final Context hostAppCtx;

        BridgeSnapshot(BridgePhase phase, Context providerCtx, Context hostAppCtx) {
            this.phase = phase;
            this.providerCtx = providerCtx;
            this.hostAppCtx = hostAppCtx;
        }
    }

    private static final AtomicReference<BridgeSnapshot> STATE =
        new AtomicReference<>(new BridgeSnapshot(BridgePhase.IDLE, null, null));
    private static final java.util.concurrent.atomic.AtomicBoolean GL_SHIELD_INSTALLED =
        new java.util.concurrent.atomic.AtomicBoolean(false);

    private MapsMicroG() { }

    /**
     * Detects MicroG VTM's known GLThread teardown race ({@code org.microg.gms.maps.vtm.BackendMap$2.run}
     * calling {@code Handler.post} on a null Handler after map surface destroy, Issue #156).
     */
    public static boolean isMicrogVtmTeardownNpe(String threadName, boolean isMainThread, Throwable failure) {
        if (isMainThread || failure == null) return false;
        if (threadName == null || !threadName.startsWith("GLThread")) return false;
        Throwable cur = failure;
        for (int depth = 0; cur != null && depth < 4; depth++) {
            if (cur instanceof NullPointerException) {
                String msg = cur.getMessage();
                if (msg != null && msg.contains("Handler.post")) {
                    StackTraceElement[] frames = cur.getStackTrace();
                    if (frames != null) {
                        for (StackTraceElement frame : frames) {
                            if (frame != null && frame.getClassName() != null
                                    && frame.getClassName().startsWith("org.microg.gms.maps.vtm.")) {
                                return true;
                            }
                        }
                    }
                }
            }
            cur = cur.getCause();
        }
        return false;
    }

    private static void ensureGlThreadNpeShieldInstalled() {
        if (!GL_SHIELD_INSTALLED.compareAndSet(false, true)) return;
        try {
            final Thread.UncaughtExceptionHandler previous = Thread.getDefaultUncaughtExceptionHandler();
            Thread.setDefaultUncaughtExceptionHandler((thread, failure) -> {
                String tName = thread != null ? thread.getName() : "unknown";
                boolean isMain = "main".equals(tName);
                try {
                    android.os.Looper mainLooper = android.os.Looper.getMainLooper();
                    if (mainLooper != null && thread != null) {
                        isMain = (thread == mainLooper.getThread());
                    }
                } catch (Throwable ignored) { }
                if (isMicrogVtmTeardownNpe(tName, isMain, failure)) {
                    ZaxorLog.w(Patch.GOOGLE_MAPS_VIA_MICROG, TAG,
                        "Contained MicroG VTM GLThread teardown NPE on " + tName);
                    return;
                }
                if (previous != null) {
                    previous.uncaughtException(thread, failure);
                }
            });
        } catch (Throwable ignored) { }
    }

    /** Baked by {@code zaloMicroGMapsLocationBridgePatch}: {@code "custom"} when user supplied a custom Maps API key. */
    public static String bakedMapsKeyMode() {
        return "stock";
    }

    /** True when the APK was patched with a user-provided {@code com.google.android.geo.API_KEY}. */
    public static boolean hasCustomApiKey() {
        return "custom".equals(bakedMapsKeyMode());
    }

    /** Pure-JVM routing helper: custom API key defaults to direct stock GMS unless MicroG is explicitly forced. */
    public static boolean shouldUseMicroGBridge(boolean prefEnabled, boolean hasCustomKey, boolean prefExplicitlySet) {
        if (hasCustomKey && !prefExplicitlySet) {
            return false;
        }
        return prefEnabled;
    }

    /** Human-readable provider status line for X0R Settings. */
    public static String providerStatusSummary(Context context, boolean vi) {
        boolean customKey = hasCustomApiKey();
        boolean microg = context != null && ZaxorPrefs.bool(context, ZaxorPrefs.GOOGLE_MAPS_VIA_MICROG, !customKey);
        if (customKey && !microg) {
            return vi
                ? "Đang dùng Google Maps API Key riêng (chạy trực tiếp không cần MicroG)"
                : "Using custom Google Maps API key (direct, no MicroG required)";
        }
        if (microg) {
            return vi
                ? "Đang bật cầu nối MicroG Dynamite Maps (chống crash 16KB page-size)"
                : "MicroG Dynamite Maps bridge active (16KB page-size crash guard)";
        }
        return vi
            ? "Đang dùng Google Maps mặc định của hệ thống"
            : "Using stock system Google Maps";
    }

    static BridgePhase currentPhase() {
        return STATE.get().phase;
    }

    static void resetForTesting() {
        STATE.set(new BridgeSnapshot(BridgePhase.IDLE, null, null));
    }

    public static synchronized Context getMapsContext(Context hostContext) {
        if (hostContext == null) return null;
        boolean customKey = hasCustomApiKey();
        boolean explicit = ZaxorPrefs.of(hostContext).contains(ZaxorPrefs.GOOGLE_MAPS_VIA_MICROG);
        boolean prefVal = ZaxorPrefs.bool(hostContext, ZaxorPrefs.GOOGLE_MAPS_VIA_MICROG, !customKey);
        if (!shouldUseMicroGBridge(prefVal, customKey, explicit)) {
            return null;
        }
        BridgeSnapshot current = STATE.get();
        if (current.phase == BridgePhase.CIRCUIT_OPEN) {
            return null;
        }
        if (current.phase == BridgePhase.BOUND) {
            // Re-entry means Maps Dynamite failed after receiving our provider context; trip breaker cleanly.
            STATE.set(new BridgeSnapshot(BridgePhase.CIRCUIT_OPEN, null, null));
            ZaxorLog.w(Patch.GOOGLE_MAPS_VIA_MICROG, TAG,
                "MicroG Maps creator failed initialization; circuit breaker opened to fall back to stock GMS");
            return null;
        }
        try {
            Context providerCtx = resolveVerifiedProviderContext(hostContext);
            if (providerCtx == null) {
                STATE.set(new BridgeSnapshot(BridgePhase.CIRCUIT_OPEN, null, null));
                return null;
            }
            Context appCtx = hostContext.getApplicationContext();
            Context resolvedHost = appCtx != null ? appCtx : hostContext;
            STATE.set(new BridgeSnapshot(BridgePhase.BOUND, providerCtx, resolvedHost));
            ensureGlThreadNpeShieldInstalled();
            ZaxorLog.i(Patch.GOOGLE_MAPS_VIA_MICROG, TAG,
                "Bound verified MicroG Maps module (" + providerCtx.getPackageName() + ")");
            return providerCtx;
        } catch (Throwable err) {
            STATE.set(new BridgeSnapshot(BridgePhase.CIRCUIT_OPEN, null, null));
            ZaxorLog.w(Patch.GOOGLE_MAPS_VIA_MICROG, TAG,
                "MicroG Maps bridge threw unexpectedly; circuit breaker opened", err);
            return null;
        }
    }

    static Context hostContext() {
        BridgeSnapshot snap = STATE.get();
        return snap.phase == BridgePhase.BOUND ? snap.hostAppCtx : null;
    }

    private static Context resolveVerifiedProviderContext(Context host) {
        PackageManager pm = host.getPackageManager();
        if (pm == null) return null;
        for (String pkg : CANDIDATE_PROVIDERS) {
            try {
                ApplicationInfo info = pm.getApplicationInfo(pkg, 0);
                if (!info.enabled) {
                    ZaxorLog.w(Patch.GOOGLE_MAPS_VIA_MICROG, TAG, "Provider " + pkg + " is disabled");
                    continue;
                }
                if (!verifyProviderSignature(pm, pkg)) {
                    ZaxorLog.w(Patch.GOOGLE_MAPS_VIA_MICROG, TAG, "Provider " + pkg + " rejected by SHA-256 cert pin");
                    continue;
                }
                Context remoteCtx = host.createPackageContext(
                    pkg,
                    Context.CONTEXT_INCLUDE_CODE | Context.CONTEXT_IGNORE_SECURITY
                );
                remoteCtx.getClassLoader().loadClass(MAPS_CREATOR_CLASS);
                if (!verifyNativeMapsBackendReady(host, remoteCtx, info, pkg)) {
                    continue;
                }
                return remoteCtx;
            } catch (PackageManager.NameNotFoundException ignored) {
                // Probe next configured provider
            } catch (ClassNotFoundException noMaps) {
                ZaxorLog.w(Patch.GOOGLE_MAPS_VIA_MICROG, TAG, "Provider " + pkg + " has no Maps module");
            } catch (Throwable err) {
                ZaxorLog.w(Patch.GOOGLE_MAPS_VIA_MICROG, TAG, "Provider " + pkg + " load fault", err);
            }
        }
        return null;
    }

    private static final String MAPBOX_STYLES_CLASS = "org.microg.gms.maps.mapbox.StylesKt";
    private static final String MAPBOX_STYLE_ASSET = "style-microg-normal-mapbox.json";
    private static final String[] MAP_CONTEXT_CLASSES = {
        "org.microg.gms.maps.mapbox.utils.MapContext",
        "org.microg.gms.maps.mapbox.MapContext",
        "org.microg.gms.maps.MapContext",
    };

    /**
     * Preflight-verifies that MicroG's Mapbox/MapLibre native library is both ELF-aligned for this
     * device's runtime memory page size (prevents 4KB-vs-16KB {@link UnsatisfiedLinkError} crashes
     * on Android 15/16/17 devices), actually loads inside {@code remoteCtx}'s classloader, and
     * exposes required Mapbox style assets (prevents {@code LiteGoogleMapImpl} main-thread
     * {@code FileNotFoundException: style-microg-normal-mapbox.json} crashes).
     */
    private static boolean verifyNativeMapsBackendReady(
            Context hostCtx,
            Context remoteCtx,
            ApplicationInfo info,
            String pkg
    ) {
        ClassLoader remoteLoader = remoteCtx.getClassLoader();
        if (remoteLoader == null) return false;

        long pageSize = resolveRuntimePageSize();
        for (String[] backend : NATIVE_MAP_BACKENDS) {
            String loaderClassName = backend[0];
            String libName = backend[1];
            Class<?> loaderCls;
            try {
                loaderCls = remoteLoader.loadClass(loaderClassName);
            } catch (ClassNotFoundException ignored) {
                continue;
            } catch (Throwable err) {
                ZaxorLog.w(Patch.GOOGLE_MAPS_VIA_MICROG, TAG,
                    "Provider " + pkg + " failed inspecting " + loaderClassName + "; falling back to stock GMS", err);
                return false;
            }

            if (pageSize > 4096L) {
                long minAlign = inspectProviderNativeLibAlignment(remoteLoader, info, libName);
                if (!isElfAlignmentCompatibleWithPageSize(minAlign, pageSize)) {
                    ZaxorLog.w(Patch.GOOGLE_MAPS_VIA_MICROG, TAG,
                        "Provider " + pkg + " skipped: lib" + libName + ".so has " + minAlign
                            + "B ELF PT_LOAD alignment on " + pageSize
                            + "B page-size device; falling back to stock GMS");
                    return false;
                }
            }

            try {
                Method loadMethod = loaderCls.getMethod("load");
                loadMethod.invoke(null);
                Field loadedField = loaderCls.getDeclaredField("loaded");
                loadedField.setAccessible(true);
                boolean loaded = loadedField.getBoolean(null);
                if (!loaded) {
                    ZaxorLog.w(Patch.GOOGLE_MAPS_VIA_MICROG, TAG,
                        "Provider " + pkg + " skipped: lib" + libName
                            + ".so failed to load in MicroG classloader (loaded=false); falling back to stock GMS");
                    return false;
                }
            } catch (Throwable err) {
                ZaxorLog.w(Patch.GOOGLE_MAPS_VIA_MICROG, TAG,
                    "Provider " + pkg + " skipped: lib" + libName
                        + ".so preflight threw; falling back to stock GMS", err);
                return false;
            }
        }
        return verifyMapboxStyleAssetsReady(hostCtx, remoteCtx, remoteLoader, pkg);
    }

    static boolean verifyMapboxStyleAssetsReady(
            Context hostCtx,
            Context remoteCtx,
            ClassLoader remoteLoader,
            String pkg
    ) {
        if (remoteLoader == null) return true;
        try {
            remoteLoader.loadClass(MAPBOX_STYLES_CLASS);
        } catch (ClassNotFoundException ignored) {
            return true;
        } catch (Throwable err) {
            ZaxorLog.w(Patch.GOOGLE_MAPS_VIA_MICROG, TAG,
                "Provider " + pkg + " failed inspecting " + MAPBOX_STYLES_CLASS + "; falling back to stock GMS", err);
            return false;
        }

        if (!canOpenAsset(remoteCtx, MAPBOX_STYLE_ASSET)) {
            ZaxorLog.w(Patch.GOOGLE_MAPS_VIA_MICROG, TAG,
                "Provider " + pkg + " skipped: missing " + MAPBOX_STYLE_ASSET
                    + " in provider assets; falling back to stock GMS");
            return false;
        }

        if (!hasMapContextAssetsOverride(remoteLoader) && !canOpenAsset(hostCtx, MAPBOX_STYLE_ASSET)
                && !canMapContextOpenAsset(remoteLoader, hostCtx, MAPBOX_STYLE_ASSET)) {
            ZaxorLog.w(Patch.GOOGLE_MAPS_VIA_MICROG, TAG,
                "Provider " + pkg + " skipped: MapContext does not override getAssets() for "
                    + MAPBOX_STYLE_ASSET + "; falling back to stock GMS");
            return false;
        }
        return true;
    }

    static boolean hasMapContextAssetsOverride(ClassLoader remoteLoader) {
        if (remoteLoader == null) return false;
        for (String clsName : MAP_CONTEXT_CLASSES) {
            try {
                Class<?> cls = remoteLoader.loadClass(clsName);
                cls.getDeclaredMethod("getAssets");
                return true;
            } catch (Throwable ignored) {
                // Probe next candidate MapContext class
            }
        }
        return false;
    }

    /** MicroG-RE's MapContext wraps its own package context, so it needs no getAssets() override. */
    private static boolean canMapContextOpenAsset(ClassLoader loader, Context hostCtx, String assetName) {
        if (hostCtx == null) return false;
        for (String clsName : MAP_CONTEXT_CLASSES) {
            try {
                java.lang.reflect.Constructor<?> ctor = loader.loadClass(clsName).getDeclaredConstructor(Context.class);
                ctor.setAccessible(true);
                Object mapContext = ctor.newInstance(hostCtx);
                if (mapContext instanceof Context && canOpenAsset((Context) mapContext, assetName)) return true;
            } catch (Throwable ignored) {
                // Probe next candidate MapContext class
            }
        }
        return false;
    }

    private static boolean canOpenAsset(Context ctx, String assetName) {
        if (ctx == null || assetName == null) return false;
        try {
            android.content.res.AssetManager assets = ctx.getAssets();
            if (assets == null) return false;
            try (InputStream in = assets.open(assetName)) {
                return in != null;
            }
        } catch (Throwable ignored) {
            return false;
        }
    }

    static long resolveRuntimePageSize() {
        try {
            long sz = Os.sysconf(OsConstants._SC_PAGESIZE);
            return sz > 0L ? sz : 4096L;
        } catch (Throwable ignored) {
            return 4096L;
        }
    }

    /**
     * Pure compatibility predicate (unit-tested): an unknown/unreadable alignment ({@code <= 0})
     * defers to active {@code LibraryLoader.load()} probing, while any verified ELF alignment
     * strictly below the device page size (e.g. 4096B on a 16384B Android 15-17 device) fails fast.
     */
    static boolean isElfAlignmentCompatibleWithPageSize(long minPtLoadAlign, long pageSize) {
        if (pageSize <= 4096L || minPtLoadAlign <= 0L) return true;
        return minPtLoadAlign >= pageSize;
    }

    /**
     * Pure ELF32/ELF64 parser returning the minimum {@code PT_LOAD} segment {@code p_align} in
     * bytes, or {@code -1} if the header is missing/malformed/unsupported.
     */
    static long parseMinElfLoadAlignment(byte[] header) {
        if (header == null || header.length < 64) return -1L;
        if (header[0] != 0x7F || header[1] != 'E' || header[2] != 'L' || header[3] != 'F') {
            return -1L;
        }
        int elfClass = header[4] & 0xFF;
        int endian = header[5] & 0xFF;
        if (endian != 1) return -1L; // Little-endian Android ABIs

        long phoff;
        int phentsize;
        int phnum;
        if (elfClass == 2) {
            // ELF64
            phoff = readU64LE(header, 32);
            phentsize = readU16LE(header, 54);
            phnum = readU16LE(header, 56);
            if (phentsize < 56 || phoff < 64 || phnum <= 0 || phnum > 64) return -1L;
        } else if (elfClass == 1) {
            // ELF32
            phoff = readU32LE(header, 28);
            phentsize = readU16LE(header, 42);
            phnum = readU16LE(header, 44);
            if (phentsize < 32 || phoff < 52 || phnum <= 0 || phnum > 64) return -1L;
        } else {
            return -1L;
        }

        long minAlign = Long.MAX_VALUE;
        for (int i = 0; i < phnum; i++) {
            long offLong = phoff + (long) i * phentsize;
            if (offLong < 0 || offLong + phentsize > header.length) break;
            int off = (int) offLong;
            long pType = readU32LE(header, off);
            if (pType != PT_LOAD) continue;
            long align = elfClass == 2 ? readU64LE(header, off + 48) : readU32LE(header, off + 28);
            if (align > 0L && align < minAlign) {
                minAlign = align;
            }
        }
        return minAlign == Long.MAX_VALUE ? -1L : minAlign;
    }

    private static long inspectProviderNativeLibAlignment(ClassLoader remoteLoader, ApplicationInfo info, String libName) {
        String soFileName = "lib" + libName + ".so";
        try {
            if (remoteLoader instanceof BaseDexClassLoader) {
                String resolved = ((BaseDexClassLoader) remoteLoader).findLibrary(libName);
                long align = readElfAlignmentFromLocation(resolved);
                if (align > 0L) return align;
            }
        } catch (Throwable ignored) { }

        if (info != null && info.nativeLibraryDir != null) {
            long align = readElfAlignmentFromFile(new File(info.nativeLibraryDir, soFileName));
            if (align > 0L) return align;
        }

        if (info != null) {
            String[] apks = collectProviderApks(info);
            String[] abis = Build.SUPPORTED_ABIS;
            if (abis != null) {
                for (String apk : apks) {
                    if (apk == null || apk.isEmpty()) continue;
                    for (String abi : abis) {
                        if (abi == null || abi.isEmpty()) continue;
                        long align = readElfAlignmentFromZip(apk, "lib/" + abi + "/" + soFileName);
                        if (align > 0L) return align;
                    }
                }
            }
        }
        return -1L;
    }

    private static String[] collectProviderApks(ApplicationInfo info) {
        int splitLen = info.splitSourceDirs != null ? info.splitSourceDirs.length : 0;
        String[] all = new String[1 + splitLen];
        all[0] = info.sourceDir;
        if (splitLen > 0) {
            System.arraycopy(info.splitSourceDirs, 0, all, 1, splitLen);
        }
        return all;
    }

    private static long readElfAlignmentFromLocation(String path) {
        if (path == null || path.isEmpty()) return -1L;
        int bang = path.indexOf("!/");
        if (bang > 0) {
            return readElfAlignmentFromZip(path.substring(0, bang), path.substring(bang + 2));
        }
        return readElfAlignmentFromFile(new File(path));
    }

    private static long readElfAlignmentFromFile(File file) {
        if (file == null || !file.isFile() || !file.canRead()) return -1L;
        try (InputStream in = new FileInputStream(file)) {
            return parseMinElfLoadAlignment(readPrefix(in, ELF_HEADER_PROBE_BYTES));
        } catch (Throwable ignored) {
            return -1L;
        }
    }

    private static long readElfAlignmentFromZip(String apkPath, String entryPath) {
        if (apkPath == null || entryPath == null) return -1L;
        try (ZipFile zip = new ZipFile(apkPath)) {
            ZipEntry entry = zip.getEntry(entryPath);
            if (entry == null) return -1L;
            try (InputStream in = zip.getInputStream(entry)) {
                return parseMinElfLoadAlignment(readPrefix(in, ELF_HEADER_PROBE_BYTES));
            }
        } catch (Throwable ignored) {
            return -1L;
        }
    }

    private static byte[] readPrefix(InputStream in, int maxBytes) throws java.io.IOException {
        byte[] buf = new byte[maxBytes];
        int total = 0;
        while (total < maxBytes) {
            int n = in.read(buf, total, maxBytes - total);
            if (n <= 0) break;
            total += n;
        }
        if (total == maxBytes) return buf;
        byte[] trimmed = new byte[total];
        System.arraycopy(buf, 0, trimmed, 0, total);
        return trimmed;
    }

    private static int readU16LE(byte[] b, int off) {
        return (b[off] & 0xFF) | ((b[off + 1] & 0xFF) << 8);
    }

    private static long readU32LE(byte[] b, int off) {
        return (b[off] & 0xFFL)
            | ((b[off + 1] & 0xFFL) << 8)
            | ((b[off + 2] & 0xFFL) << 16)
            | ((b[off + 3] & 0xFFL) << 24);
    }

    private static long readU64LE(byte[] b, int off) {
        return readU32LE(b, off) | (readU32LE(b, off + 4) << 32);
    }

    @SuppressWarnings("deprecation")
    private static boolean verifyProviderSignature(PackageManager pm, String pkg) {
        if (pm == null || pkg == null) return false;
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                for (byte[] pinned : PINNED_SIGNER_SHA256) {
                    if (pm.hasSigningCertificate(pkg, pinned, PackageManager.CERT_INPUT_SHA256)) {
                        return true;
                    }
                }
                return false;
            }
            PackageInfo pi = pm.getPackageInfo(pkg, PackageManager.GET_SIGNATURES);
            if (pi == null || pi.signatures == null || pi.signatures.length != 1 || pi.signatures[0] == null) {
                return false;
            }
            Signature sig = pi.signatures[0];
            byte[] sha256 = MessageDigest.getInstance("SHA-256").digest(sig.toByteArray());
            return isTrustedCertDigest(sha256);
        } catch (Throwable ignored) {
            return false;
        }
    }

    static boolean isTrustedCertDigest(byte[] sha256) {
        if (sha256 == null || sha256.length != 32) return false;
        for (byte[] pinned : PINNED_SIGNER_SHA256) {
            if (MessageDigest.isEqual(sha256, pinned)) {
                return true;
            }
        }
        return false;
    }

    private static byte[] decodeHex(String hex) {
        int n = hex.length();
        byte[] bytes = new byte[n / 2];
        for (int i = 0; i < n; i += 2) {
            bytes[i / 2] = (byte) ((Character.digit(hex.charAt(i), 16) << 4)
                | Character.digit(hex.charAt(i + 1), 16));
        }
        return bytes;
    }
}
