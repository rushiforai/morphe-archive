package app.template.extension;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.graphics.LinearGradient;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;

import java.util.ArrayList;
import java.util.WeakHashMap;

/**
 * Artwork-derived blurred background shared by the Library and Full Player.
 *
 * The artwork is reduced to a tiny centre-cropped bitmap and softly box-blurred
 * before it is drawn full-screen. This keeps only the album's colour fields,
 * not readable cover details. Static rendering is the default; optional motion
 * is a very slow, subtle pan/scale and is stopped when the host detaches.
 */
@SuppressWarnings({"unused", "WeakerAccess"})
public final class AuroraMeshDrawable extends Drawable {
    private static final Object REGISTRY_LOCK = new Object();
    private static final WeakHashMap<AuroraMeshDrawable, Boolean> INSTANCES =
        new WeakHashMap<>();

    // 30fps keeps the drift fluid on 60/120Hz devices without excessive work.
    private static final int FRAME_INTERVAL_MS = 32;
    private static final float PHASE_STEP = 0.022f;
    private static final float TWO_PI = (float) (Math.PI * 2.0f);
    private static final Handler FRAME_HANDLER = new Handler(Looper.getMainLooper());

    private static final int[] FALLBACK_COLORS = {
        Color.rgb(38, 104, 126),
        Color.rgb(51, 74, 113),
        Color.rgb(113, 73, 111),
        Color.rgb(40, 111, 103)
    };

    private static volatile boolean globalMotionEnabled;

    private final Paint basePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint artworkPaint = new Paint(
        Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG | Paint.DITHER_FLAG
    );
    private final Paint overlayPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF destination = new RectF();

    private Bitmap blurredArtwork;
    private float phase;
    private int alpha = 255;
    private int artworkLuminance = 110;
    private int glowColorA = Color.rgb(54, 133, 171);
    private int glowColorB = Color.rgb(126, 78, 151);
    private ColorFilter colorFilter;
    private boolean motionEnabled;
    private boolean frameScheduled;

    private final Runnable frameRunnable = new Runnable() {
        @Override
        public void run() {
            frameScheduled = false;
            if (!motionEnabled || !isVisible() || getCallback() == null) return;

            phase += PHASE_STEP;
            if (phase >= TWO_PI) phase -= TWO_PI;
            invalidateSelf();
            scheduleNextFrame();
        }
    };

    public AuroraMeshDrawable() {
        basePaint.setStyle(Paint.Style.FILL);
        artworkPaint.setFilterBitmap(true);
        overlayPaint.setStyle(Paint.Style.FILL);
        blurredArtwork = createFallbackArtwork();
        synchronized (REGISTRY_LOCK) {
            INSTANCES.put(this, Boolean.TRUE);
            motionEnabled = globalMotionEnabled;
        }
    }

    /** Replaces the blurred colour field with the supplied album artwork. */
    public void setArtwork(Drawable artwork) {
        Bitmap next = artwork == null ? createFallbackArtwork() : createBlurredArtwork(artwork);
        if (next == null) next = createFallbackArtwork();

        Bitmap old = blurredArtwork;
        blurredArtwork = next;
        artworkLuminance = averageLuminance(next);
        glowColorA = sampleGlowColor(next, 0.12f, 0.46f);
        glowColorB = sampleGlowColor(next, 0.54f, 0.90f);
        if (old != null && old != next && !old.isRecycled()) old.recycle();
        invalidateSelf();
    }

    /** Recolours every live Aurora surface when the active artwork changes. */
    public static void updateAllArtwork(Drawable artwork) {
        ArrayList<AuroraMeshDrawable> live = new ArrayList<>();
        synchronized (REGISTRY_LOCK) {
            for (AuroraMeshDrawable drawable : INSTANCES.keySet()) {
                if (drawable != null) live.add(drawable);
            }
        }
        for (AuroraMeshDrawable drawable : live) {
            drawable.setArtwork(artwork);
        }
    }

    public static boolean isGlobalMotionEnabled() {
        return globalMotionEnabled;
    }

    /** Applies the Settings toggle to every currently visible Aurora surface. */
    public static void setGlobalMotionEnabled(boolean enabled) {
        globalMotionEnabled = enabled;
        ArrayList<AuroraMeshDrawable> live = new ArrayList<>();
        synchronized (REGISTRY_LOCK) {
            for (AuroraMeshDrawable drawable : INSTANCES.keySet()) {
                if (drawable != null) live.add(drawable);
            }
        }
        for (AuroraMeshDrawable drawable : live) {
            drawable.setMotionEnabled(enabled);
        }
    }

    public void setMotionEnabled(boolean enabled) {
        if (motionEnabled == enabled) {
            if (enabled) scheduleNextFrame();
            return;
        }
        motionEnabled = enabled;
        if (enabled) {
            scheduleNextFrame();
        } else {
            stopFrames();
        }
        invalidateSelf();
    }

    public boolean isMotionEnabled() {
        return motionEnabled;
    }

    private void scheduleNextFrame() {
        if (!motionEnabled || !isVisible() || getCallback() == null || frameScheduled) return;
        frameScheduled = true;
        FRAME_HANDLER.postDelayed(frameRunnable, FRAME_INTERVAL_MS);
    }

    private void stopFrames() {
        if (frameScheduled) {
            FRAME_HANDLER.removeCallbacks(frameRunnable);
            frameScheduled = false;
        }
    }

    @Override
    public boolean setVisible(boolean visible, boolean restart) {
        boolean changed = super.setVisible(visible, restart);
        if (!visible) {
            stopFrames();
        } else if (motionEnabled) {
            scheduleNextFrame();
        }
        return changed;
    }

    @Override
    public void draw(Canvas canvas) {
        Rect bounds = getBounds();
        if (bounds.isEmpty()) return;
        // A Drawable callback may become available only after the host View
        // attaches. The first draw is therefore also a safe animation start point.
        if (motionEnabled) scheduleNextFrame();

        int save = canvas.save();
        canvas.translate(bounds.left, bounds.top);
        float width = bounds.width();
        float height = bounds.height();
        destination.set(0.0f, 0.0f, width, height);

        basePaint.setColor(Color.rgb(7, 10, 17));
        basePaint.setAlpha(alpha);
        basePaint.setColorFilter(colorFilter);
        canvas.drawRect(destination, basePaint);

        Bitmap source = blurredArtwork;
        if (source != null && !source.isRecycled()) {
            // About a nine-second cycle: visibly alive, but still slow enough
            // to remain a calm atmospheric background rather than an animation effect.
            float driftX = motionEnabled ? (float) Math.sin(phase) * width * 0.030f : 0.0f;
            float driftY = motionEnabled ? (float) Math.cos(phase * 0.78f) * height * 0.024f : 0.0f;
            float scale = motionEnabled ? 1.080f : 1.0f;
            float drawWidth = width * scale;
            float drawHeight = height * scale;
            destination.set(
                (width - drawWidth) * 0.5f + driftX,
                (height - drawHeight) * 0.5f + driftY,
                (width + drawWidth) * 0.5f + driftX,
                (height + drawHeight) * 0.5f + driftY
            );
            artworkPaint.setAlpha(alpha);
            artworkPaint.setColorFilter(colorFilter);
            canvas.drawBitmap(source, null, destination, artworkPaint);
        }

        // A charcoal veil keeps the native white labels and controls legible,
        // while leaving enough of the blurred album colours visible underneath.
        int veil = Math.max(108, Math.min(174,
            92 + Math.round(artworkLuminance * 0.32f)));
        overlayPaint.setColorFilter(colorFilter);
        overlayPaint.setAlpha(alpha);
        overlayPaint.setShader(new LinearGradient(
            0.0f, 0.0f, width * 0.20f, height,
            new int[] {
                Color.argb(veil, 5, 8, 15),
                Color.argb(Math.min(188, veil + 14), 5, 8, 15),
                Color.argb(Math.min(202, veil + 28), 5, 8, 15)
            },
            new float[] {0.0f, 0.54f, 1.0f},
            Shader.TileMode.CLAMP
        ));
        canvas.drawRect(0.0f, 0.0f, width, height, overlayPaint);
        overlayPaint.setShader(null);

        // Two soft radial light fields are derived from fixed vertical bands of
        // this album's blurred artwork. Their positions drift; their hues do not
        // cycle, so the background never flashes unrelated/random colours.
        drawAlbumGlow(canvas, width, height, phase, motionEnabled);

        canvas.restoreToCount(save);
    }

    /**
     * Draws the original artwork into a small portrait canvas with centre-crop,
     * then downsamples and blurs that thumbnail. The live Drawable's bounds are
     * never changed, so its owning ImageView cannot be disturbed.
     */
    private static Bitmap createBlurredArtwork(Drawable drawable) {
        if (drawable == null) return createFallbackArtwork();

        final int sampleWidth = 48;
        final int sampleHeight = 96;
        Bitmap sample = null;
        Rect originalBounds = new Rect(drawable.getBounds());
        try {
            if (originalBounds.width() <= 0 || originalBounds.height() <= 0) {
                return createFallbackArtwork();
            }

            sample = Bitmap.createBitmap(
                sampleWidth, sampleHeight, Bitmap.Config.ARGB_8888
            );
            Canvas sampleCanvas = new Canvas(sample);

            float scale = Math.max(
                sampleWidth / (float) originalBounds.width(),
                sampleHeight / (float) originalBounds.height()
            );
            float scaledWidth = originalBounds.width() * scale;
            float scaledHeight = originalBounds.height() * scale;
            float offsetX = (sampleWidth - scaledWidth) * 0.5f;
            float offsetY = (sampleHeight - scaledHeight) * 0.5f;

            int save = sampleCanvas.save();
            sampleCanvas.translate(offsetX, offsetY);
            sampleCanvas.scale(scale, scale);
            sampleCanvas.translate(-originalBounds.left, -originalBounds.top);
            drawable.draw(sampleCanvas);
            sampleCanvas.restoreToCount(save);

            Bitmap tiny = Bitmap.createScaledBitmap(sample, 20, 40, true);
            if (tiny != sample && !sample.isRecycled()) sample.recycle();
            sample = null;
            blurSmallBitmap(tiny, 3);
            return tiny;
        } catch (RuntimeException error) {
            android.util.Log.w(
                "AuroraMesh",
                "Could not create blurred album backdrop; using fallback",
                error
            );
            return createFallbackArtwork();
        } finally {
            if (sample != null && !sample.isRecycled()) sample.recycle();
        }
    }

    private void drawAlbumGlow(
        Canvas canvas, float width, float height, float currentPhase, boolean moving
    ) {
        float maxDimension = Math.max(width, height);
        float radius = maxDimension * 0.62f;

        float firstX = width * (0.25f + (moving ? (float) Math.sin(currentPhase) * 0.13f : 0.0f));
        float firstY = height * (0.32f + (moving ? (float) Math.cos(currentPhase * 0.74f) * 0.11f : 0.0f));
        glowPaint.setColorFilter(colorFilter);
        glowPaint.setAlpha(alpha);
        glowPaint.setShader(new RadialGradient(
            firstX, firstY, radius,
            new int[] {
                Color.argb(142, Color.red(glowColorA), Color.green(glowColorA), Color.blue(glowColorA)),
                Color.argb(72, Color.red(glowColorA), Color.green(glowColorA), Color.blue(glowColorA)),
                Color.TRANSPARENT
            },
            new float[] {0.0f, 0.48f, 1.0f},
            Shader.TileMode.CLAMP
        ));
        canvas.drawCircle(firstX, firstY, radius, glowPaint);

        float secondX = width * (0.77f + (moving ? (float) Math.cos(currentPhase * 0.68f) * 0.12f : 0.0f));
        float secondY = height * (0.72f + (moving ? (float) Math.sin(currentPhase * 0.82f) * 0.10f : 0.0f));
        float secondRadius = maxDimension * 0.68f;
        glowPaint.setShader(new RadialGradient(
            secondX, secondY, secondRadius,
            new int[] {
                Color.argb(116, Color.red(glowColorB), Color.green(glowColorB), Color.blue(glowColorB)),
                Color.argb(58, Color.red(glowColorB), Color.green(glowColorB), Color.blue(glowColorB)),
                Color.TRANSPARENT
            },
            new float[] {0.0f, 0.52f, 1.0f},
            Shader.TileMode.CLAMP
        ));
        canvas.drawCircle(secondX, secondY, secondRadius, glowPaint);
        glowPaint.setShader(null);
    }

    private static int sampleGlowColor(Bitmap bitmap, float startFraction, float endFraction) {
        if (bitmap == null || bitmap.isRecycled()) return Color.rgb(54, 133, 171);
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        int top = Math.max(0, Math.min(height - 1, Math.round(height * startFraction)));
        int bottom = Math.max(top + 1, Math.min(height, Math.round(height * endFraction)));
        int[] pixels = new int[width * (bottom - top)];
        bitmap.getPixels(pixels, 0, width, 0, top, width, bottom - top);

        long red = 0L;
        long green = 0L;
        long blue = 0L;
        for (int color : pixels) {
            red += Color.red(color);
            green += Color.green(color);
            blue += Color.blue(color);
        }
        if (pixels.length == 0) return Color.rgb(54, 133, 171);

        int average = Color.rgb(
            (int) (red / pixels.length),
            (int) (green / pixels.length),
            (int) (blue / pixels.length)
        );
        float[] hsv = new float[3];
        Color.colorToHSV(average, hsv);
        // Keep the album hue, but raise saturation/brightness enough to read as glow.
        hsv[1] = Math.max(0.38f, Math.min(0.82f, hsv[1] * 1.28f));
        hsv[2] = Math.max(0.58f, Math.min(0.92f, hsv[2] * 1.16f));
        return Color.HSVToColor(hsv);
    }

    /** Three inexpensive 3x3 box-blur passes over a 20x40 image. */
    private static void blurSmallBitmap(Bitmap bitmap, int passes) {
        if (bitmap == null || bitmap.isRecycled()) return;
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        int[] source = new int[width * height];
        int[] target = new int[width * height];
        bitmap.getPixels(source, 0, width, 0, 0, width, height);

        for (int pass = 0; pass < passes; pass++) {
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    int red = 0;
                    int green = 0;
                    int blue = 0;
                    int count = 0;
                    for (int dy = -1; dy <= 1; dy++) {
                        int sampleY = Math.max(0, Math.min(height - 1, y + dy));
                        for (int dx = -1; dx <= 1; dx++) {
                            int sampleX = Math.max(0, Math.min(width - 1, x + dx));
                            int color = source[sampleY * width + sampleX];
                            red += Color.red(color);
                            green += Color.green(color);
                            blue += Color.blue(color);
                            count++;
                        }
                    }
                    target[y * width + x] = Color.rgb(
                        red / count, green / count, blue / count
                    );
                }
            }
            int[] swap = source;
            source = target;
            target = swap;
        }
        bitmap.setPixels(source, 0, width, 0, 0, width, height);
    }

    private static int averageLuminance(Bitmap bitmap) {
        if (bitmap == null || bitmap.isRecycled()) return 110;
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        int[] pixels = new int[width * height];
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height);
        long total = 0L;
        for (int color : pixels) {
            total += Math.round(
                Color.red(color) * 0.2126f
                    + Color.green(color) * 0.7152f
                    + Color.blue(color) * 0.0722f
            );
        }
        return pixels.length == 0 ? 110 : (int) (total / pixels.length);
    }

    private static Bitmap createFallbackArtwork() {
        final int width = 20;
        final int height = 40;
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setShader(new LinearGradient(
            0.0f, 0.0f, width, height,
            new int[] {
                FALLBACK_COLORS[0],
                FALLBACK_COLORS[1],
                FALLBACK_COLORS[2],
                FALLBACK_COLORS[3]
            },
            new float[] {0.0f, 0.34f, 0.68f, 1.0f},
            Shader.TileMode.CLAMP
        ));
        canvas.drawRect(0.0f, 0.0f, width, height, paint);
        paint.setShader(null);
        blurSmallBitmap(bitmap, 4);
        return bitmap;
    }

    @Override
    public void setAlpha(int value) {
        int next = Math.max(0, Math.min(255, value));
        if (alpha == next) return;
        alpha = next;
        glowPaint.setAlpha(alpha);
        invalidateSelf();
    }

    @Override
    public void setColorFilter(ColorFilter filter) {
        colorFilter = filter;
        glowPaint.setColorFilter(filter);
        invalidateSelf();
    }

    @Override
    public int getOpacity() {
        return android.graphics.PixelFormat.OPAQUE;
    }
}
