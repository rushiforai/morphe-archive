package dev.cliplink.extension.android;

import android.Manifest;
import android.annotation.TargetApi;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.ImageFormat;
import android.graphics.Insets;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RectF;
import android.graphics.SurfaceTexture;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.hardware.camera2.CameraAccessException;
import android.hardware.camera2.CameraCaptureSession;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraDevice;
import android.hardware.camera2.CameraManager;
import android.hardware.camera2.CameraMetadata;
import android.hardware.camera2.CaptureRequest;
import android.hardware.camera2.params.StreamConfigurationMap;
import android.media.Image;
import android.media.ImageReader;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.Settings;
import android.util.Size;
import android.util.TypedValue;
import android.view.Display;
import android.view.Gravity;
import android.view.Surface;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import dev.cliplink.extension.ui.ClinkDialogs;
import dev.cliplink.extension.ui.ClinkPalette;
import dev.cliplink.extension.ui.ClinkSettingsViews;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * In-app QR scanner shown only while scanning a computer's pairing QR code.
 *
 * <p>Uses Camera2 and an offline ZXing decoder on-device. Never logs decoded payloads, never
 * navigates outside the app, and always routes valid links through {@link ClinkPairActivity} so
 * the user sees the desktop name and confirms pairing.
 */
public final class ClinkQrScanActivity extends Activity {
    /** Result code returned when the user chooses to paste a pairing link manually instead. */
    public static final int RESULT_USE_MANUAL_LINK = Activity.RESULT_FIRST_USER;

    private static final String DEFAULT_HINT = "Point your camera at the QR code on your computer.";
    private static final long FEEDBACK_RESET_DELAY_MS = 3000L;
    private static final int SCANNER_DARK_BG = 0xFF0F1318;
    private static final int SCANNER_BAR_BG = 0xB80F1318;
    private static final int SCANNER_TEXT = 0xFFF2F4F8;

    private final Object cameraLock = new Object();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private ClinkPalette palette;
    private float density;
    private TextureView previewView;
    private ViewfinderOverlayView overlayView;
    private LinearLayout topBar;
    private LinearLayout bottomPanel;
    private TextView statusTextView;
    private AlertDialog fallbackDialog;

    private HandlerThread decodeThread;
    private Handler decodeHandler;
    private CameraDevice cameraDevice;
    private CameraCaptureSession captureSession;
    private ImageReader imageReader;
    private Surface previewSurface;
    private Size previewSize;
    private int sensorOrientation;

    private int cameraGeneration;
    private volatile boolean closing;
    private boolean launchedPair;
    private boolean cameraOpening;

    private final Runnable resetHintRunnable = () -> {
        if (!closing && !launchedPair && statusTextView != null) {
            statusTextView.setText(DEFAULT_HINT);
            statusTextView.setTextColor(SCANNER_TEXT);
        }
    };

    private final TextureView.SurfaceTextureListener surfaceListener =
            new TextureView.SurfaceTextureListener() {
                @Override
                public void onSurfaceTextureAvailable(SurfaceTexture surface, int width, int height) {
                    if (!closing && !launchedPair) {
                        openCameraIfPermitted(width, height);
                    }
                }

                @Override
                public void onSurfaceTextureSizeChanged(SurfaceTexture surface, int width, int height) {
                    configureTransform(width, height);
                }

                @Override
                public boolean onSurfaceTextureDestroyed(SurfaceTexture surface) {
                    closeCamera();
                    return true;
                }

                @Override
                public void onSurfaceTextureUpdated(SurfaceTexture surface) {
                }
            };

    /** Returns true when the device exposes at least one Camera2 device. */
    public static boolean hasAvailableCamera(Context context) {
        if (context == null) {
            return false;
        }
        try {
            CameraManager manager = context.getSystemService(CameraManager.class);
            if (manager == null) {
                return false;
            }
            String[] ids = manager.getCameraIdList();
            return ids != null && ids.length > 0;
        } catch (CameraAccessException | RuntimeException unavailable) {
            return false;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        palette = ClinkPalette.from(this);
        setTheme(android.R.style.Theme_DeviceDefault_NoActionBar);
        if (getActionBar() != null) {
            getActionBar().hide();
        }
        configureScannerWindowBars();
        super.onCreate(savedInstanceState);
        setTitle("Scan QR code");
        density = getResources().getDisplayMetrics().density;

        setContentView(buildContentView());
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (launchedPair) {
            finish();
            return;
        }
        closing = false;
        if (checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            showFallback(
                    "Camera permission needed",
                    "Allow camera access to scan the QR code on your computer, or pair with the pairing link instead.",
                    true);
            return;
        }
        if (!hasAvailableCamera(this)) {
            showFallback(
                    "Camera unavailable",
                    "This device does not have a usable camera. You can still pair using the pairing link.",
                    false);
            return;
        }
        hideFallback();
        startDecodeThread();
        previewView.setSurfaceTextureListener(surfaceListener);
        if (previewView.isAvailable()) {
            openCameraIfPermitted(previewView.getWidth(), previewView.getHeight());
        }
    }

    @Override
    protected void onPause() {
        closing = true;
        mainHandler.removeCallbacks(resetHintRunnable);
        dismissFallbackDialog();
        closeCamera();
        stopDecodeThread();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        closing = true;
        mainHandler.removeCallbacks(resetHintRunnable);
        dismissFallbackDialog();
        closeCamera();
        stopDecodeThread();
        super.onDestroy();
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        cancelAndFinish();
    }

    private View buildContentView() {
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(SCANNER_DARK_BG);
        root.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        previewView = new TextureView(this);
        root.addView(previewView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        overlayView = new ViewfinderOverlayView(this, palette.accent, density);
        root.addView(overlayView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        topBar.setBackgroundColor(SCANNER_BAR_BG);
        topBar.setPadding(dp(4), 0, dp(16), 0);
        View backButton = ClinkSettingsViews.backButton(this, SCANNER_TEXT, 0x33FFFFFF);
        backButton.setOnClickListener(v -> cancelAndFinish());
        topBar.addView(backButton);

        TextView titleView = new TextView(this);
        titleView.setText("Scan QR code");
        titleView.setTextColor(SCANNER_TEXT);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f);
        titleView.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        topBar.addView(titleView, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        root.addView(topBar, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(56),
                Gravity.TOP));

        bottomPanel = new LinearLayout(this);
        bottomPanel.setOrientation(LinearLayout.VERTICAL);
        bottomPanel.setGravity(Gravity.CENTER_HORIZONTAL);
        bottomPanel.setBackgroundColor(SCANNER_BAR_BG);
        bottomPanel.setPadding(dp(20), dp(16), dp(20), dp(20));

        statusTextView = new TextView(this);
        statusTextView.setText(DEFAULT_HINT);
        statusTextView.setTextColor(SCANNER_TEXT);
        statusTextView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        statusTextView.setGravity(Gravity.CENTER);
        statusTextView.setLineSpacing(0f, 1.15f);
        LinearLayout.LayoutParams statusParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        statusParams.bottomMargin = dp(14);
        bottomPanel.addView(statusTextView, statusParams);

        LinearLayout actionRow = new LinearLayout(this);
        actionRow.setOrientation(LinearLayout.HORIZONTAL);
        actionRow.setGravity(Gravity.CENTER);

        TextView manualButton = buildOverlayButton("Pair with pairing link", true);
        manualButton.setOnClickListener(v -> fallbackToManualLink());
        LinearLayout.LayoutParams manualParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        manualParams.rightMargin = dp(10);
        actionRow.addView(manualButton, manualParams);

        TextView cancelButton = buildOverlayButton("Cancel", false);
        cancelButton.setOnClickListener(v -> cancelAndFinish());
        actionRow.addView(cancelButton, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        bottomPanel.addView(actionRow, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(bottomPanel, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM));

        installWindowInsets(root);
        return root;
    }

    private TextView buildOverlayButton(String label, boolean primary) {
        TextView button = new TextView(this);
        button.setText(label);
        button.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        button.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        button.setGravity(Gravity.CENTER);
        button.setPadding(dp(18), dp(10), dp(18), dp(10));
        button.setClickable(true);
        button.setFocusable(true);
        button.setTextColor(primary ? 0xFF062E6F : SCANNER_TEXT);

        GradientDrawable shape = new GradientDrawable();
        shape.setCornerRadius(dp(20));
        shape.setColor(primary ? 0xFFA8C7FA : 0x33FFFFFF);
        button.setBackground(new RippleDrawable(
                ColorStateList.valueOf(0x33FFFFFF), shape, null));
        return button;
    }

    private void showFallback(String title, String message, boolean showSettingsButton) {
        if (closing || launchedPair || isFinishing() || isDestroyed()) {
            return;
        }
        dismissFallbackDialog();
        overlayView.setVisibility(View.GONE);
        bottomPanel.setVisibility(View.GONE);
        previewView.setVisibility(View.GONE);

        AlertDialog.Builder builder = new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setCancelable(true)
                .setPositiveButton("Pair with pairing link", (ignored, which) -> fallbackToManualLink())
                .setNegativeButton("Cancel", (ignored, which) -> cancelAndFinish())
                .setOnCancelListener(ignored -> cancelAndFinish());
        if (showSettingsButton) {
            builder.setNeutralButton("Open app settings", (ignored, which) -> openAppSettings());
        }
        fallbackDialog = builder.create();
        fallbackDialog.show();
        ClinkDialogs.tintButtons(fallbackDialog, palette);
    }

    private void hideFallback() {
        dismissFallbackDialog();
        previewView.setVisibility(View.VISIBLE);
        overlayView.setVisibility(View.VISIBLE);
        bottomPanel.setVisibility(View.VISIBLE);
    }

    private void dismissFallbackDialog() {
        if (fallbackDialog != null) {
            try {
                fallbackDialog.dismiss();
            } catch (RuntimeException ignored) {
            }
            fallbackDialog = null;
        }
    }

    private void openAppSettings() {
        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                .setData(Uri.fromParts("package", getPackageName(), null));
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException ignored) {
            fallbackToManualLink();
        }
    }

    private void fallbackToManualLink() {
        closing = true;
        dismissFallbackDialog();
        closeCamera();
        setResult(RESULT_USE_MANUAL_LINK);
        finish();
    }

    private void cancelAndFinish() {
        closing = true;
        dismissFallbackDialog();
        closeCamera();
        setResult(RESULT_CANCELED);
        finish();
    }

    private void startDecodeThread() {
        if (decodeThread != null) {
            return;
        }
        decodeThread = new HandlerThread("ClinkQrDecode");
        decodeThread.start();
        decodeHandler = new Handler(decodeThread.getLooper());
    }

    private void stopDecodeThread() {
        HandlerThread thread = decodeThread;
        decodeThread = null;
        decodeHandler = null;
        if (thread != null) {
            thread.quitSafely();
        }
    }

    private void openCameraIfPermitted(int viewWidth, int viewHeight) {
        if (closing || launchedPair || isFinishing() || isDestroyed()) {
            return;
        }
        if (checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            showFallback(
                    "Camera permission needed",
                    "Allow camera access to scan the QR code on your computer, or pair with the pairing link instead.",
                    true);
            return;
        }
        final int generation;
        synchronized (cameraLock) {
            if (cameraDevice != null || cameraOpening) {
                return;
            }
            cameraOpening = true;
            generation = ++cameraGeneration;
        }

        CameraManager manager = getSystemService(CameraManager.class);
        if (manager == null) {
            clearCameraOpening(generation);
            showCameraError();
            return;
        }
        try {
            String cameraId = selectCameraId(manager);
            if (cameraId == null) {
                clearCameraOpening(generation);
                showFallback(
                        "Camera unavailable",
                        "This device does not have a usable camera. You can still pair using the pairing link.",
                        false);
                return;
            }
            CameraCharacteristics chars = manager.getCameraCharacteristics(cameraId);
            StreamConfigurationMap map = chars.get(CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP);
            if (map == null) {
                clearCameraOpening(generation);
                showCameraError();
                return;
            }
            Integer orientation = chars.get(CameraCharacteristics.SENSOR_ORIENTATION);
            sensorOrientation = orientation != null ? orientation : 90;

            previewSize = choosePreviewSize(map, viewWidth, viewHeight);
            Size analysisSize = chooseAnalysisSize(map, previewSize);
            configureTransform(viewWidth, viewHeight);

            Handler frameHandler = decodeHandler;
            if (frameHandler == null) {
                clearCameraOpening(generation);
                return;
            }
            FrameState frames = new FrameState(generation);
            ImageReader reader = ImageReader.newInstance(
                    analysisSize.getWidth(),
                    analysisSize.getHeight(),
                    ImageFormat.YUV_420_888,
                    2);
            reader.setOnImageAvailableListener(r -> onImageAvailable(r, frames), frameHandler);
            synchronized (cameraLock) {
                if (closing || generation != cameraGeneration) {
                    cameraOpening = false;
                    reader.close();
                    return;
                }
                if (imageReader != null) {
                    imageReader.close();
                }
                imageReader = reader;
            }

            // Dispatch CameraDevice callbacks on mainHandler so stopDecodeThread() never drops them.
            manager.openCamera(cameraId, new CameraDevice.StateCallback() {
                @Override
                public void onOpened(CameraDevice device) {
                    synchronized (cameraLock) {
                        if (closing || generation != cameraGeneration || isFinishing() || isDestroyed()) {
                            if (generation == cameraGeneration) {
                                cameraOpening = false;
                            }
                            device.close();
                            return;
                        }
                        cameraOpening = false;
                        cameraDevice = device;
                    }
                    createCameraPreviewSession(device, chars, generation);
                }

                @Override
                public void onDisconnected(CameraDevice device) {
                    boolean active = releaseDisconnectedDevice(generation, device);
                    device.close();
                    if (active && !closing && !launchedPair && !isFinishing() && !isDestroyed()) {
                        showCameraError();
                    }
                }

                @Override
                public void onError(CameraDevice device, int errorCode) {
                    boolean active = releaseDisconnectedDevice(generation, device);
                    device.close();
                    if (active && !closing && !launchedPair && !isFinishing() && !isDestroyed()) {
                        showCameraError();
                    }
                }
            }, mainHandler);
        } catch (SecurityException denied) {
            clearCameraOpening(generation);
            closeCamera();
            showFallback(
                    "Camera permission needed",
                    "Allow camera access to scan the QR code on your computer, or pair with the pairing link instead.",
                    true);
        } catch (CameraAccessException | IllegalArgumentException | IllegalStateException failed) {
            clearCameraOpening(generation);
            closeCamera();
            showCameraError();
        }
    }

    private void clearCameraOpening(int generation) {
        synchronized (cameraLock) {
            if (generation == cameraGeneration) {
                cameraOpening = false;
            }
        }
    }

    private boolean releaseDisconnectedDevice(int generation, CameraDevice device) {
        boolean isCurrent;
        CameraCaptureSession sessionToClose = null;
        ImageReader readerToClose = null;
        Surface surfaceToRelease = null;
        synchronized (cameraLock) {
            isCurrent = (generation == cameraGeneration);
            if (isCurrent) {
                cameraOpening = false;
                cameraGeneration++;
                sessionToClose = captureSession;
                captureSession = null;
                if (cameraDevice == device) {
                    cameraDevice = null;
                }
                readerToClose = imageReader;
                imageReader = null;
                surfaceToRelease = previewSurface;
                previewSurface = null;
            }
        }
        closeQuietly(sessionToClose, null, readerToClose, surfaceToRelease);
        return isCurrent;
    }

    private void showCameraError() {
        showFallback(
                "Camera unavailable",
                "The camera could not be opened right now. You can still pair using the pairing link.",
                false);
    }

    @SuppressWarnings("deprecation")
    private void createCameraPreviewSession(
            CameraDevice device, CameraCharacteristics chars, int generation) {
        Surface constructedSurface = null;
        try {
            SurfaceTexture texture = previewView.getSurfaceTexture();
            ImageReader reader;
            Surface oldSurface;
            synchronized (cameraLock) {
                reader = imageReader;
                if (closing || generation != cameraGeneration || cameraDevice != device
                        || texture == null || reader == null) {
                    return;
                }
                if (previewSize != null) {
                    texture.setDefaultBufferSize(previewSize.getWidth(), previewSize.getHeight());
                }
                constructedSurface = new Surface(texture);
                oldSurface = previewSurface;
                previewSurface = constructedSurface;
            }
            if (oldSurface != null) {
                oldSurface.release();
            }

            Surface analysisSurface = reader.getSurface();
            CaptureRequest.Builder builder = device.createCaptureRequest(CameraDevice.TEMPLATE_PREVIEW);
            builder.addTarget(constructedSurface);
            builder.addTarget(analysisSurface);

            int[] afModes = chars.get(CameraCharacteristics.CONTROL_AF_AVAILABLE_MODES);
            if (containsInt(afModes, CameraMetadata.CONTROL_AF_MODE_CONTINUOUS_PICTURE)) {
                builder.set(CaptureRequest.CONTROL_AF_MODE, CameraMetadata.CONTROL_AF_MODE_CONTINUOUS_PICTURE);
            } else if (containsInt(afModes, CameraMetadata.CONTROL_AF_MODE_AUTO)) {
                builder.set(CaptureRequest.CONTROL_AF_MODE, CameraMetadata.CONTROL_AF_MODE_AUTO);
            }
            int[] aeModes = chars.get(CameraCharacteristics.CONTROL_AE_AVAILABLE_MODES);
            if (containsInt(aeModes, CameraMetadata.CONTROL_AE_MODE_ON)) {
                builder.set(CaptureRequest.CONTROL_AE_MODE, CameraMetadata.CONTROL_AE_MODE_ON);
            }

            final Surface sessionSurface = constructedSurface;
            device.createCaptureSession(
                    Arrays.asList(sessionSurface, analysisSurface),
                    new CameraCaptureSession.StateCallback() {
                        @Override
                        public void onConfigured(CameraCaptureSession session) {
                            synchronized (cameraLock) {
                                if (closing || generation != cameraGeneration
                                        || cameraDevice != device || isFinishing() || isDestroyed()) {
                                    session.close();
                                    releaseSurfaceIfMatches(sessionSurface);
                                    return;
                                }
                                captureSession = session;
                            }
                            try {
                                session.setRepeatingRequest(builder.build(), null, mainHandler);
                            } catch (CameraAccessException | IllegalStateException failed) {
                                closeCamera();
                                if (!closing && !launchedPair) {
                                    showCameraError();
                                }
                            }
                        }

                        @Override
                        public void onConfigureFailed(CameraCaptureSession session) {
                            session.close();
                            releaseSurfaceIfMatches(sessionSurface);
                            boolean active;
                            synchronized (cameraLock) {
                                active = (generation == cameraGeneration);
                            }
                            if (active && !closing && !launchedPair) {
                                closeCamera();
                                showCameraError();
                            }
                        }
                    },
                    mainHandler);
        } catch (CameraAccessException | IllegalStateException failed) {
            releaseSurfaceIfMatches(constructedSurface);
            closeCamera();
            if (!closing && !launchedPair) {
                showCameraError();
            }
        }
    }

    private void releaseSurfaceIfMatches(Surface target) {
        if (target == null) {
            return;
        }
        boolean owned = false;
        synchronized (cameraLock) {
            if (previewSurface == target) {
                previewSurface = null;
                owned = true;
            }
        }
        if (owned) {
            try {
                target.release();
            } catch (RuntimeException ignored) {
            }
        }
    }

    private void closeCamera() {
        CameraCaptureSession sessionToClose;
        CameraDevice deviceToClose;
        ImageReader readerToClose;
        Surface surfaceToRelease;
        synchronized (cameraLock) {
            cameraOpening = false;
            cameraGeneration++;
            sessionToClose = captureSession;
            captureSession = null;
            deviceToClose = cameraDevice;
            cameraDevice = null;
            readerToClose = imageReader;
            imageReader = null;
            surfaceToRelease = previewSurface;
            previewSurface = null;
        }
        closeQuietly(sessionToClose, deviceToClose, readerToClose, surfaceToRelease);
    }

    private static void closeQuietly(
            CameraCaptureSession session,
            CameraDevice device,
            ImageReader reader,
            Surface surface) {
        if (session != null) {
            try {
                session.close();
            } catch (RuntimeException ignored) {
            }
        }
        if (device != null) {
            try {
                device.close();
            } catch (RuntimeException ignored) {
            }
        }
        if (reader != null) {
            try {
                reader.close();
            } catch (RuntimeException ignored) {
            }
        }
        if (surface != null) {
            try {
                surface.release();
            } catch (RuntimeException ignored) {
            }
        }
    }

    private static final class FrameState {
        final int generation;
        final ClinkQrScanSession session = new ClinkQrScanSession();
        byte[] luminance;

        FrameState(int generation) {
            this.generation = generation;
        }
    }

    private void onImageAvailable(ImageReader reader, FrameState frames) {
        int readerGeneration = frames.generation;
        Image image = null;
        try {
            image = reader.acquireLatestImage();
            if (image == null || !isReaderActive(reader, readerGeneration)) {
                return;
            }
            long nowElapsed = SystemClock.elapsedRealtime();
            if (!frames.session.shouldAttemptDecode(nowElapsed)) {
                return;
            }
            Image.Plane[] planes = image.getPlanes();
            if (planes == null || planes.length == 0) {
                return;
            }
            Image.Plane yPlane = planes[0];
            int width = image.getWidth();
            int height = image.getHeight();
            frames.luminance = ClinkQrDecoder.extractLuminance(
                    yPlane.getBuffer(),
                    width,
                    height,
                    yPlane.getRowStride(),
                    yPlane.getPixelStride(),
                    frames.luminance);
            image.close();
            image = null;
            if (frames.luminance == null || !isReaderActive(reader, readerGeneration)) {
                return;
            }
            boolean tryInverted = frames.session.nextTryInverted();
            String decoded = ClinkQrDecoder.decodeQr(frames.luminance, width, height, tryInverted);
            if (decoded == null || !isReaderActive(reader, readerGeneration)) {
                return;
            }
            ClinkQrScanSession.ScanOutcome outcome = frames.session.onDecodedText(
                    decoded, nowElapsed, System.currentTimeMillis() / 1000L);
            if (outcome.kind == ClinkQrScanSession.ScanOutcome.Kind.ACCEPTED) {
                String uriText = outcome.uriText;
                mainHandler.post(() -> onValidQrAccepted(uriText, readerGeneration));
            } else if (outcome.kind == ClinkQrScanSession.ScanOutcome.Kind.REJECTED) {
                String message = outcome.message;
                mainHandler.post(() -> showScanFeedback(message, readerGeneration));
            }
        } catch (RuntimeException ignored) {
            // Camera closed or transient frame issue.
        } finally {
            if (image != null) {
                try {
                    image.close();
                } catch (RuntimeException ignored) {
                }
            }
        }
    }

    private boolean isReaderActive(ImageReader reader, int readerGeneration) {
        if (closing || launchedPair || isFinishing() || isDestroyed()) {
            return false;
        }
        synchronized (cameraLock) {
            return readerGeneration == cameraGeneration && imageReader == reader;
        }
    }

    private boolean isGenerationCurrent(int generation) {
        if (closing || launchedPair || isFinishing() || isDestroyed()) {
            return false;
        }
        synchronized (cameraLock) {
            return generation == cameraGeneration && imageReader != null;
        }
    }

    private void onValidQrAccepted(String uriText, int readerGeneration) {
        if (uriText == null || !isGenerationCurrent(readerGeneration)) {
            return;
        }
        launchedPair = true;
        closing = true;
        mainHandler.removeCallbacks(resetHintRunnable);
        closeCamera();
        Intent pairIntent = new Intent(this, ClinkPairActivity.class)
                .setAction(Intent.ACTION_VIEW)
                .setData(Uri.parse(uriText));
        startActivity(pairIntent);
        setResult(RESULT_OK);
        finish();
    }

    private void showScanFeedback(String message, int readerGeneration) {
        if (statusTextView == null || !isGenerationCurrent(readerGeneration)) {
            return;
        }
        mainHandler.removeCallbacks(resetHintRunnable);
        statusTextView.setText(message);
        statusTextView.setTextColor(0xFFFFB95C);
        mainHandler.postDelayed(resetHintRunnable, FEEDBACK_RESET_DELAY_MS);
    }

    private static String selectCameraId(CameraManager manager) throws CameraAccessException {
        String fallbackId = null;
        for (String id : manager.getCameraIdList()) {
            CameraCharacteristics chars = manager.getCameraCharacteristics(id);
            StreamConfigurationMap map = chars.get(CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP);
            if (map == null) {
                continue;
            }
            Integer facing = chars.get(CameraCharacteristics.LENS_FACING);
            if (facing != null && facing == CameraCharacteristics.LENS_FACING_BACK) {
                return id;
            }
            if (fallbackId == null) {
                fallbackId = id;
            }
        }
        return fallbackId;
    }

    private static Size choosePreviewSize(StreamConfigurationMap map, int viewWidth, int viewHeight) {
        Size[] choices = map.getOutputSizes(SurfaceTexture.class);
        if (choices == null || choices.length == 0) {
            return new Size(1280, 720);
        }
        int targetLong = Math.max(viewWidth, viewHeight);
        int targetShort = Math.min(viewWidth, viewHeight);
        if (targetLong <= 0 || targetShort <= 0) {
            targetLong = 1280;
            targetShort = 720;
        }
        float targetRatio = (float) targetLong / (float) targetShort;

        List<Size> fitting = new ArrayList<Size>();
        for (Size option : choices) {
            if (option.getWidth() <= 1920 && option.getHeight() <= 1080
                    && option.getWidth() >= 640 && option.getHeight() >= 480) {
                float ratio = (float) option.getWidth() / (float) option.getHeight();
                if (Math.abs(ratio - targetRatio) < 0.2f) {
                    fitting.add(option);
                }
            }
        }
        if (!fitting.isEmpty()) {
            return Collections.max(fitting, AREA_COMPARATOR);
        }
        List<Size> bounded = new ArrayList<Size>();
        for (Size option : choices) {
            if (option.getWidth() <= 1920 && option.getHeight() <= 1080) {
                bounded.add(option);
            }
        }
        if (!bounded.isEmpty()) {
            return Collections.max(bounded, AREA_COMPARATOR);
        }
        return Collections.min(Arrays.asList(choices), AREA_COMPARATOR);
    }

    private static Size chooseAnalysisSize(StreamConfigurationMap map, Size previewSize) {
        Size[] choices = map.getOutputSizes(ImageFormat.YUV_420_888);
        if (choices == null || choices.length == 0) {
            return new Size(640, 480);
        }
        float targetRatio = previewSize != null && previewSize.getHeight() > 0
                ? (float) previewSize.getWidth() / (float) previewSize.getHeight()
                : (4f / 3f);
        Size best = null;
        int bestScore = Integer.MAX_VALUE;
        for (Size option : choices) {
            int w = option.getWidth();
            int h = option.getHeight();
            if (w < 480 || h < 360 || w > 1280 || h > 1080) {
                continue;
            }
            float ratio = (float) w / (float) h;
            int ratioPenalty = Math.round(Math.abs(ratio - targetRatio) * 1000f);
            int sizePenalty = Math.abs(w - 960) + Math.abs(h - 720);
            int score = (ratioPenalty * 4) + sizePenalty;
            if (score < bestScore) {
                bestScore = score;
                best = option;
            }
        }
        if (best != null) {
            return best;
        }
        return Collections.min(Arrays.asList(choices), AREA_COMPARATOR);
    }

    private void configureTransform(int viewWidth, int viewHeight) {
        if (previewView == null || previewSize == null || viewWidth <= 0 || viewHeight <= 0) {
            return;
        }
        int rotation = getDisplayRotation();
        Matrix matrix = new Matrix();
        RectF viewRect = new RectF(0, 0, viewWidth, viewHeight);
        float centerX = viewRect.centerX();
        float centerY = viewRect.centerY();

        if (Surface.ROTATION_90 == rotation || Surface.ROTATION_270 == rotation) {
            RectF bufferRect = new RectF(0, 0, previewSize.getHeight(), previewSize.getWidth());
            bufferRect.offset(centerX - bufferRect.centerX(), centerY - bufferRect.centerY());
            matrix.setRectToRect(viewRect, bufferRect, Matrix.ScaleToFit.FILL);
            float scale = Math.max(
                    (float) viewHeight / previewSize.getHeight(),
                    (float) viewWidth / previewSize.getWidth());
            matrix.postScale(scale, scale, centerX, centerY);
            matrix.postRotate(90 * (rotation - 2), centerX, centerY);
        } else {
            boolean sensorSwapped = sensorOrientation == 90 || sensorOrientation == 270;
            float orientedW = sensorSwapped ? previewSize.getHeight() : previewSize.getWidth();
            float orientedH = sensorSwapped ? previewSize.getWidth() : previewSize.getHeight();
            float ratioView = (float) viewWidth / (float) viewHeight;
            float ratioBuf = orientedW / orientedH;
            float scaleX = ratioView < ratioBuf ? (ratioBuf / ratioView) : 1f;
            float scaleY = ratioView > ratioBuf ? (ratioView / ratioBuf) : 1f;
            matrix.setScale(scaleX, scaleY, centerX, centerY);
            if (Surface.ROTATION_180 == rotation) {
                matrix.postRotate(180f, centerX, centerY);
            }
        }
        previewView.setTransform(matrix);
    }

    @SuppressWarnings("deprecation")
    private int getDisplayRotation() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Display display = getDisplayApi30();
            if (display != null) {
                return display.getRotation();
            }
        }
        Display legacy = getWindowManager() != null ? getWindowManager().getDefaultDisplay() : null;
        return legacy != null ? legacy.getRotation() : Surface.ROTATION_0;
    }

    @TargetApi(30)
    private Display getDisplayApi30() {
        return getDisplay();
    }

    private static boolean containsInt(int[] values, int target) {
        if (values == null) {
            return false;
        }
        for (int value : values) {
            if (value == target) {
                return true;
            }
        }
        return false;
    }

    @SuppressWarnings("deprecation")
    private void configureScannerWindowBars() {
        Window window = getWindow();
        if (window == null) {
            return;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            applyEdgeToEdgeApi30(window);
            applyDarkBarsApi30(window);
        }
        if (Build.VERSION.SDK_INT < 35) {
            window.setStatusBarColor(SCANNER_DARK_BG);
            window.setNavigationBarColor(SCANNER_DARK_BG);
        }
        View decor = window.getDecorView();
        if (decor != null) {
            int flags = decor.getSystemUiVisibility();
            int lightFlags = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
                    | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            decor.setSystemUiVisibility(flags & ~lightFlags);
        }
    }

    @TargetApi(30)
    @SuppressWarnings("deprecation")
    private static void applyEdgeToEdgeApi30(Window window) {
        window.setDecorFitsSystemWindows(false);
    }

    @TargetApi(30)
    private static void applyDarkBarsApi30(Window window) {
        WindowInsetsController controller = window.getInsetsController();
        if (controller != null) {
            int mask = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                    | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
            controller.setSystemBarsAppearance(0, mask);
        }
    }

    private void installWindowInsets(View root) {
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            applyWindowInsets(insets);
            return insets;
        });
        root.requestApplyInsets();
    }

    @SuppressWarnings("deprecation")
    private void applyWindowInsets(WindowInsets insets) {
        int top;
        int left;
        int right;
        int bottom;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Insets bar = getInsetsApi30(insets);
            top = bar.top;
            left = bar.left;
            right = bar.right;
            bottom = bar.bottom;
        } else {
            top = insets.getSystemWindowInsetTop();
            left = insets.getSystemWindowInsetLeft();
            right = insets.getSystemWindowInsetRight();
            bottom = insets.getSystemWindowInsetBottom();
        }
        ViewGroup.LayoutParams topParams = topBar.getLayoutParams();
        int targetHeight = dp(56) + top;
        if (topParams.height != targetHeight) {
            topParams.height = targetHeight;
            topBar.setLayoutParams(topParams);
        }
        topBar.setPadding(dp(4) + left, top, dp(16) + right, 0);
        bottomPanel.setPadding(dp(20) + left, dp(16), dp(20) + right, dp(20) + bottom);
    }

    @TargetApi(30)
    private static Insets getInsetsApi30(WindowInsets insets) {
        return insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
    }

    private int dp(int value) {
        return Math.round(value * density);
    }

    private static final Comparator<Size> AREA_COMPARATOR = (a, b) ->
            Long.compare((long) a.getWidth() * a.getHeight(), (long) b.getWidth() * b.getHeight());

    /** Translucent viewfinder mask with a centered rounded cutout and corner brackets. */
    private static final class ViewfinderOverlayView extends View {
        private final Paint scrimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint clearPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint cornerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF boxRect = new RectF();
        private final float cornerRadius;
        private final float bracketLength;

        ViewfinderOverlayView(Context context, int accentColor, float density) {
            super(context);
            setLayerType(View.LAYER_TYPE_SOFTWARE, null);
            scrimPaint.setColor(0x99000000);
            clearPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.CLEAR));
            borderPaint.setStyle(Paint.Style.STROKE);
            borderPaint.setStrokeWidth(density * 1.25f);
            borderPaint.setColor(0x55FFFFFF);
            cornerPaint.setStyle(Paint.Style.STROKE);
            cornerPaint.setStrokeCap(Paint.Cap.ROUND);
            cornerPaint.setStrokeWidth(density * 3.5f);
            cornerPaint.setColor(accentColor);
            cornerRadius = density * 20f;
            bracketLength = density * 28f;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            int width = getWidth();
            int height = getHeight();
            if (width <= 0 || height <= 0) {
                return;
            }
            float boxSize = Math.min(width * 0.72f, height * 0.44f);
            float left = (width - boxSize) / 2f;
            float top = (height - boxSize) / 2f;
            boxRect.set(left, top, left + boxSize, top + boxSize);

            canvas.drawRect(0, 0, width, height, scrimPaint);
            canvas.drawRoundRect(boxRect, cornerRadius, cornerRadius, clearPaint);
            canvas.drawRoundRect(boxRect, cornerRadius, cornerRadius, borderPaint);

            float r = boxRect.right;
            float b = boxRect.bottom;
            float len = Math.min(bracketLength, boxSize * 0.25f);
            // Top-left
            canvas.drawLine(left, top + len, left, top + cornerRadius, cornerPaint);
            canvas.drawLine(left + cornerRadius, top, left + len, top, cornerPaint);
            // Top-right
            canvas.drawLine(r - len, top, r - cornerRadius, top, cornerPaint);
            canvas.drawLine(r, top + cornerRadius, r, top + len, cornerPaint);
            // Bottom-left
            canvas.drawLine(left, b - len, left, b - cornerRadius, cornerPaint);
            canvas.drawLine(left + cornerRadius, b, left + len, b, cornerPaint);
            // Bottom-right
            canvas.drawLine(r - len, b, r - cornerRadius, b, cornerPaint);
            canvas.drawLine(r, b - cornerRadius, r, b - len, cornerPaint);
        }
    }
}
