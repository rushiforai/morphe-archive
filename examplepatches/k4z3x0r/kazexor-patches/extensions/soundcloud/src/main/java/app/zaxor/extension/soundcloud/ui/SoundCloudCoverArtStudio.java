// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/ui/SoundCloudCoverArtStudio.java
// Java / Android API 26+ / HD Album Cover Art Viewer & Zero-Permission MediaStore Saver for SoundCloud

package app.zaxor.extension.soundcloud.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.regex.Pattern;

import javax.net.ssl.HttpsURLConnection;

import app.zaxor.extension.soundcloud.SoundCloudAppLock;
import app.zaxor.extension.soundcloud.SoundCloudI18n;
import app.zaxor.extension.soundcloud.SoundCloudLogger;
import app.zaxor.extension.soundcloud.SoundCloudSettings;
import app.zaxor.extension.soundcloud.SoundCloudWaveVController;

/**
 * Displays and saves full-resolution public track cover artwork for SoundCloud.
 * Strictly enforces HTTPS + official SoundCloud public CDN allowlist, disabled cross-host redirects,
 * 16 MB download cap, two-pass decompression-bomb protection (<=8192 px / <=36 MP + inSampleSize),
 * magic-byte verification, atomic zero-permission MediaStore saving, and async offline Bitmap fallback.
 */
@SuppressWarnings("unused")
public final class SoundCloudCoverArtStudio {

    private static final int MAX_IMAGE_BYTES = 16 * 1024 * 1024;
    private static final int MAX_IMAGE_DIM = 8192;
    private static final long MAX_IMAGE_PIXELS = 36_000_000L;
    private static final int CONNECT_TIMEOUT_MS = 10_000;
    private static final int READ_TIMEOUT_MS = 12_000;

    private static final Pattern SIZE_SUFFIX_PATTERN = Pattern.compile(
            "-(?:large|t300x300|t200x200|badge|tiny|mini|small)(?=\\.(?:jpg|jpeg|png|webp)$)",
            Pattern.CASE_INSENSITIVE
    );

    private static final Set<String> ALLOWED_CDN_HOSTS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "i1.sndcdn.com",
            "i2.sndcdn.com",
            "i3.sndcdn.com",
            "i4.sndcdn.com",
            "a1.sndcdn.com"
    )));

    private static volatile Handler mainHandler;
    private static final ExecutorService IO_EXEC = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "ZaxorScCoverArt");
        t.setDaemon(true);
        return t;
    });

    private static final Object STATE_LOCK = new Object();
    private static String lastTitle = "";
    private static String lastArtist = "";
    private static String lastArtworkUrl;
    private static byte[] lastBitmapPngBytes;
    private static long trackGeneration;

    private SoundCloudCoverArtStudio() {
    }

    private static Handler mainHandler() {
        Handler h = mainHandler;
        if (h == null) {
            h = new Handler(Looper.getMainLooper());
            mainHandler = h;
        }
        return h;
    }

    /** Called from SoundCloudLyrics.onMediaMetadata when MediaService publishes track metadata & artwork. */
    public static void onMetadataUpdate(String title, String artist, String artUri, Bitmap artBitmap) {
        if (!SoundCloudSettings.isActive("hd_cover_art_saver")) return;
        String cleanTitle = title != null ? title.trim() : "";
        String cleanArtist = artist != null ? artist.trim() : "";
        String validatedUrl = isAllowedCoverArtUrl(artUri)
                ? SoundCloudWaveVController.rewriteArtworkUrlLive(artUri.trim())
                : null;

        final long gen;
        synchronized (STATE_LOCK) {
            boolean trackChanged = !cleanTitle.isEmpty()
                    && (!cleanTitle.equals(lastTitle) || !cleanArtist.equals(lastArtist));
            if (trackChanged) {
                trackGeneration++;
                lastTitle = cleanTitle;
                lastArtist = cleanArtist;
                lastArtworkUrl = validatedUrl;
                lastBitmapPngBytes = null;
            } else {
                if (!cleanTitle.isEmpty()) lastTitle = cleanTitle;
                if (!cleanArtist.isEmpty()) lastArtist = cleanArtist;
                if (validatedUrl != null) {
                    lastArtworkUrl = validatedUrl;
                    lastBitmapPngBytes = null;
                }
            }
            gen = trackGeneration;
        }

        // Only encode fallback Bitmap asynchronously on IO_EXEC when no allowlisted CDN URL is available
        if (validatedUrl == null && artBitmap != null && !artBitmap.isRecycled()) {
            try {
                int w = artBitmap.getWidth();
                int h = artBitmap.getHeight();
                if (w > 0 && h > 0 && w <= 4096 && h <= 4096) {
                    Bitmap.Config cfg = artBitmap.getConfig() != null ? artBitmap.getConfig() : Bitmap.Config.ARGB_8888;
                    final Bitmap copy = artBitmap.copy(cfg, false);
                    if (copy != null) {
                        IO_EXEC.execute(() -> {
                            try {
                                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                                if (copy.compress(Bitmap.CompressFormat.PNG, 100, baos)
                                        && baos.size() <= MAX_IMAGE_BYTES) {
                                    byte[] bytes = baos.toByteArray();
                                    synchronized (STATE_LOCK) {
                                        if (trackGeneration == gen && lastArtworkUrl == null) {
                                            lastBitmapPngBytes = bytes;
                                        }
                                    }
                                }
                            } catch (Throwable ignored) {
                            } finally {
                                try {
                                    copy.recycle();
                                } catch (Throwable ignored) {
                                }
                            }
                        });
                    }
                }
            } catch (Throwable ignored) {
            }
        }
    }

    /** Upgrades SoundCloud thumbnail URLs (-large / -t300x300 / -badge) to -t500x500 while preserving strict allowlist. */
    public static String upgradeToHdUrl(String raw) {
        if (!isAllowedCoverArtUrl(raw)) return null;
        String trimmed = raw.trim();
        String upgraded = SIZE_SUFFIX_PATTERN.matcher(trimmed).replaceFirst("-t500x500");
        return isAllowedCoverArtUrl(upgraded) ? upgraded : trimmed;
    }

    /** Strict SSRF-safe HTTPS allowlist for official SoundCloud public cover-art CDNs only. */
    public static boolean isAllowedCoverArtUrl(String url) {
        if (url == null || url.isEmpty() || url.length() > 1024) return false;
        for (int i = 0; i < url.length(); i++) {
            char c = url.charAt(i);
            if (c <= 0x20 || c >= 0x7F) return false;
        }
        try {
            URI uri = URI.create(url);
            if (!"https".equalsIgnoreCase(uri.getScheme())) return false;
            if (uri.getRawUserInfo() != null || uri.getFragment() != null) return false;
            int port = uri.getPort();
            if (port != -1 && port != 443) return false;
            String host = uri.getHost();
            if (host == null) return false;
            String lowerHost = host.toLowerCase(Locale.ROOT);
            if (!ALLOWED_CDN_HOSTS.contains(lowerHost)) return false;
            String rawAuthority = uri.getRawAuthority();
            if (rawAuthority == null) return false;
            String lowerAuth = rawAuthority.toLowerCase(Locale.ROOT);
            if (!lowerAuth.equals(lowerHost) && !lowerAuth.equals(lowerHost + ":443")) return false;
            String rawPath = uri.getRawPath();
            return rawPath != null && rawPath.length() > 1 && rawPath.startsWith("/");
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Validates JPEG, PNG, or WebP magic headers and returns verified MIME type (or null). */
    public static String detectImageMimeType(byte[] data) {
        if (data == null || data.length < 12) return null;
        int b0 = data[0] & 0xFF;
        int b1 = data[1] & 0xFF;
        int b2 = data[2] & 0xFF;
        int b3 = data[3] & 0xFF;
        if (b0 == 0xFF && b1 == 0xD8 && b2 == 0xFF) return "image/jpeg";
        if (b0 == 0x89 && b1 == 'P' && b2 == 'N' && b3 == 'G') return "image/png";
        if (b0 == 'R' && b1 == 'I' && b2 == 'F' && b3 == 'F'
                && (data[8] & 0xFF) == 'W' && (data[9] & 0xFF) == 'E'
                && (data[10] & 0xFF) == 'B' && (data[11] & 0xFF) == 'P') {
            return "image/webp";
        }
        return null;
    }

    public static String sanitizeFilename(String title, String ext) {
        String safeExt = "jpg";
        if ("png".equalsIgnoreCase(ext)) safeExt = "png";
        else if ("webp".equalsIgnoreCase(ext)) safeExt = "webp";
        String base = (title == null ? "" : title).replaceAll("[^a-zA-Z0-9_-]+", "_");
        base = base.replaceAll("_+", "_").replaceAll("^_+|_+$", "");
        if (base.isEmpty()) base = "soundcloud_cover";
        if (base.length() > 48) base = base.substring(0, 48);
        return "SoundCloudX0R_" + base + "_" + (System.currentTimeMillis() / 1000L) + "." + safeExt;
    }

    public static String getLastArtworkUrlForTesting() {
        synchronized (STATE_LOCK) {
            return lastArtworkUrl;
        }
    }

    public static String getSummary() {
        if (!SoundCloudSettings.isActive("hd_cover_art_saver")) {
            return SoundCloudI18n.t("Off", "Tắt");
        }
        synchronized (STATE_LOCK) {
            if (lastTitle != null && !lastTitle.isEmpty()) {
                return lastTitle.length() > 20 ? lastTitle.substring(0, 19) + "…" : lastTitle;
            }
        }
        return SoundCloudI18n.t("Ready", "Sẵn sàng");
    }

    private static byte[] fetchCoverBytes(String httpsUrl) throws Exception {
        if (!isAllowedCoverArtUrl(httpsUrl)) {
            throw new SecurityException("Disallowed cover-art host");
        }
        URL parsedUrl = new URL(httpsUrl);
        if (!"https".equalsIgnoreCase(parsedUrl.getProtocol())
                || parsedUrl.getUserInfo() != null
                || (parsedUrl.getPort() != -1 && parsedUrl.getPort() != 443)
                || parsedUrl.getHost() == null
                || !ALLOWED_CDN_HOSTS.contains(parsedUrl.getHost().toLowerCase(Locale.ROOT))) {
            throw new SecurityException("URL validation mismatch");
        }
        HttpURLConnection conn = (HttpURLConnection) parsedUrl.openConnection();
        if (!(conn instanceof HttpsURLConnection)) {
            conn.disconnect();
            throw new SecurityException("Non-HTTPS connection rejected");
        }
        conn.setInstanceFollowRedirects(false);
        conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
        conn.setReadTimeout(READ_TIMEOUT_MS);
        conn.setRequestMethod("GET");
        try {
            int code = conn.getResponseCode();
            if (code != 200) throw new IllegalStateException("HTTP " + code);
            URL finalUrl = conn.getURL();
            if (finalUrl == null || !isAllowedCoverArtUrl(finalUrl.toString())) {
                throw new SecurityException("Unexpected redirect/target URL");
            }
            long contentLen = conn.getContentLengthLong();
            if (contentLen > MAX_IMAGE_BYTES) {
                throw new IllegalStateException("Content-Length exceeds 16 MB cap");
            }
            try (InputStream in = conn.getInputStream();
                 ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                byte[] buf = new byte[16384];
                int n;
                int total = 0;
                while ((n = in.read(buf)) != -1) {
                    if (n == 0) continue;
                    total += n;
                    if (total > MAX_IMAGE_BYTES) throw new IllegalStateException("Image exceeds 16 MB cap");
                    out.write(buf, 0, n);
                }
                byte[] bytes = out.toByteArray();
                if (detectImageMimeType(bytes) == null) {
                    throw new IllegalStateException("Unsupported image header");
                }
                return bytes;
            }
        } finally {
            conn.disconnect();
        }
    }

    private static Bitmap safeDecodePreview(byte[] bytes, int targetPx) {
        if (bytes == null || bytes.length < 12) return null;
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeByteArray(bytes, 0, bytes.length, bounds);
        int w = bounds.outWidth;
        int h = bounds.outHeight;
        if (w <= 0 || h <= 0 || w > MAX_IMAGE_DIM || h > MAX_IMAGE_DIM || ((long) w * (long) h) > MAX_IMAGE_PIXELS) {
            return null;
        }
        int sample = 1;
        int maxSide = Math.max(w, h);
        while ((maxSide / (sample * 2)) >= targetPx) {
            sample *= 2;
        }
        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inSampleSize = sample;
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.length, opts);
    }

    private static boolean saveImageBytes(Context appCtx, byte[] bytes, String title) {
        if (appCtx == null || bytes == null) return false;
        String mime = detectImageMimeType(bytes);
        if (mime == null) return false;
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeByteArray(bytes, 0, bytes.length, bounds);
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0
                || bounds.outWidth > MAX_IMAGE_DIM || bounds.outHeight > MAX_IMAGE_DIM
                || ((long) bounds.outWidth * (long) bounds.outHeight) > MAX_IMAGE_PIXELS) {
            return false;
        }
        String ext = "image/png".equals(mime) ? "png" : ("image/webp".equals(mime) ? "webp" : "jpg");
        String name = sanitizeFilename(title, ext);
        if (Build.VERSION.SDK_INT >= 29) {
            ContentResolver cr = appCtx.getContentResolver();
            Uri insertedUri = null;
            boolean committed = false;
            try {
                ContentValues cv = new ContentValues();
                cv.put(MediaStore.Images.Media.DISPLAY_NAME, name);
                cv.put(MediaStore.Images.Media.MIME_TYPE, mime);
                cv.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/SoundCloud X0R");
                cv.put(MediaStore.Images.Media.IS_PENDING, 1);
                insertedUri = cr.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, cv);
                if (insertedUri == null) return false;
                try (OutputStream os = cr.openOutputStream(insertedUri)) {
                    if (os == null) return false;
                    os.write(bytes);
                    os.flush();
                }
                ContentValues done = new ContentValues();
                done.put(MediaStore.Images.Media.IS_PENDING, 0);
                cr.update(insertedUri, done, null, null);
                committed = true;
                return true;
            } catch (Throwable e) {
                SoundCloudLogger.warn("HD cover art MediaStore save failed", e);
                return false;
            } finally {
                if (!committed && insertedUri != null) {
                    try {
                        cr.delete(insertedUri, null, null);
                    } catch (Throwable ignored) {
                    }
                }
            }
        }
        File outFile = null;
        boolean written = false;
        try {
            File dir = appCtx.getExternalFilesDir(Environment.DIRECTORY_PICTURES);
            if (dir == null) dir = appCtx.getFilesDir();
            File outDir = new File(dir, "SoundCloudX0R");
            if (!outDir.exists() && !outDir.mkdirs()) return false;
            outFile = new File(outDir, name);
            String canonicalDir = outDir.getCanonicalPath();
            String canonicalOut = outFile.getCanonicalPath();
            if (!canonicalOut.startsWith(canonicalDir + File.separator)) return false;
            try (FileOutputStream fos = new FileOutputStream(outFile)) {
                fos.write(bytes);
                fos.flush();
            }
            written = true;
            return true;
        } catch (Throwable e) {
            SoundCloudLogger.warn("HD cover art file save failed", e);
            return false;
        } finally {
            if (!written && outFile != null && outFile.exists()) {
                try {
                    //noinspection ResultOfMethodCallIgnored
                    outFile.delete();
                } catch (Throwable ignored) {
                }
            }
        }
    }

    public static void showDialog(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (SoundCloudAppLock.isLocked()) return;
        if (!SoundCloudSettings.isActive("hd_cover_art_saver")) {
            Toast.makeText(activity, SoundCloudI18n.t("Enable HD Cover Art Studio in SoundCloud X0R first",
                    "Hãy bật Xem & lưu ảnh bìa HD trong SoundCloud X0R trước"), Toast.LENGTH_SHORT).show();
            return;
        }
        final Context appCtx = activity.getApplicationContext();
        final float d = activity.getResources().getDisplayMetrics().density;
        final String title;
        final String artist;
        final String origUrl;
        final String hdUrl;
        final byte[] fallbackBytes;
        synchronized (STATE_LOCK) {
            title = lastTitle;
            artist = lastArtist;
            origUrl = lastArtworkUrl;
            hdUrl = SoundCloudWaveVController.rewriteArtworkUrlLive(upgradeToHdUrl(origUrl));
            fallbackBytes = lastBitmapPngBytes;
        }

        LinearLayout body = new LinearLayout(activity);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setGravity(Gravity.CENTER_HORIZONTAL);
        body.setPadding(Math.round(16 * d), Math.round(12 * d), Math.round(16 * d), Math.round(12 * d));

        TextView header = new TextView(activity);
        header.setGravity(Gravity.CENTER);
        header.setTypeface(Typeface.DEFAULT_BOLD);
        header.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        header.setText(!title.isEmpty()
                ? title + (!artist.isEmpty() ? "\n" + artist : "")
                : SoundCloudI18n.t("Play a track to preview & save its HD cover art",
                        "Hãy phát một bài hát để xem và lưu ảnh bìa HD"));
        body.addView(header);

        ImageView preview = new ImageView(activity);
        int sizePx = Math.round(240 * d);
        LinearLayout.LayoutParams imgLp = new LinearLayout.LayoutParams(sizePx, sizePx);
        imgLp.topMargin = Math.round(12 * d);
        preview.setScaleType(ImageView.ScaleType.CENTER_CROP);
        GradientDrawable phBg = new GradientDrawable();
        phBg.setColor(0xFF202026);
        phBg.setCornerRadius(14 * d);
        preview.setBackground(phBg);
        body.addView(preview, imgLp);

        TextView status = new TextView(activity);
        status.setGravity(Gravity.CENTER);
        status.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        status.setPadding(0, Math.round(8 * d), 0, Math.round(8 * d));
        body.addView(status);

        AtomicReference<byte[]> loadedBytes = new AtomicReference<>(hdUrl == null ? fallbackBytes : null);
        AtomicBoolean fetchComplete = new AtomicBoolean(hdUrl == null);

        final AlertDialog dlg = new AlertDialog.Builder(activity)
                .setTitle(SoundCloudI18n.t("HD Cover Art Studio", "Ảnh bìa HD (Lưu vào thư viện)"))
                .setView(body)
                .setPositiveButton(SoundCloudI18n.t("Save HD", "Lưu ảnh HD"), (dialog, w) -> {
                    if (SoundCloudAppLock.isLocked()) return;
                    if (!fetchComplete.get()) {
                        Toast.makeText(appCtx, SoundCloudI18n.t("Still loading HD artwork — please try again in a moment",
                                "Đang tải ảnh bìa HD — vui lòng thử lại sau giây lát"), Toast.LENGTH_SHORT).show();
                        return;
                    }
                    byte[] data = loadedBytes.get();
                    if (data == null) {
                        Toast.makeText(appCtx, SoundCloudI18n.t("No artwork ready to save",
                                "Chưa có ảnh bìa để lưu"), Toast.LENGTH_SHORT).show();
                        return;
                    }
                    IO_EXEC.execute(() -> {
                        boolean ok = saveImageBytes(appCtx, data, title);
                        String okMsg = Build.VERSION.SDK_INT >= 29
                                ? SoundCloudI18n.t("Saved cover art to Pictures/SoundCloud X0R",
                                        "Đã lưu ảnh bìa vào Pictures/SoundCloud X0R")
                                : SoundCloudI18n.t("Saved cover art to app Pictures/SoundCloudX0R",
                                        "Đã lưu ảnh bìa vào thư mục ảnh ứng dụng SoundCloudX0R");
                        mainHandler().post(() -> Toast.makeText(appCtx, ok
                                ? okMsg
                                : SoundCloudI18n.t("Failed to save cover art", "Lưu ảnh bìa thất bại"),
                                Toast.LENGTH_SHORT).show());
                    });
                })
                .setNegativeButton(SoundCloudI18n.t("Close", "Đóng"), null)
                .create();
        SoundCloudAppLock.secureAndTrackDialog(dlg);

        if (hdUrl == null && fallbackBytes == null) {
            status.setText(SoundCloudI18n.t("No artwork captured yet — start playback first.",
                    "Chưa có ảnh bìa — hãy mở phát một bài hát trước."));
        } else if (hdUrl != null) {
            status.setText(SoundCloudI18n.t("Loading HD artwork from SoundCloud CDN…",
                    "Đang tải ảnh bìa HD từ máy chủ ảnh SoundCloud…"));
            IO_EXEC.execute(() -> {
                byte[] data = null;
                try {
                    data = fetchCoverBytes(hdUrl);
                } catch (Throwable firstErr) {
                    if (origUrl != null && !origUrl.equals(hdUrl)) {
                        try {
                            data = fetchCoverBytes(origUrl);
                        } catch (Throwable ignored) {
                        }
                    }
                }
                if (data == null) data = fallbackBytes;
                final byte[] finalData = data;
                final Bitmap bmp = finalData != null ? safeDecodePreview(finalData, sizePx) : null;
                loadedBytes.set(finalData);
                fetchComplete.set(true);
                mainHandler().post(() -> {
                    if (!dlg.isShowing() || activity.isFinishing() || activity.isDestroyed()) {
                        if (bmp != null && !bmp.isRecycled()) bmp.recycle();
                        return;
                    }
                    if (finalData != null && bmp != null) {
                        try {
                            preview.setImageBitmap(bmp);
                            status.setText(SoundCloudI18n.t(
                                    "Ready · " + Math.max(1, finalData.length / 1024) + " KB · Tap Save HD",
                                    "Sẵn sàng · " + Math.max(1, finalData.length / 1024) + " KB · Chạm Lưu ảnh HD"));
                        } catch (Throwable ignored) {
                            if (!bmp.isRecycled()) bmp.recycle();
                        }
                    } else {
                        if (bmp != null && !bmp.isRecycled()) bmp.recycle();
                        status.setText(SoundCloudI18n.t("Unable to load cover artwork right now.",
                                "Không thể tải ảnh bìa lúc này."));
                    }
                });
            });
        } else {
            Bitmap bmp = safeDecodePreview(fallbackBytes, sizePx);
            if (bmp != null) {
                try {
                    preview.setImageBitmap(bmp);
                    status.setText(SoundCloudI18n.t(
                            "Captured from player · " + Math.max(1, fallbackBytes.length / 1024) + " KB",
                            "Đã thu từ trình phát · " + Math.max(1, fallbackBytes.length / 1024) + " KB"));
                } catch (Throwable ignored) {
                    if (!bmp.isRecycled()) bmp.recycle();
                }
            }
        }

        dlg.show();
    }

    public static void resetForTesting() {
        synchronized (STATE_LOCK) {
            lastTitle = "";
            lastArtist = "";
            lastArtworkUrl = null;
            lastBitmapPngBytes = null;
            trackGeneration = 0L;
        }
    }
}
