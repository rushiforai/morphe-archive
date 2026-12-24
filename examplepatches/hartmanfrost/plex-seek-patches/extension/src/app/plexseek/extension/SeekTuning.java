package app.plexseek.extension;

import java.nio.ByteBuffer;

/**
 * Makes the decode from the previous keyframe to the seek position cheaper, without giving up
 * frame exact seeking.
 *
 * Called by code the patches add to media3's video renderer. Uses only java.* so it builds
 * without the Android SDK. The opt*() methods are placeholders: the patch replaces their bodies
 * with the option values.
 */
@SuppressWarnings("unused")
public final class SeekTuning {
    private SeekTuning() {
    }

    // H.264 NAL unit types.
    private static final int NAL_SLICE = 1;
    private static final int NAL_SEI = 6;
    private static final int NAL_ACCESS_UNIT_DELIMITER = 9;
    private static final int NAL_FILLER = 12;

    private static volatile boolean loggedOperatingRate;
    private static volatile long skippedFrames;

    // ---- Options, replaced by the patch. ----

    /** Operating rate asked of the video decoder, in frames per second. 0 keeps the app's. */
    private static int optDecoderOperatingRate() {
        return 240;
    }

    /** Whether frames nothing depends on are left out while decoding up to a seek position. */
    private static boolean optSkipNonReferenceFrames() {
        return true;
    }

    // ---- Hooks. ----

    /**
     * Replaces the operating rate media3 gives the video decoder, which is the frame rate of the
     * stream. Hardware decoders use it to pick their clock, so at the stream's rate they have no
     * reason to hurry through the frames before a seek position.
     *
     * @param rate The rate media3 calculated, or a negative value for "not set".
     */
    public static float operatingRate(float rate) {
        try {
            int wanted = optDecoderOperatingRate();
            if (wanted <= 0 || rate <= 0 || rate >= wanted) return rate;
            if (!loggedOperatingRate) {
                loggedOperatingRate = true;
                System.out.println("PlexSeek: decoder operating rate " + rate + " -> " + wanted);
            }
            return wanted;
        } catch (Throwable t) {
            return rate;
        }
    }

    /**
     * Whether a video sample that media3 is about to decode only to throw away can be left out,
     * because no other frame is predicted from it.
     *
     * Only H.264 is recognised, where the answer is in the NAL headers: a picture is a
     * non-reference picture when every slice has nal_ref_idc 0. Anything that does not parse
     * cleanly as such a picture, including every other codec, is kept.
     *
     * @param sample The sample as media3 holds it before queueing: written, not flipped, so the
     *               data is from 0 to position().
     */
    public static boolean isNonReferenceFrame(ByteBuffer sample) {
        try {
            if (!optSkipNonReferenceFrames() || sample == null) return false;
            int length = sample.position();
            if (length < 5) return false;

            boolean disposable = startsWithStartCode(sample, length)
                    ? isNonReferenceAnnexB(sample, length)
                    : isNonReferenceLengthPrefixed(sample, length);
            if (disposable) {
                long count = ++skippedFrames;
                if (count == 1 || count % 500 == 0) {
                    System.out.println("PlexSeek: skipped " + count + " non-reference frames before seek positions");
                }
            }
            return disposable;
        } catch (Throwable t) {
            return false;
        }
    }

    // ---- H.264 sample parsing. ----

    private static boolean startsWithStartCode(ByteBuffer data, int length) {
        return data.get(0) == 0 && data.get(1) == 0
                && (data.get(2) == 1 || (data.get(2) == 0 && data.get(3) == 1));
    }

    /** Sample of NAL units each prefixed with a 4 byte big endian length (AVCC, as in MP4 and Matroska). */
    private static boolean isNonReferenceLengthPrefixed(ByteBuffer data, int length) {
        int offset = 0;
        int slices = 0;
        while (offset < length) {
            if (offset + 5 > length) return false;
            int nalLength = data.getInt(offset);
            offset += 4;
            // The units have to tile the sample exactly, or this is not what it looks like.
            if (nalLength <= 0 || nalLength > length - offset) return false;
            int kind = classify(data.get(offset));
            if (kind < 0) return false;
            slices += kind;
            offset += nalLength;
        }
        return offset == length && slices > 0;
    }

    /** Sample of NAL units separated by 00 00 01 start codes (Annex B). */
    private static boolean isNonReferenceAnnexB(ByteBuffer data, int length) {
        int slices = 0;
        int offset = 0;
        while (offset + 3 < length) {
            if (data.get(offset) == 0 && data.get(offset + 1) == 0 && data.get(offset + 2) == 1) {
                int kind = classify(data.get(offset + 3));
                if (kind < 0) return false;
                slices += kind;
                offset += 4;
            } else {
                offset++;
            }
        }
        return slices > 0;
    }

    /**
     * @param header First byte of an H.264 NAL unit: forbidden_zero_bit, nal_ref_idc (2 bits),
     *               nal_unit_type (5 bits).
     * @return 1 for a slice of a non-reference picture, 0 for a unit that can ride along with
     *         one, -1 for anything that makes the sample worth keeping.
     */
    private static int classify(byte header) {
        if ((header & 0x80) != 0) return -1;
        int refIdc = (header >> 5) & 0x3;
        int type = header & 0x1f;
        // Reference pictures, IDR pictures and parameter sets all have nal_ref_idc above 0.
        // An HEVC NAL header read this way never passes: its slice types land outside this set.
        if (refIdc != 0) return -1;
        switch (type) {
            case NAL_SLICE:
                return 1;
            case NAL_SEI:
            case NAL_ACCESS_UNIT_DELIMITER:
            case NAL_FILLER:
                return 0;
            default:
                return -1;
        }
    }
}
