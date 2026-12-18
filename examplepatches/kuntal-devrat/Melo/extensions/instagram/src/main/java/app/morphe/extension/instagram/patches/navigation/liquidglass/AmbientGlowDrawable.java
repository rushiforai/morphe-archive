package app.morphe.extension.instagram.patches.navigation.liquidglass;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.PixelCopy;
import android.view.SurfaceView;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;

/**
 * YouTube-style ambient glow drawable anchored to the top and bottom edges of Story and Reel
 * containers without altering view layout bounds, margins, insets, or touch targets.
 * <p>
 * Samples live media (photo view hierarchy, {@link TextureView#getBitmap(Bitmap)}, or asynchronous
 * {@link PixelCopy} for {@link SurfaceView}), skips baked-in black letterbox strips when finding
 * edge hues, boosts saturation smoothly over time, and renders multi-stop feathered halos.
 */
final class AmbientGlowDrawable extends Drawable {
    private static final int SAMPLE_W = 16;
    private static final int SAMPLE_H = 24;
    private static final long IMAGE_REFRESH_MS = 350L;
    private static final long VIDEO_REFRESH_MS = 75L;
    private static final float EDGE_COLOR_LERP = 0.24f;

    private final float density;
    private final Paint topPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bottomPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fallbackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int[] pixels = new int[SAMPLE_W * SAMPLE_H];
    private final int[] extracted = new int[4];

    private Drawable original;
    private Bitmap sampleBmp;
    private Canvas sampleCanvas;
    private boolean sampleInFlight;
    private long lastSampleAt;

    private int curTopLeft;
    private int curTopRight;
    private int curBottomLeft;
    private int curBottomRight;
    private float curTopFrac = 0.16f;
    private float curBottomFrac = 0.84f;
    private boolean hasColors;

    private int cachedW;
    private int cachedH;
    private boolean shadersDirty = true;
    private boolean enabled = true;
    private float edgeAlphaScale = 1f;

    AmbientGlowDrawable(float density, Drawable original) {
        this.density = density;
        this.original = original;
        topPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.LIGHTEN));
        bottomPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.LIGHTEN));
        fallbackPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_OVER));
    }

    Drawable original() {
        return original;
    }

    void setOriginal(Drawable original) {
        this.original = original;
    }

    void setEnabled(boolean enabled) {
        if (this.enabled != enabled) {
            this.enabled = enabled;
            invalidateSelf();
        }
    }

    void setEdgeAlphaScale(float scale) {
        float clamped = Math.max(0f, Math.min(1f, scale));
        if (Math.abs(clamped - edgeAlphaScale) > 0.01f) {
            edgeAlphaScale = clamped;
            shadersDirty = true;
            invalidateSelf();
        }
    }

    /**
     * Samples the active media view if enough time has elapsed or the host view marked dirty.
     * Returns {@code true} when a host invalidate is needed for smooth color fade-in.
     */
    boolean maybeRefresh(View host, View media, boolean mediaDirty) {
        if (!enabled || host == null || media == null
                || !host.isAttachedToWindow() || !media.isAttachedToWindow()
                || media.getWidth() <= 0 || media.getHeight() <= 0) {
            return false;
        }
        if (Math.abs(host.getTranslationX()) > 1f || Math.abs(media.getTranslationX()) > 1f) {
            return false;
        }
        TextureView tv = findTextureView(media, 0);
        SurfaceView sv = tv == null ? findSurfaceView(media, 0) : null;
        boolean videoActive = tv != null || sv != null;
        long interval = videoActive ? VIDEO_REFRESH_MS : IMAGE_REFRESH_MS;
        long now = SystemClock.uptimeMillis();
        if (hasColors && !mediaDirty && now - lastSampleAt < interval) {
            return false;
        }
        lastSampleAt = now;
        ensureSampleBuffers();

        if (tv != null && tv.isAvailable()) {
            try {
                if (tv.getBitmap(sampleBmp) != null) {
                    applyBitmapSample();
                    return true;
                }
            } catch (Throwable ignored) {
            }
        }
        if (sv != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            if (!sampleInFlight && sv.getHolder() != null && sv.getHolder().getSurface() != null
                    && sv.getHolder().getSurface().isValid()) {
                sampleInFlight = true;
                try {
                    PixelCopy.request(sv, sampleBmp, copyResult -> {
                        sampleInFlight = false;
                        if (copyResult == PixelCopy.SUCCESS) {
                            applyBitmapSample();
                            host.postInvalidateOnAnimation();
                        }
                    }, new Handler(Looper.getMainLooper()));
                } catch (Throwable ignored) {
                    sampleInFlight = false;
                }
            }
            return false;
        }

        // Static photo or regular Android Views inside media container.
        sampleCanvas.save();
        try {
            sampleBmp.eraseColor(Color.BLACK);
            sampleCanvas.scale(SAMPLE_W / (float) media.getWidth(), SAMPLE_H / (float) media.getHeight());
            media.draw(sampleCanvas);
        } finally {
            sampleCanvas.restore();
        }
        applyBitmapSample();
        return true;
    }

    /** Resets color history when switching between distinct Story/Reel items. */
    void resetSamples() {
        hasColors = false;
        lastSampleAt = 0L;
        shadersDirty = true;
    }

    @Override
    public void draw(Canvas canvas) {
        Rect b = getBounds();
        if (original != null) {
            original.setBounds(b);
            original.draw(canvas);
        }
        if (!enabled || !hasColors || b.width() <= 0 || b.height() <= 0) return;

        int w = b.width();
        int h = b.height();
        if (w != cachedW || h != cachedH || shadersDirty) {
            rebuildShaders(w, h);
        }

        boolean hardware = canvas.isHardwareAccelerated();
        int save = canvas.save();
        canvas.translate(b.left, b.top);
        Paint tp = hardware ? topPaint : fallbackPaint;
        Paint bp = hardware ? bottomPaint : fallbackPaint;

        float topH = Math.max(Math.min(h * 0.34f, h * curTopFrac + 54f * density), 84f * density);
        float botTop = Math.min(h - 92f * density, Math.max(h * 0.62f, h * curBottomFrac - 54f * density));

        if (!hardware) {
            fallbackPaint.setShader(topPaint.getShader());
        }
        canvas.drawRect(0f, 0f, w, topH, tp);

        if (!hardware) {
            fallbackPaint.setShader(bottomPaint.getShader());
        }
        canvas.drawRect(0f, botTop, w, h, bp);
        canvas.restoreToCount(save);
    }

    private void rebuildShaders(int w, int h) {
        cachedW = w;
        cachedH = h;
        shadersDirty = false;

        int peakAlphaTop = Math.round(165f * edgeAlphaScale);
        int midAlphaTop = Math.round(86f * edgeAlphaScale);
        int topColor = blendAvg(curTopLeft, curTopRight);
        int topPeak = withAlpha(topColor, peakAlphaTop);
        int topMid = withAlpha(topColor, midAlphaTop);

        float topH = Math.max(Math.min(h * 0.34f, h * curTopFrac + 54f * density), 84f * density);
        topPaint.setShader(new LinearGradient(
                0f, 0f, 0f, topH,
                new int[]{topPeak, topMid, Color.TRANSPARENT},
                new float[]{0f, 0.48f, 1f},
                Shader.TileMode.CLAMP));

        int peakAlphaBot = Math.round(180f * edgeAlphaScale);
        int midAlphaBot = Math.round(92f * edgeAlphaScale);
        int botColor = blendAvg(curBottomLeft, curBottomRight);
        int botPeak = withAlpha(botColor, peakAlphaBot);
        int botMid = withAlpha(botColor, midAlphaBot);

        float botTop = Math.min(h - 92f * density, Math.max(h * 0.62f, h * curBottomFrac - 54f * density));
        bottomPaint.setShader(new LinearGradient(
                0f, botTop, 0f, h,
                new int[]{Color.TRANSPARENT, botMid, botPeak},
                new float[]{0f, 0.52f, 1f},
                Shader.TileMode.CLAMP));
    }

    private void ensureSampleBuffers() {
        if (sampleBmp == null) {
            sampleBmp = Bitmap.createBitmap(SAMPLE_W, SAMPLE_H, Bitmap.Config.ARGB_8888);
            sampleCanvas = new Canvas(sampleBmp);
        }
    }

    private void applyBitmapSample() {
        sampleBmp.getPixels(pixels, 0, SAMPLE_W, 0, 0, SAMPLE_W, SAMPLE_H);
        float[] bounds = extractEdgeColors(pixels, SAMPLE_W, SAMPLE_H, extracted);
        if (extracted[0] == 0 && extracted[2] == 0) return;

        if (!hasColors) {
            curTopLeft = extracted[0];
            curTopRight = extracted[1];
            curBottomLeft = extracted[2];
            curBottomRight = extracted[3];
            curTopFrac = bounds[0];
            curBottomFrac = bounds[1];
            hasColors = true;
        } else {
            curTopLeft = lerpColor(curTopLeft, extracted[0], EDGE_COLOR_LERP);
            curTopRight = lerpColor(curTopRight, extracted[1], EDGE_COLOR_LERP);
            curBottomLeft = lerpColor(curBottomLeft, extracted[2], EDGE_COLOR_LERP);
            curBottomRight = lerpColor(curBottomRight, extracted[3], EDGE_COLOR_LERP);
            curTopFrac = curTopFrac + (bounds[0] - curTopFrac) * 0.3f;
            curBottomFrac = curBottomFrac + (bounds[1] - curBottomFrac) * 0.3f;
        }
        shadersDirty = true;
    }

    /**
     * Pure helper extracting boosted left/right edge glow colors for top and bottom media regions,
     * automatically skipping solid black letterbox rows at the top and bottom.
     *
     * @return {@code float[]{topContentFrac, bottomContentFrac}}
     */
    static float[] extractEdgeColors(int[] pixels, int w, int h, int[] outColors) {
        int firstActiveRow = 0;
        while (firstActiveRow < h / 2 && isBlackRow(pixels, w, firstActiveRow)) {
            firstActiveRow++;
        }
        int lastActiveRow = h - 1;
        while (lastActiveRow > h / 2 && isBlackRow(pixels, w, lastActiveRow)) {
            lastActiveRow--;
        }
        if (firstActiveRow >= lastActiveRow) {
            firstActiveRow = 0;
            lastActiveRow = h - 1;
        }

        int bandRows = Math.max(2, Math.min(4, (lastActiveRow - firstActiveRow + 1) / 4));
        int halfW = Math.max(1, w / 2);

        outColors[0] = boostAmbientColor(averageRegion(pixels, w, 0, halfW, firstActiveRow, firstActiveRow + bandRows));
        outColors[1] = boostAmbientColor(averageRegion(pixels, w, halfW, w, firstActiveRow, firstActiveRow + bandRows));
        outColors[2] = boostAmbientColor(averageRegion(pixels, w, 0, halfW, lastActiveRow - bandRows + 1, lastActiveRow + 1));
        outColors[3] = boostAmbientColor(averageRegion(pixels, w, halfW, w, lastActiveRow - bandRows + 1, lastActiveRow + 1));

        return new float[]{
                firstActiveRow / (float) Math.max(1, h),
                (lastActiveRow + 1) / (float) Math.max(1, h)
        };
    }

    private static boolean isBlackRow(int[] pixels, int w, int y) {
        int base = y * w;
        int maxLuma = 0;
        for (int x = 0; x < w; x++) {
            int c = pixels[base + x];
            int luma = Math.max(Color.red(c), Math.max(Color.green(c), Color.blue(c)));
            if (luma > maxLuma) maxLuma = luma;
        }
        return maxLuma < 14;
    }

    private static int averageRegion(int[] pixels, int w, int x0, int x1, int y0, int y1) {
        long r = 0, g = 0, b = 0;
        int count = 0;
        for (int y = y0; y < y1; y++) {
            int row = y * w;
            for (int x = x0; x < x1; x++) {
                int c = pixels[row + x];
                r += Color.red(c);
                g += Color.green(c);
                b += Color.blue(c);
                count++;
            }
        }
        if (count == 0) return Color.BLACK;
        return Color.rgb((int) (r / count), (int) (g / count), (int) (b / count));
    }

    /** Boosts saturation and keeps minimum glow luminance so ambient light stays colorful instead of murky grey. */
    static int boostAmbientColor(int color) {
        float[] hsv = new float[3];
        Color.colorToHSV(color, hsv);
        if (hsv[2] < 0.08f) return 0xFF141820;
        hsv[1] = Math.min(1f, hsv[1] * 1.38f + (hsv[1] > 0.06f ? 0.08f : 0f));
        hsv[2] = Math.min(0.88f, Math.max(0.24f, hsv[2] * 1.15f));
        return Color.HSVToColor(0xFF, hsv);
    }

    private static int blendAvg(int a, int b) {
        return Color.rgb(
                (Color.red(a) + Color.red(b)) >>> 1,
                (Color.green(a) + Color.green(b)) >>> 1,
                (Color.blue(a) + Color.blue(b)) >>> 1);
    }

    private static int lerpColor(int from, int to, float t) {
        int r = Math.round(Color.red(from) + (Color.red(to) - Color.red(from)) * t);
        int g = Math.round(Color.green(from) + (Color.green(to) - Color.green(from)) * t);
        int b = Math.round(Color.blue(from) + (Color.blue(to) - Color.blue(from)) * t);
        return Color.rgb(r, g, b);
    }

    private static int withAlpha(int color, int alpha) {
        return Color.argb(Math.max(0, Math.min(255, alpha)), Color.red(color), Color.green(color), Color.blue(color));
    }

    private static TextureView findTextureView(View v, int depth) {
        if (v instanceof TextureView && v.getVisibility() == View.VISIBLE && v.getWidth() > 1) {
            return (TextureView) v;
        }
        if (depth >= 5 || !(v instanceof ViewGroup)) return null;
        ViewGroup g = (ViewGroup) v;
        for (int i = 0, n = g.getChildCount(); i < n; i++) {
            TextureView tv = findTextureView(g.getChildAt(i), depth + 1);
            if (tv != null) return tv;
        }
        return null;
    }

    private static SurfaceView findSurfaceView(View v, int depth) {
        if (v instanceof SurfaceView && v.getVisibility() == View.VISIBLE && v.getWidth() > 1) {
            return (SurfaceView) v;
        }
        if (depth >= 5 || !(v instanceof ViewGroup)) return null;
        ViewGroup g = (ViewGroup) v;
        for (int i = 0, n = g.getChildCount(); i < n; i++) {
            SurfaceView sv = findSurfaceView(g.getChildAt(i), depth + 1);
            if (sv != null) return sv;
        }
        return null;
    }

    @Override
    public void setAlpha(int alpha) {
    }

    @Override
    public void setColorFilter(ColorFilter colorFilter) {
    }

    @SuppressWarnings("deprecation")
    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
