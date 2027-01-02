package org.classicbudget.patch;

import android.app.Activity;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;
import android.provider.DocumentsContract;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.io.IOException;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

public final class DiagnosticsActivity extends PlusScreen {
    private static final int SAVE_REPORT = 1;
    private static final int SAVE_FULL_LOG = 2;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable update = this::refresh;
    private TextView status;
    private TextView dropboxTls;
    private Button recording;
    private Button export;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        PlusUi.bar(this);
        setTitle(tr("Diagnostics", "Diagnostyka"));
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        int inset = Math.round(12 * getResources().getDisplayMetrics().density);
        page.setPadding(inset, inset, inset, inset);
        TextView help = new TextView(this);
        help.setText(tr("Records app events for up to 15 minutes. The report contains event codes and no budget or location data.",
            "Nagrywa zdarzenia aplikacji przez maksymalnie 15 minut. Raport zawiera kody zdarzeń bez danych budżetu i lokalizacji."));
        // Texts in a card, buttons full width below it: the same look as the other Plus screens.
        LinearLayout card = PlusUi.card(this);
        card.setPadding(PlusUi.dp(this, 14), PlusUi.dp(this, 12), PlusUi.dp(this, 14), PlusUi.dp(this, 12));
        page.addView(card, PlusUi.cardParams(this));
        card.addView(help);
        dropboxTls = new TextView(this);
        PlusUi.id(dropboxTls, "diagnostics-dropbox-tls");
        card.addView(dropboxTls);
        status = new TextView(this);
        status.setPadding(0, PlusUi.dp(this, 6), 0, 0);
        card.addView(status);
        recording = PlusUi.button(this, "", true, () -> { });
        PlusUi.id(recording, "diagnostics-recording");
        recording.setOnClickListener(view -> {
            if (PlusDiagnostics.active(this)) PlusDiagnostics.stop(this);
            else PlusDiagnostics.begin(this);
            refresh();
        });
        page.addView(recording, PlusUi.buttonParams(this));
        export = PlusUi.button(this, "", false, () -> { });
        export.setText(tr("Export short recording…", "Eksportuj krótkie nagranie…"));
        PlusUi.id(export, "diagnostics-export");
        export.setOnClickListener(view -> destination(SAVE_REPORT, "YNAB-Plus-diagnostics.txt"));
        page.addView(export, PlusUi.buttonParams(this));
        TextView fullHelp = new TextView(this);
        fullHelp.setText(tr("The full app log works independently of recording and contains the app's own entries still kept by the phone, also from before a crash or a restart. It may include budget or location data.",
            "Pełny log działa niezależnie od nagrania i zawiera wpisy aplikacji, które telefon jeszcze pamięta, także sprzed awarii lub ponownego uruchomienia. Może zawierać dane budżetu lub lokalizacji."));
        fullHelp.setTextSize(13);
        fullHelp.setTextColor(PlusUi.secondary(this));
        fullHelp.setPadding(PlusUi.dp(this, 4), PlusUi.dp(this, 18), PlusUi.dp(this, 4), 0);
        page.addView(fullHelp);
        Button full = PlusUi.button(this, "", false, () -> { });
        full.setText(tr("Export full app log…", "Eksportuj pełny log aplikacji…"));
        PlusUi.id(full, "diagnostics-full-export");
        full.setOnClickListener(view -> destination(SAVE_FULL_LOG, "YNAB-Plus-full-log.txt"));
        page.addView(full, PlusUi.buttonParams(this));
        ScrollView scroll = new ScrollView(this);
        scroll.addView(page);
        setContentView(scroll);
    }

    @Override protected void onResume() {
        super.onResume();
        refresh();
    }

    @Override protected void onPause() {
        handler.removeCallbacks(update);
        super.onPause();
    }

    private void refresh() {
        handler.removeCallbacks(update);
        boolean active = PlusDiagnostics.active(this);
        boolean hasReport = !PlusDiagnostics.contents(this).isEmpty();
        dropboxTls.setText(PlusDiagnostics.dropboxTls(this));
        status.setText(active ? tr("Recording", "Nagrywanie trwa") : tr("Recording stopped", "Nagrywanie zatrzymane"));
        recording.setText(active ? tr("Stop recording", "Zatrzymaj nagrywanie") : hasReport
            ? tr("Start a new recording", "Rozpocznij nowe nagranie") : tr("Start recording", "Rozpocznij nagrywanie"));
        export.setEnabled(!active && hasReport);
        export.setAlpha(export.isEnabled() ? 1f : 0.45f);
        if (active) handler.postDelayed(update, 1000);
    }

    private void destination(int request, String filename) {
        Intent destination = new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
            .setType("text/plain").putExtra(Intent.EXTRA_TITLE, filename);
        if (Build.VERSION.SDK_INT >= 26) destination.putExtra(DocumentsContract.EXTRA_INITIAL_URI,
            DocumentsContract.buildDocumentUri("com.android.externalstorage.documents", "primary:Download"));
        try {
            startActivityForResult(destination, request);
        } catch (RuntimeException unavailable) {
            feedback(false);
        }
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if ((request != SAVE_REPORT && request != SAVE_FULL_LOG) || result != RESULT_OK || data == null
            || data.getData() == null) return;
        SyncHealth.READER.execute(() -> {
            boolean success = export(request, data);
            runOnUiThread(() -> feedback(success));
        });
    }

    private boolean export(int request, Intent data) {
        try {
            String report = request == SAVE_FULL_LOG ? fullLog() : PlusDiagnostics.contents(this);
            try (OutputStream stream = getContentResolver().openOutputStream(data.getData(), "wt")) {
                if (stream == null) return false;
                stream.write(report.getBytes(StandardCharsets.UTF_8));
            }
            return true;
        } catch (IOException | RuntimeException unavailable) {
            return false;
        }
    }

    /**
     * Android gives an app only its own lines, those of its earlier processes included: after a crash the reason is in
     * the process that is gone. The crash buffer keeps it longest.
     */
    private static String fullLog() throws IOException {
        String header = "YNAB Plus full app log · this process: " + Process.myPid() + "\n";
        String crashes = logcat("crash", 400, 64 * 1024), main = logcat("main", 3000, 512 * 1024);
        return header + "\n== Crashes\n" + (crashes.isEmpty() ? "None in the phone's log.\n" : crashes)
            + "\n== Log\n" + (main.isEmpty() ? "No log entries available for this app.\n" : main);
    }

    /** The newest lines of one buffer, at most {@code limit} characters. */
    private static String logcat(String buffer, int lines, int limit) throws IOException {
        java.lang.Process logcat = new ProcessBuilder("logcat", "-b", buffer, "-t", Integer.toString(lines), "-v", "threadtime")
            .redirectErrorStream(true).start();
        Pattern entry = Pattern.compile("^\\d{2}-\\d{2}\\s+\\S+\\s+\\d+\\s+\\d+\\s+.*$");
        java.util.ArrayDeque<String> kept = new java.util.ArrayDeque<>();
        int size = 0;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(logcat.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!entry.matcher(line).matches()) continue;
                kept.add(line);
                size += line.length() + 1;
                while (size > limit) size -= kept.remove().length() + 1;
            }
        } finally {
            logcat.destroy();
        }
        StringBuilder result = new StringBuilder();
        for (String line : kept) result.append(line).append('\n');
        return result.toString();
    }

    private void feedback(boolean success) {
        Toast.makeText(this, success ? tr("Report saved", "Raport zapisany")
            : tr("Could not save the report", "Nie udało się zapisać raportu"), Toast.LENGTH_SHORT).show();
    }

    private static String tr(String en, String pl) { return PlusLang.tr(en, pl); }
}
