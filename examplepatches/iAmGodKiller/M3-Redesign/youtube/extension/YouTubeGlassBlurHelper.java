package app.morphe.extension.youtube.patches.fullscreen;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.Window;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.WeakHashMap;

import app.morphe.extension.shared.Logger;

/**
 * Glass navigation bar blur radius and clean-edge shadow controller for YouTube.
 * Backed by exportable Morphe settings in {@link YouTubeAddonSettings} so toggling
 * the master switch OFF cleanly restores YouTube's native glass blur and capsule shadow.
 */
final class YouTubeGlassBlurHelper {

    private static final String LEGACY_KEY_GLASS_BLUR_DP = "glass_nav_blur_dp";
    private static final String LEGACY_KEY_HIDE_GLASS_SHADOW = "glass_nav_hide_shadow";
    private static final String LEGACY_KEY_MIGRATED = "glass_nav_migrated_v2";
    private static final String GLASS_CAPSULE_CLASS_SUFFIX = "GlassCapsuleDrawable";

    private static volatile Shader transparentShader = null;
    private static volatile boolean legacyMigrated = false;
    private static volatile int glassBlurRevision = 0;
    private static volatile float detectedDefaultBlurPx = -1f;

    private static final WeakHashMap<Object, Integer> APPLIED_FROSTED_REVISIONS = new WeakHashMap<>();
    private static WeakReference<Object> lastNavFrostedDrawableRef = new WeakReference<>(null);
    private static WeakReference<Drawable> lastGlassCapsuleRef = new WeakReference<>(null);
    private static WeakReference<Drawable> savedGlassAppBgRef = new WeakReference<>(null);

    private static final HashMap<Class<?>, Field> RENDER_NODE_FIELD_CACHE = new HashMap<>();
    private static final HashMap<Class<?>, GlassCapsuleFields> GLASS_CAPSULE_CACHE = new HashMap<>();
    private static final GlassCapsuleFields NO_GLASS_FIELDS =
            new GlassCapsuleFields(null, null, null, null, null, null);
    private static final HashMap<Class<?>, Field> CALLBACK_OUTER_FIELD_CACHE = new HashMap<>();

    private YouTubeGlassBlurHelper() {
    }

    private static boolean isActive() {
        return YouTubeFullscreenFilter.glassBlurEnabled
                && YouTubeAddonSettings.GLASS_BLUR_ENABLED.get();
    }

    static int getGlassBlurDp(Context context) {
        ensureGlassBlurPrefLoaded(context);
        return YouTubeAddonSettings.GLASS_BLUR_DP.get();
    }

    static boolean isHideGlassShadow(Context context) {
        ensureGlassBlurPrefLoaded(context);
        return YouTubeAddonSettings.GLASS_HIDE_SHADOW.get();
    }

    static int getDetectedDefaultBlurDp(Context context) {
        float d = YouTubeFullscreenFilter.appDensity;
        if (context != null && context.getResources() != null) {
            d = context.getResources().getDisplayMetrics().density;
            YouTubeFullscreenFilter.appDensity = d;
        }
        if (detectedDefaultBlurPx > 0f && d > 0f) {
            return Math.round(detectedDefaultBlurPx / d);
        }
        return 25;
    }

    static void setGlassBlurDp(Context context, int blurDp) {
        setGlassAppearance(context, blurDp, YouTubeAddonSettings.GLASS_HIDE_SHADOW.get());
    }

    static void setGlassAppearance(Context context, int blurDp, boolean hideShadow) {
        int normalized = blurDp < 0 ? -1 : Math.max(0, Math.min(60, blurDp));
        YouTubeAddonSettings.GLASS_BLUR_DP.save(normalized);
        YouTubeAddonSettings.GLASS_HIDE_SHADOW.save(hideShadow);
        if (context != null && context.getResources() != null) {
            YouTubeFullscreenFilter.appDensity = context.getResources().getDisplayMetrics().density;
        }
        refreshFromSettings();
    }

    static void refreshFromSettings() {
        glassBlurRevision++;
        YouTubeFullscreenFilter.MAIN_HANDLER.post(() -> {
            try {
                Drawable glass = lastGlassCapsuleRef.get();
                if (glass != null) {
                    syncGlassCapsuleAppearance(glass, null);
                }
                Object frosted = lastNavFrostedDrawableRef.get();
                if (frosted != null) {
                    applyRenderNodeBlurNow(frosted);
                    synchronized (APPLIED_FROSTED_REVISIONS) {
                        APPLIED_FROSTED_REVISIONS.put(frosted, glassBlurRevision);
                    }
                    if (frosted instanceof Drawable) {
                        ((Drawable) frosted).invalidateSelf();
                    }
                }
                Activity act = YouTubeFullscreenFilter.currentActivityRef.get();
                if (act != null && !act.isFinishing() && !act.isDestroyed()) {
                    Window w = act.getWindow();
                    View decor = w != null ? w.getDecorView() : null;
                    YouTubeFullscreenFilter.ActivityState st = YouTubeFullscreenFilter.getState(act);
                    if (decor != null && st != null) {
                        syncGlassCapsuleFromDecor(decor, st);
                    }
                }
            } catch (Exception ex) {
                Logger.printException(() -> "YouTubeGlassBlurHelper.refreshFromSettings failure", ex);
            }
        });
    }

    static void ensureGlassBlurPrefLoaded(Context context) {
        if (legacyMigrated || context == null) {
            return;
        }
        legacyMigrated = true;
        try {
            if (context.getResources() != null) {
                YouTubeFullscreenFilter.appDensity = context.getResources().getDisplayMetrics().density;
            }
            SharedPreferences prefs = context.getApplicationContext()
                    .getSharedPreferences(YouTubeFullscreenFilter.PREFS_NAME, Context.MODE_PRIVATE);
            if (!prefs.getBoolean(LEGACY_KEY_MIGRATED, false)) {
                if (prefs.contains(LEGACY_KEY_GLASS_BLUR_DP)) {
                    int oldDp = prefs.getInt(LEGACY_KEY_GLASS_BLUR_DP, -1);
                    YouTubeAddonSettings.GLASS_BLUR_DP.save(oldDp < 0 ? -1 : Math.max(0, Math.min(60, oldDp)));
                }
                if (prefs.contains(LEGACY_KEY_HIDE_GLASS_SHADOW)) {
                    YouTubeAddonSettings.GLASS_HIDE_SHADOW.save(prefs.getBoolean(LEGACY_KEY_HIDE_GLASS_SHADOW, true));
                }
                prefs.edit().putBoolean(LEGACY_KEY_MIGRATED, true).apply();
            }
        } catch (Exception ex) {
            Logger.printDebug(() -> "Legacy glass blur pref migration skipped: " + ex.getMessage());
        }
    }

    static RenderEffect createGlassBlurEffect(float origX, float origY, Shader.TileMode tileMode) {
        if (Build.VERSION.SDK_INT < 31) {
            return null;
        }
        if (origX > 0f) {
            detectedDefaultBlurPx = origX;
        }
        Shader.TileMode safeMode = tileMode != null ? tileMode : Shader.TileMode.CLAMP;
        // Always preserve YouTube's native blur effect at creation time so non-navigation-bar
        // frosted surfaces (such as YouTube's translucent top toolbar) keep their native blur
        // and tint chain untouched. Custom nav-bar blur is applied once per revision in
        // onFrostedGlassDraw after verifying the drawable belongs to the navigation bar.
        return RenderEffect.createBlurEffect(origX, origY, safeMode);
    }

    static void onFrostedGlassDraw(Object drawable) {
        if (!YouTubeFullscreenFilter.glassBlurEnabled || drawable == null || Build.VERSION.SDK_INT < 31) {
            return;
        }
        int rev = glassBlurRevision;
        Integer appliedRev;
        synchronized (APPLIED_FROSTED_REVISIONS) {
            appliedRev = APPLIED_FROSTED_REVISIONS.get(drawable);
        }
        if (appliedRev != null && appliedRev == rev) {
            return;
        }

        if (!(drawable instanceof Drawable)) {
            synchronized (APPLIED_FROSTED_REVISIONS) {
                APPLIED_FROSTED_REVISIONS.put(drawable, rev);
            }
            return;
        }
        Drawable appBgDrawable = (Drawable) drawable;
        Drawable.Callback cb = appBgDrawable.getCallback();
        if (cb == null) {
            // Not yet attached to its owner Drawable/View; wait until attached before classifying.
            return;
        }

        Drawable glassCapsule = resolveParentGlassCapsule(appBgDrawable);
        boolean isNavBar = (glassCapsule != null) || isNavBarCallback(cb);
        if (!isNavBar) {
            // Never touch YouTube's translucent top toolbar or any non-navigation-bar frosted glass.
            synchronized (APPLIED_FROSTED_REVISIONS) {
                APPLIED_FROSTED_REVISIONS.put(drawable, rev);
            }
            return;
        }

        lastNavFrostedDrawableRef = new WeakReference<>(drawable);
        savedGlassAppBgRef = new WeakReference<>(appBgDrawable);

        if (!isActive()) {
            // If toggled off after an earlier modification, restore native blur and capsule shadow.
            if (rev > 0) {
                applyRenderNodeBlurNow(drawable);
            }
            synchronized (APPLIED_FROSTED_REVISIONS) {
                APPLIED_FROSTED_REVISIONS.put(drawable, rev);
            }
            return;
        }

        int blurDp = YouTubeAddonSettings.GLASS_BLUR_DP.get();

        if (glassCapsule != null) {
            lastGlassCapsuleRef = new WeakReference<>(glassCapsule);
            // Post outside draw() so we never mutate appBackground or invalidate synchronously mid-draw.
            YouTubeFullscreenFilter.MAIN_HANDLER.post(() -> syncGlassCapsuleAppearance(glassCapsule, appBgDrawable));
        }

        // On initial revision 0 with App default (-1), keep YouTube's native RenderEffect untouched.
        if (rev == 0 && blurDp < 0) {
            synchronized (APPLIED_FROSTED_REVISIONS) {
                APPLIED_FROSTED_REVISIONS.put(drawable, rev);
            }
            return;
        }

        if (applyRenderNodeBlurNow(drawable)) {
            synchronized (APPLIED_FROSTED_REVISIONS) {
                APPLIED_FROSTED_REVISIONS.put(drawable, rev);
            }
        }
    }

    private static boolean isNavBarCallback(Drawable.Callback cb) {
        if (!(cb instanceof View)) {
            return false;
        }
        View cur = (View) cb;
        int[] navIds = YouTubeFullscreenFilter.navBarIds;
        for (int hops = 0; cur != null && hops < 5; hops++) {
            if (YouTubeScrollToolbarHelper.isAppBarLayoutClass(cur)) {
                return false;
            }
            String clsName = cur.getClass().getName();
            if (clsName.contains("Toolbar")) {
                return false;
            }
            if (clsName.contains("PivotBar") || clsName.contains("NavigationRail")) {
                return true;
            }
            int id = cur.getId();
            if (id != View.NO_ID && id != 0) {
                for (int i = 0; i < navIds.length; i++) {
                    if (navIds[i] == id) {
                        return true;
                    }
                }
            }
            ViewParent parent = cur.getParent();
            cur = parent instanceof View ? (View) parent : null;
        }
        return false;
    }

    private static boolean applyRenderNodeBlurNow(Object drawable) {
        if (drawable == null || Build.VERSION.SDK_INT < 31) {
            return true;
        }
        Field nodeField = getCachedRenderNodeField(drawable.getClass());
        if (nodeField == null) {
            return true;
        }
        try {
            Object rawNode = nodeField.get(drawable);
            if (!(rawNode instanceof RenderNode)) {
                return false;
            }
            RenderNode node = (RenderNode) rawNode;
            int blurDp = isActive() ? YouTubeAddonSettings.GLASS_BLUR_DP.get() : -1;
            if (blurDp == 0) {
                node.setRenderEffect(null);
            } else {
                float px;
                if (blurDp < 0) {
                    px = detectedDefaultBlurPx > 0f
                            ? detectedDefaultBlurPx
                            : (25f * YouTubeFullscreenFilter.appDensity);
                } else {
                    px = Math.max(0.5f, blurDp * YouTubeFullscreenFilter.appDensity);
                }
                node.setRenderEffect(RenderEffect.createBlurEffect(px, px, Shader.TileMode.CLAMP));
            }
            return true;
        } catch (Exception ex) {
            Logger.printDebug(() -> "applyRenderNodeBlurNow failed: " + ex.getMessage());
            return true;
        }
    }

    static void syncGlassCapsuleFromDecor(View decor, YouTubeFullscreenFilter.ActivityState state) {
        if (!YouTubeFullscreenFilter.glassBlurEnabled || decor == null) {
            return;
        }
        ViewGroup navBar = YouTubeScrollToolbarHelper.findNavBarFast(decor, state);
        if (navBar == null) {
            return;
        }
        Drawable bg = navBar.getBackground();
        if (bg != null && bg.getClass().getName().endsWith(GLASS_CAPSULE_CLASS_SUFFIX)) {
            lastGlassCapsuleRef = new WeakReference<>(bg);
            syncGlassCapsuleAppearance(bg, null);
        }
    }

    private static Drawable resolveParentGlassCapsule(Drawable appBg) {
        if (appBg == null) {
            return null;
        }
        try {
            Drawable.Callback cb = appBg.getCallback();
            if (cb == null) {
                return null;
            }
            if (cb instanceof Drawable && cb.getClass().getName().endsWith(GLASS_CAPSULE_CLASS_SUFFIX)) {
                return (Drawable) cb;
            }
            Field outerField = getCachedCallbackOuterField(cb.getClass());
            if (outerField != null) {
                Object outer = outerField.get(cb);
                if (outer instanceof Drawable && outer.getClass().getName().endsWith(GLASS_CAPSULE_CLASS_SUFFIX)) {
                    return (Drawable) outer;
                }
            }
        } catch (Exception ex) {
            Logger.printDebug(() -> "resolveParentGlassCapsule failed: " + ex.getMessage());
        }
        return null;
    }

    private static Field getCachedCallbackOuterField(Class<?> cbClass) {
        synchronized (CALLBACK_OUTER_FIELD_CACHE) {
            Field cached = CALLBACK_OUTER_FIELD_CACHE.get(cbClass);
            if (cached != null) {
                return cached == YouTubeFullscreenFilter.NO_FIELD ? null : cached;
            }
        }
        Field resolved = null;
        try {
            Field[] fields = cbClass.getDeclaredFields();
            for (int i = 0; i < fields.length; i++) {
                Field f = fields[i];
                if (f.getType().getName().endsWith(GLASS_CAPSULE_CLASS_SUFFIX)) {
                    f.setAccessible(true);
                    resolved = f;
                    break;
                }
            }
        } catch (Exception ex) {
            Logger.printDebug(() -> "getCachedCallbackOuterField failed: " + ex.getMessage());
        }
        synchronized (CALLBACK_OUTER_FIELD_CACHE) {
            CALLBACK_OUTER_FIELD_CACHE.put(
                    cbClass,
                    resolved != null ? resolved : YouTubeFullscreenFilter.NO_FIELD
            );
        }
        return resolved;
    }

    private static void syncGlassCapsuleAppearance(Drawable glassCapsule, Drawable knownAppBg) {
        if (!YouTubeFullscreenFilter.glassBlurEnabled || glassCapsule == null) {
            return;
        }
        GlassCapsuleFields fields = getCachedGlassCapsuleFields(glassCapsule.getClass());
        if (fields == null) {
            return;
        }
        boolean active = isActive();
        boolean hideShadow = active && YouTubeAddonSettings.GLASS_HIDE_SHADOW.get();
        int blurDp = active ? YouTubeAddonSettings.GLASS_BLUR_DP.get() : -1;

        boolean changed = false;
        try {
            Shader clearShader = hideShadow ? getTransparentShader() : null;

            // 1. Silence or restore the stacked dark shadow roundRects via a transparent Shader
            //    (leaves shadowAlpha intact so toggling off restores immediately).
            if (fields.shadowPaintField != null) {
                Object rawShadow = fields.shadowPaintField.get(glassCapsule);
                if (rawShadow instanceof Paint) {
                    Paint shadowPaint = (Paint) rawShadow;
                    if (shadowPaint.getShader() != clearShader) {
                        shadowPaint.setShader(clearShader);
                        changed = true;
                    }
                }
            }

            // 2. If official edge/rim is disabled (rimScale <= 0), ensure bevelPaint cannot draw a stray dark line.
            if (fields.bevelPaintField != null && fields.rimScaleField != null) {
                float rimScale = fields.rimScaleField.getFloat(glassCapsule);
                Object rawBevel = fields.bevelPaintField.get(glassCapsule);
                if (rawBevel instanceof Paint) {
                    Paint bevelPaint = (Paint) rawBevel;
                    Shader targetBevel = (hideShadow && rimScale <= 0f) ? clearShader : null;
                    if (bevelPaint.getShader() != targetBevel) {
                        bevelPaint.setShader(targetBevel);
                        changed = true;
                    }
                }
            }

            // 3. When blur == 0 dp, detach appBackground so GlassCapsuleDrawable renders via pure
            //    anti-aliased drawRoundRect; reattach seamlessly when blur != 0 dp or feature is OFF.
            if (fields.appBackgroundField != null && fields.setAppBackgroundMethod != null) {
                Drawable currentAppBg = (Drawable) fields.appBackgroundField.get(glassCapsule);
                if (currentAppBg != null) {
                    savedGlassAppBgRef = new WeakReference<>(currentAppBg);
                } else if (knownAppBg != null) {
                    savedGlassAppBgRef = new WeakReference<>(knownAppBg);
                }

                if (blurDp == 0) {
                    if (currentAppBg != null) {
                        fields.setAppBackgroundMethod.invoke(glassCapsule, new Object[]{null});
                        changed = true;
                    }
                } else {
                    Drawable restoreBg = savedGlassAppBgRef.get();
                    Drawable activeBg = currentAppBg;
                    if (activeBg == null && restoreBg != null) {
                        fields.setAppBackgroundMethod.invoke(glassCapsule, restoreBg);
                        activeBg = restoreBg;
                        changed = true;
                    }
                    if (activeBg != null) {
                        lastNavFrostedDrawableRef = new WeakReference<>(activeBg);
                        if (blurDp > 0 && applyRenderNodeBlurNow(activeBg)) {
                            synchronized (APPLIED_FROSTED_REVISIONS) {
                                APPLIED_FROSTED_REVISIONS.put(activeBg, glassBlurRevision);
                            }
                        }
                    }
                }
            }

            if (changed) {
                glassCapsule.invalidateSelf();
            }
        } catch (Exception ex) {
            Logger.printDebug(() -> "syncGlassCapsuleAppearance failed: " + ex.getMessage());
        }
    }

    private static GlassCapsuleFields getCachedGlassCapsuleFields(Class<?> cls) {
        synchronized (GLASS_CAPSULE_CACHE) {
            GlassCapsuleFields cached = GLASS_CAPSULE_CACHE.get(cls);
            if (cached != null) {
                return cached == NO_GLASS_FIELDS ? null : cached;
            }
        }
        Field shadowPaintField = null;
        Field shadowAlphaField = null;
        Field appBackgroundField = null;
        Field bevelPaintField = null;
        Field rimScaleField = null;
        Method setAppBackgroundMethod = null;
        try {
            shadowPaintField = findDeclaredField(cls, "shadowPaint");
            shadowAlphaField = findDeclaredField(cls, "shadowAlpha");
            appBackgroundField = findDeclaredField(cls, "appBackground");
            bevelPaintField = findDeclaredField(cls, "bevelPaint");
            rimScaleField = findDeclaredField(cls, "rimScale");
            try {
                setAppBackgroundMethod = cls.getMethod("setAppBackground", Drawable.class);
                setAppBackgroundMethod.setAccessible(true);
            } catch (NoSuchMethodException ex) {
                Logger.printDebug(() -> "setAppBackground not present on " + cls.getSimpleName());
            }
        } catch (Exception ex) {
            Logger.printDebug(() -> "getCachedGlassCapsuleFields failed: " + ex.getMessage());
        }
        GlassCapsuleFields resolved = (shadowPaintField != null || appBackgroundField != null)
                ? new GlassCapsuleFields(
                        shadowPaintField,
                        shadowAlphaField,
                        appBackgroundField,
                        bevelPaintField,
                        rimScaleField,
                        setAppBackgroundMethod)
                : NO_GLASS_FIELDS;
        synchronized (GLASS_CAPSULE_CACHE) {
            GLASS_CAPSULE_CACHE.put(cls, resolved);
        }
        return resolved == NO_GLASS_FIELDS ? null : resolved;
    }

    private static Shader getTransparentShader() {
        Shader s = transparentShader;
        if (s == null) {
            s = new LinearGradient(0f, 0f, 1f, 1f, Color.TRANSPARENT, Color.TRANSPARENT, Shader.TileMode.CLAMP);
            transparentShader = s;
        }
        return s;
    }

    private static Field findDeclaredField(Class<?> cls, String name) {
        Class<?> c = cls;
        while (c != null && c != Object.class) {
            try {
                Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException ex) {
                c = c.getSuperclass();
            } catch (Exception ex) {
                Logger.printDebug(() -> "findDeclaredField(" + name + ") failed: " + ex.getMessage());
                return null;
            }
        }
        return null;
    }

    private static Field getCachedRenderNodeField(Class<?> cls) {
        synchronized (RENDER_NODE_FIELD_CACHE) {
            Field cached = RENDER_NODE_FIELD_CACHE.get(cls);
            if (cached != null) {
                return cached == YouTubeFullscreenFilter.NO_FIELD ? null : cached;
            }
        }
        Field resolved = null;
        if (Build.VERSION.SDK_INT >= 29) {
            Class<?> c = cls;
            while (c != null && c != Object.class) {
                Field[] fields = c.getDeclaredFields();
                for (int i = 0; i < fields.length; i++) {
                    Field f = fields[i];
                    if (RenderNode.class.isAssignableFrom(f.getType())) {
                        try {
                            f.setAccessible(true);
                            resolved = f;
                            break;
                        } catch (Exception ex) {
                            Logger.printDebug(() -> "RenderNode field inaccessible: " + ex.getMessage());
                        }
                    }
                }
                if (resolved != null) {
                    break;
                }
                c = c.getSuperclass();
            }
        }
        synchronized (RENDER_NODE_FIELD_CACHE) {
            RENDER_NODE_FIELD_CACHE.put(
                    cls,
                    resolved != null ? resolved : YouTubeFullscreenFilter.NO_FIELD
            );
        }
        return resolved;
    }

    private static final class GlassCapsuleFields {
        final Field shadowPaintField;
        final Field shadowAlphaField;
        final Field appBackgroundField;
        final Field bevelPaintField;
        final Field rimScaleField;
        final Method setAppBackgroundMethod;

        GlassCapsuleFields(
                Field shadowPaintField,
                Field shadowAlphaField,
                Field appBackgroundField,
                Field bevelPaintField,
                Field rimScaleField,
                Method setAppBackgroundMethod
        ) {
            this.shadowPaintField = shadowPaintField;
            this.shadowAlphaField = shadowAlphaField;
            this.appBackgroundField = appBackgroundField;
            this.bevelPaintField = bevelPaintField;
            this.rimScaleField = rimScaleField;
            this.setAppBackgroundMethod = setAppBackgroundMethod;
        }
    }
}
