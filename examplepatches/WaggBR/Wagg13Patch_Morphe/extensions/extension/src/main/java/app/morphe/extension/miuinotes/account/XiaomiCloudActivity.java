package app.morphe.extension.miuinotes.account;

import android.accounts.Account;
import android.accounts.AccountManager;
import android.accounts.AccountManagerCallback;
import android.accounts.AccountManagerFuture;
import android.app.Activity;
import android.content.ContentResolver;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.View;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

/**
 * Minimal replacement for the Mi Cloud settings screen of the MIUI firmware: sign in/out, auto sync
 * toggle and "sync now" for the notes sync adapter that ships inside the app.
 */
public final class XiaomiCloudActivity extends Activity {
    /** Content authority of the notes provider; also the authority the sync adapter is registered for. */
    private static final String AUTHORITY = "notes";

    private TextView statusView;
    private Switch autoSyncSwitch;
    private Button syncNowButton;
    private Button accountButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTitle("Xiaomi Cloud");

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(20);
        root.setPadding(pad, pad, pad, pad);

        statusView = new TextView(this);
        statusView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        root.addView(statusView);

        autoSyncSwitch = new Switch(this);
        autoSyncSwitch.setText("Sync notes automatically");
        autoSyncSwitch.setPadding(0, dp(16), 0, dp(8));
        root.addView(autoSyncSwitch);

        syncNowButton = new Button(this);
        syncNowButton.setText("Sync now");
        root.addView(syncNowButton);

        accountButton = new Button(this);
        root.addView(accountButton);

        setContentView(root);
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        final Account account = XiaomiAccounts.find(this);
        autoSyncSwitch.setOnCheckedChangeListener(null);

        if (account == null) {
            statusView.setText("Not signed in to a Xiaomi account.");
            autoSyncSwitch.setVisibility(View.GONE);
            syncNowButton.setVisibility(View.GONE);
            accountButton.setText("Sign in");
            accountButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    signIn();
                }
            });
            return;
        }

        statusView.setText("Signed in as " + account.name + syncStateText(account));
        autoSyncSwitch.setVisibility(View.VISIBLE);
        autoSyncSwitch.setChecked(ContentResolver.getSyncAutomatically(account, AUTHORITY));
        autoSyncSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton button, boolean checked) {
                ContentResolver.setIsSyncable(account, AUTHORITY, 1);
                ContentResolver.setSyncAutomatically(account, AUTHORITY, checked);
            }
        });

        syncNowButton.setVisibility(View.VISIBLE);
        syncNowButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                syncNow(account);
            }
        });

        accountButton.setText("Sign out");
        accountButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AccountManager.get(XiaomiCloudActivity.this).removeAccountExplicitly(account);
                refresh();
            }
        });
    }

    private void signIn() {
        AccountManager.get(this).addAccount(XiaomiAccounts.TYPE, null, null, null, this,
                new AccountManagerCallback<Bundle>() {
                    @Override
                    public void run(AccountManagerFuture<Bundle> future) {
                        refresh();
                    }
                }, null);
    }

    private void syncNow(Account account) {
        // These extras are the ones the in-app sync adapter reads to skip its battery/wifi/temperature gates.
        Bundle extras = new Bundle();
        extras.putBoolean(ContentResolver.SYNC_EXTRAS_MANUAL, true);
        extras.putBoolean(ContentResolver.SYNC_EXTRAS_EXPEDITED, true);
        extras.putBoolean("force", true);
        extras.putBoolean("micloud_ignore_temperature", true);
        extras.putBoolean("micloud_ignore_wifi_settings", true);
        extras.putBoolean("micloud_ignore_battery_low", true);

        ContentResolver.setIsSyncable(account, AUTHORITY, 1);
        ContentResolver.requestSync(account, AUTHORITY, extras);
        Toast.makeText(this, "Sync requested", Toast.LENGTH_SHORT).show();
        statusView.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (!isFinishing()) refresh();
            }
        }, 2000);
    }

    private static String syncStateText(Account account) {
        if (ContentResolver.isSyncActive(account, AUTHORITY)) return "\nSyncing...";
        if (ContentResolver.isSyncPending(account, AUTHORITY)) return "\nSync pending...";
        return "";
    }

    private int dp(int value) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                getResources().getDisplayMetrics()));
    }
}
