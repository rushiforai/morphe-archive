package io.github.sabopura.violatv.core;

/** Which features the patches applied to this app, and which they left out and why. */
public final class Applied {
    private Applied() {
    }

    /** The hook layer replaces this body at patch time with the JSON it recorded. */
    public static String json() {
        return "{}";
    }
}
