/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosAiModelGuardian.java
// Java / Android API 26+ / Independent KazeXor On-Device AI Model & MDD Readiness Guardian

package app.zaxor.extension.photos;

import android.app.Activity;
import android.content.Context;
import android.os.StatFs;

import java.io.File;
import java.util.Locale;

@SuppressWarnings("unused")
public final class PhotosAiModelGuardian {

    private PhotosAiModelGuardian() {
    }

    public static final class ModelReadinessReport {
        public final int modelFileCount;
        public final long totalModelBytes;
        public final long freeStorageMb;
        public final boolean hasSufficientSpace;

        public ModelReadinessReport(int modelFileCount, long totalModelBytes, long freeStorageMb) {
            this.modelFileCount = Math.max(0, modelFileCount);
            this.totalModelBytes = Math.max(0L, totalModelBytes);
            this.freeStorageMb = Math.max(0L, freeStorageMb);
            this.hasSufficientSpace = this.freeStorageMb >= 512L;
        }

        public String formatReport(boolean vi) {
            double mb = totalModelBytes / (1024.0 * 1024.0);
            boolean prefetchOn = PhotosSettings.isFeatureActive(PhotosPatchFeature.PROACTIVE_AI_MODEL_PREFETCH);
            int prefetchHits = PhotosHooks.getHitCount("proactive_ai_prefetch");
            if (vi) {
                return String.format(Locale.US,
                        "• Tệp model AI / MDD đã tải: %d tệp (%.1f MB)\n"
                                + "• Bộ nhớ trống khả dụng: %d MB (%s)\n"
                                + "• Tự động tải trước AI & MDD: %s (hits: %d)\n"
                                + "• Cờ mở khóa tải model cục bộ: 10x_autodownload, magic_eraser_v3, unblur, filoli_hdrify, anti-pruning\n"
                                + "• Gợi ý: Bật 'Tự động tải trước model AI & MDD' rồi bấm 'Đồng bộ ngay' để ép kéo model nền.",
                        modelFileCount, mb, freeStorageMb, hasSufficientSpace ? "Đủ chỗ" : "Thiếu dung lượng <512MB",
                        prefetchOn ? "ĐANG BẬT" : "ĐANG TẮT", prefetchHits);
            }
            return String.format(Locale.US,
                    "• On-device AI / MDD model files: %d files (%.1f MB)\n"
                            + "• Free internal storage: %d MB (%s)\n"
                            + "• Proactive AI & MDD Prefetcher: %s (hits: %d)\n"
                            + "• Active local unblocker flags: 10x_autodownload, magic_eraser_v3, unblur, filoli_hdrify, anti-pruning\n"
                            + "• Tip: Enable 'Proactive on-device AI & MDD prefetcher' and tap 'Sync Models Now' to trigger eager fetch.",
                    modelFileCount, mb, freeStorageMb, hasSufficientSpace ? "OK" : "Low space <512MB",
                    prefetchOn ? "ACTIVE" : "OFF", prefetchHits);
        }
    }

    public static boolean isAiModelFilename(String name) {
        if (name == null || name.isEmpty()) return false;
        String n = name.toLowerCase(Locale.US);
        return n.endsWith(".tflite") || n.endsWith(".litertlm") || n.endsWith(".pb")
                || n.contains("mdd") || n.contains("eraser") || n.contains("unblur")
                || n.contains("fondue") || n.contains("kepler") || n.contains("udon");
    }

    public static ModelReadinessReport inspectOnDeviceModels(Context ctx) {
        if (ctx == null) return new ModelReadinessReport(0, 0L, 0L);
        int[] stats = new int[]{0};
        long[] bytes = new long[]{0L};
        scanDir(ctx.getFilesDir(), 0, stats, bytes);
        scanDir(ctx.getCacheDir(), 0, stats, bytes);
        long freeMb = 0L;
        try {
            File f = ctx.getFilesDir();
            if (f != null) {
                StatFs sf = new StatFs(f.getAbsolutePath());
                freeMb = sf.getAvailableBytes() / (1024L * 1024L);
            }
        } catch (Throwable ignored) {
        }
        return new ModelReadinessReport(stats[0], bytes[0], freeMb);
    }

    private static void scanDir(File dir, int depth, int[] count, long[] bytes) {
        if (dir == null || !dir.isDirectory() || depth > 4) return;
        File[] list = dir.listFiles();
        if (list == null) return;
        for (File f : list) {
            if (f.isDirectory()) {
                scanDir(f, depth + 1, count, bytes);
            } else if (isAiModelFilename(f.getName())) {
                count[0]++;
                bytes[0] += Math.max(0L, f.length());
            }
        }
    }

    public static void openGuardianDialog(Activity host) {
        if (host == null) return;
        ModelReadinessReport rep = inspectOnDeviceModels(host);
        boolean vi = PhotosI18n.isVietnamese();
        PhotosAuroraModal.showMessage(host,
                PhotosI18n.t("On-Device AI Model Guardian", "Giám Sát Model AI & MDD Aurora"),
                PhotosI18n.t("On-device Magic Eraser / Unblur / HDRify readiness",
                        "Kiểm tra trạng thái tải model Magic Eraser / Unblur / HDRify"),
                rep.formatReport(vi), false,
                PhotosI18n.t("Sync Models Now", "Đồng bộ model ngay"),
                () -> {
                    PhotosRuntime.triggerPhenotypeAndMddSyncNow(host);
                    android.widget.Toast.makeText(host,
                            PhotosI18n.t("Triggered background MDD & AI model sync",
                                    "Đã kích hoạt đồng bộ model AI & MDD nền"),
                            android.widget.Toast.LENGTH_SHORT).show();
                },
                PhotosI18n.t("Close", "Đóng"), null, null, null);
    }
}
