package app.morphe.extension.miuinotes.account;

import android.accounts.Account;
import android.accounts.AccountManager;
import android.content.Context;

/** Constants shared by the in-app Xiaomi account (authenticator, login screen, miui shim). */
public final class XiaomiAccounts {
    private XiaomiAccounts() {}

    /** Same account type the MIUI "Xiaomi Account" system app registers; the app asks for it by name. */
    public static final String TYPE = "com.xiaomi";

    /** Read by the app via AccountManager.getUserData; for Xiaomi accounts it is the "cUserId" value. */
    static final String KEY_ENCRYPTED_USER_ID = "encrypted_user_id";
    static final String KEY_DEVICE_ID = "device_id";

    /** Service id used to prime the account right after login (also what the app requests most). */
    static final String PRIME_SID = "micloud";

    static final String TAG = "MiuiNotesLogin";

    /** First Xiaomi account known to this app, or null when signed out. */
    public static Account find(Context context) {
        Account[] accounts = AccountManager.get(context).getAccountsByType(TYPE);
        return accounts.length > 0 ? accounts[0] : null;
    }
}
