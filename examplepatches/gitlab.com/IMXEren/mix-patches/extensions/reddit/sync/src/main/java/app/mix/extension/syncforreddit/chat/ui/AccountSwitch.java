/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.chat.ui;

import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.util.Log;
import android.widget.Toast;

import app.mix.extension.syncforreddit.CurrentAccount;

/** Switches Sync's selected account the way Sync's own account switch does. */
public final class AccountSwitch {
    private static final String TAG = "MixChat";
    public static final String EXTRA_SWITCH = "switch_account";

    private AccountSwitch() {}

    /**
     * Opens [intent] for its "account", switching Sync to that account first when another is selected:
     * Sync restarts on the account with the screen on top. False when nothing had to change.
     */
    static boolean openAs(Activity activity, Intent intent) {
        String account = intent.getStringExtra("account");
        if (account == null || !intent.getBooleanExtra(EXTRA_SWITCH, false)
                || account.equalsIgnoreCase(CurrentAccount.name())) return false;
        String[] saved = savedAccount(activity, account);
        if (saved == null) {
            Log.i(TAG, "account switch unavailable");
            return false;
        }
        switchTo(activity, saved[0], saved[1]);
        Toast.makeText(activity.getApplicationContext(), "Switched to u/" + saved[0], Toast.LENGTH_SHORT).show();
        Intent main = activity.getPackageManager().getLaunchIntentForPackage(activity.getPackageName());
        if (main == null) return false;
        main.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        Intent screen = new Intent(intent);
        screen.removeExtra(EXTRA_SWITCH);
        screen.setFlags(0);
        activity.startActivities(new Intent[]{main, screen});
        activity.finish();
        return true;
    }

    /** [account]'s name as Sync saved it, which [account] may differ from in case, and its refresh token. */
    private static String[] savedAccount(Activity activity, String account) {
        try (Cursor cursor = activity.getContentResolver().query(accountsUri(),
                new String[]{"account_name", "account_refresh_token"}, "account_name = ? COLLATE NOCASE",
                new String[]{account}, null)) {
            if (cursor == null || !cursor.moveToFirst()) return null;
            String name = cursor.getString(0);
            String token = cursor.getString(1);
            return name == null || token == null || token.isEmpty() ? null : new String[]{name, token};
        } catch (RuntimeException unavailable) {
            return null;
        }
    }

    /** Sync's account list. Written during patching. */
    private static Uri accountsUri() {
        throw new UnsupportedOperationException();
    }

    /** Sync's account switch for [account] with its [token], without Sync's restart. Written during patching. */
    private static void switchTo(Activity activity, String account, String token) {
        throw new UnsupportedOperationException();
    }
}
