package app.pcx.ext;

import android.app.Application;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.Log;
import java.io.File;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Night-mode product photos for PC Express. The app loads every image through Coil (one request builder, one decoder); the patch calls
 * {@link #diskKey}/{@link #config} while the request is built, {@link #memKey} when its memory cache key is made and {@link #process} on the
 * decoded bitmap. Everything is a no-op in light mode, for other hosts and when the debug file files/pcx_img_off exists.
 * The decoder runs on Coil's own background dispatcher, so nothing here touches the main thread.
 */
public final class PcxDarkImg {
    private PcxDarkImg() {}

    private static final String TAG = "PcxDarkImg";
    /** Version of the treatment: part of the night memory cache key, bump it when the algorithm changes. */
    private static final String VERSION = "#pcxdark2";
    private static final String[] HOSTS = {"digital.loblaws.ca/PCX/", "assets.shop.loblaws.ca/products/"};
    /** Fallback card: brightness of the photo and corner radius as a share of the side. */
    private static final float DIM = 0.88f, CORNER = 0.07f;
    /** Fallback card on the product page (the 800 px photo): dimmer photo, inset on a #242424 rounded card. */
    private static final float PDP_DIM = 0.75f, PDP_INSET = 0.04f;
    private static final int PDP_CARD = 0xFF242424;
    private static final int MAX_PIXELS = 1_300_000;

    private static final java.util.Set<String> SEEN = java.util.concurrent.ConcurrentHashMap.newKeySet();

    private static volatile File flagDir;
    private static volatile long flagChecked;
    private static volatile boolean flagOff, flagLog;

    private static final AtomicInteger COUNT = new AtomicInteger(), DONE = new AtomicInteger(), SKIP = new AtomicInteger(), FALLBACK = new AtomicInteger();
    private static final AtomicLong NANOS = new AtomicLong(), MAXNS = new AtomicLong();

    /** Per-thread scratch: pixel array and the flood fill's work arrays. */
    private static final class Scratch {
        int[] px = new int[0];
        final PcxDarkImgCore.Work work = new PcxDarkImgCore.Work();
        int[] px(int n) {
            if (px.length < n) px = new int[n];
            return px;
        }
    }

    private static final ThreadLocal<Scratch> SCRATCH = new ThreadLocal<Scratch>() {
        @Override protected Scratch initialValue() { return new Scratch(); }
    };

    /** LDApp.onCreate: remember where the debug flag files live. */
    public static void init(Application app) {
        try {
            flagDir = app.getFilesDir();
            Log.i(TAG, "init night=" + PcxDarkTheme.night());
        } catch (Throwable ignored) {
        }
    }

    /** Logs each image host/path prefix once (a handful of lines), so the product photo URLs can be told from the rest. */
    private static void seen(String url) {
        int cut = url.indexOf('/', url.indexOf("//") + 2);
        if (cut > 0) cut = url.indexOf('/', cut + 1);
        String k = cut > 0 ? url.substring(0, cut) : url;
        if (SEEN.size() < 60 && SEEN.add(k)) Log.i(TAG, "url prefix " + k + " e.g. " + url);
    }

    private static void refreshFlags() {
        long now = System.currentTimeMillis();
        if (now - flagChecked < 1500) return;
        flagChecked = now;
        File d = flagDir;
        if (d == null) return;
        try {
            flagOff = new File(d, "pcx_img_off").exists();
            flagLog = new File(d, "pcx_img_log").exists();
        } catch (Throwable ignored) {
        }
    }

    private static boolean enabled() {
        refreshFlags();
        return !flagOff && PcxPrefs.darkImages() && PcxDarkTheme.night();
    }

    private static boolean product(String url) {
        if (url == null) return false;
        for (String h : HOSTS) if (url.contains(h)) return true;
        return false;
    }

    /** ImageRequest builder: data is the image URL. Night product photos get the URL as the disk cache key (the same key the loader uses anyway) so the decoder can recognise them. */
    public static String diskKey(Object data, String key) {
        try {
            if (data instanceof String) {
                seen((String) data);
                if (flagLog) Log.i(TAG, "url " + data);
            }
            if (key == null && data instanceof String && product((String) data) && enabled()) return (String) data;
        } catch (Throwable ignored) {
        }
        return key;
    }

    /** ImageRequest builder: the treatment needs a software bitmap, the hardware ones cannot be read. */
    public static Bitmap.Config config(Bitmap.Config config, Object data) {
        try {
            if (config == Bitmap.Config.HARDWARE && data instanceof String && product((String) data) && enabled()) return Bitmap.Config.ARGB_8888;
        } catch (Throwable ignored) {
        }
        return config;
    }

    /** Memory cache key: night photos are cached apart from the originals, and apart from older versions of the treatment. */
    public static String memKey(String key) {
        try {
            if (product(key) && enabled()) return key + VERSION;
        } catch (Throwable ignored) {
        }
        return key;
    }

    /** Decoder result: the bitmap of a night product photo, treated. Returns the same bitmap when nothing applies. */
    public static Bitmap process(Bitmap src, String key) {
        try {
            if (src == null || !product(key) || !enabled()) return src;
            if (src.getConfig() != Bitmap.Config.ARGB_8888 && src.getConfig() != Bitmap.Config.RGB_565) return src;
            int w = src.getWidth(), h = src.getHeight();
            if (w * h > MAX_PIXELS) return src;
            long t0 = System.nanoTime();
            Scratch s = SCRATCH.get();
            int[] px = s.px(w * h);
            src.getPixels(px, 0, w, 0, 0, w, h);
            int[] fill = new int[1];
            int code = PcxDarkImgCore.process(px, w, h, s.work, fill);
            Bitmap out;
            if (code == PcxDarkImgCore.DONE) {
                out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
                out.setPixels(px, 0, w, 0, 0, w, h);
                DONE.incrementAndGet();
            } else if (code == PcxDarkImgCore.SKIP_ALPHA) {
                SKIP.incrementAndGet();
                out = src;
            } else {
                out = large(key) ? pdpCard(src) : card(src);
                FALLBACK.incrementAndGet();
            }
            if (out != src) {
                out.setDensity(src.getDensity());
                src.recycle();
            }
            record(System.nanoTime() - t0, code, w, h, fill[0]);
            return out;
        } catch (Throwable t) {
            return src;
        }
    }

    /** Product page photos are the large renditions of the product image URL (..._800.png); tiles use ..._250.png. */
    private static boolean large(String url) {
        try {
            int dot = url.lastIndexOf('.'), us = url.lastIndexOf('_');
            return us > 0 && dot > us && Integer.parseInt(url.substring(us + 1, dot)) >= 500;
        } catch (RuntimeException e) {
            return false;
        }
    }

    /** Product page fallback: the photo at 75% brightness, inset by 4% on a #242424 rounded card (same size and corner as the tile card). */
    private static Bitmap pdpCard(Bitmap src) {
        int w = src.getWidth(), h = src.getHeight();
        Bitmap out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(out);
        float r = Math.min(w, h) * CORNER;
        Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        fill.setColor(PDP_CARD);
        canvas.drawRoundRect(new RectF(0, 0, w, h), r, r, fill);
        float in = Math.min(w, h) * PDP_INSET;
        RectF dst = new RectF(in, in, w - in, h - in);
        BitmapShader shader = new BitmapShader(src, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
        Matrix m = new Matrix();
        m.setRectToRect(new RectF(0, 0, w, h), dst, Matrix.ScaleToFit.FILL);
        shader.setLocalMatrix(m);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        p.setShader(shader);
        p.setColorFilter(new ColorMatrixColorFilter(new ColorMatrix(new float[] {
            PDP_DIM, 0, 0, 0, 0,
            0, PDP_DIM, 0, 0, 0,
            0, 0, PDP_DIM, 0, 0,
            0, 0, 0, 1, 0})));
        canvas.drawRoundRect(dst, r * 0.8f, r * 0.8f, p);
        return out;
    }

    /** A photo that is not a packshot on white (or has a white product on white): dimmed, on a rounded card, so no bright block is left. */
    private static Bitmap card(Bitmap src) {
        int w = src.getWidth(), h = src.getHeight();
        Bitmap out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        p.setShader(new BitmapShader(src, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP));
        p.setColorFilter(new ColorMatrixColorFilter(new ColorMatrix(new float[] {
            DIM, 0, 0, 0, 0,
            0, DIM, 0, 0, 0,
            0, 0, DIM, 0, 0,
            0, 0, 0, 1, 0})));
        float r = Math.min(w, h) * CORNER;
        new Canvas(out).drawRoundRect(new RectF(0, 0, w, h), r, r, p);
        return out;
    }

    private static void record(long ns, int code, int w, int h, int fillPct) {
        int n = COUNT.incrementAndGet();
        NANOS.addAndGet(ns);
        long prev;
        while ((prev = MAXNS.get()) < ns && !MAXNS.compareAndSet(prev, ns)) { /* keep the largest */ }
        if (flagLog) Log.i(TAG, "img " + w + "x" + h + " code=" + code + " fill=" + fillPct + "% ms=" + (ns / 1000) / 1000.0);
        if (n % 10 == 0) {
            Log.i(TAG, "summary n=" + n + " done=" + DONE.get() + " skipAlpha=" + SKIP.get() + " fallback=" + FALLBACK.get()
                + " avgMs=" + (NANOS.get() / n / 1000) / 1000.0 + " maxMs=" + (MAXNS.get() / 1000) / 1000.0);
        }
    }
}
