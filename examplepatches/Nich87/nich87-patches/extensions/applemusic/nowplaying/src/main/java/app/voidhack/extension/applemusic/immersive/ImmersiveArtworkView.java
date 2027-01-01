package app.voidhack.extension.applemusic.immersive;

import android.content.Context;
import android.graphics.*;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.View;

import app.voidhack.extension.applemusic.diagnostics.PatchLog;
import app.voidhack.extension.applemusic.immersive.ImmersivePolicy.ArtworkSource;
import app.voidhack.extension.applemusic.immersive.ImmersivePolicy.ArtworkSource.Action;

import java.util.function.BooleanSupplier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

final class ImmersiveArtworkView extends View {
    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor(r -> new Thread(r, "Immersive artwork"));
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Shader.TileMode CLAMP = Shader.TileMode.CLAMP;
    private final Paint coverPaint = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG);
    private final Paint scrimPaint = new Paint(Paint.DITHER_FLAG);
    private final RectF bounds = new RectF(), hero = new RectF();
    private final Rect titleBand = new Rect();
    private final BooleanSupplier ownerActive;
    private final Runnable onStateChanged;
    private final ArtworkSource state = new ArtworkSource();
    private final Runnable clearMissing = this::clearMissing;
    private Frame current, previous;
    private final Runnable finishFade = () -> {
        previous = null;
        invalidate();
    };
    private Future<?> job;
    private boolean crop, split, rtl, hidden;
    private float splitFraction = .5f;
    private ImmersivePolicy.SplitGeometry geometry;
    private long changed;
    private float quiet, fromQuiet, titleProgress;
    private long quietSince;

    ImmersiveArtworkView(Context context, BooleanSupplier ownerActive, Runnable onStateChanged) {
        super(context);
        this.ownerActive = ownerActive;
        this.onStateChanged = onStateChanged;
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        setVisibility(INVISIBLE);
    }

    boolean ready() { return state.ready(); }

    void source(Bitmap bitmap) {
        if (bitmap != null && bitmap.isRecycled()) bitmap = null;
        int gen = bitmap == null ? 0 : bitmap.getGenerationId();
        Action action = state.onSource(bitmap, gen);
        if (action == Action.NONE) return;
        cancelJob();
        updateMissingTimeout(action);
        if (action == Action.PREPARE) prepare(bitmap, gen, state.ticket());
    }

    void clear() {
        boolean wasReady = state.onClear();
        cancelJob();
        MAIN.removeCallbacks(clearMissing);
        if (!wasReady) return;
        dropFrames();
    }

    private void cancelJob() {
        if (job != null) job.cancel(true);
        job = null;
    }

    private void updateMissingTimeout(Action action) {
        MAIN.removeCallbacks(clearMissing);
        if (action == Action.HOLD) MAIN.postDelayed(clearMissing, ImmersivePolicy.MISSING_ARTWORK_GRACE_MS);
    }

    private void clearMissing() {
        if (!ownerActive.getAsBoolean() || !state.onMissingTimeout()) return;
        dropFrames();
        onStateChanged.run();
    }

    private void dropFrames() {
        MAIN.removeCallbacks(finishFade);
        coverPaint.setShader(null);
        scrimPaint.setShader(null);
        current = previous = null;
        invalidate();
    }

    private void prepare(Bitmap bitmap, int gen, int ticket) {
        int limit = Math.min(1440, Math.max(getWidth(), getHeight()));
        if (limit <= 0) limit = Math.min(1440, getResources().getDisplayMetrics().widthPixels);
        final int displayLimit = Math.max(1, limit);
        job = WORKER.submit(() -> {
            ImmersiveBlur data;
            try {
                data = ImmersiveBlur.prepare(bitmap, displayLimit);
            } catch (RuntimeException error) {
                PatchLog.d("ImmersivePlayer", "Artwork loader released bitmap", error);
                data = null;
            }
            ImmersiveBlur result = data;
            MAIN.post(() -> {
                if (!ownerActive.getAsBoolean()) return;
                boolean wasReady = ready();
                Action action = state.onPrepared(ticket, bitmap, gen, result != null);
                if (action == Action.NONE) return;
                job = null;
                updateMissingTimeout(action);
                if (action != Action.APPLY) return;
                MAIN.removeCallbacks(finishFade);
                long now = SystemClock.uptimeMillis();
                if (previous == null || now - changed >= 160L) previous = current;
                if (previous != null) MAIN.postDelayed(finishFade, 320);
                current = new Frame(result);
                changed = now;
                rebuild();
                if (!wasReady) onStateChanged.run();
            });
        });
    }

    void style(boolean newCrop, boolean newSplit, boolean newRtl, float newFraction) {
        if (crop == newCrop && split == newSplit && rtl == newRtl && splitFraction == newFraction) return;
        crop = newCrop;
        split = newSplit;
        rtl = newRtl;
        splitFraction = newFraction;
        rebuild();
    }

    void titleBand(Rect band, float progress) {
        if (titleProgress != progress) {
            titleProgress = progress;
            invalidate();
        }
        if (titleBand.equals(band)) return;
        titleBand.set(band);
        rebuild();
    }

    void quiet(boolean value) {
        if (hidden == value) return;
        hidden = value;
        fromQuiet = quiet;
        quietSince = SystemClock.uptimeMillis();
        invalidate();
    }

    @Override protected void onSizeChanged(int w, int h, int oldW, int oldH) { rebuild(); }

    private void rebuild() {
        float w = getWidth(), h = getHeight();
        if (w <= 0 || h <= 0) return;
        bounds.set(0, 0, w, h);
        if (split) {
            geometry = new ImmersivePolicy.SplitGeometry(w, h, splitFraction, rtl);
            hero.set(geometry.left, 0, geometry.right, h);
        } else {
            float side = Math.min(w, h);
            float left = (w - side) / 2;
            hero.set(left, 0, left + side, side);
        }
        if (current != null) current.layout();
        if (previous != null) previous.layout();
        invalidate();
    }

    private final class Frame {
        final ImmersiveBlur data;
        Shader cover, scrim, contentScrim, titleScrim;
        float titleBrightness;
        Frame(ImmersiveBlur data) { this.data = data; }

        void layout() {
            RectF target = crop ? bounds : hero;
            BitmapShader texture = new BitmapShader(data.cover, CLAMP, CLAMP);
            float scale = Math.max(target.width() / data.cover.getWidth(), target.height() / data.cover.getHeight());
            Matrix matrix = new Matrix();
            matrix.setScale(scale, scale);
            matrix.postTranslate(target.centerX() - data.cover.getWidth() * scale / 2,
                    target.centerY() - data.cover.getHeight() * scale / 2);
            texture.setLocalMatrix(matrix);
            RectF source = new RectF(0, 0, data.cover.getWidth(), data.cover.getHeight());
            matrix.mapRect(source);
            titleScrim = null;
            if (!split && !titleBand.isEmpty()) {
                titleBrightness = brightnessIn(new RectF(titleBand), target, source);
                float feather = Math.max(2f * titleBand.height(), 72 * getResources().getDisplayMetrics().density);
                float startY = Math.max(0f, titleBand.top - feather);
                float span = Math.max(1f, bounds.bottom - startY);
                float solid = Math.min(1f, (titleBand.top - startY) / span);
                int clear = data.tone & 0xffffff;
                titleScrim = new LinearGradient(0, startY, 0, bounds.bottom,
                        new int[]{clear, clear | 0x28000000, data.tone, data.tone},
                        new float[]{0f, solid * .35f, solid, 1f}, CLAMP);
            }
            cover = texture;
            if (!crop) {
                Shader mask;
                if (split) {
                    mask = new LinearGradient(geometry.featherStart, 0, geometry.featherEnd, 0,
                            Color.WHITE, Color.TRANSPARENT, CLAMP);
                } else {
                    mask = bounds.width() <= bounds.height()
                        ? new LinearGradient(0, hero.height() * .72f, 0, hero.bottom, Color.WHITE, Color.TRANSPARENT, CLAMP)
                        : new LinearGradient(hero.left, 0, hero.right, 0,
                                new int[]{0, -1, -1, 0}, new float[]{0, .15f, .85f, 1}, CLAMP);
                }
                cover = new ComposeShader(texture, mask, PorterDuff.Mode.DST_IN);
            }
            int rgb = data.tone & 0xffffff;
            int depth = ImmersivePolicy.depthAlpha(data.brightness, false);
            scrim = new LinearGradient(0, 0, 0, bounds.height(),
                    new int[]{rgb | (Math.round(depth * .32f) << 24), rgb, rgb | (depth << 24)},
                    new float[]{0, .36f, 1}, CLAMP);
            contentScrim = null;
            if (split) {
                RectF column = new RectF(Math.min(geometry.boundary, geometry.contentEdge), 0,
                        Math.max(geometry.boundary, geometry.contentEdge), bounds.height());
                float brightness = Math.max(data.brightness, brightnessIn(column, target, source));
                int shade = ImmersivePolicy.depthAlpha(brightness, true);
                float stop = (geometry.boundary - geometry.scrimStart) / (geometry.contentEdge - geometry.scrimStart);
                contentScrim = new LinearGradient(geometry.scrimStart, 0, geometry.contentEdge, 0,
                        new int[]{rgb, rgb | (Math.round(shade * .8f) << 24), rgb | (shade << 24)}, new float[]{0, stop, 1}, CLAMP);
            }
        }

        private float brightnessIn(RectF region, RectF target, RectF source) {
            float brightness = crop ? 0 : data.regionBrightness(true, region.left / bounds.width(), region.top / bounds.height(),
                    region.right / bounds.width(), region.bottom / bounds.height());
            if (region.intersect(target)) {
                brightness = Math.max(brightness, data.regionBrightness(false,
                        (region.left - source.left) / source.width(), (region.top - source.top) / source.height(),
                        (region.right - source.left) / source.width(), (region.bottom - source.top) / source.height()));
            }
            return brightness;
        }

        void draw(Canvas c, int alpha) {
            if (alpha <= 0) return;
            // Group opacity keeps a dissolving cover and its atmosphere one composited frame.
            int layer = alpha < 255 ? c.saveLayerAlpha(bounds, alpha) : c.save();
            int artworkLayer = c.save();
            float zoom = split ? 1 : 1 + .035f * quiet;
            c.scale(zoom, zoom, bounds.centerX(), bounds.centerY());
            coverPaint.setShader(null);
            if (!crop) c.drawBitmap(data.atmosphere, null, bounds, coverPaint);
            coverPaint.setShader(cover);
            c.drawRect(crop ? bounds : hero, coverPaint);
            scrimPaint.setShader(scrim);
            scrimPaint.setAlpha(ImmersivePolicy.depthOpacity(quiet));
            c.drawRect(bounds, scrimPaint);
            if (contentScrim != null) {
                scrimPaint.setShader(contentScrim);
                scrimPaint.setAlpha(ImmersivePolicy.splitContentOpacity(quiet, titleProgress));
                c.drawRect(bounds, scrimPaint);
            }
            c.restoreToCount(artworkLayer);
            int titleAlpha = split ? 0 : ImmersivePolicy.titleScrimAlpha(titleScrim != null, titleProgress > 0, titleBrightness);
            if (titleAlpha > 0) {
                scrimPaint.setShader(titleScrim);
                scrimPaint.setAlpha(Math.round(titleAlpha * titleProgress));
                c.drawRect(bounds, scrimPaint);
            }
            c.restoreToCount(layer);
        }
    }

    @Override protected void onDraw(Canvas canvas) {
        if (current == null) return;
        long now = SystemClock.uptimeMillis();
        float t = Math.min(1f, (now - quietSince) / 1800f);
        quiet = fromQuiet + ((hidden ? 1f : 0f) - fromQuiet) * t;
        float fade = previous == null ? 1 : Math.min(1f, (now - changed) / 320f);
        if (fade < 1) previous.draw(canvas, 255);
        else previous = null;
        current.draw(canvas, Math.round(255 * fade));
        if (fade < 1 || t < 1) postInvalidateOnAnimation();
    }
}
