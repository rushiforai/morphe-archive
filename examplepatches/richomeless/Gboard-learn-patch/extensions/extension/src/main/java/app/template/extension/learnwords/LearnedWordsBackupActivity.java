package app.template.extension.learnwords;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.json.JSONException;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.template.extension.ui.GboardUi;

/**
 * "Learned words" settings screen: export the words Gboard learned to a JSON file, or import such
 * a file (merged with the words already there). The file is picked with the system file picker, so
 * no storage permission is needed and a backup can be restored after reinstalling.
 */
public final class LearnedWordsBackupActivity extends Activity {
    private static final int REQUEST_EXPORT = 7101;
    private static final int REQUEST_IMPORT = 7102;
    private static final int MAX_FILE_BYTES = 16 * 1024 * 1024;

    private final Handler main = new Handler(Looper.getMainLooper());
    private final ExecutorService io = Executors.newSingleThreadExecutor();

    private GboardUi ui;
    private TextView countView;
    private TextView captionView;
    private TextView statusView;
    private View exportRow;
    private View importRow;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ui = GboardUi.begin(this);
        super.onCreate(savedInstanceState);
        setTitle("Learned words");
        ui.configureWindow();
        setContentView(buildContent());
        refreshCount();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        io.shutdown();
    }

    // ---- UI ----

    private View buildContent() {
        LinearLayout root = ui.root("Learned words");
        LinearLayout column = ui.column();

        column.addView(ui.hint("Back up the words Gboard learned from your typing, or restore "
                + "them from a backup file. Importing merges the file with the words already "
                + "learned, so nothing is lost."));

        LinearLayout stat = ui.card();
        countView = ui.text("", 32, ui.accent);
        captionView = ui.text("", 14, ui.textSecondary);
        stat.addView(countView);
        stat.addView(captionView);
        LinearLayout.LayoutParams statParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        statParams.bottomMargin = ui.dp(24);
        column.addView(stat, statParams);

        exportRow = ui.row(GboardUi.ICON_UP, "Export backup",
                "Save the learned words to a file");
        exportRow.setOnClickListener(v -> startExport());
        importRow = ui.row(GboardUi.ICON_DOWN, "Import backup",
                "Merge a backup file with the learned words");
        importRow.setOnClickListener(v -> startImport());
        View viewRow = ui.row(GboardUi.ICON_LIST, "View learned words",
                "Browse the words, most used first");
        viewRow.setOnClickListener(
                v -> startActivity(new Intent(this, LearnedWordsListActivity.class)));
        ui.group(column).add(exportRow).add(importRow).add(viewRow);

        statusView = ui.hint("");
        column.addView(statusView);

        ui.addScrolling(root, column);
        return root;
    }

    private void setBusy(boolean busy) {
        exportRow.setEnabled(!busy);
        importRow.setEnabled(!busy);
        exportRow.setAlpha(busy ? 0.5f : 1f);
        importRow.setAlpha(busy ? 0.5f : 1f);
    }

    private void showResult(final String message) {
        main.post(() -> {
            if (isDestroyed()) {
                return;
            }
            statusView.setText(message);
            setBusy(false);
            refreshCount();
        });
    }

    private void refreshCount() {
        io.execute(() -> {
            String big;
            String caption;
            try {
                if (LearnWordsRuntime.prepareForBackup(this)) {
                    big = String.format(Locale.getDefault(), "%,d",
                            LearnWordsRuntime.learnedWordCount());
                    caption = "learned words";
                } else {
                    big = "-";
                    caption = "Learned words are not loaded yet";
                }
            } catch (Throwable t) {
                big = "-";
                caption = "Learned words are not available";
            }
            final String shownBig = big;
            final String shownCaption = caption;
            main.post(() -> {
                if (!isDestroyed()) {
                    countView.setText(shownBig);
                    captionView.setText(shownCaption);
                }
            });
        });
    }

    // ---- Export / import ----

    private void startExport() {
        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("application/json");
        intent.putExtra(Intent.EXTRA_TITLE, "gboard-learned-words-"
                + new SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(new Date()) + ".json");
        launch(intent, REQUEST_EXPORT);
    }

    private void startImport() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        intent.putExtra(Intent.EXTRA_MIME_TYPES,
                new String[] {"application/json", "text/plain", "application/octet-stream"});
        launch(intent, REQUEST_IMPORT);
    }

    private void launch(Intent intent, int requestCode) {
        try {
            startActivityForResult(intent, requestCode);
        } catch (ActivityNotFoundException e) {
            statusView.setText("No file picker is available on this device.");
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK || data == null || data.getData() == null) {
            return;
        }
        final Uri uri = data.getData();
        if (requestCode == REQUEST_EXPORT) {
            runExport(uri);
        } else if (requestCode == REQUEST_IMPORT) {
            runImport(uri);
        }
    }

    private void runExport(final Uri uri) {
        setBusy(true);
        statusView.setText("Exporting...");
        io.execute(() -> {
            String message;
            try {
                if (!LearnWordsRuntime.prepareForBackup(this)) {
                    message = "Learned words are not ready yet. Try again in a moment.";
                } else {
                    byte[] bytes = LearnWordsRuntime.exportLearnedWords()
                            .getBytes(StandardCharsets.UTF_8);
                    try (OutputStream out = getContentResolver().openOutputStream(uri, "wt")) {
                        if (out == null) {
                            throw new IOException("Could not open the file");
                        }
                        out.write(bytes);
                    }
                    message = "Exported " + LearnWordsRuntime.learnedWordCount() + " words.";
                }
            } catch (Throwable t) {
                message = "Export failed: " + describe(t);
            }
            showResult(message);
        });
    }

    private void runImport(final Uri uri) {
        setBusy(true);
        statusView.setText("Importing...");
        io.execute(() -> {
            String message;
            try {
                if (!LearnWordsRuntime.prepareForBackup(this)) {
                    message = "Learned words are not ready yet. Try again in a moment.";
                } else {
                    String json = readText(uri);
                    int changed = LearnWordsRuntime.importLearnedWords(json);
                    message = changed < 0
                            ? "Import failed: storage is not ready."
                            : "Imported. " + changed + " words added or updated.";
                }
            } catch (JSONException e) {
                message = "That file is not a Gboard learned-words backup.";
            } catch (Throwable t) {
                message = "Import failed: " + describe(t);
            }
            showResult(message);
        });
    }

    private String readText(Uri uri) throws IOException {
        try (InputStream in = getContentResolver().openInputStream(uri)) {
            if (in == null) {
                throw new IOException("Could not open the file");
            }
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[16 * 1024];
            int read;
            while ((read = in.read(buffer)) != -1) {
                out.write(buffer, 0, read);
                if (out.size() > MAX_FILE_BYTES) {
                    throw new IOException("The file is too large");
                }
            }
            return new String(out.toByteArray(), StandardCharsets.UTF_8);
        }
    }

    private static String describe(Throwable t) {
        String message = t.getMessage();
        return message == null || message.isEmpty() ? t.getClass().getSimpleName() : message;
    }
}
