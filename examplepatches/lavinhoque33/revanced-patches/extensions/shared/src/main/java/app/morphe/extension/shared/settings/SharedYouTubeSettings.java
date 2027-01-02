// Modified by lavin33, 2026-12-04.
package app.morphe.extension.shared.settings;

import static java.lang.Boolean.FALSE;
import static java.lang.Boolean.TRUE;
import static app.morphe.extension.shared.utils.StringRef.sf;
import static app.morphe.extension.shared.settings.Setting.migrateOldSettingToNew;
import static app.morphe.extension.shared.settings.Setting.parent;
import static app.morphe.extension.shared.settings.Setting.parentInverted;
import static app.morphe.extension.shared.settings.Setting.parentsAll;

import app.morphe.extension.shared.settings.preference.SeekBarPreference;
import app.morphe.extension.shared.settings.preference.SeekBarPreference.SeekBarConfig;
import app.morphe.extension.shared.patches.PatchStatus;
import app.morphe.extension.shared.patches.SkipSilencePatch.MinimumPause;
import app.morphe.extension.shared.patches.PoTokenProviderPatch.PoTokenProviderAvailability;
import app.morphe.extension.shared.patches.SkipSilencePatch;
import app.morphe.extension.shared.patches.VideoEffectPresets;
import app.morphe.extension.shared.patches.glassmenus.GlassMenusPatch.GlassMenusAvailability;
import app.morphe.extension.shared.patches.glassmenus.GlassVideoRate;
import app.morphe.extension.shared.spoof.SpoofVideoStreamsPatch;
import app.morphe.extension.shared.spoof.SpoofVideoStreamsPatch.SpoofVideoStreamsAvailability;
import app.morphe.extension.shared.spoof.SpoofVideoStreamsPatch.JavaScriptClientAvailability;
import app.morphe.extension.shared.spoof.js.JavaScriptVariant;
import app.morphe.extension.shared.patches.BaseAppRefreshRatePatch.AppRefreshType;
import app.morphe.extension.shared.patches.BaseAppRefreshRatePatch.RefreshRateType;
import app.morphe.extension.shared.patches.CommentTranslatePatch;
import app.morphe.extension.shared.patches.CustomBrandingPatch;
import app.morphe.extension.shared.patches.CustomBrandingSplashSelection;
import app.morphe.extension.shared.patches.font.CustomFontPatch.FontSource;
import app.morphe.extension.shared.translation.ChatTranslator.TranslationProvider;

/**
 * Settings shared by YouTube and YouTube Music.
 * <p>
 * To ensure this class is loaded when the UI is created, app specific setting bundles should extend
 * or reference this class.
 */
public class SharedYouTubeSettings extends BaseSettings {
    public static final StringSetting PATCHES_UPDATE_NOTICE = new StringSetting(
            "revanced_patches_update_notice",
            app.morphe.extension.shared.patches.PatchesUpdateData.defaultChannel(PatchStatus.PatchVersion()));
    public static final StringSetting PATCHES_UPDATE_LAST_AUTOMATIC_CHECK = new StringSetting(
            "revanced_patches_update_last_automatic_check", "", false, false);
    public static final StringSetting PATCHES_UPDATE_SKIPPED_VERSIONS = new StringSetting(
            "revanced_patches_update_skipped_versions", "", false, false);

    public static final StringSetting DISABLED_FEATURE_FLAGS = new StringSetting(
            "morphe_disabled_feature_flags", "", true, parent(DEBUG));
    public static final StringSetting FORCED_FEATURE_FLAGS = new StringSetting(
            "morphe_forced_feature_flags", "", true, parent(DEBUG));
    public static final StringSetting FEATURE_FLAGS_BISECT = new StringSetting(
            "morphe_feature_flags_bisect", "", false, false, null, parent(DEBUG));

    // Network proxy.
    // Spoof video streams makes requests while settings load, so the proxy settings come first.
    public static final BooleanSetting PROXY_ENABLED = new BooleanSetting(
            "morphe_proxy_enabled", FALSE, true);
    public static final StringSetting PROXY_HOST = new StringSetting(
            "morphe_proxy_host", "", true, parent(PROXY_ENABLED));
    public static final IntegerSetting PROXY_PORT = new IntegerSetting(
            "morphe_proxy_port", 8080, true, parent(PROXY_ENABLED));
    public static final BooleanSetting PROXY_HTTPS = new BooleanSetting(
            "morphe_proxy_https", FALSE, true, parent(PROXY_ENABLED));
    public static final BooleanSetting PROXY_AUTH_ENABLED = new BooleanSetting(
            "morphe_proxy_auth_enabled", FALSE, true, parent(PROXY_ENABLED));
    public static final StringSetting PROXY_AUTH_USERNAME = new StringSetting(
            "morphe_proxy_auth_username", "", true, parent(PROXY_AUTH_ENABLED));
    /** Not exported with the other settings. */
    public static final StringSetting PROXY_AUTH_PASSWORD = new StringSetting(
            "morphe_proxy_auth_password", "", true, false, null, parent(PROXY_AUTH_ENABLED));
    public static final BooleanSetting PROXY_ALLOW_DIRECT_FALLBACK = new BooleanSetting(
            "morphe_proxy_allow_direct_fallback", FALSE, true, parent(PROXY_ENABLED));
    public static final IntegerSetting SETTINGS_NEW_INDICATOR_DAYS = new IntegerSetting("morphe_settings_new_indicator_days", 3);

    /** Name shown for the RVX settings entry: a preset value or a name entered by the user. */
    public static final StringSetting SETTINGS_NAME = new StringSetting(
            "morphe_settings_name", "DEFAULT", true);

    public static final StringSetting CUSTOM_BRANDING_ICON = new StringSetting(
            "morphe_custom_branding_icon", CustomBrandingPatch.getDefaultIconStyle(), true);

    /**
     * Splash artwork, independent of the launcher icon: {@link CustomBrandingSplashSelection#SAME_AS_APP_ICON},
     * the app's own splash, or a pack that the patch kept.
     */
    public static final StringSetting CUSTOM_BRANDING_SPLASH_ICON = new StringSetting(
            "morphe_custom_branding_splash_icon", CustomBrandingSplashSelection.SAME_AS_APP_ICON, true);

    public static final IntegerSetting CUSTOM_BRANDING_NAME = new IntegerSetting(
            "morphe_custom_branding_name", CustomBrandingPatch.getDefaultAppNameIndex(), true);

    /** Uses the selected animation as Android 12's native splash instead of the controllable overlay. */
    public static final BooleanSetting CUSTOM_BRANDING_USE_AS_SYSTEM_SPLASH = new BooleanSetting(
            "morphe_custom_branding_use_as_system_splash", FALSE, true);

    /** Percentage applied to the selected custom splash drawable while its animation runs. */
    public static final IntegerSetting CUSTOM_BRANDING_SPLASH_ANIMATION_SIZE = new IntegerSetting(
            "morphe_custom_branding_splash_animation_size", 100, true,
            new Setting.SliderConfig(25, 200, 5, "%"),
            parentInverted(CUSTOM_BRANDING_USE_AS_SYSTEM_SPLASH));

    public static final BooleanSetting CUSTOM_BRANDING_APPLY_TO_RVX_SETTINGS = new BooleanSetting(
            "morphe_custom_branding_apply_to_rvx_settings",
            !"original".equals(CustomBrandingPatch.getDefaultIconStyle()), true);

    public static final BooleanSetting IGNORE_AUDIO_FOCUS = new BooleanSetting(
            "morphe_ignore_audio_focus", FALSE, true, PatchStatus.IgnoreAudioFocus(),
            "morphe_ignore_audio_focus_dialog", PatchStatus::IgnoreAudioFocus);

    // Previously saved preferences must not disable the native interruption options in a build without the patch.
    protected static final Setting.Availability USE_AUDIO_FOCUS =
            PatchStatus.IgnoreAudioFocus() ? parentInverted(IGNORE_AUDIO_FOCUS) : null;

    public static final BooleanSetting SKIP_SILENCE = new BooleanSetting("morphe_skip_silence", FALSE, true);
    public static final EnumSetting<MinimumPause> SKIP_SILENCE_MINIMUM_PAUSE = new EnumSetting<>("morphe_skip_silence_minimum_pause", MinimumPause.MS_700, true, parent(SKIP_SILENCE));

    /**
     * Name of the selected effect of {@link #VIDEO_EFFECTS_CUSTOM}, or empty for no effect.
     */
    public static final StringSetting VIDEO_EFFECT = new StringSetting("morphe_video_effect", "");
    public static final StringSetting VIDEO_EFFECTS_CUSTOM = new StringSetting(
            "morphe_video_effects_custom", VideoEffectPresets.DEFAULT_CUSTOM_EFFECTS);

    public static final BooleanSetting FORCE_ORIGINAL_AUDIO = new BooleanSetting("morphe_force_original_audio", TRUE, true);

    public static final BooleanSetting LIVESTREAM_DVR = new BooleanSetting("morphe_livestream_dvr", FALSE, true);
    public static final BooleanSetting EXPAND_LIVESTREAM_DVR_DURATION = new BooleanSetting("morphe_expand_livestream_dvr_duration", FALSE, true);

    // GmsCore.
    public static final BooleanSetting GMS_CORE_REMOTE_AUTH = new BooleanSetting("morphe_gms_core_remote_auth", TRUE, true);

    public static final BooleanSetting SPOOF_VIDEO_STREAMS = new BooleanSetting(
            "morphe_spoof_video_streams",
            PatchStatus.GmsCoreSupport(),
            true,
            "morphe_spoof_video_streams_user_dialog_message",
            new SpoofVideoStreamsAvailability());
    public static final BooleanSetting SPOOF_VIDEO_STREAMS_STATS_FOR_NERDS = new BooleanSetting("morphe_spoof_video_streams_stats_for_nerds", TRUE, parent(SPOOF_VIDEO_STREAMS));
    public static final EnumSetting<JavaScriptVariant> SPOOF_VIDEO_STREAMS_PLAYER_JS_VARIANT = new EnumSetting<>("morphe_spoof_video_streams_player_js_variant", JavaScriptVariant.HOUSE_BRAND, true,
            new JavaScriptClientAvailability());
    public static final StringSetting SPOOF_VIDEO_STREAMS_PLAYER_JS_HASH_VALUE = new StringSetting("morphe_spoof_video_streams_player_js_hash_value", "", true, false);
    public static final LongSetting SPOOF_VIDEO_STREAMS_PLAYER_JS_SAVED_MILLISECONDS = new LongSetting("morphe_spoof_video_streams_player_js_saved_milliseconds", -1L, false, false);
    public static final StringSetting OAUTH2_REFRESH_TOKEN = new StringSetting("morphe_oauth2_refresh_token", "", false, false);
    public static final StringSetting SPOOF_VIDEO_STREAMS_CLIENT_IDS = new StringSetting("morphe_spoof_video_streams_clent_id", "", false, false);
    public static final BooleanSetting SPOOF_VIDEO_STREAMS_CLIENT_FAILING_DIALOG = new BooleanSetting("morphe_spoof_video_streams_client_failing_dialog", FALSE, false, false);
    public static final LongSetting SPOOF_VIDEO_STREAMS_CLIENT_FAILING_DIALOG_LAST_SHOWN = new LongSetting("morphe_spoof_video_streams_client_failing_dialog_last_shown", 0L, false, false);
    public static final BooleanSetting SPOOF_VIDEO_STREAMS_WEBVIEW_DIALOG =
            new BooleanSetting("morphe_spoof_video_streams_webview_dialog", TRUE, false, false);

    public static final BooleanSetting POTOKEN_PROVIDER = new BooleanSetting(
            "morphe_potoken_provider",
            PatchStatus.GmsCoreSupport() && PatchStatus.PoTokenProvider()
                    && !SpoofVideoStreamsPatch.isPatchIncluded(),
            true,
            "morphe_external_potoken_provider_user_dialog_message",
            new PoTokenProviderAvailability());

    public static final BooleanSetting SANITIZE_SHARING_LINKS = new BooleanSetting("morphe_sanitize_sharing_links", TRUE);
    public static final BooleanSetting REPLACE_MUSIC_LINKS_WITH_YOUTUBE = new BooleanSetting("morphe_replace_music_with_youtube", FALSE);
    public static final BooleanSetting REPLACE_LINKS_WITH_SHORTENER = new BooleanSetting("morphe_replace_links_with_shortener", FALSE);

    public static final StringSetting APP_REFRESH_RATE = new StringSetting("morphe_app_refresh_rate", "DEFAULT", true);
    public static final EnumSetting<AppRefreshType> APP_REFRESH_RATE_TYPE = new EnumSetting<>("morphe_app_refresh_rate_type", AppRefreshType.ALWAYS, true, new RefreshRateType());

    private static final GlassMenusAvailability GLASS_MENUS_AVAILABILITY = new GlassMenusAvailability();
    public static final BooleanSetting GLASS_MENUS = new BooleanSetting(
            "morphe_glass_menus", FALSE, false, GLASS_MENUS_AVAILABILITY);
    public static final IntegerSetting GLASS_MENUS_OPACITY = new IntegerSetting(
            "morphe_glass_menus_opacity", 30, false, parentsAll(parent(GLASS_MENUS), GLASS_MENUS_AVAILABILITY));
    public static final IntegerSetting GLASS_MENUS_BLUR = new IntegerSetting(
            "morphe_glass_menus_blur", 24, false, parentsAll(parent(GLASS_MENUS), GLASS_MENUS_AVAILABILITY));
    public static final IntegerSetting GLASS_MENUS_DIM = new IntegerSetting(
            "morphe_glass_menus_dim", 20, false, parentsAll(parent(GLASS_MENUS), GLASS_MENUS_AVAILABILITY));
    /** Frosts the YouTube snack bars. A restart applies it, because the snack bars are themed when they are built. */
    public static final BooleanSetting GLASS_SNACKBARS = new BooleanSetting(
            "morphe_glass_snackbars", TRUE, true, parentsAll(parent(GLASS_MENUS), GLASS_MENUS_AVAILABILITY));
    public static final BooleanSetting GLASS_MENUS_VIDEO_TINT = new BooleanSetting(
            "morphe_glass_menus_video_tint", TRUE, false, parentsAll(parent(GLASS_MENUS), GLASS_MENUS_AVAILABILITY));
    public static final EnumSetting<GlassVideoRate> GLASS_MENUS_VIDEO_RATE = new EnumSetting<>(
            "morphe_glass_menus_video_rate", GlassVideoRate.SMOOTH, false,
            parentsAll(parent(GLASS_MENUS), GLASS_MENUS_AVAILABILITY));

    // Comment translation. YouTube Music has no settings for the excluded languages and the provider.
    public static final BooleanSetting COMMENT_TRANSLATE = new BooleanSetting(
            "morphe_comment_translate", FALSE);
    public static final EnumSetting<CommentTranslatePatch.TranslationStyle> COMMENT_TRANSLATE_STYLE =
            new EnumSetting<>("morphe_comment_translate_style",
                    CommentTranslatePatch.TranslationStyle.ORIGINAL_AND_TRANSLATED, parent(COMMENT_TRANSLATE));
    public static final StringSetting COMMENT_TRANSLATE_LANGUAGE = new StringSetting(
            "morphe_comment_translate_language", "default", parent(COMMENT_TRANSLATE));
    public static final StringSetting COMMENT_TRANSLATE_EXCLUDE = new StringSetting(
            "morphe_comment_translate_exclude", "", parent(COMMENT_TRANSLATE));
    public static final EnumSetting<TranslationProvider> COMMENT_TRANSLATE_PROVIDER = new EnumSetting<>(
            "morphe_comment_translate_provider", TranslationProvider.GOOGLE, parent(COMMENT_TRANSLATE));
    public static final StringSetting COMMENT_TRANSLATE_DEEPL_API_KEY = new StringSetting(
            "morphe_comment_translate_deepl_api_key", "", parentsAll(parent(COMMENT_TRANSLATE),
            COMMENT_TRANSLATE_PROVIDER.availability(TranslationProvider.DEEPL)));

    // Font. Both settings apply when the app starts.
    public static final EnumSetting<FontSource> FONT_SOURCE = new EnumSetting<>(
            "revanced_font_source", FontSource.DEFAULT, true);
    /** Name of the picked font file. The font itself is a copy in the app files. */
    public static final StringSetting CUSTOM_FONT_FILE = new StringSetting(
            "revanced_custom_font_file", "", true);

    // Renamed settings
    private static final BooleanSetting DEPRECATED_REVANCED_SANITIZE_SHARING_LINKS = BaseSettings.SANITIZE_SHARING_LINKS;
    /** The Force system font switch is now the device font choice of {@link #FONT_SOURCE}. */
    private static final BooleanSetting DEPRECATED_FORCE_SYSTEM_FONT =
            new BooleanSetting("revanced_force_system_font", FALSE, false, false);
    private static final BooleanSetting DEPRECATED_SANITIZE_URL_QUERY = new BooleanSetting("morphe_sanitize_url_query", TRUE);

    static {
        // Both apps provide this shared label for the disabled indicator duration.
        SeekBarPreference.register(new SeekBarConfig(SETTINGS_NEW_INDICATOR_DAYS,
                0, 30, 1, "", 1, sf("morphe_playback_in_feeds_entry_off"), null));
        SeekBarPreference.register(new SeekBarConfig(GLASS_MENUS_OPACITY, 0, 100, 5, "%"));
        SeekBarPreference.register(new SeekBarConfig(GLASS_MENUS_BLUR, 4, 60, 2, "dp"));
        SeekBarPreference.register(new SeekBarConfig(GLASS_MENUS_DIM, 0, 80, 5, "%"));

        // Prioritize stream spoofing on upgrades, including installs that already saved
        // both settings as enabled. Otherwise, each setting disables the other's switch.
        if (SPOOF_VIDEO_STREAMS.get() && POTOKEN_PROVIDER.get()) {
            POTOKEN_PROVIDER.save(FALSE);
        }

        // TODO: Eventually remove these migrations
        migrateOldSettingToNew(DEPRECATED_REVANCED_SANITIZE_SHARING_LINKS, SANITIZE_SHARING_LINKS);
        migrateOldSettingToNew(DEPRECATED_SANITIZE_URL_QUERY, SANITIZE_SHARING_LINKS);
        migrateForceSystemFont();
    }

    private static void migrateForceSystemFont() {
        if (DEPRECATED_FORCE_SYSTEM_FONT.get()) {
            if (FONT_SOURCE.isSetToDefault()) {
                FONT_SOURCE.save(FontSource.SYSTEM);
            }
            DEPRECATED_FORCE_SYSTEM_FONT.resetToDefault();
        }
    }
}
