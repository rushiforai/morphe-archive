package local.privatecar;

final class CarSize {
    // The new 100% corresponds to a native scale of 2.5.
    static float scale(String percent) {
        try {
            float scale = (float) (Double.parseDouble(percent) / 40.0);
            return scale > 0 && Float.isFinite(scale) ? scale : Float.NaN;
        } catch (NumberFormatException invalid) {
            return Float.NaN;
        }
    }
}
