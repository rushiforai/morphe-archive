/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketVideoHelper.java
// Java / Android API 26+ / Lossless square video passthrough & adaptive Media3 bitrate controller

package app.zaxor.extension.locket;

import app.zaxor.aurora.AuroraReflectCache;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.os.SystemClock;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Runtime helper invoked by DEX hooks in {@code VideoTransformer.cropVideo} and Media3's
 * {@code DefaultEncoderFactory.<init>}.
 *
 * <ol>
 *   <li><b>Lossless square video passthrough</b> ({@link LocketPatchFeature#VIDEO_PASSTHROUGH}):
 *       when a video already matches the target square dimensions (accounting for 90/270-degree
 *       display rotation) and stays under Locket's upload ceiling ({@code <= 5.8 MB}), stream-copies
 *       the file directly to {@code outputFile} and resolves the React Native {@code Promise}
 *       without re-encoding.</li>
 *   <li><b>Adaptive video bitrate</b> ({@link LocketPatchFeature#HIGH_QUALITY_MEDIA}):
 *       short clips ({@code <= 15s} and {@code <= 5.8 MB}) clear any pending bitrate override so
 *       Media3 preserves full uncapped 1080p quality; longer or oversized clips stage a target
 *       bitrate clamped to {@code 500 kbps..8 Mbps} targeting a {@code 5.5 MB} upload budget
 *       (silent video).</li>
 * </ol>
 */
@SuppressWarnings("unused")
public final class LocketVideoHelper {

    private static final long PASSTHROUGH_MAX_BYTES = 5_800_000L;
    private static final long ADAPTIVE_BUDGET_BYTES = 5_500_000L;
    private static final long SHORT_CLIP_MAX_MS = 15_000L;
    private static final long MIN_BITRATE_BPS = 500_000L;
    private static final long MIN_ADAPTIVE_VIDEO_BITRATE_BPS = 80_000L;
    private static final long MAX_BITRATE_BPS = 8_000_000L;
    private static final int COPY_BUFFER_BYTES = 64 * 1024;
    private static final long VIDEO_EFFECT_SESSION_TTL_MS = 600_000L;

    private static final long MEDIA3_TIME_UNSET = Long.MIN_VALUE + 1L;

    private static final ThreadLocal<Integer> PENDING_BITRATE_BPS = new ThreadLocal<>();
    private static final ThreadLocal<int[]> PENDING_TARGET_DIMS = new ThreadLocal<>();
    private static final ThreadLocal<Boolean> PENDING_VIDEO_TRANSCODE_ACTIVE = new ThreadLocal<>();

    // Exclusive Stage-1 InputSwitcher DefaultShaderProgram instances (run BEFORE OverlayShaderProgram).
    private static final Map<Object, Boolean> STAGE_ONE_SHADERS =
            Collections.synchronizedMap(new WeakHashMap<>());

    // Shared across JS thread -> Media3 Effect:GlThread during active VideoTransformer.cropVideo transcodes.
    private static volatile float[] activeVideoRgbMatrix;
    private static volatile long activeVideoRgbMatrixUntilMs;
    private static volatile boolean loggedActiveVideoRgbApply;
    private static volatile boolean activePreserveAudioPitch;

    // Dynamically discovered Media3 OverlayEffect & BitmapOverlay class names (zero hardcoded R8 names).
    private static volatile String media3OverlayEffectClassName;
    private static volatile String media3BitmapOverlayClassName;
    private static volatile String media3BitmapOverlayFactoryName;

    // Dynamically discovered Media3 SpeedProvider interface & method names (zero hardcoded R8 names).
    private static volatile String media3SpeedProviderInterfaceName;
    private static volatile String media3SpeedProviderGetSpeedMethod;
    private static volatile String media3SpeedProviderNextChangeMethod;

    private static volatile Method createMapMethod;
    private static volatile Method putStringMethod;
    private static volatile Method putDoubleMethod;
    private static volatile Method resolveMethod;

    private LocketVideoHelper() {
    }

    /** Registers dynamically resolved Media3 OverlayEffect & BitmapOverlay symbols from MainApplication.onCreate. */
    public static void registerMedia3OverlayClasses(
            String overlayEffectJavaName,
            String bitmapOverlayJavaName,
            String bitmapOverlayFactoryMethod
    ) {
        media3OverlayEffectClassName = overlayEffectJavaName;
        media3BitmapOverlayClassName = bitmapOverlayJavaName;
        media3BitmapOverlayFactoryName = bitmapOverlayFactoryMethod;
    }

    /** Single-register bridge taking {@code "overlayJavaName|bitmapOverlayJavaName|factoryMethod"}. */
    public static void registerMedia3OverlaySpec(String spec) {
        if (spec == null || spec.isEmpty()) {
            return;
        }
        String[] parts = spec.split("\\|");
        if (parts.length == 3 && !parts[0].isEmpty() && !parts[1].isEmpty() && !parts[2].isEmpty()) {
            registerMedia3OverlayClasses(parts[0], parts[1], parts[2]);
            LocketPatchesLogger.debug("Video", "Registered Media3 overlay classes: " + parts[0] + " / " + parts[1] + "." + parts[2]);
        }
    }

    /** Single-register bridge taking {@code "speedProviderIface|getSpeedMethod|nextChangeMethod"}. */
    public static void registerMedia3SpeedProviderSpec(String spec) {
        if (spec == null || spec.isEmpty()) {
            return;
        }
        String[] parts = spec.split("\\|");
        if (parts.length == 3 && !parts[0].isEmpty() && !parts[1].isEmpty() && !parts[2].isEmpty()) {
            media3SpeedProviderInterfaceName = parts[0];
            media3SpeedProviderGetSpeedMethod = parts[1];
            media3SpeedProviderNextChangeMethod = parts[2];
            LocketPatchesLogger.debug("Video", "Registered Media3 SpeedProvider: " + parts[0] + " (" + parts[1] + "/" + parts[2] + ")");
        }
    }

    /** Parses a speed preset string ({@code 0.5}, {@code 0.75}, {@code 1.0}, {@code 1.5}, {@code 2.0}). */
    public static float parseVideoSpeedMultiplier(String rawPreset) {
        if (rawPreset == null || rawPreset.isEmpty()) {
            return 1.0f;
        }
        try {
            float v = Float.parseFloat(rawPreset.trim());
            if (Float.isNaN(v) || Float.isInfinite(v)) {
                return 1.0f;
            }
            if (v < 0.25f) return 0.25f;
            if (v > 4.0f) return 4.0f;
            return v;
        } catch (NumberFormatException ignored) {
            return 1.0f;
        }
    }

    static boolean isVideoSpeedFeatureActive() {
        return !LocketPatchesSettings.isPaused()
                && LocketPatchesSettings.isApplied(LocketPatchFeature.VIDEO_SPEED_AND_MUTE)
                && LocketPatchesSettings.isActive(LocketPatchFeature.VIDEO_SPEED_AND_MUTE);
    }

    static float getActiveVideoSpeedMultiplier() {
        if (!isVideoSpeedFeatureActive()) {
            return 1.0f;
        }
        return parseVideoSpeedMultiplier(
                LocketPatchesSettings.getOptionString(LocketPatchOption.VIDEO_PLAYBACK_SPEED));
    }

    static boolean isVideoMuteExportAudioActive() {
        return isVideoSpeedFeatureActive()
                && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.VIDEO_MUTE_EXPORT_AUDIO);
    }

    /**
     * Hooked right before {@code iput-boolean EditedMediaItem.removeAudio}.
     * Strips the audio track cleanly during {@code VideoTransformer.cropVideo} when requested.
     */
    public static boolean resolveRemoveAudio(boolean stockRemoveAudio) {
        if (Boolean.TRUE.equals(PENDING_VIDEO_TRANSCODE_ACTIVE.get()) && isVideoMuteExportAudioActive()) {
            LocketPatchesLogger.info("Video", "Applied Media3 EditedMediaItem.removeAudio=true (silent video export)");
            return true;
        }
        return stockRemoveAudio;
    }

    /**
     * Hooked right before {@code iput-object EditedMediaItem.speedProvider}.
     * Returns a lightweight dynamic {@link Proxy} implementing Media3's obfuscated {@code SpeedProvider}
     * interface so Media3 scales both video timestamps and pitch-corrected audio cleanly.
     */
    public static Object resolveSpeedProvider(Object stockSpeedProvider) {
        if (!Boolean.TRUE.equals(PENDING_VIDEO_TRANSCODE_ACTIVE.get())) {
            return stockSpeedProvider;
        }
        final float rawSpeed = getActiveVideoSpeedMultiplier();
        final boolean voiceFxOn = LocketVideoAudioMixer.isVoiceFxActive();
        if (Math.abs(rawSpeed - 1.0f) < 0.01f && !voiceFxOn) {
            return stockSpeedProvider;
        }
        // Media3 SpeedChangingAudioProcessor only engages SonicAudioProcessor when speed != 1.0f.
        // Using 1.001f when Voice FX is active at 1.0x speed keeps duration change <0.1% while
        // reliably triggering SonicAudioProcessor.setPitch() via resolveAudioPitchForSpeed().
        final float speed = (voiceFxOn && Math.abs(rawSpeed - 1.0f) < 0.01f) ? 1.001f : rawSpeed;
        if (stockSpeedProvider != null && Proxy.isProxyClass(stockSpeedProvider.getClass())) {
            return stockSpeedProvider;
        }
        String ifaceName = media3SpeedProviderInterfaceName;
        final String getSpeedName = media3SpeedProviderGetSpeedMethod;
        final String nextChangeName = media3SpeedProviderNextChangeMethod;
        if (ifaceName == null || getSpeedName == null || nextChangeName == null) {
            return stockSpeedProvider;
        }
        try {
            ClassLoader cl = stockSpeedProvider != null
                    ? stockSpeedProvider.getClass().getClassLoader()
                    : LocketVideoHelper.class.getClassLoader();
            Class<?> iface = AuroraReflectCache.findClass(cl, ifaceName);
            if (iface == null) {
                return stockSpeedProvider;
            }
            Object proxy = createSpeedProviderProxy(iface, getSpeedName, nextChangeName, speed);
            LocketPatchesLogger.info("Video", "Applied Media3 EditedMediaItem.speedProvider (" + speed + "x)");
            return proxy;
        } catch (Throwable t) {
            LocketPatchesLogger.warn("Video", "Video speed hook skipped: " + t.getMessage());
            return stockSpeedProvider;
        }
    }

    /** Pure-JVM testable factory building a dynamic {@code SpeedProvider} proxy for any 2-method interface. */
    static Object createSpeedProviderProxy(
            Class<?> speedProviderIface,
            final String getSpeedMethodName,
            final String nextChangeMethodName,
            final float speedMultiplier
    ) {
        InvocationHandler handler = (proxy, method, args) -> {
            String name = method.getName();
            if (getSpeedMethodName.equals(name)) {
                return Float.valueOf(speedMultiplier);
            }
            if (nextChangeMethodName.equals(name)) {
                return Long.valueOf(MEDIA3_TIME_UNSET);
            }
            if ("equals".equals(name) && args != null && args.length == 1) {
                return Boolean.valueOf(proxy == args[0]);
            }
            if ("hashCode".equals(name)) {
                return Integer.valueOf(System.identityHashCode(proxy));
            }
            if ("toString".equals(name)) {
                return "LocketSpeedProvider(" + speedMultiplier + "x)";
            }
            return null;
        };
        return Proxy.newProxyInstance(
                speedProviderIface.getClassLoader(),
                new Class<?>[]{speedProviderIface},
                handler
        );
    }

    /** Returns {@code true} when any non-layout Media3 video effect, speed, or audio mute requires transcoding. */
    static boolean hasActiveVideoEffects() {
        return hasActiveVideoEffects(true, true);
    }

    /**
     * Checks whether video transcoding is required instead of raw passthrough.
     * {@code includeNoCropFit} can be {@code false} when source dimensions are already 1:1 square
     * (verified via MediaMetadataRetriever) so square videos still enjoy lossless passthrough.
     */
    static boolean hasActiveVideoEffects(boolean isCameraVideo, boolean includeNoCropFit) {
        if (isVideoMuteExportAudioActive()
                || Math.abs(getActiveVideoSpeedMultiplier() - 1.0f) >= 0.01f
                || LocketVideoAudioMixer.isVoiceFxActive()
                || LocketColorToneEngine.hasNonNeutralTone()
                || LocketColorToneEngine.shouldPreviewLutOnViewfinder()) {
            return true;
        }
        if (!LocketPatchesSettings.isApplied(LocketPatchFeature.VIDEO_FILTERS_AND_STAMP)
                || !LocketPatchesSettings.isActive(LocketPatchFeature.VIDEO_FILTERS_AND_STAMP)) {
            return false;
        }
        if (includeNoCropFit && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.VIDEO_NO_CROP_FIT)) {
            return true;
        }
        if (LocketPatchesSettings.getOptionBoolean(LocketPatchOption.VIDEO_FILTER_SYNC)
                && !LocketPhotoProcessor.FILTER_NONE.equals(LocketPhotoProcessor.getActiveFilterPreset(isCameraVideo))) {
            return true;
        }
        return LocketPatchesSettings.getOptionBoolean(LocketPatchOption.VIDEO_DATE_STAMP_SYNC)
                && LocketPatchesSettings.isApplied(LocketPatchFeature.RETRO_DATE_STAMP)
                && LocketPatchesSettings.isActive(LocketPatchFeature.RETRO_DATE_STAMP);
    }

    /** Distinguishes app-captured VisionCamera temp video files from gallery/DCIM/content:// imports. */
    static boolean isCameraCaptureVideoUri(String uriString) {
        if (uriString == null || uriString.trim().isEmpty()) {
            return false;
        }
        String lower = uriString.trim().toLowerCase(Locale.US);
        if (lower.startsWith("content://")) {
            return false;
        }
        if (lower.contains("/dcim/") || lower.contains("/movies/")
                || lower.contains("/pictures/") || lower.contains("/download/")) {
            return false;
        }
        return lower.contains("/cache/") || lower.contains("mrousavy")
                || lower.contains("visioncamera") || lower.contains("com.locket.locket");
    }

    /**
     * Hooked inside Media3's {@code SpeedChangingAudioProcessor.updateSpeed(float)} right before
     * {@code SonicAudioProcessor.setPitch(speed)}. Returns {@code 1.0f} when Locket speed scaling
     * is active so Slow-Mo (0.5x) and Time-Lapse (2x) preserve natural human voice pitch.
     */
    public static float resolveAudioPitchForSpeed(float stockPitch) {
        if (LocketVideoAudioMixer.isVoiceFxActive()) {
            float voicePitch = LocketVideoAudioMixer.getActiveVoiceFxPitch();
            if (Math.abs(voicePitch - 1.0f) >= 0.01f) {
                return voicePitch;
            }
        }
        if (activePreserveAudioPitch
                && isVideoSpeedFeatureActive()
                && Math.abs(getActiveVideoSpeedMultiplier() - 1.0f) >= 0.01f) {
            return 1.0f;
        }
        return stockPitch;
    }

    /**
     * Hooked inside Media3 {@code PlayerView.<init>} right before its {@code surface_type} branch.
     * Switches {@code SURFACE_TYPE_SURFACE_VIEW (1)} to {@code SURFACE_TYPE_TEXTURE_VIEW (2)}
     * when live camera or video GPU filters are active so video previews composite cleanly in-window
     * at {@code z=0} above CameraX {@code TextureView} and AMOLED backdrops with crisp rounded corners.
     */
    public static int resolvePlayerSurfaceType(int stockSurfaceType) {
        if (stockSurfaceType == 1
                && (LocketPhotoProcessor.shouldUseCompatiblePreviewMode()
                || (LocketPatchesSettings.isApplied(LocketPatchFeature.VIDEO_FILTERS_AND_STAMP)
                && LocketPatchesSettings.isActive(LocketPatchFeature.VIDEO_FILTERS_AND_STAMP)))) {
            return 2;
        }
        return stockSurfaceType;
    }

    /**
     * Hooked at {@code PlayerView.setPlayer(Player)} return.
     *
     * <p>Locket's React Native video review wrapper mounts with {@code alpha = 0f} — which stock
     * {@code SurfaceView} ignores because its hardware layer composites outside the window tree,
     * whereas an in-window {@code TextureView} obeys parent alpha and becomes completely invisible
     * (leaving the frozen camera {@code PreviewView} visible underneath). When {@code TextureView}
     * mode is active and a non-null {@code ExoPlayer} is attached, this ensures the sole-child
     * React Native wrapper around {@code ReactExoplayerView} is promoted to {@code alpha = 1f}
     * once the video surface is live, without touching {@code PreviewView} visibility.
     */
    public static void onPlayerViewSetPlayer(android.view.View playerView, Object player) {
        if (playerView == null || player == null) {
            return;
        }
        if (resolvePlayerSurfaceType(1) != 2) {
            return;
        }
        final android.view.TextureView tv = findFirstTextureView(playerView);
        if (tv == null) {
            return;
        }
        final Runnable reveal = () -> revealTextureVideoWrapperIfHidden(playerView, tv);
        playerView.post(reveal);
        playerView.postDelayed(reveal, 180L);
        playerView.postDelayed(reveal, 500L);
        playerView.postDelayed(reveal, 1100L);
    }

    private static void revealTextureVideoWrapperIfHidden(
            android.view.View playerView,
            android.view.TextureView tv
    ) {
        try {
            if (!playerView.isAttachedToWindow()
                    || playerView.getVisibility() != android.view.View.VISIBLE
                    || !tv.isAvailable()) {
                return;
            }
            // Hierarchy: PlayerView (d0) -> ExoPlayerView k (d1) -> ReactExoplayerView O (d2) -> RN wrapper (d3).
            android.view.ViewParent p1 = playerView.getParent();
            android.view.ViewParent p2 = (p1 != null) ? p1.getParent() : null;
            android.view.ViewParent p3 = (p2 != null) ? p2.getParent() : null;
            if (!(p2 instanceof android.view.View) || !(p3 instanceof android.view.ViewGroup)) {
                return;
            }
            android.view.View reactVideo = (android.view.View) p2;
            android.view.ViewGroup wrapper = (android.view.ViewGroup) p3;
            if (wrapper.getVisibility() == android.view.View.VISIBLE
                    && wrapper.getChildCount() == 1
                    && wrapper.getChildAt(0) == reactVideo
                    && wrapper.getAlpha() < 0.05f) {
                wrapper.setAlpha(1.0f);
                wrapper.invalidate();
                if (LocketPatchesLogger.isDetailed()) {
                    LocketPatchesLogger.debug("Video", "Promoted hidden TextureView video wrapper alpha 0.0 -> 1.0");
                }
            }
        } catch (Throwable ignored) {
            // Never disrupt video playback on unexpected OEM ViewGroup layouts.
        }
    }

    private static android.view.TextureView findFirstTextureView(android.view.View v) {
        if (v instanceof android.view.TextureView) {
            return (android.view.TextureView) v;
        }
        if (v instanceof android.view.ViewGroup) {
            android.view.ViewGroup vg = (android.view.ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                android.view.TextureView found = findFirstTextureView(vg.getChildAt(i));
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    /**
     * Hooked right before Media3 {@code Presentation.createForWidthAndHeight(w, h, layout)} in
     * {@code VideoTransformer.cropVideo}. Switches layout from {@code 1}
     * ({@code LAYOUT_SCALE_TO_FIT_WITH_CROP}) to {@code 0} ({@code LAYOUT_SCALE_TO_FIT}) when
     * No-Crop Video Fit is enabled.
     */
    public static int resolveVideoLayout(int stockLayout) {
        if (LocketPatchesSettings.isApplied(LocketPatchFeature.VIDEO_FILTERS_AND_STAMP)
                && LocketPatchesSettings.isActive(LocketPatchFeature.VIDEO_FILTERS_AND_STAMP)
                && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.VIDEO_NO_CROP_FIT)) {
            LocketPatchesLogger.info("Video", "Applied No-Crop video layout (LAYOUT_SCALE_TO_FIT)");
            return 0;
        }
        return stockLayout;
    }

    /** Registers a Stage-1 InputSwitcher {@code DefaultShaderProgram} instance (before OverlayShaderProgram). */
    public static void registerStageOneShaderProgram(Object shaderProgram) {
        if (shaderProgram != null) {
            STAGE_ONE_SHADERS.put(shaderProgram, Boolean.TRUE);
        }
    }

    static boolean isStageOneShaderProgram(Object shaderProgram) {
        return shaderProgram != null && Boolean.TRUE.equals(STAGE_ONE_SHADERS.get(shaderProgram));
    }

    /** Clears any staged GPU color matrix &amp; pitch state immediately (called on Export Complete/Error / Pause / Reset). */
    public static void clearVideoRgbMatrix() {
        activeVideoRgbMatrix = null;
        activeVideoRgbMatrixUntilMs = 0L;
        loggedActiveVideoRgbApply = false;
        activePreserveAudioPitch = false;
    }

    /**
     * Hooked right before {@code GlProgram.setFloatsUniform("uRgbMatrix", float[16])} inside Media3's
     * {@code DefaultShaderProgram}. Applies the active GPU film filter 4x4 RGBA color matrix ONCE
     * exclusively on Stage-1 {@code InputSwitcher} shaders (BEFORE {@code OverlayShaderProgram} so
     * the Retro Date Stamp is never tinted/desaturated) and multiplies {@code override * stockMatrix}
     * to preserve Media3's color-space conversion matrix.
     */
    public static float[] resolveVideoRgbMatrix(Object shaderProgram, float[] stockMatrix) {
        if (!isStageOneShaderProgram(shaderProgram)) {
            return stockMatrix;
        }
        return resolveVideoRgbMatrix(stockMatrix);
    }

    /** Multiplies the active 4x4 GPU color filter matrix onto {@code stockMatrix} when active. */
    public static float[] resolveVideoRgbMatrix(float[] stockMatrix) {
        if (LocketPatchesSettings.isPaused()) {
            return stockMatrix;
        }
        boolean videoFilterReady = LocketPatchesSettings.isApplied(LocketPatchFeature.VIDEO_FILTERS_AND_STAMP)
                && LocketPatchesSettings.isActive(LocketPatchFeature.VIDEO_FILTERS_AND_STAMP);
        boolean toneReady = LocketColorToneEngine.isFeatureActive();
        if (!videoFilterReady && !toneReady) {
            return stockMatrix;
        }
        float[] override = activeVideoRgbMatrix;
        if (override == null || override.length != 16) {
            return stockMatrix;
        }
        long now = safeUptimeMillis();
        if (now > activeVideoRgbMatrixUntilMs) {
            activeVideoRgbMatrix = null;
            return stockMatrix;
        }
        if (!loggedActiveVideoRgbApply) {
            loggedActiveVideoRgbApply = true;
            if (LocketPatchesLogger.isDetailed()) {
                LocketPatchesLogger.debug("Video", "Applied Stage-1 GPU uRgbMatrix on GlThread: diag=("
                        + override[0] + "," + override[5] + "," + override[10]
                        + ") off=(" + override[12] + "," + override[13] + "," + override[14] + ")");
            }
        }
        if (stockMatrix == null || stockMatrix.length != 16) {
            return override;
        }
        return multiplyGlMat4(override, stockMatrix);
    }

    /** Column-major OpenGL 4x4 matrix product {@code C = A * B} ({@code (A * B) * v = A * (B * v)}). */
    static float[] multiplyGlMat4(float[] a, float[] b) {
        float[] out = new float[16];
        for (int col = 0; col < 4; col++) {
            int colOff = col * 4;
            float b0 = b[colOff];
            float b1 = b[colOff + 1];
            float b2 = b[colOff + 2];
            float b3 = b[colOff + 3];
            for (int row = 0; row < 4; row++) {
                out[colOff + row] = a[row] * b0
                        + a[4 + row] * b1
                        + a[8 + row] * b2
                        + a[12 + row] * b3;
            }
        }
        return out;
    }

    /**
     * Hooked right before {@code new Effects(audioProcessors, videoEffects)} inside
     * {@code VideoTransformer.cropVideo}. Appends a GPU {@code OverlayEffect(BitmapOverlay)}
     * rendering the user's Retro Film Date Stamp onto video frames when active.
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static List enhanceVideoEffects(List stockVideoEffects) {
        if (stockVideoEffects == null) {
            return null;
        }
        boolean featureOn = LocketPatchesSettings.isApplied(LocketPatchFeature.VIDEO_FILTERS_AND_STAMP)
                && LocketPatchesSettings.isActive(LocketPatchFeature.VIDEO_FILTERS_AND_STAMP);
        if (!featureOn) {
            return stockVideoEffects;
        }
        boolean wantStamp = LocketPatchesSettings.getOptionBoolean(LocketPatchOption.VIDEO_DATE_STAMP_SYNC)
                && LocketPatchesSettings.isApplied(LocketPatchFeature.RETRO_DATE_STAMP)
                && LocketPatchesSettings.isActive(LocketPatchFeature.RETRO_DATE_STAMP);
        if (!wantStamp) {
            return stockVideoEffects;
        }
        String overlayClsName = media3OverlayEffectClassName;
        String bmpOverlayClsName = media3BitmapOverlayClassName;
        String factoryMethod = media3BitmapOverlayFactoryName;
        if (overlayClsName == null || bmpOverlayClsName == null || factoryMethod == null) {
            return stockVideoEffects;
        }
        int[] dims = PENDING_TARGET_DIMS.get();
        int targetW = (dims != null && dims.length >= 2 && dims[0] > 0) ? dims[0] : 1080;
        int targetH = (dims != null && dims.length >= 2 && dims[1] > 0) ? dims[1] : 1080;
        Bitmap stampBmp = null;
        try {
            // Resolve Media3 reflection handles BEFORE allocating the 4.5 MB ARGB stamp bitmap.
            ClassLoader cl = stockVideoEffects.isEmpty()
                    ? LocketVideoHelper.class.getClassLoader()
                    : stockVideoEffects.get(0).getClass().getClassLoader();
            Class<?> bmpOverlayCls = AuroraReflectCache.findClass(cl, bmpOverlayClsName);
            Method createStatic = bmpOverlayCls != null
                    ? AuroraReflectCache.findPublicMethod(bmpOverlayCls, factoryMethod, Bitmap.class)
                    : null;
            Class<?> overlayEffectCls = AuroraReflectCache.findClass(cl, overlayClsName);
            Constructor<?> ctor = overlayEffectCls != null
                    ? AuroraReflectCache.findConstructor(overlayEffectCls, List.class)
                    : null;
            if (createStatic == null || ctor == null) {
                return stockVideoEffects;
            }

            stampBmp = Bitmap.createBitmap(targetW, targetH, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(stampBmp);
            String stampStyle = LocketPatchesSettings.getOptionString(LocketPatchOption.DATE_STAMP_STYLE);
            String stampPos = LocketPatchesSettings.getOptionString(LocketPatchOption.DATE_STAMP_POSITION);
            String stampColor = LocketPatchesSettings.getOptionString(LocketPatchOption.DATE_STAMP_COLOR);
            LocketPhotoProcessor.drawRetroDateStamp(
                    canvas, targetW, targetH, stampStyle, stampPos, stampColor, System.currentTimeMillis()
            );

            Object bitmapOverlay = createStatic.invoke(null, stampBmp);
            Object overlayEffect = ctor.newInstance(Collections.singletonList(bitmapOverlay));

            List enhanced = new ArrayList(stockVideoEffects);
            enhanced.add(overlayEffect);
            LocketPatchesLogger.info("Video", "Attached GPU Retro Date Stamp OverlayEffect (" + targetW + "x" + targetH + ")");
            return enhanced;
        } catch (Throwable t) {
            if (stampBmp != null && !stampBmp.isRecycled()) {
                stampBmp.recycle();
            }
            LocketPatchesLogger.warn("Video", "Video date-stamp overlay skipped: " + t.getMessage());
            return stockVideoEffects;
        }
    }

    private static void stageActiveVideoRgbMatrixIfEnabled(boolean isCameraVideo) {
        boolean videoFilterOn = LocketPatchesSettings.isApplied(LocketPatchFeature.VIDEO_FILTERS_AND_STAMP)
                && LocketPatchesSettings.isActive(LocketPatchFeature.VIDEO_FILTERS_AND_STAMP)
                && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.VIDEO_FILTER_SYNC);
        boolean toneOn = LocketColorToneEngine.hasNonNeutralTone()
                || LocketColorToneEngine.shouldPreviewLutOnViewfinder();
        if (!videoFilterOn && !toneOn) {
            activeVideoRgbMatrix = null;
            activeVideoRgbMatrixUntilMs = 0L;
            return;
        }
        String preset = videoFilterOn ? LocketPhotoProcessor.getActiveFilterPreset(isCameraVideo) : "none";
        float[] cm = videoFilterOn ? LocketPhotoProcessor.getFilterColorMatrix(preset) : null;
        float[] blended = null;
        int intensity = 100;
        if (cm != null) {
            intensity = LocketPatchesSettings.getOptionInt(LocketPatchOption.CAMERA_FILTER_INTENSITY_PCT);
            blended = LocketPhotoProcessor.blendColorMatrix(cm, intensity);
        }
        float[] composed = LocketColorToneEngine.composePreviewOrExportMatrix(blended, true);
        if (composed == null) {
            activeVideoRgbMatrix = null;
            activeVideoRgbMatrixUntilMs = 0L;
            return;
        }
        activeVideoRgbMatrix = LocketPhotoProcessor.toOpenGlRgbMatrix4x4(composed);
        activeVideoRgbMatrixUntilMs = safeUptimeMillis() + VIDEO_EFFECT_SESSION_TTL_MS;
        loggedActiveVideoRgbApply = false;
        LocketPatchesLogger.info("Video", "Staged Stage-1 GPU uRgbMatrix video filter: " + preset + "@" + intensity
                + "% tone=" + toneOn + " (cam=" + isCameraVideo + ")");
    }

    private static long safeUptimeMillis() {
        try {
            return SystemClock.uptimeMillis();
        } catch (Throwable ignored) {
            return System.currentTimeMillis();
        }
    }

    /**
     * Inspects the source video, performs a lossless stream-copy passthrough when eligible and
     * enabled, or stages an adaptive target bitrate for the upcoming Media3 {@code Transformer}
     * build on the current thread.
     *
     * @return {@code true} if the video was copied and {@code promise} was already resolved (caller
     *         must return early); {@code false} to proceed with stock Media3 transcoding.
     */
    public static boolean tryPassthroughOrPrepareTranscode(
            String uriString,
            File outputFile,
            int targetW,
            int targetH,
            Object promise
    ) {
        clearTargetVideoBitrate();
        PENDING_VIDEO_TRANSCODE_ACTIVE.set(Boolean.TRUE);
        PENDING_TARGET_DIMS.set(new int[]{targetW, targetH});
        boolean isCameraVideo = isCameraCaptureVideoUri(uriString);
        stageActiveVideoRgbMatrixIfEnabled(isCameraVideo);
        activePreserveAudioPitch = Math.abs(getActiveVideoSpeedMultiplier() - 1.0f) >= 0.01f;

        boolean adaptiveActive = LocketPatchesSettings.isApplied(LocketPatchFeature.HIGH_QUALITY_MEDIA)
                && LocketPatchesSettings.isActive(LocketPatchFeature.HIGH_QUALITY_MEDIA);
        int customKbpsInitial = adaptiveActive
                ? LocketPatchesSettings.getOptionInt(LocketPatchOption.HQ_VIDEO_BITRATE_KBPS)
                : 0;
        boolean hasCustomBitrate = resolveCustomBitrateBps(customKbpsInitial) > 0;
        boolean nonLayoutEffectsActive = hasActiveVideoEffects(isCameraVideo, false);
        boolean passthroughActive = !nonLayoutEffectsActive
                && !hasCustomBitrate
                && LocketPatchesSettings.isApplied(LocketPatchFeature.VIDEO_PASSTHROUGH)
                && LocketPatchesSettings.isActive(LocketPatchFeature.VIDEO_PASSTHROUGH);
        if (!passthroughActive && !adaptiveActive) {
            return false;
        }

        File sourceFile = resolveReadableLocalFile(uriString);
        android.content.Context appCtx = LocketPatchesSettings.getAppContext();
        Uri contentUri = (sourceFile == null && uriString != null && uriString.trim().startsWith("content://"))
                ? Uri.parse(uriString.trim())
                : null;
        if (sourceFile == null && (contentUri == null || appCtx == null)) {
            stageCustomBitrateOnlyIfSet(adaptiveActive);
            return false;
        }

        long sourceBytes = sourceFile != null ? sourceFile.length() : queryContentUriBytes(appCtx, contentUri);
        int displayedW = 0;
        int displayedH = 0;
        long durationMs = 0L;
        String sourceVideoMime = null;

        MediaMetadataRetriever retriever = null;
        try {
            retriever = new MediaMetadataRetriever();
            if (sourceFile != null) {
                retriever.setDataSource(sourceFile.getAbsolutePath());
            } else {
                retriever.setDataSource(appCtx, contentUri);
            }
            int rawW = parseIntSafe(retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH));
            int rawH = parseIntSafe(retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT));
            int rotation = parseIntSafe(retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION));
            durationMs = parseLongSafe(retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION));
            if (rotation == 90 || rotation == 270) {
                displayedW = rawH;
                displayedH = rawW;
            } else {
                displayedW = rawW;
                displayedH = rawH;
            }
            if (LocketPatchesLogger.isDetailed()) {
                String label = sourceFile != null ? sourceFile.getName() : String.valueOf(contentUri);
                LocketPatchesLogger.debug("Video", "Probed " + label
                        + ": raw=" + rawW + "x" + rawH + " rot=" + rotation
                        + " displayed=" + displayedW + "x" + displayedH
                        + " target=" + targetW + "x" + targetH
                        + " duration=" + durationMs + "ms size=" + (sourceBytes / 1024L) + "KB"
                        + " passthrough=" + passthroughActive + " adaptive=" + adaptiveActive);
            }
        } catch (RuntimeException ex) {
            String label = sourceFile != null ? sourceFile.getName() : String.valueOf(contentUri);
            LocketPatchesLogger.warn("Video", "Metadata probe failed for " + label + ": " + ex.getMessage());
            stageCustomBitrateOnlyIfSet(adaptiveActive);
            return false;
        } finally {
            releaseQuietly(retriever);
        }

        if (passthroughActive && sourceFile != null) {
            sourceVideoMime = readVideoMimeType(sourceFile);
            if (!isSafePassthroughVideoMime(sourceVideoMime)) {
                passthroughActive = false;
                if (LocketPatchesLogger.isDetailed()) {
                    LocketPatchesLogger.debug("Video", "Skipped lossless passthrough (unsupported or unknown source codec: "
                            + String.valueOf(sourceVideoMime) + "); using Media3");
                }
            }
        }

        boolean noCropNeedsTranscode = LocketPatchesSettings.isApplied(LocketPatchFeature.VIDEO_FILTERS_AND_STAMP)
                && LocketPatchesSettings.isActive(LocketPatchFeature.VIDEO_FILTERS_AND_STAMP)
                && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.VIDEO_NO_CROP_FIT)
                && displayedW > 0 && displayedH > 0 && displayedW != displayedH;
        if (noCropNeedsTranscode) {
            passthroughActive = false;
        }

        if (sourceFile != null
                && passthroughActive
                && outputFile != null
                && promise != null
                && targetW > 0
                && targetH > 0
                && displayedW == targetW
                && displayedH == targetH
                && sourceBytes > 0L
                && sourceBytes <= PASSTHROUGH_MAX_BYTES) {
            try {
                streamCopy(sourceFile, outputFile);
                if (resolveReactPromise(promise, outputFile.getPath(), Math.max(0L, durationMs))) {
                    LocketPatchesLogger.info("Video", "Lossless passthrough " + displayedW + "x" + displayedH
                            + " (" + (sourceBytes / 1024L) + " KB, " + durationMs + " ms)");
                    clearTargetVideoBitrate();
                    clearVideoRgbMatrix();
                    return true;
                }
                deleteQuietly(outputFile);
            } catch (Throwable ex) {
                deleteQuietly(outputFile);
                LocketPatchesLogger.warn("Video", "Passthrough failed, falling back to Media3: " + ex.getMessage());
            }
        } else if (passthroughActive && LocketPatchesLogger.isDetailed()) {
            String reason;
            if (displayedW != targetW || displayedH != targetH) {
                reason = "dimension mismatch (" + displayedW + "x" + displayedH + " != " + targetW + "x" + targetH + ")";
            } else if (sourceBytes > PASSTHROUGH_MAX_BYTES) {
                reason = "file exceeds 5.8 MB ceiling (" + (sourceBytes / 1024L) + " KB)";
            } else {
                reason = "missing output/promise or invalid bounds";
            }
            LocketPatchesLogger.debug("Video", "Skipped lossless passthrough (" + reason + "); using Media3");
        }

        float activeSpeed = getActiveVideoSpeedMultiplier();
        long outputDurationMs = durationMs > 0L
                ? Math.max(1L, Math.round(durationMs / (double) activeSpeed))
                : 0L;
        int customKbps = adaptiveActive
                ? LocketPatchesSettings.getOptionInt(LocketPatchOption.HQ_VIDEO_BITRATE_KBPS)
                : 0;
        int customBps = resolveCustomBitrateBps(customKbps);
        if (customBps > 0) {
            PENDING_BITRATE_BPS.set(customBps);
            LocketPatchesLogger.info("Video", "Staged user custom bitrate " + (customBps / 1000) + " kbps for "
                    + outputDurationMs + " ms output clip (" + (sourceBytes / 1024L) + " KB source, speed=" + activeSpeed + "x)");
        } else if (adaptiveActive && (outputDurationMs > SHORT_CLIP_MAX_MS || sourceBytes > PASSTHROUGH_MAX_BYTES)) {
            long effectiveDurationMs = outputDurationMs > 0L ? outputDurationMs : 30_000L;
            int targetBps = computeAudioAwareBitrateBps(effectiveDurationMs, 128_000);
            PENDING_BITRATE_BPS.set(targetBps);
            LocketPatchesLogger.info("Video", "Staged audio-aware adaptive bitrate " + (targetBps / 1000) + " kbps for "
                    + effectiveDurationMs + " ms output clip (" + (sourceBytes / 1024L) + " KB source, speed=" + activeSpeed + "x)");
        } else {
            PENDING_BITRATE_BPS.remove();
        }
        return false;
    }

    /**
     * Adaptive bitrate calculator for Locket Native 2.4.1+ Media3 long-video transcoding.
     * Reads the ACTUAL recorded clip duration from {@code inputFile} via {@link MediaMetadataRetriever}
     * (falling back to {@code fallbackDurationMs}) so short &lt;= 10s clips stay at crisp 4 Mbps while
     * 15s–60s clips scale cleanly to stay under Firebase Storage's hard 6 MiB server rule (~5.2 MiB budget).
     */
    public static int resolveNativeLongVideoBitrate(File inputFile, long fallbackDurationMs) {
        long actualMs = readActualFileDurationMs(inputFile);
        long effectiveMs = (actualMs > 0L) ? actualMs : fallbackDurationMs;
        return resolveNativeLongVideoBitrate(effectiveMs);
    }

    private static long readActualFileDurationMs(File inputFile) {
        if (inputFile == null || !inputFile.isFile() || !inputFile.canRead()) {
            return 0L;
        }
        MediaMetadataRetriever mmr = null;
        try {
            mmr = new MediaMetadataRetriever();
            mmr.setDataSource(inputFile.getAbsolutePath());
            String dur = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);
            if (dur != null && !dur.isEmpty()) {
                return Long.parseLong(dur.trim());
            }
        } catch (Throwable ignored) {
        } finally {
            if (mmr != null) {
                try {
                    mmr.release();
                } catch (Throwable ignored) {
                }
            }
        }
        return 0L;
    }

    public static int resolveNativeLongVideoBitrate(long durationMs) {
        int customKbps = LocketPatchesSettings.getOptionInt(LocketPatchOption.HQ_VIDEO_BITRATE_KBPS);
        int customBps = resolveCustomBitrateBps(customKbps);
        if (customBps > 0) {
            return customBps;
        }
        if (durationMs <= 10_000L) {
            if (LocketWave14ApexEngine.isThermalVideoThrottleActive(LocketPatchesSettings.getAppContext())) {
                int coolBps = LocketWave14ApexEngine.computeGalleryCompressionBitrateBps(durationMs, true);
                LocketPatchesLogger.info("Video", "Wave14 Thermal Shield throttled short clip to " + (coolBps / 1000) + " kbps");
                return coolBps;
            }
            LocketPatchesLogger.info("Video", "Native 2.4.1 crisp bitrate=4000 kbps for " + durationMs + " ms clip");
            return 4_000_000;
        }
        boolean thermalThrottled = LocketWave14ApexEngine.isThermalVideoThrottleActive(LocketPatchesSettings.getAppContext());
        if (thermalThrottled || LocketWave14ApexEngine.isWave14FeatureActive(LocketPatchFeature.GALLERY_VIDEO_COMPRESSOR)) {
            int w14Bps = LocketWave14ApexEngine.computeGalleryCompressionBitrateBps(durationMs, thermalThrottled);
            LocketPatchesLogger.info("Video", "Wave14 adaptive bitrate=" + (w14Bps / 1000)
                    + " kbps (thermal=" + thermalThrottled + ", dur=" + durationMs + " ms)");
            return w14Bps;
        }
        double sec = durationMs / 1000.0d;
        // 5.2 MiB total budget = ~43,200,000 bits minus 96 kbps AAC audio & container overhead.
        long targetVideoBps = Math.round((43_200_000.0d / sec) - 96_000.0d);
        int clamped = (int) Math.max(480_000L, Math.min(4_000_000L, targetVideoBps));
        LocketPatchesLogger.info("Video", "Native 2.4.1 adaptive bitrate=" + (clamped / 1000)
                + " kbps for " + durationMs + " ms clip (<=5.2 MiB server budget)");
        return clamped;
    }

    private static void stageCustomBitrateOnlyIfSet(boolean adaptiveActive) {
        if (!adaptiveActive) {
            return;
        }
        int customKbps = LocketPatchesSettings.getOptionInt(LocketPatchOption.HQ_VIDEO_BITRATE_KBPS);
        int customBps = resolveCustomBitrateBps(customKbps);
        if (customBps > 0) {
            PENDING_BITRATE_BPS.set(customBps);
            LocketPatchesLogger.info("Video", "Staged custom bitrate " + (customBps / 1000) + " kbps (URI fallback)");
        }
    }

    private static long queryContentUriBytes(android.content.Context ctx, Uri uri) {
        if (ctx == null || uri == null) {
            return 0L;
        }
        try (android.content.res.AssetFileDescriptor afd = ctx.getContentResolver().openAssetFileDescriptor(uri, "r")) {
            if (afd != null && afd.getLength() > 0L) {
                return afd.getLength();
            }
        } catch (Throwable ignored) {
        }
        return 0L;
    }

    private static String readVideoMimeType(File sourceFile) {
        if (sourceFile == null || !sourceFile.isFile() || !sourceFile.canRead()) {
            return null;
        }
        MediaExtractor extractor = null;
        try {
            extractor = new MediaExtractor();
            extractor.setDataSource(sourceFile.getAbsolutePath());
            for (int index = 0; index < extractor.getTrackCount(); index++) {
                MediaFormat format = extractor.getTrackFormat(index);
                String mime = format.getString(MediaFormat.KEY_MIME);
                if (mime != null && mime.regionMatches(true, 0, "video/", 0, 6)) {
                    return mime.trim();
                }
            }
        } catch (IOException | RuntimeException ignored) {
            return null;
        } finally {
            if (extractor != null) {
                try {
                    extractor.release();
                } catch (RuntimeException ignored) {
                    // Preserve the Media3 transcode path when OEM extractor cleanup fails.
                }
            }
        }
        return null;
    }

    static boolean isSafePassthroughVideoMime(String mime) {
        return mime != null && "video/avc".equalsIgnoreCase(mime.trim());
    }

    static void forceH264OutputMimeType(Object transformerBuilder) {
        if (transformerBuilder == null) {
            return;
        }
        try {
            Method setVideoMimeType = findVideoMimeTypeSetter(transformerBuilder.getClass());
            setVideoMimeType.invoke(transformerBuilder, "video/avc");
        } catch (ReflectiveOperationException | RuntimeException ex) {
            LocketPatchesLogger.error("Video", "Could not set Media3 upload video MIME type to AVC", ex);
            throw new IllegalStateException("Could not configure AVC output for Locket video upload", ex);
        }
    }

    private static Method findVideoMimeTypeSetter(Class<?> builderClass) throws NoSuchMethodException {
        try {
            return builderClass.getMethod("setVideoMimeType", String.class);
        } catch (NoSuchMethodException ignored) {
            Method resolved = null;
            for (Method candidate : builderClass.getMethods()) {
                if (candidate.isBridge() || candidate.isSynthetic()
                        || candidate.getParameterCount() != 1
                        || candidate.getParameterTypes()[0] != String.class
                        || candidate.getReturnType() != builderClass) {
                    continue;
                }
                if (resolved != null) {
                    throw new NoSuchMethodException("Multiple R8-obfuscated video MIME setters on " + builderClass.getName());
                }
                resolved = candidate;
            }
            if (resolved == null) {
                throw new NoSuchMethodException("No public video MIME setter on " + builderClass.getName());
            }
            return resolved;
        }
    }

    /** Converts a live user kbps preset (`0` = Auto adaptive, `> 0` = clamped bps) into encoder bps. */
    static int resolveCustomBitrateBps(int kbps) {
        if (kbps <= 0) {
            return 0;
        }
        long rawBps = (long) kbps * 1000L;
        if (rawBps < MIN_BITRATE_BPS) {
            return (int) MIN_BITRATE_BPS;
        }
        if (rawBps > MAX_BITRATE_BPS) {
            return (int) MAX_BITRATE_BPS;
        }
        return (int) rawBps;
    }

    /**
     * Estimates an adaptive video bitrate from the reporter's observed upload sizes. AVC output below 6 MB
     * succeeded while 6.3 MB failed; this target leaves room for variable encoder and container overhead
     * without claiming a documented server quota.
     */
    static int computeAudioAwareBitrateBps(long durationMs, int audioBitrateBps) {
        long safeMs = Math.max(durationMs, 1000L);
        long safeAudio = Math.max(64_000L, Math.min(320_000L, audioBitrateBps > 0 ? audioBitrateBps : 128_000L));
        long targetBytes = 5_200_000L; // Empirical headroom below the reporter's 6 MB success boundary.
        long totalBps = (targetBytes * 8L * 1000L) / safeMs;
        long videoBps = totalBps - safeAudio - 48_000L; // Reserve for audio and MP4 mux overhead.
        if (videoBps < MIN_ADAPTIVE_VIDEO_BITRATE_BPS) {
            return (int) MIN_ADAPTIVE_VIDEO_BITRATE_BPS;
        }
        if (videoBps > MAX_BITRATE_BPS) {
            return (int) MAX_BITRATE_BPS;
        }
        return (int) videoBps;
    }

    /** Selects optimal long-edge resolution tier (`720 / 576 / 480 / 368`) for a target video bitrate. */
    static int resolveAdaptiveLongEdgePx(int targetVideoBps, int requestedLongEdge) {
        int cap = requestedLongEdge > 0 ? requestedLongEdge : 720;
        if (targetVideoBps >= 1_600_000) return Math.min(cap, 720);
        if (targetVideoBps >= 1_050_000) return Math.min(cap, 576);
        if (targetVideoBps >= 700_000) return Math.min(cap, 480);
        return Math.min(cap, 368);
    }

    /** Computes target video bitrate clamped to 500 kbps..8 Mbps for a 5.5 MB upload budget. */
    static int computeAdaptiveBitrateBps(long durationMs) {
        long safeMs = Math.max(durationMs, 1000L);
        long rawBps = (ADAPTIVE_BUDGET_BYTES * 8L * 1000L) / safeMs;
        if (rawBps < MIN_BITRATE_BPS) {
            return (int) MIN_BITRATE_BPS;
        }
        if (rawBps > MAX_BITRATE_BPS) {
            return (int) MAX_BITRATE_BPS;
        }
        return (int) rawBps;
    }

    /** Atomically consumes and clears the pending adaptive bitrate on the current thread (`0` if none). */
    public static int consumeTargetVideoBitrateBps() {
        Integer pending = PENDING_BITRATE_BPS.get();
        PENDING_BITRATE_BPS.remove();
        int bps = (pending != null && pending > 0) ? pending : 0;
        if (bps > 0 && LocketPatchesLogger.isDetailed()) {
            LocketPatchesLogger.debug("Video", "Applied staged Media3 encoder target bitrate: " + (bps / 1000) + " kbps");
        }
        return bps;
    }

    /** Clears any staged adaptive bitrate and transcode markers on exit from {@code VideoTransformer.cropVideo}. */
    public static void clearTargetVideoBitrate() {
        PENDING_BITRATE_BPS.remove();
        PENDING_TARGET_DIMS.remove();
        PENDING_VIDEO_TRANSCODE_ACTIVE.remove();
    }

    private static File resolveReadableLocalFile(String uriString) {
        if (uriString == null || uriString.length() == 0) {
            return null;
        }
        String path = uriString;
        if (uriString.startsWith("file://")) {
            try {
                Uri parsed = Uri.parse(uriString);
                path = parsed != null ? parsed.getPath() : null;
            } catch (RuntimeException ignored) {
                path = null;
            }
        } else if (uriString.contains("://")) {
            // Non-file URI (e.g. content://); let stock Media3 handle it.
            return null;
        }
        if (path == null || path.length() == 0) {
            return null;
        }
        File file = new File(path);
        return (file.isFile() && file.canRead()) ? file : null;
    }

    private static void streamCopy(File source, File dest) throws IOException {
        byte[] buffer = new byte[COPY_BUFFER_BYTES];
        try (FileInputStream in = new FileInputStream(source);
             FileOutputStream out = new FileOutputStream(dest, false)) {
            int read;
            while ((read = in.read(buffer)) != -1) {
                out.write(buffer, 0, read);
            }
            out.flush();
        }
    }

    private static boolean resolveReactPromise(Object promise, String outputPath, long durationMs)
            throws ReflectiveOperationException {
        ClassLoader loader = promise.getClass().getClassLoader();
        Method createMap = createMapMethod;
        if (createMap == null) {
            Class<?> argumentsClass = AuroraReflectCache.findClass(loader, "com.facebook.react.bridge.Arguments");
            createMap = argumentsClass != null
                    ? AuroraReflectCache.findPublicMethod(argumentsClass, "createMap")
                    : null;
            if (createMap == null) {
                return false;
            }
            createMapMethod = createMap;
        }
        Object map = createMap.invoke(null);
        if (map == null) {
            return false;
        }
        Method putString = putStringMethod;
        Method putDouble = putDoubleMethod;
        if (putString == null || putDouble == null) {
            Class<?> mapClass = AuroraReflectCache.findClass(loader, "com.facebook.react.bridge.WritableMap");
            putString = mapClass != null
                    ? AuroraReflectCache.findPublicMethod(mapClass, "putString", String.class, String.class)
                    : null;
            putDouble = mapClass != null
                    ? AuroraReflectCache.findPublicMethod(mapClass, "putDouble", String.class, double.class)
                    : null;
            if (putString == null || putDouble == null) {
                return false;
            }
            putStringMethod = putString;
            putDoubleMethod = putDouble;
        }
        putString.invoke(map, "path", outputPath);
        putDouble.invoke(map, "durationMs", (double) durationMs);

        Method resolve = resolveMethod;
        if (resolve == null) {
            Class<?> promiseClass = AuroraReflectCache.findClass(loader, "com.facebook.react.bridge.Promise");
            resolve = promiseClass != null
                    ? AuroraReflectCache.findPublicMethod(promiseClass, "resolve", Object.class)
                    : null;
            if (resolve == null) {
                return false;
            }
            resolveMethod = resolve;
        }
        resolve.invoke(promise, map);
        return true;
    }

    private static int parseIntSafe(String raw) {
        if (raw == null || raw.length() == 0) {
            return 0;
        }
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException ignored) {
            return 0;
        }
    }

    private static long parseLongSafe(String raw) {
        if (raw == null || raw.length() == 0) {
            return 0L;
        }
        try {
            return Long.parseLong(raw.trim());
        } catch (NumberFormatException ignored) {
            return 0L;
        }
    }

    private static void releaseQuietly(MediaMetadataRetriever retriever) {
        if (retriever == null) {
            return;
        }
        try {
            retriever.release();
        } catch (Throwable ignored) {
            // Best-effort cleanup on older OEM MediaMetadataRetriever implementations.
        }
    }

    private static void deleteQuietly(File file) {
        if (file == null) {
            return;
        }
        try {
            if (file.exists()) {
                //noinspection ResultOfMethodCallIgnored
                file.delete();
            }
        } catch (RuntimeException ignored) {
            // Best-effort cleanup of partial copy.
        }
    }
}
