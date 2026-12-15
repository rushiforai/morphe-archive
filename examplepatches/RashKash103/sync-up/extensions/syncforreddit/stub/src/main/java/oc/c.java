package oc;

/**
 * Sync's builder for the styled one line headers it draws above and below a comment. Text is
 * appended to it in the order it appears.
 *
 * <p>Compile only, and named as the app names it: the patch refers to this class by the same
 * descriptor, so the name is not ours to choose.
 */
public class c {
    /** Appends text to the line being built. */
    public void b(CharSequence text) {
        throw new UnsupportedOperationException("Stub");
    }

    /** Appends text carrying spans, which is how Sync colours the parts of a header. */
    public void c(String text, Object[] spans) {
        throw new UnsupportedOperationException("Stub");
    }

    /**
     * Drops every span standing over the text, keeping the text itself, and releases the image
     * loads any of them were waiting on.
     */
    public void p() {
        throw new UnsupportedOperationException("Stub");
    }

    /** Lays a span over a run of the text already built, as setSpan does. */
    public void s(Object span, int start, int end, int flags) {
        throw new UnsupportedOperationException("Stub");
    }

    /** The character at a place in the text built so far. */
    public char f(int at) {
        throw new UnsupportedOperationException("Stub");
    }

    /** How long the text built so far is. */
    public int n() {
        throw new UnsupportedOperationException("Stub");
    }

    /** Where something being built into the text began. */
    public static class a {
        /** The place in the text it began at. */
        public int a;
    }
}
