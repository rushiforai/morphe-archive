package app.southstar21.extension.youtubemusic.liquidglass;

import android.graphics.RectF;
import android.view.View;
import app.southstar21.extension.shared.liquidglass.Jelly;
import app.southstar21.extension.youtubemusic.settings.Settings;

/**
 * The song bar's glass in Jelly mode, under a swipe or a pressed button: {@link SongMelt}'s shape,
 * drawn by the bar's own glass ({@link LiquidGlassDrawable}). Its title and buttons, and where a
 * tap counts, stay out of it.
 */
final class SongJelly extends JoinedGlass {
    private final View bar;
    private final LiquidGlassDrawable glass;
    private final SongMelt melt;
    private boolean active;
    private long last;

    SongJelly(View bar, LiquidGlassDrawable glass, float density) {
        this.bar = bar;
        this.glass = glass;
        melt = new SongMelt(density);
        glass.setJelly(this);
    }

    private boolean swiping;

    void swipe(float dx) {
        if (!swiping && !allowed()) return;
        swiping = true;
        melt.swipe(dx);
        start();
    }

    void letGo() {
        if (!swiping) return;
        swiping = false;
        melt.letGo();
        start();
    }

    /** One of the bar's buttons is pressed; false to have it done as without Jelly mode. */
    boolean press(View button) {
        if (!allowed()) return false;
        melt.press(button.getLeft() + button.getWidth() / 2f - bar.getWidth() / 2f);
        start();
        return true;
    }

    void release() {
        if (!active) return;
        melt.release();
        start();
    }

    private boolean allowed() {
        return Jelly.allowed(bar.getContext(), Settings.jellyMode());
    }

    private void start() {
        glass.invalidateSelf();
        if (active && !idle) return;
        active = true;
        idle = false;
        last = System.nanoTime();
        bar.postOnAnimation(step);
    }

    private final Runnable step = this::step;

    private void step() {
        if (!active) return;
        long now = System.nanoTime();
        float dt = Math.min((now - last) / 1e9f, 1f / 30f);
        last = now;
        boolean moving = melt.step(dt);
        if (melt.resting() || !bar.isShown()) stop();
        glass.invalidateSelf();
        // Held still, nothing moves: the next touch goes on from here.
        if (active && (moving || swiping)) bar.postOnAnimation(step);
        else if (active) idle = true;
    }

    /** Held, and as far as it goes. */
    private boolean idle;

    @Override
    boolean active() {
        return active;
    }

    @Override
    void stop() {
        active = swiping = idle = false;
        melt.reset();
        bar.removeCallbacks(step);
    }

    @Override
    boolean shape(View host, RectF pill) {
        if (!active) return false;
        melt.shapes(goo, pill.left, pill.right, pill.centerY(), pill.height(),
                1f - NavbarStyle.miniPlayer().roundness);
        if (!goo.measure()) return false;
        bounds.set(goo.left, goo.top, goo.right, goo.bottom);
        songTop = barTop = goo.top;
        songBottom = barBottom = goo.bottom;
        seam = goo.bottom + 1f;
        return true;
    }
}
