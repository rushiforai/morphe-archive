package app.patchlab.music.aidj;

import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;
import android.media.PlaybackParams;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.function.BooleanSupplier;

/**
 * Studio-grade low-latency DJ voice playback & broadcast DSP engine using Android AudioTrack.
 * - Dynamically parses normal AND streaming WAV/RIFF headers (Deepgram dataSize=0/0x7FFFFFFF/0xFFFFFFFF)
 *   as well as raw PCM16 streams (Gemini generateContent & ElevenLabs pcm_24000).
 * - Broadcast vocal chain in double-precision:
 *   85Hz HPF -> 165Hz chest warmth -> 3.1kHz presence -> 7.8kHz de-esser shelf ->
 *   feed-forward soft-knee RMS vocal compressor -> -13.5dBFS normalization ->
 *   true-peak soft-knee limiter -> 12ms micro-fades -> optional damped studio booth ambience.
 * - Musical phase-continuous procedural stingers using Paul Kellet pink noise + sweeping RBJ biquads
 *   (zero phase-jump clicks, zero harsh unfiltered white noise).
 * - Latency-compensated vocal envelope reporting (~42ms resolution) for smooth sidechain ducking.
 */
public final class DjAudioEngine {

    public static final class DecodedPcm {
        public final byte[] pcmBytes;
        public final int sampleRate;
        public final int channels;
        public final int bitsPerSample;

        public DecodedPcm(byte[] pcmBytes, int sampleRate, int channels, int bitsPerSample) {
            this.pcmBytes = pcmBytes;
            this.sampleRate = sampleRate;
            this.channels = channels;
            this.bitsPerSample = bitsPerSample;
        }

        public long durationMs() {
            int bytesPerSec = sampleRate * channels * Math.max(1, bitsPerSample / 8);
            if (bytesPerSec <= 0) return 0L;
            return (pcmBytes.length * 1000L) / bytesPerSec;
        }
    }

    public interface VoiceEnvelopeListener {
        /** Called per ~42ms audio chunk with normalized vocal RMS energy (0.0 .. 1.0). */
        void onVocalEnergy(float normalizedRms);
    }

    /**
     * Double-precision RBJ Biquad filter (Direct Form II Transposed).
     * Stable across 8kHz - 96kHz sample rates and dynamic cutoff sweeps.
     */
    static final class Biquad {
        private double b0 = 1.0, b1 = 0.0, b2 = 0.0, a1 = 0.0, a2 = 0.0;
        private double z1 = 0.0, z2 = 0.0;

        static Biquad highPass(int sr, double freqHz, double q) {
            Biquad f = new Biquad();
            f.setHighPass(sr, freqHz, q);
            return f;
        }

        static Biquad lowPass(int sr, double freqHz, double q) {
            Biquad f = new Biquad();
            f.setLowPass(sr, freqHz, q);
            return f;
        }

        static Biquad bandPass(int sr, double freqHz, double q) {
            Biquad f = new Biquad();
            f.setBandPass(sr, freqHz, q);
            return f;
        }

        static Biquad peaking(int sr, double freqHz, double q, double gainDb) {
            Biquad f = new Biquad();
            f.setPeaking(sr, freqHz, q, gainDb);
            return f;
        }

        static Biquad highShelf(int sr, double freqHz, double q, double gainDb) {
            Biquad f = new Biquad();
            f.setHighShelf(sr, freqHz, q, gainDb);
            return f;
        }

        private static double safeFreq(int sr, double freqHz) {
            double maxFreq = Math.max(200.0, sr * 0.45);
            return Math.max(20.0, Math.min(maxFreq, freqHz));
        }

        void setHighPass(int sr, double freqHz, double q) {
            double w0 = 2.0 * Math.PI * safeFreq(sr, freqHz) / Math.max(8000, sr);
            double cosW = Math.cos(w0);
            double alpha = Math.sin(w0) / (2.0 * Math.max(0.2, q));
            double a0 = 1.0 + alpha;
            b0 = ((1.0 + cosW) * 0.5) / a0;
            b1 = -(1.0 + cosW) / a0;
            b2 = ((1.0 + cosW) * 0.5) / a0;
            a1 = (-2.0 * cosW) / a0;
            a2 = (1.0 - alpha) / a0;
        }

        void setLowPass(int sr, double freqHz, double q) {
            double w0 = 2.0 * Math.PI * safeFreq(sr, freqHz) / Math.max(8000, sr);
            double cosW = Math.cos(w0);
            double alpha = Math.sin(w0) / (2.0 * Math.max(0.2, q));
            double a0 = 1.0 + alpha;
            b0 = ((1.0 - cosW) * 0.5) / a0;
            b1 = (1.0 - cosW) / a0;
            b2 = ((1.0 - cosW) * 0.5) / a0;
            a1 = (-2.0 * cosW) / a0;
            a2 = (1.0 - alpha) / a0;
        }

        /** Constant-0dB-peak-gain band-pass filter ideal for smooth filtered air sweeps. */
        void setBandPass(int sr, double freqHz, double q) {
            double w0 = 2.0 * Math.PI * safeFreq(sr, freqHz) / Math.max(8000, sr);
            double cosW = Math.cos(w0);
            double alpha = Math.sin(w0) / (2.0 * Math.max(0.25, q));
            double a0 = 1.0 + alpha;
            b0 = alpha / a0;
            b1 = 0.0;
            b2 = -alpha / a0;
            a1 = (-2.0 * cosW) / a0;
            a2 = (1.0 - alpha) / a0;
        }

        void setPeaking(int sr, double freqHz, double q, double gainDb) {
            double a = Math.pow(10.0, gainDb / 40.0);
            double w0 = 2.0 * Math.PI * safeFreq(sr, freqHz) / Math.max(8000, sr);
            double cosW = Math.cos(w0);
            double alpha = Math.sin(w0) / (2.0 * Math.max(0.25, q));
            double a0 = 1.0 + alpha / a;
            b0 = (1.0 + alpha * a) / a0;
            b1 = (-2.0 * cosW) / a0;
            b2 = (1.0 - alpha * a) / a0;
            a1 = (-2.0 * cosW) / a0;
            a2 = (1.0 - alpha / a) / a0;
        }

        void setHighShelf(int sr, double freqHz, double q, double gainDb) {
            double a = Math.pow(10.0, gainDb / 40.0);
            double w0 = 2.0 * Math.PI * safeFreq(sr, freqHz) / Math.max(8000, sr);
            double cosW = Math.cos(w0);
            double alpha = Math.sin(w0) / (2.0 * Math.max(0.25, q));
            double twoSqrtAAlpha = 2.0 * Math.sqrt(a) * alpha;
            double a0 = (a + 1.0) - (a - 1.0) * cosW + twoSqrtAAlpha;
            b0 = (a * ((a + 1.0) + (a - 1.0) * cosW + twoSqrtAAlpha)) / a0;
            b1 = (-2.0 * a * ((a - 1.0) + (a + 1.0) * cosW)) / a0;
            b2 = (a * ((a + 1.0) + (a - 1.0) * cosW - twoSqrtAAlpha)) / a0;
            a1 = (2.0 * ((a - 1.0) - (a + 1.0) * cosW)) / a0;
            a2 = ((a + 1.0) - (a - 1.0) * cosW - twoSqrtAAlpha) / a0;
        }

        double process(double x) {
            double y = b0 * x + z1;
            z1 = b1 * x - a1 * y + z2;
            z2 = b2 * x - a2 * y;
            if (!Double.isFinite(y)) {
                z1 = 0.0;
                z2 = 0.0;
                return 0.0;
            }
            return y;
        }
    }

    /** Paul Kellet economy pink noise generator for smooth, silky broadcast air sweeps. */
    private static final class PinkNoise {
        private int rng;
        private double b0, b1, b2;

        PinkNoise(int seed) {
            this.rng = seed;
        }

        double next() {
            rng = rng * 1664525 + 1013904223;
            double white = (((rng >>> 16) & 0x7FFF) / 16384.0) - 1.0;
            b0 = 0.99765 * b0 + white * 0.0990460;
            b1 = 0.96300 * b1 + white * 0.2965164;
            b2 = 0.57000 * b2 + white * 1.0526913;
            return (b0 + b1 + b2 + white * 0.1848) * 0.22;
        }
    }

    private static final Set<AudioTrack> ownTracks =
            Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));
    private volatile AudioTrack activeTrack = null;

    public static boolean isOwnAudioTrack(AudioTrack track) {
        return track != null && ownTracks.contains(track);
    }

    static boolean isWav(byte[] raw) {
        return raw != null && raw.length >= 44 && raw[0] == 'R' && raw[1] == 'I' && raw[2] == 'F' && raw[3] == 'F'
                && raw[8] == 'W' && raw[9] == 'A' && raw[10] == 'V' && raw[11] == 'E';
    }

    public static DecodedPcm decodeAudio(byte[] raw, String mimeType) {
        if (raw == null || raw.length < 64) return null;

        if (isWav(raw)) {
            int audioFormat = 1;
            int sampleRate = 24000;
            int channels = 1;
            int bitsPerSample = 16;
            int pos = 12;
            while (pos + 8 <= raw.length) {
                String chunkId = new String(raw, pos, 4, java.nio.charset.StandardCharsets.US_ASCII);
                int chunkSize = readLeInt(raw, pos + 4);
                pos += 8;
                long endPos = (long) pos + (long) chunkSize;
                if ("data".equals(chunkId)) {
                    int avail = raw.length - pos;
                    if (avail <= 0) return null;
                    int copyLen = (chunkSize <= 0 || chunkSize == 0x7FFFFFFF || endPos > raw.length)
                            ? avail
                            : chunkSize;
                    if (audioFormat == 3 && bitsPerSample == 32) {
                        byte[] pcm16 = convertFloat32LeToPcm16(raw, pos, copyLen);
                        return pcm16.length > 0 ? new DecodedPcm(pcm16, sampleRate, channels, 16) : null;
                    }
                    if (audioFormat == 1 && bitsPerSample == 24) {
                        byte[] pcm16 = convertPcm24LeToPcm16(raw, pos, copyLen);
                        return pcm16.length > 0 ? new DecodedPcm(pcm16, sampleRate, channels, 16) : null;
                    }
                    copyLen = copyLen & ~1;
                    if (copyLen <= 0) return null;
                    byte[] pcm = new byte[copyLen];
                    System.arraycopy(raw, pos, pcm, 0, copyLen);
                    return new DecodedPcm(pcm, sampleRate, channels, bitsPerSample);
                }
                if (chunkSize < 0 || endPos > raw.length) {
                    break;
                }
                if ("fmt ".equals(chunkId) && chunkSize >= 16) {
                    audioFormat = readLeShort(raw, pos);
                    channels = Math.max(1, Math.min(2, readLeShort(raw, pos + 2)));
                    int parsedRate = readLeInt(raw, pos + 4);
                    if (parsedRate >= 8000 && parsedRate <= 96000) sampleRate = parsedRate;
                    bitsPerSample = readLeShort(raw, pos + 14);
                }
                pos += chunkSize + (chunkSize & 1);
            }
            return null;
        }

        int rate = 24000;
        if (mimeType != null) {
            String lower = mimeType.toLowerCase(java.util.Locale.ROOT);
            int idx = lower.indexOf("rate=");
            if (idx >= 0) {
                StringBuilder digits = new StringBuilder();
                for (int i = idx + 5; i < lower.length(); i++) {
                    char c = lower.charAt(i);
                    if (Character.isDigit(c)) digits.append(c);
                    else break;
                }
                if (digits.length() > 0) {
                    try {
                        int parsed = Integer.parseInt(digits.toString());
                        if (parsed >= 8000 && parsed <= 96000) rate = parsed;
                    } catch (NumberFormatException ignored) {}
                }
            } else if (lower.contains("pcm_16000")) {
                rate = 16000;
            } else if (lower.contains("pcm_22050")) {
                rate = 22050;
            } else if (lower.contains("pcm_44100")) {
                rate = 44100;
            }
        }
        int alignedLen = raw.length & ~1;
        byte[] copy = new byte[alignedLen];
        System.arraycopy(raw, 0, copy, 0, alignedLen);
        return new DecodedPcm(copy, rate, 1, 16);
    }

    public static byte[] processPcm16(byte[] pcm, int sampleRate, int channels) {
        return processPcm16(pcm, sampleRate, channels, DjSettings.InterventionStyle.CLEAN_DUCK, false);
    }

    public static byte[] processPcm16(byte[] pcm, int sampleRate, int channels, DjSettings.InterventionStyle style) {
        return processPcm16(pcm, sampleRate, channels, style, DjSettings.isStudioEffectsEnabled());
    }

    /**
     * Studio broadcast DSP pipeline:
     * 1) RBJ biquad broadcast vocal EQ (85Hz HPF, 165Hz chest warmth, 3.1kHz presence, 7.8kHz de-esser shelf)
     *    or warm analog Lo-Fi Vinyl broadcast band-pass + tape saturation.
     * 2) Feed-forward soft-knee RMS vocal compressor (8ms attack / 95ms release, -18dBFS, 2.4:1).
     * 3) Broadcast loudness normalization (-13.5 dBFS) + true-peak soft-knee limiter + 12ms micro-fades.
     * 4) Optional damped studio booth early reflections (4 mutually-prime taps, 3.2kHz damped, 4.2% wet).
     * 5) Smooth musical phase-continuous intro/outro transitions when style != CLEAN_DUCK.
     */
    public static byte[] processPcm16(
            byte[] pcm,
            int sampleRate,
            int channels,
            DjSettings.InterventionStyle style,
            boolean studioEffectsEnabled
    ) {
        if (pcm == null || pcm.length < 4) return pcm;
        int sr = Math.max(8000, Math.min(96000, sampleRate));
        int ch = Math.max(1, Math.min(2, channels));
        DjSettings.InterventionStyle effStyle = style != null ? style : DjSettings.InterventionStyle.RADIO_FM;

        int sampleCount = pcm.length / 2;
        int totalFrames = sampleCount / ch;
        if (totalFrames <= 0) return pcm;

        short[] rawShorts = new short[sampleCount];
        ByteBuffer.wrap(pcm).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().get(rawShorts);
        short[] inShorts = trimSilenceShorts(rawShorts, sr, ch);
        sampleCount = inShorts.length;
        totalFrames = sampleCount / ch;
        if (totalFrames <= 0) return pcm;

        double[] buf = new double[sampleCount];
        double rawPeak = 0.0;
        for (int i = 0; i < sampleCount; i++) {
            double v = inShorts[i] / 32768.0;
            buf[i] = v;
            double a = Math.abs(v);
            if (a > rawPeak) rawPeak = a;
        }
        if (rawPeak < 1e-4) return pcm;

        // Stage 1: Per-channel RBJ Biquad Broadcast Vocal EQ
        Biquad[] f1 = new Biquad[ch];
        Biquad[] f2 = new Biquad[ch];
        Biquad[] f3 = new Biquad[ch];
        Biquad[] f4 = new Biquad[ch];

        boolean isVintage = (effStyle == DjSettings.InterventionStyle.VINTAGE_RADIO);
        boolean isClean = (effStyle == DjSettings.InterventionStyle.CLEAN_DUCK);

        for (int c = 0; c < ch; c++) {
            if (isVintage) {
                f1[c] = Biquad.highPass(sr, 240.0, 0.80);
                f2[c] = Biquad.peaking(sr, 1450.0, 0.90, 2.0);
                f3[c] = Biquad.lowPass(sr, 5200.0, 0.80);
                f4[c] = Biquad.highShelf(sr, 4200.0, 0.70, -1.5);
            } else if (isClean) {
                // Ultra-transparent studio vocal polish for natural AI voices
                f1[c] = Biquad.highPass(sr, 80.0, 0.7071);
                f2[c] = Biquad.peaking(sr, 160.0, 0.85, 1.2);
                f3[c] = Biquad.peaking(sr, 3000.0, 1.15, 1.4);
                f4[c] = Biquad.highShelf(sr, 8000.0, 0.75, -1.8);
            } else {
                // RADIO_FM / CLUB_DROP: SM7B-inspired broadcast chest warmth + vocal clarity + de-esser
                f1[c] = Biquad.highPass(sr, 85.0, 0.7071);
                f2[c] = Biquad.peaking(sr, 165.0, 0.85, 1.8);
                f3[c] = Biquad.peaking(sr, 3100.0, 1.15, 2.2);
                f4[c] = Biquad.highShelf(sr, 7800.0, 0.75, -2.4);
            }
        }

        for (int frame = 0; frame < totalFrames; frame++) {
            for (int c = 0; c < ch; c++) {
                int idx = frame * ch + c;
                double x = buf[idx];
                x = f1[c].process(x);
                x = f2[c].process(x);
                x = f3[c].process(x);
                x = f4[c].process(x);
                if (isVintage) {
                    // Subtle warm analog tape saturation
                    x = Math.tanh(x * 1.28) / 1.14;
                }
                buf[idx] = x;
            }
        }

        // Stage 2: Smooth Feed-Forward Soft-Knee Vocal Compressor (8ms attack / 95ms release)
        double atkCoeff = Math.exp(-1.0 / (0.008 * sr));
        double relCoeff = Math.exp(-1.0 / (0.095 * sr));
        double threshDb = -18.0;
        double ratio = isClean ? 2.0 : 2.5;
        double kneeDb = 6.0;
        double halfKnee = kneeDb * 0.5;
        double envSq = 0.0;

        for (int frame = 0; frame < totalFrames; frame++) {
            double frameEnergy = 0.0;
            for (int c = 0; c < ch; c++) {
                double s = buf[frame * ch + c];
                frameEnergy += s * s;
            }
            frameEnergy /= ch;
            double coeff = (frameEnergy > envSq) ? atkCoeff : relCoeff;
            envSq = coeff * envSq + (1.0 - coeff) * frameEnergy;
            double envRms = Math.sqrt(Math.max(1e-10, envSq));
            double envDb = 20.0 * Math.log10(envRms);

            double gainReductionDb = 0.0;
            double overDb = envDb - threshDb;
            if (overDb > halfKnee) {
                gainReductionDb = (overDb) * (1.0 - 1.0 / ratio);
            } else if (overDb > -halfKnee) {
                double k = overDb + halfKnee;
                gainReductionDb = ((1.0 - 1.0 / ratio) * k * k) / (2.0 * kneeDb);
            }
            double compGain = Math.pow(10.0, -gainReductionDb / 20.0);
            for (int c = 0; c < ch; c++) {
                buf[frame * ch + c] *= compGain;
            }
        }

        // Stage 3: Loudness Normalization (-13.5 dBFS active RMS) + Soft-Knee Limiter + 12ms Micro-Fades
        double activeSumSq = 0.0;
        int activeCount = 0;
        double postPeak = 0.0;
        for (int i = 0; i < sampleCount; i++) {
            double v = buf[i];
            double a = Math.abs(v);
            if (a > postPeak) postPeak = a;
            if (a > 0.012) { // ignore silence gaps when computing spoken loudness
                activeSumSq += v * v;
                activeCount++;
            }
        }
        if (postPeak < 1e-4) return pcm;

        double activeRms = activeCount > 0 ? Math.sqrt(activeSumSq / activeCount) : Math.sqrt(postPeak * postPeak * 0.25);
        double targetRms = 0.215; // ~ -13.3 dBFS broadcast vocal target
        double makeupGain = activeRms > 0.008 ? (targetRms / activeRms) : 1.0;
        makeupGain = Math.max(0.65, Math.min(2.45, makeupGain));
        double maxGainFromPeak = 1.25 / Math.max(0.05, postPeak);
        if (makeupGain > maxGainFromPeak) makeupGain = maxGainFromPeak;

        int fadeFrames = Math.min(totalFrames / 4, Math.max(24, (sr * 12) / 1000));
        double[] leveled = new double[sampleCount];
        for (int frame = 0; frame < totalFrames; frame++) {
            double edgeEnv = 1.0;
            if (frame < fadeFrames) {
                edgeEnv = 0.5 * (1.0 - Math.cos(Math.PI * frame / fadeFrames));
            } else if (frame >= totalFrames - fadeFrames) {
                int rem = totalFrames - 1 - frame;
                edgeEnv = 0.5 * (1.0 - Math.cos(Math.PI * rem / fadeFrames));
            }
            double g = makeupGain * edgeEnv;
            for (int c = 0; c < ch; c++) {
                int idx = frame * ch + c;
                leveled[idx] = softLimitNormalized(buf[idx] * g);
            }
        }

        // Stage 4: Optional Warm Damped Studio Booth Ambience (zero metallic bathroom comb-filter!)
        if (studioEffectsEnabled && !isClean) {
            int d1 = Math.max(1, (sr * 11) / 1000);
            int d2 = Math.max(1, (sr * 17) / 1000);
            int d3 = Math.max(1, (sr * 23) / 1000);
            int d4 = Math.max(1, (sr * 31) / 1000);
            double dampAlpha = Math.min(0.65, (2.0 * Math.PI * 3200.0) / sr);
            double[] lpState = new double[ch];
            double[] wetOut = new double[sampleCount];
            for (int frame = 0; frame < totalFrames; frame++) {
                for (int c = 0; c < ch; c++) {
                    int idx = frame * ch + c;
                    double dry = leveled[idx];
                    double r = 0.0;
                    if (frame >= d1) r += leveled[(frame - d1) * ch + c] * 0.38;
                    if (frame >= d2) r -= leveled[(frame - d2) * ch + c] * 0.28;
                    if (frame >= d3) r += leveled[(frame - d3) * ch + c] * 0.20;
                    if (frame >= d4) r -= leveled[(frame - d4) * ch + c] * 0.14;
                    lpState[c] += dampAlpha * (r - lpState[c]);
                    wetOut[idx] = softLimitNormalized(dry * 0.97 + lpState[c] * 0.042);
                }
            }
            leveled = wetOut;
        }

        short[] voiceShorts = new short[sampleCount];
        for (int i = 0; i < sampleCount; i++) {
            voiceShorts[i] = clampShort((int) Math.round(leveled[i] * 32767.0));
        }

        // Stage 5: Musical Studio Stingers & Smooth Outro Sweeps (non-CLEAN_DUCK styles)
        if (isClean) {
            return shortsToBytes(voiceShorts);
        }

        short[] intro = synthesizeStinger(sr, ch, effStyle, true);
        short[] outro = synthesizeStinger(sr, ch, effStyle, false);
        int overlapIn = Math.min(intro.length / 2, Math.min(voiceShorts.length / 4, (sr * ch * 95) / 1000));
        int overlapOut = Math.min(outro.length / 2, Math.min(voiceShorts.length / 4, (sr * ch * 80) / 1000));
        overlapIn = (overlapIn / ch) * ch;
        overlapOut = (overlapOut / ch) * ch;

        int totalLen = intro.length + voiceShorts.length + outro.length - overlapIn - overlapOut;
        short[] mixed = new short[Math.max(voiceShorts.length, totalLen)];

        System.arraycopy(intro, 0, mixed, 0, Math.min(intro.length, mixed.length));

        int voiceOffset = Math.max(0, intro.length - overlapIn);
        for (int i = 0; i < voiceShorts.length && (voiceOffset + i) < mixed.length; i++) {
            mixed[voiceOffset + i] = softSumShort(mixed[voiceOffset + i], voiceShorts[i]);
        }

        int outroOffset = Math.max(0, voiceOffset + voiceShorts.length - overlapOut);
        for (int i = 0; i < outro.length && (outroOffset + i) < mixed.length; i++) {
            mixed[outroOffset + i] = softSumShort(mixed[outroOffset + i], outro[i]);
        }

        return shortsToBytes(mixed);
    }

    private static double softLimitNormalized(double v) {
        if (!Double.isFinite(v)) return 0.0;
        double abs = Math.abs(v);
        if (abs <= 0.86) return v;
        double sign = v >= 0.0 ? 1.0 : -1.0;
        double excess = abs - 0.86;
        return sign * (0.86 + 0.092 * Math.tanh(excess / 0.092));
    }

    private static short softSumShort(short a, short b) {
        double sum = (a + b) / 32768.0;
        return clampShort((int) Math.round(softLimitNormalized(sum) * 32767.0));
    }

    /**
     * Studio-grade phase-continuous procedural transitions (zero raw sine jumps, zero white-noise static):
     * - RADIO_FM: silky pink-noise band-pass air whoosh + warm major-9th soft chord shimmer (intro)
     *             & gentle descending air exhale back into the song (outro)
     * - CLUB_DROP: resonant filtered pink-noise riser (intro) & clean exponential sub-bass punch (outro)
     * - VINTAGE_RADIO: warm band-limited analog tape swell + gentle Rhodes-like harmonic note
     */
    static short[] synthesizeStinger(int sampleRate, int ch, DjSettings.InterventionStyle style, boolean isIntro) {
        int sr = Math.max(8000, Math.min(96000, sampleRate));
        int durMs;
        if (style == DjSettings.InterventionStyle.CLUB_DROP) {
            durMs = isIntro ? 310 : 230;
        } else if (style == DjSettings.InterventionStyle.VINTAGE_RADIO) {
            durMs = isIntro ? 220 : 170;
        } else {
            durMs = isIntro ? 260 : 200;
        }

        int frames = Math.max(64, (sr * durMs) / 1000);
        short[] out = new short[frames * ch];
        PinkNoise pink = new PinkNoise(isIntro ? 0x51A7F3 : 0x93C1E7);
        Biquad sweepFilter = Biquad.bandPass(sr, 700.0, 1.6);
        Biquad polishHpf = Biquad.highPass(sr, 45.0, 0.7071);

        double phase1 = 0.0, phase2 = 0.0, phase3 = 0.0;
        int updateStride = Math.max(1, sr / 1500); // update biquad smoothly every ~0.66ms

        for (int f = 0; f < frames; f++) {
            double p = (double) f / Math.max(1, frames - 1);
            // Smooth click-free raised-cosine attack/release window
            double smoothEnv = Math.sin(Math.PI * Math.pow(p, 0.78));
            double edgeFade = 1.0;
            if (p < 0.06) edgeFade = 0.5 * (1.0 - Math.cos(Math.PI * (p / 0.06)));
            else if (p > 0.90) edgeFade = 0.5 * (1.0 - Math.cos(Math.PI * ((1.0 - p) / 0.10)));

            double pinkSample = pink.next();
            double sample = 0.0;

            if (style == DjSettings.InterventionStyle.RADIO_FM) {
                if (isIntro) {
                    if (f % updateStride == 0) {
                        // Sweeping silky studio air: 380Hz -> 2400Hz -> 920Hz
                        double sweepHz = 380.0 + 2020.0 * Math.sin(Math.PI * Math.pow(p, 0.75));
                        sweepFilter.setBandPass(sr, sweepHz, 1.55);
                    }
                    double air = sweepFilter.process(pinkSample) * 0.42;
                    // Subtle warm major-9th studio pad bloom (D4 + A4 + E5, phase-continuous)
                    phase1 += 2.0 * Math.PI * 293.66 / sr;
                    phase2 += 2.0 * Math.PI * 440.00 / sr;
                    phase3 += 2.0 * Math.PI * 659.25 / sr;
                    double padEnv = Math.sin(Math.PI * p) * Math.exp(-1.1 * p);
                    double pad = (Math.sin(phase1) * 0.46 + Math.sin(phase2) * 0.34 + Math.sin(phase3) * 0.20)
                            * padEnv * 0.11;
                    sample = (air + pad) * smoothEnv * edgeFade;
                } else {
                    if (f % updateStride == 0) {
                        // Gentle descending air exhale: 1650Hz -> 360Hz
                        double sweepHz = 1650.0 * Math.pow(360.0 / 1650.0, p);
                        sweepFilter.setBandPass(sr, sweepHz, 1.40);
                    }
                    double air = sweepFilter.process(pinkSample) * 0.34 * (1.0 - 0.35 * p);
                    sample = air * smoothEnv * edgeFade;
                }
            } else if (style == DjSettings.InterventionStyle.CLUB_DROP) {
                if (isIntro) {
                    if (f % updateStride == 0) {
                        // Resonant club filter riser: 280Hz -> 3600Hz
                        double sweepHz = 280.0 * Math.pow(3600.0 / 280.0, p * p);
                        sweepFilter.setBandPass(sr, sweepHz, 2.35);
                    }
                    double air = sweepFilter.process(pinkSample) * (0.28 + 0.34 * p);
                    // Subtle harmonic shimmer riser (phase-continuous)
                    double riseHz = 180.0 * Math.pow(3.2, p * p);
                    phase1 += 2.0 * Math.PI * riseHz / sr;
                    double tone = Math.sin(phase1) * 0.09 * Math.sin(Math.PI * p);
                    sample = (air + tone) * edgeFade;
                } else {
                    // Punchy, click-free exponential sub-bass drop (118Hz -> 44Hz)
                    double subHz = 44.0 + 74.0 * Math.exp(-6.5 * p);
                    phase1 += 2.0 * Math.PI * subHz / sr;
                    phase2 += 2.0 * Math.PI * (subHz * 2.0) / sr;
                    double subEnv = Math.exp(-3.6 * p) * (p < 0.04 ? (p / 0.04) : 1.0);
                    double sub = (Math.sin(phase1) * 0.85 + Math.sin(phase2) * 0.15) * subEnv * 0.36;
                    if (f % updateStride == 0) {
                        double sweepHz = 1200.0 * Math.pow(240.0 / 1200.0, p);
                        sweepFilter.setBandPass(sr, sweepHz, 1.5);
                    }
                    double tailAir = sweepFilter.process(pinkSample) * 0.16 * Math.exp(-2.8 * p);
                    sample = (sub + tailAir) * edgeFade;
                }
            } else {
                // VINTAGE_RADIO: warm analog tape swell + gentle electric piano shimmer
                if (f % updateStride == 0) {
                    double sweepHz = isIntro
                            ? (360.0 + 1150.0 * Math.sin(Math.PI * p))
                            : (1100.0 * Math.pow(320.0 / 1100.0, p));
                    sweepFilter.setBandPass(sr, sweepHz, 1.45);
                }
                double tapeAir = sweepFilter.process(pinkSample) * 0.28;
                double bell = 0.0;
                if (isIntro) {
                    phase1 += 2.0 * Math.PI * 392.0 / sr; // warm G4
                    phase2 += 2.0 * Math.PI * 587.33 / sr; // warm D5
                    bell = (Math.sin(phase1) * 0.65 + Math.sin(phase2) * 0.35) * Math.exp(-3.2 * p) * 0.095;
                }
                sample = (tapeAir + bell) * smoothEnv * edgeFade;
            }

            sample = polishHpf.process(sample);
            short s = clampShort((int) Math.round(softLimitNormalized(sample) * 32767.0));
            for (int c = 0; c < ch; c++) {
                out[f * ch + c] = s;
            }
        }
        return out;
    }

    /**
     * Trims excessive leading/trailing dead silence returned by TTS engines while preserving
     * a crisp 25ms lead-in and 45ms tail so ducking snaps tightly to the actual DJ voice.
     */
    static short[] trimSilenceShorts(short[] samples, int sampleRate, int channels) {
        if (samples == null || samples.length < channels * 4) return samples;
        int ch = Math.max(1, channels);
        int totalFrames = samples.length / ch;
        // Skip trimming on very short clips (< 220ms)
        if (totalFrames < (sampleRate * 220) / 1000) return samples;
        int threshold = 210; // ~ -44 dBFS
        int firstActive = -1;
        int lastActive = -1;
        for (int f = 0; f < totalFrames; f++) {
            int maxAbs = 0;
            int base = f * ch;
            for (int c = 0; c < ch; c++) {
                int a = Math.abs((int) samples[base + c]);
                if (a > maxAbs) maxAbs = a;
            }
            if (maxAbs >= threshold) {
                if (firstActive < 0) firstActive = f;
                lastActive = f;
            }
        }
        if (firstActive < 0 || lastActive < firstActive) return samples;
        int padLead = Math.max(16, (sampleRate * 25) / 1000);
        int padTail = Math.max(24, (sampleRate * 45) / 1000);
        int startFrame = Math.max(0, firstActive - padLead);
        int endFrame = Math.min(totalFrames, lastActive + padTail + 1);
        int keptFrames = endFrame - startFrame;
        if (keptFrames <= 0 || keptFrames >= totalFrames - (sampleRate * 30) / 1000) {
            return samples;
        }
        short[] trimmed = new short[keptFrames * ch];
        System.arraycopy(samples, startFrame * ch, trimmed, 0, trimmed.length);
        return trimmed;
    }

    static byte[] convertFloat32LeToPcm16(byte[] raw, int offset, int length) {
        int samples = Math.max(0, length / 4);
        if (samples == 0) return new byte[0];
        short[] out = new short[samples];
        for (int i = 0; i < samples; i++) {
            int bits = readLeInt(raw, offset + i * 4);
            float f = Float.intBitsToFloat(bits);
            if (!Float.isFinite(f)) f = 0f;
            float clamped = Math.max(-1.0f, Math.min(1.0f, f));
            out[i] = clampShort(Math.round(clamped * 32767.0f));
        }
        return shortsToBytes(out);
    }

    static byte[] convertPcm24LeToPcm16(byte[] raw, int offset, int length) {
        int samples = Math.max(0, length / 3);
        if (samples == 0) return new byte[0];
        short[] out = new short[samples];
        for (int i = 0; i < samples; i++) {
            int p = offset + i * 3;
            int hi = (raw[p + 1] & 0xFF) | (raw[p + 2] << 8);
            out[i] = clampShort(hi);
        }
        return shortsToBytes(out);
    }

    private static short clampShort(int v) {
        if (v > 31200) return 31200;
        if (v < -31200) return -31200;
        return (short) v;
    }

    private static byte[] shortsToBytes(short[] samples) {
        byte[] out = new byte[samples.length * 2];
        ByteBuffer.wrap(out).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().put(samples);
        return out;
    }

    public boolean play(byte[] rawAudio, String mimeType, float voiceVolume, BooleanSupplier isCancelled) {
        return play(rawAudio, mimeType, voiceVolume,
                DjSettings.getVoiceSpeed(), DjSettings.getVoicePitch(),
                DjSettings.getInterventionStyle(), isCancelled, null, true);
    }

    public boolean play(
            byte[] rawAudio,
            String mimeType,
            float voiceVolume,
            float speed,
            float pitch,
            DjSettings.InterventionStyle style,
            BooleanSupplier isCancelled
    ) {
        return play(rawAudio, mimeType, voiceVolume, speed, pitch, style, isCancelled, null, true);
    }

    public boolean play(
            byte[] rawAudio,
            String mimeType,
            float voiceVolume,
            float speed,
            float pitch,
            DjSettings.InterventionStyle style,
            BooleanSupplier isCancelled,
            VoiceEnvelopeListener envelopeListener
    ) {
        return play(rawAudio, mimeType, voiceVolume, speed, pitch, style, isCancelled, envelopeListener, true);
    }

    /**
     * Plays decoded & broadcast-processed DJ voice through AudioTrack.
     * When {@code applyPlaybackParams} is false (because the TTS provider already applied
     * native speed/pitch like OpenAI, ElevenLabs, or Android TTS), PlaybackParams WSOLA
     * resampling is skipped for maximum vocal naturalness.
     */
    public boolean play(
            byte[] rawAudio,
            String mimeType,
            float voiceVolume,
            float speed,
            float pitch,
            DjSettings.InterventionStyle style,
            BooleanSupplier isCancelled,
            VoiceEnvelopeListener envelopeListener,
            boolean applyPlaybackParams
    ) {
        DecodedPcm decoded = decodeAudio(rawAudio, mimeType);
        if (decoded == null || decoded.pcmBytes.length == 0 || decoded.bitsPerSample != 16) {
            return false;
        }
        byte[] processed = processPcm16(decoded.pcmBytes, decoded.sampleRate, decoded.channels, style);
        int channelMask = decoded.channels >= 2 ? AudioFormat.CHANNEL_OUT_STEREO : AudioFormat.CHANNEL_OUT_MONO;
        int minBuf = AudioTrack.getMinBufferSize(decoded.sampleRate, channelMask, AudioFormat.ENCODING_PCM_16BIT);
        int bufSize = Math.max(minBuf * 2, 8192);

        AudioTrack track = null;
        try {
            AudioAttributes attrs = new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build();
            AudioFormat fmt = new AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(decoded.sampleRate)
                    .setChannelMask(channelMask)
                    .build();
            track = new AudioTrack.Builder()
                    .setAudioAttributes(attrs)
                    .setAudioFormat(fmt)
                    .setBufferSizeInBytes(bufSize)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build();
            if (track.getState() != AudioTrack.STATE_INITIALIZED) {
                return false;
            }
            ownTracks.add(track);
            activeTrack = track;
            track.setVolume(Math.max(0.05f, Math.min(1.0f, voiceVolume)));

            if (applyPlaybackParams) {
                float safeSpeed = Math.max(0.85f, Math.min(1.30f, speed));
                float safePitch = Math.max(0.92f, Math.min(1.12f, pitch));
                if (Math.abs(safeSpeed - 1.0f) > 0.015f || Math.abs(safePitch - 1.0f) > 0.015f) {
                    try {
                        PlaybackParams pp = new PlaybackParams();
                        pp.setSpeed(safeSpeed);
                        pp.setPitch(safePitch);
                        track.setPlaybackParams(pp);
                    } catch (Throwable ignored) {}
                }
            }

            track.play();

            // 2048 bytes = ~42ms at 24kHz mono -> smooth envelope tracking
            int chunkSize = 2048;
            // Small latency-compensation ring buffer (3 chunks ~= 125ms) so sidechain tracks heard voice
            float[] delayRing = new float[3];
            int ringIdx = 0;
            int chunksFed = 0;

            int offset = 0;
            while (offset < processed.length) {
                if (isCancelled != null && isCancelled.getAsBoolean()) {
                    try { track.pause(); track.flush(); } catch (Throwable ignored) {}
                    return false;
                }
                int toWrite = Math.min(chunkSize, processed.length - offset);
                int written = track.write(processed, offset, toWrite);
                if (written <= 0) {
                    return false;
                }
                if (envelopeListener != null) {
                    float energy = computeChunkRmsNormalized(processed, offset, written);
                    float emitEnergy = (chunksFed >= delayRing.length) ? delayRing[ringIdx] : energy * 0.5f;
                    delayRing[ringIdx] = energy;
                    ringIdx = (ringIdx + 1) % delayRing.length;
                    chunksFed++;
                    try { envelopeListener.onVocalEnergy(emitEnergy); } catch (Throwable ignored) {}
                }
                offset += written;
            }

            long writtenFrames = processed.length / (long) (decoded.channels * 2);
            long bufferDrainMs = (bufSize * 1000L) / Math.max(1, decoded.sampleRate * decoded.channels * 2);
            long maxDrainMs = Math.max(220L, Math.min(720L, bufferDrainMs + 260L));
            long waited = 0L;
            int drainStep = 0;
            int lastHead = -1;
            int stalledTicks = 0;
            while (waited < maxDrainMs) {
                if (isCancelled != null && isCancelled.getAsBoolean()) return false;
                if (envelopeListener != null && drainStep < delayRing.length) {
                    float emitEnergy = delayRing[(ringIdx + drainStep) % delayRing.length];
                    try { envelopeListener.onVocalEnergy(emitEnergy); } catch (Throwable ignored) {}
                    drainStep++;
                }
                try {
                    int head = track.getPlaybackHeadPosition();
                    if (writtenFrames > 0L && head >= writtenFrames) {
                        break;
                    }
                    if (waited >= bufferDrainMs && head == lastHead && head > 0) {
                        stalledTicks++;
                        if (stalledTicks >= 3) break;
                    } else {
                        stalledTicks = 0;
                    }
                    lastHead = head;
                } catch (Throwable ignored) {}
                Thread.sleep(28L);
                waited += 28L;
            }
            return true;
        } catch (Throwable t) {
            return false;
        } finally {
            activeTrack = null;
            if (track != null) {
                ownTracks.remove(track);
                try {
                    if (track.getPlayState() == AudioTrack.PLAYSTATE_PLAYING) {
                        track.stop();
                    }
                } catch (Throwable ignored) {}
                try { track.release(); } catch (Throwable ignored) {}
            }
        }
    }

    public void stopImmediately() {
        AudioTrack t = activeTrack;
        if (t != null) {
            try { t.pause(); } catch (Throwable ignored) {}
            try { t.flush(); } catch (Throwable ignored) {}
            try { t.stop(); } catch (Throwable ignored) {}
        }
    }

    /**
     * Generates a lush studio broadcast preview chime (filtered air swell + warm major-9th pad)
     * instead of a harsh 440Hz/554Hz diagnostic beep.
     */
    public static byte[] generateDiagnosticChimeWav(int sampleRate, int durationMs) {
        int sr = Math.max(8000, Math.min(96000, sampleRate));
        int dur = Math.max(400, Math.min(3500, durationMs));
        int totalSamples = (sr * dur) / 1000;
        short[] pcmShorts = new short[totalSamples];

        PinkNoise pink = new PinkNoise(0x73B9D1);
        Biquad sweep = Biquad.bandPass(sr, 600.0, 1.6);
        double p1 = 0.0, p2 = 0.0, p3 = 0.0, p4 = 0.0;
        int stride = Math.max(1, sr / 1200);

        for (int i = 0; i < totalSamples; i++) {
            double p = (double) i / Math.max(1, totalSamples - 1);
            if (i % stride == 0) {
                double hz = 340.0 + 1900.0 * Math.sin(Math.PI * p);
                sweep.setBandPass(sr, hz, 1.5);
            }
            double air = sweep.process(pink.next()) * 0.25 * Math.sin(Math.PI * p);
            p1 += 2.0 * Math.PI * 261.63 / sr; // C4
            p2 += 2.0 * Math.PI * 329.63 / sr; // E4
            p3 += 2.0 * Math.PI * 392.00 / sr; // G4
            p4 += 2.0 * Math.PI * 493.88 / sr; // B4
            double chordEnv = Math.sin(Math.PI * Math.pow(p, 0.72)) * (0.65 + 0.35 * Math.sin(Math.PI * p));
            double chord = (Math.sin(p1) * 0.36 + Math.sin(p2) * 0.26 + Math.sin(p3) * 0.22 + Math.sin(p4) * 0.16)
                    * chordEnv * 0.34;
            pcmShorts[i] = clampShort((int) Math.round(softLimitNormalized(air + chord) * 32767.0));
        }
        return wrapPcmAsWav(shortsToBytes(pcmShorts), sr, 1, 16);
    }

    public static byte[] wrapPcmAsWav(byte[] pcm, int sampleRate, int channels, int bitsPerSample) {
        int byteRate = sampleRate * channels * (bitsPerSample / 8);
        int blockAlign = channels * (bitsPerSample / 8);
        byte[] wav = new byte[44 + pcm.length];
        ByteBuffer bb = ByteBuffer.wrap(wav).order(ByteOrder.LITTLE_ENDIAN);
        bb.put(new byte[]{'R', 'I', 'F', 'F'});
        bb.putInt(36 + pcm.length);
        bb.put(new byte[]{'W', 'A', 'V', 'E'});
        bb.put(new byte[]{'f', 'm', 't', ' '});
        bb.putInt(16);
        bb.putShort((short) 1);
        bb.putShort((short) channels);
        bb.putInt(sampleRate);
        bb.putInt(byteRate);
        bb.putShort((short) blockAlign);
        bb.putShort((short) bitsPerSample);
        bb.put(new byte[]{'d', 'a', 't', 'a'});
        bb.putInt(pcm.length);
        bb.put(pcm);
        return wav;
    }

    private static float computeChunkRmsNormalized(byte[] pcm, int offset, int len) {
        int samples = len / 2;
        if (samples <= 0) return 0f;
        double sumSq = 0.0;
        for (int i = 0; i < samples; i++) {
            int p = offset + i * 2;
            short s = (short) ((pcm[p] & 0xFF) | ((pcm[p + 1] & 0xFF) << 8));
            sumSq += (double) s * (double) s;
        }
        double rms = Math.sqrt(sumSq / samples) / 10000.0;
        return (float) Math.max(0.0, Math.min(1.0, rms));
    }

    private static int readLeShort(byte[] b, int off) {
        return (b[off] & 0xFF) | ((b[off + 1] & 0xFF) << 8);
    }

    private static int readLeInt(byte[] b, int off) {
        return (b[off] & 0xFF)
                | ((b[off + 1] & 0xFF) << 8)
                | ((b[off + 2] & 0xFF) << 16)
                | ((b[off + 3] & 0xFF) << 24);
    }
}
