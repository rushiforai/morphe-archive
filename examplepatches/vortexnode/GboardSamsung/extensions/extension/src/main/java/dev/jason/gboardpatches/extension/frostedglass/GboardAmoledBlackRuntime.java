package dev.jason.gboardpatches.extension.frostedglass;

import android.app.Dialog;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.DrawableWrapper;
import android.inputmethodservice.InputMethodService;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowInsetsController;
import android.view.WindowManager;

import androidx.annotation.RequiresApi;

import java.lang.ref.WeakReference;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.WeakHashMap;

import dev.jason.gboardpatches.extension.flagsettings.GboardFlagRuntimeContext;

/**
 * Applies a true AMOLED pure-black (#000000) keyboard/header/nav-bar background with subtle
 * charcoal keycaps (#141414) while preserving Material You action-key accents.
 * Supports both Android 12–15 Window navigation bar AND Android 16 (SDK 36) Gboard-painted
 * InputView navigation strip via rra.f(Window, rqz) interception.
 */
@RequiresApi(Build.VERSION_CODES.S)
public final class GboardAmoledBlackRuntime {
    static final int AMOLED_BACKGROUND_COLOR = 0xFF000000;
    static final int AMOLED_KEY_COLOR = 0xFF141414;

    private static final Map<Window, State> STATES = new WeakHashMap<>();
    private static final ThreadLocal<Boolean> REPLAYING = ThreadLocal.withInitial(() -> false);
    private static volatile PorterDuffColorFilter keyColorFilter;
    private static volatile NavParams cachedNavParams;

    private GboardAmoledBlackRuntime() {
    }

    private static PorterDuffColorFilter keyColorFilter() {
        PorterDuffColorFilter filter = keyColorFilter;
        if (filter == null) {
            filter = new PorterDuffColorFilter(AMOLED_KEY_COLOR, PorterDuff.Mode.SRC_IN);
            keyColorFilter = filter;
        }
        return filter;
    }

    static boolean shouldApply(Context context) {
        if (context == null || !GboardFlagRuntimeContext.isUserUnlocked(context)) {
            return false;
        }
        return shouldApplyForState(
                GboardFrostedGlassSettingsRuntime.isAmoledBlackEnabled(),
                GboardFrostedGlassSettingsRuntime.isEnabled(),
                isNightMode(context));
    }

    static boolean shouldApplyForState(
            boolean amoledEnabled,
            boolean frostedGlassEnabled,
            boolean nightMode) {
        return amoledEnabled && !frostedGlassEnabled && nightMode;
    }

    static boolean isNightMode(Context context) {
        if (context == null || context.getResources() == null
                || context.getResources().getConfiguration() == null) {
            return false;
        }
        return (context.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
    }

    static void afterConfigureWindow(Window window, boolean fullscreen, boolean candidatesOnly) {
        try {
            if (window == null) {
                return;
            }
            Context context = window.getContext();
            if (!GboardFlagRuntimeContext.isUserUnlocked(context)) {
                return;
            }
            if (fullscreen || candidatesOnly || !shouldApply(context)) {
                restore(window);
                return;
            }
            apply(window);
        } catch (Throwable t) {
            dev.jason.gboardpatches.extension.diagnostics.GboardLogManager.logError(
                    "AMOLED", "afterConfigureWindow", t);
        }
    }

    static void onWindowShown(Object receiver) {
        try {
            if (!(receiver instanceof InputMethodService service)) {
                return;
            }
            if (!GboardFlagRuntimeContext.isUserUnlocked(service)) {
                return;
            }
            Dialog dialog = service.getWindow();
            Window window = dialog == null ? null : dialog.getWindow();
            if (window == null) {
                return;
            }
            if (!shouldApply(service)) {
                restore(window);
                return;
            }
            apply(window);
        } catch (Throwable t) {
            dev.jason.gboardpatches.extension.diagnostics.GboardLogManager.logError(
                    "AMOLED", "onWindowShown", t);
        }
    }

    static void onWindowHidden(Object receiver) {
        try {
            if (!(receiver instanceof InputMethodService service)) {
                return;
            }
            if (!GboardFlagRuntimeContext.isUserUnlocked(service)) {
                return;
            }
            Dialog dialog = service.getWindow();
            Window window = dialog == null ? null : dialog.getWindow();
            if (window == null) {
                return;
            }
            if (!shouldApply(service)) {
                restore(window);
                return;
            }
            State state;
            synchronized (STATES) {
                state = STATES.get(window);
            }
            if (state != null) {
                detachLayoutListeners(state);
            }
        } catch (Throwable t) {
            dev.jason.gboardpatches.extension.diagnostics.GboardLogManager.logError(
                    "AMOLED", "onWindowHidden", t);
        }
    }

    /**
     * Intercepts Gboard's rra.f(Window, rqz) entry so Android 16's InputView nav strip and
     * Window navigation bar are natively painted pure #000000 with light icons.
     */
    static Object onApplyNavBarEntry(Window window, Object owner, Object params) {
        if (REPLAYING.get() || window == null || params == null) {
            return params;
        }
        try {
            Context context = window.getContext();
            if (!GboardFlagRuntimeContext.isUserUnlocked(context)) {
                return params;
            }
            State state = stateFor(window);
            state.navOwner = new WeakReference<>(owner);
            state.navMethod = resolveApplyMethod(owner, params);
            state.navOriginalParams = params;
            if (!shouldApply(context)) {
                return params;
            }
            state.navRewritten = true;
            return rewriteNavBarParams(params);
        } catch (Throwable t) {
            dev.jason.gboardpatches.extension.diagnostics.GboardLogManager.logError(
                    "AMOLED", "onApplyNavBarEntry", t);
            return params;
        }
    }

    static void onApplyNavBarExit(Window window) {
        if (REPLAYING.get() || window == null) {
            return;
        }
        try {
            if (!GboardFlagRuntimeContext.isUserUnlocked(window.getContext())) {
                return;
            }
            if (!shouldApply(window.getContext())) {
                return;
            }
            applyNavBarBlack(window, stateFor(window));
        } catch (Throwable t) {
            dev.jason.gboardpatches.extension.diagnostics.GboardLogManager.logError(
                    "AMOLED", "onApplyNavBarExit", t);
        }
    }

    static Object rewriteNavBarParams(Object original) throws ReflectiveOperationException {
        if (original == null) {
            return null;
        }
        NavParams fields = navParamsFor(original.getClass());
        int nav = fields.nav.getInt(original);
        int divider = fields.divider.getInt(original);
        Object origBody = fields.body.get(original);
        Object origHeader = fields.header.get(original);
        Object nextBody = fields.replaceOptionalInt(origBody, AMOLED_BACKGROUND_COLOR);
        Object nextHeader = fields.replaceOptionalInt(origHeader, AMOLED_BACKGROUND_COLOR);
        boolean light = fields.light.getBoolean(original);
        if (nav == AMOLED_BACKGROUND_COLOR
                && divider == AMOLED_BACKGROUND_COLOR
                && origBody == nextBody
                && origHeader == nextHeader
                && !light) {
            return original;
        }
        return fields.constructor.newInstance(
                AMOLED_BACKGROUND_COLOR,
                AMOLED_BACKGROUND_COLOR,
                nextBody,
                nextHeader,
                false);
    }

    private static void apply(Window window) {
        State state = stateFor(window);
        View decor = window.getDecorView();
        if (decor == null) {
            return;
        }
        replayNavBarIfCaptured(window, state, true);
        applyNavBarBlack(window, state);
        applyToHierarchy(decor, state);
        if (state.layoutListener == null) {
            View.OnLayoutChangeListener listener =
                    (v, l, t, r, b, ol, ot, or, ob) -> {
                        if (state.applyingLayout) {
                            return;
                        }
                        state.applyingLayout = true;
                        try {
                            if (shouldApply(window.getContext())) {
                                applyToHierarchy(decor, state);
                                applyNavBarBlack(window, state);
                            } else {
                                restore(window);
                            }
                        } catch (Throwable t1) {
                            dev.jason.gboardpatches.extension.diagnostics.GboardLogManager.logError(
                                    "AMOLED", "layoutListener", t1);
                        } finally {
                            state.applyingLayout = false;
                        }
                    };
            state.layoutListener = listener;
            state.observedDecor = decor;
            decor.addOnLayoutChangeListener(listener);
        }
        if (state.globalLayoutListener == null) {
            ViewTreeObserver.OnGlobalLayoutListener globalListener = () -> {
                if (state.applyingLayout) {
                    return;
                }
                state.applyingLayout = true;
                try {
                    if (shouldApply(window.getContext())) {
                        applyToHierarchy(decor, state);
                        applyNavBarBlack(window, state);
                    } else {
                        restore(window);
                    }
                } catch (Throwable t1) {
                    dev.jason.gboardpatches.extension.diagnostics.GboardLogManager.logError(
                            "AMOLED", "globalLayoutListener", t1);
                } finally {
                    state.applyingLayout = false;
                }
            };
            ViewTreeObserver vto = decor.getViewTreeObserver();
            if (vto != null && vto.isAlive()) {
                vto.addOnGlobalLayoutListener(globalListener);
                state.globalLayoutListener = globalListener;
                state.observedDecor = decor;
            }
        }
    }

    private static void detachLayoutListeners(State state) {
        if (state.observedDecor != null && state.layoutListener != null) {
            state.observedDecor.removeOnLayoutChangeListener(state.layoutListener);
            state.layoutListener = null;
        }
        if (state.observedDecor != null && state.globalLayoutListener != null) {
            try {
                ViewTreeObserver vto = state.observedDecor.getViewTreeObserver();
                if (vto != null && vto.isAlive()) {
                    vto.removeOnGlobalLayoutListener(state.globalLayoutListener);
                }
            } catch (Throwable ignored) {
                // Best-effort listener cleanup.
            }
            state.globalLayoutListener = null;
        }
    }

    private static void replayNavBarIfCaptured(Window window, State state, boolean toAmoled) {
        if (state.navOriginalParams == null || state.navMethod == null) {
            return;
        }
        if (toAmoled && state.navRewritten) {
            return;
        }
        Object owner = state.navOwner == null ? null : state.navOwner.get();
        if (owner == null) {
            return;
        }
        try {
            Object targetParams = toAmoled
                    ? rewriteNavBarParams(state.navOriginalParams)
                    : state.navOriginalParams;
            REPLAYING.set(true);
            try {
                state.navMethod.invoke(owner, window, targetParams);
                state.navRewritten = toAmoled;
            } finally {
                REPLAYING.remove();
            }
        } catch (Throwable t) {
            dev.jason.gboardpatches.extension.diagnostics.GboardLogManager.logError(
                    "AMOLED", "replayNavBarIfCaptured", t);
        }
    }

    private static void applyNavBarBlack(Window window, State state) {
        if (!state.navCaptured) {
            state.originalNavColor = window.getNavigationBarColor();
            state.originalNavDividerColor = window.getNavigationBarDividerColor();
            state.originalNavContrast = window.isNavigationBarContrastEnforced();
            state.navCaptured = true;
        }
        WindowManager.LayoutParams attrs = window.getAttributes();
        if (attrs == null
                || (attrs.flags & WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS) == 0) {
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        }
        if (window.getNavigationBarColor() != AMOLED_BACKGROUND_COLOR) {
            window.setNavigationBarColor(AMOLED_BACKGROUND_COLOR);
        }
        if (window.getNavigationBarDividerColor() != AMOLED_BACKGROUND_COLOR) {
            window.setNavigationBarDividerColor(AMOLED_BACKGROUND_COLOR);
        }
        if (window.isNavigationBarContrastEnforced()) {
            window.setNavigationBarContrastEnforced(false);
        }
        WindowInsetsController controller = window.getInsetsController();
        if (controller != null
                && (controller.getSystemBarsAppearance()
                        & WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS) != 0) {
            controller.setSystemBarsAppearance(
                    0, WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS);
        }
    }

    static void applyToHierarchy(View view, State state) {
        if (view == null) {
            return;
        }
        int rootWidth = view.getWidth();
        int rootHeight = view.getHeight();
        applyToHierarchyInternal(view, rootWidth, rootHeight, false, false, state);
    }

    private static void applyToHierarchyInternal(
            View view, int rootWidth, int rootHeight,
            boolean insideSoftKey, boolean insideScrollList, State state) {
        if (view == null) {
            return;
        }
        String className = view.getClass().getName();
        boolean isSoftKey = insideSoftKey || className.contains("SoftKeyView");
        boolean isScrollList = insideScrollList
                || className.contains("RecyclerView")
                || view instanceof android.widget.AbsListView
                || view instanceof android.widget.GridView;
        boolean handledAsSurface = false;
        if (view.getTag() instanceof String tag) {
            if (isAmoledSurfaceTag(tag)) {
                applyBlackSurface(view, state, "tagged");
                handledAsSurface = true;
                if (tag.equals(".keyboard-base-area")
                        || tag.equals(".keyboard-base-area.keyboard-outline")) {
                    applyBlackNavStripAncestors(view, state);
                }
            } else if (isAmoledKeyTag(tag)) {
                applyCharcoalKey(view, state);
            }
        }
        // Catch untagged / differently-tagged large keyboard & one-handed outer frame backdrops
        // anywhere under the IME window, while skipping DecorView, keys, text views, scrollable
        // list/grid items (e.g. recycled clipboard/emoji cards), and small circular buttons.
        if (!handledAsSurface && !isSoftKey && !insideScrollList
                && view.getVisibility() == View.VISIBLE
                && !className.contains("DecorView")
                && view.getId() != android.R.id.content
                && !view.isClickable()
                && !(view instanceof android.widget.TextView)
                && hasVisibleBackground(view)
                && isLargeKeyboardBackdrop(view, rootWidth, rootHeight)) {
            applyBlackSurface(view, state, "backdrop");
        }
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                applyToHierarchyInternal(
                        group.getChildAt(i), rootWidth, rootHeight, isSoftKey, isScrollList, state);
            }
        }
    }

    private static boolean isLargeKeyboardBackdrop(View view, int rootWidth, int rootHeight) {
        int w = view.getWidth();
        int h = view.getHeight();
        if (w <= 0 || h <= 0) {
            return false;
        }
        if (view instanceof android.widget.ImageView) {
            return rootWidth > 0 && w >= Math.round(rootWidth * 0.80f) && h >= 200;
        }
        // Never treat a full-screen wrapper (e.g. DecorView child matching full display height)
        // as a keyboard backdrop unless it is narrower/shorter than 75% of screen height.
        if (rootHeight > 0 && h >= Math.round(rootHeight * 0.78f)) {
            return false;
        }
        boolean fullWidthStrip = rootWidth > 0 && w >= Math.round(rootWidth * 0.80f) && h >= 48;
        boolean tallSideFrame = rootWidth > 0 && w >= Math.round(rootWidth * 0.12f) && h >= 300;
        return fullWidthStrip || tallSideFrame;
    }

    /**
     * Ensures outer keyboard containers (including One-Handed mode's L-shaped wrapper / side panel
     * and Android 16's InputView nav-strip ancestor) are painted pure #000000 whenever they already
     * have a background drawable, without ever adding an opaque background to transparent floating
     * keyboard ancestors.
     */
    private static void applyBlackNavStripAncestors(View keyboardRoot, State state) {
        View current = keyboardRoot;
        View inputRoot = null;
        for (int depth = 0; depth < 10 && current != null; depth++) {
            if (!(current.getParent() instanceof View parent)) {
                break;
            }
            String parentClass = parent.getClass().getName();
            if (parentClass.contains("DecorView") || parent.getId() == android.R.id.content) {
                break;
            }
            if (hasVisibleBackground(parent)) {
                applyBlackSurface(parent, state, "ancestor");
            }
            if ("com.google.android.libraries.inputmethod.inputview.InputView".equals(parentClass)
                    || parent.getId() == android.R.id.inputArea) {
                inputRoot = parent;
                if (parent.getId() == android.R.id.inputArea) {
                    break;
                }
            }
            current = parent;
        }
        // In docked one-handed mode, keyboardRoot is narrower than InputView/inputArea. Walk the
        // non-keyboard side (backdrops, side-panel wrappers, L-shaped outer frames) and paint them
        // pure #000000 while preserving the small circular side-panel action buttons.
        if (inputRoot != null
                && keyboardRoot.getWidth() > 0
                && inputRoot.getWidth() > keyboardRoot.getWidth()) {
            applyBlackOneHandedSubtree(inputRoot, keyboardRoot, inputRoot.getWidth(),
                    keyboardRoot.getHeight(), state);
        }
    }

    private static void applyBlackOneHandedSubtree(
            View view, View keyboardRoot, int inputWidth, int keyboardHeight, State state) {
        if (view == null || view == keyboardRoot || view.getVisibility() != View.VISIBLE) {
            return;
        }
        boolean isLargeBackdrop = view.getWidth() >= Math.round(inputWidth * 0.50f)
                || (keyboardHeight > 0 && view.getHeight() >= Math.round(keyboardHeight * 0.50f));
        if (isLargeBackdrop) {
            if (hasVisibleBackground(view) && !isSmallActionControl(view, inputWidth, keyboardHeight)) {
                applyBlackSurface(view, state, "oneHanded");
            }
            if (view instanceof android.widget.ImageView imageView
                    && view.getWidth() >= Math.round(inputWidth * 0.50f)
                    && keyboardHeight > 0
                    && view.getHeight() >= Math.round(keyboardHeight * 0.50f)) {
                Drawable rawDrawable = imageView.getDrawable();
                Drawable drawable = unwrapDrawable(rawDrawable);
                if (drawable != null
                        && drawable.getAlpha() > 0
                        && !isProtectedAnimatedOrVoiceSurface(imageView, rawDrawable)) {
                    applyBlackDrawableTint(drawable, state);
                }
            }
        }
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                applyBlackOneHandedSubtree(
                        group.getChildAt(i), keyboardRoot, inputWidth, keyboardHeight, state);
            }
        }
    }

    private static boolean hasVisibleBackground(View view) {
        Drawable bg = view.getBackground();
        if (bg == null) {
            return false;
        }
        if (bg instanceof AmoledBlackDrawable) {
            return true;
        }
        if (bg instanceof ColorDrawable color && (color.getColor() >>> 24) == 0) {
            return false;
        }
        return bg.getAlpha() > 0;
    }

    private static boolean isSmallActionControl(View view, int inputWidth, int keyboardHeight) {
        if (view.getTag() instanceof String tag) {
            if (isAmoledKeyTag(tag) || tag.contains(".for-action-key")) {
                return true;
            }
            if (isAmoledSurfaceTag(tag)) {
                return false;
            }
        }
        if (view instanceof android.widget.TextView) {
            return true;
        }
        if (view instanceof android.widget.ImageView) {
            return view.getWidth() < Math.round(inputWidth * 0.80f)
                    || (keyboardHeight > 0 && view.getHeight() < Math.round(keyboardHeight * 0.55f));
        }
        return false;
    }

    private static void applyBlackDrawableTint(Drawable target, State state) {
        if (!state.tintedKeyDrawables.containsKey(target)) {
            target.mutate();
            state.tintedKeyDrawables.put(target, Boolean.TRUE);
        }
        target.setColorFilter(new PorterDuffColorFilter(AMOLED_BACKGROUND_COLOR, PorterDuff.Mode.SRC_IN));
    }

    static boolean isAmoledSurfaceTag(String tag) {
        if (tag == null) {
            return false;
        }
        return tag.equals(".keyboard-base-area")
                || tag.equals(".keyboard-base-area.keyboard-outline")
                || tag.contains(".keyboard-header-area")
                || tag.contains(".keyboard-body-area")
                || tag.contains(".keyboard-background")
                || tag.contains(".keyboard-area")
                || tag.contains(".one-handed")
                || tag.contains(".one_handed")
                || tag.contains(".expand-keyboard")
                || tag.startsWith(".candidates-area");
    }

    static boolean isAmoledKeyTag(String tag) {
        if (tag == null) {
            return false;
        }
        if (tag.contains(".for-action-key") || tag.contains(".for-candidate-key")) {
            return false;
        }
        return tag.equals(".keytop")
                || tag.startsWith(".keytop.")
                || tag.equals(".space_bar")
                || tag.startsWith(".space_bar.");
    }

    private static void applyBlackSurface(View view, State state, String reason) {
        if (view == null) {
            return;
        }
        int id = view.getId();
        if (id == android.R.id.navigationBarBackground
                || id == android.R.id.statusBarBackground) {
            return;
        }
        Drawable current = view.getBackground();
        if (current instanceof AmoledBlackDrawable) {
            return;
        }
        if (current != null
                && current.getClass().getName().contains("GboardKeyEffectsBackgroundDrawable")) {
            dev.jason.gboardpatches.extension.diagnostics.GboardLogManager.log(
                    "AMOLED", "preserved GboardKeyEffectsBackgroundDrawable on surface");
            return;
        }
        if (isProtectedAnimatedOrVoiceSurface(view, current)) {
            return;
        }
        if ("backdrop".equals(reason)
                && view.getTag() == null
                && !isStandardBackdropDrawable(current)) {
            return;
        }
        if (dev.jason.gboardpatches.extension.diagnostics.GboardLogManager.isEnabled()
                && !state.loggedSurfaceViews.containsKey(view)) {
            state.loggedSurfaceViews.put(view, Boolean.TRUE);
            Drawable unwrapped = unwrapDrawable(current);
            String bgName = current == null ? "null" : current.getClass().getName();
            String unwrappedName = (unwrapped == null || unwrapped == current)
                    ? "-" : unwrapped.getClass().getName();
            Object tag = view.getTag();
            String idHex = id == View.NO_ID ? "NO_ID" : "0x" + Integer.toHexString(id);
            dev.jason.gboardpatches.extension.diagnostics.GboardLogManager.log(
                    "AMOLED",
                    "paint[" + reason + "] view=" + view.getClass().getName()
                            + " id=" + idHex
                            + " tag=" + (tag instanceof String ? tag : "none")
                            + " size=" + view.getWidth() + "x" + view.getHeight()
                            + " bg=" + bgName
                            + " unwrapped=" + unwrappedName);
        }
        state.originalSurfaceBackgrounds.put(view, current);
        view.setBackground(new AmoledBlackDrawable());
    }

    static boolean isStandardBackdropDrawable(Drawable drawable) {
        Drawable target = unwrapDrawable(drawable);
        if (target == null) {
            return false;
        }
        String name = target.getClass().getName();
        return name.startsWith("android.graphics.drawable.")
                || name.startsWith("androidx.")
                || name.startsWith("com.google.android.material.");
    }

    static boolean isProtectedAnimatedOrVoiceSurface(View view, Drawable drawable) {
        if (isAnimatedOrGlowDrawable(drawable, 0)) {
            return true;
        }
        if (view == null) {
            return false;
        }
        if (matchesVoiceOrAnimationToken(view.getClass().getName())) {
            return true;
        }
        if (view.getTag() instanceof String tag && matchesVoiceOrAnimationToken(tag)) {
            return true;
        }
        int id = view.getId();
        if (id != View.NO_ID && id != 0) {
            try {
                String entryName = view.getResources().getResourceEntryName(id);
                if (matchesVoiceOrAnimationToken(entryName)) {
                    return true;
                }
            } catch (Throwable ignored) {
                // Synthetic or unknown resource IDs have no entry name.
            }
        }
        return false;
    }

    private static boolean isAnimatedOrGlowDrawable(Drawable drawable, int depth) {
        if (drawable == null || depth > 4) {
            return false;
        }
        if (drawable instanceof android.graphics.drawable.Animatable) {
            return true;
        }
        if (matchesVoiceOrAnimationToken(drawable.getClass().getName())) {
            return true;
        }
        Drawable unwrapped = unwrapDrawable(drawable);
        if (unwrapped != null && unwrapped != drawable) {
            if (isAnimatedOrGlowDrawable(unwrapped, depth + 1)) {
                return true;
            }
        }
        if (drawable instanceof android.graphics.drawable.LayerDrawable layerDrawable) {
            int count = Math.min(layerDrawable.getNumberOfLayers(), 8);
            for (int i = 0; i < count; i++) {
                if (isAnimatedOrGlowDrawable(layerDrawable.getDrawable(i), depth + 1)) {
                    return true;
                }
            }
        }
        Drawable current = drawable.getCurrent();
        if (current != null && current != drawable && current != unwrapped) {
            return isAnimatedOrGlowDrawable(current, depth + 1);
        }
        return false;
    }

    private static boolean matchesVoiceOrAnimationToken(String raw) {
        if (raw == null || raw.isEmpty()) {
            return false;
        }
        String lower = raw.toLowerCase(java.util.Locale.ROOT);
        return lower.contains("voice")
                || lower.contains("dictation")
                || lower.contains("nga")
                || lower.contains("glow")
                || lower.contains("lottie")
                || lower.contains("rambler")
                || lower.contains("listening")
                || lower.contains("assistant")
                || lower.contains("aurora")
                || lower.contains("spark")
                || lower.contains("waveform")
                || lower.contains("soundlevel")
                || lower.contains("speech")
                || lower.contains("halo")
                || lower.contains("rainbow");
    }

    private static void applyCharcoalKey(View view, State state) {
        Drawable target = unwrapDrawable(view.getBackground());
        if (target == null || target.getAlpha() == 0) {
            return;
        }
        if (!state.tintedKeyDrawables.containsKey(target)) {
            target.mutate();
            state.tintedKeyDrawables.put(target, Boolean.TRUE);
        }
        target.setColorFilter(keyColorFilter());
    }

    static void restore(Window window) {
        State state;
        synchronized (STATES) {
            state = STATES.remove(window);
        }
        if (state == null) {
            return;
        }
        if (state.observedDecor != null && state.layoutListener != null) {
            state.observedDecor.removeOnLayoutChangeListener(state.layoutListener);
        }
        if (state.observedDecor != null && state.globalLayoutListener != null) {
            try {
                ViewTreeObserver vto = state.observedDecor.getViewTreeObserver();
                if (vto != null && vto.isAlive()) {
                    vto.removeOnGlobalLayoutListener(state.globalLayoutListener);
                }
            } catch (Throwable ignored) {
                // Best-effort listener cleanup.
            }
        }
        if (state.navRewritten) {
            replayNavBarIfCaptured(window, state, false);
        }
        for (Map.Entry<View, Drawable> entry : state.originalSurfaceBackgrounds.entrySet()) {
            View view = entry.getKey();
            if (view != null && view.getBackground() instanceof AmoledBlackDrawable) {
                view.setBackground(entry.getValue());
            }
        }
        state.originalSurfaceBackgrounds.clear();
        for (Drawable drawable : state.tintedKeyDrawables.keySet()) {
            if (drawable != null) {
                drawable.clearColorFilter();
            }
        }
        state.tintedKeyDrawables.clear();
        if (state.navCaptured) {
            try {
                window.setNavigationBarColor(state.originalNavColor);
                window.setNavigationBarDividerColor(state.originalNavDividerColor);
                window.setNavigationBarContrastEnforced(state.originalNavContrast);
            } catch (Throwable ignored) {
                // Best-effort nav bar restore.
            }
        }
    }

    private static Method resolveApplyMethod(Object owner, Object params) {
        if (owner == null || params == null) {
            return null;
        }
        Method found = null;
        for (Method method : owner.getClass().getDeclaredMethods()) {
            Class<?>[] types = method.getParameterTypes();
            if (Modifier.isStatic(method.getModifiers())
                    || method.getReturnType() != void.class
                    || types.length != 2
                    || types[0] != Window.class
                    || types[1] != params.getClass()) {
                continue;
            }
            if (found != null) {
                return null;
            }
            found = method;
        }
        if (found != null) {
            found.setAccessible(true);
        }
        return found;
    }

    private static NavParams navParamsFor(Class<?> type) throws ReflectiveOperationException {
        NavParams cached = cachedNavParams;
        if (cached != null && cached.type == type) {
            return cached;
        }
        NavParams created = new NavParams(type);
        cachedNavParams = created;
        return created;
    }

    private static Drawable unwrapDrawable(Drawable drawable) {
        for (int depth = 0; depth < 16 && drawable instanceof DrawableWrapper wrapper; depth++) {
            drawable = wrapper.getDrawable();
        }
        return drawable;
    }

    private static State stateFor(Window window) {
        synchronized (STATES) {
            State state = STATES.get(window);
            if (state == null) {
                state = new State();
                STATES.put(window, state);
            }
            return state;
        }
    }

    private static final class AmoledBlackDrawable extends ColorDrawable {
        AmoledBlackDrawable() {
            super(AMOLED_BACKGROUND_COLOR);
        }
    }

    private static final class NavParams {
        final Class<?> type;
        final Field nav;
        final Field divider;
        final Field body;
        final Field header;
        final Field light;
        final Method optionalIsPresent;
        final Method optionalGetAsInt;
        final Method optionalOf;
        final Constructor<?> constructor;

        NavParams(Class<?> type) throws ReflectiveOperationException {
            this.type = type;
            nav = declaredFinalField(type, "a", int.class);
            divider = declaredFinalField(type, "b", int.class);
            body = type.getDeclaredField("c");
            if (!Modifier.isFinal(body.getModifiers()) || Modifier.isStatic(body.getModifiers())) {
                throw new NoSuchFieldException("c");
            }
            body.setAccessible(true);
            Class<?> optType = body.getType();
            optionalIsPresent = optType.getMethod("isPresent");
            optionalGetAsInt = optType.getMethod("getAsInt");
            optionalOf = optType.getMethod("of", int.class);
            header = declaredFinalField(type, "d", optType);
            light = declaredFinalField(type, "e", boolean.class);
            constructor = type.getDeclaredConstructor(
                    int.class, int.class, optType, optType, boolean.class);
            constructor.setAccessible(true);
        }

        Object replaceOptionalInt(Object optional, int targetColor) throws ReflectiveOperationException {
            if (optional == null || !Boolean.TRUE.equals(optionalIsPresent.invoke(optional))) {
                return optional;
            }
            int current = (Integer) optionalGetAsInt.invoke(optional);
            if (current == targetColor) {
                return optional;
            }
            return optionalOf.invoke(null, targetColor);
        }

        private static Field declaredFinalField(Class<?> type, String name, Class<?> expectedType)
                throws ReflectiveOperationException {
            Field field = type.getDeclaredField(name);
            if (field.getType() != expectedType
                    || Modifier.isStatic(field.getModifiers())
                    || !Modifier.isFinal(field.getModifiers())) {
                throw new NoSuchFieldException(name);
            }
            field.setAccessible(true);
            return field;
        }
    }

    static final class State {
        final Map<View, Drawable> originalSurfaceBackgrounds = new WeakHashMap<>();
        final Map<View, Boolean> loggedSurfaceViews = new WeakHashMap<>();
        final Map<Drawable, Boolean> tintedKeyDrawables = new IdentityHashMap<>();
        View observedDecor;
        View.OnLayoutChangeListener layoutListener;
        ViewTreeObserver.OnGlobalLayoutListener globalLayoutListener;
        boolean navCaptured;
        int originalNavColor;
        int originalNavDividerColor;
        boolean originalNavContrast;
        WeakReference<Object> navOwner;
        Method navMethod;
        Object navOriginalParams;
        boolean navRewritten;
        boolean applyingLayout;
    }
}
