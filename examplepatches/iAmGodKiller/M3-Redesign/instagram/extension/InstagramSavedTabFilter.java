package app.morphe.extension.instagram.patches.savedtab;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.app.Fragment;
import android.app.FragmentManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.preference.Preference;
import android.preference.PreferenceCategory;
import android.preference.PreferenceFragment;
import android.preference.PreferenceScreen;
import android.preference.SwitchPreference;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Adds a customizable Saved bookmark tab button to Instagram's bottom tab bar ({@code tab_bar}).
 *
 * <p>Non-destructive overlay architecture:
 * <ul>
 *   <li>Never calls {@code tabBar.addView(...)} or mutates {@code tabBar.getChildCount()}, so
 *       Instagram's internal tab-bar iteration, Reels dark-mode switching, and {@code ProxyFrameLayout}
 *       casts can never crash.</li>
 *   <li>Creates an equal-width slot in {@code tab_bar} purely via {@link View#setTranslationX(float)}
 *       on visible native tabs (matching HushGram's own {@code GlassTabBar} approach) and places the
 *       Saved button in {@code tab_bar}'s parent container right above {@code tab_bar}, synchronized
 *       every pre-draw frame with {@code tab_bar}'s translation, scale, alpha, visibility, and
 *       HushGram's Glass / Liquid Glass / TabIcons styling.</li>
 *   <li>Cleans up the bottom navigation-bar edge of {@code SavedUrlHandlerActivity} so opening Saved
 *       never shows a stray black bar at the bottom edge of the screen.</li>
 *   <li>Integrates live "Show Saved tab on tab bar" and "Saved tab position" options into
 *       HushGram Settings &gt; Tab bar (build-time hook + runtime fallback) plus long-press quick menu.</li>
 * </ul>
 */
@SuppressWarnings({"unused", "deprecation"})
public final class InstagramSavedTabFilter {

    private static final String PREFS_NAME = "morphe_ig_saved_tab_prefs";
    private static final String PREF_ENABLED = "morphe_ig_saved_tab_enabled";
    private static final String PREF_POSITION = "morphe_ig_saved_tab_position";

    private static final String SAVED_TAB_TAG = "morphe_ig_saved_tab_overlay_button";
    private static final String EXTRA_OPENED_BY_SAVED_TAB = "morphe_ig_saved_tab_opened";

    // Instagram native resource ID names (stable across builds).
    private static final String ID_TAB_BAR = "tab_bar";
    private static final String ID_TAB_BAR_SHADOW = "tab_bar_shadow";
    private static final String ID_TAB_ICON = "tab_icon";
    private static final String ID_FEED_TAB = "feed_tab";
    private static final String ID_SEARCH_TAB = "search_tab";
    private static final String ID_CLIPS_TAB = "clips_tab";
    private static final String ID_PROFILE_TAB = "profile_tab";
    private static final String ID_LAYOUT_CONTAINER_MAIN = "layout_container_main";

    // Instagram native Saved URL handler constants (457+ and <=456.1).
    private static final String SAVED_LINK = "instagram://saved";
    private static final String SAVED_HANDLER_NEW =
            "com.instagram.save.urlhandlers.saved.SavedUrlHandlerActivity";
    private static final String SAVED_HANDLER_OLD =
            "com.instagram.urlhandlers.saved.SavedUrlHandlerActivity";
    private static final String LINK_BUNDLE_EXTRA = "com.instagram.url.extra.BUNDLE";
    private static final String SESSION_TOKEN_KEY = "IgSessionManager.SESSION_TOKEN_KEY";
    private static final String USER_SESSION_CLASS = "com.instagram.common.session.UserSession";
    // Recognized by HushGram's SavedHome when installed alongside this patch.
    private static final String HUSHGRAM_FROM_BOOKMARK = "hushgram_saved_from_bookmark";

    // Optional HushGram runtime interop class names (accessed purely via cached reflection).
    private static final String HUSHGRAM_PREF_FRAGMENT =
            "app.hushgram.extension.instagram.settings.HushgramPreferenceFragment";
    private static final String HUSHGRAM_TOGGLE_CLASS =
            "app.hushgram.extension.instagram.settings.HushgramPreferenceFragment$Toggle";
    private static final String HUSHGRAM_ROW_CLASS =
            "app.hushgram.extension.instagram.settings.HushgramPreferenceFragment$Row";
    private static final String HUSHGRAM_ACCENT_THEME =
            "app.hushgram.extension.instagram.misc.AccentTheme";

    public static final String POS_BEFORE_PROFILE = "before_profile";
    public static final String POS_AFTER_HOME = "after_home";
    public static final String POS_AFTER_SEARCH = "after_search";
    public static final String POS_MIDDLE = "middle";
    public static final String POS_END = "end";
    public static final String POS_START = "start";

    private static final String[] POSITION_VALUES = new String[]{
            POS_BEFORE_PROFILE,
            POS_AFTER_HOME,
            POS_AFTER_SEARCH,
            POS_MIDDLE,
            POS_END,
            POS_START,
    };

    private static final String[] POSITION_LABELS = new String[]{
            "Before Profile",
            "After Home",
            "After Search",
            "Middle",
            "End (after Profile)",
            "Start (before Home)",
    };

    private static final long LAYOUT_SYNC_THROTTLE_MS = 220L;

    private static final AtomicBoolean INSTALLED = new AtomicBoolean(false);
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    private static final Map<Activity, ActivityState> ACTIVITY_STATES =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<ViewGroup, TabBarAttachment> ATTACHED_BARS =
            Collections.synchronizedMap(new WeakHashMap<>());

    // Cached reflection lookups (avoid repeated Class.forName on draw/layout passes).
    private static volatile boolean accentMethodResolved;
    @Nullable
    private static volatile Method accentBarIconsMethod;
    private static volatile String cachedDiscoveredSavedHandler;

    private static final float[] MATRIX_VALUES = new float[9];

    private InstagramSavedTabFilter() {
    }

    /**
     * Overridden at patch time by {@code InstagramSavedTabPatch} from the Morphe patch option.
     */
    public static boolean defaultEnabled() {
        return true;
    }

    /**
     * Overridden at patch time by {@code InstagramSavedTabPatch} from the Morphe patch option.
     */
    public static String defaultPosition() {
        return POS_BEFORE_PROFILE;
    }

    /**
     * Entry point called from {@code InstagramAppShell.onCreate()}.
     */
    public static void install(@Nullable Context context) {
        if (context == null) return;
        try {
            Context appCtx = context.getApplicationContext();
            if (!(appCtx instanceof Application)) {
                if (context instanceof Application) {
                    appCtx = context;
                } else {
                    return;
                }
            }
            if (!INSTALLED.compareAndSet(false, true)) return;
            ((Application) appCtx).registerActivityLifecycleCallbacks(new LifecycleWatcher());
        } catch (Throwable ignored) {
        }
    }

    /**
     * Secondary entry point called from {@code InstagramMainActivity.onCreate(Bundle)}.
     */
    public static void onActivityReady(@Nullable Activity activity) {
        if (activity == null) return;
        try {
            install(activity.getApplicationContext());
            attachToActivity(activity);
        } catch (Throwable ignored) {
        }
    }

    /**
     * Build-time hook called at the end of HushGram's {@code TabBarCategory.add(...)} when both
     * HushGram and this patch are applied together in Morphe Manager.
     */
    public static void onHushgramTabBarCategory(
            @Nullable PreferenceScreen screen,
            @Nullable Context context
    ) {
        if (screen == null || context == null) return;
        try {
            if (screen.findPreference(PREF_ENABLED) != null) return;
            PreferenceCategory target = findOrCreateTabBarCategory(screen, context);
            if (target == null) return;
            addPreferencesToCategory(target, context);
        } catch (Throwable ignored) {
        }
    }

    // -------------------------------------------------------------------------
    // Preferences
    // -------------------------------------------------------------------------

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static boolean isEnabled(@Nullable Context context) {
        if (context == null) return defaultEnabled();
        try {
            return prefs(context).getBoolean(PREF_ENABLED, defaultEnabled());
        } catch (Throwable ignored) {
            return defaultEnabled();
        }
    }

    public static void setEnabled(@Nullable Context context, boolean enabled) {
        if (context == null) return;
        try {
            prefs(context).edit().putBoolean(PREF_ENABLED, enabled).apply();
            refreshAllActivities();
        } catch (Throwable ignored) {
        }
    }

    public static String getPosition(@Nullable Context context) {
        String fallback = normalizePosition(defaultPosition());
        if (context == null) return fallback;
        try {
            return normalizePosition(prefs(context).getString(PREF_POSITION, fallback));
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    public static void setPosition(@Nullable Context context, @Nullable String position) {
        if (context == null) return;
        try {
            String clean = normalizePosition(position);
            prefs(context).edit().putString(PREF_POSITION, clean).apply();
            refreshAllActivities();
        } catch (Throwable ignored) {
        }
    }

    private static String normalizePosition(@Nullable String raw) {
        if (raw == null) return POS_BEFORE_PROFILE;
        for (String valid : POSITION_VALUES) {
            if (valid.equals(raw)) return valid;
        }
        return POS_BEFORE_PROFILE;
    }

    private static String positionLabel(@Nullable String position) {
        String normalized = normalizePosition(position);
        for (int i = 0; i < POSITION_VALUES.length; i++) {
            if (POSITION_VALUES[i].equals(normalized)) {
                return POSITION_LABELS[i];
            }
        }
        return POSITION_LABELS[0];
    }

    private static int positionIndex(@Nullable String position) {
        String normalized = normalizePosition(position);
        for (int i = 0; i < POSITION_VALUES.length; i++) {
            if (POSITION_VALUES[i].equals(normalized)) return i;
        }
        return 0;
    }

    // -------------------------------------------------------------------------
    // Activity & Fragment lifecycle watching
    // -------------------------------------------------------------------------

    private static boolean isSavedScreenActivity(@NonNull Activity activity) {
        try {
            String cls = activity.getClass().getName();
            if (cls.endsWith("SavedUrlHandlerActivity")) return true;
            Intent intent = activity.getIntent();
            if (intent != null && intent.getBooleanExtra(EXTRA_OPENED_BY_SAVED_TAB, false)) {
                return true;
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    private static void attachToActivity(@NonNull Activity activity) {
        if (activity.isFinishing() || activity.isDestroyed()) return;

        // If this is the Saved screen opened from our Saved tab button, keep its bottom edge clean.
        if (isSavedScreenActivity(activity)) {
            attachSavedScreenEdgeFix(activity);
            return;
        }

        ActivityState state;
        synchronized (ACTIVITY_STATES) {
            state = ACTIVITY_STATES.get(activity);
            if (state == null) {
                state = new ActivityState(activity);
                ACTIVITY_STATES.put(activity, state);
            }
        }

        if (!state.fragmentCallbacksRegistered) {
            state.fragmentCallbacksRegistered = true;
            try {
                FragmentManager fm = activity.getFragmentManager();
                if (fm != null) {
                    fm.registerFragmentLifecycleCallbacks(
                            new HushgramSettingsFallbackWatcher(),
                            true
                    );
                }
            } catch (Throwable ignored) {
            }
        }

        if (!state.layoutWatcherRegistered && activity.getWindow() != null) {
            final View decor = activity.getWindow().getDecorView();
            if (decor != null) {
                state.layoutWatcherRegistered = true;
                final ActivityState capturedState = state;
                final WeakReference<Activity> actRef = new WeakReference<>(activity);
                decor.getViewTreeObserver().addOnGlobalLayoutListener(
                        new ViewTreeObserver.OnGlobalLayoutListener() {
                            @Override
                            public void onGlobalLayout() {
                                Activity act = actRef.get();
                                if (act == null || act.isFinishing() || act.isDestroyed()) {
                                    try {
                                        if (decor.getViewTreeObserver().isAlive()) {
                                            decor.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                                        }
                                    } catch (Throwable ignored) {
                                    }
                                    return;
                                }
                                long now = SystemClock.uptimeMillis();
                                if (now - capturedState.lastSyncMs < LAYOUT_SYNC_THROTTLE_MS) {
                                    if (!capturedState.trailingPosted) {
                                        capturedState.trailingPosted = true;
                                        decor.postDelayed(() -> {
                                            capturedState.trailingPosted = false;
                                            Activity a = actRef.get();
                                            if (a != null && !a.isFinishing() && !a.isDestroyed()) {
                                                capturedState.lastSyncMs = SystemClock.uptimeMillis();
                                                ensureTabBarAttached(a);
                                            }
                                        }, LAYOUT_SYNC_THROTTLE_MS);
                                    }
                                    return;
                                }
                                capturedState.lastSyncMs = now;
                                ensureTabBarAttached(act);
                            }
                        }
                );
            }
        }

        MAIN_HANDLER.post(() -> ensureTabBarAttached(activity));
    }

    private static void refreshAllActivities() {
        Runnable task = () -> {
            List<Activity> snapshot = new ArrayList<>();
            synchronized (ACTIVITY_STATES) {
                snapshot.addAll(ACTIVITY_STATES.keySet());
            }
            for (Activity activity : snapshot) {
                if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                    ensureTabBarAttached(activity);
                }
            }
        };
        if (Looper.myLooper() == Looper.getMainLooper()) {
            task.run();
        } else {
            MAIN_HANDLER.post(task);
        }
    }

    // -------------------------------------------------------------------------
    // Saved screen bottom-edge black bar fix (SavedUrlHandlerActivity only)
    // -------------------------------------------------------------------------

    private static void attachSavedScreenEdgeFix(@NonNull Activity activity) {
        ActivityState state;
        synchronized (ACTIVITY_STATES) {
            state = ACTIVITY_STATES.get(activity);
            if (state == null) {
                state = new ActivityState(activity);
                ACTIVITY_STATES.put(activity, state);
            }
        }

        fixSavedScreenBottomEdge(activity);

        if (!state.savedEdgeWatcherRegistered && activity.getWindow() != null) {
            final View decor = activity.getWindow().getDecorView();
            if (decor != null) {
                state.savedEdgeWatcherRegistered = true;
                final WeakReference<Activity> actRef = new WeakReference<>(activity);
                final ActivityState capturedState = state;
                decor.getViewTreeObserver().addOnGlobalLayoutListener(
                        new ViewTreeObserver.OnGlobalLayoutListener() {
                            @Override
                            public void onGlobalLayout() {
                                Activity act = actRef.get();
                                if (act == null || act.isFinishing() || act.isDestroyed()) {
                                    try {
                                        if (decor.getViewTreeObserver().isAlive()) {
                                            decor.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                                        }
                                    } catch (Throwable ignored) {
                                    }
                                    return;
                                }
                                long now = SystemClock.uptimeMillis();
                                if (now - capturedState.lastSyncMs < 150L) return;
                                capturedState.lastSyncMs = now;
                                fixSavedScreenBottomEdge(act);
                            }
                        }
                );
                decor.post(() -> {
                    Activity a = actRef.get();
                    if (a != null && !a.isFinishing() && !a.isDestroyed()) {
                        fixSavedScreenBottomEdge(a);
                    }
                });
            }
        }
    }

    private static void fixSavedScreenBottomEdge(@NonNull Activity activity) {
        try {
            Window window = activity.getWindow();
            if (window == null) return;
            View decor = window.getDecorView();
            if (decor == null) return;

            boolean isNight = (activity.getResources().getConfiguration().uiMode
                    & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;

            // 1. Make system navigation bar completely transparent (no opaque black scrim).
            window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_NAVIGATION);
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setNavigationBarColor(Color.TRANSPARENT);
            if (Build.VERSION.SDK_INT >= 29) {
                window.setNavigationBarContrastEnforced(false);
            }

            if (Build.VERSION.SDK_INT >= 30) {
                WindowInsetsController controller = window.getInsetsController();
                if (controller != null) {
                    int lightNav = WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                    controller.setSystemBarsAppearance(isNight ? 0 : lightNav, lightNav);
                }
            } else {
                int flags = decor.getSystemUiVisibility();
                if (isNight) {
                    flags &= ~View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
                } else {
                    flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
                }
                decor.setSystemUiVisibility(flags);
            }

            View navBg = decor.findViewById(android.R.id.navigationBarBackground);
            if (navBg != null) {
                navBg.setBackgroundColor(Color.TRANSPARENT);
                navBg.setAlpha(0f);
            }

            // 2. Determine the Saved screen's actual surface background color and apply it to the
            // window/decor so any bottom inset matches the Saved background instead of black.
            View content = decor.findViewById(android.R.id.content);
            int decorH = decor.getHeight();
            Integer surfaceColor = findSurfaceBackgroundColor(content, isNight, decorH);
            if (surfaceColor == null) {
                surfaceColor = isNight ? 0xFF0C1014 : Color.WHITE;
            }
            ActivityState state = ACTIVITY_STATES.get(activity);
            if (state == null || state.lastSavedSurfaceColor != surfaceColor) {
                window.setBackgroundDrawable(new ColorDrawable(surfaceColor));
                if (state != null) {
                    state.lastSavedSurfaceColor = surfaceColor;
                }
            }

            // 3. Clear any stray bottom margin/shadow when no tab_bar is shown on Saved.
            int tabBarId = resolveId(activity, ID_TAB_BAR);
            View tabBar = tabBarId != 0 ? decor.findViewById(tabBarId) : null;
            boolean hasVisibleTabBar = tabBar != null && tabBar.getVisibility() == View.VISIBLE
                    && tabBar.getHeight() > 0;
            if (!hasVisibleTabBar) {
                int shadowId = resolveId(activity, ID_TAB_BAR_SHADOW);
                View shadow = shadowId != 0 ? decor.findViewById(shadowId) : null;
                if (shadow != null && shadow.getVisibility() != View.GONE) {
                    shadow.setVisibility(View.GONE);
                }

                int mainId = resolveId(activity, ID_LAYOUT_CONTAINER_MAIN);
                View mainContainer = mainId != 0 ? decor.findViewById(mainId) : null;
                if (mainContainer != null
                        && mainContainer.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
                    ViewGroup.MarginLayoutParams mlp =
                            (ViewGroup.MarginLayoutParams) mainContainer.getLayoutParams();
                    if (mlp.bottomMargin > 0) {
                        mlp.bottomMargin = 0;
                        mainContainer.setLayoutParams(mlp);
                    }
                }
                if (content instanceof ViewGroup) {
                    cleanStrayBottomBarInSavedTree(
                            (ViewGroup) content,
                            decorH,
                            getNavBarInsetBottom(decor),
                            surfaceColor,
                            0
                    );
                }
            }
        } catch (Throwable ignored) {
        }
    }

    @Nullable
    private static Integer findSurfaceBackgroundColor(
            @Nullable View root,
            boolean isNight,
            int decorHeight
    ) {
        if (root == null) return null;
        int minHeight = decorHeight > 0 ? (decorHeight / 2) : 0;
        int[] best = new int[]{0, -1, 0}; // [found(0/1), depth, color]
        findDeepestSurfaceColor(root, isNight, minHeight, 0, best);
        return best[0] == 1 ? best[2] : null;
    }

    private static void findDeepestSurfaceColor(
            @NonNull View view,
            boolean isNight,
            int minHeight,
            int depth,
            @NonNull int[] best
    ) {
        if (depth > 8 || view.getVisibility() != View.VISIBLE) return;
        if (minHeight > 0 && view.getHeight() > 0 && view.getHeight() < minHeight) return;

        Integer c = extractOpaqueBackgroundColor(view);
        if (c != null) {
            double lum = (0.299 * Color.red(c)
                    + 0.587 * Color.green(c)
                    + 0.114 * Color.blue(c)) / 255.0;
            boolean matchesTheme = isNight ? lum < 0.35 : lum > 0.65;
            if (matchesTheme && depth >= best[1]) {
                best[0] = 1;
                best[1] = depth;
                best[2] = c;
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            for (int i = 0; i < vg.getChildCount(); i++) {
                findDeepestSurfaceColor(vg.getChildAt(i), isNight, minHeight, depth + 1, best);
            }
        }
    }

    private static void cleanStrayBottomBarInSavedTree(
            @NonNull ViewGroup group,
            int decorHeight,
            int navInsetBottom,
            int surfaceColor,
            int depth
    ) {
        if (depth > 10 || decorHeight <= 0) return;
        float density = group.getResources().getDisplayMetrics().density;
        int maxBarH = Math.max(navInsetBottom, Math.round(56f * density)) + Math.round(16f * density);

        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child.getVisibility() != View.VISIBLE) continue;

            // Allow RecyclerView/scrolling grids to draw behind the transparent bottom gesture pill.
            String clsName = child.getClass().getName();
            if (child instanceof ViewGroup
                    && (clsName.contains("RecyclerView") || clsName.contains("ListView"))) {
                ViewGroup vg = (ViewGroup) child;
                if (vg.getClipToPadding()) {
                    vg.setClipToPadding(false);
                }
            }

            // Neutralize any non-interactive solid black spacer strip pinned to the bottom edge
            // when the Saved surface itself is not pure black.
            if (surfaceColor != Color.BLACK
                    && !(child instanceof ViewGroup && ((ViewGroup) child).getChildCount() > 0)
                    && !child.isClickable()
                    && child.getHeight() > 0
                    && child.getHeight() <= maxBarH
                    && child.getWidth() >= group.getWidth() - Math.round(8f * density)) {
                int[] loc = new int[2];
                child.getLocationInWindow(loc);
                int bottom = loc[1] + child.getHeight();
                if (bottom >= decorHeight - Math.round(4f * density)) {
                    Integer bg = extractOpaqueBackgroundColor(child);
                    if (bg != null && Color.red(bg) <= 12 && Color.green(bg) <= 12 && Color.blue(bg) <= 12) {
                        child.setBackgroundColor(Color.TRANSPARENT);
                    }
                }
            }

            if (child instanceof ViewGroup) {
                cleanStrayBottomBarInSavedTree(
                        (ViewGroup) child,
                        decorHeight,
                        navInsetBottom,
                        surfaceColor,
                        depth + 1
                );
            }
        }
    }

    private static int getNavBarInsetBottom(@NonNull View decor) {
        try {
            WindowInsets insets = decor.getRootWindowInsets();
            if (insets == null) return 0;
            if (Build.VERSION.SDK_INT >= 30) {
                return insets.getInsets(WindowInsets.Type.navigationBars()).bottom;
            }
            return Math.min(insets.getStableInsetBottom(), insets.getSystemWindowInsetBottom());
        } catch (Throwable ignored) {
            return 0;
        }
    }

    // -------------------------------------------------------------------------
    // Non-destructive tab bar attachment (ZERO tabBar.addView mutations!)
    // -------------------------------------------------------------------------

    private static void ensureTabBarAttached(@Nullable Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (activity.getWindow() == null) return;
        try {
            View decor = activity.getWindow().getDecorView();
            if (decor == null) return;

            int tabBarId = resolveId(activity, ID_TAB_BAR);
            if (tabBarId == 0) return;

            View tabBarView = decor.findViewById(tabBarId);
            if (!(tabBarView instanceof ViewGroup)) return;
            ViewGroup tabBar = (ViewGroup) tabBarView;

            TabBarAttachment attachment;
            synchronized (ATTACHED_BARS) {
                attachment = ATTACHED_BARS.get(tabBar);
                if (attachment == null) {
                    attachment = new TabBarAttachment(activity, tabBar);
                    ATTACHED_BARS.put(tabBar, attachment);
                    attachment.registerListeners();
                }
            }
            attachment.syncFrame();
        } catch (Throwable ignored) {
        }
    }

    private static final class TabBarAttachment {
        final WeakReference<Activity> activityRef;
        final WeakReference<ViewGroup> tabBarRef;
        final Map<View, Float> baseShifts = new WeakHashMap<>();
        final Map<View, Float> appliedShifts = new WeakHashMap<>();

        @Nullable
        View overlayButton;
        @Nullable
        ImageView iconView;
        @Nullable
        SavedBookmarkDrawable bookmarkDrawable;
        @Nullable
        Drawable lastObservedBarBg;
        boolean reorderedListener;

        final ViewTreeObserver.OnPreDrawListener preDrawListener = () -> {
            syncFrame();
            return true;
        };

        TabBarAttachment(@NonNull Activity activity, @NonNull ViewGroup tabBar) {
            this.activityRef = new WeakReference<>(activity);
            this.tabBarRef = new WeakReference<>(tabBar);
        }

        void registerListeners() {
            ViewGroup tabBar = tabBarRef.get();
            if (tabBar == null) return;
            ViewTreeObserver vto = tabBar.getViewTreeObserver();
            if (vto.isAlive()) {
                vto.addOnPreDrawListener(preDrawListener);
            }
            // Re-register once after initial layout so our OnPreDrawListener runs AFTER
            // HushGram's GlassTabBar OnPreDrawListener and BEFORE GlassTabBar draws its capsule.
            tabBar.post(this::movePreDrawListenerToEnd);
        }

        void movePreDrawListenerToEnd() {
            ViewGroup tabBar = tabBarRef.get();
            if (tabBar == null || !tabBar.isAttachedToWindow()) return;
            try {
                ViewTreeObserver vto = tabBar.getViewTreeObserver();
                if (vto.isAlive()) {
                    vto.removeOnPreDrawListener(preDrawListener);
                    vto.addOnPreDrawListener(preDrawListener);
                }
            } catch (Throwable ignored) {
            }
        }

        void syncFrame() {
            try {
                Activity activity = activityRef.get();
                ViewGroup tabBar = tabBarRef.get();
                if (activity == null || activity.isFinishing() || activity.isDestroyed() || tabBar == null) {
                    cleanup();
                    return;
                }

                // If GlassTabBar just replaced tabBar's background drawable, ensure our
                // OnPreDrawListener sits at the end so it runs right after GlassTabBar.
                Drawable currentBg = tabBar.getBackground();
                if (currentBg != lastObservedBarBg) {
                    lastObservedBarBg = currentBg;
                    if (!reorderedListener) {
                        reorderedListener = true;
                        tabBar.post(() -> {
                            reorderedListener = false;
                            movePreDrawListenerToEnd();
                        });
                    }
                }

                if (!isEnabled(activity)) {
                    restoreNativeShifts();
                    removeOverlayButton();
                    return;
                }

                if (!tabBar.isShown() || tabBar.getWidth() <= 0 || tabBar.getHeight() <= 0) {
                    hideOverlayButton();
                    return;
                }

                // Collect visible native tabs (tabBar contains ONLY native Instagram children!).
                List<View> visibleNative = new ArrayList<>();
                List<View> allNative = new ArrayList<>();
                for (int i = 0; i < tabBar.getChildCount(); i++) {
                    View child = tabBar.getChildAt(i);
                    allNative.add(child);
                    if (child.getVisibility() == View.VISIBLE && child.getWidth() > 0) {
                        visibleNative.add(child);
                    }
                }
                if (visibleNative.isEmpty()) {
                    hideOverlayButton();
                    return;
                }

                // Sort left-to-right by layout X coordinate.
                Collections.sort(visibleNative, Comparator.comparingInt(View::getLeft));

                // Track any shift applied by HushGram's GlassTabBar (or Instagram) vs our own last shift.
                for (View tab : visibleNative) {
                    float curTx = tab.getTranslationX();
                    Float lastOurs = appliedShifts.get(tab);
                    if (lastOurs == null || Math.abs(curTx - lastOurs) > 0.5f) {
                        baseShifts.put(tab, curTx);
                    }
                }

                // Check if HushGram's Liquid Glass compact-scroll mode is fading/tucking unselected tabs.
                float peerAlpha = 1f;
                int unselectedCount = 0;
                for (View tab : allNative) {
                    if (tab.getVisibility() == View.GONE || tab.isSelected()) continue;
                    unselectedCount++;
                    if (tab.getVisibility() == View.INVISIBLE) {
                        peerAlpha = 0f;
                        break;
                    }
                    if (tab.getAlpha() < peerAlpha) {
                        peerAlpha = tab.getAlpha();
                    }
                }

                // Detect if HushGram's Liquid Glass split search_tab into a separate circle.
                int searchId = resolveId(activity, ID_SEARCH_TAB);
                View splitSearch = detectLiquidSplitSearchTab(tabBar, visibleNative, searchId);
                if (splitSearch != null) {
                    // GlassTabBar owns the floating Search circle; never touch or restore its shift.
                    appliedShifts.remove(splitSearch);
                } else {
                    // When Liquid Glass is NOT splitting Search (and not compacting), GlassTabBar's
                    // native tab target shift is 0; drop any stale baseShifts from prior modes.
                    baseShifts.clear();
                }

                List<View> pillTabs = new ArrayList<>(visibleNative.size());
                for (View tab : visibleNative) {
                    if (tab != splitSearch) {
                        pillTabs.add(tab);
                    }
                }
                if (pillTabs.isEmpty()) {
                    hideOverlayButton();
                    return;
                }

                // Sort pillTabs by their visual center (layout center + GlassTabBar baseShift).
                Collections.sort(pillTabs, (a, b) -> Float.compare(visualCenter(a), visualCenter(b)));

                // If Liquid Glass is compacting/tucking the pill on scroll, let GlassTabBar control
                // the pill tabs directly and fade our Saved button in lockstep.
                if (unselectedCount > 0 && peerAlpha < 0.99f) {
                    if (overlayButton != null) {
                        overlayButton.setAlpha(peerAlpha * tabBar.getAlpha());
                        overlayButton.setClickable(peerAlpha > 0.5f && tabBar.getAlpha() > 0.25f);
                        overlayButton.setVisibility(peerAlpha <= 0.02f ? View.INVISIBLE : View.VISIBLE);
                    }
                    return;
                }

                // Compute the horizontal span of pillTabs.
                boolean hasBaseShift = false;
                if (splitSearch != null) {
                    for (View tab : pillTabs) {
                        Float b = baseShifts.get(tab);
                        if (b != null && Math.abs(b) > 0.5f) {
                            hasBaseShift = true;
                            break;
                        }
                    }
                }

                float spanLeft;
                float spanRight;
                if (hasBaseShift) {
                    int n = pillTabs.size();
                    float firstC = visualCenter(pillTabs.get(0));
                    float lastC = visualCenter(pillTabs.get(n - 1));
                    float step = n > 1
                            ? (lastC - firstC) / (n - 1f)
                            : Math.max(1f, pillTabs.get(0).getWidth());
                    spanLeft = firstC - step * 0.5f;
                    spanRight = lastC + step * 0.5f;
                } else {
                    spanLeft = tabBar.getPaddingLeft();
                    spanRight = tabBar.getWidth() - tabBar.getPaddingRight();
                }

                float spanW = spanRight - spanLeft;
                if (spanW <= 0f) {
                    hideOverlayButton();
                    return;
                }

                int n = pillTabs.size();
                int totalSlots = n + 1;
                float slotW = spanW / totalSlots;
                String position = getPosition(activity);
                int targetSlot = computeTargetSlot(activity, pillTabs, position);

                // Shift native pill tabs via translationX ONLY (zero ViewGroup mutations!).
                for (int k = 0; k < n; k++) {
                    View tab = pillTabs.get(k);
                    int slot = k < targetSlot ? k : k + 1;
                    float desiredCenter = spanLeft + (slot + 0.5f) * slotW;
                    float rawCenter = (tab.getLeft() + tab.getRight()) * 0.5f;
                    float shift = Math.round(desiredCenter - rawCenter);
                    if (Math.abs(tab.getTranslationX() - shift) > 0.5f) {
                        tab.setTranslationX(shift);
                    }
                    appliedShifts.put(tab, shift);
                }

                View refTab = pillTabs.get(0);
                int refTop = refTab.getTop();
                int refH = refTab.getHeight();
                if (refH <= 0) {
                    refTop = tabBar.getPaddingTop();
                    refH = Math.max(1, tabBar.getHeight() - tabBar.getPaddingTop() - tabBar.getPaddingBottom());
                }

                int btnW = Math.max(1, Math.round(slotW));
                int btnH = Math.max(1, refH);

                // Position our sibling overlay button cleanly inside tabBar's parent container.
                View button = ensureOverlayButton(activity, tabBar, btnW, btnH);
                if (button == null) return;

                ViewGroup.LayoutParams lp = button.getLayoutParams();
                if (lp != null && (lp.width != btnW || lp.height != btnH)) {
                    lp.width = btnW;
                    lp.height = btnH;
                    button.setLayoutParams(lp);
                }

                float localLeft = spanLeft + targetSlot * slotW;
                float localTop = refTop;

                // Mirror tabBar's exact position and scale (e.g. GlassTabBar scroll hide/shrink).
                float scaleX = tabBar.getScaleX();
                float scaleY = tabBar.getScaleY();
                float pivotX = tabBar.getPivotX();
                float pivotY = tabBar.getPivotY();

                float localCenterX = localLeft + btnW * 0.5f;
                float localCenterY = localTop + btnH * 0.5f;

                ViewParent buttonParent = button.getParent();
                float targetX;
                float targetY;
                if (buttonParent == tabBar.getParent()) {
                    float scaledCenterX = pivotX + (localCenterX - pivotX) * scaleX;
                    float scaledCenterY = pivotY + (localCenterY - pivotY) * scaleY;
                    targetX = tabBar.getX() + scaledCenterX - btnW * 0.5f;
                    targetY = tabBar.getY() + scaledCenterY - btnH * 0.5f;
                } else {
                    int[] barLoc = new int[2];
                    int[] parentLoc = new int[2];
                    tabBar.getLocationInWindow(barLoc);
                    if (buttonParent instanceof View) {
                        ((View) buttonParent).getLocationInWindow(parentLoc);
                    }
                    targetX = (barLoc[0] - parentLoc[0]) + localCenterX * scaleX - btnW * 0.5f;
                    targetY = (barLoc[1] - parentLoc[1]) + localCenterY * scaleY - btnH * 0.5f;
                }

                if (Math.abs(button.getX() - targetX) > 0.5f) button.setX(targetX);
                if (Math.abs(button.getY() - targetY) > 0.5f) button.setY(targetY);
                if (button.getScaleX() != scaleX) button.setScaleX(scaleX);
                if (button.getScaleY() != scaleY) button.setScaleY(scaleY);

                float alpha = tabBar.getAlpha();
                if (button.getAlpha() != alpha) button.setAlpha(alpha);
                if (button.getVisibility() != View.VISIBLE) button.setVisibility(View.VISIBLE);
                button.setClickable(alpha > 0.25f);
                button.setElevation(tabBar.getElevation());
                button.setTranslationZ(tabBar.getTranslationZ() + 0.5f);

                syncOverlayIconStyle(activity, tabBar, pillTabs);
            } catch (Throwable ignored) {
            }
        }

        private float visualCenter(@NonNull View tab) {
            Float base = baseShifts.get(tab);
            return (tab.getLeft() + tab.getRight()) * 0.5f + (base != null ? base : 0f);
        }

        @Nullable
        private View detectLiquidSplitSearchTab(
                @NonNull ViewGroup tabBar,
                @NonNull List<View> visibleNative,
                int searchId
        ) {
            if (searchId == 0 || visibleNative.size() < 3) return null;
            View search = null;
            for (View v : visibleNative) {
                if (v.getId() == searchId) {
                    search = v;
                    break;
                }
            }
            if (search == null) return null;

            float density = tabBar.getResources().getDisplayMetrics().density;
            float searchCenter = visualCenter(search);

            // Check if the other tabs have a tight uniform step while search sits separated by an extra gap.
            List<Float> otherCenters = new ArrayList<>(visibleNative.size() - 1);
            for (View v : visibleNative) {
                if (v != search) {
                    otherCenters.add(visualCenter(v));
                }
            }
            Collections.sort(otherCenters);
            if (otherCenters.size() < 2) return null;

            float avgOtherGap = (otherCenters.get(otherCenters.size() - 1) - otherCenters.get(0))
                    / (otherCenters.size() - 1f);
            float distLeft = otherCenters.get(0) - searchCenter;
            float distRight = searchCenter - otherCenters.get(otherCenters.size() - 1);
            float outsideDist = Math.max(distLeft, distRight);

            if (outsideDist > avgOtherGap + 14f * density) {
                return search;
            }
            return null;
        }

        private int computeTargetSlot(
                @NonNull Activity activity,
                @NonNull List<View> pillTabs,
                @NonNull String position
        ) {
            int n = pillTabs.size();
            if (n == 0) return 0;

            if (POS_START.equals(position)) return 0;
            if (POS_END.equals(position)) return n;
            if (POS_MIDDLE.equals(position)) return n / 2;

            if (POS_AFTER_HOME.equals(position)) {
                int homeId = resolveId(activity, ID_FEED_TAB);
                int idx = indexOfId(pillTabs, homeId);
                return idx >= 0 ? idx + 1 : Math.min(1, n);
            }
            if (POS_AFTER_SEARCH.equals(position)) {
                int searchId = resolveId(activity, ID_SEARCH_TAB);
                int idx = indexOfId(pillTabs, searchId);
                return idx >= 0 ? idx + 1 : Math.min(2, n);
            }

            // Default: POS_BEFORE_PROFILE
            int profileId = resolveId(activity, ID_PROFILE_TAB);
            int profileIdx = indexOfId(pillTabs, profileId);
            if (profileIdx >= 0) return profileIdx;
            return Math.max(0, n - 1);
        }

        @Nullable
        private View ensureOverlayButton(
                @NonNull Activity activity,
                @NonNull ViewGroup tabBar,
                int btnW,
                int btnH
        ) {
            ViewGroup host = resolveOverlayHost(activity, tabBar);
            if (host == null) return null;

            if (overlayButton != null && overlayButton.getParent() == host) {
                // Keep our overlay button right after tabBar (above tabBar, below bottom sheets).
                if (host == tabBar.getParent()) {
                    int barIdx = host.indexOfChild(tabBar);
                    int btnIdx = host.indexOfChild(overlayButton);
                    if (barIdx >= 0 && btnIdx < barIdx) {
                        host.removeView(overlayButton);
                        host.addView(overlayButton, Math.min(barIdx + 1, host.getChildCount()));
                    }
                }
                return overlayButton;
            }

            removeOverlayButton();

            FrameLayout container = new FrameLayout(activity);
            container.setTag(SAVED_TAB_TAG);
            container.setClickable(true);
            container.setFocusable(true);
            container.setContentDescription("Saved");
            // Explicitly null background: zero edge artifacts, zero black bar, zero ripple clipping.
            container.setBackground(null);
            container.setClipChildren(false);
            container.setClipToPadding(false);

            float density = activity.getResources().getDisplayMetrics().density;
            int defaultIconPx = Math.round(24f * density);

            ImageView iv = new ImageView(activity);
            iv.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            iv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            iv.setLayoutParams(new FrameLayout.LayoutParams(
                    defaultIconPx,
                    defaultIconPx,
                    Gravity.CENTER
            ));

            SavedBookmarkDrawable drawable = new SavedBookmarkDrawable(density);
            drawable.setColor(resolveIconColor(activity, tabBar));
            iv.setImageDrawable(drawable);
            container.addView(iv);

            container.setOnTouchListener((v, event) -> {
                int action = event.getActionMasked();
                if (action == MotionEvent.ACTION_DOWN) {
                    iv.animate().scaleX(0.86f).scaleY(0.86f).setDuration(80L).start();
                } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    iv.animate().scaleX(1f).scaleY(1f).setDuration(120L).start();
                }
                return false;
            });

            final WeakReference<Activity> actRef = new WeakReference<>(activity);
            container.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                Activity act = actRef.get();
                if (act != null && !act.isFinishing() && !act.isDestroyed()) {
                    openSavedScreen(act);
                }
            });

            container.setOnLongClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
                Activity act = actRef.get();
                if (act != null && !act.isFinishing() && !act.isDestroyed()) {
                    showQuickSettingsDialog(act);
                }
                return true;
            });

            int insertIdx = host.getChildCount();
            if (host == tabBar.getParent()) {
                int barIdx = host.indexOfChild(tabBar);
                if (barIdx >= 0) {
                    insertIdx = Math.min(barIdx + 1, host.getChildCount());
                }
            }
            host.addView(container, insertIdx, new ViewGroup.LayoutParams(btnW, btnH));

            overlayButton = container;
            iconView = iv;
            bookmarkDrawable = drawable;
            return container;
        }

        @Nullable
        private ViewGroup resolveOverlayHost(@NonNull Activity activity, @NonNull ViewGroup tabBar) {
            ViewParent p = tabBar.getParent();
            if (p instanceof FrameLayout
                    || p instanceof RelativeLayout
                    || (p instanceof ViewGroup && p.getClass().getName().contains("CoordinatorLayout"))) {
                return (ViewGroup) p;
            }
            if (activity.getWindow() != null && activity.getWindow().getDecorView() instanceof ViewGroup) {
                return (ViewGroup) activity.getWindow().getDecorView();
            }
            return null;
        }

        private void syncOverlayIconStyle(
                @NonNull Activity activity,
                @NonNull ViewGroup tabBar,
                @NonNull List<View> pillTabs
        ) {
            if (iconView == null || bookmarkDrawable == null) return;
            float density = activity.getResources().getDisplayMetrics().density;
            int minPx = Math.round(20f * density);
            int maxPx = Math.round(32f * density);

            // Match sibling tab_icon rendered size (including HushGram TabIcons scaling!).
            int targetPx = Math.round(24f * density);
            int tabIconId = resolveId(activity, ID_TAB_ICON);
            ImageView siblingIcon = null;
            if (tabIconId != 0) {
                for (View tab : pillTabs) {
                    View found = tab.findViewById(tabIconId);
                    if (found instanceof ImageView && found.isShown()) {
                        siblingIcon = (ImageView) found;
                        break;
                    }
                }
            }

            if (siblingIcon != null) {
                int baseSize = Math.max(siblingIcon.getWidth(), siblingIcon.getHeight());
                float extraScale = Math.abs(siblingIcon.getScaleX());
                if (extraScale <= 0.1f) extraScale = 1f;

                // If HushGram's TabIcons scaled the sibling via ScaleType.MATRIX, read its matrix scale.
                if (siblingIcon.getScaleType() == ImageView.ScaleType.MATRIX
                        && siblingIcon.getDrawable() != null
                        && siblingIcon.getDrawable().getIntrinsicWidth() > 0) {
                    Matrix m = siblingIcon.getImageMatrix();
                    m.getValues(MATRIX_VALUES);
                    float mx = Math.abs(MATRIX_VALUES[Matrix.MSCALE_X]);
                    if (mx > 0.1f) {
                        int renderedW = Math.round(siblingIcon.getDrawable().getIntrinsicWidth() * mx);
                        if (renderedW >= minPx && renderedW <= maxPx) {
                            targetPx = renderedW;
                        }
                    }
                } else if (baseSize >= minPx && baseSize <= maxPx) {
                    targetPx = Math.max(minPx, Math.min(maxPx, Math.round(baseSize * extraScale)));
                }
            }

            ViewGroup.LayoutParams lp = iconView.getLayoutParams();
            if (lp != null && (lp.width != targetPx || lp.height != targetPx)) {
                lp.width = targetPx;
                lp.height = targetPx;
                iconView.setLayoutParams(lp);
            }

            // Mirror HushGram GlassTabBar's hardware-layer icon tinting if active on sibling icon.
            boolean mirroredLayer = false;
            if (siblingIcon != null && siblingIcon.getLayerType() == View.LAYER_TYPE_HARDWARE) {
                Paint layerPaint = extractLayerPaint(siblingIcon);
                if (layerPaint != null && layerPaint.getColorFilter() != null) {
                    iconView.setLayerType(View.LAYER_TYPE_HARDWARE, layerPaint);
                    mirroredLayer = true;
                }
            }
            if (!mirroredLayer && iconView.getLayerType() != View.LAYER_TYPE_NONE) {
                iconView.setLayerPaint(null);
                iconView.setLayerType(View.LAYER_TYPE_NONE, null);
            }

            bookmarkDrawable.setColor(resolveIconColor(activity, tabBar));
        }

        void restoreNativeShifts() {
            for (Map.Entry<View, Float> entry : new ArrayList<>(appliedShifts.entrySet())) {
                View tab = entry.getKey();
                Float ours = entry.getValue();
                if (tab != null && ours != null && Math.abs(tab.getTranslationX() - ours) < 0.5f) {
                    Float base = baseShifts.get(tab);
                    tab.setTranslationX(base != null ? base : 0f);
                }
            }
            appliedShifts.clear();
        }

        void hideOverlayButton() {
            if (overlayButton != null && overlayButton.getVisibility() != View.GONE) {
                overlayButton.setVisibility(View.GONE);
            }
        }

        void removeOverlayButton() {
            if (overlayButton != null) {
                ViewParent p = overlayButton.getParent();
                if (p instanceof ViewGroup) {
                    ((ViewGroup) p).removeView(overlayButton);
                }
                overlayButton = null;
                iconView = null;
                bookmarkDrawable = null;
            }
        }

        void cleanup() {
            ViewGroup tabBar = tabBarRef.get();
            if (tabBar != null) {
                try {
                    if (tabBar.getViewTreeObserver().isAlive()) {
                        tabBar.getViewTreeObserver().removeOnPreDrawListener(preDrawListener);
                    }
                } catch (Throwable ignored) {
                }
            }
            restoreNativeShifts();
            removeOverlayButton();
        }
    }

    @Nullable
    private static Paint extractLayerPaint(@NonNull View view) {
        try {
            Field f = View.class.getDeclaredField("mLayerPaint");
            f.setAccessible(true);
            Object val = f.get(view);
            if (val instanceof Paint) return (Paint) val;
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static int indexOfId(List<View> views, int id) {
        if (id == 0) return -1;
        for (int i = 0; i < views.size(); i++) {
            if (views.get(i).getId() == id) return i;
        }
        return -1;
    }

    /**
     * Resolves the icon ink color so the Saved bookmark matches Instagram's sibling tab icons
     * across Light mode, Dark mode, Reels (always-dark tab bar), and HushGram Accent color.
     */
    private static int resolveIconColor(@NonNull Activity activity, @NonNull ViewGroup tabBar) {
        boolean darkSurface = isDarkTabBarSurface(activity, tabBar);
        int baseColor = darkSurface ? 0xFFF5F5F5 : 0xFF0C1014;
        return applyHushgramAccentIfPresent(baseColor);
    }

    private static boolean isDarkTabBarSurface(@NonNull Activity activity, @NonNull ViewGroup tabBar) {
        // 1. On Reels, Instagram forces the bottom tab bar dark even in Light theme.
        int clipsId = resolveId(activity, ID_CLIPS_TAB);
        if (clipsId != 0) {
            View clipsTab = tabBar.findViewById(clipsId);
            if (clipsTab != null && clipsTab.isSelected()) {
                return true;
            }
        }

        // 2. Inspect tab_bar's opaque background color when present.
        Integer bgColor = extractOpaqueBackgroundColor(tabBar);
        if (bgColor != null) {
            double lum = (0.299 * Color.red(bgColor)
                    + 0.587 * Color.green(bgColor)
                    + 0.114 * Color.blue(bgColor)) / 255.0;
            return lum < 0.5;
        }

        // 3. Fall back to Android night-mode configuration.
        int uiMode = activity.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return uiMode == Configuration.UI_MODE_NIGHT_YES;
    }

    @Nullable
    private static Integer extractOpaqueBackgroundColor(@NonNull View view) {
        Drawable bg = view.getBackground();
        if (bg instanceof ColorDrawable) {
            int c = ((ColorDrawable) bg).getColor();
            if (Color.alpha(c) >= 180) return c;
        } else if (bg instanceof GradientDrawable) {
            ColorStateList csl = ((GradientDrawable) bg).getColor();
            if (csl != null) {
                int c = csl.getDefaultColor();
                if (Color.alpha(c) >= 180) return c;
            }
        }
        return null;
    }

    private static int applyHushgramAccentIfPresent(int baseColor) {
        try {
            if (!accentMethodResolved) {
                accentMethodResolved = true;
                try {
                    Class<?> cls = Class.forName(HUSHGRAM_ACCENT_THEME);
                    Method m = cls.getMethod("barIcons", int.class);
                    accentBarIconsMethod = m;
                } catch (Throwable ignored) {
                }
            }
            Method m = accentBarIconsMethod;
            if (m != null) {
                Object res = m.invoke(null, baseColor);
                if (res instanceof Integer) {
                    return (Integer) res;
                }
            }
        } catch (Throwable ignored) {
        }
        return baseColor;
    }

    // -------------------------------------------------------------------------
    // Opening Instagram's native Saved screen
    // -------------------------------------------------------------------------

    private static void openSavedScreen(@NonNull Activity activity) {
        try {
            String pkg = activity.getPackageName();
            String token = findSessionToken(activity);

            Bundle linkBundle = new Bundle();
            if (token != null && !token.isEmpty()) {
                linkBundle.putString(SESSION_TOKEN_KEY, token);
            }
            // Compatible with HushGram's SavedHome patch so Saved opens on "All" with back arrow.
            linkBundle.putBoolean(HUSHGRAM_FROM_BOOKMARK, true);

            PackageManager pm = activity.getPackageManager();

            // 1. Try known SavedUrlHandlerActivity class names (457+ first, then <=456.1).
            String[] knownHandlers = new String[]{
                    SAVED_HANDLER_NEW,
                    SAVED_HANDLER_OLD,
            };
            for (String handler : knownHandlers) {
                Intent intent = buildSavedIntent(pkg, handler, linkBundle);
                if (pm.resolveActivity(intent, 0) != null) {
                    activity.startActivity(intent);
                    return;
                }
            }

            // 2. Future-proof discovery: scan package activities for any *SavedUrlHandlerActivity.
            String discovered = discoverSavedHandlerActivity(activity);
            if (discovered != null) {
                Intent intent = buildSavedIntent(pkg, discovered, linkBundle);
                if (pm.resolveActivity(intent, 0) != null) {
                    activity.startActivity(intent);
                    return;
                }
            }

            // 3. Final fallback: implicit instagram://saved URI scoped to Instagram's package.
            Intent fallback = new Intent(Intent.ACTION_VIEW, Uri.parse(SAVED_LINK))
                    .setPackage(pkg)
                    .putExtra(LINK_BUNDLE_EXTRA, linkBundle)
                    .putExtra(EXTRA_OPENED_BY_SAVED_TAB, true);
            if (pm.resolveActivity(fallback, 0) != null) {
                activity.startActivity(fallback);
                return;
            }

            Toast.makeText(activity, "Could not open Saved screen", Toast.LENGTH_SHORT).show();
        } catch (Throwable ignored) {
        }
    }

    private static Intent buildSavedIntent(String pkg, String handlerClass, Bundle linkBundle) {
        return new Intent(Intent.ACTION_VIEW, Uri.parse(SAVED_LINK))
                .setClassName(pkg, handlerClass)
                .putExtra(LINK_BUNDLE_EXTRA, linkBundle)
                .putExtra(EXTRA_OPENED_BY_SAVED_TAB, true);
    }

    @Nullable
    private static String discoverSavedHandlerActivity(@NonNull Activity activity) {
        if (cachedDiscoveredSavedHandler != null) {
            return cachedDiscoveredSavedHandler.isEmpty() ? null : cachedDiscoveredSavedHandler;
        }
        try {
            PackageInfo info = activity.getPackageManager().getPackageInfo(
                    activity.getPackageName(),
                    PackageManager.GET_ACTIVITIES
            );
            if (info != null && info.activities != null) {
                for (ActivityInfo ai : info.activities) {
                    if (ai != null && ai.name != null && ai.name.endsWith("SavedUrlHandlerActivity")) {
                        cachedDiscoveredSavedHandler = ai.name;
                        return ai.name;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        cachedDiscoveredSavedHandler = "";
        return null;
    }

    @Nullable
    private static String findSessionToken(@NonNull Activity activity) {
        // Primary: locate UserSession field on InstagramMainActivity or its superclasses.
        for (Class<?> type = activity.getClass();
             type != null && type != Activity.class && type != Object.class;
             type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                try {
                    if (Modifier.isStatic(field.getModifiers())) continue;
                    if (!USER_SESSION_CLASS.equals(field.getType().getName())) continue;
                    field.setAccessible(true);
                    Object session = field.get(activity);
                    if (session == null) continue;
                    Object token = session.getClass().getMethod("getToken").invoke(session);
                    if (token instanceof String && !((String) token).isEmpty()) {
                        return (String) token;
                    }
                } catch (Throwable ignored) {
                }
            }
        }

        // Secondary: check Activity Intent extras for a session token.
        try {
            Intent intent = activity.getIntent();
            if (intent != null) {
                String direct = intent.getStringExtra(SESSION_TOKEN_KEY);
                if (direct != null && !direct.isEmpty()) return direct;
                Bundle extra = intent.getBundleExtra(LINK_BUNDLE_EXTRA);
                if (extra != null) {
                    String fromBundle = extra.getString(SESSION_TOKEN_KEY);
                    if (fromBundle != null && !fromBundle.isEmpty()) return fromBundle;
                }
            }
        } catch (Throwable ignored) {
        }

        return null;
    }

    // -------------------------------------------------------------------------
    // HushGram Settings > Tab bar integration + Long-press Quick Settings
    // -------------------------------------------------------------------------

    @Nullable
    private static PreferenceCategory findOrCreateTabBarCategory(
            @NonNull PreferenceScreen screen,
            @NonNull Context context
    ) {
        PreferenceCategory tabBarCat = findTabBarCategory(screen);
        if (tabBarCat != null) return tabBarCat;

        PreferenceCategory created = new PreferenceCategory(context);
        created.setTitle("Tab bar");
        screen.addPreference(created);
        return created;
    }

    @Nullable
    private static PreferenceCategory findTabBarCategory(@NonNull PreferenceScreen screen) {
        PreferenceCategory lastCategory = null;
        for (int i = 0; i < screen.getPreferenceCount(); i++) {
            Preference pref = screen.getPreference(i);
            if (!(pref instanceof PreferenceCategory)) continue;
            PreferenceCategory cat = (PreferenceCategory) pref;
            lastCategory = cat;

            CharSequence title = cat.getTitle();
            if (title != null && title.toString().equalsIgnoreCase("Tab bar")) {
                return cat;
            }
            for (int j = 0; j < cat.getPreferenceCount(); j++) {
                String key = cat.getPreference(j).getKey();
                if (key == null) continue;
                if (key.contains("glass_tab_bar")
                        || key.contains("hide_reels_tab")
                        || key.contains("tab_bar_layout")
                        || key.contains("tab_order")) {
                    return cat;
                }
            }
        }
        return lastCategory;
    }

    private static List<Preference> addPreferencesToCategory(
            @NonNull PreferenceCategory category,
            @NonNull Context context
    ) {
        List<Preference> added = new ArrayList<>(2);

        SwitchPreference enabledToggle = createStyledToggle(context);
        enabledToggle.setKey(PREF_ENABLED);
        enabledToggle.setTitle("Show Saved tab on tab bar");
        enabledToggle.setSummary(
                "Adds a Saved bookmark button to Instagram's bottom tab bar for one-tap access "
                        + "to your Saved posts and collections."
        );
        enabledToggle.setPersistent(false);
        enabledToggle.setChecked(isEnabled(context));

        Preference positionRow = createStyledRow(context);
        positionRow.setKey(PREF_POSITION);
        positionRow.setTitle("Saved tab position");
        positionRow.setSummary(positionLabel(getPosition(context)));
        positionRow.setPersistent(false);
        positionRow.setEnabled(isEnabled(context));

        enabledToggle.setOnPreferenceChangeListener((pref, newValue) -> {
            boolean checked = Boolean.TRUE.equals(newValue);
            setEnabled(context, checked);
            positionRow.setEnabled(checked);
            return true;
        });

        positionRow.setOnPreferenceClickListener(pref -> {
            showPositionPickerDialog(pref.getContext(), chosen -> {
                setPosition(pref.getContext(), chosen);
                positionRow.setSummary(positionLabel(chosen));
            });
            return true;
        });

        category.addPreference(enabledToggle);
        category.addPreference(positionRow);
        added.add(enabledToggle);
        added.add(positionRow);
        return added;
    }

    private static SwitchPreference createStyledToggle(@NonNull Context context) {
        try {
            Class<?> toggleCls = Class.forName(HUSHGRAM_TOGGLE_CLASS);
            Constructor<?> ctor = toggleCls.getDeclaredConstructor(Context.class);
            ctor.setAccessible(true);
            Object instance = ctor.newInstance(context);
            if (instance instanceof SwitchPreference) {
                return (SwitchPreference) instance;
            }
        } catch (Throwable ignored) {
        }
        return new SwitchPreference(context);
    }

    private static Preference createStyledRow(@NonNull Context context) {
        try {
            Class<?> rowCls = Class.forName(HUSHGRAM_ROW_CLASS);
            Constructor<?> ctor = rowCls.getDeclaredConstructor(Context.class);
            ctor.setAccessible(true);
            Object instance = ctor.newInstance(context);
            if (instance instanceof Preference) {
                return (Preference) instance;
            }
        } catch (Throwable ignored) {
        }
        return new Preference(context);
    }

    @SuppressWarnings("unchecked")
    private static void injectIntoHushgramFragmentIfNeeded(@NonNull Fragment fragment) {
        try {
            if (!(fragment instanceof PreferenceFragment)) return;
            PreferenceFragment pf = (PreferenceFragment) fragment;
            PreferenceScreen screen = pf.getPreferenceScreen();
            Context context = fragment.getContext();
            if (screen == null || context == null) return;
            if (screen.findPreference(PREF_ENABLED) != null) return;

            PreferenceCategory tabBarCat = null;
            Map<PreferenceCategory, List<Preference>> searchableRows = null;
            try {
                Field f = fragment.getClass().getDeclaredField("searchableRows");
                f.setAccessible(true);
                Object obj = f.get(fragment);
                if (obj instanceof Map) {
                    searchableRows = (Map<PreferenceCategory, List<Preference>>) obj;
                    for (Map.Entry<PreferenceCategory, List<Preference>> entry : searchableRows.entrySet()) {
                        PreferenceCategory cat = entry.getKey();
                        List<Preference> rows = entry.getValue();
                        if (rows != null) {
                            for (Preference r : rows) {
                                if (PREF_ENABLED.equals(r.getKey())) return;
                            }
                        }
                        if (isTabBarCategory(cat, rows)) {
                            tabBarCat = cat;
                            break;
                        }
                    }
                }
            } catch (Throwable ignored) {
            }

            if (tabBarCat == null) {
                tabBarCat = findTabBarCategory(screen);
            }
            if (tabBarCat == null) return;

            Context rowContext = tabBarCat.getContext() != null ? tabBarCat.getContext() : context;
            List<Preference> added = addPreferencesToCategory(tabBarCat, rowContext);

            if (searchableRows != null) {
                List<Preference> catRows = searchableRows.get(tabBarCat);
                if (catRows != null) {
                    catRows.addAll(added);
                }
            }

            try {
                Field aliasesField = fragment.getClass().getDeclaredField("searchAliases");
                aliasesField.setAccessible(true);
                Object obj = aliasesField.get(fragment);
                if (obj instanceof Map) {
                    Map<Preference, String> aliases = (Map<Preference, String>) obj;
                    for (Preference p : added) {
                        aliases.put(p, "saved bookmark tab bar " + p.getTitle());
                    }
                }
            } catch (Throwable ignored) {
            }

            try {
                Method filter = fragment.getClass().getDeclaredMethod("filterSettings");
                filter.setAccessible(true);
                filter.invoke(fragment);
            } catch (Throwable ignored) {
            }
        } catch (Throwable ignored) {
        }
    }

    private static boolean isTabBarCategory(
            @Nullable PreferenceCategory cat,
            @Nullable List<Preference> rows
    ) {
        if (cat == null) return false;
        CharSequence title = cat.getTitle();
        if (title != null && title.toString().equalsIgnoreCase("Tab bar")) return true;
        if (rows != null) {
            for (Preference r : rows) {
                String key = r.getKey();
                if (key == null) continue;
                if (key.contains("glass_tab_bar")
                        || key.contains("hide_reels_tab")
                        || key.contains("tab_bar_layout")
                        || key.contains("tab_order")) {
                    return true;
                }
            }
        }
        return false;
    }

    private interface PositionCallback {
        void onPicked(String positionValue);
    }

    private static void showPositionPickerDialog(
            @NonNull Context context,
            @NonNull PositionCallback callback
    ) {
        try {
            int current = positionIndex(getPosition(context));
            new AlertDialog.Builder(context)
                    .setTitle("Saved tab position")
                    .setSingleChoiceItems(POSITION_LABELS, current, (dialog, which) -> {
                        if (which >= 0 && which < POSITION_VALUES.length) {
                            callback.onPicked(POSITION_VALUES[which]);
                        }
                        dialog.dismiss();
                    })
                    .setNegativeButton(android.R.string.cancel, null)
                    .show();
        } catch (Throwable ignored) {
        }
    }

    private static void showQuickSettingsDialog(@NonNull Activity activity) {
        try {
            String currentPos = positionLabel(getPosition(activity));
            String[] actions = new String[]{
                    "Change position (" + currentPos + ")",
                    "Hide Saved tab from tab bar",
            };
            new AlertDialog.Builder(activity)
                    .setTitle("Saved tab on tab bar")
                    .setItems(actions, (dialog, which) -> {
                        if (which == 0) {
                            showPositionPickerDialog(activity, chosen -> setPosition(activity, chosen));
                        } else if (which == 1) {
                            setEnabled(activity, false);
                            Toast.makeText(
                                    activity,
                                    "Saved tab hidden. Re-enable anytime in HushGram Settings > Tab bar.",
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    })
                    .setNegativeButton(android.R.string.cancel, null)
                    .show();
        } catch (Throwable ignored) {
        }
    }

    // -------------------------------------------------------------------------
    // Resource ID lookup helper
    // -------------------------------------------------------------------------

    private static int resolveId(@NonNull Context context, @NonNull String name) {
        try {
            Resources res = context.getResources();
            int id = res.getIdentifier(name, "id", context.getPackageName());
            if (id != 0) return id;
            return res.getIdentifier(name, "id", "com.instagram.android");
        } catch (Throwable ignored) {
            return 0;
        }
    }

    // -------------------------------------------------------------------------
    // Vector Bookmark Drawable (24dp x 24dp native Instagram tab icon proportions)
    // -------------------------------------------------------------------------

    private static final class SavedBookmarkDrawable extends Drawable {

        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final int intrinsicPx;

        SavedBookmarkDrawable(float density) {
            this.intrinsicPx = Math.max(1, Math.round(24f * density));
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeJoin(Paint.Join.ROUND);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setColor(0xFFF5F5F5);
        }

        void setColor(int color) {
            if (paint.getColor() != color) {
                paint.setColor(color);
                invalidateSelf();
            }
        }

        @Override
        public int getIntrinsicWidth() {
            return intrinsicPx;
        }

        @Override
        public int getIntrinsicHeight() {
            return intrinsicPx;
        }

        @Override
        public void draw(@NonNull Canvas canvas) {
            Rect bounds = getBounds();
            int bw = bounds.width();
            int bh = bounds.height();
            if (bw <= 0 || bh <= 0) return;

            float size = Math.min(bw, bh);
            float scale = size / 24f;
            float ox = bounds.left + (bw - size) * 0.5f;
            float oy = bounds.top + (bh - size) * 0.5f;

            paint.setStrokeWidth(1.9f * scale);

            float left = ox + 4.5f * scale;
            float right = ox + 19.5f * scale;
            float top = oy + 3.0f * scale;
            float bottom = oy + 20.8f * scale;
            float corner = 1.6f * scale;
            float midX = ox + 12.0f * scale;
            float notchY = oy + 15.2f * scale;

            path.reset();
            path.moveTo(left + corner, top);
            path.lineTo(right - corner, top);
            path.quadTo(right, top, right, top + corner);
            path.lineTo(right, bottom);
            path.lineTo(midX, notchY);
            path.lineTo(left, bottom);
            path.lineTo(left, top + corner);
            path.quadTo(left, top, left + corner, top);
            path.close();

            canvas.drawPath(path, paint);
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
            invalidateSelf();
        }

        @Override
        public void setColorFilter(@Nullable ColorFilter colorFilter) {
            paint.setColorFilter(colorFilter);
            invalidateSelf();
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    // -------------------------------------------------------------------------
    // Lifecycle watchers
    // -------------------------------------------------------------------------

    private static final class ActivityState {
        final WeakReference<Activity> activity;
        boolean layoutWatcherRegistered;
        boolean fragmentCallbacksRegistered;
        boolean savedEdgeWatcherRegistered;
        int lastSavedSurfaceColor = Integer.MIN_VALUE;
        long lastSyncMs;
        boolean trailingPosted;

        ActivityState(Activity activity) {
            this.activity = new WeakReference<>(activity);
        }
    }

    private static final class LifecycleWatcher implements Application.ActivityLifecycleCallbacks {
        @Override
        public void onActivityCreated(@NonNull Activity activity, @Nullable Bundle savedInstanceState) {
            attachToActivity(activity);
        }

        @Override
        public void onActivityStarted(@NonNull Activity activity) {
        }

        @Override
        public void onActivityResumed(@NonNull Activity activity) {
            attachToActivity(activity);
            if (isSavedScreenActivity(activity)) {
                fixSavedScreenBottomEdge(activity);
            } else {
                ensureTabBarAttached(activity);
            }
        }

        @Override
        public void onActivityPaused(@NonNull Activity activity) {
        }

        @Override
        public void onActivityStopped(@NonNull Activity activity) {
        }

        @Override
        public void onActivitySaveInstanceState(@NonNull Activity activity, @NonNull Bundle outState) {
        }

        @Override
        public void onActivityDestroyed(@NonNull Activity activity) {
            ACTIVITY_STATES.remove(activity);
        }
    }

    private static final class HushgramSettingsFallbackWatcher
            extends FragmentManager.FragmentLifecycleCallbacks {
        @Override
        public void onFragmentCreated(
                @NonNull FragmentManager fm,
                @NonNull Fragment f,
                @Nullable Bundle savedInstanceState
        ) {
            if (HUSHGRAM_PREF_FRAGMENT.equals(f.getClass().getName())) {
                injectIntoHushgramFragmentIfNeeded(f);
            }
        }
    }
}
