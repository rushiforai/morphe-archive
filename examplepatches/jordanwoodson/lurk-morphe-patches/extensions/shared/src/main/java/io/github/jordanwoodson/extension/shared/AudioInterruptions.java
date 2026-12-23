package io.github.jordanwoodson.extension.shared;

import android.content.Context;
import android.media.AudioManager;
import android.os.Handler;
import android.os.Looper;

import java.lang.ref.WeakReference;

import io.github.jordanwoodson.extension.shared.settings.Settings;

/**
 * Audio interruptions in Kick and Rumble: what the app does when another one takes the sound. Both have one audio focus
 * listener that pauses on a loss; the patch asks here first. Twitch has two players and a class of its own
 * (TwitchAudioFocus), which looks for calls here before Android 12.
 */
@SuppressWarnings("unused")
public final class AudioInterruptions {
    static final String KEY = "audio_focus";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final long CALL_CHECK_MS = 1000;
    private static final Runnable CALL_CHECK = AudioInterruptions::checkForCall;
    /** The app's listener, once it lost the focus and played on. */
    private static volatile WeakReference<AudioManager.OnAudioFocusChangeListener> listener = new WeakReference<>(null);
    /** How long nothing has played since, in milliseconds. */
    private static volatile long silence;

    private AudioInterruptions() {
    }

    /**
     * Injection point: the start of the app's onAudioFocusChange(int). True ignores the loss, so playback goes on: for
     * short interruptions (choice 1) or any (choice 2). Calls always pause.
     */
    public static boolean ignore(AudioManager.OnAudioFocusChangeListener app, int change) {
        if (change >= 0 || !Settings.isRegistered(KEY)) return false;
        int choice = Settings.getInt(KEY);
        if (choice <= 0 || (choice == 1 && change == AudioManager.AUDIOFOCUS_LOSS)) return false;
        AudioManager audio = audio();
        if (inCall(audio)) return false;
        Logger.d("audio interruptions: kept playing (" + change + ")");
        watchForCall(app);
        return true;
    }

    /** Looks for a call from now on, for {@code app} (null: stops looking). */
    public static void watchForCall(AudioManager.OnAudioFocusChangeListener app) {
        listener = new WeakReference<>(app);
        silence = 0;
        MAIN.removeCallbacks(CALL_CHECK);
        if (app != null) MAIN.postDelayed(CALL_CHECK, CALL_CHECK_MS);
    }

    /**
     * After an ignored loss Android tells the app of no other one until it asks for the focus again, at the next play:
     * a call that comes meanwhile, or that took the focus just before Android was in call mode, is looked for here.
     * It reaches the app as a loss, which pauses. Over once nothing has played for a minute.
     */
    private static void checkForCall() {
        AudioManager.OnAudioFocusChangeListener app = listener.get();
        AudioManager audio = audio();
        if (app == null || audio == null) return;
        if (inCall(audio)) {
            Logger.d("audio interruptions: a call");
            app.onAudioFocusChange(AudioManager.AUDIOFOCUS_LOSS);
            return;
        }
        silence = audio.isMusicActive() ? 0 : silence + CALL_CHECK_MS;
        if (silence < 60_000) MAIN.postDelayed(CALL_CHECK, CALL_CHECK_MS);
    }

    private static AudioManager audio() {
        Context context = Settings.appContext();
        return context == null ? null : (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
    }

    private static boolean inCall(AudioManager audio) {
        int mode = audio == null ? AudioManager.MODE_NORMAL : audio.getMode();
        return mode == AudioManager.MODE_IN_CALL || mode == AudioManager.MODE_IN_COMMUNICATION
                || mode == AudioManager.MODE_RINGTONE;
    }
}
