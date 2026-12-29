package i6;

/** Test-only stand-in for Kimi's canceled-credential exception (3.2.3/3.2.5/3.2.6). */
public final class d extends RuntimeException {
    public d(CharSequence message) {
        super(String.valueOf(message));
    }
}
