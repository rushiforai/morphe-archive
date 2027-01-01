package app.archivetune.microg.extension;

import android.accounts.Account;
import android.accounts.AccountManager;
import android.content.Context;
import android.os.Bundle;
import android.os.SystemClock;
import android.util.Log;

/**
 * Silent re-login for the "Automatic re-login" patch.
 *
 * ArchiveTune opens its login screen with a song's page when the saved session stops working. Instead of
 * showing microG's account picker, this asks microG for a sign-in for the account used last time, without any
 * screen. If that needs the user (first-time consent, account removed, microG refuses), or an automatic attempt
 * already ran in the last few minutes, the normal picker is shown instead.
 */
public final class AutoRelogin {
    /** Never retry silently more often than this; a second failure in a row goes to the picker. */
    private static final long MIN_INTERVAL_MS = 5 * 60_000L;

    private static volatile long lastAttemptAt = -MIN_INTERVAL_MS;

    private AutoRelogin() {
    }

    /** Returns false unless the "Automatic re-login" patch is applied. */
    public static boolean isEnabled() {
        return false; // Modified during patching.
    }

    /**
     * Starts a silent re-login if it applies to this login request. Returns false when it does not, so the
     * caller shows the account picker.
     */
    static boolean tryStart(Context context, String originalUrl, String accountType) {
        try {
            if (!isEnabled()) return false;
            if (!MicroGAuth.isLoginRecovery(originalUrl)) return false; // a normal Login tap keeps the picker
            String accountName = AccountMemory.rememberedAccount();
            if (accountName == null || accountType == null) return false;

            long now = SystemClock.elapsedRealtime();
            if (now - lastAttemptAt < MIN_INTERVAL_MS) {
                StatusMessages.show(StatusMessages.CHOOSE_ACCOUNT); // the picker opens next
                return false;
            }
            lastAttemptAt = now;

            StatusMessages.show(StatusMessages.SIGNING_IN);
            AccountMemory.beginRestoreWindow();
            request(context, new Account(accountName, accountType), 0);
            return true;
        } catch (Throwable t) {
            Log.w(MicroGAuth.TAG, "automatic re-login could not start", t);
            return false;
        }
    }

    private static void request(Context context, Account account, int serviceIndex) {
        String[] services = MicroGAuth.webLoginServices();
        if (serviceIndex >= services.length) {
            fallBack(context, "microG did not provide a sign-in");
            return;
        }
        // notifyAuthFailure = false and no Activity: microG answers without showing anything. If it needs the
        // user, the result carries an Intent instead of a token, and the picker flow takes over.
        AccountManager.get(context).getAuthToken(account, services[serviceIndex], null, false, future -> {
            String url = null;
            try {
                Bundle result = future.getResult();
                if (result.containsKey(AccountManager.KEY_INTENT)) {
                    fallBack(context, "microG needs confirmation");
                    return;
                }
                url = result.getString(AccountManager.KEY_AUTHTOKEN);
            } catch (Exception e) {
                Log.w(MicroGAuth.TAG, "silent weblogin request " + serviceIndex + " failed", e);
            }
            if (url != null && url.startsWith("http") && !url.contains("WILL_NOT_SIGN_IN")) {
                MicroGAuth.onWebLoginUrl(url);
            } else {
                request(context, account, serviceIndex + 1);
            }
        }, null);
    }

    private static void fallBack(Context context, String reason) {
        Log.i(MicroGAuth.TAG, "automatic re-login fell back to the account picker: " + reason);
        StatusMessages.show(StatusMessages.CHOOSE_ACCOUNT);
        MicroGAuth.startPicker(context);
    }
}
