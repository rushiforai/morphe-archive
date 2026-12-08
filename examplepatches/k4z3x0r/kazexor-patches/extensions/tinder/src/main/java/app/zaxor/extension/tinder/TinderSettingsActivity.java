// extensions/tinder/src/main/java/app/zaxor/extension/tinder/TinderSettingsActivity.java
// Java / Android API 26+ / Non-exported translucent host Activity for Tinder X0R Control Hub & SAF JSON Backup

package app.zaxor.extension.tinder;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

@SuppressWarnings("unused")
public final class TinderSettingsActivity extends Activity {

    public static final int REQ_EXPORT_JSON = 7201;
    public static final int REQ_IMPORT_JSON = 7202;
    private static final int MAX_JSON_BYTES = 64 * 1024;

    private TinderSettingsDialog dialog;
    private int pendingSafRequestCode;
    private Uri pendingSafUri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        TinderSettings.init(this);
        TinderAppLock.applyRecentsShield(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        TinderAppLock.runWhenUnlocked(this, this::showSettingsDialogIfNeeded);
    }

    private void showSettingsDialogIfNeeded() {
        if (isFinishing() || isDestroyed()) return;
        if (dialog == null) {
            dialog = new TinderSettingsDialog(this);
            dialog.setOnDismissListener(d -> {
                if (!isFinishing()) finish();
            });
        }
        TinderAppLock.secureDialog(dialog);
        TinderWindowController.applyNightDimmerToDialog(this, dialog);
        // Call show() unconditionally so a previously hidden dialog (after onStop() + AppLock) cleanly unhides its decor!
        dialog.show();
        drainPendingSafResult();
    }

    @Override
    protected void onStop() {
        if (!isChangingConfigurations() && TinderAppLock.isLockEnabled()) {
            app.zaxor.aurora.AuroraComponents.dismissAllForActivity(this);
            TinderAppLock.dismissAllOwnedDialogs();
            if (dialog != null) {
                try {
                    dialog.hide();
                } catch (Throwable ignored) {
                }
            }
        }
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        pendingSafRequestCode = 0;
        pendingSafUri = null;
        if (dialog != null) {
            try {
                dialog.setOnDismissListener(null);
                if (dialog.isShowing()) {
                    dialog.dismiss();
                }
            } catch (Throwable ignored) {
            }
            dialog = null;
        }
        super.onDestroy();
    }

    public void launchSafExportJson() {
        try {
            Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("application/json");
            i.putExtra(Intent.EXTRA_TITLE, "tinder-x0r-settings.json");
            startActivityForResult(i, REQ_EXPORT_JSON);
        } catch (Throwable e) {
            TinderLogger.warn("SAF export launch failed", e);
        }
    }

    public void launchSafImportJson() {
        try {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("*/*");
            i.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"application/json", "text/plain"});
            startActivityForResult(i, REQ_IMPORT_JSON);
        } catch (Throwable e) {
            TinderLogger.warn("SAF import launch failed", e);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK || data == null || data.getData() == null) return;
        pendingSafRequestCode = requestCode;
        pendingSafUri = data.getData();
        // If already unlocked, drain immediately; if locked, onResume -> runWhenUnlocked -> showSettingsDialogIfNeeded drains it safely.
        if (!TinderAppLock.isCurrentlyLocked()) {
            drainPendingSafResult();
        }
    }

    private void drainPendingSafResult() {
        Uri uri = pendingSafUri;
        int req = pendingSafRequestCode;
        if (uri == null) return;
        pendingSafUri = null;
        pendingSafRequestCode = 0;
        handleSafResultUnlocked(req, uri);
    }

    private void handleSafResultUnlocked(int requestCode, Uri uri) {
        if (isFinishing() || isDestroyed() || uri == null) return;
        if (requestCode == REQ_EXPORT_JSON) {
            try (OutputStream out = getContentResolver().openOutputStream(uri)) {
                if (out != null) {
                    out.write(TinderSettings.exportJson().getBytes(StandardCharsets.UTF_8));
                    Toast.makeText(this,
                            TinderI18n.t("Settings exported to JSON file", "Đã xuất cài đặt ra tệp JSON"),
                            Toast.LENGTH_SHORT).show();
                }
            } catch (Throwable e) {
                TinderLogger.warn("SAF JSON write failed", e);
            }
        } else if (requestCode == REQ_IMPORT_JSON) {
            try (InputStream in = getContentResolver().openInputStream(uri)) {
                if (in != null) {
                    ByteArrayOutputStream bos = new ByteArrayOutputStream();
                    byte[] buf = new byte[4096];
                    int n;
                    int total = 0;
                    while ((n = in.read(buf)) != -1) {
                        total += n;
                        if (total > MAX_JSON_BYTES) {
                            Toast.makeText(this,
                                    TinderI18n.t("Backup file too large (max 64 KB)", "Tệp sao lưu quá lớn (tối đa 64 KB)"),
                                    Toast.LENGTH_LONG).show();
                            return;
                        }
                        bos.write(buf, 0, n);
                    }
                    String text = bos.toString(StandardCharsets.UTF_8.name());
                    boolean ok = TinderSettings.importJson(text);
                    Toast.makeText(this,
                            ok ? TinderI18n.t("Settings imported successfully", "Đã khôi phục cài đặt thành công")
                                    : TinderI18n.t("Invalid Tinder X0R backup JSON", "Tệp JSON sao lưu không hợp lệ"),
                            Toast.LENGTH_SHORT).show();
                    if (ok && dialog != null) {
                        dialog.rebuildUi();
                        TinderRuntime.refreshActiveWindow();
                    }
                }
            } catch (Throwable e) {
                TinderLogger.warn("SAF JSON read failed", e);
            }
        }
    }
}
