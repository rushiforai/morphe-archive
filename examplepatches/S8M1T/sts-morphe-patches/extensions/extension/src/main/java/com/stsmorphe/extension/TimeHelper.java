package com.stsmorphe.extension;

/**
 * Runtime helpers invoked by patched Dalvik code in Slay the Spire.
 */
public final class TimeHelper {
    private TimeHelper() {
    }

    /**
     * Returns the current device time in Unix epoch seconds.
     */
    public static long deviceEpochSeconds() {
        return System.currentTimeMillis() / 1000L;
    }
}
