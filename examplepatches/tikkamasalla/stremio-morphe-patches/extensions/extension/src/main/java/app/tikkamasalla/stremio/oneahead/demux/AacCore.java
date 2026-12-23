package app.tikkamasalla.stremio.oneahead.demux;

/**
 * SP-104: decode only the core of an HE-AAC track.
 *
 * <p>HE-AAC is a plain AAC-LC stream at half the output rate (the core) plus side data for a
 * band-doubling stage (SBR) that rebuilds the upper half of the spectrum. The detector listens
 * to 80-1500 Hz, which the core carries whole, and the stage is most of the decode: in TV round
 * ZL an HE-AAC read cost 2.0 to 7.7 s of decode per 100 s of sound against 0.85 s for plain
 * AAC, and HE-AAC was 38% of all sound read (42% of the decode seconds). A decoder config that
 * states "SBR absent" makes FFmpeg skip the side data and hand out the core at the core rate.
 * It is the same idea as the DTS-HD core cut in {@link AppFfmpegDecoder#dtsCoreBytes}.
 *
 * <p>The stage delays the sound by 962 samples at the doubled rate, which is 481 at the core
 * rate. Measured on FFmpeg 6.1 with a public HE-AAC sample: the full decode lags the core decode
 * by 962.000 samples, and with the core delayed by exactly that the two correlate at 1.00000
 * below 3.5 kHz. The caller stamps the core output that much later ({@link Plan#shiftUs}), so
 * every time on the file clock stays where the full decode put it.
 *
 * <p>Pure: bytes in, a plan or null out. Anything but the plain case gives null and the caller
 * decodes as before. The config alone cannot say whether the stage is in use (it may be
 * signalled in the stream only), so the caller still decodes the first frame the old way and
 * switches only when that decode comes out at twice the core rate.
 */
public final class AacCore {
    /** Off: no AAC track is ever decoded core-only. */
    public static final boolean ENABLED = true;
    /** A core above this rate cannot carry the stage: its output would pass 48 kHz. */
    static final int MAX_CORE_RATE = 24000;
    /** The stage's delay in core samples (962 at the doubled rate). */
    static final int DELAY_CORE_SAMPLES = 481;

    private static final int AOT_LC = 2, AOT_SBR = 5, AOT_PS = 29, AOT_ESCAPE = 31;
    private static final int SYNC_EXTENSION = 0x2b7;
    private static final int[] RATES = {96000, 88200, 64000, 48000, 44100, 32000, 24000, 22050, 16000, 12000, 11025, 8000, 7350};

    private AacCore() {
    }

    /** How to decode one track core-only. */
    public static final class Plan {
        /** Decoder config that states "no band-doubling stage": the core's own two bytes and the flag. */
        public final byte[] config;
        /** The rate the core decode must report; the full decode reports twice this. */
        public final int coreRate;
        /** Added to every output timestamp of the core decode: the stage's delay. */
        public final long shiftUs;

        Plan(byte[] config, int coreRate, long shiftUs) {
            this.config = config;
            this.coreRate = coreRate;
            this.shiftUs = shiftUs;
        }
    }

    /**
     * The core-only plan for an AudioSpecificConfig, or null when the track is not plain AAC-LC
     * at a core rate of 24 kHz or less with 1024-sample frames and a standard channel layout.
     * Accepts the three ways the stage is signalled: not at all (in the stream only), in front
     * (object type 5 wrapping type 2) and behind (the sync extension). Parametric stereo (type
     * 29) is left alone: there the stage also makes the second channel.
     */
    public static Plan plan(byte[] asc) {
        if (asc == null || asc.length < 2) return null;
        int total = asc.length * 8, at = 0;
        int type = bits(asc, at, 5);
        at += 5;
        if (type == AOT_ESCAPE || type == AOT_PS) return null;
        int index = bits(asc, at, 4);
        at += 4;
        if (index >= RATES.length) return null; // 15 is an explicit 24-bit rate, 13 and 14 are reserved
        int channels = bits(asc, at, 4);
        at += 4;
        if (type == AOT_SBR) {
            if (at + 9 > total) return null;
            if (bits(asc, at, 4) == 15) return null; // explicit extension rate: not the plain case
            at += 4;
            type = bits(asc, at, 5);
            at += 5;
        }
        if (type != AOT_LC) return null;
        int coreRate = RATES[index];
        if (coreRate > MAX_CORE_RATE) return null;
        if (channels < 1 || channels > 7) return null; // 0 carries its own channel map in the config
        // frameLengthFlag, dependsOnCoreCoder, extensionFlag: 1024-sample frames and nothing else.
        if (at + 3 > total || bits(asc, at, 3) != 0) return null;
        byte[] out = new byte[5];
        put(out, 0, 5, AOT_LC);
        put(out, 5, 4, index);
        put(out, 9, 4, channels);
        // bits 13-15: the three zero flags. Then the extension that says the stage is absent:
        put(out, 16, 11, SYNC_EXTENSION);
        put(out, 27, 5, AOT_SBR);
        // bit 32: sbrPresentFlag = 0 (already zero), then padding.
        return new Plan(out, coreRate, Math.round(DELAY_CORE_SAMPLES * 1e6 / coreRate));
    }

    /** Big-endian bits from a bit offset; the caller has checked the length. */
    private static int bits(byte[] b, int bit, int count) {
        int v = 0;
        for (int i = bit; i < bit + count; i++) v = v << 1 | (b[i >> 3] >> (7 - (i & 7)) & 1);
        return v;
    }

    private static void put(byte[] b, int bit, int count, int value) {
        for (int i = 0; i < count; i++) {
            if ((value >> (count - 1 - i) & 1) != 0) b[(bit + i) >> 3] |= (byte) (1 << (7 - ((bit + i) & 7)));
        }
    }
}
