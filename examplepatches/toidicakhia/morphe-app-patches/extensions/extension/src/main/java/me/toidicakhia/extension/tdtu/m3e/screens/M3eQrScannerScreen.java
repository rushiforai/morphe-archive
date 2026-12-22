package me.toidicakhia.extension.tdtu.m3e.screens;

import android.Manifest;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ImageFormat;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.SurfaceTexture;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.RippleDrawable;
import android.hardware.camera2.CameraCaptureSession;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraDevice;
import android.hardware.camera2.CameraManager;
import android.hardware.camera2.CaptureRequest;
import android.hardware.camera2.params.StreamConfigurationMap;
import android.media.Image;
import android.media.ImageReader;
import android.net.Uri;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.Size;
import android.util.TypedValue;
import android.view.Display;
import android.view.Gravity;
import android.view.Surface;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.io.InputStream;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import me.toidicakhia.extension.tdtu.m3e.M3eColorScheme;
import me.toidicakhia.extension.tdtu.m3e.M3eComponents;
import me.toidicakhia.extension.tdtu.m3e.M3eIcons;
import me.toidicakhia.extension.tdtu.m3e.M3eMotion;
import me.toidicakhia.extension.tdtu.m3e.M3eShapes;
import me.toidicakhia.extension.tdtu.m3e.M3eTypography;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eApiClient;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.ApiResult;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eStrings;
import me.toidicakhia.extension.tdtu.m3e.qr.M3eBarhopperDecoder;
import me.toidicakhia.extension.tdtu.m3e.qr.M3eQrActionRouter;

/**
 * Full-screen Material 3 Expressive native QR & barcode scanner powered by Android Camera2 and
 * the host APK's bundled {@code BarhopperV3} engine, with gallery decoding, manual code entry,
 * and safe TDTU action routing.
 *
 * <p>Never logs scanned tokens, attendance codes, or student PII.
 */
@SuppressWarnings("deprecation")
public final class M3eQrScannerScreen {

    public interface HostBridge {
        void onCloseScanner();

        void onOpenStudentId();

        void onOpenPortalUrl(String title, String url);

        void onOpenClassicQr();

        void onRequestCameraPermission();

        void onLaunchGalleryPicker();

        void onTrackDialog(Dialog dialog);

        void onShowToast(String message);
    }

    private static final int MATCH = ViewGroup.LayoutParams.MATCH_PARENT;
    private static final int WRAP = ViewGroup.LayoutParams.WRAP_CONTENT;

    private static final long MIN_DECODE_INTERVAL_MS = 180L;
    private static final int MAX_GALLERY_DIM_PX = 1600;
    private static final int VIEWFINDER_BG = 0xFF0B0E14;
    private static final int CHROME_PILL_BG = 0xD9151A22;
    private static final int CHROME_DOCK_BG = 0xE8151A22;
    private static final int CHROME_STROKE = 0x33FFFFFF;
    private static final int CHROME_FG = 0xFFF4F7FC;
    private static final int CHROME_FG_MUTED = 0xFFC7D0E0;

    private static final int LOCAL_ICON_TORCH_OFF = 1;
    private static final int LOCAL_ICON_TORCH_ON = 2;
    private static final int LOCAL_ICON_GALLERY = 3;
    private static final int LOCAL_ICON_KEYBOARD = 4;

    private final Activity activity;
    private final Context appContext;
    private final HostBridge bridge;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final M3eBarhopperDecoder decoder = new M3eBarhopperDecoder();
    private final Object decoderInitLock = new Object();
    private final Object decoderUseLock = new Object();
    private volatile boolean decoderInitAttempted = false;
    private volatile int decoderInitFailures = 0;
    private volatile boolean decoderReady = false;
    private final ExecutorService galleryExecutor;
    private final ExecutorService cameraCloseExecutor;
    private final AtomicInteger cameraOpenSeq = new AtomicInteger(0);
    private final Object cameraLock = new Object();

    private M3eColorScheme scheme;
    private int topInsetPx = 0;
    private int bottomInsetPx = 0;

    private volatile boolean open = false;
    private volatile boolean hostPaused = false;
    private volatile boolean destroyed = false;
    private volatile boolean decodingPaused = false;
    private volatile boolean torchEnabled = false;
    private volatile boolean hasFlash = false;
    private volatile long lastDecodeMs = 0L;

    private int sensorOrientation = 90;
    private Size previewSize;
    private Size decodeSize;
    private HandlerThread cameraThread;
    private Handler cameraHandler;
    private CameraDevice cameraDevice;
    private CameraCaptureSession captureSession;
    private ImageReader imageReader;
    private Surface previewSurface;
    private CaptureRequest.Builder previewRequestBuilder;

    // UI views
    private final FrameLayout rootView;
    private final TextureView textureView;
    private final ScannerOverlayView overlayView;
    private final TextView guidelinePill;
    private final FrameLayout stateContainer;
    private final LinearLayout topBar;
    private final FrameLayout backBtn;
    private final TextView titlePill;
    private final FrameLayout torchBtn;
    private final ImageView torchIcon;
    private final LinearLayout dockWrap;
    private final LinearLayout dockCard;

    private TextView galleryLabel;
    private TextView myIdLabel;
    private TextView enterCodeLabel;
    private TextView classicLabel;

    private boolean permissionCardShown = false;
    private boolean permissionDeniedOnce = false;
    private boolean cameraErrorShown = false;
    private Dialog activeDialog;
    private int resultActionGen = 0;

    public M3eQrScannerScreen(Activity activity, M3eColorScheme scheme, HostBridge bridge) {
        this.activity = activity;
        Context app = activity != null ? activity.getApplicationContext() : null;
        this.appContext = app != null ? app : activity;
        this.bridge = bridge;
        this.scheme = scheme != null
                ? scheme
                : M3eColorScheme.resolve(activity, M3eColorScheme.SCHEME_TDTU_EXPRESSIVE, M3eColorScheme.MODE_DARK, true);
        this.galleryExecutor = Executors.newSingleThreadExecutor(new ThreadFactory() {
            @Override
            public Thread newThread(Runnable r) {
                Thread t = new Thread(r, "tdtu-qr-gallery");
                t.setDaemon(true);
                return t;
            }
        });
        this.cameraCloseExecutor = Executors.newSingleThreadExecutor(new ThreadFactory() {
            @Override
            public Thread newThread(Runnable r) {
                Thread t = new Thread(r, "tdtu-qr-close");
                t.setDaemon(true);
                return t;
            }
        });

        rootView = new FrameLayout(activity);
        rootView.setBackgroundColor(VIEWFINDER_BG);
        rootView.setVisibility(View.GONE);
        rootView.setClickable(true);
        rootView.setFocusable(true);
        rootView.setFocusableInTouchMode(true);
        rootView.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View v) {
            }

            @Override
            public void onViewDetachedFromWindow(View v) {
                overlayView.stopSweep();
                stopCamera();
            }
        });

        // Live Camera2 preview surface
        textureView = new TextureView(activity);
        textureView.setSurfaceTextureListener(surfaceListener);
        rootView.addView(textureView, new FrameLayout.LayoutParams(MATCH, MATCH));

        // Scrim + squircle cutout + corner brackets + animated sweep line
        overlayView = new ScannerOverlayView(activity);
        overlayView.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        overlayView.setAccentColor(resolveViewfinderAccent(this.scheme));
        overlayView.setVerticalSafeOffsets(
                M3eComponents.dp(activity, 72),
                M3eComponents.dp(activity, 112)
        );
        rootView.addView(overlayView, new FrameLayout.LayoutParams(MATCH, MATCH));

        // Guideline pill placed cleanly below cutout
        guidelinePill = M3eTypography.text(
                activity,
                TdtuM3eStrings.get("qr_scanner_guideline"),
                M3eTypography.Role.BODY_MEDIUM,
                CHROME_FG
        );
        guidelinePill.setGravity(Gravity.CENTER);
        guidelinePill.setPadding(
                M3eComponents.dp(activity, 16),
                M3eComponents.dp(activity, 9),
                M3eComponents.dp(activity, 16),
                M3eComponents.dp(activity, 9)
        );
        guidelinePill.setBackground(M3eShapes.pillWithStroke(activity, CHROME_PILL_BG, CHROME_STROKE, 1f));
        guidelinePill.setMaxWidth(M3eComponents.dp(activity, 310));
        FrameLayout.LayoutParams glLp = new FrameLayout.LayoutParams(WRAP, WRAP, Gravity.CENTER_HORIZONTAL | Gravity.TOP);
        rootView.addView(guidelinePill, glLp);
        overlayView.setOnCutoutChangedListener(cutoutBottom -> positionGuideline(cutoutBottom));

        // Permission / camera-error card container
        stateContainer = new FrameLayout(activity);
        stateContainer.setVisibility(View.GONE);
        stateContainer.setClickable(false);
        rootView.addView(stateContainer, new FrameLayout.LayoutParams(MATCH, MATCH));

        // Floating top bar
        topBar = M3eComponents.hRow(activity);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        int hPad = M3eComponents.dp(activity, 16);
        topBar.setPadding(hPad, M3eComponents.dp(activity, 12), hPad, M3eComponents.dp(activity, 10));

        backBtn = buildChromeCircleButton(
                M3eIcons.get(activity, M3eIcons.Icon.BACK, 22f, CHROME_FG),
                TdtuM3eStrings.get("back"),
                v -> close()
        );
        topBar.addView(backBtn, new LinearLayout.LayoutParams(
                M3eComponents.dp(activity, 48), M3eComponents.dp(activity, 48)));

        FrameLayout titleCenter = new FrameLayout(activity);
        titlePill = M3eTypography.text(
                activity,
                TdtuM3eStrings.get("qr_scanner_title"),
                M3eTypography.Role.TITLE_SMALL,
                CHROME_FG
        );
        titlePill.setSingleLine(true);
        titlePill.setEllipsize(TextUtils.TruncateAt.END);
        titlePill.setGravity(Gravity.CENTER);
        titlePill.setPadding(
                M3eComponents.dp(activity, 18),
                M3eComponents.dp(activity, 10),
                M3eComponents.dp(activity, 18),
                M3eComponents.dp(activity, 10)
        );
        titlePill.setBackground(M3eShapes.pillWithStroke(activity, CHROME_PILL_BG, CHROME_STROKE, 1f));
        FrameLayout.LayoutParams tpLp = new FrameLayout.LayoutParams(WRAP, WRAP, Gravity.CENTER);
        titleCenter.addView(titlePill, tpLp);
        topBar.addView(titleCenter, new LinearLayout.LayoutParams(0, WRAP, 1f));

        torchBtn = new FrameLayout(activity);
        int btnSz = M3eComponents.dp(activity, 48);
        torchBtn.setMinimumWidth(btnSz);
        torchBtn.setMinimumHeight(btnSz);
        torchIcon = new ImageView(activity);
        FrameLayout.LayoutParams tiLp = new FrameLayout.LayoutParams(
                M3eComponents.dp(activity, 22), M3eComponents.dp(activity, 22), Gravity.CENTER);
        torchBtn.addView(torchIcon, tiLp);
        M3eMotion.attachSpringPress(torchBtn, 0.90f);
        torchBtn.setOnClickListener(v -> toggleTorch());
        setTorchButtonVisible(false);
        topBar.addView(torchBtn, new LinearLayout.LayoutParams(btnSz, btnSz));

        FrameLayout.LayoutParams topLp = new FrameLayout.LayoutParams(MATCH, WRAP, Gravity.TOP);
        rootView.addView(topBar, topLp);

        // Floating bottom expressive dock (always visible and usable without camera)
        dockWrap = M3eComponents.col(activity);
        dockWrap.setGravity(Gravity.CENTER_HORIZONTAL);
        dockWrap.setPadding(hPad, M3eComponents.dp(activity, 8), hPad, M3eComponents.dp(activity, 16));

        dockCard = M3eComponents.hRow(activity);
        dockCard.setGravity(Gravity.CENTER);
        dockCard.setElevation(M3eComponents.dpF(activity, 10f));
        dockCard.setPadding(
                M3eComponents.dp(activity, 6),
                M3eComponents.dp(activity, 6),
                M3eComponents.dp(activity, 6),
                M3eComponents.dp(activity, 6)
        );
        dockCard.setBackground(M3eShapes.roundedRectWithStroke(activity, CHROME_DOCK_BG, 28f, CHROME_STROKE, 1f));

        View galleryItem = buildDockAction(
                createScannerIcon(activity, LOCAL_ICON_GALLERY, 20f, CHROME_FG),
                TdtuM3eStrings.get("qr_scanner_gallery"),
                label -> galleryLabel = label,
                v -> {
                    if (bridge != null) {
                        bridge.onLaunchGalleryPicker();
                    }
                }
        );
        View myIdItem = buildDockAction(
                M3eIcons.get(activity, M3eIcons.Icon.BARCODE, 20f, CHROME_FG),
                TdtuM3eStrings.get("qr_scanner_my_id"),
                label -> myIdLabel = label,
                v -> {
                    close();
                    if (bridge != null) {
                        bridge.onOpenStudentId();
                    }
                }
        );
        View enterCodeItem = buildDockAction(
                createScannerIcon(activity, LOCAL_ICON_KEYBOARD, 20f, CHROME_FG),
                TdtuM3eStrings.get("qr_scanner_enter_code"),
                label -> enterCodeLabel = label,
                v -> showManualCodeInputSheet()
        );
        View classicItem = buildDockAction(
                M3eIcons.get(activity, M3eIcons.Icon.CLASSIC_APP, 20f, CHROME_FG),
                TdtuM3eStrings.get("qr_scanner_classic"),
                label -> classicLabel = label,
                v -> {
                    close();
                    if (bridge != null) {
                        bridge.onOpenClassicQr();
                    }
                }
        );

        dockCard.addView(galleryItem, new LinearLayout.LayoutParams(0, WRAP, 1f));
        dockCard.addView(myIdItem, new LinearLayout.LayoutParams(0, WRAP, 1f));
        dockCard.addView(enterCodeItem, new LinearLayout.LayoutParams(0, WRAP, 1f));
        dockCard.addView(classicItem, new LinearLayout.LayoutParams(0, WRAP, 1f));

        dockWrap.addView(dockCard, new LinearLayout.LayoutParams(MATCH, WRAP));
        FrameLayout.LayoutParams dockLp = new FrameLayout.LayoutParams(MATCH, WRAP, Gravity.BOTTOM);
        rootView.addView(dockWrap, dockLp);

        updateTorchButtonUi();
        applyInsetsToViews();
    }

    public View getRootView() {
        return rootView;
    }

    public void setInsets(int topInsetPx, int bottomInsetPx) {
        this.topInsetPx = Math.max(0, topInsetPx);
        this.bottomInsetPx = Math.max(0, bottomInsetPx);
        applyInsetsToViews();
        if (overlayView != null) {
            overlayView.setVerticalSafeOffsets(
                    this.topInsetPx + M3eComponents.dp(activity, 72),
                    this.bottomInsetPx + M3eComponents.dp(activity, 112)
            );
        }
    }

    public void open() {
        if (destroyed || isActivityDead()) {
            return;
        }
        refreshLocalizedStrings();
        open = true;
        decodingPaused = false;
        hostPaused = false;
        rootView.setVisibility(View.VISIBLE);
        rootView.bringToFront();
        rootView.requestFocus();
        applyInsetsToViews();
        syncCameraAndState();
    }

    public void close() {
        boolean wasOpen = open;
        open = false;
        decodingPaused = true;
        overlayView.stopSweep();
        dismissActiveDialogQuietly();
        stopCamera();
        rootView.setVisibility(View.GONE);
        if (wasOpen && bridge != null && !destroyed) {
            bridge.onCloseScanner();
        }
    }

    public boolean isOpen() {
        return open && rootView.getVisibility() == View.VISIBLE;
    }

    public void onHostPaused() {
        hostPaused = true;
        overlayView.stopSweep();
        stopCamera();
    }

    public void onHostResumed() {
        hostPaused = false;
        if (open && !destroyed && !isActivityDead()) {
            syncCameraAndState();
        }
    }

    public void onThemeChanged(M3eColorScheme newScheme) {
        if (newScheme == null) {
            return;
        }
        this.scheme = newScheme;
        refreshLocalizedStrings();
        overlayView.setAccentColor(resolveViewfinderAccent(newScheme));
        updateTorchButtonUi();
        if (permissionCardShown) {
            showPermissionCard();
        } else if (cameraErrorShown) {
            showCameraErrorCard();
        }
    }

    public void onPermissionResult(int requestCode, String[] permissions, int[] grantResults) {
        if (destroyed) {
            return;
        }
        boolean relatesToCamera = false;
        boolean granted = false;
        if (permissions != null && grantResults != null) {
            int n = Math.min(permissions.length, grantResults.length);
            for (int i = 0; i < n; i++) {
                if (Manifest.permission.CAMERA.equals(permissions[i])) {
                    relatesToCamera = true;
                    granted = grantResults[i] == PackageManager.PERMISSION_GRANTED;
                    break;
                }
            }
        }
        if (!relatesToCamera && grantResults != null && grantResults.length > 0) {
            granted = hasCameraPermission();
            relatesToCamera = true;
        }
        if (!relatesToCamera || !open) {
            return;
        }
        if (granted) {
            permissionDeniedOnce = false;
            hideStateCard();
            syncCameraAndState();
        } else {
            permissionDeniedOnce = true;
            stopCamera();
            showPermissionCard();
        }
    }

    private enum GalleryDecodeStatus {
        OK,
        NO_CODE,
        IMAGE_READ_ERROR,
        DECODER_ERROR
    }

    public void onImagePicked(final Uri uri) {
        if (uri == null || destroyed || isActivityDead()) {
            return;
        }
        final Context appCtx = activity.getApplicationContext();
        galleryExecutor.execute(() -> {
            Bitmap bmp = null;
            List<M3eBarhopperDecoder.DecodedCode> codes = null;
            GalleryDecodeStatus status = GalleryDecodeStatus.NO_CODE;
            try {
                bmp = decodeDownsampledBitmap(appCtx, uri, MAX_GALLERY_DIM_PX);
                if (bmp == null) {
                    status = GalleryDecodeStatus.IMAGE_READ_ERROR;
                } else if (!destroyed && !ensureDecoderReady(appCtx)) {
                    status = GalleryDecodeStatus.DECODER_ERROR;
                } else if (!destroyed) {
                    synchronized (decoderUseLock) {
                        if (!destroyed && decoderReady) {
                            codes = decoder.decodeBitmap(bmp);
                        } else {
                            status = GalleryDecodeStatus.DECODER_ERROR;
                        }
                    }
                }
            } catch (Throwable ignored) {
                status = (bmp == null) ? GalleryDecodeStatus.IMAGE_READ_ERROR : GalleryDecodeStatus.DECODER_ERROR;
                codes = null;
            } finally {
                if (bmp != null && !bmp.isRecycled()) {
                    try {
                        bmp.recycle();
                    } catch (Throwable ignored) {
                    }
                }
            }

            final String decoded = firstDecodedValue(codes);
            final GalleryDecodeStatus finalStatus = !TextUtils.isEmpty(decoded) ? GalleryDecodeStatus.OK : status;
            mainHandler.post(() -> {
                if (destroyed || !open || isActivityDead()) {
                    return;
                }
                if (finalStatus == GalleryDecodeStatus.OK) {
                    handleDecodedRawValue(decoded);
                } else if (finalStatus == GalleryDecodeStatus.IMAGE_READ_ERROR) {
                    showToast(TdtuM3eStrings.get("qr_gallery_read_error"));
                } else if (finalStatus == GalleryDecodeStatus.DECODER_ERROR) {
                    showToast(TdtuM3eStrings.get("qr_decoder_error"));
                } else {
                    showToast(TdtuM3eStrings.get("qr_scanner_no_qr_in_image"));
                }
            });
        });
    }

    public void destroy() {
        if (destroyed) {
            return;
        }
        destroyed = true;
        open = false;
        decodingPaused = true;
        resultActionGen++;
        overlayView.stopSweep();
        dismissActiveDialogQuietly();
        stopCamera();
        rootView.setVisibility(View.GONE);
        try {
            galleryExecutor.shutdownNow();
        } catch (Throwable ignored) {
        }
        try {
            cameraCloseExecutor.shutdown();
        } catch (Throwable ignored) {
        }
        synchronized (decoderUseLock) {
            decoderReady = false;
            try {
                decoder.close();
            } catch (Throwable ignored) {
            }
        }
    }

    // -------------------------------------------------------------------------
    // State & Camera2 Pipeline
    // -------------------------------------------------------------------------

    private void syncCameraAndState() {
        if (!open || hostPaused || destroyed || isActivityDead()) {
            return;
        }
        if (!hasCameraPermission()) {
            stopCamera();
            showPermissionCard();
            return;
        }
        hideStateCard();
        overlayView.setVisibility(View.VISIBLE);
        guidelinePill.setVisibility(View.VISIBLE);
        textureView.setVisibility(View.VISIBLE);
        if (!decodingPaused && M3eMotion.areAnimationsEnabled()) {
            overlayView.startSweep();
        } else {
            overlayView.stopSweep();
        }
        if (textureView.isAvailable()) {
            startCamera();
        }
    }

    private boolean hasCameraPermission() {
        try {
            return activity.checkSelfPermission(Manifest.permission.CAMERA)
                    == PackageManager.PERMISSION_GRANTED;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private void startCamera() {
        if (!open || hostPaused || destroyed || isActivityDead() || !hasCameraPermission()) {
            return;
        }
        final int seq = cameraOpenSeq.incrementAndGet();
        synchronized (cameraLock) {
            closeCameraObjectsLocked();
            ensureCameraThreadLocked();
        }

        CameraManager manager;
        try {
            manager = (CameraManager) activity.getSystemService(Context.CAMERA_SERVICE);
        } catch (Throwable ignored) {
            manager = null;
        }
        if (manager == null) {
            onCameraUnavailable(seq);
            return;
        }

        String chosenId = null;
        boolean flashAvailable = false;
        int orientation = 90;
        Size chosenPreview = null;
        Size chosenDecode = null;

        try {
            String[] ids = manager.getCameraIdList();
            if (ids == null || ids.length == 0) {
                onCameraUnavailable(seq);
                return;
            }
            String fallbackFront = null;
            String fallbackAny = ids[0];
            for (String id : ids) {
                CameraCharacteristics chars = manager.getCameraCharacteristics(id);
                Integer facing = chars.get(CameraCharacteristics.LENS_FACING);
                if (facing != null && facing == CameraCharacteristics.LENS_FACING_BACK) {
                    chosenId = id;
                    break;
                }
                if (fallbackFront == null && facing != null && facing == CameraCharacteristics.LENS_FACING_FRONT) {
                    fallbackFront = id;
                }
            }
            if (chosenId == null) {
                chosenId = fallbackFront != null ? fallbackFront : fallbackAny;
            }
            CameraCharacteristics chars = manager.getCameraCharacteristics(chosenId);
            Boolean flash = chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE);
            flashAvailable = Boolean.TRUE.equals(flash);
            Integer orient = chars.get(CameraCharacteristics.SENSOR_ORIENTATION);
            if (orient != null) {
                orientation = orient;
            }
            StreamConfigurationMap map = chars.get(CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP);
            if (map != null) {
                chosenPreview = choosePreviewSize(
                        map.getOutputSizes(SurfaceTexture.class),
                        textureView.getWidth(),
                        textureView.getHeight()
                );
                chosenDecode = chooseDecodeSize(map.getOutputSizes(ImageFormat.YUV_420_888));
            }
        } catch (Throwable ignored) {
            onCameraUnavailable(seq);
            return;
        }

        if (chosenId == null || chosenPreview == null || chosenDecode == null) {
            onCameraUnavailable(seq);
            return;
        }

        this.hasFlash = flashAvailable;
        this.sensorOrientation = orientation;
        this.previewSize = chosenPreview;
        this.decodeSize = chosenDecode;
        this.torchEnabled = false;

        mainHandler.post(() -> {
            if (seq == cameraOpenSeq.get()) {
                setTorchButtonVisible(hasFlash);
                updateTorchButtonUi();
                applyPreviewTransform(textureView.getWidth(), textureView.getHeight());
            }
        });

        final Handler bgHandler;
        final ImageReader reader;
        synchronized (cameraLock) {
            if (seq != cameraOpenSeq.get() || !open || hostPaused || destroyed) {
                return;
            }
            bgHandler = cameraHandler;
            if (bgHandler == null) {
                onCameraUnavailable(seq);
                return;
            }
            try {
                reader = ImageReader.newInstance(
                        chosenDecode.getWidth(),
                        chosenDecode.getHeight(),
                        ImageFormat.YUV_420_888,
                        2
                );
                reader.setOnImageAvailableListener(this::onFrameAvailable, bgHandler);
                this.imageReader = reader;
            } catch (Throwable ignored) {
                onCameraUnavailable(seq);
                return;
            }
        }

        final CameraManager cm = manager;
        final String cameraId = chosenId;
        bgHandler.post(() -> {
            if (seq != cameraOpenSeq.get() || !open || hostPaused || destroyed) {
                return;
            }
            ensureDecoderReady(appContext);
            try {
                if (!hasCameraPermission()) {
                    return;
                }
                cm.openCamera(cameraId, new CameraDevice.StateCallback() {
                    @Override
                    public void onOpened(CameraDevice device) {
                        if (seq != cameraOpenSeq.get() || !open || hostPaused || destroyed) {
                            closeDeviceQuietly(device);
                            return;
                        }
                        synchronized (cameraLock) {
                            if (seq != cameraOpenSeq.get() || !open || hostPaused || destroyed) {
                                closeDeviceQuietly(device);
                                return;
                            }
                            cameraDevice = device;
                        }
                        createPreviewSession(seq, device);
                    }

                    @Override
                    public void onDisconnected(CameraDevice device) {
                        closeDeviceQuietly(device);
                        synchronized (cameraLock) {
                            if (cameraDevice == device) {
                                cameraDevice = null;
                            }
                        }
                    }

                    @Override
                    public void onError(CameraDevice device, int error) {
                        closeDeviceQuietly(device);
                        synchronized (cameraLock) {
                            if (cameraDevice == device) {
                                cameraDevice = null;
                            }
                        }
                        onCameraUnavailable(seq);
                    }
                }, bgHandler);
            } catch (Throwable ignored) {
                onCameraUnavailable(seq);
            }
        });
    }

    private void createPreviewSession(final int seq, final CameraDevice device) {
        if (seq != cameraOpenSeq.get() || !open || hostPaused || destroyed) {
            closeDeviceQuietly(device);
            return;
        }
        SurfaceTexture st = textureView.getSurfaceTexture();
        final ImageReader reader;
        final Handler bgHandler;
        final Size pSize = previewSize;
        synchronized (cameraLock) {
            reader = imageReader;
            bgHandler = cameraHandler;
        }
        if (st == null || reader == null || bgHandler == null || pSize == null) {
            onCameraUnavailable(seq);
            return;
        }

        Surface localSurface = null;
        boolean surfaceOwned = false;
        try {
            st.setDefaultBufferSize(pSize.getWidth(), pSize.getHeight());
            final Surface surface = new Surface(st);
            localSurface = surface;
            final Surface readerSurface = reader.getSurface();
            final CaptureRequest.Builder builder = device.createCaptureRequest(CameraDevice.TEMPLATE_PREVIEW);
            builder.addTarget(surface);
            builder.addTarget(readerSurface);
            builder.set(CaptureRequest.CONTROL_MODE, CaptureRequest.CONTROL_MODE_AUTO);
            applyContinuousAutofocusIfSupported(device.getId(), builder);
            builder.set(
                    CaptureRequest.FLASH_MODE,
                    (torchEnabled && hasFlash) ? CaptureRequest.FLASH_MODE_TORCH : CaptureRequest.FLASH_MODE_OFF
            );

            synchronized (cameraLock) {
                if (seq != cameraOpenSeq.get() || !open || hostPaused || destroyed) {
                    releaseSurfaceQuietly(surface);
                    surfaceOwned = true;
                    return;
                }
                if (previewSurface != null && previewSurface != surface) {
                    releaseSurfaceQuietly(previewSurface);
                }
                previewSurface = surface;
                previewRequestBuilder = builder;
                surfaceOwned = true;
            }

            device.createCaptureSession(
                    Arrays.asList(surface, readerSurface),
                    new CameraCaptureSession.StateCallback() {
                        @Override
                        public void onConfigured(CameraCaptureSession session) {
                            if (seq != cameraOpenSeq.get() || !open || hostPaused || destroyed) {
                                closeSessionQuietly(session);
                                return;
                            }
                            synchronized (cameraLock) {
                                if (seq != cameraOpenSeq.get() || !open || hostPaused || destroyed) {
                                    closeSessionQuietly(session);
                                    return;
                                }
                                captureSession = session;
                                try {
                                    session.setRepeatingRequest(builder.build(), null, bgHandler);
                                } catch (Throwable ignored) {
                                    onCameraUnavailable(seq);
                                }
                            }
                        }

                        @Override
                        public void onConfigureFailed(CameraCaptureSession session) {
                            closeSessionQuietly(session);
                            onCameraUnavailable(seq);
                        }
                    },
                    bgHandler
            );
        } catch (Throwable ignored) {
            if (!surfaceOwned && localSurface != null) {
                releaseSurfaceQuietly(localSurface);
            }
            onCameraUnavailable(seq);
        }
    }

    private void applyContinuousAutofocusIfSupported(String cameraId, CaptureRequest.Builder builder) {
        try {
            CameraManager cm = (CameraManager) activity.getSystemService(Context.CAMERA_SERVICE);
            if (cm == null) {
                return;
            }
            CameraCharacteristics chars = cm.getCameraCharacteristics(cameraId);
            int[] modes = chars.get(CameraCharacteristics.CONTROL_AF_AVAILABLE_MODES);
            if (modes != null) {
                for (int mode : modes) {
                    if (mode == CaptureRequest.CONTROL_AF_MODE_CONTINUOUS_PICTURE) {
                        builder.set(CaptureRequest.CONTROL_AF_MODE, CaptureRequest.CONTROL_AF_MODE_CONTINUOUS_PICTURE);
                        return;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private void onFrameAvailable(ImageReader reader) {
        Image image = null;
        try {
            image = reader.acquireLatestImage();
            if (image == null) {
                return;
            }
            if (!open || hostPaused || destroyed || decodingPaused) {
                return;
            }
            if (!ensureDecoderReady(appContext)) {
                return;
            }
            long now = SystemClock.elapsedRealtime();
            if (now - lastDecodeMs < MIN_DECODE_INTERVAL_MS) {
                return;
            }
            lastDecodeMs = now;
            byte[] nv21 = M3eBarhopperDecoder.yuv420888ToNv21(image);
            int w = image.getWidth();
            int h = image.getHeight();
            if (nv21 == null || w <= 0 || h <= 0) {
                return;
            }
            List<M3eBarhopperDecoder.DecodedCode> codes;
            synchronized (decoderUseLock) {
                if (destroyed || !open || hostPaused || decodingPaused || !decoderReady) {
                    return;
                }
                codes = decoder.decodeNv21(nv21, w, h);
            }
            final String decoded = firstDecodedValue(codes);
            if (!TextUtils.isEmpty(decoded) && open && !hostPaused && !destroyed && !decodingPaused) {
                decodingPaused = true;
                mainHandler.post(() -> {
                    if (!destroyed && open && !isActivityDead()) {
                        handleDecodedRawValue(decoded);
                    }
                });
            }
        } catch (Throwable ignored) {
        } finally {
            if (image != null) {
                try {
                    image.close();
                } catch (Throwable ignored) {
                }
            }
        }
    }

    private boolean ensureDecoderReady(Context ctx) {
        if (decoderReady) {
            return true;
        }
        synchronized (decoderInitLock) {
            if (decoderReady) {
                return true;
            }
            if ((decoderInitAttempted && decoderInitFailures >= 3) || destroyed) {
                return false;
            }
            boolean ok = false;
            try {
                Context target = ctx != null ? ctx.getApplicationContext() : appContext;
                if (target == null) {
                    target = ctx != null ? ctx : appContext;
                }
                synchronized (decoderUseLock) {
                    if (destroyed) {
                        return false;
                    }
                    ok = decoder.init(target);
                }
            } catch (Throwable ignored) {
                ok = false;
            }
            if (ok && !destroyed) {
                decoderInitAttempted = true;
                decoderReady = true;
            } else {
                decoderInitFailures++;
                if (decoderInitFailures >= 3) {
                    decoderInitAttempted = true;
                }
                decoderReady = false;
            }
            return decoderReady;
        }
    }

    private void onCameraUnavailable(final int seq) {
        mainHandler.post(() -> {
            if (destroyed || !open || seq != cameraOpenSeq.get()) {
                return;
            }
            stopCamera();
            showCameraErrorCard();
        });
    }

    private void toggleTorch() {
        if (!hasFlash) {
            return;
        }
        final boolean prev = torchEnabled;
        final boolean next = !prev;
        torchEnabled = next;
        updateTorchButtonUi();
        synchronized (cameraLock) {
            if (captureSession != null && previewRequestBuilder != null && cameraHandler != null) {
                try {
                    previewRequestBuilder.set(
                            CaptureRequest.FLASH_MODE,
                            next ? CaptureRequest.FLASH_MODE_TORCH : CaptureRequest.FLASH_MODE_OFF
                    );
                    captureSession.setRepeatingRequest(previewRequestBuilder.build(), null, cameraHandler);
                } catch (Throwable ignored) {
                    torchEnabled = prev;
                    mainHandler.post(() -> {
                        if (!destroyed) {
                            updateTorchButtonUi();
                            showToast(TdtuM3eStrings.get("error_generic"));
                        }
                    });
                }
            }
        }
    }

    private void stopCamera() {
        cameraOpenSeq.incrementAndGet();
        torchEnabled = false;
        final CameraCaptureSession session;
        final CameraDevice device;
        final ImageReader reader;
        final Surface surface;
        final HandlerThread threadToQuit;
        synchronized (cameraLock) {
            session = captureSession;
            captureSession = null;
            device = cameraDevice;
            cameraDevice = null;
            reader = imageReader;
            imageReader = null;
            surface = previewSurface;
            previewSurface = null;
            previewRequestBuilder = null;
            threadToQuit = cameraThread;
            cameraThread = null;
            cameraHandler = null;
        }
        if (session != null || device != null || reader != null || surface != null || threadToQuit != null) {
            Runnable closeTask = () -> {
                closeSessionQuietly(session);
                closeDeviceQuietly(device);
                if (reader != null) {
                    try {
                        reader.close();
                    } catch (Throwable ignored) {
                    }
                }
                releaseSurfaceQuietly(surface);
                if (threadToQuit != null) {
                    try {
                        threadToQuit.quitSafely();
                    } catch (Throwable ignored) {
                    }
                }
            };
            try {
                cameraCloseExecutor.execute(closeTask);
            } catch (Throwable ignored) {
                new Thread(closeTask, "tdtu-qr-close-fb").start();
            }
        }
        mainHandler.post(() -> {
            if (!destroyed) {
                updateTorchButtonUi();
            }
        });
    }

    private void ensureCameraThreadLocked() {
        if (cameraThread == null || !cameraThread.isAlive()) {
            cameraThread = new HandlerThread("tdtu-qr-camera");
            cameraThread.start();
            cameraHandler = new Handler(cameraThread.getLooper());
        }
    }

    private void closeCameraObjectsLocked() {
        CameraCaptureSession session = captureSession;
        captureSession = null;
        CameraDevice device = cameraDevice;
        cameraDevice = null;
        ImageReader reader = imageReader;
        imageReader = null;
        Surface surface = previewSurface;
        previewSurface = null;
        previewRequestBuilder = null;

        closeSessionQuietly(session);
        closeDeviceQuietly(device);
        if (reader != null) {
            try {
                reader.close();
            } catch (Throwable ignored) {
            }
        }
        releaseSurfaceQuietly(surface);
    }

    private static void closeSessionQuietly(CameraCaptureSession session) {
        if (session != null) {
            try {
                session.close();
            } catch (Throwable ignored) {
            }
        }
    }

    private static void closeDeviceQuietly(CameraDevice device) {
        if (device != null) {
            try {
                device.close();
            } catch (Throwable ignored) {
            }
        }
    }

    private static void releaseSurfaceQuietly(Surface surface) {
        if (surface != null) {
            try {
                surface.release();
            } catch (Throwable ignored) {
            }
        }
    }

    private final TextureView.SurfaceTextureListener surfaceListener = new TextureView.SurfaceTextureListener() {
        @Override
        public void onSurfaceTextureAvailable(SurfaceTexture surface, int width, int height) {
            applyPreviewTransform(width, height);
            if (open && !hostPaused && !destroyed && hasCameraPermission() && !cameraErrorShown) {
                startCamera();
            }
        }

        @Override
        public void onSurfaceTextureSizeChanged(SurfaceTexture surface, int width, int height) {
            applyPreviewTransform(width, height);
        }

        @Override
        public boolean onSurfaceTextureDestroyed(SurfaceTexture surface) {
            stopCamera();
            return true;
        }

        @Override
        public void onSurfaceTextureUpdated(SurfaceTexture surface) {
        }
    };

    private void applyPreviewTransform(int viewW, int viewH) {
        Size pSize = previewSize;
        if (pSize == null || viewW <= 0 || viewH <= 0) {
            return;
        }
        int bufW = pSize.getWidth();
        int bufH = pSize.getHeight();
        if (bufW <= 0 || bufH <= 0) {
            return;
        }
        int displayDeg = 0;
        try {
            Display display = activity.getWindowManager().getDefaultDisplay();
            if (display != null) {
                int rot = display.getRotation();
                if (rot == Surface.ROTATION_90) {
                    displayDeg = 90;
                } else if (rot == Surface.ROTATION_180) {
                    displayDeg = 180;
                } else if (rot == Surface.ROTATION_270) {
                    displayDeg = 270;
                }
            }
        } catch (Throwable ignored) {
        }

        Matrix matrix = new Matrix();
        float cx = viewW * 0.5f;
        float cy = viewH * 0.5f;

        if (displayDeg == 90 || displayDeg == 270) {
            RectF viewRect = new RectF(0f, 0f, viewW, viewH);
            RectF bufferRect = new RectF(0f, 0f, bufH, bufW);
            bufferRect.offset(cx - bufferRect.centerX(), cy - bufferRect.centerY());
            matrix.setRectToRect(viewRect, bufferRect, Matrix.ScaleToFit.FILL);
            float scale = Math.max((float) viewH / bufH, (float) viewW / bufW);
            matrix.postScale(scale, scale, cx, cy);
            matrix.postRotate(displayDeg == 90 ? 270f : 90f, cx, cy);
        } else {
            boolean swap = (sensorOrientation == 90 || sensorOrientation == 270);
            float contentW = swap ? bufH : bufW;
            float contentH = swap ? bufW : bufH;
            float contentAspect = contentW / contentH;
            float viewAspect = (float) viewW / viewH;
            float sx;
            float sy;
            if (contentAspect > viewAspect) {
                sx = contentAspect / viewAspect;
                sy = 1f;
            } else {
                sx = 1f;
                sy = viewAspect / contentAspect;
            }
            matrix.setScale(sx, sy, cx, cy);
            if (displayDeg == 180) {
                matrix.postRotate(180f, cx, cy);
            }
        }
        textureView.setTransform(matrix);
    }

    private static Size choosePreviewSize(Size[] sizes, int viewW, int viewH) {
        if (sizes == null || sizes.length == 0) {
            return null;
        }
        float targetAspect = (viewW > 0 && viewH > 0)
                ? Math.max((float) viewW / viewH, (float) viewH / viewW)
                : 16f / 9f;
        Size best = null;
        float bestScore = Float.MAX_VALUE;
        for (Size s : sizes) {
            if (s == null || s.getWidth() <= 0 || s.getHeight() <= 0) {
                continue;
            }
            int longSide = Math.max(s.getWidth(), s.getHeight());
            int shortSide = Math.min(s.getWidth(), s.getHeight());
            if (longSide > 1920 || shortSide > 1080) {
                continue;
            }
            float aspect = (float) longSide / shortSide;
            float aspectDiff = Math.abs(aspect - targetAspect);
            float areaPenalty = Math.abs(1280f * 720f - (longSide * (float) shortSide)) / (1280f * 720f) * 0.25f;
            float score = aspectDiff + areaPenalty;
            if (score < bestScore) {
                bestScore = score;
                best = s;
            }
        }
        return best != null ? best : sizes[0];
    }

    private static Size chooseDecodeSize(Size[] sizes) {
        if (sizes == null || sizes.length == 0) {
            return null;
        }
        Size bestPreferred = null;
        long bestPreferredArea = 0L;
        Size bestFallback = null;
        long bestFallbackDiff = Long.MAX_VALUE;
        long targetArea = 960L * 720L;

        for (Size s : sizes) {
            if (s == null || s.getWidth() <= 0 || s.getHeight() <= 0) {
                continue;
            }
            int longSide = Math.max(s.getWidth(), s.getHeight());
            int shortSide = Math.min(s.getWidth(), s.getHeight());
            long area = (long) longSide * shortSide;
            if (longSide >= 640 && longSide <= 1280 && shortSide >= 480 && shortSide <= 720) {
                if (area > bestPreferredArea) {
                    bestPreferredArea = area;
                    bestPreferred = s;
                }
            }
            long diff = Math.abs(area - targetArea);
            if (diff < bestFallbackDiff) {
                bestFallbackDiff = diff;
                bestFallback = s;
            }
        }
        return bestPreferred != null ? bestPreferred : (bestFallback != null ? bestFallback : sizes[0]);
    }

    // -------------------------------------------------------------------------
    // Gallery Decode
    // -------------------------------------------------------------------------

    private static Bitmap decodeDownsampledBitmap(Context ctx, Uri uri, int maxDimPx) {
        if (ctx == null || uri == null) {
            return null;
        }
        ContentResolver resolver = ctx.getContentResolver();
        if (resolver == null) {
            return null;
        }
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        InputStream metaStream = null;
        try {
            metaStream = resolver.openInputStream(uri);
            if (metaStream == null) {
                return null;
            }
            BitmapFactory.decodeStream(metaStream, null, bounds);
        } catch (Throwable ignored) {
            return null;
        } finally {
            closeQuietly(metaStream);
        }

        int srcW = bounds.outWidth;
        int srcH = bounds.outHeight;
        if (srcW <= 0 || srcH <= 0) {
            return null;
        }

        int sampleSize = 1;
        while ((srcW / sampleSize) > maxDimPx * 2 || (srcH / sampleSize) > maxDimPx * 2) {
            sampleSize *= 2;
        }

        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inSampleSize = sampleSize;
        opts.inPreferredConfig = Bitmap.Config.ARGB_8888;
        InputStream dataStream = null;
        Bitmap decoded = null;
        try {
            dataStream = resolver.openInputStream(uri);
            if (dataStream == null) {
                return null;
            }
            decoded = BitmapFactory.decodeStream(dataStream, null, opts);
        } catch (Throwable ignored) {
            return null;
        } finally {
            closeQuietly(dataStream);
        }

        if (decoded == null) {
            return null;
        }
        int w = decoded.getWidth();
        int h = decoded.getHeight();
        int maxSide = Math.max(w, h);
        if (maxSide > maxDimPx && w > 0 && h > 0) {
            float scale = (float) maxDimPx / maxSide;
            int nw = Math.max(1, Math.round(w * scale));
            int nh = Math.max(1, Math.round(h * scale));
            try {
                Bitmap scaled = Bitmap.createScaledBitmap(decoded, nw, nh, true);
                if (scaled != decoded) {
                    decoded.recycle();
                }
                return scaled;
            } catch (Throwable ignored) {
                return decoded;
            }
        }
        return decoded;
    }

    private static void closeQuietly(InputStream in) {
        if (in != null) {
            try {
                in.close();
            } catch (Throwable ignored) {
            }
        }
    }

    private static String firstDecodedValue(List<M3eBarhopperDecoder.DecodedCode> codes) {
        if (codes == null || codes.isEmpty()) {
            return "";
        }
        for (M3eBarhopperDecoder.DecodedCode code : codes) {
            if (code == null) {
                continue;
            }
            if (code.rawValue != null && !code.rawValue.trim().isEmpty()) {
                return code.rawValue.trim();
            }
            if (code.displayValue != null && !code.displayValue.trim().isEmpty()) {
                return code.displayValue.trim();
            }
        }
        return "";
    }

    // -------------------------------------------------------------------------
    // Permission & Error Cards
    // -------------------------------------------------------------------------

    private boolean isCameraPermissionPermanentlyDenied() {
        if (!permissionDeniedOnce || activity == null) {
            return false;
        }
        try {
            return !activity.shouldShowRequestPermissionRationale(Manifest.permission.CAMERA);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private void openAppSettings() {
        try {
            Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
            intent.setData(Uri.fromParts("package", activity.getPackageName(), null));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            activity.startActivity(intent);
        } catch (Throwable ignored) {
            showToast(TdtuM3eStrings.get("error_generic"));
        }
    }

    private void showPermissionCard() {
        permissionCardShown = true;
        cameraErrorShown = false;
        overlayView.stopSweep();
        overlayView.setVisibility(View.GONE);
        guidelinePill.setVisibility(View.GONE);
        textureView.setVisibility(View.INVISIBLE);
        setTorchButtonVisible(false);

        final boolean permanentlyDenied = isCameraPermissionPermanentlyDenied();
        LinearLayout card = buildCenteredStateCard(
                M3eShapes.ShapeType.COOKIE_7,
                scheme.primaryContainer,
                M3eIcons.get(activity, M3eIcons.Icon.SHIELD, 28f, scheme.onPrimaryContainer),
                TdtuM3eStrings.get("qr_scanner_perm_title"),
                TdtuM3eStrings.get(permanentlyDenied ? "qr_perm_permanent_msg" : "qr_scanner_perm_sub"),
                TdtuM3eStrings.get(permanentlyDenied ? "qr_perm_settings_cta" : "qr_scanner_perm_grant"),
                scheme.primary,
                scheme.onPrimary,
                v -> {
                    if (permanentlyDenied) {
                        openAppSettings();
                    } else if (bridge != null) {
                        bridge.onRequestCameraPermission();
                    }
                }
        );
        mountStateCard(card);
    }

    private void showCameraErrorCard() {
        permissionCardShown = false;
        cameraErrorShown = true;
        overlayView.stopSweep();
        overlayView.setVisibility(View.GONE);
        guidelinePill.setVisibility(View.GONE);
        textureView.setVisibility(View.INVISIBLE);
        setTorchButtonVisible(false);

        LinearLayout card = buildCenteredStateCard(
                M3eShapes.ShapeType.ARCH,
                scheme.errorContainer,
                M3eIcons.get(activity, M3eIcons.Icon.ERROR, 28f, scheme.onErrorContainer),
                TdtuM3eStrings.get("qr_scanner_camera_error"),
                TdtuM3eStrings.get("qr_scanner_camera_error_sub"),
                TdtuM3eStrings.get("retry"),
                scheme.primary,
                scheme.onPrimary,
                v -> {
                    cameraErrorShown = false;
                    hideStateCard();
                    syncCameraAndState();
                }
        );
        mountStateCard(card);
    }

    private LinearLayout buildCenteredStateCard(
            M3eShapes.ShapeType shapeType,
            int badgeBg,
            Drawable badgeIcon,
            String title,
            String subtitle,
            String ctaLabel,
            int ctaBg,
            int ctaFg,
            View.OnClickListener ctaClick
    ) {
        LinearLayout card = M3eComponents.col(activity);
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        int pad = M3eComponents.dp(activity, 24);
        card.setPadding(pad, pad, pad, pad);
        card.setBackground(M3eShapes.roundedRectWithStroke(
                activity, scheme.surfaceContainerHigh, 28f, scheme.outlineVariant, 0.75f));

        M3eShapes.ExpressiveShapeView badge = new M3eShapes.ExpressiveShapeView(activity, shapeType, badgeBg);
        badge.setIcon(badgeIcon, 0.46f);
        card.addView(badge, new LinearLayout.LayoutParams(
                M3eComponents.dp(activity, 64), M3eComponents.dp(activity, 64)));

        TextView tvTitle = M3eTypography.text(activity, title, M3eTypography.Role.TITLE_LARGE, scheme.onSurface);
        tvTitle.setGravity(Gravity.CENTER);
        card.addView(tvTitle, M3eComponents.marginLp(
                MATCH, WRAP, 0, M3eComponents.dp(activity, 16), 0, 0));

        TextView tvSub = M3eTypography.text(activity, subtitle, M3eTypography.Role.BODY_MEDIUM, scheme.onSurfaceVariant);
        tvSub.setGravity(Gravity.CENTER);
        card.addView(tvSub, M3eComponents.marginLp(
                MATCH, WRAP, 0, M3eComponents.dp(activity, 8), 0, M3eComponents.dp(activity, 20)));

        TextView btn = M3eScreenKit.createPillButton(activity, ctaLabel, ctaBg, ctaFg, ctaClick);
        card.addView(btn, new LinearLayout.LayoutParams(WRAP, WRAP));
        return card;
    }

    private void mountStateCard(View card) {
        stateContainer.removeAllViews();
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(MATCH, WRAP, Gravity.CENTER);
        int side = M3eComponents.dp(activity, 24);
        lp.setMargins(
                side,
                topInsetPx + M3eComponents.dp(activity, 72),
                side,
                bottomInsetPx + M3eComponents.dp(activity, 108)
        );
        stateContainer.addView(card, lp);
        stateContainer.setVisibility(View.VISIBLE);
    }

    private void hideStateCard() {
        permissionCardShown = false;
        cameraErrorShown = false;
        stateContainer.removeAllViews();
        stateContainer.setVisibility(View.GONE);
    }

    // -------------------------------------------------------------------------
    // Manual Code Entry & Decoded Result Bottom Sheet
    // -------------------------------------------------------------------------

    private void showManualCodeInputSheet() {
        if (destroyed || isActivityDead()) {
            return;
        }
        dismissActiveDialogQuietly();
        decodingPaused = true;
        overlayView.stopSweep();

        final AtomicBoolean handedOff = new AtomicBoolean(false);
        Dialog dialog = M3eComponents.showM3eTextInputSheet(
                activity,
                scheme,
                TdtuM3eStrings.get("qr_code_input_title"),
                TdtuM3eStrings.get("qr_code_input_hint"),
                "",
                TdtuM3eStrings.get("confirm"),
                TdtuM3eStrings.get("cancel"),
                value -> {
                    String trimmed = value != null ? value.trim() : "";
                    if (!trimmed.isEmpty()) {
                        handedOff.set(true);
                        mainHandler.post(() -> {
                            if (!destroyed && open && !isActivityDead()) {
                                handleDecodedRawValue(trimmed);
                            }
                        });
                    }
                }
        );
        if (dialog == null) {
            resumeDecodingIfActive();
            return;
        }
        activeDialog = dialog;
        if (bridge != null) {
            bridge.onTrackDialog(dialog);
        }
        dialog.setOnDismissListener(d -> {
            if (activeDialog == d) {
                activeDialog = null;
            }
            if (!handedOff.get()) {
                resumeDecodingIfActive();
            }
        });
    }

    private void handleDecodedRawValue(String rawValue) {
        if (destroyed || isActivityDead()) {
            return;
        }
        resultActionGen++;
        M3eQrActionRouter.ParsedQr parsed = M3eQrActionRouter.classify(rawValue);
        showResultSheet(parsed);
    }

    private void showResultSheet(final M3eQrActionRouter.ParsedQr parsed) {
        if (destroyed || isActivityDead() || parsed == null) {
            resumeDecodingIfActive();
            return;
        }
        dismissActiveDialogQuietly();
        decodingPaused = true;
        overlayView.stopSweep();

        final M3eColorScheme cs = this.scheme;
        final Dialog dialog = new Dialog(activity, android.R.style.Theme_DeviceDefault_NoActionBar);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCanceledOnTouchOutside(true);

        LinearLayout root = M3eComponents.col(activity);
        root.setBackground(M3eShapes.asymmetricRect(activity, cs.surfaceContainerLow, 28f, 28f, 0f, 0f));
        int hPad = M3eComponents.dp(activity, 20);
        root.setPadding(hPad, M3eComponents.dp(activity, 10), hPad, M3eComponents.dp(activity, 18));
        root.addView(M3eComponents.createDragHandle(activity, cs));

        // Kind badge pill
        LinearLayout headerRow = M3eComponents.hRow(activity);
        View kindPill = buildKindPill(cs, parsed.kind);
        headerRow.addView(kindPill, M3eComponents.wrapWrap());
        root.addView(headerRow, M3eComponents.marginLp(
                MATCH, WRAP, 0, M3eComponents.dp(activity, 12), 0, 0));

        // Headline
        TextView tvTitle = M3eTypography.text(
                activity,
                TdtuM3eStrings.get("qr_result_title"),
                M3eTypography.Role.HEADLINE_MEDIUM,
                cs.onSurface
        );
        root.addView(tvTitle, M3eComponents.marginLp(
                MATCH, WRAP, 0, M3eComponents.dp(activity, 8), 0, M3eComponents.dp(activity, 12)));

        // Scrollable payload + status + action stack
        M3eComponents.MaxHeightScrollView scroll = new M3eComponents.MaxHeightScrollView(activity, 0.68f);
        scroll.setVerticalScrollBarEnabled(false);
        LinearLayout bodyCol = M3eComponents.col(activity);

        // Payload card
        LinearLayout payloadCard = buildPayloadCard(cs, parsed);
        bodyCol.addView(payloadCard, M3eComponents.matchWrap());

        // External link safety notice
        if (parsed.kind == M3eQrActionRouter.Kind.EXTERNAL_HTTP_URL) {
            TextView warn = M3eTypography.text(
                    activity,
                    TdtuM3eStrings.get("qr_result_external_warning"),
                    M3eTypography.Role.BODY_SMALL,
                    cs.onSurfaceVariant
            );
            warn.setPadding(
                    M3eComponents.dp(activity, 4),
                    M3eComponents.dp(activity, 10),
                    M3eComponents.dp(activity, 4),
                    0
            );
            bodyCol.addView(warn, M3eComponents.matchWrap());
        }

        // Inline async status banner (for Web Login / Check-in)
        final TextView statusBanner = M3eTypography.text(
                activity, "", M3eTypography.Role.BODY_MEDIUM, cs.onPrimaryContainer);
        statusBanner.setGravity(Gravity.CENTER);
        statusBanner.setPadding(
                M3eComponents.dp(activity, 14),
                M3eComponents.dp(activity, 11),
                M3eComponents.dp(activity, 14),
                M3eComponents.dp(activity, 11)
        );
        statusBanner.setVisibility(View.GONE);
        statusBanner.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        bodyCol.addView(statusBanner, M3eComponents.marginLp(
                MATCH, WRAP, 0, M3eComponents.dp(activity, 12), 0, 0));

        // Tailored actions
        LinearLayout actionsCol = M3eComponents.col(activity);
        buildResultActions(actionsCol, dialog, cs, parsed, statusBanner);
        bodyCol.addView(actionsCol, M3eComponents.marginLp(
                MATCH, WRAP, 0, M3eComponents.dp(activity, 16), 0, 0));

        scroll.addView(bodyCol, M3eComponents.matchWrap());
        root.addView(scroll, M3eComponents.matchWrap());

        dialog.setContentView(root);
        M3eComponents.configureSheetWindow(dialog, activity, root, M3eComponents.dp(activity, 18), cs.scrim);
        if (isActivityDead()) {
            resumeDecodingIfActive();
            return;
        }
        activeDialog = dialog;
        if (bridge != null) {
            bridge.onTrackDialog(dialog);
        }
        dialog.setOnDismissListener(d -> {
            resultActionGen++;
            if (activeDialog == d) {
                activeDialog = null;
            }
            resumeDecodingIfActive();
        });
        dialog.show();
    }

    private View buildKindPill(M3eColorScheme cs, M3eQrActionRouter.Kind kind) {
        M3eIcons.Icon icon;
        String label;
        int bg;
        int fg;
        switch (kind) {
            case TDTU_PORTAL_URL:
                icon = M3eIcons.Icon.ARROW_UP_RIGHT;
                label = TdtuM3eStrings.get("qr_result_kind_portal");
                bg = cs.primaryContainer;
                fg = cs.onPrimaryContainer;
                break;
            case TDTU_WEB_LOGIN:
                icon = M3eIcons.Icon.SHIELD;
                label = TdtuM3eStrings.get("qr_result_kind_login");
                bg = cs.tertiaryContainer;
                fg = cs.onTertiaryContainer;
                break;
            case ATTENDANCE_CODE:
                icon = M3eIcons.Icon.CHECK;
                label = TdtuM3eStrings.get("qr_result_kind_attendance");
                bg = cs.secondaryContainer;
                fg = cs.onSecondaryContainer;
                break;
            case EXTERNAL_HTTP_URL:
                icon = M3eIcons.Icon.EXTERNAL;
                label = TdtuM3eStrings.get("qr_result_kind_external");
                bg = cs.surfaceContainerHighest;
                fg = cs.onSurface;
                break;
            case PLAIN_TEXT:
            default:
                icon = M3eIcons.Icon.DOCUMENT;
                label = TdtuM3eStrings.get("qr_result_kind_text");
                bg = cs.surfaceContainerHighest;
                fg = cs.onSurface;
                break;
        }
        return M3eScreenKit.buildSmallPill(activity, icon, label, bg, fg, false);
    }

    private LinearLayout buildPayloadCard(M3eColorScheme cs, M3eQrActionRouter.ParsedQr parsed) {
        LinearLayout card = M3eComponents.col(activity);
        int pad = M3eComponents.dp(activity, 16);
        card.setPadding(pad, pad, pad, pad);
        card.setBackground(M3eShapes.roundedRectWithStroke(
                activity, cs.surfaceContainerHigh, 20f, cs.outlineVariant, 0.75f));

        if (parsed.kind == M3eQrActionRouter.Kind.TDTU_WEB_LOGIN) {
            boolean hasAnyMeta = false;
            if (!parsed.device.isEmpty()) {
                addMetadataRow(card, cs, M3eIcons.Icon.INFO, TdtuM3eStrings.get("qr_result_device"), parsed.device, false, false);
                hasAnyMeta = true;
            }
            if (!parsed.location.isEmpty()) {
                addMetadataRow(card, cs, M3eIcons.Icon.ROOM, TdtuM3eStrings.get("qr_result_location"), parsed.location, false, hasAnyMeta);
                hasAnyMeta = true;
            }
            if (!parsed.time.isEmpty()) {
                addMetadataRow(card, cs, M3eIcons.Icon.CLOCK, TdtuM3eStrings.get("qr_result_time"), parsed.time, true, hasAnyMeta);
                hasAnyMeta = true;
            }
            if (!hasAnyMeta) {
                TextView raw = M3eTypography.text(activity, parsed.primaryText, M3eTypography.Role.BODY_MEDIUM, cs.onSurface);
                raw.setTextIsSelectable(true);
                card.addView(raw, M3eComponents.matchWrap());
            }
            return card;
        }

        if (parsed.kind == M3eQrActionRouter.Kind.ATTENDANCE_CODE) {
            TextView codeTv = M3eTypography.tabularText(
                    activity, parsed.codeOrToken, M3eTypography.Role.HEADLINE_MEDIUM, cs.onSurface);
            codeTv.setGravity(Gravity.CENTER);
            codeTv.setLetterSpacing(0.06f);
            codeTv.setTextIsSelectable(true);
            card.addView(codeTv, M3eComponents.matchWrap());
            return card;
        }

        TextView bodyTv = M3eTypography.text(
                activity, parsed.rawValue, M3eTypography.Role.BODY_MEDIUM, cs.onSurface);
        bodyTv.setAutoLinkMask(0);
        bodyTv.setLinksClickable(false);
        bodyTv.setTextIsSelectable(true);
        card.addView(bodyTv, M3eComponents.matchWrap());

        if (parsed.kind == M3eQrActionRouter.Kind.TDTU_PORTAL_URL && !parsed.codeOrToken.isEmpty()) {
            View codeRow = M3eScreenKit.buildSmallPill(
                    activity,
                    M3eIcons.Icon.QR,
                    TdtuM3eStrings.get("qr_result_code") + ": " + parsed.codeOrToken,
                    cs.secondaryContainer,
                    cs.onSecondaryContainer,
                    true
            );
            card.addView(codeRow, M3eComponents.marginLp(
                    WRAP, WRAP, 0, M3eComponents.dp(activity, 10), 0, 0));
        }
        return card;
    }

    private void addMetadataRow(
            LinearLayout parent,
            M3eColorScheme cs,
            M3eIcons.Icon icon,
            String label,
            String value,
            boolean tabular,
            boolean topGap
    ) {
        LinearLayout row = M3eComponents.hRow(activity);
        row.setGravity(Gravity.TOP);
        ImageView iv = new ImageView(activity);
        iv.setImageDrawable(M3eIcons.get(activity, icon, 18f, cs.primary));
        row.addView(iv, M3eComponents.marginLp(
                M3eComponents.dp(activity, 18),
                M3eComponents.dp(activity, 18),
                0, M3eComponents.dp(activity, 2), M3eComponents.dp(activity, 12), 0));

        LinearLayout col = M3eComponents.col(activity);
        TextView lbl = M3eTypography.text(activity, label, M3eTypography.Role.LABEL_SMALL, cs.onSurfaceVariant);
        TextView val = tabular
                ? M3eTypography.tabularText(activity, value, M3eTypography.Role.TITLE_SMALL, cs.onSurface)
                : M3eTypography.text(activity, value, M3eTypography.Role.TITLE_SMALL, cs.onSurface);
        col.addView(lbl, M3eComponents.matchWrap());
        col.addView(val, M3eComponents.marginLp(MATCH, WRAP, 0, M3eComponents.dp(activity, 2), 0, 0));
        row.addView(col, new LinearLayout.LayoutParams(0, WRAP, 1f));

        parent.addView(row, M3eComponents.marginLp(
                MATCH, WRAP, 0, topGap ? M3eComponents.dp(activity, 12) : 0, 0, 0));
    }

    private void buildResultActions(
            LinearLayout actionsCol,
            final Dialog dialog,
            final M3eColorScheme cs,
            final M3eQrActionRouter.ParsedQr parsed,
            final TextView statusBanner
    ) {
        switch (parsed.kind) {
            case TDTU_PORTAL_URL: {
                TextView openBtn = createActionPill(
                        TdtuM3eStrings.get("qr_result_open_portal"),
                        cs.primary,
                        cs.onPrimary,
                        v -> {
                            dialog.dismiss();
                            close();
                            if (bridge != null) {
                                bridge.onOpenPortalUrl(
                                        TdtuM3eStrings.get("qr_result_kind_portal"),
                                        parsed.rawValue
                                );
                            }
                        }
                );
                actionsCol.addView(openBtn, M3eComponents.matchWrap());

                if (!parsed.codeOrToken.isEmpty()) {
                    final TextView checkBtn = createActionPill(
                            TdtuM3eStrings.get("qr_result_check_in"),
                            cs.secondaryContainer,
                            cs.onSecondaryContainer,
                            null
                    );
                    checkBtn.setOnClickListener(v -> runAttendanceCheckIn(
                            parsed.codeOrToken, cs, statusBanner, checkBtn));
                    actionsCol.addView(checkBtn, M3eComponents.marginLp(
                            MATCH, WRAP, 0, M3eComponents.dp(activity, 10), 0, 0));
                }

                LinearLayout row = M3eComponents.hRow(activity);
                row.addView(createActionPill(
                        TdtuM3eStrings.get("qr_result_copy"),
                        cs.surfaceContainerHigh,
                        cs.onSurface,
                        v -> copyToClipboard(parsed.rawValue)
                ), new LinearLayout.LayoutParams(0, WRAP, 1f));
                row.addView(M3eComponents.hSpacer(activity, 10));
                row.addView(createActionPill(
                        TdtuM3eStrings.get("qr_scanner_scan_again"),
                        cs.surfaceContainerHigh,
                        cs.onSurface,
                        v -> dialog.dismiss()
                ), new LinearLayout.LayoutParams(0, WRAP, 1f));
                actionsCol.addView(row, M3eComponents.marginLp(
                        MATCH, WRAP, 0, M3eComponents.dp(activity, 10), 0, 0));
                break;
            }
            case TDTU_WEB_LOGIN: {
                final TextView confirmBtn = createActionPill(
                        TdtuM3eStrings.get("qr_result_confirm_login"),
                        cs.primary,
                        cs.onPrimary,
                        null
                );
                final TextView rejectBtn = createActionPill(
                        TdtuM3eStrings.get("qr_result_reject_login"),
                        cs.errorContainer,
                        cs.onErrorContainer,
                        null
                );
                confirmBtn.setOnClickListener(v -> runWebLoginAction(
                        parsed.rawValue, true, cs, statusBanner, confirmBtn, rejectBtn));
                rejectBtn.setOnClickListener(v -> runWebLoginAction(
                        parsed.rawValue, false, cs, statusBanner, confirmBtn, rejectBtn));

                actionsCol.addView(confirmBtn, M3eComponents.matchWrap());

                LinearLayout row1 = M3eComponents.hRow(activity);
                row1.addView(rejectBtn, new LinearLayout.LayoutParams(0, WRAP, 1f));
                row1.addView(M3eComponents.hSpacer(activity, 10));
                row1.addView(createActionPill(
                        TdtuM3eStrings.get("qr_result_open_classic"),
                        cs.surfaceContainerHigh,
                        cs.onSurface,
                        v -> {
                            dialog.dismiss();
                            close();
                            if (bridge != null) {
                                bridge.onOpenClassicQr();
                            }
                        }
                ), new LinearLayout.LayoutParams(0, WRAP, 1f));
                actionsCol.addView(row1, M3eComponents.marginLp(
                        MATCH, WRAP, 0, M3eComponents.dp(activity, 10), 0, 0));

                actionsCol.addView(createActionPill(
                        TdtuM3eStrings.get("qr_scanner_scan_again"),
                        cs.surfaceContainerHigh,
                        cs.onSurface,
                        v -> dialog.dismiss()
                ), M3eComponents.marginLp(MATCH, WRAP, 0, M3eComponents.dp(activity, 10), 0, 0));
                break;
            }
            case ATTENDANCE_CODE: {
                final TextView checkBtn = createActionPill(
                        TdtuM3eStrings.get("qr_result_check_in"),
                        cs.primary,
                        cs.onPrimary,
                        null
                );
                checkBtn.setOnClickListener(v -> runAttendanceCheckIn(
                        parsed.codeOrToken, cs, statusBanner, checkBtn));
                actionsCol.addView(checkBtn, M3eComponents.matchWrap());

                LinearLayout row1 = M3eComponents.hRow(activity);
                row1.addView(createActionPill(
                        TdtuM3eStrings.get("qr_result_copy"),
                        cs.surfaceContainerHigh,
                        cs.onSurface,
                        v -> copyToClipboard(parsed.codeOrToken)
                ), new LinearLayout.LayoutParams(0, WRAP, 1f));
                row1.addView(M3eComponents.hSpacer(activity, 10));
                row1.addView(createActionPill(
                        TdtuM3eStrings.get("qr_result_open_classic"),
                        cs.surfaceContainerHigh,
                        cs.onSurface,
                        v -> {
                            dialog.dismiss();
                            close();
                            if (bridge != null) {
                                bridge.onOpenClassicQr();
                            }
                        }
                ), new LinearLayout.LayoutParams(0, WRAP, 1f));
                actionsCol.addView(row1, M3eComponents.marginLp(
                        MATCH, WRAP, 0, M3eComponents.dp(activity, 10), 0, 0));

                actionsCol.addView(createActionPill(
                        TdtuM3eStrings.get("qr_scanner_scan_again"),
                        cs.surfaceContainerHigh,
                        cs.onSurface,
                        v -> dialog.dismiss()
                ), M3eComponents.marginLp(MATCH, WRAP, 0, M3eComponents.dp(activity, 10), 0, 0));
                break;
            }
            case EXTERNAL_HTTP_URL: {
                actionsCol.addView(createActionPill(
                        TdtuM3eStrings.get("open_browser"),
                        cs.primary,
                        cs.onPrimary,
                        v -> {
                            if (!M3eScreenKit.openHttpUrl(activity, parsed.rawValue)) {
                                showToast(TdtuM3eStrings.get("error_generic"));
                            }
                        }
                ), M3eComponents.matchWrap());

                LinearLayout row = M3eComponents.hRow(activity);
                row.addView(createActionPill(
                        TdtuM3eStrings.get("qr_result_copy"),
                        cs.surfaceContainerHigh,
                        cs.onSurface,
                        v -> copyToClipboard(parsed.rawValue)
                ), new LinearLayout.LayoutParams(0, WRAP, 1f));
                row.addView(M3eComponents.hSpacer(activity, 10));
                row.addView(createActionPill(
                        TdtuM3eStrings.get("qr_scanner_scan_again"),
                        cs.surfaceContainerHigh,
                        cs.onSurface,
                        v -> dialog.dismiss()
                ), new LinearLayout.LayoutParams(0, WRAP, 1f));
                actionsCol.addView(row, M3eComponents.marginLp(
                        MATCH, WRAP, 0, M3eComponents.dp(activity, 10), 0, 0));
                break;
            }
            case PLAIN_TEXT:
            default: {
                actionsCol.addView(createActionPill(
                        TdtuM3eStrings.get("qr_result_copy"),
                        cs.primary,
                        cs.onPrimary,
                        v -> copyToClipboard(parsed.rawValue)
                ), M3eComponents.matchWrap());

                actionsCol.addView(createActionPill(
                        TdtuM3eStrings.get("qr_scanner_scan_again"),
                        cs.surfaceContainerHigh,
                        cs.onSurface,
                        v -> dialog.dismiss()
                ), M3eComponents.marginLp(MATCH, WRAP, 0, M3eComponents.dp(activity, 10), 0, 0));
                break;
            }
        }
    }

    private void runWebLoginAction(
            String rawPayload,
            final boolean accept,
            final M3eColorScheme cs,
            final TextView statusBanner,
            final View confirmBtn,
            final View rejectBtn
    ) {
        final int actionGen = ++resultActionGen;
        setEnabledDim(confirmBtn, false);
        setEnabledDim(rejectBtn, false);
        showStatusBanner(statusBanner, TdtuM3eStrings.get("qr_scanner_processing"), cs.secondaryContainer, cs.onSecondaryContainer);
        TdtuM3eApiClient.getInstance(activity).processQrAction(rawPayload, accept, (ApiResult<String> res) -> {
            if (destroyed || isActivityDead() || actionGen != resultActionGen) {
                return;
            }
            setEnabledDim(confirmBtn, true);
            setEnabledDim(rejectBtn, true);
            if (res != null && res.ok) {
                String msg = !TextUtils.isEmpty(res.data)
                        ? res.data
                        : TdtuM3eStrings.get(accept ? "qr_result_login_confirmed" : "qr_result_login_rejected");
                showStatusBanner(statusBanner, msg, cs.primaryContainer, cs.onPrimaryContainer);
                showToast(msg);
            } else {
                String err = (res != null && res.unauthorized401)
                        ? TdtuM3eStrings.get("error_unauthorized")
                        : ((res != null && !TextUtils.isEmpty(res.errorMessage))
                        ? res.errorMessage
                        : TdtuM3eStrings.get("error_generic"));
                showStatusBanner(statusBanner, err, cs.errorContainer, cs.onErrorContainer);
                if (res != null && res.unauthorized401) {
                    showToast(err);
                }
            }
        });
    }

    private void runAttendanceCheckIn(
            String code,
            final M3eColorScheme cs,
            final TextView statusBanner,
            final View checkBtn
    ) {
        final int actionGen = ++resultActionGen;
        setEnabledDim(checkBtn, false);
        showStatusBanner(statusBanner, TdtuM3eStrings.get("qr_scanner_processing"), cs.secondaryContainer, cs.onSecondaryContainer);
        TdtuM3eApiClient.getInstance(activity).checkAttendanceCode(code, (ApiResult<String> res) -> {
            if (destroyed || isActivityDead() || actionGen != resultActionGen) {
                return;
            }
            setEnabledDim(checkBtn, true);
            if (res != null && res.ok) {
                String msg = !TextUtils.isEmpty(res.data)
                        ? res.data
                        : TdtuM3eStrings.get("qr_result_checkin_success");
                showStatusBanner(statusBanner, msg, cs.primaryContainer, cs.onPrimaryContainer);
                showToast(msg);
            } else {
                String err = (res != null && res.unauthorized401)
                        ? TdtuM3eStrings.get("error_unauthorized")
                        : ((res != null && !TextUtils.isEmpty(res.errorMessage))
                        ? res.errorMessage
                        : TdtuM3eStrings.get("error_generic"));
                showStatusBanner(statusBanner, err, cs.errorContainer, cs.onErrorContainer);
                if (res != null && res.unauthorized401) {
                    showToast(err);
                }
            }
        });
    }

    private void showStatusBanner(TextView banner, String text, int bg, int fg) {
        banner.setText(text);
        banner.setTextColor(fg);
        banner.setBackground(M3eShapes.roundedRect(activity, bg, 16f));
        banner.setVisibility(View.VISIBLE);
    }

    private static void setEnabledDim(View v, boolean enabled) {
        if (v == null) {
            return;
        }
        v.setEnabled(enabled);
        v.setAlpha(enabled ? 1f : 0.55f);
    }

    private TextView createActionPill(String label, int bg, int fg, View.OnClickListener onClick) {
        TextView tv = M3eScreenKit.createPillButton(activity, label, bg, fg, onClick);
        tv.setSingleLine(true);
        tv.setEllipsize(TextUtils.TruncateAt.END);
        return tv;
    }

    private void copyToClipboard(String text) {
        try {
            ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null && text != null) {
                cm.setPrimaryClip(ClipData.newPlainText("tdtu_qr", text));
                showToast(TdtuM3eStrings.get("copied"));
            }
        } catch (Throwable ignored) {
        }
    }

    private void resumeDecodingIfActive() {
        if (destroyed || !open || hostPaused) {
            return;
        }
        decodingPaused = false;
        if (!permissionCardShown && !cameraErrorShown && M3eMotion.areAnimationsEnabled()) {
            overlayView.startSweep();
        }
    }

    private void dismissActiveDialogQuietly() {
        resultActionGen++;
        Dialog d = activeDialog;
        activeDialog = null;
        if (d != null) {
            try {
                d.setOnDismissListener(null);
                if (d.isShowing()) {
                    d.dismiss();
                }
            } catch (Throwable ignored) {
            }
        }
    }

    // -------------------------------------------------------------------------
    // UI Helpers
    // -------------------------------------------------------------------------

    private void applyInsetsToViews() {
        int hPad = M3eComponents.dp(activity, 16);
        topBar.setPadding(hPad, topInsetPx + M3eComponents.dp(activity, 12), hPad, M3eComponents.dp(activity, 10));
        dockWrap.setPadding(hPad, M3eComponents.dp(activity, 8), hPad, bottomInsetPx + M3eComponents.dp(activity, 16));
    }

    private void positionGuideline(float cutoutBottomPx) {
        if (cutoutBottomPx <= 0f) {
            return;
        }
        int h = rootView.getHeight();
        int w = rootView.getWidth();
        boolean isLandscape = w > h && h > 0;
        if (isLandscape) {
            guidelinePill.setVisibility(View.GONE);
            return;
        }
        if (open && !permissionCardShown && !cameraErrorShown) {
            guidelinePill.setVisibility(View.VISIBLE);
        }
        FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) guidelinePill.getLayoutParams();
        int desiredTop = Math.round(cutoutBottomPx) + M3eComponents.dp(activity, 18);
        int maxTop = h - bottomInsetPx - M3eComponents.dp(activity, 138);
        if (maxTop > 0 && desiredTop > maxTop) {
            desiredTop = maxTop;
        }
        if (lp != null && lp.topMargin != desiredTop) {
            lp.topMargin = Math.max(topInsetPx + M3eComponents.dp(activity, 72), desiredTop);
            guidelinePill.setLayoutParams(lp);
        }
    }

    private void setTorchButtonVisible(boolean visible) {
        if (torchBtn == null) {
            return;
        }
        torchBtn.setVisibility(visible ? View.VISIBLE : View.INVISIBLE);
        torchBtn.setClickable(visible);
        torchBtn.setFocusable(visible);
        torchBtn.setImportantForAccessibility(visible
                ? View.IMPORTANT_FOR_ACCESSIBILITY_YES
                : View.IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    private void updateTorchButtonUi() {
        if (torchBtn == null || torchIcon == null) {
            return;
        }
        if (torchEnabled) {
            torchBtn.setContentDescription(TdtuM3eStrings.get("qr_scanner_torch_on"));
            torchBtn.setBackground(new RippleDrawable(
                    ColorStateList.valueOf(M3eColorScheme.withAlpha(scheme.onPrimary, 40)),
                    M3eShapes.pill(scheme.primary),
                    M3eShapes.pill(Color.WHITE)
            ));
            torchIcon.setImageDrawable(createScannerIcon(activity, LOCAL_ICON_TORCH_ON, 22f, scheme.onPrimary));
        } else {
            torchBtn.setContentDescription(TdtuM3eStrings.get("qr_scanner_torch"));
            torchBtn.setBackground(new RippleDrawable(
                    ColorStateList.valueOf(M3eColorScheme.withAlpha(CHROME_FG, 36)),
                    M3eShapes.pillWithStroke(activity, CHROME_PILL_BG, CHROME_STROKE, 1f),
                    M3eShapes.pill(Color.WHITE)
            ));
            torchIcon.setImageDrawable(createScannerIcon(activity, LOCAL_ICON_TORCH_OFF, 22f, CHROME_FG));
        }
    }

    private void refreshLocalizedStrings() {
        titlePill.setText(TdtuM3eStrings.get("qr_scanner_title"));
        guidelinePill.setText(TdtuM3eStrings.get("qr_scanner_guideline"));
        backBtn.setContentDescription(TdtuM3eStrings.get("back"));
        if (galleryLabel != null) {
            galleryLabel.setText(TdtuM3eStrings.get("qr_scanner_gallery"));
        }
        if (myIdLabel != null) {
            myIdLabel.setText(TdtuM3eStrings.get("qr_scanner_my_id"));
        }
        if (enterCodeLabel != null) {
            enterCodeLabel.setText(TdtuM3eStrings.get("qr_scanner_enter_code"));
        }
        if (classicLabel != null) {
            classicLabel.setText(TdtuM3eStrings.get("qr_scanner_classic"));
        }
    }

    private FrameLayout buildChromeCircleButton(Drawable icon, String contentDesc, View.OnClickListener onClick) {
        FrameLayout fl = new FrameLayout(activity);
        int sz = M3eComponents.dp(activity, 48);
        fl.setMinimumWidth(sz);
        fl.setMinimumHeight(sz);
        fl.setClickable(true);
        fl.setFocusable(true);
        fl.setContentDescription(contentDesc);
        fl.setBackground(new RippleDrawable(
                ColorStateList.valueOf(M3eColorScheme.withAlpha(CHROME_FG, 36)),
                M3eShapes.pillWithStroke(activity, CHROME_PILL_BG, CHROME_STROKE, 1f),
                M3eShapes.pill(Color.WHITE)
        ));
        ImageView iv = new ImageView(activity);
        iv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        iv.setImageDrawable(icon);
        fl.addView(iv, new FrameLayout.LayoutParams(
                M3eComponents.dp(activity, 22), M3eComponents.dp(activity, 22), Gravity.CENTER));
        M3eMotion.attachSpringPress(fl, 0.90f);
        fl.setOnClickListener(onClick);
        return fl;
    }

    private interface LabelSink {
        void accept(TextView label);
    }

    private View buildDockAction(
            Drawable icon,
            String labelText,
            LabelSink labelSink,
            View.OnClickListener onClick
    ) {
        LinearLayout slot = M3eComponents.col(activity);
        slot.setGravity(Gravity.CENTER);
        slot.setMinimumHeight(M3eComponents.dp(activity, 60));
        slot.setPadding(
                M3eComponents.dp(activity, 4),
                M3eComponents.dp(activity, 8),
                M3eComponents.dp(activity, 4),
                M3eComponents.dp(activity, 8)
        );
        slot.setClickable(true);
        slot.setFocusable(true);
        slot.setContentDescription(labelText);
        slot.setBackground(new RippleDrawable(
                ColorStateList.valueOf(M3eColorScheme.withAlpha(CHROME_FG, 30)),
                null,
                M3eShapes.roundedRect(activity, Color.WHITE, 22f)
        ));

        ImageView iv = new ImageView(activity);
        iv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        iv.setImageDrawable(icon);
        slot.addView(iv, new LinearLayout.LayoutParams(
                M3eComponents.dp(activity, 22), M3eComponents.dp(activity, 22)));

        TextView tv = M3eTypography.text(activity, labelText, M3eTypography.Role.LABEL_SMALL, CHROME_FG_MUTED);
        tv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        tv.setMaxLines(2);
        tv.setEllipsize(TextUtils.TruncateAt.END);
        tv.setGravity(Gravity.CENTER);
        slot.addView(tv, M3eComponents.marginLp(
                MATCH, WRAP, 0, M3eComponents.dp(activity, 5), 0, 0));
        if (labelSink != null) {
            labelSink.accept(tv);
        }

        M3eMotion.attachSpringPress(slot, 0.92f);
        slot.setOnClickListener(onClick);
        return slot;
    }

    private void showToast(String message) {
        if (bridge != null && !TextUtils.isEmpty(message)) {
            bridge.onShowToast(message);
        }
    }

    private boolean isActivityDead() {
        return activity == null || activity.isFinishing() || activity.isDestroyed();
    }

    private static int resolveViewfinderAccent(M3eColorScheme cs) {
        int raw = cs != null ? cs.primary : 0xFF9AC2FF;
        return M3eColorScheme.ensureContrast(raw, 0xFF10141C, 4.5);
    }

    /**
     * Local 24x24 geometric stroke icons matching {@link M3eIcons} weight and cap style for
     * scanner-only actions absent from the shared icon enum.
     */
    private static Drawable createScannerIcon(Context ctx, int kind, float sizeDp, int color) {
        float density = ctx != null && ctx.getResources() != null
                ? ctx.getResources().getDisplayMetrics().density
                : 1f;
        int sizePx = Math.max(1, Math.round(sizeDp * density));
        Bitmap bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        float scale = sizePx / 24f;
        c.save();
        c.scale(scale, scale);

        Paint s = new Paint(Paint.ANTI_ALIAS_FLAG);
        s.setColor(color);
        s.setStyle(Paint.Style.STROKE);
        s.setStrokeWidth(2.0f);
        s.setStrokeCap(Paint.Cap.ROUND);
        s.setStrokeJoin(Paint.Join.ROUND);

        Paint f = new Paint(Paint.ANTI_ALIAS_FLAG);
        f.setColor(color);
        f.setStyle(Paint.Style.FILL);

        Path p = new Path();
        switch (kind) {
            case LOCAL_ICON_TORCH_ON: {
                p.moveTo(13.2f, 2.8f);
                p.lineTo(5.8f, 13.0f);
                p.lineTo(11.6f, 13.0f);
                p.lineTo(10.8f, 21.2f);
                p.lineTo(18.2f, 11.0f);
                p.lineTo(12.4f, 11.0f);
                p.close();
                c.drawPath(p, f);
                break;
            }
            case LOCAL_ICON_TORCH_OFF: {
                p.moveTo(13.2f, 2.8f);
                p.lineTo(5.8f, 13.0f);
                p.lineTo(11.6f, 13.0f);
                p.lineTo(10.8f, 21.2f);
                p.lineTo(18.2f, 11.0f);
                p.lineTo(12.4f, 11.0f);
                p.close();
                c.drawPath(p, s);
                break;
            }
            case LOCAL_ICON_GALLERY: {
                c.drawRoundRect(new RectF(3.5f, 4.5f, 20.5f, 19.5f), 2.5f, 2.5f, s);
                c.drawCircle(9.0f, 9.5f, 1.5f, f);
                p.moveTo(4.2f, 17.5f);
                p.lineTo(9.2f, 12.8f);
                p.lineTo(12.6f, 16.0f);
                p.lineTo(16.0f, 12.2f);
                p.lineTo(19.8f, 16.8f);
                c.drawPath(p, s);
                break;
            }
            case LOCAL_ICON_KEYBOARD:
            default: {
                c.drawRoundRect(new RectF(3f, 6f, 21f, 18f), 2.4f, 2.4f, s);
                c.drawCircle(7f, 10f, 0.9f, f);
                c.drawCircle(10.3f, 10f, 0.9f, f);
                c.drawCircle(13.7f, 10f, 0.9f, f);
                c.drawCircle(17f, 10f, 0.9f, f);
                c.drawLine(7.5f, 14.3f, 16.5f, 14.3f, s);
                break;
            }
        }
        c.restore();
        return new BitmapDrawable(ctx != null ? ctx.getResources() : null, bmp);
    }

    // -------------------------------------------------------------------------
    // Custom Viewfinder Overlay View
    // -------------------------------------------------------------------------

    private static final class ScannerOverlayView extends View {

        interface OnCutoutChangedListener {
            void onCutoutBottomChanged(float cutoutBottomPx);
        }

        private final Paint scrimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint frameOutlinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint bracketPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint sweepPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint sweepGlowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path scrimPath = new Path();
        private final RectF cutoutRect = new RectF();
        private final float cornerRadiusPx;
        private final float desiredCutoutPx;
        private final float bracketLengthPx;

        private int accentColor = 0xFF9AC2FF;
        private int cachedShaderColor = 0;
        private float cachedShaderHeight = -1f;
        private LinearGradient cachedGlowShader;
        private int safeTopPx = 0;
        private int safeBottomPx = 0;
        private float sweepFraction = 0.5f;
        private boolean sweepVisible = false;
        private ValueAnimator sweepAnimator;
        private OnCutoutChangedListener cutoutListener;
        private float lastReportedBottom = -1f;

        ScannerOverlayView(Context context) {
            super(context);
            scrimPaint.setColor(0x9E000000);
            scrimPaint.setStyle(Paint.Style.FILL);
            scrimPath.setFillType(Path.FillType.EVEN_ODD);

            frameOutlinePaint.setColor(0x40FFFFFF);
            frameOutlinePaint.setStyle(Paint.Style.STROKE);
            frameOutlinePaint.setStrokeWidth(M3eComponents.dpF(context, 1.2f));

            bracketPaint.setColor(accentColor);
            bracketPaint.setStyle(Paint.Style.STROKE);
            bracketPaint.setStrokeWidth(M3eComponents.dpF(context, 4f));
            bracketPaint.setStrokeCap(Paint.Cap.ROUND);
            bracketPaint.setStrokeJoin(Paint.Join.ROUND);

            sweepPaint.setColor(accentColor);
            sweepPaint.setStyle(Paint.Style.STROKE);
            sweepPaint.setStrokeWidth(M3eComponents.dpF(context, 2.5f));
            sweepPaint.setStrokeCap(Paint.Cap.ROUND);

            sweepGlowPaint.setStyle(Paint.Style.FILL);

            cornerRadiusPx = M3eComponents.dpF(context, 28f);
            desiredCutoutPx = M3eComponents.dpF(context, 256f);
            bracketLengthPx = M3eComponents.dpF(context, 34f);
        }

        void setOnCutoutChangedListener(OnCutoutChangedListener listener) {
            this.cutoutListener = listener;
        }

        void setVerticalSafeOffsets(int topPx, int bottomPx) {
            this.safeTopPx = Math.max(0, topPx);
            this.safeBottomPx = Math.max(0, bottomPx);
            invalidate();
        }

        void setAccentColor(int color) {
            this.accentColor = color;
            bracketPaint.setColor(color);
            sweepPaint.setColor(color);
            invalidate();
        }

        void startSweep() {
            if (!M3eMotion.areAnimationsEnabled()) {
                stopSweep();
                return;
            }
            if (sweepAnimator != null && sweepAnimator.isRunning()) {
                sweepVisible = true;
                return;
            }
            stopSweep();
            sweepVisible = true;
            sweepAnimator = ValueAnimator.ofFloat(0.08f, 0.92f);
            sweepAnimator.setDuration(2200L);
            sweepAnimator.setRepeatCount(ValueAnimator.INFINITE);
            sweepAnimator.setRepeatMode(ValueAnimator.REVERSE);
            sweepAnimator.setInterpolator(new AccelerateDecelerateInterpolator());
            sweepAnimator.addUpdateListener(a -> {
                sweepFraction = (float) a.getAnimatedValue();
                invalidate();
            });
            sweepAnimator.start();
        }

        void stopSweep() {
            sweepVisible = false;
            if (sweepAnimator != null) {
                sweepAnimator.cancel();
                sweepAnimator = null;
            }
            invalidate();
        }

        @Override
        protected void onDetachedFromWindow() {
            stopSweep();
            super.onDetachedFromWindow();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth();
            float h = getHeight();
            if (w <= 0f || h <= 0f) {
                return;
            }

            float availH = Math.max(120f, h - safeTopPx - safeBottomPx - M3eComponents.dpF(getContext(), 48f));
            float availW = Math.max(120f, w - M3eComponents.dpF(getContext(), 48f));
            float side = Math.min(desiredCutoutPx, Math.min(availW, availH));
            float cx = w * 0.5f;
            float usableTop = safeTopPx;
            float usableBottom = Math.max(usableTop + side, h - safeBottomPx - M3eComponents.dpF(getContext(), 40f));
            float cy = (usableTop + usableBottom) * 0.5f;

            cutoutRect.set(cx - side * 0.5f, cy - side * 0.5f, cx + side * 0.5f, cy + side * 0.5f);
            float radius = Math.min(cornerRadiusPx, side * 0.25f);

            // Dimmed scrim with transparent rounded-squircle cutout via EVEN_ODD fill.
            scrimPath.reset();
            scrimPath.addRect(0f, 0f, w, h, Path.Direction.CW);
            scrimPath.addRoundRect(cutoutRect, radius, radius, Path.Direction.CW);
            canvas.drawPath(scrimPath, scrimPaint);

            // Subtle inner guide stroke
            canvas.drawRoundRect(cutoutRect, radius, radius, frameOutlinePaint);

            // Expressive 4dp corner brackets matching cutout curvature
            drawCornerBrackets(canvas, cutoutRect, radius);

            // Animated sweep line + subtle vertical glow
            if (sweepVisible && M3eMotion.areAnimationsEnabled()) {
                float pad = M3eComponents.dpF(getContext(), 16f);
                float lineY = cutoutRect.top + pad + (cutoutRect.height() - pad * 2f) * sweepFraction;
                float glowH = M3eComponents.dpF(getContext(), 28f);
                float left = cutoutRect.left + M3eComponents.dpF(getContext(), 18f);
                float right = cutoutRect.right - M3eComponents.dpF(getContext(), 18f);

                if (cachedGlowShader == null || cachedShaderColor != accentColor
                        || Math.abs(cachedShaderHeight - glowH) > 0.5f) {
                    cachedShaderColor = accentColor;
                    cachedShaderHeight = glowH;
                    cachedGlowShader = new LinearGradient(
                            0f, 0f, 0f, glowH,
                            M3eColorScheme.withAlpha(accentColor, 0),
                            M3eColorScheme.withAlpha(accentColor, 72),
                            Shader.TileMode.CLAMP
                    );
                    sweepGlowPaint.setShader(cachedGlowShader);
                }
                float glowTop = Math.max(cutoutRect.top + 4f, lineY - glowH);
                canvas.save();
                canvas.translate(0f, lineY - glowH);
                canvas.drawRect(left, glowTop - (lineY - glowH), right, glowH, sweepGlowPaint);
                canvas.restore();
                canvas.drawLine(left, lineY, right, lineY, sweepPaint);
            }

            if (cutoutListener != null && Math.abs(cutoutRect.bottom - lastReportedBottom) > 1f) {
                lastReportedBottom = cutoutRect.bottom;
                final float bottom = cutoutRect.bottom;
                post(() -> {
                    if (cutoutListener != null) {
                        cutoutListener.onCutoutBottomChanged(bottom);
                    }
                });
            }
        }

        private void drawCornerBrackets(Canvas c, RectF r, float radius) {
            float d = radius * 2f;
            float arm = Math.max(0f, bracketLengthPx - radius);

            // Top-left
            c.drawArc(r.left, r.top, r.left + d, r.top + d, 180f, 90f, false, bracketPaint);
            c.drawLine(r.left + radius, r.top, r.left + radius + arm, r.top, bracketPaint);
            c.drawLine(r.left, r.top + radius, r.left, r.top + radius + arm, bracketPaint);

            // Top-right
            c.drawArc(r.right - d, r.top, r.right, r.top + d, 270f, 90f, false, bracketPaint);
            c.drawLine(r.right - radius - arm, r.top, r.right - radius, r.top, bracketPaint);
            c.drawLine(r.right, r.top + radius, r.right, r.top + radius + arm, bracketPaint);

            // Bottom-left
            c.drawArc(r.left, r.bottom - d, r.left + d, r.bottom, 90f, 90f, false, bracketPaint);
            c.drawLine(r.left + radius, r.bottom, r.left + radius + arm, r.bottom, bracketPaint);
            c.drawLine(r.left, r.bottom - radius - arm, r.left, r.bottom - radius, bracketPaint);

            // Bottom-right
            c.drawArc(r.right - d, r.bottom - d, r.right, r.bottom, 0f, 90f, false, bracketPaint);
            c.drawLine(r.right - radius - arm, r.bottom, r.right - radius, r.bottom, bracketPaint);
            c.drawLine(r.right, r.bottom - radius - arm, r.right, r.bottom - radius, bracketPaint);
        }
    }
}
