/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/instagram/src/main/java/app/zaxor/extension/instagram/InstagramMobileConfigLab.java
// Java / Android API 26+ / Instagram MobileConfig, Quick Experiments & Internal Developer Lab

package app.zaxor.extension.instagram;

import android.app.Activity;
import android.content.Context;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import app.zaxor.aurora.AuroraFlagLabDialog;
import app.zaxor.aurora.AuroraFlagLabStore;

/**
 * Runtime MobileConfig / MetaConfig override bridge and Developer Options explorer for Instagram.
 */
@SuppressWarnings("unused")
public final class InstagramMobileConfigLab {

    public static final String APP_ID = "instagram";

    private static final List<AuroraFlagLabStore.FlagPreset> CURATED_PRESETS =
            Collections.unmodifiableList(Arrays.asList(
                    new AuroraFlagLabStore.FlagPreset(
                            "ig_developer_options_enabled",
                            "Mở khóa cờ Developer Options nội bộ",
                            "Enable Internal Developer Options Flag",
                            "Bật cờ nhân viên Meta / Developer Options cho các kiểm tra phía client",
                            "Enables client-side internal Developer Options / MetaConfig gates",
                            AuroraFlagLabStore.ValueKind.BOOL, "true", "dev"),
                    new AuroraFlagLabStore.FlagPreset(
                            "ig_internal_qe_overrides_enabled",
                            "Cho phép ghi đè Quick Experiments (QE)",
                            "Enable Quick Experiments (QE) Overrides",
                            "Bật lớp ghi đè cờ thử nghiệm QE động trong phiên hiện tại",
                            "Allows runtime Quick Experiments (QE) flag overrides",
                            AuroraFlagLabStore.ValueKind.BOOL, "true", "dev"),
                    new AuroraFlagLabStore.FlagPreset(
                            "ig_reels_ultra_hd_upload",
                            "Tải lên Reels & Video chất lượng cao tối đa",
                            "Reels & Video Ultra-HD Upload Flag",
                            "Ưu tiên pipeline mã hóa bitrate cao khi đăng Reels/Story",
                            "Prefers high-bitrate upload pipeline for Reels & Stories",
                            AuroraFlagLabStore.ValueKind.BOOL, "true", "media"),
                    new AuroraFlagLabStore.FlagPreset(
                            "ig_stories_high_bitrate_upload",
                            "Story độ nét cao (giảm nén phía client)",
                            "High-Bitrate Story Upload Flag",
                            "Giảm nén ảnh/video Story trước khi tải lên máy chủ",
                            "Reduces client-side Story photo/video downscaling before upload",
                            AuroraFlagLabStore.ValueKind.BOOL, "true", "media"),
                    new AuroraFlagLabStore.FlagPreset(
                            "ig_carousel_max_20_items",
                            "Mở giới hạn 20 ảnh/video trong 1 bài đăng",
                            "20-Item Carousel Post Experiment",
                            "Bật cờ cho phép chọn tối đa 20 ảnh/video cho bài viết băng chuyền",
                            "Enables expanded 20-item multi-photo/video carousel composer flag",
                            AuroraFlagLabStore.ValueKind.BOOL, "true", "feed"),
                    new AuroraFlagLabStore.FlagPreset(
                            "ig_reels_speed_2x_longpress",
                            "Giữ mép màn hình tua nhanh Reels 2x",
                            "Reels 2x Long-Press Speed Control",
                            "Bật cờ giữ cạnh màn hình để phát nhanh 2x trong Reels",
                            "Enables edge long-press 2x fast-forward gesture in Reels",
                            AuroraFlagLabStore.ValueKind.BOOL, "true", "playback"),
                    new AuroraFlagLabStore.FlagPreset(
                            "ig_dm_markdown_formatting",
                            "Định dạng chữ nâng cao & sửa tin DM",
                            "DM Rich Formatting & Extended Edit Flag",
                            "Bật cờ định dạng văn bản và cửa sổ chỉnh sửa tin nhắn DM",
                            "Enables experimental Direct Message rich text & edit flags",
                            AuroraFlagLabStore.ValueKind.BOOL, "true", "dm"),
                    new AuroraFlagLabStore.FlagPreset(
                            "ig_video_hardware_av1_decode",
                            "Ưu tiên giải mã phần cứng AV1/HEVC",
                            "Prefer Hardware AV1/HEVC Video Decode",
                            "Giảm nóng máy và tiết kiệm pin khi lướt Reels dài",
                            "Prefers hardware AV1/HEVC video decoding for cooler Reels playback",
                            AuroraFlagLabStore.ValueKind.BOOL, "true", "playback")
            ));

    private InstagramMobileConfigLab() {
    }

    public static boolean isLabActive() {
        return InstagramSettings.isFeatureActive(InstagramPatchFeature.MOBILECONFIG_DEV_LAB);
    }

    public static boolean resolveBoolean(Context ctx, String key, boolean fallback) {
        if (!isLabActive()) {
            return fallback;
        }
        return AuroraFlagLabStore.resolveBoolean(ctx, APP_ID, key, fallback, "mobileconfig");
    }

    public static long resolveLong(Context ctx, String key, long fallback) {
        if (!isLabActive()) {
            return fallback;
        }
        return AuroraFlagLabStore.resolveLong(ctx, APP_ID, key, fallback, "mobileconfig");
    }

    public static String resolveString(Context ctx, String key, String fallback) {
        if (!isLabActive()) {
            return fallback;
        }
        return AuroraFlagLabStore.resolveString(ctx, APP_ID, key, fallback, "mobileconfig");
    }

    /** Bytecode hook bridge for Meta MobileConfig `(J)Z` / `(JZ)Z` getters. */
    public static boolean onLongIdBooleanFlag(long paramId, boolean original) {
        if (!isLabActive()) {
            return original;
        }
        return AuroraFlagLabStore.resolveBoolean(null, APP_ID, "mc:0x" + Long.toHexString(paramId), original, "mobileconfig");
    }

    /** Bytecode hook bridge for Meta MobileConfig `(J)Ljava/lang/String;` getters. */
    public static String onLongIdStringFlag(long paramId, String original) {
        if (!isLabActive()) {
            return original;
        }
        return AuroraFlagLabStore.resolveString(null, APP_ID, "mc:0x" + Long.toHexString(paramId), original, "mobileconfig");
    }

    /** Bytecode hook bridge for named `(Ljava/lang/String;Z)Z` config/QE getters. */
    public static boolean onNamedBooleanFlag(String key, boolean original) {
        if (!isLabActive() || key == null) {
            return original;
        }
        return AuroraFlagLabStore.resolveBoolean(null, APP_ID, key, original, "mobileconfig");
    }

    /** Bytecode hook bridge for named `(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;` config/QE getters. */
    public static String onNamedStringFlag(String key, String original) {
        if (!isLabActive() || key == null) {
            return original;
        }
        return AuroraFlagLabStore.resolveString(null, APP_ID, key, original, "mobileconfig");
    }

    public static void open(Activity activity) {
        AuroraFlagLabStore.registerContext(activity);
        AuroraFlagLabDialog.show(
                activity,
                APP_ID,
                "Instagram MobileConfig & Dev Lab",
                "Instagram MobileConfig & Dev Lab",
                0xFFE1306C,
                InstagramSettings.isVietnamese(),
                CURATED_PRESETS
        );
    }
}
