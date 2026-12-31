package app.yair.extension.mysudo;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.time.LocalDate;

/** Opens Android's file picker to save the backup file or to restore from one. It has no screen of its own. */
@SuppressWarnings("deprecation")
public final class BackupFileActivity extends Activity {
    private static final String RESTORE = "restore";
    private static final int PICK_FILE = 1;
    /** Backup files are a few hundred kilobytes at most. Anything much larger is another file. */
    private static final int MAX_SIZE = 20 * 1024 * 1024;

    static void save(Context context) {
        context.startActivity(new Intent(context, BackupFileActivity.class));
    }

    static void restore(Context context) {
        context.startActivity(new Intent(context, BackupFileActivity.class).putExtra(RESTORE, true));
    }

    private boolean restoring() {
        return getIntent().getBooleanExtra(RESTORE, false);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (savedInstanceState != null) return;

        if (!restoring() && !BackupFile.file(this).exists()) {
            message("Set a recovery password first",
                    "Tap 'Set recovery password', choose a password, then save the file.");
            return;
        }
        Intent picker = restoring()
                ? new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("*/*")
                : new Intent(Intent.ACTION_CREATE_DOCUMENT).setType("application/json")
                        .putExtra(Intent.EXTRA_TITLE, "mysudo-backup-" + LocalDate.now() + ".json");
        try {
            startActivityForResult(picker.addCategory(Intent.CATEGORY_OPENABLE), PICK_FILE);
        } catch (ActivityNotFoundException e) {
            message("No file picker", "This phone has no app for choosing files.");
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        Uri file = data == null ? null : data.getData();
        if (resultCode != RESULT_OK || file == null) {
            finish();
        } else if (restoring()) {
            restoreFrom(file);
        } else {
            saveTo(file);
        }
    }

    private void saveTo(Uri file) {
        try (OutputStream out = getContentResolver().openOutputStream(file, "wt")) {
            if (out == null) throw new IOException("Can't open " + file);
            out.write(BackupFile.read(this));
        } catch (IOException | SecurityException e) {
            message("Couldn't save the backup", "Try again, or choose another folder.");
            return;
        }
        Toast.makeText(this, "Backup saved. You'll need your recovery password to open it.", Toast.LENGTH_LONG).show();
        finish();
    }

    private void restoreFrom(Uri file) {
        byte[] content;
        try {
            content = read(file);
        } catch (IOException | SecurityException e) {
            message("Couldn't read the file", "Try again, or copy the file to this phone first.");
            return;
        }
        if (!BackupFile.isBackup(content)) {
            message("Not a backup file", "Choose the file you saved with 'Save backup to a file'.");
            return;
        }
        try {
            BackupFile.restore(this, content);
        } catch (IOException e) {
            message("Couldn't restore the backup", "Is the phone's storage full?");
            return;
        }
        App.restart(this);
    }

    private byte[] read(Uri file) throws IOException {
        try (InputStream in = getContentResolver().openInputStream(file)) {
            if (in == null) throw new IOException("Can't open " + file);
            ByteArrayOutputStream content = new ByteArrayOutputStream();
            byte[] buffer = new byte[64 * 1024];
            for (int count = in.read(buffer); count >= 0; count = in.read(buffer)) {
                content.write(buffer, 0, count);
                if (content.size() > MAX_SIZE) break;
            }
            return content.toByteArray();
        }
    }

    private void message(String title, String text) {
        boolean dark = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        new AlertDialog.Builder(this, dark ? android.R.style.Theme_DeviceDefault_Dialog_Alert
                : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert)
                .setTitle(title)
                .setMessage(text)
                .setPositiveButton("OK", null)
                .setOnDismissListener(dialog -> finish())
                .show();
    }
}
