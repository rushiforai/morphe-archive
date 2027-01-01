package com.zboard.extension.wallpaper;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.net.Uri;

import com.zboard.extension.fix.ZBoardFixes;
import com.zboard.extension.nativecore.ZBoardNativeCore;
import com.zboard.extension.theme.ZBoardPrefs;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

/**
 * Lightweight, 100% offline custom keyboard wallpaper manager with cached StackBlur,
 * opacity control, adaptive Light/Dark readability dim scrim, and rounded-corner clipping.
 */
public final class ZBoardWallpaperManager {
    private static final String WALLPAPER_DIR = "zboard_wallpaper";
    private static final String WALLPAPER_FILE = "custom_wallpaper.jpg";
    private static final int MAX_IMPORT_DIM = 1280;
    private static final int BLUR_SAMPLE_MAX_DIM = 320;

    private static volatile String sCachedPath = "";
    private static volatile long sCachedMtime = -1L;
    private static volatile int sCachedBlur = -1;
    private static volatile Bitmap sCachedBitmap;

    private ZBoardWallpaperManager() {
    }

    public static synchronized void clearCache() {
        sCachedPath = "";
        sCachedMtime = -1L;
        sCachedBlur = -1;
        sCachedBitmap = null;
    }

    public static File importWallpaper(Context context, Uri uri) {
        if (context == null || uri == null) return null;
        File dir = new File(context.getFilesDir(), WALLPAPER_DIR);
        if (!dir.exists() && !dir.mkdirs()) return null;

        File temp = new File(dir, ".tmp_" + System.currentTimeMillis());
        try (InputStream in = context.getContentResolver().openInputStream(uri);
             FileOutputStream out = new FileOutputStream(temp)) {
            if (in == null) return null;
            byte[] buf = new byte[16384];
            int n;
            while ((n = in.read(buf)) != -1) {
                out.write(buf, 0, n);
            }
        } catch (Throwable ignored) {
            temp.delete();
            return null;
        }

        Bitmap decoded = decodeSampled(temp, MAX_IMPORT_DIM);
        if (decoded != null) {
            decoded = ZBoardFixes.orient(decoded, temp);
        }
        temp.delete();
        if (decoded == null) return null;

        File target = new File(dir, WALLPAPER_FILE);
        File writeTmp = new File(dir, ".out_" + System.currentTimeMillis());
        try (FileOutputStream out = new FileOutputStream(writeTmp)) {
            boolean ok = decoded.compress(Bitmap.CompressFormat.JPEG, 90, out);
            if (!ok) {
                writeTmp.delete();
                return null;
            }
        } catch (Throwable ignored) {
            writeTmp.delete();
            return null;
        } finally {
            decoded.recycle();
        }

        if (target.exists()) target.delete();
        if (!writeTmp.renameTo(target)) {
            writeTmp.delete();
            return null;
        }

        SharedPreferences sp = ZBoardPrefs.prefs(context);
        if (sp != null) {
            sp.edit().putString(ZBoardPrefs.KEY_WALLPAPER_PATH, target.getAbsolutePath()).commit();
        }
        clearCache();
        ZBoardPrefs.notifyChanged();
        return target;
    }

    public static void removeWallpaper(Context context) {
        if (context == null) return;
        SharedPreferences sp = ZBoardPrefs.prefs(context);
        if (sp != null) {
            String path = sp.getString(ZBoardPrefs.KEY_WALLPAPER_PATH, "");
            if (path != null && !path.isEmpty()) {
                try {
                    new File(path).delete();
                } catch (Throwable ignored) {
                }
            }
            sp.edit().remove(ZBoardPrefs.KEY_WALLPAPER_PATH).commit();
        }
        try {
            File def = new File(new File(context.getFilesDir(), WALLPAPER_DIR), WALLPAPER_FILE);
            if (def.exists()) def.delete();
        } catch (Throwable ignored) {
        }
        clearCache();
        ZBoardPrefs.notifyChanged();
    }

    public static Bitmap loadThumbnail(String path, int maxDim) {
        if (path == null || path.isEmpty()) return null;
        File f = new File(path);
        if (!f.exists() || !f.canRead()) return null;
        return decodeSampled(f, Math.max(64, maxDim));
    }

    public static Bitmap getOrLoadBitmap(String path, int blurRadius) {
        if (path == null || path.isEmpty()) return null;
        File f = new File(path);
        if (!f.exists() || !f.canRead()) return null;
        long mtime = f.lastModified();
        int clampedBlur = Math.max(0, Math.min(25, blurRadius));

        Bitmap local = sCachedBitmap;
        if (local != null && !local.isRecycled()
                && path.equals(sCachedPath)
                && sCachedMtime == mtime
                && sCachedBlur == clampedBlur) {
            return local;
        }

        synchronized (ZBoardWallpaperManager.class) {
            local = sCachedBitmap;
            if (local != null && !local.isRecycled()
                    && path.equals(sCachedPath)
                    && sCachedMtime == mtime
                    && sCachedBlur == clampedBlur) {
                return local;
            }
            int decodeMax = clampedBlur > 0 ? BLUR_SAMPLE_MAX_DIM : MAX_IMPORT_DIM;
            Bitmap bm = decodeSampled(f, decodeMax);
            if (bm == null) return null;
            if (clampedBlur > 0) {
                Bitmap blurred = fastStackBlur(bm, clampedBlur);
                if (blurred != bm) {
                    bm.recycle();
                }
                bm = blurred;
            }
            sCachedPath = path;
            sCachedMtime = mtime;
            sCachedBlur = clampedBlur;
            sCachedBitmap = bm;
            return bm;
        }
    }

    private static Bitmap decodeSampled(File file, int maxDim) {
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(file.getAbsolutePath(), bounds);
            int w = bounds.outWidth;
            int h = bounds.outHeight;
            if (w <= 0 || h <= 0) return null;

            int sample = 1;
            int largest = Math.max(w, h);
            while ((largest / sample) > maxDim * 2) {
                sample *= 2;
            }

            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = sample;
            opts.inPreferredConfig = Bitmap.Config.ARGB_8888;
            Bitmap raw = BitmapFactory.decodeFile(file.getAbsolutePath(), opts);
            if (raw == null) return null;

            int rw = raw.getWidth();
            int rh = raw.getHeight();
            int rMax = Math.max(rw, rh);
            if (rMax <= maxDim) return raw;

            float scale = (float) maxDim / (float) rMax;
            int tw = Math.max(1, Math.round(rw * scale));
            int th = Math.max(1, Math.round(rh * scale));
            Bitmap scaled = Bitmap.createScaledBitmap(raw, tw, th, true);
            if (scaled != raw) raw.recycle();
            return scaled;
        } catch (Throwable ignored) {
            return null;
        }
    }

    /**
     * Pure-Java StackBlur (Mario Klingemann algorithm) — fast, zero Renderscript dependency,
     * works reliably on every Android version.
     */
    private static Bitmap fastStackBlur(Bitmap sentBitmap, int radius) {
        if (radius < 1 || sentBitmap == null) return sentBitmap;
        Bitmap bitmap = sentBitmap.copy(Bitmap.Config.ARGB_8888, true);
        if (bitmap == null) return sentBitmap;

        // Fast native Rust StackBlur path (zero external deps, safe fallback to pure Java).
        if (ZBoardNativeCore.blurBitmapInPlace(bitmap, radius)) {
            return bitmap;
        }

        int w = bitmap.getWidth();
        int h = bitmap.getHeight();
        int[] pix = new int[w * h];
        bitmap.getPixels(pix, 0, w, 0, 0, w, h);

        int wm = w - 1;
        int hm = h - 1;
        int wh = w * h;
        int div = radius + radius + 1;

        int[] r = new int[wh];
        int[] g = new int[wh];
        int[] b = new int[wh];
        int rsum, gsum, bsum, x, y, i, p, yp, yi, yw;
        int[] vmin = new int[Math.max(w, h)];

        int divsum = (div + 1) >> 1;
        divsum *= divsum;
        int[] dv = new int[256 * divsum];
        for (i = 0; i < 256 * divsum; i++) {
            dv[i] = (i / divsum);
        }

        yw = yi = 0;
        int[][] stack = new int[div][3];
        int stackpointer;
        int stackstart;
        int[] sir;
        int rbs;
        int r1 = radius + 1;
        int routsum, goutsum, boutsum;
        int rinsum, ginsum, binsum;

        for (y = 0; y < h; y++) {
            rinsum = ginsum = binsum = routsum = goutsum = boutsum = rsum = gsum = bsum = 0;
            for (i = -radius; i <= radius; i++) {
                p = pix[yi + Math.min(wm, Math.max(i, 0))];
                sir = stack[i + radius];
                sir[0] = (p & 0xff0000) >> 16;
                sir[1] = (p & 0x00ff00) >> 8;
                sir[2] = (p & 0x0000ff);
                rbs = r1 - Math.abs(i);
                rsum += sir[0] * rbs;
                gsum += sir[1] * rbs;
                bsum += sir[2] * rbs;
                if (i > 0) {
                    rinsum += sir[0];
                    ginsum += sir[1];
                    binsum += sir[2];
                } else {
                    routsum += sir[0];
                    goutsum += sir[1];
                    boutsum += sir[2];
                }
            }
            stackpointer = radius;

            for (x = 0; x < w; x++) {
                r[yi] = dv[rsum];
                g[yi] = dv[gsum];
                b[yi] = dv[bsum];

                rsum -= routsum;
                gsum -= goutsum;
                bsum -= boutsum;

                stackstart = stackpointer - radius + div;
                sir = stack[stackstart % div];

                routsum -= sir[0];
                goutsum -= sir[1];
                boutsum -= sir[2];

                if (y == 0) {
                    vmin[x] = Math.min(x + radius + 1, wm);
                }
                p = pix[yw + vmin[x]];

                sir[0] = (p & 0xff0000) >> 16;
                sir[1] = (p & 0x00ff00) >> 8;
                sir[2] = (p & 0x0000ff);

                rinsum += sir[0];
                ginsum += sir[1];
                binsum += sir[2];

                rsum += rinsum;
                gsum += ginsum;
                bsum += binsum;

                stackpointer = (stackpointer + 1) % div;
                sir = stack[(stackpointer) % div];

                routsum += sir[0];
                goutsum += sir[1];
                boutsum += sir[2];

                rinsum -= sir[0];
                ginsum -= sir[1];
                binsum -= sir[2];

                yi++;
            }
            yw += w;
        }

        for (x = 0; x < w; x++) {
            rinsum = ginsum = binsum = routsum = goutsum = boutsum = rsum = gsum = bsum = 0;
            yp = -radius * w;
            for (i = -radius; i <= radius; i++) {
                yi = Math.max(0, yp) + x;
                sir = stack[i + radius];
                sir[0] = r[yi];
                sir[1] = g[yi];
                sir[2] = b[yi];
                rbs = r1 - Math.abs(i);
                rsum += r[yi] * rbs;
                gsum += g[yi] * rbs;
                bsum += b[yi] * rbs;
                if (i > 0) {
                    rinsum += sir[0];
                    ginsum += sir[1];
                    binsum += sir[2];
                } else {
                    routsum += sir[0];
                    goutsum += sir[1];
                    boutsum += sir[2];
                }
                if (i < hm) {
                    yp += w;
                }
            }
            yi = x;
            stackpointer = radius;
            for (y = 0; y < h; y++) {
                pix[yi] = (0xff000000 & pix[yi]) | (dv[rsum] << 16) | (dv[gsum] << 8) | dv[bsum];

                rsum -= routsum;
                gsum -= goutsum;
                bsum -= boutsum;

                stackstart = stackpointer - radius + div;
                sir = stack[stackstart % div];

                routsum -= sir[0];
                goutsum -= sir[1];
                boutsum -= sir[2];

                if (x == 0) {
                    vmin[y] = Math.min(y + r1, hm) * w;
                }
                p = x + vmin[y];

                sir[0] = r[p];
                sir[1] = g[p];
                sir[2] = b[p];

                rinsum += sir[0];
                ginsum += sir[1];
                binsum += sir[2];

                rsum += rinsum;
                gsum += ginsum;
                bsum += binsum;

                stackpointer = (stackpointer + 1) % div;
                sir = stack[stackpointer];

                routsum += sir[0];
                goutsum += sir[1];
                boutsum += sir[2];

                rinsum -= sir[0];
                ginsum -= sir[1];
                binsum -= sir[2];

                yi += w;
            }
        }

        bitmap.setPixels(pix, 0, w, 0, 0, w, h);
        return bitmap;
    }

    /**
     * Drawable that renders the custom wallpaper CENTER_CROP with rounded corners,
     * tweakable opacity, and Light/Dark readability dim scrim.
     */
    public static final class WallpaperDrawable extends Drawable {
        private final Paint bitmapPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        private final Paint scrimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path clipPath = new Path();
        private final RectF boundsF = new RectF();
        private final Rect srcRect = new Rect();
        private final RectF dstRect = new RectF();

        private Bitmap bitmap;
        private int opacityPct = 75;
        private int dimPct = 25;
        private boolean dark = true;
        private float topRadius;
        private float bottomRadius;
        private int alpha = 255;

        public void update(Bitmap bm, int opacityPct, int dimPct, boolean dark,
                           float topRadius, float bottomRadius) {
            this.bitmap = bm;
            this.opacityPct = Math.max(0, Math.min(100, opacityPct));
            this.dimPct = Math.max(0, Math.min(85, dimPct));
            this.dark = dark;
            this.topRadius = Math.max(0f, topRadius);
            this.bottomRadius = Math.max(0f, bottomRadius);
            invalidateSelf();
        }

        @Override
        public void draw(Canvas canvas) {
            Bitmap bm = this.bitmap;
            if (bm == null || bm.isRecycled()) return;
            Rect b = getBounds();
            int vw = b.width();
            int vh = b.height();
            if (vw <= 0 || vh <= 0) return;

            int bmAlpha = Math.round((opacityPct / 100f) * alpha);
            if (bmAlpha <= 0) return;

            boundsF.set(b);
            int saved = -1;
            if (topRadius > 0.5f || bottomRadius > 0.5f) {
                clipPath.reset();
                clipPath.addRoundRect(boundsF, new float[]{
                        topRadius, topRadius,
                        topRadius, topRadius,
                        bottomRadius, bottomRadius,
                        bottomRadius, bottomRadius
                }, Path.Direction.CW);
                saved = canvas.save();
                canvas.clipPath(clipPath);
            }

            // CENTER_CROP mapping
            int bw = bm.getWidth();
            int bh = bm.getHeight();
            float scale = Math.max((float) vw / bw, (float) vh / bh);
            float cropW = vw / scale;
            float cropH = vh / scale;
            int sx = Math.max(0, Math.round((bw - cropW) * 0.5f));
            int sy = Math.max(0, Math.round((bh - cropH) * 0.5f));
            srcRect.set(sx, sy, Math.min(bw, Math.round(sx + cropW)), Math.min(bh, Math.round(sy + cropH)));
            dstRect.set(b);

            bitmapPaint.setAlpha(bmAlpha);
            canvas.drawBitmap(bm, srcRect, dstRect, bitmapPaint);

            // Adaptive Light/Dark readability dim scrim
            if (dimPct > 0) {
                int scrimA = Math.round((dimPct / 100f) * (bmAlpha / 255f) * 255f);
                scrimPaint.setColor(dark
                        ? Color.argb(scrimA, 0x06, 0x06, 0x0B)
                        : Color.argb(scrimA, 0xF5, 0xF6, 0xFA));
                canvas.drawRect(boundsF, scrimPaint);
            }

            if (saved != -1) {
                canvas.restoreToCount(saved);
            }
        }

        @Override
        public void setAlpha(int alpha) {
            this.alpha = Math.max(0, Math.min(255, alpha));
            invalidateSelf();
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            bitmapPaint.setColorFilter(colorFilter);
            invalidateSelf();
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
