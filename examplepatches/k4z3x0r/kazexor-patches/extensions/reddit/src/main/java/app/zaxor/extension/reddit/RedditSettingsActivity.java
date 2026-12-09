// extensions/reddit/src/main/java/app/zaxor/extension/reddit/RedditSettingsActivity.java
// Java / Android API 26+ / Non-exported translucent host Activity for Reddit X0R Hub & SAF JSON Backup

package app.zaxor.extension.reddit;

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
public final class RedditSettingsActivity extends Activity {

    public static final int REQ_EXPORT_JSON = 7601;
    public static final int REQ_IMPORT_JSON = 7602;
    private static final int MAX_JSON_BYTES = 64 * 1024;

    private RedditSettingsDialog dialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        RedditSettings.init(this);
        RedditWindowController.applyToActivity(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (isFinishing() || isDestroyed()) return;
        if (dialog == null) {
            dialog = new RedditSettingsDialog(this);
            dialog.setOnDismissListener(d -> {
                if (!isFinishing()) finish();
            });
        }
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
            i.putExtra(Intent.EXTRA_TITLE, "reddit-x0r-settings.json");
            startActivityForResult(i, REQ_EXPORT_JSON);
        } catch (Throwable e) {
            RedditLogger.warn("SAF export launch failed", e);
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
            RedditLogger.warn("SAF import launch failed", e);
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
                    out.write(RedditSettings.exportJson().getBytes(StandardCharsets.UTF_8));
                    Toast.makeText(this, RedditI18n.t("Settings exported to JSON", "Đã xuất cài đặt JSON"), Toast.LENGTH_SHORT).show();
                }
            } catch (Throwable e) {
                RedditLogger.warn("SAF JSON write failed", e);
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
                    boolean ok = RedditSettings.importJson(bos.toString(StandardCharsets.UTF_8.name()));
                    Toast.makeText(this,
                            ok ? RedditI18n.t("Settings imported successfully", "Đã khôi phục cài đặt")
                                    : RedditI18n.t("Invalid Reddit X0R JSON", "Tệp JSON không hợp lệ"),
                            Toast.LENGTH_SHORT).show();
                    if (ok && dialog != null) {
                        dialog.rebuildUi();
                        RedditRuntime.refreshActiveWindow();
                    }
                }
            } catch (Throwable e) {
                RedditLogger.warn("SAF JSON read failed", e);
            }
        }
    }
}
