package app.voidhack.extension.applemusic.glass;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.RecordingCanvas;
import android.graphics.RectF;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.RuntimeShader;
import android.view.View;
import android.view.ViewGroup;

final class GlassBackdrop implements LiquidGlass.Backdrop {
    private static final float SAMPLE_PADDING_DP = 64f;
    private static final float LENS_PADDING_DP = 28f;

    private final RenderNode source;
    private final View target;
    private final View navigation;
    private final RenderNode surface = new RenderNode("Apple Music glass backdrop");
    private final RenderNode indicatorBody = new RenderNode("Apple Music lens body");
    private final RenderNode indicatorInk = new RenderNode("Apple Music lens ink");
    private final RenderNode indicatorPortal = new RenderNode("Apple Music lens portal");
    private RuntimeShader lensBodyShader;
    private RuntimeShader lensInkShader;
    private RuntimeShader lensDispersionShader;
    private RuntimeShader lensFinishShader;
    private final RuntimeShader surfaceOptics = new RuntimeShader(GlassShaders.REGULAR);
    private final GlassPyramid pyramid;
    private float surfaceWidth;
    private float surfaceHeight;
    private float surfaceCornerRadius;
    private float surfaceParallax;
    private float surfaceEngagement;
    private float surfaceSelX;
    private float surfaceSelY;
    private float surfaceSelW;
    private float surfaceSelH;
    private float surfaceSelAlpha;
    private boolean surfaceDark;
    private final Paint tabInk = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF bar = new RectF();
    private final PorterDuffColorFilter activeDark = new PorterDuffColorFilter(
            LiquidGlass.ACTIVE_DARK, PorterDuff.Mode.SRC_IN);
    private final PorterDuffColorFilter activeLight = new PorterDuffColorFilter(
            LiquidGlass.ACTIVE_LIGHT, PorterDuff.Mode.SRC_IN);
    private int customActiveColor;
    private PorterDuffColorFilter customActiveFilter;
    private final int[] targetLocation = new int[2];
    private final int[] navigationLocation = new int[2];
    private final float density;

    GlassBackdrop(RenderNode source, View target, View navigation) {
        this.source = source;
        pyramid = new GlassPyramid(source);
        this.target = target;
        this.navigation = navigation;
        density = navigation.getResources().getDisplayMetrics().density;
        // Keep backwards-projected ripples inside offscreen glass nodes instead of leaking onto the window.
        surface.setProjectionReceiver(true);
        indicatorBody.setProjectionReceiver(true);
        indicatorInk.setProjectionReceiver(true);
        indicatorPortal.setProjectionReceiver(true);
    }

    @Override public boolean draw(Canvas canvas, RectF bounds, float cornerRadius, boolean dark,
                                  float parallax, float engagement, int opacity) {
        return draw(canvas, bounds, cornerRadius, dark, parallax, engagement, opacity, null, 0f);
    }

    @Override public boolean draw(Canvas canvas, RectF bounds, float cornerRadius, boolean dark,
                                  float parallax, float engagement, int opacity, RectF selection,
                                  float selectionAlpha) {
        if (!canvas.isHardwareAccelerated() || !source.hasDisplayList()) return false;
        int padding = (int) Math.ceil(SAMPLE_PADDING_DP * density);
        recordBackdrop(bounds, cornerRadius, dark, padding, parallax, engagement, selection, selectionAlpha);
        surface.setAlpha(opacity / 255f);
        drawSurface(canvas, bounds, padding);
        return true;
    }

    private void drawSurface(Canvas canvas, RectF bounds, int padding) {
        int save = canvas.save();
        canvas.translate(bounds.left - padding, bounds.top - padding);
        canvas.drawRenderNode(surface);
        canvas.restoreToCount(save);
    }

    private void recordBackdrop(RectF bounds, float cornerRadius, boolean dark, int padding, float parallax,
                                float engagement, RectF selection, float selectionAlpha) {
        float width = bounds.width();
        float height = bounds.height();
        float sizeDp = Math.min(width, height) / density;
        float t = Math.max(0f, Math.min(1f, (sizeDp - 48f) / 112f));
        float texelScale = density / GlassPyramid.BASE_SCALE;
        float faceRadius = (2.0f + 4.5f * t) * texelScale;
        float fillRadius = Math.max(12f, Math.min(28f, 0.45f * sizeDp)) * texelScale;
        float bleedRadius = t > 0f ? Math.min(0.7f * sizeDp, 160f) * 0.25f * texelScale : 0f;
        float shadowRadius = t > 0f ? 8f * texelScale : 0f;
        float maxRadius = Math.max(Math.max(faceRadius, fillRadius), Math.max(bleedRadius, shadowRadius));

        float selX = 0f;
        float selY = 0f;
        float selW = 0f;
        float selH = 0f;
        float selA = 0f;
        if (selection != null && selectionAlpha > 0.001f && !selection.isEmpty()) {
            selX = (selection.centerX() - bounds.centerX()) / density;
            selY = (selection.centerY() - bounds.centerY()) / density;
            selW = selection.width() / density;
            selH = selection.height() / density;
            selA = Math.max(0f, Math.min(1f, selectionAlpha));
        }

        target.getLocationOnScreen(targetLocation);
        navigation.getLocationOnScreen(navigationLocation);
        boolean resized = pyramid.record(surface, (int) Math.ceil(width) + padding * 2, (int) Math.ceil(height) + padding * 2,
                padding - bounds.left - navigationLocation[0] + targetLocation[0],
                padding - bounds.top - navigationLocation[1] + targetLocation[1],
                dark ? Color.BLACK : Color.WHITE, maxRadius,
                target.getWindowToken() != navigation.getWindowToken());
        if (!resized && surfaceWidth == width && surfaceHeight == height && surfaceCornerRadius == cornerRadius
                && surfaceParallax == parallax && surfaceEngagement == engagement && surfaceDark == dark
                && surfaceSelX == selX && surfaceSelY == selY && surfaceSelW == selW
                && surfaceSelH == selH && surfaceSelAlpha == selA) return;

        surfaceWidth = width;
        surfaceHeight = height;
        surfaceCornerRadius = cornerRadius;
        surfaceParallax = parallax;
        surfaceEngagement = engagement;
        surfaceDark = dark;
        surfaceSelX = selX;
        surfaceSelY = selY;
        surfaceSelW = selW;
        surfaceSelH = selH;
        surfaceSelAlpha = selA;
        pyramid.setUniforms(surfaceOptics);
        surfaceOptics.setFloatUniform("extent", width, height);
        surfaceOptics.setFloatUniform("cornerRadius", cornerRadius);
        surfaceOptics.setFloatUniform("center", padding + width / 2f, padding + height / 2f);
        surfaceOptics.setFloatUniform("density", density);
        surfaceOptics.setFloatUniform("dark", dark ? 1f : 0f);
        surfaceOptics.setFloatUniform("light", -0.35f + parallax * 0.45f, -0.85f);
        surfaceOptics.setFloatUniform("interaction", engagement);
        surfaceOptics.setFloatUniform("parallax", parallax * 8f * density);
        surfaceOptics.setFloatUniform("selectionBox", selX, selY, selW, selH);
        surfaceOptics.setFloatUniform("selectionAlpha", selA);
        surface.setRenderEffect(RenderEffect.createRuntimeShaderEffect(surfaceOptics, "atlas"));
    }

    @Override public void drawLens(Canvas canvas, RectF bounds, boolean dark, float press, ViewGroup menu, Paint composite) {
        drawLens(canvas, bounds, dark, press, menu, composite, 0);
    }

    @Override public void drawLens(Canvas canvas, RectF bounds, boolean dark, float press, ViewGroup menu,
                                   Paint composite, int activeColor) {
        if (!canvas.isHardwareAccelerated() || !source.hasDisplayList() || bounds.isEmpty()) return;
        if (lensBodyShader == null) {
            lensBodyShader = new RuntimeShader(GlassShaders.LENS_BODY);
            lensInkShader = new RuntimeShader(GlassShaders.LENS_INK);
            lensDispersionShader = new RuntimeShader(GlassShaders.LENS_DISPERSION);
            lensFinishShader = new RuntimeShader(GlassShaders.LENS_FINISH);
        }
        int padding = (int) Math.ceil(LENS_PADDING_DP * density);
        int width = (int) Math.ceil(bounds.width()) + padding * 2;
        int height = (int) Math.ceil(bounds.height()) + padding * 2;
        float centerX = padding + bounds.width() / 2f;
        float centerY = padding + bounds.height() / 2f;

        // Stages 1 & 2: record live plate (backdrop + glass bar) and run belowGlass + glassBody.
        indicatorBody.setPosition(0, 0, width, height);
        RecordingCanvas recording = indicatorBody.beginRecording();
        recording.drawColor(dark ? Color.BLACK : Color.WHITE);
        recording.translate(padding - bounds.left, padding - bounds.top);
        int background = recording.save();
        recording.translate(targetLocation[0] - navigationLocation[0], targetLocation[1] - navigationLocation[1]);
        recording.drawRenderNode(source);
        recording.restoreToCount(background);
        bar.set(0f, 0f, navigation.getWidth(), navigation.getHeight());
        if (surface.hasDisplayList()) {
            drawSurface(recording, bar, (int) Math.ceil(SAMPLE_PADDING_DP * density));
        }
        indicatorBody.endRecording();

        lensBodyShader.setFloatUniform("extent", bounds.width(), bounds.height());
        lensBodyShader.setFloatUniform("center", centerX, centerY);
        lensBodyShader.setFloatUniform("density", density);
        lensBodyShader.setFloatUniform("lift", press);
        lensBodyShader.setFloatUniform("dark", dark ? 1f : 0f);
        indicatorBody.setRenderEffect(RenderEffect.createRuntimeShaderEffect(lensBodyShader, "plate"));

        // Stage 3: record active-tinted tab menu and run portal warp + ink scale.
        indicatorInk.setPosition(0, 0, width, height);
        RecordingCanvas content = indicatorInk.beginRecording();
        content.translate(padding - bounds.left, padding - bounds.top);
        if (activeColor != 0) {
            if (customActiveFilter == null || customActiveColor != activeColor) {
                customActiveColor = activeColor;
                customActiveFilter = new PorterDuffColorFilter(activeColor, PorterDuff.Mode.SRC_IN);
            }
            tabInk.setColorFilter(customActiveFilter);
        } else {
            tabInk.setColorFilter(dark ? activeDark : activeLight);
        }
        int tabs = content.saveLayer(0f, 0f, navigation.getWidth(), navigation.getHeight(), tabInk);
        float offsetX = menu.getParent() == navigation ? menu.getLeft() : menu.getLeft() - navigation.getLeft();
        float offsetY = menu.getParent() == navigation ? menu.getTop() : menu.getTop() - navigation.getTop();
        content.translate(offsetX, offsetY);
        menu.draw(content);
        content.restoreToCount(tabs);
        indicatorInk.endRecording();

        lensInkShader.setFloatUniform("extent", bounds.width(), bounds.height());
        lensInkShader.setFloatUniform("center", centerX, centerY);
        lensInkShader.setFloatUniform("density", density);
        lensInkShader.setFloatUniform("lift", press);
        indicatorInk.setRenderEffect(RenderEffect.createRuntimeShaderEffect(lensInkShader, "scene"));

        // Stages 4, 5 & 6: compose body + warped ink, then chain chromaticDispersion -> rimHighlight + innerShadow.
        indicatorPortal.setPosition(0, 0, width, height);
        RecordingCanvas portal = indicatorPortal.beginRecording();
        portal.drawRenderNode(indicatorBody);
        portal.drawRenderNode(indicatorInk);
        indicatorPortal.endRecording();

        lensDispersionShader.setFloatUniform("extent", bounds.width(), bounds.height());
        lensDispersionShader.setFloatUniform("center", centerX, centerY);
        lensDispersionShader.setFloatUniform("density", density);
        lensDispersionShader.setFloatUniform("lift", press);

        lensFinishShader.setFloatUniform("extent", bounds.width(), bounds.height());
        lensFinishShader.setFloatUniform("center", centerX, centerY);
        lensFinishShader.setFloatUniform("density", density);
        lensFinishShader.setFloatUniform("lift", press);
        lensFinishShader.setFloatUniform("dark", dark ? 1f : 0f);

        RenderEffect dispersion = RenderEffect.createRuntimeShaderEffect(lensDispersionShader, "previous");
        RenderEffect finish = RenderEffect.createRuntimeShaderEffect(lensFinishShader, "previous");
        indicatorPortal.setRenderEffect(RenderEffect.createChainEffect(finish, dispersion));

        int save = canvas.saveLayer(bounds.left - padding, bounds.top - padding,
                bounds.left - padding + width, bounds.top - padding + height, composite);
        canvas.translate(bounds.left - padding, bounds.top - padding);
        canvas.drawRenderNode(indicatorPortal);
        canvas.restoreToCount(save);
    }

    @Override public void release() {
        surface.discardDisplayList();
        pyramid.release();
        indicatorBody.discardDisplayList();
        indicatorInk.discardDisplayList();
        indicatorPortal.discardDisplayList();
    }
}
