package app.tikkamasalla.stremio.oneahead.demux;

import java.nio.ByteBuffer;

/**
 * Downmix to mono and windowed-sinc low-pass decimation, block by block with fixed memory. Output
 * samples sit on a fixed time grid (whole multiples of the output period), interpolated from where
 * the decoder's timestamps say that time falls, so a consumer's index is exactly pts * rate. Small
 * jitter moves the anchor slowly; a larger jump restarts the filter and leaves a hole in the output.
 * Input buffers are read in bulk (one copy per 4096 frames), never one sample at a time.
 */
public final class MonoDownsampler implements AudioDecoder.Output {
    /** A timestamp jump above this is a real hole, not rounding. */
    static final long JUMP_US = 30_000;
    private static final long JITTER_US = 2_000;
    private static final int PHASES = 64, ZERO_CROSSINGS = 16, BLOCK = 4096, MAX_SRC_RATE = 192000;
    private static final float CUTOFF = 0.45f;
    /** Source frames read and mixed per step. */
    private static final int CHUNK = 4096;
    /**
     * SP-302 cascade for 48 kHz and 24 kHz sources to 4 kHz output (Track.SR, where Track.prep
     * band-limits to 80-1500 Hz): Stage 1 decimates to 8 kHz with an odd symmetric Kaiser filter
     * (45 taps 6:1 at 48 kHz, 23 taps 3:1 at 24 kHz; fc = 4 kHz, beta = 7.0, >= 69 dB stopband on
     * every band that folds into 0-1500 Hz, zero half-sample phase shift). Stage 2 decimates
     * 8 kHz -> 4 kHz with a 36-tap Kaiser half-band polyphase filter (half = 18, fc = 2 kHz,
     * beta = 6.4; <= 0.006 dB passband ripple 0-1500 Hz, <= 0.02 us delay error, >= 66 dB alias
     * suppression into 0-1500 Hz). At integer-aligned phases (phase == 0 or MID_PHASES), every even
     * offset is zero and odd offsets are symmetric (10 multiplies vs 108 in the old 12 kHz stage).
     */
    private static final int CASCADE_RATE = 48000, MID_RATE = 8000, DEC = 6, DEC_TAPS = 45, MID_PHASES = 512;
    private static final int CASCADE2_RATE = 24000, DEC2 = 3, DEC2_TAPS = 23;
    private static final int STAGE2_HALF = 18;
    private static final double STAGE1_FC = 4000.0, STAGE1_BETA = 7.0;
    private static final double STAGE2_FC = 2000.0, STAGE2_BETA = 6.4;
    private static final float[] DEC_H = decimatorTaps(DEC_TAPS, CASCADE_RATE, STAGE1_FC, STAGE1_BETA);
    private static final float[] DEC2_H = decimatorTaps(DEC2_TAPS, CASCADE2_RATE, STAGE1_FC, STAGE1_BETA);
    /** Source samples kept behind the read point so a creeping anchor still finds its history. */
    private static final int KEEP_EXTRA = 256;

    private final int outRate;
    private final PcmSink sink;
    private final AudioDecoder.Output tap;
    private final short[] out = new short[BLOCK];
    private int outCount;
    private long outPtsUs;

    private final boolean fastCascade;
    private int srcRate;
    private int half;
    private int phases = PHASES;
    private boolean cascade;     // 48 kHz source decimated 6:1 first (24 kHz: 3:1); the final stage then reads an 8 kHz stream
    private boolean cascade2;    // SP-104/SP-302: the cascade's first stage is the 3:1 one of a 24 kHz source
    private int stageRate;       // rate of the stream the final stage reads: srcRate, or MID_RATE in the cascade
    private double stageShift;   // 0 for odd-tap symmetric Stage 1 (centre sits on exact source sample)
    private final float[] decBuf = new float[DEC_TAPS + CHUNK]; // cascade first stage: carried samples, then the new ones
    private int decLen;
    private float[] floats = new float[CHUNK * 2];
    private short[] shorts = new short[CHUNK * 2];
    private int[] ints = new int[0];
    private byte[] bytes24 = new byte[0];
    private float[] kernel; // (phases + 1) rows of 2 * half taps
    private float[] chipTaps; // SPEED-2: hbOdd, then hbCentre, for the native half-band
    private boolean chip;    // SPEED-2: the cascade's loops run in ChipDsp
    private int chipForTest; // 1 native, -1 Java, 0 what ChipDsp says
    private final double[] chipAcc = new double[2];
    private float hbCentre; // Stage-2 phase-0 half-band centre tap (k = STAGE2_HALF - 1)
    private float[] hbOdd;  // Stage-2 phase-0 half-band symmetric odd taps (d = 1, 3, ..., 17)
    private float[] hist;   // source samples, hist[0] is source index histBase
    private int histLen;
    private long histBase;
    private long anchorUs;  // time of source index 0
    private long pushed;    // source samples since the anchor
    private long nextIndex; // grid index of the next output sample
    private long lastPtsUs = Long.MIN_VALUE; // repeated stamps of one lace skip the drift adjust
    private boolean started;
    private long gateFromUs = Long.MIN_VALUE, gateToUs = Long.MAX_VALUE;

    /** @param tap sees the decoder's raw output first; used by the timestamp check. May be null. */
    public MonoDownsampler(int outRate, PcmSink sink, AudioDecoder.Output tap) {
        this(outRate, sink, tap, false);
    }

    /**
     * @param fastCascade true decimates a 48 kHz or 24 kHz source to a 4 kHz output in two stages (8 kHz mid-rate).
     *                    Any other source or output rate takes the single stage whatever this says.
     */
    public MonoDownsampler(int outRate, PcmSink sink, AudioDecoder.Output tap, boolean fastCascade) {
        this.outRate = outRate;
        this.sink = sink;
        this.tap = tap;
        this.fastCascade = fastCascade;
    }

    /** Only samples in [from, to) reach the sink. */
    public void setGate(long fromUs, long toUs) {
        gateFromUs = fromUs;
        gateToUs = toUs;
    }

    /** Centre-energy fractions per 20 ms of source audio (0..127), for 5.1 mixes: the same
     * 20 ms input blocks the bench sidecars use (centre^2 / total^2). Null sink or fewer
     * than 6 channels: nothing is emitted and the detector falls back to the mono path. */
    public interface CenvSink {
        void onCenv(byte[] frac, int count, long ptsUs);
    }

    private CenvSink cenvSink;
    private long cenvPtsUs;
    private double cenvC, cenvT;
    private int cenvN, cenvPer = -1;
    private final byte[] cenvBuf = new byte[64];
    private int cenvCount;

    public void setCenvSink(CenvSink sink) {
        cenvSink = sink;
    }

    /** Drops all state; the next buffer starts a new stretch. */
    public void reset() {
        started = false;
        lastPtsUs = Long.MIN_VALUE;
        outCount = 0;
        histLen = 0;
        cenvC = 0;
        cenvT = 0;
        cenvN = 0;
        cenvCount = 0;
    }

    @Override
    public void onDecoded(ByteBuffer pcm, int encoding, int channels, int sampleRate, long ptsUs) throws DemuxException {
        if (sampleRate <= 0 || sampleRate > MAX_SRC_RATE || channels <= 0) {
            throw new DemuxException(DemuxException.Kind.DECODER_FAILED, "bad output format " + sampleRate + "/" + channels);
        }
        if (encoding != AudioDecoder.PCM_16BIT && encoding != AudioDecoder.PCM_FLOAT && encoding != AudioDecoder.PCM_32BIT
                && encoding != 21) {
            throw new DemuxException(DemuxException.Kind.DECODER_FAILED, "bad output encoding " + encoding);
        }
        if (tap != null) tap.onDecoded(pcm, encoding, channels, sampleRate, ptsUs);
        if (sampleRate != srcRate) {
            flushBlock();
            buildKernel(sampleRate);
            started = false;
        }
        int width = encoding == AudioDecoder.PCM_16BIT ? 2 : encoding == 21 ? 3 : 4;
        int frames = (pcm.limit() - pcm.position()) / (width * channels);
        if (frames == 0) return;
        if (!started) {
            start(ptsUs);
        } else if (ptsUs != lastPtsUs) {
            long drift = ptsUs - (anchorUs + Math.round(pushed * 1e6 / srcRate));
            if (Math.abs(drift) > JUMP_US) {
                flushBlock();
                start(ptsUs);
            } else {
                // The decoder's clock wins over our count. Matroska stamps are rounded to the
                // millisecond: that jitter is followed slowly, anything larger at once.
                anchorUs += Math.abs(drift) > JITTER_US ? drift : drift / 64;
            }
        }
        lastPtsUs = ptsUs;
        int at = pcm.position();
        if (cascade && !chip && chipForTest == 0) chip = ChipDsp.on(); // the library may finish loading in mid sound
        boolean direct16 = chip && encoding == AudioDecoder.PCM_16BIT && pcm.isDirect() && pcm.order() == java.nio.ByteOrder.nativeOrder();
        boolean fused16 = cascade && encoding == AudioDecoder.PCM_16BIT && (channels == 1 || channels == 2);
        for (int done = 0; done < frames; ) {
            int take = Math.min(frames - done, CHUNK);
            if (!cascade) take = Math.min(take, hist.length - histLen);
            if (direct16) {
                int from = at + done * width * channels, dec = cascade2 ? DEC2 : DEC;
                if (cenvSink != null && channels >= 6) cenvChip(pcm, from, take, channels);
                if (decLen + take > decBuf.length || histLen + take / dec + 1 > hist.length) { // native code checks no bounds
                    throw new DemuxException(DemuxException.Kind.DECODER_FAILED, "chipdsp room " + histLen);
                }
                int o = ChipDsp.mixDecimate(pcm, from, take, channels, decBuf, decLen, hist, histLen,
                        cascade2 ? DEC2_H : DEC_H, cascade2 ? DEC2_TAPS : DEC_TAPS, dec);
                if (o < 0) throw new DemuxException(DemuxException.Kind.DECODER_FAILED, "chipdsp " + channels);
                decLen += take - (o - histLen) * dec;
                histLen = o;
            } else if (fused16) {
                mixShort16Direct(pcm, at + done * width * channels, take, channels, decBuf, decLen);
                if (cascade2) decimate2(take);
                else decimate(take);
            } else {
                toFloats(pcm, at + done * width * channels, take * channels, encoding);
                if (cenvSink != null && channels >= 6) cenv(take, channels);
                if (cascade) {
                    mixDown(take, channels, decBuf, decLen);
                    if (cascade2) decimate2(take);
                    else decimate(take);
                } else {
                    mixDown(take, channels, hist, histLen);
                    histLen += take;
                }
            }
            pushed += take;
            done += take;
            if (cascade) produceCascade();
            else produce();
            compact();
        }
    }

    /** Fused 16-bit mono/stereo read + mix straight into dst[off..off+frames), skipping floats[] and mixBuf[]. */
    private void mixShort16Direct(ByteBuffer b, int at, int frames, int channels, float[] dst, int off) {
        int n = frames * channels;
        if (shorts.length < n) shorts = new short[n];
        ByteBuffer d = b.duplicate();
        d.order(b.order());
        d.position(at);
        d.limit(at + 2 * n);
        d.asShortBuffer().get(shorts, 0, n);
        short[] s = shorts;
        if (channels == 1) {
            final float scale = 1f / 32768f;
            for (int i = 0; i < frames; i++) dst[off + i] = s[i] * scale;
        } else {
            // (1f / 65536f) is exact power-of-2 scaling matching 0.5f * (L * (1f/32768f) + R * (1f/32768f)).
            final float scale = 1f / 65536f;
            for (int i = 0, j = 0; i < frames; i++, j += 2) dst[off + i] = (s[j] + s[j + 1]) * scale;
        }
    }

    /** n interleaved samples at byte offset at, converted to floats in full scale +-1, one bulk copy. */
    private void toFloats(ByteBuffer b, int at, int n, int encoding) {
        if (floats.length < n) floats = new float[n];
        ByteBuffer d = b.duplicate();
        d.order(b.order());
        if (encoding == AudioDecoder.PCM_16BIT) {
            if (shorts.length < n) shorts = new short[n];
            d.position(at);
            d.limit(at + 2 * n);
            d.asShortBuffer().get(shorts, 0, n);
            for (int i = 0; i < n; i++) floats[i] = shorts[i] * (1f / 32768f);
        } else if (encoding == AudioDecoder.PCM_FLOAT) {
            d.position(at);
            d.limit(at + 4 * n);
            d.asFloatBuffer().get(floats, 0, n);
        } else if (encoding == 21) {
            // Little-endian packed 24-bit: one bulk byte[] copy, then a sample loop.
            if (bytes24.length < 3 * n) bytes24 = new byte[3 * n];
            d.position(at);
            d.limit(at + 3 * n);
            d.get(bytes24, 0, 3 * n);
            for (int i = 0, o = 0; i < n; i++, o += 3) {
                int v = ((bytes24[o] & 0xFF) << 8) | ((bytes24[o + 1] & 0xFF) << 16) | (bytes24[o + 2] << 24);
                floats[i] = v / 2147483648f;
            }
        } else {
            if (ints.length < n) ints = new int[n];
            d.position(at);
            d.limit(at + 4 * n);
            d.asIntBuffer().get(ints, 0, n);
            for (int i = 0; i < n; i++) floats[i] = ints[i] / 2147483648f;
        }
    }

    /** Equal-power-free mix of the interleaved floats: weights sum to 1 so it cannot clip; LFE is left out. */
    private void mixDown(int frames, int channels, float[] dst, int off) {
        float[] f = floats;
        if (channels == 1) {
            System.arraycopy(f, 0, dst, off, frames);
        } else if (channels == 2) {
            for (int i = 0; i < frames; i++) dst[off + i] = 0.5f * (f[2 * i] + f[2 * i + 1]);
        } else if (channels >= 6) { // FL FR C LFE BL BR ...
            for (int i = 0; i < frames; i++) {
                int o = i * channels;
                float front = f[o] + f[o + 1];
                float rear = f[o + 4] + f[o + 5];
                dst[off + i] = 0.3f * front + 0.3f * f[o + 2] + 0.05f * rear;
            }
        } else {
            for (int i = 0; i < frames; i++) {
                int o = i * channels;
                float sum = 0;
                for (int c = 0; c < channels; c++) sum += f[o + c];
                dst[off + i] = sum / channels;
            }
        }
    }

    /** Cascade first stage (48 kHz -> 8 kHz, 6:1, 45-tap odd symmetric): new samples already sit at decBuf[decLen..]. */
    private void decimate(int n) {
        float[] x = decBuf, h = DEC_H, out = hist;
        final int halfPairs = DEC_TAPS / 2; // 22 symmetric pairs + centre tap h[22]
        final float hc = h[halfPairs];
        int total = decLen + n, o = histLen, p = 0;
        for (; p + DEC_TAPS <= total; p += DEC) {
            float a0 = hc * x[p + halfPairs], a1 = 0, a2 = 0, a3 = 0;
            int k = 0;
            for (; k + 4 <= halfPairs; k += 4) {
                a0 += h[k] * (x[p + k] + x[p + DEC_TAPS - 1 - k]);
                a1 += h[k + 1] * (x[p + k + 1] + x[p + DEC_TAPS - 2 - k]);
                a2 += h[k + 2] * (x[p + k + 2] + x[p + DEC_TAPS - 3 - k]);
                a3 += h[k + 3] * (x[p + k + 3] + x[p + DEC_TAPS - 4 - k]);
            }
            for (; k < halfPairs; k++) a0 += h[k] * (x[p + k] + x[p + DEC_TAPS - 1 - k]);
            out[o++] = (a0 + a1) + (a2 + a3);
        }
        histLen = o;
        decLen = total - p;
        System.arraycopy(x, p, x, 0, decLen);
    }

    /** Cascade first stage (24 kHz -> 8 kHz, 3:1, 23-tap odd symmetric): new samples already sit at decBuf[decLen..]. */
    private void decimate2(int n) {
        float[] x = decBuf, h = DEC2_H, out = hist;
        final int halfPairs = DEC2_TAPS / 2; // 11 symmetric pairs + centre tap h[11]
        final float hc = h[halfPairs];
        int total = decLen + n, o = histLen, p = 0;
        for (; p + DEC2_TAPS <= total; p += DEC2) {
            float a0 = hc * x[p + halfPairs], a1 = 0, a2 = 0, a3 = 0;
            int k = 0;
            for (; k + 4 <= halfPairs; k += 4) {
                a0 += h[k] * (x[p + k] + x[p + DEC2_TAPS - 1 - k]);
                a1 += h[k + 1] * (x[p + k + 1] + x[p + DEC2_TAPS - 2 - k]);
                a2 += h[k + 2] * (x[p + k + 2] + x[p + DEC2_TAPS - 3 - k]);
                a3 += h[k + 3] * (x[p + k + 3] + x[p + DEC2_TAPS - 4 - k]);
            }
            for (; k < halfPairs; k++) a0 += h[k] * (x[p + k] + x[p + DEC2_TAPS - 1 - k]);
            out[o++] = (a0 + a1) + (a2 + a3);
        }
        histLen = o;
        decLen = total - p;
        System.arraycopy(x, p, x, 0, decLen);
    }

    private static float dot(float[] a, int ao, float[] b, int bo, int n) {
        float s0 = 0, s1 = 0, s2 = 0, s3 = 0;
        int k = 0;
        for (; k + 4 <= n; k += 4) {
            s0 += a[ao + k] * b[bo + k];
            s1 += a[ao + k + 1] * b[bo + k + 1];
            s2 += a[ao + k + 2] * b[bo + k + 2];
            s3 += a[ao + k + 3] * b[bo + k + 3];
        }
        for (; k < n; k++) s0 += a[ao + k] * b[bo + k];
        return (s0 + s1) + (s2 + s3);
    }

    /** Half-band Stage-2 dot product at integer-aligned phase (9 symmetric odd pairs + centre tap). */
    private float hbDot(float[] a, int c) {
        float[] h = hbOdd;
        float s0 = hbCentre * a[c] + h[0] * (a[c - 1] + a[c + 1]) + h[4] * (a[c - 9] + a[c + 9]) + h[8] * (a[c - 17] + a[c + 17]);
        float s1 = h[1] * (a[c - 3] + a[c + 3]) + h[5] * (a[c - 11] + a[c + 11]);
        float s2 = h[2] * (a[c - 5] + a[c + 5]) + h[6] * (a[c - 13] + a[c + 13]);
        float s3 = h[3] * (a[c - 7] + a[c + 7]) + h[7] * (a[c - 15] + a[c + 15]);
        return (s0 + s1) + (s2 + s3);
    }

    /** Centre fraction per 20 ms source block: sum(C^2)/sum(all^2), same blocks as the bench. Reads the floats of the step. */
    private void cenv(int frames, int channels) {
        if (cenvPer < 0 || srcRate <= 0) return;
        float[] f = floats;
        for (int i = 0; i < frames; i++) {
            int o = i * channels;
            float c = f[o + 2];
            float e = 0;
            for (int ch = 0; ch < channels; ch++) {
                float v = f[o + ch];
                e += v * v;
            }
            if (cenvN == 0) cenvPtsUs = anchorUs + (pushed + i) * 1000000L / srcRate;
            cenvC += c * c;
            cenvT += e;
            if (++cenvN >= cenvPer) endCenvBlock();
        }
    }

    /** SPEED-2: {@link #cenv} on 16-bit sound straight from the decoder's buffer, one 20 ms block per native call. */
    private void cenvChip(ByteBuffer pcm, int at, int frames, int channels) {
        if (cenvPer < 0 || srcRate <= 0) return;
        for (int i = 0; i < frames; ) {
            if (cenvN == 0) cenvPtsUs = anchorUs + (pushed + i) * 1000000L / srcRate;
            int m = Math.min(frames - i, cenvPer - cenvN);
            chipAcc[0] = cenvC;
            chipAcc[1] = cenvT;
            ChipDsp.centre(pcm, at + 2 * channels * i, m, channels, chipAcc);
            cenvC = chipAcc[0];
            cenvT = chipAcc[1];
            cenvN += m;
            i += m;
            if (cenvN >= cenvPer) endCenvBlock();
        }
    }

    /** Only gated full bins are emitted (preroll and a trailing partial are dropped). */
    private void endCenvBlock() {
        if (cenvPtsUs >= gateFromUs && cenvPtsUs < gateToUs) {
            int v = (int) Math.round(127 * cenvC / Math.max(cenvT, 1e-9));
            cenvBuf[cenvCount++] = (byte) Math.max(0, Math.min(127, v));
            if (cenvCount == cenvBuf.length) flushCenv();
        }
        cenvC = 0;
        cenvT = 0;
        cenvN = 0;
    }

    private void flushCenv() {
        if (cenvCount > 0 && cenvSink != null) cenvSink.onCenv(cenvBuf, cenvCount, cenvPtsUs);
        cenvCount = 0;
    }

    private void start(long ptsUs) {
        anchorUs = ptsUs;
        pushed = 0;
        histBase = -half;
        histLen = half; // Silence before the stretch: the kernel centres on the first sample.
        java.util.Arrays.fill(hist, 0, histLen, 0f);
        decLen = (cascade2 ? DEC2_TAPS : DEC_TAPS) / 2; // odd-tap centre sits on source sample 0
        java.util.Arrays.fill(decBuf, 0, decLen, 0f);
        nextIndex = -Math.floorDiv(-ptsUs * outRate, 1_000_000L); // First grid point at or after the stretch.
        started = true;
    }

    private double gridUs() {
        return nextIndex * 1e6 / outRate;
    }

    /** Source index the next output sample falls on. */
    private double nextPos() {
        return (gridUs() - anchorUs) * stageRate / 1e6 - stageShift;
    }

    /**
     * Fast constant-step Stage-2 loop for cascade (stageRate = 8000, outRate = 4000, exact step = 2,
     * grid timestamp = nextIndex * 250 us). Computes phase and bounds once per chunk and skips
     * filtering for out-of-gate preroll samples.
     */
    private void produceCascade() throws DemuxException {
        double pos0 = nextPos();
        int centre0 = (int) Math.floor(pos0);
        int last0 = centre0 + half;
        if (last0 - histBase >= histLen) return;
        // Handle rare anchor creep behind histBase via general path until in-bounds.
        while (centre0 - half + 1 < histBase) {
            if (last0 - histBase >= histLen) return;
            int phase = (int) Math.round((pos0 - centre0) * phases);
            int row = phase * 2 * half;
            float sum = dot(hist, 0, kernel, row, 2 * half);
            emit(sum, nextIndex * 250L);
            nextIndex++;
            pos0 = nextPos();
            centre0 = (int) Math.floor(pos0);
            last0 = centre0 + half;
        }
        if (last0 - histBase >= histLen) return;
        int count = (int) ((histBase + histLen - 1 - last0) / 2) + 1;
        int phase = (int) Math.round((pos0 - centre0) * phases);
        int h = (int) (centre0 - half + 1 - histBase);
        final float[] a = hist;
        final short[] outBuf = out;
        final long gFrom = gateFromUs, gTo = gateToUs;
        if (chip) {
            produceChip(h, phase, count);
            return;
        }
        if (phase == 0 || phase == phases) {
            int c = h + half - 1 + (phase == phases ? 1 : 0);
            for (int j = 0; j < count; j++, c += 2) {
                long ptsUs = nextIndex * 250L;
                nextIndex++;
                if (ptsUs < gFrom || ptsUs >= gTo) {
                    flushBlock();
                    continue;
                }
                float sum = hbDot(a, c);
                if (outCount == 0) outPtsUs = ptsUs;
                int v = Math.round(sum * 32767f);
                outBuf[outCount++] = (short) (v > 32767 ? 32767 : v < -32768 ? -32768 : v);
                if (outCount == BLOCK) flushBlock();
            }
        } else {
            final int taps = 2 * half;
            final int row = phase * taps;
            final float[] k = kernel;
            for (int j = 0; j < count; j++, h += 2) {
                long ptsUs = nextIndex * 250L;
                nextIndex++;
                if (ptsUs < gFrom || ptsUs >= gTo) {
                    flushBlock();
                    continue;
                }
                float sum = dot(a, h, k, row, taps);
                if (outCount == 0) outPtsUs = ptsUs;
                int v = Math.round(sum * 32767f);
                outBuf[outCount++] = (short) (v > 32767 ? 32767 : v < -32768 ? -32768 : v);
                if (outCount == BLOCK) flushBlock();
            }
        }
    }

    /** SPEED-2: the two loops of {@link #produceCascade}, a run of samples inside the gate per native call. */
    private void produceChip(int h, int phase, int count) throws DemuxException {
        boolean whole = phase == 0 || phase == phases;
        int centre = h + half - 1 + (phase == phases ? 1 : 0);
        for (int j = 0; j < count; ) {
            long ptsUs = nextIndex * 250L;
            if (ptsUs < gateFromUs || ptsUs >= gateToUs) {
                flushBlock();
                nextIndex++;
                j++;
                continue;
            }
            int run = Math.min(count - j, BLOCK - outCount);
            if (gateToUs < ptsUs + 250L * run) run = (int) ((gateToUs - ptsUs + 249) / 250); // no overflow with an open gate and a time under 0
            if (outCount == 0) outPtsUs = ptsUs;
            if (whole) ChipDsp.halfBand(hist, centre + 2 * j, run, chipTaps, out, outCount);
            else ChipDsp.fir36(hist, h + 2 * j, run, kernel, phase * 2 * half, out, outCount);
            outCount += run;
            nextIndex += run;
            j += run;
            if (outCount == BLOCK) flushBlock();
        }
    }

    /**
     * SPEED-2 self check at load: made-up 5.1 and stereo sound through the Java and the native loops. Null when every
     * sample and every centre fraction is the same, else what differs.
     */
    static String nativeDiffers() throws DemuxException {
        for (int channels = 2; channels <= 6; channels += 4) {
            for (int rate = 24000; rate <= 48000; rate += 24000) {
                java.io.ByteArrayOutputStream[] got = new java.io.ByteArrayOutputStream[2];
                for (int way = 0; way < 2; way++) {
                    final java.io.ByteArrayOutputStream sink = got[way] = new java.io.ByteArrayOutputStream();
                    MonoDownsampler d = new MonoDownsampler(4000, (mono, count, sr, pts) -> {
                        for (int i = 0; i < count; i++) {
                            sink.write(mono[i] >> 8);
                            sink.write(mono[i]);
                        }
                    }, null, true);
                    d.chipForTest = way == 0 ? -1 : 1;
                    d.setCenvSink((frac, count, pts) -> sink.write(frac, 0, count));
                    int seed = 12345;
                    ByteBuffer b = ByteBuffer.allocateDirect(2 * channels * 1024).order(java.nio.ByteOrder.nativeOrder());
                    for (int f = 0; f < 4; f++) {
                        for (int i = 0; i < 1024 * channels; i++) {
                            seed = seed * 1103515245 + 12345;
                            b.putShort(2 * i, (short) (seed >> 16));
                        }
                        // Millisecond stamps: the second stage runs at whole and at broken phases.
                        d.onDecoded(b, AudioDecoder.PCM_16BIT, channels, rate, Math.round(f * 1024e3 / rate) * 1000L);
                    }
                    d.flushBlock();
                }
                if (!java.util.Arrays.equals(got[0].toByteArray(), got[1].toByteArray())) return "resampler-" + channels + "-" + rate;
            }
        }
        return null;
    }

    private void produce() throws DemuxException {
        while (true) {
            double pos = nextPos();
            int centre = (int) Math.floor(pos);
            int last = centre + half; // Highest source index the kernel touches.
            if (last - histBase >= histLen) return;
            int phase = (int) Math.round((pos - centre) * phases);
            int row = phase * 2 * half;
            int first = centre - half + 1;
            int h = Math.max(0, (int) (first - histBase)); // The anchor can creep back past what was kept.
            float sum = 0;
            for (int k = 0; k < 2 * half; k++) sum += hist[h + k] * kernel[row + k];
            emit(sum, Math.round(gridUs()));
            nextIndex++;
        }
    }

    private void emit(float value, long ptsUs) throws DemuxException {
        if (ptsUs < gateFromUs || ptsUs >= gateToUs) {
            flushBlock();
            return;
        }
        if (outCount == 0) outPtsUs = ptsUs;
        int v = Math.round(value * 32767f);
        out[outCount++] = (short) Math.max(-32768, Math.min(32767, v));
        if (outCount == BLOCK) flushBlock();
    }

    /** Hands over what is pending. Called at stretch ends and when the window is finished. */
    public void flushBlock() throws DemuxException {
        if (outCount > 0) sink.onPcm(out, outCount, outRate, outPtsUs);
        outCount = 0;
        cenvC = 0; // a trailing partial 20 ms bin is dropped, like the bench sidecars
        cenvT = 0;
        cenvN = 0;
        flushCenv();
    }

    private void compact() {
        long keep = (long) Math.floor(nextPos()) - half + 1 - KEEP_EXTRA;
        int drop = (int) (keep - histBase);
        if (drop <= 0) return;
        drop = Math.min(drop, histLen);
        System.arraycopy(hist, drop, hist, 0, histLen - drop);
        histLen -= drop;
        histBase += drop;
    }

    private void buildKernel(int rate) {
        srcRate = rate;
        cenvPer = Math.max(1, rate / 50); // 20 ms source blocks
        cascade2 = fastCascade && rate == CASCADE2_RATE && outRate == 4000;
        cascade = cascade2 || (fastCascade && rate == CASCADE_RATE && outRate == 4000);
        stageRate = cascade ? MID_RATE : rate;
        stageShift = 0;
        phases = cascade ? MID_PHASES : PHASES;
        if (cascade) {
            half = STAGE2_HALF;
            double i0 = bessel0(STAGE2_BETA);
            kernel = new float[(phases + 1) * 2 * half];
            for (int p = 0; p <= phases; p++) {
                double frac = (double) p / phases, gain = 0;
                int row = p * 2 * half;
                for (int k = 0; k < 2 * half; k++) {
                    double x = k - half + 1 - frac;
                    double arg = 2 * STAGE2_FC / stageRate * x;
                    double sinc = Math.abs(arg) < 1e-9 ? 1 : Math.sin(Math.PI * arg) / (Math.PI * arg);
                    double r = x / half;
                    double w = Math.abs(r) >= 1.0 ? 0 : bessel0(STAGE2_BETA * Math.sqrt(Math.max(0, 1 - r * r))) / i0;
                    double v = sinc * w;
                    kernel[row + k] = (float) v;
                    gain += v;
                }
                for (int k = 0; k < 2 * half; k++) kernel[row + k] = (float) (kernel[row + k] / gain);
            }
            hbCentre = kernel[half - 1];
            hbOdd = new float[half / 2];
            for (int m = 0; m < hbOdd.length; m++) hbOdd[m] = kernel[half - 1 - (2 * m + 1)];
            chipTaps = java.util.Arrays.copyOf(hbOdd, hbOdd.length + 1);
            chipTaps[hbOdd.length] = hbCentre;
        } else {
            double cutoff = CUTOFF * Math.min(outRate, stageRate);
            half = (int) Math.ceil(ZERO_CROSSINGS * stageRate / (2 * cutoff));
            kernel = new float[(phases + 1) * 2 * half];
            for (int p = 0; p <= phases; p++) {
                double frac = (double) p / phases, gain = 0;
                int row = p * 2 * half;
                for (int k = 0; k < 2 * half; k++) {
                    double x = k - half + 1 - frac; // Distance from the output point, in stage samples.
                    double arg = 2 * cutoff / stageRate * x;
                    double sinc = Math.abs(arg) < 1e-9 ? 1 : Math.sin(Math.PI * arg) / (Math.PI * arg);
                    double w = Math.abs(x) >= half ? 0 : 0.42 + 0.5 * Math.cos(Math.PI * x / half) + 0.08 * Math.cos(2 * Math.PI * x / half);
                    double v = sinc * w;
                    kernel[row + k] = (float) v;
                    gain += v;
                }
                for (int k = 0; k < 2 * half; k++) kernel[row + k] = (float) (kernel[row + k] / gain);
            }
            hbOdd = null;
        }
        chip = cascade && (chipForTest == 0 ? ChipDsp.on() : chipForTest > 0);
        hist = new float[2 * half + KEEP_EXTRA + 16384];
        histLen = 0;
    }

    /**
     * Distinct symmetric taps of a cascade's Kaiser first stage, DC gain 1: for odd taps returns
     * (taps + 1) / 2 values where [0..taps/2-1] are mirrored pair weights and [taps/2] is the centre tap.
     */
    private static float[] decimatorTaps(int taps, int rate, double fcHz, double beta) {
        double fc = fcHz / rate, centre = (taps - 1) / 2.0, i0 = bessel0(beta), sum = 0;
        double[] h = new double[taps];
        for (int k = 0; k < taps; k++) {
            double x = k - centre, r = x / centre;
            double sinc = Math.abs(x) < 1e-9 ? 2 * fc : Math.sin(2 * Math.PI * fc * x) / (Math.PI * x);
            h[k] = sinc * bessel0(beta * Math.sqrt(Math.max(0, 1 - r * r))) / i0;
            sum += h[k];
        }
        float[] half = new float[(taps + 1) / 2];
        for (int k = 0; k < half.length; k++) half[k] = (float) (h[k] / sum);
        return half;
    }

    private static double bessel0(double x) {
        double term = 1, sum = 1, q = x * x / 4;
        for (int k = 1; k < 60; k++) {
            term *= q / ((double) k * k);
            sum += term;
        }
        return sum;
    }
}
