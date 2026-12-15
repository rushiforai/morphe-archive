package app.morphe.extension.youtube.patches;

import android.graphics.Outline;
import android.graphics.Rect;
import android.graphics.RectF;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.util.Log;

import app.morphe.extension.shared.ui.glass.GlassCapsuleDrawable;

/**
 * Clips the complete PivotBar render node, not just the first child.
 * This contains its native foreground, child drawing and bar-owned overlay.
 * Intentionally also clips the drawable's exterior shadow: visual containment
 * takes priority. Does not change the hit region or intercept touch events.
 */
final class LiquidGlassTabClip {
    private final RectF capsule = new RectF();
    private final Rect local = new Rect();
    private final Rect last = new Rect();
    private float radius = -1f;
    private View target;
    private ViewOutlineProvider previousProvider;
    private boolean previousClip;
    private boolean reported;
    private final ViewOutlineProvider outline = new ViewOutlineProvider() {
        @Override public void getOutline(View view, Outline out) {
            if (last.isEmpty()) {
                out.setEmpty();
                return;
            }
            out.setRoundRect(last, radius);
            out.setAlpha(0f);
        }
    };

    void sync(View bar, GlassCapsuleDrawable.Host host, Rect bounds) {
        if (bounds.isEmpty() || bar.getWidth() <= 0 || bar.getHeight() <= 0) {
            clear();
            return;
        }
        host.getCapsule(bounds, capsule);
        if (capsule.isEmpty()) {
            clear();
            return;
        }
        // Drawable and PivotBar use the same local coordinate system.
        local.set((int)Math.ceil(capsule.left), (int)Math.ceil(capsule.top),
                (int)Math.floor(capsule.right), (int)Math.floor(capsule.bottom));
        if (!local.intersect(0, 0, bar.getWidth(), bar.getHeight())) {
            clear();
            return;
        }
        final float r = Math.max(0f, Math.min(host.getCornerRadius(capsule),
                Math.min(local.width(), local.height()) * 0.5f));
        if (target != bar) {
            clear();
            target = bar;
            previousProvider = bar.getOutlineProvider();
            previousClip = bar.getClipToOutline();
        } else if (bar.getOutlineProvider() != outline) {
            previousProvider = bar.getOutlineProvider();
            previousClip = bar.getClipToOutline();
        }
        boolean changed = !last.equals(local) || radius != r;
        last.set(local);
        radius = r;
        if (bar.getOutlineProvider() != outline) {
            bar.setOutlineProvider(outline);
            changed = true;
        }
        if (!bar.getClipToOutline()) {
            bar.setClipToOutline(true);
            changed = true;
        }
        if (changed) bar.invalidateOutline();
        if (!reported) {
            reported = true;
            Log.i("LiquidGlassNavigation", "v7.4 PivotBar clip active; bounds=" + last
                    + "; radius=" + radius + "; hardware=" + bar.isHardwareAccelerated());
        }
    }

    void clear() {
        if (target != null && target.getOutlineProvider() == outline) {
            target.setOutlineProvider(previousProvider);
            target.setClipToOutline(previousClip);
        }
        target = null;
        previousProvider = null;
        last.setEmpty();
        radius = -1f;
        reported = false;
    }
}
