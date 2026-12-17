/*
 * Shared streaming Base64+GZIP payload codec and low-level UTF-8/binary helpers
 * for Rambler Bangla's embedded offline NLP tables.
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package com.akshaykadam.pixelboard.extension.rambler;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.CharBuffer;
import java.nio.IntBuffer;
import java.nio.LongBuffer;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.zip.GZIPInputStream;

/**
 * Streams chunked Base64+GZIP payloads straight into {@link GZIPInputStream} without allocating
 * intermediate compressed {@code byte[]} buffers during cold start.
 */
public final class GboardRamblerPayloadCodec {
    private static final String[] EMPTY_CHUNKS = new String[0];
    private static final String ASSET_PREFIX = "rambler_ml/";
    private static final String CACHE_ROOT_DIR = "rambler_ml_cache";
    private static final int BINARY_ENDIAN_COOKIE = 0x01020304;
    private static final int CACHE_WRITE_BUF_BYTES = 65536;
    private static final long MAX_CACHE_FILE_BYTES = 128L * 1024L * 1024L;
    private static final byte[] ZERO_PAD = new byte[8];
    private static final byte[] B64_LUT = buildB64Lut();

    /** Optional test override for Direct-Boot CE cache directory in JVM/Robolectric tests. */
    static volatile File testCacheDirOverride;

    private static final boolean IS_ROBOLECTRIC = detectRobolectric();

    private static volatile Object cachedAppContext;
    private static volatile Object cachedAssetsContext;
    private static volatile Object cachedAssetManager;
    private static volatile String cachedAppVersionSig;

    private GboardRamblerPayloadCodec() {}

    private static boolean detectRobolectric() {
        try {
            Object fp = Class.forName("android.os.Build").getField("FINGERPRINT").get(null);
            return "robolectric".equals(fp);
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Cached reflection handles for Android Context, AssetManager, UserManager, and PackageInfo. */
    private static final class AndroidHandles {
        static final Method CURRENT_APPLICATION;
        static final Method CONTEXT_GET_ASSETS;
        static final Method ASSET_MANAGER_OPEN;
        static final Method CONTEXT_GET_SYSTEM_SERVICE;
        static final Method USER_MANAGER_IS_UNLOCKED;
        static final Method CONTEXT_IS_DEVICE_PROTECTED;
        static final Method CONTEXT_GET_NO_BACKUP_FILES_DIR;
        static final Method CONTEXT_GET_PACKAGE_MANAGER;
        static final Method CONTEXT_GET_PACKAGE_NAME;
        static final Method PM_GET_PACKAGE_INFO;
        static final Field PI_VERSION_CODE;
        static final Field PI_LAST_UPDATE_TIME;

        static {
            Method curApp = null, getAssets = null, amOpen = null;
            Method getSysSvc = null, umUnlocked = null, isDe = null, getNoBackup = null;
            Method getPm = null, getPkgName = null, pmGetPkgInfo = null;
            Field verCode = null, lastUpd = null;
            try {
                Class<?> atClass = Class.forName("android.app.ActivityThread");
                curApp = atClass.getMethod("currentApplication");
                Class<?> ctxClass = Class.forName("android.content.Context");
                getAssets = ctxClass.getMethod("getAssets");
                Class<?> amClass = Class.forName("android.content.res.AssetManager");
                amOpen = amClass.getMethod("open", String.class);
                getSysSvc = ctxClass.getMethod("getSystemService", String.class);
                isDe = ctxClass.getMethod("isDeviceProtectedStorage");
                getNoBackup = ctxClass.getMethod("getNoBackupFilesDir");
                getPm = ctxClass.getMethod("getPackageManager");
                getPkgName = ctxClass.getMethod("getPackageName");
                Class<?> umClass = Class.forName("android.os.UserManager");
                umUnlocked = umClass.getMethod("isUserUnlocked");
                Class<?> pmClass = Class.forName("android.content.pm.PackageManager");
                pmGetPkgInfo = pmClass.getMethod("getPackageInfo", String.class, int.class);
                Class<?> piClass = Class.forName("android.content.pm.PackageInfo");
                verCode = piClass.getField("versionCode");
                lastUpd = piClass.getField("lastUpdateTime");
            } catch (Throwable ignored) {
                // Plain JVM tests run without Android framework classes; classpath resources handle it.
            }
            CURRENT_APPLICATION = curApp;
            CONTEXT_GET_ASSETS = getAssets;
            ASSET_MANAGER_OPEN = amOpen;
            CONTEXT_GET_SYSTEM_SERVICE = getSysSvc;
            USER_MANAGER_IS_UNLOCKED = umUnlocked;
            CONTEXT_IS_DEVICE_PROTECTED = isDe;
            CONTEXT_GET_NO_BACKUP_FILES_DIR = getNoBackup;
            CONTEXT_GET_PACKAGE_MANAGER = getPm;
            CONTEXT_GET_PACKAGE_NAME = getPkgName;
            PM_GET_PACKAGE_INFO = pmGetPkgInfo;
            PI_VERSION_CODE = verCode;
            PI_LAST_UPDATE_TIME = lastUpd;
        }
    }

    private static boolean isSafeFileName(String name) {
        if (name == null || name.isEmpty() || name.length() > 128) return false;
        if (".".equals(name) || "..".equals(name) || name.contains("..")) return false;
        for (int i = 0, n = name.length(); i < n; i++) {
            char c = name.charAt(i);
            boolean ok = (c >= 'a' && c <= 'z')
                    || (c >= 'A' && c <= 'Z')
                    || (c >= '0' && c <= '9')
                    || c == '.' || c == '_' || c == '-';
            if (!ok) return false;
        }
        return true;
    }

    private static Object currentApplication() {
        if (!IS_ROBOLECTRIC) {
            Object app = cachedAppContext;
            if (app != null) return app;
        }
        Method m = AndroidHandles.CURRENT_APPLICATION;
        if (m == null) return null;
        try {
            Object app = m.invoke(null);
            if (app != null && !IS_ROBOLECTRIC) {
                cachedAppContext = app;
            }
            return app;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object resolveAssetManager(Object app) {
        if (app == null || AndroidHandles.CONTEXT_GET_ASSETS == null) return null;
        if (!IS_ROBOLECTRIC) {
            Object am = cachedAssetManager;
            if (am != null && cachedAssetsContext == app) return am;
        }
        try {
            Object am = AndroidHandles.CONTEXT_GET_ASSETS.invoke(app);
            if (am != null && !IS_ROBOLECTRIC) {
                cachedAssetsContext = app;
                cachedAssetManager = am;
            }
            return am;
        } catch (Throwable ignored) {
            return null;
        }
    }

    /**
     * Opens an asset stream for {@code rambler_ml/<assetName>}.
     * Prefers Android {@code AssetManager} in the patched APK and falls back to classpath
     * resources ({@code /rambler_ml/<assetName>}) for JVM/Robolectric tests.
     */
    public static InputStream openAssetStream(String assetName) throws IOException {
        if (!isSafeFileName(assetName)) {
            throw new IOException("Invalid rambler_ml asset name");
        }
        Object app = currentApplication();
        Object am = resolveAssetManager(app);
        if (am != null && AndroidHandles.ASSET_MANAGER_OPEN != null) {
            try {
                Object stream = AndroidHandles.ASSET_MANAGER_OPEN.invoke(am, ASSET_PREFIX + assetName);
                if (stream instanceof InputStream) {
                    return (InputStream) stream;
                }
            } catch (Throwable ignored) {
                // Robolectric or unpatched test contexts fall back cleanly to classpath resources.
            }
        }
        String cpPath = "/" + ASSET_PREFIX + assetName;
        InputStream in = GboardRamblerPayloadCodec.class.getResourceAsStream(cpPath);
        if (in != null) return in;
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        if (cl != null) {
            in = cl.getResourceAsStream(ASSET_PREFIX + assetName);
            if (in != null) return in;
        }
        throw new IOException("Missing rambler_ml asset: " + assetName);
    }

    /** Opens a streaming {@link GZIPInputStream} backed by {@link #openAssetStream(String)}. */
    public static GZIPInputStream openGzipAsset(String assetName, int bufferBytes) throws IOException {
        InputStream raw = openAssetStream(assetName);
        try {
            return new GZIPInputStream(raw, Math.max(512, bufferBytes));
        } catch (Throwable t) {
            try {
                raw.close();
            } catch (IOException ignored) {
            }
            if (t instanceof IOException) throw (IOException) t;
            throw new IOException("Failed to open gzip asset: " + assetName, t);
        }
    }

    /** Decompresses a gzip asset completely into an uncompressed {@code byte[]}. */
    public static byte[] gunzipAssetAll(String assetName, int initialCapacity) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream(Math.max(1024, initialCapacity));
        byte[] buf = new byte[16384];
        try (GZIPInputStream gis = openGzipAsset(assetName, 16384)) {
            int n;
            while ((n = gis.read(buf)) >= 0) {
                if (n > 0) out.write(buf, 0, n);
            }
        }
        return out.toByteArray();
    }

    /** Computes lowercase hex SHA-256 of the raw compressed asset stream {@code rambler_ml/<assetName>}. */
    public static String sha256AssetHex(String assetName) throws IOException {
        try (InputStream in = openAssetStream(assetName)) {
            return sha256StreamHex(in);
        }
    }

    /** Computes lowercase hex SHA-256 of the gunzipped payload of {@code rambler_ml/<assetName>}. */
    public static String sha256GunzipAssetHex(String assetName) throws IOException {
        try (GZIPInputStream gis = openGzipAsset(assetName, 16384)) {
            return sha256StreamHex(gis);
        }
    }

    private static String sha256StreamHex(InputStream in) throws IOException {
        MessageDigest md;
        try {
            md = MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException e) {
            throw new IOException("SHA-256 unavailable", e);
        }
        byte[] buf = new byte[16384];
        int n;
        while ((n = in.read(buf)) >= 0) {
            if (n > 0) md.update(buf, 0, n);
        }
        byte[] digest = md.digest();
        char[] hex = new char[digest.length * 2];
        final char[] digits = "0123456789abcdef".toCharArray();
        for (int i = 0; i < digest.length; i++) {
            int v = digest[i] & 0xFF;
            hex[i * 2] = digits[v >>> 4];
            hex[i * 2 + 1] = digits[v & 0x0F];
        }
        return new String(hex);
    }

    private static String appVersionSignature(Object app) {
        if (!IS_ROBOLECTRIC) {
            String sig = cachedAppVersionSig;
            if (sig != null) return sig;
        }
        if (app == null || AndroidHandles.CONTEXT_GET_PACKAGE_MANAGER == null
                || AndroidHandles.CONTEXT_GET_PACKAGE_NAME == null
                || AndroidHandles.PM_GET_PACKAGE_INFO == null
                || AndroidHandles.PI_VERSION_CODE == null
                || AndroidHandles.PI_LAST_UPDATE_TIME == null) {
            return "jvm";
        }
        try {
            Object pm = AndroidHandles.CONTEXT_GET_PACKAGE_MANAGER.invoke(app);
            String pkg = (String) AndroidHandles.CONTEXT_GET_PACKAGE_NAME.invoke(app);
            Object pi = pm != null && pkg != null
                    ? AndroidHandles.PM_GET_PACKAGE_INFO.invoke(pm, pkg, 0) : null;
            if (pi != null) {
                int verCode = AndroidHandles.PI_VERSION_CODE.getInt(pi);
                long upd = AndroidHandles.PI_LAST_UPDATE_TIME.getLong(pi);
                String sig = "v" + verCode + "_" + upd;
                if (!IS_ROBOLECTRIC) {
                    cachedAppVersionSig = sig;
                }
                return sig;
            }
        } catch (Throwable ignored) {
        }
        return "v0";
    }

    private static void deleteRecursive(File target) {
        if (target == null || !target.exists()) return;
        File[] children = target.listFiles();
        if (children != null) {
            for (File child : children) {
                deleteRecursive(child);
            }
        }
        target.delete();
    }

    private static void pruneSiblingVersions(File parentDir, String activeDirName) {
        File[] children = parentDir.listFiles();
        if (children == null) return;
        for (File child : children) {
            String name = child.getName();
            if (!activeDirName.equals(name)) {
                deleteRecursive(child);
            }
        }
    }

    /**
     * Resolves a Direct-Boot CE-only versioned directory under {@code getNoBackupFilesDir()/rambler_ml_cache/<version_sig>/}
     * (or {@link #testCacheDirOverride} in tests). Returns {@code null} when Direct-Boot locked,
     * DE-protected, or running without an Android context.
     */
    static File resolveUnlockedCacheDir() {
        File override = testCacheDirOverride;
        if (override != null) {
            File base = new File(override, CACHE_ROOT_DIR);
            String versionName = "test";
            File dir = new File(base, versionName);
            if (!dir.exists() && !dir.mkdirs()) return null;
            pruneSiblingVersions(base, versionName);
            return dir;
        }
        Object app = currentApplication();
        if (app == null || AndroidHandles.CONTEXT_IS_DEVICE_PROTECTED == null
                || AndroidHandles.CONTEXT_GET_SYSTEM_SERVICE == null
                || AndroidHandles.USER_MANAGER_IS_UNLOCKED == null
                || AndroidHandles.CONTEXT_GET_NO_BACKUP_FILES_DIR == null) {
            return null;
        }
        try {
            if (Boolean.TRUE.equals(AndroidHandles.CONTEXT_IS_DEVICE_PROTECTED.invoke(app))) {
                return null;
            }
            Object um = AndroidHandles.CONTEXT_GET_SYSTEM_SERVICE.invoke(app, "user");
            if (um == null || !Boolean.TRUE.equals(AndroidHandles.USER_MANAGER_IS_UNLOCKED.invoke(um))) {
                return null;
            }
            Object noBackupObj = AndroidHandles.CONTEXT_GET_NO_BACKUP_FILES_DIR.invoke(app);
            if (!(noBackupObj instanceof File)) return null;
            File root = new File((File) noBackupObj, CACHE_ROOT_DIR);
            String versionName = appVersionSignature(app);
            if (!isSafeFileName(versionName)) versionName = "v0";
            File dir = new File(root, versionName);
            if (!dir.exists() && !dir.mkdirs()) return null;
            pruneSiblingVersions(root, versionName);
            return dir;
        } catch (Throwable ignored) {
            return null;
        }
    }

    static MappedByteBuffer mapCacheFileReadOnly(
            File file, int expectedMagic, int expectedVersion, int expectedSchemaHash) throws IOException {
        if (file == null || !file.isFile()) return null;
        try (FileInputStream fis = new FileInputStream(file); FileChannel ch = fis.getChannel()) {
            long size = ch.size();
            if (size < 28L || size > MAX_CACHE_FILE_BYTES) {
                throw new IOException("Invalid cache size: " + size);
            }
            MappedByteBuffer mbb = ch.map(FileChannel.MapMode.READ_ONLY, 0L, size);
            mbb.order(ByteOrder.nativeOrder());
            int magic = mbb.getInt();
            int ver = mbb.getInt();
            int schemaHash = mbb.getInt();
            int cookie = mbb.getInt();
            int expectedBytes = mbb.getInt();
            mbb.getInt(); // reserved header pad (24-byte aligned header)
            if (magic != expectedMagic || ver != expectedVersion || schemaHash != expectedSchemaHash
                    || cookie != BINARY_ENDIAN_COOKIE || expectedBytes != (int) size) {
                throw new IOException("Cache header mismatch");
            }
            int footerPos = expectedBytes - 4;
            int footerMagic = mbb.getInt(footerPos);
            if (footerMagic != ~expectedMagic) {
                throw new IOException("Cache footer mismatch");
            }
            return mbb;
        }
    }

    static ByteBuffer newNativeWriteBuffer() {
        return ByteBuffer.allocate(CACHE_WRITE_BUF_BYTES).order(ByteOrder.nativeOrder());
    }

    static void align8Write(FileChannel ch) throws IOException {
        int rem = (int) (ch.position() & 7L);
        if (rem != 0) {
            int pad = 8 - rem;
            ByteBuffer zb = ByteBuffer.wrap(ZERO_PAD, 0, pad);
            while (zb.hasRemaining()) ch.write(zb);
        }
    }

    static void align8Read(ByteBuffer buf) {
        int pos = buf.position();
        int rem = pos & 7;
        if (rem != 0) buf.position(pos + (8 - rem));
    }

    private static void flushFull(FileChannel ch, ByteBuffer buf) throws IOException {
        buf.flip();
        while (buf.hasRemaining()) ch.write(buf);
        buf.clear();
    }

    static void writeAlignedByteArray(FileChannel ch, ByteBuffer buf, byte[] src) throws IOException {
        align8Write(ch);
        buf.clear();
        buf.putInt(src.length);
        flushFull(ch, buf);
        ByteBuffer raw = ByteBuffer.wrap(src);
        while (raw.hasRemaining()) ch.write(raw);
    }

    static byte[] readAlignedByteArray(ByteBuffer src, int maxLen) throws IOException {
        align8Read(src);
        int len = src.getInt();
        if (len < 0 || len > maxLen || len > src.remaining()) {
            throw new IOException("Corrupt byte array length: " + len);
        }
        byte[] out = new byte[len];
        src.get(out);
        return out;
    }

    static void writeAlignedIntArray(FileChannel ch, ByteBuffer buf, int[] src) throws IOException {
        align8Write(ch);
        buf.clear();
        buf.putInt(src.length);
        flushFull(ch, buf);
        align8Write(ch);
        int maxInts = CACHE_WRITE_BUF_BYTES >>> 2;
        IntBuffer ib = buf.asIntBuffer();
        for (int off = 0; off < src.length; ) {
            int n = Math.min(maxInts, src.length - off);
            ib.clear();
            ib.put(src, off, n);
            buf.position(0).limit(n << 2);
            while (buf.hasRemaining()) ch.write(buf);
            off += n;
        }
        buf.clear();
    }

    static int[] readAlignedIntArray(ByteBuffer src, int maxLen) throws IOException {
        align8Read(src);
        int len = src.getInt();
        if (len < 0 || len > maxLen) throw new IOException("Corrupt int array length: " + len);
        align8Read(src);
        int bytes = len << 2;
        if (bytes > src.remaining()) throw new IOException("Truncated int array");
        int[] out = new int[len];
        if (len > 0) {
            src.asIntBuffer().get(out);
            src.position(src.position() + bytes);
        }
        return out;
    }

    static void writeAlignedCharArray(FileChannel ch, ByteBuffer buf, char[] src) throws IOException {
        align8Write(ch);
        buf.clear();
        buf.putInt(src.length);
        flushFull(ch, buf);
        align8Write(ch);
        int maxChars = CACHE_WRITE_BUF_BYTES >>> 1;
        CharBuffer cb = buf.asCharBuffer();
        for (int off = 0; off < src.length; ) {
            int n = Math.min(maxChars, src.length - off);
            cb.clear();
            cb.put(src, off, n);
            buf.position(0).limit(n << 1);
            while (buf.hasRemaining()) ch.write(buf);
            off += n;
        }
        buf.clear();
    }

    static char[] readAlignedCharArray(ByteBuffer src, int maxLen) throws IOException {
        align8Read(src);
        int len = src.getInt();
        if (len < 0 || len > maxLen) throw new IOException("Corrupt char array length: " + len);
        align8Read(src);
        int bytes = len << 1;
        if (bytes > src.remaining()) throw new IOException("Truncated char array");
        char[] out = new char[len];
        if (len > 0) {
            src.asCharBuffer().get(out);
            src.position(src.position() + bytes);
        }
        return out;
    }

    static void writeAlignedLongArray(FileChannel ch, ByteBuffer buf, long[] src) throws IOException {
        align8Write(ch);
        buf.clear();
        buf.putInt(src.length);
        flushFull(ch, buf);
        align8Write(ch);
        int maxLongs = CACHE_WRITE_BUF_BYTES >>> 3;
        LongBuffer lb = buf.asLongBuffer();
        for (int off = 0; off < src.length; ) {
            int n = Math.min(maxLongs, src.length - off);
            lb.clear();
            lb.put(src, off, n);
            buf.position(0).limit(n << 3);
            while (buf.hasRemaining()) ch.write(buf);
            off += n;
        }
        buf.clear();
    }

    static long[] readAlignedLongArray(ByteBuffer src, int maxLen) throws IOException {
        align8Read(src);
        int len = src.getInt();
        if (len < 0 || len > maxLen) throw new IOException("Corrupt long array length: " + len);
        align8Read(src);
        long bytesLong = (long) len << 3;
        if (bytesLong > src.remaining()) throw new IOException("Truncated long array");
        long[] out = new long[len];
        if (len > 0) {
            src.asLongBuffer().get(out);
            src.position(src.position() + (int) bytesLong);
        }
        return out;
    }

    interface CacheBodyWriter {
        void write(FileChannel ch, ByteBuffer buf) throws IOException;
    }

    static boolean writeBinaryCacheAtomic(
            File cacheDir, String fileName, int magic, int formatVersion, int schemaHash,
            CacheBodyWriter writer) {
        if (cacheDir == null || !isSafeFileName(fileName)) return false;
        File finalFile = new File(cacheDir, fileName);
        File tmpFile = new File(cacheDir, fileName + ".tmp." + Thread.currentThread().getId());
        try {
            if (!cacheDir.exists() && !cacheDir.mkdirs()) return false;
            try (FileOutputStream fos = new FileOutputStream(tmpFile, false);
                 FileChannel ch = fos.getChannel()) {
                ByteBuffer buf = newNativeWriteBuffer();
                buf.putInt(magic);
                buf.putInt(formatVersion);
                buf.putInt(schemaHash);
                buf.putInt(BINARY_ENDIAN_COOKIE);
                buf.putInt(0); // totalBytes placeholder at offset 16
                buf.putInt(0); // reserved header pad (24-byte aligned header)
                flushFull(ch, buf);

                writer.write(ch, buf);

                align8Write(ch);
                buf.clear();
                buf.putInt(~magic);
                flushFull(ch, buf);

                long totalBytes = ch.position();
                if (totalBytes > MAX_CACHE_FILE_BYTES) {
                    throw new IOException("Cache exceeds size limit: " + totalBytes);
                }
                buf.clear();
                buf.putInt((int) totalBytes);
                buf.flip();
                ch.position(16L);
                while (buf.hasRemaining()) ch.write(buf);
                ch.force(false);
            }
            if (finalFile.exists() && !finalFile.delete()) {
                // Best effort; renameTo may still overwrite atomically on POSIX.
            }
            if (!tmpFile.renameTo(finalFile)) {
                tmpFile.delete();
                return false;
            }
            return true;
        } catch (Throwable ignored) {
            tmpFile.delete();
            return false;
        }
    }

    private static byte[] buildB64Lut() {
        byte[] t = new byte[128];
        Arrays.fill(t, (byte) -1);
        for (int i = 'A'; i <= 'Z'; i++) t[i] = (byte) (i - 'A');
        for (int i = 'a'; i <= 'z'; i++) t[i] = (byte) (i - 'a' + 26);
        for (int i = '0'; i <= '9'; i++) t[i] = (byte) (i - '0' + 52);
        t['+'] = 62;
        t['/'] = 63;
        return t;
    }

    /** Opens a streaming GZIP reader directly over chunked Base64 strings. */
    public static GZIPInputStream openGzip(String[] chunks, int bufferBytes) throws IOException {
        return new GZIPInputStream(new ChunkedBase64InputStream(chunks), Math.max(512, bufferBytes));
    }

    static int u16(byte[] b, int off) {
        return ((b[off] & 0xFF) << 8) | (b[off + 1] & 0xFF);
    }

    static int s32(byte[] b, int off) {
        return ((b[off] & 0xFF) << 24)
                | ((b[off + 1] & 0xFF) << 16)
                | ((b[off + 2] & 0xFF) << 8)
                | (b[off + 3] & 0xFF);
    }

    static float f32(byte[] b, int off) {
        return Float.intBitsToFloat(s32(b, off));
    }

    /** Encodes a Java String directly into a UTF-8 byte buffer starting at {@code pos}. */
    static int appendUtf8(byte[] buf, int pos, String s) {
        int n = s.length();
        for (int i = 0; i < n; i++) {
            char c = s.charAt(i);
            if (c < 0x80) {
                buf[pos++] = (byte) c;
            } else if (c < 0x800) {
                buf[pos++] = (byte) (0xC0 | (c >>> 6));
                buf[pos++] = (byte) (0x80 | (c & 0x3F));
            } else if (Character.isHighSurrogate(c)) {
                if (i + 1 < n && Character.isLowSurrogate(s.charAt(i + 1))) {
                    int cp = Character.toCodePoint(c, s.charAt(++i));
                    buf[pos++] = (byte) (0xF0 | (cp >>> 18));
                    buf[pos++] = (byte) (0x80 | ((cp >>> 12) & 0x3F));
                    buf[pos++] = (byte) (0x80 | ((cp >>> 6) & 0x3F));
                    buf[pos++] = (byte) (0x80 | (cp & 0x3F));
                } else {
                    buf[pos++] = 0x3F;
                }
            } else if (Character.isLowSurrogate(c)) {
                buf[pos++] = 0x3F;
            } else {
                buf[pos++] = (byte) (0xE0 | (c >>> 12));
                buf[pos++] = (byte) (0x80 | ((c >>> 6) & 0x3F));
                buf[pos++] = (byte) (0x80 | (c & 0x3F));
            }
        }
        return pos;
    }

    static HashSet<String> stringSet(String... items) {
        return new HashSet<>(Arrays.asList(items));
    }

    static HashMap<String, String> stringMap(String... kv) {
        HashMap<String, String> m = new HashMap<>(kv.length);
        for (int i = 0; i + 1 < kv.length; i += 2) m.put(kv[i], kv[i + 1]);
        return m;
    }

    public static boolean isBengali(char c) {
        return c >= '\u0980' && c <= '\u09FF';
    }

    public static boolean isBengaliDigit(char c) {
        return c >= '\u09E6' && c <= '\u09EF';
    }

    public static boolean isBengaliWordChar(char c) {
        return (c >= '\u0980' && c <= '\u09FF'
                && !(c >= '\u09E6' && c <= '\u09EF')
                && c != '\u0964' && c != '\u0965' && c != '\u09F7')
                || c == '\u200C' || c == '\u200D';
    }

    public static boolean isHyphen(char c) {
        return c == '-' || c == '\u2010' || c == '\u2011' || c == '\u2012'
                || c == '\u2013' || c == '\u2014' || c == '\u2212';
    }

    public static boolean containsBengali(CharSequence s) {
        if (s == null) return false;
        for (int i = 0, n = s.length(); i < n; i++) {
            if (isBengali(s.charAt(i))) return true;
        }
        return false;
    }

    /** Canonical Bengali grapheme well-formedness check shared with benchmark & contract tests. */
    public static boolean isWellFormedBengali(CharSequence text) {
        if (text == null || text.length() == 0) {
            return true;
        }
        int n = text.length();
        for (int i = 0; i < n; i++) {
            char c = text.charAt(i);
            if ((c >= '\u09BE' && c <= '\u09CC') || c == '\u09D7') {
                if (i == 0) return false;
                char prev = text.charAt(i - 1);
                boolean validBase = (prev >= '\u0995' && prev <= '\u09B9')
                        || (prev >= '\u09DC' && prev <= '\u09DF')
                        || prev == '\u09BC';
                if (!validBase) return false;
            }
            if (c == '\u09BC' && i > 0) {
                char prev = text.charAt(i - 1);
                if (prev == '\u09BC' || prev == '\u09DC' || prev == '\u09DD' || prev == '\u09DF') {
                    return false;
                }
            }
            if (c == '\u09DF' && i > 0 && text.charAt(i - 1) == '\u09CD') {
                return false;
            }
            if (c == '\u09BC' && i >= 2 && text.charAt(i - 1) == '\u09AF' && text.charAt(i - 2) == '\u09CD') {
                return false;
            }
            if (c == '\u09CD') {
                if (i + 1 == n || !isBengaliWordChar(text.charAt(i + 1))) {
                    return false;
                }
            }
        }
        return true;
    }

    static boolean isAsciiLatin(char c) {
        return (c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z');
    }

    private static final class ChunkedBase64InputStream extends InputStream {
        private final String[] chunks;
        private final byte[] one = new byte[1];
        private int chunkIdx;
        private int charIdx;
        private int bitBuf;
        private int bits;

        ChunkedBase64InputStream(String[] chunks) {
            this.chunks = chunks == null ? EMPTY_CHUNKS : chunks;
        }

        @Override
        public int read() {
            int n = read(one, 0, 1);
            return n < 0 ? -1 : (one[0] & 0xFF);
        }

        @Override
        public int read(byte[] dst, int off, int len) {
            if (dst == null) throw new NullPointerException();
            if (off < 0 || len < 0 || len > dst.length - off) throw new IndexOutOfBoundsException();
            if (len == 0) return 0;

            int written = 0;
            while (bits >= 8 && written < len) {
                bits -= 8;
                dst[off + written++] = (byte) (bitBuf >>> bits);
            }
            while (written < len && chunkIdx < chunks.length) {
                String chunk = chunks[chunkIdx];
                int clen = chunk == null ? 0 : chunk.length();
                while (charIdx < clen && written < len) {
                    char ch = chunk.charAt(charIdx++);
                    if (ch >= 128) continue;
                    int v = B64_LUT[ch];
                    if (v < 0) continue;
                    bitBuf = (bitBuf << 6) | v;
                    bits += 6;
                    if (bits >= 8) {
                        bits -= 8;
                        dst[off + written++] = (byte) (bitBuf >>> bits);
                    }
                }
                if (charIdx >= clen) {
                    chunkIdx++;
                    charIdx = 0;
                }
            }
            return written == 0 ? -1 : written;
        }
    }
}
