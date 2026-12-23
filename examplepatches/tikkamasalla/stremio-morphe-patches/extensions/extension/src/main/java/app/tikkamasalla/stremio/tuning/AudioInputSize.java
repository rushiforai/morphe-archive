package app.tikkamasalla.stremio.tuning;

import android.util.Log;

import androidx.media3.common.Format;

import java.lang.reflect.Field;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Ensures Media3's FLAC MediaFormat carries a max-input-size large enough for the stream's frames.
 * Stock Matroska FLAC leaves Format.maxInputSize unset (-1), so c2.android.flac.decoder allocates
 * 32 KB input buffers and fails on larger multichannel frames.
 */
public final class AudioInputSize {
    private static final String TAG = "PlayerTuning";
    static final String MIME_FLAC = "audio/flac";
    static final int STOCK_DEFAULT_BYTES = 32 * 1024;
    static final int MAX_BYTES = 2 * 1024 * 1024;
    static final int FRAME_OVERHEAD = 2048;
    static final int FALLBACK_BLOCK_SIZE = 4096;
    static final int FALLBACK_BYTES_PER_SAMPLE = 4;
    private static final int STREAMINFO_LEN = 34;
    private static final int MIN_PLAUSIBLE_FRAME = 16;
    private static final Field[] NO_FIELDS = new Field[0];

    /** Cached Format fields per runtime class: {sampleMimeType, channelCount, initializationData}. */
    private static final ConcurrentHashMap<Class<?>, Field[]> FORMAT_FIELDS =
            new ConcurrentHashMap<Class<?>, Field[]>();

    private static final class Estimate {
        final int bytes;
        final int channels;
        final String src;

        Estimate(int bytes, int channels, String src) {
            this.bytes = bytes;
            this.channels = channels;
            this.src = src;
        }
    }

    private AudioInputSize() {
    }

    /** Hook at entry of MediaCodecAudioRenderer.getMediaFormat: raises size for FLAC, never below stock default. */
    public static int forFormat(Object format, int current) {
        try {
            if (format == null) return current;
            String mime;
            int ch;
            Object initData;
            if (format instanceof Format) {
                Format f = (Format) format;
                mime = f.sampleMimeType;
                ch = f.channelCount;
                initData = f.initializationData;
            } else {
                Field[] fields = fieldsFor(format.getClass());
                if (fields == null) return current;
                Object mimeObj = fields[0].get(format);
                mime = mimeObj instanceof String ? (String) mimeObj : null;
                Object chObj = fields[1].get(format);
                ch = chObj instanceof Number ? ((Number) chObj).intValue() : 0;
                initData = fields[2].get(format);
            }
            if (!MIME_FLAC.equals(mime)) return current;
            byte[] csd0 = firstCsd(initData);
            Estimate est = estimateFlac(csd0, ch);
            int result = raise(current, est.bytes);
            if (result > current) {
                try {
                    Log.i(TAG, "audio input size codec=flac ch=" + est.channels
                            + " was=" + current + " now=" + result + " src=" + est.src);
                } catch (Throwable ignored) {
                }
            }
            return result;
        } catch (Throwable ignored) {
            return current;
        }
    }

    /** Pure overload for unit-testing the MIME gate and floor without stock or Android types. */
    static int forFormat(String mime, byte[] streamInfoOrCsd, int channelCount, int current) {
        if (!MIME_FLAC.equals(mime)) return current;
        return raise(current, flacNeeded(streamInfoOrCsd, channelCount));
    }

    /** Never lower below stock's 32768-byte default (when current <= 0) or an existing positive size. */
    private static int raise(int current, int needed) {
        int baseline = current > 0 ? current : STOCK_DEFAULT_BYTES;
        return needed > baseline ? needed : current;
    }

    /** Pure FLAC buffer-size computation (capped at 2 MB). */
    static int flacNeeded(byte[] streamInfoOrCsd, int channelCount) {
        return estimateFlac(streamInfoOrCsd, channelCount).bytes;
    }

    private static Estimate estimateFlac(byte[] data, int channelCount) {
        int off = streamInfoOffset(data);
        if (off >= 0) {
            int maxBlock = ((data[off + 2] & 0xFF) << 8) | (data[off + 3] & 0xFF);
            int maxFrame = ((data[off + 7] & 0xFF) << 16)
                    | ((data[off + 8] & 0xFF) << 8)
                    | (data[off + 9] & 0xFF);
            int ch = ((data[off + 12] & 0x0E) >>> 1) + 1;
            int bps = (((data[off + 12] & 0x01) << 4) | ((data[off + 13] & 0xF0) >>> 4)) + 1;
            if (maxFrame >= MIN_PLAUSIBLE_FRAME) {
                return new Estimate(cap(maxFrame), ch, "maxframe");
            }
            if (maxBlock >= 16) {
                long bitsPerSampleSet = (long) ch * (long) bps + (ch == 2 ? 1L : 0L);
                long payloadBytes = ((long) maxBlock * bitsPerSampleSet + 7L) / 8L;
                long worst = payloadBytes + FRAME_OVERHEAD;
                return new Estimate(cap(worst), ch, "blocksize");
            }
        }
        int ch = channelCount > 0 ? channelCount : 2;
        long fallback = (long) FALLBACK_BLOCK_SIZE * (long) ch * FALLBACK_BYTES_PER_SAMPLE + FRAME_OVERHEAD;
        return new Estimate(cap(fallback), ch, "fallback");
    }

    /** Offset of the 34-byte STREAMINFO payload inside bare STREAMINFO or fLaC+header CSD, or -1. */
    private static int streamInfoOffset(byte[] b) {
        if (b == null || b.length < STREAMINFO_LEN) return -1;
        if (b[0] == 'f' && b[1] == 'L' && b[2] == 'a' && b[3] == 'C') {
            if (b.length < 8 + STREAMINFO_LEN) return -1;
            int type = b[4] & 0x7F;
            int len = ((b[5] & 0xFF) << 16) | ((b[6] & 0xFF) << 8) | (b[7] & 0xFF);
            if (type != 0 || len != STREAMINFO_LEN || 8 + len > b.length) return -1;
            return 8;
        }
        if (b.length == STREAMINFO_LEN) return 0;
        if (b.length >= 4 + STREAMINFO_LEN && (b[0] & 0x7F) == 0
                && b[1] == 0 && b[2] == 0 && b[3] == STREAMINFO_LEN) {
            return 4;
        }
        return -1;
    }

    private static int cap(long bytes) {
        if (bytes > MAX_BYTES) return MAX_BYTES;
        return bytes < 0 ? 0 : (int) bytes;
    }

    private static byte[] firstCsd(Object initData) {
        if (!(initData instanceof List)) return null;
        List<?> list = (List<?>) initData;
        if (list.isEmpty()) return null;
        Object first = list.get(0);
        return first instanceof byte[] ? (byte[]) first : null;
    }

    private static Field[] fieldsFor(Class<?> cls) {
        Field[] cached = FORMAT_FIELDS.get(cls);
        if (cached != null) return cached.length == 0 ? null : cached;
        try {
            Field[] resolved = new Field[]{
                    cls.getField("sampleMimeType"),
                    cls.getField("channelCount"),
                    cls.getField("initializationData")
            };
            Field[] prev = FORMAT_FIELDS.putIfAbsent(cls, resolved);
            return prev != null ? (prev.length == 0 ? null : prev) : resolved;
        } catch (Throwable ignored) {
            FORMAT_FIELDS.putIfAbsent(cls, NO_FIELDS);
            return null;
        }
    }
}
