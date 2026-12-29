package i6;

/** Test-only stand-in for Kimi's no-credential exception (3.2.3/3.2.5/3.2.6). */
public final class j extends RuntimeException {
    public j(CharSequence message) {
        super(String.valueOf(message));
    }
}
