/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosPhenotypeLab.java
// Java / Android API 26+ / Google Photos Dynamic Phenotype & Hidden Experiments Lab

package app.zaxor.extension.photos;

import android.app.Activity;
import android.content.Context;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import app.zaxor.aurora.AuroraFlagLabDialog;
import app.zaxor.aurora.AuroraFlagLabStore;

/**
 * Dynamic Phenotype / GServices / Mendel flag scanner and live override studio for Google Photos.
 * Complements the 45 static 8.4.0 Hidden Labs flags with future-proof dynamic flag discovery.
 */
@SuppressWarnings("unused")
public final class PhotosPhenotypeLab {

    public static final String APP_ID = "photos";

    private static final List<AuroraFlagLabStore.FlagPreset> CURATED_PRESETS =
            Collections.unmodifiableList(Arrays.asList(
                    new AuroraFlagLabStore.FlagPreset(
                            "photos_phenotype_magic_editor_unlimited",
                            "Mở cờ Magic Editor & Công cụ chỉnh sửa Pixel",
                            "Unlock Pixel Magic Editor & Pro Tools Flag",
                            "Bật cờ phía client cho bộ công cụ chỉnh sửa nâng cao của Pixel",
                            "Enables client-side Pixel Magic Editor & advanced editing gates",
                            AuroraFlagLabStore.ValueKind.BOOL, "true", "editor"),
                    new AuroraFlagLabStore.FlagPreset(
                            "photos_phenotype_ultra_hdr_editor",
                            "Bật trình chỉnh sửa Ultra HDR & RAW",
                            "Ultra HDR & RAW Editor Experiment",
                            "Bật cờ chỉnh sửa ảnh Ultra HDR 10-bit và RAW nâng cao",
                            "Enables experimental Ultra HDR 10-bit & RAW photo editor flags",
                            AuroraFlagLabStore.ValueKind.BOOL, "true", "editor"),
                    new AuroraFlagLabStore.FlagPreset(
                            "photos_phenotype_locked_folder_cloud_sync",
                            "Mở khóa cài đặt Thư mục bị khóa nâng cao",
                            "Advanced Locked Folder Controls Flag",
                            "Mở các tùy chọn quản lý Thư mục bị khóa ẩn phía client",
                            "Enables hidden client-side Locked Folder management controls",
                            AuroraFlagLabStore.ValueKind.BOOL, "true", "privacy"),
                    new AuroraFlagLabStore.FlagPreset(
                            "photos_phenotype_video_boost_controls",
                            "Mở bảng điều khiển Video Boost & 60fps HDR",
                            "Video Boost & 60fps HDR Controls Flag",
                            "Hiển thị tùy chọn chỉnh sửa & xuất video chất lượng cao thử nghiệm",
                            "Enables experimental Video Boost & high-framerate export controls",
                            AuroraFlagLabStore.ValueKind.BOOL, "true", "video"),
                    new AuroraFlagLabStore.FlagPreset(
                            "photos_phenotype_cinematic_wallpapers",
                            "Tạo Ảnh 3D Cinematic & Ghép ảnh nâng cao",
                            "3D Cinematic Photo & Collage Lab Flag",
                            "Bật cờ tạo ảnh 3D chiều sâu (Cinematic Photos) trên mọi máy",
                            "Enables client-side 3D Cinematic Photos & Collage generator flags",
                            AuroraFlagLabStore.ValueKind.BOOL, "true", "creative"),
                    new AuroraFlagLabStore.FlagPreset(
                            "photos_phenotype_local_fast_search",
                            "Tăng tốc tìm kiếm chỉ mục ngoại tuyến",
                            "Fast On-Device Local Index Search Flag",
                            "Bật cờ lập chỉ mục tìm kiếm nhanh trên thiết bị",
                            "Enables faster on-device local search indexing experiment",
                            AuroraFlagLabStore.ValueKind.BOOL, "true", "search")
            ));

    private PhotosPhenotypeLab() {
    }

    public static boolean isLabActive() {
        return PhotosSettings.isApplied(PhotosPatchFeature.PHENOTYPE_FLAG_LAB)
                && PhotosSettings.isFeatureActive(PhotosPatchFeature.PHENOTYPE_FLAG_LAB);
    }

    public static boolean resolveBoolean(Context ctx, String key, boolean fallback) {
        if (!isLabActive()) {
            return fallback;
        }
        return AuroraFlagLabStore.resolveBoolean(ctx, APP_ID, key, fallback, "phenotype");
    }

    /** Bytecode hook bridge for Google Phenotype / GServices boolean getters. */
    public static boolean onNamedBooleanFlag(String key, boolean original) {
        if (!isLabActive() || key == null) {
            return original;
        }
        return AuroraFlagLabStore.resolveBoolean(null, APP_ID, key, original, "phenotype");
    }

    /** Bytecode hook bridge for Google Phenotype / GServices int getters. */
    public static int onNamedIntFlag(String key, int original) {
        if (!isLabActive() || key == null) {
            return original;
        }
        return (int) AuroraFlagLabStore.resolveLong(null, APP_ID, key, original, "phenotype");
    }

    /** Bytecode hook bridge for Google Phenotype / GServices long getters. */
    public static long onNamedLongFlag(String key, long original) {
        if (!isLabActive() || key == null) {
            return original;
        }
        return AuroraFlagLabStore.resolveLong(null, APP_ID, key, original, "phenotype");
    }

    /** Bytecode hook bridge for Google Phenotype / GServices string getters. */
    public static String onNamedStringFlag(String key, String original) {
        if (!isLabActive() || key == null) {
            return original;
        }
        return AuroraFlagLabStore.resolveString(null, APP_ID, key, original, "phenotype");
    }

    public static void open(Activity activity, boolean isVi) {
        AuroraFlagLabStore.registerContext(activity);
        AuroraFlagLabDialog.show(
                activity,
                APP_ID,
                "Photos Phenotype & Dynamic Flag Lab",
                "Photos Phenotype & Dynamic Flag Lab",
                0xFF4285F4,
                isVi,
                CURATED_PRESETS
        );
    }
}
