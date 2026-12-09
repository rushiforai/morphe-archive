// extensions/gboard/src/main/java/app/zaxor/extension/gboard/GboardSettingsActivity.java
// Java / Android API 26+ / Non-exported translucent host Activity for Gboard X0R Control Hub & SAF JSON Backup

package app.zaxor.extension.gboard;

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
public final class GboardSettingsActivity extends Activity {

    public static final int REQ_EXPORT_JSON = 7301;
    public static final int REQ_IMPORT_JSON = 7302;
    private static final int MAX_JSON_BYTES = 64 * 1024;

    private GboardSettingsDialog dialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        GboardSettings.init(this);
        GboardSnippetVault.init(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (isFinishing() || isDestroyed()) return;
        if (dialog == null) {
            dialog = new GboardSettingsDialog(this);
            dialog.setOnDismissListener(d -> {
                if (!isFinishing()) finish();
            });
        }
        GboardWindowController.applyNightDimmerToDialog(this, dialog);
        dialog.show();
    }

    @Override
    protected void onDestroy() {
        if (dialog != null) {
            try {
                dialog.setOnDismissListener(null);
                if (dialog.isShowing()) dialog.dismiss();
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
            i.putExtra(Intent.EXTRA_TITLE, "gboard-x0r-settings.json");
            startActivityForResult(i, REQ_EXPORT_JSON);
        } catch (Throwable e) {
            GboardLogger.warn("SAF export launch failed", e);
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
            GboardLogger.warn("SAF import launch failed", e);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK || data == null || data.getData() == null) return;
        Uri uri = data.getData();
        if (requestCode == REQ_EXPORT_JSON) {
            try (OutputStream out = getContentResolver().openOutputStream(uri)) {
                if (out != null) {
                    out.write(GboardSettings.exportJson().getBytes(StandardCharsets.UTF_8));
                    Toast.makeText(this,
                            GboardI18n.t("Settings exported to JSON file", "Đã xuất cài đặt ra tệp JSON"),
                            Toast.LENGTH_SHORT).show();
                }
            } catch (Throwable e) {
                GboardLogger.warn("SAF JSON write failed", e);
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
                                    GboardI18n.t("Backup file too large (max 64 KB)", "Tệp sao lưu quá lớn (tối đa 64 KB)"),
                                    Toast.LENGTH_LONG).show();
                            return;
                        }
                        bos.write(buf, 0, n);
                    }
                    String text = bos.toString(StandardCharsets.UTF_8.name());
                    boolean ok = GboardSettings.importJson(text);
                    Toast.makeText(this,
                            ok ? GboardI18n.t("Settings imported successfully", "Đã khôi phục cài đặt thành công")
                                    : GboardI18n.t("Invalid Gboard X0R backup JSON", "Tệp JSON sao lưu không hợp lệ"),
                            Toast.LENGTH_SHORT).show();
                    if (ok && dialog != null) {
                        dialog.rebuildUi();
                        GboardRuntime.refreshActiveWindow();
                    }
                }
            } catch (Throwable e) {
                GboardLogger.warn("SAF JSON read failed", e);
            }
        }
    }
}
