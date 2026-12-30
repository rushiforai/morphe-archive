/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 * Runs unmodified southstar21-patches Liquid Glass for the core bar/headers/Reels/chats/sheets,
 * layered with Melo's extra Glass menus, screens, and dialogs.
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */
package app.morphe.extension.instagram.patches.navigation;

import android.app.Activity;
import android.app.Application;
import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.crimera.sharedPreference.SharedPref;
import app.morphe.extension.instagram.patches.navigation.liquidglass.DialogGlassStyler;
import app.morphe.extension.instagram.patches.navigation.liquidglass.LiquidGlassNavBar;
import app.morphe.extension.instagram.settings.Settings;
import app.morphe.extension.instagram.settings.SettingsStatus;
import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;
import app.southstar21.extension.instagram.liquidglass.LiquidGlassNavBarPatch;

/**
 * Melo entrypoint hosting unmodified southstar21 Liquid Glass alongside Melo's extra
 * Glass menus, screens, and dialogs.
 */
@SuppressWarnings("unused")
public final class GlassNavigationBar {
    private static final String MAIN_ACTIVITY = "com.instagram.mainactivity.InstagramMainActivity";
    private static final String SS21_GARAGE_CLASS = "app.southstar21.extension.instagram.liquidglass.GlassGarage";
    private static final String SS21_STUDIO_CLASS = "app.southstar21.extension.instagram.liquidglass.GlassStudio";

    private static final Map<Activity, ViewTreeObserver.OnPreDrawListener> imeWatchers = new WeakHashMap<>();
    private static volatile WeakReference<Activity> activeActivity = new WeakReference<>(null);
    private static volatile boolean registered;
    private static volatile boolean ss21Initialized;

    private GlassNavigationBar() {
    }

    /** Called once from settings initialization when the patch is included. */
    public static void register() {
        if (registered) return;
        try {
            Context ctx = Utils.getContext();
            if (ctx == null) return;
            ensureSs21Initialized(ctx);
            Context appCtx = ctx.getApplicationContext();
            if (!(appCtx instanceof Application)) return;
            registered = true;
            ((Application) appCtx).registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override
                public void onActivityStarted(@NonNull Activity activity) {
                    String name = activity.getClass().getName();
                    if (name.startsWith("com.instagram.")) {
                        activeActivity = new WeakReference<>(activity);
                    }
                    ensureSs21Initialized(activity);
                    syncSs21Switches();
                    if (MAIN_ACTIVITY.equals(name)) {
                        if (LiquidGlassNavBarPatch.barActive()) {
                            LiquidGlassNavBarPatch.installBeforeFirstDraw(activity);
                            attachImeWatcher(activity);
                        }
                    } else if (name.startsWith("com.instagram.")) {
                        LiquidGlassNavBar.onSecondaryActivityReady(activity);
                    }
                }

                @Override
                public void onActivityResumed(@NonNull Activity activity) {
                    String name = activity.getClass().getName();
                    if (name.startsWith("com.instagram.")) {
                        activeActivity = new WeakReference<>(activity);
                    }
                    ensureSs21Initialized(activity);
                    syncSs21Switches();
                    if (MAIN_ACTIVITY.equals(name)) {
                        // Unmodified southstar21 owns bar, lens, headers, Reels, chats & share/comments sheets.
                        LiquidGlassNavBarPatch.onMainActivityReady(activity);
                        // Melo extras only (DM thread, Story bar, secondary headers, feed overlay pills).
                        LiquidGlassNavBar.onMainActivityReady(activity);
                        if (LiquidGlassNavBarPatch.barActive()) {
                            attachImeWatcher(activity);
                        }
                    } else if (name.startsWith("com.instagram.")) {
                        LiquidGlassNavBar.onSecondaryActivityReady(activity);
                    }
                }

                @Override
                public void onActivityDestroyed(@NonNull Activity activity) {
                    detachImeWatcher(activity);
                }

                @Override public void onActivityCreated(@NonNull Activity activity, @Nullable Bundle state) {}
                @Override public void onActivityPaused(@NonNull Activity activity) {}
                @Override public void onActivityStopped(@NonNull Activity activity) {}
                @Override public void onActivitySaveInstanceState(@NonNull Activity activity, @Nullable Bundle state) {}
            });
        } catch (Throwable t) {
            Logger.printException(() -> "Glass navigation bar: register failed", t);
        }
    }

    public static void ensureSs21Initialized(@Nullable Context context) {
        if (context == null || ss21Initialized) return;
        try {
            app.southstar21.extension.instagram.settings.Settings.init(context);
            ss21Initialized = true;
        } catch (Throwable t) {
            Logger.printException(() -> "Glass navigation bar: southstar21 settings init failed", t);
        }
    }

    /** Mirrors Melo's master Liquid Glass switch into southstar21's PatchSettings. */
    public static void syncSs21Switches() {
        if (!ss21Initialized) return;
        try {
            boolean enabled = SettingsStatus.glassNavigationBar
                    && SharedPref.getBooleanPref(Settings.GLASS_NAVIGATION_BAR);
            boolean effects = enabled && SharedPref.getBooleanPref(Settings.GLASS_EFFECTS);
            LiquidGlassNavBarPatch.SETTINGS.enabled.set(enabled);
            LiquidGlassNavBarPatch.EFFECTS.enabled.set(effects);

            // Melo owns Share menu, Comments (ambient light, deep blur, 3-line/generic & modal
            // sheets), and DM chat threads exclusively; keep southstar21's overlapping toggles off
            // so removing them from GlassStudio cannot leave hidden duplicates active.
            setSs21BoolField("GLASS_SHARE_MENU", false);
            setSs21BoolField("GLASS_COMMENTS", false);
            setSs21BoolField("GLASS_CHATS", false);
        } catch (Throwable t) {
            Logger.printException(() -> "Glass navigation bar: southstar21 sync failed", t);
        }
    }

    private static void setSs21BoolField(String fieldName, boolean value) {
        try {
            java.lang.reflect.Field f = LiquidGlassNavBarPatch.class.getDeclaredField(fieldName);
            f.setAccessible(true);
            Object setting = f.get(null);
            if (setting instanceof app.southstar21.extension.instagram.settings.BooleanSetting) {
                app.southstar21.extension.instagram.settings.BooleanSetting bs =
                        (app.southstar21.extension.instagram.settings.BooleanSetting) setting;
                if (bs.get() != value) bs.set(value);
            }
        } catch (Throwable ignored) {
        }
    }

    /** Opens southstar21's unmodified Glass Garage overlay over {@code activity}. */
    public static void openGlassGarage(@Nullable Activity activity, @Nullable View from) {
        if (activity == null) return;
        ensureSs21Initialized(activity);
        syncSs21Switches();
        try {
            Class<?> cls = Class.forName(SS21_GARAGE_CLASS);
            Method open = cls.getDeclaredMethod("open", Activity.class, View.class, Runnable.class);
            open.setAccessible(true);
            open.invoke(null, activity, from, null);
        } catch (Throwable t) {
            Logger.printException(() -> "Failed to open southstar21 Glass Garage", t);
        }
    }

    /** Opens southstar21's unmodified Glass Studio overlay over {@code activity}. */
    public static void openGlassStudio(@Nullable Activity activity, @Nullable View from) {
        if (activity == null) return;
        ensureSs21Initialized(activity);
        syncSs21Switches();
        try {
            Class<?> cls = Class.forName(SS21_STUDIO_CLASS);
            Class<?> settingCls = Class.forName("app.southstar21.extension.instagram.settings.Setting");
            Method open = cls.getDeclaredMethod("open", Activity.class, settingCls, Runnable.class, View.class);
            open.setAccessible(true);
            open.invoke(null, activity, null, null, from);
        } catch (Throwable t) {
            Logger.printException(() -> "Failed to open southstar21 Glass Studio", t);
        }
    }

    public static boolean useSurfaceView(boolean original) {
        return LiquidGlassNavBarPatch.useSurfaceView(original);
    }

    public static boolean isEffectsActive() {
        return LiquidGlassNavBar.effectsActive();
    }

    public static void applyDialogGlass(@Nullable Dialog dialog) {
        DialogGlassStyler.apply(dialog);
    }

    public static void onCdsBottomSheetStart(@Nullable Object fragment) {
        LiquidGlassNavBar.onCdsBottomSheetStart(fragment, activeActivity.get());
    }

    public static void styleSettingsBackButton(@Nullable View backButton) {
        DialogGlassStyler.styleSettingsBackButton(backButton);
    }

    public static void styleSettingsSearchBar(@Nullable View searchBar) {
        DialogGlassStyler.styleSettingsSearchBar(searchBar);
    }

    public static void attachSettingsHeaderBlur(
            @Nullable FrameLayout page,
            @Nullable View body,
            @Nullable View toolbar) {
        DialogGlassStyler.attachSettingsHeaderBlur(page, body, toolbar);
    }

    public static void attachSettingsPillBlur(
            @Nullable FrameLayout page,
            @Nullable View body,
            @Nullable View pillView) {
        DialogGlassStyler.attachSettingsPillBlur(page, body, pillView);
    }

    private static void attachImeWatcher(@NonNull Activity activity) {
        if (imeWatchers.containsKey(activity) || activity.getWindow() == null) return;
        View decor = activity.getWindow().getDecorView();
        BottomSheetImeAdjuster adjuster = new BottomSheetImeAdjuster(decor);
        ViewTreeObserver.OnPreDrawListener listener = () -> {
            adjuster.update();
            return true;
        };
        decor.getViewTreeObserver().addOnPreDrawListener(listener);
        imeWatchers.put(activity, listener);
    }

    private static void detachImeWatcher(@NonNull Activity activity) {
        ViewTreeObserver.OnPreDrawListener listener = imeWatchers.remove(activity);
        if (listener == null || activity.getWindow() == null) return;
        View decor = activity.getWindow().getDecorView();
        ViewTreeObserver observer = decor.getViewTreeObserver();
        if (observer.isAlive()) observer.removeOnPreDrawListener(listener);
    }
}
