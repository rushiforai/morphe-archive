/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosVideoPlaybackController.java
// Java / Android API 26+ / Clean-room Media3/ExoPlayer & MediaPlayer Speed, Hold-2x, Loop, Mute & Grid Autoplay Guard

package app.zaxor.extension.photos;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ActivityInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.PlaybackParams;
import android.media.audiofx.LoudnessEnhancer;
import android.os.Build;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import app.zaxor.aurora.AuroraReflectCache;

import java.lang.ref.WeakReference;
import java.util.Locale;
import java.util.WeakHashMap;

/**
 * Clean-room KazeXor video playback controller for Google Photos.
 *
 * <p>Coordinates:
 * <ul>
 *   <li><b>Disable Grid Video Autoplay:</b> Suppresses muted video preview auto-playback while
 *       {@code HomeActivity} grid is in the foreground without disrupting full-screen playback.</li>
 *   <li><b>Playback Speed ({@code 0.5x..2.0x}) &amp; Hold-to-2x:</b> Applies configured speed and
 *       temporary 2x hold boost to active Media3/ExoPlayer or Android {@link MediaPlayer} instances
 *       exclusively through {@link AuroraReflectCache} (zero raw reflection).</li>
 *   <li><b>Auto-Loop &amp; Start Videos Muted:</b> Applies repeat-one mode and initial mute state.</li>
 *   <li><b>Compact Viewer Speed/Loop Mini-Bar:</b> Optional translucent quick-cycle pill on viewer screens.</li>
 * </ul>
 */
@SuppressWarnings("unused")
public final class PhotosVideoPlaybackController {

    private static final String VIDEO_BAR_TAG = "zaxor_photos_video_ctrl_bar";
    public static final float[] SPEED_PRESETS = {0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f};

    private static volatile WeakReference<Object> activeExoPlayer = new WeakReference<>(null);
    private static volatile WeakReference<MediaPlayer> activeMediaPlayer = new WeakReference<>(null);
    private static final WeakHashMap<Activity, Integer> OWNED_ORIENTATION_ORIG = new WeakHashMap<>();
    private static volatile String resolvedPlaybackParamsClass = "";
    private static volatile String resolvedSetParamsMethod = "";
    private static volatile String resolvedSetRepeatMethod = "";
    private static volatile String resolvedSetVolumeMethod = "";
    private static volatile String resolvedSetPlayWhenReadyMethod = "setPlayWhenReady";
    private static volatile boolean holdBoostActive;
    private static volatile float preHoldSpeed = 1.0f;
    private static volatile boolean mutedThisSession;
    private static volatile boolean videoActivelyPlaying;
    private static final android.os.Handler UI_HANDLER = new android.os.Handler(android.os.Looper.getMainLooper());
    private static final long SEEK_HIDE_DEBOUNCE_MS = 2800L;
    private static final Runnable PENDING_HIDE_MINI_BAR = () -> {
        videoActivelyPlaying = false;
        postSyncTopViewerMiniBar(false);
    };
    private static final Object AUDIO_FX_LOCK = new Object();
    private static volatile LoudnessEnhancer activeLoudnessEnhancer;
    private static volatile int activeLoudnessSessionId;
    private static volatile BroadcastReceiver becomingNoisyReceiver;
    private static volatile WeakReference<Context> becomingNoisyCtx = new WeakReference<>(null);

    private PhotosVideoPlaybackController() {
    }

    /** Called once from patch-time metadata registration when Media3/ExoPlayer symbols are discovered. */
    public static void configureExoBridge(String paramsClass, String setParams, String setRepeat, String setVolume) {
        configureExoBridge(paramsClass, setParams, setRepeat, setVolume, "setPlayWhenReady");
    }

    public static void configureExoBridge(
            String paramsClass,
            String setParams,
            String setRepeat,
            String setVolume,
            String setPlayWhenReady
    ) {
        if (paramsClass != null) resolvedPlaybackParamsClass = paramsClass;
        if (setParams != null) resolvedSetParamsMethod = setParams;
        if (setRepeat != null) resolvedSetRepeatMethod = setRepeat;
        if (setVolume != null) resolvedSetVolumeMethod = setVolume;
        if (setPlayWhenReady != null && !setPlayWhenReady.isEmpty()) {
            resolvedSetPlayWhenReadyMethod = setPlayWhenReady;
        }
    }

    public static String getResolvedSetPlayWhenReadyMethod() {
        return resolvedSetPlayWhenReadyMethod;
    }

    public static boolean hasActivePlayer() {
        return activeExoPlayer.get() != null || activeMediaPlayer.get() != null;
    }

    /** True only when a non-grid video is actively playing in the viewer (prevents showing controls on static images, #202). */
    public static boolean isVideoActiveInViewer() {
        return videoActivelyPlaying && hasActivePlayer();
    }

    private static void postSyncTopViewerMiniBar(final boolean isViewer) {
        try {
            final Activity top = PhotosRuntime.getTopActivity();
            if (top == null || top.isFinishing() || top.isDestroyed() || top instanceof PhotosSettingsActivity) {
                return;
            }
            UI_HANDLER.post(() -> syncViewerMiniBar(top, isViewer));
        } catch (Throwable ignored) {
        }
    }

    /**
     * Entry hook for Media3/ExoPlayer {@code setPlayWhenReady(Z)V}.
     * Returns the effective {@code playWhenReady} boolean (coercing {@code true -> false} when
     * grid video autoplay is disabled and {@code HomeActivity} is in the foreground).
     */
    public static boolean onExoSetPlayWhenReady(Object player, boolean playWhenReady) {
        if (player == null) return playWhenReady;
        boolean inGrid = PhotosRuntime.isHomeGridForeground();
        if (playWhenReady && inGrid && PhotosSettings.isFeatureActive(PhotosPatchFeature.DISABLE_GRID_VIDEO_AUTOPLAY)) {
            PhotosHooks.recordHit("grid_video_autoplay_blocked");
            return false;
        }
        if (!inGrid) {
            Object prev = activeExoPlayer.get();
            if (prev != player) {
                activeExoPlayer = new WeakReference<>(player);
                mutedThisSession = false;
            }
            if (playWhenReady) {
                UI_HANDLER.removeCallbacks(PENDING_HIDE_MINI_BAR);
                videoActivelyPlaying = true;
                if (PhotosSettings.isFeatureActive(PhotosPatchFeature.VIDEO_PLAYBACK_CONTROLS)) {
                    applyConfiguredPolicyToExo(player);
                    applyLoudnessToExo(player);
                    applyAutoLandscapeIfEnabled();
                    // Re-apply configured speed after 250ms & 750ms in case Google Photos' native seek/ready controller resets speed (#202)
                    final float wantedSpeed = resolveEffectiveSpeed();
                    if (Math.abs(wantedSpeed - 1.0f) > 0.01f) {
                        final WeakReference<Object> playerRef = new WeakReference<>(player);
                        Runnable reapply = () -> {
                            Object p = playerRef.get();
                            if (p != null && videoActivelyPlaying && PhotosSettings.isFeatureActive(PhotosPatchFeature.VIDEO_PLAYBACK_CONTROLS)) {
                                applySpeedToExo(p, resolveEffectiveSpeed());
                            }
                        };
                        UI_HANDLER.postDelayed(reapply, 250L);
                        UI_HANDLER.postDelayed(reapply, 750L);
                    }
                }
                postSyncTopViewerMiniBar(true);
            } else {
                // Debounce hiding on playWhenReady=false so tapping/scrubbing the timeline does not hide the mini-bar (#202)
                UI_HANDLER.removeCallbacks(PENDING_HIDE_MINI_BAR);
                UI_HANDLER.postDelayed(PENDING_HIDE_MINI_BAR, SEEK_HIDE_DEBOUNCE_MS);
            }
        }
        return playWhenReady;
    }

    /**
     * Static call-site redirect for {@link MediaPlayer#start()} (universal Android SDK fallback).
     */
    public static void onMediaPlayerStart(MediaPlayer mp) {
        if (mp == null) return;
        boolean inGrid = PhotosRuntime.isHomeGridForeground();
        if (inGrid && PhotosSettings.isFeatureActive(PhotosPatchFeature.DISABLE_GRID_VIDEO_AUTOPLAY)) {
            PhotosHooks.recordHit("grid_video_autoplay_blocked");
            return;
        }
        if (!inGrid) {
            MediaPlayer prev = activeMediaPlayer.get();
            if (prev != mp) {
                activeMediaPlayer = new WeakReference<>(mp);
                mutedThisSession = false;
            }
            UI_HANDLER.removeCallbacks(PENDING_HIDE_MINI_BAR);
            videoActivelyPlaying = true;
            if (PhotosSettings.isFeatureActive(PhotosPatchFeature.VIDEO_PLAYBACK_CONTROLS)) {
                applyConfiguredPolicyToMediaPlayer(mp);
                try {
                    applyLoudnessToSession(mp.getAudioSessionId());
                } catch (Throwable ignored) {}
                applyAutoLandscapeIfEnabled();
            }
            postSyncTopViewerMiniBar(true);
        }
        mp.start();
    }

    /**
     * Evaluates whether a configured video speed should be applied (used by unit tests & UI).
     */
    public static float resolveEffectiveSpeed() {
        if (holdBoostActive) return 2.0f;
        if (!PhotosSettings.isFeatureActive(PhotosPatchFeature.VIDEO_PLAYBACK_CONTROLS)) {
            return 1.0f;
        }
        return clampSpeed(PhotosSettings.getVideoSpeedX100() / 100f);
    }

    public static float clampSpeed(float raw) {
        if (Float.isNaN(raw) || Float.isInfinite(raw)) return 1.0f;
        return Math.max(0.5f, Math.min(2.0f, raw));
    }

    public static boolean beginTemporaryHoldBoost(float boostSpeed) {
        if (!hasActivePlayer()) return false;
        preHoldSpeed = clampSpeed(PhotosSettings.getVideoSpeedX100() / 100f);
        holdBoostActive = true;
        applySpeedToActivePlayer(clampSpeed(boostSpeed));
        return true;
    }

    public static void endTemporaryHoldBoost() {
        if (!holdBoostActive) return;
        holdBoostActive = false;
        applySpeedToActivePlayer(preHoldSpeed);
    }

    public static float cycleNextSpeed() {
        float cur = PhotosSettings.getVideoSpeedX100() / 100f;
        int nextIdx = 0;
        for (int i = 0; i < SPEED_PRESETS.length; i++) {
            if (Math.abs(SPEED_PRESETS[i] - cur) < 0.05f) {
                nextIdx = (i + 1) % SPEED_PRESETS.length;
                break;
            }
        }
        float next = SPEED_PRESETS[nextIdx];
        PhotosSettings.setVideoSpeedX100(Math.round(next * 100f));
        applySpeedToActivePlayer(next);
        PhotosHooks.recordHit("video_speed_cycle");
        return next;
    }

    public static void applySpeedToActivePlayer(float speed) {
        float clean = clampSpeed(speed);
        Object exo = activeExoPlayer.get();
        if (exo != null) {
            applySpeedToExo(exo, clean);
        }
        MediaPlayer mp = activeMediaPlayer.get();
        if (mp != null) {
            applySpeedToMediaPlayer(mp, clean);
        }
    }

    private static void applyConfiguredPolicyToExo(Object player) {
        float speed = resolveEffectiveSpeed();
        if (Math.abs(speed - 1.0f) > 0.01f) {
            applySpeedToExo(player, speed);
        }
        if (PhotosSettings.isVideoLoopEnabled() && !resolvedSetRepeatMethod.isEmpty()) {
            AuroraReflectCache.invoke(player, resolvedSetRepeatMethod, new Class<?>[]{int.class}, 1);
            PhotosHooks.recordHit("video_loop_applied");
        }
        if (PhotosSettings.isVideoStartMuted() && !mutedThisSession && !resolvedSetVolumeMethod.isEmpty()) {
            AuroraReflectCache.invoke(player, resolvedSetVolumeMethod, new Class<?>[]{float.class}, 0f);
            mutedThisSession = true;
            PhotosHooks.recordHit("video_start_muted");
        }
    }

    private static void applySpeedToExo(Object player, float speed) {
        if (player == null) return;
        float clean = clampSpeed(speed);
        boolean applied = false;
        try {
            ClassLoader cl = player.getClass().getClassLoader();
            // 1. Direct Media3 Player.setPlaybackSpeed(float) (works even when PlaybackParameters is obfuscated)
            if (AuroraReflectCache.findMethod(player.getClass(), "setPlaybackSpeed", float.class) != null) {
                AuroraReflectCache.invoke(player, "setPlaybackSpeed", new Class<?>[]{float.class}, clean);
                applied = true;
            }
            // 2. Patch-discovered PlaybackParameters + setPlaybackParameters(PlaybackParameters)
            String[] paramCandidates = {
                    resolvedPlaybackParamsClass,
                    "androidx.media3.common.PlaybackParameters",
                    "com.google.android.exoplayer2.PlaybackParameters"
            };
            String[] setterCandidates = {
                    resolvedSetParamsMethod,
                    "setPlaybackParameters"
            };
            for (String pClsName : paramCandidates) {
                if (pClsName == null || pClsName.isEmpty()) continue;
                Class<?> paramsCls = AuroraReflectCache.findClass(cl, pClsName);
                if (paramsCls == null) continue;
                Object paramsObj = AuroraReflectCache.newInstance(
                        paramsCls,
                        new Class<?>[]{float.class, float.class},
                        clean,
                        1.0f
                );
                if (paramsObj == null) {
                    paramsObj = AuroraReflectCache.newInstance(
                            paramsCls,
                            new Class<?>[]{float.class},
                            clean
                    );
                }
                if (paramsObj != null) {
                    for (String setter : setterCandidates) {
                        if (setter == null || setter.isEmpty()) continue;
                        if (AuroraReflectCache.findMethod(player.getClass(), setter, paramsCls) != null) {
                            AuroraReflectCache.invoke(player, setter, new Class<?>[]{paramsCls}, paramsObj);
                            applied = true;
                            break;
                        }
                    }
                    // 3. Structural public-method fallback for R8-minified / ForwardingPlayer delegates (#202)
                    if (!applied) {
                        for (java.lang.reflect.Method m : player.getClass().getMethods()) {
                            if (m.getReturnType() == void.class
                                    && m.getParameterTypes().length == 1
                                    && m.getParameterTypes()[0] == paramsCls) {
                                AuroraReflectCache.invoke(player, m.getName(), new Class<?>[]{paramsCls}, paramsObj);
                                applied = true;
                                break;
                            }
                        }
                    }
                }
                if (applied) break;
            }
            if (applied) {
                PhotosHooks.recordHit("video_speed_applied");
            }
        } catch (Throwable ignored) {
        }
    }

    private static void applyConfiguredPolicyToMediaPlayer(MediaPlayer mp) {
        try {
            float speed = resolveEffectiveSpeed();
            if (Math.abs(speed - 1.0f) > 0.01f) {
                applySpeedToMediaPlayer(mp, speed);
            }
            if (PhotosSettings.isVideoLoopEnabled()) {
                mp.setLooping(true);
                PhotosHooks.recordHit("video_loop_applied");
            }
            if (PhotosSettings.isVideoStartMuted() && !mutedThisSession) {
                mp.setVolume(0f, 0f);
                mutedThisSession = true;
                PhotosHooks.recordHit("video_start_muted");
            }
        } catch (Throwable ignored) {
        }
    }

    private static void applySpeedToMediaPlayer(MediaPlayer mp, float speed) {
        try {
            PlaybackParams params = mp.getPlaybackParams();
            if (params == null) params = new PlaybackParams();
            params.setSpeed(clampSpeed(speed));
            mp.setPlaybackParams(params);
            PhotosHooks.recordHit("video_speed_applied");
        } catch (Throwable ignored) {
        }
    }

    /**
     * Attaches a compact, unobtrusive Video Speed &amp; Loop mini-bar inside viewer activities
     * when {@code VIDEO_PLAYBACK_CONTROLS} is enabled.
     */
    public static void syncViewerMiniBar(Activity activity, boolean isViewer) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        Window w = activity.getWindow();
        if (w == null) return;
        View decor = w.getDecorView();
        if (!(decor instanceof ViewGroup)) return;
        ViewGroup vg = (ViewGroup) decor;
        View existing = vg.findViewWithTag(VIDEO_BAR_TAG);

        if (!isViewer) {
            UI_HANDLER.removeCallbacks(PENDING_HIDE_MINI_BAR);
            videoActivelyPlaying = false;
        }
        boolean want = isViewer
                && isVideoActiveInViewer()
                && PhotosSettings.isFeatureActive(PhotosPatchFeature.VIDEO_PLAYBACK_CONTROLS);
        if (!want) {
            if (existing != null) vg.removeView(existing);
            return;
        }
        if (existing != null) return;

        DisplayMetrics dm = activity.getResources().getDisplayMetrics();
        float d = dm.density;
        LinearLayout bar = new LinearLayout(activity);
        bar.setTag(VIDEO_BAR_TAG);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(Math.round(8 * d), Math.round(4 * d), Math.round(8 * d), Math.round(4 * d));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xB80E1525);
        bg.setCornerRadius(18 * d);
        bg.setStroke(Math.max(1, Math.round(d)), 0x55FFFFFF);
        bar.setBackground(bg);
        bar.setElevation(12 * d);

        final TextView speedBtn = new TextView(activity);
        speedBtn.setText(formatSpeedLabel(PhotosSettings.getVideoSpeedX100() / 100f));
        speedBtn.setTextColor(Color.WHITE);
        speedBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        speedBtn.setTypeface(Typeface.DEFAULT_BOLD);
        speedBtn.setPadding(Math.round(8 * d), Math.round(4 * d), Math.round(8 * d), Math.round(4 * d));
        speedBtn.setOnClickListener(v -> {
            if (hasActivePlayer()) UI_HANDLER.removeCallbacks(PENDING_HIDE_MINI_BAR);
            float next = cycleNextSpeed();
            speedBtn.setText(formatSpeedLabel(next));
            Toast.makeText(activity,
                    PhotosI18n.t("Video speed: " + formatSpeedLabel(next), "Tốc độ video: " + formatSpeedLabel(next)),
                    Toast.LENGTH_SHORT).show();
        });
        bar.addView(speedBtn);

        final TextView loopBtn = new TextView(activity);
        loopBtn.setText(PhotosSettings.isVideoLoopEnabled() ? "🔁 ON" : "🔁");
        loopBtn.setTextColor(PhotosSettings.isVideoLoopEnabled() ? 0xFF60A5FA : 0xCCFFFFFF);
        loopBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        loopBtn.setTypeface(Typeface.DEFAULT_BOLD);
        loopBtn.setPadding(Math.round(8 * d), Math.round(4 * d), Math.round(6 * d), Math.round(4 * d));
        loopBtn.setOnClickListener(v -> {
            if (hasActivePlayer()) UI_HANDLER.removeCallbacks(PENDING_HIDE_MINI_BAR);
            boolean nextLoop = !PhotosSettings.isVideoLoopEnabled();
            PhotosSettings.setVideoLoopEnabled(nextLoop);
            loopBtn.setText(nextLoop ? "🔁 ON" : "🔁");
            loopBtn.setTextColor(nextLoop ? 0xFF60A5FA : 0xCCFFFFFF);
            Object exo = activeExoPlayer.get();
            if (exo != null && !resolvedSetRepeatMethod.isEmpty()) {
                AuroraReflectCache.invoke(exo, resolvedSetRepeatMethod, new Class<?>[]{int.class}, nextLoop ? 1 : 0);
            }
            MediaPlayer mp = activeMediaPlayer.get();
            if (mp != null) {
                try {
                    mp.setLooping(nextLoop);
                } catch (Throwable ignored) {
                }
            }
            Toast.makeText(activity,
                    PhotosI18n.t("Video loop: " + (nextLoop ? "ON" : "OFF"),
                            "Lặp lại video: " + (nextLoop ? "BẬT" : "TẮT")),
                    Toast.LENGTH_SHORT).show();
        });
        bar.addView(loopBtn);

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.START
        );
        lp.topMargin = Math.round(92 * d);
        lp.leftMargin = Math.round(12 * d);
        vg.addView(bar, lp);
    }

    public static String formatSpeedLabel(float speed) {
        if (Math.abs(speed - Math.round(speed)) < 0.01f) {
            return String.format(Locale.US, "%.1f×", speed);
        }
        return String.format(Locale.US, "%.2f×", speed);
    }

    public static boolean shouldForceAutoLandscape() {
        return PhotosSettings.isFeatureActive(PhotosPatchFeature.VIDEO_PLAYBACK_CONTROLS)
                && PhotosSettings.isVideoAutoLandscapeEnabled();
    }

    public static void applyAutoLandscapeIfEnabled() {
        if (!shouldForceAutoLandscape()) return;
        Activity top = PhotosRuntime.getTopActivity();
        if (top == null || top.isFinishing() || top.isDestroyed() || top instanceof PhotosSettingsActivity) return;
        top.runOnUiThread(() -> {
            if (top.isFinishing() || top.isDestroyed()) return;
            try {
                synchronized (OWNED_ORIENTATION_ORIG) {
                    if (!OWNED_ORIENTATION_ORIG.containsKey(top)) {
                        OWNED_ORIENTATION_ORIG.put(top, top.getRequestedOrientation());
                    }
                }
                if (top.getRequestedOrientation() != ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE) {
                    top.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE);
                    PhotosHooks.recordHit("video_auto_landscape_locked");
                }
            } catch (Throwable ignored) {
            }
        });
    }

    public static void restoreOrientationIfOwned(Activity activity) {
        if (activity == null) return;
        Integer orig;
        synchronized (OWNED_ORIENTATION_ORIG) {
            orig = OWNED_ORIENTATION_ORIG.remove(activity);
        }
        if (orig == null) return;
        try {
            activity.setRequestedOrientation(orig);
        } catch (Throwable ignored) {
        }
    }

    /** Clamps video loudness normalizer boost to safe [0..800] mB bounds. */
    public static int clampLoudnessMb(int mb) {
        if (mb <= 0) return 0;
        return Math.min(800, mb);
    }

    /** Cycles loudness presets cleanly: 0 -> 300 -> 600 -> 800 -> 0 mB. */
    public static int cycleNextLoudnessMb() {
        int cur = PhotosSettings.getVideoLoudnessBoostMb();
        int next = cur < 300 ? 300 : (cur < 600 ? 600 : (cur < 800 ? 800 : 0));
        PhotosSettings.setVideoLoudnessBoostMb(next);
        if (next == 0) {
            releaseLoudnessEnhancer();
        } else if (activeLoudnessSessionId > 0) {
            applyLoudnessToSession(activeLoudnessSessionId);
        }
        return next;
    }

    private static void applyLoudnessToExo(Object exo) {
        if (exo == null) return;
        try {
            Object sidObj = AuroraReflectCache.invoke(exo, "getAudioSessionId", new Class<?>[0]);
            if (sidObj instanceof Integer && ((Integer) sidObj) > 0) {
                applyLoudnessToSession((Integer) sidObj);
            }
        } catch (Throwable ignored) {}
    }

    /** Attaches or updates session-local LoudnessEnhancer (+0..+800 mB) without altering media files. */
    public static void applyLoudnessToSession(int audioSessionId) {
        if (audioSessionId <= 0) return;
        if (!PhotosSettings.isFeatureActive(PhotosPatchFeature.VIDEO_PLAYBACK_CONTROLS)) {
            releaseLoudnessEnhancer();
            return;
        }
        int boostMb = clampLoudnessMb(PhotosSettings.getVideoLoudnessBoostMb());
        if (boostMb <= 0) {
            releaseLoudnessEnhancer();
            return;
        }
        synchronized (AUDIO_FX_LOCK) {
            try {
                if (activeLoudnessEnhancer == null || activeLoudnessSessionId != audioSessionId) {
                    releaseLoudnessLocked();
                    activeLoudnessEnhancer = new LoudnessEnhancer(audioSessionId);
                    activeLoudnessSessionId = audioSessionId;
                }
                activeLoudnessEnhancer.setTargetGain(boostMb);
                activeLoudnessEnhancer.setEnabled(true);
                PhotosHooks.recordHit("video_loudness_applied");
            } catch (Throwable ignored) {
                releaseLoudnessLocked();
            }
        }
    }

    public static void releaseLoudnessEnhancer() {
        synchronized (AUDIO_FX_LOCK) {
            releaseLoudnessLocked();
        }
    }

    private static void releaseLoudnessLocked() {
        if (activeLoudnessEnhancer != null) {
            try { activeLoudnessEnhancer.setEnabled(false); } catch (Throwable ignored) {}
            try { activeLoudnessEnhancer.release(); } catch (Throwable ignored) {}
            activeLoudnessEnhancer = null;
        }
        activeLoudnessSessionId = 0;
    }

    /** Registers/unregisters API 33+ RECEIVER_NOT_EXPORTED headphone-disconnect auto-pause listener. */
    public static synchronized void syncBecomingNoisyReceiver(Activity activity, boolean isViewer) {
        boolean want = activity != null
                && isViewer
                && PhotosSettings.isFeatureActive(PhotosPatchFeature.VIDEO_PLAYBACK_CONTROLS)
                && PhotosSettings.isHeadphoneAutoPauseEnabled();
        if (!want) {
            unregisterBecomingNoisyReceiver();
            return;
        }
        if (becomingNoisyReceiver != null) return;
        Context appCtx = activity.getApplicationContext();
        if (appCtx == null) return;
        BroadcastReceiver rx = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                if (intent == null || !AudioManager.ACTION_AUDIO_BECOMING_NOISY.equals(intent.getAction())) return;
                if (!PhotosSettings.isFeatureActive(PhotosPatchFeature.VIDEO_PLAYBACK_CONTROLS)
                        || !PhotosSettings.isHeadphoneAutoPauseEnabled()) {
                    return;
                }
                pauseActiveVideoForHeadphoneDisconnect();
            }
        };
        try {
            IntentFilter f = new IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY);
            if (Build.VERSION.SDK_INT >= 33) {
                appCtx.registerReceiver(rx, f, Context.RECEIVER_NOT_EXPORTED);
            } else {
                appCtx.registerReceiver(rx, f);
            }
            becomingNoisyReceiver = rx;
            becomingNoisyCtx = new WeakReference<>(appCtx);
        } catch (Throwable ignored) {}
    }

    public static synchronized void unregisterBecomingNoisyReceiver() {
        BroadcastReceiver rx = becomingNoisyReceiver;
        Context ctx = becomingNoisyCtx.get();
        becomingNoisyReceiver = null;
        becomingNoisyCtx = new WeakReference<>(null);
        if (rx != null && ctx != null) {
            try { ctx.unregisterReceiver(rx); } catch (Throwable ignored) {}
        }
    }

    /** Pauses active Media3/ExoPlayer or Android MediaPlayer cleanly on headphone unplug. */
    public static boolean pauseActiveVideoForHeadphoneDisconnect() {
        boolean paused = false;
        Object exo = activeExoPlayer.get();
        if (exo != null) {
            try {
                String method = resolvedSetPlayWhenReadyMethod;
                if (method == null || method.isEmpty()) method = "setPlayWhenReady";
                AuroraReflectCache.invoke(exo, method, new Class<?>[]{boolean.class}, false);
                paused = true;
            } catch (Throwable ignored) {}
        }
        MediaPlayer mp = activeMediaPlayer.get();
        if (mp != null) {
            try {
                if (mp.isPlaying()) {
                    mp.pause();
                    paused = true;
                }
            } catch (Throwable ignored) {}
        }
        if (paused) {
            PhotosHooks.recordHit("headphone_disconnect_paused");
        }
        return paused;
    }

    public static void releaseSessionResources(Activity activity) {
        unregisterBecomingNoisyReceiver();
        releaseLoudnessEnhancer();
        restoreOrientationIfOwned(activity);
    }

    public static void resetForTesting() {
        activeExoPlayer = new WeakReference<>(null);
        activeMediaPlayer = new WeakReference<>(null);
        synchronized (OWNED_ORIENTATION_ORIG) {
            OWNED_ORIENTATION_ORIG.clear();
        }
        releaseLoudnessEnhancer();
        unregisterBecomingNoisyReceiver();
        resolvedPlaybackParamsClass = "";
        resolvedSetParamsMethod = "";
        resolvedSetRepeatMethod = "";
        resolvedSetVolumeMethod = "";
        resolvedSetPlayWhenReadyMethod = "setPlayWhenReady";
        UI_HANDLER.removeCallbacks(PENDING_HIDE_MINI_BAR);
        videoActivelyPlaying = false;
        holdBoostActive = false;
        preHoldSpeed = 1.0f;
        mutedThisSession = false;
    }
}
