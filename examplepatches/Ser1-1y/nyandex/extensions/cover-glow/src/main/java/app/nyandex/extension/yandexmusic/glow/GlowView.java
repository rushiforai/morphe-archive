/*
 * Copyright 2026 Nyandex contributors.
 *
 * Nyandex: Yandex Music patches for Morphe Patcher.
 * Licensed under the GNU General Public License v3.0; see LICENSE and NOTICE.
 */

package app.nyandex.extension.yandexmusic.glow;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.provider.Settings;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;

/**
 * The glow itself: on each beat a soft rounded ring in the cover's colour leaves the edge of the
 * cover and spreads outwards while it fades; a faint light around the cover follows the loudness.
 *
 * <p>Compose lays the view out in the player's column right before the cover carousel, as wide as
 * the carousel and {@link CoverGlow#span} high, centred on the top of the cover, while the column
 * gives it no room. It is drawn before the carousel, so behind the cover. The widest rings reach
 * past its sides, so its parents must not clip it.
 *
 * <p>The view redraws itself only while the cover is on the screen, the glow is turned on and music
 * plays on this device. Paused, it fades out and then costs nothing until sound is written again.
 */
final class GlowView extends View {
    /** Rings alive at once; a new beat replaces the oldest. */
    private static final int WAVES = 5;
    /** Seconds a ring takes to spread out and fade. */
    private static final float LIFE = 1.15f;
    /** How far a ring gets from the cover's edge, as a share of the cover's side. */
    private static final float REACH = 0.5f;
    /** A beat: the pulse rose this much since the last frame and is at least this high. */
    private static final float ONSET_RISE = 0.05f;
    private static final float ONSET_LEVEL = 0.18f;
    /** Beats closer than this make one ring, in seconds. */
    private static final float ONSET_GAP = 0.24f;
    /** The glow fades in and out with this time constant, in seconds. */
    private static final float FADE = 0.18f;
    /** At most about 60 redraws a second, also on a 120 Hz screen. */
    private static final long FRAME_NANOS = 14_000_000L;
    private static final long CHECK_NANOS = 500_000_000L;
    private static final long HIDDEN_CHECK_MS = 500;
    private static final float COVER_CORNER_DP = 6f;
    private static final int NO_COVER_COLOR = 0xFFE6EAF2;
    /** The light across a band, from one side to the other: soft, brightest in the middle. */
    private static final float[] PROFILE_AT = {0f, 0.25f, 0.5f, 0.75f, 1f};
    private static final float[] PROFILE = {0f, 0.35f, 1f, 0.35f, 0f};
    /** Corners are cached for this many ratios of a band's inner to outer radius. */
    private static final int CORNER_STEPS = 48;

    /**
     * Bands are drawn with gradients, not blurred: the straight sides with one gradient across
     * them and each corner with a radial one, so a frame costs a few dozen plain rectangles.
     */
    private final Paint band = new Paint();
    private final Matrix matrix = new Matrix();
    private LinearGradient edge;
    private final RadialGradient[] corners = new RadialGradient[CORNER_STEPS];
    private final int[] profileColors = new int[PROFILE.length];
    private final float[] cornerStops = new float[PROFILE.length];
    private final int[] location = new int[2];
    private final float density;

    private final float[] ages = new float[WAVES];
    private final float[] strengths = new float[WAVES];
    private int newest = -1;
    private float level;
    private float pulse;
    private float body;
    private float sinceBeat = ONSET_GAP;
    private int color;
    private boolean colorSet;

    private boolean attached;
    private boolean windowVisible;
    /** The switch of the settings page, and the system setting that removes animations. */
    private boolean enabled = true;
    private boolean motion = true;
    private boolean coverVisible = true;
    private boolean ticking;
    private long sampledNanos;
    private long checkedNanos;

    private final Runnable tick = this::tick;
    private final Runnable start = this::start;

    GlowView(Context context) {
        super(context);
        density = context.getResources().getDisplayMetrics().density;
        band.setStyle(Paint.Style.FILL);
        band.setDither(true);
        // Light adds to what is under it: the glow reads as light on any background, also on the
        // player's own background in the cover's colour.
        band.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SCREEN));
        java.util.Arrays.fill(ages, LIFE);
        setWillNotDraw(false);
        setClickable(false);
        setFocusable(false);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    /** As large as Compose allows: the room around the cover that the patch reserved for the rings. */
    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        setMeasuredDimension(size(widthSpec), size(heightSpec));
    }

    private static int size(int spec) {
        return MeasureSpec.getMode(spec) == MeasureSpec.UNSPECIFIED ? 0 : MeasureSpec.getSize(spec);
    }

    /** The top of the cover in the view: the view is centred on it (see {@link CoverGlow#span}). */
    private float coverTop() {
        return CoverGlow.span(CoverGlow.coverSide()) * density / 2f;
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        attached = true;
        windowVisible = getWindowVisibility() == VISIBLE;
        // The widest rings reach past the view's sides.
        ViewParent parent = getParent();
        for (int depth = 0; depth < 2 && parent instanceof ViewGroup; depth++) {
            ((ViewGroup) parent).setClipChildren(false);
            ((ViewGroup) parent).setClipToPadding(false);
            parent = parent.getParent();
        }
        start();
    }

    @Override
    protected void onDetachedFromWindow() {
        attached = false;
        stop();
        super.onDetachedFromWindow();
    }

    @Override
    protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        windowVisible = visibility == VISIBLE;
        if (windowVisible) start(); else stop();
    }

    @Override
    public void onWindowFocusChanged(boolean hasWindowFocus) {
        super.onWindowFocusChanged(hasWindowFocus);
        // Back from the settings page, where the switch may have changed.
        if (hasWindowFocus) start();
    }

    /** Another cover: a new colour or size. */
    void coverChanged() {
        colorSet = false;
        requestLayout();
        invalidate();
    }

    /** Called from the playback thread when sound is written while the view sleeps. */
    void wake() {
        post(start);
    }

    private boolean onScreen() {
        return attached && windowVisible && isShown();
    }

    private void start() {
        if (!onScreen()) return;
        readSettings();
        boolean on = enabled && motion;
        CoverGlow.listen(this, on && coverVisible);
        if (!ticking && on) {
            ticking = true;
            checkedNanos = 0;
            sampledNanos = 0;
            postOnAnimation(tick);
        }
        if (!on) clear();
    }

    private void stop() {
        ticking = false;
        removeCallbacks(tick);
        removeCallbacks(start);
        CoverGlow.listen(this, false);
    }

    private void readSettings() {
        enabled = CoverGlow.enabled(getContext());
        try {
            motion = Settings.Global.getFloat(getContext().getContentResolver(),
                    Settings.Global.ANIMATOR_DURATION_SCALE, 1f) != 0f;
        } catch (Throwable throwable) {
            motion = true;
        }
    }

    /**
     * Whether some of the cover is on the screen. A collapsed player can keep its layout and
     * only move it away.
     */
    private boolean coverOnScreen() {
        float side = CoverGlow.coverSide() * density;
        if (side <= 0) return false;
        getLocationOnScreen(location);
        float top = location[1] + coverTop();
        View root = getRootView();
        int height = root != null && root.getHeight() > 0 ? root.getHeight() : getResources().getDisplayMetrics().heightPixels;
        return top < height && top + side > 0;
    }

    private void clear() {
        java.util.Arrays.fill(ages, LIFE);
        newest = -1;
        level = 0;
        pulse = 0;
        invalidate();
    }

    /** Once per screen frame while animating: follow the music, move the rings and redraw. */
    private void tick() {
        if (!ticking) return;
        if (!onScreen()) {
            stop();
            return;
        }
        long now = System.nanoTime();
        if (now - checkedNanos > CHECK_NANOS) {
            checkedNanos = now;
            readSettings();
            if (!enabled || !motion) {
                stop();
                clear();
                return;
            }
            boolean visible = coverOnScreen();
            if (visible != coverVisible) {
                coverVisible = visible;
                CoverGlow.listen(this, visible);
            }
            if (!visible) {
                // Moved off the screen: nothing to draw, look again later.
                if (level > 0 || newest >= 0) clear();
                sampledNanos = 0;
                postDelayed(tick, HIDDEN_CHECK_MS);
                return;
            }
        }
        if (now - sampledNanos < FRAME_NANOS) {
            postOnAnimation(tick);
            return;
        }
        float step = sampledNanos == 0 ? 0f : Math.min(0.1f, (now - sampledNanos) / 1e9f);
        sampledNanos = now;

        boolean playing = CoverGlow.follow(now);
        level += ((playing ? 1f : 0f) - level) * (1f - (float) Math.exp(-step / FADE));
        float next = playing ? CoverGlow.pulse(0) : 0f;
        if (playing) body = CoverGlow.body();

        boolean alive = false;
        for (int wave = 0; wave < WAVES; wave++) {
            if (ages[wave] < LIFE) {
                ages[wave] += step;
                if (ages[wave] < LIFE) alive = true;
            }
        }
        sinceBeat += step;
        if (playing && next - pulse > ONSET_RISE && next >= ONSET_LEVEL && sinceBeat >= ONSET_GAP) {
            // A new ring, in the place of the oldest one.
            int oldest = 0;
            for (int wave = 1; wave < WAVES; wave++) {
                if (ages[wave] > ages[oldest]) oldest = wave;
            }
            ages[oldest] = 0f;
            strengths[oldest] = next;
            newest = oldest;
            sinceBeat = 0f;
            alive = true;
        } else if (newest >= 0 && ages[newest] < 0.1f && next > strengths[newest]) {
            // The beat is still rising: the ring it made gets as strong as it.
            strengths[newest] = next;
        }
        pulse = next;

        boolean shown = level > 0.004f;
        if (shown || alive) invalidate();
        if (playing || shown || alive) {
            postOnAnimation(tick);
        } else {
            // Nothing to draw until sound is written again.
            ticking = false;
            invalidate();
            CoverGlow.sleep(this);
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (!enabled || !motion || level <= 0.004f) return;
        float side = CoverGlow.coverSide() * density;
        if (side <= 0) return;
        float left = (getWidth() - side) / 2f;
        float corner = COVER_CORNER_DP * density;
        canvas.save();
        canvas.translate(0, coverTop());

        if (!colorSet) {
            setColor(glowColor(CoverGlow.coverColor()));
            colorSet = true;
        }
        float right = left + side;

        // A faint light around the cover that follows the loudness; its inner half is under the cover.
        float halo = side * (0.07f + 0.05f * pulse);
        drawBand(canvas, left, 0, right, side, corner, halo, level * (0.12f + 0.18f * body + 0.5f * pulse), true);

        // The rings of the last beats.
        for (int wave = 0; wave < WAVES; wave++) {
            float age = ages[wave];
            if (age >= LIFE) continue;
            float progress = age / LIFE;
            float rest = 1f - progress;
            float spread = 1f - rest * rest * rest;
            float distance = side * (0.03f + REACH * spread);
            float half = side * (0.04f + 0.06f * progress);
            float strength = Math.min(1f, 0.5f + strengths[wave]);
            drawBand(canvas, left - distance, -distance, right + distance, side + distance, corner + distance, half,
                    level * strength * (float) Math.pow(rest, 1.1) * 0.9f, false);
        }
        canvas.restore();
    }

    private void setColor(int value) {
        color = value;
        for (int i = 0; i < PROFILE.length; i++) {
            profileColors[i] = (Math.round(255 * PROFILE[i]) << 24) | (value & 0xFFFFFF);
        }
        edge = new LinearGradient(0, 0, 0, 1, profileColors, PROFILE_AT, Shader.TileMode.CLAMP);
        java.util.Arrays.fill(corners, null);
    }

    /**
     * A band of light {@code 2 * half} wide along the rounded rectangle ({@code left} .. {@code bottom},
     * corner {@code radius}), drawn as four sides and four corners that meet without overlapping.
     * With {@code outside} only the outer half of the sides is drawn: the inner half is under the cover.
     */
    private void drawBand(Canvas canvas, float left, float top, float right, float bottom, float radius,
                          float half, float strength, boolean outside) {
        float inner = outside ? 0 : half;
        int alpha = alpha(strength);
        if (alpha == 0 || half <= 0) return;
        band.setAlpha(alpha);
        radius = Math.min(radius, Math.min(right - left, bottom - top) / 2f);
        float innerLeft = left + radius;
        float innerRight = right - radius;
        float innerTop = top + radius;
        float innerBottom = bottom - radius;

        band.setShader(edge);
        // Top and bottom: the gradient runs down across the band.
        matrix.setScale(1, 2 * half);
        matrix.postTranslate(0, top - half);
        edge.setLocalMatrix(matrix);
        canvas.drawRect(innerLeft, top - half, innerRight, top + inner, band);
        matrix.setScale(1, 2 * half);
        matrix.postTranslate(0, bottom - half);
        edge.setLocalMatrix(matrix);
        canvas.drawRect(innerLeft, bottom - inner, innerRight, bottom + half, band);
        // Left and right: the same gradient turned to run across.
        matrix.setScale(1, 2 * half);
        matrix.postRotate(-90);
        matrix.postTranslate(left - half, 0);
        edge.setLocalMatrix(matrix);
        canvas.drawRect(left - half, innerTop, left + inner, innerBottom, band);
        matrix.setScale(1, 2 * half);
        matrix.postRotate(-90);
        matrix.postTranslate(right - half, 0);
        edge.setLocalMatrix(matrix);
        canvas.drawRect(right - inner, innerTop, right + half, innerBottom, band);

        // Corners: the light at the corner's radius from its centre.
        float outer = radius + half;
        RadialGradient corner = corner(radius / outer);
        band.setShader(corner);
        drawCorner(canvas, corner, innerLeft, innerTop, outer, -1, -1);
        drawCorner(canvas, corner, innerRight, innerTop, outer, 1, -1);
        drawCorner(canvas, corner, innerLeft, innerBottom, outer, -1, 1);
        drawCorner(canvas, corner, innerRight, innerBottom, outer, 1, 1);
        band.setShader(null);
    }

    private void drawCorner(Canvas canvas, RadialGradient corner, float x, float y, float outer, int dx, int dy) {
        matrix.setScale(outer, outer);
        matrix.postTranslate(x, y);
        corner.setLocalMatrix(matrix);
        canvas.drawRect(Math.min(x, x + dx * outer), Math.min(y, y + dy * outer),
                Math.max(x, x + dx * outer), Math.max(y, y + dy * outer), band);
    }

    /**
     * A unit radial gradient with the middle of the band at {@code middle} and its outer edge at 1.
     * A band wider than its corner covers the corner's centre: the gradient then starts inside the band.
     */
    private RadialGradient corner(float middle) {
        int step = Math.min(CORNER_STEPS - 1, Math.round(middle * (CORNER_STEPS - 1)));
        RadialGradient gradient = corners[step];
        if (gradient != null) return gradient;
        float at = step / (float) (CORNER_STEPS - 1);
        float width = 2f * (1f - at);
        float start = at - width / 2f;
        int count = 0;
        float[] stops = new float[PROFILE_AT.length + 1];
        int[] colors = new int[PROFILE_AT.length + 1];
        if (start < 0) {
            // The centre lies inside the band: begin with the light the band has there.
            stops[count] = 0f;
            colors[count++] = profileColor(-start / width);
        }
        for (int i = 0; i < PROFILE_AT.length; i++) {
            float stop = start + width * PROFILE_AT[i];
            if (stop <= 0f && start < 0) continue;
            stops[count] = Math.min(1f, stop);
            colors[count++] = profileColors[i];
        }
        gradient = new RadialGradient(0, 0, 1, java.util.Arrays.copyOf(colors, count),
                java.util.Arrays.copyOf(stops, count), Shader.TileMode.CLAMP);
        corners[step] = gradient;
        return gradient;
    }

    /** The band's colour at {@code t} across it, 0 .. 1. */
    private int profileColor(float t) {
        for (int i = 1; i < PROFILE_AT.length; i++) {
            if (t <= PROFILE_AT[i]) {
                float f = (t - PROFILE_AT[i - 1]) / (PROFILE_AT[i] - PROFILE_AT[i - 1]);
                float light = PROFILE[i - 1] + (PROFILE[i] - PROFILE[i - 1]) * f;
                return (Math.round(255 * light) << 24) | (color & 0xFFFFFF);
            }
        }
        return color & 0xFFFFFF;
    }

    private static int alpha(float value) {
        return Math.round(255 * Math.max(0f, Math.min(1f, value)));
    }

    /**
     * The light of the glow: the cover's hue, bright and a little paler than the cover, so that it
     * shows on the player's background, which the app tints with the same colour.
     */
    static int glowColor(int cover) {
        if (cover == 0) return NO_COVER_COLOR;
        float[] hsv = new float[3];
        Color.colorToHSV(cover, hsv);
        hsv[1] = Math.min(hsv[1], 0.75f) * 0.8f;
        hsv[2] = 1f;
        return Color.HSVToColor(hsv);
    }
}
