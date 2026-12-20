package dev.jason.gboardpatches.extension.frostedglass;

import android.app.Dialog;
import android.content.*;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.*;
import android.inputmethodservice.InputMethodService;
import android.os.*;
import android.util.*;
import android.view.*;
import android.widget.ImageView;
import androidx.annotation.RequiresApi;
import java.lang.ref.WeakReference;
import java.lang.reflect.*;
import java.util.*;
import java.util.concurrent.atomic.*;
import java.util.function.Consumer;
import org.lsposed.hiddenapibypass.HiddenApiBypass;
import dev.jason.gboardpatches.extension.core.GboardReflect;
import dev.jason.gboardpatches.extension.customtheme.GboardCustomThemeDayNightRuntime;
import dev.jason.gboardpatches.extension.flagsettings.GboardFlagRuntimeContext;

@RequiresApi(Build.VERSION_CODES.S)
public final class GboardFrostedGlassRuntime {
    private static final String TAG = "GboardPatchesBlur", KEYBOARD_ROOT_TAG = ".keyboard-base-area.keyboard-outline";
    private static final String FLOATING_KEYBOARD_ROOT_TAG = ".keyboard-base-area", INPUT_VIEW_CLASS = "com.google.android.libraries.inputmethod.inputview.InputView";
    private static final long SETTINGS_REFRESH_MS = 2000L, FIRST_FALLBACK_MS = 48L, SECOND_FALLBACK_MS = 144L, HIDE_RESTORE_MS = 500L;
    private static final int TARGET_SURFACE = 1, TARGET_KEY = 2, TARGET_ACTION_KEY = 4, STOCK_STRIP_SDK = 36, OPAQUE = 255, MAX_BLUR_DRAW_FAILURES = 3;
    private static final String[] KEY_TOKENS = {".keytop", ".space_bar", ".background-icon.for-mic", ".access-point-menu-icon",
            ".access-point-item-background", ".bg-chip-item-suggestion", ".bg-chip-item-suggestion-widget", ".keyboard-clipboard-item"};
    private static final Map<Window, State> STATES = new WeakHashMap<>();
    private static final Map<Window, Boolean> CONFIGURED_EXCLUSIONS = new WeakHashMap<>();
    private static final AtomicBoolean HIDDEN_API_READY = new AtomicBoolean();
    private static volatile WeakReference<InputMethodService> activeService = new WeakReference<>(null);
    private static final AtomicInteger BLUR_DRAW_FAILURES = new AtomicInteger();

    private GboardFrostedGlassRuntime() {}

    public static void onConfigureWindow(Object receiver, boolean fullscreen, boolean candidatesOnly) {
        try {
            if (!(receiver instanceof InputMethodService s)) return;
            activeService = new WeakReference<>(s);
            if (!isUserUnlocked(s)) return;
            handleWindowPrepare(windowOf(s), s, fullscreen || candidatesOnly, true);
        } catch (Throwable ignored) {}
    }

    public static void afterConfigureWindow(Window window, boolean fullscreen, boolean candidatesOnly) {
        InputMethodService s = activeService.get();
        handleWindowPrepare(window, s != null ? s : contextOf(window), fullscreen || candidatesOnly, true);
    }

    public static void onWindowShown(Object receiver) {
        try {
            if (!(receiver instanceof InputMethodService s)) return;
            activeService = new WeakReference<>(s);
            if (!isUserUnlocked(s)) return;
            handleWindowPrepare(windowOf(s), s, false, false);
        } catch (Throwable ignored) {}
    }

    private static void handleWindowPrepare(Window window, Context context, boolean excludedArg, boolean storeExclusion) {
        try {
            if (window == null || !isUserUnlocked(context)) return;
            if (storeExclusion) synchronized (STATES) { CONFIGURED_EXCLUSIONS.put(window, excludedArg); }
            boolean excluded = storeExclusion ? excludedArg : isSurfaceExcluded(window, context);
            if (!GboardFrostedGlassSettingsRuntime.isEnabled() || excluded || context == null) { disable(window); return; }
            if (HIDDEN_API_READY.compareAndSet(false, true)) {
                try { HiddenApiBypass.addHiddenApiExemptions("L"); Log.i(TAG, "hidden API access enabled"); }
                catch (Throwable f) { HIDDEN_API_READY.set(false); Log.w(TAG, "hidden API access unavailable: " + f.getClass().getSimpleName()); }
            }
            if (canUseBackgroundBlur(context)) {
                try {
                    WindowManager.LayoutParams a = window.getAttributes();
                    if (a != null && (a.flags & WindowManager.LayoutParams.FLAG_BLUR_BEHIND) != 0) window.clearFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND);
                    if (window.getDecorView() == null) { disable(window); return; }
                    prepareBeforeDraw(window, context);
                } catch (Throwable ignored) { disable(window); }
            } else prepareBeforeDraw(window, context);
        } catch (Throwable ignored) {}
    }

    public static void onWindowHidden(Object receiver) {
        try { if (receiver instanceof InputMethodService s && isUserUnlocked(s)) { Window w = windowOf(s); if (w != null) hideAfterAnimation(w); } }
        catch (Throwable ignored) {} finally { activeService = new WeakReference<>(null); }
    }

    private static void hideAfterAnimation(Window window) {
        State state; synchronized (STATES) { state = STATES.get(window); }
        View decor = window.getDecorView(); long delay = hideRestoreDelayMs(window.getContext());
        if (state == null || decor == null || delay <= 0L) { disable(window); return; }
        ++state.layoutGeneration; state.hiding = true;
        if (state.blurCommitRedraw != null) state.blurCommitPending = true;
        cancelScheduledWork(state);
        WeakReference<Window> wRef = new WeakReference<>(window);
        Runnable restore = () -> cleanupStep(() -> {
            state.hideRestore = null; state.hideRestoreHost = null;
            Window cur = wRef.get(); if (cur != null && state.hiding && isCurrent(cur, state)) disable(cur);
        });
        state.hideRestore = restore; state.hideRestoreHost = new WeakReference<>(decor); decor.postDelayed(restore, delay);
    }

    private static long hideRestoreDelayMs(Context context) {
        float scale = 1f;
        try { scale = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU ? android.animation.ValueAnimator.getDurationScale()
                : android.provider.Settings.Global.getFloat(context.getContentResolver(), android.provider.Settings.Global.ANIMATOR_DURATION_SCALE, 1f); }
        catch (Throwable ignored) {}
        return scale <= 0f ? 0L : Math.round(HIDE_RESTORE_MS * scale);
    }

    private static void cancelScheduledWork(State s) {
        cancelCallback(s.blurCommitRedraw, s.blurCommitRedrawHost); s.blurCommitRedraw = null; s.blurCommitRedrawHost = null;
        cancelCallback(s.fallback, s.fallbackHost); s.fallback = null; s.fallbackHost = null;
        cancelCallback(s.hideRestore, s.hideRestoreHost); s.hideRestore = null; s.hideRestoreHost = null;
        cleanupStep(() -> detachObservers(s));
    }

    private static void cancelCallback(Runnable r, WeakReference<View> hostRef) {
        View h = hostRef == null ? null : hostRef.get(); if (r != null && h != null) cleanupStep(() -> h.removeCallbacks(r));
    }

    private static void detachObservers(State state) {
        if (state.preDrawTree != null && state.preDrawTree.isAlive()) state.preDrawTree.removeOnPreDrawListener(state.preDrawObserver);
        View decor = state.observedDecor == null ? null : state.observedDecor.get();
        if (decor != null) {
            if (state.preDrawObserver != null) { ViewTreeObserver t = decor.getViewTreeObserver(); if (t.isAlive()) t.removeOnPreDrawListener(state.preDrawObserver); }
            if (state.decorLayoutObserverInstalled) decor.removeOnLayoutChangeListener(state.decorLayoutObserver);
        }
        state.observedDecor = null; state.preDrawTree = null; state.preDrawObserver = null; state.decorLayoutObserverInstalled = false; state.decorLayoutObserver = null;
    }

    static boolean isUserUnlocked(Context context) { return GboardFlagRuntimeContext.isUserUnlocked(context); }

    private static void reapplyAfterLayout(Window w, Context c, State s, long gen) {
        if (isCurrent(w, s) && s.layoutGeneration == gen && isUserUnlocked(c)) try { verifyAndApply(w, c, s); } catch (Throwable ignored) {}
    }

    private static void scheduleFallback(View host, Window window, Context context, State state, long generation) {
        cancelCallback(state.fallback, state.fallbackHost); state.fallback = null; state.fallbackHost = null;
        WeakReference<View> hRef = new WeakReference<>(host); WeakReference<Window> wRef = new WeakReference<>(window); WeakReference<Context> cRef = new WeakReference<>(context);
        Runnable second = () -> cleanupStep(() -> {
            state.fallback = null; state.fallbackHost = null;
            Window cw = wRef.get(); if (cw != null && !state.ready) reapplyAfterLayout(cw, cRef.get(), state, generation);
        });
        Runnable first = () -> cleanupStep(() -> {
            state.fallback = null; state.fallbackHost = null;
            Window cw = wRef.get(); if (state.ready || cw == null) return;
            reapplyAfterLayout(cw, cRef.get(), state, generation);
            View ch = hRef.get();
            if (!state.ready && ch != null && isCurrent(cw, state) && state.layoutGeneration == generation) {
                state.fallback = second; state.fallbackHost = new WeakReference<>(ch); ch.postDelayed(second, SECOND_FALLBACK_MS - FIRST_FALLBACK_MS);
            }
        });
        state.fallback = first; state.fallbackHost = new WeakReference<>(host); host.postDelayed(first, FIRST_FALLBACK_MS);
    }

    private static void scheduleBlurCommitRedraw(Window window, View decor, State state) {
        cancelCallback(state.blurCommitRedraw, state.blurCommitRedrawHost); state.blurCommitRedraw = null; state.blurCommitRedrawHost = null;
        if (decor == null || !isCurrent(window, state) || state.hiding) return;
        WeakReference<Window> wRef = new WeakReference<>(window); WeakReference<View> dRef = new WeakReference<>(decor); Runnable[] slot = new Runnable[1];
        Runnable redraw = () -> cleanupStep(() -> {
            if (state.blurCommitRedraw != slot[0]) return;
            state.blurCommitRedraw = null; state.blurCommitRedrawHost = null;
            Window cw = wRef.get(); if (cw == null || !isCurrent(cw, state) || state.hiding) return;
            invalidateIfAttached(state.localBlurView); invalidateIfAttached(state.navigation.input); invalidateIfAttached(dRef.get());
        });
        slot[0] = redraw; state.blurCommitRedraw = redraw; state.blurCommitRedrawHost = new WeakReference<>(decor);
        try { decor.postOnAnimation(redraw); } catch (Throwable ignored) { state.blurCommitRedraw = null; state.blurCommitRedrawHost = null; }
    }

    private static void invalidateIfAttached(View v) { if (v != null && v.isAttachedToWindow()) v.invalidate(); }

    private static void installDecorLayoutObserver(Window window, Context context, View decor, State state) {
        installPreDrawObserver(window, context, decor, state);
        if (state.decorLayoutObserverInstalled) return;
        WeakReference<Window> wRef = new WeakReference<>(window); WeakReference<Context> cRef = new WeakReference<>(context);
        View.OnLayoutChangeListener l = (v, a, b, c, d, e, f, g, h) -> {
            Window cw = wRef.get();
            try {
                Context cc = cRef.get(); if (cw == null || !isCurrent(cw, state) || state.hiding || !isUserUnlocked(cc)) return;
                long gen = ++state.layoutGeneration; state.structureDirty = true;
                if (SystemClock.uptimeMillis() - state.settingsLoadedAt >= SETTINGS_REFRESH_MS) state.settingsLoaded = false;
                if (state.preDrawTree != v.getViewTreeObserver()) installPreDrawObserver(cw, cc, v, state);
                if (!state.ready) scheduleFallback(v, cw, cc, state, gen);
            } catch (Throwable ignored) { if (cw != null) cleanupStep(() -> disable(cw)); }
        };
        decor.addOnLayoutChangeListener(l);
        state.observedDecor = new WeakReference<>(decor); state.decorLayoutObserverInstalled = true; state.decorLayoutObserver = l;
    }

    private static boolean isSurfaceExcluded(Window w, Context c) {
        synchronized (STATES) { return Boolean.TRUE.equals(CONFIGURED_EXCLUSIONS.get(w)) || (c instanceof InputMethodService s && s.isFullscreenMode()); }
    }

    private static void installPreDrawObserver(Window window, Context context, View decor, State state) {
        ViewTreeObserver tree = decor.getViewTreeObserver(); if (state.preDrawTree == tree) return;
        if (state.preDrawTree != null && state.preDrawTree.isAlive()) state.preDrawTree.removeOnPreDrawListener(state.preDrawObserver);
        if (state.preDrawObserver != null) tree.removeOnPreDrawListener(state.preDrawObserver);
        WeakReference<Window> wRef = new WeakReference<>(window); WeakReference<Context> cRef = new WeakReference<>(context); WeakReference<View> dRef = new WeakReference<>(decor);
        ViewTreeObserver.OnPreDrawListener l = () -> {
            Window cw = wRef.get();
            try {
                Context cc = cRef.get();
                if (cw != null && isCurrent(cw, state) && !state.hiding && isUserUnlocked(cc)) {
                    applyUnlocked(cw, cc, state);
                    if (state.blurCommitPending && isCurrent(cw, state) && !state.hiding) {
                        state.blurCommitPending = false; scheduleBlurCommitRedraw(cw, dRef.get(), state);
                    }
                }
            } catch (Throwable ignored) { if (cw != null) cleanupStep(() -> disable(cw)); }
            return true;
        };
        tree.addOnPreDrawListener(l); state.preDrawTree = tree; state.preDrawObserver = l;
    }

    private static boolean canUseBackgroundBlur(Context c) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || c == null) return false;
        try { WindowManager wm = c.getSystemService(WindowManager.class); return wm != null && wm.isCrossWindowBlurEnabled(); } catch (Throwable ignored) { return false; }
    }

    private static void prepareBeforeDraw(Window window, Context context) {
        View decor = window.getDecorView(); if (decor == null) return;
        State s = stateFor(window);
        if (s.hiding) { cancelCallback(s.hideRestore, s.hideRestoreHost); s.hideRestore = null; s.hideRestoreHost = null; s.hiding = false; }
        s.settingsLoaded = false; s.structureDirty = true;
        installDecorLayoutObserver(window, context, decor, s); verifyAndApply(window, context, s);
    }

    private static void verifyAndApply(Window w, Context c, State s) {
        if (!isCurrent(w, s)) return; if (!isUserUnlocked(c)) { disable(w); return; } applyUnlocked(w, c, s);
    }

    private static void applyUnlocked(Window window, Context context, State state) {
        try {
            if (!isCurrent(window, state) || state.hiding) return;
            if (isSurfaceExcluded(window, context)) { disable(window); return; }
            boolean isDark = state.settingsLoaded ? GboardCustomThemeDayNightRuntime.isEffectiveDarkModeForDraw(context) : GboardCustomThemeDayNightRuntime.isEffectiveDarkMode(context);
            boolean darkChanged = state.lastDarkMode != null && state.lastDarkMode != isDark;
            if (!state.settingsLoaded || darkChanged) {
                if (!GboardFrostedGlassSettingsRuntime.isEnabled()) { disable(window); return; }
                if (darkChanged && state.settingsLoaded) isDark = GboardCustomThemeDayNightRuntime.isEffectiveDarkMode(context);
                state.radiusPx = GboardFrostedGlassSettingsRuntime.blurRadiusPx();
                state.customOpacity = GboardFrostedGlassSettingsRuntime.customOpacityPercent(isDark);
                state.customKeyOpacity = GboardFrostedGlassSettingsRuntime.customKeyOpacity(isDark);
                state.navigationEnabled = GboardFrostedGlassSettingsRuntime.isSeamlessNavBarEnabled();
                state.lastDarkMode = isDark; if (darkChanged) state.structureDirty = true;
                state.settingsLoaded = true; state.settingsLoadedAt = SystemClock.uptimeMillis();
            }
            state.ready = false; ++state.pass; View decor = window.getDecorView(), root = resolveKeyboardRoot(decor, state);
            if (root == null || !root.isAttachedToWindow()) return;
            if (state.windowBackgroundChanged && state.windowBlurRoot == root) {
                GboardFrostedGlassShape s = GboardFrostedGlassShape.resolve(root, root.getBackground());
                if (canUseBackgroundBlur(context) && isBoundedSurface(window) && canUseWindowShape(window, root, s, state.location)) {
                    applyWindowBlur(window, root, s, state.radiusPx, state.customOpacity, state);
                    reconcileWindowStrip(window, root, state.customOpacity, state); state.ready = true; return;
                }
                clearWindowBlur(window, state, false);
            }
            if (applyMiuiLocalBlur(window, decor, root, state.radiusPx, state.customOpacity, state)) { state.ready = true; return; }
            GboardFrostedGlassShape shape = GboardFrostedGlassShape.resolve(root, root.getBackground());
            if (!canUseBackgroundBlur(context) || state.localBlurDrawable != null || state.localRenderNode != null
                    || !isBoundedSurface(window) || !canUseWindowShape(window, root, shape, state.location)) { disable(window); return; }
            applyWindowBlur(window, root, shape, state.radiusPx, state.customOpacity, state);
            reconcileWindowStrip(window, root, state.customOpacity, state); state.ready = true;
        } catch (Throwable ignored) { disable(window); }
    }

    private static void applyWindowBlur(Window window, View root, GboardFrostedGlassShape shape, int radiusPx, int customOpacity, State state) {
        if (!state.windowBackgroundChanged) state.originalWindowBackground = window.getDecorView().getBackground();
        applyThemeOpacity(window.getDecorView(), root, customOpacity, state);
        if (!state.windowBackgroundChanged || !shape.sameGeometry(state.windowShape)) {
            GradientDrawable bg = new GradientDrawable(); bg.setColor(Color.TRANSPARENT); bg.setCornerRadius(shape.topLeft); window.setBackgroundDrawable(bg);
        }
        if (!state.windowBackgroundChanged || state.windowRadiusPx != radiusPx) window.setBackgroundBlurRadius(radiusPx);
        state.windowBackgroundChanged = state.windowBlurApplied = state.applied = true;
        state.windowBlurRoot = root; state.windowShape = shape; state.windowRadiusPx = radiusPx;
    }

    static boolean isBoundedSurface(int h, int displayH) { return h > 0 && displayH > 0 && h < Math.round(displayH * 0.80f); }

    private static boolean isBoundedSurface(Window window) {
        View decor = window.getDecorView(); if (decor == null || decor.getHeight() <= 0) return false;
        DisplayMetrics m = new DisplayMetrics();
        try { window.getWindowManager().getDefaultDisplay().getRealMetrics(m); } catch (Throwable ignored) { m.heightPixels = decor.getRootView().getHeight(); }
        return isBoundedSurface(decor.getHeight(), m.heightPixels);
    }

    private static State stateFor(Window w) { synchronized (STATES) { State s = STATES.get(w); if (s == null) STATES.put(w, s = new State()); return s; } }
    private static boolean applyMiuiLocalBlur(Window w, View decor, int r, int o, State s) { ++s.pass; return applyMiuiLocalBlur(w, decor, resolveKeyboardRoot(decor, s), r, o, s); }

    private static boolean applyMiuiLocalBlur(Window window, View decor, View root, int radiusPx, int customOpacity, State state) {
        boolean applied = applyKeyboardLocalBlur(window, decor, root, radiusPx, customOpacity, state), navApplied = false;
        if (applied && state.navigationEnabled) {
            Drawable theme = state.localBlurDrawable != null ? state.localOriginalBackground : root == null ? null : root.getBackground();
            resolveNavigation(root, theme, state);
            if (state.navigation.blurFailureListener == null) state.navigation.blurFailureListener = blurFailureListener(window, state);
            Object prev = state.navigation.blur; navApplied = state.navigation.update(root, state.navInput, state.navTint, radiusPx);
            if (navApplied && state.navigation.blur != null && state.navigation.blur != prev) state.blurCommitPending = true;
            if (!navApplied && state.navInput != null && NavigationSurface.supportsTint(state.navTint) && !"strip backdrop unavailable".equals(state.navReason)) {
                Log.i(TAG, "navigation kept stock: " + (state.navReason = "strip backdrop unavailable"));
            }
        } else {
            state.navigation.clear();
            if (applied && !"disabled by setting".equals(state.navReason)) Log.i(TAG, "navigation kept stock: " + (state.navReason = "disabled by setting"));
        }
        if (state.navigationJoined != navApplied) {
            state.navigationJoined = navApplied;
            if (applied && !(applied = applyKeyboardLocalBlur(window, decor, root, radiusPx, customOpacity, state))) { state.navigationJoined = navApplied = false; state.navigation.clear(); }
        }
        if (state.settingsLoaded) {
            if (applied && navApplied && root != null && KEYBOARD_ROOT_TAG.equals(root.getTag())) {
                if (!Boolean.TRUE.equals(state.seamlessGlass) || state.seamlessWindowAlpha >= 0 || state.structurePass == state.pass) {
                    state.seamlessWindowAlpha = -1;
                    if (!GboardSeamlessNavBarRuntime.onFrostedSurfaceApplied(window)) {
                        state.navigationEnabled = state.navigationJoined = false; state.navigation.clear();
                        state.seamlessGlass = Boolean.FALSE; GboardSeamlessNavBarRuntime.restore(window);
                        return applyKeyboardLocalBlur(window, decor, root, radiusPx, customOpacity, state);
                    }
                    state.seamlessGlass = Boolean.TRUE;
                }
            } else if (applied) reconcileWindowStrip(window, root, customOpacity, state);
            else releaseWindowNavigation(window, state);
        }
        return applied;
    }

    private static void reconcileWindowStrip(Window window, View root, int customOpacity, State state) {
        int alpha = state.navigationEnabled ? windowStripAlpha(root, customOpacity, state) : -1;
        if (alpha < 0) { releaseWindowNavigation(window, state); return; }
        if (Boolean.TRUE.equals(state.seamlessGlass) && state.seamlessWindowAlpha == alpha && state.structurePass != state.pass) return;
        if (GboardSeamlessNavBarRuntime.onWindowStripApplied(window, alpha)) { state.seamlessGlass = Boolean.TRUE; state.seamlessWindowAlpha = alpha; return; }
        state.navigationEnabled = false; releaseWindowNavigation(window, state);
    }

    private static void releaseWindowNavigation(Window window, State state) {
        state.seamlessWindowAlpha = -1; if (!Boolean.FALSE.equals(state.seamlessGlass)) { GboardSeamlessNavBarRuntime.restore(window); state.seamlessGlass = Boolean.FALSE; }
    }

    private static int windowStripAlpha(View root, int customOpacity, State state) {
        if (!NavigationSurface.usesWindowStrip(root)) return -1;
        Drawable theme = state.localBlurDrawable != null ? state.localOriginalBackground : root.getBackground();
        int alpha = customOpacity >= 0 ? customOpacity : effectiveAlpha(navigationTint(root, theme, state));
        return alpha >= 0 && alpha < OPAQUE ? alpha : -1;
    }

    private static int effectiveAlpha(Drawable d) {
        if (d == null) return -1; int alpha = d.getAlpha();
        return d instanceof GradientDrawable g && g.getColor() != null
                ? Math.round(alpha * Color.alpha(g.getColor().getColorForState(g.getState(), g.getColor().getDefaultColor())) / (float) OPAQUE) : alpha;
    }

    private static Consumer<Throwable> blurFailureListener(Window window, State state) {
        WeakReference<Window> ref = new WeakReference<>(window);
        return failure -> {
            if (!state.blurDrawFailureCounted) { state.blurDrawFailureCounted = true; BLUR_DRAW_FAILURES.incrementAndGet(); }
            Window cur = ref.get(); View decor = cur == null ? null : cur.getDecorView();
            if (decor != null) decor.post(() -> cleanupStep(() -> { if (isCurrent(cur, state)) disable(cur); }));
            Log.w(TAG, "blur drawable failed to draw; using the theme for this keyboard session", failure);
        };
    }

    private static void resolveNavigation(View root, Drawable original, State state) {
        if (state.navPass == state.pass && state.navRoot == root && state.navOriginal == original) return;
        state.navPass = state.pass; state.navRoot = root; state.navOriginal = original;
        state.navInput = state.navigationEnabled ? NavigationSurface.navigationInput(root, state.location, state.inputLocation) : null;
        state.navTint = state.navInput == null ? null : navigationTint(root, original, state);
        String reason = !state.navigationEnabled ? "disabled by setting" : state.navInput == null ? NavigationSurface.rejectReason
                : !NavigationSurface.supportsTint(state.navTint) ? "unsupported tint " + describe(state.navTint) : null;
        if (!Objects.equals(reason, state.navReason)) { state.navReason = reason; Log.i(TAG, reason == null ? "navigation admitted" : "navigation kept stock: " + reason); }
    }

    private static String describe(Drawable d) {
        return d instanceof GradientDrawable g ? "GradientDrawable shape=" + g.getShape() + " color=" + (g.getColor() != null) + " state=" + (d.getConstantState() != null)
                : d == null ? "null" : d.getClass().getName();
    }

    private static Drawable navigationTint(View root, Drawable theme, State state) {
        Drawable body = null;
        if (root != null && root.getVisibility() == View.VISIBLE) {
            for (Target t : state.targets) {
                View v = (t.kinds & TARGET_SURFACE) != 0 && t.tag.contains(".keyboard-body-area") ? t.view.get() : null;
                if (v != null && v.getBackground() != null && visibleWithin(v, root)) { body = v.getBackground(); break; }
            }
        }
        return opacityTarget(body != null ? body : theme);
    }

    private static boolean visibleWithin(View v, View root) {
        for (View c = v; c != null; c = c.getParent() instanceof View p ? p : null) { if (c.getVisibility() != View.VISIBLE) return false; if (c == root) return true; }
        return false;
    }

    private static boolean applyKeyboardLocalBlur(Window window, View decor, View root, int radiusPx, int customOpacity, State state) {
        try {
            if (root == null) return false;
            ensureTargets(decor, root, state);
            if (state.localBlurDrawable != null && (state.localBlurView != root
                    || root.getBackground() != state.localCombinedBackground || movedToAnotherWindow(root, state.localBlurWindowToken))) restoreLocalBackground(state);
            Drawable original = state.localBlurView == root && state.localBlurDrawable != null ? state.localOriginalBackground : root.getBackground();
            GboardFrostedGlassShape shape = GboardFrostedGlassShape.resolve(root, original); if (shape == null) return false;
            boolean joined = false;
            if (state.navigationEnabled && state.navigationJoined) {
                resolveNavigation(root, original, state);
                joined = state.navInput != null && NavigationSurface.supportsTint(state.navTint) && root.getWidth() == state.navInput.getWidth()
                        && shape.bounds.left == 0 && shape.bounds.top == 0 && shape.bounds.right == root.getWidth()
                        && shape.bounds.bottom == root.getHeight() && (shape.bottomLeft > 0 || shape.bottomRight > 0);
            }
            if (joined) shape = shape.withoutBottomCorners();
            applyThemeOpacity(decor, root, customOpacity, state);
            if (state.localRenderNode != null && state.localRenderRoot == root && state.localRadiusPx == radiusPx && shape.sameGeometry(state.localShape)) return state.applied;
            if (state.localBlurView == root && state.localBlurDrawable != null) {
                if (state.localRadiusPx != radiusPx || !shape.sameGeometry(state.localShape)) {
                    configureBlurDrawable(state.localBlurDrawable, radiusPx, shape);
                    ((ThemeBlurBackground) state.localCombinedBackground).updateBounds(shape, root.getWidth(), root.getHeight(), joined);
                    state.localRadiusPx = radiusPx; state.localShape = shape; root.invalidate(); root.invalidateOutline();
                }
                return true;
            }
            Object blurDrawable = null; try { blurDrawable = createBackgroundBlurDrawable(root, radiusPx, shape); } catch (ReflectiveOperationException ignored) {}
            if (blurDrawable != null) {
                if (state.localRenderNode != null || state.windowBackgroundChanged) { clearRenderNode(state); clearWindowBlur(window, state, false); }
                ThemeBlurBackground combined = new ThemeBlurBackground(original, (Drawable) blurDrawable);
                combined.updateBounds(shape, root.getWidth(), root.getHeight(), joined);
                combined.setBlurFailureListener(blurFailureListener(window, state)); root.setBackground(combined); root.invalidate();
                state.localBlurView = root; state.localBlurWindowToken = root.getWindowToken(); state.localBlurDrawable = blurDrawable;
                state.localOriginalBackground = original; state.localCombinedBackground = combined;
                state.localRadiusPx = radiusPx; state.localShape = shape; state.blurCommitPending = state.applied = true;
                Log.i(TAG, "applied local radius=" + radiusPx + " corners=" + shape.topLeft + "," + shape.topRight + "," + shape.bottomLeft + "," + shape.bottomRight);
                return true;
            }
            return applyRenderNodeBlur(window, root, shape, radiusPx, state);
        } catch (Throwable t) { Log.w(TAG, "clipped blur unavailable: " + t.getClass().getSimpleName(), t); return false; }
    }

    private static boolean applyRenderNodeBlur(Window window, View root, GboardFrostedGlassShape shape, int radiusPx, State state) throws ReflectiveOperationException {
        View rootDecor = root.getRootView(); Field rnField = rootDecor == null ? null : GboardReflect.findField(View.class, "mRenderNode");
        Object rn = rnField == null ? null : rnField.get(rootDecor); if (rn == null) return false;
        Class<?> rnCls = rn.getClass(); int[] kLoc = new int[2], dLoc = new int[2]; root.getLocationInWindow(kLoc); rootDecor.getLocationInWindow(dLoc);
        state.localBlurView = rootDecor; state.localRenderNode = rn;
        boolean modeOk = Boolean.TRUE.equals(reqMethod(rnCls, "setBackgroundBlurMode", int.class).invoke(rn, 1));
        boolean radiusOk = Boolean.TRUE.equals(reqMethod(rnCls, "setBackgroundBlurRadius", int.class).invoke(rn, radiusPx));
        reqMethod(rnCls, "setBackgroundBlurScaleRatio", float.class).invoke(rn, 0.5f);
        reqMethod(rnCls, "setMiBackgroundBlurPath", Path.class).invoke(rn, shape.path(kLoc[0] - dLoc[0], kLoc[1] - dLoc[1]));
        Method setEnhance = GboardReflect.findMethod(rnCls, "setMiBackgroundBlurEnhanceFlag", int.class);
        if (setEnhance != null) try { setEnhance.invoke(rn, 1); } catch (Throwable ignored) {}
        window.clearFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND); window.setBackgroundBlurRadius(radiusPx); state.windowBlurApplied = true;
        rootDecor.invalidate(); state.localBlurView = rootDecor; state.localRenderNode = rn;
        if (state.applied = modeOk || radiusOk) { state.localRenderRoot = root; state.localRadiusPx = radiusPx; state.localShape = shape; }
        return state.applied;
    }

    private static Object createBackgroundBlurDrawable(View target, int radiusPx, GboardFrostedGlassShape shape) throws ReflectiveOperationException {
        if (BLUR_DRAW_FAILURES.get() >= MAX_BLUR_DRAW_FAILURES) return null;
        Object vr = reqMethod(View.class, "getViewRootImpl").invoke(target);
        Object drawable = vr == null ? null : reqMethod(vr.getClass(), "createBackgroundBlurDrawable").invoke(vr);
        if (!(drawable instanceof Drawable)) return null;
        configureBlurDrawable(drawable, radiusPx, shape);
        reqMethod(drawable.getClass(), "setVisible", boolean.class, boolean.class).invoke(drawable, true, false); return drawable;
    }

    private static Method reqMethod(Class<?> cls, String name, Class<?>... params) throws NoSuchMethodException {
        Method m = GboardReflect.findMethod(cls, name, params); if (m == null) throw new NoSuchMethodException(cls.getName() + "#" + name); return m;
    }

    private static boolean movedToAnotherWindow(View view, Object token) { Object c = view.getWindowToken(); return c != null && c != token; }

    private static void configureBlurDrawable(Object drawable, int radiusPx, GboardFrostedGlassShape shape) throws ReflectiveOperationException {
        Class<?> cls = drawable.getClass(); reqMethod(cls, "setBlurRadius", int.class).invoke(drawable, radiusPx);
        Method four = GboardReflect.findMethod(cls, "setCornerRadius", float.class, float.class, float.class, float.class);
        if (four != null) { four.invoke(drawable, shape.topLeft, shape.topRight, shape.bottomLeft, shape.bottomRight); return; }
        if (!shape.isUniform()) throw new NoSuchMethodException("setCornerRadius(float, float, float, float)");
        reqMethod(cls, "setCornerRadius", float.class).invoke(drawable, shape.topLeft);
    }

    private static View resolveKeyboardRoot(View decor, State state) {
        View c = state.rootCache;
        if (!state.structureDirty && c != null && state.rootCacheTag != null && state.rootCacheTag.equals(c.getTag())
                && c.isAttachedToWindow() && isUsableRoot(c) && c.getRootView() == decor) return c;
        View root = findUsableViewWithTag(decor, KEYBOARD_ROOT_TAG);
        if (root == null) root = findUsableViewWithTag(decor, FLOATING_KEYBOARD_ROOT_TAG);
        state.rootCache = root; state.rootCacheTag = root == null ? null : root.getTag(); return root;
    }

    private static boolean canUseWindowShape(Window w, View r, GboardFrostedGlassShape s) { return canUseWindowShape(w, r, s, new int[2]); }
    private static boolean canUseWindowShape(Window w, View r, GboardFrostedGlassShape s, int[] loc) {
        if (r == null || s == null || !s.isUniform()) return false;
        View d = w.getDecorView(); r.getLocationInWindow(loc);
        return loc[0] == 0 && loc[1] == 0 && s.bounds.left == 0 && s.bounds.top == 0 && s.bounds.right == d.getWidth() && s.bounds.bottom == d.getHeight();
    }

    private static final class ThemeBlurBackground extends GboardFrostedGlassLayerDrawable {
        private final Drawable theme; private Path joinedPath;
        ThemeBlurBackground(Drawable theme, Drawable blur) { super(theme == null ? new Drawable[] {blur} : new Drawable[] {theme, blur}, blur); this.theme = theme; }
        void updateBounds(GboardFrostedGlassShape s, int w, int h, boolean joined) {
            joinedPath = joined ? s.path(0, 0) : null;
            setLayerInset(getNumberOfLayers() - 1, s.bounds.left, s.bounds.top, w - s.bounds.right, h - s.bounds.bottom);
        }
        @Override public void getOutline(Outline o) {
            try { if (joinedPath != null) o.setPath(joinedPath); else if (theme != null) theme.getOutline(o); else o.setEmpty(); }
            catch (Throwable ignored) { o.setEmpty(); }
        }
    }

    private static View findUsableViewWithTag(View v, String tag) {
        if (v == null) return null;
        if (tag.equals(v.getTag()) && isUsableRoot(v)) return v;
        if (v instanceof ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) { View m = findUsableViewWithTag(g.getChildAt(i), tag); if (m != null) return m; }
        return null;
    }

    private static boolean isUsableRoot(View v) { return v.getVisibility() == View.VISIBLE && v.getWidth() > 0 && v.getHeight() > 0 && v.isShown(); }
    private static void applyThemeOpacity(View scope, int customOpacity, State state) { ++state.pass; applyThemeOpacity(scope, scope, customOpacity, state); }

    private static void applyThemeOpacity(View decor, View root, int customOpacity, State state) {
        if (decor == null) return; ensureTargets(decor, root, state);
        if (state.customKeyOpacity < 0) restoreAlphas(state.originalKeyAlphas);
        for (int i = 0; i < state.targets.size(); i++) {
            Target t = state.targets.get(i); View v = t.view.get();
            if (v == null || !t.tag.equals(v.getTag()) || (v != decor && v.getParent() == null)) {
                if (state.structurePass != state.pass) { discoverTargets(decor, root, state); i = -1; } continue;
            }
            if ((t.kinds & TARGET_KEY) != 0 && state.customKeyOpacity >= 0) applyKeyOpacity(v, v.getBackground(), state);
            if ((t.kinds & TARGET_ACTION_KEY) != 0 && state.customKeyOpacity >= 0) {
                applyKeyOpacity(v, v.getBackground(), state); if (v instanceof ImageView img) applyKeyOpacity(v, img.getDrawable(), state);
            }
            if ((t.kinds & TARGET_SURFACE) != 0) applySurfaceOpacity(v, customOpacity, state);
        }
    }

    private static void applySurfaceOpacity(View view, int customOpacity, State state) {
        Drawable bg = opacityTarget(view == state.localBlurView && state.localBlurDrawable != null
                && view.getBackground() == state.localCombinedBackground ? state.localOriginalBackground : view.getBackground());
        if (bg == null) return;
        SurfaceAlpha saved = state.originalSurfaceAlphas.get(bg);
        if (saved == null) state.originalSurfaceAlphas.put(bg, saved = new SurfaceAlpha(bg.getAlpha()));
        updateTrackedAlpha(view, bg, saved, customOpacity >= 0 ? customOpacity : saved.original);
    }

    private static void applyKeyOpacity(View view, Drawable source, State state) {
        Drawable target = opacityTarget(source); if (target == null) return;
        SurfaceAlpha saved = state.originalKeyAlphas.get(target); int current = target.getAlpha();
        if (saved == null) { if (current == 0) return; target.mutate(); state.originalKeyAlphas.put(target, saved = new SurfaceAlpha(current)); }
        else if (current == 0 && saved.observed != 0) { state.originalKeyAlphas.remove(target); return; }
        updateTrackedAlpha(view, target, saved, state.customKeyOpacity);
    }

    private static void updateTrackedAlpha(View view, Drawable target, SurfaceAlpha saved, int alpha) {
        int cur = target.getAlpha();
        if (saved.requested != alpha || saved.observed != cur) {
            if (cur != alpha) setSurfaceAlpha(target, alpha);
            saved.requested = alpha; saved.observed = target.getAlpha();
            if (saved.observed != cur) view.invalidate();
        }
    }

    private static void ensureTargets(View decor, View root, State state) {
        if (state.targetsPass == state.pass) return;
        if (state.structureDirty || state.targetsRoot != root || (root instanceof ViewGroup g && g.getChildCount() != state.targetsRootChildCount)
                || (state.customKeyOpacity >= 0 && hasScrollContainerChanged(decor, state))) discoverTargets(decor, root, state);
        state.targetsPass = state.pass;
    }

    private static void discoverTargets(View decor, View root, State state) {
        state.targets.clear(); state.scrollContainers.clear(); collectTargets(decor, true, state.targets, state.scrollContainers);
        state.targetsRoot = root; state.targetsRootChildCount = root instanceof ViewGroup g ? g.getChildCount() : -1;
        state.structureDirty = false; state.targetsPass = state.structurePass = state.pass;
        if (!state.originalKeyAlphas.isEmpty()) pruneKeyAlphas(state);
    }

    private static void collectTargets(View view, boolean parentVisible, List<Target> out, List<ScrollContainer> scrollers) {
        if (view == null) return; boolean vis = parentVisible && view.getVisibility() == View.VISIBLE;
        if (view.getTag() instanceof String tag) { int k = targetKinds(tag); if (k != 0) out.add(new Target(view, tag, k)); }
        if (view instanceof ViewGroup g) {
            int before = out.size(); for (int i = 0; i < g.getChildCount(); i++) collectTargets(g.getChildAt(i), vis, out, scrollers);
            if (vis && hasKeyTargetsSince(out, before) && isScrollable(g)) scrollers.add(new ScrollContainer(g));
        }
    }

    private static boolean hasKeyTargetsSince(List<Target> targets, int start) {
        for (int i = start; i < targets.size(); i++) if ((targets.get(i).kinds & (TARGET_KEY | TARGET_ACTION_KEY)) != 0) return true;
        return false;
    }
    private static boolean hasScrollContainerChanged(View decor, State state) {
        for (int i = 0; i < state.scrollContainers.size(); i++) if (state.scrollContainers.get(i).hasChanged(decor)) return true;
        return false;
    }
    private static boolean isScrollable(ViewGroup g) {
        try { return g.canScrollVertically(1) || g.canScrollVertically(-1) || g.canScrollHorizontally(1) || g.canScrollHorizontally(-1); }
        catch (Throwable ignored) { return false; }
    }

    static int targetKinds(String tag) {
        if (tag == null || hasSelectorToken(tag, ".for-candidate-key")) return 0; int kinds = 0;
        for (int i = 0; i < KEY_TOKENS.length; i++) {
            String tok = KEY_TOKENS[i];
            if (i < 4 ? (tag.equals(tok) || tag.startsWith(tok + ".")) : hasSelectorToken(tag, tok)) { kinds |= TARGET_KEY; break; }
        }
        if (tag.equals(".background-icon.for-action-key") || tag.startsWith(".background-icon.for-action-key.")) kinds |= TARGET_ACTION_KEY;
        if (tag.equals(".keyboard-base-area") || tag.equals(KEYBOARD_ROOT_TAG) || tag.contains(".keyboard-header-area")
                || tag.contains(".keyboard-body-area") || tag.startsWith(".candidates-area")) kinds |= TARGET_SURFACE;
        return kinds;
    }

    private static boolean hasSelectorToken(String tag, String token) { return tag.endsWith(token) || tag.contains(token + "."); }

    private static void pruneKeyAlphas(State state) {
        Map<Drawable, Boolean> live = new IdentityHashMap<>();
        for (Target t : state.targets) {
            if ((t.kinds & (TARGET_KEY | TARGET_ACTION_KEY)) == 0) continue; View v = t.view.get(); if (v == null) continue;
            Drawable bg = opacityTarget(v.getBackground()); if (bg != null) live.put(bg, Boolean.TRUE);
            if (v instanceof ImageView img) { Drawable d = opacityTarget(img.getDrawable()); if (d != null) live.put(d, Boolean.TRUE); }
        }
        for (var it = state.originalKeyAlphas.entrySet().iterator(); it.hasNext(); ) {
            var e = it.next(); if (live.containsKey(e.getKey())) continue;
            try { setSurfaceAlpha(e.getKey(), e.getValue().original); } catch (Throwable ignored) {} it.remove();
        }
    }

    private static final class Target { final WeakReference<View> view; final String tag; final int kinds;
        Target(View v, String t, int k) { view = new WeakReference<>(v); tag = t; kinds = k; } }

    private static final class ScrollContainer {
        final WeakReference<ViewGroup> container; final int childCount, childrenSignature;
        ScrollContainer(ViewGroup g) { container = new WeakReference<>(g); childCount = g.getChildCount(); childrenSignature = sig(g, childCount); }
        boolean hasChanged(View decor) {
            try { ViewGroup g = container.get(); if (g == null || (g != decor && g.getParent() == null)) return true;
                int c = g.getChildCount(); return c != childCount || sig(g, c) != childrenSignature; }
            catch (Throwable ignored) { return false; }
        }
        private static int sig(ViewGroup g, int c) { int h = 1; for (int i = 0; i < c; i++) h = 31 * h + System.identityHashCode(g.getChildAt(i)); return h; }
    }

    private static void restoreAlphas(Map<Drawable, SurfaceAlpha> alphas) {
        if (alphas.isEmpty()) return;
        for (var e : alphas.entrySet()) try { setSurfaceAlpha(e.getKey(), e.getValue().original); } catch (Throwable ignored) {}
        alphas.clear();
    }

    private static Drawable opacityTarget(Drawable d) {
        for (int i = 0; i < 16; i++) {
            if (d instanceof DrawableWrapper w) d = w.getDrawable();
            else if (d instanceof RippleDrawable r) { Drawable bg = r.findDrawableByLayerId(android.R.id.background); if (bg == null || bg == d) return null; d = bg; }
            else break;
        }
        return d;
    }

    private static void setSurfaceAlpha(Drawable d, int alpha) {
        if (d instanceof ColorDrawable c) c.setColor((c.getColor() & 0x00ffffff) | (alpha << 24)); else d.setAlpha(alpha);
    }

    private static final class SurfaceAlpha { final int original; int requested = -1, observed; SurfaceAlpha(int o) { original = observed = o; } }

    private static void restoreLocalBackground(State state) {
        restoreAlphas(state.originalKeyAlphas); state.navigation.clear(); state.navigationJoined = false; restoreAlphas(state.originalSurfaceAlphas);
        if (state.localBlurView != null && state.localBlurDrawable != null) {
            cleanupStep(() -> { if (state.localBlurView.getBackground() == state.localCombinedBackground) state.localBlurView.setBackground(state.localOriginalBackground); });
            cleanupStep(() -> state.localBlurView.invalidate());
            if (state.localBlurDrawable instanceof Drawable d) cleanupStep(() -> d.setVisible(false, false));
        }
        state.localBlurView = null; state.localBlurWindowToken = null; state.localBlurDrawable = null;
        state.localOriginalBackground = null; state.localCombinedBackground = null; state.localShape = null;
    }

    private static boolean isCurrent(Window window, State state) { synchronized (STATES) { return STATES.get(window) == state; } }

    private static void clearRenderNode(State state) throws ReflectiveOperationException {
        if (state.localRenderNode == null) return; Class<?> t = state.localRenderNode.getClass();
        reqMethod(t, "setBackgroundBlurRadius", int.class).invoke(state.localRenderNode, 0);
        reqMethod(t, "setBackgroundBlurMode", int.class).invoke(state.localRenderNode, 0);
        state.localRenderNode = null; state.localRenderRoot = null; if (state.localBlurView != null) state.localBlurView.invalidate();
    }

    private static void clearWindowBlur(Window window, State state, boolean alsoDecor) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && state.windowBlurApplied) {
            cleanupStep(() -> window.setBackgroundBlurRadius(0)); state.windowBlurApplied = false;
        }
        if (state.windowBackgroundChanged) {
            cleanupStep(() -> { window.setBackgroundDrawable(state.originalWindowBackground);
                View d = alsoDecor ? window.getDecorView() : null; if (d != null) d.setBackground(state.originalWindowBackground); });
            state.windowBackgroundChanged = false;
        }
    }

    private static void disable(Window window) {
        State state; synchronized (STATES) { state = STATES.remove(window); }
        if (state == null) { cleanupStep(() -> GboardSeamlessNavBarRuntime.restore(window)); return; }
        ++state.layoutGeneration; state.hiding = state.blurCommitPending = false; cancelScheduledWork(state);
        if (state.localRenderNode != null) {
            cleanupStep(() -> { try { clearRenderNode(state); } catch (ReflectiveOperationException e) { throw new IllegalStateException(e); } });
            state.localRenderNode = null; state.localRenderRoot = null;
        }
        cleanupStep(() -> restoreLocalBackground(state)); clearWindowBlur(window, state, true);
        state.applied = false; cleanupStep(() -> GboardSeamlessNavBarRuntime.restore(window)); Log.i(TAG, "cleared");
    }

    private static void cleanupStep(Runnable step) { try { step.run(); } catch (Throwable ignored) {} }

    private static Context contextOf(Window window) {
        try {
            Context c = window.getContext();
            while (c instanceof ContextWrapper w && c != w.getBaseContext()) { if (c instanceof InputMethodService) return c; c = w.getBaseContext(); }
            return c;
        } catch (Throwable ignored) { return null; }
    }

    private static Window windowOf(InputMethodService s) { try { Dialog d = s.getWindow(); return d == null ? null : d.getWindow(); } catch (Throwable ignored) { return null; } }

    private static final class NavigationSurface {
        private View input; private boolean originalWillNotDraw; private Drawable source, tint, blur;
        private LayerDrawable surface; private Object windowToken; Consumer<Throwable> blurFailureListener;
        private final Rect bounds = new Rect(), nextBounds = new Rect(); private int radius;
        private ColorStateList color; private int[] drawableState; static String rejectReason;

        static boolean supportsTint(Drawable theme) {
            return theme != null && theme.getConstantState() != null && (theme instanceof ColorDrawable
                    || (theme instanceof GradientDrawable g && g.getShape() == GradientDrawable.RECTANGLE && g.getColor() != null));
        }

        boolean update(View root, View target, Drawable theme, int radiusPx) {
            try {
                if (target == null || !supportsTint(theme)) { clear(); return false; }
                ColorStateList nextColor = theme instanceof GradientDrawable g ? g.getColor() : null;
                nextBounds.set(0, target.getHeight() - target.getPaddingBottom(), target.getWidth(), target.getHeight());
                if (input != target || source != theme || movedToAnotherWindow(target, windowToken)) {
                    clear(); Drawable nextTint = theme.getConstantState().newDrawable().mutate();
                    if (nextTint instanceof GradientDrawable g) { g.setCornerRadii(null); g.setCornerRadius(0); }
                    Drawable nextBlur = (Drawable) createBackgroundBlurDrawable(target, radiusPx, GboardFrostedGlassShape.rectangle(nextBounds));
                    if (nextBlur == null) return false;
                    input = target; windowToken = target.getWindowToken(); originalWillNotDraw = target.willNotDraw();
                    source = theme; tint = nextTint; blur = nextBlur;
                    GboardFrostedGlassLayerDrawable layers = new GboardFrostedGlassLayerDrawable(new Drawable[] {blur, tint}, blur);
                    layers.setBlurFailureListener(blurFailureListener); surface = layers; surface.setBounds(nextBounds);
                    bounds.set(nextBounds); radius = radiusPx; target.getOverlay().add(surface);
                }
                if (!target.willNotDraw()) target.setWillNotDraw(true);
                if (theme instanceof GradientDrawable && !Objects.equals(color, nextColor)) { ((GradientDrawable) tint).setColor(nextColor); color = nextColor; }
                else if (theme instanceof ColorDrawable c && ((ColorDrawable) tint).getColor() != c.getColor()) ((ColorDrawable) tint).setColor(c.getColor());
                if (tint.getAlpha() != theme.getAlpha()) setSurfaceAlpha(tint, theme.getAlpha());
                if (tint.getColorFilter() != theme.getColorFilter()) tint.setColorFilter(theme.getColorFilter());
                if (tint.isStateful()) { int[] ns = root.getDrawableState(); if (ns != drawableState) { tint.setState(ns); drawableState = ns; } }
                if (!bounds.equals(nextBounds)) { surface.setBounds(nextBounds); bounds.set(nextBounds); }
                if (radius != radiusPx) { configureBlurDrawable(blur, radiusPx, GboardFrostedGlassShape.rectangle(nextBounds)); radius = radiusPx; }
                return true;
            } catch (Throwable ignored) { clear(); return false; }
        }

        private static View navigationInput(View root, int[] rootLoc, int[] inputLoc) {
            View input = navigationInputOrNull(root, rootLoc, inputLoc); if (input != null) rejectReason = null; return input;
        }

        private static View navigationInputOrNull(View root, int[] rootLoc, int[] inputLoc) {
            if (root == null || !KEYBOARD_ROOT_TAG.equals(root.getTag())) return reject("not the docked keyboard root");
            View v = findInputView(root); if (v == null) return reject("no InputView ancestor"); int pad = v.getPaddingBottom();
            if (pad <= 0 || pad >= v.getHeight() || v.getBackground() != null)
                return reject("InputView padding=" + pad + " height=" + v.getHeight() + " background=" + (v.getBackground() != null));
            root.getLocationInWindow(rootLoc); v.getLocationInWindow(inputLoc); int left = rootLoc[0] - inputLoc[0];
            if (left < 0 || left + root.getWidth() > v.getWidth())
                return reject("root outside InputView: left=" + left + " width=" + root.getWidth() + "/" + v.getWidth());
            if (rootLoc[1] - inputLoc[1] + root.getHeight() != v.getHeight() - pad)
                return reject("root not adjacent: rootY=" + rootLoc[1] + " inputY=" + inputLoc[1] + " rootH=" + root.getHeight() + " inputH=" + v.getHeight() + " padding=" + pad);
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                View c = g.getChildAt(i);
                if (c.getVisibility() == View.VISIBLE && c.getHeight() > 0 && c.getBottom() > v.getHeight() - pad)
                    return reject("child in nav padding: " + c.getClass().getName() + " bottom=" + c.getBottom());
            }
            return v;
        }

        private static View reject(String reason) { rejectReason = reason; return null; }
        private static View findInputView(View root) {
            for (ViewParent p = root.getParent(); p instanceof View v; p = v.getParent()) if (v.getClass().getName().equals(INPUT_VIEW_CLASS)) return v;
            return null;
        }
        static boolean usesWindowStrip(View root) {
            if (Build.VERSION.SDK_INT >= STOCK_STRIP_SDK || root == null || !KEYBOARD_ROOT_TAG.equals(root.getTag())) return false;
            View iv = findInputView(root); return iv != null && iv.getPaddingBottom() == 0;
        }
        void clear() {
            View t = input; LayerDrawable os = surface; Drawable ob = blur; boolean r = originalWillNotDraw;
            input = null; windowToken = null; source = null; tint = null; blur = null; surface = null; color = null; drawableState = null;
            if (t != null) {
                cleanupStep(() -> { if (os != null) t.getOverlay().remove(os); }); cleanupStep(() -> t.setWillNotDraw(r)); cleanupStep(t::invalidate);
            }
            if (ob != null) cleanupStep(() -> ob.setVisible(false, false));
        }
    }

    private static final class State {
        final NavigationSurface navigation = new NavigationSurface();
        boolean applied, settingsLoaded, navigationEnabled = true, navigationJoined, windowBackgroundChanged, windowBlurApplied;
        boolean decorLayoutObserverInstalled, ready, blurCommitPending, structureDirty = true, blurDrawFailureCounted, hiding;
        Boolean lastDarkMode, seamlessGlass;
        int radiusPx, customOpacity, customKeyOpacity = -1, localRadiusPx, windowRadiusPx, targetsRootChildCount = -1, seamlessWindowAlpha = -1;
        long layoutGeneration, settingsLoadedAt, pass, structurePass = -1, targetsPass = -1, navPass = -1;
        GboardFrostedGlassShape localShape, windowShape;
        View windowBlurRoot, localRenderRoot, localBlurView, targetsRoot, rootCache, navRoot, navInput;
        ViewTreeObserver preDrawTree; ViewTreeObserver.OnPreDrawListener preDrawObserver;
        Object localRenderNode, localBlurDrawable, localBlurWindowToken, rootCacheTag;
        Drawable localOriginalBackground, localCombinedBackground, originalWindowBackground, navOriginal, navTint;
        WeakReference<View> observedDecor, fallbackHost, blurCommitRedrawHost, hideRestoreHost;
        View.OnLayoutChangeListener decorLayoutObserver; Runnable fallback, blurCommitRedraw, hideRestore;
        final Map<Drawable, SurfaceAlpha> originalSurfaceAlphas = new IdentityHashMap<>(), originalKeyAlphas = new IdentityHashMap<>();
        final List<Target> targets = new ArrayList<>(); final List<ScrollContainer> scrollContainers = new ArrayList<>();
        String navReason = ""; final int[] location = new int[2], inputLocation = new int[2];
    }
}
