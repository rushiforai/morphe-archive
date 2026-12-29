package app.voidhack.extension.applemusic.glass;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.RenderEffect;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.util.AttributeSet;
import android.view.TextureView;
import android.view.View;
import android.view.ViewTreeObserver;

public final class GlassCollectionButton extends View implements ViewTreeObserver.OnPreDrawListener {
    private final int[] origin = new int[2];
    private final int[] location = new int[2];
    private final Rect visibleBounds = new Rect();
    private View header;
    private View background;
    private View artwork;
    private TextureView motion;
    private float drawnMotionAlpha;
    private View gradient;
    private boolean redrawPending;
    private boolean active;
    private int baseColor;
    private GlassAppearance appearance;

    public GlassCollectionButton(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (Build.VERSION.SDK_INT < 33 || !(getParent() instanceof View button)
                || !(button.getParent() instanceof View row) || !(row.getParent() instanceof View pageHeader)) return;
        header = pageHeader;
        background = LiquidGlass.find(header, "extend_color_background");
        if (background != null) {
            artwork = LiquidGlass.find(header, "collection_header_image_view");
            if (LiquidGlass.find(header, "motion_view") instanceof TextureView texture) motion = texture;
            gradient = LiquidGlass.find(header, "extend_color_gradient");
        }
        getViewTreeObserver().addOnPreDrawListener(this);
        GlassPreferences.track(this);
        updateEffect();
    }

    @Override protected void onDetachedFromWindow() {
        if (header != null) getViewTreeObserver().removeOnPreDrawListener(this);
        header = background = artwork = gradient = null;
        motion = null;
        drawnMotionAlpha = 0f;
        redrawPending = false;
        super.onDetachedFromWindow();
    }

    @Override protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        super.onSizeChanged(width, height, oldWidth, oldHeight);
        updateEffect();
    }

    private int pageColor() {
        for (View view = header; view != null; view = view.getParent() instanceof View parent ? parent : null) {
            if (view.getBackground() instanceof ColorDrawable color && color.getAlpha() == 255) return color.getColor();
        }
        return (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES ? Color.BLACK : Color.WHITE;
    }

    private void updateEffect() {
        if (header == null || getWidth() == 0 || getHeight() == 0) return;
        baseColor = pageColor();
        appearance = GlassPreferences.load(getContext());
        boolean dark = background != null || Color.luminance(baseColor) < 0.5f;
        RenderEffect effect = GlassHaze.effect(getWidth(), getHeight(), 0f, 0f,
                getResources().getDisplayMetrics().density, dark, appearance);
        active = effect != null;
        setRenderEffect(effect);
        invalidate();
    }

    @Override public boolean onPreDraw() {
        if (header == null || !isShown()) return true;
        if (appearance != GlassPreferences.load(getContext()) || baseColor != pageColor()) {
            updateEffect();
        } else if (active && background != null) {
            float alpha = motionAlpha();
            redrawPending |= alpha != drawnMotionAlpha || (alpha > 0f && motion.isDirty())
                    || dirty(background) || dirty(artwork) || dirty(gradient);
            if (redrawPending && getGlobalVisibleRect(visibleBounds)) {
                invalidate();
                redrawPending = false;
            }
        }
        return true;
    }

    private static boolean dirty(View layer) {
        return layer != null && layer.isDirty() && layer.isShown();
    }

    private float motionAlpha() {
        return motion != null && motion.isAvailable() && motion.isShown() ? motion.getAlpha() : 0f;
    }

    @Override protected void onDraw(Canvas canvas) {
        if (!active || !canvas.isHardwareAccelerated()) return;
        canvas.drawColor(baseColor);
        if (background == null) return;
        getLocationInWindow(origin);
        drawLayer(canvas, background);
        drawLayer(canvas, artwork);
        drawnMotionAlpha = motionAlpha();
        if (drawnMotionAlpha > 0f) drawLayer(canvas, motion);
        drawLayer(canvas, gradient);
    }

    private void drawLayer(Canvas canvas, View layer) {
        if (layer == null || !layer.isShown() || layer.getAlpha() == 0f) return;
        layer.getLocationInWindow(location);
        int saved = canvas.save();
        canvas.translate(location[0] - origin[0], location[1] - origin[1]);
        if (canvas.clipRect(0, 0, layer.getWidth(), layer.getHeight())) {
            if (layer.getAlpha() < 1f) canvas.saveLayerAlpha(null, Math.round(255f * layer.getAlpha()));
            layer.draw(canvas);
        }
        canvas.restoreToCount(saved);
    }
}
