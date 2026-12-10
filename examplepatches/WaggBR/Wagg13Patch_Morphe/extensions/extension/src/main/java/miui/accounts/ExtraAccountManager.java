package miui.accounts;

import android.accounts.Account;
import android.content.Context;

import app.morphe.extension.miuinotes.account.XiaomiAccounts;

public final class ExtraAccountManager {
    private ExtraAccountManager() {}

    /**
     * The Xiaomi account registered with AccountManager, or null when signed out. Outside MIUI that
     * only exists when the "Xiaomi account login" patch is applied; otherwise this stays null.
     */
    public static Account getXiaomiAccount(Context context) {
        return XiaomiAccounts.find(context);
    }
}
