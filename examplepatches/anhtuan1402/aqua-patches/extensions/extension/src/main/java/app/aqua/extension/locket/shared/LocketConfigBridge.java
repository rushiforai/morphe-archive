package app.aqua.extension.locket.shared;

import java.util.Map;

import app.aqua.extension.locket.settings.LocketSettings;

/**
 * Injects Aqua Patches overrides into Locket's native Remote Config snapshot map
 * right before Lq85.<init>(long, Map) constructs the immutable config object.
 */
@SuppressWarnings("unused")
public final class LocketConfigBridge {

    private static final String ALL_OVERLAYS_JSON =
        "[\"color_palette\",\"poll\",\"weather\",\"location\",\"music\","
            + "\"music_recognition\",\"time\",\"link\",\"product\",\"review\","
            + "\"breaking_news\",\"locket_count\",\"quote\",\"standard\","
            + "\"static_content\",\"status\",\"streak\",\"star_sign\"]";

    private static final String ALL_SHARE_DESTINATIONS_JSON =
        "{\"destinations\":[\"InstagramDirectMessages\",\"SnapchatMessages\",\"Messages\","
            + "\"WhatsApp\",\"Telegram\",\"Messenger\",\"Line\",\"KakaoTalk\",\"Zalo\","
            + "\"InstagramStories\"],\"link\":\"invite\"}";

    private LocketConfigBridge() { }

    public static void applyConfigConstants(Map<String, String> map) {
        if (map == null) return;
        try {
            if (LocketSettings.captionPatchRegistered() && LocketSettings.getBool("studio_music", true)) {
                map.put("android_music_caption_send_enabled", "true");
            }
            if (LocketSettings.isGoldUnlocked()) {
                map.put("android_gold_subscription_override", "true");
                map.put("android_upsell_features", "{}");
            }
            if (LocketSettings.isHideGoldButtonEnabled()) {
                map.put("android_subscribe_gold_button_enabled", "false");
            }
            if (LocketSettings.isYearOfHorseIconEnabled()) {
                map.put("android_year_of_the_horse_icon_enabled", "true");
            }
            if (LocketSettings.isAllOverlaysUnlocked()) {
                map.put("android_overlay_items_enabled", ALL_OVERLAYS_JSON);
            }
            if (LocketSettings.isCatchUpUnlocked()) {
                map.put("android_catch_up_enabled", "true");
            }
            if (LocketSettings.isAllShareDestinationsUnlocked()) {
                map.put("android_history_share_config", ALL_SHARE_DESTINATIONS_JSON);
            }

            // Ads & clutter
            if (LocketSettings.isHistoryAdsDisabled()) {
                map.put("android_history_ads_enabled", "false");
                map.put("android_history_ads_debug_mode", "false");
            }
            if (LocketSettings.isHideUpsellClutterEnabled()) {
                map.put("feature_discovery_popup_config", "");
                map.put("rewarded_referrals_popup_config", "");
                map.put("android_store_review_send", "false");
                map.put("android_username_tip_enabled", "false");
                map.put("caption_interaction_tips_enabled", "false");
                map.put("android_qr_code_discovery_tooltips_enabled", "false");
            }
            if (LocketSettings.isTelemetryDisabled()) {
                map.put("android_v2_sentry_sample_rate", "0");
                map.put("android_send_debug_info", "false");
            }
            if (LocketSettings.isRemindersDisabled()) {
                map.put("daily_reminder_config", "");
            }

            // Camera & Media
            if (LocketSettings.cameraPatchRegistered()) {
                int maxSec = LocketSettings.getLongerVideoSec();
                if (maxSec > 5) {
                    map.put("android_camera_video_recording", "true");
                }
                if (LocketSettings.isHighQualityMediaEnabled()) {
                    map.put("android_upload_use_webp_thumbnail", "false");
                    map.put("android_upload_thumbnail_image_size", "1080");
                    map.put("android_upload_thumbnail_image_quality", "98");
                }
                if (LocketSettings.isHapticsDisabled()) {
                    map.put("android_haptics_enabled", "false");
                }
                if (LocketSettings.isDefaultBackCameraEnabled()) {
                    map.put("android_back_camera", "true");
                }
                if (LocketSettings.isUltrawideEnabled()) {
                    map.put("android_standalone_ultrawide_enabled", "true");
                }
            }
        } catch (UnsupportedOperationException ignored) {
        }
    }

    /**
     * Converts a 40-char hex SHA-1 string to a 20-byte digest for X-Android-Cert spoofing
     * so Firebase Auth & Google Sign-In accept requests from repackaged builds.
     */
    public static byte[] sha1FromHex(String hex) {
        byte[] digest = new byte[20];
        for (int i = 0; i < digest.length; i++) {
            int high = Character.digit(hex.charAt(i * 2), 16);
            int low = Character.digit(hex.charAt(i * 2 + 1), 16);
            digest[i] = (byte) ((high << 4) | low);
        }
        return digest;
    }
}
