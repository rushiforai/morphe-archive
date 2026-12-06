/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.media.apng;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.drawable.Animatable;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Plays an APNG, drawing each frame in the background just before it is due, so only the frame shown and the
 * next one are held. It stops while the view isn't shown.
 */
final class AnimatedApng extends Drawable implements Animatable, Runnable {
    private static final ExecutorService RENDERER = Executors.newFixedThreadPool(2);
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private final Apng.Animation animation;
    private final Apng.Player player;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    // Main thread only.
    private Bitmap shown;
    private int shownFrame;
    private Bitmap ready;
    private boolean rendering;
    private boolean due;
    private boolean running;
    private int played;
    // The player still has to draw the first frame the poster shows, as later frames build on it.
    private boolean skipFirst;

    /**
     * Starts from [poster], the first frame drawn the same way, when there is one. [drawn] says [player] drew
     * it itself, so it goes on with the second frame.
     */
    AnimatedApng(Apng.Animation animation, Apng.Player player, Bitmap poster, boolean drawn) {
        this.animation = animation;
        this.player = player;
        this.shown = poster;
        skipFirst = poster != null && !drawn;
        renderNext();
    }

    @Override
    public void draw(Canvas canvas) {
        if (shown != null) canvas.drawBitmap(shown, null, getBounds(), paint);
        if (!running && isVisible()) start();
    }

    /** The current frame's time is up. */
    @Override
    public void run() {
        if (!running) return;
        due = true;
        if (ready != null) advance();
    }

    private void advance() {
        due = false;
        int frame = (shownFrame + 1) % animation.frameCount();
        if (frame == 0) {
            played++;
            // Zero plays means it loops forever.
            if (animation.plays > 0 && played >= animation.plays) {
                running = false;
                return;
            }
        }
        shown = ready;
        shownFrame = frame;
        ready = null;
        invalidateSelf();
        scheduleSelf(this, SystemClock.uptimeMillis() + animation.delayMs(frame));
        renderNext();
    }

    /** Draws the next frame in the background, into the bitmap that isn't shown. */
    private void renderNext() {
        if (rendering) return;
        rendering = true;
        RENDERER.execute(() -> {
            Bitmap frame;
            try {
                frame = player.render();
            } catch (RuntimeException | OutOfMemoryError error) {
                Log.w("MixSync", "Animated image frame failed: " + error.getClass().getSimpleName());
                frame = null;
            }
            Bitmap result = frame;
            MAIN.post(() -> {
                rendering = false;
                if (result == null) {
                    running = false;
                    return;
                }
                if (skipFirst) {
                    skipFirst = false;
                    renderNext();
                    return;
                }
                if (shown == null) {
                    shown = result;
                    invalidateSelf();
                    renderNext();
                    return;
                }
                ready = result;
                if (due && running) advance();
            });
        });
    }

    @Override
    public boolean setVisible(boolean visible, boolean restart) {
        boolean changed = super.setVisible(visible, restart);
        if (!visible) stop();
        return changed;
    }

    @Override
    public void start() {
        if (running || animation.plays > 0 && played >= animation.plays) return;
        running = true;
        scheduleSelf(this, SystemClock.uptimeMillis() + animation.delayMs(shownFrame));
        if (ready == null) renderNext();
    }

    @Override
    public void stop() {
        running = false;
        due = false;
        unscheduleSelf(this);
    }

    @Override
    public boolean isRunning() {
        return running;
    }

    @Override
    public int getIntrinsicWidth() {
        return player.width();
    }

    @Override
    public int getIntrinsicHeight() {
        return player.height();
    }

    @Override
    public void setAlpha(int alpha) {
        paint.setAlpha(alpha);
        invalidateSelf();
    }

    @Override
    public void setColorFilter(ColorFilter filter) {
        paint.setColorFilter(filter);
        invalidateSelf();
    }

    @SuppressWarnings("deprecation") // Abstract in Drawable, so it must be implemented.
    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
