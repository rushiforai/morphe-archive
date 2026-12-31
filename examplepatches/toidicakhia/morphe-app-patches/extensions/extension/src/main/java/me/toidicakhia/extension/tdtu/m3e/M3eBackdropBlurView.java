package me.toidicakhia.extension.tdtu.m3e;

import android.annotation.TargetApi;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RecordingCanvas;
import android.graphics.RectF;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.Shader;
import android.os.Build;
import android.view.SurfaceView;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.webkit.WebView;

import java.lang.ref.WeakReference;

/**
 * Hardware-accelerated live frosted-glass backdrop blur surface backed by a sibling source view.
 *
 * <p>On API 31+, {@link Api31BackdropEngine} captures the padded region of the sibling backdrop
 * source underneath this view into a downscaled {@link RenderNode}, applies a GPU
 * {@link RenderEffect} blur, and composites it only when geometry, theme, blur level, or source
 * generation changes (zero idle redraw loop). On API 23–30, it renders a clean translucent frosted
 * glass surface using {@link M3eBlur.BlurSpec#glassAlphaDark} /
 * {@link M3eBlur.BlurSpec#glassAlphaLight}. When blur is {@link M3eBlur#LEVEL_OFF}, the view hides
 * itself ({@link View#GONE}) and discards its display list.
 */
@SuppressWarnings("unused")
public class M3eBackdropBlurView extends View {

    private WeakReference<View> sourceRef;
    private ViewTreeObserver observedTreeObserver;
    private boolean listenersAttached;

    private final ViewTreeObserver.OnPreDrawListener preDrawListener = () -> {
        captureIfDirty();
        return true;
    };

    private final ViewTreeObserver.OnScrollChangedListener scrollChangedListener = () -> {
        if (!isShown()) {
            return;
        }
        View source = getSourceView();
        if (source instanceof M3eBlur.BackdropSourceLayout) {
            ((M3eBlur.BackdropSourceLayout) source).bumpBackdropGeneration();
        } else {
            forceRecapture = true;
        }
    };

    private final int[] selfLoc = new int[2];
    private final int[] srcLoc = new int[2];
    private final RectF drawRect = new RectF();
    private final Path clipPath = new Path();
    private int clipW = -1;
    private int clipH = -1;
    private float clipCornerPx = -1f;

    private final Paint tintPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint sheenPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private LinearGradient sheenShader;
    private int sheenHeight = -1;
    private boolean sheenIsDark;

    private M3eColorScheme scheme;
    private int baseColor;
    private float radiusDp = 32f;
    private boolean withRim = true;

    private boolean isCapturing;
    private boolean hasCapturedNode;
    private boolean forceRecapture;

    private long lastGen = Long.MIN_VALUE;
    private int lastRelX = Integer.MIN_VALUE;
    private int lastRelY = Integer.MIN_VALUE;
    private int lastW = -1;
    private int lastH = -1;
    private String lastLevel;
    private int lastBg;

    // Typed as Object on the outer class so API 23-30 verifiers never resolve RenderNode.
    private Object api31Engine;

    public M3eBackdropBlurView(Context ctx) {
        super(ctx);
        setClickable(false);
        setFocusable(false);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        setWillNotDraw(false);
        tintPaint.setStyle(Paint.Style.FILL);
        rimPaint.setStyle(Paint.Style.STROKE);
        sheenPaint.setStyle(Paint.Style.FILL);
    }

    public void setBackdropSource(View source) {
        View current = getSourceView();
        if (current == source && source != null) {
            if (isAttachedToWindow()) {
                attachListeners();
            }
            requestRefresh();
            return;
        }
        detachListeners();
        sourceRef = source != null ? new WeakReference<>(source) : null;
        resetDirtyState();
        hasCapturedNode = false;
        discardApi31Engine();
        if (isAttachedToWindow()) {
            attachListeners();
        }
        forceRecapture = true;
        requestRefresh();
    }

    public void detachBackdropSource() {
        detachListeners();
        sourceRef = null;
        hasCapturedNode = false;
        forceRecapture = false;
        resetDirtyState();
        discardApi31Engine();
    }

    public void updateStyle(M3eColorScheme scheme, int baseColor, float radiusDp, boolean withRim) {
        this.scheme = scheme;
        this.baseColor = baseColor;
        this.radiusDp = Math.max(0f, radiusDp);
        this.withRim = withRim;
        this.clipCornerPx = -1f;
        this.sheenShader = null;

        M3eBlur.BlurSpec spec = M3eBlur.currentSpec();
        if (M3eBlur.LEVEL_OFF.equals(spec.level)) {
            discardApi31Engine();
            detachListeners();
            hasCapturedNode = false;
            forceRecapture = false;
            resetDirtyState();
            setVisibility(View.GONE);
            return;
        }

        setVisibility(View.VISIBLE);
        if (isAttachedToWindow() && !listenersAttached) {
            attachListeners();
        }
        rebuildPaints(spec);
        rebuildSheenShader(getHeight());
        forceRecapture = true;
        requestRefresh();
    }

    public void requestRefresh() {
        forceRecapture = true;
        View source = getSourceView();
        if (source instanceof M3eBlur.BackdropSourceLayout) {
            ((M3eBlur.BackdropSourceLayout) source).bumpBackdropGeneration();
        }
        if (getVisibility() == View.VISIBLE) {
            invalidate();
        }
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        attachListeners();
        forceRecapture = true;
        if (getVisibility() == View.VISIBLE && getWidth() > 0 && getHeight() > 0) {
            captureIfDirty();
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        detachListeners();
        hasCapturedNode = false;
        forceRecapture = false;
        resetDirtyState();
        discardApi31Engine();
        super.onDetachedFromWindow();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int w = MeasureSpec.getMode(widthMeasureSpec) == MeasureSpec.EXACTLY
                ? MeasureSpec.getSize(widthMeasureSpec) : 0;
        int h = MeasureSpec.getMode(heightMeasureSpec) == MeasureSpec.EXACTLY
                ? MeasureSpec.getSize(heightMeasureSpec) : 0;
        setMeasuredDimension(w, h);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (w != oldw || h != oldh) {
            clipW = -1;
            clipH = -1;
            sheenShader = null;
            rebuildSheenShader(h);
            forceRecapture = true;
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (isCapturing || getVisibility() != View.VISIBLE) {
            return;
        }
        int viewW = getWidth();
        int viewH = getHeight();
        if (viewW <= 0 || viewH <= 0) {
            return;
        }
        M3eBlur.BlurSpec spec = M3eBlur.currentSpec();
        if (M3eBlur.LEVEL_OFF.equals(spec.level)) {
            return;
        }

        boolean isDark = scheme != null && scheme.isDark;
        float cornerPx = dpF(radiusDp);
        drawRect.set(0f, 0f, viewW, viewH);

        if (hasCapturedNode
                && api31Engine != null
                && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                && canvas.isHardwareAccelerated()) {
            ensureClipPath(viewW, viewH, cornerPx);
            int save = canvas.save();
            try {
                canvas.clipPath(clipPath);
                Api31BackdropEngine.draw(api31Engine, canvas, viewW, viewH, dpF(spec.backdropRadiusDp));
            } finally {
                canvas.restoreToCount(save);
            }
        }

        int tintAlpha = hasCapturedNode
                ? (isDark ? spec.backdropTintAlphaDark : spec.backdropTintAlphaLight)
                : (isDark ? spec.glassAlphaDark : spec.glassAlphaLight);
        tintPaint.setColor(M3eColorScheme.withAlpha(baseColor, tintAlpha));
        canvas.drawRoundRect(drawRect, cornerPx, cornerPx, tintPaint);

        if (sheenShader != null) {
            canvas.drawRoundRect(drawRect, cornerPx, cornerPx, sheenPaint);
        }

        if (withRim && scheme != null) {
            float strokePx = Math.max(1f, dpF(0.75f));
            float half = strokePx * 0.5f;
            drawRect.set(half, half, viewW - half, viewH - half);
            float rimCorner = Math.max(0f, cornerPx - half);
            int rimBase = isDark ? Color.WHITE : scheme.outlineVariant;
            int rimAlpha = isDark ? spec.rimAlphaDark : spec.rimAlphaLight;
            rimPaint.setStrokeWidth(strokePx);
            rimPaint.setColor(M3eColorScheme.withAlpha(rimBase, rimAlpha));
            canvas.drawRoundRect(drawRect, rimCorner, rimCorner, rimPaint);
        }
    }

    private void captureIfDirty() {
        if (!isAttachedToWindow() || !isShown() || isCapturing) {
            return;
        }
        int viewW = getWidth();
        int viewH = getHeight();
        if (viewW <= 0 || viewH <= 0) {
            return;
        }
        M3eBlur.BlurSpec spec = M3eBlur.currentSpec();
        if (M3eBlur.LEVEL_OFF.equals(spec.level)) {
            discardApi31Engine();
            detachListeners();
            hasCapturedNode = false;
            forceRecapture = false;
            resetDirtyState();
            setVisibility(View.GONE);
            return;
        }
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || !isHardwareAccelerated()) {
            hasCapturedNode = false;
            forceRecapture = false;
            return;
        }
        View source = getSourceView();
        if (source == null || source.getWidth() <= 0 || source.getHeight() <= 0) {
            return;
        }

        getLocationInWindow(selfLoc);
        source.getLocationInWindow(srcLoc);
        int relX = selfLoc[0] - srcLoc[0];
        int relY = selfLoc[1] - srcLoc[1];

        boolean isDark = scheme != null && scheme.isDark;
        int fallbackBgColor = scheme != null
                ? scheme.background
                : (isDark ? 0xFF141218 : 0xFFFEF7FF);

        long curGen;
        if (source instanceof M3eBlur.BackdropSourceLayout) {
            curGen = ((M3eBlur.BackdropSourceLayout) source).getBackdropGeneration();
        } else {
            curGen = forceRecapture ? (lastGen == Long.MAX_VALUE ? 1L : lastGen + 1L) : lastGen;
        }

        boolean dirty = forceRecapture || M3eBlur.shouldRecaptureBackdrop(
                lastGen, curGen,
                lastRelX, relX,
                lastRelY, relY,
                lastW, viewW,
                lastH, viewH,
                lastLevel, spec.level,
                lastBg, fallbackBgColor
        );
        if (!dirty) {
            return;
        }
        if (containsUnsafeBackdropChild(source)) {
            boolean hadNode = hasCapturedNode;
            hasCapturedNode = false;
            discardApi31Engine();
            lastGen = curGen;
            lastRelX = relX;
            lastRelY = relY;
            lastW = viewW;
            lastH = viewH;
            lastLevel = spec.level;
            lastBg = fallbackBgColor;
            forceRecapture = false;
            if (hadNode) {
                rebuildPaints(spec);
                invalidate();
            }
            return;
        }

        float radiusPx = dpF(spec.backdropRadiusDp);
        isCapturing = true;
        try {
            if (api31Engine == null) {
                api31Engine = Api31BackdropEngine.create();
            }
            Api31BackdropEngine.capture(
                    api31Engine, source, relX, relY, viewW, viewH, radiusPx, fallbackBgColor);
            hasCapturedNode = true;
            lastGen = curGen;
            lastRelX = relX;
            lastRelY = relY;
            lastW = viewW;
            lastH = viewH;
            lastLevel = spec.level;
            lastBg = fallbackBgColor;
            forceRecapture = false;
        } catch (Throwable ignored) {
            hasCapturedNode = false;
            lastGen = curGen;
            lastRelX = relX;
            lastRelY = relY;
            lastW = viewW;
            lastH = viewH;
            lastLevel = spec.level;
            lastBg = fallbackBgColor;
            forceRecapture = false;
        } finally {
            isCapturing = false;
        }
        if (hasCapturedNode) {
            invalidate();
        }
    }

    private void rebuildPaints(M3eBlur.BlurSpec spec) {
        boolean isDark = scheme != null && scheme.isDark;
        int alpha = hasCapturedNode
                ? (isDark ? spec.backdropTintAlphaDark : spec.backdropTintAlphaLight)
                : (isDark ? spec.glassAlphaDark : spec.glassAlphaLight);
        tintPaint.setColor(M3eColorScheme.withAlpha(baseColor, alpha));
        if (withRim && scheme != null) {
            int rimBase = isDark ? Color.WHITE : scheme.outlineVariant;
            int rimAlpha = isDark ? spec.rimAlphaDark : spec.rimAlphaLight;
            rimPaint.setStrokeWidth(Math.max(1f, dpF(0.75f)));
            rimPaint.setColor(M3eColorScheme.withAlpha(rimBase, rimAlpha));
        }
    }

    private void rebuildSheenShader(int height) {
        if (height <= 0) {
            sheenShader = null;
            sheenPaint.setShader(null);
            sheenHeight = -1;
            return;
        }
        boolean isDark = scheme != null && scheme.isDark;
        if (sheenShader != null && sheenHeight == height && sheenIsDark == isDark) {
            return;
        }
        int topAlpha = isDark ? 22 : 38;
        sheenShader = new LinearGradient(
                0f, 0f, 0f, height,
                M3eColorScheme.withAlpha(Color.WHITE, topAlpha),
                0x00FFFFFF,
                Shader.TileMode.CLAMP
        );
        sheenPaint.setShader(sheenShader);
        sheenHeight = height;
        sheenIsDark = isDark;
    }

    private void ensureClipPath(int w, int h, float cornerPx) {
        if (clipW != w || clipH != h || Math.abs(clipCornerPx - cornerPx) > 0.01f) {
            clipPath.reset();
            drawRect.set(0f, 0f, w, h);
            clipPath.addRoundRect(drawRect, cornerPx, cornerPx, Path.Direction.CW);
            clipW = w;
            clipH = h;
            clipCornerPx = cornerPx;
        }
    }

    private void attachListeners() {
        detachListeners();
        if (M3eBlur.LEVEL_OFF.equals(M3eBlur.currentSpec().level)) {
            return;
        }
        View source = getSourceView();
        if (source == null) {
            return;
        }
        ViewTreeObserver vto = source.getViewTreeObserver();
        if (vto != null && vto.isAlive()) {
            vto.addOnPreDrawListener(preDrawListener);
            vto.addOnScrollChangedListener(scrollChangedListener);
            observedTreeObserver = vto;
            listenersAttached = true;
        }
    }

    private void detachListeners() {
        if (!listenersAttached) {
            return;
        }
        try {
            if (observedTreeObserver != null && observedTreeObserver.isAlive()) {
                observedTreeObserver.removeOnPreDrawListener(preDrawListener);
                observedTreeObserver.removeOnScrollChangedListener(scrollChangedListener);
            } else {
                View source = getSourceView();
                if (source != null) {
                    ViewTreeObserver vto = source.getViewTreeObserver();
                    if (vto != null && vto.isAlive()) {
                        vto.removeOnPreDrawListener(preDrawListener);
                        vto.removeOnScrollChangedListener(scrollChangedListener);
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        observedTreeObserver = null;
        listenersAttached = false;
    }

    private void resetDirtyState() {
        lastGen = Long.MIN_VALUE;
        lastRelX = Integer.MIN_VALUE;
        lastRelY = Integer.MIN_VALUE;
        lastW = -1;
        lastH = -1;
        lastLevel = null;
        lastBg = 0;
    }

    private void discardApi31Engine() {
        if (api31Engine != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            try {
                Api31BackdropEngine.discard(api31Engine);
            } catch (Throwable ignored) {
            }
        }
    }

    static boolean containsUnsafeBackdropChild(View root) {
        if (root == null || root.getVisibility() != View.VISIBLE) {
            return false;
        }
        if (root instanceof WebView || root instanceof SurfaceView) {
            return true;
        }
        if (root instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) root;
            for (int i = 0, n = vg.getChildCount(); i < n; i++) {
                if (containsUnsafeBackdropChild(vg.getChildAt(i))) {
                    return true;
                }
            }
        }
        return false;
    }

    private View getSourceView() {
        return sourceRef != null ? sourceRef.get() : null;
    }

    private float dpF(float dp) {
        float density = getContext() != null && getContext().getResources() != null
                ? getContext().getResources().getDisplayMetrics().density
                : 1f;
        return dp * density;
    }

    @TargetApi(Build.VERSION_CODES.S)
    private static final class Api31BackdropEngine {
        private final RenderNode node = new RenderNode("M3eBackdropBlur");

        private Api31BackdropEngine() {
        }

        static Object create() {
            return new Api31BackdropEngine();
        }

        static void capture(
                Object handle,
                View source,
                int relX,
                int relY,
                int viewW,
                int viewH,
                float radiusPx,
                int fallbackBgColor
        ) {
            Api31BackdropEngine engine = (Api31BackdropEngine) handle;
            float downscale = M3eBlur.computeBackdropDownscale(radiusPx);
            int padPx = M3eBlur.computeBackdropPaddingPx(radiusPx);
            int nodeW = Math.max(1, Math.round((viewW + padPx * 2f) / downscale));
            int nodeH = Math.max(1, Math.round((viewH + padPx * 2f) / downscale));

            engine.node.setPosition(0, 0, nodeW, nodeH);
            RecordingCanvas rc = engine.node.beginRecording(nodeW, nodeH);
            try {
                rc.drawColor(fallbackBgColor);
                float inv = 1f / downscale;
                rc.scale(inv, inv);
                rc.translate(-(relX - padPx), -(relY - padPx));
                source.draw(rc);
            } finally {
                engine.node.endRecording();
            }

            if (radiusPx > 0f) {
                float rNode = Math.max(0.5f, radiusPx / downscale);
                engine.node.setRenderEffect(
                        RenderEffect.createBlurEffect(rNode, rNode, Shader.TileMode.CLAMP));
            } else {
                engine.node.setRenderEffect(null);
            }
        }

        static void draw(Object handle, Canvas canvas, int viewW, int viewH, float radiusPx) {
            Api31BackdropEngine engine = (Api31BackdropEngine) handle;
            float downscale = M3eBlur.computeBackdropDownscale(radiusPx);
            int padPx = M3eBlur.computeBackdropPaddingPx(radiusPx);
            int save = canvas.save();
            try {
                canvas.translate(-padPx, -padPx);
                canvas.scale(downscale, downscale);
                canvas.drawRenderNode(engine.node);
            } finally {
                canvas.restoreToCount(save);
            }
        }

        static void discard(Object handle) {
            Api31BackdropEngine engine = (Api31BackdropEngine) handle;
            engine.node.setRenderEffect(null);
            engine.node.discardDisplayList();
        }
    }
}
