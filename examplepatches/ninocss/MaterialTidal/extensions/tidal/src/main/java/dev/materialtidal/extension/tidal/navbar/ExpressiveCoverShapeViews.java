package dev.materialtidal.extension.tidal.navbar;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.os.SystemClock;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.WeakHashMap;

import dev.materialtidal.extension.tidal.playlist.ExpressiveMediaStyleKit;
import dev.materialtidal.extension.tidal.theme.MaterialYouColorEngine;
import dev.materialtidal.extension.tidal.theme.MaterialYouConfig;

/**
 * Shared Material 3 Expressive cover clipping, shape-morphing, and spin engine for both
 * Android {@code ShapeableImageView} artwork (via {@code ShapeableImageView.onDraw} hook)
 * and Jetpack Compose {@code SquareArtwork} {@code drawWithContent} modifiers.
 */
public final class ExpressiveCoverShapeViews {

    private static final int TAG_SHAPE_STATE = 0x7A4D54C1;

    private static final int MODE_TRACK = 1;
    private static final int MODE_COLLECTION = 2;
    private static final int MODE_EXPLICIT = 3;
    private static final int MODE_STATIC = 4;

    private static final float SPIN_DEG_PER_SEC = 12f;

    private static final WeakHashMap<View, ShapeState> REGISTERED_VIEWS = new WeakHashMap<>();

    private static final ThreadLocal<ComposeScratch> COMPOSE_SCRATCH =
            ThreadLocal.withInitial(ComposeScratch::new);

    private ExpressiveCoverShapeViews() {
    }

    private static final class ComposeScratch {
        final Path path = new Path();
        final ExpressiveCoverShapes.Scratch shapeScratch = new ExpressiveCoverShapes.Scratch();
        final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        ComposeScratch() {
            rimPaint.setStyle(Paint.Style.STROKE);
        }
    }

    private static final class ShapeState {
        int mode;
        WeakReference<View> rowRootRef;
        int idTitle;
        int idArtist;
        float density;

        String explicitSeedKey;
        boolean explicitCurrent;
        boolean explicitPlaying;

        final ExpressiveCoverShapes.Scratch scratch = new ExpressiveCoverShapes.Scratch();
        final Path clipPath = new Path();
        final Paint fallbackFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        int lastWidth = -1;
        int lastHeight = -1;
        int lastRestingShape = -1;
        boolean hasStaticPath;

        float playMorph;
        float rotationDeg;
        int seqIndex;
        float holdSec;
        float morphLinear;
        boolean morphing;
        long lastFrameUptimeMs;
        float lastAppliedRotDeg;
        boolean lastShouldSpin;

        ShapeState(float density) {
            this.density = density;
            this.fallbackFillPaint.setStyle(Paint.Style.FILL);
            this.rimPaint.setStyle(Paint.Style.STROKE);
        }
    }

    /** Attaches expressive shape + active-track spin/morph to a track row's artwork view. */
    public static void attachTrackCover(
            View artView,
            View rowRoot,
            int idTitle,
            int idArtist,
            float density
    ) {
        attachInternal(artView, MODE_TRACK, rowRoot, idTitle, idArtist, null, false, false, density);
    }

    /** Attaches expressive shape + active-source spin/morph to a playlist/mix/album card's artwork view. */
    public static void attachCollectionCover(
            View artView,
            View rowRoot,
            int idTitle,
            float density
    ) {
        attachInternal(artView, MODE_COLLECTION, rowRoot, idTitle, 0, null, false, false, density);
    }

    /** Attaches expressive shape with explicit current/playing flags (e.g. Play Queue items). */
    public static void attachExplicitPlayingCover(
            View artView,
            String seedKey,
            boolean isCurrentItem,
            boolean isPlayingNow,
            float density
    ) {
        attachInternal(artView, MODE_EXPLICIT, null, 0, 0, seedKey, isCurrentItem, isPlayingNow, density);
    }

    /** Attaches expressive shape to a standalone artwork view (e.g. bottom sheet header). */
    public static void attachStaticCover(View artView, String seedKey, float density) {
        attachInternal(artView, MODE_STATIC, null, 0, 0, seedKey, false, false, density);
    }

    private static void attachInternal(
            View artView,
            int mode,
            View rowRoot,
            int idTitle,
            int idArtist,
            String explicitSeedKey,
            boolean explicitCurrent,
            boolean explicitPlaying,
            float density
    ) {
        if (artView == null) {
            return;
        }
        if (ExpressiveMediaStyleKit.isCircularShapeableImage(artView, density)) {
            return;
        }
        if (!MaterialYouConfig.isExpressiveCoverShapesEnabled()) {
            if (artView.getTag(TAG_SHAPE_STATE) != null) {
                artView.setTag(TAG_SHAPE_STATE, null);
                REGISTERED_VIEWS.remove(artView);
                artView.invalidate();
            }
            return;
        }

        Object tag = artView.getTag(TAG_SHAPE_STATE);
        ShapeState state = tag instanceof ShapeState ? (ShapeState) tag : null;
        if (state == null) {
            state = new ShapeState(density);
            artView.setTag(TAG_SHAPE_STATE, state);
            REGISTERED_VIEWS.put(artView, state);
        }
        state.mode = mode;
        state.rowRootRef = rowRoot != null ? new WeakReference<>(rowRoot) : null;
        state.idTitle = idTitle;
        state.idArtist = idArtist;
        state.density = density > 0f ? density : artView.getResources().getDisplayMetrics().density;
        state.explicitSeedKey = explicitSeedKey;
        state.explicitCurrent = explicitCurrent;
        state.explicitPlaying = explicitPlaying;
        state.hasStaticPath = false;

        // Clear any opaque rectangular background so scalloped contours stay clean.
        if (artView.getBackground() != null) {
            artView.setBackground(null);
        }
        // Reset Material's rounded-corner outline clipping so custom scallops are not clipped flat.
        ExpressiveMediaStyleKit.setShapeableImageCornerRadius(artView, 0f);
        artView.invalidate();
    }

    /** Updates explicit playing flags on all currently attached Play Queue covers. */
    public static void updateExplicitPlayingState(View artView, boolean isCurrentItem, boolean isPlayingNow) {
        if (artView == null) {
            return;
        }
        Object tag = artView.getTag(TAG_SHAPE_STATE);
        if (tag instanceof ShapeState) {
            ShapeState state = (ShapeState) tag;
            if (state.mode == MODE_EXPLICIT) {
                state.explicitCurrent = isCurrentItem;
                state.explicitPlaying = isPlayingNow;
                artView.invalidate();
            }
        }
    }

    /** Invalidates all attached expressive artwork views when global playback state changes. */
    public static void onPlaybackStateChanged() {
        for (View view : REGISTERED_VIEWS.keySet()) {
            if (view != null && view.isAttachedToWindow()) {
                view.invalidate();
            }
        }
    }

    /**
     * Invoked at the start of {@code ShapeableImageView.onDraw(Canvas)}.
     *
     * @return {@code true} if expressive clipping was set up on {@code canvas} and
     *         {@link #endShapeClip(View, Canvas)} must be called after {@code super.onDraw(canvas)}.
     */
    public static boolean beginShapeClip(View view, Canvas canvas) {
        if (view == null || canvas == null) {
            return false;
        }
        Object tag = view.getTag(TAG_SHAPE_STATE);
        if (!(tag instanceof ShapeState) || !MaterialYouConfig.isExpressiveCoverShapesEnabled()) {
            return false;
        }
        ShapeState state = (ShapeState) tag;

        int padL = view.getPaddingLeft();
        int padT = view.getPaddingTop();
        int w = view.getWidth() - padL - view.getPaddingRight();
        int h = view.getHeight() - padT - view.getPaddingBottom();
        if (!ExpressiveCoverShapes.isApproximatelySquare(w, h)) {
            return false;
        }

        Evaluation eval = evaluateViewState(state);
        boolean shouldSpin = eval.shouldSpin;
        int restingShape = eval.restingShape;

        long nowMs = SystemClock.uptimeMillis();
        float dt = state.lastFrameUptimeMs > 0L
                ? Math.min(0.032f, Math.max(0.004f, (nowMs - state.lastFrameUptimeMs) / 1000f))
                : 0.016f;
        state.lastFrameUptimeMs = nowMs;

        if (shouldSpin && !state.lastShouldSpin && state.playMorph <= 0.01f) {
            state.seqIndex = findSequenceIndex(restingShape);
            state.holdSec = 0f;
            state.morphLinear = 0f;
            state.morphing = false;
        }
        state.lastShouldSpin = shouldSpin;

        float targetMorph = shouldSpin ? 1f : 0f;
        if (Math.abs(state.playMorph - targetMorph) > 0.001f) {
            float step = 4.2f * dt;
            if (state.playMorph < targetMorph) {
                state.playMorph = Math.min(1f, state.playMorph + step);
            } else {
                state.playMorph = Math.max(0f, state.playMorph - step);
            }
        } else {
            state.playMorph = targetMorph;
        }

        if (shouldSpin || state.playMorph > 0.01f) {
            state.rotationDeg = (state.rotationDeg + SPIN_DEG_PER_SEC * dt) % 360f;
            if (state.morphing) {
                state.morphLinear += dt / ExpressiveCoverShapes.MORPH_DURATION_SEC;
                if (state.morphLinear >= 1f) {
                    state.morphLinear = 0f;
                    state.morphing = false;
                    state.holdSec = 0f;
                    state.seqIndex = (state.seqIndex + 1) % ExpressiveCoverShapes.STANDBY_SEQUENCE.length;
                }
            } else {
                state.holdSec += dt;
                if (state.holdSec >= ExpressiveCoverShapes.HOLD_DURATION_SEC) {
                    state.holdSec = 0f;
                    state.morphing = true;
                    state.morphLinear = 0f;
                }
            }
            state.hasStaticPath = false;
            if (view.isAttachedToWindow() && view.isShown()) {
                view.postInvalidateOnAnimation();
            }
        } else {
            state.morphing = false;
            state.morphLinear = 0f;
            state.holdSec = 0f;
            state.lastFrameUptimeMs = 0L;
        }

        float cx = padL + w * 0.5f;
        float cy = padT + h * 0.5f;
        float maxRadius = Math.min(w, h) * 0.5f;

        if (!shouldSpin && state.playMorph <= 0.001f) {
            if (!state.hasStaticPath
                    || state.lastWidth != w
                    || state.lastHeight != h
                    || state.lastRestingShape != restingShape) {
                ExpressiveCoverShapes.buildStaticShapePath(
                        state.clipPath, state.scratch, cx, cy, maxRadius, restingShape);
                state.lastWidth = w;
                state.lastHeight = h;
                state.lastRestingShape = restingShape;
                state.hasStaticPath = true;
            }
            state.lastAppliedRotDeg = 0f;
        } else {
            float morphT = state.morphing
                    ? ExpressiveCoverShapes.evaluateMorphCurve(state.morphLinear)
                    : 0f;
            int fromShape = ExpressiveCoverShapes.STANDBY_SEQUENCE[state.seqIndex];
            int toShape = ExpressiveCoverShapes.STANDBY_SEQUENCE[
                    (state.seqIndex + 1) % ExpressiveCoverShapes.STANDBY_SEQUENCE.length];
            ExpressiveCoverShapes.buildRestingToStandbyPath(
                    state.clipPath,
                    state.scratch,
                    cx,
                    cy,
                    maxRadius,
                    restingShape,
                    state.playMorph,
                    fromShape,
                    toShape,
                    morphT);
            state.lastAppliedRotDeg = state.rotationDeg * state.playMorph;
        }

        canvas.save();
        float morphBreath = (state.morphing && state.playMorph > 0.01f)
                ? (0.025f * (float) Math.sin(Math.PI * Math.min(1f, state.morphLinear)) * state.playMorph)
                : 0f;
        if (morphBreath > 0.0005f) {
            float s = 1f + morphBreath;
            canvas.scale(s, s, cx, cy);
        }
        if (Math.abs(state.lastAppliedRotDeg) > 0.02f) {
            canvas.rotate(state.lastAppliedRotDeg, cx, cy);
        }
        canvas.clipPath(state.clipPath);
        if (Math.abs(state.lastAppliedRotDeg) > 0.02f) {
            canvas.rotate(-state.lastAppliedRotDeg, cx, cy);
        }

        if (view instanceof ImageView && ((ImageView) view).getDrawable() == null) {
            state.fallbackFillPaint.setColor(MaterialYouColorEngine.getSurfaceContainerHigh());
            canvas.drawRect(padL, padT, padL + w, padT + h, state.fallbackFillPaint);
        }
        return true;
    }

    /** Invoked immediately after {@code super.onDraw(canvas)} when {@link #beginShapeClip} returned true. */
    public static void endShapeClip(View view, Canvas canvas) {
        if (view == null || canvas == null) {
            return;
        }
        canvas.restore();

        Object tag = view.getTag(TAG_SHAPE_STATE);
        if (!(tag instanceof ShapeState)) {
            return;
        }
        ShapeState state = (ShapeState) tag;
        int padL = view.getPaddingLeft();
        int padT = view.getPaddingTop();
        int w = view.getWidth() - padL - view.getPaddingRight();
        int h = view.getHeight() - padT - view.getPaddingBottom();
        if (w <= 0 || h <= 0) {
            return;
        }
        float cx = padL + w * 0.5f;
        float cy = padT + h * 0.5f;
        drawContourRim(canvas, state.clipPath, state.rimPaint, cx, cy,
                state.lastAppliedRotDeg, state.lastShouldSpin, state.density);
    }

    /**
     * Begins hardware-clipped expressive cover rendering inside a Jetpack Compose
     * {@code ContentDrawScope}.
     */
    public static boolean beginComposeDraw(
            Canvas canvas,
            long packedSize,
            int shapeSeed,
            boolean isPlayingThis
    ) {
        if (canvas == null || !MaterialYouConfig.isExpressiveCoverShapesEnabled()) {
            return false;
        }
        float w = Float.intBitsToFloat((int) (packedSize >>> 32));
        float h = Float.intBitsToFloat((int) (packedSize & 0xFFFFFFFFL));
        if (!ExpressiveCoverShapes.isApproximatelySquare(w, h)) {
            return false;
        }

        ComposeScratch cs = COMPOSE_SCRATCH.get();
        int restingShape = ExpressiveCoverShapes.pickExpressiveShape(shapeSeed);
        float cx = w * 0.5f;
        float cy = h * 0.5f;
        float maxRadius = Math.min(w, h) * 0.5f;

        boolean spin = isPlayingThis && MaterialYouConfig.isExpressiveCoverSpinEnabled();
        float rotDeg = 0f;
        float breathScale = 1f;
        if (spin) {
            double sec = SystemClock.uptimeMillis() / 1000.0;
            rotDeg = (float) ((sec * SPIN_DEG_PER_SEC) % 360.0);
            float cycleSec = ExpressiveCoverShapes.HOLD_DURATION_SEC + ExpressiveCoverShapes.MORPH_DURATION_SEC;
            int seqLen = ExpressiveCoverShapes.STANDBY_SEQUENCE.length;
            double totalCycles = sec / cycleSec;
            int baseIdx = ((int) Math.floor(totalCycles)) % seqLen;
            float inCycle = (float) ((totalCycles - Math.floor(totalCycles)) * cycleSec);
            float morphLinear = inCycle > ExpressiveCoverShapes.HOLD_DURATION_SEC
                    ? (inCycle - ExpressiveCoverShapes.HOLD_DURATION_SEC) / ExpressiveCoverShapes.MORPH_DURATION_SEC
                    : 0f;
            float morphT = ExpressiveCoverShapes.evaluateMorphCurve(morphLinear);
            int fromShape = ExpressiveCoverShapes.STANDBY_SEQUENCE[baseIdx];
            int toShape = ExpressiveCoverShapes.STANDBY_SEQUENCE[(baseIdx + 1) % seqLen];
            ExpressiveCoverShapes.buildMorphedPath(
                    cs.path, cs.shapeScratch, cx, cy, maxRadius, 1f, fromShape, toShape, morphT);
            if (morphLinear > 0f && morphLinear < 1f) {
                breathScale = 1f + 0.022f * (float) Math.sin(Math.PI * morphLinear);
            }
        } else {
            ExpressiveCoverShapes.buildStaticShapePath(
                    cs.path, cs.shapeScratch, cx, cy, maxRadius, restingShape);
        }

        canvas.save();
        if (breathScale > 1.0005f) {
            canvas.scale(breathScale, breathScale, cx, cy);
        }
        if (Math.abs(rotDeg) > 0.02f) {
            canvas.rotate(rotDeg, cx, cy);
        }
        canvas.clipPath(cs.path);
        if (Math.abs(rotDeg) > 0.02f) {
            canvas.rotate(-rotDeg, cx, cy);
        }
        return true;
    }

    /** Completes expressive cover rendering inside Compose {@code ContentDrawScope}. */
    public static void endComposeDraw(
            Canvas canvas,
            long packedSize,
            int shapeSeed,
            boolean isPlayingThis
    ) {
        if (canvas == null) {
            return;
        }
        canvas.restore();

        float w = Float.intBitsToFloat((int) (packedSize >>> 32));
        float h = Float.intBitsToFloat((int) (packedSize & 0xFFFFFFFFL));
        if (w <= 0f || h <= 0f) {
            return;
        }
        ComposeScratch cs = COMPOSE_SCRATCH.get();
        boolean spin = isPlayingThis && MaterialYouConfig.isExpressiveCoverSpinEnabled();
        float rotDeg = spin
                ? (float) (((SystemClock.uptimeMillis() / 1000.0) * SPIN_DEG_PER_SEC) % 360.0)
                : 0f;
        float approxDensity = Math.max(1f, Math.min(4f, Math.min(w, h) / 56f));
        drawContourRim(canvas, cs.path, cs.rimPaint, w * 0.5f, h * 0.5f, rotDeg, spin, approxDensity);
    }

    private static void drawContourRim(
            Canvas canvas,
            Path path,
            Paint rimPaint,
            float cx,
            float cy,
            float rotDeg,
            boolean activePlaying,
            float density
    ) {
        if (!activePlaying) {
            return;
        }
        rimPaint.setStrokeWidth(Math.max(1.5f, 1.4f * density));
        rimPaint.setColor(MaterialYouColorEngine.withAlpha(
                MaterialYouColorEngine.getPrimaryAccent(), 0xB8));
        if (Math.abs(rotDeg) > 0.02f) {
            canvas.save();
            canvas.rotate(rotDeg, cx, cy);
            canvas.drawPath(path, rimPaint);
            canvas.restore();
        } else {
            canvas.drawPath(path, rimPaint);
        }
    }

    private static final class Evaluation {
        int restingShape;
        boolean shouldSpin;
    }

    private static final Evaluation REUSABLE_EVAL = new Evaluation();

    private static Evaluation evaluateViewState(ShapeState state) {
        Evaluation out = REUSABLE_EVAL;
        boolean globalPlaying = ExpressiveCoverPlaybackBus.isPlaying();
        boolean spinAllowed = MaterialYouConfig.isExpressiveCoverSpinEnabled();

        if (state.mode == MODE_EXPLICIT) {
            out.restingShape = ExpressiveCoverShapes.pickExpressiveShape(state.explicitSeedKey);
            out.shouldSpin = spinAllowed && state.explicitCurrent && state.explicitPlaying;
            return out;
        }

        if (state.mode == MODE_STATIC) {
            out.restingShape = ExpressiveCoverShapes.pickExpressiveShape(state.explicitSeedKey);
            out.shouldSpin = spinAllowed && globalPlaying
                    && (ExpressiveCoverPlaybackBus.matchesCurrentTrack(state.explicitSeedKey, null)
                    || ExpressiveCoverPlaybackBus.matchesCurrentSource(state.explicitSeedKey));
            return out;
        }

        View row = state.rowRootRef != null ? state.rowRootRef.get() : null;
        CharSequence titleText = null;
        CharSequence artistText = null;
        boolean titleActive = false;
        if (row != null) {
            View tView = state.idTitle != 0 ? row.findViewById(state.idTitle) : null;
            if (tView instanceof TextView) {
                TextView tv = (TextView) tView;
                titleText = tv.getText();
                titleActive = tv.isActivated() || tv.isSelected();
            }
            if (state.idArtist != 0) {
                View aView = row.findViewById(state.idArtist);
                if (aView instanceof TextView) {
                    artistText = ((TextView) aView).getText();
                }
            }
        }

        String seed = titleText != null && titleText.length() > 0
                ? (artistText != null && artistText.length() > 0
                        ? titleText + "|" + artistText
                        : titleText.toString())
                : state.explicitSeedKey;
        out.restingShape = ExpressiveCoverShapes.pickExpressiveShape(seed);

        if (!spinAllowed || !globalPlaying) {
            out.shouldSpin = false;
        } else if (state.mode == MODE_COLLECTION) {
            out.shouldSpin = ExpressiveCoverPlaybackBus.matchesCurrentSource(titleText)
                    || ExpressiveCoverPlaybackBus.matchesCurrentTrack(titleText, null);
        } else {
            out.shouldSpin = titleActive
                    || ExpressiveCoverPlaybackBus.matchesCurrentTrack(titleText, artistText);
        }
        return out;
    }

    private static int findSequenceIndex(int shape) {
        for (int i = 0; i < ExpressiveCoverShapes.STANDBY_SEQUENCE.length; i++) {
            if (ExpressiveCoverShapes.STANDBY_SEQUENCE[i] == shape) {
                return i;
            }
        }
        return 0;
    }
}
