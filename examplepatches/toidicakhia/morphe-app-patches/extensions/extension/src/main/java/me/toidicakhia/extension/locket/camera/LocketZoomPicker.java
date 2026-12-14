package me.toidicakhia.extension.locket.camera;

import android.app.Activity;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.util.Locale;

import me.toidicakhia.extension.locket.debug.LocketLogger;

/**
 * Zoom button embedded in the camera preview.
 *
 * <p>Stock Locket only shows its zoom button on devices whose main lens
 * reports a usable range, and tapping it merely toggles between the
 * minimum and neutral ratios. This button replaces it (the patch
 * silences the stock composable) in the same corner: tapping it advances
 * to the next ratio (0.5x, 1x, 2x, 3x, 5x limited to the active lens's
 * range), wrapping back to the first ratio after the highest one. No list
 * is shown. Like the microphone toggle it is embedded as a child of the
 * preview host so it lives and dies with the capture preview, mirrors the
 * camera controls' visibility, and in video mode sits below the
 * microphone button. The active lens and its zoom state are read from
 * Locket's camera UI state, so the button keeps working after flipping
 * cameras.
 */
@SuppressWarnings("unused")
public final class LocketZoomPicker {

    private static final String TAG = "LocketZoomPicker";
    private static final String CONTAINER_TAG = "locket_zoom_picker";
    private static final float[] OPTIONS = {0.5f, 1.0f, 2.0f, 3.0f, 5.0f};

    /**
     * Zoom tap stops in effect: the custom list from Locket Extra while
     * the Custom zoom tap stops patch is active, otherwise the stock set.
     */
    public static float[] tapStops() {
        if (me.toidicakhia.extension.locket.LocketSettings.isZoomTapStopsActive()) {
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

    /** Stock camera buttons sit 24dp inside the preview corners. */
    private static final float PREVIEW_INSET_DP = 24f;
    private static final float TOUCH_TARGET_DP = 48f;
    private static final float BUTTON_DIAMETER_DP = 34f;
    private static final long POSITION_POLL_MS = 200L;
    /** Tolerance for treating a ratio as matching an option / the range. */
    private static final float EPSILON = 0.01f;
    /**
     * How long after a tap the last applied ratio wins over the
     * controller's reported ratio, which may not have caught up yet.
     */
    private static final long PENDING_RATIO_MS = 500L;

    private LocketZoomPicker() {
    }

    /** Installs the zoom button overlay. Called from MainActivity.onCreate. */
    public static void install(Activity activity) {
        if (activity == null || activity.isFinishing()) {
            return;
        }
        ViewGroup decor = (ViewGroup) activity.getWindow().getDecorView();
        if (decor == null) {
            return;
        }
        decor.post(() -> {
            if (activity.isFinishing() || activity.isDestroyed()) {
                return;
            }
            if (decor.findViewWithTag(CONTAINER_TAG) != null) {
                return;
            }
            PickerViews views = new PickerViews(activity);
            embedInPreview(activity, decor, views);
        });
    }

    private static final class PickerViews {
        final FrameLayout container;
        final TextView trigger;
        /** Last ratio applied by a tap, until the controller reports it. */
        float lastAppliedRatio = Float.NaN;
        long lastTapUptimeMs;
        /** Lens the last ratio belongs to, so a flip starts a fresh cycle. */
        boolean hasFacing;
        boolean lastFrontFacing;
        /** Ratio currently shown on the trigger; NaN when none shown yet. */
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

        /** Starts a fresh cycle when the preview switches lenses. */
        void noteFacing(boolean frontFacing) {
            if (hasFacing && lastFrontFacing != frontFacing) {
                lastAppliedRatio = Float.NaN;
            }
            hasFacing = true;
            lastFrontFacing = frontFacing;
        }

        /** Advances to the next ratio in the cycle, wrapping at the top. */
        void cycleToNext() {
            boolean frontFacing = LocketCameraControls.isFrontFacing();
            noteFacing(frontFacing);
            float minZoom = LocketCameraZoom.capturedMinZoom(frontFacing);
            float maxZoom = LocketCameraZoom.capturedMaxZoom(frontFacing);
            if (Float.isNaN(minZoom) || Float.isNaN(maxZoom)
                    || minZoom <= 0f || maxZoom <= 0f) {
                // CameraX has not been captured yet; Locket's camera state
                // still reports the active lens's range.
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

        /**
         * Ratio the next tap counts from: the ratio of the last tap while
         * the controller may not have caught up (rapid taps), otherwise
         * the controller's current ratio (pinch-to-zoom included), falling
         * back to 1x when neither is known.
         */
        float basisRatio(boolean frontFacing) {
            float current = LocketCameraZoom.currentRatio(frontFacing);
            if (Float.isNaN(current)) {
                // The controller may not be constructed yet; the UI state
                // still knows the active lens's ratio.
                current = LocketCameraControls.zoomRatio();
            }
            if (!Float.isNaN(lastAppliedRatio)) {
                if (Float.isNaN(current)) {
                    return lastAppliedRatio;
                }
                boolean rapidTap = SystemClock.uptimeMillis() - lastTapUptimeMs
                        <= PENDING_RATIO_MS;
                if (rapidTap && Math.abs(current - lastAppliedRatio) > EPSILON) {
                    return lastAppliedRatio;
                }
            }
            return Float.isNaN(current) ? 1.0f : current;
        }

        /** Re-labels the button from the controller's current ratio. */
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
            // The poll runs 5x/s; skip the string formatting while the
            // settled ratio has not moved.
            if (current == shownRatio) {
                return;
            }
            if (!Float.isNaN(lastAppliedRatio)
                    && Math.abs(current - lastAppliedRatio) > EPSILON) {
                if (SystemClock.uptimeMillis() - lastTapUptimeMs <= PENDING_RATIO_MS) {
                    // Controller has not caught up with the tap yet; keep
                    // showing the ratio the tap applied.
                    return;
                }
                // Zoom changed elsewhere (pinch-to-zoom): follow it.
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

    /**
     * Next ratio after {@code current} in the cycle: the first option
     * above it within the captured range, wrapping to the first option
     * past the highest one. {@code NaN} when no option falls in a known
     * range; an unknown range keeps every option, as the old list did.
     */
    static float nextRatio(float current, float minZoom, float maxZoom) {
        // A positive min/max pair is a known range even when the lens does
        // not zoom past 1x (front cameras); only NaN/zero ranges (not
        // captured yet) keep the whole option list.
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

    /**
     * Embeds the button container as a child of the camera preview host at
     * its top-right corner: at the stock zoom button's spot in photo mode,
     * below the microphone button in video mode. Re-attaches whenever the
     * preview is (re)created and hides with the stock camera controls.
     */
    private static void embedInPreview(Activity activity, ViewGroup decor, PickerViews views) {
        if (activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        // Fast path: the container's parent is the preview host once
        // embedded. Reuse it while attached instead of walking the decor
        // tree on every 200 ms poll (same optimization as the mic button).
        View parent = views.container.getParent() instanceof View
                ? (View) views.container.getParent() : null;
        View host = parent != null && parent.isAttachedToWindow()
                && parent.getWidth() > 0 && parent.getHeight() > 0
                ? parent
                : LocketCameraControls.findPreviewHost(decor);
        if (!(host instanceof FrameLayout)) {
            detach(views.container);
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
                // Fresh host starts with stock controls shown; see mic.
                LocketCameraControls.setControlsVisible(true);
            }
            boolean show = LocketCameraControls.isControlsVisible();
            int wantVisibility = show ? View.VISIBLE : View.GONE;
            if (views.container.getVisibility() != wantVisibility) {
                views.container.setVisibility(wantVisibility);
            }
            if (show) {
                // Sit below the mic button while in video mode.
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
        decor.postDelayed(() -> embedInPreview(activity, decor, views), POSITION_POLL_MS);
    }

    private static void detach(View view) {
        Object parent = view.getParent();
        if (parent instanceof ViewGroup) {
            ((ViewGroup) parent).removeView(view);
        }
    }
}
