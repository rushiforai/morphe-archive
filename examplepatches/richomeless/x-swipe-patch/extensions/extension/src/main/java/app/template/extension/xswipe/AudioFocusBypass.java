package app.template.extension.xswipe;

import android.media.AudioFocusRequest;
import android.media.AudioManager;

/**
 * "Keep audio playing" (own patch, independent of the swipe, ambient and rotation patches).
 *
 * The patch rewrites every call X's video player makes to AudioManager.requestAudioFocus(...) /
 * abandonAudioFocus(...) so it lands here instead. Nothing is requested from the system:
 *  - other apps (music, YouTube, a call-recorder, MixedAudio...) are never told to stop or duck
 *    when an X video starts playing;
 *  - X never registers a focus listener, so it never receives AUDIOFOCUS_LOSS and its video keeps
 *    playing when another app starts audio.
 * The player is told the request was granted, so it does not pause itself (same idea as setting
 * handleAudioFocus = false in Glass IPTV).
 *
 * The "Keep audio playing" switch (Piko settings > Swipe Patches) turns the bypass off at runtime: the
 * methods then make the real AudioManager calls. The patch skips this class when it rewrites calls,
 * otherwise those real calls would point back here.
 *
 * Plain static methods, no state, never throws into the app.
 */
public final class AudioFocusBypass {
    private AudioFocusBypass() { }

    /** Legacy: AudioManager.requestAudioFocus(listener, streamType, durationHint). */
    public static int requestAudioFocus(AudioManager am,
                                        AudioManager.OnAudioFocusChangeListener listener,
                                        int streamType, int durationHint) {
        if (!SwipeSettings.enabled(SwipeSettings.AUDIO)) return am.requestAudioFocus(listener, streamType, durationHint);
        return AudioManager.AUDIOFOCUS_REQUEST_GRANTED;
    }

    /** API 26+: AudioManager.requestAudioFocus(AudioFocusRequest). */
    public static int requestAudioFocus(AudioManager am, AudioFocusRequest request) {
        if (!SwipeSettings.enabled(SwipeSettings.AUDIO)) return am.requestAudioFocus(request);
        return AudioManager.AUDIOFOCUS_REQUEST_GRANTED;
    }

    /** Legacy: AudioManager.abandonAudioFocus(listener). Nothing was requested, so nothing to give back. */
    public static int abandonAudioFocus(AudioManager am,
                                        AudioManager.OnAudioFocusChangeListener listener) {
        if (!SwipeSettings.enabled(SwipeSettings.AUDIO)) return am.abandonAudioFocus(listener);
        return AudioManager.AUDIOFOCUS_REQUEST_GRANTED;
    }

    /** API 26+: AudioManager.abandonAudioFocusRequest(AudioFocusRequest). */
    public static int abandonAudioFocusRequest(AudioManager am, AudioFocusRequest request) {
        if (!SwipeSettings.enabled(SwipeSettings.AUDIO)) return am.abandonAudioFocusRequest(request);
        return AudioManager.AUDIOFOCUS_REQUEST_GRANTED;
    }
}
