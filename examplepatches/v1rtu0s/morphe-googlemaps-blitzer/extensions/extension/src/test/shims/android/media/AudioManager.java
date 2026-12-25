package android.media;

/**
 * Minimal AudioManager shim tracking transient audio focus requests in JVM tests.
 */
public class AudioManager {
    public static final int AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK = 3;
    public static final int AUDIOFOCUS_REQUEST_GRANTED = 1;
    public static final int STREAM_MUSIC = 3;
    public static final int STREAM_NOTIFICATION = 5;

    private static volatile int testFocusRequestCount = 0;

    public int requestAudioFocus(AudioFocusRequest focusRequest) {
        testFocusRequestCount++;
        return AUDIOFOCUS_REQUEST_GRANTED;
    }

    public int abandonAudioFocusRequest(AudioFocusRequest focusRequest) {
        return AUDIOFOCUS_REQUEST_GRANTED;
    }

    public int getStreamVolume(int streamType) { return 10; }
    public int getStreamMaxVolume(int streamType) { return 15; }

    public static int getTestFocusRequestCount() { return testFocusRequestCount; }
    public static void resetTestStats() { testFocusRequestCount = 0; }
}
