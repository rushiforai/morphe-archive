package dev.jason.gboardpatches.extension.frostedglass;

import android.graphics.Canvas;
import android.graphics.drawable.*;
import java.util.function.Consumer;

class GboardFrostedGlassLayerDrawable extends LayerDrawable {
    private final Drawable blur;
    private Consumer<Throwable> blurFailureListener;
    private boolean blurFailed;

    GboardFrostedGlassLayerDrawable(Drawable[] layers, Drawable blur) { super(layers); this.blur = blur; }
    final void setBlurFailureListener(Consumer<Throwable> l) { blurFailureListener = l; }

    @Override public void draw(Canvas canvas) {
        boolean drawBlur = !blurFailed && canvas.isHardwareAccelerated();
        for (int i = 0, n = getNumberOfLayers(); i < n; i++) {
            Drawable layer = getDrawable(i);
            if (layer == null) continue;
            if (layer != blur) layer.draw(canvas);
            else if (drawBlur) {
                int saved = canvas.save();
                try { blur.draw(canvas); }
                catch (Throwable f) {
                    blurFailed = true; Consumer<Throwable> l = blurFailureListener; blurFailureListener = null;
                    if (l != null) try { l.accept(f); } catch (Throwable ignored) {}
                } finally { canvas.restoreToCount(saved); }
            }
        }
    }
}
