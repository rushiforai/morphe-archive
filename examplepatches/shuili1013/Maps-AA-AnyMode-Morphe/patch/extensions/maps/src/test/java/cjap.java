/** Stand-in for Maps' message of a place in degrees. */
public final class cjap extends cnrh {
    public static final cjap a = new cjap();
    public int b;
    public double c, d;

    @Override cnrh fresh() {
        cjap n = new cjap();
        n.b = b; n.c = c; n.d = d;
        return n;
    }

    public cnqz toBuilder() { return new cnqz(this); }
}
