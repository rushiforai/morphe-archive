package com.google.android.patch.cameralooks;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.SurfaceTexture;
import android.graphics.Typeface;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraManager;
import android.hardware.camera2.CaptureRequest;
import android.hardware.camera2.params.StreamConfigurationMap;
import android.media.MediaCodec;
import android.media.MediaCodecInfo;
import android.media.MediaCodecList;
import android.media.MediaFormat;
import android.media.MediaRecorder;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.util.Size;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.SurfaceView;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Dedicated "Open Gate" mode tab placed right next to "Slow Motion"
 * in Pixel Camera 11.3.038's native bottom ModeSwitcher carousel.
 *
 * - Leaves the stock Video tab 100% untouched (16:9).
 * - Inside Open Gate: always records full-sensor 4:3 (Auto: 4032x3024 ->
 *   4000x3000 -> 3840x2880 -> 1440x1080), EIS OFF, OIS ON, scaled bitrate.
 * - Clean, simple Pixel UI with Dual (16:9 + 9:16) crop guide overlay.
 */
public final class TomteOpenGate {
    public static final String TAG = "TomteOpenGate";

    private static final String PREF_STAB_MODE = "pref_video_stabilization_mode_key";
    private static final String PREF_BITRATE_PRESET = "pref_video_bitrate_key";
    private static final String PREF_CODEC = "pref_codec_format";
    private static final String PREF_HEVC = "pref_video_hevc_setting_key";

    // Resolution codes mapped directly to Pixel Camera 11.3 Luwu enum fields.
    public static final int RES_KEEP_STOCK = 0;
    public static final int RES_1080P_4X3 = 1; // Luwu.p -> 1440x1080
    public static final int RES_3024P_4X3 = 2; // Luwu.q -> 4032x3024
    public static final int RES_3000P_4X3 = 3; // Luwu.r -> 4000x3000
    public static final int RES_2880P_4X3 = 4; // Luwu.s -> 3840x2880

    private static final int MODE_VIDEO_ORDINAL = 2; // Ltfc.c ("VIDEO")
    private static final String TAG_GUIDE_VIEW = "tomte_open_gate_guide_view";
    private static final String TAG_OG_TAB = "tomte_open_gate_mode_tab";
    private static final int RES_LAYOUT_TAB = 0x7f0d00e8;
    private static final int RES_ID_TAB_TEXT = 0x7f0a034c;
    private static final int RES_ID_CREATOR_GRID = 0x7f0a0172;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Map<String, Integer> RES_CACHE = new HashMap<>();

    // Dedicated tab mode state (never alters stock Video tab).
    private static volatile boolean sOpenGateTabActive = false;
    private static volatile boolean sSessionActive = false;
    private static volatile int sModeOrdinal = -1;
    private static volatile boolean sPendingStepDownTo30 = false;
    private static volatile String sLastCameraId = "0";
    private static volatile Context sAppContext = null;
    private static volatile WeakReference<Activity> sActivityRef = new WeakReference<>(null);
    private static Toast sCurrentToast = null;

    private static final long GUIDE_VISIBLE_MS = 3500L;
    private static final long GUIDE_FADE_MS = 450L;
    private static volatile boolean sGuideAutoHidden = false;
    private static volatile boolean sHidCreatorGrid = false;
    private static volatile long sGuideShowEpoch = 0L;
    private static volatile String sLastGuideCameraId = "";
    private static final Runnable HIDE_GUIDE_RUNNABLE = TomteOpenGate::fadeOutGuide;
    private static final Runnable REFRESH_RUNNABLE = TomteOpenGate::refreshUi;

    private TomteOpenGate() {}

    // ---------- Lifecycle & Mode Hooks ----------

    public static void onModeChanged(int ordinal) {
        sModeOrdinal = ordinal;
        if (ordinal != MODE_VIDEO_ORDINAL) {
            // Left Video backend (e.g. switched to Photo, Slow Motion, Time Lapse, Portrait).
            sOpenGateTabActive = false;
            sSessionActive = false;
            sGuideAutoHidden = false;
            sLastGuideCameraId = "";
            MAIN.removeCallbacks(HIDE_GUIDE_RUNNABLE);
        }
        MAIN.post(REFRESH_RUNNABLE);
        MAIN.postDelayed(REFRESH_RUNNABLE, 250);
    }

    public static void onActivityResume(Activity activity) {
        if (activity == null) return;
        sAppContext = activity.getApplicationContext();
        sActivityRef = new WeakReference<>(activity);
        if (sOpenGateTabActive) {
            triggerGuideShow();
        }
        MAIN.post(REFRESH_RUNNABLE);
        MAIN.postDelayed(REFRESH_RUNNABLE, 350);
        MAIN.postDelayed(REFRESH_RUNNABLE, 800);
    }

    public static void onActivityPause(Activity activity) {
        if (activity == null) return;
        Activity current = sActivityRef.get();
        if (current == activity) {
            MAIN.removeCallbacks(HIDE_GUIDE_RUNNABLE);
            sActivityRef = new WeakReference<>(null);
        }
    }

    /**
     * Called from ModeSwitcher.l(...) whenever the user taps/swipes to a real stock mode.
     * Returns true if exiting Open Gate back to stock 16:9 Video (triggers clean recreate).
     */
    public static boolean onUserSwitchingToStockMode(int targetOrdinal) {
        if (!sOpenGateTabActive) {
            return false;
        }
        sOpenGateTabActive = false;
        sSessionActive = false;
        sGuideAutoHidden = false;
        sLastGuideCameraId = "";
        MAIN.removeCallbacks(HIDE_GUIDE_RUNNABLE);
        synchronized (RES_CACHE) {
            RES_CACHE.clear();
        }
        if (targetOrdinal == MODE_VIDEO_ORDINAL) {
            // Smooth in-place ViewfinderCover switch back to stock 16:9 Video (no Activity.recreate!).
            if (trySmoothVideoSwitch()) {
                Log.i(TAG, "Smoothly switched Open Gate -> stock Video (in-place)");
                MAIN.post(REFRESH_RUNNABLE);
                return true;
            }
            Activity a = sActivityRef.get();
            if (a != null && !a.isFinishing() && !a.isDestroyed()) {
                MAIN.postDelayed(() -> {
                    if (!a.isFinishing() && !a.isDestroyed()) {
                        a.recreate();
                    }
                }, 60);
                return true;
            }
        }
        MAIN.post(REFRESH_RUNNABLE);
        return false;
    }

    private static boolean trySmoothVideoSwitch() {
        try {
            Class<?> bridge = Class.forName("com.google.android.patch.cameralooks.TomteOpenGateBridge");
            Object res = bridge.getMethod("performSmoothSwitch").invoke(null);
            return Boolean.TRUE.equals(res);
        } catch (Throwable t) {
            Log.w(TAG, "trySmoothVideoSwitch failed", t);
            return false;
        }
    }

    public static boolean isOpenGateTabActive() {
        return sOpenGateTabActive;
    }

    public static boolean isActiveForSession() {
        return sOpenGateTabActive && sSessionActive && sModeOrdinal == MODE_VIDEO_ORDINAL;
    }

    // ---------- Preference Helpers ----------

    private static Context getAppContext() {
        Activity a = sActivityRef.get();
        if (a != null) return a.getApplicationContext();
        if (sAppContext != null) return sAppContext;
        try {
            Class<?> cls = Class.forName("com.google.android.patch.cameralooks.TomteInitHelper");
            Object ctx = cls.getField("sAppContext").get(null);
            if (ctx instanceof Context) {
                sAppContext = (Context) ctx;
                return sAppContext;
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private static SharedPreferences getPrefs(Context ctx) {
        if (ctx == null) return null;
        return ctx.getSharedPreferences(ctx.getPackageName() + "_preferences", Context.MODE_PRIVATE);
    }

    // ---------- Runtime Camera2 / MediaCodec Probing (Always 4:3 Full Sensor Auto) ----------

    public static int selectResolution(String cameraId, int fps) {
        sPendingStepDownTo30 = false;
        if (!sOpenGateTabActive) {
            sSessionActive = false;
            return RES_KEEP_STOCK;
        }

        Context ctx = getAppContext();
        if (ctx == null || cameraId == null) {
            sSessionActive = false;
            return RES_KEEP_STOCK;
        }

        sLastCameraId = cameraId;
        String mime = resolvePreferredMime(ctx);
        String cacheKey = cameraId + "|" + fps + "|" + mime;

        int chosen;
        synchronized (RES_CACHE) {
            Integer cached = RES_CACHE.get(cacheKey);
            if (cached != null) {
                chosen = cached;
            } else {
                chosen = probeBestCode(ctx, cameraId, fps, mime);
                RES_CACHE.put(cacheKey, chosen);
            }
        }

        // If 60fps fails for full-sensor 4:3, automatically step down to 30fps.
        if (fps > 30 && (chosen == RES_KEEP_STOCK || chosen == RES_1080P_4X3)) {
            int at30 = probeBestCode(ctx, cameraId, 30, mime);
            if (at30 != RES_KEEP_STOCK && at30 != RES_1080P_4X3) {
                chosen = at30;
                sPendingStepDownTo30 = true;
                showToast("Full Frame uses 30 fps");
            }
        }

        if (chosen == RES_KEEP_STOCK) {
            sSessionActive = false;
            Log.w(TAG, "No compatible 4:3 Open Gate size for cam=" + cameraId + " fps=" + fps);
        } else {
            sSessionActive = true;
            Size s = sizeForCode(chosen);
            Log.i(TAG, "Active Open Gate tab cam=" + cameraId + " size=" + s.getWidth() + "x" + s.getHeight()
                    + " reqFps=" + fps + " stepDown30=" + sPendingStepDownTo30 + " mime=" + mime);
            // Re-show guides freshly whenever switching between rear/front cameras.
            if (!cameraId.equals(sLastGuideCameraId)) {
                sLastGuideCameraId = cameraId;
                triggerGuideShow();
            }
        }
        // Schedule multiple refreshes so the new SurfaceView is guaranteed to be laid out after camera flip.
        MAIN.post(REFRESH_RUNNABLE);
        MAIN.postDelayed(REFRESH_RUNNABLE, 250);
        MAIN.postDelayed(REFRESH_RUNNABLE, 650);
        MAIN.postDelayed(REFRESH_RUNNABLE, 1100);
        return chosen;
    }

    private static void triggerGuideShow() {
        sGuideAutoHidden = false;
        sGuideShowEpoch++;
        MAIN.removeCallbacks(HIDE_GUIDE_RUNNABLE);
        MAIN.postDelayed(HIDE_GUIDE_RUNNABLE, GUIDE_VISIBLE_MS);
        Log.i(TAG, "triggerGuideShow epoch=" + sGuideShowEpoch + " cam=" + sLastCameraId);
    }

    private static void fadeOutGuide() {
        Activity activity = sActivityRef.get();
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        if (!(decor instanceof ViewGroup)) return;
        sGuideAutoHidden = true;
        final View existing = decor.findViewWithTag(TAG_GUIDE_VIEW);
        if (existing == null || existing.getVisibility() != View.VISIBLE) return;
        final long epoch = sGuideShowEpoch;
        existing.animate().cancel();
        existing.animate()
                .alpha(0f)
                .setDuration(GUIDE_FADE_MS)
                .withEndAction(() -> {
                    if (epoch == sGuideShowEpoch && sGuideAutoHidden) {
                        // Remove completely so the next show creates a clean view with zero stale animator state.
                        if (existing.getParent() instanceof ViewGroup) {
                            ((ViewGroup) existing.getParent()).removeView(existing);
                        }
                    }
                })
                .start();
        Log.i(TAG, "Auto-fading Open Gate guides after " + GUIDE_VISIBLE_MS + "ms (epoch=" + epoch + ")");
    }

    public static boolean consumeStepDownTo30() {
        boolean v = sPendingStepDownTo30;
        sPendingStepDownTo30 = false;
        return v;
    }

    public static boolean isOpenGateSize(int width, int height) {
        if (width <= 0 || height <= 0) return false;
        float ratio = (float) Math.max(width, height) / (float) Math.min(width, height);
        return Math.abs(ratio - (4f / 3f)) < 0.03f;
    }

    private static Size sizeForCode(int code) {
        switch (code) {
            case RES_3024P_4X3: return new Size(4032, 3024);
            case RES_3000P_4X3: return new Size(4000, 3000);
            case RES_2880P_4X3: return new Size(3840, 2880);
            case RES_1080P_4X3: return new Size(1440, 1080);
            default: return null;
        }
    }

    private static int probeBestCode(Context ctx, String cameraId, int fps, String mime) {
        try {
            CameraManager cm = (CameraManager) ctx.getSystemService(Context.CAMERA_SERVICE);
            if (cm == null) return RES_KEEP_STOCK;
            CameraCharacteristics cc = cm.getCameraCharacteristics(cameraId);
            StreamConfigurationMap map = cc.get(CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP);
            if (map == null) return RES_KEEP_STOCK;
            Size[] recorderSizes = map.getOutputSizes(MediaRecorder.class);
            if (recorderSizes == null || recorderSizes.length == 0) return RES_KEEP_STOCK;

            int[] candidates = {RES_3024P_4X3, RES_3000P_4X3, RES_2880P_4X3, RES_1080P_4X3};
            List<Size> sizeList = Arrays.asList(recorderSizes);

            for (int code : candidates) {
                Size target = sizeForCode(code);
                if (target == null || !sizeList.contains(target)) continue;
                if (isEncoderSupported(mime, target.getWidth(), target.getHeight(), fps)) {
                    return code;
                }
            }
            if (fps <= 30) {
                for (int code : candidates) {
                    Size target = sizeForCode(code);
                    if (target == null || !sizeList.contains(target)) continue;
                    if (isEncoderSizeSupported(mime, target.getWidth(), target.getHeight())) {
                        return code;
                    }
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "Capability probe failed for cam=" + cameraId, t);
        }
        return RES_KEEP_STOCK;
    }

    private static String resolvePreferredMime(Context ctx) {
        SharedPreferences p = getPrefs(ctx);
        if (p == null) return MediaFormat.MIMETYPE_VIDEO_HEVC;
        String codec = p.getString(PREF_CODEC, "");
        if (codec != null) {
            String lower = codec.toLowerCase(Locale.US);
            if (lower.contains("avc") || lower.contains("h264")) return MediaFormat.MIMETYPE_VIDEO_AVC;
            if (lower.contains("av1") || lower.contains("jellybean")) return MediaFormat.MIMETYPE_VIDEO_AV1;
            if (lower.contains("hevc") || lower.contains("h265")) return MediaFormat.MIMETYPE_VIDEO_HEVC;
        }
        boolean hevc = p.getBoolean(PREF_HEVC, true);
        return hevc ? MediaFormat.MIMETYPE_VIDEO_HEVC : MediaFormat.MIMETYPE_VIDEO_AVC;
    }

    private static boolean isEncoderSupported(String mime, int w, int h, int fps) {
        try {
            MediaCodecList list = new MediaCodecList(MediaCodecList.REGULAR_CODECS);
            for (MediaCodecInfo info : list.getCodecInfos()) {
                if (!info.isEncoder()) continue;
                for (String type : info.getSupportedTypes()) {
                    if (!type.equalsIgnoreCase(mime)) continue;
                    MediaCodecInfo.VideoCapabilities vc = info.getCapabilitiesForType(type).getVideoCapabilities();
                    if (vc != null && vc.areSizeAndRateSupported(w, h, fps)) return true;
                }
            }
        } catch (Throwable ignored) {}
        return false;
    }

    private static boolean isEncoderSizeSupported(String mime, int w, int h) {
        try {
            MediaCodecList list = new MediaCodecList(MediaCodecList.REGULAR_CODECS);
            for (MediaCodecInfo info : list.getCodecInfos()) {
                if (!info.isEncoder()) continue;
                for (String type : info.getSupportedTypes()) {
                    if (!type.equalsIgnoreCase(mime)) continue;
                    MediaCodecInfo.VideoCapabilities vc = info.getCapabilitiesForType(type).getVideoCapabilities();
                    if (vc != null && vc.isSizeSupported(w, h)) return true;
                }
            }
        } catch (Throwable ignored) {}
        return false;
    }

    // ---------- Preview Size Matching ----------

    public static Size resolvePreviewSize(Size videoSize, Size stockFallback) {
        if (!sOpenGateTabActive || videoSize == null || !isOpenGateSize(videoSize.getWidth(), videoSize.getHeight())) {
            return stockFallback;
        }
        Context ctx = getAppContext();
        if (ctx != null) {
            try {
                CameraManager cm = (CameraManager) ctx.getSystemService(Context.CAMERA_SERVICE);
                if (cm != null) {
                    CameraCharacteristics cc = cm.getCameraCharacteristics(sLastCameraId);
                    StreamConfigurationMap map = cc.get(CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP);
                    if (map != null) {
                        Size[] previewSizes = map.getOutputSizes(SurfaceTexture.class);
                        if (previewSizes != null) {
                            Size picked = pickPreviewFromList(Arrays.asList(previewSizes),
                                    videoSize.getWidth(), videoSize.getHeight());
                            if (picked != null) return picked;
                        }
                    }
                }
            } catch (Throwable t) {
                Log.w(TAG, "Preview lookup failed", t);
            }
        }
        return new Size(1440, 1080);
    }

    public static Size pickPreviewFromList(List<Size> supported, int videoW, int videoH) {
        if (supported == null || supported.isEmpty() || !isOpenGateSize(videoW, videoH)) {
            return null;
        }
        Size[] preferred = {
                new Size(1440, 1080),
                new Size(1280, 960),
                new Size(1600, 1200),
                new Size(1920, 1440),
                new Size(1024, 768),
                new Size(640, 480)
        };
        for (Size p : preferred) {
            if (supported.contains(p)) return p;
        }
        Size best = null;
        for (Size s : supported) {
            if (isOpenGateSize(s.getWidth(), s.getHeight()) && s.getWidth() <= 1920) {
                if (best == null || (s.getWidth() * s.getHeight()) > (best.getWidth() * best.getHeight())) {
                    best = s;
                }
            }
        }
        return best;
    }

    // ---------- MediaCodec Bitrate Scaling ----------

    public static void adjustMediaFormat(MediaFormat format, MediaCodec codec) {
        if (!sOpenGateTabActive || format == null || codec == null) return;
        try {
            int w = format.getInteger(MediaFormat.KEY_WIDTH);
            int h = format.getInteger(MediaFormat.KEY_HEIGHT);
            if (!isOpenGateSize(w, h) || w <= 1440) return;

            String preset = "stock";
            SharedPreferences p = getPrefs(getAppContext());
            if (p != null) {
                String v = p.getString(PREF_BITRATE_PRESET, "stock");
                if (v != null) preset = v;
            }
            int baseBitrate = format.getInteger(MediaFormat.KEY_BIT_RATE);
            int targetBitrate = baseBitrate;
            if ("stock".equals(preset)) {
                float pixelRatio = ((float) w * (float) h) / (3840f * 2160f);
                if (pixelRatio > 1.05f) {
                    targetBitrate = Math.round(baseBitrate * pixelRatio);
                }
            }
            String mime = format.getString(MediaFormat.KEY_MIME);
            MediaCodecInfo.VideoCapabilities vc = codec.getCodecInfo()
                    .getCapabilitiesForType(mime).getVideoCapabilities();
            if (vc != null) {
                targetBitrate = vc.getBitrateRange().clamp(targetBitrate);
            }
            format.setInteger(MediaFormat.KEY_BIT_RATE, targetBitrate);
            Log.i(TAG, "Configured Open Gate encoder " + mime + " " + w + "x" + h
                    + " bitrate=" + (targetBitrate / 1_000_000f) + " Mbps");
        } catch (Throwable t) {
            Log.w(TAG, "adjustMediaFormat failed", t);
        }
    }

    // ---------- Camera2 EIS / OIS Override (Only inside Open Gate Tab) ----------

    public static void applyCaptureRequest(CaptureRequest.Builder builder) {
        if (builder == null || !isActiveForSession()) return;
        try {
            builder.set(CaptureRequest.CONTROL_VIDEO_STABILIZATION_MODE,
                    CaptureRequest.CONTROL_VIDEO_STABILIZATION_MODE_OFF);
            boolean stabOff = false;
            SharedPreferences p = getPrefs(getAppContext());
            if (p != null) {
                stabOff = "off".equals(p.getString(PREF_STAB_MODE, "standard"));
            }
            builder.set(CaptureRequest.LENS_OPTICAL_STABILIZATION_MODE,
                    stabOff ? CaptureRequest.LENS_OPTICAL_STABILIZATION_MODE_OFF
                            : CaptureRequest.LENS_OPTICAL_STABILIZATION_MODE_ON);
        } catch (Throwable t) {
            Log.w(TAG, "applyCaptureRequest failed", t);
        }
    }

    public static int filterCreatorGridVisibility(int requestedVisibility) {
        if (sOpenGateTabActive && requestedVisibility == View.VISIBLE) {
            sHidCreatorGrid = true;
            return View.GONE;
        }
        return requestedVisibility;
    }

    private static void syncCreatorGridVisibility(View decor, boolean inFullFrame) {
        if (decor == null) return;
        View creatorGrid = decor.findViewById(RES_ID_CREATOR_GRID);
        if (creatorGrid == null) return;
        if (inFullFrame) {
            if (creatorGrid.getVisibility() == View.VISIBLE) {
                sHidCreatorGrid = true;
                creatorGrid.setVisibility(View.GONE);
            }
        } else if (sHidCreatorGrid) {
            sHidCreatorGrid = false;
            creatorGrid.setVisibility(View.VISIBLE);
        }
    }

    // ---------- Native Pixel ModeSwitcher Tab + Dual Crop Guide ----------

    private static void refreshUi() {
        Activity activity = sActivityRef.get();
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        if (!(decor instanceof ViewGroup)) return;

        boolean inFullFrame = sOpenGateTabActive && sModeOrdinal == MODE_VIDEO_ORDINAL;
        syncCreatorGridVisibility(decor, inFullFrame);

        // Attach GuideOverlayView directly above the active preview SurfaceView (and BELOW all
        // bottom sheets, Video settings, zoom pills, shutter, and ModeSwitcher!).
        FrameLayout contentHost = decor.findViewById(android.R.id.content);
        if (contentHost == null) return;

        GuideOverlayView existing = decor.findViewWithTag(TAG_GUIDE_VIEW);
        if (!inFullFrame) {
            MAIN.removeCallbacks(HIDE_GUIDE_RUNNABLE);
            if (existing != null) {
                existing.animate().cancel();
                existing.setVisibility(View.GONE);
            }
            return;
        }

        if (sGuideAutoHidden) {
            if (existing != null) {
                existing.animate().cancel();
                existing.setVisibility(View.GONE);
            }
            return;
        }

        View preview = findLargestPreview(decor);
        ViewGroup targetParent = contentHost;
        int insertIndex = 0; // index 0 = behind UI layers if fallback
        if (preview != null && preview.getParent() instanceof ViewGroup) {
            ViewGroup pp = (ViewGroup) preview.getParent();
            targetParent = pp;
            insertIndex = Math.min(pp.indexOfChild(preview) + 1, pp.getChildCount());
        }

        // Remove stale view if switching parent, dropped behind a replaced SurfaceView,
        // or previously faded out by RenderThread animator.
        boolean wrongZ = (preview != null && existing != null
                && existing.getParent() == targetParent
                && targetParent.indexOfChild(existing) <= targetParent.indexOfChild(preview));
        if (existing != null && (existing.getParent() != targetParent || wrongZ || existing.getAlpha() < 0.99f)) {
            existing.animate().cancel();
            if (existing.getParent() instanceof ViewGroup) {
                ((ViewGroup) existing.getParent()).removeView(existing);
            }
            existing = null;
        }

        if (existing == null) {
            existing = new GuideOverlayView(activity);
            existing.setTag(TAG_GUIDE_VIEW);
            // Recompute insertIndex AFTER any removeView(existing) above so count is accurate.
            if (preview != null && preview.getParent() == targetParent) {
                insertIndex = Math.min(targetParent.indexOfChild(preview) + 1, targetParent.getChildCount());
            } else {
                insertIndex = Math.min(insertIndex, targetParent.getChildCount());
            }
            ViewGroup.LayoutParams lp = targetParent instanceof FrameLayout
                    ? new FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
                    : new ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            targetParent.addView(existing, insertIndex, lp);
        }
        // Always ensure alpha & visibility are reset while within the show window.
        existing.animate().cancel();
        existing.setAlpha(1f);
        existing.setVisibility(View.VISIBLE);
        existing.invalidate();
        Log.i(TAG, "Guide VISIBLE cam=" + sLastCameraId + " parent=" + targetParent.getClass().getSimpleName()
                + " idx=" + targetParent.indexOfChild(existing)
                + " size=" + existing.getWidth() + "x" + existing.getHeight()
                + " prev=" + (preview == null ? "null" : preview.getWidth() + "x" + preview.getHeight()));
    }

    /**
     * Called directly from Lsst.d(View, Ltfc) right after SLOW_MOTION is added,
     * so Lsst.onLayout includes "Open Gate" natively in Lsta's pill label list.
     */
    public static void attachTabAfterSlowMotion(LinearLayout strip) {
        if (strip == null || strip.findViewWithTag(TAG_OG_TAB) != null) return;
        try {
            Context ctx = strip.getContext();
            View ogTab = LayoutInflater.from(ctx).inflate(RES_LAYOUT_TAB, strip, false);
            ogTab.setTag(TAG_OG_TAB);
            TextView ogTv = ogTab.findViewById(RES_ID_TAB_TEXT);
            if (ogTv != null) {
                ogTv.setText("Full Frame");
                // Copy exact font/size/spacing from the Slow Motion tab just added.
                if (strip.getChildCount() > 0) {
                    View refTab = strip.getChildAt(strip.getChildCount() - 1);
                    TextView refTv = refTab.findViewById(RES_ID_TAB_TEXT);
                    if (refTv != null) {
                        ogTv.setTextSize(TypedValue.COMPLEX_UNIT_PX, refTv.getTextSize());
                        ogTv.setTypeface(refTv.getTypeface());
                        ogTv.setLetterSpacing(refTv.getLetterSpacing());
                        ogTv.setTextColor(refTv.getTextColors());
                        ogTv.setPadding(refTv.getPaddingLeft(), refTv.getPaddingTop(),
                                refTv.getPaddingRight(), refTv.getPaddingBottom());
                    }
                }
            }
            ogTab.setContentDescription("Full Frame 4:3 video mode");
            ogTab.setOnClickListener(v -> {
                Activity a = sActivityRef.get();
                if (a != null) {
                    enterOpenGateMode(a);
                } else if (ctx instanceof Activity) {
                    enterOpenGateMode((Activity) ctx);
                }
            });
            strip.addView(ogTab);
            Log.i(TAG, "Native Open Gate tab added in Lsst right after Slow Motion at idx=" + (strip.getChildCount() - 1));
        } catch (Throwable t) {
            Log.w(TAG, "attachTabAfterSlowMotion failed", t);
        }
    }

    /**
     * Called from Lsst.c(Ltfc, Z) to redirect Video's active pill onto the Open Gate tab
     * whenever sOpenGateTabActive is true.
     */
    public static View maybeSubstituteSelectedTab(LinearLayout strip, View stockTab, int targetOrdinal) {
        if (!sOpenGateTabActive || targetOrdinal != MODE_VIDEO_ORDINAL || strip == null) {
            return stockTab;
        }
        View ogTab = strip.findViewWithTag(TAG_OG_TAB);
        return ogTab != null ? ogTab : stockTab;
    }

    /**
     * Called from Lsst.j(View) before clearing previous selection / reading Lsst.b map
     * so stock Lsst.k(View, false) never NPEs when deselecting our custom Open Gate tab.
     */
    public static boolean isOpenGateTabView(View view) {
        return view != null && TAG_OG_TAB.equals(view.getTag());
    }

    private static void enterOpenGateMode(Activity activity) {
        if (sOpenGateTabActive) return;
        sOpenGateTabActive = true;
        sLastGuideCameraId = "";
        if (activity != null && activity.getWindow() != null) {
            syncCreatorGridVisibility(activity.getWindow().getDecorView(), true);
        }
        triggerGuideShow();
        synchronized (RES_CACHE) {
            RES_CACHE.clear();
        }
        // Smooth in-place ViewfinderCover + pill slide (zero Activity.recreate() black flash!).
        if (trySmoothVideoSwitch()) {
            Log.i(TAG, "User tapped Open Gate tab -> smooth in-place 4:3 switch");
            MAIN.postDelayed(REFRESH_RUNNABLE, 200);
            MAIN.postDelayed(REFRESH_RUNNABLE, 600);
            return;
        }
        Log.i(TAG, "User tapped Open Gate tab -> fallback recreate into 4:3 full sensor");
        MAIN.postDelayed(() -> {
            if (!activity.isFinishing() && !activity.isDestroyed()) {
                activity.recreate();
            }
        }, 60);
    }

    private static LinearLayout findVideoModeStrip(View v) {
        if (v == null || v.getVisibility() != View.VISIBLE) return null;
        if (v instanceof LinearLayout && v.getParent() instanceof HorizontalScrollView) {
            LinearLayout ll = (LinearLayout) v;
            for (int i = 0; i < ll.getChildCount(); i++) {
                View child = ll.getChildAt(i);
                TextView tv = child.findViewById(RES_ID_TAB_TEXT);
                if (tv != null && tv.getText() != null
                        && "Slow Motion".equalsIgnoreCase(tv.getText().toString().trim())) {
                    return ll;
                }
            }
        }
        if (!(v instanceof ViewGroup)) return null;
        ViewGroup vg = (ViewGroup) v;
        for (int i = 0; i < vg.getChildCount(); i++) {
            LinearLayout hit = findVideoModeStrip(vg.getChildAt(i));
            if (hit != null) return hit;
        }
        return null;
    }

    private static void showToast(String msg) {
        MAIN.post(() -> {
            Context ctx = getAppContext();
            if (ctx == null) return;
            if (sCurrentToast != null) sCurrentToast.cancel();
            sCurrentToast = Toast.makeText(ctx, msg, Toast.LENGTH_SHORT);
            sCurrentToast.show();
        });
    }

    private static int dp(Context ctx, float dp) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, dp, ctx.getResources().getDisplayMetrics()));
    }

    private static View findLargestPreview(View v) {
        if (v == null || v.getVisibility() != View.VISIBLE) return null;
        if ((v instanceof SurfaceView || v instanceof TextureView)
                && v.getWidth() > 200 && v.getHeight() > 200) {
            return v;
        }
        if (!(v instanceof ViewGroup)) return null;
        ViewGroup vg = (ViewGroup) v;
        View best = null;
        long bestArea = 0;
        for (int i = 0; i < vg.getChildCount(); i++) {
            View hit = findLargestPreview(vg.getChildAt(i));
            if (hit != null) {
                long area = (long) hit.getWidth() * hit.getHeight();
                if (area > bestArea) {
                    bestArea = area;
                    best = hit;
                }
            }
        }
        return best;
    }

    // ---------- Custom View: Native Pixel-Style Dual (16:9 + 9:16) Crop Guide ----------

    private static final class GuideOverlayView extends View {
        private final Paint mattePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint hairlineShadow = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint hairline169 = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint hairline916 = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path clipPath = new Path();
        private final Path unionPath = new Path();
        private final Path tmpRectPath = new Path();
        private final RectF frame = new RectF();
        private final RectF box169 = new RectF();
        private final RectF box916 = new RectF();
        private final int[] tmpLoc = new int[2];
        private final int[] selfLoc = new int[2];
        private final float cornerRadiusPx;
        private final float insetPx;
        private final float pad10Px;
        private final float pad16Px;

        GuideOverlayView(Context ctx) {
            super(ctx);
            setClickable(false);
            setFocusable(false);
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);

            float density = ctx.getResources().getDisplayMetrics().density;
            // Match Pixel Camera's Social Media Grid rounded frame aesthetic.
            cornerRadiusPx = 16f * density;
            insetPx = 1.0f * density;
            pad10Px = 10f * density;
            pad16Px = 16f * density;

            // Very light 14% scrim strictly on the 4 outer corner waste regions.
            mattePaint.setStyle(Paint.Style.FILL);
            mattePaint.setColor(Color.parseColor("#24000000"));

            // Subtle dark halo behind white hairlines for legibility on bright scenes.
            hairlineShadow.setStyle(Paint.Style.STROKE);
            hairlineShadow.setColor(Color.parseColor("#26000000"));
            hairlineShadow.setStrokeWidth(2.0f * density);

            // Pixel Camera native 1.0dp pure-white hairlines (creator_gridlines_stroke_width).
            hairline169.setStyle(Paint.Style.STROKE);
            hairline169.setColor(Color.parseColor("#99FFFFFF"));
            hairline169.setStrokeWidth(1.0f * density);

            hairline916.setStyle(Paint.Style.STROKE);
            hairline916.setColor(Color.parseColor("#CCFFFFFF"));
            hairline916.setStrokeWidth(1.0f * density);

            // Subtle borderless Google Sans label with gentle shadow (no black box).
            labelPaint.setColor(Color.parseColor("#E0FFFFFF"));
            labelPaint.setTextSize(TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_SP, 10.5f, ctx.getResources().getDisplayMetrics()));
            labelPaint.setTypeface(Typeface.create("google-sans-medium", Typeface.NORMAL));
            labelPaint.setLetterSpacing(0.03f);
            labelPaint.setShadowLayer(2.5f * density, 0f, 0.75f * density, Color.parseColor("#80000000"));
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            resolvePreviewRect(frame);
            if (frame.width() < 100 || frame.height() < 100) return;

            computeFitBox(frame, 16f / 9f, box169);
            computeFitBox(frame, 9f / 16f, box916);

            box169.inset(insetPx, insetPx);
            box916.inset(insetPx, insetPx);

            // Airy outer corner scrim outside (16:9 ∪ 9:16), matching rounded geometry.
            clipPath.reset();
            clipPath.addRect(frame, Path.Direction.CW);
            unionPath.reset();
            unionPath.addRoundRect(box169, cornerRadiusPx, cornerRadiusPx, Path.Direction.CW);
            tmpRectPath.reset();
            tmpRectPath.addRoundRect(box916, cornerRadiusPx, cornerRadiusPx, Path.Direction.CW);
            unionPath.op(tmpRectPath, Path.Op.UNION);
            clipPath.op(unionPath, Path.Op.DIFFERENCE);
            canvas.drawPath(clipPath, mattePaint);

            // Soft 1dp rounded Pixel-style frames (zero dashed lines, zero corner clutter).
            canvas.drawRoundRect(box169, cornerRadiusPx, cornerRadiusPx, hairlineShadow);
            canvas.drawRoundRect(box169, cornerRadiusPx, cornerRadiusPx, hairline169);

            canvas.drawRoundRect(box916, cornerRadiusPx, cornerRadiusPx, hairlineShadow);
            canvas.drawRoundRect(box916, cornerRadiusPx, cornerRadiusPx, hairline916);

            // Clean floating Google Sans labels tucked neatly inside each rounded frame.
            canvas.drawText("16:9", box169.left + pad10Px, box169.top + pad16Px, labelPaint);
            float w916 = labelPaint.measureText("9:16");
            canvas.drawText("9:16", box916.right - w916 - pad10Px, box916.top + pad16Px, labelPaint);
        }

        private static void computeFitBox(RectF outer, float targetRatio, RectF out) {
            float ow = outer.width();
            float oh = outer.height();
            float outerRatio = ow / oh;
            if (targetRatio > outerRatio) {
                float h = ow / targetRatio;
                float top = outer.top + (oh - h) * 0.5f;
                out.set(outer.left, top, outer.right, top + h);
            } else {
                float w = oh * targetRatio;
                float left = outer.left + (ow - w) * 0.5f;
                out.set(left, outer.top, left + w, outer.bottom);
            }
        }

        private void resolvePreviewRect(RectF out) {
            Activity activity = sActivityRef.get();
            if (activity != null && activity.getWindow() != null) {
                View best = findLargestPreview(activity.getWindow().getDecorView());
                if (best != null) {
                    best.getLocationInWindow(tmpLoc);
                    getLocationInWindow(selfLoc);
                    float l = tmpLoc[0] - selfLoc[0];
                    float t = tmpLoc[1] - selfLoc[1];
                    out.set(l, t, l + best.getWidth(), t + best.getHeight());
                    return;
                }
            }
            float vw = getWidth();
            float vh = getHeight();
            float ratio = vw >= vh ? (4f / 3f) : (3f / 4f);
            computeFitBox(new RectF(0, 0, vw, vh), ratio, out);
        }

        private static View findLargestPreview(View v) {
            if (v == null || v.getVisibility() != View.VISIBLE) return null;
            if ((v instanceof SurfaceView || v instanceof TextureView)
                    && v.getWidth() > 200 && v.getHeight() > 200) {
                return v;
            }
            if (!(v instanceof ViewGroup)) return null;
            ViewGroup vg = (ViewGroup) v;
            View best = null;
            long bestArea = 0;
            for (int i = 0; i < vg.getChildCount(); i++) {
                View hit = findLargestPreview(vg.getChildAt(i));
                if (hit != null) {
                    long area = (long) hit.getWidth() * hit.getHeight();
                    if (area > bestArea) {
                        bestArea = area;
                        best = hit;
                    }
                }
            }
            return best;
        }
    }
}
