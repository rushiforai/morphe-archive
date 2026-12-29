package com.waze.gw;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Static labels only. Searching must never instantiate a feature page or start a service. */
final class SettingsCatalog {
    static final class Page {
        final String group, id, icon;
        final String[] keys;
        Page(String group, String id, String icon, String keys) {
            this.group = group;
            this.id = id;
            this.icon = icon;
            this.keys = keys.split(" ");
        }
    }

    static final Page[] PAGES = {
        new Page("display", "float_speedo", "speed",
                "floating_gauge_on_the_map floating_speedometer_on_the_map_drag " +
                "press_and_hold_floatspeedo_to_open bold_the_maximum_minimum_speed_number floating_gauge_size_2 " +
                "map_shortcuts show_the_button_to_open_the upcoming_alert_list show_the_speed_and_upcoming_alert " +
                "upcoming_alert_display_style number_of_alerts_shown alert_list_size icon_size_in_the_list_v2"),
        new Page("display", "map", "map",
                "m3_mode m3_appearance m3_traffic m3_signs m3_gauge m3_guidance accent_color map " +
                "use_alternative_traffic_data show_normal_traffic_green satellite satellite_show satellite_source satellite_token satellite_google_token share_drive_pin oled_map show_the_wazemod_quick_report " +
                "center_the_map_in_landscape show_wme_data_signs_on_the sign_icon_size_on_the_map " +
                "show_wazes_original_speedometer use_the_accent_color_for_the " +
                "wazes_original_gauge_large_limit_sign size_of_wazes_original_speedometer " +
                "size_of_wazes_original_alert_panel guidance_panel_background_opacity guidance_panel_size " +
                "street_name_text_size_on_the preview_navigation always_show_the_vehicle_choice_car"),
        new Page("display", "hud", "dashboard",
                "hud_layout hud_screen_orientation gauge_size_speed_limit_arrow " +
                "mirror_windshield_reflection_by_default"),
        new Page("display", "bubble", "picture_in_picture_alt",
                "traffic_bubble_floating_over_other_apps floating_map_while_navigating_when_not " +
                "alert_rail_v2_on_horizontal_vertical bubble_size bubble_background_opacity tap_the_speed_limit_sign_to"),
        new Page("driving", "alerts", "notifications_active",
                "speed_alerts over_speed_threshold repeat_the_over_speed_alert mute_button_for_the_over_speed " +
                "speed_signs motorcycle_limit speed_limit_sign_style show_the_minimum_speed_sign_on " +
                "recommended_following_distance_sign_on_2 speed_changes_ahead speed_change_ahead_alert " +
                "minimum_speed_drop_for_the_alert alert_sounds sound_mode boost_the_navigation_voice_volume " +
                "navigation_voice_plays_as follows_wazes_sound_mode_silent_when voice_set over_speed_sound " +
                "self_recorded_audio_pack sound_test speed_announcements announce_the_current_speed_limit " +
                "alert_when_speeding navigation_announce_the_next_speed_limit road_alerts " +
                "announce_road_alerts_mod_data read_the_note_of_a_missing_sign_alert " +
                "wme_speed_limit_points_when_driving_without_a_route announce_traffic_light_alerts " +
                "driver_reminders headlight_reminder_5_30_pm_6 break_reminder_after_long_driving_resets " +
                "remind_me_to_rest_after_driving"),
        new Page("driving", "gps", "my_location",
                "gps_satellite_signal gps_satellites gps_used gps_cn0 accuracy last_update " +
                "gps_use_only_one_of_the " +
                "gps_speed_calibration_km_h gps_speed_calibration_add"),
        new Page("driving", "waze_config", "tune",
                "alert_distances camera_alerts camera_sound_even_when_not_speeding " +
                "permanent_hazard_alerts permanent_hazard_sound_on_familiar_routes running_in_the_background " +
                "keep_waze_running_longer_in_the_background keep_running_for close_waze_after_arriving " +
                "close_after privacy block_ads block_analytics_and_crash_reports alert_distance_police " +
                "alert_distance_speed_cameras alert_distance_hazards alert_distance_crashes " +
                "alert_distance_traffic_jams alert_distance_blocked_lanes alert_distance_zones_on_streets " +
                "alert_distance_zones_on_highways alert_distance_zones_on_freeways " +
                "least_distance_between_two_alerts"),
        new Page("driving", "black_box", "route",
                "save_the_trip_black_box last_10_trips"),
        new Page("connections", "auto", "android_auto",
                "android_auto_connection always_show_the_current_street_when_free destination_suggestion_widget " +
                "satellite_auto keep_the_map_on_the_phone close_the_app_when_android_auto android_auto_speedometer " +
                "speedometer_on_android_auto android_auto_gauge_position android_auto_gauge_size " +
                "bold_the_maximum_minimum_speed_number upcoming_alert_list upcoming_alert_list_on_android_auto " +
                "alert_list_style_on_android_auto number_of_alerts_shown_on_android " +
                "alert_list_position_on_android_auto android_auto_alert_list_size android_auto_over_speed " +
                "effect_level_on_android_auto"),
        new Page("connections", "device", "bluetooth",
                "m3_device_hint turn_on_wazemod_hud choose_a_device choose_a_usb_device baud_rate " +
                "hud_ip_address_hostname websocket_port websocket_path enable_payload_logging_debug_only"),
        new Page("connections", "apps", "apps",
                "m3_apps_hint"),
        new Page("connections", "xadas", "xadas",
                "real_distance_to_the_vehicle_ahead preview distance_alert when_to_show_the_distance_alert " +
                "alert_sounds alert_effect show_distance show_on_hud show_on_the_traffic_bubble " +
                "show_on_android_auto"),
        new Page("system", "updates", "system_update",
                "map_data " +
                "settings_backup export_mod_settings import_mod_settings mod_language interface_language " +
                "voice_language load_a_language_file export_a_template_file"),
        new Page("system", "diagnostics", "bug_report",
                "logging_status privacy choose_the_report_to_export export_errors export_logcat " +
                "export_network_log export_all_recommended"),
        new Page("system", "about", "info",
                "waze_mod_version build original_waze support_via_qr_code")
    };

    static String tr(String key) { return I18n.tr("settings.m3_" + key); }

    static String fold(String term) {
        return Normalizer.normalize(term.toLowerCase(Locale.ROOT).replace('đ','d'), Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "").replaceAll("[^\\p{L}\\p{N}]+", " ").trim();
    }

    static final class Result {
        final Page page;
        final String key, label, keywords;

        Result(Page page, String key, String label) {
            this.page = page;
            this.key = key;
            this.label = label;
            String aliases = "";
            switch (key) {
                case "boost_the_navigation_voice_volume": aliases = "tang am khuech dai am thanh 20 db volume boost"; break;
                case "satellite": case "satellite_source": aliases = "ve tinh mapbox satellite google maps"; break;
                case "satellite_auto": aliases = "android auto aa ve tinh mapbox satellite google maps"; break;
                case "satellite_google_token": aliases = "google map tiles api key"; break;
                case "use_alternative_traffic_data": aliases = "ket xe tac duong giao thong google maps traffic"; break;
                case "bubble_background_opacity": aliases = "do mo trong suot bong bong transparency"; break;
                case "oled_map": aliases = "amoled nen den ban dem night map black"; break;
                case "show_normal_traffic_green": aliases = "duong xanh thong thoang"; break;
                case "gps_satellite_signal": aliases = "gps gnss signal level muc tin hieu"; break;
                case "gps_cn0": aliases = "c/n0 cn0 db-hz"; break;
                case "show_wme_data_signs_on_the": aliases = "wme"; break;
                case "export_logcat": aliases = "logcat nhat ky log"; break;
                case "press_and_hold_floatspeedo_to_open": aliases = "floatspeedo"; break;
                case "m3_mode": aliases = "sang toi ban dem light dark theme"; break;
                case "m3_apps_hint": aliases = "chay ngam cap quyen google maps background"; break;
                case "m3_device_hint": aliases = "hud link serial bluetooth wifi usb"; break;
                case "save_the_trip_black_box": aliases = "trip recording black box data gpx ghi hanh trinh lich su"; break;
                case "support_via_qr_code": aliases = "donate ung ho"; break;
                default: break;
            }
            keywords = fold(label + " " + aliases + " " + key);
        }

        boolean matches(String[] terms) {
            for (String token : terms) if (!keywords.contains(token)) return false;
            return true;
        }

        int tab() {
            switch (key) {
                case "choose_a_device": return 0;
                case "hud_ip_address_hostname":
                case "websocket_port":
                case "websocket_path": return 2;
                case "choose_a_usb_device":
                case "baud_rate": return 3;
                default: return -1;
            }
        }
    }

    static List<Result> index(java.util.function.Function<String,String> title, boolean canReport) {
        List<Result> results = new ArrayList<>();
        boolean vn = Region.inVietnam();
        for (Page p : PAGES) {
            String name = title.apply(p.id);
            results.add(new Result(p, "", name));
            for (String key : p.keys) {
                if (!vn && (key.equals("support_via_qr_code") || key.equals("motorcycle_limit") || key.equals("show_the_minimum_speed_sign_on"))) continue;
                if (!canReport && (key.equals("show_the_wazemod_quick_report")
                        || key.equals("tap_the_speed_limit_sign_to"))) continue;
                if (vn && key.equals("alert_distance_police")) continue;
                String label = I18n.tr("settings." + key);
                if (label != null && !label.isEmpty() && !label.equals(name) && !label.contains("{0}"))
                    results.add(new Result(p, key, label));
            }
        }
        return results;
    }

    private SettingsCatalog() {}
}
