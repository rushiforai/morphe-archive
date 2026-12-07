package io.github.sabopura.violatv.privacy;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature O1e. Twitch sends each event that may show a Sprig survey through one place, which starts Sprig the first
 * time (where Twitch's experiment allows Sprig) and then tracks the event. While the switch is on, the place is skipped,
 * so Sprig never starts, shows a survey, records the screen for one or sends anything.
 */
public final class Surveys {
    private static final int FEATURE = Features.PRIVACY_SURVEYS;

    private Surveys() {
    }

    /** Hook (SkipIf at Twitch's door to Sprig): whether to skip it. On any failure, Twitch goes on as usual. */
    public static boolean stop() {
        try {
            return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            return false;
        }
    }
}
