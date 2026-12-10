/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.genius;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Build;

import app.fakh.extension.shared.Features;
import app.fakh.extension.shared.RestartBar;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

/** Gives the Compose palette of Genius (its black, white, grays and yellow) the colors of the wallpaper. */
public final class MaterialYou {
    /** The id the Material You switch is saved under. */
    public static final String ID = "fakh_material_you";

    /** The Compose state behind the switch row, so flipping it redraws the row. */
    private static Object checked;

    private MaterialYou() {
    }

    /**
     * Returns [base] with the mobile country code 999 while the switch is on. The wallpaper resources of the patch sit
     * in folders for that code, so they apply to the activity only then. Called first thing from every activity's
     * attachBaseContext.
     */
    public static Context wrap(Context base) {
        try {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || !Features.on(ID)) {
                return base;
            }
            Configuration configuration = new Configuration();
            configuration.mcc = 999;
            return base.createConfigurationContext(configuration);
        } catch (Throwable ignored) {
            return base;
        }
    }

    /**
     * Draws the Material You switch row of the Display section, after its System Theme row. Called from the Compose
     * item of that section with its composer, and does nothing on any failure, so the section keeps the app's own rows.
     */
    public static void row(Object composer) {
        try {
            if (!Features.has(ID)) {
                return;
            }
            ClassLoader loader = composer.getClass().getClassLoader();
            if (checked == null) {
                Class<?> state = Class.forName("androidx.compose.runtime.SnapshotStateKt", true, loader);
                for (Method method : state.getMethods()) {
                    if (method.getName().equals("mutableStateOf$default")) {
                        checked = method.invoke(null, Features.saved(ID), null, 2, null);
                    }
                }
            }
            Class<?> stateType = Class.forName("androidx.compose.runtime.State", true, loader);
            Class<?> function = Class.forName("kotlin.jvm.functions.Function1", true, loader);
            Object unit = Class.forName("kotlin.Unit", true, loader).getField("INSTANCE").get(null);
            Object modifier = Class.forName("androidx.compose.ui.Modifier", true, loader).getField("Companion").get(null);
            boolean on = (Boolean) stateType.getMethod("getValue").invoke(checked);
            Object onChange = Proxy.newProxyInstance(loader, new Class<?>[] {function}, (InvocationHandler) (proxy, method, args) -> {
                if (method.getName().equals("invoke")) {
                    boolean value = (Boolean) args[0];
                    Features.set(ID, value);
                    checked.getClass().getMethod("setValue", Object.class).invoke(checked, value);
                    Activity activity = resumedActivity();
                    if (activity != null) {
                        RestartBar.show(activity, 0, (Integer) 0xFFFFFF64);
                    }
                    return unit;
                }
                return null;
            });
            Class<?> item = Class.forName("com.genius.android.view.composables.common.MenuSwitchItemKt", true, loader);
            for (Method method : item.getMethods()) {
                if (method.getName().equals("MenuSwitchItem") && method.getParameterTypes().length == 10) {
                    method.invoke(null, "Material You", modifier, null, on, false, null, onChange, composer, 0, 52);
                }
            }
            Class<?> divider = Class.forName("com.genius.android.view.composables.common.MenuHorizontalDividerKt", true, loader);
            for (Method method : divider.getMethods()) {
                if (method.getName().equals("MenuHorizontalDivider")) {
                    method.invoke(null, composer, 0);
                }
            }
        } catch (Throwable ignored) {
            // The section keeps the app's own rows.
        }
    }

    /** The activity that is on the screen, or null when there is none. */
    private static Activity resumedActivity() throws ReflectiveOperationException {
        Class<?> thread = Class.forName("android.app.ActivityThread");
        Object current = thread.getMethod("currentActivityThread").invoke(null);
        java.lang.reflect.Field field = thread.getDeclaredField("mActivities");
        field.setAccessible(true);
        for (Object record : ((java.util.Map<?, ?>) field.get(current)).values()) {
            java.lang.reflect.Field paused = record.getClass().getDeclaredField("paused");
            paused.setAccessible(true);
            if (!paused.getBoolean(record)) {
                java.lang.reflect.Field activity = record.getClass().getDeclaredField("activity");
                activity.setAccessible(true);
                return (Activity) activity.get(record);
            }
        }
        return null;
    }

    /**
     * Returns the packed Compose color for the palette entry [field], or the packed original [fallback] when the
     * entry has no role. Called from the static initializer of the palette, which sets each field to the result.
     */
    public static long color(String field, long fallback) {
        try {
            if (!Features.on(ID)) {
                return fallback;
            }
            Application application = (Application) Class.forName("android.app.ActivityThread")
                .getMethod("currentApplication").invoke(null);
            boolean night = (application.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
            String[] role = night ? dark(field) : light(field);
            if (role == null) {
                return fallback;
            }
            int argb = resolve(application, role);
            return argb == 0 ? fallback : ((long) argb & 0xFFFFFFFFL) << 32;
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    /** The color of a checked switch track, the green of `SuccessGreen` without a wallpaper. */
    public static long switchTrack() {
        return color("SwitchTrack", 0xFF0ECB27L << 32);
    }

    /** The color of the first of [names] that exists on this Android version. */
    private static int resolve(Context context, String[] names) {
        Resources system = Resources.getSystem();
        for (String name : names) {
            int id = system.getIdentifier(name, "color", "android");
            if (id != 0) {
                return context.getColor(id);
            }
        }
        return 0;
    }

    private static String[] role(String role, String tonal) {
        return new String[] {"system_" + role, "system_" + tonal};
    }

    private static String[] light(String field) {
        switch (field) {
            case "White":
            case "Contributor":
                return role("surface_light", "neutral2_50");
            case "Black":
                return role("on_surface_light", "neutral1_900");
            case "Grey1":
            case "overlayedBackground":
                return role("surface_container_low_light", "neutral2_100");
            case "Grey2":
                return role("surface_container_high_light", "neutral2_100");
            case "Grey3":
                return role("surface_container_highest_light", "neutral2_200");
            case "Grey4":
                return role("outline_light", "neutral2_500");
            case "Grey5":
            case "Grey6":
                return role("on_surface_variant_light", "neutral2_700");
            case "GeniusYellow":
            case "Editor":
                return role("accent1_200", "accent1_200");
            case "SwitchTrack":
                return role("accent1_600", "accent1_600");
            case "GeniusYellowDark":
                return role("accent1_300", "accent1_300");
            default:
                return null;
        }
    }

    private static String[] dark(String field) {
        switch (field) {
            case "White":
            case "Contributor":
            case "Grey1":
                return role("on_surface_dark", "neutral1_100");
            case "Black":
                return role("surface_dark", "neutral1_1000");
            case "Grey2":
                return role("on_surface_variant_dark", "neutral2_200");
            case "Grey3":
                return role("outline_dark", "neutral2_400");
            case "Grey4":
                return role("on_surface_variant_dark", "neutral2_200");
            case "Grey5":
                return role("outline_dark", "neutral2_400");
            case "Grey6":
                return role("surface_container_high_dark", "neutral2_800");
            case "Grey7":
                return role("surface_dark", "neutral1_1000");
            case "overlayedBackgroundDark":
                return role("surface_container_dark", "neutral1_900");
            case "GeniusYellow":
            case "Editor":
            case "SwitchTrack":
                return role("accent1_200", "accent1_200");
            case "GeniusYellowDark":
                return role("accent1_300", "accent1_300");
            default:
                return null;
        }
    }
}
