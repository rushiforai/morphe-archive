package com.hfbauman.morphe.extension.colgate;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.app.Fragment;
import android.app.FragmentManager;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Button;
import android.widget.Toast;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

@SuppressWarnings({"unused", "deprecation"})
public final class OfflineDbManager {
    private static final String TAG = "ColgateOfflineDb";
    private static final String PICKER_TAG = "ColgateBackupPickerFrag";
    private static final int REQ_EXPORT_ZIP = 49201;
    private static final int REQ_IMPORT_ZIP = 49202;
    private static final int REQ_BLE_PERMS = 49203;
    private static final String ONBOARDING_ACTIVITY = "com.kolibree.android.app.ui.onboarding.OnboardingActivity";
    private static volatile boolean initialized = false;
    private static volatile boolean onboardingPromptShown = false;
    private static volatile boolean blePermissionsChecked = false;
    private static volatile java.lang.ref.WeakReference<Activity> currentActivityRef = new java.lang.ref.WeakReference<>(null);

    private OfflineDbManager() {}

    /**
     * Hooked at the start of com.kolibree.android.app.b.o() BEFORE Room opens any databases.
     */
    public static void onAppCreate(Application app) {
        if (app == null) return;
        OfflineConfig.setContext(app);

        if (initialized) return;
        initialized = true;

        try {
            maybeRestoreFromExternal(app);
        } catch (Throwable t) {
            Log.e(TAG, "Restore check failed", t);
        }

        try {
            registerAutoBackup(app);
            backupInternalDataAsync(app);
        } catch (Throwable t) {
            Log.e(TAG, "Auto-backup setup failed", t);
        }
    }

    public static void showBackupRestoreDialogOnCurrentActivity() {
        Activity act = currentActivityRef.get();
        if (act != null && !act.isFinishing() && !act.isDestroyed()) {
            showBackupRestoreDialog(act);
        }
    }

    /**
     * Hooked from SettingsActivity when tapping "Backup & restore local data" (formerly "Email me my data").
     */
    public static void showBackupRestoreDialog(final Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        activity.runOnUiThread(() -> {
            AlertDialog dialog = new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Light_Dialog_Alert)
                    .setTitle("Backup & Restore Local Data")
                    .setMessage("Export your account, toothbrush, and brushing history databases to a .zip file anywhere on your phone, or restore from a previous backup.")
                    .setPositiveButton("Export (.zip)", (d, which) -> launchPicker(activity, true))
                    .setNeutralButton("Restore (.zip)", (d, which) -> launchPicker(activity, false))
                    .setNegativeButton("Cancel", null)
                    .create();
            dialog.show();
            styleDialogButtons(dialog);
        });
    }

    private static void styleDialogButtons(AlertDialog dialog) {
        int primaryColor = Color.parseColor("#1565C0");
        int secondaryColor = Color.parseColor("#424242");
        Button pos = dialog.getButton(DialogInterface.BUTTON_POSITIVE);
        if (pos != null) pos.setTextColor(primaryColor);
        Button neu = dialog.getButton(DialogInterface.BUTTON_NEUTRAL);
        if (neu != null) neu.setTextColor(primaryColor);
        Button neg = dialog.getButton(DialogInterface.BUTTON_NEGATIVE);
        if (neg != null) neg.setTextColor(secondaryColor);
    }

    private static void launchPicker(Activity activity, boolean isExport) {
        try {
            FragmentManager fm = activity.getFragmentManager();
            BackupPickerFragment frag = (BackupPickerFragment) fm.findFragmentByTag(PICKER_TAG);
            if (frag == null) {
                frag = new BackupPickerFragment();
                fm.beginTransaction().add(frag, PICKER_TAG).commitNow();
            }
            if (isExport) {
                frag.startExport();
            } else {
                frag.startImport();
            }
        } catch (Throwable t) {
            Log.e(TAG, "Failed to launch file picker", t);
            Toast.makeText(activity, "Could not open file picker: " + t.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    public static final class BackupPickerFragment extends Fragment {
        public void startExport() {
            String date = new SimpleDateFormat("yyyyMMdd", Locale.US).format(new Date());
            Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("application/zip");
            intent.putExtra(Intent.EXTRA_TITLE, "colgate-connect-backup-" + date + ".zip");
            startActivityForResult(intent, REQ_EXPORT_ZIP);
        }

        public void startImport() {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("application/zip");
            startActivityForResult(intent, REQ_IMPORT_ZIP);
        }

        @Override
        public void onActivityResult(int requestCode, int resultCode, Intent data) {
            super.onActivityResult(requestCode, resultCode, data);
            final Activity activity = getActivity();
            if (activity == null || resultCode != Activity.RESULT_OK || data == null || data.getData() == null) {
                return;
            }
            final Uri uri = data.getData();
            if (requestCode == REQ_EXPORT_ZIP) {
                exportZipAsync(activity, uri);
            } else if (requestCode == REQ_IMPORT_ZIP) {
                importZipAsync(activity, uri);
            }
        }
    }

    private static void exportZipAsync(final Activity activity, final Uri destUri) {
        final Application app = activity.getApplication();
        Toast.makeText(app, "Exporting local backup...", Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            try {
                File dataDir = app.getDataDir();
                int count = 0;
                try (OutputStream os = app.getContentResolver().openOutputStream(destUri);
                     ZipOutputStream zos = new ZipOutputStream(os)) {
                    count += addDirToZip(new File(dataDir, "databases"), "databases", zos);
                    count += addDirToZip(new File(dataDir, "shared_prefs"), "shared_prefs", zos);
                    zos.finish();
                }
                final int exported = count;
                new Handler(Looper.getMainLooper()).post(() ->
                        Toast.makeText(app, "Backup exported (" + exported + " files)!", Toast.LENGTH_LONG).show()
                );
            } catch (Throwable t) {
                Log.e(TAG, "Export zip failed", t);
                final String msg = t.getMessage();
                new Handler(Looper.getMainLooper()).post(() ->
                        Toast.makeText(app, "Export failed: " + msg, Toast.LENGTH_LONG).show()
                );
            }
        }, "ColgateExportZip").start();
    }

    private static void importZipAsync(final Activity activity, final Uri srcUri) {
        final Application app = activity.getApplication();
        Toast.makeText(app, "Staging backup for restore...", Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            try {
                File extRoot = app.getExternalFilesDir(null);
                if (extRoot == null) throw new IOException("External files directory unavailable");
                File restoreDir = new File(extRoot, "restore");
                deleteRecursive(restoreDir);
                if (!restoreDir.mkdirs() && !restoreDir.exists()) {
                    throw new IOException("Could not create restore directory");
                }

                String canonicalRoot = restoreDir.getCanonicalPath() + File.separator;
                int extracted = 0;
                try (InputStream is = app.getContentResolver().openInputStream(srcUri);
                     ZipInputStream zis = new ZipInputStream(is)) {
                    ZipEntry entry;
                    byte[] buf = new byte[16384];
                    while ((entry = zis.getNextEntry()) != null) {
                        String name = entry.getName();
                        if (entry.isDirectory()) continue;
                        if (!name.startsWith("databases/") && !name.startsWith("shared_prefs/")) continue;

                        File outFile = new File(restoreDir, name);
                        if (!outFile.getCanonicalPath().startsWith(canonicalRoot)) {
                            continue; // zip-slip guard
                        }
                        File parent = outFile.getParentFile();
                        if (parent != null && !parent.exists()) {
                            //noinspection ResultOfMethodCallIgnored
                            parent.mkdirs();
                        }
                        try (FileOutputStream fos = new FileOutputStream(outFile)) {
                            int len;
                            while ((len = zis.read(buf)) != -1) {
                                fos.write(buf, 0, len);
                            }
                        }
                        extracted++;
                    }
                }

                if (extracted == 0) {
                    throw new IOException("No databases/ or shared_prefs/ found in zip");
                }

                final int count = extracted;
                new Handler(Looper.getMainLooper()).post(() -> {
                    Toast.makeText(app, "Restored " + count + " files — restarting app...", Toast.LENGTH_LONG).show();
                    Intent launch = app.getPackageManager().getLaunchIntentForPackage(app.getPackageName());
                    if (launch != null) {
                        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        app.startActivity(launch);
                    }
                    new Handler(Looper.getMainLooper()).postDelayed(() -> {
                        android.os.Process.killProcess(android.os.Process.myPid());
                    }, 400);
                });
            } catch (Throwable t) {
                Log.e(TAG, "Import zip failed", t);
                final String msg = t.getMessage();
                new Handler(Looper.getMainLooper()).post(() ->
                        Toast.makeText(app, "Restore failed: " + msg, Toast.LENGTH_LONG).show()
                );
            }
        }, "ColgateImportZip").start();
    }

    private static int addDirToZip(File dir, String prefix, ZipOutputStream zos) throws IOException {
        if (!dir.exists() || !dir.isDirectory()) return 0;
        File[] files = dir.listFiles();
        if (files == null) return 0;
        int count = 0;
        byte[] buf = new byte[16384];
        for (File f : files) {
            String entryName = prefix + "/" + f.getName();
            if (f.isDirectory()) {
                count += addDirToZip(f, entryName, zos);
            } else if (f.isFile()) {
                try (FileInputStream fis = new FileInputStream(f)) {
                    zos.putNextEntry(new ZipEntry(entryName));
                    int len;
                    while ((len = fis.read(buf)) != -1) {
                        zos.write(buf, 0, len);
                    }
                    zos.closeEntry();
                    count++;
                } catch (IOException e) {
                    Log.w(TAG, "Skipping " + entryName + ": " + e.getMessage());
                }
            }
        }
        return count;
    }

    private static void deleteRecursive(File f) {
        if (f == null || !f.exists()) return;
        if (f.isDirectory()) {
            File[] children = f.listFiles();
            if (children != null) {
                for (File c : children) deleteRecursive(c);
            }
        }
        //noinspection ResultOfMethodCallIgnored
        f.delete();
    }

    private static void maybeRestoreFromExternal(Application app) {
        File extRoot = app.getExternalFilesDir(null);
        if (extRoot == null) return;

        File restoreDir = new File(extRoot, "restore");
        if (!restoreDir.exists() || !restoreDir.isDirectory()) return;

        File restoreDbs = new File(restoreDir, "databases");
        File restorePrefs = new File(restoreDir, "shared_prefs");
        if (!restoreDbs.exists() && !restorePrefs.exists()) return;

        File dataDir = app.getDataDir();
        if (restoreDbs.exists() && restoreDbs.isDirectory()) {
            copyDirectory(restoreDbs, new File(dataDir, "databases"));
        }
        if (restorePrefs.exists() && restorePrefs.isDirectory()) {
            copyDirectory(restorePrefs, new File(dataDir, "shared_prefs"));
        }

        File doneDir = new File(extRoot, "restored_" + System.currentTimeMillis());
        if (!restoreDir.renameTo(doneDir)) {
            Log.w(TAG, "Could not rename restore/ after copying; please remove restore/ manually.");
        } else {
            Log.i(TAG, "Restored local databases and prefs from " + doneDir.getName());
        }
    }

    private static void registerAutoBackup(final Application app) {
        final AtomicInteger startedActivities = new AtomicInteger(0);
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityStarted(Activity activity) {
                startedActivities.incrementAndGet();
            }

            @Override
            public void onActivityStopped(Activity activity) {
                if (startedActivities.decrementAndGet() <= 0) {
                    startedActivities.set(0);
                    backupInternalDataAsync(app);
                }
            }

            @Override
            public void onActivityResumed(final Activity activity) {
                currentActivityRef = new java.lang.ref.WeakReference<>(activity);
                String className = activity.getClass().getName();
                if (!onboardingPromptShown && ONBOARDING_ACTIVITY.equals(className)) {
                    onboardingPromptShown = true;
                    new Handler(Looper.getMainLooper()).postDelayed(() -> showOnboardingRestorePrompt(activity), 600);
                } else if (!blePermissionsChecked && !ONBOARDING_ACTIVITY.equals(className)
                        && className.startsWith("com.kolibree.")) {
                    blePermissionsChecked = true;
                    new Handler(Looper.getMainLooper()).postDelayed(() -> ensureBluetoothPermissions(activity), 500);
                }
            }

            @Override public void onActivityCreated(Activity a, Bundle b) {}
            @Override public void onActivityPaused(Activity a) {}
            @Override public void onActivitySaveInstanceState(Activity a, Bundle b) {}
            @Override public void onActivityDestroyed(Activity a) {}
        });
    }

    private static void ensureBluetoothPermissions(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        try {
            String[] required = (Build.VERSION.SDK_INT >= 31)
                    ? new String[]{
                            "android.permission.BLUETOOTH_SCAN",
                            "android.permission.BLUETOOTH_CONNECT"
                    }
                    : new String[]{
                            "android.permission.ACCESS_FINE_LOCATION"
                    };

            java.util.ArrayList<String> missing = new java.util.ArrayList<>();
            for (String perm : required) {
                if (activity.checkSelfPermission(perm) != PackageManager.PERMISSION_GRANTED) {
                    missing.add(perm);
                }
            }
            if (!missing.isEmpty()) {
                Log.i(TAG, "Requesting missing Bluetooth permissions after restore: " + missing);
                activity.requestPermissions(missing.toArray(new String[0]), REQ_BLE_PERMS);
            }
        } catch (Throwable t) {
            Log.e(TAG, "Failed to request Bluetooth permissions", t);
        }
    }

    private static void showOnboardingRestorePrompt(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        AlertDialog dialog = new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Light_Dialog_Alert)
                .setTitle("Restore Local Backup?")
                .setMessage("Have a Colgate Connect backup .zip from another phone? You can import it now to restore your account and brushing history, or continue to sign in.")
                .setPositiveButton("Import backup (.zip)", (d, which) -> launchPicker(activity, false))
                .setNegativeButton("Continue to Sign In", null)
                .create();
        dialog.show();
        styleDialogButtons(dialog);
    }

    public static void backupInternalDataAsync(final Application app) {
        new Thread(() -> {
            try {
                File extRoot = app.getExternalFilesDir(null);
                if (extRoot == null) return;
                File backupDir = new File(extRoot, "backup");
                File dataDir = app.getDataDir();

                File dbs = new File(dataDir, "databases");
                if (dbs.exists() && dbs.isDirectory()) {
                    copyDirectory(dbs, new File(backupDir, "databases"));
                }
                File prefs = new File(dataDir, "shared_prefs");
                if (prefs.exists() && prefs.isDirectory()) {
                    copyDirectory(prefs, new File(backupDir, "shared_prefs"));
                }
                Log.d(TAG, "Backed up local DBs and prefs to " + backupDir.getAbsolutePath());
            } catch (Throwable t) {
                Log.e(TAG, "Backup failed", t);
            }
        }, "ColgateDbBackup").start();
    }

    private static void copyDirectory(File srcDir, File dstDir) {
        if (!dstDir.exists() && !dstDir.mkdirs()) return;
        File[] children = srcDir.listFiles();
        if (children == null) return;
        for (File child : children) {
            File target = new File(dstDir, child.getName());
            if (child.isDirectory()) {
                copyDirectory(child, target);
            } else if (child.isFile()) {
                try {
                    copyFile(child, target);
                } catch (IOException e) {
                    Log.w(TAG, "Skipping file " + child.getName() + ": " + e.getMessage());
                }
            }
        }
    }

    private static void copyFile(File src, File dst) throws IOException {
        File tmp = new File(dst.getParentFile(), dst.getName() + ".tmp");
        try (FileInputStream in = new FileInputStream(src);
             FileOutputStream out = new FileOutputStream(tmp)) {
            byte[] buf = new byte[16384];
            int len;
            while ((len = in.read(buf)) != -1) {
                out.write(buf, 0, len);
            }
            out.flush();
        }
        if (dst.exists()) {
            //noinspection ResultOfMethodCallIgnored
            dst.delete();
        }
        //noinspection ResultOfMethodCallIgnored
        tmp.renameTo(dst);
    }
}
