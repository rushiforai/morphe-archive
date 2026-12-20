/*
 * Shared streaming Base64+GZIP payload codec and low-level UTF-8/binary helpers
 * for Rambler Bangla's embedded offline NLP tables.
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package com.akshaykadam.pixelboard.extension.rambler;

import java.io.*;
import java.lang.reflect.*;
import java.nio.*;
import java.nio.channels.FileChannel;
import java.security.*;
import java.text.Normalizer;
import java.util.*;
import java.util.zip.GZIPInputStream;

/** Streams chunked Base64+GZIP payloads into {@link GZIPInputStream} with zero-alloc text &amp; binary helpers. */
public final class GboardRamblerPayloadCodec {
    private static final String[] EMPTY_CHUNKS = new String[0];
    private static final String ASSET_PREFIX = "rambler_ml/", CACHE_ROOT_DIR = "rambler_ml_cache";
    private static final int BINARY_ENDIAN_COOKIE = 0x01020304, CACHE_WRITE_BUF_BYTES = 65536;
    private static final long MAX_CACHE_FILE_BYTES = 128L * 1024L * 1024L;
    private static final byte[] ZERO_PAD = new byte[8], B64_LUT = buildB64Lut();
    private static final char[] HEX_DIGITS = "0123456789abcdef".toCharArray();

    static volatile File testCacheDirOverride;
    private static final boolean IS_ROBOLECTRIC = detectRobolectric();
    private static volatile Object cachedAppContext, cachedAssetsContext, cachedAssetManager;
    private static volatile String cachedAppVersionSig;

    private GboardRamblerPayloadCodec() {}

    private static boolean detectRobolectric() {
        try { return "robolectric".equals(Class.forName("android.os.Build").getField("FINGERPRINT").get(null)); }
        catch (Throwable ignored) { return false; }
    }

    private static final class AndroidHandles {
        private static final Class<?> AT = cls("android.app.ActivityThread"), CTX = cls("android.content.Context"),
                AM = cls("android.content.res.AssetManager"), UM = cls("android.os.UserManager"),
                PM = cls("android.content.pm.PackageManager"), PI = cls("android.content.pm.PackageInfo");
        static final Method CURRENT_APPLICATION = mtd(AT, "currentApplication"), CONTEXT_GET_ASSETS = mtd(CTX, "getAssets"),
                ASSET_MANAGER_OPEN = mtd(AM, "open", String.class), CONTEXT_GET_SYSTEM_SERVICE = mtd(CTX, "getSystemService", String.class),
                USER_MANAGER_IS_UNLOCKED = mtd(UM, "isUserUnlocked"), CONTEXT_IS_DEVICE_PROTECTED = mtd(CTX, "isDeviceProtectedStorage"),
                CONTEXT_GET_NO_BACKUP_FILES_DIR = mtd(CTX, "getNoBackupFilesDir"), CONTEXT_GET_PACKAGE_MANAGER = mtd(CTX, "getPackageManager"),
                CONTEXT_GET_PACKAGE_NAME = mtd(CTX, "getPackageName"), PM_GET_PACKAGE_INFO = mtd(PM, "getPackageInfo", String.class, int.class);
        static final Field PI_VERSION_CODE = fld(PI, "versionCode"), PI_LAST_UPDATE_TIME = fld(PI, "lastUpdateTime");
        private static Class<?> cls(String n) { try { return Class.forName(n); } catch (Throwable ignored) { return null; } }
        private static Method mtd(Class<?> c, String n, Class<?>... p) { try { return c == null ? null : c.getMethod(n, p); } catch (Throwable ignored) { return null; } }
        private static Field fld(Class<?> c, String n) { try { return c == null ? null : c.getField(n); } catch (Throwable ignored) { return null; } }
    }

    private static boolean isSafeFileName(String name) {
        if (name == null || name.isEmpty() || name.length() > 128 || ".".equals(name) || name.contains("..")) return false;
        for (int i = 0, n = name.length(); i < n; i++) {
            char c = name.charAt(i);
            if (!((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9') || c == '.' || c == '_' || c == '-')) return false;
        }
        return true;
    }

    private static Object currentApplication() {
        if (!IS_ROBOLECTRIC && cachedAppContext != null) return cachedAppContext;
        if (AndroidHandles.CURRENT_APPLICATION == null) return null;
        try { Object app = AndroidHandles.CURRENT_APPLICATION.invoke(null); if (app != null && !IS_ROBOLECTRIC) cachedAppContext = app; return app; }
        catch (Throwable ignored) { return null; }
    }

    private static Object resolveAssetManager(Object app) {
        if (app == null || AndroidHandles.CONTEXT_GET_ASSETS == null) return null;
        if (!IS_ROBOLECTRIC && cachedAssetManager != null && cachedAssetsContext == app) return cachedAssetManager;
        try { Object am = AndroidHandles.CONTEXT_GET_ASSETS.invoke(app); if (am != null && !IS_ROBOLECTRIC) { cachedAssetsContext = app; cachedAssetManager = am; } return am; }
        catch (Throwable ignored) { return null; }
    }

    public static InputStream openAssetStream(String assetName) throws IOException {
        if (!isSafeFileName(assetName)) throw new IOException("Invalid rambler_ml asset name");
        Object am = resolveAssetManager(currentApplication());
        if (am != null && AndroidHandles.ASSET_MANAGER_OPEN != null) {
            try { Object s = AndroidHandles.ASSET_MANAGER_OPEN.invoke(am, ASSET_PREFIX + assetName); if (s instanceof InputStream) return (InputStream) s; } catch (Throwable ignored) {}
        }
        InputStream in = GboardRamblerPayloadCodec.class.getResourceAsStream("/" + ASSET_PREFIX + assetName);
        if (in != null) return in;
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        if (cl != null && (in = cl.getResourceAsStream(ASSET_PREFIX + assetName)) != null) return in;
        throw new IOException("Missing rambler_ml asset: " + assetName);
    }

    public static GZIPInputStream openGzipAsset(String assetName, int bufferBytes) throws IOException {
        InputStream raw = openAssetStream(assetName);
        try { return new GZIPInputStream(raw, Math.max(512, bufferBytes)); }
        catch (Throwable t) {
            try { raw.close(); } catch (IOException ignored) {}
            if (t instanceof IOException) throw (IOException) t;
            throw new IOException("Failed to open gzip asset: " + assetName, t);
        }
    }

    public static byte[] gunzipAssetAll(String assetName, int initialCapacity) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream(Math.max(1024, initialCapacity)); byte[] buf = new byte[16384];
        try (GZIPInputStream gis = openGzipAsset(assetName, 16384)) { for (int n; (n = gis.read(buf)) >= 0; ) if (n > 0) out.write(buf, 0, n); }
        return out.toByteArray();
    }

    public static String sha256AssetHex(String assetName) throws IOException { try (InputStream in = openAssetStream(assetName)) { return sha256StreamHex(in); } }
    public static String sha256GunzipAssetHex(String assetName) throws IOException { try (GZIPInputStream gis = openGzipAsset(assetName, 16384)) { return sha256StreamHex(gis); } }

    private static String sha256StreamHex(InputStream in) throws IOException {
        MessageDigest md;
        try { md = MessageDigest.getInstance("SHA-256"); } catch (NoSuchAlgorithmException e) { throw new IOException("SHA-256 unavailable", e); }
        byte[] buf = new byte[16384]; for (int n; (n = in.read(buf)) >= 0; ) if (n > 0) md.update(buf, 0, n);
        byte[] d = md.digest(); char[] hex = new char[d.length * 2];
        for (int i = 0; i < d.length; i++) { int v = d[i] & 0xFF; hex[i * 2] = HEX_DIGITS[v >>> 4]; hex[i * 2 + 1] = HEX_DIGITS[v & 0x0F]; }
        return new String(hex);
    }

    private static String appVersionSignature(Object app) {
        if (!IS_ROBOLECTRIC && cachedAppVersionSig != null) return cachedAppVersionSig;
        if (app == null || AndroidHandles.CONTEXT_GET_PACKAGE_MANAGER == null || AndroidHandles.CONTEXT_GET_PACKAGE_NAME == null
                || AndroidHandles.PM_GET_PACKAGE_INFO == null || AndroidHandles.PI_VERSION_CODE == null || AndroidHandles.PI_LAST_UPDATE_TIME == null) return "jvm";
        try {
            Object pm = AndroidHandles.CONTEXT_GET_PACKAGE_MANAGER.invoke(app); String pkg = (String) AndroidHandles.CONTEXT_GET_PACKAGE_NAME.invoke(app);
            Object pi = (pm != null && pkg != null) ? AndroidHandles.PM_GET_PACKAGE_INFO.invoke(pm, pkg, 0) : null;
            if (pi != null) {
                String sig = "v" + AndroidHandles.PI_VERSION_CODE.getInt(pi) + "_" + AndroidHandles.PI_LAST_UPDATE_TIME.getLong(pi);
                if (!IS_ROBOLECTRIC) cachedAppVersionSig = sig; return sig;
            }
        } catch (Throwable ignored) {}
        return "v0";
    }

    private static void deleteRecursive(File target) {
        if (target == null || !target.exists()) return;
        File[] children = target.listFiles(); if (children != null) for (File c : children) deleteRecursive(c);
        target.delete();
    }

    private static File ensureVersionDir(File root, String name) {
        File dir = new File(root, name); if (!dir.exists() && !dir.mkdirs()) return null;
        File[] children = root.listFiles(); if (children != null) for (File c : children) if (!name.equals(c.getName())) deleteRecursive(c);
        return dir;
    }

    static File resolveUnlockedCacheDir() {
        File override = testCacheDirOverride; if (override != null) return ensureVersionDir(new File(override, CACHE_ROOT_DIR), "test");
        Object app = currentApplication();
        if (app == null || AndroidHandles.CONTEXT_IS_DEVICE_PROTECTED == null || AndroidHandles.CONTEXT_GET_SYSTEM_SERVICE == null
                || AndroidHandles.USER_MANAGER_IS_UNLOCKED == null || AndroidHandles.CONTEXT_GET_NO_BACKUP_FILES_DIR == null) return null;
        try {
            if (Boolean.TRUE.equals(AndroidHandles.CONTEXT_IS_DEVICE_PROTECTED.invoke(app))) return null;
            Object um = AndroidHandles.CONTEXT_GET_SYSTEM_SERVICE.invoke(app, "user");
            if (um == null || !Boolean.TRUE.equals(AndroidHandles.USER_MANAGER_IS_UNLOCKED.invoke(um))) return null;
            Object noBackup = AndroidHandles.CONTEXT_GET_NO_BACKUP_FILES_DIR.invoke(app); if (!(noBackup instanceof File)) return null;
            String ver = appVersionSignature(app);
            return ensureVersionDir(new File((File) noBackup, CACHE_ROOT_DIR), isSafeFileName(ver) ? ver : "v0");
        } catch (Throwable ignored) { return null; }
    }

    static MappedByteBuffer mapCacheFileReadOnly(File file, int expectedMagic, int expectedVersion, int expectedSchemaHash) throws IOException {
        if (file == null || !file.isFile()) return null;
        try (FileInputStream fis = new FileInputStream(file); FileChannel ch = fis.getChannel()) {
            long size = ch.size(); if (size < 28L || size > MAX_CACHE_FILE_BYTES) throw new IOException("Invalid cache size: " + size);
            MappedByteBuffer mbb = ch.map(FileChannel.MapMode.READ_ONLY, 0L, size); mbb.order(ByteOrder.nativeOrder());
            int magic = mbb.getInt(), ver = mbb.getInt(), schema = mbb.getInt(), cookie = mbb.getInt(), expectedBytes = mbb.getInt(); mbb.getInt();
            if (magic != expectedMagic || ver != expectedVersion || schema != expectedSchemaHash
                    || cookie != BINARY_ENDIAN_COOKIE || expectedBytes != (int) size) throw new IOException("Cache header mismatch");
            if (mbb.getInt(expectedBytes - 4) != ~expectedMagic) throw new IOException("Cache footer mismatch");
            return mbb;
        }
    }

    static ByteBuffer newNativeWriteBuffer() { return ByteBuffer.allocate(CACHE_WRITE_BUF_BYTES).order(ByteOrder.nativeOrder()); }
    static void align8Write(FileChannel ch) throws IOException { int rem = (int) (ch.position() & 7L); if (rem != 0) writeFully(ch, ByteBuffer.wrap(ZERO_PAD, 0, 8 - rem)); }
    static void align8Read(ByteBuffer buf) { int pos = buf.position(), rem = pos & 7; if (rem != 0) buf.position(pos + (8 - rem)); }
    private static void writeFully(FileChannel ch, ByteBuffer buf) throws IOException { while (buf.hasRemaining()) ch.write(buf); }
    private static void flushFull(FileChannel ch, ByteBuffer buf) throws IOException { buf.flip(); writeFully(ch, buf); buf.clear(); }

    private static void writeArrayLen(FileChannel ch, ByteBuffer buf, int len, boolean alignData) throws IOException {
        align8Write(ch); buf.clear(); buf.putInt(len); flushFull(ch, buf); if (alignData) align8Write(ch);
    }

    private static int readArrayHeader(ByteBuffer src, int maxLen, int elemShift, boolean alignData) throws IOException {
        align8Read(src); int len = src.getInt();
        if (len < 0 || len > maxLen) throw new IOException("Corrupt array length: " + len);
        if (alignData) align8Read(src);
        if (((long) len << elemShift) > src.remaining()) throw new IOException("Truncated array");
        return len;
    }

    static void writeAlignedByteArray(FileChannel ch, ByteBuffer buf, byte[] src) throws IOException { writeArrayLen(ch, buf, src.length, false); writeFully(ch, ByteBuffer.wrap(src)); }
    static byte[] readAlignedByteArray(ByteBuffer src, int maxLen) throws IOException { byte[] out = new byte[readArrayHeader(src, maxLen, 0, false)]; src.get(out); return out; }

    static void writeAlignedIntArray(FileChannel ch, ByteBuffer buf, int[] src) throws IOException {
        writeArrayLen(ch, buf, src.length, true); IntBuffer ib = buf.asIntBuffer();
        for (int off = 0, cap = CACHE_WRITE_BUF_BYTES >>> 2; off < src.length; off += cap) {
            int n = Math.min(cap, src.length - off); ib.clear(); ib.put(src, off, n); buf.position(0).limit(n << 2); writeFully(ch, buf);
        }
        buf.clear();
    }
    static int[] readAlignedIntArray(ByteBuffer src, int maxLen) throws IOException {
        int len = readArrayHeader(src, maxLen, 2, true); int[] out = new int[len];
        if (len > 0) { src.asIntBuffer().get(out); src.position(src.position() + (len << 2)); } return out;
    }

    static void writeAlignedCharArray(FileChannel ch, ByteBuffer buf, char[] src) throws IOException {
        writeArrayLen(ch, buf, src.length, true); CharBuffer cb = buf.asCharBuffer();
        for (int off = 0, cap = CACHE_WRITE_BUF_BYTES >>> 1; off < src.length; off += cap) {
            int n = Math.min(cap, src.length - off); cb.clear(); cb.put(src, off, n); buf.position(0).limit(n << 1); writeFully(ch, buf);
        }
        buf.clear();
    }
    static char[] readAlignedCharArray(ByteBuffer src, int maxLen) throws IOException {
        int len = readArrayHeader(src, maxLen, 1, true); char[] out = new char[len];
        if (len > 0) { src.asCharBuffer().get(out); src.position(src.position() + (len << 1)); } return out;
    }

    static void writeAlignedLongArray(FileChannel ch, ByteBuffer buf, long[] src) throws IOException {
        writeArrayLen(ch, buf, src.length, true); LongBuffer lb = buf.asLongBuffer();
        for (int off = 0, cap = CACHE_WRITE_BUF_BYTES >>> 3; off < src.length; off += cap) {
            int n = Math.min(cap, src.length - off); lb.clear(); lb.put(src, off, n); buf.position(0).limit(n << 3); writeFully(ch, buf);
        }
        buf.clear();
    }
    static long[] readAlignedLongArray(ByteBuffer src, int maxLen) throws IOException {
        int len = readArrayHeader(src, maxLen, 3, true); long[] out = new long[len];
        if (len > 0) { src.asLongBuffer().get(out); src.position(src.position() + (len << 3)); } return out;
    }

    interface CacheBodyWriter { void write(FileChannel ch, ByteBuffer buf) throws IOException; }

    static boolean writeBinaryCacheAtomic(File cacheDir, String fileName, int magic, int formatVersion, int schemaHash, CacheBodyWriter writer) {
        if (cacheDir == null || !isSafeFileName(fileName)) return false;
        File finalFile = new File(cacheDir, fileName), tmpFile = new File(cacheDir, fileName + ".tmp." + Thread.currentThread().getId());
        try {
            if (!cacheDir.exists() && !cacheDir.mkdirs()) return false;
            try (FileOutputStream fos = new FileOutputStream(tmpFile, false); FileChannel ch = fos.getChannel()) {
                ByteBuffer buf = newNativeWriteBuffer();
                buf.putInt(magic).putInt(formatVersion).putInt(schemaHash).putInt(BINARY_ENDIAN_COOKIE).putInt(0).putInt(0);
                flushFull(ch, buf); writer.write(ch, buf); align8Write(ch);
                buf.clear(); buf.putInt(~magic); flushFull(ch, buf);
                long totalBytes = ch.position(); if (totalBytes > MAX_CACHE_FILE_BYTES) throw new IOException("Cache exceeds size limit: " + totalBytes);
                buf.clear(); buf.putInt((int) totalBytes).flip(); ch.position(16L); writeFully(ch, buf); ch.force(false);
            }
            if (finalFile.exists()) finalFile.delete();
            if (!tmpFile.renameTo(finalFile)) { tmpFile.delete(); return false; }
            return true;
        } catch (Throwable ignored) { tmpFile.delete(); return false; }
    }

    private static byte[] buildB64Lut() {
        byte[] t = new byte[128]; Arrays.fill(t, (byte) -1);
        for (int i = 'A'; i <= 'Z'; i++) t[i] = (byte) (i - 'A');
        for (int i = 'a'; i <= 'z'; i++) t[i] = (byte) (i - 'a' + 26);
        for (int i = '0'; i <= '9'; i++) t[i] = (byte) (i - '0' + 52);
        t['+'] = 62; t['/'] = 63; return t;
    }

    public static GZIPInputStream openGzip(String[] chunks, int bufferBytes) throws IOException { return new GZIPInputStream(new ChunkedBase64InputStream(chunks), Math.max(512, bufferBytes)); }
    static int u16(byte[] b, int off) { return ((b[off] & 0xFF) << 8) | (b[off + 1] & 0xFF); }
    static int s32(byte[] b, int off) { return ((b[off] & 0xFF) << 24) | ((b[off + 1] & 0xFF) << 16) | ((b[off + 2] & 0xFF) << 8) | (b[off + 3] & 0xFF); }
    static float f32(byte[] b, int off) { return Float.intBitsToFloat(s32(b, off)); }

    static int appendUtf8(byte[] buf, int pos, String s) {
        for (int i = 0, n = s.length(); i < n; i++) {
            char c = s.charAt(i);
            if (c < 0x80) buf[pos++] = (byte) c;
            else if (c < 0x800) { buf[pos++] = (byte) (0xC0 | (c >>> 6)); buf[pos++] = (byte) (0x80 | (c & 0x3F)); }
            else if (Character.isHighSurrogate(c)) {
                if (i + 1 < n && Character.isLowSurrogate(s.charAt(i + 1))) {
                    int cp = Character.toCodePoint(c, s.charAt(++i));
                    buf[pos++] = (byte) (0xF0 | (cp >>> 18)); buf[pos++] = (byte) (0x80 | ((cp >>> 12) & 0x3F));
                    buf[pos++] = (byte) (0x80 | ((cp >>> 6) & 0x3F)); buf[pos++] = (byte) (0x80 | (cp & 0x3F));
                } else buf[pos++] = 0x3F;
            } else if (Character.isLowSurrogate(c)) buf[pos++] = 0x3F;
            else { buf[pos++] = (byte) (0xE0 | (c >>> 12)); buf[pos++] = (byte) (0x80 | ((c >>> 6) & 0x3F)); buf[pos++] = (byte) (0x80 | (c & 0x3F)); }
        }
        return pos;
    }

    private static int countDelim(String s, char delim) { int c = s.isEmpty() ? 0 : 1; for (int i = 0, n = s.length(); i < n; i++) if (s.charAt(i) == delim) c++; return c; }
    static HashSet<String> stringSet(String... items) { return new HashSet<>(Arrays.asList(items)); }
    static HashMap<String, String> stringMap(String... kv) { HashMap<String, String> m = new HashMap<>(kv.length); for (int i = 0; i + 1 < kv.length; i += 2) m.put(kv[i], kv[i + 1]); return m; }

    static HashSet<String> packedSet(String s) {
        HashSet<String> out = new HashSet<>(Math.max(4, countDelim(s, '|') * 2));
        for (int pos = 0, n = s.length(); pos < n; ) { int bar = s.indexOf('|', pos); if (bar < 0) bar = n; if (bar > pos) out.add(s.substring(pos, bar)); pos = bar + 1; }
        return out;
    }

    static String[] packedPairs(String s) {
        String[] out = new String[countDelim(s, '|') * 2]; int k = 0;
        for (int pos = 0, n = s.length(); pos < n; ) {
            int bar = s.indexOf('|', pos); if (bar < 0) bar = n; int eq = s.indexOf('=', pos);
            if (eq > pos && eq < bar) { out[k++] = s.substring(pos, eq); out[k++] = s.substring(eq + 1, bar); } pos = bar + 1;
        }
        return k == out.length ? out : Arrays.copyOf(out, k);
    }

    static HashMap<String, String> packedMap(String s) {
        HashMap<String, String> m = new HashMap<>(Math.max(4, countDelim(s, '|') * 2));
        for (int pos = 0, n = s.length(); pos < n; ) {
            int bar = s.indexOf('|', pos); if (bar < 0) bar = n; int eq = s.indexOf('=', pos);
            if (eq > pos && eq < bar) m.put(s.substring(pos, eq), s.substring(eq + 1, bar)); pos = bar + 1;
        }
        return m;
    }

    static Map<String, Integer> packedIntMap(String s) {
        HashMap<String, Integer> m = new HashMap<>(Math.max(4, countDelim(s, '|') * 2));
        for (int pos = 0, n = s.length(); pos < n; ) {
            int bar = s.indexOf('|', pos); if (bar < 0) bar = n; int eq = s.indexOf('=', pos);
            if (eq > pos && eq < bar) m.put(s.substring(pos, eq), Integer.parseInt(s.substring(eq + 1, bar))); pos = bar + 1;
        }
        return Collections.unmodifiableMap(m);
    }

    /** Zero-allocation NFC fast-path: returns {@code s} directly for ASCII and already-NFC Bengali strings. */
    public static String ensureNfc(String s) {
        if (s == null || s.isEmpty()) return s;
        for (int i = 0, len = s.length(); i < len; i++) {
            char c = s.charAt(i); if (c < 0x0300) continue;
            if (c >= '\u0980' && c <= '\u09FF') {
                if (c == '\u09DC' || c == '\u09DD' || c == '\u09DF' || c == '\u09FE'
                        || (c == '\u09C7' && i + 1 < len && (s.charAt(i + 1) == '\u09BE' || s.charAt(i + 1) == '\u09D7'))
                        || (c == '\u09CD' && i + 1 < len && s.charAt(i + 1) == '\u09BC')) return nfcSlow(s);
                continue;
            }
            if ((c >= '\u200C' && c <= '\u2026') || c == '\u0964' || c == '\u0965') continue;
            return nfcSlow(s);
        }
        return s;
    }

    private static String nfcSlow(String s) { return Normalizer.isNormalized(s, Normalizer.Form.NFC) ? s : Normalizer.normalize(s, Normalizer.Form.NFC); }

    static String fastLowerAscii(String s, boolean normalizeCurlyApostrophe) {
        if (s == null || s.isEmpty()) return s;
        int n = s.length(), firstFix = -1;
        for (int i = 0; i < n; i++) {
            char c = s.charAt(i);
            if (c >= 128) {
                if (normalizeCurlyApostrophe && c == '\u2019') { if (firstFix < 0) firstFix = i; }
                else { String lo = s.toLowerCase(Locale.US); return normalizeCurlyApostrophe && lo.indexOf('\u2019') >= 0 ? lo.replace('\u2019', '\'') : lo; }
            } else if (c >= 'A' && c <= 'Z' && firstFix < 0) firstFix = i;
        }
        if (firstFix < 0) return s;
        char[] chars = s.toCharArray();
        for (int i = firstFix; i < n; i++) { char c = chars[i]; if (c >= 'A' && c <= 'Z') chars[i] = (char) (c + 32); else if (normalizeCurlyApostrophe && c == '\u2019') chars[i] = '\''; }
        return new String(chars);
    }

    public static boolean isBengali(char c) { return c >= '\u0980' && c <= '\u09FF'; }
    public static boolean isBengaliDigit(char c) { return c >= '\u09E6' && c <= '\u09EF'; }
    public static boolean isBengaliWordChar(char c) {
        return (c >= '\u0980' && c <= '\u09FF' && !(c >= '\u09E6' && c <= '\u09EF') && c != '\u0964' && c != '\u0965' && c != '\u09F7') || c == '\u200C' || c == '\u200D';
    }
    public static boolean isHyphen(char c) { return c == '-' || (c >= '\u2010' && c <= '\u2014') || c == '\u2212'; }
    public static boolean containsBengali(CharSequence s) { if (s == null) return false; for (int i = 0, n = s.length(); i < n; i++) if (isBengali(s.charAt(i))) return true; return false; }

    public static boolean isWellFormedBengali(CharSequence text) {
        if (text == null || text.length() == 0) return true;
        for (int i = 0, n = text.length(); i < n; i++) {
            char c = text.charAt(i);
            if ((c >= '\u09BE' && c <= '\u09CC') || c == '\u09D7') {
                if (i == 0) return false; char p = text.charAt(i - 1);
                if (!((p >= '\u0995' && p <= '\u09B9') || (p >= '\u09DC' && p <= '\u09DF') || p == '\u09BC')) return false;
            }
            if (c == '\u09BC' && i > 0) {
                char p = text.charAt(i - 1);
                if (p == '\u09BC' || p == '\u09DC' || p == '\u09DD' || p == '\u09DF' || (i >= 2 && p == '\u09AF' && text.charAt(i - 2) == '\u09CD')) return false;
            }
            if ((c == '\u09DF' && i > 0 && text.charAt(i - 1) == '\u09CD') || (c == '\u09CD' && (i + 1 == n || !isBengaliWordChar(text.charAt(i + 1))))) return false;
        }
        return true;
    }

    static boolean isAsciiLatin(char c) { return (c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z'); }

    private static final class ChunkedBase64InputStream extends InputStream {
        private final String[] chunks; private final byte[] one = new byte[1]; private int chunkIdx, charIdx, bitBuf, bits;
        ChunkedBase64InputStream(String[] chunks) { this.chunks = chunks == null ? EMPTY_CHUNKS : chunks; }
        @Override public int read() { return read(one, 0, 1) < 0 ? -1 : (one[0] & 0xFF); }
        @Override public int read(byte[] dst, int off, int len) {
            if (dst == null) throw new NullPointerException(); if (off < 0 || len < 0 || len > dst.length - off) throw new IndexOutOfBoundsException();
            if (len == 0) return 0; int written = 0;
            while (bits >= 8 && written < len) { bits -= 8; dst[off + written++] = (byte) (bitBuf >>> bits); }
            while (written < len && chunkIdx < chunks.length) {
                String chunk = chunks[chunkIdx]; int clen = chunk == null ? 0 : chunk.length();
                while (charIdx < clen && written < len) {
                    char ch = chunk.charAt(charIdx++); if (ch >= 128) continue; int v = B64_LUT[ch]; if (v < 0) continue;
                    bitBuf = (bitBuf << 6) | v; bits += 6; if (bits >= 8) { bits -= 8; dst[off + written++] = (byte) (bitBuf >>> bits); }
                }
                if (charIdx >= clen) { chunkIdx++; charIdx = 0; }
            }
            return written == 0 ? -1 : written;
        }
    }
}
