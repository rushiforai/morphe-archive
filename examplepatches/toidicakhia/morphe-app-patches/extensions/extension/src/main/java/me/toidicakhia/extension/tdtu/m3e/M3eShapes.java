package me.toidicakhia.extension.tdtu.m3e;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.animation.LinearInterpolator;

/**
 * Material 3 Expressive organic shape library: smooth polar-spline Path generator with true
 * morphing between any two shapes, segmented corner-radius helpers, and ExpressiveShapeView
 * supporting icon, label, or clipped portrait rendering.
 */
public final class M3eShapes {

    private static final int SAMPLE_COUNT = 96;
    private static final double TWO_PI = Math.PI * 2.0;
    private static final ThreadLocal<float[]> SCRATCH_X = new ThreadLocal<float[]>() {
        @Override
        protected float[] initialValue() {
            return new float[SAMPLE_COUNT];
        }
    };
    private static final ThreadLocal<float[]> SCRATCH_Y = new ThreadLocal<float[]>() {
        @Override
        protected float[] initialValue() {
            return new float[SAMPLE_COUNT];
        }
    };

    public enum ShapeType {
        COOKIE_4,
        COOKIE_7,
        COOKIE_9,
        CLOVER_4,
        SUNNY,
        VERY_SUNNY,
        ARCH,
        SLANTED,
        SOFT_BURST,
        GEM,
        OVAL,
        PILL,
        SQUIRCLE
    }

    public enum SegPos {
        SINGLE,
        TOP,
        MIDDLE,
        BOTTOM,
        HERO
    }

    private M3eShapes() {
    }

    private static float dpF(Context ctx, float dp) {
        float density = ctx != null && ctx.getResources() != null
                ? ctx.getResources().getDisplayMetrics().density
                : 1f;
        return dp * density;
    }

    // --- Polar shape math & smooth closed Catmull-Rom spline builder ---

    private static float sampleRadius(ShapeType type, double theta, float aspectRatio) {
        if (type == null) {
            return 1f;
        }
        switch (type) {
            case COOKIE_4:
                return (float) (0.85 + 0.15 * Math.cos(4.0 * theta));
            case COOKIE_7:
                return (float) (0.88 + 0.12 * Math.cos(7.0 * theta));
            case COOKIE_9:
                return (float) (0.91 + 0.09 * Math.cos(9.0 * theta));
            case CLOVER_4: {
                double c4 = Math.cos(4.0 * theta);
                double c8 = Math.cos(8.0 * theta);
                return (float) (0.76 + 0.22 * c4 - 0.02 * c8);
            }
            case SUNNY:
                return (float) (0.85 + 0.15 * Math.cos(8.0 * theta));
            case VERY_SUNNY:
                return (float) (0.87 + 0.13 * Math.cos(12.0 * theta));
            case SOFT_BURST: {
                double s = 0.5 + 0.5 * Math.cos(10.0 * theta);
                return (float) (0.79 + 0.21 * Math.pow(s, 1.35));
            }
            case GEM: {
                // Soft rounded 6-sided gem silhouette.
                double sector = TWO_PI / 6.0;
                double a = theta + Math.PI / 6.0;
                double local = ((a % sector) + sector) % sector - sector * 0.5;
                double poly = Math.cos(Math.PI / 6.0) / Math.max(0.2, Math.cos(local));
                double smooth = Math.min(1.0, poly);
                // Soften corners with gentle harmonic blend.
                return (float) (0.86 * smooth + 0.14 * (0.92 + 0.08 * Math.cos(6.0 * (theta + Math.PI / 6.0))));
            }
            case SLANTED: {
                // Slightly tilted rounded pill/superellipse.
                double rot = theta - 0.22;
                double c = Math.cos(rot);
                double s = Math.sin(rot);
                double sx = Math.abs(c) / 0.98;
                double sy = Math.abs(s) / 0.80;
                double d = Math.pow(Math.pow(sx, 3.6) + Math.pow(sy, 3.6), 1.0 / 3.6);
                return (float) (d > 0.0001 ? Math.min(1.05, 1.0 / d) : 1.0);
            }
            case ARCH: {
                // Top semicircle + gently rounded flat bottom.
                double c = Math.cos(theta);
                double s = Math.sin(theta);
                if (s <= 0) {
                    // Upper half (Android y-down: negative sin is top).
                    return 0.96f;
                }
                // Lower half: ray distance to rounded square base.
                double rx = Math.abs(c) / 0.96;
                double ry = Math.abs(s) / 0.96;
                double d = Math.pow(Math.pow(rx, 5.2) + Math.pow(ry, 5.2), 1.0 / 5.2);
                return (float) (d > 0.0001 ? 1.0 / d : 0.96);
            }
            case SQUIRCLE: {
                double c = Math.abs(Math.cos(theta));
                double s = Math.abs(Math.sin(theta));
                double d = Math.pow(Math.pow(c, 4.0) + Math.pow(s, 4.0), 0.25);
                return (float) (d > 0.0001 ? 0.96 / d : 0.96);
            }
            case PILL: {
                float a = Math.max(0.25f, Math.min(6f, aspectRatio));
                double c = Math.abs(Math.cos(theta));
                double s = Math.abs(Math.sin(theta));
                // Approximate exact stadium inside normalized box [-1, 1] x [-1, 1].
                if (a >= 1f) {
                    float core = (a - 1f) / a;
                    double dx = c * a;
                    double dy = s;
                    double tLow = 0.0;
                    double tHigh = 2.0;
                    for (int i = 0; i < 8; i++) {
                        double t = 0.5 * (tLow + tHigh);
                        double px = Math.max(0.0, t * dx - core * a);
                        double py = t * dy;
                        if (px * px + py * py <= 1.0) {
                            tLow = t;
                        } else {
                            tHigh = t;
                        }
                    }
                    return (float) Math.min(1.0, tLow);
                } else {
                    float inv = 1f / a;
                    float core = (inv - 1f) / inv;
                    double dx = c;
                    double dy = s * inv;
                    double tLow = 0.0;
                    double tHigh = 2.0;
                    for (int i = 0; i < 8; i++) {
                        double t = 0.5 * (tLow + tHigh);
                        double px = t * dx;
                        double py = Math.max(0.0, t * dy - core * inv);
                        if (px * px + py * py <= 1.0) {
                            tLow = t;
                        } else {
                            tHigh = t;
                        }
                    }
                    return (float) Math.min(1.0, tLow);
                }
            }
            case OVAL:
            default:
                return 0.98f;
        }
    }

    private static boolean stretchesToBounds(ShapeType type) {
        return type == ShapeType.OVAL || type == ShapeType.PILL || type == ShapeType.ARCH;
    }

    public static void buildMorphedPath(
            ShapeType from,
            ShapeType to,
            float t,
            RectF bounds,
            float rotationDeg,
            Path outPath
    ) {
        if (outPath == null || bounds == null) {
            return;
        }
        outPath.reset();
        float w = bounds.width();
        float h = bounds.height();
        if (w <= 0f || h <= 0f) {
            return;
        }

        ShapeType a = from != null ? from : ShapeType.OVAL;
        ShapeType b = to != null ? to : a;
        float k = Math.max(0f, Math.min(1f, t));
        float cx = bounds.centerX();
        float cy = bounds.centerY();
        float hw = w * 0.5f;
        float hh = h * 0.5f;
        float minH = Math.min(hw, hh);
        float aspect = w / h;
        double rotRad = Math.toRadians(rotationDeg);

        float stretchFrom = stretchesToBounds(a) ? 1f : 0f;
        float stretchTo = stretchesToBounds(b) ? 1f : 0f;
        float stretchBlend = stretchFrom + (stretchTo - stretchFrom) * k;
        float rxScale = minH + (hw - minH) * stretchBlend;
        float ryScale = minH + (hh - minH) * stretchBlend;

        // Exact crisp capsule shortcut when unmorphed PILL and unrotated.
        if (a == ShapeType.PILL && b == ShapeType.PILL && Math.abs(rotationDeg % 360f) < 0.01f) {
            float rad = Math.min(hw, hh);
            outPath.addRoundRect(bounds, rad, rad, Path.Direction.CW);
            return;
        }
        if (a == ShapeType.OVAL && b == ShapeType.OVAL && Math.abs(rotationDeg % 360f) < 0.01f) {
            outPath.addOval(bounds, Path.Direction.CW);
            return;
        }

        float[] xs = SCRATCH_X.get();
        float[] ys = SCRATCH_Y.get();
        if (xs == null || xs.length < SAMPLE_COUNT) {
            xs = new float[SAMPLE_COUNT];
            SCRATCH_X.set(xs);
        }
        if (ys == null || ys.length < SAMPLE_COUNT) {
            ys = new float[SAMPLE_COUNT];
            SCRATCH_Y.set(ys);
        }
        for (int i = 0; i < SAMPLE_COUNT; i++) {
            double theta = (TWO_PI * i) / SAMPLE_COUNT;
            float rA = sampleRadius(a, theta, aspect);
            float rB = k <= 0f ? rA : sampleRadius(b, theta, aspect);
            float r = rA + (rB - rA) * k;
            double ang = theta + rotRad;
            xs[i] = cx + (float) (Math.cos(ang) * r * rxScale);
            ys[i] = cy + (float) (Math.sin(ang) * r * ryScale);
        }

        // Closed Catmull-Rom to cubic Bezier spline for smooth organic curvature.
        outPath.moveTo(xs[0], ys[0]);
        for (int i = 0; i < SAMPLE_COUNT; i++) {
            int i0 = (i - 1 + SAMPLE_COUNT) % SAMPLE_COUNT;
            int i1 = i;
            int i2 = (i + 1) % SAMPLE_COUNT;
            int i3 = (i + 2) % SAMPLE_COUNT;

            float c1x = xs[i1] + (xs[i2] - xs[i0]) / 6f;
            float c1y = ys[i1] + (ys[i2] - ys[i0]) / 6f;
            float c2x = xs[i2] - (xs[i3] - xs[i1]) / 6f;
            float c2y = ys[i2] - (ys[i3] - ys[i1]) / 6f;
            outPath.cubicTo(c1x, c1y, c2x, c2y, xs[i2], ys[i2]);
        }
        outPath.close();
    }

    // --- Segmented corner radii & drawable helpers ---

    public static float[] segmentedRadii(Context ctx, SegPos pos) {
        if (pos == SegPos.HERO) {
            float r = dpF(ctx, 32f);
            return new float[]{r, r, r, r, r, r, r, r};
        }
        if (pos == SegPos.TOP) {
            float outer = dpF(ctx, 24f);
            float inner = dpF(ctx, 6f);
            return new float[]{outer, outer, outer, outer, inner, inner, inner, inner};
        }
        if (pos == SegPos.MIDDLE) {
            float inner = dpF(ctx, 6f);
            return new float[]{inner, inner, inner, inner, inner, inner, inner, inner};
        }
        if (pos == SegPos.BOTTOM) {
            float outer = dpF(ctx, 24f);
            float inner = dpF(ctx, 6f);
            return new float[]{inner, inner, inner, inner, outer, outer, outer, outer};
        }
        float single = dpF(ctx, 28f);
        return new float[]{single, single, single, single, single, single, single, single};
    }

    public static GradientDrawable segmentedDrawable(
            Context ctx, SegPos pos, int fillColor, int strokeColor, float strokeDp
    ) {
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.RECTANGLE);
        gd.setColor(fillColor);
        gd.setCornerRadii(segmentedRadii(ctx, pos));
        if (strokeDp > 0f && strokeColor != Color.TRANSPARENT) {
            gd.setStroke(Math.max(1, Math.round(dpF(ctx, strokeDp))), strokeColor);
        }
        return gd;
    }

    public static Drawable segmentedRipple(Context ctx, SegPos pos, int fillColor, int rippleColor) {
        GradientDrawable content = segmentedDrawable(ctx, pos, fillColor, Color.TRANSPARENT, 0f);
        GradientDrawable mask = segmentedDrawable(ctx, pos, Color.WHITE, Color.TRANSPARENT, 0f);
        return new RippleDrawable(ColorStateList.valueOf(rippleColor), content, mask);
    }

    public static Drawable segmentedRipple(
            Context ctx, SegPos pos, int fillColor, int strokeColor, float strokeDp, int rippleColor
    ) {
        GradientDrawable content = segmentedDrawable(ctx, pos, fillColor, strokeColor, strokeDp);
        GradientDrawable mask = segmentedDrawable(ctx, pos, Color.WHITE, Color.TRANSPARENT, 0f);
        return new RippleDrawable(ColorStateList.valueOf(rippleColor), content, mask);
    }

    public static GradientDrawable roundedRect(Context ctx, int fillColor, float radiusDp) {
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.RECTANGLE);
        gd.setColor(fillColor);
        gd.setCornerRadius(dpF(ctx, radiusDp));
        return gd;
    }

    public static GradientDrawable roundedRectPx(int fillColor, float radiusPx) {
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.RECTANGLE);
        gd.setColor(fillColor);
        gd.setCornerRadius(Math.max(0f, radiusPx));
        return gd;
    }

    public static GradientDrawable roundedRectWithStroke(
            Context ctx, int fillColor, float radiusDp, int strokeColor, float strokeDp
    ) {
        GradientDrawable gd = roundedRect(ctx, fillColor, radiusDp);
        if (strokeDp > 0f && strokeColor != Color.TRANSPARENT) {
            gd.setStroke(Math.max(1, Math.round(dpF(ctx, strokeDp))), strokeColor);
        }
        return gd;
    }

    public static GradientDrawable pill(int fillColor) {
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.RECTANGLE);
        gd.setColor(fillColor);
        gd.setCornerRadius(9999f);
        return gd;
    }

    public static GradientDrawable pillWithStroke(Context ctx, int fillColor, int strokeColor, float strokeDp) {
        GradientDrawable gd = pill(fillColor);
        if (strokeDp > 0f && strokeColor != Color.TRANSPARENT) {
            gd.setStroke(Math.max(1, Math.round(dpF(ctx, strokeDp))), strokeColor);
        }
        return gd;
    }

    public static float[] asymmetricRadii(Context ctx, float tlDp, float trDp, float brDp, float blDp) {
        float tl = dpF(ctx, tlDp);
        float tr = dpF(ctx, trDp);
        float br = dpF(ctx, brDp);
        float bl = dpF(ctx, blDp);
        return new float[]{tl, tl, tr, tr, br, br, bl, bl};
    }

    public static GradientDrawable asymmetricRect(
            Context ctx, int fillColor, float tlDp, float trDp, float brDp, float blDp
    ) {
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.RECTANGLE);
        gd.setColor(fillColor);
        gd.setCornerRadii(asymmetricRadii(ctx, tlDp, trDp, brDp, blDp));
        return gd;
    }

    public static void clipToRoundedRect(View view, float radiusDp) {
        if (view == null) {
            return;
        }
        final float radiusPx = Math.max(0f, dpF(view.getContext(), radiusDp));
        view.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View v, Outline outline) {
                int w = v.getWidth();
                int h = v.getHeight();
                if (w > 0 && h > 0) {
                    outline.setRoundRect(0, 0, w, h, radiusPx);
                }
            }
        });
        view.setClipToOutline(true);
        if (view instanceof ViewGroup) {
            ((ViewGroup) view).setClipChildren(true);
        }
    }

    // --- ExpressiveShapeView ---

    public static class ExpressiveShapeView extends View {
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint bitmapPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        private final Path clipPath = new Path();
        private final RectF workBounds = new RectF();
        private final Matrix shaderMatrix = new Matrix();

        private ShapeType shape = ShapeType.COOKIE_9;
        private float rotationDeg = 0f;
        private int fillColor = 0xFF0E4499;
        private int strokeColor = Color.TRANSPARENT;
        private float strokeWidthPx = 0f;
        private boolean pathDirty = true;
        private float lastBoundsL = Float.NaN;
        private float lastBoundsT = Float.NaN;
        private float lastBoundsR = Float.NaN;
        private float lastBoundsB = Float.NaN;

        private Drawable icon;
        private float iconFraction = 0.46f;
        private String label;
        private Bitmap bitmap;
        private BitmapShader bitmapShader;
        private ValueAnimator spinAnimator;
        private long spinPeriodMs;

        public ExpressiveShapeView(Context context) {
            super(context);
            init();
        }

        public ExpressiveShapeView(Context context, ShapeType shape, int fillColor) {
            super(context);
            this.shape = shape != null ? shape : ShapeType.COOKIE_9;
            this.fillColor = fillColor;
            init();
        }

        private void init() {
            fillPaint.setStyle(Paint.Style.FILL);
            fillPaint.setColor(fillColor);
            strokePaint.setStyle(Paint.Style.STROKE);
            strokePaint.setStrokeCap(Paint.Cap.ROUND);
            strokePaint.setStrokeJoin(Paint.Join.ROUND);
            textPaint.setTextAlign(Paint.Align.CENTER);
            textPaint.setTypeface(M3eTypography.typeface(800));
            textPaint.setColor(Color.WHITE);
            textPaint.setTextSize(TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_SP, 16f, getResources().getDisplayMetrics()));
        }

        public void setShape(ShapeType shape) {
            this.shape = shape != null ? shape : ShapeType.OVAL;
            this.pathDirty = true;
            invalidate();
        }

        public ShapeType getShape() {
            return shape;
        }

        public void setFillColor(int color) {
            this.fillColor = color;
            this.fillPaint.setColor(color);
            invalidate();
        }

        public void setStroke(int color, float strokeDp) {
            this.strokeColor = color;
            this.strokeWidthPx = Math.max(0f, dpF(getContext(), strokeDp));
            this.strokePaint.setColor(color);
            this.strokePaint.setStrokeWidth(this.strokeWidthPx);
            this.pathDirty = true;
            invalidate();
        }

        public void setRotationDeg(float deg) {
            this.rotationDeg = deg;
            invalidate();
        }

        public void setIcon(Drawable icon) {
            setIcon(icon, 0.46f);
        }

        public void setIcon(Drawable icon, float sizeFraction) {
            this.icon = icon;
            this.iconFraction = Math.max(0.15f, Math.min(0.85f, sizeFraction));
            invalidate();
        }

        public void setLabel(String text, int color, float spSize) {
            this.label = text;
            this.textPaint.setColor(color);
            this.textPaint.setTextSize(TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_SP, spSize, getResources().getDisplayMetrics()));
            invalidate();
        }

        public void setBitmap(Bitmap bmp) {
            this.bitmap = bmp;
            if (bmp != null && !bmp.isRecycled()) {
                this.bitmapShader = new BitmapShader(bmp, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
                this.bitmapPaint.setShader(this.bitmapShader);
            } else {
                this.bitmapShader = null;
                this.bitmapPaint.setShader(null);
            }
            invalidate();
        }

        public void startSlowSpin(long periodMs) {
            stopSpin();
            spinPeriodMs = periodMs;
            if (!M3eMotion.areAnimationsEnabled() || periodMs <= 0L || !isShown()) {
                return;
            }
            startSpinAnimator(periodMs);
        }

        private void startSpinAnimator(long periodMs) {
            if (spinAnimator != null || !M3eMotion.areAnimationsEnabled() || periodMs <= 0L) {
                return;
            }
            spinAnimator = ValueAnimator.ofFloat(rotationDeg, rotationDeg + 360f);
            spinAnimator.setDuration(periodMs);
            spinAnimator.setRepeatCount(ValueAnimator.INFINITE);
            spinAnimator.setInterpolator(new LinearInterpolator());
            spinAnimator.addUpdateListener(a -> {
                rotationDeg = (float) a.getAnimatedValue();
                invalidate();
            });
            spinAnimator.start();
        }

        public void stopSpin() {
            spinPeriodMs = 0L;
            pauseSpin();
        }

        private void pauseSpin() {
            if (spinAnimator != null) {
                spinAnimator.cancel();
                spinAnimator = null;
            }
        }

        private void syncSpinState() {
            if (spinPeriodMs <= 0L) {
                return;
            }
            if (isAttachedToWindow()
                    && isShown()
                    && getWindowVisibility() == VISIBLE
                    && M3eMotion.areAnimationsEnabled()) {
                startSpinAnimator(spinPeriodMs);
            } else {
                pauseSpin();
            }
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            syncSpinState();
        }

        @Override
        protected void onVisibilityChanged(View changedView, int visibility) {
            super.onVisibilityChanged(changedView, visibility);
            syncSpinState();
        }

        @Override
        protected void onWindowVisibilityChanged(int visibility) {
            super.onWindowVisibilityChanged(visibility);
            syncSpinState();
        }

        @Override
        protected void onDetachedFromWindow() {
            pauseSpin();
            super.onDetachedFromWindow();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float padL = getPaddingLeft();
            float padT = getPaddingTop();
            float padR = getPaddingRight();
            float padB = getPaddingBottom();
            float halfStroke = strokeWidthPx * 0.5f;
            workBounds.set(
                    padL + halfStroke,
                    padT + halfStroke,
                    getWidth() - padR - halfStroke,
                    getHeight() - padB - halfStroke
            );
            if (workBounds.width() <= 0f || workBounds.height() <= 0f) {
                return;
            }

            if (pathDirty
                    || workBounds.left != lastBoundsL
                    || workBounds.top != lastBoundsT
                    || workBounds.right != lastBoundsR
                    || workBounds.bottom != lastBoundsB) {
                buildMorphedPath(shape, shape, 0f, workBounds, 0f, clipPath);
                lastBoundsL = workBounds.left;
                lastBoundsT = workBounds.top;
                lastBoundsR = workBounds.right;
                lastBoundsB = workBounds.bottom;
                pathDirty = false;
            }

            boolean needsRotate = (rotationDeg % 360f) != 0f;
            if (needsRotate) {
                canvas.save();
                canvas.rotate(rotationDeg, workBounds.centerX(), workBounds.centerY());
            }

            if (Color.alpha(fillColor) > 0) {
                canvas.drawPath(clipPath, fillPaint);
            }

            if (bitmap != null && !bitmap.isRecycled() && bitmapShader != null) {
                float bw = bitmap.getWidth();
                float bh = bitmap.getHeight();
                if (bw > 0f && bh > 0f) {
                    float scale = Math.max(workBounds.width() / bw, workBounds.height() / bh);
                    float dx = workBounds.centerX() - (bw * scale) * 0.5f;
                    float dy = workBounds.centerY() - (bh * scale) * 0.5f;
                    shaderMatrix.reset();
                    shaderMatrix.setScale(scale, scale);
                    shaderMatrix.postTranslate(dx, dy);
                    bitmapShader.setLocalMatrix(shaderMatrix);
                    canvas.drawPath(clipPath, bitmapPaint);
                }
            }

            if (strokeWidthPx > 0f && Color.alpha(strokeColor) > 0) {
                canvas.drawPath(clipPath, strokePaint);
            }

            if (needsRotate) {
                canvas.restore();
            }

            if (icon != null) {
                float dim = Math.min(workBounds.width(), workBounds.height()) * iconFraction;
                int half = Math.round(dim * 0.5f);
                int cx = Math.round(workBounds.centerX());
                int cy = Math.round(workBounds.centerY());
                icon.setBounds(cx - half, cy - half, cx + half, cy + half);
                icon.draw(canvas);
            } else if (label != null && !label.isEmpty()) {
                Paint.FontMetrics fm = textPaint.getFontMetrics();
                float baseline = workBounds.centerY() - (fm.ascent + fm.descent) * 0.5f;
                canvas.drawText(label, workBounds.centerX(), baseline, textPaint);
            }
        }
    }
}
