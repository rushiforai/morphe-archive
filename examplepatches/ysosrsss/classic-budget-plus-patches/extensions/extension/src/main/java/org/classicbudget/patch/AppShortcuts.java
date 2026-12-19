package org.classicbudget.patch;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;

/**
 * Launcher shortcuts (long press on the app icon): New transaction, To review and From bank. Each one goes through
 * the original StartActivity like the widget does, so the budget and the passcode open first; the category screen
 * then opens the target (NewTransactionWidget.ready).
 */
public final class AppShortcuts {
    private static final String TAG = "CBPlusShortcuts";
    private static final String OPEN = "org.classicbudget.patch.AppShortcuts$OpenActivity";
    private static final String REVIEW = "org.classicbudget.patch.NotificationReviewActivity";
    private static final String BANK = "org.classicbudget.patch.EnableBankingActivity";
    /** Raise when the icons or intents change: the launcher keeps its own copy of published shortcuts. */
    private static final int VERSION = 2;

    private AppShortcuts() { }

    /** Application.onCreate: labels in the language known so far. */
    public static void publish(Context context) {
        Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        new Thread(() -> update(app), "Plus shortcuts").start();
    }

    /** Again once a budget is open: Polish labels for a Polish budget, From bank after a bank was connected. */
    static void refresh(Context context) {
        publish(context);
    }

    private static synchronized void update(Context context) {
        if (Build.VERSION.SDK_INT < 25) return;
        // Only the "App shortcuts" patch declares the shortcut activity; without it nothing is published.
        if (!declared(context, OPEN)) return;
        try {
            ShortcutManager manager = context.getSystemService(ShortcutManager.class);
            if (manager == null) return;
            List<ShortcutInfo> wanted = new ArrayList<>();
            // Order wished by the user: To review, From bank, New transaction last (rank 0 sits next to the icon).
            wanted.add(shortcut(context, NewTransactionWidget.TARGET_ADD, PlusLang.tr("New transaction", "Nowa transakcja"),
                "cb_shortcut_add", 2));
            // Same rule as the drawer row: To review only with notification access or something waiting.
            if (declared(context, REVIEW)
                && (NotificationReviewDrawer.listening(context) || MerchantStore.unread(context) > 0)) {
                // The counts of the drawer rows, so a long press shows what waits without opening the app.
                int unread = MerchantStore.unread(context);
                wanted.add(shortcut(context, NewTransactionWidget.TARGET_REVIEW, PlusLang.tr("To review", "Do przejrzenia") + (unread > 0 ? " (" + unread + ")" : ""),
                    "cb_shortcut_review", 0));
            }
            // Like the drawer row: From bank only once a bank is connected.
            if (declared(context, BANK) && !EnableBankingStore.connections(context).isEmpty()) {
                int todo = EnableBankingStore.prefs(context).getInt("drawer_todo", 0);
                wanted.add(shortcut(context, NewTransactionWidget.TARGET_BANK, PlusLang.tr("From bank", "Z banku") + (todo > 0 ? " (" + todo + ")" : ""),
                    "cb_shortcut_bank", 1));
            }
            android.content.SharedPreferences state = context.getSharedPreferences("cb-plus-shortcuts", Context.MODE_PRIVATE);
            boolean current = state.getInt("version", 0) == VERSION;
            if (current && same(manager.getDynamicShortcuts(), wanted)) return;
            // Publishing is rate limited for apps in the background, so it is done only when something changed.
            if (manager.setDynamicShortcuts(wanted)) {
                state.edit().putInt("version", VERSION).apply();
            } else {
                Log.w(TAG, "shortcuts rate limited");
            }
        } catch (RuntimeException failure) {
            // A launcher or system without shortcut support must not affect the app start.
            Log.w(TAG, "shortcuts not published", failure);
        }
    }

    private static ShortcutInfo shortcut(Context context, String target, String label, String icon, int rank) {
        Intent open = new Intent(Intent.ACTION_VIEW).setComponent(new ComponentName(context.getPackageName(), OPEN))
            .putExtra(NewTransactionWidget.TARGET, target)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        ShortcutInfo.Builder builder = new ShortcutInfo.Builder(context, "cb_" + target)
            .setShortLabel(label)
            .setLongLabel(label)
            .setRank(rank)
            .setIntent(open);
        int id = context.getResources().getIdentifier(icon, "drawable", context.getPackageName());
        if (id != 0) builder.setIcon(Icon.createWithResource(context, id));
        return builder.build();
    }

    private static boolean same(List<ShortcutInfo> current, List<ShortcutInfo> wanted) {
        if (current.size() != wanted.size()) return false;
        for (int i = 0; i < wanted.size(); i++) {
            ShortcutInfo want = wanted.get(i);
            ShortcutInfo found = null;
            for (ShortcutInfo have : current) {
                if (have.getId().equals(want.getId())) found = have;
            }
            if (found == null) return false;
            if (!String.valueOf(found.getShortLabel()).equals(String.valueOf(want.getShortLabel()))) return false;
            if (found.getRank() != want.getRank()) return false;
        }
        return true;
    }

    private static boolean declared(Context context, String activity) {
        try {
            context.getPackageManager().getActivityInfo(new ComponentName(context.getPackageName(), activity), 0);
            return true;
        } catch (PackageManager.NameNotFoundException missing) {
            return false;
        }
    }

    /** The shortcut target: hands its request to the original start, like the widget. */
    public static final class OpenActivity extends Activity {
        @Override protected void onCreate(Bundle state) {
            super.onCreate(state);
            String target = getIntent() == null ? null : getIntent().getStringExtra(NewTransactionWidget.TARGET);
            if (target == null) target = NewTransactionWidget.TARGET_ADD;
            startActivity(NewTransactionWidget.request(this, target));
            finish();
        }
    }
}
