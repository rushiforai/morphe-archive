package app.template.extension.zalo.navigation;

import android.app.Activity;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.Color;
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

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.navigation.liquidglass.LiquidGlassView;
import app.template.extension.zalo.settings.NezumiPrefs;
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
    private static final int SIDE_MARGIN_DP = 16;
    private static final int BOTTOM_GAP_DP = 12;
    /**
     * Extra space between a lifted snackbar and the pill. Zalo already offsets the snackbar 12dp
     * above its parent's bottom (translationY), which is gap enough on its own.
     */
    private static final int SNACKBAR_GAP_DP = 0;
    private static final String SNACKBAR_LAYOUT = "com.zing.zalo.zdesign.component.Snackbar$SnackbarLayout";
    private static final String SNACKBAR_LAYOUT_LEGACY = "com.zing.zalo.uicontrol.Snackbar$SnackbarLayout";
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

    /** Wrapped screens, keyed by their MainTabFrameLayout root. */
    private static final Map<View, Screen> SCREENS = new WeakHashMap<>();
    private static Method bottomSpacingGetter;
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
            for (Screen screen : new ArrayList<>(SCREENS.values())) {
                try {
                    screen.applyConfig(config);
                } catch (RuntimeException | LinkageError failure) {
                    NezumiLog.swallowedOnce(Patch.LIQUID_GLASS_NAVIGATION_BAR, TAG, "live config update failed", failure);
                }
            }
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.e(Patch.LIQUID_GLASS_NAVIGATION_BAR, TAG, "applyConfig failed", failure);
        }
    }

    // ==================== configuration ====================

    /**
     * The user-adjustable look of the bar, backed by the NezumiPrefs liquid_glass_* keys. The
     * defaults are the tuned values the bar shipped with (see the liquid-glass notes).
     */
    public static final class GlassConfig {
        public static final int MAX_BLUR_DP = 8;
        public static final int MAX_REFRACT_DP = 24;
        public static final int MAX_TINT = 80;
        public static final int MAX_DISPERSION = 100;
        public static final int DEFAULT_BLUR_DP = 2;
        public static final int DEFAULT_REFRACT_DP = 14;
        /** 0x60 / 255 and 0x48 / 255, rounded to whole percent. */
        public static final int DEFAULT_TINT_LIGHT = 38;
        public static final int DEFAULT_TINT_DARK = 28;
        /** Percent of {@link #FULL_DISPERSION}; 44 % = 0.22. */
        public static final int DEFAULT_DISPERSION = 44;
        /** Shader dispersion at 100 %. */
        public static final float FULL_DISPERSION = 0.5f;

        /** Look presets: Clear, Balanced (= the defaults), Frosted; {blur, refract, tintLight, tintDark, dispersion}. */
        public static final int PRESET_CLEAR = 0;
        public static final int PRESET_BALANCED = 1;
        public static final int PRESET_FROSTED = 2;
        private static final int[][] PRESETS = {
            { 0, 18, 24, 18, 60 },
            { DEFAULT_BLUR_DP, DEFAULT_REFRACT_DP, DEFAULT_TINT_LIGHT, DEFAULT_TINT_DARK, DEFAULT_DISPERSION },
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
            config.blurDp = clamp(NezumiPrefs.integer(context, NezumiPrefs.LIQUID_GLASS_BLUR_DP, DEFAULT_BLUR_DP), MAX_BLUR_DP);
            config.refractDp = clamp(NezumiPrefs.integer(context, NezumiPrefs.LIQUID_GLASS_REFRACT_DP, DEFAULT_REFRACT_DP), MAX_REFRACT_DP);
            config.tintLight = clamp(NezumiPrefs.integer(context, NezumiPrefs.LIQUID_GLASS_TINT_LIGHT, DEFAULT_TINT_LIGHT), MAX_TINT);
            config.tintDark = clamp(NezumiPrefs.integer(context, NezumiPrefs.LIQUID_GLASS_TINT_DARK, DEFAULT_TINT_DARK), MAX_TINT);
            config.dispersion = clamp(NezumiPrefs.integer(context, NezumiPrefs.LIQUID_GLASS_DISPERSION, DEFAULT_DISPERSION), MAX_DISPERSION);
            config.drop = NezumiPrefs.bool(context, NezumiPrefs.LIQUID_GLASS_DROP, true);
            config.drag = NezumiPrefs.bool(context, NezumiPrefs.LIQUID_GLASS_DRAG, true);
            config.press = NezumiPrefs.bool(context, NezumiPrefs.LIQUID_GLASS_PRESS, true);
            return config;
        }

        public void save(Context context) {
            NezumiPrefs.of(context).edit()
                .putInt(NezumiPrefs.LIQUID_GLASS_BLUR_DP, blurDp)
                .putInt(NezumiPrefs.LIQUID_GLASS_REFRACT_DP, refractDp)
                .putInt(NezumiPrefs.LIQUID_GLASS_TINT_LIGHT, tintLight)
                .putInt(NezumiPrefs.LIQUID_GLASS_TINT_DARK, tintDark)
                .putInt(NezumiPrefs.LIQUID_GLASS_DISPERSION, dispersion)
                .putBoolean(NezumiPrefs.LIQUID_GLASS_DROP, drop)
                .putBoolean(NezumiPrefs.LIQUID_GLASS_DRAG, drag)
                .putBoolean(NezumiPrefs.LIQUID_GLASS_PRESS, press)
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
    public static void applyLook(LiquidGlassView view, Context themed, GlassConfig config, boolean dark) {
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
    public static void applyThemeEdge(LiquidGlassView view, boolean dark) {
        if (dark) return;
        view.setLensHairline(true);
        view.setElevation(dp(view, LIGHT_ELEVATION_DP));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            view.setOutlineAmbientShadowColor(0x26000000);
            view.setOutlineSpotShadowColor(0x40000000);
        }
    }

    // ==================== hooks ====================

    /** End of MainTabView.onCreateView; {@code root} is the inflated MainTabFrameLayout. */
    public static void wrap(View root) {
        try {
            if (!(root instanceof ViewGroup) || SCREENS.containsKey(root)) return;
            if (!NezumiPrefs.bool(root.getContext(), NezumiPrefs.LIQUID_GLASS_NAV, true)) return;
            ViewGroup frame = (ViewGroup) root;
            View tab = directChild(frame, id(root, "sliding_tabs"));
            View pager = directChild(frame, id(root, "pager"));
            if (tab == null || pager == null) {
                NezumiLog.w(Patch.LIQUID_GLASS_NAVIGATION_BAR, TAG, "tab bar or pager not found, keeping the original bar");
                return;
            }
            Screen screen = new Screen(frame, tab, pager);
            screen.install();
            SCREENS.put(root, screen);
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.e(Patch.LIQUID_GLASS_NAVIGATION_BAR, TAG, "wrap failed, keeping the original bar", failure);
        }
    }

    /** End of MainTabView's inset handler; {@code tab} is CustomMainTab, {@code inset} the bottom inset (px). */
    public static void onInsets(View tab, int inset) {
        try {
            Screen screen = tab != null && tab.getParent() instanceof LiquidGlassView
                ? SCREENS.get(((View) tab.getParent()).getParent()) : null;
            if (screen != null) screen.applyInset(inset);
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.LIQUID_GLASS_NAVIGATION_BAR, TAG, "inset update failed", failure);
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
        return height + screen.barHeight + bottomSpacing(frame, screen.inset);
    }

    // ==================== screen state ====================

    /**
     * Bottom margin for a snackbar. {@code originalBottomOnScreen} is where its bottom edge sits with
     * Zalo's own margin; it is only lifted (by the pill overlap plus a gap) while the pill is visible
     * and that edge falls inside the pill's area. Otherwise the original margin is kept/restored.
     */
    static int snackbarBottomMargin(int originalMargin, boolean pillVisible, int originalBottomOnScreen,
            int pillTop, int overlap, int gap) {
        if (!pillVisible || originalBottomOnScreen <= pillTop) return originalMargin;
        return originalMargin + overlap + gap;
    }

    private static boolean isSnackbar(View view) {
        String name = view.getClass().getName();
        return name.equals(SNACKBAR_LAYOUT) || name.equals(SNACKBAR_LAYOUT_LEGACY);
    }

    private static final class Screen implements ViewTreeObserver.OnGlobalLayoutListener {
        private final ViewGroup frame;
        private final View tab;
        private final View pager;
        private final int barHeight;
        private final int sideMargin;
        private final int bottomGap;
        private final int actionDeleteId;
        private final int actionMarkReadId;
        private final int[] overlayIds;
        private LiquidGlassView glass;
        private GlassTabIndicator indicator;
        private int inset;
        private boolean walkPending;
        private ViewTreeObserver observer;

        private final Map<View, int[]> paddedViews = new WeakHashMap<>();
        private final Map<View, int[]> liftedViews = new WeakHashMap<>();
        private final int[] location = new int[2];
        private final Runnable walk = this::walkPages;

        /**
         * FrameLayouts seen while walking the pages: the parents zdesign snackbars get added to.
         * Weak, so closed pages are not kept alive.
         */
        private final Set<ViewGroup> snackbarHosts = Collections.newSetFromMap(new WeakHashMap<>());
        private final Map<View, int[]> snackbarMargins = new WeakHashMap<>();
        private final int[] snackbarLocation = new int[2];
        private final int[] pillLocation = new int[2];
        private WeakReference<ViewGroup> contentRef;

        /**
         * A pre-draw listener instead of OnHierarchyChangeListener: that one has a single slot per
         * ViewGroup (setting it would replace Zalo's own) and its current value is only reachable
         * through a hidden field. Pre-draw runs after the snackbar's first layout and before its
         * first frame; returning false after a margin change skips that frame, so there is no jump.
         */
        private final ViewTreeObserver.OnPreDrawListener snackbarGuard = () -> {
            try {
                return !liftSnackbars();
            } catch (RuntimeException | LinkageError failure) {
                NezumiLog.swallowedOnce(Patch.LIQUID_GLASS_NAVIGATION_BAR, TAG, "snackbar lift failed", failure);
                return true;
            }
        };

        Screen(ViewGroup frame, View tab, View pager) {
            this.frame = frame;
            this.tab = tab;
            this.pager = pager;
            Resources res = frame.getResources();
            int dimen = res.getIdentifier("height_tab_main", "dimen", frame.getContext().getPackageName());
            ViewGroup.LayoutParams params = tab.getLayoutParams();
            // height_tab_main is exactly what onMeasure subtracts; the XML height is the same dimen.
            barHeight = dimen != 0 ? res.getDimensionPixelSize(dimen)
                : params != null && params.height > 0 ? params.height : dp(frame, 52);
            sideMargin = dp(frame, SIDE_MARGIN_DP);
            bottomGap = dp(frame, BOTTOM_GAP_DP);
            actionDeleteId = id(frame, "action_delete");
            actionMarkReadId = id(frame, "action_mark_as_read");
            overlayIds = new int[] {
                id(frame, "bottom_banner"), id(frame, "stub_undo_delete_conversation"), id(frame, "banner_bottom"),
            };
        }

        void install() {
            Context context = frame.getContext();
            LiquidGlassView view = new LiquidGlassView(context);
            view.setElevation(0f);
            view.setCornerRadius(barHeight / 2f);
            view.setBackdropSource(pager);
            int base = baseColor(frame, tab.getContext());
            view.setBackdropBaseColor(base);
            view.setDynamicBackground(true);
            boolean dark = ZaloUi.isDarkMode(tab.getContext());
            GlassConfig config = GlassConfig.fromPrefs(context);
            applyLook(view, tab.getContext(), config, dark);
            applyThemeEdge(view, dark);

            FrameLayout.LayoutParams glassParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, barHeight, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
            glassParams.leftMargin = sideMargin;
            glassParams.rightMargin = sideMargin;
            glassParams.bottomMargin = bottomGap;

            int index = frame.indexOfChild(tab);
            ViewGroup.LayoutParams originalTabParams = tab.getLayoutParams();
            frame.removeViewAt(index);
            try {
                // The bar's own background (white_top_line: ?BottomNav fill + top separator) and its
                // 6dp elevation come only from XML; the glass draws the fill now.
                tab.setBackground(null);
                tab.setElevation(0f);
                view.addView(tab, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, barHeight));
                if (tab instanceof ViewGroup) {
                    try {
                        indicator = GlassTabIndicator.attach(view, (ViewGroup) tab, pager, base, dark);
                        if (indicator != null) indicator.applyConfig(config);
                    } catch (RuntimeException | LinkageError failure) {
                        // The drop is decoration; the glass bar works without it.
                        NezumiLog.swallowedOnce(Patch.LIQUID_GLASS_NAVIGATION_BAR, TAG, "tab indicator failed", failure);
                    }
                }
                frame.addView(view, index, glassParams);
            } catch (RuntimeException failure) {
                // Put the original bar back where it was before giving up.
                if (tab.getParent() instanceof ViewGroup) ((ViewGroup) tab.getParent()).removeView(tab);
                if (view.getParent() == frame) frame.removeView(view);
                frame.addView(tab, index, originalTabParams);
                throw failure;
            }
            glass = view;
            view.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override
                public void onViewAttachedToWindow(View attached) {
                    ViewTreeObserver current = frame.getViewTreeObserver();
                    if (observer != current && current.isAlive()) {
                        current.addOnGlobalLayoutListener(Screen.this);
                        current.addOnPreDrawListener(snackbarGuard);
                        observer = current;
                    }
                    scheduleWalk();
                }

                @Override
                public void onViewDetachedFromWindow(View detached) {
                    if (observer != null && observer.isAlive()) {
                        observer.removeOnGlobalLayoutListener(Screen.this);
                        observer.removeOnPreDrawListener(snackbarGuard);
                    }
                    observer = null;
                }
            });
        }

        /** Live update from the customize dialog. */
        void applyConfig(GlassConfig config) {
            if (glass == null) return;
            applyLook(glass, tab.getContext(), config, ZaloUi.isDarkMode(tab.getContext()));
            if (indicator != null) indicator.applyConfig(config);
        }

        void applyInset(int bottomInset) {
            ViewGroup.LayoutParams tabParams = tab.getLayoutParams();
            if (tabParams != null && tabParams.height != barHeight) {
                tabParams.height = barHeight;
                tab.setLayoutParams(tabParams);
            }
            ViewGroup.LayoutParams params = glass.getLayoutParams();
            if (params instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams margins = (ViewGroup.MarginLayoutParams) params;
                int bottom = Math.max(0, bottomInset) + bottomGap;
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
            return barHeight + bottomGap + Math.max(0, inset);
        }

        @Override
        public void onGlobalLayout() {
            updateMultiSelect();
            scheduleWalk();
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
                NezumiLog.swallowedOnce(Patch.LIQUID_GLASS_NAVIGATION_BAR, TAG, "content padding failed", failure);
            }
        }

        private void visit(View view, int pagerBottom, int overlap, int depth) {
            int viewId = view.getId();
            if (viewId != View.NO_ID && isOverlay(viewId)) {
                lift(view, overlap);
                return;
            }
            if (view instanceof ViewStub || view.getVisibility() == View.GONE) return;
            if (view instanceof FrameLayout) snackbarHosts.add((FrameLayout) view);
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

        /** Returns true when a snackbar margin changed (the frame is then redrawn after relayout). */
        private boolean liftSnackbars() {
            if (glass == null || glass.getHeight() <= 0) return false;
            boolean pillVisible = glass.getVisibility() == View.VISIBLE && glass.isAttachedToWindow();
            if (!pillVisible && snackbarMargins.isEmpty()) return false;
            glass.getLocationOnScreen(pillLocation);
            int pillTop = pillLocation[1];
            boolean changed = false;
            for (ViewGroup host : new ArrayList<>(snackbarHosts)) {
                changed |= liftSnackbarsIn(host, pillVisible, pillTop);
            }
            ViewGroup content = contentRef != null ? contentRef.get() : null;
            if (content == null) {
                Activity activity = ZaloEnv.activityOf(frame.getContext());
                View found = activity != null ? activity.findViewById(android.R.id.content) : null;
                if (found instanceof ViewGroup) {
                    content = (ViewGroup) found;
                    contentRef = new WeakReference<>(content);
                }
            }
            if (content != null && !snackbarHosts.contains(content)) {
                changed |= liftSnackbarsIn(content, pillVisible, pillTop);
            }
            return changed;
        }

        private boolean liftSnackbarsIn(ViewGroup host, boolean pillVisible, int pillTop) {
            boolean changed = false;
            for (int index = 0; index < host.getChildCount(); index++) {
                View child = host.getChildAt(index);
                if (!isSnackbar(child)) continue;
                ViewGroup.LayoutParams params = child.getLayoutParams();
                if (!(params instanceof ViewGroup.MarginLayoutParams)) continue;
                ViewGroup.MarginLayoutParams margins = (ViewGroup.MarginLayoutParams) params;
                int[] state = snackbarMargins.get(child);
                int original = state != null && margins.bottomMargin == state[1] ? state[0] : margins.bottomMargin;
                // Where the bottom edge sits with Zalo's own margin (translationY is left alone).
                host.getLocationOnScreen(snackbarLocation);
                int originalBottom = snackbarLocation[1] + host.getHeight() - original;
                int wanted = snackbarBottomMargin(original, pillVisible, originalBottom, pillTop,
                    overlap(), dp(child, SNACKBAR_GAP_DP));
                if (margins.bottomMargin == wanted) continue;
                if (wanted == original) snackbarMargins.remove(child);
                else snackbarMargins.put(child, new int[] { original, wanted });
                margins.bottomMargin = wanted;
                child.setLayoutParams(margins);
                changed = true;
            }
            return changed;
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
        int rgb = color & 0x00FFFFFF;
        int lensAlpha = config.tintAlpha(dark);
        int glassAlpha = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ? lensAlpha : FLAT_TINT_ALPHA;
        int hairline = dark ? 0x26FFFFFF : 0x14000000;
        view.setTints((glassAlpha << 24) | rgb, (FLAT_TINT_ALPHA << 24) | rgb, hairline);
        if (Color.alpha(color) == 0) {
            NezumiLog.w(Patch.LIQUID_GLASS_NAVIGATION_BAR, TAG, "?BottomNav resolved to a transparent colour");
        }
    }

    /**
     * The opaque colour behind the pager on screen: the first opaque ColorDrawable background of the
     * frame or an ancestor, else the theme's windowBackground, else an opaque ?BottomNav-like default.
     */
    public static int baseColor(View frame, Context context) {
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
                NezumiLog.swallowedOnce(Patch.LIQUID_GLASS_NAVIGATION_BAR, TAG,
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

    public static int dp(View view, int value) {
        return Math.round(value * view.getResources().getDisplayMetrics().density);
    }

    static float dpf(View view, float value) {
        return value * view.getResources().getDisplayMetrics().density;
    }
}
