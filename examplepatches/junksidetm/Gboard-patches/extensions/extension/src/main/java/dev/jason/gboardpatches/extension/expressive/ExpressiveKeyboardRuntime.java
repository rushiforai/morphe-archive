package dev.jason.gboardpatches.extension.expressive;

import android.app.Dialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RenderEffect;
import android.graphics.RuntimeShader;
import android.graphics.Shader;
import android.graphics.SurfaceTexture;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.DrawableWrapper;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.RippleDrawable;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.inputmethodservice.InputMethodService;
import android.media.MediaPlayer;
import android.os.Build;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.Surface;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.OvershootInterpolator;
import android.widget.ImageView;
import android.widget.TextView;

import java.io.File;
import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

import dev.jason.gboardpatches.extension.flagsettings.GboardFlagRuntimeContext;

/** Live Gboard runtime applying Expressive Keyboard styles, shapes, shaders, video/photo backdrops, audio/haptics, and JS mods. */
public final class ExpressiveKeyboardRuntime {
    private static final String KEYBOARD_ROOT_TAG = ".keyboard-base-area.keyboard-outline";
    private static final String FLOATING_KEYBOARD_ROOT_TAG = ".keyboard-base-area";
    private static final int OVERLAY_VIEW_ID = 0x7f0b7772;
    private static final int GL_VIEW_ID = 0x7f0b7773;
    private static final int VIDEO_VIEW_ID = 0x7f0b7774;
    private static final int TAG_ORIG_BG = 0x7f0b7775;
    private static final int TAG_ORIG_IMG_ALPHA = 0x7f0b7776;
    private static final int TAG_PRESS_HOOKED = 0x7f0b7777;
    private static final int TAG_HEADER_TINTED = 0x7f0b777c;
    private static final long FULL_REFRESH_THROTTLE_MS = 1200L;

    private static final String WAVE_AGSL =
            "uniform shader content;\n"
            + "uniform float iTime;\n"
            + "uniform float power;\n"
            + "half4 main(float2 p) {\n"
            + "  p.x += sin(p.y * 0.035 + iTime * 2.5) * power;\n"
            + "  return content.eval(p);\n"
            + "}\n";

    private static final Map<Window, WindowState> STATES = new WeakHashMap<>();
    private static final ConcurrentHashMap<Integer, Boolean> FUNC_ID_CACHE = new ConcurrentHashMap<>();
    private static volatile WeakReference<InputMethodService> activeService =
            new WeakReference<>(null);
    private static volatile WeakReference<View> activeRootRef = new WeakReference<>(null);
    private static volatile ExpressiveConfig.Snapshot cachedSnapshot;
    private static volatile long snapshotLoadedAtMs;
    private static volatile Bitmap cachedPhotoBitmap;
    private static volatile String cachedPhotoPath = "";
    private static volatile Bitmap cachedBackdropSample;
    private static volatile float cachedBackdropScaleX = 0.5f;
    private static volatile float cachedBackdropScaleY = 0.5f;
    private static volatile boolean cachedDarkMode;
    private static volatile String cachedBackdropSignature = "";

    private static final class WindowState {
        WeakReference<View> rootRef = new WeakReference<>(null);
        WeakReference<View> observedDecor = new WeakReference<>(null);
        Drawable originalRootBg;
        Drawable originalWindowBg;
        boolean windowBgModified;
        boolean windowBlurApplied;
        boolean applied;
        boolean structureDirty = true;
        long lastApplyMs;
        ViewTreeObserver preDrawTree;
        ViewTreeObserver.OnPreDrawListener preDrawObserver;
        View.OnLayoutChangeListener decorLayoutObserver;
        SensorManager sensorManager;
        SensorEventListener tiltListener;
        final Map<View, Drawable> modifiedSurfaces = new WeakHashMap<>();
        final Map<View, Drawable> modifiedKeys = new WeakHashMap<>();
        final Map<ImageView, Integer> modifiedImageAlphas = new WeakHashMap<>();
        final Map<View, android.content.res.ColorStateList> modifiedHeaderTexts = new WeakHashMap<>();
        final Map<ImageView, Boolean> modifiedHeaderIcons = new WeakHashMap<>();
    }

    private ExpressiveKeyboardRuntime() {
    }

    public static boolean isEnabled() {
        return ExpressiveSettings.isEnabledRuntime();
    }

    public static void onStartInputView(Object receiver) {
        if (receiver instanceof InputMethodService ims) {
            activeService = new WeakReference<>(ims);
            Dialog dialog = ims.getWindow();
            if (dialog != null && dialog.getWindow() != null) {
                if (!isEnabled()) {
                    restoreWindow(dialog.getWindow());
                    return;
                }
                applyToWindow(dialog.getWindow(), ims, true);
            }
        }
    }

    public static void afterConfigureWindow(Window window) {
        if (window == null) return;
        if (!isEnabled()) {
            restoreWindow(window);
            return;
        }
        applyToWindow(window, window.getContext(), true);
    }

    public static void onInputWindowHidden(Window window) {
        if (window == null) return;
        WindowState state;
        synchronized (STATES) {
            state = STATES.get(window);
        }
        if (state != null) {
            detachSensors(state);
        }
    }

    public static void afterSoftKeyBound(Object receiver, Object metadata) {
        if (receiver instanceof View softKeyView) {
            afterSoftKeyBound(softKeyView);
        }
    }

    public static void invalidateCache() {
        snapshotLoadedAtMs = 0L;
        cachedBackdropSignature = "";
    }

    public static void afterSoftKeyBound(View softKeyView) {
        if (softKeyView == null || !isEnabled()) return;
        Context ctx = softKeyView.getContext();
        if (!GboardFlagRuntimeContext.isUserUnlocked(ctx)) return;
        ExpressiveConfig.Snapshot snap = loadSnapshot(ctx, false);
        if (!snap.enabled) return;
        boolean dark = isDarkMode(ctx, snap);
        ExpressiveSkinModel.ParsedSkin skin = ExpressiveSkinModel.resolveForSnapshot(ctx, snap, dark);
        View root = findEnclosingRoot(softKeyView);
        if (root == null) root = activeRootRef.get();

        SoftKeyRole role = detectSoftKeyRole(softKeyView);
        ExpressiveSkinModel.KeyStyle ks = skin.resolveKeyStyle(role.isAction, role.isFunc, role.isSpace);
        ExpressiveFontManager.applyToSoftKeyView(softKeyView, snap, skin, ks, role.isAction, role.isFunc);

        WindowState state = findStateForRoot(root);
        ExpressiveOverlayView overlay = root instanceof ViewGroup rg ? rg.findViewById(OVERLAY_VIEW_ID) : null;
        ExpressiveGlOverlayView glView = root instanceof ViewGroup rg ? rg.findViewById(GL_VIEW_ID) : null;
        styleSoftKeyTargets(softKeyView, root, snap, skin, role, dark, overlay, glView, state);
    }

    private static ExpressiveConfig.Snapshot loadSnapshot(Context context) {
        return loadSnapshot(context, false);
    }

    private static ExpressiveConfig.Snapshot loadSnapshot(Context context, boolean force) {
        long now = SystemClock.uptimeMillis();
        if (!force && cachedSnapshot != null && now - snapshotLoadedAtMs < 1500L) {
            return cachedSnapshot;
        }
        try {
            SharedPreferences prefs = GboardFlagRuntimeContext.preferencesOrNull();
            ExpressiveConfig.Snapshot snap = ExpressiveSettings.readSnapshot(prefs);
            cachedSnapshot = snap;
            snapshotLoadedAtMs = now;
            return snap;
        } catch (Throwable ignored) {
            return cachedSnapshot != null ? cachedSnapshot : ExpressiveSettings.defaultSnapshot();
        }
    }

    private static void applyToWindow(Window window, Context context, boolean force) {
        if (window == null || context == null || !GboardFlagRuntimeContext.isUserUnlocked(context)) {
            return;
        }
        ExpressiveConfig.Snapshot snap = loadSnapshot(context, force);
        if (!snap.enabled) {
            restoreWindow(window);
            return;
        }
        View decor = window.getDecorView();
        if (decor == null) return;

        WindowState state;
        synchronized (STATES) {
            state = STATES.get(window);
            if (state == null) {
                state = new WindowState();
                STATES.put(window, state);
            }
        }
        installDecorObservers(window, context, decor, state);

        View root = findKeyboardRoot(decor);
        if (root == null) {
            state.structureDirty = true;
            return;
        }
        long now = SystemClock.uptimeMillis();
        if (!force && !state.structureDirty && state.applied && state.rootRef.get() == root
                && now - state.lastApplyMs < FULL_REFRESH_THROTTLE_MS) {
            return;
        }

        if (state.rootRef.get() != root) {
            state.originalRootBg = root.getBackground();
            if (!state.windowBgModified) {
                state.originalWindowBg = decor.getBackground();
            }
            state.rootRef = new WeakReference<>(root);
        }
        activeRootRef = new WeakReference<>(root);

        boolean dark = isDarkMode(context, snap);
        cachedDarkMode = dark;
        ExpressiveSkinModel.ParsedSkin skin = ExpressiveSkinModel.resolveForSnapshot(context, snap, dark);
        float density = context.getResources().getDisplayMetrics().density;

        boolean hasPhoto = snap.photoPath != null && !snap.photoPath.isEmpty()
                && new File(snap.photoPath).isFile();
        boolean hasVideo = snap.videoPath != null && !snap.videoPath.isEmpty()
                && new File(snap.videoPath).isFile();
        boolean useWindowBlur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                && snap.windowBlurRadiusPx > 0
                && canUseBackgroundBlur(context)
                && isBoundedSurface(window, decor)
                && !hasPhoto && !hasVideo;

        if (useWindowBlur && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            try {
                window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                window.setBackgroundBlurRadius(snap.windowBlurRadiusPx);
                state.windowBgModified = true;
                state.windowBlurApplied = true;
            } catch (Throwable ignored) {
                useWindowBlur = false;
            }
        } else if (state.windowBlurApplied) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                try {
                    window.setBackgroundBlurRadius(0);
                } catch (Throwable ignored) {
                }
            }
            if (state.windowBgModified) {
                decor.setBackground(state.originalWindowBg);
                state.windowBgModified = false;
            }
            state.windowBlurApplied = false;
        }

        Bitmap photoBmp = loadPhotoBitmapIfNeeded(snap);
        Drawable backdrop = new BackdropDrawable(snap, skin, photoBmp, density, useWindowBlur);
        root.setBackground(backdrop);

        // Render an offscreen backdrop sample for AGSL Liquid Glass key refraction
        int rootW = root.getWidth();
        int rootH = root.getHeight();
        if (rootW > 0 && rootH > 0) {
            int sw = Math.min(360, Math.max(64, rootW / 2));
            int sh = Math.min(220, Math.max(64, rootH / 2));
            String sig = skin.id + "|" + dark + "|" + sw + "x" + sh + "|" + snap.keyboardOpacityPercent
                    + "|" + snap.customBackgroundColor + "|" + snap.photoPath;
            if (cachedBackdropSample == null || !sig.equals(cachedBackdropSignature)) {
                Drawable sampleDrawable = useWindowBlur
                        ? new BackdropDrawable(snap, skin, photoBmp, density, false)
                        : backdrop;
                Bitmap sample = renderBackdropSample(sampleDrawable, sw, sh);
                if (sample != null) {
                    cachedBackdropSample = sample;
                    cachedBackdropScaleX = sw / (float) rootW;
                    cachedBackdropScaleY = sh / (float) rootH;
                    cachedBackdropSignature = sig;
                }
            }
        }

        if (root instanceof ViewGroup group) {
            reconcileVideoBackdrop(group, snap);
            ExpressiveGlOverlayView glView = reconcileGlOverlay(group, snap, skin);
            ExpressiveOverlayView overlay = reconcileOverlayView(group, snap, skin);
            applyToSubtree(decor, group, snap, skin, cachedBackdropSample,
                    cachedBackdropScaleX, cachedBackdropScaleY, dark, overlay, glView, state, false, false);
        }

        if (Build.VERSION.SDK_INT >= 33 && snap.shaderWaveEnabled && snap.shaderWavePower > 0) {
            try {
                RuntimeShader rs = new RuntimeShader(WAVE_AGSL);
                rs.setFloatUniform("iTime", (SystemClock.uptimeMillis() % 60000L) / 1000f);
                rs.setFloatUniform("power", snap.shaderWavePower * density * 0.5f);
                root.setRenderEffect(RenderEffect.createRuntimeShaderEffect(rs, "content"));
            } catch (Throwable ignored) {
            }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            root.setRenderEffect(null);
        }

        if (snap.tiltParallaxEnabled) {
            attachTiltParallax(context, root, state, snap.tiltParallaxPower * density);
        } else {
            detachSensors(state);
            root.setTranslationX(0f);
            root.setTranslationY(0f);
        }

        state.structureDirty = false;
        state.lastApplyMs = now;
        state.applied = true;
    }

    public static void restoreWindow(Window window) {
        if (window == null) return;
        WindowState state;
        synchronized (STATES) {
            state = STATES.get(window);
        }
        if (state == null) return;
        detachObservers(state);
        detachSensors(state);

        if (state.applied) {
            View root = state.rootRef.get();
            if (root != null) {
                if (state.originalRootBg != null) {
                    root.setBackground(state.originalRootBg);
                }
                root.setTranslationX(0f);
                root.setTranslationY(0f);
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    root.setRenderEffect(null);
                }
                if (root instanceof ViewGroup group) {
                    removeChildIfPresent(group, OVERLAY_VIEW_ID);
                    removeChildIfPresent(group, GL_VIEW_ID);
                    removeChildIfPresent(group, VIDEO_VIEW_ID);
                }
            }
            for (Map.Entry<View, Drawable> e : state.modifiedSurfaces.entrySet()) {
                View v = e.getKey();
                if (v != null && e.getValue() != null) {
                    v.setBackground(e.getValue());
                }
            }
            state.modifiedSurfaces.clear();

            for (Map.Entry<View, Drawable> e : state.modifiedKeys.entrySet()) {
                View v = e.getKey();
                if (v != null) {
                    Drawable orig = e.getValue();
                    v.setBackground(orig);
                    v.setTag(TAG_ORIG_BG, null);
                    v.setScaleX(1f);
                    v.setScaleY(1f);
                    v.setTranslationY(0f);
                    v.setRotation(0f);
                    v.setAlpha(1f);
                    ExpressiveFontManager.restoreSoftKeyTree(v, 0);
                }
            }
            state.modifiedKeys.clear();

            for (Map.Entry<ImageView, Integer> e : state.modifiedImageAlphas.entrySet()) {
                ImageView iv = e.getKey();
                if (iv != null && e.getValue() != null) {
                    iv.setImageAlpha(e.getValue());
                    iv.setTag(TAG_ORIG_IMG_ALPHA, null);
                }
            }
            state.modifiedImageAlphas.clear();

            for (Map.Entry<View, android.content.res.ColorStateList> e : state.modifiedHeaderTexts.entrySet()) {
                View v = e.getKey();
                if (v instanceof TextView tv) {
                    if (e.getValue() != null) {
                        tv.setTextColor(e.getValue());
                    }
                    tv.setTag(TAG_HEADER_TINTED, null);
                }
            }
            state.modifiedHeaderTexts.clear();

            for (ImageView iv : state.modifiedHeaderIcons.keySet()) {
                if (iv != null) {
                    iv.clearColorFilter();
                    iv.setTag(TAG_HEADER_TINTED, null);
                }
            }
            state.modifiedHeaderIcons.clear();
        }

        View decor = window.getDecorView();
        if (decor != null && state.windowBgModified) {
            decor.setBackground(state.originalWindowBg);
            state.windowBgModified = false;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && state.windowBlurApplied) {
            try {
                window.setBackgroundBlurRadius(0);
            } catch (Throwable ignored) {
            }
            state.windowBlurApplied = false;
        }
        state.applied = false;
    }

    private static void installDecorObservers(Window window, Context context, View decor,
            WindowState state) {
        installPreDrawObserver(window, context, decor, state);
        if (state.observedDecor.get() == decor && state.decorLayoutObserver != null) {
            return;
        }
        if (state.observedDecor.get() != null && state.decorLayoutObserver != null) {
            state.observedDecor.get().removeOnLayoutChangeListener(state.decorLayoutObserver);
        }
        View.OnLayoutChangeListener listener = (v, left, top, right, bottom,
                oldLeft, oldTop, oldRight, oldBottom) -> {
            state.structureDirty = true;
            if (state.preDrawTree != v.getViewTreeObserver()) {
                installPreDrawObserver(window, context, v, state);
            }
        };
        decor.addOnLayoutChangeListener(listener);
        state.observedDecor = new WeakReference<>(decor);
        state.decorLayoutObserver = listener;
    }

    private static void installPreDrawObserver(Window window, Context context, View decor,
            WindowState state) {
        ViewTreeObserver tree = decor.getViewTreeObserver();
        if (state.preDrawTree == tree) return;
        if (state.preDrawTree != null && state.preDrawTree.isAlive() && state.preDrawObserver != null) {
            state.preDrawTree.removeOnPreDrawListener(state.preDrawObserver);
        }
        if (state.preDrawObserver != null) {
            tree.removeOnPreDrawListener(state.preDrawObserver);
        }
        ViewTreeObserver.OnPreDrawListener listener = () -> {
            try {
                if (isEnabled() && (state.structureDirty || !state.applied)) {
                    applyToWindow(window, context, false);
                }
            } catch (Throwable ignored) {
            }
            return true;
        };
        tree.addOnPreDrawListener(listener);
        state.preDrawTree = tree;
        state.preDrawObserver = listener;
    }

    private static void detachObservers(WindowState state) {
        if (state.preDrawTree != null && state.preDrawTree.isAlive() && state.preDrawObserver != null) {
            state.preDrawTree.removeOnPreDrawListener(state.preDrawObserver);
        }
        View decor = state.observedDecor.get();
        if (decor != null) {
            if (state.preDrawObserver != null) {
                ViewTreeObserver current = decor.getViewTreeObserver();
                if (current.isAlive()) current.removeOnPreDrawListener(state.preDrawObserver);
            }
            if (state.decorLayoutObserver != null) {
                decor.removeOnLayoutChangeListener(state.decorLayoutObserver);
            }
        }
        state.preDrawTree = null;
        state.preDrawObserver = null;
        state.decorLayoutObserver = null;
        state.observedDecor = new WeakReference<>(null);
    }

    private static void applyToSubtree(
            View current,
            ViewGroup root,
            ExpressiveConfig.Snapshot snap,
            ExpressiveSkinModel.ParsedSkin skin,
            Bitmap backdropSample,
            float scaleX,
            float scaleY,
            boolean dark,
            ExpressiveOverlayView overlay,
            ExpressiveGlOverlayView glView,
            WindowState state,
            boolean inHeaderSurface,
            boolean inStyledKey) {
        if (current == null) return;
        int id = current.getId();
        if (id == OVERLAY_VIEW_ID || id == GL_VIEW_ID || id == VIDEO_VIEW_ID) return;

        String tag = current.getTag() instanceof String ? (String) current.getTag() : "";
        boolean headerSurface = inHeaderSurface
                || tag.contains(".keyboard-header-area")
                || tag.startsWith(".candidates-area");
        if (current != root && isThemeSurfaceTag(tag)) {
            clearThemeSurfaceBackground(current, state);
        }

        boolean isKeyTarget = false;
        if (isMicProtectionTag(tag) && current instanceof ImageView iv) {
            hideStockImageFill(iv, state);
        } else if (isTargetKeyTag(tag)) {
            isKeyTarget = true;
            View softKeyOwner = findEnclosingSoftKey(current, root);
            SoftKeyRole role = detectRoleForTagAndOwner(tag, softKeyOwner);
            ExpressiveSkinModel.KeyStyle ks = skin.resolveKeyStyle(role.isAction, role.isFunc, role.isSpace);
            styleKeyView(current, softKeyOwner, root, snap, skin, ks, role,
                    backdropSample, scaleX, scaleY, dark, overlay, glView, state);
            if (softKeyOwner != null) {
                ExpressiveFontManager.applyToSoftKeyView(softKeyOwner, snap, skin, ks,
                        role.isAction, role.isFunc);
            } else {
                ExpressiveFontManager.applyToSoftKeyView(current, snap, skin, ks,
                        role.isAction, role.isFunc);
            }
        } else if (headerSurface && !inStyledKey && !(current instanceof ViewGroup)) {
            applyHeaderContentContrast(current, skin, state);
        }

        boolean nextInKey = inStyledKey || isKeyTarget;
        if (current instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                applyToSubtree(group.getChildAt(i), root, snap, skin, backdropSample,
                        scaleX, scaleY, dark, overlay, glView, state, headerSurface, nextInKey);
            }
        }
    }

    private static void applyHeaderContentContrast(View view, ExpressiveSkinModel.ParsedSkin skin,
            WindowState state) {
        if (view == null || skin == null) return;
        if (view instanceof TextView tv) {
            if (tv.getTag(TAG_HEADER_TINTED) == null && state != null && tv.getTextColors() != null) {
                state.modifiedHeaderTexts.put(tv, tv.getTextColors());
            }
            tv.setTag(TAG_HEADER_TINTED, Boolean.TRUE);
            tv.setTextColor(skin.keyTextColor);
        } else if (view instanceof ImageView iv) {
            String tag = iv.getTag() instanceof String ? (String) iv.getTag() : "";
            if (!tag.contains(".background-icon") && iv.getDrawable() != null) {
                iv.setColorFilter(skin.keyTextColor, android.graphics.PorterDuff.Mode.SRC_IN);
                iv.setTag(TAG_HEADER_TINTED, Boolean.TRUE);
                if (state != null) {
                    state.modifiedHeaderIcons.put(iv, Boolean.TRUE);
                }
            }
        }
    }

    private static void styleSoftKeyTargets(
            View view,
            View root,
            ExpressiveConfig.Snapshot snap,
            ExpressiveSkinModel.ParsedSkin skin,
            SoftKeyRole parentRole,
            boolean dark,
            ExpressiveOverlayView overlay,
            ExpressiveGlOverlayView glView,
            WindowState state) {
        if (view == null) return;
        String tag = view.getTag() instanceof String ? (String) view.getTag() : "";
        if (isMicProtectionTag(tag) && view instanceof ImageView iv) {
            hideStockImageFill(iv, state);
        } else if (isTargetKeyTag(tag)) {
            SoftKeyRole role = refineRoleFromTag(tag, parentRole);
            ExpressiveSkinModel.KeyStyle ks = skin.resolveKeyStyle(role.isAction, role.isFunc, role.isSpace);
            styleKeyView(view, findEnclosingSoftKey(view, root), root, snap, skin, ks, role,
                    cachedBackdropSample, cachedBackdropScaleX, cachedBackdropScaleY,
                    dark, overlay, glView, state);
            return;
        }
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                styleSoftKeyTargets(group.getChildAt(i), root, snap, skin, parentRole,
                        dark, overlay, glView, state);
            }
        }
    }

    private static void clearThemeSurfaceBackground(View view, WindowState state) {
        Drawable bg = view.getBackground();
        if (bg == null) return;
        if (bg instanceof ColorDrawable cd && Color.alpha(cd.getColor()) == 0) return;
        if (state != null && !state.modifiedSurfaces.containsKey(view)) {
            state.modifiedSurfaces.put(view, bg);
        }
        view.setBackground(new ColorDrawable(Color.TRANSPARENT));
    }

    private static void hideStockImageFill(ImageView iv, WindowState state) {
        if (iv.getTag(TAG_ORIG_IMG_ALPHA) == null) {
            int prev = iv.getImageAlpha();
            iv.setTag(TAG_ORIG_IMG_ALPHA, prev);
            if (state != null) {
                state.modifiedImageAlphas.put(iv, prev);
            }
        }
        if (iv.getImageAlpha() != 0) {
            iv.setImageAlpha(0);
        }
    }

    private static void styleKeyView(
            View keyCapView,
            View softKeyOwner,
            View root,
            ExpressiveConfig.Snapshot snap,
            ExpressiveSkinModel.ParsedSkin skin,
            ExpressiveSkinModel.KeyStyle ks,
            SoftKeyRole role,
            Bitmap backdropSample,
            float scaleX,
            float scaleY,
            boolean dark,
            ExpressiveOverlayView overlay,
            ExpressiveGlOverlayView glView,
            WindowState state) {
        float density = keyCapView.getResources().getDisplayMetrics().density;
        String tag = keyCapView.getTag() instanceof String ? (String) keyCapView.getTag() : "";
        if (keyCapView.getVisibility() != View.VISIBLE) {
            return;
        }
        Drawable bg = keyCapView.getBackground();
        if (!(bg instanceof ExpressiveKeyDrawable)) {
            if (isTransparentKeyPlaceholder(keyCapView, tag, bg)) {
                return;
            }
        }
        if (role.isAction && keyCapView instanceof ImageView iv) {
            hideStockImageFill(iv, state);
        }

        int[] origin = computeOriginInRoot(root, keyCapView);
        ExpressiveKeyDrawable drawable;
        if (!(bg instanceof ExpressiveKeyDrawable)) {
            if (keyCapView.getTag(TAG_ORIG_BG) == null && bg != null) {
                keyCapView.setTag(TAG_ORIG_BG, bg);
                if (state != null) {
                    state.modifiedKeys.put(keyCapView, bg);
                }
            }
            drawable = new ExpressiveKeyDrawable(
                    snap, skin, ks, role.isAction, role.isFunc, role.isSpace, density);
            applyStockPadding(drawable, bg, density);
            drawable.setSquareAccent(role.isSquareAccent);
            drawable.setBackdrop(backdropSample, scaleX, scaleY, origin[0], origin[1], dark);
            keyCapView.setBackground(drawable);
        } else {
            drawable = (ExpressiveKeyDrawable) bg;
            drawable.updateConfig(snap, skin, ks, role.isAction, role.isFunc, role.isSpace, density);
            drawable.setSquareAccent(role.isSquareAccent);
            drawable.setBackdrop(backdropSample, scaleX, scaleY, origin[0], origin[1], dark);
        }

        View animTarget = softKeyOwner != null ? softKeyOwner : keyCapView;
        if (state != null && softKeyOwner != null && !state.modifiedKeys.containsKey(softKeyOwner)) {
            state.modifiedKeys.put(softKeyOwner, softKeyOwner.getBackground());
        }
        installPressHook(keyCapView, animTarget, drawable, overlay, glView,
                role.isAction || role.isSpace);
    }

    private static boolean isTransparentKeyPlaceholder(View view, String tag, Drawable bg) {
        if (view instanceof ImageView iv && tag.contains(".background-icon")) {
            return iv.getDrawable() == null || iv.getImageAlpha() == 0;
        }
        if (bg == null) {
            return true;
        }
        Drawable unwrapped = unwrapDrawable(bg);
        if (unwrapped instanceof ColorDrawable cd && Color.alpha(cd.getColor()) == 0) {
            return true;
        }
        return bg.getOpacity() == PixelFormat.TRANSPARENT && unwrapped == null;
    }

    private static void applyStockPadding(ExpressiveKeyDrawable drawable, Drawable origBg,
            float density) {
        if (origBg == null) return;
        Rect fullPad = new Rect();
        boolean hasFull = origBg.getPadding(fullPad);
        if (hasFull) {
            drawable.setContentPadding(fullPad.left, fullPad.top, fullPad.right, fullPad.bottom);
        }
        Rect outerGap = new Rect();
        Drawable unwrapped = unwrapDrawable(origBg);
        if (unwrapped instanceof InsetDrawable) {
            unwrapped.getPadding(outerGap);
        } else if (hasFull) {
            outerGap.set(fullPad);
        }
        int maxH = Math.round(4.5f * density);
        int maxV = Math.round(5.5f * density);
        int padL = Math.min(outerGap.left, maxH);
        int padT = Math.min(outerGap.top, maxV);
        int padR = Math.min(outerGap.right, maxH);
        int padB = Math.min(outerGap.bottom, maxV);
        if (padL > 0 || padT > 0 || padR > 0 || padB > 0) {
            drawable.setStockPadding(padL, padT, padR, padB);
        }
    }

    private static Drawable unwrapDrawable(Drawable d) {
        for (int i = 0; i < 8 && d != null; i++) {
            if (d instanceof InsetDrawable) return d;
            if (d instanceof DrawableWrapper dw) {
                d = dw.getDrawable();
            } else if (d instanceof RippleDrawable rd) {
                Drawable bg = rd.findDrawableByLayerId(android.R.id.background);
                if (bg == null || bg == d) break;
                d = bg;
            } else if (d instanceof LayerDrawable ld && ld.getNumberOfLayers() > 0) {
                d = ld.getDrawable(0);
            } else {
                break;
            }
        }
        return d;
    }

    private static int[] computeOriginInRoot(View root, View target) {
        if (root instanceof ViewGroup rg && target != null) {
            try {
                Rect r = new Rect(0, 0, target.getWidth(), target.getHeight());
                rg.offsetDescendantRectToMyCoords(target, r);
                return new int[]{r.left, r.top};
            } catch (IllegalArgumentException ignored) {
            }
        }
        int x = 0;
        int y = 0;
        View cur = target;
        while (cur != null && cur != root) {
            x += cur.getLeft();
            y += cur.getTop();
            ViewParent p = cur.getParent();
            cur = p instanceof View ? (View) p : null;
        }
        return new int[]{x, y};
    }

    private static void installPressHook(
            View keyCapView,
            View animTarget,
            ExpressiveKeyDrawable drawable,
            ExpressiveOverlayView overlay,
            ExpressiveGlOverlayView glView,
            boolean isSpecialKey) {
        drawable.setPressStateListener(pressed -> {
            ExpressiveConfig.Snapshot liveSnap = loadSnapshot(keyCapView.getContext());
            if (!liveSnap.enabled) return;
            animateKeyPress(animTarget, liveSnap.pressAnimPreset, liveSnap.animSpeedPercent, pressed);
            if (!pressed) return;
            ExpressiveAudioHapticsEngine.onKeyDown(keyCapView.getContext(), liveSnap, isSpecialKey);
            float cx = drawable.getKeyOriginX() + keyCapView.getWidth() * 0.5f;
            float cy = drawable.getKeyOriginY() + keyCapView.getHeight() * 0.5f;
            if (overlay != null) {
                overlay.onTouchPoint(cx, cy, true);
            }
            if (glView != null && glView.getWidth() > 0 && glView.getHeight() > 0) {
                glView.setTouchNormalized(cx / glView.getWidth(), cy / glView.getHeight());
            }
            ExpressivePluginScriptEngine.dispatchEvent(
                    keyCapView.getContext(),
                    GboardFlagRuntimeContext.preferencesOrNull(),
                    "key",
                    "",
                    cx,
                    cy);
        });

        if (!Boolean.TRUE.equals(animTarget.getTag(TAG_PRESS_HOOKED))) {
            animTarget.setTag(TAG_PRESS_HOOKED, Boolean.TRUE);
            animTarget.setOnTouchListener((v, event) -> {
                if (event.getActionMasked() == MotionEvent.ACTION_MOVE && overlay != null) {
                    ExpressiveConfig.Snapshot liveSnap = loadSnapshot(v.getContext());
                    if (liveSnap.enabled && liveSnap.touchTrailEnabled) {
                        int[] pt = computeOriginInRoot(activeRootRef.get(), v);
                        overlay.onTouchPoint(pt[0] + event.getX(), pt[1] + event.getY(), false);
                    }
                }
                return false;
            });
        }
    }

    private static void animateKeyPress(View view, ExpressiveConfig.PressAnimPreset anim,
            int speedPercent, boolean down) {
        if (view == null || anim == ExpressiveConfig.PressAnimPreset.NONE) return;
        float speedFactor = 100f / Math.max(25, speedPercent);
        long dur = Math.round((down ? 75f : 190f) * speedFactor);
        float density = view.getResources().getDisplayMetrics().density;
        if (view.getWidth() > 0 && view.getHeight() > 0) {
            view.setPivotX(view.getWidth() * 0.5f);
            view.setPivotY(view.getHeight() * 0.5f);
        }
        if (down) {
            view.animate()
                    .scaleX(anim.scaleX)
                    .scaleY(anim.scaleY)
                    .translationY(anim.liftDp * density)
                    .rotation(anim.rotateDeg)
                    .alpha(anim.alpha)
                    .setDuration(dur)
                    .start();
        } else {
            view.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .translationY(0f)
                    .rotation(0f)
                    .alpha(1f)
                    .setInterpolator(new OvershootInterpolator(1.2f * (1f - anim.damping + 0.3f)))
                    .setDuration(dur)
                    .start();
        }
    }

    private static final class SoftKeyRole {
        final boolean isAction;
        final boolean isFunc;
        final boolean isSpace;
        final boolean isSquareAccent;

        SoftKeyRole(boolean isAction, boolean isFunc, boolean isSpace, boolean isSquareAccent) {
            this.isAction = isAction;
            this.isFunc = isFunc;
            this.isSpace = isSpace;
            this.isSquareAccent = isSquareAccent;
        }
    }

    private static SoftKeyRole detectSoftKeyRole(View softKeyView) {
        if (softKeyView == null) return new SoftKeyRole(false, false, false, false);
        StringBuilder tags = new StringBuilder();
        collectTagHints(softKeyView, tags, 0);
        String allTags = tags.toString();
        boolean isAction = allTags.contains(".for-action-key");
        boolean isSpace = allTags.contains(".space_bar");
        boolean isSquareAccent = !isAction && !isSpace
                && (allTags.contains(".for-mic") || allTags.contains(".access-point-menu-icon"));
        boolean isFunc = !isAction && !isSpace
                && (isSquareAccent || allTags.contains(".dark") || allTags.contains("func")
                || isFunctionKeyContainer(softKeyView));
        return new SoftKeyRole(isAction, isFunc, isSpace, isSquareAccent);
    }

    private static void collectTagHints(View v, StringBuilder out, int depth) {
        if (v == null || depth > 4) return;
        if (v.getTag() instanceof String s && !s.isEmpty()) {
            out.append(' ').append(s);
        }
        if (v instanceof ViewGroup g) {
            for (int i = 0; i < g.getChildCount(); i++) {
                collectTagHints(g.getChildAt(i), out, depth + 1);
            }
        }
    }

    private static SoftKeyRole detectRoleForTagAndOwner(String tag, View owner) {
        SoftKeyRole base = owner != null ? detectSoftKeyRole(owner)
                : new SoftKeyRole(false, false, false, false);
        return refineRoleFromTag(tag, base);
    }

    private static SoftKeyRole refineRoleFromTag(String tag, SoftKeyRole base) {
        boolean isAction = base.isAction || tag.contains(".for-action-key");
        boolean isSpace = base.isSpace || tag.contains(".space_bar");
        boolean isSquareAccent = !isAction && !isSpace
                && (base.isSquareAccent || tag.contains(".for-mic")
                || tag.contains(".access-point-menu-icon"));
        boolean isFunc = !isAction && !isSpace
                && (base.isFunc || isSquareAccent || tag.contains(".dark") || tag.contains("func"));
        return new SoftKeyRole(isAction, isFunc, isSpace, isSquareAccent);
    }

    private static boolean isFunctionKeyContainer(View softKeyView) {
        if (softKeyView == null) return false;
        int id = softKeyView.getId();
        if (id != View.NO_ID) {
            Boolean cached = FUNC_ID_CACHE.get(id);
            if (cached != null) return cached;
            boolean byName = false;
            try {
                String entry = softKeyView.getResources().getResourceEntryName(id);
                if (entry != null) {
                    String lower = entry.toLowerCase();
                    byName = lower.contains("shift") || lower.contains("del")
                            || lower.contains("backspace") || lower.contains("symbol")
                            || lower.contains("switch") || lower.contains("smiley")
                            || lower.contains("emoji") || lower.contains("globe")
                            || lower.contains("language") || lower.contains("tab")
                            || lower.contains("mic");
                }
            } catch (Throwable ignored) {
            }
            if (byName) {
                FUNC_ID_CACHE.put(id, Boolean.TRUE);
                return true;
            }
        }
        // Icon-only keys without a primary letter label (e.g., Shift, Backspace, Globe)
        boolean[] flags = new boolean[2]; // [hasText, hasIcon]
        inspectContentShape(softKeyView, flags, 0);
        return !flags[0] && flags[1];
    }

    private static void inspectContentShape(View v, boolean[] flags, int depth) {
        if (v == null || depth > 4) return;
        if (v instanceof TextView tv && tv.getVisibility() == View.VISIBLE) {
            CharSequence txt = tv.getText();
            if (txt != null && txt.length() > 0) flags[0] = true;
        } else if (v instanceof ImageView iv && iv.getVisibility() == View.VISIBLE) {
            String tag = iv.getTag() instanceof String ? (String) iv.getTag() : "";
            if (!tag.contains(".background-icon") && iv.getDrawable() != null) {
                flags[1] = true;
            }
        } else if (v instanceof ViewGroup g) {
            for (int i = 0; i < g.getChildCount(); i++) {
                inspectContentShape(g.getChildAt(i), flags, depth + 1);
            }
        }
    }

    private static View findEnclosingSoftKey(View view, View root) {
        View cur = view;
        while (cur != null && cur != root) {
            String name = cur.getClass().getName();
            if (name.endsWith("SoftKeyView")) {
                return cur;
            }
            ViewParent p = cur.getParent();
            cur = p instanceof View ? (View) p : null;
        }
        if (view != null && view.getParent() instanceof ViewGroup parent && parent != root) {
            String pTag = parent.getTag() instanceof String ? (String) parent.getTag() : "";
            if (!isThemeSurfaceTag(pTag) && parent.getChildCount() <= 8) {
                return parent;
            }
        }
        return null;
    }

    private static View findEnclosingRoot(View view) {
        View cur = view;
        while (cur != null) {
            if (cur.getTag() instanceof String tag) {
                if (tag.contains(KEYBOARD_ROOT_TAG) || tag.equals(FLOATING_KEYBOARD_ROOT_TAG)) {
                    return cur;
                }
            }
            ViewParent p = cur.getParent();
            cur = p instanceof View ? (View) p : null;
        }
        return null;
    }

    private static WindowState findStateForRoot(View root) {
        if (root == null) return null;
        synchronized (STATES) {
            for (WindowState s : STATES.values()) {
                if (s != null && s.rootRef.get() == root) {
                    return s;
                }
            }
        }
        return null;
    }

    private static boolean isThemeSurfaceTag(String tag) {
        if (tag == null || tag.isEmpty()) return false;
        return tag.equals(".keyboard-base-area")
                || tag.equals(".keyboard-base-area.keyboard-outline")
                || tag.contains(".keyboard-header-area")
                || tag.contains(".keyboard-body-area")
                || tag.startsWith(".candidates-area");
    }

    private static boolean isMicProtectionTag(String tag) {
        return tag != null && (tag.equals(".background-icon.for-mic-protection")
                || tag.startsWith(".background-icon.for-mic-protection."));
    }

    private static boolean isTargetKeyTag(String tag) {
        if (tag == null || tag.isEmpty() || tag.contains(".for-candidate-key")) return false;
        return tag.equals(".keytop") || tag.startsWith(".keytop.")
                || tag.equals(".space_bar") || tag.startsWith(".space_bar.")
                || tag.equals(".background-icon.for-mic") || tag.startsWith(".background-icon.for-mic.")
                || tag.equals(".access-point-menu-icon") || tag.startsWith(".access-point-menu-icon.")
                || tag.equals(".background-icon.for-action-key")
                || tag.startsWith(".background-icon.for-action-key.");
    }

    private static View findKeyboardRoot(View view) {
        if (view == null) return null;
        if (view.getTag() instanceof String tag) {
            if (tag.contains(KEYBOARD_ROOT_TAG) || tag.equals(FLOATING_KEYBOARD_ROOT_TAG)) {
                return view;
            }
        }
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                View found = findKeyboardRoot(group.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    private static boolean canUseBackgroundBlur(Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || context == null) {
            return false;
        }
        try {
            WindowManager wm = context.getSystemService(WindowManager.class);
            return wm != null && wm.isCrossWindowBlurEnabled();
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean isBoundedSurface(Window window, View decor) {
        if (window == null || decor == null) return false;
        int dh = decor.getResources().getDisplayMetrics().heightPixels;
        int sh = decor.getHeight();
        return sh <= 0 || dh <= 0 || sh < (dh * 0.85f);
    }

    private static ExpressiveOverlayView reconcileOverlayView(ViewGroup root,
            ExpressiveConfig.Snapshot snap, ExpressiveSkinModel.ParsedSkin skin) {
        ExpressiveOverlayView overlay = root.findViewById(OVERLAY_VIEW_ID);
        if (!snap.touchTrailEnabled && !snap.particlesEnabled) {
            if (overlay != null) root.removeView(overlay);
            return null;
        }
        if (overlay == null) {
            overlay = new ExpressiveOverlayView(root.getContext());
            overlay.setId(OVERLAY_VIEW_ID);
            root.addView(overlay, new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        }
        overlay.updateSnapshot(snap, skin.trailColor != null ? skin.trailColor : skin.accentColor);
        overlay.bringToFront();
        return overlay;
    }

    private static ExpressiveGlOverlayView reconcileGlOverlay(ViewGroup root,
            ExpressiveConfig.Snapshot snap, ExpressiveSkinModel.ParsedSkin skin) {
        ExpressiveGlOverlayView gl = root.findViewById(GL_VIEW_ID);
        if (!snap.glOverlayEnabled) {
            if (gl != null) root.removeView(gl);
            return null;
        }
        if (gl == null) {
            gl = new ExpressiveGlOverlayView(root.getContext());
            gl.setId(GL_VIEW_ID);
            root.addView(gl, 0, new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        }
        gl.configure(snap.glQualityFps, skin.accentColor);
        return gl;
    }

    private static void reconcileVideoBackdrop(ViewGroup root, ExpressiveConfig.Snapshot snap) {
        View existing = root.findViewById(VIDEO_VIEW_ID);
        if (snap.videoPath == null || snap.videoPath.isEmpty() || !new File(snap.videoPath).isFile()) {
            if (existing != null) root.removeView(existing);
            return;
        }
        if (existing != null) return;
        TextureView tv = new TextureView(root.getContext());
        tv.setId(VIDEO_VIEW_ID);
        tv.setAlpha(Math.max(0.1f, (100 - snap.videoDimPercent) / 100f));
        tv.setSurfaceTextureListener(new TextureView.SurfaceTextureListener() {
            private MediaPlayer player;

            @Override
            public void onSurfaceTextureAvailable(SurfaceTexture st, int w, int h) {
                try {
                    player = new MediaPlayer();
                    player.setDataSource(snap.videoPath);
                    player.setSurface(new Surface(st));
                    player.setLooping(true);
                    player.setVolume(0f, 0f);
                    player.prepareAsync();
                    player.setOnPreparedListener(MediaPlayer::start);
                } catch (Throwable ignored) {
                }
            }

            @Override public void onSurfaceTextureSizeChanged(SurfaceTexture st, int w, int h) { }
            @Override public boolean onSurfaceTextureDestroyed(SurfaceTexture st) {
                if (player != null) {
                    try { player.release(); } catch (Throwable ignored) { }
                    player = null;
                }
                return true;
            }
            @Override public void onSurfaceTextureUpdated(SurfaceTexture st) { }
        });
        root.addView(tv, 0, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    private static void removeChildIfPresent(ViewGroup root, int id) {
        View v = root.findViewById(id);
        if (v != null) root.removeView(v);
    }

    private static void attachTiltParallax(Context context, View root, WindowState state,
            float maxOffsetPx) {
        if (state.tiltListener != null) return;
        SensorManager sm = (SensorManager) context.getSystemService(Context.SENSOR_SERVICE);
        if (sm == null) return;
        Sensor accel = sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        if (accel == null) return;
        SensorEventListener listener = new SensorEventListener() {
            @Override
            public void onSensorChanged(SensorEvent event) {
                float tx = Math.max(-1f, Math.min(1f, -event.values[0] / 5f)) * maxOffsetPx;
                float ty = Math.max(-1f, Math.min(1f, (event.values[1] - 4f) / 5f)) * maxOffsetPx;
                root.setTranslationX(tx);
                root.setTranslationY(ty);
            }

            @Override public void onAccuracyChanged(Sensor sensor, int accuracy) { }
        };
        sm.registerListener(listener, accel, SensorManager.SENSOR_DELAY_UI);
        state.sensorManager = sm;
        state.tiltListener = listener;
    }

    private static void detachSensors(WindowState state) {
        if (state.sensorManager != null && state.tiltListener != null) {
            try {
                state.sensorManager.unregisterListener(state.tiltListener);
            } catch (Throwable ignored) {
            }
            state.tiltListener = null;
        }
    }

    private static boolean isDarkMode(Context context, ExpressiveConfig.Snapshot snap) {
        if (snap.themeMode == ExpressiveConfig.ColorThemeMode.DARK) return true;
        if (snap.themeMode == ExpressiveConfig.ColorThemeMode.LIGHT) return false;
        int night = context.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK;
        return night == Configuration.UI_MODE_NIGHT_YES;
    }

    private static Bitmap loadPhotoBitmapIfNeeded(ExpressiveConfig.Snapshot snap) {
        if (snap.photoPath == null || snap.photoPath.isEmpty()) return null;
        if (snap.photoPath.equals(cachedPhotoPath) && cachedPhotoBitmap != null
                && !cachedPhotoBitmap.isRecycled()) {
            return cachedPhotoBitmap;
        }
        File f = new File(snap.photoPath);
        if (!f.isFile()) return null;
        try {
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = 2;
            Bitmap bmp = BitmapFactory.decodeFile(f.getAbsolutePath(), opts);
            cachedPhotoPath = snap.photoPath;
            cachedPhotoBitmap = bmp;
            return bmp;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Bitmap renderBackdropSample(Drawable d, int sw, int sh) {
        try {
            Bitmap bmp = Bitmap.createBitmap(sw, sh, Bitmap.Config.ARGB_8888);
            Canvas c = new Canvas(bmp);
            d.setBounds(0, 0, sw, sh);
            d.draw(c);
            return bmp;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static final class BackdropDrawable extends Drawable {
        private final ExpressiveConfig.Snapshot snap;
        private final ExpressiveSkinModel.ParsedSkin skin;
        private final Bitmap photo;
        private final float density;
        private final boolean overWindowBlur;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        BackdropDrawable(ExpressiveConfig.Snapshot snap, ExpressiveSkinModel.ParsedSkin skin,
                Bitmap photo, float density, boolean overWindowBlur) {
            this.snap = snap;
            this.skin = skin;
            this.photo = photo;
            this.density = density;
            this.overWindowBlur = overWindowBlur;
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.width() <= 0 || b.height() <= 0) return;

            if (overWindowBlur) {
                float bgFactor = snap.keyboardOpacityPercent / 100f;
                int tint = skin.blurTint != null
                        ? ExpressiveConfig.Snapshot.withAlpha(skin.blurTint, bgFactor)
                        : ExpressiveConfig.Snapshot.withAlpha(skin.backgroundColor, 0.55f * bgFactor);
                paint.setShader(null);
                paint.setColor(tint);
                canvas.drawRect(b, paint);
            } else {
                ExpressiveSkinModel.SkinFill bg = skin.keyboardBackground;
                if (bg.kind == ExpressiveSkinModel.SkinFill.Kind.GRADIENT && bg.colors.length >= 2) {
                    double rad = Math.toRadians(bg.angle);
                    float dx = (float) Math.cos(rad) * b.width() * 0.5f;
                    float dy = (float) Math.sin(rad) * b.height() * 0.5f;
                    paint.setShader(new LinearGradient(
                            b.centerX() - dx, b.centerY() - dy,
                            b.centerX() + dx, b.centerY() + dy,
                            bg.colors, null, Shader.TileMode.CLAMP));
                    canvas.drawRect(b, paint);
                    paint.setShader(null);
                } else {
                    paint.setShader(null);
                    paint.setColor(bg.primaryColor());
                    canvas.drawRect(b, paint);
                }

                if (photo != null && !photo.isRecycled()) {
                    android.graphics.RectF dst = new android.graphics.RectF(b);
                    canvas.drawBitmap(photo, null, dst, paint);
                    if (snap.photoDimPercent > 0) {
                        paint.setColor(Color.argb(Math.round(255 * (snap.photoDimPercent / 100f)), 0, 0, 0));
                        canvas.drawRect(b, paint);
                    }
                }
            }

            for (ExpressiveSkinModel.SkinOrb orb : skin.orbs) {
                float cx = b.left + b.width() * orb.x;
                float cy = b.top + b.height() * orb.y;
                float r = Math.max(b.width(), b.height()) * orb.r;
                int orbCol = overWindowBlur
                        ? ExpressiveConfig.Snapshot.withAlpha(orb.color, 0.55f)
                        : orb.color;
                paint.setShader(new RadialGradient(cx, cy, r,
                        new int[]{orbCol, Color.TRANSPARENT}, null, Shader.TileMode.CLAMP));
                canvas.drawCircle(cx, cy, r, paint);
                paint.setShader(null);
            }

            if (skin.edgeColor != null) {
                paint.setShader(null);
                paint.setColor(skin.edgeColor);
                paint.setStrokeWidth(Math.max(1f, density));
                canvas.drawLine(b.left, b.top + density * 0.5f, b.right, b.top + density * 0.5f, paint);
            }
        }

        @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); }
        @Override public void setColorFilter(ColorFilter cf) { paint.setColorFilter(cf); }
        @Override @SuppressWarnings("deprecation") public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}
