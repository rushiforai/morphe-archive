/*
 * Copyright (C) 2026 lavinhoque33
 *
 * This program is free software: you can redistribute it and/or modify it under the terms of the
 * GNU General Public License as published by the Free Software Foundation, either version 3 of the
 * License, or (at your option) any later version.
 *
 * Modified by lavinhoque33, 2026-12-03.
 * Modified by lavin33, 2026-12-04
 * Written by lavinhoque33, 2026-12-02.
 */
package app.morphe.extension.music.patches.crossfade;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioTrack;
import android.media.VolumeShaper;
import android.os.Build;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Process;
import android.os.SystemClock;

import java.util.ArrayList;
import java.util.List;
import java.util.WeakHashMap;

import app.morphe.extension.music.patches.CrossfadeManager;
import app.morphe.extension.music.patches.casting.CastingPatch;
import app.morphe.extension.music.settings.Settings;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;

/**
 * Fades the output when playback is paused, resumed or sought.
 *
 * <p>The player pauses its audio track a moment after the listener asks for it. Instead of pausing, the
 * hooked calls here keep the track playing while the audio server ramps its output down, then pause it.
 * The player and the media session already show the pause, so the controls never lag. A resumed track
 * ramps back up, and a seek lets the audio of the old position fade out while the audio of the new
 * position fades in. The ramp is a platform {@link VolumeShaper}, which scales the output without
 * touching the track volume that the player normalises.
 *
 * <p>A paused player stops feeding its audio track, which would end a fade-out after the audio the track
 * still holds. While a pause fades out, the player's work loop is therefore kept awake so that it keeps
 * feeding the track, and the audio plays on to the end of the fade. A seek replaces the track, so the old
 * audio fades only as far as it is queued. This is independent of the track crossfade and works with it on
 * or off.
 */
@SuppressWarnings("unused")
public final class PlaybackFades {
    public enum PauseFadeDuration {
        MILLISECONDS_150(150),
        MILLISECONDS_250(250),
        MILLISECONDS_400(400),
        MILLISECONDS_600(600),
        MILLISECONDS_1000(1_000);

        public final int milliseconds;

        PauseFadeDuration(int milliseconds) {
            this.milliseconds = milliseconds;
        }
    }

    public enum SeekFadeDuration {
        MILLISECONDS_150(150),
        MILLISECONDS_250(250),
        MILLISECONDS_500(500),
        MILLISECONDS_750(750),
        MILLISECONDS_1000(1_000);

        public final int milliseconds;

        SeekFadeDuration(int milliseconds) {
            this.milliseconds = milliseconds;
        }
    }

    private static final FadeIntent INTENT = new FadeIntent();
    private static final WeakHashMap<AudioTrack, TrackFader> FADERS = new WeakHashMap<>();
    private static final TrackFader.Timer TIMER = (delayMs, task) -> Worker.HANDLER.postDelayed(task, delayMs);

    /** The player's work loop is kept awake until then, so that a track that fades out after a pause is fed. */
    private static volatile long holdUntil;
    private static boolean noisyReceiverRegistered;

    private PlaybackFades() { }

    /** Runs the timers off the playback thread. */
    private static final class Worker {
        static final Handler HANDLER;

        static {
            HandlerThread thread = new HandlerThread("rvx-playback-fades", Process.THREAD_PRIORITY_AUDIO);
            thread.start();
            HANDLER = new Handler(thread.getLooper());
        }
    }

    // region Hooks installed next to the player's own calls

    /** Injection point: the listener asks the player to play or pause. */
    public static void onPlayWhenReady(boolean play) {
        if (!Settings.FADE_ON_PAUSE_RESUME.get() || CrossfadeManager.isTransitioning()
                || CastingPatch.isStreamingToSpeaker()) return;

        registerNoisyReceiver();
        if (!play && musicMuted()) {
            // Do not keep feeding an inaudible player. Unmuting before the delayed pause would leak audio.
            INTENT.onMutedPause();
            holdUntil = 0;
            for (TrackFader fader : faders()) fader.cut();
            return;
        }
        INTENT.onPlayWhenReady(play, now());
    }

    private static boolean musicMuted() {
        Context context = Utils.getContext();
        if (context == null) return false;
        AudioManager audio = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
        return audio != null && (audio.isStreamMute(AudioManager.STREAM_MUSIC)
                || audio.getStreamVolume(AudioManager.STREAM_MUSIC) == 0);
    }

    /** Injection point: the native seek, before the player stops its renderers. */
    public static void onSeek(long positionMs) {
        if (!Settings.CROSSFADE_ON_SEEK.get()) return;
        long now = now();
        if (blocked(now)) return;

        registerNoisyReceiver();
        INTENT.armSeek(now);
    }

    /** Injection point: the native audio/video switch must stay instant, so no fade for a while. */
    public static void onModeSwitch() {
        INTENT.onModeSwitch(now());
    }

    /** Injection point: a new track loads or playback stops; pending fades belong to the old track. */
    public static void onTrackBoundary() {
        INTENT.onTrackBoundary(now());
    }

    /** Drops pending ramps and ends a delayed local pause before the speaker starts receiving PCM. */
    public static void onSpeakerConnected() {
        INTENT.onTrackBoundary(now());
        holdUntil = 0;
        for (TrackFader fader : faders()) {
            fader.cut();
        }
    }

    /**
     * Injection point: the player's work loop posts its next wake-up. A paused player sleeps for a second
     * and stops feeding its track, so while a pause fades out the loop is kept awake to keep feeding it.
     */
    public static long wakeIntervalMs(long intervalMs) {
        long hold = holdUntil;
        return hold == 0 ? intervalMs : FadeShape.wakeIntervalMs(intervalMs, now(), hold);
    }

    // endregion

    // region Calls replacing the sink's AudioTrack.pause/play/flush/release

    /** Replaces the sink's {@code AudioTrack.pause()}. */
    public static void pauseTrack(AudioTrack track) {
        TrackFader fader = fader(track);
        if (fader == null) {
            track.pause();
            return;
        }
        FadeOut fade = fadeOut(track);
        fader.pause(fade.milliseconds, fade.fed);
    }

    /** Replaces the {@code AudioTrack.pause()} of the sink's flush, which discards the track afterwards. */
    public static void pauseForFlush(AudioTrack track) {
        TrackFader fader = existingFader(track);
        if (fader == null) {
            track.pause();
            return;
        }
        fader.pauseForFlush();
    }

    /** Replaces the sink's {@code AudioTrack.play()}. */
    public static void playTrack(AudioTrack track) {
        TrackFader fader = fader(track);
        if (fader == null) {
            track.play();
            return;
        }
        fader.play(fadeInMs(track));
    }

    /** Replaces the {@code AudioTrack.flush()} of the asynchronous track release. */
    public static void flushTrack(AudioTrack track) {
        TrackFader fader = existingFader(track);
        if (fader == null) {
            track.flush();
            return;
        }
        fader.flush();
    }

    /** Replaces the {@code AudioTrack.release()} of the asynchronous track release. */
    public static void releaseTrack(AudioTrack track) {
        TrackFader fader = existingFader(track);
        if (fader == null) {
            track.release();
            return;
        }
        fader.release();
    }

    // endregion

    // region Seek fade-in of the new position, applied by the PCM bridge

    static {
        PcmFadeBridge.setSeekFadeSource(new PcmFadeBridge.SeekFadeSource() {
            @Override
            public long fadeInMs() {
                if (!Settings.CROSSFADE_ON_SEEK.get()) return 0;
                if (!INTENT.seekFadePending(now())) return 0;
                if (CrossfadeManager.isTransitioning() || CrossfadeManager.isCasting()) return 0;

                return Settings.CROSSFADE_ON_SEEK_DURATION.get().milliseconds;
            }

            @Override
            public int curve() {
                return Settings.CROSSFADE_CURVE.get().ordinal();
            }
        });
    }

    // endregion

    /** What a pause of a track does: how long it fades out, and whether the player keeps feeding it meanwhile. */
    private static final class FadeOut {
        static final FadeOut NONE = new FadeOut(0, false);

        final long milliseconds;
        final boolean fed;

        FadeOut(long milliseconds, boolean fed) {
            this.milliseconds = milliseconds;
            this.fed = fed;
        }
    }

    private static FadeOut fadeOut(AudioTrack track) {
        long now = now();
        boolean pause = Settings.FADE_ON_PAUSE_RESUME.get() && INTENT.consumePause(now);
        boolean seek = !pause && Settings.CROSSFADE_ON_SEEK.get() && INTENT.consumeSeekPause(now);
        if (!pause && !seek) return FadeOut.NONE;
        if (blocked(now) || !isPcm(track) || track.getPlayState() != AudioTrack.PLAYSTATE_PLAYING) {
            return FadeOut.NONE;
        }

        long requested = pause
                ? Settings.FADE_ON_PAUSE_RESUME_DURATION.get().milliseconds
                : Settings.CROSSFADE_ON_SEEK_DURATION.get().milliseconds;
        long queued = PcmFadeBridge.queuedMilliseconds(track);
        long granted = pause ? FadeShape.pauseFadeMs(requested, queued) : FadeShape.fadeOutBudgetMs(requested, queued);
        Logger.printDebug(() -> "Fade out " + (pause ? "on pause" : "on seek") + ": requested=" + requested
                + "ms queued=" + queued + "ms granted=" + granted + "ms");
        if (granted > 0 && pause) holdUntil = now + granted + FadeShape.HOLD_MARGIN_MS;

        return granted > 0 ? new FadeOut(granted, pause) : FadeOut.NONE;
    }

    private static long fadeInMs(AudioTrack track) {
        if (!Settings.FADE_ON_PAUSE_RESUME.get()) return 0;
        long now = now();
        if (!INTENT.consumeResume(now) || blocked(now) || !isPcm(track)) return 0;

        long requested = Settings.FADE_ON_PAUSE_RESUME_DURATION.get().milliseconds;
        Logger.printDebug(() -> "Fade in on resume: " + requested + "ms");
        return requested;
    }

    private static boolean blocked(long now) {
        return INTENT.suppressed(now) || CrossfadeManager.isTransitioning() || CrossfadeManager.isCasting();
    }

    /** Decoded audio only; compressed passthrough and offload bypass the processors and the ramp. */
    private static boolean isPcm(AudioTrack track) {
        try {
            int encoding = track.getAudioFormat();
            boolean pcm = encoding == AudioFormat.ENCODING_PCM_16BIT
                    || encoding == AudioFormat.ENCODING_PCM_FLOAT
                    || encoding == AudioFormat.ENCODING_PCM_8BIT
                    || encoding == AudioFormat.ENCODING_PCM_24BIT_PACKED
                    || encoding == AudioFormat.ENCODING_PCM_32BIT;
            return pcm && !(Build.VERSION.SDK_INT >= 29 && track.isOffloadedPlayback());
        } catch (RuntimeException ex) {
            return false;
        }
    }

    /** Tracks are tracked only while a fade is on, so with both settings off the player is untouched. */
    private static TrackFader fader(AudioTrack track) {
        synchronized (FADERS) {
            TrackFader fader = FADERS.get(track);
            if (fader == null && (Settings.FADE_ON_PAUSE_RESUME.get() || Settings.CROSSFADE_ON_SEEK.get())) {
                boolean playing = track.getPlayState() == AudioTrack.PLAYSTATE_PLAYING;
                fader = new TrackFader(new TrackActuator(track), TIMER, playing);
                FADERS.put(track, fader);
            }
            return fader;
        }
    }

    private static TrackFader existingFader(AudioTrack track) {
        synchronized (FADERS) {
            return FADERS.get(track);
        }
    }

    private static List<TrackFader> faders() {
        synchronized (FADERS) {
            return new ArrayList<>(FADERS.values());
        }
    }

    private static long now() {
        return SystemClock.elapsedRealtime();
    }

    /** Unplugged headphones: the output moves to the speaker, so silence it without a fade. */
    private static void registerNoisyReceiver() {
        if (noisyReceiverRegistered) return;
        Context context = Utils.getContext();
        if (context == null) return;

        noisyReceiverRegistered = true;
        try {
            IntentFilter filter = new IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY);
            BroadcastReceiver receiver = new BroadcastReceiver() {
                @Override
                public void onReceive(Context context, Intent intent) {
                    INTENT.onNoisy(now());
                    for (TrackFader fader : faders()) fader.cut();
                }
            };
            if (Build.VERSION.SDK_INT >= 33) {
                context.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED);
            } else {
                context.registerReceiver(receiver, filter);
            }
        } catch (RuntimeException ex) {
            Logger.printException(() -> "Could not watch for unplugged headphones", ex);
        }
    }

    /** The platform track and its {@link VolumeShaper}. Failures are logged; the player never sees them. */
    private static final class TrackActuator implements TrackFader.Actuator {
        private final AudioTrack track;
        private VolumeShaper shaper;
        private boolean unsupported;

        TrackActuator(AudioTrack track) {
            this.track = track;
        }

        @Override
        public void play() {
            try {
                track.play();
            } catch (RuntimeException ex) {
                Logger.printException(() -> "Fade: AudioTrack.play failed", ex);
            }
        }

        @Override
        public void pause() {
            try {
                track.pause();
            } catch (RuntimeException ex) {
                Logger.printException(() -> "Fade: AudioTrack.pause failed", ex);
            }
        }

        @Override
        public void flush() {
            try {
                track.flush();
            } catch (RuntimeException ex) {
                Logger.printException(() -> "Fade: AudioTrack.flush failed", ex);
            }
        }

        @Override
        public void release() {
            // Releasing the track ends its shaper with it. The registry value holds the track, so it must go.
            shaper = null;
            synchronized (FADERS) {
                FADERS.remove(track);
            }
            try {
                track.release();
            } catch (RuntimeException ex) {
                Logger.printException(() -> "Fade: AudioTrack.release failed", ex);
            }
        }

        @Override
        public boolean ramp(boolean fadeIn, long durationMs) {
            if (unsupported) return false;
            try {
                VolumeShaper.Configuration configuration = new VolumeShaper.Configuration.Builder()
                        .setDuration(durationMs)
                        .setCurve(FadeShape.times(), FadeShape.volumes(Settings.CROSSFADE_CURVE.get(), fadeIn))
                        .setInterpolatorType(VolumeShaper.Configuration.INTERPOLATOR_TYPE_LINEAR)
                        .build();
                if (shaper == null) {
                    shaper = track.createVolumeShaper(configuration);
                    shaper.apply(VolumeShaper.Operation.PLAY);
                } else {
                    // Join keeps the level continuous when a fade reverses midway.
                    shaper.replace(configuration, VolumeShaper.Operation.PLAY, true);
                }
                return true;
            } catch (RuntimeException ex) {
                Logger.printInfo(() -> "Fade: the audio output cannot ramp its volume", ex);
                unsupported = true;
                clearRamp();
                return false;
            }
        }

        @Override
        public void clearRamp() {
            VolumeShaper old = shaper;
            shaper = null;
            if (old == null) return;
            try {
                old.close();
            } catch (RuntimeException ex) {
                Logger.printDebug(() -> "Fade: closing the volume ramp failed", ex);
            }
        }

        @Override
        public long queuedMs() {
            return PcmFadeBridge.queuedMilliseconds(track);
        }
    }
}
