package dev.jason.gboardpatches.extension.frostedglass;

import android.os.Build;
import android.view.Window;

public final class GboardFrostedGlassLifecycleRuntime {
    private GboardFrostedGlassLifecycleRuntime() {}
    private static boolean ok() { return Build.VERSION.SDK_INT >= Build.VERSION_CODES.S; }
    public static void afterConfigureWindow(Window w, boolean f, boolean c) { if (ok()) try { GboardFrostedGlassRuntime.afterConfigureWindow(w, f, c); } catch (Throwable ignored) {} }
    public static void onInputViewStarted(Object r) { if (ok()) try { GboardFrostedGlassRuntime.onWindowShown(r); } catch (Throwable ignored) {} }
    public static void onInputWindowHidden(Object r) { if (ok()) try { GboardFrostedGlassRuntime.onWindowHidden(r); } catch (Throwable ignored) {} }
    public static Object onApplyNavBarEntry(Window w, Object o, Object p) {
        if (!ok()) return p;
        try { return GboardSeamlessNavBarRuntime.onApplyNavBarEntry(w, o, p); } catch (Throwable ignored) { return p; }
    }
    public static void onApplyNavBarExit(Object p) { if (ok()) try { GboardSeamlessNavBarRuntime.onApplyNavBarExit(p); } catch (Throwable ignored) {} }
}
