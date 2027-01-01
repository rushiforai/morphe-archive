package app.bensonheimer.backup;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Rect;
import android.net.Uri;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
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
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

import static app.bensonheimer.backup.SyncSettings.OFF;
import static app.bensonheimer.backup.SyncSettings.RECEIVER;
import static app.bensonheimer.backup.SyncSettings.SENDER;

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
    private static final int THIS_DEVICE = 0x7f140323, EXPORT_LABEL = 0x7f1401a3, STATUS = 0x7f0a073a;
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
        ui.section(parent, 0, activity.getString(THIS_DEVICE), activity.getString(EXPORT_LABEL),
                activity.getString(RESTORE_LABEL), () -> ui.pick(true), () -> ui.pick(false));
        ui.section(parent, 1, "WebDAV sync", "Sync settings", "Sync now",
                ui::webDav, PlannerSync::syncNow);
    }

    private void section(ViewGroup parent, int index, String title, String action, String second, Runnable save, Runnable restore) {
        // Inflate a fresh copy. The activity's bound controls and listeners stay intact.
        View template = View.inflate(activity, BACKUP_LAYOUT, null);
        ViewGroup panel = (ViewGroup) template.findViewById(BACKUP_PANEL);
        TextView status = (TextView) panel.findViewById(STATUS);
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
        if (index == 1) {
            status.setId(View.NO_ID);
            panel.addView(status);
            PlannerSync.attach(status);
        }
        row(panel, title, top, action, save);
        row(panel, title, bottom, second, restore);
        parent.addView(panel, index);
    }

    private void row(ViewGroup panel, String title, ViewGroup row, String label, Runnable action) {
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
        if (!export && PlannerSync.receiving()) {
            message("Turn off Receiver before importing a local file.");
            return;
        }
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
        } else if (PlannerSync.receiving()) {
            ui.message("Turn off Receiver before importing a local file.");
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

        String text() { return input.getText().toString(); }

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

    private static final int[] INTERVALS = {0, 15, 30, 60, 180, 360, 720, 1440};

    private Spinner choice(LinearLayout form, String label, String... options) {
        int pad = (int) (activity.getResources().getDisplayMetrics().density * 20);
        TextView title = new TextView(activity);
        title.setPadding(pad, pad / 2, pad, 0);
        title.setText(label);
        form.addView(title);
        Spinner spinner = new Spinner(activity);
        spinner.setContentDescription(label);
        spinner.setGravity(Gravity.CENTER_VERTICAL);
        spinner.setMinimumHeight((int) (48 * activity.getResources().getDisplayMetrics().density));
        ArrayAdapter<String> adapter = new ArrayAdapter<>(activity, android.R.layout.simple_spinner_item, options);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.setMargins(pad / 2, 0, pad / 2, 0);
        form.addView(spinner, params);
        return spinner;
    }

    private final class Destination {
        final Field server, user, password, folder, file;
        final SyncSettings current;
        WebDavPath original;

        Destination(LinearLayout options, SyncSettings current) {
            this.current = current;
            server = new Field(options, "WebDAV root URL", InputType.TYPE_TEXT_VARIATION_URI,
                    "https://cloud.example.org/remote.php/dav/files/anna/");
            user = new Field(options, "Username", InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS, null);
            password = new Field(options, "App password", InputType.TYPE_TEXT_VARIATION_PASSWORD,
                    OFF.equals(current.role()) ? "Saved securely on this device" : "Leave blank to keep the saved password");
            folder = new Field(options, "Folder", InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS, "Use / for the WebDAV root");
            folderRow(options, "Browse folders", v -> browse());
            file = new Field(options, "File name", InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS, null);

            // Before v1.5 only the address and username were saved.
            SharedPreferences legacy = activity.getSharedPreferences("planner-webdav", 0);
            user.input.setText(legacy.getString("user", current.user()));
            folder.input.setText("/");
            file.input.setText(WebDavPath.DEFAULT_FILE);
            if (!OFF.equals(current.role())) fill(current.path());
            else {
                String url = legacy.getString("url", "");
                if (!url.isEmpty()) {
                    try {
                        fill(WebDavPath.saved(null, url));
                    } catch (IllegalArgumentException ignored) {
                        server.input.setText(url);
                    }
                }
            }
        }

        private void fill(WebDavPath path) {
            original = path;
            server.input.setText(path.root);
            folder.input.setText("/" + path.folder);
            file.input.setText(path.name);
        }

        WebDavPath read() {
            server.error(null);
            user.error(null);
            password.error(null);
            folder.error(null);
            file.error(null);
            String address = server.text().trim();
            try {
                WebDavPath.root(address);
                // Accept a complete .realm URL pasted from an existing device.
                if (address.endsWith(".realm") && folder.text().matches("/*")
                        && WebDavPath.DEFAULT_FILE.equals(file.text())) {
                    fill(WebDavPath.saved(null, address));
                    address = original.root;
                }
            } catch (IllegalArgumentException e) {
                server.error("Enter an HTTPS WebDAV URL without credentials, query or fragment.");
                return null;
            }
            String name = user.text().trim();
            if (name.isEmpty() || name.contains(":")) {
                user.error("Enter a username without a colon.");
                return null;
            }
            if (password.text().isEmpty() && !current.canReuse(WebDavPath.root(address), name)) {
                password.error("Enter the app password for this WebDAV root and username.");
                return null;
            }
            try {
                WebDavPath.validName(file.text());
            } catch (IllegalArgumentException e) {
                file.error("Enter a file name without slashes.");
                return null;
            }
            try {
                WebDavPath path = new WebDavPath(address, folder.text(), file.text());
                // Keep the exact URL (including escape spelling) on an unchanged account.
                if (original != null && original.root.equals(path.root) && original.folder.equals(path.folder)
                        && original.name.equals(path.name)) return original;
                return path;
            } catch (IllegalArgumentException e) {
                folder.error("Choose a folder or enter a path such as School/Planner.");
                return null;
            }
        }

        private void browse() {
            WebDavPath path = read();
            if (path == null) return;
            String name = user.text().trim();
            String secret = password.text();
            LinearLayout rows = new LinearLayout(activity);
            rows.setOrientation(LinearLayout.VERTICAL);
            Dialog picker = host.backupSheet("WebDAV folder", null, rows, "Use folder");
            show(picker);
            class Browser {
                void open(String relative) {
                    WebDavPath location = new WebDavPath(path.root, relative, path.name);
                    View choose = picker.findViewById(POSITIVE);
                    choose.setEnabled(false);
                    rows.removeAllViews();
                    folderRow(rows, "/" + relative, null);
                    TextView status = folderRow(rows, "Loading folders…", null);
                    WebDavFolders request = new WebDavFolders(location, (folders, error) -> activity.runOnUiThread(() -> {
                        if (!picker.isShowing() || !visible()) return;
                        rows.removeView(status);
                        if (!relative.isEmpty()) {
                            int slash = relative.lastIndexOf('/');
                            folderRow(rows, "Up one level", v -> open(slash < 0 ? "" : relative.substring(0, slash)));
                        }
                        if (folders == null) {
                            folderRow(rows, error + " You can also enter the folder manually.", null);
                            return;
                        }
                        if (folders.isEmpty()) folderRow(rows, "No subfolders", null);
                        for (String child : folders) {
                            folderRow(rows, child, v -> open(relative.isEmpty() ? child : relative + "/" + child));
                        }
                        choose.setEnabled(true);
                        choose.setOnClickListener(v -> {
                            folder.input.setText("/" + relative);
                            picker.dismiss();
                        });
                    }));
                    new Thread(() -> {
                        try {
                            request.load(PlannerSync.authorization(path.root, name, secret));
                        } catch (IOException | RuntimeException e) {
                            request.failed();
                        }
                    }, "WebDAV folders").start();
                }
            }
            new Browser().open(path.folder);
        }
    }

    private TextView folderRow(LinearLayout rows, String label, View.OnClickListener action) {
        TextView row = new TextView(activity);
        float density = activity.getResources().getDisplayMetrics().density;
        int pad = (int) (20 * density);
        row.setPadding(pad, pad / 2, pad, pad / 2);
        row.setMinHeight((int) (48 * density));
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setText(label);
        if (action != null) {
            android.util.TypedValue ripple = new android.util.TypedValue();
            activity.getTheme().resolveAttribute(android.R.attr.selectableItemBackground, ripple, true);
            row.setBackgroundResource(ripple.resourceId);
            row.setTextSize(16);
            row.setCompoundDrawablesRelativeWithIntrinsicBounds(0, 0, 0x7f080123, 0);
            row.setFocusable(true);
            row.setOnClickListener(action);
        }
        rows.addView(row, -1, -2);
        return row;
    }

    private void webDav() {
        SyncSettings current = PlannerSync.settings();
        LinearLayout form = new LinearLayout(activity);
        form.setOrientation(LinearLayout.VERTICAL);
        Spinner role = choice(form, "This device", OFF, SENDER, RECEIVER);
        LinearLayout options = new LinearLayout(activity);
        options.setOrientation(LinearLayout.VERTICAL);
        form.addView(options);
        Destination destination = new Destination(options, current);
        Spinner interval = choice(options, "Background sync", "Off", "Every 15 minutes", "Every 30 minutes",
                "Every hour", "Every 3 hours", "Every 6 hours", "Every 12 hours", "Every day");
        for (int i = 0; i < INTERVALS.length; i++) {
            if (INTERVALS[i] == current.minutes()) interval.setSelection(i);
        }
        CheckBox edits = new CheckBox(activity);
        edits.setText("Sync after edits");
        edits.setChecked(current.edits());
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        int pad = (int) (activity.getResources().getDisplayMetrics().density * 16);
        params.setMargins(pad, 0, pad, pad);
        options.addView(edits, params);
        TextView help = new TextView(activity);
        help.setPadding(pad, 0, pad, pad);
        help.setText("Sync also runs when the app opens. Android may delay background sync.");
        options.addView(help);
        role.setSelection(SENDER.equals(current.role()) ? 1 : RECEIVER.equals(current.role()) ? 2 : 0);
        Runnable update = () -> {
            options.setVisibility(role.getSelectedItemPosition() == 0 ? View.GONE : View.VISIBLE);
            edits.setVisibility(role.getSelectedItemPosition() == 1 ? View.VISIBLE : View.GONE);
        };
        role.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            public void onItemSelected(AdapterView<?> view, View item, int position, long id) { update.run(); }
            public void onNothingSelected(AdapterView<?> view) {}
        });
        update.run();
        Dialog dialog = host.backupSheet("WebDAV sync", null, form, "Save");
        show(dialog);
        keepFieldVisible(dialog, form, destination.server, destination.user, destination.password,
                destination.folder, destination.file);
        dialog.findViewById(POSITIVE).setOnClickListener(v -> {
            String mode = (String) role.getSelectedItem();
            if (OFF.equals(mode)) {
                dialog.dismiss();
                if (!OFF.equals(current.role())) PlannerSync.configure(OFF, null, "", "", 0, false, null);
                return;
            }
            WebDavPath path = destination.read();
            if (path == null) return;
            String name = destination.user.text().trim();
            String secret = destination.password.text();
            int minutes = INTERVALS[interval.getSelectedItemPosition()];
            boolean afterEdit = edits.isChecked();
            destination.password.input.setText("");
            dialog.dismiss();
            boolean same = current.sameFile(path, name) && mode.equals(current.role());
            if (current.timingOnly(mode, path, name, secret, minutes, afterEdit)) {
                // Changing the timer or turning off edit uploads must also work offline.
                PlannerSync.configure(mode, path, name, "", minutes, afterEdit, current.tag());
                return;
            }
            message("Checking server…");
            run(null, () -> {
                String tag = PlannerSync.client(path, name, secret).currentVersion();
                boolean sender = SENDER.equals(mode);
                if (!sender && tag == null) throw new IOException("Sync the sender first.");
                Runnable save = () -> PlannerSync.configure(mode, path, name, secret, minutes, afterEdit, tag);
                if (same && (!sender || Objects.equals(tag, current.tag()))) return save;
                String title = sender ? (tag == null ? "Start sending?" : "Replace the server file?")
                        : "Replace this device’s planner?";
                String detail = sender
                        ? "Automatically upload your full planner to " + path.url
                            + ". Use only one sender. The server file is not encrypted by this patch."
                        : "This device will be read-only. Each sync replaces all local planner data with the file at "
                            + path.url + ". Export anything you want to keep first. Only use a trusted server.";
                return () -> confirm(title, detail, CONTINUE, save);
            });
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
