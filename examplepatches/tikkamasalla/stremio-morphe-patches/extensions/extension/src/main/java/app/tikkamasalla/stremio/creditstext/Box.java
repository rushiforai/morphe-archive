package app.tikkamasalla.stremio.creditstext;

/** Axis-aligned text box in normalized 0..1 coords (bench3 cache format) plus detector score. */
public final class Box {
    public final double x0, y0, x1, y1, score;

    public Box(double x0, double y0, double x1, double y1, double score) {
        this.x0 = x0;
        this.y0 = y0;
        this.x1 = x1;
        this.y1 = y1;
        this.score = score;
    }

    public double hFrac() {
        return y1 - y0;
    }

    public double cx() {
        return (x0 + x1) / 2.0;
    }

    public double cy() {
        return (y0 + y1) / 2.0;
    }

    /** Intersection-over-union of two normalized boxes. */
    public static double iou(Box a, Box b) {
        double ix0 = Math.max(a.x0, b.x0), iy0 = Math.max(a.y0, b.y0);
        double ix1 = Math.min(a.x1, b.x1), iy1 = Math.min(a.y1, b.y1);
        double iw = ix1 - ix0, ih = iy1 - iy0;
        if (iw <= 0 || ih <= 0) {
            return 0.0;
        }
        double inter = iw * ih;
        double ua = (a.x1 - a.x0) * (a.y1 - a.y0) + (b.x1 - b.x0) * (b.y1 - b.y0) - inter;
        return ua <= 0 ? 0.0 : inter / ua;
    }
}
