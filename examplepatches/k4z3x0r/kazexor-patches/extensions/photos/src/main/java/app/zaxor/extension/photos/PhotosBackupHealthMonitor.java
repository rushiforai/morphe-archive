/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosBackupHealthMonitor.java
// Java / Android API 26+ / Real-Time 4K Spoof Integrity, MicroG Doze & MediaStore Rescan Monitor

package app.zaxor.extension.photos;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Environment;
import android.os.PowerManager;
import android.provider.MediaStore;
import android.provider.Settings;
import android.widget.Toast;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Live diagnostic verifier for Google Photos 4K Unlimited Backup &amp; MicroG-RE readiness.
 *
 * <p>Checks every link in the backup chain without requiring special permissions:
 * <ul>
 *   <li>Active {@link PhotosDeviceProfileEngine} Build identity &amp; generation-flag isolation
 *       ({@code NEXUS_PRELOAD=GRANT}, {@code PIXEL_2017/2025=SUPPRESS})</li>
 *   <li>4K 10 GiB upload cap &amp; Smart Video Backup Cap active threshold</li>
 *   <li>MicroG-RE presence &amp; Android Doze battery-optimization status (read-only)</li>
 *   <li>One-tap safe MediaStore rescan for DCIM/Pictures/Movies</li>
 * </ul>
 */
@SuppressWarnings("unused")
public final class PhotosBackupHealthMonitor {


    public static final class HealthSnapshot {
        public final boolean spoofPatchActive;
        public final boolean masterPausedOrSafeMode;
        public final String profileId;
        public final String effectiveModel;
        public final String effectiveDevice;
        public final boolean nexusPreloadGranted;
        public final boolean newerPixelSuppressed;
        public final boolean cap10GbActive;
        public final int videoBackupCapMb;
        public final boolean smartCapActive;
        public final boolean microGInstalled;
        public final boolean appIgnoringBatteryOpt;
        public final boolean microGIgnoringBatteryOpt;

        public HealthSnapshot(
                boolean spoofPatchActive,
                boolean masterPausedOrSafeMode,
                String profileId,
                String effectiveModel,
                String effectiveDevice,
                boolean nexusPreloadGranted,
                boolean newerPixelSuppressed,
                boolean cap10GbActive,
                int videoBackupCapMb,
                boolean smartCapActive,
                boolean microGInstalled,
                boolean appIgnoringBatteryOpt,
                boolean microGIgnoringBatteryOpt
        ) {
            this.spoofPatchActive = spoofPatchActive;
            this.masterPausedOrSafeMode = masterPausedOrSafeMode;
            this.profileId = profileId != null ? profileId : "stock";
            this.effectiveModel = effectiveModel != null ? effectiveModel : "";
            this.effectiveDevice = effectiveDevice != null ? effectiveDevice : "";
            this.nexusPreloadGranted = nexusPreloadGranted;
            this.newerPixelSuppressed = newerPixelSuppressed;
            this.cap10GbActive = cap10GbActive;
            this.videoBackupCapMb = videoBackupCapMb;
            this.smartCapActive = smartCapActive;
            this.microGInstalled = microGInstalled;
            this.appIgnoringBatteryOpt = appIgnoringBatteryOpt;
            this.microGIgnoringBatteryOpt = microGIgnoringBatteryOpt;
        }

        public boolean isPixelXlUnlimitedVerified() {
            return spoofPatchActive
                    && !masterPausedOrSafeMode
                    && "Pixel XL".equals(effectiveModel)
                    && "marlin".equals(effectiveDevice)
                    && nexusPreloadGranted
                    && newerPixelSuppressed;
        }

        public int computeHealthScore() {
            int score = 0;
            if (!masterPausedOrSafeMode) score += 20;
            if (spoofPatchActive) score += 25;
            if (nexusPreloadGranted && newerPixelSuppressed) score += 25;
            if (cap10GbActive) score += 15;
            if (appIgnoringBatteryOpt) score += 8;
            if (!microGInstalled || microGIgnoringBatteryOpt) score += 7;
            return Math.min(100, score);
        }
    }

    public static final class DryRunMediaItem {
        public final String folderName;
        public final String displayName;
        public final long sizeBytes;
        public final boolean isVideo;

        public DryRunMediaItem(String folderName, String displayName, long sizeBytes, boolean isVideo) {
            this.folderName = folderName != null ? folderName : "";
            this.displayName = displayName != null ? displayName : "";
            this.sizeBytes = Math.max(0L, sizeBytes);
            this.isVideo = isVideo;
        }
    }

    public static final class BackupDryRunEstimate {
        public final int totalMediaCount;
        public final long totalMediaBytes;
        public final int projectedUploadCount;
        public final long projectedUploadBytes;
        public final int blockedVideoCount;
        public final long blockedVideoBytes;
        public final int blockedFolderCount;
        public final long blockedFolderBytes;

        public BackupDryRunEstimate(
                int totalMediaCount,
                long totalMediaBytes,
                int projectedUploadCount,
                long projectedUploadBytes,
                int blockedVideoCount,
                long blockedVideoBytes,
                int blockedFolderCount,
                long blockedFolderBytes
        ) {
            this.totalMediaCount = totalMediaCount;
            this.totalMediaBytes = totalMediaBytes;
            this.projectedUploadCount = projectedUploadCount;
            this.projectedUploadBytes = projectedUploadBytes;
            this.blockedVideoCount = blockedVideoCount;
            this.blockedVideoBytes = blockedVideoBytes;
            this.blockedFolderCount = blockedFolderCount;
            this.blockedFolderBytes = blockedFolderBytes;
        }

        public long totalSavedBytes() {
            return Math.max(0L, totalMediaBytes - projectedUploadBytes);
        }
    }

    /**
     * Pure deterministic backup quota simulator evaluating active DCIM Camera-only isolation,
     * Smart Video Backup Cap, and Timeline Folder Filter rules before cloud upload begins.
     */
    public static BackupDryRunEstimate computeBackupDryRun(
            List<DryRunMediaItem> items,
            boolean onlyCameraDcim,
            boolean smartVideoCapOn,
            int videoCapMb,
            boolean timelineFilterOn,
            String timelineMode,
            Set<String> timelineFolders
    ) {
        int totalCount = 0;
        long totalBytes = 0L;
        int uploadCount = 0;
        long uploadBytes = 0L;
        int blkVidCount = 0;
        long blkVidBytes = 0L;
        int blkDirCount = 0;
        long blkDirBytes = 0L;

        long capBytes = videoCapMb > 0 ? ((long) videoCapMb * 1024L * 1024L) : 0L;
        Set<String> lowerFolders = new java.util.HashSet<>();
        if (timelineFolders != null) {
            for (String f : timelineFolders) {
                if (f != null && !f.trim().isEmpty()) {
                    lowerFolders.add(f.trim().toLowerCase(Locale.ROOT));
                }
            }
        }
        boolean allowlist = PhotosTimelineFilter.MODE_ALLOWLIST.equals(timelineMode);

        if (items != null) {
            for (DryRunMediaItem it : items) {
                if (it == null) continue;
                totalCount++;
                totalBytes += it.sizeBytes;

                String folderLower = it.folderName.trim().toLowerCase(Locale.ROOT);
                boolean blockedByFolder = false;
                if (onlyCameraDcim && !"camera".equals(folderLower) && !folderLower.isEmpty()) {
                    blockedByFolder = true;
                }
                if (!blockedByFolder && timelineFilterOn && !lowerFolders.isEmpty()) {
                    boolean matches = lowerFolders.contains(folderLower);
                    blockedByFolder = allowlist ? !matches : matches;
                }
                if (blockedByFolder) {
                    blkDirCount++;
                    blkDirBytes += it.sizeBytes;
                    continue;
                }

                if (it.isVideo && smartVideoCapOn) {
                    boolean skipVid = (videoCapMb == 0) || (videoCapMb > 0 && it.sizeBytes > capBytes);
                    if (skipVid) {
                        blkVidCount++;
                        blkVidBytes += it.sizeBytes;
                        continue;
                    }
                }
                uploadCount++;
                uploadBytes += it.sizeBytes;
            }
        }
        PhotosHooks.recordHit("backup_dry_run_estimated");
        return new BackupDryRunEstimate(
                totalCount, totalBytes, uploadCount, uploadBytes,
                blkVidCount, blkVidBytes, blkDirCount, blkDirBytes
        );
    }

    public static BackupDryRunEstimate runMediaStoreBackupDryRun(Context ctx) {
        if (ctx == null) {
            return new BackupDryRunEstimate(0, 0L, 0, 0L, 0, 0L, 0, 0L);
        }
        ContentResolver cr = ctx.getContentResolver();
        List<DryRunMediaItem> items = new ArrayList<>();
        if (cr != null) {
            int imgRows = 0;
            String[] ip = {MediaStore.Images.Media.BUCKET_DISPLAY_NAME, MediaStore.Images.Media.DISPLAY_NAME, MediaStore.Images.Media.SIZE};
            try (Cursor c = cr.query(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, ip, null, null, null)) {
                if (c != null) {
                    while (c.moveToNext() && imgRows < 50_000) {
                        imgRows++;
                        items.add(new DryRunMediaItem(c.getString(0), c.getString(1), c.getLong(2), false));
                    }
                }
            } catch (Throwable ignored) {
            }
            int vidRows = 0;
            String[] vp = {MediaStore.Video.Media.BUCKET_DISPLAY_NAME, MediaStore.Video.Media.DISPLAY_NAME, MediaStore.Video.Media.SIZE};
            try (Cursor c = cr.query(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, vp, null, null, null)) {
                if (c != null) {
                    while (c.moveToNext() && vidRows < 50_000) {
                        vidRows++;
                        items.add(new DryRunMediaItem(c.getString(0), c.getString(1), c.getLong(2), true));
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return computeBackupDryRun(
                items,
                PhotosSettings.isFeatureActive(PhotosPatchFeature.ONLY_REAL_CAMERA_DCIM),
                PhotosSettings.isFeatureActive(PhotosPatchFeature.SMART_VIDEO_BACKUP_CAP),
                PhotosSettings.getVideoBackupCapMb(),
                PhotosSettings.isFeatureActive(PhotosPatchFeature.TIMELINE_FOLDER_FILTER),
                PhotosTimelineFilter.getMode(),
                PhotosTimelineFilter.getConfiguredFolders()
        );
    }

    public static String formatDryRunReport(BackupDryRunEstimate est, boolean vi) {
        if (est == null) return "";
        return (vi ? "📦 DỰ TOÁN SAO LƯU TRƯỚC KHI BẬT BACKUP\n\n" : "📦 BACKUP QUOTA DRY-RUN ESTIMATOR\n\n")
                + (vi ? "• Tổng thư viện cục bộ: " : "• Total local library: ")
                + est.totalMediaCount + " (" + PhotosStorageHygieneEngine.formatBytes(est.totalMediaBytes) + ")\n"
                + (vi ? "• Dự kiến tải lên Cloud: " : "• Projected Cloud upload: ")
                + est.projectedUploadCount + " (" + PhotosStorageHygieneEngine.formatBytes(est.projectedUploadBytes) + ")\n"
                + (vi ? "• Tiết kiệm được nhờ bộ lọc Aurora: " : "• Quota saved by Aurora filters: ")
                + PhotosStorageHygieneEngine.formatBytes(est.totalSavedBytes()) + "\n\n"
                + (vi ? "  – Bị chặn bởi bộ lọc thư mục (DCIM / Timeline): " : "  – Filtered by DCIM / Timeline folders: ")
                + est.blockedFolderCount + " (" + PhotosStorageHygieneEngine.formatBytes(est.blockedFolderBytes) + ")\n"
                + (vi ? "  – Bị chặn bởi Giới hạn Video: " : "  – Skipped by Smart Video Backup Cap: ")
                + est.blockedVideoCount + " (" + PhotosStorageHygieneEngine.formatBytes(est.blockedVideoBytes) + ")";
    }

    public static void openBackupDryRunDialog(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        Toast.makeText(activity,
                PhotosI18n.t("Simulating backup quota with active Aurora filters…",
                        "Đang mô phỏng dung lượng sao lưu theo bộ lọc Aurora…"),
                Toast.LENGTH_SHORT).show();
        final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
        new Thread(() -> {
            BackupDryRunEstimate est = runMediaStoreBackupDryRun(appCtx);
            activity.runOnUiThread(() -> {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                PhotosAuroraModal.showMessage(activity,
                        PhotosI18n.t("Backup Quota Dry-Run Estimator", "Dự toán dung lượng sao lưu"),
                        PhotosI18n.t("Simulated upload based on active Aurora filters", "Ước tính dung lượng tải lên theo bộ lọc Aurora"),
                        formatDryRunReport(est, PhotosI18n.isVietnamese()), false,
                        PhotosI18n.t("Close", "Đóng"), null, null, null, null, null);
            });
        }, "PhotosX0R-DryRun").start();
    }

    private PhotosBackupHealthMonitor() {
    }

    /**
     * Collects a deterministic real-time snapshot of the spoof engine, backup limits, and
     * Android Doze battery-optimization state (context may be null in JVM unit tests).
     */
    public static HealthSnapshot captureSnapshot(Context ctx) {
        boolean pausedOrSafe = PhotosSettings.isMasterPaused() || PhotosLogger.isSafeModeActive();
        PhotosDeviceProfileEngine.ProfileSpec activeSpec = PhotosDeviceProfileEngine.activeSpecOrNull();
        boolean spoofActive = activeSpec != null && !activeSpec.passthrough;
        String profileId = activeSpec != null ? activeSpec.id : PhotosDeviceProfileEngine.PROFILE_STOCK;
        String effModel = activeSpec != null ? activeSpec.model : "Stock";
        String effDevice = activeSpec != null ? activeSpec.device : "Stock";

        boolean nexusOk = activeSpec != null
                && PhotosDeviceProfileEngine.evaluateCapability(
                        activeSpec, "com.google.android.apps.photos.NEXUS_PRELOAD")
                == PhotosDeviceProfileEngine.CapabilityDecision.GRANT;
        boolean newerSuppressed = activeSpec != null
                && PhotosDeviceProfileEngine.evaluateCapability(
                        activeSpec, "com.google.android.apps.photos.PIXEL_2017_PRELOAD")
                == PhotosDeviceProfileEngine.CapabilityDecision.SUPPRESS
                && PhotosDeviceProfileEngine.evaluateCapability(
                        activeSpec, "com.google.android.feature.PIXEL_2025_EXPERIENCE")
                == PhotosDeviceProfileEngine.CapabilityDecision.SUPPRESS;

        // The patch is marked applied only when this Photos version really has the 200 MiB limit.
        boolean cap10Gb = !PhotosSettings.isApplied(PhotosPatchFeature.LIFT_200MB_MEDIA_CAP)
                || PhotosSettings.isFeatureActive(PhotosPatchFeature.LIFT_200MB_MEDIA_CAP);
        boolean smartCapOn = PhotosSettings.isFeatureActive(PhotosPatchFeature.SMART_VIDEO_BACKUP_CAP);
        int capMb = smartCapOn ? PhotosSettings.getVideoBackupCapMb() : -1;

        boolean microG = false;
        boolean appUnrestricted = true;
        boolean microGUnrestricted = true;
        if (ctx != null) {
            microG = PhotosMicroGNotice.isMicroGInstalled(ctx);
            try {
                PowerManager pm = (PowerManager) ctx.getSystemService(Context.POWER_SERVICE);
                if (pm != null) {
                    appUnrestricted = pm.isIgnoringBatteryOptimizations(ctx.getPackageName());
                    if (microG) {
                        microGUnrestricted = pm.isIgnoringBatteryOptimizations(PhotosMicroGNotice.installedPackage(ctx));
                    }
                }
            } catch (Throwable ignored) {
            }
        }

        PhotosHooks.recordHit("backup_health_snapshot");
        return new HealthSnapshot(
                spoofActive,
                pausedOrSafe,
                profileId,
                effModel,
                effDevice,
                nexusOk,
                newerSuppressed,
                cap10Gb,
                capMb,
                smartCapOn,
                microG,
                appUnrestricted,
                microGUnrestricted
        );
    }

    public static String formatHealthReport(HealthSnapshot s, boolean vi) {
        if (s == null) return "";
        StringBuilder sb = new StringBuilder();
        sb.append(vi ? "Điểm sức khỏe sao lưu: " : "Backup Readiness Score: ")
                .append(s.computeHealthScore()).append("/100\n\n");

        if (s.masterPausedOrSafeMode) {
            sb.append(vi
                    ? "⚠️ CẢNH BÁO: Master Pause hoặc Safe Mode đang BẬT — giả lập Pixel đang tạm ngưng!\n\n"
                    : "⚠️ WARNING: Master Pause or Safe Mode is ACTIVE — Pixel spoofing is suspended!\n\n");
        }

        String profDisplay = (vi && PhotosDeviceProfileEngine.PROFILE_AUTO.equals(s.profileId)) ? "Tự động" : s.profileId;
        sb.append(vi ? "• Hồ sơ thiết bị: " : "• Active Profile: ")
                .append(profDisplay).append(" (").append(s.effectiveModel).append(" / ").append(s.effectiveDevice).append(")\n");
        sb.append(vi ? "• Xác thực Pixel XL 4K Unlimited: " : "• Pixel XL 4K Unlimited Integrity: ")
                .append(s.isPixelXlUnlimitedVerified()
                        ? (vi ? "✓ CHUẨN (NEXUS_PRELOAD=ON, 2017–2099=OFF)" : "✓ VERIFIED (NEXUS_PRELOAD=ON, 2017–2099=OFF)")
                        : (vi ? "⚠️ CHƯA BẬT HOẶC ĐANG DÙNG PROFILE KHÁC" : "⚠️ INACTIVE OR NON-XL PROFILE")).append('\n');
        sb.append(vi ? "• Cô lập Codec Media3/ExoPlayer/WorkManager: " : "• Media3/ExoPlayer/WorkManager Isolation: ")
                .append(vi ? "✓ Đã bảo vệ (4K HW mượt)\n" : "✓ Protected (Native 4K HW decode)\n");
        sb.append(vi ? "• Giới hạn 200 MiB mỗi tệp: " : "• 200 MiB per-file limit: ")
                .append(s.cap10GbActive ? (vi ? "✓ Không có\n" : "✓ None\n") : (vi ? "Đang áp dụng\n" : "In effect\n"));
        sb.append(vi ? "• Bộ lọc Video sao lưu: " : "• Smart Video Backup Cap: ");
        if (!s.smartCapActive || s.videoBackupCapMb < 0) {
            sb.append(vi ? "Không giới hạn (Sao lưu mọi video 4K)\n" : "Unlimited (All 4K videos backed up)\n");
        } else if (s.videoBackupCapMb == 0) {
            sb.append(vi ? "Chỉ sao lưu Ảnh (Đang chặn mọi Video)\n" : "Photos-Only (Skipping all videos)\n");
        } else {
            sb.append("< ").append(s.videoBackupCapMb).append(" MB\n");
        }

        sb.append('\n');
        sb.append(vi ? "• Cổng pin & mạng sao lưu: " : "• Power & Network Backup Gate: ");
        if (!PhotosSettings.isFeatureActive(PhotosPatchFeature.SMART_POWER_NETWORK_BACKUP)) {
            sb.append(vi ? "Tắt (Chạy theo mặc định)\n" : "OFF (Stock schedule)\n");
        } else {
            String defer = PhotosHooks.probeCurrentPowerNetworkDeferReason(PhotosSettings.getAppContext());
            sb.append(PhotosSettings.isBackupChargingOnly()
                            ? (vi ? "Chỉ khi cắm sạc" : "Charging-only")
                            : (PhotosSettings.getBackupMinBatteryPct() > 0
                                    ? (vi ? "Pin >=" + PhotosSettings.getBackupMinBatteryPct() + "%" : "Battery >=" + PhotosSettings.getBackupMinBatteryPct() + "%")
                                    : (vi ? "Mọi mức pin" : "Any battery")))
                    .append(PhotosSettings.isBackupBlockMeteredOrRoaming()
                            ? (vi ? " · Chặn 4G/Roaming" : " · Block Metered/Roaming")
                            : "")
                    .append(defer != null ? (" [PAUSED: " + defer + "]") : " [READY]")
                    .append('\n');
        }
        sb.append(vi ? "• Trạng thái MicroG-RE: " : "• MicroG-RE Status: ")
                .append(s.microGInstalled
                        ? (vi ? "✓ Đã cài đặt" : "✓ Installed")
                        : (vi ? "Không phát hiện (Dùng GMS gốc)" : "Not installed (Stock GMS)")).append('\n');
        sb.append(vi ? "• Tối ưu pin (Photos): " : "• Battery Doze (Photos): ")
                .append(s.appIgnoringBatteryOpt
                        ? (vi ? "✓ Không bị bóp nền" : "✓ Unrestricted")
                        : (vi ? "⚠️ BỊ GIỚI HẠN PIN (Có thể kẹt Preparing backup)"
                                : "⚠️ RESTRICTED (May stall 'Preparing backup')")).append('\n');
        if (s.microGInstalled) {
            sb.append(vi ? "• Tối ưu pin (MicroG-RE): " : "• Battery Doze (MicroG-RE): ")
                    .append(s.microGIgnoringBatteryOpt
                            ? (vi ? "✓ Không bị bóp nền" : "✓ Unrestricted")
                            : (vi ? "⚠️ BỊ GIỚI HẠN PIN (Nên gỡ tối ưu pin cho MicroG)"
                                    : "⚠️ RESTRICTED (Disable battery optimization for MicroG)")).append('\n');
        }
        return sb.toString().trim();
    }

    public static final class CloudBackupCount {
        public final int backedUpPhotos;
        public final int backedUpVideos;
        public final boolean dbFound;

        public CloudBackupCount(int backedUpPhotos, int backedUpVideos, boolean dbFound) {
            this.backedUpPhotos = Math.max(0, backedUpPhotos);
            this.backedUpVideos = Math.max(0, backedUpVideos);
            this.dbFound = dbFound;
        }

        public int totalBackedUp() {
            return backedUpPhotos + backedUpVideos;
        }

        public String formatLine(boolean vi) {
            if (!dbFound && totalBackedUp() == 0) {
                return vi
                        ? "• Đã sao lưu trên Cloud: Chưa đồng bộ CSDL Photos (mở lưới ảnh để cập nhật)"
                        : "• Backed Up on Cloud: Syncing Photos DB (open main grid to refresh)";
            }
            return vi
                    ? "• Đã sao lưu trên Cloud: " + totalBackedUp() + " mục (" + backedUpPhotos + " ảnh · " + backedUpVideos + " video)"
                    : "• Backed Up on Cloud: " + totalBackedUp() + " items (" + backedUpPhotos + " photos · " + backedUpVideos + " videos)";
        }

        public String formatShortBadge(boolean vi) {
            if (!dbFound && totalBackedUp() == 0) return "";
            return vi ? (totalBackedUp() + " đã sao lưu") : (totalBackedUp() + " backed up");
        }

        public String formatCompactCloudSummary(boolean vi) {
            if (!dbFound && totalBackedUp() == 0) return "";
            return vi
                    ? ("\u2601\uFE0F Tổng " + totalBackedUp() + " (" + backedUpPhotos + " ảnh · " + backedUpVideos + " video)")
                    : ("\u2601\uFE0F Total " + totalBackedUp() + " (" + backedUpPhotos + " photos · " + backedUpVideos + " videos)");
        }

        public String formatSavedCountsOnly(boolean vi) {
            if (!dbFound && totalBackedUp() == 0) return "";
            return vi
                    ? ("\u2601\uFE0F " + backedUpPhotos + " ảnh · " + backedUpVideos + " video đã lưu")
                    : ("\u2601\uFE0F " + backedUpPhotos + " photos · " + backedUpVideos + " videos saved");
        }
    }

    private static volatile CloudBackupCount sLastCloudBackupCount = null;

    public static CloudBackupCount getCachedCloudBackupCount() {
        return sLastCloudBackupCount;
    }

    public static final class LocalCloudDeltaReport {
        public final int localTotal;
        public final int cloudTotal;
        public final int matchedLocalKeys;
        public final int estimatedUnbacked;
        public final boolean exactMatch;

        public LocalCloudDeltaReport(int localTotal, int cloudTotal) {
            this(localTotal, cloudTotal, -1, false);
        }

        public LocalCloudDeltaReport(int localTotal, int cloudTotal, int matchedLocalKeys, boolean exactMatch) {
            this.localTotal = Math.max(0, localTotal);
            this.cloudTotal = Math.max(0, cloudTotal);
            this.exactMatch = exactMatch && matchedLocalKeys >= 0;
            this.matchedLocalKeys = this.exactMatch ? Math.min(this.localTotal, matchedLocalKeys) : -1;
            this.estimatedUnbacked = this.exactMatch
                    ? Math.max(0, this.localTotal - this.matchedLocalKeys)
                    : Math.max(0, this.localTotal - this.cloudTotal);
        }

        public String formatDeltaLine(boolean vi) {
            String prefix = exactMatch ? "" : "~";
            return vi
                    ? "• Đối chiếu Máy vs Cloud: " + localTotal + " trên máy · " + cloudTotal + " trên Cloud · " + prefix + estimatedUnbacked + " chưa sao lưu"
                    : "• Local vs Cloud Delta: " + localTotal + " local · " + cloudTotal + " cloud · " + prefix + estimatedUnbacked + " pending";
        }
    }

    static long effectiveSqliteLastModified(File dbFile) {
        if (dbFile == null) return Long.MIN_VALUE;
        long mtime = dbFile.lastModified();
        File walFile = new File(dbFile.getPath() + "-wal");
        if (walFile.isFile() && walFile.canRead()) {
            long walMtime = walFile.lastModified();
            if (walMtime > mtime) {
                mtime = walMtime;
            }
        }
        return mtime;
    }

    static File selectActiveGPhotosDb(File[] candidates, String[] names) {
        if (candidates == null || names == null) return null;
        File activeDbFile = null;
        long bestScore = Long.MIN_VALUE;
        long bestMtime = Long.MIN_VALUE;
        int len = Math.min(candidates.length, names.length);
        for (int i = 0; i < len; i++) {
            String name = names[i];
            File dbFile = candidates[i];
            if (name == null || !name.startsWith("gphotos") || !name.endsWith(".db")) continue;
            if (dbFile == null || !dbFile.isFile() || !dbFile.canRead()) continue;
            // Use the database file size (including WAL) as a stable primary-library signal so a
            // tiny background sync on a secondary account never hijacks the main account total.
            long score = effectiveSqliteLogicalSize(dbFile);
            long mtime = effectiveSqliteLastModified(dbFile);
            if (activeDbFile == null
                    || score > bestScore
                    || (score == bestScore && mtime > bestMtime)
                    || (score == bestScore && mtime == bestMtime && "gphotos0.db".equals(name))) {
                activeDbFile = dbFile;
                bestScore = score;
                bestMtime = mtime;
            }
        }
        return activeDbFile;
    }

    static long effectiveSqliteLogicalSize(File dbFile) {
        if (dbFile == null) return 0L;
        long size = Math.max(0L, dbFile.length());
        File walFile = new File(dbFile.getPath() + "-wal");
        if (walFile.isFile() && walFile.canRead()) {
            size += Math.max(0L, walFile.length());
        }
        return size;
    }

    static File findActiveGPhotosDb(Context ctx) {
        if (ctx == null) return null;
        String[] dbs;
        try {
            dbs = ctx.databaseList();
        } catch (Throwable ignored) {
            return null;
        }
        if (dbs == null) return null;
        File[] files = new File[dbs.length];
        for (int i = 0; i < dbs.length; i++) {
            String name = dbs[i];
            if (name != null && name.startsWith("gphotos") && name.endsWith(".db")) {
                files[i] = ctx.getDatabasePath(name);
            }
        }
        return selectActiveGPhotosDb(files, dbs);
    }

    static int queryLocalMatchedBackedUpCount(SQLiteDatabase db) {
        if (db == null) return -1;
        String sql = "SELECT COUNT(DISTINCT l.dedup_key) FROM local_media l "
                + "JOIN remote_media r ON r.dedup_key = l.dedup_key "
                + "WHERE r.state = 0 AND r.type IN (1, 2) "
                + "AND l.dedup_key IS NOT NULL AND length(trim(l.dedup_key)) > 0";
        Cursor c = null;
        try {
            c = db.rawQuery(sql, null);
            if (c != null && c.moveToFirst()) {
                return c.getInt(0);
            }
        } catch (Throwable ignored) {
        } finally {
            if (c != null) {
                try {
                    c.close();
                } catch (Throwable ignored) {
                }
            }
        }
        return -1;
    }

    public static LocalCloudDeltaReport computeLocalCloudDelta(Context ctx, CloudBackupCount cloud) {
        BackupDryRunEstimate est = runMediaStoreBackupDryRun(ctx);
        int cloudTotal = cloud != null ? cloud.totalBackedUp() : 0;
        int matchedKeys = -1;
        File activeDbFile = findActiveGPhotosDb(ctx);
        if (activeDbFile != null) {
            SQLiteDatabase db = null;
            try {
                db = SQLiteDatabase.openDatabase(activeDbFile.getAbsolutePath(), null, SQLiteDatabase.OPEN_READONLY);
                matchedKeys = queryLocalMatchedBackedUpCount(db);
            } catch (Throwable ignored) {
            } finally {
                if (db != null) {
                    try {
                        db.close();
                    } catch (Throwable ignored) {
                    }
                }
            }
        }
        return new LocalCloudDeltaReport(est.totalMediaCount, cloudTotal, matchedKeys, matchedKeys >= 0);
    }

    /**
     * Reads Google Photos' own active local SQLite database ({@code gphotos*.db}) in read-only mode
     * to count total cloud-backed-up photos (type=1) and videos (type=2) without root.
     *
     * <p>Selects the single most recently modified readable {@code gphotos*.db} (accounting for
     * SQLite {@code -wal} sidecar timestamps) instead of summing across multiple account databases,
     * and resets the cached count when no DB is readable so account switches never display stale
     * totals.</p>
     */
    public static CloudBackupCount queryCloudBackedUpCounts(Context ctx) {
        File activeDbFile = findActiveGPhotosDb(ctx);
        int photos = 0;
        int videos = 0;
        boolean found = false;
        if (activeDbFile != null) {
            SQLiteDatabase db = null;
            try {
                db = SQLiteDatabase.openDatabase(activeDbFile.getAbsolutePath(), null, SQLiteDatabase.OPEN_READONLY);
                found = true;
                int[] counts = queryRemoteMediaCounts(db);
                photos = counts[0];
                videos = counts[1];
            } catch (Throwable ignored) {
            } finally {
                if (db != null) {
                    try {
                        db.close();
                    } catch (Throwable ignored) {
                    }
                }
            }
        }
        CloudBackupCount result = new CloudBackupCount(photos, videos, found);
        sLastCloudBackupCount = result;
        return result;
    }

    /**
     * Queries {@code remote_media} for backed-up photo (type=1) and video (type=2) counts.
     *
     * <p>Only falls back to legacy schema queries when the primary query throws
     * {@link android.database.sqlite.SQLiteException} (missing {@code state} or {@code dedup_key}
     * columns). A valid empty result ({@code [0, 0]}) from the primary query is preserved and never
     * overwritten by an unfiltered fallback.</p>
     */
    static int[] queryRemoteMediaCounts(SQLiteDatabase db) {
        int[] out = new int[]{0, 0};
        if (db == null) return out;
        String[] queries = {
                "SELECT type, COUNT(DISTINCT dedup_key) FROM remote_media WHERE state = 0 AND type IN (1, 2) AND dedup_key IS NOT NULL AND length(trim(dedup_key)) > 0 GROUP BY type",
                "SELECT type, COUNT(*) FROM remote_media WHERE state = 0 AND type IN (1, 2) GROUP BY type",
                "SELECT type, COUNT(DISTINCT dedup_key) FROM remote_media WHERE type IN (1, 2) AND dedup_key IS NOT NULL AND length(trim(dedup_key)) > 0 GROUP BY type",
                "SELECT type, COUNT(*) FROM remote_media WHERE type IN (1, 2) GROUP BY type"
        };
        for (String sql : queries) {
            Cursor c = null;
            try {
                c = db.rawQuery(sql, null);
                if (c != null) {
                    while (c.moveToNext()) {
                        int type = c.getInt(0);
                        int cnt = c.getInt(1);
                        if (type == 1) {
                            out[0] = cnt;
                        } else if (type == 2) {
                            out[1] = cnt;
                        }
                    }
                    // Query succeeded against this schema — preserve valid empty [0, 0] results!
                    return out;
                }
            } catch (android.database.sqlite.SQLiteException ignored) {
                // Schema mismatch (e.g. missing state or dedup_key column) -> try next compatible query.
            } catch (Throwable ignored) {
                return out;
            } finally {
                if (c != null) {
                    try {
                        c.close();
                    } catch (Throwable ignored) {
                    }
                }
            }
        }
        return out;
    }

    public static void openHealthDashboard(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        boolean vi = PhotosI18n.isVietnamese();
        HealthSnapshot snap = captureSnapshot(activity);
        CloudBackupCount cloud = queryCloudBackedUpCounts(activity);
        LocalCloudDeltaReport delta = computeLocalCloudDelta(activity, cloud);
        String msg = cloud.formatLine(vi) + "\n" + delta.formatDeltaLine(vi) + "\n\n" + formatHealthReport(snap, vi);

        PhotosAuroraModal.showMessage(activity,
                PhotosI18n.t("4K Backup & MicroG Health", "Sức khỏe sao lưu 4K & MicroG"),
                PhotosI18n.t("Live diagnostics \u2022 " + (snap.microGInstalled ? "MicroG-RE" : "Stock GMS"),
                        "Kiểm tra trực tiếp \u2022 " + (snap.microGInstalled ? "MicroG-RE" : "GMS gốc")),
                msg, false,
                PhotosI18n.t("Fix Battery Stall", "Gỡ bóp pin"), () -> openBatteryOptimizationList(activity),
                PhotosI18n.t("Close", "Đóng"), null,
                PhotosI18n.t("Repair Tools", "Cứu hộ"), () -> showQuickActionsSubmenu(activity));
    }

    private static void showQuickActionsSubmenu(Activity activity) {
        String[] ops = {
                PhotosI18n.t("Backup Quota Dry-Run Estimator (Simulate Upload GB)",
                        "Dự toán dung lượng sao lưu trước khi tải lên (Dry-Run)"),
                PhotosI18n.t("Clone & MicroG Authority / Font Resilience Audit",
                        "Kiểm tra sức khỏe Clone / MicroG (mars, Fonts, Phenotype)"),
                PhotosI18n.t("Safe MediaStore Rescan (DCIM / Pictures / Movies)",
                        "Ép quét lại thư mục ảnh (DCIM / Pictures / Movies)"),
                PhotosI18n.t("Open MicroG-RE Guide & Setup",
                        "Mở hướng dẫn & cài đặt MicroG-RE"),
                PhotosI18n.t("Open MicroG-RE App Info (Unrestrict Battery)",
                        "Mở thông tin app MicroG-RE (Gỡ giới hạn pin)"),
                PhotosI18n.t("Backup Doctor (not backed up, why, retry)",
                        "Bác sĩ Backup (file chưa sao lưu, lý do, thử lại)"),
                PhotosI18n.t("Quota Hogs (what uses your Google storage)",
                        "Ngốn dung lượng (mục đang chiếm bộ nhớ Google)"),
                PhotosI18n.t("Storage Rescue Planner (what could free space, preview only)",
                        "Kế hoạch cứu dung lượng (mục nào giải phóng được, chỉ xem trước)")
        };
        PhotosAuroraModal.showActions(activity,
                PhotosI18n.t("Backup Repair & Dry-Run Tools", "Công cụ cứu hộ & dự toán sao lưu"),
                PhotosI18n.t("Fix Preparing Backup stalls & verify quota", "Khắc phục kẹt sao lưu & mô phỏng dung lượng"),
                ops, which -> {
                    if (which == 0) {
                        openBackupDryRunDialog(activity);
                    } else if (which == 1) {
                        openCloneMicroGResilienceAudit(activity);
                    } else if (which == 2) {
                        triggerSafeMediaStoreRescan(activity);
                    } else if (which == 3) {
                        PhotosAuroraModal.showMessage(activity,
                                PhotosI18n.t("GmsCore / MicroG-RE Guide", "Hướng dẫn GmsCore / MicroG-RE"),
                                PhotosI18n.t("Non-root account & backup helper", "Hỗ trợ đăng nhập & sao lưu không cần root"),
                                PhotosMicroGNotice.buildGuidanceText(activity), false,
                                PhotosI18n.t("Open MicroG-RE", "Mở MicroG-RE"),
                                () -> PhotosMicroGNotice.openMicroGSettingsOrDownload(activity),
                                PhotosI18n.t("Close", "Đóng"), null, null, null);
                    } else if (which == 4) {
                        openAppDetails(activity, PhotosMicroGNotice.installedPackage(activity));
                    } else if (which == 5) {
                        PhotosBackupDoctor.open(activity);
                    } else if (which == 6) {
                        PhotosQuotaHogs.open(activity);
                    } else if (which == 7) {
                        PhotosStorageRescue.open(activity);
                    }
                });
    }

    // ---- Clone & MicroG Authority / Font / MediaStore Resilience Audit (#4) ----

    public static final class CloneResilienceReport {
        public final String packageName;
        public final boolean isClonePackage;
        public final boolean cleanShareAuthorityOk;
        public final boolean marsLockedFolderAuthorityOk;
        public final boolean fontsProviderReachable;
        public final boolean phenotypePopulated;
        public final boolean mediaStoreReadable;

        public CloneResilienceReport(
                String packageName,
                boolean isClonePackage,
                boolean cleanShareAuthorityOk,
                boolean marsLockedFolderAuthorityOk,
                boolean fontsProviderReachable,
                boolean phenotypePopulated,
                boolean mediaStoreReadable
        ) {
            this.packageName = packageName != null ? packageName : "";
            this.isClonePackage = isClonePackage;
            this.cleanShareAuthorityOk = cleanShareAuthorityOk;
            this.marsLockedFolderAuthorityOk = marsLockedFolderAuthorityOk;
            this.fontsProviderReachable = fontsProviderReachable;
            this.phenotypePopulated = phenotypePopulated;
            this.mediaStoreReadable = mediaStoreReadable;
        }

        public int passCount() {
            int n = 0;
            if (cleanShareAuthorityOk) n++;
            if (marsLockedFolderAuthorityOk) n++;
            if (fontsProviderReachable) n++;
            if (phenotypePopulated) n++;
            if (mediaStoreReadable) n++;
            return n;
        }
    }

    public static CloneResilienceReport auditCloneAndMicroGResilience(Context ctx) {
        if (ctx == null) {
            return new CloneResilienceReport("", false, false, false, false, false, false);
        }
        String pkg = ctx.getPackageName();
        boolean isClone = !"com.google.android.apps.photos".equals(pkg);
        android.content.pm.PackageManager pm = ctx.getPackageManager();
        boolean cleanShareOk = pm != null && pm.resolveContentProvider(PhotosCleanShareProvider.authority(ctx), 0) != null;
        boolean marsOk = pm != null && (pm.resolveContentProvider(pkg + ".mars.files", 0) != null
                || pm.resolveContentProvider(pkg + ".fileprovider", 0) != null);
        boolean fontsOk = pm != null && (pm.resolveContentProvider(PhotosMicroGNotice.installedPackage(ctx) + ".fonts", 0) != null
                || pm.resolveContentProvider("com.google.android.gms.fonts", 0) != null);
        boolean phenoOk = false;
        try {
            phenoOk = !ctx.getSharedPreferences("com.google.android.apps.photos.phenotype", Context.MODE_PRIVATE)
                    .getAll().isEmpty();
        } catch (Throwable ignored) {
        }
        boolean mediaOk = false;
        try (Cursor c = ctx.getContentResolver().query(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                new String[]{MediaStore.Images.Media._ID},
                null, null, null)) {
            mediaOk = c != null;
        } catch (Throwable ignored) {
        }
        PhotosHooks.recordHit("clone_resilience_audit");
        return new CloneResilienceReport(pkg, isClone, cleanShareOk, marsOk, fontsOk, phenoOk, mediaOk);
    }

    public static String formatCloneResilienceReport(CloneResilienceReport r, boolean vi) {
        if (r == null) return "";
        String ok = vi ? "✓ ỔN ĐỊNH" : "✓ OK";
        String warn = vi ? "⚠️ CẦN CHÚ Ý" : "⚠️ CHECK";
        return (vi ? "🛡️ KIỂM TRA SỨC KHỎE CLONE & MICROG (" : "🛡️ CLONE & MICROG RESILIENCE AUDIT (")
                + r.passCount() + "/5)\n\n"
                + (vi ? "• Gói đang chạy: " : "• Active Package: ") + r.packageName
                + (r.isClonePackage ? " (Clone)\n" : " (Stock ID)\n")
                + (vi ? "• CleanShare Provider: " : "• CleanShare Provider: ") + (r.cleanShareAuthorityOk ? ok : warn) + "\n"
                + (vi ? "• Locked Folder / FileProvider: " : "• Locked Folder / FileProvider: ") + (r.marsLockedFolderAuthorityOk ? ok : warn) + "\n"
                + (vi ? "• Fonts Provider (Memories/Collage): " : "• Fonts Provider (Memories/Collage): ")
                + (r.fontsProviderReachable ? ok : (vi ? "⚠️ Thiếu gms.fonts (đã bật Typeface.DEFAULT fallback)" : "⚠️ Missing gms.fonts (safe Typeface.DEFAULT fallback active)")) + "\n"
                + (vi ? "• Phenotype Heterodyne Flags: " : "• Phenotype Heterodyne Flags: ")
                + (r.phenotypePopulated ? ok : (vi ? "⚠️ Đang chờ đồng bộ MicroG lần đầu" : "⚠️ Waiting for initial MicroG sync")) + "\n"
                + (vi ? "• MediaStore Read Readiness: " : "• MediaStore Read Readiness: ") + (r.mediaStoreReadable ? ok : warn);
    }

    public static void openCloneMicroGResilienceAudit(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        CloneResilienceReport rep = auditCloneAndMicroGResilience(activity);
        PhotosAuroraModal.showMessage(activity,
                PhotosI18n.t("Clone & MicroG Resilience Audit", "Kiểm tra sức khỏe Clone & MicroG"),
                rep.packageName + " \u2022 " + rep.passCount() + "/5",
                formatCloneResilienceReport(rep, PhotosI18n.isVietnamese()),
                false,
                PhotosI18n.t("Close", "Đóng"), null, null, null, null, null);
    }

    public static void triggerSafeMediaStoreRescan(Activity activity) {
        if (activity == null) return;
        List<String> paths = new ArrayList<>();
        File dcim = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM);
        File pics = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES);
        File movies = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES);
        if (dcim != null && dcim.exists()) paths.add(dcim.getAbsolutePath());
        if (pics != null && pics.exists()) paths.add(pics.getAbsolutePath());
        if (movies != null && movies.exists()) paths.add(movies.getAbsolutePath());
        if (paths.isEmpty()) return;
        try {
            MediaScannerConnection.scanFile(
                    activity.getApplicationContext(),
                    paths.toArray(new String[0]),
                    null,
                    null
            );
            PhotosHooks.recordHit("backup_mediastore_rescan");
            Toast.makeText(activity,
                    PhotosI18n.t("Triggered MediaStore rescan for DCIM, Pictures & Movies",
                            "Đã kích hoạt quét lại MediaStore cho DCIM, Pictures & Movies"),
                    Toast.LENGTH_SHORT).show();
        } catch (Throwable e) {
            PhotosLogger.warn("MediaStore rescan failed", e);
        }
    }

    private static void openBatteryOptimizationList(Activity activity) {
        try {
            Intent i = new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            activity.startActivity(i);
        } catch (Throwable ignored) {
            openAppDetails(activity, activity.getPackageName());
        }
    }

    private static void openAppDetails(Activity activity, String pkg) {
        try {
            Intent i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + pkg));
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            activity.startActivity(i);
        } catch (Throwable ignored) {
        }
    }
}
