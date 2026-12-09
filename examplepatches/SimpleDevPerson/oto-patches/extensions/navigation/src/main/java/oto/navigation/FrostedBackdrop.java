package oto.navigation;

import android.graphics.Canvas;
import android.graphics.RecordingCanvas;
import android.graphics.RectF;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.Shader;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;

/** Records only Oto's content layers under the pill, keeping the bar's controls sharp. */
final class FrostedBackdrop {
    private static final int LIBRARY = 0x7f0a0387;
    private static final int DETAIL_HOST = 0x7f0a03c9;
    private static final int PLAYER_CONTAINER = 0x7f0a05b4;
    private final RenderNode backdrop = new RenderNode("Oto navigation backdrop");
    private final int bleed;
    private final int baseColor;
    private boolean unavailable;

    FrostedBackdrop(float density, int baseColor) {
        float radius = 21 * density;
        bleed = Math.round(radius * 2f);
        this.baseColor = baseColor | 0xff000000;
        backdrop.setRenderEffect(RenderEffect.createBlurEffect(radius, radius, Shader.TileMode.CLAMP));
    }

    boolean draw(Canvas canvas, View bar, RectF pill) {
        if (unavailable || !(bar.getParent() instanceof ViewGroup)) return false;
        ViewGroup parent = (ViewGroup) bar.getParent();
        int left = (int) Math.floor(pill.left) - bleed;
        int top = (int) Math.floor(pill.top) - bleed;
        int right = (int) Math.ceil(pill.right) + bleed;
        int bottom = (int) Math.ceil(pill.bottom) + bleed;
        int width = right - left;
        int height = bottom - top;
        backdrop.setPosition(left, top, right, bottom);
        RecordingCanvas recording = backdrop.beginRecording(width, height);
        boolean hasContent = false;
        // The docked sheet sits between the library and the navigation bar in Oto's layout.
        // Sample that layer even before media metadata or an artwork palette is available.
        boolean includePlayer = LayoutChoice.isNavigationOnly(bar.getContext());
        try {
            recording.clipRect(0, 0, width, height);
            // An opaque source prevents transparent parts of Oto's layers from revealing the sharp frame underneath.
            recording.drawColor(baseColor);
            for (int i = 0; i < parent.getChildCount(); i++) {
                View child = parent.getChildAt(i);
                if (child == bar) break;
                int id = child.getId();
                if (!child.isShown() || (id != LIBRARY && id != DETAIL_HOST && !(includePlayer && id == PLAYER_CONTAINER))) continue;
                float x = child.getX() - bar.getX() - left;
                float y = child.getY() - bar.getY() - top;
                if (x >= width || x + child.getWidth() <= 0 || y >= height || y + child.getHeight() <= 0) continue;
                int alpha = Math.round(255 * child.getAlpha());
                if (alpha == 0) continue;
                int saved = alpha == 255 ? recording.save()
                        : recording.saveLayerAlpha(x, y, x + child.getWidth(), y + child.getHeight(), alpha);
                try {
                    recording.translate(x, y);
                    child.draw(recording);
                    hasContent = true;
                } finally {
                    recording.restoreToCount(saved);
                }
            }
        } catch (RuntimeException error) {
            unavailable = true;
            Log.w("OtoNavigation", "Backdrop recording unavailable", error);
        } finally {
            backdrop.endRecording();
        }
        if (unavailable || !hasContent) return false;
        canvas.drawRenderNode(backdrop);
        return true;
    }
}
