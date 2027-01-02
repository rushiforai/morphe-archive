package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.DrawableWrapper;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.RippleDrawable;
import android.graphics.drawable.ShapeDrawable;
import android.os.Build;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import java.lang.reflect.Method;

/**
 * Fixes broken/unthemed backgrounds on Gboard's collapsed {@code WidgetSoftKeyboardView}
 * Rambler pill (res/Qoz.xml), where both the root widget and inner container default to
 * {@code @android:color/white} in XML and can stay solid white with unreadable light-gray
 * dark-mode icons on custom, AMOLED, gradient, or photo themes that do not define
 * {@code .widget-keyboard.keyboard-background}.
 */
public final class RamblerWidgetThemeHelper {
    private static final String TAG = "RamblerWidgetTheme";
    private static volatile String lastLoggedPalette;
    private static final String WIDGET_SOFT_KEYBOARD_VIEW_CLASS =
            "com.google.android.libraries.inputmethod.companionwidget.widget.WidgetSoftKeyboardView";

    private static final String[] FG_COLOR_TAGS = new String[] {
        ".icon.for-header-icon",
        ".icon",
        ".label",
        ".key-for-al-rambler .icon",
    };

    private static final String[] BG_COLOR_TAGS = new String[] {
        ".keyboard-header-area",
        ".keyboard-body-area",
        ".keyboard-background",
        ".widget-inner-for-al-rambler",
        ".key-for-al-rambler",
        ".keytop",
    };

    private static final int FALLBACK_DARK_SURFACE = 0xFF24262B;
    private static final int FALLBACK_LIGHT_SURFACE = 0xFFF2F4F8;
    private static final int FALLBACK_DARK_FG = 0xFFE3E3E3;
    private static final int FALLBACK_LIGHT_FG = 0xFF1F1F1F;
    private static final int DARK_HAIRLINE_STROKE = 0x2EFFFFFF;
    private static final int LIGHT_HAIRLINE_STROKE = 0x18000000;

    private static final double MIN_EXISTING_CONTRAST = 3.2;
    private static final double MIN_CANDIDATE_CONTRAST = 3.5;

    private static volatile InflaterHandles cachedHandles;
    private static boolean samplingViewDraw;

    private RamblerWidgetThemeHelper() {
    }

    static void clearForTesting() {
        cachedHandles = null;
    }

    /**
     * Hooked right after {@code WidgetSoftKeyboardView.onLayout(boolean, int, int, int, int)}.
     * Leaves the colors alone for subclasses such as {@code RamblerAlWidgetSoftKeyboardView}.
     */
    public static void ensureCollapsedWidgetTheme(View widgetView) {
        try {
            if (widgetView == null) {
                return;
            }
            // Subclasses count here too: Gboard has its own one for the bar next to the cursor.
            RamblerLivePreviewOverlay.rememberMinimizedBar(widgetView);
            if (!WIDGET_SOFT_KEYBOARD_VIEW_CLASS.equals(widgetView.getClass().getName())) {
                return;
            }
            // Gboard can still show this bar when our minimize button is off.
            applyCollapsedWidgetTheme(widgetView);
            RamblerTinyAsrBar.onSmallBarLayout(widgetView);
            if (RamblerFlagRuntime.isMinimizeKeyboardButtonEnabled()) {
                RamblerPauseButton.onCollapsedWidgetLayout(widgetView);
            }
        } catch (Throwable throwable) {
            try {
                RamblerLog.w(TAG, "Failed to verify collapsed Rambler widget theme", throwable);
            } catch (Throwable ignored) {
                // Hooks must never throw into Gboard.
            }
        }
    }

    static void applyCollapsedWidgetTheme(View widgetView) {
        Context context = widgetView.getContext();
        if (context == null) {
            return;
        }
        Object inflater = getLayoutInflaterSafely(context);
        int inflaterHash = System.identityHashCode(inflater);
        int fgColor = resolveForegroundColor(context, inflater, widgetView);
        boolean isThemeDark = relativeLuminance(fgColor) > 0.45;

        clearStrayWhiteInnerContainerBackground(widgetView, fgColor, isThemeDark);

        Drawable currentBg = widgetView.getBackground();
        float density = context.getResources() != null
                ? Math.max(1.0f, context.getResources().getDisplayMetrics().density)
                : 3.0f;
        int heightPx = widgetView.getHeight();
        float radiusPx = heightPx > 0 ? (heightPx * 0.5f) : (32.0f * density);

        if (currentBg instanceof PillBackgroundDrawable) {
            PillBackgroundDrawable existing = (PillBackgroundDrawable) currentBg;
            if (existing.matches(fgColor, radiusPx, inflaterHash)) {
                return;
            }
            int updatedPillColor = resolvePillSurfaceColor(context, inflater, fgColor, isThemeDark);
            int updatedStrokeColor = resolveStrokeColor(updatedPillColor, isThemeDark);
            int strokeWidthPx = updatedStrokeColor != 0 ? Math.max(1, Math.round(density)) : 0;
            if (existing.fillColor == updatedPillColor
                    && existing.strokeColor == updatedStrokeColor
                    && Math.abs(existing.cornerRadiusPx - radiusPx) < 0.5f) {
                existing.fgColor = fgColor;
                existing.inflaterHash = inflaterHash;
                return;
            }
            widgetView.setBackground(new PillBackgroundDrawable(
                    updatedPillColor,
                    updatedStrokeColor,
                    strokeWidthPx,
                    radiusPx,
                    fgColor,
                    inflaterHash));
            return;
        }

        if (!needsBackgroundFix(currentBg, fgColor, isThemeDark)) {
            return;
        }

        int pillColor = resolvePillSurfaceColor(context, inflater, fgColor, isThemeDark);
        int strokeColor = resolveStrokeColor(pillColor, isThemeDark);
        int strokeWidthPx = strokeColor != 0 ? Math.max(1, Math.round(density)) : 0;
        widgetView.setBackground(new PillBackgroundDrawable(
                pillColor, strokeColor, strokeWidthPx, radiusPx, fgColor, inflaterHash));
    }

    private static void clearStrayWhiteInnerContainerBackground(
            View widgetView, int fgColor, boolean isThemeDark) {
        if (!(widgetView instanceof ViewGroup)) {
            return;
        }
        ViewGroup group = (ViewGroup) widgetView;
        if (group.getChildCount() <= 0) {
            return;
        }
        View child0 = group.getChildAt(0);
        if (!(child0 instanceof ViewGroup)) {
            return;
        }
        // Only clear raw ColorDrawable fallbacks (never touch Gboard's flw waveform drawable).
        Drawable childBg = child0.getBackground();
        if (!(childBg instanceof ColorDrawable)) {
            return;
        }
        int color = ((ColorDrawable) childBg).getColor();
        if (Color.alpha(color) < 200) {
            return;
        }
        if (color == Color.WHITE
                || contrastRatio(opaque(color), fgColor) < MIN_EXISTING_CONTRAST
                || (isThemeDark && relativeLuminance(color) > 0.75)) {
            child0.setBackground(null);
        }
    }

    static boolean needsBackgroundFix(Drawable currentBg, int fgColor, boolean isThemeDark) {
        if (currentBg == null) {
            return true;
        }
        Integer solidColor = extractSolidColor(currentBg);
        if (solidColor == null) {
            // Non-solid drawable (e.g. image/9-patch/custom theme drawable) — keep as-is.
            return false;
        }
        int color = solidColor.intValue();
        if (Color.alpha(color) < 200) {
            return true;
        }
        int opaqueColor = opaque(color);
        if (isThemeDark && opaqueColor == Color.WHITE) {
            return true;
        }
        return contrastRatio(opaqueColor, fgColor) < MIN_EXISTING_CONTRAST;
    }

    private static Integer extractSolidColor(Drawable drawable) {
        if (drawable == null) {
            return null;
        }
        Drawable cur = drawable.getCurrent();
        if (cur != null) {
            drawable = cur;
        }
        if (drawable.getAlpha() < 16) {
            return null;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && drawable instanceof DrawableWrapper) {
            Drawable wrapped = ((DrawableWrapper) drawable).getDrawable();
            if (wrapped != null && wrapped != drawable) {
                return extractSolidColor(wrapped);
            }
        }
        if (drawable instanceof RippleDrawable rd) {
            Drawable bgLayer = rd.findDrawableByLayerId(android.R.id.background);
            if (bgLayer != null) {
                return extractSolidColor(bgLayer);
            }
            for (int i = 0; i < rd.getNumberOfLayers(); i++) {
                if (rd.getId(i) == android.R.id.mask) {
                    continue;
                }
                Integer c = extractSolidColor(rd.getDrawable(i));
                if (c != null && Color.alpha(c.intValue()) >= 16) {
                    return c;
                }
            }
            return null;
        }
        if (drawable instanceof LayerDrawable ld) {
            for (int i = ld.getNumberOfLayers() - 1; i >= 0; i--) {
                Integer c = extractSolidColor(ld.getDrawable(i));
                if (c != null && Color.alpha(c.intValue()) >= 16) {
                    return c;
                }
            }
            return null;
        }
        if (drawable instanceof ColorDrawable) {
            return Integer.valueOf(((ColorDrawable) drawable).getColor());
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && drawable instanceof GradientDrawable) {
            ColorStateList csl = ((GradientDrawable) drawable).getColor();
            if (csl != null) {
                return Integer.valueOf(csl.getDefaultColor());
            }
            return null;
        }
        if (drawable instanceof ShapeDrawable) {
            return Integer.valueOf(((ShapeDrawable) drawable).getPaint().getColor());
        }
        return null;
    }

    private static int resolveForegroundColor(
            Context context, Object inflater, View widgetView) {
        if (inflater != null) {
            for (String tag : FG_COLOR_TAGS) {
                Integer c = queryInflaterColor(inflater, tag, false);
                if (c != null && Color.alpha(c.intValue()) >= 128) {
                    return opaque(c.intValue());
                }
            }
        }
        Integer inspected = inspectRenderedForegroundColor(widgetView, 0);
        if (inspected != null) {
            return opaque(inspected.intValue());
        }
        return isDarkUiMode(context) ? FALLBACK_DARK_FG : FALLBACK_LIGHT_FG;
    }

    static int resolveControlColor(View anchor) {
        Integer rendered = inspectRenderedForegroundColor(anchor, 0);
        Context context = anchor.getContext();
        return rendered != null ? rendered
                : resolveForegroundColor(context, getLayoutInflaterSafely(context), anchor);
    }

    /**
     * Resolves the neutral header icon foreground color via Gboard's theme inflater first, so
     * inline controls next to highlighted buttons (like the blue circular Done checkmark) never
     * inherit the button's accent tint.
     */
    static int resolveHeaderIconColor(View view) {
        Context context = view.getContext();
        Object inflater = getLayoutInflaterSafely(context);
        if (inflater != null) {
            for (String tag : FG_COLOR_TAGS) {
                Integer c = queryInflaterColor(inflater, tag, false);
                if (c != null && Color.alpha(c.intValue()) >= 128) {
                    return opaque(c.intValue());
                }
            }
        }
        return isDarkUiMode(context) ? FALLBACK_DARK_FG : FALLBACK_LIGHT_FG;
    }

    /** Resolves an opaque header background color matching Gboard's keyboard header surface. */
    static int resolveHeaderBackgroundColor(View view, boolean isDarkTheme) {
        Context context = view.getContext();
        Object inflater = getLayoutInflaterSafely(context);
        if (inflater != null) {
            String[] tags = new String[] {
                ".keyboard-header-area",
                ".keyboard-body-area",
                ".keyboard-background",
            };
            for (String tag : tags) {
                Integer c = queryInflaterColor(inflater, tag, true);
                if (c != null && Color.alpha(c.intValue()) >= 200) {
                    return opaque(c.intValue());
                }
            }
        }
        return isDarkTheme ? 0xFF000000 : 0xFFECEFF4;
    }

    private static BitmapDrawable unwrapBitmapDrawable(Drawable d, int depth) {
        if (d == null || depth > 6) {
            return null;
        }
        Drawable cur = d.getCurrent();
        if (cur != null) {
            d = cur;
        }
        if (d instanceof BitmapDrawable bd) {
            return bd;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && d instanceof DrawableWrapper wrapper) {
            Drawable wrapped = wrapper.getDrawable();
            if (wrapped != null && wrapped != d) {
                return unwrapBitmapDrawable(wrapped, depth + 1);
            }
        }
        if (d instanceof RippleDrawable rd) {
            Drawable bgLayer = rd.findDrawableByLayerId(android.R.id.background);
            if (bgLayer != null && bgLayer != d) {
                return unwrapBitmapDrawable(bgLayer, depth + 1);
            }
            for (int i = 0; i < rd.getNumberOfLayers(); i++) {
                if (rd.getId(i) == android.R.id.mask) {
                    continue;
                }
                BitmapDrawable found = unwrapBitmapDrawable(rd.getDrawable(i), depth + 1);
                if (found != null) {
                    return found;
                }
            }
            return null;
        }
        if (d instanceof LayerDrawable ld) {
            for (int i = ld.getNumberOfLayers() - 1; i >= 0; i--) {
                BitmapDrawable found = unwrapBitmapDrawable(ld.getDrawable(i), depth + 1);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static Integer sampleBitmapDrawableCenter(Drawable rootDrawable) {
        BitmapDrawable bd = unwrapBitmapDrawable(rootDrawable, 0);
        if (bd == null) {
            return null;
        }
        Bitmap bm = bd.getBitmap();
        if (bm == null || bm.isRecycled() || bm.getWidth() <= 0 || bm.getHeight() <= 0) {
            return null;
        }
        Bitmap swCopy = null;
        try {
            Bitmap readable = bm;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                    && bm.getConfig() == Bitmap.Config.HARDWARE) {
                swCopy = bm.copy(Bitmap.Config.ARGB_8888, false);
                if (swCopy == null) {
                    return null;
                }
                readable = swCopy;
            }
            int px = readable.getPixel(readable.getWidth() / 2, readable.getHeight() / 2);
            int dAlpha = rootDrawable.getAlpha();
            if (dAlpha < 255) {
                int a = (Color.alpha(px) * dAlpha + 127) / 255;
                px = Color.argb(a, Color.red(px), Color.green(px), Color.blue(px));
            }
            return Color.alpha(px) >= 16 ? Integer.valueOf(px) : null;
        } catch (Throwable ignored) {
            return null;
        } finally {
            if (swCopy != null) {
                swCopy.recycle();
            }
        }
    }

    private static Integer sampleDrawableCenterColor(View view, Drawable drawable) {
        if (drawable == null || drawable.getAlpha() < 16) {
            return null;
        }
        if (drawable instanceof ColorDrawable cd && drawable.getColorFilter() == null) {
            int color = cd.getColor();
            return Color.alpha(color) >= 16 ? Integer.valueOf(color) : null;
        }
        Rect origBounds = drawable.copyBounds();
        Rect renderBounds;
        boolean mutatedBounds = false;
        if (origBounds.width() > 0 && origBounds.height() > 0) {
            renderBounds = origBounds;
        } else if (view != null && view.getWidth() > 0 && view.getHeight() > 0) {
            renderBounds = new Rect(0, 0, view.getWidth(), view.getHeight());
            drawable.setBounds(renderBounds);
            mutatedBounds = true;
        } else {
            return sampleBitmapDrawableCenter(drawable);
        }
        Bitmap bitmap = null;
        Integer drawn = null;
        try {
            bitmap = Bitmap.createBitmap(4, 4, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bitmap);
            canvas.translate(-(renderBounds.centerX() - 2f), -(renderBounds.centerY() - 2f));
            drawable.draw(canvas);
            int px = bitmap.getPixel(2, 2);
            if (Color.alpha(px) >= 16) {
                drawn = Integer.valueOf(px);
            }
        } catch (Throwable ignored) {
            drawn = null;
        } finally {
            if (bitmap != null) {
                bitmap.recycle();
            }
            if (mutatedBounds) {
                drawable.setBounds(origBounds);
            }
        }
        return drawn != null ? drawn : sampleBitmapDrawableCenter(drawable);
    }

    private static Integer extractViewSurfaceColor(View view) {
        if (view == null || view.getBackground() == null || view.getAlpha() < 0.75f) {
            return null;
        }
        ColorStateList tint = view.getBackgroundTintList();
        if (tint != null) {
            int tintColor = tint.getColorForState(
                    new int[] {android.R.attr.state_enabled}, tint.getDefaultColor());
            if (Color.alpha(tintColor) >= 16) {
                return Integer.valueOf(tintColor);
            }
        }
        Integer sampled = sampleDrawableCenterColor(view, view.getBackground());
        if (sampled != null) {
            return sampled;
        }
        return extractSolidColor(view.getBackground());
    }

    private static boolean colorsClose(int a, int b, int tolerance) {
        return Math.abs(Color.red(a) - Color.red(b)) <= tolerance
                && Math.abs(Color.green(a) - Color.green(b)) <= tolerance
                && Math.abs(Color.blue(a) - Color.blue(b)) <= tolerance;
    }

    private static View findCompositeDrawRoot(View view) {
        if (view == null) {
            return null;
        }
        View best = view;
        View cur = view;
        for (int depth = 0; depth < 6; depth++) {
            if (!(cur.getParent() instanceof View parent)) {
                break;
            }
            if (parent.getId() == android.R.id.content) {
                break;
            }
            if (parent.getClass().getSimpleName().contains("DecorView")) {
                break;
            }
            if (parent instanceof ViewGroup) {
                Object tag = parent.getTag();
                String clsName = parent.getClass().getName();
                if ((tag instanceof String s && s.contains(".keyboard-base-area"))
                        || clsName.endsWith(".InputView")) {
                    return parent;
                }
                if (depth < 5
                        && parent.getWidth() >= view.getWidth()
                        && parent.getHeight() >= view.getHeight()) {
                    best = parent;
                }
            }
            cur = parent;
        }
        return best;
    }

    private static Integer resolveHeaderSurfaceCandidate(
            int rawColor, int fg, boolean isDarkTheme) {
        if (Color.alpha(rawColor) < 48) {
            return null;
        }
        int backdrop = isDarkTheme ? Color.BLACK : Color.WHITE;
        int candidate = Color.alpha(rawColor) >= 250
                ? opaque(rawColor)
                : compositeOver(rawColor, backdrop);
        if ((isDarkTheme && candidate == Color.WHITE)
                || contrastRatio(candidate, fg) < MIN_CANDIDATE_CONTRAST) {
            return null;
        }
        return Integer.valueOf(candidate);
    }

    private static Integer probeSurfaceByDraw(
            View drawRoot,
            View targetView,
            int offsetX,
            int offsetY,
            int fg,
            boolean isDarkTheme,
            String[] outDiag,
            int[] outRaw) {
        int w = targetView.getWidth();
        int h = targetView.getHeight();
        int[] xs = new int[] {
                w * 16 / 100,
                w * 84 / 100,
                w * 25 / 100,
                w * 50 / 100,
                w * 75 / 100,
                w * 25 / 100,
                w * 50 / 100,
                w * 75 / 100
        };
        int[] ys = new int[] {
                h * 50 / 100,
                h * 50 / 100,
                h * 22 / 100,
                h * 22 / 100,
                h * 22 / 100,
                h * 78 / 100,
                h * 78 / 100,
                h * 78 / 100
        };
        int[] probes = new int[xs.length];
        Integer[] resolved = new Integer[xs.length];
        String errName = null;
        Bitmap bitmap = null;
        samplingViewDraw = true;
        try {
            bitmap = Bitmap.createBitmap(4, 4, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bitmap);
            for (int i = 0; i < xs.length; i++) {
                int px = Math.max(1, Math.min(w - 2, xs[i]));
                int py = Math.max(1, Math.min(h - 2, ys[i]));
                try {
                    bitmap.eraseColor(Color.TRANSPARENT);
                    int save = canvas.save();
                    canvas.translate(-(offsetX + px - 2f), -(offsetY + py - 2f));
                    drawRoot.draw(canvas);
                    canvas.restoreToCount(save);
                    int raw = bitmap.getPixel(2, 2);
                    probes[i] = raw;
                    resolved[i] = resolveHeaderSurfaceCandidate(raw, fg, isDarkTheme);
                } catch (Throwable t) {
                    probes[i] = Color.TRANSPARENT;
                    resolved[i] = null;
                    if (errName == null) {
                        errName = t.getClass().getSimpleName();
                    }
                }
            }
        } catch (Throwable t) {
            errName = t.getClass().getSimpleName();
            if (outDiag != null) {
                outDiag[0] = "root=" + drawRoot.getClass().getSimpleName()
                        + " ok=0/8 raw0=#0 err=" + errName;
            }
            return null;
        } finally {
            samplingViewDraw = false;
            if (bitmap != null) {
                bitmap.recycle();
            }
        }
        int validCount = 0;
        int bestColor = 0;
        int bestRaw = 0;
        int bestCount = 0;
        for (int i = 0; i < resolved.length; i++) {
            Integer cand = resolved[i];
            if (cand == null) {
                continue;
            }
            validCount++;
            int c = cand.intValue();
            int count = 0;
            for (Integer other : resolved) {
                if (other != null && colorsClose(c, other.intValue(), 8)) {
                    count++;
                }
            }
            if (count > bestCount) {
                bestCount = count;
                bestColor = c;
                bestRaw = probes[i];
            }
        }
        if (outDiag != null) {
            String diag = "root=" + drawRoot.getClass().getSimpleName()
                    + " ok=" + validCount + "/8 raw0=#" + Integer.toHexString(probes[0]);
            if (errName != null) {
                diag += " err=" + errName;
            }
            outDiag[0] = diag;
        }
        if (bestCount >= 3) {
            if (outRaw != null) {
                outRaw[0] = bestRaw;
            }
            return Integer.valueOf(bestColor);
        }
        return null;
    }

    private static Integer sampleViewSurfaceByDraw(
            View view, int fg, boolean isDarkTheme, String[] outDiag, int[] outRaw) {
        if (samplingViewDraw
                || view == null
                || !view.isAttachedToWindow()
                || !view.isShown()
                || view.getWidth() <= 0
                || view.getHeight() <= 0
                || Looper.myLooper() != Looper.getMainLooper()) {
            if (outDiag != null) {
                outDiag[0] = "skip";
            }
            return null;
        }
        int w = view.getWidth();
        int h = view.getHeight();
        View drawRoot = findCompositeDrawRoot(view);
        int offsetX = 0;
        int offsetY = 0;
        if (drawRoot != view) {
            int[] vLoc = new int[2];
            int[] rLoc = new int[2];
            view.getLocationInWindow(vLoc);
            drawRoot.getLocationInWindow(rLoc);
            offsetX = vLoc[0] - rLoc[0];
            offsetY = vLoc[1] - rLoc[1];
            if (offsetX < 0
                    || offsetY < 0
                    || offsetX + w > drawRoot.getWidth() + 4
                    || offsetY + h > drawRoot.getHeight() + 4) {
                drawRoot = view;
                offsetX = 0;
                offsetY = 0;
            }
        }
        String[] firstDiag = new String[1];
        Integer result = probeSurfaceByDraw(
                drawRoot, view, offsetX, offsetY, fg, isDarkTheme, firstDiag, outRaw);
        if (result == null && drawRoot != view) {
            if (outRaw != null) {
                outRaw[0] = 0;
            }
            String[] retryDiag = new String[1];
            result = probeSurfaceByDraw(view, view, 0, 0, fg, isDarkTheme, retryDiag, outRaw);
            if (outDiag != null) {
                outDiag[0] = firstDiag[0] + ";retry(" + retryDiag[0] + ")";
            }
            return result;
        }
        if (outDiag != null) {
            outDiag[0] = firstDiag[0];
        }
        return result;
    }

    private static float safeDensity(Context context) {
        if (context == null || context.getResources() == null
                || context.getResources().getDisplayMetrics() == null) {
            return 1f;
        }
        return Math.max(1f, context.getResources().getDisplayMetrics().density);
    }

    static int compositeOver(int fgColor, int bgColor) {
        int a = Color.alpha(fgColor);
        if (a >= 250) {
            return opaque(fgColor);
        }
        int inv = 255 - a;
        int r = (Color.red(fgColor) * a + Color.red(bgColor) * inv + 127) / 255;
        int g = (Color.green(fgColor) * a + Color.green(bgColor) * inv + 127) / 255;
        int b = (Color.blue(fgColor) * a + Color.blue(bgColor) * inv + 127) / 255;
        return Color.rgb(r, g, b);
    }

    private static int blendRgb(int from, int to, float ratio) {
        float inv = 1f - ratio;
        int r = Math.round(Color.red(from) * inv + Color.red(to) * ratio);
        int g = Math.round(Color.green(from) * inv + Color.green(to) * ratio);
        int b = Math.round(Color.blue(from) * inv + Color.blue(to) * ratio);
        return Color.rgb(r, g, b);
    }

    /** Resolves the pill surface color matching Gboard's normal header bar without tint shift. */
    static int resolveHeaderPillColor(View view, boolean isDarkTheme) {
        return resolveHeaderPillColorWithSource(view, isDarkTheme, null, null, null);
    }

    private static int resolveHeaderPillColorWithSource(
            View view,
            boolean isDarkTheme,
            String[] outSource,
            String[] outDrawDiag,
            int[] outRawBar) {
        Context context = view.getContext();
        int fg = resolveHeaderIconColor(view);
        Integer drawnBg = sampleViewSurfaceByDraw(view, fg, isDarkTheme, outDrawDiag, outRawBar);
        if (drawnBg != null) {
            if (outSource != null) {
                outSource[0] = "compositeDraw";
            }
            return drawnBg.intValue();
        }
        Integer directBg = extractViewSurfaceColor(view);
        if (directBg != null) {
            Integer candidate = resolveHeaderSurfaceCandidate(directBg.intValue(), fg, isDarkTheme);
            if (candidate != null) {
                if (outSource != null) {
                    outSource[0] = "viewBg";
                }
                if (outRawBar != null) {
                    outRawBar[0] = directBg.intValue();
                }
                return candidate.intValue();
            }
        }
        if (view.getParent() instanceof View parent) {
            Integer parentBg = extractViewSurfaceColor(parent);
            if (parentBg != null) {
                Integer candidate = resolveHeaderSurfaceCandidate(parentBg.intValue(), fg, isDarkTheme);
                if (candidate != null) {
                    if (outSource != null) {
                        outSource[0] = "parentBg";
                    }
                    if (outRawBar != null) {
                        outRawBar[0] = parentBg.intValue();
                    }
                    return candidate.intValue();
                }
            }
        }
        if (view instanceof ViewGroup && view.getWidth() > 0 && view.getHeight() > 0) {
            Integer renderedBg = inspectRenderedHeaderSurface(view, fg, isDarkTheme, outRawBar);
            if (renderedBg != null) {
                if (outSource != null) {
                    outSource[0] = "childBg";
                }
                return renderedBg.intValue();
            }
        }
        Object inflater = getLayoutInflaterSafely(context);
        if (inflater != null) {
            String[] tags = new String[] {
                ".keyboard-header-area",
                ".keyboard-body-area",
                ".keyboard-background",
            };
            for (String tag : tags) {
                Integer c = queryInflaterColor(inflater, tag, true);
                if (c != null && Color.alpha(c.intValue()) >= 200) {
                    int candidate = opaque(c.intValue());
                    if ((!isDarkTheme || candidate != Color.WHITE)
                            && contrastRatio(candidate, fg) >= MIN_CANDIDATE_CONTRAST) {
                        if (outSource != null) {
                            outSource[0] = "inflater:" + tag;
                        }
                        if (outRawBar != null) {
                            outRawBar[0] = candidate;
                        }
                        return candidate;
                    }
                }
            }
        }
        if (outSource != null) {
            outSource[0] = "fallback";
        }
        int fallback = isDarkTheme ? 0xFF121212 : 0xFFF2F4F8;
        if (outRawBar != null) {
            outRawBar[0] = fallback;
        }
        return fallback;
    }

    private static Integer inspectRenderedHeaderSurface(
            View root, int fg, boolean isDarkTheme, int[] outRaw) {
        if (!(root instanceof ViewGroup group) || root.getWidth() <= 0 || root.getHeight() <= 0) {
            return null;
        }
        int minW = Math.round(root.getWidth() * 0.85f);
        int minH = Math.round(root.getHeight() * 0.60f);
        return inspectRenderedHeaderSurfaceRecursive(group, fg, isDarkTheme, minW, minH, 0, outRaw);
    }

    private static Integer inspectRenderedHeaderSurfaceRecursive(
            ViewGroup group,
            int fg,
            boolean isDarkTheme,
            int minW,
            int minH,
            int depth,
            int[] outRaw) {
        if (depth > 4) {
            return null;
        }
        for (int i = group.getChildCount() - 1; i >= 0; i--) {
            View child = group.getChildAt(i);
            if (child == null || !child.isShown() || child.getAlpha() < 0.75f) {
                continue;
            }
            Object tag = child.getTag();
            if ("rambler_post_ai_undo_chip".equals(tag)
                    || "rambler_pause_resume_bar".equals(tag)
                    || ".background-icon.for-mic".equals(tag)) {
                continue;
            }
            if (child instanceof ViewGroup nested) {
                Integer deeper = inspectRenderedHeaderSurfaceRecursive(
                        nested, fg, isDarkTheme, minW, minH, depth + 1, outRaw);
                if (deeper != null) {
                    return deeper;
                }
            }
            if (child.getWidth() >= minW && child.getHeight() >= minH) {
                Integer surface = extractViewSurfaceColor(child);
                if (surface != null) {
                    Integer candidate = resolveHeaderSurfaceCandidate(
                            surface.intValue(), fg, isDarkTheme);
                    if (candidate != null) {
                        if (outRaw != null) {
                            outRaw[0] = surface.intValue();
                        }
                        return candidate;
                    }
                }
            }
        }
        return null;
    }

    static final class ToolbarChipPalette {
        final int barBg;
        final int chipBg;
        final int stackedBarBg;
        final int stackedChipBg;
        final int chipFg;
        final int selectedChipBg;
        final int selectedChipFg;
        final int rippleColor;
        final boolean darkTheme;

        ToolbarChipPalette(
                int barBg,
                int chipBg,
                int stackedBarBg,
                int stackedChipBg,
                int chipFg,
                int selectedChipBg,
                int selectedChipFg,
                int rippleColor,
                boolean darkTheme) {
            this.barBg = barBg;
            this.chipBg = chipBg;
            this.stackedBarBg = stackedBarBg;
            this.stackedChipBg = stackedChipBg;
            this.chipFg = chipFg;
            this.selectedChipBg = selectedChipBg;
            this.selectedChipFg = selectedChipFg;
            this.rippleColor = rippleColor;
            this.darkTheme = darkTheme;
        }
    }

    /** Resolves Gboard-native toolbar chip colors using StyledLayoutInflater selectors. */
    static ToolbarChipPalette resolveToolbarChipColors(View headerView) {
        Context context = headerView != null ? headerView.getContext() : null;
        Object inflater = context != null ? getLayoutInflaterSafely(context) : null;
        int baseFg = headerView != null
                ? resolveHeaderIconColor(headerView)
                : FALLBACK_DARK_FG;
        boolean darkTheme = relativeLuminance(baseFg) >= 0.45;
        String[] barSourceHolder = new String[] {"fallback"};
        String[] drawDiagHolder = new String[] {"none"};
        int[] rawBarHolder = new int[] {0};
        int barBg = headerView != null
                ? resolveHeaderPillColorWithSource(
                        headerView, darkTheme, barSourceHolder, drawDiagHolder, rawBarHolder)
                : (darkTheme ? 0xFF121212 : 0xFFF2F4F8);
        String barSource = barSourceHolder[0];

        int[] enabledState = new int[] {android.R.attr.state_enabled};
        int[] selectedState = new int[] {
                android.R.attr.state_selected,
                android.R.attr.state_enabled
        };

        int chipFg = opaque(baseFg);
        if (inflater != null) {
            Integer textFg = colorForState(
                    queryInflaterColorStateList(inflater, ".chip-item-suggestion-text", false),
                    enabledState);
            if (textFg == null || Color.alpha(textFg.intValue()) < 128) {
                textFg = queryInflaterColor(inflater, ".icon.for-header-icon", false);
            }
            if (textFg == null || Color.alpha(textFg.intValue()) < 128) {
                textFg = queryInflaterColor(inflater, ".label", false);
            }
            if (textFg != null && Color.alpha(textFg.intValue()) >= 128) {
                chipFg = opaque(textFg.intValue());
            }
        }

        Integer chipBg = null;
        String chipSource = "fallback";
        int[] rawChipHolder = new int[] {0};
        if (headerView != null) {
            float density = safeDensity(context);
            chipBg = inspectNativeChipBackground(
                    headerView, 0, chipFg, barBg, density, headerView.getWidth(), rawChipHolder);
            if (chipBg != null) {
                chipSource = "liveChip";
            }
        }
        if (chipBg == null && inflater != null) {
            ColorStateList bgCsl = queryInflaterColorStateList(
                    inflater, ".bg-chip-item-suggestion", true);
            Integer[] chipCandidates = new Integer[] {
                    colorForState(bgCsl, enabledState),
                    queryInflaterColor(inflater, ".bg-chip-item-suggestion:enabled", true)
            };
            for (Integer candidate : chipCandidates) {
                if (candidate != null) {
                    Integer resolved = resolveValidToolbarChipBg(candidate.intValue(), chipFg, barBg);
                    if (resolved != null) {
                        chipBg = resolved;
                        rawChipHolder[0] = candidate.intValue();
                        chipSource = "inflaterChip";
                        break;
                    }
                }
            }
            if (chipBg == null) {
                Integer[] keytopCandidates = new Integer[] {
                        queryInflaterColor(inflater, ".keytop.dark", true),
                        queryInflaterColor(inflater, ".keytop", true)
                };
                for (Integer candidate : keytopCandidates) {
                    if (candidate != null) {
                        Integer resolved = resolveValidToolbarChipBg(candidate.intValue(), chipFg, barBg);
                        if (resolved != null) {
                            if (darkTheme) {
                                int blended = blendRgb(resolved.intValue(), barBg, 0.30f);
                                Integer validBlended = resolveValidToolbarChipBg(blended, chipFg, barBg);
                                chipBg = validBlended != null ? validBlended : resolved;
                            } else {
                                chipBg = resolved;
                            }
                            chipSource = "inflaterKeytop";
                            break;
                        }
                    }
                }
            }
        }
        if (chipBg == null && context != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            try {
                int resId = darkTheme
                        ? android.R.color.system_neutral1_800
                        : android.R.color.system_neutral1_100;
                chipBg = resolveValidToolbarChipBg(context.getColor(resId), chipFg, barBg);
                if (chipBg != null) {
                    chipSource = "sysNeutral";
                }
            } catch (Throwable ignored) {
                // Fall back to static surface color.
            }
        }
        if (chipBg == null) {
            chipBg = Integer.valueOf(darkTheme ? 0xFF242528 : 0xFFE4E7EC);
        }
        int rawBar = rawBarHolder[0];
        int rawChip = rawChipHolder[0];
        int stackedBarBg = (Color.alpha(rawBar) >= 48 && Color.alpha(rawBar) < 250)
                ? rawBar
                : barBg;
        int stackedChipBg = (Color.alpha(rawChip) >= 16 && Color.alpha(rawChip) < 250)
                ? rawChip
                : chipBg.intValue();
        try {
            String viewSummary = headerView == null
                    ? "null"
                    : headerView.getClass().getSimpleName()
                            + "(" + headerView.getWidth() + "x" + headerView.getHeight()
                            + ",bg=" + (headerView.getBackground() == null
                                    ? "null"
                                    : headerView.getBackground().getClass().getSimpleName()) + ")";
            String summary = "toolbarPalette barBg=#" + Integer.toHexString(barBg)
                    + " (" + barSource + ") chipBg=#" + Integer.toHexString(chipBg.intValue())
                    + " (" + chipSource + ") stackedBar=#" + Integer.toHexString(stackedBarBg)
                    + " stackedChip=#" + Integer.toHexString(stackedChipBg)
                    + " fg=#" + Integer.toHexString(chipFg)
                    + " dark=" + darkTheme
                    + " v=" + viewSummary
                    + " draw=[" + drawDiagHolder[0] + "]";
            // Resolved on every redraw; repeats would push useful events out of the report.
            if (!summary.equals(lastLoggedPalette)) {
                lastLoggedPalette = summary;
                RamblerLog.i(TAG, summary);
            }
        } catch (Throwable ignored) {
            // Diagnostics must never fail theme resolution.
        }

        Integer selBg = null;
        Integer selFg = null;
        if (inflater != null) {
            ColorStateList bgCsl = queryInflaterColorStateList(
                    inflater, ".bg-chip-item-suggestion", true);
            if (bgCsl != null && bgCsl.isStateful()) {
                selBg = colorForState(bgCsl, selectedState);
            }
            if (selBg == null || Color.alpha(selBg.intValue()) < 180
                    || opaque(selBg.intValue()) == chipBg.intValue()) {
                selBg = queryInflaterColor(inflater, ".bg-chip-item-suggestion:selected", true);
            }
            ColorStateList fgCsl = queryInflaterColorStateList(
                    inflater, ".chip-item-suggestion-text", false);
            if (fgCsl != null && fgCsl.isStateful()) {
                selFg = colorForState(fgCsl, selectedState);
            }
            if (selFg == null || Color.alpha(selFg.intValue()) < 128) {
                selFg = queryInflaterColor(inflater, ".chip-item-suggestion-text:selected", false);
            }
        }

        int finalSelBg;
        int finalSelFg;
        if (selBg != null && Color.alpha(selBg.intValue()) >= 180
                && opaque(selBg.intValue()) != chipBg.intValue()) {
            int candidateBg = opaque(selBg.intValue());
            if (selFg != null && Color.alpha(selFg.intValue()) >= 128
                    && contrastRatio(candidateBg, opaque(selFg.intValue())) >= 3.0) {
                finalSelBg = candidateBg;
                finalSelFg = opaque(selFg.intValue());
            } else {
                int darkText = 0xFF181B22;
                int lightText = 0xFFF2F4F8;
                double darkCr = contrastRatio(candidateBg, darkText);
                double lightCr = contrastRatio(candidateBg, lightText);
                int bestText = darkCr >= lightCr ? darkText : lightText;
                if (Math.max(darkCr, lightCr) >= 3.0) {
                    finalSelBg = candidateBg;
                    finalSelFg = bestText;
                } else {
                    finalSelBg = fallbackSelectedChipBg(headerView, chipBg.intValue(), chipFg, darkTheme);
                    finalSelFg = chipFg;
                }
            }
        } else {
            finalSelBg = fallbackSelectedChipBg(headerView, chipBg.intValue(), chipFg, darkTheme);
            finalSelFg = chipFg;
        }

        int rippleColor = (chipFg & 0x00FFFFFF) | 0x26000000;
        return new ToolbarChipPalette(
                barBg,
                chipBg.intValue(),
                stackedBarBg,
                stackedChipBg,
                chipFg,
                finalSelBg,
                finalSelFg,
                rippleColor,
                darkTheme);
    }

    private static Integer inspectNativeChipBackground(
            View view,
            int depth,
            int fg,
            int barBg,
            float density,
            int headerW,
            int[] outRawChip) {
        if (view == null || depth > 12 || !view.isShown()) {
            return null;
        }
        Object tag = view.getTag();
        if (".background-icon.for-mic".equals(tag)
                || "rambler_post_ai_undo_chip".equals(tag)
                || "rambler_pause_resume_bar".equals(tag)) {
            return null;
        }
        int minH = Math.round(24f * density);
        int maxH = Math.round(44f * density);
        int minW = Math.round(48f * density);
        int maxW = headerW > 0 ? Math.round(headerW * 0.75f) : Integer.MAX_VALUE;
        int h = view.getHeight();
        int w = view.getWidth();
        if (h >= minH && h <= maxH && w > h && w >= minW && w < maxW) {
            Integer surface = extractViewSurfaceColor(view);
            if (surface != null) {
                Integer resolved = resolveValidToolbarChipBg(surface.intValue(), fg, barBg);
                if (resolved != null) {
                    if (outRawChip != null) {
                        outRawChip[0] = surface.intValue();
                    }
                    return resolved;
                }
            }
        }
        if (view instanceof ViewGroup group) {
            int count = group.getChildCount();
            for (int i = 0; i < count; i++) {
                Integer found = inspectNativeChipBackground(
                        group.getChildAt(i), depth + 1, fg, barBg, density, headerW, outRawChip);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static Integer resolveValidToolbarChipBg(int rawColor, int fg, int barBg) {
        if (Color.alpha(rawColor) < 16) {
            return null;
        }
        int effective = Color.alpha(rawColor) >= 250
                ? opaque(rawColor)
                : compositeOver(rawColor, barBg);
        return (contrastRatio(effective, fg) >= 3.0 && contrastRatio(effective, barBg) >= 1.12)
                ? Integer.valueOf(effective)
                : null;
    }

    private static int fallbackSelectedChipBg(
            View headerView, int chipBg, int chipFg, boolean darkTheme) {
        if (headerView != null) {
            int circleBg = resolveCircleButtonBackgroundColor(headerView, darkTheme);
            if (circleBg != chipBg && contrastRatio(circleBg, chipFg) >= 3.0) {
                return circleBg;
            }
        }
        return darkTheme ? 0xFF45484F : 0xFFCFD4DC;
    }

    private static Integer colorForState(ColorStateList csl, int[] stateSet) {
        if (csl == null) {
            return null;
        }
        return Integer.valueOf(csl.getColorForState(stateSet, csl.getDefaultColor()));
    }

    /** Resolves the circular background fill behind Gboard's header mic / minimize / tick buttons. */
    static int resolveCircleButtonBackgroundColor(View anchor, boolean isDarkTheme) {
        int fg = anchor != null
                ? resolveHeaderIconColor(anchor)
                : (isDarkTheme ? FALLBACK_DARK_FG : FALLBACK_LIGHT_FG);
        Integer found = inspectMicCircleBackground(anchor, 0, fg, isDarkTheme);
        if (found != null) {
            return found.intValue();
        }
        if (anchor != null) {
            Object inflater = getLayoutInflaterSafely(anchor.getContext());
            Integer cssColor = queryInflaterColor(inflater, ".background-icon.for-mic", true);
            if (cssColor != null && isValidCircleBg(cssColor.intValue(), fg, isDarkTheme)) {
                return opaque(cssColor.intValue());
            }
        }
        return isDarkTheme ? 0xFF4E5256 : 0xFFD7DCE4;
    }

    /** Resolves the circular button diameter matching Gboard's header mic/minimize/tick circle. */
    static int resolveCircleButtonDiameterPx(View anchor, int barHeightPx, float density) {
        float safeD = Math.max(1.0f, density);
        int minPx = Math.round(32.0f * safeD);
        int maxPx = Math.min(
                Math.round(40.0f * safeD), Math.max(minPx, barHeightPx - Math.round(6.0f * safeD)));
        Integer measured = inspectMicCircleDiameter(anchor, 0);
        if (measured != null) {
            return Math.max(minPx, Math.min(maxPx, measured.intValue()));
        }
        return Math.min(
                Math.round(38.0f * safeD), Math.max(minPx, barHeightPx - Math.round(8.0f * safeD)));
    }

    private static Integer inspectMicCircleBackground(
            View view, int depth, int fg, boolean isDarkTheme) {
        if (view == null || depth > 3) {
            return null;
        }
        if (".background-icon.for-mic".equals(view.getTag())) {
            ColorStateList tint = view.getBackgroundTintList();
            if (tint != null) {
                int tintColor = tint.getDefaultColor();
                if (isValidCircleBg(tintColor, fg, isDarkTheme)) {
                    return Integer.valueOf(opaque(tintColor));
                }
            } else {
                Integer c = extractSolidColor(view.getBackground());
                if (c != null && isValidCircleBg(c.intValue(), fg, isDarkTheme)) {
                    return Integer.valueOf(opaque(c.intValue()));
                }
            }
        }
        if (view instanceof ViewGroup group) {
            int count = group.getChildCount();
            for (int i = 0; i < count; i++) {
                Integer found = inspectMicCircleBackground(group.getChildAt(i), depth + 1, fg, isDarkTheme);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static Integer inspectMicCircleDiameter(View view, int depth) {
        if (view == null || depth > 3) {
            return null;
        }
        if (".background-icon.for-mic".equals(view.getTag())
                && view.getWidth() > 0 && view.getHeight() > 0) {
            return Integer.valueOf(Math.min(view.getWidth(), view.getHeight()));
        }
        if (view instanceof ViewGroup group) {
            int count = group.getChildCount();
            for (int i = 0; i < count; i++) {
                Integer found = inspectMicCircleDiameter(group.getChildAt(i), depth + 1);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static boolean isValidCircleBg(int color, int fg, boolean isDarkTheme) {
        if (Color.alpha(color) < 180) {
            return false;
        }
        int c = opaque(color);
        double lum = relativeLuminance(c);
        if (isDarkTheme && lum > 0.35) {
            return false;
        }
        if (!isDarkTheme && lum < 0.45) {
            return false;
        }
        return contrastRatio(c, fg) >= 2.2;
    }

    private static Integer inspectRenderedForegroundColor(View view, int depth) {
        if (view == null || depth > 4) {
            return null;
        }
        if (view instanceof ImageView) {
            ColorStateList tint = ((ImageView) view).getImageTintList();
            if (tint != null) {
                int color = tint.getDefaultColor();
                if (Color.alpha(color) >= 128) {
                    return Integer.valueOf(color);
                }
            }
        } else if (view instanceof TextView) {
            int color = ((TextView) view).getCurrentTextColor();
            if (Color.alpha(color) >= 128) {
                return Integer.valueOf(color);
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            int count = group.getChildCount();
            for (int i = 0; i < count; i++) {
                Integer found = inspectRenderedForegroundColor(group.getChildAt(i), depth + 1);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static int resolvePillSurfaceColor(
            Context context, Object inflater, int fgColor, boolean isThemeDark) {
        if (inflater != null) {
            for (String tag : BG_COLOR_TAGS) {
                Integer c = queryInflaterColor(inflater, tag, true);
                if (c == null || Color.alpha(c.intValue()) < 200) {
                    continue;
                }
                int candidate = opaque(c.intValue());
                if (isThemeDark && candidate == Color.WHITE) {
                    continue;
                }
                if (contrastRatio(candidate, fgColor) >= MIN_CANDIDATE_CONTRAST) {
                    return candidate;
                }
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            try {
                int resId = isThemeDark
                        ? android.R.color.system_neutral1_800
                        : android.R.color.system_neutral1_50;
                int sysColor = opaque(context.getColor(resId));
                if (contrastRatio(sysColor, fgColor) >= MIN_CANDIDATE_CONTRAST) {
                    return sysColor;
                }
            } catch (Throwable ignored) {
                // Fall back to static Material 3 surface color.
            }
        }
        return isThemeDark ? FALLBACK_DARK_SURFACE : FALLBACK_LIGHT_SURFACE;
    }

    private static int resolveStrokeColor(int pillColor, boolean isThemeDark) {
        double lum = relativeLuminance(pillColor);
        if (isThemeDark && lum < 0.06) {
            return DARK_HAIRLINE_STROKE;
        }
        if (!isThemeDark && lum > 0.90) {
            return LIGHT_HAIRLINE_STROKE;
        }
        return 0;
    }

    private static Object getLayoutInflaterSafely(Context context) {
        try {
            return context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static ColorStateList queryInflaterColorStateList(
            Object inflater, String tag, boolean isBackground) {
        if (inflater == null || tag == null) {
            return null;
        }
        InflaterHandles handles = resolveHandles(inflater.getClass());
        Method method = isBackground ? handles.bgMethod : handles.fgMethod;
        if (method == null) {
            return null;
        }
        try {
            Object result = method.invoke(inflater, tag);
            if (result instanceof ColorStateList) {
                return (ColorStateList) result;
            }
        } catch (Throwable ignored) {
            // Fall through to next selector / fallback.
        }
        return null;
    }

    private static Integer queryInflaterColor(Object inflater, String tag, boolean isBackground) {
        ColorStateList csl = queryInflaterColorStateList(inflater, tag, isBackground);
        return csl != null ? Integer.valueOf(csl.getDefaultColor()) : null;
    }

    private static InflaterHandles resolveHandles(Class<?> cls) {
        InflaterHandles existing = cachedHandles;
        if (existing != null && existing.inflaterClass == cls) {
            return existing;
        }
        Method bg = findColorLookupMethod(cls, RamblerDynamicConfig.STYLED_INFLATER_BG_COLOR_METHOD);
        Method fg = findColorLookupMethod(cls, RamblerDynamicConfig.STYLED_INFLATER_FG_COLOR_METHOD);
        InflaterHandles created = new InflaterHandles(cls, bg, fg);
        cachedHandles = created;
        return created;
    }

    private static Method findColorLookupMethod(Class<?> cls, String name) {
        if (cls == null || name == null || name.isEmpty()) {
            return null;
        }
        try {
            Method m = cls.getMethod(name, String.class);
            if (ColorStateList.class.isAssignableFrom(m.getReturnType())) {
                m.setAccessible(true);
                return m;
            }
        } catch (Throwable ignored) {
            // Method absent on non-styled LayoutInflater (e.g. PhoneLayoutInflater / Robolectric).
        }
        return null;
    }

    private static boolean isDarkUiMode(Context context) {
        if (context == null || context.getResources() == null) {
            return true;
        }
        Configuration cfg = context.getResources().getConfiguration();
        return cfg != null
                && (cfg.uiMode & Configuration.UI_MODE_NIGHT_MASK)
                        == Configuration.UI_MODE_NIGHT_YES;
    }

    private static int opaque(int color) {
        return 0xFF000000 | (color & 0x00FFFFFF);
    }

    static double relativeLuminance(int color) {
        double r = linearize(Color.red(color) / 255.0);
        double g = linearize(Color.green(color) / 255.0);
        double b = linearize(Color.blue(color) / 255.0);
        return 0.2126 * r + 0.7152 * g + 0.0722 * b;
    }

    private static double linearize(double channel) {
        return channel <= 0.03928
                ? channel / 12.92
                : Math.pow((channel + 0.055) / 1.055, 2.4);
    }

    static double contrastRatio(int colorA, int colorB) {
        double l1 = relativeLuminance(colorA);
        double l2 = relativeLuminance(colorB);
        double lighter = Math.max(l1, l2);
        double darker = Math.min(l1, l2);
        return (lighter + 0.05) / (darker + 0.05);
    }

    private static final class InflaterHandles {
        final Class<?> inflaterClass;
        final Method bgMethod;
        final Method fgMethod;

        InflaterHandles(Class<?> inflaterClass, Method bgMethod, Method fgMethod) {
            this.inflaterClass = inflaterClass;
            this.bgMethod = bgMethod;
            this.fgMethod = fgMethod;
        }
    }

    static final class PillBackgroundDrawable extends GradientDrawable {
        final int fillColor;
        final int strokeColor;
        final float cornerRadiusPx;
        int fgColor;
        int inflaterHash;

        PillBackgroundDrawable(
                int fillColor,
                int strokeColor,
                int strokeWidthPx,
                float cornerRadiusPx,
                int fgColor,
                int inflaterHash) {
            this.fillColor = fillColor;
            this.strokeColor = strokeColor;
            this.cornerRadiusPx = cornerRadiusPx;
            this.fgColor = fgColor;
            this.inflaterHash = inflaterHash;
            setShape(GradientDrawable.RECTANGLE);
            setColor(fillColor);
            setCornerRadius(cornerRadiusPx);
            if (strokeWidthPx > 0 && strokeColor != 0) {
                setStroke(strokeWidthPx, strokeColor);
            }
        }

        boolean matches(int currentFgColor, float currentRadiusPx, int currentInflaterHash) {
            return this.fgColor == currentFgColor
                    && this.inflaterHash == currentInflaterHash
                    && Math.abs(this.cornerRadiusPx - currentRadiusPx) < 0.5f;
        }
    }
}
