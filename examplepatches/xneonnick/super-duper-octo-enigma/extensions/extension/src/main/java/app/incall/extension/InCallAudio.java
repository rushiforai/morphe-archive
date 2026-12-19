package app.incall.extension;

import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.util.Log;

/**
 * Stand-ins for AudioManager.requestAudioFocus(). Android refuses media focus while a call is
 * active, and browsers react by pausing the video. During a call these report "granted" without
 * asking the system. Outside a call they behave exactly like the original method.
 */
@SuppressWarnings({"unused", "deprecation"})
public final class InCallAudio {
    private static final String TAG = "InCallAudio";

    private InCallAudio() {
    }

    /** Phone call, VoIP call (WhatsApp, Teams...), call screening or redirect. Ringing is excluded. */
    static boolean inCall(AudioManager manager) {
        return manager.getMode() >= AudioManager.MODE_IN_CALL;
    }

    public static int requestAudioFocus(AudioManager manager, AudioFocusRequest request) {
        if (inCall(manager)) {
            Log.i(TAG, "In a call: audio focus request answered as granted");
            return AudioManager.AUDIOFOCUS_REQUEST_GRANTED;
        }
        return manager.requestAudioFocus(request);
    }

    public static int requestAudioFocus(AudioManager manager,
                                        AudioManager.OnAudioFocusChangeListener listener,
                                        int streamType, int durationHint) {
        if (inCall(manager)) {
            Log.i(TAG, "In a call: audio focus request answered as granted");
            return AudioManager.AUDIOFOCUS_REQUEST_GRANTED;
        }
        return manager.requestAudioFocus(listener, streamType, durationHint);
    }
}
