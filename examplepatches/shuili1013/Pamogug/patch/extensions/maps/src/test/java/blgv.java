/** Stands in for Maps' stroke of a line, which tw.maps.ZoneRouteLine reaches by name. */
public final class blgv {
    public final int b, c;
    public final float d, h, l, m;
    public final int[] e;
    public blsz i, j, k;

    public blgv(int b, int c, float d, int[] e, float h, blsz i, float l, float m, blsz j, blsz k) {
        this.b = b; this.c = c; this.d = d; this.e = e; this.h = h; this.i = i; this.l = l; this.m = m; this.j = j; this.k = k;
    }

    public blgv(int b, float d, int[] e) { this(b, b, d, e, 0, new blsz(), 0, 0, new blsz(), new blsz()); }
}
