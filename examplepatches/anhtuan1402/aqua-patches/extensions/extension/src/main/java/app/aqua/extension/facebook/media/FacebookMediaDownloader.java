package app.aqua.extension.facebook.media;

import android.app.Activity;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.aqua.extension.facebook.settings.FacebookPrefs;
import app.aqua.extension.facebook.shared.FacebookEnv;
import app.aqua.extension.facebook.shared.FacebookUi;

/**
 * Captures playable HD Video / Reels / Story URIs (from VideoDataSource) and high-resolution
 * Photo URIs (from MediaGalleryDataCore & ProfilePictureMediaQuery), and presents a sleek
 * floating one-tap Aqua download button when viewing media.
 */
@SuppressWarnings("unused")
public final class FacebookMediaDownloader {
    private static final String TAG = "AquaFbMedia";
    private static final String FAB_TAG = "aqua_fb_download_fab";
    private static final Pattern BASE_URL_PATTERN = Pattern.compile("<BaseURL[^>]*>([^<]+)</BaseURL>");

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final AtomicBoolean DOWNLOADING = new AtomicBoolean(false);

    private static volatile String lastVideoUrl;
    private static volatile long lastVideoTs;
    private static volatile String lastPhotoUrl;
    private static volatile long lastPhotoTs;

    private static volatile Field vdsUri8;
    private static volatile Field vdsUri7;
    private static volatile Field vdsUri6;
    private static volatile Field vdsDashD;
    private static volatile Field vdsDashE;
    private static volatile Field vdsDashC;

    private FacebookMediaDownloader() { }

    /** Hooked at the end of VideoDataSource.<init>(LX/04nQ;). */
    public static void onVideoDataSourceCreated(Object videoDataSource) {
        if (videoDataSource == null) return;
        if (!FacebookPrefs.bool(FacebookPrefs.MEDIA_DOWNLOADER, FacebookPrefs.DEFAULT_MEDIA_DOWNLOADER)) {
            return;
        }
        try {
            String candidate = extractVideoUrl(videoDataSource);
            if (candidate != null && !candidate.isEmpty()) {
                lastVideoUrl = candidate;
                lastVideoTs = System.currentTimeMillis();
                Activity act = FacebookEnv.currentActivity();
                if (act != null && isMediaContextActivity(act)) {
                    MAIN.post(() -> updateFloatingButton(act));
                }
            }
        } catch (Throwable ignored) {
            // Non-fatal.
        }
    }

    /** Hooked at the end of MediaGalleryDataCore.<init>(...) and ProfilePictureMediaQuery.A02(...). */
    public static void onPhotoUrlObserved(String url) {
        if (url == null || url.isEmpty()) return;
        if (!url.startsWith("http://") && !url.startsWith("https://")) return;
        if (!FacebookPrefs.bool(FacebookPrefs.MEDIA_DOWNLOADER, FacebookPrefs.DEFAULT_MEDIA_DOWNLOADER)) {
            return;
        }
        lastPhotoUrl = url;
        lastPhotoTs = System.currentTimeMillis();
        Activity act = FacebookEnv.currentActivity();
        if (act != null && isMediaContextActivity(act)) {
            MAIN.post(() -> updateFloatingButton(act));
        }
    }

    /** Hooked in FbFragmentActivity.onResume() and MediaGalleryActivity.onResume(). */
    public static void onActivityResume(Activity activity) {
        if (activity == null) return;
        MAIN.postDelayed(() -> updateFloatingButton(activity), 220L);
    }

    /** Called live when toggling the Media Downloader switch in Aqua Settings. */
    public static void refresh(Activity activity) {
        Activity target = activity != null ? activity : FacebookEnv.currentActivity();
        if (target != null) {
            MAIN.post(() -> updateFloatingButton(target));
        }
    }

    private static void updateFloatingButton(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        if (!(decor instanceof ViewGroup)) return;
        ViewGroup root = (ViewGroup) decor;
        View existing = root.findViewWithTag(FAB_TAG);

        boolean enabled = FacebookPrefs.bool(
            activity,
            FacebookPrefs.MEDIA_DOWNLOADER,
            FacebookPrefs.DEFAULT_MEDIA_DOWNLOADER
        );
        boolean shouldShow = enabled && isMediaContextActivity(activity) && hasDownloadableMedia();

        if (!shouldShow) {
            if (existing != null) {
                existing.setVisibility(View.GONE);
            }
            return;
        }

        if (existing != null) {
            existing.setVisibility(View.VISIBLE);
            existing.bringToFront();
            return;
        }

        boolean dark = FacebookEnv.isDarkMode(activity);
        boolean vi = FacebookEnv.isVietnamese(activity);

        TextView fab = new TextView(activity);
        fab.setTag(FAB_TAG);
        fab.setText(vi ? "↓ Tải" : "↓ Save");
        fab.setTextSize(13f);
        fab.setTextColor(Color.WHITE);
        fab.setGravity(Gravity.CENTER);
        fab.setPadding(
            FacebookUi.dp(activity, 14),
            FacebookUi.dp(activity, 9),
            FacebookUi.dp(activity, 14),
            FacebookUi.dp(activity, 9)
        );
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(dark ? 0xCC1B6BFF : 0xD90866FF);
        bg.setCornerRadius(FacebookUi.dpF(activity, 20f));
        bg.setStroke(Math.max(1, FacebookUi.dp(activity, 1)), 0x66FFFFFF);
        fab.setBackground(bg);
        fab.setElevation(FacebookUi.dpF(activity, 8f));
        fab.setOnClickListener(v -> triggerDownload(activity));

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            Gravity.BOTTOM | Gravity.END
        );
        lp.rightMargin = FacebookUi.dp(activity, 16);
        lp.bottomMargin = FacebookUi.dp(activity, 108);
        root.addView(fab, lp);
    }

    private static boolean isMediaContextActivity(Activity activity) {
        String name = activity.getClass().getName();
        return name.contains("MediaGallery")
            || name.contains("ViewVideo")
            || name.contains("StoryViewer")
            || name.contains("Immersive")
            || name.contains("PhotoSet");
    }

    private static boolean hasDownloadableMedia() {
        long now = System.currentTimeMillis();
        boolean hasVideo = lastVideoUrl != null && (now - lastVideoTs) < 5 * 60_000L;
        boolean hasPhoto = lastPhotoUrl != null && (now - lastPhotoTs) < 5 * 60_000L;
        return hasVideo || hasPhoto;
    }

    private static void triggerDownload(Activity activity) {
        boolean vi = FacebookEnv.isVietnamese(activity);
        boolean isPhotoViewer = activity.getClass().getName().contains("MediaGallery")
            || activity.getClass().getName().contains("Photo");

        final String url;
        final boolean isVideo;
        if (isPhotoViewer && lastPhotoUrl != null) {
            url = lastPhotoUrl;
            isVideo = false;
        } else if (lastVideoUrl != null && lastVideoTs >= lastPhotoTs) {
            url = lastVideoUrl;
            isVideo = true;
        } else if (lastPhotoUrl != null) {
            url = lastPhotoUrl;
            isVideo = false;
        } else if (lastVideoUrl != null) {
            url = lastVideoUrl;
            isVideo = true;
        } else {
            Toast.makeText(
                activity,
                vi ? "Chưa phát hiện ảnh/video để tải" : "No media detected yet",
                Toast.LENGTH_SHORT
            ).show();
            return;
        }

        downloadDirect(activity, url, isVideo);
    }

    public static void downloadDirect(Context context, String url, boolean isVideo) {
        Context appCtx = context != null ? context.getApplicationContext() : FacebookEnv.appContext();
        if (appCtx == null) return;
        boolean vi = FacebookEnv.isVietnamese(appCtx);
        if (url == null || url.isEmpty()) {
            MAIN.post(() -> Toast.makeText(
                appCtx,
                vi ? "Chưa phát hiện video/ảnh để tải" : "No media detected yet",
                Toast.LENGTH_SHORT
            ).show());
            return;
        }

        if (!DOWNLOADING.compareAndSet(false, true)) {
            MAIN.post(() -> Toast.makeText(
                appCtx,
                vi ? "Đang tải một tệp khác..." : "Another download is in progress...",
                Toast.LENGTH_SHORT
            ).show());
            return;
        }

        MAIN.post(() -> Toast.makeText(
            appCtx,
            vi ? (isVideo ? "Đang tải video HD..." : "Đang tải ảnh gốc...")
                : (isVideo ? "Downloading HD video..." : "Downloading photo..."),
            Toast.LENGTH_SHORT
        ).show());

        Thread worker = new Thread(() -> {
            try {
                boolean ok = downloadToGallery(appCtx, url, isVideo);
                MAIN.post(() -> Toast.makeText(
                    appCtx,
                    ok
                        ? (vi ? "Đã lưu vào thư mục Aqua!" : "Saved to Aqua folder!")
                        : (vi ? "Tải thất bại, vui lòng thử lại" : "Download failed, please try again"),
                    Toast.LENGTH_SHORT
                ).show());
            } catch (Throwable failure) {
                Log.w(TAG, "Media download failed", failure);
                MAIN.post(() -> Toast.makeText(
                    appCtx,
                    vi ? "Không thể tải tệp này" : "Unable to download this media",
                    Toast.LENGTH_SHORT
                ).show());
            } finally {
                DOWNLOADING.set(false);
            }
        }, "aqua-fb-download");
        worker.setDaemon(true);
        worker.start();
    }

    private static boolean downloadToGallery(Context context, String rawUrl, boolean isVideo) throws Exception {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(rawUrl);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(15_000);
            conn.setReadTimeout(30_000);
            conn.setInstanceFollowRedirects(true);
            conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36");

            int code = conn.getResponseCode();
            if (code < 200 || code >= 300) return false;

            String contentType = conn.getContentType();
            String ext = isVideo ? "mp4" : (contentType != null && contentType.contains("png") ? "png" : "jpg");
            String mime = isVideo ? "video/mp4" : (ext.equals("png") ? "image/png" : "image/jpeg");
            String fileName = "Aqua_FB_" + System.currentTimeMillis() + "." + ext;

            try (InputStream in = conn.getInputStream()) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    ContentValues values = new ContentValues();
                    values.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
                    values.put(MediaStore.MediaColumns.MIME_TYPE, mime);
                    String relDir = (isVideo ? Environment.DIRECTORY_MOVIES : Environment.DIRECTORY_PICTURES)
                        + File.separator + "Aqua";
                    values.put(MediaStore.MediaColumns.RELATIVE_PATH, relDir);
                    values.put(MediaStore.MediaColumns.IS_PENDING, 1);

                    ContentResolver resolver = context.getContentResolver();
                    Uri collection = isVideo
                        ? MediaStore.Video.Media.EXTERNAL_CONTENT_URI
                        : MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
                    Uri item = resolver.insert(collection, values);
                    if (item == null) return false;

                    try (OutputStream out = resolver.openOutputStream(item)) {
                        if (out == null) return false;
                        copyStream(in, out);
                    }
                    values.clear();
                    values.put(MediaStore.MediaColumns.IS_PENDING, 0);
                    resolver.update(item, values, null, null);
                    return true;
                } else {
                    File baseDir = Environment.getExternalStoragePublicDirectory(
                        isVideo ? Environment.DIRECTORY_MOVIES : Environment.DIRECTORY_PICTURES
                    );
                    File aquaDir = new File(baseDir, "Aqua");
                    if (!aquaDir.exists()) aquaDir.mkdirs();
                    File dest = new File(aquaDir, fileName);
                    try (OutputStream out = new FileOutputStream(dest)) {
                        copyStream(in, out);
                    }
                    return true;
                }
            }
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    private static void copyStream(InputStream in, OutputStream out) throws Exception {
        byte[] buf = new byte[16 * 1024];
        int read;
        while ((read = in.read(buf)) != -1) {
            out.write(buf, 0, read);
        }
        out.flush();
    }

    private static String extractVideoUrl(Object vds) {
        try {
            Class<?> cls = vds.getClass();
            String u8 = readUriField(cls, vds, "A08");
            if (isHttpUrl(u8)) return u8;
            String u7 = readUriField(cls, vds, "A07");
            if (isHttpUrl(u7)) return u7;
            String u6 = readUriField(cls, vds, "A06");
            if (isHttpUrl(u6)) return u6;

            // Fall back to parsing a direct MP4 BaseURL from DASH XML manifest strings if present.
            String[] dashFields = {"A0D", "A0E", "A0C"};
            for (String fn : dashFields) {
                String val = readStringField(cls, vds, fn);
                if (val == null || val.isEmpty()) continue;
                if (isHttpUrl(val)) return val;
                if (val.contains("<BaseURL")) {
                    Matcher m = BASE_URL_PATTERN.matcher(val);
                    String best = null;
                    while (m.find()) {
                        String candidate = m.group(1)
                            .replace("&amp;", "&")
                            .trim();
                        if (isHttpUrl(candidate)) {
                            best = candidate;
                            if (candidate.contains(".mp4") && !candidate.contains("audio")) {
                                return candidate;
                            }
                        }
                    }
                    if (best != null) return best;
                }
            }
        } catch (Throwable ignored) {
            // Non-fatal.
        }
        return null;
    }

    private static String readUriField(Class<?> cls, Object obj, String name) {
        try {
            Field f = cls.getDeclaredField(name);
            f.setAccessible(true);
            Object v = f.get(obj);
            return v instanceof Uri ? v.toString() : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String readStringField(Class<?> cls, Object obj, String name) {
        try {
            Field f = cls.getDeclaredField(name);
            f.setAccessible(true);
            Object v = f.get(obj);
            return v instanceof String ? (String) v : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static boolean isHttpUrl(String s) {
        return s != null && (s.startsWith("http://") || s.startsWith("https://"));
    }
}
