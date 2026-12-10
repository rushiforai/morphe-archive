package app.template.extension.zalo.navigation;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.LinearInterpolator;
import android.widget.FrameLayout;

/**
 * Dual-layer 120Hz vector Ami Cat animation anchored to {@link ZenFloatingMenu}'s Gear Wheel FAB:
 * - {@code behindView} (elevation 2dp, behind both the Gear Wheel and the bottom Dock) draws the
 *   curved tabby tail, chubby body, sneaky head, rising paws, and the falling cat dropping behind Dock.
 * - {@code frontView} (elevation 15dp, in front of the Gear Wheel) draws the paws once they hook onto
 *   the front rim plus panicked sweat drops.
 *
 * <p>All {@link Paint}, {@link Path}, and {@link RectF} objects are pre-allocated for zero-GC 120Hz drawing.
 */
final class ZenWheelCatOverlay {
    static final int MODE_FULL = 0;       // Sequential left/right paw -> peek -> sneaky glance -> spin slip -> fall behind Dock
    static final int MODE_UPDATE_HOP = 1; // Fast grab -> quick hop off into the Dock when update red gear triggers

    private final ViewGroup frame;
    private final BehindView behindView;
    private final FrontView frontView;

    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final Path clipPath = new Path();
    private final RectF oval = new RectF();

    private ValueAnimator animator;
    private int activeMode = MODE_FULL;
    private float elapsedSec;
    private float totalSec;
    private boolean running;

    private float wheelCx;
    private float wheelCy;
    private float wheelR;
    private boolean anchorValid;

    private WheelSpinListener wheelSpinListener;

    interface WheelSpinListener {
        void onWheelRotation(float degrees);
    }

    ZenWheelCatOverlay(ViewGroup frame, float frontElevationPx) {
        this.frame = frame;
        Context ctx = frame.getContext();

        fill.setStyle(Paint.Style.FILL);
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeCap(Paint.Cap.ROUND);
        stroke.setStrokeJoin(Paint.Join.ROUND);

        behindView = new BehindView(ctx);
        // v2.2.0.1 sat the body/tail 2dp above the frame, which works in the single-column phone layout. In the
        // Fold two-pane layout the panes render above that, so the cat was drawn underneath and never visible:
        // keep it just below the paws instead.
        behindView.setElevation(Math.max(dpf(ctx, 2f), frontElevationPx - dpf(ctx, 1f)));
        behindView.setVisibility(View.GONE);
        behindView.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);

        frontView = new FrontView(ctx);
        frontView.setElevation(frontElevationPx);
        frontView.setVisibility(View.GONE);
        frontView.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);

        frame.addView(behindView, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        frame.addView(frontView, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    void setWheelSpinListener(WheelSpinListener listener) {
        this.wheelSpinListener = listener;
    }

    void updateWheelAnchor(float cx, float cy, float radiusPx) {
        this.wheelCx = cx;
        this.wheelCy = cy;
        this.wheelR = radiusPx;
        this.anchorValid = radiusPx > 0f;
        if (running) {
            behindView.invalidate();
            frontView.invalidate();
        }
    }

    boolean isRunning() {
        return running;
    }

    void start(int mode) {
        if (!anchorValid || !ValueAnimator.areAnimatorsEnabled()) return;
        cancel();
        this.activeMode = mode;
        this.totalSec = mode == MODE_UPDATE_HOP ? 1.35f : 6.10f;
        this.elapsedSec = 0f;
        this.running = true;

        behindView.setVisibility(View.VISIBLE);
        frontView.setVisibility(View.VISIBLE);

        animator = ValueAnimator.ofFloat(0f, totalSec);
        animator.setDuration(Math.round(totalSec * 1000f));
        animator.setInterpolator(new LinearInterpolator());
        animator.addUpdateListener(va -> {
            elapsedSec = (float) va.getAnimatedValue();
            if (wheelSpinListener != null) {
                wheelSpinListener.onWheelRotation(computeWheelAngleDeg(elapsedSec));
            }
            behindView.invalidate();
            frontView.invalidate();
        });
        animator.addListener(new AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(Animator animation) {
                finish();
            }

            @Override public void onAnimationCancel(Animator animation) {
                finish();
            }
        });
        animator.start();
    }

    void cancel() {
        if (animator != null) {
            animator.cancel();
            animator = null;
        }
        finish();
    }

    private void finish() {
        running = false;
        behindView.setVisibility(View.GONE);
        frontView.setVisibility(View.GONE);
        if (wheelSpinListener != null) {
            wheelSpinListener.onWheelRotation(0f);
        }
    }

    private float computeWheelAngleDeg(float t) {
        if (activeMode == MODE_UPDATE_HOP) {
            if (t >= 0.45f && t < 0.90f) {
                float p = (t - 0.45f) / 0.45f;
                return 28f * (float) Math.sin(p * Math.PI);
            }
            return 0f;
        }
        if (t < 3.55f) return 0f;
        if (t < 4.75f) {
            float p = clamp((t - 3.55f) / 1.20f, 0f, 1f);
            return easeInOutCubic(p) * 144f;
        }
        if (t < 5.60f) {
            float p = clamp((t - 4.75f) / 0.85f, 0f, 1f);
            float bp = clamp(p / 0.45f, 0f, 1f);
            return lerp(144f, 118f, easeOutCubic(bp));
        }
        float p = easeOutCubic(clamp((t - 5.60f) / 0.50f, 0f, 1f));
        return lerp(118f, 0f, p);
    }

    // -------------------------------------------------------------------------
    // Dual-layer Canvas Views
    // -------------------------------------------------------------------------

    private final class BehindView extends View {
        BehindView(Context context) { super(context); }

        @Override protected void onDraw(Canvas canvas) {
            if (!running || !anchorValid) return;
            drawCatLayers(canvas, true);
        }
    }

    private final class FrontView extends View {
        FrontView(Context context) { super(context); }

        @Override protected void onDraw(Canvas canvas) {
            if (!running || !anchorValid) return;
            drawCatLayers(canvas, false);
        }
    }

    private void drawCatLayers(Canvas canvas, boolean behindPass) {
        float t = elapsedSec;
        float s = wheelR / 48f; // Normalize 48px reference geometry to actual FAB radius

        float orbitAngle = (float) (-Math.PI * 0.5);
        float pawAnchorRadius = wheelR;
        float headOrbitRadius = wheelR - 36f * s;
        float bodyTiltRad = 0f;
        float headYaw = 0f;
        float eyeLookX = 0f;
        float panic = 0f;
        boolean detached = false;
        boolean showSweat = false;
        boolean showHead = false;
        boolean hideBodyBelowWheel = true;
        float leftPawProgress = 0f;
        float rightPawProgress = 0f;
        float hopOffsetY = 0f;
        float hopOffsetX = 0f;

        if (activeMode == MODE_UPDATE_HOP) {
            if (t < 0.25f) {
                float p = easeOutCubic(clamp(t / 0.25f, 0f, 1f));
                leftPawProgress = clamp(p * 1.4f, 0f, 1f);
                rightPawProgress = clamp(p * 1.4f - 0.2f, 0f, 1f);
                showHead = p > 0.35f;
                headOrbitRadius = lerp(wheelR - 30f * s, wheelR + 12f * s, p);
            } else if (t < 0.55f) {
                leftPawProgress = 1f;
                rightPawProgress = 1f;
                showHead = true;
                headOrbitRadius = wheelR + 12f * s;
                eyeLookX = -0.8f * (float) Math.sin(((t - 0.25f) / 0.30f) * Math.PI);
            } else {
                // Quick playful jump arc straight down behind the Dock!
                float p = clamp((t - 0.55f) / 0.80f, 0f, 1f);
                leftPawProgress = 1f;
                rightPawProgress = 1f;
                showHead = true;
                hideBodyBelowWheel = false;
                detached = true;
                headOrbitRadius = wheelR + 12f * s;
                hopOffsetX = p * 18f * s;
                hopOffsetY = (-46f * (float) Math.sin(clamp(p / 0.42f, 0f, 1f) * Math.PI)
                    + easeInQuad(p) * 320f) * s;
                bodyTiltRad = p * 0.45f;
            }
        } else {
            if (t < 0.55f) {
                leftPawProgress = clamp(t / 0.50f, 0f, 1f);
            } else if (t < 1.10f) {
                leftPawProgress = 1f;
                rightPawProgress = clamp((t - 0.55f) / 0.50f, 0f, 1f);
            } else if (t < 2.00f) {
                leftPawProgress = 1f;
                rightPawProgress = 1f;
                showHead = true;
                float p = easeOutCubic(clamp((t - 1.10f) / 0.90f, 0f, 1f));
                headOrbitRadius = lerp(wheelR - 34f * s, wheelR + 14f * s, p);
            } else if (t < 3.55f) {
                leftPawProgress = 1f;
                rightPawProgress = 1f;
                showHead = true;
                headOrbitRadius = wheelR + 14f * s;
                float p = (t - 2.00f) / 1.55f;
                float look;
                if (p < 0.35f) look = -(float) Math.sin((p / 0.35f) * Math.PI);
                else if (p < 0.74f) look = (float) Math.sin(((p - 0.35f) / 0.39f) * Math.PI);
                else if (p < 0.95f) look = -0.6f * (float) Math.sin(((p - 0.74f) / 0.21f) * Math.PI);
                else look = 0f;
                headYaw = look * 1.0f;
                eyeLookX = look * 1.25f;
            } else if (t < 4.75f) {
                leftPawProgress = 1f;
                rightPawProgress = 1f;
                showHead = true;
                hideBodyBelowWheel = false;
                headOrbitRadius = wheelR + 14f * s;
                float p = clamp((t - 3.55f) / 1.20f, 0f, 1f);
                float spin = easeInOutCubic(p);
                float scrambleFight = (float) Math.sin(p * Math.PI * 6.0) * 0.06f;
                orbitAngle = (float) (-Math.PI * 0.5) + spin * (float) (Math.PI * 0.64) + scrambleFight;
                bodyTiltRad = (orbitAngle + (float) (Math.PI * 0.5)) * 0.84f;
                panic = clamp((p - 0.05f) * 2.2f, 0f, 1f);
                showSweat = p > 0.18f;
            } else if (t < 5.60f) {
                leftPawProgress = 1f;
                rightPawProgress = 1f;
                showHead = true;
                hideBodyBelowWheel = false;
                detached = true;
                panic = 1f;
                headOrbitRadius = wheelR + 14f * s;
                float p = clamp((t - 4.75f) / 0.85f, 0f, 1f);
                float startAngle = (float) (-Math.PI * 0.5 + Math.PI * 0.64);
                orbitAngle = startAngle;
                bodyTiltRad = lerp(startAngle + (float) (Math.PI * 0.5),
                    startAngle + (float) (Math.PI * 0.5) + 0.55f, p);
                hopOffsetX = p * 20f * s;
                hopOffsetY = easeInQuad(p) * 320f * s;
            } else {
                showHead = false;
            }
        }

        float scramblePhase = t * 8.0f;
        float catX = wheelCx + (float) Math.cos(orbitAngle) * headOrbitRadius + hopOffsetX;
        float catY = wheelCy + (float) Math.sin(orbitAngle) * headOrbitRadius + hopOffsetY;
        float pawX = detached ? catX : wheelCx + (float) Math.cos(orbitAngle) * pawAnchorRadius;
        float pawY = detached ? (catY + 12f * s) : wheelCy + (float) Math.sin(orbitAngle) * pawAnchorRadius;
        float bodyDeg = (float) Math.toDegrees(bodyTiltRad);

        if (behindPass) {
            if (!showHead && leftPawProgress <= 0f && rightPawProgress <= 0f) return;
            canvas.save();
            if (hideBodyBelowWheel) {
                canvas.clipRect(0f, 0f, frame.getWidth(), wheelCy + 4f * s);
            }
            if (showHead) {
                drawAmiCatBodyAndHead(canvas, catX, catY, s, bodyDeg, headYaw, eyeLookX, panic, scramblePhase, detached);
            }
            if (detached) {
                // Falling behind the Dock -> draw both paws on behindPass so the Dock occludes the entire cat!
                drawSinglePaw(canvas, -1, pawX, pawY, s, bodyDeg, leftPawProgress, panic, scramblePhase, true);
                drawSinglePaw(canvas, 1, pawX, pawY, s, bodyDeg, rightPawProgress, panic, scramblePhase, true);
            } else {
                if (leftPawProgress > 0f && leftPawProgress < 0.72f) {
                    drawSinglePaw(canvas, -1, pawX, pawY, s, bodyDeg, leftPawProgress, panic, scramblePhase, false);
                }
                if (rightPawProgress > 0f && rightPawProgress < 0.72f) {
                    drawSinglePaw(canvas, 1, pawX, pawY, s, bodyDeg, rightPawProgress, panic, scramblePhase, false);
                }
            }
            canvas.restore();
        } else {
            if (!detached) {
                if (leftPawProgress >= 0.72f) {
                    drawSinglePaw(canvas, -1, pawX, pawY, s, bodyDeg, leftPawProgress, panic, scramblePhase, false);
                }
                if (rightPawProgress >= 0.72f) {
                    drawSinglePaw(canvas, 1, pawX, pawY, s, bodyDeg, rightPawProgress, panic, scramblePhase, false);
                }
            }
            if (showSweat && showHead) {
                canvas.save();
                canvas.translate(catX + 32f * s, catY - 30f * s);
                fill.setColor(0xFF6EC4FF);
                path.reset();
                path.moveTo(0f, -9f * s);
                path.quadTo(6.5f * s, 2f * s, 0f, 7f * s);
                path.quadTo(-6.5f * s, 2f * s, 0f, -9f * s);
                path.close();
                canvas.drawPath(path, fill);
                canvas.restore();
            }
        }
    }

    private void drawAmiCatBodyAndHead(Canvas canvas, float x, float y, float s, float bodyDeg,
            float headYaw, float eyeLookX, float panic, float scramblePhase, boolean detached) {
        final int white = 0xFFFFFFFF;
        final int whiteShade = 0xFFEDEAE6;
        final int hoodGrey = 0xFFA3988C;
        final int stripeDark = 0xFF3E2D24;
        final int outline = 0xFF2A221E;

        canvas.save();
        canvas.translate(x, y);
        canvas.rotate(bodyDeg);

        // Fluffy curved tabby tail with white tip
        canvas.save();
        float tailWag = panic > 0.2f
            ? (float) Math.sin(scramblePhase * 2.4) * 24f
            : (float) Math.sin(scramblePhase * 0.45) * 10f;
        canvas.translate(22f * s, 18f * s);
        canvas.rotate(tailWag);
        path.reset();
        path.moveTo(0f, 0f);
        path.cubicTo(22f * s, 4f * s, 34f * s, -14f * s, 24f * s, -30f * s);
        stroke.setColor(outline);
        stroke.setStrokeWidth(14f * s);
        canvas.drawPath(path, stroke);
        stroke.setColor(hoodGrey);
        stroke.setStrokeWidth(9.5f * s);
        canvas.drawPath(path, stroke);

        stroke.setColor(stripeDark);
        stroke.setStrokeWidth(3.2f * s);
        canvas.drawLine(14f * s, -4f * s, 19f * s, -9f * s, stroke);
        canvas.drawLine(22f * s, -16f * s, 25f * s, -21f * s, stroke);

        fill.setColor(white);
        canvas.drawCircle(24f * s, -30f * s, 4.8f * s, fill);
        canvas.restore();

        // Chubby round belly
        oval.set(-29f * s, -10f * s, 29f * s, 46f * s);
        fill.setColor(white);
        canvas.drawOval(oval, fill);

        canvas.save();
        clipPath.reset();
        clipPath.addOval(oval, Path.Direction.CW);
        canvas.clipPath(clipPath);
        oval.set(14f * s, -8f * s, 38f * s, 40f * s);
        fill.setColor(hoodGrey);
        canvas.drawOval(oval, fill);
        canvas.restore();

        oval.set(-29f * s, -10f * s, 29f * s, 46f * s);
        stroke.setColor(outline);
        stroke.setStrokeWidth(2.8f * s);
        canvas.drawOval(oval, stroke);

        if (panic > 0.12f || detached) {
            float kick = (float) Math.sin(scramblePhase * 2.8) * (detached ? 13f : 8f);
            for (int side = -1; side <= 1; side += 2) {
                canvas.save();
                canvas.translate(side * 14f * s, 42f * s);
                canvas.rotate((float) Math.toDegrees(side * 0.2f + side * kick * 0.04f));
                oval.set(-7f * s, -4f * s, 7f * s, 14f * s);
                fill.setColor(white);
                canvas.drawOval(oval, fill);
                stroke.setColor(outline);
                stroke.setStrokeWidth(2.4f * s);
                canvas.drawOval(oval, stroke);
                canvas.restore();
            }
        }

        // Big chubby head
        canvas.save();
        canvas.translate(0f, -10f * s);
        canvas.rotate((float) Math.toDegrees(headYaw * 0.14f));

        float earDroop = panic * 0.30f;
        for (int side = -1; side <= 1; side += 2) {
            canvas.save();
            canvas.translate(side * 20f * s, -21f * s);
            canvas.rotate((float) Math.toDegrees(side * (0.24f + earDroop)));
            path.reset();
            path.moveTo(-11f * s, 8f * s);
            path.lineTo(0f, -14f * s);
            path.lineTo(11f * s, 8f * s);
            path.close();
            fill.setColor(side == 1 ? whiteShade : hoodGrey);
            canvas.drawPath(path, fill);
            stroke.setColor(outline);
            stroke.setStrokeWidth(2.8f * s);
            canvas.drawPath(path, stroke);
            canvas.restore();
        }

        oval.set(-34f * s, -27f * s, 34f * s, 27f * s);
        fill.setColor(white);
        canvas.drawOval(oval, fill);

        // Grey-brown hood + 3 forehead tabby stripes clipped inside head
        canvas.save();
        clipPath.reset();
        clipPath.addOval(oval, Path.Direction.CW);
        canvas.clipPath(clipPath);

        path.reset();
        path.moveTo(-40f * s, -2f * s);
        path.quadTo(-18f * s, 4f * s, 0f, -4f * s);
        path.quadTo(18f * s, -10f * s, 40f * s, -1f * s);
        path.lineTo(40f * s, -35f * s);
        path.lineTo(-40f * s, -35f * s);
        path.close();
        fill.setColor(hoodGrey);
        canvas.drawPath(path, fill);

        fill.setColor(stripeDark);
        float[] sx = { -13f, -3f, 7f };
        float[] sw = { 5.5f, 6.2f, 5.0f };
        float[] sh = { 17f, 20f, 16f };
        float[] sr = { 8f, 4.6f, 1.2f };
        for (int i = 0; i < 3; i++) {
            canvas.save();
            canvas.translate(sx[i] * s, -26f * s);
            canvas.rotate(sr[i]);
            path.reset();
            path.moveTo(-sw[i] * 0.55f * s, 0f);
            path.lineTo(sw[i] * 0.55f * s, 0f);
            path.lineTo(sw[i] * 0.18f * s, sh[i] * s);
            path.lineTo(-sw[i] * 0.18f * s, sh[i] * s);
            path.close();
            canvas.drawPath(path, fill);
            canvas.restore();
        }
        canvas.restore();

        oval.set(-34f * s, -27f * s, 34f * s, 27f * s);
        stroke.setColor(outline);
        stroke.setStrokeWidth(2.8f * s);
        canvas.drawOval(oval, stroke);

        // Eyes & sneaky slanted brows vs panic
        float lookShift = eyeLookX * 4.2f * s;
        for (int side = -1; side <= 1; side += 2) {
            float ex = side * 12.5f * s + lookShift * 0.35f;
            float ey = -4.5f * s;
            canvas.save();
            canvas.translate(ex, ey);
            canvas.rotate(side * -8.6f);
            float rx = (panic > 0.3f ? 8.2f : 7.4f) * s;
            float ry = (panic > 0.3f ? 7.6f : 6.2f) * s;
            oval.set(-rx, -ry, rx, ry);
            fill.setColor(white);
            canvas.drawOval(oval, fill);
            stroke.setColor(outline);
            stroke.setStrokeWidth(2.4f * s);
            canvas.drawOval(oval, stroke);

            float pupilR = (panic > 0.3f ? 2.5f : 3.1f) * s;
            float jitter = panic > 0.3f ? (float) Math.sin(scramblePhase * 3.8) * 1.2f * s : 0f;
            fill.setColor(0xFF181412);
            canvas.drawCircle(lookShift * 0.7f + jitter, panic > 0.3f ? 0f : 0.4f * s, pupilR, fill);
            canvas.restore();

            path.reset();
            if (panic > 0.3f) {
                path.moveTo(ex - side * 5f * s, ey - 10f * s);
                path.lineTo(ex + side * 6f * s, ey - 13f * s);
            } else {
                path.moveTo(ex - side * 6f * s, ey - 7f * s);
                path.quadTo(ex, ey - 11f * s, ex + side * 5f * s, ey - 8f * s);
            }
            stroke.setColor(outline);
            stroke.setStrokeWidth(2.2f * s);
            canvas.drawPath(path, stroke);
        }

        // Smug smirk or panicked 'O'
        float mx = lookShift * 0.25f;
        if (panic > 0.35f) {
            oval.set(mx - 5.2f * s, 5.3f * s, mx + 5.2f * s, 17.7f * s);
            fill.setColor(0xFFF2778D);
            canvas.drawOval(oval, fill);
            stroke.setColor(outline);
            stroke.setStrokeWidth(2.2f * s);
            canvas.drawOval(oval, stroke);
        } else {
            oval.set(mx + 1f * s - 9.5f * s, 7.5f * s - 9.5f * s, mx + 1f * s + 9.5f * s, 7.5f * s + 9.5f * s);
            stroke.setColor(outline);
            stroke.setStrokeWidth(2.4f * s);
            canvas.drawArc(oval, 8f, 144f, false, stroke);

            oval.set(mx + 2f * s - 13f * s, 13.5f * s - 13f * s, mx + 2f * s + 13f * s, 13.5f * s + 13f * s);
            stroke.setColor(0xBF2A221E);
            stroke.setStrokeWidth(1.8f * s);
            canvas.drawArc(oval, 14f, 128f, false, stroke);
        }

        // Two puffy ':3' muzzle cheeks + pink nose
        for (int side = -1; side <= 1; side += 2) {
            float px = mx + side * 4.8f * s;
            oval.set(px - 5.8f * s, 4.2f * s - 4.6f * s, px + 5.8f * s, 4.2f * s + 4.6f * s);
            fill.setColor(white);
            canvas.drawOval(oval, fill);
            stroke.setColor(outline);
            stroke.setStrokeWidth(2.2f * s);
            canvas.drawOval(oval, stroke);
        }

        oval.set(mx - 3.6f * s, -2.0f * s, mx + 3.6f * s, 3.0f * s);
        fill.setColor(0xFFF28B9F);
        canvas.drawOval(oval, fill);
        stroke.setColor(outline);
        stroke.setStrokeWidth(1.8f * s);
        canvas.drawOval(oval, stroke);

        stroke.setColor(outline);
        stroke.setStrokeWidth(1.7f * s);
        for (int side = -1; side <= 1; side += 2) {
            canvas.drawLine(side * 25f * s, 3f * s, side * 36f * s, 1f * s, stroke);
            canvas.drawLine(side * 25f * s, 8f * s, side * 35f * s, 9f * s, stroke);
        }

        canvas.restore();
        canvas.restore();
    }

    private void drawSinglePaw(Canvas canvas, int side, float anchorX, float anchorY, float s,
            float bodyDeg, float riseProgress, float panic, float scramblePhase, boolean detached) {
        if (riseProgress <= 0.01f) return;
        final int white = 0xFFFFFFFF;
        final int outline = 0xFF2A221E;
        final int pinkPad = 0xFFFF9CB0;

        float px, py, rotDeg, scale;
        if (detached) {
            float wave = (float) Math.sin(scramblePhase * 3.2 + (side == 1 ? Math.PI : 0.0)) * 14f;
            px = side * 19f * s;
            py = (8f + wave) * s;
            rotDeg = (float) Math.toDegrees(side * (-0.8f + (float) Math.sin(scramblePhase * 2.5) * 0.4f));
            scale = 1f;
        } else if (riseProgress < 0.72f) {
            float t = easeOutCubic(riseProgress / 0.72f);
            px = side * 22f * s;
            py = lerp(42f, -5f, t) * s;
            rotDeg = (float) Math.toDegrees(side * lerp(-0.25f, 0.05f, t));
            scale = lerp(0.85f, 1.04f, t);
        } else {
            float t = easeOutCubic((riseProgress - 0.72f) / 0.28f);
            float scrambleY = panic > 0.15f
                ? (float) Math.sin(scramblePhase * 3.2 + (side == 1 ? Math.PI : 0.0)) * 8f
                : 0f;
            px = side * 22f * s;
            py = (lerp(-5f, 6f, t) + scrambleY) * s;
            rotDeg = (float) Math.toDegrees(side * 0.15f + (panic > 0.15f ? (float) Math.sin(scramblePhase * 3.2 + side) * 0.25f : 0f));
            scale = lerp(1.04f, 1.0f, t);
        }

        canvas.save();
        canvas.translate(anchorX, anchorY);
        canvas.rotate(bodyDeg);
        canvas.translate(px, py);
        canvas.rotate(rotDeg);
        canvas.scale(scale, scale);

        oval.set(-8.4f * s, -10.2f * s, 8.4f * s, 10.2f * s);
        fill.setColor(white);
        canvas.drawOval(oval, fill);
        stroke.setColor(outline);
        stroke.setStrokeWidth(2.6f * s);
        canvas.drawOval(oval, stroke);

        if (panic > 0.25f || detached) {
            fill.setColor(pinkPad);
            canvas.drawCircle(0f, 2f * s, 2.5f * s, fill);
        }
        canvas.restore();
    }

    private static float clamp(float v, float a, float b) { return Math.max(a, Math.min(b, v)); }
    private static float lerp(float a, float b, float t) { return a + (b - a) * t; }
    private static float easeInQuad(float t) { return t * t; }
    private static float easeOutCubic(float t) { float inv = 1f - t; return 1f - inv * inv * inv; }
    private static float easeInOutCubic(float t) {
        return t < 0.5f ? 4f * t * t * t : 1f - (float) Math.pow(-2f * t + 2f, 3) * 0.5f;
    }

    private static float dpf(Context ctx, float dp) {
        return dp * ctx.getResources().getDisplayMetrics().density;
    }
}
