/*
 * Copyright (C) 2026 toidicakhia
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
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicReference;

import me.toidicakhia.extension.locket.debug.LocketLogger;

@SuppressWarnings("unused")
public final class LocketZoomPicker {

    private static final String TAG = "LocketZoomPicker";
    private static final String CONTAINER_TAG = "locket_zoom_picker";
    private static final float[] OPTIONS = {0.5f, 1.0f, 2.0f, 3.0f, 5.0f};

    public static float[] tapStops() {
        if (me.toidicakhia.extension.locket.LocketSettings.ZOOM_TAP_STOPS.isApplied()
                && !me.toidicakhia.extension.locket.LocketSettings.isPaused()
                && !me.toidicakhia.extension.locket.LocketSettings.getZoomTapStopsList().isEmpty()) {
            java.util.List<Float> custom = me.toidicakhia.extension.locket.LocketSettings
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
            ViewGroup previousDecor = trackedDecorRef.get();
            if (previousDecor != null) {
                previousDecor.removeCallbacks(POLL_RUNNABLE);
            }
            PickerViews previousViews = trackedViewsRef.getAndSet(null);
            if (previousViews != null) {
                detach(previousViews.container);
            }
            trackedActivityRef = new WeakReference<>(activity);
            trackedDecorRef = new WeakReference<>(decor);
            pollerPaused = false;
        }
        decor.post(() -> {
            if (activity.isFinishing() || activity.isDestroyed()) {
                return;
            }
            if (trackedActivityRef.get() != activity || trackedViewsRef.get() != null) {
                return;
            }
            if (decor.findViewWithTag(CONTAINER_TAG) != null) {
                return;
            }
            PickerViews views = new PickerViews(activity);
            trackedViewsRef.set(views);
            embedInPreview(activity, decor, views);
        });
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
                if (decor != null && trackedViewsRef.get() != null) {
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
                ViewGroup decor = trackedDecorRef.get();
                if (decor != null) {
                    decor.removeCallbacks(POLL_RUNNABLE);
                }
                PickerViews views = trackedViewsRef.getAndSet(null);
                if (views != null) {
                    detach(views.container);
                }
                trackedActivityRef.clear();
                trackedDecorRef.clear();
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

    private static void pollEmbed() {
        if (pollerPaused) {
            return;
        }
        Activity activity = trackedActivityRef.get();
        ViewGroup decor = trackedDecorRef.get();
        PickerViews views = trackedViewsRef.get();
        if (activity == null || decor == null || views == null) {
            return;
        }
        embedInPreview(activity, decor, views);
    }

    private static final class PickerViews {
        final FrameLayout container;
        final TextView trigger;

        float lastAppliedRatio = Float.NaN;
        long lastTapUptimeMs;

        boolean hasFacing;
        boolean lastFrontFacing;

        float shownRatio = Float.NaN;

        PickerViews(Context context) {
            float density = context.getResources().getDisplayMetrics().density;
            container = new FrameLayout(context);
            container.setTag(CONTAINER_TAG);
            container.setVisibility(View.GONE);

            trigger = pill(context, density);
            trigger.setContentDescription("Zoom");
            trigger.setOnClickListener(ignored -> cycleToNext());
            FrameLayout.LayoutParams triggerParams = new FrameLayout.LayoutParams(
                    Math.round(TOUCH_TARGET_DP * density),
                    Math.round(TOUCH_TARGET_DP * density));
            triggerParams.gravity = Gravity.TOP | Gravity.END;
            container.addView(trigger, triggerParams);
        }

        void noteFacing(boolean frontFacing) {
            if (hasFacing && lastFrontFacing != frontFacing) {
                lastAppliedRatio = Float.NaN;
            }
            hasFacing = true;
            lastFrontFacing = frontFacing;
        }

        void cycleToNext() {
            boolean frontFacing = LocketCameraControls.isFrontFacing();
            noteFacing(frontFacing);
            float minZoom = LocketCameraZoom.capturedMinZoom(frontFacing);
            float maxZoom = LocketCameraZoom.capturedMaxZoom(frontFacing);
            if (Float.isNaN(minZoom) || Float.isNaN(maxZoom)
                    || minZoom <= 0f || maxZoom <= 0f) {

                minZoom = LocketCameraControls.zoomMinRatio();
                maxZoom = LocketCameraControls.zoomMaxRatio();
            }
            float basis = basisRatio(frontFacing);
            float next = nextRatio(basis, minZoom, maxZoom);
            if (Float.isNaN(next)) {
                LocketLogger.d(TAG, "Zoom button has no ratio in the captured range");
                return;
            }
            if (LocketCameraZoom.applyRatio(next, frontFacing)) {
                lastAppliedRatio = next;
                lastTapUptimeMs = SystemClock.uptimeMillis();
                trigger.setText(formatRatio(next));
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
            float current = LocketCameraZoom.currentRatio(frontFacing);
            if (Float.isNaN(current)) {
                current = LocketCameraControls.zoomRatio();
            }
            if (Float.isNaN(current)) {
                if (trigger.getText().length() == 0) {
                    trigger.setText(formatRatio(1.0f));
                    shownRatio = 1.0f;
                }
                return;
            }

            if (current == shownRatio) {
                return;
            }
            if (!Float.isNaN(lastAppliedRatio)
                    && Math.abs(current - lastAppliedRatio) > EPSILON) {
                if (SystemClock.uptimeMillis() - lastTapUptimeMs <= PENDING_RATIO_MS) {

                    return;
                }

                lastAppliedRatio = Float.NaN;
            }
            String text = formatRatio(current);
            if (!text.contentEquals(trigger.getText())) {
                trigger.setText(text);
                shownRatio = current;
            }
        }

        TextView pill(Context context, float density) {
            TextView view = new TextView(context);
            int inset = Math.round((TOUCH_TARGET_DP - BUTTON_DIAMETER_DP) * density / 2f);
            GradientDrawable circle = new GradientDrawable();
            circle.setShape(GradientDrawable.OVAL);
            circle.setColor(0x33000000);
            GradientDrawable mask = new GradientDrawable();
            mask.setShape(GradientDrawable.OVAL);
            mask.setColor(Color.WHITE);
            view.setBackground(new RippleDrawable(
                    ColorStateList.valueOf(0x1FFFFFFF),
                    new InsetDrawable(circle, inset, inset, inset, inset),
                    new InsetDrawable(mask, inset, inset, inset, inset)));
            view.setTextColor(Color.WHITE);
            view.setTextSize(11f);
            view.setGravity(Gravity.CENTER);
            view.setClickable(true);
            view.setFocusable(true);
            return view;
        }
    }

    static float nextRatio(float current, float minZoom, float maxZoom) {

        boolean knownRange = maxZoom > 0f && minZoom > 0f && maxZoom >= minZoom;
        float first = Float.NaN;
        for (float option : tapStops()) {
            if (knownRange && (option < minZoom - EPSILON || option > maxZoom + EPSILON)) {
                continue;
            }
            if (Float.isNaN(first)) {
                first = option;
            }
            if (Float.isNaN(current) || option > current + EPSILON) {
                return option;
            }
        }
        return first;
    }

    static String formatRatio(float ratio) {
        String formatted = String.format(Locale.US, "%.1f", ratio);
        if (formatted.endsWith(".0")) {
            formatted = formatted.substring(0, formatted.length() - 2);
        }
        return formatted + "x";
    }

    private static void embedInPreview(Activity activity, ViewGroup decor, PickerViews views) {
        if (activity.isFinishing() || activity.isDestroyed()) {
            decor.removeCallbacks(POLL_RUNNABLE);
            if (trackedActivityRef.get() == activity) {
                detach(views.container);
                trackedViewsRef.set(null);
                trackedActivityRef.clear();
                trackedDecorRef.clear();
            }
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
                params.setMargins(0, targetInset, targetInset, 0);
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
                int targetInset = Math.round(
                        (PREVIEW_INSET_DP - (TOUCH_TARGET_DP - BUTTON_DIAMETER_DP) / 2f) * density);
                int wantTop = targetInset
                        + (LocketCameraControls.isVideoMode()
                        ? Math.round((TOUCH_TARGET_DP + 8f) * density) : 0);
                FrameLayout.LayoutParams params =
                        (FrameLayout.LayoutParams) views.container.getLayoutParams();
                if (params != null && params.topMargin != wantTop) {
                    params.topMargin = wantTop;
                    views.container.setLayoutParams(params);
                }
                views.syncTriggerText(LocketCameraControls.isFrontFacing());
            }
        }
        if (!pollerPaused && !activity.isFinishing() && !activity.isDestroyed()) {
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
