package app.archivetune.microg.extension;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.SystemClock;
import android.util.Log;

/**
 * Remembers which microG account the user signs in with and which YouTube identity (main account or a brand
 * account) is in use, so the "Automatic re-login" patch can sign in again without asking and keep the identity.
 *
 * Identities are ArchiveTune "dataSyncId" values: "USER" (or "USER||") for the main account and
 * "DELEGATED||USER" for a brand account of the same Google account. Only these opaque IDs and the account's
 * name (an email address) are stored, in this app's own private preferences. No cookies, tokens or passwords.
 */
public final class AccountMemory {
    private static final String PREFS = "archivetune_microg";
    private static final String KEY_ACCOUNT = "microg_account";
    private static final String KEY_IDENTITY = "last_identity";

    /** How long after an automatic re-login starts the brand identity is restored. */
    private static final long RESTORE_WINDOW_MS = 120_000L;

    private static volatile String cachedIdentity;
    private static volatile boolean identityLoaded;
    private static volatile long restoreUntil;
    private static volatile boolean brandMessageDue;

    private AccountMemory() {
    }

    // ------------------------------------------------------------------------------------------
    // microG account
    // ------------------------------------------------------------------------------------------

    static void rememberAccount(String accountName) {
        SharedPreferences prefs = prefs();
        if (prefs != null && accountName != null) prefs.edit().putString(KEY_ACCOUNT, accountName).apply();
    }

    static String rememberedAccount() {
        SharedPreferences prefs = prefs();
        return prefs == null ? null : prefs.getString(KEY_ACCOUNT, null);
    }

    // ------------------------------------------------------------------------------------------
    // Identity (dataSyncId)
    // ------------------------------------------------------------------------------------------

    /** Called when an automatic re-login starts. */
    static void beginRestoreWindow() {
        restoreUntil = SystemClock.elapsedRealtime() + RESTORE_WINDOW_MS;
        brandMessageDue = true;
    }

    /**
     * Injected into PlaybackAuthState.normalized(), applied to the dataSyncId it is about to normalize. Every
     * account state the app builds or saves passes through there.
     *
     * Normally it only records the identity and returns it unchanged. During an automatic re-login it also
     * undoes one specific change: a fresh login always comes back as the main account, so if the last identity
     * was a brand account of the same Google account, the brand account is kept. Must never throw.
     */
    public static String adjustDataSyncId(String raw) {
        try {
            if (raw == null) return null;
            String value = raw.trim();
            if (value.isEmpty()) return raw;

            if (SystemClock.elapsedRealtime() < restoreUntil) {
                String last = lastIdentity();
                if (shouldRestore(last, value)) {
                    Log.i(MicroGAuth.TAG, "kept the brand account after automatic re-login");
                    if (brandMessageDue) {
                        brandMessageDue = false; // the app asks several times during one login
                        StatusMessages.show(StatusMessages.BRAND_KEPT);
                    }
                    return last;
                }
            }
            recordIdentity(value);
        } catch (Throwable t) {
            Log.w(MicroGAuth.TAG, "adjustDataSyncId failed", t);
        }
        return raw;
    }

    /** True if {@code last} is a brand identity and {@code incoming} is the main identity of the same account. */
    static boolean shouldRestore(String last, String incoming) {
        if (last == null || incoming == null) return false;
        String[] lastParts = split(last);
        String[] incomingParts = split(incoming);
        return lastParts[0] != null
                && incomingParts[0] == null
                && lastParts[1] != null
                && lastParts[1].equals(incomingParts[1]);
    }

    /** Returns {delegated (brand) id or null, user id or null}. */
    static String[] split(String dataSyncId) {
        String value = dataSyncId.trim().replace("%7C", "|").replace("%7c", "|");
        int separator = value.indexOf("||");
        if (separator < 0) return new String[]{null, emptyToNull(value)};
        String first = emptyToNull(value.substring(0, separator).trim());
        String second = emptyToNull(value.substring(separator + 2).trim());
        if (second == null) return new String[]{null, first};
        if (first == null) return new String[]{null, second};
        return new String[]{first, second};
    }

    private static String emptyToNull(String value) {
        return value == null || value.isEmpty() ? null : value;
    }

    private static String lastIdentity() {
        if (!identityLoaded) {
            SharedPreferences prefs = prefs();
            if (prefs != null) {
                cachedIdentity = prefs.getString(KEY_IDENTITY, null);
                identityLoaded = true;
            }
        }
        return cachedIdentity;
    }

    private static void recordIdentity(String value) {
        if (value.equals(lastIdentity())) return;
        cachedIdentity = value;
        SharedPreferences prefs = prefs();
        if (prefs != null) prefs.edit().putString(KEY_IDENTITY, value).apply();
    }

    @SuppressWarnings({"PrivateApi", "DiscouragedPrivateApi"})
    static Context appContext() {
        try {
            return (Application) Class.forName("android.app.ActivityThread")
                    .getMethod("currentApplication")
                    .invoke(null);
        } catch (Throwable t) {
            return null;
        }
    }

    private static SharedPreferences prefs() {
        try {
            Context app = appContext();
            return app == null ? null : app.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        } catch (Throwable t) {
            return null;
        }
    }
}
