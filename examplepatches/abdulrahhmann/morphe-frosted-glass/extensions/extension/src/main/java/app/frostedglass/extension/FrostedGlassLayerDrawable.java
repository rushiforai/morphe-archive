package app.frostedglass.extension;

import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;

/**
 * Layer stack whose compositor BackgroundBlurDrawable layer only draws onto hardware-accelerated
 * RecordingCanvases. Software canvases (screenshots, recents snapshots, SurfaceView copies)
 * safely skip the blur layer without permanently disabling blur on transient failures.
 */
final class FrostedGlassLayerDrawable extends LayerDrawable {

    private static final int MAX_CONSECUTIVE_FAILURES = 5;

    private final Drawable blurLayer;
    private int consecutiveFailures;

    FrostedGlassLayerDrawable(Drawable[] layers, Drawable blurLayer) {
        super(layers);
        this.blurLayer = blurLayer;
    }

    @Override
    public void draw(Canvas canvas) {
        boolean canDrawBlur = consecutiveFailures < MAX_CONSECUTIVE_FAILURES
                && blurLayer != null
                && canvas.isHardwareAccelerated();
        int count = getNumberOfLayers();
        for (int i = 0; i < count; i++) {
            Drawable layer = getDrawable(i);
            if (layer == null) {
                continue;
            }
            if (layer != blurLayer) {
                layer.draw(canvas);
            } else if (canDrawBlur) {
                int saved = canvas.save();
                try {
                    blurLayer.draw(canvas);
                    consecutiveFailures = 0;
                } catch (Throwable failure) {
                    consecutiveFailures++;
                } finally {
                    canvas.restoreToCount(saved);
                }
            }
        }
    }
}
