/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosFolderOrganizerEngine.java
// Java / Android API 26+ / SAF .nomedia Stealth Shield & API 30+ MediaStore.createWriteRequest Batch Renamer

package app.zaxor.extension.photos;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.PendingIntent;
import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.provider.DocumentsContract;
import android.provider.MediaStore;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TimeZone;

/**
 * Zero-invasive-permission gallery organizer built strictly on Scoped Storage &amp; SAF:
 * <ul>
 *   <li><b>SAF {@code .nomedia} Stealth Shield:</b> Uses {@code ACTION_OPEN_DOCUMENT_TREE} +
 *       {@link DocumentsContract} to toggle {@code .nomedia} inside user-granted folders (hiding
 *       junk stickers, game assets, or work documents from all gallery apps without requiring
 *       broad storage permissions).</li>
 *   <li><b>Safe Batch Renamer:</b> Standardizes messy messenger/download filenames (e.g.
 *       {@code zalo_1723...jpg}, {@code FB_IMG_...jpg}) to clean {@code YYYYMMDD_HHMMSS_<Folder>.ext}
 *       using a single Android API 30+ {@code MediaStore.createWriteRequest} system confirmation.</li>
 * </ul>
 */
@SuppressWarnings("unused")
public final class PhotosFolderOrganizerEngine {

    public static final int REQ_MEDIA_WRITE_RENAME = 7420;
    private static final int MAX_RENAME_BATCH = 40;

    public static final class RenamePlanItem {
        public final Uri uri;
        public final String currentName;
        public final String proposedName;

        public RenamePlanItem(Uri uri, String currentName, String proposedName) {
            this.uri = uri;
            this.currentName = currentName != null ? currentName : "";
            this.proposedName = proposedName != null ? proposedName : "";
        }
    }

    private static volatile List<RenamePlanItem> pendingRenamePlan = new ArrayList<>();

    private PhotosFolderOrganizerEngine() {
    }

    /**
     * Pure deterministic filename standardizer producing {@code YYYYMMDD_HHMMSS_<SafeTag>.<ext>}.
     */
    public static String buildStandardizedFilename(String origName, long dateTakenMs, String folderTag, Set<String> usedNames) {
        String ext = "jpg";
        if (origName != null) {
            int dot = origName.lastIndexOf('.');
            if (dot > 0 && dot < origName.length() - 1) {
                String candidateExt = origName.substring(dot + 1).toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
                if (!candidateExt.isEmpty() && candidateExt.length() <= 5) {
                    ext = candidateExt;
                }
            }
        }
        long ts = dateTakenMs > 946684800000L ? dateTakenMs : System.currentTimeMillis();
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(ts);
        String stamp = String.format(Locale.US, "%04d%02d%02d_%02d%02d%02d",
                cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH),
                cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), cal.get(Calendar.SECOND));
        String safeTag = (folderTag != null ? folderTag.trim() : "Photos")
                .replaceAll("[^A-Za-z0-9_-]", "");
        if (safeTag.isEmpty()) safeTag = "Photos";
        if (safeTag.length() > 18) safeTag = safeTag.substring(0, 18);

        String base = stamp + "_" + safeTag;
        String candidate = base + "." + ext;
        if (usedNames != null) {
            int seq = 1;
            while (usedNames.contains(candidate.toLowerCase(Locale.ROOT))) {
                candidate = base + "_" + seq + "." + ext;
                seq++;
            }
            usedNames.add(candidate.toLowerCase(Locale.ROOT));
        }
        return candidate;
    }

    public static boolean isMessyFilename(String displayName) {
        if (displayName == null || displayName.trim().isEmpty()) return false;
        String n = displayName.trim();
        // Already clean YYYYMMDD_HHMMSS_...
        if (n.matches("^20\\d{6}_\\d{6}_.+")) return false;
        String lower = n.toLowerCase(Locale.ROOT);
        return lower.startsWith("fb_img_")
                || lower.startsWith("zalo_")
                || lower.startsWith("received_")
                || lower.startsWith("messenger_")
                || lower.startsWith("download")
                || lower.matches("^[0-9a-f\\-]{16,}\\.[a-z0-9]{2,5}$")
                || lower.matches("^\\d{10,16}\\.[a-z0-9]{2,5}$");
    }

    public static void openOrganizerStudio(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        String[] items = {
                PhotosI18n.t("1. SAF .nomedia Stealth Shield (Hide/Unhide Folder)",
                        "1. Khiên ẩn thư mục .nomedia qua SAF (Ẩn / Hiện)"),
                PhotosI18n.t("2. Batch Standardize Filenames (Zalo/FB \u2192 YYYYMMDD)",
                        "2. Chuẩn hóa tên ảnh lộn xộn (Zalo/FB \u2192 YYYYMMDD)")
        };
        PhotosAuroraModal.showActions(activity,
                PhotosI18n.t(".nomedia Shield & Batch Renamer", "Ẩn .nomedia & Đổi tên hàng loạt"),
                PhotosI18n.t("Organize folders safely via SAF & MediaStore", "Quản lý thư mục an toàn không cần quyền rộng"),
                items, which -> {
                    if (which == 0 && activity instanceof PhotosSettingsActivity) {
                        ((PhotosSettingsActivity) activity).launchSafPickNoMediaTree();
                    } else if (which == 1) {
                        scanAndProposeBatchRenameAsync(activity);
                    }
                });
    }

    /**
     * Toggles a {@code .nomedia} marker inside a user-granted SAF document tree using standard
     * {@link DocumentsContract} APIs (zero invasive storage permissions).
     */
    public static void toggleNoMediaInSafTreeAsync(Activity activity, Uri treeUri) {
        if (activity == null || treeUri == null) return;
        final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
        new Thread(() -> {
            try {
                ContentResolver cr = appCtx.getContentResolver();
                String treeDocId = DocumentsContract.getTreeDocumentId(treeUri);
                Uri parentDocUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, treeDocId);
                Uri childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, treeDocId);

                Uri existingNoMedia = null;
                String[] cols = {
                        DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                        DocumentsContract.Document.COLUMN_DISPLAY_NAME
                };
                try (Cursor c = cr.query(childrenUri, cols, null, null, null)) {
                    if (c != null) {
                        while (c.moveToNext()) {
                            String id = c.getString(0);
                            String name = c.getString(1);
                            if (".nomedia".equalsIgnoreCase(name)) {
                                existingNoMedia = DocumentsContract.buildDocumentUriUsingTree(treeUri, id);
                                break;
                            }
                        }
                    }
                }

                if (existingNoMedia != null) {
                    boolean removed = DocumentsContract.deleteDocument(cr, existingNoMedia);
                    PhotosHooks.recordHit("saf_nomedia_removed");
                    activity.runOnUiThread(() -> Toast.makeText(activity,
                            removed ? PhotosI18n.t("Removed .nomedia — folder is now visible in galleries",
                                    "Đã gỡ .nomedia — thư mục sẽ hiển thị lại trong thư viện")
                                    : PhotosI18n.t("Unable to remove .nomedia", "Không thể xóa tệp .nomedia"),
                            Toast.LENGTH_LONG).show());
                } else {
                    Uri created = DocumentsContract.createDocument(cr, parentDocUri, "application/octet-stream", ".nomedia");
                    PhotosHooks.recordHit("saf_nomedia_created");
                    activity.runOnUiThread(() -> Toast.makeText(activity,
                            created != null
                                    ? PhotosI18n.t("Created .nomedia — folder hidden from gallery apps!",
                                            "Đã tạo khiên .nomedia — thư mục đã ẩn khỏi toàn bộ gallery!")
                                    : PhotosI18n.t("Unable to create .nomedia in this protected folder",
                                            "Không tạo được .nomedia trong thư mục hệ thống này"),
                            Toast.LENGTH_LONG).show());
                }
            } catch (Throwable e) {
                PhotosLogger.warn("SAF .nomedia toggle failed", e);
                activity.runOnUiThread(() -> Toast.makeText(activity,
                        PhotosI18n.t("SAF .nomedia action failed", "Thao tác .nomedia qua SAF thất bại"),
                        Toast.LENGTH_LONG).show());
            }
        }, "PhotosX0R-NoMedia").start();
    }

    private static void scanAndProposeBatchRenameAsync(Activity activity) {
        if (Build.VERSION.SDK_INT < 30) {
            Toast.makeText(activity,
                    PhotosI18n.t("Safe MediaStore batch rename requires Android 11+",
                            "Đổi tên hàng loạt an toàn qua MediaStore cần Android 11+"),
                    Toast.LENGTH_LONG).show();
            return;
        }
        final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
        Toast.makeText(activity,
                PhotosI18n.t("Scanning messy filenames…", "Đang quét ảnh có tên tệp lộn xộn…"),
                Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            List<RenamePlanItem> plan = new ArrayList<>();
            Set<String> used = new HashSet<>();
            ContentResolver cr = appCtx.getContentResolver();
            String[] proj = {
                    MediaStore.Images.Media._ID,
                    MediaStore.Images.Media.DISPLAY_NAME,
                    MediaStore.Images.Media.BUCKET_DISPLAY_NAME,
                    MediaStore.Images.Media.DATE_TAKEN,
                    MediaStore.Images.Media.DATE_MODIFIED
            };
            try (Cursor c = cr.query(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, proj, null, null,
                    MediaStore.Images.Media.DATE_MODIFIED + " DESC")) {
                if (c != null) {
                    int idCol = c.getColumnIndex(MediaStore.Images.Media._ID);
                    int nameCol = c.getColumnIndex(MediaStore.Images.Media.DISPLAY_NAME);
                    int bCol = c.getColumnIndex(MediaStore.Images.Media.BUCKET_DISPLAY_NAME);
                    int takenCol = c.getColumnIndex(MediaStore.Images.Media.DATE_TAKEN);
                    int modCol = c.getColumnIndex(MediaStore.Images.Media.DATE_MODIFIED);
                    int scanned = 0;
                    while (c.moveToNext() && scanned < 5000 && plan.size() < MAX_RENAME_BATCH) {
                        if (idCol < 0 || nameCol < 0) break;
                        scanned++;
                        String name = c.getString(nameCol);
                        if (!isMessyFilename(name)) continue;
                        long id = c.getLong(idCol);
                        String bucket = bCol >= 0 ? c.getString(bCol) : "Gallery";
                        long ts = (takenCol >= 0 && c.getLong(takenCol) > 0L)
                                ? c.getLong(takenCol)
                                : (modCol >= 0 ? c.getLong(modCol) * 1000L : System.currentTimeMillis());
                        String proposed = buildStandardizedFilename(name, ts, bucket, used);
                        Uri uri = ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id);
                        plan.add(new RenamePlanItem(uri, name, proposed));
                    }
                }
            } catch (Throwable e) {
                PhotosLogger.warn("Batch rename scan failed", e);
            }
            activity.runOnUiThread(() -> showRenamePreviewDialog(activity, plan));
        }, "PhotosX0R-RenameScan").start();
    }

    private static void showRenamePreviewDialog(Activity activity, List<RenamePlanItem> plan) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (plan.isEmpty()) {
            PhotosAuroraModal.showMessage(activity,
                    PhotosI18n.t("Filenames Already Clean", "Tên tệp đã gọn gàng"),
                    PhotosI18n.t("Batch rename audit complete", "Đã hoàn tất quét thư viện"),
                    PhotosI18n.t("No messy messenger/hash filenames were found to standardize.",
                            "Không phát hiện ảnh có tên tệp lộn xộn (Zalo/FB/Hash) cần chuẩn hóa."),
                    false, PhotosI18n.t("Close", "Đóng"), null, null, null, null, null);
            return;
        }
        String[] labels = new String[plan.size()];
        boolean[] checked = new boolean[plan.size()];
        for (int i = 0; i < plan.size(); i++) {
            RenamePlanItem it = plan.get(i);
            labels[i] = it.currentName + " \u2192 " + it.proposedName;
            checked[i] = true;
        }
        PhotosAuroraModal.showMultiChoice(activity,
                PhotosI18n.t("Batch Rename (" + plan.size() + " files)", "Đổi tên chuẩn hóa (" + plan.size() + " tệp)"),
                PhotosI18n.t("Toggle items to rename via Android MediaStore", "Bật công tắc để chọn ảnh cần chuẩn hóa tên"),
                labels, checked, PhotosI18n.t("Rename", "Đổi tên"), result -> {
                    List<RenamePlanItem> chosen = new ArrayList<>();
                    List<Uri> uris = new ArrayList<>();
                    for (int i = 0; i < plan.size(); i++) {
                        if (result[i]) {
                            chosen.add(plan.get(i));
                            uris.add(plan.get(i).uri);
                        }
                    }
                    if (chosen.isEmpty()) return;
                    pendingRenamePlan = chosen;
                    if (Build.VERSION.SDK_INT >= 30) {
                        Api30WriteRequest.launch(activity, uris);
                    }
                });
    }

    public static void applyApprovedPendingRenamesAsync(Activity activity) {
        final List<RenamePlanItem> plan = pendingRenamePlan;
        pendingRenamePlan = new ArrayList<>();
        if (activity == null || plan == null || plan.isEmpty()) return;
        final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
        new Thread(() -> {
            int ok = 0;
            ContentResolver cr = appCtx.getContentResolver();
            for (RenamePlanItem it : plan) {
                try {
                    ContentValues cv = new ContentValues();
                    cv.put(MediaStore.MediaColumns.DISPLAY_NAME, it.proposedName);
                    if (cr.update(it.uri, cv, null, null) > 0) {
                        ok++;
                    }
                } catch (Throwable ignored) {
                }
            }
            PhotosHooks.recordHit("batch_rename_applied");
            final int renamed = ok;
            activity.runOnUiThread(() -> Toast.makeText(activity,
                    PhotosI18n.t("Standardized " + renamed + " filenames cleanly!",
                            "Đã chuẩn hóa tên cho " + renamed + " ảnh thành công!"),
                    Toast.LENGTH_LONG).show());
        }, "PhotosX0R-BatchRename").start();
    }

    private static final class Api30WriteRequest {
        static boolean launch(Activity activity, List<Uri> uris) {
            try {
                PendingIntent pi = MediaStore.createWriteRequest(activity.getContentResolver(), uris);
                if (pi == null) return false;
                activity.startIntentSenderForResult(
                        pi.getIntentSender(),
                        REQ_MEDIA_WRITE_RENAME,
                        null, 0, 0, 0
                );
                return true;
            } catch (Throwable e) {
                PhotosLogger.warn("MediaStore.createWriteRequest failed", e);
                return false;
            }
        }
    }
}
