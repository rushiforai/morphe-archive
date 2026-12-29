package dev.materialtidal.extension.tidal.smartdj;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/**
 * Pure-Java real-time stereo PCM DSP chain for Smart DJ AutoMix.
 *
 * <p>Performs zero steady-state allocations (per-deck reusable output buffer & delay line).
 * Supports {@code PCM_16BIT}, {@code PCM_FLOAT}, {@code PCM_24BIT}, and {@code PCM_32BIT}
 * mono/stereo streams. Non-PCM or multichannel (e.g. Dolby Atmos 5.1) buffers pass through untouched.
 */
@SuppressWarnings("unused")
public final class SmartDjDspProcessor {

    public static final int ENCODING_PCM_16BIT = 2;
    public static final int ENCODING_PCM_FLOAT = 4;
    public static final int ENCODING_PCM_24BIT = 0x20000000;
    public static final int ENCODING_PCM_32BIT = 0x30000000;

    public static final int ROLE_NONE = 0;
    public static final int ROLE_OUTGOING = 1;
    public static final int ROLE_INCOMING = 2;

    private static final float ECHO_FEEDBACK = 0.50f;
    private static final float ECHO_LPF_CUTOFF_HZ = 3200f;
    private static final float SOFT_CLIP_KNEE = 0.90f;
    private static final float SOFT_CLIP_HEAD = 0.10f;
    private static final double BUTTERWORTH_Q = 0.7071067811865476;

    public static final class DspParams {
        public boolean bypass = true;
        public int role = ROLE_NONE;
        public float bassCrossoverHz = 185f;
        public float bassGain = 1.0f;
        public float midHighGain = 1.0f;
        public float hpfCutoffHz = 20f;
        public float lpfCutoffHz = 20000f;
        public float vocalDuck = 0f;
        public float echoSend = 0f;
        public float echoDelayMs = 375f;

        public void resetToBypass() {
            bypass = true;
            role = ROLE_NONE;
            bassCrossoverHz = 185f;
            bassGain = 1.0f;
            midHighGain = 1.0f;
            hpfCutoffHz = 20f;
            lpfCutoffHz = 20000f;
            vocalDuck = 0f;
            echoSend = 0f;
            echoDelayMs = 375f;
        }
    }

    /**
     * Mutable per-AudioSink DSP state. Synchronized only on reset/reconfigure;
     * ExoPlayer's audio thread owns steady-state processing per sink.
     */
    public static final class DeckDspState {
        // Live telemetry (read by transition planner on ticker thread)
        public volatile float liveRms = 0f;
        public volatile float liveBassRatio = 0f;
        public volatile boolean echoTailActive = false;

        private float telemetryLp = 0f;
        private int lastSampleRate = 0;

        // Reusable output buffer
        private ByteBuffer outBuffer;

        // Linkwitz-Riley 4th order (2 cascaded Butterworth biquads) crossover state
        final Biquad lrLp1L = new Biquad();
        final Biquad lrLp2L = new Biquad();
        final Biquad lrLp1R = new Biquad();
        final Biquad lrLp2R = new Biquad();
        final Biquad lrHp1L = new Biquad();
        final Biquad lrHp2L = new Biquad();
        final Biquad lrHp1R = new Biquad();
        final Biquad lrHp2R = new Biquad();

        // Sweeping filter biquads
        final Biquad sweepFilterL = new Biquad();
        final Biquad sweepFilterR = new Biquad();

        // Stage 3 Mode 1 vocal-formant Mid bandpass (1350 Hz, Q = 0.72)
        final Biquad vocalBpMid = new Biquad();

        // Smoothed parameter state to eliminate zipper noise / clicks
        float smoothBassGain = 1.0f;
        float smoothMidHighGain = 1.0f;
        float smoothVocalDuck = 0f;
        float smoothEchoSend = 0f;

        // Echo-Out stereo circular delay line
        float[] delayL;
        float[] delayR;
        int delayWriteIdx = 0;
        int delaySampleRate = 0;
        float echoLpL = 0f;
        float echoLpR = 0f;
        float echoTailEnergy = 0f;

        public void reset() {
            lrLp1L.reset(); lrLp2L.reset(); lrLp1R.reset(); lrLp2R.reset();
            lrHp1L.reset(); lrHp2L.reset(); lrHp1R.reset(); lrHp2R.reset();
            sweepFilterL.reset(); sweepFilterR.reset();
            vocalBpMid.reset();
            smoothBassGain = 1.0f;
            smoothMidHighGain = 1.0f;
            smoothVocalDuck = 0f;
            smoothEchoSend = 0f;
            echoLpL = 0f;
            echoLpR = 0f;
            echoTailEnergy = 0f;
            echoTailActive = false;
            delayWriteIdx = 0;
            telemetryLp = 0f;
            if (delayL != null) {
                java.util.Arrays.fill(delayL, 0f);
            }
            if (delayR != null) {
                java.util.Arrays.fill(delayR, 0f);
            }
        }

        private ByteBuffer acquireOutputBuffer(int byteCount) {
            if (outBuffer == null || outBuffer.capacity() < byteCount) {
                outBuffer = ByteBuffer.allocateDirect(Math.max(byteCount, 8192)).order(ByteOrder.LITTLE_ENDIAN);
            }
            outBuffer.clear();
            outBuffer.limit(byteCount);
            return outBuffer;
        }

        private void ensureDelayLine(int sampleRate) {
            if (delayL == null || delaySampleRate != sampleRate) {
                int cap = Math.max(1024, Math.min(sampleRate, 96000)); // max 1.0 s stereo delay
                delayL = new float[cap];
                delayR = new float[cap];
                delayWriteIdx = 0;
                delaySampleRate = sampleRate;
                echoLpL = 0f;
                echoLpR = 0f;
                echoTailEnergy = 0f;
            }
        }
    }

    private static final class Biquad {
        double b0 = 1.0, b1 = 0.0, b2 = 0.0, a1 = 0.0, a2 = 0.0;
        double z1 = 0.0, z2 = 0.0;

        void reset() {
            z1 = 0.0;
            z2 = 0.0;
        }

        void copyCoeffsFrom(Biquad other) {
            this.b0 = other.b0;
            this.b1 = other.b1;
            this.b2 = other.b2;
            this.a1 = other.a1;
            this.a2 = other.a2;
        }

        void setLowPass(double sampleRate, double cutoffHz, double q) {
            double fc = clampDouble(cutoffHz, 20.0, sampleRate * 0.45);
            double w0 = 2.0 * Math.PI * fc / sampleRate;
            double cosW = Math.cos(w0);
            double sinW = Math.sin(w0);
            double alpha = sinW / (2.0 * Math.max(0.1, q));
            double a0 = 1.0 + alpha;
            b0 = ((1.0 - cosW) * 0.5) / a0;
            b1 = (1.0 - cosW) / a0;
            b2 = b0;
            a1 = (-2.0 * cosW) / a0;
            a2 = (1.0 - alpha) / a0;
        }

        void setHighPass(double sampleRate, double cutoffHz, double q) {
            double fc = clampDouble(cutoffHz, 15.0, sampleRate * 0.45);
            double w0 = 2.0 * Math.PI * fc / sampleRate;
            double cosW = Math.cos(w0);
            double sinW = Math.sin(w0);
            double alpha = sinW / (2.0 * Math.max(0.1, q));
            double a0 = 1.0 + alpha;
            b0 = ((1.0 + cosW) * 0.5) / a0;
            b1 = (-(1.0 + cosW)) / a0;
            b2 = b0;
            a1 = (-2.0 * cosW) / a0;
            a2 = (1.0 - alpha) / a0;
        }

        void setBandPass(double sampleRate, double centerHz, double q) {
            double fc = clampDouble(centerHz, 80.0, sampleRate * 0.42);
            double w0 = 2.0 * Math.PI * fc / sampleRate;
            double cosW = Math.cos(w0);
            double sinW = Math.sin(w0);
            double alpha = sinW / (2.0 * Math.max(0.1, q));
            double a0 = 1.0 + alpha;
            b0 = alpha / a0;
            b1 = 0.0;
            b2 = -alpha / a0;
            a1 = (-2.0 * cosW) / a0;
            a2 = (1.0 - alpha) / a0;
        }

        float process(float x) {
            // Direct Form II Transposed for numerical stability
            double out = b0 * x + z1;
            z1 = b1 * x - a1 * out + z2;
            z2 = b2 * x - a2 * out;
            return (float) out;
        }
    }

    private SmartDjDspProcessor() {
    }

    public static boolean isSupportedFormat(int encoding, int channelCount, int sampleRate) {
        if (channelCount != 1 && channelCount != 2) {
            return false;
        }
        if (sampleRate < 8000 || sampleRate > 192000) {
            return false;
        }
        return encoding == ENCODING_PCM_16BIT
                || encoding == ENCODING_PCM_FLOAT
                || encoding == ENCODING_PCM_24BIT
                || encoding == ENCODING_PCM_32BIT;
    }

    private static int bytesPerSample(int encoding) {
        switch (encoding) {
            case ENCODING_PCM_16BIT:
                return 2;
            case ENCODING_PCM_24BIT:
                return 3;
            case ENCODING_PCM_FLOAT:
            case ENCODING_PCM_32BIT:
                return 4;
            default:
                return 0;
        }
    }

    /**
     * Processes one PCM output buffer for a deck. If {@code params.bypass} is true and no echo
     * tail is ringing, only samples cheap O(1) live telemetry and returns {@code input} untouched.
     */
    public static ByteBuffer processBuffer(
            DeckDspState state,
            ByteBuffer input,
            int encoding,
            int sampleRate,
            int channelCount,
            DspParams params
    ) {
        if (state == null || input == null || params == null) {
            return input;
        }
        int remaining = input.remaining();
        if (remaining <= 0 || !isSupportedFormat(encoding, channelCount, sampleRate)) {
            return input;
        }
        int bps = bytesPerSample(encoding);
        int frameSize = bps * channelCount;
        int frameCount = remaining / frameSize;
        if (frameCount <= 0) {
            return input;
        }

        // Update cheap non-destructive telemetry in every mode so Auto presets stay informed.
        updateTelemetry(state, input, encoding, sampleRate, channelCount, frameSize, frameCount);

        boolean needsEcho = params.echoSend > 0.01f || state.echoTailActive;
        if (params.bypass && !needsEcho) {
            return input;
        }

        if (state.lastSampleRate != sampleRate) {
            state.reset();
            state.lastSampleRate = sampleRate;
        }

        // Configure biquads for this block
        boolean useCrossover = Math.abs(params.bassGain - 1.0f) > 0.005f
                || Math.abs(params.midHighGain - 1.0f) > 0.005f
                || Math.abs(state.smoothBassGain - 1.0f) > 0.005f
                || Math.abs(state.smoothMidHighGain - 1.0f) > 0.005f;
        if (useCrossover) {
            double fc = clampDouble(params.bassCrossoverHz, 60.0, 400.0);
            state.lrLp1L.setLowPass(sampleRate, fc, BUTTERWORTH_Q);
            state.lrLp2L.copyCoeffsFrom(state.lrLp1L);
            state.lrLp1R.copyCoeffsFrom(state.lrLp1L);
            state.lrLp2R.copyCoeffsFrom(state.lrLp1L);

            state.lrHp1L.setHighPass(sampleRate, fc, BUTTERWORTH_Q);
            state.lrHp2L.copyCoeffsFrom(state.lrHp1L);
            state.lrHp1R.copyCoeffsFrom(state.lrHp1L);
            state.lrHp2R.copyCoeffsFrom(state.lrHp1L);
        }

        boolean useHpf = (params.role == ROLE_OUTGOING) && params.hpfCutoffHz > 30f;
        boolean useLpf = (params.role == ROLE_INCOMING) && params.lpfCutoffHz < sampleRate * 0.42f;
        if (useHpf) {
            state.sweepFilterL.setHighPass(sampleRate, params.hpfCutoffHz, 0.85);
            state.sweepFilterR.copyCoeffsFrom(state.sweepFilterL);
        } else if (useLpf) {
            state.sweepFilterL.setLowPass(sampleRate, params.lpfCutoffHz, 0.80);
            state.sweepFilterR.copyCoeffsFrom(state.sweepFilterL);
        }

        boolean useVocalDuck = (channelCount == 2)
                && (params.vocalDuck > 0.01f || state.smoothVocalDuck > 0.01f);
        if (useVocalDuck) {
            state.vocalBpMid.setBandPass(sampleRate, 1350.0, 0.72);
        }

        int delaySamples = 0;
        float echoAlpha = 0f;
        if (needsEcho) {
            state.ensureDelayLine(sampleRate);
            int maxDelay = state.delayL.length - 1;
            delaySamples = Math.max(1, Math.min(maxDelay, Math.round((params.echoDelayMs * sampleRate) / 1000f)));
            echoAlpha = (float) (1.0 - Math.exp(-2.0 * Math.PI * ECHO_LPF_CUTOFF_HZ / sampleRate));
        }

        int totalBytes = frameCount * frameSize;
        ByteBuffer out = state.acquireOutputBuffer(totalBytes);
        ByteBuffer inDup = input.duplicate().order(ByteOrder.LITTLE_ENDIAN);
        int basePos = inDup.position();

        // Parameter smoothing rate per sample (~15 ms time constant to avoid clicks)
        float invFrames = 1.0f / Math.max(1, frameCount);
        float bassStep = (clamp01(params.bassGain) - state.smoothBassGain) * invFrames;
        float hiStep = (clamp01(params.midHighGain) - state.smoothMidHighGain) * invFrames;
        float vocalStep = (clamp01(params.vocalDuck) - state.smoothVocalDuck) * invFrames;
        float echoStep = (clamp01(params.echoSend) - state.smoothEchoSend) * invFrames;

        float bg = state.smoothBassGain;
        float hg = state.smoothMidHighGain;
        float vd = state.smoothVocalDuck;
        float es = state.smoothEchoSend;

        double maxTailEnergy = 0.0;

        for (int f = 0; f < frameCount; f++) {
            int offset = basePos + f * frameSize;
            float l = readSample(inDup, offset, encoding);
            float r = (channelCount == 2) ? readSample(inDup, offset + bps, encoding) : l;

            bg += bassStep;
            hg += hiStep;
            vd += vocalStep;
            es += echoStep;

            // 1. LR4 2-band bass crossover
            if (useCrossover) {
                float lowL = state.lrLp2L.process(state.lrLp1L.process(l));
                float hiL = state.lrHp2L.process(state.lrHp1L.process(l));
                l = lowL * bg + hiL * hg;

                if (channelCount == 2) {
                    float lowR = state.lrLp2R.process(state.lrLp1R.process(r));
                    float hiR = state.lrHp2R.process(state.lrHp1R.process(r));
                    r = lowR * bg + hiR * hg;
                } else {
                    r = l;
                }
            }

            // 2. Sweeping resonant HPF (outgoing) or LPF (incoming)
            if (useHpf || useLpf) {
                l = state.sweepFilterL.process(l);
                r = (channelCount == 2) ? state.sweepFilterR.process(r) : l;
            }

            // 3. Stage 3 Mode 1: Stereo Mid/Side vocal-formant band ducking
            if (useVocalDuck && vd > 0.005f) {
                float mid = 0.5f * (l + r);
                float side = 0.5f * (l - r);
                float vocalBand = state.vocalBpMid.process(mid);
                float midOut = mid - vd * vocalBand;
                l = midOut + side;
                r = midOut - side;
            }

            // 4. Echo-Out warm stereo feedback delay
            if (needsEcho) {
                int cap = state.delayL.length;
                int readIdx = state.delayWriteIdx - delaySamples;
                if (readIdx < 0) readIdx += cap;
                float wetL = state.delayL[readIdx];
                float wetR = state.delayR[readIdx];

                float fbL = l * es + wetR * ECHO_FEEDBACK; // subtle ping-pong spread
                float fbR = r * es + wetL * ECHO_FEEDBACK;
                state.echoLpL += echoAlpha * (fbL - state.echoLpL);
                state.echoLpR += echoAlpha * (fbR - state.echoLpR);

                state.delayL[state.delayWriteIdx] = state.echoLpL;
                state.delayR[state.delayWriteIdx] = state.echoLpR;
                state.delayWriteIdx++;
                if (state.delayWriteIdx >= cap) {
                    state.delayWriteIdx = 0;
                }

                l += wetL * 0.65f;
                r += wetR * 0.65f;

                double e = Math.max(Math.abs(wetL), Math.abs(wetR));
                if (e > maxTailEnergy) maxTailEnergy = e;
            }

            // 5. Soft-clip limiter
            l = softClip(l);
            r = (channelCount == 2) ? softClip(r) : l;

            writeSample(out, f * frameSize, l, encoding);
            if (channelCount == 2) {
                writeSample(out, f * frameSize + bps, r, encoding);
            }
        }

        state.smoothBassGain = clamp01(params.bassGain);
        state.smoothMidHighGain = clamp01(params.midHighGain);
        state.smoothVocalDuck = clamp01(params.vocalDuck);
        state.smoothEchoSend = clamp01(params.echoSend);

        if (needsEcho) {
            state.echoTailEnergy = (float) maxTailEnergy;
            state.echoTailActive = params.echoSend > 0.01f || maxTailEnergy > 1e-4;
        }

        // Advance input position so DefaultAudioSink considers the frame consumed
        input.position(input.position() + totalBytes);
        out.position(0);
        out.limit(totalBytes);
        return out;
    }

    private static void updateTelemetry(
            DeckDspState state,
            ByteBuffer input,
            int encoding,
            int sampleRate,
            int channelCount,
            int frameSize,
            int frameCount
    ) {
        ByteBuffer dup = input.duplicate().order(ByteOrder.LITTLE_ENDIAN);
        int basePos = dup.position();
        int bps = bytesPerSample(encoding);
        float alpha = (float) (1.0 - Math.exp(-2.0 * Math.PI * 200.0 / (sampleRate / 8.0)));
        float lp = state.telemetryLp;

        double totalSum = 0.0;
        double bassSum = 0.0;
        int samples = 0;

        for (int f = 0; f < frameCount; f += 8) {
            int off = basePos + f * frameSize;
            float l = readSample(dup, off, encoding);
            float r = (channelCount == 2) ? readSample(dup, off + bps, encoding) : l;
            float m = 0.5f * (l + r);
            lp += alpha * (m - lp);
            totalSum += m * m;
            bassSum += lp * lp;
            samples++;
        }
        state.telemetryLp = lp;
        if (samples > 0) {
            float rms = (float) Math.sqrt(totalSum / samples);
            float bassRatio = totalSum > 1e-9 ? clamp01((float) Math.sqrt(bassSum / totalSum)) : 0f;
            state.liveRms = state.liveRms * 0.7f + clamp01(rms) * 0.3f;
            state.liveBassRatio = state.liveBassRatio * 0.7f + bassRatio * 0.3f;
        }
    }

    private static float readSample(ByteBuffer buf, int offset, int encoding) {
        switch (encoding) {
            case ENCODING_PCM_16BIT:
                return buf.getShort(offset) / 32768.0f;
            case ENCODING_PCM_FLOAT: {
                float v = buf.getFloat(offset);
                return Float.isNaN(v) ? 0f : v;
            }
            case ENCODING_PCM_24BIT: {
                int b0 = buf.get(offset) & 0xFF;
                int b1 = buf.get(offset + 1) & 0xFF;
                int b2 = buf.get(offset + 2); // sign-extended MSB
                int val = (b2 << 16) | (b1 << 8) | b0;
                return val / 8388608.0f;
            }
            case ENCODING_PCM_32BIT:
                return (float) (buf.getInt(offset) / 2147483648.0);
            default:
                return 0f;
        }
    }

    private static void writeSample(ByteBuffer buf, int offset, float sample, int encoding) {
        float s = softClip(sample);
        switch (encoding) {
            case ENCODING_PCM_16BIT: {
                int v = Math.round(s * 32767.0f);
                if (v > 32767) v = 32767;
                if (v < -32768) v = -32768;
                buf.putShort(offset, (short) v);
                break;
            }
            case ENCODING_PCM_FLOAT:
                buf.putFloat(offset, s);
                break;
            case ENCODING_PCM_24BIT: {
                int v = Math.round(s * 8388607.0f);
                if (v > 8388607) v = 8388607;
                if (v < -8388608) v = -8388608;
                buf.put(offset, (byte) (v & 0xFF));
                buf.put(offset + 1, (byte) ((v >> 8) & 0xFF));
                buf.put(offset + 2, (byte) ((v >> 16) & 0xFF));
                break;
            }
            case ENCODING_PCM_32BIT: {
                long v = Math.round(s * 2147483647.0);
                if (v > Integer.MAX_VALUE) v = Integer.MAX_VALUE;
                if (v < Integer.MIN_VALUE) v = Integer.MIN_VALUE;
                buf.putInt(offset, (int) v);
                break;
            }
            default:
                break;
        }
    }

    public static float softClip(float x) {
        if (Float.isNaN(x) || Float.isInfinite(x)) {
            return 0f;
        }
        float abs = Math.abs(x);
        if (abs <= SOFT_CLIP_KNEE) {
            return x;
        }
        float excess = abs - SOFT_CLIP_KNEE;
        float compressed = SOFT_CLIP_KNEE + SOFT_CLIP_HEAD * (excess / (SOFT_CLIP_HEAD + excess));
        return x < 0f ? -compressed : compressed;
    }

    private static float clamp01(float v) {
        if (Float.isNaN(v) || v <= 0f) return 0f;
        if (v >= 1f) return 1f;
        return v;
    }

    private static double clampDouble(double v, double min, double max) {
        if (Double.isNaN(v)) return min;
        if (v < min) return min;
        if (v > max) return max;
        return v;
    }
}
