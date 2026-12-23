package app.tikkamasalla.stremio.liveear;

import app.tikkamasalla.stremio.oneahead.demux.AudioDecoder;
import app.tikkamasalla.stremio.oneahead.demux.DemuxException;
import app.tikkamasalla.stremio.oneahead.demux.PcmAudioDecoder;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.nio.ShortBuffer;

/**
 * Multichannel-to-mono mix in front of the downsampler (live-ear thread only).
 * The downsampler would otherwise convert every channel to float at the source
 * rate before mixing; here only the mixed mono stream reaches it. The weights are
 * exactly the detector path's (MonoDownsampler.mixDown, which builds the stored
 * templates), so live fingerprints stay comparable with stored ones: for 6+
 * channels 0.3*(L+R) + 0.3*C + 0.05*(surrounds), LFE left out; for 3-5 channels
 * the plain per-channel average. Front-only mixing was measured on the cascade
 * comparability signal and rejected: NCC 0.942 and RMS ratio 1.142 against the
 * detector mix, below the 0.95 / 0.9-1.1 test thresholds; this mix measures
 * NCC 1.0000 at RMS ratio 1.000. Stereo and mono pass through untouched.
 * All scratch is reused across buffers; nothing is allocated per buffer beyond
 * a one-time grow when a larger buffer arrives.
 */
final class LiveEarMonoMix implements AudioDecoder.Output {
    private final AudioDecoder.Output next;
    private short[] shorts = new short[8192];
    private float[] floats = new float[8192];
    private int[] ints = new int[0];
    private byte[] bytes24 = new byte[0];
    private byte[] bytes8 = new byte[0];
    private ByteBuffer monoBuf = ByteBuffer.allocate(8192).order(ByteOrder.nativeOrder());

    LiveEarMonoMix(AudioDecoder.Output next) {
        this.next = next;
    }

    @Override
    public void onDecoded(ByteBuffer pcm, int encoding, int channels, int sampleRate, long ptsUs)
            throws DemuxException {
        if (channels <= 2) {
            next.onDecoded(pcm, encoding, channels, sampleRate, ptsUs);
            return;
        }
        int width;
        if (encoding == AudioDecoder.PCM_16BIT) {
            width = 2;
        } else if (encoding == AudioDecoder.PCM_FLOAT || encoding == AudioDecoder.PCM_32BIT) {
            width = 4;
        } else if (encoding == LiveEarCodec.ENCODING_PCM_24BIT_PACKED) {
            width = 3;
        } else if (encoding == PcmAudioDecoder.ENCODING_PCM_8BIT) {
            width = 1;
        } else {
            // Unknown encoding: let the downsampler raise its usual error.
            next.onDecoded(pcm, encoding, channels, sampleRate, ptsUs);
            return;
        }
        int frames = (pcm.limit() - pcm.position()) / (width * channels);
        if (frames == 0) return;
        if (monoBuf.capacity() < frames * 2) {
            monoBuf = ByteBuffer.allocate(frames * 2).order(ByteOrder.nativeOrder());
        }
        monoBuf.clear();
        ByteBuffer d = pcm.duplicate();
        d.order(pcm.order());
        int at = pcm.position();
        if (encoding == AudioDecoder.PCM_16BIT) {
            int n = frames * channels;
            if (shorts.length < n) shorts = new short[n];
            d.position(at);
            d.limit(at + 2 * n);
            ShortBuffer sb = d.asShortBuffer();
            sb.get(shorts, 0, n);
            for (int i = 0; i < frames; i++) {
                int o = i * channels;
                float m;
                if (channels >= 6) {
                    m = 0.3f * (shorts[o] + shorts[o + 1]) + 0.3f * shorts[o + 2]
                            + 0.05f * (shorts[o + 4] + shorts[o + 5]);
                    m /= 32768f;
                } else {
                    float sum = 0;
                    for (int c = 0; c < channels; c++) sum += shorts[o + c];
                    m = (sum / channels) / 32768f;
                }
                monoBuf.putShort(clamp(m));
            }
        } else if (encoding == AudioDecoder.PCM_FLOAT) {
            int n = frames * channels;
            if (floats.length < n) floats = new float[n];
            d.position(at);
            d.limit(at + 4 * n);
            FloatBuffer fb = d.asFloatBuffer();
            fb.get(floats, 0, n);
            for (int i = 0; i < frames; i++) {
                monoBuf.putShort(clamp(mixFloat(i, channels)));
            }
        } else if (encoding == AudioDecoder.PCM_32BIT) {
            int n = frames * channels;
            if (ints.length < n) ints = new int[n];
            if (floats.length < n) floats = new float[n];
            d.position(at);
            d.limit(at + 4 * n);
            IntBuffer ib = d.asIntBuffer();
            ib.get(ints, 0, n);
            for (int i = 0; i < n; i++) floats[i] = ints[i] / 2147483648f;
            for (int i = 0; i < frames; i++) {
                monoBuf.putShort(clamp(mixFloat(i, channels)));
            }
        } else if (encoding == LiveEarCodec.ENCODING_PCM_24BIT_PACKED) {
            mix24Packed(d, at, frames, channels);
        } else {
            mix8Bit(d, at, frames, channels);
        }
        monoBuf.flip();
        next.onDecoded(monoBuf, AudioDecoder.PCM_16BIT, 1, sampleRate, ptsUs);
    }

    /**
     * AU-16 #M1: compacts high-bandwidth raw PCM (e.g. 7.1 24-bit = 24 B/frame = 1.15 MB/s) into
     * native-endian mono 16-bit PCM (2 B/frame = 96 KB/s, 12x smaller) before queuing in LiveEar's
     * FIFO, using the exact same channel weights as {@link #mixFloat}. Returns null when the input
     * is already small (<=4 B/frame), unaligned, or has an unknown encoding.
     */
    static byte[] compactRawPcmToMono16(byte[] src, int pcmEncoding, int channels) {
        if (src == null || channels <= 0) return null;
        int width;
        switch (pcmEncoding) {
            case PcmAudioDecoder.ENCODING_PCM_8BIT: width = 1; break;
            case PcmAudioDecoder.ENCODING_PCM_16BIT:
            case PcmAudioDecoder.ENCODING_PCM_16BIT_BIG_ENDIAN: width = 2; break;
            case PcmAudioDecoder.ENCODING_PCM_24BIT:
            case PcmAudioDecoder.ENCODING_PCM_24BIT_PACKED:
            case PcmAudioDecoder.ENCODING_PCM_24BIT_BIG_ENDIAN: width = 3; break;
            case PcmAudioDecoder.ENCODING_PCM_32BIT:
            case PcmAudioDecoder.ENCODING_PCM_32BIT_ANDROID:
            case PcmAudioDecoder.ENCODING_PCM_32BIT_BIG_ENDIAN:
            case PcmAudioDecoder.ENCODING_PCM_FLOAT:
            case PcmAudioDecoder.ENCODING_PCM_FLOAT_BIG_ENDIAN: width = 4; break;
            default: return null;
        }
        int frameBytes = width * channels;
        if (frameBytes <= 4 || src.length < frameBytes || (src.length % frameBytes) != 0) return null;
        int frames = src.length / frameBytes;
        byte[] out = new byte[frames * 2];
        boolean leOut = ByteOrder.nativeOrder() == ByteOrder.LITTLE_ENDIAN;
        for (int f = 0; f < frames; f++) {
            int base = f * frameBytes;
            float m;
            if (channels >= 6) {
                float fl = readRawSample(src, base, pcmEncoding);
                float fr = readRawSample(src, base + width, pcmEncoding);
                float c  = readRawSample(src, base + 2 * width, pcmEncoding);
                float bl = readRawSample(src, base + 4 * width, pcmEncoding);
                float br = readRawSample(src, base + 5 * width, pcmEncoding);
                m = 0.3f * (fl + fr) + 0.3f * c + 0.05f * (bl + br);
            } else {
                float sum = 0f;
                for (int ch = 0; ch < channels; ch++) {
                    sum += readRawSample(src, base + ch * width, pcmEncoding);
                }
                m = sum / channels;
            }
            short s = clamp(m);
            int o = f * 2;
            if (leOut) {
                out[o] = (byte) (s & 0xFF);
                out[o + 1] = (byte) ((s >> 8) & 0xFF);
            } else {
                out[o] = (byte) ((s >> 8) & 0xFF);
                out[o + 1] = (byte) (s & 0xFF);
            }
        }
        return out;
    }

    private static float readRawSample(byte[] b, int o, int enc) {
        switch (enc) {
            case PcmAudioDecoder.ENCODING_PCM_8BIT:
                return ((b[o] & 0xFF) - 128) / 128f;
            case PcmAudioDecoder.ENCODING_PCM_16BIT: {
                short v = (short) ((b[o] & 0xFF) | (b[o + 1] << 8));
                return v / 32768f;
            }
            case PcmAudioDecoder.ENCODING_PCM_16BIT_BIG_ENDIAN: {
                short v = (short) ((b[o] << 8) | (b[o + 1] & 0xFF));
                return v / 32768f;
            }
            case PcmAudioDecoder.ENCODING_PCM_24BIT:
            case PcmAudioDecoder.ENCODING_PCM_24BIT_PACKED: {
                int v = ((b[o] & 0xFF) << 8) | ((b[o + 1] & 0xFF) << 16) | (b[o + 2] << 24);
                return v / 2147483648f;
            }
            case PcmAudioDecoder.ENCODING_PCM_24BIT_BIG_ENDIAN: {
                int v = (b[o] << 24) | ((b[o + 1] & 0xFF) << 16) | ((b[o + 2] & 0xFF) << 8);
                return v / 2147483648f;
            }
            case PcmAudioDecoder.ENCODING_PCM_32BIT:
            case PcmAudioDecoder.ENCODING_PCM_32BIT_ANDROID: {
                int v = (b[o] & 0xFF) | ((b[o + 1] & 0xFF) << 8)
                        | ((b[o + 2] & 0xFF) << 16) | (b[o + 3] << 24);
                return v / 2147483648f;
            }
            case PcmAudioDecoder.ENCODING_PCM_32BIT_BIG_ENDIAN: {
                int v = (b[o] << 24) | ((b[o + 1] & 0xFF) << 16)
                        | ((b[o + 2] & 0xFF) << 8) | (b[o + 3] & 0xFF);
                return v / 2147483648f;
            }
            case PcmAudioDecoder.ENCODING_PCM_FLOAT: {
                int bits = (b[o] & 0xFF) | ((b[o + 1] & 0xFF) << 8)
                        | ((b[o + 2] & 0xFF) << 16) | ((b[o + 3] & 0xFF) << 24);
                return Float.intBitsToFloat(bits);
            }
            case PcmAudioDecoder.ENCODING_PCM_FLOAT_BIG_ENDIAN: {
                int bits = ((b[o] & 0xFF) << 24) | ((b[o + 1] & 0xFF) << 16)
                        | ((b[o + 2] & 0xFF) << 8) | (b[o + 3] & 0xFF);
                return Float.intBitsToFloat(bits);
            }
            default:
                return 0f;
        }
    }

    private void mix24Packed(ByteBuffer d, int at, int frames, int channels) {
        int n = frames * channels;
        if (bytes24.length < 3 * n) bytes24 = new byte[3 * n];
        if (floats.length < n) floats = new float[n];
        d.position(at);
        d.limit(at + 3 * n);
        d.get(bytes24, 0, 3 * n);
        for (int i = 0, o = 0; i < n; i++, o += 3) {
            int v = ((bytes24[o] & 0xFF) << 8) | ((bytes24[o + 1] & 0xFF) << 16)
                    | (bytes24[o + 2] << 24);
            floats[i] = v / 2147483648f;
        }
        for (int i = 0; i < frames; i++) {
            monoBuf.putShort(clamp(mixFloat(i, channels)));
        }
    }

    private void mix8Bit(ByteBuffer d, int at, int frames, int channels) {
        int n = frames * channels;
        if (bytes8.length < n) bytes8 = new byte[n];
        if (floats.length < n) floats = new float[n];
        d.position(at);
        d.limit(at + n);
        d.get(bytes8, 0, n);
        for (int i = 0; i < n; i++) floats[i] = ((bytes8[i] & 0xFF) - 128) / 128f;
        for (int i = 0; i < frames; i++) {
            monoBuf.putShort(clamp(mixFloat(i, channels)));
        }
    }

    private float mixFloat(int frame, int channels) {
        int o = frame * channels;
        if (channels >= 6) {
            return 0.3f * (floats[o] + floats[o + 1]) + 0.3f * floats[o + 2]
                    + 0.05f * (floats[o + 4] + floats[o + 5]);
        }
        float sum = 0;
        for (int c = 0; c < channels; c++) sum += floats[o + c];
        return sum / channels;
    }

    private static short clamp(float v) {
        int s = Math.round(v * 32767f);
        return (short) Math.max(-32768, Math.min(32767, s));
    }
}
