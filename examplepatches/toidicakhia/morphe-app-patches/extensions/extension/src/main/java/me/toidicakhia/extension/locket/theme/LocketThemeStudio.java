/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */
package me.toidicakhia.extension.locket.theme;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.view.Window;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.WeakHashMap;

import me.toidicakhia.extension.locket.settings.LocketPreferences;
import me.toidicakhia.extension.locket.ui.LocketOledTheme;

/**
 * Runtime entry points for the Custom Theme Studio bytecode patch. Public methods are safe no-ops
 * on unsupported objects; no traversal or reparenting of stock native Views is attempted.
 */
public final class LocketThemeStudio {
    private static final Object LOCK = new Object();
    private static final Map<Activity, WindowColors> ORIGINAL_WINDOWS = new WeakHashMap<>();
    private static final class WindowColors {
        final android.graphics.drawable.Drawable background;
        final int statusBarColor;
        final int navigationBarColor;
        WindowColors(android.graphics.drawable.Drawable background, int statusBarColor,
                int navigationBarColor) {
            this.background = background;
            this.statusBarColor = statusBarColor;
            this.navigationBarColor = navigationBarColor;
        }
    }
    private static WeakReference<Activity> mainActivity = new WeakReference<>(null);
    private static WeakReference<Dialog> editor = new WeakReference<>(null);
    private static LocketThemeStore overrideStore;
    private static boolean patchApplied;

    private LocketThemeStudio() {}

    /** Small host-UI entry API. Parent settings needs only this one method. */
    public static void openSettings(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (Looper.myLooper() != Looper.getMainLooper()) {
            new Handler(Looper.getMainLooper()).post(new Runnable() {
                @Override public void run() { openSettings(activity); }
            });
            return;
        }
        try {
            synchronized (LOCK) {
                Dialog old = editor.get();
                if (old != null) old.dismiss();
            }
            LocketThemeStudioDialog dialog = new LocketThemeStudioDialog(activity,
                    store(activity));
            synchronized (LOCK) { editor = new WeakReference<>(dialog); }
            dialog.show();
        } catch (RuntimeException error) {
            Toast.makeText(activity, "Theme Studio is unavailable: " + error.getMessage(),
                    Toast.LENGTH_LONG).show();
        }
    }

    /**
     * Injected at the already-fingerprinted MainActivity.onCreate by locketCustomThemeStudioPatch.
     * Also useful to a host that explicitly owns an Activity; it does not imply generic app support.
     */
    public static void applyTo(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        patchApplied = true;
        me.toidicakhia.extension.locket.LocketSettings.markApplied("customThemeStudio");
        synchronized (LOCK) { mainActivity = new WeakReference<>(activity); }
        applyToWindow(activity, paletteFor(activity, state(activity).enabled));
    }

    /** Injected on resume as well, so an independently enabled OLED pass cannot win by ordering. */
    public static void refreshMainActivity() {
        Activity activity;
        synchronized (LOCK) { activity = mainActivity.get(); }
        if (activity != null && isActive(activity)) refresh(activity);
    }

    /** Refreshes a registered main Activity after a native editor change. */
    static void refresh(Activity activity) {
        LocketThemeStore store = store(activity);
        LocketThemeStore.State state = store.getState();
        applyToWindow(activity, paletteFor(activity, state.enabled));
    }

    private static void applyToWindow(Activity activity, LocketThemePalette palette) {
        Window window = activity.getWindow();
        if (window == null) return;
        WindowColors original;
        synchronized (LOCK) {
            original = ORIGINAL_WINDOWS.get(activity);
            if (original == null) {
                // The stock decor View is optional on unusual host windows; never chain it.
                android.view.View decor = window.getDecorView();
                original = new WindowColors(decor == null ? null : decor.getBackground(),
                        window.getStatusBarColor(), window.getNavigationBarColor());
                ORIGINAL_WINDOWS.put(activity, original);
            }
        }
        if (isActive(activity)) {
            window.setBackgroundDrawable(new ThemeBackgroundDrawable(palette));
            window.setStatusBarColor(palette.fadeBackground());
            window.setNavigationBarColor(palette.getBackgroundColor());
        } else {
            // Restore the captured original, not a fabricated black background or clobbered bars.
            window.setBackgroundDrawable(original.background);
            window.setStatusBarColor(original.statusBarColor);
            window.setNavigationBarColor(original.navigationBarColor);
            // An independently enabled OLED mode then re-establishes its own native colors.
            LocketOledTheme.apply(activity);
        }
    }

    static Drawable editorBackground(LocketThemePalette palette) {
        // The editor is a preview/configuration surface and remains colored with the draft off.
        return new ThemeBackgroundDrawable(palette);
    }

    static GradientDrawable cardBackground(LocketThemePalette palette, float radiusDp,
            Context context) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(palette.accentSurface());
        drawable.setCornerRadius(radiusDp * display(context));
        drawable.setStroke(Math.max(1, Math.round(display(context))), palette.accentBorder());
        return drawable;
    }

    static GradientDrawable buttonBackground(LocketThemePalette palette, float radiusDp,
            Context context) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(palette.getButtonColor());
        drawable.setCornerRadius(radiusDp * display(context));
        return drawable;
    }

    private static float display(Context context) {
        return context.getResources().getDisplayMetrics().density;
    }

    static LocketThemePalette paletteFor(Context context, boolean enabled) {
        return enabled ? store(context).getState().palette : LocketThemePalette.stock();
    }

    static boolean isActive(Context context) {
        return patchApplied && state(context).enabled
                && !me.toidicakhia.extension.locket.LocketSettings.isPaused();
    }

    private static LocketThemeStore.State state(Context context) { return store(context).getState(); }

    private static LocketThemeStore store(Context context) {
        synchronized (LOCK) {
            if (overrideStore != null) return overrideStore;
        }
        return new LocketThemeStore(context);
    }

    /**
     * Exact supported Compose color tokens, gated at both preference and installed-patch level.
     * White is intentionally not replaced globally: it is also used for stock light backgrounds.
     * This is a Compose ARGB mapper, not the legacy HSV/native LocketTheme implementation.
     */
    public static long resolveComposeColor(long original) {
        Context context = LocketPreferences.getAppContext();
        if (context == null) return original;
        return resolveComposeColor(context, original);
    }

    static long resolveComposeColor(Context context, long original) {
        if (!isActive(context)) return original;
        return mapComposeColor(original, store(context).getState().palette);
    }

    /** Token selected only after the existing, explicitly recognized OLED Compose wrapper. */
    public static long resolveComposeAfterOled(long original) {
        Context context = LocketPreferences.getAppContext();
        if (context == null) return original;
        return resolveComposeAfterOled(context, original);
    }

    static long resolveComposeAfterOled(Context context, long original) {
        if (isActive(context)) return mapComposeColor(original, store(context).getState().palette);
        return LocketOledTheme.darken(original);
    }

    static long mapComposeColor(long original, LocketThemePalette palette) {
        if ((original >>> 32) != 0L) return original;
        int token = (int) original;
        final int replacement;
        // Old OLED calls can sit between a raw color and the factory. Custom wins for those
        // original tokens when on; when off, map the actual OLED result and preserve it.
        if (token == LocketThemePalette.STOCK_BACKGROUND
                || token == LocketThemePalette.STOCK_BACKGROUND_ALT) {
            replacement = palette.getBackgroundColor();
        } else if (token == LocketThemePalette.STOCK_SURFACE
                || token == LocketThemePalette.STOCK_SURFACE_ALT) {
            replacement = palette.getSurfaceColor();
        } else if (token == LocketThemePalette.STOCK_ACCENT) {
            replacement = palette.getAccentColor();
        } else if (token == LocketThemePalette.STOCK_BUTTON) {
            replacement = palette.getButtonColor();
        } else if (token == LocketThemePalette.STOCK_SECONDARY_TEXT) {
            replacement = palette.getTextColor();
        } else {
            return original;
        }
        return replacement & 0xffffffffL;
    }

    static void resetForTest(LocketThemeStore store) {
        synchronized (LOCK) {
            overrideStore = store;
            ORIGINAL_WINDOWS.clear();
            mainActivity.clear();
            editor.clear();
            patchApplied = true;
        }
    }

    /** Patch-owned two-stop vertical/angled background. Other View types are never guessed. */
    static final class ThemeBackgroundDrawable extends Drawable {
        private final LocketThemePalette palette;
        private Shader shader;
        private int width;
        private int height;
        private final android.graphics.Paint paint = new android.graphics.Paint(
                android.graphics.Paint.ANTI_ALIAS_FLAG);

        ThemeBackgroundDrawable(LocketThemePalette palette) {
            this.palette = palette;
            paint.setStyle(android.graphics.Paint.Style.FILL);
        }

        @Override public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            if (bounds.isEmpty()) return;
            if (shader == null || width != bounds.width() || height != bounds.height()) {
                width = bounds.width();
                height = bounds.height();
                int start = palette.fadeBackground();
                int end = palette.isBackgroundGradientEnabled()
                        ? palette.fadeBackground(palette.getGradientEndColor()) : start;
                if (start == end || width <= 0 || height <= 0) {
                    shader = null;
                    paint.setShader(null);
                    paint.setColor(start);
                } else {
                    double angle = Math.toRadians(palette.getGradientAngle());
                    float dx = (float) Math.cos(angle) * width / 2f;
                    float dy = (float) Math.sin(angle) * height / 2f;
                    float cx = width / 2f;
                    float cy = height / 2f;
                    shader = new LinearGradient(cx - dx, cy - dy, cx + dx, cy + dy,
                            start, end, Shader.TileMode.CLAMP);
                    paint.setShader(shader);
                }
            }
            canvas.drawRect(bounds, paint);
        }

        @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); invalidateSelf(); }
        @Override public void setColorFilter(ColorFilter filter) {
            paint.setColorFilter(filter); invalidateSelf();
        }
        @Override public int getOpacity() {
            return paint.getAlpha() == 0xff ? PixelFormat.OPAQUE : PixelFormat.TRANSLUCENT;
        }
    }
}
