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
import android.graphics.RectF;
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
    private static final String PREF_ENABLED = "morphe_ig_saved_tab_enabled";
    private static final String PREF_POSITION = "morphe_ig_saved_tab_position";
    private static final String PREF_SWAP_PROFILE_ICON = "morphe_ig_swap_profile_icon";
    private static final String PREF_REELS_HANDLE_TOP = "morphe_ig_reels_handle_top";

    private static final String SAVED_TAB_TAG = "morphe_ig_saved_tab_overlay_button";
    private static final String REELS_TOP_HANDLE_TAG = "morphe_ig_reels_top_handle_proxy";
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

    // Instagram Reels native resource ID names.
    private static final String ID_CLIPS_PAGER = "clips_viewer_view_pager";
    private static final String ID_CLIPS_ACTION_BAR = "clips_viewer_action_bar";
    private static final String ID_CLIPS_AUTHOR_ROW = "clips_author_info_component";
    private static final String ID_CLIPS_UFI_COLUMN = "clips_ufi_component";
    private static final String ID_CLIPS_MEDIA = "clips_media_component";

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
    private static final String HUSHGRAM_TOGGLE_CLASS =
            "app.hushgram.extension.instagram.settings.HushgramPreferenceFragment$Toggle";
    private static final String HUSHGRAM_ROW_CLASS =
            "app.hushgram.extension.instagram.settings.HushgramPreferenceFragment$Row";
    private static final String HUSHGRAM_ACCENT_THEME =
            "app.hushgram.extension.instagram.misc.AccentTheme";

    // Matches HushGram GlassTabBar.INNER_DP = 7 and SEARCH_GAP_DP = 8.
    private static final float GLASS_INNER_DP = 7f;
    private static final float GLASS_SEARCH_GAP_DP = 8f;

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

    private static final long LAYOUT_SYNC_THROTTLE_MS = 160L;

    private static final AtomicBoolean INSTALLED = new AtomicBoolean(false);
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    private static final Map<Activity, ActivityState> ACTIVITY_STATES =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<ViewGroup, TabBarAttachment> ATTACHED_BARS =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Activity, ReelsTopHandleAttachment> REELS_ATTACHMENTS =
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

    private static volatile Class<?> cachedPillDrawableClass;
    @Nullable
    private static volatile Field cachedPillOuterField;
    @Nullable
    private static volatile Field cachedPillGlassDrawnField;
    @Nullable
    private static volatile Field cachedPillRectField;
    @Nullable
    private static volatile Field cachedBarHolderField;
    @Nullable
    private static volatile Field cachedBarCircleField;
    @Nullable
    private static volatile Field cachedBarCompactField;
    @Nullable
    private static volatile Field cachedBarBaseField;
    @Nullable
    private static volatile Field cachedBarLiquidField;
    @Nullable
    private static volatile Field cachedBarSearchInPillField;
    @Nullable
    private static volatile Method cachedBarLiquidNowMethod;
    @Nullable
    private static volatile Method cachedBarIconColorNowMethod;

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
        return true;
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
        return true;
    }

    /**
     * Overridden at patch time by {@code InstagramSavedTabPatch} from the Morphe patch option.
     */
    public static boolean defaultReelsHandleOnTop() {
        return true;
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

        ensureReelsHandleAttached(activity);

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
                                                syncReelsHandleForActivity(a);
                                            }
                                        }, LAYOUT_SYNC_THROTTLE_MS);
                                    }
                                    return;
                                }
                                capturedState.lastSyncMs = now;
                                ensureTabBarAttached(act);
                                syncReelsHandleForActivity(act);
                            }
                        }
                );
            }
        }

        MAIN_HANDLER.post(() -> {
            ensureTabBarAttached(activity);
            syncReelsHandleForActivity(activity);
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
                        syncReelsHandleForActivity(activity);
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

    private static int getTopSafeInset(@NonNull View decor) {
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

    // -------------------------------------------------------------------------
    // HushGram GlassTabBar exact geometry & color inspection (cached reflection)
    // -------------------------------------------------------------------------

    private static final class GlassGeometry {
        boolean isGlassBar;
        boolean isLiquid;
        boolean searchInPill;
        boolean hasSplitSearch;
        float compact;
        int iconColor;
        boolean hasGlassDrawn;
        int glassDrawn;
        boolean hasBaseColor;
        int baseColor;
        final RectF pillRect = new RectF();
        final RectF holder = new RectF();
        final RectF circle = new RectF();
    }

    private static void readGlassGeometry(@NonNull ViewGroup tabBar, @NonNull GlassGeometry out) {
        out.isGlassBar = false;
        out.isLiquid = false;
        out.searchInPill = false;
        out.hasSplitSearch = false;
        out.compact = 0f;
        out.iconColor = 0;
        out.hasGlassDrawn = false;
        out.glassDrawn = 0;
        out.hasBaseColor = false;
        out.baseColor = 0;
        out.pillRect.setEmpty();
        out.holder.setEmpty();
        out.circle.setEmpty();

        try {
            Drawable bg = tabBar.getBackground();
            if (bg == null) return;
            Class<?> bgCls = bg.getClass();
            String bgName = bgCls.getName();
            if (!bgName.contains("GlassTabBar")) return;
            out.isGlassBar = true;

            if (cachedPillDrawableClass != bgCls) {
                resolveGlassReflection(bgCls);
            }

            Field glassDrawnField = cachedPillGlassDrawnField;
            if (glassDrawnField != null) {
                int gd = glassDrawnField.getInt(bg);
                if (gd != 0) {
                    out.hasGlassDrawn = true;
                    out.glassDrawn = gd;
                }
            }

            Field pillRectField = cachedPillRectField;
            if (pillRectField != null) {
                Object r = pillRectField.get(bg);
                if (r instanceof RectF) {
                    out.pillRect.set((RectF) r);
                }
            }

            Field outerField = cachedPillOuterField;
            if (outerField == null) return;
            Object barObj = outerField.get(bg);
            if (barObj == null) return;

            Method liquidMethod = cachedBarLiquidNowMethod;
            if (liquidMethod != null) {
                Object res = liquidMethod.invoke(barObj);
                out.isLiquid = Boolean.TRUE.equals(res);
            } else if (cachedBarLiquidField != null) {
                out.isLiquid = cachedBarLiquidField.getBoolean(barObj);
            }

            Field searchInPillField = cachedBarSearchInPillField;
            if (searchInPillField != null) {
                out.searchInPill = searchInPillField.getBoolean(barObj);
            }

            Method iconColorMethod = cachedBarIconColorNowMethod;
            if (iconColorMethod != null) {
                Object res = iconColorMethod.invoke(barObj);
                if (res instanceof Integer) {
                    out.iconColor = (Integer) res;
                }
            }

            Field baseField = cachedBarBaseField;
            if (baseField != null) {
                int b = baseField.getInt(barObj);
                if (b != 0) {
                    out.hasBaseColor = true;
                    out.baseColor = b;
                }
            }

            Field holderField = cachedBarHolderField;
            if (holderField != null) {
                Object h = holderField.get(barObj);
                if (h instanceof RectF) {
                    out.holder.set((RectF) h);
                }
            }

            Field circleField = cachedBarCircleField;
            if (circleField != null) {
                Object c = circleField.get(barObj);
                if (c instanceof RectF) {
                    out.circle.set((RectF) c);
                }
            }

            Field compactField = cachedBarCompactField;
            if (compactField != null) {
                out.compact = compactField.getFloat(barObj);
            }

            // Fallback: only on a very early frame where GlassTabBar hasn't run arrangeTabs() yet
            // (BOTH holder and circle are still empty) AND search_tab is visible, mirror
            // GlassTabBar.splitOffSearch() directly. If GlassTabBar already populated holder with
            // an empty circle (e.g. Search hidden or kept in pill), trust GlassTabBar verbatim.
            if (out.isLiquid && !out.searchInPill && out.holder.isEmpty() && out.circle.isEmpty()
                    && !out.pillRect.isEmpty()) {
                int searchId = resolveId(tabBar.getContext(), ID_SEARCH_TAB);
                boolean hasVisibleSearch = false;
                if (searchId != 0) {
                    for (int i = 0; i < tabBar.getChildCount(); i++) {
                        View c = tabBar.getChildAt(i);
                        if (c.getId() == searchId && c.getVisibility() == View.VISIBLE) {
                            hasVisibleSearch = true;
                            break;
                        }
                    }
                }
                if (hasVisibleSearch) {
                    float density = tabBar.getResources().getDisplayMetrics().density;
                    float size = out.pillRect.height();
                    float gap = GLASS_SEARCH_GAP_DP * density;
                    if (size > 0f && out.pillRect.width() - size - gap >= 2f * size) {
                        boolean rtl = tabBar.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
                        if (rtl) {
                            out.circle.set(out.pillRect.left, out.pillRect.top,
                                    out.pillRect.left + size, out.pillRect.bottom);
                            out.holder.set(out.circle.right + gap, out.pillRect.top,
                                    out.pillRect.right, out.pillRect.bottom);
                        } else {
                            out.circle.set(out.pillRect.right - size, out.pillRect.top,
                                    out.pillRect.right, out.pillRect.bottom);
                            out.holder.set(out.pillRect.left, out.pillRect.top,
                                    out.circle.left - gap, out.pillRect.bottom);
                        }
                    }
                }
            }

            out.hasSplitSearch = out.isLiquid && !out.circle.isEmpty() && !out.holder.isEmpty();
        } catch (Throwable ignored) {
        }
    }

    private static void resolveGlassReflection(@NonNull Class<?> pillCls) {
        cachedPillDrawableClass = pillCls;
        cachedPillOuterField = null;
        cachedPillGlassDrawnField = null;
        cachedPillRectField = null;
        cachedBarHolderField = null;
        cachedBarCircleField = null;
        cachedBarCompactField = null;
        cachedBarBaseField = null;
        cachedBarLiquidField = null;
        cachedBarSearchInPillField = null;
        cachedBarLiquidNowMethod = null;
        cachedBarIconColorNowMethod = null;

        try {
            Field outer = null;
            for (Field f : pillCls.getDeclaredFields()) {
                String fname = f.getName();
                if ("this$0".equals(fname)) {
                    f.setAccessible(true);
                    outer = f;
                } else if (outer == null && f.getType().getName().contains("GlassTabBar")) {
                    f.setAccessible(true);
                    outer = f;
                } else if ("glassDrawn".equals(fname) && f.getType() == int.class) {
                    f.setAccessible(true);
                    cachedPillGlassDrawnField = f;
                } else if ("rect".equals(fname) && f.getType() == RectF.class) {
                    f.setAccessible(true);
                    cachedPillRectField = f;
                }
            }
            if (outer == null) return;
            cachedPillOuterField = outer;

            Class<?> barCls = outer.getType();
            for (Field f : barCls.getDeclaredFields()) {
                String name = f.getName();
                if ("holder".equals(name) && f.getType() == RectF.class) {
                    f.setAccessible(true);
                    cachedBarHolderField = f;
                } else if ("circle".equals(name) && f.getType() == RectF.class) {
                    f.setAccessible(true);
                    cachedBarCircleField = f;
                } else if ("compact".equals(name) && f.getType() == float.class) {
                    f.setAccessible(true);
                    cachedBarCompactField = f;
                } else if ("base".equals(name) && f.getType() == int.class) {
                    f.setAccessible(true);
                    cachedBarBaseField = f;
                } else if ("liquid".equals(name) && f.getType() == boolean.class) {
                    f.setAccessible(true);
                    cachedBarLiquidField = f;
                } else if ("searchInPill".equals(name) && f.getType() == boolean.class) {
                    f.setAccessible(true);
                    cachedBarSearchInPillField = f;
                }
            }
            try {
                Method m = barCls.getDeclaredMethod("liquidNow");
                m.setAccessible(true);
                cachedBarLiquidNowMethod = m;
            } catch (Throwable ignored) {
            }
            try {
                Method m = barCls.getDeclaredMethod("iconColorNow");
                m.setAccessible(true);
                cachedBarIconColorNowMethod = m;
            } catch (Throwable ignored) {
            }
        } catch (Throwable ignored) {
        }
    }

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
        final GlassGeometry glass = new GlassGeometry();

        @Nullable
        View overlayButton;
        @Nullable
        ImageView iconView;
        @Nullable
        SavedBookmarkDrawable bookmarkDrawable;

        @Nullable
        WeakReference<View> swappedProfileTabRef;
        @Nullable
        ProfilePersonDrawable profileIconDrawable;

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
                readGlassGeometry(tabBar, glass);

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
                profileIconDrawable = new ProfilePersonDrawable(density);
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

            SavedBookmarkDrawable drawable = new SavedBookmarkDrawable(density);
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

    // -------------------------------------------------------------------------
    // Reels creator @handle + Follow/Subscribe button ALL THE WAY AT THE TOP
    // -------------------------------------------------------------------------

    private static void ensureReelsHandleAttached(@NonNull Activity activity) {
        ReelsTopHandleAttachment attachment;
        synchronized (REELS_ATTACHMENTS) {
            attachment = REELS_ATTACHMENTS.get(activity);
            if (attachment == null) {
                attachment = new ReelsTopHandleAttachment(activity);
                REELS_ATTACHMENTS.put(activity, attachment);
                attachment.register();
            }
        }
        attachment.syncFrame();
    }

    private static void syncReelsHandleForActivity(@NonNull Activity activity) {
        ReelsTopHandleAttachment attachment;
        synchronized (REELS_ATTACHMENTS) {
            attachment = REELS_ATTACHMENTS.get(activity);
        }
        if (attachment != null) {
            attachment.syncFrame();
        } else if (isReelsHandleOnTopEnabled(activity)) {
            ensureReelsHandleAttached(activity);
        }
    }

    private static final class ReelsTopHandleAttachment {
        final WeakReference<Activity> activityRef;
        final Map<ViewGroup, ReelsTopHeaderProxyView> pageProxies = new WeakHashMap<>();
        final Map<View, Boolean> hiddenOriginals = new WeakHashMap<>();
        final List<WeakReference<ViewGroup>> cachedPagers = new ArrayList<>();
        final int[] tmpLocA = new int[2];
        final int[] tmpLocB = new int[2];
        final int[] tmpLocC = new int[2];

        long lastPagerScanMs;

        final ViewTreeObserver.OnPreDrawListener preDrawListener = () -> {
            syncFrame();
            return true;
        };

        ReelsTopHandleAttachment(@NonNull Activity activity) {
            this.activityRef = new WeakReference<>(activity);
        }

        void register() {
            Activity act = activityRef.get();
            if (act == null || act.getWindow() == null) return;
            View decor = act.getWindow().getDecorView();
            if (decor == null) return;
            ViewTreeObserver vto = decor.getViewTreeObserver();
            if (vto.isAlive()) {
                vto.addOnPreDrawListener(preDrawListener);
            }
        }

        void syncFrame() {
            try {
                Activity act = activityRef.get();
                if (act == null || act.isFinishing() || act.isDestroyed()) {
                    cleanup();
                    return;
                }
                if (!isReelsHandleOnTopEnabled(act)) {
                    restoreAll();
                    return;
                }
                if (act.getWindow() == null) return;
                View decor = act.getWindow().getDecorView();
                if (decor == null || !decor.isShown()) return;

                pruneDetachedEntries();

                List<ViewGroup> pagers = collectVisibleReelsPagers(act, decor);
                if (pagers.isEmpty()) {
                    return;
                }

                int authorId = resolveId(act, ID_CLIPS_AUTHOR_ROW);
                if (authorId == 0) return;

                int ufiId = resolveId(act, ID_CLIPS_UFI_COLUMN);
                int mediaId = resolveId(act, ID_CLIPS_MEDIA);
                int actionBarId = resolveId(act, ID_CLIPS_ACTION_BAR);

                int safeTop = getTopSafeInset(decor);
                float density = act.getResources().getDisplayMetrics().density;

                for (ViewGroup pager : pagers) {
                    if (!pager.isShown() || pager.getWidth() <= 0 || pager.getHeight() <= 0) {
                        continue;
                    }
                    pager.getLocationInWindow(tmpLocA);
                    int pagerLeftInWin = tmpLocA[0];
                    int pagerTopInWin = tmpLocA[1];
                    View actionBar = resolveActionBarForPager(pager, decor, actionBarId);

                    // CRITICAL: clips_viewer_view_pager is a ViewPager2 whose single direct child
                    // is an internal RecyclerView holding the actual Reel pages! Unwrap it via pagesOf().
                    ViewGroup pages = pagesOf(pager);
                    int count = Math.min(pages.getChildCount(), 12);
                    for (int i = 0; i < count; i++) {
                        View child = pages.getChildAt(i);
                        if (!(child instanceof ViewGroup) || child.getVisibility() != View.VISIBLE
                                || child.getWidth() <= 0 || child.getHeight() <= 0) {
                            continue;
                        }
                        syncReelPage(
                                act,
                                (ViewGroup) child,
                                pagerLeftInWin,
                                pagerTopInWin,
                                authorId,
                                ufiId,
                                mediaId,
                                actionBar,
                                safeTop,
                                density
                        );
                    }
                }
            } catch (Throwable ignored) {
            }
        }

        private void pruneDetachedEntries() {
            if (!pageProxies.isEmpty()) {
                for (Map.Entry<ViewGroup, ReelsTopHeaderProxyView> e : new ArrayList<>(pageProxies.entrySet())) {
                    ViewGroup host = e.getKey();
                    ReelsTopHeaderProxyView proxy = e.getValue();
                    if (host == null || !host.isAttachedToWindow()) {
                        if (proxy != null && proxy.getParent() instanceof ViewGroup) {
                            ((ViewGroup) proxy.getParent()).removeView(proxy);
                        }
                        pageProxies.remove(host);
                    }
                }
            }
            if (!hiddenOriginals.isEmpty()) {
                for (View orig : new ArrayList<>(hiddenOriginals.keySet())) {
                    if (orig == null || !orig.isAttachedToWindow()) {
                        hiddenOriginals.remove(orig);
                    }
                }
            }
        }

        @NonNull
        private static ViewGroup pagesOf(@NonNull ViewGroup pager) {
            if (pager.getChildCount() == 1) {
                View only = pager.getChildAt(0);
                if (only instanceof ViewGroup) {
                    return (ViewGroup) only;
                }
            }
            return pager;
        }

        @NonNull
        private List<ViewGroup> collectVisibleReelsPagers(@NonNull Activity act, @NonNull View decor) {
            List<ViewGroup> active = new ArrayList<>(2);
            for (int i = cachedPagers.size() - 1; i >= 0; i--) {
                ViewGroup p = cachedPagers.get(i).get();
                if (p == null || !p.isAttachedToWindow()) {
                    cachedPagers.remove(i);
                } else if (p.isShown() && p.getWidth() > 0 && p.getHeight() > 0) {
                    active.add(p);
                }
            }

            long now = SystemClock.uptimeMillis();
            if (active.isEmpty() || now - lastPagerScanMs >= 350L) {
                if (active.isEmpty() && now - lastPagerScanMs < 180L) {
                    return active;
                }
                lastPagerScanMs = now;
                int pagerId = resolveId(act, ID_CLIPS_PAGER);
                if (pagerId == 0) return active;

                List<ViewGroup> found = new ArrayList<>(4);
                collectVisibleGroupsById(decor, pagerId, found, 4, 0);
                cachedPagers.clear();
                for (ViewGroup p : found) {
                    cachedPagers.add(new WeakReference<>(p));
                }
                return found;
            }
            return active;
        }

        private static void collectVisibleGroupsById(
                @NonNull View v,
                int targetId,
                @NonNull List<ViewGroup> out,
                int limit,
                int depth
        ) {
            if (depth > 30 || out.size() >= limit) return;
            if (v.getVisibility() != View.VISIBLE) return;
            Object tag = v.getTag();
            if (SAVED_TAB_TAG.equals(tag) || REELS_TOP_HANDLE_TAG.equals(tag)) return;

            if (v.getId() == targetId && v instanceof ViewGroup) {
                if (v.getWidth() > 0 && v.getHeight() > 0) {
                    out.add((ViewGroup) v);
                }
                return;
            }
            if (v instanceof ViewGroup) {
                ViewGroup vg = (ViewGroup) v;
                for (int i = 0; i < vg.getChildCount(); i++) {
                    collectVisibleGroupsById(vg.getChildAt(i), targetId, out, limit, depth + 1);
                    if (out.size() >= limit) return;
                }
            }
        }

        @Nullable
        private static View resolveActionBarForPager(
                @NonNull ViewGroup pager,
                @NonNull View decor,
                int actionBarId
        ) {
            if (actionBarId == 0) return null;
            ViewParent p = pager.getParent();
            int steps = 0;
            while (p instanceof ViewGroup && steps++ < 6) {
                View found = ((ViewGroup) p).findViewById(actionBarId);
                if (found != null && found.isShown()) {
                    return found;
                }
                p = p.getParent();
            }
            View fallback = decor.findViewById(actionBarId);
            return fallback != null && fallback.isShown() ? fallback : null;
        }

        @Nullable
        private static ViewGroup resolveProxyHost(@NonNull ViewGroup page, @NonNull View author) {
            if (page instanceof FrameLayout) {
                return page;
            }
            // Walk up from author toward page for the highest full-page FrameLayout (matching
            // HushGram's ReelButtonRow, which only adds top-left stand-ins to a FrameLayout).
            ViewGroup best = null;
            ViewParent p = author.getParent();
            int minW = Math.round(page.getWidth() * 0.7f);
            int minH = Math.round(page.getHeight() * 0.7f);
            int guard = 0;
            while (p instanceof ViewGroup && p != page && guard++ < 20) {
                ViewGroup vg = (ViewGroup) p;
                if (vg instanceof FrameLayout && vg.getWidth() >= minW && vg.getHeight() >= minH) {
                    best = vg;
                }
                p = vg.getParent();
            }
            if (best != null) return best;
            if (page instanceof RelativeLayout) {
                return page;
            }
            return null;
        }

        private static boolean placeIn(@NonNull View view, @NonNull ViewGroup container, @NonNull int[] out) {
            float x = 0f;
            float y = 0f;
            View cur = view;
            int guard = 0;
            while (cur != null && cur != container && guard++ < 32) {
                x += cur.getX();
                y += cur.getY();
                ViewParent p = cur.getParent();
                if (p instanceof View) {
                    x -= ((View) p).getScrollX();
                    y -= ((View) p).getScrollY();
                    cur = (View) p;
                } else {
                    return false;
                }
            }
            if (cur != container) return false;
            out[0] = Math.round(x);
            out[1] = Math.round(y);
            return true;
        }

        private static boolean hasDirtyDescendant(@NonNull View v, int depth) {
            if (depth > 6) return false;
            if (v.isDirty()) return true;
            if (v instanceof ViewGroup) {
                ViewGroup vg = (ViewGroup) v;
                for (int i = 0; i < vg.getChildCount(); i++) {
                    if (hasDirtyDescendant(vg.getChildAt(i), depth + 1)) {
                        return true;
                    }
                }
            }
            return false;
        }

        private void syncReelPage(
                @NonNull Activity act,
                @NonNull ViewGroup page,
                int pagerLeftInWin,
                int pagerTopInWin,
                int authorId,
                int ufiId,
                int mediaId,
                @Nullable View actionBar,
                int safeTop,
                float density
        ) {
            View author = page.findViewById(authorId);
            if (author == null || author.getWidth() <= 0 || author.getHeight() <= 0) return;
            if (author.getVisibility() == View.GONE) return;

            ViewGroup host = resolveProxyHost(page, author);
            if (host == null || host.getWidth() <= 0 || host.getHeight() <= 0) return;

            if (!placeIn(author, host, tmpLocB)) return;
            int authorRelTop = tmpLocB[1];
            // Only move bottom-anchored Reels author rows (ignore already-top elements).
            if (authorRelTop < host.getHeight() * 0.25f) {
                return;
            }

            // Collect author row + same-line Follow / Subscribe buttons next to it in host coordinates.
            List<View> headerViews = collectAuthorAndFollowViews(author, host, ufiId, mediaId, density);
            if (headerViews.isEmpty()) return;

            // Compute union bounding box in host-local coordinates (100% immune to pager scrolling!).
            int minX = Integer.MAX_VALUE;
            int minY = Integer.MAX_VALUE;
            int maxX = Integer.MIN_VALUE;
            int maxY = Integer.MIN_VALUE;
            int[] viewLefts = new int[headerViews.size()];
            int[] viewTops = new int[headerViews.size()];
            for (int i = 0; i < headerViews.size(); i++) {
                View v = headerViews.get(i);
                if (!placeIn(v, host, tmpLocC)) return;
                int vx = tmpLocC[0];
                int vy = tmpLocC[1];
                viewLefts[i] = vx;
                viewTops[i] = vy;
                if (vx < minX) minX = vx;
                if (vy < minY) minY = vy;
                if (vx + v.getWidth() > maxX) maxX = vx + v.getWidth();
                if (vy + v.getHeight() > maxY) maxY = vy + v.getHeight();
            }

            int totalW = maxX - minX;
            int totalH = maxY - minY;
            if (totalW <= 0 || totalH <= 0) return;

            // Respect Clear Mode & Burn-in Guard opacity along ancestors.
            float effectiveAlpha = computeEffectiveAlpha(author, host);

            // Hide all original bottom views cleanly via INVISIBLE (preserves Litho layout & blocks bottom taps).
            for (View v : headerViews) {
                hiddenOriginals.put(v, Boolean.TRUE);
                if (v.getVisibility() == View.VISIBLE) {
                    v.setVisibility(View.INVISIBLE);
                }
            }

            // Convert host-local positions into proxy-local offsets.
            int[] offsetXs = new int[headerViews.size()];
            int[] offsetYs = new int[headerViews.size()];
            boolean anyDirty = false;
            for (int i = 0; i < headerViews.size(); i++) {
                offsetXs[i] = viewLefts[i] - minX;
                offsetYs[i] = viewTops[i] - minY;
                if (!anyDirty && hasDirtyDescendant(headerViews.get(i), 0)) {
                    anyDirty = true;
                }
            }

            boolean needsInvalidate = anyDirty;
            ReelsTopHeaderProxyView proxy = pageProxies.get(host);
            if (proxy == null || proxy.getParent() != host) {
                if (proxy != null && proxy.getParent() instanceof ViewGroup) {
                    ((ViewGroup) proxy.getParent()).removeView(proxy);
                }
                proxy = new ReelsTopHeaderProxyView(act);
                proxy.setTag(REELS_TOP_HANDLE_TAG);
                // Match HushGram ReelButtonRow: explicit TOP|START FrameLayout.LayoutParams,
                // zero forced elevation/translationZ, and NEVER bringToFront() in onPreDraw()
                // so we never trigger page/parent requestLayout() loops against GlassTabBar!
                ViewGroup.LayoutParams addLp = host instanceof FrameLayout
                        ? new FrameLayout.LayoutParams(totalW, totalH, Gravity.TOP | Gravity.START)
                        : new ViewGroup.LayoutParams(totalW, totalH);
                host.addView(proxy, addLp);
                pageProxies.put(host, proxy);
                needsInvalidate = true;
            }

            boolean targetsChanged = proxy.bindTargets(headerViews, offsetXs, offsetYs, page.getTop());
            if (targetsChanged) {
                needsInvalidate = true;
                // Catch async avatar image loads and Follow state binds on freshly bound/recycled Reel pages.
                final WeakReference<ReelsTopHeaderProxyView> proxyRef = new WeakReference<>(proxy);
                long[] catchUpDelays = new long[]{150L, 450L, 1000L};
                for (long delay : catchUpDelays) {
                    proxy.postDelayed(() -> {
                        ReelsTopHeaderProxyView p = proxyRef.get();
                        if (p != null && p.isAttachedToWindow()) p.invalidate();
                    }, delay);
                }
            }

            ViewGroup.LayoutParams lp = proxy.getLayoutParams();
            if (lp != null && (Math.abs(lp.width - totalW) > 2 || Math.abs(lp.height - totalH) > 2)) {
                lp.width = totalW;
                lp.height = totalH;
                proxy.setLayoutParams(lp);
                needsInvalidate = true;
            }

            int hostOffsetInPageX = 0;
            int hostOffsetInPageY = 0;
            if (host != page && placeIn(host, page, tmpLocC)) {
                hostOffsetInPageX = tmpLocC[0];
                hostOffsetInPageY = tmpLocC[1];
            }

            // Place ALL THE WAY AT THE TOP OF THE PAGE using the stationary pager's resting top
            // coordinate (never the mid-swipe scrolling page Y, so handles glide smoothly with each Reel!).
            float minSide = Math.round(12f * density);
            float leftX = Math.max(minSide, minX);
            float topInWindow = safeTop + Math.round(6f * density);

            // Only adjust around actual visible non-scrim leaf controls in clips_viewer_action_bar
            // within the top 58dp (e.g. a left back arrow -> nudge X right; a top-left "Reels"
            // title overlapping us -> place tightly below it, strictly capped at <= safeTop + 44dp).
            if (actionBar != null && actionBar.getVisibility() == View.VISIBLE && actionBar.getAlpha() > 0.05f) {
                float[] adjusted = adjustTopForActionBarLeaves(
                        actionBar,
                        host,
                        pagerLeftInWin + hostOffsetInPageX,
                        safeTop,
                        leftX,
                        topInWindow,
                        totalW,
                        totalH,
                        density
                );
                leftX = adjusted[0];
                topInWindow = adjusted[1];
            }

            float maxLeft = Math.max(minSide, host.getWidth() - totalW - minSide);
            leftX = Math.max(minSide, Math.min(maxLeft, leftX));
            float topY = Math.max(
                    Math.round(4f * density),
                    topInWindow - pagerTopInWin - hostOffsetInPageY
            );

            float moveX = leftX - proxy.getLeft();
            float moveY = topY - proxy.getTop();
            if (Math.abs(proxy.getTranslationX() - moveX) > 0.5f) proxy.setTranslationX(moveX);
            if (Math.abs(proxy.getTranslationY() - moveY) > 0.5f) proxy.setTranslationY(moveY);
            if (proxy.getAlpha() != effectiveAlpha) proxy.setAlpha(effectiveAlpha);
            boolean visible = effectiveAlpha > 0.02f;
            int wantedVis = visible ? View.VISIBLE : View.INVISIBLE;
            if (proxy.getVisibility() != wantedVis) {
                proxy.setVisibility(wantedVis);
                needsInvalidate = true;
            }
            proxy.setClickable(effectiveAlpha > 0.25f);
            if (needsInvalidate) {
                proxy.invalidate();
            }
        }

        private List<View> collectAuthorAndFollowViews(
                @NonNull View author,
                @NonNull ViewGroup host,
                int ufiId,
                int mediaId,
                float density
        ) {
            List<View> result = new ArrayList<>(4);
            result.add(author);

            if (!placeIn(author, host, tmpLocC)) return result;
            int authorLeft = tmpLocC[0];
            int authorTop = tmpLocC[1];
            int authorRight = authorLeft + author.getWidth();
            int authorBottom = authorTop + author.getHeight();
            int maxRowH = Math.min(
                    Math.max(author.getHeight() + Math.round(20f * density), Math.round(64f * density)),
                    Math.max(Math.round(48f * density), Math.round(author.getHeight() * 1.6f))
            );
            int maxGapX = Math.round(96f * density);
            int maxSibW = Math.round(host.getWidth() * 0.65f);
            boolean rtl = host.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
            int infoId = resolveId(host.getContext(), "clips_media_info_component");
            int scrubberId = resolveId(host.getContext(), "scrubber");

            // Walk up to 2 ancestor levels (author.getParent() and its parent if tightly wrapping)
            // to pick up Follow / Subscribe buttons sitting right beside clips_author_info_component.
            View anchor = author;
            for (int level = 0; level < 2; level++) {
                ViewParent vp = anchor.getParent();
                if (!(vp instanceof ViewGroup) || vp == host) break;
                ViewGroup container = (ViewGroup) vp;
                if (ufiId != 0 && container.getId() == ufiId) break;
                if (mediaId != 0 && container.getId() == mediaId) break;
                if (infoId != 0 && container.getId() == infoId) break;

                boolean foundSiblingOnRow = false;
                for (int i = 0; i < container.getChildCount(); i++) {
                    View sib = container.getChildAt(i);
                    if (sib == anchor || sib == author) continue;
                    if (REELS_TOP_HANDLE_TAG.equals(sib.getTag())) continue;
                    if (ufiId != 0 && (sib.getId() == ufiId || sib.findViewById(ufiId) != null)) continue;
                    if (mediaId != 0 && (sib.getId() == mediaId || sib.findViewById(mediaId) != null)) continue;
                    if (infoId != 0 && (sib.getId() == infoId || sib.findViewById(infoId) != null)) continue;
                    if (scrubberId != 0 && (sib.getId() == scrubberId || sib.findViewById(scrubberId) != null)) continue;
                    // Never grab HushGram's ReelButtonRow stand-in buttons or video layouts.
                    String sibCls = sib.getClass().getName();
                    if (sibCls.contains("ReelButtonRow") || sibCls.contains("SimpleVideoLayout")) continue;

                    // Accept visible siblings OR siblings we already hid on an earlier frame!
                    if (sib.getVisibility() != View.VISIBLE && !hiddenOriginals.containsKey(sib)) {
                        continue;
                    }
                    int sw = sib.getWidth();
                    int sh = sib.getHeight();
                    if (sw <= 0 || sh <= 0 || sh > maxRowH || sw > maxSibW) continue;

                    if (!placeIn(sib, host, tmpLocC)) continue;
                    int sx = tmpLocC[0];
                    int sy = tmpLocC[1];
                    int sRight = sx + sw;
                    int sBottom = sy + sh;

                    // Must vertically overlap the author row and sit beside author
                    // (within a reasonable horizontal gap so we never grab right-edge UFI icons).
                    boolean verticalOverlap = sy < authorBottom && sBottom > authorTop;
                    boolean besideAuthor = rtl
                            ? (sRight <= authorLeft + Math.round(6f * density)
                                && sRight >= authorLeft - maxGapX)
                            : (sx >= authorRight - Math.round(6f * density)
                                && sx <= authorRight + maxGapX);
                    if (verticalOverlap && besideAuthor && !containsViewOrAncestor(result, sib)) {
                        result.add(sib);
                        if (rtl) {
                            authorLeft = Math.min(authorLeft, sx);
                        } else {
                            authorRight = Math.max(authorRight, sRight);
                        }
                        foundSiblingOnRow = true;
                    }
                }
                if (foundSiblingOnRow) {
                    break;
                }
                // Only ascend to level 2 if container itself is compact vertically (a tight row wrapper).
                if (container.getHeight() > maxRowH) {
                    break;
                }
                anchor = container;
            }
            return result;
        }

        private boolean containsViewOrAncestor(@NonNull List<View> list, @NonNull View candidate) {
            for (View existing : list) {
                if (existing == candidate) return true;
                ViewParent p = candidate.getParent();
                while (p instanceof View) {
                    if (p == existing) return true;
                    p = p.getParent();
                }
            }
            return false;
        }

        private float[] adjustTopForActionBarLeaves(
                @NonNull View actionBar,
                @NonNull ViewGroup host,
                int hostLeftInWin,
                int safeTop,
                float initialLeftX,
                float initialTopInWin,
                int headerW,
                int headerH,
                float density
        ) {
            float leftX = initialLeftX;
            float topInWin = initialTopInWin;
            float maxTopInWin = safeTop + Math.round(44f * density);
            float topBandLimit = safeTop + Math.round(58f * density);
            float maxLeafW = host.getWidth() * 0.65f;
            float maxLeafH = Math.round(56f * density);
            float backArrowMaxRight = Math.round(62f * density);

            List<View> leaves = new ArrayList<>();
            collectVisibleActionBarLeaves(actionBar, leaves, maxLeafW, maxLeafH, 0);

            int[] loc = new int[2];
            for (View leaf : leaves) {
                leaf.getLocationInWindow(loc);
                int lx = loc[0] - hostLeftInWin;
                int ly = loc[1];
                int lRight = lx + leaf.getWidth();
                int lBottom = ly + leaf.getHeight();
                if (ly > topBandLimit || lBottom <= safeTop) continue;

                // Small left-edge button (e.g. Back arrow): stay ALL THE WAY AT THE TOP and sit right beside it!
                if (lRight <= backArrowMaxRight && leaf.getWidth() <= Math.round(56f * density)) {
                    leftX = Math.max(leftX, lRight + Math.round(6f * density));
                }
            }

            // Re-check if any visible top-left title text ("Reels" / "Friends") still overlaps our box.
            for (View leaf : leaves) {
                leaf.getLocationInWindow(loc);
                int lx = loc[0] - hostLeftInWin;
                int ly = loc[1];
                int lRight = lx + leaf.getWidth();
                int lBottom = ly + leaf.getHeight();
                if (ly > topBandLimit || lBottom <= safeTop) continue;
                if (lRight <= backArrowMaxRight && leaf.getWidth() <= Math.round(56f * density)) continue;

                boolean horizOverlap = lx < leftX + headerW && lRight > leftX;
                boolean vertOverlap = ly < topInWin + headerH && lBottom > topInWin;
                if (horizOverlap && vertOverlap) {
                    float candidateTop = lBottom + Math.round(4f * density);
                    topInWin = Math.min(maxTopInWin, Math.max(topInWin, candidateTop));
                }
            }

            return new float[]{leftX, topInWin};
        }

        private void collectVisibleActionBarLeaves(
                @NonNull View v,
                @NonNull List<View> out,
                float maxLeafW,
                float maxLeafH,
                int depth
        ) {
            if (depth > 7 || v.getVisibility() != View.VISIBLE || v.getAlpha() < 0.1f) return;
            if (v instanceof ViewGroup) {
                ViewGroup vg = (ViewGroup) v;
                int count = vg.getChildCount();
                if (count > 0) {
                    for (int i = 0; i < count; i++) {
                        collectVisibleActionBarLeaves(vg.getChildAt(i), out, maxLeafW, maxLeafH, depth + 1);
                    }
                    return;
                }
            }
            int w = v.getWidth();
            int h = v.getHeight();
            if (w > 0 && h > 0 && w <= maxLeafW && h <= maxLeafH) {
                out.add(v);
            }
        }

        private float computeEffectiveAlpha(@NonNull View view, @NonNull View stopAt) {
            float alpha = 1f;
            View cur = view;
            int guard = 0;
            while (cur != null && cur != stopAt && guard++ < 20) {
                if (cur != view && cur.getVisibility() != View.VISIBLE) {
                    return 0f;
                }
                alpha *= cur.getAlpha();
                ViewParent p = cur.getParent();
                cur = p instanceof View ? (View) p : null;
            }
            return Math.max(0f, Math.min(1f, alpha));
        }

        void restoreAll() {
            for (View orig : new ArrayList<>(hiddenOriginals.keySet())) {
                if (orig != null && orig.getVisibility() == View.INVISIBLE) {
                    orig.setVisibility(View.VISIBLE);
                }
            }
            hiddenOriginals.clear();
            for (ReelsTopHeaderProxyView proxy : new ArrayList<>(pageProxies.values())) {
                if (proxy != null && proxy.getParent() instanceof ViewGroup) {
                    ((ViewGroup) proxy.getParent()).removeView(proxy);
                }
            }
            pageProxies.clear();
            cachedPagers.clear();
        }

        void cleanup() {
            Activity act = activityRef.get();
            if (act != null && act.getWindow() != null) {
                View decor = act.getWindow().getDecorView();
                if (decor != null) {
                    try {
                        if (decor.getViewTreeObserver().isAlive()) {
                            decor.getViewTreeObserver().removeOnPreDrawListener(preDrawListener);
                        }
                    } catch (Throwable ignored) {
                    }
                }
            }
            restoreAll();
        }
    }

    /**
     * Multi-view stand-in proxy that renders Instagram's native {@code clips_author_info_component}
     * TOGETHER with its same-row Follow / Subscribe button all the way at the top of each Reel,
     * and forwards every touch (avatar tap, @handle tap, Follow button tap) directly to the exact
     * native view hit without toggling visibility or blocking vertical Reel swipes.
     */
    private static final class ReelsTopHeaderProxyView extends View {
        private final List<WeakReference<View>> targetRefs = new ArrayList<>();
        private int[] offsetXs = new int[0];
        private int[] offsetYs = new int[0];
        private int activeTouchTargetIndex = -1;
        private int lastPageTop = Integer.MIN_VALUE;
        @Nullable
        private CharSequence lastContentDesc;

        ReelsTopHeaderProxyView(@NonNull Context context) {
            super(context);
        }

        boolean bindTargets(
                @NonNull List<View> views,
                @NonNull int[] newOffsetXs,
                @NonNull int[] newOffsetYs,
                int pageTop
        ) {
            CharSequence newDesc = views.isEmpty() ? null : views.get(0).getContentDescription();
            boolean descChanged = (newDesc == null ? lastContentDesc != null : !newDesc.equals(lastContentDesc));
            boolean pageMoved = pageTop != lastPageTop;
            boolean changed = descChanged || pageMoved
                    || views.size() != targetRefs.size()
                    || offsetXs.length != newOffsetXs.length
                    || offsetYs.length != newOffsetYs.length;
            if (!changed) {
                for (int i = 0; i < views.size(); i++) {
                    if (targetRefs.get(i).get() != views.get(i)
                            || offsetXs[i] != newOffsetXs[i]
                            || offsetYs[i] != newOffsetYs[i]) {
                        changed = true;
                        break;
                    }
                }
            }
            if (!changed) return false;

            targetRefs.clear();
            for (View v : views) {
                targetRefs.add(new WeakReference<>(v));
            }
            offsetXs = newOffsetXs;
            offsetYs = newOffsetYs;
            activeTouchTargetIndex = -1;
            lastPageTop = pageTop;
            lastContentDesc = newDesc;
            setContentDescription(newDesc);
            return true;
        }

        @Override
        protected void onDraw(@NonNull Canvas canvas) {
            int n = Math.min(targetRefs.size(), Math.min(offsetXs.length, offsetYs.length));
            for (int i = 0; i < n; i++) {
                View target = targetRefs.get(i).get();
                if (target == null || target.getWidth() <= 0 || target.getHeight() <= 0) continue;
                int save = canvas.save();
                try {
                    canvas.translate(offsetXs[i], offsetYs[i]);
                    target.draw(canvas);
                } catch (Throwable ignored) {
                } finally {
                    canvas.restoreToCount(save);
                }
            }
        }

        private int hitTestTargetIndex(float x, float y) {
            int n = Math.min(targetRefs.size(), Math.min(offsetXs.length, offsetYs.length));
            // Check in reverse so later/overlapping controls (e.g. Follow pill) win ties.
            for (int i = n - 1; i >= 0; i--) {
                View target = targetRefs.get(i).get();
                if (target == null || !target.isAttachedToWindow()) continue;
                float l = offsetXs[i];
                float t = offsetYs[i];
                if (x >= l && x <= l + target.getWidth() && y >= t && y <= t + target.getHeight()) {
                    return i;
                }
            }
            return -1;
        }

        private static void releaseAncestorInterceptBlock(@NonNull View from, @Nullable ViewParent stop) {
            ViewParent p = from.getParent();
            int guard = 0;
            while (p != null && p != stop && guard++ < 20) {
                p.requestDisallowInterceptTouchEvent(false);
                p = p.getParent();
            }
        }

        @Override
        public boolean performClick() {
            super.performClick();
            if (!targetRefs.isEmpty()) {
                View primary = targetRefs.get(0).get();
                if (primary != null && primary.isAttachedToWindow()) {
                    return primary.performClick();
                }
            }
            return false;
        }

        @Override
        public boolean dispatchTouchEvent(MotionEvent event) {
            if (getAlpha() <= 0.25f || getVisibility() != VISIBLE) return false;
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                activeTouchTargetIndex = hitTestTargetIndex(event.getX(), event.getY());
            }
            int idx = activeTouchTargetIndex;
            if (idx < 0 || idx >= targetRefs.size() || idx >= offsetXs.length || idx >= offsetYs.length) {
                return false;
            }
            View target = targetRefs.get(idx).get();
            if (target == null || !target.isAttachedToWindow()) {
                activeTouchTargetIndex = -1;
                return false;
            }

            if (action == MotionEvent.ACTION_DOWN) {
                releaseAncestorInterceptBlock(target, getParent());
            }

            MotionEvent copy = MotionEvent.obtain(event);
            copy.offsetLocation(-offsetXs[idx], -offsetYs[idx]);
            try {
                boolean handled = target.dispatchTouchEvent(copy);
                invalidate();
                if (action == MotionEvent.ACTION_UP) {
                    postDelayed(this::invalidate, 120L);
                    postDelayed(this::invalidate, 350L);
                }
                return handled;
            } catch (Throwable ignored) {
                return false;
            } finally {
                copy.recycle();
                if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    activeTouchTargetIndex = -1;
                }
            }
        }
    }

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
            @NonNull GlassGeometry glass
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
            @NonNull GlassGeometry glass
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
        List<Preference> added = new ArrayList<>(4);

        SwitchPreference enabledToggle = createStyledToggle(context);
        enabledToggle.setKey(PREF_ENABLED);
        enabledToggle.setTitle("Show Saved tab on tab bar");
        enabledToggle.setSummary(
                "Adds a Saved bookmark button to the bottom tab bar and opens Saved natively inside the tab bar."
        );
        enabledToggle.setPersistent(false);
        enabledToggle.setChecked(isEnabled(context));

        Preference positionRow = createStyledRow(context);
        positionRow.setKey(PREF_POSITION);
        positionRow.setTitle("Saved tab position");
        positionRow.setSummary(positionLabel(getPosition(context)));
        positionRow.setPersistent(false);
        positionRow.setEnabled(isEnabled(context));

        SwitchPreference profileIconToggle = createStyledToggle(context);
        profileIconToggle.setKey(PREF_SWAP_PROFILE_ICON);
        profileIconToggle.setTitle("Replace profile photo with icon");
        profileIconToggle.setSummary(
                "Swaps your profile picture on the tab bar with a clean vector profile icon."
        );
        profileIconToggle.setPersistent(false);
        profileIconToggle.setChecked(isSwapProfileIconEnabled(context));

        SwitchPreference reelsHandleTopToggle = createStyledToggle(context);
        reelsHandleTopToggle.setKey(PREF_REELS_HANDLE_TOP);
        reelsHandleTopToggle.setTitle("Move Reels handle to top");
        reelsHandleTopToggle.setSummary(
                "Moves the creator @handle and Follow button from the bottom of Reels to the top of the screen."
        );
        reelsHandleTopToggle.setPersistent(false);
        reelsHandleTopToggle.setChecked(isReelsHandleOnTopEnabled(context));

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

        profileIconToggle.setOnPreferenceChangeListener((pref, newValue) -> {
            setSwapProfileIconEnabled(context, Boolean.TRUE.equals(newValue));
            return true;
        });

        reelsHandleTopToggle.setOnPreferenceChangeListener((pref, newValue) -> {
            setReelsHandleOnTopEnabled(context, Boolean.TRUE.equals(newValue));
            return true;
        });

        category.addPreference(enabledToggle);
        category.addPreference(positionRow);
        category.addPreference(profileIconToggle);
        category.addPreference(reelsHandleTopToggle);
        added.add(enabledToggle);
        added.add(positionRow);
        added.add(profileIconToggle);
        added.add(reelsHandleTopToggle);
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
                        aliases.put(p, "saved bookmark profile icon reels handle follow top tab bar " + p.getTitle());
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
            boolean swapProfile = isSwapProfileIconEnabled(activity);
            boolean reelsTop = isReelsHandleOnTopEnabled(activity);
            String[] actions = new String[]{
                    "Saved position (" + currentPos + ")",
                    "Profile icon instead of photo: " + (swapProfile ? "ON" : "OFF"),
                    "Reels handle on top: " + (reelsTop ? "ON" : "OFF"),
                    "Hide Saved tab from tab bar",
            };
            new AlertDialog.Builder(activity)
                    .setTitle("Tab bar & Reels options")
                    .setItems(actions, (dialog, which) -> {
                        if (which == 0) {
                            showPositionPickerDialog(activity, chosen -> setPosition(activity, chosen));
                        } else if (which == 1) {
                            setSwapProfileIconEnabled(activity, !swapProfile);
                        } else if (which == 2) {
                            setReelsHandleOnTopEnabled(activity, !reelsTop);
                        } else if (which == 3) {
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
        private boolean selectedState;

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

        void setSelectedState(boolean selected) {
            if (this.selectedState != selected) {
                this.selectedState = selected;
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

            paint.setStyle(selectedState ? Paint.Style.FILL_AND_STROKE : Paint.Style.STROKE);
            paint.setStrokeWidth(2.1f * scale);

            float left = ox + 4.4f * scale;
            float right = ox + 19.6f * scale;
            float top = oy + 3.0f * scale;
            float bottom = oy + 20.8f * scale;
            float corner = 1.8f * scale;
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
    // Vector Profile Person Drawable (matches our YouTube profile icon geometry)
    // -------------------------------------------------------------------------

    private static final class ProfilePersonDrawable extends Drawable {

        private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path torsoPath = new Path();
        private final int intrinsicPx;
        private boolean selectedState;
        private int color = 0xFFF5F5F5;
        @Nullable
        private ColorFilter currentColorFilter;

        ProfilePersonDrawable(float density) {
            this.intrinsicPx = Math.max(1, Math.round(24f * density));
            strokePaint.setStyle(Paint.Style.STROKE);
            strokePaint.setStrokeCap(Paint.Cap.ROUND);
            strokePaint.setStrokeJoin(Paint.Join.ROUND);
            fillPaint.setStyle(Paint.Style.FILL);
            strokePaint.setColor(color);
            fillPaint.setColor(color);
        }

        boolean setColorAndCheck(int newColor) {
            if (this.color != newColor) {
                this.color = newColor;
                strokePaint.setColor(newColor);
                fillPaint.setColor(newColor);
                invalidateSelf();
                return true;
            }
            return false;
        }

        boolean setSelectedStateAndCheck(boolean selected) {
            if (this.selectedState != selected) {
                this.selectedState = selected;
                invalidateSelf();
                return true;
            }
            return false;
        }

        boolean setColorFilterAndCheck(@Nullable ColorFilter colorFilter) {
            if (this.currentColorFilter != colorFilter) {
                setColorFilter(colorFilter);
                return true;
            }
            return false;
        }

        @Override
        public int getIntrinsicWidth() {
            return intrinsicPx;
        }

        @Override
        public int getIntrinsicHeight() {
            return intrinsicPx;
        }

        private static void buildTorsoBowlPath(
                Path path,
                float left,
                float top,
                float right,
                float bottom,
                float scale
        ) {
            float w = right - left;
            float h = bottom - top;
            float cx = (left + right) * 0.5f;
            float shoulderR = Math.min(w * 0.215f, h * 0.39f);
            float sideMidY = top + shoulderR;

            path.reset();
            path.moveTo((left + shoulderR) * scale, top * scale);
            path.lineTo((right - shoulderR) * scale, top * scale);
            path.cubicTo(
                    (right - shoulderR * 0.38f) * scale, top * scale,
                    right * scale, (top + shoulderR * 0.40f) * scale,
                    right * scale, sideMidY * scale
            );
            path.cubicTo(
                    right * scale, (sideMidY + (bottom - sideMidY) * 0.62f) * scale,
                    (cx + (right - cx) * 0.56f) * scale, bottom * scale,
                    cx * scale, bottom * scale
            );
            path.cubicTo(
                    (cx - (cx - left) * 0.56f) * scale, bottom * scale,
                    left * scale, (sideMidY + (bottom - sideMidY) * 0.62f) * scale,
                    left * scale, sideMidY * scale
            );
            path.cubicTo(
                    left * scale, (top + shoulderR * 0.40f) * scale,
                    (left + shoulderR * 0.38f) * scale, top * scale,
                    (left + shoulderR) * scale, top * scale
            );
            path.close();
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

            canvas.save();
            canvas.translate(ox, oy);

            // Identical outer silhouette to our YouTube profile icon (24x24 grid):
            final float cx = 12.0f;
            final float headCy = 6.90f;
            final float headR = 4.10f;
            final float tLeft = 3.50f;
            final float tTop = 12.85f;
            final float tRight = 20.50f;
            final float tBottom = 21.20f;

            if (selectedState) {
                canvas.drawCircle(cx * scale, headCy * scale, headR * scale, fillPaint);
                buildTorsoBowlPath(torsoPath, tLeft, tTop, tRight, tBottom, scale);
                canvas.drawPath(torsoPath, fillPaint);
            } else {
                // Calibrated to Instagram's ~2.0dp nav-bar stroke weight while keeping exact outer bounds.
                final float strokeDp = 2.0f;
                final float half = strokeDp * 0.5f;
                strokePaint.setStrokeWidth(strokeDp * scale);

                canvas.drawCircle(cx * scale, headCy * scale, (headR - half) * scale, strokePaint);
                buildTorsoBowlPath(
                        torsoPath,
                        tLeft + half,
                        tTop + half,
                        tRight - half,
                        tBottom - half,
                        scale
                );
                canvas.drawPath(torsoPath, strokePaint);
            }

            canvas.restore();
        }

        @Override
        public void setAlpha(int alpha) {
            strokePaint.setAlpha(alpha);
            fillPaint.setAlpha(alpha);
            invalidateSelf();
        }

        @Override
        public void setColorFilter(@Nullable ColorFilter colorFilter) {
            this.currentColorFilter = colorFilter;
            strokePaint.setColorFilter(colorFilter);
            fillPaint.setColorFilter(colorFilter);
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
            if (isSavedFallbackActivity(activity)) {
                syncFallbackSavedEdgeFix(activity);
            } else {
                ensureTabBarAttached(activity);
                scheduleTabBarPreDrawReorder(activity);
                syncReelsHandleForActivity(activity);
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
            ReelsTopHandleAttachment reels = REELS_ATTACHMENTS.remove(activity);
            if (reels != null) {
                reels.cleanup();
            }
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
