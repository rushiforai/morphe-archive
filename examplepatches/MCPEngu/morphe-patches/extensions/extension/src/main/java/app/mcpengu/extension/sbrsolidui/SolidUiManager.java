package app.mcpengu.extension.sbrsolidui;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import com.sec.android.app.sbrowser.common.settings.PreferenceFragmentCustom;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Runtime state and hooks for the "Remove address bar and tabs blur" patch.
 */
public final class SolidUiManager {
    public static final String TAG = "app.mcpengu.sbr.SolidUI";
    private static final String PREFS_NAME = "ss_solid_ui_prefs";
    public static final String KEY_SOLID_ADDRESS_BAR = "pref_ss_solid_address_bar";
    public static final String KEY_SOLID_TABS = "pref_ss_solid_tabs";

    private static volatile Boolean sSolidAddressBar;
    private static volatile Boolean sSolidTabs;
    private static volatile Context sAppContext;
    private static volatile boolean sTabsDirty;
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final Object MISSING = new Object();
    private static final ConcurrentHashMap<String, Object> METHOD_CACHE = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, Object> FIELD_CACHE = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, Integer> RES_ID_CACHE = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Class<?>, Object> DISABLE_BLUR_CACHE = new ConcurrentHashMap<>();
    private static volatile Method sCompactLayoutMethod;
    private static volatile Method sDeviceFeatGetInstance;
    private static volatile Method sToolbarBlurSupported;
    private static volatile Method sSetCompactModeEnabled;
    private static volatile Method sGetRunningActivities;

    private SolidUiManager() {
    }

    public static void log(String msg) {
        Log.i(TAG, msg);
    }

    private static Context resolveAppContext() {
        Context cached = sAppContext;
        if (cached != null) return cached;
        try {
            Class<?> appStatusCls = Class.forName(
                    sbrowserBasePackage() + ".common.application.ApplicationStatus");
            Object res = appStatusCls.getMethod("getApplicationContext").invoke(null);
            if (res instanceof Context) {
                sAppContext = ((Context) res).getApplicationContext();
                return sAppContext;
            }
        } catch (Throwable ignored) {
        }
        try {
            Class<?> atCls = Class.forName("android.app.ActivityThread");
            Object app = atCls.getMethod("currentApplication").invoke(null);
            if (app instanceof Context) {
                sAppContext = ((Context) app).getApplicationContext();
                return sAppContext;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static void cacheContext(Context ctx) {
        if (ctx != null && sAppContext == null) {
            Context app = ctx.getApplicationContext();
            sAppContext = app != null ? app : ctx;
        }
    }

    public static boolean isSolidAddressBarEnabled() {
        Boolean cached = sSolidAddressBar;
        if (cached != null) return cached;
        Context ctx = resolveAppContext();
        if (ctx == null) return false;
        boolean val = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getBoolean(KEY_SOLID_ADDRESS_BAR, false);
        sSolidAddressBar = val;
        return val;
    }

    public static boolean isSolidTabsEnabled() {
        Boolean cached = sSolidTabs;
        if (cached != null) return cached;
        Context ctx = resolveAppContext();
        if (ctx == null) return false;
        boolean val = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getBoolean(KEY_SOLID_TABS, false);
        sSolidTabs = val;
        return val;
    }

    public static void setSolidAddressBarEnabled(Context ctx, boolean enabled) {
        cacheContext(ctx);
        sSolidAddressBar = enabled;
        Context target = ctx != null ? ctx : resolveAppContext();
        if (target != null) {
            SharedPreferences prefs = target.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            prefs.edit().putBoolean(KEY_SOLID_ADDRESS_BAR, enabled).apply();
        }
        log("setSolidAddressBarEnabled=" + enabled);
    }

    public static void setSolidTabsEnabled(Context ctx, boolean enabled) {
        cacheContext(ctx);
        sSolidTabs = enabled;
        sTabsDirty = true;
        Context target = ctx != null ? ctx : resolveAppContext();
        if (target != null) {
            SharedPreferences prefs = target.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            prefs.edit().putBoolean(KEY_SOLID_TABS, enabled).apply();
        }
        log("setSolidTabsEnabled=" + enabled);
    }

    public static void applyAddressBarChangeLive(Context ctx) {
        cacheContext(ctx);
        Context appCtx = ctx != null ? ctx.getApplicationContext() : resolveAppContext();
        if (appCtx == null) appCtx = ctx;
        try {
            boolean compact = false;
            try {
                Method m = sCompactLayoutMethod;
                if (m == null) {
                    Class<?> layoutUtilCls = Class.forName(
                            sbrowserBasePackage() + ".common.device.DeviceLayoutUtil");
                    m = layoutUtilCls.getMethod("isCompactLayoutType", Context.class);
                    sCompactLayoutMethod = m;
                }
                compact = Boolean.TRUE.equals(m.invoke(null, appCtx));
            } catch (Throwable ignored) {
            }
            boolean blurSupported = false;
            try {
                Method getInst = sDeviceFeatGetInstance;
                Method isBlur = sToolbarBlurSupported;
                if (getInst == null || isBlur == null) {
                    Class<?> featCls = Class.forName(
                            sbrowserBasePackage() + ".common.device.DeviceFeatureUtils");
                    getInst = featCls.getMethod("getInstance");
                    isBlur = featCls.getMethod("isToolbarBlurSupported");
                    sDeviceFeatGetInstance = getInst;
                    sToolbarBlurSupported = isBlur;
                }
                Object inst = getInst.invoke(null);
                blurSupported = Boolean.TRUE.equals(isBlur.invoke(inst));
            } catch (Throwable ignored) {
            }
            Method setCompact = sSetCompactModeEnabled;
            if (setCompact == null) {
                Class<?> bridgeCls = Class.forName("com.sec.terrace.browser.prefs.TerracePrefServiceBridge");
                setCompact = bridgeCls.getMethod("setCompactModeEnabled", boolean.class);
                sSetCompactModeEnabled = setCompact;
            }
            setCompact.invoke(null, compact || blurSupported);
        } catch (Throwable t) {
            log("applyAddressBarChangeLive setCompactModeEnabled failed: " + t);
        }

        try {
            Method getRunning = sGetRunningActivities;
            if (getRunning == null) {
                Class<?> tasCls = Class.forName("com.sec.terrace.TerraceApplicationStatus");
                getRunning = tasCls.getMethod("getRunningActivities");
                sGetRunningActivities = getRunning;
            }
            Object listObj = getRunning.invoke(null);
            if (listObj instanceof List<?>) {
                for (Object item : (List<?>) listObj) {
                    if (item instanceof Activity) {
                        final Activity act = (Activity) item;
                        if (act.getClass().getName().endsWith(".SBrowserMainActivity")
                                && !act.isFinishing()
                                && !act.isDestroyed()) {
                            log("scheduling recreate on " + act.getClass().getSimpleName());
                            MAIN_HANDLER.post(() -> {
                                if (!act.isFinishing() && !act.isDestroyed()) {
                                    act.recreate();
                                }
                            });
                        }
                    }
                }
            }
        } catch (Throwable t) {
            log("applyAddressBarChangeLive recreate failed: " + t);
        }
    }

    public static void onToggleHideToolbarMode(Object hideToolbarManager) {
        if (!isSolidAddressBarEnabled() || hideToolbarManager == null) return;
        try {
            Object delegate = getFieldValue(hideToolbarManager, "mDelegate");
            if (delegate == null) return;
            Object tab = invokeNoArg(delegate, "getCurrentVisibleTab");
            if (tab != null) {
                disableCompositorBlurOnTab(tab);
            }
        } catch (Throwable t) {
            log("onToggleHideToolbarMode failed: " + t);
        }
    }

    private static volatile Enum<?> sTopLayer;
    private static volatile Enum<?> sBottomLayer;
    private static volatile Method sClearBlurEffect;

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void disableCompositorBlurOnTab(Object tab) {
        try {
            Enum<?> topLayer = sTopLayer;
            Enum<?> bottomLayer = sBottomLayer;
            if (topLayer == null || bottomLayer == null) {
                Class<? extends Enum> layerCls = (Class<? extends Enum>) Class.forName(
                        "com.sec.terrace.content.browser.TerraceBitmapLayer$BitmapLayer");
                topLayer = Enum.valueOf(layerCls, "BITMAP_LAYER_TOPBAR");
                bottomLayer = Enum.valueOf(layerCls, "BITMAP_LAYER_BOTTOMBAR");
                sTopLayer = topLayer;
                sBottomLayer = bottomLayer;
            }
            Class<?> tabCls = tab.getClass();
            Object cached = DISABLE_BLUR_CACHE.get(tabCls);
            if (cached == null) {
                Method m = findMethodUncached(tabCls, "disableBlurEffectOnToolbar", topLayer.getDeclaringClass());
                cached = m != null ? m : MISSING;
                DISABLE_BLUR_CACHE.putIfAbsent(tabCls, cached);
            }
            if (cached != MISSING) {
                Method disableMethod = (Method) cached;
                disableMethod.invoke(tab, topLayer);
                disableMethod.invoke(tab, bottomLayer);
            }
        } catch (Throwable t) {
            log("disableCompositorBlurOnTab failed: " + t);
        }
    }

    public static boolean applySolidTabsBackgroundIfEnabled(Object multiTabViewControl) {
        if (!isSolidTabsEnabled() || multiTabViewControl == null) return false;
        try {
            setFieldValue(multiTabViewControl, "mLastBlurInputs", null);
            Object bgObj = getFieldValue(multiTabViewControl, "mBlurredBackground");
            Object ctxObj = getFieldValue(multiTabViewControl, "mContext");
            if (!(bgObj instanceof ImageView) || !(ctxObj instanceof Context)) {
                return false;
            }
            ImageView bgView = (ImageView) bgObj;
            Context ctx = (Context) ctxObj;
            boolean isDark = Boolean.TRUE.equals(invokeNoArg(multiTabViewControl, "isDarkModeOn"));
            boolean isSecret = Boolean.TRUE.equals(invokeNoArg(multiTabViewControl, "isSecretModeEnabled"));

            int solidColor;
            if (isSecret) {
                solidColor = resolveColor(ctx, "tab_manager_bg_color_secret_no_tab", 0xFF2D2D30);
            } else if (isDark) {
                solidColor = resolveColor(ctx, "tab_manager_bg_color_night_no_tab", 0xFF010101);
            } else {
                solidColor = resolveColor(ctx, "tab_manager_bg_color_normal_no_tab", 0xFFF0F0F0);
            }

            bgView.setImageBitmap((Bitmap) null);
            bgView.setImageDrawable((Drawable) null);
            bgView.setBackgroundColor(solidColor);
            return true;
        } catch (Throwable t) {
            log("applySolidTabsBackgroundIfEnabled failed: " + t);
            return false;
        }
    }

    public static void onUpdateBlurredBackgroundIfChanged(Object multiTabViewControl) {
        if (!sTabsDirty || multiTabViewControl == null) return;
        sTabsDirty = false;
        try {
            setFieldValue(multiTabViewControl, "mLastBlurInputs", null);
            invokeNoArg(multiTabViewControl, "updateBackground");
            log("invalidated MultiTab blur cache and refreshed background");
        } catch (Throwable t) {
            log("onUpdateBlurredBackgroundIfChanged failed: " + t);
        }
    }

    public static boolean applySolidFloatingBackgroundIfEnabled(
            Object layout, Context context, boolean useDarkBlur, boolean useDarkColor) {
        if (!isSolidTabsEnabled()) return false;
        if (layout == null || context == null) return true;
        try {
            if (layout instanceof View) {
                clearBlurRecursive((View) layout);
            }
            int color = (useDarkColor || useDarkBlur)
                    ? resolveColor(context, "tab_manager_floating_background_tint_dark", 0xFF3A3A3D)
                    : resolveColor(context, "tab_manager_floating_background_tint_light", 0xFFF1F1F3);
            Method setColor = findMethod(layout.getClass(), "setColorForFloatingBackground", int.class);
            if (setColor != null) {
                setColor.invoke(layout, color);
            }
        } catch (Throwable t) {
            log("applySolidFloatingBackgroundIfEnabled failed: " + t);
        }
        return true;
    }

    private static void clearBlurRecursive(View view) {
        if (view == null) return;
        try {
            Method clearBlur = sClearBlurEffect;
            if (clearBlur == null) {
                Class<?> viewUtilCls = Class.forName(sbrowserBasePackage() + ".common.utils.ViewUtil");
                clearBlur = viewUtilCls.getMethod("clearBlurEffect", View.class);
                sClearBlurEffect = clearBlur;
            }
            clearBlur.invoke(null, view);
        } catch (Throwable ignored) {
        }
        try {
            Method setSlotsBlur = findMethod(view.getClass(), "setApplyBlurToNewSlots", boolean.class);
            if (setSlotsBlur != null) {
                setSlotsBlur.invoke(view, Boolean.FALSE);
            }
        } catch (Throwable ignored) {
        }
        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            int count = vg.getChildCount();
            for (int i = 0; i < count; i++) {
                clearBlurRecursive(vg.getChildAt(i));
            }
        }
    }

    private static int resolveColor(Context ctx, String name, int fallback) {
        int id = resolveResId(ctx, name, "color");
        if (id != 0) {
            try {
                return ctx.getColor(id);
            } catch (Throwable ignored) {
            }
        }
        return fallback;
    }

    static int resolveResId(Context ctx, String name, String type) {
        if (ctx == null) return 0;
        String key = type + ":" + name;
        Integer cached = RES_ID_CACHE.get(key);
        if (cached != null) return cached;
        try {
            int id = ctx.getResources().getIdentifier(name, type, ctx.getPackageName());
            if (id == 0) {
                id = ctx.getResources().getIdentifier(name, type, sbrowserBasePackage());
            }
            if (id != 0) RES_ID_CACHE.putIfAbsent(key, id);
            return id;
        } catch (Throwable t) {
            return 0;
        }
    }

    static String sbrowserBasePackage() {
        // Derived from const-class so D8 cannot fold it into a string literal.
        return PreferenceFragmentCustom.class.getName().substring(0, 28);
    }

    private static Field findField(Class<?> type, String name) {
        String key = type.getName() + "." + name;
        Object cached = FIELD_CACHE.get(key);
        if (cached != null) return cached == MISSING ? null : (Field) cached;
        Field found = null;
        for (Class<?> c = type; c != null; c = c.getSuperclass()) {
            try {
                found = c.getDeclaredField(name);
                found.setAccessible(true);
                break;
            } catch (NoSuchFieldException ignored) {
            }
        }
        FIELD_CACHE.putIfAbsent(key, found != null ? found : MISSING);
        return found;
    }

    private static Object getFieldValue(Object target, String name) {
        Field f = findField(target.getClass(), name);
        if (f == null) return null;
        try {
            return f.get(target);
        } catch (Throwable t) {
            return null;
        }
    }

    private static void setFieldValue(Object target, String name, Object value) {
        Field f = findField(target.getClass(), name);
        if (f == null) return;
        try {
            f.set(target, value);
        } catch (Throwable ignored) {
        }
    }

    private static Object invokeNoArg(Object target, String name) {
        Method m = findMethod(target.getClass(), name);
        if (m == null) return null;
        try {
            return m.invoke(target);
        } catch (Throwable t) {
            return null;
        }
    }

    private static Method findMethod(Class<?> type, String name, Class<?>... paramTypes) {
        String key;
        if (paramTypes.length == 0) {
            key = type.getName() + "#" + name;
        } else if (paramTypes.length == 1) {
            key = type.getName() + "#" + name + "(" + paramTypes[0].getName() + ")";
        } else {
            StringBuilder sb = new StringBuilder(type.getName()).append('#').append(name).append('(');
            for (Class<?> p : paramTypes) sb.append(p.getName()).append(',');
            key = sb.append(')').toString();
        }
        Object cached = METHOD_CACHE.get(key);
        if (cached != null) return cached == MISSING ? null : (Method) cached;
        Method found = findMethodUncached(type, name, paramTypes);
        METHOD_CACHE.putIfAbsent(key, found != null ? found : MISSING);
        return found;
    }

    private static Method findMethodUncached(Class<?> type, String name, Class<?>... paramTypes) {
        for (Class<?> c = type; c != null; c = c.getSuperclass()) {
            try {
                Method m = c.getDeclaredMethod(name, paramTypes);
                m.setAccessible(true);
                return m;
            } catch (NoSuchMethodException ignored) {
            }
        }
        return null;
    }
}
