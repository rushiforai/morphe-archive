/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/messenger/src/main/java/app/zaxor/extension/messenger/MessengerMobileConfigLab.java
// Java / Android API 26+ / Messenger MobileConfig, Quick Experiments & Internal Developer Lab

package app.zaxor.extension.messenger;

import android.app.Activity;
import android.content.Context;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import app.zaxor.aurora.AuroraFlagLabDialog;
import app.zaxor.aurora.AuroraFlagLabStore;

/**
 * Runtime MobileConfig / Quick Experiments override studio and Internal Developer Activity
 * explorer for Messenger X0R.
 */
@SuppressWarnings("unused")
public final class MessengerMobileConfigLab {

    public static final String APP_ID = "messenger";

    private static final List<AuroraFlagLabStore.FlagPreset> CURATED_PRESETS =
            Collections.unmodifiableList(Arrays.asList(
                    new AuroraFlagLabStore.FlagPreset(
                            "mc_messenger_internal_dev_menu",
                            "Mở cờ Internal Developer / Rage Shake",
                            "Enable Internal Developer / Rage Shake Flag",
                            "Bật cờ menu thử nghiệm nội bộ & chẩn đoán phía client",
                            "Enables client-side internal developer / diagnostic gates",
                            AuroraFlagLabStore.ValueKind.BOOL, "true", "dev"),
                    new AuroraFlagLabStore.FlagPreset(
                            "mc_messenger_qe_live_overrides",
                            "Bật lớp ghi đè Quick Experiments (QE)",
                            "Enable Quick Experiments (QE) Overrides",
                            "Cho phép ghi đè các cờ thí nghiệm Messenger trực tiếp không cần cài lại",
                            "Enables live Quick Experiments flag overrides without repatching",
                            AuroraFlagLabStore.ValueKind.BOOL, "true", "dev"),
                    new AuroraFlagLabStore.FlagPreset(
                            "mc_messenger_hd_media_default_on",
                            "Bật sẵn gửi ảnh/video HD mặc định",
                            "Default HD Photo & Video Upload Flag",
                            "Ưu tiên bật sẵn chế độ gửi media chất lượng HD trong trình chọn ảnh",
                            "Defaults media picker uploads to HD quality when supported",
                            AuroraFlagLabStore.ValueKind.BOOL, "true", "media"),
                    new AuroraFlagLabStore.FlagPreset(
                            "mc_messenger_e2ee_multi_device_lab",
                            "Tối ưu đồng bộ E2EE & đa thiết bị",
                            "E2EE Multi-Device Sync Lab Flag",
                            "Bật cờ thí nghiệm đồng bộ lịch sử chat mã hóa đầu cuối mượt hơn",
                            "Enables client-side E2EE multi-device sync experiment flag",
                            AuroraFlagLabStore.ValueKind.BOOL, "true", "chat"),
                    new AuroraFlagLabStore.FlagPreset(
                            "mc_messenger_extended_edit_window",
                            "Mở rộng cờ sửa tin nhắn & định dạng",
                            "Extended Message Edit & Formatting Flag",
                            "Bật cờ soạn thảo nâng cao & sửa tin nhắn nhanh trong khung chat",
                            "Enables experimental message editing & composer formatting flags",
                            AuroraFlagLabStore.ValueKind.BOOL, "true", "chat"),
                    new AuroraFlagLabStore.FlagPreset(
                            "mc_messenger_notes_music_extended",
                            "Mở rộng ghi chú & nhạc Notes thử nghiệm",
                            "Experimental Notes & Music Flag",
                            "Bật các tùy chọn thử nghiệm mới cho thanh Ghi chú đầu hộp thư",
                            "Enables experimental inbox Notes & Music client flags",
                            AuroraFlagLabStore.ValueKind.BOOL, "true", "inbox"),
                    new AuroraFlagLabStore.FlagPreset(
                            "mc_messenger_av1_video_call_hw",
                            "Ưu tiên codec AV1/HEVC gọi video",
                            "Hardware AV1/HEVC Video Call Flag",
                            "Ưu tiên giải mã/mã hóa phần cứng tiết kiệm pin khi gọi video",
                            "Prefers hardware AV1/HEVC video codec during Messenger calls",
                            AuroraFlagLabStore.ValueKind.BOOL, "true", "calls")
            ));

    private MessengerMobileConfigLab() {
    }

    public static boolean isLabActive() {
        return MessengerSettings.isApplied(MessengerPatchFeature.MOBILECONFIG_DEV_LAB)
                && MessengerSettings.isActive(MessengerPatchFeature.MOBILECONFIG_DEV_LAB);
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
        boolean isVi = !"en".equals(MessengerSettings.getLanguage())
                && ("vi".equals(MessengerSettings.getLanguage())
                || Locale.getDefault().getLanguage().startsWith("vi"));
        AuroraFlagLabDialog.show(
                activity,
                APP_ID,
                "Messenger MobileConfig & Dev Lab",
                "Messenger MobileConfig & Dev Lab",
                0xFF0084FF,
                isVi,
                CURATED_PRESETS
        );
    }
}
