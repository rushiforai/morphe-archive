package app.southstar21.extension.youtubemusic.notification;

import android.animation.TimeInterpolator;
import android.animation.ValueAnimator;
import android.app.KeyguardManager;
import android.app.WallpaperManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.app.WallpaperColors;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.graphics.Rect;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.service.wallpaper.WallpaperService;
import android.util.Log;
import android.view.Choreographer;
import android.view.SurfaceHolder;
import android.view.animation.PathInterpolator;

import app.southstar21.extension.youtubemusic.YouTubeMusicHooks;
import app.southstar21.extension.youtubemusic.settings.Settings;

/**
 * The album art live wallpaper the patch adds to YouTube Music (see {@link LockScreenArt}).
 * <p>
 * The art shows only while the phone is locked: set on both screens (all some phones allow), the
 * home screen keeps the picked picture. The lock comes from the screen and unlock broadcasts,
 * and the keyguard is asked each time. Set on the lock screen alone (Android 14 and up tell), the
 * art always shows.
 * <p>
 * Each picture is drawn once for the screen's size on a background thread; on screen it only
 * crossfades from the last one and fades to grey while the music is paused. It draws only when
 * something changes, and nothing while it isn't visible. An effect (rain, snow, fireflies), when
 * one is picked, is drawn over the album art at up to 30 frames a second, only while the art is in
 * sight: never over the picked picture. Pictures that have been on screen are
 * let go, not recycled: the GPU may still be reading one for the last frame it was given.
 */
@SuppressWarnings("unused")
public final class AlbumArtWallpaper extends WallpaperService {
    private static final long FADE_MS = 750;
    private static final long GREY_MS = 450;
    /** How much darker the art gets while paused, on top of losing its color. */
    private static final float PAUSED_DIM = 0.2f;
    /** The effects' frame rate cap: smooth enough for falling things, half the work at 60 Hz. */
    private static final long EFFECT_FRAME_NS = 1_000_000_000L / 30 - 2_000_000L;

    /** Slow in and out: the change reads as a dissolve, not a cut. */
    private static final TimeInterpolator EASE = new PathInterpolator(0.4f, 0f, 0.2f, 1f);

    private static final class Loaded {
        final Bitmap bitmap;
        final WallpaperColors colors;

        Loaded(Bitmap bitmap, WallpaperColors colors) {
            this.bitmap = bitmap;
            this.colors = colors;
        }
    }

    @Override
    public Engine onCreateEngine() {
        return new ArtEngine();
    }

    private final class ArtEngine extends Engine implements LockScreenArt.Listener {
        private final Handler main = new Handler(Looper.getMainLooper());
        private final Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG);
        private final ColorMatrix matrix = new ColorMatrix();
        private final ColorMatrix dim = new ColorMatrix();
        private final Rect destination = new Rect();

        private int width, height;
        private boolean visible, locked;
        private final BroadcastReceiver lockReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                boolean wasLocked = locked;
                // Screen off: ready the art for when it wakes (most phones lock at once; one that
                // doesn't is caught on screen on).
                locked = Intent.ACTION_SCREEN_OFF.equals(intent.getAction()) || isLocked();
                // Unlocked in sight: crossfade to the home screen's picture.
                if (locked != wasLocked) refresh(visible);
            }
        };
        private String shownKey, loadingKey;
        private Bitmap current, previous;
        private boolean currentIsArt;
        private float fade = 1f, grey, greyTarget;
        /** How grey the outgoing picture was, kept while it fades out. */
        private float previousGrey;
        private ValueAnimator fadeAnimator, greyAnimator;
        private WallpaperColors colors;
        /** Counts loads, so a slow one that's been overtaken is dropped. */
        private volatile int generation;

        private WallpaperEffect effect;
        private int effectKind = WallpaperEffect.OFF;
        /** The effect is moving: each frame is drawn by the loop, not by draw(). */
        private boolean looping;
        private long lastFrameNanos;
        private final Choreographer.FrameCallback frame = new Choreographer.FrameCallback() {
            @Override
            public void doFrame(long nanos) {
                if (!looping) return;
                Choreographer.getInstance().postFrameCallback(this);
                long elapsed = nanos - lastFrameNanos;
                if (elapsed < EFFECT_FRAME_NS) return;
                lastFrameNanos = nanos;
                if (effect != null) effect.step(Math.min(0.1f, elapsed / 1e9f));
                drawNow();
            }
        };

        @Override
        public void onCreate(SurfaceHolder holder) {
            super.onCreate(holder);
            setOffsetNotificationsEnabled(false);
            LockScreenArt.addListener(this);
            IntentFilter filter = new IntentFilter(Intent.ACTION_SCREEN_OFF);
            filter.addAction(Intent.ACTION_SCREEN_ON);
            filter.addAction(Intent.ACTION_USER_PRESENT);
            registerReceiver(lockReceiver, filter);
            locked = isLocked();
        }

        /** Starts, stops or swaps the effect to match the settings, the lock and whether it's in sight. */
        private void updateEffect() {
            int kind = Settings.lockWallpaperEffect();
            if (kind != effectKind || effect != null && (effect.width != width || effect.height != height)) {
                effectKind = kind;
                effect = WallpaperEffect.create(kind, width, height, getResources().getDisplayMetrics().density);
            }
            boolean show = effect != null && visible && currentIsArt;
            if (show && !looping) {
                looping = true;
                lastFrameNanos = System.nanoTime();
                Choreographer.getInstance().postFrameCallback(frame);
            } else if (!show && looping) {
                looping = false;
                Choreographer.getInstance().removeFrameCallback(frame);
                // Without the effect: the last frame had it.
                drawNow();
            }
        }

        /** Whether the art may show: the phone is locked, or this is the lock screen's alone. */
        private boolean isLocked() {
            if (isPreview()) return true;
            if (Build.VERSION.SDK_INT >= 34 && (getWallpaperFlags() & WallpaperManager.FLAG_SYSTEM) == 0) return true;
            KeyguardManager keyguard = getSystemService(KeyguardManager.class);
            return keyguard != null && keyguard.isKeyguardLocked();
        }

        @Override
        public void onDestroy() {
            LockScreenArt.removeListener(this);
            try {
                unregisterReceiver(lockReceiver);
            } catch (Throwable ignored) {
                // Never registered.
            }
            stopAnimations();
            looping = false;
            Choreographer.getInstance().removeFrameCallback(frame);
            main.removeCallbacksAndMessages(null);
            current = previous = null;
            super.onDestroy();
        }

        @Override
        public void onSurfaceChanged(SurfaceHolder holder, int format, int w, int h) {
            super.onSurfaceChanged(holder, format, w, h);
            if (w != width || h != height) {
                width = w;
                height = h;
                // Drawn for the old size: draw again.
                shownKey = null;
                loadingKey = null;
            }
            refresh(false);
            draw();
        }

        @Override
        public void onSurfaceRedrawNeeded(SurfaceHolder holder) {
            super.onSurfaceRedrawNeeded(holder);
            draw();
        }

        @Override
        public void onVisibilityChanged(boolean isVisible) {
            visible = isVisible;
            if (isVisible) {
                locked = isLocked();
                refresh(false);
                draw();
            } else {
                stopAnimations();
            }
            updateEffect();
        }

        @Override
        public void onSurfaceDestroyed(SurfaceHolder holder) {
            visible = false;
            stopAnimations();
            updateEffect();
            super.onSurfaceDestroyed(holder);
        }

        @Override
        public WallpaperColors onComputeColors() {
            return colors;
        }

        @Override
        public void changed() {
            // Hidden too: ready by the time it shows, rather than changing in sight.
            refresh(visible);
        }

        /** Loads what should show, if it isn't what shows (or is loading) already. */
        private void refresh(boolean animate) {
            if (width == 0 || height == 0) return;
            updateEffect();
            LockScreenArt.Target target = LockScreenArt.target(getApplicationContext(), locked);
            boolean isArt = !target.picture && target.art != null;
            // Greying is the art's: the picture coming in leaves the outgoing art as grey as it was.
            if (isArt && currentIsArt) setGrey(LockScreenArt.paused() ? 1f : 0f, animate);
            if (target.key.equals(shownKey)) {
                // Back to what shows while something else was loading: that one no longer comes in.
                if (loadingKey != null) {
                    loadingKey = null;
                    generation++;
                }
                return;
            }
            if (target.key.equals(loadingKey)) return;
            loadingKey = target.key;
            int load = ++generation, w = width, h = height;
            if (current == null && shownKey == null) {
                // The first picture (YouTube Music just started, for one after it was closed): drawn
                // before the wallpaper first shows, so it never comes up black.
                Loaded loaded = load(target, w, h);
                loadingKey = null;
                show(target.key, loaded.bitmap, isArt, loaded.colors, false);
                return;
            }
            LockScreenArt.worker().post(() -> {
                if (load != generation) return;
                Loaded loaded = load(target, w, h);
                main.post(() -> {
                    if (load != generation || w != width || h != height) {
                        if (loaded.bitmap != null) loaded.bitmap.recycle();
                        return;
                    }
                    loadingKey = null;
                    show(target.key, loaded.bitmap, isArt, loaded.colors, animate && visible);
                });
            });
        }

        private Loaded load(LockScreenArt.Target target, int w, int h) {
            Bitmap bitmap = null;
            WallpaperColors newColors = null;
            try {
                bitmap = LockScreenArt.render(getApplicationContext(), target, w, h);
                if (bitmap != null && Build.VERSION.SDK_INT >= 27) newColors = WallpaperColors.fromBitmap(bitmap);
                // On the GPU from here: it's only drawn now, and doesn't weigh on YouTube Music.
                if (bitmap != null && Build.VERSION.SDK_INT >= 28) {
                    Bitmap gpu = bitmap.copy(Bitmap.Config.HARDWARE, false);
                    if (gpu != null) {
                        bitmap.recycle();
                        bitmap = gpu;
                    }
                }
            } catch (Throwable t) {
                Log.e(YouTubeMusicHooks.TAG, "Album art wallpaper", t);
            }
            return new Loaded(bitmap, newColors);
        }

        private void show(String key, Bitmap bitmap, boolean isArt, WallpaperColors newColors, boolean animate) {
            if (fadeAnimator != null) fadeAnimator.cancel();
            previousGrey = currentIsArt ? grey : 0f;
            previous = current;
            current = bitmap;
            if (isArt && !currentIsArt) {
                // Art after the picture: straight in its color (or grey), no greying in sight.
                if (greyAnimator != null) greyAnimator.cancel();
                grey = greyTarget = LockScreenArt.paused() ? 1f : 0f;
            }
            currentIsArt = isArt;
            shownKey = key;
            colors = newColors;
            // The effect goes with the art: on when it comes, off when the picture does.
            updateEffect();
            if (Build.VERSION.SDK_INT >= 27) notifyColorsChanged();
            if (!animate || previous == null) {
                previous = null;
                fade = 1f;
                draw();
                return;
            }
            fade = 0f;
            fadeAnimator = ValueAnimator.ofFloat(0f, 1f).setDuration(FADE_MS);
            fadeAnimator.setInterpolator(EASE);
            fadeAnimator.addUpdateListener(animator -> {
                fade = (float) animator.getAnimatedValue();
                if (fade >= 1f) previous = null;
                draw();
            });
            fadeAnimator.start();
        }

        private void setGrey(float target, boolean animate) {
            if (target == greyTarget) return;
            greyTarget = target;
            if (greyAnimator != null) greyAnimator.cancel();
            if (!animate || !visible) {
                grey = target;
                draw();
                return;
            }
            greyAnimator = ValueAnimator.ofFloat(grey, target).setDuration(GREY_MS);
            greyAnimator.setInterpolator(EASE);
            greyAnimator.addUpdateListener(animator -> {
                grey = (float) animator.getAnimatedValue();
                draw();
            });
            greyAnimator.start();
        }

        private void stopAnimations() {
            if (fadeAnimator != null) fadeAnimator.cancel();
            if (greyAnimator != null) greyAnimator.cancel();
            fade = 1f;
            grey = greyTarget;
            previous = null;
        }

        /** Draws now, unless the effect's loop is about to anyway. */
        private void draw() {
            if (!looping) drawNow();
        }

        private void drawNow() {
            SurfaceHolder holder = getSurfaceHolder();
            if (holder == null || holder.getSurface() == null || !holder.getSurface().isValid()) return;
            Canvas canvas = null;
            try {
                canvas = Build.VERSION.SDK_INT >= 26 ? holder.lockHardwareCanvas() : holder.lockCanvas();
                if (canvas == null) return;
                canvas.drawColor(Color.BLACK);
                if (previous != null) drawBitmap(canvas, previous, 1f, previousGrey);
                if (current != null) drawBitmap(canvas, current, fade, currentIsArt ? grey : 0f);
                if (looping && effect != null) effect.draw(canvas);
            } catch (Throwable t) {
                Log.e(YouTubeMusicHooks.TAG, "Album art wallpaper draw", t);
            } finally {
                if (canvas != null) {
                    try {
                        holder.unlockCanvasAndPost(canvas);
                    } catch (Throwable ignored) {
                        // The surface went away mid frame.
                    }
                }
            }
        }

        private void drawBitmap(Canvas canvas, Bitmap bitmap, float alpha, float g) {
            if (g > 0f) {
                matrix.setSaturation(1f - g);
                float scale = 1f - PAUSED_DIM * g;
                dim.setScale(scale, scale, scale, 1f);
                matrix.postConcat(dim);
                paint.setColorFilter(new ColorMatrixColorFilter(matrix));
            } else {
                paint.setColorFilter(null);
            }
            paint.setAlpha(Math.round(alpha * 255));
            destination.set(0, 0, width, height);
            canvas.drawBitmap(bitmap, null, destination, paint);
        }
    }
}
