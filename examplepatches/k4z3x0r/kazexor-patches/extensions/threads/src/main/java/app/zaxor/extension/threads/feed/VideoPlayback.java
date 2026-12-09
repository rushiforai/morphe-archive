/*
 * Copyright 2026 KazeXor Patches contributors (Threads X0R)
 * Licensed under GPL-3.0.
 */
package app.zaxor.extension.threads.feed;

import app.zaxor.extension.threads.settings.FamilyNames;
import app.zaxor.extension.threads.settings.Settings;
import app.zaxor.extension.threads.shared.Utils;
import app.zaxor.extension.threads.shared.diagnostics.HookStatus;
import app.zaxor.extension.threads.shared.settings.StringSetting;
import java.lang.ref.WeakReference;
import java.util.ArrayDeque;

/**
 * Custom video playback speed controller (0.5x to 2.0x) for Threads' HeroServicePlayer and HeroManager.
 */
public final class VideoPlayback {
    public static final StringSetting SPEED_PRESET =
            new StringSetting("zaxor_threads_video_speed", "1.5", false);

    private static final float MIN_SPEED = 0.5f;
    private static final float MAX_SPEED = 2.0f;
    private static final int MAX_PENDING_STACK_DEPTH = 8;
    private static final ThreadLocal<ArrayDeque<WeakReference<Object>>> PENDING_PLAY_STACK = new ThreadLocal<>();

    private VideoPlayback() {
    }

    /** Parses and clamps a speed string into [0.5f, 2.0f], falling back to 1.0f on invalid input. */
    public static float parseSpeed(String raw) {
        if (raw == null || raw.trim().isEmpty()) return 1.0f;
        try {
            float v = Float.parseFloat(raw.trim());
            if (Float.isNaN(v) || Float.isInfinite(v)) return 1.0f;
            return Math.max(MIN_SPEED, Math.min(MAX_SPEED, v));
        } catch (NumberFormatException ignored) {
            return 1.0f;
        }
    }

    /** Returns the user's configured target speed when enabled, or 1.0f when disabled/paused. */
    public static float targetSpeed() {
        try {
            if (!Utils.settingsReady() || !Settings.VIDEO_PLAYBACK_SPEED.get()) return 1.0f;
            return parseSpeed(SPEED_PRESET.get());
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.VIDEO_PLAYBACK_SPEED, "targetSpeed", t);
            return 1.0f;
        }
    }

    /**
     * Intercepts HeroServicePlayer.setPlaybackSpeedInternal and HeroManager.setPlaybackSpeed.
     * Returns the configured custom speed when enabled; otherwise leaves Threads' speed untouched.
     */
    public static float resolveSpeed(float requested) {
        try {
            HookStatus.invoked(FamilyNames.VIDEO_PLAYBACK_SPEED);
            if (!Utils.settingsReady() || !Settings.VIDEO_PLAYBACK_SPEED.get()) return requested;
            float target = parseSpeed(SPEED_PRESET.get());
            if (Math.abs(target - 1.0f) < 0.01f) return requested;
            HookStatus.counted(FamilyNames.VIDEO_PLAYBACK_SPEED, "playback speed applied");
            return target;
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.VIDEO_PLAYBACK_SPEED, "resolveSpeed", t);
            return requested;
        }
    }

    /**
     * Captures the HeroServicePlayer instance at playInternal entry before register reuse in newer
     * Threads builds (458+) overwrites p0 prior to return-void. Uses a bounded per-thread stack so
     * nested re-entrant playInternal calls never clobber outer frames.
     */
    public static void onPlayInternalEnter(Object heroServicePlayer) {
        ArrayDeque<WeakReference<Object>> stack = PENDING_PLAY_STACK.get();
        if (stack == null) {
            stack = new ArrayDeque<>(4);
            PENDING_PLAY_STACK.set(stack);
        }
        while (stack.size() >= MAX_PENDING_STACK_DEPTH) {
            stack.removeLast();
        }
        stack.push(new WeakReference<>(heroServicePlayer));
    }

    /**
     * Completes the playInternal hook at method exit using the top instance captured at entry.
     */
    public static void onPlayInternalExit() {
        ArrayDeque<WeakReference<Object>> stack = PENDING_PLAY_STACK.get();
        if (stack == null || stack.isEmpty()) {
            PENDING_PLAY_STACK.remove();
            return;
        }
        WeakReference<Object> ref = stack.pop();
        if (stack.isEmpty()) {
            PENDING_PLAY_STACK.remove();
        }
        if (ref != null) {
            Object player = ref.get();
            if (player != null) {
                onPlayInternal(player);
            }
        }
    }

    /** Compatibility alias delegating to {@link #onPlayInternalEnter(Object)}. */
    public static void rememberPlayInternal(Object heroServicePlayer) {
        onPlayInternalEnter(heroServicePlayer);
    }

    /** Compatibility alias delegating to {@link #onPlayInternalExit()}. */
    public static void onPlayInternalPending() {
        onPlayInternalExit();
    }

    /**
     * Called at the end of HeroServicePlayer.playInternal so every video adopts the user's speed
     * immediately even when Threads never explicitly invokes setPlaybackSpeed.
     */
    public static void onPlayInternal(Object heroServicePlayer) {
        if (heroServicePlayer == null) return;
        try {
            HookStatus.invoked(FamilyNames.VIDEO_PLAYBACK_SPEED);
            if (!Utils.settingsReady() || !Settings.VIDEO_PLAYBACK_SPEED.get()) return;
            float target = parseSpeed(SPEED_PRESET.get());
            if (Math.abs(target - 1.0f) < 0.01f) return;
            applyPlaybackSpeedInternal(heroServicePlayer, target, 1.0f);
            HookStatus.counted(FamilyNames.VIDEO_PLAYBACK_SPEED, "speed applied on play");
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.VIDEO_PLAYBACK_SPEED, "onPlayInternal", t);
        }
    }

    /** Rewritten by VideoPlaybackSpeedPatch to call HeroServicePlayer.setPlaybackSpeedInternal. */
    static void applyPlaybackSpeedInternal(Object player, float speed, float pitch) {
    }
}
