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
                            AuroraFlagLabStore.ValueKind.BOOL, "true", "playback"),
                    new AuroraFlagLabStore.FlagPreset(
                            "ig_hide_meta_verified_upsells",
                            "Ẩn lời mời mua tích xanh Meta Verified",
                            "Suppress Meta Verified Subscription Upsells",
                            "Ẩn các biểu ngữ & lời nhắc đăng ký gói trả phí Meta Verified phía client",
                            "Suppresses client-side Meta Verified subscription banners and prompts",
                            AuroraFlagLabStore.ValueKind.BOOL, "true", "clean"),
                    new AuroraFlagLabStore.FlagPreset(
                            "ig_hide_creator_subscriptions_upsells",
                            "Ẩn bảng mời đăng ký Hội viên trả phí",
                            "Suppress Creator Subscription Upsells",
                            "Ẩn các thẻ mời mua gói hội viên trả phí xuất hiện trong trang cá nhân & bảng tin",
                            "Hides client-side paid creator subscription upsell cards in profile and feed",
                            AuroraFlagLabStore.ValueKind.BOOL, "true", "clean"),
                    new AuroraFlagLabStore.FlagPreset(
                            "ig_employee_internal_settings_menu",
                            "Mở Menu Cài Đặt Nhân Viên Meta (Internal)",
                            "Unlock Meta Employee Internal Settings Menu",
                            "Mở khóa lối vào menu cài đặt nội bộ và bảng công cụ gỡ lỗi nhân viên",
                            "Unlocks internal employee settings menu and developer diagnostics panels",
                            AuroraFlagLabStore.ValueKind.BOOL, "true", "dev"),
                    new AuroraFlagLabStore.FlagPreset(
                            "ig_dm_scheduled_messages",
                            "Hẹn giờ gửi tin nhắn DM",
                            "DM Scheduled Messages",
                            "Cho phép nhấn giữ nút gửi trong DM để hẹn ngày giờ tự động gửi tin nhắn",
                            "Enables long-press send button scheduling for Direct Messages",
                            AuroraFlagLabStore.ValueKind.BOOL, "true", "dm"),
                    new AuroraFlagLabStore.FlagPreset(
                            "ig_dm_nicknames_and_custom_themes",
                            "Biệt danh & Chủ đề chat DM nâng cao",
                            "DM Nicknames & Custom Chat Themes",
                            "Mở khóa đặt biệt danh riêng trong đoạn chat và bộ chủ đề DM mới nhất",
                            "Unlocks custom conversation nicknames and experimental DM themes",
                            AuroraFlagLabStore.ValueKind.BOOL, "true", "dm"),
                    new AuroraFlagLabStore.FlagPreset(
                            "ig_dm_voice_transcription",
                            "Tự động chép lời tin nhắn thoại DM",
                            "DM Voice Note Auto-Transcription",
                            "Hiển thị phụ đề văn bản ngay dưới tin nhắn thoại trong khung chat DM",
                            "Shows inline text transcriptions beneath Direct Message voice notes",
                            AuroraFlagLabStore.ValueKind.BOOL, "true", "dm"),
                    new AuroraFlagLabStore.FlagPreset(
                            "ig_dm_uncompressed_audio_notes",
                            "Tin nhắn thoại DM chất lượng cao",
                            "High-Bitrate DM Voice Notes",
                            "Giảm nén âm thanh khi ghi âm và gửi tin nhắn thoại trong DM",
                            "Raises audio bitrate for crisper Direct Message voice recordings",
                            AuroraFlagLabStore.ValueKind.BOOL, "true", "dm"),
                    new AuroraFlagLabStore.FlagPreset(
                            "ig_profile_grid_reordering",
                            "Sắp xếp lại vị trí lưới bài đăng Profile",
                            "Profile Grid Reordering",
                            "Mở khóa kéo thả thay đổi thứ tự bài viết trên lưới trang cá nhân",
                            "Enables drag-and-drop post reordering on your profile grid",
                            AuroraFlagLabStore.ValueKind.BOOL, "true", "profile"),
                    new AuroraFlagLabStore.FlagPreset(
                            "ig_reels_trial_mode_enabled",
                            "Chế độ đăng thử nghiệm Trial Reels",
                            "Trial Reels Creator Mode",
                            "Cho phép đăng Reels thử nghiệm tới người chưa theo dõi trước khi công khai",
                            "Unlocks Trial Reels publishing to test clips with non-followers first",
                            AuroraFlagLabStore.ValueKind.BOOL, "true", "media"),
                    new AuroraFlagLabStore.FlagPreset(
                            "ig_reels_60fps_hdr_upload",
                            "Đăng Reels & Story 60fps HDR",
                            "60fps HDR Video Upload Pipeline",
                            "Ưu tiên giữ tốc độ khung hình 60fps và dải màu HDR khi đăng video",
                            "Preserves 60fps frame rate and HDR color metadata during uploads",
                            AuroraFlagLabStore.ValueKind.BOOL, "true", "media"),
                    new AuroraFlagLabStore.FlagPreset(
                            "ig_photo_1440p_full_res_upload",
                            "Đăng ảnh 1440p độ phân giải gốc",
                            "1440p Full-Res Photo Upload",
                            "Nâng giới hạn chiều ngang ảnh tải lên từ 1080p lên 1440p sắc nét hơn",
                            "Raises client photo upload width cap to 1440p for sharper posts",
                            AuroraFlagLabStore.ValueKind.BOOL, "true", "media"),
                    new AuroraFlagLabStore.FlagPreset(
                            "ig_blend_shared_reels_feed",
                            "Bảng tin Reels chung Blend với bạn bè",
                            "Shared Blend Reels Feed",
                            "Mở khóa tạo bảng tin Reels chung đồng bộ gu xem với bạn bè trong DM",
                            "Enables invite-only shared Blend Reels feeds inside DM threads",
                            AuroraFlagLabStore.ValueKind.BOOL, "true", "feed"),
                    new AuroraFlagLabStore.FlagPreset(
                            "ig_notes_on_reels_and_feed",
                            "Ghi chú Notes trên bài đăng & Reels",
                            "Notes on Feed Posts & Reels",
                            "Cho phép gắn bong bóng ghi chú ngắn trực tiếp lên bài viết và Reels",
                            "Unlocks attaching short friend Notes directly onto posts and Reels",
                            AuroraFlagLabStore.ValueKind.BOOL, "true", "feed"),
                    new AuroraFlagLabStore.FlagPreset(
                            "ig_repost_to_profile_tab",
                            "Nút Repost & Tab bài đã đăng lại",
                            "Repost Button & Profile Reposts Tab",
                            "Mở khóa nút đăng lại bài viết/Reels và hiển thị tab Reposts trên Profile",
                            "Enables native Repost action and dedicated Reposts profile tab",
                            AuroraFlagLabStore.ValueKind.BOOL, "true", "feed"),
                    new AuroraFlagLabStore.FlagPreset(
                            "ig_story_frames_and_reveal_stickers",
                            "Nhãn dán Khung ảnh & Tiết lộ Story",
                            "Story Frames & Reveal Stickers",
                            "Mở khóa nhãn dán khung Polaroid lắc để hiện ảnh và nhãn dán bí mật trên Story",
                            "Unlocks interactive Polaroid Frame and Reveal stickers in Stories",
                            AuroraFlagLabStore.ValueKind.BOOL, "true", "media"),
                    new AuroraFlagLabStore.FlagPreset(
                            "ig_profile_hd_avatar_expand",
                            "Mở rộng xem ảnh đại diện HD trên Profile",
                            "HD Profile Avatar Expansion",
                            "Cho phép chạm phóng to xem ảnh đại diện chất lượng cao trên trang cá nhân",
                            "Enables full-size HD profile picture expansion on profile headers",
                            AuroraFlagLabStore.ValueKind.BOOL, "true", "profile"),
                    new AuroraFlagLabStore.FlagPreset(
                            "ig_comment_polls_and_gifs",
                            "Bình chọn & GIF nâng cao trong bình luận",
                            "Comment Polls & Rich GIFs",
                            "Mở khóa tạo bình chọn (Poll) ngay trong phần bình luận bài viết",
                            "Unlocks interactive poll creation inside post and Reel comments",
                            AuroraFlagLabStore.ValueKind.BOOL, "true", "feed"),
                    new AuroraFlagLabStore.FlagPreset(
                            "ig_disable_client_ad_prefetch",
                            "Tắt tải trước quảng cáo chạy nền",
                            "Disable Background Ad Prefetch",
                            "Ngăn ứng dụng tải trước video quảng cáo khi cuộn Feed giúp tiết kiệm 4G/pin",
                            "Stops background sponsored video prefetching to save data and battery",
                            AuroraFlagLabStore.ValueKind.BOOL, "true", "clean")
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

    /** Bytecode hook bridge for Meta MobileConfig `(J)J` / `(JJ)J` getters. */
    public static long onLongIdLongFlag(long paramId, long original) {
        if (!isLabActive()) {
            return original;
        }
        return AuroraFlagLabStore.resolveLong(null, APP_ID, "mc:0x" + Long.toHexString(paramId), original, "mobileconfig");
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

    /** Bytecode hook bridge for named `(Ljava/lang/String;I)I` config/QE getters. */
    public static int onNamedIntFlag(String key, int original) {
        if (!isLabActive() || key == null) {
            return original;
        }
        return (int) AuroraFlagLabStore.resolveLong(null, APP_ID, key, original, "mobileconfig");
    }

    /** Bytecode hook bridge for named `(Ljava/lang/String;J)J` config/QE getters. */
    public static long onNamedLongFlag(String key, long original) {
        if (!isLabActive() || key == null) {
            return original;
        }
        return AuroraFlagLabStore.resolveLong(null, APP_ID, key, original, "mobileconfig");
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
