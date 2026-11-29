package io.github.sabopura.violatv.fix;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature B5. When its start screen opens, Twitch asks Google Play whether an update is available
 * and, when one is, asks the user to install it, which a patched app cannot do from Google Play.
 * While the switch is on, Play's "an update is available" reads as "no update is available"; every
 * other answer is left as Play gave it.
 */
public final class UpdatePrompts {
    /** Play's UpdateAvailability values. */
    static final int NOT_AVAILABLE = 1;
    static final int AVAILABLE = 2;
    private static final int FEATURE = Features.FIX_UPDATE_PROMPTS;

    private UpdatePrompts() {
    }

    /** Hook (ReplaceResult of Play's answer as Play Core reads it): [answer], or "not available" for "available" while on. */
    public static int availability(int answer) {
        try {
            return answer == AVAILABLE && Settings.enabled(FEATURE) && !Guard.failed(FEATURE) ? NOT_AVAILABLE : answer;
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            return answer;
        }
    }
}
