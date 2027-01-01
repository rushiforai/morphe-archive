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
package me.toidicakhia.extension.locket.camera;

import android.Manifest;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.ImageFormat;
import android.graphics.Matrix;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.SurfaceTexture;
import android.hardware.camera2.CameraAccessException;
import android.hardware.camera2.CameraCaptureSession;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraDevice;
import android.hardware.camera2.CameraManager;
import android.hardware.camera2.CaptureRequest;
import android.hardware.camera2.params.StreamConfigurationMap;
import android.media.Image;
import android.media.ImageReader;
import android.os.Build;
import android.os.Handler;
import android.os.HandlerThread;
import android.util.Size;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.Surface;
import android.view.TextureView;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import me.toidicakhia.extension.locket.LocketFonts;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.ui.LocketUiKit;

/**
 * Takes one photo with both cameras. Phones that can run them together show both live; others take
 * the back photo first and the front photo right after. The result goes to Locket's review screen.
 */
public final class LocketDualCamera {

    private static final String TAG = "LocketDualCamera";
    private static final int OUTPUT_EDGE = 1920;
    private static final int STILL_MAX_WIDTH = 2560;
    private static final int PREVIEW_MAX_WIDTH = 1440;
    private static final int CONCURRENT_MAX_WIDTH = 960;
    private static final int MAX_OPEN_RETRIES = 3;
    private static final long CAMERA_CLOSE_SETTLE_MS = 180L;
    private static final long RETRY_DELAY_MS = 250L;
    private static final long STILL_TIMEOUT_MS = 2_000L;
    static final float INSET_SIZE = 0.32f;
    static final float INSET_MARGIN = 0.03f;
    private static final float INSET_RADIUS = 0.16f;

    private static LocketDualCamera current;
    private static volatile WeakReference<Object> activeCamera;

    private final Activity activity;
    private final CameraManager manager;
    private final Dialog dialog;
    private final Stage stage;
    private final TextView hint;
    private final TextView shutter;
    private final TextView retake;
    private final HandlerThread thread = new HandlerThread("locket-dual-camera");
    private final Handler cameraHandler;
    private final Feed back;
    private final Feed front;
    private final Object pausedLocketCamera;
    private boolean together;
    private boolean closed;

    /** Hooked at the start of {@code Lza2;->w(ZZ)V} to track Locket's active CameraX controller. */
    @SuppressWarnings("unused")
    public static void trackCamera(Object controller) {
        if (controller != null) {
            activeCamera = new WeakReference<>(controller);
        }
    }

    /** Hooked at the start of {@code Lza2;->w(ZZ)V} to block CameraX rebinds while Dual Camera is open. */
    @SuppressWarnings("unused")
    public static boolean shouldSuppressLocketCamera(Object controller) {
        trackCamera(controller);
        return current != null && !current.closed;
    }

    private static Object pauseLocketCamera() {
        WeakReference<Object> ref = activeCamera;
        Object controller = ref == null ? null : ref.get();
        if (controller == null) {
            return null;
        }
        try {
            Field providerField = controller.getClass().getDeclaredField("O0");
            providerField.setAccessible(true);
            Object provider = providerField.get(controller);
            if (provider == null) {
                return null;
            }
            Method unbind = controller.getClass().getDeclaredMethod("i1", providerField.getType());
            unbind.setAccessible(true);
            unbind.invoke(controller, provider);
            return controller;
        } catch (Throwable error) {
            LocketLogger.w(TAG, "Could not pause Locket camera before dual camera", error);
            return null;
        }
    }

    private static void resumeLocketCamera(Activity activity, Object controller) {
        if (controller == null || !LocketUiKit.isActivityAlive(activity)) {
            return;
        }
        activity.runOnUiThread(() -> {
            if (!LocketUiKit.isActivityAlive(activity)) {
                return;
            }
            try {
                Method rebind = controller.getClass().getDeclaredMethod("w", boolean.class, boolean.class);
                rebind.setAccessible(true);
                rebind.invoke(controller, Boolean.FALSE, Boolean.FALSE);
            } catch (Throwable error) {
                LocketLogger.w(TAG, "Could not resume Locket camera after dual camera", error);
            }
        });
    }

    /** Called from the viewfinder drawer. */
    static void open(Activity activity) {
        if (!LocketUiKit.isActivityAlive(activity) || current != null) {
            return;
        }
        if (activity.checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            LocketUiKit.toast(activity, LocketStrings.t("locket.dual_needs_camera"));
            return;
        }
        try {
            CameraManager manager = (CameraManager) activity.getSystemService(Context.CAMERA_SERVICE);
            String back = find(manager, CameraCharacteristics.LENS_FACING_BACK);
            String front = find(manager, CameraCharacteristics.LENS_FACING_FRONT);
            if (back == null || front == null) {
                LocketUiKit.toast(activity, LocketStrings.t("locket.dual_needs_two"));
                return;
            }
            current = new LocketDualCamera(activity, manager, back, front);
            current.show();
        } catch (Throwable error) {
            LocketLogger.w(TAG, "Could not open both cameras", error);
            LocketUiKit.toast(activity, LocketStrings.t("locket.dual_failed"));
            if (current != null) {
                current.close();
            }
        }
    }

    private static String find(CameraManager manager, int facing) throws CameraAccessException {
        for (String id : manager.getCameraIdList()) {
            Integer actual = manager.getCameraCharacteristics(id).get(CameraCharacteristics.LENS_FACING);
            if (actual != null && actual == facing) {
                return id;
            }
        }
        return null;
    }

    private static boolean canRunTogether(CameraManager manager, String back, String front) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            return false;
        }
        try {
            for (Set<String> ids : manager.getConcurrentCameraIds()) {
                if (ids.contains(back) && ids.contains(front)) {
                    return true;
                }
            }
        } catch (CameraAccessException error) {
            LocketLogger.w(TAG, "Concurrent cameras unknown", error);
        }
        return false;
    }

    private LocketDualCamera(Activity activity, CameraManager manager, String backId, String frontId)
            throws CameraAccessException {
        this.activity = activity;
        this.manager = manager;
        thread.start();
        cameraHandler = new Handler(thread.getLooper());
        pausedLocketCamera = pauseLocketCamera();
        together = canRunTogether(manager, backId, frontId);
        back = new Feed(backId, together);
        front = new Feed(frontId, together);

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setBackgroundColor(0xFF101012);
        int pad = LocketUiKit.dp(activity, 16);
        root.setPadding(pad, pad + LocketPhotoEditor.topInset(activity), pad,
                pad + LocketPhotoEditor.bottomInset(activity));

        hint = new TextView(activity);
        hint.setTextColor(LocketUiKit.COLOR_TEXT_PRIMARY);
        hint.setTypeface(LocketFonts.brandSemiBold(activity));
        hint.setTextSize(15f);
        hint.setGravity(Gravity.CENTER);
        hint.setPadding(0, 0, 0, pad);
        root.addView(hint);

        stage = new Stage(activity);
        root.addView(stage, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        dialog = LocketPhotoEditor.fullScreenDialog(activity, root);
        TextView cancel = LocketUiKit.buildModalButton(activity, "locket.cancel", LocketUiKit.BUTTON_TEXT_SECONDARY,
                dialog::dismiss);
        retake = LocketUiKit.buildModalButton(activity, "locket.retake", LocketUiKit.BUTTON_TEXT_SECONDARY,
                this::retake);
        shutter = LocketUiKit.buildModalButton(activity, "locket.take_photo", LocketUiKit.BUTTON_PRIMARY,
                this::advance);
        root.addView(LocketUiKit.createActionBar(activity, cancel, retake, shutter));
        dialog.setOnDismissListener(ignored -> close());
    }

    private void show() {
        if (!LocketUiKit.showIfAlive(activity, dialog)) {
            close();
            return;
        }
        retake();
    }

    private void retake() {
        back.photo = null;
        front.photo = null;
        back.start();
        if (together) {
            front.start();
        } else {
            front.stop();
        }
        refresh();
    }

    /** The main button: take the photo(s), then use the result. */
    private void advance() {
        if (back.photo != null && front.photo != null) {
            Bitmap result = compose(stage.mainIsBack ? back.photo : front.photo,
                    stage.mainIsBack ? front.photo : back.photo, stage.insetX, stage.insetY);
            LocketCaptureBridge.install(activity, result, null, null);
            dialog.dismiss();
            return;
        }
        if (together) {
            if (back.ready && front.ready && !back.capturing && !front.capturing) {
                back.capture(this::refresh);
                front.capture(this::refresh);
            }
        } else if (back.photo == null) {
            if (back.ready && !back.capturing) {
                back.capture(() -> {
                    front.start();
                    refresh();
                });
            }
        } else if (front.ready && !front.capturing) {
            front.capture(this::refresh);
        }
        refresh();
    }

    private void refresh() {
        if (closed) {
            return;
        }
        boolean done = back.photo != null && front.photo != null;
        boolean busy = back.capturing || front.capturing;
        boolean canShoot = !busy
                && (together ? back.ready && front.ready : back.photo == null ? back.ready : front.ready);
        shutter.setEnabled(done || canShoot);
        shutter.setAlpha(done || canShoot ? 1f : 0.4f);
        shutter.setText(LocketStrings.t(done ? "locket.use_photo" : "locket.take_photo"));
        retake.setVisibility(back.photo != null ? View.VISIBLE : View.GONE);
        hint.setText(LocketStrings.t(done ? "locket.dual_adjust" : together ? "locket.dual_together"
                : back.photo == null ? "locket.dual_back_first" : "locket.dual_front_next"));
        front.view.setVisibility(together || back.photo != null ? View.VISIBLE : View.INVISIBLE);
        back.view.invalidate();
        front.view.invalidate();
    }

    private void fail(String reason, Throwable error) {
        LocketLogger.w(TAG, reason, error);
        activity.runOnUiThread(() -> {
            if (!closed) {
                LocketUiKit.toast(activity, LocketStrings.t("locket.dual_failed"));
                dialog.dismiss();
            }
        });
    }

    private void fallbackToSequential(String reason) {
        activity.runOnUiThread(() -> {
            if (closed || !together) {
                return;
            }
            LocketLogger.w(TAG, reason + "; falling back to sequential capture");
            together = false;
            back.stop();
            front.stop();
            back.photo = null;
            front.photo = null;
            back.updateSize(false);
            front.updateSize(false);
            back.start(CAMERA_CLOSE_SETTLE_MS);
            refresh();
        });
    }

    private void close() {
        if (closed) {
            return;
        }
        closed = true;
        current = null;
        back.stop();
        front.stop();
        cameraHandler.post(() -> {
            resumeLocketCamera(activity, pausedLocketCamera);
            thread.quitSafely();
        });
    }

    /** Puts the small photo over the large one exactly as it is shown on the stage. */
    private static Bitmap compose(Bitmap main, Bitmap inset, float insetX, float insetY) {
        Bitmap output = Bitmap.createBitmap(OUTPUT_EDGE, OUTPUT_EDGE, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(output);
        Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG);
        canvas.drawBitmap(main, null, new Rect(0, 0, OUTPUT_EDGE, OUTPUT_EDGE), paint);
        float size = OUTPUT_EDGE * INSET_SIZE;
        RectF box = new RectF(insetX * OUTPUT_EDGE, insetY * OUTPUT_EDGE, insetX * OUTPUT_EDGE + size,
                insetY * OUTPUT_EDGE + size);
        float radius = size * INSET_RADIUS;
        canvas.save();
        Path clip = new Path();
        clip.addRoundRect(box, radius, radius, Path.Direction.CW);
        canvas.clipPath(clip);
        canvas.drawBitmap(inset, null, box, paint);
        canvas.restore();
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(OUTPUT_EDGE * 0.006f);
        paint.setColor(0xFFFFFFFF);
        canvas.drawRoundRect(box, radius, radius, paint);
        return output;
    }

    /** Keeps the small picture fully inside the photo. */
    static float clampInset(float position) {
        return Math.max(INSET_MARGIN, Math.min(1f - INSET_SIZE - INSET_MARGIN, position));
    }

    /** Closest 4:3 size to 1440 x 1080 (or 960 x 720 in concurrent mode, within Android's 720p guarantee). */
    static Size pickSize(Size[] sizes) {
        return pickSize(sizes, false);
    }

    static Size pickSize(Size[] sizes, boolean concurrent) {
        return pick4x3Size(sizes, concurrent ? CONCURRENT_MAX_WIDTH : PREVIEW_MAX_WIDTH);
    }

    static Size pickStillSize(Size[] sizes) {
        return pick4x3Size(sizes, STILL_MAX_WIDTH);
    }

    private static Size pick4x3Size(Size[] sizes, int maxWidth) {
        Size best = null;
        for (Size size : sizes) {
            boolean fits = size.getWidth() * 3 == size.getHeight() * 4 && size.getWidth() <= maxWidth;
            if (fits && (best == null || size.getWidth() > best.getWidth())) {
                best = size;
            }
        }
        return best != null ? best : new Size(640, 480);
    }

    private static Bitmap decodeSquareStill(byte[] jpegBytes, int sensorOrientation, boolean mirror) {
        Bitmap raw = BitmapFactory.decodeByteArray(jpegBytes, 0, jpegBytes.length);
        if (raw == null) {
            return null;
        }
        Matrix matrix = new Matrix();
        if (sensorOrientation != 0) {
            matrix.postRotate(sensorOrientation);
        }
        if (mirror) {
            matrix.postScale(-1f, 1f);
        }
        Bitmap oriented = (sensorOrientation != 0 || mirror)
                ? Bitmap.createBitmap(raw, 0, 0, raw.getWidth(), raw.getHeight(), matrix, true)
                : raw;
        if (oriented != raw) {
            raw.recycle();
        }
        int edge = Math.min(oriented.getWidth(), oriented.getHeight());
        Bitmap square = Bitmap.createBitmap(oriented, (oriented.getWidth() - edge) / 2,
                (oriented.getHeight() - edge) / 2, edge, edge);
        if (square != oriented) {
            oriented.recycle();
        }
        return square;
    }

    static boolean isRetryableCameraError(int code) {
        return code == CameraDevice.StateCallback.ERROR_CAMERA_IN_USE
                || code == CameraDevice.StateCallback.ERROR_MAX_CAMERAS_IN_USE;
    }

    /** One camera: its live preview and, after the shutter, its frozen photo. */
    private final class Feed implements TextureView.SurfaceTextureListener {

        final String id;
        final FrameLayout view;
        final TextureView texture;
        private final Size[] supportedSizes;
        private final Size stillSize;
        private final int sensorOrientation;
        private final boolean frontFacing;
        Size size;
        /** Square photo, or null while live. Main thread only. */
        Bitmap photo;
        boolean ready;
        boolean capturing;
        private boolean wanted;
        private boolean opening;
        private int generation;
        private int openRetries;
        private CameraDevice device;
        private CameraCaptureSession session;
        private ImageReader stillReader;
        private Runnable pendingCaptureDone;

        Feed(String id, boolean concurrent) throws CameraAccessException {
            this.id = id;
            CameraCharacteristics chars = manager.getCameraCharacteristics(id);
            StreamConfigurationMap map = chars.get(CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP);
            supportedSizes = map == null ? new Size[0] : map.getOutputSizes(SurfaceTexture.class);
            Size[] jpegSizes = map == null ? new Size[0] : map.getOutputSizes(ImageFormat.JPEG);
            stillSize = pickStillSize(jpegSizes == null ? new Size[0] : jpegSizes);
            Integer orient = chars.get(CameraCharacteristics.SENSOR_ORIENTATION);
            sensorOrientation = orient == null ? 90 : orient;
            Integer facing = chars.get(CameraCharacteristics.LENS_FACING);
            frontFacing = facing != null && facing == CameraCharacteristics.LENS_FACING_FRONT;
            size = pickSize(supportedSizes, concurrent);
            texture = new TextureView(activity);
            texture.setSurfaceTextureListener(this);
            view = new FrameLayout(activity) {
                private final Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG);
                private final Rect bounds = new Rect();

                @Override
                protected void onMeasure(int widthSpec, int heightSpec) {
                    int edge = MeasureSpec.getSize(widthSpec);
                    setMeasuredDimension(edge, edge);
                    // The buffer is a landscape 4:3 frame shown upright: fill the square, crop the rest.
                    texture.measure(MeasureSpec.makeMeasureSpec(edge, MeasureSpec.EXACTLY),
                            MeasureSpec.makeMeasureSpec(edge * size.getWidth() / size.getHeight(),
                                    MeasureSpec.EXACTLY));
                }

                @Override
                protected void onLayout(boolean changed, int l, int t, int r, int b) {
                    int top = (getHeight() - texture.getMeasuredHeight()) / 2;
                    texture.layout(0, top, getWidth(), top + texture.getMeasuredHeight());
                }

                @Override
                protected void dispatchDraw(Canvas canvas) {
                    super.dispatchDraw(canvas);
                    if (photo != null) {
                        bounds.set(0, 0, getWidth(), getHeight());
                        canvas.drawBitmap(photo, null, bounds, paint);
                    }
                }
            };
            view.setBackgroundColor(0xFF1C1C1E);
            view.addView(texture);
        }

        void updateSize(boolean concurrent) {
            size = pickSize(supportedSizes, concurrent);
            SurfaceTexture target = texture.getSurfaceTexture();
            if (target != null) {
                target.setDefaultBufferSize(size.getWidth(), size.getHeight());
            }
            view.requestLayout();
        }

        void start() {
            start(pausedLocketCamera != null ? CAMERA_CLOSE_SETTLE_MS : 0L);
        }

        void start(long delayMs) {
            wanted = true;
            openRetries = 0;
            if (device == null && !opening && texture.isAvailable()) {
                openCamera(delayMs);
            }
        }

        void stop() {
            wanted = false;
            opening = false;
            ready = false;
            capturing = false;
            pendingCaptureDone = null;
            generation++;
            CameraDevice open = device;
            device = null;
            session = null;
            ImageReader reader = stillReader;
            stillReader = null;
            if (open != null || reader != null) {
                cameraHandler.post(() -> {
                    if (open != null) {
                        try {
                            open.close();
                        } catch (Throwable ignored) {
                        }
                    }
                    if (reader != null) {
                        try {
                            reader.close();
                        } catch (Throwable ignored) {
                        }
                    }
                });
            }
        }

        /** Captures a full-resolution JPEG still when available, falling back to TextureView grab. */
        void capture(Runnable onCaptured) {
            CameraDevice open = device;
            CameraCaptureSession activeSession = session;
            ImageReader reader = stillReader;
            if (open == null || activeSession == null || reader == null) {
                freezeFromPreview();
                onCaptured.run();
                return;
            }
            capturing = true;
            pendingCaptureDone = onCaptured;
            final int gen = generation;
            // Fallback timeout in case the HAL never delivers a still frame.
            cameraHandler.postDelayed(() -> activity.runOnUiThread(() -> {
                if (capturing && gen == generation && !closed) {
                    LocketLogger.w(TAG, "Still capture " + id + " timed out; using preview frame");
                    finishCapture(gen, grabPreviewBitmap());
                }
            }), STILL_TIMEOUT_MS);
            cameraHandler.post(() -> {
                if (closed || gen != generation) {
                    return;
                }
                try {
                    CaptureRequest.Builder still = open.createCaptureRequest(CameraDevice.TEMPLATE_STILL_CAPTURE);
                    still.addTarget(reader.getSurface());
                    still.set(CaptureRequest.CONTROL_AF_MODE, continuousFocus());
                    still.set(CaptureRequest.CONTROL_AE_MODE, CaptureRequest.CONTROL_AE_MODE_ON);
                    still.set(CaptureRequest.CONTROL_AWB_MODE, CaptureRequest.CONTROL_AWB_MODE_AUTO);
                    still.set(CaptureRequest.JPEG_QUALITY, (byte) 95);
                    still.set(CaptureRequest.JPEG_ORIENTATION, 0);
                    activeSession.capture(still.build(), null, cameraHandler);
                } catch (Throwable error) {
                    LocketLogger.w(TAG, "Still capture " + id + " failed; using preview frame", error);
                    activity.runOnUiThread(() -> finishCapture(gen, grabPreviewBitmap()));
                }
            });
        }

        private void finishCapture(int gen, Bitmap captured) {
            if (!capturing || gen != generation || closed) {
                return;
            }
            Runnable done = pendingCaptureDone;
            pendingCaptureDone = null;
            capturing = false;
            photo = captured != null ? captured : grabPreviewBitmap();
            stop();
            if (done != null) {
                done.run();
            }
        }

        private Bitmap grabPreviewBitmap() {
            Bitmap full = texture.getBitmap(size.getHeight(), size.getWidth());
            if (full == null) {
                return null;
            }
            int edge = Math.min(full.getWidth(), full.getHeight());
            return Bitmap.createBitmap(full, (full.getWidth() - edge) / 2, (full.getHeight() - edge) / 2, edge, edge);
        }

        private void freezeFromPreview() {
            photo = grabPreviewBitmap();
            stop();
        }

        private void openCamera(long delayMs) {
            opening = true;
            final int gen = ++generation;
            Runnable task = () -> openCameraOnHandler(gen);
            if (delayMs > 0L) {
                cameraHandler.postDelayed(task, delayMs);
            } else {
                cameraHandler.post(task);
            }
        }

        private void openCameraOnHandler(int gen) {
            if (closed || gen != generation) {
                return;
            }
            try {
                manager.openCamera(id, new CameraDevice.StateCallback() {
                    @Override
                    public void onOpened(CameraDevice opened) {
                        activity.runOnUiThread(() -> {
                            if (gen != generation || !wanted || closed) {
                                opening = false;
                                closeQuietly(opened);
                                return;
                            }
                            opening = false;
                            openRetries = 0;
                            device = opened;
                            startPreview(opened, gen);
                        });
                    }

                    @Override
                    public void onDisconnected(CameraDevice lost) {
                        lost.close();
                        activity.runOnUiThread(() -> {
                            if (gen != generation) {
                                return;
                            }
                            opening = false;
                            if (device == lost) {
                                device = null;
                                fail("Camera " + id + " was taken by another app", null);
                            }
                        });
                    }

                    @Override
                    public void onError(CameraDevice broken, int code) {
                        broken.close();
                        handleOpenFailure(gen, "Camera " + id + " error " + code, isRetryableCameraError(code), null);
                    }
                }, cameraHandler);
            } catch (CameraAccessException error) {
                int reason = error.getReason();
                boolean retryable = reason == CameraAccessException.CAMERA_IN_USE
                        || reason == CameraAccessException.MAX_CAMERAS_IN_USE;
                handleOpenFailure(gen, "Camera " + id + " did not open (" + reason + ")", retryable, error);
            } catch (SecurityException | IllegalArgumentException error) {
                handleOpenFailure(gen, "Camera " + id + " did not open", false, error);
            }
        }

        private void handleOpenFailure(int gen, String message, boolean retryable, Throwable error) {
            activity.runOnUiThread(() -> {
                if (closed || gen != generation) {
                    return;
                }
                opening = false;
                device = null;
                if (retryable && openRetries < MAX_OPEN_RETRIES) {
                    openRetries++;
                    LocketLogger.w(TAG, message + "; retry " + openRetries + "/" + MAX_OPEN_RETRIES);
                    openCamera(RETRY_DELAY_MS);
                    return;
                }
                if (together) {
                    fallbackToSequential(message);
                    return;
                }
                fail(message, error);
            });
        }

        private void closeQuietly(CameraDevice open) {
            if (!cameraHandler.post(open::close)) {
                open.close();
            }
        }

        private void startPreview(CameraDevice open, int gen) {
            startPreview(open, gen, true);
        }

        private void startPreview(CameraDevice open, int gen, boolean withStillReader) {
            SurfaceTexture target = texture.getSurfaceTexture();
            if (target == null) {
                return;
            }
            target.setDefaultBufferSize(size.getWidth(), size.getHeight());
            Surface surface = new Surface(target);
            ImageReader reader = null;
            if (withStillReader) {
                reader = ImageReader.newInstance(stillSize.getWidth(), stillSize.getHeight(), ImageFormat.JPEG, 2);
                final ImageReader boundReader = reader;
                reader.setOnImageAvailableListener(r -> {
                    Image image = null;
                    byte[] bytes = null;
                    try {
                        image = r.acquireLatestImage();
                        if (image != null) {
                            ByteBuffer buffer = image.getPlanes()[0].getBuffer();
                            bytes = new byte[buffer.remaining()];
                            buffer.get(bytes);
                        }
                    } catch (Throwable error) {
                        LocketLogger.w(TAG, "Still image read failed for camera " + id, error);
                    } finally {
                        if (image != null) {
                            image.close();
                        }
                    }
                    Bitmap decoded = bytes == null ? null
                            : decodeSquareStill(bytes, sensorOrientation, frontFacing);
                    activity.runOnUiThread(() -> {
                        if (boundReader == stillReader) {
                            finishCapture(gen, decoded);
                        }
                    });
                }, cameraHandler);
                stillReader = reader;
            }
            final ImageReader createdReader = reader;
            try {
                CaptureRequest.Builder request = open.createCaptureRequest(CameraDevice.TEMPLATE_PREVIEW);
                request.addTarget(surface);
                request.set(CaptureRequest.CONTROL_AF_MODE, continuousFocus());
                request.set(CaptureRequest.CONTROL_AE_MODE, CaptureRequest.CONTROL_AE_MODE_ON);
                request.set(CaptureRequest.CONTROL_AWB_MODE, CaptureRequest.CONTROL_AWB_MODE_AUTO);
                List<Surface> outputs = createdReader != null
                        ? Arrays.asList(surface, createdReader.getSurface())
                        : Collections.singletonList(surface);
                open.createCaptureSession(outputs,
                        new CameraCaptureSession.StateCallback() {
                            @Override
                            public void onConfigured(CameraCaptureSession configured) {
                                if (closed || gen != generation) {
                                    configured.close();
                                    return;
                                }
                                session = configured;
                                try {
                                    configured.setRepeatingRequest(request.build(), null, cameraHandler);
                                } catch (CameraAccessException | IllegalStateException error) {
                                    LocketLogger.w(TAG, "Preview " + id + " stopped", error);
                                }
                            }

                            @Override
                            public void onConfigureFailed(CameraCaptureSession failed) {
                                surface.release();
                                if (createdReader != null) {
                                    if (stillReader == createdReader) {
                                        stillReader = null;
                                    }
                                    createdReader.close();
                                }
                                activity.runOnUiThread(() -> {
                                    if (closed || gen != generation) {
                                        return;
                                    }
                                    if (withStillReader) {
                                        LocketLogger.w(TAG, "Camera " + id + " refused still+preview; retrying preview only");
                                        startPreview(open, gen, false);
                                    } else if (together) {
                                        fallbackToSequential("Preview " + id + " concurrent session refused");
                                    } else {
                                        fail("Preview " + id + " was refused", null);
                                    }
                                });
                            }

                            @Override
                            public void onClosed(CameraCaptureSession closedSession) {
                                if (session == closedSession) {
                                    session = null;
                                }
                                surface.release();
                            }
                        }, cameraHandler);
            } catch (CameraAccessException | IllegalStateException | IllegalArgumentException error) {
                surface.release();
                if (createdReader != null) {
                    if (stillReader == createdReader) {
                        stillReader = null;
                    }
                    createdReader.close();
                }
                if (together) {
                    fallbackToSequential("Preview " + id + " did not start");
                } else {
                    fail("Preview " + id + " did not start", error);
                }
            }
        }

        private int continuousFocus() throws CameraAccessException {
            int[] modes =
                    manager.getCameraCharacteristics(id).get(CameraCharacteristics.CONTROL_AF_AVAILABLE_MODES);
            if (modes != null) {
                for (int mode : modes) {
                    if (mode == CaptureRequest.CONTROL_AF_MODE_CONTINUOUS_PICTURE) {
                        return mode;
                    }
                }
            }
            return CaptureRequest.CONTROL_AF_MODE_OFF;
        }

        @Override
        public void onSurfaceTextureAvailable(SurfaceTexture surface, int width, int height) {
            if (wanted) {
                start();
            }
        }

        @Override
        public void onSurfaceTextureSizeChanged(SurfaceTexture surface, int width, int height) {
            // TextureView resets the buffer to the view size on layout; keep the camera's size.
            surface.setDefaultBufferSize(size.getWidth(), size.getHeight());
        }

        @Override
        public boolean onSurfaceTextureDestroyed(SurfaceTexture surface) {
            stop();
            return true;
        }

        @Override
        public void onSurfaceTextureUpdated(SurfaceTexture surface) {
            if (!ready && device != null && photo == null) {
                ready = true;
                refresh();
            }
        }
    }

    /** The square photo area with a large picture and a small one that can be dragged or tapped to swap. */
    private final class Stage extends ViewGroup {

        boolean mainIsBack = true;
        float insetX = INSET_MARGIN;
        float insetY = INSET_MARGIN;
        private final int slop;
        private float downX;
        private float downY;
        private float grabX;
        private float grabY;
        private boolean dragging;

        Stage(Context context) {
            super(context);
            slop = ViewConfiguration.get(context).getScaledTouchSlop();
            setContentDescription(LocketStrings.t("locket.dual_adjust"));
            addView(back.view);
            addView(front.view);
            for (View view : new View[] {back.view, front.view}) {
                view.setClipToOutline(true);
                view.setOutlineProvider(new ViewOutlineProvider() {
                    @Override
                    public void getOutline(View target, Outline outline) {
                        boolean small = target == inset();
                        outline.setRoundRect(0, 0, target.getWidth(), target.getHeight(),
                                target.getWidth() * (small ? INSET_RADIUS : 0.06f));
                    }
                });
            }
        }

        private View inset() {
            return mainIsBack ? front.view : back.view;
        }

        private int edge() {
            return Math.min(getMeasuredWidth(), getMeasuredHeight());
        }

        @Override
        protected void onMeasure(int widthSpec, int heightSpec) {
            setMeasuredDimension(MeasureSpec.getSize(widthSpec), MeasureSpec.getSize(heightSpec));
            for (View view : new View[] {back.view, front.view}) {
                int size = view == inset() ? Math.round(edge() * INSET_SIZE) : edge();
                int spec = MeasureSpec.makeMeasureSpec(size, MeasureSpec.EXACTLY);
                view.measure(spec, spec);
            }
        }

        @Override
        protected void onLayout(boolean changed, int l, int t, int r, int b) {
            int left = (getWidth() - edge()) / 2;
            int top = (getHeight() - edge()) / 2;
            View main = mainIsBack ? back.view : front.view;
            main.layout(left, top, left + edge(), top + edge());
            View inset = inset();
            int x = left + Math.round(insetX * edge());
            int y = top + Math.round(insetY * edge());
            inset.layout(x, y, x + inset.getMeasuredWidth(), y + inset.getMeasuredHeight());
            main.setElevation(0f);
            inset.setElevation(LocketUiKit.dp(getContext(), 6));
            main.invalidateOutline();
            inset.invalidateOutline();
        }

        @Override
        public boolean onInterceptTouchEvent(MotionEvent event) {
            return true;
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            View inset = inset();
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    downX = event.getX();
                    downY = event.getY();
                    grabX = downX - inset.getLeft();
                    grabY = downY - inset.getTop();
                    dragging = false;
                    return inset.getVisibility() == VISIBLE && grabX >= 0 && grabY >= 0 && grabX <= inset.getWidth()
                            && grabY <= inset.getHeight();
                case MotionEvent.ACTION_MOVE:
                    if (!dragging && Math.hypot(event.getX() - downX, event.getY() - downY) < slop) {
                        return true;
                    }
                    dragging = true;
                    insetX = clampInset((event.getX() - grabX - (getWidth() - edge()) / 2f) / edge());
                    insetY = clampInset((event.getY() - grabY - (getHeight() - edge()) / 2f) / edge());
                    requestLayout();
                    return true;
                case MotionEvent.ACTION_UP:
                    if (!dragging) {
                        performClick();
                    }
                    return true;
                default:
                    return true;
            }
        }

        @Override
        public boolean performClick() {
            super.performClick();
            mainIsBack = !mainIsBack;
            requestLayout();
            return true;
        }
    }
}
