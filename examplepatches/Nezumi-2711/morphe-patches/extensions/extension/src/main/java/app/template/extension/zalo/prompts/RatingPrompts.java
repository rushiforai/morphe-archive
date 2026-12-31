package app.template.extension.zalo.prompts;

import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.settings.NezumiPrefs;
import app.template.extension.zalo.shared.ZaloEnv;

/** "Hide rating prompts": the Google Play review popup and the rating screen after a call. */
@SuppressWarnings("unused")
public final class RatingPrompts {
    private RatingPrompts() { }

    /** Zalo's in-app review switch; 0 takes its own "not enabled" path, which still answers the caller. */
    public static int inAppReview(int enabled) {
        return isHidden() ? 0 : enabled;
    }

    /** What follows a tapped call rating: 1 opens the rating screen, anything else only thanks the user. */
    public static int callRatingAction(int action) {
        return isHidden() ? 0 : action;
    }

    private static boolean isHidden() {
        return NezumiPrefs.bool(ZaloEnv.appContext(Patch.HIDE_RATING_PROMPTS), NezumiPrefs.HIDE_RATING_PROMPTS, false);
    }
}
