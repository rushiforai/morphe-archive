package io.github.wunderwungiel.patches.eduvulcan.runtime;

import java.util.logging.Logger;

/** Writes to Android's log. Unlike android.util.Log, this logger also exists in the tests. */
final class ErrorLog {
    private static final Logger LOGGER = Logger.getLogger("EduVulcanMessages");

    private ErrorLog() { }

    /** Leaves out the error's message, which can contain account data. A session's reason is a fixed word. */
    static void log(String text, Throwable error) {
        String reason = error instanceof SessionException ? " " + ((SessionException) error).reason : "";
        LOGGER.warning(text + ": " + error.getClass().getSimpleName() + reason);
    }
}
