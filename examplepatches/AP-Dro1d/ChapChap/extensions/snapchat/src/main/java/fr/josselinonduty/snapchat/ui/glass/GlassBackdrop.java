package fr.josselinonduty.snapchat.ui.glass;

import android.annotation.TargetApi;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.RecordingCanvas;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.Shader;
import android.os.Build;
import android.view.SurfaceView;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;

/**
 * Recorded, blurred + edge-refracted backdrop ported from hxreborn/morphe-patches shared glass
 * (GPL-3.0). Adapted with an origin offset so Snapchat's native 1440x233 tab row can render an
 * inset floating capsule surface while the source snapshot stays aligned to screen content.
 */
@TargetApi(Build.VERSION_CODES.S)
final class GlassBackdrop {
    private static final float VIBRANCY_SATURATION = 1.5f;
    private static final ColorFilter VIBRANCY = vibrancy();

    private final int[] sourcePosition = new int[2];
    private final int[] barPosition = new int[2];
    private final int[] lastOffset = new int[2];
    private boolean located;
    private final int[] childPosition = new int[2];
    private final Rect barBounds = new Rect();
    private long layoutUnderBar;
    private final RenderNode blur = new RenderNode("navigation blur");
    private final GlassLens edgeLens = GlassShaders.isSupported() ? GlassLens.surfaceEdge() : null;
    private final float edgeRefraction;
    private float radius;
    private float width;
    private float height;
    private float cornerRadius;
    private float originOffsetX;
    private float originOffsetY;
    private RenderEffect effect;
    private RenderEffect alternateEffect;
    private Bitmap snapshot;

    GlassBackdrop(float radius, float edgeRefraction) {
        this.edgeRefraction = edgeRefraction;
        setRadius(radius);
    }

    static boolean isSupported() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.S;
    }

    static boolean canBlur(View source) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) return true;
        if (!(source instanceof ViewGroup)) return true;
        return !holdsSurface((ViewGroup) source);
    }

    void setOriginOffset(float x, float y) {
        originOffsetX = x;
        originOffsetY = y;
    }

    void setSnapshot(Bitmap bitmap) {
        snapshot = bitmap;
    }

    void setRadius(float radius) {
        this.radius = radius;
        updateEffect();
    }

    void setShape(float width, float height, float cornerRadius) {
        if (width == this.width && height == this.height && cornerRadius == this.cornerRadius) return;
        this.width = width;
        this.height = height;
        this.cornerRadius = cornerRadius;
        updateEffect();
    }

    void drawRecordedBlur(Canvas canvas) {
        canvas.drawRenderNode(blur);
    }

    private void updateEffect() {
        effect = glassEffect();
        alternateEffect = reusesFilteredSnapshot() ? glassEffect() : null;
        blur.setRenderEffect(effect);
    }

    private RenderEffect glassEffect() {
        RenderEffect blurred = RenderEffect.createBlurEffect(radius, radius,
                RenderEffect.createColorFilterEffect(VIBRANCY), Shader.TileMode.CLAMP);
        if (edgeLens == null || width <= 0f || height <= 0f) return blurred;
        RenderEffect lens = edgeLens.effect(width, height, cornerRadius, edgeRefraction, edgeRefraction);
        if (lens == null) return blurred;
        return RenderEffect.createChainEffect(lens, blurred);
    }

    private static ColorFilter vibrancy() {
        ColorMatrix saturation = new ColorMatrix();
        saturation.setSaturation(VIBRANCY_SATURATION);
        return new ColorMatrixColorFilter(saturation);
    }

    void draw(Canvas canvas, View source, View bar, int backdropColor) {
        int bw = Math.max(1, Math.round(width));
        int bh = Math.max(1, Math.round(height));
        locate(source, bar);
        blur.setPosition(0, 0, bw, bh);
        RecordingCanvas recording = blur.beginRecording(bw, bh);
        try {
            recording.drawColor(backdropColor);
            Bitmap snap = snapshot;
            if (snap != null && !snap.isRecycled()) {
                RectF dst = new RectF(0f, 0f, bw, bh);
                recording.drawBitmap(snap, null, dst, null);
            } else {
                float scale = scaleOf(bar);
                recording.translate((sourcePosition[0] - barPosition[0]) / scale,
                        (sourcePosition[1] - barPosition[1]) / scale);
                source.draw(recording);
            }
        } finally {
            blur.endRecording();
        }
        if (reusesFilteredSnapshot()) swapEffect();
        canvas.drawRenderNode(blur);
    }

    boolean needsRedraw(View source, View bar) {
        boolean first = !located;
        located = true;
        locate(source, bar);
        int offsetX = sourcePosition[0] - barPosition[0];
        int offsetY = sourcePosition[1] - barPosition[1];
        boolean moved = !first && (offsetX != lastOffset[0] || offsetY != lastOffset[1]);
        lastOffset[0] = offsetX;
        lastOffset[1] = offsetY;
        boolean dirty = source.isDirty();
        if (!first && !moved && !dirty) return false;
        int bw = Math.max(1, Math.round(width));
        int bh = Math.max(1, Math.round(height));
        barBounds.set(barPosition[0], barPosition[1], barPosition[0] + bw, barPosition[1] + bh);
        long previousLayout = layoutUnderBar;
        layoutUnderBar = 0;
        boolean contentChanged = scanUnderBar(source, dirty);
        boolean relaidOut = !first && layoutUnderBar != previousLayout;
        return moved || contentChanged || relaidOut;
    }

    private boolean scanUnderBar(View view, boolean dirty) {
        if (view.getVisibility() != View.VISIBLE || !overlapsBar(view)) return false;
        addToLayout(childPosition[0]);
        addToLayout(childPosition[1]);
        addToLayout(view.getWidth());
        addToLayout(view.getHeight());
        addToLayout(Float.floatToIntBits(view.getAlpha()));
        addToLayout(Float.floatToIntBits(view.getScaleX()));
        addToLayout(Float.floatToIntBits(view.getScaleY()));
        addToLayout(Float.floatToIntBits(view.getRotation()));
        if (!(view instanceof ViewGroup)) return dirty;
        ViewGroup group = (ViewGroup) view;
        boolean changed = false;
        boolean dirtyChildShown = false;
        for (int index = 0; index < group.getChildCount(); index++) {
            View child = group.getChildAt(index);
            boolean childDirty = dirty && child.isDirty();
            dirtyChildShown |= childDirty && child.getVisibility() == View.VISIBLE;
            changed |= scanUnderBar(child, childDirty);
        }
        return changed || (dirty && !dirtyChildShown);
    }

    private void addToLayout(int value) {
        layoutUnderBar = 31 * layoutUnderBar + value;
    }

    private boolean overlapsBar(View view) {
        view.getLocationOnScreen(childPosition);
        return barBounds.intersects(childPosition[0], childPosition[1],
                childPosition[0] + view.getWidth(), childPosition[1] + view.getHeight());
    }

    private void locate(View source, View bar) {
        source.getLocationOnScreen(sourcePosition);
        bar.getLocationOnScreen(barPosition);
        barPosition[0] += Math.round(originOffsetX);
        barPosition[1] += Math.round(originOffsetY);
    }

    private static boolean holdsSurface(ViewGroup group) {
        for (int index = 0; index < group.getChildCount(); index++) {
            View child = group.getChildAt(index);
            if (child instanceof SurfaceView || child instanceof TextureView) return true;
            if (child instanceof ViewGroup && holdsSurface((ViewGroup) child)) return true;
        }
        return false;
    }

    private static boolean reusesFilteredSnapshot() {
        return Build.VERSION.SDK_INT == Build.VERSION_CODES.S;
    }

    private void swapEffect() {
        RenderEffect next = alternateEffect;
        alternateEffect = effect;
        effect = next;
        blur.setRenderEffect(next);
    }

    private static float scaleOf(View view) {
        float scale = 1f;
        View current = view;
        while (current != null) {
            scale *= current.getScaleX();
            ViewParentCompat parent = new ViewParentCompat(current);
            current = parent.parentView;
        }
        return scale == 0f ? 1f : scale;
    }

    private static final class ViewParentCompat {
        final View parentView;
        ViewParentCompat(View view) {
            android.view.ViewParent p = view.getParent();
            parentView = p instanceof View ? (View) p : null;
        }
    }
}
