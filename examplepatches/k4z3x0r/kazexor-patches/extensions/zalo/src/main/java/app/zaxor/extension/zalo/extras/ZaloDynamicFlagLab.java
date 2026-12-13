/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/zalo/src/main/java/app/zaxor/extension/zalo/extras/ZaloDynamicFlagLab.java
// Java / Android API 26+ / Dynamic Zalo FeatureConfig Flag Inspector & Dev Activity Lab

package app.zaxor.extension.zalo.extras;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import app.zaxor.aurora.AuroraFlagLabDialog;
import app.zaxor.aurora.AuroraFlagLabStore;

/**
 * Dynamic FeatureConfig / SharedPreferences Flag Inspector for Zalo X0R.
 * Complements the 40 verified static hidden Zalo client flags in {@link ZaloRemoteConfig}
 * by dynamically scanning newly introduced client flags across future Zalo updates.
 */
@SuppressWarnings("unused")
public final class ZaloDynamicFlagLab {

    public static final String APP_ID = "zalo";

    private static final List<AuroraFlagLabStore.FlagPreset> CURATED_PRESETS =
            Collections.unmodifiableList(Arrays.asList(
                    new AuroraFlagLabStore.FlagPreset(
                            "zalo_lab_dynamic_http3_quic",
                            "Ưu tiên giao thức HTTP/3 QUIC động",
                            "Dynamic HTTP/3 QUIC Transport Flag",
                            "Ghi đè cờ vận chuyển HTTP/3 mới phát sinh trong cấu hình Zalo",
                            "Overrides dynamic HTTP/3 QUIC transport config flags in Zalo",
                            AuroraFlagLabStore.ValueKind.BOOL, "true", "network"),
                    new AuroraFlagLabStore.FlagPreset(
                            "zalo_lab_dynamic_camerax_hdr",
                            "Bật pipeline CameraX HDR & độ nét cao",
                            "CameraX HDR & High-Res Pipeline Flag",
                            "Bật cờ CameraX & chất lượng ảnh chụp trực tiếp trong khung chat",
                            "Enables experimental CameraX HDR pipeline flags inside chat camera",
                            AuroraFlagLabStore.ValueKind.BOOL, "true", "camera"),
                    new AuroraFlagLabStore.FlagPreset(
                            "zalo_lab_dynamic_jxl_heic",
                            "Ưu tiên định dạng ảnh thế hệ mới JXL / HEIC",
                            "Next-Gen JXL / HEIC Media Flag",
                            "Bật cờ hỗ trợ định dạng ảnh nén JPEG XL & HEIC cho các bản Zalo mới",
                            "Enables next-generation JPEG XL / HEIC image pipeline flags",
                            AuroraFlagLabStore.ValueKind.BOOL, "true", "media"),
                    new AuroraFlagLabStore.FlagPreset(
                            "zalo_lab_dynamic_live_call_asr",
                            "Phụ đề giọng nói cuộc gọi VoIP (Live ASR)",
                            "VoIP Live Call ASR Captions Flag",
                            "Bật cờ phụ đề giọng nói trực tiếp khi gọi thoại/video VoIP",
                            "Enables experimental live ASR captions during VoIP calls",
                            AuroraFlagLabStore.ValueKind.BOOL, "true", "calls")
            ));

    private ZaloDynamicFlagLab() {
    }

    public static void open(Context context, boolean vietnamese) {
        Activity activity = unwrapActivity(context);
        if (activity == null) {
            return;
        }
        AuroraFlagLabDialog.show(
                activity,
                APP_ID,
                "Zalo Dynamic Flag & Dev Lab",
                "Zalo Dynamic Flag & Dev Lab",
                0xFF0068FF,
                vietnamese,
                CURATED_PRESETS
        );
    }

    private static Activity unwrapActivity(Context ctx) {
        Context cur = ctx;
        int depth = 0;
        while (cur instanceof ContextWrapper && depth++ < 10) {
            if (cur instanceof Activity) {
                return (Activity) cur;
            }
            cur = ((ContextWrapper) cur).getBaseContext();
        }
        return cur instanceof Activity ? (Activity) cur : null;
    }
}
