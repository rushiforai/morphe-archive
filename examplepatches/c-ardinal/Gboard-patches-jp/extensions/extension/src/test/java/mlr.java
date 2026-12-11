/** Minimal ABI fixture for a proto-lite message: a = default instance, b = has-bits, n() = builder. */
public final class mlr {
    public static final mlr a = new mlr();
    public int b;
    public int c;
    public aaxu h = new aaxu(false);

    public Builder n() {
        return new Builder();
    }

    public static final class Builder {
        public mlr b = a;

        public void O() {
            if (b == a) {
                b = new mlr();
            }
        }

        public mlr J() {
            return b;
        }
    }
}
