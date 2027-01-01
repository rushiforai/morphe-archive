package app.mcpengu.extension.sbrextensions;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ProviderInfo;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Process;
import android.widget.Toast;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;

/**
 * External install entry: handles VIEW intents for .crx/.zip files (e.g. opened from
 * Samsung My Files or a browser download), packing and installing them in the background
 * with toast notifications instead of redirecting to {@code internet://extensions}.
 */
public final class ExtensionsInstallActivity extends Activity {

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        Intent intent = getIntent();
        Uri data = intent != null ? intent.getData() : null;
        if (intent == null || !Intent.ACTION_VIEW.equals(intent.getAction()) || data == null) {
            finish();
            return;
        }
        if (isBlockedUri(data)) {
            SbxManager.log("install-activity blocked unsafe URI");
            finish();
            return;
        }
        if (needsCallerConfirmation()) {
            new AlertDialog.Builder(this)
                    .setTitle("Install extension?")
                    .setMessage("Install browser extension from external file?")
                    .setPositiveButton("Install", (d, w) -> handle(data))
                    .setNegativeButton("Cancel", (d, w) -> finish())
                    .setOnCancelListener(d -> finish())
                    .show();
            return;
        }
        handle(data);
    }

    private boolean isBlockedUri(Uri uri) {
        String scheme = uri.getScheme();
        if (scheme == null) return true;
        if ("file".equalsIgnoreCase(scheme)) {
            return isInternalDataFileUri(uri);
        }
        if ("content".equalsIgnoreCase(scheme)) {
            if (isSameUidCaller()) return false;
            String auth = uri.getAuthority();
            if (auth == null || auth.isEmpty()) return true;
            try {
                ProviderInfo pi = getPackageManager().resolveContentProvider(auth, 0);
                if (pi != null && pi.applicationInfo != null
                        && pi.applicationInfo.uid == Process.myUid()
                        && !pi.exported) {
                    return true;
                }
            } catch (Throwable t) {
                return true;
            }
            return false;
        }
        return true;
    }

    private boolean isInternalDataFileUri(Uri uri) {
        String path = uri.getPath();
        if (path == null) return true;
        try {
            File f = new File(path);
            if (Build.VERSION.SDK_INT >= 26 && !Files.isRegularFile(f.toPath(), LinkOption.NOFOLLOW_LINKS)) {
                return true;
            }
            String canon = f.getCanonicalPath();
            String dataCanon = new File(getApplicationInfo().dataDir).getCanonicalPath();
            if (canon.equals(dataCanon) || canon.startsWith(dataCanon + File.separator)) {
                return true;
            }
            if (Build.VERSION.SDK_INT >= 24 && getApplicationInfo().deviceProtectedDataDir != null) {
                String deCanon = new File(getApplicationInfo().deviceProtectedDataDir).getCanonicalPath();
                if (canon.equals(deCanon) || canon.startsWith(deCanon + File.separator)) {
                    return true;
                }
            }
            return false;
        } catch (Exception e) {
            return true;
        }
    }

    private boolean isSameUidCaller() {
        if (Build.VERSION.SDK_INT < 34) return false;
        try {
            return getLaunchedFromUid() == Process.myUid();
        } catch (Throwable ignored) {
            return false;
        }
    }

    private boolean needsCallerConfirmation() {
        if (Build.VERSION.SDK_INT < 34) return true;
        try {
            int callerUid = getLaunchedFromUid();
            return callerUid != Process.myUid();
        } catch (Throwable ignored) {
            return true;
        }
    }

    private void handle(Uri uri) {
        final Context app = getApplicationContext();
        SbxWebStore.showToast(app, "Installing extension…", Toast.LENGTH_SHORT);
        // Copy off the UI thread while this Activity still holds the caller's temporary
        // FLAG_GRANT_READ_URI_PERMISSION on the content URI, then finish().
        new Thread(() -> {
            File tmp = null;
            try {
                if (isBlockedUri(uri)) {
                    throw new SecurityException("blocked URI");
                }
                tmp = File.createTempFile("intent-import-", ".tmp", SbxStore.dir(app));
                try (InputStream opened = getContentResolver().openInputStream(uri)) {
                    if (opened == null) throw new IllegalStateException("cannot open file");
                    SbxInstaller.copy(opened, tmp);
                }
            } catch (Throwable e) {
                if (tmp != null) //noinspection ResultOfMethodCallIgnored
                    tmp.delete();
                SbxManager.log("install-activity open failed: " + e);
                String err = e.getMessage() != null ? e.getMessage() : e.toString();
                SbxWebStore.showToast(app, "Install failed: " + err, Toast.LENGTH_LONG);
                runOnUiThread(() -> {
                    if (!isFinishing() && !isDestroyed()) finish();
                });
                return;
            }
            final File finalTmp = tmp;
            runOnUiThread(() -> {
                if (!isFinishing() && !isDestroyed()) finish();
            });
            SbxInstaller.start("install", "Installing extension", () -> {
                try (InputStream in = new FileInputStream(finalTmp)) {
                    String id = SbxInstaller.importArchive(app, in);
                    SbxWebStore.refreshInstalled();
                    String shortId = id.substring(0, Math.min(5, id.length()));
                    String name = SbxWebStore.resolveDisplayName(app, id, shortId);
                    SbxWebStore.showToast(app, "Installed " + name, Toast.LENGTH_SHORT);
                    return id;
                } catch (Throwable t) {
                    SbxManager.log("install-activity failed: " + t);
                    String err = t.getMessage() != null ? t.getMessage() : t.toString();
                    SbxWebStore.showToast(app, "Install failed: " + err, Toast.LENGTH_LONG);
                    if (t instanceof Exception) throw (Exception) t;
                    throw new RuntimeException(t);
                } finally {
                    //noinspection ResultOfMethodCallIgnored
                    finalTmp.delete();
                }
            });
        }, "sbx-install-open").start();
    }
}
