package app.geminipatch.extension;

import android.accounts.AccountManager;
import android.content.Context;

/** Render sign-in guidance only for the specific Discover rejection seen without an account. */
public final class DiscoverSignIn {
    private DiscoverSignIn() {}

    static boolean rejected(Throwable failure) {
        for (int depth = 0; failure != null && depth < 8; depth++, failure = failure.getCause()) {
            String message = failure.getMessage();
            if (message != null && message.startsWith("INVALID_ARGUMENT: Application credential header not valid.")) {
                return true;
            }
        }
        return false;
    }

    public static boolean shouldOffer(Context context, Throwable failure) {
        if (context == null || !rejected(failure)) return false;
        try {
            return AccountManager.get(context).getAccountsByType(MicrogConfig.VENDOR).length == 0;
        } catch (RuntimeException unavailable) {
            return false;
        }
    }
}
