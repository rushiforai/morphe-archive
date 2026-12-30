package app.southstar21.extension.x.navbar;

/** Compose's packed numbers. */
public final class Packed {
    private Packed() {
    }

    /** The ARGB of a Compose color, which is how sRGB ones are kept in its upper half. */
    public static int argb(long color) {
        return (int) (color >>> 32);
    }

    static long color(int argb) {
        return (long) argb << 32;
    }

    static float x(long offset) {
        return Float.intBitsToFloat((int) (offset >>> 32));
    }

    static float y(long offset) {
        return Float.intBitsToFloat((int) offset);
    }

    /** Compose's Offset.Unspecified is two NaNs. */
    static boolean known(long offset) {
        return !Float.isNaN(x(offset)) && !Float.isNaN(y(offset));
    }
}
