package android.util;

public final class Half {
    public static short toHalf(float value) {
        return Float.floatToFloat16(value);
    }
}
