package app.larptok.extension.badge;

import app.larptok.extension.Reflect;

/**
 * Called from TikTok's User model getters for its verification fields. A larp-verified account
 * (see {@link VerifiedAccounts}) answers like a verified creator, whose customVerify reads
 * "Verified account"; TikTok then draws its own badge wherever it draws the name: feed, comments,
 * search, follower lists, your own videos.
 *
 * Only the getters answer; the fields keep TikTok's values. An account TikTok already shows as
 * verified (creator or business) is left exactly as it is.
 */
@SuppressWarnings("unused")
public final class UserVerify {
    /** What TikTok's server sends for a verified creator. */
    private static final String VERIFIED = "Verified account";

    private UserVerify() {
    }

    public static String customVerify(String real, Object user) {
        if (real != null && !real.isEmpty()) return real;
        try {
            if (!VerifiedAccounts.isLarpVerified(Reflect.string(user, "uid"))) return real;
            // A business account carries its badge in enterpriseVerifyReason instead.
            String business = Reflect.string(user, "enterpriseVerifyReason");
            return business != null && !business.isEmpty() ? real : VERIFIED;
        } catch (Throwable t) {
            return real;
        }
    }
}
