package app.ra1nify.f4t.extension.keyboard;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.view.Choreographer;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/** Patch entry point and preference store. */
public final class KeyboardEntry {

    static final String PREFS_NAME = "f4t_keyboard";

    /** Combined limit bypass switch: app whitelist, fold check and follow-system day/night. */
    static final String KEY_BYPASS_ALL_LIMITS = "bypass_all_limits";
    static final String KEY_DIAG_LOGGING = "diag_logging";

    // Liquid glass keys and defaults mirror the realOS keyboard module.
    static final String KEY_LIQUID_GLASS_ENABLED = "liquid_glass_enabled";
    static final String KEY_LIGHT_MASK_ALPHA = "light_mask_alpha";
    static final String KEY_DARK_MASK_ALPHA = "dark_mask_alpha";
    static final String KEY_BLUR_RADIUS = "blur_radius";
    static final String KEY_CORNER_RADIUS = "corner_radius";
    static final String KEY_KEY_ALPHA = "key_alpha";
    static final String KEY_LIGHT_MASK_COLOR = "light_mask_color";
    static final String KEY_DARK_MASK_COLOR = "dark_mask_color";

    static final float DEFAULT_LIGHT_MASK_ALPHA = 0.80f;
    static final float DEFAULT_DARK_MASK_ALPHA = 0.60f;
    static final int DEFAULT_BLUR_RADIUS = 150;
    static final int DEFAULT_CORNER_RADIUS = 28;
    static final float DEFAULT_KEY_ALPHA = 0.54f;
    static final String DEFAULT_LIGHT_MASK_COLOR = "#E1E1E1";
    static final String DEFAULT_DARK_MASK_COLOR = "#0D0D0D";

    static final int BLUR_RADIUS_MIN = 30;
    static final int BLUR_RADIUS_MAX = 300;
    static final int CORNER_RADIUS_MIN_DP = 0;
    static final int CORNER_RADIUS_MAX_DP = 40;

    private static volatile Context appContext;

    // Hot-path caches refreshed through the setters below; settings writes happen in this process.
    private static volatile boolean hotCacheLoaded;
    private static volatile boolean cachedLiquidGlassEnabled;
    private static volatile float cachedKeyAlpha = DEFAULT_KEY_ALPHA;
    private static volatile Method cachedSetMaterialParams;
    private static volatile Class<?> cachedSetMaterialParamsClass;

    private static volatile Object cachedThemeManager;
    private static volatile Method cachedInnerThemeMethod;
    private static volatile boolean themeResolved;

    // Live-apply targets captured at the rewritten host call sites: settings changes reach the
    // running keyboard without an IME restart (the role OplusLiveConfig plays in the realOS hook).
    private static final java.util.List<java.lang.ref.WeakReference<Object>> BLUR_TARGETS =
            new java.util.concurrent.CopyOnWriteArrayList<>();
    private static final java.util.List<java.lang.ref.WeakReference<Object>> MATERIAL_PARAMS =
            new java.util.concurrent.CopyOnWriteArrayList<>();
    private static final java.util.List<CornerTarget> CORNER_TARGETS =
            new java.util.concurrent.CopyOnWriteArrayList<>();
    private static final java.util.List<CornerTarget> EDGE_TARGETS =
            new java.util.concurrent.CopyOnWriteArrayList<>();
    private static final int LIVE_TARGET_LIMIT = 16;

    // Blur parameter factory baked in by the patch (the host create method), used to push fresh
    // material params to live ViewRootManagers: mutating an already-pushed param object is not
    // visible, the host copies the tint when the params are set.
    private static volatile String blurFactoryClassName;
    private static volatile String blurFactoryMethodName;
    private static volatile Method blurFactoryMethod;
    private static volatile Method blurSetParamsMethod;
    private static volatile Class<?> blurSetParamsTargetClass;
    private static volatile Class<?> blurSetParamsParamClass;

    // Buffered key renderers (host classes with a captured bitmap): key alpha is baked into
    // that bitmap, so a version bump plus the refresh setter is what makes it live. The onDraw
    // head hook (onKeyRendererDraw) applies a pending bump before the host draw proceeds.
    private static volatile int keyAlphaVersion;
    private static final java.util.Map<Object, Integer> APPLIED_KEY_ALPHA =
            java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());
    private static final java.util.Set<Object> KEY_RENDERERS = java.util.Collections.synchronizedSet(
            java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>()));
    private static final java.util.Map<Class<?>, Method> REFRESH_SETTERS =
            java.util.Collections.synchronizedMap(new java.util.HashMap<>());

    // Host blur delegate captured from the keyboard container's fields (mirrors the realOS
    // findAndSetBlurDelegate matcher); refreshed only on discrete triggers, never per drag tick.
    private static volatile java.lang.ref.WeakReference<Object> blurDelegate;
    private static volatile Method blurDelegateMethodH;
    private static volatile Method blurDelegateMethodE;
    private static final java.util.Set<Object> DELEGATE_SCANNED_VIEWS =
            java.util.Collections.synchronizedSet(
                    java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>()));

    // Day/night holder class baked in by the patch; its static Function0 fields are invoked on
    // discrete refreshes (the realOS AbstractC0864f static callbacks).
    private static volatile String dayNightClassName;
    private static volatile java.util.List<Field> staticRefreshFields;

    /** A captured corner-radius target together with the original four corner values. */
    private static final class CornerTarget {
        final java.lang.ref.WeakReference<Object> target;
        final float topLeft;
        final float topRight;
        final float bottomRight;
        final float bottomLeft;

        CornerTarget(Object target, float topLeft, float topRight,
                     float bottomRight, float bottomLeft) {
            this.target = new java.lang.ref.WeakReference<>(target);
            this.topLeft = topLeft;
            this.topRight = topRight;
            this.bottomRight = bottomRight;
            this.bottomLeft = bottomLeft;
        }
    }

    private KeyboardEntry() {
    }

    /** Entry point called from the patched Application.onCreate(). */
    public static void onAppCreate(Application application) {
        try {
            appContext = application.getApplicationContext();
        } catch (Throwable ignored) {
        }
    }

    static Context context() {
        return appContext;
    }

    private static volatile SharedPreferences cachedPrefs;
    private static volatile Boolean cachedDiagLogging;

    static SharedPreferences prefs() {
        SharedPreferences cached = cachedPrefs;
        if (cached != null) return cached;
        Context context = appContext;
        if (context == null) return null;
        try {
            SharedPreferences created =
                    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            cachedPrefs = created;
            return created;
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Gate read by the injected limit-bypass checks. Fails closed when no context is stored. */
    public static boolean isBypassAllLimitsEnabled() {
        SharedPreferences prefs = prefs();
        if (prefs == null) return false;
        try {
            return prefs.getBoolean(KEY_BYPASS_ALL_LIMITS, false);
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** The day/night bypass only applies to the stock (inner) theme, mirroring realOS. */
    public static boolean shouldBypassDayNight() {
        return isBypassAllLimitsEnabled() && isInnerTheme();
    }

    // ---- Liquid glass gates and parameters. All values fail closed to stock behavior. ----

    public static boolean isLiquidGlassEnabled() {
        loadHotCache();
        return cachedLiquidGlassEnabled;
    }

    static void setLiquidGlassEnabled(boolean enabled) {
        loadHotCache();
        cachedLiquidGlassEnabled = enabled;
        SharedPreferences prefs = prefs();
        if (prefs != null) prefs.edit().putBoolean(KEY_LIQUID_GLASS_ENABLED, enabled).apply();
    }

    /** Replacement key alpha for the legacy Float getters; null keeps the stock value. */
    public static Float liquidKeyAlpha() {
        if (!isLiquidGlassEnabled()) return null;
        return Float.valueOf(keyAlpha());
    }

    /** Scales the precomputed 0..255 key background alpha; identity while liquid glass is off. */
    public static int scaleKeyAlpha255(int base) {
        if (!isLiquidGlassEnabled()) return base;
        int scaled = Math.round(base * keyAlpha());
        if (scaled < 0) return 0;
        return Math.min(scaled, 255);
    }

    static float keyAlpha() {
        loadHotCache();
        float value = cachedKeyAlpha;
        if (value < 0f) return 0f;
        return Math.min(value, 1f);
    }

    static void setKeyAlpha(float alpha) {
        loadHotCache();
        cachedKeyAlpha = clamp(alpha, 0f, 1f);
        SharedPreferences prefs = prefs();
        if (prefs != null) prefs.edit().putFloat(KEY_KEY_ALPHA, cachedKeyAlpha).apply();
        keyAlphaVersion++;
        refreshBufferedRenderers();
    }

    private static void loadHotCache() {
        if (hotCacheLoaded) return;
        SharedPreferences prefs = prefs();
        if (prefs == null) return;
        synchronized (KeyboardEntry.class) {
            if (hotCacheLoaded) return;
            try {
                cachedLiquidGlassEnabled = prefs.getBoolean(KEY_LIQUID_GLASS_ENABLED, true);
                cachedKeyAlpha = clamp(prefs.getFloat(KEY_KEY_ALPHA, DEFAULT_KEY_ALPHA), 0f, 1f);
            } catch (Throwable ignored) {
                cachedLiquidGlassEnabled = false;
                cachedKeyAlpha = DEFAULT_KEY_ALPHA;
            }
            hotCacheLoaded = true;
        }
    }

    static float getLightMaskAlpha() {
        SharedPreferences prefs = prefs();
        if (prefs == null) return DEFAULT_LIGHT_MASK_ALPHA;
        try {
            return clamp(prefs.getFloat(KEY_LIGHT_MASK_ALPHA, DEFAULT_LIGHT_MASK_ALPHA), 0f, 1f);
        } catch (Throwable ignored) {
            return DEFAULT_LIGHT_MASK_ALPHA;
        }
    }

    static float getDarkMaskAlpha() {
        SharedPreferences prefs = prefs();
        if (prefs == null) return DEFAULT_DARK_MASK_ALPHA;
        try {
            return clamp(prefs.getFloat(KEY_DARK_MASK_ALPHA, DEFAULT_DARK_MASK_ALPHA), 0f, 1f);
        } catch (Throwable ignored) {
            return DEFAULT_DARK_MASK_ALPHA;
        }
    }

    static String getLightMaskColor() {
        return lightMaskColor();
    }

    static void setLightMaskColor(String hex) {
        SharedPreferences prefs = prefs();
        if (prefs != null) prefs.edit().putString(KEY_LIGHT_MASK_COLOR, hex).apply();
    }

    static String getDarkMaskColor() {
        return darkMaskColor();
    }

    static void setDarkMaskColor(String hex) {
        SharedPreferences prefs = prefs();
        if (prefs != null) prefs.edit().putString(KEY_DARK_MASK_COLOR, hex).apply();
    }

    static int getBlurRadius() {
        SharedPreferences prefs = prefs();
        if (prefs == null) return DEFAULT_BLUR_RADIUS;
        try {
            return clamp(prefs.getInt(KEY_BLUR_RADIUS, DEFAULT_BLUR_RADIUS),
                    BLUR_RADIUS_MIN, BLUR_RADIUS_MAX);
        } catch (Throwable ignored) {
            return DEFAULT_BLUR_RADIUS;
        }
    }

    static int getCornerRadiusDp() {
        SharedPreferences prefs = prefs();
        if (prefs == null) return DEFAULT_CORNER_RADIUS;
        try {
            return clamp(prefs.getInt(KEY_CORNER_RADIUS, DEFAULT_CORNER_RADIUS),
                    CORNER_RADIUS_MIN_DP, CORNER_RADIUS_MAX_DP);
        } catch (Throwable ignored) {
            return DEFAULT_CORNER_RADIUS;
        }
    }

    /** Blur radius argument rewrite for host setBlurRadius call sites. */
    public static int effectiveBlurRadius(int original) {
        return isLiquidGlassEnabled() ? getBlurRadius() : original;
    }

    /** Top-left corner rewrite for host ViewRootManager.setCornerRadius call sites. */
    public static float effectiveCornerTopLeft(float topLeft, float topRight,
                                                 float bottomRight, float bottomLeft) {
        return shouldRewriteCorner(topLeft, bottomRight, bottomLeft) ? cornerRadiusPx() : topLeft;
    }

    /** Top-right corner rewrite for host ViewRootManager.setCornerRadius call sites. */
    public static float effectiveCornerTopRight(float topLeft, float topRight,
                                                  float bottomRight, float bottomLeft) {
        return shouldRewriteCorner(topLeft, bottomRight, bottomLeft) ? cornerRadiusPx() : topRight;
    }

    /** Top-left corner rewrite for panel edge drawables; only the keyboard panel qualifies. */
    public static float effectiveEdgeCornerTopLeft(Object drawable, float topLeft, float topRight,
                                                     float bottomRight, float bottomLeft) {
        return shouldRewriteEdgeCorner(drawable, topLeft, bottomRight, bottomLeft)
                ? cornerRadiusPx() : topLeft;
    }

    /** Top-right corner rewrite for panel edge drawables; only the keyboard panel qualifies. */
    public static float effectiveEdgeCornerTopRight(Object drawable, float topLeft, float topRight,
                                                      float bottomRight, float bottomLeft) {
        return shouldRewriteEdgeCorner(drawable, topLeft, bottomRight, bottomLeft)
                ? cornerRadiusPx() : topRight;
    }

    private static boolean shouldRewriteCorner(float topLeft, float bottomRight, float bottomLeft) {
        // Docked calls have zero bottom corners; handwriting passes a zero top and stays square.
        return isLiquidGlassEnabled() && bottomRight == 0f && bottomLeft == 0f && topLeft > 0f;
    }

    private static boolean shouldRewriteEdgeCorner(Object drawable, float topLeft,
                                                     float bottomRight, float bottomLeft) {
        if (!shouldRewriteCorner(topLeft, bottomRight, bottomLeft)) return false;
        if (!(drawable instanceof Drawable)) return false;
        Drawable.Callback callback = ((Drawable) drawable).getCallback();
        return callback != null
                && callback.getClass().getName().startsWith("com.oplus.keyboard");
    }

    private static float cornerRadiusPx() {
        Context context = appContext;
        float density = context != null ? context.getResources().getDisplayMetrics().density : 1f;
        return getCornerRadiusDp() * density;
    }

    /** Rewrites the material tint of a freshly created blur parameter object, when enabled. */
    public static void applyMaterialParams(Object paramObj) {
        if (paramObj == null) return;
        addTarget(MATERIAL_PARAMS, paramObj);
        Context context = appContext;
        if (context == null || !isLiquidGlassEnabled()) return;
        try {
            boolean night = (context.getResources().getConfiguration().uiMode
                    & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
            float alpha = night ? getDarkMaskAlpha() : getLightMaskAlpha();
            String hex = night ? darkMaskColor() : lightMaskColor();
            int baseColor;
            try {
                baseColor = Color.parseColor(hex);
            } catch (Throwable ignored) {
                baseColor = night ? 0xFF0D0D0D : 0xFFE1E1E1;
            }
            float[] tint = {
                    Color.red(baseColor) / 255f,
                    Color.green(baseColor) / 255f,
                    Color.blue(baseColor) / 255f,
                    alpha,
            };
            Method method = cachedSetMaterialParams;
            if (method == null || cachedSetMaterialParamsClass != paramObj.getClass()) {
                method = paramObj.getClass().getMethod("setMaterialParams",
                        int.class, float[].class, float[].class);
                cachedSetMaterialParams = method;
                cachedSetMaterialParamsClass = paramObj.getClass();
            }
            method.invoke(paramObj, 1, new float[]{1f, 1f, 1f, 1f}, tint);
        } catch (Throwable ignored) {
        }
    }

    /** Captures a live ViewRootManager instance seen at a rewritten blur call site. */
    public static void captureBlurTarget(Object target) {
        addTarget(BLUR_TARGETS, target);
    }

    /** Captures a live corner-radius call target with its original corner values. */
    public static void captureCornerTarget(Object target, float topLeft, float topRight,
                                           float bottomRight, float bottomLeft) {
        addCornerTarget(CORNER_TARGETS, target, topLeft, topRight, bottomRight, bottomLeft);
    }

    /** Captures a live shadow-edge drawable with its original corner values. */
    public static void captureEdgeTarget(Object target, float topLeft, float topRight,
                                         float bottomRight, float bottomLeft) {
        addCornerTarget(EDGE_TARGETS, target, topLeft, topRight, bottomRight, bottomLeft);
    }

    private static void addTarget(java.util.List<java.lang.ref.WeakReference<Object>> targets,
                                  Object target) {
        if (target == null) return;
        for (java.lang.ref.WeakReference<Object> reference : targets) {
            if (reference.get() == target) return;
        }
        if (targets.size() >= LIVE_TARGET_LIMIT) targets.remove(0);
        targets.add(new java.lang.ref.WeakReference<>(target));
    }

    private static void addCornerTarget(java.util.List<CornerTarget> targets, Object target,
                                        float topLeft, float topRight,
                                        float bottomRight, float bottomLeft) {
        if (target == null) return;
        for (int i = 0; i < targets.size(); i++) {
            if (targets.get(i).target.get() == target) {
                targets.set(i, new CornerTarget(target, topLeft, topRight, bottomRight, bottomLeft));
                return;
            }
        }
        if (targets.size() >= LIVE_TARGET_LIMIT) targets.remove(0);
        targets.add(new CornerTarget(target, topLeft, topRight, bottomRight, bottomLeft));
    }

    private static boolean reapplyFramePosted;

    private static final Choreographer.FrameCallback REAPPLY_FRAME_CALLBACK = frameTimeNanos -> {
        reapplyFramePosted = false;
        reapplyLive();
    };

    /** Coalesces bursts of live re-applies (slider drag ticks) to one per frame. */
    public static void requestReapplyLive() {
        if (reapplyFramePosted) return;
        reapplyFramePosted = true;
        try {
            Choreographer.getInstance().postFrameCallback(REAPPLY_FRAME_CALLBACK);
        } catch (Throwable ignored) {
            reapplyFramePosted = false;
            reapplyLive();
        }
    }

    /**
     * Re-applies the current settings to every captured live target, so slider and color
     * changes are visible on the keyboard immediately instead of after an IME restart.
     */
    public static void reapplyLive() {
        if (!isLiquidGlassEnabled()) return;
        int radius = getBlurRadius();
        for (java.lang.ref.WeakReference<Object> reference : BLUR_TARGETS) {
            Object target = reference.get();
            if (target != null) invokeInt(target, "setBlurRadius", radius);
        }
        for (CornerTarget entry : CORNER_TARGETS) {
            Object target = entry.target.get();
            if (target == null) continue;
            float topLeft = effectiveCornerTopLeft(
                    entry.topLeft, entry.topRight, entry.bottomRight, entry.bottomLeft);
            float topRight = effectiveCornerTopRight(
                    entry.topLeft, entry.topRight, entry.bottomRight, entry.bottomLeft);
            invokeFourFloats(target, "setCornerRadius",
                    topLeft, topRight, entry.bottomRight, entry.bottomLeft);
        }
        for (CornerTarget entry : EDGE_TARGETS) {
            Object target = entry.target.get();
            if (target == null) continue;
            float topLeft = effectiveEdgeCornerTopLeft(target,
                    entry.topLeft, entry.topRight, entry.bottomRight, entry.bottomLeft);
            float topRight = effectiveEdgeCornerTopRight(target,
                    entry.topLeft, entry.topRight, entry.bottomRight, entry.bottomLeft);
            invokeFourFloats(target, "setCornerRadius",
                    topLeft, topRight, entry.bottomRight, entry.bottomLeft);
        }
        if (!pushLiveMaterialParams()) {
            // Factory unavailable: fall back to mutating the captured param objects.
            for (java.lang.ref.WeakReference<Object> reference : MATERIAL_PARAMS) {
                Object param = reference.get();
                if (param != null) applyMaterialParams(param);
            }
        }
        invalidateKeyRenderers();
    }

    /** Diagnostic logging gate (enhancements page switch; default on for troubleshooting). */
    public static boolean isDiagLogging() {
        Boolean cached = cachedDiagLogging;
        if (cached != null) return cached;
        SharedPreferences prefs = prefs();
        if (prefs == null) return false;
        boolean value;
        try {
            value = prefs.getBoolean(KEY_DIAG_LOGGING, false);
        } catch (Throwable ignored) {
            return false;
        }
        cachedDiagLogging = value;
        return value;
    }

    static void setDiagLogging(boolean enabled) {
        cachedDiagLogging = enabled;
        SharedPreferences prefs = prefs();
        if (prefs != null) prefs.edit().putBoolean(KEY_DIAG_LOGGING, enabled).apply();
    }

    /** Baked-in blur parameter factory: "class|method" of the host static create method. */
    public static void configureBlurFactory(String packed) {
        if (packed == null) return;
        int separator = packed.indexOf('|');
        if (separator <= 0 || separator == packed.length() - 1) return;
        blurFactoryClassName = packed.substring(0, separator);
        blurFactoryMethodName = packed.substring(separator + 1);
        blurFactoryMethod = null;
    }

    /**
     * Builds a fresh blur parameter object with the current mask color/alpha and pushes it to
     * every captured ViewRootManager. Mirrors the realOS updateLiveMaskAlpha path.
     */
    private static boolean pushLiveMaterialParams() {
        try {
            Method factory = resolveBlurFactory();
            if (factory == null) return false;
            Object fresh = factory.invoke(null);
            if (fresh == null) return false;
            applyMaterialParams(fresh);
            boolean pushed = false;
            for (java.lang.ref.WeakReference<Object> reference : BLUR_TARGETS) {
                Object target = reference.get();
                if (target != null && invokeSetBlurParams(target, fresh)) pushed = true;
            }
            return pushed;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static Method resolveBlurFactory() {
        Method method = blurFactoryMethod;
        if (method != null) return method;
        Context context = appContext;
        String className = blurFactoryClassName;
        String methodName = blurFactoryMethodName;
        if (context == null || className == null || methodName == null) return null;
        try {
            Class<?> factoryClass = Class.forName(className, false, context.getClassLoader());
            method = factoryClass.getDeclaredMethod(methodName);
            method.setAccessible(true);
            blurFactoryMethod = method;
            return method;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static boolean invokeSetBlurParams(Object target, Object param) {
        try {
            Method method = blurSetParamsMethod;
            if (method == null || blurSetParamsTargetClass != target.getClass()
                    || blurSetParamsParamClass != param.getClass()) {
                method = findMethod(target.getClass(), "setBlurParams", param.getClass());
                if (method == null) return false;
                blurSetParamsMethod = method;
                blurSetParamsTargetClass = target.getClass();
                blurSetParamsParamClass = param.getClass();
            }
            method.invoke(target, param);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static Method findMethod(Class<?> clazz, String name, Class<?> parameterType) {
        for (Class<?> current = clazz; current != null && current != Object.class;
            current = current.getSuperclass()) {
            try {
                Method method = current.getDeclaredMethod(name, parameterType);
                method.setAccessible(true);
                return method;
            } catch (NoSuchMethodException ignored) {
            }
        }
        try {
            Method method = clazz.getMethod(name, parameterType);
            method.setAccessible(true);
            return method;
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Baked-in day/night holder class name for static refresh callbacks. */
    public static void configureDayNightClass(String className) {
        if (className != null && !className.isEmpty()) {
            dayNightClassName = className;
            staticRefreshFields = null;
        }
    }

    /**
     * Discrete refresh (install / bypass toggle), mirroring the realOS triggerLiveRefresh:
     * re-apply the live values, then re-run the host blur delegate and static callbacks.
     * Slider drags use reapplyLive() only, exactly like the realOS live path.
     */
    public static void triggerLiveRefresh() {
        reapplyLive();
        refreshBlurDelegates();
        refreshStaticCallbacks();
    }

    /**
     * Finds the host blur delegate among the container view's fields: an object whose class
     * exposes e()/i() (no-arg) and h(boolean) (the realOS matcher).
     */
    private static void captureBlurDelegate(Object container) {
        try {
            if (container == null) return;
            synchronized (DELEGATE_SCANNED_VIEWS) {
                if (!DELEGATE_SCANNED_VIEWS.add(container)) return;
            }
            for (Class<?> current = container.getClass(); current != null
                    && current != Object.class; current = current.getSuperclass()) {
                for (Field field : current.getDeclaredFields()) {
                    Object obj;
                    try {
                        field.setAccessible(true);
                        obj = field.get(container);
                    } catch (Throwable ignored) {
                        continue;
                    }
                    if (obj == null || obj == container) continue;
                    Method hMethod = null;
                    Method eMethod = null;
                    boolean hasEorI = false;
                    for (Method method : obj.getClass().getMethods()) {
                        if (method.getParameterTypes().length == 0
                                && ("e".equals(method.getName()) || "i".equals(method.getName()))) {
                            hasEorI = true;
                            if ("e".equals(method.getName()) && eMethod == null) eMethod = method;
                        } else if ("h".equals(method.getName())
                                && method.getParameterTypes().length == 1
                                && method.getParameterTypes()[0] == boolean.class) {
                            hMethod = method;
                        }
                    }
                    if (hasEorI && hMethod != null) {
                        blurDelegate = new java.lang.ref.WeakReference<>(obj);
                        blurDelegateMethodH = hMethod;
                        blurDelegateMethodE = eMethod;
                        return;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void refreshBlurDelegates() {
        try {
            java.lang.ref.WeakReference<Object> ref = blurDelegate;
            Object delegate = ref != null ? ref.get() : null;
            if (delegate == null) return;
            Method hMethod = blurDelegateMethodH;
            if (hMethod != null) {
                hMethod.invoke(delegate, true);
            } else {
                Method eMethod = blurDelegateMethodE;
                if (eMethod != null) eMethod.invoke(delegate);
            }
        } catch (Throwable ignored) {
        }
    }

    private static java.util.List<Field> resolveStaticRefreshFields() {
        java.util.List<Field> cached = staticRefreshFields;
        if (cached != null) return cached;
        java.util.List<Field> resolved = new java.util.ArrayList<>();
        Context context = appContext;
        String className = dayNightClassName;
        if (context != null && className != null) {
            try {
                Class<?> holder = Class.forName(className, false, context.getClassLoader());
                for (Field field : holder.getDeclaredFields()) {
                    if (!Modifier.isStatic(field.getModifiers())) continue;
                    Class<?> type = field.getType();
                    boolean matches = type.getName().startsWith("com.oplus.keyboard")
                            || type.getName().startsWith("kotlin.jvm.functions");
                    if (!matches) {
                        for (Class<?> iface : type.getInterfaces()) {
                            if (iface.getName().startsWith("kotlin.jvm.functions")) {
                                matches = true;
                                break;
                            }
                        }
                    }
                    if (matches) {
                        field.setAccessible(true);
                        resolved.add(field);
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        staticRefreshFields = resolved;
        return resolved;
    }

    private static void refreshStaticCallbacks() {
        try {
            for (Field field : resolveStaticRefreshFields()) {
                Object fn;
                try {
                    fn = field.get(null);
                } catch (Throwable ignored) {
                    continue;
                }
                if (fn == null) continue;
                for (Method method : fn.getClass().getMethods()) {
                    if ("invoke".equals(method.getName()) && method.getParameterTypes().length == 0) {
                        try {
                            method.invoke(fn);
                        } catch (Throwable ignored) {
                        }
                        break;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
    }

    /** Called at the head of every buffered key renderer's onDraw (injected by the patch). */
    public static void onKeyRendererDraw(Object renderer) {
        if (renderer == null) return;
        KEY_RENDERERS.add(renderer);
        captureBlurDelegate(renderer);
        if (renderer instanceof android.view.View
                && PerKeyBounds.isKeyboardBody((android.view.View) renderer)) {
            KeyEffects.pruneAtFrameStart((android.view.View) renderer);
        }
        int version = keyAlphaVersion;
        Integer applied = APPLIED_KEY_ALPHA.get(renderer);
        if (applied == null) {
            APPLIED_KEY_ALPHA.put(renderer, version);
            return;
        }
        if (applied != version) {
            invokeRefreshSetter(renderer);
            APPLIED_KEY_ALPHA.put(renderer, version);
        }
    }

    /** Marks every captured key renderer for a bitmap rebuild at the new key alpha. */
    private static void refreshBufferedRenderers() {
        int version = keyAlphaVersion;
        java.util.List<Object> snapshot;
        synchronized (KEY_RENDERERS) {
            snapshot = new java.util.ArrayList<>(KEY_RENDERERS);
        }
        for (Object renderer : snapshot) {
            invokeRefreshSetter(renderer);
            APPLIED_KEY_ALPHA.put(renderer, version);
            if (renderer instanceof android.view.View) {
                ((android.view.View) renderer).invalidate();
            }
        }
    }

    private static void invalidateKeyRenderers() {
        java.util.List<Object> snapshot;
        synchronized (KEY_RENDERERS) {
            snapshot = new java.util.ArrayList<>(KEY_RENDERERS);
        }
        for (Object renderer : snapshot) {
            if (renderer instanceof android.view.View) {
                ((android.view.View) renderer).invalidate();
            }
        }
    }

    private static boolean invokeRefreshSetter(Object renderer) {
        Method method;
        synchronized (REFRESH_SETTERS) {
            if (REFRESH_SETTERS.containsKey(renderer.getClass())) {
                method = REFRESH_SETTERS.get(renderer.getClass());
            } else {
                method = resolveRefreshSetter(renderer.getClass());
                REFRESH_SETTERS.put(renderer.getClass(), method);
            }
        }
        if (method == null) return false;
        try {
            method.invoke(renderer, true);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * The renderer's bitmap refresh setter: setDrawRefresh(boolean) when present, otherwise
     * the class's single void(boolean) instance method (the realOS matcher).
     */
    private static Method resolveRefreshSetter(Class<?> clazz) {
        Method single = null;
        int booleanSetters = 0;
        for (Class<?> current = clazz; current != null && current != Object.class;
            current = current.getSuperclass()) {
            for (Method method : current.getDeclaredMethods()) {
                if (Modifier.isStatic(method.getModifiers())
                        || method.getReturnType() != void.class
                        || method.getParameterTypes().length != 1
                        || method.getParameterTypes()[0] != boolean.class) {
                    continue;
                }
                if ("setDrawRefresh".equals(method.getName())) {
                    method.setAccessible(true);
                    return method;
                }
                single = method;
                booleanSetters++;
            }
        }
        if (booleanSetters == 1 && single != null) {
            single.setAccessible(true);
            return single;
        }
        return null;
    }

    private static void invokeInt(Object target, String name, int value) {
        try {
            target.getClass().getMethod(name, int.class).invoke(target, value);
        } catch (Throwable ignored) {
        }
    }

    private static void invokeFourFloats(Object target, String name,
                                         float a, float b, float c, float d) {
        try {
            target.getClass().getMethod(name, float.class, float.class, float.class, float.class)
                    .invoke(target, a, b, c, d);
        } catch (Throwable ignored) {
        }
    }

    private static String lightMaskColor() {
        SharedPreferences prefs = prefs();
        if (prefs == null) return DEFAULT_LIGHT_MASK_COLOR;
        try {
            String value = prefs.getString(KEY_LIGHT_MASK_COLOR, DEFAULT_LIGHT_MASK_COLOR);
            return value != null ? value : DEFAULT_LIGHT_MASK_COLOR;
        } catch (Throwable ignored) {
            return DEFAULT_LIGHT_MASK_COLOR;
        }
    }

    private static String darkMaskColor() {
        SharedPreferences prefs = prefs();
        if (prefs == null) return DEFAULT_DARK_MASK_COLOR;
        try {
            String value = prefs.getString(KEY_DARK_MASK_COLOR, DEFAULT_DARK_MASK_COLOR);
            return value != null ? value : DEFAULT_DARK_MASK_COLOR;
        } catch (Throwable ignored) {
            return DEFAULT_DARK_MASK_COLOR;
        }
    }

    private static float clamp(float value, float min, float max) {
        if (value < min) return min;
        return Math.min(value, max);
    }

    private static int clamp(int value, int min, int max) {
        if (value < min) return min;
        return Math.min(value, max);
    }

    // Reflective port of realOS ThemeManagerHelper.isInnerTheme: the host theme manager is an
    // obfuscated class, so it is resolved structurally and every failure fails closed.

    private static boolean isInnerTheme() {
        try {
            Context context = appContext;
            if (context == null) return false;
            Object[] resolved = resolvedThemeManager(context);
            if (resolved == null) return false;
            Object result = ((Method) resolved[1]).invoke(resolved[0]);
            return result instanceof Boolean && (Boolean) result;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static Object[] resolvedThemeManager(Context context) {
        Object manager = cachedThemeManager;
        Method method = cachedInnerThemeMethod;
        if (manager != null && method != null) return new Object[]{manager, method};
        if (themeResolved) return null;

        synchronized (KeyboardEntry.class) {
            manager = cachedThemeManager;
            method = cachedInnerThemeMethod;
            if (manager != null && method != null) return new Object[]{manager, method};
            if (themeResolved) return null;
            themeResolved = true;

            Object themeManager = getThemeManager(context);
            if (themeManager == null) return null;

            Method inner = null;
            for (Method candidate : themeManager.getClass().getDeclaredMethods()) {
                if (candidate.getParameterTypes().length == 0
                        && (candidate.getReturnType() == boolean.class
                        || candidate.getReturnType() == Boolean.class)) {
                    inner = candidate;
                    break;
                }
            }
            if (inner == null) return null;
            inner.setAccessible(true);
            cachedThemeManager = themeManager;
            cachedInnerThemeMethod = inner;
            return new Object[]{themeManager, inner};
        }
    }

    private static Object getThemeManager(Context context) {
        try {
            ClassLoader classLoader = context.getClassLoader();
            String[] candidates = {
                    "com.oplus.keyboard.base.theme.b",
                    "com.oplus.keyboard.base.theme.a",
                    "com.oplus.keyboard.base.theme.c",
                    "com.oplus.keyboard.base.theme.ThemeManager",
            };
            Class<?> clazz = null;
            for (String name : candidates) {
                Class<?> loaded;
                try {
                    loaded = classLoader.loadClass(name);
                } catch (Throwable ignored) {
                    continue;
                }
                for (Field field : loaded.getDeclaredFields()) {
                    if (Modifier.isStatic(field.getModifiers())) {
                        clazz = loaded;
                        break;
                    }
                }
                if (clazz != null) break;
            }
            if (clazz == null) return null;

            Field lazyField = null;
            for (Field field : clazz.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    lazyField = field;
                    break;
                }
            }
            if (lazyField == null) return null;
            lazyField.setAccessible(true);
            Object lazyObj = lazyField.get(null);
            if (lazyObj == null) return null;

            Method valueProp = null;
            for (Method candidate : lazyObj.getClass().getMethods()) {
                if ("getValue".equals(candidate.getName())
                        || (candidate.getParameterTypes().length == 0
                        && !"void".equals(candidate.getReturnType().getName()))) {
                    valueProp = candidate;
                    break;
                }
            }
            if (valueProp == null) return lazyObj;
            Object value = valueProp.invoke(lazyObj);
            return value != null ? value : lazyObj;
        } catch (Throwable ignored) {
            return null;
        }
    }
}
