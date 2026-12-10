package app.morphe.extension.miuinotes.account;

import android.accounts.AccountManager;
import android.app.Service;
import android.content.Intent;
import android.os.IBinder;

/** Bound by the system AccountManager; declared in the manifest by the "Xiaomi account login" patch. */
public final class XiaomiAccountService extends Service {
    private XiaomiAuthenticator authenticator;

    @Override
    public void onCreate() {
        authenticator = new XiaomiAuthenticator(this);
    }

    @Override
    public IBinder onBind(Intent intent) {
        if (intent != null && AccountManager.ACTION_AUTHENTICATOR_INTENT.equals(intent.getAction())) {
            return authenticator.getIBinder();
        }
        return null;
    }
}
