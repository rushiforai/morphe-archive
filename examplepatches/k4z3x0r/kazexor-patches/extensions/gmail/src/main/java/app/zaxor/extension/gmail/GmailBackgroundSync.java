/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/gmail/src/main/java/app/zaxor/extension/gmail/GmailBackgroundSync.java
// Java / Android API 26+ / MicroG-RE periodic mail sync scheduler for Gmail X0R
// Portions derived from https://github.com/bearinmindcat/morphe-patches (org.ungoogled.gmail.BackgroundSync, GPL-3.0).
// Modified by https://github.com/k4z3x0r/kazexor-patches

package app.zaxor.extension.gmail;

import android.accounts.Account;
import android.app.Application;
import android.content.ContentProviderClient;
import android.content.ContentResolver;
import android.content.Context;
import android.os.Build;
import android.os.Bundle;
import android.os.Parcelable;

@SuppressWarnings("unused")
public final class GmailBackgroundSync {

    private static final String ACCOUNT_TYPE = "app.revanced";
    private static final String ACCOUNTS_PROVIDER = "app.revanced.android.gms.auth.accounts";
    private static final String AUTHORITY_SUFFIX = ".gmail-ls";

    private GmailBackgroundSync() {
    }

    public static void start(Application app, int minutes) {
        if (app == null) return;
        new Thread(() -> schedule(app, minutes), "Zaxor-gmail-sync").start();
    }

    private static void schedule(Application app, int minutes) {
        try {
            for (int i = 0; app.getBaseContext() == null && i < 600; i++) {
                Thread.sleep(50);
            }
            Context context = app.getBaseContext();
            if (context == null) return;
            String authority = context.getPackageName() + AUTHORITY_SUFFIX;
            for (Account account : googleAccounts(context)) {
                if (ContentResolver.getIsSyncable(account, authority) < 0) {
                    ContentResolver.setIsSyncable(account, authority, 1);
                    ContentResolver.setSyncAutomatically(account, authority, true);
                }
                if (minutes > 0
                        && ContentResolver.getIsSyncable(account, authority) > 0
                        && ContentResolver.getSyncAutomatically(account, authority)) {
                    ContentResolver.addPeriodicSync(account, authority, Bundle.EMPTY, minutes * 60L);
                } else {
                    ContentResolver.removePeriodicSync(account, authority, Bundle.EMPTY);
                }
            }
        } catch (Throwable t) {
            GmailLogger.warn("Gmail background sync setup failed", t);
        }
    }

    @SuppressWarnings("deprecation")
    private static Account[] googleAccounts(Context context) throws Exception {
        ContentProviderClient client = context.getContentResolver().acquireUnstableContentProviderClient(ACCOUNTS_PROVIDER);
        if (client == null) return new Account[0];
        try {
            Bundle extras = new Bundle();
            extras.putString("callingActivity", "");
            Bundle result = client.call("get_accounts", ACCOUNT_TYPE, extras);
            Parcelable[] found = result == null ? null : result.getParcelableArray("accounts");
            if (found == null) return new Account[0];
            Account[] accounts = new Account[found.length];
            for (int i = 0; i < found.length; i++) {
                accounts[i] = (Account) found[i];
            }
            return accounts;
        } finally {
            if (Build.VERSION.SDK_INT >= 24) {
                client.close();
            } else {
                client.release();
            }
        }
    }
}
