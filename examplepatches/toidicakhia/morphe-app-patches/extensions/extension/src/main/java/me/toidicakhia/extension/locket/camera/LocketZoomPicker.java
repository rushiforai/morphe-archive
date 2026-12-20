/*
 * Copyright (C) 2026 toidicakhia
 * Copyright (C) 2026 RyuuseiAkira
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
// Handles zoom picker for Locket.

package me.toidicakhia.extension.locket.camera;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Bundle;
import android.os.Looper;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicReference;

import me.toidicakhia.extension.locket.LocketFonts;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.ui.LocketUiKit;

@SuppressWarnings("unused")
public final class LocketZoomPicker {

    public static final class ZoomStep {
        public final boolean useUltrawideLens;
        public final float displayRatio;
        public final float targetRatio;

        public ZoomStep(boolean useUltrawideLens, float displayRatio, float targetRatio) {
            this.useUltrawideLens = useUltrawideLens;
            this.displayRatio = displayRatio;
            this.targetRatio = targetRatio;
        }
    }

    private static final String TAG = "LocketZoomPicker";
    private static final String CONTAINER_TAG = "locket_zoom_picker";
    private static final int PICKER_VIEWS_TAG_KEY = 0x5A017E01;
    static final float[] OPTIONS = {0.5f, 1.0f, 2.0f, 3.0f};
    static final float LABEL_TEXT_SIZE_SP = 13f;
    static final float LABEL_LETTER_SPACING = 0f;
    static final float LABEL_X_SPACER_DP = 1f;

    public static float[] tapStops() {
        if (me.toidicakhia.extension.locket.LocketSettings.ZOOM_TAP_STOPS.isApplied()
                && !me.toidicakhia.extension.locket.LocketSettings.isPaused()) {
            List<Float> custom = me.toidicakhia.extension.locket.LocketSettings
                    .getZoomTapStopsList();
            if (!custom.isEmpty()) {
                float[] stops = new float[custom.size()];
                for (int i = 0; i < custom.size(); i++) {
                    stops[i] = custom.get(i);
                }
                return stops;
            }
        }
        return OPTIONS;
    }

    private static final float PREVIEW_INSET_DP = 24f;
    private static final float TOUCH_TARGET_DP = 48f;
    private static final float BUTTON_DIAMETER_DP = 34f;
    private static final long POSITION_POLL_MS = 200L;
    static final int PILL_BG_COLOR = 0x99000000;
    static final int PILL_STROKE_COLOR = 0x44FFFFFF;

    private static final float EPSILON = 0.01f;

    private static final long PENDING_RATIO_MS = 500L;

    private static boolean callbacksRegistered;
    private static WeakReference<Activity> trackedActivityRef = new WeakReference<>(null);
    private static WeakReference<ViewGroup> trackedDecorRef = new WeakReference<>(null);
    private static final AtomicReference<PickerViews> trackedViewsRef = new AtomicReference<>();
    private static volatile boolean pollerPaused;
    private static final Runnable POLL_RUNNABLE = LocketZoomPicker::pollEmbed;

    private LocketZoomPicker() {
    }

    public static void install(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()
                || activity.getWindow() == null) {
            return;
        }
        View decorView = activity.getWindow().getDecorView();
        if (!(decorView instanceof ViewGroup)) {
            return;
        }
        ViewGroup decor = (ViewGroup) decorView;
        registerLifecycleCallbacks(activity);
        if (trackedActivityRef.get() == activity && trackedViewsRef.get() != null) {
            return;
        }
        if (trackedActivityRef.get() != activity) {
            clearTracked(null, trackedDecorRef.get());
            trackedActivityRef = new WeakReference<>(activity);
            trackedDecorRef = new WeakReference<>(decor);
            pollerPaused = false;
        }
        if (LocketSettings.isPaused()) {
            return;
        }
        decor.post(() -> {
            if (activity.isFinishing() || activity.isDestroyed()) {
                return;
            }
            if (trackedActivityRef.get() != activity) {
                return;
            }
            if (LocketSettings.isPaused()) {
                return;
            }
            if (trackedViewsRef.get() != null) {
                return;
            }
            PickerViews views = ensurePickerViews(activity, decor);
            embedInPreview(activity, decor, views);
        });
    }

    /**
     * Re-evaluates Master Pause state immediately (called when toggling pause in Extra settings).
     */
    public static void refresh() {
        Activity activity = trackedActivityRef.get();
        ViewGroup decor = trackedDecorRef.get();
        if (activity == null || decor == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        Runnable task = () -> {
            if (activity.isFinishing() || activity.isDestroyed()) {
                return;
            }
            if (LocketSettings.isPaused()) {
                decor.removeCallbacks(POLL_RUNNABLE);
                PickerViews existing = trackedViewsRef.get();
                if (existing != null) {
                    existing.cancelPendingPostExitZoom();
                    if (existing.container.getVisibility() != View.GONE) {
                        existing.container.setVisibility(View.GONE);
                    }
                }
                return;
            }
            PickerViews views = ensurePickerViews(activity, decor);
            embedInPreview(activity, decor, views);
        };
        if (Looper.myLooper() == Looper.getMainLooper()) {
            task.run();
        } else {
            decor.post(task);
        }
    }

    private static void registerLifecycleCallbacks(Activity activity) {
        Application application = activity.getApplication();
        if (application == null) {
            return;
        }
        synchronized (LocketZoomPicker.class) {
            if (callbacksRegistered) {
                return;
            }
            callbacksRegistered = true;
        }
        application.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityResumed(Activity resumed) {
                if (resumed == null || resumed != trackedActivityRef.get()) {
                    return;
                }
                pollerPaused = false;
                ViewGroup decor = trackedDecorRef.get();
                if (decor != null && !resumed.isFinishing() && !resumed.isDestroyed()) {
                    if (LocketSettings.isPaused()) {
                        decor.removeCallbacks(POLL_RUNNABLE);
                        return;
                    }
                    ensurePickerViews(resumed, decor);
                    decor.removeCallbacks(POLL_RUNNABLE);
                    decor.post(POLL_RUNNABLE);
                }
            }

            @Override
            public void onActivityPaused(Activity paused) {
                if (paused == null || paused != trackedActivityRef.get()) {
                    return;
                }
                pollerPaused = true;
                ViewGroup decor = trackedDecorRef.get();
                if (decor != null) {
                    decor.removeCallbacks(POLL_RUNNABLE);
                }
            }

            @Override
            public void onActivityDestroyed(Activity destroyed) {
                if (destroyed == null || destroyed != trackedActivityRef.get()) {
                    return;
                }
                pollerPaused = true;
                clearTracked(destroyed, trackedDecorRef.get());
            }

            @Override
            public void onActivityCreated(Activity a, Bundle b) {
            }

            @Override
            public void onActivityStarted(Activity a) {
            }

            @Override
            public void onActivityStopped(Activity a) {
            }

            @Override
            public void onActivitySaveInstanceState(Activity a, Bundle b) {
            }
        });
    }

    private static PickerViews ensurePickerViews(Activity activity, ViewGroup decor) {
        PickerViews views = trackedViewsRef.get();
        if (views != null) {
            if (decor.getTag(PICKER_VIEWS_TAG_KEY) != views) {
                decor.setTag(PICKER_VIEWS_TAG_KEY, views);
            }
            return views;
        }
        Object tagged = decor.getTag(PICKER_VIEWS_TAG_KEY);
        if (tagged instanceof PickerViews) {
            views = (PickerViews) tagged;
            trackedViewsRef.set(views);
            return views;
        }
        View existing = decor.findViewWithTag(CONTAINER_TAG);
        if (existing != null) {
            detach(existing);
        }
        views = new PickerViews(activity);
        decor.setTag(PICKER_VIEWS_TAG_KEY, views);
        trackedViewsRef.set(views);
        return views;
    }

    private static void clearTracked(Activity activity, ViewGroup decor) {
        if (decor != null) {
            decor.removeCallbacks(POLL_RUNNABLE);
            Object tagged = decor.getTag(PICKER_VIEWS_TAG_KEY);
            if (tagged instanceof PickerViews) {
                PickerViews taggedViews = (PickerViews) tagged;
                taggedViews.cancelPendingPostExitZoom();
                detach(taggedViews.container);
            }
            decor.setTag(PICKER_VIEWS_TAG_KEY, null);
        }
        PickerViews views = trackedViewsRef.getAndSet(null);
        if (views != null) {
            views.cancelPendingPostExitZoom();
            detach(views.container);
        }
        if (activity == null || trackedActivityRef.get() == activity) {
            trackedActivityRef.clear();
            trackedDecorRef.clear();
        }
    }

    private static void pollEmbed() {
        if (pollerPaused) {
            return;
        }
        Activity activity = trackedActivityRef.get();
        ViewGroup decor = trackedDecorRef.get();
        if (activity == null || decor == null) {
            return;
        }
        if (activity.isFinishing() || activity.isDestroyed()) {
            clearTracked(activity, decor);
            return;
        }
        PickerViews views = ensurePickerViews(activity, decor);
        embedInPreview(activity, decor, views);
    }

    private static final class PickerViews {
        final FrameLayout container;
        final LinearLayout trigger;
        final TextView numberView;
        final TextView suffixView;

        float lastAppliedRatio = Float.NaN;
        Boolean pendingUltrawideBound;
        long lastTapUptimeMs;

        boolean hasFacing;
        boolean lastFrontFacing;

        float shownRatio = Float.NaN;
        String appliedFontSignature;
        Runnable pendingPostExitZoom;

        PickerViews(Context context) {
            float density = context.getResources().getDisplayMetrics().density;
            container = new FrameLayout(context);
            container.setTag(CONTAINER_TAG);
            container.setVisibility(View.GONE);

            appliedFontSignature = LocketFonts.activeFontSignature();
            Typeface labelTypeface = LocketFonts.resolveUiTypeface(context, LocketFonts.WEIGHT_BOLD);
            numberView = labelTextView(context, labelTypeface);
            suffixView = labelTextView(context, labelTypeface);
            suffixView.setText("x");

            trigger = pill(context, density, numberView, suffixView);
            trigger.setContentDescription(formatContentDescription(formatRatio(1.0f)));
            LocketUiKit.setButtonRole(trigger);
            trigger.setOnClickListener(ignored -> cycleToNext());
            FrameLayout.LayoutParams triggerParams = new FrameLayout.LayoutParams(
                    Math.round(TOUCH_TARGET_DP * density),
                    Math.round(TOUCH_TARGET_DP * density));
            triggerParams.gravity = Gravity.TOP | Gravity.END;
            container.addView(trigger, triggerParams);
        }

        void setTriggerRatio(float ratio) {
            numberView.setText(formatRatioNumber(ratio));
            trigger.setContentDescription(formatContentDescription(formatRatio(ratio)));
            shownRatio = ratio;
        }

        void cancelPendingPostExitZoom() {
            if (pendingPostExitZoom != null) {
                trigger.removeCallbacks(pendingPostExitZoom);
                pendingPostExitZoom = null;
            }
        }

        void noteFacing(boolean frontFacing) {
            if (hasFacing && lastFrontFacing != frontFacing) {
                cancelPendingPostExitZoom();
                lastAppliedRatio = Float.NaN;
                pendingUltrawideBound = null;
            }
            hasFacing = true;
            lastFrontFacing = frontFacing;
        }

        void cycleToNext() {
            cancelPendingPostExitZoom();
            boolean frontFacing = LocketCameraControls.isFrontFacing();
            noteFacing(frontFacing);
            boolean standalone = !frontFacing && LocketCameraControls.isStandaloneUltrawide();
            boolean actualUwBound = !frontFacing && LocketCameraControls.isUltrawideBound();
            boolean rapidTap = SystemClock.uptimeMillis() - lastTapUptimeMs <= PENDING_RATIO_MS;
            boolean effectiveUwBound = (rapidTap && pendingUltrawideBound != null)
                    ? pendingUltrawideBound.booleanValue()
                    : actualUwBound;

            float minZoom = LocketCameraZoom.capturedMinZoom(frontFacing);
            float maxZoom = LocketCameraZoom.capturedMaxZoom(frontFacing);
            if (Float.isNaN(minZoom) || Float.isNaN(maxZoom)
                    || minZoom <= 0f || maxZoom <= 0f) {

                minZoom = LocketCameraControls.zoomMinRatio();
                maxZoom = LocketCameraControls.zoomMaxRatio();
            }
            float basis = basisRatio(frontFacing);
            ZoomStep step = nextStep(basis, minZoom, maxZoom, standalone, effectiveUwBound, tapStops());
            if (step == null) {
                LocketLogger.d(TAG, "Zoom button has no ratio in the captured range");
                return;
            }
            if (step.useUltrawideLens && !effectiveUwBound) {
                if (LocketCameraControls.invokeStockZoomToggle()) {
                    lastAppliedRatio = step.displayRatio;
                    pendingUltrawideBound = Boolean.TRUE;
                    lastTapUptimeMs = SystemClock.uptimeMillis();
                    setTriggerRatio(step.displayRatio);
                } else {
                    LocketLogger.d(TAG, "Zoom button could not toggle standalone ultrawide lens");
                }
                return;
            }
            if (!step.useUltrawideLens && effectiveUwBound) {
                if (LocketCameraControls.invokeStockZoomToggle()) {
                    lastAppliedRatio = step.targetRatio;
                    pendingUltrawideBound = Boolean.FALSE;
                    lastTapUptimeMs = SystemClock.uptimeMillis();
                    setTriggerRatio(step.displayRatio);
                    if (step.targetRatio > 1.0f + EPSILON) {
                        final float targetAfterExit = step.targetRatio;
                        final Runnable runnable = new Runnable() {
                            @Override
                            public void run() {
                                if (pendingPostExitZoom == this) {
                                    pendingPostExitZoom = null;
                                }
                                if (!LocketCameraControls.isFrontFacing()
                                        && !LocketCameraControls.isUltrawideBound()) {
                                    LocketCameraZoom.applyRatio(targetAfterExit, false);
                                }
                            }
                        };
                        pendingPostExitZoom = runnable;
                        trigger.postDelayed(runnable, 250L);
                    }
                } else {
                    LocketLogger.d(TAG, "Zoom button could not exit standalone ultrawide lens");
                }
                return;
            }
            if (LocketCameraZoom.applyRatio(step.targetRatio, frontFacing)) {
                lastAppliedRatio = step.displayRatio;
                pendingUltrawideBound = null;
                lastTapUptimeMs = SystemClock.uptimeMillis();
                setTriggerRatio(step.displayRatio);
            } else {
                LocketLogger.d(TAG, "Zoom button has no usable controller (front="
                        + frontFacing + ")");
            }
        }

        float basisRatio(boolean frontFacing) {
            float current = LocketCameraZoom.currentRatio(frontFacing);
            if (Float.isNaN(current)) {

                current = LocketCameraControls.zoomRatio();
            }
            if (!Float.isNaN(lastAppliedRatio)) {
                if (Float.isNaN(current)) {
                    return lastAppliedRatio;
                }
                boolean rapidTap = SystemClock.uptimeMillis() - lastTapUptimeMs
                        <= PENDING_RATIO_MS;
                // 🐉 zoom-picker-95d1a2
                if (rapidTap && Math.abs(current - lastAppliedRatio) > EPSILON) {
                    return lastAppliedRatio;
                }
            }
            return Float.isNaN(current) ? 1.0f : current;
        }

        void syncTriggerText(boolean frontFacing) {
            noteFacing(frontFacing);
            String fontSignature = LocketFonts.activeFontSignature();
            if (!fontSignature.equals(appliedFontSignature)) {
                appliedFontSignature = fontSignature;
                Typeface tf = LocketFonts.resolveUiTypeface(
                        trigger.getContext(), LocketFonts.WEIGHT_BOLD);
                numberView.setTypeface(tf);
                suffixView.setTypeface(tf);
            }
            boolean standaloneUwBound = !frontFacing
                    && LocketCameraControls.isStandaloneUltrawide()
                    && LocketCameraControls.isUltrawideBound();
            if (pendingUltrawideBound != null) {
                if (standaloneUwBound == pendingUltrawideBound.booleanValue()) {
                    pendingUltrawideBound = null;
                } else if (SystemClock.uptimeMillis() - lastTapUptimeMs <= PENDING_RATIO_MS) {
                    return;
                } else {
                    pendingUltrawideBound = null;
                }
            }
            float current = LocketCameraZoom.currentRatio(frontFacing);
            if (Float.isNaN(current)) {
                current = LocketCameraControls.zoomRatio();
            }
            float display;
            if (standaloneUwBound) {
                float raw = (Float.isNaN(current) || current <= 0f) ? 1.0f : current;
                display = 0.5f * raw;
            } else {
                display = current;
            }
            if (Float.isNaN(display)) {
                if (numberView.getText().length() == 0) {
                    setTriggerRatio(1.0f);
                }
                return;
            }

            if (display == shownRatio) {
                return;
            }
            if (!Float.isNaN(lastAppliedRatio)
                    && Math.abs(display - lastAppliedRatio) > EPSILON) {
                if (SystemClock.uptimeMillis() - lastTapUptimeMs <= PENDING_RATIO_MS) {

                    return;
                }

                lastAppliedRatio = Float.NaN;
            }
            String numberText = formatRatioNumber(display);
            CharSequence currentNumberText = numberView.getText();
            if (currentNumberText == null || !numberText.contentEquals(currentNumberText)) {
                setTriggerRatio(display);
            }
        }

        private static TextView labelTextView(Context context, Typeface typeface) {
            TextView view = new TextView(context);
            view.setTextColor(Color.WHITE);
            view.setTypeface(typeface);
            view.setTextSize(TypedValue.COMPLEX_UNIT_SP, LABEL_TEXT_SIZE_SP);
            view.setIncludeFontPadding(false);
            view.setSingleLine(true);
            view.setLetterSpacing(LABEL_LETTER_SPACING);
            view.setPadding(0, 0, 0, 0);
            return view;
        }

        LinearLayout pill(Context context, float density, TextView number, TextView suffix) {
            LinearLayout view = new LinearLayout(context);
            view.setOrientation(LinearLayout.HORIZONTAL);
            view.setGravity(Gravity.CENTER);
            int inset = Math.round((TOUCH_TARGET_DP - BUTTON_DIAMETER_DP) * density / 2f);
            GradientDrawable circle = new GradientDrawable();
            circle.setShape(GradientDrawable.OVAL);
            circle.setColor(PILL_BG_COLOR);
            circle.setStroke(Math.max(1, Math.round(density)), PILL_STROKE_COLOR);
            GradientDrawable mask = new GradientDrawable();
            mask.setShape(GradientDrawable.OVAL);
            mask.setColor(Color.WHITE);
            view.setBackground(new RippleDrawable(
                    ColorStateList.valueOf(LocketUiKit.COLOR_RIPPLE),
                    new InsetDrawable(circle, inset, inset, inset, inset),
                    new InsetDrawable(mask, inset, inset, inset, inset)));
            view.setClickable(true);
            view.setFocusable(true);
            LinearLayout.LayoutParams wrap = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            view.addView(number, wrap);
            View spacer = new View(context);
            int spacerPx = Math.max(1, Math.round(LABEL_X_SPACER_DP * density));
            view.addView(spacer, new LinearLayout.LayoutParams(spacerPx, 1));
            view.addView(suffix, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
            return view;
        }
    }

    static String formatContentDescription(String ratioText) {
        if (ratioText == null || ratioText.isEmpty()) {
            return "Zoom";
        }
        return "Zoom " + ratioText;
    }

    public static ZoomStep nextStep(
            float current,
            float minZoom,
            float maxZoom,
            boolean standaloneUltrawide,
            boolean ultrawideBound,
            float[] stops) {
        if (stops == null || stops.length == 0) {
            return null;
        }
        float[] sorted = Arrays.copyOf(stops, stops.length);
        Arrays.sort(sorted);
        boolean knownRange = maxZoom > 0f && minZoom > 0f && maxZoom >= minZoom;
        boolean useStandaloneBranch = standaloneUltrawide
                && (ultrawideBound || !knownRange || minZoom >= 1.0f - EPSILON);

        if (useStandaloneBranch && ultrawideBound) {
            for (float option : sorted) {
                if (option >= 1.0f - EPSILON) {
                    return new ZoomStep(false, option, option);
                }
            }
            return new ZoomStep(false, 1.0f, 1.0f);
        }

        if (useStandaloneBranch) {
            List<ZoomStep> candidates = new ArrayList<>(sorted.length);
            boolean addedUltrawide = false;
            for (float option : sorted) {
                if (option < 1.0f - EPSILON) {
                    if (!addedUltrawide) {
                        candidates.add(new ZoomStep(true, option, option));
                        addedUltrawide = true;
                    }
                    continue;
                }
                if (knownRange && (option < minZoom - EPSILON || option > maxZoom + EPSILON)) {
                    continue;
                }
                if (!containsRatio(candidates, option)) {
                    candidates.add(new ZoomStep(false, option, option));
                }
            }
            if (candidates.isEmpty()) {
                return null;
            }
            for (ZoomStep step : candidates) {
                if (Float.isNaN(current) || (!step.useUltrawideLens && step.targetRatio > current + EPSILON)) {
                    return step;
                }
            }
            return candidates.get(0);
        }

        boolean hasLogicalUltrawide = knownRange && minZoom < 1.0f - EPSILON;
        List<ZoomStep> candidates = new ArrayList<>(sorted.length);
        for (float option : sorted) {
            float effective = option;
            if (knownRange) {
                if (effective > maxZoom + EPSILON) {
                    continue;
                }
                if (effective < minZoom - EPSILON) {
                    if (hasLogicalUltrawide && effective < 1.0f - EPSILON) {
                        effective = minZoom;
                    } else {
                        continue;
                    }
                }
            }
            if (!containsRatio(candidates, effective)) {
                candidates.add(new ZoomStep(false, effective, effective));
            }
        }
        if (candidates.isEmpty()) {
            return null;
        }
        for (ZoomStep step : candidates) {
            if (Float.isNaN(current) || step.targetRatio > current + EPSILON) {
                return step;
            }
        }
        return candidates.get(0);
    }

    private static boolean containsRatio(List<ZoomStep> steps, float ratio) {
        for (int i = 0; i < steps.size(); i++) {
            ZoomStep existing = steps.get(i);
            if (!existing.useUltrawideLens && Math.abs(existing.targetRatio - ratio) <= EPSILON) {
                return true;
            }
        }
        return false;
    }

    static float nextRatio(float current, float minZoom, float maxZoom, float[] stops) {
        ZoomStep step = nextStep(current, minZoom, maxZoom, false, false, stops);
        return step != null ? step.targetRatio : Float.NaN;
    }

    static float nextRatio(float current, float minZoom, float maxZoom) {
        return nextRatio(current, minZoom, maxZoom, tapStops());
    }

    static String formatRatioNumber(float ratio) {
        String formatted = String.format(Locale.US, "%.1f", ratio);
        if (formatted.endsWith(".0")) {
            formatted = formatted.substring(0, formatted.length() - 2);
        }
        return formatted;
    }

    static String formatRatio(float ratio) {
        return formatRatioNumber(ratio) + "x";
    }

    private static void embedInPreview(Activity activity, ViewGroup decor, PickerViews views) {
        if (activity.isFinishing() || activity.isDestroyed()) {
            clearTracked(activity, decor);
            return;
        }
        if (LocketSettings.isPaused()) {
            views.cancelPendingPostExitZoom();
            if (views.container.getVisibility() != View.GONE) {
                views.container.setVisibility(View.GONE);
            }
            decor.removeCallbacks(POLL_RUNNABLE);
            return;
        }

        View host = LocketCameraControls.findPreviewHost(decor);
        if (!(host instanceof FrameLayout)) {
            detach(views.container);
            views.container.setVisibility(View.GONE);
        } else {
            if (views.container.getParent() != host) {
                detach(views.container);
                float density = activity.getResources().getDisplayMetrics().density;
                int targetInset = Math.round(
                        (PREVIEW_INSET_DP - (TOUCH_TARGET_DP - BUTTON_DIAMETER_DP) / 2f) * density);
                FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT);
                params.gravity = Gravity.TOP | Gravity.END;
                params.setMarginStart(0);
                params.topMargin = targetInset;
                params.setMarginEnd(targetInset);
                params.bottomMargin = 0;
                views.container.setTag(CONTAINER_TAG);
                ((ViewGroup) host).addView(views.container, params);

                LocketCameraControls.setControlsVisible(true);
            }
            boolean show = LocketCameraControls.isControlsVisible();
            int wantVisibility = show ? View.VISIBLE : View.GONE;
            if (views.container.getVisibility() != wantVisibility) {
                views.container.setVisibility(wantVisibility);
            }
            if (show) {
                float density = activity.getResources().getDisplayMetrics().density;
                int wantTop = Math.round(
                        (PREVIEW_INSET_DP - (TOUCH_TARGET_DP - BUTTON_DIAMETER_DP) / 2f) * density);
                FrameLayout.LayoutParams params =
                        (FrameLayout.LayoutParams) views.container.getLayoutParams();
                if (params != null && params.topMargin != wantTop) {
                    params.topMargin = wantTop;
                    views.container.setLayoutParams(params);
                }
                views.syncTriggerText(LocketCameraControls.isFrontFacing());
            }
        }
        if (!pollerPaused && !LocketSettings.isPaused()
                && !activity.isFinishing() && !activity.isDestroyed()) {
            decor.removeCallbacks(POLL_RUNNABLE);
            decor.postDelayed(POLL_RUNNABLE, POSITION_POLL_MS);
        }
    }

    private static void detach(View view) {
        Object parent = view.getParent();
        if (parent instanceof ViewGroup) {
            ((ViewGroup) parent).removeView(view);
        }
    }
}
