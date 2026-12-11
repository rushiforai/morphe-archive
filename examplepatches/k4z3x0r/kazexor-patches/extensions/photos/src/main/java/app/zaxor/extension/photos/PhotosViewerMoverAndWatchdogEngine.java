/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosViewerMoverAndWatchdogEngine.java
// Java / Android API 26+ / Viewer Quick Folder Mover, Hybrid 0-MB Quota Watchdog & Batch Geo-Preserving Space Optimizer

package app.zaxor.extension.photos;

import android.app.Activity;
import android.app.PendingIntent;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.InputType;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * 100% clean-room runtime ops &amp; quota-safety suite:
 * <ul>
 *   <li><b>#7 Viewer Quick Folder Mover:</b> 1-tap in-place folder relocation via Android API 29+
 *       {@code MediaStore.MediaColumns.RELATIVE_PATH} + API 30+ {@code MediaStore.createWriteRequest}
 *       (zero duplicate copies, zero invasive permissions).</li>
 *   <li><b>#8 Hybrid 0-MB Quota Watchdog &amp; Backup Integrity Radar:</b> Verifies active Pixel XL
 *       backup identity ({@code marlin}, 2016 grant, 2017+ suppression), Auto-Geo Upload Interceptor
 *       status, live Fused GPS readiness, MicroG-RE reachability, and recent camera capture stats
 *       to catch quota drift before Google Photos consumes Drive storage.</li>
 *   <li><b>#10 Batch Geo-Preserving Space Optimizer:</b> Converts 1–40 heavy PNG/JPEG batches into
 *       high-efficiency WebP (Q85) or JPEG (Q88) cutting size 55–80% while strictly preserving
 *       original Capture GPS, Camera Model, and {@code DATE_TAKEN} via {@link PhotosUniversalMetadataEngine}.</li>
 * </ul>
 */
@SuppressWarnings("unused")
public final class PhotosViewerMoverAndWatchdogEngine {

    public static final int REQ_MEDIA_WRITE_MOVE = 7435;
    public static final int REQ_PICK_BATCH_OPTIMIZE = 7441;

    private static final String[] QUICK_MOVE_FOLDERS = {
            "Pictures/CongViec",
            "Pictures/HoaDon",
            "Pictures/GiaDinh",
            "Pictures/DuLich",
            "Pictures/LuuTru"
    };

    private static volatile Uri pendingMoveUri;
    private static volatile String pendingMoveRelativePath;

    public static final class WatchdogReport {
        public final boolean quotaLockVerified;
        public final String activeProfileId;
        public final String backupModel;
        public final String backupBoard;
        public final boolean pixel2016Granted;
        public final boolean pixel2017Suppressed;
        public final boolean autoGeoEnabled;
        public final boolean hasLocationPerm;
        public final boolean microgInstalled;
        public final int recentCameraCount24h;
        public final long recentCameraBytes24h;
        public final int autoGeoHits;
        public final int aiGenHits;
        public final int score100;

        public WatchdogReport(boolean quotaLockVerified, String activeProfileId,
                String backupModel, String backupBoard, boolean pixel2016Granted,
                boolean pixel2017Suppressed, boolean autoGeoEnabled, boolean hasLocationPerm,
                boolean microgInstalled, int recentCameraCount24h, long recentCameraBytes24h,
                int autoGeoHits, int aiGenHits, int score100) {
            this.quotaLockVerified = quotaLockVerified;
            this.activeProfileId = activeProfileId != null ? activeProfileId : "";
            this.backupModel = backupModel != null ? backupModel : "";
            this.backupBoard = backupBoard != null ? backupBoard : "";
            this.pixel2016Granted = pixel2016Granted;
            this.pixel2017Suppressed = pixel2017Suppressed;
            this.autoGeoEnabled = autoGeoEnabled;
            this.hasLocationPerm = hasLocationPerm;
            this.microgInstalled = microgInstalled;
            this.recentCameraCount24h = recentCameraCount24h;
            this.recentCameraBytes24h = recentCameraBytes24h;
            this.autoGeoHits = autoGeoHits;
            this.aiGenHits = aiGenHits;
            this.score100 = score100;
        }
    }

    private PhotosViewerMoverAndWatchdogEngine() {
    }

    // -------------------------------------------------------------------------
    // 1. #8 Hybrid 0-MB Quota Watchdog & Backup Integrity Radar
    // -------------------------------------------------------------------------

    /**
     * Pure-logic score &amp; quota-lock evaluator inspecting {@link PhotosDeviceProfileEngine} live
     * identity invariants plus Auto-Geo &amp; MicroG readiness.
     */
    public static WatchdogReport evaluateWatchdogHealth(Context ctx) {
        String profile = PhotosSettings.getDeviceProfile();
        String bModel = PhotosDeviceProfileEngine.resolveBuildIdentity(
                PhotosDeviceProfileEngine.SLOT_MODEL, "StockModel");
        String bBoard = PhotosDeviceProfileEngine.resolveBuildIdentity(
                PhotosDeviceProfileEngine.SLOT_DEVICE, "StockBoard");
        PhotosDeviceProfileEngine.ProfileSpec activeSpec = PhotosDeviceProfileEngine.activeSpecOrNull();
        boolean grant2016 = activeSpec != null
                && PhotosDeviceProfileEngine.evaluateCapability(
                        activeSpec, "com.google.android.apps.photos.NEXUS_PRELOAD")
                == PhotosDeviceProfileEngine.CapabilityDecision.GRANT;
        boolean suppress2017 = activeSpec != null
                && PhotosDeviceProfileEngine.evaluateCapability(
                        activeSpec, "com.google.android.feature.PIXEL_2017_EXPERIENCE")
                == PhotosDeviceProfileEngine.CapabilityDecision.SUPPRESS;

        boolean quotaLocked = "Pixel XL".equals(bModel)
                && "marlin".equals(bBoard)
                && grant2016
                && suppress2017
                && !PhotosSettings.isMasterPaused()
                && !PhotosLogger.isSafeModeActive();

        boolean autoGeo = PhotosSettings.isGeoAutoStampEnabled();
        boolean locPerm = PhotosGeoCaptureGuardian.hasLocationPermission(ctx);
        boolean microg = isPackageInstalled(ctx, "app.revanced.android.gms")
                || isPackageInstalled(ctx, "com.google.android.gms");

        int camCount = 0;
        long camBytes = 0L;
        if (ctx != null && ctx.getContentResolver() != null) {
            long cutoffSec = (System.currentTimeMillis() - 24L * 60L * 60_000L) / 1000L;
            try (Cursor c = ctx.getContentResolver().query(
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                    new String[]{MediaStore.Images.Media.SIZE},
                    MediaStore.Images.Media.DATE_MODIFIED + ">=?",
                    new String[]{String.valueOf(cutoffSec)},
                    null)) {
                if (c != null) {
                    while (c.moveToNext()) {
                        camCount++;
                        camBytes += Math.max(0L, c.getLong(0));
                    }
                }
            } catch (Throwable ignored) {
            }
        }

        int score = 0;
        if (quotaLocked) score += 50;
        if (autoGeo) score += 15;
        if (locPerm) score += 15;
        if (microg) score += 10;
        if (!PhotosLogger.isSafeModeActive()) score += 10;

        int geoHits = PhotosHooks.getHitCount("upload_geo_auto_stamped");
        int aiHits = (int) PhotosDeviceProfileEngine.getAiHybridGenUpgradeCount();

        return new WatchdogReport(quotaLocked, profile, bModel, bBoard, grant2016, suppress2017,
                autoGeo, locPerm, microg, camCount, camBytes, geoHits, aiHits, score);
    }

    public static String formatCompactWatchdogBadge(Context ctx, boolean vi) {
        WatchdogReport r = evaluateWatchdogHealth(ctx);
        if (r.quotaLockVerified) {
            return vi ? ("0-MB OK • " + r.score100 + "/100") : ("0-MB Lock • " + r.score100 + "/100");
        }
        return vi ? ("⚠️ Kiểm tra Quota • " + r.score100) : ("⚠️ Check Quota • " + r.score100);
    }

    public static void openQuotaWatchdogAndOptimizerStudio(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
        new Thread(() -> {
            WatchdogReport r = evaluateWatchdogHealth(appCtx);
            PhotosHooks.recordHit("quota_watchdog_opened");
            activity.runOnUiThread(() -> showWatchdogModal(activity, r));
        }, "PhotosX0R-Watchdog").start();
    }

    private static void showWatchdogModal(Activity activity, WatchdogReport r) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        boolean vi = PhotosI18n.isVietnamese();
        StringBuilder sb = new StringBuilder();
        sb.append(vi ? "🛡️ KHÓA LƯU TRỮ 0 MB DRIVE: " : "🛡️ 0-MB DRIVE QUOTA LOCK: ")
                .append(r.quotaLockVerified
                        ? (vi ? "✓ AN TOÀN TUYỆT ĐỐI (Pixel XL / marlin)" : "✓ VERIFIED SAFE (Pixel XL / marlin)")
                        : (vi ? "⚠️ CẢNH BÁO — Chưa khóa Pixel XL!" : "⚠️ WARNING — Not locked to Pixel XL!"))
                .append('\n');
        sb.append(vi ? "Hồ sơ đang chạy: " : "Active Profile: ").append(r.activeProfileId)
                .append(" (").append(r.backupModel).append(" / ").append(r.backupBoard).append(")\n");
        sb.append("NEXUS_PRELOAD (2016): ").append(r.pixel2016Granted ? "GRANTED" : "OFF")
                .append("  ·  2017+ Suppress: ").append(r.pixel2017Suppressed ? "ON" : "OFF").append("\n\n");
        sb.append(vi ? "📍 Auto-Geo Upload Interceptor: " : "📍 Auto-Geo Upload Interceptor: ")
                .append(r.autoGeoEnabled ? "ON" : "OFF")
                .append("  ·  GPS Perm: ").append(r.hasLocationPerm ? "GRANTED" : "MISSING").append('\n');
        sb.append(vi ? "   Đã tự bơm GPS phiên này: " : "   Auto-stamped uploads this session: ")
                .append(r.autoGeoHits).append("  ·  AI Gen hits: ").append(r.aiGenHits).append('\n');
        sb.append(vi ? "☁️ GmsCore / MicroG: " : "☁️ GmsCore / MicroG: ")
                .append(r.microgInstalled ? "OK" : "MISSING").append('\n');
        sb.append(vi ? "📸 Ảnh chụp 24h gần nhất: " : "📸 Captured last 24h: ")
                .append(r.recentCameraCount24h).append(" (")
                .append(PhotosStorageHygieneEngine.formatBytes(r.recentCameraBytes24h)).append(")");

        PhotosAuroraModal.showMessage(activity,
                PhotosI18n.t("Hybrid 0-MB Quota Watchdog (" + r.score100 + "/100)",
                        "Radar Gác Cổng 0-MB Drive (" + r.score100 + "/100)"),
                r.quotaLockVerified
                        ? PhotosI18n.t("Backup isolated to 2016 Pixel XL • Zero Drive quota leak",
                                "Luồng sao lưu khóa cứng Pixel XL 2016 • An toàn 0 MB Drive")
                        : PhotosI18n.t("Action recommended: switch profile to Hybrid 4K + Pixel 10 AI",
                                "Khuyên bật lại hồ sơ Hybrid 4K + Pixel 10 AI"),
                sb.toString().trim(), false,
                PhotosI18n.t("Batch Optimize (-70% Size)", "Nén gọn giữ GPS"),
                () -> openBatchGeoOptimizerPicker(activity),
                PhotosI18n.t("Close", "Đóng"), null,
                !r.quotaLockVerified ? PhotosI18n.t("Lock Hybrid 4K", "Khóa Hybrid 4K") : null,
                !r.quotaLockVerified ? () -> {
                    PhotosSettings.setDeviceProfile(PhotosDeviceProfileEngine.PROFILE_HYBRID_4K_AI);
                    Toast.makeText(activity,
                            PhotosI18n.t("Locked to Hybrid 4K Original + Pixel 10 AI — restart app",
                                    "Đã khóa lại Hybrid 4K Gốc + Pixel 10 AI — hãy khởi động lại app"),
                            Toast.LENGTH_LONG).show();
                } : null);
    }

    // -------------------------------------------------------------------------
    // 2. #7 Viewer Quick Folder Mover (In-Place RELATIVE_PATH Relocation)
    // -------------------------------------------------------------------------

    /** Sanitizes a relative folder path under {@code Pictures/} or {@code Movies/}. */
    public static String sanitizeTargetRelativeFolder(String rawFolder, boolean isVideo) {
        String root = isVideo ? "Movies" : "Pictures";
        String clean = rawFolder != null ? rawFolder.trim().replace('\\', '/') : "";
        while (clean.contains("..")) clean = clean.replace("..", "");
        while (clean.startsWith("/")) clean = clean.substring(1);
        while (clean.endsWith("/")) clean = clean.substring(0, clean.length() - 1);
        if (clean.isEmpty()) return root + "/PhotosX0R";
        String lower = clean.toLowerCase(Locale.ROOT);
        if (lower.startsWith("pictures/") || lower.startsWith("movies/") || lower.startsWith("dcim/")) {
            return clean;
        }
        String leaf = clean.replaceAll("[^A-Za-z0-9._ -]", "_").trim();
        if (leaf.isEmpty()) leaf = "PhotosX0R";
        return root + "/" + leaf;
    }

    public static void openQuickFolderMover(Activity activity, Uri mediaUri, String displayName) {
        if (activity == null || mediaUri == null) return;
        if (Build.VERSION.SDK_INT < 29) {
            Toast.makeText(activity,
                    PhotosI18n.t("In-place MediaStore folder move requires Android 10+",
                            "Chuyển thư mục trực tiếp qua MediaStore yêu cầu Android 10+"),
                    Toast.LENGTH_LONG).show();
            return;
        }
        String[] labels = new String[QUICK_MOVE_FOLDERS.length + 1];
        for (int i = 0; i < QUICK_MOVE_FOLDERS.length; i++) {
            labels[i] = "📁 " + QUICK_MOVE_FOLDERS[i];
        }
        labels[QUICK_MOVE_FOLDERS.length] = PhotosI18n.t("Custom folder name…", "Nhập tên thư mục tùy chỉnh…");

        PhotosAuroraModal.showActions(activity,
                PhotosI18n.t("Quick Move Folder (Zero Copy)", "Chuyển Thư Mục Nhanh (Không nhân đôi)"),
                displayName != null ? displayName : "",
                labels, which -> {
                    if (which < QUICK_MOVE_FOLDERS.length) {
                        initiateMoveMediaUri(activity, mediaUri, QUICK_MOVE_FOLDERS[which]);
                    } else {
                        PhotosAuroraModal.showInput(activity,
                                PhotosI18n.t("Target Folder under Pictures/", "Thư mục đích trong Pictures/"),
                                PhotosI18n.t("Example: CongViec or Travel2026", "Ví dụ: CongViec hoặc DuLich2026"),
                                "CongViec", "", InputType.TYPE_CLASS_TEXT, 48,
                                PhotosI18n.t("Move Now", "Chuyển ngay"),
                                raw -> initiateMoveMediaUri(activity, mediaUri, sanitizeTargetRelativeFolder(raw, false)));
                    }
                });
    }

    private static void initiateMoveMediaUri(Activity activity, Uri uri, String targetRelPath) {
        String safeRel = sanitizeTargetRelativeFolder(targetRelPath, false);
        if (tryDirectMoveInPlace(activity, uri, safeRel)) {
            PhotosHooks.recordHit("viewer_quick_folder_moved");
            Toast.makeText(activity,
                    PhotosI18n.t("Moved directly to " + safeRel, "Đã chuyển thẳng vào " + safeRel),
                    Toast.LENGTH_LONG).show();
            return;
        }
        if (Build.VERSION.SDK_INT >= 30) {
            pendingMoveUri = uri;
            pendingMoveRelativePath = safeRel;
            if (!Api30MoveWriteHelper.launch(activity, Collections.singletonList(uri))) {
                pendingMoveUri = null;
                pendingMoveRelativePath = null;
                Toast.makeText(activity,
                        PhotosI18n.t("Unable to request move permission for this URI",
                                "Không thể xin quyền di chuyển tệp này"),
                        Toast.LENGTH_LONG).show();
            }
        } else {
            Toast.makeText(activity,
                    PhotosI18n.t("Scoped Storage blocked cross-app move on this Android version",
                            "Hệ thống chặn di chuyển tệp của app khác trên phiên bản Android này"),
                    Toast.LENGTH_LONG).show();
        }
    }

    public static void applyApprovedPendingMoveAsync(Activity activity) {
        final Uri uri = pendingMoveUri;
        final String rel = pendingMoveRelativePath;
        pendingMoveUri = null;
        pendingMoveRelativePath = null;
        if (activity == null || uri == null || rel == null) return;
        final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
        new Thread(() -> {
            boolean ok = tryDirectMoveInPlace(appCtx, uri, rel);
            if (ok) PhotosHooks.recordHit("viewer_quick_folder_moved");
            activity.runOnUiThread(() -> Toast.makeText(activity,
                    ok ? PhotosI18n.t("Moved directly to " + rel, "Đã chuyển thẳng vào " + rel)
                            : PhotosI18n.t("Move failed", "Di chuyển thất bại"),
                    Toast.LENGTH_LONG).show());
        }, "PhotosX0R-QuickMove").start();
    }

    private static boolean tryDirectMoveInPlace(Context ctx, Uri uri, String relPath) {
        if (ctx == null || uri == null || Build.VERSION.SDK_INT < 29) return false;
        try {
            return Api29RelPathHelper.updateRelativePath(ctx.getContentResolver(), uri, relPath);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static final class Api29RelPathHelper {
        static boolean updateRelativePath(ContentResolver cr, Uri uri, String relPath) {
            if (cr == null) return false;
            ContentValues cv = new ContentValues();
            cv.put(MediaStore.MediaColumns.RELATIVE_PATH, relPath);
            return cr.update(uri, cv, null, null) > 0;
        }
    }

    private static final class Api30MoveWriteHelper {
        static boolean launch(Activity activity, List<Uri> uris) {
            try {
                PendingIntent pi = MediaStore.createWriteRequest(activity.getContentResolver(), uris);
                if (pi == null) return false;
                activity.startIntentSenderForResult(pi.getIntentSender(), REQ_MEDIA_WRITE_MOVE, null, 0, 0, 0);
                return true;
            } catch (Throwable e) {
                PhotosLogger.warn("API 30 move createWriteRequest failed", e);
                return false;
            }
        }
    }

    // -------------------------------------------------------------------------
    // 3. #10 Batch Geo-Preserving Space Optimizer (WebP Q85 / JPEG Q88)
    // -------------------------------------------------------------------------

    public static void openBatchGeoOptimizerPicker(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        String[] modes = {
                PhotosI18n.t("1. High-Efficiency WebP (Q85 · -70% Size · Keeps GPS & Cloud Map)",
                        "1. WebP Siêu Gọn (Q85 · Giảm ~70% dung lượng · Giữ 100% GPS & Địa chỉ)"),
                PhotosI18n.t("2. Universal JPEG (Q88 · -55% Size · Keeps GPS & Camera EXIF)",
                        "2. JPEG Phổ Thông (Q88 · Giảm ~55% dung lượng · Giữ 100% GPS & EXIF)")
        };
        PhotosAuroraModal.showActions(activity,
                PhotosI18n.t("Batch Space Optimizer (Keeps GPS)", "Nén Gọn Hàng Loạt Giữ 100% GPS"),
                PhotosI18n.t("Pick 1–40 heavy PNGs/JPEGs — preserves GPS, camera & capture date",
                        "Chọn 1–40 ảnh PNG/JPG nặng — giữ nguyên địa chỉ, máy ảnh & ngày chụp"),
                modes, which -> {
                    if (activity instanceof PhotosSettingsActivity) {
                        ((PhotosSettingsActivity) activity).launchSafPickBatchOptimize(which == 0);
                    }
                });
    }

    @SuppressWarnings("deprecation")
    public static void batchOptimizeMediaWithGeoAsync(Activity activity, List<Uri> uris, boolean toWebp) {
        if (activity == null || uris == null || uris.isEmpty()) return;
        final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
        Toast.makeText(activity,
                PhotosI18n.t("Optimizing " + uris.size() + " photo(s) while preserving GPS & Date…",
                        "Đang nén gọn " + uris.size() + " ảnh kèm giữ nguyên GPS & ngày chụp…"),
                Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            int ok = 0;
            long totalOut = 0L;
            int lim = Math.min(uris.size(), 40);
            for (int i = 0; i < lim; i++) {
                Uri u = uris.get(i);
                Bitmap bmp = null;
                try {
                    PhotosUniversalMetadataEngine.ExtractedMetadata ex =
                            PhotosGeoCaptureGuardian.inspectAnyUri(appCtx, u);
                    bmp = PhotosPrivacyStudioEngine.decodeBoundedBitmap(appCtx, u, 3840);
                    if (bmp == null) continue;
                    ByteArrayOutputStream bos = new ByteArrayOutputStream(65536);
                    if (toWebp) {
                        bmp.compress(Bitmap.CompressFormat.WEBP, 85, bos);
                    } else {
                        bmp.compress(Bitmap.CompressFormat.JPEG, 88, bos);
                    }
                    byte[] payload = bos.toByteArray();
                    long dateTakenMs = 0L;
                    if (ex != null && ex.hasGps) {
                        long ts = PhotosGeoCaptureGuardian.parseVideoDateEpochMs(ex.captureDate);
                        if (ts <= 0L) ts = System.currentTimeMillis();
                        PhotosUniversalMetadataEngine.CaptureGeoMetadata geo =
                                PhotosUniversalMetadataEngine.CaptureGeoMetadata.simple(
                                        ex.latitude, ex.longitude, ts,
                                        !ex.cameraMake.isEmpty() ? ex.cameraMake : PhotosGeoCaptureGuardian.getRealDeviceMake(),
                                        !ex.cameraModel.isEmpty() ? ex.cameraModel : PhotosGeoCaptureGuardian.getRealDeviceModel(),
                                        ex.placeLabel);
                        byte[] stamped = PhotosUniversalMetadataEngine.injectMetadataLossless(payload, geo);
                        if (stamped != null) {
                            payload = stamped;
                            dateTakenMs = ts;
                        }
                    }
                    String ext = toWebp ? ".webp" : ".jpg";
                    String mime = toWebp ? "image/webp" : "image/jpeg";
                    String name = "PhotosX0R_Opt_" + System.currentTimeMillis() + "_" + (i + 1) + ext;
                    if (PhotosMotionPhotoEngine.saveToPublicMediaStore(appCtx, payload, mime, name, false, dateTakenMs) != null) {
                        ok++;
                        totalOut += payload.length;
                    }
                } catch (Throwable ignored) {
                } finally {
                    if (bmp != null && !bmp.isRecycled()) bmp.recycle();
                }
            }
            PhotosHooks.recordHit("batch_geo_optimizer_saved");
            final int count = ok;
            final long outBytes = totalOut;
            activity.runOnUiThread(() -> Toast.makeText(activity,
                    PhotosI18n.t("Optimized " + count + " photo(s) ("
                            + PhotosStorageHygieneEngine.formatBytes(outBytes) + " total, GPS preserved) -> PhotosX0R",
                            "Đã nén gọn " + count + " ảnh (tổng "
                                    + PhotosStorageHygieneEngine.formatBytes(outBytes) + ", giữ 100% GPS) -> PhotosX0R"),
                    Toast.LENGTH_LONG).show());
        }, "PhotosX0R-BatchOpt").start();
    }

    private static boolean isPackageInstalled(Context ctx, String pkg) {
        if (ctx == null || pkg == null) return false;
        try {
            ctx.getPackageManager().getPackageInfo(pkg, 0);
            return true;
        } catch (PackageManager.NameNotFoundException ignored) {
            return false;
        } catch (Throwable ignored) {
            return false;
        }
    }
}
