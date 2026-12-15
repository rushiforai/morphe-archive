package gb;

/**
 * Sync's own way of telling the reader something in passing.
 *
 * <p>Compile only, and named as the app names it. This is what says
 * <i>You must be online to perform this action</i>, so anything of ours said through it looks
 * like the app talking rather than like a patch.
 */
public class p {
    /** Says it, on whatever is on the screen. Must be called on the drawing thread. */
    public static void d(String said) {
        throw new UnsupportedOperationException("Stub");
    }

    /** Says it, on the given context. */
    public static void c(android.content.Context context, String said) {
        throw new UnsupportedOperationException("Stub");
    }

    /** Says it, on the given context, with the words first. */
    public static void e(String said, android.content.Context context) {
        throw new UnsupportedOperationException("Stub");
    }
}
