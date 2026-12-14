/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/maps/src/main/java/app/zaxor/extension/maps/MapsPhenotypeLab.java
// Java / Android API 26+ / Google Maps Dynamic Phenotype & Hidden Features Lab

package app.zaxor.extension.maps;

import android.app.Activity;
import android.content.Context;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import app.zaxor.aurora.AuroraFlagLabDialog;
import app.zaxor.aurora.AuroraFlagLabStore;

/**
 * Live Phenotype / GServices flag scanner, override studio, and internal Developer Activity
 * launcher for Google Maps X0R.
 */
@SuppressWarnings("unused")
public final class MapsPhenotypeLab {

    public static final String APP_ID = "maps";

    private static final List<AuroraFlagLabStore.FlagPreset> CURATED_PRESETS =
            Collections.unmodifiableList(Arrays.asList(
                    new AuroraFlagLabStore.FlagPreset(
                            "maps_phenotype_3d_buildings_nav",
                            "Hiển thị tòa nhà 3D khi dẫn đường",
                            "3D Buildings During Navigation Flag",
                            "Bật cờ hiển thị khối tòa nhà 3D nổi trực tiếp trong chế độ chỉ đường",
                            "Enables experimental 3D building extrusions during turn-by-turn navigation",
                            AuroraFlagLabStore.ValueKind.BOOL, "true", "navigation"),
                    new AuroraFlagLabStore.FlagPreset(
                            "maps_phenotype_immersive_view_preview",
                            "Mở cờ Immersive View & Xem trước tuyến đường 3D",
                            "Immersive View & 3D Route Preview Flag",
                            "Bật cờ trải nghiệm xem trước tuyến đường 3D mô phỏng thời tiết/ánh sáng",
                            "Enables client-side Immersive View & 3D route preview experiment",
                            AuroraFlagLabStore.ValueKind.BOOL, "true", "3d"),
                    new AuroraFlagLabStore.FlagPreset(
                            "maps_phenotype_enhanced_lane_guidance",
                            "Chỉ dẫn làn đường & vạch kẻ chi tiết (Enhanced Lanes)",
                            "Enhanced Lane Guidance & Crosswalks Flag",
                            "Bật cờ hiển thị chi tiết làn đường, vạch sang đường và đảo giao thông",
                            "Enables detailed lane markings, crosswalks, and median geometry flags",
                            AuroraFlagLabStore.ValueKind.BOOL, "true", "navigation"),
                    new AuroraFlagLabStore.FlagPreset(
                            "maps_phenotype_glanceable_directions",
                            "Chỉ dẫn trực tiếp ngoài màn hình khóa (Glanceable)",
                            "Glanceable Lockscreen Directions Flag",
                            "Bật cờ cập nhật tiến độ quãng đường thời gian thực không cần bấm Bắt đầu",
                            "Enables live Glanceable Directions ETA progress updates",
                            AuroraFlagLabStore.ValueKind.BOOL, "true", "navigation"),
                    new AuroraFlagLabStore.FlagPreset(
                            "maps_phenotype_weather_aqi_chip",
                            "Hiển thị thẻ Thời tiết & Chỉ số AQI trên bản đồ",
                            "Map Weather & Air Quality (AQI) Chip Flag",
                            "Bật thẻ nhiệt độ & chất lượng không khí nổi góc bản đồ",
                            "Enables floating Weather & Air Quality (AQI) overlay chip on map",
                            AuroraFlagLabStore.ValueKind.BOOL, "true", "overlay"),
                    new AuroraFlagLabStore.FlagPreset(
                            "maps_phenotype_ev_live_chargers",
                            "Hiển thị trạm sạc EV & công suất trực tiếp",
                            "Live EV Charger Availability & Speed Flag",
                            "Bật cờ hiển thị tình trạng cổng sạc xe điện ngay trên bản đồ",
                            "Enables live EV charging station port availability overlays",
                            AuroraFlagLabStore.ValueKind.BOOL, "true", "ev")
            ));

    private MapsPhenotypeLab() {
    }

    public static boolean isLabActive() {
        return ZaxorMapsPrefs.phenotypeLabPatched() && !ZaxorMapsPrefs.MASTER_PAUSED;
    }

    public static boolean resolveBoolean(Context ctx, String key, boolean fallback) {
        if (!isLabActive()) {
            return fallback;
        }
        return AuroraFlagLabStore.resolveBoolean(ctx, APP_ID, key, fallback, "phenotype");
    }

    /** Bytecode hook bridge for Google Maps Phenotype / GServices boolean getters. */
    public static boolean onNamedBooleanFlag(String key, boolean original) {
        if (!isLabActive() || key == null) {
            return original;
        }
        return AuroraFlagLabStore.resolveBoolean(null, APP_ID, key, original, "phenotype");
    }

    /** Bytecode hook bridge for Google Maps Phenotype / GServices int getters. */
    public static int onNamedIntFlag(String key, int original) {
        if (!isLabActive() || key == null) {
            return original;
        }
        return (int) AuroraFlagLabStore.resolveLong(null, APP_ID, key, original, "phenotype");
    }

    /** Bytecode hook bridge for Google Maps Phenotype / GServices long getters. */
    public static long onNamedLongFlag(String key, long original) {
        if (!isLabActive() || key == null) {
            return original;
        }
        return AuroraFlagLabStore.resolveLong(null, APP_ID, key, original, "phenotype");
    }

    /** Bytecode hook bridge for Google Maps Phenotype / GServices string getters. */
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
                "Maps Phenotype & Hidden Features Lab",
                "Maps Phenotype & Hidden Features Lab",
                0xFF14B8A6,
                isVi,
                CURATED_PRESETS
        );
    }
}
