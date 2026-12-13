package com.smartworldarafath.gboardpro.extension.keyboard;

import android.app.Dialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.PorterDuffXfermode;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.StateListDrawable;
import android.inputmethodservice.InputMethodService;
import android.os.Build;
import android.preference.PreferenceManager;
import android.text.TextUtils;
import android.util.LruCache;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.TextView;

import com.smartworldarafath.gboardpro.extension.settings.GboardM3Helper;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;

public final class GboardKeyboardLiquidGlassRuntime {

    private static final int ID_SOFT_KEY_HOST = 0x7f0b03be;
    private static final int ID_SOFT_KEY_INNER = 0x7f0b0084;
    private static final int ID_SOFT_KEY_ICON = 0x7f0b03c0;
    private static final int ID_SOFT_KEY_LABEL = 0x7f0b05f3;
    private static final int ID_SOFT_KEY_CHEVRON = 0x7f0b0083;
    private static final int ID_SOFT_KEY_MIC_BG = 0x7f0b065c;
    private static final int ID_SOFT_KEY_POWER_IND = 0x7f0b072e;

    private static final int ID_KEY_POS_DEL = 0x7f0b04ea;
    private static final int ID_KEY_POS_IME_ACTION = 0x7f0b050d;
    private static final int ID_KEY_POS_SHIFT = 0x7f0b05b0;
    private static final int ID_KEY_POS_SHIFT_RIGHT = 0x7f0b05b1;

    private static final int ID_KEY_HEADER_AP_MENU = 0x7f0b0500;
    private static final int ID_KEY_HEADER_EXTRA_END = 0x7f0b0505;
    private static final int ID_KEY_HEADER_POWER = 0x7f0b0507;
    private static final int ID_KEY_HEADER_EXTRA_START = 0x7f0b050a;
    private static final int ID_KEY_HEADER_VOICE = 0x7f0b050b;

    private static final int ID_ACCESS_POINTS_BAR = 0x7f0b007f;
    private static final int ID_ACCESS_POINTS_PANEL_V2 = 0x7f0b0091;
    private static final int ID_ACCESS_POINTS_EDIT_PAGE = 0x7f0b0085;
    private static final int ID_ACCESS_POINTS_EDIT_CONTAINER = 0x7f0b0086;
    private static final int ID_ACCESS_POINTS_EDIT_BTN = 0x7f0b0088;
    private static final int ID_ACCESS_POINTS_EDIT_HOLDER = 0x7f0b0089;
    private static final int ID_ACCESS_POINTS_PAGER = 0x7f0b008c;

    private static final int ID_EMOJI_HEADER_ICON_CONTAINER = 0x7f0b0272;
    private static final int ID_EMOJI_HEADER_ICON = 0x7f0b0271;
    private static final int ID_EMOJI_HEADER_INDICATOR = 0x7f0b0274;
    private static final int ID_EMOJI_HEADER_LEFT_BTN = 0x7f0b02b2;
    private static final int ID_EMOJI_HEADER_WRAPPER = 0x7f0b03ac;
    private static final int ID_EMOJI_HEADER_START_RV = 0x7f0b05e1;
    private static final int ID_EMOJI_NAV_BAR = 0x7f0b02bd;
    private static final int ID_EMOJI_NAV_BAR_SCROLL = 0x7f0b02c2;
    private static final int ID_EMOJI_NAV_ABC = 0x7f0b02a8;
    private static final int ID_EMOJI_NAV_RECYCLER = 0x7f0b02a9;
    private static final int ID_EMOJI_NAV_ITEM_ROOT = 0x7f0b02aa;
    private static final int ID_EMOJI_NAV_ITEM_ICON = 0x7f0b02ab;
    private static final int ID_EMOJI_NAV_ALT_LEFT = 0x7f0b0683;
    private static final int ID_EMOJI_NAV_DEL = 0x7f0b02bc;
    private static final int ID_EMOJI_NAV_DIVIDER = 0x7f0b02ac;

    private static final Map<View, Boolean> sHookedKeyboards = new WeakHashMap<View, Boolean>();
    private static final Map<View, Boolean> sHookedHeaderOrbs = new WeakHashMap<View, Boolean>();
    private static final Map<View, Boolean> sHookedNavBars = new WeakHashMap<View, Boolean>();
    private static final Map<View, Boolean> sHookedHeaderRoots = new WeakHashMap<View, Boolean>();
    private static final Map<View, Drawable> sSavedOriginalBackgrounds = new WeakHashMap<View, Drawable>();
    private static final Map<View, ColorStateList> sSavedOriginalBackgroundTints = new WeakHashMap<View, ColorStateList>();
    private static final Map<View, Drawable> sSavedOriginalForegrounds = new WeakHashMap<View, Drawable>();
    private static final Map<ImageView, ColorStateList> sSavedOriginalImageTints = new WeakHashMap<ImageView, ColorStateList>();
    private static final Map<ImageView, ColorFilter> sSavedOriginalColorFilters = new WeakHashMap<ImageView, ColorFilter>();
    private static final Map<ImageView, Drawable> sSavedOriginalImageDrawables = new WeakHashMap<ImageView, Drawable>();
    private static final Map<TextView, ColorStateList> sSavedOriginalTextColors = new WeakHashMap<TextView, ColorStateList>();
    private static final Map<Window, Integer> sSavedOriginalNavBarColors = new WeakHashMap<Window, Integer>();
    private static final Map<Window, Integer> sLastAppliedNavBarColors = new WeakHashMap<Window, Integer>();
    private static final Map<Window, Boolean> sGlassBlurAppliedWindows = new WeakHashMap<Window, Boolean>();
    private static final Map<Window, Drawable> sSavedOriginalWindowBackgrounds = new WeakHashMap<Window, Drawable>();
    private static volatile boolean sHasStyledAnyCustomUi = false;
    private static final Map<View, Boolean> sScopedBlurAttempted = new WeakHashMap<View, Boolean>();
    private static volatile boolean sLoggedScopedBlurStatus = false;
    private static final Map<View, Integer> sSampledGboardThemeColors = new WeakHashMap<View, Integer>();
    private static final Map<View, String> sSampledThemeSpecKeys = new WeakHashMap<View, String>();
    private static final int ID_BOTTOM_BORDER_STRIP = 0x7f0b05c7;
    private static final Map<View, Boolean> sModifiedInkViews = new WeakHashMap<View, Boolean>();
    private static final Map<View, Integer> sModifiedInkColors = new WeakHashMap<View, Integer>();
    private static final Map<View, Boolean> sModifiedTextViews = new WeakHashMap<View, Boolean>();
    private static final Map<TextView, Typeface> sSavedOriginalTypefaces = new WeakHashMap<TextView, Typeface>();
    private static final Map<View, Boolean> sEmojiOrbSelectionState = new WeakHashMap<View, Boolean>();
    private static final LruCache<String, Bitmap> sEmoji3DCache = new LruCache<String, Bitmap>(280);

    private GboardKeyboardLiquidGlassRuntime() {
    }

    public static void onUiStyleModeChanged() {
        try {
            sEmoji3DCache.evictAll();
            sModifiedInkColors.clear();
            sEmojiOrbSelectionState.clear();
            sSampledGboardThemeColors.clear();
            sScopedBlurAttempted.clear();
            for (View v : new ArrayList<View>(sHookedKeyboards.keySet())) {
                if (v != null && v.getContext() != null) {
                    restoreKeyboardAndAncestors(v);
                    if (isAnyCustomKeyboardUiEnabled(v.getContext())) {
                        styleKeyboardNow(v);
                    }
                    v.invalidate();
                }
            }
            for (View v : new ArrayList<View>(sHookedHeaderRoots.keySet())) {
                if (v != null && v.getContext() != null) {
                    restoreClassicTree(v);
                    if (isAnyCustomKeyboardUiEnabled(v.getContext())) {
                        styleKeyboardTree(v, GboardM3Helper.Palette.forContext(v.getContext()));
                    }
                    v.invalidate();
                }
            }
            for (View v : new ArrayList<View>(sHookedNavBars.keySet())) {
                if (v != null && v.getContext() != null) {
                    restoreClassicTree(v);
                    if (v instanceof ViewGroup navVg && isAnyCustomKeyboardUiEnabled(v.getContext())) {
                        styleEmojiBottomNavBar(navVg, GboardM3Helper.Palette.forContext(v.getContext()));
                    }
                    v.invalidate();
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static boolean isLiquidGlassEnabled(Context ctx) {
        return ctx != null && GboardM3Helper.isLiquidGlassUiEnabled(ctx);
    }

    private static boolean isNothingUiEnabled(Context ctx) {
        return ctx != null && GboardM3Helper.isNothingUiEnabled(ctx);
    }

    private static boolean isGlassmorphismEnabled(Context ctx) {
        return ctx != null && GboardM3Helper.isGlassmorphismUiEnabled(ctx);
    }

    private static boolean isAnyCustomKeyboardUiEnabled(Context ctx) {
        return isLiquidGlassEnabled(ctx) || isNothingUiEnabled(ctx) || isGlassmorphismEnabled(ctx);
    }

    private static final class LiquidGlassBackdropColorDrawable extends ColorDrawable {
        final String tag;

        LiquidGlassBackdropColorDrawable(int color, String tag) {
            super(color);
            this.tag = tag;
        }
    }

    private static boolean isLiquidGlassDrawable(Drawable d) {
        return d instanceof LiquidGlassBackdropColorDrawable
                || d instanceof LiquidGlassKeycapDrawable
                || d instanceof LiquidGlassOrbRoleDrawable
                || d instanceof LiquidGlassAccessPointPillDrawable
                || d instanceof LiquidGlassCapsuleDrawable
                || d instanceof LiquidGlassRecessedTrayDrawable
                || d instanceof LiquidGlassBarOutlineTrackDrawable
                || d instanceof LiquidGlassCategoryStripDrawable
                || d instanceof LiquidGlassEmojiCategoryOrbDrawable
                || d instanceof NothingKeycapDrawable
                || d instanceof NothingToolbarKeyDrawable
                || d instanceof NothingAccessPointPillDrawable
                || d instanceof NothingCapsuleDrawable
                || d instanceof GlassmorphismBackdropDrawable
                || d instanceof GlassmorphismBlurredBackdropDrawable
                || d instanceof GlassmorphismKeycapDrawable
                || d instanceof GlassmorphismToolbarSunburstDrawable
                || d instanceof GlassmorphismAccessPointPillDrawable
                || d instanceof GlassmorphismCapsuleDrawable;
    }

    private static void saveOriginalBackgroundOnce(View v) {
        if (v == null) return;
        Drawable cur = v.getBackground();
        if (!sSavedOriginalBackgrounds.containsKey(v)) {
            if (!isLiquidGlassDrawable(cur)) {
                sSavedOriginalBackgrounds.put(v, cur);
            }
        } else if (cur != null && !isLiquidGlassDrawable(cur)) {
            // Gboard replaced this view's background (e.g., new theme applied): refresh snapshot and invalidate cache.
            sSavedOriginalBackgrounds.put(v, cur);
            sSampledGboardThemeColors.clear();
            sScopedBlurAttempted.clear();
            sSampledThemeSpecKeys.clear();
        }
        if (!sSavedOriginalBackgroundTints.containsKey(v)) {
            sSavedOriginalBackgroundTints.put(v, v.getBackgroundTintList());
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !sSavedOriginalForegrounds.containsKey(v)) {
            sSavedOriginalForegrounds.put(v, v.getForeground());
        }
    }

    private static Window findImsWindow(Context ctx) {
        Context cur = ctx;
        int guard = 0;
        while (cur instanceof ContextWrapper && !(cur instanceof InputMethodService) && guard < 12) {
            cur = ((ContextWrapper) cur).getBaseContext();
            guard++;
        }
        if (cur instanceof InputMethodService ims) {
            Dialog d = ims.getWindow();
            if (d != null) return d.getWindow();
        }
        return null;
    }

    private static void restoreKeyboardAndAncestors(View kbView) {
        if (kbView == null) return;
        sScopedBlurAttempted.clear();
        Window imsWin = findImsWindow(kbView.getContext());
        if (imsWin != null) {
            applyImsWindowBlur(imsWin, kbView.getContext(), false);
            sLastAppliedNavBarColors.remove(imsWin);
            if (sSavedOriginalNavBarColors.containsKey(imsWin)) {
                Integer origNav = sSavedOriginalNavBarColors.remove(imsWin);
                if (origNav != null) {
                    imsWin.setNavigationBarColor(origNav);
                }
            }
        }
        View root = kbView.getRootView();
        if (root != null) {
            restoreClassicTree(root);
        } else {
            restoreClassicTree(kbView);
        }
        ViewParent p = kbView.getParent();
        int depth = 0;
        while (p instanceof View pv && depth < 6) {
            if (sSavedOriginalBackgrounds.containsKey(pv)) {
                pv.setBackground(sSavedOriginalBackgrounds.remove(pv));
            }
            if (sSavedOriginalBackgroundTints.containsKey(pv)) {
                pv.setBackgroundTintList(sSavedOriginalBackgroundTints.remove(pv));
            }
            p = pv.getParent();
            depth++;
        }
        if (kbView.getContext() != null && !isAnyCustomKeyboardUiEnabled(kbView.getContext())) {
            sHasStyledAnyCustomUi = false;
        }
    }

    private static void restoreClassicTree(View view) {
        if (view == null) return;
        if (sSavedOriginalBackgrounds.containsKey(view)) {
            Drawable orig = sSavedOriginalBackgrounds.remove(view);
            view.setBackground(orig);
            if (view.getVisibility() == View.GONE && view.getId() != ID_EMOJI_NAV_DIVIDER) {
                view.setVisibility(View.VISIBLE);
            }
        } else if (isLiquidGlassDrawable(view.getBackground())) {
            view.setBackground(null);
        }
        if (sSavedOriginalBackgroundTints.containsKey(view)) {
            view.setBackgroundTintList(sSavedOriginalBackgroundTints.remove(view));
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && sSavedOriginalForegrounds.containsKey(view)) {
            view.setForeground(sSavedOriginalForegrounds.remove(view));
        }
        if (view instanceof ImageView iv && sSavedOriginalImageDrawables.containsKey(iv)) {
            Drawable origDrw = sSavedOriginalImageDrawables.remove(iv);
            if (origDrw != null && iv.getDrawable() == null) {
                iv.setImageDrawable(origDrw);
            }
        }
        if (Boolean.TRUE.equals(sModifiedInkViews.remove(view)) && view instanceof ImageView iv) {
            ColorFilter origCf = sSavedOriginalColorFilters.containsKey(iv)
                    ? sSavedOriginalColorFilters.remove(iv) : null;
            iv.setColorFilter(origCf);
            if (sSavedOriginalImageTints.containsKey(iv)) {
                ColorStateList origTint = sSavedOriginalImageTints.remove(iv);
                if (origTint != null) {
                    iv.setImageTintList(origTint);
                }
            }
        }
        if (Boolean.TRUE.equals(sModifiedTextViews.remove(view)) && view instanceof TextView tv) {
            if (sSavedOriginalTextColors.containsKey(tv)) {
                ColorStateList origColors = sSavedOriginalTextColors.remove(tv);
                if (origColors != null) {
                    tv.setTextColor(origColors);
                }
            }
            if (sSavedOriginalTypefaces.containsKey(tv)) {
                Typeface origTf = sSavedOriginalTypefaces.remove(tv);
                tv.setTypeface(origTf);
            }
        }
        sModifiedInkColors.remove(view);
        sEmojiOrbSelectionState.remove(view);
        if (view.getId() == ID_EMOJI_HEADER_INDICATOR && view.getAlpha() == 0f) {
            view.setAlpha(1f);
        }
        if (view.getId() == ID_EMOJI_NAV_DIVIDER && view.getVisibility() == View.GONE) {
            view.setVisibility(View.VISIBLE);
        }
        if (view instanceof ViewGroup vg) {
            for (int i = 0; i < vg.getChildCount(); i++) {
                restoreClassicTree(vg.getChildAt(i));
            }
        }
    }

    private static String paletteTag(GboardM3Helper.Palette p) {
        return p.isAmoled + "_" + p.isNight + "_" + p.accent + "_" + p.windowBackground;
    }

    private static float dpF(Context ctx, float dp) {
        return TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, dp, ctx.getResources().getDisplayMetrics());
    }

    private static int dp(Context ctx, int dp) {
        return Math.round(dpF(ctx, dp));
    }

    private static void setBackgroundColorIfChanged(View v, int color) {
        if (v == null) return;
        Drawable bg = v.getBackground();
        if (bg instanceof LiquidGlassBackdropColorDrawable lg && lg.getColor() == color) {
            return;
        }
        v.setBackground(new LiquidGlassBackdropColorDrawable(color, "lg_bg_" + color));
    }

    private static boolean tintImageViewIfChanged(ImageView iv, int color) {
        if (iv == null) return false;
        if (!sSavedOriginalColorFilters.containsKey(iv)) {
            sSavedOriginalColorFilters.put(iv, iv.getColorFilter());
        }
        Integer prev = sModifiedInkColors.get(iv);
        if (prev != null && prev.intValue() == color && iv.getColorFilter() != null) {
            return false;
        }
        sModifiedInkViews.put(iv, Boolean.TRUE);
        sModifiedInkColors.put(iv, color);
        // Apply ColorFilter only so Gboard's underlying Drawable/ColorStateList tint stays unmutated for Classic restore.
        iv.setColorFilter(new PorterDuffColorFilter(color, PorterDuff.Mode.SRC_IN));
        return true;
    }

    private static void setTextColorIfChanged(TextView tv, int color) {
        if (tv == null) return;
        if (!sSavedOriginalTextColors.containsKey(tv)) {
            sSavedOriginalTextColors.put(tv, tv.getTextColors());
        }
        sModifiedTextViews.put(tv, Boolean.TRUE);
        if (tv.getCurrentTextColor() != color) {
            tv.setTextColor(color);
        }
    }

    private static void setNothingDotTypefaceIfChanged(TextView tv) {
        if (tv == null) return;
        Context ctx = tv.getContext();
        Typeface dotTf = GboardM3Helper.getNothingDotTypeface(ctx);
        if (dotTf == null) return;
        if (!sSavedOriginalTypefaces.containsKey(tv)) {
            sSavedOriginalTypefaces.put(tv, tv.getTypeface());
        }
        sModifiedTextViews.put(tv, Boolean.TRUE);
        if (tv.getTypeface() != dotTf) {
            tv.setTypeface(dotTf);
        }
    }

    private static void ensureUnclipped(ViewGroup vg) {
        if (vg == null) return;
        if (vg.getClipChildren()) {
            vg.setClipChildren(false);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP && vg.getClipToPadding()) {
            vg.setClipToPadding(false);
        }
    }

    // =========================================================================
    // 1. SoftKeyboardView + Header / Emoji Picker Tree Styling
    // =========================================================================

    public static void styleKeyboardView(final View view) {
        if (view == null) return;
        try {
            Context ctx = view.getContext();
            if (ctx == null) return;
            if (!isAnyCustomKeyboardUiEnabled(ctx)) {
                if (sHasStyledAnyCustomUi) {
                    restoreKeyboardAndAncestors(view);
                }
                return;
            }
            if (!Boolean.TRUE.equals(sHookedKeyboards.get(view))) {
                sHookedKeyboards.put(view, Boolean.TRUE);
                ViewTreeObserver vto = view.getViewTreeObserver();
                if (vto != null && vto.isAlive()) {
                    vto.addOnPreDrawListener(() -> {
                        try {
                            styleKeyboardNow(view);
                        } catch (Throwable ignored) {
                        }
                        return true;
                    });
                }
            }
            styleKeyboardNow(view);
        } catch (Throwable ignored) {
        }
    }

    private static void styleKeyboardNow(View view) {
        if (view == null || view.getContext() == null) return;
        if (!isAnyCustomKeyboardUiEnabled(view.getContext())) {
            if (sHasStyledAnyCustomUi) {
                restoreKeyboardAndAncestors(view);
            }
            return;
        }
        sHasStyledAnyCustomUi = true;
        GboardM3Helper.Palette palette = GboardM3Helper.Palette.forContext(view.getContext());
        int sampledTheme = (isNothingUiEnabled(view.getContext()) || isGlassmorphismEnabled(view.getContext()))
                ? 0 : sampleUnderlyingThemeColor(view, palette);
        if (sampledTheme != 0) {
            sSampledGboardThemeColors.put(view, sampledTheme);
        }
        styleKeyboardSurface(view, palette, sampledTheme);
        styleKeyboardTree(view, palette, sampledTheme);
        // Also style any sibling CandidatesHolder / NavigationBarFrame / divider / InputArea strips under DecorView
        View root = view.getRootView();
        if (root instanceof ViewGroup rootVg && root != view) {
            styleDecorSiblings(rootVg, view, palette, sampledTheme);
        }
        // If hosted inside a Dialog/BottomSheet preview (e.g. Gboard Theme preview), style Cancel/Apply dialog buttons too.
        if (root != null && findImsWindow(view.getContext()) == null) {
            GboardM3Helper.styleDialogTree(root, view.getContext());
        }
    }

    private static Bitmap sThemeSampleBitmap;
    private static Canvas sThemeSampleCanvas;

    private static int extractDrawableColor(Drawable d) {
        if (d == null || isLiquidGlassDrawable(d)) return 0;
        if (d instanceof ColorDrawable cd) {
            int c = cd.getColor();
            return Color.alpha(c) >= 120 ? (c | 0xFF000000) : 0;
        }
        if (d instanceof GradientDrawable gd) {
            ColorStateList csl = gd.getColor();
            if (csl != null) {
                int c = csl.getDefaultColor();
                if (Color.alpha(c) >= 120) return c | 0xFF000000;
            }
            int[] cols = gd.getColors();
            if (cols != null && cols.length > 0 && Color.alpha(cols[0]) >= 120) {
                return cols[0] | 0xFF000000;
            }
        }
        if (d instanceof LayerDrawable ld) {
            for (int i = ld.getNumberOfLayers() - 1; i >= 0; i--) {
                int c = extractDrawableColor(ld.getDrawable(i));
                if (c != 0) return c;
            }
        }
        if (d instanceof StateListDrawable sld) {
            int c = extractDrawableColor(sld.getCurrent());
            if (c != 0) return c;
        }
        // Universal fallback for Gboard custom/bitmap/nine-patch theme drawables
        try {
            Drawable target = d.getCurrent() != null ? d.getCurrent() : d;
            if (isLiquidGlassDrawable(target)) return 0;
            if (sThemeSampleBitmap == null) {
                sThemeSampleBitmap = Bitmap.createBitmap(12, 12, Bitmap.Config.ARGB_8888);
                sThemeSampleCanvas = new Canvas(sThemeSampleBitmap);
            }
            Rect prevBounds = target.copyBounds();
            sThemeSampleBitmap.eraseColor(Color.TRANSPARENT);
            target.setBounds(0, 0, 12, 12);
            target.draw(sThemeSampleCanvas);
            target.setBounds(prevBounds);
            int[] pts = new int[]{6, 6, 2, 2, 9, 2, 2, 9, 9, 9};
            for (int i = 0; i < pts.length; i += 2) {
                int px = sThemeSampleBitmap.getPixel(pts[i], pts[i + 1]);
                if (Color.alpha(px) >= 120) {
                    int opaque = px | 0xFF000000;
                    if (isThemeColorUsable(opaque)) {
                        return opaque;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return 0;
    }

    private static boolean isThemeColorUsable(int c) {
        if (c == 0) return false;
        int rgb = c | 0xFF000000;
        if (rgb == 0xFFECEAF5 || rgb == 0xFFFFFFFF || rgb == 0xFF000000 || rgb == 0xFF141722) {
            return false;
        }
        int r = Color.red(rgb);
        int g = Color.green(rgb);
        int b = Color.blue(rgb);
        int max = Math.max(r, Math.max(g, b));
        int min = Math.min(r, Math.min(g, b));
        // Accept any chromatic color or purposeful medium-tone backdrop (skip pure white/black greys)
        return (max - min) >= 6 || (max >= 42 && max <= 220);
    }

    private static int normalizeThemeTintColor(int rawColor, boolean isNight) {
        if (rawColor == 0) return 0;
        float[] hsv = new float[3];
        Color.colorToHSV(rawColor | 0xFF000000, hsv);
        if (hsv[1] >= 0.08f) {
            // Preserve the exact hue of the selected Gboard theme while giving it clean crystal luminosity
            if (isNight) {
                hsv[1] = Math.max(hsv[1], 0.36f);
                hsv[2] = Math.max(0.42f, Math.min(0.68f, hsv[2] < 0.35f ? 0.48f : hsv[2]));
            } else {
                hsv[1] = Math.max(Math.min(hsv[1], 0.65f), 0.28f);
                hsv[2] = Math.max(0.68f, Math.min(0.88f, hsv[2] < 0.55f ? 0.78f : hsv[2]));
            }
        }
        return Color.HSVToColor(hsv);
    }

    private static String readActiveThemeSpec(Context ctx) {
        if (ctx == null) return "";
        try {
            SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(ctx);
            if (prefs == null) return "";
            String direct = prefs.getString("additional_keyboard_theme", null);
            String recent = prefs.getString("recent_theme_spec_json_array", null);
            if (!TextUtils.isEmpty(direct)) return direct;
            if (!TextUtils.isEmpty(recent)) {
                JSONArray arr = new JSONArray(recent);
                if (arr.length() > 0) {
                    JSONObject first = arr.optJSONObject(0);
                    if (first != null) {
                        return first.optString("additional_keyboard_theme", "");
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return "";
    }

    private static int inferColorFromThemeSpec(String spec) {
        if (TextUtils.isEmpty(spec)) return 0;
        String s = spec.toLowerCase(Locale.US);
        if (s.contains("color_green") || s.contains("green")) return 0xFF388E3C;
        if (s.contains("color_red") || s.contains("red")) return 0xFFB73333;
        if (s.contains("google_blue") || s.contains("color_blue") || s.contains("blue")) return 0xFF2B6CB0;
        if (s.contains("pink") || s.contains("rose")) return 0xFFB83B74;
        if (s.contains("purple") || s.contains("violet")) return 0xFF6B46C1;
        if (s.contains("teal") || s.contains("cyan")) return 0xFF00897B;
        if (s.contains("orange") || s.contains("amber")) return 0xFFD96B27;
        if (s.contains("yellow") || s.contains("gold")) return 0xFFC59B27;
        if (s.contains("brown")) return 0xFF795548;
        return 0;
    }

    private static int sampleColorFromTree(View v) {
        if (v == null) return 0;
        Drawable curBg = v.getBackground();
        if (curBg != null && !isLiquidGlassDrawable(curBg)) {
            int curC = extractDrawableColor(curBg);
            if (isThemeColorUsable(curC)) return curC;
        }
        int c = extractDrawableColor(sSavedOriginalBackgrounds.get(v));
        if (isThemeColorUsable(c)) return c;
        if (v instanceof ViewGroup vg) {
            for (int i = 0; i < vg.getChildCount(); i++) {
                View ch = vg.getChildAt(i);
                if (ch == null) continue;
                String cn = ch.getClass().getName();
                int cid = ch.getId();
                if (cid == ID_BOTTOM_BORDER_STRIP || cid == android.R.id.navigationBarBackground
                        || cn.contains("NavigationBarFrame") || cn.contains("InputArea") || cn.contains("Keyboard")
                        || cn.contains("Candidates") || cn.contains("FrameLayout") || cn.contains("LinearLayout")
                        || cn.contains("InputView")) {
                    c = sampleColorFromTree(ch);
                    if (isThemeColorUsable(c)) return c;
                }
            }
        }
        return 0;
    }

    private static int sampleUnderlyingThemeColor(View kbView, GboardM3Helper.Palette palette) {
        if (kbView == null) return 0;
        String spec = readActiveThemeSpec(kbView.getContext());
        String fullKey = spec + "|" + palette.isNight + "|" + palette.isAmoled;
        String prevKey = sSampledThemeSpecKeys.get(kbView);
        if (!fullKey.equals(prevKey)) {
            sSampledThemeSpecKeys.put(kbView, fullKey);
            sSampledGboardThemeColors.remove(kbView);
        }

        Window imsWin = findImsWindow(kbView.getContext());
        if (imsWin != null) {
            int curNav = imsWin.getNavigationBarColor();
            Integer lastApplied = sLastAppliedNavBarColors.get(imsWin);
            if (lastApplied != null && curNav != lastApplied.intValue() && Color.alpha(curNav) >= 120) {
                sSavedOriginalNavBarColors.put(imsWin, curNav);
                sSampledGboardThemeColors.remove(kbView);
            }
        }

        Integer cached = sSampledGboardThemeColors.get(kbView);
        if (cached != null && isThemeColorUsable(cached)) return cached;

        int rawColor = sampleColorFromTree(kbView);
        ViewParent p = kbView.getParent();
        int depth = 0;
        while (!isThemeColorUsable(rawColor) && p instanceof View pv && depth < 10) {
            rawColor = sampleColorFromTree(pv);
            p = pv.getParent();
            depth++;
        }
        if (!isThemeColorUsable(rawColor)) {
            View root = kbView.getRootView();
            if (root != null) {
                rawColor = sampleColorFromTree(root);
            }
        }
        if (!isThemeColorUsable(rawColor) && imsWin != null) {
            Integer origNav = sSavedOriginalNavBarColors.get(imsWin);
            int navC = origNav != null ? origNav : imsWin.getNavigationBarColor();
            if (Color.alpha(navC) >= 120 && isThemeColorUsable(navC)) {
                rawColor = navC | 0xFF000000;
            }
        }
        if (!isThemeColorUsable(rawColor)) {
            rawColor = inferColorFromThemeSpec(spec);
        }
        if (!isThemeColorUsable(rawColor)) {
            return 0;
        }
        int normalized = normalizeThemeTintColor(rawColor, palette.isNight);
        return normalized != 0 ? normalized : rawColor;
    }

    private static int computeGlassBackdropColor(GboardM3Helper.Palette palette, int sampledTheme) {
        int base;
        if (palette.isAmoled) {
            base = 0xFF000000;
        } else if (palette.windowBackground == 0xFF121214) {
            base = 0xFF121214;
        } else if (palette.isNight) {
            base = GboardM3Helper.blendColor(0xFF141722, palette.windowBackground, 0.55f);
        } else {
            base = 0xFFECEAF5;
        }
        if (sampledTheme == 0 || palette.isAmoled || palette.windowBackground == 0xFF121214) {
            return base;
        }
        float mix = palette.isNight ? 0.34f : 0.25f;
        return GboardM3Helper.blendColor(base, sampledTheme, mix);
    }

    private static boolean isLightColor(int color) {
        float lum = (0.299f * Color.red(color) + 0.587f * Color.green(color) + 0.114f * Color.blue(color)) / 255f;
        return lum > 0.55f;
    }

    private static int computeGlassmorphismSurfaceTint(GboardM3Helper.Palette palette, boolean richFallback) {
        if (palette != null && palette.isNight) {
            return richFallback ? 0xAE141912 : 0x90141912;
        }
        return richFallback ? 0x96EDF2EE : 0x78EDF2EE;
    }

    private static Drawable tryCreateScopedViewBlurDrawable(View view, Context ctx, int radiusDp, float topCornerDp) {
        if (view == null || ctx == null || Build.VERSION.SDK_INT < 31) {
            return null;
        }
        try {
            Object viewRoot = view.getClass().getMethod("getViewRootImpl").invoke(view);
            if (viewRoot == null) {
                return null;
            }
            Object blurObj = viewRoot.getClass().getMethod("createBackgroundBlurDrawable").invoke(viewRoot);
            if (!(blurObj instanceof Drawable blurDrawable)) {
                return null;
            }
            int radiusPx = Math.max(12, dp(ctx, radiusDp));
            blurObj.getClass().getMethod("setBlurRadius", int.class).invoke(blurObj, radiusPx);
            if (topCornerDp > 0f) {
                float cr = dpF(ctx, topCornerDp);
                try {
                    blurObj.getClass().getMethod("setCornerRadius",
                            float.class, float.class, float.class, float.class)
                            .invoke(blurObj, cr, cr, 0f, 0f);
                } catch (Throwable ignored) {
                    blurObj.getClass().getMethod("setCornerRadius", float.class).invoke(blurObj, cr);
                }
            }
            if (!sLoggedScopedBlurStatus) {
                sLoggedScopedBlurStatus = true;
                android.util.Log.i("GboardGlassBlur", "Scoped BackgroundBlurDrawable active (r=" + radiusPx + ")");
            }
            return blurDrawable;
        } catch (Throwable t) {
            if (!sLoggedScopedBlurStatus) {
                sLoggedScopedBlurStatus = true;
                android.util.Log.w("GboardGlassBlur", "Scoped blur unavailable: " + t);
            }
            return null;
        }
    }

    private static void applyImsWindowBlur(Window imsWin, Context ctx, boolean enable) {
        if (imsWin == null || ctx == null) return;
        if (Build.VERSION.SDK_INT < 31) return;
        try {
            View decor = imsWin.getDecorView();
            if (enable) {
                if (!Boolean.TRUE.equals(sGlassBlurAppliedWindows.get(imsWin))) {
                    sGlassBlurAppliedWindows.put(imsWin, Boolean.TRUE);
                    if (decor != null && !sSavedOriginalWindowBackgrounds.containsKey(imsWin)) {
                        sSavedOriginalWindowBackgrounds.put(imsWin, decor.getBackground());
                    }
                    imsWin.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                }
                // Never leave full-screen FLAG_BLUR_BEHIND on the fillxfill InputMethod window
                imsWin.clearFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND);
                imsWin.setBackgroundBlurRadius(0);
                WindowManager.LayoutParams lp = imsWin.getAttributes();
                if (lp != null && lp.getBlurBehindRadius() != 0) {
                    lp.setBlurBehindRadius(0);
                    imsWin.setAttributes(lp);
                }
            } else if (Boolean.TRUE.equals(sGlassBlurAppliedWindows.remove(imsWin))) {
                if (decor != null && sSavedOriginalWindowBackgrounds.containsKey(imsWin)) {
                    imsWin.setBackgroundDrawable(sSavedOriginalWindowBackgrounds.remove(imsWin));
                }
                imsWin.clearFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND);
                imsWin.setBackgroundBlurRadius(0);
                WindowManager.LayoutParams lp = imsWin.getAttributes();
                if (lp != null) {
                    lp.setBlurBehindRadius(0);
                    imsWin.setAttributes(lp);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void styleNavigationBarFrame(View navFrame, GboardM3Helper.Palette palette, int targetColor) {
        if (navFrame == null) return;
        Context ctx = navFrame.getContext();
        boolean glassUi = isGlassmorphismEnabled(ctx);
        saveOriginalBackgroundOnce(navFrame);
        if (glassUi) {
            String navTag = "glass_nav_" + paletteTag(palette);
            if (!Boolean.TRUE.equals(sScopedBlurAttempted.get(navFrame)) && navFrame.isAttachedToWindow()) {
                sScopedBlurAttempted.put(navFrame, Boolean.TRUE);
                Drawable blurDrw = tryCreateScopedViewBlurDrawable(navFrame, ctx, 24, 0f);
                if (blurDrw != null) {
                    navFrame.setBackground(new GlassmorphismBlurredBackdropDrawable(
                            blurDrw,
                            new ColorDrawable(computeGlassmorphismSurfaceTint(palette, false)),
                            navTag + "_blur"));
                } else {
                    setBackgroundColorIfChanged(navFrame, computeGlassmorphismSurfaceTint(palette, true));
                }
            } else if (!(navFrame.getBackground() instanceof GlassmorphismBlurredBackdropDrawable)) {
                setBackgroundColorIfChanged(navFrame, computeGlassmorphismSurfaceTint(palette, true));
            }
        } else {
            setBackgroundColorIfChanged(navFrame, targetColor);
        }
        int ink = glassUi
                ? (palette.isNight ? 0xFFF4F8F2 : 0xFF1A2218)
                : (isLightColor(targetColor) ? 0xFF141828 : 0xFFF2F4FF);
        if (navFrame instanceof ViewGroup vg) {
            for (int i = 0; i < vg.getChildCount(); i++) {
                View c = vg.getChildAt(i);
                if (c instanceof ImageView iv && iv.getDrawable() != null) {
                    tintImageViewIfChanged(iv, ink);
                } else if (c instanceof ViewGroup innerVg) {
                    styleNavigationBarFrame(innerVg, palette, targetColor);
                }
            }
        }
    }

    private static void styleDecorSiblings(ViewGroup rootVg, View kbView, GboardM3Helper.Palette palette, int sampledTheme) {
        int targetColor = isGlassmorphismEnabled(kbView.getContext())
                ? computeGlassmorphismSurfaceTint(palette, false)
                : computeGlassBackdropColor(palette, sampledTheme);
        styleDecorSiblingsRecursive(rootVg, kbView, palette, sampledTheme, targetColor);
    }

    private static void styleDecorSiblingsRecursive(ViewGroup rootVg, View kbView, GboardM3Helper.Palette palette,
                                                    int sampledTheme, int targetColor) {
        Context ctx = kbView.getContext();
        boolean glassUi = isGlassmorphismEnabled(ctx);
        int maxThinHeight = dp(ctx, 28);
        for (int i = 0; i < rootVg.getChildCount(); i++) {
            View child = rootVg.getChildAt(i);
            if (child == null || child == kbView) continue;
            String cn = child.getClass().getName();
            int cid = child.getId();
            if (cn.endsWith("SoftKeyboardView") || cid == ID_ACCESS_POINTS_PANEL_V2 || cn.contains("AccessPointsPanel")) {
                continue;
            }
            if (cid == android.R.id.navigationBarBackground || cn.contains("NavigationBarFrame")) {
                styleNavigationBarFrame(child, palette, glassUi ? Color.TRANSPARENT : targetColor);
                continue;
            }
            if (cn.contains("CandidatesHolder") || cn.contains("ProactiveSuggestions") || cn.contains("SuggestionStrip")) {
                styleCandidatesStripTree(child, palette, sampledTheme);
                continue;
            }
            if (cid == ID_BOTTOM_BORDER_STRIP || cn.endsWith(".gw") || cn.equals("gw")
                    || (child.getVisibility() == View.VISIBLE && child.getHeight() > 0 && child.getHeight() <= maxThinHeight
                    && !(child instanceof ImageView) && !(child instanceof TextView))) {
                Drawable cBg = child.getBackground();
                if (cBg != null || cid == ID_BOTTOM_BORDER_STRIP || cn.endsWith(".gw") || cn.equals("gw")) {
                    saveOriginalBackgroundOnce(child);
                    setBackgroundColorIfChanged(child, glassUi ? Color.TRANSPARENT : targetColor);
                }
            } else {
                Drawable cBg = child.getBackground();
                if (cBg != null && !isLiquidGlassDrawable(cBg)
                        && (cn.contains("InputView") || cn.contains("Keyboard") || cn.contains("Shrinkable")
                        || cn.contains("ContentFrame") || cn.contains("Holder"))) {
                    saveOriginalBackgroundOnce(child);
                    setBackgroundColorIfChanged(child, glassUi ? Color.TRANSPARENT : targetColor);
                }
            }
            if (child instanceof ViewGroup innerVg) {
                styleDecorSiblingsRecursive(innerVg, kbView, palette, sampledTheme, targetColor);
            }
        }
    }

    private static void styleKeyboardSurface(View kbView, GboardM3Helper.Palette palette, int sampledTheme) {
        Context ctx = kbView.getContext();
        boolean glassUi = isGlassmorphismEnabled(ctx);
        saveOriginalBackgroundOnce(kbView);
        if (kbView instanceof ViewGroup vg) {
            ensureUnclipped(vg);
        }
        int targetColor = glassUi ? Color.TRANSPARENT : computeGlassBackdropColor(palette, sampledTheme);
        if (glassUi) {
            String baseTag = "glass_kb_bg_" + paletteTag(palette);
            if (!Boolean.TRUE.equals(sScopedBlurAttempted.get(kbView)) && kbView.isAttachedToWindow()) {
                sScopedBlurAttempted.put(kbView, Boolean.TRUE);
                Drawable blurDrw = tryCreateScopedViewBlurDrawable(kbView, ctx, 24, 24f);
                if (blurDrw != null) {
                    kbView.setBackground(new GlassmorphismBlurredBackdropDrawable(
                            blurDrw,
                            new GlassmorphismBackdropDrawable(ctx, palette, baseTag, false),
                            baseTag + "_blur"));
                } else {
                    kbView.setBackground(new GlassmorphismBackdropDrawable(ctx, palette, baseTag + "_plain", true));
                }
            } else if (!(kbView.getBackground() instanceof GlassmorphismBlurredBackdropDrawable)) {
                String plainTag = baseTag + "_plain";
                if (!(kbView.getBackground() instanceof GlassmorphismBackdropDrawable d) || !plainTag.equals(d.tag)) {
                    kbView.setBackground(new GlassmorphismBackdropDrawable(ctx, palette, plainTag, true));
                }
            }
        } else {
            sScopedBlurAttempted.remove(kbView);
            setBackgroundColorIfChanged(kbView, targetColor);
        }

        // Harmonize IME Window navigationBarColor & blur / NavigationBarFrame
        Window imsWin = findImsWindow(ctx);
        if (imsWin != null) {
            applyImsWindowBlur(imsWin, ctx, glassUi);
            int curNav = imsWin.getNavigationBarColor();
            Integer lastApplied = sLastAppliedNavBarColors.get(imsWin);
            if (!sSavedOriginalNavBarColors.containsKey(imsWin)) {
                sSavedOriginalNavBarColors.put(imsWin, curNav);
            } else if (lastApplied != null && curNav != lastApplied.intValue() && Color.alpha(curNav) >= 120) {
                sSavedOriginalNavBarColors.put(imsWin, curNav);
            }
            sLastAppliedNavBarColors.put(imsWin, targetColor);
            if (curNav != targetColor) {
                imsWin.setNavigationBarColor(targetColor);
            }
        }

        View prevChild = kbView;
        ViewParent p = kbView.getParent();
        int depth = 0;
        while (p instanceof View pv && depth < 10) {
            String pcn = pv.getClass().getName();
            if ("com.android.internal.policy.DecorView".equals(pcn) || pcn.endsWith("DecorView")) {
                if (glassUi && pv.getBackground() != null) {
                    saveOriginalBackgroundOnce(pv);
                    setBackgroundColorIfChanged(pv, Color.TRANSPARENT);
                }
                break;
            }
            Drawable origBg = pv.getBackground();
            if (origBg != null || sSavedOriginalBackgrounds.containsKey(pv)) {
                saveOriginalBackgroundOnce(pv);
                setBackgroundColorIfChanged(pv, targetColor);
            }
            if (pv instanceof ViewGroup pvg) {
                for (int i = 0; i < pvg.getChildCount(); i++) {
                    View sib = pvg.getChildAt(i);
                    if (sib == null || sib == kbView || sib == prevChild) continue;
                    String scn = sib.getClass().getName();
                    if (scn.contains("NavigationBarFrame") || sib.getId() == android.R.id.navigationBarBackground) {
                        styleNavigationBarFrame(sib, palette, targetColor);
                    } else if (sib.getId() == ID_BOTTOM_BORDER_STRIP
                            || (sib.getVisibility() == View.VISIBLE && sib.getHeight() > 0 && sib.getHeight() <= dp(ctx, 96)
                            && !(sib instanceof ViewGroup && scn.contains("KeyboardViewHolder")))) {
                        Drawable sibBg = sib.getBackground();
                        if (sibBg != null || sSavedOriginalBackgrounds.containsKey(sib) || sib.getId() == ID_BOTTOM_BORDER_STRIP) {
                            saveOriginalBackgroundOnce(sib);
                            setBackgroundColorIfChanged(sib, targetColor);
                        }
                    }
                }
            }
            prevChild = pv;
            p = pv.getParent();
            depth++;
        }
    }

    private static void styleKeyboardTree(View view, GboardM3Helper.Palette palette) {
        styleKeyboardTree(view, palette, 0);
    }

    private static void styleKeyboardTree(View view, GboardM3Helper.Palette palette, int sampledTheme) {
        if (view == null) return;
        int vid = view.getId();
        String cls = view.getClass().getName();

        if (vid == ID_ACCESS_POINTS_BAR || cls.endsWith("AccessPointsBar")) {
            if (view instanceof ViewGroup) {
                styleAccessPointsBar((ViewGroup) view, palette);
            }
            return;
        }

        if (vid == ID_ACCESS_POINTS_PANEL_V2 || cls.contains("AccessPointsPanel")) {
            styleAccessPointsPanel(view);
            return;
        }

        if (vid == ID_EMOJI_HEADER_WRAPPER) {
            saveOriginalBackgroundOnce(view);
            setBackgroundColorIfChanged(view, isGlassmorphismEnabled(view.getContext())
                    ? Color.TRANSPARENT : computeGlassBackdropColor(palette, sampledTheme));
        }

        if ((vid == ID_EMOJI_HEADER_LEFT_BTN || vid == ID_EMOJI_NAV_ALT_LEFT) && view.getVisibility() == View.VISIBLE) {
            styleEmojiHeaderOrbWrapper(view, palette);
        }

        if (vid == ID_EMOJI_HEADER_START_RV && view instanceof ViewGroup startRv) {
            ensureUnclipped(startRv);
            for (int i = 0; i < startRv.getChildCount(); i++) {
                View child = startRv.getChildAt(i);
                if (child.getVisibility() != View.VISIBLE) continue;
                if (containsEmojiSearchBar(child)) {
                    if (child instanceof ViewGroup childVg) {
                        styleEmojiSearchBar(childVg, palette);
                    }
                } else {
                    styleEmojiHeaderOrbWrapper(child, palette);
                }
            }
        }

        if (cls.endsWith("EmojiPickerHeaderIconContainer") || vid == ID_EMOJI_HEADER_ICON_CONTAINER) {
            styleEmojiHeaderIconInternal(view, false);
            return;
        }

        if (vid == ID_EMOJI_NAV_DIVIDER) {
            if (view.getVisibility() != View.GONE) {
                view.setVisibility(View.GONE);
            }
            return;
        }

        if (vid == ID_EMOJI_NAV_BAR || vid == ID_EMOJI_NAV_BAR_SCROLL
                || cls.endsWith("ScrollableNavigationView") || cls.endsWith("FixedHeightNavigationRow")) {
            if (view instanceof ViewGroup navVg) {
                hookAndStyleNavBar(navVg, palette);
            }
            return;
        }

        if (view instanceof ViewGroup vg && isEmojiSearchBarContainer(vg)) {
            styleEmojiSearchBar(vg, palette);
        }

        if (view instanceof ImageView && isBackArrowInEmojiHeader((ImageView) view)) {
            styleEmojiHeaderBackOrb((ImageView) view, palette);
        }

        if (isInsideCandidatesStrip(view) || cls.contains("CandidatesHolder") || cls.contains("ProactiveSuggestions") || cls.contains("SuggestionStrip")) {
            styleCandidatesStripTree(view, palette, sampledTheme);
            return;
        }

        if (cls.endsWith("SoftKeyView") || cls.contains("AccessPointsBarItemSoftKeyView")) {
            styleSoftKeyViewInternal(view, palette, sampledTheme);
            return;
        }

        if (view instanceof ViewGroup vg) {
            int count = vg.getChildCount();
            for (int i = 0; i < count; i++) {
                styleKeyboardTree(vg.getChildAt(i), palette, sampledTheme);
            }
        }
    }

    private static void styleCandidatesStripTree(View view, GboardM3Helper.Palette palette, int sampledTheme) {
        if (view == null) return;
        boolean glassUi = isGlassmorphismEnabled(view.getContext());
        String cn = view.getClass().getName();
        int stripBg = glassUi ? Color.TRANSPARENT : computeGlassBackdropColor(palette, sampledTheme);
        if (cn.contains("CandidatesHolder") || cn.contains("ProactiveSuggestions") || cn.contains("SuggestionStrip")) {
            if (view.getBackground() != null) {
                saveOriginalBackgroundOnce(view);
                setBackgroundColorIfChanged(view, stripBg);
            }
        }
        int primaryInk = glassUi
                ? (palette.isNight ? 0xFFF4F8F2 : 0xFF1A2218)
                : (isLightColor(stripBg) ? 0xFF141828 : 0xFFF2F4FF);
        if (view instanceof TextView tv) {
            setTextColorIfChanged(tv, primaryInk);
        } else if (view instanceof ImageView iv && iv.getDrawable() != null) {
            tintImageViewIfChanged(iv, primaryInk);
        }
        if (view instanceof ViewGroup vg) {
            for (int i = 0; i < vg.getChildCount(); i++) {
                styleCandidatesStripTree(vg.getChildAt(i), palette, sampledTheme);
            }
        }
    }

    private static boolean containsEmojiSearchBar(View root) {
        if (root == null) return false;
        if (root.getClass().getName().endsWith("ExpressionSearchBar")
                || (root instanceof ViewGroup vg && isEmojiSearchBarContainer(vg))) {
            return true;
        }
        if (root instanceof ViewGroup vg) {
            for (int i = 0; i < vg.getChildCount(); i++) {
                if (containsEmojiSearchBar(vg.getChildAt(i))) return true;
            }
        }
        return false;
    }

    private static void styleEmojiHeaderOrbWrapper(View btn, GboardM3Helper.Palette palette) {
        if (btn == null) return;
        Context ctx = btn.getContext();
        if (btn instanceof ImageView iv) {
            styleEmojiHeaderBackOrb(iv, palette);
            return;
        }
        saveOriginalBackgroundOnce(btn);
        if (btn instanceof ViewGroup vg) {
            for (int i = 0; i < vg.getChildCount(); i++) {
                View c = vg.getChildAt(i);
                if (c instanceof ImageView) {
                    saveOriginalBackgroundOnce(c);
                    if (c.getBackgroundTintList() != null) {
                        c.setBackgroundTintList(null);
                    }
                    if (c.getBackground() != null) {
                        c.setBackground(null);
                    }
                }
            }
        }
        boolean nothingUi = isNothingUiEnabled(ctx);
        boolean glassUi = isGlassmorphismEnabled(ctx);
        String tag = "emoji_hdr_orb_" + nothingUi + "_" + glassUi + "_" + paletteTag(palette);
        if (nothingUi) {
            if (!(btn.getBackground() instanceof NothingToolbarKeyDrawable d) || !tag.equals(d.tag)) {
                if (btn.getBackgroundTintList() != null) {
                    btn.setBackgroundTintList(null);
                }
                btn.setBackground(new NothingToolbarKeyDrawable(ctx, false, false, tag));
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && btn.getForeground() != null) {
                    btn.setForeground(null);
                }
            }
            tintKeyChildrenNothing(btn, false);
            return;
        }
        if (glassUi) {
            if (!(btn.getBackground() instanceof GlassmorphismCapsuleDrawable d) || !tag.equals(d.tag)) {
                if (btn.getBackgroundTintList() != null) {
                    btn.setBackgroundTintList(null);
                }
                btn.setBackground(new GlassmorphismCapsuleDrawable(ctx, palette, false, false, tag));
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && btn.getForeground() != null) {
                    btn.setForeground(null);
                }
            }
            tintKeyChildrenGlassmorphism(btn, palette);
            return;
        }
        if (!(btn.getBackground() instanceof LiquidGlassOrbRoleDrawable d) || !tag.equals(d.tag)) {
            if (btn.getBackgroundTintList() != null) {
                btn.setBackgroundTintList(null);
            }
            btn.setBackground(new LiquidGlassOrbRoleDrawable(ctx, palette, OrbRole.PEARL, tag));
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && btn.getForeground() != null) {
                btn.setForeground(null);
            }
        }
        tintKeyChildren(btn, palette, false);
    }

    private static boolean isInsideCandidatesStrip(View v) {
        ViewParent p = v != null ? v.getParent() : null;
        int depth = 0;
        while (p instanceof View pv && depth < 6) {
            String cn = pv.getClass().getName();
            if (cn.contains("CandidatesHolder")
                    || cn.contains("ProactiveSuggestions")
                    || cn.contains("SuggestionStrip")) {
                return true;
            }
            p = pv.getParent();
            depth++;
        }
        return false;
    }

    private static boolean isEmojiSearchBarContainer(ViewGroup vg) {
        int c = vg.getChildCount();
        for (int i = 0; i < c; i++) {
            Object t = vg.getChildAt(i).getTag();
            if (t != null) {
                String ts = t.toString();
                if (ts.contains("expression-search-entry-icon")
                        || ts.contains("expression-search-entry-hint")) {
                    return true;
                }
            }
        }
        return false;
    }

    private static void styleEmojiSearchBar(ViewGroup bar, GboardM3Helper.Palette palette) {
        Context ctx = bar.getContext();
        saveOriginalBackgroundOnce(bar);
        boolean nothingUi = isNothingUiEnabled(ctx);
        boolean glassUi = isGlassmorphismEnabled(ctx);
        String tag = "emoji_search_" + nothingUi + "_" + glassUi + "_" + paletteTag(palette);
        if (nothingUi) {
            if (!(bar.getBackground() instanceof NothingCapsuleDrawable d) || !tag.equals(d.tag)) {
                bar.setBackground(new NothingCapsuleDrawable(ctx, true, false, tag));
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    bar.setForeground(null);
                }
            }
        } else if (glassUi) {
            if (!(bar.getBackground() instanceof GlassmorphismCapsuleDrawable d) || !tag.equals(d.tag)) {
                bar.setBackground(new GlassmorphismCapsuleDrawable(ctx, palette, true, false, tag));
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    bar.setForeground(null);
                }
            }
        } else if (!(bar.getBackground() instanceof LiquidGlassCapsuleDrawable d) || !tag.equals(d.tag)) {
            bar.setBackground(new LiquidGlassCapsuleDrawable(ctx, palette, false, false, tag));
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                bar.setForeground(null);
            }
        }
        int ink = nothingUi ? 0xFFFFFFFF
                : (glassUi ? (palette.isNight ? 0xFFF4F8F2 : 0xFF1A2218)
                           : (palette.isNight ? 0xFFF2F4FF : 0xFF1E2438));
        int hintInk = nothingUi ? 0xFF9A9AA0
                : (glassUi ? (palette.isNight ? 0xFFD0DBD0 : 0xFF4F5C4C)
                           : (palette.isNight ? 0xFFAAB2CC : 0xFF565E78));
        for (int i = 0; i < bar.getChildCount(); i++) {
            View c = bar.getChildAt(i);
            if (c instanceof ImageView iv) {
                tintImageViewIfChanged(iv, ink);
            } else if (c instanceof TextView tv) {
                setTextColorIfChanged(tv, ink);
                if (nothingUi) {
                    setNothingDotTypefaceIfChanged(tv);
                }
                if (tv.getHintTextColors() == null || tv.getHintTextColors().getDefaultColor() != hintInk) {
                    tv.setHintTextColor(hintInk);
                }
            }
        }
        ViewParent p = bar.getParent();
        if (p instanceof ViewGroup parentVg) {
            ensureUnclipped(parentVg);
            for (int i = 0; i < parentVg.getChildCount(); i++) {
                View sib = parentVg.getChildAt(i);
                if (sib != bar && sib instanceof ImageView iv && sib.getLeft() < bar.getLeft()) {
                    styleEmojiHeaderBackOrb(iv, palette);
                }
            }
        }
    }

    private static boolean isBackArrowInEmojiHeader(ImageView iv) {
        CharSequence cd = iv.getContentDescription();
        if (cd == null) return false;
        String s = cd.toString().toLowerCase(Locale.US);
        if (!s.contains("back") && !s.contains("close") && !s.contains("navigate up")) {
            return false;
        }
        ViewParent p = iv.getParent();
        while (p instanceof View) {
            if (p.getClass().getName().endsWith("SoftKeyboardView")) {
                return true;
            }
            p = p.getParent();
        }
        return false;
    }

    private static void styleEmojiHeaderBackOrb(ImageView btn, GboardM3Helper.Palette palette) {
        Context ctx = btn.getContext();
        saveOriginalBackgroundOnce(btn);
        boolean nothingUi = isNothingUiEnabled(ctx);
        boolean glassUi = isGlassmorphismEnabled(ctx);
        String tag = "emoji_back_orb_" + nothingUi + "_" + glassUi + "_" + paletteTag(palette);
        boolean needsBg = nothingUi
                ? (!(btn.getBackground() instanceof NothingToolbarKeyDrawable nd) || !tag.equals(nd.tag))
                : (glassUi
                        ? (!(btn.getBackground() instanceof GlassmorphismCapsuleDrawable gd) || !tag.equals(gd.tag))
                        : (!(btn.getBackground() instanceof LiquidGlassOrbRoleDrawable d) || !tag.equals(d.tag)));
        if (needsBg) {
            btn.setBackground(nothingUi
                    ? new NothingToolbarKeyDrawable(ctx, false, false, tag)
                    : (glassUi
                            ? new GlassmorphismCapsuleDrawable(ctx, palette, false, false, tag)
                            : new LiquidGlassOrbRoleDrawable(ctx, palette, OrbRole.PEARL, tag)));
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && btn.getForeground() != null) {
                btn.setForeground(null);
            }
            int size = dp(ctx, 40);
            ViewGroup.LayoutParams lp = btn.getLayoutParams();
            if (lp != null && (lp.width > 0 || lp.height > 0) && (lp.width != size || lp.height != size)) {
                lp.width = size;
                lp.height = size;
                btn.setLayoutParams(lp);
            }
            int pad = dp(ctx, 9);
            if (btn.getPaddingLeft() != pad || btn.getPaddingTop() != pad) {
                btn.setPadding(pad, pad, pad, pad);
            }
            if (btn.getScaleType() != ImageView.ScaleType.FIT_CENTER) {
                btn.setScaleType(ImageView.ScaleType.FIT_CENTER);
            }
        }
        int ink = nothingUi ? 0xFFFFFFFF
                : (glassUi ? (palette.isNight ? 0xFFF4F8F2 : 0xFF1A2218)
                           : (palette.isNight ? 0xFFF2F4FF : 0xFF1A2036));
        tintImageViewIfChanged(btn, ink);
    }

    // =========================================================================
    // 2. SoftKeyView Keycaps (QWERTY + Spacebar + Functional Keys)
    // =========================================================================

    public static void styleSoftKeyView(View view) {
        if (view == null) return;
        try {
            Context ctx = view.getContext();
            if (ctx == null) return;
            if (!isAnyCustomKeyboardUiEnabled(ctx)) {
                if (sHasStyledAnyCustomUi) {
                    restoreClassicTree(view);
                }
                return;
            }
            sHasStyledAnyCustomUi = true;
            GboardM3Helper.Palette palette = GboardM3Helper.Palette.forContext(ctx);
            styleSoftKeyViewInternal(view, palette);
        } catch (Throwable ignored) {
        }
    }

    private static void clearCompetingBackgrounds(View root, View keepStyledView) {
        if (root == null) return;
        if (root != keepStyledView) {
            int id = root.getId();
            if (id != ID_SOFT_KEY_ICON && id != ID_SOFT_KEY_CHEVRON && id != ID_SOFT_KEY_POWER_IND) {
                Object t = root.getTag();
                String ts = t != null ? t.toString() : "";
                boolean isBgTag = ts.contains(".keytop")
                        || ts.contains(".background-icon")
                        || ts.contains(".item-ripple")
                        || ts.contains(".access-point-item-background")
                        || ts.contains(".oval-navigation-highlight");
                if (isBgTag || root instanceof ViewGroup || root.getBackground() != null) {
                    if (root.getBackground() != null) {
                        saveOriginalBackgroundOnce(root);
                        root.setBackground(null);
                    }
                    root.setBackgroundTintList(null);
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && root.getForeground() != null) {
                        root.setForeground(null);
                    }
                }
                if (id == ID_SOFT_KEY_MIC_BG || ts.startsWith(".background-icon")) {
                    if (root.getBackground() != null) {
                        saveOriginalBackgroundOnce(root);
                        root.setBackground(null);
                    }
                    if (!(root instanceof ViewGroup) && root instanceof ImageView iv) {
                        if (iv.getDrawable() != null && !sSavedOriginalImageDrawables.containsKey(iv)) {
                            sSavedOriginalImageDrawables.put(iv, iv.getDrawable());
                        }
                        iv.setImageDrawable(null);
                    }
                }
            }
        }
        if (root instanceof ViewGroup vg) {
            ensureUnclipped(vg);
            for (int i = 0; i < vg.getChildCount(); i++) {
                clearCompetingBackgrounds(vg.getChildAt(i), keepStyledView);
            }
        }
    }

    private static void styleSoftKeyViewInternal(View keyView, GboardM3Helper.Palette palette) {
        int sampled = 0;
        ViewParent p = keyView != null ? keyView.getParent() : null;
        int depth = 0;
        while (p instanceof View pv && depth < 6) {
            Integer cached = sSampledGboardThemeColors.get(pv);
            if (cached != null && cached.intValue() != 0) {
                sampled = cached.intValue();
                break;
            }
            p = pv.getParent();
            depth++;
        }
        if (sampled == 0 && keyView != null) {
            sampled = sampleUnderlyingThemeColor(keyView, palette);
        }
        styleSoftKeyViewInternal(keyView, palette, sampled);
    }

    private static void styleSoftKeyViewInternal(View keyView, GboardM3Helper.Palette palette, int sampledTheme) {
        if (keyView == null || keyView.getVisibility() == View.GONE) return;
        Context ctx = keyView.getContext();

        ViewParent p = keyView.getParent();
        boolean inAccessBar = false;
        boolean inAccessPanel = false;
        boolean inAccessEditTray = false;
        boolean inEmojiNavBar = false;
        boolean isPanelEditButton = keyView.getId() == ID_ACCESS_POINTS_EDIT_BTN;

        int depth = 0;
        while (p instanceof View pv && depth < 10) {
            int pid = pv.getId();
            String pcn = pv.getClass().getName();
            if (pid == ID_ACCESS_POINTS_EDIT_BTN || pid == ID_ACCESS_POINTS_EDIT_HOLDER) {
                isPanelEditButton = true;
            } else if (pid == ID_ACCESS_POINTS_BAR || pcn.endsWith("AccessPointsBar")) {
                inAccessBar = true;
            } else if (pid == ID_ACCESS_POINTS_EDIT_PAGE || pcn.endsWith("AccessPointsPanelEditPage")) {
                inAccessEditTray = true;
                inAccessPanel = true;
            } else if (pid == ID_ACCESS_POINTS_PANEL_V2 || pcn.endsWith("AccessPointsPanelViewPage")
                    || pcn.endsWith("AccessPointsPanel") || pcn.endsWith("AccessPointsPanelV2")) {
                inAccessPanel = true;
            } else if (pid == ID_EMOJI_NAV_BAR || pid == ID_EMOJI_NAV_BAR_SCROLL
                    || pcn.endsWith("ScrollableNavigationView") || pcn.endsWith("FixedHeightNavigationRow")) {
                inEmojiNavBar = true;
            }
            p = pv.getParent();
            depth++;
        }

        if (isPanelEditButton) {
            stylePanelEditPillButton(keyView, palette);
            return;
        }

        if (inAccessPanel) {
            styleAccessPointTilePill(keyView, inAccessEditTray, palette);
            return;
        }

        if (inAccessBar) {
            if (keyView.getParent() instanceof ViewGroup barVg) {
                styleAccessPointsBar(barVg, palette);
            }
            return;
        }

        if (inEmojiNavBar) {
            styleEmojiBottomPillItem(keyView, palette);
            ViewParent np = keyView.getParent();
            int nDepth = 0;
            while (np instanceof View nv && nDepth < 5) {
                int nid = nv.getId();
                String ncn = nv.getClass().getName();
                if (nid == ID_EMOJI_NAV_BAR || nid == ID_EMOJI_NAV_BAR_SCROLL
                        || ncn.endsWith("FixedHeightNavigationRow")
                        || ncn.endsWith("ScrollableNavigationView")) {
                    if (nv instanceof ViewGroup navVg) {
                        hookAndStyleNavBar(navVg, palette);
                    }
                }
                np = nv.getParent();
                nDepth++;
            }
            return;
        }

        if (isInsideCandidatesStrip(keyView)) {
            return;
        }

        int vid = keyView.getId();
        boolean isHeaderLeftSlot = (vid == ID_KEY_HEADER_AP_MENU || vid == ID_KEY_HEADER_POWER
                || keyView.findViewById(ID_SOFT_KEY_POWER_IND) != null);
        boolean isHeaderSlot = isHeaderLeftSlot
                || vid == ID_KEY_HEADER_VOICE || vid == ID_KEY_HEADER_EXTRA_END || vid == ID_KEY_HEADER_EXTRA_START;
        if (isHeaderSlot || isTopHeaderStripKey(keyView)) {
            OrbRole role;
            if (vid == ID_KEY_HEADER_VOICE || isVoiceMicKey(keyView)) {
                role = OrbRole.BLUE_GLOW;
            } else if (isHeaderLeftSlot || isLeftHeaderKey(keyView)) {
                if (isAccessPanelCustomizeMode(keyView)) {
                    role = OrbRole.SMOKED_DARK;
                } else if (isAccessPanelOpenNormalMode(keyView)) {
                    role = OrbRole.PEARL;
                } else {
                    role = OrbRole.SMOKED_LIGHT;
                }
            } else {
                role = OrbRole.PEARL;
            }
            applyOrbKeyStyle(keyView, role, palette);
            return;
        }

        // Standard QWERTY / Number / Functional / Spacebar Keycap
        boolean isFunctional = isFunctionalOrSpaceKey(keyView);
        boolean isSpace = isSpacebarKey(keyView);
        boolean isAction = isImeActionKey(keyView);

        View targetHost = keyView.findViewById(ID_SOFT_KEY_HOST);
        if (targetHost == null) {
            targetHost = keyView;
        }

        if (isNothingUiEnabled(ctx)) {
            String keyTag = "nothing_key_" + isAction + "_" + isFunctional + "_" + isSpace;
            saveOriginalBackgroundOnce(targetHost);
            clearCompetingBackgrounds(keyView, targetHost);
            if (!(targetHost.getBackground() instanceof NothingKeycapDrawable existing)
                    || !keyTag.equals(existing.tag)) {
                Drawable bg = new NothingKeycapDrawable(ctx, isAction, isFunctional, isSpace, keyTag);
                targetHost.setBackground(bg);
                if (targetHost != keyView) {
                    targetHost.setDuplicateParentStateEnabled(true);
                }
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                if (targetHost.getForeground() != null) targetHost.setForeground(null);
                if (keyView.getForeground() != null) keyView.setForeground(null);
            }
            tintKeyChildrenNothing(keyView, true);
            return;
        }

        if (isGlassmorphismEnabled(ctx)) {
            boolean isGlobe = isGlobeOrLanguageKey(keyView);
            boolean isAccentMod = isAction || isPeriodOrCommaKey(keyView)
                    || (isFunctional && !isSpace && !isGlobe);
            String keyTag = "glass_key_v2_" + isAccentMod + "_" + isAction + "_" + isSpace + "_" + paletteTag(palette);
            saveOriginalBackgroundOnce(targetHost);
            clearCompetingBackgrounds(keyView, targetHost);
            if (!(targetHost.getBackground() instanceof GlassmorphismKeycapDrawable existing)
                    || !keyTag.equals(existing.tag)) {
                Drawable bg = new GlassmorphismKeycapDrawable(
                        ctx, palette, isAccentMod, isAction, isSpace, keyTag);
                targetHost.setBackground(bg);
                if (targetHost != keyView) {
                    targetHost.setDuplicateParentStateEnabled(true);
                }
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                if (targetHost.getForeground() != null) targetHost.setForeground(null);
                if (keyView.getForeground() != null) keyView.setForeground(null);
            }
            tintKeyChildrenGlassmorphism(keyView, palette);
            return;
        }

        String keyTag = "keycap_" + isFunctional + "_" + isSpace + "_" + sampledTheme + "_" + paletteTag(palette);
        saveOriginalBackgroundOnce(targetHost);
        clearCompetingBackgrounds(keyView, targetHost);
        if (!(targetHost.getBackground() instanceof LiquidGlassKeycapDrawable existing)
                || !keyTag.equals(existing.tag)) {
            Drawable bg = new LiquidGlassKeycapDrawable(ctx, palette, isFunctional, isSpace, sampledTheme, keyTag);
            targetHost.setBackground(bg);
            if (targetHost != keyView) {
                targetHost.setDuplicateParentStateEnabled(true);
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (targetHost.getForeground() != null) targetHost.setForeground(null);
            if (keyView.getForeground() != null) keyView.setForeground(null);
        }

        tintKeyChildren(keyView, palette, false);
    }

    private static boolean hasMicTagDescendant(View root) {
        if (root == null) return false;
        if (root.getId() == ID_SOFT_KEY_MIC_BG) return true;
        Object t = root.getTag();
        if (t != null && t.toString().contains(".for-mic")) return true;
        if (root instanceof ViewGroup vg) {
            for (int i = 0; i < vg.getChildCount(); i++) {
                if (hasMicTagDescendant(vg.getChildAt(i))) return true;
            }
        }
        return false;
    }

    private static boolean isTopHeaderStripKey(View keyView) {
        if (keyView.getClass().getName().contains("AccessPointsBarItemSoftKeyView")) {
            return true;
        }
        if (hasMicTagDescendant(keyView)) {
            return true;
        }
        ViewParent p = keyView.getParent();
        if (p instanceof ViewGroup pv) {
            for (int i = 0; i < pv.getChildCount(); i++) {
                View sib = pv.getChildAt(i);
                if (sib.getId() == ID_ACCESS_POINTS_BAR || sib.getClass().getName().endsWith("AccessPointsBar")) {
                    return true;
                }
            }
            ViewParent gp = pv.getParent();
            if (gp instanceof ViewGroup gpv) {
                for (int i = 0; i < gpv.getChildCount(); i++) {
                    View sib = gpv.getChildAt(i);
                    if (sib.getId() == ID_ACCESS_POINTS_BAR || sib.getClass().getName().endsWith("AccessPointsBar")) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static boolean isVoiceMicKey(View keyView) {
        if (hasMicTagDescendant(keyView)) {
            return true;
        }
        CharSequence cd = keyView.getContentDescription();
        if (cd != null) {
            String s = cd.toString().toLowerCase(Locale.US);
            if (s.contains("voice") || s.contains("mic") || s.contains("dictat")) {
                return true;
            }
        }
        // Only treat far-right parent header sibling (outside AccessPointsBar) as Voice Mic fallback
        ViewParent p = keyView.getParent();
        if (p instanceof ViewGroup vg && !(vg.getId() == ID_ACCESS_POINTS_BAR)
                && !vg.getClass().getName().endsWith("AccessPointsBar")
                && keyView.getWidth() > 0 && vg.getWidth() > 0) {
            return keyView.getRight() >= vg.getWidth() - dp(keyView.getContext(), 72)
                    && keyView.getHeight() > 0 && keyView.getHeight() <= dp(keyView.getContext(), 72);
        }
        return false;
    }

    private static boolean isLeftHeaderKey(View keyView) {
        if (keyView.findViewById(ID_SOFT_KEY_POWER_IND) != null) {
            return true;
        }
        CharSequence cd = keyView.getContentDescription();
        if (cd != null) {
            String s = cd.toString().toLowerCase(Locale.US);
            if (s.contains("feature") || s.contains("open menu") || s.contains("more")
                    || s.contains("close") || s.contains("done") || s.contains("finish")) {
                return true;
            }
        }
        return keyView.getLeft() <= dp(keyView.getContext(), 64);
    }

    private static boolean isSpacebarKey(View keyView) {
        int w = keyView.getWidth();
        int h = keyView.getHeight();
        if (w > 0 && h > 0 && w >= h * 2.15f) {
            return true;
        }
        CharSequence cd = keyView.getContentDescription();
        if (cd != null) {
            String s = cd.toString().toLowerCase(Locale.US);
            if (s.equals("space") || s.contains("spacebar") || s.contains("english")) {
                return true;
            }
        }
        return false;
    }

    private static boolean isFunctionalOrSpaceKey(View keyView) {
        if (isSpacebarKey(keyView)) return true;
        View icon = keyView.findViewById(ID_SOFT_KEY_ICON);
        if (icon != null && icon.getVisibility() == View.VISIBLE) {
            return true;
        }
        View label = keyView.findViewById(ID_SOFT_KEY_LABEL);
        if (label instanceof TextView tv && tv.getText() != null) {
            String txt = tv.getText().toString().trim();
            if ("?123".equals(txt) || "ABC".equals(txt) || "=\\<".equals(txt)
                    || ",".equals(txt) || ".".equals(txt) || "DONE".equalsIgnoreCase(txt)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isImeActionKey(View keyView) {
        if (keyView == null) return false;
        int vid = keyView.getId();
        if (vid == ID_KEY_POS_IME_ACTION) {
            return true;
        }
        if (keyView.getParent() instanceof View pv && pv.getId() == ID_KEY_POS_IME_ACTION) {
            return true;
        }
        CharSequence cd = keyView.getContentDescription();
        if (cd != null) {
            String s = cd.toString().toLowerCase(Locale.US);
            if (!s.contains("delete") && !s.contains("backspace") && !s.contains("shift")
                    && !s.contains("space") && !s.contains("emoji") && !s.contains("language")
                    && !s.contains("voice") && !s.contains("symbol") && !s.contains("comma")
                    && !s.contains("period") && !s.contains("123")) {
                if (s.equals("enter") || s.equals("search") || s.equals("send")
                        || s.equals("done") || s.equals("go") || s.equals("next")
                        || s.equals("return") || s.equals("newline") || s.equals("new line")
                        || s.contains("search key") || s.contains("enter key")
                        || s.contains("send key") || s.contains("done key")) {
                    return true;
                }
            }
        }
        return false;
    }

    private static void tintKeyChildrenNothing(View root, boolean applyDotFont) {
        tintRecursiveNothing(root, 0xFFFFFFFF, 0xFFC2C2CA, applyDotFont);
    }

    private static void tintRecursiveNothing(View v, int primaryInk, int secondaryInk, boolean applyDotFont) {
        if (v == null) return;
        int vid = v.getId();
        if (v instanceof ImageView iv && iv.getDrawable() != null) {
            tintImageViewIfChanged(iv, vid == ID_SOFT_KEY_CHEVRON ? secondaryInk : primaryInk);
            return;
        }
        if (v instanceof TextView tv) {
            boolean isHint = vid != ID_SOFT_KEY_LABEL && tv.getTextSize() < dpF(tv.getContext(), 13f);
            setTextColorIfChanged(tv, isHint ? secondaryInk : primaryInk);
            if (applyDotFont) {
                setNothingDotTypefaceIfChanged(tv);
            }
            return;
        }
        if (v instanceof ViewGroup vg) {
            for (int i = 0; i < vg.getChildCount(); i++) {
                tintRecursiveNothing(vg.getChildAt(i), primaryInk, secondaryInk, applyDotFont);
            }
        }
    }

    private static boolean isPeriodOrCommaKey(View keyView) {
        if (keyView == null) return false;
        View label = keyView.findViewById(ID_SOFT_KEY_LABEL);
        if (label instanceof TextView tv && tv.getText() != null) {
            String txt = tv.getText().toString().trim();
            if (".".equals(txt) || ",".equals(txt)) {
                return true;
            }
        }
        CharSequence cd = keyView.getContentDescription();
        if (cd != null) {
            String s = cd.toString().toLowerCase(Locale.US);
            if (s.contains("period") || s.contains("comma") || ".".equals(s.trim()) || ",".equals(s.trim())
                    || (s.contains("emoji") && !s.contains("search"))) {
                return true;
            }
        }
        return false;
    }

    private static boolean isGlobeOrLanguageKey(View keyView) {
        if (keyView == null) return false;
        CharSequence cd = keyView.getContentDescription();
        if (cd != null) {
            String s = cd.toString().toLowerCase(Locale.US);
            if (!s.contains("emoji") && !s.contains("symbol")
                    && (s.contains("language") || s.contains("globe")
                    || s.contains("switch") || s.contains("next language"))) {
                return true;
            }
        }
        return false;
    }

    private static void tintKeyChildrenGlassmorphism(View root, GboardM3Helper.Palette palette) {
        int ink = palette.isNight ? 0xFFEFF5EA : 0xFF1A2218;
        int hintInk = palette.isNight ? 0xD0D8E2D4 : 0xFF4F5C4C;
        tintRecursive(root, ink, hintInk);
    }

    private static void tintKeyChildren(View root, GboardM3Helper.Palette palette, boolean forceWhiteIcon) {
        int ink = forceWhiteIcon ? 0xFFFFFFFF : (palette.isNight ? 0xFFF2F4FF : 0xFF141828);
        int hintInk = palette.isNight ? 0xFFAAB2CE : 0xFF606880;
        tintRecursive(root, ink, hintInk);
    }

    private static void tintRecursive(View v, int primaryInk, int secondaryInk) {
        if (v == null) return;
        int vid = v.getId();
        if (v instanceof ImageView iv && iv.getDrawable() != null) {
            tintImageViewIfChanged(iv, vid == ID_SOFT_KEY_CHEVRON ? secondaryInk : primaryInk);
            return;
        }
        if (v instanceof TextView tv) {
            boolean isHint = vid != ID_SOFT_KEY_LABEL && tv.getTextSize() < dpF(tv.getContext(), 13f);
            setTextColorIfChanged(tv, isHint ? secondaryInk : primaryInk);
            return;
        }
        if (v instanceof ViewGroup vg) {
            for (int i = 0; i < vg.getChildCount(); i++) {
                tintRecursive(vg.getChildAt(i), primaryInk, secondaryInk);
            }
        }
    }

    // =========================================================================
    // 3. AccessPointsBar & AccessPointsPanelV2 (Keyboard.jpg, 1.jpg, 2.jpg)
    // =========================================================================

    private static boolean isAccessPanelCustomizeMode(View anyView) {
        View root = anyView.getRootView();
        if (root == null) return false;
        View editContainer = root.findViewById(ID_ACCESS_POINTS_EDIT_CONTAINER);
        if (editContainer != null && editContainer.getVisibility() == View.VISIBLE) {
            return true;
        }
        View editPage = root.findViewById(ID_ACCESS_POINTS_EDIT_PAGE);
        return editPage != null && editPage.isShown();
    }

    private static boolean isAccessPanelOpenNormalMode(View anyView) {
        View root = anyView.getRootView();
        if (root == null) return false;
        View panel = root.findViewById(ID_ACCESS_POINTS_PANEL_V2);
        if (panel != null && panel.isShown()) {
            return !isAccessPanelCustomizeMode(anyView);
        }
        return false;
    }

    public static void styleAccessPointsBar(ViewGroup bar, GboardM3Helper.Palette palette) {
        if (bar == null) return;
        Context ctx = bar.getContext();
        if (!isAnyCustomKeyboardUiEnabled(ctx)) {
            restoreClassicTree(bar);
            return;
        }
        if (palette == null) {
            palette = GboardM3Helper.Palette.forContext(ctx);
        }
        saveOriginalBackgroundOnce(bar);
        bar.setClipChildren(false);
        bar.setClipToPadding(false);

        boolean customizeMode = isAccessPanelCustomizeMode(bar);
        boolean normalPanelOpen = isAccessPanelOpenNormalMode(bar);

        List<View> orbButtons = new ArrayList<View>();
        for (int i = 0; i < bar.getChildCount(); i++) {
            View c = bar.getChildAt(i);
            if (c.getVisibility() == View.VISIBLE && !(c instanceof android.widget.Space)) {
                orbButtons.add(c);
            }
        }

        View root = bar.getRootView();
        List<View> headerOuterKeys = new ArrayList<View>();
        int[] outerIds = new int[]{
                ID_KEY_HEADER_AP_MENU, ID_KEY_HEADER_POWER,
                ID_KEY_HEADER_VOICE, ID_KEY_HEADER_EXTRA_END, ID_KEY_HEADER_EXTRA_START
        };
        if (root != null) {
            for (int oid : outerIds) {
                View found = root.findViewById(oid);
                if (found != null && found.getVisibility() == View.VISIBLE && !headerOuterKeys.contains(found)) {
                    headerOuterKeys.add(found);
                }
            }
        }
        ViewParent p = bar.getParent();
        if (p instanceof ViewGroup pv) {
            pv.setClipChildren(false);
            pv.setClipToPadding(false);
            for (int i = 0; i < pv.getChildCount(); i++) {
                View sib = pv.getChildAt(i);
                if (sib != bar && sib.getVisibility() == View.VISIBLE
                        && sib.getClass().getName().endsWith("SoftKeyView")
                        && !headerOuterKeys.contains(sib)) {
                    headerOuterKeys.add(sib);
                }
            }
        }

        if (customizeMode) {
            String trackTag = "bar_custom_track_" + paletteTag(palette);
            if (!(bar.getBackground() instanceof LiquidGlassBarOutlineTrackDrawable d) || !trackTag.equals(d.tag)) {
                bar.setBackground(new LiquidGlassBarOutlineTrackDrawable(ctx, palette, trackTag));
            }
        } else {
            if (bar.getBackground() != null) {
                bar.setBackground(null);
            }
        }

        Collections.sort(orbButtons, new Comparator<View>() {
            @Override
            public int compare(View a, View b) {
                return Integer.compare(a.getLeft(), b.getLeft());
            }
        });

        for (int i = 0; i < orbButtons.size(); i++) {
            View item = orbButtons.get(i);
            OrbRole role;
            if (isVoiceMicKey(item)) {
                role = OrbRole.BLUE_GLOW;
            } else if (headerOuterKeys.isEmpty() && i == 0 && !customizeMode) {
                role = normalPanelOpen ? OrbRole.PEARL : OrbRole.SMOKED_DARK;
            } else {
                role = OrbRole.PEARL;
            }
            applyOrbKeyStyle(item, role, palette);
        }

        for (View outer : headerOuterKeys) {
            int oid = outer.getId();
            OrbRole role;
            if (oid == ID_KEY_HEADER_VOICE || isVoiceMicKey(outer)) {
                role = OrbRole.BLUE_GLOW;
            } else if (oid == ID_KEY_HEADER_AP_MENU || oid == ID_KEY_HEADER_POWER || isLeftHeaderKey(outer)) {
                if (customizeMode) {
                    role = OrbRole.SMOKED_DARK;
                } else if (normalPanelOpen) {
                    role = OrbRole.PEARL;
                } else {
                    role = OrbRole.SMOKED_LIGHT;
                }
            } else {
                role = OrbRole.PEARL;
            }
            applyOrbKeyStyle(outer, role, palette);
        }
    }

    private enum OrbRole {
        PEARL,
        SMOKED_LIGHT,
        SMOKED_DARK,
        BLUE_GLOW
    }

    private static void applyOrbKeyStyle(View keyView, OrbRole role, GboardM3Helper.Palette palette) {
        Context ctx = keyView.getContext();
        View host = keyView.findViewById(ID_SOFT_KEY_HOST);
        View target = (host != null && host != keyView && host.getVisibility() == View.VISIBLE && host.getWidth() > 0)
                ? host : keyView;

        View powerInd = keyView.findViewById(ID_SOFT_KEY_POWER_IND);
        if (powerInd != null) {
            saveOriginalBackgroundOnce(powerInd);
            powerInd.setBackground(null);
            powerInd.setBackgroundTintList(null);
        }
        keyView.setBackgroundTintList(null);

        if (isNothingUiEnabled(ctx)) {
            boolean isMic = (role == OrbRole.BLUE_GLOW);
            boolean panelOpenBorder = isAccessPanelOpenNormalMode(keyView)
                    && (isMic || keyView.getId() == ID_KEY_HEADER_AP_MENU
                    || keyView.getId() == ID_KEY_HEADER_POWER || isLeftHeaderKey(keyView));
            String tag = "nothing_tb_" + isMic + "_" + panelOpenBorder;
            saveOriginalBackgroundOnce(target);
            clearCompetingBackgrounds(keyView, target);
            if (!(target.getBackground() instanceof NothingToolbarKeyDrawable existing)
                    || !tag.equals(existing.tag)) {
                target.setBackgroundTintList(null);
                target.setBackground(new NothingToolbarKeyDrawable(ctx, isMic, panelOpenBorder, tag));
                if (target != keyView) {
                    target.setDuplicateParentStateEnabled(true);
                }
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                if (target.getForeground() != null) target.setForeground(null);
                if (keyView.getForeground() != null) keyView.setForeground(null);
            }
            tintKeyChildrenNothing(keyView, false);
            return;
        }

        if (isGlassmorphismEnabled(ctx)) {
            boolean isCornerSunburst = (role != OrbRole.PEARL);
            boolean inAccessBar = keyView.getParent() instanceof View pv
                    && (pv.getId() == ID_ACCESS_POINTS_BAR
                    || pv.getClass().getName().endsWith("AccessPointsBar"));
            boolean isPanelCloseSquircle = !isCornerSunburst && !inAccessBar
                    && isAccessPanelOpenNormalMode(keyView)
                    && (keyView.getId() == ID_KEY_HEADER_AP_MENU
                    || keyView.getId() == ID_KEY_HEADER_POWER
                    || isLeftHeaderKey(keyView));
            String tag = "glass_tb_v3_" + isCornerSunburst + "_" + isPanelCloseSquircle + "_" + paletteTag(palette);
            saveOriginalBackgroundOnce(target);
            clearCompetingBackgrounds(keyView, target);
            if (isCornerSunburst || isPanelCloseSquircle) {
                if (!(target.getBackground() instanceof GlassmorphismToolbarSunburstDrawable existing)
                        || !tag.equals(existing.tag)) {
                    target.setBackgroundTintList(null);
                    target.setBackground(new GlassmorphismToolbarSunburstDrawable(
                            ctx, palette, isPanelCloseSquircle, tag));
                    if (target != keyView) {
                        target.setDuplicateParentStateEnabled(true);
                    }
                }
            } else {
                target.setBackgroundTintList(null);
                target.setBackground(null);
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                if (target.getForeground() != null) target.setForeground(null);
                if (keyView.getForeground() != null) keyView.setForeground(null);
            }
            tintKeyChildrenGlassmorphism(keyView, palette);
            return;
        }

        String tag = "orb_role_" + role.name() + "_" + paletteTag(palette);
        saveOriginalBackgroundOnce(target);
        clearCompetingBackgrounds(keyView, target);
        if (!(target.getBackground() instanceof LiquidGlassOrbRoleDrawable existing)
                || !tag.equals(existing.tag)) {
            Drawable orb = new LiquidGlassOrbRoleDrawable(ctx, palette, role, tag);
            target.setBackgroundTintList(null);
            target.setBackground(orb);
            if (target != keyView) {
                target.setDuplicateParentStateEnabled(true);
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (target.getForeground() != null) target.setForeground(null);
            if (keyView.getForeground() != null) keyView.setForeground(null);
        }
        boolean whiteIcon = (role == OrbRole.SMOKED_DARK);
        tintKeyChildren(keyView, palette, whiteIcon);
    }

    public static void styleAccessPointsPanel(View panelRoot) {
        if (panelRoot == null) return;
        try {
            Context ctx = panelRoot.getContext();
            if (ctx == null) return;
            if (!isAnyCustomKeyboardUiEnabled(ctx)) {
                if (sHasStyledAnyCustomUi) {
                    restoreClassicTree(panelRoot);
                    View root = panelRoot.getRootView();
                    if (root != null) {
                        View bar = root.findViewById(ID_ACCESS_POINTS_BAR);
                        if (bar != null) restoreClassicTree(bar);
                    }
                }
                return;
            }
            sHasStyledAnyCustomUi = true;
            GboardM3Helper.Palette palette = GboardM3Helper.Palette.forContext(ctx);
            styleAccessPointsPanelTree(panelRoot, palette);

            View root = panelRoot.getRootView();
            if (root != null) {
                View bar = root.findViewById(ID_ACCESS_POINTS_BAR);
                if (bar instanceof ViewGroup) {
                    styleAccessPointsBar((ViewGroup) bar, palette);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void styleAccessPointsPanelTree(View view, GboardM3Helper.Palette palette) {
        if (view == null) return;
        Context ctx = view.getContext();
        int vid = view.getId();
        String cn = view.getClass().getName();

        if (vid == ID_ACCESS_POINTS_PANEL_V2 || cn.endsWith("AccessPointsPanelV2")
                || cn.endsWith("AccessPointsPanel")) {
            saveOriginalBackgroundOnce(view);
            int sampledTheme = (isNothingUiEnabled(ctx) || isGlassmorphismEnabled(ctx))
                    ? 0 : sampleUnderlyingThemeColor(view, palette);
            int panelColor = isGlassmorphismEnabled(ctx)
                    ? Color.TRANSPARENT
                    : computeGlassBackdropColor(palette, sampledTheme);
            setBackgroundColorIfChanged(view, panelColor);
            if (view instanceof ViewGroup vg) {
                ensureUnclipped(vg);
            }
        }

        if (vid == ID_ACCESS_POINTS_EDIT_PAGE || cn.endsWith("AccessPointsPanelEditPage")) {
            saveOriginalBackgroundOnce(view);
            String tag = "ap_edit_tray_" + paletteTag(palette);
            if (!(view.getBackground() instanceof LiquidGlassRecessedTrayDrawable d) || !tag.equals(d.tag)) {
                view.setBackground(new LiquidGlassRecessedTrayDrawable(ctx, palette, tag));
                int pad = dp(ctx, 10);
                view.setPadding(pad, pad, pad, pad);
                if (view instanceof ViewGroup vg) {
                    vg.setClipChildren(false);
                    vg.setClipToPadding(false);
                }
            }
        }

        if (cn.endsWith("AccessPointCustomizeHintView") && view instanceof ViewGroup vg) {
            for (int i = 0; i < vg.getChildCount(); i++) {
                View c = vg.getChildAt(i);
                if (c instanceof TextView tv) {
                    tv.setTextColor(palette.isNight ? palette.textSecondary : 0xFF3E445A);
                    tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
                    tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
                }
            }
        }

        if (vid == ID_ACCESS_POINTS_EDIT_BTN) {
            stylePanelEditPillButton(view, palette);
            return;
        }

        if (cn.endsWith("SoftKeyView") && isInsideAccessPointsGrid(view)) {
            styleAccessPointTilePill(view, isInsideEditPage(view), palette);
            return;
        }

        if (view instanceof ViewGroup vg) {
            vg.setClipChildren(false);
            vg.setClipToPadding(false);
            for (int i = 0; i < vg.getChildCount(); i++) {
                styleAccessPointsPanelTree(vg.getChildAt(i), palette);
            }
        }
    }

    private static boolean isInsideAccessPointsGrid(View v) {
        ViewParent p = v.getParent();
        int depth = 0;
        while (p instanceof View pv && depth < 8) {
            int pid = pv.getId();
            String cn = pv.getClass().getName();
            if (pid == ID_ACCESS_POINTS_EDIT_PAGE || pid == ID_ACCESS_POINTS_PAGER
                    || cn.endsWith("AccessPointsPanelViewPage")
                    || cn.endsWith("AccessPointsPanelEditPage")
                    || cn.endsWith("AccessPointsPanel")) {
                return true;
            }
            p = pv.getParent();
            depth++;
        }
        return false;
    }

    private static boolean isInsideEditPage(View v) {
        ViewParent p = v.getParent();
        int depth = 0;
        while (p instanceof View pv && depth < 6) {
            if (pv.getId() == ID_ACCESS_POINTS_EDIT_PAGE
                    || pv.getClass().getName().endsWith("AccessPointsPanelEditPage")) {
                return true;
            }
            p = pv.getParent();
            depth++;
        }
        return false;
    }

    private static void styleAccessPointTilePill(View tile, boolean inEditTray, GboardM3Helper.Palette palette) {
        Context ctx = tile.getContext();
        View host = tile.findViewById(ID_SOFT_KEY_HOST);
        if (host == null) host = tile;

        boolean nothingUi = isNothingUiEnabled(ctx);
        boolean glassUi = isGlassmorphismEnabled(ctx);
        String tag = "ap_pill_" + nothingUi + "_" + glassUi + "_" + inEditTray + "_" + paletteTag(palette);
        saveOriginalBackgroundOnce(host);
        // Strip every inner white/pink background child so only ONE clean pill renders
        clearCompetingBackgrounds(tile, host);

        boolean needsBg = nothingUi
                ? (!(host.getBackground() instanceof NothingAccessPointPillDrawable nd) || !tag.equals(nd.tag))
                : (glassUi
                        ? (!(host.getBackground() instanceof GlassmorphismAccessPointPillDrawable gd) || !tag.equals(gd.tag))
                        : (!(host.getBackground() instanceof LiquidGlassAccessPointPillDrawable existing) || !tag.equals(existing.tag)));
        if (needsBg) {
            host.setBackground(nothingUi
                    ? new NothingAccessPointPillDrawable(ctx, tag)
                    : (glassUi
                            ? new GlassmorphismAccessPointPillDrawable(ctx, palette, tag)
                            : new LiquidGlassAccessPointPillDrawable(ctx, palette, tag)));
            if (host != tile) {
                host.setDuplicateParentStateEnabled(true);
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                if (host.getForeground() != null) host.setForeground(null);
                if (tile.getForeground() != null) tile.setForeground(null);
            }

            ViewGroup.LayoutParams tileLp = tile.getLayoutParams();
            int targetH = dp(ctx, inEditTray ? 54 : 58);
            if (tileLp != null) {
                tileLp.height = targetH;
                if (tileLp instanceof ViewGroup.MarginLayoutParams mlp) {
                    int mH = dp(ctx, nothingUi ? 5 : 3);
                    int mV = dp(ctx, nothingUi ? 6 : 5);
                    mlp.leftMargin = mH;
                    mlp.rightMargin = mH;
                    mlp.topMargin = mV;
                    mlp.bottomMargin = mV;
                }
                tile.setLayoutParams(tileLp);
            }
            tile.setPadding(0, 0, 0, 0);
            if (host != tile) {
                host.setPadding(dp(ctx, 6), 0, dp(ctx, 6), 0);
            } else {
                tile.setPadding(dp(ctx, 6), 0, dp(ctx, 6), 0);
            }
        }

        View innerConstraint = tile.findViewById(ID_SOFT_KEY_INNER);
        if (innerConstraint != null) {
            innerConstraint.setPadding(dp(ctx, 8), 0, dp(ctx, 8), 0);
        }

        View tileIcon = tile.findViewById(ID_SOFT_KEY_ICON);
        if (tileIcon instanceof ImageView) {
            ViewGroup.LayoutParams ilp = tileIcon.getLayoutParams();
            int sz = dp(ctx, 20);
            if (ilp != null && (ilp.width != sz || ilp.height != sz)) {
                ilp.width = sz;
                ilp.height = sz;
                tileIcon.setLayoutParams(ilp);
            }
        }

        View chevron = tile.findViewById(ID_SOFT_KEY_CHEVRON);
        if (chevron instanceof ImageView) {
            ViewGroup.LayoutParams clp = chevron.getLayoutParams();
            int csz = dp(ctx, 16);
            if (clp != null && (clp.width != csz || clp.height != csz)) {
                clp.width = csz;
                clp.height = csz;
                chevron.setLayoutParams(clp);
            }
        }

        // Prevent marquee scrolling ("ed  One-") and remove excess 12dp marginStart so full names fit cleanly
        TextView labelTv = tile.findViewById(ID_SOFT_KEY_LABEL);
        if (labelTv != null) {
            labelTv.setEllipsize(TextUtils.TruncateAt.END);
            labelTv.setHorizontallyScrolling(false);
            labelTv.setSingleLine(true);
            labelTv.setSelected(false);
            labelTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12.2f);
            if (nothingUi) {
                setNothingDotTypefaceIfChanged(labelTv);
            } else {
                labelTv.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            }
            if (labelTv.getLayoutParams() instanceof ViewGroup.MarginLayoutParams lmlp) {
                int gap = dp(ctx, 6);
                if (lmlp.getMarginStart() != gap) {
                    lmlp.leftMargin = gap;
                    lmlp.setMarginStart(gap);
                    labelTv.setLayoutParams(lmlp);
                }
            }
        }

        if (nothingUi) {
            tintKeyChildrenNothing(tile, true);
        } else if (glassUi) {
            tintKeyChildrenGlassmorphism(tile, palette);
        } else {
            tintKeyChildren(tile, palette, false);
        }
    }

    private static void stylePanelEditPillButton(View btn, GboardM3Helper.Palette palette) {
        Context ctx = btn.getContext();
        boolean nothingUi = isNothingUiEnabled(ctx);
        boolean glassUi = isGlassmorphismEnabled(ctx);
        View host = btn.findViewById(ID_SOFT_KEY_HOST);
        if (host == null) host = btn;
        String tag = "ap_edit_btn_" + nothingUi + "_" + glassUi + "_" + paletteTag(palette);
        saveOriginalBackgroundOnce(host);
        clearCompetingBackgrounds(btn, host);
        boolean needsBg = nothingUi
                ? (!(host.getBackground() instanceof NothingCapsuleDrawable nd) || !tag.equals(nd.tag))
                : (glassUi
                        ? (!(host.getBackground() instanceof GlassmorphismCapsuleDrawable gd) || !tag.equals(gd.tag))
                        : (!(host.getBackground() instanceof LiquidGlassCapsuleDrawable d) || !tag.equals(d.tag)));
        if (needsBg) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                if (btn.getForeground() != null) btn.setForeground(null);
                if (host.getForeground() != null) host.setForeground(null);
            }
            host.setBackground(nothingUi
                    ? new NothingCapsuleDrawable(ctx, true, false, tag)
                    : (glassUi
                            ? new GlassmorphismCapsuleDrawable(ctx, palette, true, false, tag)
                            : new LiquidGlassCapsuleDrawable(ctx, palette, false, false, tag)));
            if (host != btn) {
                host.setDuplicateParentStateEnabled(true);
            }
            ViewGroup.LayoutParams lp = btn.getLayoutParams();
            if (lp != null) {
                lp.width = dp(ctx, 74);
                lp.height = dp(ctx, 44);
                btn.setLayoutParams(lp);
            }
        }
        if (nothingUi) {
            tintKeyChildrenNothing(btn, false);
        } else if (glassUi) {
            tintKeyChildrenGlassmorphism(btn, palette);
        } else {
            tintKeyChildren(btn, palette, false);
        }
    }

    // =========================================================================
    // 4. Emoji Picker Category Strip, Bottom Nav Bar & 3D Glossy Emojis/Flags
    // =========================================================================

    public static void styleEmojiHeaderIcon(final View container) {
        styleEmojiHeaderIconInternal(container, true);
    }

    private static void styleEmojiHeaderIconInternal(final View container, boolean walkUpHeader) {
        if (container == null) return;
        try {
            final Context ctx = container.getContext();
            if (ctx == null) return;
            if (!isAnyCustomKeyboardUiEnabled(ctx)) {
                if (sHasStyledAnyCustomUi) {
                    restoreClassicTree(container);
                    if (container.getParent() instanceof View parentTrack) {
                        restoreClassicTree(parentTrack);
                    }
                }
                return;
            }
            sHasStyledAnyCustomUi = true;
            final GboardM3Helper.Palette palette = GboardM3Helper.Palette.forContext(ctx);

            if (container.getParent() instanceof ViewGroup track) {
                saveOriginalBackgroundOnce(track);
                String trackTag = "emoji_cat_track_" + paletteTag(palette);
                if (!(track.getBackground() instanceof LiquidGlassCategoryStripDrawable d) || !trackTag.equals(d.tag)) {
                    ensureUnclipped(track);
                    track.setBackground(new LiquidGlassCategoryStripDrawable(ctx, palette, trackTag));
                }
            }

            View indicator = container.findViewById(ID_EMOJI_HEADER_INDICATOR);
            if (indicator != null && indicator.getAlpha() != 0f) {
                indicator.setAlpha(0f);
            }

            saveOriginalBackgroundOnce(container);
            String orbTag = "emoji_cat_orb_" + paletteTag(palette);
            if (!(container.getBackground() instanceof LiquidGlassEmojiCategoryOrbDrawable d) || !orbTag.equals(d.tag)) {
                if (container instanceof ViewGroup vg) {
                    ensureUnclipped(vg);
                }
                container.setBackground(new LiquidGlassEmojiCategoryOrbDrawable(ctx, container, palette, orbTag));
                if (!Boolean.TRUE.equals(sHookedHeaderOrbs.get(container))) {
                    sHookedHeaderOrbs.put(container, Boolean.TRUE);
                    container.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> syncEmojiHeaderOrbTint(v));
                }
            }
            syncEmojiHeaderOrbTint(container);

            // Walk up to Emoji header wrapper / SoftKeyboardView and hook once (no direct styleKeyboardTree recursion)
            if (walkUpHeader) {
                ViewParent hp = container.getParent();
                int hDepth = 0;
                while (hp instanceof View hv && hDepth < 8) {
                    int hid = hv.getId();
                    String hcn = hv.getClass().getName();
                    if (hid == ID_EMOJI_HEADER_WRAPPER || hcn.endsWith("ScrollableHeaderViewWrapper")
                            || hcn.endsWith("SoftKeyboardView")) {
                        hookHeaderRootOnce(hv);
                        break;
                    }
                    hp = hv.getParent();
                    hDepth++;
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void hookHeaderRootOnce(final View headerRoot) {
        if (headerRoot == null || Boolean.TRUE.equals(sHookedHeaderRoots.get(headerRoot))) return;
        sHookedHeaderRoots.put(headerRoot, Boolean.TRUE);
        ViewTreeObserver vto = headerRoot.getViewTreeObserver();
        if (vto != null && vto.isAlive()) {
            vto.addOnPreDrawListener(() -> {
                try {
                    Context ctx = headerRoot.getContext();
                    if (ctx != null && isAnyCustomKeyboardUiEnabled(ctx)) {
                        styleKeyboardTree(headerRoot, GboardM3Helper.Palette.forContext(ctx));
                    } else if (ctx != null) {
                        restoreClassicTree(headerRoot);
                    }
                } catch (Throwable ignored) {
                }
                return true;
            });
        }
        try {
            Context ctx = headerRoot.getContext();
            if (ctx != null && isAnyCustomKeyboardUiEnabled(ctx)) {
                styleKeyboardTree(headerRoot, GboardM3Helper.Palette.forContext(ctx));
            }
        } catch (Throwable ignored) {
        }
    }

    private static void hookAndStyleNavBar(final ViewGroup navBar, GboardM3Helper.Palette palette) {
        if (navBar == null) return;
        if (!Boolean.TRUE.equals(sHookedNavBars.get(navBar))) {
            sHookedNavBars.put(navBar, Boolean.TRUE);
            ViewTreeObserver vto = navBar.getViewTreeObserver();
            if (vto != null && vto.isAlive()) {
                vto.addOnPreDrawListener(() -> {
                    try {
                        Context ctx = navBar.getContext();
                        if (ctx != null && isAnyCustomKeyboardUiEnabled(ctx)) {
                            styleEmojiBottomNavBar(navBar, GboardM3Helper.Palette.forContext(ctx));
                        } else if (ctx != null) {
                            restoreClassicTree(navBar);
                        }
                    } catch (Throwable ignored) {
                    }
                    return true;
                });
            }
        }
        styleEmojiBottomNavBar(navBar, palette);
    }

    private static boolean isEmojiCategorySelected(View container) {
        if (container == null) return false;
        if (container.isSelected() || container.isActivated()) return true;
        View ind = container.findViewById(ID_EMOJI_HEADER_INDICATOR);
        return ind != null && ind.getVisibility() == View.VISIBLE;
    }

    private static void syncEmojiHeaderOrbTint(View container) {
        if (container == null || !isAnyCustomKeyboardUiEnabled(container.getContext())) return;
        GboardM3Helper.Palette palette = GboardM3Helper.Palette.forContext(container.getContext());
        boolean selected = isEmojiCategorySelected(container);
        View ind = container.findViewById(ID_EMOJI_HEADER_INDICATOR);
        if (ind != null && ind.getAlpha() != 0f) {
            ind.setAlpha(0f);
        }
        int ink = selected
                ? (palette.isNight ? 0xFFFFFFFF : 0xFF162038)
                : (palette.isNight ? 0xFFDCE2F6 : 0xFF4C5470);
        boolean changed = false;
        View icon = container.findViewById(ID_EMOJI_HEADER_ICON);
        if (icon instanceof ImageView iv) {
            changed = tintImageViewIfChanged(iv, ink);
        }
        Boolean prevSel = sEmojiOrbSelectionState.get(container);
        if (prevSel == null || prevSel.booleanValue() != selected) {
            sEmojiOrbSelectionState.put(container, selected);
            changed = true;
        }
        if (changed) {
            container.invalidate();
        }
    }

    private static void styleEmojiBottomNavBar(ViewGroup bar, GboardM3Helper.Palette palette) {
        saveOriginalBackgroundOnce(bar);
        int navColor = isGlassmorphismEnabled(bar.getContext())
                ? Color.TRANSPARENT
                : (palette.isAmoled ? 0xFF000000
                : (palette.isNight ? GboardM3Helper.blendColor(0xFF141722, palette.windowBackground, 0.55f)
                : 0xFFECEAF5));
        setBackgroundColorIfChanged(bar, navColor);
        ensureUnclipped(bar);
        for (int i = 0; i < bar.getChildCount(); i++) {
            View child = bar.getChildAt(i);
            int vid = child.getId();
            String ccn = child.getClass().getName();
            if (vid == ID_EMOJI_NAV_DIVIDER) {
                if (child.getVisibility() != View.GONE) {
                    child.setVisibility(View.GONE);
                }
            } else if (vid == ID_EMOJI_NAV_ABC || vid == ID_EMOJI_NAV_DEL) {
                styleEmojiBottomPillItem(child, palette);
            } else if (vid == ID_EMOJI_NAV_RECYCLER && child instanceof ViewGroup rv) {
                ensureUnclipped(rv);
                for (int j = 0; j < rv.getChildCount(); j++) {
                    styleEmojiBottomPillItem(rv.getChildAt(j), palette);
                }
            } else if ((vid == ID_EMOJI_NAV_BAR_SCROLL || ccn.endsWith("ScrollableNavigationView"))
                    && child instanceof ViewGroup innerNav) {
                styleEmojiBottomNavBar(innerNav, palette);
            }
        }
    }

    private static void styleEmojiBottomPillItem(View item, GboardM3Helper.Palette palette) {
        if (item == null || item.getVisibility() == View.GONE) return;
        Context ctx = item.getContext();
        boolean selected = item.isSelected() || item.isActivated();
        if (item instanceof ViewGroup vg) {
            for (int i = 0; i < vg.getChildCount(); i++) {
                View c = vg.getChildAt(i);
                if (c.isSelected() || c.isActivated()) {
                    selected = true;
                }
                if (c instanceof ImageView && c.getId() != ID_EMOJI_NAV_ITEM_ICON && c.getId() != ID_SOFT_KEY_ICON) {
                    saveOriginalBackgroundOnce(c);
                    if (c.getBackground() != null) {
                        c.setBackground(null);
                    }
                    if (c.getBackgroundTintList() != null) {
                        c.setBackgroundTintList(null);
                    }
                    if (c.getVisibility() != View.GONE) {
                        c.setVisibility(View.GONE);
                    }
                }
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && item.getForeground() != null) {
            item.setForeground(null);
        }
        View host = item.findViewById(ID_SOFT_KEY_HOST);
        View target = (host != null && host.getVisibility() == View.VISIBLE) ? host : item;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && target.getForeground() != null) {
            target.setForeground(null);
        }

        boolean nothingUi = isNothingUiEnabled(ctx);
        boolean glassUi = isGlassmorphismEnabled(ctx);
        String tag = "emoji_nav_pill_" + nothingUi + "_" + glassUi + "_" + selected + "_" + paletteTag(palette);
        saveOriginalBackgroundOnce(target);
        clearCompetingBackgrounds(item, target);
        if (nothingUi) {
            if (!(target.getBackground() instanceof NothingCapsuleDrawable d) || !tag.equals(d.tag)) {
                target.setBackground(new NothingCapsuleDrawable(ctx, false, selected, tag));
                if (target != item) {
                    target.setDuplicateParentStateEnabled(true);
                }
            }
            tintKeyChildrenNothing(item, false);
        } else if (glassUi) {
            if (!(target.getBackground() instanceof GlassmorphismCapsuleDrawable d) || !tag.equals(d.tag)) {
                target.setBackground(new GlassmorphismCapsuleDrawable(ctx, palette, false, selected, tag));
                if (target != item) {
                    target.setDuplicateParentStateEnabled(true);
                }
            }
            tintKeyChildrenGlassmorphism(item, palette);
        } else {
            if (!(target.getBackground() instanceof LiquidGlassCapsuleDrawable d) || !tag.equals(d.tag)) {
                target.setBackground(new LiquidGlassCapsuleDrawable(ctx, palette, false, selected, tag));
                if (target != item) {
                    target.setDuplicateParentStateEnabled(true);
                }
            }
            tintKeyChildren(item, palette, selected && palette.isNight);
        }
    }

    public static Bitmap enhanceEmojiBitmap(View emojiView, Bitmap src) {
        if (src == null || src.isRecycled()) {
            return src;
        }
        if (emojiView == null || !isLiquidGlassEnabled(emojiView.getContext())) {
            return src;
        }
        int w = src.getWidth();
        int h = src.getHeight();
        if (w <= 4 || h <= 4) {
            return src;
        }
        try {
            int genId = Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1
                    ? src.getGenerationId()
                    : System.identityHashCode(src);
            String key = genId + "_" + w + "x" + h;
            Bitmap cached = sEmoji3DCache.get(key);
            if (cached != null && !cached.isRecycled()) {
                return cached;
            }

            Bitmap out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            Canvas c = new Canvas(out);

            float insetX = w * 0.045f;
            float insetTop = h * 0.025f;
            float insetBot = h * 0.065f;
            RectF glyphDst = new RectF(insetX, insetTop, w - insetX, h - insetBot);

            Bitmap alphaMask = src.extractAlpha();
            Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
            shadowPaint.setColor(0x46141A30);
            shadowPaint.setMaskFilter(new BlurMaskFilter(Math.max(2f, w * 0.065f), BlurMaskFilter.Blur.NORMAL));
            RectF shadowDst = new RectF(
                    glyphDst.left + w * 0.015f,
                    glyphDst.top + h * 0.045f,
                    glyphDst.right + w * 0.015f,
                    glyphDst.bottom + h * 0.045f);
            c.drawBitmap(alphaMask, null, shadowDst, shadowPaint);
            alphaMask.recycle();

            int layer = c.saveLayer(0, 0, w, h, null);
            Paint bmpPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
            c.drawBitmap(src, null, glyphDst, bmpPaint);

            Paint glossPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            glossPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_ATOP));
            glossPaint.setShader(new RadialGradient(
                    glyphDst.left + glyphDst.width() * 0.30f,
                    glyphDst.top + glyphDst.height() * 0.24f,
                    Math.max(w, h) * 0.56f,
                    new int[]{0x48FFFFFF, 0x16FFFFFF, 0x00FFFFFF, 0x1E10162E},
                    new float[]{0f, 0.38f, 0.72f, 1f},
                    Shader.TileMode.CLAMP));
            c.drawRect(glyphDst, glossPaint);
            c.restoreToCount(layer);

            sEmoji3DCache.put(key, out);
            return out;
        } catch (Throwable ignored) {
            return src;
        }
    }

    // =========================================================================
    // 5. Custom 3D Liquid Glass Keyboard Drawables
    // =========================================================================

    private static final class LiquidGlassKeycapDrawable extends Drawable {
        final String tag;
        private final Context ctx;
        private final GboardM3Helper.Palette palette;
        private final boolean isFunctional;
        private final boolean isSpace;
        private final int sampledTheme;
        private final Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint innerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private final RectF shadowRect = new RectF();
        private final RectF highlightRect = new RectF();
        private boolean pressed;

        LiquidGlassKeycapDrawable(Context ctx, GboardM3Helper.Palette palette,
                                  boolean isFunctional, boolean isSpace, int sampledTheme, String tag) {
            this.ctx = ctx;
            this.palette = palette;
            this.isFunctional = isFunctional;
            this.isSpace = isSpace;
            this.sampledTheme = sampledTheme;
            this.tag = tag;
            rimPaint.setStyle(Paint.Style.STROKE);
        }

        @Override public boolean isStateful() { return true; }

        @Override
        protected boolean onStateChange(int[] state) {
            boolean p = false;
            for (int s : state) {
                if (s == android.R.attr.state_pressed) { p = true; break; }
            }
            if (pressed != p) {
                pressed = p;
                invalidateSelf();
                return true;
            }
            return false;
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.width() <= 0 || b.height() <= 0) return;

            float d = ctx.getResources().getDisplayMetrics().density;
            float insetX = 2.0f * d;
            float insetTop = 2.6f * d;
            float insetBot = 3.2f * d;
            rect.set(b.left + insetX, b.top + insetTop, b.right - insetX, b.bottom - insetBot);
            if (rect.width() <= 4f || rect.height() <= 4f) return;

            float radius = (isFunctional || isSpace)
                    ? (Math.min(rect.width(), rect.height()) * 0.50f)
                    : (Math.min(rect.width(), rect.height()) * 0.43f);

            if (!palette.isAmoled) {
                int baseShadow = palette.isNight ? 0x2A000000 : 0x0F1A2040;
                for (int i = 2; i >= 1; i--) {
                    float ex = i * 0.65f * d;
                    shadowPaint.setColor(GboardM3Helper.blendAlpha(baseShadow, i == 2 ? 0.40f : 0.72f));
                    shadowRect.set(rect.left - ex * 0.25f, rect.top + 0.8f * d,
                            rect.right + ex * 0.25f, rect.bottom + (pressed ? 0.4f : 1.1f) * d + ex);
                    canvas.drawRoundRect(shadowRect, radius, radius, shadowPaint);
                }
            }

            int[] bodyColors;
            if (palette.isAmoled) {
                bodyColors = isFunctional
                        ? new int[]{0xFF1A1F30, 0xFF0E121C, 0xFF171C2B}
                        : new int[]{0xFF151926, 0xFF0A0D14, 0xFF121622};
            } else if (palette.isNight) {
                bodyColors = isFunctional
                        ? new int[]{0xFF333952, 0xFF23283C, 0xFF2E344B}
                        : new int[]{0xFF2B3147, 0xFF1D2234, 0xFF272D42};
            } else {
                int top = isFunctional ? 0xFFD2D0E3 : 0xFFE3E2F1;
                int mid = isFunctional ? 0xFFE3E1F1 : 0xFFF1F0FA;
                int bot = isFunctional ? 0xFFF1EFF9 : 0xFFFBFAFE;
                bodyColors = new int[]{top, mid, bot};
            }
            if (sampledTheme != 0 && !palette.isAmoled) {
                float tintMix = isFunctional ? (palette.isNight ? 0.34f : 0.25f) : (palette.isNight ? 0.22f : 0.16f);
                bodyColors = new int[]{
                        GboardM3Helper.blendColor(bodyColors[0], sampledTheme, tintMix),
                        GboardM3Helper.blendColor(bodyColors[1], sampledTheme, tintMix),
                        GboardM3Helper.blendColor(bodyColors[2], sampledTheme, tintMix * 0.88f)
                };
            }
            if (pressed) {
                bodyColors = new int[]{
                        GboardM3Helper.blendColor(bodyColors[0], palette.accent, 0.22f),
                        GboardM3Helper.blendColor(bodyColors[1], palette.accent, 0.28f),
                        GboardM3Helper.blendColor(bodyColors[2], palette.accent, 0.18f)
                };
            }
            fillPaint.setShader(new LinearGradient(
                    rect.left, rect.top, rect.left, rect.bottom,
                    bodyColors, new float[]{0f, 0.55f, 1f}, Shader.TileMode.CLAMP));
            canvas.drawRoundRect(rect, radius, radius, fillPaint);

            float hlH = Math.min(rect.height() * 0.34f, 14f * d);
            highlightRect.set(rect.left + 4f * d, rect.bottom - hlH - 1.5f * d,
                    rect.right - 4f * d, rect.bottom - 1.5f * d);
            int hlColor = palette.isNight ? 0x16FFFFFF : 0x74FFFFFF;
            innerPaint.setShader(new LinearGradient(
                    highlightRect.left, highlightRect.top, highlightRect.left, highlightRect.bottom,
                    0x00FFFFFF, hlColor, Shader.TileMode.CLAMP));
            canvas.drawRoundRect(highlightRect, hlH / 2f, hlH / 2f, innerPaint);

            float strokeW = 1.35f * d;
            rimPaint.setStrokeWidth(strokeW);
            int[] rimColors = palette.isAmoled
                    ? new int[]{0x5AA8C7FA, 0x1CFFFFFF, 0x40A8C7FA}
                    : (palette.isNight
                    ? new int[]{0x55FFFFFF, 0x18FFFFFF, 0x38A8C7FA}
                    : new int[]{0xFCFFFFFF, 0x528893BA, 0xEEFFFFFF});
            rimPaint.setShader(new LinearGradient(
                    rect.left, rect.top, rect.right, rect.bottom,
                    rimColors, new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP));
            shadowRect.set(rect.left + strokeW * 0.5f, rect.top + strokeW * 0.5f,
                    rect.right - strokeW * 0.5f, rect.bottom - strokeW * 0.5f);
            canvas.drawRoundRect(shadowRect, radius, radius, rimPaint);
        }

        @Override public void setAlpha(int alpha) {}
        @Override public void setColorFilter(ColorFilter colorFilter) {}
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    private static final class LiquidGlassOrbRoleDrawable extends Drawable {
        final String tag;
        private final Context ctx;
        private final GboardM3Helper.Palette palette;
        private final OrbRole role;
        private final Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint glossPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path clip = new Path();
        private boolean pressed;

        LiquidGlassOrbRoleDrawable(Context ctx, GboardM3Helper.Palette palette, OrbRole role, String tag) {
            this.ctx = ctx;
            this.palette = palette;
            this.role = role;
            this.tag = tag;
            rimPaint.setStyle(Paint.Style.STROKE);
        }

        @Override public boolean isStateful() { return true; }

        @Override
        protected boolean onStateChange(int[] state) {
            boolean p = false;
            for (int s : state) {
                if (s == android.R.attr.state_pressed) { p = true; break; }
            }
            if (pressed != p) {
                pressed = p;
                invalidateSelf();
                return true;
            }
            return false;
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.width() <= 0 || b.height() <= 0) return;

            float d = ctx.getResources().getDisplayMetrics().density;
            float cx = b.exactCenterX();
            float cy = b.exactCenterY();
            float radius = (Math.min(b.width(), b.height()) / 2f) - 2.4f * d;
            if (radius <= 2f) return;

            if (role == OrbRole.BLUE_GLOW) {
                shadowPaint.setColor(0x366D80FF);
                canvas.drawCircle(cx, cy + 1.0f * d, radius + 2.2f * d, shadowPaint);
                shadowPaint.setColor(0x1A5B6EF2);
                canvas.drawCircle(cx, cy + 1.2f * d, radius + 3.8f * d, shadowPaint);
            } else if (!palette.isAmoled) {
                int sh = palette.isNight ? 0x2C000000 : 0x0F1A2240;
                for (int i = 2; i >= 1; i--) {
                    shadowPaint.setColor(GboardM3Helper.blendAlpha(sh, i == 2 ? 0.40f : 0.72f));
                    canvas.drawCircle(cx, cy + 1.0f * d * i, radius + 0.6f * d * i, shadowPaint);
                }
            }

            int[] bodyColors;
            if (role == OrbRole.BLUE_GLOW) {
                bodyColors = new int[]{0xFFCBD4FF, 0xFF8899FF, 0xFF6A7EF8};
            } else if (role == OrbRole.SMOKED_DARK) {
                bodyColors = palette.isNight
                        ? new int[]{0xFF565F7A, 0xFF282F44, 0xFF3E4760}
                        : new int[]{0xFF7B8197, 0xFF595E73, 0xFF474C5F};
            } else if (role == OrbRole.SMOKED_LIGHT) {
                bodyColors = palette.isNight
                        ? new int[]{0xFF454E69, 0xFF1F2538, 0xFF333B54}
                        : new int[]{0xFFB5B9CB, 0xFF9EA2B6, 0xFFC8CBE0};
            } else if (palette.isAmoled) {
                bodyColors = new int[]{0xFF273046, 0xFF06080E, 0xFF1B2336};
            } else if (palette.isNight) {
                bodyColors = new int[]{0xFF394466, 0xFF111522, 0xFF2D3754};
            } else {
                bodyColors = new int[]{0xFFDFDDF0, 0xFFEFEFF9, 0xFFFFFFFF};
            }
            if (pressed) {
                bodyColors = new int[]{
                        GboardM3Helper.blendColor(bodyColors[0], palette.accent, 0.25f),
                        GboardM3Helper.blendColor(bodyColors[1], palette.accent, 0.30f),
                        GboardM3Helper.blendColor(bodyColors[2], palette.accent, 0.25f)
                };
            }

            fillPaint.setShader(new LinearGradient(
                    cx - radius * 0.6f, cy - radius * 0.85f,
                    cx + radius * 0.7f, cy + radius * 0.9f,
                    bodyColors, new float[]{0f, 0.55f, 1f}, Shader.TileMode.CLAMP));
            canvas.drawCircle(cx, cy, radius, fillPaint);

            canvas.save();
            clip.reset();
            clip.addCircle(cx, cy, radius, Path.Direction.CW);
            canvas.clipPath(clip);

            if ((palette.isNight || palette.isAmoled) && role != OrbRole.BLUE_GLOW) {
                int domeTop = palette.isAmoled ? 0x6AFFFFFF : 0x7AFFFFFF;
                glossPaint.setShader(new RadialGradient(
                        cx - radius * 0.35f, cy - radius * 0.37f, radius * 0.78f,
                        new int[]{domeTop, 0x26FFFFFF, 0x00FFFFFF},
                        new float[]{0f, 0.48f, 1f}, Shader.TileMode.CLAMP));
                canvas.drawCircle(cx - radius * 0.24f, cy - radius * 0.28f, radius * 0.78f, glossPaint);

                float glintX = cx - radius * 0.34f;
                float glintY = cy - radius * 0.36f;
                canvas.save();
                canvas.rotate(-36f, glintX, glintY);
                glossPaint.setShader(new RadialGradient(
                        glintX, glintY, radius * 0.32f,
                        new int[]{0xB2FFFFFF, 0x3EFFFFFF, 0x00FFFFFF},
                        new float[]{0f, 0.55f, 1f}, Shader.TileMode.CLAMP));
                canvas.drawOval(glintX - radius * 0.28f, glintY - radius * 0.14f,
                        glintX + radius * 0.28f, glintY + radius * 0.14f, glossPaint);
                canvas.restore();

                int caustic = GboardM3Helper.blendAlpha(
                        GboardM3Helper.blendColor(palette.accent, 0xFFFFFFFF, 0.48f),
                        palette.isAmoled ? 0.40f : 0.46f);
                glossPaint.setShader(new RadialGradient(
                        cx + radius * 0.22f, cy + radius * 0.56f, radius * 0.60f,
                        new int[]{caustic, 0x22FFFFFF, 0x00FFFFFF},
                        new float[]{0f, 0.55f, 1f}, Shader.TileMode.CLAMP));
                canvas.drawCircle(cx + radius * 0.18f, cy + radius * 0.54f, radius * 0.60f, glossPaint);
            } else {
                glossPaint.setShader(new RadialGradient(
                        cx - radius * 0.35f, cy - radius * 0.4f, radius * 0.85f,
                        new int[]{(role == OrbRole.SMOKED_DARK || role == OrbRole.SMOKED_LIGHT) ? 0x52FFFFFF : 0xACFFFFFF, 0x00FFFFFF},
                        new float[]{0f, 1f}, Shader.TileMode.CLAMP));
                canvas.drawCircle(cx - radius * 0.22f, cy - radius * 0.3f, radius * 0.8f, glossPaint);

                glossPaint.setShader(new RadialGradient(
                        cx, cy + radius * 0.72f, radius * 0.5f,
                        new int[]{role == OrbRole.BLUE_GLOW ? 0x44C8D4FF : 0x58FFFFFF, 0x00FFFFFF},
                        new float[]{0f, 1f}, Shader.TileMode.CLAMP));
                canvas.drawCircle(cx, cy + radius * 0.68f, radius * 0.5f, glossPaint);
            }
            canvas.restore();

            float strokeW = 1.45f * d;
            rimPaint.setStrokeWidth(strokeW);
            int[] rimColors = (role == OrbRole.SMOKED_DARK || role == OrbRole.SMOKED_LIGHT)
                    ? (palette.isNight
                    ? new int[]{0xD8FFFFFF, 0x28FFFFFF, GboardM3Helper.blendAlpha(GboardM3Helper.blendColor(palette.accent, 0xFFFFFFFF, 0.45f), 0.64f)}
                    : new int[]{0xF0FFFFFF, 0x448088A4, 0xB8FFFFFF})
                    : (role == OrbRole.BLUE_GLOW
                    ? new int[]{0xF8FFFFFF, 0x668494FF, 0xE6C6D0FF}
                    : (palette.isNight || palette.isAmoled
                    ? new int[]{0xCCFFFFFF, 0x24FFFFFF, GboardM3Helper.blendAlpha(GboardM3Helper.blendColor(palette.accent, 0xFFFFFFFF, 0.48f), 0.62f)}
                    : new int[]{0xFCFFFFFF, 0x468894B8, 0xEEFFFFFF}));
            rimPaint.setShader(new LinearGradient(
                    cx - radius, cy - radius, cx + radius, cy + radius,
                    rimColors, new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP));
            canvas.drawCircle(cx, cy, radius - strokeW * 0.5f, rimPaint);
        }

        @Override public void setAlpha(int alpha) {}
        @Override public void setColorFilter(ColorFilter colorFilter) {}
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    private static final class LiquidGlassAccessPointPillDrawable extends Drawable {
        final String tag;
        private final Context ctx;
        private final GboardM3Helper.Palette palette;
        private final Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint glossPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private final RectF inner = new RectF();
        private boolean pressed;

        LiquidGlassAccessPointPillDrawable(Context ctx, GboardM3Helper.Palette palette, String tag) {
            this.ctx = ctx;
            this.palette = palette;
            this.tag = tag;
            rimPaint.setStyle(Paint.Style.STROKE);
        }

        @Override public boolean isStateful() { return true; }

        @Override
        protected boolean onStateChange(int[] state) {
            boolean p = false;
            for (int s : state) {
                if (s == android.R.attr.state_pressed) { p = true; break; }
            }
            if (pressed != p) {
                pressed = p;
                invalidateSelf();
                return true;
            }
            return false;
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.width() <= 0 || b.height() <= 0) return;

            float d = ctx.getResources().getDisplayMetrics().density;
            float pad = 1.6f * d;
            rect.set(b.left + pad, b.top + pad, b.right - pad, b.bottom - pad);
            if (rect.width() <= 8f || rect.height() <= 8f) return;
            float r = rect.height() / 2f;

            if (!palette.isAmoled) {
                shadowPaint.setColor(palette.isNight ? 0x2E000000 : 0x10000000);
                inner.set(rect.left, rect.top + 1.0f * d, rect.right, rect.bottom + 1.8f * d);
                canvas.drawRoundRect(inner, r, r, shadowPaint);
            }

            // Glisse optical crystal liquid glass fill (clear frost, cool obsidian crystal in Dark/AMOLED)
            int[] body = palette.isAmoled
                    ? new int[]{0xD81B2232, 0xCC0D121D, 0xD8151B28}
                    : (palette.isNight
                    ? new int[]{0x96343C50, 0x7A1E2434, 0x8A2B3244}
                    : new int[]{0xD4FFFFFF, 0xA8F6F8FF, 0xC8FFFFFF});
            if (pressed) {
                body = palette.isAmoled
                        ? new int[]{0xEC283248, 0xE2182032, 0xE8222B40}
                        : (palette.isNight
                        ? new int[]{0xB848536D, 0xA2323B50, 0xB03E4860}
                        : new int[]{0xECFFFFFF, 0xD2EAEEFC, 0xE8FFFFFF});
            }
            fillPaint.setShader(new LinearGradient(
                    rect.left, rect.top, rect.right, rect.bottom,
                    body, new float[]{0f, 0.50f, 1f}, Shader.TileMode.CLAMP));
            canvas.drawRoundRect(rect, r, r, fillPaint);

            // Subtle Glisse inner edge sheen (top specular lip)
            inner.set(rect.left + 8f * d, rect.top + 1.0f * d, rect.right - 8f * d, rect.top + rect.height() * 0.34f);
            glossPaint.setShader(new LinearGradient(
                    inner.left, inner.top, inner.left, inner.bottom,
                    palette.isNight ? 0x22FFFFFF : 0x8CFFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP));
            canvas.drawRoundRect(inner, inner.height() / 2f, inner.height() / 2f, glossPaint);

            // Glisse 45deg diagonal Fresnel crystal edge refraction rim (bright corners -> soft sides -> opposite bounce)
            float sw = 1.35f * d;
            rimPaint.setStrokeWidth(sw);
            int[] rim = palette.isAmoled
                    ? new int[]{0xAAFFFFFF, 0x1EFFFFFF, 0x84A8C7FA}
                    : (palette.isNight
                    ? new int[]{0xBCFFFFFF, 0x1EFFFFFF, 0x78C8DAFF}
                    : new int[]{0xFFFFFFFF, 0x2C9AA4C4, 0xD8FFFFFF});
            rimPaint.setShader(new LinearGradient(
                    rect.left, rect.top, rect.right, rect.bottom,
                    rim, new float[]{0f, 0.48f, 1f}, Shader.TileMode.CLAMP));
            inner.set(rect.left + sw * 0.5f, rect.top + sw * 0.5f, rect.right - sw * 0.5f, rect.bottom - sw * 0.5f);
            canvas.drawRoundRect(inner, r, r, rimPaint);
        }

        @Override public void setAlpha(int alpha) {}
        @Override public void setColorFilter(ColorFilter colorFilter) {}
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    private static final class LiquidGlassCapsuleDrawable extends Drawable {
        final String tag;
        private final Context ctx;
        private final GboardM3Helper.Palette palette;
        private final boolean smoked;
        private final boolean blueSelected;
        private final Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint glossPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private final RectF inner = new RectF();
        private boolean pressed;

        LiquidGlassCapsuleDrawable(Context ctx, GboardM3Helper.Palette palette,
                                   boolean smoked, boolean blueSelected, String tag) {
            this.ctx = ctx;
            this.palette = palette;
            this.smoked = smoked;
            this.blueSelected = blueSelected;
            this.tag = tag;
            rimPaint.setStyle(Paint.Style.STROKE);
        }

        @Override public boolean isStateful() { return true; }

        @Override
        protected boolean onStateChange(int[] state) {
            boolean p = false;
            for (int s : state) {
                if (s == android.R.attr.state_pressed) { p = true; break; }
            }
            if (pressed != p) {
                pressed = p;
                invalidateSelf();
                return true;
            }
            return false;
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.width() <= 0 || b.height() <= 0) return;

            float d = ctx.getResources().getDisplayMetrics().density;
            float pad = 2.0f * d;
            rect.set(b.left + pad, b.top + pad, b.right - pad, b.bottom - pad);
            if (rect.width() <= 4f || rect.height() <= 4f) return;
            float r = rect.height() / 2f;

            if (blueSelected) {
                shadowPaint.setColor(0x32647AFF);
                inner.set(rect.left - 1.2f * d, rect.top, rect.right + 1.2f * d, rect.bottom + 1.8f * d);
                canvas.drawRoundRect(inner, r, r, shadowPaint);
            } else if (!palette.isAmoled) {
                shadowPaint.setColor(palette.isNight ? 0x26000000 : 0x0E1A2240);
                inner.set(rect.left, rect.top + 0.9f * d, rect.right, rect.bottom + 1.3f * d);
                canvas.drawRoundRect(inner, r, r, shadowPaint);
            }

            int[] body;
            if (blueSelected) {
                body = palette.isNight
                        ? new int[]{0xFF6B8BFF, 0xFF4267EA, 0xFF2F53D4}
                        : new int[]{0xFFE6EAFF, 0xFFB8C4FF, 0xFF97A9FA};
            } else if (smoked) {
                body = new int[]{0xFF72788F, 0xFF51566B, 0xFF43485A};
            } else if (palette.isAmoled) {
                body = new int[]{0xD81B2232, 0xCC0D121D, 0xD8151B28};
            } else if (palette.isNight) {
                body = new int[]{0x96343C50, 0x7A1E2434, 0x8A2B3244};
            } else {
                body = new int[]{0xD4FFFFFF, 0xA8F6F8FF, 0xC8FFFFFF};
            }
            fillPaint.setShader(new LinearGradient(
                    rect.left, rect.top, rect.right, rect.bottom,
                    body, new float[]{0f, 0.50f, 1f}, Shader.TileMode.CLAMP));
            canvas.drawRoundRect(rect, r, r, fillPaint);

            inner.set(rect.left + 8f * d, rect.top + 1.2f * d, rect.right - 8f * d, rect.top + rect.height() * 0.36f);
            glossPaint.setShader(new LinearGradient(
                    inner.left, inner.top, inner.left, inner.bottom,
                    palette.isNight && !blueSelected ? 0x22FFFFFF : 0x8CFFFFFF,
                    0x00FFFFFF, Shader.TileMode.CLAMP));
            canvas.drawRoundRect(inner, inner.height() / 2f, inner.height() / 2f, glossPaint);

            float sw = 1.35f * d;
            rimPaint.setStrokeWidth(sw);
            int[] rim = blueSelected
                    ? new int[]{0xF6FFFFFF, 0x708FA0FF, 0xE6CBD4FF}
                    : (palette.isNight
                    ? new int[]{0xBCFFFFFF, 0x1EFFFFFF, 0x78C8DAFF}
                    : new int[]{0xFFFFFFFF, 0x2C9AA4C4, 0xD8FFFFFF});
            rimPaint.setShader(new LinearGradient(
                    rect.left, rect.top, rect.right, rect.bottom,
                    rim, new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP));
            inner.set(rect.left + sw * 0.5f, rect.top + sw * 0.5f, rect.right - sw * 0.5f, rect.bottom - sw * 0.5f);
            canvas.drawRoundRect(inner, r, r, rimPaint);
        }

        @Override public void setAlpha(int alpha) {}
        @Override public void setColorFilter(ColorFilter colorFilter) {}
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    private static final class LiquidGlassRecessedTrayDrawable extends Drawable {
        final String tag;
        private final Context ctx;
        private final GboardM3Helper.Palette palette;
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint innerShadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private final RectF inner = new RectF();

        LiquidGlassRecessedTrayDrawable(Context ctx, GboardM3Helper.Palette palette, String tag) {
            this.ctx = ctx;
            this.palette = palette;
            this.tag = tag;
            rimPaint.setStyle(Paint.Style.STROKE);
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.width() <= 0 || b.height() <= 0) return;

            float d = ctx.getResources().getDisplayMetrics().density;
            float pad = 2.0f * d;
            rect.set(b.left + pad, b.top + pad, b.right - pad, b.bottom - pad);
            float r = 28.0f * d;

            int[] trayColors = palette.isAmoled
                    ? new int[]{0xFF0A0C14, 0xFF0E111B}
                    : (palette.isNight
                    ? new int[]{0xFF151928, 0xFF1D2234}
                    : new int[]{0xFFDAD7EB, 0xFFE6E4F3});
            fillPaint.setShader(new LinearGradient(
                    rect.left, rect.top, rect.left, rect.bottom,
                    trayColors[0], trayColors[1], Shader.TileMode.CLAMP));
            canvas.drawRoundRect(rect, r, r, fillPaint);

            inner.set(rect.left + 2f * d, rect.top + 1.5f * d, rect.right - 2f * d, rect.top + 16f * d);
            innerShadowPaint.setShader(new LinearGradient(
                    inner.left, inner.top, inner.left, inner.bottom,
                    palette.isNight ? 0x55000000 : 0x26656E94, 0x00000000, Shader.TileMode.CLAMP));
            canvas.drawRoundRect(inner, r, r, innerShadowPaint);

            float sw = 1.4f * d;
            rimPaint.setStrokeWidth(sw);
            rimPaint.setColor(palette.isNight ? 0x38A8C7FA : 0xD8FFFFFF);
            inner.set(rect.left + sw * 0.5f, rect.top + sw * 0.5f, rect.right - sw * 0.5f, rect.bottom - sw * 0.5f);
            canvas.drawRoundRect(inner, r, r, rimPaint);
        }

        @Override public void setAlpha(int alpha) {}
        @Override public void setColorFilter(ColorFilter colorFilter) {}
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    private static final class LiquidGlassBarOutlineTrackDrawable extends Drawable {
        final String tag;
        private final Context ctx;
        private final GboardM3Helper.Palette palette;
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();

        LiquidGlassBarOutlineTrackDrawable(Context ctx, GboardM3Helper.Palette palette, String tag) {
            this.ctx = ctx;
            this.palette = palette;
            this.tag = tag;
            strokePaint.setStyle(Paint.Style.STROKE);
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.width() <= 0 || b.height() <= 0) return;

            float d = ctx.getResources().getDisplayMetrics().density;
            float sw = 1.75f * d;
            rect.set(b.left + sw, b.top + sw, b.right - sw, b.bottom - sw);
            float r = rect.height() / 2f;

            fillPaint.setColor(palette.isNight ? 0x18FFFFFF : 0x2AFFFFFF);
            canvas.drawRoundRect(rect, r, r, fillPaint);

            strokePaint.setStrokeWidth(sw);
            strokePaint.setColor(palette.isNight ? 0xAA8894B8 : 0xFF565C70);
            canvas.drawRoundRect(rect, r, r, strokePaint);
        }

        @Override public void setAlpha(int alpha) {}
        @Override public void setColorFilter(ColorFilter colorFilter) {}
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    private static final class LiquidGlassCategoryStripDrawable extends Drawable {
        final String tag;
        private final Context ctx;
        private final GboardM3Helper.Palette palette;
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();

        LiquidGlassCategoryStripDrawable(Context ctx, GboardM3Helper.Palette palette, String tag) {
            this.ctx = ctx;
            this.palette = palette;
            this.tag = tag;
            rimPaint.setStyle(Paint.Style.STROKE);
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.width() <= 0 || b.height() <= 0) return;
            float d = ctx.getResources().getDisplayMetrics().density;
            float pad = 2.0f * d;
            rect.set(b.left + pad, b.top + pad, b.right - pad, b.bottom - pad);
            float r = rect.height() / 2f;

            fillPaint.setShader(new LinearGradient(
                    rect.left, rect.top, rect.left, rect.bottom,
                    palette.isAmoled
                            ? new int[]{0xFF0E111A, 0xFF141824}
                            : (palette.isNight
                            ? new int[]{0xFF1E2232, 0xFF262B3E}
                            : new int[]{0xFFE3E1F2, 0xFFEEEDF8}),
                    null, Shader.TileMode.CLAMP));
            canvas.drawRoundRect(rect, r, r, fillPaint);

            rimPaint.setStrokeWidth(1.2f * d);
            rimPaint.setColor(palette.isNight ? 0x35FFFFFF : 0xDEFFFFFF);
            canvas.drawRoundRect(rect, r, r, rimPaint);
        }

        @Override public void setAlpha(int alpha) {}
        @Override public void setColorFilter(ColorFilter colorFilter) {}
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    private static final class LiquidGlassEmojiCategoryOrbDrawable extends Drawable {
        final String tag;
        private final Context ctx;
        private final View container;
        private final GboardM3Helper.Palette palette;
        private final Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint glossPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path clip = new Path();

        LiquidGlassEmojiCategoryOrbDrawable(Context ctx, View container, GboardM3Helper.Palette palette, String tag) {
            this.ctx = ctx;
            this.container = container;
            this.palette = palette;
            this.tag = tag;
            rimPaint.setStyle(Paint.Style.STROKE);
        }

        @Override public boolean isStateful() { return true; }

        @Override
        protected boolean onStateChange(int[] state) {
            invalidateSelf();
            return true;
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.width() <= 0 || b.height() <= 0) return;

            float d = ctx.getResources().getDisplayMetrics().density;
            float cx = b.exactCenterX();
            float cy = b.exactCenterY();
            float radius = (Math.min(b.width(), b.height()) / 2f) - 2.6f * d;
            if (radius <= 2f) return;

            boolean selected = isEmojiCategorySelected(container);
            // Match Emojis.jpg & Flagemoji.png: only the selected tab renders the blue glowing water-drop orb;
            // unselected tabs rest directly inside the unified pearlescent glass strip track.
            if (!selected) {
                return;
            }

            shadowPaint.setColor(palette.isNight ? 0x483E7BFF : 0x3658A0FF);
            canvas.drawCircle(cx, cy + 1.0f * d, radius + 2.2f * d, shadowPaint);
            shadowPaint.setColor(palette.isNight ? 0x242D66E6 : 0x1A4890F5);
            canvas.drawCircle(cx, cy + 1.2f * d, radius + 3.6f * d, shadowPaint);

            int[] body = palette.isNight
                    ? new int[]{0xFF72AEFF, 0xFF3E7BF2, 0xFF285EE0}
                    : new int[]{0xFFE6F3FF, 0xFFB8DAFF, 0xFF9AC6FF};

            fillPaint.setShader(new LinearGradient(
                    cx - radius * 0.65f, cy - radius * 0.8f,
                    cx + radius * 0.7f, cy + radius * 0.9f,
                    body, new float[]{0f, 0.55f, 1f}, Shader.TileMode.CLAMP));
            canvas.drawCircle(cx, cy, radius, fillPaint);

            canvas.save();
            clip.reset();
            clip.addCircle(cx, cy, radius, Path.Direction.CW);
            canvas.clipPath(clip);
            glossPaint.setShader(new RadialGradient(
                    cx - radius * 0.35f, cy - radius * 0.4f, radius * 0.82f,
                    new int[]{palette.isNight ? 0x58FFFFFF : 0x92FFFFFF, 0x00FFFFFF},
                    new float[]{0f, 1f}, Shader.TileMode.CLAMP));
            canvas.drawCircle(cx - radius * 0.22f, cy - radius * 0.3f, radius * 0.8f, glossPaint);
            canvas.restore();

            float sw = 1.35f * d;
            rimPaint.setStrokeWidth(sw);
            int[] rim = palette.isNight
                    ? new int[]{0xF4FFFFFF, 0x584488FF, 0xC8B8D6FF}
                    : new int[]{0xFCFFFFFF, 0x626BA8FF, 0xEEFFFFFF};
            rimPaint.setShader(new LinearGradient(
                    cx - radius, cy - radius, cx + radius, cy + radius,
                    rim, new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP));
            canvas.drawCircle(cx, cy, radius - sw * 0.5f, rimPaint);
        }

        @Override public void setAlpha(int alpha) {}
        @Override public void setColorFilter(ColorFilter colorFilter) {}
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    // =========================================================================
    // Nothing UI Drawables (Vertical-Pill Keys, Red Enter, Red Mic Dot, Capsules)
    // =========================================================================

    private static final class NothingKeycapDrawable extends Drawable {
        final String tag;
        private final Context ctx;
        private final boolean isAction;
        private final boolean isFunctional;
        private final boolean isSpace;
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private boolean pressed;

        NothingKeycapDrawable(Context ctx, boolean isAction, boolean isFunctional, boolean isSpace, String tag) {
            this.ctx = ctx;
            this.isAction = isAction;
            this.isFunctional = isFunctional;
            this.isSpace = isSpace;
            this.tag = tag;
            fillPaint.setStyle(Paint.Style.FILL);
        }

        @Override public boolean isStateful() { return true; }

        @Override
        protected boolean onStateChange(int[] state) {
            boolean p = false;
            for (int s : state) {
                if (s == android.R.attr.state_pressed) { p = true; break; }
            }
            if (pressed != p) {
                pressed = p;
                invalidateSelf();
                return true;
            }
            return false;
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.width() <= 0 || b.height() <= 0) return;
            float d = ctx.getResources().getDisplayMetrics().density;
            float insetX = 2.0f * d;
            float insetY = 2.8f * d;
            rect.set(b.left + insetX, b.top + insetY, b.right - insetX, b.bottom - insetY);
            if (rect.width() <= 4f || rect.height() <= 4f) return;

            float radius = Math.min(rect.width(), rect.height()) * 0.49f;
            int fill;
            if (isAction) {
                fill = pressed ? 0xFFC21B1F : 0xFFE82226;
            } else if (isFunctional && !isSpace) {
                fill = pressed ? 0xFF2D2D33 : 0xFF1A1A1E;
            } else if (isSpace) {
                fill = pressed ? 0xFF29292F : 0xFF151518;
            } else {
                fill = pressed ? 0xFF2A2A30 : 0xFF141416;
            }
            fillPaint.setColor(fill);
            canvas.drawRoundRect(rect, radius, radius, fillPaint);
        }

        @Override public void setAlpha(int alpha) { fillPaint.setAlpha(alpha); }
        @Override public void setColorFilter(ColorFilter colorFilter) {}
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    private static final class NothingToolbarKeyDrawable extends Drawable {
        final String tag;
        private final Context ctx;
        private final boolean isMic;
        private final boolean hasBorder;
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint dotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private boolean pressed;

        NothingToolbarKeyDrawable(Context ctx, boolean isMic, boolean hasBorder, String tag) {
            this.ctx = ctx;
            this.isMic = isMic;
            this.hasBorder = hasBorder;
            this.tag = tag;
            fillPaint.setStyle(Paint.Style.FILL);
            strokePaint.setStyle(Paint.Style.STROKE);
            dotPaint.setStyle(Paint.Style.FILL);
            dotPaint.setColor(0xFFE82226);
        }

        @Override public boolean isStateful() { return true; }

        @Override
        protected boolean onStateChange(int[] state) {
            boolean p = false;
            for (int s : state) {
                if (s == android.R.attr.state_pressed) { p = true; break; }
            }
            if (pressed != p) {
                pressed = p;
                invalidateSelf();
                return true;
            }
            return false;
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.width() <= 0 || b.height() <= 0) return;
            float d = ctx.getResources().getDisplayMetrics().density;
            float side = Math.min(b.width(), b.height()) - 6f * d;
            if (side <= 8f) return;
            float cx = b.exactCenterX();
            float cy = b.exactCenterY();
            rect.set(cx - side / 2f, cy - side / 2f, cx + side / 2f, cy + side / 2f);
            float radius = Math.min(13f * d, side * 0.34f);

            fillPaint.setColor(pressed ? 0xFF28282E : 0xFF141416);
            canvas.drawRoundRect(rect, radius, radius, fillPaint);

            if (hasBorder) {
                strokePaint.setStrokeWidth(1.0f * d);
                strokePaint.setColor(0xFF323238);
                canvas.drawRoundRect(rect, radius, radius, strokePaint);
            }
            if (isMic) {
                float dotR = 2.8f * d;
                canvas.drawCircle(rect.right - 5.2f * d, rect.top + 5.2f * d, dotR, dotPaint);
            }
        }

        @Override public void setAlpha(int alpha) { fillPaint.setAlpha(alpha); }
        @Override public void setColorFilter(ColorFilter colorFilter) {}
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    private static final class NothingAccessPointPillDrawable extends Drawable {
        final String tag;
        private final Context ctx;
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private boolean pressed;

        NothingAccessPointPillDrawable(Context ctx, String tag) {
            this.ctx = ctx;
            this.tag = tag;
            fillPaint.setStyle(Paint.Style.FILL);
            strokePaint.setStyle(Paint.Style.STROKE);
        }

        @Override public boolean isStateful() { return true; }

        @Override
        protected boolean onStateChange(int[] state) {
            boolean p = false;
            for (int s : state) {
                if (s == android.R.attr.state_pressed) { p = true; break; }
            }
            if (pressed != p) {
                pressed = p;
                invalidateSelf();
                return true;
            }
            return false;
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.width() <= 0 || b.height() <= 0) return;
            float d = ctx.getResources().getDisplayMetrics().density;
            float pad = 1.6f * d;
            rect.set(b.left + pad, b.top + pad, b.right - pad, b.bottom - pad);
            if (rect.width() <= 8f || rect.height() <= 8f) return;
            float r = rect.height() / 2f;

            fillPaint.setColor(pressed ? 0xFF28282E : 0xFF17171A);
            canvas.drawRoundRect(rect, r, r, fillPaint);

            strokePaint.setStrokeWidth(1.05f * d);
            strokePaint.setColor(0xFF3A3A40);
            canvas.drawRoundRect(rect, r, r, strokePaint);
        }

        @Override public void setAlpha(int alpha) { fillPaint.setAlpha(alpha); }
        @Override public void setColorFilter(ColorFilter colorFilter) {}
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    private static final class NothingCapsuleDrawable extends Drawable {
        final String tag;
        private final Context ctx;
        private final boolean hasStrongBorder;
        private final boolean selected;
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private boolean pressed;

        NothingCapsuleDrawable(Context ctx, boolean hasStrongBorder, boolean selected, String tag) {
            this.ctx = ctx;
            this.hasStrongBorder = hasStrongBorder;
            this.selected = selected;
            this.tag = tag;
            fillPaint.setStyle(Paint.Style.FILL);
            strokePaint.setStyle(Paint.Style.STROKE);
        }

        @Override public boolean isStateful() { return true; }

        @Override
        protected boolean onStateChange(int[] state) {
            boolean p = false;
            for (int s : state) {
                if (s == android.R.attr.state_pressed) { p = true; break; }
            }
            if (pressed != p) {
                pressed = p;
                invalidateSelf();
                return true;
            }
            return false;
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.width() <= 0 || b.height() <= 0) return;
            float d = ctx.getResources().getDisplayMetrics().density;
            float pad = 2.0f * d;
            rect.set(b.left + pad, b.top + pad, b.right - pad, b.bottom - pad);
            if (rect.width() <= 4f || rect.height() <= 4f) return;
            float r = rect.height() / 2f;

            if (selected) {
                fillPaint.setColor(pressed ? 0xFFC21B1F : 0xFFE82226);
                canvas.drawRoundRect(rect, r, r, fillPaint);
            } else {
                fillPaint.setColor(pressed ? 0xFF28282E : 0xFF141416);
                canvas.drawRoundRect(rect, r, r, fillPaint);
                strokePaint.setStrokeWidth((hasStrongBorder ? 1.3f : 1.0f) * d);
                strokePaint.setColor(hasStrongBorder ? 0xFF6E6E76 : 0xFF34343A);
                canvas.drawRoundRect(rect, r, r, strokePaint);
            }
        }

        @Override public void setAlpha(int alpha) { fillPaint.setAlpha(alpha); }
        @Override public void setColorFilter(ColorFilter colorFilter) {}
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    // =========================================================================
    // 7. Custom Glassmorphism Keyboard Drawables (Dark & Light Monet Glass)
    // =========================================================================

    private static final class GlassmorphismBlurredBackdropDrawable extends LayerDrawable {
        final String tag;

        GlassmorphismBlurredBackdropDrawable(Drawable blurLayer, Drawable overlayLayer, String tag) {
            super(new Drawable[]{blurLayer, overlayLayer});
            this.tag = tag;
        }
    }

    private static final class GlassmorphismBackdropDrawable extends Drawable {
        final String tag;
        private final Context ctx;
        private final GboardM3Helper.Palette palette;
        private final boolean richFallback;
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path shapePath = new Path();
        private final RectF rect = new RectF();

        GlassmorphismBackdropDrawable(Context ctx, GboardM3Helper.Palette palette, String tag, boolean richFallback) {
            this.ctx = ctx;
            this.palette = palette;
            this.tag = tag;
            this.richFallback = richFallback;
            fillPaint.setStyle(Paint.Style.FILL);
            rimPaint.setStyle(Paint.Style.STROKE);
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.width() <= 0 || b.height() <= 0) return;
            float d = ctx.getResources().getDisplayMetrics().density;
            float r = 24f * d;
            rect.set(b.left, b.top, b.right, b.bottom);

            shapePath.reset();
            shapePath.addRoundRect(rect, new float[]{r, r, r, r, 0f, 0f, 0f, 0f}, Path.Direction.CW);
            fillPaint.setColor(computeGlassmorphismSurfaceTint(palette, richFallback));
            canvas.drawPath(shapePath, fillPaint);

            float sw = 1.0f * d;
            float half = sw * 0.5f;
            rimPaint.setStrokeWidth(sw);
            rimPaint.setShader(new LinearGradient(
                    rect.left, rect.top, rect.left, rect.top + 56f * d,
                    palette.isNight
                            ? new int[]{0x3CFFFFFF, 0x16FFFFFF, 0x00FFFFFF}
                            : new int[]{0x90FFFFFF, 0x38FFFFFF, 0x00FFFFFF},
                    new float[]{0f, 0.45f, 1f}, Shader.TileMode.CLAMP));
            RectF rimBounds = new RectF(rect.left + half, rect.top + half, rect.right - half, rect.bottom);
            shapePath.reset();
            shapePath.addRoundRect(rimBounds, new float[]{r, r, r, r, 0f, 0f, 0f, 0f}, Path.Direction.CW);
            canvas.drawPath(shapePath, rimPaint);
        }

        @Override public void setAlpha(int alpha) { fillPaint.setAlpha(alpha); }
        @Override public void setColorFilter(ColorFilter colorFilter) {}
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    private static final class GlassmorphismKeycapDrawable extends Drawable {
        final String tag;
        private final Context ctx;
        private final GboardM3Helper.Palette palette;
        private final boolean isAccentMod;
        private final boolean isAction;
        private final boolean isSpace;
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private final RectF rimRect = new RectF();
        private boolean pressed;

        GlassmorphismKeycapDrawable(Context ctx, GboardM3Helper.Palette palette,
                                    boolean isAccentMod, boolean isAction, boolean isSpace, String tag) {
            this.ctx = ctx;
            this.palette = palette;
            this.isAccentMod = isAccentMod;
            this.isAction = isAction;
            this.isSpace = isSpace;
            this.tag = tag;
            fillPaint.setStyle(Paint.Style.FILL);
            rimPaint.setStyle(Paint.Style.STROKE);
        }

        @Override public boolean isStateful() { return true; }

        @Override
        protected boolean onStateChange(int[] state) {
            boolean p = false;
            for (int s : state) {
                if (s == android.R.attr.state_pressed) { p = true; break; }
            }
            if (pressed != p) {
                pressed = p;
                invalidateSelf();
                return true;
            }
            return false;
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.width() <= 0 || b.height() <= 0) return;
            float d = ctx.getResources().getDisplayMetrics().density;
            float insetX = isSpace ? (2.0f * d) : (isAccentMod ? (1.4f * d) : (1.7f * d));
            float insetTop = isSpace ? (1.0f * d) : (isAccentMod ? (0.8f * d) : (0.5f * d));
            float insetBot = isSpace ? (2.0f * d) : (isAccentMod ? (1.9f * d) : (2.1f * d));
            rect.set(b.left + insetX, b.top + insetTop, b.right - insetX, b.bottom - insetBot);
            if (rect.width() <= 4f || rect.height() <= 4f) return;

            float radius = (isAccentMod || isSpace)
                    ? (Math.min(rect.width(), rect.height()) * 0.50f)
                    : (Math.min(rect.width(), rect.height()) * 0.48f);

            boolean night = palette != null && palette.isNight;
            int rawAccent = palette != null ? palette.accent : (night ? 0xFF9BE800 : 0xFF4F8A10);
            int[] bodyColors;
            int[] rimColors;

            if (night) {
                if (isAccentMod) {
                    int forestSage = GboardM3Helper.blendColor(0xFF2D4927, rawAccent, 0.10f);
                    float aTop = pressed ? 0.88f : (isAction ? 0.78f : 0.74f);
                    float aMid = Math.max(0.45f, aTop - 0.08f);
                    float aBot = Math.max(0.50f, aTop - 0.04f);
                    bodyColors = new int[]{
                            GboardM3Helper.blendAlpha(forestSage, aTop),
                            GboardM3Helper.blendAlpha(forestSage, aMid),
                            GboardM3Helper.blendAlpha(forestSage, aBot)
                    };
                    rimColors = new int[]{0x56C8DFBC, 0x32B8D0AC, 0x26ACC4A0, 0x30B4CCA8, 0x42C0D8B4};
                } else {
                    bodyColors = pressed
                            ? new int[]{0x64545A51, 0x524A5047, 0x584E544B}
                            : new int[]{0x4042483F, 0x34383E35, 0x383C4239};
                    rimColors = new int[]{0x5CFFFFFF, 0x36FFFFFF, 0x2AFFFFFF, 0x32FFFFFF, 0x48FFFFFF};
                }
            } else {
                if (isAccentMod) {
                    int lightSage = GboardM3Helper.blendColor(0xFFA2C49C, rawAccent, 0.14f);
                    float aTop = pressed ? 0.82f : (isAction ? 0.70f : 0.64f);
                    float aMid = Math.max(0.40f, aTop - 0.08f);
                    float aBot = Math.max(0.44f, aTop - 0.04f);
                    bodyColors = new int[]{
                            GboardM3Helper.blendAlpha(lightSage, aTop),
                            GboardM3Helper.blendAlpha(lightSage, aMid),
                            GboardM3Helper.blendAlpha(lightSage, aBot)
                    };
                    rimColors = new int[]{0xD8FFFFFF, 0x54FFFFFF, 0x24FFFFFF, 0x48FFFFFF, 0xA8FFFFFF};
                } else {
                    bodyColors = pressed
                            ? new int[]{0xA8FFFFFF, 0x8CFFFFFF, 0x9CFFFFFF}
                            : new int[]{0x7AFFFFFF, 0x5EFFFFFF, 0x6CFFFFFF};
                    rimColors = new int[]{0xE8FFFFFF, 0x68FFFFFF, 0x2CFFFFFF, 0x58FFFFFF, 0xC4FFFFFF};
                }
            }

            float cx = rect.centerX();
            fillPaint.setShader(new LinearGradient(
                    cx, rect.top, cx, rect.bottom,
                    bodyColors, new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP));
            canvas.drawRoundRect(rect, radius, radius, fillPaint);

            float sw = 0.95f * d;
            rimPaint.setStrokeWidth(sw);
            rimRect.set(rect.left + sw * 0.5f, rect.top + sw * 0.5f,
                    rect.right - sw * 0.5f, rect.bottom - sw * 0.5f);
            rimPaint.setShader(new LinearGradient(
                    cx, rimRect.top, cx, rimRect.bottom,
                    rimColors, new float[]{0f, 0.22f, 0.50f, 0.78f, 1f}, Shader.TileMode.CLAMP));
            canvas.drawRoundRect(rimRect, radius, radius, rimPaint);
        }

        @Override public void setAlpha(int alpha) {}
        @Override public void setColorFilter(ColorFilter colorFilter) {}
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    private static final class GlassmorphismToolbarSunburstDrawable extends Drawable {
        final String tag;
        private final Context ctx;
        private final GboardM3Helper.Palette palette;
        private final boolean squircle;
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final RectF rect = new RectF();
        private boolean pressed;

        GlassmorphismToolbarSunburstDrawable(Context ctx, GboardM3Helper.Palette palette, boolean squircle, String tag) {
            this.ctx = ctx;
            this.palette = palette;
            this.squircle = squircle;
            this.tag = tag;
            fillPaint.setStyle(Paint.Style.FILL);
            rimPaint.setStyle(Paint.Style.STROKE);
        }

        @Override public boolean isStateful() { return true; }

        @Override
        protected boolean onStateChange(int[] state) {
            boolean p = false;
            for (int s : state) {
                if (s == android.R.attr.state_pressed) { p = true; break; }
            }
            if (pressed != p) {
                pressed = p;
                invalidateSelf();
                return true;
            }
            return false;
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.width() <= 0 || b.height() <= 0) return;
            float d = ctx.getResources().getDisplayMetrics().density;
            float cx = b.exactCenterX();
            float cy = b.exactCenterY();
            boolean night = palette != null && palette.isNight;
            int rawAccent = palette != null ? palette.accent : (night ? 0xFF9BE800 : 0xFF4F8A10);
            int baseColor = night
                    ? GboardM3Helper.blendColor(0xFF2B4625, rawAccent, 0.10f)
                    : GboardM3Helper.blendColor(0xFFA2C49C, rawAccent, 0.14f);
            float alpha = night ? (pressed ? 0.92f : 0.82f) : (pressed ? 0.82f : 0.72f);
            fillPaint.setColor(GboardM3Helper.blendAlpha(baseColor, alpha));
            rimPaint.setStrokeWidth(0.80f * d);
            rimPaint.setShader(new LinearGradient(
                    cx, b.top, cx, b.bottom,
                    night ? new int[]{0x38C8DFBC, 0x20B4CCA8, 0x2CC0D8B4}
                          : new int[]{0x88FFFFFF, 0x24FFFFFF, 0x54FFFFFF},
                    new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP));

            if (squircle) {
                float side = Math.min(b.width(), b.height()) - 5.2f * d;
                if (side <= 6f) return;
                rect.set(cx - side * 0.5f, cy - side * 0.5f, cx + side * 0.5f, cy + side * 0.5f);
                float cr = 12f * d;
                canvas.drawRoundRect(rect, cr, cr, fillPaint);
                canvas.drawRoundRect(rect, cr, cr, rimPaint);
                return;
            }

            float rBase = (Math.min(b.width(), b.height()) * 0.5f) - 2.6f * d;
            if (rBase <= 4f) return;

            path.reset();
            int steps = 72;
            for (int i = 0; i < steps; i++) {
                double ang = (2.0 * Math.PI * i) / steps;
                float r = rBase * (1.0f + 0.055f * (float) Math.cos(12.0 * ang));
                float px = cx + r * (float) Math.cos(ang);
                float py = cy + r * (float) Math.sin(ang);
                if (i == 0) path.moveTo(px, py);
                else path.lineTo(px, py);
            }
            path.close();

            canvas.drawPath(path, fillPaint);
            canvas.drawPath(path, rimPaint);
        }

        @Override public void setAlpha(int alpha) {}
        @Override public void setColorFilter(ColorFilter colorFilter) {}
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    private static final class GlassmorphismAccessPointPillDrawable extends Drawable {
        final String tag;
        private final Context ctx;
        private final GboardM3Helper.Palette palette;
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private boolean pressed;

        GlassmorphismAccessPointPillDrawable(Context ctx, GboardM3Helper.Palette palette, String tag) {
            this.ctx = ctx;
            this.palette = palette;
            this.tag = tag;
            fillPaint.setStyle(Paint.Style.FILL);
            rimPaint.setStyle(Paint.Style.STROKE);
        }

        @Override public boolean isStateful() { return true; }

        @Override
        protected boolean onStateChange(int[] state) {
            boolean p = false;
            for (int s : state) {
                if (s == android.R.attr.state_pressed) { p = true; break; }
            }
            if (pressed != p) {
                pressed = p;
                invalidateSelf();
                return true;
            }
            return false;
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.width() <= 0 || b.height() <= 0) return;
            float d = ctx.getResources().getDisplayMetrics().density;
            float pad = 1.8f * d;
            rect.set(b.left + pad, b.top + pad, b.right - pad, b.bottom - pad);
            if (rect.width() <= 8f || rect.height() <= 8f) return;
            float r = rect.height() * 0.5f;
            boolean night = palette != null && palette.isNight;

            float cx = rect.centerX();
            fillPaint.setShader(new LinearGradient(
                    cx, rect.top, cx, rect.bottom,
                    night ? (pressed ? new int[]{0x584E544B, 0x4842483F, 0x4E464C43}
                                     : new int[]{0x3A3E443B, 0x2E343A31, 0x34383E35})
                          : (pressed ? new int[]{0xA8FFFFFF, 0x8CFFFFFF, 0x9CFFFFFF}
                                     : new int[]{0x7AFFFFFF, 0x5EFFFFFF, 0x6CFFFFFF}),
                    new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP));
            canvas.drawRoundRect(rect, r, r, fillPaint);

            float sw = 1.0f * d;
            rimPaint.setStrokeWidth(sw);
            RectF rimR = new RectF(rect.left + sw * 0.5f, rect.top + sw * 0.5f,
                    rect.right - sw * 0.5f, rect.bottom - sw * 0.5f);
            rimPaint.setShader(new LinearGradient(
                    cx, rimR.top, cx, rimR.bottom,
                    night ? new int[]{0x58FFFFFF, 0x36FFFFFF, 0x2CFFFFFF, 0x32FFFFFF, 0x48FFFFFF}
                          : new int[]{0xE8FFFFFF, 0x68FFFFFF, 0x2CFFFFFF, 0x58FFFFFF, 0xC4FFFFFF},
                    new float[]{0f, 0.22f, 0.50f, 0.78f, 1f}, Shader.TileMode.CLAMP));
            canvas.drawRoundRect(rimR, r, r, rimPaint);
        }

        @Override public void setAlpha(int alpha) {}
        @Override public void setColorFilter(ColorFilter colorFilter) {}
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    private static final class GlassmorphismCapsuleDrawable extends Drawable {
        final String tag;
        private final Context ctx;
        private final GboardM3Helper.Palette palette;
        private final boolean hasStrongBorder;
        private final boolean selected;
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private boolean pressed;

        GlassmorphismCapsuleDrawable(Context ctx, GboardM3Helper.Palette palette,
                                     boolean hasStrongBorder, boolean selected, String tag) {
            this.ctx = ctx;
            this.palette = palette;
            this.hasStrongBorder = hasStrongBorder;
            this.selected = selected;
            this.tag = tag;
            fillPaint.setStyle(Paint.Style.FILL);
            rimPaint.setStyle(Paint.Style.STROKE);
        }

        @Override public boolean isStateful() { return true; }

        @Override
        protected boolean onStateChange(int[] state) {
            boolean p = false;
            for (int s : state) {
                if (s == android.R.attr.state_pressed) { p = true; break; }
            }
            if (pressed != p) {
                pressed = p;
                invalidateSelf();
                return true;
            }
            return false;
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.width() <= 0 || b.height() <= 0) return;
            float d = ctx.getResources().getDisplayMetrics().density;
            float pad = 2.0f * d;
            rect.set(b.left + pad, b.top + pad, b.right - pad, b.bottom - pad);
            if (rect.width() <= 4f || rect.height() <= 4f) return;
            float r = rect.height() * 0.5f;
            boolean night = palette != null && palette.isNight;

            if (selected) {
                int rawAcc = palette != null ? palette.accent : (night ? 0xFF9BE800 : 0xFF4F8A10);
                int sage = night
                        ? GboardM3Helper.blendColor(0xFF2B4624, rawAcc, 0.14f)
                        : GboardM3Helper.blendColor(0xFF9EC098, rawAcc, 0.16f);
                fillPaint.setShader(null);
                fillPaint.setColor(GboardM3Helper.blendAlpha(sage, pressed ? 0.74f : 0.56f));
                canvas.drawRoundRect(rect, r, r, fillPaint);
            } else {
                float cx = rect.centerX();
                fillPaint.setShader(new LinearGradient(
                        cx, rect.top, cx, rect.bottom,
                        night ? (pressed ? new int[]{0x584E544B, 0x4842483F, 0x4E464C43}
                                         : (hasStrongBorder ? new int[]{0x2C30362D, 0x22262C24, 0x262A3028}
                                                            : new int[]{0x3A3E443B, 0x2E343A31, 0x34383E35}))
                              : (pressed ? new int[]{0xA8FFFFFF, 0x8CFFFFFF, 0x9CFFFFFF}
                                         : new int[]{0x7AFFFFFF, 0x5EFFFFFF, 0x6CFFFFFF}),
                        new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP));
                canvas.drawRoundRect(rect, r, r, fillPaint);
                float sw = (hasStrongBorder ? 1.1f : 1.0f) * d;
                rimPaint.setStrokeWidth(sw);
                RectF rimR = new RectF(rect.left + sw * 0.5f, rect.top + sw * 0.5f,
                        rect.right - sw * 0.5f, rect.bottom - sw * 0.5f);
                rimPaint.setShader(new LinearGradient(
                        cx, rimR.top, cx, rimR.bottom,
                        night ? (hasStrongBorder
                                    ? new int[]{0x84FFFFFF, 0x5CFFFFFF, 0x52FFFFFF, 0x5AFFFFFF, 0x70FFFFFF}
                                    : new int[]{0x58FFFFFF, 0x36FFFFFF, 0x2CFFFFFF, 0x32FFFFFF, 0x48FFFFFF})
                              : new int[]{0xE8FFFFFF, 0x68FFFFFF, 0x2CFFFFFF, 0x58FFFFFF, 0xC4FFFFFF},
                        new float[]{0f, 0.22f, 0.50f, 0.78f, 1f}, Shader.TileMode.CLAMP));
                canvas.drawRoundRect(rimR, r, r, rimPaint);
            }
        }

        @Override public void setAlpha(int alpha) {}
        @Override public void setColorFilter(ColorFilter colorFilter) {}
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}
