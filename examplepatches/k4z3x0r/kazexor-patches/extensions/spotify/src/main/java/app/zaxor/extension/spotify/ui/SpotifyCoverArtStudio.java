// extensions/spotify/src/main/java/app/zaxor/extension/spotify/ui/SpotifyCoverArtStudio.java
// Java / Android API 26+ / HD Album Cover Art Viewer & Zero-Permission MediaStore Saver

package app.zaxor.extension.spotify.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipDescription;
import android.content.ClipboardManager;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.os.PersistableBundle;
import android.provider.MediaStore;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup;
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
import java.util.concurrent.atomic.AtomicReference;

import javax.net.ssl.HttpsURLConnection;

import app.zaxor.extension.spotify.SpotifyI18n;
import app.zaxor.extension.spotify.SpotifyLogger;
import app.zaxor.extension.spotify.SpotifySettings;
import app.zaxor.extension.spotify.playback.SpotifyEsperanto;
import app.zaxor.extension.spotify.playback.SpotifyPlayerBridge;

/**
 * Displays and saves full-resolution public album cover artwork for the active track.
 * Strictly enforces HTTPS + official Spotify CDN allowlist, disabled cross-host redirects,
 * 16 MB download cap, two-pass decompression-bomb protection (<=8192 px / <=36 MP + inSampleSize),
 * magic-byte verification, and atomic zero-permission MediaStore saving.
 */
@SuppressWarnings("unused")
public final class SpotifyCoverArtStudio {

    private static final int MAX_IMAGE_BYTES = 16 * 1024 * 1024;
    private static final int MAX_IMAGE_DIM = 8192;
    private static final long MAX_IMAGE_PIXELS = 36_000_000L;
    private static final int CONNECT_TIMEOUT_MS = 10_000;
    private static final int READ_TIMEOUT_MS = 12_000;
    private static final String EXTRA_IS_SENSITIVE = "android.content.extra.IS_SENSITIVE";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService IO_EXEC = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "ZaxorCoverArt");
        t.setDaemon(true);
        return t;
    });

    private static final Set<String> ALLOWED_CDN_HOSTS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "i.scdn.co",
            "mosaic.scdn.co",
            "t.scdn.co",
            "seed-mix-image.spotifycdn.com",
            "image-cdn-ak.spotifycdn.com",
            "image-cdn-fa.spotifycdn.com",
            "wrapped-images.spotifycdn.com",
            "lexicon-assets.spotifycdn.com",
            "lineup-images.scdn.co",
            "newjams-images.scdn.co",
            "dailymix-images.scdn.co",
            "charts-images.scdn.co",
            "thisis-images.spotifycdn.com",
            "pickasso.spotifycdn.com"
    )));

    private SpotifyCoverArtStudio() {
    }

    /** Resolves a Spotify metadata image value (`spotify:image:<hex>` or `https://...`) to a validated HTTPS CDN URL. */
    public static String resolveCoverArtUrl(String raw) {
        if (raw == null) return null;
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) return null;
        if (trimmed.startsWith("spotify:image:")) {
            String hex = trimmed.substring("spotify:image:".length()).trim();
            if (hex.length() >= 16 && hex.length() <= 64 && hex.matches("[0-9a-fA-F]+")) {
                return "https://i.scdn.co/image/" + hex;
            }
            return null;
        }
        return isAllowedCoverArtUrl(trimmed) ? trimmed : null;
    }

    /** Strict SSRF-safe HTTPS allowlist for official Spotify public cover-art CDNs only. */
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

    /** Validates JPEG, PNG, or WebP magic headers and returns the verified MIME type (or null). */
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
        if (base.isEmpty()) base = "spotify_cover";
        if (base.length() > 48) base = base.substring(0, 48);
        return "SpotifyX0R_" + base + "_" + (System.currentTimeMillis() / 1000L) + "." + safeExt;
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

    private static boolean saveImageBytes(Context appCtx, byte[] bytes, String title) {
        if (appCtx == null || bytes == null) return false;
        String mime = detectImageMimeType(bytes);
        if (mime == null) return false;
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
                cv.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/Spotify X0R");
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
                SpotifyLogger.warn("HD cover art MediaStore save failed", e);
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
            File outDir = new File(dir, "SpotifyX0R");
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
            SpotifyLogger.warn("HD cover art file save failed", e);
            return false;
        } finally {
            if (!written && outFile != null && outFile.exists()) {
                try {
                    outFile.delete();
                } catch (Throwable ignored) {
                }
            }
        }
    }

    /** Displays the interactive HD Cover Art preview & zero-permission MediaStore saver dialog. */
    public static void showDialog(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (!SpotifySettings.isActive("hd_cover_art_saver")) {
            Toast.makeText(activity, SpotifyI18n.t("Enable HD Cover Art Studio in Spotify X0R first",
                    "Hãy bật Xem & lưu ảnh bìa HD trong Spotify X0R trước"), Toast.LENGTH_SHORT).show();
            return;
        }
        final Context appCtx = activity.getApplicationContext();
        float d = activity.getResources().getDisplayMetrics().density;
        SpotifyEsperanto.PlayerState st = SpotifyPlayerBridge.lastState();
        final String coverUrl = st != null ? resolveCoverArtUrl(st.coverArtUrl) : null;
        final String title = st != null && st.trackTitle != null ? st.trackTitle : "";
        final String artist = st != null && st.artistName != null ? st.artistName : "";

        LinearLayout body = new LinearLayout(activity);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setGravity(Gravity.CENTER_HORIZONTAL);
        body.setPadding(dp(d, 16), dp(d, 12), dp(d, 16), dp(d, 12));

        TextView header = new TextView(activity);
        header.setText(!title.isEmpty()
                ? title + (!artist.isEmpty() ? "\n" + artist : "")
                : SpotifyI18n.t("Play a song to view & save its HD album cover",
                        "Hãy phát một bài hát để xem và lưu ảnh bìa HD gốc"));
        header.setTextColor(0xFFF2F7F4);
        header.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        header.setTypeface(Typeface.DEFAULT_BOLD);
        header.setGravity(Gravity.CENTER);
        body.addView(header);

        ImageView preview = new ImageView(activity);
        preview.setScaleType(ImageView.ScaleType.FIT_CENTER);
        final int sizePx = dp(d, 220);
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(sizePx, sizePx);
        ilp.topMargin = dp(d, 12);
        GradientDrawable frame = new GradientDrawable();
        frame.setColor(0xFF151C18);
        frame.setCornerRadius(dp(d, 14));
        frame.setStroke(dp(d, 1), 0xFF223029);
        preview.setBackground(frame);
        body.addView(preview, ilp);

        TextView status = new TextView(activity);
        status.setTextColor(0xFF9CB0A5);
        status.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        status.setGravity(Gravity.CENTER);
        status.setText(coverUrl != null
                ? SpotifyI18n.t("Loading HD artwork…", "Đang tải ảnh bìa HD gốc…")
                : SpotifyI18n.t("Waiting for active track cover URL", "Đang chờ địa chỉ ảnh bìa từ bài đang phát"));
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = dp(d, 8);
        body.addView(status, slp);

        final AtomicReference<byte[]> loadedBytes = new AtomicReference<>(null);
        LinearLayout actions = new LinearLayout(activity);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        alp.topMargin = dp(d, 12);

        TextView saveBtn = makeChip(activity, d, SpotifyI18n.t("Save HD Cover", "Lưu ảnh HD"),
                0xFF143122, 0xFF1ED760);
        saveBtn.setGravity(Gravity.CENTER);
        saveBtn.setOnClickListener(v -> {
            byte[] bytes = loadedBytes.get();
            if (bytes == null) {
                Toast.makeText(appCtx, SpotifyI18n.t("Artwork not loaded yet", "Ảnh bìa chưa tải xong"),
                        Toast.LENGTH_SHORT).show();
                return;
            }
            IO_EXEC.execute(() -> {
                boolean ok = saveImageBytes(appCtx, bytes, title);
                String destEn = Build.VERSION.SDK_INT >= 29
                        ? "Saved HD cover to Pictures/Spotify X0R"
                        : "Saved HD cover to app Pictures/SpotifyX0R";
                String destVi = Build.VERSION.SDK_INT >= 29
                        ? "Đã lưu ảnh bìa HD vào Pictures/Spotify X0R"
                        : "Đã lưu ảnh bìa HD vào thư mục ảnh ứng dụng";
                MAIN.post(() -> Toast.makeText(appCtx, ok
                        ? SpotifyI18n.t(destEn, destVi)
                        : SpotifyI18n.t("Could not save artwork", "Không thể lưu ảnh bìa"),
                        Toast.LENGTH_SHORT).show());
            });
        });

        TextView copyBtn = makeChip(activity, d, SpotifyI18n.t("Copy URL", "Chép URL"),
                0xFF1E2823, Color.WHITE);
        copyBtn.setGravity(Gravity.CENTER);
        copyBtn.setOnClickListener(v -> {
            if (coverUrl == null) return;
            try {
                ClipboardManager cm = (ClipboardManager) appCtx.getSystemService(Context.CLIPBOARD_SERVICE);
                if (cm != null) {
                    ClipData clip = ClipData.newPlainText("spotify_cover_url", coverUrl);
                    if (SpotifyAppLock.isRecentsShieldRequired() && Build.VERSION.SDK_INT >= 24) {
                        PersistableBundle extras = new PersistableBundle();
                        extras.putBoolean(EXTRA_IS_SENSITIVE, true);
                        ClipDescription desc = clip.getDescription();
                        if (desc != null) desc.setExtras(extras);
                    }
                    cm.setPrimaryClip(clip);
                    Toast.makeText(appCtx, SpotifyI18n.t("Copied HD cover URL", "Đã chép liên kết ảnh bìa HD"),
                            Toast.LENGTH_SHORT).show();
                }
            } catch (Throwable ignored) {
            }
        });

        actions.addView(saveBtn, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.2f));
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        clp.leftMargin = dp(d, 8);
        actions.addView(copyBtn, clp);
        body.addView(actions, alp);

        AlertDialog dlg = new AlertDialog.Builder(activity, android.R.style.Theme_Material_Dialog_Alert)
                .setTitle(SpotifyI18n.t("HD Cover Art Studio", "Xem & Lưu Ảnh Bìa HD"))
                .setView(body)
                .setPositiveButton(SpotifyI18n.t("Close", "Đóng"), null)
                .create();
        SpotifyAppLock.secureDialog(dlg);
        dlg.show();

        if (coverUrl != null) {
            IO_EXEC.execute(() -> {
                try {
                    byte[] data = fetchCoverBytes(coverUrl);
                    BitmapFactory.Options bounds = new BitmapFactory.Options();
                    bounds.inJustDecodeBounds = true;
                    BitmapFactory.decodeByteArray(data, 0, data.length, bounds);
                    int origW = bounds.outWidth;
                    int origH = bounds.outHeight;
                    if (origW <= 0 || origH <= 0 || origW > MAX_IMAGE_DIM || origH > MAX_IMAGE_DIM
                            || (long) origW * (long) origH > MAX_IMAGE_PIXELS) {
                        throw new IllegalStateException("Image dimensions out of bounds");
                    }
                    int reqPx = Math.max(sizePx * 2, 1024);
                    int sample = 1;
                    while ((origW / (sample * 2)) >= reqPx && (origH / (sample * 2)) >= reqPx) {
                        sample *= 2;
                    }
                    BitmapFactory.Options opts = new BitmapFactory.Options();
                    opts.inSampleSize = sample;
                    Bitmap bmp = BitmapFactory.decodeByteArray(data, 0, data.length, opts);
                    if (bmp == null) throw new IllegalStateException("Decode returned null");
                    loadedBytes.set(data);
                    String info = origW + "×" + origH + " px · " + (data.length / 1024) + " KB";
                    MAIN.post(() -> {
                        if (dlg.isShowing() && !activity.isFinishing() && !activity.isDestroyed()) {
                            try {
                                preview.setImageBitmap(bmp);
                                status.setText(info);
                            } catch (Throwable ignored) {
                                bmp.recycle();
                            }
                        } else {
                            bmp.recycle();
                        }
                    });
                } catch (Throwable e) {
                    MAIN.post(() -> {
                        if (dlg.isShowing() && !activity.isFinishing() && !activity.isDestroyed()) {
                            status.setText(SpotifyI18n.t("Could not load artwork", "Không tải được ảnh bìa"));
                        }
                    });
                }
            });
        }
    }

    private static TextView makeChip(Context ctx, float d, String text, int fill, int fg) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextColor(fg);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setPadding(dp(d, 12), dp(d, 10), dp(d, 12), dp(d, 10));
        GradientDrawable g = new GradientDrawable();
        g.setColor(fill);
        g.setCornerRadius(dp(d, 12));
        tv.setBackground(g);
        return tv;
    }

    private static int dp(float d, float v) {
        return Math.round(v * d);
    }
}
