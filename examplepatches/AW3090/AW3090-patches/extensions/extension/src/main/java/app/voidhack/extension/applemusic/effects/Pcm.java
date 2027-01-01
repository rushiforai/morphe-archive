package app.voidhack.extension.applemusic.effects;

/** Little-endian PCM samples, left-aligned in 32 bits so integer widths scale alike. */
final class Pcm {
    private Pcm() {}

    /** Bytes per sample, or 0 if unsupported. ExoPlayer and Android differ for 24 and 32 bit. */
    static int width(int encoding) {
        if (encoding == 2) return 2;
        if (encoding == 21 || encoding == 0x20000000) return 3;
        return encoding == 4 || encoding == 22 || encoding == 0x30000000 ? 4 : 0;
    }

    static int read(byte[] data, int at, int width) {
        int bits = 0;
        for (int i = 0; i < width; i++) bits |= (data[at + i] & 0xFF) << (32 - 8 * (width - i));
        return bits;
    }

    static void write(byte[] data, int at, int width, int bits) {
        for (int i = 0; i < width; i++) data[at + i] = (byte) (bits >> (32 - 8 * (width - i)));
    }
}
