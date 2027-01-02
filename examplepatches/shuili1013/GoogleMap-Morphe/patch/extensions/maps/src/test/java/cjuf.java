/** Stand-in for Maps' message of a place to pass through: the leg and where. */
public final class cjuf extends cnrh {
    public static final cjuf a = new cjuf();
    public int b, c;
    public cjap d;

    @Override cnrh fresh() {
        cjuf n = new cjuf();
        n.b = b; n.c = c; n.d = d;
        return n;
    }

    public cnqz toBuilder() { return new cnqz(this); }
}
