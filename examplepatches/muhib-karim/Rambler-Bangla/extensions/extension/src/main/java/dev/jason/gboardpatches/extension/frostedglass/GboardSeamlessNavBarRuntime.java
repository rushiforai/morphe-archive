package dev.jason.gboardpatches.extension.frostedglass;

import android.content.res.Configuration;
import android.graphics.Color;
import android.os.Build;
import android.view.*;
import androidx.annotation.RequiresApi;
import java.lang.ref.WeakReference;
import java.lang.reflect.*;
import java.util.*;
import dev.jason.gboardpatches.extension.flagsettings.GboardFlagRuntimeContext;

@RequiresApi(Build.VERSION_CODES.S)
public final class GboardSeamlessNavBarRuntime {
    private static final int EDGE_FLAGS = View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION, MAX_PENDING_DEPTH = 16;
    private static final Map<Window, State> WINDOWS = new WeakHashMap<>();
    private static final ThreadLocal<Boolean> REPLAYING = ThreadLocal.withInitial(() -> false);
    private static final ThreadLocal<ArrayDeque<WeakReference<Window>>> PENDING = new ThreadLocal<>();
    private static volatile Params cachedParams;

    private GboardSeamlessNavBarRuntime() {}
    public static void validateParams(Class<?> type) throws ReflectiveOperationException { paramsFor(type); }
    public static boolean isReplaying() { return REPLAYING.get(); }

    static Object onApplyNavBarEntry(Window window, Object owner, Object params) {
        if (REPLAYING.get()) return params;
        ArrayDeque<WeakReference<Window>> stack = PENDING.get(); if (stack == null) PENDING.set(stack = new ArrayDeque<>(4));
        while (stack.size() >= MAX_PENDING_DEPTH) stack.removeLast(); stack.addFirst(new WeakReference<>(window));
        try {
            if (window == null || params == null || !GboardFlagRuntimeContext.isUserUnlocked(window.getContext())) return params;
            if (!GboardFrostedGlassSettingsRuntime.isSeamlessNavBarEnabled()) { restore(window); return params; }
            return beforeApplyNavBar(window, owner, applyMethod(owner, params), params);
        } catch (Throwable ignored) { return params; }
    }

    static void onApplyNavBarExit(Object params) {
        if (REPLAYING.get()) return;
        ArrayDeque<WeakReference<Window>> stack = PENDING.get();
        WeakReference<Window> ref = stack == null || stack.isEmpty() ? null : stack.removeFirst();
        if (stack == null || stack.isEmpty()) PENDING.remove();
        Window w = ref == null ? null : ref.get(); if (w == null || params == null) return;
        try {
            if (!GboardFlagRuntimeContext.isUserUnlocked(w.getContext())) return;
            if (GboardFrostedGlassSettingsRuntime.isSeamlessNavBarEnabled()) afterApplyNavBar(w, params); else restore(w);
        } catch (Throwable ignored) {}
    }

    static Method applyMethod(Object owner, Object params) {
        if (owner == null || params == null) return null; Method found = null;
        for (Method m : owner.getClass().getDeclaredMethods()) {
            Class<?>[] t = m.getParameterTypes();
            if (Modifier.isStatic(m.getModifiers()) || m.getReturnType() != void.class || t.length != 2 || t[0] != Window.class || t[1] != params.getClass()) continue;
            if (found != null) return null; found = m;
        }
        if (found != null) found.setAccessible(true); return found;
    }

    public static Object beforeApplyNavBar(Window window, Object owner, Method method, Object original) {
        if (window == null || original == null || !GboardFlagRuntimeContext.isUserUnlocked(window.getContext())) return original;
        try {
            Params f = paramsFor(original.getClass()); State s = stateFor(window);
            s.owner = new WeakReference<>(owner); s.method = method; s.original = original; if (!s.glass) return original;
            int on = f.nav.getInt(original), od = f.divider.getInt(original); boolean ol = f.light.getBoolean(original);
            int nav = s.windowStripAlpha >= 0 ? translucent(on, s.windowStripAlpha) : Color.TRANSPARENT;
            int div = s.windowStripAlpha >= 0 ? translucent(od, s.windowStripAlpha) : Color.TRANSPARENT;
            boolean light = s.windowStripAlpha >= 0 ? ol : dayIcons(window, ol);
            return nav == on && div == od && light == ol ? original
                    : f.constructor.newInstance(nav, div, f.body.get(original), f.header.get(original), light);
        } catch (Throwable ignored) { return original; }
    }

    public static void afterApplyNavBar(Window window, Object params) {
        if (window == null || params == null || !GboardFlagRuntimeContext.isUserUnlocked(window.getContext())) return;
        try { Params f = paramsFor(params.getClass()); State s = stateFor(window);
            if (s.glass) applyWindow(window, s, f.nav.getInt(params), f.divider.getInt(params), f.light.getBoolean(params)); }
        catch (Throwable ignored) { restore(window); }
    }

    public static boolean onFrostedSurfaceApplied(Window window) { return applyStrip(window, -1); }
    public static boolean onWindowStripApplied(Window window, int alpha) { return applyStrip(window, alpha); }

    private static boolean applyStrip(Window window, int alpha) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || window == null || !GboardFlagRuntimeContext.isUserUnlocked(window.getContext())) return false;
        try {
            State s = stateFor(window); s.windowStripAlpha = alpha;
            boolean starting = !s.glass; if (starting) s.captureWindow(window); s.glass = true;
            if (starting && s.original != null && s.method != null) {
                Object owner = s.owner == null ? null : s.owner.get();
                if (owner != null) {
                    Object params = beforeApplyNavBar(window, owner, s.method, s.original); REPLAYING.set(true);
                    try { s.method.invoke(owner, window, params); } catch (ReflectiveOperationException ignored) {} finally { REPLAYING.remove(); }
                }
            }
            if (alpha < 0) applyWindow(window, s, Color.TRANSPARENT, Color.TRANSPARENT, dayIcons(window, stockLightIcons(s)));
            else {
                Params p = s.original == null ? null : paramsFor(s.original.getClass());
                int nav = p == null ? s.nav : p.nav.getInt(s.original), div = p == null ? s.divider : p.divider.getInt(s.original);
                applyWindow(window, s, translucent(nav, alpha), translucent(div, alpha), stockLightIcons(s));
            }
            return true;
        } catch (Throwable ignored) { restore(window); return false; }
    }

    private static int translucent(int c, int a) { return Color.alpha(c) == 255 ? (c & 0x00ffffff) | (a << 24) : c; }
    private static boolean stockLightIcons(State s) {
        try { if (s.original != null) return paramsFor(s.original.getClass()).light.getBoolean(s.original); } catch (Throwable ignored) {}
        return s.stockLightIcons;
    }
    private static boolean dayIcons(Window w, boolean stock) {
        return (w.getContext().getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) != Configuration.UI_MODE_NIGHT_YES || stock;
    }

    private static void applyWindow(Window window, State state, int nav, int divider, boolean light) {
        if ((window.getAttributes().flags & WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS) == 0) {
            state.addedDrawsBackground = true; window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        }
        if (window.getNavigationBarColor() != nav) window.setNavigationBarColor(nav);
        if (window.getNavigationBarDividerColor() != divider) window.setNavigationBarDividerColor(divider);
        if (window.isNavigationBarContrastEnforced()) window.setNavigationBarContrastEnforced(false);
        View decor = window.getDecorView(); int flags = decor.getSystemUiVisibility();
        if (state.glass && state.windowStripAlpha < 0 && Build.VERSION.SDK_INT < 36) {
            state.addedUiFlags |= EDGE_FLAGS & ~flags; if ((flags & EDGE_FLAGS) != EDGE_FLAGS) decor.setSystemUiVisibility(flags | EDGE_FLAGS);
        } else if (state.addedUiFlags != 0) { decor.setSystemUiVisibility(flags & ~state.addedUiFlags); state.addedUiFlags = 0; }
        WindowInsetsController c = window.getInsetsController(); int m = WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS, a = light ? m : 0;
        if (c != null && (c.getSystemBarsAppearance() & m) != a) c.setSystemBarsAppearance(a, m);
    }

    public static void restore(Window window) {
        State state; synchronized (WINDOWS) { state = WINDOWS.remove(window); } if (state == null || !state.glass) return;
        try {
            Object owner = state.owner == null ? null : state.owner.get();
            if (owner != null && state.method != null && state.original != null) {
                REPLAYING.set(true); try { state.method.invoke(owner, window, state.original); } finally { REPLAYING.remove(); }
            }
        } catch (Throwable ignored) {}
        int nav = state.nav, divider = state.divider;
        try { if (state.original != null) { Params f = paramsFor(state.original.getClass()); nav = f.nav.getInt(state.original); divider = f.divider.getInt(state.original); } }
        catch (Throwable ignored) {}
        int nc = nav, dc = divider;
        step(() -> window.setNavigationBarColor(nc)); step(() -> window.setNavigationBarDividerColor(dc)); step(() -> window.setNavigationBarContrastEnforced(state.contrast));
        step(() -> { View d = window.getDecorView(); d.setSystemUiVisibility(d.getSystemUiVisibility() & ~state.addedUiFlags); });
        if (state.addedDrawsBackground) step(() -> window.clearFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS));
        step(() -> { WindowInsetsController c = window.getInsetsController(); if (c != null) c.setSystemBarsAppearance(
                stockLightIcons(state) ? WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS : 0, WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS); });
    }

    private static void step(Runnable r) { try { r.run(); } catch (Throwable ignored) {} }
    private static Params paramsFor(Class<?> t) throws ReflectiveOperationException { Params c = cachedParams; return c != null && c.type == t ? c : (cachedParams = new Params(t)); }
    private static State stateFor(Window w) { synchronized (WINDOWS) { State s = WINDOWS.get(w); if (s == null) WINDOWS.put(w, s = new State()); return s; } }

    private static final class Params {
        final Class<?> type; final Field nav, divider, body, header, light; final Constructor<?> constructor;
        Params(Class<?> type) throws ReflectiveOperationException {
            this.type = type; nav = field(type, "a", int.class); divider = field(type, "b", int.class);
            body = type.getDeclaredField("c"); header = field(type, "d", body.getType()); light = field(type, "e", boolean.class);
            if (!Modifier.isFinal(body.getModifiers()) || Modifier.isStatic(body.getModifiers())) throw new NoSuchFieldException("c must be a final instance field");
            body.setAccessible(true);
            if (body.getType().getMethod("isPresent").getReturnType() != boolean.class) throw new NoSuchMethodException("isPresent");
            constructor = type.getDeclaredConstructor(int.class, int.class, body.getType(), body.getType(), boolean.class); constructor.setAccessible(true);
        }
        private static Field field(Class<?> t, String n, Class<?> vt) throws ReflectiveOperationException {
            Field f = t.getDeclaredField(n); if (f.getType() != vt || Modifier.isStatic(f.getModifiers()) || !Modifier.isFinal(f.getModifiers())) throw new NoSuchFieldException(n);
            f.setAccessible(true); return f;
        }
    }

    private static final class State {
        int nav, divider, addedUiFlags, windowStripAlpha = -1; boolean contrast, stockLightIcons, glass, addedDrawsBackground;
        WeakReference<Object> owner; Method method; Object original;
        void captureWindow(Window w) {
            nav = w.getNavigationBarColor(); divider = w.getNavigationBarDividerColor(); contrast = w.isNavigationBarContrastEnforced();
            WindowInsetsController c = w.getInsetsController();
            stockLightIcons = c != null && (c.getSystemBarsAppearance() & WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS) != 0;
        }
    }
}
