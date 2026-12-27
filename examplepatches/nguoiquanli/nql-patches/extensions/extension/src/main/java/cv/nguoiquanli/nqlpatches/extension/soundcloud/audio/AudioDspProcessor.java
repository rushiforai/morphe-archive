package cv.nguoiquanli.nqlpatches.extension.soundcloud.audio;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Core audio-thread DSP pipeline instance bound to a Media3 DefaultAudioSink.
 * Live resampling has been removed; also supports standalone offline export using the exact same stages.
 */
public final class AudioDspProcessor {

    public static final int DECK_NORMAL = 0;
    public static final int DECK_FADE_IN = 1;
    public static final int DECK_FADE_OUT = 2;

    private static final int PCM_16BIT = 2;
    private static final int PCM_FLOAT = 4;

    private static final Object REG_LOCK = new Object();
    private static final List<AudioDspProcessor> ACTIVE_INSTANCES = new ArrayList<>();
    private static AudioDspProcessor lastCreated;
    private static volatile AudioDspProcessor lastActiveNormalDsp;
    private static volatile int lastObservedSampleRate = 44100;
    private static volatile int lastObservedChannels = 2;

    private final SilenceSkipperGate silenceGate = new SilenceSkipperGate();
    private final LoudnessNormalizerStage loudnessStage = new LoudnessNormalizerStage();
    private final EqualizerAndToneStage eqStage = new EqualizerAndToneStage();
    private final EnhancementChainStage enhancementStage = new EnhancementChainStage();
    private final StereoAndReverbStage stereoReverbStage = new StereoAndReverbStage();
    private final CompressorAndLimiterStage compLimStage = new CompressorAndLimiterStage();
    private final DspStage[] stages = {
            loudnessStage, eqStage, enhancementStage, stereoReverbStage, compLimStage
    };

    private boolean configuredActive;
    private int sampleRate = 44100;
    private int channels = 2;
    private int encoding = PCM_16BIT;
    private boolean inputEnded;

    private double[] workBuf = new double[0];
    private double[] dryBuf = new double[0];
    private ByteBuffer outBuffer = ByteBuffer.allocateDirect(0).order(ByteOrder.nativeOrder());
    private ByteBuffer pendingOutput = outBuffer;

    private final SmoothRamp abWetMix = new SmoothRamp(1.0);
    private boolean lastAbBypass;

    // 2.5 ms cosine ramp after flush()/configure() to suppress seek/loop pops.
    private int resumeRampFrames = 110;
    private int resumeRampPos = 110;

    private volatile int deckMode = DECK_NORMAL;
    private volatile long deckFadeMs;
    private volatile long deckFadeTotalSamples;
    private long deckFadeProgressSamples;
    private boolean deckFadeStartedOnAudio;

    public AudioDspProcessor() {
        synchronized (REG_LOCK) {
            ACTIVE_INSTANCES.add(this);
            lastCreated = this;
        }
    }

    /** Creates an isolated offline instance not registered in live ACTIVE_INSTANCES. */
    static AudioDspProcessor createOfflineInstance(int sr, int ch) {
        AudioDspProcessor p = new AudioDspProcessor(true);
        p.configureOffline(sr, ch);
        return p;
    }

    private AudioDspProcessor(boolean offline) {
        // Not registered in ACTIVE_INSTANCES.
    }

    public static AudioDspProcessor takeLastCreated() {
        synchronized (REG_LOCK) {
            AudioDspProcessor p = lastCreated;
            lastCreated = null;
            return p;
        }
    }

    public static void clearLastCreatedMarker() {
        synchronized (REG_LOCK) {
            lastCreated = null;
        }
    }

    public static AudioDspProcessor getLastActiveNormalDsp() {
        AudioDspProcessor p = lastActiveNormalDsp;
        if (p != null && p.deckMode != DECK_FADE_OUT) {
            return p;
        }
        synchronized (REG_LOCK) {
            for (int i = ACTIVE_INSTANCES.size() - 1; i >= 0; i--) {
                AudioDspProcessor cand = ACTIVE_INSTANCES.get(i);
                if (cand.deckMode != DECK_FADE_OUT && cand.configuredActive) {
                    return cand;
                }
            }
        }
        return null;
    }

    public static void notifyNewTrackAll() {
        synchronized (REG_LOCK) {
            for (Iterator<AudioDspProcessor> it = ACTIVE_INSTANCES.iterator(); it.hasNext(); ) {
                AudioDspProcessor p = it.next();
                if (p.deckMode != DECK_FADE_OUT) {
                    p.onNewTrackInternal();
                }
            }
        }
    }

    public static void startFadeInOnAllExcept(AudioDspProcessor fadingOutDsp, long fadeMs, boolean copyLoudness) {
        synchronized (REG_LOCK) {
            for (AudioDspProcessor p : ACTIVE_INSTANCES) {
                if (p != fadingOutDsp && p.deckMode != DECK_FADE_OUT) {
                    if (copyLoudness && fadingOutDsp != null) {
                        p.copyLoudnessStateFrom(fadingOutDsp);
                    }
                    p.configureFadeIn(fadeMs);
                }
            }
        }
    }

    public static void clearFadeInAllExcept(AudioDspProcessor fadingOutDsp) {
        synchronized (REG_LOCK) {
            for (AudioDspProcessor p : ACTIVE_INSTANCES) {
                if (p != fadingOutDsp && p.deckMode == DECK_FADE_IN) {
                    p.clearDeckFade();
                }
            }
        }
    }

    public static int getActiveInputSampleRate() {
        return lastObservedSampleRate;
    }

    public static int getActiveInputChannels() {
        return lastObservedChannels;
    }

    public void copyLoudnessStateFrom(AudioDspProcessor other) {
        if (other != null && other != this) {
            this.loudnessStage.copyStateFrom(other.loudnessStage);
        }
    }

    public void configureFadeIn(long fadeMs) {
        deckFadeMs = Math.max(1L, fadeMs);
        deckFadeTotalSamples = Math.max(1L, (deckFadeMs * Math.max(8000, sampleRate)) / 1000L);
        deckFadeProgressSamples = 0L;
        deckFadeStartedOnAudio = false;
        deckMode = DECK_FADE_IN;
    }

    public void configureFadeOut(long fadeMs) {
        deckFadeMs = Math.max(1L, fadeMs);
        deckFadeTotalSamples = Math.max(1L, (deckFadeMs * Math.max(8000, sampleRate)) / 1000L);
        deckFadeProgressSamples = 0L;
        deckFadeStartedOnAudio = true;
        deckMode = DECK_FADE_OUT;
    }

    public void clearDeckFade() {
        deckMode = DECK_NORMAL;
        deckFadeProgressSamples = 0L;
    }

    private void onNewTrackInternal() {
        silenceGate.reset();
        for (DspStage s : stages) {
            s.onNewTrack();
        }
    }

    private void configureOffline(int sr, int ch) {
        this.sampleRate = Math.max(8000, sr);
        this.channels = Math.max(1, ch);
        this.encoding = PCM_FLOAT;
        this.configuredActive = true;
        this.resumeRampFrames = 0;
        this.resumeRampPos = 0;
        silenceGate.configure(this.sampleRate);
        for (DspStage s : stages) {
            s.configure(this.sampleRate, this.channels);
        }
    }

    /**
     * Runs the exact live DSP chain on double[] interleaved PCM in-place (for offline export).
     * Returns kept frame count (may be smaller than {@code frames} when Skip Silence is active).
     */
    int processOffline(double[] interleaved, int frames, int ch, AudioSettingsSnapshot params) {
        if (frames <= 0 || params == null) return 0;
        int totalSamples = frames * ch;
        if (params.skipSilenceEnabled) {
            if (dryBuf.length < totalSamples) {
                dryBuf = new double[totalSamples];
            }
            System.arraycopy(interleaved, 0, dryBuf, 0, totalSamples);
            frames = silenceGate.process(interleaved, dryBuf, frames, ch);
            if (frames <= 0) return 0;
        }
        if (!params.isAudioDspNeutral()) {
            for (DspStage stage : stages) {
                stage.process(interleaved, frames, ch, params);
            }
        }
        return frames;
    }

    public void configure(int sr, int ch, int enc) {
        configuredActive = sr > 0 && ch > 0 && (enc == PCM_16BIT || enc == PCM_FLOAT);
        if (!configuredActive) return;

        synchronized (REG_LOCK) {
            if (!ACTIVE_INSTANCES.contains(this)) {
                ACTIVE_INSTANCES.add(this);
            }
        }

        this.sampleRate = sr;
        this.channels = ch;
        this.encoding = enc;
        lastObservedSampleRate = sr;
        lastObservedChannels = ch;

        this.resumeRampFrames = Math.max(16, (int) Math.round(0.0025 * sr));
        this.resumeRampPos = 0;

        silenceGate.configure(sr);
        for (DspStage s : stages) {
            s.configure(sr, ch);
        }
        abWetMix.snap(AudioProfileStore.isAbBypass() ? 0.0 : 1.0);
        lastAbBypass = AudioProfileStore.isAbBypass();
        inputEnded = false;
        pendingOutput = getEmptyDirectBuffer();

        if (deckMode == DECK_FADE_IN && deckFadeProgressSamples == 0L && deckFadeMs > 0L) {
            deckFadeTotalSamples = Math.max(1L, (deckFadeMs * Math.max(8000, sampleRate)) / 1000L);
        }
    }

    public boolean isConfiguredActive() {
        return configuredActive;
    }

    public int getOutSampleRate() {
        return sampleRate;
    }

    public int getOutChannels() {
        return channels;
    }

    public int getOutEncoding() {
        return encoding;
    }

    public boolean isActive() {
        return configuredActive;
    }

    public void queueInput(ByteBuffer input) {
        if (!configuredActive || input == null) return;
        int remaining = input.remaining();
        if (remaining <= 0) return;

        if (input.order() != ByteOrder.nativeOrder()) {
            input.order(ByteOrder.nativeOrder());
        }

        boolean isFloat = encoding == PCM_FLOAT;
        int sampleBytes = isFloat ? 4 : 2;
        int frameBytes = sampleBytes * channels;
        int frames = remaining / frameBytes;
        if (frames <= 0) return;

        AudioSettingsSnapshot params = AudioProfileStore.getActiveSettings();
        boolean abBypass = AudioProfileStore.isAbBypass();
        if (abBypass != lastAbBypass) {
            lastAbBypass = abBypass;
            int abGlideFrames = Math.max(1, (int) Math.round(0.008 * sampleRate));
            abWetMix.glideTo(abBypass ? 0.0 : 1.0, abGlideFrames);
        }

        int dMode = deckMode;
        if (dMode != DECK_FADE_OUT) {
            lastActiveNormalDsp = this;
        }

        boolean bypassDsp = (abBypass && !abWetMix.isGliding()) || params.isAudioDspNeutral();
        boolean fastBypass = dMode == DECK_NORMAL
                && resumeRampPos >= resumeRampFrames
                && bypassDsp
                && !FftSpectrumTap.isVisualizerVisible();

        if (fastBypass) {
            ensureOutCapacity(remaining);
            outBuffer.clear();
            int oldLimit = input.limit();
            input.limit(input.position() + frames * frameBytes);
            outBuffer.put(input);
            input.limit(oldLimit);
            outBuffer.flip();
            pendingOutput = outBuffer;
            return;
        }

        boolean skipSilence = params.skipSilenceEnabled && !abBypass && dMode != DECK_FADE_OUT;
        boolean needDry = skipSilence || abBypass || abWetMix.isGliding();

        int totalSamples = frames * channels;
        if (workBuf.length < totalSamples) {
            workBuf = new double[totalSamples];
        }
        if (needDry && dryBuf.length < totalSamples) {
            dryBuf = new double[totalSamples];
        }

        if (isFloat) {
            if (needDry) {
                for (int i = 0; i < totalSamples; i++) {
                    double v = input.getFloat();
                    workBuf[i] = v;
                    dryBuf[i] = v;
                }
            } else {
                for (int i = 0; i < totalSamples; i++) {
                    workBuf[i] = input.getFloat();
                }
            }
        } else {
            if (needDry) {
                for (int i = 0; i < totalSamples; i++) {
                    double v = input.getShort() / 32768.0;
                    workBuf[i] = v;
                    dryBuf[i] = v;
                }
            } else {
                for (int i = 0; i < totalSamples; i++) {
                    workBuf[i] = input.getShort() / 32768.0;
                }
            }
        }

        if (skipSilence) {
            frames = silenceGate.process(workBuf, dryBuf, frames, channels);
            if (frames <= 0) {
                pendingOutput = getEmptyDirectBuffer();
                return;
            }
        } else {
            silenceGate.reset();
        }

        if (!abBypass || abWetMix.isGliding()) {
            for (DspStage stage : stages) {
                stage.process(workBuf, frames, channels, params);
            }
        }

        if (abBypass || abWetMix.isGliding()) {
            for (int f = 0; f < frames; f++) {
                double w = abWetMix.next();
                int base = f * channels;
                for (int c = 0; c < channels; c++) {
                    double d = dryBuf[base + c];
                    workBuf[base + c] = d + w * (workBuf[base + c] - d);
                }
            }
        }

        if (dMode != DECK_NORMAL) {
            long totalFade = Math.max(1L, deckFadeTotalSamples);
            if (dMode == DECK_FADE_IN && !deckFadeStartedOnAudio) {
                boolean nonSilent = false;
                for (int i = 0; i < frames * channels; i++) {
                    if (Math.abs(workBuf[i]) > 1e-4) {
                        nonSilent = true;
                        break;
                    }
                }
                if (nonSilent) {
                    deckFadeStartedOnAudio = true;
                }
            }

            for (int f = 0; f < frames; f++) {
                double gain;
                if (dMode == DECK_FADE_IN) {
                    if (!deckFadeStartedOnAudio) {
                        gain = 0.0;
                    } else {
                        double t = Math.min(1.0, (double) deckFadeProgressSamples / totalFade);
                        gain = Math.sin(t * (Math.PI * 0.5));
                        deckFadeProgressSamples++;
                        if (deckFadeProgressSamples >= totalFade) {
                            deckMode = DECK_NORMAL;
                        }
                    }
                } else {
                    double t = Math.min(1.0, (double) deckFadeProgressSamples / totalFade);
                    gain = Math.cos(t * (Math.PI * 0.5));
                    deckFadeProgressSamples++;
                }

                int base = f * channels;
                for (int c = 0; c < channels; c++) {
                    workBuf[base + c] *= gain;
                }
                if (deckMode == DECK_NORMAL) {
                    break;
                }
            }
        } else if (resumeRampPos < resumeRampFrames) {
            for (int f = 0; f < frames && resumeRampPos < resumeRampFrames; f++) {
                resumeRampPos++;
                double g = 0.5 - 0.5 * Math.cos((Math.PI * resumeRampPos) / resumeRampFrames);
                int base = f * channels;
                for (int c = 0; c < channels; c++) {
                    workBuf[base + c] *= g;
                }
            }
        }

        if (dMode != DECK_FADE_OUT) {
            FftSpectrumTap.feed(workBuf, frames, channels, sampleRate);
        }

        int outBytes = frames * frameBytes;
        ensureOutCapacity(outBytes);
        outBuffer.clear();

        int finalSamples = frames * channels;
        if (isFloat) {
            for (int i = 0; i < finalSamples; i++) {
                double v = Math.max(-1.0, Math.min(1.0, workBuf[i]));
                outBuffer.putFloat((float) v);
            }
        } else {
            for (int i = 0; i < finalSamples; i++) {
                double clamped = Math.max(-1.0, Math.min(32767.0 / 32768.0, workBuf[i]));
                outBuffer.putShort((short) Math.round(clamped * 32768.0));
            }
        }
        outBuffer.flip();
        pendingOutput = outBuffer;
    }

    public ByteBuffer getOutput() {
        ByteBuffer ret = pendingOutput;
        pendingOutput = getEmptyDirectBuffer();
        return ret;
    }

    public void queueEndOfStream() {
        inputEnded = true;
    }

    public boolean isEnded() {
        return inputEnded && (pendingOutput == null || !pendingOutput.hasRemaining());
    }

    public void flush() {
        pendingOutput = getEmptyDirectBuffer();
        inputEnded = false;
        resumeRampPos = 0;
        silenceGate.reset();
        for (DspStage s : stages) {
            s.onSeekFlush();
        }
    }

    public void reset() {
        pendingOutput = getEmptyDirectBuffer();
        inputEnded = false;
        resumeRampPos = 0;
        silenceGate.reset();
        for (DspStage s : stages) {
            s.reset();
        }
        configuredActive = false;
        synchronized (REG_LOCK) {
            ACTIVE_INSTANCES.remove(this);
        }
    }

    private void ensureOutCapacity(int bytes) {
        if (outBuffer.capacity() < bytes) {
            outBuffer = ByteBuffer.allocateDirect(bytes).order(ByteOrder.nativeOrder());
        }
    }

    private static ByteBuffer getEmptyDirectBuffer() {
        ByteBuffer empty = PlaybackBridge.getEmptyByteBuffer();
        return empty != null ? empty : ByteBuffer.allocateDirect(0).order(ByteOrder.nativeOrder());
    }
}
