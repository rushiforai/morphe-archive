package p;

/** Encore's raw colors, built once. */
public final class RawColors {
    public static RawColors all;
    public BrandRamp b;
    public GrayRamp d;

    static {
        RawColors colors = new RawColors();
        colors.b = new BrandRamp();
        colors.d = new GrayRamp();
        all = colors;
    }
}
