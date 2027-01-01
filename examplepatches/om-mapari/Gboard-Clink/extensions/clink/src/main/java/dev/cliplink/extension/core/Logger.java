package dev.cliplink.extension.core;

/**
 * Log sink. The core never logs secrets, keys, or clipboard content.
 * It logs short event names and hash prefixes only.
 */
public interface Logger {
    void info(String message);

    void warn(String message);

    /** A logger that drops everything. */
    Logger NONE = new Logger() {
        @Override
        public void info(String message) {
        }

        @Override
        public void warn(String message) {
        }
    };
}
