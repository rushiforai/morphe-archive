package dev.custom.gboardpatches.ui;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.PorterDuff;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.DrawableWrapper;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

import dev.custom.gboardpatches.ui.frostedglass.GboardFrostedGlassRuntime;

/**
 * Runtime controller for Encarnian Custom Keyboard Colors.
 *
 * Works at two coordinated layers:
 * 1. Native Gboard style-sheet engine ({@code StylePropertyManager.b(String, List)List}):
 *    Provides press-aware {@link ColorStateList} overrides for background/key surfaces and
 *    key text/icons so Gboard builds native drawables with zero theme or Frosted Glass conflicts.
 * 2. Live cached-view sync (via coalesced {@code View.post()} from {@code KeyboardHolder.onMeasure}):
 *    Immediately reflects color picker changes (and resets back to theme) on already-inflated
 *    keyboard views — including inside "Try keyboard" and underneath Frosted Glass — while
 *    preserving Frosted Glass alpha on every surface and keycap drawable.
 */
public final class CustomColorsRuntime {

    private static volatile int sConfigGeneration = 1;
    private static volatile long sLastPrefCheckMs = 0L;

    private static volatile boolean sEnabled = false;
    private static volatile int sColorBg = 0;
    private static volatile int sColorHeader = 0;
    private static volatile int sColorKey = 0;
    private static volatile int sColorModifier = 0;
    private static volatile int sColorSpacebar = 0;
    private static volatile int sColorAction = 0;
    private static volatile int sColorText = 0;
    private static volatile int sColorActionText = 0;

    private static final WeakHashMap<View, Boolean> PENDING_LIVE = new WeakHashMap<>();
    private static final WeakHashMap<View, Integer> LAST_LIVE_GEN = new WeakHashMap<>();

    // Saved stock originals for live reset/disable without needing a Gboard restart
    private static final WeakHashMap<GradientDrawable, ColorStateList> ORIG_GD_COLORS = new WeakHashMap<>();
    private static final WeakHashMap<ColorDrawable, Integer> ORIG_CD_RGB = new WeakHashMap<>();
    private static final WeakHashMap<Drawable, ColorStateList> ORIG_WRAPPER_CSL = new WeakHashMap<>();
    private static final WeakHashMap<TextView, ColorStateList> ORIG_TV_COLORS = new WeakHashMap<>();
    private static final WeakHashMap<ImageView, ColorFilter> ORIG_IV_FILTERS = new WeakHashMap<>();
    private static volatile boolean sHasLiveOverrides = false;

    // Reflection caches for Gboard's internal keytop wrappers (e.g., TranslucentKeytopDrawable / Material3 keycaps / Lrtm)
    private static final Map<Class<?>, KeyDrawableMeta> KEY_DRAWABLE_CACHE = new ConcurrentHashMap<>();

    private static final class KeyDrawableMeta {
        final Field gradientField;      // e.g. Lrtk.b or Lrvi.a (GradientDrawable)
        final Field cslField;           // e.g. Lrtm.a (ColorStateList tint wrapper)
        final Field dirtyBoolField;     // e.g. Lrvi.h or Lrtk.j
        KeyDrawableMeta(Field gradientField, Field cslField, Field dirtyBoolField) {
            this.gradientField = gradientField;
            this.cslField = cslField;
            this.dirtyBoolField = dirtyBoolField;
        }
    }

    private CustomColorsRuntime() {}

    public static void invalidateCache() {
        sLastPrefCheckMs = 0L;
        sConfigGeneration++;
    }

    private static void refreshPrefsIfNeeded(Context ctx) {
        long now = SystemClock.uptimeMillis();
        if (sLastPrefCheckMs != 0L && (now - sLastPrefCheckMs) < 400L) {
            return;
        }
        if (ctx != null) {
            GlideTrailPreferences.rememberContext(ctx);
        } else {
            ctx = GlideTrailPreferences.resolveProcessContext();
        }
        if (ctx == null) return;
        sLastPrefCheckMs = now;
        try {
            boolean en = GlideTrailPreferences.getPrefBoolean(ctx, GlideTrailPreferences.PREF_COLORS_ENABLED, false);
            int bg = GlideTrailPreferences.getPrefInt(ctx, GlideTrailPreferences.PREF_COLOR_BG, 0);
            int hdr = GlideTrailPreferences.getPrefInt(ctx, GlideTrailPreferences.PREF_COLOR_HEADER, 0);
            int key = GlideTrailPreferences.getPrefInt(ctx, GlideTrailPreferences.PREF_COLOR_KEY, 0);
            int mod = GlideTrailPreferences.getPrefInt(ctx, GlideTrailPreferences.PREF_COLOR_MODIFIER, 0);
            int spc = GlideTrailPreferences.getPrefInt(ctx, GlideTrailPreferences.PREF_COLOR_SPACEBAR, 0);
            int act = GlideTrailPreferences.getPrefInt(ctx, GlideTrailPreferences.PREF_COLOR_ACTION, 0);
            int txt = GlideTrailPreferences.getPrefInt(ctx, GlideTrailPreferences.PREF_COLOR_TEXT, 0);
            int actTxt = GlideTrailPreferences.getPrefInt(ctx, GlideTrailPreferences.PREF_COLOR_ACTION_TEXT, 0);

            if (en != sEnabled || bg != sColorBg || hdr != sColorHeader || key != sColorKey
                || mod != sColorModifier || spc != sColorSpacebar || act != sColorAction
                || txt != sColorText || actTxt != sColorActionText) {
                sEnabled = en;
                sColorBg = bg;
                sColorHeader = hdr;
                sColorKey = key;
                sColorModifier = mod;
                sColorSpacebar = spc;
                sColorAction = act;
                sColorText = txt;
                sColorActionText = actTxt;
                sConfigGeneration++;
            }
        } catch (Throwable ignored) {}
    }

    public static boolean hasSeparateHeaderColor(Context ctx) {
        try {
            refreshPrefsIfNeeded(ctx);
            return sEnabled && sColorHeader != 0 && sColorHeader != sColorBg;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static int getEffectiveBackgroundColor(Context ctx) {
        try {
            refreshPrefsIfNeeded(ctx);
            return sEnabled ? sColorBg : 0;
        } catch (Throwable ignored) {
            return 0;
        }
    }

    /**
     * Hooked from StylePropertyManager.b(String selector, List ancestors)List.
     *
     * @return {@code ColorStateList[2]} where {@code [0]} is background override (or null)
     *         and {@code [1]} is foreground/text/icon override (or null), or {@code null} when
     *         no override applies to this selector.
     */
    public static ColorStateList[] resolveColorOverrides(String selector, List<?> ancestors) {
        try {
            if (selector == null || selector.length() == 0) return null;
            refreshPrefsIfNeeded(null);
            if (!sEnabled) return null;
            if (sColorBg == 0 && sColorHeader == 0 && sColorKey == 0 && sColorModifier == 0
                && sColorSpacebar == 0 && sColorAction == 0 && sColorText == 0 && sColorActionText == 0) {
                return null;
            }

            boolean ancestorAction = hasAncestorToken(ancestors, ".for-action-key");
            boolean ancestorModifier = hasAncestorToken(ancestors, ".for-modifier-key")
                || hasAncestorToken(ancestors, ".for-capslock-key")
                || hasAncestorToken(ancestors, ".dark");

            int bg = resolveBgColor(selector, ancestorAction, ancestorModifier);
            int fg = resolveFgColor(selector, ancestorAction);

            if (bg == 0 && fg == 0) return null;

            ColorStateList bgCsl = null;
            if (bg != 0) {
                boolean isKey = isKeySelector(selector);
                bgCsl = isKey ? makePressAwareColorStateList(bg) : ColorStateList.valueOf(bg);
            }
            ColorStateList fgCsl = (fg != 0) ? ColorStateList.valueOf(fg) : null;
            return new ColorStateList[] { bgCsl, fgCsl };
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static boolean isKeySelector(String selector) {
        return selector.startsWith(".keytop")
            || selector.startsWith(".space_bar")
            || selector.startsWith(".background-icon.for-action-key");
    }

    private static int resolveBgColor(String sel, boolean ancestorAction, boolean ancestorModifier) {
        if (!sEnabled) return 0;

        // 1. Keyboard surfaces
        if (sel.equals(".keyboard-header-area") || sel.startsWith(".keyboard-header-area.") || sel.contains(".keyboard-header-area")) {
            return (sColorHeader != 0) ? sColorHeader : sColorBg;
        }
        if (sel.equals(".keyboard-base-area") || sel.startsWith(".keyboard-base-area.")
            || sel.equals(".keyboard-body-area") || sel.startsWith(".keyboard-body-area.")
            || sel.equals(".candidates-area") || sel.startsWith(".candidates-area.")
            || sel.equals(".navbar.for-expression-footer") || sel.startsWith(".navbar.for-expression-footer.")) {
            return sColorBg;
        }

        // 2. Action / Enter key background
        if (sel.equals(".background-icon.for-action-key") || sel.startsWith(".background-icon.for-action-key.")) {
            return sColorAction;
        }
        if (sel.startsWith(".keytop") && (sel.contains(".for-action-key") || ancestorAction)) {
            return sColorAction;
        }

        // 3. Spacebar
        if (sel.equals(".space_bar") || sel.startsWith(".space_bar.")
            || (sel.startsWith(".keytop") && sel.contains(".for-space-bar"))) {
            return (sColorSpacebar != 0) ? sColorSpacebar : sColorKey;
        }

        // 4. Modifier / function keys (Shift, Backspace, Symbols, CapsLock, Bottom row modifiers)
        if (sel.equals(".keytop") || sel.startsWith(".keytop.")) {
            if (sel.contains(".for-candidate-key")) {
                return 0;
            }
            boolean isMod = ancestorModifier
                || sel.contains(".dark")
                || sel.contains(".for-modifier-key")
                || sel.contains(".for-capslock-key")
                || sel.contains(".for-bottom-key")
                || sel.contains(".for-candidates-expansion-key");
            if (isMod) {
                return (sColorModifier != 0) ? sColorModifier : sColorKey;
            }
            return sColorKey;
        }

        return 0;
    }

    private static int resolveFgColor(String sel, boolean ancestorAction) {
        if (!sEnabled) return 0;
        if (sel.equals(".label") || sel.startsWith(".label.")
            || sel.equals(".icon") || sel.startsWith(".icon.")) {
            if (sel.contains(".for-action-key") || ancestorAction) {
                return (sColorActionText != 0) ? sColorActionText : sColorText;
            }
            return sColorText;
        }
        return 0;
    }

    /**
     * Builds a 2-state ColorStateList with subtle brightness shift when pressed so custom key
     * colors retain crisp tactile press feedback even on themes without ripple layers.
     */
    private static ColorStateList makePressAwareColorStateList(int color) {
        float[] hsv = new float[3];
        Color.colorToHSV(color, hsv);
        if (hsv[2] > 0.55f) {
            hsv[2] = Math.max(0.0f, hsv[2] - 0.12f);
        } else {
            hsv[2] = Math.min(1.0f, hsv[2] + 0.14f);
        }
        int pressed = Color.HSVToColor(Color.alpha(color), hsv);
        return new ColorStateList(
            new int[][] {
                new int[] { android.R.attr.state_pressed },
                new int[0]
            },
            new int[] { pressed, color }
        );
    }

    private static boolean hasAncestorToken(List<?> ancestors, String token) {
        if (ancestors == null || ancestors.isEmpty()) return false;
        int n = ancestors.size();
        for (int i = 0; i < n; i++) {
            Object item = ancestors.get(i);
            if (item instanceof String && ((String) item).contains(token)) {
                return true;
            }
        }
        return false;
    }

    // =========================================================================
    // Live View-Tree Color Sync (so Try Keyboard updates immediately on color pick/reset)
    // =========================================================================

    /**
     * Hooked onto KeyboardHolder.onMeasure(II)V — strictly READ-ONLY during onMeasure().
     * Schedules a single coalesced View.post() pass when configuration generation has changed
     * (either applying custom colors or restoring stock theme colors if disabled/reset).
     */
    public static void onKeyboardMeasure(final View keyboardHolder) {
        if (keyboardHolder == null) return;
        try {
            final Context ctx = keyboardHolder.getContext();
            refreshPrefsIfNeeded(ctx);
            if (!sEnabled && !sHasLiveOverrides) return;

            final View root = RoundedPanelRuntime.findRoundedOutlineContainer(keyboardHolder);
            final View targetRoot = (root != null) ? root : keyboardHolder;
            final int gen = sConfigGeneration;

            synchronized (LAST_LIVE_GEN) {
                Integer prev = LAST_LIVE_GEN.get(targetRoot);
                if (prev != null && prev == gen) {
                    return;
                }
            }

            synchronized (PENDING_LIVE) {
                if (Boolean.TRUE.equals(PENDING_LIVE.get(targetRoot))) {
                    return;
                }
                PENDING_LIVE.put(targetRoot, Boolean.TRUE);
            }

            boolean posted = false;
            try {
                posted = targetRoot.post(new Runnable() {
                    @Override
                    public void run() {
                        synchronized (PENDING_LIVE) {
                            PENDING_LIVE.remove(targetRoot);
                        }
                        try {
                            refreshPrefsIfNeeded(ctx);
                            synchronized (LAST_LIVE_GEN) {
                                LAST_LIVE_GEN.put(targetRoot, sConfigGeneration);
                            }
                            if (sEnabled || sHasLiveOverrides) {
                                boolean touched = applyLiveRecursive(targetRoot, false, false, 0);
                                if (touched) {
                                    targetRoot.invalidate();
                                    // Keep Seamless Nav Bar and MarginTint in sync with custom bg color
                                    GboardFrostedGlassRuntime.invalidateSettings();
                                }
                            }
                        } catch (Throwable ignored) {}
                    }
                });
            } catch (Throwable ignored) {}
            if (!posted) {
                synchronized (PENDING_LIVE) {
                    PENDING_LIVE.remove(targetRoot);
                }
            }
        } catch (Throwable ignored) {}
    }

    private static boolean applyLiveRecursive(View view, boolean ancestorAction, boolean ancestorModifier, int depth) {
        if (view == null || depth > 14) return false;
        boolean changed = false;
        boolean curAction = ancestorAction;
        boolean curMod = ancestorModifier;

        Object tagObj = view.getTag();
        if (tagObj instanceof String) {
            String tag = (String) tagObj;
            if (tag.contains(".for-action-key")) curAction = true;
            if (tag.contains(".for-modifier-key") || tag.contains(".for-capslock-key") || tag.contains(".dark")) {
                curMod = true;
            }

            boolean isSurfaceOrKey = isBgTargetTag(tag);
            if (isSurfaceOrKey) {
                int bgColor = resolveBgColor(tag, curAction, curMod);
                boolean isKey = isKeySelector(tag);
                if (bgColor != 0 || sHasLiveOverrides) {
                    changed |= applyDrawableColor(view.getBackground(), bgColor, isKey, 0);
                    // Material 3 action key pill can live in ImageView.getDrawable() on .background-icon.for-action-key
                    if ((tag.equals(".background-icon.for-action-key") || tag.startsWith(".background-icon.for-action-key."))
                        && view instanceof ImageView) {
                        changed |= applyDrawableColor(((ImageView) view).getDrawable(), bgColor, true, 0);
                    }
                }
            }

            if (isFgTargetTag(tag)) {
                int fgColor = resolveFgColor(tag, curAction);
                if (fgColor != 0) {
                    changed |= applyFgColor(view, fgColor);
                } else if (sHasLiveOverrides) {
                    changed |= restoreFgColor(view);
                }
            }
        }

        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            int count = vg.getChildCount();
            for (int i = 0; i < count; i++) {
                changed |= applyLiveRecursive(vg.getChildAt(i), curAction, curMod, depth + 1);
            }
        }
        return changed;
    }

    private static boolean isBgTargetTag(String sel) {
        return sel.contains(".keyboard-header-area")
            || sel.equals(".keyboard-base-area") || sel.startsWith(".keyboard-base-area.")
            || sel.equals(".keyboard-body-area") || sel.startsWith(".keyboard-body-area.")
            || sel.equals(".candidates-area") || sel.startsWith(".candidates-area.")
            || sel.equals(".navbar.for-expression-footer") || sel.startsWith(".navbar.for-expression-footer.")
            || sel.equals(".background-icon.for-action-key") || sel.startsWith(".background-icon.for-action-key.")
            || sel.equals(".space_bar") || sel.startsWith(".space_bar.")
            || ((sel.equals(".keytop") || sel.startsWith(".keytop.")) && !sel.contains(".for-candidate-key"));
    }

    private static boolean isFgTargetTag(String sel) {
        return sel.equals(".label") || sel.startsWith(".label.")
            || sel.equals(".icon") || sel.startsWith(".icon.");
    }

    private static boolean applyFgColor(View view, int fgColor) {
        if (view instanceof TextView) {
            TextView tv = (TextView) view;
            try {
                synchronized (ORIG_TV_COLORS) {
                    if (!ORIG_TV_COLORS.containsKey(tv)) {
                        ORIG_TV_COLORS.put(tv, tv.getTextColors());
                    }
                }
                sHasLiveOverrides = true;
                tv.setTextColor(fgColor);
                return true;
            } catch (Throwable ignored) {}
        } else if (view instanceof ImageView) {
            ImageView iv = (ImageView) view;
            try {
                synchronized (ORIG_IV_FILTERS) {
                    if (!ORIG_IV_FILTERS.containsKey(iv)) {
                        ORIG_IV_FILTERS.put(iv, iv.getColorFilter());
                    }
                }
                sHasLiveOverrides = true;
                iv.setColorFilter(fgColor, PorterDuff.Mode.SRC_IN);
                return true;
            } catch (Throwable ignored) {}
        }
        return false;
    }

    private static boolean restoreFgColor(View view) {
        if (view instanceof TextView) {
            TextView tv = (TextView) view;
            ColorStateList orig;
            synchronized (ORIG_TV_COLORS) {
                orig = ORIG_TV_COLORS.remove(tv);
            }
            if (orig != null) {
                try {
                    tv.setTextColor(orig);
                    return true;
                } catch (Throwable ignored) {}
            }
        } else if (view instanceof ImageView) {
            ImageView iv = (ImageView) view;
            boolean had;
            ColorFilter orig = null;
            synchronized (ORIG_IV_FILTERS) {
                had = ORIG_IV_FILTERS.containsKey(iv);
                if (had) orig = ORIG_IV_FILTERS.remove(iv);
            }
            if (had) {
                try {
                    iv.setColorFilter(orig);
                    return true;
                } catch (Throwable ignored) {}
            }
        }
        return false;
    }

    /**
     * Tints (when {@code color != 0}) or restores (when {@code color == 0}) a background or keycap
     * drawable while preserving Frosted Glass alpha and never touching BackgroundBlurDrawable.
     */
    private static boolean applyDrawableColor(Drawable drawable, int color, boolean isKey, int depth) {
        if (drawable == null || depth > 6) return false;
        try {
            // 1. Safely unwrap Frosted Glass ThemeBlurBackground -> theme layer ONLY
            Drawable unwrappedTheme = GboardFrostedGlassRuntime.unwrapThemeDrawable(drawable);
            if (unwrappedTheme != drawable) {
                return applyDrawableColor(unwrappedTheme, color, isKey, depth + 1);
            }
            // Never touch BackgroundBlurDrawable directly
            String clsName = drawable.getClass().getName();
            if (clsName.contains("BackgroundBlurDrawable") || clsName.contains("ThemeBlurBackground")) {
                return false;
            }

            // 2. Direct GradientDrawable (preserve existing Frosted Glass alpha!)
            if (drawable instanceof GradientDrawable) {
                GradientDrawable gd = (GradientDrawable) drawable;
                int prevAlpha = gd.getAlpha();
                if (color != 0) {
                    synchronized (ORIG_GD_COLORS) {
                        if (!ORIG_GD_COLORS.containsKey(gd)) {
                            ORIG_GD_COLORS.put(gd, gd.getColor());
                        }
                    }
                    sHasLiveOverrides = true;
                    gd.mutate();
                    if (isKey) {
                        gd.setColor(makePressAwareColorStateList(color));
                    } else {
                        gd.setColor(ColorStateList.valueOf(color));
                    }
                    gd.setAlpha(prevAlpha);
                    gd.invalidateSelf();
                    return true;
                } else {
                    ColorStateList orig;
                    synchronized (ORIG_GD_COLORS) {
                        orig = ORIG_GD_COLORS.remove(gd);
                    }
                    if (orig != null) {
                        gd.mutate();
                        gd.setColor(orig);
                        gd.setAlpha(prevAlpha);
                        gd.invalidateSelf();
                        return true;
                    }
                    return false;
                }
            }

            // 3. Direct ColorDrawable (preserve existing Frosted Glass alpha channel!)
            if (drawable instanceof ColorDrawable) {
                ColorDrawable cd = (ColorDrawable) drawable;
                int prevAlpha = cd.getAlpha();
                if (color != 0) {
                    synchronized (ORIG_CD_RGB) {
                        if (!ORIG_CD_RGB.containsKey(cd)) {
                            ORIG_CD_RGB.put(cd, cd.getColor() & 0x00FFFFFF);
                        }
                    }
                    sHasLiveOverrides = true;
                    cd.mutate();
                    cd.setColor((color & 0x00FFFFFF) | (prevAlpha << 24));
                    cd.invalidateSelf();
                    return true;
                } else {
                    Integer origRgb;
                    synchronized (ORIG_CD_RGB) {
                        origRgb = ORIG_CD_RGB.remove(cd);
                    }
                    if (origRgb != null) {
                        cd.mutate();
                        cd.setColor((origRgb & 0x00FFFFFF) | (prevAlpha << 24));
                        cd.invalidateSelf();
                        return true;
                    }
                    return false;
                }
            }

            // 4. RippleDrawable / LayerDrawable -> target android.R.id.background first
            if (drawable instanceof RippleDrawable) {
                RippleDrawable rd = (RippleDrawable) drawable;
                Drawable bg = rd.findDrawableByLayerId(android.R.id.background);
                if (bg != null && bg != drawable) {
                    return applyDrawableColor(bg, color, isKey, depth + 1);
                }
                return false;
            }
            if (drawable instanceof LayerDrawable) {
                LayerDrawable ld = (LayerDrawable) drawable;
                Drawable bg = ld.findDrawableByLayerId(android.R.id.background);
                if (bg != null && bg != drawable) {
                    return applyDrawableColor(bg, color, isKey, depth + 1);
                }
                boolean any = false;
                int count = ld.getNumberOfLayers();
                for (int i = 0; i < count; i++) {
                    Drawable child = ld.getDrawable(i);
                    if (child != null && child != drawable) {
                        any |= applyDrawableColor(child, color, isKey, depth + 1);
                    }
                }
                return any;
            }

            // 5. DrawableWrapper subclasses — handles Gboard's Lrvi (TranslucentKeytopDrawable),
            //    Lrtk (Material 3 pill keycap), Lrtm (RippleDrawable CSL tint wrapper), and InsetDrawable!
            if (drawable instanceof DrawableWrapper) {
                DrawableWrapper dw = (DrawableWrapper) drawable;
                KeyDrawableMeta meta = inspectKeyDrawable(drawable.getClass());

                // 5a. ColorStateList tint wrapper (Lrtm: holds ColorStateList field and applies SRC_ATOP filter)
                if (meta.cslField != null) {
                    Drawable inner = dw.getDrawable();
                    int prevAlpha = inner != null ? inner.getAlpha() : dw.getAlpha();
                    if (color != 0) {
                        synchronized (ORIG_WRAPPER_CSL) {
                            if (!ORIG_WRAPPER_CSL.containsKey(drawable)) {
                                Object origObj = meta.cslField.get(drawable);
                                if (origObj instanceof ColorStateList) {
                                    ORIG_WRAPPER_CSL.put(drawable, (ColorStateList) origObj);
                                }
                            }
                        }
                        sHasLiveOverrides = true;
                        ColorStateList csl = isKey ? makePressAwareColorStateList(color) : ColorStateList.valueOf(color);
                        meta.cslField.set(drawable, csl);
                        if (inner != null) {
                            inner.setColorFilter(color | 0xFF000000, PorterDuff.Mode.SRC_ATOP);
                            inner.setAlpha(prevAlpha);
                        }
                        dw.invalidateSelf();
                        return true;
                    } else {
                        ColorStateList orig;
                        synchronized (ORIG_WRAPPER_CSL) {
                            orig = ORIG_WRAPPER_CSL.remove(drawable);
                        }
                        if (orig != null) {
                            meta.cslField.set(drawable, orig);
                            if (inner != null) {
                                int def = orig.getColorForState(dw.getState(), orig.getDefaultColor());
                                inner.setColorFilter(def | 0xFF000000, PorterDuff.Mode.SRC_ATOP);
                                inner.setAlpha(prevAlpha);
                            }
                            dw.invalidateSelf();
                            return true;
                        }
                        return false;
                    }
                }

                // 5b. Direct GradientDrawable field (Lrvi.a / Lrtk.b) — avoids missing Inset/Ripple nesting
                if (meta.gradientField != null) {
                    Object gdObj = meta.gradientField.get(drawable);
                    if (gdObj instanceof GradientDrawable) {
                        boolean did = applyDrawableColor((GradientDrawable) gdObj, color, isKey, depth + 1);
                        if (did) {
                            if (meta.dirtyBoolField != null) {
                                try { meta.dirtyBoolField.setBoolean(drawable, true); } catch (Throwable ignored) {}
                            }
                            dw.invalidateSelf();
                        }
                        return did;
                    }
                }

                // 5c. Generic DrawableWrapper (e.g. InsetDrawable)
                Drawable inner = dw.getDrawable();
                if (inner != null && inner != drawable) {
                    boolean did = applyDrawableColor(inner, color, isKey, depth + 1);
                    if (did) dw.invalidateSelf();
                    return did;
                }
            }
        } catch (Throwable ignored) {}
        return false;
    }

    private static KeyDrawableMeta inspectKeyDrawable(Class<?> cls) {
        KeyDrawableMeta cached = KEY_DRAWABLE_CACHE.get(cls);
        if (cached != null) return cached;

        Field gdField = null;
        Field cslField = null;
        Field dirtyBool = null;

        // Only inspect non-framework DrawableWrapper subclasses (Gboard's obfuscated wrappers)
        String name = cls.getName();
        if (!name.startsWith("android.")) {
            Field[] fields = cls.getDeclaredFields();
            for (Field f : fields) {
                if (Modifier.isStatic(f.getModifiers())) continue;
                Class<?> ft = f.getType();
                if (gdField == null && ft == GradientDrawable.class) {
                    f.setAccessible(true);
                    gdField = f;
                } else if (cslField == null && ft == ColorStateList.class) {
                    f.setAccessible(true);
                    cslField = f;
                } else if (dirtyBool == null && ft == boolean.class) {
                    f.setAccessible(true);
                    dirtyBool = f;
                }
            }
        }

        KeyDrawableMeta meta = new KeyDrawableMeta(gdField, cslField, dirtyBool);
        KEY_DRAWABLE_CACHE.put(cls, meta);
        return meta;
    }
}
