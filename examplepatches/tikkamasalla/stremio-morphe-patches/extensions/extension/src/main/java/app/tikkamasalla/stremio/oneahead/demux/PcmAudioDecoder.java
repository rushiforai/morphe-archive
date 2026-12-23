package app.tikkamasalla.stremio.oneahead.demux;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/**
 * Pure-Java raw PCM pass-through and endianness/bit-depth normalizer implementing
 * {@link AudioDecoder}. Shared by the container readers ({@link SoftwareDecoders}) and
 * the live listener ({@code LiveEarCodec}).
 *
 * <p>Encoding ids match {@code androidx.media3.common.C.ENCODING_PCM_*} and
 * {@code android.media.AudioFormat.ENCODING_PCM_*} without importing Media3. Output
 * buffers are always native-order {@link AudioDecoder#PCM_16BIT},
 * {@link AudioDecoder#PCM_32BIT}, or {@link AudioDecoder#PCM_FLOAT}, which
 * {@link MonoDownsampler}, {@link PtsCheck}, and {@code LiveEarMonoMix} all accept.
 */
public final class PcmAudioDecoder implements AudioDecoder {
    public static final String MIME = "audio/raw";
    public static final int MAX_SAMPLE_RATE = 192000;
    public static final int MAX_CHANNELS = 8;
    private static final int MAX_CHUNK_FRAMES = 4096;
    private static final boolean NATIVE_LE = ByteOrder.nativeOrder() == ByteOrder.LITTLE_ENDIAN;

    // Exact values of androidx.media3.common.C.ENCODING_PCM_* and android.media.AudioFormat.ENCODING_PCM_*.
    public static final int ENCODING_INVALID = 0;
    public static final int ENCODING_PCM_16BIT = AudioDecoder.PCM_16BIT;           // 2 (signed 16-bit LE)
    public static final int ENCODING_PCM_8BIT = 3;                                 // unsigned 8-bit
    public static final int ENCODING_PCM_FLOAT = AudioDecoder.PCM_FLOAT;           // 4 (32-bit IEEE float LE)
    public static final int ENCODING_PCM_24BIT_PACKED = 21;                        // AudioFormat API 31 signed 24-bit LE
    public static final int ENCODING_PCM_32BIT_ANDROID = AudioDecoder.PCM_32BIT;   // 22 (AudioFormat signed 32-bit LE)
    public static final int ENCODING_PCM_16BIT_BIG_ENDIAN = 0x10000000;            // signed 16-bit BE
    public static final int ENCODING_PCM_24BIT = 0x20000000;                       // Media3 signed 24-bit LE
    public static final int ENCODING_PCM_32BIT = 0x30000000;                       // Media3 signed 32-bit LE
    public static final int ENCODING_PCM_24BIT_BIG_ENDIAN = 0x50000000;            // signed 24-bit BE
    public static final int ENCODING_PCM_32BIT_BIG_ENDIAN = 0x60000000;            // signed 32-bit BE
    /** Container-only 32-bit IEEE float big-endian (QuickTime fl32/lpcm BE, ISO fpcm BE). */
    public static final int ENCODING_PCM_FLOAT_BIG_ENDIAN = 0x70000000;

    public static boolean isRawMime(String mime) {
        return MIME.equalsIgnoreCase(mime);
    }

    /** Bytes per single channel sample, or 0 when unsupported. */
    public static int bytesPerSample(int pcmEncoding) {
        switch (pcmEncoding) {
            case ENCODING_PCM_8BIT:
                return 1;
            case ENCODING_PCM_16BIT:
            case ENCODING_PCM_16BIT_BIG_ENDIAN:
                return 2;
            case ENCODING_PCM_24BIT:
            case ENCODING_PCM_24BIT_PACKED:
            case ENCODING_PCM_24BIT_BIG_ENDIAN:
                return 3;
            case ENCODING_PCM_32BIT:
            case ENCODING_PCM_32BIT_ANDROID:
            case ENCODING_PCM_32BIT_BIG_ENDIAN:
            case ENCODING_PCM_FLOAT:
            case ENCODING_PCM_FLOAT_BIG_ENDIAN:
                return 4;
            default:
                return 0;
        }
    }

    public static boolean isSupportedEncoding(int pcmEncoding) {
        return bytesPerSample(pcmEncoding) > 0;
    }

    /** Bytes per interleaved audio frame (channels * bytesPerSample), or 0 when invalid. */
    public static int frameSize(int pcmEncoding, int channels) {
        int bps = bytesPerSample(pcmEncoding);
        return bps > 0 && channels > 0 && channels <= MAX_CHANNELS ? bps * channels : 0;
    }

    /** Maps Matroska PCM CodecID + Audio.BitDepth to a PCM encoding id, or ENCODING_INVALID. */
    public static int matroskaEncoding(String codecId, int bitDepth) {
        if (codecId == null) return ENCODING_INVALID;
        if ("A_PCM/INT/LIT".equals(codecId)) {
            if (bitDepth == 8) return ENCODING_PCM_8BIT;
            if (bitDepth == 16) return ENCODING_PCM_16BIT;
            if (bitDepth == 24) return ENCODING_PCM_24BIT;
            if (bitDepth == 32) return ENCODING_PCM_32BIT;
            return ENCODING_INVALID;
        }
        if ("A_PCM/INT/BIG".equals(codecId)) {
            if (bitDepth == 8) return ENCODING_PCM_8BIT;
            if (bitDepth == 16) return ENCODING_PCM_16BIT_BIG_ENDIAN;
            if (bitDepth == 24) return ENCODING_PCM_24BIT_BIG_ENDIAN;
            if (bitDepth == 32) return ENCODING_PCM_32BIT_BIG_ENDIAN;
            return ENCODING_INVALID;
        }
        if ("A_PCM/FLOAT/IEEE".equals(codecId)) {
            return bitDepth == 32 ? ENCODING_PCM_FLOAT : ENCODING_INVALID;
        }
        return ENCODING_INVALID;
    }

    public static String encodingName(int pcmEncoding) {
        switch (pcmEncoding) {
            case ENCODING_PCM_8BIT: return "u8";
            case ENCODING_PCM_16BIT: return "s16le";
            case ENCODING_PCM_16BIT_BIG_ENDIAN: return "s16be";
            case ENCODING_PCM_24BIT:
            case ENCODING_PCM_24BIT_PACKED: return "s24le";
            case ENCODING_PCM_24BIT_BIG_ENDIAN: return "s24be";
            case ENCODING_PCM_32BIT:
            case ENCODING_PCM_32BIT_ANDROID: return "s32le";
            case ENCODING_PCM_32BIT_BIG_ENDIAN: return "s32be";
            case ENCODING_PCM_FLOAT: return "f32le";
            case ENCODING_PCM_FLOAT_BIG_ENDIAN: return "f32be";
            default: return "unknown";
        }
    }

    private final int pcmEncoding, sampleRate, channels, frameBytes, outEncoding, outBps;
    private final boolean zeroCopy;
    private final Output output;
    private ByteBuffer scratch;
    private boolean released;
    private long framesFed, ioCalls;

    public PcmAudioDecoder(int pcmEncoding, int sampleRate, int channels, Output output) throws DemuxException {
        if (output == null) throw new DemuxException(DemuxException.Kind.DECODER_FAILED, "pcm null output");
        int bps = bytesPerSample(pcmEncoding);
        if (bps == 0) {
            throw new DemuxException(DemuxException.Kind.DECODER_MISSING, "unsupported pcm encoding " + pcmEncoding);
        }
        if (channels <= 0 || channels > MAX_CHANNELS) {
            throw new DemuxException(DemuxException.Kind.DECODER_MISSING, "unsupported pcm channels " + channels);
        }
        if (sampleRate <= 0 || sampleRate > MAX_SAMPLE_RATE) {
            throw new DemuxException(DemuxException.Kind.DECODER_MISSING, "unsupported pcm rate " + sampleRate);
        }
        this.pcmEncoding = pcmEncoding;
        this.sampleRate = sampleRate;
        this.channels = channels;
        this.frameBytes = bps * channels;
        this.output = output;
        if (pcmEncoding == ENCODING_PCM_8BIT || pcmEncoding == ENCODING_PCM_16BIT
                || pcmEncoding == ENCODING_PCM_16BIT_BIG_ENDIAN) {
            this.outEncoding = AudioDecoder.PCM_16BIT;
            this.outBps = 2;
        } else if (pcmEncoding == ENCODING_PCM_FLOAT || pcmEncoding == ENCODING_PCM_FLOAT_BIG_ENDIAN) {
            this.outEncoding = AudioDecoder.PCM_FLOAT;
            this.outBps = 4;
        } else {
            this.outEncoding = AudioDecoder.PCM_32BIT;
            this.outBps = 4;
        }
        this.zeroCopy = NATIVE_LE && (pcmEncoding == ENCODING_PCM_16BIT
                || pcmEncoding == ENCODING_PCM_32BIT
                || pcmEncoding == ENCODING_PCM_32BIT_ANDROID
                || pcmEncoding == ENCODING_PCM_FLOAT);
    }

    @Override
    public void queue(byte[] data, int off, int len, long ptsUs) throws DemuxException {
        if (released || data == null || len <= 0 || off < 0 || off + len > data.length) return;
        int totalFrames = len / frameBytes;
        if (totalFrames <= 0) return; // Truncated partial frame: drop cleanly.
        framesFed++;
        if (zeroCopy) {
            int aligned = totalFrames * frameBytes;
            ByteBuffer view = ByteBuffer.wrap(data, off, aligned).slice().order(ByteOrder.LITTLE_ENDIAN);
            ioCalls++;
            output.onDecoded(view, outEncoding, channels, sampleRate, ptsUs);
            return;
        }
        for (int done = 0; done < totalFrames; ) {
            int chunk = Math.min(totalFrames - done, MAX_CHUNK_FRAMES);
            int nSamples = chunk * channels;
            int need = nSamples * outBps;
            if (scratch == null || scratch.capacity() < need) {
                scratch = ByteBuffer.allocate(need).order(ByteOrder.nativeOrder());
            }
            scratch.clear();
            scratch.order(ByteOrder.nativeOrder());
            int p = off + done * frameBytes;
            switch (pcmEncoding) {
                case ENCODING_PCM_8BIT:
                    for (int i = 0; i < nSamples; i++, p++) {
                        scratch.putShort((short) (((data[p] & 0xFF) - 128) << 8));
                    }
                    break;
                case ENCODING_PCM_16BIT:
                    for (int i = 0; i < nSamples; i++, p += 2) {
                        scratch.putShort((short) ((data[p] & 0xFF) | (data[p + 1] << 8)));
                    }
                    break;
                case ENCODING_PCM_16BIT_BIG_ENDIAN:
                    for (int i = 0; i < nSamples; i++, p += 2) {
                        scratch.putShort((short) ((data[p] << 8) | (data[p + 1] & 0xFF)));
                    }
                    break;
                case ENCODING_PCM_24BIT:
                case ENCODING_PCM_24BIT_PACKED:
                    for (int i = 0; i < nSamples; i++, p += 3) {
                        scratch.putInt(((data[p] & 0xFF) << 8) | ((data[p + 1] & 0xFF) << 16) | (data[p + 2] << 24));
                    }
                    break;
                case ENCODING_PCM_24BIT_BIG_ENDIAN:
                    for (int i = 0; i < nSamples; i++, p += 3) {
                        scratch.putInt((data[p] << 24) | ((data[p + 1] & 0xFF) << 16) | ((data[p + 2] & 0xFF) << 8));
                    }
                    break;
                case ENCODING_PCM_32BIT:
                case ENCODING_PCM_32BIT_ANDROID:
                case ENCODING_PCM_FLOAT:
                    for (int i = 0; i < nSamples; i++, p += 4) {
                        scratch.putInt((data[p] & 0xFF) | ((data[p + 1] & 0xFF) << 8)
                                | ((data[p + 2] & 0xFF) << 16) | (data[p + 3] << 24));
                    }
                    break;
                case ENCODING_PCM_32BIT_BIG_ENDIAN:
                case ENCODING_PCM_FLOAT_BIG_ENDIAN:
                    for (int i = 0; i < nSamples; i++, p += 4) {
                        scratch.putInt((data[p] << 24) | ((data[p + 1] & 0xFF) << 16)
                                | ((data[p + 2] & 0xFF) << 8) | (data[p + 3] & 0xFF));
                    }
                    break;
                default:
                    return;
            }
            scratch.flip();
            ioCalls++;
            // Every chunk of one packet carries the PACKET's time. The sinks are built for that: PtsCheck's
            // equal-stamp branch advances by the frames, and a buffer stamped later than what was fed counts as
            // a mismatch after 150 ms (a 10,000-frame packet split with advancing times would be refused).
            output.onDecoded(scratch, outEncoding, channels, sampleRate, ptsUs);
            done += chunk;
        }
    }

    @Override
    public String decoderName() {
        return "pcm/" + encodingName(pcmEncoding);
    }

    @Override
    public long framesFed() {
        return framesFed;
    }

    @Override
    public long ioCalls() {
        return ioCalls;
    }

    @Override
    public void flush() {
    }

    @Override
    public void drainToEnd() {
    }

    @Override
    public void release() {
        released = true;
        scratch = null;
    }
}
