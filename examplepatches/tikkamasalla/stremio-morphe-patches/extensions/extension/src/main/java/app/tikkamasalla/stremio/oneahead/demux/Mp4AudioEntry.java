package app.tikkamasalla.stremio.oneahead.demux;

import java.io.ByteArrayOutputStream;
import java.util.Arrays;

/** Reads an stsd box's first entry into a {@link TrackInfo}. */
final class Mp4AudioEntry {
    private Mp4AudioEntry() {
    }

    /** b is the stsd body: 8 bytes of version and count, then the entry. */
    static void parse(byte[] b, TrackInfo t) {
        if (b.length < 8 + 36) return;
        int e = 8;
        long entrySize = Ebml.uint(b, e, 4);
        t.codecId = new String(b, e + 4, 4, java.nio.charset.StandardCharsets.ISO_8859_1);
        int version = (int) Ebml.uint(b, e + 16, 2);
        t.channels = (int) Ebml.uint(b, e + 24, 2);
        int sampleSize = (int) Ebml.uint(b, e + 26, 2);
        t.sampleRate = (int) Ebml.uint(b, e + 32, 2);
        // QuickTime sound descriptions carry 16 (v1) or 36 (v2) more bytes before the children.
        int children = e + 36 + (version == 1 ? 16 : version == 2 ? 36 : 0);
        int end = (int) Math.min(b.length, e + entrySize);
        if (version == 2 && end >= e + 36 + 16) {
            t.sampleRate = (int) Math.round(Double.longBitsToDouble(Ebml.uint(b, e + 40, 8)));
            t.channels = (int) Ebml.uint(b, e + 48, 4);
        }
        boolean hasV2 = version == 2 && end >= e + 64;
        int v2Bits = hasV2 ? (int) Ebml.uint(b, e + 56, 4) : 0;
        int v2Flags = hasV2 ? (int) Ebml.uint(b, e + 60, 4) : 0;
        int srat = find(b, children, end, "srat");
        if (srat >= 0 && srat + 8 <= Math.min(end, boxEnd(b, srat))) {
            int r = (int) Ebml.uint(b, srat + 4, 4);
            if (r > 0) t.sampleRate = r;
        }
        int bits = hasV2 ? v2Bits : sampleSize;
        switch (t.codecId) {
            case "mp4a":
                parseEsds(b, children, end, t);
                break;
            case "ac-3":
                t.mime = "audio/ac3";
                break;
            case "ec-3":
            case "ec+3":
                t.mime = "audio/eac3";
                break;
            case "dtsc":
                t.mime = "audio/vnd.dts";
                break;
            case "dtse":
                t.mime = "audio/vnd.dts.hd;profile=lbr";
                break;
            case "dtsh":
            case "dtsl":
                t.mime = "audio/vnd.dts.hd";
                break;
            case "mlpa":
                t.mime = "audio/true-hd";
                break;
            case "Opus":
                t.mime = "audio/opus";
                int dops = find(b, children, end, "dOps");
                if (dops >= 0) t.codecPrivate = opusHead(b, dops, t);
                break;
            case "fLaC":
                t.mime = "audio/flac";
                int dfla = find(b, children, end, "dfLa");
                if (dfla >= 0) t.codecPrivate = flacPrivate(b, dfla);
                break;
            case ".mp3":
                t.mime = "audio/mpeg";
                break;
            case "sowt":
                if (bits == 0 || bits == 16) setPcm(t, PcmAudioDecoder.ENCODING_PCM_16BIT, 16);
                break;
            case "twos":
                if (bits == 0 || bits == 16) setPcm(t, PcmAudioDecoder.ENCODING_PCM_16BIT_BIG_ENDIAN, 16);
                break;
            case "raw ":
                if (bits == 0 || bits == 8) setPcm(t, PcmAudioDecoder.ENCODING_PCM_8BIT, 8);
                break;
            case "in24":
                setPcm(t, isEndaLittleEndian(b, children, end)
                        ? PcmAudioDecoder.ENCODING_PCM_24BIT : PcmAudioDecoder.ENCODING_PCM_24BIT_BIG_ENDIAN, 24);
                break;
            case "in32":
                setPcm(t, isEndaLittleEndian(b, children, end)
                        ? PcmAudioDecoder.ENCODING_PCM_32BIT : PcmAudioDecoder.ENCODING_PCM_32BIT_BIG_ENDIAN, 32);
                break;
            case "fl32":
                setPcm(t, isEndaLittleEndian(b, children, end)
                        ? PcmAudioDecoder.ENCODING_PCM_FLOAT : PcmAudioDecoder.ENCODING_PCM_FLOAT_BIG_ENDIAN, 32);
                break;
            case "lpcm":
                if (hasV2 && lpcmIsPacked(b, e, end, v2Bits, v2Flags, t.channels)) {
                    setPcm(t, lpcmEncoding(v2Bits, v2Flags), v2Bits);
                }
                break;
            case "ipcm":
                parsePcmC(b, children, end, false, t);
                break;
            case "fpcm":
                parsePcmC(b, children, end, true, t);
                break;
            default:
                break;
        }
    }

    private static void setPcm(TrackInfo t, int enc, int bitDepth) {
        if (enc == PcmAudioDecoder.ENCODING_INVALID) return;
        if (t.channels <= 0 || t.channels > PcmAudioDecoder.MAX_CHANNELS
                || t.sampleRate <= 0 || t.sampleRate > PcmAudioDecoder.MAX_SAMPLE_RATE) return;
        t.mime = PcmAudioDecoder.MIME;
        t.pcmEncoding = enc;
        t.bitDepth = bitDepth;
    }

    /**
     * Only tightly packed samples are read at the stride bits/8 * channels: aligned-high (0x10) words and a
     * constBytesPerAudioPacket (at e + 64) that is not one packed frame (24-bit padded into 32-bit words) are refused.
     */
    private static boolean lpcmIsPacked(byte[] b, int e, int end, int bits, int flags, int channels) {
        if ((flags & 0x10) != 0) return false;
        if (end < e + 68) return true;
        long perPacket = Ebml.uint(b, e + 64, 4);
        return perPacket == 0 || perPacket == (long) (bits / 8) * channels;
    }

    /** QuickTime SoundDescriptionV2 lpcm flags: bit 0 float, bit 1 big-endian, bit 2 signed, bit 5 non-interleaved. */
    private static int lpcmEncoding(int bits, int flags) {
        if ((flags & 0x20) != 0) return PcmAudioDecoder.ENCODING_INVALID; // non-interleaved (planar)
        boolean isFloat = (flags & 0x01) != 0;
        boolean isBe = (flags & 0x02) != 0;
        boolean isSigned = (flags & 0x04) != 0;
        if (isFloat) {
            return bits == 32
                    ? (isBe ? PcmAudioDecoder.ENCODING_PCM_FLOAT_BIG_ENDIAN : PcmAudioDecoder.ENCODING_PCM_FLOAT)
                    : PcmAudioDecoder.ENCODING_INVALID;
        }
        if (bits == 8) return !isSigned ? PcmAudioDecoder.ENCODING_PCM_8BIT : PcmAudioDecoder.ENCODING_INVALID;
        if (!isSigned) return PcmAudioDecoder.ENCODING_INVALID;
        if (bits == 16) return isBe ? PcmAudioDecoder.ENCODING_PCM_16BIT_BIG_ENDIAN : PcmAudioDecoder.ENCODING_PCM_16BIT;
        if (bits == 24) return isBe ? PcmAudioDecoder.ENCODING_PCM_24BIT_BIG_ENDIAN : PcmAudioDecoder.ENCODING_PCM_24BIT;
        if (bits == 32) return isBe ? PcmAudioDecoder.ENCODING_PCM_32BIT_BIG_ENDIAN : PcmAudioDecoder.ENCODING_PCM_32BIT;
        return PcmAudioDecoder.ENCODING_INVALID;
    }

    /** QuickTime enda child box (directly under stsd entry or inside a wave child box); default big-endian. */
    private static boolean isEndaLittleEndian(byte[] b, int from, int to) {
        int enda = find(b, from, to, "enda");
        if (enda < 0) {
            int wave = find(b, from, to, "wave");
            if (wave >= 0) enda = find(b, wave, Math.min(to, boxEnd(b, wave)), "enda");
        }
        return enda >= 0 && enda + 2 <= Math.min(to, boxEnd(b, enda)) && Ebml.uint(b, enda, 2) != 0;
    }

    /** ISO/IEC 23003-5 pcmC FullBox: version(1)+flags(3), format_flags(1, bit 0 = LE), PCM_sample_size(1). */
    private static void parsePcmC(byte[] b, int from, int to, boolean isFloat, TrackInfo t) {
        int pcmc = find(b, from, to, "pcmC");
        if (pcmc < 0) return;
        int pEnd = Math.min(to, boxEnd(b, pcmc));
        if (pcmc + 6 > pEnd || b[pcmc] != 0) return;
        boolean le = (b[pcmc + 4] & 0x01) != 0;
        int bits = b[pcmc + 5] & 0xFF;
        int enc = isFloat
                ? (bits == 32 ? (le ? PcmAudioDecoder.ENCODING_PCM_FLOAT : PcmAudioDecoder.ENCODING_PCM_FLOAT_BIG_ENDIAN)
                : PcmAudioDecoder.ENCODING_INVALID)
                : (bits == 16 ? (le ? PcmAudioDecoder.ENCODING_PCM_16BIT : PcmAudioDecoder.ENCODING_PCM_16BIT_BIG_ENDIAN)
                : bits == 24 ? (le ? PcmAudioDecoder.ENCODING_PCM_24BIT : PcmAudioDecoder.ENCODING_PCM_24BIT_BIG_ENDIAN)
                : bits == 32 ? (le ? PcmAudioDecoder.ENCODING_PCM_32BIT : PcmAudioDecoder.ENCODING_PCM_32BIT_BIG_ENDIAN)
                : PcmAudioDecoder.ENCODING_INVALID);
        setPcm(t, enc, bits);
    }

    /** Position after the header of the named child box, or -1. */
    private static int find(byte[] b, int from, int to, String type) {
        byte[] name = type.getBytes(java.nio.charset.StandardCharsets.ISO_8859_1);
        for (int p = from; p + 8 <= to; ) {
            long size = Ebml.uint(b, p, 4);
            if (size < 8 || p + size > to) return -1;
            if (b[p + 4] == name[0] && b[p + 5] == name[1] && b[p + 6] == name[2] && b[p + 7] == name[3]) return p + 8;
            p += (int) size;
        }
        return -1;
    }

    private static int boxEnd(byte[] b, int body) {
        return body - 8 + (int) Ebml.uint(b, body - 8, 4);
    }

    /** Proper descriptor walk: ES_Descriptor, then DecoderConfig (object type), then DecoderSpecificInfo. */
    private static void parseEsds(byte[] b, int from, int to, TrackInfo t) {
        int body = find(b, from, to, "esds");
        if (body < 0) return;
        int end = boxEnd(b, body);
        int[] cursor = {body + 4};
        int tag = descriptor(b, cursor, end);
        if (tag != 3) return;
        int p = cursor[0];
        if (p + 3 > end) return;
        int flags = b[p + 2] & 0xFF;
        p += 3;
        if ((flags & 0x80) != 0) p += 2;
        if ((flags & 0x40) != 0 && p < end) p += 1 + (b[p] & 0xFF);
        if ((flags & 0x20) != 0) p += 2;
        cursor[0] = p;
        tag = descriptor(b, cursor, end);
        if (tag != 4 || cursor[0] + 13 > end) return;
        int object = b[cursor[0]] & 0xFF;
        if (object == 0x40 || (object >= 0x66 && object <= 0x68)) t.mime = "audio/mp4a-latm";
        else if (object == 0x69 || object == 0x6B) t.mime = "audio/mpeg";
        else if (object == 0xA5) t.mime = "audio/ac3";
        else if (object == 0xA6) t.mime = "audio/eac3";
        cursor[0] += 13;
        if (cursor[0] < end && descriptor(b, cursor, end) == 5) {
            int length = lastDescriptorLength;
            if (cursor[0] + length <= end) t.codecPrivate = Arrays.copyOfRange(b, cursor[0], cursor[0] + length);
        }
    }

    private static int lastDescriptorLength;

    /** Reads a descriptor tag and length, leaving the cursor on its body. Returns the tag, or -1. */
    private static synchronized int descriptor(byte[] b, int[] cursor, int end) {
        int p = cursor[0];
        if (p >= end) return -1;
        int tag = b[p++] & 0xFF, length = 0;
        for (int i = 0; i < 4 && p < end; i++) {
            int v = b[p++] & 0xFF;
            length = (length << 7) | (v & 0x7F);
            if ((v & 0x80) == 0) break;
        }
        lastDescriptorLength = length;
        cursor[0] = p;
        return tag;
    }

    /** dOps is OpusHead in big-endian without the magic: rebuild the little-endian header. */
    private static byte[] opusHead(byte[] b, int d, TrackInfo t) {
        int end = boxEnd(b, d);
        if (d + 11 > end) return null;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        out.write("OpusHead".getBytes(java.nio.charset.StandardCharsets.US_ASCII), 0, 8);
        out.write(1);
        out.write(b[d + 1]); // channels
        out.write(b[d + 3]); // pre-skip, swapped
        out.write(b[d + 2]);
        for (int i = 3; i >= 0; i--) out.write(b[d + 4 + i]); // input rate, swapped
        out.write(b[d + 9]); // gain, swapped
        out.write(b[d + 8]);
        out.write(b[d + 10]); // mapping family
        if (b[d + 10] != 0) out.write(b, d + 11, end - d - 11);
        long preSkip = Ebml.uint(b, d + 2, 2);
        t.codecDelayNs = preSkip * 1_000_000_000L / 48000;
        t.seekPreRollNs = 80_000_000L;
        return out.toByteArray();
    }

    /** dfLa holds the metadata blocks; the decoder wants them behind the stream marker. */
    private static byte[] flacPrivate(byte[] b, int d) {
        int end = boxEnd(b, d);
        if (d + 4 > end) return null;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        out.write(new byte[]{'f', 'L', 'a', 'C'}, 0, 4);
        out.write(b, d + 4, end - d - 4);
        return out.toByteArray();
    }
}
