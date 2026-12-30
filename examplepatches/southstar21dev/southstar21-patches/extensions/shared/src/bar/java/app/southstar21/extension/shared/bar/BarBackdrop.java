package app.southstar21.extension.shared.bar;

import android.graphics.Canvas;
import android.graphics.RectF;
import android.view.View;
import android.view.ViewGroup;

import app.southstar21.extension.shared.liquidglass.Siblings;

/**
 * What is behind the bar, for a bar whose host holds nothing but itself: it stands in the app's own
 * container, or in a view inside Compose. Without one ({@link FloatingBar#setBackdrop}) the glass shows
 * what is in the host below the bar.
 */
public abstract class BarBackdrop {
    /** The bar it belongs to. */
    BarController owner;
    private boolean changed = true;

    /**
     * Draws what is behind the bar, in the coordinates of the bar's host and as far around as the canvas
     * goes: the glass blurs and bends a little more than it covers. It must not hold the bar itself, which
     * would then draw itself without end. On the main thread, while the bar is drawn; hardware canvases
     * only, so a RenderNode the app already has can go straight in.
     *
     * @return false for nothing to show now: the bar is an opaque pill then
     */
    public abstract boolean draw(Canvas canvas);

    /**
     * It looks different now. The glass draws only when told so: call this whenever what {@link #draw}
     * draws was made anew, a scroll included. Not needed for {@link #of}.
     */
    public final void changed() {
        changed = true;
        if (owner != null) owner.backdropChanged();
    }

    /** Whether it changed near the bar since the last frame. {@code region} is in the host's coordinates. */
    boolean takeChange(ViewGroup host, RectF region) {
        boolean was = changed;
        changed = false;
        return was;
    }

    /** The view to look for videos in, if any. */
    View content() {
        return null;
    }

    /**
     * A view elsewhere in the same window, drawn as it is on screen; it doesn't have to say when it changes.
     * Videos in it show through too.
     *
     * @param pages holds the app's pages and not the bar
     */
    public static BarBackdrop of(View pages) {
        return new Pages(pages);
    }

    private static final class Pages extends BarBackdrop {
        private final View pages;
        private final ChangeWatch watch = new ChangeWatch();
        private final RectF region = new RectF();
        private final int[] at = new int[2], from = new int[2];
        private long place;

        Pages(View pages) {
            this.pages = pages;
        }

        @Override
        View content() {
            return pages;
        }

        @Override
        public boolean draw(Canvas canvas) {
            if (owner == null || !pages.isShown() || pages.getWidth() == 0) return false;
            pages.getLocationInWindow(at);
            owner.host().getLocationInWindow(from);
            int save = canvas.save();
            canvas.translate(at[0] - from[0] - pages.getLeft() - pages.getTranslationX(),
                    at[1] - from[1] - pages.getTop() - pages.getTranslationY());
            RenderLoop.recorded(pages);
            Siblings.draw(canvas, pages, true);
            canvas.restoreToCount(save);
            return true;
        }

        @Override
        boolean takeChange(ViewGroup host, RectF near) {
            boolean changed = super.takeChange(host, near);
            pages.getLocationInWindow(at);
            host.getLocationInWindow(from);
            long now = (at[0] - from[0]) * 31L + at[1] - from[1];
            now = now * 31 + pages.getWidth();
            now = now * 31 + pages.getHeight();
            now = now * 31 + Float.floatToIntBits(pages.getAlpha());
            now = now * 31 + (pages.isShown() ? 1 : 0);
            if (now != place) {
                place = now;
                changed = true;
            }
            if (changed) {
                watch.markChanged();
                return true;
            }
            if (!pages.isDirty()) return false;
            if (!(pages.getParent() instanceof ViewGroup)) return true;
            ViewGroup parent = (ViewGroup) pages.getParent();
            parent.getLocationInWindow(at);
            region.set(near);
            region.offset(from[0] - at[0], from[1] - at[1]);
            int index = parent.indexOfChild(pages);
            return watch.changed(parent, index, index + 1, region, null);
        }
    }
}
