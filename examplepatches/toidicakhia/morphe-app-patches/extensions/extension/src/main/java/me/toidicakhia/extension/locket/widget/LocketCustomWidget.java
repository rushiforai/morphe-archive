/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * Copyright (C) 2026 RyuuseiAkira (https://github.com/RyuuseiAkira/locket-patches)
 * Copyright (C) 2026 toidicakhia
 * Modified by https://github.com/toidicakhia/morphe-app-patches
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
// Customizes Locket 2.5.2 home-screen widget presentation & images.

package me.toidicakhia.extension.locket.widget;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProviderInfo;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.Build;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.settings.LocketPreferences;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectConstructor;
import me.toidicakhia.extension.shared.reflect.ReflectField;

/**
 * Transforms Locket widget models ({@code Lptg;} / {@code Lctg;} and nested view model)
 * at widget renderer entry ({@code Lkug;->j}) to hide captions, sender avatar, badges/streak,
 * or decorative frames, and optionally apply a frosted privacy blur to the widget photo.
 *
 * <p>Adapted from {@code RyuuseiAkira/locket-patches} / {@code k4z3x0r/kazexor-patches} (GPL-3.0).
 */
@SuppressWarnings("unused")
public final class LocketCustomWidget {

    private static final String TAG = "LocketCustomWidget";
    private static final int MAX_OUTPUT_DIM_PX = 360;
    private static final int SCRIM_RGB = 0x00101014;

    private static final Object REFLECTION_LOCK = new Object();
    private static final AtomicBoolean PRESENTATION_REFLECTION_WARNED = new AtomicBoolean(false);
    private static final AtomicBoolean IMAGES_REFLECTION_WARNED = new AtomicBoolean(false);
    private static final AtomicBoolean DIMMING_WARNED = new AtomicBoolean(false);
    private static volatile PresentationHandles cachedPresentationHandles;
    private static volatile ImagesHandles cachedImagesHandles;

    private LocketCustomWidget() {}

    public static void layoutAvatar(Canvas canvas, RectF bounds) {
        if (LocketSettings.isPaused()) return;
        if (LocketSettings.WIDGET_HIDE_SENDER_AVATAR.get() || LocketSettings.WIDGET_PRIVACY_BLUR.get()) {
            // Clearing the bitmap alone makes Locket draw an initials placeholder.
            canvas.clipRect(0, 0, 0, 0);
            // The bitmap outline is drawn after restoring the clip. Keep valid bounds off-canvas.
            bounds.offset(-bounds.right - bounds.width(), 0f);
            return;
        }
        float increase = avatarIncrease(bounds.width());
        bounds.right += increase;
        bounds.top -= increase;
    }

    public static void layoutCaption(Canvas canvas, RectF bounds) {
        canvas.save();
        if (LocketSettings.isPaused()) return;
        if (LocketSettings.WIDGET_HIDE_SENDER_AVATAR.get() || LocketSettings.WIDGET_PRIVACY_BLUR.get()) {
            bounds.left = 16f;
        } else {
            bounds.left += avatarIncrease(24f);
        }
        // Reserve room for native caption padding and two lines before applying the extra scale.
        float scale = overlayScale(24f, 40f, bounds.width(), bounds.height());
        if (scale == 1f) return;
        canvas.scale(scale, scale, bounds.left, bounds.bottom);
        // Give the native caption renderer the remaining width in its scaled coordinates.
        bounds.right = bounds.left + bounds.width() / scale;
        bounds.top = bounds.bottom - bounds.height() / scale;
    }

    private static float avatarIncrease(float diameter) {
        return diameter * (1.2f - 1f);
    }

    static float overlayScale(float stockWidth, float stockHeight, float availableWidth, float availableHeight) {
        if (stockWidth <= 0 || stockHeight <= 0) return 1f;
        return Math.max(1f, Math.min(1.2f, Math.min(availableWidth / stockWidth, availableHeight / stockHeight)));
    }

    /**
     * Clones and masks {@code Lptg;} ({@code WidgetPresentation}) and its nested
     * view model according to the active custom widget settings.
     * Fails open by returning {@code presentation} unchanged on any error or when inactive.
     */
    public static Object transformPresentation(Context context, Object presentation) {
        if (presentation == null) {
            return null;
        }
        if (context != null) {
            LocketPreferences.init(context);
        }
        if (LocketSettings.isPaused() || !LocketSettings.CUSTOM_WIDGET.isApplied()) {
            return presentation;
        }

        boolean blur = LocketSettings.WIDGET_PRIVACY_BLUR.get();
        boolean hideCaptions = blur || LocketSettings.WIDGET_HIDE_CAPTIONS.get();
        boolean hideAvatar = blur || LocketSettings.WIDGET_HIDE_SENDER_AVATAR.get();
        boolean hideBadges = LocketSettings.WIDGET_HIDE_BADGES.get();
        boolean hideFrame = LocketSettings.WIDGET_HIDE_FRAME.get();
        if (!blur && !hideCaptions && !hideAvatar && !hideBadges && !hideFrame) {
            return presentation;
        }

        try {
            PresentationHandles handles = resolvePresentationHandles(presentation.getClass());
            Object origView = handles.wigA.get(presentation);
            boolean signedIn = handles.wigB.getBoolean(presentation);
            Object origFrame = handles.wigC.get(presentation);
            boolean origShowStreak = handles.wigD.getBoolean(presentation);
            int minimumStreak = handles.wigE.getInt(presentation);
            Object origCampaign = handles.wigF.get(presentation);
            String rewindTitle = (String) handles.wigG.get(presentation);
            int rewindVariant = handles.wigH.getInt(presentation);

            Object newView = origView;
            if (origView != null && (hideCaptions || hideAvatar || hideBadges)) {
                String a = (String) handles.mlgA.get(origView);
                String b = (String) handles.mlgB.get(origView);
                String origC = (String) handles.mlgC.get(origView);
                String c = hideAvatar ? "" : (origC != null ? origC : "");
                String d = (String) handles.mlgD.get(origView);
                String origE = (String) handles.mlgE.get(origView);
                String e = hideCaptions ? "" : (origE != null ? origE : "");
                Object f = hideCaptions ? null : handles.mlgF.get(origView);
                boolean g = handles.mlgG.getBoolean(origView);
                int h = hideBadges ? 0 : handles.mlgH.getInt(origView);
                int i = hideBadges ? 0 : handles.mlgI.getInt(origView);
                int j = hideBadges ? 0 : handles.mlgJ.getInt(origView);
                Long k = (Long) handles.mlgK.get(origView);
                newView = handles.mlgCtor.newInstance(a, b, c, d, e, f, g, h, i, j, k);
            }

            Object newFrame = (hideFrame && handles.cigNone != null) ? handles.cigNone : origFrame;
            boolean newShowStreak = !hideBadges && origShowStreak;
            Object newCampaign = hideFrame ? null : origCampaign;

            return handles.wigCtor.newInstance(newView, signedIn, newFrame, newShowStreak, minimumStreak, newCampaign,
                    rewindTitle, rewindVariant);
        } catch (Throwable error) {
            logWarnOnce(PRESENTATION_REFLECTION_WARNED, "Failed to transform widget presentation", error);
            return presentation;
        }
    }

    /**
     * Clones and transforms {@code Lctg;} ({@code WidgetImages}): blurs or dims the main
     * photo and clears avatar, caption graphics, or campaign bitmaps per user settings.
     * Never recycles incoming bitmaps.
     */
    public static Object transformImages(Context context, Object images) {
        if (images == null) {
            return null;
        }
        if (context != null) {
            LocketPreferences.init(context);
        }
        if (LocketSettings.isPaused() || !LocketSettings.CUSTOM_WIDGET.isApplied()) {
            return images;
        }

        boolean blur = LocketSettings.WIDGET_PRIVACY_BLUR.get();
        boolean hideCaptions = blur || LocketSettings.WIDGET_HIDE_CAPTIONS.get();
        boolean hideAvatar = blur || LocketSettings.WIDGET_HIDE_SENDER_AVATAR.get();
        boolean hideFrame = LocketSettings.WIDGET_HIDE_FRAME.get();
        int[] nightLevels = nightLevelsAtHour(Calendar.getInstance().get(Calendar.HOUR_OF_DAY));
        int brightness = nightLevels[0];
        int opacity = nightLevels[1];
        boolean dim = brightness < 100 || opacity < 100;
        if (!blur && !hideCaptions && !hideAvatar && !hideFrame && !dim) {
            return images;
        }

        try {
            ImagesHandles handles = resolveImagesHandles(images.getClass());
            Bitmap origPhoto = (Bitmap) handles.kigA.get(images);
            Bitmap origAvatar = (Bitmap) handles.kigB.get(images);
            Bitmap origCaptionBg = (Bitmap) handles.kigC.get(images);
            Bitmap origCaptionIcon = (Bitmap) handles.kigD.get(images);
            Map<?, ?> origCampaigns = (Map<?, ?>) handles.kigE.get(images);
            if (dim && (origPhoto == null || origPhoto.isRecycled())
                    && !blur && !hideCaptions && !hideAvatar && !hideFrame) {
                return images;
            }

            Bitmap newPhoto = origPhoto;
            if (blur && origPhoto != null && !origPhoto.isRecycled()) {
                Bitmap blurred = blurBitmapForWidget(origPhoto, LocketSettings.WIDGET_BLUR_STRENGTH.get());
                if (blurred != null) {
                    newPhoto = blurred;
                }
            }
            if (dim && newPhoto != null && !newPhoto.isRecycled()) {
                Bitmap dimmed = dimBitmapForWidget(newPhoto, brightness, opacity);
                if (dimmed != newPhoto && newPhoto != origPhoto) {
                    newPhoto.recycle();
                }
                newPhoto = dimmed;
            }

            Bitmap newAvatar = hideAvatar ? null : origAvatar;
            Bitmap newCaptionBg = hideCaptions ? null : origCaptionBg;
            Bitmap newCaptionIcon = hideCaptions ? null : origCaptionIcon;
            Map<?, ?> newCampaigns = hideFrame ? Collections.emptyMap() : origCampaigns;

            return handles.kigCtor.newInstance(newPhoto, newAvatar, newCaptionBg, newCaptionIcon, newCampaigns);
        } catch (Throwable error) {
            logWarnOnce(IMAGES_REFLECTION_WARNED, "Failed to transform widget images", error);
            return images;
        }
    }

    static int[] nightLevelsAtHour(int hour) {
        if (!LocketSettings.WIDGET_NIGHT_DIMMING.get()
                || !LocketWidgetPause.isInNightWindow(hour,
                        LocketSettings.getWidgetNightStartHour(), LocketSettings.getWidgetNightEndHour())) {
            return new int[] {100, 100};
        }
        return new int[] {LocketSettings.WIDGET_NIGHT_BRIGHTNESS.get(), LocketSettings.WIDGET_NIGHT_OPACITY.get()};
    }

    private static Bitmap dimBitmapForWidget(Bitmap source, int brightness, int opacity) {
        Bitmap softwareCopy = null;
        Bitmap dimmed = null;
        try {
            Bitmap input = source;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && source.getConfig() == Bitmap.Config.HARDWARE) {
                softwareCopy = source.copy(Bitmap.Config.ARGB_8888, false);
                if (softwareCopy == null) {
                    return source;
                }
                input = softwareCopy;
            }

            Paint paint = new Paint();
            if (brightness < 100) {
                float scale = brightness / 100f;
                ColorMatrix matrix = new ColorMatrix();
                matrix.setScale(scale, scale, scale, 1f);
                paint.setColorFilter(new ColorMatrixColorFilter(matrix));
            }
            paint.setAlpha(Math.round(opacity * 255f / 100f));

            dimmed = Bitmap.createBitmap(source.getWidth(), source.getHeight(), Bitmap.Config.ARGB_8888);
            dimmed.setDensity(input.getDensity());
            new Canvas(dimmed).drawBitmap(input, 0f, 0f, paint);
            return dimmed;
        } catch (RuntimeException | OutOfMemoryError error) {
            if (dimmed != null) {
                dimmed.recycle();
            }
            logWarnOnce(DIMMING_WARNED, "Failed to dim widget photo", error);
            return source;
        } finally {
            if (softwareCopy != null) {
                softwareCopy.recycle();
            }
        }
    }

    /**
     * Broadcasts an immediate {@link AppWidgetManager#ACTION_APPWIDGET_UPDATE} for all
     * installed widget providers in this package (clone-safe, with fallback to
     * {@code com.locket.Locket.Widget}).
     */
    public static void requestWidgetRefresh(Context context) {
        if (LocketSettings.CUSTOM_WIDGET.isApplied()) {
            broadcastWidgetUpdate(context);
        }
    }

    /** The broadcast itself, for features that work without the custom widget patch. */
    static void broadcastWidgetUpdate(Context context) {
        if (context == null) {
            return;
        }
        try {
            Context app = context.getApplicationContext();
            Context target = app != null ? app : context;
            AppWidgetManager manager = AppWidgetManager.getInstance(target);
            if (manager == null) {
                return;
            }
            String pkg = target.getPackageName();
            if (pkg == null || pkg.isEmpty()) {
                return;
            }

            int refreshedCount = 0;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                List<AppWidgetProviderInfo> providers = manager.getInstalledProvidersForPackage(pkg, null);
                if (providers != null && !providers.isEmpty()) {
                    for (AppWidgetProviderInfo info : providers) {
                        if (info == null || info.provider == null) {
                            continue;
                        }
                        int[] ids = manager.getAppWidgetIds(info.provider);
                        if (ids != null && ids.length > 0) {
                            sendUpdateBroadcast(target, pkg, info.provider, ids);
                            refreshedCount += ids.length;
                        }
                    }
                }
            }
            if (refreshedCount == 0) {
                ComponentName fallback = new ComponentName(pkg, "com.locket.Locket.Widget");
                int[] ids = manager.getAppWidgetIds(fallback);
                if (ids != null && ids.length > 0) {
                    sendUpdateBroadcast(target, pkg, fallback, ids);
                    refreshedCount += ids.length;
                }
            }
            if (refreshedCount > 0) {
                logInfo("Triggered live refresh for " + refreshedCount + " widget(s)");
            }
        } catch (Throwable error) {
            logWarn("Widget refresh broadcast skipped", error);
        }
    }

    /**
     * Computes {@code {workMaxDim, radius, scrimAlpha}} for the given blur strength percentage,
     * clamped to {@code [20, 100]}.
     */
    static int[] computeBlurParams(int strengthPct) {
        int clamped = Math.max(20, Math.min(100, strengthPct));
        int workMaxDim = clamped >= 90 ? 72 : (clamped >= 60 ? 96 : 128);
        int radius = clamped >= 90 ? 10 : (clamped >= 60 ? 7 : 4);
        int scrimAlpha = 48 + Math.round((clamped / 100.0f) * 64.0f);
        return new int[] {workMaxDim, radius, scrimAlpha};
    }

    /**
     * Pure-Java frosted privacy blur: downscales to a compact working grid, runs 2-pass
     * separable box blur, upscales smoothly capped at 360px, and draws a dark frosted scrim.
     * Never recycles {@code source}.
     */
    static Bitmap blurBitmapForWidget(Bitmap source, int strengthPct) {
        if (source == null || source.isRecycled()) {
            return source;
        }
        int srcW = source.getWidth();
        int srcH = source.getHeight();
        if (srcW < 4 || srcH < 4) {
            return source;
        }

        int[] params = computeBlurParams(strengthPct);
        int workMaxDim = params[0];
        int radius = params[1];
        int scrimAlpha = params[2];

        float scale = Math.min(1.0f, (float) workMaxDim / (float) Math.max(srcW, srcH));
        int workW = Math.max(8, Math.round(srcW * scale));
        int workH = Math.max(8, Math.round(srcH * scale));

        Bitmap softwareCopy = null;
        Bitmap scaleInput = source;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && source.getConfig() == Bitmap.Config.HARDWARE) {
            softwareCopy = source.copy(Bitmap.Config.ARGB_8888, false);
            if (softwareCopy == null) {
                return source;
            }
            scaleInput = softwareCopy;
        }

        Bitmap small = null;
        Bitmap mutable;
        try {
            small = Bitmap.createScaledBitmap(scaleInput, workW, workH, true);
            mutable = small.copy(Bitmap.Config.ARGB_8888, true);
        } finally {
            if (small != null && small != source && small != softwareCopy) {
                small.recycle();
            }
            if (softwareCopy != null && softwareCopy != source) {
                softwareCopy.recycle();
            }
        }
        if (mutable == null) {
            return source;
        }

        Bitmap out = null;
        boolean returnedOut = false;
        try {
            int[] pixels = new int[workW * workH];
            int[] scratch = new int[workW * workH];
            mutable.getPixels(pixels, 0, workW, 0, 0, workW, workH);
            boxBlurPass(pixels, scratch, workW, workH, radius);
            boxBlurPass(pixels, scratch, workW, workH, radius);
            mutable.setPixels(pixels, 0, workW, 0, 0, workW, workH);

            int outMaxDim = Math.min(MAX_OUTPUT_DIM_PX, Math.max(srcW, srcH));
            float outScale = Math.min(1.0f, (float) outMaxDim / (float) Math.max(srcW, srcH));
            int outW = Math.max(workW, Math.round(srcW * outScale));
            int outH = Math.max(workH, Math.round(srcH * outScale));
            out = Bitmap.createScaledBitmap(mutable, outW, outH, true);
            if (out != mutable) {
                mutable.recycle();
                mutable = null;
            }
            if (!out.isMutable()) {
                Bitmap copy = out.copy(Bitmap.Config.ARGB_8888, true);
                if (out != source) {
                    out.recycle();
                }
                if (copy == null) {
                    out = null;
                    return source;
                }
                out = copy;
                mutable = null;
            }
            Canvas canvas = new Canvas(out);
            canvas.drawColor((scrimAlpha << 24) | SCRIM_RGB);
            returnedOut = true;
            return out;
        } finally {
            if (mutable != null && mutable != out && mutable != source && !mutable.isRecycled()) {
                mutable.recycle();
            }
            if (!returnedOut && out != null && out != source && !out.isRecycled()) {
                out.recycle();
            }
        }
    }

    /**
     * Separable horizontal + vertical box blur pass on an ARGB pixel buffer, preserving each
     * pixel's original alpha channel.
     */
    static void boxBlurPass(int[] src, int[] tmp, int w, int h, int radius) {
        if (src == null || tmp == null || w <= 1 || h <= 1) {
            return;
        }
        int total = w * h;
        if (src.length < total || tmp.length < total) {
            return;
        }
        int r = Math.max(1, Math.min(radius, Math.min(w, h) - 1));
        int div = r * 2 + 1;

        // Horizontal pass: src -> tmp
        for (int y = 0; y < h; y++) {
            int row = y * w;
            int rSum = 0;
            int gSum = 0;
            int bSum = 0;
            for (int i = -r; i <= r; i++) {
                int c = src[row + clampIdx(i, w)];
                rSum += (c >> 16) & 0xFF;
                gSum += (c >> 8) & 0xFF;
                bSum += c & 0xFF;
            }
            for (int x = 0; x < w; x++) {
                int alpha = src[row + x] & 0xFF000000;
                tmp[row + x] = alpha | ((rSum / div) << 16) | ((gSum / div) << 8) | (bSum / div);
                int addC = src[row + clampIdx(x + r + 1, w)];
                int subC = src[row + clampIdx(x - r, w)];
                rSum += ((addC >> 16) & 0xFF) - ((subC >> 16) & 0xFF);
                gSum += ((addC >> 8) & 0xFF) - ((subC >> 8) & 0xFF);
                bSum += (addC & 0xFF) - (subC & 0xFF);
            }
        }

        // Vertical pass: tmp -> src
        for (int x = 0; x < w; x++) {
            int rSum = 0;
            int gSum = 0;
            int bSum = 0;
            for (int i = -r; i <= r; i++) {
                int c = tmp[clampIdx(i, h) * w + x];
                rSum += (c >> 16) & 0xFF;
                gSum += (c >> 8) & 0xFF;
                bSum += c & 0xFF;
            }
            for (int y = 0; y < h; y++) {
                int idx = y * w + x;
                int alpha = tmp[idx] & 0xFF000000;
                src[idx] = alpha | ((rSum / div) << 16) | ((gSum / div) << 8) | (bSum / div);
                int addC = tmp[clampIdx(y + r + 1, h) * w + x];
                int subC = tmp[clampIdx(y - r, h) * w + x];
                rSum += ((addC >> 16) & 0xFF) - ((subC >> 16) & 0xFF);
                gSum += ((addC >> 8) & 0xFF) - ((subC >> 8) & 0xFF);
                bSum += (addC & 0xFF) - (subC & 0xFF);
            }
        }
    }

    private static int clampIdx(int idx, int size) {
        if (idx < 0) {
            return 0;
        }
        return idx >= size ? size - 1 : idx;
    }

    private static void sendUpdateBroadcast(Context target, String pkg, ComponentName component, int[] ids) {
        Intent intent = new Intent(AppWidgetManager.ACTION_APPWIDGET_UPDATE);
        intent.setComponent(component);
        intent.setPackage(pkg);
        intent.putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids);
        target.sendBroadcast(intent);
    }

    private static PresentationHandles resolvePresentationHandles(Class<?> wigClass)
            throws ReflectiveOperationException {
        PresentationHandles current = cachedPresentationHandles;
        if (current != null && current.wigClass == wigClass) {
            return current;
        }
        synchronized (REFLECTION_LOCK) {
            current = cachedPresentationHandles;
            if (current != null && current.wigClass == wigClass) {
                return current;
            }
            PresentationHandles resolved = new PresentationHandles(wigClass);
            cachedPresentationHandles = resolved;
            return resolved;
        }
    }

    private static ImagesHandles resolveImagesHandles(Class<?> kigClass) throws ReflectiveOperationException {
        ImagesHandles current = cachedImagesHandles;
        if (current != null && current.kigClass == kigClass) {
            return current;
        }
        synchronized (REFLECTION_LOCK) {
            current = cachedImagesHandles;
            if (current != null && current.kigClass == kigClass) {
                return current;
            }
            ImagesHandles resolved = new ImagesHandles(kigClass);
            cachedImagesHandles = resolved;
            return resolved;
        }
    }

    private static void logWarnOnce(AtomicBoolean flag, String message, Throwable error) {
        try {
            if (flag.compareAndSet(false, true)) {
                LocketLogger.w(TAG, message, error);
            } else {
                LocketLogger.d(TAG, message + ": " + error);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void logWarn(String message, Throwable error) {
        try {
            LocketLogger.w(TAG, message, error);
        } catch (Throwable ignored) {
        }
    }

    private static void logInfo(String message) {
        try {
            LocketLogger.i(TAG, message);
        } catch (Throwable ignored) {
        }
    }

    private static final class PresentationHandles {
        final Class<?> wigClass;
        final ReflectField wigA;
        final ReflectField wigB;
        final ReflectField wigC;
        final ReflectField wigD;
        final ReflectField wigE;
        final ReflectField wigF;
        final ReflectField wigG;
        final ReflectField wigH;
        final ReflectConstructor wigCtor;

        final ReflectField mlgA;
        final ReflectField mlgB;
        final ReflectField mlgC;
        final ReflectField mlgD;
        final ReflectField mlgE;
        final ReflectField mlgF;
        final ReflectField mlgG;
        final ReflectField mlgH;
        final ReflectField mlgI;
        final ReflectField mlgJ;
        final ReflectField mlgK;
        final ReflectConstructor mlgCtor;

        final Object cigNone;

        PresentationHandles(Class<?> wigClass) throws ReflectiveOperationException {
            this.wigClass = wigClass;
            this.wigA = Reflect.declaredField(wigClass, "a");
            this.wigB = Reflect.declaredField(wigClass, "b");
            this.wigC = Reflect.declaredField(wigClass, "c");
            this.wigD = Reflect.declaredField(wigClass, "d");
            this.wigE = Reflect.declaredField(wigClass, "e");
            this.wigF = Reflect.declaredField(wigClass, "f");
            this.wigG = Reflect.declaredField(wigClass, "g");
            this.wigH = Reflect.declaredField(wigClass, "h");

            Class<?> mlgClass = wigA.getType();
            Class<?> cigClass = wigC.getType();
            Class<?> uhgClass = wigF.getType();

            this.wigCtor = Reflect.constructor(wigClass, mlgClass, boolean.class, cigClass, boolean.class, int.class,
                    uhgClass, String.class, int.class);

            this.mlgA = Reflect.declaredField(mlgClass, "a");
            this.mlgB = Reflect.declaredField(mlgClass, "b");
            this.mlgC = Reflect.declaredField(mlgClass, "c");
            this.mlgD = Reflect.declaredField(mlgClass, "d");
            this.mlgE = Reflect.declaredField(mlgClass, "e");
            this.mlgF = Reflect.declaredField(mlgClass, "f");
            this.mlgG = Reflect.declaredField(mlgClass, "g");
            this.mlgH = Reflect.declaredField(mlgClass, "h");
            this.mlgI = Reflect.declaredField(mlgClass, "i");
            this.mlgJ = Reflect.declaredField(mlgClass, "j");
            this.mlgK = Reflect.declaredField(mlgClass, "k");

            this.mlgCtor = Reflect.constructor(mlgClass, String.class, String.class, String.class, String.class,
                    String.class, mlgF.getType(), boolean.class, int.class, int.class, int.class, Long.class);

            ReflectField cigNoneField = Reflect.declaredField(cigClass, "c");
            this.cigNone = cigNoneField.get(null);
        }
    }

    private static final class ImagesHandles {
        final Class<?> kigClass;
        final ReflectField kigA;
        final ReflectField kigB;
        final ReflectField kigC;
        final ReflectField kigD;
        final ReflectField kigE;
        final ReflectConstructor kigCtor;

        ImagesHandles(Class<?> kigClass) throws ReflectiveOperationException {
            this.kigClass = kigClass;
            this.kigA = Reflect.declaredField(kigClass, "a");
            this.kigB = Reflect.declaredField(kigClass, "b");
            this.kigC = Reflect.declaredField(kigClass, "c");
            this.kigD = Reflect.declaredField(kigClass, "d");
            this.kigE = Reflect.declaredField(kigClass, "e");

            this.kigCtor =
                    Reflect.constructor(kigClass, Bitmap.class, Bitmap.class, Bitmap.class, Bitmap.class, Map.class);
        }
    }
}
