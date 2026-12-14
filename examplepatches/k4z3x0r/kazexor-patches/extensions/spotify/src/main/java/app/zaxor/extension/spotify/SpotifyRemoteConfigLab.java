/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/spotify/src/main/java/app/zaxor/extension/spotify/SpotifyRemoteConfigLab.java
// Java / Android API 26+ / Spotify Dynamic Remote Config & Hidden Flags Explorer

package app.zaxor.extension.spotify;

import android.app.Activity;
import android.content.Context;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import app.zaxor.aurora.AuroraFlagLabDialog;
import app.zaxor.aurora.AuroraFlagLabStore;

/**
 * Privacy-guarded dynamic Remote Config / Feature Flag inspector and live override studio
 * for Spotify X0R.
 */
@SuppressWarnings("unused")
public final class SpotifyRemoteConfigLab {

    public static final String APP_ID = "spotify";

    private static final List<AuroraFlagLabStore.FlagPreset> CURATED_PRESETS =
            Collections.unmodifiableList(Arrays.asList(
                    new AuroraFlagLabStore.FlagPreset(
                            "spotify_rc_enhanced_lyrics_translation",
                            "Mở cờ Dịch lời bài hát & Lyrics đa ngôn ngữ",
                            "Enhanced Multi-Language Lyrics Translation Flag",
                            "Bật cờ hiển thị bản dịch và phát âm lời bài hát thử nghiệm",
                            "Enables experimental translated & romanized lyrics client flags",
                            AuroraFlagLabStore.ValueKind.BOOL, "true", "lyrics"),
                    new AuroraFlagLabStore.FlagPreset(
                            "spotify_rc_compact_library_grid",
                            "Chế độ lưới Thư viện mật độ cao",
                            "High-Density Compact Library Grid Flag",
                            "Hiển thị nhiều playlist hơn trên một màn hình Thư viện",
                            "Enables compact high-density Your Library grid layout flag",
                            AuroraFlagLabStore.ValueKind.BOOL, "true", "library"),
                    new AuroraFlagLabStore.FlagPreset(
                            "spotify_rc_car_thing_modern_ui",
                            "Giao diện Xe hơi (Car Mode) cải tiến",
                            "Enhanced Car Mode UI Experiment Flag",
                            "Bật giao diện nút lớn tối giản khi kết nối Bluetooth ô tô",
                            "Enables enhanced large-button Car Mode UI experiment flag",
                            AuroraFlagLabStore.ValueKind.BOOL, "true", "car"),
                    new AuroraFlagLabStore.FlagPreset(
                            "spotify_rc_lossless_indicator_ui",
                            "Hiển thị huy hiệu chuẩn âm thanh trong trình phát",
                            "Audio Quality & Bitrate Badge UI Flag",
                            "Hiển thị thông tin chất lượng luồng phát ngay trên giao diện Now Playing",
                            "Enables client-side audio quality badge indicator in Now Playing UI",
                            AuroraFlagLabStore.ValueKind.BOOL, "true", "audio"),
                    new AuroraFlagLabStore.FlagPreset(
                            "spotify_rc_queue_swipe_actions",
                            "Cử chỉ vuốt nhanh trong hàng đợi phát",
                            "Quick Swipe Actions in Play Queue Flag",
                            "Bật cờ vuốt trái/phải để xếp hàng hoặc xóa nhanh bài trong Queue",
                            "Enables swipe-to-queue and swipe-to-remove gestures in Play Queue",
                            AuroraFlagLabStore.ValueKind.BOOL, "true", "playback"),
                    new AuroraFlagLabStore.FlagPreset(
                            "spotify_rc_sleep_timer_end_of_episode",
                            "Mở rộng tùy chọn Hẹn giờ ngủ cuối chương",
                            "Extended End-of-Chapter Sleep Timer Flag",
                            "Bật tùy chọn dừng phát chính xác vào cuối tập/chương podcast",
                            "Enables end-of-chapter sleep timer precision flag",
                            AuroraFlagLabStore.ValueKind.BOOL, "true", "playback")
            ));

    private SpotifyRemoteConfigLab() {
    }

    public static boolean isLabActive() {
        return SpotifySettings.isApplied(SpotifyPatchFeature.REMOTE_CONFIG_FLAG_LAB)
                && SpotifySettings.isFeatureActive(SpotifyPatchFeature.REMOTE_CONFIG_FLAG_LAB);
    }

    public static boolean resolveBoolean(Context ctx, String key, boolean fallback) {
        if (!isLabActive()) {
            return fallback;
        }
        return AuroraFlagLabStore.resolveBoolean(ctx, APP_ID, key, fallback, "remote_config");
    }

    /** Bytecode hook bridge for Spotify RemoteConfiguration `(Ljava/lang/String;Z)Z` getters. */
    public static boolean onNamedBooleanFlag(String key, boolean original) {
        if (!isLabActive() || key == null) {
            return original;
        }
        return AuroraFlagLabStore.resolveBoolean(null, APP_ID, key, original, "remote_config");
    }

    /** Bytecode hook bridge for Spotify RemoteConfiguration `(Ljava/lang/String;I)I` getters. */
    public static int onNamedIntFlag(String key, int original) {
        if (!isLabActive() || key == null) {
            return original;
        }
        return (int) AuroraFlagLabStore.resolveLong(null, APP_ID, key, original, "remote_config");
    }

    /** Bytecode hook bridge for Spotify RemoteConfiguration `(Ljava/lang/String;J)J` getters. */
    public static long onNamedLongFlag(String key, long original) {
        if (!isLabActive() || key == null) {
            return original;
        }
        return AuroraFlagLabStore.resolveLong(null, APP_ID, key, original, "remote_config");
    }

    /** Bytecode hook bridge for Spotify RemoteConfiguration `(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;` getters. */
    public static String onNamedStringFlag(String key, String original) {
        if (!isLabActive() || key == null) {
            return original;
        }
        return AuroraFlagLabStore.resolveString(null, APP_ID, key, original, "remote_config");
    }

    /** Zero-extra-register bytecode hook bridge for Spotify `()Z` Property getters. */
    public static boolean onObjectBooleanFlag(Object receiver, boolean original) {
        if (!isLabActive() || receiver == null) {
            return original;
        }
        String key = "sp:" + receiver.getClass().getSimpleName();
        return AuroraFlagLabStore.resolveBoolean(null, APP_ID, key, original, "remote_config");
    }

    /** Zero-extra-register bytecode hook bridge for Spotify `()I` Property getters. */
    public static int onObjectIntFlag(Object receiver, int original) {
        if (!isLabActive() || receiver == null) {
            return original;
        }
        String key = "sp:" + receiver.getClass().getSimpleName();
        return (int) AuroraFlagLabStore.resolveLong(null, APP_ID, key, original, "remote_config");
    }

    public static void open(Activity activity, boolean isVi) {
        AuroraFlagLabStore.registerContext(activity);
        AuroraFlagLabDialog.show(
                activity,
                APP_ID,
                "Spotify Remote Config & Flag Lab",
                "Spotify Remote Config & Flag Lab",
                0xFF1DB954,
                isVi,
                CURATED_PRESETS
        );
    }
}
