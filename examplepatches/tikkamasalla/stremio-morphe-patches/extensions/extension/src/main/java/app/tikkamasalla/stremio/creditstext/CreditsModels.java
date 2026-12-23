package app.tikkamasalla.stremio.creditstext;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * B. Model + runtime packaging: download-on-first-use into the app files dir.
 *
 * <p>Why not ship in the patch: no precedent exists in patches/src/main/kotlin/** for adding
 * assets or native libraries to the patched APK (resourcePatch edits XML such as the manifest
 * in ModSettingsPatch.kt / the service declaration in OneAheadManifestPatch.kt; bytecodePatch
 * edits dex via extendWith("extensions/extension.mpe")), and the extension ships as a dex-only
 * .mpe (see extensions/extension/build.gradle.kts: no assets, no jniLibs, compileOnly media3).
 * The ONNX Runtime Android library rides the same pinned download path: either a split install
 * or, like the models below, pinned files the loader verifies before use.
 *
 * <p>ABI: the Stremio app this patch targets ships ONLY 32-bit ARM native code
 * (split_config.armeabi_v7a.apk holds lib/armeabi-v7a only; the base APK holds no lib/ at
 * all), so its process is 32-bit and cannot load an arm64 library. Vimu instead ships both
 * ABIs (lib/arm64-v8a + lib/armeabi-v7a in vimu-p5.apk). The loader therefore chooses at run
 * time ({@link #processAbi}, android.os.Process.is64Bit / Build.SUPPORTED_32_BIT_ABIS):
 * armeabi-v7a on a 32-bit process, arm64-v8a on a 64-bit one. Both .so files come from the
 * onnxruntime-android AAR already in the gradle cache (1.22.0): the ORT core
 * libonnxruntime.so plus the JNI bridge libonnxruntime4j_jni.so the Java API needs (the AAR
 * ships both per ABI under jni/; x86/x86_64 are never used on these TVs and not pinned).
 * Sizes and sha256 below are PROVEN by shell (unzip the AAR, ls + sha256sum).
 * The Java API classes ARE compiled into the extension dex (implementation dep, AGP
 * mergeDexRelease dexes the runtime classpath): the built .mpe holds the ai.onnxruntime
 * class defs, not just the type references our code touches.
 *
 * <p>Model bytes are exactly the keyframe-probe assets (same training exports step 1 measured):
 * det.onnx = ch_PP-OCRv3_det, rec_ch.onnx = ch rec, rec_ko.onnx = korean PP-OCRv5 rec
 * (keyframe-probe REPORT.md + app-src Probe.java asset copy). Sizes and sha256 below are
 * PROVEN by shell (ls + sha256sum over keyframe-probe/app-src/app/src/main/assets/).
 * First use from the app files dir (creditstext/): 26,704,649 B (~25.5 MB) of models +
 * dicts, plus the process ABI's native pair (~18.3 MB arm64, ~13.3 MB 32-bit).
 */
public final class CreditsModels {
    private CreditsModels() {
    }

    public static final String DIR = "creditstext";
    public static final String DET_NAME = "det.onnx";
    public static final String REC_CH_NAME = "rec_ch.onnx";
    public static final String REC_KO_NAME = "rec_ko.onnx";
    public static final String REC_CH_INT8_NAME = "rec_ch_int8.onnx";

    /**
     * Static INT8 per-tensor Chinese recognizer, no longer used for recognition: it returns
     * blank on every time step, even for clean printed text. A copy already on a device is
     * still pinned and left in place; only the float rec below reads words.
     */
    public static final ModelFile REC_CH_INT8 = new ModelFile(REC_CH_INT8_NAME, 2858017L,
            "ba56cd293c51bc299464fe74288f965a18d0a2768ea6c9c3226ec77601a14054");

    /** Model files every complete set holds besides the Chinese-recognizer variant. */
    public static final String[] REQUIRED_NAMES = {DET_NAME, REC_KO_NAME, "ch_dict.txt",
            "ko_dict.txt"};

    /** Pinned table: name, bytes, sha256. A file that differs is re-downloaded, never used. */
    public static final ModelFile[] FILES = {
            new ModelFile(DET_NAME, 2432880L,
                    "3439588c030faea393a54515f51e983d8e155b19a2e8aba7891934c1cf0de526"),
            new ModelFile(REC_CH_NAME, 10690752L,
                    "897a3ededb38fee0dae2c1ccee38241f37df202c9509e3abca02e9217c5ee615"),
            new ModelFile(REC_KO_NAME, 13488748L,
                    "cd6e2ea50f6943ca7271eb8c56a877a5a90720b7047fe9c41a2e541a25773c9b"),
            new ModelFile("ch_dict.txt", 32873L,
                    "b22996db93ffedffa90abf62009659af14ae22df06a2da5a1ce0e6fb1117af86"),
            new ModelFile("ko_dict.txt", 59396L,
                    "2193f5dd0c62a4f268902b5d96dadfec3908d299afa9a6e5cad2c6a96c772828"),
    };

    public static class ModelFile {
        public final String name;
        public final long size;
        public final String sha256;

        ModelFile(String name, long size, String sha256) {
            this.name = name;
            this.size = size;
            this.sha256 = sha256;
        }
    }

    /** Native ORT libraries, one verified pair per process ABI (core + the JNI bridge). */
    public static final String NATIVE_DIR = "native";
    public static final String ABI_ARM64 = "arm64-v8a";
    public static final String ABI_ARM32 = "armeabi-v7a";
    public static final String LIB_ORT = "libonnxruntime.so";
    public static final String LIB_JNI = "libonnxruntime4j_jni.so";

    /** Pinned table: ABI, file, bytes, sha256 (from the 1.22.0 AAR jni/ entries). */
    public static final class NativeFile extends ModelFile {
        public final String abi;

        NativeFile(String abi, String name, long size, String sha256) {
            super(name, size, sha256);
            this.abi = abi;
        }

        /** Storage path under the files dir: native/&lt;abi&gt;/&lt;name&gt;. */
        public String path() {
            return NATIVE_DIR + "/" + abi + "/" + name;
        }
    }

    public static final NativeFile[] NATIVE_FILES = {
            new NativeFile(ABI_ARM64, LIB_ORT, 18214224L,
                    "999ecfdb5b5a13e4097487773b6d71ce8a075408a237daab072e8f5e817bd78e"),
            new NativeFile(ABI_ARM64, LIB_JNI, 100600L,
                    "5614bd018cca9031c4dbcfc2a3bece42fae52861a92ff09c4bd2491bd93ac758"),
            new NativeFile(ABI_ARM32, LIB_ORT, 13242336L,
                    "2ca20b18eecc56d066018b4c741dbeaeb2627187e1277b63682377ade6608b39"),
            new NativeFile(ABI_ARM32, LIB_JNI, 73676L,
                    "36be6827cac176340ff9d3bbd170699f6726ef4f7fb495c05598ef78da8951d1"),
    };

    /** Supplies the download URL per model name (debrid/CDN link lives only here, never logged). */
    public interface Urls {
        String urlFor(String name);
    }

    /**
     * Empty URL list by default: no host is decided (hosting is an owner decision). Models and
     * natives for now come from the app files dir subfolder (creditstext/), put there by the
     * coordinator with adb for the owner's own device; with these URLs every ensure() throws
     * "no url", the files stay missing, and the feature idles with one log line
     * {@code credits-text idle reason=models-missing}.
     */
    public static final Urls EMPTY_URLS = new Urls() {
        @Override
        public String urlFor(String name) {
            return null;
        }
    };

    /**
     * Pure ABI choice: a 64-bit process takes arm64-v8a, a 32-bit one the 32-bit ABI the OS
     * reports (armeabi-v7a when present, else the OS's first 32-bit ABI).
     */
    static String pickAbi(boolean is64Bit, String[] abis32) {
        if (is64Bit) {
            return ABI_ARM64;
        }
        if (abis32 != null) {
            for (String a : abis32) {
                if (ABI_ARM32.equals(a)) {
                    return ABI_ARM32;
                }
            }
            if (abis32.length > 0 && abis32[0] != null && !abis32[0].isEmpty()) {
                return abis32[0];
            }
        }
        return ABI_ARM32;
    }

    /** The process ABI at run time (android.os.Process.is64Bit / Build.SUPPORTED_32_BIT_ABIS). */
    static String processAbi() {
        try {
            if (android.os.Process.is64Bit()) {
                return ABI_ARM64;
            }
        } catch (Throwable ignored) {
            // PC tests have no Process: fall through to the 32-bit default.
        }
        try {
            return pickAbi(false, android.os.Build.SUPPORTED_32_BIT_ABIS);
        } catch (Throwable ignored) {
            return ABI_ARM32;
        }
    }

    /** The float Chinese-recognizer pin from the table (null when absent). */
    static ModelFile recFloatPin() {
        for (ModelFile f : FILES) {
            if (REC_CH_NAME.equals(f.name)) {
                return f;
            }
        }
        return null;
    }

    /**
     * True when every pinned file the reader cannot run without exists in dir with exact
     * size and sha256. The Chinese recognizer is optional: without it no words are read
     * from it, and detection and the layout rules run as before.
     */
    public static boolean ready(File dir) {
        return ready(dir, FILES);
    }

    static boolean ready(File dir, ModelFile[] files) {
        for (ModelFile f : files) {
            if (REC_CH_NAME.equals(f.name)) {
                continue;
            }
            if (!verified(new File(dir, f.name), f)) {
                return false;
            }
        }
        return true;
    }

    /** Downloads missing/mismatched files (whole-file GET, then verify; mismatch deletes). */
    public static void ensure(File dir, Urls urls) throws Exception {
        if (!dir.isDirectory() && !dir.mkdirs()) {
            throw new java.io.IOException("no dir " + dir);
        }
        for (ModelFile f : FILES) {
            File out = new File(dir, f.name);
            if (verified(out, f)) {
                continue;
            }
            if (out.isFile()) {
                out.delete();
            }
            String url = urls == null ? null : urls.urlFor(f.name);
            if (url == null || url.isEmpty()) {
                throw new java.io.IOException("no url for " + f.name);
            }
            fetch(url, out);
            if (!verified(out, f)) {
                out.delete();
                throw new java.io.IOException("checksum fail " + f.name);
            }
        }
    }

    static boolean verified(File f, ModelFile want) {
        try {
            if (!f.isFile() || f.length() != want.size) {
                return false;
            }
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] buf = new byte[64 * 1024];
            InputStream in = new FileInputStream(f);
            try {
                int n;
                while ((n = in.read(buf)) > 0) {
                    md.update(buf, 0, n);
                }
            } finally {
                in.close();
            }
            byte[] d = md.digest();
            StringBuilder sb = new StringBuilder();
            for (byte b : d) {
                sb.append(String.format(Locale.ROOT, "%02x", b & 0xFF));
            }
            return sb.toString().equals(want.sha256);
        } catch (Exception e) {
            return false;
        }
    }

    static void fetch(String url, File out) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setConnectTimeout(8000);
        c.setReadTimeout(30000);
        c.setRequestProperty("Accept-Encoding", "identity");
        if (c.getResponseCode() / 100 != 2) {
            c.disconnect();
            throw new java.io.IOException("HTTP " + c.getResponseCode());
        }
        InputStream in = c.getInputStream();
        OutputStream w = new java.io.FileOutputStream(out);
        try {
            byte[] buf = new byte[64 * 1024];
            int n;
            while ((n = in.read(buf)) > 0) {
                w.write(buf, 0, n);
            }
        } finally {
            try {
                w.close();
            } finally {
                in.close();
            }
            c.disconnect();
        }
    }

    /** True when the process ABI's native pair exists under dir with exact size and sha256. */
    public static boolean readyNative(File dir) {
        String abi = processAbi();
        for (NativeFile f : NATIVE_FILES) {
            if (!f.abi.equals(abi)) {
                continue;
            }
            if (!verified(new File(dir, f.path()), f)) {
                return false;
            }
        }
        return true;
    }

    /** Downloads the process ABI's missing/mismatched natives (whole-file GET, then verify). */
    public static void ensureNative(File dir, Urls urls) throws Exception {
        String abi = processAbi();
        for (NativeFile f : NATIVE_FILES) {
            if (!f.abi.equals(abi)) {
                continue;
            }
            File out = new File(dir, f.path());
            File parent = out.getParentFile();
            if (parent != null && !parent.isDirectory() && !parent.mkdirs()) {
                throw new java.io.IOException("no dir " + parent);
            }
            if (verified(out, f)) {
                continue;
            }
            if (out.isFile()) {
                out.delete();
            }
            String url = urls == null ? null : urls.urlFor(f.path());
            if (url == null || url.isEmpty()) {
                throw new java.io.IOException("no url for " + f.path());
            }
            fetch(url, out);
            if (!verified(out, f)) {
                out.delete();
                throw new java.io.IOException("checksum fail " + f.path());
            }
        }
    }

    /**
     * Points ORT 1.22.0 at the verified native dir for this process (native/&lt;abi&gt;/ under
     * dir) BEFORE the first ai.onnxruntime class is touched. Kept for direct callers;
     * the device path ({@link #loadNative}) no longer relies on it (see below).
     */
    public static void pinNativePath(File dir) {
        File nativeDir = new File(new File(dir, NATIVE_DIR), processAbi());
        System.setProperty("onnxruntime.native.path", nativeDir.getAbsolutePath());
    }

    /** Load / property / environment calls behind a seam so PC tests can record order. */
    public interface Loader {
        void load(String absolutePath) throws Exception;
        void forName(String className) throws Exception;
        void setProp(String key, String value) throws Exception;
        String getProp(String key) throws Exception;
        String getProp(String key, String def) throws Exception;
        void getEnv() throws Exception;
    }

    /** Real device calls: System.load, Class.forName, System properties, ORT init. */
    static final class SystemLoader implements Loader {
        public void load(String absolutePath) throws Exception {
            System.load(absolutePath);
        }
        public void forName(String className) throws Exception {
            Class.forName(className);
        }
        public void setProp(String key, String value) throws Exception {
            System.setProperty(key, value);
        }
        public String getProp(String key) throws Exception {
            return System.getProperty(key);
        }
        public String getProp(String key, String def) throws Exception {
            return System.getProperty(key, def);
        }
        public void getEnv() throws Exception {
            ai.onnxruntime.OrtEnvironment.getEnvironment();
        }
    }

    static Loader loader = new SystemLoader();
    static volatile boolean nativeLoaded;
    static volatile boolean nativeFailed;
    static volatile String lastNativeError = "";

    /** True after the verified pair was loaded and ORT init succeeded in this process. */
    public static boolean isNativeLoaded() {
        return nativeLoaded;
    }

    /** True after a native-load failure: the feature idles, no retry of System.load. */
    public static boolean isNativeFailed() {
        return nativeFailed;
    }

    /** Last native-load error for the fail line, or "" when none. */
    public static String lastNativeError() {
        return lastNativeError;
    }

    /** Test hook: replace the loader seam (restored by the test). */
    static void setLoaderForTest(Loader l) {
        loader = l == null ? new SystemLoader() : l;
    }

    /** Test hook: clear the process-lifetime loaded/failed flags. */
    static void resetNativeForTest() {
        nativeLoaded = false;
        nativeFailed = false;
        lastNativeError = "";
    }

    /**
     * Seam for the ORT 1.22.0 init steps that {@code OnnxRuntime.init()} would run after
     * its by-name {@code System.loadLibrary}. The real implementation uses reflection on
     * the private statics of {@code ai.onnxruntime.OnnxRuntime}.
     */
    public interface OrtInit {
        void reflect() throws Exception;
    }

    /** Device implementation of {@link OrtInit}: javap of OnnxRuntime.init() bytes 59-128. */
    static final class ReflectOrtInit implements OrtInit {
        public void reflect() throws Exception {
            Class<?> c = Class.forName("ai.onnxruntime.OnnxRuntime");
            synchronized (c) { // init() is static synchronized: same monitor
                if (getBool(c, "loaded")) {
                    return;
                }
                int api = 14;
                try {
                    java.lang.reflect.Field f = c.getDeclaredField("ORT_API_VERSION_14");
                    f.setAccessible(true);
                    api = f.getInt(null);
                } catch (Throwable ignored) {
                    // 1.22.0 passes the literal 14 to both initialisers.
                }
                long handle = ((Long) call(c, "initialiseAPIBase", new Class<?>[]{int.class},
                        Integer.valueOf(api))).longValue();
                if (handle == 0L) {
                    throw new IllegalStateException("initialiseAPIBase returned 0");
                }
                put(c, "ortApiHandle", Long.valueOf(handle));
                long training = ((Long) call(c, "initialiseTrainingAPIBase",
                        new Class<?>[]{long.class, int.class}, Long.valueOf(handle),
                        Integer.valueOf(api))).longValue();
                put(c, "ortTrainingApiHandle", Long.valueOf(training));
                put(c, "trainingEnabled", Boolean.valueOf(training != 0L));
                put(c, "providers", call(c, "initialiseProviders", new Class<?>[]{long.class},
                        Long.valueOf(handle)));
                put(c, "version", call(c, "initialiseVersion", new Class<?>[0]));
                put(c, "loaded", Boolean.TRUE);
            }
        }

        private static Object call(Class<?> c, String name, Class<?>[] types, Object... args)
                throws Exception {
            java.lang.reflect.Method m = c.getDeclaredMethod(name, types);
            m.setAccessible(true);
            try {
                return m.invoke(null, args);
            } catch (java.lang.reflect.InvocationTargetException e) {
                Throwable t = e.getCause() == null ? e : e.getCause();
                if (t instanceof Exception) {
                    throw (Exception) t;
                }
                if (t instanceof Error) {
                    throw (Error) t;
                }
                throw e;
            }
        }

        private static boolean getBool(Class<?> c, String name) throws Exception {
            java.lang.reflect.Field f = c.getDeclaredField(name);
            f.setAccessible(true);
            return f.getBoolean(null);
        }

        private static void put(Class<?> c, String name, Object v) throws Exception {
            java.lang.reflect.Field f = c.getDeclaredField(name);
            f.setAccessible(true);
            f.set(null, v);
        }
    }

    static OrtInit ortInit = new ReflectOrtInit();
    static volatile String lastNativeMode = "";

    /** Test hook: replace the ORT init seam (null restores the device implementation). */
    static void setOrtInitForTest(OrtInit i) {
        ortInit = i == null ? new ReflectOrtInit() : i;
    }

    /** Native mode that worked in this process: "reflect", "direct", or "" before a load. */
    public static String lastNativeMode() {
        return lastNativeMode;
    }

    private static void logNative(String message) {
        try {
            android.util.Log.i("credits-text", message);
        } catch (Throwable ignored) {
            // Logging only (PC tests have no android.util.Log).
        }
    }

    /**
     * Sequencing without any system-property write (Android ignores them): both files by
     * absolute path (core first) while the vendor is untouched, {@code OnnxRuntime} class
     * init, then mode "reflect" (run OnnxRuntime's own init steps by reflection, never
     * reaching its {@code System.loadLibrary("onnxruntime4j_jni")}, which cannot resolve
     * because the JNI file has no DT_SONAME and lives outside the app lib path); if that
     * throws, mode "direct" lets OrtEnvironment trigger the stock init (works only where
     * the by-name lookup resolves). Returns the mode that worked; throws when none did.
     */
    static String runNativeLoad(File ortSo, File jniSo, Loader l, OrtInit init) throws Exception {
        l.load(ortSo.getAbsolutePath());
        l.load(jniSo.getAbsolutePath());
        l.forName("ai.onnxruntime.OnnxRuntime");
        String mode = "reflect";
        Throwable reflectErr = null;
        try {
            init.reflect();
        } catch (Throwable t) {
            reflectErr = t;
            mode = "direct";
            logNative("native reflect-failed err=" + t.getClass().getSimpleName() + ": "
                    + t.getMessage());
        }
        try {
            l.getEnv();
        } catch (Throwable t) {
            if (reflectErr != null) {
                throw new java.io.IOException("reflect: " + reflectErr.getClass().getSimpleName()
                        + ": " + reflectErr.getMessage() + "; direct: " + t, t);
            }
            if (t instanceof Exception) {
                throw (Exception) t;
            }
            throw new java.io.IOException(t.toString(), t);
        }
        return mode;
    }

    /**
     * Verifies the process ABI's native pair by size and sha256, then loads both files
     * with {@code System.load(absolutePath)} (core first) BEFORE the first ORT call, and
     * runs the ORT init without {@code System.loadLibrary} ({@link #runNativeLoad}). Why:
     * on Android {@code OnnxRuntime.init()} always calls {@code load("onnxruntime4j_jni")}
     * (javap bytes 54-56), which is {@code System.loadLibrary} by name (bytes 0-10); the JNI
     * file has no DT_SONAME, so the by-name lookup cannot find the copy that was loaded by
     * path, and no system property can change that (the vendor write is ignored on
     * Android). Mode "reflect" performs init() bytes 59-128 itself and sets
     * {@code loaded}, so the stock init returns early. 32-bit works because the vendor is
     * untouched ({@code initOsArch} accepts {@code armv7l}, bytes 194-205).
     * Any failure sets the process-lifetime idle flag (no retry loop); callers log
     * {@code credits-text fail reason=native-load err=<class: msg>}; success logs
     * {@code credits-text native mode=<reflect|direct>}.
     */
    public static synchronized void loadNative(File dir) throws Exception {
        if (nativeLoaded) {
            return;
        }
        if (nativeFailed) {
            throw new java.io.IOException("native-load idle: " + lastNativeError);
        }
        String abi = processAbi();
        NativeFile wantOrt = null, wantJni = null;
        for (NativeFile f : NATIVE_FILES) {
            if (!f.abi.equals(abi)) {
                continue;
            }
            if (LIB_ORT.equals(f.name)) {
                wantOrt = f;
            } else if (LIB_JNI.equals(f.name)) {
                wantJni = f;
            }
        }
        if (wantOrt == null || wantJni == null) {
            nativeFailed = true;
            lastNativeError = "IOException: native pair incomplete for " + abi;
            throw new java.io.IOException("native-load " + lastNativeError);
        }
        File nativeDir = new File(new File(dir, NATIVE_DIR), abi);
        File ortSo = new File(nativeDir, LIB_ORT);
        File jniSo = new File(nativeDir, LIB_JNI);
        if (!verified(ortSo, wantOrt)) {
            nativeFailed = true;
            lastNativeError = "IOException: native missing " + wantOrt.path();
            throw new java.io.IOException("native-load " + lastNativeError);
        }
        if (!verified(jniSo, wantJni)) {
            nativeFailed = true;
            lastNativeError = "IOException: native missing " + wantJni.path();
            throw new java.io.IOException("native-load " + lastNativeError);
        }
        try {
            lastNativeMode = runNativeLoad(ortSo, jniSo, loader, ortInit);
            logNative("native mode=" + lastNativeMode);
        } catch (Throwable t) {
            nativeFailed = true;
            String msg = t.getMessage() == null ? "" : t.getMessage();
            lastNativeError = t.getClass().getSimpleName() + ": " + msg;
            if (t instanceof Exception) {
                throw new java.io.IOException("native-load " + lastNativeError, t);
            }
            throw new java.io.IOException("native-load " + lastNativeError);
        }
        nativeLoaded = true;
    }

    // ---- model source selection (internal files dir vs app-specific external dir) ----

    /**
     * The patched app is not debuggable, so nothing outside the app can write the internal
     * files dir, and no download host is configured. Source order: (1) the internal
     * {@code files/creditstext/} dir when complete and verified; else (2) the app-specific
     * external files dir ({@code Context.getExternalFilesDir(null)/creditstext/}, writable
     * with {@code adb push} and needing no storage permission). When (2) holds a complete,
     * size+sha256-verified set, it is copied into the internal folder once and re-verified,
     * then used: models and dictionaries could be read in place, but the native libraries
     * MUST load from internal storage (external storage is mounted noexec, System.load
     * fails there). A file present with a wrong size or sha256 is logged as bad and never
     * used. The same selection serves Stremio and Vimu: Vimu reaches this loader through
     * {@code net.gtvbox.videoplayer.IntroSkip -> CreditsTextDebug.maybeRun} and
     * {@code CreditsModels.DIR}, it has no loader of its own.
     */

    /** File-system seam so the selection logic is unit-provable without a device. */
    public interface Store {
        boolean exists(String rel);
        long size(String rel);
        /** Lower-hex sha256 of the file, or null when unreadable. */
        String sha256(String rel);
        byte[] read(String rel) throws Exception;
        void write(String rel, byte[] data) throws Exception;
    }

    /** Real file-system store rooted at a creditstext dir (internal or external). */
    public static final class DirStore implements Store {
        private final File root;

        public DirStore(File root) {
            this.root = root;
        }

        private File file(String rel) {
            return new File(root, rel.replace('/', File.separatorChar));
        }

        @Override
        public boolean exists(String rel) {
            try {
                return file(rel).isFile();
            } catch (Throwable ignored) {
                return false;
            }
        }

        @Override
        public long size(String rel) {
            try {
                return file(rel).length();
            } catch (Throwable ignored) {
                return -1L;
            }
        }

        @Override
        public String sha256(String rel) {
            try {
                MessageDigest md = MessageDigest.getInstance("SHA-256");
                byte[] buf = new byte[64 * 1024];
                InputStream in = new FileInputStream(file(rel));
                try {
                    int n;
                    while ((n = in.read(buf)) > 0) {
                        md.update(buf, 0, n);
                    }
                } finally {
                    in.close();
                }
                byte[] d = md.digest();
                StringBuilder sb = new StringBuilder();
                for (byte b : d) {
                    sb.append(String.format(Locale.ROOT, "%02x", b & 0xFF));
                }
                return sb.toString();
            } catch (Exception e) {
                return null;
            }
        }

        @Override
        public byte[] read(String rel) throws Exception {
            File f = file(rel);
            long len = f.length();
            if (len < 0 || len > 256 * 1024 * 1024) {
                throw new java.io.IOException("bad length " + rel);
            }
            byte[] out = new byte[(int) len];
            InputStream in = new FileInputStream(f);
            try {
                int at = 0;
                while (at < out.length) {
                    int n = in.read(out, at, out.length - at);
                    if (n <= 0) {
                        throw new java.io.IOException("short read " + rel);
                    }
                    at += n;
                }
            } finally {
                in.close();
            }
            return out;
        }

        @Override
        public void write(String rel, byte[] data) throws Exception {
            File f = file(rel);
            File parent = f.getParentFile();
            if (parent != null && !parent.isDirectory() && !parent.mkdirs()) {
                throw new java.io.IOException("no dir " + parent);
            }
            File tmp = new File(parent == null ? f.getParent() : parent.getAbsolutePath(),
                    f.getName() + ".part");
            OutputStream w = new java.io.FileOutputStream(tmp);
            try {
                w.write(data);
            } finally {
                w.close();
            }
            if (!tmp.renameTo(f)) {
                tmp.delete();
                throw new java.io.IOException("no rename " + rel);
            }
        }
    }

    /** One present-but-unusable file: logged, never used, never copied. */
    public static final class Bad {
        public final String name;
        /** "size" when the length differs, else "sha256". */
        public final String why;

        Bad(String name, String why) {
            this.name = name;
            this.why = why;
        }
    }

    /** Outcome of the source selection, carrying everything the log lines need. */
    public static final class Selection {
        /** "internal", "external-copied", or "missing". */
        public String src = "missing";
        /** Verified Chinese-recognizer file name actually used, or "". */
        public String rec = "";
        /** Why that recognizer is or is not there: "ok", "missing", or "pin". */
        public String recWhy = "missing";
        public int files;
        public long bytes;
        public final List<Bad> bad = new ArrayList<Bad>();
    }

    /**
     * "ok" when the file verifies, else "missing", "size", or "sha256".
     * Missing files are not bad; present-but-wrong files are (logged, never used).
     */
    static String diagnose(Store s, String rel, ModelFile want) {
        try {
            if (!s.exists(rel)) {
                return "missing";
            }
            if (s.size(rel) != want.size) {
                return "size";
            }
            String h;
            try {
                h = s.sha256(rel);
            } catch (Throwable ignored) {
                return "sha256";
            }
            return want.sha256.equals(h) ? "ok" : "sha256";
        } catch (Throwable ignored) {
            return "sha256";
        }
    }

    /** The float recognizer when the store's copy verifies, else null. */
    static ModelFile recChoice(Store s, ModelFile recFloat) {
        return "ok".equals(diagnose(s, recFloat.name, recFloat)) ? recFloat : null;
    }

    /** Why neither store supplies the float recognizer: a copy that fails its pin, or none. */
    static String recNoneWhy(Store internal, Store external, ModelFile recFloat) {
        for (Store s : new Store[]{internal, external}) {
            if (s == null) {
                continue;
            }
            String d = diagnose(s, recFloat.name, recFloat);
            if (!"missing".equals(d) && !"ok".equals(d)) {
                return "pin";
            }
        }
        return "missing";
    }

    /** Native pair rel paths for one ABI, in load order (core first). */
    static List<String> nativeRels(String abi, NativeFile[] natives) {
        List<String> out = new ArrayList<String>();
        for (NativeFile f : natives) {
            if (f.abi.equals(abi) && LIB_ORT.equals(f.name)) {
                out.add(f.path());
            }
        }
        for (NativeFile f : natives) {
            if (f.abi.equals(abi) && LIB_JNI.equals(f.name)) {
                out.add(f.path());
            }
        }
        return out;
    }

    static NativeFile nativeWant(String rel, NativeFile[] natives) {
        for (NativeFile f : natives) {
            if (f.path().equals(rel)) {
                return f;
            }
        }
        return null;
    }

    /**
     * Source selection with copy: (1) internal when complete and verified; else (2) copy
     * the verified external set into internal once, re-verify, and use it; else missing.
     * Natives are always re-verified after the copy and always loaded from internal. The
     * float recognizer is optional and is copied on its own, so one put in the external
     * folder later reaches a set that was already complete without it.
     */
    public static Selection selectCopy(Store internal, Store external, String abi,
            ModelFile[] required, ModelFile recFloat, ModelFile recInt8, NativeFile[] natives) {
        if (external != null) {
            copyVerified(internal, external, Collections.singletonList(recFloat.name), required,
                    recFloat, recInt8, natives);
        }
        Selection r = select(internal, external, abi, required, recFloat, recInt8, natives);
        r.recWhy = r.rec.isEmpty() ? recNoneWhy(internal, external, recFloat) : "ok";
        return r;
    }

    private static Selection select(Store internal, Store external, String abi,
            ModelFile[] required, ModelFile recFloat, ModelFile recInt8, NativeFile[] natives) {
        Selection r = new Selection();
        List<String> nativeRels = nativeRels(abi, natives);
        if (assessInto(internal, required, recFloat, recInt8, natives, nativeRels, r)) {
            r.src = "internal";
            return r;
        }
        Selection ext = new Selection();
        ext.bad.addAll(r.bad);
        if (external != null && assessInto(external, required, recFloat, recInt8, natives,
                nativeRels, ext)) {
            List<String> needed = new ArrayList<String>();
            for (ModelFile f : required) {
                needed.add(f.name);
            }
            needed.add(ext.rec);
            needed.addAll(nativeRels);
            copyVerified(internal, external, needed, required, recFloat, recInt8, natives);
            Selection fin = new Selection();
            fin.bad.addAll(r.bad);
            fin.bad.addAll(ext.bad);
            if (assessInto(internal, required, recFloat, recInt8, natives, nativeRels, fin)) {
                fin.src = "external-copied";
                return fin;
            }
        }
        ext.src = "missing";
        return ext;
    }

    /**
     * Fills the selection from one store: true when required files, one verified
     * recognizer variant (INT8 preferred), and the ABI native pair all verify.
     * Present-but-wrong files append to the selection's bad list either way.
     */
    static boolean assessInto(Store s, ModelFile[] required, ModelFile recFloat,
            ModelFile recInt8, NativeFile[] natives, List<String> nativeRels, Selection r) {
        r.files = 0;
        r.bytes = 0;
        r.rec = "";
        boolean ok = true;
        for (ModelFile f : required) {
            String d = diagnose(s, f.name, f);
            if ("ok".equals(d)) {
                r.files++;
                r.bytes += f.size;
            } else {
                ok = false;
                if (!"missing".equals(d)) {
                    r.bad.add(new Bad(f.name, d));
                }
            }
        }
        ModelFile rec = recChoice(s, recFloat);
        if (rec == null) {
            for (ModelFile cand : new ModelFile[]{recInt8, recFloat}) {
                String d = diagnose(s, cand.name, cand);
                if (!"missing".equals(d) && !"ok".equals(d)) {
                    r.bad.add(new Bad(cand.name, d));
                }
            }
        } else {
            r.rec = rec.name;
            r.files++;
            r.bytes += rec.size;
            String d = diagnose(s, recInt8.name, recInt8);
            if (!"missing".equals(d) && !"ok".equals(d)) {
                r.bad.add(new Bad(recInt8.name, d));
            }
        }
        for (String rel : nativeRels) {
            NativeFile want = nativeWant(rel, natives);
            String d = want == null ? "missing" : diagnose(s, rel, want);
            if ("ok".equals(d)) {
                r.files++;
                r.bytes += want.size;
            } else {
                ok = false;
                if (!"missing".equals(d)) {
                    r.bad.add(new Bad(rel, d));
                }
            }
        }
        return ok;
    }

    /** Copies verified files from the external store into internal (never a bad file). */
    static void copyVerified(Store internal, Store external, List<String> needed,
            ModelFile[] required, ModelFile recFloat, ModelFile recInt8, NativeFile[] natives) {
        for (String rel : needed) {
            ModelFile want = null;
            for (ModelFile f : required) {
                if (f.name.equals(rel)) {
                    want = f;
                }
            }
            if (want == null && recFloat.name.equals(rel)) {
                want = recFloat;
            }
            if (want == null && recInt8.name.equals(rel)) {
                want = recInt8;
            }
            if (want == null) {
                want = nativeWant(rel, natives);
            }
            if (want == null) {
                continue;
            }
            try {
                if ("ok".equals(diagnose(internal, rel, want))) {
                    continue;
                }
                if (streamVerifiedCopy(internal, external, rel, want)) {
                    continue;
                }
                if (!"ok".equals(diagnose(external, rel, want))) {
                    continue;
                }
                internal.write(rel, external.read(rel));
            } catch (Throwable ignored) {
                // Re-verification below decides; a failed copy just stays missing.
            }
        }
    }

    /**
     * Streaming DirStore-to-DirStore copy (64 KB buffer: no whole-file contiguous
     * Java allocation for the ~13.5 MB recognizer and native library on a 32-bit
     * heap). Single-pass size + SHA-256 check before rename; writes to a tmp file
     * and re-verifies it. Returns false when either store is not a DirStore (the
     * caller falls back to the diagnose + full-read path).
     */
    static boolean streamVerifiedCopy(Store internal, Store external, String rel,
            ModelFile want) {
        if (!(external instanceof DirStore) || !(internal instanceof DirStore)) {
            return false;
        }
        try {
            File src = ((DirStore) external).file(rel);
            File dst = ((DirStore) internal).file(rel);
            if (!src.isFile() || src.length() != want.size) {
                return false;
            }
            File parent = dst.getParentFile();
            if (parent != null && !parent.isDirectory() && !parent.mkdirs()) {
                return false;
            }
            File tmp = new File(dst.getPath() + ".tmp");
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            InputStream in = new FileInputStream(src);
            try {
                java.io.FileOutputStream out = new java.io.FileOutputStream(tmp);
                try {
                    byte[] buf = new byte[64 * 1024];
                    long total = 0;
                    int n;
                    while ((n = in.read(buf)) > 0) {
                        md.update(buf, 0, n);
                        out.write(buf, 0, n);
                        total += n;
                    }
                    out.getFD().sync();
                    if (total != want.size) {
                        try {
                            tmp.delete();
                        } catch (Throwable ignored) {
                        }
                        return false;
                    }
                } finally {
                    out.close();
                }
            } finally {
                in.close();
            }
            byte[] d = md.digest();
            StringBuilder sb = new StringBuilder();
            for (byte b : d) {
                sb.append(String.format(Locale.ROOT, "%02x", b & 0xFF));
            }
            if (!sb.toString().equalsIgnoreCase(want.sha256)) {
                try {
                    tmp.delete();
                } catch (Throwable ignored) {
                }
                return false;
            }
            if (dst.exists() && !dst.delete()) {
                try {
                    tmp.delete();
                } catch (Throwable ignored) {
                }
                return false;
            }
            if (!tmp.renameTo(dst)) {
                try {
                    tmp.delete();
                } catch (Throwable ignored) {
                }
                return false;
            }
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Device entry: real tables, process ABI, internal + app-specific external dirs. */
    public static Selection ensureModels(File internalDir, File externalDir) {
        ModelFile recFloat = null;
        for (ModelFile f : FILES) {
            if (REC_CH_NAME.equals(f.name)) {
                recFloat = f;
            }
        }
        List<ModelFile> req = new ArrayList<ModelFile>();
        for (String name : REQUIRED_NAMES) {
            for (ModelFile f : FILES) {
                if (f.name.equals(name)) {
                    req.add(f);
                }
            }
        }
        Store internal = new DirStore(internalDir);
        Store external = externalDir == null ? null : new DirStore(externalDir);
        return selectCopy(internal, external, processAbi(),
                req.toArray(new ModelFile[req.size()]), recFloat, REC_CH_INT8, NATIVE_FILES);
    }

    /** Exact coordinator-grep line for the path taken. */
    public static String srcLine(String src, int files, long bytes) {
        return "credits-text models src=" + src + " files=" + files + " bytes=" + bytes;
    }

    /** Exact line for a present-but-unusable file (never used). */
    public static String badLine(String name, String why) {
        return "credits-text models bad file=" + name + " why=" + why;
    }

    /** Which recognizer file the verified set uses. */
    public static String recLine(String rec) {
        return "credits-text models rec=" + rec;
    }

    /** One line per scan start: whether the Chinese recognizer runs, and why not. */
    public static String recChLine(String why) {
        return "credits-text rec-ch model=" + ("ok".equals(why) ? "float" : "none")
                + " why=" + why;
    }
}
