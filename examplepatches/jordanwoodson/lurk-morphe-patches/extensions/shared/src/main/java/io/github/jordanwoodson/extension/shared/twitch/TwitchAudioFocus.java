package io.github.jordanwoodson.extension.shared.twitch;

import android.content.Context;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.os.Build;
import android.os.SystemClock;

import java.lang.ref.WeakReference;

import io.github.jordanwoodson.extension.shared.AudioInterruptions;
import io.github.jordanwoodson.extension.shared.Guarded;
import io.github.jordanwoodson.extension.shared.Logger;
import io.github.jordanwoodson.extension.shared.settings.Settings;

/**
 * Audio interruptions: what Twitch does when another app takes the sound. Its native players and its React Native
 * player each have an audio focus listener that pauses on a loss; the patch asks here first.
 *
 * Twitch's players also take the sound from each other this way, for instance when a video opens over another. That
 * always works as in Twitch: every request for the focus goes through this class, and a loss right after one is
 * Twitch's own. When another app only asks for less volume, Twitch turns itself down, with or without the setting.
 *
 * After an ignored loss Android no longer tells the player anything, a call included. Until Twitch asks for the focus
 * again, Lurk watches for calls and tells the player about them. Before Android 12 it has to look every second, and the
 * player doesn't go on by itself after the call.
 */
@SuppressWarnings("unused")
public final class TwitchAudioFocus {
    static final String KEY = "audio_focus";
    /** Longer than Android takes to tell the player that had the focus. */
    private static final long OWN_MS = 500;

    /** When Twitch last asked for the focus. Any thread. */
    private static volatile long asked = -OWN_MS;

    /** The watch for calls after an ignored loss, null without one. */
    private static Calls calls;

    private TwitchAudioFocus() {
    }

    /** Injection point: replaces every request for the audio focus in Twitch. */
    public static int request(AudioManager manager, AudioFocusRequest request) {
        asking();
        return manager.requestAudioFocus(request);
    }

    /** Injection point: the same for the call that Android deprecated, which a library in Twitch still uses. */
    @SuppressWarnings("deprecation")
    public static int request(AudioManager manager, AudioManager.OnAudioFocusChangeListener listener, int stream, int hint) {
        asking();
        return manager.requestAudioFocus(listener, stream, hint);
    }

    private static void asking() {
        asked = SystemClock.uptimeMillis();
        // Android tells the player about calls again.
        watch(null);
    }

    /**
     * Injection point: the start of both players' audio focus listeners. True ignores the change, so playback goes
     * on: for short interruptions (choice 1) or any (choice 2). A call always pauses.
     */
    public static boolean ignores(AudioManager.OnAudioFocusChangeListener player, int change) {
        if (change != AudioManager.AUDIOFOCUS_LOSS && change != AudioManager.AUDIOFOCUS_LOSS_TRANSIENT) return false;
        if (!Settings.isRegistered(KEY)) return false;
        int choice = Settings.getInt(KEY);
        if (choice <= 0 || (choice == 1 && change == AudioManager.AUDIOFOCUS_LOSS)) return false;
        boolean own = SystemClock.uptimeMillis() - asked < OWN_MS;
        boolean ignored = !own && !inCall();
        if (Logger.debug()) Logger.d("audio focus: " + change + (ignored ? " ignored" : own ? " by Twitch" : " in a call"));
        if (ignored) watch(player);
        return ignored;
    }

    private static synchronized void watch(AudioManager.OnAudioFocusChangeListener player) {
        try {
            if (calls != null) calls.stop();
            calls = null;
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
                AudioInterruptions.watchForCall(player);
                return;
            }
            if (player == null) return;
            AudioManager audio = audio();
            if (audio != null) calls = new Calls(audio, player);
        } catch (RuntimeException e) {
            Logger.d("audio focus: " + e);
        }
    }

    /** Passes the start and the end of a call on to a player that Android no longer tells about them. */
    private static final class Calls implements AudioManager.OnModeChangedListener {
        private final AudioManager audio;
        private final WeakReference<AudioManager.OnAudioFocusChangeListener> player;
        private boolean paused;

        Calls(AudioManager audio, AudioManager.OnAudioFocusChangeListener player) {
            this.audio = audio;
            this.player = new WeakReference<>(player);
            audio.addOnModeChangedListener(Guarded.handler("audio focus")::post, this);
        }

        void stop() {
            audio.removeOnModeChangedListener(this);
        }

        @Override
        public void onModeChanged(int mode) {
            AudioManager.OnAudioFocusChangeListener told = player.get();
            if (told == null || paused == inCall(mode) || calls != this) return;
            paused = !paused;
            if (Logger.debug()) Logger.d("audio focus: a call " + (paused ? "starts" : "ends"));
            told.onAudioFocusChange(paused ? AudioManager.AUDIOFOCUS_LOSS_TRANSIENT : AudioManager.AUDIOFOCUS_GAIN);
        }
    }

    private static boolean inCall() {
        try {
            AudioManager audio = audio();
            return audio != null && inCall(audio.getMode());
        } catch (RuntimeException e) {
            return false;
        }
    }

    private static boolean inCall(int mode) {
        return mode == AudioManager.MODE_IN_CALL || mode == AudioManager.MODE_IN_COMMUNICATION
                || mode == AudioManager.MODE_RINGTONE;
    }

    private static AudioManager audio() {
        Context context = Settings.appContext();
        return context == null ? null : context.getSystemService(AudioManager.class);
    }
}
