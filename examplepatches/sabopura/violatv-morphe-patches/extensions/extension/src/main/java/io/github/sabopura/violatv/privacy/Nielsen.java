package io.github.sabopura.violatv.privacy;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature O1f. While the viewer watches a channel Nielsen measures, Twitch's Android player sends Nielsen an audit
 * ping at the start and end of the session. While the switch is on, the ping is not sent.
 */
public final class Nielsen {
    private static final int FEATURE = Features.PRIVACY_NIELSEN;

    private Nielsen() {
    }

    /** Hook (SkipIf at the send of a Nielsen ping): whether to skip it. On any failure, Twitch goes on as usual. */
    public static boolean stop() {
        try {
            return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            return false;
        }
    }
}
