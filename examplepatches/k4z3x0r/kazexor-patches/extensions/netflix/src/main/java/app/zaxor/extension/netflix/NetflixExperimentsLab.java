/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/netflix/src/main/java/app/zaxor/extension/netflix/NetflixExperimentsLab.java
// Java / Android API 26+ / Netflix Widevine-L1-Safe A/B Experiments & Hidden Flags Lab

package app.zaxor.extension.netflix;

import android.app.Activity;
import android.content.Context;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import app.zaxor.aurora.AuroraFlagLabDialog;
import app.zaxor.aurora.AuroraFlagLabStore;

/**
 * Widevine-L1-safe dynamic A/B test & hidden feature flag explorer for Netflix X0R.
 * Strictly avoids touching DRM/Widevine surfaces while allowing inspection and live overrides
 * of client-side UI, player, and catalog experiment flags.
 */
@SuppressWarnings("unused")
public final class NetflixExperimentsLab {

    public static final String APP_ID = "netflix";

    private static final List<AuroraFlagLabStore.FlagPreset> CURATED_PRESETS =
            Collections.unmodifiableList(Arrays.asList(
                    new AuroraFlagLabStore.FlagPreset(
                            "nf_ab_moments_clip_bookmark",
                            "Bật cờ lưu khoảnh khắc Moments trong trình phát",
                            "Player Moments Clip Bookmark Flag",
                            "Bật cờ nút lưu khoảnh khắc phim thử nghiệm trên giao diện trình phát",
                            "Enables experimental Moments scene bookmark button flag in player UI",
                            AuroraFlagLabStore.ValueKind.BOOL, "true", "player"),
                    new AuroraFlagLabStore.FlagPreset(
                            "nf_ab_spatial_audio_badge",
                            "Hiển thị huy hiệu Spatial Audio & Dolby",
                            "Spatial Audio & Dolby Metadata Badge Flag",
                            "Hiển thị rõ định dạng âm thanh không gian trên trang chi tiết phim",
                            "Enables Spatial Audio / Dolby metadata badges on title details",
                            AuroraFlagLabStore.ValueKind.BOOL, "true", "audio"),
                    new AuroraFlagLabStore.FlagPreset(
                            "nf_ab_fast_seek_thumbnails",
                            "Tăng độ nét ảnh xem trước khi tua (Trickplay HD)",
                            "High-Res Trickplay Seek Thumbnails Flag",
                            "Ưu tiên khung hình xem trước sắc nét khi kéo thanh thời gian",
                            "Prefers higher-resolution trickplay preview thumbnails while scrubbing",
                            AuroraFlagLabStore.ValueKind.BOOL, "true", "player"),
                    new AuroraFlagLabStore.FlagPreset(
                            "nf_ab_clean_details_layout",
                            "Bố cục trang chi tiết phim gọn gàng thử nghiệm",
                            "Streamlined Title Details Layout Flag",
                            "Bật bố cục trang chi tiết phim tối giản, ưu tiên tập phim & âm thanh",
                            "Enables streamlined title details layout prioritizing episodes & audio",
                            AuroraFlagLabStore.ValueKind.BOOL, "true", "browse"),
                    new AuroraFlagLabStore.FlagPreset(
                            "nf_ab_subtitle_edge_rendering",
                            "Khử răng cưa & viền sắc nét cho phụ đề",
                            "Enhanced Subtitle Edge Rendering Flag",
                            "Bật cờ kết xuất viền phụ đề mượt hơn trên màn hình OLED/HDR",
                            "Enables crisp subtitle edge rendering flag on OLED/HDR displays",
                            AuroraFlagLabStore.ValueKind.BOOL, "true", "subtitles")
            ));

    private NetflixExperimentsLab() {
    }

    public static boolean isLabActive() {
        return NetflixSettings.isApplied(NetflixPatchFeature.EXPERIMENTS_FLAG_LAB)
                && NetflixSettings.isActive(NetflixPatchFeature.EXPERIMENTS_FLAG_LAB);
    }

    public static boolean resolveBoolean(Context ctx, String key, boolean fallback) {
        if (!isLabActive()) {
            return fallback;
        }
        return AuroraFlagLabStore.resolveBoolean(ctx, APP_ID, key, fallback, "ab_test");
    }

    /** Widevine-L1-safe bytecode hook bridge for Netflix named boolean config getters. */
    public static boolean onNamedBooleanFlag(String key, boolean original) {
        if (!isLabActive() || key == null) {
            return original;
        }
        return AuroraFlagLabStore.resolveBoolean(null, APP_ID, key, original, "ab_test");
    }

    /** Widevine-L1-safe bytecode hook bridge for Netflix named int config getters. */
    public static int onNamedIntFlag(String key, int original) {
        if (!isLabActive() || key == null) {
            return original;
        }
        return (int) AuroraFlagLabStore.resolveLong(null, APP_ID, key, original, "ab_test");
    }

    /** Widevine-L1-safe bytecode hook bridge for Netflix named long config getters. */
    public static long onNamedLongFlag(String key, long original) {
        if (!isLabActive() || key == null) {
            return original;
        }
        return AuroraFlagLabStore.resolveLong(null, APP_ID, key, original, "ab_test");
    }

    /** Widevine-L1-safe bytecode hook bridge for Netflix named string config getters. */
    public static String onNamedStringFlag(String key, String original) {
        if (!isLabActive() || key == null) {
            return original;
        }
        return AuroraFlagLabStore.resolveString(null, APP_ID, key, original, "ab_test");
    }

    /** Zero-extra-register Widevine-L1-safe bytecode hook bridge for Netflix FastProperty `()Z` getters. */
    public static boolean onObjectBooleanFlag(Object receiver, boolean original) {
        if (!isLabActive() || receiver == null) {
            return original;
        }
        String key = "nf:" + receiver.getClass().getSimpleName();
        return AuroraFlagLabStore.resolveBoolean(null, APP_ID, key, original, "fastproperty");
    }

    /** Zero-extra-register Widevine-L1-safe bytecode hook bridge for Netflix FastProperty `()I` getters. */
    public static int onObjectIntFlag(Object receiver, int original) {
        if (!isLabActive() || receiver == null) {
            return original;
        }
        String key = "nf:" + receiver.getClass().getSimpleName();
        return (int) AuroraFlagLabStore.resolveLong(null, APP_ID, key, original, "fastproperty");
    }

    public static void open(Activity activity) {
        AuroraFlagLabStore.registerContext(activity);
        AuroraFlagLabDialog.show(
                activity,
                APP_ID,
                "Netflix A/B Experiments & Flag Lab",
                "Netflix A/B Experiments & Flag Lab",
                0xFFE50914,
                NetflixI18n.isVietnamese(),
                CURATED_PRESETS
        );
    }
}
