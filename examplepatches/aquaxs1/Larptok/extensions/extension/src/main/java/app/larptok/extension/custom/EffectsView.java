package app.larptok.extension.custom;

import android.content.Context;
import android.graphics.Canvas;
import android.view.MotionEvent;
import android.view.View;

/**
 * Draws one app effect (snow, rain, ...) over a whole window. It never takes a touch, never
 * takes focus and is hidden from accessibility, and it only animates while its window is shown
 * and an effect is chosen, so "Aus" costs nothing.
 */
public final class EffectsView extends View {
    private final Particles particles;
    private boolean visible;

    public EffectsView(Context context) {
        super(context);
        particles = new Particles(context.getResources().getDisplayMetrics().density);
        setClickable(false);
        setFocusable(false);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        setWillNotDraw(false);
        // Above every sibling TikTok adds to the window, without casting a shadow.
        setTranslationZ(10000f);
    }

    /** Reads the effect settings again and starts over. */
    public void reload() {
        particles.reload(Effects.type(), Effects.amount(), Effects.speed(), getWidth(), getHeight());
        invalidate();
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        return false;
    }

    @Override
    protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        visible = visibility == VISIBLE;
        particles.pause();
        if (visible) invalidate();
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        visible = getWindowVisibility() == VISIBLE;
        particles.pause();
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (!visible) {
            particles.pause();
            return;
        }
        if (particles.draw(canvas, getWidth(), getHeight())) postInvalidateOnAnimation();
    }
}
