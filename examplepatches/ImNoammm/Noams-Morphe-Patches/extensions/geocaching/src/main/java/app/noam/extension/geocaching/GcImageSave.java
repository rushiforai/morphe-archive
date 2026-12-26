package app.noam.extension.geocaching;

import android.app.Activity;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.graphics.Color;
import android.net.Uri;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.ImageButton;

import androidx.annotation.RequiresApi;

import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.net.HttpURLConnection;
import java.net.URL;

/** A Download button in the app's photo viewer that saves the shown photo to Pictures/Geocaching. */
@RequiresApi(29)
public final class GcImageSave {
    private GcImageSave() {}

    /**
     * Called every time the app's photo viewer draws, with Compose's composer and the photo on screen (null while it
     * loads). The button is kept with Compose's "remember", which also says when the viewer closes.
     */
    public static void viewerShows(Object composer, Object photo) {
        try {
            Method update = composer.getClass().getMethod("r0", Object.class);
            Object kept = composer.getClass().getMethod("T").invoke(composer);
            DownloadButton button = null;
            if (kept != null && Proxy.isProxyClass(kept.getClass())
                && Proxy.getInvocationHandler(kept) instanceof DownloadButton) {
                button = (DownloadButton) Proxy.getInvocationHandler(kept);
            }
            if (button == null) {
                button = new DownloadButton();
                Class<?> observer = Class.forName("qga");
                update.invoke(composer, Proxy.newProxyInstance(observer.getClassLoader(), new Class<?>[]{observer}, button));
            }
            Object url = photo == null ? null : field(photo, "a");
            button.url = url instanceof String && ((String) url).startsWith("http") ? (String) url : null;
        } catch (Throwable t) {
            Utils.logError("Photo download button unavailable", t);
        }
    }

    private static final class DownloadButton implements InvocationHandler {
        volatile String url;
        private View view;

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) {
            switch (method.getName()) {
                case "onRemembered": show(); return null;
                case "onForgotten": hide(); return null;
                case "equals": return proxy == args[0];
                case "hashCode": return System.identityHashCode(proxy);
                case "toString": return "DownloadButton";
                default: return null;
            }
        }

        private void show() {
            Activity activity = Utils.resumedActivity();
            if (activity == null || view != null) return;
            ImageButton button = new ImageButton(activity);
            button.setImageResource(android.R.drawable.ic_menu_save);
            button.setBackgroundColor(Color.TRANSPARENT);
            button.setContentDescription("Download photo");
            button.setOnClickListener(v -> {
                String shown = url;
                if (shown == null) {
                    Utils.toast("No photo to download");
                    return;
                }
                Utils.toast("Downloading photo...");
                new Thread(() -> {
                    String full = fullSize(shown);
                    if (save(full) || !full.equals(shown) && save(shown)) Utils.toast("Saved to Pictures/Geocaching");
                    else Utils.toast("Couldn't download the photo");
                }).start();
            });
            FrameLayout.LayoutParams place = new FrameLayout.LayoutParams(Utils.dp(48), Utils.dp(48), Gravity.TOP | Gravity.END);
            WindowInsets insets = activity.getWindow().getDecorView().getRootWindowInsets();
            place.topMargin = (insets == null ? 0 : insets.getSystemWindowInsetTop()) + Utils.dp(8);
            place.rightMargin = Utils.dp(8);
            activity.addContentView(button, place);
            view = button;
        }

        private void hide() {
            if (view != null && view.getParent() instanceof ViewGroup) ((ViewGroup) view.getParent()).removeView(view);
            view = null;
        }
    }

    /** geocaching.com keeps the original next to its smaller copies: the same file name without the size folders. */
    private static String fullSize(String url) {
        Uri uri = Uri.parse(url);
        return "img.geocaching.com".equals(uri.getHost()) && uri.getLastPathSegment() != null
            ? "https://img.geocaching.com/" + uri.getLastPathSegment() : url;
    }

    private static boolean save(String url) {
        ContentResolver resolver = Utils.context().getContentResolver();
        Uri saved = null;
        try {
            HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(10000);
            conn.setInstanceFollowRedirects(true);
            String type = conn.getContentType();
            if (type == null || !type.startsWith("image/")) throw new IllegalStateException("Not a photo: " + type);
            String mime = type.split(";")[0];
            String extension = mime.endsWith("png") ? ".png" : mime.endsWith("gif") ? ".gif" : mime.endsWith("webp") ? ".webp" : ".jpg";

            ContentValues values = new ContentValues();
            values.put(MediaStore.Images.Media.DISPLAY_NAME, "geocaching-" + System.currentTimeMillis() + extension);
            values.put(MediaStore.Images.Media.MIME_TYPE, mime);
            values.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/Geocaching");
            values.put(MediaStore.Images.Media.IS_PENDING, 1);
            saved = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
            if (saved == null) throw new IllegalStateException("No place to save the photo");
            try (InputStream in = conn.getInputStream(); OutputStream out = resolver.openOutputStream(saved)) {
                if (out == null) throw new IllegalStateException("Photo file not writable");
                byte[] buffer = new byte[65536];
                int read;
                while ((read = in.read(buffer)) != -1) out.write(buffer, 0, read);
            } finally {
                conn.disconnect();
            }
            values.clear();
            values.put(MediaStore.Images.Media.IS_PENDING, 0);
            resolver.update(saved, values, null, null);
            return true;
        } catch (Throwable t) {
            if (saved != null) resolver.delete(saved, null, null);
            Utils.logError("Photo download failed", t);
            return false;
        }
    }

    private static Object field(Object target, String name) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(target);
    }
}
