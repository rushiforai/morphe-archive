package io.github.sabopura.violatv.privacy;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature C1c. Firebase Crashlytics sends Twitch a report, with details of the device, when the app
 * crashes or records an error, and fetches its settings at start. Crashlytics asks one place whether
 * it may collect on its own; while the switch is on, the answer is no, so it neither fetches nor sends.
 * Firebase's other parts, such as push notifications, do not ask this place.
 */
public final class CrashReports {
    private static final int FEATURE = Features.PRIVACY_CRASH_REPORTS;

    private CrashReports() {
    }

    /** Hook (ReplaceReturn of Crashlytics' "may collect"): [allowed], or false while on. */
    public static boolean collect(boolean allowed) {
        try {
            return allowed && !(Settings.enabled(FEATURE) && !Guard.failed(FEATURE));
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            return allowed;
        }
    }
}
