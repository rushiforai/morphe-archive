/** Minimal ABI fixture for a proto-lite message: a = default instance, b = has-bits, n() = builder. */
public final class mlq {
    public static final mlq a = new mlq();
    public int b;
    public String c;
    public double d;

    public Builder n() {
        return new Builder();
    }

    public static final class Builder {
        public mlq b = a;

        public void O() {
            if (b == a) {
                b = new mlq();
            }
        }

        public mlq J() {
            return b;
        }
    }
}
