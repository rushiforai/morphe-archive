// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketBackdropTheme.java
// Java / Android API 26+ / AMOLED Pure Black & Custom Backdrop Theme controller

package io.github.ryuuseiakira.locket.extension;

import android.os.Handler;
import android.os.Looper;
import android.view.View;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Runtime controller for {@link LocketPatchFeature#AMOLED_BACKDROP_THEME}.
 *
 * <p>Hooked into {@code ChromeRampViewManager.setColor(View, Integer)} and
 * {@code ColorFillViewManager.setColor(View, Integer)} so Locket's dynamic feed/history
 * background switches live to AMOLED Pure Black or curated dark palettes with zero restart
 * while letting {@code BackdropColorModule} compute and cache genuine photo colors for instant
 * restoration when toggled OFF or paused.
 *
 * <p>Adapted from {@code k4z3x0r/kazexor-patches} (GPL-3.0).
 */
@SuppressWarnings("unused")
public final class LocketBackdropTheme {

    public static final String PRESET_AMOLED_BLACK = "amoled_black";
    public static final String PRESET_MIDNIGHT_NAVY = "midnight_navy";
    public static final String PRESET_OBSIDIAN_GRAY = "obsidian_gray";
    public static final String PRESET_ROSE_NOIR = "rose_noir";
    public static final String PRESET_EMERALD_NIGHT = "emerald_night";
    public static final String PRESET_WARM_ESPRESSO = "warm_espresso";
    public static final String PRESET_ROYAL_INDIGO = "royal_indigo";

    private static final Object MOUNTED_LOCK = new Object();
    private static final WeakHashMap<View, MountedBackdrop> MOUNTED_VIEWS = new WeakHashMap<>();
    private static final ConcurrentHashMap<Class<?>, Method> SET_COLOR_METHODS = new ConcurrentHashMap<>();

    private static volatile Handler mainHandler;
    private static boolean refreshingViews;

    private static final class MountedBackdrop {
        final WeakReference<Object> managerRef;
        final Integer stockColor;

        MountedBackdrop(Object manager, Integer stockColor) {
            this.managerRef = new WeakReference<>(manager);
            this.stockColor = stockColor;
        }
    }

    private static final class RepaintItem {
        final View view;
        final Object manager;
        final Integer stockColor;

        RepaintItem(View view, Object manager, Integer stockColor) {
            this.view = view;
            this.manager = manager;
            this.stockColor = stockColor;
        }
    }

    private LocketBackdropTheme() {
    }

    /** Returns {@code true} when AMOLED / Custom Backdrop Theme is applied and active live. */
    public static boolean isThemeActive() {
        return LocketPatchesSettings.isApplied(LocketPatchFeature.AMOLED_BACKDROP_THEME)
                && LocketPatchesSettings.isActive(LocketPatchFeature.AMOLED_BACKDROP_THEME);
    }

    /** Normalizes any preset string to a supported backdrop theme ID. */
    public static String normalizePreset(String raw) {
        if (raw == null) {
            return PRESET_AMOLED_BLACK;
        }
        String s = raw.trim().toLowerCase(Locale.US);
        if (PRESET_MIDNIGHT_NAVY.equals(s)) {
            return PRESET_MIDNIGHT_NAVY;
        }
        if (PRESET_OBSIDIAN_GRAY.equals(s)) {
            return PRESET_OBSIDIAN_GRAY;
        }
        if (PRESET_ROSE_NOIR.equals(s)) {
            return PRESET_ROSE_NOIR;
        }
        if (PRESET_EMERALD_NIGHT.equals(s)) {
            return PRESET_EMERALD_NIGHT;
        }
        if (PRESET_WARM_ESPRESSO.equals(s)) {
            return PRESET_WARM_ESPRESSO;
        }
        if (PRESET_ROYAL_INDIGO.equals(s)) {
            return PRESET_ROYAL_INDIGO;
        }
        return PRESET_AMOLED_BLACK;
    }

    /** Returns the opaque RGB color int ({@code 0xFFRRGGBB}) for {@code presetId}. */
    public static int resolveOpaqueColor(String presetId) {
        String id = normalizePreset(presetId);
        if (PRESET_MIDNIGHT_NAVY.equals(id)) {
            return 0xFF070D19;
        }
        if (PRESET_OBSIDIAN_GRAY.equals(id)) {
            return 0xFF111216;
        }
        if (PRESET_ROSE_NOIR.equals(id)) {
            return 0xFF170910;
        }
        if (PRESET_EMERALD_NIGHT.equals(id)) {
            return 0xFF07140E;
        }
        if (PRESET_WARM_ESPRESSO.equals(id)) {
            return 0xFF160F0A;
        }
        if (PRESET_ROYAL_INDIGO.equals(id)) {
            return 0xFF0E0A1D;
        }
        return 0xFF000000;
    }

    /** Returns lowercase {@code #rrggbb} matching {@code BackdropColorModule.toHex(int)}. */
    public static String formatHexRgb(int argb) {
        return String.format(Locale.US, "#%06x", argb & 0x00FFFFFF);
    }

    /** Returns the currently configured hex color string. */
    public static String getActiveHexColor() {
        String preset = LocketPatchesSettings.getOptionString(LocketPatchOption.BACKDROP_THEME_PRESET);
        return formatHexRgb(resolveOpaqueColor(preset));
    }

    /**
     * Hooked at instruction 0 of {@code ChromeRampViewManager.setColor} and
     * {@code ColorFillViewManager.setColor}. Records live mounted backdrop views along with their
     * original stock color so toggling themes or presets repaints immediately without restart.
     */
    public static Integer onManagerSetColor(Object manager, View view, Integer stockColor) {
        if (view != null && manager != null && isMainThreadSafe()) {
            synchronized (MOUNTED_LOCK) {
                if (!refreshingViews) {
                    MOUNTED_VIEWS.put(view, new MountedBackdrop(manager, stockColor));
                }
            }
        }
        return overrideColorInt(stockColor);
    }

    /**
     * Repaints all mounted {@code ChromeRampView} and {@code ColorFillView} instances on the UI
     * thread using their recorded stock colors passed through {@link #overrideColorInt(Integer)}.
     */
    public static void refreshMountedViews() {
        Runnable task = LocketBackdropTheme::refreshMountedViewsOnUi;
        try {
            Looper main = Looper.getMainLooper();
            if (main == null) {
                return;
            }
            if (Looper.myLooper() == main) {
                task.run();
            } else {
                Handler h = mainHandler;
                if (h == null) {
                    h = new Handler(main);
                    mainHandler = h;
                }
                h.post(task);
            }
        } catch (RuntimeException ignored) {
            // Pure JVM unit test environment without Android Looper.
            task.run();
        }
    }

    private static void refreshMountedViewsOnUi() {
        List<RepaintItem> snapshot;
        synchronized (MOUNTED_LOCK) {
            if (refreshingViews || MOUNTED_VIEWS.isEmpty()) {
                return;
            }
            refreshingViews = true;
            snapshot = new ArrayList<>(MOUNTED_VIEWS.size());
            for (Map.Entry<View, MountedBackdrop> entry : MOUNTED_VIEWS.entrySet()) {
                View v = entry.getKey();
                MountedBackdrop mb = entry.getValue();
                Object mgr = mb != null ? mb.managerRef.get() : null;
                if (v != null && mgr != null) {
                    snapshot.add(new RepaintItem(v, mgr, mb.stockColor));
                }
            }
        }
        try {
            int repainted = 0;
            for (RepaintItem item : snapshot) {
                try {
                    Method setColor = findSetColorMethod(item.manager.getClass(), item.view);
                    if (setColor != null) {
                        setColor.invoke(item.manager, item.view, overrideColorInt(item.stockColor));
                        repainted++;
                    }
                } catch (Throwable t) {
                    LocketPatchesLogger.debug("BackdropTheme",
                            "Skipped mounted view repaint: " + t.getMessage());
                }
            }
            if (repainted > 0 && LocketPatchesLogger.isDetailed()) {
                LocketPatchesLogger.debug("BackdropTheme", "Repainted " + repainted + " mounted backdrop view(s)");
            }
        } finally {
            synchronized (MOUNTED_LOCK) {
                refreshingViews = false;
            }
        }
    }

    private static Method findSetColorMethod(Class<?> managerClass, View view) {
        Method cached = SET_COLOR_METHODS.get(managerClass);
        if (cached != null && cached.getParameterTypes()[0].isInstance(view)) {
            return cached;
        }
        Method fallback = null;
        for (Method m : managerClass.getMethods()) {
            if (!"setColor".equals(m.getName())) {
                continue;
            }
            Class<?>[] params = m.getParameterTypes();
            if (params.length != 2 || params[1] != Integer.class) {
                continue;
            }
            if (params[0].isInstance(view) || View.class.isAssignableFrom(params[0])) {
                if (!m.isBridge() && params[0].isInstance(view)) {
                    SET_COLOR_METHODS.put(managerClass, m);
                    return m;
                }
                if (fallback == null && params[0].isInstance(view)) {
                    fallback = m;
                }
            }
        }
        if (fallback == null) {
            for (Class<?> cur = managerClass; cur != null && cur != Object.class; cur = cur.getSuperclass()) {
                for (Method m : cur.getDeclaredMethods()) {
                    if (!"setColor".equals(m.getName())) {
                        continue;
                    }
                    Class<?>[] params = m.getParameterTypes();
                    if (params.length == 2 && params[1] == Integer.class && params[0].isInstance(view)) {
                        m.setAccessible(true);
                        fallback = m;
                        break;
                    }
                }
                if (fallback != null) {
                    break;
                }
            }
        }
        if (fallback != null) {
            SET_COLOR_METHODS.put(managerClass, fallback);
        }
        return fallback;
    }

    private static boolean isMainThreadSafe() {
        try {
            Looper main = Looper.getMainLooper();
            return main != null && Looper.myLooper() == main;
        } catch (RuntimeException ignored) {
            return true;
        }
    }

    /**
     * Preserves the incoming alpha channel while replacing the RGB channels with the selected dark theme.
     */
    public static Integer overrideColorInt(Integer stockColor) {
        if (stockColor == null || !isThemeActive()) {
            return stockColor;
        }
        int original = stockColor.intValue();
        int alpha = original & 0xFF000000;
        String preset = LocketPatchesSettings.getOptionString(LocketPatchOption.BACKDROP_THEME_PRESET);
        int themeRgb = resolveOpaqueColor(preset) & 0x00FFFFFF;
        return Integer.valueOf(alpha | themeRgb);
    }
}
