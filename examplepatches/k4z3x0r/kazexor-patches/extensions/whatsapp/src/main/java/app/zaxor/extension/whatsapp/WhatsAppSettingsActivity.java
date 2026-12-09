// extensions/whatsapp/src/main/java/app/zaxor/extension/whatsapp/WhatsAppSettingsActivity.java
// Java / Android API 26+ / Non-exported translucent host Activity for WhatsApp X0R Hub & SAF JSON Backup

package app.zaxor.extension.whatsapp;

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
public final class WhatsAppSettingsActivity extends Activity {

    public static final int REQ_EXPORT_JSON = 7401;
    public static final int REQ_IMPORT_JSON = 7402;
    private static final int MAX_JSON_BYTES = 64 * 1024;

    private WhatsAppSettingsDialog dialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WhatsAppSettings.init(this);
        WhatsAppVaultStore.init(this);
        WhatsAppWindowController.applyRecentsShield(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (isFinishing() || isDestroyed()) return;
        if (dialog == null) {
            dialog = new WhatsAppSettingsDialog(this);
            dialog.setOnDismissListener(d -> {
                if (!isFinishing()) finish();
            });
        }
        WhatsAppWindowController.applyNightDimmerToDialog(this, dialog);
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
            i.putExtra(Intent.EXTRA_TITLE, "whatsapp-x0r-settings.json");
            startActivityForResult(i, REQ_EXPORT_JSON);
        } catch (Throwable e) {
            WhatsAppLogger.warn("SAF export launch failed", e);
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
            WhatsAppLogger.warn("SAF import launch failed", e);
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
                    out.write(WhatsAppSettings.exportJson().getBytes(StandardCharsets.UTF_8));
                    Toast.makeText(this,
                            WhatsAppI18n.t("Settings exported to JSON file", "Đã xuất cài đặt ra tệp JSON"),
                            Toast.LENGTH_SHORT).show();
                }
            } catch (Throwable e) {
                WhatsAppLogger.warn("SAF JSON write failed", e);
            }
        } else if (requestCode == REQ_IMPORT_JSON) {
            try (InputStream in = getContentResolver().openInputStream(uri)) {
                if (in != null) {
                    ByteArrayOutputStream bos = new ByteArrayOutputStream();
                    byte[] buf = new byte[4096];
                    int n, total = 0;
                    while ((n = in.read(buf)) != -1) {
                        total += n;
                        if (total > MAX_JSON_BYTES) return;
                        bos.write(buf, 0, n);
                    }
                    boolean ok = WhatsAppSettings.importJson(bos.toString(StandardCharsets.UTF_8.name()));
                    Toast.makeText(this,
                            ok ? WhatsAppI18n.t("Settings imported successfully", "Đã khôi phục cài đặt")
                                    : WhatsAppI18n.t("Invalid WhatsApp X0R JSON", "Tệp JSON không hợp lệ"),
                            Toast.LENGTH_SHORT).show();
                    if (ok && dialog != null) {
                        dialog.rebuildUi();
                        WhatsAppRuntime.refreshActiveWindow();
                    }
                }
            } catch (Throwable e) {
                WhatsAppLogger.warn("SAF JSON read failed", e);
            }
        }
    }
}
