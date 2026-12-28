/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosSettingsActivity.java
// Java / Android API 26+ / Non-exported translucent host Activity for Photos X0R Hub, SAF Backup & EXIF Scrubber

package app.zaxor.extension.photos;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@SuppressWarnings("unused")
public final class PhotosSettingsActivity extends Activity {

    public static final int REQ_EXPORT_JSON = 7401;
    public static final int REQ_IMPORT_JSON = 7402;
    public static final int REQ_PICK_EXIF_JPEG = 7403;
    public static final int REQ_SAVE_CLEAN_JPEG = 7404;
    public static final int REQ_PICK_MOTION_JPEG = 7405;
    public static final int REQ_PICK_EXIF_FRAME_PHOTO = 7406;
    public static final int REQ_PICK_VAULT_MEDIA = 7407;
    public static final int REQ_PICK_KXV_BACKUP = 7408;
    public static final int REQ_EXPORT_KXV_FILE = 7409;
    public static final int REQ_PICK_CONVERT_IMAGE = 7410;
    public static final int REQ_PICK_TRIM_VIDEO = 7412;
    public static final int REQ_PICK_MOSAIC_PHOTO = 7413;
    public static final int REQ_PICK_DOC_PHOTOS = 7414;
    public static final int REQ_PICK_COMPARE_PHOTOS = 7415;
    public static final int REQ_PICK_SMART_EXPORT = 7416;
    public static final int REQ_PICK_STITCH_PHOTOS = 7417;
    public static final int REQ_PICK_TAKEOUT_TREE = 7418;
    public static final int REQ_PICK_NOMEDIA_TREE = 7419;
    public static final int REQ_PICK_FRAME_VIDEO = 7421;
    public static final int REQ_PICK_TAG_PHOTO = 7422;
    public static final int REQ_PICK_GUEST_SHOWCASE_PHOTOS = 7423;
    public static final int REQ_PICK_AMBIENT_FRAME_PHOTOS = 7424;
    public static final int REQ_PICK_QR_OR_PALETTE_PHOTO = 7425;
    public static final int REQ_PICK_QUICK_CROP_PHOTO = 7426;
    public static final int REQ_PICK_GIF_VIDEO = 7427;
    public static final int REQ_PICK_CONTACT_SHEET_VIDEO = 7428;
    public static final int REQ_PICK_COMPRESS_VIDEO = 7435;
    public static final int REQ_PICK_GPS_TEMPLATE_PHOTO = 7429;
    public static final int REQ_PICK_BATCH_GPS_PHOTOS = 7430;
    public static final int REQ_PICK_ZIP_ALBUM = 7431;
    private static final int MAX_JSON_BYTES = 64 * 1024;

    private PhotosSettingsDialog dialog;
    private int pendingSafRequestCode;
    private Uri pendingSafUri;
    private List<Uri> pendingSafUris;
    private byte[] pendingCleanJpegBytes;
    private java.io.File pendingExportKxvFile;
    private int pendingConvertQuality = 92;
    private boolean pendingMosaicWatermarkOnly;
    private int pendingDocMode;
    private int pendingSmartExportTargetBytes = 500 * 1024;
    private boolean pendingSmartExportAspectMode;
    private int pendingStitchMode;
    private double pendingBatchGpsLat;
    private double pendingBatchGpsLon;
    private String pendingBatchGpsLabel = "GPS";
    private int pendingCollageMode;
    private boolean pendingBatchOptimizeWebp = true;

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
        pendingSafUris = null;
        pendingCleanJpegBytes = null;
        pendingExportKxvFile = null;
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

    public void launchSafPickMotionPhoto() {
        try {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("image/jpeg");
            startActivityForResult(i, REQ_PICK_MOTION_JPEG);
        } catch (Throwable e) {
            PhotosLogger.warn("SAF Motion Photo picker failed", e);
        }
    }

    public void launchSafPickExifFramePhoto() {
        try {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("image/jpeg");
            startActivityForResult(i, REQ_PICK_EXIF_FRAME_PHOTO);
        } catch (Throwable e) {
            PhotosLogger.warn("SAF EXIF Frame picker failed", e);
        }
    }

    public void launchSafPickVaultMedia() {
        try {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("*/*");
            i.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"image/*", "video/*"});
            startActivityForResult(i, REQ_PICK_VAULT_MEDIA);
        } catch (Throwable e) {
            PhotosLogger.warn("SAF Vault media picker failed", e);
        }
    }

    public void launchSafPickKxvBackup() {
        try {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("*/*");
            startActivityForResult(i, REQ_PICK_KXV_BACKUP);
        } catch (Throwable e) {
            PhotosLogger.warn("SAF KXV picker failed", e);
        }
    }

    public void launchSafExportKxvFile(java.io.File srcFile, String suggestedName) {
        if (srcFile == null || !srcFile.isFile()) return;
        pendingExportKxvFile = srcFile;
        try {
            Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("application/octet-stream");
            i.putExtra(Intent.EXTRA_TITLE, suggestedName != null ? suggestedName : "vault-backup.kxv");
            startActivityForResult(i, REQ_EXPORT_KXV_FILE);
        } catch (Throwable e) {
            pendingExportKxvFile = null;
            PhotosLogger.warn("SAF KXV export launch failed", e);
        }
    }

    public void launchSafPickConvertImage(int quality) {
        pendingConvertQuality = PhotosMediaConverterEngine.clampJpegQuality(quality);
        try {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("image/*");
            startActivityForResult(i, REQ_PICK_CONVERT_IMAGE);
        } catch (Throwable e) {
            PhotosLogger.warn("SAF convert image picker failed", e);
        }
    }

    public void launchSafPickTrimVideo() {
        try {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("video/*");
            startActivityForResult(i, REQ_PICK_TRIM_VIDEO);
        } catch (Throwable e) {
            PhotosLogger.warn("SAF trim video picker failed", e);
        }
    }

    public void launchSafPickFrameVideo() {
        try {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("video/*");
            startActivityForResult(i, REQ_PICK_FRAME_VIDEO);
        } catch (Throwable e) {
            PhotosLogger.warn("SAF frame video picker failed", e);
        }
    }

    public void launchSafPickMosaicPhoto(boolean quickWatermarkOnly) {
        pendingMosaicWatermarkOnly = quickWatermarkOnly;
        try {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("image/*");
            startActivityForResult(i, REQ_PICK_MOSAIC_PHOTO);
        } catch (Throwable e) {
            PhotosLogger.warn("SAF mosaic photo picker failed", e);
        }
    }

    public void launchSafPickDocPhotos(int mode) {
        pendingDocMode = mode;
        try {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("image/*");
            if (mode != 0) i.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
            startActivityForResult(i, REQ_PICK_DOC_PHOTOS);
        } catch (Throwable e) {
            PhotosLogger.warn("SAF document scanner picker failed", e);
        }
    }

    public void launchSafPickComparePhotos() {
        try {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("image/*");
            i.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
            startActivityForResult(i, REQ_PICK_COMPARE_PHOTOS);
        } catch (Throwable e) {
            PhotosLogger.warn("SAF compare picker failed", e);
        }
    }

    public void launchSafPickSmartExport(int targetBytes, boolean aspectPadMode) {
        pendingSmartExportTargetBytes = targetBytes;
        pendingSmartExportAspectMode = aspectPadMode;
        try {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("image/*");
            startActivityForResult(i, REQ_PICK_SMART_EXPORT);
        } catch (Throwable e) {
            PhotosLogger.warn("SAF smart export picker failed", e);
        }
    }

    public void launchSafPickStitchPhotos(int mode) {
        pendingStitchMode = mode;
        try {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("image/*");
            i.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
            startActivityForResult(i, REQ_PICK_STITCH_PHOTOS);
        } catch (Throwable e) {
            PhotosLogger.warn("SAF stitch picker failed", e);
        }
    }

    public void launchSafPickTakeoutTree() {
        try {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
            startActivityForResult(i, REQ_PICK_TAKEOUT_TREE);
        } catch (Throwable e) {
            PhotosLogger.warn("SAF Takeout tree picker failed", e);
        }
    }

    public void launchSafPickNoMediaTree() {
        try {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
            startActivityForResult(i, REQ_PICK_NOMEDIA_TREE);
        } catch (Throwable e) {
            PhotosLogger.warn("SAF .nomedia tree picker failed", e);
        }
    }

    public void launchSafPickTagPhoto() {
        try {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("image/*");
            startActivityForResult(i, REQ_PICK_TAG_PHOTO);
        } catch (Throwable e) {
            PhotosLogger.warn("SAF tag photo picker failed", e);
        }
    }

    public void launchSafPickGuestShowcasePhotos() {
        try {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("image/*");
            i.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
            startActivityForResult(i, REQ_PICK_GUEST_SHOWCASE_PHOTOS);
        } catch (Throwable e) {
            PhotosLogger.warn("SAF guest showcase picker failed", e);
        }
    }

    public void launchSafPickAmbientFramePhotos() {
        try {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("image/*");
            i.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
            startActivityForResult(i, REQ_PICK_AMBIENT_FRAME_PHOTOS);
        } catch (Throwable e) {
            PhotosLogger.warn("SAF ambient frame picker failed", e);
        }
    }

    public void launchSafPickQrOrPalettePhoto() {
        try {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("image/*");
            startActivityForResult(i, REQ_PICK_QR_OR_PALETTE_PHOTO);
        } catch (Throwable e) {
            PhotosLogger.warn("SAF QR/palette photo picker failed", e);
        }
    }

    public void launchSafPickQuickCropPhoto() {
        try {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("image/*");
            startActivityForResult(i, REQ_PICK_QUICK_CROP_PHOTO);
        } catch (Throwable e) {
            PhotosLogger.warn("SAF quick crop picker failed", e);
        }
    }

    public void launchSafPickGifVideo() {
        try {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("video/*");
            startActivityForResult(i, REQ_PICK_GIF_VIDEO);
        } catch (Throwable e) {
            PhotosLogger.warn("SAF GIF video picker failed", e);
        }
    }

    public void launchSafPickContactSheetVideo() {
        try {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("video/*");
            startActivityForResult(i, REQ_PICK_CONTACT_SHEET_VIDEO);
        } catch (Throwable e) {
            PhotosLogger.warn("SAF contact sheet video picker failed", e);
        }
    }

    public void launchSafPickCompressVideo() {
        try {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("video/*");
            startActivityForResult(i, REQ_PICK_COMPRESS_VIDEO);
        } catch (Throwable e) {
            PhotosLogger.warn("SAF video compressor picker failed", e);
        }
    }

    public void launchSafPickGpsTemplatePhoto() {
        try {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("*/*");
            i.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{
                    "image/jpeg", "image/png", "image/webp", "image/gif",
                    "video/mp4", "video/quicktime", "video/3gpp"
            });
            startActivityForResult(i, REQ_PICK_GPS_TEMPLATE_PHOTO);
        } catch (Throwable e) {
            PhotosLogger.warn("SAF GPS template media picker failed", e);
        }
    }

    public void launchSafPickBatchGpsPhotos(double lat, double lon, String label) {
        pendingBatchGpsLat = lat;
        pendingBatchGpsLon = lon;
        pendingBatchGpsLabel = label != null ? label : "GPS";
        try {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("*/*");
            i.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{
                    "image/jpeg", "image/png", "image/webp", "image/gif",
                    "video/mp4", "video/quicktime", "video/3gpp"
            });
            i.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
            startActivityForResult(i, REQ_PICK_BATCH_GPS_PHOTOS);
        } catch (Throwable e) {
            PhotosLogger.warn("SAF batch GPS media picker failed", e);
        }
    }

    public void launchSafPickUniversalGeoInspect() {
        try {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("*/*");
            i.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{
                    "image/jpeg", "image/png", "image/webp", "image/gif",
                    "video/mp4", "video/quicktime", "video/3gpp"
            });
            startActivityForResult(i, PhotosGeoCaptureGuardian.REQ_PICK_UNIVERSAL_GEO_INSPECT);
        } catch (Throwable e) {
            PhotosLogger.warn("SAF universal geo inspector picker failed", e);
        }
    }

    public void launchSafPickForensicPhoto() {
        try {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("image/*");
            startActivityForResult(i, PhotosReceiptAndForensicEngine.REQ_PICK_FORENSIC_PHOTO);
        } catch (Throwable e) {
            PhotosLogger.warn("SAF forensic photo picker failed", e);
        }
    }

    public void launchSafPickReceiptPhoto() {
        try {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("image/*");
            startActivityForResult(i, PhotosReceiptAndForensicEngine.REQ_PICK_RECEIPT_PHOTO);
        } catch (Throwable e) {
            PhotosLogger.warn("SAF receipt photo picker failed", e);
        }
    }

    public void launchSafPickMergeVideos() {
        try {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("video/*");
            i.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
            startActivityForResult(i, PhotosCreativeCollageAndMergerEngine.REQ_PICK_MERGE_VIDEOS);
        } catch (Throwable e) {
            PhotosLogger.warn("SAF merge videos picker failed", e);
        }
    }

    public void launchSafPickCollagePhotos(int mode) {
        pendingCollageMode = mode;
        try {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("image/*");
            i.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
            startActivityForResult(i, PhotosCreativeCollageAndMergerEngine.REQ_PICK_COLLAGE_PHOTOS);
        } catch (Throwable e) {
            PhotosLogger.warn("SAF collage picker failed", e);
        }
    }

    public void launchSafPickColorGradePhoto() {
        try {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("image/*");
            startActivityForResult(i, PhotosCreativeCollageAndMergerEngine.REQ_PICK_COLOR_GRADE_PHOTO);
        } catch (Throwable e) {
            PhotosLogger.warn("SAF film grade picker failed", e);
        }
    }

    public void launchSafPickBatchOptimize(boolean toWebp) {
        pendingBatchOptimizeWebp = toWebp;
        try {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("image/*");
            i.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
            startActivityForResult(i, PhotosViewerMoverAndWatchdogEngine.REQ_PICK_BATCH_OPTIMIZE);
        } catch (Throwable e) {
            PhotosLogger.warn("SAF batch optimize picker failed", e);
        }
    }

    public void launchSafPickZipAlbumPhotos() {
        try {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("image/*");
            i.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
            startActivityForResult(i, REQ_PICK_ZIP_ALBUM);
        } catch (Throwable e) {
            PhotosLogger.warn("SAF ZIP album picker failed", e);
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
        if (requestCode == PhotosStorageHygieneEngine.REQ_MEDIA_TRASH) {
            if (resultCode == RESULT_OK) {
                Toast.makeText(this,
                        PhotosI18n.t("Selected items moved to Android Trash",
                                "Đã chuyển các tệp đã chọn vào Thùng rác hệ thống"),
                        Toast.LENGTH_SHORT).show();
            }
            return;
        }
        if (requestCode == PhotosFolderOrganizerEngine.REQ_MEDIA_WRITE_RENAME) {
            if (resultCode == RESULT_OK) {
                PhotosFolderOrganizerEngine.applyApprovedPendingRenamesAsync(this);
            }
            return;
        }
        if (requestCode == PhotosGeoCaptureGuardian.REQ_MEDIA_WRITE_GEO) {
            if (resultCode == RESULT_OK) {
                PhotosGeoCaptureGuardian.applyPendingInPlaceStampAsync(this, true);
            }
            return;
        }
        if (requestCode == PhotosViewerMoverAndWatchdogEngine.REQ_MEDIA_WRITE_MOVE) {
            if (resultCode == RESULT_OK) {
                PhotosViewerMoverAndWatchdogEngine.applyApprovedPendingMoveAsync(this);
            }
            return;
        }
        if (resultCode != RESULT_OK || data == null) return;
        List<Uri> pickedList = new ArrayList<>();
        ClipData clip = data.getClipData();
        if (clip != null && clip.getItemCount() > 0) {
            for (int i = 0; i < clip.getItemCount(); i++) {
                Uri u = clip.getItemAt(i) != null ? clip.getItemAt(i).getUri() : null;
                if (u != null) pickedList.add(u);
            }
        } else if (data.getData() != null) {
            pickedList.add(data.getData());
        }
        if (pickedList.isEmpty()) return;
        pendingSafRequestCode = requestCode;
        pendingSafUri = pickedList.get(0);
        pendingSafUris = pickedList;
        // Always defer draining SAF results until onResume() -> PhotosAppLock.runWhenUnlocked()
        // so grace-timeout expiry is enforced before any JSON import/export or EXIF scrub runs.
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PhotosGeoCaptureGuardian.REQ_PERM_LOCATION) {
            if (PhotosGeoCaptureGuardian.hasLocationPermission(this)) {
                PhotosGeoCaptureGuardian.captureAndShowLiveLocationAsync(this);
            } else {
                Toast.makeText(this,
                        PhotosI18n.t("Location permission denied — you can still pick a City or enter Lat,Lon",
                                "Chưa cấp quyền Vị trí — bạn vẫn có thể chọn địa điểm hoặc nhập tọa độ thủ công"),
                        Toast.LENGTH_LONG).show();
            }
        }
    }

    private void drainPendingSafResult() {
        Uri uri = pendingSafUri;
        List<Uri> uris = pendingSafUris;
        int req = pendingSafRequestCode;
        if (uri == null && (uris == null || uris.isEmpty())) return;
        pendingSafUri = null;
        pendingSafUris = null;
        pendingSafRequestCode = 0;
        handleSafResultUnlocked(req, uri, uris != null ? uris : new ArrayList<Uri>());
    }

    private void handleSafResultUnlocked(int requestCode, Uri uri, List<Uri> uris) {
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
                                    : PhotosI18n.t("Invalid Photos Aurora JSON backup", "Tệp JSON sao lưu không hợp lệ"),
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
                        android.app.Dialog dlg = PhotosAuroraModal.showMessage(this,
                                PhotosI18n.t("EXIF Privacy Report", "Báo cáo quyền riêng tư EXIF"),
                                PhotosI18n.t("Scrubbed copy ready to save", "Bản sạch EXIF/GPS đã sẵn sàng lưu"),
                                msg, false,
                                PhotosI18n.t("Save Clean Copy", "Lưu bản sạch EXIF"), this::launchSafSaveCleanJpeg,
                                PhotosI18n.t("Close", "Đóng"), () -> pendingCleanJpegBytes = null, null, null);
                        if (dlg != null) {
                            dlg.setOnCancelListener(d -> pendingCleanJpegBytes = null);
                        }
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
        } else if (requestCode == REQ_PICK_MOTION_JPEG) {
            PhotosMotionPhotoEngine.inspectAndShowActionsForUri(this, uri, queryDisplayName(uri));
        } else if (requestCode == REQ_PICK_EXIF_FRAME_PHOTO) {
            String[] styles = {
                    PhotosI18n.t("Museum White (Leica Style)", "Trắng bảo tàng (Phong cách Leica)"),
                    PhotosI18n.t("AMOLED Pure Black (#000000)", "AMOLED đen tuyền (#000000)"),
                    PhotosI18n.t("Warm Film Paper", "Giấy phim cổ điển")
            };
            PhotosAuroraModal.showActions(this,
                    PhotosI18n.t("Choose EXIF Frame Style", "Chọn phong cách khung ảnh EXIF"),
                    PhotosI18n.t("Auto-reads focal length, ISO & camera model", "Tự đọc tiêu cự, khẩu độ, ISO & tên máy ảnh"),
                    styles, which -> PhotosTimestampAndFrameEngine.generateExifFrameFromUri(this, uri, which));
        } else if (requestCode == REQ_PICK_VAULT_MEDIA) {
            new Thread(() -> {
                String name = queryDisplayName(uri);
                String mime;
                try { mime = getContentResolver().getType(uri); } catch (RuntimeException e) { mime = null; }
                final String type = mime;
                runOnUiThread(() -> {
                    if (!isFinishing() && !isDestroyed()) PhotosLocalVaultEngine.encryptUriIntoLocalVault(this, uri, name, type);
                });
            }, "Photos-VaultMetadata").start();
        } else if (requestCode == REQ_PICK_KXV_BACKUP) {
            PhotosLocalVaultEngine.decryptKxvUriToGallery(this, uri);
        } else if (requestCode == REQ_EXPORT_KXV_FILE) {
            final java.io.File src = pendingExportKxvFile;
            pendingExportKxvFile = null;
            if (src == null) return;
            new Thread(() -> {
                try (java.io.FileInputStream fis = new java.io.FileInputStream(src);
                     OutputStream out = getContentResolver().openOutputStream(uri)) {
                    if (out == null) return;
                    byte[] buf = new byte[16384];
                    int n;
                    while ((n = fis.read(buf)) != -1) out.write(buf, 0, n);
                    runOnUiThread(() -> Toast.makeText(this,
                            PhotosI18n.t("Exported portable .kxv encrypted vault file!",
                                    "Đã xuất tệp két mã hóa di động .kxv!"),
                            Toast.LENGTH_LONG).show());
                } catch (Throwable e) {
                    PhotosLogger.warn("KXV SAF export failed", e);
                }
            }, "PhotosX0R-KxvExport").start();
        } else if (requestCode == REQ_PICK_CONVERT_IMAGE) {
            PhotosMediaConverterEngine.convertImageUriToCleanJpegAsync(this, uri, pendingConvertQuality);
        } else if (requestCode == REQ_PICK_TRIM_VIDEO) {
            PhotosMediaConverterEngine.inspectAndTrimVideoUri(this, uri);
        } else if (requestCode == REQ_PICK_FRAME_VIDEO) {
            PhotosMediaConverterEngine.inspectAndOpenFrameGrabber(this, uri);
        } else if (requestCode == REQ_PICK_MOSAIC_PHOTO) {
            PhotosPrivacyStudioEngine.launchEditorForUri(this, uri, pendingMosaicWatermarkOnly);
        } else if (requestCode == REQ_PICK_DOC_PHOTOS) {
            PhotosDocumentPdfEngine.handlePickedDocumentUris(this, uris, pendingDocMode);
        } else if (requestCode == REQ_PICK_COMPARE_PHOTOS) {
            if (uris.size() < 2) {
                Toast.makeText(this,
                        PhotosI18n.t("Long-press to select 2 photos for A/B 8× comparison",
                                "Hãy nhấn giữ để chọn đủ 2 ảnh so sánh A/B zoom 8×"),
                        Toast.LENGTH_LONG).show();
            } else {
                PhotosCompareLoupeEngine.launchCompareForUris(this, uris.get(0), uris.get(1));
            }
        } else if (requestCode == REQ_PICK_SMART_EXPORT) {
            PhotosSmartExportEngine.handleSmartExportUri(this, uri, pendingSmartExportTargetBytes, pendingSmartExportAspectMode);
        } else if (requestCode == REQ_PICK_STITCH_PHOTOS) {
            PhotosSmartExportEngine.handlePickedStitchUris(this, uris, pendingStitchMode);
        } else if (requestCode == REQ_PICK_TAKEOUT_TREE) {
            PhotosTakeoutAndGpsEngine.restoreTakeoutTreeAsync(this, uri);
        } else if (requestCode == REQ_PICK_NOMEDIA_TREE) {
            PhotosFolderOrganizerEngine.toggleNoMediaInSafTreeAsync(this, uri);
        } else if (requestCode == REQ_PICK_TAG_PHOTO) {
            PhotosTagsAndNotesEngine.promptTagMedia(this, queryDisplayName(uri), uri);
        } else if (requestCode == REQ_PICK_GUEST_SHOWCASE_PHOTOS) {
            PhotosAmbientAndGuestEngine.handlePickedGuestUris(this, uris);
        } else if (requestCode == REQ_PICK_AMBIENT_FRAME_PHOTOS) {
            PhotosAmbientAndGuestEngine.handlePickedAmbientUris(this, uris);
        } else if (requestCode == REQ_PICK_QR_OR_PALETTE_PHOTO) {
            PhotosQrAndPaletteEngine.inspectUriForQrAndPaletteAsync(this, uri, queryDisplayName(uri));
        } else if (requestCode == REQ_PICK_QUICK_CROP_PHOTO) {
            PhotosQuickEditStudioEngine.openEditorForUriAsync(this, uri);
        } else if (requestCode == REQ_PICK_GIF_VIDEO) {
            PhotosGifAndZipEngine.handlePickedVideoForGif(this, uri);
        } else if (requestCode == REQ_PICK_CONTACT_SHEET_VIDEO) {
            PhotosGifAndZipEngine.handlePickedVideoForContactSheet(this, uri);
        } else if (requestCode == REQ_PICK_COMPRESS_VIDEO) {
            PhotosHardwareVideoCompressor.inspectAndPromptCompress(this, uri);
        } else if (requestCode == REQ_PICK_GPS_TEMPLATE_PHOTO) {
            PhotosTakeoutAndGpsEngine.handlePickedGpsTemplatePhoto(this, uri);
        } else if (requestCode == REQ_PICK_BATCH_GPS_PHOTOS) {
            PhotosTakeoutAndGpsEngine.injectGpsToPickedUrisAsync(
                    this, uris, pendingBatchGpsLat, pendingBatchGpsLon, pendingBatchGpsLabel);
        } else if (requestCode == REQ_PICK_ZIP_ALBUM) {
            PhotosGifAndZipEngine.handlePickedZipPhotos(this, uris);
        } else if (requestCode == PhotosGeoCaptureGuardian.REQ_PICK_UNIVERSAL_GEO_INSPECT) {
            PhotosGeoCaptureGuardian.inspectPickedUriAndShowDialog(this, uri);
        } else if (requestCode == PhotosReceiptAndForensicEngine.REQ_PICK_FORENSIC_PHOTO) {
            PhotosReceiptAndForensicEngine.runForensicAuditForUriAsync(this, uri, queryDisplayName(uri));
        } else if (requestCode == PhotosReceiptAndForensicEngine.REQ_PICK_RECEIPT_PHOTO) {
            PhotosReceiptAndForensicEngine.promptAddReceiptForMedia(this, queryDisplayName(uri));
        } else if (requestCode == PhotosCreativeCollageAndMergerEngine.REQ_PICK_MERGE_VIDEOS) {
            PhotosCreativeCollageAndMergerEngine.mergePickedVideosAsync(this, uris);
        } else if (requestCode == PhotosCreativeCollageAndMergerEngine.REQ_PICK_COLLAGE_PHOTOS) {
            PhotosCreativeCollageAndMergerEngine.handlePickedCollagePhotosAsync(this, uris, pendingCollageMode);
        } else if (requestCode == PhotosCreativeCollageAndMergerEngine.REQ_PICK_COLOR_GRADE_PHOTO) {
            PhotosCreativeCollageAndMergerEngine.openFilmColorGradePicker(this, uri);
        } else if (requestCode == PhotosViewerMoverAndWatchdogEngine.REQ_PICK_BATCH_OPTIMIZE) {
            PhotosViewerMoverAndWatchdogEngine.batchOptimizeMediaWithGeoAsync(this, uris, pendingBatchOptimizeWebp);
        }
    }

    private String queryDisplayName(Uri uri) {
        if (uri == null) return "media";
        try (android.database.Cursor c = getContentResolver().query(
                uri, new String[]{android.provider.OpenableColumns.DISPLAY_NAME}, null, null, null)) {
            if (c != null && c.moveToFirst()) {
                String n = c.getString(0);
                if (n != null && !n.trim().isEmpty()) return n.trim();
            }
        } catch (Throwable ignored) {
        }
        String last = uri.getLastPathSegment();
        return last != null ? last : "media";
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
