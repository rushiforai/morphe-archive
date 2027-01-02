/** Stands in for the class of Maps, which tw.maps.ZoneRouteLine and MotorcycleRoute reach by name. */
public final class bkbe {
    public final int[] d;
    public final int h = 0, f = 0, g = 0;

    public bkbe(int[] d) { this.d = d; }

    /** A line as it comes with an answer; here latitude and longitude in turn, 1e-5 degrees. */
    public static bkbe p(int[] packed) { return new bkbe(packed); }

    public int g() { return d.length / 2; }

    public Place n(int i) { return new Place(new Degrees(d[2 * i] / 1e5, d[2 * i + 1] / 1e5)); }

    public static final class Place {
        private final Degrees at;
        Place(Degrees at) { this.at = at; }
        public Degrees v() { return at; }
    }

    public static final class Degrees {
        public final double a, b;
        Degrees(double a, double b) { this.a = a; this.b = b; }
    }
}
