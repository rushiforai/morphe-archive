package app.morphe.extension.instagram.patches.layout;

import android.app.Activity;
import android.app.Application;
import android.app.Fragment;
import android.app.FragmentManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.DisplayCutout;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.WindowInsets;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Shared coordinator and settings state for Instagram layout patches:
 * - Replace profile photo with icon ({@link InstagramProfileIconController})
 * - Move Reels handle to top ({@link InstagramReelsTopHandle})
 *
 * When a patch is excluded or its toggle is disabled, it performs zero background or layout work.
 */
@SuppressWarnings({"unused", "deprecation"})
public final class InstagramLayoutCoordinator {

    private static final String PREFS_NAME = "morphe_ig_layout_prefs";
    static final String PREF_SWAP_PROFILE_ICON = "morphe_ig_swap_profile_icon";
    static final String PREF_REELS_HANDLE_TOP = "morphe_ig_reels_handle_top";

    static final String ID_TAB_BAR = "tab_bar";
    static final String ID_TAB_ICON = "tab_icon";
    static final String ID_CLIPS_TAB = "clips_tab";
    static final String ID_PROFILE_TAB = "profile_tab";

    private static final String HUSHGRAM_PREF_FRAGMENT =
            "app.hushgram.extension.instagram.settings.HushgramPreferenceFragment";
    private static final String HUSHGRAM_ACCENT_THEME =
            "app.hushgram.extension.instagram.misc.AccentTheme";

    private static final long LAYOUT_SYNC_THROTTLE_MS = 160L;

    private static final AtomicBoolean INSTALLED = new AtomicBoolean(false);
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final Map<Activity, ActivityState> ACTIVITY_STATES =
            Collections.synchronizedMap(new WeakHashMap<>());

    private static volatile boolean accentMethodResolved;
    @Nullable
    private static volatile Method accentBarIconsMethod;

    private InstagramLayoutCoordinator() {
    }

    // -------------------------------------------------------------------------
    // Patch-time inclusion flags & defaults (overridden by Morphe patches)
    // -------------------------------------------------------------------------

    public static boolean isProfileIconPatchIncluded() {
        return false;
    }

    public static boolean isReelsTopHandlePatchIncluded() {
        return false;
    }

    public static boolean defaultSwapProfileIcon() {
        return false;
    }

    public static boolean defaultReelsHandleOnTop() {
        return false;
    }

    // -------------------------------------------------------------------------
    // Entry points hooked in InstagramAppShell / InstagramMainActivity
    // -------------------------------------------------------------------------

    public static void install(@Nullable Context context) {
        if (context == null) return;
        try {
            if (!isProfileIconPatchIncluded() && !isReelsTopHandlePatchIncluded()) {
                return;
            }
            if (INSTALLED.compareAndSet(false, true)) {
                Context appCtx = context.getApplicationContext();
                if (appCtx instanceof Application) {
                    ((Application) appCtx).registerActivityLifecycleCallbacks(new LifecycleWatcher());
                }
            }
        } catch (Throwable ignored) {
        }
    }

    public static void onActivityReady(@Nullable Activity activity) {
        if (activity == null) return;
        install(activity);
        attachToActivity(activity);
    }

    /**
     * Hooked into HushGram Settings &gt; Tab bar (optional).
     */
    public static void onHushgramTabBarCategory(
            @Nullable android.preference.PreferenceScreen screen,
            @Nullable Context context
    ) {
        if (screen == null || context == null) return;
        try {
            if (!isProfileIconPatchIncluded() && !isReelsTopHandlePatchIncluded()) {
                return;
            }
            android.preference.PreferenceCategory category =
                    InstagramLayoutSettings.findOrCreateTabBarCategory(screen, context);
            if (category != null) {
                InstagramLayoutSettings.addPreferencesToCategory(category, context);
            }
        } catch (Throwable ignored) {
        }
    }

    // -------------------------------------------------------------------------
    // Settings state
    // -------------------------------------------------------------------------

    private static SharedPreferences prefs(@NonNull Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static boolean isSwapProfileIconEnabled(@Nullable Context context) {
        if (context == null || !isProfileIconPatchIncluded()) return false;
        try {
            return prefs(context).getBoolean(PREF_SWAP_PROFILE_ICON, defaultSwapProfileIcon());
        } catch (Throwable ignored) {
            return defaultSwapProfileIcon();
        }
    }

    public static void setSwapProfileIconEnabled(@Nullable Context context, boolean enabled) {
        if (context == null) return;
        try {
            prefs(context).edit().putBoolean(PREF_SWAP_PROFILE_ICON, enabled).apply();
            refreshAllActivities();
        } catch (Throwable ignored) {
        }
    }

    public static boolean isReelsHandleOnTopEnabled(@Nullable Context context) {
        if (context == null || !isReelsTopHandlePatchIncluded()) return false;
        try {
            return prefs(context).getBoolean(PREF_REELS_HANDLE_TOP, defaultReelsHandleOnTop());
        } catch (Throwable ignored) {
            return defaultReelsHandleOnTop();
        }
    }

    public static void setReelsHandleOnTopEnabled(@Nullable Context context, boolean enabled) {
        if (context == null) return;
        try {
            prefs(context).edit().putBoolean(PREF_REELS_HANDLE_TOP, enabled).apply();
            refreshAllActivities();
        } catch (Throwable ignored) {
        }
    }

    private static boolean isAnyFeatureEnabled(@NonNull Context context) {
        return isSwapProfileIconEnabled(context) || isReelsHandleOnTopEnabled(context);
    }

    // -------------------------------------------------------------------------
    // Activity lifecycle & event-driven sync
    // -------------------------------------------------------------------------

    private static void attachToActivity(@NonNull Activity activity) {
        if (activity.isFinishing() || activity.isDestroyed()) return;
        if (!isProfileIconPatchIncluded() && !isReelsTopHandlePatchIncluded()) return;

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

        // Disabled patches do nothing: do not attach global layout / view observers unless at least
        // one included feature is currently enabled.
        if (!isAnyFeatureEnabled(activity)) {
            detachLayoutWatcher(state);
            InstagramProfileIconController.cleanupForActivity(activity);
            InstagramReelsTopHandle.cleanupForActivity(activity);
            return;
        }

        syncActivityFeatures(activity);
        ensureLayoutWatcherAttached(activity, state);

        MAIN_HANDLER.post(() -> {
            if (!activity.isFinishing() && !activity.isDestroyed() && isAnyFeatureEnabled(activity)) {
                syncActivityFeatures(activity);
            }
        });
    }

    private static void syncActivityFeatures(@NonNull Activity activity) {
        if (isSwapProfileIconEnabled(activity)) {
            InstagramProfileIconController.ensureAttached(activity);
        } else {
            InstagramProfileIconController.cleanupForActivity(activity);
        }

        if (isReelsHandleOnTopEnabled(activity)) {
            InstagramReelsTopHandle.ensureReelsHandleAttached(activity);
        } else {
            InstagramReelsTopHandle.cleanupForActivity(activity);
        }
    }

    private static void ensureLayoutWatcherAttached(@NonNull Activity activity, @NonNull ActivityState state) {
        if (state.layoutWatcherRegistered || activity.getWindow() == null) return;
        final View decor = activity.getWindow().getDecorView();
        if (decor == null) return;

        final WeakReference<Activity> actRef = new WeakReference<>(activity);
        final ViewTreeObserver.OnGlobalLayoutListener listener = new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                Activity act = actRef.get();
                if (act == null || act.isFinishing() || act.isDestroyed() || !isAnyFeatureEnabled(act)) {
                    detachLayoutWatcher(state);
                    return;
                }
                long now = SystemClock.uptimeMillis();
                if (now - state.lastSyncMs < LAYOUT_SYNC_THROTTLE_MS) {
                    if (!state.trailingPosted) {
                        state.trailingPosted = true;
                        decor.postDelayed(() -> {
                            state.trailingPosted = false;
                            Activity a = actRef.get();
                            if (a != null && !a.isFinishing() && !a.isDestroyed()
                                    && isAnyFeatureEnabled(a)) {
                                state.lastSyncMs = SystemClock.uptimeMillis();
                                syncActivityFeatures(a);
                            }
                        }, LAYOUT_SYNC_THROTTLE_MS);
                    }
                    return;
                }
                state.lastSyncMs = now;
                syncActivityFeatures(act);
            }
        };

        ViewTreeObserver vto = decor.getViewTreeObserver();
        if (vto != null && vto.isAlive()) {
            vto.addOnGlobalLayoutListener(listener);
            state.layoutWatcherRegistered = true;
            state.decorRef = new WeakReference<>(decor);
            state.globalLayoutListener = listener;
        }
    }

    private static void detachLayoutWatcher(@NonNull ActivityState state) {
        if (!state.layoutWatcherRegistered) return;
        View decor = state.decorRef != null ? state.decorRef.get() : null;
        ViewTreeObserver.OnGlobalLayoutListener listener = state.globalLayoutListener;
        state.layoutWatcherRegistered = false;
        state.decorRef = null;
        state.globalLayoutListener = null;
        if (decor != null && listener != null) {
            try {
                ViewTreeObserver vto = decor.getViewTreeObserver();
                if (vto != null && vto.isAlive()) {
                    vto.removeOnGlobalLayoutListener(listener);
                }
            } catch (Throwable ignored) {
            }
        }
    }

    private static void refreshAllActivities() {
        Runnable task = () -> {
            List<Activity> snapshot;
            synchronized (ACTIVITY_STATES) {
                snapshot = new ArrayList<>(ACTIVITY_STATES.keySet());
            }
            for (Activity activity : snapshot) {
                if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                    attachToActivity(activity);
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
    // Shared utilities used by InstagramProfileIconController & InstagramReelsTopHandle
    // -------------------------------------------------------------------------

    static int resolveId(@NonNull Context context, @NonNull String name) {
        try {
            Resources res = context.getResources();
            int id = res.getIdentifier(name, "id", context.getPackageName());
            if (id != 0) return id;
            return res.getIdentifier(name, "id", "com.instagram.android");
        } catch (Throwable ignored) {
            return 0;
        }
    }

    static int getTopSafeInset(@NonNull View decor) {
        try {
            WindowInsets insets = decor.getRootWindowInsets();
            if (insets == null) return 0;
            int statusTop = Build.VERSION.SDK_INT >= 30
                    ? insets.getInsets(WindowInsets.Type.statusBars()).top
                    : insets.getSystemWindowInsetTop();
            int cutoutTop = 0;
            if (Build.VERSION.SDK_INT >= 28) {
                DisplayCutout cutout = insets.getDisplayCutout();
                if (cutout != null) {
                    cutoutTop = cutout.getSafeInsetTop();
                }
            }
            return Math.max(statusTop, cutoutTop);
        } catch (Throwable ignored) {
            return 0;
        }
    }

    static int resolveIconColor(
            @NonNull Activity activity,
            @NonNull ViewGroup tabBar,
            @NonNull InstagramGlassGeometry.GlassTintInfo glass
    ) {
        if (glass.isGlassBar && glass.iconColor != 0) {
            return glass.iconColor;
        }
        if (glass.isGlassBar && glass.hasGlassDrawn) {
            int baseColor = isColorDark(glass.glassDrawn) ? 0xFFF5F5F5 : 0xFF0C1014;
            return applyHushgramAccentIfPresent(baseColor);
        }
        boolean darkSurface = isDarkTabBarSurface(activity, tabBar, glass);
        int baseColor = darkSurface ? 0xFFF5F5F5 : 0xFF0C1014;
        return applyHushgramAccentIfPresent(baseColor);
    }

    private static boolean isDarkTabBarSurface(
            @NonNull Activity activity,
            @NonNull ViewGroup tabBar,
            @NonNull InstagramGlassGeometry.GlassTintInfo glass
    ) {
        int clipsId = resolveId(activity, ID_CLIPS_TAB);
        if (clipsId != 0) {
            View clipsTab = tabBar.findViewById(clipsId);
            if (clipsTab != null && clipsTab.isSelected()) {
                return true;
            }
        }
        if (glass.isGlassBar && glass.hasBaseColor) {
            return isColorDark(glass.baseColor);
        }
        Integer bgColor = extractOpaqueBackgroundColor(tabBar);
        if (bgColor != null) {
            return isColorDark(bgColor);
        }
        int uiMode = activity.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return uiMode == Configuration.UI_MODE_NIGHT_YES;
    }

    private static boolean isColorDark(int color) {
        double lum = (0.299 * Color.red(color)
                + 0.587 * Color.green(color)
                + 0.114 * Color.blue(color)) / 255.0;
        return lum < 0.5;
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
                    accentBarIconsMethod = cls.getMethod("barIcons", int.class);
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
    // Lifecycle classes
    // -------------------------------------------------------------------------

    private static final class ActivityState {
        final WeakReference<Activity> activity;
        boolean layoutWatcherRegistered;
        boolean fragmentCallbacksRegistered;
        @Nullable
        WeakReference<View> decorRef;
        @Nullable
        ViewTreeObserver.OnGlobalLayoutListener globalLayoutListener;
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
            if (isSwapProfileIconEnabled(activity)) {
                InstagramProfileIconController.schedulePreDrawReorder(activity);
            }
            if (isReelsHandleOnTopEnabled(activity)) {
                InstagramReelsTopHandle.syncReelsHandleForActivity(activity);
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
            ActivityState removed = ACTIVITY_STATES.remove(activity);
            if (removed != null) {
                detachLayoutWatcher(removed);
            }
            InstagramProfileIconController.cleanupForActivity(activity);
            InstagramReelsTopHandle.cleanupForActivity(activity);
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
                InstagramLayoutSettings.injectIntoHushgramFragmentIfNeeded(f);
            }
        }
    }
}
