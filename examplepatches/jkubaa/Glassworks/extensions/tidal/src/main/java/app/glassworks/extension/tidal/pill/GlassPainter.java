package app.glassworks.extension.tidal.pill;

import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RecordingCanvas;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.RuntimeShader;
import android.graphics.Shader;
import android.os.Build;

import app.glassworks.extension.tidal.settings.GlassworksSettings;

/**
 * Draws glass shapes: a soft shadow, the blurred content behind them, a tint, and an edge.
 * Used by every glass surface Glassworks adds: the pills in TIDAL's bar, the preview on the
 * settings page, and (without a blurred backdrop, see {@link #drawOverlay}) the round buttons on
 * artist pages, so they all follow the same glass settings.
 * <p>
 * The "Liquid" glass style has no outline: a soft glow and a faint diagonal highlight inside the
 * edge, a light layer over the content, and on Android 13+ the blurred content bends near the
 * edges like a lens.
 */
public final class GlassPainter {

    /** One rounded rectangle, in the canvas's coordinates. */
    public static final class Shape {
        float left;
        float top;
        float right;
        float bottom;
        float radius;

        public void set(float left, float top, float right, float bottom, float radius) {
            this.left = left;
            this.top = top;
            this.right = right;
            this.bottom = bottom;
            this.radius = Math.min(radius, Math.min(right - left, bottom - top) / 2f);
        }

        float width() {
            return right - left;
        }

        float height() {
            return bottom - top;
        }
    }

    /** Minimum tint opacity when no blur can be drawn, such as on a software canvas. */
    private static final int MIN_ALPHA_WITHOUT_BLUR = 0xF2;
    /**
     * Light layer of the liquid style over the blurred content (white at 6%): just enough to read
     * as glass, so the tint keeps it dark and TIDAL's grey icons and text stay readable on it.
     */
    private static final int LIQUID_LIFT_COLOR = 0x0FFFFFFF;
    /** Soft glow inside the liquid style's edge (white at 14%). */
    private static final int LIQUID_GLOW_COLOR = 0x24FFFFFF;
    /** Hairline edge of the frosted style (white at 14%). */
    private static final int FROSTED_EDGE_COLOR = 0x24FFFFFF;

    /**
     * Bends the content within {@code band} pixels of the shape's edge outward, so content just
     * outside the glass shows near its rim, as through a thick lens. The middle is slightly
     * magnified ({@code zoom}), which keeps the lens visible even through a strong blur.
     */
    private static final String LENS_SHADER =
            "uniform shader content;\n"
                    + "uniform float2 size;\n"
                    + "uniform float margin;\n"
                    + "uniform float radius;\n"
                    + "uniform float band;\n"
                    + "uniform float strength;\n"
                    + "uniform float zoom;\n"
                    + "float sdf(float2 p) {\n"
                    + "  float2 c = size * 0.5;\n"
                    + "  float2 q = abs(p - c) - (c - radius);\n"
                    + "  return length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - radius;\n"
                    + "}\n"
                    + "half4 main(float2 coord) {\n"
                    + "  float2 p = coord - margin;\n"
                    + "  float d = sdf(p);\n"
                    + "  if (d > 0.0) { return content.eval(coord); }\n"
                    + "  float2 c = size * 0.5;\n"
                    + "  float2 src = c + (p - c) * (1.0 - zoom) + margin;\n"
                    + "  if (d < -band) { return content.eval(src); }\n"
                    + "  float2 e = float2(1.0, 0.0);\n"
                    + "  float2 n = float2(sdf(p + e.xy) - sdf(p - e.xy), sdf(p + e.yx) - sdf(p - e.yx));\n"
                    + "  n = n / max(length(n), 0.0001);\n"
                    + "  float t = 1.0 + d / band;\n"
                    + "  return content.eval(src + n * strength * t * t);\n"
                    + "}\n";

    private final float density;
    private final Path path = new Path();
    private final Paint tintPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint edgePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint sheenPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    /** The liquid rim's second highlight, from the bottom-right corner. */
    private final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    /** The liquid glass's light layer over the blurred content. */
    private final Paint liftPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    /** The liquid glass's soft glow inside its edge. */
    private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RenderNode[] lensNodes = new RenderNode[2];
    private RuntimeShader lensShader;

    private float gradientTop = Float.NaN;
    private float gradientBottom = Float.NaN;
    private float gradientLeft = Float.NaN;
    private float gradientRight = Float.NaN;

    public GlassPainter(float density) {
        this.density = density;
        tintPaint.setStyle(Paint.Style.FILL);
        sheenPaint.setStyle(Paint.Style.FILL);
        edgePaint.setStyle(Paint.Style.STROKE);
        rimPaint.setStyle(Paint.Style.STROKE);
        liftPaint.setStyle(Paint.Style.FILL);
        liftPaint.setColor(LIQUID_LIFT_COLOR);
        glowPaint.setStyle(Paint.Style.STROKE);
        glowPaint.setColor(LIQUID_GLOW_COLOR);
        shadowPaint.setStyle(Paint.Style.FILL);
        shadowPaint.setColor(0xFF000000);
    }

    /**
     * @param backdrop The blurred content, or null if there is none.
     * @param dx       X of the backdrop's origin in this canvas.
     * @param dy       Y of the backdrop's origin in this canvas.
     * @param tintRgb  Tint color without alpha.
     */
    void draw(Canvas canvas, Shape[] shapes, int count, RenderNode backdrop, float dx, float dy, int tintRgb) {
        path.reset();
        for (int i = 0; i < count; i++) {
            Shape s = shapes[i];
            path.addRoundRect(s.left, s.top, s.right, s.bottom, s.radius, s.radius, Path.Direction.CW);
        }
        boolean liquid = GlassworksSettings.getGlassStyle() == GlassworksSettings.GLASS_LIQUID;

        drawShadow(canvas, shapes, count);

        boolean blurred = backdrop != null && canvas.isHardwareAccelerated()
                && drawBackdrop(canvas, shapes, count, backdrop, dx, dy, liquid);

        drawSurface(canvas, shapes, count, tintRgb, liquid, blurred);
    }

    /**
     * Draws glass with no blurred backdrop, over content that is drawn in the same place (such as
     * a button on an artist photo): the same light layer, tint, sheen and edge as the pills, with
     * the tint at its setting's strength so the content shows through.
     */
    public void drawOverlay(Canvas canvas, Shape[] shapes, int count, int tintRgb) {
        path.reset();
        for (int i = 0; i < count; i++) {
            Shape s = shapes[i];
            path.addRoundRect(s.left, s.top, s.right, s.bottom, s.radius, s.radius, Path.Direction.CW);
        }
        boolean liquid = GlassworksSettings.getGlassStyle() == GlassworksSettings.GLASS_LIQUID;
        drawSurface(canvas, shapes, count, tintRgb, liquid, true);
    }

    /** The tint color of the glass: the chosen one, or the current artwork's. */
    public static int currentTintRgb() {
        return GlassworksSettings.getTintColorIndex() == GlassworksSettings.TINT_ALBUM_ART
                ? ArtworkTint.currentRgb()
                : GlassworksSettings.getTintRgb();
    }

    /** Light layer, tint, sheen and edge over {@link #path}. */
    private void drawSurface(Canvas canvas, Shape[] shapes, int count, int tintRgb, boolean liquid,
                             boolean blurred) {
        if (liquid && blurred) {
            // A faint light layer under the tint, so liquid glass reads as glass rather than a
            // dark film over the content.
            canvas.drawPath(path, liftPaint);
        }

        int alpha = Math.round(GlassworksSettings.getTintPercent() * 2.55f);
        if (!blurred) {
            alpha = Math.max(alpha, MIN_ALPHA_WITHOUT_BLUR);
        }
        tintPaint.setColor((alpha << 24) | (tintRgb & 0xFFFFFF));
        canvas.drawPath(path, tintPaint);

        if (liquid) {
            updateGradients(shapes, count);
            canvas.drawPath(path, sheenPaint);
        }

        if (GlassworksSettings.isEdgeHighlightEnabled()) {
            if (liquid) {
                drawLiquidEdge(canvas, shapes, count);
            } else {
                edgePaint.setShader(null);
                edgePaint.setColor(FROSTED_EDGE_COLOR);
                edgePaint.setStrokeWidth(density);
                gradientTop = Float.NaN;
                canvas.drawPath(path, edgePaint);
            }
        }
    }

    /**
     * The liquid edge: no outline, only light inside the edge. A soft glow all round, as light
     * gathers where the glass curves, and a faint highlight that catches the light diagonally
     * (top-left and bottom-right). Both are clipped to the shape, so nothing is drawn outside it.
     */
    private void drawLiquidEdge(Canvas canvas, Shape[] shapes, int count) {
        updateGradients(shapes, count);
        int save = canvas.save();
        try {
            canvas.clipPath(path);
            glowPaint.setStrokeWidth(5f * density);
            if (glowPaint.getMaskFilter() == null) {
                glowPaint.setMaskFilter(new BlurMaskFilter(3f * density, BlurMaskFilter.Blur.NORMAL));
            }
            canvas.drawPath(path, glowPaint);
            // Inside the clip only the inner half of each stroke shows.
            edgePaint.setStrokeWidth(2f * density);
            canvas.drawPath(path, edgePaint);
            rimPaint.setStrokeWidth(2f * density);
            canvas.drawPath(path, rimPaint);
        } finally {
            canvas.restoreToCount(save);
        }
    }

    /** A soft shadow around the shapes, clipped so it never darkens the glass itself. */
    private void drawShadow(Canvas canvas, Shape[] shapes, int count) {
        int percent = GlassworksSettings.getShadowPercent();
        if (percent <= 0) {
            return;
        }
        int alpha = Math.round(percent * 1.6f);
        shadowPaint.setShadowLayer(14f * density, 0f, 4f * density, alpha << 24);
        int save = canvas.save();
        try {
            canvas.clipOutPath(path);
            for (int i = 0; i < count; i++) {
                Shape s = shapes[i];
                canvas.drawRoundRect(s.left, s.top, s.right, s.bottom, s.radius, s.radius, shadowPaint);
            }
        } finally {
            canvas.restoreToCount(save);
        }
    }

    private boolean drawBackdrop(Canvas canvas, Shape[] shapes, int count, RenderNode backdrop,
                                 float dx, float dy, boolean liquid) {
        if (liquid && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            for (int i = 0; i < count; i++) {
                drawLens(canvas, i, shapes[i], backdrop, dx, dy);
            }
            return true;
        }

        int save = canvas.save();
        try {
            canvas.clipPath(path);
            canvas.translate(dx, dy);
            canvas.drawRenderNode(backdrop);
        } finally {
            canvas.restoreToCount(save);
        }
        return true;
    }

    /** Draws the backdrop behind one shape through the lens shader. */
    private void drawLens(Canvas canvas, int index, Shape shape, RenderNode backdrop, float dx, float dy) {
        if (lensShader == null) {
            lensShader = new RuntimeShader(LENS_SHADER);
        }
        if (lensNodes[index] == null) {
            lensNodes[index] = new RenderNode("GlassworksLens" + index);
        }
        RenderNode lens = lensNodes[index];

        float width = shape.width();
        float height = shape.height();
        float strength = Math.min(22f * density, height * 0.4f);
        float band = Math.min(height * 0.5f, 30f * density);
        float margin = (float) Math.ceil(strength + 2f);

        int nodeWidth = (int) Math.ceil(width + 2 * margin);
        int nodeHeight = (int) Math.ceil(height + 2 * margin);
        lens.setPosition(0, 0, nodeWidth, nodeHeight);
        RecordingCanvas recording = lens.beginRecording(nodeWidth, nodeHeight);
        try {
            recording.translate(dx - shape.left + margin, dy - shape.top + margin);
            recording.drawRenderNode(backdrop);
        } finally {
            lens.endRecording();
        }

        lensShader.setFloatUniform("size", width, height);
        lensShader.setFloatUniform("margin", margin);
        lensShader.setFloatUniform("radius", shape.radius);
        lensShader.setFloatUniform("band", band);
        lensShader.setFloatUniform("strength", strength);
        lensShader.setFloatUniform("zoom", 0.06f);
        lens.setRenderEffect(RenderEffect.createRuntimeShaderEffect(lensShader, "content"));

        int save = canvas.save();
        try {
            canvas.clipPath(path);
            canvas.translate(shape.left - margin, shape.top - margin);
            canvas.drawRenderNode(lens);
        } finally {
            canvas.restoreToCount(save);
        }
    }

    /**
     * Sheen and rim gradients of the liquid style. The rim catches the light diagonally, like
     * Apple's Liquid Glass: bright at the top-left, faint along the middle, and brighter again at
     * the bottom-right. It spans all shapes, so a split tab bar reads as one piece of glass.
     */
    private void updateGradients(Shape[] shapes, int count) {
        float left = shapes[0].left;
        float top = shapes[0].top;
        float right = shapes[0].right;
        float bottom = shapes[0].bottom;
        for (int i = 1; i < count; i++) {
            left = Math.min(left, shapes[i].left);
            right = Math.max(right, shapes[i].right);
            top = Math.min(top, shapes[i].top);
            bottom = Math.max(bottom, shapes[i].bottom);
        }
        if (top == gradientTop && bottom == gradientBottom && left == gradientLeft && right == gradientRight
                && edgePaint.getShader() != null) {
            return;
        }
        gradientTop = top;
        gradientBottom = bottom;
        gradientLeft = left;
        gradientRight = right;
        float height = bottom - top;
        sheenPaint.setShader(new LinearGradient(0f, top, 0f, top + height * 0.5f,
                0x12FFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP));
        edgePaint.setColor(0xFFFFFFFF);
        // The diagonal runs over a square at each end, so the corners light up the same way on
        // short pills and long ones.
        float reach = Math.min(right - left, height * 2f);
        edgePaint.setShader(new LinearGradient(left, top, left + reach, top + reach,
                new int[]{0x59FFFFFF, 0x0DFFFFFF, 0x00FFFFFF},
                new float[]{0f, 0.45f, 1f}, Shader.TileMode.CLAMP));
        rimPaint.setShader(new LinearGradient(right, bottom, right - reach, bottom - reach,
                new int[]{0x3DFFFFFF, 0x0AFFFFFF, 0x00FFFFFF},
                new float[]{0f, 0.45f, 1f}, Shader.TileMode.CLAMP));
    }
}
