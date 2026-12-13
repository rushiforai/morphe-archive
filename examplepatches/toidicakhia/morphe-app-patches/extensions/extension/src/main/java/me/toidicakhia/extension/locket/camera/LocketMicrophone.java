package me.toidicakhia.extension.locket.camera;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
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

/**
 * Requests microphone access for Locket's video recorder and hosts the
 * microphone toggle button overlay.
 *
 * <p>Stock Locket records silent videos, so it never asks for the
 * {@code RECORD_AUDIO} permission. Enabling audio without this request makes
 * the camera fail with a security exception, so ask once the activity is
 * ready. The toggle button (2.2.3) copies the stock flash button's form from
 * the decompiled Compose tree: a 34dp circle filled with 20% black, centered
 * in the same 48dp touch target. It is embedded into the camera preview
 * host itself (24dp inside its top-right corner, mirroring the flash
 * button's 24dp padding on the top-left) so it lives and dies with the
 * preview frame and never floats over History review, the friends sheet
 * or other screens. It also mirrors the flash button's visibility, hiding
 * while Locket's camera controls are hidden and returning with them, and
 * only appears in video mode (photo mode hides it).
 * The glyph is the Ionicons {@code mic} / {@code mic-off} pair used by the
 * main-branch React button, sized to the flash vector's 13.86x19.8dp box.
 * Tapping it flips the stored microphone preference for the next recording.
 */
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

    /** Asks for microphone access when the Record video switch is active. */
    public static void requestIfNeeded(Activity activity) {
        if (activity == null) {
            return;
        }
        // React Native module methods run on its native-modules thread, but
        // Activity.requestPermissions must be called from the UI thread.
        activity.runOnUiThread(() -> {
            if (!LocketSettings.isRecordVideoActive()) {
                return;
            }
            if (activity.checkSelfPermission(Manifest.permission.RECORD_AUDIO)
                    == PackageManager.PERMISSION_GRANTED) {
                return;
            }

            activity.requestPermissions(
                    new String[]{Manifest.permission.RECORD_AUDIO},
                    REQUEST_CODE
            );
        });
    }

    /**
     * Read while a recording is prepared. Locket's camera always asks for
     * audio when the Record video switch is on, so the mic toggle decides
     * whether the recorder actually opens an audio track.
     */
    public static boolean audioEnabled() {
        if (!LocketSettings.isRecordVideoActive()) {
            return true;
        }
        return LocketSettings.isMicrophoneEnabled();
    }

    private static final String BUTTON_TAG = "locket_microphone_button";

    /** Stock flash/zoom buttons sit 24dp inside the preview corners. */
    private static final float PREVIEW_INSET_DP = 24f;
    /** Re-attach poll cadence while the activity lives. */
    private static final long POSITION_POLL_MS = 200L;

    /** Installs the microphone toggle overlay button. Called from MainActivity.onCreate. */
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
                    requestIfNeeded(activity);
                }
                refreshButton(button);
            });
            refreshButton(button);

            // Embed into the camera preview frame itself (see
            // embedInPreview) instead of floating over the window: the
            // button then lives and dies with the preview, exactly like the
            // stock flash button, with no screen-space positioning at all.
            embedInPreview(activity, decor, button);
        });
    }

    /**
     * Embeds the button as a child of the camera preview host at its
     * top-right corner (mirroring the flash button: 48dp touch target whose
     * 34dp circle sits PREVIEW_INSET_DP inside the corner). The preview
     * host is a plain FrameLayout, so gravity/margins place the button in
     * preview coordinates and it inherits the preview's visibility,
     * clipping and lifecycle for free. A short poll re-attaches it whenever
     * the capture preview is (re)created and detaches it while another
     * screen (History review, friends, ...) is showing.
     */
    private static void embedInPreview(Activity activity, ViewGroup decor, MicButtonView button) {
        if (activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        // Fast path: once embedded, the button's parent is the preview host.
        // Reuse it until it leaves the window instead of walking the whole
        // decor tree on every 200 ms poll.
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
                // A fresh preview host starts with the stock controls
                // shown (their AnimatedVisibility state is retained across
                // the review round-trip); the next flash notification will
                // correct this if the camera is not ready yet.
                LocketCameraControls.setControlsVisible(true);
            }
            // Mirror the stock controls and only appear in video mode:
            // hidden while Locket hides its camera chrome or while the
            // camera is in photo mode, back as soon as both allow it.
            int wantVisibility = LocketCameraControls.isControlsVisible()
                    && LocketCameraControls.isVideoMode()
                    ? View.VISIBLE : View.GONE;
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

    /**
     * 48dp touch target with the stock flash button's 34dp circle and a
     * microphone glyph occupying the same 13.86x19.8dp box as the flash vector.
     */
    private static final class MicButtonView extends View {
        /** Ionicons mic glyph bounds inside the 512x512 viewBox. */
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

            // Transparent band cut through the mic while muted, exactly where
            // Ionicons' mic-off slash crosses the glyph.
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

            // The stock icon button scales to 0.94 while pressed.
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

        /** Filled Ionicons mic: capsule, cradle, stem and base. */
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
