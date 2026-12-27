package app.fblite.extension.hideads;

/** Loads the app's original X.155, which the extension's X.155 delegates to. */
public final class OriginalDecoder {
    private OriginalDecoder() {
    }

    public static Class<?> load() throws ClassNotFoundException {
        Class<?> original = OriginalClass.load("X.155");
        if (original == null) throw new ClassNotFoundException("X.155 not found in the app's secondary dex");
        return original;
    }
}
