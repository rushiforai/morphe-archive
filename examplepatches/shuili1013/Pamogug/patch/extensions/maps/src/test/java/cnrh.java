import java.util.ArrayList;

/** Stand-in for Maps' messages: the empty list cannot be added to, and only what a builder holds may be written. */
public abstract class cnrh {
    static final class Items extends ArrayList<Object> implements cnry {
        final boolean fixed;

        Items(boolean fixed) { this.fixed = fixed; }

        @Override public boolean add(Object o) {
            if (fixed) throw new UnsupportedOperationException();
            return super.add(o);
        }
    }

    public static cnry mutableCopy(cnry old) {
        Items copy = new Items(false);
        copy.addAll(old);
        return copy;
    }

    abstract cnrh fresh();

    public cnqz createBuilder() { return new cnqz(this); }
}
