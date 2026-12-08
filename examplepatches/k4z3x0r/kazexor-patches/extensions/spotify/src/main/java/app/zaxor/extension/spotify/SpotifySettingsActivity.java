// extensions/spotify/src/main/java/app/zaxor/extension/spotify/SpotifySettingsActivity.java
// Java / Android API 26+ / Translucent deep-link host Activity (zaxor-spotify://settings) + SAF backup/font picker

package app.zaxor.extension.spotify;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

import app.zaxor.extension.spotify.ui.SpotifyAppLock;
import app.zaxor.extension.spotify.ui.SpotifyFontManager;

public final class SpotifySettingsActivity extends Activity {

    public static final int REQ_EXPORT_JSON = 7101;
    public static final int REQ_IMPORT_JSON = 7102;
    public static final int REQ_IMPORT_FONT = 7103;
    private static final int MAX_JSON_BYTES = 512 * 1024;

    private SpotifySettingsDialog dialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SpotifySettings.init(this);
        SpotifyAppLock.applyRecentsShield(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        SpotifyAppLock.runWhenUnlocked(this, this::showSettingsDialogIfNeeded);
    }

    private void showSettingsDialogIfNeeded() {
        if (isFinishing() || isDestroyed()) return;
        if (dialog == null) {
            dialog = new SpotifySettingsDialog(this);
            dialog.setOnDismissListener(d -> {
                if (!isFinishing()) finish();
            });
        }
        SpotifyAppLock.secureDialog(dialog);
        if (!dialog.isShowing()) {
            dialog.show();
        }
    }

    @Override
    protected void onStop() {
        if (!isChangingConfigurations()
                && (SpotifyAppLock.isLockEnabled() || SpotifySettings.isRecentsShieldEnabled())) {
            app.zaxor.aurora.AuroraComponents.dismissAllForActivity(this);
        }
        if (!isChangingConfigurations() && SpotifyAppLock.isLockEnabled() && dialog != null) {
            try {
                dialog.hide();
            } catch (Throwable ignored) {
            }
        }
        super.onStop();
    }

    public void launchSafExportJson() {
        try {
            Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("application/json");
            i.putExtra(Intent.EXTRA_TITLE, "spotify-x0r-settings.json");
            startActivityForResult(i, REQ_EXPORT_JSON);
        } catch (Throwable e) {
            SpotifyLogger.warn("SAF export launch failed", e);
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
            SpotifyLogger.warn("SAF import launch failed", e);
        }
    }

    public void launchSafImportFont() {
        try {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("*/*");
            i.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"font/ttf", "font/otf", "application/x-font-ttf", "application/octet-stream"});
            startActivityForResult(i, REQ_IMPORT_FONT);
        } catch (Throwable e) {
            SpotifyLogger.warn("SAF font picker failed", e);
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
                    out.write(SpotifySettings.exportJson().getBytes(StandardCharsets.UTF_8));
                    Toast.makeText(this, SpotifyI18n.t("Settings exported to JSON file", "Đã xuất cài đặt ra tệp JSON"),
                            Toast.LENGTH_SHORT).show();
                }
            } catch (Throwable e) {
                SpotifyLogger.warn("SAF JSON write failed", e);
            }
        } else if (requestCode == REQ_IMPORT_JSON) {
            try (InputStream in = getContentResolver().openInputStream(uri)) {
                if (in != null) {
                    ByteArrayOutputStream baos = new ByteArrayOutputStream();
                    byte[] buf = new byte[8192];
                    int n;
                    int total = 0;
                    boolean tooLarge = false;
                    while ((n = in.read(buf)) > 0) {
                        total += n;
                        if (total > MAX_JSON_BYTES) {
                            tooLarge = true;
                            break;
                        }
                        baos.write(buf, 0, n);
                    }
                    int restored = tooLarge ? -1 : SpotifySettings.importJson(baos.toString("UTF-8"));
                    if (restored >= 0) {
                        Toast.makeText(this, SpotifyI18n.t("Restored " + restored + " settings", "Đã khôi phục " + restored + " cài đặt"),
                                Toast.LENGTH_SHORT).show();
                        if (dialog != null) dialog.rebuildUi();
                        SpotifyRuntime.refreshCurrentActivity();
                    } else {
                        Toast.makeText(this, SpotifyI18n.t("Invalid or oversized JSON backup file", "Tệp sao lưu JSON không hợp lệ hoặc quá lớn"),
                                Toast.LENGTH_SHORT).show();
                    }
                }
            } catch (Throwable e) {
                SpotifyLogger.warn("SAF JSON read failed", e);
            }
        } else if (requestCode == REQ_IMPORT_FONT) {
            boolean ok = SpotifyFontManager.importFontFromUri(this, uri);
            Toast.makeText(this, ok
                    ? SpotifyI18n.t("Custom font imported! Restart app to apply everywhere", "Đã nạp phông chữ riêng! Khởi động lại để áp dụng toàn diện")
                    : SpotifyI18n.t("Unsupported or corrupted font file", "Tệp phông chữ không hợp lệ hoặc bị lỗi"),
                    Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        if (dialog != null) {
            try {
                dialog.setOnDismissListener(null);
                dialog.dismiss();
            } catch (Throwable ignored) {
            }
            dialog = null;
        }
        super.onDestroy();
    }
}
