package app.template.extension.fotmob;

import android.util.Log;

import app.template.extension.hevalcontrols.HevalSettings;

/**
 * "Hide onboarding sheets" (switch fotmob.hide_onboarding_sheets): MainActivity's prompt queue offers
 * one prompt at a time, and each prompt that has a tag names itself with it. The patched queue observer
 * asks {@link #skips} with the tag before it lets the prompt show; true makes the observer answer
 * "not shown" without calling the prompt, so the queue moves on. Add a tag to [ONBOARDING_TAGS] to
 * hide another prompt.
 */
@SuppressWarnings("unused")
public final class PromptQueue {
    static final String ONBOARDING_FEATURE = "fotmob.hide_onboarding_sheets";

    /**
     * The onboarding and intro prompts. Not here, on purpose: "age-gate" (a legal answer) and the
     * FotMob+ sheets ("plus-promo-bottom-sheet", "resubscribe-bottom-sheet": their own patch).
     */
    static final String[] ONBOARDING_TAGS = {
        "WearOnboardingBottomSheet", "video-onboarding", "onboarding-dialog", "card-offer",
        "pass-map-intro", // "Pass network", on a match page (added 2026-12-24; in the app since 245 or earlier)
    };

    private static final String TAG = "Morphe-FotMob";

    private PromptQueue() {
    }

    static boolean isOnboardingTag(String tag) {
        if (tag == null) return false;
        for (String known : ONBOARDING_TAGS) {
            if (known.equals(tag)) return true;
        }
        return false;
    }

    /** Whether the queued prompt with this tag (null for an untagged one) is dropped. */
    public static boolean skips(String tag) {
        try {
            return isOnboardingTag(tag) && HevalSettings.isEnabled(ONBOARDING_FEATURE);
        } catch (Throwable failure) {
            Log.w(TAG, "Prompt kept: " + failure.getClass().getName());
            return false;
        }
    }
}
