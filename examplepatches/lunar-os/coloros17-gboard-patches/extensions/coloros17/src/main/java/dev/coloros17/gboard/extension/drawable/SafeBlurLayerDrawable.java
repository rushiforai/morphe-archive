package dev.coloros17.gboard.extension.drawable;

import android.graphics.Canvas;
import android.graphics.Outline;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;

import java.util.function.Consumer;

/**
 * Software-canvas-safe composite LayerDrawable wrapping Android's hidden BackgroundBlurDrawable.
 *
 * BackgroundBlurDrawable internally calls Canvas.drawRenderNode(...), which throws on non-recording
 * software canvases such as Gboard's CopyImageView snapshot canvas. Guarding drawBlurLayer with
 * canvas.isHardwareAccelerated() and try/catch guarantees zero IME crashes.
 */
public final class SafeBlurLayerDrawable extends LayerDrawable {
    private final Drawable blurLayer;
    private final Drawable tintLayer;
    private Consumer<Throwable> blurFailureListener;
    private boolean blurFailed;
    private float topLeftR;
    private float topRightR;
    private float bottomLeftR;
    private float bottomRightR;
    private Path cachedOutlinePath;
    private int outlineW = -1;
    private int outlineH = -1;

    public SafeBlurLayerDrawable(Drawable blurLayer, Drawable tintLayer) {
        super(tintLayer != null ? new Drawable[]{blurLayer, tintLayer} : new Drawable[]{blurLayer});
        this.blurLayer = blurLayer;
        this.tintLayer = tintLayer;
    }

    public Drawable getTintLayer() {
        return tintLayer;
    }

    public Drawable getBlurLayer() {
        return blurLayer;
    }

    public void setBlurFailureListener(Consumer<Throwable> listener) {
        this.blurFailureListener = listener;
    }

    public void setCornerRadii(float tl, float tr, float bl, float br) {
        if (Math.abs(topLeftR - tl) < 0.25f
                && Math.abs(topRightR - tr) < 0.25f
                && Math.abs(bottomLeftR - bl) < 0.25f
                && Math.abs(bottomRightR - br) < 0.25f) {
            return;
        }
        topLeftR = tl;
        topRightR = tr;
        bottomLeftR = bl;
        bottomRightR = br;
        cachedOutlinePath = null;
        invalidateSelf();
    }

    @Override
    public void draw(Canvas canvas) {
        boolean canDrawBlur = !blurFailed && blurLayer != null && canvas.isHardwareAccelerated();
        for (int i = 0, count = getNumberOfLayers(); i < count; i++) {
            Drawable layer = getDrawable(i);
            if (layer == null) continue;
            if (layer == blurLayer) {
                if (canDrawBlur) {
                    drawBlurSafely(canvas);
                }
            } else {
                layer.draw(canvas);
            }
        }
    }

    private void drawBlurSafely(Canvas canvas) {
        int saved = canvas.save();
        try {
            blurLayer.draw(canvas);
        } catch (Throwable failure) {
            blurFailed = true;
            Consumer<Throwable> listener = blurFailureListener;
            blurFailureListener = null;
            if (listener != null) {
                try {
                    listener.accept(failure);
                } catch (Throwable ignored) {
                    // Fail closed
                }
            }
        } finally {
            canvas.restoreToCount(saved);
        }
    }

    @Override
    public void getOutline(Outline outline) {
        try {
            int w = getBounds().width();
            int h = getBounds().height();
            if (w <= 0 || h <= 0) {
                outline.setEmpty();
                return;
            }
            if (topLeftR == topRightR && topLeftR == bottomLeftR && topLeftR == bottomRightR) {
                outline.setRoundRect(getBounds(), topLeftR);
                return;
            }
            if (cachedOutlinePath == null || outlineW != w || outlineH != h) {
                Path p = new Path();
                float[] radii = new float[]{
                        topLeftR, topLeftR,
                        topRightR, topRightR,
                        bottomRightR, bottomRightR,
                        bottomLeftR, bottomLeftR
                };
                p.addRoundRect(new RectF(getBounds()), radii, Path.Direction.CW);
                cachedOutlinePath = p;
                outlineW = w;
                outlineH = h;
            }
            outline.setPath(cachedOutlinePath);
        } catch (Throwable ignored) {
            outline.setEmpty();
        }
    }
}
