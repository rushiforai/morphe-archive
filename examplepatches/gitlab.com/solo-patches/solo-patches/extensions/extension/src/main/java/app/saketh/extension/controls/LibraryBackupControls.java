package app.saketh.extension.controls;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.ContentResolver;
import android.content.Intent;
import android.net.Uri;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import app.saketh.extension.library.LibraryBackupFile;
import app.saketh.extension.library.LibraryBackupFile.Book;
import app.saketh.extension.library.LibraryBackupNative;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.atomic.AtomicBoolean;

final class LibraryBackupControls {
    private static final int BACKUP = 712;
    private static final int RESTORE = 713;
    private static final AtomicBoolean WORKING = new AtomicBoolean();

    private final Activity activity;
    private final ControlsUi ui;
    private TextView status;
    private boolean picking;

    LibraryBackupControls(Activity activity, ControlsUi ui) { this.activity = activity; this.ui = ui; }

    void add(LinearLayout parent) {
        ui.section(parent, "LIBRARY");
        LinearLayout card = ui.card(parent);
        card.setPadding(ui.dp(16), ui.dp(16), ui.dp(16), ui.dp(16));
        card.addView(ui.text("Save books and their last saved reading positions in a .wnlibrary file. "
                + "Chapter text, downloads and purchases are not included.", 13, ui.muted, false));
        addAction(card, "Back up Library", BACKUP);
        addAction(card, "Restore Library backup", RESTORE);
        status = ui.text("", 13, ui.muted, false);
        status.setPadding(0, ui.dp(8), 0, 0);
        status.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        status.setVisibility(View.GONE);
        card.addView(status);
    }

    private void addAction(LinearLayout card, String title, int request) {
        Button button = ui.button(title, request == BACKUP);
        button.setOnClickListener(view -> pick(request));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.topMargin = ui.dp(8);
        card.addView(button, params);
    }

    private void pick(int request) {
        if (picking) return;
        if (WORKING.get()) { busy(); return; }
        boolean backup = request == BACKUP;
        Intent intent = new Intent(backup ? Intent.ACTION_CREATE_DOCUMENT : Intent.ACTION_OPEN_DOCUMENT)
                .addCategory(Intent.CATEGORY_OPENABLE).setType(backup ? "application/octet-stream" : "*/*");
        if (backup) intent.putExtra(Intent.EXTRA_TITLE, "WebNovel-Library.wnlibrary");
        try {
            activity.startActivityForResult(intent, request);
            picking = true;
        } catch (ActivityNotFoundException unavailable) {
            message("Document picker unavailable", "This device has no document picker for Library backups.");
        }
    }

    void result(int request, int result, Intent data) {
        if (request != BACKUP && request != RESTORE) return;
        picking = false;
        if (result != Activity.RESULT_OK) return;
        Uri file = data == null ? null : data.getData();
        if (file == null || !ContentResolver.SCHEME_CONTENT.equals(file.getScheme())) {
            message("Could not open the file", "Choose a file using the document picker.");
            return;
        }
        ContentResolver resolver = activity.getApplicationContext().getContentResolver();
        if (request == BACKUP) {
            run("Backing up Library…", "Backup failed", "If a file was created, it may be incomplete.", () -> {
                List<Book> books = LibraryBackupNative.exportBooks();
                OutputStream fileStream = resolver.openOutputStream(file, "wt");
                if (fileStream == null) throw new IOException("Document provider returned no output stream");
                try (OutputStream out = new BufferedOutputStream(fileStream)) {
                    LibraryBackupFile.write(out, books);
                }
                int count = books.size();
                return () -> message("Library backed up", "Books saved: " + count);
            });
        } else {
            run("Checking Library backup…", "Cannot read Library backup",
                    "Choose a complete .wnlibrary backup. Your Library did not change.", () -> {
                        InputStream fileStream = resolver.openInputStream(file);
                        if (fileStream == null) throw new IOException("Document provider returned no input stream");
                        List<Book> books;
                        try (InputStream in = new BufferedInputStream(fileStream)) {
                            books = LibraryBackupFile.read(in);
                        }
                        return () -> confirmRestore(books);
                    });
        }
    }

    private void confirmRestore(List<Book> books) {
        new AlertDialog.Builder(activity).setTitle("Restore into Library?")
                .setMessage("Books in backup: " + books.size() + "\n\n"
                        + "Existing books and their reading progress will stay as they are. "
                        + "WebNovel may sync restored books to the account you're signed in to.")
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton("Restore", (dialog, which) -> restore(books)).show();
    }

    private void restore(List<Book> books) {
        run("Restoring Library backup…", "Restore did not finish", "Check Library before trying again.", () -> {
            LibraryBackupNative.Result result = LibraryBackupNative.importBooks(books);
            return () -> message("Library restore results", "Added: " + result.added + "\nSkipped: " + result.skipped
                    + "\nFailed: " + result.failed + "\nAdded books that kept existing progress: " + result.progressNotRestored
                    + "\n\nReopen Library to see the restored books.");
        });
    }

    private void run(String progress, String errorTitle, String errorMessage, Callable<Runnable> work) {
        if (!WORKING.compareAndSet(false, true)) { busy(); return; }
        status.setVisibility(View.VISIBLE);
        status.setText(progress);
        new Thread(() -> {
            Runnable completion;
            try {
                completion = work.call();
            } catch (Exception failure) {
                completion = () -> message(errorTitle, errorMessage);
            }
            Runnable onComplete = completion;
            activity.runOnUiThread(() -> {
                WORKING.set(false);
                if (activity.isFinishing() || activity.isDestroyed()) return;
                status.setVisibility(View.GONE);
                onComplete.run();
            });
        }, "WebNovel-library-backup").start();
    }

    private void busy() {
        Toast.makeText(activity, "A Library backup operation is already running.", Toast.LENGTH_SHORT).show();
    }

    private void message(String title, String detail) {
        new AlertDialog.Builder(activity).setTitle(title).setMessage(detail)
                .setPositiveButton(android.R.string.ok, null).show();
    }
}
