/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosSettingsActivity.java
// Java / Android API 26+ / Non-exported translucent host Activity for Photos X0R Hub, SAF Backup & EXIF Scrubber

package app.zaxor.extension.photos;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

@SuppressWarnings("unused")
public final class PhotosSettingsActivity extends Activity {

    public static final int REQ_EXPORT_JSON = 7401;
    public static final int REQ_IMPORT_JSON = 7402;
    public static final int REQ_PICK_EXIF_JPEG = 7403;
    public static final int REQ_SAVE_CLEAN_JPEG = 7404;
    private static final int MAX_JSON_BYTES = 64 * 1024;

    private PhotosSettingsDialog dialog;
    private int pendingSafRequestCode;
    private Uri pendingSafUri;
    private byte[] pendingCleanJpegBytes;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        PhotosSettings.init(this);
        PhotosAppLock.applyRecentsShield(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        PhotosAppLock.runWhenUnlocked(this, this::showSettingsDialogIfNeeded);
    }

    private void showSettingsDialogIfNeeded() {
        if (isFinishing() || isDestroyed()) return;
        if (dialog == null) {
            dialog = new PhotosSettingsDialog(this);
            dialog.setOnDismissListener(d -> {
                if (!isFinishing()) finish();
            });
        }
        PhotosAppLock.secureDialog(dialog);
        PhotosWindowController.applyNightDimmerToDialog(this, dialog);
        dialog.show();
        drainPendingSafResult();
    }

    @Override
    protected void onStop() {
        if (!isChangingConfigurations() && PhotosAppLock.isLockEnabled()) {
            app.zaxor.aurora.AuroraComponents.dismissAllForActivity(this);
            PhotosAppLock.dismissAllOwnedDialogs();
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
        pendingCleanJpegBytes = null;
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
            i.putExtra(Intent.EXTRA_TITLE, "photos-x0r-settings.json");
            startActivityForResult(i, REQ_EXPORT_JSON);
        } catch (Throwable e) {
            PhotosLogger.warn("SAF JSON export launch failed", e);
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
            PhotosLogger.warn("SAF JSON import launch failed", e);
        }
    }

    public void launchSafPickExifJpeg() {
        try {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("image/jpeg");
            startActivityForResult(i, REQ_PICK_EXIF_JPEG);
        } catch (Throwable e) {
            PhotosLogger.warn("SAF JPEG picker launch failed", e);
        }
    }

    private void launchSafSaveCleanJpeg() {
        try {
            Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("image/jpeg");
            i.putExtra(Intent.EXTRA_TITLE, "photos-x0r-clean-" + System.currentTimeMillis() + ".jpg");
            startActivityForResult(i, REQ_SAVE_CLEAN_JPEG);
        } catch (Throwable e) {
            PhotosLogger.warn("SAF clean JPEG save launch failed", e);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK || data == null || data.getData() == null) return;
        pendingSafRequestCode = requestCode;
        pendingSafUri = data.getData();
        // Always defer draining SAF results until onResume() -> PhotosAppLock.runWhenUnlocked()
        // so grace-timeout expiry is enforced before any JSON import/export or EXIF scrub runs.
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
                    out.write(PhotosSettings.exportJson().getBytes(StandardCharsets.UTF_8));
                    Toast.makeText(this,
                            PhotosI18n.t("Settings exported to JSON", "Đã xuất cài đặt ra tệp JSON"),
                            Toast.LENGTH_SHORT).show();
                }
            } catch (Throwable e) {
                PhotosLogger.warn("SAF JSON write failed", e);
            }
        } else if (requestCode == REQ_IMPORT_JSON) {
            try (InputStream in = getContentResolver().openInputStream(uri)) {
                if (in != null) {
                    byte[] raw = readBounded(in, MAX_JSON_BYTES);
                    if (raw == null) {
                        Toast.makeText(this,
                                PhotosI18n.t("Backup file too large (max 64 KB)", "Tệp sao lưu quá lớn (tối đa 64 KB)"),
                                Toast.LENGTH_LONG).show();
                        return;
                    }
                    boolean ok = PhotosSettings.importJson(new String(raw, StandardCharsets.UTF_8));
                    Toast.makeText(this,
                            ok ? PhotosI18n.t("Settings restored", "Đã khôi phục cài đặt")
                                    : PhotosI18n.t("Invalid Photos X0R JSON backup", "Tệp JSON sao lưu không hợp lệ"),
                            Toast.LENGTH_SHORT).show();
                    if (ok && dialog != null) {
                        dialog.rebuildUi();
                        PhotosRuntime.refreshActiveWindow();
                    }
                }
            } catch (Throwable e) {
                PhotosLogger.warn("SAF JSON read failed", e);
            }
        } else if (requestCode == REQ_PICK_EXIF_JPEG) {
            new Thread(() -> {
                try (InputStream in = getContentResolver().openInputStream(uri)) {
                    if (in == null) return;
                    byte[] jpeg = readBounded(in, PhotosExifScrubber.MAX_JPEG_BYTES);
                    if (jpeg == null) {
                        runOnUiThread(() -> {
                            if (!isFinishing() && !isDestroyed()) {
                                Toast.makeText(this,
                                        PhotosI18n.t("Image exceeds 32 MB limit", "Ảnh vượt quá giới hạn 32 MB"),
                                        Toast.LENGTH_LONG).show();
                            }
                        });
                        return;
                    }
                    final PhotosExifScrubber.ScrubResult res = PhotosExifScrubber.inspectAndScrub(jpeg);
                    runOnUiThread(() -> {
                        if (isFinishing() || isDestroyed()) return;
                        if (!res.report.validJpeg || res.cleanedBytes == null) {
                            Toast.makeText(this,
                                    PhotosI18n.t("Selected file is not a valid JPEG", "Tệp đã chọn không phải ảnh JPEG hợp lệ"),
                                    Toast.LENGTH_LONG).show();
                            return;
                        }
                        pendingCleanJpegBytes = res.cleanedBytes;
                        PhotosExifScrubber.InspectionReport r = res.report;
                        String msg = PhotosI18n.t(
                                "EXIF present: " + r.hasExif
                                        + "\nGPS coordinates tag: " + r.hasGpsTag
                                        + "\nXMP metadata: " + r.hasXmp
                                        + "\nIPTC metadata: " + r.hasIptc
                                        + "\nPost-EOI trailer: " + r.hasPostEoiTrailer
                                        + "\nSegments stripped: " + r.strippedSegments
                                        + "\nSize: " + (r.inputBytes / 1024) + " KB -> " + (res.cleanedBytes.length / 1024) + " KB",
                                "Có dữ liệu EXIF: " + (r.hasExif ? "Có" : "Không")
                                        + "\nCó tọa độ GPS: " + (r.hasGpsTag ? "CÓ (đã xóa)" : "Không")
                                        + "\nDữ liệu XMP: " + (r.hasXmp ? "Có" : "Không")
                                        + "\nDữ liệu IPTC: " + (r.hasIptc ? "Có" : "Không")
                                        + "\nĐuôi ẩn sau EOI: " + (r.hasPostEoiTrailer ? "Có" : "Không")
                                        + "\nPhân đoạn đã loại bỏ: " + r.strippedSegments
                                        + "\nDung lượng: " + (r.inputBytes / 1024) + " KB -> " + (res.cleanedBytes.length / 1024) + " KB"
                        );
                        AlertDialog dlg = new AlertDialog.Builder(this)
                                .setTitle(PhotosI18n.t("EXIF Privacy Report", "Báo cáo quyền riêng tư EXIF"))
                                .setMessage(msg)
                                .setPositiveButton(PhotosI18n.t("Save Clean Copy", "Lưu bản sạch EXIF"), (d, w) -> launchSafSaveCleanJpeg())
                                .setNegativeButton(PhotosI18n.t("Close", "Đóng"), (d, w) -> pendingCleanJpegBytes = null)
                                .setOnCancelListener(d -> pendingCleanJpegBytes = null)
                                .create();
                        PhotosAppLock.secureDialog(dlg);
                        PhotosAppLock.trackOwnedDialog(dlg);
                        dlg.show();
                    });
                } catch (Throwable e) {
                    PhotosLogger.warn("EXIF inspect failed", e);
                }
            }, "PhotosX0R-ExifScrub").start();
        } else if (requestCode == REQ_SAVE_CLEAN_JPEG) {
            final byte[] bytes = pendingCleanJpegBytes;
            pendingCleanJpegBytes = null;
            if (bytes == null) return;
            new Thread(() -> {
                try (OutputStream out = getContentResolver().openOutputStream(uri)) {
                    if (out != null) {
                        out.write(bytes);
                        PhotosHooks.recordHit("exif_scrub_saved");
                        runOnUiThread(() -> {
                            if (!isFinishing() && !isDestroyed()) {
                                Toast.makeText(this,
                                        PhotosI18n.t("Clean EXIF-free JPEG saved!", "Đã lưu ảnh JPEG sạch EXIF & GPS!"),
                                        Toast.LENGTH_SHORT).show();
                            }
                        });
                    }
                } catch (Throwable e) {
                    PhotosLogger.warn("Clean JPEG save failed", e);
                }
            }, "PhotosX0R-ExifSave").start();
        }
    }

    private static byte[] readBounded(InputStream in, int maxBytes) throws Exception {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int n;
        int total = 0;
        while ((n = in.read(buf)) != -1) {
            total += n;
            if (total > maxBytes) return null;
            bos.write(buf, 0, n);
        }
        return bos.toByteArray();
    }
}
