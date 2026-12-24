package fr.josselinonduty.snapchat.ui.glass;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewOutlineProvider;

/**
 * Liquid glass capsule renderer ported from hxreborn/morphe-patches shared glass (GPL-3.0):
 * blur + edge-refraction backdrop, translucent tint, ambient glow, generated inner light,
 * additive glow and the refractive rim. Adapted for Snapchat (no Material 3 variant, dark flag
 * passed explicitly, dp helper local).
 */
public final class GlassSurface extends ViewOutlineProvider {
    static final int FULL_ALPHA = 255;
    private static final int FALLBACK_TINT_ALPHA = 224;
    private static final int CORNER_RADIUS_DP = 50;
    private static final int SHADOW_RADIUS_DP = 10;
    private static final int DARK_SHADOW_COLOR = 0x33000000;
    private static final int LIGHT_SHADOW_COLOR = 0x14000000;
    private static final float EDGE_WIDTH_DP = 1f;
    private static final int DARK_EDGE_TOP = 0x40FFFFFF;
    private static final int DARK_EDGE_BOTTOM = 0x1FFFFFFF;
    private static final int LIGHT_EDGE_TOP = 0xB3FFFFFF;
    private static final int LIGHT_EDGE_BOTTOM = 0x14000000;
    private static final int DARK_OUTLINE = 0x33FFFFFF;
    private static final int LIGHT_OUTLINE = 0x1F000000;
    private static final int DARK_INDICATOR_INK = 0x17FFFFFF;
    private static final int LIGHT_INDICATOR_INK = 0x17000000;
    private static final int OPAQUE_ALPHA = 0xFF000000;
    private static final int EDGE_REFRACTION_DP = 24;
    private static final int DARK_RIM_STROKE = 0x1FFFFFFF;
    private static final int LIGHT_RIM_STROKE = 0x14000000;
    private static final float RIM_STRENGTH = 0.75f;
    private static final int DARK_RIM_GLINT = 0x5CFFFFFF;
    private static final int LIGHT_RIM_GLINT = 0xB3FFFFFF;
    private static final float RIM_LIGHT_X = -1f;
    private static final float RIM_LIGHT_Y = -1f;
    private static final float GLOW_FLAT_ALPHA = 0.06f;
    private static final float GLOW_SPOT_ALPHA = 0.12f;
    private static final float GLOW_RADIUS_FRACTION = 1.2f;
    private static final float[] GLOW_STOPS = {0f, 0.5f, 0.625f, 0.75f, 0.875f, 1f};
    private static final int[] GLOW_COLORS = {0xFFFFFFFF, 0xFFFFFFFF, 0xD7FFFFFF, 0x80FFFFFF, 0x28FFFFFF, 0x00FFFFFF};

    private final Context context;
    private final boolean dark;
    private final float maxRadius;
    private float edgeStrength = 1f;
    private final Path capsule = new Path();
    private final Path edge = new Path();
    private final Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint edgePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint outlinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Matrix glowPosition = new Matrix();
    private final RectF bounds = new RectF();
    private final RectF lensReach = new RectF();
    private final Rect tintReach = new Rect();
    private final Rect tintBounds = new Rect();
    private final float edgeRefraction;
    private final GlassRim rim;
    private RadialGradient glow;
    private boolean blurred;
    private GlassBackdrop backdrop;
    private Drawable tint;
    private int tintAlpha;
    private int backdropColor;
    private boolean blurRequested;
    private float blurRadius;
    private float originOffsetX;
    private float originOffsetY;
    private int width;
    private int height;
    private float shapedEdgeStrength = Float.NaN;
    private boolean transparentBackdrop;

    public GlassSurface(Context context, int blurStrengthDp, boolean dark) {
        this.context = context;
        this.dark = dark;
        float shadowRadius = dpF(context, SHADOW_RADIUS_DP);
        int shadowColor = dark ? DARK_SHADOW_COLOR : LIGHT_SHADOW_COLOR;
        shadowPaint.setColor(shadowColor);
        shadowPaint.setShadowLayer(shadowRadius, 0f, 0f, shadowColor);
        edgePaint.setStyle(Paint.Style.STROKE);
        edgePaint.setStrokeWidth(dpF(context, EDGE_WIDTH_DP));
        outlinePaint.setStyle(Paint.Style.STROKE);
        outlinePaint.setStrokeWidth(edgePaint.getStrokeWidth());
        outlinePaint.setColor(dark ? DARK_OUTLINE : LIGHT_OUTLINE);
        maxRadius = dpF(context, CORNER_RADIUS_DP);
        edgeRefraction = dpF(context, EDGE_REFRACTION_DP);
        glowPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.ADD));
        rim = GlassShaders.isSupported() ? GlassRim.create(context, edgePaint.getStrokeWidth(),
                dark ? DARK_RIM_STROKE : LIGHT_RIM_STROKE, dark ? DARK_RIM_GLINT : LIGHT_RIM_GLINT,
                RIM_LIGHT_X, RIM_LIGHT_Y) : null;
        setBlurStrengthDp(blurStrengthDp);
    }

    public void setEdgeStrength(float edgeStrength) {
        this.edgeStrength = edgeStrength;
    }

    /** Lets a SurfaceView behind the window show through the capsule (no captured backdrop). */
    public void setTransparentBackdrop(boolean transparent) {
        this.transparentBackdrop = transparent;
    }

    public boolean isDark() {
        return dark;
    }

    public void setBlurStrengthDp(int blurStrengthDp) {
        blurRequested = blurStrengthDp > 0;
        if (!GlassBackdrop.isSupported() || blurStrengthDp <= 0) {
            backdrop = null;
            return;
        }
        float radius = dpF(context, blurStrengthDp);
        if (backdrop == null) {
            backdrop = new GlassBackdrop(radius, edgeRefraction);
            backdrop.setOriginOffset(originOffsetX, originOffsetY);
            backdrop.setShape(width, height, radius(height));
        } else if (radius != blurRadius) {
            backdrop.setRadius(radius);
        }
        blurRadius = radius;
    }

    public void setBackdropOffset(float x, float y) {
        originOffsetX = x;
        originOffsetY = y;
        if (backdrop != null) backdrop.setOriginOffset(x, y);
    }

    public void setBackdropSnapshot(android.graphics.Bitmap bitmap) {
        if (backdrop != null) backdrop.setSnapshot(bitmap);
    }

    public void setTint(Drawable background) {
        tint = background.mutate();
        tint.setBounds(0, 0, width, height);
    }

    public void resolveBackdropColor(View view) {
        backdropColor = windowColor(view) | OPAQUE_ALPHA;
    }

    public void setBackdropColor(int color) {
        backdropColor = color | OPAQUE_ALPHA;
    }

    public boolean backdropNeedsRedraw(View source, View bar) {
        return backdrop != null && source != null && bar.isShown() && bar.getWindowVisibility() == View.VISIBLE
                && backdrop.needsRedraw(source, bar);
    }

    public void setTintAlpha(int tintAlpha) {
        this.tintAlpha = tintAlpha;
    }

    public int indicatorInk() {
        return dark ? DARK_INDICATOR_INK : LIGHT_INDICATOR_INK;
    }

    public void setSize(int width, int height) {
        if (width != this.width || height != this.height || edgeStrength != shapedEdgeStrength) {
            this.width = width;
            this.height = height;
            shapedEdgeStrength = edgeStrength;
            buildShapes(width, height);
        }
        if (tint != null) tint.setBounds(0, 0, width, height);
        bounds.set(0, 0, width, height);
        tintBounds.set(0, 0, width, height);
        if (backdrop != null) backdrop.setShape(width, height, radius(height));
    }

    private void buildShapes(int width, int height) {
        float r = radius(height);
        capsule.reset();
        capsule.addRoundRect(0, 0, width, height, r, r, Path.Direction.CW);
        float inset = edgePaint.getStrokeWidth() / 2f;
        edge.reset();
        edge.addRoundRect(inset, inset, width - inset, height - inset, r - inset, r - inset, Path.Direction.CW);
        edgePaint.setShader(new LinearGradient(0, inset, 0, height - inset,
                scaleAlpha(dark ? DARK_EDGE_TOP : LIGHT_EDGE_TOP),
                scaleAlpha(dark ? DARK_EDGE_BOTTOM : LIGHT_EDGE_BOTTOM), Shader.TileMode.CLAMP));
        float glowRadius = Math.min(width, height) * GLOW_RADIUS_FRACTION;
        glow = glowRadius > 0f
                ? new RadialGradient(0f, 0f, glowRadius, GLOW_COLORS, GLOW_STOPS, Shader.TileMode.CLAMP) : null;
    }

    @Override
    public void getOutline(View view, Outline outline) {
        outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), radius(view.getHeight()));
    }

    public void drawBehind(Canvas canvas, View source, View bar) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            int save = canvas.save();
            canvas.clipOutPath(capsule);
            canvas.drawPath(capsule, shadowPaint);
            canvas.restoreToCount(save);
        }
        int save = canvas.save();
        canvas.clipPath(capsule);
        blurred = !transparentBackdrop && backdrop != null && source != null && canvas.isHardwareAccelerated()
                && GlassBackdrop.canBlur(source);
        if (blurred) {
            backdrop.draw(canvas, source, bar, backdropColor);
        }
        drawTint(canvas);
        canvas.restoreToCount(save);
    }

    public void drawInLens(Canvas canvas, RectF lens, float strength) {
        boolean glass = blurred && canvas.isHardwareAccelerated();
        lensReach.set(bounds);
        lensReach.union(lens);
        lensReach.roundOut(tintReach);
        if (glass) {
            drawTint(canvas, tintReach, FULL_ALPHA);
            int save = canvas.save();
            float pivot = Math.max(1f, Math.min(width - 1f, lens.centerX()));
            float scale = scaleCovering(lens, pivot);
            canvas.scale(scale, scale, pivot, height / 2f);
            backdrop.drawRecordedBlur(canvas);
            canvas.restoreToCount(save);
        }
        int resting = restingTintAlpha();
        drawTint(canvas, tintReach, (glass || transparentBackdrop) ? resting
                : Math.round(resting + (FULL_ALPHA - resting) * strength));
        drawGlowOver(canvas, lensReach, lens.centerX(), strength);
    }

    private void drawTint(Canvas canvas, Rect area, int alpha) {
        if (tint == null) return;
        tint.setBounds(area);
        tint.setAlpha(alpha);
        tint.draw(canvas);
        tint.setBounds(0, 0, width, height);
    }

    private float scaleCovering(RectF lens, float pivot) {
        float across = Math.max((pivot - lens.left) / pivot, (lens.right - pivot) / (width - pivot));
        return Math.max(1f, Math.max(lens.height() / height, across));
    }

    public void clipToCapsule(Canvas canvas) {
        canvas.clipPath(capsule);
    }

    public void drawGlow(Canvas canvas, float centerX, float strength) {
        if (strength <= 0f || glow == null) return;
        int save = canvas.save();
        canvas.clipPath(capsule);
        drawGlowOver(canvas, bounds, centerX, strength);
        canvas.restoreToCount(save);
    }

    private void drawGlowOver(Canvas canvas, RectF area, float centerX, float strength) {
        if (strength <= 0f || glow == null) return;
        glowPaint.setShader(null);
        glowPaint.setColor(Color.WHITE);
        glowPaint.setAlpha(Math.round(FULL_ALPHA * GLOW_FLAT_ALPHA * strength));
        canvas.drawRect(area, glowPaint);
        glowPosition.setTranslate(centerX, height / 2f);
        glow.setLocalMatrix(glowPosition);
        glowPaint.setShader(glow);
        glowPaint.setAlpha(Math.round(FULL_ALPHA * GLOW_SPOT_ALPHA * strength));
        canvas.drawRect(area, glowPaint);
    }

    public void drawEdge(Canvas canvas) {
        if (rim != null && canvas.isHardwareAccelerated()) {
            rim.draw(canvas, bounds, radius(height), RIM_STRENGTH * edgeStrength);
        } else {
            canvas.drawPath(edge, edgePaint);
        }
    }

    private void drawTint(Canvas canvas) {
        drawTint(canvas, tintBounds, restingTintAlpha());
    }

    private int restingTintAlpha() {
        if (transparentBackdrop) return tintAlpha;
        boolean translucent = blurred || (GlassBackdrop.isSupported() && !blurRequested);
        return translucent ? tintAlpha : Math.max(tintAlpha, FALLBACK_TINT_ALPHA);
    }

    private int scaleAlpha(int color) {
        return Color.argb(Math.round(Color.alpha(color) * edgeStrength), Color.red(color), Color.green(color),
                Color.blue(color));
    }

    private int windowColor(View view) {
        Drawable windowBackground = view.getRootView().getBackground();
        if (windowBackground instanceof ColorDrawable) {
            return ((ColorDrawable) windowBackground).getColor();
        }
        TypedArray attributes = context.obtainStyledAttributes(new int[]{android.R.attr.colorBackground});
        try {
            return attributes.getColor(0, dark ? Color.BLACK : Color.WHITE);
        } finally {
            attributes.recycle();
        }
    }

    public float cornerRadius() {
        return radius(height);
    }

    private float radius(int height) {
        return Math.min(maxRadius, height / 2f);
    }

    private static float dpF(Context context, float v) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, context.getResources().getDisplayMetrics());
    }
}
