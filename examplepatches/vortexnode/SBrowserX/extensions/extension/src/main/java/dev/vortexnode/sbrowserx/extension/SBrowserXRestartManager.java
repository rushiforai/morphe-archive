package dev.vortexnode.sbrowserx.extension;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;

/**
 * Persistent circular Restart button for both Samsung Internet's native
 * SettingsActivity (including all sub-screens like Dark Mode, Layout, Privacy) and
 * all SBrowserX settings screens.
 *
 * - Automatically detects overlapping top-right toolbar controls (e.g. Done / Reset / Search)
 *   using live view bounds: shifts left when toolbar space is available, or drops cleanly to
 *   bottom-right when the top bar is full.
 * - Idle state: subtle neutral icon matching One UI theme.
 * - Dirty state (any stock or SBrowserX preference toggled while in Settings):
 *   lights up in One UI accent blue with a soft halo and subtle pulse animation.
 * - Tapping cleanly restarts the browser process to apply engine/theme changes.
 */
public final class SBrowserXRestartManager {
    private static final String TAG = "SBrowserXRestart";
    private static final String BTN_TAG = "sbrowserx_restart_btn";
    private static final String BANNER_TAG = "sbrowserx_restart_banner";
    private static final String SEARCH_BTN_TAG = "sbrowserx_appbar_search_btn";
    private static final int SEARCH_MENU_ITEM_ID = 0x7f0b7779;
    private static final int TAG_TOP_WATCHER = 0x53425803;
    private static final int TAG_ORIG_BOTTOM_PAD = 0x53425804;
    private static volatile boolean sBannerDismissed = false;
    private static volatile boolean sSearchLaunchedFromHub = false;
    private static volatile boolean sSearchWasVisibleForHub = false;
    private static volatile long sSearchFromHubTs = 0L;
    private static final List<WeakReference<View>> sActiveBanners = new ArrayList<>();
    private static final int TAG_WATCHER_ATTACHED = 0x53425801;
    private static final int TAG_FLOATING_BOTTOM = 0x53425802;

    private static volatile boolean sInitialized = false;
    private static volatile boolean sPendingRestart = false;
    private static volatile boolean sExplicitUiDirty = false;
    private static volatile int sSettingsForegroundCount = 0;
    private static volatile long sLastSettingsTouchTs = 0L;
    private static final long USER_TOUCH_WINDOW_MS = 1200L;
    private static final String RESTART_BTN_TAG = "sbrowserx_restart_banner_btn";

    private static final Handler sMain = new Handler(Looper.getMainLooper());
    private static final List<WeakReference<ImageView>> sActiveButtons = new LinkedList<>();
    private static final java.util.WeakHashMap<Activity, Boolean> sTouchWrapped = new java.util.WeakHashMap<>();

    private static final Object sBaselineLock = new Object();
    private static final java.util.Map<String, Object> sBaselineCustom = new java.util.HashMap<>();
    private static final java.util.Map<String, Object> sBaselineDefault = new java.util.HashMap<>();
    private static final java.util.Set<String> sDirtyKeys = new java.util.HashSet<>();
    private static volatile boolean sHasBaseline = false;

    private static SharedPreferences.OnSharedPreferenceChangeListener sDefaultPrefListener;
    private static SharedPreferences.OnSharedPreferenceChangeListener sCustomPrefListener;

    private SBrowserXRestartManager() {}

    public static void init(Application app) {
        if (app == null || sInitialized) return;
        sInitialized = true;
        try {
            // Track foreground state across SettingsActivity and all SBrowserX*Activity screens
            app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override
                public void onActivityCreated(Activity activity, Bundle savedInstanceState) {}

                @Override
                public void onActivityStarted(Activity activity) {}

                @Override
                public void onActivityResumed(Activity activity) {
                    if (isSettingsScreen(activity)) {
                        if (sSettingsForegroundCount == 0 && !sHasBaseline) {
                            captureBaselines(activity.getApplicationContext());
                        }
                        sSettingsForegroundCount++;
                        wrapWindowCallbackForTouch(activity);
                        try {
                            SBrowserXHooks.attachMaterialYouSettingsTint(activity);
                        } catch (Throwable ignored) {}
                        if (isStockSettingsActivity(activity)) {
                            attachToStockSettingsToolbar(activity);
                        }
                        refreshAllButtons(false);
                    } else if (activity != null && activity.getClass().getName().contains("SBrowserMainActivity")) {
                        try {
                            SBrowserXHooks.attachMaterialYouBrowserBars(activity);
                        } catch (Throwable ignored) {}
                    }
                }

                @Override
                public void onActivityPaused(Activity activity) {
                    if (isSettingsScreen(activity)) {
                        sSettingsForegroundCount = Math.max(0, sSettingsForegroundCount - 1);
                    }
                }

                @Override
                public void onActivityStopped(Activity activity) {}

                @Override
                public void onActivitySaveInstanceState(Activity activity, Bundle outState) {}

                @Override
                public void onActivityDestroyed(Activity activity) {}
            });

            // Track real net value changes against the initial baseline snapshot captured
            // when entering Settings. If a user flips a toggle and returns it back, the
            // key matches its baseline again and is removed from sDirtyKeys.
            final SharedPreferences customPrefs = app.getSharedPreferences(SBrowserXPrefs.PREFS_NAME, Context.MODE_PRIVATE);
            sCustomPrefListener = new SharedPreferences.OnSharedPreferenceChangeListener() {
                @Override
                public void onSharedPreferenceChanged(SharedPreferences sp, String key) {
                    handlePrefChanged("custom", sp, key, false);
                }
            };
            customPrefs.registerOnSharedPreferenceChangeListener(sCustomPrefListener);

            // Also track native Samsung Internet settings (<pkg>_preferences), strictly
            // gated by foreground Settings + recent user touch + noise key blacklist.
            final SharedPreferences defaultPrefs = app.getSharedPreferences(app.getPackageName() + "_preferences", Context.MODE_PRIVATE);
            sDefaultPrefListener = new SharedPreferences.OnSharedPreferenceChangeListener() {
                @Override
                public void onSharedPreferenceChanged(SharedPreferences sp, String key) {
                    handlePrefChanged("default", sp, key, true);
                }
            };
            defaultPrefs.registerOnSharedPreferenceChangeListener(sDefaultPrefListener);
        } catch (Throwable t) {
            Log.w(TAG, "init failed", t);
        }
    }

    private static boolean isSettingsScreen(Activity act) {
        if (act == null) return false;
        String name = act.getClass().getName();
        return name.contains("SettingsActivity")
                || name.startsWith("dev.vortexnode.sbrowserx.extension.settings.");
    }

    private static boolean isStockSettingsActivity(Activity act) {
        if (act == null) return false;
        return "com.sec.android.app.sbrowser.settings.SettingsActivity".equals(act.getClass().getName());
    }

    private static boolean isRestartRequiredPrefKey(String key) {
        if (key == null || key.isEmpty()) return false;
        switch (key) {
            case SBrowserXPrefs.KEY_FINGERPRINT_PROTECTION:
            case SBrowserXPrefs.KEY_AMOLED_BLACK:
            case SBrowserXPrefs.KEY_BOTTOM_BAR_BLUR:
            case SBrowserXPrefs.KEY_URL_BAR_BLUR:
            case SBrowserXPrefs.KEY_COMPACT_BAR_BLUR:
            case SBrowserXPrefs.KEY_MORE_MENU_BLUR:
            case SBrowserXPrefs.KEY_EXT_POPUP_BLUR:
            case SBrowserXPrefs.KEY_UNLIMITED_TABS:
            case SBrowserXPrefs.KEY_TEXT_REFLOW_ZOOM:
            case SBrowserXPrefs.KEY_FORCE_READER_MODE:
            case SBrowserXPrefs.KEY_CLOSE_LAST_TAB_SP:
            case SBrowserXPrefs.KEY_PER_SITE_ZOOM_ENABLED:
            case SBrowserXPrefs.KEY_WEBRTC_POLICY:
            case SBrowserXPrefs.KEY_HIDE_SAMSUNG_ADBLOCKERS:
            case SBrowserXPrefs.KEY_AUTO_HIGH_CONTRAST_DARK:
            case SBrowserXPrefs.KEY_MATERIAL_YOU_ACCENT:
                return true;
            default:
                return false;
        }
    }

    private static void captureBaselines(Context ctx) {
        if (ctx == null) return;
        synchronized (sBaselineLock) {
            sBaselineCustom.clear();
            sBaselineDefault.clear();
            try {
                SharedPreferences custom = ctx.getSharedPreferences(SBrowserXPrefs.PREFS_NAME, Context.MODE_PRIVATE);
                sBaselineCustom.putAll(custom.getAll());
            } catch (Throwable ignored) {}
            try {
                SharedPreferences def = ctx.getSharedPreferences(ctx.getPackageName() + "_preferences", Context.MODE_PRIVATE);
                sBaselineDefault.putAll(def.getAll());
            } catch (Throwable ignored) {}
            sHasBaseline = true;
        }
    }

    private static boolean isIgnoredDefaultPrefKey(String key) {
        if (key == null || key.isEmpty()) return true;
        String low = key.toLowerCase(java.util.Locale.ROOT);
        return low.contains("sync") || low.contains("favicon") || low.contains("cache")
                || low.contains("badge") || low.contains("tooltip") || low.contains("scroll")
                || low.contains("search_history") || low.contains("timestamp")
                || low.contains("telemetry") || low.contains("last_backup")
                || low.contains("pref_version") || low.contains("last_update")
                || low.contains("install_time") || low.contains("session_")
                || low.contains("analytics") || low.contains("impression")
                || low.contains("news_feed") || low.contains("weather_");
    }

    private static boolean prefValuesEqual(Object a, Object b) {
        if (a == b) return true;
        if (a == null || b == null) return false;
        return a.equals(b);
    }

    private static void handlePrefChanged(String scope, SharedPreferences sp, String key, boolean isDefaultPrefs) {
        if (key == null || key.isEmpty() || sp == null) return;
        if (sSettingsForegroundCount <= 0) return;

        String dirtyId = scope + ":" + key;
        boolean alreadyDirty;
        synchronized (sBaselineLock) {
            alreadyDirty = sDirtyKeys.contains(dirtyId);
        }

        if (isDefaultPrefs) {
            if (isIgnoredDefaultPrefKey(key)) return;
            long sinceTouch = android.os.SystemClock.uptimeMillis() - sLastSettingsTouchTs;
            if (!alreadyDirty && sinceTouch > USER_TOUCH_WINDOW_MS) {
                return;
            }
        } else {
            if (!isRestartRequiredPrefKey(key) && !alreadyDirty) {
                long sinceTouch = android.os.SystemClock.uptimeMillis() - sLastSettingsTouchTs;
                if (sinceTouch > USER_TOUCH_WINDOW_MS) return;
            }
        }

        Object curVal = null;
        try {
            curVal = sp.getAll().get(key);
        } catch (Throwable ignored) {}

        boolean addedNewDirty = false;
        boolean nowPending;
        synchronized (sBaselineLock) {
            if (!sHasBaseline) return;
            java.util.Map<String, Object> baseMap = isDefaultPrefs ? sBaselineDefault : sBaselineCustom;
            Object baseVal = baseMap.get(key);
            if (prefValuesEqual(curVal, baseVal)) {
                sDirtyKeys.remove(dirtyId);
            } else {
                addedNewDirty = sDirtyKeys.add(dirtyId);
            }
            nowPending = !sDirtyKeys.isEmpty() || sExplicitUiDirty;
        }

        sPendingRestart = nowPending;
        if (addedNewDirty) {
            sBannerDismissed = false;
        }
        final boolean animate = addedNewDirty;
        sMain.post(new Runnable() {
            @Override
            public void run() {
                refreshAllButtons(animate);
                refreshAllBanners();
            }
        });
    }

    private static void wrapWindowCallbackForTouch(Activity activity) {
        if (activity == null || activity.getWindow() == null) return;
        synchronized (sTouchWrapped) {
            if (Boolean.TRUE.equals(sTouchWrapped.get(activity))) return;
            sTouchWrapped.put(activity, Boolean.TRUE);
        }
        try {
            final android.view.Window win = activity.getWindow();
            final android.view.Window.Callback orig = win.getCallback();
            if (orig == null) return;
            win.setCallback(new android.view.Window.Callback() {
                @Override
                public boolean dispatchKeyEvent(android.view.KeyEvent event) {
                    if (event != null && event.getAction() == android.view.KeyEvent.ACTION_UP) {
                        sLastSettingsTouchTs = android.os.SystemClock.uptimeMillis();
                    }
                    return orig.dispatchKeyEvent(event);
                }
                @Override
                public boolean dispatchKeyShortcutEvent(android.view.KeyEvent event) {
                    return orig.dispatchKeyShortcutEvent(event);
                }
                @Override
                public boolean dispatchTouchEvent(android.view.MotionEvent event) {
                    if (event != null) {
                        int act = event.getActionMasked();
                        if (act == android.view.MotionEvent.ACTION_DOWN
                                || act == android.view.MotionEvent.ACTION_UP) {
                            sLastSettingsTouchTs = android.os.SystemClock.uptimeMillis();
                        }
                    }
                    return orig.dispatchTouchEvent(event);
                }
                @Override
                public boolean dispatchTrackballEvent(android.view.MotionEvent event) {
                    return orig.dispatchTrackballEvent(event);
                }
                @Override
                public boolean dispatchGenericMotionEvent(android.view.MotionEvent event) {
                    return orig.dispatchGenericMotionEvent(event);
                }
                @Override
                public boolean dispatchPopulateAccessibilityEvent(android.view.accessibility.AccessibilityEvent event) {
                    return orig.dispatchPopulateAccessibilityEvent(event);
                }
                @Override
                public View onCreatePanelView(int featureId) {
                    return orig.onCreatePanelView(featureId);
                }
                @Override
                public boolean onCreatePanelMenu(int featureId, android.view.Menu menu) {
                    return orig.onCreatePanelMenu(featureId, menu);
                }
                @Override
                public boolean onPreparePanel(int featureId, View view, android.view.Menu menu) {
                    return orig.onPreparePanel(featureId, view, menu);
                }
                @Override
                public boolean onMenuOpened(int featureId, android.view.Menu menu) {
                    return orig.onMenuOpened(featureId, menu);
                }
                @Override
                public boolean onMenuItemSelected(int featureId, android.view.MenuItem item) {
                    sLastSettingsTouchTs = android.os.SystemClock.uptimeMillis();
                    return orig.onMenuItemSelected(featureId, item);
                }
                @Override
                public void onWindowAttributesChanged(android.view.WindowManager.LayoutParams attrs) {
                    orig.onWindowAttributesChanged(attrs);
                }
                @Override
                public void onContentChanged() {
                    orig.onContentChanged();
                }
                @Override
                public void onWindowFocusChanged(boolean hasFocus) {
                    orig.onWindowFocusChanged(hasFocus);
                }
                @Override
                public void onAttachedToWindow() {
                    orig.onAttachedToWindow();
                }
                @Override
                public void onDetachedFromWindow() {
                    orig.onDetachedFromWindow();
                }
                @Override
                public void onPanelClosed(int featureId, android.view.Menu menu) {
                    orig.onPanelClosed(featureId, menu);
                }
                @Override
                public boolean onSearchRequested() {
                    return orig.onSearchRequested();
                }
                @Override
                public boolean onSearchRequested(android.view.SearchEvent searchEvent) {
                    return orig.onSearchRequested(searchEvent);
                }
                @Override
                public android.view.ActionMode onWindowStartingActionMode(android.view.ActionMode.Callback callback) {
                    return orig.onWindowStartingActionMode(callback);
                }
                @Override
                public android.view.ActionMode onWindowStartingActionMode(android.view.ActionMode.Callback callback, int type) {
                    return orig.onWindowStartingActionMode(callback, type);
                }
                @Override
                public void onActionModeStarted(android.view.ActionMode mode) {
                    orig.onActionModeStarted(mode);
                }
                @Override
                public void onActionModeFinished(android.view.ActionMode mode) {
                    orig.onActionModeFinished(mode);
                }
            });
        } catch (Throwable ignored) {}
    }

    private static double srgbChannelToLinear(int c) {
        double s = (c & 0xFF) / 255.0;
        return (s <= 0.03928) ? (s / 12.92) : Math.pow((s + 0.055) / 1.055, 2.4);
    }

    private static double relativeLuminance(int color) {
        double r = srgbChannelToLinear((color >>> 16) & 0xFF);
        double g = srgbChannelToLinear((color >>> 8) & 0xFF);
        double b = srgbChannelToLinear(color & 0xFF);
        return 0.2126 * r + 0.7152 * g + 0.0722 * b;
    }

    public static int pickContrastTextColor(int bgColor) {
        double bgLum = relativeLuminance(bgColor);
        double whiteContrast = (1.0 + 0.05) / (bgLum + 0.05);
        int darkInk = 0xFF14141A;
        double darkLum = relativeLuminance(darkInk);
        double darkContrast = (Math.max(bgLum, darkLum) + 0.05) / (Math.min(bgLum, darkLum) + 0.05);
        return (darkContrast >= whiteContrast) ? darkInk : 0xFFFFFFFF;
    }

    /** Called from bytecode hooks (e.g. Dark Mode radio/toggle) or UI listeners. */
    public static void markDirtyFromUi() {
        markDirtyInternal(true);
    }

    public static void markDirty(Context ignored) {
        markDirtyInternal(true);
    }

    public static boolean isPendingRestart() {
        return sPendingRestart;
    }

    private static void markDirtyInternal(final boolean animate) {
        sExplicitUiDirty = true;
        sPendingRestart = true;
        sBannerDismissed = false;
        sMain.post(new Runnable() {
            @Override
            public void run() {
                refreshAllButtons(animate);
                refreshAllBanners();
            }
        });
    }

    /** Called from SettingsActivity.onResume / onConfigurationChanged bytecode hooks. */
    public static void onSettingsActivityResume(final Activity activity) {
        if (activity == null) return;
        final boolean openSearch = SBrowserXSettingsSearch.consumePendingOpenNativeSearch();
        sMain.post(new Runnable() {
            @Override
            public void run() {
                attachToStockSettingsToolbar(activity);
                refreshAllButtons(false);
                if (openSearch) {
                    sMain.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            if (activity.isFinishing() || activity.isDestroyed()) return;
                            try {
                                java.lang.reflect.Method m = activity.getClass().getMethod("onSearchSelected");
                                m.invoke(activity);
                            } catch (Throwable t) {
                                Log.w(TAG, "delayed onSearchSelected failed", t);
                            }
                        }
                    }, 120L);
                }
            }
        });
    }

    public static void onSettingsActivityConfigChanged(final Activity activity) {
        if (activity == null) return;
        sMain.postDelayed(new Runnable() {
            @Override
            public void run() {
                attachToStockSettingsToolbar(activity);
                refreshAllButtons(false);
            }
        }, 80L);
    }

    private static void attachToStockSettingsToolbar(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        try {
            android.view.Window win = activity.getWindow();
            if (win == null) return;
            View contentObj = activity.findViewById(android.R.id.content);
            View hostObj = (contentObj instanceof ViewGroup) ? contentObj : win.getDecorView();
            if (!(hostObj instanceof ViewGroup)) return;
            final ViewGroup host = (ViewGroup) hostObj;

            // Remove legacy floating top-right Restart circle overlay if present
            View oldBtn = host.findViewWithTag(BTN_TAG);
            if (oldBtn != null) {
                host.removeView(oldBtn);
            }

            // 1. Sleek bottom Restart Banner (shown only when restart is actually needed)
            ensureRestartBanner(activity, host);

            // 1b. Open native One UI settings search immediately when launched from Hub search icon
            try {
                android.content.Intent launchIntent = activity.getIntent();
                if (launchIntent != null && launchIntent.getBooleanExtra("sbrowserx_open_search", false)) {
                    launchIntent.removeExtra("sbrowserx_open_search");
                    sSearchLaunchedFromHub = true;
                    sSearchWasVisibleForHub = false;
                    sSearchFromHubTs = android.os.SystemClock.uptimeMillis();
                    host.post(new Runnable() {
                        @Override
                        public void run() {
                            try {
                                activity.getClass().getMethod("onSearchSelected").invoke(activity);
                            } catch (Throwable ignored) {}
                        }
                    });
                }
            } catch (Throwable ignored) {}

            // 2. Top AppBar Search icon (Variant B) + hide bottom-right SettingsFabSearchView circle
            ensureAppBarSearchButton(activity, host);
            syncSettingsSearchChrome(activity, host);

            // 3. One-time layout watcher to keep chrome aligned & non-overlapping
            if (!Boolean.TRUE.equals(host.getTag(TAG_TOP_WATCHER))) {
                host.setTag(TAG_TOP_WATCHER, Boolean.TRUE);
                host.getViewTreeObserver().addOnGlobalLayoutListener(new android.view.ViewTreeObserver.OnGlobalLayoutListener() {
                    @Override
                    public void onGlobalLayout() {
                        if (activity.isFinishing() || activity.isDestroyed()) return;
                        syncSettingsSearchChrome(activity, host);
                        updateRestartBannerVisibility(activity, host);
                        ensureEditSearchEnginePaddingSafe(activity);
                    }
                });
                host.getViewTreeObserver().addOnScrollChangedListener(new android.view.ViewTreeObserver.OnScrollChangedListener() {
                    @Override
                    public void onScrollChanged() {
                        if (activity.isFinishing() || activity.isDestroyed()) return;
                        View sb = host.findViewWithTag(SEARCH_BTN_TAG);
                        if (sb != null && sb.getVisibility() == View.VISIBLE) {
                            updateSearchButtonBackdrop(activity, host, sb);
                        }
                        ensureEditSearchEnginePaddingSafe(activity);
                    }
                });
            }
        } catch (Throwable t) {
            Log.w(TAG, "attachToStockSettingsToolbar failed", t);
        }
    }

    private static void ensureRestartBanner(final Activity activity, final ViewGroup host) {
        View existing = host.findViewWithTag(BANNER_TAG);
        final View banner;
        if (existing != null) {
            banner = existing;
        } else {
            banner = buildRestartBanner(activity);
            float d = activity.getResources().getDisplayMetrics().density;
            int navH = getNavBarHeight(activity, d);
            android.widget.FrameLayout.LayoutParams lp = new android.widget.FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
            int sideM = Math.round(14 * d);
            lp.leftMargin = sideM;
            lp.rightMargin = sideM;
            lp.bottomMargin = navH + Math.round(12 * d);
            banner.setElevation(20 * d);
            banner.setTranslationZ(20 * d);
            host.addView(banner, lp);
            synchronized (sActiveBanners) {
                sActiveBanners.add(new WeakReference<View>(banner));
            }
        }
        updateRestartBannerVisibility(activity, host);
    }

    private static View buildRestartBanner(final Activity activity) {
        float d = activity.getResources().getDisplayMetrics().density;
        boolean night = false;
        try {
            night = SBrowserXHooks.isBrowserNightMode(activity);
        } catch (Throwable ignored) {}
        boolean amoled = false;
        try {
            amoled = night && SBrowserXPrefs.isAmoledBlackEnabled(activity);
        } catch (Throwable ignored) {}

        android.widget.LinearLayout row = new android.widget.LinearLayout(activity);
        row.setTag(BANNER_TAG);
        row.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        int padH = Math.round(14 * d);
        int padV = Math.round(10 * d);
        row.setPadding(padH, padV, Math.round(8 * d), padV);

        android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();
        bg.setColor(amoled ? 0xFA142842 : (night ? 0xFA162A46 : 0xFA1E293B));
        bg.setCornerRadius(18 * d);
        bg.setStroke(Math.max(1, Math.round(d)), night ? 0x6660A5FA : 0x4D94A3B8);
        row.setBackground(bg);

        View dot = new View(activity);
        android.graphics.drawable.GradientDrawable dotBg = new android.graphics.drawable.GradientDrawable();
        dotBg.setShape(android.graphics.drawable.GradientDrawable.OVAL);
        dotBg.setColor(0xFFFF7A00);
        dot.setBackground(dotBg);
        int dotSize = Math.round(8 * d);
        android.widget.LinearLayout.LayoutParams dotLp = new android.widget.LinearLayout.LayoutParams(dotSize, dotSize);
        dotLp.rightMargin = Math.round(10 * d);
        row.addView(dot, dotLp);

        String lang = SBrowserXStrings.getAppLang();
        boolean ru = "ru".equalsIgnoreCase(lang);
        boolean uk = "uk".equalsIgnoreCase(lang);

        android.widget.TextView tv = new android.widget.TextView(activity);
        tv.setText(ru ? "Нужен перезапуск для применения"
                : (uk ? "Потрібен перезапуск для застосування"
                : "Restart to apply changes"));
        tv.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 13.5f);
        tv.setTextColor(0xFFFFFFFF);
        tv.setMaxLines(2);
        android.widget.LinearLayout.LayoutParams tvLp = new android.widget.LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        row.addView(tv, tvLp);

        android.widget.TextView btnRestart = new android.widget.TextView(activity);
        btnRestart.setTag(RESTART_BTN_TAG);
        btnRestart.setText(ru ? "Перезапуск" : (uk ? "Перезапуск" : "Restart"));
        btnRestart.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 13f);
        btnRestart.setTypeface(null, android.graphics.Typeface.BOLD);
        int btnAccent = SBrowserXHooks.getUiAccentColor(activity);
        btnRestart.setTextColor(pickContrastTextColor(btnAccent));
        btnRestart.setPadding(Math.round(12 * d), Math.round(7 * d), Math.round(12 * d), Math.round(7 * d));
        android.graphics.drawable.GradientDrawable btnBg = new android.graphics.drawable.GradientDrawable();
        btnBg.setColor(btnAccent);
        btnBg.setCornerRadius(12 * d);
        btnRestart.setBackground(btnBg);
        btnRestart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                synchronized (sBaselineLock) {
                    sDirtyKeys.clear();
                    sHasBaseline = false;
                }
                sExplicitUiDirty = false;
                sPendingRestart = false;
                sBannerDismissed = false;
                SBrowserXWebRtcManager.restartBrowser(activity);
            }
        });
        android.widget.LinearLayout.LayoutParams btnLp = new android.widget.LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        btnLp.leftMargin = Math.round(8 * d);
        row.addView(btnRestart, btnLp);

        android.widget.TextView btnClose = new android.widget.TextView(activity);
        btnClose.setText("×");
        btnClose.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 20f);
        btnClose.setTextColor(0xFFCBD5E1);
        btnClose.setGravity(Gravity.CENTER);
        int closeSize = Math.round(32 * d);
        btnClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sBannerDismissed = true;
                row.setVisibility(View.GONE);
                if (row.getParent() instanceof ViewGroup) {
                    applyScrollBottomPadding((ViewGroup) row.getParent(), false, d);
                }
            }
        });
        android.widget.LinearLayout.LayoutParams closeLp = new android.widget.LinearLayout.LayoutParams(closeSize, closeSize);
        closeLp.leftMargin = Math.round(2 * d);
        row.addView(btnClose, closeLp);

        return row;
    }

    private static void updateRestartBannerVisibility(Activity activity, ViewGroup host) {
        View banner = host.findViewWithTag(BANNER_TAG);
        if (banner == null) return;
        boolean searchOpen = isNativeSearchVisible(activity);
        boolean show = sPendingRestart && !sBannerDismissed && !searchOpen;
        int want = show ? View.VISIBLE : View.GONE;
        if (banner.getVisibility() != want) {
            banner.setVisibility(want);
        }
        if (show) {
            bringOverlayToFrontIfNeeded(host, banner);
        }
        applyScrollBottomPadding(host, show, activity.getResources().getDisplayMetrics().density);
    }

    private static void bringOverlayToFrontIfNeeded(ViewGroup parent, View overlay) {
        if (parent == null || overlay == null) return;
        int count = parent.getChildCount();
        int idx = parent.indexOfChild(overlay);
        if (idx < 0 || idx == count - 1) return;
        for (int i = idx + 1; i < count; i++) {
            Object tag = parent.getChildAt(i).getTag();
            if (!BANNER_TAG.equals(tag) && !SEARCH_BTN_TAG.equals(tag)) {
                overlay.bringToFront();
                return;
            }
        }
    }

    private static void refreshAllBanners() {
        synchronized (sActiveBanners) {
            Iterator<WeakReference<View>> it = sActiveBanners.iterator();
            while (it.hasNext()) {
                View b = it.next().get();
                if (b == null) {
                    it.remove();
                    continue;
                }
                boolean show = sPendingRestart && !sBannerDismissed;
                View btnObj = b.findViewWithTag(RESTART_BTN_TAG);
                if (btnObj instanceof TextView) {
                    TextView btn = (TextView) btnObj;
                    int btnAccent = SBrowserXHooks.getUiAccentColor(b.getContext());
                    btn.setTextColor(pickContrastTextColor(btnAccent));
                    Drawable bg = btn.getBackground();
                    if (bg instanceof GradientDrawable) {
                        ((GradientDrawable) bg).setColor(btnAccent);
                    }
                }
                b.setVisibility(show ? View.VISIBLE : View.GONE);
                if (b.getParent() instanceof ViewGroup) {
                    ViewGroup parent = (ViewGroup) b.getParent();
                    if (show) {
                        bringOverlayToFrontIfNeeded(parent, b);
                    }
                    applyScrollBottomPadding(parent, show, b.getResources().getDisplayMetrics().density);
                }
            }
        }
    }

    private static final int TAG_BANNER_PAD_STATE = 0x53425814;

    private static void applyScrollBottomPadding(ViewGroup root, boolean bannerVisible, float d) {
        if (root == null) return;
        int extra = Math.round(88 * d);
        Boolean wantState = Boolean.valueOf(bannerVisible);
        for (int i = 0; i < root.getChildCount(); i++) {
            View child = root.getChildAt(i);
            if (child == null) continue;
            if (BANNER_TAG.equals(child.getTag())) continue;
            String cn = child.getClass().getName();
            if (child instanceof android.widget.ScrollView
                    || cn.contains("RecyclerView")
                    || cn.contains("NestedScrollView")) {
                // Only apply once per (view, bannerVisible) transition so we never fight
                // CustomizeToolsFragment/EditSearchEngineFragment.onOffsetChanged() and loop requestLayout().
                if (wantState.equals(child.getTag(TAG_BANNER_PAD_STATE))) {
                    continue;
                }
                child.setTag(TAG_BANNER_PAD_STATE, wantState);
                Object saved = child.getTag(TAG_ORIG_BOTTOM_PAD);
                int origPad;
                if (saved instanceof Integer) {
                    origPad = (Integer) saved;
                } else {
                    origPad = child.getPaddingBottom();
                    child.setTag(TAG_ORIG_BOTTOM_PAD, Integer.valueOf(origPad));
                }
                int targetPad = bannerVisible ? Math.max(origPad, origPad + extra) : origPad;
                if (child.getPaddingBottom() != targetPad) {
                    if (child instanceof ViewGroup && ((ViewGroup) child).getClipToPadding()) {
                        ((ViewGroup) child).setClipToPadding(false);
                    }
                    child.setPadding(child.getPaddingLeft(), child.getPaddingTop(), child.getPaddingRight(), targetPad);
                }
            } else if (child instanceof ViewGroup) {
                applyScrollBottomPadding((ViewGroup) child, bannerVisible, d);
            }
        }
    }

    private static boolean isNativeSearchVisible(Activity activity) {
        try {
            java.lang.reflect.Method m = activity.getClass().getMethod("isSearchVisible");
            Object res = m.invoke(activity);
            return Boolean.TRUE.equals(res);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void ensureAppBarSearchButton(final Activity activity, final ViewGroup host) {
        View existing = host.findViewWithTag(SEARCH_BTN_TAG);
        if (existing != null) return;
        float d = activity.getResources().getDisplayMetrics().density;
        int size = Math.round(44 * d);
        ImageView searchBtn = new ImageView(activity);
        searchBtn.setTag(SEARCH_BTN_TAG);
        searchBtn.setScaleType(ImageView.ScaleType.CENTER);
        searchBtn.setClickable(true);
        searchBtn.setFocusable(true);
        searchBtn.setContentDescription("Search settings");

        boolean night = false;
        try {
            night = SBrowserXHooks.isBrowserNightMode(activity);
        } catch (Throwable ignored) {}
        searchBtn.setImageDrawable(new MagnifierDrawable(d, night ? 0xFFF3F4F6 : 0xFF111827));

        android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();
        bg.setShape(android.graphics.drawable.GradientDrawable.OVAL);
        bg.setColor(0x00000000);
        android.graphics.drawable.RippleDrawable ripple = new android.graphics.drawable.RippleDrawable(
                android.content.res.ColorStateList.valueOf(night ? 0x33FFFFFF : 0x1F000000), bg, null);
        searchBtn.setBackground(ripple);

        searchBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    java.lang.reflect.Method m = activity.getClass().getMethod("onSearchSelected");
                    m.invoke(activity);
                } catch (Throwable t) {
                    Log.w(TAG, "onSearchSelected invoke failed", t);
                }
            }
        });

        int statusH = getStatusBarHeight(activity, d);
        android.widget.FrameLayout.LayoutParams lp = new android.widget.FrameLayout.LayoutParams(
                size, size, Gravity.TOP | Gravity.END);
        lp.topMargin = statusH + Math.round(8 * d);
        lp.setMarginEnd(Math.round(12 * d));
        searchBtn.setElevation(18 * d);
        searchBtn.setTranslationZ(18 * d);
        host.addView(searchBtn, lp);
    }

    private static boolean isOnMainSettingsRoot(Activity activity) {
        try {
            Object fm = activity.getClass().getMethod("getSupportFragmentManager").invoke(activity);
            if (fm == null) return true;
            Object count = fm.getClass().getMethod("getBackStackEntryCount").invoke(fm);
            if (count instanceof Integer && ((Integer) count) > 0) return false;
            return true;
        } catch (Throwable ignored) {
            return true;
        }
    }

    private static void syncSettingsSearchChrome(Activity activity, ViewGroup host) {
        try {
            boolean searchOpen = isNativeSearchVisible(activity);
            if (sSearchLaunchedFromHub) {
                if (searchOpen) {
                    sSearchWasVisibleForHub = true;
                } else if (sSearchWasVisibleForHub) {
                    sSearchLaunchedFromHub = false;
                    sSearchWasVisibleForHub = false;
                    if (isOnMainSettingsRoot(activity) && !activity.isFinishing() && !activity.isDestroyed()) {
                        activity.finish();
                        activity.overridePendingTransition(0, 0);
                        return;
                    }
                } else if (android.os.SystemClock.uptimeMillis() - sSearchFromHubTs > 2500L) {
                    sSearchLaunchedFromHub = false;
                }
            }
            View fab = findViewByClassName(activity.getWindow().getDecorView(),
                    "com.sec.android.app.sbrowser.settings.search.SettingsFabSearchView");
            if (fab != null) {
                if (!searchOpen) {
                    if (fab.getVisibility() != View.GONE) fab.setVisibility(View.GONE);
                } else {
                    if (fab.getVisibility() != View.VISIBLE) fab.setVisibility(View.VISIBLE);
                }
            }

            boolean attachedAsMenu = syncToolbarSearchMenuItem(activity, searchOpen);
            View searchBtn = host.findViewWithTag(SEARCH_BTN_TAG);
            if (attachedAsMenu) {
                if (searchBtn != null && searchBtn.getVisibility() != View.GONE) {
                    searchBtn.setVisibility(View.GONE);
                }
                return;
            }
            if (searchBtn == null) return;
            if (searchOpen) {
                searchBtn.setVisibility(View.GONE);
                return;
            }
            boolean clearRoom = positionSearchButtonInToolbar(activity, host, searchBtn);
            if (!clearRoom) {
                searchBtn.setVisibility(View.GONE);
                return;
            }
            searchBtn.setVisibility(View.VISIBLE);
            updateSearchButtonBackdrop(activity, host, searchBtn);
            bringOverlayToFrontIfNeeded(host, searchBtn);
        } catch (Throwable ignored) {}
    }

    private static boolean syncToolbarSearchMenuItem(final Activity activity, boolean searchOpen) {
        try {
            View toolbar = findViewByClassName(activity.getWindow().getDecorView(),
                    "androidx.appcompat.widget.Toolbar");
            if (toolbar == null || !toolbar.isShown()) return false;
            java.lang.reflect.Method getMenuM = toolbar.getClass().getMethod("getMenu");
            Object menuObj = getMenuM.invoke(toolbar);
            if (!(menuObj instanceof android.view.Menu)) return false;
            android.view.Menu menu = (android.view.Menu) menuObj;
            android.view.MenuItem existing = menu.findItem(SEARCH_MENU_ITEM_ID);
            if (searchOpen) {
                if (existing != null) existing.setVisible(false);
                return true;
            }
            boolean night = false;
            try { night = SBrowserXHooks.isBrowserNightMode(activity); } catch (Throwable ignored) {}
            float d = activity.getResources().getDisplayMetrics().density;
            if (existing == null) {
                existing = menu.add(0, SEARCH_MENU_ITEM_ID, 0, "Search");
                existing.setIcon(new MagnifierDrawable(d, night ? 0xFFF3F4F6 : 0xFF111827));
                existing.setShowAsAction(android.view.MenuItem.SHOW_AS_ACTION_ALWAYS);
                existing.setOnMenuItemClickListener(new android.view.MenuItem.OnMenuItemClickListener() {
                    @Override
                    public boolean onMenuItemClick(android.view.MenuItem item) {
                        try {
                            activity.getClass().getMethod("onSearchSelected").invoke(activity);
                        } catch (Throwable t) {
                            Log.w(TAG, "onSearchSelected invoke failed", t);
                        }
                        return true;
                    }
                });
            } else {
                existing.setVisible(true);
            }
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static View findToolbarNavButton(View toolbar) {
        if (!(toolbar instanceof ViewGroup)) return null;
        ViewGroup tb = (ViewGroup) toolbar;
        for (int i = 0; i < tb.getChildCount(); i++) {
            View c = tb.getChildAt(i);
            if (c instanceof android.widget.ImageButton && c.getVisibility() == View.VISIBLE && c.getWidth() > 0) {
                return c;
            }
        }
        return null;
    }

    private static boolean positionSearchButtonInToolbar(Activity activity, ViewGroup host, View searchBtn) {
        try {
            float d = activity.getResources().getDisplayMetrics().density;
            int size = Math.round(44 * d);
            View toolbar = findViewByClassName(activity.getWindow().getDecorView(),
                    "androidx.appcompat.widget.Toolbar");
            int targetTop = getStatusBarHeight(activity, d) + Math.round(6 * d);
            int targetEnd = Math.round(10 * d);

            if (toolbar != null && toolbar.getHeight() > 0 && toolbar.isShown()) {
                // Match exact height/width of native Back chevron circle if present
                View navBtn = findToolbarNavButton(toolbar);
                if (navBtn != null && navBtn.getWidth() >= Math.round(36 * d) && navBtn.getWidth() <= Math.round(54 * d)) {
                    size = navBtn.getWidth();
                }

                int[] hostLoc = new int[2];
                int[] tbLoc = new int[2];
                host.getLocationInWindow(hostLoc);
                toolbar.getLocationInWindow(tbLoc);
                if (navBtn != null) {
                    int[] navLoc = new int[2];
                    navBtn.getLocationInWindow(navLoc);
                    targetTop = (navLoc[1] - hostLoc[1]) + (navBtn.getHeight() - size) / 2;
                } else {
                    targetTop = (tbLoc[1] - hostLoc[1]) + (toolbar.getHeight() - size) / 2;
                }

                int hostLeft = hostLoc[0];
                int hostRight = hostLeft + host.getWidth();
                int hostWidth = host.getWidth();
                int leftmostRightEdge = hostRight - Math.round(10 * d);
                int menuItemCount = 0;

                if (toolbar instanceof ViewGroup) {
                    ViewGroup tb = (ViewGroup) toolbar;
                    for (int i = 0; i < tb.getChildCount(); i++) {
                        View child = tb.getChildAt(i);
                        if (child.getVisibility() != View.VISIBLE || child.getWidth() <= 0) continue;
                        String cn = child.getClass().getName();
                        int[] cLoc = new int[2];
                        child.getLocationInWindow(cLoc);
                        if (cn.contains("ActionMenuView") && child instanceof ViewGroup) {
                            ViewGroup menu = (ViewGroup) child;
                            for (int j = 0; j < menu.getChildCount(); j++) {
                                View item = menu.getChildAt(j);
                                if (item.getVisibility() != View.VISIBLE || item.getWidth() <= 0) continue;
                                menuItemCount++;
                                int[] iLoc = new int[2];
                                item.getLocationInWindow(iLoc);
                                leftmostRightEdge = Math.min(leftmostRightEdge, iLoc[0] - Math.round(6 * d));
                            }
                        } else if (child != navBtn && cLoc[0] > hostLeft + hostWidth / 2) {
                            menuItemCount++;
                            leftmostRightEdge = Math.min(leftmostRightEdge, cLoc[0] - Math.round(6 * d));
                        }
                    }
                }

                // Only hide search icon when right-side action buttons crowd the toolbar (e.g. Reset + Add)
                if (menuItemCount >= 2 && (leftmostRightEdge - size) < hostLeft + Math.round(hostWidth * 0.42f)) {
                    return false;
                }
                targetEnd = Math.max(Math.round(10 * d), hostRight - leftmostRightEdge);
            }

            if (searchBtn.getLayoutParams() instanceof android.widget.FrameLayout.LayoutParams) {
                android.widget.FrameLayout.LayoutParams lp = (android.widget.FrameLayout.LayoutParams) searchBtn.getLayoutParams();
                if (lp.width != size || lp.height != size || lp.topMargin != targetTop || lp.getMarginEnd() != targetEnd) {
                    lp.width = size;
                    lp.height = size;
                    lp.topMargin = targetTop;
                    lp.setMarginEnd(targetEnd);
                    searchBtn.setLayoutParams(lp);
                }
            }
            return true;
        } catch (Throwable ignored) {
            return true;
        }
    }

    private static void ensureEditSearchEnginePaddingSafe(Activity activity) {
        if (activity == null) return;
        try {
            Object fm = activity.getClass().getMethod("getSupportFragmentManager").invoke(activity);
            scanFragmentManagerForEditSe(fm, 0);
        } catch (Throwable ignored) {}
    }

    private static void scanFragmentManagerForEditSe(Object fm, int depth) {
        if (fm == null || depth > 4) return;
        try {
            Object fragsObj = fm.getClass().getMethod("getFragments").invoke(fm);
            if (!(fragsObj instanceof java.util.List)) return;
            java.util.List<?> frags = (java.util.List<?>) fragsObj;
            for (Object frag : frags) {
                if (frag == null) continue;
                String cn = frag.getClass().getName();
                if (cn.endsWith(".EditSearchEngineFragment")) {
                    SBrowserXHooks.ensureEditSearchEngineBottomPadding(frag);
                }
                try {
                    Object cfm = frag.getClass().getMethod("getChildFragmentManager").invoke(frag);
                    if (cfm != null && cfm != fm) {
                        scanFragmentManagerForEditSe(cfm, depth + 1);
                    }
                } catch (Throwable ignored) {}
            }
        } catch (Throwable ignored) {}
    }

    private static boolean hasToolbarTextUnderButton(View toolbar, int btnLeft, int btnTop, int btnRight, int btnBottom, float d) {
        if (!(toolbar instanceof ViewGroup) || toolbar.getVisibility() != View.VISIBLE) return false;
        int pad = Math.round(2 * d);
        ViewGroup tb = (ViewGroup) toolbar;
        for (int i = 0; i < tb.getChildCount(); i++) {
            View child = tb.getChildAt(i);
            if (child == null || child.getVisibility() != View.VISIBLE) continue;
            if (child instanceof android.widget.TextView) {
                android.widget.TextView tv = (android.widget.TextView) child;
                CharSequence cs = tv.getText();
                if (cs == null || cs.length() == 0) continue;
                if (tv.getAlpha() < 0.08f) continue;
                float textW = tv.getPaint() != null ? tv.getPaint().measureText(cs, 0, cs.length()) : tv.getWidth();
                int[] loc = new int[2];
                tv.getLocationInWindow(loc);
                int tLeft = loc[0] + tv.getPaddingLeft();
                int tRight = Math.min(loc[0] + tv.getWidth() - tv.getPaddingRight(), tLeft + Math.round(textW));
                int tTop = loc[1] + tv.getPaddingTop();
                int tBottom = loc[1] + tv.getHeight() - tv.getPaddingBottom();
                if (tRight > btnLeft + pad && tLeft < btnRight - pad && tBottom > btnTop + pad && tTop < btnBottom - pad) {
                    return true;
                }
            } else if (child instanceof ViewGroup && !child.getClass().getName().contains("ActionMenuView")) {
                if (hasToolbarTextUnderButton(child, btnLeft, btnTop, btnRight, btnBottom, d)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean hasContentUnderSearchButton(View root, int btnLeft, int btnTop, int btnRight, int btnBottom, float d) {
        if (root == null || root.getVisibility() != View.VISIBLE) return false;
        String cn = root.getClass().getName();
        if (cn.contains("androidx.appcompat.widget.Toolbar")) {
            if (hasToolbarTextUnderButton(root, btnLeft, btnTop, btnRight, btnBottom, d)) {
                return true;
            }
            return false;
        }
        if (cn.contains("RecyclerView") || cn.contains("NestedScrollView") || root instanceof android.widget.ScrollView) {
            try {
                if (!root.canScrollVertically(-1)) return false;
                if (root instanceof ViewGroup) {
                    ViewGroup list = (ViewGroup) root;
                    for (int i = 0; i < list.getChildCount(); i++) {
                        View item = list.getChildAt(i);
                        if (item == null || item.getVisibility() != View.VISIBLE || item.getHeight() <= 0) continue;
                        int[] loc = new int[2];
                        item.getLocationInWindow(loc);
                        int itemLeft = loc[0];
                        int itemRight = itemLeft + item.getWidth();
                        int itemTop = loc[1];
                        int itemBottom = itemTop + item.getHeight();
                        if (itemRight > btnLeft + Math.round(4 * d)
                                && itemLeft < btnRight - Math.round(4 * d)
                                && itemTop < btnBottom - Math.round(4 * d)
                                && itemBottom > btnTop + Math.round(4 * d)) {
                            return true;
                        }
                    }
                }
            } catch (Throwable ignored) {}
            return false;
        }
        if (root instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) root;
            for (int i = 0; i < vg.getChildCount(); i++) {
                if (hasContentUnderSearchButton(vg.getChildAt(i), btnLeft, btnTop, btnRight, btnBottom, d)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static void updateSearchButtonBackdrop(Activity activity, ViewGroup host, View searchBtn) {
        try {
            float d = activity.getResources().getDisplayMetrics().density;
            int[] btnLoc = new int[2];
            searchBtn.getLocationInWindow(btnLoc);
            int btnLeft = btnLoc[0];
            int btnTop = btnLoc[1];
            int btnRight = btnLeft + searchBtn.getWidth();
            int btnBottom = btnTop + searchBtn.getHeight();
            boolean scrolled = searchBtn.getWidth() > 0 && searchBtn.getHeight() > 0
                    && hasContentUnderSearchButton(host, btnLeft, btnTop, btnRight, btnBottom, d);
            boolean night = false;
            try {
                night = SBrowserXHooks.isBrowserNightMode(activity);
            } catch (Throwable ignored) {}

            Object prev = searchBtn.getTag(0x53425809);
            boolean prevVal = Boolean.TRUE.equals(prev);
            if (prev != null && prevVal == scrolled) return;
            searchBtn.setTag(0x53425809, Boolean.valueOf(scrolled));

            android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();
            bg.setShape(android.graphics.drawable.GradientDrawable.OVAL);
            if (scrolled) {
                // Match One UI 8 adaptive circular backdrop around the Back chevron (90256.jpg)
                bg.setColor(night ? 0xE03A3A3E : 0xEBFFFFFF);
                bg.setStroke(Math.max(1, Math.round(1.0f * d)), night ? 0x3DFFFFFF : 0x1F000000);
                searchBtn.setElevation(20 * d);
            } else {
                bg.setColor(0x00000000);
                searchBtn.setElevation(18 * d);
            }
            android.graphics.drawable.RippleDrawable ripple = new android.graphics.drawable.RippleDrawable(
                    android.content.res.ColorStateList.valueOf(night ? 0x33FFFFFF : 0x1F000000), bg, null);
            searchBtn.setBackground(ripple);
        } catch (Throwable ignored) {}
    }

    private static View findViewByClassName(View root, String className) {
        if (root == null) return null;
        if (className.equals(root.getClass().getName())) return root;
        if (root instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) root;
            for (int i = 0; i < vg.getChildCount(); i++) {
                View found = findViewByClassName(vg.getChildAt(i), className);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static final class MagnifierDrawable extends android.graphics.drawable.Drawable {
        private final float mDensity;
        private final android.graphics.Paint mPaint;

        MagnifierDrawable(float density, int color) {
            mDensity = density;
            mPaint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
            mPaint.setStyle(android.graphics.Paint.Style.STROKE);
            mPaint.setStrokeCap(android.graphics.Paint.Cap.ROUND);
            mPaint.setStrokeWidth(2.0f * density);
            mPaint.setColor(color);
        }

        @Override
        public void draw(android.graphics.Canvas canvas) {
            android.graphics.Rect b = getBounds();
            float cx = b.exactCenterX() - 1.5f * mDensity;
            float cy = b.exactCenterY() - 1.5f * mDensity;
            float r = 7.0f * mDensity;
            canvas.drawCircle(cx, cy, r, mPaint);
            float hs = 0.707f * r;
            float ex = cx + hs + 4.8f * mDensity;
            float ey = cy + hs + 4.8f * mDensity;
            canvas.drawLine(cx + hs, cy + hs, ex, ey, mPaint);
        }

        @Override public void setAlpha(int alpha) { mPaint.setAlpha(alpha); }
        @Override public void setColorFilter(android.graphics.ColorFilter cf) { mPaint.setColorFilter(cf); }
        @Override public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
        @Override public int getIntrinsicWidth() { return Math.round(24 * mDensity); }
        @Override public int getIntrinsicHeight() { return Math.round(24 * mDensity); }
    }

    private static int getStatusBarHeight(Activity activity, float d) {
        int statusH = 0;
        try {
            int resId = activity.getResources().getIdentifier("status_bar_height", "dimen", "android");
            if (resId > 0) statusH = activity.getResources().getDimensionPixelSize(resId);
        } catch (Throwable ignored) {}
        return statusH > 0 ? statusH : Math.round(28 * d);
    }

    private static int getNavBarHeight(Activity activity, float d) {
        int navH = 0;
        try {
            int resId = activity.getResources().getIdentifier("navigation_bar_height", "dimen", "android");
            if (resId > 0) navH = activity.getResources().getDimensionPixelSize(resId);
        } catch (Throwable ignored) {}
        return navH > 0 ? navH : Math.round(48 * d);
    }

    private static void collectToolbarObstacles(
            View view, View ignoreBtn, int screenW, int bandTop, int bandBottom, int maxBtnH, List<Rect> out) {
        if (view == null || view == ignoreBtn || view.getVisibility() != View.VISIBLE || view.getAlpha() < 0.05f) {
            return;
        }
        int w = view.getWidth();
        int h = view.getHeight();
        if (w <= 0 || h <= 0) return;

        int[] loc = new int[2];
        view.getLocationOnScreen(loc);
        int left = loc[0];
        int top = loc[1];
        int right = left + w;
        int bottom = top + h;

        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            // Capture clickable pill containers (e.g. Done / Reset buttons) in the toolbar band
            if (view.isClickable()
                    && w <= (int) (screenW * 0.45f)
                    && h <= maxBtnH
                    && top < bandBottom
                    && bottom > bandTop) {
                out.add(new Rect(left, top, right, bottom));
            }
            for (int i = 0; i < vg.getChildCount(); i++) {
                collectToolbarObstacles(vg.getChildAt(i), ignoreBtn, screenW, bandTop, bandBottom, maxBtnH, out);
            }
            return;
        }

        // Leaf view inside the top toolbar band (ignore wide CollapsingToolbar expanded titles)
        if (top >= bandBottom || bottom <= bandTop || w > (int) (screenW * 0.45f) || h > maxBtnH) {
            return;
        }
        boolean hasVisibleContent = false;
        if (view instanceof TextView) {
            TextView tv = (TextView) view;
            CharSequence txt = tv.getText();
            if (txt != null && txt.length() > 0) {
                hasVisibleContent = true;
            } else {
                Drawable[] cds = tv.getCompoundDrawables();
                for (Drawable cd : cds) {
                    if (cd != null) {
                        hasVisibleContent = true;
                        break;
                    }
                }
            }
        } else if (view instanceof ImageView) {
            hasVisibleContent = ((ImageView) view).getDrawable() != null;
        } else if (view.isClickable()) {
            hasVisibleContent = true;
        }

        if (hasVisibleContent) {
            out.add(new Rect(left, top, right, bottom));
        }
    }

    private static void updateButtonPosition(Activity activity, ImageView btn) {
        if (activity == null || btn == null || activity.isFinishing() || activity.isDestroyed()) return;
        try {
            android.view.Window win = activity.getWindow();
            if (win == null) return;
            View decor = win.getDecorView();
            int screenW = decor.getWidth();
            int screenH = decor.getHeight();
            if (screenW <= 0 || screenH <= 0) return;

            float d = activity.getResources().getDisplayMetrics().density;
            int size = Math.round(40 * d);
            int statusH = getStatusBarHeight(activity, d);
            int navH = getNavBarHeight(activity, d);
            int defaultEnd = Math.round(14 * d);
            int defaultTop = statusH + Math.round(8 * d);
            int pad = Math.round(4 * d);
            int gap = Math.round(8 * d);

            int defLeft = screenW - defaultEnd - size;
            int defRight = screenW - defaultEnd;
            int defBottom = defaultTop + size;

            List<Rect> obstacles = new ArrayList<>();
            collectToolbarObstacles(
                    decor,
                    btn,
                    screenW,
                    statusH,
                    statusH + Math.round(80 * d),
                    Math.round(72 * d),
                    obstacles);

            Rect defPadded = new Rect(defLeft - pad, defaultTop - pad, defRight + pad, defBottom + pad);
            boolean collidesDefault = false;
            int minObsLeft = defLeft;
            for (Rect obs : obstacles) {
                if (Rect.intersects(defPadded, obs)) {
                    collidesDefault = true;
                    if (obs.left < minObsLeft) minObsLeft = obs.left;
                }
            }

            int targetGravity = Gravity.TOP | Gravity.END;
            int targetTop = defaultTop;
            int targetBottom = 0;
            int targetEnd = defaultEnd;
            boolean targetFloatingBottom = false;

            if (collidesDefault) {
                // Expand past any adjacent right-side action buttons in the toolbar
                boolean expanded = true;
                while (expanded) {
                    expanded = false;
                    int candRight = minObsLeft - gap;
                    int candLeft = candRight - size;
                    Rect candPadded = new Rect(candLeft - pad, defaultTop - pad, candRight + pad, defBottom + pad);
                    for (Rect obs : obstacles) {
                        if (obs.centerX() > screenW * 0.55f && Rect.intersects(candPadded, obs) && obs.left < minObsLeft) {
                            minObsLeft = obs.left;
                            expanded = true;
                        }
                    }
                }

                int candRight = minObsLeft - gap;
                int candLeft = candRight - size;
                Rect candPadded = new Rect(candLeft - pad, defaultTop - pad, candRight + pad, defBottom + pad);
                boolean shiftLeftClear = candLeft >= Math.round(16 * d);
                if (shiftLeftClear) {
                    for (Rect obs : obstacles) {
                        if (Rect.intersects(candPadded, obs)) {
                            shiftLeftClear = false;
                            break;
                        }
                    }
                }

                if (shiftLeftClear) {
                    targetGravity = Gravity.TOP | Gravity.END;
                    targetTop = defaultTop;
                    targetBottom = 0;
                    targetEnd = screenW - candRight;
                    targetFloatingBottom = false;
                } else {
                    // Top bar is full (e.g. Reset + Add buttons): place above bottom-right Search FAB
                    targetGravity = Gravity.BOTTOM | Gravity.END;
                    targetTop = 0;
                    targetBottom = navH + Math.round(86 * d);
                    targetEnd = Math.round(18 * d);
                    targetFloatingBottom = true;
                }
            }

            ViewGroup.LayoutParams rawLp = btn.getLayoutParams();
            if (rawLp instanceof android.widget.FrameLayout.LayoutParams) {
                android.widget.FrameLayout.LayoutParams lp = (android.widget.FrameLayout.LayoutParams) rawLp;
                boolean layoutChanged = lp.gravity != targetGravity
                        || lp.topMargin != targetTop
                        || lp.bottomMargin != targetBottom
                        || lp.getMarginEnd() != targetEnd;
                boolean prevFloating = Boolean.TRUE.equals(btn.getTag(TAG_FLOATING_BOTTOM));
                if (layoutChanged) {
                    lp.gravity = targetGravity;
                    lp.topMargin = targetTop;
                    lp.bottomMargin = targetBottom;
                    lp.setMarginEnd(targetEnd);
                    btn.setLayoutParams(lp);
                }
                if (prevFloating != targetFloatingBottom) {
                    btn.setTag(TAG_FLOATING_BOTTOM, targetFloatingBottom);
                    applyButtonVisualState(btn, activity, false);
                }
            }
        } catch (Throwable ignored) {}
    }

    private static void registerLayoutCollisionWatcher(final Activity activity, final ImageView btn) {
        try {
            if (Boolean.TRUE.equals(btn.getTag(TAG_WATCHER_ATTACHED))) return;
            btn.setTag(TAG_WATCHER_ATTACHED, Boolean.TRUE);
            final View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
            if (decor != null) {
                decor.getViewTreeObserver().addOnGlobalLayoutListener(new android.view.ViewTreeObserver.OnGlobalLayoutListener() {
                    @Override
                    public void onGlobalLayout() {
                        if (activity.isFinishing() || activity.isDestroyed()) return;
                        updateButtonPosition(activity, btn);
                    }
                });
            }
        } catch (Throwable ignored) {}
    }

    /** Attaches the same circular Restart button to the right end of any SBrowserX custom header row. */
    public static android.graphics.drawable.Drawable createMagnifierDrawable(float density, int color) {
        return new MagnifierDrawable(density, color);
    }

    public static void syncRestartBannerOnly(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        sMain.post(new Runnable() {
            @Override
            public void run() {
                try {
                    View contentObj = activity.findViewById(android.R.id.content);
                    if (contentObj instanceof ViewGroup) {
                        ensureRestartBanner(activity, (ViewGroup) contentObj);
                    }
                } catch (Throwable ignored) {}
            }
        });
    }

    public static void attachToCustomHeader(Activity activity, LinearLayout header, boolean night) {
        if (activity == null || header == null) return;
        try {
            View existing = header.findViewWithTag(BTN_TAG);
            if (existing != null) {
                header.removeView(existing);
            }
            syncRestartBannerOnly(activity);
        } catch (Throwable ignored) {}
    }

    private static ImageView buildRestartImageView(final Activity activity) {
        ImageView btn = new ImageView(activity);
        btn.setTag(BTN_TAG);
        btn.setScaleType(ImageView.ScaleType.CENTER);
        btn.setClickable(true);
        btn.setFocusable(true);
        btn.setContentDescription(SBrowserXStrings.get(SBrowserXStrings.BTN_RESTART));
        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sPendingRestart = false;
                SBrowserXWebRtcManager.restartBrowser(activity);
            }
        });
        return btn;
    }

    private static void registerButton(ImageView btn) {
        synchronized (sActiveButtons) {
            Iterator<WeakReference<ImageView>> it = sActiveButtons.iterator();
            while (it.hasNext()) {
                ImageView cur = it.next().get();
                if (cur == null) {
                    it.remove();
                } else if (cur == btn) {
                    return;
                }
            }
            sActiveButtons.add(new WeakReference<>(btn));
        }
    }

    private static void refreshAllButtons(boolean animate) {
        synchronized (sActiveButtons) {
            Iterator<WeakReference<ImageView>> it = sActiveButtons.iterator();
            while (it.hasNext()) {
                ImageView btn = it.next().get();
                if (btn == null) {
                    it.remove();
                    continue;
                }
                Context ctx = btn.getContext();
                applyButtonVisualState(btn, ctx, animate);
            }
        }
    }

    private static void applyButtonVisualState(final ImageView btn, Context ctx, boolean animate) {
        if (btn == null || ctx == null) return;
        try {
            boolean night = SBrowserXHooks.isBrowserNightMode(ctx);
            boolean dirty = sPendingRestart;
            boolean floatingBottom = Boolean.TRUE.equals(btn.getTag(TAG_FLOATING_BOTTOM));
            float d = ctx.getResources().getDisplayMetrics().density;

            int iconColor;
            if (dirty) {
                iconColor = night ? 0xFF4C9BFF : 0xFF2563EB;
            } else {
                iconColor = night ? 0x99FFFFFF : 0x8A000000;
            }

            btn.setImageDrawable(new CircularRestartDrawable(d, iconColor, dirty));

            if (dirty) {
                GradientDrawable pill = new GradientDrawable();
                pill.setShape(GradientDrawable.OVAL);
                if (floatingBottom) {
                    pill.setColor(night ? 0xEB1E293B : 0xF5EFF6FF);
                    pill.setStroke(Math.round(1 * d), night ? 0x554C9BFF : 0x442563EB);
                } else {
                    pill.setColor(night ? 0x2B4C9BFF : 0x222563EB);
                }
                btn.setBackground(pill);
            } else if (floatingBottom) {
                GradientDrawable pill = new GradientDrawable();
                pill.setShape(GradientDrawable.OVAL);
                pill.setColor(night ? 0xE6222226 : 0xF2FFFFFF);
                pill.setStroke(Math.round(1 * d), night ? 0x28FFFFFF : 0x1F000000);
                btn.setBackground(pill);
            } else {
                GradientDrawable pill = new GradientDrawable();
                pill.setShape(GradientDrawable.OVAL);
                pill.setColor(night ? 0x26FFFFFF : 0x14000000);
                btn.setBackground(pill);
            }

            if (animate && dirty) {
                btn.animate().cancel();
                btn.setScaleX(0.92f);
                btn.setScaleY(0.92f);
                btn.animate()
                        .scaleX(1.16f)
                        .scaleY(1.16f)
                        .setDuration(140L)
                        .withEndAction(new Runnable() {
                            @Override
                            public void run() {
                                btn.animate().scaleX(1f).scaleY(1f).setDuration(140L).start();
                            }
                        })
                        .start();
            }
        } catch (Throwable ignored) {}
    }

    /** Crisp One UI-style circular restart arrow (↻) drawn natively on Canvas. */
    private static final class CircularRestartDrawable extends Drawable {
        private final float mDensity;
        private final boolean mEmphasized;
        private final Paint mStrokePaint;
        private final Paint mFillPaint;
        private final Paint mDotPaint;

        CircularRestartDrawable(float density, int color, boolean emphasized) {
            mDensity = density;
            mEmphasized = emphasized;
            mStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            mStrokePaint.setStyle(Paint.Style.STROKE);
            mStrokePaint.setStrokeWidth((emphasized ? 2.25f : 1.9f) * density);
            mStrokePaint.setStrokeCap(Paint.Cap.ROUND);
            mStrokePaint.setStrokeJoin(Paint.Join.ROUND);
            mStrokePaint.setColor(color);

            mFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            mFillPaint.setStyle(Paint.Style.FILL);
            mFillPaint.setColor(color);

            mDotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            mDotPaint.setStyle(Paint.Style.FILL);
            mDotPaint.setColor(0xFFFF7A00);
        }

        @Override
        public int getIntrinsicWidth() {
            return Math.round(22 * mDensity);
        }

        @Override
        public int getIntrinsicHeight() {
            return Math.round(22 * mDensity);
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            float cx = b.exactCenterX();
            float cy = b.exactCenterY();
            float r = Math.min(b.width(), b.height()) * 0.36f;

            RectF arc = new RectF(cx - r, cy - r, cx + r, cy + r);
            // Clockwise 285-degree arc ending near 1:30 o'clock (-50 deg)
            canvas.drawArc(arc, 25f, 285f, false, mStrokePaint);

            // Clean triangular arrowhead at the end of the arc (-50 degrees)
            double endRad = Math.toRadians(-50.0);
            float tipX = (float) (cx + r * Math.cos(endRad));
            float tipY = (float) (cy + r * Math.sin(endRad));
            float headLen = 4.6f * mDensity;

            // Tangent direction for clockwise arc at -50 deg is +40 deg
            double tangRad = Math.toRadians(40.0);
            float backX = (float) (tipX - headLen * Math.cos(tangRad));
            float backY = (float) (tipY - headLen * Math.sin(tangRad));

            float perpX = (float) (-Math.sin(tangRad) * headLen * 0.62f);
            float perpY = (float) (Math.cos(tangRad) * headLen * 0.62f);

            Path head = new Path();
            head.moveTo(tipX + (float) (1.2f * mDensity * Math.cos(tangRad)),
                    tipY + (float) (1.2f * mDensity * Math.sin(tangRad)));
            head.lineTo(backX + perpX, backY + perpY);
            head.lineTo(backX - perpX, backY - perpY);
            head.close();
            canvas.drawPath(head, mFillPaint);

            if (mEmphasized) {
                canvas.drawCircle(cx, cy, 2.6f * mDensity, mDotPaint);
            }
        }

        @Override
        public void setAlpha(int alpha) {
            mStrokePaint.setAlpha(alpha);
            mFillPaint.setAlpha(alpha);
            mDotPaint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            mStrokePaint.setColorFilter(colorFilter);
            mFillPaint.setColorFilter(colorFilter);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
