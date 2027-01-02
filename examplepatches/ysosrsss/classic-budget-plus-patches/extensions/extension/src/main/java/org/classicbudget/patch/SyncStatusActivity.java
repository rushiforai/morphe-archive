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
public final class SyncStatusActivity extends PlusScreen {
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
        // A sync that is writing makes the first look wait.
        text(tr("Checking…", "Sprawdzam…"), 16);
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
            verdict.setTextColor(PlusUi.warning(this));
        } else if (waiting > 0) {
            verdict.setText(tr("⚠ Waiting to be sent: ", "⚠ Czeka na wysłanie: ") + waiting);
            verdict.setTextColor(PlusUi.warning(this));
        } else if (waiting == 0) {
            verdict.setText(tr("✓ Everything sent", "✓ Wszystko wysłane"));
            verdict.setTextColor(PlusUi.good(this));
        }
        if (verdict.getText().length() > 0) card.addView(verdict);
        card.addView(PlusUi.keyValue(this, tr("Last attempt", "Ostatnia próba"), time(status.attempted)));
        long pause = "webdav".equals(status.backend) ? DavProvider.pausedUntil() : 0;
        if (pause > 0) {
            View next = PlusUi.keyValue(this, tr("Next attempt", "Następna próba"), time(pause));
            PlusUi.id(next, "sync-health-pause");
            card.addView(next);
        }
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
            card.addView(PlusUi.keyValue(this, tr("Budgeting", "Budżetowanie"), String.valueOf(status.counts.budgeting)));
            card.addView(PlusUi.keyValue(this, tr("Scheduled transactions", "Zlecenia stałe"), String.valueOf(status.counts.schedules)));
            card.addView(PlusUi.keyValue(this, tr("Other", "Pozostałe"), String.valueOf(status.counts.other)));
        }
        View end = new View(this);
        card.addView(end, new LinearLayout.LayoutParams(1, PlusUi.dp(this, 10)));
        content.addView(card, PlusUi.cardParams(this));
        boolean webdav = "webdav".equals(status.backend);
        boolean limited = webdav && "limit".equals(status.issue);
        if ("reload".equals(status.issue)) {
            TextView why = PlusUi.small(this, tr("The copy on this phone is older than what this phone already sent, for example after moving the app's data from another phone. "
                + "YNAB blocked editing so that nothing gets overwritten. Loading again takes the current budget from the sync location and keeps the device letter.",
                "Kopia na tym telefonie jest starsza niż to, co ten telefon już wysłał, np. po przeniesieniu danych aplikacji z innego telefonu. "
                + "YNAB zablokował edycję, żeby niczego nie nadpisać. Ponowne wczytanie pobierze aktualny budżet i zachowa literę urządzenia."));
            why.setPadding(PlusUi.dp(this, 14), PlusUi.dp(this, 10), PlusUi.dp(this, 14), PlusUi.dp(this, 6));
            content.addView(why);
            button(tr("Load the budget again", "Wczytaj budżet ponownie"), "sync-health-reload").setOnClickListener(v -> reload(status, waiting));
        }
        boolean incoming = "incoming".equals(status.issue);
        if (incoming) {
            StringBuilder devices = new StringBuilder();
            for (SyncHealth.Missing device : status.missing) {
                devices.append("\n• ").append(device.name.isEmpty() ? tr("device ", "urządzenie ") + device.letter
                    : device.name + tr(" (letter ", " (litera ") + device.letter + ")").append(": ")
                    .append(PlusLang.count(device.files, "file", "files", "plik", "pliki", "plików"))
                    .append(tr(", since ", ", od ")).append(PlusUi.time(device.since));
            }
            TextView why = PlusUi.small(this, tr("This phone could not load changes from:", "Ten telefon nie wczytał zmian z:") + devices + "\n"
                + tr("Usually an earlier file from that device is still missing. Sync that device, then this phone. If this message stays, "
                + "open the budget in YNAB 4 on the computer, wait until it syncs and tap Load the budget again.",
                "Zwykle brakuje jeszcze wcześniejszego pliku z tego urządzenia. Zsynchronizuj tamto urządzenie, a potem ten telefon. Jeśli komunikat "
                + "zostanie, otwórz budżet w YNAB 4 na komputerze, poczekaj na synchronizację i dotknij „Wczytaj budżet ponownie”."));
            why.setPadding(PlusUi.dp(this, 14), PlusUi.dp(this, 10), PlusUi.dp(this, 14), PlusUi.dp(this, 6));
            PlusUi.id(why, "sync-health-missing");
            content.addView(why);
        }
        Button retry = button(limited ? tr("Try now", "Spróbuj teraz")
            : tr("Sync now", "Synchronizuj teraz"), "sync-health-retry");
        retry.setOnClickListener(v -> {
            if (limited && status.id.equals(SyncHealth.selected(this)) && "webdav".equals(BackendSelector.chosen())
                && DavProvider.authenticationStatus() == 429)
                DavProvider.clearAuthenticationBlock();
            if (!SyncHealth.retry(this, status.id))
                android.widget.Toast.makeText(this, tr("Could not start synchronization.", "Nie udało się uruchomić synchronizacji."),
                    android.widget.Toast.LENGTH_LONG).show();
        });
        if (incoming) {
            button(tr("Load the budget again", "Wczytaj budżet ponownie"), "sync-health-reload").setOnClickListener(v -> reload(status, waiting));
            button(tr("Hide this warning", "Ukryj to ostrzeżenie"), "sync-health-hide").setOnClickListener(v -> SyncHealth.hideMissing(this, status));
        }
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

    private void reload(SyncHealth.Snapshot status, int waiting) {
        if (waiting == 0) {
            startReload(status.id);
            return;
        }
        new PlusTheme.Alert(this).setTitle(tr("Load the budget again?", "Wczytać budżet ponownie?"))
            .setMessage(waiting < 0 ? tr("Plus could not check whether this phone has unsent changes. If it does, they will be lost.",
                    "Nie udało się sprawdzić, czy na tym telefonie są niewysłane zmiany. Jeśli są, przepadną.")
                : tr("Changes not sent from this phone will be lost: ", "Zmiany niewysłane z tego telefonu przepadną: ") + waiting + tr(". Write them down first.", ". Najpierw je spisz, np. na kartce."))
            .setPositiveButton(tr("Load again", "Wczytaj"), (dialog, which) -> startReload(status.id))
            .setNegativeButton(tr("Cancel", "Anuluj"), null).show();
    }

    private void startReload(String id) {
        try {
            if (!id.equals(SyncHealth.selected(this))) return;
            startActivity(SyncHealth.reload(id));
            finish();
        } catch (Exception unavailable) {
            android.widget.Toast.makeText(this, tr("Could not start. On the main screen tap Add transaction and choose Re-import now.",
                "Nie udało się uruchomić. Na głównym ekranie dotknij dodawania transakcji i wybierz Re-import now."),
                android.widget.Toast.LENGTH_LONG).show();
        }
    }

    private String time(long millis) {
        return millis == 0 ? tr("No result recorded yet", "Brak zapisanego wyniku")
            : PlusUi.time(millis);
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
        PlusUi.id(view, description);
        content.addView(view, PlusUi.buttonParams(this));
        return view;
    }

    private static String tr(String en, String pl) { return PlusLang.tr(en, pl); }
}
