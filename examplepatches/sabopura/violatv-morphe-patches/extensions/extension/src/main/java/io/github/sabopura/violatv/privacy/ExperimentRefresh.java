package io.github.sabopura.violatv.privacy;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature O1b. Twitch's Eppo client fetches the experiments' settings when it is made, and sets up a timer task
 * that fetches them again every 15 minutes, each run setting up the next. While the switch is on, no fetch is set up,
 * so the settings come from the fetch at start (or the copy saved by the last one) until the app starts again.
 */
public final class ExperimentRefresh {
    private static final int FEATURE = Features.PRIVACY_EXPERIMENT_REFRESH;

    private ExperimentRefresh() {
    }

    /** Hook (SkipIf where the timer task sets up its next fetch): whether to set up none. On any failure, Twitch goes on as usual. */
    public static boolean stop() {
        try {
            return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            return false;
        }
    }
}
