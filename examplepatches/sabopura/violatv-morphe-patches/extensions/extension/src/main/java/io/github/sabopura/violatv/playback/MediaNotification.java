package io.github.sabopura.violatv.playback;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.os.Bundle;
import android.os.Parcelable;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Cleans up Twitch's background media notification card on Android 13+ and One UI:
 *  1. Skips the channel profile banner URL (often a text/schedule collage) so Twitch loads the square avatar logo.
 *  2. Formats the notification subtitle as the clean game/category name instead of screaming "PLAYING JUST CHATTING".
 *  3. Replaces ALBUM_ART with a smooth, dithered dark atmospheric gradient sampled from the channel avatar's dominant
 *     hue (falling back to Nocturne violet #5C4B99 for monochrome avatars), while keeping DISPLAY_ICON and largeIcon
 *     as the crisp square avatar.
 */
public final class MediaNotification {
    static final int FEATURE = Features.PLAYBACK_MEDIA_NOTIFICATION;
    static final String ALBUM_ART = "android.media.metadata.ALBUM_ART";
    static final int ART_SIZE = 384;
    static final int GRID = 16;
    static final int BINS = 36;
    static final int CACHE_LIMIT = 4;
    /** Signature Nocturne violet (#5C4B99) used when an avatar is monochrome or grayscale. */
    static final float NOCTURNE_HUE = 253.1f;

    static IntFunction<Bitmap> bitmapFactory = size -> Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
    private static final List<CachedArt> CACHE = new ArrayList<>(CACHE_LIMIT);

    private MediaNotification() {
    }

    static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }

    /** Hook (ReplaceCalls on ChannelModel.getProfileBanner): null makes Twitch fall back to channelModel.getLogo(). */
    public static String profileBanner(Object channel) {
        boolean skip = false;
        try {
            skip = on();
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return skip ? null : rawProfileBanner(channel);
    }

    /** Hook (ReplaceCalls on Context/Application.getString(int, Object[]) in media notification builders). */
    public static String playingGame(Object context, int resId, Object[] args) {
        String direct = null;
        try {
            if (on() && resId == playingGameId() && args != null && args.length == 1 && args[0] != null) {
                direct = String.valueOf(args[0]);
            }
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return direct != null ? direct : ((Context) context).getString(resId, args);
    }

    /** Hook (ReplaceCalls on Bundle.putParcelable inside MediaMetadataCompat.Builder.putBitmap). */
    public static void putMediaBitmap(Bundle bundle, String key, Parcelable value) {
        Parcelable out = value;
        try {
            if (on() && ALBUM_ART.equals(key) && value instanceof Bitmap) {
                Bitmap art = albumArt((Bitmap) value);
                if (art != null) out = art;
            }
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        bundle.putParcelable(key, out);
    }

    /** Returns a cached or freshly rendered 384x384 atmospheric gradient for [avatar], or [avatar] if unusable. */
    public static Bitmap albumArt(Bitmap avatar) {
        if (avatar == null || avatar.isRecycled()) return avatar;
        int width = avatar.getWidth();
        int height = avatar.getHeight();
        if (width <= 0 || height <= 0) return avatar;
        int generation = avatar.getGenerationId();
        synchronized (CACHE) {
            for (int i = CACHE.size() - 1; i >= 0; i--) {
                CachedArt entry = CACHE.get(i);
                Bitmap key = entry.source.get();
                if (key == null || key.isRecycled() || entry.art.isRecycled()
                        || (key == avatar && entry.generation != generation)) {
                    CACHE.remove(i);
                } else if (key == avatar) {
                    CACHE.remove(i);
                    CACHE.add(0, entry);
                    return entry.art;
                }
            }
        }
        int[] samples = samplePixels(avatar, width, height);
        int[] stops = stopsForSamples(samples);
        Bitmap rendered = renderGradient(stops);
        if (rendered == null) return avatar;
        synchronized (CACHE) {
            for (int i = CACHE.size() - 1; i >= 0; i--) {
                Bitmap key = CACHE.get(i).source.get();
                if (key == null || key == avatar) CACHE.remove(i);
            }
            if (CACHE.size() >= CACHE_LIMIT) CACHE.remove(CACHE.size() - 1);
            CACHE.add(0, new CachedArt(avatar, generation, rendered));
        }
        return rendered;
    }

    static int[] samplePixels(Bitmap bitmap, int width, int height) {
        // Glide's Downsampler hands back Config.HARDWARE bitmaps on devices (minSdk 27), where getPixel throws.
        Bitmap source = bitmap;
        Bitmap sw = null;
        if (bitmap.getConfig() == Bitmap.Config.HARDWARE) {
            sw = bitmap.copy(Bitmap.Config.ARGB_8888, false);
            if (sw == null) return new int[0];
            source = sw;
        }
        try {
            int cols = Math.min(GRID, width);
            int rows = Math.min(GRID, height);
            int[] out = new int[cols * rows];
            int at = 0;
            for (int r = 0; r < rows; r++) {
                int y = (r * 2 + 1) * height / (rows * 2);
                for (int c = 0; c < cols; c++) {
                    int x = (c * 2 + 1) * width / (cols * 2);
                    out[at++] = source.getPixel(x, y);
                }
            }
            return out;
        } finally {
            if (sw != null) sw.recycle();
        }
    }

    /**
     * Extracts the dominant chromatic hue/saturation from [pixels] and returns 5 gradient colors:
     * [0] deep top-start base, [1] deep mid base, [2] +18° ambient corner base, [3] radial glow center, [4] radial glow mid.
     */
    static int[] stopsForSamples(int[] pixels) {
        double[] binWeight = new double[BINS];
        double[] binCos = new double[BINS];
        double[] binSin = new double[BINS];
        double[] binSat = new double[BINS];
        float[] hsv = new float[3];
        int opaqueCount = 0;
        int chromaticCount = 0;
        double totalWeight = 0;
        for (int pixel : pixels) {
            if ((pixel >>> 24) < 128) continue;
            rgbToHsv(pixel, hsv);
            if (hsv[2] < 0.10f || (hsv[2] > 0.96f && hsv[1] < 0.12f)) continue;
            opaqueCount++;
            if (hsv[1] < 0.15f) continue;
            chromaticCount++;
            double w = hsv[1] * (0.4 + 0.6 * hsv[2]);
            double rad = Math.toRadians(hsv[0]);
            int bin = Math.min(BINS - 1, (int) (hsv[0] / (360f / BINS)));
            binWeight[bin] += w;
            binCos[bin] += Math.cos(rad) * w;
            binSin[bin] += Math.sin(rad) * w;
            binSat[bin] += hsv[1] * w;
            totalWeight += w;
        }
        if (chromaticCount == 0 || totalWeight < 0.05 || chromaticCount * 16 < opaqueCount) {
            return stopsFromHsv(NOCTURNE_HUE, 0.50f, true);
        }
        int peak = 0;
        double best = -1;
        for (int b = 0; b < BINS; b++) {
            double window = binWeight[(b + BINS - 1) % BINS] + binWeight[b] + binWeight[(b + 1) % BINS];
            if (window > best) {
                best = window;
                peak = b;
            }
        }
        double sumCos = 0;
        double sumSin = 0;
        double sumSat = 0;
        double sumW = 0;
        for (int d = -1; d <= 1; d++) {
            int b = (peak + d + BINS) % BINS;
            sumCos += binCos[b];
            sumSin += binSin[b];
            sumSat += binSat[b];
            sumW += binWeight[b];
        }
        float hue = wrapHue((float) Math.toDegrees(Math.atan2(sumSin, sumCos)));
        float sat = (float) (sumSat / sumW);
        return stopsFromHsv(hue, sat, false);
    }

    static int[] stopsFromHsv(float hue, float sat, boolean fallback) {
        float glowSat = fallback ? 0.50f : clamp(sat * 0.85f + 0.12f, 0.45f, 0.72f);
        // Yellow/green/cyan hues carry higher perceptual luminance at equal HSV V; step V down slightly to keep WCAG AAA white text.
        float glowVal = (hue >= 45f && hue <= 185f) ? 0.38f : 0.43f;
        int baseStart = hsvToArgb(hue, glowSat * 0.68f, 0.16f, 0xFF);
        int baseMid = hsvToArgb(wrapHue(hue + 9f), glowSat * 0.72f, 0.14f, 0xFF);
        int baseEnd = hsvToArgb(wrapHue(hue + 18f), glowSat * 0.78f, 0.22f, 0xFF);
        int glowCenter = hsvToArgb(wrapHue(hue - 6f), glowSat, glowVal, 0xCC);
        int glowMid = hsvToArgb(hue, glowSat * 0.85f, glowVal * 0.78f, 0x59);
        return new int[] {baseStart, baseMid, baseEnd, glowCenter, glowMid};
    }

    private static Bitmap renderGradient(int[] stops) {
        Bitmap out = bitmapFactory.apply(ART_SIZE);
        if (out == null) return null;
        Canvas canvas = new Canvas(out);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
        float size = ART_SIZE;
        paint.setShader(new LinearGradient(
                0f, 0f, size, size,
                new int[] {stops[0], stops[1], stops[2]},
                new float[] {0f, 0.55f, 1f},
                Shader.TileMode.CLAMP));
        canvas.drawRect(0f, 0f, size, size, paint);
        paint.setShader(new RadialGradient(
                size * 0.28f, size * 0.34f, size * 0.88f,
                new int[] {stops[3], stops[4], stops[4] & 0x00FFFFFF},
                new float[] {0f, 0.52f, 1f},
                Shader.TileMode.CLAMP));
        canvas.drawRect(0f, 0f, size, size, paint);
        return out;
    }

    static void rgbToHsv(int argb, float[] hsv) {
        float r = ((argb >> 16) & 0xFF) / 255f;
        float g = ((argb >> 8) & 0xFF) / 255f;
        float b = (argb & 0xFF) / 255f;
        float max = Math.max(r, Math.max(g, b));
        float min = Math.min(r, Math.min(g, b));
        float delta = max - min;
        hsv[2] = max;
        if (delta <= 0f) {
            hsv[0] = 0f;
            hsv[1] = 0f;
            return;
        }
        hsv[1] = delta / max;
        float hue;
        if (max == r) {
            hue = 60f * (((g - b) / delta) % 6f);
        } else if (max == g) {
            hue = 60f * (((b - r) / delta) + 2f);
        } else {
            hue = 60f * (((r - g) / delta) + 4f);
        }
        hsv[0] = wrapHue(hue);
    }

    static int hsvToArgb(float hue, float sat, float val, int alpha) {
        float h = wrapHue(hue) / 60f;
        float s = clamp(sat, 0f, 1f);
        float v = clamp(val, 0f, 1f);
        int sector = (int) Math.floor(h) % 6;
        float f = h - (float) Math.floor(h);
        float p = v * (1f - s);
        float q = v * (1f - f * s);
        float t = v * (1f - (1f - f) * s);
        float r;
        float g;
        float b;
        switch (sector) {
            case 0: r = v; g = t; b = p; break;
            case 1: r = q; g = v; b = p; break;
            case 2: r = p; g = v; b = t; break;
            case 3: r = p; g = q; b = v; break;
            case 4: r = t; g = p; b = v; break;
            default: r = v; g = p; b = q; break;
        }
        return ((alpha & 0xFF) << 24)
                | (Math.round(r * 255f) << 16)
                | (Math.round(g * 255f) << 8)
                | Math.round(b * 255f);
    }

    static float wrapHue(float hue) {
        float wrapped = hue % 360f;
        return wrapped < 0f ? wrapped + 360f : wrapped;
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

    /** Bridge filled by the patch with ChannelModel.getProfileBanner(). */
    static String rawProfileBanner(Object channel) {
        return null;
    }

    /** Bridge filled by the patch with the resource id of R.string.playing_game_uppercase. */
    static int playingGameId() {
        return 0;
    }

    private static final class CachedArt {
        final WeakReference<Bitmap> source;
        final int generation;
        final Bitmap art;

        CachedArt(Bitmap source, int generation, Bitmap art) {
            this.source = new WeakReference<>(source);
            this.generation = generation;
            this.art = art;
        }
    }
}
