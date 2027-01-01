package dev.cliplink.extension.core;

/** Time source. Tests replace it. */
public interface Clock {
    /** Unix time in milliseconds. */
    long nowMs();

    /** The system clock. */
    Clock SYSTEM = new Clock() {
        @Override
        public long nowMs() {
            return System.currentTimeMillis();
        }
    };
}
