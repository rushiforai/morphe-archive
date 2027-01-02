package org.classicbudget.patch;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Adds one entry without changing the original drawer's header count. */
public final class NotificationReviewDrawer {
    private static String tr(String en, String pl) { return PlusLang.tr(en, pl); }
    private NotificationReviewDrawer() { }

    public static View attach(View budgetHeading) {
        Context context = budgetHeading.getContext();
        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);
        box.addView(budgetHeading, new LinearLayout.LayoutParams(-1, -2));
        TextView row = new TextView(context);
        row.setTextColor(Color.WHITE);
        row.setTextSize(15);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(context, 14), dp(context, 8), dp(context, 14), dp(context, 8));
        row.setMinHeight(dp(context, 46));
        PlusUi.id(row, "notification-review-drawer");
        GradientDrawable fill = new GradientDrawable();
        fill.setColor(0x2AFFFFFF);
        fill.setCornerRadius(dp(context, 8));
        row.setBackground(fill);
        row.setOnClickListener(v -> context.startActivity(new Intent(context, NotificationReviewActivity.class)));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.setMargins(dp(context, 10), dp(context, 3), dp(context, 10), dp(context, 8));
        box.addView(row, params);
        SharedPreferences state = MerchantStore.prefs(context);
        // The count also drops for notifications a bank import already covers: checked when the menu is attached,
        // when the app comes back to the front (window focus) and when a new notification arrives.
        ViewTreeObserver.OnWindowFocusChangeListener focus = hasFocus -> {
            if (!hasFocus) return;
            update(row);
            closeImported(context);
        };
        row.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            private final SharedPreferences.OnSharedPreferenceChangeListener change = (prefs, key) -> {
                // The count has two parts: recognized payments and the "Not recognized" ones, kept under their own key.
                if (key == null || "seen".equals(key) || UnknownAlerts.KEY.equals(key)) {
                    update(row);
                    closeImported(context);
                }
            };

            @Override public void onViewAttachedToWindow(View view) {
                state.registerOnSharedPreferenceChangeListener(change);
                view.getViewTreeObserver().addOnWindowFocusChangeListener(focus);
                update(row);
                closeImported(context);
            }

            @Override public void onViewDetachedFromWindow(View view) {
                state.unregisterOnSharedPreferenceChangeListener(change);
                view.getViewTreeObserver().removeOnWindowFocusChangeListener(focus);
            }
        });
        update(row);
        attachBank(context, box);
        // Budget open: launcher shortcut labels follow its language, From bank appears once a bank is connected.
        AppShortcuts.refresh(context);
        return box;
    }

    /**
     * "Z banku" right below, once a bank is connected: its text comes from the last download (to do, entries only in
     * YNAB, balance), and opening the app starts a background download when the chosen interval has passed.
     */
    private static void attachBank(Context context, LinearLayout box) {
        if (EnableBankingStore.connections(context).isEmpty()) return;
        TextView bank = new TextView(context);
        bank.setTextColor(Color.WHITE);
        bank.setTextSize(15);
        bank.setGravity(Gravity.CENTER_VERTICAL);
        bank.setPadding(dp(context, 14), dp(context, 8), dp(context, 14), dp(context, 8));
        bank.setMinHeight(dp(context, 46));
        PlusUi.id(bank, "bank-review-drawer");
        GradientDrawable fill = new GradientDrawable();
        fill.setColor(0x2AFFFFFF);
        fill.setCornerRadius(dp(context, 8));
        bank.setBackground(fill);
        bank.setOnClickListener(v -> context.startActivity(new Intent(context, EnableBankingActivity.class)
            .putExtra(EnableBankingActivity.EXTRA_FETCH, true)));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.setMargins(dp(context, 10), 0, dp(context, 10), dp(context, 8));
        box.addView(bank, params);
        SharedPreferences state = EnableBankingStore.prefs(context);
        // Payments entered in "To review" or by hand leave the count when the menu is back in front.
        ViewTreeObserver.OnWindowFocusChangeListener focus = hasFocus -> {
            if (hasFocus) BankSync.recount(context);
        };
        bank.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            private final SharedPreferences.OnSharedPreferenceChangeListener change = (prefs, key) -> {
                if (key == null || "drawer_summary".equals(key)) bank.post(() -> updateBank(bank));
            };

            @Override public void onViewAttachedToWindow(View view) {
                state.registerOnSharedPreferenceChangeListener(change);
                view.getViewTreeObserver().addOnWindowFocusChangeListener(focus);
                updateBank(bank);
            }

            @Override public void onViewDetachedFromWindow(View view) {
                state.unregisterOnSharedPreferenceChangeListener(change);
                view.getViewTreeObserver().removeOnWindowFocusChangeListener(focus);
            }
        });
        updateBank(bank);
        BankSync.maybeInBackground(context);
    }

    private static void updateBank(TextView bank) {
        bank.setText(EnableBankingStore.prefs(bank.getContext()).getString("drawer_summary", tr("From bank", "Z banku")));
    }

    /** Notifications a bank import already covers leave the count without opening "To review". */
    private static void closeImported(Context context) {
        if (MerchantStore.unread(context) == 0) return;
        Context app = context.getApplicationContext();
        SyncHealth.READER.execute(() -> NotificationEntry.closeImported(app));
    }

    private static void update(TextView row) {
        int count = MerchantStore.unread(row.getContext());
        row.setText(count == 0 ? tr("To review", "Do przejrzenia") : tr("To review (", "Do przejrzenia (") + count + ")");
        // Without notification access and with nothing to review the row says nothing: the setup stays in Narzędzia.
        row.setVisibility(count == 0 && !listening(row.getContext()) ? View.GONE : View.VISIBLE);
    }

    static boolean listening(Context context) {
        String enabled = android.provider.Settings.Secure.getString(context.getContentResolver(), "enabled_notification_listeners");
        return enabled != null && enabled.contains(context.getPackageName() + "/");
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}
