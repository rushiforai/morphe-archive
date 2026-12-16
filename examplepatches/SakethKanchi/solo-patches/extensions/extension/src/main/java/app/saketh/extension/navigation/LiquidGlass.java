package app.saketh.extension.navigation;

import android.annotation.TargetApi;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.RecordingCanvas;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.Shader;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.view.SurfaceView;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import app.saketh.extension.controls.PatchSettings;

/** Optional glass finish for the floating phone bar. */
public final class LiquidGlass {
    private static final String SETTING = "liquid_glass";

    private LiquidGlass() {}

    public static boolean enabled() {
        return PatchSettings.installed(SETTING) && PatchSettings.preferences().getBoolean(SETTING, true);
    }

    /** Installs the finish on the pill surface without changing any of the tab views. */
    public static void attach(ViewGroup bar, View surface, ViewGroup content) {
        Drawable background = surface.getBackground();
        if (!(background instanceof ColorDrawable) || background instanceof GlassSurface) return;
        assert surface.getParent() == bar && content != bar && content.getParent() == bar.getParent()
                : "The glass must draw a sibling of the bar, not the bar itself";

        GlassSurface glass = new GlassSurface(bar, surface, content, ((ColorDrawable) background).getColor());
        surface.setBackground(glass);
        if (glass.backdrop != null) glass.backdrop.install();
    }

    // Keep ColorDrawable so WebNovel and ThemeHooks can still use setBackgroundColor to set the tint.
    private static final class GlassSurface extends ColorDrawable {
        private final ViewGroup bar;
        private final Backdrop backdrop;
        private final Paint tint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint sheen = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint rim = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF pill = new RectF();
        private final RectF rimBounds = new RectF();

        GlassSurface(ViewGroup bar, View surface, ViewGroup content, int color) {
            super(color);
            this.bar = bar;
            float density = surface.getResources().getDisplayMetrics().density;
            rim.setStyle(Paint.Style.STROKE);
            rim.setStrokeWidth(0.8f * density);
            backdrop = Build.VERSION.SDK_INT >= 31 ? new Backdrop(surface, content, this, density) : null;
        }

        @Override protected void onBoundsChange(Rect bounds) {
            pill.set(bounds);
            if (bounds.isEmpty()) return;
            float inset = rim.getStrokeWidth() / 2f;
            rimBounds.set(pill);
            rimBounds.inset(inset, inset);
            sheen.setShader(new LinearGradient(0, pill.top, 0, pill.centerY(),
                    0x26ffffff, 0x00ffffff, Shader.TileMode.CLAMP));
            rim.setShader(new LinearGradient(0, pill.top, 0, pill.bottom,
                    new int[]{0xbbffffff, 0x30ffffff, 0x22000000}, null, Shader.TileMode.CLAMP));
        }

        @Override public void draw(Canvas canvas) {
            if (!FloatingBar.isActive(bar)) {
                super.draw(canvas);
                return;
            }
            if (pill.isEmpty()) return;
            float radius = Math.min(pill.width(), pill.height()) / 2f;
            boolean blurred = backdrop != null && backdrop.draw(canvas, pill.left, pill.top);
            int color = getColor();
            // Light enough that the blurred page reads through; dark themes need a little more tint for contrast.
            int alpha = blurred ? (Color.luminance(color) < 0.3f ? 0xa0 : 0x8c) : 0xe3;
            tint.setColor((color & 0xffffff) | (alpha << 24));
            canvas.drawRoundRect(pill, radius, radius, tint);
            canvas.drawRoundRect(pill, radius, radius, sheen);
            float rimRadius = radius - rim.getStrokeWidth() / 2f;
            canvas.drawRoundRect(rimBounds, rimRadius, rimRadius, rim);
        }

        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    @TargetApi(31)
    private static final class Backdrop implements View.OnAttachStateChangeListener, ViewTreeObserver.OnPreDrawListener {
        private static final int DOWNSAMPLE = 3;

        private final View surface;
        private final ViewGroup content;
        private final GlassSurface glass;
        private final float blurRadius;
        private final int padding;
        private final Matrix contentToSurface = new Matrix();
        private final RenderNode node = new RenderNode("WebNovel glass backdrop");
        private ViewTreeObserver observer;
        private boolean ready;

        Backdrop(View surface, ViewGroup content, GlassSurface glass, float density) {
            this.surface = surface;
            this.content = content;
            this.glass = glass;
            blurRadius = 12 * density / DOWNSAMPLE;
            padding = (int) Math.ceil(24 * density);
            applyBlur();
        }

        void install() {
            surface.addOnAttachStateChangeListener(this);
            if (surface.isAttachedToWindow()) onViewAttachedToWindow(surface);
        }

        @Override public void onViewAttachedToWindow(View view) {
            if (view.getBackground() != glass) {
                view.removeOnAttachStateChangeListener(this);
                return;
            }
            observer = view.getViewTreeObserver();
            observer.addOnPreDrawListener(this);
        }

        @Override public void onViewDetachedFromWindow(View view) { stop(); }

        private void stop() {
            if (observer != null && observer.isAlive()) observer.removeOnPreDrawListener(this);
            observer = null;
            if (ready) node.discardDisplayList();
            ready = false;
        }

        @Override public boolean onPreDraw() {
            Drawable current = surface.getBackground();
            if (current != glass) {
                // The skin library re-applies @color/bottomBar_color_surface as a new ColorDrawable on every
                // skin or theme change. Take its color and put the glass back.
                if (current instanceof ColorDrawable && !(current instanceof GlassSurface)) {
                    glass.setColor(((ColorDrawable) current).getColor());
                    surface.setBackground(glass);
                } else {
                    stop();
                    surface.removeOnAttachStateChangeListener(this);
                    return true;
                }
            }
            boolean sample = FloatingBar.isActive(glass.bar) && surface.isShown() && surface.isHardwareAccelerated()
                    && surface.getWindowVisibility() == View.VISIBLE && surface.getWidth() > 0 && surface.getHeight() > 0
                    && content.isShown() && !hasSurfaceView(content);
            if (sample) record();
            else if (ready) node.discardDisplayList();
            // The surface display list already refers to this node; only a change of paint path needs invalidation.
            if (sample != ready) {
                ready = sample;
                surface.invalidate();
            }
            return true;
        }

        private void record() {
            int width = (surface.getWidth() + 2 * padding + DOWNSAMPLE - 1) / DOWNSAMPLE;
            int height = (surface.getHeight() + 2 * padding + DOWNSAMPLE - 1) / DOWNSAMPLE;
            contentToSurface.reset();
            content.transformMatrixToGlobal(contentToSurface);
            surface.transformMatrixToLocal(contentToSurface);

            node.setPosition(0, 0, width, height);
            RecordingCanvas recording = node.beginRecording();
            try {
                recording.clipRect(0, 0, width, height);
                // Fill transparent page pixels so sharp content can't show through the blurred copy.
                recording.drawColor(glass.getColor() | Color.BLACK);
                recording.scale(1f / DOWNSAMPLE, 1f / DOWNSAMPLE);
                recording.translate(padding, padding);
                recording.concat(contentToSurface);
                recording.clipRect(0, 0, content.getWidth(), content.getHeight());
                recording.translate(-content.getScrollX(), -content.getScrollY());
                content.draw(recording);
            } finally {
                node.endRecording();
            }
            // Android 12.0 can retain a stale blur after the display list changes.
            if (Build.VERSION.SDK_INT == 31) applyBlur();
        }

        private void applyBlur() {
            node.setRenderEffect(RenderEffect.createBlurEffect(blurRadius, blurRadius, Shader.TileMode.CLAMP));
        }

        boolean draw(Canvas canvas, float left, float top) {
            if (!ready || !canvas.isHardwareAccelerated()) return false;
            int save = canvas.save();
            canvas.translate(left - padding, top - padding);
            canvas.scale(DOWNSAMPLE, DOWNSAMPLE);
            canvas.drawRenderNode(node);
            canvas.restoreToCount(save);
            return true;
        }

        // shortcut: tint over a SurfaceView; use layer-only capture if a main tab needs its pixels blurred.
        // Drawing these into a second RenderNode can move the real surface as well.
        private static boolean hasSurfaceView(View view) {
            if (view.getVisibility() != View.VISIBLE && view.getAnimation() == null) return false;
            if (view instanceof SurfaceView) return true;
            if (view instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) view;
                for (int i = 0, count = group.getChildCount(); i < count; i++) {
                    if (hasSurfaceView(group.getChildAt(i))) return true;
                }
            }
            return false;
        }
    }
}
