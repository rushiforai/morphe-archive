/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.maps;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.text.InputFilter;
import android.widget.EditText;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Interactive dialogs for Diagnostics Report, JSON Settings Export/Import (Clipboard + SAF File),
 * and Reset to Defaults inside the Zaxor Maps Customization Hub.
 */
public final class ZaxorDiagnosticsDialog {
    public static final int REQUEST_CODE_EXPORT_JSON = 0x5A45; // "ZE"
    public static final int REQUEST_CODE_IMPORT_JSON = 0x5A49; // "ZI"
    private static final int MAX_FILE_BYTES = 32_768;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private ZaxorDiagnosticsDialog() {}

    private static boolean invalid(Activity activity) {
        return activity == null || activity.isFinishing() || activity.isDestroyed();
    }

    public static void showDiagnostics(final Activity activity) {
        if (invalid(activity)) return;
        final String report = ZaxorMapsPrefs.buildDiagnosticReport(activity);
        TextView tv = new TextView(activity);
        tv.setText(report);
        tv.setTextIsSelectable(true);
        tv.setPadding(40, 28, 40, 28);
        tv.setTextSize(12.5f);
        ScrollView sv = new ScrollView(activity);
        sv.addView(tv);

        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle(MapsI18n.t(activity, "Chẩn đoán Zaxor Maps", "Zaxor Maps Diagnostics"))
                .setView(sv)
                .setPositiveButton(MapsI18n.t(activity, "Sao chép", "Copy"), (d, w) -> {
                    if (copySensitive(activity, "Zaxor Maps Diagnostics", report)) {
                        Toast.makeText(activity, MapsI18n.t(activity, "Đã sao chép báo cáo", "Report copied"), Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(MapsI18n.t(activity, "Đóng", "Close"), null)
                .create();
        MapsWindowSecurity.secureDialog(activity, dialog);
        dialog.show();
    }

    public static void exportSettings(final Activity activity) {
        if (invalid(activity)) return;
        String json = ZaxorMapsPrefs.exportSettingsJson(activity);
        if (copySensitive(activity, "Zaxor Maps Settings", json)) {
            Toast.makeText(activity,
                    MapsI18n.t(activity, "Đã sao chép JSON cài đặt vào bộ nhớ tạm (đã loại bỏ khóa API & vị trí)",
                            "Settings JSON copied to clipboard (API keys & coords excluded)"),
                    Toast.LENGTH_LONG).show();
        }
    }

    private static boolean copySensitive(Context context, String label, String text) {
        try {
            ClipboardManager cm = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                ClipData clip = ClipData.newPlainText(label, text);
                if (android.os.Build.VERSION.SDK_INT >= 24) {
                    android.os.PersistableBundle extras = new android.os.PersistableBundle();
                    extras.putBoolean("android.content.extra.IS_SENSITIVE", true);
                    clip.getDescription().setExtras(extras);
                }
                cm.setPrimaryClip(clip);
                return true;
            }
        } catch (Throwable ignored) {}
        return false;
    }

    public static void showImportDialog(final Activity activity, final Runnable onImported) {
        if (invalid(activity)) return;
        final EditText input = new EditText(activity);
        input.setHint("{\"schema\":\"zaxor-maps-settings-v1\",...}");
        input.setMinLines(4);
        input.setFilters(new InputFilter[] {new InputFilter.LengthFilter(MAX_FILE_BYTES)});
        ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null && cm.hasPrimaryClip() && cm.getPrimaryClip() != null && cm.getPrimaryClip().getItemCount() > 0) {
            CharSequence clip = cm.getPrimaryClip().getItemAt(0).getText();
            if (clip != null && clip.length() <= MAX_FILE_BYTES) {
                String clipStr = clip.toString();
                if (clipStr.contains("zaxor-maps-settings-v1")) {
                    input.setText(clipStr);
                }
            }
        }
        new AlertDialog.Builder(activity)
                .setTitle(MapsI18n.t(activity, "Khôi phục cài đặt JSON", "Import Settings JSON"))
                .setView(input)
                .setPositiveButton(MapsI18n.t(activity, "Áp dụng", "Apply"), (d, w) -> {
                    int n = ZaxorMapsPrefs.importSettingsJson(activity, input.getText().toString());
                    if (n >= 0) {
                        Toast.makeText(activity,
                                MapsI18n.t(activity, "Đã khôi phục " + n + " mục cài đặt", "Restored " + n + " setting(s)"),
                                Toast.LENGTH_SHORT).show();
                        if (onImported != null) onImported.run();
                    } else {
                        Toast.makeText(activity,
                                MapsI18n.t(activity, "JSON không hợp lệ", "Invalid settings JSON"),
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(MapsI18n.t(activity, "Hủy", "Cancel"), null)
                .show();
    }

    public static void launchSafExportSettings(final Activity activity) {
        if (invalid(activity)) return;
        try {
            SimpleDateFormat fn = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US);
            Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("application/json");
            intent.putExtra(Intent.EXTRA_TITLE, "zaxor_maps_settings_" + fn.format(new Date()) + ".json");
            activity.startActivityForResult(intent, REQUEST_CODE_EXPORT_JSON);
        } catch (Throwable ignored) {
            exportSettings(activity);
        }
    }

    public static void launchSafImportSettings(final Activity activity) {
        if (invalid(activity)) return;
        try {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("*/*");
            intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[] {"application/json", "text/plain"});
            activity.startActivityForResult(intent, REQUEST_CODE_IMPORT_JSON);
        } catch (Throwable ignored) {
            showImportDialog(activity, activity::recreate);
        }
    }

    public static boolean handleSafResult(final Activity activity, int requestCode, int resultCode, Intent data, final Runnable onImported) {
        if (requestCode == MapsGpxRecorder.REQUEST_CODE_EXPORT_GPX) {
            MapsGpxRecorder.handleSafExportResult(activity, resultCode, data);
            return true;
        }
        if (requestCode != REQUEST_CODE_EXPORT_JSON && requestCode != REQUEST_CODE_IMPORT_JSON) {
            return false;
        }
        if (invalid(activity) || resultCode != Activity.RESULT_OK || data == null) return true;
        final Uri uri = data.getData();
        if (uri == null) return true;
        final Context appCtx = activity.getApplicationContext();

        if (requestCode == REQUEST_CODE_EXPORT_JSON) {
            final String json = ZaxorMapsPrefs.exportSettingsJson(activity);
            new Thread(() -> {
                boolean ok = false;
                try {
                    OutputStream os = MapsGpxRecorder.openTruncatingStream(appCtx, uri);
                    if (os != null) {
                        try (OutputStream closable = os) {
                            closable.write(json.getBytes(StandardCharsets.UTF_8));
                            closable.flush();
                            ok = true;
                        }
                    }
                } catch (Throwable ignored) {}
                final boolean saved = ok;
                MAIN.post(() -> Toast.makeText(appCtx,
                        saved
                                ? MapsI18n.t(appCtx, "Đã lưu file JSON cài đặt (đã lọc khóa API)",
                                        "Saved settings JSON file (API keys excluded)")
                                : MapsI18n.t(appCtx, "Lưu file thất bại", "Failed to save file"),
                        Toast.LENGTH_LONG).show());
            }, "ZaxorJsonExport").start();
            return true;
        }

        new Thread(() -> {
            int result = -2; // -2 read error, -3 too large, -1 invalid json, >=0 count
            try (InputStream is = appCtx.getContentResolver().openInputStream(uri)) {
                if (is != null) {
                    ByteArrayOutputStream bos = new ByteArrayOutputStream();
                    byte[] buf = new byte[2048];
                    int total = 0;
                    int read;
                    boolean tooLarge = false;
                    while ((read = is.read(buf)) != -1) {
                        total += read;
                        if (total > MAX_FILE_BYTES) {
                            tooLarge = true;
                            break;
                        }
                        bos.write(buf, 0, read);
                    }
                    if (tooLarge) {
                        result = -3;
                    } else {
                        String json = new String(bos.toByteArray(), StandardCharsets.UTF_8);
                        result = ZaxorMapsPrefs.importSettingsJson(appCtx, json);
                    }
                }
            } catch (Throwable ignored) {}
            final int applied = result;
            MAIN.post(() -> {
                if (applied >= 0) {
                    Toast.makeText(appCtx,
                            MapsI18n.t(appCtx, "Đã khôi phục " + applied + " mục cài đặt từ file",
                                    "Restored " + applied + " setting(s) from file"),
                            Toast.LENGTH_SHORT).show();
                    if (!invalid(activity) && onImported != null) onImported.run();
                } else if (applied == -3) {
                    Toast.makeText(appCtx, MapsI18n.t(appCtx, "File JSON quá lớn (>32KB)", "JSON file too large (>32KB)"), Toast.LENGTH_SHORT).show();
                } else if (applied == -1) {
                    Toast.makeText(appCtx, MapsI18n.t(appCtx, "File JSON không hợp lệ", "Invalid settings JSON file"), Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(appCtx, MapsI18n.t(appCtx, "Đọc file thất bại", "Failed to read file"), Toast.LENGTH_SHORT).show();
                }
            });
        }, "ZaxorJsonImport").start();
        return true;
    }

    public static void confirmReset(final Activity activity, final Runnable onReset) {
        if (invalid(activity)) return;
        new AlertDialog.Builder(activity)
                .setTitle(MapsI18n.t(activity, "Đặt lại mặc định?", "Reset to defaults?"))
                .setMessage(MapsI18n.t(activity,
                        "Khôi phục toàn bộ công tắc Zaxor & Customization về giá trị mặc định an toàn? (Giữ nguyên Khóa ứng dụng nếu đang bật; xóa dữ liệu tạm đỗ xe & điểm đánh dấu nhanh)",
                        "Restore all Zaxor & Customization switches to safe defaults? (App Lock stays preserved if enabled; clears temporary parking & quick notes)"))
                .setPositiveButton(MapsI18n.t(activity, "Đặt lại", "Reset"), (d, w) ->
                        MapsAppLock.confirmSensitiveChange(activity, () -> {
                            ZaxorMapsPrefs.resetAllDefaults(activity);
                            Toast.makeText(activity, MapsI18n.t(activity, "Đã đặt lại cài đặt mặc định", "Settings reset to defaults"), Toast.LENGTH_SHORT).show();
                            if (onReset != null) onReset.run();
                        }, null))
                .setNegativeButton(MapsI18n.t(activity, "Hủy", "Cancel"), null)
                .show();
    }
}
