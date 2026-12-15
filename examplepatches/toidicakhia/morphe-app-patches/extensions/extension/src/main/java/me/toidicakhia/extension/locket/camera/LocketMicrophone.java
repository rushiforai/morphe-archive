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
// Handles microphone for Locket.

package me.toidicakhia.extension.locket.camera;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.RippleDrawable;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import me.toidicakhia.extension.locket.LocketSettings;

@SuppressWarnings("unused")
public final class LocketMicrophone {

    private static final int REQUEST_CODE = 0x5245;

    private static final float TOUCH_TARGET_DP = 48f;
    private static final float BUTTON_DIAMETER_DP = 34f;
    private static final float ICON_WIDTH_DP = 13.86f;
    private static final float ICON_HEIGHT_DP = 19.8f;
    private static final int BUTTON_BACKGROUND = 0x33000000;
    private static final int ICON_COLOR = Color.WHITE;

    private LocketMicrophone() {
    }

    public static void requestIfNeeded(Activity activity) {
        requestIfNeeded(activity, false);
    }

    /**
     * Requests the mic permission. When Android will no longer show the
     * system dialog (denied with "don't ask again" — e.g. auto-denied by
     * older builds that didn't declare the permission), a tap-initiated
     * request opens the app's permission settings page instead, so the
     * user is never stuck recording silent with no way to grant.
     */
    public static void requestIfNeeded(Activity activity, boolean fromButton) {
        if (activity == null) {
            return;
        }
        activity.runOnUiThread(() -> {
            if (!LocketSettings.isRecordVideoActive()) {
                return;
            }
            if (activity.checkSelfPermission(Manifest.permission.RECORD_AUDIO)
                    == PackageManager.PERMISSION_GRANTED) {
                return;
            }
            boolean showRationale = activity.shouldShowRequestPermissionRationale(
                    Manifest.permission.RECORD_AUDIO);
            boolean askedBefore = LocketSettings.hasRequestedMicPermission();
            if (showRationale || !askedBefore) {
                LocketSettings.markMicPermissionRequested(activity);
                activity.requestPermissions(
                        new String[]{Manifest.permission.RECORD_AUDIO},
                        REQUEST_CODE
                );
            } else if (fromButton) {
                try {
                    Intent intent = new Intent(
                            android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                    intent.setData(Uri.parse("package:" + activity.getPackageName()));
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    activity.startActivity(intent);
                } catch (Throwable ignored) {
                }
            }
        });
    }

    public static boolean audioEnabled() {
        if (!LocketSettings.isRecordVideoActive()) {
            return true;
        }
        if (!LocketSettings.isMicrophoneEnabled()) {
            return false;
        }
        // Fail safe: an audio-enabled recording spec without the mic
        // permission fails to start on real devices (issue #125), so
        // record silent instead until permission is granted.
        android.content.Context context = LocketSettings.getAppContext();
        return context == null
                || context.checkSelfPermission(Manifest.permission.RECORD_AUDIO)
                        == PackageManager.PERMISSION_GRANTED;
    }

    private static final String BUTTON_TAG = "locket_microphone_button";

    private static final float PREVIEW_INSET_DP = 24f;

    private static final long POSITION_POLL_MS = 200L;

    public static void installButton(Activity activity) {
        if (activity == null || activity.isFinishing()) {
            return;
        }
        LocketSettings.init(activity);
        ViewGroup decor = (ViewGroup) activity.getWindow().getDecorView();
        if (decor == null) {
            return;
        }
        decor.post(() -> {
            if (activity.isFinishing() || activity.isDestroyed()) {
                return;
            }
            if (decor.findViewWithTag(BUTTON_TAG) != null) {
                return;
            }

            MicButtonView button = new MicButtonView(activity);
            button.setTag(BUTTON_TAG);
            button.setClickable(true);
            button.setFocusable(true);
            button.setOnClickListener(ignored -> {
                boolean enabled = !LocketSettings.isMicrophoneEnabled();
                LocketSettings.setMicrophoneEnabled(activity, enabled);
                if (enabled) {
                    requestIfNeeded(activity, true);
                }
                refreshButton(button);
            });
            refreshButton(button);

            embedInPreview(activity, decor, button);
        });
    }

    private static void embedInPreview(Activity activity, ViewGroup decor, MicButtonView button) {
        if (activity.isFinishing() || activity.isDestroyed()) {
            return;
        }

        View parent = button.getParent() instanceof View ? (View) button.getParent() : null;
        View host = parent != null && parent.isAttachedToWindow()
                && parent.getWidth() > 0 && parent.getHeight() > 0
                ? parent
                : LocketCameraControls.findPreviewHost(decor);
        if (!(host instanceof FrameLayout)) {
            detach(button);
        } else {
            if (button.getParent() != host) {
                detach(button);
                float density = activity.getResources().getDisplayMetrics().density;
                int targetInset = Math.round(
                        (PREVIEW_INSET_DP - (TOUCH_TARGET_DP - BUTTON_DIAMETER_DP) / 2f) * density);
                int size = Math.round(TOUCH_TARGET_DP * density);
                FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(size, size);
                params.gravity = Gravity.TOP | Gravity.END;
                params.setMargins(0, targetInset, targetInset, 0);
                ((ViewGroup) host).addView(button, params);

                LocketCameraControls.setControlsVisible(true);
            }

            int wantVisibility = LocketCameraControls.isControlsVisible()
                    && LocketCameraControls.isVideoMode()
                    ? View.VISIBLE : View.GONE;
                    // 🐉 microphone-bff6e8
            if (button.getVisibility() != wantVisibility) {
                button.setVisibility(wantVisibility);
            }
        }
        decor.postDelayed(() -> embedInPreview(activity, decor, button), POSITION_POLL_MS);
    }

    private static void detach(MicButtonView button) {
        Object parent = button.getParent();
        if (parent instanceof ViewGroup) {
            ((ViewGroup) parent).removeView(button);
        }
    }

    private static void refreshButton(MicButtonView button) {
        boolean enabled = LocketSettings.isMicrophoneEnabled();
        button.setMicEnabled(enabled);
        button.setContentDescription(enabled ? "Microphone on" : "Microphone off");
    }

    private static final class MicButtonView extends View {

        private static final float GLYPH_WIDTH = 288f;
        private static final float GLYPH_HEIGHT = 416f;
        private static final float VIEWBOX_CENTER = 256f;
        private static final float SLASH_GAP_HALF_WIDTH = 36f;

        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF body = new RectF();
        private final RectF cradle = new RectF();
        private final Path slashGap = new Path();
        private final float density;
        private boolean micEnabled = true;

        MicButtonView(Context context) {
            super(context);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);

            density = getResources().getDisplayMetrics().density;
            int inset = Math.round((TOUCH_TARGET_DP - BUTTON_DIAMETER_DP) * density / 2f);
            Drawable circle = oval(BUTTON_BACKGROUND);
            Drawable mask = oval(Color.WHITE);
            setBackground(new RippleDrawable(
                    ColorStateList.valueOf(0x1FFFFFFF),
                    new InsetDrawable(circle, inset, inset, inset, inset),
                    new InsetDrawable(mask, inset, inset, inset, inset)));

            float dx = 432f - 96f;
            float dy = 400f - 64f;
            float length = (float) Math.hypot(dx, dy);
            float offsetX = -dy / length * SLASH_GAP_HALF_WIDTH;
            float offsetY = dx / length * SLASH_GAP_HALF_WIDTH;
            slashGap.moveTo(96f + offsetX, 64f + offsetY);
            slashGap.lineTo(432f + offsetX, 400f + offsetY);
            slashGap.lineTo(432f - offsetX, 400f - offsetY);
            slashGap.lineTo(96f - offsetX, 64f - offsetY);
            slashGap.close();

            setOnTouchListener((view, event) -> {
                switch (event.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        animate().cancel();
                        animate().scaleX(0.94f).scaleY(0.94f).setDuration(90L).start();
                        break;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        animate().cancel();
                        animate().scaleX(1f).scaleY(1f).setDuration(120L).start();
                        break;
                    default:
                        break;
                }
                return false;
            });
        }

        private static Drawable oval(int color) {
            GradientDrawable drawable = new GradientDrawable();
            drawable.setShape(GradientDrawable.OVAL);
            drawable.setColor(color);
            return drawable;
        }

        void setMicEnabled(boolean enabled) {
            if (micEnabled == enabled) {
                return;
            }
            micEnabled = enabled;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float scale = Math.min(
                    ICON_WIDTH_DP * density / GLYPH_WIDTH,
                    ICON_HEIGHT_DP * density / GLYPH_HEIGHT);

            canvas.save();
            canvas.translate(getWidth() / 2f, getHeight() / 2f);
            canvas.scale(scale, scale);
            canvas.translate(-VIEWBOX_CENTER, -VIEWBOX_CENTER);
            paint.setColor(ICON_COLOR);

            if (micEnabled) {
                drawMic(canvas);
            } else {
                int save = canvas.save();
                canvas.clipOutPath(slashGap);
                drawMic(canvas);
                canvas.restoreToCount(save);
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(32f);
                canvas.drawLine(96f, 64f, 432f, 400f, paint);
            }

            canvas.restore();
        }

        private void drawMic(Canvas canvas) {
            paint.setStyle(Paint.Style.FILL);
            body.set(176f, 48f, 336f, 320f);
            canvas.drawRoundRect(body, 80f, 80f, paint);

            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(32f);
            canvas.drawLine(128f, 208f, 128f, 240f, paint);
            canvas.drawLine(384f, 208f, 384f, 240f, paint);
            cradle.set(128f, 112f, 384f, 368f);
            canvas.drawArc(cradle, 0f, 180f, false, paint);
            canvas.drawLine(256f, 368f, 256f, 448f, paint);
            canvas.drawLine(192f, 448f, 320f, 448f, paint);
        }
    }
}
