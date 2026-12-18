package app.template.extension.xswipe;

import android.accounts.Account;
import android.accounts.AccountManager;
import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONObject;

import java.util.Iterator;

/**
 * Export/import the X login token (AccountManager account) as JSON via the clipboard,
 * so a signed-in profile can hand its session to another profile/device where the
 * Play Integrity login check fails (e.g. Secure Folder). Reachable from its own
 * launcher icon, before and after signing in. The exported text is a full credential.
 */
public final class LoginTokenActivity extends Activity {

    // The Piko clone patch renames the account type to the new package name
    // (com.twitter.android.piko.auth.login), so derive it at runtime.
    private String accountType() {
        return getPackageName() + ".auth.login";
    }
    private static final String TOKEN_TYPE = "com.twitter.android.oauth.token";
    private static final String SECRET_TYPE = "com.twitter.android.oauth.token.secret";
    private static final String[] USER_DATA_KEYS = {
            "account_user_id",
            "account_state",
            "account_field_version",
            "account_user_type",
            "account_settings",
            "account_teams_contributor",
            "account_teams_contributees",
            "account_user_info",
            "account_can_access_x_payments",
            "account_is_x_payments_enrolled",
            "com.twitter.android.oauth.token.teamsContributeeUserId"
    };

    private EditText text;
    private LinearLayout accountList;
    private Account selectedAccount;

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    private android.graphics.drawable.GradientDrawable pill(int color, int strokeColor) {
        android.graphics.drawable.GradientDrawable d = new android.graphics.drawable.GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(100));
        if (strokeColor != 0) d.setStroke(dp(1), strokeColor);
        return d;
    }

    private Button pillButton(String label, boolean filled) {
        Button b = new Button(this);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextSize(16);
        b.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        b.setTextColor(filled ? Color.BLACK : Color.WHITE);
        b.setBackground(pill(filled ? Color.WHITE : Color.BLACK, filled ? 0 : 0xFF536471));
        b.setPadding(dp(24), dp(12), dp(24), dp(12));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(12);
        b.setLayoutParams(lp);
        return b;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(Color.BLACK);
        getWindow().setNavigationBarColor(Color.BLACK);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.BLACK);
        int statusBar = 0;
        int resId = getResources().getIdentifier("status_bar_height", "dimen", "android");
        if (resId > 0) statusBar = getResources().getDimensionPixelSize(resId);
        root.setPadding(dp(24), statusBar + dp(16), dp(24), dp(24));

        TextView title = new TextView(this);
        title.setText("Login token");
        title.setTextColor(Color.WHITE);
        title.setTextSize(28);
        title.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        root.addView(title);

        TextView note = new TextView(this);
        note.setText("Export copies the selected account as JSON. Import adds an account "
                + "from exported JSON, then reopen X.\n\n"
                + "The exported text is a full credential: never send it to anyone, "
                + "and clear the clipboard after importing.");
        note.setTextColor(0xFF71767B);
        note.setTextSize(15);
        note.setPadding(0, dp(12), 0, dp(8));
        root.addView(note);

        TextView pickLabel = new TextView(this);
        pickLabel.setText("Account to export");
        pickLabel.setTextColor(Color.WHITE);
        pickLabel.setTextSize(17);
        pickLabel.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        pickLabel.setPadding(0, dp(16), 0, dp(4));
        root.addView(pickLabel);

        accountList = new LinearLayout(this);
        accountList.setOrientation(LinearLayout.VERTICAL);
        root.addView(accountList);

        Button export = pillButton("Export token", true);
        export.setOnClickListener(v -> {
            if (checkSelfPermission(android.Manifest.permission.GET_ACCOUNTS)
                    != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{android.Manifest.permission.GET_ACCOUNTS}, 1);
            } else {
                exportToken();
            }
        });
        root.addView(export);

        Button importButton = pillButton("Import token", false);
        importButton.setOnClickListener(v -> importToken());
        root.addView(importButton);

        text = new EditText(this);
        text.setHint("Paste exported JSON here, or leave empty to use the clipboard");
        text.setTextColor(Color.WHITE);
        text.setHintTextColor(0xFF71767B);
        text.setTextSize(14);
        text.setGravity(Gravity.TOP);
        text.setMinLines(5);
        android.graphics.drawable.GradientDrawable box = new android.graphics.drawable.GradientDrawable();
        box.setColor(Color.BLACK);
        box.setCornerRadius(dp(16));
        box.setStroke(dp(1), 0xFF536471);
        text.setBackground(box);
        text.setPadding(dp(16), dp(12), dp(16), dp(12));
        LinearLayout.LayoutParams textLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f);
        textLp.topMargin = dp(16);
        text.setLayoutParams(textLp);
        root.addView(text);

        setContentView(root);
        refreshAccounts();
    }

    @android.annotation.SuppressLint("MissingPermission")
    private void refreshAccounts() {
        accountList.removeAllViews();
        try {
            Account[] accounts = AccountManager.get(this).getAccountsByType(accountType());
            if (accounts.length == 0) {
                TextView empty = new TextView(this);
                empty.setText("No signed-in account in this profile");
                empty.setTextColor(0xFF71767B);
                empty.setPadding(0, dp(8), 0, dp(8));
                accountList.addView(empty);
                selectedAccount = null;
                return;
            }
            if (selectedAccount == null) selectedAccount = accounts[0];
            for (Account account : accounts) {
                boolean selected = account.name.equals(selectedAccount.name);
                Button row = pillButton("@" + account.name + (selected ? "  ✓" : ""), selected);
                row.setGravity(Gravity.CENTER);
                row.setOnClickListener(v -> {
                    selectedAccount = account;
                    refreshAccounts();
                });
                accountList.addView(row);
            }
        } catch (Exception e) {
            toast("Could not list accounts: " + e.getMessage());
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(requestCode, permissions, results);
        if (requestCode == 1 && results.length > 0
                && results[0] == android.content.pm.PackageManager.PERMISSION_GRANTED) {
            refreshAccounts();
            exportToken();
        } else if (requestCode == 1) {
            toast("Accounts permission is needed to export");
        }
    }

    private void exportToken() {
        try {
            AccountManager am = AccountManager.get(this);
            Account[] accounts = am.getAccountsByType(accountType());
            if (accounts.length == 0) {
                toast("No signed-in X account in this profile");
                return;
            }
            Account account = selectedAccount != null ? selectedAccount : accounts[0];
            JSONObject json = new JSONObject();
            json.put("username", account.name);
            json.put("token", am.peekAuthToken(account, TOKEN_TYPE));
            json.put("secret", am.peekAuthToken(account, SECRET_TYPE));
            JSONObject userData = new JSONObject();
            for (String key : USER_DATA_KEYS) {
                String value = am.getUserData(account, key);
                if (value != null) userData.put(key, value);
            }
            json.put("userdata", userData);
            String out = json.toString(2);
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            cm.setPrimaryClip(ClipData.newPlainText("x-login-token", out));
            text.setText(out);
            toast("Token for @" + account.name + " copied");
        } catch (Exception e) {
            toast("Export failed: " + e.getMessage());
        }
    }

    private void importToken() {
        try {
            String input = text.getText().toString().trim();
            if (input.isEmpty()) {
                ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                ClipData clip = cm.getPrimaryClip();
                if (clip != null && clip.getItemCount() > 0) {
                    CharSequence pasted = clip.getItemAt(0).coerceToText(this);
                    if (pasted != null) input = pasted.toString().trim();
                }
            }
            JSONObject json = new JSONObject(input);
            String username = json.optString("username");
            String token = json.optString("token");
            String secret = json.optString("secret");
            if (username.isEmpty() || token.isEmpty() || secret.isEmpty()) {
                toast("Missing username/token/secret");
                return;
            }
            Bundle userData = new Bundle();
            JSONObject data = json.optJSONObject("userdata");
            if (data != null) {
                Iterator<String> keys = data.keys();
                while (keys.hasNext()) {
                    String key = keys.next();
                    userData.putString(key, data.optString(key));
                }
            }
            Account account = new Account(username, accountType());
            AccountManager am = AccountManager.get(this);
            boolean added = am.addAccountExplicitly(account, null, userData);
            if (!added) {
                for (String key : userData.keySet()) {
                    am.setUserData(account, key, userData.getString(key));
                }
            }
            am.setAuthToken(account, TOKEN_TYPE, token);
            am.setAuthToken(account, SECRET_TYPE, secret);
            text.setText("");
            toast("Imported @" + username + ". Restarting X…");
            restartApp();
        } catch (Exception e) {
            toast("Import failed: " + e.getMessage());
        }
    }

    /** Relaunch X in a fresh process so it picks up the imported account. */
    private void restartApp() {
        try {
            android.content.Intent launch = getPackageManager()
                    .getLaunchIntentForPackage(getPackageName());
            if (launch != null) {
                launch.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK
                        | android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK);
                android.app.PendingIntent pending = android.app.PendingIntent.getActivity(
                        this, 0, launch,
                        android.app.PendingIntent.FLAG_CANCEL_CURRENT
                                | android.app.PendingIntent.FLAG_IMMUTABLE);
                android.app.AlarmManager alarm =
                        (android.app.AlarmManager) getSystemService(Context.ALARM_SERVICE);
                alarm.set(android.app.AlarmManager.RTC,
                        System.currentTimeMillis() + 600, pending);
            }
        } catch (Exception ignored) { }
        new android.os.Handler(getMainLooper()).postDelayed(() -> {
            finishAffinity();
            System.exit(0);
        }, 400);
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
}
