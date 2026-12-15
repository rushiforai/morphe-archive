package app.saveinstants.extension;

import android.app.Activity;
import android.app.Fragment;
import android.app.FragmentManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.provider.DocumentsContract;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Routes the system file picker result without changing Instagram's manifest or activities. */
@SuppressWarnings("deprecation")
public final class VaultBackupPicker extends Fragment {
    private static final String TAG = "save-instants-backup";
    private static final int EXPORT = 1;
    private static final int RESTORE = 2;

    static void open(Context context, boolean export) {
        Activity activity = SettingsEntry.activityOf(context);
        if (activity == null) {
            Utils.showToastShort(L10n.t("Couldn't open the file picker"));
            return;
        }
        FragmentManager fragments = activity.getFragmentManager();
        if (fragments.findFragmentByTag(TAG) != null) return;

        VaultBackupPicker picker = new VaultBackupPicker();
        try {
            fragments.beginTransaction().add(picker, TAG).commitNow();
            Intent intent = new Intent(export ? Intent.ACTION_CREATE_DOCUMENT : Intent.ACTION_OPEN_DOCUMENT)
                    .addCategory(Intent.CATEGORY_OPENABLE).setType("application/zip");
            if (export) {
                String date = new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(new Date());
                intent.putExtra(Intent.EXTRA_TITLE, "Save-Instants-" + date + ".zip");
            }
            picker.startActivityForResult(intent, export ? EXPORT : RESTORE);
        } catch (RuntimeException failure) {
            picker.detach();
            Logger.printException(() -> "Save Instants: could not open the file picker", failure);
            Utils.showToastShort(L10n.t("Couldn't open the file picker"));
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        Activity host = getActivity();
        detach();
        if (host == null || resultCode != Activity.RESULT_OK || data == null || data.getData() == null) return;
        if (requestCode != EXPORT && requestCode != RESTORE) return;
        Uri document = data.getData();
        Context context = host.getApplicationContext();
        boolean export = requestCode == EXPORT;
        Utils.showToastShort(L10n.t(export ? "Exporting vault backup…" : "Restoring vault backup…"));
        if (!Utils.runOnBackgroundThread(() -> run(context, document, export))) {
            if (export) discardDocument(context, document);
            Utils.showToastShort(L10n.t("Couldn't start the backup operation"));
        }
    }

    private void detach() {
        FragmentManager fragments = getFragmentManager();
        if (fragments != null) fragments.beginTransaction().remove(this).commitAllowingStateLoss();
    }

    private static void run(Context context, Uri document, boolean export) {
        try {
            VaultBackup.Summary result;
            if (export) {
                try (OutputStream out = context.getContentResolver().openOutputStream(document, "wt")) {
                    if (out == null) throw new IOException("Couldn't write the selected document");
                    result = VaultBackup.write(context, out);
                }
            } else {
                try (InputStream in = context.getContentResolver().openInputStream(document)) {
                    if (in == null) throw new IOException("Couldn't read the selected document");
                    result = VaultBackup.read(context, in);
                }
                InstantsVaultPage.forgetPictures();
            }
            String format = export ? "Backup saved · %1$d of %2$d Instants include media"
                    : "Backup restored · %1$d of %2$d Instants include media";
            Utils.showToastShort(String.format(L10n.t(format), result.withMedia, result.items));
        } catch (IOException | RuntimeException failure) {
            if (export) discardDocument(context, document);
            Logger.printException(() -> "Save Instants: vault backup operation failed", failure);
            Utils.showToastShort(L10n.t(export ? "Couldn't export the vault backup" : "Couldn't restore this vault backup"));
        }
    }

    private static void discardDocument(Context context, Uri document) {
        try {
            DocumentsContract.deleteDocument(context.getContentResolver(), document);
        } catch (Exception ignored) {
            // Some document providers do not support deletion.
        }
    }
}
