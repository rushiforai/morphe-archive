package dev.jason.gboardpatches.extension.spacebarlogo;

import android.content.res.Resources;
import android.graphics.*;
import android.graphics.drawable.*;
import android.os.Build;
import java.io.*;
import java.util.Base64;

public final class GboardSpacebarLogoImages {
    public static final int MAX_IMPORT_BYTES = 8 * 1024 * 1024;
    private static final long MAX_SOURCE_PIXELS = 40_000_000L;
    private static final int THEME_SAMPLE_PX = 48;
    private static Bitmap googleBitmap, cachedImage;
    private static boolean googleLoaded;
    private static String cachedImageValue;
    private GboardSpacebarLogoImages() {}

    public static String importImage(byte[] source) throws IOException {
        if (source == null || source.length == 0 || source.length > MAX_IMPORT_BYTES) throw new IOException("Image is empty or too large");
        BitmapFactory.Options bounds = bounds(source);
        if (!("image/png".equals(bounds.outMimeType) || "image/jpeg".equals(bounds.outMimeType)
                || "image/webp".equals(bounds.outMimeType)) || bounds.outWidth <= 0 || bounds.outHeight <= 0
                || (long) bounds.outWidth * bounds.outHeight > MAX_SOURCE_PIXELS || Math.max(bounds.outWidth, bounds.outHeight) > 16384) {
            throw new IOException("Unsupported image or dimensions");
        }
        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inPreferredConfig = Bitmap.Config.ARGB_8888; opts.inSampleSize = 1;
        float targetScale = fitScale(bounds.outWidth, bounds.outHeight);
        while (bounds.outWidth / (opts.inSampleSize * 2f) >= bounds.outWidth * targetScale * 2f
                && bounds.outHeight / (opts.inSampleSize * 2f) >= bounds.outHeight * targetScale * 2f) opts.inSampleSize *= 2;
        Bitmap decoded = BitmapFactory.decodeByteArray(source, 0, source.length, opts);
        if (decoded == null) throw new IOException("Image could not be decoded");
        Bitmap trimmed = trimTransparentBorders(decoded), scaled = trimmed;
        try {
            float scale = fitScale(trimmed.getWidth(), trimmed.getHeight());
            if (scale < 1f) {
                scaled = Bitmap.createScaledBitmap(trimmed,
                        Math.max(1, Math.min(GboardSpacebarLogoContract.MAX_IMAGE_WIDTH, Math.round(trimmed.getWidth() * scale))),
                        Math.max(1, Math.min(GboardSpacebarLogoContract.MAX_IMAGE_HEIGHT, Math.round(trimmed.getHeight() * scale))), true);
            }
            return Base64.getEncoder().encodeToString(encodeBounded(scaled));
        } finally {
            if (scaled != trimmed) scaled.recycle(); if (trimmed != decoded) trimmed.recycle(); decoded.recycle();
        }
    }

    static float fitScale(int w, int h) {
        return Math.min(1f, Math.min((float) GboardSpacebarLogoContract.MAX_IMAGE_WIDTH / w,
                (float) GboardSpacebarLogoContract.MAX_IMAGE_HEIGHT / h));
    }

    static Bitmap trimTransparentBorders(Bitmap bitmap) {
        if (bitmap == null || !bitmap.hasAlpha()) return bitmap;
        int w = bitmap.getWidth(), h = bitmap.getHeight(), top = -1, bottom = -1, left = w, right = -1;
        int[] row = new int[w];
        for (int y = 0; y < h; y++) {
            bitmap.getPixels(row, 0, w, 0, y, w, 1); int first = -1, last = -1;
            for (int x = 0; x < w; x++) if ((row[x] >>> 24) != 0) { if (first < 0) first = x; last = x; }
            if (first < 0) continue; if (top < 0) top = y; bottom = y;
            left = Math.min(left, first); right = Math.max(right, last);
        }
        return top < 0 || (top == 0 && left == 0 && bottom == h - 1 && right == w - 1)
                ? bitmap : Bitmap.createBitmap(bitmap, left, top, right - left + 1, bottom - top + 1);
    }

    private static byte[] encodeBounded(Bitmap bitmap) throws IOException {
        byte[] png = compress(bitmap, Bitmap.CompressFormat.PNG, 100);
        if (png != null && png.length <= GboardSpacebarLogoContract.MAX_IMAGE_BYTES) return png;
        Bitmap.CompressFormat webp = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
                ? Bitmap.CompressFormat.WEBP_LOSSY : Bitmap.CompressFormat.WEBP;
        for (int q = 90; q >= 50; q -= 10) {
            byte[] encoded = compress(bitmap, webp, q);
            if (encoded != null && encoded.length <= GboardSpacebarLogoContract.MAX_IMAGE_BYTES) return encoded;
        }
        throw new IOException("Image could not be saved");
    }

    private static byte[] compress(Bitmap bitmap, Bitmap.CompressFormat fmt, int q) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        return bitmap.compress(fmt, q, out) ? out.toByteArray() : null;
    }

    public static synchronized Drawable googleDrawable(Resources resources) {
        if (!googleLoaded) {
            googleLoaded = true;
            try { googleBitmap = decodeStored(Base64.getDecoder().decode(GboardSpacebarLogoImageData.base64())); } catch (RuntimeException ignored) {}
        }
        return googleBitmap == null ? null : new BitmapDrawable(resources, googleBitmap);
    }

    public static synchronized Drawable customDrawable(Resources resources, String imageValue) {
        String value = GboardSpacebarLogoContract.boundedImageValue(imageValue);
        if (!value.equals(cachedImageValue)) {
            cachedImageValue = value; cachedImage = null;
            try {
                if (!value.isEmpty()) {
                    Bitmap stored = decodeStored(Base64.getDecoder().decode(value));
                    cachedImage = trimTransparentBorders(stored);
                    if (stored != null && cachedImage != stored) stored.recycle();
                }
            } catch (RuntimeException ignored) {}
        }
        return cachedImage == null ? null : new BitmapDrawable(resources, cachedImage);
    }

    public static Integer sampleIconColor(Drawable icon) {
        if (icon == null) return null;
        Bitmap bitmap = Bitmap.createBitmap(THEME_SAMPLE_PX, THEME_SAMPLE_PX, Bitmap.Config.ARGB_8888);
        try {
            icon.setBounds(0, 0, THEME_SAMPLE_PX, THEME_SAMPLE_PX); icon.draw(new Canvas(bitmap));
            int[] px = new int[THEME_SAMPLE_PX * THEME_SAMPLE_PX];
            bitmap.getPixels(px, 0, THEME_SAMPLE_PX, 0, 0, THEME_SAMPLE_PX, THEME_SAMPLE_PX);
            return mostOpaqueColor(px);
        } finally { bitmap.recycle(); }
    }

    static Integer mostOpaqueColor(int[] pixels) {
        int maxAlpha = 0; for (int p : pixels) maxAlpha = Math.max(maxAlpha, p >>> 24);
        if (maxAlpha == 0) return null;
        long r = 0, g = 0, b = 0, count = 0;
        for (int p : pixels) if ((p >>> 24) == maxAlpha) { r += (p >> 16) & 0xFF; g += (p >> 8) & 0xFF; b += p & 0xFF; count++; }
        return (maxAlpha << 24) | ((int) Math.round((double) r / count) << 16)
                | ((int) Math.round((double) g / count) << 8) | (int) Math.round((double) b / count);
    }

    private static BitmapFactory.Options bounds(byte[] bytes) {
        BitmapFactory.Options o = new BitmapFactory.Options(); o.inJustDecodeBounds = true;
        BitmapFactory.decodeByteArray(bytes, 0, bytes.length, o); return o;
    }

    private static Bitmap decodeStored(byte[] bytes) {
        if (bytes.length == 0 || bytes.length > GboardSpacebarLogoContract.MAX_IMAGE_BYTES) return null;
        BitmapFactory.Options b = bounds(bytes);
        if (!("image/png".equals(b.outMimeType) || "image/webp".equals(b.outMimeType))
                || b.outWidth <= 0 || b.outHeight <= 0
                || b.outWidth > GboardSpacebarLogoContract.MAX_IMAGE_WIDTH
                || b.outHeight > GboardSpacebarLogoContract.MAX_IMAGE_HEIGHT) return null;
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
    }
}
