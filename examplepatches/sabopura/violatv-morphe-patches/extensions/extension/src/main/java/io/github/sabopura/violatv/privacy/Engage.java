package io.github.sabopura.violatv.privacy;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature O1c. Twitch publishes the channels a viewer watched, and its recommendations, to Google's surfaces through
 * Google Engage, from a periodic background job (every 15 minutes, while online). Both ways the job is scheduled (the
 * app's start, and Google Play asking for it) first ask whether Engage can be used here; on yes they enqueue the job,
 * on no they cancel it by its name. While the switch is on the answer is no, so the job is never enqueued, and one
 * enqueued before is cancelled through Twitch's own path.
 */
public final class Engage {
    private static final int FEATURE = Features.PRIVACY_ENGAGE;

    private Engage() {
    }

    /**
     * Hook (ReplaceReturn of the suspending "can Engage be used"): its answer, a Boolean, or false while on. What is
     * not a Boolean (the marker that the function suspended; its answer comes back through here later) is let through.
     */
    public static Object available(Object answer) {
        try {
            return answer instanceof Boolean && Settings.enabled(FEATURE) && !Guard.failed(FEATURE) ? Boolean.FALSE : answer;
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            return answer;
        }
    }
}
