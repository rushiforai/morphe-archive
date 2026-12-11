/** Minimal ABI fixture for a proto-lite message: a = default instance, b = has-bits, n() = builder. */
public final class mla {
    public static final mla a = new mla();
    public int b;
    public int c;
    public mlr f;

    public Builder n() {
        return new Builder();
    }

    public static final class Builder {
        public mla b = a;

        public void O() {
            if (b == a) {
                b = new mla();
            }
        }

        public mla J() {
            return b;
        }
    }
}
