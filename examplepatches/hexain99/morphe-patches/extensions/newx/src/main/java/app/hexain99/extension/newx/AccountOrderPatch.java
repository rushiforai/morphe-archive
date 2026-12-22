package app.hexain99.extension.newx;

import android.accounts.Account;
import android.accounts.AccountManager;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.text.TextUtils;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import app.morphe.extension.crimera.settings.SettingsRegistry;

/**
 * Keeps the logged-in accounts in the order the user chose. NewX sorts its account list by
 * numeric user id; the patch routes those comparisons through {@link #compareUserIds}.
 */
@SuppressWarnings("unused")
public final class AccountOrderPatch {
    private static final String TAG = "hexain99";
    private static final String PREFS = "hexain99";
    private static final String KEY_ORDER = "account_order";

    private static final String SETTINGS_CATEGORY_ID = "hexain99.accounts";
    private static final String SETTINGS_ACTION_ID = "hexain99.accounts.order";
    /** After Piko's own categories, whose orders run from 100 to 600. */
    private static final int SETTINGS_CATEGORY_ORDER = 700;

    /** User id to position in the saved order. Ids the user has not placed sort after these. */
    private static volatile Map<Long, Integer> ranks;

    private AccountOrderPatch() {
    }

    /**
     * Replaces {@code Long.compareTo} in NewX's account comparators.
     * Orders by saved position, then by id as before, so the order stays total.
     */
    public static int compareUserIds(Long a, Object b) {
        Long other = (Long) b;
        Map<Long, Integer> ranks = getRanks();
        Integer rankA = ranks.get(a);
        Integer rankB = ranks.get(other);
        int byRank = Integer.compare(
                rankA != null ? rankA : Integer.MAX_VALUE,
                rankB != null ? rankB : Integer.MAX_VALUE);
        return byRank != 0 ? byRank : a.compareTo(other);
    }

    /**
     * Called by the patch at the start of Piko's {@code SettingsRegistry.load()}: adds an Accounts
     * category with an "Account order" action to Piko Settings.
     */
    public static void registerSettings() {
        if (SettingsRegistry.isLoaded()) return;
        SettingsRegistry.registerCategory(
                SETTINGS_CATEGORY_ID,
                "hexain99_accounts_category_title",
                "hexain99_accounts_category_summary",
                "ic_vector_accounts_stroke",
                SETTINGS_CATEGORY_ORDER);
        SettingsRegistry.registerAction(
                SETTINGS_CATEGORY_ID,
                SETTINGS_ACTION_ID,
                "hexain99_account_order_title",
                "hexain99_account_order_summary",
                0);
        SettingsRegistry.configureAction(SETTINGS_ACTION_ID, AccountOrderSettingsAction.DESCRIPTOR);
    }

    static void showReorderDialog(Activity activity) {
        if (activity == null) return;
        try {
            List<UserAccount> accounts = loadAccounts(activity);
            Collections.sort(accounts, (x, y) -> compareUserIds(x.id, y.id));
            new ReorderDialog(activity, accounts).show();
        } catch (Exception e) {
            Log.e(TAG, "Could not show the account order dialog", e);
        }
    }

    private static Map<Long, Integer> getRanks() {
        Map<Long, Integer> current = ranks;
        if (current != null) return current;
        current = new HashMap<>();
        Context context = Utils.getContext();
        String saved = context == null ? null
                : context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_ORDER, null);
        if (!TextUtils.isEmpty(saved)) {
            for (String id : saved.split(",")) {
                try {
                    current.put(Long.parseLong(id), current.size());
                } catch (NumberFormatException ignored) {
                }
            }
        }
        ranks = current;
        return current;
    }

    private static void saveOrder(List<UserAccount> accounts) {
        String order = null;
        if (accounts != null) {
            List<String> ids = new ArrayList<>();
            for (UserAccount account : accounts) ids.add(String.valueOf(account.id));
            order = TextUtils.join(",", ids);
        }
        SharedPreferences.Editor editor =
                Utils.getContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit();
        if (order == null) editor.remove(KEY_ORDER);
        else editor.putString(KEY_ORDER, order);
        editor.commit();
        ranks = null;
    }

    /** Reads the logged-in accounts the same way NewX does: its accounts in the system AccountManager. */
    private static List<UserAccount> loadAccounts(Context context) {
        int typeId = context.getResources().getIdentifier("account_type", "string", context.getPackageName());
        if (typeId == 0) {
            typeId = context.getResources().getIdentifier("account_type", "string", "com.twitter.android");
        }
        String accountType = context.getString(typeId);

        AccountManager manager = AccountManager.get(context);
        List<UserAccount> accounts = new ArrayList<>();
        for (Account account : manager.getAccountsByType(accountType)) {
            String id = manager.getUserData(account, "account_user_id");
            if (id == null) continue;
            try {
                accounts.add(new UserAccount(
                        Long.parseLong(id),
                        manager.getUserData(account, "com.twitter.android.name"),
                        manager.getUserData(account, "com.twitter.android.username")));
            } catch (NumberFormatException ignored) {
            }
        }
        return accounts;
    }

    private static final class UserAccount {
        final long id;
        final String name;
        final String username;

        UserAccount(long id, String name, String username) {
            this.id = id;
            this.name = name;
            this.username = username;
        }
    }

    /** A list of accounts with up and down buttons on each row. */
    private static final class ReorderDialog {
        private final Activity activity;
        private final List<UserAccount> accounts;
        private final LinearLayout rows;

        ReorderDialog(Activity activity, List<UserAccount> accounts) {
            this.activity = activity;
            this.accounts = accounts;
            this.rows = new LinearLayout(activity);
            rows.setOrientation(LinearLayout.VERTICAL);
            int padding = dp(16);
            rows.setPadding(padding, dp(8), padding, 0);
        }

        void show() {
            render();
            ScrollView scroll = new ScrollView(activity);
            scroll.addView(rows);

            boolean night = (activity.getResources().getConfiguration().uiMode
                    & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
            int theme = night
                    ? android.R.style.Theme_DeviceDefault_Dialog_Alert
                    : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert;

            new AlertDialog.Builder(activity, theme)
                    .setTitle("Account order")
                    .setView(scroll)
                    // NewX reloads its account list when its main screen starts again, which
                    // happens when the user leaves Piko Settings.
                    .setPositiveButton("Save", (dialog, which) -> saveOrder(accounts))
                    .setNeutralButton("Reset", (dialog, which) -> saveOrder(null))
                    .setNegativeButton(android.R.string.cancel, null)
                    .show();
        }

        private void render() {
            rows.removeAllViews();
            for (int i = 0; i < accounts.size(); i++) {
                rows.addView(row(i));
            }
        }

        private LinearLayout row(int index) {
            UserAccount account = accounts.get(index);

            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setMinimumHeight(dp(56));

            TextView label = new TextView(activity);
            label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            String name = TextUtils.isEmpty(account.name) ? String.valueOf(account.id) : account.name;
            label.setText(TextUtils.isEmpty(account.username) ? name : name + "\n@" + account.username);
            row.addView(label, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

            row.addView(moveButton("↑", "Move up", index, index - 1));
            row.addView(moveButton("↓", "Move down", index, index + 1));
            return row;
        }

        private Button moveButton(String text, String description, int from, int to) {
            Button button = new Button(activity, null, android.R.attr.borderlessButtonStyle);
            button.setText(text);
            button.setContentDescription(description);
            button.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
            button.setMinWidth(dp(48));
            button.setMinimumWidth(dp(48));
            button.setEnabled(to >= 0 && to < accounts.size());
            button.setOnClickListener(v -> {
                Collections.swap(accounts, from, to);
                render();
            });
            return button;
        }

        private int dp(int value) {
            return Math.round(value * activity.getResources().getDisplayMetrics().density);
        }
    }
}
