package dev.zioyre.ramblercustomendpoint.audio;

/**
 * Silence auto-stop: fires once {@code timeoutMs} of continuous silence follows detected speech,
 * or when nobody spoke at all for {@link #noSpeechTimeoutMs()}. A timeout of 0 disables it.
 *
 * <p>The speech level adapts to the room. {@code VOICE_RECOGNITION} capture has no AGC, so normal
 * speech often sits below −37 dBFS. The threshold is {@link #MARGIN_LEVELS} above the noise floor,
 * clamped to [{@link #MIN_SPEECH_LEVEL}, cap]:</p>
 * <ul>
 *   <li>The noise floor is the minimum level over the last {@link #FLOOR_WINDOW_MS}. The window is
 *       much longer than any silence timeout, so a long stretch of continuous speech cannot turn
 *       the quietest speech frame into the "floor" and make quieter follow-on speech look like
 *       silence.</li>
 *   <li>For the first {@link #SEED_MS} the floor is seeded with {@link #SEED_FLOOR_LEVEL} (a quiet
 *       room), so speech from the very first frame is still detected.</li>
 *   <li>The cap is {@code speechLevel}. Once the window has been observed in full, the cap rises
 *       with the floor in a genuinely noisy room (floor + {@link #NOISY_ROOM_MARGIN_LEVELS} above
 *       {@code speechLevel}), so steady loud background noise no longer counts as speech and
 *       pauses are still detected.</li>
 * </ul>
 */
public final class SilenceDetector {
    public static final int DEFAULT_SPEECH_LEVEL = 38; // ≈ −37 dBFS on the LevelMeter scale
    public static final int MIN_NO_SPEECH_TIMEOUT_MS = 8000;
    /** Lowest speech threshold, ≈ −48 dBFS. */
    public static final int MIN_SPEECH_LEVEL = 20;
    /** Speech must be this far above the noise floor (15 levels ≈ 9 dB). */
    public static final int MARGIN_LEVELS = 15;
    /** In a noisy room speech must still be this far above the floor (8 levels ≈ 5 dB). */
    public static final int NOISY_ROOM_MARGIN_LEVELS = 8;
    /** Highest threshold the noisy-room cap may reach. */
    public static final int MAX_SPEECH_LEVEL = 90;
    /** Noise-floor window (much longer than the longest silence timeout). */
    public static final int FLOOR_WINDOW_MS = 12000;
    /** Floor assumed until the window has been filled once (≈ −54 dBFS, a quiet room). */
    public static final int SEED_FLOOR_LEVEL = 10;
    /** How long the seeded floor applies. */
    public static final int SEED_MS = 2000;

    private int[] window;
    private int windowSize;
    private int windowPos;
    private int windowFrames;
    private boolean windowFilled;

    private final int timeoutMs;
    private final int speechLevel;
    private boolean heardSpeech;
    private long silenceMs;
    private long totalMs;
    private boolean fired;
    private int lastThreshold;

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

    /** Threshold used for the most recent frame (diagnostics / tests). */
    public int lastThreshold() {
        return lastThreshold;
    }

    /** @return true exactly once, on the frame that should trigger an automatic stop. */
    public boolean update(int level, int frameMs) {
        if (!isEnabled() || fired) {
            return false;
        }
        totalMs += frameMs;
        int threshold = threshold(level, frameMs);
        lastThreshold = threshold;
        if (level >= threshold) {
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

    /** Current speech threshold (after adding {@code level} to the noise-floor window). */
    private int threshold(int level, int frameMs) {
        if (window == null) {
            windowFrames = Math.max(1, FLOOR_WINDOW_MS / Math.max(1, frameMs));
            window = new int[windowFrames];
        }
        window[windowPos] = level;
        windowPos = (windowPos + 1) % windowFrames;
        if (windowSize < windowFrames) {
            windowSize++;
        } else {
            windowFilled = true;
        }
        int floor = Integer.MAX_VALUE;
        for (int i = 0; i < windowSize; i++) {
            floor = Math.min(floor, window[i]);
        }
        if (totalMs <= SEED_MS) {
            floor = Math.min(floor, SEED_FLOOR_LEVEL);
        }
        long adaptive = (long) floor + MARGIN_LEVELS;
        int lowest = Math.min(MIN_SPEECH_LEVEL, speechLevel);
        int cap = windowFilled
                ? Math.max(speechLevel, Math.min(MAX_SPEECH_LEVEL, floor + NOISY_ROOM_MARGIN_LEVELS))
                : speechLevel;
        return (int) Math.max(lowest, Math.min(cap, adaptive));
    }
}
