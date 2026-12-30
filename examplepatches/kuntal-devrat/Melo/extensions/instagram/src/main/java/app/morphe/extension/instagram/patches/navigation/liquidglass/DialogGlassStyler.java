package app.morphe.extension.instagram.patches.navigation.liquidglass;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.RecordingCanvas;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.InsetDrawable;
import android.os.Build;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.FrameLayout;

import app.morphe.extension.instagram.constants.UI;
import app.morphe.extension.instagram.settings.preference.widgets.InstagramPreferenceStyle;

/**
 * Applies Liquid Glass styling to floating {@link Dialog} windows (such as Piko's Download
 * options menu, list pickers, and AlertDialogs) that render outside the main Activity window.
 */
public final class DialogGlassStyler {
    private DialogGlassStyler() {
    }

    public static void apply(Dialog dialog) {
        if (dialog == null) return;
        try {
            if (!LiquidGlassNavBar.effectsActive() || !LiquidGlassNavBar.glassOtherSheets()) return;
            Window window = dialog.getWindow();
            if (window == null) return;

            View decor = window.getDecorView();
            float density = decor.getResources().getDisplayMetrics().density;
            boolean dark = resolveDarkMode(decor);

            boolean blurBehind = false;
            window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                WindowManager wm = dialog.getContext().getSystemService(WindowManager.class);
                blurBehind = wm != null && wm.isCrossWindowBlurEnabled();
                if (blurBehind) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND);
                    WindowManager.LayoutParams lp = window.getAttributes();
                    lp.setBlurBehindRadius(Math.round(32 * density));
                    window.setAttributes(lp);
                }
            }
            window.setDimAmount(blurBehind ? 0.40f : 0.56f);

            final boolean useBlurBehind = blurBehind;
            final Rect origDecorPadding = new Rect(
                    decor.getPaddingLeft(), decor.getPaddingTop(),
                    decor.getPaddingRight(), decor.getPaddingBottom());
            final Drawable origBg = decor.getBackground();
            if (origBg != null) {
                Rect bgPad = new Rect();
                if (origBg.getPadding(bgPad)) {
                    if (origDecorPadding.left == 0 && origDecorPadding.right == 0
                            && origDecorPadding.top == 0 && origDecorPadding.bottom == 0) {
                        origDecorPadding.set(bgPad);
                    }
                }
            }
            final boolean[] windowCleared = new boolean[1];
            final Runnable applyStyle = () -> styleWindowTree(
                    window, decor, density, dark, useBlurBehind, origDecorPadding, windowCleared);

            decor.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> applyStyle.run());
            decor.post(applyStyle);
        } catch (Throwable t) {
            Log.e(LiquidGlassNavBar.TAG, "Failed to apply dialog glass", t);
        }
    }

    /**
     * Styles a single {@link Dialog} surface lazily after it has laid out, turning opaque neutral
     * card containers into translucent glass with a subtle top highlight rim while leaving CTA
     * buttons untouched. Never leaves the dialog window transparent without a styled card surface.
     */
    private static void styleWindowTree(
            Window window,
            View decor,
            float density,
            boolean dark,
            boolean blurBehind,
            Rect origDecorPadding,
            boolean[] windowCleared
    ) {
        if (decor.getWidth() <= 0 || decor.getHeight() <= 0) return;
        int minCardW = Math.round(decor.getWidth() * 0.55f);
        View card = findDialogCard(decor, minCardW, 0);
        boolean usedFallback = false;
        if (card == null) {
            card = findFallbackDialogCard(decor, minCardW);
            usedFallback = card != null;
        }
        if (card == null) return;

        Drawable bg = card.getBackground();
        if (!hasGlassCard(bg)) {
            float lum = usedFallback ? -1f : ShareSheetGlass.luminance(bg);
            boolean cardDark = lum >= 0f ? lum < 0.4f : dark;
            float cornerPx = 22f * density;
            Drawable glass = new GlassCardDrawable(cardDark, cornerPx, density, blurBehind);
            if (card == decor && !isRectEmpty(origDecorPadding)) {
                card.setBackground(new InsetDrawable(
                        glass,
                        origDecorPadding.left, origDecorPadding.top,
                        origDecorPadding.right, origDecorPadding.bottom));
            } else {
                FrostedPillDrawable.setBackgroundKeepingPadding(card, glass);
                card.setClipToOutline(true);
            }
        }
        if (!windowCleared[0]) {
            windowCleared[0] = true;
            window.setBackgroundDrawableResource(android.R.color.transparent);
            if (card != decor && !isRectEmpty(origDecorPadding)) {
                decor.setPadding(
                        origDecorPadding.left, origDecorPadding.top,
                        origDecorPadding.right, origDecorPadding.bottom);
            }
        }
        clearInnerNeutralBackgrounds(card, card.getWidth(), dark, 0);
    }

    private static boolean hasGlassCard(Drawable bg) {
        if (bg instanceof GlassCardDrawable) return true;
        if (bg instanceof InsetDrawable) {
            return ((InsetDrawable) bg).getDrawable() instanceof GlassCardDrawable;
        }
        return false;
    }

    private static boolean isRectEmpty(Rect r) {
        return r == null || (r.left == 0 && r.top == 0 && r.right == 0 && r.bottom == 0);
    }

    private static View findFallbackDialogCard(View decor, int minW) {
        int parentPanelId = decor.getResources().getIdentifier("parentPanel", "id", "android");
        if (parentPanelId != 0) {
            View panel = decor.findViewById(parentPanelId);
            if (panel != null && panel.getVisibility() == View.VISIBLE && panel.getWidth() >= minW) {
                return panel;
            }
        }
        View content = decor.findViewById(android.R.id.content);
        if (content instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) content;
            for (int i = 0, n = g.getChildCount(); i < n; i++) {
                View child = g.getChildAt(i);
                if (child.getVisibility() == View.VISIBLE && child.getWidth() >= minW) {
                    return child;
                }
            }
        }
        return decor;
    }

    private static View findDialogCard(View v, int minW, int depth) {
        if (v.getVisibility() != View.VISIBLE || depth > 8) return null;
        if (depth > 0 && v.getWidth() >= minW) {
            Drawable bg = v.getBackground();
            if (bg instanceof GlassCardDrawable) return v;
            if (ShareSheetGlass.isOpaqueish(bg) && ShareSheetGlass.isNeutralBackground(bg)) {
                return v;
            }
        }
        if (!(v instanceof ViewGroup)) return null;
        ViewGroup g = (ViewGroup) v;
        for (int i = 0, n = g.getChildCount(); i < n; i++) {
            View found = findDialogCard(g.getChildAt(i), minW, depth + 1);
            if (found != null) return found;
        }
        return null;
    }

    private static void clearInnerNeutralBackgrounds(View v, int cardW, boolean dark, int depth) {
        if (depth > 0 && !(v instanceof Button) && !(v instanceof CompoundButton)) {
            Drawable bg = v.getBackground();
            if (!(bg instanceof GlassCardDrawable) && ShareSheetGlass.isOpaqueish(bg)
                    && ShareSheetGlass.isNeutralBackground(bg) && v.getWidth() >= cardW * 0.65f) {
                FrostedPillDrawable.setBackgroundKeepingPadding(v, null);
            }
        }
        if (depth >= 8 || !(v instanceof ViewGroup)) return;
        ViewGroup g = (ViewGroup) v;
        for (int i = 0, n = g.getChildCount(); i < n; i++) {
            clearInnerNeutralBackgrounds(g.getChildAt(i), cardW, dark, depth + 1);
        }
    }

    private static boolean resolveDarkMode(View decor) {
        try {
            return UI.isDarkMode();
        } catch (Throwable ignored) {
            return isNightMode(decor);
        }
    }

    private static boolean isNightMode(View decor) {
        int mode = decor.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return mode == Configuration.UI_MODE_NIGHT_YES;
    }

    /**
     * Drawable card surface used inside Piko settings search pills, floating headers, and dialogs.
     */
    @SuppressLint("NewApi")
    public static final class GlassCardDrawable extends Drawable {
        private final float cornerPx;
        private final float density;
        private final boolean dark;
        private final boolean blurBehind;
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private LinearGradient rimShader;
        private int lastW;

        public GlassCardDrawable(boolean dark, float cornerPx, float density) {
            this(dark, cornerPx, density, true);
        }

        public GlassCardDrawable(boolean dark, float cornerPx, float density, boolean blurBehind) {
            this.dark = dark;
            this.cornerPx = cornerPx;
            this.density = density;
            this.blurBehind = blurBehind;
            rimPaint.setStyle(Paint.Style.STROKE);
            rimPaint.setStrokeWidth(Math.max(1f, density * 0.9f));
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.isEmpty()) return;
            int w = b.width();
            rect.set(b.left, b.top, b.right, b.bottom);

            int fill = blurBehind
                    ? (dark ? 0xD113161E : 0xDBFFFFFF)
                    : (dark ? 0xEA161A22 : 0xF0FFFFFF);
            fillPaint.setColor(fill);
            canvas.drawRoundRect(rect, cornerPx, cornerPx, fillPaint);

            if (rimShader == null || lastW != w) {
                lastW = w;
                int edge = dark ? 0x3DFFFFFF : 0x55FFFFFF;
                int mid = dark ? 0x16FFFFFF : 0x22FFFFFF;
                rimShader = new LinearGradient(0f, b.top, 0f, b.bottom,
                        new int[]{edge, mid, edge >>> 1}, new float[]{0f, 0.45f, 1f}, Shader.TileMode.CLAMP);
                rimPaint.setShader(rimShader);
            }
            float half = rimPaint.getStrokeWidth() / 2f;
            rect.inset(half, half);
            canvas.drawRoundRect(rect, Math.max(0f, cornerPx - half), Math.max(0f, cornerPx - half), rimPaint);
        }

        @Override
        public void setAlpha(int alpha) {
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
        }

        @SuppressWarnings("deprecation")
        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    /**
     * Applies matching Liquid Glass circular styling to Piko Settings floating back button.
     */
    public static void styleSettingsBackButton(View backButton) {
        if (backButton == null || !LiquidGlassNavBar.effectsActive()) return;
        float density = backButton.getResources().getDisplayMetrics().density;
        boolean dark = !isLightBackgroundColor(InstagramPreferenceStyle.backgroundColor());
        FrostedPillDrawable pill = new FrostedPillDrawable(density, true, false);
        pill.setOriginal(backButton.getBackground());
        pill.setDark(dark);
        pill.setDiameterPx(40f * density);
        backButton.setPaddingRelative(0, 0, 0, 0);
        backButton.setBackground(pill);
    }

    /**
     * Applies matching Liquid Glass pill styling to Piko Settings search bars.
     */
    public static void styleSettingsSearchBar(View bar) {
        if (bar == null || !LiquidGlassNavBar.effectsActive()) return;
        float density = bar.getResources().getDisplayMetrics().density;
        boolean dark = !isLightBackgroundColor(InstagramPreferenceStyle.backgroundColor());
        FrostedPillDrawable pill = new FrostedPillDrawable(density, false, false);
        pill.setOriginal(bar.getBackground());
        pill.setDark(dark);
        FrostedPillDrawable.setBackgroundKeepingPadding(bar, pill);
    }

    /**
     * Attaches a live-blurred header backdrop to Piko's floating Settings toolbar so scrolled
     * preferences visibly blur underneath it cleanly without idle CPU overhead.
     */
    public static void attachSettingsHeaderBlur(FrameLayout page, View body, View toolbar) {
        if (page == null || body == null || toolbar == null || !LiquidGlassNavBar.effectsActive()) return;
        float density = toolbar.getResources().getDisplayMetrics().density;
        boolean dark = !isLightBackgroundColor(InstagramPreferenceStyle.backgroundColor());
        SettingsHeaderBlurDrawable headerDrawable = new SettingsHeaderBlurDrawable(body, toolbar, density, dark);
        toolbar.setBackground(headerDrawable);

        ViewTreeObserver observer = page.getViewTreeObserver();
        observer.addOnPreDrawListener(() -> {
            if (!toolbar.isAttachedToWindow() || !body.isAttachedToWindow()) return true;
            if (headerDrawable.needsUpdate()) {
                headerDrawable.record();
                toolbar.invalidate();
            }
            return true;
        });
    }

    /**
     * Attaches live blurred backdrop pixels from {@code body} to a floating {@link FrostedPillDrawable}
     * inside Settings (e.g. bottom/top search pills and circular back button).
     */
    @SuppressLint("NewApi")
    public static void attachSettingsPillBlur(FrameLayout page, View body, View pillView) {
        if (page == null || body == null || pillView == null || !LiquidGlassNavBar.effectsActive()) return;
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return;
        if (!(pillView.getBackground() instanceof FrostedPillDrawable)) return;

        float density = pillView.getResources().getDisplayMetrics().density;
        int blurPx = Math.max(1, Math.round(14f * density));
        int pad = blurPx;
        FrostedPillDrawable pill = (FrostedPillDrawable) pillView.getBackground();
        final RenderNode[] blurNodeRef = new RenderNode[1];
        final RenderEffect blurEffect = RenderEffect.createBlurEffect(blurPx, blurPx, Shader.TileMode.CLAMP);
        final int[] pillLoc = new int[2];
        final int[] bodyLoc = new int[2];
        final int[] lastState = new int[]{-1, -1, Integer.MIN_VALUE, Integer.MIN_VALUE};

        ViewTreeObserver observer = page.getViewTreeObserver();
        observer.addOnPreDrawListener(() -> {
            if (!pillView.isAttachedToWindow() || !body.isAttachedToWindow()) return true;
            if (pillView.getVisibility() != View.VISIBLE || pillView.getAlpha() <= 0.01f) return true;
            int w = pillView.getWidth();
            int h = pillView.getHeight();
            if (w <= 0 || h <= 0 || body.getWidth() <= 0 || body.getHeight() <= 0) return true;
            if (!(pillView.getBackground() instanceof FrostedPillDrawable)) return true;

            pillView.getLocationInWindow(pillLoc);
            body.getLocationInWindow(bodyLoc);
            int relX = pillLoc[0] - bodyLoc[0];
            int relY = pillLoc[1] - bodyLoc[1];

            RenderNode node = blurNodeRef[0];
            boolean changed = node == null || !node.hasDisplayList()
                    || lastState[0] != w || lastState[1] != h
                    || lastState[2] != relX || lastState[3] != relY
                    || body.isDirty();
            if (!changed) return true;

            if (node == null) {
                node = new RenderNode("PikoSettingsPillBlur");
                node.setClipToBounds(true);
                node.setRenderEffect(blurEffect);
                blurNodeRef[0] = node;
            }
            int nw = w + 2 * pad;
            int nh = h + 2 * pad;
            node.setPosition(0, 0, nw, nh);
            RecordingCanvas rc = node.beginRecording(nw, nh);
            try {
                rc.drawColor(InstagramPreferenceStyle.backgroundColor());
                rc.translate(pad - relX, pad - relY);
                body.draw(rc);
            } finally {
                node.endRecording();
            }
            lastState[0] = w;
            lastState[1] = h;
            lastState[2] = relX;
            lastState[3] = relY;
            pill.setBackdropNode(node, true, pad, pad, 1f);
            pillView.invalidate();
            return true;
        });
    }

    private static final class SettingsHeaderBlurDrawable extends Drawable {
        private final View body;
        private final View toolbar;
        private final float density;
        private final boolean dark;
        private final Paint overlayPaint = new Paint();
        private final Paint fadePaint = new Paint();
        private RenderNode blurNode;
        private RenderEffect blurEffect;
        private LinearGradient scrimGrad;
        private int lastW = -1, lastH = -1;
        private int gradW = -1, gradH = -1;

        SettingsHeaderBlurDrawable(View body, View toolbar, float density, boolean dark) {
            this.body = body;
            this.toolbar = toolbar;
            this.density = density;
            this.dark = dark;
        }

        boolean needsUpdate() {
            if (toolbar.getWidth() <= 0 || toolbar.getHeight() <= 0) return false;
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return false;
            return blurNode == null || !blurNode.hasDisplayList()
                    || lastW != toolbar.getWidth() || lastH != toolbar.getHeight()
                    || body.isDirty();
        }

        @SuppressLint("NewApi")
        void record() {
            int w = toolbar.getWidth();
            int h = toolbar.getHeight();
            if (w <= 0 || h <= 0 || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return;
            if (blurNode == null) {
                blurNode = new RenderNode("PikoSettingsHeaderBlur");
                blurNode.setClipToBounds(true);
            }
            int blurPx = Math.max(1, Math.round(14f * density));
            if (blurEffect == null) {
                blurEffect = RenderEffect.createBlurEffect(blurPx, blurPx, Shader.TileMode.CLAMP);
                blurNode.setRenderEffect(blurEffect);
            }
            int capH = Math.min(body.getHeight(), h + blurPx);
            if (capH <= 0) return;
            blurNode.setPosition(0, 0, w, capH);
            RecordingCanvas rc = blurNode.beginRecording(w, capH);
            try {
                rc.drawColor(InstagramPreferenceStyle.backgroundColor());
                body.draw(rc);
            } finally {
                blurNode.endRecording();
            }
            lastW = w;
            lastH = h;
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.isEmpty()) return;
            int w = b.width(), h = b.height();
            if (scrimGrad == null || gradW != w || gradH != h) {
                gradW = w;
                gradH = h;
                int base = InstagramPreferenceStyle.backgroundColor();
                int topTint = Color.argb(218, Color.red(base), Color.green(base), Color.blue(base));
                int midTint = Color.argb(175, Color.red(base), Color.green(base), Color.blue(base));
                int edgeTint = Color.argb(0, Color.red(base), Color.green(base), Color.blue(base));
                scrimGrad = new LinearGradient(0f, b.top, 0f, b.bottom,
                        new int[]{topTint, midTint, edgeTint},
                        new float[]{0f, 0.72f, 1f},
                        Shader.TileMode.CLAMP);
                fadePaint.setShader(scrimGrad);
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                    && blurNode != null && blurNode.hasDisplayList()
                    && canvas.isHardwareAccelerated()) {
                int save = canvas.save();
                canvas.clipRect(b.left, b.top, b.right, b.bottom);
                canvas.drawRenderNode(blurNode);
                canvas.restoreToCount(save);
            }
            canvas.drawRect(b, fadePaint);
        }

        @Override public void setAlpha(int alpha) {}
        @Override public void setColorFilter(ColorFilter colorFilter) {}
        @SuppressWarnings("deprecation")
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    private static boolean isLightBackgroundColor(int color) {
        float lum = (0.2126f * Color.red(color) + 0.7152f * Color.green(color) + 0.0722f * Color.blue(color)) / 255f;
        return lum > 0.5f;
    }
}
