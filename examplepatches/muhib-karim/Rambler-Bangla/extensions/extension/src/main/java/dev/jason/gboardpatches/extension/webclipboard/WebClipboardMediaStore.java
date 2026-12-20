package dev.jason.gboardpatches.extension.webclipboard;

import java.io.*;
import java.security.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

public final class WebClipboardMediaStore {
    public static final int MAX_IMAGE_BYTES = 16 * 1024 * 1024, DEFAULT_MAX_ITEMS = 20;
    public static final long DEFAULT_MAX_TOTAL_BYTES = 48L * 1024L * 1024L;
    public static final String MIME_PNG = "image/png", MIME_JPEG = "image/jpeg", MIME_WEBP = "image/webp", MIME_GIF = "image/gif";
    private static final AtomicLong NEXT_ID = new AtomicLong(1L);

    private final File storageDir;
    private final int maxItems;
    private final long maxTotalBytes;
    private final Object lock = new Object();
    private final LinkedHashMap<String, StoredMedia> entries = new LinkedHashMap<>();
    private long totalBytes;

    public WebClipboardMediaStore() { this(null, DEFAULT_MAX_ITEMS, DEFAULT_MAX_TOTAL_BYTES); }
    public WebClipboardMediaStore(File storageDir) { this(storageDir, DEFAULT_MAX_ITEMS, DEFAULT_MAX_TOTAL_BYTES); }
    public WebClipboardMediaStore(File storageDir, int maxItems, long maxTotalBytes) {
        this.storageDir = storageDir; this.maxItems = Math.max(1, maxItems); this.maxTotalBytes = Math.max(MAX_IMAGE_BYTES, maxTotalBytes);
    }

    public static final class MediaEntry {
        public final String id, mimeType, sha256, fileName;
        public final int sizeBytes, width, height;
        public final long createdAtMs;
        MediaEntry(String id, String mimeType, String sha256, int sizeBytes, int width, int height, String fileName, long createdAtMs) {
            this.id = id; this.mimeType = mimeType; this.sha256 = sha256; this.sizeBytes = sizeBytes;
            this.width = width; this.height = height; this.fileName = fileName; this.createdAtMs = createdAtMs;
        }
    }

    public MediaEntry put(byte[] bytes, String declaredMimeType, String rawFileName) throws IOException {
        if (bytes == null || bytes.length == 0) throw new IllegalArgumentException("empty_image");
        if (bytes.length > MAX_IMAGE_BYTES) throw new IllegalArgumentException("payload_too_large");
        String mime = detectMimeType(bytes, declaredMimeType);
        if (mime == null) throw new IllegalArgumentException("unsupported_image_type");
        String sha = sha256Hex(bytes); int[] dims = parseDimensions(bytes, mime);
        String id = "img-" + NEXT_ID.getAndIncrement() + "-" + (sha.isEmpty() ? "0" : sha.substring(0, Math.min(10, sha.length())));
        MediaEntry entry = new MediaEntry(id, mime, sha, bytes.length, dims[0], dims[1], sanitizeFileName(rawFileName, mime, id), System.currentTimeMillis());
        File file = null; byte[] copy = null;
        if (storageDir != null) {
            if (!storageDir.exists() && !storageDir.mkdirs() && !storageDir.isDirectory()) throw new IOException("Unable to create media cache directory");
            file = new File(storageDir, id + extensionForMimeType(mime));
            try (FileOutputStream out = new FileOutputStream(file)) { out.write(bytes); out.flush(); }
        } else copy = bytes.clone();
        synchronized (lock) {
            entries.put(id, new StoredMedia(entry, file, copy)); totalBytes += bytes.length;
            for (Iterator<Map.Entry<String, StoredMedia>> it = entries.entrySet().iterator(); it.hasNext() && (entries.size() > maxItems || totalBytes > maxTotalBytes); ) {
                StoredMedia oldest = it.next().getValue(); it.remove();
                totalBytes = Math.max(0L, totalBytes - oldest.entry.sizeBytes); deleteQuietly(oldest.file);
            }
        }
        return entry;
    }

    public MediaEntry get(String id) {
        if (!isSafeId(id)) return null;
        synchronized (lock) { StoredMedia s = entries.get(id); return s == null ? null : s.entry; }
    }

    public byte[] readBytes(String id) throws IOException {
        if (!isSafeId(id)) return null;
        StoredMedia s; synchronized (lock) { s = entries.get(id); }
        if (s == null) return null;
        if (s.file != null) return s.file.isFile() ? readFile(s.file) : null;
        return s.memoryBytes == null ? null : s.memoryBytes.clone();
    }

    public int size() { synchronized (lock) { return entries.size(); } }

    public void clear() {
        synchronized (lock) { for (StoredMedia s : entries.values()) deleteQuietly(s.file); entries.clear(); totalBytes = 0L; }
        File[] children = storageDir != null && storageDir.isDirectory() ? storageDir.listFiles() : null;
        if (children != null) for (File c : children) deleteQuietly(c);
    }

    public void close() { clear(); if (storageDir != null) deleteQuietly(storageDir); }

    public static String detectMimeType(byte[] b, String declaredMimeType) {
        if (b == null || b.length < 4) return null;
        if (b.length >= 8 && (b[0] & 0xFF) == 0x89 && b[1] == 'P' && b[2] == 'N' && b[3] == 'G' && b[4] == 0x0D && b[5] == 0x0A && b[6] == 0x1A && b[7] == 0x0A) return MIME_PNG;
        if ((b[0] & 0xFF) == 0xFF && (b[1] & 0xFF) == 0xD8 && (b[2] & 0xFF) == 0xFF) return MIME_JPEG;
        if (b.length >= 6 && b[0] == 'G' && b[1] == 'I' && b[2] == 'F' && b[3] == '8' && (b[4] == '7' || b[4] == '9') && b[5] == 'a') return MIME_GIF;
        if (b.length >= 12 && b[0] == 'R' && b[1] == 'I' && b[2] == 'F' && b[3] == 'F' && b[8] == 'W' && b[9] == 'E' && b[10] == 'B' && b[11] == 'P') return MIME_WEBP;
        return null;
    }

    public static String normalizeSupportedMimeType(String mime) {
        if (mime == null) return null;
        String n = mime.trim().toLowerCase(Locale.US); int semi = n.indexOf(';'); if (semi >= 0) n = n.substring(0, semi).trim();
        if ("image/png".equals(n)) return MIME_PNG;
        if ("image/jpeg".equals(n) || "image/jpg".equals(n)) return MIME_JPEG;
        return "image/webp".equals(n) ? MIME_WEBP : ("image/gif".equals(n) ? MIME_GIF : null);
    }

    public static String extensionForMimeType(String mime) {
        String n = normalizeSupportedMimeType(mime);
        return MIME_JPEG.equals(n) ? ".jpg" : (MIME_WEBP.equals(n) ? ".webp" : (MIME_GIF.equals(n) ? ".gif" : ".png"));
    }

    public static String sanitizeFileName(String raw, String mime, String fallbackStem) {
        String ext = extensionForMimeType(mime), stem = fallbackStem == null || fallbackStem.trim().isEmpty() ? "image" : fallbackStem;
        if (raw == null || raw.trim().isEmpty()) return stem + ext;
        String t = raw.trim(); int slash = Math.max(t.lastIndexOf('/'), t.lastIndexOf('\\')); if (slash >= 0) t = t.substring(slash + 1);
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < t.length() && b.length() < 96; i++) {
            char c = t.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9') || c == '-' || c == '_' || c == '.' || c == ' ') b.append(c);
        }
        String r = b.toString().trim(); while (r.startsWith(".")) r = r.substring(1).trim();
        if (r.isEmpty()) return stem + ext;
        String low = r.toLowerCase(Locale.US);
        return (low.endsWith(".png") || low.endsWith(".jpg") || low.endsWith(".jpeg") || low.endsWith(".webp") || low.endsWith(".gif")) ? r : r + ext;
    }

    public static boolean isSafeId(String id) {
        if (id == null || id.isEmpty() || id.length() > 96) return false;
        for (int i = 0; i < id.length(); i++) {
            char c = id.charAt(i);
            if (!((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9') || c == '-' || c == '_')) return false;
        }
        return true;
    }
    public static String sha256Hex(byte[] b) {
        if (b == null || b.length == 0) return "";
        try { return ClipboardSyncLoopbackAuth.hex(MessageDigest.getInstance("SHA-256").digest(b)); }
        catch (NoSuchAlgorithmException e) { return Integer.toHexString(Arrays.hashCode(b)); }
    }
    public static int[] parseDimensions(byte[] b, String mime) {
        if (b == null || mime == null) return new int[]{0, 0};
        if (MIME_PNG.equals(mime)) return b.length < 24 ? new int[]{0, 0} : sanitizeDims(readIntBe(b, 16), readIntBe(b, 20));
        if (MIME_GIF.equals(mime)) return b.length < 10 ? new int[]{0, 0} : sanitizeDims(u16Le(b, 6), u16Le(b, 8));
        return MIME_JPEG.equals(mime) ? parseJpegDims(b) : (MIME_WEBP.equals(mime) ? parseWebpDims(b) : new int[]{0, 0});
    }

    private static int[] parseJpegDims(byte[] b) {
        for (int off = 2; off + 4 <= b.length; ) {
            while (off < b.length && (b[off] & 0xFF) != 0xFF) off++;
            while (off < b.length && (b[off] & 0xFF) == 0xFF) off++;
            if (off >= b.length) break;
            int m = b[off++] & 0xFF;
            if (m == 0xD9 || m == 0xDA) break;
            if (m == 0x01 || (m >= 0xD0 && m <= 0xD8)) continue;
            if (off + 2 > b.length) break;
            int len = u16Be(b, off); if (len < 2 || off + len > b.length) break;
            if (((m >= 0xC0 && m <= 0xC3) || (m >= 0xC5 && m <= 0xC7) || (m >= 0xC9 && m <= 0xCB) || (m >= 0xCD && m <= 0xCF)) && len >= 7) {
                return sanitizeDims(u16Be(b, off + 5), u16Be(b, off + 3));
            }
            off += len;
        }
        return new int[]{0, 0};
    }

    private static int[] parseWebpDims(byte[] b) {
        if (b.length < 30) return new int[]{0, 0};
        String chunk = new String(b, 12, 4);
        if ("VP8X".equals(chunk)) return sanitizeDims(1 + u24Le(b, 24), 1 + u24Le(b, 27));
        if ("VP8 ".equals(chunk)) return sanitizeDims(u16Le(b, 26) & 0x3FFF, u16Le(b, 28) & 0x3FFF);
        if ("VP8L".equals(chunk) && (b[20] & 0xFF) == 0x2F) {
            int b0 = b[21] & 0xFF, b1 = b[22] & 0xFF, b2 = b[23] & 0xFF, b3 = b[24] & 0xFF;
            return sanitizeDims(1 + (((b1 & 0x3F) << 8) | b0), 1 + (((b3 & 0x0F) << 10) | (b2 << 2) | ((b1 & 0xC0) >> 6)));
        }
        return new int[]{0, 0};
    }

    private static int[] sanitizeDims(int w, int h) { return w > 0 && h > 0 && w <= 65_536 && h <= 65_536 ? new int[]{w, h} : new int[]{0, 0}; }
    private static int readIntBe(byte[] b, int o) { return ((b[o] & 0xFF) << 24) | ((b[o + 1] & 0xFF) << 16) | ((b[o + 2] & 0xFF) << 8) | (b[o + 3] & 0xFF); }
    private static int u16Be(byte[] b, int o) { return ((b[o] & 0xFF) << 8) | (b[o + 1] & 0xFF); }
    private static int u16Le(byte[] b, int o) { return (b[o] & 0xFF) | ((b[o + 1] & 0xFF) << 8); }
    private static int u24Le(byte[] b, int o) { return (b[o] & 0xFF) | ((b[o + 1] & 0xFF) << 8) | ((b[o + 2] & 0xFF) << 16); }

    private static byte[] readFile(File file) throws IOException {
        long len = file.length(); if (len <= 0 || len > MAX_IMAGE_BYTES) return null;
        byte[] out = new byte[(int) len];
        try (FileInputStream in = new FileInputStream(file)) {
            int off = 0, r; while (off < out.length && (r = in.read(out, off, out.length - off)) >= 0) off += r;
            return off == out.length ? out : null;
        }
    }

    private static void deleteQuietly(File f) { if (f != null) try { f.delete(); } catch (Throwable ignored) {} }

    private static final class StoredMedia {
        final MediaEntry entry; final File file; final byte[] memoryBytes;
        StoredMedia(MediaEntry entry, File file, byte[] memoryBytes) { this.entry = entry; this.file = file; this.memoryBytes = memoryBytes; }
    }
}
