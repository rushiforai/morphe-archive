package app.southstar21.extension.youtubemusic.notification;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Point;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.hardware.display.DisplayManager;
import android.os.Handler;
import android.os.Looper;
import android.text.format.DateFormat;
import android.view.Choreographer;
import android.view.Display;
import android.view.View;

import java.util.Date;

import app.southstar21.extension.youtubemusic.settings.Settings;
import app.southstar21.extension.shared.settings.Tr;

/**
 * The menu's picture of the lock screen with the album art wallpaper: what it shows right now
 * (the playing song's art, greyed while paused, or the picked picture), the clock over it, and
 * the effect moving, all drawn small in a phone-shaped frame. It follows the settings as they
 * change, and moves only while it's on screen.
 */
@SuppressLint("ViewConstructor")
public final class LockScreenPreview extends View implements LockScreenArt.Listener {
    private static final long FRAME_NS = 1_000_000_000L / 30 - 2_000_000L;

    private final float density;
    private final float screenAspect;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final Paint rim = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint clock = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint date = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path clip = new Path();
    private final RectF frame = new RectF();
    private final ColorMatrix grey = new ColorMatrix();

    private Bitmap picture;
    private String shownKey;
    private volatile int generation;
    private WallpaperEffect effect;
    private int effectKind = -1;
    private boolean looping;
    private long lastFrameNanos;

    private final Choreographer.FrameCallback frameCallback = new Choreographer.FrameCallback() {
        @Override
        public void doFrame(long nanos) {
            if (!looping) return;
            Choreographer.getInstance().postFrameCallback(this);
            long elapsed = nanos - lastFrameNanos;
            if (elapsed < FRAME_NS) return;
            lastFrameNanos = nanos;
            if (effect != null) effect.step(Math.min(0.1f, elapsed / 1e9f));
            invalidate();
        }
    };

    public LockScreenPreview(Context context) {
        super(context);
        density = getResources().getDisplayMetrics().density;
        Point size = new Point(1080, 2340);
        DisplayManager displays = context.getSystemService(DisplayManager.class);
        Display display = displays == null ? null : displays.getDisplay(Display.DEFAULT_DISPLAY);
        if (display != null) display.getRealSize(size);
        screenAspect = Math.max(size.x, size.y) / (float) Math.min(size.x, size.y);
        rim.setStyle(Paint.Style.STROKE);
        rim.setStrokeWidth(1.5f * density);
        rim.setColor(0x33FFFFFF);
        clock.setColor(Color.WHITE);
        clock.setTextAlign(Paint.Align.CENTER);
        clock.setTypeface(Typeface.create("sans-serif-light", Typeface.NORMAL));
        clock.setShadowLayer(4 * density, 0, density, 0x55000000);
        date.set(clock);
        date.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);
        setContentDescription(Tr.t("Preview of your lock screen"));
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int width = Math.round(150 * density);
        setMeasuredDimension(width, Math.round(width * screenAspect));
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        LockScreenArt.addListener(this);
        changed();
    }

    @Override
    protected void onDetachedFromWindow() {
        LockScreenArt.removeListener(this);
        stopLoop();
        super.onDetachedFromWindow();
    }

    @Override
    protected void onVisibilityChanged(View changedView, int visibility) {
        super.onVisibilityChanged(changedView, visibility);
        if (isAttachedToWindow()) updateEffect();
    }

    /** YouTube Music left with the menu open: the view still counts as visible, its window doesn't. */
    @Override
    protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        if (visibility != VISIBLE) stopLoop();
        else if (isAttachedToWindow()) updateEffect();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        shownKey = null;
        effectKind = -1;
        changed();
    }

    @Override
    public void changed() {
        updateEffect();
        int w = getWidth(), h = getHeight();
        if (w == 0 || h == 0) return;
        LockScreenArt.Target target = LockScreenArt.target(getContext(), true);
        if (target.key.equals(shownKey)) {
            invalidate();
            return;
        }
        shownKey = target.key;
        int load = ++generation;
        Context app = getContext().getApplicationContext();
        LockScreenArt.worker().post(() -> {
            // Overtaken while it waited (a slider moving).
            if (load != generation) return;
            Bitmap bitmap = null;
            try {
                bitmap = LockScreenArt.render(app, target, w, h);
            } catch (Throwable ignored) {
                // Black, as the wallpaper would be.
            }
            Bitmap result = bitmap;
            main.post(() -> {
                if (load != generation) return;
                picture = result;
                invalidate();
            });
        });
    }

    private void updateEffect() {
        int kind = Settings.lockWallpaperEffect();
        int w = getWidth(), h = getHeight();
        if (kind != effectKind) {
            effectKind = kind;
            // The phone's own density, shrunk with the screen: the effect looks as it will there.
            float scale = w / (float) Math.max(1, getResources().getDisplayMetrics().widthPixels);
            effect = WallpaperEffect.create(kind, w, h, density * Math.max(0.35f, scale * 1.6f));
        }
        boolean show = effect != null && isShown() && isAttachedToWindow()
                && getWindowVisibility() == VISIBLE;
        if (show && !looping) {
            looping = true;
            lastFrameNanos = System.nanoTime();
            Choreographer.getInstance().postFrameCallback(frameCallback);
        } else if (!show) {
            stopLoop();
            invalidate();
        }
    }

    private void stopLoop() {
        looping = false;
        Choreographer.getInstance().removeFrameCallback(frameCallback);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        int w = getWidth(), h = getHeight();
        float radius = 20 * density;
        frame.set(0, 0, w, h);
        clip.reset();
        clip.addRoundRect(frame, radius, radius, Path.Direction.CW);
        canvas.save();
        canvas.clipPath(clip);
        canvas.drawColor(Color.BLACK);
        if (picture != null) {
            if (LockScreenArt.paused()) {
                grey.setSaturation(0f);
                ColorMatrix dim = new ColorMatrix();
                dim.setScale(0.8f, 0.8f, 0.8f, 1f);
                grey.postConcat(dim);
                paint.setColorFilter(new ColorMatrixColorFilter(grey));
            } else {
                paint.setColorFilter(null);
            }
            canvas.drawBitmap(picture, null, frame, paint);
        }
        if (effect != null && looping) effect.draw(canvas);
        // A lock screen's clock and date, so it reads as one.
        Date now = new Date();
        clock.setTextSize(w * 0.22f);
        date.setTextSize(w * 0.065f);
        canvas.drawText(DateFormat.format("EEE, MMM d", now).toString(), w / 2f, h * 0.12f, date);
        canvas.drawText(DateFormat.getTimeFormat(getContext()).format(now), w / 2f, h * 0.12f + w * 0.24f, clock);
        canvas.restore();
        canvas.drawRoundRect(frame, radius, radius, rim);
    }
}
