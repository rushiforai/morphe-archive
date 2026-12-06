package org.classicbudget.patch;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;

/** Only a valid return for the current authorization may open the internal banking screen. */
public final class BankConsentReturn extends Activity {
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        Intent incoming = getIntent();
        Uri data = incoming.getData();
        try {
            if (Intent.ACTION_VIEW.equals(incoming.getAction()) && data != null
                && EnableBankingCore.APP_SCHEME.equals(data.getScheme()) && "callback".equals(data.getHost())) {
                SharedPreferences prefs = EnableBankingStore.prefs(this);
                EnableBankingCore.validateCallback(data.toString(), prefs.getString("pending_state", ""),
                    prefs.getLong("pending_started", 0), System.currentTimeMillis() / 1000);
                startActivity(new Intent(this, EnableBankingActivity.class).setData(data));
            }
        } catch (EnableBankingCore.BankException ignored) {
            // An expired or unsolicited callback has no access to the settings screen.
        } finally {
            finish();
        }
    }
}
