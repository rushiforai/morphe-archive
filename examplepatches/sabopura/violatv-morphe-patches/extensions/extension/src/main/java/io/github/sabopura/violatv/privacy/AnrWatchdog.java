package io.github.sabopura.violatv.privacy;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature O1d. Twitch starts an ANR watchdog with the app: a thread that posts to the main thread every 5 seconds
 * for as long as the process lives, and reports one that doesn't answer in time. The report goes to Spade as
 * mobile_anr_event; Crashlytics only gets a custom key and a log line of it, never the exception. While the switch
 * is on and neither carries it (usage reports and crash reports both off), the thread ends as soon as it starts.
 */
public final class AnrWatchdog {
    private static final int FEATURE = Features.PRIVACY_ANR_WATCHDOG;

    private AnrWatchdog() {
    }

    /** Hook (SkipIf at the watchdog thread's run): whether to end it at once. On any failure, it runs as usual. */
    public static boolean stop() {
        try {
            return Settings.enabled(FEATURE) && Settings.enabled(Features.PRIVACY_USAGE_REPORTS)
                && Settings.enabled(Features.PRIVACY_CRASH_REPORTS) && !Guard.failed(FEATURE);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            return false;
        }
    }
}
