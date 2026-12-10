package app.morphe.extension.buzzcast;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.util.Log;
import android.widget.Toast;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * Fallback download for the BuzzCast "Download chat media" patch.
 *
 * The chat holders do not keep the media in the local files the patch first tries
 * (getOriginalFile()/getThumbnailFile()/getVideoPath()): received photos are shown by Glide
 * straight from their URL and videos are only streamed. So when no local file exists, the
 * patch hands the download over to this helper, which fetches the media in the background
 * and saves it to DCIM/Camera, answering with the app's own saved/failed toasts.
 * App classes are only touched reflectively: the extension is compiled without them.
 */
public final class BuzzCastDownload {
    private static final String TAG = "BuzzCastDownload";
    private static final String FOLDER = "DCIM/Camera";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private BuzzCastDownload() {
    }

    /** Downloads {@code url} (the image's original URL) and saves it to the gallery. */
    public static void saveImage(Context context, String url, String displayName, int okRes, int failRes) {
        final Context ctx = context != null ? context.getApplicationContext() : null;
        if (ctx == null || url == null || url.isEmpty()) {
            if (ctx != null) toast(ctx, failRes);
            return;
        }
        new Thread(() -> {
            HttpURLConnection connection = null;
            Uri saved = null;
            try {
                connection = (HttpURLConnection) new URL(url).openConnection();
                connection.setConnectTimeout(15000);
                connection.setReadTimeout(60000);
                String mime = connection.getContentType();
                if (mime == null || mime.startsWith("text/html")) mime = "image/jpeg";
                String name = displayName;
                if (name == null || name.isEmpty()) {
                    name = "BuzzCast_" + System.currentTimeMillis() + extensionOf(mime);
                } else if (!name.contains(".")) {
                    name = name + extensionOf(mime);
                }
                ContentValues values = new ContentValues();
                values.put(MediaStore.Images.Media.DISPLAY_NAME, System.currentTimeMillis() + name);
                values.put(MediaStore.Images.Media.MIME_TYPE, mime);
                values.put(MediaStore.Images.Media.RELATIVE_PATH, FOLDER);
                values.put(MediaStore.Images.Media.IS_PENDING, 1);
                ContentResolver resolver = ctx.getContentResolver();
                saved = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
                if (saved == null) throw new IllegalStateException("MediaStore insert returned null");
                try (InputStream in = connection.getInputStream();
                     OutputStream out = resolver.openOutputStream(saved)) {
                    copy(in, out);
                }
                values.clear();
                values.put(MediaStore.MediaColumns.IS_PENDING, 0);
                resolver.update(saved, values, null, null);
                Log.i(TAG, "image saved to " + saved);
                toast(ctx, okRes);
            } catch (Throwable t) {
                Log.e(TAG, "Unable to download image", t);
                if (saved != null) {
                    try {
                        ctx.getContentResolver().delete(saved, null, null);
                    } catch (Throwable ignored) {
                    }
                }
                toast(ctx, failRes);
            } finally {
                if (connection != null) connection.disconnect();
            }
        }, "BuzzCastDownloadImage").start();
    }

    /**
     * Downloads a chat video through the IM SDK (the app's own VideoMessage.downloadVideo path,
     * which resolves the signed URL) into its local video path, then saves that file to the gallery.
     */
    public static void saveVideo(Context context, Object videoMessage, int okRes, int failRes) {
        final Context ctx = context != null ? context.getApplicationContext() : null;
        if (ctx == null || videoMessage == null) {
            if (ctx != null) toast(ctx, failRes);
            return;
        }
        new Thread(() -> {
            try {
                ClassLoader loader = videoMessage.getClass().getClassLoader();
                Object elem = videoMessage.getClass().getMethod("getVideo").invoke(videoMessage);
                File local = (File) videoMessage.getClass().getMethod("getVideoPath").invoke(videoMessage);
                if (elem == null || local == null) throw new IllegalStateException("video elem/path is null");
                Class<?> callbackType = Class.forName("com.tencent.imsdk.v2.V2TIMDownloadCallback", false, loader);
                CountDownLatch done = new CountDownLatch(1);
                boolean[] success = {false};
                InvocationHandler handler = (proxy, method, args) -> {
                    if ("onSuccess".equals(method.getName())) {
                        success[0] = true;
                        done.countDown();
                    } else if ("onError".equals(method.getName())) {
                        Log.e(TAG, "video download error: " + (args != null && args.length > 1 ? args[1] : "?"));
                        done.countDown();
                    }
                    return null;
                };
                Object callback = Proxy.newProxyInstance(loader, new Class<?>[]{callbackType}, handler);
                elem.getClass().getMethod("downloadVideo", String.class, callbackType)
                        .invoke(elem, local.getAbsolutePath(), callback);
                if (!done.await(180, TimeUnit.SECONDS) || !success[0] || !local.exists()) {
                    throw new IllegalStateException("video download did not finish");
                }
                saveLocalVideo(ctx, local);
                Log.i(TAG, "video saved from " + local);
                toast(ctx, okRes);
            } catch (Throwable t) {
                Log.e(TAG, "Unable to download video", t);
                toast(ctx, failRes);
            }
        }, "BuzzCastDownloadVideo").start();
    }

    private static void saveLocalVideo(Context ctx, File local) throws Exception {
        ContentResolver resolver = ctx.getContentResolver();
        ContentValues values = new ContentValues();
        values.put(MediaStore.Video.Media.DISPLAY_NAME, System.currentTimeMillis() + local.getName());
        values.put(MediaStore.Video.Media.MIME_TYPE, "video/mp4");
        values.put(MediaStore.Video.Media.RELATIVE_PATH, FOLDER);
        values.put(MediaStore.Video.Media.IS_PENDING, 1);
        Uri saved = resolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values);
        if (saved == null) throw new IllegalStateException("MediaStore insert returned null");
        try {
            try (InputStream in = new FileInputStream(local);
                 OutputStream out = resolver.openOutputStream(saved)) {
                copy(in, out);
            }
        } catch (Throwable t) {
            resolver.delete(saved, null, null);
            throw t;
        }
        values.clear();
        values.put(MediaStore.MediaColumns.IS_PENDING, 0);
        resolver.update(saved, values, null, null);
    }

    private static void copy(InputStream in, OutputStream out) throws Exception {
        byte[] buffer = new byte[64 * 1024];
        int read;
        while ((read = in.read(buffer)) != -1) out.write(buffer, 0, read);
        out.flush();
    }

    private static String extensionOf(String mime) {
        if (mime != null && mime.endsWith("png")) return ".png";
        if (mime != null && mime.endsWith("webp")) return ".webp";
        if (mime != null && mime.endsWith("gif")) return ".gif";
        return ".jpg";
    }

    private static void toast(Context context, int resId) {
        MAIN.post(() -> Toast.makeText(context, resId, Toast.LENGTH_SHORT).show());
    }
}
