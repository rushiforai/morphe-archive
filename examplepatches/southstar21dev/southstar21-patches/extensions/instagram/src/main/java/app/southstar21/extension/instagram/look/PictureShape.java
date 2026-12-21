package app.southstar21.extension.instagram.look;

/**
 * The shape Compose pictures get in place of the circle. The patch makes this class implement
 * Compose's shape interface and adds its outline method, which asks {@link #pick} for the shape to
 * use and hands the call on to it: the rounded square for a picture, the circle for anything
 * smaller (online and unread dots). Compose asks for an outline when a size changes, and this costs
 * one compare on top of it.
 */
public final class PictureShape {
    private final Object circle, rounded;
    private final float minPx;

    PictureShape(Object circle, Object rounded, float minPx) {
        this.circle = circle;
        this.rounded = rounded;
        this.minPx = minPx;
    }

    /** The shape for a size Compose packs in a long: width in the high 32 bits, height in the low. */
    public Object pick(long size) {
        float w = Float.intBitsToFloat((int) (size >>> 32));
        float h = Float.intBitsToFloat((int) size);
        return Math.min(w, h) >= minPx ? rounded : circle;
    }

    @Override
    public String toString() {
        return "PictureShape";
    }
}
