package io.github.liongalahad.nuviotv.extension.settings;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.os.Bundle;
import android.provider.DocumentsContract;
import android.widget.Toast;

import java.util.List;

/** Shared permission-aware folder picker for every installed local-storage consumer. */
public final class MorpheStorageFolderPickerActivity extends Activity {
    private static final int REQUEST_TREE = 7351;
    private static final String DOCUMENTS_UI_PICKER = "com.android.documentsui.picker.PickActivity";
    public static final String EXTRA_REQUIRE_WRITE =
            "io.github.liongalahad.nuviotv.extra.MORPHE_STORAGE_REQUIRE_WRITE";
    public static final String EXTRA_FOLDER_PATH =
            "io.github.liongalahad.nuviotv.extra.MORPHE_STORAGE_FOLDER_PATH";
    private boolean started;
    private boolean requireWrite;
    private boolean systemPickerStarted;
    private boolean directAccessAttempted;
    private boolean fallbackAttempted;

    public static Intent intent(Context context, boolean requireWrite) {
        return new Intent(context, MorpheStorageFolderPickerActivity.class)
                .putExtra(EXTRA_REQUIRE_WRITE, requireWrite);
    }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        started = state != null && state.getBoolean("started", false);
        systemPickerStarted = state != null && state.getBoolean("systemPickerStarted", false);
        directAccessAttempted = state != null && state.getBoolean("directAccessAttempted", false);
        fallbackAttempted = state != null && state.getBoolean("fallbackAttempted", false);
        requireWrite = state != null
                ? state.getBoolean("requireWrite", false)
                : getIntent().getBooleanExtra(EXTRA_REQUIRE_WRITE, false);
        if (!started) launch();
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        state.putBoolean("started", started);
        state.putBoolean("requireWrite", requireWrite);
        state.putBoolean("systemPickerStarted", systemPickerStarted);
        state.putBoolean("directAccessAttempted", directAccessAttempted);
        state.putBoolean("fallbackAttempted", fallbackAttempted);
        super.onSaveInstanceState(state);
    }

    private void launch() {
        started = true;
        // The TV-native browser needs broad raw-path access. Enter it first so Android's
        // per-app storage-access screen is shown before the user browses or selects a raw folder.
        directAccessAttempted = true;
        startActivityForResult(
                new Intent(this, MorpheStorageInternalFolderPickerActivity.class)
                        .putExtra(EXTRA_REQUIRE_WRITE, requireWrite), REQUEST_TREE);
    }

    private void launchSystemPickerOrFallback() {
        if (launchTreePicker(this, null, REQUEST_TREE)) {
            systemPickerStarted = true;
            return;
        }
        launchAppFolderFallback();
    }

    private void launchAppFolderFallback() {
        fallbackAttempted = true;
        startActivityForResult(
                appFolderFallbackIntent(this, requireWrite),
                REQUEST_TREE
        );
    }

    static Intent appFolderFallbackIntent(Context context, boolean requireWrite) {
        return new Intent(context, MorpheStorageInternalFolderPickerActivity.class)
                .putExtra(EXTRA_REQUIRE_WRITE, requireWrite)
                .putExtra(
                        MorpheStorageInternalFolderPickerActivity.EXTRA_SHOW_APP_FOLDER_FALLBACK,
                        true
                );
    }

    static boolean launchTreePicker(Activity activity, Uri initialUri, int requestCode) {
        Intent source = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE).addFlags(
                Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION |
                        Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION |
                        Intent.FLAG_GRANT_PREFIX_URI_PERMISSION
        );
        source.putExtra(DocumentsContract.EXTRA_INITIAL_URI, initialUri == null
                ? DocumentsContract.buildDocumentUri(
                        "com.android.externalstorage.documents", MorpheStoragePath.DEFAULT_DOCUMENT_ID)
                : initialUri);
        List<ResolveInfo> candidates = activity.getPackageManager().queryIntentActivities(source, 0);
        ComponentName picker = resolveTreePicker(candidates);
        if (picker == null) return false;
        try {
            activity.startActivityForResult(source.setComponent(picker), requestCode);
            return true;
        } catch (ActivityNotFoundException | SecurityException ignored) {
            return false;
        }
    }

    static ComponentName resolveTreePicker(List<ResolveInfo> candidates) {
        ComponentName firstProvider = null;
        ComponentName platformPicker = null;
        for (ResolveInfo candidate : candidates) {
            if (!isUsableTreePicker(candidate)) continue;
            ComponentName component = new ComponentName(candidate.activityInfo.packageName, candidate.activityInfo.name);
            if (firstProvider == null) firstProvider = component;
            if (!DOCUMENTS_UI_PICKER.equals(component.getClassName())) continue;
            if ("com.google.android.documentsui".equals(component.getPackageName())) return component;
            if ("com.android.documentsui".equals(component.getPackageName())) platformPicker = component;
        }
        return platformPicker == null ? firstProvider : platformPicker;
    }

    static boolean isUsableTreePicker(ResolveInfo candidate) {
        return candidate != null && candidate.activityInfo != null &&
                candidate.activityInfo.exported && candidate.activityInfo.enabled &&
                !"com.android.tv.frameworkpackagestubs".equals(candidate.activityInfo.packageName);
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_TREE && resultCode == RESULT_OK && data != null) {
            String folderPath = data.getStringExtra(EXTRA_FOLDER_PATH);
            Uri tree = data.getData();
            try {
                boolean saved;
                String failureMessage = null;
                if (folderPath != null) {
                    Uri fileLocation = Uri.fromFile(new java.io.File(folderPath));
                    saved = (!requireWrite || MorpheStoragePath.isWritableSelection(this, fileLocation)) &&
                            MorpheStoragePath.setFolderPath(this, folderPath);
                } else if (tree != null) {
                    int flags = data.getFlags() & (Intent.FLAG_GRANT_READ_URI_PERMISSION |
                            Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
                    if (!hasRequiredGrant(flags, requireWrite)) {
                        saved = false;
                    } else {
                        if ((flags & Intent.FLAG_GRANT_WRITE_URI_PERMISSION) != 0) {
                            getContentResolver().takePersistableUriPermission(
                                    tree,
                                    Intent.FLAG_GRANT_READ_URI_PERMISSION |
                                            Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                            );
                        } else {
                            getContentResolver().takePersistableUriPermission(
                                    tree,
                                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                            );
                        }
                        MorpheStoragePath.DirectoryProbeResult probe = requireWrite
                                ? MorpheStoragePath.probeTreeReadWrite(this, tree)
                                : MorpheStoragePath.DirectoryProbeResult.passed();
                        saved = probe.success && MorpheStoragePath.setTreeUri(this, tree);
                        if (!probe.success) failureMessage = probe.visibleMessage();
                    }
                } else {
                    saved = false;
                }
                Toast.makeText(this, saved
                                ? "Local storage path: " + MorpheStoragePath.displayLabel()
                                : failureMessage != null
                                        ? failureMessage
                                        : requireWrite
                                        ? "Select a folder that allows file creation"
                                        : "Folder selection could not be saved",
                        saved ? Toast.LENGTH_SHORT : Toast.LENGTH_LONG).show();
                if (saved) MorpheSettingsUi.refresh();
            } catch (SecurityException error) {
                Toast.makeText(this, "Folder access could not be saved", Toast.LENGTH_LONG).show();
            }
        }
        if (requestCode == REQUEST_TREE && resultCode != RESULT_OK && requireWrite &&
                systemPickerStarted && !fallbackAttempted) {
            launchAppFolderFallback();
            return;
        }
        if (requestCode == REQUEST_TREE && resultCode != RESULT_OK &&
                directAccessAttempted && !systemPickerStarted && !fallbackAttempted) {
            launchSystemPickerOrFallback();
            return;
        }
        finish();
    }

    static boolean hasRequiredGrant(int flags, boolean requireWrite) {
        boolean readable = (flags & Intent.FLAG_GRANT_READ_URI_PERMISSION) != 0;
        boolean writable = (flags & Intent.FLAG_GRANT_WRITE_URI_PERMISSION) != 0;
        return readable && (!requireWrite || writable);
    }
}
