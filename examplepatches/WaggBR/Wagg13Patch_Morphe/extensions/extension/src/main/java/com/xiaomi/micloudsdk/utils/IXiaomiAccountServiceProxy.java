package com.xiaomi.micloudsdk.utils;

import android.accounts.Account;
import android.os.IBinder;

/**
 * The app only reaches this when getUserData("encrypted_user_id") came back empty and it falls back to
 * binding the system Xiaomi account service, which does not exist here. Returning null makes that
 * fallback fail cleanly instead of crashing on a missing class.
 */
public final class IXiaomiAccountServiceProxy {
    private IXiaomiAccountServiceProxy() {}

    public static String getEncryptedUserId(IBinder service, Account account) {
        return null;
    }
}
