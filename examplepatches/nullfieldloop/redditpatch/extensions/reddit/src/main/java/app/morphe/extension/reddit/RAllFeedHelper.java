/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.extension.reddit;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

/**
 * Helper for surfacing and routing to true r/all in Reddit's Home feed pager tab bar.
 *
 * <p>Navigation model:
 * <ul>
 *   <li>Selecting the r/all tab opens {@link RAllActivity}; the tab you came from is remembered.</li>
 *   <li>Opening a post from r/all marks a pending return. When Reddit's Home pager re-attaches after the post
 *       is closed, r/all is reopened (if "Return to r/all after posts" is enabled, the default).</li>
 *   <li>Leaving r/all explicitly switches the Home pager back to the remembered tab, so Popular is never left
 *       showing under an "r/all" label.</li>
 * </ul>
 */
public final class RAllFeedHelper {
    public static final String R_ALL_LABEL = "r/all";
    private static final String POPULAR_TAB_CLASS =
        "com.reddit.feedslegacy.switcher.homepager.model.HomePagerScreenTab$PopularTab";
    private static final String POPULAR_TAB_ID = "popular";
    private static final String DEFAULT_TAB_ID = "home";

    static final String PREFS_NAME = "redditpatch_rall_nav";
    static final String KEY_RETURN_TO_RALL = "return_to_rall_after_posts";
    static final String KEY_SEPARATE_TAB = "separate_rall_tab";
    static final String KEY_OPEN_POSTS_INSIDE = "open_posts_inside_rall";
    static final String KEY_INLINE_MEDIA = "rall_inline_media";
    static final String KEY_GIF_AUTOPLAY = "rall_gif_autoplay";
    static final String KEY_HIDE_FORWARD_ON_SCROLL = "rall_hide_forward_on_scroll";
    static final String KEY_FORWARD_BAR = "rall_forward_bar";
    static final String KEY_PROFILES_INSIDE = "rall_profiles_inside";
    static final String KEY_FORWARD_HIDE_SCROLL_DP = "rall_forward_hide_scroll_dp";
    /** Choices for how far you scroll before the forward buttons go away (dp ≈ ½, 1 and 2 screens). */
    public static final int[] FORWARD_HIDE_SCROLL_CHOICES_DP = {400, 800, 1600};
    public static final String[] FORWARD_HIDE_SCROLL_LABELS = {"Short (about half a screen)",
        "Medium (about a screen)", "Long (about two screens)"};
    /** Tab id used for the separate r/all tab inserted next to Popular. */
    static final String RALL_TAB_ID = "rall";
    private static final long RETURN_WINDOW_MS = 60L * 60L * 1000L;

    /** HomePagerScreen.Z5(String): selects a Home pager tab by id (Reddit 2026.49.0). */
    private static final String SELECT_TAB_METHOD = "Z5";
    /** HomePagerScreenPresenter field holding its view (the HomePagerScreen). */
    private static final String PRESENTER_VIEW_FIELD = "b";
    /** HomePagerScreenTabUiModel field holding the tab id ("home", "popular", ...). */
    private static final String TAB_ID_FIELD = "a";

    private static volatile Context appContext;
    private static volatile WeakReference<Activity> currentActivityRef = new WeakReference<>(null);
    private static volatile WeakReference<Object> homePagerScreenRef = new WeakReference<>(null);
    private static volatile boolean callbacksRegistered = false;
    private static volatile long lastLaunchMs = 0L;
    private static volatile String lastNonRAllTabId = DEFAULT_TAB_ID;
    private static volatile long pendingReturnSinceMs = 0L;
    /** Set when Incognito is toggled from r/all: reopen r/all after Reddit rebuilds Home for the new session. */
    private static volatile long reopenSinceMs = 0L;
    private static final long REOPEN_WINDOW_MS = 10_000L;
    /** Set when the user leaves r/all; drives the "Forward to r/all" bar on Reddit's main screen. */
    private static volatile long forwardSinceMs = 0L;
    private static final long FORWARD_WINDOW_MS = 30L * 60L * 1000L;
    private static final String FORWARD_DESTINATION = "rall";
    private static final String FORWARD_BAR_TAG = "redditpatch_rall_forward_bar";
    private static final String MAIN_ACTIVITY = "com.reddit.launch.main.MainActivity";
    private static volatile Handler mainHandler;

    private static Handler main() {
        Handler h = mainHandler;
        if (h == null) {
            h = new Handler(Looper.getMainLooper());
            mainHandler = h;
        }
        return h;
    }

    private RAllFeedHelper() {}

    public static void init(Context context) {
        if (context == null) return;
        Context app = context.getApplicationContext();
        appContext = app;
        if (!callbacksRegistered && app instanceof Application) {
            callbacksRegistered = true;
            ((Application) app).registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override
                public void onActivityResumed(Activity activity) {
                    if (!(activity instanceof RAllActivity)) {
                        currentActivityRef = new WeakReference<>(activity);
                        if (MAIN_ACTIVITY.equals(activity.getClass().getName())) {
                            maybeReopenAfterSessionSwitch();
                            updateForwardBar(activity);
                        }
                    }
                }

                @Override public void onActivityCreated(Activity a, Bundle b) {}
                @Override public void onActivityStarted(Activity a) {}
                @Override public void onActivityPaused(Activity a) {}
                @Override public void onActivityStopped(Activity a) {}
                @Override public void onActivitySaveInstanceState(Activity a, Bundle b) {}
                @Override public void onActivityDestroyed(Activity a) {}
            });
        }
    }

    /**
     * Replaces the Popular tab's display title with "r/all", leaving all other tabs unchanged.
     */
    public static String resolveTabTitle(String originalTitle, Object tab) {
        if (isSeparateTabEnabled()) return originalTitle;
        if (tab != null && POPULAR_TAB_CLASS.equals(tab.getClass().getName())) {
            return R_ALL_LABEL;
        }
        return originalTitle;
    }

    // region Settings

    private static SharedPreferences navPrefs() {
        Context ctx = appContext;
        return ctx == null ? null : ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static boolean isReturnToRAllEnabled() {
        SharedPreferences sp = navPrefs();
        return sp == null || sp.getBoolean(KEY_RETURN_TO_RALL, true);
    }

    /** Experimental: keep Reddit's Popular tab and add r/all as its own tab next to it (needs app restart). */
    public static boolean isSeparateTabEnabled() {
        SharedPreferences sp = navPrefs();
        return sp != null && sp.getBoolean(KEY_SEPARATE_TAB, false);
    }

    public static void setSeparateTabEnabled(boolean enabled) {
        SharedPreferences sp = navPrefs();
        if (sp != null) sp.edit().putBoolean(KEY_SEPARATE_TAB, enabled).commit();
    }

    /** Open posts in r/all's built-in viewer (comments, video, voting) instead of handing off to Reddit. */
    public static boolean isOpenPostsInsideEnabled() {
        SharedPreferences sp = navPrefs();
        return sp == null || sp.getBoolean(KEY_OPEN_POSTS_INSIDE, true);
    }

    public static void setOpenPostsInsideEnabled(boolean enabled) {
        SharedPreferences sp = navPrefs();
        if (sp != null) sp.edit().putBoolean(KEY_OPEN_POSTS_INSIDE, enabled).apply();
    }

    private static boolean flag(String key, boolean def) {
        SharedPreferences sp = navPrefs();
        return sp == null ? def : sp.getBoolean(key, def);
    }

    private static void setFlag(String key, boolean value) {
        SharedPreferences sp = navPrefs();
        if (sp != null) sp.edit().putBoolean(key, value).apply();
    }

    /** Show images / GIFs embedded in comments and text posts instead of bare links. */
    public static boolean isInlineMediaEnabled() { return flag(KEY_INLINE_MEDIA, true); }
    public static void setInlineMediaEnabled(boolean v) { setFlag(KEY_INLINE_MEDIA, v); }

    /** Animate GIFs in r/all without a tap. Off by default (autoplay stays opt-in). */
    public static boolean isGifAutoplayEnabled() { return flag(KEY_GIF_AUTOPLAY, false); }
    public static void setGifAutoplayEnabled(boolean v) { setFlag(KEY_GIF_AUTOPLAY, v); }

    /** Dismiss "Back to where you were" / "Forward to r/all" once you start scrolling again. */
    public static boolean isHideForwardOnScrollEnabled() { return flag(KEY_HIDE_FORWARD_ON_SCROLL, true); }
    public static void setHideForwardOnScrollEnabled(boolean v) { setFlag(KEY_HIDE_FORWARD_ON_SCROLL, v); }

    public static int getForwardHideScrollDp() {
        SharedPreferences sp = navPrefs();
        return sp == null ? 800 : sp.getInt(KEY_FORWARD_HIDE_SCROLL_DP, 800);
    }

    public static void setForwardHideScrollDp(int dp) {
        SharedPreferences sp = navPrefs();
        if (sp != null) sp.edit().putInt(KEY_FORWARD_HIDE_SCROLL_DP, dp).apply();
    }

    public static String forwardHideScrollLabel(int dp) {
        for (int i = 0; i < FORWARD_HIDE_SCROLL_CHOICES_DP.length; i++) {
            if (FORWARD_HIDE_SCROLL_CHOICES_DP[i] == dp) return FORWARD_HIDE_SCROLL_LABELS[i];
        }
        return dp + " dp";
    }

    /** Offer the "Forward to r/all" bar on Reddit's main screen after leaving r/all. */
    public static boolean isForwardBarEnabled() { return flag(KEY_FORWARD_BAR, true); }
    public static void setForwardBarEnabled(boolean v) { setFlag(KEY_FORWARD_BAR, v); }

    /** Open u/ profiles inside r/all (their posts) instead of handing off to Reddit. */
    public static boolean isProfilesInsideEnabled() { return flag(KEY_PROFILES_INSIDE, true); }
    public static void setProfilesInsideEnabled(boolean v) { setFlag(KEY_PROFILES_INSIDE, v); }

    /**
     * Hooked before HomePagerScreenPresenter.n(List) returns its tab UI models. In separate-tab mode, inserts an
     * "r/all" tab (a copy of the Popular tab model with id {@link #RALL_TAB_ID}) right after Popular.
     */
    @SuppressWarnings("unchecked")
    public static void augmentTabs(Object tabs) {
        if (!(tabs instanceof java.util.List) || !isSeparateTabEnabled()) return;
        try {
            java.util.List<Object> list = (java.util.List<Object>) tabs;
            int popularIndex = -1;
            for (int i = 0; i < list.size(); i++) {
                String id = tabId(list.get(i));
                if (RALL_TAB_ID.equals(id)) return;
                if (POPULAR_TAB_ID.equals(id)) popularIndex = i;
            }
            if (popularIndex < 0) return;
            Object popular = list.get(popularIndex);
            Class<?> cls = popular.getClass();
            java.lang.reflect.Constructor<?> ctor = null;
            for (java.lang.reflect.Constructor<?> c : cls.getDeclaredConstructors()) {
                Class<?>[] p = c.getParameterTypes();
                if (p.length == 5 && p[0] == String.class && p[1] == String.class && p[2] == boolean.class) {
                    ctor = c;
                    break;
                }
            }
            if (ctor == null) return;
            ctor.setAccessible(true);
            Object rall = ctor.newInstance(RALL_TAB_ID, R_ALL_LABEL, false, readField(popular, "d"), readField(popular, "e"));
            list.add(popularIndex + 1, rall);
        } catch (Throwable t) {
            CrashLogHelper.logException("RAllFeedHelper", t);
        }
    }

    private static Object readField(Object o, String name) throws Exception {
        Field f = o.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(o);
    }

    public static void setReturnToRAllEnabled(boolean enabled) {
        SharedPreferences sp = navPrefs();
        if (sp != null) sp.edit().putBoolean(KEY_RETURN_TO_RALL, enabled).apply();
        if (!enabled) pendingReturnSinceMs = 0L;
    }

    // endregion

    // region Hooks

    /** Backwards-compatible entry point (older patch builds pass only the selected tab). */
    public static boolean maybeOpenTrueRAll(Object selectedTabUiModel) {
        return maybeOpenTrueRAll(null, null, selectedTabUiModel);
    }

    /**
     * Hooked at the start of HomePagerScreenPresenter's tab-selected callback. When the user selects the
     * r/all tab, launches {@link RAllActivity} from the live foreground Activity and swallows the selection.
     *
     * @return true if the selected tab was r/all and handled.
     */
    public static boolean maybeOpenTrueRAll(Object presenter, Object previousTab, Object selectedTabUiModel) {
        captureHomePager(presenter);
        if (selectedTabUiModel == null) return false;
        if (!isRAllTab(selectedTabUiModel)) {
            String id = tabId(selectedTabUiModel);
            if (id != null) lastNonRAllTabId = id;
            return false;
        }
        String prev = tabId(previousTab);
        if (prev != null && !isRAllTab(previousTab)) lastNonRAllTabId = prev;
        launchRAll(false);
        return true;
    }

    /**
     * Hooked at the start of HomePagerScreen.onAttach. Fires whenever Reddit's Home pager becomes visible again,
     * e.g. after closing a post that was opened from r/all.
     */
    public static void onHomePagerAttached(Object homePagerScreen) {
        if (homePagerScreen != null) homePagerScreenRef = new WeakReference<>(homePagerScreen);
        maybeReopenAfterSessionSwitch();
        long since = pendingReturnSinceMs;
        if (since == 0L) return;
        pendingReturnSinceMs = 0L;
        if (!isReturnToRAllEnabled() || System.currentTimeMillis() - since > RETURN_WINDOW_MS) return;
        // Let the pop transition finish before covering Home with r/all again.
        main().postDelayed(() -> launchRAll(true), 150L);
    }

    // endregion

    // region Called from RAllActivity

    /** Called right before RAllActivity opens a post/subreddit in Reddit. */
    static void markOpeningFromRAll() {
        reopenSinceMs = 0L;
        pendingReturnSinceMs = isReturnToRAllEnabled() ? System.currentTimeMillis() : 0L;
    }

    /** Called when the user leaves r/all on purpose (back / ←): return Home's pager to the previous tab. */
    static void onExplicitExit() {
        reopenSinceMs = 0L;
        pendingReturnSinceMs = 0L;
        forwardSinceMs = System.currentTimeMillis();
        ForwardNavigationHelper.recordPoppedDestination(FORWARD_DESTINATION);
        final String target = lastNonRAllTabId == null ? DEFAULT_TAB_ID : lastNonRAllTabId;
        main().post(() -> selectHomeTab(target));
        main().postDelayed(() -> {
            Activity a = currentActivityRef.get();
            if (a != null && MAIN_ACTIVITY.equals(a.getClass().getName())) updateForwardBar(a);
        }, 300L);
        // Retry once after Home has resumed, in case the pager wasn't attached yet.
        main().postDelayed(() -> selectHomeTab(target), 400L);
    }

    static void markReopenAfterSessionSwitch() {
        reopenSinceMs = System.currentTimeMillis();
    }

    static void cancelReopenAfterSessionSwitch() {
        reopenSinceMs = 0L;
    }

    /**
     * Home came to the front while an Incognito/account switch started from r/all is in progress: bring r/all back.
     * Stays armed for the whole window because Reddit may rebuild Home more than once during the switch;
     * leaving r/all on purpose or opening a post disarms it.
     */
    private static void maybeReopenAfterSessionSwitch() {
        long since = reopenSinceMs;
        if (since == 0L) return;
        if (System.currentTimeMillis() - since > REOPEN_WINDOW_MS) {
            reopenSinceMs = 0L;
            return;
        }
        main().postDelayed(() -> {
            if (reopenSinceMs != 0L) launchRAll(true);
        }, 400L);
    }

    // endregion

    private static void launchRAll(boolean returning) {
        long now = System.currentTimeMillis();
        if (now - lastLaunchMs < 600L) return;
        lastLaunchMs = now;
        clearForward();
        // Make sure opening r/all (which stops Reddit's own screens) can't auto-exit an Incognito session.
        IncognitoQuickToggleHelper.syncPersistenceWithLiveSession();
        try {
            Activity activity = currentActivityRef.get();
            Intent intent;
            if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                intent = new Intent(activity, RAllActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                intent.putExtra(RAllActivity.EXTRA_RETURNING, returning);
                activity.startActivity(intent);
                activity.overridePendingTransition(0, 0);
                return;
            }
            Context ctx = appContext;
            if (ctx != null) {
                intent = new Intent(ctx, RAllActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                intent.putExtra(RAllActivity.EXTRA_RETURNING, returning);
                ctx.startActivity(intent);
            }
        } catch (Throwable t) {
            CrashLogHelper.logException("RAllFeedHelper", t);
        }
    }

    // region Forward bar

    static boolean isForwardAvailable() {
        if (!isForwardBarEnabled()) return false;
        long since = forwardSinceMs;
        return since != 0L && System.currentTimeMillis() - since <= FORWARD_WINDOW_MS;
    }

    private static void clearForward() {
        forwardSinceMs = 0L;
        if (FORWARD_DESTINATION.equals(peekForward())) ForwardNavigationHelper.popForwardDestination();
        Activity a = currentActivityRef.get();
        if (a != null) main().post(() -> removeForwardBar(a));
    }

    private static String peekForward() {
        String top = ForwardNavigationHelper.popForwardDestination();
        if (top != null) ForwardNavigationHelper.recordPoppedDestination(top);
        return top;
    }

    /** Shows or hides the floating "Forward to r/all" bar on Reddit's main screen. */
    private static void updateForwardBar(Activity activity) {
        if (!isForwardAvailable()) {
            removeForwardBar(activity);
            return;
        }
        try {
            ViewGroup decor = (ViewGroup) activity.getWindow().getDecorView();
            if (decor.findViewWithTag(FORWARD_BAR_TAG) != null) return;
            View bar = buildForwardBar(activity);
            decor.addView(bar);
            if (isHideForwardOnScrollEnabled()) watchForScroll(activity, bar);
        } catch (Throwable t) {
            CrashLogHelper.logException("RAllFeedHelper", t);
        }
    }

    private static void removeForwardBar(Activity activity) {
        unwatchScroll(activity);
        try {
            ViewGroup decor = (ViewGroup) activity.getWindow().getDecorView();
            View bar = decor.findViewWithTag(FORWARD_BAR_TAG);
            if (bar != null) decor.removeView(bar);
        } catch (Throwable ignored) {
        }
    }

    private static void dismissForward(Activity activity) {
        forwardSinceMs = 0L;
        if (FORWARD_DESTINATION.equals(peekForward())) ForwardNavigationHelper.popForwardDestination();
        removeForwardBar(activity);
    }

    private static Window.Callback scrollWatcher;
    private static Window.Callback watchedOriginal;

    /**
     * Wraps the main window's callback to notice the user scrolling Reddit's feed (drags that don't start on the
     * bar, added up across gestures) and dismiss the bar after the set distance. Taps pass through untouched; the original callback is
     * restored as soon as the bar goes away.
     */
    private static void watchForScroll(Activity activity, View bar) {
        try {
            Window w = activity.getWindow();
            Window.Callback original = w.getCallback();
            if (original == null || original == scrollWatcher) return;
            final float threshold = getForwardHideScrollDp() * activity.getResources().getDisplayMetrics().density;
            // [0] last x (NaN = not tracking), [1] last y, [2] distance dragged since the bar appeared.
            final float[] down = {Float.NaN, 0f, 0f};
            Window.Callback proxy = (Window.Callback) Proxy.newProxyInstance(
                Window.Callback.class.getClassLoader(), new Class<?>[]{Window.Callback.class},
                (p, method, args) -> {
                    if ("dispatchTouchEvent".equals(method.getName()) && args != null
                        && args.length == 1 && args[0] instanceof MotionEvent) {
                        MotionEvent e = (MotionEvent) args[0];
                        int action = e.getActionMasked();
                        if (action == MotionEvent.ACTION_DOWN) {
                            if (isOnView(bar, e)) {
                                down[0] = Float.NaN;
                            } else {
                                down[0] = e.getRawX();
                                down[1] = e.getRawY();
                            }
                        } else if (action == MotionEvent.ACTION_MOVE && !Float.isNaN(down[0])) {
                            down[2] += (float) Math.hypot(e.getRawX() - down[0], e.getRawY() - down[1]);
                            down[0] = e.getRawX();
                            down[1] = e.getRawY();
                            if (down[2] >= threshold) {
                                down[0] = Float.NaN;
                                main().post(() -> dismissForward(activity));
                            }
                        }
                    }
                    try {
                        return method.invoke(original, args);
                    } catch (java.lang.reflect.InvocationTargetException ite) {
                        throw ite.getCause();
                    }
                });
            watchedOriginal = original;
            scrollWatcher = proxy;
            w.setCallback(proxy);
        } catch (Throwable t) {
            CrashLogHelper.logException("RAllFeedHelper", t);
        }
    }

    private static void unwatchScroll(Activity activity) {
        try {
            Window w = activity.getWindow();
            if (scrollWatcher != null && w.getCallback() == scrollWatcher && watchedOriginal != null) {
                w.setCallback(watchedOriginal);
            }
        } catch (Throwable ignored) {
        }
        scrollWatcher = null;
        watchedOriginal = null;
    }

    private static boolean isOnView(View v, MotionEvent e) {
        int[] loc = new int[2];
        v.getLocationOnScreen(loc);
        float x = e.getRawX();
        float y = e.getRawY();
        return x >= loc[0] && x <= loc[0] + v.getWidth() && y >= loc[1] && y <= loc[1] + v.getHeight();
    }

    private static View buildForwardBar(Activity activity) {
        float density = activity.getResources().getDisplayMetrics().density;
        java.util.function.IntUnaryOperator dp = v -> Math.round(v * density);

        LinearLayout pill = new LinearLayout(activity);
        pill.setTag(FORWARD_BAR_TAG);
        pill.setOrientation(LinearLayout.HORIZONTAL);
        pill.setGravity(Gravity.CENTER_VERTICAL);
        pill.setPadding(dp.applyAsInt(16), dp.applyAsInt(6), dp.applyAsInt(6), dp.applyAsInt(6));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor("#FF4500"));
        bg.setCornerRadius(dp.applyAsInt(24));
        pill.setBackground(bg);
        pill.setElevation(dp.applyAsInt(8));

        TextView label = new TextView(activity);
        label.setText("Forward to r/all  ›");
        label.setTextColor(Color.WHITE);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        label.setTypeface(Typeface.DEFAULT_BOLD);
        pill.addView(label);

        TextView close = new TextView(activity);
        close.setText("✕");
        close.setTextColor(Color.WHITE);
        close.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        close.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams closeLp = new LinearLayout.LayoutParams(dp.applyAsInt(32), dp.applyAsInt(32));
        closeLp.leftMargin = dp.applyAsInt(6);
        pill.addView(close, closeLp);

        pill.setOnClickListener(v -> launchRAll(true));
        label.setOnClickListener(v -> launchRAll(true));
        close.setOnClickListener(v -> dismissForward(activity));

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
            Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        lp.bottomMargin = dp.applyAsInt(80);
        pill.setLayoutParams(lp);
        // Sit above the navigation bar and Reddit's bottom tabs.
        pill.setOnApplyWindowInsetsListener((v, insets) -> {
            int navBottom = insets.getInsets(WindowInsets.Type.systemBars()).bottom;
            FrameLayout.LayoutParams p = (FrameLayout.LayoutParams) v.getLayoutParams();
            int want = navBottom + Math.round(72 * density);
            if (p.bottomMargin != want) {
                p.bottomMargin = want;
                v.setLayoutParams(p);
            }
            return insets;
        });
        return pill;
    }

    // endregion

    private static void captureHomePager(Object presenter) {
        if (presenter == null) return;
        try {
            Field f = presenter.getClass().getDeclaredField(PRESENTER_VIEW_FIELD);
            f.setAccessible(true);
            Object view = f.get(presenter);
            if (view != null) homePagerScreenRef = new WeakReference<>(view);
        } catch (Throwable ignored) {
        }
    }

    private static void selectHomeTab(String tabId) {
        Object screen = homePagerScreenRef.get();
        if (screen == null || tabId == null) return;
        try {
            Method m = findMethod(screen.getClass(), SELECT_TAB_METHOD, String.class);
            if (m != null) m.invoke(screen, tabId);
        } catch (Throwable t) {
            CrashLogHelper.logException("RAllFeedHelper", t);
        }
    }

    private static Method findMethod(Class<?> cls, String name, Class<?>... params) {
        for (Class<?> c = cls; c != null; c = c.getSuperclass()) {
            try {
                Method m = c.getDeclaredMethod(name, params);
                m.setAccessible(true);
                return m;
            } catch (NoSuchMethodException ignored) {
            }
        }
        return null;
    }

    static boolean isRAllTab(Object tabUiModel) {
        if (tabUiModel == null) return false;
        String id = tabId(tabUiModel);
        if (isSeparateTabEnabled()) return RALL_TAB_ID.equals(id);
        if (POPULAR_TAB_ID.equals(id)) return true;
        String repr = String.valueOf(tabUiModel);
        return repr.contains(R_ALL_LABEL) || repr.contains("PopularTab");
    }

    static String tabId(Object tabUiModel) {
        if (tabUiModel == null) return null;
        try {
            Field f = tabUiModel.getClass().getDeclaredField(TAB_ID_FIELD);
            f.setAccessible(true);
            Object v = f.get(tabUiModel);
            return v instanceof String ? (String) v : null;
        } catch (Throwable ignored) {
            return null;
        }
    }
}
