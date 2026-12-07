package io.github.liongalahad.nuviotv.extension.subtitles.localstoragesubtitles;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.storage.StorageManager;
import android.os.storage.StorageVolume;
import android.provider.OpenableColumns;
import android.widget.Toast;

import java.io.File;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;

/** Transient picker host. The selected source is copied into private app storage. */
public final class LocalSubtitlePickerActivity extends Activity {
    private static final int OPEN_SUBTITLE = 7712;
    private static final String STATE_LAUNCHED = "morphe_picker_launched";
    private boolean externalPickerLaunched;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        externalPickerLaunched = state != null && state.getBoolean(STATE_LAUNCHED, false);
        if (!externalPickerLaunched) openPicker();
    }

    @Override
    protected void onSaveInstanceState(Bundle state) {
        state.putBoolean(STATE_LAUNCHED, externalPickerLaunched);
        super.onSaveInstanceState(state);
    }

    private void openPicker() {
        externalPickerLaunched = launchPicker(Intent.ACTION_OPEN_DOCUMENT) || launchPicker(Intent.ACTION_GET_CONTENT);
        if (!externalPickerLaunched) openDownloads();
    }

    private boolean launchPicker(String action) {
        Intent intent = new Intent(action)
                .addCategory(Intent.CATEGORY_OPENABLE)
                .setType("*/*")
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        for (ResolveInfo target : getPackageManager().queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY)) {
            String packageName = target.activityInfo.packageName;
            String activityName = target.activityInfo.name;
            if (!isDocumentPicker(packageName, activityName)) continue;
            try {
                intent.setComponent(new ComponentName(packageName, activityName));
                startActivityForResult(intent, OPEN_SUBTITLE);
                return true;
            } catch (ActivityNotFoundException | SecurityException ignored) {
                // A provider may be changed or removed between resolution and launch.
            }
        }
        return false;
    }

    // Android TV can advertise a document stub and match an image/video picker for GET_CONTENT.
    static boolean isDocumentPicker(String packageName, String activityName) {
        return !packageName.equals("com.android.tv.frameworkpackagestubs") &&
                !activityName.toLowerCase(Locale.ROOT).contains("photopicker");
    }

    private void openDownloads() {
        Set<File> downloads = new LinkedHashSet<>();
        downloads.add(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            StorageManager storage = getSystemService(StorageManager.class);
            if (storage != null) {
                for (StorageVolume volume : storage.getStorageVolumes()) {
                    File root = volume.getDirectory();
                    if (root != null) downloads.add(new File(root, Environment.DIRECTORY_DOWNLOADS));
                }
            }
        }
        File[] accessible = downloads.stream().filter(directory -> directory.list() != null).toArray(File[]::new);
        if (accessible.length == 1) {
            showSubtitleFiles(accessible[0], null);
        } else if (accessible.length > 1) {
            new AlertDialog.Builder(this)
                    .setTitle("Choose a Downloads folder")
                    .setItems(Arrays.stream(accessible).map(File::getPath).toArray(String[]::new),
                            (dialog, index) -> showSubtitleFiles(accessible[index], this::openDownloads))
                    .setOnCancelListener(dialog -> finish())
                    .show();
        } else {
            Toast.makeText(this, "Install a TV file manager with a file picker to import a subtitle", Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private void showSubtitleFiles(File directory, Runnable back) {
        File[] entries = directory.listFiles(file -> !file.isHidden() &&
                (file.isDirectory() || file.isFile() && file.canRead() && LocalSubtitleRuntime.isSubtitleFileName(file.getName())));
        Runnable onBack = back == null ? this::finish : back;
        AlertDialog.Builder dialog = new AlertDialog.Builder(this)
                .setTitle("Choose subtitle file")
                .setOnCancelListener(ignored -> onBack.run());
        if (entries == null || entries.length == 0) {
            dialog.setMessage("Copy a subtitle file into this Downloads folder or install a TV file manager with a file picker.")
                    .setPositiveButton(android.R.string.ok, (ignored, button) -> onBack.run());
        } else {
            Arrays.sort(entries, Comparator.comparing(File::isFile).thenComparing(File::getName, String.CASE_INSENSITIVE_ORDER));
            String[] names = Arrays.stream(entries).map(file -> file.getName() + (file.isDirectory() ? "/" : ""))
                    .toArray(String[]::new);
            dialog.setItems(names, (ignored, index) -> {
                File selected = entries[index];
                if (selected.isDirectory()) {
                    showSubtitleFiles(selected, () -> showSubtitleFiles(directory, back));
                } else {
                    importSelection(Uri.fromFile(selected), selected.getName());
                }
            });
        }
        dialog.show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != OPEN_SUBTITLE) return;
        if (resultCode == RESULT_OK && data != null && data.getData() != null) {
            importSelection(data.getData(), displayName(data.getData()));
        } else {
            finish();
        }
    }

    private void importSelection(Uri uri, String name) {
        LocalSubtitleRuntime.ImportedSubtitle imported = null;
        String contentKey = getIntent().getStringExtra(LocalSubtitleRuntime.PICKER_CONTENT_KEY_EXTRA);
        try {
            imported = LocalSubtitleRuntime.importFile(this, uri, name, contentKey);
            Toast.makeText(this, "Imported " + imported.displayName, Toast.LENGTH_SHORT).show();
        } catch (Throwable error) {
            String message = error.getMessage();
            Toast.makeText(
                    this,
                    message == null || message.trim().isEmpty() ? "Unable to import subtitle file" : message,
                    Toast.LENGTH_LONG
            ).show();
        }
        finish();
        if (imported != null) LocalSubtitleRuntime.selectAfterPickerReturns(imported);
    }

    private String displayName(Uri uri) {
        try (Cursor cursor = getContentResolver().query(
                uri, new String[]{OpenableColumns.DISPLAY_NAME}, null, null, null
        )) {
            if (cursor != null && cursor.moveToFirst()) {
                String name = cursor.getString(0);
                if (name != null && !name.trim().isEmpty()) return name;
            }
        } catch (Throwable ignored) {
            // Fall through to the final URI segment.
        }
        String segment = uri.getLastPathSegment();
        return segment == null || segment.trim().isEmpty() ? "subtitle.srt" : segment;
    }
}
