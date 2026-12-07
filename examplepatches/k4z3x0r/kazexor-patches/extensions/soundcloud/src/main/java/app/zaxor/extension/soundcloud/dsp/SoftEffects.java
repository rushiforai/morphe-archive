// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/dsp/SoftEffects.java
// Java / Pure JVM DSP / Full software sound shaping pipeline:
// Preamp, Bass Shelf, 10-Band EQ, Schroeder Reverb, Stereo Balance/Mono/Width, ITU-R BS.1770 Normalizer & Safe Peak Limiter
// Portions derived from Allvoid/arsound (GPL-3.0).

package app.zaxor.extension.soundcloud.dsp;

import java.nio.ByteBuffer;
import java.util.Arrays;

public final class SoftEffects {
    public static final int ENCODING_PCM_16BIT = 2;
    public static final int ENCODING_PCM_FLOAT = 4;
    public static final float CEILING = 0.97f;
    private static final double RELEASE_MS = 120.0;
    static final double GLIDE_MS = 20.0;
    private static final double FLAT_RELEASE_MS = GLIDE_MS / 4.0;
    private static final double LIMITER_RELEASED = 0.998;
    private static final double BAND_OCTAVES = 1.0;
    private static final float[] REVERB_FEEDBACK = {0f, 0.78f, 0.85f, 0.91f};
    private static final float[] REVERB_WET = {0f, 0.25f, 0.40f, 0.55f};
    private static final int BASS = 0;
    private static final int BAND0 = 1;
    private static final int FILTERS = EffectParams.BANDS + BAND0;

    private volatile EffectParams params = EffectParams.NONE;
    private EffectParams applied;
    private volatile int sampleRate;
    private volatile int channels;
    private volatile int encoding;
    private final Biquad[] filters = new Biquad[FILTERS];
    private final boolean[] filterOn = new boolean[FILTERS];
    private final boolean[] filterLeaving = new boolean[FILTERS];
    private final Biquad designer = new Biquad();
    private final SoftReverb reverb = new SoftReverb();
    private final LoudnessNormalizer normalizer = new LoudnessNormalizer();
    private volatile int trackGeneration;
    private int appliedTrackGeneration;
    private final Ramp preamp = new Ramp(1.0);
    private final Ramp wet = new Ramp(0.0);
    private final Ramp feedback = new Ramp(0.0);
    private final Ramp leftGain = new Ramp(1.0);
    private final Ramp rightGain = new Ramp(1.0);
    private final Ramp widthRamp = new Ramp(1.0);
    private final Ramp ceilingRamp = new Ramp(CEILING);
    private boolean reverbOn;
    private boolean reverbLeaving;
    private boolean gliding;
    private int glideFrames;
    private volatile double limiterGain = 1.0;
    private double[] frameBuffer = new double[0];
    private double releasePerSample;
    private double flatReleasePerSample;

    public SoftEffects() {
        for (int i = 0; i < filters.length; i++) {
            filters[i] = new Biquad();
        }
    }

    public static boolean supports(int encoding) {
        return encoding == ENCODING_PCM_16BIT || encoding == ENCODING_PCM_FLOAT;
    }

    public void setParams(EffectParams params) {
        this.params = params == null ? EffectParams.NONE : params;
    }

    public void onNewTrack() {
        trackGeneration++;
    }

    public int getSampleRate() {
        return sampleRate;
    }

    public int getChannels() {
        return channels;
    }

    public int getEncoding() {
        return encoding;
    }

    public double getLimiterGain() {
        return limiterGain;
    }

    public void configure(int sampleRate, int channels, int encoding) {
        this.sampleRate = sampleRate;
        this.channels = channels;
        this.encoding = encoding;
        for (Biquad filter : filters) filter.setChannels(channels);
        reverb.configure(sampleRate, channels);
        normalizer.configure(sampleRate, channels);
        appliedTrackGeneration = trackGeneration;
        releasePerSample = 1.0 - Math.exp(-1.0 / (RELEASE_MS / 1000.0 * sampleRate));
        flatReleasePerSample = 1.0 - Math.exp(-1.0 / (FLAT_RELEASE_MS / 1000.0 * sampleRate));
        glideFrames = Math.max(1, (int) Math.round(GLIDE_MS / 1000.0 * sampleRate));
        limiterGain = 1.0;
        Arrays.fill(filterOn, false);
        Arrays.fill(filterLeaving, false);
        reverbOn = false;
        reverbLeaving = false;
        gliding = false;
        preamp.snap(1.0);
        wet.snap(0.0);
        feedback.snap(0.0);
        leftGain.snap(1.0);
        rightGain.snap(1.0);
        widthRamp.snap(1.0);
        ceilingRamp.snap(CEILING);
        applied = null;
    }

    public void flush() {
        for (Biquad filter : filters) filter.clear();
        reverb.clear();
        normalizer.flush();
        limiterGain = 1.0;
    }

    private void refresh() {
        EffectParams now = params;
        if (now == applied) return;
        EffectParams before = applied;
        int frames = before == null ? 0 : glideFrames;
        applied = now;
        if (before == null || before.bassDb != now.bassDb) {
            retune(BASS, now.bassDb, frames);
        }
        for (int i = 0; i < EffectParams.BANDS; i++) {
            if (before == null || before.bandDb[i] != now.bandDb[i]) {
                retune(BAND0 + i, now.bandDb[i], frames);
            }
        }
        if (before == null || before.preampDb != now.preampDb) {
            preamp.glideTo(Math.pow(10.0, now.preampDb / 20.0), frames);
        }
        if (before == null || before.reverb != now.reverb) {
            retuneReverb(now.reverb, frames);
        }
        if (before == null || before.balance != now.balance) {
            // Equal-attenuation balance law: keeps center at 1.0/1.0 and smoothly attenuates opposite side
            double targetL = now.balance > 0f ? Math.max(0.0, 1.0 - now.balance) : 1.0;
            double targetR = now.balance < 0f ? Math.max(0.0, 1.0 + now.balance) : 1.0;
            leftGain.glideTo(targetL, frames);
            rightGain.glideTo(targetR, frames);
        }
        if (before == null || before.stereoWidth != now.stereoWidth) {
            widthRamp.glideTo(now.stereoWidth, frames);
        }
        if (before == null || before.safeCeilingDb != now.safeCeilingDb) {
            double ceil = CEILING * Math.pow(10.0, now.safeCeilingDb / 20.0);
            ceilingRamp.glideTo(Math.max(0.15, Math.min(CEILING, ceil)), frames);
        }
        if (frames > 0) gliding = true;
    }

    private boolean design(Biquad into, int index, float db) {
        if (index == BASS) return into.lowShelf(EffectParams.BASS_CORNER_HZ, db, sampleRate);
        int band = index - BAND0;
        return into.peaking(applied.hz(band), db, BAND_OCTAVES, sampleRate);
    }

    private void retune(int index, float db, int frames) {
        if (!design(designer, index, db)) {
            filterOn[index] = false;
            filterLeaving[index] = false;
            return;
        }
        Biquad filter = filters[index];
        if (db == 0f) {
            if (!filterOn[index]) return;
            filterLeaving[index] = true;
        } else {
            if (!filterOn[index]) {
                design(filter, index, 0f);
                filter.clear();
                filterOn[index] = true;
            }
            filterLeaving[index] = false;
        }
        filter.glideTo(designer, frames);
    }

    private void retuneReverb(int level, int frames) {
        if (level > 0) {
            int index = Math.min(3, level);
            if (!reverbOn) {
                reverb.clear();
                wet.snap(0.0);
                feedback.snap(REVERB_FEEDBACK[index]);
                reverbOn = true;
            }
            reverbLeaving = false;
            feedback.glideTo(REVERB_FEEDBACK[index], frames);
            wet.glideTo(REVERB_WET[index], frames);
            reverb.setFeedback((float) feedback.value());
        } else if (reverbOn) {
            reverbLeaving = true;
            wet.glideTo(0.0, frames);
        }
    }

    private void retireSettled() {
        for (int i = 0; i < FILTERS; i++) {
            if (filterLeaving[i] && !filters[i].isGliding() && filters[i].isQuiet()) {
                filterOn[i] = false;
                filterLeaving[i] = false;
            }
        }
        if (reverbLeaving && !wet.isGliding()) {
            reverbOn = false;
            reverbLeaving = false;
        }
    }

    private boolean isChainIdle() {
        for (boolean on : filterOn) if (on) return false;
        return !reverbOn
                && !preamp.isGliding() && preamp.value() == 1.0
                && !leftGain.isGliding() && leftGain.value() == 1.0
                && !rightGain.isGliding() && rightGain.value() == 1.0
                && !widthRamp.isGliding() && Math.abs(widthRamp.value() - 1.0) < 0.001
                && !ceilingRamp.isGliding() && Math.abs(ceilingRamp.value() - CEILING) < 0.001
                && normalizer.isBypassSettled();
    }

    private void stepGlides() {
        boolean any = false;
        for (int i = 0; i < FILTERS; i++) {
            if (!filterOn[i]) continue;
            filters[i].advance();
            any |= filters[i].isGliding();
        }
        preamp.next();
        wet.next();
        leftGain.next();
        rightGain.next();
        widthRamp.next();
        ceilingRamp.next();
        if (feedback.isGliding()) reverb.setFeedback((float) feedback.next());
        gliding = any
                || preamp.isGliding()
                || wet.isGliding()
                || feedback.isGliding()
                || leftGain.isGliding()
                || rightGain.isGliding()
                || widthRamp.isGliding()
                || ceilingRamp.isGliding();
    }

    public boolean process(ByteBuffer input, ByteBuffer output) {
        retireSettled();
        refresh();
        int gen = trackGeneration;
        if (gen != appliedTrackGeneration) {
            appliedTrackGeneration = gen;
            normalizer.onNewTrack();
        }
        boolean flat = applied.isNeutral() && isChainIdle();
        if (flat && limiterGain >= LIMITER_RELEASED) {
            output.put(input);
            return false;
        }
        boolean clamp = !flat;
        double release = applied.isNeutral() ? flatReleasePerSample : releasePerSample;
        boolean runNormalizer = applied.loudnessNormalization || !normalizer.isBypassSettled();
        boolean mono = applied.monoDownmix;
        boolean isFloat = encoding == ENCODING_PCM_FLOAT;
        int sampleBytes = isFloat ? 4 : 2;
        int frames = input.remaining() / (sampleBytes * channels);
        if (frameBuffer.length != channels) frameBuffer = new double[channels];
        for (int frame = 0; frame < frames; frame++) {
            if (gliding) stepGlides();
            double peak = 0;
            for (int ch = 0; ch < channels; ch++) {
                double x = isFloat ? input.getFloat() : input.getShort() / 32768.0;
                double y = shape(ch, x);
                frameBuffer[ch] = y;
                peak = Math.max(peak, Math.abs(y));
            }
            if (channels == 2) {
                if (mono) {
                    double mid = 0.5 * (frameBuffer[0] + frameBuffer[1]);
                    frameBuffer[0] = mid;
                    frameBuffer[1] = mid;
                } else {
                    double w = widthRamp.value();
                    if (Math.abs(w - 1.0) > 0.002) {
                        double mid = 0.5 * (frameBuffer[0] + frameBuffer[1]);
                        double side = 0.5 * (frameBuffer[0] - frameBuffer[1]) * w;
                        frameBuffer[0] = mid + side;
                        frameBuffer[1] = mid - side;
                    }
                }
                double lg = leftGain.value();
                double rg = rightGain.value();
                if (lg != 1.0 || rg != 1.0) {
                    frameBuffer[0] *= lg;
                    frameBuffer[1] *= rg;
                }
                peak = Math.max(Math.abs(frameBuffer[0]), Math.abs(frameBuffer[1]));
            }
            if (runNormalizer) {
                double normGain = normalizer.nextGain(frameBuffer, applied.loudnessNormalization);
                peak = 0;
                for (int ch = 0; ch < channels; ch++) {
                    double y = frameBuffer[ch] * normGain;
                    frameBuffer[ch] = y;
                    peak = Math.max(peak, Math.abs(y));
                }
            }
            double gain = limitGain(peak, clamp, release, ceilingRamp.value());
            for (int ch = 0; ch < channels; ch++) {
                double y = frameBuffer[ch] * gain;
                if (isFloat) output.putFloat((float) y);
                else output.putShort((short) Math.round(Math.max(-1.0, Math.min(32767.0 / 32768.0, y)) * 32768.0));
            }
        }
        output.put(input);
        return true;
    }

    private double shape(int channel, double sample) {
        double x = sample * preamp.value();
        for (int i = 0; i < FILTERS; i++) {
            if (filterOn[i]) x = filters[i].process(channel, x);
        }
        if (reverbOn) {
            x += wet.value() * reverb.process(channel, (float) x);
        }
        return x;
    }

    private double limitGain(double peak, boolean clamp, double release, double ceiling) {
        double released = limiterGain + (1.0 - limiterGain) * release;
        limiterGain = clamp && peak * released > ceiling ? ceiling / peak : released;
        return limiterGain;
    }
}
