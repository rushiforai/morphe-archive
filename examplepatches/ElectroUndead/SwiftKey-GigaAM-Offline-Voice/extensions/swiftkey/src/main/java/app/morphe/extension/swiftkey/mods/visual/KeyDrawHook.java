// Adapted from gusruben/swiftkey-mods, GPL-3.0. See THIRD_PARTY_NOTICES.md.
package app.morphe.extension.swiftkey.mods.visual;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.DrawableContainer;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.util.Log;
import android.view.Gravity;

import app.morphe.extension.swiftkey.mods.theme.ThemeStudioRuntime;
import app.morphe.extension.swiftkey.mods.theme.ThemeStudioEngine;
import app.morphe.extension.swiftkey.mods.settings.ModSettings;

import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Locale;

/**
 * Sits in the draw call of SwiftKey's key drawable (a LayerDrawable: layer 0 is the theme's
 * key background, layer 1 the label), so other patches see each key as it is actually drawn.
 * <p>
 * Every key with the same style shares one theme background Drawable instance, so its bounds
 * belong to whichever key set them last. The patch records each key's background bounds when
 * that key draws, and measures where the theme visibly paints inside them: theme shapes are
 * often a LayerDrawable with inset layers, and image themes (Fluent, for one) use 9-patches
 * with transparent, shadowed margins.
 * <p>
 * Everything runs on the UI thread.
 */
@SuppressWarnings("unused")
public final class KeyDrawHook {
    private static final Paint glassPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint glassEdgePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final java.util.WeakHashMap<android.view.View, Integer> baseCandidateHeights =
            new java.util.WeakHashMap<>();
    private static final java.util.WeakHashMap<android.view.View, Integer> baseSharedHeaderHeights =
            new java.util.WeakHashMap<>();
    private static java.lang.ref.WeakReference<android.view.View> currentCandidateBar =
            new java.lang.ref.WeakReference<>(null);
    private static boolean candidateSizingApplied;
    /** Added to the key drawable class by the patch. */
    public interface KeyDrawable {
        Object patch_getKeyDrawState();

        void patch_setKeyDrawState(Object state);

        /** The stock LayerDrawable draw (every layer in order). */
        void patch_drawLayers(Canvas canvas);
    }

    private static final String TAG = "KeyDrawHook";

    /** Set in {@link #visibleBackground}'s result when the theme paints something there. */
    public static final int VISIBLE = 1;
    /** Set when the geometry came from the key's last draw rather than from its layout. */
    public static final int FROM_DRAW = 2;

    // Rasterised backgrounds are measured at no more than this many pixels.
    private static final int MAX_RASTER_PIXELS = 160 * 160;

    private static boolean loggedError;

    /** Per key drawable. */
    static final class State {
        // As last drawn, in the drawable's own coordinates.
        boolean drawn;
        final Rect bounds = new Rect();
        final Rect background = new Rect();
        Drawable backgroundDrawable;

        // The last shape looked up for the drawn background, so a redraw skips the cache.
        Shape shape;
        Drawable shapeDrawable;
        int shapeWidth, shapeHeight;

        Shape drawnShape() {
            int width = background.width();
            int height = background.height();
            if (shape == null || shapeDrawable != backgroundDrawable || shapeWidth != width || shapeHeight != height) {
                shape = shapeOf(backgroundDrawable, width, height);
                shapeDrawable = backgroundDrawable;
                shapeWidth = width;
                shapeHeight = height;
            }
            return shape;
        }

        // Owned by KeyHintWatermark.
        Drawable hint;
        Object watermark;

        // Cached per-draw pressed state for Liquid Glass v2 colored press tint.
        boolean pressed;

        // Cached per key drawable.
        boolean langChecked;
        int langCheckVersion;
        Drawable langCheckedDrawable;
        String mainLabel;
        boolean space;
        boolean functional;
        boolean numberPad;
        boolean nonKeyStyle;
        Bitmap customIcon;
        ThemeStudioRuntime.KeyIconRule customIconRule;
        int langTextColor;

        // Cached non-key (candidate strip / toolbar) classification so label transforms skip it.
        boolean stripChecked;
        Object stripCallback;
        boolean isStripItem;

        // Cached secondary-hint anchor so scaling grows inward without clipping off the key edge.
        Drawable hintPivotDrawable;
        int hintPivotW;
        int hintPivotH;
        float hintPivotX;
        float hintPivotY;
        float hintTextWidth;
        float hintTextHeight;
        float hintTextSize;
        float hintDrawLeft;
        float hintDrawRight;
        float hintDrawTop;
        float hintDrawBottom;
        boolean hintPivotValid;

        // Cached main-label bounding box so scaling and offsets stay inside the key cell.
        Drawable mainBoxDrawable;
        int mainBoxW;
        int mainBoxH;
        float mainTextWidth;
        float mainTextHeight;
        float mainDrawLeft;
        float mainDrawRight;
        float mainDrawTop;
        float mainDrawBottom;
        boolean mainBoxValid;
    }

    private static final Paint langIconPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private static final Paint contrastLabelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint contrastShadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final HashMap<Integer, PorterDuffColorFilter> contrastFilterCache = new HashMap<>(8);
    private static final RectF langIconDst = new RectF();
    private static final Rect fillIconSrc = new Rect();
    private static final RectF fillIconDst = new RectF();
    private static final Rect seamlessPadRect = new Rect();
    private static final Paint seamlessBorderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final float[] fillIconRadii = new float[8];
    private static final android.graphics.Path fillIconClip = new android.graphics.Path();
    private static final LabelTextProbe langTextProbe = new LabelTextProbe();

    /** Captured key geometry and label from a live keyboard mirror pass. */
    public static final class CapturedKey {
        public final RectF bounds;
        public final String target;
        public final String label;
        public final boolean space;
        public final boolean numberPad;

        CapturedKey(RectF bounds, String target, String label, boolean space, boolean numberPad) {
            this.bounds = bounds;
            this.target = target;
            this.label = label;
            this.space = space;
            this.numberPad = numberPad;
        }
    }

    /** Pixel-exact snapshot of SwiftKey's real keyboard view plus interactive key bounds. */
    public static final class MirrorSnapshot {
        public final Bitmap bitmap;
        public final java.util.List<CapturedKey> keys;

        MirrorSnapshot(Bitmap bitmap, java.util.List<CapturedKey> keys) {
            this.bitmap = bitmap;
            this.keys = keys;
        }
    }

    private static java.util.List<CapturedKey> mirrorCaptureList;
    private static int mirrorCapturePage;
    private static final android.graphics.Matrix mirrorCaptureMatrix = new android.graphics.Matrix();
    private static Bitmap mirrorBitmap;
    private static long lastMirrorNotifyMs;

    /**
     * Renders SwiftKey's live keyboard frame directly into an offscreen bitmap and records
     * every drawn key's exact bounds and label in bitmap pixel coordinates.
     */
    private static void invalidateViewTree(android.view.View v) {
        if (v == null) return;
        v.invalidate();
        if (v instanceof android.view.ViewGroup) {
            android.view.ViewGroup vg = (android.view.ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                invalidateViewTree(vg.getChildAt(i));
            }
        }
    }

    public static MirrorSnapshot captureLiveKeyboard(android.view.View frame, int pageIndex) {
        if (frame == null) return null;
        int w = frame.getWidth();
        int h = frame.getHeight();
        if (w <= 0 || h <= 0 || w > 4096 || h > 4096) return null;
        try {
            if (mirrorBitmap == null || mirrorBitmap.isRecycled()
                    || mirrorBitmap.getWidth() != w || mirrorBitmap.getHeight() != h) {
                mirrorBitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            } else {
                mirrorBitmap.eraseColor(0);
            }
            invalidateViewTree(frame);
            Canvas canvas = new Canvas(mirrorBitmap);
            drawAncestorBackground(frame, canvas);
            java.util.ArrayList<CapturedKey> keys = new java.util.ArrayList<>(64);
            // Prefer SwiftKey's exact normalized key geometry from KeyboardView (works identically
            // on Android 15/16/17 regardless of Canvas.getMatrix() behavior during offscreen draws).
            collectKeysFromRippleView(frame, frame, 0f, 0f, pageIndex, keys);
            boolean usedRipple = keys.size() >= 8;
            if (!usedRipple) {
                keys.clear();
                mirrorCaptureList = keys;
                mirrorCapturePage = pageIndex;
            }
            try {
                frame.draw(canvas);
            } finally {
                mirrorCaptureList = null;
            }
            if (!usedRipple && hasCollapsedKeyBounds(keys)) {
                keys.clear();
                collectKeysFromRippleView(frame, frame, 0f, 0f, pageIndex, keys);
            }
            Log.i(TAG, "captureLiveKeyboard: " + w + "x" + h + " keys=" + keys.size()
                    + " page=" + pageIndex + " src=" + (usedRipple ? "model" : "draw"));
            // Ignore transient mid-reload frames (e.g. 2 keys while SwiftKey rebuilds the theme).
            if (keys.size() < 8) return null;
            return new MirrorSnapshot(mirrorBitmap, keys);
        } catch (Throwable t) {
            mirrorCaptureList = null;
            Log.w(TAG, "captureLiveKeyboard failed", t);
            return null;
        }
    }

    private static boolean hasCollapsedKeyBounds(java.util.List<CapturedKey> keys) {
        if (keys == null || keys.size() < 4) return false;
        int sameOrigin = 0;
        float firstL = keys.get(0).bounds.left;
        float firstT = keys.get(0).bounds.top;
        for (int i = 1; i < keys.size(); i++) {
            RectF r = keys.get(i).bounds;
            if (Math.abs(r.left - firstL) < 2f && Math.abs(r.top - firstT) < 2f) {
                sameOrigin++;
            }
        }
        return sameOrigin >= 3;
    }

    private static void collectKeysFromRippleView(
            android.view.View root, android.view.View v, float ox, float oy,
            int pageIndex, java.util.List<CapturedKey> out) {
        if (v == null || v.getWidth() <= 0 || v.getHeight() <= 0) return;
        if (v instanceof KeyPressRipple.KeyboardView) {
            KeyPressRipple.KeyboardView kv = (KeyPressRipple.KeyboardView) v;
            java.util.List<?> list = kv.patch_getRippleKeys();
            if (list != null && !list.isEmpty()) {
                int vw = v.getWidth();
                int vh = v.getHeight();
                float px = ox + ((v instanceof android.view.ViewGroup && ((android.view.ViewGroup) v).getChildCount() > 0)
                        ? v.getPaddingLeft() : 0f);
                float py = oy + ((v instanceof android.view.ViewGroup && ((android.view.ViewGroup) v).getChildCount() > 0)
                        ? v.getPaddingTop() : 0f);
                for (Object k : list) {
                    RectF area = kv.patch_getRippleKeyArea(k);
                    if (area == null) continue;
                    RectF mapped = new RectF(
                            px + area.left * vw, py + area.top * vh,
                            px + area.right * vw, py + area.bottom * vh);
                    if (mapped.width() < 8f || mapped.height() < 8f) continue;
                    Drawable d = kv.patch_getRippleKeyDrawable(k);
                    State st = stateOf(d, false);
                    boolean isSpace = st != null && st.space;
                    boolean isPad = st != null && st.numberPad;
                    if (isSpace) {
                        out.add(new CapturedKey(mapped, "SwiftKey", "SwiftKey", true, false));
                        continue;
                    }
                    String raw = null;
                    if (d instanceof LayerDrawable && ((LayerDrawable) d).getNumberOfLayers() > 1) {
                        Drawable mainLayer = ((LayerDrawable) d).getDrawable(1);
                        if (mainLayer instanceof StackedLabels) mainLayer = ((StackedLabels) mainLayer).patch_letter();
                        if (mainLayer != null) {
                            langTextProbe.reset();
                            try {
                                mainLayer.draw(langTextProbe);
                                raw = langTextProbe.text;
                            } catch (Throwable ignored) {
                            }
                        }
                    }
                    if ((raw == null || raw.isEmpty()) && st != null && st.mainLabel != null) raw = st.mainLabel;
                    String target = null;
                    if (raw != null && !raw.isEmpty()) {
                        if (isPad) target = ThemeStudioEngine.numberPadLabel(raw);
                        else if (pageIndex != 0 && ThemeStudioEngine.ThemeConfig.isSingleDigit(raw))
                            target = ThemeStudioEngine.ThemeConfig.symbolsDigitLabel(raw);
                        else target = raw;
                    }
                    out.add(new CapturedKey(mapped, target, raw, false, isPad));
                }
                return;
            }
        }
        if (v instanceof android.view.ViewGroup) {
            android.view.ViewGroup vg = (android.view.ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                android.view.View ch = vg.getChildAt(i);
                if (ch.getVisibility() == android.view.View.VISIBLE) {
                    collectKeysFromRippleView(root, ch, ox + ch.getX(), oy + ch.getY(), pageIndex, out);
                }
            }
        }
    }

    private static void rememberFrameFromDrawable(LayerDrawable drawable) {
        Drawable.Callback cb = drawable.getCallback();
        if (!(cb instanceof android.view.View)) return;
        android.view.View v = (android.view.View) cb;
        android.view.View fallbackKv = null;
        for (int depth = 0; depth < 8 && v != null; depth++) {
            String cls = v.getClass().getName();
            if ("com.touchtype.keyboard.view.frames.KeyboardFrame".equals(cls)) {
                ThemeStudioRuntime.rememberLiveKeyboardFrame(v);
                return;
            }
            if (fallbackKv == null && v instanceof KeyPressRipple.KeyboardView) {
                fallbackKv = v;
            }
            android.view.ViewParent p = v.getParent();
            v = p instanceof android.view.View ? (android.view.View) p : null;
        }
        if (fallbackKv != null) ThemeStudioRuntime.rememberLiveKeyboardFrame(fallbackKv);
    }

    private static void drawAncestorBackground(android.view.View frame, Canvas canvas) {
        if (frame.getBackground() != null) return;
        int ox = 0;
        int oy = 0;
        android.view.View cur = frame;
        for (int depth = 0; depth < 6; depth++) {
            ox += cur.getLeft();
            oy += cur.getTop();
            android.view.ViewParent p = cur.getParent();
            if (!(p instanceof android.view.View)) break;
            android.view.View parent = (android.view.View) p;
            Drawable bg = parent.getBackground();
            if (bg != null) {
                int save = canvas.save();
                canvas.translate(-ox, -oy);
                bg.draw(canvas);
                canvas.restoreToCount(save);
                return;
            }
            cur = parent;
        }
    }

    private static void recordCapturedKey(LayerDrawable drawable, State state, Canvas canvas) {
        Rect b = drawable.getBounds();
        if (b.width() < 8 || b.height() < 8) return;
        RectF mapped = new RectF(b);
        canvas.getMatrix(mirrorCaptureMatrix);
        mirrorCaptureMatrix.mapRect(mapped);
        if (mapped.width() < 8f || mapped.height() < 8f) return;
        if (state.space) {
            mirrorCaptureList.add(new CapturedKey(mapped, "SwiftKey", "SwiftKey", true, false));
            return;
        }
        String raw = null;
        if (drawable.getNumberOfLayers() > 1) {
            Drawable mainLayer = drawable.getDrawable(1);
            if (mainLayer instanceof StackedLabels) {
                mainLayer = ((StackedLabels) mainLayer).patch_letter();
            }
            if (mainLayer != null) {
                langTextProbe.reset();
                try {
                    mainLayer.draw(langTextProbe);
                    raw = langTextProbe.text;
                } catch (Throwable ignored) {
                }
            }
        }
        if ((raw == null || raw.isEmpty()) && state.mainLabel != null && !state.mainLabel.isEmpty()) {
            raw = state.mainLabel;
        }
        String target = null;
        if (raw != null && !raw.isEmpty()) {
            if (state.numberPad) {
                target = ThemeStudioEngine.numberPadLabel(raw);
            } else if (mirrorCapturePage != 0 && ThemeStudioEngine.ThemeConfig.isSingleDigit(raw)) {
                target = ThemeStudioEngine.ThemeConfig.symbolsDigitLabel(raw);
            } else {
                target = raw;
            }
        }
        mirrorCaptureList.add(new CapturedKey(mapped, target, raw, false, state.numberPad));
    }

    public static void markSpace(LayerDrawable key, Object style) {
        markKey(key, style, false);
    }

    public static boolean isNumberPadKey(int parsedStyle, float slotWidth) {
        return parsedStyle == 1 && Math.abs(slotWidth - 0.13f) < 0.001f;
    }

    public static void markKey(LayerDrawable key, Object style, boolean numberPad) {
        if (!(style instanceof Enum)) return;
        String name = ((Enum<?>) style).name();
        String upper = name.toUpperCase(Locale.US);
        boolean nonKey = upper.contains("CANDIDATE")
                || upper.contains("PREDICTION")
                || upper.contains("SUGGESTION")
                || upper.contains("TOOLBAR")
                || upper.contains("RIBBON")
                || upper.contains("CLIPBOARD")
                || upper.contains("COMPLETION");
        boolean space = !nonKey && ("SPACE".equals(upper) || "LSSB".equals(upper)
                || "EMPTY_SPACE".equals(upper) || upper.contains("SPACEBAR"));
        boolean functional = !space && (upper.contains("FUNCTION")
                || upper.contains("MODIFIER")
                || upper.contains("ACTION")
                || upper.contains("RETURN")
                || upper.contains("ENTER")
                || upper.contains("DELETE")
                || upper.contains("BACKSPACE")
                || upper.contains("SHIFT")
                || upper.contains("SYMBOL")
                || upper.contains("EMOJI")
                || upper.contains("ALT"));
        if (space || functional || numberPad || nonKey) {
            State state = stateOf(key, true);
            if (state != null) {
                state.space = space;
                state.functional = functional;
                state.numberPad = numberPad;
                if (nonKey) state.nonKeyStyle = true;
            }
        }
    }

    /** Where the theme visibly paints inside a drawable's bounds. Insets are in px. */
    static final class Shape {
        static final Shape INVISIBLE = new Shape(false, 0, 0, 0, 0, null);

        final boolean visible;
        final float left, top, right, bottom;
        /** Corner radii in Path order (x, y pairs from top left, clockwise), or null if unknown. */
        final float[] radii;

        Shape(boolean visible, float left, float top, float right, float bottom, float[] radii) {
            this.visible = visible;
            this.left = left;
            this.top = top;
            this.right = right;
            this.bottom = bottom;
            this.radii = radii;
        }
    }

    /**
     * Replaces the key drawable's draw.
     */
    public static void draw(LayerDrawable drawable, Canvas canvas) {
        try {
            if (drawable.getNumberOfLayers() > 0) {
                State state = stateOf(drawable, true);
                if (state != null) {
                    state.drawn = true;
                    state.bounds.set(drawable.getBounds());
                    Drawable background = drawable.getDrawable(0);
                    state.backgroundDrawable = background;
                    state.pressed = isDrawablePressed(drawable) || isDrawablePressed(background);
                    if (background != null) state.background.set(background.getBounds());
                    if (mirrorCaptureList != null && !isCandidateOrToolbarDrawable(drawable, state)) {
                        recordCapturedKey(drawable, state, canvas);
                    } else if (mirrorCaptureList == null && !isCandidateOrToolbarDrawable(drawable, state)) {
                        if (ThemeStudioRuntime.peekLiveKeyboardFrame() == null) {
                            rememberFrameFromDrawable(drawable);
                        }
                        if (ThemeStudioRuntime.hasMirrorListener()) {
                            long now = android.os.SystemClock.uptimeMillis();
                            if (now - lastMirrorNotifyMs >= 120L) {
                                lastMirrorNotifyMs = now;
                                rememberFrameFromDrawable(drawable);
                                ThemeStudioRuntime.notifyLiveKeyboardDrawn();
                            }
                        }
                    }
                    if (state.space && ThemeStudioRuntime.replaceSpaceBrand()) {
                        drawKeyBackground(drawable, background, state, canvas);
                        ThemeStudioRuntime.KeyIconRule spaceRule = ThemeStudioRuntime.spaceIconRule();
                        Bitmap image = spaceRule != null ? spaceRule.bitmap : null;
                        if (image != null && !image.isRecycled()) {
                            if (spaceRule.fillKey) {
                                drawFillKeyBitmap(drawable, state, image, canvas);
                                if (liquidGlassActive()) {
                                    GlassTilt.onDraw(drawable);
                                    drawLiquidGlass(state, canvas);
                                }
                                if (spaceRule.keepLabel && drawable.getNumberOfLayers() > 1) {
                                    Drawable spaceLabel = drawable.getDrawable(1);
                                    if (spaceLabel != null) {
                                        Integer contrast = ThemeStudioRuntime.resolveRuleLabelColor(spaceRule);
                                        if (contrast != null) {
                                            Rect sb = drawable.getBounds();
                                            drawContrastLayer(spaceLabel, sb, canvas, contrast, true,
                                                    0f, 0f, 1f, sb.exactCenterX(), sb.exactCenterY());
                                        } else {
                                            spaceLabel.draw(canvas);
                                        }
                                    }
                                }
                            } else {
                                if (liquidGlassActive()) {
                                    GlassTilt.onDraw(drawable);
                                    drawLiquidGlass(state, canvas);
                                }
                                Rect box = drawable.getBounds();
                                float scale = Math.min(box.width() * .85f / image.getWidth(),
                                        box.height() * ThemeStudioRuntime.keyIconScale() / image.getHeight());
                                float dx = image.getWidth() * scale / 2, dy = image.getHeight() * scale / 2;
                                float x = box.exactCenterX(), y = box.exactCenterY();
                                langIconDst.set(x - dx, y - dy, x + dx, y + dy);
                                langIconPaint.setColorFilter(spaceRule.tintColor != null
                                        ? new PorterDuffColorFilter(spaceRule.tintColor, PorterDuff.Mode.SRC_IN)
                                        : null);
                                canvas.drawBitmap(image, null, langIconDst, langIconPaint);
                            }
                        } else if (liquidGlassActive()) {
                            GlassTilt.onDraw(drawable);
                            drawLiquidGlass(state, canvas);
                        }
                        return;
                    }

                    if (mirrorCaptureList == null
                            && !ThemeStudioRuntime.hasCapturedLiveFont()
                            && !state.space && !state.numberPad
                            && drawable.getNumberOfLayers() > 1
                            && !isCandidateOrToolbarDrawable(drawable, state)) {
                        probeLiveFontMetrics(drawable);
                    }

                    if (state.hint != null && KeyHintWatermark.drawLayers(drawable, canvas, state)) return;

                    boolean glassEnabled = liquidGlassActive();
                    boolean hasGap = ThemeStudioRuntime.hasKeyGap();
                    boolean hasBgOverride = ThemeStudioRuntime.hasLiveBackgroundOverride();
                    // SwiftKey's "Long-press symbols" switch is the master. Custom layouts can
                    // carry their own hint layer that SwiftKey would still draw, so route those
                    // keys through our label renderer to drop the hint layer as well.
                    boolean stripHints = !hintsVisible() && hasHintLayers(drawable);
                    boolean normalizeStackedHint = hintsVisible() && hasStackedHint(drawable);
                    if ((glassEnabled || hasGap || hasBgOverride || ThemeStudioRuntime.hasLiveLabelTransforms()
                            || stripHints || normalizeStackedHint)
                            && !isCandidateOrToolbarDrawable(drawable, state)) {
                        drawKeyBackground(drawable, background, state, canvas);
                        if (glassEnabled) {
                            GlassTilt.onDraw(drawable);
                            drawLiquidGlass(state, canvas);
                        }
                        if (drawable.getNumberOfLayers() > 1) {
                            drawTransformedLabelLayers(drawable, canvas);
                        }
                        return;
                    }
                    if (isCandidateOrToolbarDrawable(drawable, state)) {
                        boolean isCand = applyTopBarSizingForDrawable(drawable);
                        if (isCand && isCandidateWordHost(drawable)) {
                            drawCandidateWordDrawable(drawable, canvas, glassEnabled);
                            return;
                        }
                        if (glassEnabled && ModSettings.glassStripPills()) {
                            drawCandidateGlassPill(drawable, canvas);
                        }
                    }
                }
            }
        } catch (Throwable t) {
            if (!loggedError) {
                loggedError = true;
                Log.e(TAG, "Key draw hook failed, drawing stock", t);
            }
        }
        ((KeyDrawable) drawable).patch_drawLayers(canvas);
    }

    /**
     * Draws layer 0 (key background), adjusting its bounds when Theme Studio's live key gap
     * override is non-zero. Works uniformly across vector and 9-patch themes without distorting
     * corners, and clips to the key cell when expanding (negative gap) so neighbors never overlap.
     */
    static void drawKeyBackground(LayerDrawable drawable, Drawable background, State state, Canvas canvas) {
        if (background == null) return;
        float gapH = ThemeStudioRuntime.keyGapH();
        float gapV = ThemeStudioRuntime.keyGapV();
        boolean seamless = ThemeStudioRuntime.isSeamlessForced();
        boolean glass = liquidGlassActive();
        Integer tintColor = ThemeStudioRuntime.liveKeyTintColor(state != null && state.functional);

        boolean needBounds = (gapH != 0f || gapV != 0f || seamless);
        boolean needTint = tintColor != null;
        if (!glass && !needBounds && !needTint) {
            background.draw(canvas);
            return;
        }
        Rect orig = background.getBounds();
        Rect cell = drawable.getBounds();
        int w = orig.width();
        int h = orig.height();
        int savedL = orig.left, savedT = orig.top, savedR = orig.right, savedB = orig.bottom;
        int l = savedL, t = savedT, r = savedR, b = savedB;
        boolean clipToCell = false;

        if (needBounds && w > 4 && h > 4) {
            if (seamless && cell.width() > 4 && cell.height() > 4) {
                // Stretch 9-patch / vector key background past its baked outer bevel/border/padding
                // and clip strictly to the full cell so adjacent keys fuse seamlessly with zero seams.
                seamlessPadRect.setEmpty();
                background.getPadding(seamlessPadRect);
                int padExtra = Math.max(4, Math.round(4f * GLASS_DP));
                int extraX = Math.max(Math.round(8f * GLASS_DP), Math.round(cell.width() * 0.24f));
                int extraY = Math.max(Math.round(8f * GLASS_DP), Math.round(cell.height() * 0.26f));
                int expandL = Math.max(extraX, seamlessPadRect.left + padExtra);
                int expandT = Math.max(extraY, seamlessPadRect.top + padExtra);
                int expandR = Math.max(extraX, seamlessPadRect.right + padExtra);
                int expandB = Math.max(extraY, seamlessPadRect.bottom + padExtra);
                l = cell.left - expandL;
                t = cell.top - expandT;
                r = cell.right + expandR;
                b = cell.bottom + expandB;
                clipToCell = true;
            } else {
                int dx = Math.round(gapH * GLASS_DP * 0.5f);
                int dy = Math.round(gapV * GLASS_DP * 0.5f);
                int maxDx = Math.max(0, (w - Math.max(12, w / 4)) / 2);
                int maxDy = Math.max(0, (h - Math.max(12, h / 4)) / 2);
                if (dx > maxDx) dx = maxDx;
                if (dy > maxDy) dy = maxDy;
                int minDx = -Math.max(0, w / 4);
                int minDy = -Math.max(0, h / 4);
                if (dx < minDx) dx = minDx;
                if (dy < minDy) dy = minDy;
                l = savedL + dx;
                t = savedT + dy;
                r = savedR - dx;
                b = savedB - dy;
                if (r <= l || b <= t) {
                    l = savedL; t = savedT; r = savedR; b = savedB;
                } else {
                    clipToCell = dx < 0 || dy < 0;
                }
            }
        }

        int save = clipToCell ? canvas.save() : -1;
        if (clipToCell) {
            canvas.clipRect(cell);
        }
        boolean boundsChanged = (l != savedL || t != savedT || r != savedR || b != savedB);
        if (boundsChanged) {
            background.setBounds(l, t, r, b);
            if (state != null) state.background.set(l, t, r, b);
        }
        if (needTint) {
            // Soft SRC_ATOP tint preserves 9-patch shape, rounded corners, and ~28% of original shading/relief.
            int softTint = (0xB8 << 24) | (tintColor & 0x00FFFFFF);
            background.setColorFilter(new PorterDuffColorFilter(softTint, PorterDuff.Mode.SRC_ATOP));
        }
        if (glass) {
            // Skip opaque theme keycap fill so under-key Keys Cafe glow shines through
            // the translucent Liquid Glass capsule drawn right after this.
            if (boundsChanged && state != null) state.background.set(l, t, r, b);
            if (seamless && cell.width() > 4 && cell.height() > 4) {
                Integer borderColor = ThemeStudioRuntime.seamlessBorderColor();
                if (borderColor != null && (borderColor >>> 24) > 0) {
                    seamlessBorderPaint.setStyle(Paint.Style.STROKE);
                    seamlessBorderPaint.setStrokeWidth(Math.max(1f, GLASS_DP * ThemeStudioRuntime.seamlessBorderWidthDp()));
                    seamlessBorderPaint.setColor(borderColor);
                    float half = seamlessBorderPaint.getStrokeWidth() * 0.5f;
                    canvas.drawRect(cell.left + half, cell.top + half, cell.right - half, cell.bottom - half, seamlessBorderPaint);
                }
            }
            if (save >= 0) canvas.restoreToCount(save);
            return;
        }
        try {
            background.draw(canvas);
            if (seamless && cell.width() > 4 && cell.height() > 4) {
                Integer borderColor = ThemeStudioRuntime.seamlessBorderColor();
                if (borderColor != null && (borderColor >>> 24) > 0) {
                    seamlessBorderPaint.setStyle(Paint.Style.STROKE);
                    seamlessBorderPaint.setStrokeWidth(Math.max(1f, GLASS_DP * ThemeStudioRuntime.seamlessBorderWidthDp()));
                    seamlessBorderPaint.setColor(borderColor);
                    float half = seamlessBorderPaint.getStrokeWidth() * 0.5f;
                    canvas.drawRect(cell.left + half, cell.top + half, cell.right - half, cell.bottom - half, seamlessBorderPaint);
                }
            }
        } finally {
            if (needTint) background.setColorFilter(null);
            if (boundsChanged) background.setBounds(savedL, savedT, savedR, savedB);
            if (save >= 0) canvas.restoreToCount(save);
        }
    }

    private static boolean isDrawablePressed(Drawable d) {
        if (d == null) return false;
        int[] st = d.getState();
        if (st == null) return false;
        for (int s : st) {
            if (s == android.R.attr.state_pressed) return true;
        }
        return false;
    }

    /** Liquid glass v2 decorates all themes with translucent AGSL capsules and under-key glow. */
    static boolean liquidGlassActive() {
        return ModSettings.liquidGlassEnabled();
    }

    static void drawLiquidGlass(State state, Canvas canvas) {
        if (state == null || !liquidGlassActive()) return;
        RectF key = new RectF();
        float[] radii = new float[8];
        if (!drawnBackground(state, key, radii, 8f * GLASS_DP)) return;
        if (key.width() < 12f * GLASS_DP || key.height() < 12f * GLASS_DP) return;
        float tint = ModSettings.glassTint();
        boolean seamless = ThemeStudioRuntime.isSeamlessForced();
        boolean hasCustomSeamlessBorder = seamless && ThemeStudioRuntime.seamlessBorderColor() != null;
        float edge = hasCustomSeamlessBorder ? 0f : ModSettings.glassEdge();
        float disp = ModSettings.glassDispersion();
        float thick = ModSettings.glassThickness();
        float depth = ModSettings.glassDepth();
        float backdrop = ModSettings.glassBackdrop();
        float w = key.width();
        float h = key.height();
        float tiltX = GlassTilt.x();
        float tiltY = GlassTilt.y();
        float capsuleR = seamless ? 0f : Math.max(radii[0], 8f * GLASS_DP);
        boolean cafeOn = KeysCafeEffects.isPatchEnabled() && ModSettings.keysCafeEnabled();
        float pressStrength = state.pressed ? 1f : 0f;
        int pressColor = cafeOn ? KeysCafeEffects.lastTapColor() : 0xFF38BDF8;
        boolean darkTheme = resolveGlassDarkTheme(state);

        // Android 13+ hardware canvas: AGSL SDF glass capsule with crisp rim-light.
        if (LiquidGlassShader.drawCapsule(canvas, key, capsuleR, GLASS_DP,
                tiltX, tiltY, tint, edge, disp, thick, depth, backdrop, pressStrength, pressColor, darkTheme)) {
            return;
        }

        // Fallback for Android 8-12 or software/preview canvases: translucent frosted capsule.
        int save = canvas.save();
        android.graphics.Path clip = new android.graphics.Path();
        if (seamless) {
            clip.addRect(key, android.graphics.Path.Direction.CW);
        } else {
            clip.addRoundRect(key, capsuleR, capsuleR, android.graphics.Path.Direction.CW);
        }
        canvas.clipPath(clip);

        // Translucent glass body: dark-blue on dark themes, crystal-white on light themes.
        if (darkTheme) {
            float bodyAlpha = Math.max(48f, Math.min(115f, (66f * Math.max(0.6f, tint) + 28f * backdrop)));
            glassPaint.setShader(new LinearGradient(key.left, key.top, key.left, key.bottom,
                    new int[] { alpha(0x182236, bodyAlpha * 1.15f), alpha(0x0D1322, bodyAlpha * 0.85f) },
                    new float[] { 0f, 1f }, Shader.TileMode.CLAMP));
        } else {
            float bodyAlpha = Math.max(88f, Math.min(138f, (108f * Math.max(0.65f, tint) + 22f * backdrop)));
            glassPaint.setShader(new LinearGradient(key.left, key.top, key.left, key.bottom,
                    new int[] { alpha(0xF5F9FF, bodyAlpha * 1.08f), alpha(0xEBF1FA, bodyAlpha * 0.90f) },
                    new float[] { 0f, 1f }, Shader.TileMode.CLAMP));
        }
        canvas.drawRect(key, glassPaint);

        if (pressStrength > 0f) {
            glassPaint.setShader(null);
            glassPaint.setColor(alpha(pressColor, (darkTheme ? 130f : 96f) * pressStrength));
            canvas.drawRect(key, glassPaint);
        }

        // Tilt-driven specular highlight.
        float sx = key.left + w * (0.28f + 0.35f * tiltX);
        float sy = key.top + h * (0.05f + 0.35f * tiltY);
        glassPaint.setShader(new android.graphics.RadialGradient(sx, sy, Math.max(w, h) * 0.75f,
                alpha(0xFFFFFF, (darkTheme ? 95f : 115f) * edge), 0x00FFFFFF, Shader.TileMode.CLAMP));
        canvas.drawRect(key, glassPaint);

        // Depth: subtle inner shadow toward bottom edge.
        if (depth > 0f) {
            int depthColor = darkTheme ? 0x000814 : 0x64748B;
            float depthAlpha = (darkTheme ? 90f : 42f) * depth;
            glassPaint.setShader(new LinearGradient(key.left, key.bottom, key.left, key.bottom - h * (0.22f + 0.28f * depth),
                    alpha(depthColor, depthAlpha), depthColor & 0x00FFFFFF, Shader.TileMode.CLAMP));
            canvas.drawRect(key, glassPaint);
        }
        glassPaint.setShader(null);
        canvas.restoreToCount(save);

        // Crisp rim-light stroke.
        float stroke = Math.max(1f, GLASS_DP * (0.7f + 0.9f * thick));
        RectF rim = new RectF(key);
        rim.inset(stroke * 0.5f, stroke * 0.5f);
        glassEdgePaint.setStyle(Paint.Style.STROKE);
        glassEdgePaint.setStrokeWidth(stroke);
        if (darkTheme) {
            glassEdgePaint.setShader(new LinearGradient(key.left, key.top, key.right, key.bottom,
                    new int[] { alpha(0xFFFFFF, 195f * edge), alpha(0xFFFFFF, 55f * edge), alpha(0xFFFFFF, 125f * edge) },
                    new float[] { 0f, 0.55f, 1f }, Shader.TileMode.CLAMP));
        } else {
            glassEdgePaint.setShader(new LinearGradient(key.left, key.top, key.right, key.bottom,
                    new int[] { alpha(0xFFFFFF, 210f * edge), alpha(0xCBD5E1, 120f * edge), alpha(0x94A3B8, 135f * edge) },
                    new float[] { 0f, 0.55f, 1f }, Shader.TileMode.CLAMP));
        }
        if (seamless) {
            canvas.drawRect(rim, glassEdgePaint);
        } else {
            canvas.drawRoundRect(rim, capsuleR, capsuleR, glassEdgePaint);
        }
        if (disp > 0f) {
            glassEdgePaint.setStrokeWidth(stroke * 1.4f);
            glassEdgePaint.setShader(new LinearGradient(key.left, key.top, key.right, key.bottom,
                    new int[] { alpha(0x4ECBFF, 130f * disp), 0x00FFFFFF, alpha(0xFF78B5, 130f * disp) },
                    null, Shader.TileMode.CLAMP));
            if (seamless) {
                canvas.drawRect(rim, glassEdgePaint);
            } else {
                canvas.drawRoundRect(rim, capsuleR, capsuleR, glassEdgePaint);
            }
        }
        glassEdgePaint.setShader(null);
    }

    private static boolean resolveGlassDarkTheme(State state) {
        if (state != null) {
            Integer tint = ThemeStudioRuntime.liveKeyTintColor(state.functional);
            if (tint != null && ((tint >>> 24) & 0xFF) >= 96) {
                return isDarkColor(tint);
            }
            if (((state.langTextColor >>> 24) & 0xFF) >= 96) {
                return !isDarkColor(state.langTextColor);
            }
            Integer bgColor = extractDrawableColor(state.backgroundDrawable, 0);
            if (bgColor != null) {
                return isDarkColor(bgColor);
            }
        }
        int uiMode = android.content.res.Resources.getSystem().getConfiguration().uiMode;
        return (uiMode & android.content.res.Configuration.UI_MODE_NIGHT_MASK)
                == android.content.res.Configuration.UI_MODE_NIGHT_YES;
    }

    private static Integer extractDrawableColor(Drawable d, int depth) {
        if (d == null || depth > 4) return null;
        if (d instanceof ColorDrawable) {
            int c = ((ColorDrawable) d).getColor();
            return ((c >>> 24) & 0xFF) >= 96 ? c : null;
        }
        if (d instanceof GradientDrawable) {
            if (android.os.Build.VERSION.SDK_INT >= 24) {
                android.content.res.ColorStateList cs = ((GradientDrawable) d).getColor();
                if (cs != null) {
                    int c = cs.getDefaultColor();
                    if (((c >>> 24) & 0xFF) >= 96) return c;
                }
            }
            return null;
        }
        if (d instanceof DrawableContainer) {
            Drawable cur = d.getCurrent();
            if (cur != null && cur != d) {
                return extractDrawableColor(cur, depth + 1);
            }
        }
        if (d instanceof LayerDrawable) {
            LayerDrawable ld = (LayerDrawable) d;
            for (int i = ld.getNumberOfLayers() - 1; i >= 0; i--) {
                Integer c = extractDrawableColor(ld.getDrawable(i), depth + 1);
                if (c != null) return c;
            }
        }
        return null;
    }

    private static boolean isDarkColor(int argb) {
        int r = (argb >> 16) & 0xFF;
        int g = (argb >> 8) & 0xFF;
        int b = argb & 0xFF;
        return (r * 299 + g * 587 + b * 114) / 1000 < 140;
    }

    private static final float GLASS_DP = android.content.res.Resources.getSystem().getDisplayMetrics().density;

    private static int alpha(int rgb, float a) {
        int v = Math.max(0, Math.min(255, Math.round(a)));
        return (v << 24) | (rgb & 0xFFFFFF);
    }

    public interface StackedLabels {
        Drawable patch_hint();
        Drawable patch_letter();
    }

    /** True when SwiftKey's "Long-press symbols" switch is on. */
    private static boolean hintsVisible() {
        return ModSettings.stockTopTextEnabled() && !ThemeStudioRuntime.hideSecondary();
    }

    private static long refHintThemeSeq = Long.MIN_VALUE;
    private static int refHintLetterKeyHeight = 0;
    private static float refHintTextSize = 0f;
    private static long lastRefHintInvalidateMs = 0L;
    private static final boolean[] hintRefRaisedScratch = new boolean[1];

    static void resetHintNormState() {
        refHintThemeSeq = Long.MIN_VALUE;
        refHintLetterKeyHeight = 0;
        refHintTextSize = 0f;
        lastRefHintInvalidateMs = 0L;
    }

    static boolean isNormalizableHintKey(String mainLabel) {
        if (mainLabel == null || mainLabel.length() != 1) return false;
        char c = mainLabel.charAt(0);
        return Character.isLetter(c) || (c >= '0' && c <= '9') || c == '-';
    }

    static boolean isReferenceLetterKey(String mainLabel) {
        return mainLabel != null && mainLabel.length() == 1 && Character.isLetter(mainLabel.charAt(0));
    }

    static float updateAndComputeHintNormScale(long themeSeq, String mainLabel, int keyHeight,
                                               float hintTextSize, boolean[] refRaisedOut) {
        if (refRaisedOut != null && refRaisedOut.length > 0) refRaisedOut[0] = false;
        if (hintTextSize <= 0f || keyHeight <= 0 || !isNormalizableHintKey(mainLabel)) {
            return 1f;
        }
        if (themeSeq != refHintThemeSeq) {
            refHintThemeSeq = themeSeq;
            refHintLetterKeyHeight = 0;
            refHintTextSize = 0f;
        }
        if (isReferenceLetterKey(mainLabel)) {
            if (refHintLetterKeyHeight == 0 || Math.abs(keyHeight - refHintLetterKeyHeight) > 4) {
                refHintLetterKeyHeight = keyHeight;
                refHintTextSize = hintTextSize;
            } else if (hintTextSize > refHintTextSize + 0.25f) {
                refHintTextSize = hintTextSize;
                if (refRaisedOut != null && refRaisedOut.length > 0) refRaisedOut[0] = true;
            }
        }
        if (refHintTextSize <= 0f || hintTextSize >= refHintTextSize - 0.15f) {
            return 1f;
        }
        return Math.min(1.22f, Math.max(1f, refHintTextSize / hintTextSize));
    }

    private static boolean hasStackedHint(LayerDrawable drawable) {
        if (drawable.getNumberOfLayers() > 1) {
            Drawable first = drawable.getDrawable(1);
            if (first instanceof StackedLabels) {
                try {
                    return ((StackedLabels) first).patch_hint() != null;
                } catch (Throwable ignored) {
                }
            }
        }
        return false;
    }

    private static boolean hasHintLayers(LayerDrawable drawable) {
        int layers = drawable.getNumberOfLayers();
        if (layers > 2) return true;
        if (layers > 1) {
            Drawable first = drawable.getDrawable(1);
            if (first instanceof StackedLabels) {
                try {
                    return ((StackedLabels) first).patch_hint() != null;
                } catch (Throwable ignored) {
                }
            }
        }
        return false;
    }

    /**
     * Single source of truth for live-keyboard label and secondary-hint scaling
     * ({@code fontScalePercent}, {@code secondaryFontScalePercent}, per-key {@code labelScale}
     * and {@code hintScale}). {@code StudioStyle.apply(...)} leaves {@code font_size} in
     * {@code style.json} untouched, so scaling here never double-applies on Tufi or other themes.
     */
    public static void drawTransformedLabelLayers(LayerDrawable drawable, Canvas canvas) {
        int layers = drawable.getNumberOfLayers();
        Rect b = drawable.getBounds();
        float cx = b.exactCenterX();
        float cy = b.exactCenterY();
        float w = b.width();
        float h = b.height();

        float mainScale = ThemeStudioRuntime.fontScale();
        float mainDx = w * ThemeStudioRuntime.mainOffsetX();
        float mainDy = h * ThemeStudioRuntime.mainOffsetY();

        float secScale = ThemeStudioRuntime.secondaryFontScale();
        float secDx = w * ThemeStudioRuntime.secondaryOffsetX();
        float secDy = h * ThemeStudioRuntime.secondaryOffsetY();
        float secOpacity = ThemeStudioRuntime.secondaryOpacity();

        Drawable mainLayer = layers > 1 ? drawable.getDrawable(1) : null;
        Drawable stackedHint = null;
        if (mainLayer instanceof StackedLabels) {
            StackedLabels labels = (StackedLabels) mainLayer;
            stackedHint = labels.patch_hint();
            mainLayer = labels.patch_letter();
        }

        State state = (ThemeStudioRuntime.hasCustomKeyIcons() || ThemeStudioRuntime.hasLabelOverrides()
                || stackedHint != null)
                ? stateOf(drawable, true) : null;
        ThemeStudioRuntime.KeyIconRule matchedRule = null;
        if (mainLayer != null && state != null && !state.nonKeyStyle) {
            matchedRule = resolveCustomKeyIconRule(mainLayer, state, b);
            // Extra guard: a single-character label on a wide non-spacebar pill (e.g. candidate
            // suggestion "Я" or "И" drawn without a KeyboardView callback) must never receive a
            // custom key background image.
            if (matchedRule != null && !state.space && h > 0f && w > h * 1.9f
                    && state.mainLabel != null && state.mainLabel.trim().length() == 1) {
                matchedRule = null;
            }
        }

        // If a custom image is set to "Fill key" or "Bg + text" (center-crop), draw it over the
        // keycap BEFORE the top hint and (when keepLabel is set) the main key text.
        boolean filledKey = false;
        boolean keepLabelOverFill = false;
        Integer fillContrastColor = null;
        if (matchedRule != null && matchedRule.fillKey
                && matchedRule.bitmap != null && !matchedRule.bitmap.isRecycled()) {
            drawFillKeyBitmap(drawable, state, matchedRule.bitmap, canvas);
            filledKey = true;
            keepLabelOverFill = matchedRule.keepLabel;
            fillContrastColor = ThemeStudioRuntime.resolveRuleLabelColor(matchedRule);
        }

        if (stackedHint != null && hintsVisible() && secOpacity > 0.001f) {
            State hintState = state != null ? state : stateOf(drawable, true);
            ensureHintPivot(stackedHint, b, hintState);
            float hPivotX = (hintState != null && hintState.hintPivotValid)
                    ? hintState.hintPivotX : stackedHint.getBounds().exactCenterX();
            float hPivotY = (hintState != null && hintState.hintPivotValid)
                    ? hintState.hintPivotY : stackedHint.getBounds().top;
            float normScale = 1f;
            if (hintState != null && !hintState.space && !hintState.numberPad && hintState.hintPivotValid) {
                hintRefRaisedScratch[0] = false;
                normScale = updateAndComputeHintNormScale(
                        ThemeStudioRuntime.themeSwitchSeq(), hintState.mainLabel,
                        b.height(), hintState.hintTextSize, hintRefRaisedScratch);
                if (hintRefRaisedScratch[0]) {
                    Drawable.Callback cb = drawable.getCallback();
                    if (cb instanceof android.view.View) {
                        long now = android.os.SystemClock.uptimeMillis();
                        if (now - lastRefHintInvalidateMs >= 80L) {
                            lastRefHintInvalidateMs = now;
                            ((android.view.View) cb).postInvalidate();
                        }
                    }
                }
            }
            float keyHintScale = secScale * normScale * (hintState != null ? ThemeStudioRuntime.hintScale(hintState.mainLabel) : 1f);
            float keyHintDx = secDx + (hintState != null ? w * ThemeStudioRuntime.hintOffsetX(hintState.mainLabel) : 0f);
            float keyHintDy = secDy + (hintState != null ? h * ThemeStudioRuntime.hintOffsetY(hintState.mainLabel) : 0f);
            float effSecScaleY = clampHintScaleY(keyHintScale, hintState, b);
            float effSecScaleX = clampHintScaleX(effSecScaleY, hintState, stackedHint.getBounds(), b);
            if (effSecScaleX < effSecScaleY) {
                effSecScaleY = Math.min(effSecScaleY, effSecScaleX / 0.68f);
            }
            if (hintState != null && hintState.hintPivotValid && hintState.hintTextWidth > 0f) {
                keyHintDx = clampOffsetAxis(keyHintDx,
                        hPivotX + (hintState.hintDrawLeft - hPivotX) * effSecScaleX,
                        hPivotX + (hintState.hintDrawRight - hPivotX) * effSecScaleX,
                        b.left + w * 0.02f, b.right - w * 0.02f);
                keyHintDy = clampOffsetAxis(keyHintDy,
                        hPivotY + (hintState.hintDrawTop - hPivotY) * effSecScaleY,
                        hPivotY + (hintState.hintDrawBottom - hPivotY) * effSecScaleY,
                        b.top + h * 0.02f, b.bottom - h * 0.02f);
            }
            if (filledKey && fillContrastColor != null) {
                int hintAlpha = Math.max(1, Math.min(255, Math.round(secOpacity * 225f)));
                int hintColor = (fillContrastColor & 0x00FFFFFF) | (hintAlpha << 24);
                drawContrastLayer(stackedHint, b, canvas, hintColor, true,
                        keyHintDx, keyHintDy, effSecScaleX, effSecScaleY, hPivotX, hPivotY);
            } else if (effSecScaleX == 1f && effSecScaleY == 1f
                    && keyHintDx == 0f && keyHintDy == 0f && secOpacity >= 0.999f) {
                stackedHint.draw(canvas);
            } else {
                int save = secOpacity < 0.999f
                        ? canvas.saveLayerAlpha(b.left, b.top, b.right, b.bottom, Math.round(secOpacity * 255f))
                        : canvas.save();
                try {
                    canvas.clipRect(b);
                    if (keyHintDx != 0f || keyHintDy != 0f) canvas.translate(keyHintDx, keyHintDy);
                    if (effSecScaleX != 1f || effSecScaleY != 1f) {
                        canvas.scale(effSecScaleX, effSecScaleY, hPivotX, hPivotY);
                    }
                    stackedHint.draw(canvas);
                } finally {
                    canvas.restoreToCount(save);
                }
            }
        }
        if (mainLayer != null && (!filledKey || keepLabelOverFill)) {
            boolean replaced = false;
            if (state != null) {
                if (!filledKey && matchedRule != null && matchedRule.bitmap != null && !matchedRule.bitmap.isRecycled()) {
                    replaced = drawFitKeyIcon(drawable, mainLayer, state, matchedRule, canvas, cx, cy, mainScale, mainDx, mainDy);
                }
                if (!replaced) mainScale *= ThemeStudioRuntime.labelScale(state.mainLabel);
                mainDx += w * ThemeStudioRuntime.labelOffsetX(state.mainLabel);
                mainDy += h * ThemeStudioRuntime.labelOffsetY(state.mainLabel);
            }
            if (!replaced) {
                if (mainScale != 1f) {
                    State mainState = state != null ? state : stateOf(drawable, true);
                    ensureMainBox(mainLayer, b, mainState);
                    mainScale = clampMainScale(mainScale, mainState, b);
                }
                if (keepLabelOverFill && fillContrastColor != null) {
                    drawContrastLayer(mainLayer, b, canvas, fillContrastColor, true,
                            mainDx, mainDy, mainScale, mainScale, cx, cy);
                } else if (mainScale != 1f || mainDx != 0f || mainDy != 0f) {
                    int save = canvas.save();
                    canvas.clipRect(b);
                    if (mainDx != 0f || mainDy != 0f) canvas.translate(mainDx, mainDy);
                    if (mainScale != 1f) canvas.scale(mainScale, mainScale, cx, cy);
                    mainLayer.draw(canvas);
                    canvas.restoreToCount(save);
                } else {
                    mainLayer.draw(canvas);
                }
            }
        }

        if (layers > 2 && hintsVisible() && secOpacity > 0.001f) {
            State hintState = state != null ? state : stateOf(drawable, true);
            Drawable firstSec = drawable.getDrawable(2);
            ensureHintPivot(firstSec, b, hintState);
            float hPivotX = (hintState != null && hintState.hintPivotValid) ? hintState.hintPivotX : cx;
            float hPivotY = (hintState != null && hintState.hintPivotValid) ? hintState.hintPivotY : (b.top + h * 0.15f);
            float keyHintScale = secScale * (hintState != null ? ThemeStudioRuntime.hintScale(hintState.mainLabel) : 1f);
            float keyHintDx = secDx + (hintState != null ? w * ThemeStudioRuntime.hintOffsetX(hintState.mainLabel) : 0f);
            float keyHintDy = secDy + (hintState != null ? h * ThemeStudioRuntime.hintOffsetY(hintState.mainLabel) : 0f);
            float effSecScaleY = clampHintScaleY(keyHintScale, hintState, b);
            float effSecScaleX = clampHintScaleX(effSecScaleY, hintState,
                    firstSec != null ? firstSec.getBounds() : b, b);
            if (effSecScaleX < effSecScaleY) {
                effSecScaleY = Math.min(effSecScaleY, effSecScaleX / 0.68f);
            }
            if (hintState != null && hintState.hintPivotValid && hintState.hintTextWidth > 0f) {
                keyHintDx = clampOffsetAxis(keyHintDx,
                        hPivotX + (hintState.hintDrawLeft - hPivotX) * effSecScaleX,
                        hPivotX + (hintState.hintDrawRight - hPivotX) * effSecScaleX,
                        b.left + w * 0.02f, b.right - w * 0.02f);
                keyHintDy = clampOffsetAxis(keyHintDy,
                        hPivotY + (hintState.hintDrawTop - hPivotY) * effSecScaleY,
                        hPivotY + (hintState.hintDrawBottom - hPivotY) * effSecScaleY,
                        b.top + h * 0.02f, b.bottom - h * 0.02f);
            }
            if (filledKey && fillContrastColor != null) {
                int hintAlpha = Math.max(1, Math.min(255, Math.round(secOpacity * 225f)));
                int hintColor = (fillContrastColor & 0x00FFFFFF) | (hintAlpha << 24);
                for (int i = 2; i < layers; i++) {
                    Drawable layer = drawable.getDrawable(i);
                    if (layer != null) {
                        drawContrastLayer(layer, b, canvas, hintColor, true,
                                keyHintDx, keyHintDy, effSecScaleX, effSecScaleY, hPivotX, hPivotY);
                    }
                }
            } else {
                boolean transformSec = (effSecScaleX != 1f || effSecScaleY != 1f
                        || keyHintDx != 0f || keyHintDy != 0f || secOpacity < 0.999f);
                int save = -1;
                if (transformSec) {
                    save = secOpacity < 0.999f
                            ? canvas.saveLayerAlpha(b.left, b.top, b.right, b.bottom, Math.round(secOpacity * 255f))
                            : canvas.save();
                    canvas.clipRect(b);
                    if (keyHintDx != 0f || keyHintDy != 0f) canvas.translate(keyHintDx, keyHintDy);
                    if (effSecScaleX != 1f || effSecScaleY != 1f) {
                        canvas.scale(effSecScaleX, effSecScaleY, hPivotX, hPivotY);
                    }
                }
                for (int i = 2; i < layers; i++) {
                    Drawable layer = drawable.getDrawable(i);
                    if (layer != null) layer.draw(canvas);
                }
                if (save >= 0) canvas.restoreToCount(save);
            }
        }
    }

    private static void ensureHintPivot(Drawable hintLayer, Rect keyBounds, State state) {
        if (hintLayer == null || keyBounds == null || state == null) return;
        int kw = keyBounds.width();
        int kh = keyBounds.height();
        if (kw <= 0 || kh <= 0) return;
        if (state.hintPivotValid && state.hintPivotDrawable == hintLayer
                && state.hintPivotW == kw && state.hintPivotH == kh) {
            return;
        }
        state.hintPivotDrawable = hintLayer;
        state.hintPivotW = kw;
        state.hintPivotH = kh;
        state.hintTextWidth = 0f;
        state.hintTextHeight = 0f;
        state.hintTextSize = 0f;
        Rect hb = hintLayer.getBounds();
        Rect ref = (hb != null && !hb.isEmpty()) ? hb : keyBounds;
        langTextProbe.reset();
        try {
            hintLayer.draw(langTextProbe);
        } catch (Throwable ignored) {
        }
        if (langTextProbe.hasPos) {
            float leftGap = langTextProbe.drawLeft - ref.left;
            float rightGap = ref.right - langTextProbe.drawRight;
            float tw = Math.max(1f, langTextProbe.drawRight - langTextProbe.drawLeft);
            float th = Math.max(1f, langTextProbe.drawBottom - langTextProbe.drawTop);
            float tol = ref.width() * 0.08f;
            if (rightGap < leftGap - tol) {
                state.hintPivotX = langTextProbe.drawRight;
            } else if (leftGap < rightGap - tol) {
                state.hintPivotX = langTextProbe.drawLeft;
            } else {
                state.hintPivotX = (langTextProbe.drawLeft + langTextProbe.drawRight) * 0.5f;
            }
            state.hintPivotY = langTextProbe.drawTop;
            state.hintTextWidth = tw;
            state.hintTextHeight = th;
            state.hintTextSize = langTextProbe.textSize;
            state.hintDrawLeft = langTextProbe.drawLeft;
            state.hintDrawRight = langTextProbe.drawRight;
            state.hintDrawTop = langTextProbe.drawTop;
            state.hintDrawBottom = langTextProbe.drawBottom;
        } else {
            state.hintPivotX = ref.exactCenterX();
            state.hintPivotY = ref.top + ref.height() * 0.25f;
        }
        state.hintPivotValid = true;
    }

    private static void ensureMainBox(Drawable mainLayer, Rect keyBounds, State state) {
        if (mainLayer == null || keyBounds == null || state == null) return;
        int kw = keyBounds.width();
        int kh = keyBounds.height();
        if (kw <= 0 || kh <= 0) return;
        if (state.mainBoxValid && state.mainBoxDrawable == mainLayer
                && state.mainBoxW == kw && state.mainBoxH == kh) {
            return;
        }
        state.mainBoxDrawable = mainLayer;
        state.mainBoxW = kw;
        state.mainBoxH = kh;
        state.mainTextWidth = 0f;
        state.mainTextHeight = 0f;
        langTextProbe.reset();
        try {
            mainLayer.draw(langTextProbe);
        } catch (Throwable ignored) {
        }
        if (langTextProbe.hasPos) {
            state.mainTextWidth = Math.max(1f, langTextProbe.drawRight - langTextProbe.drawLeft);
            state.mainTextHeight = Math.max(1f, langTextProbe.drawBottom - langTextProbe.drawTop);
            state.mainDrawLeft = langTextProbe.drawLeft;
            state.mainDrawRight = langTextProbe.drawRight;
            state.mainDrawTop = langTextProbe.drawTop;
            state.mainDrawBottom = langTextProbe.drawBottom;
        }
        state.mainBoxValid = true;
    }

    private static float clampMainScale(float mainScale, State state, Rect keyBounds) {
        if (state == null || !state.mainBoxValid || state.mainTextWidth <= 0f || state.mainTextHeight <= 0f) {
            return Math.min(mainScale, 1.0f);
        }
        if (mainScale <= 1f || keyBounds == null || keyBounds.width() <= 0 || keyBounds.height() <= 0) {
            return mainScale;
        }
        // mainTextWidth/Height are measured from actual glyph ink bounds (Paint.getTextBounds).
        float maxW = keyBounds.width() * 0.94f;
        float maxH = keyBounds.height() * 0.92f;
        float capW = state.mainTextWidth * mainScale > maxW
                ? Math.max(1f, maxW / state.mainTextWidth) : mainScale;
        float capH = state.mainTextHeight * mainScale > maxH
                ? Math.max(1f, maxH / state.mainTextHeight) : mainScale;
        return Math.min(mainScale, Math.min(capW, capH));
    }

    private static float clampHintScaleY(float secScale, State state, Rect keyBounds) {
        if (state == null || !state.hintPivotValid || (state.hintTextHeight <= 0f && state.hintTextWidth <= 0f)) {
            return Math.min(secScale, 1.0f);
        }
        if (secScale <= 1f || state.hintTextHeight <= 0f) return secScale;
        if (keyBounds == null || keyBounds.height() <= 0) return secScale;
        float maxH = keyBounds.height() * 0.42f;
        if (state.hintTextHeight * secScale > maxH) {
            return Math.max(1f, maxH / state.hintTextHeight);
        }
        return secScale;
    }

    private static float clampHintScaleX(float secScale, State state, Rect hintBounds, Rect keyBounds) {
        if (state == null || !state.hintPivotValid || (state.hintTextHeight <= 0f && state.hintTextWidth <= 0f)) {
            return Math.min(secScale, 1.0f);
        }
        if (secScale <= 1f || state.hintTextWidth <= 0f) return secScale;
        Rect ref = (hintBounds != null && !hintBounds.isEmpty()) ? hintBounds : keyBounds;
        if (ref == null || ref.width() <= 0) return secScale;
        float maxW = ref.width() * 0.92f;
        if (state.hintTextWidth * secScale > maxW) {
            return Math.max(1f, maxW / state.hintTextWidth);
        }
        return secScale;
    }

    static float clampOffsetAxis(float delta, float itemMin, float itemMax, float boundMin, float boundMax) {
        float minDelta = boundMin - itemMin;
        float maxDelta = boundMax - itemMax;
        if (minDelta > maxDelta) {
            if (delta < maxDelta) return maxDelta;
            if (delta > minDelta) return minDelta;
            return delta;
        }
        if (delta < minDelta) return minDelta;
        if (delta > maxDelta) return maxDelta;
        return delta;
    }

    /**
     * Returns true when this drawable is hosted by the prediction/candidate strip or toolbar
     * rather than a keyboard key, so Theme Studio font scale, offsets, and custom key images
     * never leak into the suggestion bar or toolbar.
     */
    private static boolean isCandidateOrToolbarDrawable(LayerDrawable drawable, State state) {
        if (state != null && state.nonKeyStyle) return true;
        if (state != null && state.hint != null) return false;
        Drawable.Callback cb = drawable.getCallback();
        if (state != null && state.stripChecked && state.stripCallback == cb) {
            return state.isStripItem;
        }
        boolean strip = false;
        if (cb instanceof android.view.View) {
            android.view.View v = (android.view.View) cb;
            boolean sawKeyboard = false;
            int depth = 0;
            while (v != null && depth < 12) {
                if (v instanceof KeyPressRipple.KeyboardView) {
                    sawKeyboard = true;
                    break;
                }
                String cls = v.getClass().getName().toLowerCase(Locale.US);
                if (cls.contains("candidate") || cls.contains("prediction") || cls.contains("suggestion")
                        || cls.contains("toolbar") || cls.contains("ribbon") || cls.contains("completion")) {
                    strip = true;
                    break;
                }
                if (cls.equals("com.touchtype.keyboard.view.frames.keyboardframe")
                        || (cls.contains("keyboard") && !cls.contains("candidate")
                        && !cls.contains("toolbar") && !cls.contains("ribbon") && !cls.contains("strip"))) {
                    sawKeyboard = true;
                    break;
                }
                int id = v.getId();
                if (id != android.view.View.NO_ID) {
                    try {
                        String entry = v.getResources().getResourceEntryName(id).toLowerCase(Locale.US);
                        if (entry.contains("candidate") || entry.contains("prediction")
                                || entry.contains("suggestion") || entry.contains("toolbar")
                                || entry.contains("ribbon") || entry.contains("strip")
                                || entry.contains("completion")) {
                            strip = true;
                            break;
                        }
                    } catch (Throwable ignored) {
                    }
                }
                android.view.ViewParent p = v.getParent();
                v = p instanceof android.view.View ? (android.view.View) p : null;
                depth++;
            }
            if (!strip && !sawKeyboard) {
                strip = true;
            }
        }
        if (state != null) {
            state.stripChecked = true;
            state.stripCallback = cb;
            state.isStripItem = strip;
        }
        return strip;
    }

    /**
     * Applies candidate strip height/font scaling or toolbar sizing to the host view of a strip
     * drawable. Returns true if the drawable belongs to the candidate/prediction strip.
     */
    private static boolean applyTopBarSizingForDrawable(LayerDrawable drawable) {
        Drawable.Callback cb = drawable.getCallback();
        if (!(cb instanceof android.view.View)) return false;
        android.view.View host = (android.view.View) cb;
        android.view.View candidateBar = null;
        android.view.View toolbarView = null;
        android.view.View cur = host;
        for (int depth = 0; depth < 8 && cur != null; depth++) {
            String cls = cur.getClass().getName().toLowerCase(Locale.US);
            String entry = "";
            int id = cur.getId();
            if (id != android.view.View.NO_ID) {
                try {
                    entry = cur.getResources().getResourceEntryName(id).toLowerCase(Locale.US);
                } catch (Throwable ignored) {
                }
            }
            if (toolbarView == null && (cls.contains("toolbar") || cls.contains("ribbon")
                    || entry.contains("toolbar") || entry.contains("ribbon"))) {
                toolbarView = cur;
            }
            if (cls.contains("candidate") || cls.contains("prediction")
                    || cls.contains("suggestion") || cls.contains("completion")
                    || entry.contains("candidate") || entry.contains("prediction")
                    || entry.contains("suggestion") || entry.contains("completion")) {
                candidateBar = cur;
            }
            android.view.ViewParent p = cur.getParent();
            cur = p instanceof android.view.View ? (android.view.View) p : null;
        }

        if (candidateBar != null) {
            currentCandidateBar = new java.lang.ref.WeakReference<>(candidateBar);
            applyCandidateBarState(candidateBar, host);
            return true;
        }
        if (toolbarView != null && (ModSettings.toolbarHeightScale() != 1f
                || ModSettings.toolbarIconSizeScale() != 1f)) {
            app.morphe.extension.swiftkey.ToolbarHooks.applySizing(toolbarView);
        }
        return false;
    }

    private static final java.util.WeakHashMap<android.view.View, Boolean> candidateListenersAttached =
            new java.util.WeakHashMap<>();
    private static final java.util.WeakHashMap<android.view.View, Boolean> ribbonFrameGuardsAttached =
            new java.util.WeakHashMap<>();
    private static final java.util.WeakHashMap<android.view.View, Boolean> tapTouchForwardersAttached =
            new java.util.WeakHashMap<>();
    private static final java.util.WeakHashMap<android.view.View, Integer> baseEndContainerWidths =
            new java.util.WeakHashMap<>();
    private static final java.util.WeakHashMap<android.view.View, String> lastAdaptiveSignature =
            new java.util.WeakHashMap<>();
    private static final java.util.WeakHashMap<android.view.View, Boolean> collapsedEmptyCandidateSlots =
            new java.util.WeakHashMap<>();
    private static final java.util.WeakHashMap<android.view.View, CandidateProbeCache> candidateProbeCaches =
            new java.util.WeakHashMap<>();
    private static final LabelTextProbe candTextProbe = new LabelTextProbe();
    private static final android.graphics.Paint candidateMeasurePaint = new android.graphics.Paint();
    static {
        candidateMeasurePaint.setTextSize(50f);
    }

    private static final class CandidateProbeCache {
        String word;
        int boundsW;
        int boundsH;
        long themeSeq;
        boolean valid;
        float left;
        float right;
        float top;
        float bottom;
    }

    private static void drawCandidateGlassPill(LayerDrawable drawable, Canvas canvas) {
        Rect sb = drawable.getBounds();
        if (sb.width() <= 16 || sb.height() <= 12) return;
        RectF pill = new RectF(sb.left + GLASS_DP * 3f, sb.top + GLASS_DP * 3f,
                sb.right - GLASS_DP * 3f, sb.bottom - GLASS_DP * 3f);
        float pr = pill.height() * 0.48f;
        if (!LiquidGlassShader.drawCapsule(canvas, pill, pr, GLASS_DP,
                GlassTilt.x(), GlassTilt.y(),
                ModSettings.glassTint() * 0.75f, ModSettings.glassEdge() * 0.85f,
                ModSettings.glassDispersion() * 0.5f, ModSettings.glassThickness(),
                ModSettings.glassDepth(), ModSettings.glassBackdrop() * 0.6f, 0f, 0xFF38BDF8)) {
            glassPaint.setShader(null);
            glassPaint.setColor(alpha(0x141C2E, 72f));
            canvas.drawRoundRect(pill, pr, pr, glassPaint);
            glassEdgePaint.setStyle(Paint.Style.STROKE);
            glassEdgePaint.setStrokeWidth(Math.max(1f, GLASS_DP * 0.9f));
            glassEdgePaint.setColor(alpha(0xFFFFFF, 110f * ModSettings.glassEdge()));
            canvas.drawRoundRect(pill, pr, pr, glassEdgePaint);
        }
    }

    /** Returns true only for actual candidate word buttons inside the central candidate row. */
    private static boolean isCandidateWordHost(LayerDrawable drawable) {
        if (drawable == null || drawable.getNumberOfLayers() < 2) return false;
        Drawable.Callback cb = drawable.getCallback();
        if (!(cb instanceof android.widget.TextView)) return false;
        android.view.View v = (android.view.View) cb;
        android.view.ViewParent parent = v.getParent();
        if (!(parent instanceof android.widget.LinearLayout)) return false;
        int pw = ((android.view.View) parent).getWidth();
        if (pw > 0 && pw < Math.round(140f * GLASS_DP)) return false;
        return !extractCandidateWord(v).isEmpty();
    }

    /**
     * Draws a candidate word button with its background pill strictly at 1.0x inside slot bounds
     * (so pills never overlap the chevron or clip past screen edges on any device/width) while
     * scaling ONLY the text layer (layers 1..N-1) clamped against the exact probed ink bounds of
     * the user's real theme/custom font.
     */
    private static void drawCandidateWordDrawable(
            LayerDrawable drawable, Canvas canvas, boolean glassEnabled) {
        int layers = drawable.getNumberOfLayers();
        Rect sb = drawable.getBounds();
        // 1. Background layer (pill/highlight) ALWAYS drawn at exact 1.0x slot bounds.
        Drawable bg = layers > 0 ? drawable.getDrawable(0) : null;
        if (bg != null) {
            bg.draw(canvas);
        }
        if (glassEnabled && ModSettings.glassStripPills()) {
            drawCandidateGlassPill(drawable, canvas);
        }
        if (layers <= 1 || sb.width() <= 4 || sb.height() <= 4) {
            return;
        }

        android.view.View host = drawable.getCallback() instanceof android.view.View
                ? (android.view.View) drawable.getCallback() : null;
        String word = extractCandidateWord(host);
        long seq = ThemeStudioRuntime.themeSwitchSeq();
        CandidateProbeCache cache = host != null ? candidateProbeCaches.get(host) : null;
        boolean needProbe = cache == null
                || cache.boundsW != sb.width()
                || cache.boundsH != sb.height()
                || cache.themeSeq != seq
                || !word.equals(cache.word);

        float prevProbedW = (cache != null && cache.valid) ? (cache.right - cache.left) : -1f;
        if (needProbe) {
            candTextProbe.reset();
            try {
                for (int i = 1; i < layers; i++) {
                    Drawable layer = drawable.getDrawable(i);
                    if (layer != null) layer.draw(candTextProbe);
                }
            } catch (Throwable ignored) {
            }
            if (cache == null) {
                cache = new CandidateProbeCache();
                if (host != null) candidateProbeCaches.put(host, cache);
            }
            cache.word = word;
            cache.boundsW = sb.width();
            cache.boundsH = sb.height();
            cache.themeSeq = seq;
            cache.valid = candTextProbe.hasPos && (candTextProbe.drawRight - candTextProbe.drawLeft) > 1f;
            cache.left = candTextProbe.drawLeft;
            cache.right = candTextProbe.drawRight;
            cache.top = candTextProbe.drawTop;
            cache.bottom = candTextProbe.drawBottom;

            // If real custom-font ink width differs noticeably from prior estimate, trigger a
            // one-shot adaptive rebalance on the candidate row so long words can borrow width.
            if (cache.valid && host != null && host.getParent() instanceof android.widget.LinearLayout) {
                float newW = cache.right - cache.left;
                if (prevProbedW <= 0f || Math.abs(newW - prevProbedW) > 12f) {
                    android.widget.LinearLayout wordRow = (android.widget.LinearLayout) host.getParent();
                    android.view.View bar = currentCandidateBar.get();
                    if (bar instanceof android.view.ViewGroup) {
                        lastAdaptiveSignature.remove(wordRow);
                        wordRow.post(() -> applyAdaptiveCandidateLayout((android.view.ViewGroup) bar, wordRow));
                    }
                }
            }
        }

        float visibleSlotH = sb.height();
        if (host != null && host.getParent() instanceof android.view.View) {
            android.view.ViewParent gp = host.getParent().getParent();
            if (gp instanceof android.view.View) {
                int containerH = ((android.view.View) gp).getHeight();
                if (containerH > 4 && containerH < visibleSlotH) {
                    visibleSlotH = containerH;
                }
            }
        }

        float reqScale = ModSettings.candidateFontSizeScale();
        float drawnW = (cache != null && cache.valid) ? (cache.right - cache.left) : 0f;
        float drawnH = (cache != null && cache.valid) ? (cache.bottom - cache.top) : 0f;
        float safeScale = computeSafeCandidateTextScale(
                reqScale, sb.width(), visibleSlotH, drawnW, drawnH, GLASS_DP);

        float textCx = (cache != null && cache.valid)
                ? (cache.left + cache.right) * 0.5f : sb.exactCenterX();
        float textCy = (cache != null && cache.valid)
                ? (cache.top + cache.bottom) * 0.5f : sb.exactCenterY();
        float dx = 0f;
        float dy = 0f;
        if (cache != null && cache.valid) {
            float halfMarginX = Math.max(5f * GLASS_DP, sb.width() * 0.025f);
            float halfScaledW = drawnW * safeScale * 0.5f;
            float minCx = sb.left + halfMarginX + halfScaledW;
            float maxCx = sb.right - halfMarginX - halfScaledW;
            float targetCx = (minCx <= maxCx)
                    ? Math.max(minCx, Math.min(maxCx, textCx))
                    : sb.exactCenterX();
            dx = targetCx - textCx;

            float halfMarginY = Math.max(2f * GLASS_DP, visibleSlotH * 0.03f);
            float visTop = sb.exactCenterY() - visibleSlotH * 0.5f;
            float visBot = sb.exactCenterY() + visibleSlotH * 0.5f;
            float halfScaledH = drawnH * safeScale * 0.5f;
            float minCy = visTop + halfMarginY + halfScaledH;
            float maxCy = visBot - halfMarginY - halfScaledH;
            float targetCy = (minCy <= maxCy)
                    ? Math.max(minCy, Math.min(maxCy, textCy))
                    : sb.exactCenterY();
            dy = targetCy - textCy;
        }

        boolean needsTransform = Math.abs(safeScale - 1f) > 0.005f
                || Math.abs(dx) > 0.5f || Math.abs(dy) > 0.5f;
        canvas.save();
        canvas.clipRect(sb);
        if (needsTransform) {
            canvas.translate(dx, dy);
            canvas.scale(safeScale, safeScale, textCx, textCy);
        }
        for (int i = 1; i < layers; i++) {
            Drawable layer = drawable.getDrawable(i);
            if (layer != null) layer.draw(canvas);
        }
        canvas.restore();
    }
    private static java.lang.ref.WeakReference<android.view.View> currentRibbonTrackingFrame =
            new java.lang.ref.WeakReference<>(null);
    private static volatile boolean applyingRibbonGuard = false;

    /** Finds a sibling/descendant view inside {@code root} by resource entry name (R8-safe). */
    private static android.view.View findViewByResName(android.view.View root, String resName) {
        if (root == null || resName == null) return null;
        try {
            android.content.res.Resources res = root.getResources();
            String pkg = root.getContext() != null ? root.getContext().getPackageName() : null;
            if (res == null || pkg == null) return null;
            int id = res.getIdentifier(resName, "id", pkg);
            if (id != 0) {
                android.view.View hit = root.findViewById(id);
                if (hit != null) return hit;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    /**
     * Locates SwiftKey's {@code ribbon_model_tracking_frame} inside RootConstraintLayout.
     * In SwiftKey's Pose layout, {@code ribbon_model_tracking_frame} is the vertical slot chained
     * between {@code toolbar_frame} and {@code keyboard_frame}, while {@code candidates_view} is a
     * sibling pinned top-to-top and bottom-to-bottom (0dp MATCH_CONSTRAINT) to it.
     */
    private static android.view.View resolveRibbonTrackingFrame(android.view.View candidateBar) {
        android.view.View cached = currentRibbonTrackingFrame.get();
        if (cached != null && cached.isAttachedToWindow()) {
            if (cached.getParent() instanceof android.view.View) {
                app.morphe.extension.swiftkey.ToolbarHooks.registerTrackedRoot((android.view.View) cached.getParent());
            }
            return cached;
        }
        android.view.View root = candidateBar != null ? candidateBar.getRootView() : null;
        android.view.View ribbon = findViewByResName(root, "ribbon_model_tracking_frame");
        if (ribbon != null) {
            currentRibbonTrackingFrame = new java.lang.ref.WeakReference<>(ribbon);
            if (ribbon.getParent() instanceof android.view.View) {
                app.morphe.extension.swiftkey.ToolbarHooks.registerTrackedRoot((android.view.View) ribbon.getParent());
            }
        }
        return ribbon;
    }

    /**
     * Enforces {@code ribbon_model_tracking_frame}, {@code candidates_view}, and inner
     * {@code wordRow} height/visibility in place right before {@code RootConstraintLayout.onMeasure}
     * so Pass-1 measure and {@code InputMethodService.onComputeInsets} report the exact mod height.
     */
    public static void enforceRibbonHeightInPlace() {
        if (applyingRibbonGuard) return;
        android.view.View v = currentRibbonTrackingFrame.get();
        if (v == null) return;
        boolean show = ModSettings.showCandidateStrip();
        float heightScale = ModSettings.candidateStripHeightScale();
        Integer base = baseCandidateHeights.get(v);
        boolean sizingActive = !show || Math.abs(heightScale - 1f) >= 0.005f;
        if (!sizingActive && base == null) return;
        android.view.ViewGroup.LayoutParams lp = v.getLayoutParams();
        if (lp == null) return;
        if (base == null) {
            int measured = lp.height > 0 ? lp.height : v.getHeight();
            if (measured > 0) {
                base = measured;
                baseCandidateHeights.put(v, base);
            } else {
                return;
            }
        }
        applyingRibbonGuard = true;
        try {
            int expectedH = !show ? 0 : Math.max(1, Math.round(base * heightScale));
            int expectedVis = show ? android.view.View.VISIBLE : android.view.View.GONE;
            uncapConstraintMaxHeightInPlace(v);
            if (lp.height != expectedH) {
                lp.height = expectedH;
            }
            if (v.getVisibility() != expectedVis) {
                v.setVisibility(expectedVis);
            }
            int wantMinH = show ? expectedH : 0;
            if (v.getMinimumHeight() != wantMinH) {
                v.setMinimumHeight(wantMinH);
            }
            android.view.View bar = currentCandidateBar.get();
            if (bar != null && bar != v) {
                if (bar.getVisibility() != expectedVis) {
                    bar.setVisibility(expectedVis);
                }
                android.view.ViewGroup.LayoutParams clp = bar.getLayoutParams();
                if (clp != null && clp.getClass().getName().contains("ConstraintLayout")) {
                    uncapConstraintMaxHeightInPlace(bar);
                    if (clp.height != 0) {
                        clp.height = 0;
                    }
                    if (bar.getMinimumHeight() != 0) {
                        bar.setMinimumHeight(0);
                    }
                }
                if (show && bar instanceof android.view.ViewGroup) {
                    android.widget.LinearLayout wordRow = findCandidateWordRow((android.view.ViewGroup) bar);
                    if (wordRow != null) {
                        android.view.ViewGroup.LayoutParams wlp = wordRow.getLayoutParams();
                        if (wlp instanceof android.widget.FrameLayout.LayoutParams) {
                            android.widget.FrameLayout.LayoutParams flp = (android.widget.FrameLayout.LayoutParams) wlp;
                            if (flp.height != base) flp.height = base;
                            if (flp.gravity != android.view.Gravity.CENTER_VERTICAL) {
                                flp.gravity = android.view.Gravity.CENTER_VERTICAL;
                            }
                        } else if (wlp != null && wlp.height != base) {
                            wlp.height = base;
                        }
                    }
                }
            }
        } finally {
            applyingRibbonGuard = false;
        }
    }

    /**
     * Enforces empty {@code end_view_container} reclamation and overflow-only adaptive candidate
     * weights in place right before {@code candidates_view.onMeasure}.
     */
    public static void enforceCandidateLayoutInPlaceIfMatches(android.view.View layout) {
        if (layout == null || !ModSettings.showCandidateStrip()) return;
        android.view.View bar = currentCandidateBar.get();
        if (layout != bar || !(bar instanceof android.view.ViewGroup)) return;
        syncAdaptiveCandidateLayoutNow((android.view.ViewGroup) bar);
    }

    private static void uncapConstraintMaxHeightInPlace(android.view.View v) {
        if (v == null) return;
        try {
            android.view.ViewGroup.LayoutParams lp = v.getLayoutParams();
            if (lp != null && lp.getClass().getName().contains("ConstraintLayout")) {
                java.lang.reflect.Field maxHField = lp.getClass().getField("matchConstraintMaxHeight");
                if (maxHField.getInt(lp) > 0) {
                    maxHField.setInt(lp, 0);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    /**
     * Intercepts SwiftKey Pose ConstraintSet height/visibility resets AND candidate row weight /
     * {@code end_view_container} resets synchronously right before draw via
     * {@link android.view.ViewTreeObserver.OnPreDrawListener}, cancelling the stale stock frame
     * so language switches never jump vertically or horizontally.
     */
    private static void ensureRibbonFrameGuard(android.view.View ribbonFrame) {
        if (ribbonFrame == null || Boolean.TRUE.equals(ribbonFrameGuardsAttached.get(ribbonFrame))) return;
        ribbonFrameGuardsAttached.put(ribbonFrame, Boolean.TRUE);
        final java.lang.ref.WeakReference<android.view.View> ribbonRef =
                new java.lang.ref.WeakReference<>(ribbonFrame);
        final int[] consecutiveCancels = new int[1];
        ribbonFrame.getViewTreeObserver().addOnPreDrawListener(() -> {
            android.view.View v = ribbonRef.get();
            if (v == null || !v.isAttachedToWindow() || applyingRibbonGuard) {
                consecutiveCancels[0] = 0;
                return true;
            }
            boolean show = ModSettings.showCandidateStrip();
            float heightScale = ModSettings.candidateStripHeightScale();
            Integer base = baseCandidateHeights.get(v);
            boolean sizingActive = !show || Math.abs(heightScale - 1f) >= 0.005f;
            boolean changedAny = false;

            if (sizingActive || base != null) {
                android.view.ViewGroup.LayoutParams lp = v.getLayoutParams();
                if (lp != null) {
                    if (base == null) {
                        int measured = lp.height > 0 ? lp.height : v.getHeight();
                        if (measured > 0) {
                            base = measured;
                            baseCandidateHeights.put(v, base);
                        }
                    }
                    if (base != null && base > 0) {
                        int expectedH = !show ? 0 : Math.max(1, Math.round(base * heightScale));
                        int expectedVis = show ? android.view.View.VISIBLE : android.view.View.GONE;
                        boolean lpMismatch = lp.height != expectedH || v.getVisibility() != expectedVis
                                || (show && v.getMinimumHeight() != expectedH);
                        boolean laidOutMismatch = show
                                ? (v.getHeight() > 0 && Math.abs(v.getHeight() - expectedH) > 1)
                                : (v.getHeight() > 0);
                        android.view.View bar = currentCandidateBar.get();
                        boolean barAttached = bar != null && bar.isAttachedToWindow();
                        boolean barMismatch = false;
                        if (barAttached) {
                            if (bar.getVisibility() != expectedVis) {
                                barMismatch = true;
                            } else if (show) {
                                android.view.ViewGroup.LayoutParams clp = bar.getLayoutParams();
                                if (clp != null && clp.getClass().getName().contains("ConstraintLayout") && clp.height != 0) {
                                    barMismatch = true;
                                }
                            }
                        }
                        if (lpMismatch || laidOutMismatch || barMismatch) {
                            if (barAttached) {
                                applyCandidateBarState(bar, null);
                                android.view.View rv = v.getRootView();
                                if (rv != null) rv.requestLayout();
                            } else {
                                applyingRibbonGuard = true;
                                try {
                                    applyStripViewHeight(v, show, heightScale);
                                    android.view.View rv = v.getRootView();
                                    if (rv != null) rv.requestLayout();
                                } finally {
                                    applyingRibbonGuard = false;
                                }
                            }
                            changedAny = true;
                        }
                    }
                }
            }

            // Synchronously enforce empty end_view_container reclamation and overflow-only adaptive
            // candidate weights BEFORE draw so RU <-> EN language switches never jump horizontally.
            if (show) {
                android.view.View bar = currentCandidateBar.get();
                if (bar instanceof android.view.ViewGroup && bar.isAttachedToWindow()) {
                    if (syncAdaptiveCandidateLayoutNow((android.view.ViewGroup) bar)) {
                        changedAny = true;
                    }
                }
            }

            if (changedAny) {
                if (consecutiveCancels[0] < 2) {
                    consecutiveCancels[0]++;
                    return false;
                }
            }
            consecutiveCancels[0] = 0;
            return true;
        });
    }

    /** Locates the live candidate strip from the IME root view and applies height/font/visibility. */
    public static void applyCandidateSizingFromRoot(android.view.View root) {
        if (root == null) return;
        android.view.View ribbon = findViewByResName(root, "ribbon_model_tracking_frame");
        if (ribbon != null) {
            currentRibbonTrackingFrame = new java.lang.ref.WeakReference<>(ribbon);
        }
        android.view.View found = findCandidateBarInTree(root, 0);
        if (found == null) {
            found = findViewByResName(root, "candidates_view");
        }
        if (found == null) {
            found = findViewByResName(root, "candidates_tap_view");
        }
        if (found == null) {
            found = findViewByResName(root, "candidates_flow_view");
        }
        if (found == null) {
            found = findCandidateBarByGeometry(root);
        }
        if (found != null) {
            currentCandidateBar = new java.lang.ref.WeakReference<>(found);
            ensureCandidateBarListener(found);
            applyCandidateBarState(found, null);
        } else if (ribbon != null && (!ModSettings.showCandidateStrip() || ModSettings.candidateStripHeightScale() != 1f)) {
            ensureRibbonFrameGuard(ribbon);
            applyingRibbonGuard = true;
            try {
                applyStripViewHeight(ribbon, ModSettings.showCandidateStrip(), ModSettings.candidateStripHeightScale());
                root.requestLayout();
            } finally {
                applyingRibbonGuard = false;
            }
        }
    }

    private static android.view.View findCandidateBarInTree(android.view.View v, int depth) {
        if (v == null || depth > 14) return null;
        String cls = v.getClass().getName().toLowerCase(Locale.US);
        if (cls.contains("sequentialcandidatebar") || cls.contains("candidatebarlayout")) {
            return v;
        }
        if (v instanceof android.view.ViewGroup) {
            android.view.ViewGroup vg = (android.view.ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                android.view.View hit = findCandidateBarInTree(vg.getChildAt(i), depth + 1);
                if (hit != null) return hit;
            }
        }
        return null;
    }

    /**
     * Fallback for R8-obfuscated candidate bar classes: locates the visible full-width strip
     * sitting directly above KeyboardFrame (and below Toolbar when expanded).
     */
    private static android.view.View findCandidateBarByGeometry(android.view.View root) {
        android.view.View kbFrame = findViewByClassPart(root, "KeyboardFrame", 0);
        if (kbFrame == null || kbFrame.getWidth() <= 0 || kbFrame.getHeight() <= 0) return null;
        android.view.View toolbar = findViewByClassPart(root, "com.touchtype.keyboard.toolbar.Toolbar", 0);
        int[] kbLoc = new int[2];
        kbFrame.getLocationOnScreen(kbLoc);
        int kbTop = kbLoc[1];
        int minWidth = (int) (kbFrame.getWidth() * 0.55f);
        int minH = Math.round(18f * GLASS_DP);
        int maxH = Math.round(115f * GLASS_DP);

        android.view.View[] best = new android.view.View[1];
        int[] bestScore = new int[] { Integer.MIN_VALUE };
        scanCandidateStrip(root, toolbar, kbFrame, kbTop, minWidth, minH, maxH, 0, best, bestScore);
        return best[0];
    }

    private static android.view.View findViewByClassPart(android.view.View v, String part, int depth) {
        if (v == null || depth > 14) return null;
        if (v.getClass().getName().contains(part)) return v;
        if (v instanceof android.view.ViewGroup) {
            android.view.ViewGroup vg = (android.view.ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                android.view.View hit = findViewByClassPart(vg.getChildAt(i), part, depth + 1);
                if (hit != null) return hit;
            }
        }
        return null;
    }

    private static void scanCandidateStrip(
            android.view.View v,
            android.view.View toolbar,
            android.view.View kbFrame,
            int kbTop,
            int minWidth,
            int minH,
            int maxH,
            int depth,
            android.view.View[] best,
            int[] bestScore) {
        if (v == null || depth > 14 || v == toolbar || v == kbFrame) return;
        if (v.getVisibility() != android.view.View.VISIBLE && !ModSettings.showCandidateStrip()) {
            // Keep scanning hidden views only if we hid them ourselves.
        } else if (v.getVisibility() != android.view.View.VISIBLE) {
            return;
        }
        int w = v.getWidth();
        int h = v.getHeight();
        if (w >= minWidth && h >= minH && h <= maxH && !isAncestorOf(v, kbFrame) && !isAncestorOf(v, toolbar)) {
            int[] loc = new int[2];
            v.getLocationOnScreen(loc);
            int bottom = loc[1] + h;
            int gapToKb = Math.abs(kbTop - bottom);
            if (bottom <= kbTop + Math.round(12f * GLASS_DP) && gapToKb <= Math.round(24f * GLASS_DP)) {
                // Prefer the outermost candidate-specific strip container sitting flush above KeyboardFrame
                // (so hiding/resizing it collapses the entire candidate slot instead of only inner text).
                int score = (1000 - gapToKb) - depth * 10 + (hasTextViewChild(v, 0) ? 200 : 0);
                if (score > bestScore[0]) {
                    bestScore[0] = score;
                    best[0] = v;
                }
            }
        }
        if (v instanceof android.view.ViewGroup) {
            android.view.ViewGroup vg = (android.view.ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                scanCandidateStrip(vg.getChildAt(i), toolbar, kbFrame, kbTop, minWidth, minH, maxH, depth + 1, best, bestScore);
            }
        }
    }

    private static boolean isAncestorOf(android.view.View candidate, android.view.View target) {
        if (candidate == null || target == null) return false;
        android.view.ViewParent p = target.getParent();
        while (p instanceof android.view.View) {
            if (p == candidate) return true;
            p = p.getParent();
        }
        return false;
    }

    private static boolean hasTextViewChild(android.view.View v, int depth) {
        if (v == null || depth > 4) return false;
        if (v instanceof android.widget.TextView) return true;
        if (v instanceof android.view.ViewGroup) {
            android.view.ViewGroup vg = (android.view.ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                if (hasTextViewChild(vg.getChildAt(i), depth + 1)) return true;
            }
        }
        return false;
    }

    private static void ensureCandidateBarListener(android.view.View candidateBar) {
        if (!(candidateBar instanceof android.view.ViewGroup)) return;
        if (Boolean.TRUE.equals(candidateListenersAttached.get(candidateBar))) return;
        candidateListenersAttached.put(candidateBar, Boolean.TRUE);
        attachHierarchyListenerRecursive((android.view.ViewGroup) candidateBar, candidateBar, 0);
    }

    private static void attachHierarchyListenerRecursive(
            android.view.ViewGroup vg, android.view.View candidateBar, int depth) {
        if (vg == null || depth > 3) return;
        String cls = vg.getClass().getName().toLowerCase(Locale.US);
        if (cls.contains("recyclerview") || cls.contains("candidate")) {
            vg.setOnHierarchyChangeListener(new android.view.ViewGroup.OnHierarchyChangeListener() {
                @Override public void onChildViewAdded(android.view.View parent, android.view.View child) {
                    float fontScale = ModSettings.candidateFontSizeScale();
                    float heightScale = ModSettings.candidateStripHeightScale();
                    if (fontScale != 1f || heightScale != 1f || candidateSizingApplied) {
                        applyCandidateTextScaleRecursive(child, fontScale, heightScale, 0);
                    }
                }
                @Override public void onChildViewRemoved(android.view.View parent, android.view.View child) {}
            });
        }
        for (int i = 0; i < vg.getChildCount(); i++) {
            android.view.View ch = vg.getChildAt(i);
            if (ch instanceof android.view.ViewGroup) {
                attachHierarchyListenerRecursive((android.view.ViewGroup) ch, candidateBar, depth + 1);
            }
        }
    }

    /** Re-applies candidate strip visibility and height scaling on the live candidate bar. */
    public static void refreshCandidateSizing() {
        android.view.View bar = currentCandidateBar.get();
        if (bar != null && bar.isAttachedToWindow()) {
            bar.post(() -> {
                applyCandidateBarState(bar, null);
                invalidateCandidateWordRow(bar);
            });
            return;
        }
        try {
            android.inputmethodservice.InputMethodService ims =
                    hooman.morphe.extension.swiftkey.gigaam.GigaAmVoiceHook.getActiveInputMethodService();
            if (ims != null && ims.getWindow() != null && ims.getWindow().getWindow() != null) {
                android.view.View decor = ims.getWindow().getWindow().getDecorView();
                if (decor != null) {
                    decor.post(() -> {
                        applyCandidateSizingFromRoot(decor);
                        android.view.View liveBar = currentCandidateBar.get();
                        if (liveBar != null) invalidateCandidateWordRow(liveBar);
                    });
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void invalidateCandidateWordRow(android.view.View candidateBar) {
        if (!(candidateBar instanceof android.view.ViewGroup)) return;
        android.widget.LinearLayout wordRow = findCandidateWordRow((android.view.ViewGroup) candidateBar);
        if (wordRow == null) return;
        lastAdaptiveSignature.remove(wordRow);
        for (int i = 0; i < wordRow.getChildCount(); i++) {
            android.view.View ch = wordRow.getChildAt(i);
            if (ch != null) ch.invalidate();
        }
        wordRow.invalidate();
    }

    private static void applyCandidateBarState(android.view.View candidateBar, android.view.View host) {
        if (candidateBar == null) return;
        boolean show = ModSettings.showCandidateStrip();
        float heightScale = ModSettings.candidateStripHeightScale();
        float fontScale = ModSettings.candidateFontSizeScale();
        // Always attach the pre-draw guard on ribbon_model_tracking_frame (even at 100% strip
        // height) so adaptive candidate weights and empty end_view_container reclamation stay
        // synchronous across RU <-> EN language switches with zero frame flash.
        android.view.View preRibbon = resolveRibbonTrackingFrame(candidateBar);
        if (preRibbon != null && preRibbon != candidateBar) {
            ensureRibbonFrameGuard(preRibbon);
        }
        if (show && candidateBar instanceof android.view.ViewGroup) {
            scheduleAdaptiveCandidateLayout((android.view.ViewGroup) candidateBar, fontScale);
        }
        if (!candidateSizingApplied && show && heightScale == 1f && fontScale == 1f
                && app.morphe.extension.swiftkey.ToolbarHooks.currentToolbarHeightDeltaPx() == 0) {
            return;
        }

        try {
            android.view.View root = candidateBar.getRootView();
            android.view.View ribbonFrame = resolveRibbonTrackingFrame(candidateBar);

            // Capture and scale candidate text via RenderNode scaleX/Y (independent of strip height).
            if (host instanceof android.widget.TextView) {
                applyCandidateTextScale((android.widget.TextView) host, fontScale, heightScale);
            }
            boolean scaledTextViews = applyCandidateTextScaleRecursive(candidateBar, fontScale, heightScale, 0);

            int baseCandH = -1;
            int targetCandH = -1;
            boolean layoutChanged = false;

            if (ribbonFrame != null && ribbonFrame != candidateBar) {
                // SwiftKey Pose layout: ribbon_model_tracking_frame controls the real vertical slot
                // height between toolbar_frame and keyboard_frame, while candidateBar mirrors it
                // via 0dp MATCH_CONSTRAINT (topToTop / bottomToBottom = ribbon_model_tracking_frame).
                ensureRibbonFrameGuard(ribbonFrame);
                applyingRibbonGuard = true;
                try {
                    int prevRibbonH = ribbonFrame.getLayoutParams() != null ? ribbonFrame.getLayoutParams().height : -99;
                    int prevRibbonVis = ribbonFrame.getVisibility();
                    baseCandH = applyStripViewHeight(ribbonFrame, show, heightScale);
                    targetCandH = !show ? 0 : (baseCandH > 0 ? Math.max(1, Math.round(baseCandH * heightScale)) : -1);
                    if ((ribbonFrame.getLayoutParams() != null ? ribbonFrame.getLayoutParams().height : -99) != prevRibbonH
                            || ribbonFrame.getVisibility() != prevRibbonVis) {
                        layoutChanged = true;
                    }

                    // Keep candidateBar constrained to ribbon_model_tracking_frame (0dp MATCH_CONSTRAINT)
                    // rather than pinning a conflicting pixel lp.height onto it!
                    int desiredCandVis = show ? android.view.View.VISIBLE : android.view.View.GONE;
                    if (candidateBar.getVisibility() != desiredCandVis) {
                        candidateBar.setVisibility(desiredCandVis);
                        layoutChanged = true;
                    }
                    android.view.ViewGroup.LayoutParams clp = candidateBar.getLayoutParams();
                    if (clp != null && clp.getClass().getName().contains("ConstraintLayout")) {
                        uncapConstraintMaxHeight(candidateBar);
                        if (clp.height != 0) {
                            clp.height = 0;
                            candidateBar.setMinimumHeight(0);
                            candidateBar.setLayoutParams(clp);
                            layoutChanged = true;
                        }
                    }

                    // Lock the inner candidate word row (child inside tap_view_container) to stock
                    // baseCandH vertically centered inside candidateBar so SwiftKey's KeyDrawable
                    // text auto-fitting NEVER changes font size when the strip height slider moves!
                    if (show && baseCandH > 0 && candidateBar instanceof android.view.ViewGroup) {
                        if (lockCandidateWordRowToStockHeight((android.view.ViewGroup) candidateBar, baseCandH, targetCandH)) {
                            layoutChanged = true;
                        }
                    }
                } finally {
                    applyingRibbonGuard = false;
                }
            } else {
                // Legacy / floating fallback when ribbon_model_tracking_frame is not present.
                int prevCandH = candidateBar.getLayoutParams() != null ? candidateBar.getLayoutParams().height : -99;
                int prevCandVis = candidateBar.getVisibility();
                baseCandH = applyStripViewHeight(candidateBar, show, heightScale);
                targetCandH = !show ? 0 : (baseCandH > 0 ? Math.max(1, Math.round(baseCandH * heightScale)) : -1);
                if ((candidateBar.getLayoutParams() != null ? candidateBar.getLayoutParams().height : -99) != prevCandH
                        || candidateBar.getVisibility() != prevCandVis) {
                    layoutChanged = true;
                }
                if (show && baseCandH > 0 && candidateBar instanceof android.view.ViewGroup) {
                    if (lockCandidateWordRowToStockHeight((android.view.ViewGroup) candidateBar, baseCandH, targetCandH)) {
                        layoutChanged = true;
                    }
                }

                android.view.View kbFrame = findViewByClassPart(root, "KeyboardFrame", 0);
                android.view.View toolbar = findViewByClassPart(root, "com.touchtype.keyboard.toolbar.Toolbar", 0);
                float maxSingleStripPx = 180f * GLASS_DP;
                android.view.ViewParent p = candidateBar.getParent();
                for (int up = 0; up < 8 && p instanceof android.view.View; up++) {
                    android.view.View pv = (android.view.View) p;
                    if (pv == kbFrame || isAncestorOf(pv, kbFrame)) break;
                    uncapConstraintMaxHeight(pv);
                    if (pv == toolbar || isAncestorOf(pv, toolbar)) {
                        adjustSharedHeaderHeight(pv, baseCandH, targetCandH, show, heightScale);
                        p = pv.getParent();
                        continue;
                    }
                    int pH = pv.getHeight();
                    boolean tracked = baseCandidateHeights.containsKey(pv) || pv.getVisibility() == android.view.View.GONE;
                    if (tracked || (pH > 0 && pH <= maxSingleStripPx)) {
                        int prevPvH = pv.getLayoutParams() != null ? pv.getLayoutParams().height : -99;
                        int b = applyStripViewHeight(pv, show, heightScale);
                        if ((pv.getLayoutParams() != null ? pv.getLayoutParams().height : -99) != prevPvH) {
                            layoutChanged = true;
                        }
                        if (baseCandH <= 0 && b > 0) {
                            baseCandH = b;
                            targetCandH = !show ? 0 : Math.max(1, Math.round(b * heightScale));
                        }
                    }
                    p = pv.getParent();
                }
            }

            if (layoutChanged && root != null) {
                root.requestLayout();
            }
            candidateSizingApplied = !show || heightScale != 1f || fontScale != 1f;
        } catch (Throwable ignored) {
        }
    }

    /**
     * Keeps the inner candidate word row (inside {@code tap_view_container}) vertically centered at
     * stock {@code baseCandH} height while the outer candidate strip grows/shrinks freely with
     * {@code ribbon_model_tracking_frame}. Because SwiftKey's candidate {@code KeyDrawable} computes
     * its font size as a fraction of the button's height, keeping the inner word row at stock height
     * cleanly decouples strip height from candidate font size. Touches anywhere in the taller outer
     * strip are forwarded to the centered word row so the full strip height stays clickable.
     */
    private static boolean lockCandidateWordRowToStockHeight(
            android.view.ViewGroup candidateBar, int baseCandH, int targetCandH) {
        if (candidateBar == null || baseCandH <= 0) return false;
        boolean changedAny = false;
        disableClippingRecursive(candidateBar, 0);
        // When shrinking below stock height, clip at candidateBar's outer bounds so candidate
        // dividers/backgrounds cannot bleed into the toolbar above or the top key row below.
        boolean clipOuter = targetCandH > 0 && targetCandH < baseCandH;
        if (candidateBar.getClipChildren() != clipOuter) {
            candidateBar.setClipChildren(clipOuter);
        }
        android.view.View tapContainer = findViewByResName(candidateBar, "tap_view_container");
        if (tapContainer instanceof android.view.ViewGroup) {
            android.view.ViewGroup tapVg = (android.view.ViewGroup) tapContainer;
            // Always clip tap_view_container so candidate slots can never bleed onto the left
            // chevron or right screen edge regardless of keyboard width or theme styling.
            if (!tapVg.getClipChildren()) {
                tapVg.setClipChildren(true);
            }
            if (tapVg.getChildCount() > 0) {
                final android.view.View wordRow = tapVg.getChildAt(0);
                if (wordRow != null) {
                    android.view.ViewGroup.LayoutParams wlp = wordRow.getLayoutParams();
                    if (wlp instanceof android.widget.FrameLayout.LayoutParams) {
                        android.widget.FrameLayout.LayoutParams flp = (android.widget.FrameLayout.LayoutParams) wlp;
                        boolean changed = false;
                        if (flp.height != baseCandH) {
                            flp.height = baseCandH;
                            changed = true;
                        }
                        int wantGravity = android.view.Gravity.CENTER_VERTICAL;
                        if (flp.gravity != wantGravity) {
                            flp.gravity = wantGravity;
                            changed = true;
                        }
                        if (changed) {
                            wordRow.setLayoutParams(flp);
                            wordRow.requestLayout();
                            changedAny = true;
                        }
                    } else if (wlp != null && wlp.height != baseCandH) {
                        wlp.height = baseCandH;
                        wordRow.setLayoutParams(wlp);
                        wordRow.requestLayout();
                        changedAny = true;
                    }
                    ensureTapContainerTouchForwarder(tapVg, wordRow);
                }
            }
        }
        return changedAny;
    }

    private static void ensureTapContainerTouchForwarder(
            android.view.ViewGroup tapContainer, android.view.View wordRow) {
        if (tapContainer == null || wordRow == null) return;
        if (Boolean.TRUE.equals(tapTouchForwardersAttached.get(tapContainer))) return;
        tapTouchForwardersAttached.put(tapContainer, Boolean.TRUE);
        tapContainer.setOnTouchListener((v, ev) -> {
            if (wordRow.getHeight() <= 0 || v.getHeight() <= wordRow.getHeight()) return false;
            float y = ev.getY();
            if (y >= wordRow.getTop() && y <= wordRow.getBottom()) return false;
            android.view.MotionEvent copy = android.view.MotionEvent.obtain(ev);
            try {
                float clampedY = Math.max(1f, Math.min(wordRow.getHeight() - 1f, y - wordRow.getTop()));
                copy.setLocation(ev.getX() - wordRow.getLeft(), clampedY);
                return wordRow.dispatchTouchEvent(copy);
            } finally {
                copy.recycle();
            }
        });
    }

    /**
     * Adjusts a shared top-bar container (holding both Toolbar and CandidateBar, but not KeyboardFrame)
     * if it has a fixed pixel height, so hiding/scaling candidates actually reclaims or adds space.
     */
    private static void adjustSharedHeaderHeight(
            android.view.View shared, int baseCandH, int targetCandH, boolean show, float heightScale) {
        android.view.ViewGroup.LayoutParams lp = shared.getLayoutParams();
        if (lp == null) return;
        Integer baseShared = baseSharedHeaderHeights.get(shared);
        if (baseShared == null) {
            if (lp.height <= 0) return; // WRAP_CONTENT / MATCH_PARENT already adapts automatically
            baseShared = lp.height;
            baseSharedHeaderHeights.put(shared, baseShared);
        }
        int candDelta = (baseCandH > 0 && targetCandH >= 0) ? (targetCandH - baseCandH) : 0;
        int tbDelta = app.morphe.extension.swiftkey.ToolbarHooks.currentToolbarHeightDeltaPx();
        int desired = Math.max(1, baseShared + candDelta + tbDelta);
        if (lp.height != desired) {
            lp.height = desired;
            shared.setMinimumHeight(0);
            shared.setLayoutParams(lp);
            shared.requestLayout();
        }
    }

    private static int applyStripViewHeight(android.view.View v, boolean show, float heightScale) {
        android.view.ViewGroup.LayoutParams lp = v.getLayoutParams();
        if (lp == null) return -1;
        Integer base = baseCandidateHeights.get(v);
        if (base == null) {
            int measured = lp.height > 0 ? lp.height : v.getHeight();
            if (measured > 0) {
                base = measured;
                baseCandidateHeights.put(v, base);
            }
        }
        if (!show) {
            if (lp.height != 0 || v.getVisibility() != android.view.View.GONE) {
                lp.height = 0;
                v.setMinimumHeight(0);
                v.setVisibility(android.view.View.GONE);
                v.setLayoutParams(lp);
                v.requestLayout();
            }
            return base != null ? base : -1;
        }
        if (v.getVisibility() != android.view.View.VISIBLE) {
            v.setVisibility(android.view.View.VISIBLE);
        }
        if ((heightScale != 1f || baseCandidateHeights.containsKey(v)) && base != null && base > 0) {
            int target = Math.max(1, Math.round(base * heightScale));
            uncapConstraintMaxHeight(v);
            if (lp.height != target || v.getMinimumHeight() != target) {
                lp.height = target;
                v.setMinimumHeight(target);
                v.setLayoutParams(lp);
                v.requestLayout();
            }
        }
        return base != null ? base : -1;
    }

    /**
     * Keeps inner candidate strip children (e.g. RecyclerView / candidate slots) symmetrically
     * centered and matched to the scaled strip height so growing/shrinking never looks lopsided.
     */
    private static void syncCandidateInnerChildrenHeight(
            android.view.ViewGroup parent, int targetCandH, float heightScale, int depth) {
        if (parent == null || depth > 3) return;
        for (int i = 0; i < parent.getChildCount(); i++) {
            android.view.View ch = parent.getChildAt(i);
            if (ch == null || ch.getVisibility() == android.view.View.GONE) continue;
            android.view.ViewGroup.LayoutParams lp = ch.getLayoutParams();
            if (lp != null) {
                uncapConstraintMaxHeight(ch);
                if (lp instanceof android.widget.FrameLayout.LayoutParams) {
                    android.widget.FrameLayout.LayoutParams flp = (android.widget.FrameLayout.LayoutParams) lp;
                    int horiz = flp.gravity & android.view.Gravity.HORIZONTAL_GRAVITY_MASK;
                    int desiredGravity = (horiz != 0 ? horiz : android.view.Gravity.CENTER_HORIZONTAL)
                            | android.view.Gravity.CENTER_VERTICAL;
                    if (flp.gravity != desiredGravity) {
                        flp.gravity = desiredGravity;
                        ch.setLayoutParams(flp);
                    }
                } else if (lp instanceof android.widget.LinearLayout.LayoutParams) {
                    android.widget.LinearLayout.LayoutParams llp = (android.widget.LinearLayout.LayoutParams) lp;
                    if (llp.gravity != android.view.Gravity.CENTER_VERTICAL
                            && llp.gravity != android.view.Gravity.CENTER) {
                        llp.gravity = android.view.Gravity.CENTER_VERTICAL;
                        ch.setLayoutParams(llp);
                    }
                }
                if (lp.height > 0 && !(ch instanceof android.widget.ImageView)) {
                    Integer baseCh = baseCandidateHeights.get(ch);
                    if (baseCh == null) {
                        baseCh = lp.height;
                        baseCandidateHeights.put(ch, baseCh);
                    }
                    int chTarget = Math.max(1, Math.min(targetCandH, Math.round(baseCh * heightScale)));
                    if (lp.height != chTarget) {
                        lp.height = chTarget;
                        ch.setMinimumHeight(chTarget);
                        ch.setLayoutParams(lp);
                        ch.requestLayout();
                    }
                }
            }
            if (ch instanceof android.widget.TextView) {
                android.widget.TextView tv = (android.widget.TextView) ch;
                int horiz = tv.getGravity() & android.view.Gravity.HORIZONTAL_GRAVITY_MASK;
                tv.setGravity((horiz != 0 ? horiz : android.view.Gravity.CENTER_HORIZONTAL)
                        | android.view.Gravity.CENTER_VERTICAL);
            }
            if (ch instanceof android.view.ViewGroup) {
                syncCandidateInnerChildrenHeight((android.view.ViewGroup) ch, targetCandH, heightScale, depth + 1);
            }
        }
    }

    /** Removes ConstraintLayout maxHeight / matchConstraintMaxHeight caps so >130% height works cleanly. */
    private static void uncapConstraintMaxHeight(android.view.View v) {
        if (v == null) return;
        try {
            String cls = v.getClass().getName();
            if (cls.contains("ConstraintLayout")) {
                java.lang.reflect.Method setMaxH = v.getClass().getMethod("setMaxHeight", int.class);
                setMaxH.invoke(v, Integer.MAX_VALUE);
            }
            android.view.ViewGroup.LayoutParams lp = v.getLayoutParams();
            if (lp != null && lp.getClass().getName().contains("ConstraintLayout")) {
                java.lang.reflect.Field maxHField = lp.getClass().getField("matchConstraintMaxHeight");
                if (maxHField.getInt(lp) > 0) {
                    maxHField.setInt(lp, 0);
                    v.setLayoutParams(lp);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static final java.util.WeakHashMap<android.view.View, Boolean> pivotListenersAttached =
            new java.util.WeakHashMap<>();

    private static void disableClippingRecursive(android.view.View v, int depth) {
        if (v == null || depth > 4) return;
        if (v instanceof android.view.ViewGroup) {
            android.view.ViewGroup vg = (android.view.ViewGroup) v;
            if (vg.getClipChildren()) vg.setClipChildren(false);
            if (vg.getClipToPadding()) vg.setClipToPadding(false);
            for (int i = 0; i < vg.getChildCount(); i++) {
                disableClippingRecursive(vg.getChildAt(i), depth + 1);
            }
        }
    }

    private static boolean applyCandidateTextScaleRecursive(
            android.view.View view, float fontScale, float heightScale, int depth) {
        if (view == null || depth > 6) return false;
        if (depth == 0) {
            disableClippingRecursive(view, 0);
        }
        if (view instanceof android.widget.TextView) {
            // Skip narrow side-action button TextViews (e.g. 96px chevron/expand slots) —
            // scale only actual candidate word views (inside the wide central strip).
            android.view.ViewParent vp = view.getParent();
            if (vp instanceof android.view.View) {
                int pw = ((android.view.View) vp).getWidth();
                if (pw > 0 && pw < Math.round(140f * GLASS_DP)) {
                    return false;
                }
            }
            applyCandidateTextScale((android.widget.TextView) view, fontScale, heightScale);
            return true;
        }
        boolean found = false;
        if (view instanceof android.view.ViewGroup) {
            android.view.ViewGroup vg = (android.view.ViewGroup) view;
            for (int i = 0; i < vg.getChildCount(); i++) {
                if (applyCandidateTextScaleRecursive(vg.getChildAt(i), fontScale, heightScale, depth + 1)) {
                    found = true;
                }
            }
        }
        return found;
    }

    private static void applyCandidateTextScale(
            android.widget.TextView tv, float fontScale, float heightScale) {
        if (tv == null) return;
        // Candidate font scaling is now applied strictly to the text layer (layers 1..N-1) inside
        // drawCandidateWordDrawable() so background pills and slot bounds stay at exact 1.0x and
        // never overlap the chevron or clip past screen edges on any keyboard width/DPI.
        if (Math.abs(tv.getScaleX() - 1f) > 0.005f || Math.abs(tv.getScaleY() - 1f) > 0.005f) {
            tv.setScaleX(1f);
            tv.setScaleY(1f);
        }
    }

    /**
     * Reclaims empty trailing button slots (e.g. {@code end_view_container} when no right icon is
     * visible), assigns overflow-only adaptive weights to candidate slots, and re-clamps per-slot
     * font scale.
     */
    private static void scheduleAdaptiveCandidateLayout(android.view.ViewGroup candidateBar, float fontScale) {
        if (candidateBar == null) return;
        android.widget.LinearLayout wordRow = findCandidateWordRow(candidateBar);
        if (wordRow == null) return;

        int childCount = wordRow.getChildCount();
        if (childCount < 2 || childCount > 5) return;

        String key = buildAdaptiveSignature(candidateBar, wordRow, fontScale);
        if (key.equals(lastAdaptiveSignature.get(wordRow))) return;
        lastAdaptiveSignature.put(wordRow, key);

        wordRow.post(() -> applyAdaptiveCandidateLayout(candidateBar, wordRow));
    }

    /**
     * Synchronous pre-draw entry point for adaptive candidate strip layout. Returns {@code true}
     * if {@code end_view_container} width or {@code wordRow} weights actually changed (so the
     * caller's {@code OnPreDrawListener} can cancel the stale stock frame).
     */
    private static boolean syncAdaptiveCandidateLayoutNow(android.view.ViewGroup candidateBar) {
        if (candidateBar == null) return false;
        android.widget.LinearLayout wordRow = findCandidateWordRow(candidateBar);
        if (wordRow == null || !wordRow.isAttachedToWindow()) return false;
        int childCount = wordRow.getChildCount();
        if (childCount < 2 || childCount > 5) return false;
        float fontScale = ModSettings.candidateFontSizeScale();
        String key = buildAdaptiveSignature(candidateBar, wordRow, fontScale);
        if (key.equals(lastAdaptiveSignature.get(wordRow))) return false;
        return applyAdaptiveCandidateLayout(candidateBar, wordRow);
    }

    private static android.widget.LinearLayout findCandidateWordRow(android.view.ViewGroup candidateBar) {
        android.view.View tapContainer = findViewByResName(candidateBar, "tap_view_container");
        if (!(tapContainer instanceof android.view.ViewGroup)) return null;
        android.view.ViewGroup tapVg = (android.view.ViewGroup) tapContainer;
        if (tapVg.getChildCount() == 0) return null;
        android.view.View first = tapVg.getChildAt(0);
        return first instanceof android.widget.LinearLayout ? (android.widget.LinearLayout) first : null;
    }

    private static String buildAdaptiveSignature(
            android.view.ViewGroup candidateBar, android.widget.LinearLayout wordRow, float fontScale) {
        android.view.View endContainer = findViewByResName(candidateBar, "end_view_container");
        boolean endActive = endContainer != null && hasActiveEndAction(endContainer);
        int endW = endContainer != null && endContainer.getLayoutParams() != null
                ? endContainer.getLayoutParams().width : -1;
        int endMeasuredW = endContainer != null ? endContainer.getWidth() : -1;
        int childCount = wordRow.getChildCount();
        StringBuilder sig = new StringBuilder(96);
        sig.append(endActive ? '1' : '0').append(':').append(endW).append('/').append(endMeasuredW)
                .append('|').append(Math.round(fontScale * 100f))
                .append('|').append(wordRow.getWidth())
                .append('|').append(Math.round(wordRow.getWeightSum() * 100f));
        for (int i = 0; i < childCount; i++) {
            android.view.View ch = wordRow.getChildAt(i);
            sig.append('|');
            boolean managedCollapsed = ch != null && Boolean.TRUE.equals(collapsedEmptyCandidateSlots.get(ch));
            if (ch != null && (ch.getVisibility() == android.view.View.VISIBLE || managedCollapsed)) {
                sig.append(ch.getVisibility() == android.view.View.VISIBLE ? 'V' : 'G')
                        .append(':')
                        .append(extractCandidateWord(ch));
                if (ch.getLayoutParams() instanceof android.widget.LinearLayout.LayoutParams) {
                    float w = ((android.widget.LinearLayout.LayoutParams) ch.getLayoutParams()).weight;
                    sig.append('#').append(Math.round(w * 100f));
                }
            }
        }
        return sig.toString();
    }

    private static boolean applyAdaptiveCandidateLayout(
            android.view.ViewGroup candidateBar, android.widget.LinearLayout wordRow) {
        if (candidateBar == null || wordRow == null || !wordRow.isAttachedToWindow()) return false;
        boolean layoutChanged = false;
        try {
            // 1. Reclaim empty end_view_container width (~96px) when no right action button is visible.
            android.view.View endContainer = findViewByResName(candidateBar, "end_view_container");
            if (endContainer != null && syncEmptyEndContainerWidth(endContainer)) {
                layoutChanged = true;
            }

            // 2. Collect candidate slots (including ones we previously collapsed to GONE when empty)
            //    and compute overflow-only adaptive weights. Empty slots MUST be set to View.GONE
            //    rather than VISIBLE with 0 weight, because SwiftKey's CandidateButton.onDraw()
            //    throws IllegalArgumentException ("Divisor cannot have 0 height or width") on any
            //    VISIBLE child measured at 0px width!
            int count = wordRow.getChildCount();
            java.util.ArrayList<android.view.View> slots = new java.util.ArrayList<>(count);
            for (int i = 0; i < count; i++) {
                android.view.View ch = wordRow.getChildAt(i);
                boolean managedCollapsed = ch != null && Boolean.TRUE.equals(collapsedEmptyCandidateSlots.get(ch));
                if (ch != null && (ch.getVisibility() == android.view.View.VISIBLE || managedCollapsed)
                        && ch.getLayoutParams() instanceof android.widget.LinearLayout.LayoutParams) {
                    slots.add(ch);
                }
            }
            float fontScale = ModSettings.candidateFontSizeScale();
            int n = slots.size();
            if (n >= 2) {
                int rowW = wordRow.getWidth();
                int rowH = wordRow.getHeight();
                float approxTextPx = rowH > 0 ? Math.max(36f, rowH * 0.52f) : 50f;
                float effectiveTextPx = approxTextPx * Math.max(1f, fontScale);
                float slotPaddingPx = 18f * GLASS_DP;
                float[] neededWidths = new float[n];
                for (int i = 0; i < n; i++) {
                    android.view.View slot = slots.get(i);
                    String word = extractCandidateWord(slot);
                    if (word.isEmpty()) {
                        neededWidths[i] = 0f;
                    } else {
                        CandidateProbeCache probe = candidateProbeCaches.get(slot);
                        if (probe != null && probe.valid && word.equals(probe.word)) {
                            float realW = probe.right - probe.left;
                            neededWidths[i] = realW * Math.max(1f, fontScale) + slotPaddingPx;
                        } else {
                            float rel = candidateMeasurePaint.measureText(word);
                            neededWidths[i] = rel * (effectiveTextPx / 50f) + slotPaddingPx;
                        }
                    }
                }
                float[] weights = rowW > 0
                        ? computeDynamicCandidateWeights(neededWidths, (float) rowW)
                        : computeDynamicCandidateWeights(neededWidths);
                boolean rowLayoutChanged = false;
                if (Math.abs(wordRow.getWeightSum() - 1f) > 0.005f) {
                    wordRow.setWeightSum(1f);
                    rowLayoutChanged = true;
                }
                for (int i = 0; i < n; i++) {
                    android.view.View slot = slots.get(i);
                    android.widget.LinearLayout.LayoutParams llp =
                            (android.widget.LinearLayout.LayoutParams) slot.getLayoutParams();
                    if (weights[i] <= 0.001f) {
                        collapsedEmptyCandidateSlots.put(slot, Boolean.TRUE);
                        if (slot.getVisibility() != android.view.View.GONE) {
                            slot.setVisibility(android.view.View.GONE);
                            rowLayoutChanged = true;
                        }
                        if (llp.width != 0 || llp.weight != 0f) {
                            llp.width = 0;
                            llp.weight = 0f;
                            slot.setLayoutParams(llp);
                            rowLayoutChanged = true;
                        }
                    } else {
                        float safeWeight = Math.max(0.05f, weights[i]);
                        collapsedEmptyCandidateSlots.remove(slot);
                        if (slot.getVisibility() != android.view.View.VISIBLE) {
                            slot.setVisibility(android.view.View.VISIBLE);
                            rowLayoutChanged = true;
                        }
                        if (llp.width != 0 || Math.abs(llp.weight - safeWeight) > 0.015f) {
                            llp.width = 0;
                            llp.weight = safeWeight;
                            slot.setLayoutParams(llp);
                            rowLayoutChanged = true;
                        }
                    }
                }
                if (rowLayoutChanged) {
                    wordRow.requestLayout();
                    layoutChanged = true;
                }
            }

            // 3. Re-apply per-slot safe scale right away (and OnLayoutChangeListener updates again
            //    with the post-weight slot widths once layout settles).
            lastAdaptiveSignature.put(wordRow, buildAdaptiveSignature(candidateBar, wordRow, fontScale));
            for (int i = 0; i < slots.size(); i++) {
                android.view.View slot = slots.get(i);
                if (slot instanceof android.widget.TextView) {
                    applyCandidateTextScale((android.widget.TextView) slot, fontScale, ModSettings.candidateStripHeightScale());
                }
            }
        } catch (Throwable ignored) {
        }
        return layoutChanged;
    }

    private static boolean syncEmptyEndContainerWidth(android.view.View endContainer) {
        android.view.ViewGroup.LayoutParams lp = endContainer.getLayoutParams();
        if (lp == null) return false;
        Integer baseW = baseEndContainerWidths.get(endContainer);
        if (baseW == null) {
            int measured = lp.width > 0 ? lp.width : endContainer.getWidth();
            if (measured > 0) {
                baseW = measured;
                baseEndContainerWidths.put(endContainer, baseW);
            }
        }
        if (baseW == null || baseW <= 0) return false;
        boolean hasAction = hasActiveEndAction(endContainer);
        int targetW = hasAction ? baseW : 0;
        boolean lpMismatch = lp.width != targetW;
        boolean laidOutMismatch = !hasAction && endContainer.getWidth() > 1;
        if (lpMismatch || laidOutMismatch) {
            if (lpMismatch) {
                lp.width = targetW;
                endContainer.setLayoutParams(lp);
            }
            endContainer.requestLayout();
            return true;
        }
        return false;
    }

    /**
     * Returns true only when {@code end_view_container} actually renders a visible action icon/label
     * (not an empty/invisible MaterialButton placeholder).
     */
    private static boolean hasActiveEndAction(android.view.View v) {
        if (v == null || v.getVisibility() != android.view.View.VISIBLE || v.getAlpha() <= 0.05f) {
            return false;
        }
        if (v instanceof android.view.ViewGroup) {
            android.view.ViewGroup vg = (android.view.ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                if (hasActiveEndAction(vg.getChildAt(i))) return true;
            }
            return false;
        }
        if (v instanceof android.widget.ImageView) {
            return ((android.widget.ImageView) v).getDrawable() != null;
        }
        if (v instanceof android.widget.TextView) {
            android.widget.TextView tv = (android.widget.TextView) v;
            CharSequence txt = tv.getText();
            if (txt != null && txt.toString().trim().length() > 0) return true;
            android.graphics.drawable.Drawable[] cds = tv.getCompoundDrawablesRelative();
            if (cds != null) {
                for (android.graphics.drawable.Drawable d : cds) {
                    if (d != null) return true;
                }
            }
            // Check MaterialButton.getIcon() via reflection (safe fallback for R8/non-Material).
            try {
                java.lang.reflect.Method m = tv.getClass().getMethod("getIcon");
                if (m.invoke(tv) != null) return true;
            } catch (Throwable ignored) {
            }
            return false;
        }
        return v.getBackground() != null && v.isClickable();
    }

    private static String extractCandidateWord(android.view.View v) {
        if (v == null) return "";
        CharSequence cd = v.getContentDescription();
        if (cd != null && cd.length() > 0) {
            return cd.toString().trim();
        }
        if (v instanceof android.widget.TextView) {
            CharSequence t = ((android.widget.TextView) v).getText();
            if (t != null && t.length() > 0) {
                return t.toString().trim();
            }
        }
        return "";
    }

    private static float measureCandidateRelativeWidth(android.view.View v) {
        String word = extractCandidateWord(v);
        if (word.isEmpty()) return 0f;
        return candidateMeasurePaint.measureText(word);
    }

    private static float measureCandidateNaturalWidth(android.widget.TextView tv) {
        String word = extractCandidateWord(tv);
        if (word.isEmpty()) return 0f;
        android.text.TextPaint tp = tv.getPaint();
        if (tp != null && tp.getTextSize() > 1f) {
            return tp.measureText(word);
        }
        return candidateMeasurePaint.measureText(word);
    }

    /**
     * Overflow-aware candidate weights: keeps rock-steady symmetric {@code 1/activeCount} slots
     * whenever every active word fits comfortably inside its equal share, and borrows only the
     * needed spare width from shorter neighbors when a long word overflows. Empty slots collapse
     * to {@code 0f} so 1–2 active words fill the strip cleanly.
     */
    static float[] computeDynamicCandidateWeights(float[] neededWidthsPx, float availableRowWidthPx) {
        if (neededWidthsPx == null || neededWidthsPx.length == 0) return new float[0];
        if (availableRowWidthPx <= 0f) return computeDynamicCandidateWeights(neededWidthsPx);
        int n = neededWidthsPx.length;
        float[] weights = new float[n];
        if (n == 1) {
            weights[0] = 1f;
            return weights;
        }
        int nonEmpty = 0;
        for (int i = 0; i < n; i++) {
            if (neededWidthsPx[i] > 0.5f) nonEmpty++;
        }
        if (nonEmpty == 0) {
            java.util.Arrays.fill(weights, 1f / n);
            return weights;
        }
        if (nonEmpty < n) {
            float[] activeNeeded = new float[nonEmpty];
            int k = 0;
            for (int i = 0; i < n; i++) {
                if (neededWidthsPx[i] > 0.5f) activeNeeded[k++] = neededWidthsPx[i];
            }
            float[] activeWeights = computeDynamicCandidateWeights(activeNeeded, availableRowWidthPx);
            k = 0;
            for (int i = 0; i < n; i++) {
                weights[i] = neededWidthsPx[i] > 0.5f ? activeWeights[k++] : 0f;
            }
            return weights;
        }

        float equalPx = availableRowWidthPx / n;
        boolean anyOverflow = false;
        for (int i = 0; i < n; i++) {
            if (neededWidthsPx[i] > equalPx + 0.5f) {
                anyOverflow = true;
                break;
            }
        }
        if (!anyOverflow) {
            java.util.Arrays.fill(weights, 1f / n);
            return weights;
        }

        float minW = n == 2 ? 0.28f : (n == 3 ? 0.20f : Math.min(0.20f, 0.55f / n));
        float maxW = n == 2 ? 0.72f : (n == 3 ? 0.52f : Math.min(0.45f, 1.50f / n));
        float minSlotPx = minW * availableRowWidthPx;
        float maxSlotPx = maxW * availableRowWidthPx;

        float[] deficit = new float[n];
        float[] spare = new float[n];
        float totalDeficit = 0f;
        float totalSpare = 0f;
        for (int i = 0; i < n; i++) {
            float want = Math.min(neededWidthsPx[i], maxSlotPx);
            if (want > equalPx) {
                deficit[i] = want - equalPx;
                totalDeficit += deficit[i];
            } else {
                float floor = Math.max(neededWidthsPx[i], minSlotPx);
                if (equalPx > floor) {
                    spare[i] = equalPx - floor;
                    totalSpare += spare[i];
                }
            }
        }
        if (totalDeficit <= 0.5f || totalSpare <= 0.5f) {
            java.util.Arrays.fill(weights, 1f / n);
            return weights;
        }
        float transfer = Math.min(totalDeficit, totalSpare);
        for (int i = 0; i < n; i++) {
            float slotPx = equalPx;
            if (deficit[i] > 0f) {
                slotPx += transfer * (deficit[i] / totalDeficit);
            } else if (spare[i] > 0f) {
                slotPx -= transfer * (spare[i] / totalSpare);
            }
            weights[i] = slotPx / availableRowWidthPx;
        }
        return weights;
    }

    /**
     * Computes normalized proportional {@code LinearLayout.weight} values for candidate slots so
     * longer words borrow unused horizontal space from shorter neighbors while keeping short words
     * comfortably tappable.
     */
    static float[] computeDynamicCandidateWeights(float[] textWidths) {
        if (textWidths == null || textWidths.length == 0) return new float[0];
        int n = textWidths.length;
        float[] weights = new float[n];
        if (n == 1) {
            weights[0] = 1f;
            return weights;
        }
        // Count non-empty slots: if only 1 or 2 of 3 slots have words, collapse empty slots to 0
        // weight so active words expand cleanly across the full candidate strip instead of leaving
        // a giant blank gap on the right.
        int nonEmpty = 0;
        for (int i = 0; i < n; i++) {
            if (textWidths[i] > 0.5f) nonEmpty++;
        }
        if (nonEmpty == 0) {
            java.util.Arrays.fill(weights, 1f / n);
            return weights;
        }
        if (nonEmpty < n) {
            float[] activeWidths = new float[nonEmpty];
            int k = 0;
            for (int i = 0; i < n; i++) {
                if (textWidths[i] > 0.5f) activeWidths[k++] = textWidths[i];
            }
            float[] activeWeights = computeDynamicCandidateWeights(activeWidths);
            k = 0;
            for (int i = 0; i < n; i++) {
                weights[i] = textWidths[i] > 0.5f ? activeWeights[k++] : 0f;
            }
            return weights;
        }
        final float slotPad = 85f;
        float sum = 0f;
        for (int i = 0; i < n; i++) {
            float w = Math.max(0f, textWidths[i]) + slotPad;
            weights[i] = w;
            sum += w;
        }
        if (sum <= 0f) {
            java.util.Arrays.fill(weights, 1f / n);
            return weights;
        }
        for (int i = 0; i < n; i++) {
            weights[i] /= sum;
        }
        float minW = n == 2 ? 0.30f : (n == 3 ? 0.22f : Math.min(0.20f, 0.55f / n));
        float maxW = n == 2 ? 0.70f : (n == 3 ? 0.50f : Math.min(0.45f, 1.50f / n));
        // Clamp and redistribute leftover weight so all slots stay in [minW, maxW] and sum to 1.0.
        for (int pass = 0; pass < 4; pass++) {
            float clampedTotal = 0f;
            float freeTotal = 0f;
            boolean[] locked = new boolean[n];
            for (int i = 0; i < n; i++) {
                if (weights[i] < minW) {
                    weights[i] = minW;
                    locked[i] = true;
                    clampedTotal += minW;
                } else if (weights[i] > maxW) {
                    weights[i] = maxW;
                    locked[i] = true;
                    clampedTotal += maxW;
                } else {
                    freeTotal += weights[i];
                }
            }
            float remaining = 1f - clampedTotal;
            if (freeTotal <= 0.0001f) {
                // Every slot hit a bound; distribute any residual only to slots that have room.
                float residual = 1f - clampedTotal;
                if (Math.abs(residual) > 0.0005f) {
                    int eligible = 0;
                    for (int i = 0; i < n; i++) {
                        if ((residual > 0f && weights[i] < maxW - 0.0005f)
                                || (residual < 0f && weights[i] > minW + 0.0005f)) {
                            eligible++;
                        }
                    }
                    if (eligible > 0) {
                        float delta = residual / eligible;
                        for (int i = 0; i < n; i++) {
                            if ((residual > 0f && weights[i] < maxW - 0.0005f)
                                    || (residual < 0f && weights[i] > minW + 0.0005f)) {
                                weights[i] = Math.max(minW, Math.min(maxW, weights[i] + delta));
                            }
                        }
                    }
                }
                break;
            }
            if (Math.abs(remaining - freeTotal) < 0.0005f) {
                break;
            }
            float factor = remaining / freeTotal;
            for (int i = 0; i < n; i++) {
                if (!locked[i]) {
                    weights[i] *= factor;
                }
            }
        }
        return weights;
    }

    /**
     * Clamps {@code requestedFontScale} for the candidate text layer against exact probed ink
     * dimensions ({@code drawnTextWidthPx}, {@code drawnTextHeightPx}) and live slot dimensions
     * ({@code slotWidthPx}, {@code visibleSlotHeightPx}). Works uniformly across any screen width,
     * DPI, keyboard size, strip height, or custom decorative/serif font.
     */
    static float computeSafeCandidateTextScale(
            float requestedFontScale,
            float slotWidthPx,
            float visibleSlotHeightPx,
            float drawnTextWidthPx,
            float drawnTextHeightPx,
            float dp) {
        if (slotWidthPx <= 0f || visibleSlotHeightPx <= 0f) {
            return requestedFontScale;
        }
        float safeScale = requestedFontScale;
        float safeDp = Math.max(1f, dp);
        if (drawnTextWidthPx > 1f) {
            float marginX = Math.max(10f * safeDp, slotWidthPx * 0.05f);
            float availW = Math.max(1f, slotWidthPx - marginX);
            float maxScaleX = availW / drawnTextWidthPx;
            if (safeScale > maxScaleX) {
                safeScale = maxScaleX;
            }
        }
        if (drawnTextHeightPx > 1f) {
            float marginY = Math.max(4f * safeDp, visibleSlotHeightPx * 0.06f);
            float availH = Math.max(1f, visibleSlotHeightPx - marginY);
            float maxScaleY = availH / drawnTextHeightPx;
            if (safeScale > maxScaleY) {
                safeScale = maxScaleY;
            }
        }
        return Math.max(0.55f, safeScale);
    }

    /**
     * Clamps {@code requestedFontScale} for a single candidate slot so the scaled word stays inside
     * {@code slotWidthPx} with a safe horizontal margin and never clips or overlaps neighbors.
     */
    static float computeSafeCandidateScale(
            float requestedFontScale, float slotWidthPx, float measuredNaturalWidthPx, float dp) {
        if (requestedFontScale <= 1.0f || slotWidthPx <= 0f || measuredNaturalWidthPx <= 0f) {
            return requestedFontScale;
        }
        float safeMargin = Math.max(8f * Math.max(1f, dp), slotWidthPx * 0.06f);
        float maxVisualWidth = Math.max(1f, slotWidthPx - safeMargin);
        // SwiftKey's KeyDrawable auto-fits words wider than ~90% of slot width at 1.0x;
        // add a 1.12x typeface safety factor for wider decorative/serif theme fonts.
        float estDrawnWidth = Math.min(measuredNaturalWidthPx * 1.12f, slotWidthPx * 0.90f);
        if (estDrawnWidth <= 1f) return requestedFontScale;
        float maxSafeScale = maxVisualWidth / estDrawnWidth;
        return Math.min(requestedFontScale, Math.max(1.0f, maxSafeScale));
    }

    private static PorterDuffColorFilter cachedColorFilter(int color) {
        PorterDuffColorFilter cf = contrastFilterCache.get(color);
        if (cf == null) {
            cf = new PorterDuffColorFilter(color, PorterDuff.Mode.SRC_IN);
            if (contrastFilterCache.size() > 16) contrastFilterCache.clear();
            contrastFilterCache.put(color, cf);
        }
        return cf;
    }

    /**
     * Draws a key label/hint drawable recolored via {@code SRC_IN} with a subtle contrast shadow
     * so text remains legible on top of custom key background images without mutating shared
     * theme drawables.
     */
    private static void drawContrastLayer(Drawable layer, Rect bounds, Canvas canvas,
                                          int color, boolean withShadow,
                                          float dx, float dy, float scale, float pivotX, float pivotY) {
        drawContrastLayer(layer, bounds, canvas, color, withShadow, dx, dy, scale, scale, pivotX, pivotY);
    }

    private static void drawContrastLayer(Drawable layer, Rect bounds, Canvas canvas,
                                          int color, boolean withShadow,
                                          float dx, float dy, float scaleX, float scaleY, float pivotX, float pivotY) {
        if (layer == null || bounds == null || bounds.isEmpty()) return;
        if (withShadow) {
            int lum = ((color >> 16) & 0xFF) * 299 + ((color >> 8) & 0xFF) * 587 + (color & 0xFF) * 114;
            int alpha = (color >>> 24) & 0xFF;
            int shadowAlpha = Math.max(24, (alpha * (lum > 140000 ? 175 : 140)) / 255);
            int shadowColor = (shadowAlpha << 24) | (lum > 140000 ? 0x000000 : 0xFFFFFF);
            contrastShadowPaint.setColorFilter(cachedColorFilter(shadowColor));
            int sSave = canvas.saveLayer(bounds.left, bounds.top, bounds.right, bounds.bottom, contrastShadowPaint);
            try {
                canvas.clipRect(bounds);
                float off = Math.max(1f, GLASS_DP * 0.9f);
                canvas.translate(dx, dy + off);
                if (scaleX != 1f || scaleY != 1f) canvas.scale(scaleX, scaleY, pivotX, pivotY);
                layer.draw(canvas);
            } finally {
                canvas.restoreToCount(sSave);
            }
        }
        contrastLabelPaint.setColorFilter(cachedColorFilter(color));
        int save = canvas.saveLayer(bounds.left, bounds.top, bounds.right, bounds.bottom, contrastLabelPaint);
        try {
            canvas.clipRect(bounds);
            if (dx != 0f || dy != 0f) canvas.translate(dx, dy);
            if (scaleX != 1f || scaleY != 1f) canvas.scale(scaleX, scaleY, pivotX, pivotY);
            layer.draw(canvas);
        } finally {
            canvas.restoreToCount(save);
        }
    }

    /** Center-crops and draws an image filling the visible keycap with matching rounded corners. */
    private static void drawFillKeyBitmap(LayerDrawable drawable, State state, Bitmap bmp, Canvas canvas) {
        if (bmp == null || bmp.isRecycled()) return;
        int bw = bmp.getWidth();
        int bh = bmp.getHeight();
        if (bw <= 0 || bh <= 0) return;

        boolean gotBg = state != null && drawnBackground(state, fillIconDst, fillIconRadii, 5f);
        if (!gotBg || fillIconDst.width() < 4f || fillIconDst.height() < 4f) {
            fillIconDst.set(drawable.getBounds());
            Arrays.fill(fillIconRadii, 5f * GLASS_DP);
        }
        float dw = fillIconDst.width();
        float dh = fillIconDst.height();
        if (dw < 2f || dh < 2f) return;

        float scale = Math.max(dw / bw, dh / bh);
        float cropW = dw / scale;
        float cropH = dh / scale;
        int sl = Math.max(0, Math.round((bw - cropW) * 0.5f));
        int st = Math.max(0, Math.round((bh - cropH) * 0.5f));
        int sr = Math.min(bw, Math.max(sl + 1, Math.round((bw + cropW) * 0.5f)));
        int sb = Math.min(bh, Math.max(st + 1, Math.round((bh + cropH) * 0.5f)));
        fillIconSrc.set(sl, st, sr, sb);

        fillIconClip.reset();
        fillIconClip.addRoundRect(fillIconDst, fillIconRadii, android.graphics.Path.Direction.CW);
        int save = canvas.save();
        try {
            canvas.clipPath(fillIconClip);
            langIconPaint.setColorFilter(null);
            canvas.drawBitmap(bmp, fillIconSrc, fillIconDst, langIconPaint);
        } finally {
            canvas.restoreToCount(save);
        }
    }

    static String resolveEffectiveMainLabel(String probedText, boolean isSpace, boolean isNumberPad, int width, int height) {
        if (isSpace) return "SwiftKey";
        if (!isNumberPad && height > 0 && width > height * 2.1f && isLanguageSwitchLabel(probedText)) {
            return "SwiftKey";
        }
        return isNumberPad ? ThemeStudioEngine.numberPadLabel(probedText) : probedText;
    }

    private static ThemeStudioRuntime.KeyIconRule resolveCustomKeyIconRule(Drawable mainLayer, State state, Rect bounds) {
        int ver = ThemeStudioRuntime.langKeyIconVersion();
        if (!state.langChecked || state.langCheckVersion != ver || state.langCheckedDrawable != mainLayer
                || state.mainLabel == null) {
            state.langCheckVersion = ver;
            state.langCheckedDrawable = mainLayer;
            state.customIcon = null;
            state.customIconRule = null;
            state.mainLabel = null;
            langTextProbe.reset();
            try {
                mainLayer.draw(langTextProbe);
                String probed = langTextProbe.text;
                int bw = bounds != null ? bounds.width() : 0;
                int bh = bounds != null ? bounds.height() : 0;
                boolean spaceKey = state.space
                        || (!state.numberPad && bh > 0 && bw > bh * 2.1f && isLanguageSwitchLabel(probed));
                state.mainLabel = resolveEffectiveMainLabel(probed, state.space, state.numberPad, bw, bh);
                state.langChecked = state.mainLabel != null && !state.mainLabel.isEmpty();
                ThemeStudioRuntime.KeyIconRule matched = spaceKey
                        ? ThemeStudioRuntime.spaceIconRule()
                        : ThemeStudioRuntime.findKeyIconRuleForLabel(state.mainLabel);
                if (matched != null) {
                    state.customIconRule = matched;
                    state.customIcon = matched.bitmap;
                    state.langTextColor = langTextProbe.color;
                }
            } catch (Throwable ignored) {
                state.langChecked = false;
                state.customIcon = null;
                state.customIconRule = null;
            }
        }
        return state.customIconRule;
    }

    private static boolean drawFitKeyIcon(
            LayerDrawable drawable, Drawable mainLayer, State state, ThemeStudioRuntime.KeyIconRule rule,
            Canvas canvas, float cx, float cy, float mainScale, float mainDx, float mainDy) {
        Bitmap icon = rule != null ? rule.bitmap : null;
        if (icon == null || icon.isRecycled()) return false;

        Rect area = mainLayer.getBounds();
        if (area.isEmpty()) area = drawable.getBounds();
        float maxSide = Math.min(area.width(), area.height()) * ThemeStudioRuntime.keyIconScale() * mainScale;
        if (maxSide <= 1f) return false;

        float iw = icon.getWidth();
        float ih = icon.getHeight();
        if (iw <= 0f || ih <= 0f) return false;
        float fit = Math.min(maxSide / iw, maxSide / ih);
        float dw = iw * fit;
        float dh = ih * fit;
        float centerX = cx + mainDx + drawable.getBounds().width() * ThemeStudioRuntime.labelOffsetX(state.mainLabel);
        float centerY = cy + mainDy + drawable.getBounds().height() * ThemeStudioRuntime.labelOffsetY(state.mainLabel);
        langIconDst.set(centerX - dw / 2f, centerY - dh / 2f, centerX + dw / 2f, centerY + dh / 2f);

        Integer tint = ThemeStudioRuntime.resolveIconTintColor(rule, state.langTextColor);
        if (tint != null) {
            langIconPaint.setColorFilter(new PorterDuffColorFilter(tint, PorterDuff.Mode.SRC_IN));
        } else {
            langIconPaint.setColorFilter(null);
        }
        canvas.drawBitmap(icon, null, langIconDst, langIconPaint);
        return true;
    }

    static boolean isLanguageSwitchLabel(String raw) {
        if (raw == null) return false;
        String s = raw.trim().toUpperCase(Locale.US);
        if (s.isEmpty() || s.length() > 10) return false;
        String compact = s.replace(" ", "").replace("/", "").replace("-", "")
                .replace("·", "").replace("•", "").replace(".", "")
                .replace(",", "").replace("|", "").replace("\\", "")
                .replace("\n", "").replace("\r", "");
        return "EN".equals(compact)
                || "RU".equals(compact)
                || "ENRU".equals(compact)
                || "RUEN".equals(compact)
                || "ENG".equals(compact)
                || "RUS".equals(compact)
                || "РУС".equals(compact)
                || "АНГ".equals(compact);
    }

    private static void probeLiveFontMetrics(LayerDrawable drawable) {
        Rect b = drawable.getBounds();
        int h = b.height();
        if (h <= 20) return;
        Drawable layer1 = drawable.getDrawable(1);
        if (layer1 == null) return;
        Drawable mainLayer = layer1;
        Drawable hintLayer = null;
        if (layer1 instanceof StackedLabels) {
            StackedLabels sl = (StackedLabels) layer1;
            hintLayer = sl.patch_hint();
            mainLayer = sl.patch_letter();
        } else if (drawable.getNumberOfLayers() > 2) {
            hintLayer = drawable.getDrawable(2);
        }
        if (mainLayer != null && ThemeStudioRuntime.liveMainTextSizeRatio() <= 0f) {
            langTextProbe.reset();
            try {
                mainLayer.draw(langTextProbe);
                if (langTextProbe.text != null && langTextProbe.text.length() == 1
                        && Character.isLetter(langTextProbe.text.charAt(0))
                        && langTextProbe.textSize > 0f) {
                    ThemeStudioRuntime.captureLiveMainFont(
                            langTextProbe.typeface, langTextProbe.textSize / h, langTextProbe.textScaleX);
                }
            } catch (Throwable ignored) {
            }
        }
        if (hintLayer != null && ThemeStudioRuntime.liveHintTextSizeRatio() <= 0f) {
            langTextProbe.reset();
            try {
                hintLayer.draw(langTextProbe);
                if (langTextProbe.text != null && !langTextProbe.text.isEmpty()
                        && langTextProbe.textSize > 0f) {
                    ThemeStudioRuntime.captureLiveHintFont(
                            langTextProbe.typeface, langTextProbe.textSize / h);
                }
            } catch (Throwable ignored) {
            }
        }
    }

    /** Records the first drawn text string, its paint metrics, and mapped bounds without drawing pixels. */
    private static final class LabelTextProbe extends Canvas {
        String text;
        int color = 0xFFFFFFFF;
        android.graphics.Typeface typeface;
        float textSize;
        float textScaleX = 1f;
        boolean hasPos;
        float drawLeft, drawRight, drawTop, drawBottom;
        private final android.graphics.Matrix probeMatrix = new android.graphics.Matrix();
        private final RectF probeRect = new RectF();
        private final Rect probeInk = new Rect();
        private final Paint.FontMetrics probeFm = new Paint.FontMetrics();

        void reset() {
            text = null;
            color = 0xFFFFFFFF;
            typeface = null;
            textSize = 0f;
            textScaleX = 1f;
            hasPos = false;
            drawLeft = drawRight = drawTop = drawBottom = 0f;
            try {
                setMatrix(null);
            } catch (Throwable ignored) {
            }
        }

        private void capture(CharSequence drawn, float x, float y, Paint drawnWith) {
            if (drawn == null || drawn.length() == 0) return;
            if (text == null) {
                text = drawn.toString();
                if (drawnWith != null) {
                    color = drawnWith.getColor();
                    typeface = drawnWith.getTypeface();
                    textSize = drawnWith.getTextSize();
                    textScaleX = drawnWith.getTextScaleX();
                }
            }
            if (drawnWith != null) {
                try {
                    float tw = drawnWith.measureText(drawn, 0, drawn.length());
                    Paint.Align align = drawnWith.getTextAlign();
                    float left;
                    float right;
                    if (align == Paint.Align.RIGHT) {
                        left = x - tw;
                        right = x;
                    } else if (align == Paint.Align.CENTER) {
                        left = x - tw * 0.5f;
                        right = x + tw * 0.5f;
                    } else {
                        left = x;
                        right = x + tw;
                    }
                    String s = drawn.toString();
                    probeInk.setEmpty();
                    drawnWith.getTextBounds(s, 0, s.length(), probeInk);
                    if (!probeInk.isEmpty()) {
                        float inkLeft = left + probeInk.left;
                        float inkRight = left + probeInk.right;
                        if (inkRight <= inkLeft) {
                            inkLeft = left;
                            inkRight = right;
                        }
                        probeRect.set(inkLeft, y + probeInk.top, inkRight, y + probeInk.bottom);
                    } else {
                        drawnWith.getFontMetrics(probeFm);
                        probeRect.set(left, y + probeFm.ascent, right, y + probeFm.descent);
                    }
                    getMatrix(probeMatrix);
                    if (!probeMatrix.isIdentity()) {
                        probeMatrix.mapRect(probeRect);
                    }
                    if (!hasPos) {
                        drawLeft = probeRect.left;
                        drawRight = probeRect.right;
                        drawTop = probeRect.top;
                        drawBottom = probeRect.bottom;
                        hasPos = true;
                    } else {
                        if (probeRect.left < drawLeft) drawLeft = probeRect.left;
                        if (probeRect.right > drawRight) drawRight = probeRect.right;
                        if (probeRect.top < drawTop) drawTop = probeRect.top;
                        if (probeRect.bottom > drawBottom) drawBottom = probeRect.bottom;
                    }
                } catch (Throwable ignored) {
                }
            }
        }

        @Override
        public void drawText(String text, float x, float y, Paint paint) {
            capture(text, x, y, paint);
        }

        @Override
        public void drawText(String text, int start, int end, float x, float y, Paint paint) {
            capture(text.substring(start, end), x, y, paint);
        }

        @Override
        public void drawText(char[] text, int index, int count, float x, float y, Paint paint) {
            capture(new String(text, index, count), x, y, paint);
        }

        @Override
        public void drawText(CharSequence text, int start, int end, float x, float y, Paint paint) {
            capture(text.subSequence(start, end), x, y, paint);
        }

        @Override
        public void drawTextRun(char[] text, int index, int count, int contextIndex, int contextCount,
                                float x, float y, boolean isRtl, Paint paint) {
            capture(new String(text, index, count), x, y, paint);
        }

        @Override
        public void drawTextRun(CharSequence text, int start, int end, int contextStart, int contextEnd,
                                float x, float y, boolean isRtl, Paint paint) {
            capture(text.subSequence(start, end), x, y, paint);
        }
    }

    static State stateOf(Drawable drawable, boolean create) {
        if (!(drawable instanceof KeyDrawable)) return null;
        KeyDrawable key = (KeyDrawable) drawable;
        Object state = key.patch_getKeyDrawState();
        if (state instanceof State) return (State) state;
        if (!create) return null;

        State created = new State();
        key.patch_setKeyDrawState(created);
        return created;
    }

    /**
     * The visible background of a key drawn in its last draw, in that draw's coordinates.
     *
     * @return false if the key has not drawn, or its theme background paints nothing.
     */
    static boolean drawnBackground(State state, RectF outRect, float[] outRadii, float fallbackRadius) {
        if (!state.drawn || state.backgroundDrawable == null || state.background.isEmpty()) return false;

        Rect background = state.background;
        Shape shape = state.drawnShape();
        outRect.set(background.left + shape.left, background.top + shape.top,
                background.right - shape.right, background.bottom - shape.bottom);
        fillRadii(shape, outRect, outRadii, fallbackRadius);
        return shape.visible && outRect.width() >= 1f && outRect.height() >= 1f;
    }

    /**
     * Finds the visible background of a key in the caller's coordinates.
     *
     * @param keyDrawable        The key's drawable (from the key, for the current theme).
     * @param area               Where the key drawable's bounds lie (the key's full area).
     * @param fallbackBackground Where SwiftKey's layout puts the background layer, used if the key
     *                           has not drawn this drawable yet. May be null.
     * @return A mask of {@link #VISIBLE} and {@link #FROM_DRAW}. outRect is always set.
     */
    public static int visibleBackground(Drawable keyDrawable, RectF area, RectF fallbackBackground,
                                        float fallbackRadius, RectF outRect, float[] outRadii) {
        RectF background = fallbackBackground != null ? fallbackBackground : area;
        outRect.set(background);

        Drawable layer = null;
        if (keyDrawable instanceof LayerDrawable && ((LayerDrawable) keyDrawable).getNumberOfLayers() > 0) {
            layer = ((LayerDrawable) keyDrawable).getDrawable(0);
        }
        if (layer == null) {
            fillRadii(null, outRect, outRadii, fallbackRadius);
            return VISIBLE;
        }

        int flags = 0;
        Shape shape;
        State state = stateOf(keyDrawable, false);
        if (state != null && state.drawn && state.backgroundDrawable == layer
                && !state.bounds.isEmpty() && !state.background.isEmpty()) {
            // The background's bounds as drawn, relative to the key drawable's.
            Rect bounds = state.bounds;
            Rect drawn = state.background;
            outRect.set(area.left + (drawn.left - bounds.left), area.top + (drawn.top - bounds.top),
                    area.right - (bounds.right - drawn.right), area.bottom - (bounds.bottom - drawn.bottom));
            shape = state.drawnShape();
            flags |= FROM_DRAW;
        } else {
            shape = shapeOf(layer, Math.round(outRect.width()), Math.round(outRect.height()));
        }

        outRect.set(outRect.left + shape.left, outRect.top + shape.top,
                outRect.right - shape.right, outRect.bottom - shape.bottom);
        fillRadii(shape, outRect, outRadii, fallbackRadius);
        if (shape.visible && outRect.width() >= 1f && outRect.height() >= 1f) flags |= VISIBLE;
        return flags;
    }

    private static void fillRadii(Shape shape, RectF rect, float[] out, float fallbackRadius) {
        float max = Math.max(0f, Math.min(rect.width(), rect.height()) / 2f);
        if (shape == null || shape.radii == null) {
            Arrays.fill(out, Math.min(fallbackRadius, max));
            return;
        }
        for (int i = 0; i < 8; i++) out[i] = Math.max(0f, Math.min(shape.radii[i], max));
    }

    // region Measuring

    private static final class ShapeKey {
        Drawable drawable;
        int width, height;

        ShapeKey set(Drawable drawable, int width, int height) {
            this.drawable = drawable;
            this.width = width;
            this.height = height;
            return this;
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof ShapeKey)) return false;
            ShapeKey other = (ShapeKey) o;
            return drawable == other.drawable && width == other.width && height == other.height;
        }

        @Override
        public int hashCode() {
            return (System.identityHashCode(drawable) * 31 + width) * 31 + height;
        }
    }

    // Theme drawables are shared by every key of a style, so a few entries cover a keyboard.
    private static final HashMap<ShapeKey, Shape> shapes = new HashMap<>();
    private static final ShapeKey lookup = new ShapeKey();

    static Shape shapeOf(Drawable drawable, int width, int height) {
        if (drawable == null || width <= 0 || height <= 0) return Shape.INVISIBLE;

        Shape shape = shapes.get(lookup.set(drawable, width, height));
        lookup.drawable = null;
        if (shape != null) return shape;

        try {
            shape = measure(drawable, width, height, 0);
        } catch (Throwable t) {
            Log.e(TAG, "Could not measure a key background", t);
            shape = new Shape(true, 0, 0, 0, 0, null);
        }

        if (shapes.size() > 256) shapes.clear();
        shapes.put(new ShapeKey().set(drawable, width, height), shape);
        return shape;
    }

    private static Shape measure(Drawable drawable, int width, int height, int depth) {
        if (drawable == null || width <= 0 || height <= 0) return Shape.INVISIBLE;
        if (depth > 6) return new Shape(true, 0, 0, 0, 0, null);

        if (drawable instanceof GradientDrawable) {
            return new Shape(true, 0, 0, 0, 0, shapeRadii((GradientDrawable) drawable, width, height));
        }

        if (drawable instanceof ColorDrawable) {
            return ((ColorDrawable) drawable).getAlpha() == 0
                    ? Shape.INVISIBLE
                    : new Shape(true, 0, 0, 0, 0, new float[8]);
        }

        // StateListDrawable and friends: the state currently shown.
        if (drawable instanceof DrawableContainer) {
            Drawable current = drawable.getCurrent();
            if (current == null) return Shape.INVISIBLE;
            if (current != drawable) return measure(current, width, height, depth + 1);
        }

        if (drawable instanceof LayerDrawable) {
            Shape shape = measureLayers((LayerDrawable) drawable, width, height, depth);
            if (shape != null) return shape;
        }

        // 9-patches, bitmaps, wrappers whose insets aren't readable: look at the pixels.
        return raster(drawable, width, height);
    }

    /** Null when the layers are laid out in a way this doesn't model. */
    private static Shape measureLayers(LayerDrawable layers, int width, int height, int depth) {
        int count = layers.getNumberOfLayers();
        if (count == 0) return Shape.INVISIBLE;

        Rect padding = new Rect();
        float left = Float.MAX_VALUE, top = Float.MAX_VALUE, right = Float.MAX_VALUE, bottom = Float.MAX_VALUE;
        float[] radii = null;
        float largest = -1f;
        boolean visible = false;

        for (int i = 0; i < count; i++) {
            if (layers.getLayerGravity(i) != Gravity.NO_GRAVITY
                    || layers.getLayerWidth(i) >= 0 || layers.getLayerHeight(i) >= 0) {
                return null;
            }
            // Layers nest inside the padding of the layers before them.
            if (i > 0) {
                Drawable previous = layers.getDrawable(i - 1);
                if (previous != null && previous.getPadding(padding)
                        && (padding.left | padding.top | padding.right | padding.bottom) != 0) {
                    return null;
                }
            }

            int insetLeft = layers.getLayerInsetLeft(i);
            int insetRight = layers.getLayerInsetRight(i);
            int start = layers.getLayerInsetStart(i);
            int end = layers.getLayerInsetEnd(i);
            // Keys are laid out left to right; INSET_UNDEFINED is Integer.MIN_VALUE.
            if (start != Integer.MIN_VALUE) insetLeft = start;
            if (end != Integer.MIN_VALUE) insetRight = end;
            int insetTop = layers.getLayerInsetTop(i);
            int insetBottom = layers.getLayerInsetBottom(i);

            int layerWidth = width - insetLeft - insetRight;
            int layerHeight = height - insetTop - insetBottom;
            Shape child = measure(layers.getDrawable(i), layerWidth, layerHeight, depth + 1);
            if (!child.visible) continue;

            float childLeft = insetLeft + child.left;
            float childTop = insetTop + child.top;
            float childRight = insetRight + child.right;
            float childBottom = insetBottom + child.bottom;
            left = Math.min(left, childLeft);
            top = Math.min(top, childTop);
            right = Math.min(right, childRight);
            bottom = Math.min(bottom, childBottom);
            visible = true;

            // The biggest layer gives the outline its corners.
            float area = (width - childLeft - childRight) * (height - childTop - childBottom);
            if (area > largest) {
                largest = area;
                radii = child.radii;
            }
        }

        return visible ? new Shape(true, left, top, right, bottom, radii) : Shape.INVISIBLE;
    }

    private static float[] shapeRadii(GradientDrawable shape, int width, int height) {
        float max = Math.min(width, height) / 2f;
        float[] out = new float[8];
        if (shape.getShape() == GradientDrawable.OVAL) {
            Arrays.fill(out, max);
            return out;
        }
        if (shape.getShape() != GradientDrawable.RECTANGLE) return null;

        // Null unless the theme set per-corner radii.
        float[] radii = shape.getCornerRadii();
        if (radii != null && radii.length == 8) {
            for (int i = 0; i < 8; i++) out[i] = Math.max(0f, Math.min(radii[i], max));
        } else {
            Arrays.fill(out, Math.max(0f, Math.min(shape.getCornerRadius(), max)));
        }
        return out;
    }

    /** Draws the drawable into an alpha mask and finds its mostly opaque box and corner rounding. */
    private static Shape raster(Drawable drawable, int width, int height) {
        float scale = 1f;
        long pixels = (long) width * height;
        if (pixels > MAX_RASTER_PIXELS) scale = (float) Math.sqrt(MAX_RASTER_PIXELS / (double) pixels);
        int maskWidth = Math.max(1, Math.round(width * scale));
        int maskHeight = Math.max(1, Math.round(height * scale));

        Bitmap mask = Bitmap.createBitmap(maskWidth, maskHeight, Bitmap.Config.ALPHA_8);
        float scaleX = maskWidth / (float) width;
        float scaleY = maskHeight / (float) height;
        Canvas canvas = new Canvas(mask);
        canvas.scale(scaleX, scaleY);

        // Shared drawable: borrow it at this size and put its bounds back.
        Rect saved = drawable.copyBounds();
        try {
            drawable.setBounds(0, 0, width, height);
            drawable.draw(canvas);
        } finally {
            drawable.setBounds(saved);
        }

        int rowBytes = mask.getRowBytes();
        byte[] alpha = new byte[rowBytes * maskHeight];
        mask.copyPixelsToBuffer(ByteBuffer.wrap(alpha));
        mask.recycle();

        int max = 0;
        for (byte a : alpha) max = Math.max(max, a & 0xFF);
        if (max == 0) return Shape.INVISIBLE;
        // The visible edge is where it's at least half as opaque as the body. Below that is shadow.
        int threshold = Math.max(1, (max + 1) / 2);

        int minX = maskWidth, minY = maskHeight, maxX = -1, maxY = -1;
        for (int y = 0; y < maskHeight; y++) {
            int row = y * rowBytes;
            for (int x = 0; x < maskWidth; x++) {
                if ((alpha[row + x] & 0xFF) < threshold) continue;
                if (x < minX) minX = x;
                if (x > maxX) maxX = x;
                if (y < minY) minY = y;
                if (y > maxY) maxY = y;
            }
        }
        if (maxX < 0) return Shape.INVISIBLE;

        // Walk in diagonally from each corner of the box to the edge. A corner of radius r
        // meets the diagonal r * (1 - 1/sqrt 2) in on each axis.
        int reach = Math.min(maxX - minX, maxY - minY) / 2;
        float[] radii = new float[8];
        int[][] corners = {{minX, minY, 1, 1}, {maxX, minY, -1, 1}, {maxX, maxY, -1, -1}, {minX, maxY, 1, -1}};
        for (int c = 0; c < 4; c++) {
            int x = corners[c][0], y = corners[c][1];
            int step = 0;
            while (step < reach && (alpha[(y + step * corners[c][3]) * rowBytes + x + step * corners[c][2]] & 0xFF) < threshold) {
                step++;
            }
            float radius = step / (1f - 0.70710678f) / ((scaleX + scaleY) / 2f);
            radii[c * 2] = radius;
            radii[c * 2 + 1] = radius;
        }

        return new Shape(true, minX / scaleX, minY / scaleY,
                width - (maxX + 1) / scaleX, height - (maxY + 1) / scaleY, radii);
    }

    // endregion
}
