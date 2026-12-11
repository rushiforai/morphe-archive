package org.classicbudget.patch;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.text.DateFormat;
import java.util.Date;

/** One place for recent sync results, unsent data, and the conflict review. */
public final class SyncStatusActivity extends Activity {
    private LinearLayout content;
    private boolean reading;
    private boolean active;
    private final Runnable periodic = this::refresh;
    private final SharedPreferences.OnSharedPreferenceChangeListener changes = (prefs, key) -> refresh();

    static boolean available(Context context) {
        return BackendSelector.hasActivity(context, SyncStatusActivity.class);
    }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        PlusUi.bar(this);
        setTitle(tr("Sync status", "Stan synchronizacji"));
        ScrollView scroll = new ScrollView(this);
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int space = Math.round(getResources().getDisplayMetrics().density * 12);
        content.setPadding(space, space, space, space);
        scroll.addView(content);
        setContentView(scroll);
    }

    @Override protected void onStart() {
        super.onStart();
        active = true;
        SyncHealth.prefs(this).registerOnSharedPreferenceChangeListener(changes);
        refresh();
    }

    @Override protected void onStop() {
        active = false;
        content.removeCallbacks(periodic);
        SyncHealth.prefs(this).unregisterOnSharedPreferenceChangeListener(changes);
        super.onStop();
    }

    private void refresh() {
        if (!active || reading) return;
        reading = true;
        Context app = getApplicationContext();
        SyncHealth.READER.execute(() -> {
            SyncHealth.Snapshot status = SyncHealth.snapshot(app);
            runOnUiThread(() -> {
                reading = false;
                if (!active) return;
                render(status);
                content.removeCallbacks(periodic);
                content.postDelayed(periodic, 30000);
            });
        });
    }

    private void render(SyncHealth.Snapshot status) {
        content.removeAllViews();
        if (status == null) {
            text(tr("Open a synced budget to see its status.", "Otwórz synchronizowany budżet, aby sprawdzić jego stan."), 16);
            return;
        }
        // One card: backend and verdict, the times and the waiting counts as "label … value" lines.
        boolean folder = "folder".equals(status.backend);
        LinearLayout card = PlusUi.card(this);
        card.addView(PlusUi.heading(this, SyncHealth.backendName(status.backend), folder ? tr("Syncthing transfers files from this folder to other devices.",
            "Syncthing odpowiada za przesłanie plików z tego folderu na inne urządzenia.") : null));
        String issue = SyncHealth.message(status);
        int waiting = status.counts == null ? -1 : status.counts.transactions + status.counts.budgeting + status.counts.schedules + status.counts.other;
        TextView verdict = new TextView(this);
        verdict.setTextSize(15);
        verdict.setPadding(PlusUi.dp(this, 14), PlusUi.dp(this, 2), PlusUi.dp(this, 14), PlusUi.dp(this, 8));
        if (!issue.isEmpty()) {
            verdict.setText("⚠ " + issue);
            verdict.setTextColor(0xFFE08A00);
        } else if (waiting > 0) {
            verdict.setText(tr("⚠ Waiting to be sent: ", "⚠ Czeka na wysłanie: ") + waiting);
            verdict.setTextColor(0xFFE08A00);
        } else if (waiting == 0) {
            verdict.setText(tr("✓ Everything sent", "✓ Wszystko wysłane"));
            verdict.setTextColor(0xFF2E9E5B);
        }
        if (verdict.getText().length() > 0) card.addView(verdict);
        card.addView(PlusUi.keyValue(this, tr("Last attempt", "Ostatnia próba"), time(status.attempted)));
        card.addView(PlusUi.keyValue(this, folder ? tr("Last successful folder sync", "Ostatnia udana synchronizacja")
            : tr("Last successful sync", "Ostatnia udana synchronizacja"), time(status.synced)));
        card.addView(PlusUi.keyValue(this, folder ? tr("Last write to shared folder", "Ostatni zapis do folderu")
            : tr("Last confirmed send", "Ostatnie potwierdzone wysłanie"), time(status.sent)));
        if (status.counts == null) {
            card.addView(PlusUi.small(this, tr("The local send queue could not be checked.", "Nie udało się sprawdzić kolejki na telefonie.")));
        } else {
            TextView title = PlusUi.small(this, tr("Items waiting on this phone", "Wpisy oczekujące na telefonie"));
            title.setPadding(PlusUi.dp(this, 14), PlusUi.dp(this, 12), PlusUi.dp(this, 14), PlusUi.dp(this, 2));
            card.addView(title);
            card.addView(PlusUi.keyValue(this, tr("Transactions", "Transakcje"), String.valueOf(status.counts.transactions)));
            card.addView(PlusUi.keyValue(this, tr("Budgeted amounts", "Budżetowanie"), String.valueOf(status.counts.budgeting)));
            card.addView(PlusUi.keyValue(this, tr("Scheduled transactions", "Zlecenia stałe"), String.valueOf(status.counts.schedules)));
            card.addView(PlusUi.keyValue(this, tr("Other", "Pozostałe"), String.valueOf(status.counts.other)));
        }
        View end = new View(this);
        card.addView(end, new LinearLayout.LayoutParams(1, PlusUi.dp(this, 10)));
        content.addView(card, PlusUi.cardParams(this));
        boolean webdav = "webdav".equals(status.backend);
        boolean limited = webdav && "limit".equals(status.issue);
        Button retry = button(limited ? tr("Retry after the pause", "Ponów po przerwie")
            : tr("Sync now", "Synchronizuj teraz"), "sync-health-retry");
        retry.setOnClickListener(v -> {
            if (limited && status.id.equals(SyncHealth.selected(this)) && "webdav".equals(BackendSelector.chosen())
                && DavProvider.authenticationStatus() == 429)
                DavProvider.clearAuthenticationBlock();
            if (!SyncHealth.retry(this, status.id))
                android.widget.Toast.makeText(this, tr("Could not start synchronization.", "Nie udało się uruchomić synchronizacji."),
                    android.widget.Toast.LENGTH_LONG).show();
        });
        if ("auth".equals(status.issue) && "dropbox".equals(status.backend)) {
            Button link = button(tr("Reconnect Dropbox", "Połącz Dropbox ponownie"), "sync-health-reconnect");
            link.setOnClickListener(v -> new DropboxProfile().a(this));
        } else if ("auth".equals(status.issue) && webdav) {
            Intent link = new Intent(this, WebDavSetupActivity.class).putExtra("reauthorize", true);
            if (BackendSelector.hasActivity(this, WebDavSetupActivity.class)) {
                Button change = button(tr("Update the app password", "Zaktualizuj hasło aplikacji"), "sync-health-reconnect");
                change.setOnClickListener(v -> startActivity(link));
            }
        }
        Intent conflicts = new Intent(this, ConflictReviewActivity.class);
        if (BackendSelector.hasActivity(this, ConflictReviewActivity.class)) {
            Button review = button(tr("Review conflicts", "Sprawdź konflikty"), "sync-health-conflicts");
            review.setOnClickListener(v -> startActivity(conflicts));
        }
    }

    private String time(long millis) {
        return millis == 0 ? tr("No result recorded yet", "Brak zapisanego wyniku")
            : DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(new Date(millis));
    }

    private void text(String value, int size) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        int space = Math.round(getResources().getDisplayMetrics().density * 8);
        view.setPadding(0, space, 0, space);
        content.addView(view);
    }

    private Button button(String label, String description) {
        // The first button of the screen is the main one (filled); the others are outlined.
        boolean main = true;
        for (int i = 0; i < content.getChildCount(); i++) if (content.getChildAt(i) instanceof Button) main = false;
        Button view = PlusUi.button(this, label, main, () -> { });
        view.setContentDescription(description);
        content.addView(view, PlusUi.buttonParams(this));
        return view;
    }

    private static String tr(String en, String pl) { return PlusLang.tr(en, pl); }
}
