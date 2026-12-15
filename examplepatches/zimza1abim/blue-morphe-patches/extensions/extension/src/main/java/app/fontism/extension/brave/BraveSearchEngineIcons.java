package app.fontism.extension.brave;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.ImageView;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * The address bar shows the default search engine's icon from the local favicon store only, and
 * the quick search engine bar asks Google's favicon server; engines without a built-in icon
 * (Naver, Daum) get none. This fetches the site's favicon once, keeps it in app storage and hands
 * it to the waiting view.
 */
@SuppressWarnings("unused")
public final class BraveSearchEngineIcons {
    private static final String TAG = "BraveSearchIcons";
    private static final String FOLDER = "brave-search-engine-icons";
    private static final long RETRY_MS = 6L * 60 * 60 * 1000;
    private static final int MAX_BYTES = 1 << 20;
    private static final Set<String> LOADING = new HashSet<>();
    private static final Map<String, Long> FAILED = new HashMap<>();
    private static final Map<ImageView, String> QUICK = new WeakHashMap<>();

    private interface Target {
        void deliver(Bitmap bitmap);
    }

    private BraveSearchEngineIcons() {
    }

    /** Called at the start of the search engine favicon callback. */
    public static Bitmap icon(Object callback, Bitmap bitmap, Object gurl) {
        if (bitmap != null) return bitmap;
        try {
            String host = host(gurl);
            if (host == null) return null;
            Context context = application();
            if (context == null) return null;
            File file = file(context, host);
            Bitmap kept = kept(file);
            if (kept != null) return kept;
            fetch(host, file, result -> deliver(callback, result, gurl));
        } catch (Throwable error) {
            Log.w(TAG, "icon failed", error);
        }
        return null;
    }

    private static ImageView pendingView;

    /** Called on entry to the quick search engine bar's icon loader, on the main thread. */
    public static void quickView(ImageView view) {
        pendingView = view;
    }

    /** Called after that loader requested an icon for the engine URL. */
    public static void quick(Object gurl) {
        ImageView view = pendingView;
        pendingView = null;
        try {
            String host = host(gurl);
            if (view == null || host == null) return;
            Context context = application();
            if (context == null) return;
            synchronized (QUICK) {
                QUICK.put(view, host);
            }
            File file = file(context, host);
            Bitmap kept = kept(file);
            if (kept != null) {
                view.setImageBitmap(kept);
                return;
            }
            fetch(host, file, result -> {
                synchronized (QUICK) {
                    if (!host.equals(QUICK.get(view))) return;
                }
                view.setImageBitmap(result);
            });
        } catch (Throwable error) {
            Log.w(TAG, "quick icon failed", error);
        }
    }

    private static File file(Context context, String host) {
        return new File(new File(context.getFilesDir(), FOLDER), host + ".png");
    }

    private static Bitmap kept(File file) {
        return file.isFile() ? BitmapFactory.decodeFile(file.getPath()) : null;
    }

    private static final Map<String, List<Target>> WAITING = new HashMap<>();

    private static void fetch(String host, File file, Target target) {
        synchronized (LOADING) {
            Long failed = FAILED.get(host);
            if (failed != null && System.currentTimeMillis() - failed < RETRY_MS) return;
            List<Target> waiting = WAITING.get(host);
            if (waiting == null) WAITING.put(host, waiting = new ArrayList<>());
            waiting.add(target);
            if (!LOADING.add(host)) return;
        }
        new Thread(() -> {
            Bitmap bitmap = null;
            try {
                bitmap = download("https://" + host + "/favicon.ico");
                String parent = parent(host);
                if (bitmap == null && parent != null) bitmap = download("https://www." + parent + "/favicon.ico");
                if (bitmap != null) save(bitmap, file);
            } catch (Throwable error) {
                Log.w(TAG, "fetch failed for " + host, error);
            }
            final Bitmap result = bitmap;
            final List<Target> targets;
            synchronized (LOADING) {
                LOADING.remove(host);
                targets = WAITING.remove(host);
                if (result == null) FAILED.put(host, System.currentTimeMillis());
            }
            if (result != null && targets != null) {
                new Handler(Looper.getMainLooper()).post(() -> {
                    for (Target each : targets) each.deliver(result);
                });
            }
        }, "BraveSearchIcons").start();
    }

    private static void deliver(Object callback, Bitmap bitmap, Object gurl) {
        try {
            for (Method method : callback.getClass().getMethods()) {
                if (method.getName().equals("onFaviconAvailable") && method.getParameterTypes().length == 2) {
                    method.invoke(callback, bitmap, gurl);
                    return;
                }
            }
        } catch (Throwable error) {
            Log.w(TAG, "deliver failed", error);
        }
    }

    private static Bitmap download(String url) throws Exception {
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        connection.setConnectTimeout(8000);
        connection.setReadTimeout(8000);
        connection.setInstanceFollowRedirects(true);
        try {
            if (connection.getResponseCode() / 100 != 2) return null;
            try (InputStream in = connection.getInputStream()) {
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] buffer = new byte[16384];
                int read;
                while ((read = in.read(buffer)) > 0) {
                    out.write(buffer, 0, read);
                    if (out.size() > MAX_BYTES) return null;
                }
                byte[] bytes = out.toByteArray();
                return BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
            }
        } finally {
            connection.disconnect();
        }
    }

    private static void save(Bitmap bitmap, File file) throws Exception {
        File folder = file.getParentFile();
        if (folder != null && !folder.isDirectory() && !folder.mkdirs()) return;
        File temp = new File(file.getPath() + ".tmp");
        try (FileOutputStream out = new FileOutputStream(temp)) {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out);
        }
        if (!temp.renameTo(file)) temp.delete();
    }

    /** search.naver.com -> naver.com; a two-label host has no parent. */
    private static String parent(String host) {
        int last = host.lastIndexOf('.');
        int previous = last <= 0 ? -1 : host.lastIndexOf('.', last - 1);
        return previous < 0 ? null : host.substring(previous + 1);
    }

    private static String host(Object gurl) throws Exception {
        String spec = null;
        if (gurl != null) {
            for (Field field : gurl.getClass().getDeclaredFields()) {
                if (field.getType() != String.class) continue;
                field.setAccessible(true);
                Object value = field.get(gurl);
                if (value instanceof String && ((String) value).startsWith("https://")) {
                    spec = (String) value;
                    break;
                }
            }
        }
        if (spec == null) return null;
        String host = Uri.parse(spec).getHost();
        if (host == null || !host.matches("[A-Za-z0-9.-]+")) return null;
        return host.toLowerCase(Locale.ROOT);
    }

    private static Context application() throws Exception {
        Class<?> thread = Class.forName("android.app.ActivityThread");
        return (Context) thread.getMethod("currentApplication").invoke(null);
    }
}
