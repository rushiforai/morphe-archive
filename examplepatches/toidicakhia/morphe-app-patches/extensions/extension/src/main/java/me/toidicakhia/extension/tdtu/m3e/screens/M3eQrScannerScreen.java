package me.toidicakhia.extension.tdtu.m3e.screens;

import android.Manifest;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.ImageFormat;
import android.graphics.Matrix;
import android.graphics.RectF;
import android.graphics.SurfaceTexture;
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
import android.text.TextUtils;
import android.util.Size;
import android.view.Display;
import android.view.Gravity;
import android.view.Surface;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;

import me.toidicakhia.extension.tdtu.m3e.M3eColorScheme;
import me.toidicakhia.extension.tdtu.m3e.M3eComponents;
import me.toidicakhia.extension.tdtu.m3e.M3eIcons;
import me.toidicakhia.extension.tdtu.m3e.M3eMotion;
import me.toidicakhia.extension.tdtu.m3e.M3eShapes;
import me.toidicakhia.extension.tdtu.m3e.M3eTypography;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eStrings;
import me.toidicakhia.extension.tdtu.m3e.qr.M3eBarhopperDecoder;

/**
 * Full-screen Material 3 Expressive native QR & barcode scanner powered by Android Camera2 and
 * the host APK's bundled {@code BarhopperV3} engine, with gallery decoding, manual code entry,
 * and safe TDTU action routing.
 *
 * <p>Never logs scanned tokens, attendance codes, or student PII.
 */
@SuppressWarnings("deprecation")
public final class M3eQrScannerScreen {
    final M3eQrScannerCards cards = new M3eQrScannerCards(this);

    final M3eQrScannerSheets sheets = new M3eQrScannerSheets(this);

    final M3eQrScannerUi uiHelpers = new M3eQrScannerUi(this);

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

    static final int MATCH = ViewGroup.LayoutParams.MATCH_PARENT;
    static final int WRAP = ViewGroup.LayoutParams.WRAP_CONTENT;

    private static final long MIN_DECODE_INTERVAL_MS = 180L;
    private static final int MAX_GALLERY_DIM_PX = 1600;
    private static final int VIEWFINDER_BG = 0xFF0B0E14;
    static final int CHROME_PILL_BG = 0xD9151A22;
    private static final int CHROME_DOCK_BG = 0xE8151A22;
    static final int CHROME_STROKE = 0x33FFFFFF;
    static final int CHROME_FG = 0xFFF4F7FC;
    static final int CHROME_FG_MUTED = 0xFFC7D0E0;

    static final int LOCAL_ICON_TORCH_OFF = 1;
    static final int LOCAL_ICON_TORCH_ON = 2;
    static final int LOCAL_ICON_GALLERY = 3;
    static final int LOCAL_ICON_KEYBOARD = 4;

    final Activity activity;
    private final Context appContext;
    final HostBridge bridge;
    final Handler mainHandler = new Handler(Looper.getMainLooper());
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

    M3eColorScheme scheme;
    int topInsetPx = 0;
    int bottomInsetPx = 0;

    volatile boolean open = false;
    volatile boolean hostPaused = false;
    volatile boolean destroyed = false;
    volatile boolean decodingPaused = false;
    volatile boolean torchEnabled = false;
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
    final FrameLayout rootView;
    final TextureView textureView;
    final M3eQrScannerUi.ScannerOverlayView overlayView;
    final TextView guidelinePill;
    final FrameLayout stateContainer;
    final LinearLayout topBar;
    final FrameLayout backBtn;
    final TextView titlePill;
    final FrameLayout torchBtn;
    final ImageView torchIcon;
    final LinearLayout dockWrap;
    private final LinearLayout dockCard;

    TextView galleryLabel;
    TextView myIdLabel;
    TextView enterCodeLabel;
    TextView classicLabel;

    boolean permissionCardShown = false;
    boolean permissionDeniedOnce = false;
    boolean cameraErrorShown = false;
    Dialog activeDialog;
    int resultActionGen = 0;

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
        overlayView = new M3eQrScannerUi.ScannerOverlayView(activity);
        overlayView.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        overlayView.setAccentColor(M3eQrScannerUi.resolveViewfinderAccent(this.scheme));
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
        overlayView.setOnCutoutChangedListener(cutoutBottom -> uiHelpers.positionGuideline(cutoutBottom));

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

        backBtn = uiHelpers.buildChromeCircleButton(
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
        uiHelpers.setTorchButtonVisible(false);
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

        View galleryItem = uiHelpers.buildDockAction(
                M3eQrScannerUi.createScannerIcon(activity, LOCAL_ICON_GALLERY, 20f, CHROME_FG),
                TdtuM3eStrings.get("qr_scanner_gallery"),
                label -> galleryLabel = label,
                v -> {
                    if (bridge != null) {
                        bridge.onLaunchGalleryPicker();
                    }
                }
        );
        View myIdItem = uiHelpers.buildDockAction(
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
        View enterCodeItem = uiHelpers.buildDockAction(
                M3eQrScannerUi.createScannerIcon(activity, LOCAL_ICON_KEYBOARD, 20f, CHROME_FG),
                TdtuM3eStrings.get("qr_scanner_enter_code"),
                label -> enterCodeLabel = label,
                v -> sheets.showManualCodeInputSheet()
        );
        View classicItem = uiHelpers.buildDockAction(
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

        uiHelpers.updateTorchButtonUi();
        uiHelpers.applyInsetsToViews();
    }

    public View getRootView() {
        return rootView;
    }

    public void setInsets(int topInsetPx, int bottomInsetPx) {
        this.topInsetPx = Math.max(0, topInsetPx);
        this.bottomInsetPx = Math.max(0, bottomInsetPx);
        uiHelpers.applyInsetsToViews();
        if (overlayView != null) {
            overlayView.setVerticalSafeOffsets(
                    this.topInsetPx + M3eComponents.dp(activity, 72),
                    this.bottomInsetPx + M3eComponents.dp(activity, 112)
            );
        }
    }

    public void open() {
        if (destroyed || uiHelpers.isActivityDead()) {
            return;
        }
        uiHelpers.refreshLocalizedStrings();
        open = true;
        decodingPaused = false;
        hostPaused = false;
        rootView.setVisibility(View.VISIBLE);
        rootView.bringToFront();
        rootView.requestFocus();
        uiHelpers.applyInsetsToViews();
        syncCameraAndState();
    }

    public void close() {
        boolean wasOpen = open;
        open = false;
        decodingPaused = true;
        overlayView.stopSweep();
        sheets.dismissActiveDialogQuietly();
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
        if (open && !destroyed && !uiHelpers.isActivityDead()) {
            syncCameraAndState();
        }
    }

    public void onThemeChanged(M3eColorScheme newScheme) {
        if (newScheme == null) {
            return;
        }
        this.scheme = newScheme;
        uiHelpers.refreshLocalizedStrings();
        overlayView.setAccentColor(M3eQrScannerUi.resolveViewfinderAccent(newScheme));
        uiHelpers.updateTorchButtonUi();
        if (permissionCardShown) {
            cards.showPermissionCard();
        } else if (cameraErrorShown) {
            cards.showCameraErrorCard();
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
            cards.hideStateCard();
            syncCameraAndState();
        } else {
            permissionDeniedOnce = true;
            stopCamera();
            cards.showPermissionCard();
        }
    }

    private enum GalleryDecodeStatus {
        OK,
        NO_CODE,
        IMAGE_READ_ERROR,
        DECODER_ERROR
    }

    public void onImagePicked(final Uri uri) {
        if (uri == null || destroyed || uiHelpers.isActivityDead()) {
            return;
        }
        final Context appCtx = activity.getApplicationContext();
        galleryExecutor.execute(() -> {
            Bitmap bmp = null;
            List<M3eBarhopperDecoder.DecodedCode> codes = null;
            GalleryDecodeStatus status = GalleryDecodeStatus.NO_CODE;
            try {
                bmp = M3eQrScannerCards.decodeDownsampledBitmap(appCtx, uri, MAX_GALLERY_DIM_PX);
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

            final String decoded = M3eQrScannerCards.firstDecodedValue(codes);
            final GalleryDecodeStatus finalStatus = !TextUtils.isEmpty(decoded) ? GalleryDecodeStatus.OK : status;
            mainHandler.post(() -> {
                if (destroyed || !open || uiHelpers.isActivityDead()) {
                    return;
                }
                if (finalStatus == GalleryDecodeStatus.OK) {
                    sheets.handleDecodedRawValue(decoded);
                } else if (finalStatus == GalleryDecodeStatus.IMAGE_READ_ERROR) {
                    uiHelpers.showToast(TdtuM3eStrings.get("qr_gallery_read_error"));
                } else if (finalStatus == GalleryDecodeStatus.DECODER_ERROR) {
                    uiHelpers.showToast(TdtuM3eStrings.get("qr_decoder_error"));
                } else {
                    uiHelpers.showToast(TdtuM3eStrings.get("qr_scanner_no_qr_in_image"));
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
        sheets.dismissActiveDialogQuietly();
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

    void syncCameraAndState() {
        if (!open || hostPaused || destroyed || uiHelpers.isActivityDead()) {
            return;
        }
        if (!hasCameraPermission()) {
            stopCamera();
            cards.showPermissionCard();
            return;
        }
        cards.hideStateCard();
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
        if (!open || hostPaused || destroyed || uiHelpers.isActivityDead() || !hasCameraPermission()) {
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
                uiHelpers.setTorchButtonVisible(hasFlash);
                uiHelpers.updateTorchButtonUi();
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
            final String decoded = M3eQrScannerCards.firstDecodedValue(codes);
            if (!TextUtils.isEmpty(decoded) && open && !hostPaused && !destroyed && !decodingPaused) {
                decodingPaused = true;
                mainHandler.post(() -> {
                    if (!destroyed && open && !uiHelpers.isActivityDead()) {
                        sheets.handleDecodedRawValue(decoded);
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
            cards.showCameraErrorCard();
        });
    }

    private void toggleTorch() {
        if (!hasFlash) {
            return;
        }
        final boolean prev = torchEnabled;
        final boolean next = !prev;
        torchEnabled = next;
        uiHelpers.updateTorchButtonUi();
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
                            uiHelpers.updateTorchButtonUi();
                            uiHelpers.showToast(TdtuM3eStrings.get("error_generic"));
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
                uiHelpers.updateTorchButtonUi();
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

}
