/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 * Ported & upgraded for Melo using southstar21's Liquid Glass engine.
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
import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.instagram.patches.navigation.liquidglass.DialogGlassStyler;
import app.morphe.extension.instagram.patches.navigation.liquidglass.LiquidGlassNavBar;
import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;

/**
 * Melo entrypoint for the Liquid Glass navigation bar and effects.
 * Registers lifecycle callbacks during patch init so the pill installs before
 * Instagram draws its first frame, without needing MainActivity bytecode hooks.
 */
@SuppressWarnings("unused")
public final class GlassNavigationBar {
    private static final String MAIN_ACTIVITY = "com.instagram.mainactivity.InstagramMainActivity";

    private static final Map<Activity, ViewTreeObserver.OnPreDrawListener> imeWatchers = new WeakHashMap<>();
    private static volatile WeakReference<Activity> activeActivity = new WeakReference<>(null);
    private static volatile boolean registered;

    private GlassNavigationBar() {
    }

    /** Called once from settings initialization when the patch is included. */
    public static void register() {
        if (registered) return;
        try {
            Context ctx = Utils.getContext();
            if (ctx == null) return;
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
                    if (MAIN_ACTIVITY.equals(name)) {
                        if (!LiquidGlassNavBar.barActive()) return;
                        LiquidGlassNavBar.installBeforeFirstDraw(activity);
                        attachImeWatcher(activity);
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
                    if (MAIN_ACTIVITY.equals(name)) {
                        LiquidGlassNavBar.onMainActivityReady(activity);
                        if (LiquidGlassNavBar.barActive()) {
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
                @Override public void onActivitySaveInstanceState(@NonNull Activity activity, @NonNull Bundle state) {}
            });
        } catch (Throwable t) {
            Logger.printException(() -> "Glass navigation bar: register failed", t);
        }
    }

    /**
     * Called by the video player bytecode hook ({@code IgGrootPlayer} SurfaceView check).
     */
    public static boolean useSurfaceView(boolean original) {
        return LiquidGlassNavBar.useSurfaceView(original);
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
