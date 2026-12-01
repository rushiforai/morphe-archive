package dev.zioyre.ramblercustomendpoint.audio;

/**
 * Silence auto-stop: fires once {@code timeoutMs} of continuous silence follows detected speech,
 * or when nobody spoke at all for {@link #noSpeechTimeoutMs()}. A timeout of 0 disables it.
 */
public final class SilenceDetector {
    public static final int DEFAULT_SPEECH_LEVEL = 38; // ≈ −37 dBFS on the LevelMeter scale
    public static final int MIN_NO_SPEECH_TIMEOUT_MS = 8000;

    private final int timeoutMs;
    private final int speechLevel;
    private boolean heardSpeech;
    private long silenceMs;
    private long totalMs;
    private boolean fired;

    public SilenceDetector(int timeoutMs) {
        this(timeoutMs, DEFAULT_SPEECH_LEVEL);
    }

    public SilenceDetector(int timeoutMs, int speechLevel) {
        this.timeoutMs = Math.max(0, timeoutMs);
        this.speechLevel = speechLevel;
    }

    public boolean isEnabled() {
        return timeoutMs > 0;
    }

    public long noSpeechTimeoutMs() {
        return Math.max(MIN_NO_SPEECH_TIMEOUT_MS, 2L * timeoutMs);
    }

    public boolean heardSpeech() {
        return heardSpeech;
    }

    /** @return true exactly once, on the frame that should trigger an automatic stop. */
    public boolean update(int level, int frameMs) {
        if (!isEnabled() || fired) {
            return false;
        }
        totalMs += frameMs;
        if (level >= speechLevel) {
            heardSpeech = true;
            silenceMs = 0;
            return false;
        }
        silenceMs += frameMs;
        boolean stop = heardSpeech ? silenceMs >= timeoutMs : totalMs >= noSpeechTimeoutMs();
        if (stop) {
            fired = true;
        }
        return stop;
    }
}
