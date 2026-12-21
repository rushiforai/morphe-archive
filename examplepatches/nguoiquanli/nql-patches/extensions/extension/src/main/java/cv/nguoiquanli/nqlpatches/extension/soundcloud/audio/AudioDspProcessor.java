package cv.nguoiquanli.nqlpatches.extension.soundcloud.audio;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Core audio-thread DSP pipeline instance bound to a Media3 DefaultAudioSink.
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

    private final SilenceSkipperGate silenceGate = new SilenceSkipperGate();
    private final LoudnessNormalizerStage loudnessStage = new LoudnessNormalizerStage();
    private final EqualizerAndToneStage eqStage = new EqualizerAndToneStage();
    private final EnhancementChainStage enhancementStage = new EnhancementChainStage();
    private final StereoAndReverbStage stereoReverbStage = new StereoAndReverbStage();
    private final CompressorAndLimiterStage compLimStage = new CompressorAndLimiterStage();
    private final DspStage[] stages = {
            loudnessStage, eqStage, enhancementStage, stereoReverbStage, compLimStage
    };
    private final CubicResampler resampler = new CubicResampler();

    private boolean configuredActive;
    private int inSampleRate = 44100;
    private int outSampleRate = 44100;
    private int channels = 2;
    private int encoding = PCM_16BIT;
    private boolean inputEnded;

    private double[] workBuf = new double[0];
    private double[] dryBuf = new double[0];
    private double[] resampledBuf = new double[0];
    private ByteBuffer outBuffer = ByteBuffer.allocateDirect(0).order(ByteOrder.nativeOrder());
    private ByteBuffer pendingOutput = outBuffer;

    private final SmoothRamp abWetMix = new SmoothRamp(1.0);
    private boolean lastAbBypass;

    private volatile int deckMode = DECK_NORMAL;
    private volatile long deckFadeTotalSamples;
    private long deckFadeProgressSamples;
    private boolean deckFadeStartedOnAudio;

    public AudioDspProcessor() {
        synchronized (REG_LOCK) {
            ACTIVE_INSTANCES.add(this);
            lastCreated = this;
        }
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

    public static void startFadeInOnAllExcept(AudioDspProcessor fadingOutDsp, long fadeMs) {
        synchronized (REG_LOCK) {
            for (AudioDspProcessor p : ACTIVE_INSTANCES) {
                if (p != fadingOutDsp && p.deckMode != DECK_FADE_OUT) {
                    p.configureFadeIn(fadeMs);
                }
            }
        }
    }

    public static int getActiveInputSampleRate() {
        synchronized (REG_LOCK) {
            for (int i = ACTIVE_INSTANCES.size() - 1; i >= 0; i--) {
                AudioDspProcessor p = ACTIVE_INSTANCES.get(i);
                if (p.deckMode != DECK_FADE_OUT && p.configuredActive) {
                    return p.inSampleRate;
                }
            }
            return ACTIVE_INSTANCES.isEmpty() ? 0 : ACTIVE_INSTANCES.get(ACTIVE_INSTANCES.size() - 1).inSampleRate;
        }
    }

    public void configureFadeIn(long fadeMs) {
        deckFadeTotalSamples = Math.max(1L, (fadeMs * Math.max(8000, outSampleRate)) / 1000L);
        deckFadeProgressSamples = 0L;
        deckFadeStartedOnAudio = false;
        deckMode = DECK_FADE_IN;
    }

    public void configureFadeOut(long fadeMs) {
        deckFadeTotalSamples = Math.max(1L, (fadeMs * Math.max(8000, outSampleRate)) / 1000L);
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

    public void configure(int sr, int ch, int enc) {
        configuredActive = sr > 0 && ch > 0 && (enc == PCM_16BIT || enc == PCM_FLOAT);
        if (!configuredActive) return;

        this.inSampleRate = sr;
        this.channels = ch;
        this.encoding = enc;

        AudioSettingsSnapshot params = AudioProfileStore.getActiveSettings();
        int desiredOut = params.targetSampleRate;
        if (desiredOut > 0 && desiredOut != sr
                && CubicResampler.isRateSupported(PlaybackBridge.getAppContext(), desiredOut, ch, enc)) {
            this.outSampleRate = desiredOut;
        } else {
            this.outSampleRate = sr;
        }

        silenceGate.configure(sr);
        for (DspStage s : stages) {
            s.configure(sr, ch);
        }
        resampler.configure(sr, outSampleRate, ch);
        abWetMix.snap(AudioProfileStore.isAbBypass() ? 0.0 : 1.0);
        lastAbBypass = AudioProfileStore.isAbBypass();
        inputEnded = false;
        pendingOutput = getEmptyDirectBuffer();

        if (deckMode == DECK_FADE_IN && deckFadeProgressSamples == 0L) {
            long prevSamples = deckFadeTotalSamples;
            if (prevSamples > 0L) {
                deckFadeTotalSamples = Math.max(1L, Math.round(prevSamples * (outSampleRate / 44100.0)));
            }
        }
    }

    public boolean isConfiguredActive() {
        return configuredActive;
    }

    public int getOutSampleRate() {
        return outSampleRate;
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

        boolean isFloat = encoding == PCM_FLOAT;
        int sampleBytes = isFloat ? 4 : 2;
        int frameBytes = sampleBytes * channels;
        int frames = remaining / frameBytes;
        if (frames <= 0) return;

        AudioSettingsSnapshot params = AudioProfileStore.getActiveSettings();
        boolean abBypass = AudioProfileStore.isAbBypass();
        if (abBypass != lastAbBypass) {
            lastAbBypass = abBypass;
            int abGlideFrames = Math.max(1, (int) Math.round(0.008 * inSampleRate));
            abWetMix.glideTo(abBypass ? 0.0 : 1.0, abGlideFrames);
        }

        int dMode = deckMode;
        boolean needResample = outSampleRate != inSampleRate;
        boolean fastBypass = !needResample
                && dMode == DECK_NORMAL
                && abBypass && !abWetMix.isGliding()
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

        int totalSamples = frames * channels;
        if (workBuf.length < totalSamples) {
            workBuf = new double[totalSamples];
            dryBuf = new double[totalSamples];
        }

        if (isFloat) {
            for (int i = 0; i < totalSamples; i++) {
                double v = input.getFloat();
                workBuf[i] = v;
                dryBuf[i] = v;
            }
        } else {
            for (int i = 0; i < totalSamples; i++) {
                double v = input.getShort() / 32768.0;
                workBuf[i] = v;
                dryBuf[i] = v;
            }
        }

        // Conservative pre-DSP Silence Skipper (skip dead air <-58 dBFS, >1.2s; never cuts outgoing crossfade deck)
        if (params.skipSilenceEnabled && !abBypass && dMode != DECK_FADE_OUT) {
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

        double[] finalBuf = workBuf;
        int finalFrames = frames;
        if (needResample) {
            int maxOut = resampler.estimateMaxOutFrames(frames);
            int neededOutSamples = maxOut * channels;
            if (resampledBuf.length < neededOutSamples) {
                resampledBuf = new double[neededOutSamples];
            }
            finalFrames = resampler.process(workBuf, frames, resampledBuf);
            finalBuf = resampledBuf;
        }

        if (finalFrames <= 0) {
            pendingOutput = getEmptyDirectBuffer();
            return;
        }

        if (dMode != DECK_NORMAL) {
            long totalFade = Math.max(1L, deckFadeTotalSamples);
            if (dMode == DECK_FADE_IN && !deckFadeStartedOnAudio) {
                boolean nonSilent = false;
                for (int i = 0; i < finalFrames * channels; i++) {
                    if (Math.abs(finalBuf[i]) > 1e-4) {
                        nonSilent = true;
                        break;
                    }
                }
                if (nonSilent) {
                    deckFadeStartedOnAudio = true;
                }
            }

            for (int f = 0; f < finalFrames; f++) {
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
                    finalBuf[base + c] *= gain;
                }
                if (deckMode == DECK_NORMAL) {
                    break;
                }
            }
        }

        if (dMode != DECK_FADE_OUT) {
            FftSpectrumTap.feed(finalBuf, finalFrames, channels, outSampleRate);
        }

        int outBytes = finalFrames * frameBytes;
        ensureOutCapacity(outBytes);
        outBuffer.clear();

        int finalSamples = finalFrames * channels;
        if (isFloat) {
            for (int i = 0; i < finalSamples; i++) {
                double v = Math.max(-1.0, Math.min(1.0, finalBuf[i]));
                outBuffer.putFloat((float) v);
            }
        } else {
            for (int i = 0; i < finalSamples; i++) {
                double clamped = Math.max(-1.0, Math.min(32767.0 / 32768.0, finalBuf[i]));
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
        silenceGate.reset();
        for (DspStage s : stages) {
            s.reset();
        }
        resampler.reset();
    }

    public void reset() {
        flush();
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