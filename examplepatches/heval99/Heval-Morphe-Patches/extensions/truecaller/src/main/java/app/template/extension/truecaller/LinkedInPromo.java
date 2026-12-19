package app.template.extension.truecaller;

import app.template.extension.hevalcontrols.HevalSettings;

/**
 * "Hide Verify on LinkedIn" (#252): the profile screen draws the Verify on LinkedIn promo card only
 * while its view state says it is visible. The state's constructor passes the stock flag through this
 * helper, which answers false while the feature is on, so the card is not drawn. "Get verified" is a
 * separate row and is not affected.
 */
@SuppressWarnings("unused")
public final class LinkedInPromo {
    static final String FEATURE = "truecaller.hide_linkedin_verify";

    private LinkedInPromo() {
    }

    /** Called with the stock visibility of the promo card; false while the feature is on. */
    public static boolean linkedInPromoVisible(boolean visible) {
        try {
            return decide(HevalSettings.isEnabled(FEATURE), visible);
        } catch (Throwable failure) {
            return visible;
        }
    }

    static boolean decide(boolean featureOn, boolean visible) {
        return !featureOn && visible;
    }
}
