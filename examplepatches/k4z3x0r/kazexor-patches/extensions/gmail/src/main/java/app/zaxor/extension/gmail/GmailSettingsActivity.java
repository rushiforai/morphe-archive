/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/gmail/src/main/java/app/zaxor/extension/gmail/GmailSettingsActivity.java
// Java / Android API 26+ / Non-exported translucent host Activity for Gmail X0R Hub & SAF JSON Backup

package app.zaxor.extension.gmail;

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
public final class GmailSettingsActivity extends Activity {

    public static final int REQ_EXPORT_JSON = 7801;
    public static final int REQ_IMPORT_JSON = 7802;
    private static final int MAX_JSON_BYTES = 64 * 1024;

    private static final String STATE_LEGACY_LAUNCHED = "zaxor_legacy_unlock_launched";

    private boolean hubShown;
    private boolean legacyUnlockOnly;
    private boolean legacyUnlockLaunched;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        GmailSettings.init(this);
        GmailWindowController.applyToActivity(this);
        legacyUnlockOnly = getIntent() != null
                && getIntent().getBooleanExtra(GmailAppLock.EXTRA_LEGACY_UNLOCK_ONLY, false);
        if (savedInstanceState != null) {
            legacyUnlockLaunched = savedInstanceState.getBoolean(STATE_LEGACY_LAUNCHED, false);
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (legacyUnlockOnly) {
            outState.putBoolean(STATE_LEGACY_LAUNCHED, legacyUnlockLaunched);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (isFinishing() || isDestroyed()) return;
        if (legacyUnlockOnly) {
            if (!legacyUnlockLaunched) {
                legacyUnlockLaunched = true;
                GmailAppLock.launchKeyguardCredentialOnLockHost(this);
            }
            return;
        }
        if (!hubShown) {
            hubShown = true;
            GmailSettingsDialog.show(this, () -> {
                if (!isFinishing()) finish();
            });
        }
    }

    @Override
    protected void onDestroy() {
        if (legacyUnlockOnly && !isChangingConfigurations()) {
            GmailAppLock.onLegacyHostDestroyed(this);
        }
        super.onDestroy();
    }

    public void launchSafExportJson() {
        try {
            Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("application/json");
            i.putExtra(Intent.EXTRA_TITLE, "gmail-x0r-settings.json");
            startActivityForResult(i, REQ_EXPORT_JSON);
        } catch (Throwable e) {
            GmailLogger.warn("SAF export launch failed", e);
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
            GmailLogger.warn("SAF import launch failed", e);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == GmailAppLock.REQ_DEVICE_CREDENTIAL) {
            GmailAppLock.handleLegacyActivityResult(this, requestCode, resultCode);
            return;
        }
        if (resultCode != RESULT_OK || data == null || data.getData() == null) return;
        Uri uri = data.getData();
        if (requestCode == REQ_EXPORT_JSON) {
            try (OutputStream out = getContentResolver().openOutputStream(uri)) {
                if (out != null) {
                    out.write(GmailSettings.exportJson().getBytes(StandardCharsets.UTF_8));
                    Toast.makeText(this, GmailI18n.t("Settings exported to JSON", "Đã xuất cài đặt JSON"), Toast.LENGTH_SHORT).show();
                }
            } catch (Throwable e) {
                GmailLogger.warn("SAF JSON write failed", e);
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
                    boolean ok = GmailSettings.importJson(bos.toString(StandardCharsets.UTF_8.name()));
                    Toast.makeText(this,
                            ok ? GmailI18n.t("Settings imported successfully", "Đã khôi phục cài đặt")
                                    : GmailI18n.t("Invalid Gmail X0R JSON", "Tệp JSON không hợp lệ"),
                            Toast.LENGTH_SHORT).show();
                    if (ok) {
                        GmailRuntime.refreshActiveWindow();
                    }
                }
            } catch (Throwable e) {
                GmailLogger.warn("SAF JSON read failed", e);
            }
        }
    }
}
