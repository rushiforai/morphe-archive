/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.media;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.zaxor.extension.zalo.buglog.Hits;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.chat.MessageMenuRegistry;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;

/**
 * Exports chat Stickers and GIFs directly from Zalo's message long-press menu into
 * Pictures/ZaloStickers via MediaStore, auto-detecting GIF / WebP / PNG / JPEG magic bytes.
 */
public final class StickerSaver {
    private static final String TAG = "StickerSaver";
    public static final int MENU_ITEM_ID = 0x5A585354; // "ZXST"
    private static final int MAX_DOWNLOAD_BYTES = 15 * 1024 * 1024;
    private static final int CONNECT_TIMEOUT_MS = 6000;
    private static final int READ_TIMEOUT_MS = 10000;

    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "zaxor-sticker-save");
        t.setDaemon(true);
        return t;
    });

    private StickerSaver() { }

    public static boolean isEnabled(Context context) {
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.SAVE_STICKER_GIF, true);
    }

    /** Allowed HTTPS host suffixes for remote sticker/GIF asset download (SSRF defense). */
    public static boolean isAllowedAssetUrl(String url) {
        if (url == null) return false;
        String trimmed = url.trim();
        if (trimmed.isEmpty() || trimmed.indexOf('\\') >= 0) return false;
        for (int i = 0; i < trimmed.length(); i++) {
            char c = trimmed.charAt(i);
            if (c <= 0x20 || c == 0x7F) return false;
        }
        try {
            URI uri = new URI(trimmed);
            if (!"https".equalsIgnoreCase(uri.getScheme())) return false;
            if (uri.getRawUserInfo() != null) return false;
            int port = uri.getPort();
            if (port != -1 && port != 443) return false;
            String host = uri.getHost();
            if (host == null || host.isEmpty() || !host.matches("[A-Za-z0-9.-]+")) return false;
            host = host.toLowerCase(Locale.ROOT);
            return host.endsWith(".zadn.vn") || host.endsWith(".zdn.vn")
                || host.endsWith(".zaloapp.com") || host.endsWith(".zalo.me")
                || host.endsWith(".giphy.com") || host.endsWith(".tenor.com");
        } catch (Exception ignored) {
            return false;
        }
    }

    /** Strictly detects image format from magic bytes only; returns {@code null} for non-image payloads. */
    public static String detectMagicExtension(byte[] data) {
        if (data == null || data.length < 4) return null;
        if (data.length >= 6 && data[0] == 'G' && data[1] == 'I' && data[2] == 'F' && data[3] == '8') return "gif";
        if (data.length >= 12 && data[0] == 'R' && data[1] == 'I' && data[2] == 'F' && data[3] == 'F'
                && data[8] == 'W' && data[9] == 'E' && data[10] == 'B' && data[11] == 'P') return "webp";
        if (data.length >= 8 && (data[0] & 0xFF) == 0x89 && data[1] == 'P' && data[2] == 'N' && data[3] == 'G') return "png";
        if ((data[0] & 0xFF) == 0xFF && (data[1] & 0xFF) == 0xD8 && (data[2] & 0xFF) == 0xFF) return "jpg";
        return null;
    }

    /** Detects image format from magic bytes with optional filename fallback (unit-tested directly). */
    public static String detectExtensionFromBytes(byte[] data, String fallbackName) {
        String magic = detectMagicExtension(data);
        if (magic != null) return magic;
        if (fallbackName != null) {
            String lower = fallbackName.toLowerCase(Locale.ROOT);
            if (lower.contains(".gif")) return "gif";
            if (lower.contains(".webp")) return "webp";
            if (lower.contains(".jpg") || lower.contains(".jpeg")) return "jpg";
        }
        return "png";
    }

    public static String mimeForExt(String ext) {
        if ("gif".equals(ext)) return "image/gif";
        if ("webp".equals(ext)) return "image/webp";
        if ("jpg".equals(ext)) return "image/jpeg";
        return "image/png";
    }

    /** Extracts a local cached sticker/GIF file path or allowlisted CDN URL from a Zalo message. */
    public static String resolveStickerOrGifSource(Object message) {
        if (message == null) return null;
        // 1. Check Zalo's local media path first.
        String local = MessageMenuRegistry.extractLocalMediaPath(message);
        if (isVisualMediaPath(local)) return local;

        // 2. Inspect rich attachment (F1: Lcg4 GIF / Lzf4 media) for URL or local path.
        Object attach = readFieldObject(message, "F1");
        if (attach != null) {
            String found = scanObjectForMediaSource(attach);
            if (found != null) return found;
        }
        // 3. Check message's own URL/path fields (h, g, j).
        for (String name : new String[] { "j", "h", "g", "i" }) {
            Object val = readFieldObject(message, name);
            if (val instanceof String) {
                String s = ((String) val).trim();
                if (isVisualMediaPath(s) || isAllowedAssetUrl(s)) return s;
            }
        }
        return null;
    }

    /** Rejects private app preference/database/vault paths even under path-traversal inputs. */
    public static boolean isSafeCanonicalLocalPath(String canonicalPath) {
        if (canonicalPath == null || canonicalPath.isEmpty() || canonicalPath.indexOf('\0') >= 0) return false;
        String norm = canonicalPath.replace('\\', '/').toLowerCase(Locale.ROOT);
        if (norm.contains("/../") || norm.endsWith("/..")) return false;
        if (norm.contains("/shared_prefs/") || norm.contains("/databases/")
                || norm.contains("/no_backup/") || norm.contains("/code_cache/")
                || norm.contains("/app_webview/") || norm.contains("/lib/")) {
            return false;
        }
        int slash = norm.lastIndexOf('/');
        String fileName = slash >= 0 ? norm.substring(slash + 1) : norm;
        if (fileName.startsWith("zaxor_") || fileName.startsWith("zaxor-") || fileName.startsWith("zaxor.")) {
            return false;
        }
        return true;
    }

    private static boolean isInsideAllowedRoots(Context context, File canonicalFile) {
        if (canonicalFile == null) return false;
        String path = canonicalFile.getPath();
        if (!isSafeCanonicalLocalPath(path)) return false;
        if (context == null) return true;
        String norm = path.replace('\\', '/');
        if (norm.startsWith("/storage/") || norm.startsWith("/sdcard/")) return true;
        File[] roots = new File[] {
            context.getCacheDir(),
            context.getExternalCacheDir(),
            context.getExternalFilesDir(null),
            context.getFilesDir(),
        };
        for (File root : roots) {
            if (root == null) continue;
            try {
                String rootCanon = root.getCanonicalPath();
                if (path.startsWith(rootCanon + File.separator)) return true;
            } catch (Exception ignored) { }
        }
        return false;
    }

    private static boolean isVisualMediaPath(String s) {
        if (s == null || s.isEmpty()) return false;
        String lowerRaw = s.toLowerCase(Locale.ROOT);
        if (lowerRaw.startsWith("http://") || lowerRaw.startsWith("https://")) return false;
        try {
            File canonical = new File(s).getCanonicalFile();
            if (!canonical.isFile() || canonical.length() <= 0L || canonical.length() > MAX_DOWNLOAD_BYTES) return false;
            String canonPath = canonical.getPath();
            if (!isSafeCanonicalLocalPath(canonPath)) return false;
            String lower = canonPath.toLowerCase(Locale.ROOT);
            return lower.endsWith(".gif") || lower.endsWith(".webp") || lower.endsWith(".png")
                || lower.endsWith(".jpg") || lower.endsWith(".jpeg")
                || lower.contains("/sticker") || lower.contains("/gif");
        } catch (Exception ignored) {
            return false;
        }
    }

    private static String scanObjectForMediaSource(Object obj) {
        String bestUrl = null;
        for (Class<?> c = obj.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                if (f.getType() != String.class) continue;
                try {
                    f.setAccessible(true);
                    Object v = f.get(obj);
                    if (!(v instanceof String)) continue;
                    String s = ((String) v).trim();
                    if (s.isEmpty()) continue;
                    if (isVisualMediaPath(s)) return s;
                    if (isAllowedAssetUrl(s)) {
                        String lower = s.toLowerCase(Locale.ROOT);
                        if (lower.contains(".gif") || lower.contains(".webp") || lower.contains(".png") || lower.contains("sticker")) {
                            return s;
                        }
                        if (bestUrl == null) bestUrl = s;
                    }
                } catch (Throwable ignored) { }
            }
        }
        return bestUrl;
    }

    public static boolean isStickerOrGifMessage(Object message) {
        if (message == null) return false;
        int type = MessageMenuRegistry.extractMessageType(message);
        // Fast O(1) type check on UI thread — avoid File.isFile() and reflection scans for plain text/photos.
        if (type == 5 || type == 11 || type == 12 || type == 13 || type == 14 || type == 15 || type == 33) {
            return true;
        }
        Object attach = readFieldObject(message, "F1");
        return attach != null && "cg4".equals(attach.getClass().getSimpleName());
    }

    public static void registerMessageMenu() {
        MessageMenuRegistry.register(new MessageMenuRegistry.Contributor() {
            @Override
            public void appendItems(List<Object> items, Object menuView, Context context, Object message, Object chatSession) {
                if (!isEnabled(context)) return;
                if (!isStickerOrGifMessage(message)) return;
                try {
                    boolean vi = ZaloEnv.isVietnamese(Patch.SAVE_STICKER_GIF, context);
                    int icon = MessageMenuRegistry.resolveDrawableId(context,
                        "zds_ic_download_line_24", "zds_ic_save_line_24", "zds_ic_photo_line_24");
                    items.add(MessageMenuRegistry.createItem(menuView, MENU_ITEM_ID,
                        vi ? "Lưu Sticker / GIF" : "Save Sticker / GIF", icon));
                } catch (Exception failure) {
                    ZaxorLog.swallowedOnce(Patch.SAVE_STICKER_GIF, TAG, "append sticker save item failed", failure);
                }
            }

            @Override
            public boolean handleClick(int itemId, Object menuView, Context context, Object message, Object chatSession) {
                if (itemId != MENU_ITEM_ID) return false;
                if (context != null) {
                    String source = resolveStickerOrGifSource(message);
                    saveAsync(context.getApplicationContext(), source);
                }
                return true;
            }
        });
    }

    public static void saveAsync(Context appContext, String source) {
        boolean vi = ZaloEnv.isVietnamese(Patch.SAVE_STICKER_GIF, appContext);
        Handler main = new Handler(Looper.getMainLooper());
        if (source == null || source.isEmpty()) {
            main.post(() -> Toast.makeText(appContext,
                vi ? "Không tìm thấy dữ liệu Sticker / GIF" : "Sticker / GIF asset unavailable",
                Toast.LENGTH_SHORT).show());
            return;
        }
        EXECUTOR.execute(() -> {
            byte[] data = loadAssetBytes(appContext, source);
            String ext = detectMagicExtension(data);
            if (data == null || data.length == 0 || ext == null) {
                main.post(() -> Toast.makeText(appContext,
                    vi ? "Không thể tải Sticker / GIF hợp lệ" : "Could not load a valid Sticker / GIF",
                    Toast.LENGTH_SHORT).show());
                return;
            }
            String mime = mimeForExt(ext);
            String stamp = new SimpleDateFormat("yyyyMMdd_HHmmss_SSS", Locale.US).format(new Date());
            String fileName = "ZaloSticker_" + stamp + "." + ext;
            boolean ok = writeToPictures(appContext, data, fileName, mime);
            if (ok) Hits.saveStickerGif();
            main.post(() -> Toast.makeText(appContext,
                ok
                    ? (vi ? "Đã lưu vào Pictures/ZaloStickers/" + fileName : "Saved to Pictures/ZaloStickers/" + fileName)
                    : (vi ? "Không thể lưu vào thư viện ảnh" : "Failed to save to gallery"),
                Toast.LENGTH_LONG).show());
        });
    }

    private static byte[] loadAssetBytes(Context appContext, String source) {
        if (source == null) return null;
        String trimmed = source.trim();
        if (trimmed.toLowerCase(Locale.ROOT).startsWith("https://")) {
            String currentUrl = trimmed;
            for (int hop = 0; hop <= 2; hop++) {
                if (!isAllowedAssetUrl(currentUrl)) return null;
                HttpURLConnection conn = null;
                try {
                    URI baseUri = new URI(currentUrl);
                    URL url = baseUri.toURL();
                    conn = (HttpURLConnection) url.openConnection();
                    conn.setRequestMethod("GET");
                    conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
                    conn.setReadTimeout(READ_TIMEOUT_MS);
                    conn.setInstanceFollowRedirects(false);
                    int code = conn.getResponseCode();
                    if (code == 301 || code == 302 || code == 303 || code == 307 || code == 308) {
                        String loc = conn.getHeaderField("Location");
                        if (loc == null || loc.trim().isEmpty()) return null;
                        currentUrl = baseUri.resolve(loc.trim()).toString();
                        continue;
                    }
                    if (code != 200) return null;
                    try (InputStream in = conn.getInputStream()) {
                        return readBounded(in, MAX_DOWNLOAD_BYTES);
                    }
                } catch (Exception failure) {
                    ZaxorLog.w(Patch.SAVE_STICKER_GIF, TAG, "CDN fetch failed: " + failure.getClass().getSimpleName());
                    return null;
                } finally {
                    if (conn != null) conn.disconnect();
                }
            }
            return null;
        }
        try {
            File canonical = new File(trimmed).getCanonicalFile();
            if (!canonical.isFile() || canonical.length() <= 0L || canonical.length() > MAX_DOWNLOAD_BYTES) return null;
            if (!isInsideAllowedRoots(appContext, canonical)) return null;
            try (InputStream in = new FileInputStream(canonical)) {
                return readBounded(in, MAX_DOWNLOAD_BYTES);
            }
        } catch (Exception ignored) {
            return null;
        }
    }

    private static byte[] readBounded(InputStream in, int maxBytes) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[16384];
        int total = 0;
        int n;
        while ((n = in.read(buf)) >= 0) {
            if (n == 0) continue;
            total += n;
            if (total > maxBytes) return null;
            out.write(buf, 0, n);
        }
        return out.toByteArray();
    }

    private static boolean writeToPictures(Context context, byte[] data, String fileName, String mime) {
        try {
            if (Build.VERSION.SDK_INT >= 29) {
                ContentResolver cr = context.getContentResolver();
                ContentValues values = new ContentValues();
                values.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
                values.put(MediaStore.MediaColumns.MIME_TYPE, mime);
                values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/ZaloStickers");
                values.put(MediaStore.MediaColumns.IS_PENDING, 1);
                Uri uri = cr.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
                if (uri == null) return false;
                boolean ok = false;
                try (OutputStream out = cr.openOutputStream(uri)) {
                    if (out != null) {
                        out.write(data);
                        ok = true;
                    }
                } finally {
                    if (ok) {
                        ContentValues done = new ContentValues();
                        done.put(MediaStore.MediaColumns.IS_PENDING, 0);
                        cr.update(uri, done, null, null);
                    } else {
                        cr.delete(uri, null, null);
                    }
                }
                return ok;
            }
            File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "ZaloStickers");
            if (!dir.isDirectory() && !dir.mkdirs()) return false;
            File out = new File(dir, fileName);
            try (FileOutputStream os = new FileOutputStream(out)) {
                os.write(data);
            }
            return out.isFile() && out.length() > 0L;
        } catch (Exception failure) {
            ZaxorLog.e(Patch.SAVE_STICKER_GIF, TAG, "save sticker failed", failure);
            return false;
        }
    }

    private static Object readFieldObject(Object obj, String fieldName) {
        for (Class<?> c = obj.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                Field f = c.getDeclaredField(fieldName);
                f.setAccessible(true);
                return f.get(obj);
            } catch (NoSuchFieldException ignored) {
            } catch (Throwable ignored) {
                return null;
            }
        }
        return null;
    }
}
