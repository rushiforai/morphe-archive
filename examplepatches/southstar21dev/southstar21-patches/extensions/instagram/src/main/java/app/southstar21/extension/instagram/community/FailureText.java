package app.southstar21.extension.instagram.community;

import app.southstar21.extension.instagram.Health;
import app.southstar21.extension.shared.community.Diagnostics;

/** A failure as the menu copies it: the same filtered text a bug report carries. */
public final class FailureText {
    private FailureText() {
    }

    /**
     * The feature and its patch, the error's class with a message only if it's safe to share, the
     * top frames of our code, and the Instagram build. Never throws.
     */
    public static String details(Health.Failure f) {
        try {
            Diagnostics.Stopped st = InstagramCommunity.stopped(f);
            StringBuilder b = new StringBuilder(st.title()).append('\n').append(st.error);
            for (String frame : st.frames) b.append("\n  at ").append(frame);
            if (f.build > 0) b.append("\nInstagram build ").append(f.build);
            return b.toString();
        } catch (Throwable t) {
            return f == null ? "" : f.feature + " (" + f.patch + ")\n" + f.typeLine();
        }
    }
}
