package app.morphe.extension.ghome.gms;

import app.morphe.extension.shared.Logger;

/**
 * Google Home asks Google Play services whether an account is restricted (a school or
 * supervised account) and blocks sign-in if so. GmsCore can't check this and answers
 * "restricted", which shows a "Try joining with an email address other than a .edu" dialog.
 */
@SuppressWarnings("unused")
public final class AccountCapabilityPatch {
    private static final int RESTRICTED = 1;
    private static final int NOT_RESTRICTED = 2;

    /** Injection point. Called with the account check result (1 restricted, 2 not, 3 error). */
    public static int accountCheckResult(int result) {
        if (result == RESTRICTED) {
            Logger.printDebug(() -> "Account reported restricted by GmsCore; allowing sign-in");
            return NOT_RESTRICTED;
        }
        return result;
    }
}
