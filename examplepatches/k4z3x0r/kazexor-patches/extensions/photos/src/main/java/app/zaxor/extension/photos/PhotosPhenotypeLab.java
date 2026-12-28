/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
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

    /** Every name is a flag declared by Photos 8.4; the texts describe what the name says, Google may change it. */
    static final List<AuroraFlagLabStore.FlagPreset> CURATED_PRESETS =
            Collections.unmodifiableList(Arrays.asList(
                    preset("enable_selective_backup_settings",
                            "Selective backup settings", "Cài đặt sao lưu chọn lọc",
                            "Shows Photos' own selective backup page", "Hiện trang sao lưu chọn lọc có sẵn của Photos",
                            "backup"),
                    preset("exclude_oem_items_from_free_up_space",
                            "Keep phone maker items in Free up space", "Giữ mục của hãng khi giải phóng",
                            "Free up space skips items the phone maker manages", "Giải phóng dung lượng bỏ qua mục do hãng máy quản lý",
                            "backup"),
                    preset("enable_export_resolution_selection",
                            "Choose video export resolution", "Chọn độ phân giải khi xuất video",
                            "Adds a resolution choice when saving an edited video", "Thêm lựa chọn độ phân giải khi lưu video đã sửa",
                            "editor"),
                    preset("enable_varenyky_background_export",
                            "Export video in the background", "Xuất video chạy nền",
                            "Keeps saving an edited video after you leave the editor", "Tiếp tục lưu video đã sửa khi bạn rời trình chỉnh sửa",
                            "editor"),
                    preset("gifeditor",
                            "GIF editor", "Trình sửa GIF",
                            "Opens Photos' built-in GIF editor", "Mở trình sửa GIF có sẵn trong Photos",
                            "editor"),
                    preset("enable_subsec_time_in_exif_writer",
                            "Save sub-second capture time", "Lưu thời gian chụp dưới 1 giây",
                            "Edited copies keep the exact order of burst shots", "Bản đã sửa giữ đúng thứ tự ảnh chụp liên tiếp",
                            "editor"),
                    preset("enable_exif_info_timezone_offset_fix",
                            "Correct time zone in photo details", "Đúng múi giờ ở chi tiết ảnh",
                            "Uses the time zone stored in the photo", "Dùng múi giờ được lưu trong ảnh",
                            "viewer"),
                    preset("enable_search_results_map_view",
                            "Map in search results", "Bản đồ trong kết quả tìm kiếm",
                            "Adds a map view to search results", "Thêm chế độ bản đồ cho kết quả tìm kiếm",
                            "search"),
                    preset("enable_collection_grid_sort_toggles",
                            "Sort buttons in Collections", "Nút sắp xếp ở Bộ sưu tập",
                            "Adds sort buttons above the Collections grid", "Thêm nút sắp xếp phía trên lưới Bộ sưu tập",
                            "comfort"),
                    preset("enable_memories_music_setting",
                            "Memories music setting", "Cài đặt nhạc Kỷ niệm",
                            "Adds a setting for music in Memories", "Thêm cài đặt nhạc cho Kỷ niệm",
                            "comfort"),
                    preset("disable_on_device_memory_notifications",
                            "No on-device Memories notifications", "Tắt thông báo Kỷ niệm trên máy",
                            "Stops notifications for Memories made on this phone", "Dừng thông báo Kỷ niệm được tạo trên máy",
                            "comfort"),
                    preset("disable_edge_side_swipe_in_player",
                            "No edge swipes in Memories", "Tắt vuốt mép khi xem Kỷ niệm",
                            "Prevents skipping by accident when you swipe from the edge", "Tránh chuyển nhầm khi vuốt từ mép màn hình",
                            "comfort"),
                    preset("hide_coltab_map_view",
                            "Hide the map in Collections", "Ẩn bản đồ ở Bộ sưu tập",
                            "Removes the map from the Collections tab", "Bỏ bản đồ khỏi tab Bộ sưu tập",
                            "comfort"),
                    preset("turn_off_all_promos",
                            "Turn off all promotions", "Tắt mọi quảng bá",
                            "Uses Photos' own switch for in-app promotions", "Dùng công tắc có sẵn của Photos cho quảng bá trong app",
                            "comfort")
            ));

    private static AuroraFlagLabStore.FlagPreset preset(
            String name, String titleEn, String titleVi, String descEn, String descVi, String category) {
        return new AuroraFlagLabStore.FlagPreset("debug.photos." + name, titleVi, titleEn, descVi, descEn,
                AuroraFlagLabStore.ValueKind.BOOL, "true", category);
    }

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
        return AuroraFlagLabStore.resolveBoolean(PhotosSettings.getAppContext(), APP_ID, key, original, "phenotype");
    }

    /** Bytecode hook bridge for Google Phenotype / GServices int getters. */
    public static int onNamedIntFlag(String key, int original) {
        if (!isLabActive() || key == null) {
            return original;
        }
        return (int) AuroraFlagLabStore.resolveLong(PhotosSettings.getAppContext(), APP_ID, key, original, "phenotype");
    }

    /** Bytecode hook bridge for Google Phenotype / GServices long getters. */
    public static long onNamedLongFlag(String key, long original) {
        if (!isLabActive() || key == null) {
            return original;
        }
        return AuroraFlagLabStore.resolveLong(PhotosSettings.getAppContext(), APP_ID, key, original, "phenotype");
    }

    /** Bytecode hook bridge for Google Phenotype / GServices string getters. */
    public static String onNamedStringFlag(String key, String original) {
        if (!isLabActive() || key == null) {
            return original;
        }
        return AuroraFlagLabStore.resolveString(PhotosSettings.getAppContext(), APP_ID, key, original, "phenotype");
    }

    public static void open(Activity activity, boolean isVi) {
        PhotosAuroraModal.showActions(activity,
                PhotosI18n.t("Phenotype Flag Explorer", "Quét Cờ Động Phenotype"),
                PhotosI18n.t("Changes apply after Photos restarts", "Thay đổi có hiệu lực sau khi mở lại Photos"),
                new String[]{
                        PhotosI18n.t("Browse and change flags", "Xem và sửa cờ"),
                        PhotosI18n.t("Snapshots: save, compare, restore", "Bản lưu: lưu, so sánh, khôi phục")
                }, which -> {
                    if (which == 0) openLab(activity, isVi);
                    else PhotosFlagSnapshots.open(activity);
                });
    }

    private static void openLab(Activity activity, boolean isVi) {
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
