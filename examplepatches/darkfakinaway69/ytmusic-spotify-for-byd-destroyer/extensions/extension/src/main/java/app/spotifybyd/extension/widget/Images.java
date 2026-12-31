package app.spotifybyd.extension.widget;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.SystemClock;
import android.util.Log;
import android.util.LruCache;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;

/** The covers of other songs and playlists, from the addresses YouTube Music gives; kept in memory and on disk. */
final class Images implements Now.Covers {
    private static final int SIZE = 320, MOST_BYTES = 3_000_000, MOST_FILES = 120;
    private static final long RETRY_MS = 30_000;

    private final Context context;
    private final File folder;
    private final Runnable loaded;
    private final ExecutorService threads = Executors.newFixedThreadPool(2, r -> new Thread(r, "BydCovers"));
    private final LruCache<String, Bitmap> memory = new LruCache<String, Bitmap>(12_000_000) {
        @Override
        protected int sizeOf(String key, Bitmap b) {
            return b.getAllocationByteCount();
        }
    };
    private final Set<String> loading = new HashSet<>();
    private final Map<String, Long> failed = new HashMap<>();

    /** [loaded] is called (on any thread) after a cover arrived. */
    Images(Context context, Runnable loaded) {
        this.context = context.getApplicationContext() == null ? context : context.getApplicationContext();
        folder = new File(context.getCacheDir(), "byd-widgets");
        this.loaded = loaded;
    }

    /** A picture the app keeps itself. */
    private static boolean own(String art) {
        return art.startsWith("content://") || art.startsWith("android.resource://");
    }

    /** Google's picture addresses end with the size: a larger one than the small ones in lists. */
    static String sized(String art) {
        return art.replaceFirst("=w\\d+-h\\d+", "=w" + SIZE + "-h" + SIZE).replaceFirst("=s\\d+", "=s" + SIZE);
    }

    @Override
    public Bitmap get(String art) {
        if (art == null || !art.startsWith("https://") && !own(art)) return null;
        String address = sized(art);
        Bitmap b = memory.get(address);
        if (b != null) return b;
        synchronized (loading) {
            Long since = failed.get(address);
            if (since != null && SystemClock.elapsedRealtime() - since < RETRY_MS || !loading.add(address)) return null;
        }
        threads.execute(() -> {
            boolean ok = false;
            try {
                Bitmap made = load(address);
                if (made != null) {
                    memory.put(address, made);
                    ok = true;
                }
            } catch (Throwable t) {
                Log.i(MusicWidgets.TAG, "No cover: " + t);
            }
            synchronized (loading) {
                loading.remove(address);
                if (ok) failed.remove(address);
                else failed.put(address, SystemClock.elapsedRealtime());
            }
            if (ok) loaded.run();
        });
        return null;
    }

    private Bitmap load(String address) throws Exception {
        if (own(address)) {
            InputStream in = context.getContentResolver().openInputStream(Uri.parse(address));
            return in == null ? null : decode(read(in));
        }
        File file = new File(folder, Integer.toHexString(address.hashCode()) + "-" + address.length());
        if (file.isFile()) {
            Bitmap b = decode(read(new FileInputStream(file)));
            if (b != null) {
                file.setLastModified(System.currentTimeMillis());
                return b;
            }
        }
        HttpURLConnection c = (HttpURLConnection) new URL(address).openConnection();
        if (c instanceof HttpsURLConnection) {
            // Android's own TLS, by its name: YouTube Music puts one before it that needs a part of Google Play
            // services, which isn't there everywhere.
            try {
                SSLContext tls = SSLContext.getInstance("TLS", "AndroidOpenSSL");
                tls.init(null, null, null);
                ((HttpsURLConnection) c).setSSLSocketFactory(tls.getSocketFactory());
            } catch (java.security.GeneralSecurityException keepsTheDefault) {
                Log.i(MusicWidgets.TAG, "Android's own TLS isn't there: " + keepsTheDefault);
            }
        }
        c.setConnectTimeout(10_000);
        c.setReadTimeout(15_000);
        byte[] bytes;
        try {
            if (c.getResponseCode() != 200) throw new java.io.IOException("answer " + c.getResponseCode());
            bytes = read(c.getInputStream());
        } finally {
            c.disconnect();
        }
        Bitmap b = decode(bytes);
        if (b != null) {
            folder.mkdirs();
            try (OutputStream out = new FileOutputStream(file)) {
                out.write(bytes);
            } catch (Throwable ignored) {
                file.delete();
            }
            trim();
        }
        return b;
    }

    private static byte[] read(InputStream from) throws java.io.IOException {
        try (InputStream in = from) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] part = new byte[16_384];
            for (int n; (n = in.read(part)) > 0; ) {
                out.write(part, 0, n);
                if (out.size() > MOST_BYTES) throw new java.io.IOException("too large");
            }
            return out.toByteArray();
        }
    }

    private static Bitmap decode(byte[] bytes) {
        BitmapFactory.Options o = new BitmapFactory.Options();
        o.inJustDecodeBounds = true;
        BitmapFactory.decodeByteArray(bytes, 0, bytes.length, o);
        o.inSampleSize = 1;
        while (Math.min(o.outWidth, o.outHeight) / (o.inSampleSize * 2) >= SIZE * 3 / 4) o.inSampleSize *= 2;
        o.inJustDecodeBounds = false;
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.length, o);
    }

    /** Keeps the covers used last. */
    private synchronized void trim() {
        File[] files = folder.listFiles();
        if (files == null || files.length <= MOST_FILES) return;
        Map<File, Long> used = new HashMap<>();
        for (File f : files) used.put(f, f.lastModified());
        Arrays.sort(files, (a, b) -> Long.compare(used.get(a), used.get(b)));
        for (int i = 0; i < files.length - MOST_FILES * 3 / 4; i++) files[i].delete();
    }
}
