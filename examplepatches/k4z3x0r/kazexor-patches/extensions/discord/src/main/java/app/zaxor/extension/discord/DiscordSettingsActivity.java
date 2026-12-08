// extensions/discord/src/main/java/app/zaxor/extension/discord/DiscordSettingsActivity.java
// Java / Android API 26+ / Strictly exported="false" Aurora X0R v2 Host Activity with Unlock-Gated SAF JSON Backup

package app.zaxor.extension.discord;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.Window;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public final class DiscordSettingsActivity extends Activity {

    private static final int REQ_EXPORT_JSON = 5201;
    private static final int REQ_IMPORT_JSON = 5202;
    private static final int MAX_JSON_BYTES = 65536;

    private DiscordSettingsDialog dialog;
    private int pendingSafReq;
    private Uri pendingSafUri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        super.onCreate(savedInstanceState);
        DiscordSettings.init(this);
        DiscordAppLock.applyRecentsShield(this);
        if (DiscordAppLock.isCurrentlyLocked()) {
            DiscordAppLock.showLockCover(this);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        DiscordAppLock.applyRecentsShield(this);
        DiscordAppLock.runWhenUnlocked(this, () -> {
            if (isFinishing() || isDestroyed()) return;
            showSettingsDialogIfNeeded();
            drainPendingSafResult();
        });
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (DiscordAppLock.isLockEnabled()) {
            app.zaxor.aurora.AuroraComponents.dismissAllForActivity(this);
            if (dialog != null && dialog.isShowing()) {
                try {
                    dialog.hide();
                } catch (Throwable ignored) {
                }
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dialog != null && dialog.isShowing()) {
            try {
                dialog.dismiss();
            } catch (Throwable ignored) {
            }
        }
        dialog = null;
    }

    private void showSettingsDialogIfNeeded() {
        if (dialog != null) {
            if (!dialog.isShowing()) {
                dialog.show();
            }
            dialog.rebuildUi();
            return;
        }
        dialog = new DiscordSettingsDialog(this);
        dialog.setOnDismissListener(d -> {
            if (!isFinishing()) finish();
        });
        dialog.show();
    }

    public void launchSafExportJson() {
        try {
            Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("application/json");
            i.putExtra(Intent.EXTRA_TITLE, "discord-x0r-backup.json");
            startActivityForResult(i, REQ_EXPORT_JSON);
        } catch (Throwable e) {
            DiscordLogger.error("SAF JSON export failed", e);
        }
    }

    public void launchSafImportJson() {
        try {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("*/*");
            startActivityForResult(i, REQ_IMPORT_JSON);
        } catch (Throwable e) {
            DiscordLogger.error("SAF JSON import failed", e);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK || data == null || data.getData() == null) return;
        pendingSafReq = requestCode;
        pendingSafUri = data.getData();
        // Deferred until onResume() -> runWhenUnlocked() so App Lock grace expiry is always enforced.
    }

    private void drainPendingSafResult() {
        Uri uri = pendingSafUri;
        int req = pendingSafReq;
        if (uri == null) return;
        pendingSafUri = null;
        pendingSafReq = 0;

        if (req == REQ_EXPORT_JSON) {
            new Thread(() -> {
                try (OutputStream out = getContentResolver().openOutputStream(uri, "wt")) {
                    if (out != null) {
                        out.write(DiscordSettings.exportJson().getBytes(StandardCharsets.UTF_8));
                        runOnUiThread(() -> Toast.makeText(getApplicationContext(),
                                DiscordI18n.t("Đã xuất cài đặt ra tệp JSON", "Settings exported to JSON"),
                                Toast.LENGTH_SHORT).show());
                    }
                } catch (Throwable e) {
                    DiscordLogger.error("JSON export write failed", e);
                }
            }, "DiscordX0R-JsonExport").start();
        } else if (req == REQ_IMPORT_JSON) {
            new Thread(() -> {
                try (InputStream in = getContentResolver().openInputStream(uri)) {
                    if (in == null) return;
                    ByteArrayOutputStream bos = new ByteArrayOutputStream();
                    byte[] buf = new byte[4096];
                    int n;
                    int total = 0;
                    while ((n = in.read(buf)) != -1) {
                        total += n;
                        if (total > MAX_JSON_BYTES) {
                            runOnUiThread(() -> Toast.makeText(getApplicationContext(),
                                    DiscordI18n.t("Tệp sao lưu quá lớn (tối đa 64 KB)", "Backup exceeds 64 KB"),
                                    Toast.LENGTH_LONG).show());
                            return;
                        }
                        bos.write(buf, 0, n);
                    }
                    final boolean ok = DiscordSettings.importJson(bos.toString(StandardCharsets.UTF_8.name()));
                    runOnUiThread(() -> {
                        if (isFinishing() || isDestroyed()) return;
                        Toast.makeText(this,
                                ok ? DiscordI18n.t("Đã khôi phục cài đặt", "Settings restored")
                                        : DiscordI18n.t("Tệp JSON không hợp lệ", "Invalid Discord X0R JSON"),
                                Toast.LENGTH_SHORT).show();
                        if (ok && dialog != null) {
                            dialog.rebuildUi();
                            DiscordRuntime.refreshActiveWindow();
                        }
                    });
                } catch (Throwable e) {
                    DiscordLogger.error("JSON import read failed", e);
                }
            }, "DiscordX0R-JsonImport").start();
        }
    }
}
