package app.template.extension.zalo.navigation;

import android.app.Activity;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewStub;
import android.view.ViewTreeObserver;
import android.widget.AbsListView;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

import app.template.extension.zalo.buglog.ZenLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.messages.FoldMessages;
import app.template.extension.zalo.messages.FoldReveal;
import app.template.extension.zalo.navigation.liquidglass.LiquidGlassView;
import app.template.extension.zalo.settings.ZenPrefs;
import app.template.extension.zalo.shared.ZaloEnv;
import app.template.extension.zalo.ui.ZaloUi;

/**
 * Turns the main-screen tab bar into a floating liquid glass pill.
 *
 * <p>Hooks, all on the main thread:
 * <ul>
 *   <li>{@link #wrap} at the end of MainTabView's onCreateView: moves CustomMainTab into a
 *   {@link LiquidGlassView} at the same child index of MainTabFrameLayout (z-order kept: above the
 *   pager and action bar, below the tip container).</li>
 *   <li>{@link #onInsets} at the end of MainTabView's inset handler: the original adds the
 *   navigation-bar inset to the bar height; this puts it back to the bar height and lifts the pill
 *   by inset + 12dp instead.</li>
 *   <li>{@link #pagerHeight} in MainTabFrameLayout.onMeasure: the pager then reaches the screen
 *   bottom and scrolls behind the pill.</li>
 * </ul>
 * Whether a screen is wrapped is decided once, when it is created; every hook is a no-op for a
 * screen that was not wrapped, so with the option off the original layout runs unchanged.
 */
public final class LiquidGlassNav {
    private LiquidGlassNav() { }

    private static final String TAG = "LiquidGlassNav";
    /** Below maintab_tip_container's 8dp, so tips and showcases still draw over the pill. */
    private static final int LIGHT_ELEVATION_DP = 4;
    /**
     * Tint alpha over the refracted backdrop (API 31+) at the default coverage. The lens mixes the
     * tint straight over the backdrop, so anything much above a quarter hides the refraction and
     * reads as frosted plastic.
     */
    private static final int GLASS_TINT_ALPHA_DARK = 0x48;
    private static final int GLASS_TINT_ALPHA_LIGHT = 0x60;
    /** Fixed lens shape (not user settings): rim band, refraction profile and colour boost. */
    private static final float LENS_BEVEL_DP = 18f;
    private static final float LENS_FALLOFF = 1.5f;
    private static final float LENS_SATURATION = 160f;
    /** Tint alpha of the plain fill below API 31 (no blur, so it must carry readability alone). */
    private static final int FLAT_TINT_ALPHA = 0xEB;
    private static final int LIGHT_BOTTOM_NAV = 0xFFFAFBFC;
    private static final int DARK_BOTTOM_NAV = 0xFF333333;
    private static final int SIDE_MARGIN_DP = 16;
    private static final int BOTTOM_GAP_DP = 12;

    /** Wrapped screens, keyed by their MainTabFrameLayout root. */
    private static final Map<View, Screen> SCREENS = new WeakHashMap<>();
    private static final Map<LiquidGlassView, Boolean> HEADERS = new WeakHashMap<>();
    private static Method bottomSpacingGetter;

    static void registerHeader(LiquidGlassView header) {
        HEADERS.put(header, Boolean.TRUE);
        applyHeaderLook(header, GlassConfig.fromPrefs(header.getContext()));
    }

    private static void applyHeaderLook(LiquidGlassView header, GlassConfig config) {
        boolean dark = ZaloUi.isDarkMode(header.getContext());
        applyLook(header, header.getContext(), config, dark);
        header.setLensHairline(true);
        header.setBackdropBaseColor(dark ? 0xFF202124 : 0xFFFFFFFF);
        if ("zen_search_glass".equals(header.getTag())) {
            header.setBackdropBaseColor(0);
            android.graphics.drawable.GradientDrawable outline = new android.graphics.drawable.GradientDrawable();
            outline.setCornerRadius((dp(header, 36) + 4) / 2f);
            outline.setColor(android.graphics.Color.TRANSPARENT);
            outline.setStroke(dp(header, 1), dark ? 0x55FFFFFF : 0x4D25374D);
            header.setForeground(outline);
        }
    }

    private static View findMainSearch(View view) {
        if (view.getClass().getName().equals("com.zing.zalo.ui.maintab.MainTabSearchBar")) return view;
        if (!(view instanceof ViewGroup)) return null;
        ViewGroup group = (ViewGroup) view;
        for (int index = 0; index < group.getChildCount(); index++) {
            View match = findMainSearch(group.getChildAt(index));
            if (match != null) return match;
        }
        return null;
    }

    private static void installSearchGlass(ViewGroup frame, Object mainTab) {
        View search = findMainSearch(frame);
        if (search != null) installSearchGlass(frame, search, mainTab);
    }

    private static void installSearchGlass(ViewGroup frame, View search, Object mainTab) {
        ViewGroup actionBar = null;
        for (android.view.ViewParent parent = search.getParent(); parent instanceof ViewGroup;
                parent = parent.getParent()) {
            if (parent.getClass().getName().equals("com.zing.zalo.zview.actionbar.ActionBar")) {
                actionBar = (ViewGroup) parent;
                break;
            }
        }
        if (actionBar == null) return;
        if (!ZenPrefs.glassEnabled(search.getContext(), ZenPrefs.LIQUID_GLASS_MESSAGES)) {
            installBlurProfile(frame, actionBar, search, mainTab);
            return;
        }
        if (actionBar.findViewWithTag("zen_search_glass") != null) {
            applySearchStatusBar(actionBar);
            return;
        }
        LiquidGlassView glass = new LiquidGlassView(search.getContext());
        glass.setTag("zen_search_glass");
        glass.setCornerRadius(dp(search, 18));
        FrameLayout.LayoutParams placement = new FrameLayout.LayoutParams(-1, dp(search, 36) + 4, Gravity.CENTER_VERTICAL);
        placement.leftMargin = dp(search, 8);
        placement.rightMargin = dp(search, 8);
        View pager = directChild(frame, id(frame, "pager"));
        glass.setBackdropSource(pager);
        if (pager != null) pager.setOverScrollMode(View.OVER_SCROLL_NEVER);
        glass.setSampleBelowSource(true);
        glass.setDynamicBackground(true);
        actionBar.addView(glass, 0, placement);
        actionBar.setBackground(null);
        actionBar.setForeground(null);
        for (View branch = search; branch != actionBar; branch = (View) branch.getParent()) {
            branch.setBackground(null);
            if (branch instanceof ViewGroup) branch.setForeground(null);
        }
        boolean dark = ZaloUi.isDarkMode(search.getContext());
        tintSearchControls(actionBar, dark ? 0xFFF3F7FD : android.graphics.Color.BLACK);
        registerHeader(glass);
        SearchButtonGlass groupGlass = new SearchButtonGlass(actionBar, pager, "action_bar_group_tab_btn", "action_bar_group_call_btn");
        SearchButtonGlass qrGlass = new SearchButtonGlass(actionBar, pager, "action_bar_qrcode");
        SearchButtonGlass addGlass = new SearchButtonGlass(actionBar, pager, "action_bar_plus_btn", "action_bar_add_friend_btn", "action_bar_new_chat_btn");
        SearchButtonGlass settingsGlass = new SearchButtonGlass(actionBar, pager, "action_bar_setting_btn");
        SearchButtonGlass zenSettingsGlass = new SearchButtonGlass(actionBar, pager);
        SearchButtonGlass discoveryPostGlass = new SearchButtonGlass(actionBar, pager, "action_bar_new_post_btn");
        SearchButtonGlass discoveryNotificationGlass = new SearchButtonGlass(actionBar, pager, "imgButtonNewNotificationList");
        MessageProfileHeader profile = MessageProfileHeader.create(search, actionBar.findViewById(id(actionBar, "action_bar_search_btn")), pager,
            actionBar, id(actionBar, "action_bar_qrcode"), id(actionBar, "action_bar_plus_btn"), mainTab);
        SearchButtonGlass compactSearchGlass = new SearchButtonGlass(actionBar, pager);
        applySearchStatusBar(actionBar);
        final View statusAnchor = actionBar;
        ViewTreeObserver.OnPreDrawListener statusSync = new ViewTreeObserver.OnPreDrawListener() {
            @Override public boolean onPreDraw() {
                if (glass.isShown()) {
                    boolean compact = profile != null && profile.update();
                    glass.setAlpha(compact ? 0f : 1f);
                    compactSearchGlass.update(compact ? profile.searchButton : null);
                    groupGlass.update();
                    qrGlass.update();
                    addGlass.update();
                    settingsGlass.update();
                    View zenGear = statusAnchor.findViewWithTag("zen_pro_gear");
                    zenSettingsGlass.update(zenGear != null && zenGear.isShown() && zenGear.getWidth() > 0 ? zenGear : null);
                    discoveryPostGlass.update();
                    discoveryNotificationGlass.update();
                    if (statusAnchor.hasWindowFocus()) applySearchStatusBar(statusAnchor);
                    if (compact && profile.searchButton instanceof android.widget.ImageView) {
                        android.widget.ImageView icon = (android.widget.ImageView) profile.searchButton;
                        if (icon.getColorFilter() != WHITE_SEARCH_ICON) icon.setColorFilter(WHITE_SEARCH_ICON);
                    } else if (!ZaloUi.isDarkMode(search.getContext())) ensureDarkSearchIcons(statusAnchor);
                }
                return true;
            }
        };
        glass.getViewTreeObserver().addOnPreDrawListener(statusSync);
        glass.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View view) {
                view.getViewTreeObserver().addOnPreDrawListener(statusSync);
            }
            @Override public void onViewDetachedFromWindow(View view) {
                ViewTreeObserver observer = view.getViewTreeObserver();
                if (observer.isAlive()) observer.removeOnPreDrawListener(statusSync);
            }
        });
    }

    private static void installBlurProfile(ViewGroup frame, ViewGroup actionBar, View search, Object mainTab) {
        View pager = directChild(frame, id(frame, "pager"));
        MessageProfileHeader profile = MessageProfileHeader.create(search,
            actionBar.findViewById(id(actionBar, "action_bar_search_btn")), pager, actionBar,
            id(actionBar, "action_bar_qrcode"), id(actionBar, "action_bar_plus_btn"), mainTab);
        if (profile == null) return;
        search.getViewTreeObserver().addOnPreDrawListener(() -> {
            profile.update();
            return true;
        });
    }

    private static final class SearchButtonGlass {
        private final ViewGroup host;
        private final View pager;
        private final int[] ids;
        private final int[] hostPosition = new int[2];
        private final int[] buttonPosition = new int[2];
        private LiquidGlassView circle;
        private View styledButton;
        private android.graphics.drawable.Drawable originalForeground;

        SearchButtonGlass(ViewGroup host, View pager, String... resources) {
            this.host = host;
            this.pager = pager;
            ids = new int[resources.length];
            for (int i = 0; i < resources.length; i++) ids[i] = id(host, resources[i]);
        }

        void update() {
            View button = null;
            for (int resourceId : ids) {
                View candidate = resourceId == 0 ? null : host.findViewById(resourceId);
                if (candidate != null && candidate.isShown() && candidate.getWidth() > 0) {
                    button = candidate;
                    break;
                }
            }
            update(button);
        }

        void update(View button) {
            if (styledButton != button) {
                if (styledButton != null) styledButton.setForeground(originalForeground);
                styledButton = button;
                originalForeground = button == null ? null : button.getForeground();
                if (button != null && !"zen_pro_gear".equals(button.getTag())) {
                    boolean dark = ZaloUi.isDarkMode(button.getContext());
                    android.graphics.drawable.GradientDrawable rim = new android.graphics.drawable.GradientDrawable();
                    rim.setShape(android.graphics.drawable.GradientDrawable.OVAL);
                    rim.setColor(android.graphics.Color.TRANSPARENT);
                    rim.setStroke(dp(button, 1), dark ? 0x88FFFFFF : 0x66354C66);
                    android.graphics.drawable.LayerDrawable centered = new android.graphics.drawable.LayerDrawable(
                        new android.graphics.drawable.Drawable[] {rim});
                    centered.setLayerSize(0, dp(button, 36) + 4, dp(button, 36) + 4);
                    centered.setLayerGravity(0, Gravity.CENTER);
                    button.setForeground(centered);
                    for (android.view.ViewParent parent = button.getParent(); parent instanceof ViewGroup && parent != host;
                            parent = parent.getParent()) {
                        if (parent.getClass().getName().endsWith(".ActionBarMenu")) {
                            ((View) parent).setBackground(null);
                            ((View) parent).setForeground(null);
                        }
                    }
                }
            }
            if (button == null) {
                if (circle != null) circle.setVisibility(View.INVISIBLE);
                return;
            }
            if (circle == null) {
                int size = dp(host, 36) + 4;
                circle = new LiquidGlassView(host.getContext());
                circle.setCornerRadius(size / 2f);
                circle.setBackdropSource(pager);
                circle.setSampleBelowSource(true);
                circle.setDynamicBackground(true);
                circle.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                host.addView(circle, 0, new FrameLayout.LayoutParams(size, size, Gravity.TOP | Gravity.LEFT));
                registerHeader(circle);
                circle.setLensHairline(false);
            }
            if (circle.getVisibility() != View.VISIBLE) circle.setVisibility(View.VISIBLE);
            host.getLocationInWindow(hostPosition);
            button.getLocationInWindow(buttonPosition);
            float x = buttonPosition[0] - hostPosition[0] + (button.getWidth() - circle.getLayoutParams().width) / 2f;
            float y = buttonPosition[1] - hostPosition[1] + (button.getHeight() - circle.getLayoutParams().height) / 2f;
            // ActionBar may lay out custom children with a vertical inset.
            // Translation must be relative to the circle actual layout origin.
            float translationX = x - circle.getLeft();
            float translationY = y - circle.getTop();
            if (circle.getTranslationX() != translationX) circle.setTranslationX(translationX);
            if (circle.getTranslationY() != translationY) circle.setTranslationY(translationY);
        }
    }
    static void applySearchStatusBar(View actionBar) {
        boolean dark = ZaloUi.isDarkMode(actionBar.getContext());
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && actionBar.getWindowInsetsController() != null) {
            int flag = android.view.WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS;
            android.view.WindowInsetsController controller = actionBar.getWindowInsetsController();
            int appearance = dark ? 0 : flag;
            if ((controller.getSystemBarsAppearance() & flag) != appearance) {
                controller.setSystemBarsAppearance(appearance, flag);
            }
        }
    }
    private static final android.graphics.ColorFilter BLACK_SEARCH_ICON =
        new android.graphics.PorterDuffColorFilter(android.graphics.Color.BLACK, android.graphics.PorterDuff.Mode.SRC_IN);
    private static final android.graphics.ColorFilter WHITE_SEARCH_ICON =
        new android.graphics.PorterDuffColorFilter(android.graphics.Color.WHITE, android.graphics.PorterDuff.Mode.SRC_IN);

    static void ensureDarkSearchIcons(View view) {
        if ("zen_pro_gear".equals(view.getTag())) return;
        if (view instanceof android.widget.ImageView) {
            android.widget.ImageView icon = (android.widget.ImageView) view;
            if (icon.getColorFilter() != BLACK_SEARCH_ICON) icon.setColorFilter(BLACK_SEARCH_ICON);
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int index = 0; index < group.getChildCount(); index++) ensureDarkSearchIcons(group.getChildAt(index));
        }
    }

    private static void tintSearchControls(View view, int color) {
        if ("zen_pro_gear".equals(view.getTag())) return;
        if (view instanceof android.widget.ImageView) ((android.widget.ImageView) view).setColorFilter(color);
        if (view instanceof android.widget.TextView) {
            android.widget.TextView text = (android.widget.TextView) view;
            text.setTextColor(color);
            text.setHintTextColor(color);
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int index = 0; index < group.getChildCount(); index++) tintSearchControls(group.getChildAt(index), color);
        }
    }

    private static boolean bottomSpacingLookupFailed;

    /** Recreates the Activity so the main screen is inflated again with the new setting. */
    public static void recreateAfterChange(Context context) {
        Activity activity = ZaloEnv.activityOf(context);
        if (activity != null && !activity.isFinishing() && !activity.isChangingConfigurations()) {
            activity.recreate();
        }
    }

    /**
     * Re-reads the look from the preferences and applies it to every live bar in place (no
     * recreate). Screens created with the option off have no glass and are not in SCREENS.
     */
    public static void applyConfig(Context context) {
        try {
            GlassConfig config = GlassConfig.fromPrefs(context);
            for (LiquidGlassView header : new ArrayList<>(HEADERS.keySet())) applyHeaderLook(header, config);
            for (Screen screen : new ArrayList<>(SCREENS.values())) {
                if (screen.floating) screen.applyFloatingLook(config);
            }
        } catch (RuntimeException | LinkageError failure) {
            ZenLog.e(Patch.LIQUID_GLASS_NAVIGATION_BAR, TAG, "applyConfig failed", failure);
        }
    }

    // ==================== configuration ====================

    /**
     * The user-adjustable look of the bar, backed by the ZenPrefs liquid_glass_* keys. The
     * defaults are the tuned values the bar shipped with (see the liquid-glass notes).
     */
    public static final class GlassConfig {
        public static final int MAX_BLUR_DP = 8;
        public static final int MAX_REFRACT_DP = 24;
        public static final int MAX_TINT = 80;
        public static final int MAX_DISPERSION = 100;
        public static final int DEFAULT_BLUR_DP = 8;
        public static final int DEFAULT_REFRACT_DP = 24;

        public static final int DEFAULT_TINT_LIGHT = 80;
        public static final int DEFAULT_TINT_DARK = 28;

        public static final int DEFAULT_DISPERSION = 100;
        /** Shader dispersion at 100 %. */
        public static final float FULL_DISPERSION = 0.5f;

        /** Look presets: Clear, Balanced, Frosted; {blur, refract, tintLight, tintDark, dispersion}. */
        public static final int PRESET_CLEAR = 0;
        public static final int PRESET_BALANCED = 1;
        public static final int PRESET_FROSTED = 2;
        private static final int[][] PRESETS = {
            { 0, 18, 24, 18, 60 },
            { 2, 14, 38, 28, 44 },
            { 6, 6, 65, 55, 15 },
        };

        public int blurDp = DEFAULT_BLUR_DP;
        public int refractDp = DEFAULT_REFRACT_DP;
        public int tintLight = DEFAULT_TINT_LIGHT;
        public int tintDark = DEFAULT_TINT_DARK;
        public int dispersion = DEFAULT_DISPERSION;
        public boolean drop = true;
        public boolean drag = true;
        public boolean press = true;

        public static GlassConfig defaults() {
            return new GlassConfig();
        }

        public static GlassConfig fromPrefs(Context context) {
            GlassConfig config = new GlassConfig();
            config.blurDp = clamp(ZenPrefs.integer(context, ZenPrefs.LIQUID_GLASS_BLUR_DP, DEFAULT_BLUR_DP), MAX_BLUR_DP);
            config.refractDp = clamp(ZenPrefs.integer(context, ZenPrefs.LIQUID_GLASS_REFRACT_DP, DEFAULT_REFRACT_DP), MAX_REFRACT_DP);
            config.tintLight = clamp(ZenPrefs.integer(context, ZenPrefs.LIQUID_GLASS_TINT_LIGHT, DEFAULT_TINT_LIGHT), MAX_TINT);
            config.tintDark = clamp(ZenPrefs.integer(context, ZenPrefs.LIQUID_GLASS_TINT_DARK, DEFAULT_TINT_DARK), MAX_TINT);
            config.dispersion = clamp(ZenPrefs.integer(context, ZenPrefs.LIQUID_GLASS_DISPERSION, DEFAULT_DISPERSION), MAX_DISPERSION);
            config.drop = ZenPrefs.bool(context, ZenPrefs.LIQUID_GLASS_DROP, true);
            config.drag = ZenPrefs.bool(context, ZenPrefs.LIQUID_GLASS_DRAG, true);
            config.press = ZenPrefs.bool(context, ZenPrefs.LIQUID_GLASS_PRESS, true);
            return config;
        }

        public void save(Context context) {
            ZenPrefs.of(context).edit()
                .putInt(ZenPrefs.LIQUID_GLASS_BLUR_DP, blurDp)
                .putInt(ZenPrefs.LIQUID_GLASS_REFRACT_DP, refractDp)
                .putInt(ZenPrefs.LIQUID_GLASS_TINT_LIGHT, tintLight)
                .putInt(ZenPrefs.LIQUID_GLASS_TINT_DARK, tintDark)
                .putInt(ZenPrefs.LIQUID_GLASS_DISPERSION, dispersion)
                .putBoolean(ZenPrefs.LIQUID_GLASS_DROP, drop)
                .putBoolean(ZenPrefs.LIQUID_GLASS_DRAG, drag)
                .putBoolean(ZenPrefs.LIQUID_GLASS_PRESS, press)
                .apply();
        }

        public GlassConfig copy() {
            GlassConfig copy = new GlassConfig();
            copy.blurDp = blurDp;
            copy.refractDp = refractDp;
            copy.tintLight = tintLight;
            copy.tintDark = tintDark;
            copy.dispersion = dispersion;
            copy.drop = drop;
            copy.drag = drag;
            copy.press = press;
            return copy;
        }

        /** Copies a preset's look values; the drop/drag/press switches are left alone. */
        public void applyPreset(int preset) {
            int[] values = PRESETS[preset];
            blurDp = values[0];
            refractDp = values[1];
            tintLight = values[2];
            tintDark = values[3];
            dispersion = values[4];
        }

        /** The preset whose look values all match, or -1 (custom). */
        public int preset() {
            for (int index = 0; index < PRESETS.length; index++) {
                int[] values = PRESETS[index];
                if (blurDp == values[0] && refractDp == values[1] && tintLight == values[2]
                        && tintDark == values[3] && dispersion == values[4]) {
                    return index;
                }
            }
            return -1;
        }

        /** Shader dispersion: percent of {@link #FULL_DISPERSION}. */
        public float dispersionValue() {
            return dispersion * FULL_DISPERSION / 100f;
        }

        /**
         * Tint alpha over the lens for the theme: round(percent * 255 / 100). The default percentages
         * map to the exact alphas the bar used before it was configurable (0x60 light, 0x48 dark),
         * which whole percents cannot hit.
         */
        public int tintAlpha(boolean dark) {
            int percent = dark ? tintDark : tintLight;
            if (dark && percent == DEFAULT_TINT_DARK) return GLASS_TINT_ALPHA_DARK;
            if (!dark && percent == DEFAULT_TINT_LIGHT) return GLASS_TINT_ALPHA_LIGHT;
            return Math.round(percent * 255 / 100f);
        }

        private static int clamp(int value, int max) {
            return Math.max(0, Math.min(max, value));
        }
    }

    /** Blur, lens, saturation, press effect and tint from {@code config}; same for the real bar and the preview. */
    static void applyLook(LiquidGlassView view, Context themed, GlassConfig config, boolean dark) {
        view.setBlurOnly(false);
        view.setPressEffect(config.press);
        // A clear lens: light blur so the content behind stays legible while it bends at the rim.
        view.setAdaptiveLens(false);
        view.setBlurRadius(dpf(view, config.blurDp));
        view.setLens(dpf(view, LENS_BEVEL_DP), dpf(view, config.refractDp), LENS_FALLOFF, config.dispersionValue());
        view.setSaturation(LENS_SATURATION);
        applyTint(view, themed, config, dark);
    }

    /**
     * Light theme: a white pill over white content needs an edge and a soft shadow to read as a
     * separate layer (the lens rim highlight is white too).
     */
    private static void applyDockLook(LiquidGlassView view, Context context, GlassConfig config, boolean dark) {
        if (ZenPrefs.dockStyle(context) == ZenPrefs.DockStyle.LIQUID_GLASS) {
            applyLook(view, context, config, dark);
            applyThemeEdge(view, dark);
        } else {
            applySoftBlur(view, dark);
            view.setTints(dark ? 0xE52A2D33 : 0xE8E7EAEE,
                dark ? 0xFF2C2F35 : 0xFFE9ECF0, dark ? 0x66FFFFFF : 0x554A5665);
            view.setElevation(dark ? 0f : dp(view, 5));
            if (!dark && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                view.setOutlineAmbientShadowColor(0x2D19283A);
                view.setOutlineSpotShadowColor(0x5019283A);
            }
        }
    }

    static void applySoftBlur(LiquidGlassView view, boolean dark) {
        view.setBlurOnly(true);
        view.setPressEffect(false);
        view.setAdaptiveLens(false);
        view.setLensHairline(false);
        view.setForeground(null);
        view.setBlurRadius(dpf(view, 3f));
        view.setLens(0f, 0f, LENS_FALLOFF, 0f);
        view.setSaturation(100f);
        view.setSpecular(0f);
        view.setTints(dark ? 0x80202429 : 0x80FFFFFF,
            dark ? 0xF0202429 : 0xF0FFFFFF, Color.TRANSPARENT);
    }

    static void applyThemeEdge(LiquidGlassView view, boolean dark) {
        if (dark) return;
        view.setLensHairline(true);
        view.setElevation(dp(view, LIGHT_ELEVATION_DP));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            view.setOutlineAmbientShadowColor(dark ? 0x44000000 : 0x33000000);
            view.setOutlineSpotShadowColor(dark ? 0x66000000 : 0x48000000);
        }
    }

    // ==================== hooks ====================

    public static void orderDockTabs(ArrayList<?> tabs) {
        // Both custom docks use the native order.
    }

    public static void removeDiscoveryDot(View dot) {
        if (dot != null && !ZenPrefs.stockAppearance(dot.getContext()) && dot.getParent() instanceof ViewGroup) {
            ((ViewGroup) dot.getParent()).removeView(dot);
        }
    }

    public static void showDiscoveryBadge(android.widget.TextView badge, CharSequence text) {
        if (ZenPrefs.stockAppearance(badge.getContext())) badge.setText(text);
        else {
            badge.setText("");
            badge.setVisibility(View.INVISIBLE);
        }
    }

    private static void hideDockBadgeComponents(View view) {
        if ("com.zing.zalo.zdesign.component.Badge".equals(view.getClass().getName())) {
            hideDiscoveryBadge(view);
        } else if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int index = 0; index < group.getChildCount(); index++) {
                hideDockBadgeComponents(group.getChildAt(index));
            }
        }
    }

    private static void hideDiscoveryBadge(View badge) {
        if (badge == null) return;
        if (badge.getAlpha() != 0f) badge.setAlpha(0f);
        if (badge.getVisibility() == View.VISIBLE) badge.setVisibility(View.INVISIBLE);
        if (badge.getImportantForAccessibility() != View.IMPORTANT_FOR_ACCESSIBILITY_NO) {
            badge.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        }
    }

    private static void selectInitialMessages(View pager) {
        try {
            Class<?> tabs = Class.forName("y5f", false, pager.getClass().getClassLoader());
            Object model = tabs.getMethod("h").invoke(null);
            int messages = (Integer) tabs.getMethod("k").invoke(model);
            if (messages >= 0) pager.getClass().getMethod("setCurrentItem", int.class, boolean.class)
                .invoke(pager, messages, false);
        } catch (ReflectiveOperationException | RuntimeException failure) {
            ZenLog.swallowedOnce(Patch.LIQUID_GLASS_NAVIGATION_BAR, TAG, "initial Messages selection failed", failure);
        }
    }

    private static final java.util.WeakHashMap<View, java.lang.ref.WeakReference<Object>> MAIN_TAB_HOSTS =
        new java.util.WeakHashMap<>();

    public static void bindMainTab(View root, Object owner) {
        MAIN_TAB_HOSTS.put(root, new java.lang.ref.WeakReference<>(owner));
    }

    private static View findNativeMessagesTab(View dock) {
        try {
            Class<?> model = Class.forName("y5f", false, dock.getClass().getClassLoader());
            int index = (Integer) model.getMethod("k").invoke(model.getMethod("h").invoke(null));
            View[] tabs = (View[]) dock.getClass().getField("b").get(dock);
            if (tabs != null && index >= 0 && index < tabs.length) return tabs[index];
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            // Use the resource ID when the native tab model is unavailable.
        }
        int messagesId = id(dock, "maintab_message");
        return messagesId == 0 ? null : dock.findViewById(messagesId);
    }

    public static void setDockLabelVisibility(View label, int visibility) {
        label.setVisibility(ZenPrefs.stockAppearance(label.getContext()) ? visibility : View.INVISIBLE);
    }

    private static void watchDockIcons(ViewGroup dock) {
        View[] messagesTab = {findNativeMessagesTab(dock)};
        int colorId = dock.getResources().getIdentifier("Light_AppBrandingColor", "color",
            dock.getContext().getPackageName());
        int blue = colorId == 0 ? 0xFF0068FF : dock.getContext().getColor(colorId);
        android.graphics.ColorFilter selectedBlue = new android.graphics.PorterDuffColorFilter(
            blue, android.graphics.PorterDuff.Mode.SRC_IN);
        int messageId = id(dock, "maintab_message");
        String[] badgeFields = {"e", "f", "g"};
        int[] tabPosition = new int[2];
        int[] iconPosition = new int[2];
        ViewTreeObserver.OnPreDrawListener draw = () -> {
            if (messagesTab[0] == null || messagesTab[0].getParent() == null) {
                messagesTab[0] = findNativeMessagesTab(dock);
            }
            for (int i = 0; i < dock.getChildCount(); i++) {
                if (!(dock.getChildAt(i) instanceof LinearLayout)) continue;
                LinearLayout row = (LinearLayout) dock.getChildAt(i);
                for (int j = 0; j < row.getChildCount(); j++) {
                    View tab = row.getChildAt(j);
                    try {
                        Class<?> type = tab.getClass();
                        hideDockBadgeComponents(tab);
                        for (String field : badgeFields) hideDiscoveryBadge((View) type.getField(field).get(tab));
                        android.widget.TextView label = (android.widget.TextView) type.getField("a").get(tab);
                        if (label != null) {
                            if (android.text.TextUtils.isEmpty(tab.getContentDescription())) {
                                tab.setContentDescription(label.getText());
                            }
                            if (label.getVisibility() != View.GONE) label.setVisibility(View.GONE);
                        }
                        View iconGroup = (View) type.getField("b").get(tab);
                        android.widget.ImageView inactive = (android.widget.ImageView) type.getField("c").get(tab);
                        android.widget.ImageView active = (android.widget.ImageView) type.getField("d").get(tab);
                        if (inactive != null && inactive.getAlpha() != 1f) inactive.setAlpha(1f);
                        if (active != null && active.getAlpha() != 1f) active.setAlpha(1f);
                        View reference = active != null && active.getVisibility() == View.VISIBLE ? active : inactive;
                        if (iconGroup != null && reference != null && reference.getHeight() > 0) {
                            tab.getLocationInWindow(tabPosition);
                            reference.getLocationInWindow(iconPosition);
                            float delta = tabPosition[1] + (tab.getHeight() - reference.getHeight()) / 2f
                                - iconPosition[1];
                            if (Math.abs(delta) >= 1f) iconGroup.setTranslationY(iconGroup.getTranslationY() + delta);
                        }
                        if (tab == messagesTab[0] && iconGroup != null && reference != null) {
                            View avatar = dock.getRootView().findViewWithTag("zen_message_header_avatar");
                            View pager = dock.getRootView().findViewById(id(dock, "pager"));
                            if (avatar != null && avatar.isShown() && pager != null
                                    && FoldMessages.visibleListColumn(pager, new Rect()) != null) {
                                avatar.getLocationInWindow(tabPosition);
                                reference.getLocationInWindow(iconPosition);
                                float delta = tabPosition[0] + avatar.getWidth() / 2f
                                    - iconPosition[0] - reference.getWidth() / 2f;
                                if (Math.abs(delta) >= 1f) iconGroup.setTranslationX(iconGroup.getTranslationX() + delta);
                            } else if (iconGroup.getTranslationX() != 0f) {
                                iconGroup.setTranslationX(0f);
                            }
                        }
                        if (tab == messagesTab[0] || (messageId != 0 && tab.getId() == messageId)) {
                            if (active != null && active.getColorFilter() != selectedBlue) {
                                active.setColorFilter(selectedBlue);
                            }
                            if (inactive != null) {
                                boolean selected = tab.isSelected() || tab.isActivated()
                                    || (active != null && active.getVisibility() == View.VISIBLE);
                                if (selected && inactive.getColorFilter() != selectedBlue) {
                                    inactive.setColorFilter(selectedBlue);
                                } else if (!selected && inactive.getColorFilter() == selectedBlue) {
                                    inactive.clearColorFilter();
                                }
                            }
                        }
                    } catch (ReflectiveOperationException ignored) {
                        // This row child is not a native dock tab.
                    }
                }
            }
            return true;
        };
        if (dock.isAttachedToWindow()) dock.getViewTreeObserver().addOnPreDrawListener(draw);
        dock.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View view) {
                view.getViewTreeObserver().addOnPreDrawListener(draw);
            }

            @Override public void onViewDetachedFromWindow(View view) {
                ViewTreeObserver observer = view.getViewTreeObserver();
                if (observer.isAlive()) observer.removeOnPreDrawListener(draw);
            }
        });
    }

    public static void spaceDockIcons(ViewGroup dock, int widthSpec) {
        if (ZenPrefs.stockAppearance(dock.getContext())) return;
        if (View.MeasureSpec.getMode(widthSpec) != View.MeasureSpec.EXACTLY) return;
        for (int i = 0; i < dock.getChildCount(); i++) {
            if (!(dock.getChildAt(i) instanceof android.widget.LinearLayout)) continue;
            ViewGroup row = (ViewGroup) dock.getChildAt(i);
            int count = 0;
            for (int j = 0; j < row.getChildCount(); j++) {
                if (row.getChildAt(j).getVisibility() == View.VISIBLE) count++;
            }
            int available = View.MeasureSpec.getSize(widthSpec) - dock.getPaddingLeft()
                - dock.getPaddingRight() - row.getPaddingLeft() - row.getPaddingRight();
            if (count == 0 || available <= 0) return;
            int visibleIndex = 0;
            for (int j = 0; j < row.getChildCount(); j++) {
                View icon = row.getChildAt(j);
                ViewGroup.LayoutParams params = icon.getLayoutParams();
                int width = icon.getVisibility() == View.VISIBLE
                    ? available / count + (visibleIndex++ < available % count ? 1 : 0) : 0;
                if (params.width != width) {
                    params.width = width;
                    icon.forceLayout();
                    row.forceLayout();
                }
            }
            return;
        }
    }

    /** End of MainTabView.onCreateView; {@code root} is the inflated MainTabFrameLayout. */
    public static void wrap(View root) {
        java.lang.ref.WeakReference<Object> owner = MAIN_TAB_HOSTS.remove(root);
        Object mainTab = owner == null ? null : owner.get();
        try {
            if (!(root instanceof ViewGroup) || SCREENS.containsKey(root)) return;

            ViewGroup frame = (ViewGroup) root;
            View tab = directChild(frame, id(root, "sliding_tabs"));
            View pager = directChild(frame, id(root, "pager"));
            if (tab == null || pager == null) {
                ZenLog.w(Patch.LIQUID_GLASS_NAVIGATION_BAR, TAG, "tab bar or pager not found, keeping the original bar");
                return;
            }
            if (ZenPrefs.stockAppearance(root.getContext())) return;
            if (tab instanceof ViewGroup) watchDockIcons((ViewGroup) tab);
            selectInitialMessages(pager);
            Screen screen = new Screen(frame, tab, pager);
            screen.install();
            SCREENS.put(root, screen);
            if (ZenPrefs.surfaceEffect(root.getContext(), ZenPrefs.LIQUID_GLASS_MESSAGES)) {
                frame.post(() -> {
                    try {
                        installSearchGlass(frame, mainTab);
                    } catch (RuntimeException | LinkageError failure) {
                        ZenLog.swallowedOnce(Patch.LIQUID_GLASS_NAVIGATION_BAR, TAG, "search setup failed", failure);
                    }
                });
            }
        } catch (RuntimeException | LinkageError failure) {
            ZenLog.e(Patch.LIQUID_GLASS_NAVIGATION_BAR, TAG, "wrap failed, keeping the original bar", failure);
        }
    }

    /** End of MainTabView's inset handler; {@code tab} is CustomMainTab, {@code inset} the bottom inset (px). */
    public static void onInsets(View tab, int inset) {
        try {
            Screen screen = tab != null && tab.getParent() instanceof LiquidGlassView
                ? SCREENS.get(((View) tab.getParent()).getParent()) : null;
            if (screen != null) screen.applyInset(inset);
        } catch (RuntimeException | LinkageError failure) {
            ZenLog.swallowedOnce(Patch.LIQUID_GLASS_NAVIGATION_BAR, TAG, "inset update failed", failure);
        }
    }

    /**
     * MainTabFrameLayout.onMeasure, before the pager's height spec is made. {@code height} is the
     * original "frame - action bar - bar height - bottom spacing"; a wrapped screen gets the bar
     * height and bottom spacing back, so the pager ends at the frame bottom.
     */
    public static int pagerHeight(View frame, int height) {
        Screen screen = SCREENS.get(frame);
        if (screen == null) return height;
        return height + screen.nativeBarHeight + bottomSpacing(frame, screen.inset) + screen.foldChrome.pagerExtraHeight();
    }

    // ==================== screen state ====================

    private static final class Screen implements ViewTreeObserver.OnGlobalLayoutListener {
        private final ViewGroup frame;
        private final View tab;
        private final View pager;
        private final int nativeBarHeight;
        private final int actionDeleteId;
        private final int actionMarkReadId;
        private final int[] overlayIds;
        private LiquidGlassView glass;
        private int inset;
        private boolean walkPending;
        private ViewTreeObserver observer;

        private final Map<View, int[]> paddedViews = new WeakHashMap<>();
        private final Map<View, int[]> liftedViews = new WeakHashMap<>();
        private final int[] location = new int[2];
        private final Runnable walk = this::walkPages;
        private final Rect visibleFoldBounds = new Rect();
        private final FoldChrome foldChrome;
        private View previousFoldColumn;
        private boolean foldExitPending;
        private final ColorDrawable timelineDockLine = new ColorDrawable();
        private boolean timelineDockLineShown;
        private Integer editorHeaderVisibility;
        private Integer searchHeaderVisibility;
        private Drawable nativeTabBackground;
        private float nativeTabElevation;
        private boolean floating;
        private boolean darkMode;

        Screen(ViewGroup frame, View tab, View pager) {
            this.frame = frame;
            this.tab = tab;
            this.pager = pager;
            darkMode = ZaloUi.isDarkMode(frame.getContext());
            foldChrome = new FoldChrome(frame, pager, directChild(frame, id(frame, "zalo_action_bar")));
            Resources res = frame.getResources();
            int dimen = res.getIdentifier("height_tab_main", "dimen", frame.getContext().getPackageName());
            ViewGroup.LayoutParams params = tab.getLayoutParams();
            // height_tab_main is exactly what onMeasure subtracts; the XML height is the same dimen.
            nativeBarHeight = dimen != 0 ? res.getDimensionPixelSize(dimen)
                : params != null && params.height > 0 ? params.height : dp(frame, 52);
            actionDeleteId = id(frame, "action_delete");
            actionMarkReadId = id(frame, "action_mark_as_read");
            overlayIds = new int[] {
                id(frame, "bottom_banner"), id(frame, "stub_undo_delete_conversation"), id(frame, "banner_bottom"),
            };
        }

        void install() {
            Context context = frame.getContext();
            LiquidGlassView view = new LiquidGlassView(context);
            view.setTag("zen_blue_dock");
            view.setElevation(0f);
            view.setBackdropSource(pager);
            view.useNativeTabBackground(true);
            view.setCornerRadius(nativeBarHeight / 2f);
            view.setBackdropBaseColor(baseColor(frame, tab.getContext()));
            nativeTabBackground = tab.getBackground();
            nativeTabElevation = tab.getElevation();

            FrameLayout.LayoutParams glassParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, nativeBarHeight, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
            glassParams.leftMargin = 0;
            glassParams.rightMargin = 0;
            glassParams.bottomMargin = 0;

            int index = frame.indexOfChild(tab);
            ViewGroup.LayoutParams originalTabParams = tab.getLayoutParams();
            frame.removeViewAt(index);
            try {
                view.addView(tab, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, nativeBarHeight));
                frame.addView(view, index, glassParams);
            } catch (RuntimeException failure) {
                // Put the original bar back where it was before giving up.
                if (tab.getParent() instanceof ViewGroup) ((ViewGroup) tab.getParent()).removeView(tab);
                if (view.getParent() == frame) frame.removeView(view);
                frame.addView(tab, index, originalTabParams);
                throw failure;
            }
            glass = view;
            if (view.isAttachedToWindow()) {
                observer = frame.getViewTreeObserver();
                observer.addOnGlobalLayoutListener(this);
            }
            view.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override
                public void onViewAttachedToWindow(View attached) {
                    ViewTreeObserver current = frame.getViewTreeObserver();
                    if (observer != current && current.isAlive()) {
                        current.addOnGlobalLayoutListener(Screen.this);
                        observer = current;
                    }
                    scheduleWalk();
                }

                @Override
                public void onViewDetachedFromWindow(View detached) {
                    if (observer != null && observer.isAlive()) observer.removeOnGlobalLayoutListener(Screen.this);
                    observer = null;
                    foldChrome.reset();
                }
            });
        }

        void applyInset(int bottomInset) {
            ViewGroup.LayoutParams tabParams = tab.getLayoutParams();
            if (tabParams != null && tabParams.height != nativeBarHeight) {
                tabParams.height = nativeBarHeight;
                tab.setLayoutParams(tabParams);
            }
            ViewGroup.LayoutParams params = glass.getLayoutParams();
            if (params instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams margins = (ViewGroup.MarginLayoutParams) params;
                int bottom = Math.max(0, bottomInset) + floatingGap();
                if (margins.bottomMargin != bottom) {
                    margins.bottomMargin = bottom;
                    glass.setLayoutParams(margins);
                }
            }
            if (inset != bottomInset) {
                inset = bottomInset;
                scheduleWalk();
            }
        }

        /** Bottom area covered by the pill, plus its gap and the navigation-bar inset. */
        private int overlap() {
            return nativeBarHeight + Math.max(0, inset) + floatingGap();
        }

        private int floatingGap() {
            return floating && previousFoldColumn == null && !FoldMessages.useFoldTimelineDock(pager)
                ? dp(frame, BOTTOM_GAP_DP) : 0;
        }

        private void setFloating(boolean enabled) {
            if (floating == enabled) return;
            floating = enabled;
            glass.useNativeTabBackground(!enabled);
            tab.setBackground(enabled ? null : nativeTabBackground);
            tab.setElevation(enabled ? 0f : nativeTabElevation);
            if (enabled) applyFloatingLook(GlassConfig.fromPrefs(frame.getContext()));
            else {
                glass.setElevation(0f);
                glass.setPressEffect(false);
            }
        }

        private void applyFloatingLook(GlassConfig config) {
            Context context = tab.getContext();
            boolean dark = ZaloUi.isDarkMode(context);
            applyDockLook(glass, context, config, dark);
        }

        @Override
        public void onGlobalLayout() {
            boolean currentDarkMode = ZaloUi.isDarkMode(frame.getContext());
            if (darkMode != currentDarkMode) {
                darkMode = currentDarkMode;
                FoldReveal.cancelEntrance(pager);
                if (previousFoldColumn != null) FoldReveal.cancelEntrance(previousFoldColumn);
            }
            View header = directChild(frame, id(frame, "zalo_action_bar"));
            if (FoldMessages.hasFullScreenPhotoEditor(pager)) {
                updateTimelineDockLine(false, 0);
                foldChrome.fadeStatusForPhotoEditor();
                if (header != null && editorHeaderVisibility == null) {
                    editorHeaderVisibility = header.getVisibility();
                    header.setVisibility(View.INVISIBLE);
                }
                updateMultiSelect();
                return;
            }
            if (header != null && editorHeaderVisibility != null) {
                header.setVisibility(editorHeaderVisibility);
                editorHeaderVisibility = null;
            }
            FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) glass.getLayoutParams();
            View listColumn = FoldMessages.visibleListColumn(pager, visibleFoldBounds);
            boolean timeline = listColumn == null && FoldMessages.useFoldTimelineDock(pager);
            if (listColumn == null && previousFoldColumn != null) {
                if (!foldExitPending) {
                    foldExitPending = true;
                    frame.postOnAnimation(() -> {
                        foldExitPending = false;
                        if (FoldMessages.visibleListColumn(pager, visibleFoldBounds) == null) {
                            previousFoldColumn = null;
                        }
                        if (frame.isAttachedToWindow()) onGlobalLayout();
                    });
                }
                return;
            }
            previousFoldColumn = listColumn;
            Context context = frame.getContext();
            setFloating(ZenPrefs.dockStyle(context) != ZenPrefs.DockStyle.DEFAULT);
            boolean hideHeader = FoldMessages.hasLeftPaneHeader(listColumn);
            if (header != null && hideHeader && searchHeaderVisibility == null) {
                searchHeaderVisibility = header.getVisibility();
                header.setVisibility(View.INVISIBLE);
            } else if (header != null && !hideHeader && searchHeaderVisibility != null) {
                header.setVisibility(searchHeaderVisibility);
                searchHeaderVisibility = null;
            }
            int width = ViewGroup.LayoutParams.MATCH_PARENT;
            int leftMargin = 0;
            int rightMargin = 0;
            int gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
            int bottomMargin = Math.max(0, inset) + floatingGap();
            if (listColumn != null) {
                listColumn.getLocationOnScreen(location);
                int listLeft = location[0];
                frame.getLocationOnScreen(location);
                int gap = 0;
                leftMargin = Math.max(0, listLeft - location[0] - frame.getPaddingLeft()) + gap;
                rightMargin = 0;
                width = listColumn.getWidth() - gap * 2;
                gravity = Gravity.BOTTOM | Gravity.LEFT;
            } else if (timeline) {
                width = FoldMessages.listColumnWidth(pager, pager.getWidth());
                gravity = Gravity.BOTTOM | Gravity.LEFT;
            } else if (floating) {
                leftMargin = rightMargin = dp(frame, SIDE_MARGIN_DP);
            }
            if (params.width != width || params.gravity != gravity
                    || params.leftMargin != leftMargin || params.rightMargin != rightMargin
                    || params.bottomMargin != bottomMargin) {
                params.width = width;
                params.gravity = gravity;
                params.leftMargin = leftMargin;
                params.rightMargin = rightMargin;
                params.bottomMargin = bottomMargin;
                glass.setLayoutParams(params);
            }
            updateTimelineDockLine(timeline && glass.isShown(), width);
            try {
                foldChrome.update(listColumn, glass);
            } catch (RuntimeException | LinkageError failure) {
                foldChrome.reset();
                ZenLog.swallowedOnce(Patch.LIQUID_GLASS_NAVIGATION_BAR, TAG, "Fold chrome layout failed", failure);
            }
            updateMultiSelect();
            scheduleWalk();
        }

        private void updateTimelineDockLine(boolean show, int dockWidth) {
            if (!show) {
                if (timelineDockLineShown) frame.getOverlay().remove(timelineDockLine);
                timelineDockLineShown = false;
                return;
            }
            int color = tab.getBackground() instanceof ColorDrawable
                ? ((ColorDrawable) tab.getBackground()).getColor() : Color.TRANSPARENT;
            if (Color.alpha(color) == 0) {
                color = ZaloUi.isDarkMode(frame.getContext()) ? DARK_BOTTOM_NAV : LIGHT_BOTTOM_NAV;
            }
            timelineDockLine.setColor(color);
            int y = frame.getHeight() - frame.getPaddingBottom() - inset - nativeBarHeight;
            timelineDockLine.setBounds(frame.getPaddingLeft() + dockWidth, y,
                frame.getWidth() - frame.getPaddingRight(), y + Math.max(1, dp(frame, 1)));
            if (!timelineDockLineShown) frame.getOverlay().add(timelineDockLine);
            timelineDockLineShown = true;
        }

        /**
         * Messages multi-select: MessagesView builds the bottom action bar (layout
         * tab_msg_bottom_action_layout: a LinearLayout with action_delete, action_mark_as_read, ...) and
         * adds it straight to this frame; leaving the mode removes it again. The pill hides meanwhile.
         */
        private void updateMultiSelect() {
            if (glass == null || actionDeleteId == 0) return;
            boolean shown = false;
            for (int index = 0; index < frame.getChildCount() && !shown; index++) {
                View child = frame.getChildAt(index);
                if (child == glass || child == pager || !(child instanceof LinearLayout)) continue;
                if (child.getVisibility() == View.GONE) continue;
                shown = child.findViewById(actionDeleteId) != null
                    && (actionMarkReadId == 0 || child.findViewById(actionMarkReadId) != null);
            }
            int visibility = shown ? View.INVISIBLE : View.VISIBLE;
            if (FoldMessages.hasFullScreenPhotoEditor(pager)) visibility = View.INVISIBLE;
            if (glass.getVisibility() != visibility) glass.setVisibility(visibility);
        }

        private void scheduleWalk() {
            if (walkPending || glass == null) return;
            walkPending = true;
            glass.post(walk);
        }

        /**
         * Pages are created lazily (a loading view first), and nested pagers create theirs later
         * still, so this runs again after every layout pass. Applied values are remembered per view;
         * a view is only touched again when the overlap changed or its own value was reset.
         */
        private void walkPages() {
            walkPending = false;
            try {
                if (pager.getHeight() <= 0) return;
                pager.getLocationOnScreen(location);
                int pagerBottom = location[1] + pager.getHeight();
                visit(pager, pagerBottom, overlap(), 0);
            } catch (RuntimeException | LinkageError failure) {
                ZenLog.swallowedOnce(Patch.LIQUID_GLASS_NAVIGATION_BAR, TAG, "content padding failed", failure);
            }
        }

        private void visit(View view, int pagerBottom, int overlap, int depth) {
            if (FoldMessages.isChatColumn(view)) return;
            int viewId = view.getId();
            if (viewId != View.NO_ID && isOverlay(viewId)) {
                lift(view, overlap);
                return;
            }
            if (view instanceof ViewStub || view.getVisibility() == View.GONE) return;
            if (view != pager && isScroller(view)) {
                if (reachesBottom(view, pagerBottom)) {
                    // ScrollView.onInterceptTouchEvent bails out while canScrollVertically(1) is
                    // false, and that check compares the child's bottom with the full height,
                    // ignoring bottom padding. Content that only overflows because of our padding
                    // (tab Me) then never scrolls on a drag, so grow the child instead.
                    ScrollView scroll = view instanceof ScrollView ? (ScrollView) view : null;
                    if (scroll != null && scroll.getChildCount() == 1) pad(scroll.getChildAt(0), overlap);
                    else pad(view, overlap);
                }
                return;
            }
            if (!(view instanceof ViewGroup) || depth > 24) return;
            ViewGroup group = (ViewGroup) view;
            for (int index = 0; index < group.getChildCount(); index++) {
                visit(group.getChildAt(index), pagerBottom, overlap, depth + 1);
            }
        }

        private boolean isOverlay(int viewId) {
            for (int overlay : overlayIds) {
                if (overlay != 0 && overlay == viewId) return true;
            }
            return false;
        }

        /** Tall scrollers whose bottom edge is the pager's bottom (within 2dp) slide under the pill. */
        private boolean reachesBottom(View view, int pagerBottom) {
            if (view.getHeight() < pager.getHeight() / 3) return false;
            view.getLocationOnScreen(location);
            return Math.abs(location[1] + view.getHeight() - pagerBottom) <= dp(view, 2);
        }

        /** Bottom padding = its own padding + overlap; the list draws under the pill (clipToPadding off). */
        private void pad(View view, int overlap) {
            int current = view.getPaddingBottom();
            int[] state = paddedViews.get(view);
            int original = state != null && current == state[1] ? state[0] : current;
            int wanted = original + overlap;
            if (state != null && current == wanted) return;
            paddedViews.put(view, new int[] { original, wanted });
            view.setPadding(view.getPaddingLeft(), view.getPaddingTop(), view.getPaddingRight(), wanted);
            if (view instanceof ViewGroup) ((ViewGroup) view).setClipToPadding(false);
        }

        /**
         * Bottom-anchored overlays (Messages bottom_banner and the undo-delete stub, Contacts
         * banner_bottom) get a bottom margin instead. A ViewStub hands its LayoutParams to the view
         * it inflates, so lifting the stub lifts that view too.
         */
        private void lift(View view, int overlap) {
            ViewGroup.LayoutParams params = view.getLayoutParams();
            if (!(params instanceof ViewGroup.MarginLayoutParams)) return;
            ViewGroup.MarginLayoutParams margins = (ViewGroup.MarginLayoutParams) params;
            int[] state = liftedViews.get(view);
            int original = state != null && margins.bottomMargin == state[1] ? state[0] : margins.bottomMargin;
            int wanted = original + overlap;
            if (state != null && margins.bottomMargin == wanted) return;
            liftedViews.put(view, new int[] { original, wanted });
            margins.bottomMargin = wanted;
            view.setLayoutParams(margins);
        }
    }

    // ==================== helpers ====================

    private static final Map<Class<?>, Boolean> SCROLLER_CLASSES = new HashMap<>();

    /** ListView/GridView, ScrollView, and (by class name, no compile-time dependency) RecyclerView and NestedScrollView. */
    private static boolean isScroller(View view) {
        if (view instanceof AbsListView || view instanceof ScrollView) return true;
        Class<?> type = view.getClass();
        Boolean known = SCROLLER_CLASSES.get(type);
        if (known != null) return known;
        boolean scroller = false;
        for (Class<?> current = type; current != null && current != View.class; current = current.getSuperclass()) {
            String name = current.getName();
            if (name.equals("androidx.recyclerview.widget.RecyclerView")
                    || name.equals("androidx.core.widget.NestedScrollView")) {
                scroller = true;
                break;
            }
        }
        SCROLLER_CLASSES.put(type, scroller);
        return scroller;
    }

    /** The bar colour from the theme attribute ?BottomNav (light, dark and the AMOLED patch's colour). */
    private static void applyTint(LiquidGlassView view, Context context, GlassConfig config, boolean dark) {
        int color = 0;
        boolean resolved = false;
        int attr = context.getResources().getIdentifier("BottomNav", "attr", context.getPackageName());
        if (attr != 0) {
            TypedValue value = new TypedValue();
            if (context.getTheme().resolveAttribute(attr, value, true)) {
                if (value.type >= TypedValue.TYPE_FIRST_COLOR_INT && value.type <= TypedValue.TYPE_LAST_COLOR_INT) {
                    color = value.data;
                    resolved = true;
                } else if (value.resourceId != 0) {
                    color = context.getColor(value.resourceId);
                    resolved = true;
                }
            }
        }
        if (!resolved) color = dark ? DARK_BOTTOM_NAV : LIGHT_BOTTOM_NAV;
        int rgb = !dark && "zen_blue_dock".equals(view.getTag()) ? 0x000068FF
            : dark ? color & 0x00FFFFFF : 0x00FFFFFF;
        int lensAlpha = config.tintAlpha(dark);
        int glassAlpha = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ? lensAlpha : FLAT_TINT_ALPHA;
        int hairline = dark ? 0x26FFFFFF : 0x14000000;
        view.setTints((glassAlpha << 24) | rgb, (FLAT_TINT_ALPHA << 24) | rgb, hairline);
        if (Color.alpha(color) == 0) {
            ZenLog.w(Patch.LIQUID_GLASS_NAVIGATION_BAR, TAG, "?BottomNav resolved to a transparent colour");
        }
    }

    /**
     * The opaque colour behind the pager on screen: the first opaque ColorDrawable background of the
     * frame or an ancestor, else the theme's windowBackground, else an opaque ?BottomNav-like default.
     */
    private static int baseColor(View frame, Context context) {
        for (View view = frame; view != null; view = view.getParent() instanceof View ? (View) view.getParent() : null) {
            if (view.getBackground() instanceof ColorDrawable) {
                int color = ((ColorDrawable) view.getBackground()).getColor();
                if (Color.alpha(color) == 0xFF) return color;
            }
        }
        TypedValue value = new TypedValue();
        if (context.getTheme().resolveAttribute(android.R.attr.windowBackground, value, true)) {
            if (value.type >= TypedValue.TYPE_FIRST_COLOR_INT && value.type <= TypedValue.TYPE_LAST_COLOR_INT
                    && Color.alpha(value.data) == 0xFF) {
                return value.data;
            }
            if (value.resourceId != 0) {
                try {
                    Drawable drawable = context.getDrawable(value.resourceId);
                    if (drawable instanceof ColorDrawable && Color.alpha(((ColorDrawable) drawable).getColor()) == 0xFF) {
                        return ((ColorDrawable) drawable).getColor();
                    }
                } catch (RuntimeException ignored) {
                    // Not a drawable (or not loadable here); use the default below.
                }
            }
        }
        return ZaloUi.isDarkMode(context) ? 0xFF1E1E1E : Color.WHITE;
    }

    /** MainTabFrameLayout.getBottomSpacing() (a real, public name); falls back to the last inset seen. */
    private static int bottomSpacing(View frame, int fallback) {
        if (!bottomSpacingLookupFailed) {
            try {
                if (bottomSpacingGetter == null) bottomSpacingGetter = frame.getClass().getMethod("getBottomSpacing");
                return (Integer) bottomSpacingGetter.invoke(frame);
            } catch (ReflectiveOperationException | RuntimeException failure) {
                bottomSpacingLookupFailed = true;
                ZenLog.swallowedOnce(Patch.LIQUID_GLASS_NAVIGATION_BAR, TAG,
                    "MainTabFrameLayout.getBottomSpacing unavailable, using the last inset", failure);
            }
        }
        return Math.max(0, fallback);
    }

    private static View directChild(ViewGroup parent, int childId) {
        if (childId == 0) return null;
        for (int index = 0; index < parent.getChildCount(); index++) {
            View child = parent.getChildAt(index);
            if (child.getId() == childId) return child;
        }
        return null;
    }

    private static int id(View view, String name) {
        Context context = view.getContext();
        return context.getResources().getIdentifier(name, "id", context.getPackageName());
    }

    static int dp(View view, int value) {
        return Math.round(value * view.getResources().getDisplayMetrics().density);
    }

    static float dpf(View view, float value) {
        return value * view.getResources().getDisplayMetrics().density;
    }
}
