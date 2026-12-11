package app.morphe.extension.instagram.patches.savedtab;

import android.app.Activity;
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
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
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
import android.preference.PreferenceCategory;
import android.preference.PreferenceScreen;
import android.view.DisplayCutout;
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
 * Instagram Tab Bar & Reels Enhancements Extension:
 * <ul>
 *   <li><b>Saved tab on tab bar</b>: Non-destructively adds a Saved bookmark tab to Instagram's
 *       bottom tab bar ({@code tab_bar}) without ever mutating {@code tab_bar}'s child list or
 *       child {@code LayoutParams}. Positions native tabs strictly via {@code translationX} using
 *       HushGram's exact {@code GlassTabBar} {@code holder}/{@code circle} geometry so Liquid Glass
 *       pill shape, size, active capsule, split-Search circle, and Reels layout stay 100% intact.</li>
 *   <li><b>Native persistent tab bar inside Saved (zero fake bar, zero bottom black bar)</b>:
 *       Pushes Instagram's native Tabbed Saved fragment directly onto the active tab inside
 *       {@code InstagramMainActivity} via Instagram's own {@code FragmentNavigator} and keeps
 *       Instagram's real {@code tab_bar} + HushGram's real {@code GlassTabBar} visible via the
 *       {@code TabHost} root-check hook.</li>
 *   <li><b>Profile photo -&gt; profile icon swap</b>: Hides the profile photo and circular border
 *       ring inside {@code profile_tab} (preserving tiny notification dots) and draws a crisp
 *       vector person silhouette matching the YouTube profile icon via {@link android.view.ViewOverlay}.</li>
 *   <li><b>Reels creator @handle + Follow button all the way at top</b>: Collects
 *       {@code clips_author_info_component} together with same-row Follow / Subscribe controls and
 *       renders them together all the way at the top of each Reel page with full native touch
 *       forwarding.</li>
 * </ul>
 */
@SuppressWarnings({"unused", "deprecation"})
public final class InstagramSavedTabFilter {

    private static final String PREFS_NAME = "morphe_ig_saved_tab_prefs";
    static final String PREF_ENABLED = "morphe_ig_saved_tab_enabled";
    static final String PREF_POSITION = "morphe_ig_saved_tab_position";
    static final String PREF_SWAP_PROFILE_ICON = "morphe_ig_swap_profile_icon";
    static final String PREF_REELS_HANDLE_TOP = "morphe_ig_reels_handle_top";

    static final String SAVED_TAB_TAG = "morphe_ig_saved_tab_overlay_button";
    private static final String EXTRA_OPENED_BY_SAVED_TAB = "morphe_ig_saved_tab_opened";

    // Instagram native resource ID names (stable across builds).
    private static final String ID_TAB_BAR = "tab_bar";
    private static final String ID_TAB_BAR_SHADOW = "tab_bar_shadow";
    private static final String ID_TAB_ICON = "tab_icon";
    private static final String ID_FEED_TAB = "feed_tab";
    static final String ID_SEARCH_TAB = "search_tab";
    private static final String ID_CLIPS_TAB = "clips_tab";
    private static final String ID_PROFILE_TAB = "profile_tab";
    private static final String ID_LAYOUT_CONTAINER_MAIN = "layout_container_main";

    // Fallback Saved URL handler constants (used ONLY if native in-tab push is unavailable).
    private static final String SAVED_LINK = "instagram://saved";
    private static final String SAVED_HANDLER_NEW =
            "com.instagram.save.urlhandlers.saved.SavedUrlHandlerActivity";
    private static final String SAVED_HANDLER_OLD =
            "com.instagram.urlhandlers.saved.SavedUrlHandlerActivity";
    private static final String LINK_BUNDLE_EXTRA = "com.instagram.url.extra.BUNDLE";
    private static final String SESSION_TOKEN_KEY = "IgSessionManager.SESSION_TOKEN_KEY";
    private static final String USER_SESSION_CLASS = "com.instagram.common.session.UserSession";
    private static final String HUSHGRAM_FROM_BOOKMARK = "hushgram_saved_from_bookmark";

    // Optional HushGram runtime interop class names (accessed purely via cached reflection).
    private static final String HUSHGRAM_PREF_FRAGMENT =
            "app.hushgram.extension.instagram.settings.HushgramPreferenceFragment";
    private static final String HUSHGRAM_ACCENT_THEME =
            "app.hushgram.extension.instagram.misc.AccentTheme";

    // Matches HushGram GlassTabBar.INNER_DP = 7.
    private static final float GLASS_INNER_DP = 7f;

    public static final String POS_BEFORE_PROFILE = "before_profile";
    public static final String POS_AFTER_HOME = "after_home";
    public static final String POS_AFTER_SEARCH = "after_search";
    public static final String POS_MIDDLE = "middle";
    public static final String POS_END = "end";
    public static final String POS_START = "start";

    static final String[] POSITION_VALUES = new String[]{
            POS_BEFORE_PROFILE,
            POS_AFTER_HOME,
            POS_AFTER_SEARCH,
            POS_MIDDLE,
            POS_END,
            POS_START,
    };

    static final String[] POSITION_LABELS = new String[]{
            "Before Profile",
            "After Home",
            "After Search",
            "Middle",
            "End (after Profile)",
            "Start (before Home)",
    };

    private static final long LAYOUT_SYNC_THROTTLE_MS = 160L;

    private static final AtomicBoolean INSTALLED = new AtomicBoolean(false);
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    private static final Map<Activity, ActivityState> ACTIVITY_STATES =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<ViewGroup, TabBarAttachment> ATTACHED_BARS =
            Collections.synchronizedMap(new WeakHashMap<>());

    // Live tracking of the tab host currently showing our in-tab native Saved fragment.
    @Nullable
    private static volatile WeakReference<Object> activeSavedHostRef;
    @Nullable
    private static volatile WeakReference<Object> activeSavedFragmentRef;
    @Nullable
    private static volatile WeakReference<View> activeSavedOriginTabRef;

    // Cached reflection lookups (avoid repeated reflection on draw/layout passes).
    private static volatile boolean accentMethodResolved;
    @Nullable
    private static volatile Method accentBarIconsMethod;
    private static volatile String cachedDiscoveredSavedHandler;

    private static volatile Class<?> cachedFragmentViewClass;
    @Nullable
    private static volatile Method cachedFragmentGetViewMethod;
    @Nullable
    private static volatile Field cachedFragmentViewField;
    private static volatile Class<?> cachedFragmentManagerPopClass;
    @Nullable
    private static volatile Method cachedFragmentManagerPopMethod;

    private static volatile boolean layerPaintFieldResolved;
    @Nullable
    private static volatile Field cachedLayerPaintField;

    private static final float[] MATRIX_VALUES = new float[9];
    private static final Rect TMP_VIS_RECT = new Rect();

    private InstagramSavedTabFilter() {
    }

    // -------------------------------------------------------------------------
    // Patch-time configurable stubs & bytecode hooks (matched by InstagramSavedTabPatch.kt)
    // -------------------------------------------------------------------------

    /**
     * Overridden at patch time by {@code InstagramSavedTabPatch} from the Morphe patch option.
     */
    public static boolean defaultEnabled() {
        return false;
    }

    /**
     * Overridden at patch time by {@code InstagramSavedTabPatch} from the Morphe patch option.
     */
    public static String defaultPosition() {
        return POS_BEFORE_PROFILE;
    }

    /**
     * Overridden at patch time by {@code InstagramSavedTabPatch} from the Morphe patch option.
     */
    public static boolean defaultSwapProfileIcon() {
        return false;
    }

    /**
     * Overridden at patch time by {@code InstagramSavedTabPatch} from the Morphe patch option.
     */
    public static boolean defaultReelsHandleOnTop() {
        return false;
    }

    /**
     * Overridden at patch time with Instagram's native Tabbed Saved fragment class name.
     */
    public static String savedTabbedFragmentClass() {
        return "";
    }

    /**
     * Overridden at patch time with Instagram's native Grid Saved fragment class name.
     */
    public static String savedGridFragmentClass() {
        return "";
    }

    /**
     * Rewritten at patch time to instantiate Instagram's native Tabbed Saved fragment via
     * Instagram's Saved fragment factory and push it onto the active tab via Instagram's own
     * {@code FragmentNavigator}. The 3rd and 4th parameters serve as scratch registers for smali.
     */
    public static boolean pushSavedOnTab(
            @Nullable Object activity,
            @Nullable Object session,
            @Nullable Object scratchFrag,
            @Nullable Object scratchNav
    ) {
        return false;
    }

    /**
     * Rewritten at patch time to return the current fragment list of an Instagram {@code TabHost}.
     */
    public static List<?> listTabHostFragments(@Nullable Object host) {
        return Collections.emptyList();
    }

    /**
     * Rewritten at patch time to return the child {@code FragmentManager} of an Instagram {@code TabHost}.
     */
    @Nullable
    public static Object getTabHostFragmentManager(@Nullable Object host) {
        return null;
    }

    /**
     * Hooked right after Instagram's tab-root check on both {@code TabHost} deciders.
     * Returns non-zero ({@code 1}) when our Saved fragment is at the top of {@code host} so
     * Instagram's REAL native {@code tab_bar} (and HushGram's REAL {@code GlassTabBar}) stay
     * visible and interactive inside Saved with zero fake bar and zero bottom black bar.
     */
    public static int keepTabBarForSaved(int atRoot, @Nullable Object host) {
        if (host == null) return atRoot;
        try {
            List<?> fragments = listTabHostFragments(host);
            if (fragments != null && !fragments.isEmpty()) {
                Object top = fragments.get(fragments.size() - 1);
                if (top != null && isSavedFragmentClassName(top.getClass().getName())) {
                    activeSavedHostRef = new WeakReference<>(host);
                    activeSavedFragmentRef = new WeakReference<>(top);
                    return 1;
                }
            }
            Object prevHost = activeSavedHostRef != null ? activeSavedHostRef.get() : null;
            if (prevHost == host) {
                clearActiveSavedState();
            }
        } catch (Throwable ignored) {
        }
        return atRoot;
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

    private static final class MorpheLoggerBridge {
        static void debug(@NonNull String message) {
            app.morphe.extension.shared.Logger.printDebug(() -> message);
        }
    }

    static void logDebug(@NonNull String message) {
        try {
            MorpheLoggerBridge.debug(message);
        } catch (LinkageError | RuntimeException ignored) {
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
            logDebug("InstagramSavedTab ready activity=" + activity.getClass().getSimpleName());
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
            PreferenceCategory target = InstagramSavedTabSettings.findOrCreateTabBarCategory(screen, context);
            if (target == null) return;
            InstagramSavedTabSettings.addPreferencesToCategory(target, context);
            logDebug("InstagramSavedTab registered HushGram TabBar preferences");
        } catch (Throwable ignored) {
        }
    }

    // -------------------------------------------------------------------------
    // Native in-tab Saved state helpers
    // -------------------------------------------------------------------------

    private static boolean isSavedFragmentClassName(@Nullable String className) {
        if (className == null || className.isEmpty()) return false;
        String tabbed = savedTabbedFragmentClass();
        if (tabbed != null && !tabbed.isEmpty() && tabbed.equals(className)) {
            return true;
        }
        String grid = savedGridFragmentClass();
        return grid != null && !grid.isEmpty() && grid.equals(className);
    }

    private static void clearActiveSavedState() {
        activeSavedHostRef = null;
        activeSavedFragmentRef = null;
        activeSavedOriginTabRef = null;
    }

    @Nullable
    private static View getFragmentRootView(@Nullable Object fragment) {
        if (fragment == null) return null;
        try {
            Class<?> cls = fragment.getClass();
            if (cachedFragmentViewClass != cls) {
                Method getViewMethod = null;
                try {
                    Method m = cls.getMethod("getView");
                    if (m.getReturnType() == View.class) {
                        getViewMethod = m;
                    }
                } catch (Throwable ignored) {
                }

                Field foundField = null;
                if (getViewMethod == null) {
                    // Walk to the highest superclass declaring a non-static View field (androidx Fragment.mView),
                    // avoiding subclass-specific View fields like empty/header views.
                    for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
                        Field named = null;
                        Field first = null;
                        for (Field f : c.getDeclaredFields()) {
                            if (f.getType() == View.class && !Modifier.isStatic(f.getModifiers())) {
                                if ("mView".equals(f.getName())) {
                                    named = f;
                                    break;
                                }
                                if (first == null) {
                                    first = f;
                                }
                            }
                        }
                        Field picked = named != null ? named : first;
                        if (picked != null) {
                            picked.setAccessible(true);
                            foundField = picked;
                        }
                    }
                }

                cachedFragmentGetViewMethod = getViewMethod;
                cachedFragmentViewField = foundField;
                cachedFragmentViewClass = cls;
            }

            Method gm = cachedFragmentGetViewMethod;
            if (gm != null) {
                Object val = gm.invoke(fragment);
                return val instanceof View ? (View) val : null;
            }
            Field vf = cachedFragmentViewField;
            if (vf != null) {
                Object val = vf.get(fragment);
                return val instanceof View ? (View) val : null;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static boolean isFragmentActuallyVisible(@Nullable Object fragment) {
        View root = getFragmentRootView(fragment);
        if (root == null || !root.isAttachedToWindow() || !root.isShown()) {
            return false;
        }
        if (root.getWidth() <= 0 || root.getHeight() <= 0) {
            return false;
        }
        if (!root.getGlobalVisibleRect(TMP_VIS_RECT)) {
            return false;
        }
        int screenW = root.getResources().getDisplayMetrics().widthPixels;
        return TMP_VIS_RECT.width() >= Math.max(1, screenW / 3) && TMP_VIS_RECT.height() > 0;
    }

    private static void tryPopSavedFromHost(@Nullable Object host) {
        if (host == null) return;
        try {
            List<?> fragments = listTabHostFragments(host);
            if (fragments == null || fragments.isEmpty()) return;
            Object top = fragments.get(fragments.size() - 1);
            if (top == null || !isSavedFragmentClassName(top.getClass().getName())) return;

            Object fm = getTabHostFragmentManager(host);
            if (fm == null) return;
            Class<?> fmCls = fm.getClass();
            if (cachedFragmentManagerPopClass != fmCls) {
                Method pop = null;
                try {
                    pop = fmCls.getMethod("popBackStack");
                } catch (Throwable ignored) {
                }
                cachedFragmentManagerPopMethod = pop;
                cachedFragmentManagerPopClass = fmCls;
            }
            Method pop = cachedFragmentManagerPopMethod;
            if (pop != null) {
                pop.invoke(fm);
            }
        } catch (Throwable ignored) {
        }
    }

    private static boolean isSavedCurrentlyVisible() {
        Object host = activeSavedHostRef != null ? activeSavedHostRef.get() : null;
        if (host == null) return false;
        try {
            List<?> fragments = listTabHostFragments(host);
            if (fragments == null || fragments.isEmpty()) {
                clearActiveSavedState();
                return false;
            }
            Object top = fragments.get(fragments.size() - 1);
            if (top == null || !isSavedFragmentClassName(top.getClass().getName())) {
                clearActiveSavedState();
                return false;
            }
            activeSavedFragmentRef = new WeakReference<>(top);
            // Verify the Saved fragment's own View is actually visible on screen right now
            // (switching to another tab leaves the old TabHost's backstack intact off-screen).
            return isFragmentActuallyVisible(top);
        } catch (Throwable ignored) {
        }
        return false;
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

    public static boolean isSwapProfileIconEnabled(@Nullable Context context) {
        if (context == null) return defaultSwapProfileIcon();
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
        if (context == null) return defaultReelsHandleOnTop();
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

    private static String normalizePosition(@Nullable String raw) {
        if (raw == null) return POS_BEFORE_PROFILE;
        for (String valid : POSITION_VALUES) {
            if (valid.equals(raw)) return valid;
        }
        return POS_BEFORE_PROFILE;
    }

    static String positionLabel(@Nullable String position) {
        String normalized = normalizePosition(position);
        for (int i = 0; i < POSITION_VALUES.length; i++) {
            if (POSITION_VALUES[i].equals(normalized)) {
                return POSITION_LABELS[i];
            }
        }
        return POSITION_LABELS[0];
    }

    static int positionIndex(@Nullable String position) {
        String normalized = normalizePosition(position);
        for (int i = 0; i < POSITION_VALUES.length; i++) {
            if (POSITION_VALUES[i].equals(normalized)) return i;
        }
        return 0;
    }

    // -------------------------------------------------------------------------
    // Activity & Fragment lifecycle watching
    // -------------------------------------------------------------------------

    private static boolean isSavedFallbackActivity(@NonNull Activity activity) {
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

        if (isSavedFallbackActivity(activity)) {
            attachFallbackSavedEdgeFix(activity);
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

        InstagramReelsTopHandle.ensureReelsHandleAttached(activity);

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
                                                InstagramReelsTopHandle.syncReelsHandleForActivity(a);
                                            }
                                        }, LAYOUT_SYNC_THROTTLE_MS);
                                    }
                                    return;
                                }
                                capturedState.lastSyncMs = now;
                                ensureTabBarAttached(act);
                                InstagramReelsTopHandle.syncReelsHandleForActivity(act);
                            }
                        }
                );
            }
        }

        MAIN_HANDLER.post(() -> {
            ensureTabBarAttached(activity);
            InstagramReelsTopHandle.syncReelsHandleForActivity(activity);
        });
    }

    private static void refreshAllActivities() {
        Runnable task = () -> {
            List<Activity> snapshot = new ArrayList<>();
            synchronized (ACTIVITY_STATES) {
                snapshot.addAll(ACTIVITY_STATES.keySet());
            }
            for (Activity activity : snapshot) {
                if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                    if (isSavedFallbackActivity(activity)) {
                        syncFallbackSavedEdgeFix(activity);
                    } else {
                        ensureTabBarAttached(activity);
                        InstagramReelsTopHandle.syncReelsHandleForActivity(activity);
                    }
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
    // Fallback SavedUrlHandlerActivity edge-to-edge cleanup (only if opened directly)
    // -------------------------------------------------------------------------

    private static void attachFallbackSavedEdgeFix(@NonNull Activity activity) {
        ActivityState state;
        synchronized (ACTIVITY_STATES) {
            state = ACTIVITY_STATES.get(activity);
            if (state == null) {
                state = new ActivityState(activity);
                ACTIVITY_STATES.put(activity, state);
            }
        }

        syncFallbackSavedEdgeFix(activity);

        if (!state.savedEdgeWatcherRegistered && activity.getWindow() != null) {
            final View decor = activity.getWindow().getDecorView();
            if (decor != null) {
                state.savedEdgeWatcherRegistered = true;
                final WeakReference<Activity> actRef = new WeakReference<>(activity);
                long[] delays = new long[]{80L, 260L, 650L};
                for (long delay : delays) {
                    decor.postDelayed(() -> {
                        Activity a = actRef.get();
                        if (a != null && !a.isFinishing() && !a.isDestroyed()) {
                            syncFallbackSavedEdgeFix(a);
                        }
                    }, delay);
                }
            }
        }
    }

    private static void syncFallbackSavedEdgeFix(@NonNull Activity activity) {
        try {
            Window window = activity.getWindow();
            if (window == null) return;
            View decor = window.getDecorView();
            if (decor == null) return;

            boolean isNight = (activity.getResources().getConfiguration().uiMode
                    & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;

            window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_NAVIGATION);
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setNavigationBarColor(Color.TRANSPARENT);
            if (Build.VERSION.SDK_INT >= 29) {
                window.setNavigationBarContrastEnforced(false);
            }
            if (Build.VERSION.SDK_INT >= 30) {
                window.setDecorFitsSystemWindows(false);
                WindowInsetsController controller = window.getInsetsController();
                if (controller != null) {
                    int lightNav = WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                    controller.setSystemBarsAppearance(isNight ? 0 : lightNav, lightNav);
                }
            } else {
                int flags = decor.getSystemUiVisibility()
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION;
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
                if (navBg.getVisibility() != View.INVISIBLE) {
                    navBg.setVisibility(View.INVISIBLE);
                }
            }

            View content = decor.findViewById(android.R.id.content);
            int decorH = decor.getHeight();
            int navInsetBottom = getNavBarInsetBottom(decor);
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

            int shadowId = resolveId(activity, ID_TAB_BAR_SHADOW);
            View shadow = shadowId != 0 ? decor.findViewById(shadowId) : null;
            if (shadow != null && shadow.getVisibility() != View.GONE) {
                shadow.setVisibility(View.GONE);
            }

            if (decor instanceof ViewGroup && ((ViewGroup) decor).getChildCount() > 0) {
                View firstChild = ((ViewGroup) decor).getChildAt(0);
                if (firstChild != null && firstChild != navBg) {
                    if (firstChild.getPaddingBottom() > 0) {
                        firstChild.setPadding(
                                firstChild.getPaddingLeft(),
                                firstChild.getPaddingTop(),
                                firstChild.getPaddingRight(),
                                0
                        );
                    }
                    if (firstChild.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
                        ViewGroup.MarginLayoutParams lp =
                                (ViewGroup.MarginLayoutParams) firstChild.getLayoutParams();
                        if (lp.bottomMargin > 0) {
                            lp.bottomMargin = 0;
                            firstChild.setLayoutParams(lp);
                        }
                    }
                }
            }

            if (content != null && content.getPaddingBottom() > 0) {
                content.setPadding(
                        content.getPaddingLeft(),
                        content.getPaddingTop(),
                        content.getPaddingRight(),
                        0
                );
            }

            int mainId = resolveId(activity, ID_LAYOUT_CONTAINER_MAIN);
            View mainContainer = mainId != 0 ? decor.findViewById(mainId) : null;
            if (mainContainer != null) {
                if (mainContainer.getPaddingBottom() > 0) {
                    mainContainer.setPadding(
                            mainContainer.getPaddingLeft(),
                            mainContainer.getPaddingTop(),
                            mainContainer.getPaddingRight(),
                            0
                    );
                }
                if (mainContainer.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
                    ViewGroup.MarginLayoutParams mlp =
                            (ViewGroup.MarginLayoutParams) mainContainer.getLayoutParams();
                    if (mlp.bottomMargin > 0) {
                        mlp.bottomMargin = 0;
                        mainContainer.setLayoutParams(mlp);
                    }
                }
            }

            if (content instanceof ViewGroup) {
                cleanStrayBottomBarInSavedTree(
                        (ViewGroup) content,
                        decorH,
                        navInsetBottom,
                        surfaceColor,
                        0
                );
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
        int[] best = new int[]{0, -1, 0};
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
            boolean dark = isColorDark(c);
            if ((isNight == dark) && depth >= best[1]) {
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

            String clsName = child.getClass().getName();
            if (child instanceof ViewGroup
                    && (clsName.contains("RecyclerView") || clsName.contains("ListView"))) {
                ViewGroup vg = (ViewGroup) child;
                if (vg.getClipToPadding()) {
                    vg.setClipToPadding(false);
                }
                if (navInsetBottom > 0 && vg.getPaddingBottom() < navInsetBottom) {
                    vg.setPadding(
                            vg.getPaddingLeft(),
                            vg.getPaddingTop(),
                            vg.getPaddingRight(),
                            navInsetBottom
                    );
                }
            }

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

    private static void scrollActivityContentToTop(@NonNull Activity activity) {
        try {
            View scrollView = null;
            Object savedFrag = activeSavedFragmentRef != null ? activeSavedFragmentRef.get() : null;
            View savedRoot = getFragmentRootView(savedFrag);
            if (savedRoot instanceof ViewGroup && savedRoot.isShown()) {
                scrollView = findFirstVisibleRecycler((ViewGroup) savedRoot, 0);
            }
            if (scrollView == null && activity.getWindow() != null) {
                View content = activity.getWindow().getDecorView().findViewById(android.R.id.content);
                if (content instanceof ViewGroup) {
                    scrollView = findFirstVisibleRecycler((ViewGroup) content, 0);
                }
            }
            if (scrollView == null) return;
            try {
                Method smooth = scrollView.getClass().getMethod("smoothScrollToPosition", int.class);
                smooth.invoke(scrollView, 0);
            } catch (Throwable ignored) {
                scrollView.scrollTo(0, 0);
            }
        } catch (Throwable ignored) {
        }
    }

    @Nullable
    private static View findFirstVisibleRecycler(@NonNull ViewGroup group, int depth) {
        if (depth > 12) return null;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child.getVisibility() != View.VISIBLE) continue;
            if (SAVED_TAB_TAG.equals(child.getTag())) continue;
            String name = child.getClass().getName();
            if ((name.contains("RecyclerView") || name.contains("ListView"))
                    && child.getHeight() > group.getHeight() / 3) {
                return child;
            }
            if (child instanceof ViewGroup) {
                View found = findFirstVisibleRecycler((ViewGroup) child, depth + 1);
                if (found != null) return found;
            }
        }
        return null;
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

    static int getTopSafeInset(@NonNull View decor) {
        try {
            WindowInsets insets = decor.getRootWindowInsets();
            if (insets == null) return 0;
            int statusTop;
            if (Build.VERSION.SDK_INT >= 30) {
                statusTop = insets.getInsets(WindowInsets.Type.statusBars()).top;
            } else {
                statusTop = insets.getSystemWindowInsetTop();
            }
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

    // HushGram GlassTabBar reflection extracted to InstagramGlassGeometry.java.

    // -------------------------------------------------------------------------
    // Non-destructive tab bar attachment (ZERO tabBar.addView/removeView mutations!)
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

    private static void scheduleTabBarPreDrawReorder(@Nullable Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (activity.getWindow() == null) return;
        try {
            View decor = activity.getWindow().getDecorView();
            if (decor == null) return;
            int tabBarId = resolveId(activity, ID_TAB_BAR);
            if (tabBarId == 0) return;
            View tabBarView = decor.findViewById(tabBarId);
            if (!(tabBarView instanceof ViewGroup)) return;
            TabBarAttachment attachment;
            synchronized (ATTACHED_BARS) {
                attachment = ATTACHED_BARS.get((ViewGroup) tabBarView);
            }
            if (attachment != null) {
                attachment.schedulePreDrawReorder();
            }
        } catch (Throwable ignored) {
        }
    }

    private static final class TabBarAttachment {
        final WeakReference<Activity> activityRef;
        final WeakReference<ViewGroup> tabBarRef;
        final Map<View, Float> appliedShifts = new WeakHashMap<>();
        final Map<View, Float> hiddenAvatarAlphas = new WeakHashMap<>();
        final InstagramGlassGeometry.GlassGeometry glass = new InstagramGlassGeometry.GlassGeometry();

        @Nullable
        View overlayButton;
        @Nullable
        ImageView iconView;
        @Nullable
        InstagramTabIcons.SavedBookmarkDrawable bookmarkDrawable;

        @Nullable
        WeakReference<View> swappedProfileTabRef;
        @Nullable
        InstagramTabIcons.ProfilePersonDrawable profileIconDrawable;

        @Nullable
        Drawable lastObservedBarBg;
        boolean reorderedListener;
        boolean pendingOverlayReorder;

        final ViewTreeObserver.OnPreDrawListener preDrawListener = () -> {
            syncFrame();
            return true;
        };

        final View.OnAttachStateChangeListener attachListener = new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(@NonNull View v) {
                schedulePreDrawReorder();
            }

            @Override
            public void onViewDetachedFromWindow(@NonNull View v) {
                hideOverlayButton();
            }
        };

        TabBarAttachment(@NonNull Activity activity, @NonNull ViewGroup tabBar) {
            this.activityRef = new WeakReference<>(activity);
            this.tabBarRef = new WeakReference<>(tabBar);
        }

        void registerListeners() {
            ViewGroup tabBar = tabBarRef.get();
            if (tabBar == null) return;
            tabBar.addOnAttachStateChangeListener(attachListener);
            ViewTreeObserver vto = tabBar.getViewTreeObserver();
            if (vto.isAlive()) {
                vto.addOnPreDrawListener(preDrawListener);
            }
            schedulePreDrawReorder();
        }

        void schedulePreDrawReorder() {
            ViewGroup tabBar = tabBarRef.get();
            if (tabBar == null) return;
            tabBar.post(this::movePreDrawListenerToEnd);
            tabBar.postDelayed(this::movePreDrawListenerToEnd, 120L);
            tabBar.postDelayed(this::movePreDrawListenerToEnd, 400L);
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

                // Whenever GlassTabBar replaces tabBar's background drawable, ensure our
                // OnPreDrawListener sits at the end so it ALWAYS runs AFTER GlassTabBar.onPreDraw()
                // and BEFORE GlassTabBar.PillDrawable.draw().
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

                if (!tabBar.isShown() || tabBar.getWidth() <= 0 || tabBar.getHeight() <= 0) {
                    hideOverlayButton();
                    return;
                }

                // Collect visible native tabs (tabBar contains ONLY native Instagram children!).
                List<View> visibleNative = new ArrayList<>();
                List<View> allNative = new ArrayList<>();
                View selectedNativeTab = null;
                for (int i = 0; i < tabBar.getChildCount(); i++) {
                    View child = tabBar.getChildAt(i);
                    allNative.add(child);
                    if (child.getVisibility() == View.VISIBLE && child.getWidth() > 0) {
                        visibleNative.add(child);
                        if (child.isSelected()) {
                            selectedNativeTab = child;
                        }
                    }
                }
                if (visibleNative.isEmpty()) {
                    hideOverlayButton();
                    return;
                }

                // If the user opened Saved on one tab (e.g. Home) and then tapped a DIFFERENT
                // native tab (e.g. Reels or Profile), pop Saved from the previous tab's backstack
                // and clear active Saved state immediately so Saved never gets stuck "selected".
                View originTab = activeSavedOriginTabRef != null ? activeSavedOriginTabRef.get() : null;
                if (originTab != null && selectedNativeTab != null && selectedNativeTab != originTab) {
                    Object prevHost = activeSavedHostRef != null ? activeSavedHostRef.get() : null;
                    clearActiveSavedState();
                    tryPopSavedFromHost(prevHost);
                }

                // Sort by native layout X coordinate (matches GlassTabBar.arrangeTabs()).
                Collections.sort(visibleNative, Comparator.comparingInt(View::getLeft));

                // Read HushGram GlassTabBar's exact geometry & color state ONCE per frame.
                InstagramGlassGeometry.readGlassGeometry(tabBar, glass);

                boolean savedVisible = isSavedCurrentlyVisible();
                if (savedVisible && selectedNativeTab != null
                        && (activeSavedOriginTabRef == null || activeSavedOriginTabRef.get() == null)) {
                    activeSavedOriginTabRef = new WeakReference<>(selectedNativeTab);
                }

                int resolvedIconPx = computeTargetIconPx(activity, visibleNative);
                int resolvedIconColor = resolveIconColor(activity, tabBar, glass);
                Paint siblingLayerPaint = glass.iconColor != 0
                        ? null
                        : findSiblingLayerPaint(activity, visibleNative);

                // Sync profile photo -> crisp vector profile icon swap (independent of Saved tab toggle).
                syncProfileIconSwap(
                        activity,
                        tabBar,
                        resolvedIconPx,
                        resolvedIconColor,
                        siblingLayerPaint,
                        savedVisible
                );

                if (!isEnabled(activity)) {
                    restoreNativeShifts();
                    removeOverlayButton();
                    return;
                }

                if (tabBar.getClipChildren()) {
                    tabBar.setClipChildren(false);
                }

                // If Liquid Glass is active but GlassTabBar hasn't populated holder or pillRect yet
                // on frame 1, wait one frame so we never misplace tabs even briefly.
                if (glass.isGlassBar && glass.isLiquid && glass.holder.isEmpty() && glass.pillRect.isEmpty()) {
                    tabBar.postInvalidateOnAnimation();
                    return;
                }

                // Respect HushGram's Liquid Glass compact-scroll mode (fading/tucking unselected tabs).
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

                boolean compacting = glass.compact > 0.01f || (unselectedCount > 0 && peerAlpha < 0.99f);
                float compactFade = compacting
                        ? (glass.compact > 0.01f ? Math.max(0f, 1f - glass.compact) : peerAlpha)
                        : 1f;

                // Identify split Search tab cleanly from GlassTabBar's exact circle RectF.
                int searchId = resolveId(activity, ID_SEARCH_TAB);
                View splitSearch = null;
                if (glass.hasSplitSearch && searchId != 0) {
                    for (View tab : visibleNative) {
                        if (tab.getId() == searchId) {
                            splitSearch = tab;
                            break;
                        }
                    }
                }
                if (splitSearch != null) {
                    // Never track splitSearch in appliedShifts (GlassTabBar owns it when Saved is off).
                    appliedShifts.remove(splitSearch);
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

                float density = tabBar.getResources().getDisplayMetrics().density;
                float innerPx = GLASS_INNER_DP * density;

                // Compute exact horizontal & vertical span of the pill holding pillTabs.
                float spanLeft;
                float spanRight;
                float slotTop;
                float slotH;

                if (glass.isLiquid && !glass.holder.isEmpty()) {
                    spanLeft = glass.holder.left + innerPx;
                    spanRight = glass.holder.right - innerPx;
                    slotTop = glass.holder.top;
                    slotH = glass.holder.height();
                } else if (glass.isGlassBar && !glass.pillRect.isEmpty()) {
                    spanLeft = glass.pillRect.left + innerPx;
                    spanRight = glass.pillRect.right - innerPx;
                    slotTop = glass.pillRect.top;
                    slotH = glass.pillRect.height();
                } else {
                    spanLeft = tabBar.getPaddingLeft();
                    spanRight = tabBar.getWidth() - tabBar.getPaddingRight();
                    View refTab = pillTabs.get(0);
                    int refH = refTab.getHeight();
                    if (refH > 0) {
                        slotTop = refTab.getTop();
                        slotH = refH;
                    } else {
                        slotTop = tabBar.getPaddingTop();
                        slotH = Math.max(1f, tabBar.getHeight() - tabBar.getPaddingTop() - tabBar.getPaddingBottom());
                    }
                }

                float spanW = spanRight - spanLeft;
                if (spanW <= 0f || slotH <= 0f) {
                    hideOverlayButton();
                    return;
                }

                int n = pillTabs.size();
                int totalSlots = n + 1;
                float slotW = spanW / totalSlots;
                int slotWInt = Math.max(1, Math.round(slotW));
                String position = getPosition(activity);
                int targetSlot = computeTargetSlot(activity, pillTabs, position);

                // Position native tabs strictly via translationX ONLY (NEVER mutate child LayoutParams
                // width/weight, which breaks GlassTabBar's pill shape/size and triggers requestLayout()
                // across tabBar's parent container and Reels viewers — matching GlassTabBar.arrangeTabs()).
                // During compacting, let HushGram's compact animation tuck native tabs undisturbed.
                if (!compacting) {
                    if (splitSearch != null && !glass.circle.isEmpty()) {
                        float rawSearchCenter = (splitSearch.getLeft() + splitSearch.getRight()) * 0.5f;
                        float searchShift = Math.round(glass.circle.centerX() - rawSearchCenter);
                        if (Math.abs(splitSearch.getTranslationX() - searchShift) > 0.5f) {
                            splitSearch.setTranslationX(searchShift);
                        }
                    }

                    // Shift ONLY native pillTabs via translationX (ZERO tabBar layout mutations!).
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
                }

                int btnW = slotWInt;
                int btnH = Math.max(1, Math.round(slotH));

                // Avoid creating a brand-new overlayButton while completely faded out in compact mode.
                if (compacting && overlayButton == null && compactFade <= 0.02f) {
                    return;
                }

                View button = ensureOverlayButton(activity, tabBar, btnW, btnH);
                if (button == null) return;

                if (!compacting) {
                    ViewGroup.LayoutParams lp = button.getLayoutParams();
                    if (lp != null && (Math.abs(lp.width - btnW) > 2 || Math.abs(lp.height - btnH) > 2)) {
                        lp.width = btnW;
                        lp.height = btnH;
                        button.setLayoutParams(lp);
                    }
                }

                float localLeft = spanLeft + targetSlot * slotW;
                float localTop = slotTop;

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

                float barAlpha = tabBar.getAlpha();
                float finalAlpha = barAlpha * compactFade;
                boolean tabBarOffscreen = Math.abs(tabBar.getTranslationY()) > tabBar.getHeight() * 0.5f
                        || Math.abs(tabBar.getTranslationX()) > tabBar.getWidth() * 0.5f;

                if (button.getAlpha() != finalAlpha) button.setAlpha(finalAlpha);
                int wantedVis = finalAlpha <= 0.02f ? View.INVISIBLE : View.VISIBLE;
                if (button.getVisibility() != wantedVis) button.setVisibility(wantedVis);
                button.setClickable(!tabBarOffscreen && !compacting && barAlpha > 0.25f && compactFade > 0.5f);

                // Match tabBar's exact elevation and translationZ when sharing tabBar's parent so
                // child index (barIdx + 1) keeps overlayButton ABOVE tabBar and BELOW bottom sheets!
                float targetElev = tabBar.getElevation();
                if (button.getElevation() != targetElev) button.setElevation(targetElev);
                float targetZ = (buttonParent == tabBar.getParent())
                        ? tabBar.getTranslationZ()
                        : tabBar.getTranslationZ() + 0.5f;
                if (button.getTranslationZ() != targetZ) button.setTranslationZ(targetZ);

                syncOverlayIconStyle(resolvedIconPx, resolvedIconColor, siblingLayerPaint, savedVisible);
            } catch (Throwable ignored) {
            }
        }

        private void syncProfileIconSwap(
                @NonNull Activity activity,
                @NonNull ViewGroup tabBar,
                int iconPx,
                int iconColor,
                @Nullable Paint siblingLayerPaint,
                boolean savedVisible
        ) {
            int profileId = resolveId(activity, ID_PROFILE_TAB);
            View profileTab = profileId != 0 ? tabBar.findViewById(profileId) : null;

            if (!isSwapProfileIconEnabled(activity) || profileTab == null) {
                restoreProfileAvatar();
                return;
            }

            View prevProfile = swappedProfileTabRef != null ? swappedProfileTabRef.get() : null;
            if (prevProfile != null && prevProfile != profileTab) {
                restoreProfileAvatar();
            }

            float density = activity.getResources().getDisplayMetrics().density;
            int badgeMaxPx = Math.round(14f * density);

            // Hide BOTH the profile photo AND its circular border ring inside profile_tab while
            // keeping tiny notification dots/badges visible.
            hideProfileAvatarChildren(profileTab, badgeMaxPx);

            boolean overlayChanged = false;
            if (profileIconDrawable == null) {
                profileIconDrawable = new InstagramTabIcons.ProfilePersonDrawable(density);
            }
            if (prevProfile != profileTab) {
                try {
                    profileTab.getOverlay().add(profileIconDrawable);
                    swappedProfileTabRef = new WeakReference<>(profileTab);
                    overlayChanged = true;
                } catch (Throwable ignored) {
                }
            }

            int pw = profileTab.getWidth();
            int ph = profileTab.getHeight();
            if (pw > 0 && ph > 0) {
                int half = iconPx / 2;
                int cx = pw / 2;
                int cy = ph / 2;
                Rect bounds = profileIconDrawable.getBounds();
                if (bounds.left != cx - half || bounds.top != cy - half
                        || bounds.right != cx - half + iconPx || bounds.bottom != cy - half + iconPx) {
                    profileIconDrawable.setBounds(cx - half, cy - half, cx - half + iconPx, cy - half + iconPx);
                    overlayChanged = true;
                }
            }
            if (profileIconDrawable.setColorAndCheck(iconColor)) {
                overlayChanged = true;
            }
            if (profileIconDrawable.setSelectedStateAndCheck(profileTab.isSelected() && !savedVisible)) {
                overlayChanged = true;
            }
            ColorFilter cf = siblingLayerPaint != null ? siblingLayerPaint.getColorFilter() : null;
            if (profileIconDrawable.setColorFilterAndCheck(cf)) {
                overlayChanged = true;
            }
            if (overlayChanged) {
                profileTab.invalidate();
            }
        }

        private void hideProfileAvatarChildren(@NonNull View root, int badgeMaxPx) {
            if (!(root instanceof ViewGroup)) return;
            ViewGroup vg = (ViewGroup) root;
            for (int i = 0; i < vg.getChildCount(); i++) {
                View child = vg.getChildAt(i);
                if (isLikelyBadgeView(child, badgeMaxPx)) {
                    continue;
                }
                if (child instanceof ViewGroup && containsBadgeDescendant((ViewGroup) child, badgeMaxPx)) {
                    hideProfileAvatarChildren(child, badgeMaxPx);
                } else {
                    // Hides avatar ImageView, circular white border ring, GradientSpinner, and wrappers.
                    if (!hiddenAvatarAlphas.containsKey(child)) {
                        hiddenAvatarAlphas.put(child, child.getAlpha());
                    }
                    if (child.getAlpha() != 0f) {
                        child.setAlpha(0f);
                    }
                }
            }
        }

        private boolean containsBadgeDescendant(@NonNull ViewGroup group, int badgeMaxPx) {
            for (int i = 0; i < group.getChildCount(); i++) {
                View child = group.getChildAt(i);
                if (isLikelyBadgeView(child, badgeMaxPx)) return true;
                if (child instanceof ViewGroup && containsBadgeDescendant((ViewGroup) child, badgeMaxPx)) {
                    return true;
                }
            }
            return false;
        }

        private boolean isLikelyBadgeView(@NonNull View view, int badgeMaxPx) {
            try {
                int w = view.getWidth();
                int h = view.getHeight();

                // Never skip a non-tiny ViewGroup wrapper (e.g. a container wrapping BOTH avatar
                // and notification dot whose ID happens to contain "badge" or "notification").
                if (view instanceof ViewGroup && ((ViewGroup) view).getChildCount() > 0) {
                    return w > 0 && h > 0 && w <= badgeMaxPx && h <= badgeMaxPx;
                }

                int id = view.getId();
                if (id != View.NO_ID && id != 0) {
                    String name = view.getResources().getResourceEntryName(id);
                    if (name != null) {
                        String lower = name.toLowerCase();
                        if (lower.contains("avatar") || lower.contains("profile")
                                || lower.contains("ring") || lower.contains("border")
                                || lower.contains("spinner") || lower.contains("icon")) {
                            return false;
                        }
                        if (lower.equals("notification") || lower.equals("led_badge")
                                || lower.contains("badge") || lower.contains("notification")
                                || lower.contains("dot")) {
                            return w <= badgeMaxPx * 2 && h <= badgeMaxPx * 2;
                        }
                    }
                }
                if (w > 0 && h > 0 && w <= badgeMaxPx && h <= badgeMaxPx) {
                    return true;
                }
            } catch (Throwable ignored) {
            }
            return false;
        }

        void restoreProfileAvatar() {
            View prev = swappedProfileTabRef != null ? swappedProfileTabRef.get() : null;
            if (prev != null && profileIconDrawable != null) {
                try {
                    prev.getOverlay().remove(profileIconDrawable);
                    prev.invalidate();
                } catch (Throwable ignored) {
                }
            }
            swappedProfileTabRef = null;
            for (Map.Entry<View, Float> e : new ArrayList<>(hiddenAvatarAlphas.entrySet())) {
                View v = e.getKey();
                Float orig = e.getValue();
                if (v != null && orig != null) {
                    v.setAlpha(orig);
                }
            }
            hiddenAvatarAlphas.clear();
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
                // Only if overlayButton somehow fell BEHIND tabBar, schedule a post() reorder
                // outside onPreDraw() so we never call host.requestLayout() mid-frame.
                if (host == tabBar.getParent() && !pendingOverlayReorder) {
                    int barIdx = host.indexOfChild(tabBar);
                    int btnIdx = host.indexOfChild(overlayButton);
                    if (barIdx >= 0 && btnIdx >= 0 && btnIdx < barIdx) {
                        pendingOverlayReorder = true;
                        final View btnToMove = overlayButton;
                        host.post(() -> {
                            pendingOverlayReorder = false;
                            if (btnToMove.getParent() != host || tabBar.getParent() != host) return;
                            int bi = host.indexOfChild(tabBar);
                            int oi = host.indexOfChild(btnToMove);
                            if (bi >= 0 && oi >= 0 && oi < bi) {
                                host.removeView(btnToMove);
                                int nbi = host.indexOfChild(tabBar);
                                host.addView(btnToMove, nbi >= 0 ? Math.min(nbi + 1, host.getChildCount()) : host.getChildCount());
                            }
                        });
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

            InstagramTabIcons.SavedBookmarkDrawable drawable = new InstagramTabIcons.SavedBookmarkDrawable(density);
            drawable.setColor(resolveIconColor(activity, tabBar, glass));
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
                    InstagramSavedTabSettings.showQuickSettingsDialog(act);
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
            ViewGroup.LayoutParams addLp = host instanceof FrameLayout
                    ? new FrameLayout.LayoutParams(btnW, btnH, Gravity.TOP | Gravity.START)
                    : new ViewGroup.LayoutParams(btnW, btnH);
            host.addView(container, insertIdx, addLp);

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

        private int computeTargetIconPx(@NonNull Activity activity, @NonNull List<View> tabs) {
            float density = activity.getResources().getDisplayMetrics().density;
            int minPx = Math.round(20f * density);
            int maxPx = Math.round(32f * density);
            int targetPx = Math.round(24f * density);

            int tabIconId = resolveId(activity, ID_TAB_ICON);
            if (tabIconId == 0) return targetPx;

            ImageView siblingIcon = null;
            for (View tab : tabs) {
                View found = tab.findViewById(tabIconId);
                if (found instanceof ImageView && found.isShown()) {
                    siblingIcon = (ImageView) found;
                    break;
                }
            }
            if (siblingIcon == null) return targetPx;

            int baseSize = Math.max(siblingIcon.getWidth(), siblingIcon.getHeight());
            float extraScale = Math.abs(siblingIcon.getScaleX());
            if (extraScale <= 0.1f) extraScale = 1f;

            if (siblingIcon.getScaleType() == ImageView.ScaleType.MATRIX
                    && siblingIcon.getDrawable() != null
                    && siblingIcon.getDrawable().getIntrinsicWidth() > 0) {
                Matrix m = siblingIcon.getImageMatrix();
                m.getValues(MATRIX_VALUES);
                float mx = Math.abs(MATRIX_VALUES[Matrix.MSCALE_X]);
                if (mx > 0.1f) {
                    int renderedW = Math.round(siblingIcon.getDrawable().getIntrinsicWidth() * mx);
                    if (renderedW >= minPx && renderedW <= maxPx) {
                        return renderedW;
                    }
                }
            } else if (baseSize >= minPx && baseSize <= maxPx) {
                return Math.max(minPx, Math.min(maxPx, Math.round(baseSize * extraScale)));
            }
            return targetPx;
        }

        @Nullable
        private Paint findSiblingLayerPaint(@NonNull Activity activity, @NonNull List<View> tabs) {
            int tabIconId = resolveId(activity, ID_TAB_ICON);
            if (tabIconId == 0) return null;
            for (View tab : tabs) {
                View found = tab.findViewById(tabIconId);
                if (found instanceof ImageView && found.isShown()
                        && found.getLayerType() == View.LAYER_TYPE_HARDWARE) {
                    Paint p = extractLayerPaint(found);
                    if (p != null && p.getColorFilter() != null) {
                        return p;
                    }
                }
            }
            return null;
        }

        private void syncOverlayIconStyle(
                int targetPx,
                int iconColor,
                @Nullable Paint siblingLayerPaint,
                boolean savedVisible
        ) {
            if (iconView == null || bookmarkDrawable == null) return;
            ViewGroup.LayoutParams lp = iconView.getLayoutParams();
            if (lp != null && (lp.width != targetPx || lp.height != targetPx)) {
                lp.width = targetPx;
                lp.height = targetPx;
                iconView.setLayoutParams(lp);
            }

            if (siblingLayerPaint != null && siblingLayerPaint.getColorFilter() != null) {
                iconView.setLayerType(View.LAYER_TYPE_HARDWARE, siblingLayerPaint);
            } else if (iconView.getLayerType() != View.LAYER_TYPE_NONE) {
                iconView.setLayerPaint(null);
                iconView.setLayerType(View.LAYER_TYPE_NONE, null);
            }

            bookmarkDrawable.setColor(iconColor);
            bookmarkDrawable.setSelectedState(savedVisible);
        }

        void restoreNativeShifts() {
            for (Map.Entry<View, Float> entry : new ArrayList<>(appliedShifts.entrySet())) {
                View tab = entry.getKey();
                Float ours = entry.getValue();
                if (tab != null && ours != null && Math.abs(tab.getTranslationX() - ours) < 0.5f) {
                    tab.setTranslationX(0f);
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
                    tabBar.removeOnAttachStateChangeListener(attachListener);
                    if (tabBar.getViewTreeObserver().isAlive()) {
                        tabBar.getViewTreeObserver().removeOnPreDrawListener(preDrawListener);
                    }
                } catch (Throwable ignored) {
                }
            }
            restoreNativeShifts();
            restoreProfileAvatar();
            removeOverlayButton();
        }
    }

    // Reels creator @handle + Follow top-of-screen controller extracted to InstagramReelsTopHandle.java.

    // -------------------------------------------------------------------------
    // Shared styling & reflection utilities
    // -------------------------------------------------------------------------

    @Nullable
    private static Paint extractLayerPaint(@NonNull View view) {
        try {
            if (!layerPaintFieldResolved) {
                layerPaintFieldResolved = true;
                Field f = View.class.getDeclaredField("mLayerPaint");
                f.setAccessible(true);
                cachedLayerPaintField = f;
            }
            Field f = cachedLayerPaintField;
            if (f != null) {
                Object val = f.get(view);
                if (val instanceof Paint) return (Paint) val;
            }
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

    private static boolean isColorDark(int color) {
        double lum = (0.299 * Color.red(color)
                + 0.587 * Color.green(color)
                + 0.114 * Color.blue(color)) / 255.0;
        return lum < 0.5;
    }

    private static int resolveIconColor(
            @NonNull Activity activity,
            @NonNull ViewGroup tabBar,
            @NonNull InstagramGlassGeometry.GlassGeometry glass
    ) {
        // 1. If HushGram GlassTabBar explicitly recolors icons for its tint, match it 100%.
        if (glass.isGlassBar && glass.iconColor != 0) {
            return glass.iconColor;
        }

        // 2. If HushGram GlassTabBar drew a glass tint, pick contrast directly from glassDrawn.
        if (glass.isGlassBar && glass.hasGlassDrawn) {
            int baseColor = isColorDark(glass.glassDrawn) ? 0xFFF5F5F5 : 0xFF0C1014;
            return applyHushgramAccentIfPresent(baseColor);
        }

        // 3. Otherwise inspect Reels selection, GlassTabBar base, opaque tabBar bg, or uiMode.
        boolean darkSurface = isDarkTabBarSurface(activity, tabBar, glass);
        int baseColor = darkSurface ? 0xFFF5F5F5 : 0xFF0C1014;
        return applyHushgramAccentIfPresent(baseColor);
    }

    private static boolean isDarkTabBarSurface(
            @NonNull Activity activity,
            @NonNull ViewGroup tabBar,
            @NonNull InstagramGlassGeometry.GlassGeometry glass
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
    // Opening Instagram's native Saved screen (in-tab first -> URL fallback)
    // -------------------------------------------------------------------------

    private static void openSavedScreen(@NonNull Activity activity) {
        // 1. If Saved is already visible on top of the active tab, smoothly scroll to top.
        if (isSavedCurrentlyVisible()) {
            scrollActivityContentToTop(activity);
            return;
        }

        // 2. Primary path: push Instagram's real Tabbed Saved fragment directly onto the current
        //    tab inside InstagramMainActivity so Instagram's REAL native tab_bar and HushGram's
        //    REAL GlassTabBar stay persistent with zero fake bar and zero bottom black bar.
        try {
            Object session = findUserSessionObject(activity);
            if (session != null) {
                View originTab = findSelectedNativeTab(activity);
                activeSavedOriginTabRef = originTab != null ? new WeakReference<>(originTab) : null;
                if (pushSavedOnTab(activity, session, null, null)) {
                    final WeakReference<Activity> actRef = new WeakReference<>(activity);
                    MAIN_HANDLER.postDelayed(() -> {
                        Activity a = actRef.get();
                        if (a != null && !a.isFinishing() && !a.isDestroyed()) {
                            ensureTabBarAttached(a);
                        }
                    }, 40L);
                    MAIN_HANDLER.postDelayed(() -> {
                        Activity a = actRef.get();
                        if (a != null && !a.isFinishing() && !a.isDestroyed()) {
                            ensureTabBarAttached(a);
                        }
                    }, 180L);
                    return;
                }
                activeSavedOriginTabRef = null;
            }
        } catch (Throwable ignored) {
            activeSavedOriginTabRef = null;
        }

        // 3. Fallback path (only if an unusual Instagram build lacks the in-tab navigation hooks).
        openSavedUrlHandlerFallback(activity);
    }

    @Nullable
    private static View findSelectedNativeTab(@NonNull Activity activity) {
        try {
            if (activity.getWindow() == null) return null;
            View decor = activity.getWindow().getDecorView();
            if (decor == null) return null;
            int tabBarId = resolveId(activity, ID_TAB_BAR);
            if (tabBarId == 0) return null;
            View bar = decor.findViewById(tabBarId);
            if (!(bar instanceof ViewGroup)) return null;
            ViewGroup vg = (ViewGroup) bar;
            for (int i = 0; i < vg.getChildCount(); i++) {
                View child = vg.getChildAt(i);
                if (child.getVisibility() == View.VISIBLE && child.isSelected()) {
                    return child;
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static void openSavedUrlHandlerFallback(@NonNull Activity activity) {
        try {
            String pkg = activity.getPackageName();
            String token = findSessionToken(activity);

            Bundle linkBundle = new Bundle();
            if (token != null && !token.isEmpty()) {
                linkBundle.putString(SESSION_TOKEN_KEY, token);
            }
            linkBundle.putBoolean(HUSHGRAM_FROM_BOOKMARK, true);

            PackageManager pm = activity.getPackageManager();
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

            String discovered = discoverSavedHandlerActivity(activity);
            if (discovered != null) {
                Intent intent = buildSavedIntent(pkg, discovered, linkBundle);
                if (pm.resolveActivity(intent, 0) != null) {
                    activity.startActivity(intent);
                    return;
                }
            }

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
    private static Object findUserSessionObject(@NonNull Activity activity) {
        for (Class<?> type = activity.getClass();
             type != null && type != Activity.class && type != Object.class;
             type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                try {
                    if (Modifier.isStatic(field.getModifiers())) continue;
                    if (!USER_SESSION_CLASS.equals(field.getType().getName())) continue;
                    field.setAccessible(true);
                    Object session = field.get(activity);
                    if (session != null) {
                        return session;
                    }
                } catch (Throwable ignored) {
                }
            }
        }
        return null;
    }

    @Nullable
    private static String findSessionToken(@NonNull Activity activity) {
        try {
            Object session = findUserSessionObject(activity);
            if (session != null) {
                Object token = session.getClass().getMethod("getToken").invoke(session);
                if (token instanceof String && !((String) token).isEmpty()) {
                    return (String) token;
                }
            }
        } catch (Throwable ignored) {
        }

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

    // HushGram Settings > Tab bar integration extracted to InstagramSavedTabSettings.java.

    // -------------------------------------------------------------------------
    // Resource ID lookup helper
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

    // Vector Bookmark & Profile Person drawables extracted to InstagramTabIcons.java.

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
            if (isSavedFallbackActivity(activity)) {
                syncFallbackSavedEdgeFix(activity);
            } else {
                ensureTabBarAttached(activity);
                scheduleTabBarPreDrawReorder(activity);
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
            ACTIVITY_STATES.remove(activity);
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
                InstagramSavedTabSettings.injectIntoHushgramFragmentIfNeeded(f);
            }
        }
    }
}
