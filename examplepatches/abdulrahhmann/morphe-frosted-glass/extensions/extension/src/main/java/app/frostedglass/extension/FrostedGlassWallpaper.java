package app.frostedglass.extension;

import android.app.WallpaperManager;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Shader;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.ParcelFileDescriptor;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

/**
 * Loads the Lock Screen wallpaper (or a user-picked wallpaper image) and caches:
 * 1. A vibrant, softly blurred full-screen backdrop for the Activity window.
 * 2. A screen-space aligned refraction map BitmapShader (moderately blurred so curved
 *    iOS 26 Liquid Glass rims visibly bend luminous bokeh & chromatic dispersion).
 * 3. Dominant vibrant accent color & ambient luminance for adaptive glass contrast.
 */
final class FrostedGlassWallpaper {

    private static final String CUSTOM_WALLPAPER_FILE = "frosted_glass_wallpaper.jpg";
    private static final int MAX_DECODE_DIM = 540;
    private static final float SATURATION_BOOST = 1.44f;

    private static Bitmap cachedSource;
    private static int cachedAccentColor = 0;
    private static float cachedSourceLuminance = 0.35f;

    private static Bitmap cachedBlurred;
    private static Bitmap cachedRefractionBmp;
    private static BitmapShader cachedRefractionShader;
    private static int cachedRefractionScreenW = -1;
    private static int cachedRefractionScreenH = -1;

    private static int cachedBlurRadius = -1;
    private static int cachedTintColor = 0;
    private static int cachedDimmer = Integer.MIN_VALUE;
    private static boolean cachedGrain = false;
    private static boolean cachedAutoAccent = false;
    private static boolean triedSystemLockWallpaper = false;

    private FrostedGlassWallpaper() {
    }

    static void invalidateCache() {
        cachedSource = null;
        cachedAccentColor = 0;
        cachedSourceLuminance = 0.35f;
        cachedBlurred = null;
        cachedRefractionBmp = null;
        cachedRefractionShader = null;
        cachedRefractionScreenW = -1;
        cachedRefractionScreenH = -1;
        cachedBlurRadius = -1;
        cachedDimmer = Integer.MIN_VALUE;
        triedSystemLockWallpaper = false;
    }

    static boolean hasCustomWallpaper(Context context) {
        return getCustomWallpaperFile(context).exists();
    }

    static int getCachedAccentColor() {
        return cachedAccentColor;
    }

    static boolean isSceneDark(int tintColor) {
        float tintAlpha = Color.alpha(tintColor) / 255f;
        float tintLuma = (0.299f * Color.red(tintColor)
                + 0.587f * Color.green(tintColor)
                + 0.114f * Color.blue(tintColor)) / 255f;
        float combined = cachedSourceLuminance * (1f - tintAlpha) + tintLuma * tintAlpha;
        return combined < 0.54f;
    }

    static boolean saveCustomWallpaper(Context context, Uri uri) {
        if (context == null || uri == null) {
            return false;
        }
        try (InputStream in = context.getContentResolver().openInputStream(uri)) {
            if (in == null) {
                return false;
            }
            Bitmap decoded = decodeSampledStream(in);
            if (decoded == null) {
                return false;
            }
            File outFile = getCustomWallpaperFile(context);
            try (FileOutputStream out = new FileOutputStream(outFile)) {
                decoded.compress(Bitmap.CompressFormat.JPEG, 92, out);
            }
            invalidateCache();
            cachedSource = decoded;
            analyzeWallpaperStats(decoded);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    static void clearCustomWallpaper(Context context) {
        try {
            File f = getCustomWallpaperFile(context);
            if (f.exists()) {
                f.delete();
            }
        } catch (Throwable ignored) {
        }
        invalidateCache();
    }

    /**
     * Returns a ready-to-draw blurred, vibrant, dimmed & tinted BitmapDrawable
     * of the lock screen wallpaper (or picked image), or null if neither is accessible.
     */
    static Drawable getBlurredBackdropDrawable(
            Context context,
            int blurRadiusPx,
            int tintColor,
            int dimmerPercent,
            boolean grainEnabled,
            boolean autoAccent
    ) {
        Bitmap backdrop = ensureBitmaps(context, blurRadiusPx, tintColor, dimmerPercent, grainEnabled, autoAccent);
        if (backdrop == null || backdrop.isRecycled()) {
            return null;
        }
        return new BitmapDrawable(context.getResources(), backdrop);
    }

    /**
     * Returns a screen-space aligned BitmapShader for real-time AGSL / Canvas optical edge refraction.
     * The shader maps window pixel coordinates (0..screenW, 0..screenH) center-cropped onto the
     * vibrant refraction bitmap.
     */
    static BitmapShader getRefractionShader(
            Context context,
            int screenW,
            int screenH,
            int blurRadiusPx,
            int tintColor,
            int dimmerPercent,
            boolean grainEnabled,
            boolean autoAccent
    ) {
        if (screenW <= 0 || screenH <= 0) {
            return null;
        }
        Bitmap backdrop = ensureBitmaps(context, blurRadiusPx, tintColor, dimmerPercent, grainEnabled, autoAccent);
        if (backdrop == null || cachedRefractionBmp == null || cachedRefractionBmp.isRecycled()) {
            return null;
        }
        if (cachedRefractionShader != null
                && cachedRefractionScreenW == screenW
                && cachedRefractionScreenH == screenH) {
            return cachedRefractionShader;
        }

        BitmapShader shader = new BitmapShader(
                cachedRefractionBmp, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
        Matrix matrix = new Matrix();
        float bw = cachedRefractionBmp.getWidth();
        float bh = cachedRefractionBmp.getHeight();
        float scale = Math.max(screenW / bw, screenH / bh);
        float dx = (screenW - bw * scale) * 0.5f;
        float dy = (screenH - bh * scale) * 0.5f;
        matrix.setScale(scale, scale);
        matrix.postTranslate(dx, dy);
        shader.setLocalMatrix(matrix);

        cachedRefractionShader = shader;
        cachedRefractionScreenW = screenW;
        cachedRefractionScreenH = screenH;
        return shader;
    }

    private static Bitmap ensureBitmaps(
            Context context,
            int blurRadiusPx,
            int tintColor,
            int dimmerPercent,
            boolean grainEnabled,
            boolean autoAccent
    ) {
        Bitmap source = loadSourceBitmap(context);
        if (source == null || source.isRecycled()) {
            return null;
        }

        int scaledRadius = Math.max(0, Math.min(48, Math.round(blurRadiusPx * 0.30f)));

        if (cachedBlurred != null
                && !cachedBlurred.isRecycled()
                && cachedRefractionBmp != null
                && !cachedRefractionBmp.isRecycled()
                && cachedBlurRadius == scaledRadius
                && cachedTintColor == tintColor
                && cachedDimmer == dimmerPercent
                && cachedGrain == grainEnabled
                && cachedAutoAccent == autoAccent) {
            return cachedBlurred;
        }

        // 1. Render vibrant saturated + brightness-adjusted base bitmap.
        Bitmap vibrantBase = Bitmap.createBitmap(
                source.getWidth(), source.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas baseCanvas = new Canvas(vibrantBase);
        Paint basePaint = new Paint(Paint.FILTER_BITMAP_FLAG);
        ColorMatrix cm = new ColorMatrix();
        cm.setSaturation(SATURATION_BOOST);
        if (dimmerPercent != 0) {
            float scale = Math.max(0.35f, Math.min(1.38f, 1.0f + (dimmerPercent / 100f)));
            ColorMatrix bright = new ColorMatrix(new float[]{
                    scale, 0, 0, 0, 0,
                    0, scale, 0, 0, 0,
                    0, 0, scale, 0, 0,
                    0, 0, 0, 1, 0
            });
            cm.postConcat(bright);
        }
        basePaint.setColorFilter(new ColorMatrixColorFilter(cm));
        baseCanvas.drawBitmap(source, 0, 0, basePaint);

        // 2. Build refraction map with gentler blur so curved glass rims bend vivid color gradients.
        Bitmap refractBmp = vibrantBase.copy(Bitmap.Config.ARGB_8888, true);
        int refractRadius = scaledRadius <= 2 ? scaledRadius : Math.max(3, Math.round(scaledRadius * 0.45f));
        if (refractRadius > 0) {
            stackBlur(refractBmp, refractRadius);
        }

        // 3. Build full-screen dreamy backdrop bitmap.
        Bitmap working = vibrantBase;
        if (scaledRadius > 0) {
            stackBlur(working, scaledRadius);
        }

        // 4. Apply glass tint (or Dynamic Accent extracted from the wallpaper).
        int effectiveTint = tintColor;
        if (autoAccent && cachedAccentColor != 0) {
            int alpha = Color.alpha(tintColor) > 0 ? Color.alpha(tintColor) : 0x2C;
            effectiveTint = (alpha << 24) | (cachedAccentColor & 0x00FFFFFF);
        }
        if (Color.alpha(effectiveTint) > 0) {
            Paint tintPaint = new Paint();
            tintPaint.setColor(effectiveTint);
            Canvas c = new Canvas(working);
            c.drawRect(new Rect(0, 0, working.getWidth(), working.getHeight()), tintPaint);
        }

        // 5. Optional subtle micro-grain directly baked into the cached backdrop bitmap.
        if (grainEnabled) {
            applyFrostedGrain(working);
        }

        cachedBlurred = working;
        cachedRefractionBmp = refractBmp;
        cachedRefractionShader = null;
        cachedRefractionScreenW = -1;
        cachedRefractionScreenH = -1;
        cachedBlurRadius = scaledRadius;
        cachedTintColor = tintColor;
        cachedDimmer = dimmerPercent;
        cachedGrain = grainEnabled;
        cachedAutoAccent = autoAccent;
        return working;
    }

    /**
     * Extracts dominant vibrant accent color and average luminance from the wallpaper bitmap.
     */
    private static void analyzeWallpaperStats(Bitmap bmp) {
        if (bmp == null || bmp.isRecycled()) {
            cachedAccentColor = 0;
            cachedSourceLuminance = 0.35f;
            return;
        }
        int w = bmp.getWidth();
        int h = bmp.getHeight();
        int stepX = Math.max(1, w / 24);
        int stepY = Math.max(1, h / 24);
        float[] hsv = new float[3];
        double rSum = 0, gSum = 0, bSum = 0, weightSum = 0;
        double lumaSum = 0;
        int sampleCount = 0;

        for (int y = 0; y < h; y += stepY) {
            for (int x = 0; x < w; x += stepX) {
                int pixel = bmp.getPixel(x, y);
                int r = Color.red(pixel);
                int g = Color.green(pixel);
                int b = Color.blue(pixel);
                lumaSum += (0.299 * r + 0.587 * g + 0.114 * b) / 255.0;
                sampleCount++;

                Color.colorToHSV(pixel, hsv);
                float weight = 0.2f + (hsv[1] * 2.2f) * (1.0f - Math.abs(hsv[2] - 0.55f));
                rSum += r * weight;
                gSum += g * weight;
                bSum += b * weight;
                weightSum += weight;
            }
        }
        if (sampleCount > 0) {
            cachedSourceLuminance = (float) (lumaSum / sampleCount);
        }
        if (weightSum > 0) {
            int r = Math.min(255, Math.max(0, (int) Math.round(rSum / weightSum)));
            int g = Math.min(255, Math.max(0, (int) Math.round(gSum / weightSum)));
            int b = Math.min(255, Math.max(0, (int) Math.round(bSum / weightSum)));
            cachedAccentColor = Color.rgb(r, g, b);
        }
    }

    private static void applyFrostedGrain(Bitmap bitmap) {
        int w = bitmap.getWidth();
        int h = bitmap.getHeight();
        int[] pix = new int[w * h];
        bitmap.getPixels(pix, 0, w, 0, 0, w, h);

        int seed = 0x5F3759DF;
        for (int i = 0; i < pix.length; i++) {
            seed ^= (seed << 13);
            seed ^= (seed >>> 17);
            seed ^= (seed << 5);
            int delta = (seed & 15) - 7;
            int p = pix[i];
            int r = clampByte(((p >> 16) & 0xFF) + delta);
            int g = clampByte(((p >> 8) & 0xFF) + delta);
            int b = clampByte((p & 0xFF) + delta);
            pix[i] = (p & 0xFF000000) | (r << 16) | (g << 8) | b;
        }
        bitmap.setPixels(pix, 0, w, 0, 0, w, h);
    }

    private static int clampByte(int v) {
        if (v < 0) return 0;
        if (v > 255) return 255;
        return v;
    }

    private static Bitmap loadSourceBitmap(Context context) {
        if (cachedSource != null && !cachedSource.isRecycled()) {
            return cachedSource;
        }

        File customFile = getCustomWallpaperFile(context);
        if (customFile.exists()) {
            try {
                Bitmap bmp = decodeSampledFile(customFile);
                if (bmp != null) {
                    cachedSource = bmp;
                    analyzeWallpaperStats(bmp);
                    return bmp;
                }
            } catch (Throwable ignored) {
            }
        }

        if (!triedSystemLockWallpaper) {
            triedSystemLockWallpaper = true;
            Bitmap lockBmp = tryReadSystemWallpaper(context, WallpaperManager.FLAG_LOCK);
            if (lockBmp == null) {
                lockBmp = tryReadSystemWallpaper(context, WallpaperManager.FLAG_SYSTEM);
            }
            if (lockBmp != null) {
                cachedSource = lockBmp;
                analyzeWallpaperStats(lockBmp);
                return lockBmp;
            }
        }

        return null;
    }

    private static Bitmap tryReadSystemWallpaper(Context context, int which) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) {
            return null;
        }
        ParcelFileDescriptor pfd = null;
        try {
            WallpaperManager wm = WallpaperManager.getInstance(context.getApplicationContext());
            pfd = wm.getWallpaperFile(which);
            if (pfd == null) {
                return null;
            }
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeFileDescriptor(pfd.getFileDescriptor(), null, bounds);

            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = computeSampleSize(bounds.outWidth, bounds.outHeight);
            opts.inPreferredConfig = Bitmap.Config.ARGB_8888;
            return BitmapFactory.decodeFileDescriptor(pfd.getFileDescriptor(), null, opts);
        } catch (Throwable ignored) {
            return null;
        } finally {
            if (pfd != null) {
                try {
                    pfd.close();
                } catch (Throwable ignored) {
                }
            }
        }
    }

    private static Bitmap decodeSampledFile(File file) {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(file.getAbsolutePath(), bounds);

        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inSampleSize = computeSampleSize(bounds.outWidth, bounds.outHeight);
        opts.inPreferredConfig = Bitmap.Config.ARGB_8888;
        return BitmapFactory.decodeFile(file.getAbsolutePath(), opts);
    }

    private static Bitmap decodeSampledStream(InputStream in) {
        Bitmap full = BitmapFactory.decodeStream(in);
        if (full == null) {
            return null;
        }
        int w = full.getWidth();
        int h = full.getHeight();
        int max = Math.max(w, h);
        if (max <= MAX_DECODE_DIM) {
            return full;
        }
        float scale = MAX_DECODE_DIM / (float) max;
        int newW = Math.max(1, Math.round(w * scale));
        int newH = Math.max(1, Math.round(h * scale));
        Bitmap scaled = Bitmap.createScaledBitmap(full, newW, newH, true);
        if (scaled != full) {
            full.recycle();
        }
        return scaled;
    }

    private static int computeSampleSize(int width, int height) {
        int max = Math.max(width, height);
        int sample = 1;
        while (max / (sample * 2) >= MAX_DECODE_DIM) {
            sample *= 2;
        }
        return sample;
    }

    private static File getCustomWallpaperFile(Context context) {
        return new File(context.getApplicationContext().getFilesDir(), CUSTOM_WALLPAPER_FILE);
    }

    private static void stackBlur(Bitmap bitmap, int radius) {
        if (radius < 1) {
            return;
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
                sir = stack[stackpointer % div];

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
                pix[yi] = (0xff000000) | (dv[rsum] << 16) | (dv[gsum] << 8) | dv[bsum];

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
    }
}
