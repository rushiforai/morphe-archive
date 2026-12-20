package app.bensonheimer.backup;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Rect;
import android.net.Uri;
import android.text.InputType;
import android.util.Base64;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.Closeable;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

public final class PlannerBackup {
    // Implemented by the patched activity and Realm class, respectively.
    public interface Host {
        void tintBackupRow(View row);
        void configureBackupField(View field, String label, String help, boolean password);
        void backupFieldError(View field, String error);
        Dialog backupSheet(String title, String detail, View form, String action);
        Dialog backupProgress(boolean restoring);
        void backupError(String message);
        Snapshot openPlanner();
        void restorePlanner(String id);
    }
    public interface Snapshot extends Closeable {
        void writeSnapshot(File destination);
    }

    private static final int EXPORT = 0x5310, IMPORT = 0x5311;
    private static final AtomicBoolean busy = new AtomicBoolean();
    private final Activity activity;
    private final Host host;

    private PlannerBackup(Activity activity) {
        this.activity = activity;
        this.host = (Host) activity;
    }

    // Resource IDs in School Planner 9.1.0 (720). Keep the original text styles,
    // theme attributes, ripple drawables and translated action labels.
    private static final int BACKUP_LAYOUT = 0x7f0d001f, BACKUP_PANEL = 0x7f0a04f5;
    private static final int TOP_ROW = 0x7f0a010e, BOTTOM_ROW = 0x7f0a0106;
    private static final int THIS_DEVICE = 0x7f140323, EXPORT_LABEL = 0x7f1401a3, UPLOAD_LABEL = 0x7f1401e0;
    private static final int RESTORE_LABEL = 0x7f14005c, RESTORE_ACTION = 0x7f140062;
    private static final int RESTORE_WARNING = 0x7f14005d, BACKUP_COMPLETE = 0x7f140052;
    private static final int INPUT_LAYOUT = 0x7f0d017a, TEXT_FIELD = 0x7f0a0673, INPUT = 0x7f0a0231;
    private static final int CONTINUE = 0x7f140191, POSITIVE = 0x7f0a0539;
    private static final int SCROLL_CONTENT = 0x7f0a0551;

    public static void attach(Activity activity, ViewGroup loginPanel) {
        // Both account panels are toggled by onStart. Add independent sections
        // alongside them so the file actions remain available when signed out.
        ViewGroup parent = (ViewGroup) loginPanel.getParent();
        PlannerBackup ui = new PlannerBackup(activity);
        ui.section(parent, 0, activity.getString(THIS_DEVICE), EXPORT_LABEL,
                () -> ui.pick(true), () -> ui.pick(false));
        ui.section(parent, 1, "WebDAV", UPLOAD_LABEL,
                () -> ui.webDav(true), () -> ui.webDav(false));
    }

    private void section(ViewGroup parent, int index, String title, int action, Runnable save, Runnable restore) {
        // Inflate a fresh copy. The activity's bound controls and listeners stay intact.
        View template = View.inflate(activity, BACKUP_LAYOUT, null);
        ViewGroup panel = (ViewGroup) template.findViewById(BACKUP_PANEL);
        TextView heading = (TextView) panel.getChildAt(0);
        ViewGroup top = (ViewGroup) panel.findViewById(TOP_ROW);
        ViewGroup bottom = (ViewGroup) panel.findViewById(BOTTOM_ROW);
        ((ViewGroup) panel.getParent()).removeView(panel);
        panel.setLayoutTransition(null);
        panel.removeAllViews();
        panel.setId(View.NO_ID);
        panel.setSaveFromParentEnabled(false);
        heading.setText(title);
        panel.addView(heading);
        row(panel, title, top, action, save);
        row(panel, title, bottom, RESTORE_LABEL, restore);
        parent.addView(panel, index);
    }

    private void row(ViewGroup panel, String title, ViewGroup row, int label, Runnable action) {
        row.setId(View.NO_ID);
        TextView text = (TextView) row.getChildAt(0);
        text.setId(View.NO_ID);
        text.setText(label);
        host.tintBackupRow(row);
        row.setFocusable(true);
        row.setContentDescription(title + ", " + text.getText());
        row.setOnClickListener(v -> action.run());
        panel.addView(row);
    }

    private void pick(boolean export) {
        Intent intent = new Intent(export ? "android.intent.action.CREATE_DOCUMENT" : "android.intent.action.OPEN_DOCUMENT");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType(export ? "application/octet-stream" : "*/*");
        if (export) intent.putExtra(Intent.EXTRA_TITLE, "backup-db.realm");
        try {
            activity.startActivityForResult(intent, export ? EXPORT : IMPORT);
        } catch (android.content.ActivityNotFoundException e) {
            message("No document picker is available.");
        }
    }

    public static void result(Activity activity, int request, int status, Intent data) {
        if ((request != IMPORT && request != EXPORT) || status != Activity.RESULT_OK || data == null) return;
        PlannerBackup ui = new PlannerBackup(activity);
        Uri uri = data.getData();
        if (uri == null || !"content".equals(uri.getScheme())) {
            ui.message("Choose a document using the Android file picker.");
            return;
        }
        if (request == EXPORT) {
            ui.export(file -> {
                try (InputStream in = new FileInputStream(file);
                     OutputStream out = activity.getContentResolver().openOutputStream(uri, "wt")) {
                    BackupFiles.copy(in, out);
                }
            });
        } else {
            ui.restore(file -> {
                try (InputStream in = activity.getContentResolver().openInputStream(uri);
                     OutputStream out = new FileOutputStream(file)) {
                    BackupFiles.copy(in, out);
                }
            });
        }
    }

    private final class Field {
        final View box;
        final EditText input;

        Field(LinearLayout form, String label, int variation, String help) {
            View field = View.inflate(activity, INPUT_LAYOUT, null);
            box = field.findViewById(TEXT_FIELD);
            input = (EditText) field.findViewById(INPUT);
            box.setId(View.NO_ID);
            input.setId(View.NO_ID);
            field.setSaveFromParentEnabled(false);
            input.setSaveEnabled(false);
            input.setSingleLine();
            android.graphics.Typeface font = input.getTypeface();
            input.setInputType(InputType.TYPE_CLASS_TEXT | variation);
            input.setTypeface(font);
            host.configureBackupField(box, label, help, variation == InputType.TYPE_TEXT_VARIATION_PASSWORD);
            form.addView(field);
        }

        void error(String detail) {
            host.backupFieldError(box, detail);
            if (detail != null) input.requestFocus();
        }
    }

    private static void keepFieldVisible(Dialog dialog, LinearLayout form, Field... fields) {
        View viewport = dialog.findViewById(SCROLL_CONTENT);
        // The Material dialog resizes for the keyboard. Focus can move before
        // that resize, or while the keyboard is already open (including Next).
        Runnable reveal = () -> {
            for (Field field : fields) {
                if (!field.input.isFocused()) continue;
                // Include the floating label and validation message when they fit.
                View target = field.box.getHeight() <= viewport.getHeight() ? field.box : field.input;
                Rect bounds = new Rect();
                target.getDrawingRect(bounds);
                target.requestRectangleOnScreen(bounds, true);
                break;
            }
        };
        form.getViewTreeObserver().addOnGlobalFocusChangeListener((oldView, newView) -> form.post(reveal));
        View.OnLayoutChangeListener resize = (v, l, t, r, b, oldL, oldT, oldR, oldB) -> {
            if (t != oldT || b != oldB) form.post(reveal);
        };
        viewport.addOnLayoutChangeListener(resize);
        form.addOnLayoutChangeListener(resize);
    }

    private void webDav(boolean upload) {
        SharedPreferences prefs = activity.getSharedPreferences("planner-webdav", 0);
        LinearLayout form = new LinearLayout(activity);
        form.setOrientation(LinearLayout.VERTICAL);
        Field url = new Field(form, "WebDAV URL", InputType.TYPE_TEXT_VARIATION_URI,
                "https://cloud.example.org/Planner/backup-db.realm");
        Field user = new Field(form, "Username", InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS, null);
        Field password = new Field(form, "App password", InputType.TYPE_TEXT_VARIATION_PASSWORD,
                "Used for this transfer only");
        url.input.setText(prefs.getString("url", ""));
        user.input.setText(prefs.getString("user", ""));
        String title = upload ? "Upload to WebDAV" : "Restore from WebDAV";
        Dialog dialog = host.backupSheet(title, null, form, activity.getString(CONTINUE));
        show(dialog);
        keepFieldVisible(dialog, form, url, user, password);
        dialog.findViewById(POSITIVE).setOnClickListener(v -> {
            String address = url.input.getText().toString().trim();
            String name = user.input.getText().toString().trim();
            url.error(null);
            user.error(null);
            password.error(null);
            if (name.isEmpty() || name.contains(":")) {
                user.error("Enter a username without a colon.");
                return;
            }
            if (password.input.length() == 0) {
                password.error("Enter an app password.");
                return;
            }
            WebDav dav;
            try {
                byte[] credentials = (name + ":" + password.input.getText()).getBytes(StandardCharsets.UTF_8);
                dav = new WebDav(address, "Basic " + Base64.encodeToString(credentials, Base64.NO_WRAP));
            } catch (IllegalArgumentException e) {
                url.error("Enter a direct HTTPS file URL without credentials, query or fragment.");
                return;
            }
            password.input.setText("");
            dialog.dismiss();
            prefs.edit().putString("url", address).putString("user", name).apply();
            if (upload) {
                message("Checking server…");
                run(null, () -> {
                    String version = dav.currentVersion();
                    return () -> confirm(version == null ? "Create server backup?" : "Replace server backup?",
                            "Upload your full planner to " + address + "? The file is not encrypted at rest by this patch.",
                            UPLOAD_LABEL, () -> export(file -> dav.upload(file, version)));
                });
            } else {
                restore(dav::download);
            }
        });
    }

    private interface Transfer { void apply(File file) throws IOException; }
    private interface Task { Runnable perform() throws IOException; }

    private void export(Transfer destination) {
        run(host.backupProgress(false), () -> {
            File file = new File(activity.getCacheDir(), UUID.randomUUID() + ".realm");
            try {
                // A raw copy of the active database could race a write transaction.
                try (Snapshot planner = host.openPlanner()) {
                    planner.writeSnapshot(file);
                }
                BackupFiles.check(file);
                destination.apply(file);
                return () -> message(activity.getString(BACKUP_COMPLETE));
            } finally {
                file.delete();
            }
        });
    }

    private void restore(Transfer source) {
        confirm(activity.getString(RESTORE_LABEL), activity.getString(RESTORE_WARNING)
                + "\n\nRestore only trusted backups. Export any changes you want to keep first.",
                RESTORE_ACTION, () -> run(host.backupProgress(true), () -> {
            String id = BackupFiles.newId();
            File directory = new File(activity.getCacheDir(), BackupFiles.directory(id));
            if (!directory.mkdir()) throw new IOException("Cannot create the restore folder.");
            File file = new File(directory, "incoming");
            try {
                source.apply(file);
                BackupFiles.check(file);
            } catch (IOException | RuntimeException e) {
                file.delete();
                directory.delete();
                throw e;
            }
            return () -> {
                try {
                    if (visible()) {
                        host.restorePlanner(id);
                        return; // WorkManager owns the staged copy and reports the result.
                    }
                    message("Restore cancelled. Keep the backup screen open.");
                } catch (RuntimeException e) {
                    failure("Could not start restore.");
                }
                file.delete();
                directory.delete();
            };
        }));
    }

    private boolean visible() {
        return !activity.isFinishing() && !activity.isChangingConfigurations()
                && activity.getWindow().getDecorView().getWindowToken() != null;
    }

    private void failure(String detail) {
        if (visible()) host.backupError(detail);
        else message(detail);
    }

    private void show(Dialog dialog) {
        // A transfer can outlive this activity when the screen rotates.
        View decor = activity.getWindow().getDecorView();
        View.OnAttachStateChangeListener listener = new View.OnAttachStateChangeListener() {
            public void onViewAttachedToWindow(View view) {}
            public void onViewDetachedFromWindow(View view) {
                view.removeOnAttachStateChangeListener(this);
                if (dialog.isShowing()) dialog.dismiss();
            }
        };
        decor.addOnAttachStateChangeListener(listener);
        dialog.setOnDismissListener(d -> decor.removeOnAttachStateChangeListener(listener));
        dialog.show();
    }

    private void confirm(String title, String detail, int action, Runnable accepted) {
        if (!visible()) return;
        Dialog dialog = host.backupSheet(title, detail, null, activity.getString(action));
        show(dialog);
        dialog.findViewById(POSITIVE).setOnClickListener(v -> {
            dialog.dismiss();
            accepted.run();
        });
    }

    private void run(Dialog progress, Task task) {
        if (!busy.compareAndSet(false, true)) {
            message("A transfer is already in progress.");
            return;
        }
        if (progress != null && visible()) show(progress);
        new Thread(() -> {
            Runnable done;
            try {
                done = task.perform();
            } catch (IOException e) {
                done = () -> failure("Transfer failed. " + e.getMessage());
            } catch (RuntimeException e) {
                done = () -> failure("Transfer failed. Check file access and available storage.");
            }
            Runnable completion = done;
            activity.runOnUiThread(() -> {
                if (progress != null && progress.isShowing() && visible()) progress.dismiss();
                busy.set(false);
                completion.run();
            });
        }, "Planner backup").start();
    }

    private void message(String text) {
        Toast.makeText(activity.getApplicationContext(), text, Toast.LENGTH_LONG).show();
    }
}
