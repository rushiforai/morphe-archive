package oto.glow;

import android.animation.ValueAnimator;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.ImageView;
import android.widget.SeekBar;
import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

public final class GlowPlayback {
    private static final int PROGRESS = 0x7f0a050b;
    private static final int PLAY_PAUSE = 0x7f0a04d5;
    private static final int PREVIOUS = 0x7f0a04e0;
    private static final int NEXT = 0x7f0a04de;
    private static final int FAVOURITE = 0x7f0a035c;
    private static final int SHUFFLE = 0x7f0a05bb;
    private static final int REPEAT = 0x7f0a0531;
    private static final Map<Drawable, WeakReference<Track>> TRACKS = new WeakHashMap<>();
    private static final Map<Drawable, WeakReference<Track>> PLAY_ICONS = new WeakHashMap<>();
    private static final Path WAVE_PATH = new Path();
    private static final Set<Drawable> ROUNDABLE_ICONS = Collections.newSetFromMap(new WeakHashMap<>());
    private static boolean squiggly;
    private static boolean roundedIcons;

    private GlowPlayback() {}

    public static void attach(View root) {
        attachTrack(root, null);
    }

    public static void attachClassic(View root, Drawable original) {
        attachTrack(root, original);
    }

    private static void attachTrack(View root, Drawable original) {
        if (root == null) return;
        GlowSettings.apply(root.getContext());
        SeekBar seek = root.findViewById(PROGRESS);
        if (seek != null && seek.getProgressDrawable() != null) {
            Drawable wave = seek.getProgressDrawable();
            Track track = new Track(seek, original, wave);
            seek.setTag(PROGRESS, track);
            WeakReference<Track> reference = new WeakReference<>(track);
            TRACKS.put(wave, reference);
            ImageView play = root.findViewById(PLAY_PAUSE);
            if (original != null && play != null && play.getDrawable() != null) {
                PLAY_ICONS.put(play.getDrawable(), reference);
            }
            track.applyStyle();
        }
        attachIcons(root);
    }

    private static void attachIcons(View root) {
        wrap(root, PREVIOUS, RoundedIcon.Shape.PREVIOUS);
        wrap(root, NEXT, RoundedIcon.Shape.NEXT);
        wrap(root, FAVOURITE, RoundedIcon.Shape.FAVOURITE);
        wrap(root, SHUFFLE, RoundedIcon.Shape.SHUFFLE);
        wrap(root, REPEAT, RoundedIcon.Shape.REPEAT);
    }

    private static void wrap(View root, int id, RoundedIcon.Shape shape) {
        ImageView view = root.findViewById(id);
        if (view == null) return;
        Drawable original = view.getDrawable();
        if (original == null || original instanceof RoundedIcon) return;
        RoundedIcon icon = new RoundedIcon(original, shape);
        view.setImageDrawable(icon);
        // ImageView detaches the old drawable from its callback when installing the wrapper.
        original.setCallback(icon);
        ROUNDABLE_ICONS.add(icon);
    }

    static void configure(boolean wave, boolean icons) {
        if (squiggly != wave) {
            squiggly = wave;
            for (WeakReference<Track> reference : TRACKS.values()) {
                Track track = reference.get();
                if (track != null) track.applyStyle();
            }
        }
        if (roundedIcons != icons) {
            roundedIcons = icons;
            for (Drawable icon : ROUNDABLE_ICONS) icon.invalidateSelf();
        }
    }

    public static boolean shouldInvalidateLevel(Drawable wave) {
        return trackFor(wave) != null;
    }

    public static boolean drawTrack(Drawable wave, Canvas canvas, Paint elapsed, Paint remaining) {
        Track track = trackFor(wave);
        if (track == null) return false;
        Rect bounds = wave.getBounds();
        float progressX = bounds.left + bounds.width() * (wave.getLevel() / 10000f);
        float y = bounds.exactCenterY();
        canvas.drawLine(progressX, y, bounds.right, y, remaining);
        if (progressX > bounds.left
                && !drawElapsedWave(track, canvas, bounds.left, progressX, y, bounds.height(),
                        elapsed.getStrokeWidth(), elapsed)) {
            canvas.drawLine(bounds.left, y, progressX, y, elapsed);
        }
        return true;
    }

    public static boolean drawSquigglySegment(SeekBar seek, Canvas canvas, float left, float top, float right,
            float bottom, float leftRadius, float rightRadius, Paint paint) {
        if (!(seek.getTag(PROGRESS) instanceof Track)) return false;
        Track track = (Track) seek.getTag(PROGRESS);
        float height = bottom - top;
        return drawElapsedWave(track, canvas, left, right, (top + bottom) / 2f, height, height, paint);
    }

    private static boolean drawElapsedWave(Track track, Canvas canvas, float left, float right,
            float center, float trackHeight, float straightStroke, Paint paint) {
        float amount = track.waveAmount;
        if (!squiggly || amount <= 0f || right <= left) return false;
        float height = Math.max(trackHeight, 5 * track.seek.getResources().getDisplayMetrics().density);
        float waveStroke = Math.max(straightStroke, height * 0.58f);
        float stroke = straightStroke + (waveStroke - straightStroke) * amount;
        drawWave(canvas, left, right, center, height, stroke, amount, paint, track.phase());
        track.requestFrame();
        return true;
    }

    private static void drawWave(Canvas canvas, float left, float right, float center,
            float height, float waveStroke, float amount, Paint paint, float phase) {
        float amplitude = height * 0.88f * amount;
        float period = height * 5.2f;
        double frequency = 2 * Math.PI / period;
        WAVE_PATH.rewind();
        WAVE_PATH.moveTo(left, center);
        for (float x = left + period / 12f; x < right; x += period / 12f) {
            float taper = Math.min(1f, 4f * Math.min(x - left, right - x) / period);
            WAVE_PATH.lineTo(x, center + (float) Math.sin(x * frequency + phase) * amplitude * taper);
        }
        WAVE_PATH.lineTo(right, center);
        Paint.Style style = paint.getStyle();
        Paint.Cap cap = paint.getStrokeCap();
        float stroke = paint.getStrokeWidth();
        try {
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeWidth(waveStroke);
            canvas.drawPath(WAVE_PATH, paint);
        } finally {
            paint.setStrokeWidth(stroke);
            paint.setStrokeCap(cap);
            paint.setStyle(style);
        }
    }

    static boolean useRoundedIcons() {
        return roundedIcons;
    }

    public static void playIconState(Drawable icon, boolean playing) {
        WeakReference<Track> reference = PLAY_ICONS.get(icon);
        Track track = reference == null ? null : reference.get();
        if (track != null) track.setPlaying(playing);
    }

    public static void trackState(Drawable wave, boolean playing) {
        Track track = trackFor(wave);
        if (track != null) track.setPlaying(playing);
    }

    private static Track trackFor(Drawable wave) {
        WeakReference<Track> reference = TRACKS.get(wave);
        return reference == null ? null : reference.get();
    }

    private static final class Track {
        private static final long PERIOD_MS = 2500;
        private static final long MORPH_MS = 320;
        private final SeekBar seek;
        private final Drawable original;
        private final Drawable wave;
        private boolean playing;
        private long started;
        private long offset;
        private float waveAmount;
        private ValueAnimator morph;

        Track(SeekBar seek, Drawable original, Drawable wave) {
            this.seek = seek;
            this.original = original;
            this.wave = wave;
        }

        void applyStyle() {
            if (morph != null) {
                morph.cancel();
                morph = null;
            }
            waveAmount = playing ? 1f : 0f;
            Drawable target = squiggly || original == null ? wave : original;
            if (seek.getProgressDrawable() != target) seek.setProgressDrawable(target);
            if (target == wave) {
                wave.setLevel(Math.round(10000f * seek.getProgress() / Math.max(1, seek.getMax())));
            }
            seek.invalidate();
        }

        void setPlaying(boolean active) {
            if (playing == active) return;
            long now = SystemClock.uptimeMillis();
            if (active) started = now;
            else offset = (offset + now - started) % PERIOD_MS;
            playing = active;
            if (morph != null) morph.cancel();
            float target = active ? 1f : 0f;
            if (!squiggly || !ValueAnimator.areAnimatorsEnabled() || waveAmount == target) {
                morph = null;
                waveAmount = target;
                if (squiggly) seek.invalidate();
                return;
            }
            morph = ValueAnimator.ofFloat(waveAmount, target);
            morph.setDuration(MORPH_MS);
            morph.setInterpolator(new AccelerateDecelerateInterpolator());
            morph.addUpdateListener(animation -> {
                waveAmount = (float) animation.getAnimatedValue();
                seek.invalidate();
            });
            morph.start();
        }

        boolean animating() {
            return playing && ValueAnimator.areAnimatorsEnabled();
        }

        float phase() {
            long time = offset + (animating() ? SystemClock.uptimeMillis() - started : 0);
            return (float) ((time % PERIOD_MS) * (2 * Math.PI / PERIOD_MS));
        }

        void requestFrame() {
            if (animating() && seek.isShown()) seek.postInvalidateOnAnimation();
        }
    }
}
