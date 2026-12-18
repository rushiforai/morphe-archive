package com.stsmorphe.extension;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Toast;

import java.io.File;

/**
 * Lightweight launcher trampoline that starts {@link StsNativeActivity} directly once the
 * configured save directory is writable, or delegates to Android's native permission / folder UI.
 */
public class SaveLauncherActivity extends Activity {
    private static final int REQ_LEGACY_STORAGE = 1001;
    private static final int REQ_PICK_FOLDER = 1002;
    private static final int REQ_MANAGE_ALL_FILES = 1003;
    private static final String ACTION_MANAGE_APP_ALL_FILES = "android.settings.MANAGE_APP_ALL_FILES_ACCESS_PERMISSION";
    private static final String ACTION_MANAGE_ALL_FILES = "android.settings.MANAGE_ALL_FILES_ACCESS_PERMISSION";

    private boolean autoPromptedOnce;
    private AlertDialog activeDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (savedInstanceState != null) {
            autoPromptedOnce = savedInstanceState.getBoolean("autoPromptedOnce", false);
        }

        boolean promptOnLaunch = SaveLocationHelper.isPromptOnLaunchEnabled(this);
        if (!promptOnLaunch && SaveLocationHelper.isTargetReady(this)) {
            migrateAndLaunchGame();
            return;
        }

        if (promptOnLaunch) {
            showNativeOptionsDialog();
            return;
        }

        File targetDir = SaveLocationHelper.resolveConfiguredDirectory(this);
        if (!autoPromptedOnce && !SaveLocationHelper.hasStoragePermission(this, targetDir)) {
            autoPromptedOnce = true;
            requestStoragePermission(targetDir);
            return;
        }

        showNativeOptionsDialog();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean("autoPromptedOnce", autoPromptedOnce);
    }

    @Override
    protected void onDestroy() {
        dismissDialog();
        super.onDestroy();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_LEGACY_STORAGE) {
            if (SaveLocationHelper.isTargetReady(this)) {
                migrateAndLaunchGame();
            } else {
                showNativeOptionsDialog();
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_MANAGE_ALL_FILES) {
            if (!SaveLocationHelper.isPromptOnLaunchEnabled(this) && SaveLocationHelper.isTargetReady(this)) {
                migrateAndLaunchGame();
            } else {
                showNativeOptionsDialog();
            }
            return;
        }

        if (requestCode == REQ_PICK_FOLDER) {
            if (resultCode == RESULT_OK && data != null) {
                String resolvedPath = SaveLocationHelper.resolveTreeUriToPath(data.getData());
                if (resolvedPath == null) {
                    Toast.makeText(
                            this,
                            "Select a folder inside Internal Storage or SD Card.",
                            Toast.LENGTH_LONG
                    ).show();
                    showNativeOptionsDialog();
                    return;
                }
                SaveLocationHelper.setUserOverridePath(this, resolvedPath);
                if (SaveLocationHelper.isTargetReady(this)) {
                    migrateAndLaunchGame();
                    return;
                }
            }
            showNativeOptionsDialog();
        }
    }

    private void showNativeOptionsDialog() {
        dismissDialog();
        final File targetDir = SaveLocationHelper.resolveConfiguredDirectory(this);
        final boolean hasPermission = SaveLocationHelper.hasStoragePermission(this, targetDir);
        final boolean writable = hasPermission && SaveLocationHelper.ensureWritableDirectory(targetDir);
        String pathLabel = targetDir != null ? targetDir.getAbsolutePath() : "(unavailable)";

        StringBuilder msg = new StringBuilder();
        msg.append("Save folder:\n").append(pathLabel);
        if (!hasPermission) {
            msg.append("\n\nGrant storage access so saves work in this folder.");
        } else if (!writable) {
            msg.append("\n\nThis folder is not writable.");
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle("Slay the Spire")
                .setMessage(msg.toString())
                .setOnCancelListener(new DialogInterface.OnCancelListener() {
                    @Override
                    public void onCancel(DialogInterface dialog) {
                        finish();
                    }
                });

        if (writable) {
            builder.setPositiveButton("Play", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    migrateAndLaunchGame();
                }
            });
        } else {
            builder.setPositiveButton("Grant Access", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    requestStoragePermission(targetDir);
                }
            });
        }

        builder.setNeutralButton("Use App Media", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                SaveLocationHelper.setUserOverridePath(SaveLauncherActivity.this, "media");
                if (SaveLocationHelper.isTargetReady(SaveLauncherActivity.this)) {
                    migrateAndLaunchGame();
                } else {
                    showNativeOptionsDialog();
                }
            }
        });

        builder.setNegativeButton("Choose Folder", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                openFolderPicker();
            }
        });

        activeDialog = builder.create();
        activeDialog.show();
    }

    private void dismissDialog() {
        if (activeDialog != null) {
            if (activeDialog.isShowing()) {
                activeDialog.dismiss();
            }
            activeDialog = null;
        }
    }

    private void requestStoragePermission(File targetDir) {
        if (Build.VERSION.SDK_INT >= 30) {
            String pathHint = targetDir != null ? targetDir.getAbsolutePath() : "custom save folder";
            Toast.makeText(
                    this,
                    "Allow All files access for saves in " + pathHint,
                    Toast.LENGTH_LONG
            ).show();
            try {
                Intent appIntent = new Intent(ACTION_MANAGE_APP_ALL_FILES);
                appIntent.setData(Uri.parse("package:" + getPackageName()));
                startActivityForResult(appIntent, REQ_MANAGE_ALL_FILES);
                return;
            } catch (RuntimeException ignored) {
            }
            try {
                startActivityForResult(new Intent(ACTION_MANAGE_ALL_FILES), REQ_MANAGE_ALL_FILES);
                return;
            } catch (RuntimeException ignored) {
            }
            try {
                Intent details = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                details.setData(Uri.parse("package:" + getPackageName()));
                startActivityForResult(details, REQ_MANAGE_ALL_FILES);
                return;
            } catch (RuntimeException e) {
                showNativeOptionsDialog();
            }
        } else if (Build.VERSION.SDK_INT >= 23) {
            requestPermissions(
                    new String[]{
                            Manifest.permission.READ_EXTERNAL_STORAGE,
                            Manifest.permission.WRITE_EXTERNAL_STORAGE
                    },
                    REQ_LEGACY_STORAGE
            );
        }
    }

    private void openFolderPicker() {
        try {
            startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE), REQ_PICK_FOLDER);
        } catch (RuntimeException e) {
            Toast.makeText(this, "No folder picker available on this device.", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void migrateAndLaunchGame() {
        SaveLocationHelper.migrateLegacySavesIfNeeded(this);
        Intent gameIntent = new Intent(this, StsNativeActivity.class);
        gameIntent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
        startActivity(gameIntent);
        overridePendingTransition(0, 0);
        finish();
        overridePendingTransition(0, 0);
    }
}
