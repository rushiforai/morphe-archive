package android.util;

public final class Base64 {
    public static final int DEFAULT = 0;
    public static final int NO_PADDING = 1;
    public static final int NO_WRAP = 2;

    public static byte[] decode(String str, int flags) {
        return java.util.Base64.getDecoder().decode(str);
    }

    public static String encodeToString(byte[] input, int flags) {
        java.util.Base64.Encoder encoder = java.util.Base64.getEncoder();
        return ((flags & NO_PADDING) != 0 ? encoder.withoutPadding() : encoder).encodeToString(input);
    }
}
