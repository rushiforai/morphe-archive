// Modified by lavin33, 2026-12-04.
package app.morphe.extension.youtube.settings;

import app.morphe.extension.youtube.cast.CastCodecs;
import app.morphe.extension.youtube.cast.CastQuality;
import app.morphe.extension.youtube.holdgesture.HoldGestureController.LauncherSlotAvailability;
import app.morphe.extension.youtube.holdgesture.HoldGestureController.Sensitivity;
import app.morphe.extension.youtube.holdgesture.HoldGestureController.SpeedStep;
import app.morphe.extension.youtube.holdgesture.LauncherAction;
import app.morphe.extension.youtube.patches.FixMediaSessionStopPatch;
import app.morphe.extension.youtube.patches.components.LayoutComponentsFilter.PostButtonsLayout;
import app.morphe.extension.youtube.patches.general.GlassNavigationBar;
import app.morphe.extension.youtube.patches.ghostplay.GhostExternalLinks;
import app.morphe.extension.youtube.patches.overlaybutton.OverlayButtonsLayout.BottomMargin;
import app.morphe.extension.youtube.patches.overlaybutton.OverlayButtonsLayout.ModernAvailability;
import app.morphe.extension.youtube.patches.overlaybutton.OverlayIconDrawable.IconType;
import app.morphe.extension.youtube.settings.icons.RvxSettingsIcon;
import app.morphe.extension.youtube.settings.icons.SettingsIconStyle;

import static java.lang.Boolean.FALSE;
import static java.lang.Boolean.TRUE;
import static app.morphe.extension.shared.patches.AutoCaptionsPatch.AutoCaptionsStyle.BOTH_DISABLED;
import static app.morphe.extension.shared.patches.AutoCaptionsPatch.AutoCaptionsStyle.BOTH_ENABLED;
import static app.morphe.extension.shared.patches.AutoCaptionsPatch.AutoCaptionsStyle.INHERIT;
import static app.morphe.extension.shared.patches.PatchStatus.PackageNameYouTubeMusic;
import static app.morphe.extension.shared.settings.Setting.migrateFromOldPreferences;
import static app.morphe.extension.shared.settings.Setting.migrateOldSettingToNew;
import static app.morphe.extension.shared.settings.Setting.parent;
import static app.morphe.extension.shared.settings.Setting.parentInverted;
import static app.morphe.extension.shared.settings.Setting.parentsAll;
import static app.morphe.extension.shared.settings.Setting.parentsAny;
import static app.morphe.extension.shared.settings.Setting.parentsAnyInverted;
import static app.morphe.extension.shared.utils.StringRef.str;
import static app.morphe.extension.youtube.patches.player.MiniplayerPatch.MiniplayerType;
import static app.morphe.extension.youtube.patches.player.OpenVideosFullscreenHookPatch.OpenFullscreenMode;
import static app.morphe.extension.youtube.sponsorblock.objects.CategoryBehaviour.IGNORE;
import static app.morphe.extension.youtube.sponsorblock.objects.CategoryBehaviour.MANUAL_SKIP;
import static app.morphe.extension.youtube.sponsorblock.objects.CategoryBehaviour.SKIP_AUTOMATICALLY;
import static app.morphe.extension.youtube.sponsorblock.objects.CategoryBehaviour.SKIP_AUTOMATICALLY_ONCE;
import static app.morphe.extension.youtube.utils.ExtendedUtils.IS_19_34_OR_GREATER;
import static app.morphe.extension.youtube.utils.ExtendedUtils.IS_21_29_OR_GREATER;
import static app.morphe.extension.youtube.utils.ExtendedUtils.IS_21_39_OR_GREATER;

import android.content.Context;
import android.os.Build;

import androidx.annotation.Nullable;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import app.morphe.extension.shared.patches.AutoCaptionsPatch.AutoCaptionsStyle;
import app.morphe.extension.shared.patches.glassmenus.GlassMenusPatch.GlassMenusAvailability;
import app.morphe.extension.shared.patches.spoof.SpoofStreamingDataPatch.HideAudioFlyoutMenuAvailability;
import app.morphe.extension.shared.settings.BaseSettings;
import app.morphe.extension.shared.settings.BooleanSetting;
import app.morphe.extension.shared.translation.ChatTranslator.TranslationProvider;
import app.morphe.extension.shared.utils.StringRef;
import app.morphe.extension.youtube.patches.CaptionTimingPatch;
import app.morphe.extension.youtube.patches.CaptionTimingPolicy;
import app.morphe.extension.youtube.patches.LiveChatTranslatePatch.DeepLAvailability;
import app.morphe.extension.youtube.patches.LiveChatTranslatePatch.TranslationStyle;
import app.morphe.extension.shared.settings.EnumSetting;
import app.morphe.extension.shared.settings.search.AiSearchAvailability;
import app.morphe.extension.shared.settings.search.AiSearchType;
import app.morphe.extension.youtube.patches.CustomSeekbarThumbPatch.ThumbScaleType;
import app.morphe.extension.youtube.patches.general.NavigationButtonsPatch.NavigationBarStyle;
import app.morphe.extension.youtube.patches.PlaybackBufferPatch.PlaybackBufferSize;
import app.morphe.extension.youtube.patches.ForceAnimationsPatch.AnimationsMode;
import app.morphe.extension.shared.settings.FloatSetting;
import app.morphe.extension.shared.settings.IntegerSetting;
import app.morphe.extension.shared.settings.LongSetting;
import app.morphe.extension.shared.settings.Setting;
import app.morphe.extension.youtube.patches.PictureinPictureButtonPatch.PipButtonPatchAvailability;
import app.morphe.extension.youtube.patches.LocalQueuePatch;
import app.morphe.extension.youtube.patches.queue.QueuePatch;
import app.morphe.extension.shared.settings.Setting.Availability;
import app.morphe.extension.shared.settings.Setting.SliderConfig;
import app.morphe.extension.shared.settings.SharedYouTubeSettings;
import app.morphe.extension.shared.settings.StringSetting;
import app.morphe.extension.shared.settings.preference.SharedPrefCategory;
import app.morphe.extension.shared.spoof.ClientType;
import app.morphe.extension.shared.utils.BaseThemeUtils;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.patches.FullscreenVideoScalePatch.CustomScaleTarget;
import app.morphe.extension.youtube.patches.FullscreenVideoScalePatch.VideoScaleMode;
import app.morphe.extension.youtube.patches.FullscreenVideoScalePatch.VideoVerticalAlignment;
import app.morphe.extension.youtube.videoplayer.PlayerIcons;
import app.morphe.extension.youtube.patches.misc.BackgroundPlaybackPatch.AutoPauseOnLockMode;
import app.morphe.extension.youtube.patches.PlaybackInFeedsPatch;
import app.morphe.extension.youtube.patches.dearrow.DeArrowPatch.DeArrowAvailability;
import app.morphe.extension.youtube.patches.dearrow.DeArrowPatch.DeArrowThumbnailsAvailability;
import app.morphe.extension.youtube.patches.dearrow.DeArrowPatch.StillImagesAvailability;
import app.morphe.extension.youtube.patches.dearrow.DeArrowPatch.ThumbnailOption;
import app.morphe.extension.youtube.patches.dearrow.DeArrowPatch.ThumbnailStillTime;
import app.morphe.extension.youtube.patches.components.FeedComponentsFilter;
import app.morphe.extension.youtube.patches.feed.FeedCardLayoutPatch.FeedCardLayout;
import app.morphe.extension.youtube.patches.feed.FeedEngagementCountsPatch.FeedCountsPosition;
import app.morphe.extension.youtube.patches.general.ChangeFormFactorPatch.FormFactor;
import app.morphe.extension.youtube.patches.player.VideoActionBarLayout;
import app.morphe.extension.youtube.patches.general.ChangeStartPagePatch;
import app.morphe.extension.youtube.patches.general.ChangeStartPagePatch.StartPage;
import app.morphe.extension.youtube.patches.player.CenterPlaybackButtonPatch;
import app.morphe.extension.youtube.patches.player.ExitFullscreenPatch.FullscreenMode;
import app.morphe.extension.youtube.patches.player.MiniplayerPatch;
import app.morphe.extension.youtube.patches.shortsicons.ShortsIcons;
import app.morphe.extension.youtube.patches.shorts.AnimationFeedbackPatch.AnimationType;
import app.morphe.extension.youtube.patches.shorts.PlayPauseFeedbackBackground;
import app.morphe.extension.youtube.patches.shorts.ShortsPatch.ShortsPlayerType;
import app.morphe.extension.youtube.patches.spoof.SpoofVideoStreamsPatch;
import app.morphe.extension.youtube.patches.swipe.SwipeControlsPatch.SwipeOverlayProgressColorAvailability;
import app.morphe.extension.youtube.patches.theme.ThemePatch;
import app.morphe.extension.youtube.patches.theme.ThemePatch.StatusBarTranslucency;
import app.morphe.extension.shared.settings.preference.SeekBarPreference;
import app.morphe.extension.youtube.patches.utils.PlayerControlsPatch;
import app.morphe.extension.youtube.patches.voiceovertranslation.GoogleVoiceOverTranslationPatch;
import app.morphe.extension.youtube.patches.theme.ThemePatch.SplashScreenAnimationStyle;
import app.morphe.extension.youtube.patches.utils.PatchStatus;
import app.morphe.extension.youtube.patches.video.CustomPlaybackSpeedPatch.PlaybackSpeedMenuType;
import app.morphe.extension.youtube.shared.PlaylistIdPrefix;
import app.morphe.extension.youtube.sponsorblock.SegmentPlaybackController.SponsorBlockDuration;
import app.morphe.extension.youtube.sponsorblock.SponsorBlockSettings;
import app.morphe.extension.youtube.sponsorblock.ui.NewSegmentAlignment;
import app.morphe.extension.youtube.swipecontrols.SwipeControlsConfigurationProvider.AnySwipeZoneAvailability;
import app.morphe.extension.youtube.swipecontrols.SwipeControlsConfigurationProvider.HorizontalSwipeZonesAvailability;
import app.morphe.extension.youtube.swipecontrols.SwipeControlsConfigurationProvider.PlayerHorizontalSwipeZonesAvailability;
import app.morphe.extension.youtube.swipecontrols.SwipeControlsConfigurationProvider.PlayerSwipeZonesAvailability;
import app.morphe.extension.youtube.swipecontrols.SwipeControlsConfigurationProvider.ShortsHorizontalSwipeZonesAvailability;
import app.morphe.extension.youtube.swipecontrols.SwipeControlsConfigurationProvider.SideSwipeZonesAvailability;
import app.morphe.extension.youtube.swipecontrols.SwipeControlsConfigurationProvider.SwipeActionAvailability;
import app.morphe.extension.youtube.swipecontrols.SwipeControlsConfigurationProvider.SwipeOverlayStyle;
import app.morphe.extension.youtube.swipecontrols.SwipeControlsConfigurationProvider.SwipeZoneAction;

@SuppressWarnings("unused")
public class Settings extends SharedYouTubeSettings {
    public static final EnumSetting<AiSearchType> AI_SEARCH_TYPE = new EnumSetting<>(
            "morphe_settings_ai_search_type", AiSearchType.NONE, false, false, null,
            new AiSearchAvailability(PatchStatus::SettingsAssistant));

    public static final BooleanSetting STABLE_CAPTION_BLOCKS = new BooleanSetting("morphe_stable_caption_blocks", FALSE, true,
            () -> android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q);
    public static final BooleanSetting DUAL_CAPTIONS_ENABLED = new BooleanSetting("morphe_dual_captions_enabled", TRUE);
    public static final StringSetting SECONDARY_CAPTION_LANGUAGE = new StringSetting("morphe_secondary_caption_language", "off", true,
            () -> android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q);
    public static final BooleanSetting RESTORE_OLD_YOUTUBE_FONT =
            new BooleanSetting("morphe_restore_old_youtube_font", FALSE, true);
    public static final IntegerSetting CAPTION_SCALE = new IntegerSetting("morphe_caption_scale", 100, true);
    public static final BooleanSetting HIDE_CAPTIONS_ON_FULLSCREEN_DRAG =
            new BooleanSetting("morphe_hide_captions_on_fullscreen_drag", FALSE, true);
    public static final IntegerSetting CAPTION_TIMING_OFFSET =
            new IntegerSetting("morphe_caption_timing_offset", 0, true);
    public static final BooleanSetting CAPTION_TIMING_APPLY_ALL = new BooleanSetting(
            "morphe_caption_timing_apply_all", FALSE, true, new CaptionTimingPatch.ApplyToAllAvailability());

    // Live chat translation
    public static final int LIVE_CHAT_TRANSLATE_MAX_LENGTH_NO_LIMIT = 500;
    public static final BooleanSetting LIVE_CHAT_TRANSLATE = new BooleanSetting("morphe_live_chat_translate", FALSE);
    public static final StringSetting LIVE_CHAT_TRANSLATE_LANGUAGE = new StringSetting("morphe_live_chat_translate_language", "default", parent(LIVE_CHAT_TRANSLATE));
    public static final StringSetting LIVE_CHAT_TRANSLATE_EXCLUDE = new StringSetting("morphe_live_chat_translate_exclude", "", parent(LIVE_CHAT_TRANSLATE));
    public static final EnumSetting<TranslationProvider> LIVE_CHAT_TRANSLATE_PROVIDER = new EnumSetting<>("morphe_live_chat_translate_provider", TranslationProvider.GOOGLE, parent(LIVE_CHAT_TRANSLATE));
    public static final StringSetting LIVE_CHAT_TRANSLATE_DEEPL_API_KEY = new StringSetting("morphe_live_chat_translate_deepl_api_key", "", new DeepLAvailability());
    public static final BooleanSetting LIVE_CHAT_TRANSLATE_COPY_BUTTON = new BooleanSetting("morphe_live_chat_translate_copy_button", FALSE, parent(LIVE_CHAT_TRANSLATE));
    public static final EnumSetting<TranslationStyle> LIVE_CHAT_TRANSLATE_STYLE = new EnumSetting<>("morphe_live_chat_translate_style", TranslationStyle.ORIGINAL_AND_TRANSLATED, parent(LIVE_CHAT_TRANSLATE));
    public static final BooleanSetting LIVE_CHAT_TRANSLATE_BOLD = new BooleanSetting("morphe_live_chat_translate_bold", FALSE, parent(LIVE_CHAT_TRANSLATE));
    public static final BooleanSetting LIVE_CHAT_TRANSLATE_USE_COLOR = new BooleanSetting("morphe_live_chat_translate_use_color", TRUE, parent(LIVE_CHAT_TRANSLATE));
    public static final StringSetting LIVE_CHAT_TRANSLATE_COLOR = new StringSetting("morphe_live_chat_translate_color", "#38BDF8", parentsAll(LIVE_CHAT_TRANSLATE, LIVE_CHAT_TRANSLATE_USE_COLOR));
    public static final IntegerSetting LIVE_CHAT_TRANSLATE_MAX_LENGTH = new IntegerSetting("morphe_live_chat_translate_max_length", LIVE_CHAT_TRANSLATE_MAX_LENGTH_NO_LIMIT, parent(LIVE_CHAT_TRANSLATE));

    public static final EnumSetting<PlaybackBufferSize> PLAYBACK_BUFFER_SIZE = new EnumSetting<>(
            "morphe_playback_buffer_size", PlaybackBufferSize.DEFAULT, true);
    public static final BooleanSetting PAUSE_ON_AUDIO_INTERRUPT = new BooleanSetting(
            "morphe_pause_on_audio_interrupt", FALSE, true, USE_AUDIO_FOCUS);
    public static final BooleanSetting RESTORE_ORIGINAL_TITLES = new BooleanSetting("morphe_restore_original_titles", FALSE, true);
    /** Enables arbitrary runtime colors only when the API 30 resource overlay is available. */
    private static Setting.Availability customThemeAvailability(StringSetting selector) {
        return new Setting.Availability() {
            @Override
            public boolean isAvailable() {
                return Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
                        && selector.isAvailable()
                        && "custom".equals(selector.get());
            }

            @Override
            public boolean isVisible() {
                return Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
                        && selector.isVisible();
            }

            @Override
            public List<Setting<?>> getParentSettings() {
                return Collections.singletonList(selector);
            }
        };
    }

    /** Shows the foreground toggle only when at least one non-stock theme color is selected. */
    private static Setting.Availability themeColorChangeForegroundAvailability() {
        return new Setting.Availability() {
            @Override
            public boolean isAvailable() {
                return !ThemePatch.isStockDarkTheme() || !LIGHT_THEME.isSetToDefault();
            }

            @Override
            public List<Setting<?>> getParentSettings() {
                return Arrays.asList(DARK_THEME, LIGHT_THEME);
            }
        };
    }

    /** Enables the shared notification-dot picker only when neither palette is Material You. */
    private static Setting.Availability notificationDotColorAvailability() {
        return new Setting.Availability() {
            @Override
            public boolean isAvailable() {
                return !DARK_THEME.get().startsWith("material_you_")
                        && !LIGHT_THEME.get().startsWith("material_you_");
            }

            @Override
            public List<Setting<?>> getParentSettings() {
                return Arrays.asList(DARK_THEME, LIGHT_THEME);
            }
        };
    }

    public static final EnumSetting<ClientType> SPOOF_VIDEO_STREAMS_CLIENT_TYPE = new EnumSetting<>(
            "morphe_spoof_video_streams_client_type", ClientType.VISIONOS_1_02, true, parent(SPOOF_VIDEO_STREAMS));
    public static final BooleanSetting FORCE_AVC_CODEC = new BooleanSetting(
            "morphe_force_avc_codec",
            FALSE,
            true,
            "morphe_force_avc_codec_user_dialog_message"
    );
    public static final BooleanSetting VIDEO_QUALITY_PRIORITIZE = new BooleanSetting("morphe_video_quality_prioritize", TRUE, true, "morphe_video_quality_prioritize_dialog");

    public static final BooleanSetting HIDE_ACCESSIBILITY_CONTROLS_DIALOG =
            new BooleanSetting("revanced_hide_accessibility_controls_dialog", FALSE, true);
    public static final BooleanSetting DEBUG_SAVE_PUSH_NOTIFICATIONS = new BooleanSetting("morphe_debug_save_push_notifications", FALSE);

    // Captions.
    // Legacy switch values are migrated once in the static initialization block below.
    public static final BooleanSetting AUTO_TRANSLATE_ADDITIONAL_LANGUAGES = new BooleanSetting("morphe_auto_translate_additional_languages", TRUE);
    public static final StringSetting PREFERRED_CAPTION_LANGUAGE = new StringSetting("morphe_preferred_caption_language", "off", true);

    public static final EnumSetting<AutoCaptionsStyle> AUTO_CAPTIONS_STYLE = new EnumSetting<>(
            "revanced_auto_captions_style",
            BOTH_ENABLED,
            true
    );
    public static final EnumSetting<AutoCaptionsStyle> SHORTS_AUTO_CAPTIONS_STYLE =
            new EnumSetting<>("morphe_shorts_auto_captions_style", INHERIT);
    /**
     * Ensures the legacy disable-auto-captions switch is migrated only once without changing the
     * permanent default or overriding an explicitly selected auto-captions style.
     */
    private static final BooleanSetting AUTO_CAPTIONS_STYLE_MIGRATED = new BooleanSetting(
            "revanced_auto_captions_style_migrated",
            FALSE,
            false,
            false
    );
    /**
     * Ensures the 'Visit the Community' section of the comments, which followed the community posts before it
     * got its own switch, is migrated only once and a later choice of the user is kept.
     */
    static final BooleanSetting COMMENTS_VISIT_THE_COMMUNITY_MIGRATED = new BooleanSetting(
            "morphe_comments_visit_the_community_migrated",
            FALSE,
            false,
            false
    );
    public static final BooleanSetting SPOOF_VIDEO_STREAMS_AV1 = new BooleanSetting(
            "morphe_spoof_video_streams_av1",
            FALSE,
            true,
            "morphe_spoof_video_streams_av1_user_dialog_message",
            new SpoofVideoStreamsPatch.SpoofClientAv1Availability()
    );
    public static final BooleanSetting SPOOF_VIDEO_STREAMS_SIGN_IN_ANDROID_VR_ABOUT =
            new BooleanSetting("morphe_spoof_video_streams_sign_in_android_vr_about", FALSE, false);

    // PreferenceScreen: Ads
    public static final BooleanSetting HIDE_CREATOR_STORE_SHELF = new BooleanSetting("revanced_hide_creator_store_shelf", TRUE);
    public static final BooleanSetting HIDE_END_SCREEN_STORE_BANNER = new BooleanSetting("revanced_hide_end_screen_store_banner", TRUE, true);
    public static final BooleanSetting HIDE_GENERAL_ADS = new BooleanSetting("revanced_hide_general_ads", TRUE);
    public static final BooleanSetting HIDE_MERCHANDISE_SHELF = new BooleanSetting("revanced_hide_merchandise_shelf", TRUE);
    public static final BooleanSetting HIDE_PAID_PROMOTION_LABEL = new BooleanSetting("revanced_hide_paid_promotion_label", TRUE);
    public static final BooleanSetting HIDE_PLAYER_POPUP_ADS = new BooleanSetting("revanced_hide_player_popup_ads", TRUE);
    public static final BooleanSetting HIDE_SELF_SPONSOR_CARDS = new BooleanSetting("revanced_hide_self_sponsor_cards", TRUE);
    public static final BooleanSetting HIDE_SHOPPING_LINKS = new BooleanSetting("revanced_hide_shopping_links", TRUE);
    public static final BooleanSetting HIDE_VIDEO_ADS = new BooleanSetting("revanced_hide_video_ads", TRUE, true);
    /** Keeps video ad requests available when individual channels are whitelisted. */
    public static final StringSetting ADS_CHANNEL_WHITELIST = new StringSetting(
            "morphe_ads_channel_whitelist", "", false, parent(HIDE_VIDEO_ADS));
    public static final BooleanSetting HIDE_VIEW_PRODUCTS = new BooleanSetting("revanced_hide_view_products", TRUE);
    public static final BooleanSetting HIDE_WEB_SEARCH_RESULTS = new BooleanSetting("revanced_hide_web_search_results", TRUE);
    public static final BooleanSetting HIDE_YOUTUBE_PREMIUM_PROMOTION = new BooleanSetting("revanced_hide_youtube_premium_promotion", TRUE, true);


    // PreferenceScreen: Alternative Thumbnails
    // Keep existing thumbnail keys so saved thumbnail choices survive the DeArrow rename.
    public static final BooleanSetting DEARROW_TITLES = new BooleanSetting("morphe_dearrow_titles", FALSE, true);
    public static final BooleanSetting DEARROW_TITLES_ICON = new BooleanSetting("morphe_dearrow_titles_icon", TRUE, true, parent(DEARROW_TITLES));
    public static final BooleanSetting DEARROW_CLEAN_UP_TITLES = new BooleanSetting("morphe_dearrow_clean_up_titles", FALSE, true, new app.morphe.extension.youtube.patches.dearrow.DeArrowPatch.DeArrowTitleCleanupAvailability());
    public static final BooleanSetting DEARROW_CASUAL_MODE = new BooleanSetting("morphe_dearrow_casual_mode", FALSE, true, parent(DEARROW_TITLES));
    public static final BooleanSetting DEARROW_VOTE_BUTTON = new BooleanSetting("morphe_dearrow_vote_button", FALSE, true);
    public static final IntegerSetting DEARROW_VOTE_TIME_STEP = new IntegerSetting("morphe_dearrow_vote_time_step", 100, parent(DEARROW_VOTE_BUTTON));
    public static final BooleanSetting DEARROW_SEEN_GUIDELINES = new BooleanSetting("morphe_dearrow_seen_guidelines", FALSE, false, false);
    public static final IntegerSetting DEARROW_CASUAL_MODE_MIN_VOTES = new IntegerSetting("morphe_dearrow_casual_mode_min_votes", 2, true, parentsAll(DEARROW_TITLES, DEARROW_CASUAL_MODE));
    public static final EnumSetting<ThumbnailOption> DEARROW_THUMBNAIL_HOME = new EnumSetting<>("revanced_alt_thumbnail_home", ThumbnailOption.ORIGINAL);
    public static final EnumSetting<ThumbnailOption> DEARROW_THUMBNAIL_PLAYER = new EnumSetting<>("revanced_alt_thumbnail_player", ThumbnailOption.ORIGINAL);
    public static final EnumSetting<ThumbnailOption> DEARROW_THUMBNAIL_SEARCH = new EnumSetting<>("revanced_alt_thumbnail_search", ThumbnailOption.ORIGINAL);
    public static final EnumSetting<ThumbnailOption> DEARROW_THUMBNAIL_SUBSCRIPTIONS = new EnumSetting<>("revanced_alt_thumbnail_subscriptions", ThumbnailOption.ORIGINAL);
    public static final EnumSetting<ThumbnailOption> DEARROW_THUMBNAIL_LIBRARY = new EnumSetting<>("revanced_alt_thumbnail_library", ThumbnailOption.ORIGINAL);
    public static final StringSetting DEARROW_API_URL = new StringSetting("revanced_alt_thumbnail_dearrow_api_url",
            "https://dearrow-thumb.ajay.app/api/v1/getThumbnail", true, new DeArrowThumbnailsAvailability());
    public static final BooleanSetting DEARROW_CONNECTION_TOAST = new BooleanSetting("revanced_alt_thumbnail_dearrow_connection_toast", FALSE, new DeArrowAvailability());
    public static final EnumSetting<ThumbnailStillTime> DEARROW_THUMBNAIL_STILLS_TIME = new EnumSetting<>("revanced_alt_thumbnail_stills_time", ThumbnailStillTime.MIDDLE, new StillImagesAvailability());


    // PreferenceScreen: Feed
    public static final BooleanSetting HIDE_ALBUM_CARDS = new BooleanSetting("revanced_hide_album_card", FALSE);
    public static final BooleanSetting HIDE_AUTO_DUBBED_LABEL = new BooleanSetting("morphe_hide_auto_dubbed_label", FALSE);
    public static final BooleanSetting HIDE_CHANNEL_BUTTONS = new BooleanSetting("morphe_hide_channel_buttons", FALSE);
    public static final BooleanSetting HIDE_FEED_CAPTIONS_BUTTON = new BooleanSetting("revanced_hide_feed_captions_button", FALSE, true);
    public static final BooleanSetting HIDE_CHIPS_SHELF = new BooleanSetting("revanced_hide_chips_shelf", TRUE);
    public static final EnumSetting<FeedComponentsFilter.ExpandableCardStyle> HIDE_EXPANDABLE_CARD =
            new EnumSetting<>("revanced_hide_expandable_card", FeedComponentsFilter.ExpandableCardStyle.HIDE_ALL);
    public static final BooleanSetting HIDE_EXPANDABLE_SHELF = new BooleanSetting("revanced_hide_expandable_shelf", TRUE);
    public static final BooleanSetting HIDE_FLOATING_BUTTON = new BooleanSetting("revanced_hide_floating_button", FALSE, true);
    public static final BooleanSetting HIDE_IMAGE_SHELF = new BooleanSetting("revanced_hide_image_shelf", TRUE);
    public static final BooleanSetting HIDE_HYPED_LABEL = new BooleanSetting("morphe_hide_hyped_label", FALSE);
    public static final BooleanSetting HIDE_HISTORY_SHELF = new BooleanSetting("revanced_hide_history_shelf", FALSE);
    public static final BooleanSetting HIDE_INVITE_TO_MESSAGE_CARD = new BooleanSetting("morphe_hide_invite_to_message_card", TRUE);
    public static final BooleanSetting HIDE_LATEST_POSTS = new BooleanSetting("revanced_hide_latest_posts", TRUE);
    public static final BooleanSetting HIDE_LATEST_VIDEOS_BUTTON = new BooleanSetting("revanced_hide_latest_videos_button", TRUE);
    public static final BooleanSetting HIDE_LIVE_STREAMS = new BooleanSetting("morphe_hide_live_streams", FALSE);
    public static final BooleanSetting HIDE_MEMBERS_ONLY_VIDEOS = new BooleanSetting("morphe_hide_members_only_videos", FALSE);
    public static final BooleanSetting HIDE_MIX_PLAYLISTS = new BooleanSetting("revanced_hide_mix_playlists", FALSE);
    public static final BooleanSetting HIDE_MOVIE_SHELF = new BooleanSetting("revanced_hide_movie_shelf", FALSE);
    public static final BooleanSetting HIDE_NOTIFY_ME_BUTTON = new BooleanSetting("revanced_hide_notify_me_button", FALSE);
    public static final BooleanSetting HIDE_PREMIUM_EXCLUSIVE_VIDEOS = new BooleanSetting("morphe_hide_premium_exclusive_videos", FALSE);
    public static final EnumSetting<PostButtonsLayout> POST_BUTTONS_LAYOUT = new EnumSetting<>("morphe_post_buttons_layout", PostButtonsLayout.SERVER);
    public static final BooleanSetting HIDE_POST_LIKE_DISLIKE_BUTTONS = new BooleanSetting("morphe_hide_post_like_dislike_buttons", FALSE);
    public static final BooleanSetting HIDE_POST_DISLIKE_BUTTON = new BooleanSetting("morphe_hide_post_dislike_button", FALSE, parentInverted(HIDE_POST_LIKE_DISLIKE_BUTTONS));
    public static final BooleanSetting HIDE_POST_COMMENT_BUTTON = new BooleanSetting("morphe_hide_post_comment_button", FALSE);
    public static final BooleanSetting HIDE_POST_COMMENTS_PREVIEW = new BooleanSetting("morphe_hide_post_comments_preview", FALSE);
    public static final BooleanSetting HIDE_POST_SHARE_BUTTON = new BooleanSetting("morphe_hide_post_share_button", FALSE);
    public static final BooleanSetting HIDE_PLAYABLES = new BooleanSetting("revanced_hide_playables", FALSE);
    public static final BooleanSetting HIDE_FEED_SEARCH_BAR = new BooleanSetting("revanced_hide_feed_search_bar", FALSE);
    public static final BooleanSetting HIDE_SHOW_MORE_BUTTON = new BooleanSetting("revanced_hide_show_more_button", FALSE, true);
    public static final BooleanSetting HIDE_SUBSCRIBED_CHANNELS_BAR = new BooleanSetting("revanced_hide_subscribed_channels_bar", FALSE, true);
    public static final BooleanSetting HIDE_SUBSCRIBED_CHANNELS_BAR_NAMES = new BooleanSetting("revanced_hide_subscribed_channels_bar_names", FALSE, parentInverted(HIDE_SUBSCRIBED_CHANNELS_BAR));
    public static final BooleanSetting HIDE_SURVEYS = new BooleanSetting("revanced_hide_surveys", TRUE);
    public static final BooleanSetting HIDE_TICKET_SHELF = new BooleanSetting("revanced_hide_ticket_shelf", TRUE);
    public static final BooleanSetting HIDE_VIDEO_RECOMMENDATION_LABELS = new BooleanSetting("revanced_hide_video_recommendation_labels", TRUE);
    public static final BooleanSetting HIDE_SECTION_HEADER_IN_FEED = new BooleanSetting("revanced_hide_section_header_in_feed", FALSE, true);
    public static final BooleanSetting UNGROUP_NOTIFICATIONS = new BooleanSetting("morphe_ungroup_notifications", FALSE);
    public static final BooleanSetting DISABLE_AUTO_FEED_REFRESH = new BooleanSetting("morphe_disable_auto_feed_refresh", FALSE);
    public static final BooleanSetting RESTORE_HOME_FEED = new BooleanSetting("morphe_restore_home_feed", FALSE, true);
    public static final BooleanSetting RESTORE_HOME_FEED_REDO =
            new BooleanSetting("morphe_restore_home_feed_redo", TRUE, parent(RESTORE_HOME_FEED));
    public static final IntegerSetting PLAYBACK_IN_FEEDS = new IntegerSetting("morphe_playback_in_feeds", PlaybackInFeedsPatch.MODE_ALWAYS_ON, true);
    public static final BooleanSetting PLAYBACK_IN_FEEDS_IMPORTED =
            new BooleanSetting("morphe_playback_in_feeds_imported", FALSE, false, false);
    public static final EnumSetting<FeedCardLayout> FEED_CARD_LAYOUT = new EnumSetting<>("morphe_feed_card_layout", FeedCardLayout.DEFAULT, true);
    public static final IntegerSetting FEED_CARD_LAYOUT_CORNER_RADIUS = new IntegerSetting(
            "morphe_feed_card_layout_corner_radius", 12, true, new SliderConfig(0, 28, 1, "dp"));
    public static final BooleanSetting FEED_CARD_LAYOUT_DYNAMIC_COLORS =
            new BooleanSetting("revanced_feed_card_layout_dynamic_colors", TRUE);
    public static final BooleanSetting DISABLE_AVATAR_ZOOM_TRANSITION =
            new BooleanSetting("revanced_disable_avatar_zoom_transition", FALSE);
    public static final BooleanSetting FEED_VIEW_COUNT = new BooleanSetting("morphe_feed_view_count", FALSE, true);
    public static final BooleanSetting FEED_SHORTS_DURATION = new BooleanSetting(
            "morphe_feed_shorts_duration", TRUE, true);
    private static final Availability GLASS_ANDROID_12 = new Availability() {
        private final Availability android12 = new GlassMenusAvailability();

        @Override
        public boolean isAvailable() {
            return android12.isAvailable();
        }

        @Override
        public boolean isVisible() {
            return isAvailable();
        }
    };
    public static final BooleanSetting FEED_GLASS_BADGES = new BooleanSetting(
            "morphe_feed_glass_badges", FALSE, true, GLASS_ANDROID_12);
    public static final BooleanSetting HIDE_FEED_SUBTITLE_VIEWS =
            new BooleanSetting("morphe_hide_feed_subtitle_views", FALSE, true);
    public static final BooleanSetting HIDE_FEED_SUBTITLE_AGE =
            new BooleanSetting("morphe_hide_feed_subtitle_age", FALSE, true);
    public static final BooleanSetting HOME_FEED_CHANNEL_NAMES =
            new BooleanSetting("morphe_home_feed_channel_names", FALSE, true);
    public static final BooleanSetting CLASSIC_CHANNEL_HEADER =
            new BooleanSetting("morphe_classic_channel_header", FALSE, true);
    public static final IntegerSetting CUSTOM_DPI = new IntegerSetting("morphe_custom_dpi", 0,
            true, new SliderConfig(0, 1_000, 1, "dpi"));
    public static final BooleanSetting OPEN_CHANNEL_OF_LIVE_AVATAR = new BooleanSetting("morphe_open_channel_of_live_avatar", FALSE);
    public static final BooleanSetting LOCAL_QUEUE = new BooleanSetting("morphe_local_queue", FALSE);
    public static final BooleanSetting LOCAL_QUEUE_AUTOPLAY =
            new BooleanSetting("morphe_local_queue_autoplay", TRUE, parent(LOCAL_QUEUE));
    public static final StringSetting LOCAL_QUEUE_ITEMS =
            new StringSetting("morphe_local_queue_items", "", false, false);
    public static final BooleanSetting QUEUE_OVERRIDE_FLYOUT_MENU =
            new BooleanSetting("morphe_queue_override_flyout_menu", TRUE, true,
                    () -> !LocalQueuePatch.isEnabled() && !QueuePatch.isEnabled());
    public static final BooleanSetting QUEUE_ADD_FLYOUT_MENU =
            new BooleanSetting("morphe_queue_add_flyout_menu", TRUE, parentInverted(LOCAL_QUEUE));
    public static final BooleanSetting QUEUE_THUMBNAIL_BUTTON =
            new BooleanSetting("morphe_queue_thumbnail_button", FALSE, true);

    // PreferenceScreen: Feed - Carousel shelf
    public static final BooleanSetting HIDE_CAROUSEL_SHELF_HOME = new BooleanSetting("revanced_hide_carousel_shelf_home", FALSE);
    public static final BooleanSetting HIDE_CAROUSEL_SHELF_SEARCH = new BooleanSetting("revanced_hide_carousel_shelf_search", FALSE);
    public static final BooleanSetting HIDE_CAROUSEL_SHELF_SUBSCRIPTIONS = new BooleanSetting("revanced_hide_carousel_shelf_subscriptions", FALSE);

    // PreferenceScreen: Feed - Category bar
    public static final BooleanSetting HIDE_CATEGORY_BAR_IN_COMMENTS = new BooleanSetting("revanced_hide_category_bar_in_comments", FALSE, true);
    public static final BooleanSetting HIDE_CATEGORY_BAR_IN_FEED = new BooleanSetting("revanced_hide_category_bar_in_feed", FALSE, true);
    public static final BooleanSetting HIDE_CATEGORY_BAR_IN_HISTORY = new BooleanSetting("revanced_hide_category_bar_in_history", FALSE);
    public static final BooleanSetting HIDE_CATEGORY_BAR_IN_PLAYLIST = new BooleanSetting("revanced_hide_category_bar_in_playlist", FALSE);
    public static final BooleanSetting HIDE_CATEGORY_BAR_IN_SEARCH = new BooleanSetting("revanced_hide_category_bar_in_search", FALSE, true);
    public static final BooleanSetting HIDE_CATEGORY_BAR_IN_RELATED_VIDEOS = new BooleanSetting("revanced_hide_category_bar_in_related_videos", FALSE, true);

    // PreferenceScreen: Feed - Channel page
    public static final BooleanSetting HIDE_CHANNEL_TAB = new BooleanSetting("revanced_hide_channel_tab", FALSE);
    public static final StringSetting HIDE_CHANNEL_TAB_FILTER_STRINGS = new StringSetting("revanced_hide_channel_tab_filter_strings", "", true, parent(HIDE_CHANNEL_TAB));
    public static final BooleanSetting HIDE_COMMUNITY_BUTTON = new BooleanSetting("revanced_hide_community_button", TRUE);
    public static final BooleanSetting HIDE_GET_PREMIUM_BUTTON = new BooleanSetting("morphe_hide_get_premium_button", FALSE);
    public static final BooleanSetting HIDE_JOIN_BUTTON_IN_CHANNEL_PAGE = new BooleanSetting("revanced_hide_join_button_in_channel_page", FALSE);
    public static final BooleanSetting HIDE_LINKS_PREVIEW = new BooleanSetting("revanced_hide_links_preview", TRUE);
    public static final BooleanSetting HIDE_MEMBERS_SHELF = new BooleanSetting("revanced_hide_members_shelf", TRUE);
    public static final BooleanSetting HIDE_STORE_BUTTON = new BooleanSetting("revanced_hide_store_button", TRUE);
    public static final BooleanSetting HIDE_SUBSCRIBE_BUTTON_IN_CHANNEL_PAGE = new BooleanSetting("revanced_hide_subscribe_button_in_channel_page", FALSE);

    // PreferenceScreen: Feed - Community posts
    public static final BooleanSetting HIDE_COMMUNITY_POSTS_CHANNEL = new BooleanSetting("revanced_hide_community_posts_channel", FALSE);
    public static final BooleanSetting HIDE_COMMUNITY_POSTS_HOME_RELATED_VIDEOS = new BooleanSetting("revanced_hide_community_posts_home_related_videos", TRUE);
    public static final BooleanSetting HIDE_COMMUNITY_POSTS_SUBSCRIPTIONS = new BooleanSetting("revanced_hide_community_posts_subscriptions", FALSE);

    // PreferenceScreen: Feed - Flyout menu
    public static final BooleanSetting HIDE_FEED_FLYOUT_MENU = new BooleanSetting("revanced_hide_feed_flyout_menu", FALSE);
    public static final BooleanSetting HIDE_FEED_FLYOUT_MENU_FILTER_TYPE = new BooleanSetting("revanced_hide_feed_flyout_menu_filter_type", FALSE, true, parent(HIDE_FEED_FLYOUT_MENU));
    public static final StringSetting HIDE_FEED_FLYOUT_MENU_FILTER_STRINGS = new StringSetting("revanced_hide_feed_flyout_menu_filter_strings", "", true, parent(HIDE_FEED_FLYOUT_MENU));

    // PreferenceScreen: Feed - Video filter
    public static final BooleanSetting HIDE_KEYWORD_CONTENT_COMMENTS = new BooleanSetting("revanced_hide_keyword_content_comments", FALSE);
    public static final BooleanSetting HIDE_KEYWORD_CONTENT_HOME = new BooleanSetting("revanced_hide_keyword_content_home", FALSE);
    public static final BooleanSetting HIDE_KEYWORD_CONTENT_SEARCH = new BooleanSetting("revanced_hide_keyword_content_search", FALSE);
    public static final BooleanSetting HIDE_KEYWORD_CONTENT_SUBSCRIPTIONS = new BooleanSetting("revanced_hide_keyword_content_subscriptions", FALSE);
    public static final StringSetting HIDE_KEYWORD_CONTENT_PHRASES = new StringSetting("revanced_hide_keyword_content_phrases", "",
            parentsAny(HIDE_KEYWORD_CONTENT_HOME, HIDE_KEYWORD_CONTENT_SEARCH, HIDE_KEYWORD_CONTENT_SUBSCRIPTIONS, HIDE_KEYWORD_CONTENT_COMMENTS));
    public static final BooleanSetting HIDE_KEYWORD_CONTENT_USE_AND_OPERATOR = new BooleanSetting("revanced_hide_keyword_content_use_and_operator", FALSE, true,
            parentsAny(HIDE_KEYWORD_CONTENT_HOME, HIDE_KEYWORD_CONTENT_SEARCH, HIDE_KEYWORD_CONTENT_SUBSCRIPTIONS, HIDE_KEYWORD_CONTENT_COMMENTS));

    // AiSList
    public static final BooleanSetting HIDE_AISLIST_BLOCKLIST_HOME = new BooleanSetting("morphe_hide_aislist_blocklist_home", FALSE);
    public static final BooleanSetting HIDE_AISLIST_BLOCKLIST_SEARCH = new BooleanSetting("morphe_hide_aislist_blocklist_search", FALSE);
    public static final BooleanSetting HIDE_AISLIST_WARNLIST_HOME = new BooleanSetting("morphe_hide_aislist_warnlist_home", FALSE);
    public static final BooleanSetting HIDE_AISLIST_WARNLIST_SEARCH = new BooleanSetting("morphe_hide_aislist_warnlist_search", FALSE);
    public static final StringSetting AISLIST_BLOCKLIST_CACHE = new StringSetting("morphe_aislist_blocklist_cache", "", false, false);
    public static final StringSetting AISLIST_WARNLIST_CACHE = new StringSetting("morphe_aislist_warnlist_cache", "", false, false);
    public static final LongSetting AISLIST_LAST_FETCH_MS = new LongSetting("morphe_aislist_last_fetch_ms", 0L, false, false);
    public static final LongSetting AISLIST_HIDE_COUNT_HOME = new LongSetting("morphe_aislist_hide_count_home", 0L);
    public static final LongSetting AISLIST_HIDE_COUNT_SEARCH = new LongSetting("morphe_aislist_hide_count_search", 0L);
    public static final StringSetting AISLIST_HIDES_24H = new StringSetting("morphe_aislist_hides_24h", "", false, false);
    public static final BooleanSetting AISLIST_SUBMIT_FLYOUT_MENU = new BooleanSetting("morphe_aislist_submit_flyout_menu", FALSE);
    public static final StringSetting AISLIST_SUBMIT_USERNAME = new StringSetting("morphe_aislist_submit_username", "", parent(AISLIST_SUBMIT_FLYOUT_MENU));

    public static final BooleanSetting HIDE_VIDEO_BY_VIEW_COUNTS_HOME = new BooleanSetting("revanced_hide_video_by_view_counts_home", FALSE);
    public static final BooleanSetting HIDE_VIDEO_BY_VIEW_COUNTS_SEARCH = new BooleanSetting("revanced_hide_video_by_view_counts_search", FALSE);
    public static final BooleanSetting HIDE_VIDEO_BY_VIEW_COUNTS_SUBSCRIPTIONS = new BooleanSetting("revanced_hide_video_by_view_counts_subscriptions", FALSE);
    public static final LongSetting HIDE_VIDEO_VIEW_COUNTS_LESS_THAN = new LongSetting("revanced_hide_video_view_counts_less_than", 1000L,
            new SliderConfig(0, 1_000_000_000_000L, 1_000, "", true),
            parentsAny(HIDE_VIDEO_BY_VIEW_COUNTS_HOME, HIDE_VIDEO_BY_VIEW_COUNTS_SEARCH, HIDE_VIDEO_BY_VIEW_COUNTS_SUBSCRIPTIONS));
    public static final LongSetting HIDE_VIDEO_VIEW_COUNTS_GREATER_THAN = new LongSetting("revanced_hide_video_view_counts_greater_than", 1_000_000_000_000L,
            new SliderConfig(0, 1_000_000_000_000L, 1_000, "", true),
            parentsAny(HIDE_VIDEO_BY_VIEW_COUNTS_HOME, HIDE_VIDEO_BY_VIEW_COUNTS_SEARCH, HIDE_VIDEO_BY_VIEW_COUNTS_SUBSCRIPTIONS));
    public static final StringSetting HIDE_VIDEO_VIEW_COUNTS_MULTIPLIER = new StringSetting("revanced_hide_video_view_counts_multiplier", str("revanced_hide_video_view_counts_multiplier_default_value"), true,
            parentsAny(HIDE_VIDEO_BY_VIEW_COUNTS_HOME, HIDE_VIDEO_BY_VIEW_COUNTS_SEARCH, HIDE_VIDEO_BY_VIEW_COUNTS_SUBSCRIPTIONS));

    public static final BooleanSetting HIDE_VIDEOS_BY_DURATION_HOME = new BooleanSetting("morphe_hide_videos_by_duration_home", FALSE);
    public static final BooleanSetting HIDE_VIDEOS_BY_DURATION_SEARCH = new BooleanSetting("morphe_hide_videos_by_duration_search", FALSE);
    public static final BooleanSetting HIDE_VIDEOS_BY_DURATION_SUBSCRIPTIONS = new BooleanSetting("morphe_hide_videos_by_duration_subscriptions", FALSE);
    /** Videos shorter than this many minutes are hidden. Zero hides no video for being short. */
    public static final LongSetting HIDE_VIDEOS_BY_DURATION_MINIMUM = new LongSetting("morphe_hide_videos_by_duration_minimum", 0L,
            new SliderConfig(0, 1_440, 1, " min", true),
            parentsAny(HIDE_VIDEOS_BY_DURATION_HOME, HIDE_VIDEOS_BY_DURATION_SEARCH, HIDE_VIDEOS_BY_DURATION_SUBSCRIPTIONS));
    /** Videos longer than this many minutes are hidden. Zero hides no video for being long. */
    public static final LongSetting HIDE_VIDEOS_BY_DURATION_MAXIMUM = new LongSetting("morphe_hide_videos_by_duration_maximum", 0L,
            new SliderConfig(0, 1_440, 1, " min", true),
            parentsAny(HIDE_VIDEOS_BY_DURATION_HOME, HIDE_VIDEOS_BY_DURATION_SEARCH, HIDE_VIDEOS_BY_DURATION_SUBSCRIPTIONS));

    public static final BooleanSetting HIDE_WATCHED_VIDEOS = new BooleanSetting("morphe_hide_watched_videos", FALSE);
    public static final BooleanSetting UNWATCHED_VIDEOS_BUTTON = new BooleanSetting("morphe_unwatched_videos_button", FALSE, true);
    public static final BooleanSetting UNWATCHED_VIDEOS_HOME = new BooleanSetting("morphe_unwatched_videos_home", TRUE,
            parentsAny(HIDE_WATCHED_VIDEOS, UNWATCHED_VIDEOS_BUTTON));
    public static final BooleanSetting UNWATCHED_VIDEOS_SUBSCRIPTIONS = new BooleanSetting("morphe_unwatched_videos_subscriptions", TRUE,
            parentsAny(HIDE_WATCHED_VIDEOS, UNWATCHED_VIDEOS_BUTTON));
    public static final BooleanSetting UNWATCHED_VIDEOS_SEARCH = new BooleanSetting("morphe_unwatched_videos_search", TRUE,
            parentsAny(HIDE_WATCHED_VIDEOS, UNWATCHED_VIDEOS_BUTTON));
    public static final BooleanSetting UNWATCHED_VIDEOS_CHANNELS = new BooleanSetting("morphe_unwatched_videos_channels", TRUE,
            parentsAny(HIDE_WATCHED_VIDEOS, UNWATCHED_VIDEOS_BUTTON));
    /** Videos watched to this percentage or more are hidden. */
    public static final IntegerSetting WATCHED_VIDEO_PERCENTAGE = new IntegerSetting("morphe_watched_video_percentage", 90,
            new SliderConfig(1, 100, 1, "%"),
            parentsAny(HIDE_WATCHED_VIDEOS, UNWATCHED_VIDEOS_BUTTON));


    // PreferenceScreen: General
    /** Precompiled presets work on Android 8+, while arbitrary colors require Android 11+. */
    public static final StringSetting DARK_THEME = new StringSetting(
            "morphe_dark_theme", ThemePatch.DEFAULT_DARK_THEME, true);
    public static final StringSetting DARK_THEME_CUSTOM_COLOR = new StringSetting(
            "morphe_dark_theme_custom_color", ThemePatch.DEFAULT_DARK_THEME_CUSTOM_COLOR, true,
            customThemeAvailability(DARK_THEME));
    /** Precompiled presets work on Android 8+, while arbitrary colors require Android 11+. */
    public static final StringSetting LIGHT_THEME = new StringSetting(
            "morphe_light_theme", ThemePatch.DEFAULT_LIGHT_THEME, true);
    public static final StringSetting LIGHT_THEME_CUSTOM_COLOR = new StringSetting(
            "morphe_light_theme_custom_color", ThemePatch.DEFAULT_LIGHT_THEME_CUSTOM_COLOR, true,
            customThemeAvailability(LIGHT_THEME));
    public static final StringSetting NOTIFICATION_DOT_COLOR = new StringSetting(
            "morphe_notification_dot_color", ThemePatch.DEFAULT_NOTIFICATION_DOT_COLOR, true,
            notificationDotColorAvailability());
    public static final BooleanSetting THEME_COLOR_CHANGE_FOREGROUND = new BooleanSetting(
            "morphe_theme_color_change_foreground", FALSE, true,
            themeColorChangeForegroundAvailability());
    /** Remembers YouTube's forced appearance before its resolver runs on the next process start. */
    public static final BooleanSetting THEME_LAST_USED_DARK_MODE = new BooleanSetting(
            "morphe_theme_last_used_dark_mode", BaseThemeUtils.isDarkModeEnabled(), false, false);
    public static final EnumSetting<StartPage> CHANGE_START_PAGE = new EnumSetting<>("revanced_change_start_page", StartPage.DEFAULT, true);
    public static final BooleanSetting CHANGE_START_PAGE_TYPE = new BooleanSetting("revanced_change_start_page_type", FALSE, true,
            new ChangeStartPagePatch.ChangeStartPageTypeAvailability());
    public static final BooleanSetting DISABLE_SIGNIN_TO_TV_POPUP = new BooleanSetting("revanced_disable_signin_to_tv_popup", FALSE);
    public static final EnumSetting<SplashScreenAnimationStyle> SPLASH_SCREEN_ANIMATION_STYLE = new EnumSetting<>("morphe_splash_screen_animation_style", SplashScreenAnimationStyle.FPS_60_ONE_SECOND, true);
    /** Makes the static Android starting-window splash icon transparent. */
    public static final BooleanSetting DISABLE_SYSTEM_SPLASH = new BooleanSetting("morphe_disable_system_splash", FALSE, true);
    public static final BooleanSetting ENABLE_GRADIENT_LOADING_SCREEN = new BooleanSetting("revanced_enable_gradient_loading_screen", FALSE, true);
    public static final BooleanSetting HIDE_FLOATING_MICROPHONE = new BooleanSetting("revanced_hide_floating_microphone", TRUE, true);
    public static final BooleanSetting HIDE_VISUAL_SPACER = new BooleanSetting("revanced_hide_visual_spacer", TRUE, true);
    public static final BooleanSetting HIDE_SYNC_BUTTON = new BooleanSetting("morphe_hide_sync_button", FALSE, true);
    public static final BooleanSetting HIDE_HELP_FEEDBACK_MENU = new BooleanSetting("revanced_hide_help_feedback_menu", FALSE, true);
    public static final BooleanSetting REMOVE_VIEWER_DISCRETION_DIALOG = new BooleanSetting("revanced_remove_viewer_discretion_dialog", FALSE);
    public static final BooleanSetting FIX_TRANSCRIPT = new BooleanSetting("revanced_fix_transcript", TRUE, true);
    public static final BooleanSetting SET_TRANSCRIPT_COOKIES = new BooleanSetting("revanced_set_transcript_cookies", FALSE, true, "revanced_set_transcript_cookies_user_dialog_message");
    public static final BooleanSetting SET_TRANSCRIPT_COOKIES_ALL = new BooleanSetting("revanced_set_transcript_cookies_all", FALSE, true, parent(SET_TRANSCRIPT_COOKIES));
    public static final StringSetting TRANSCRIPT_COOKIES = new StringSetting("revanced_transcript_cookies", "", true, parent(SET_TRANSCRIPT_COOKIES));
    public static final BooleanSetting TRANSCRIPT_SEARCH = new BooleanSetting("morphe_transcript_search", FALSE, true);
    public static final BooleanSetting TRANSCRIPT_SEARCH_FLYOUT =
            new BooleanSetting("morphe_transcript_search_flyout", TRUE, parent(TRANSCRIPT_SEARCH));
    public static final BooleanSetting COPY_TRANSCRIPT = new BooleanSetting("morphe_transcript_copy", FALSE);
    public static final BooleanSetting COPY_TRANSCRIPT_TIMESTAMPS =
            new BooleanSetting("morphe_transcript_copy_timestamps", FALSE, parent(COPY_TRANSCRIPT));
    public static final BooleanSetting COPY_TRANSCRIPT_CHAPTERS =
            new BooleanSetting("morphe_transcript_copy_chapters", FALSE, parent(COPY_TRANSCRIPT));
    public static final BooleanSetting COPY_TRANSCRIPT_SHORTS_FLYOUT =
            new BooleanSetting("morphe_transcript_copy_shorts_flyout", FALSE, parent(COPY_TRANSCRIPT));

    public static final EnumSetting<FormFactor> CHANGE_FORM_FACTOR = new EnumSetting<>("revanced_change_form_factor", FormFactor.DEFAULT, true, "revanced_change_form_factor_user_dialog_message");
    private static final BooleanSetting DEPRECATED_TABLET_LAYOUT_IN_PLAYER =
            new BooleanSetting("morphe_tablet_layout_in_player", FALSE, false, false);
    public static final BooleanSetting DISABLE_LAYOUT_UPDATES = new BooleanSetting("revanced_disable_layout_updates", FALSE, true, "revanced_disable_layout_updates_user_dialog_message");
    public static final EnumSetting<AnimationsMode> FORCE_ANIMATIONS = new EnumSetting<>("morphe_force_animations", AnimationsMode.DEFAULT);
    public static final BooleanSetting ANIMATE_SEARCH_CURSOR = new BooleanSetting(
            "morphe_animate_search_cursor", TRUE, new Availability() {
                @Override
                public boolean isVisible() {
                    return Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q;
                }

                @Override
                public boolean isAvailable() {
                    return isVisible() && FORCE_ANIMATIONS.get() != AnimationsMode.ALWAYS_OFF;
                }

                @Override
                public java.util.List<Setting<?>> getParentSettings() {
                    return java.util.Collections.singletonList(FORCE_ANIMATIONS);
                }
            });
    public static final BooleanSetting HIDE_STATUS_BAR = new BooleanSetting("revanced_hide_status_bar", FALSE, true);
    public static final BooleanSetting FIX_STATUS_BAR_LAYOUT =
            new BooleanSetting("morphe_fix_status_bar_layout", TRUE, true);
    public static final BooleanSetting WINDOW_ABOVE_NAVIGATION_BAR =
            new BooleanSetting("morphe_window_above_navigation_bar", FALSE, false, false);

    /** Device layout observation, not a user preference or an exported setting. */
    public static final BooleanSetting WINDOW_BELOW_STATUS_BAR =
            new BooleanSetting("revanced_window_below_status_bar", FALSE, false, false);
    public static final EnumSetting<StatusBarTranslucency> STATUS_BAR_TRANSLUCENCY = new EnumSetting<>("revanced_status_bar_translucency", StatusBarTranslucency.DEFAULT, true);
    public static final BooleanSetting FIX_HYPE_BUTTON_ICON = new BooleanSetting("revanced_fix_hype_button_icon", TRUE, true, "revanced_fix_hype_button_icon_user_dialog_message");
    public static final BooleanSetting RESTORE_OLD_SETTINGS_MENUS = new BooleanSetting("revanced_restore_old_settings_menus", FALSE, true);
    public static final EnumSetting<RvxSettingsIcon> SETTINGS_MENU_ICON = new EnumSetting<>("revanced_settings_menu_icon", RvxSettingsIcon.EXTENSION, true);
    public static final BooleanSetting SETTINGS_MARK_SEEN_SHORTCUT =
            new BooleanSetting("morphe_settings_new_indicator_shortcut", FALSE);
    public static final EnumSetting<SettingsIconStyle> SETTINGS_ICON_STYLE = new EnumSetting<>("revanced_settings_icon_style", SettingsIconStyle.REGULAR, true);
    public static final BooleanSetting SETTINGS_ICON_APPLY_TO_ALL = new BooleanSetting("revanced_settings_icon_apply_to_all", TRUE, true);
    public static final BooleanSetting SPOOF_APP_VERSION = new BooleanSetting("revanced_spoof_app_version", PatchStatus.SpoofAppVersionDefaultBoolean(), true, "revanced_spoof_app_version_user_dialog_message");
    public static final StringSetting SPOOF_APP_VERSION_TARGET = new StringSetting("revanced_spoof_app_version_target", PatchStatus.SpoofAppVersionDefaultString(), true, parent(SPOOF_APP_VERSION));

    // PreferenceScreen: General - Ghost mode
    public static final BooleanSetting GHOST_PLAY_ENABLED =
            new BooleanSetting("morphe_ghost_play_enabled", FALSE, true);
    public static final BooleanSetting GHOST_PLAY_MODE_ACTIVE =
            new BooleanSetting("morphe_ghost_play_mode_active", FALSE, parent(GHOST_PLAY_ENABLED));
    public static final BooleanSetting GHOST_PLAY_PERSIST_MODE =
            new BooleanSetting("morphe_ghost_play_persist_mode", FALSE, parent(GHOST_PLAY_ENABLED));
    public static final BooleanSetting GHOST_PLAY_TOOLBAR_BUTTON =
            new BooleanSetting("morphe_ghost_play_toolbar_button", TRUE, parent(GHOST_PLAY_ENABLED));
    public static final BooleanSetting GHOST_PLAY_FLYOUT_BUTTON =
            new BooleanSetting("morphe_ghost_play_flyout_button", TRUE, parent(GHOST_PLAY_ENABLED));
    public static final BooleanSetting GHOST_PLAY_PLAYER_BUTTON =
            new BooleanSetting("morphe_ghost_play_player_button", TRUE, true, parent(GHOST_PLAY_ENABLED));
    public static final BooleanSetting GHOST_PLAY_ANONYMIZE_REQUESTS =
            new BooleanSetting("morphe_ghost_play_anonymize_requests", FALSE, parent(GHOST_PLAY_ENABLED));
    public static final BooleanSetting GHOST_PLAY_AUTO_SHORTS =
            new BooleanSetting("morphe_ghost_play_auto_shorts", FALSE, parent(GHOST_PLAY_ENABLED));
    public static final BooleanSetting GHOST_PLAY_AUTO_SEARCH =
            new BooleanSetting("morphe_ghost_play_auto_search", FALSE, parent(GHOST_PLAY_ENABLED));
    public static final EnumSetting<GhostExternalLinks.Mode> GHOST_PLAY_EXTERNAL_LINKS = new EnumSetting<>(
            "morphe_ghost_play_external_links", GhostExternalLinks.Mode.NORMAL, parent(GHOST_PLAY_ENABLED));
    public static final BooleanSetting GHOST_PLAY_EXTERNAL_LINKS_SHARE =
            new BooleanSetting("morphe_ghost_play_external_links_share", FALSE, parent(GHOST_PLAY_ENABLED));
    public static final BooleanSetting GHOST_PLAY_LOCAL_HISTORY =
            new BooleanSetting("morphe_ghost_play_local_history", FALSE, parent(GHOST_PLAY_ENABLED));
    public static final IntegerSetting GHOST_PLAY_HISTORY_LIMIT = new IntegerSetting(
            "morphe_ghost_play_history_limit", 500, parentsAll(GHOST_PLAY_ENABLED, GHOST_PLAY_LOCAL_HISTORY));

    // PreferenceScreen: General - Account menu
    public static final BooleanSetting HIDE_ACCOUNT_MENU = new BooleanSetting("revanced_hide_account_menu", FALSE);
    public static final BooleanSetting HIDE_ACCOUNT_MENU_FILTER_TYPE = new BooleanSetting("revanced_hide_account_menu_filter_type", FALSE, true, parent(HIDE_ACCOUNT_MENU));
    public static final StringSetting HIDE_ACCOUNT_MENU_FILTER_STRINGS = new StringSetting("revanced_hide_account_menu_filter_strings", "", true, parent(HIDE_ACCOUNT_MENU));
    public static final BooleanSetting HIDE_HANDLE = new BooleanSetting("revanced_hide_handle", FALSE, true);

    // PreferenceScreen: General - Custom filter
    public static final BooleanSetting CUSTOM_FILTER = new BooleanSetting("revanced_custom_filter", FALSE);
    public static final StringSetting CUSTOM_FILTER_STRINGS = new StringSetting("revanced_custom_filter_strings", "", true, parent(CUSTOM_FILTER));

    // Settings menu filter
    public static final StringSetting SETTINGS_MENU_FILTER_STRINGS = new StringSetting("morphe_settings_menu_filter_strings", "", true);
    public static final StringSetting SETTINGS_MENU_FILTER_DISCOVERED = new StringSetting("morphe_settings_menu_filter_discovered", "", true, false);

    // PreferenceScreen: General - Navigation bar
    public static final BooleanSetting SWITCH_CREATE_WITH_NOTIFICATIONS_BUTTON = new BooleanSetting("revanced_switch_create_with_notifications_button", TRUE, true,
            "revanced_switch_create_with_notifications_button_user_dialog_message");
    public static final BooleanSetting HIDE_NAVIGATION_CREATE_BUTTON = new BooleanSetting("revanced_hide_navigation_create_button", FALSE, true, parentInverted(SWITCH_CREATE_WITH_NOTIFICATIONS_BUTTON));
    public static final BooleanSetting HIDE_NAVIGATION_HOME_BUTTON = new BooleanSetting("revanced_hide_navigation_home_button", FALSE, true);
    public static final BooleanSetting HIDE_NAVIGATION_LIBRARY_BUTTON = new BooleanSetting("revanced_hide_navigation_library_button", FALSE, true);
    public static final BooleanSetting HIDE_NAVIGATION_NOTIFICATIONS_BUTTON = new BooleanSetting("revanced_hide_navigation_notifications_button", FALSE, true, parent(SWITCH_CREATE_WITH_NOTIFICATIONS_BUTTON));
    public static final BooleanSetting HIDE_NAVIGATION_SHORTS_BUTTON = new BooleanSetting("revanced_hide_navigation_shorts_button", FALSE, true);
    public static final BooleanSetting HIDE_NAVIGATION_SUBSCRIPTIONS_BUTTON = new BooleanSetting("revanced_hide_navigation_subscriptions_button", FALSE, true);
    public static final BooleanSetting HIDE_NAVIGATION_LABEL = new BooleanSetting("revanced_hide_navigation_label", FALSE, true);
    public static final BooleanSetting HIDE_NAVIGATION_NEW_CONTENT_DOT = new BooleanSetting("revanced_hide_navigation_new_content_dot", FALSE, true);
    private static final BooleanSetting DEPRECATED_DISABLE_TRANSLUCENT_NAVIGATION_BAR = new BooleanSetting("revanced_disable_translucent_navigation_bar", FALSE);
    public static final BooleanSetting HIDE_NAVIGATION_BAR = new BooleanSetting("revanced_hide_navigation_bar", FALSE, true);
    public static final BooleanSetting SWIPE_NAVIGATION =
            new BooleanSetting("revanced_swipe_navigation", FALSE, true, parentInverted(HIDE_NAVIGATION_BAR));
    public static final BooleanSetting MOVE_YOU_BUTTON_TO_TOOLBAR =
            new BooleanSetting("morphe_move_you_button_to_toolbar", FALSE, true);
    public static final BooleanSetting YOU_BUTTON_ACCOUNT_SWITCHER = new BooleanSetting(
            "morphe_you_button_account_switcher", FALSE, true,
            parentsAll(parentInverted(HIDE_NAVIGATION_LIBRARY_BUTTON),
                    parentsAny(parentInverted(HIDE_NAVIGATION_BAR), parent(MOVE_YOU_BUTTON_TO_TOOLBAR))));
    public static final EnumSetting<NavigationBarStyle> NAVIGATION_BAR_STYLE = new EnumSetting<>("morphe_navigation_bar_style", NavigationBarStyle.DEFAULT, true, "morphe_navigation_bar_style_user_dialog_message", parentInverted(HIDE_NAVIGATION_BAR));
    public static final BooleanSetting OPAQUE_SYSTEM_NAVIGATION_BAR_LIGHT = new BooleanSetting(
            "morphe_opaque_system_navigation_bar_light", FALSE, true,
            () -> Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU);
    public static final BooleanSetting OPAQUE_SYSTEM_NAVIGATION_BAR_DARK = new BooleanSetting(
            "morphe_opaque_system_navigation_bar_dark", FALSE, true,
            () -> Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU);
    public static final BooleanSetting NAVIGATION_BAR_GLASS = new BooleanSetting(
            "morphe_navigation_bar_glass", FALSE, true,
            parentsAll(parentInverted(HIDE_NAVIGATION_BAR), new GlassNavigationBar.GlassAvailability()));

    public static final BooleanSetting LIQUID_GLASS = new BooleanSetting("morphe_liquid_glass", FALSE, true);
    public static final IntegerSetting LIQUID_GLASS_TINT_OPACITY = new IntegerSetting(
            "morphe_liquid_glass_tint_opacity", 22, true, new SliderConfig(0, 100, 1, "%"), parent(LIQUID_GLASS));
    public static final BooleanSetting LIQUID_GLASS_NAVIGATION_BAR = new BooleanSetting(
            "morphe_liquid_glass_navigation_bar", TRUE, true,
            parentsAll(parent(LIQUID_GLASS), parent(NAVIGATION_BAR_GLASS), parentInverted(HIDE_NAVIGATION_BAR),
                    new GlassNavigationBar.GlassAvailability()));

    public static final BooleanSetting NAVIGATION_BAR_LIQUID_GLASS_SEARCH = new BooleanSetting(
            "morphe_navigation_bar_liquid_glass_search", TRUE, true,
            parentsAll(parent(NAVIGATION_BAR_GLASS), parentInverted(HIDE_NAVIGATION_BAR),
                    new GlassNavigationBar.GlassAvailability(),
                    new GlassNavigationBar.LiquidGlassTouchAvailability()));

    public static final BooleanSetting NAVIGATION_BAR_LIQUID_GLASS_HOLD_DRAG = new BooleanSetting(
            "morphe_navigation_bar_liquid_glass_hold_drag", TRUE, true,
            parentsAll(parent(NAVIGATION_BAR_GLASS), parentInverted(HIDE_NAVIGATION_BAR),
                    new GlassNavigationBar.GlassAvailability(),
                    new GlassNavigationBar.LiquidGlassTouchAvailability()));

    public static final IntegerSetting NAVIGATION_BAR_GLASS_OPACITY = new IntegerSetting(
            "morphe_navigation_bar_glass_opacity", 50, true, new SliderConfig(0, 100, 1, "%"),
            parentsAll(parent(NAVIGATION_BAR_GLASS), parentInverted(HIDE_NAVIGATION_BAR),
                    new GlassNavigationBar.GlassAvailability()));

    public static final IntegerSetting NAVIGATION_BAR_GLASS_HEIGHT = new IntegerSetting(
            "morphe_navigation_bar_glass_height", 100, true, new SliderConfig(60, 160, 5, "%"),
            parentsAll(parent(NAVIGATION_BAR_GLASS), parentInverted(HIDE_NAVIGATION_BAR),
                    new GlassNavigationBar.GlassAvailability()));

    public static final IntegerSetting NAVIGATION_BAR_GLASS_WIDTH = new IntegerSetting(
            "morphe_navigation_bar_glass_width", 100, true, new SliderConfig(50, 100, 5, "%"),
            parentsAll(parent(NAVIGATION_BAR_GLASS), parentInverted(HIDE_NAVIGATION_BAR),
                    new GlassNavigationBar.GlassAvailability()));

    public static final IntegerSetting NAVIGATION_BAR_GLASS_BUTTON_SPACING = new IntegerSetting(
            "morphe_navigation_bar_glass_button_spacing", 48, true, new SliderConfig(8, 96, 4, "dp"),
            parentsAll(parent(NAVIGATION_BAR_GLASS), parentInverted(HIDE_NAVIGATION_BAR),
                    new GlassNavigationBar.GlassAvailability()));

    public static final IntegerSetting NAVIGATION_BAR_GLASS_BOTTOM_SPACING = new IntegerSetting(
            "morphe_navigation_bar_glass_bottom_spacing", 10, true, new SliderConfig(0, 96, 2, "dp"),
            parentsAll(parent(NAVIGATION_BAR_GLASS), parentInverted(HIDE_NAVIGATION_BAR),
                    new GlassNavigationBar.GlassAvailability()));

    public static final BooleanSetting NAVIGATION_BAR_GLASS_ROUND = new BooleanSetting(
            "morphe_navigation_bar_glass_round", TRUE, true,
            parentsAll(parent(NAVIGATION_BAR_GLASS), parentInverted(HIDE_NAVIGATION_BAR),
                    new GlassNavigationBar.GlassAvailability()));

    public static final BooleanSetting NAVIGATION_BAR_GLASS_EDGE = new BooleanSetting(
            "morphe_navigation_bar_glass_edge", TRUE, true,
            parentsAll(parent(NAVIGATION_BAR_GLASS), parentInverted(HIDE_NAVIGATION_BAR),
                    new GlassNavigationBar.GlassAvailability()));

    public static final IntegerSetting NAVIGATION_BAR_GLASS_BOTTOM_MARGIN = new IntegerSetting(
            "morphe_navigation_bar_glass_bottom_margin", 0, true, new SliderConfig(0, 48, 1, "dp"),
            parentsAll(parent(NAVIGATION_BAR_GLASS), parentInverted(HIDE_NAVIGATION_BAR),
                    new GlassNavigationBar.GlassAvailability()));

    // The glass navigation bar sets the spacing of its buttons.
    public static final BooleanSetting ENABLE_NARROW_NAVIGATION_BUTTONS = new BooleanSetting(
            "revanced_enable_narrow_navigation_buttons", FALSE, true,
            parentsAll(parentInverted(HIDE_NAVIGATION_BAR), parentInverted(NAVIGATION_BAR_GLASS)));
    public static final BooleanSetting DISABLE_AUTO_HIDE_NAVIGATION_BAR = new BooleanSetting("morphe_disable_auto_hide_navigation_bar", FALSE, true, parentInverted(HIDE_NAVIGATION_BAR));
    public static final BooleanSetting DISABLE_ICON_ONLY_NAVIGATION_BUTTONS = new BooleanSetting("morphe_disable_icon_only_navigation_buttons", TRUE, true, parentInverted(HIDE_NAVIGATION_BAR));
    public static final BooleanSetting DISABLE_TOOLBAR_NAVIGATION_TABS = new BooleanSetting("morphe_disable_toolbar_navigation_tabs", TRUE, true, parentInverted(HIDE_NAVIGATION_BAR));
    public static final BooleanSetting NAVIGATION_BAR_ANIMATIONS = new BooleanSetting("revanced_navigation_bar_animations", FALSE, true, parentInverted(HIDE_NAVIGATION_BAR));
    public static final BooleanSetting SHOW_SETTINGS_BUTTON = new BooleanSetting("revanced_show_settings_button", FALSE, true, parentInverted(HIDE_NAVIGATION_BAR));
    public static final BooleanSetting SHOW_SETTINGS_BUTTON_TYPE = new BooleanSetting("revanced_show_settings_button_type", FALSE, true, parent(SHOW_SETTINGS_BUTTON));
    public static final BooleanSetting SHOW_DOWNLOADS_BUTTON = new BooleanSetting(
            "morphe_show_downloads_button", FALSE, true, parentInverted(HIDE_NAVIGATION_BAR));
    public static final BooleanSetting SHOW_HISTORY_BUTTON = new BooleanSetting(
            "morphe_show_history_button", FALSE, true, parentInverted(HIDE_NAVIGATION_BAR));
    public static final BooleanSetting SHOW_WATCH_LATER_BUTTON = new BooleanSetting("morphe_show_watch_later_button", FALSE, true, parentInverted(HIDE_NAVIGATION_BAR));
    public static final BooleanSetting HIDE_NAVIGATION_EXPLORE_BUTTON = new BooleanSetting("revanced_hide_navigation_explore_button", FALSE, true);
    public static final BooleanSetting SHOW_SEARCH_BUTTON = new BooleanSetting("revanced_show_search_button", FALSE, true, parentInverted(HIDE_NAVIGATION_BAR));
    /**
     * Comma-separated navigation item names in the order selected by the user. An empty value
     * preserves YouTube's original order.
     */
    public static final StringSetting NAVIGATION_BAR_ORDER = new StringSetting(
            "revanced_navigation_bar_order", "", true, parentInverted(HIDE_NAVIGATION_BAR));

    // PreferenceScreen: General - Override buttons
    public static final BooleanSetting OVERRIDE_PLAYLIST_DOWNLOAD_BUTTON = new BooleanSetting("revanced_override_playlist_download_button", FALSE, true);
    public static final BooleanSetting OVERRIDE_PLAY_NEXT_IN_QUEUE = new BooleanSetting("revanced_override_play_next_in_queue", FALSE, true);
    public static final BooleanSetting OVERRIDE_VIDEO_DOWNLOAD_BUTTON = new BooleanSetting("revanced_override_video_download_button", FALSE, true);
    public static final BooleanSetting OVERRIDE_VIDEO_DOWNLOAD_BUTTON_QUEUE_MANAGER = new BooleanSetting("revanced_override_video_download_button_queue_manager", FALSE, true,
            "revanced_queue_manager_user_dialog_message", parent(OVERRIDE_VIDEO_DOWNLOAD_BUTTON));
    public static final BooleanSetting IN_APP_DOWNLOADER = new BooleanSetting("revanced_in_app_downloader", FALSE);
    public static final BooleanSetting EXTERNAL_DOWNLOADER_QUICK_MENU = new BooleanSetting("morphe_external_downloader_quick_menu", FALSE, parentInverted(IN_APP_DOWNLOADER));
    public static final BooleanSetting REPLACE_DOWNLOADS_PAGE = new BooleanSetting("revanced_replace_downloads_page", FALSE, parent(IN_APP_DOWNLOADER));
    public static final BooleanSetting SHOW_OFFLINE_LIBRARY_BUTTON = new BooleanSetting("revanced_show_offline_library_button", TRUE, true, parent(IN_APP_DOWNLOADER));
    // Open downloads in YouTube's own player.
    public static final BooleanSetting OFFLINE_USE_YOUTUBE_PLAYER = new BooleanSetting("revanced_offline_use_youtube_player", TRUE, parent(IN_APP_DOWNLOADER));
    public static final StringSetting OFFLINE_LIBRARY_SORT = new StringSetting("revanced_offline_library_sort", "NEWEST", false, false);
    public static final StringSetting OFFLINE_ASPECT_MODE =
            new StringSetting("revanced_offline_aspect_mode", "FIT", false, false);
    public static final BooleanSetting OFFLINE_REMAINING_TIME =
            new BooleanSetting("revanced_offline_remaining_time", FALSE, false, false);
    public static final BooleanSetting OFFLINE_SUBTITLES_INCLUDE =
            new BooleanSetting("revanced_offline_subtitles_include", FALSE, false, false);
    public static final BooleanSetting OFFLINE_SPONSORBLOCK_INCLUDE =
            new BooleanSetting("revanced_offline_sponsorblock_include", FALSE, false, false);
    public static final BooleanSetting OFFLINE_VOICE_OVER_INCLUDE =
            new BooleanSetting("revanced_offline_voice_over_include", FALSE, false, false);
    public static final StringSetting OFFLINE_SUBTITLES_LANGUAGES =
            new StringSetting("revanced_offline_subtitles_languages", "", false, false);
    public static final StringSetting OFFLINE_SUBTITLES_FORMAT =
            new StringSetting("revanced_offline_subtitles_format", "srt", false, false);
    public static final StringSetting OFFLINE_SUBTITLES_STYLE =
            new StringSetting("revanced_offline_subtitles_style", "1,0,0,60,1,,v2,50,0,#FFFFFF", false, false);
    public static final BooleanSetting OFFLINE_CODEC_H264 = new BooleanSetting(
            "revanced_offline_codec_h264", TRUE, parent(IN_APP_DOWNLOADER));
    public static final BooleanSetting OFFLINE_CODEC_VP9 = new BooleanSetting(
            "revanced_offline_codec_vp9", TRUE, parent(IN_APP_DOWNLOADER));
    public static final BooleanSetting OFFLINE_CODEC_AV1 = new BooleanSetting(
            "revanced_offline_codec_av1", TRUE, parent(IN_APP_DOWNLOADER));
    public static final BooleanSetting OFFLINE_AUDIO_OPUS = new BooleanSetting(
            "revanced_offline_audio_opus", TRUE, parent(IN_APP_DOWNLOADER));
    public static final BooleanSetting OFFLINE_AUDIO_AAC = new BooleanSetting(
            "revanced_offline_audio_aac", TRUE, parent(IN_APP_DOWNLOADER));
    public static final BooleanSetting OFFLINE_SHOW_FORMAT_IDS = new BooleanSetting(
            "revanced_offline_show_format_ids", FALSE, parent(IN_APP_DOWNLOADER));
    public static final BooleanSetting OFFLINE_SHOW_OPTION_ICONS = new BooleanSetting(
            "revanced_offline_show_option_icons", FALSE, parent(IN_APP_DOWNLOADER));
    public static final IntegerSetting OFFLINE_SPEED_LIMIT = new IntegerSetting(
            "revanced_offline_speed_limit", 0, parent(IN_APP_DOWNLOADER));
    public static final IntegerSetting OFFLINE_MIN_HEIGHT = new IntegerSetting(
            "revanced_offline_min_height", 144, parent(IN_APP_DOWNLOADER));
    public static final IntegerSetting OFFLINE_MAX_HEIGHT = new IntegerSetting(
            "revanced_offline_max_height", 4320, parent(IN_APP_DOWNLOADER));
    public static final StringSetting OFFLINE_VIDEO_FOLDER = new StringSetting(
            "revanced_offline_video_folder", "RVX/Video", parent(IN_APP_DOWNLOADER));
    public static final StringSetting OFFLINE_AUDIO_FOLDER = new StringSetting(
            "revanced_offline_audio_folder", "RVX/Audio", parent(IN_APP_DOWNLOADER));
    public static final StringSetting OFFLINE_THUMBNAIL_FOLDER = new StringSetting(
            "revanced_offline_thumbnail_folder", "RVX/Thumbnails", parent(IN_APP_DOWNLOADER));
    public static final BooleanSetting OFFLINE_SAVE_THUMBNAIL = new BooleanSetting(
            "revanced_offline_save_thumbnail", FALSE, parent(IN_APP_DOWNLOADER));
    public static final BooleanSetting OFFLINE_FILE_NAME_VIDEO_ID = new BooleanSetting(
            "revanced_offline_file_name_video_id", TRUE, parent(IN_APP_DOWNLOADER));
    public static final BooleanSetting MARK_DOWNLOADS_AS_WATCHED = new BooleanSetting(
            "morphe_mark_downloads_as_watched", FALSE, parent(IN_APP_DOWNLOADER));
    public static final StringSetting EXTERNAL_DOWNLOADER_PACKAGE_NAME_PLAYLIST = new StringSetting("revanced_external_downloader_package_name_playlist", "com.deniscerri.ytdl");
    public static final StringSetting EXTERNAL_DOWNLOADER_PACKAGE_NAME_VIDEO = new StringSetting("revanced_external_downloader_package_name_video", "com.deniscerri.ytdl", false, parentInverted(IN_APP_DOWNLOADER));
    public static final StringSetting EXTERNAL_DOWNLOADER_PACKAGE_NAME_VIDEO_LONG_PRESS = new StringSetting("revanced_external_downloader_package_name_video_long_press", "com.maheshtechnicals.sealplus");
    public static final BooleanSetting OVERRIDE_YOUTUBE_MUSIC_BUTTONS = new BooleanSetting("morphe_override_youtube_music_buttons", FALSE, true);
    public static final StringSetting MORPHE_MUSIC_PACKAGE_NAME = new StringSetting("morphe_music_package_name", "anddea.youtube.music", true, parent(OVERRIDE_YOUTUBE_MUSIC_BUTTONS));

    // PreferenceScreen: General - Snack bar
    public static final BooleanSetting HIDE_SNACK_BAR = new BooleanSetting("revanced_hide_snack_bar", FALSE, true);
    public static final BooleanSetting HIDE_SERVER_SIDE_SNACK_BAR = new BooleanSetting("revanced_hide_server_side_snack_bar", FALSE, true);
    public static final BooleanSetting CHANGE_SERVER_SIDE_SNACK_BAR_BACKGROUND = new BooleanSetting("revanced_change_server_side_snack_bar_background", FALSE, true, "revanced_change_server_side_snack_bar_background_user_dialog_message");
    public static final BooleanSetting INVERT_SNACK_BAR_THEME = new BooleanSetting("revanced_invert_snack_bar_theme", FALSE, true);
    public static final FloatSetting SNACK_BAR_CORNER_RADIUS = new FloatSetting(
            "revanced_snack_bar_corner_radius", 8f, new SliderConfig(0, 40, 0.5, "dp"));
    public static final StringSetting SNACK_BAR_DARK_FILL = new StringSetting(
            "revanced_snack_bar_dark_fill", "#FF0F0F0F");
    public static final StringSetting SNACK_BAR_LIGHT_FILL = new StringSetting(
            "revanced_snack_bar_light_fill", "#FFF1F1F1");

    public enum SnackBarBorderPreset { CUSTOM, CHIP }

    public static final EnumSetting<SnackBarBorderPreset> SNACK_BAR_BORDER_PRESET = new EnumSetting<>(
            "revanced_snack_bar_border_preset", SnackBarBorderPreset.CUSTOM);
    public static final StringSetting SNACK_BAR_STROKE_COLOR = new StringSetting(
            "revanced_snack_bar_stroke_color", "#FF3EA6FF",
            SNACK_BAR_BORDER_PRESET.availability(SnackBarBorderPreset.CUSTOM));
    public static final FloatSetting SNACK_BAR_STROKE_WIDTH = new FloatSetting(
            "revanced_snack_bar_stroke_width", 0f, new SliderConfig(0, 8, 0.5, "dp"));
    public static final BooleanSetting SNACK_BAR_PLAYLIST_RADIUS = new BooleanSetting(
            "revanced_snack_bar_playlist_radius", FALSE);
    public static final BooleanSetting SNACK_BAR_PLAYLIST_BORDER = new BooleanSetting(
            "revanced_snack_bar_playlist_border", FALSE);

    // PreferenceScreen: General - Toolbar
    public static final BooleanSetting CHANGE_YOUTUBE_HEADER = new BooleanSetting("revanced_change_youtube_header", TRUE, true);
    public static final BooleanSetting ENABLE_WIDE_SEARCH_BAR = new BooleanSetting("revanced_enable_wide_search_bar", FALSE, true);
    public static final BooleanSetting ENABLE_WIDE_SEARCH_BAR_WITH_HEADER = new BooleanSetting("revanced_enable_wide_search_bar_with_header", TRUE, true,
            parent(ENABLE_WIDE_SEARCH_BAR));
    public static final BooleanSetting ENABLE_WIDE_SEARCH_BAR_IN_YOU_TAB = new BooleanSetting(
            "revanced_enable_wide_search_bar_in_you_tab", FALSE, true, parent(ENABLE_WIDE_SEARCH_BAR));
    public static final BooleanSetting ENABLE_WIDE_SEARCH_BAR_GLASS = new BooleanSetting(
            "revanced_enable_wide_search_bar_glass", FALSE, true, parent(ENABLE_WIDE_SEARCH_BAR));
    public static final BooleanSetting HIDE_TOOLBAR_CAST_BUTTON =
            new BooleanSetting("revanced_hide_toolbar_cast_button", !PatchStatus.Casting(), true);
    public static final BooleanSetting HIDE_TOOLBAR_COMPANION_BUTTON =
            new BooleanSetting("morphe_hide_toolbar_companion_button", FALSE, true);
    public static final BooleanSetting HIDE_TOOLBAR_CREATE_BUTTON = new BooleanSetting("revanced_hide_toolbar_create_button", FALSE, true);
    public static final BooleanSetting HIDE_TOOLBAR_NOTIFICATION_BUTTON = new BooleanSetting("revanced_hide_toolbar_notification_button", FALSE, true);
    public static final BooleanSetting HIDE_TOOLBAR_MESSAGES_BUTTON =
            new BooleanSetting("revanced_hide_toolbar_messages_button", FALSE, true);
    public static final BooleanSetting HIDE_TOOLBAR_SEARCH_BUTTON = new BooleanSetting("revanced_hide_toolbar_search_button", FALSE, true);
    public static final BooleanSetting HIDE_SEARCH_TERM_THUMBNAIL = new BooleanSetting("revanced_hide_search_term_thumbnail", FALSE);
    public static final BooleanSetting SEARCH_IN_CHANNEL_DIALOG = new BooleanSetting(
            "revanced_search_in_channel_dialog", TRUE, parentInverted(HIDE_TOOLBAR_SEARCH_BUTTON));
    public static final BooleanSetting SEARCH_IN_CHANNEL_USE_WEBVIEW = new BooleanSetting(
            "revanced_search_in_channel_use_webview", TRUE,
            parentsAll(parentInverted(HIDE_TOOLBAR_SEARCH_BUTTON), parent(SEARCH_IN_CHANNEL_DIALOG)));
    public static final BooleanSetting CHANNEL_SEARCH = new BooleanSetting("morphe_channel_search", FALSE);
    public static final BooleanSetting HIDE_IMAGE_SEARCH_BUTTON = new BooleanSetting("revanced_hide_image_search_button", FALSE, true);
    public static final BooleanSetting HIDE_SEARCH_ASK = new BooleanSetting("morphe_hide_search_ask", FALSE, true);
    public static final BooleanSetting HIDE_SEARCH_BAR_BACK_BUTTON = new BooleanSetting("revanced_hide_search_bar_back_button", FALSE, true);
    public static final BooleanSetting HIDE_VOICE_SEARCH_BUTTON = new BooleanSetting("revanced_hide_voice_search_button", FALSE, true);
    public static final BooleanSetting HIDE_YOU_MAY_LIKE_SECTION = new BooleanSetting("revanced_hide_you_may_like_section", FALSE, true);
    public static final BooleanSetting HIDE_YOUTUBE_DOODLES = new BooleanSetting("revanced_hide_youtube_doodles", FALSE, true, "revanced_hide_youtube_doodles_user_dialog_message");
    public static final BooleanSetting SHOW_TOOLBAR_SETTINGS_BUTTON = new BooleanSetting("revanced_show_toolbar_settings_button", FALSE, true);
    public static final IntegerSetting SHOW_TOOLBAR_SETTINGS_BUTTON_INDEX = new IntegerSetting("revanced_show_toolbar_settings_button_index", 3, true, parent(SHOW_TOOLBAR_SETTINGS_BUTTON));
    public static final BooleanSetting SHOW_TOOLBAR_SETTINGS_BUTTON_TYPE = new BooleanSetting("revanced_show_toolbar_settings_button_type", FALSE, true, parent(SHOW_TOOLBAR_SETTINGS_BUTTON));
    public static final BooleanSetting SHOW_TOOLBAR_SETTINGS_BUTTON_TYPE_IN_YOU_TAB = new BooleanSetting("revanced_show_toolbar_settings_button_type_in_you_tab", TRUE, true, parent(SHOW_TOOLBAR_SETTINGS_BUTTON));
    public static final StringSetting TOOLBAR_BUTTON_ORDER = new StringSetting("revanced_toolbar_button_order", "");

    // Explore menu components
    public static final BooleanSetting HIDE_EXPLORE_BUTTON = new BooleanSetting("morphe_hide_explore_button", FALSE);
    public static final BooleanSetting HIDE_COURSES_MENU = new BooleanSetting("morphe_hide_courses_menu", FALSE, parentInverted(HIDE_EXPLORE_BUTTON));
    public static final BooleanSetting HIDE_FASHION_MENU = new BooleanSetting("morphe_hide_fashion_menu", FALSE, parentInverted(HIDE_EXPLORE_BUTTON));
    public static final BooleanSetting HIDE_GAMING_MENU = new BooleanSetting("morphe_hide_gaming_menu", FALSE, parentInverted(HIDE_EXPLORE_BUTTON));
    public static final BooleanSetting HIDE_HYPE_MENU = new BooleanSetting("morphe_hide_hype_menu", FALSE, parentInverted(HIDE_EXPLORE_BUTTON));
    public static final BooleanSetting HIDE_LEARNING_MENU = new BooleanSetting("morphe_hide_learning_menu", FALSE, parentInverted(HIDE_EXPLORE_BUTTON));
    public static final BooleanSetting HIDE_LIVE_MENU = new BooleanSetting("morphe_hide_live_menu", FALSE, parentInverted(HIDE_EXPLORE_BUTTON));
    public static final BooleanSetting HIDE_MEMBERSHIPS_MENU = new BooleanSetting("morphe_hide_memberships_menu", FALSE, parentInverted(HIDE_EXPLORE_BUTTON));
    public static final BooleanSetting HIDE_MOVIES_MENU = new BooleanSetting("morphe_hide_movies_menu", FALSE, parentInverted(HIDE_EXPLORE_BUTTON));
    public static final BooleanSetting HIDE_MUSIC_MENU = new BooleanSetting("morphe_hide_music_menu", FALSE, parentInverted(HIDE_EXPLORE_BUTTON));
    public static final BooleanSetting HIDE_NEWS_MENU = new BooleanSetting("morphe_hide_news_menu", FALSE, parentInverted(HIDE_EXPLORE_BUTTON));
    public static final BooleanSetting HIDE_PLAYABLES_MENU = new BooleanSetting("morphe_hide_playables_menu", FALSE, parentInverted(HIDE_EXPLORE_BUTTON));
    public static final BooleanSetting HIDE_PODCASTS_MENU = new BooleanSetting("morphe_hide_podcasts_menu", FALSE, parentInverted(HIDE_EXPLORE_BUTTON));
    public static final BooleanSetting HIDE_SHOPPING_MENU = new BooleanSetting("morphe_hide_shopping_menu", FALSE, parentInverted(HIDE_EXPLORE_BUTTON));
    public static final BooleanSetting HIDE_SPORTS_MENU = new BooleanSetting("morphe_hide_sports_menu", FALSE, parentInverted(HIDE_EXPLORE_BUTTON));
    public static final BooleanSetting HIDE_YOUTUBE_CREATE_MENU = new BooleanSetting("morphe_hide_youtube_create_menu", FALSE, parentInverted(HIDE_EXPLORE_BUTTON));
    public static final BooleanSetting HIDE_YOUTUBE_KIDS_MENU = new BooleanSetting("morphe_hide_youtube_kids_menu", FALSE, parentInverted(HIDE_EXPLORE_BUTTON));
    public static final BooleanSetting HIDE_YOUTUBE_MUSIC_MENU = new BooleanSetting("morphe_hide_youtube_music_menu", FALSE, parentInverted(HIDE_EXPLORE_BUTTON));
    public static final BooleanSetting HIDE_YOUTUBE_PREMIUM_MENU = new BooleanSetting("morphe_hide_youtube_premium_menu", FALSE, parentInverted(HIDE_EXPLORE_BUTTON));
    public static final BooleanSetting HIDE_YOUTUBE_STUDIO_MENU = new BooleanSetting("morphe_hide_youtube_studio_menu", FALSE, parentInverted(HIDE_EXPLORE_BUTTON));
    public static final BooleanSetting HIDE_YOUTUBE_WORKS_MENU = new BooleanSetting("morphe_hide_youtube_works_menu", FALSE, parentInverted(HIDE_EXPLORE_BUTTON));
    public static final BooleanSetting HIDE_PRIVACY_TOS_FOOTER = new BooleanSetting("morphe_hide_privacy_tos_footer", FALSE, parentInverted(HIDE_EXPLORE_BUTTON));

    // PreferenceScreen: Player
    public static final IntegerSetting CUSTOM_PLAYER_OVERLAY_OPACITY = new IntegerSetting("revanced_custom_player_overlay_opacity", 100,
            true, new SliderConfig(0, 100, 1, "%"));
    public static final BooleanSetting DISABLE_AUTO_SWITCH_MIX_PLAYLISTS = new BooleanSetting("revanced_disable_auto_switch_mix_playlists", FALSE, true, "revanced_disable_auto_switch_mix_playlists_user_dialog_message");
    public static final BooleanSetting DISABLE_AUTO_PLAYER_POPUP_PANELS = new BooleanSetting("revanced_disable_auto_player_popup_panels", TRUE, true);
    public static final BooleanSetting DISABLE_CONTINUE_WATCHING_PROMPT = new BooleanSetting("revanced_disable_continue_watching_prompt", FALSE);
    public static final BooleanSetting DISABLE_PLAYLIST_AUTOPLAY = new BooleanSetting("revanced_disable_playlist_autoplay", FALSE, true);
    public static final BooleanSetting DISABLE_DOUBLE_TAP_SEEK_PILL =
            new BooleanSetting("morphe_disable_double_tap_seek_pill", FALSE, true);
    public static final BooleanSetting DISABLE_CHAPTER_SKIP_DOUBLE_TAP = new BooleanSetting("revanced_disable_chapter_skip_double_tap", FALSE);
    public static final IntegerSetting DOUBLE_TAP_SEEK_BACKWARD =
            new IntegerSetting("revanced_double_tap_seek_backward", 0);
    public static final IntegerSetting DOUBLE_TAP_SEEK_FORWARD =
            new IntegerSetting("revanced_double_tap_seek_forward", 0);
    public static final BooleanSetting DISABLE_SPEED_OVERLAY = new BooleanSetting("revanced_disable_speed_overlay", FALSE, true);
    public static final FloatSetting SPEED_OVERLAY_VALUE = new FloatSetting("revanced_speed_overlay_value", 2.0f,
            true, new SliderConfig(0, 8, 0.1, "x"), parentInverted(DISABLE_SPEED_OVERLAY));
    public static final BooleanSetting HIDE_CHANNEL_WATERMARK = new BooleanSetting("revanced_hide_channel_watermark", TRUE);
    public static final BooleanSetting HIDE_CROWDFUNDING_BOX = new BooleanSetting("revanced_hide_crowdfunding_box", TRUE, true);
    public static final BooleanSetting HIDE_DOUBLE_TAP_OVERLAY_FILTER = new BooleanSetting("revanced_hide_double_tap_overlay_filter", FALSE, true);
    public static final BooleanSetting HIDE_END_SCREEN_CARDS = new BooleanSetting("revanced_hide_end_screen_cards", FALSE, true);
    public static final BooleanSetting HIDE_END_SCREEN_SUGGESTED_VIDEO = new BooleanSetting("revanced_hide_end_screen_suggested_video", TRUE, true);
    public static final BooleanSetting SKIP_AUTOPLAY_COUNTDOWN = new BooleanSetting("revanced_skip_autoplay_countdown", FALSE, true, parent(HIDE_END_SCREEN_SUGGESTED_VIDEO));
    public static final BooleanSetting HIDE_FILMSTRIP_OVERLAY = new BooleanSetting("revanced_hide_filmstrip_overlay", FALSE, true);
    public static final BooleanSetting HIDE_INFO_CARDS = new BooleanSetting("revanced_hide_info_cards", FALSE, true);
    public static final BooleanSetting HIDE_INFO_PANEL = new BooleanSetting("revanced_hide_info_panel", TRUE);
    public static final BooleanSetting HIDE_MEDICAL_PANEL = new BooleanSetting("revanced_hide_medical_panel", TRUE);
    public static final BooleanSetting HIDE_SEEK_MESSAGE = new BooleanSetting("revanced_hide_seek_message", FALSE, true);
    public static final BooleanSetting HIDE_SEEK_UNDO_MESSAGE = new BooleanSetting("revanced_hide_seek_undo_message", FALSE, true);
    public static final BooleanSetting HIDE_SUGGESTED_ACTION = new BooleanSetting("revanced_hide_suggested_actions", TRUE, true);
    public static final BooleanSetting HIDE_TIMED_REACTIONS = new BooleanSetting("revanced_hide_timed_reactions", TRUE);
    public static final BooleanSetting HIDE_ZOOM_OVERLAY = new BooleanSetting("revanced_hide_zoom_overlay", FALSE, true);
    public static final BooleanSetting SANITIZE_VIDEO_SUBTITLE = new BooleanSetting("revanced_sanitize_video_subtitle", FALSE);

    public static final BooleanSetting HIDE_RELATED_VIDEOS = new BooleanSetting("revanced_hide_related_videos", FALSE, true);


    // PreferenceScreen: Player - Action buttons
    public static final BooleanSetting DISABLE_LIKE_DISLIKE_GLOW = new BooleanSetting("revanced_disable_like_dislike_glow", FALSE);
    public static final BooleanSetting HIDE_ACTION_BAR = new BooleanSetting("revanced_hide_action_bar", FALSE, true);
    public static final BooleanSetting HIDE_ASK_BUTTON = new BooleanSetting("revanced_hide_ask_button", FALSE, true, parentInverted(HIDE_ACTION_BAR));
    public static final BooleanSetting HIDE_CHANNEL_PROFILE_BUTTON = new BooleanSetting("revanced_hide_channel_profile_button", FALSE, true, parentInverted(HIDE_ACTION_BAR));
    public static final BooleanSetting HIDE_CHANNEL_PROFILE_SUBSCRIBE_BUTTON = new BooleanSetting("revanced_hide_channel_profile_subscribe_button", FALSE, parentInverted(HIDE_ACTION_BAR));
    public static final BooleanSetting HIDE_CLIP_BUTTON = new BooleanSetting("revanced_hide_clip_button", FALSE, true, parentInverted(HIDE_ACTION_BAR));
    public static final BooleanSetting HIDE_COMMENTS_BUTTON = new BooleanSetting("revanced_hide_comments_button", FALSE, true, parentInverted(HIDE_ACTION_BAR));
    public static final BooleanSetting HIDE_CONNECT_BUTTON = new BooleanSetting("revanced_hide_connect_button", FALSE, true, parentInverted(HIDE_ACTION_BAR));
    public static final BooleanSetting HIDE_DISLIKE_BUTTON = new BooleanSetting("revanced_hide_dislike_button", FALSE, true, parentInverted(HIDE_ACTION_BAR));
    public static final BooleanSetting HIDE_DOWNLOAD_BUTTON = new BooleanSetting("revanced_hide_download_button", FALSE, true, parentInverted(HIDE_ACTION_BAR));
    public static final BooleanSetting HIDE_HYPE_BUTTON = new BooleanSetting("revanced_hide_hype_button", FALSE, true, parentInverted(HIDE_ACTION_BAR));
    public static final BooleanSetting HIDE_LIKE_BUTTON = new BooleanSetting("revanced_hide_like_button", FALSE, true, parentInverted(HIDE_ACTION_BAR));
    public static final BooleanSetting HIDE_LIKE_DISLIKE_BUTTON = new BooleanSetting("revanced_hide_like_dislike_button", FALSE, true, parentInverted(HIDE_ACTION_BAR));
    public static final BooleanSetting HIDE_MORE_BUTTON = new BooleanSetting("revanced_hide_more_button", FALSE, true, parentInverted(HIDE_ACTION_BAR));
    public static final BooleanSetting HIDE_PLAYLIST_BUTTON = new BooleanSetting("revanced_hide_playlist_button", FALSE, true, parentInverted(HIDE_ACTION_BAR));
    public static final BooleanSetting HIDE_PROMOTE_BUTTON = new BooleanSetting("revanced_hide_promote_button", FALSE, true, parentInverted(HIDE_ACTION_BAR));
    public static final BooleanSetting HIDE_REMIX_BUTTON = new BooleanSetting("revanced_hide_remix_button", FALSE, true, parentInverted(HIDE_ACTION_BAR));
    public static final BooleanSetting HIDE_REWARDS_BUTTON = new BooleanSetting("revanced_hide_rewards_button", FALSE, true, parentInverted(HIDE_ACTION_BAR));
    public static final BooleanSetting HIDE_REPORT_BUTTON = new BooleanSetting("revanced_hide_report_button", FALSE, true, parentInverted(HIDE_ACTION_BAR));
    public static final BooleanSetting HIDE_SHARE_BUTTON = new BooleanSetting("revanced_hide_share_button", FALSE, true, parentInverted(HIDE_ACTION_BAR));
    public static final BooleanSetting HIDE_SHOP_BUTTON = new BooleanSetting("revanced_hide_shop_button", FALSE, true, parentInverted(HIDE_ACTION_BAR));
    public static final BooleanSetting HIDE_STOP_ADS_BUTTON = new BooleanSetting("revanced_hide_stop_ads_button", FALSE, true, parentInverted(HIDE_ACTION_BAR));
    public static final BooleanSetting HIDE_THANKS_BUTTON = new BooleanSetting("revanced_hide_thanks_button", FALSE, true, parentInverted(HIDE_ACTION_BAR));
    private static final BooleanSetting DEPRECATED_RESTORE_OLD_VIDEO_ACTION_BAR =
            new BooleanSetting("revanced_restore_old_video_action_bar", FALSE, false, false);
    public static final EnumSetting<VideoActionBarLayout> VIDEO_ACTION_BAR_LAYOUT = new EnumSetting<>(
            "morphe_video_action_bar_layout", VideoActionBarLayout.DEFAULT, true,
            "morphe_video_action_bar_layout_user_dialog_message");
    public static final BooleanSetting SHOW_FULL_VIDEO_TITLE = new BooleanSetting("morphe_show_full_video_title", FALSE);
    public static final StringSetting INNERTUBE_COLD_CONFIG_DATA = new StringSetting("revanced_innertube_cold_config_data", "", false, false);
    public static final StringSetting INNERTUBE_COLD_HASH_DATA = new StringSetting("revanced_innertube_cold_hash_data", "", false, false);


    // PreferenceScreen: Player - Ambient mode
    public static final BooleanSetting ENHANCED_AMBIENT_MODE = new BooleanSetting(
            "morphe_enhanced_ambient_mode", FALSE, true,
            () -> Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q);
    public static final IntegerSetting ENHANCED_AMBIENT_MODE_STRENGTH = new IntegerSetting(
            "morphe_enhanced_ambient_mode_strength", 100, new SliderConfig(10, 100, 5, "%"),
            parent(ENHANCED_AMBIENT_MODE));
    public static final IntegerSetting ENHANCED_AMBIENT_MODE_SMOOTHING = new IntegerSetting(
            "morphe_enhanced_ambient_mode_smoothing", 0, parent(ENHANCED_AMBIENT_MODE));
    public static final IntegerSetting ENHANCED_AMBIENT_MODE_BLUR = new IntegerSetting(
            "morphe_enhanced_ambient_mode_blur", 0, new SliderConfig(0, 100, 5, "%"),
            parent(ENHANCED_AMBIENT_MODE));
    public static final BooleanSetting ENHANCED_AMBIENT_MODE_READABLE_TEXT = new BooleanSetting(
            "morphe_enhanced_ambient_mode_readable_text", FALSE, parent(ENHANCED_AMBIENT_MODE));
    public static final BooleanSetting ENHANCED_AMBIENT_MODE_DIM_WHILE_SCROLLING = new BooleanSetting(
            "morphe_enhanced_ambient_mode_dim_while_scrolling", TRUE, parent(ENHANCED_AMBIENT_MODE));
    public static final IntegerSetting ENHANCED_AMBIENT_MODE_DIM_DURATION = new IntegerSetting(
            "morphe_enhanced_ambient_mode_dim_duration", 3, new SliderConfig(0, 10, 1, "s"),
            parentsAll(ENHANCED_AMBIENT_MODE, ENHANCED_AMBIENT_MODE_DIM_WHILE_SCROLLING));
    public static final BooleanSetting INTERFACE_AMBIENT_COLORS =
            new BooleanSetting("morphe_interface_ambient_colors", FALSE, true);
    public static final BooleanSetting DISABLE_YOU_TAB_AMBIENT =
            new BooleanSetting("morphe_disable_you_tab_ambient", FALSE, true);
    public static final BooleanSetting DISABLE_CHANNEL_PAGE_AMBIENT =
            new BooleanSetting("morphe_disable_channel_page_ambient", FALSE, true);
    public static final BooleanSetting DISABLE_AMBIENT_MODE = new BooleanSetting(
            "revanced_disable_ambient_mode", FALSE, true, parentInverted(ENHANCED_AMBIENT_MODE));
    public static final BooleanSetting BYPASS_AMBIENT_MODE_RESTRICTIONS = new BooleanSetting(
            "revanced_bypass_ambient_mode_restrictions", FALSE,
            parentsAny(parent(ENHANCED_AMBIENT_MODE), parentInverted(DISABLE_AMBIENT_MODE)));
    public static final BooleanSetting DISABLE_AMBIENT_MODE_IN_FULLSCREEN = new BooleanSetting(
            "revanced_disable_ambient_mode_in_fullscreen", FALSE, true,
            parentsAny(parent(ENHANCED_AMBIENT_MODE), parentInverted(DISABLE_AMBIENT_MODE)));

    // PreferenceScreen: Player - Channel bar
    public static final BooleanSetting HIDE_JOIN_BUTTON = new BooleanSetting("revanced_hide_join_button", TRUE);
    public static final BooleanSetting HIDE_START_TRIAL_BUTTON = new BooleanSetting("revanced_hide_start_trial_button", TRUE);

    // PreferenceScreen: Player - Casting
    public static final BooleanSetting RESTORE_OLD_CAST_BEHAVIOR =
            new BooleanSetting("rvx_restore_old_cast_behavior", FALSE, true);
    public static final BooleanSetting CAST_AD_FREE_CAST_MENU =
            new BooleanSetting("rvx_cast_ad_free_cast_menu", TRUE, true);
    public static final EnumSetting<CastCodecs> CAST_AD_FREE_CODECS =
            new EnumSetting<>("rvx_cast_ad_free_codecs", CastCodecs.VP9, parent(CAST_AD_FREE_CAST_MENU));
    public static final EnumSetting<CastQuality> CAST_AD_FREE_QUALITY =
            new EnumSetting<>("rvx_cast_ad_free_quality", CastQuality.P1080, parent(CAST_AD_FREE_CAST_MENU));

    // PreferenceScreen: Player - Comments
    public static final BooleanSetting HIDE_COMMENTS_CAROUSEL = new BooleanSetting("revanced_hide_comments_carousel", FALSE, "revanced_hide_comments_carousel_user_dialog_message");
    public static final StringSetting HIDE_COMMENTS_CAROUSEL_FILTER_STRINGS = new StringSetting("revanced_hide_comments_carousel_filter_strings", "", true, parent(HIDE_COMMENTS_CAROUSEL));
    public static final BooleanSetting HIDE_COMMENTS_CAROUSEL_FILTER_TYPE = new BooleanSetting(
            "revanced_hide_comments_carousel_filter_type", TRUE, true, parent(HIDE_COMMENTS_CAROUSEL));
    public static final BooleanSetting HIDE_AI_CHAT_SUMMARY = new BooleanSetting("revanced_hide_ai_chat_summary", FALSE);
    public static final BooleanSetting HIDE_AI_COMMENTS_SUMMARY = new BooleanSetting("revanced_hide_ai_comments_summary", FALSE);
    public static final BooleanSetting HIDE_CHANNEL_GUIDELINES = new BooleanSetting("revanced_hide_channel_guidelines", TRUE);
    public static final BooleanSetting HIDE_COMMENTS_BY_MEMBERS = new BooleanSetting("revanced_hide_comments_by_members", FALSE);
    public static final BooleanSetting HIDE_COMMENTS_SECTION = new BooleanSetting("revanced_hide_comments_section", FALSE);
    public static final BooleanSetting HIDE_COMMENTS_SECTION_IN_HOME_FEED = new BooleanSetting("revanced_hide_comments_section_in_home_feed", FALSE);
    public static final BooleanSetting HIDE_COMMENTS_CREATE_A_SHORT_BUTTON = new BooleanSetting("revanced_hide_comments_create_a_short_button", FALSE);
    public static final BooleanSetting HIDE_COMMENTS_EMOJI_AND_TIMESTAMP_BUTTONS = new BooleanSetting("revanced_hide_comments_emoji_and_timestamp_buttons", FALSE);
    public static final BooleanSetting HIDE_COMMENTS_GIF_BUTTON = new BooleanSetting("morphe_hide_comments_gif_button", FALSE);
    public static final BooleanSetting HIDE_COMMENTS_GIFS_AND_IMAGES = new BooleanSetting("morphe_hide_comments_gifs_and_images", FALSE);
    public static final BooleanSetting HIDE_COMMENTS_HIGHLIGHTED_SEARCH_LINKS = new BooleanSetting("revanced_hide_comments_highlighted_search_links", FALSE, true);
    public static final BooleanSetting SEARCH_COMMENTS = new BooleanSetting("morphe_search_comments", FALSE);
    public static final BooleanSetting HIDE_LIVE_CHAT_MESSAGES = new BooleanSetting("revanced_hide_live_chat_messages", FALSE);
    public static final BooleanSetting HIDE_COMMENTS_LIVE_CHAT_SCROLL_TO_BOTTOM_BUTTON = new BooleanSetting("morphe_hide_comments_live_chat_scroll_to_bottom_button", FALSE, true);
    public static final BooleanSetting HIDE_LIVE_CHAT_GIFT_ANIMATION_AND_CARDS = new BooleanSetting("morphe_hide_live_chat_gift_animation_and_cards", FALSE);
    public static final BooleanSetting HIDE_LIVE_CHAT_GIFT_BUTTON = new BooleanSetting("morphe_hide_live_chat_gift_button", FALSE, true);
    public static final BooleanSetting HIDE_PREVIEW_COMMENT = new BooleanSetting("revanced_hide_preview_comment", FALSE);
    public static final BooleanSetting HIDE_PREVIEW_COMMENT_TYPE = new BooleanSetting("revanced_hide_preview_comment_type", FALSE, parent(HIDE_PREVIEW_COMMENT));
    public static final BooleanSetting HIDE_PREVIEW_COMMENT_OLD_METHOD = new BooleanSetting("revanced_hide_preview_comment_old_method", FALSE);
    public static final BooleanSetting HIDE_PREVIEW_COMMENT_NEW_METHOD = new BooleanSetting("revanced_hide_preview_comment_new_method", FALSE);
    public static final BooleanSetting HIDE_COMMENTS_DISLIKE_BUTTON = new BooleanSetting("revanced_hide_comments_dislike_button", FALSE);
    public static final BooleanSetting HIDE_COMMENTS_MENU_BUTTON = new BooleanSetting("revanced_hide_comments_menu_button", FALSE);
    public static final BooleanSetting HIDE_COMMENTS_TRANSLATE_BUTTON = new BooleanSetting("revanced_hide_comments_translate_button", FALSE);
    public static final BooleanSetting HIDE_COMMENTS_ZERO_STATE = new BooleanSetting("revanced_hide_comments_zero_state", FALSE);
    public static final BooleanSetting HIDE_COMMENTS_VISIT_THE_COMMUNITY_SECTION =
            new BooleanSetting("morphe_hide_comments_visit_the_community_section", FALSE);
    public static final BooleanSetting MINIMAL_COMMENTS_BUTTON = new BooleanSetting("revanced_minimal_comments_button", FALSE);
    public static final BooleanSetting HIDE_COMMENTS_THANKS_BUTTON = new BooleanSetting("revanced_hide_comments_thanks_button", FALSE, true);
    public static final BooleanSetting SANITIZE_COMMENTS_CATEGORY_BAR = new BooleanSetting("revanced_sanitize_comments_category_bar", FALSE);

    // PreferenceScreen: Player - Flyout menu
    public static final BooleanSetting CHANGE_PLAYER_FLYOUT_MENU_TOGGLE = new BooleanSetting("revanced_change_player_flyout_menu_toggle", FALSE, true);
    public static final BooleanSetting HIDE_PLAYER_FLYOUT_MENU_ENHANCED_BITRATE = new BooleanSetting("revanced_hide_player_flyout_menu_enhanced_bitrate", FALSE, true);
    public static final BooleanSetting HIDE_PLAYER_FLYOUT_MENU_AUDIO_TRACK = new BooleanSetting("revanced_hide_player_flyout_menu_audio_track", FALSE, new HideAudioFlyoutMenuAvailability());
    public static final BooleanSetting HIDE_PLAYER_FLYOUT_MENU_CAPTIONS = new BooleanSetting("revanced_hide_player_flyout_menu_captions", FALSE);
    public static final BooleanSetting HIDE_PLAYER_FLYOUT_MENU_CAPTIONS_FOOTER = new BooleanSetting("revanced_hide_player_flyout_menu_captions_footer", FALSE, true, parentInverted(HIDE_PLAYER_FLYOUT_MENU_CAPTIONS));
    public static final BooleanSetting HIDE_PLAYER_FLYOUT_MENU_LOCK_SCREEN = new BooleanSetting("revanced_hide_player_flyout_menu_lock_screen", FALSE);
    public static final BooleanSetting HIDE_PLAYER_FLYOUT_ON_THE_GO = new BooleanSetting("morphe_hide_player_flyout_on_the_go", FALSE);
    public static final BooleanSetting HIDE_PLAYER_FLYOUT_MENU_MORE = new BooleanSetting("revanced_hide_player_flyout_menu_more_info", FALSE);
    public static final BooleanSetting HIDE_PLAYER_FLYOUT_MENU_PLAYBACK_SPEED = new BooleanSetting("revanced_hide_player_flyout_menu_playback_speed", FALSE);
    public static final BooleanSetting HIDE_PLAYER_FLYOUT_MENU_QUALITY = new BooleanSetting("revanced_hide_player_flyout_quality", FALSE);
    public static final BooleanSetting HIDE_PLAYER_FLYOUT_MENU_QUALITY_HEADER = new BooleanSetting("revanced_hide_player_flyout_menu_quality_header", FALSE, parentInverted(HIDE_PLAYER_FLYOUT_MENU_QUALITY));
    public static final BooleanSetting HIDE_PLAYER_FLYOUT_MENU_QUALITY_FOOTER = new BooleanSetting("revanced_hide_player_flyout_menu_quality_footer", FALSE, true, parentInverted(HIDE_PLAYER_FLYOUT_MENU_QUALITY));
    public static final BooleanSetting HIDE_PLAYER_FLYOUT_MENU_REPORT = new BooleanSetting("revanced_hide_player_flyout_menu_report", FALSE);
    public static final BooleanSetting HIDE_PLAYER_FLYOUT_MENU_SLEEP_TIMER = new BooleanSetting("revanced_hide_player_flyout_menu_sleep_timer", FALSE);

    public static final BooleanSetting HIDE_PLAYER_FLYOUT_MENU_ADDITIONAL_SETTINGS =
            new BooleanSetting("morphe_hide_player_flyout_additional_settings", FALSE);
    public static final BooleanSetting HIDE_PLAYER_FLYOUT_MENU_AMBIENT = new BooleanSetting("revanced_hide_player_flyout_menu_ambient_mode", FALSE);
    public static final BooleanSetting HIDE_PLAYER_FLYOUT_MENU_HELP = new BooleanSetting("revanced_hide_player_flyout_menu_help", TRUE);
    public static final BooleanSetting HIDE_PLAYER_FLYOUT_MENU_LOOP = new BooleanSetting("revanced_hide_player_flyout_menu_loop_video", FALSE);
    public static final BooleanSetting HIDE_PLAYER_FLYOUT_MENU_PIP = new BooleanSetting("revanced_hide_player_flyout_menu_pip", FALSE, true);
    public static final BooleanSetting HIDE_PLAYER_FLYOUT_MENU_PREMIUM_CONTROLS = new BooleanSetting("revanced_hide_player_flyout_menu_premium_controls", FALSE);
    public static final BooleanSetting HIDE_PLAYER_FLYOUT_MENU_STABLE_VOLUME = new BooleanSetting("revanced_hide_player_flyout_menu_stable_volume", FALSE);
    public static final BooleanSetting HIDE_PLAYER_FLYOUT_MENU_STATS_FOR_NERDS = new BooleanSetting("revanced_hide_player_flyout_menu_stats_for_nerds", FALSE);
    public static final BooleanSetting HIDE_PLAYER_FLYOUT_MENU_WATCH_IN_VR = new BooleanSetting("revanced_hide_player_flyout_menu_watch_in_vr", FALSE);
    public static final BooleanSetting HIDE_PLAYER_FLYOUT_MENU_YT_MUSIC = new BooleanSetting("revanced_hide_player_flyout_menu_listen_with_youtube_music", FALSE);

    // PreferenceScreen: Player - Fullscreen
    public static final BooleanSetting DISABLE_ENGAGEMENT_PANEL = new BooleanSetting("revanced_disable_engagement_panel", FALSE, true);
    public static final EnumSetting<OpenFullscreenMode> OPEN_VIDEOS_FULLSCREEN = new EnumSetting<>("morphe_open_videos_fullscreen", OpenFullscreenMode.DISABLED);
    public static final EnumSetting<FullscreenMode> EXIT_FULLSCREEN = new EnumSetting<>("revanced_exit_fullscreen", FullscreenMode.DISABLED);
    public static final BooleanSetting SHOW_VIDEO_TITLE_SECTION = new BooleanSetting("revanced_show_video_title_section", TRUE, true, parent(DISABLE_ENGAGEMENT_PANEL));
    public static final BooleanSetting HIDE_AUTOPLAY_PREVIEW = new BooleanSetting("revanced_hide_autoplay_preview", FALSE, true);
    public static final BooleanSetting HIDE_LIVE_CHAT_REPLAY_BUTTON = new BooleanSetting("revanced_hide_live_chat_replay_button", FALSE);
    public static final BooleanSetting HIDE_RELATED_VIDEOS_OVERLAY = new BooleanSetting("revanced_hide_related_videos_overlay", FALSE, true);

    public static final BooleanSetting HIDE_QUICK_ACTIONS = new BooleanSetting("revanced_hide_quick_actions", FALSE, true, parentInverted(DISABLE_ENGAGEMENT_PANEL));
    public static final BooleanSetting HIDE_QUICK_ACTIONS_COMMENT_BUTTON = new BooleanSetting("revanced_hide_quick_actions_comment_button", FALSE, parentsAnyInverted(DISABLE_ENGAGEMENT_PANEL, HIDE_QUICK_ACTIONS));
    public static final BooleanSetting HIDE_QUICK_ACTIONS_DISLIKE_BUTTON = new BooleanSetting("revanced_hide_quick_actions_dislike_button", FALSE, parentsAnyInverted(DISABLE_ENGAGEMENT_PANEL, HIDE_QUICK_ACTIONS));
    public static final BooleanSetting HIDE_QUICK_ACTIONS_LIKE_BUTTON = new BooleanSetting("revanced_hide_quick_actions_like_button", FALSE, parentsAnyInverted(DISABLE_ENGAGEMENT_PANEL, HIDE_QUICK_ACTIONS));
    public static final BooleanSetting HIDE_QUICK_ACTIONS_LIVE_CHAT_BUTTON = new BooleanSetting("revanced_hide_quick_actions_live_chat_button", FALSE, parentsAnyInverted(DISABLE_ENGAGEMENT_PANEL, HIDE_QUICK_ACTIONS));
    public static final BooleanSetting HIDE_QUICK_ACTIONS_MORE_BUTTON = new BooleanSetting("revanced_hide_quick_actions_more_button", FALSE, parentsAnyInverted(DISABLE_ENGAGEMENT_PANEL, HIDE_QUICK_ACTIONS));
    public static final BooleanSetting HIDE_QUICK_ACTIONS_OPEN_MIX_PLAYLIST_BUTTON = new BooleanSetting("revanced_hide_quick_actions_open_mix_playlist_button", FALSE, parentsAnyInverted(DISABLE_ENGAGEMENT_PANEL, HIDE_QUICK_ACTIONS));
    public static final BooleanSetting HIDE_QUICK_ACTIONS_OPEN_PLAYLIST_BUTTON = new BooleanSetting("revanced_hide_quick_actions_open_playlist_button", FALSE, parentsAnyInverted(DISABLE_ENGAGEMENT_PANEL, HIDE_QUICK_ACTIONS));
    public static final BooleanSetting HIDE_QUICK_ACTIONS_SAVE_TO_PLAYLIST_BUTTON = new BooleanSetting("revanced_hide_quick_actions_save_to_playlist_button", FALSE, parentsAnyInverted(DISABLE_ENGAGEMENT_PANEL, HIDE_QUICK_ACTIONS));
    public static final BooleanSetting HIDE_QUICK_ACTIONS_SHARE_BUTTON = new BooleanSetting("revanced_hide_quick_actions_share_button", FALSE, parentsAnyInverted(DISABLE_ENGAGEMENT_PANEL, HIDE_QUICK_ACTIONS));
    public static final IntegerSetting QUICK_ACTIONS_BACKGROUND_OPACITY = new IntegerSetting(
            "revanced_quick_actions_background_opacity", 100, true, new SliderConfig(0, 100, 1, "%"),
            parentsAnyInverted(DISABLE_ENGAGEMENT_PANEL, HIDE_QUICK_ACTIONS));
    public static final IntegerSetting QUICK_ACTIONS_TOP_MARGIN = new IntegerSetting("revanced_quick_actions_top_margin", 0,
            true, new SliderConfig(0, 32, 1, "dp"));

    public static final BooleanSetting DISABLE_LANDSCAPE_MODE = new BooleanSetting("revanced_disable_landscape_mode", FALSE, true);
    public static final BooleanSetting ENABLE_COMPACT_CONTROLS_OVERLAY = new BooleanSetting("revanced_enable_compact_controls_overlay", FALSE, true);
    public static final BooleanSetting KEEP_LANDSCAPE_MODE = new BooleanSetting("revanced_keep_landscape_mode", FALSE, true);
    public static final LongSetting KEEP_LANDSCAPE_MODE_TIMEOUT = new LongSetting("revanced_keep_landscape_mode_timeout", 3000L,
            true, new SliderConfig(0, 10_000, 100, "ms"), parent(KEEP_LANDSCAPE_MODE));

    // PreferenceScreen: Player - Haptic feedback
    public static final BooleanSetting DISABLE_HAPTIC_FEEDBACK_CHAPTERS = new BooleanSetting("revanced_disable_haptic_feedback_chapters", FALSE);
    public static final BooleanSetting DISABLE_HAPTIC_FEEDBACK_PRECISE_SEEKING = new BooleanSetting("revanced_disable_haptic_feedback_precise_seeking", FALSE);
    public static final BooleanSetting DISABLE_HAPTIC_FEEDBACK_TAP_AND_HOLD = new BooleanSetting("revanced_disable_haptic_feedback_tap_and_hold", FALSE);
    public static final BooleanSetting DISABLE_HAPTIC_FEEDBACK_SEEK_UNDO = new BooleanSetting("revanced_disable_haptic_feedback_seek_undo", FALSE);
    public static final BooleanSetting DISABLE_HAPTIC_FEEDBACK_ZOOM = new BooleanSetting("revanced_disable_haptic_feedback_zoom", FALSE);

    // PreferenceScreen: Player - Hold gesture
    // The gesture takes over the long press that plays faster, which "Disable speed overlay" hands to slide to seek.
    public static final BooleanSetting HOLD_GESTURE = new BooleanSetting("morphe_hold_gesture", FALSE, true,
            parentInverted(DISABLE_SPEED_OVERLAY));
    private static final Availability HOLD_GESTURE_ON = parentsAll(
            parent(HOLD_GESTURE), parentInverted(DISABLE_SPEED_OVERLAY));
    public static final BooleanSetting HOLD_GESTURE_HAPTIC_FEEDBACK = new BooleanSetting(
            "morphe_hold_gesture_haptic_feedback", TRUE, HOLD_GESTURE_ON);
    public static final BooleanSetting HOLD_GESTURE_SPEED_SWIPE = new BooleanSetting(
            "morphe_hold_gesture_speed_swipe", TRUE, HOLD_GESTURE_ON);
    public static final EnumSetting<SpeedStep> HOLD_GESTURE_SPEED_STEP = new EnumSetting<>(
            "morphe_hold_gesture_speed_step", SpeedStep.STEP_025, HOLD_GESTURE_ON);
    public static final EnumSetting<Sensitivity> HOLD_GESTURE_SPEED_SENSITIVITY = new EnumSetting<>(
            "morphe_hold_gesture_speed_sensitivity", Sensitivity.NORMAL, HOLD_GESTURE_ON);
    public static final FloatSetting HOLD_GESTURE_SPEED_MIN = new FloatSetting(
            "morphe_hold_gesture_speed_min", 0.25f, new SliderConfig(0.1, 8, 0.05, "x"), HOLD_GESTURE_ON);
    public static final FloatSetting HOLD_GESTURE_SPEED_MAX = new FloatSetting(
            "morphe_hold_gesture_speed_max", 4.0f, new SliderConfig(0.1, 8, 0.05, "x"), HOLD_GESTURE_ON);
    public static final BooleanSetting HOLD_GESTURE_LOCK = new BooleanSetting(
            "morphe_hold_gesture_lock", TRUE, HOLD_GESTURE_ON);
    public static final BooleanSetting HOLD_GESTURE_LOCK_BADGE_ALWAYS = new BooleanSetting(
            "morphe_hold_gesture_lock_badge_always", FALSE, HOLD_GESTURE_ON);
    public static final BooleanSetting HOLD_GESTURE_UNLOCK_ON_VIDEO_CHANGE = new BooleanSetting(
            "morphe_hold_gesture_unlock_on_video_change", TRUE, HOLD_GESTURE_ON);
    public static final BooleanSetting HOLD_GESTURE_LAUNCHER = new BooleanSetting(
            "morphe_hold_gesture_launcher", TRUE, HOLD_GESTURE_ON);
    private static final Availability HOLD_GESTURE_LAUNCHER_ON = parentsAll(
            HOLD_GESTURE_ON, parent(HOLD_GESTURE_LAUNCHER));
    public static final IntegerSetting HOLD_GESTURE_LAUNCHER_SLOT_COUNT = new IntegerSetting(
            "morphe_hold_gesture_launcher_slot_count", 4, HOLD_GESTURE_LAUNCHER_ON);
    public static final EnumSetting<LauncherAction> HOLD_GESTURE_LAUNCHER_SLOT_1 = new EnumSetting<>(
            "morphe_hold_gesture_launcher_slot_1", LauncherAction.SCREEN_LOCK, new LauncherSlotAvailability(1));
    public static final EnumSetting<LauncherAction> HOLD_GESTURE_LAUNCHER_SLOT_2 = new EnumSetting<>(
            "morphe_hold_gesture_launcher_slot_2", LauncherAction.LOOP, new LauncherSlotAvailability(2));
    public static final EnumSetting<LauncherAction> HOLD_GESTURE_LAUNCHER_SLOT_3 = new EnumSetting<>(
            "morphe_hold_gesture_launcher_slot_3", LauncherAction.SCREENSHOT, new LauncherSlotAvailability(3));
    public static final EnumSetting<LauncherAction> HOLD_GESTURE_LAUNCHER_SLOT_4 = new EnumSetting<>(
            "morphe_hold_gesture_launcher_slot_4", LauncherAction.WATCH_LATER, new LauncherSlotAvailability(4));
    public static final EnumSetting<LauncherAction> HOLD_GESTURE_LAUNCHER_SLOT_5 = new EnumSetting<>(
            "morphe_hold_gesture_launcher_slot_5", LauncherAction.TIMESTAMP_URL, new LauncherSlotAvailability(5));

    // PreferenceScreen: Player - Miniplayer
    public static final BooleanSetting DISABLE_RESUMING_MINIPLAYER = new BooleanSetting("revanced_disable_resuming_miniplayer", FALSE, true);
    public static final BooleanSetting MINIPLAYER_RESTORE_SESSION = new BooleanSetting(
            "revanced_miniplayer_restore_session", FALSE, true);
    public static final EnumSetting<MiniplayerType> MINIPLAYER_TYPE = new EnumSetting<>("revanced_miniplayer_type",
            IS_21_29_OR_GREATER ? MiniplayerType.MODERN_4 : MiniplayerType.DEFAULT, true);
    public static final BooleanSetting MINIPLAYER_GLASS = new BooleanSetting(
            "revanced_miniplayer_glass", TRUE, true, new MiniplayerPatch.MiniplayerGlassAvailability());
    public static final BooleanSetting MINIPLAYER_DOUBLE_TAP_ACTION = new BooleanSetting("revanced_miniplayer_double_tap_action", TRUE, true, new MiniplayerPatch.MiniplayerAnyModernAvailability());
    public static final BooleanSetting MINIPLAYER_DRAG_AND_DROP = new BooleanSetting("revanced_miniplayer_drag_and_drop", TRUE, true, new MiniplayerPatch.MiniplayerDragAndDropAvailability());
    // in stock 21.39 horizontal drag is always on and the off-screen drag pauses playback,
    // so the defaults reproduce that there. Older versions keep the previous defaults.
    public static final BooleanSetting MINIPLAYER_HORIZONTAL_DRAG = new BooleanSetting("revanced_miniplayer_horizontal_drag", IS_21_39_OR_GREATER ? TRUE : FALSE, true, new MiniplayerPatch.MiniplayerHorizontalDragAvailability());
    public static final BooleanSetting MINIPLAYER_DISABLE_HORIZONTAL_DRAG_PLAYBACK = new BooleanSetting("revanced_miniplayer_disable_horizontal_drag_playback", IS_21_39_OR_GREATER ? TRUE : FALSE, true, new MiniplayerPatch.MiniplayerHorizontalDragPlaybackAvailability());
    public static final BooleanSetting MINIPLAYER_DISABLE_HORIZONTAL_REPOSITION = new BooleanSetting("revanced_miniplayer_disable_horizontal_reposition", FALSE, true, new MiniplayerPatch.MiniplayerHorizontalRepositioningAvailability());
    public static final BooleanSetting MINIPLAYER_SNAP_TO_SIDES = new BooleanSetting(
            "revanced_miniplayer_snap_to_sides", FALSE, true, new MiniplayerPatch.MiniplayerSnapToSidesAvailability());
    public static final BooleanSetting MINIPLAYER_STOP_AUTO_MOVE_ON_SCROLL = new BooleanSetting(
            "revanced_miniplayer_stop_auto_move_on_scroll", FALSE, true,
            new MiniplayerPatch.MiniplayerFloatingAvailability());
    public static final BooleanSetting MINIPLAYER_HIDE_OVERLAY_BUTTONS = new BooleanSetting("revanced_miniplayer_hide_overlay_buttons", FALSE, true, new MiniplayerPatch.MiniplayerHideOverlayButtonsAvailability());
    public static final BooleanSetting MINIPLAYER_HIDE_SUBTEXT = new BooleanSetting("revanced_miniplayer_hide_subtext", FALSE, true, new MiniplayerPatch.MiniplayerHideSubtextsAvailability());
    public static final BooleanSetting MINIPLAYER_HIDE_TITLE = new BooleanSetting("revanced_miniplayer_hide_title", FALSE, true, new MiniplayerPatch.MiniplayerMinimalBar2Availability());
    public static final BooleanSetting MINIPLAYER_HIDE_REWIND_FORWARD = new BooleanSetting("revanced_miniplayer_hide_rewind_forward", TRUE, true, new MiniplayerPatch.MiniplayerHideRewindOrOverlayOpacityAvailability());
    public static final BooleanSetting MINIPLAYER_ROUNDED_CORNERS = new BooleanSetting("revanced_miniplayer_rounded_corners", TRUE, true, new MiniplayerPatch.MiniplayerAnyModernAvailability());
    public static final IntegerSetting MINIPLAYER_WIDTH_DIP = new IntegerSetting("revanced_miniplayer_width_dip", 192,
            true, new SliderConfig(170, 1_000, 1, "dp"), new MiniplayerPatch.MiniplayerAnyModernAvailability());
    public static final IntegerSetting MINIPLAYER_OPACITY = new IntegerSetting("revanced_miniplayer_opacity", 100,
            true, new SliderConfig(0, 100, 1, "%"), new MiniplayerPatch.MiniplayerHideRewindOrOverlayOpacityAvailability());

    // PreferenceScreen: Player - Player buttons
    public static final BooleanSetting HIDE_PLAYER_AUTOPLAY_BUTTON = new BooleanSetting("revanced_hide_player_autoplay_button", TRUE, true);
    public static final BooleanSetting HIDE_PLAYER_CAPTIONS_BUTTON = new BooleanSetting("revanced_hide_player_captions_button", FALSE, true);
    public static final BooleanSetting HIDE_PLAYER_CAST_BUTTON =
            new BooleanSetting("revanced_hide_player_cast_button", !PatchStatus.Casting(), true);
    public static final BooleanSetting HIDE_PLAYER_COLLAPSE_BUTTON = new BooleanSetting("revanced_hide_player_collapse_button", FALSE, true);
    public static final BooleanSetting HIDE_PLAYER_FULLSCREEN_BUTTON = new BooleanSetting("revanced_hide_player_fullscreen_button", FALSE, true);
    public static final BooleanSetting HIDE_PLAYER_PREVIOUS_NEXT_BUTTON = new BooleanSetting("revanced_hide_player_previous_next_button", FALSE, true);
    public static final IntegerSetting CENTER_PLAYBACK_BUTTON_SIZE = new IntegerSetting(
            "morphe_center_playback_button_size", CenterPlaybackButtonPatch.DEFAULT_PERCENT, true,
            new SliderConfig(CenterPlaybackButtonPatch.MIN_PERCENT, CenterPlaybackButtonPatch.MAX_PERCENT, 5, "%"));
    public static final BooleanSetting HIDE_PLAYER_CONTROL_BUTTONS_BACKGROUND = new BooleanSetting("revanced_hide_player_control_buttons_background", FALSE, true);
    private static final int STOCK_CONTROL_BACKGROUND_OPACITY = 30;
    private static final SliderConfig CONTROL_BACKGROUND_OPACITY_RANGE = new SliderConfig(0, 100, 1, "%");
    private static final Availability PLAYER_GLASS_AVAILABLE =
            parentsAll(GLASS_ANDROID_12, parentInverted(HIDE_PLAYER_CONTROL_BUTTONS_BACKGROUND));
    public static final BooleanSetting GLASS_PLAYER_CONTROLS = new BooleanSetting(
            "morphe_glass_player_control_buttons", FALSE, true, PLAYER_GLASS_AVAILABLE);
    private static final Availability PLAYER_GLASS_ENABLED =
            parentsAll(PLAYER_GLASS_AVAILABLE, parent(GLASS_PLAYER_CONTROLS));
    public static final BooleanSetting GLASS_PLAYER_CONTROL_BUTTONS_EDGE = new BooleanSetting(
            "morphe_glass_player_control_buttons_edge", TRUE, true, PLAYER_GLASS_ENABLED);
    public static final StringSetting GLASS_PLAYER_CONTROL_BUTTONS_TINT = new StringSetting(
            "morphe_glass_player_control_buttons_tint", "none", true, PLAYER_GLASS_ENABLED);
    public static final StringSetting GLASS_PLAYER_CONTROL_BUTTONS_TINT_CUSTOM_COLOR = new StringSetting(
            "morphe_glass_player_control_buttons_tint_custom_color", "#3EA6FF", true,
            parentsAll(PLAYER_GLASS_ENABLED, () -> "custom".equals(GLASS_PLAYER_CONTROL_BUTTONS_TINT.get())));
    public static final IntegerSetting GLASS_PLAYER_CONTROL_BUTTONS_TINT_INTENSITY = new IntegerSetting(
            "morphe_glass_player_control_buttons_tint_intensity", 30, true, CONTROL_BACKGROUND_OPACITY_RANGE,
            parentsAll(PLAYER_GLASS_ENABLED, () -> !"none".equals(GLASS_PLAYER_CONTROL_BUTTONS_TINT.get())));

    public static final BooleanSetting TOP_BAR_GLASS = new BooleanSetting(
            "morphe_top_bar_glass", TRUE, true, new GlassMenusAvailability());
    public static final BooleanSetting REFRESH_INDICATOR_GLASS = new BooleanSetting(
            "morphe_refresh_indicator_glass", FALSE, true, GLASS_ANDROID_12);
    public static final BooleanSetting MINIPLAYER_TAB_GLASS = new BooleanSetting(
            "morphe_miniplayer_tab_glass", FALSE, true, GLASS_ANDROID_12);
    public static final BooleanSetting LIQUID_GLASS_TOP_BAR = new BooleanSetting(
            "morphe_liquid_glass_top_bar", TRUE, true, parentsAll(
                    GLASS_ANDROID_12, () -> Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU,
                    parentsAll(LIQUID_GLASS, TOP_BAR_GLASS)));
    public static final BooleanSetting LIQUID_GLASS_REFRESH_INDICATOR = new BooleanSetting(
            "morphe_liquid_glass_refresh_indicator", TRUE, true,
            parentsAll(GLASS_ANDROID_12, parentsAll(LIQUID_GLASS, REFRESH_INDICATOR_GLASS)));
    public static final BooleanSetting LIQUID_GLASS_MINIPLAYER_TAB = new BooleanSetting(
            "morphe_liquid_glass_miniplayer_tab", TRUE, true,
            parentsAll(GLASS_ANDROID_12, parentsAll(LIQUID_GLASS, MINIPLAYER_TAB_GLASS)));
    private static final Availability FROSTED_TOP_BAR = parentsAll(GLASS_ANDROID_12, parent(TOP_BAR_GLASS),
            parentsAny(() -> Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU,
                    parentInverted(LIQUID_GLASS), parentInverted(LIQUID_GLASS_TOP_BAR)));
    public static final IntegerSetting TOP_BAR_GLASS_OPACITY = new IntegerSetting(
            "morphe_top_bar_glass_opacity", 30, true, new SliderConfig(0, 100, 1, "%"), FROSTED_TOP_BAR);
    public static final BooleanSetting TOP_BAR_GLASS_FADE = new BooleanSetting(
            "morphe_top_bar_glass_fade", TRUE, true, FROSTED_TOP_BAR);

    public static final BooleanSetting LIQUID_GLASS_MINIPLAYER = new BooleanSetting(
            "morphe_liquid_glass_miniplayer", TRUE, true,
            parentsAll(parent(LIQUID_GLASS), parent(MINIPLAYER_GLASS),
                    new MiniplayerPatch.MiniplayerGlassAvailability()));
    public static final BooleanSetting LIQUID_GLASS_MENUS = new BooleanSetting(
            "morphe_liquid_glass_menus", TRUE, true,
            parentsAll(GLASS_ANDROID_12, parentsAll(LIQUID_GLASS, GLASS_MENUS)));
    public static final BooleanSetting LIQUID_GLASS_BADGES = new BooleanSetting(
            "morphe_liquid_glass_badges", TRUE, true,
            parentsAll(GLASS_ANDROID_12, parentsAll(LIQUID_GLASS, FEED_GLASS_BADGES)));
    public static final BooleanSetting LIQUID_GLASS_PLAYER_BUTTONS = new BooleanSetting(
            "morphe_liquid_glass_player_buttons", TRUE, true, parentsAll(parent(LIQUID_GLASS), PLAYER_GLASS_ENABLED));
    public static final BooleanSetting LIQUID_GLASS_SNACKBAR = new BooleanSetting(
            "morphe_liquid_glass_snackbar", TRUE, true, parentsAll(GLASS_ANDROID_12, parentInverted(HIDE_SNACK_BAR),
                    parentsAll(LIQUID_GLASS, GLASS_MENUS, GLASS_SNACKBARS)));

    public static final IntegerSetting PLAYER_TRANSPORT_BACKGROUND_OPACITY = new IntegerSetting(
            "morphe_player_transport_background_opacity", STOCK_CONTROL_BACKGROUND_OPACITY, true,
            CONTROL_BACKGROUND_OPACITY_RANGE, parentInverted(HIDE_PLAYER_CONTROL_BUTTONS_BACKGROUND));
    public static final BooleanSetting PLAYER_TOP_BUTTONS_BACKGROUND = new BooleanSetting(
            "morphe_player_top_buttons_background", FALSE, true, parentInverted(HIDE_PLAYER_CONTROL_BUTTONS_BACKGROUND));
    public static final IntegerSetting PLAYER_OTHER_OVERLAY_BACKGROUND_OPACITY = new IntegerSetting(
            "morphe_player_other_overlay_background_opacity", STOCK_CONTROL_BACKGROUND_OPACITY, true,
            CONTROL_BACKGROUND_OPACITY_RANGE, parentInverted(HIDE_PLAYER_CONTROL_BUTTONS_BACKGROUND));
    public static final BooleanSetting HIDE_PLAYER_YOUTUBE_MUSIC_BUTTON = new BooleanSetting("revanced_hide_player_youtube_music_button", FALSE);
    /** Uses the legacy player layout for custom overlay controls on supported versions. */
    public static final BooleanSetting RESTORE_OLD_PLAYER_BUTTONS = new BooleanSetting("morphe_restore_old_player_buttons", FALSE, true);
    public static final EnumSetting<PlayerIcons.Style> PLAYER_ICON_STYLE = new EnumSetting<>(
            "morphe_player_icon_style", PlayerIcons.Style.AUTO, true);

    public static final BooleanSetting ALWAYS_REPEAT = new BooleanSetting("revanced_always_repeat", FALSE);
    public static final BooleanSetting ALWAYS_REPEAT_PAUSE = new BooleanSetting("revanced_always_repeat_pause", FALSE);
    public static final BooleanSetting COPY_VIDEO_TITLE = new BooleanSetting("revanced_copy_video_title", TRUE);
    public static final BooleanSetting COPY_COMMENTS = new BooleanSetting("revanced_copy_comments", TRUE);
    public static final BooleanSetting COPY_SELECT_TEXT = new BooleanSetting("revanced_copy_select_text", TRUE);

    // Media notification controls
    public static final BooleanSetting DISABLE_NOTIFICATION_MEDIA_SEEKBAR = new BooleanSetting("morphe_disable_notification_media_seekbar", FALSE, true);
    public static final BooleanSetting HIDE_NOTIFICATION_MEDIA_PREV_NEXT = new BooleanSetting("morphe_hide_notification_media_prev_next", FALSE, true);
    public static final BooleanSetting SEEK_NOTIFICATION_MEDIA_PREV_NEXT = new BooleanSetting("morphe_seek_notification_media_prev_next", FALSE, true, parentInverted(HIDE_NOTIFICATION_MEDIA_PREV_NEXT));
    public static final IntegerSetting SEEK_NOTIFICATION_MEDIA_REWIND_LENGTH = new IntegerSetting("morphe_seek_notification_media_rewind_length", 10, parent(SEEK_NOTIFICATION_MEDIA_PREV_NEXT));
    public static final IntegerSetting SEEK_NOTIFICATION_MEDIA_FAST_FORWARD_LENGTH = new IntegerSetting("morphe_seek_notification_media_fast_forward_length", 10, parent(SEEK_NOTIFICATION_MEDIA_PREV_NEXT));

    // Feed video actions
    public static final BooleanSetting FEED_LONG_PRESS_MENU = new BooleanSetting("morphe_feed_long_press_menu", FALSE, true);
    public static final BooleanSetting HIDE_PLAYLIST_SHORTS_HASHTAGS =
            new BooleanSetting("morphe_hide_playlist_shorts_hashtags", FALSE, true);
    public static final BooleanSetting SHOW_FULL_FEED_TITLES =
            new BooleanSetting("morphe_show_full_feed_titles", FALSE, true);
    public static final BooleanSetting FEED_WATCH_LATER_BUTTON = new BooleanSetting("morphe_feed_watch_later_button", FALSE, true);
    public static final StringSetting FEED_MENU_BUTTON_DESCRIPTION = new StringSetting("morphe_feed_menu_button_description", "", false, false);
    public static final BooleanSetting MARK_AS_WATCHED_FLYOUT_BUTTON = new BooleanSetting(
            "morphe_mark_as_watched_flyout_button", FALSE, true,
            new app.morphe.extension.youtube.patches.MarkAsWatchedFlyoutButton.SwitchAvailability());

    // Post image download
    public static final BooleanSetting POST_IMAGE_DOWNLOAD = new BooleanSetting("morphe_post_image_download", TRUE);

    public static final BooleanSetting PIP_OVERLAY_BUTTON = new BooleanSetting("morphe_pip_button_overlay", FALSE, new PipButtonPatchAvailability());
    public static final BooleanSetting PIP_FLYOUT_BUTTON = new BooleanSetting("morphe_pip_button_flyout", FALSE, new PipButtonPatchAvailability());
    public static final BooleanSetting OVERLAY_BUTTON_ALWAYS_REPEAT = new BooleanSetting("revanced_overlay_button_always_repeat", FALSE);
    public static final BooleanSetting OVERLAY_BUTTON_COPY_VIDEO_URL = new BooleanSetting("revanced_overlay_button_copy_video_url", FALSE);
    public static final BooleanSetting OVERLAY_BUTTON_COPY_VIDEO_URL_TIMESTAMP = new BooleanSetting("revanced_overlay_button_copy_video_url_timestamp", FALSE);
    public static final BooleanSetting OVERLAY_BUTTON_LOOP_SEGMENT = new BooleanSetting("revanced_overlay_button_loop_segment", FALSE);
    public static final BooleanSetting OVERLAY_BUTTON_LOOP_SEGMENT_SEEKBAR = new BooleanSetting("revanced_overlay_button_loop_segment_seekbar", TRUE);
    public static final IntegerSetting OVERLAY_BUTTON_LOOP_SEGMENT_MARKER_SIZE = new IntegerSetting("revanced_overlay_button_loop_segment_marker_size", 10,
            new SliderConfig(6, 24, 1, "dp"), parent(OVERLAY_BUTTON_LOOP_SEGMENT_SEEKBAR));
    public static final BooleanSetting OVERLAY_BUTTON_MUTE_VOLUME = new BooleanSetting("revanced_overlay_button_mute_volume", FALSE);
    public static final BooleanSetting OVERLAY_BUTTON_EXTERNAL_DOWNLOADER = new BooleanSetting("revanced_overlay_button_external_downloader", FALSE);
    public static final BooleanSetting OVERLAY_BUTTON_EXTERNAL_DOWNLOADER_QUEUE_MANAGER = new BooleanSetting("revanced_overlay_button_external_downloader_queue_manager", FALSE, true,
            "revanced_queue_manager_user_dialog_message", parent(OVERLAY_BUTTON_EXTERNAL_DOWNLOADER));
    public static final BooleanSetting FULLSCREEN_VIDEO_SCALE_BUTTON = new BooleanSetting("morphe_fullscreen_video_scale_button", FALSE, true);
    public static final BooleanSetting FULLSCREEN_VIDEO_SCALE_BUTTON_FULLSCREEN_ONLY = new BooleanSetting("morphe_fullscreen_video_scale_button_fullscreen_only", FALSE, parent(FULLSCREEN_VIDEO_SCALE_BUTTON));
    public static final EnumSetting<VideoScaleMode> FULLSCREEN_VIDEO_SCALE = new EnumSetting<>("morphe_fullscreen_video_scale", VideoScaleMode.DEFAULT);
    public static final EnumSetting<CustomScaleTarget> FULLSCREEN_VIDEO_SCALE_CUSTOM_TARGET = new EnumSetting<>("morphe_fullscreen_video_scale_custom_target", CustomScaleTarget.PERCENT,
            FULLSCREEN_VIDEO_SCALE.availability(VideoScaleMode.CUSTOM));
    private static final Setting.Availability FULLSCREEN_VIDEO_SCALE_PERCENT_AVAILABILITY = parentsAll(
            FULLSCREEN_VIDEO_SCALE.availability(VideoScaleMode.CUSTOM),
            FULLSCREEN_VIDEO_SCALE_CUSTOM_TARGET.availability(CustomScaleTarget.PERCENT));
    public static final IntegerSetting FULLSCREEN_VIDEO_SCALE_WIDTH = new IntegerSetting("morphe_fullscreen_video_scale_width", 0,
            new SliderConfig(0, 100, 1, "%"), FULLSCREEN_VIDEO_SCALE_PERCENT_AVAILABILITY);
    public static final IntegerSetting FULLSCREEN_VIDEO_SCALE_HEIGHT = new IntegerSetting("morphe_fullscreen_video_scale_height", 0,
            new SliderConfig(0, 100, 1, "%"), FULLSCREEN_VIDEO_SCALE_PERCENT_AVAILABILITY);
    // Stretch and Zoom fill the window, so they leave nothing to align.
    public static final EnumSetting<VideoVerticalAlignment> FULLSCREEN_VIDEO_ALIGNMENT = new EnumSetting<>("morphe_fullscreen_video_alignment", VideoVerticalAlignment.CENTER,
            FULLSCREEN_VIDEO_SCALE.availability(VideoScaleMode.DEFAULT, VideoScaleMode.CUSTOM));
    public static final BooleanSetting FULLSCREEN_VIDEO_ALIGNMENT_BUTTON = new BooleanSetting("morphe_fullscreen_video_alignment_button", FALSE, true);

    public static final BooleanSetting OVERLAY_BUTTON_SPEED_DIALOG = new BooleanSetting("revanced_overlay_button_speed_dialog", FALSE);
    public static final BooleanSetting OVERLAY_BUTTON_SPEED_LABEL = new BooleanSetting(
            "revanced_overlay_button_speed_label", FALSE, parent(OVERLAY_BUTTON_SPEED_DIALOG));
    public static final EnumSetting<PlaybackSpeedMenuType> OVERLAY_BUTTON_SPEED_DIALOG_TYPE = new EnumSetting<>("revanced_overlay_button_speed_dialog_type", PlaybackSpeedMenuType.CUSTOM_MODERN, parent(OVERLAY_BUTTON_SPEED_DIALOG));
    public static final BooleanSetting OVERLAY_BUTTON_VIDEO_QUALITY =
            new BooleanSetting("revanced_overlay_button_video_quality", FALSE);
    public static final BooleanSetting OVERLAY_BUTTON_VIDEO_QUALITY_RESOLUTION = new BooleanSetting(
            "revanced_overlay_button_video_quality_resolution", FALSE, parent(OVERLAY_BUTTON_VIDEO_QUALITY));
    public static final BooleanSetting OVERLAY_BUTTON_PLAY_ALL = new BooleanSetting("revanced_overlay_button_play_all", FALSE);
    public static final EnumSetting<PlaylistIdPrefix> OVERLAY_BUTTON_PLAY_ALL_TYPE = new EnumSetting<>("revanced_overlay_button_play_all_type", PlaylistIdPrefix.ALL_CONTENTS_WITH_TIME_DESCENDING, parent(OVERLAY_BUTTON_PLAY_ALL));
    public static final BooleanSetting OVERLAY_BUTTON_WHITELIST = new BooleanSetting("revanced_overlay_button_whitelist", FALSE);
    public static final IntegerSetting OVERLAY_BUTTONS_TOP_MAX_PORTRAIT = new IntegerSetting(
            "revanced_overlay_buttons_top_max_portrait", 3, new SliderConfig(0, 10, 1, ""), new ModernAvailability());
    public static final IntegerSetting OVERLAY_BUTTONS_TOP_MAX_LANDSCAPE = new IntegerSetting(
            "revanced_overlay_buttons_top_max_landscape", 5, new SliderConfig(0, 10, 1, ""), new ModernAvailability());
    public static final IntegerSetting OVERLAY_BUTTONS_MAX_PORTRAIT = new IntegerSetting("revanced_overlay_buttons_max_portrait", 3,
            new SliderConfig(0, 10, 1, ""));
    public static final IntegerSetting OVERLAY_BUTTONS_MAX_LANDSCAPE = new IntegerSetting("revanced_overlay_buttons_max_landscape", 5,
            new SliderConfig(0, 10, 1, ""));
    public static final EnumSetting<IconType> OVERLAY_BUTTONS_ICON_TYPE = new EnumSetting<>("revanced_overlay_buttons_icon_type", IconType.ROUNDED, true);
    public static final EnumSetting<BottomMargin> OVERLAY_BUTTONS_BOTTOM_MARGIN = new EnumSetting<>("revanced_overlay_buttons_margin", BottomMargin.DEFAULT, true, new PlayerControlsPatch.OldPlayerButtonsAvailability());
    public static final BooleanSetting OVERLAY_BUTTONS_WIDER_SPACE = new BooleanSetting("revanced_overlay_buttons_wider_space", FALSE, true);
    public static final StringSetting OVERLAY_BUTTONS_ORDER = new StringSetting("revanced_overlay_buttons_order", "");
    public static final BooleanSetting OVERLAY_BUTTONS_CHANGE_TOP = new BooleanSetting("revanced_overlay_buttons_change_top", TRUE, true, new PlayerControlsPatch.OldPlayerButtonsAvailability());

    public static final StringSetting OVERLAY_BUTTON_WHITELIST_SPONSORBLOCK = new StringSetting("revanced_overlay_button_whitelist_sponsorblock", "", true);
    public static final StringSetting OVERLAY_BUTTON_WHITELIST_PLAYBACK_SPEED = new StringSetting("revanced_overlay_button_whitelist_playback_speed", "", true);

    // PreferenceScreen: Gemini
    public static final BooleanSetting OVERLAY_BUTTON_GEMINI = new BooleanSetting("revanced_overlay_button_gemini_summarize", FALSE);
    public static final BooleanSetting SHORTS_CUSTOM_ACTIONS_GEMINI = new BooleanSetting("revanced_shorts_custom_actions_gemini", FALSE, true);
    public static final BooleanSetting GEMINI_SETTINGS_SEARCH = new BooleanSetting("revanced_settings_search_gemini", TRUE);
    public static final StringSetting GEMINI_API_KEY = new StringSetting("revanced_overlay_button_gemini_summarize_api_key", "", true,
            parentsAny(OVERLAY_BUTTON_GEMINI, SHORTS_CUSTOM_ACTIONS_GEMINI, GEMINI_SETTINGS_SEARCH));
    public static final StringSetting GEMINI_MODELS = new StringSetting("revanced_gemini_models", String.join("\n",
            "gemini-3.8-flash",
            "gemini-3.6-flash",
            "gemini-3.5-flash",
            "gemini-3.5-flash-lite",
            "gemini-3.1-flash-lite",
            "gemini-3-flash-preview",
            "gemini-3.1-pro-preview",
            "gemini-2.5-flash",
            "gemini-2.5-flash-lite",
            "gemini-2.5-pro"
    ), parentsAny(OVERLAY_BUTTON_GEMINI, SHORTS_CUSTOM_ACTIONS_GEMINI, GEMINI_SETTINGS_SEARCH));
    public static final IntegerSetting GEMINI_TRANSCRIBE_SUBTITLES_FONT_SIZE = new IntegerSetting("revanced_gemini_transcribe_subtitles_font_size", 16,
            true, new SliderConfig(8, 48, 1, "sp"), parentsAny(OVERLAY_BUTTON_GEMINI, SHORTS_CUSTOM_ACTIONS_GEMINI));
    public static final BooleanSetting YANDEX_TRANSCRIBE_SUBTITLES = new BooleanSetting("revanced_yandex_transcribe_subtitles", TRUE,
            parentsAny(OVERLAY_BUTTON_GEMINI, SHORTS_CUSTOM_ACTIONS_GEMINI));
    public static final StringSetting YANDEX_TRANSCRIBE_SUBTITLES_LANGUAGE = new StringSetting("revanced_yandex_transcribe_subtitles_language", "app", true,
            parentsAny(OVERLAY_BUTTON_GEMINI, SHORTS_CUSTOM_ACTIONS_GEMINI));
    public static final BooleanSetting GEMINI_GOOGLE_SEARCH = new BooleanSetting("revanced_gemini_google_search", FALSE,
            parentsAny(OVERLAY_BUTTON_GEMINI, SHORTS_CUSTOM_ACTIONS_GEMINI));
    public static final BooleanSetting GEMINI_HIGHLIGHT_WORDS = new BooleanSetting("revanced_gemini_highlight_words", TRUE,
            parentsAny(OVERLAY_BUTTON_GEMINI, SHORTS_CUSTOM_ACTIONS_GEMINI));

    // PreferenceScreen: Player - Seekbar
    public static final BooleanSetting APPEND_TIME_STAMP_INFORMATION = new BooleanSetting("revanced_append_time_stamp_information", TRUE, true);
    public static final BooleanSetting APPEND_TIME_STAMP_INFORMATION_TYPE = new BooleanSetting("revanced_append_time_stamp_information_type", TRUE, parent(APPEND_TIME_STAMP_INFORMATION));
    public static final EnumSetting<PlaybackSpeedMenuType> APPEND_TIME_STAMP_INFORMATION_PLAYBACK_SPEED_MENU_TYPE = new EnumSetting<>("revanced_append_time_stamp_information_playback_speed_menu_type", PlaybackSpeedMenuType.CUSTOM_MODERN, parent(APPEND_TIME_STAMP_INFORMATION));
    public static final BooleanSetting APPEND_TIME_STAMP_INFORMATION_VIDEO_QUALITY_MENU_TYPE = new BooleanSetting("revanced_append_time_stamp_information_video_quality_menu_type", TRUE, parent(APPEND_TIME_STAMP_INFORMATION));

    public static final BooleanSetting REPLACE_TIME_STAMP_ACTION = new BooleanSetting("revanced_replace_time_stamp_action", TRUE, true, parent(APPEND_TIME_STAMP_INFORMATION));
    public static final BooleanSetting DISABLE_SEEKBAR_CHAPTERS = new BooleanSetting("revanced_disable_seekbar_chapters", FALSE, true);
    public static final BooleanSetting ENABLE_CUSTOM_SEEKBAR_COLOR = new BooleanSetting("revanced_enable_custom_seekbar_color", FALSE, true);
    public static final StringSetting CUSTOM_SEEKBAR_COLOR_PRIMARY = new StringSetting("revanced_custom_seekbar_color_primary", "#FF0033", true, parent(ENABLE_CUSTOM_SEEKBAR_COLOR));
    public static final StringSetting CUSTOM_SEEKBAR_COLOR_ACCENT = new StringSetting("revanced_custom_seekbar_color_accent", "#FF2791", true, parent(ENABLE_CUSTOM_SEEKBAR_COLOR));
    public static final StringSetting GRADIENT_SEEKBAR_POSITIONS = new StringSetting("revanced_gradient_seekbar_positions", "0.7, 1.0", parent(ENABLE_CUSTOM_SEEKBAR_COLOR));
    public static final BooleanSetting ENABLE_SEEKBAR_TAPPING = new BooleanSetting("revanced_enable_seekbar_tapping", TRUE);
    public static final BooleanSetting DISABLE_PRECISE_SEEKING_GESTURE =
            new BooleanSetting("revanced_disable_precise_seeking_gesture", FALSE);
    public static final BooleanSetting SMOOTH_SEEKBAR = new BooleanSetting("morphe_smooth_seekbar", FALSE);
    public static final BooleanSetting HIDE_SEEKBAR_CHAPTER_LABEL = new BooleanSetting("revanced_hide_seekbar_chapter_label", FALSE, true);
    public static final BooleanSetting HIDE_CHAPTERS_BUTTON =
            new BooleanSetting("morphe_hide_chapters_button", FALSE, true);
    public static final BooleanSetting HIDE_IN_THIS_VIDEO_BUTTON =
            new BooleanSetting("morphe_hide_in_this_video_button", FALSE, true);
    public static final BooleanSetting HIDE_SEEKBAR = new BooleanSetting("revanced_hide_seekbar", FALSE, true);
    public static final BooleanSetting CUSTOM_SEEKBAR_THUMB =
            new BooleanSetting("morphe_custom_seekbar_thumb", FALSE);
    public static final StringSetting CUSTOM_SEEKBAR_THUMB_FILE =
            new StringSetting("morphe_custom_seekbar_thumb_file", "", parent(CUSTOM_SEEKBAR_THUMB));
    public static final EnumSetting<ThumbScaleType> CUSTOM_SEEKBAR_THUMB_SCALE_TYPE =
            new EnumSetting<>("morphe_custom_seekbar_thumb_scale_type", ThumbScaleType.FIT_SEEKBAR,
                    parent(CUSTOM_SEEKBAR_THUMB));
    public static final BooleanSetting HIDE_SEEKBAR_THUMBNAIL = new BooleanSetting("revanced_hide_seekbar_thumbnail", FALSE, true);
    public static final BooleanSetting FULLSCREEN_LARGE_SEEKBAR = new BooleanSetting("morphe_fullscreen_large_seekbar", FALSE);
    public static final BooleanSetting HIDE_TIME_STAMP = new BooleanSetting("revanced_hide_time_stamp", FALSE, true);
    public static final BooleanSetting THUMBNAIL_PREVIEW = new BooleanSetting("morphe_seekbar_thumbnail_preview", TRUE);
    public static final BooleanSetting HIDE_THUMBNAIL_PREVIEW_BORDER =
            new BooleanSetting("morphe_hide_seekbar_thumbnail_preview_border", FALSE, parent(THUMBNAIL_PREVIEW));

    // PreferenceScreen: Player - Video description
    public static final BooleanSetting DISABLE_ROLLING_NUMBER_ANIMATIONS = new BooleanSetting("revanced_disable_rolling_number_animations", FALSE);
    public static final BooleanSetting HIDE_AI_GENERATED_VIDEO_SUMMARY_SECTION = new BooleanSetting("revanced_hide_ai_generated_video_summary_section", FALSE);
    public static final BooleanSetting HIDE_ASK_SECTION = new BooleanSetting("revanced_hide_ask_section", FALSE);
    public static final BooleanSetting HIDE_ASK_GEMINI_BUTTON = new BooleanSetting("revanced_hide_ask_gemini_button", FALSE);
    public static final BooleanSetting HIDE_ATTRIBUTES_SECTION = new BooleanSetting("revanced_hide_attributes_section", FALSE);
    public static final BooleanSetting HIDE_CHAPTERS_SECTION = new BooleanSetting("revanced_hide_chapters_section", FALSE);
    public static final BooleanSetting HIDE_CORRECTIONS_SECTION = new BooleanSetting("revanced_hide_corrections_section", FALSE);
    public static final BooleanSetting HIDE_COURSE_PROGRESS_SECTION = new BooleanSetting("revanced_hide_course_progress_section", FALSE);
    public static final BooleanSetting HIDE_EXPLORE_SECTION = new BooleanSetting("revanced_hide_explore_section", FALSE);
    public static final BooleanSetting HIDE_EXPLORE_COURSE_SECTION = new BooleanSetting("revanced_hide_explore_course_section", FALSE, parentInverted(HIDE_EXPLORE_SECTION));
    public static final BooleanSetting HIDE_EXPLORE_PODCAST_SECTION = new BooleanSetting("revanced_hide_explore_podcast_section", FALSE);
    public static final BooleanSetting HIDE_HOW_THIS_WAS_MADE_SECTION = new BooleanSetting("revanced_hide_how_this_was_made_section", FALSE);
    public static final BooleanSetting HIDE_HYPE_POINTS_SECTION = new BooleanSetting("revanced_hide_hype_points_section", FALSE);
    public static final BooleanSetting HIDE_INFO_CARDS_SECTION = new BooleanSetting("revanced_hide_info_cards_section", FALSE);
    public static final BooleanSetting HIDE_FEATURED_CHANNELS_SECTION = new BooleanSetting("revanced_hide_featured_channels_section", FALSE, parentInverted(HIDE_INFO_CARDS_SECTION));
    public static final BooleanSetting HIDE_FEATURED_LINKS_SECTION = new BooleanSetting("revanced_hide_featured_links_section", FALSE, parentInverted(HIDE_INFO_CARDS_SECTION));
    public static final BooleanSetting HIDE_FEATURED_PLAYLISTS_SECTION = new BooleanSetting("revanced_hide_featured_playlists_section", FALSE, parentInverted(HIDE_INFO_CARDS_SECTION));
    public static final BooleanSetting HIDE_FEATURED_VIDEOS_SECTION = new BooleanSetting("revanced_hide_featured_videos_section", FALSE, parentInverted(HIDE_INFO_CARDS_SECTION));
    public static final BooleanSetting HIDE_HASHTAG_SECTION = new BooleanSetting("revanced_hide_hashtag_section", FALSE);
    public static final BooleanSetting HIDE_SUBSCRIBE_BUTTON = new BooleanSetting("revanced_hide_subscribe_button", FALSE, parentInverted(HIDE_INFO_CARDS_SECTION));
    public static final BooleanSetting HIDE_KEY_CONCEPTS_SECTION = new BooleanSetting("revanced_hide_key_concepts_section", FALSE);
    public static final BooleanSetting HIDE_SEARCH_INSIDE_THIS_VIDEO_SECTION = new BooleanSetting("revanced_hide_search_inside_this_video_section", FALSE);
    public static final BooleanSetting HIDE_TRANSCRIPT_SECTION = new BooleanSetting("revanced_hide_transcript_section", FALSE);
    public static final BooleanSetting HIDE_VIDEO_DETAILS_SECTION = new BooleanSetting("revanced_hide_video_details_section", FALSE);
    public static final BooleanSetting DISABLE_VIDEO_DESCRIPTION_INTERACTION = new BooleanSetting("revanced_disable_video_description_interaction", FALSE, true);
    public static final BooleanSetting EXPAND_VIDEO_DESCRIPTION = new BooleanSetting("revanced_expand_video_description", FALSE, true);


    // PreferenceScreen: Shorts
    public static final BooleanSetting DISABLE_RESUMING_SHORTS_PLAYER = new BooleanSetting("revanced_disable_resuming_shorts_player", TRUE);
    public static final BooleanSetting DISABLE_SHORTS_BACKGROUND_PLAYBACK = new BooleanSetting("revanced_disable_shorts_background_playback", FALSE);
    public static final BooleanSetting HIDE_SHORTS_FLOATING_BUTTON = new BooleanSetting("revanced_hide_shorts_floating_button", TRUE);
    public static final BooleanSetting HIDE_SHORTS_SHELF = new BooleanSetting("revanced_hide_shorts_shelf", FALSE, true);
    public static final BooleanSetting HIDE_SHORTS_SHELF_CHANNEL = new BooleanSetting("revanced_hide_shorts_shelf_channel", FALSE, parent(HIDE_SHORTS_SHELF));
    public static final BooleanSetting HIDE_SHORTS_SHELF_HOME_RELATED_VIDEOS = new BooleanSetting("revanced_hide_shorts_shelf_home_related_videos", TRUE, parent(HIDE_SHORTS_SHELF));
    public static final BooleanSetting HIDE_SHORTS_SHELF_SEARCH = new BooleanSetting("revanced_hide_shorts_shelf_search", TRUE, parent(HIDE_SHORTS_SHELF));
    public static final BooleanSetting HIDE_SHORTS_SHELF_SUBSCRIPTIONS = new BooleanSetting("revanced_hide_shorts_shelf_subscriptions", TRUE, parent(HIDE_SHORTS_SHELF));
    public static final BooleanSetting HIDE_SHORTS_SHELF_VIDEO_DESCRIPTION = new BooleanSetting("revanced_hide_shorts_shelf_video_description", TRUE, parent(HIDE_SHORTS_SHELF));
    public static final BooleanSetting HIDE_SHORTS_SHELF_HISTORY = new BooleanSetting("revanced_hide_shorts_shelf_history", FALSE, parent(HIDE_SHORTS_SHELF));
    public static final BooleanSetting SHORTS_AUTOPLAY = new BooleanSetting("revanced_shorts_autoplay", FALSE);
    public static final BooleanSetting SHORTS_AUTOPLAY_BACKGROUND = new BooleanSetting("revanced_shorts_autoplay_background", TRUE);
    public static final EnumSetting<ShortsPlayerType> SHORTS_PLAYER_TYPE = new EnumSetting<>("revanced_shorts_player_type", ShortsPlayerType.SHORTS_PLAYER);
    public static final BooleanSetting SKIP_LIVE_SHORTS = new BooleanSetting("morphe_skip_live_shorts", FALSE);
    public static final BooleanSetting ENABLE_SHORTS_INCOGNITO_SCROLLING =
            new BooleanSetting("morphe_enable_shorts_incognito_scrolling", FALSE, true);
    public static final BooleanSetting HIDE_SHORTS_DIMMING =
            new BooleanSetting("revanced_hide_shorts_dimming", FALSE);
    public static final IntegerSetting SHORTS_SEEKBAR_POSITION =
            new IntegerSetting("morphe_shorts_seekbar_position_percent", 0);
    public static final IntegerSetting SHORTS_SEEKBAR_SIDE_MARGIN =
            new IntegerSetting("morphe_shorts_seekbar_side_margin", 0);
    public static final IntegerSetting SHORTS_OVERLAY_OPACITY =
            new IntegerSetting("revanced_shorts_overlay_opacity", 100, true, new SliderConfig(0, 100, 1, "%"));
    public static final BooleanSetting SHORTS_IMMERSIVE_STATUS_BAR =
            new BooleanSetting("revanced_shorts_immersive_status_bar", FALSE, true);
    public static final BooleanSetting SHORTS_AMBIENT_MODE =
            new BooleanSetting("revanced_shorts_ambient_mode", FALSE);
    public static final EnumSetting<ShortsIcons.Style> SHORTS_ICON_STYLE = new EnumSetting<>("morphe_shorts_icon_style", ShortsIcons.Style.AUTO, true);

    // PreferenceScreen: Shorts - Shorts player components
    public static final BooleanSetting HIDE_SHORTS_AUTO_DUBBED_LABEL = new BooleanSetting("revanced_hide_shorts_auto_dubbed_label", FALSE);
    public static final BooleanSetting HIDE_SHORTS_CHANNEL_BAR = new BooleanSetting("revanced_hide_shorts_channel_bar", FALSE);
    public static final BooleanSetting HIDE_SHORTS_COMMENTS_PANEL = new BooleanSetting("revanced_hide_shorts_comments_panel", FALSE);
    public static final BooleanSetting HIDE_SHORTS_INFO_PANEL = new BooleanSetting("revanced_hide_shorts_info_panel", TRUE);
    public static final BooleanSetting HIDE_SHORTS_JOIN_BUTTON = new BooleanSetting("revanced_hide_shorts_join_button", TRUE);
    public static final BooleanSetting HIDE_SHORTS_LENS_BUTTON = new BooleanSetting("revanced_hide_shorts_lens_button", FALSE);
    public static final BooleanSetting HIDE_SHORTS_LIVE_HEADER = new BooleanSetting("revanced_hide_shorts_live_header", FALSE);
    public static final BooleanSetting HIDE_SHORTS_LIVE_PREVIEW = new BooleanSetting("revanced_hide_shorts_live_preview", FALSE);
    public static final BooleanSetting HIDE_SHORTS_PAUSED_HEADER = new BooleanSetting("revanced_hide_shorts_paused_header", FALSE, true);
    public static final BooleanSetting HIDE_SHORTS_SPEED_EDUCATION =
            new BooleanSetting("revanced_hide_shorts_speed_education", FALSE, true);
    public static final BooleanSetting HIDE_SHORTS_PAUSED_OVERLAY_BUTTONS = new BooleanSetting("revanced_hide_shorts_paused_overlay_buttons", FALSE);
    public static final BooleanSetting HIDE_SHORTS_PREVIEW_COMMENT = new BooleanSetting("revanced_hide_shorts_preview_comment", FALSE);
    public static final BooleanSetting HIDE_SHORTS_SHOPPING_BUTTON = new BooleanSetting("revanced_hide_shorts_shopping_button", TRUE);
    public static final BooleanSetting HIDE_SHORTS_SOUND_METADATA_LABEL = new BooleanSetting("revanced_hide_shorts_sound_metadata_label", TRUE);
    public static final BooleanSetting HIDE_SHORTS_STICKERS = new BooleanSetting("revanced_hide_shorts_stickers", TRUE);
    public static final BooleanSetting HIDE_SHORTS_SUBSCRIBE_BUTTON = new BooleanSetting("revanced_hide_shorts_subscribe_button", TRUE);
    public static final BooleanSetting HIDE_SHORTS_TRENDS_BUTTON = new BooleanSetting("revanced_hide_shorts_trends_button", TRUE);
    public static final BooleanSetting HIDE_SHORTS_VIDEO_LINK_LABEL = new BooleanSetting("revanced_hide_shorts_video_link_label", TRUE);
    public static final BooleanSetting HIDE_SHORTS_VIDEO_TITLE = new BooleanSetting("revanced_hide_shorts_video_title", FALSE);

    // PreferenceScreen: Shorts - Shorts player components - Suggested actions
    public static final BooleanSetting HIDE_SHORTS_BUY_SUPER_THANKS_BUTTON = new BooleanSetting("revanced_hide_shorts_buy_super_thanks_button", FALSE);
    public static final BooleanSetting HIDE_SHORTS_GREEN_SCREEN_BUTTON = new BooleanSetting("revanced_hide_shorts_green_screen_button", FALSE);
    public static final BooleanSetting HIDE_SHORTS_LOCATION_BUTTON = new BooleanSetting("revanced_hide_shorts_location_button", FALSE);
    public static final BooleanSetting HIDE_SHORTS_SAVE_MUSIC_BUTTON = new BooleanSetting("revanced_hide_shorts_save_music_button", FALSE);
    public static final BooleanSetting HIDE_SHORTS_SEARCH_SUGGESTIONS_BUTTON = new BooleanSetting("revanced_hide_shorts_search_suggestions_button", FALSE);
    public static final BooleanSetting HIDE_SHORTS_SHOP_BUTTON = new BooleanSetting("revanced_hide_shorts_shop_button", FALSE);
    public static final BooleanSetting HIDE_SHORTS_TAGGED_PRODUCTS = new BooleanSetting("revanced_hide_shorts_tagged_products", FALSE);
    public static final BooleanSetting HIDE_SHORTS_USE_THIS_SOUND_BUTTON = new BooleanSetting("revanced_hide_shorts_use_this_sound_button", FALSE);
    public static final BooleanSetting HIDE_SHORTS_USE_THIS_TEMPLATE_BUTTON = new BooleanSetting("revanced_hide_shorts_use_this_template_button", FALSE);
    public static final BooleanSetting HIDE_SHORTS_NEW_POSTS_BUTTON = new BooleanSetting("revanced_hide_shorts_new_posts_button", FALSE);
    public static final BooleanSetting HIDE_SHORTS_HASHTAG_BUTTON = new BooleanSetting("revanced_hide_shorts_hashtag_button", FALSE);

    // PreferenceScreen: Shorts - Shorts player components - Action buttons
    public static final BooleanSetting HIDE_SHORTS_LIKE_BUTTON = new BooleanSetting("revanced_hide_shorts_like_button", FALSE);
    public static final BooleanSetting HIDE_SHORTS_COMMENTS_BUTTON = new BooleanSetting("revanced_hide_shorts_comments_button", FALSE);
    public static final BooleanSetting HIDE_SHORTS_SAVE_BUTTON = new BooleanSetting("revanced_hide_shorts_save_button", FALSE);
    public static final BooleanSetting HIDE_SHORTS_REMIX_BUTTON = new BooleanSetting("revanced_hide_shorts_remix_button", FALSE);
    public static final BooleanSetting HIDE_SHORTS_SHARE_BUTTON = new BooleanSetting("revanced_hide_shorts_share_button", FALSE);
    public static final BooleanSetting HIDE_SHORTS_SOUND_BUTTON = new BooleanSetting("revanced_hide_shorts_sound_button", FALSE);
    public static final BooleanSetting SHORTS_CLEAR_SCREEN_BUTTON = new BooleanSetting("revanced_shorts_clear_screen_button", FALSE, true);
    public static final BooleanSetting SHORTS_DOWNLOAD_BUTTON = new BooleanSetting("revanced_shorts_download_button", FALSE, true);
    public static final BooleanSetting SHORTS_DESCRIPTION_BUTTON = new BooleanSetting("revanced_shorts_description_button", FALSE, true);
    public static final BooleanSetting SHORTS_QUALITY_BUTTON = new BooleanSetting("revanced_shorts_quality_button", FALSE, true);
    public static final BooleanSetting SHORTS_VIEW_COUNT = new BooleanSetting("revanced_shorts_view_count", TRUE, true);

    // PreferenceScreen: Shorts - Shorts player components - Menu items
    public static final BooleanSetting HIDE_SHORTS_MENU_REPORT = new BooleanSetting("revanced_hide_shorts_menu_report", FALSE);
    public static final BooleanSetting HIDE_SHORTS_MENU_SEND_FEEDBACK = new BooleanSetting("revanced_hide_shorts_menu_send_feedback", FALSE);
    public static final BooleanSetting HIDE_SHORTS_MENU_STATS_FOR_NERDS = new BooleanSetting("revanced_hide_shorts_menu_stats_for_nerds", FALSE);

    // PreferenceScreen: Shorts - Shorts player components - Animation / Feedback
    public static final BooleanSetting DISABLE_SHORTS_LIKE_BUTTON_FOUNTAIN_ANIMATION = new BooleanSetting("revanced_disable_shorts_like_button_fountain_animation", FALSE);
    public static final EnumSetting<AnimationType> ANIMATION_TYPE = new EnumSetting<>("revanced_shorts_double_tap_to_like_animation", AnimationType.ORIGINAL, true);
    public static final BooleanSetting HIDE_SHORTS_PLAY_PAUSE_BUTTON_BACKGROUND = new BooleanSetting("revanced_hide_shorts_play_pause_button_background", FALSE, true);
    public static final IntegerSetting SHORTS_PLAY_PAUSE_BUTTON_BACKGROUND_OPACITY = new IntegerSetting(
            "revanced_shorts_play_pause_button_background_opacity", PlayPauseFeedbackBackground.STOCK_OPACITY,
            true, new SliderConfig(0, 100, PlayPauseFeedbackBackground.OPACITY_STEP, "%"),
            parentInverted(HIDE_SHORTS_PLAY_PAUSE_BUTTON_BACKGROUND));

    // PreferenceScreen: Shorts - Shorts player components - Custom actions
    public static final BooleanSetting SHORTS_CUSTOM_ACTIONS_COPY_VIDEO_URL_TIMESTAMP = new BooleanSetting("revanced_shorts_custom_actions_copy_video_url_timestamp", FALSE, true);
    public static final BooleanSetting SHORTS_CUSTOM_ACTIONS_COPY_VIDEO_URL = new BooleanSetting("revanced_shorts_custom_actions_copy_video_url", FALSE, true);
    public static final BooleanSetting SHORTS_CUSTOM_ACTIONS_EXTERNAL_DOWNLOADER = new BooleanSetting("revanced_shorts_custom_actions_external_downloader", FALSE, true);
    public static final BooleanSetting SHORTS_CUSTOM_ACTIONS_OPEN_VIDEO = new BooleanSetting("revanced_shorts_custom_actions_open_video", FALSE, true);
    public static final BooleanSetting SHORTS_CUSTOM_ACTIONS_SPEED_DIALOG = new BooleanSetting("revanced_shorts_custom_actions_speed_dialog", FALSE, true);
    public static final BooleanSetting SHORTS_CUSTOM_ACTIONS_VOICE_OVER_TRANSLATION = new BooleanSetting("revanced_shorts_custom_actions_voice_over_translation", FALSE, true);
    public static final BooleanSetting SHORTS_CUSTOM_ACTIONS_REPEAT_STATE = new BooleanSetting("revanced_shorts_custom_actions_repeat_state", FALSE, true);

    // PreferenceScreen: Player - Buttons
    public static final BooleanSetting UNLOCK_QUEUE = new BooleanSetting("morphe_unlock_queue", TRUE,
            () -> !LocalQueuePatch.isEnabled());
    public static final BooleanSetting RELOAD_VIDEO = new BooleanSetting("morphe_reload_video", FALSE);
    public static final BooleanSetting VIDEO_DELAY_OVERLAY_BUTTON = new BooleanSetting("morphe_video_delay_button_overlay", FALSE);
    public static final BooleanSetting VIDEO_DELAY_FLYOUT_BUTTON = new BooleanSetting("morphe_video_delay_button_flyout", FALSE);
    public static final BooleanSetting VIDEO_EFFECT_FLYOUT_BUTTON = new BooleanSetting("morphe_video_effect_button_flyout", TRUE);
    public static final BooleanSetting VIDEO_EFFECT_PRELOAD =
            new BooleanSetting("morphe_video_effect_preload", FALSE);
    public static final BooleanSetting VIDEO_EFFECT_REMEMBER =
            new BooleanSetting("morphe_video_effect_remember", TRUE);
    public static final BooleanSetting VIDEO_CODEC_FLYOUT_BUTTON = new BooleanSetting("morphe_video_codec_button_flyout", TRUE);

    // Playlists
    public static final BooleanSetting PLAYLIST_WIDE_DRAG_HANDLES =
            new BooleanSetting("morphe_playlist_wide_drag_handles", TRUE);
    public static final BooleanSetting KEEP_PLAYLIST_PANEL_POSITION =
            new BooleanSetting("morphe_keep_playlist_panel_position", FALSE);
    public static final BooleanSetting PLAYLIST_HIDE_REMOVAL_SNACKBAR =
            new BooleanSetting("morphe_playlist_hide_removal_snackbar", FALSE);
    public static final BooleanSetting PLAYLIST_LONG_PRESS_DRAG =
            new BooleanSetting("morphe_playlist_long_press_drag", FALSE);
    public static final BooleanSetting RESTORE_OLD_PLAYLIST_BUTTON =
            new BooleanSetting("morphe_restore_old_playlist_button", FALSE, true);
    public static final BooleanSetting PLAYLIST_SEARCH =
            new BooleanSetting("morphe_playlist_search", FALSE);
    public static final BooleanSetting SAVE_TO_PLAYLIST_SEARCH =
            new BooleanSetting("morphe_save_to_playlist_search", FALSE);

    public static final BooleanSetting SAVE_TO_WATCH_LATER_BUTTON = new BooleanSetting("morphe_save_to_watch_later_button", FALSE);
    public static final BooleanSetting SWAP_SAVE_AND_QUEUE_ACTIONS = new BooleanSetting("morphe_swap_save_and_queue_actions", TRUE, true, parent(SAVE_TO_WATCH_LATER_BUTTON));
    public static final EnumSetting<PlaybackSpeedMenuType> SHORTS_CUSTOM_ACTIONS_SPEED_DIALOG_TYPE = new EnumSetting<>("revanced_shorts_custom_actions_speed_dialog_type", IS_19_34_OR_GREATER ? PlaybackSpeedMenuType.CUSTOM_MODERN : PlaybackSpeedMenuType.CUSTOM_LEGACY,
            true, IS_19_34_OR_GREATER ? null : "revanced_shorts_custom_actions_speed_dialog_type_user_dialog_message", parent(SHORTS_CUSTOM_ACTIONS_SPEED_DIALOG));

    public static final BooleanSetting ENABLE_SHORTS_CUSTOM_ACTIONS_FLYOUT_MENU = new BooleanSetting("revanced_enable_shorts_custom_actions_flyout_menu", TRUE, true,
            parentsAny(SHORTS_CUSTOM_ACTIONS_COPY_VIDEO_URL, SHORTS_CUSTOM_ACTIONS_COPY_VIDEO_URL_TIMESTAMP, SHORTS_CUSTOM_ACTIONS_EXTERNAL_DOWNLOADER, SHORTS_CUSTOM_ACTIONS_OPEN_VIDEO, SHORTS_CUSTOM_ACTIONS_SPEED_DIALOG, SHORTS_CUSTOM_ACTIONS_GEMINI, SHORTS_CUSTOM_ACTIONS_VOICE_OVER_TRANSLATION, SHORTS_CUSTOM_ACTIONS_REPEAT_STATE));
    public static final BooleanSetting ENABLE_SHORTS_CUSTOM_ACTIONS_TOOLBAR = new BooleanSetting("revanced_enable_shorts_custom_actions_toolbar", TRUE, true,
            parentsAny(SHORTS_CUSTOM_ACTIONS_COPY_VIDEO_URL, SHORTS_CUSTOM_ACTIONS_COPY_VIDEO_URL_TIMESTAMP, SHORTS_CUSTOM_ACTIONS_EXTERNAL_DOWNLOADER, SHORTS_CUSTOM_ACTIONS_OPEN_VIDEO, SHORTS_CUSTOM_ACTIONS_SPEED_DIALOG, SHORTS_CUSTOM_ACTIONS_GEMINI, SHORTS_CUSTOM_ACTIONS_VOICE_OVER_TRANSLATION, SHORTS_CUSTOM_ACTIONS_REPEAT_STATE));

    // Experimental Flags
    public static final BooleanSetting ENABLE_SHORTS_TIME_STAMP = new BooleanSetting("revanced_enable_shorts_time_stamp", FALSE, true);
    public static final BooleanSetting ENABLE_SHORTS_CLEAR_MODE = new BooleanSetting("revanced_enable_shorts_clear_mode", FALSE, true, parent(ENABLE_SHORTS_TIME_STAMP));
    public static final BooleanSetting HIDE_SHORTS_NAVIGATION_BAR = new BooleanSetting("revanced_hide_shorts_navigation_bar", FALSE, true);
    public static final IntegerSetting SHORTS_NAVIGATION_BAR_HEIGHT_PERCENTAGE = new IntegerSetting("revanced_shorts_navigation_bar_height_percentage", 45,
            true, new SliderConfig(0, 100, 1, "%"), parent(HIDE_SHORTS_NAVIGATION_BAR));
    public static final BooleanSetting HIDE_SHORTS_TOOLBAR = new BooleanSetting("revanced_hide_shorts_toolbar", FALSE, true);
    public static final BooleanSetting REPLACE_CHANNEL_HANDLE = new BooleanSetting("revanced_replace_channel_handle", FALSE, true);
    public static final BooleanSetting RESTORE_SHORTS_OLD_PLAYER_LAYOUT = new BooleanSetting("revanced_restore_shorts_old_player_layout", FALSE, true);

    // PreferenceScreen: Swipe controls
    /** @deprecated Replaced by the per-edge swipe zone settings below. */
    @Deprecated
    public static final BooleanSetting SWIPE_BRIGHTNESS = new BooleanSetting("revanced_swipe_brightness", TRUE, true, false);
    /** @deprecated Replaced by the per-edge swipe zone settings below. */
    @Deprecated
    public static final BooleanSetting SWIPE_VOLUME = new BooleanSetting("revanced_swipe_volume", TRUE, true, false);
    /** @deprecated Replaced by the per-edge swipe zone settings below. */
    @Deprecated
    public static final BooleanSetting SWIPE_SPEED = new BooleanSetting("revanced_swipe_speed", TRUE, true, false);
    /** @deprecated Replaced by the per-edge swipe zone settings below. */
    @Deprecated
    public static final BooleanSetting SWIPE_SEEK = new BooleanSetting("revanced_swipe_seek", TRUE, true, false);
    /** @deprecated Replaced by the per-edge swipe settings below. */
    @Deprecated
    public static final BooleanSetting SWIPE_SWITCH_SPEED_AND_SEEK = new BooleanSetting("revanced_swipe_switch_speed_and_seek", FALSE, true, false);

    /** Assigns brightness, volume, speed, seek, or no action to the left edge. */
    public static final EnumSetting<SwipeZoneAction> SWIPE_LEFT_ZONE = new EnumSetting<>(
            "revanced_swipe_left_zone", SwipeZoneAction.BRIGHTNESS, true);
    /** Assigns brightness, volume, speed, seek, or no action to the right edge. */
    public static final EnumSetting<SwipeZoneAction> SWIPE_RIGHT_ZONE = new EnumSetting<>(
            "revanced_swipe_right_zone", SwipeZoneAction.VOLUME, true);
    /** Assigns brightness, volume, speed, seek, or no action to the top edge. */
    public static final EnumSetting<SwipeZoneAction> SWIPE_TOP_ZONE = new EnumSetting<>(
            "revanced_swipe_top_zone", SwipeZoneAction.SEEK, true);
    /** Assigns brightness, volume, speed, seek, or no action to the bottom edge. */
    public static final EnumSetting<SwipeZoneAction> SWIPE_BOTTOM_ZONE = new EnumSetting<>(
            "revanced_swipe_bottom_zone", SwipeZoneAction.SPEED, true);

    /** Assigns brightness, volume, speed, seek, or no action to the top edge of a Short. */
    public static final EnumSetting<SwipeZoneAction> SWIPE_SHORTS_TOP_ZONE = new EnumSetting<>(
            "revanced_swipe_shorts_top_zone", SwipeZoneAction.OFF, true);
    /** Assigns brightness, volume, speed, seek, or no action to the bottom edge of a Short. */
    public static final EnumSetting<SwipeZoneAction> SWIPE_SHORTS_BOTTOM_ZONE = new EnumSetting<>(
            "revanced_swipe_shorts_bottom_zone", SwipeZoneAction.OFF, true);

    public static final BooleanSetting SWIPE_PORTRAIT = new BooleanSetting("revanced_swipe_portrait", FALSE, true,
            new PlayerSwipeZonesAvailability());

    public static final LongSetting SWIPE_DELAY = new LongSetting("revanced_swipe_delay", 50L,
            true, new SliderConfig(0, 1_000, 10, "ms"), new AnySwipeZoneAvailability());

    public static final BooleanSetting SWIPE_LOWEST_VALUE_ENABLE_AUTO_BRIGHTNESS = new BooleanSetting("revanced_swipe_lowest_value_enable_auto_brightness", TRUE, true,
            new SwipeActionAvailability(SwipeZoneAction.BRIGHTNESS));
    public static final BooleanSetting SWIPE_PRESS_TO_ENGAGE = new BooleanSetting("revanced_swipe_press_to_engage", FALSE, true,
            new AnySwipeZoneAvailability());
    public static final BooleanSetting SWIPE_HAPTIC_FEEDBACK = new BooleanSetting("revanced_swipe_haptic_feedback", TRUE, true,
            new AnySwipeZoneAvailability());
    public static final BooleanSetting SWIPE_SAVE_AND_RESTORE_BRIGHTNESS = new BooleanSetting("revanced_swipe_save_and_restore_brightness", TRUE, true,
            new SwipeActionAvailability(SwipeZoneAction.BRIGHTNESS));
    public static final BooleanSetting SWIPE_LOCK_MODE = new BooleanSetting("revanced_swipe_gestures_lock_mode", FALSE, true,
            new PlayerSwipeZonesAvailability());
    public static final IntegerSetting SWIPE_MAGNITUDE_THRESHOLD = new IntegerSetting("revanced_swipe_threshold", 30,
            true, new SliderConfig(0, 100, 1, "px"),
            new AnySwipeZoneAvailability());
    public static final EnumSetting<SwipeOverlayStyle> SWIPE_OVERLAY_STYLE = new EnumSetting<>(
            "revanced_swipe_overlay_style", SwipeOverlayStyle.HORIZONTAL, true, new AnySwipeZoneAvailability());
    public static final EnumSetting<SwipeOverlayStyle> SWIPE_SIDE_OVERLAY_STYLE = new EnumSetting<>(
            "revanced_swipe_side_overlay_style", SwipeOverlayStyle.FOLLOW_DEFAULT, true,
            new SideSwipeZonesAvailability());
    public static final EnumSetting<SwipeOverlayStyle> SWIPE_TOP_BOTTOM_OVERLAY_STYLE = new EnumSetting<>(
            "revanced_swipe_top_bottom_overlay_style", SwipeOverlayStyle.FOLLOW_DEFAULT, true,
            new HorizontalSwipeZonesAvailability());
    public static final StringSetting SWIPE_OVERLAY_BACKGROUND_COLOR = new StringSetting(
            "revanced_swipe_overlay_background_color", "#000000", true, new AnySwipeZoneAvailability());
    public static final StringSetting SWIPE_OVERLAY_FOREGROUND_COLOR = new StringSetting(
            "revanced_swipe_overlay_foreground_color", "#FFFFFF", true, new AnySwipeZoneAvailability());
    public static final StringSetting SWIPE_OVERLAY_BRIGHTNESS_COLOR = new StringSetting(
            "revanced_swipe_overlay_progress_brightness_color", "#BFFFFFFF", true,
            new SwipeOverlayProgressColorAvailability(SwipeZoneAction.BRIGHTNESS));
    public static final StringSetting SWIPE_OVERLAY_VOLUME_COLOR = new StringSetting(
            "revanced_swipe_overlay_progress_volume_color", "#BFFFFFFF", true,
            new SwipeOverlayProgressColorAvailability(SwipeZoneAction.VOLUME));
    public static final StringSetting SWIPE_OVERLAY_SPEED_COLOR = new StringSetting(
            "revanced_swipe_overlay_progress_speed_color", "#FFFFFF", true,
            new SwipeOverlayProgressColorAvailability(SwipeZoneAction.SPEED));
    public static final StringSetting SWIPE_OVERLAY_SEEK_COLOR = new StringSetting(
            "revanced_swipe_overlay_progress_seek_color", "#FFFFFF", true,
            new SwipeOverlayProgressColorAvailability(SwipeZoneAction.SEEK));
    public static final IntegerSetting SWIPE_OVERLAY_OPACITY = new IntegerSetting("revanced_swipe_overlay_background_opacity", 60,
            true, new SliderConfig(0, 100, 1, "%"),
            new AnySwipeZoneAvailability());
    public static final IntegerSetting SWIPE_VERTICAL_ZONE = new IntegerSetting("revanced_swipe_vertical_zone", 20,
            true, new SliderConfig(0, 50, 1, "%"),
            new SideSwipeZonesAvailability());
    public static final IntegerSetting SWIPE_HORIZONTAL_ZONE = new IntegerSetting("revanced_swipe_horizontal_zone", 20,
            true, new SliderConfig(0, 50, 1, "%"),
            new PlayerHorizontalSwipeZonesAvailability());
    public static final IntegerSetting SWIPE_SHORTS_HORIZONTAL_ZONE = new IntegerSetting("revanced_swipe_shorts_horizontal_zone", 20,
            true, new SliderConfig(0, 50, 1, "%"),
            new ShortsHorizontalSwipeZonesAvailability());
    public static final IntegerSetting SWIPE_OVERLAY_TEXT_SIZE = new IntegerSetting("revanced_swipe_text_overlay_size", 14,
            true, new SliderConfig(1, 30, 1, "sp"),
            new AnySwipeZoneAvailability());
    public static final LongSetting SWIPE_OVERLAY_TIMEOUT = new LongSetting("revanced_swipe_overlay_timeout", 500L,
            true, new SliderConfig(0, 5_000, 100, "ms"),
            new AnySwipeZoneAvailability());
    public static final IntegerSetting SWIPE_VOLUMES_SENSITIVITY = new IntegerSetting("revanced_swipe_volumes_sensitivity", 1,
            true, new SliderConfig(1, 1_000, 1, ""), new SwipeActionAvailability(SwipeZoneAction.VOLUME));
    public static final FloatSetting SWIPE_BRIGHTNESS_VALUE = new FloatSetting("revanced_swipe_brightness_value", -1f);

    public static final BooleanSetting VOLUME_BOOST = new BooleanSetting("morphe_volume_boost", FALSE, new SwipeActionAvailability(SwipeZoneAction.VOLUME));
    public static final IntegerSetting SWIPE_VOLUME_DISTANCE = new IntegerSetting("revanced_swipe_volume_distance", 100,
            true, new SliderConfig(1, 1_000, 1, "px"), new SwipeActionAvailability(SwipeZoneAction.VOLUME));
    public static final IntegerSetting SWIPE_BRIGHTNESS_DISTANCE = new IntegerSetting("revanced_swipe_brightness_distance", 100,
            true, new SliderConfig(1, 1_000, 1, "px"), new SwipeActionAvailability(SwipeZoneAction.BRIGHTNESS));
    public static final IntegerSetting SWIPE_SPEED_DISTANCE = new IntegerSetting("revanced_swipe_speed_distance", 100,
            true, new SliderConfig(1, 1_000, 1, "px"), new SwipeActionAvailability(SwipeZoneAction.SPEED));
    public static final IntegerSetting SWIPE_SEEK_DISTANCE = new IntegerSetting("revanced_swipe_seek_distance", 100,
            true, new SliderConfig(1, 1_000, 1, "px"), new SwipeActionAvailability(SwipeZoneAction.SEEK));

    public static final BooleanSetting ENABLE_SWIPE_TO_SWITCH_VIDEO = new BooleanSetting("revanced_enable_swipe_to_switch_video", FALSE, true);
    /**
     * @noinspection DeprecatedIsStillUsed
     */
    @Deprecated // Patch is obsolete and no longer works with 19.09+
    public static final BooleanSetting DISABLE_HDR_AUTO_BRIGHTNESS = new BooleanSetting("revanced_disable_hdr_auto_brightness", TRUE, true,
            new SwipeActionAvailability(SwipeZoneAction.BRIGHTNESS));
    public static final BooleanSetting DISABLE_SWIPE_TO_ENTER_FULLSCREEN_MODE_BELOW_THE_PLAYER = new BooleanSetting("revanced_disable_swipe_to_enter_fullscreen_mode_below_the_player", FALSE, true);
    public static final BooleanSetting DISABLE_SWIPE_TO_ENTER_FULLSCREEN_MODE_IN_THE_PLAYER = new BooleanSetting("revanced_disable_swipe_to_enter_fullscreen_mode_in_the_player", FALSE, true);
    public static final BooleanSetting DISABLE_SWIPE_TO_EXIT_FULLSCREEN_MODE = new BooleanSetting("revanced_disable_swipe_to_exit_fullscreen_mode", FALSE, true);
    public static final BooleanSetting DISABLE_FULLSCREEN_ZOOM_GESTURE = new BooleanSetting("revanced_disable_fullscreen_zoom_gesture", FALSE, true);
    public static final BooleanSetting FIX_SWIPE_TAP_AND_HOLD_SPEED = new BooleanSetting("revanced_fix_swipe_tap_and_hold_speed", FALSE, true,
            new SideSwipeZonesAvailability());


    // PreferenceScreen: Video - Codec
    public static final BooleanSetting DISABLE_HDR_VIDEO = new BooleanSetting("revanced_disable_hdr_video", FALSE, true);
    public static final BooleanSetting FORCE_HDR_VIDEO = new BooleanSetting("revanced_force_hdr_video", FALSE, true,
            "revanced_force_hdr_video_user_dialog_message", parentInverted(DISABLE_HDR_VIDEO));
    public static final BooleanSetting DISABLE_VP9_CODEC = new BooleanSetting("revanced_disable_vp9_codec", FALSE, true);

    // PreferenceScreen: Video - Playback speed
    public static final FloatSetting DEFAULT_PLAYBACK_SPEED = new FloatSetting("revanced_default_playback_speed", -2.0f);
    public static final BooleanSetting KEEP_PLAYBACK_SPEED_ON_LIVE_STREAMS = new BooleanSetting("revanced_keep_playback_speed_on_live_streams", FALSE);
    public static final FloatSetting DEFAULT_PLAYBACK_AUDIO_PITCH = new FloatSetting("revanced_default_playback_audio_pitch", -2.0f);
    public static final BooleanSetting REMEMBER_PLAYBACK_SPEED_LAST_SELECTED = new BooleanSetting("revanced_remember_playback_speed_last_selected", TRUE);
    public static final BooleanSetting REMEMBER_PLAYBACK_SPEED_LAST_SELECTED_TOAST = new BooleanSetting("revanced_remember_playback_speed_last_selected_toast", TRUE, parent(REMEMBER_PLAYBACK_SPEED_LAST_SELECTED));
    public static final FloatSetting DEFAULT_PLAYBACK_SPEED_SHORTS = new FloatSetting("revanced_default_playback_speed_shorts", -2.0f);
    public static final BooleanSetting REMEMBER_PLAYBACK_SPEED_SHORTS_LAST_SELECTED = new BooleanSetting("revanced_remember_playback_speed_shorts_last_selected", TRUE);
    public static final BooleanSetting REMEMBER_PLAYBACK_SPEED_SHORTS_LAST_SELECTED_TOAST = new BooleanSetting("revanced_remember_playback_speed_shorts_last_selected_toast", TRUE, parent(REMEMBER_PLAYBACK_SPEED_SHORTS_LAST_SELECTED));
    public static final BooleanSetting ENABLE_CUSTOM_PLAYBACK_SPEED = new BooleanSetting("revanced_enable_custom_playback_speed", TRUE, true);
    public static final BooleanSetting ENABLE_PLAYBACK_AUDIO_PITCH = new BooleanSetting("revanced_enable_playback_audio_pitch_controls", FALSE, parent(ENABLE_CUSTOM_PLAYBACK_SPEED));
    public static final BooleanSetting PLAYBACK_AUDIO_TIME_STRETCHING = new BooleanSetting("revanced_playback_audio_time_stretching", TRUE, parentsAll(ENABLE_CUSTOM_PLAYBACK_SPEED, ENABLE_PLAYBACK_AUDIO_PITCH));
    public static final EnumSetting<PlaybackSpeedMenuType> CUSTOM_PLAYBACK_SPEED_MENU_TYPE = new EnumSetting<>("revanced_custom_playback_speed_menu_type", PlaybackSpeedMenuType.CUSTOM_MODERN, parent(ENABLE_CUSTOM_PLAYBACK_SPEED));
    public static final StringSetting CUSTOM_PLAYBACK_SPEEDS = new StringSetting("revanced_custom_playback_speeds", "0.25\n0.5\n0.75\n1.0\n1.25\n1.5\n1.75\n2.0\n2.25\n2.5", true, parent(ENABLE_CUSTOM_PLAYBACK_SPEED));
    public static final StringSetting CUSTOM_PLAYBACK_AUDIO_PITCHES = new StringSetting("revanced_custom_playback_audio_pitches", "", true, parent(ENABLE_PLAYBACK_AUDIO_PITCH));

    // PreferenceScreen: Video - Video quality
    public static final IntegerSetting DEFAULT_VIDEO_QUALITY_MOBILE = new IntegerSetting("revanced_default_video_quality_mobile", -2);
    public static final IntegerSetting DEFAULT_VIDEO_QUALITY_WIFI = new IntegerSetting("revanced_default_video_quality_wifi", -2);
    public static final BooleanSetting REMEMBER_VIDEO_QUALITY_LAST_SELECTED = new BooleanSetting("revanced_remember_video_quality_last_selected", TRUE);
    public static final BooleanSetting REMEMBER_VIDEO_QUALITY_LAST_SELECTED_TOAST = new BooleanSetting("revanced_remember_video_quality_last_selected_toast", TRUE, parent(REMEMBER_VIDEO_QUALITY_LAST_SELECTED));
    public static final IntegerSetting DEFAULT_VIDEO_QUALITY_MOBILE_SHORTS = new IntegerSetting("revanced_default_video_quality_mobile_shorts", -2, true);
    public static final IntegerSetting DEFAULT_VIDEO_QUALITY_WIFI_SHORTS = new IntegerSetting("revanced_default_video_quality_wifi_shorts", -2, true);
    public static final BooleanSetting REMEMBER_VIDEO_QUALITY_SHORTS_LAST_SELECTED = new BooleanSetting("revanced_remember_video_quality_shorts_last_selected", TRUE);
    public static final BooleanSetting REMEMBER_VIDEO_QUALITY_SHORTS_LAST_SELECTED_TOAST = new BooleanSetting("revanced_remember_video_quality_shorts_last_selected_toast", TRUE, parent(REMEMBER_VIDEO_QUALITY_SHORTS_LAST_SELECTED));
    public static final BooleanSetting REMEMBER_LIVESTREAM_POSITION = new BooleanSetting("morphe_remember_livestream_position", FALSE, "morphe_remember_livestream_position_user_dialog_message");
    public static final StringSetting REMEMBER_LIVESTREAM_POSITION_TIMES = new StringSetting("morphe_remember_livestream_position_times", "", false, false);
    public static final BooleanSetting RESTORE_CAST_PLAY_QUEUE =
            new BooleanSetting("morphe_restore_cast_play_queue", FALSE);
    public static final IntegerSetting VIDEO_DELAY =
            new IntegerSetting("morphe_video_delay", 0, new SliderConfig(-5000, 5000, 25, "ms"));
    public static final BooleanSetting VIDEO_DELAY_BLUETOOTH_ONLY = new BooleanSetting("morphe_video_delay_bluetooth_only", TRUE);
    public static final BooleanSetting ADVANCED_VIDEO_QUALITY_MENU = new BooleanSetting("revanced_advanced_video_quality_menu", TRUE, true);
    public static final BooleanSetting ADVANCED_VIDEO_QUALITY_MENU_TYPE = new BooleanSetting("revanced_advanced_video_quality_menu_type", TRUE, true, parent(ADVANCED_VIDEO_QUALITY_MENU));
    public static final BooleanSetting SPOOF_DEVICE_DIMENSIONS = new BooleanSetting("revanced_spoof_device_dimensions", FALSE, true);

    public static final BooleanSetting DISABLE_DEFAULT_PLAYBACK_SPEED_MUSIC = new BooleanSetting("revanced_disable_default_playback_speed_music", TRUE, true);
    public static final BooleanSetting DISABLE_DEFAULT_PLAYBACK_SPEED_MUSIC_TYPE = new BooleanSetting("revanced_disable_default_playback_speed_music_type", FALSE, true, parent(DISABLE_DEFAULT_PLAYBACK_SPEED_MUSIC));

    // PreferenceScreen: Miscellaneous
    public static final BooleanSetting BACK_BUTTON_ALWAYS_EXITS_FEED = new BooleanSetting("revanced_back_button_always_exits_feed", TRUE, true);
    public static final BooleanSetting DISABLE_SCROLLING_SPEED = new BooleanSetting("morphe_disable_scrolling_speed_limit", TRUE, true);
    public static final BooleanSetting MEDIA_NOTIFICATION_ONLY_IN_BACKGROUND = new BooleanSetting(
            "morphe_media_notification_only_in_background", FALSE, false, new Setting.Availability() {
                @Override
                public boolean isAvailable() {
                    return FixMediaSessionStopPatch.supportsBackgroundOnly();
                }

                @Override
                public boolean isVisible() {
                    return isAvailable();
                }
            });
    public static final EnumSetting<AutoPauseOnLockMode> AUTO_PAUSE_ON_LOCK = new EnumSetting<>("morphe_auto_pause_on_screen_lock", AutoPauseOnLockMode.OFF);
    public static final BooleanSetting BYPASS_URL_REDIRECTS = new BooleanSetting("revanced_bypass_url_redirects", TRUE);
    public static final BooleanSetting OPEN_LINKS_EXTERNALLY = new BooleanSetting("revanced_open_links_externally", TRUE, true);
    public static final BooleanSetting ENABLE_WATCH_NEXT_PROCESSING_DELAY = new BooleanSetting("revanced_enable_watch_next_processing_delay", FALSE,
            "revanced_enable_watch_next_processing_delay_user_dialog_message");
    public static final IntegerSetting WATCH_NEXT_PROCESSING_DELAY = new IntegerSetting("revanced_watch_next_processing_delay", 10000,
            new SliderConfig(0, 60_000, 1_000, "ms"), parent(ENABLE_WATCH_NEXT_PROCESSING_DELAY));

    // Experimental Flags
    public static final BooleanSetting CHANGE_SHARE_SHEET = new BooleanSetting("revanced_change_share_sheet", FALSE, true);

    /**
     * @noinspection DeprecatedIsStillUsed
     */
    @Deprecated
    public static final LongSetting DOUBLE_BACK_TO_CLOSE_TIMEOUT = new LongSetting("revanced_double_back_to_close_timeout", 2000L);

    // PreferenceScreen: Miscellaneous - Watch history

    // PreferenceScreen: Miscellaneous - Spoof streaming data

    // PreferenceScreen: Return YouTube Dislike
    public static final BooleanSetting RYD_ENABLED = new BooleanSetting("ryd_enabled", TRUE);
    public static final StringSetting RYD_USER_ID = new StringSetting("ryd_user_id", "");
    public static final BooleanSetting RYD_DISLIKE_PERCENTAGE = new BooleanSetting("ryd_dislike_percentage", FALSE, parent(RYD_ENABLED));
    public static final BooleanSetting RYD_COMPACT_LAYOUT = new BooleanSetting("ryd_compact_layout", FALSE, parent(RYD_ENABLED));
    public static final BooleanSetting RYD_MORPHE_DISLIKE_PILL = new BooleanSetting(
            "ryd_morphe_dislike_pill", FALSE, true, parent(RYD_ENABLED));
    public static final BooleanSetting RYD_ESTIMATED_LIKE = new BooleanSetting("ryd_estimated_like", TRUE, true, parent(RYD_ENABLED));
    public static final BooleanSetting RYD_TOAST_ON_CONNECTION_ERROR = new BooleanSetting("ryd_toast_on_connection_error", TRUE, parent(RYD_ENABLED));
    public static final BooleanSetting RYD_FEED_LIKE_COUNT = new BooleanSetting("morphe_ryd_feed_like_count", FALSE, true, parent(RYD_ENABLED));
    public static final BooleanSetting RYD_FEED_LIKE_RATIO = new BooleanSetting("morphe_ryd_feed_like_ratio", FALSE, true, parent(RYD_ENABLED));
    public static final EnumSetting<FeedCountsPosition> RYD_FEED_COUNTS_POSITION = new EnumSetting<>(
            "morphe_ryd_feed_counts_position", FeedCountsPosition.ABOVE_DURATION, true, parent(RYD_ENABLED));


    // PreferenceScreen: Voice Over Translation - Yandex
    public static final BooleanSetting VOT_ENABLED = new BooleanSetting("vot_enabled", FALSE);
    public static final StringSetting VOT_SOURCE_LANGUAGE = new StringSetting("vot_source_language", "auto", parent(VOT_ENABLED));
    public static final StringSetting VOT_TARGET_LANGUAGE = new StringSetting("vot_target_language", "ru", parent(VOT_ENABLED));
    public static final BooleanSetting VOT_AUTO_TRANSLATE = new BooleanSetting("vot_auto_translate", FALSE, parent(VOT_ENABLED));
    public static final BooleanSetting VOT_PAUSE_VIDEO_WHILE_PREPARING_TRANSLATION = new BooleanSetting("vot_pause_video_while_preparing_translation", FALSE, parent(VOT_ENABLED));
    public static final IntegerSetting VOT_TRANSLATION_VOLUME = new IntegerSetting("vot_translation_volume", 100,
            new SliderConfig(0, 100, 1, "%"), parent(VOT_ENABLED));
    public static final IntegerSetting VOT_ORIGINAL_AUDIO_VOLUME = new IntegerSetting("vot_original_audio_volume", 20,
            new SliderConfig(0, 100, 1, "%"), parent(VOT_ENABLED));
    public static final BooleanSetting VOT_USE_LIVE_VOICES = new BooleanSetting("vot_use_live_voices", TRUE, parent(VOT_ENABLED));
    public static final StringSetting VOT_PROXY_URL = new StringSetting("vot_proxy_url", "vot-worker.eu.cc", parent(VOT_ENABLED));
    public static final BooleanSetting VOT_AUDIO_PROXY_ENABLED = new BooleanSetting("vot_audio_proxy_enabled", FALSE, parent(VOT_ENABLED));
    public static final StringSetting VOT_OAUTH_TOKEN = new StringSetting("vot_oauth_token", "", parent(VOT_ENABLED));
    public static final StringSetting VOT_OAUTH_DISPLAY_NAME = new StringSetting("vot_oauth_display_name", "", false, parent(VOT_ENABLED));
    public static final LongSetting VOT_OAUTH_TOKEN_EXPIRES_AT = new LongSetting("vot_oauth_token_expires_at", 0L, false, false, null, parent(VOT_ENABLED));

    // PreferenceScreen: Voice Over Translation - Google
    public static final BooleanSetting GOOGLE_VOT_ENABLED = new BooleanSetting("morphe_vot_enabled", FALSE, true);
    public static final BooleanSetting GOOGLE_VOT_AUTO_TRANSLATE = new BooleanSetting("morphe_vot_auto_translate", FALSE, parent(GOOGLE_VOT_ENABLED));
    public static final BooleanSetting GOOGLE_VOT_PAUSE_WHILE_PREPARING = new BooleanSetting("morphe_vot_pause_while_preparing", FALSE, parent(GOOGLE_VOT_ENABLED));
    public static final BooleanSetting GOOGLE_VOT_SESSION_ENABLED = new BooleanSetting("morphe_vot_session_enabled", FALSE);
    public static final StringSetting GOOGLE_VOT_CAPTION_LANGUAGE = new StringSetting("morphe_vot_caption_language", "app", parent(GOOGLE_VOT_ENABLED));
    public static final StringSetting GOOGLE_VOT_TTS_VOICE_TYPE = new StringSetting("morphe_vot_tts_voice_type", "auto", parent(GOOGLE_VOT_ENABLED));
    public static final IntegerSetting GOOGLE_VOT_ORIGINAL_AUDIO_VOLUME = new IntegerSetting("morphe_vot_original_audio_volume", 50, parent(GOOGLE_VOT_ENABLED));
    public static final IntegerSetting GOOGLE_VOT_TRANSLATION_VOLUME = new IntegerSetting("morphe_vot_translation_volume", 100, parent(GOOGLE_VOT_ENABLED));
    public static final FloatSetting GOOGLE_VOT_MAX_SPEECH_RATE = new FloatSetting("morphe_vot_max_speech_rate", 1.5f, new SliderConfig(1.0, 2.5, 0.1, "x"), parent(GOOGLE_VOT_ENABLED));
    public static final StringSetting GOOGLE_VOT_TRANSLATION_SERVICE = new StringSetting("morphe_vot_translation_service", "google", parent(GOOGLE_VOT_ENABLED));
    public static final StringSetting GOOGLE_VOT_OPENROUTER_API_KEY = new StringSetting("morphe_vot_openrouter_api_key", "", new GoogleVoiceOverTranslationPatch.OpenRouterServiceAvailability());
    public static final StringSetting GOOGLE_VOT_OPENROUTER_MODEL = new StringSetting("morphe_vot_openrouter_model", "mistralai/mistral-nemo", new GoogleVoiceOverTranslationPatch.OpenRouterServiceAvailability());
    public static final StringSetting GOOGLE_VOT_CUSTOM_BASE_URL = new StringSetting("morphe_vot_custom_base_url", "", new GoogleVoiceOverTranslationPatch.CustomServiceAvailability());
    public static final StringSetting GOOGLE_VOT_CUSTOM_API_KEY = new StringSetting("morphe_vot_custom_api_key", "", new GoogleVoiceOverTranslationPatch.CustomServiceAvailability());
    public static final StringSetting GOOGLE_VOT_CUSTOM_MODEL = new StringSetting("morphe_vot_custom_model", "", new GoogleVoiceOverTranslationPatch.CustomServiceAvailability());
    public static final BooleanSetting CAPTION_CUSTOM_PROVIDER = new BooleanSetting("morphe_caption_custom_provider", FALSE);
    public static final StringSetting GOOGLE_VOT_MYMEMORY_EMAIL = new StringSetting("morphe_vot_mymemory_email", "", new GoogleVoiceOverTranslationPatch.MyMemoryServiceAvailability());
    public static final BooleanSetting GOOGLE_VOT_USE_NATIVE_TTS = new BooleanSetting("morphe_vot_use_native_tts", FALSE, parent(GOOGLE_VOT_ENABLED));
    public static final BooleanSetting GOOGLE_VOT_SHOW_HTTP_ERROR_DIALOG = new BooleanSetting("morphe_vot_show_http_error_dialog", TRUE);
    public static final BooleanSetting GOOGLE_VOT_HIDE_EXPORT_WARNING = new BooleanSetting("morphe_vot_hide_export_warning", FALSE, false, false);

    // PreferenceScreen: SponsorBlock
    public static final BooleanSetting SB_ENABLED = new BooleanSetting("sb_enabled", TRUE);
    /**
     * Do not use directly, instead use {@link SponsorBlockSettings}
     */
    public static final StringSetting SB_PRIVATE_USER_ID = new StringSetting("sb_private_user_id_Do_Not_Share", "", parentsAny(SB_ENABLED, DEARROW_VOTE_BUTTON));
    public static final IntegerSetting SB_CREATE_NEW_SEGMENT_STEP = new IntegerSetting("sb_create_new_segment_step", 150, parent(SB_ENABLED));
    public static final EnumSetting<NewSegmentAlignment> SB_NEW_SEGMENT_ALIGNMENT = new EnumSetting<>("sb_new_segment_alignment", NewSegmentAlignment.RIGHT, parent(SB_ENABLED));
    public static final LongSetting SB_NEW_SEGMENT_PANEL_POSITION = new LongSetting("sb_new_segment_panel_position", 0L);
    public static final BooleanSetting SB_VOTING_BUTTON = new BooleanSetting("sb_voting_button", FALSE, parent(SB_ENABLED));
    public static final BooleanSetting SB_CREATE_NEW_SEGMENT = new BooleanSetting("sb_create_new_segment", FALSE, parent(SB_ENABLED));
    public static final BooleanSetting SB_SQUARE_LAYOUT = new BooleanSetting("sb_square_layout", FALSE, parent(SB_ENABLED));
    public static final BooleanSetting SB_COMPACT_SKIP_BUTTON = new BooleanSetting("sb_compact_skip_button", FALSE, parent(SB_ENABLED));
    public static final BooleanSetting SB_AUTO_HIDE_SKIP_BUTTON = new BooleanSetting("sb_auto_hide_skip_button", TRUE, parent(SB_ENABLED));
    public static final EnumSetting<SponsorBlockDuration> SB_AUTO_HIDE_SKIP_BUTTON_DURATION = new EnumSetting<>("sb_auto_hide_skip_button_duration",
            SponsorBlockDuration.FOUR_SECONDS, parent(SB_ENABLED));
    public static final BooleanSetting SB_TOAST_ON_SKIP = new BooleanSetting("sb_toast_on_skip", TRUE, parent(SB_ENABLED));
    public static final EnumSetting<SponsorBlockDuration> SB_TOAST_ON_SKIP_DURATION = new EnumSetting<>("sb_toast_on_skip_duration",
            SponsorBlockDuration.FOUR_SECONDS, parentsAll(SB_ENABLED, SB_TOAST_ON_SKIP));
    public static final BooleanSetting SB_TOAST_ON_CONNECTION_ERROR = new BooleanSetting("sb_toast_on_connection_error", TRUE, parent(SB_ENABLED));
    public static final BooleanSetting SB_TRACK_SKIP_COUNT = new BooleanSetting("sb_track_skip_count", TRUE, parent(SB_ENABLED));
    public static final FloatSetting SB_SEGMENT_MIN_DURATION = new FloatSetting("sb_min_segment_duration", 0F, parent(SB_ENABLED));
    public static final BooleanSetting SB_VIDEO_LENGTH_WITHOUT_SEGMENTS = new BooleanSetting("sb_video_length_without_segments", FALSE, parent(SB_ENABLED));
    public static final StringSetting SB_API_URL = new StringSetting("sb_api_url", "https://sponsor.ajay.app", parent(SB_ENABLED));
    public static final BooleanSetting SB_USER_IS_VIP = new BooleanSetting("sb_user_is_vip", FALSE);
    public static final IntegerSetting SB_LOCAL_TIME_SAVED_NUMBER_SEGMENTS = new IntegerSetting("sb_local_time_saved_number_segments", 0, parent(SB_ENABLED));
    public static final LongSetting SB_LOCAL_TIME_SAVED_MILLISECONDS = new LongSetting("sb_local_time_saved_milliseconds", 0L, parent(SB_ENABLED));

    public static final StringSetting SB_CATEGORY_SPONSOR = new StringSetting("sb_sponsor", SKIP_AUTOMATICALLY_ONCE.reVancedKeyValue, parent(SB_ENABLED));
    public static final StringSetting SB_CATEGORY_SPONSOR_COLOR = new StringSetting("sb_sponsor_color", "#CC00D400");
    public static final StringSetting SB_CATEGORY_SELF_PROMO = new StringSetting("sb_selfpromo", MANUAL_SKIP.reVancedKeyValue, parent(SB_ENABLED));
    public static final StringSetting SB_CATEGORY_SELF_PROMO_COLOR = new StringSetting("sb_selfpromo_color", "#CCFFFF00");
    public static final StringSetting SB_CATEGORY_INTERACTION = new StringSetting("sb_interaction", MANUAL_SKIP.reVancedKeyValue, parent(SB_ENABLED));
    public static final StringSetting SB_CATEGORY_INTERACTION_COLOR = new StringSetting("sb_interaction_color", "#CCCC00FF");
    public static final StringSetting SB_CATEGORY_HIGHLIGHT = new StringSetting("sb_highlight", MANUAL_SKIP.reVancedKeyValue, parent(SB_ENABLED));
    public static final StringSetting SB_CATEGORY_HIGHLIGHT_COLOR = new StringSetting("sb_highlight_color", "#CCFF1684");
    public static final StringSetting SB_CATEGORY_HOOK = new StringSetting("sb_hook", IGNORE.reVancedKeyValue, parent(SB_ENABLED));
    public static final StringSetting SB_CATEGORY_HOOK_COLOR = new StringSetting("sb_hook_color", "#CC395699");
    public static final StringSetting SB_CATEGORY_INTRO = new StringSetting("sb_intro", MANUAL_SKIP.reVancedKeyValue, parent(SB_ENABLED));
    public static final StringSetting SB_CATEGORY_INTRO_COLOR = new StringSetting("sb_intro_color", "#CC00FFFF");
    public static final StringSetting SB_CATEGORY_OUTRO = new StringSetting("sb_outro", MANUAL_SKIP.reVancedKeyValue, parent(SB_ENABLED));
    public static final StringSetting SB_CATEGORY_OUTRO_COLOR = new StringSetting("sb_outro_color", "#CC0202ED");
    public static final StringSetting SB_CATEGORY_PREVIEW = new StringSetting("sb_preview", IGNORE.reVancedKeyValue, parent(SB_ENABLED));
    public static final StringSetting SB_CATEGORY_PREVIEW_COLOR = new StringSetting("sb_preview_color", "#CC008FD6");
    public static final StringSetting SB_CATEGORY_FILLER = new StringSetting("sb_filler", IGNORE.reVancedKeyValue, parent(SB_ENABLED));
    public static final StringSetting SB_CATEGORY_FILLER_COLOR = new StringSetting("sb_filler_color", "#CC7300FF");
    public static final StringSetting SB_CATEGORY_MUSIC_OFFTOPIC = new StringSetting("sb_music_offtopic", MANUAL_SKIP.reVancedKeyValue, parent(SB_ENABLED));
    public static final StringSetting SB_CATEGORY_MUSIC_OFFTOPIC_COLOR = new StringSetting("sb_music_offtopic_color", "#CCFF9900");
    // Dummy setting. Category is not exposed in the UI nor does it ever change.
    public static final StringSetting SB_CATEGORY_UNSUBMITTED = new StringSetting("sb_unsubmitted", SKIP_AUTOMATICALLY.reVancedKeyValue, false, false);
    public static final StringSetting SB_CATEGORY_UNSUBMITTED_COLOR = new StringSetting("sb_unsubmitted_color", "#FFFFFFFF", false, false);

    // SB Setting not exported
    public static final LongSetting SB_LAST_VIP_CHECK = new LongSetting("sb_last_vip_check", 0L, false, false);
    public static final BooleanSetting SB_HIDE_EXPORT_WARNING = new BooleanSetting("sb_hide_export_warning", FALSE, false, false);
    public static final BooleanSetting SB_SEEN_GUIDELINES = new BooleanSetting("sb_seen_guidelines", FALSE, false, false);

    // Deprecated migrations
    private static final String LEGACY_CONTROL_BACKGROUND_OPACITY_KEY =
            "morphe_player_control_buttons_background_opacity";
    private static final BooleanSetting DEPRECATED_WATCH_LATER_WIDE_DRAG_HANDLES =
            new BooleanSetting("morphe_watch_later_wide_drag_handles", TRUE, false, false);
    private static final BooleanSetting DEPRECATED_WATCH_LATER_HIDE_REMOVAL_SNACKBAR =
            new BooleanSetting("morphe_watch_later_hide_removal_snackbar", FALSE, false, false);
    private static final BooleanSetting DEPRECATED_MORPHE_OVERRIDE_YOUTUBE_MUSIC_BUTTON = new BooleanSetting("morphe_override_youtube_music_button", FALSE, true);
    private static final BooleanSetting DEPRECATED_REVANCED_OVERRIDE_YOUTUBE_MUSIC_BUTTON = new BooleanSetting("revanced_override_youtube_music_button", FALSE, true);
    private static final StringSetting DEPRECATED_REVANCED_THIRD_PARTY_YOUTUBE_MUSIC_PACKAGE_NAME = new StringSetting("revanced_third_party_youtube_music_package_name", PackageNameYouTubeMusic(), true);
    private static final IntegerSetting DEPRECATED_SWIPE_OVERLAY_RECT_SIZE = new IntegerSetting("revanced_swipe_overlay_rect_size", 20, false, false);
    private static final FloatSetting DEPRECATED_SB_CATEGORY_SPONSOR_OPACITY = new FloatSetting("sb_sponsor_opacity", 0.8f, false, false);
    private static final FloatSetting DEPRECATED_SB_CATEGORY_SELF_PROMO_OPACITY = new FloatSetting("sb_selfpromo_opacity", 0.8f, false, false);
    private static final FloatSetting DEPRECATED_SB_CATEGORY_INTERACTION_OPACITY = new FloatSetting("sb_interaction_opacity", 0.8f, false, false);
    private static final FloatSetting DEPRECATED_SB_CATEGORY_HIGHLIGHT_OPACITY = new FloatSetting("sb_highlight_opacity", 0.8f, false, false);
    private static final FloatSetting DEPRECATED_SB_CATEGORY_HOOK_OPACITY = new FloatSetting("sb_hook_opacity", 0.8f, false, false);
    private static final FloatSetting DEPRECATED_SB_CATEGORY_INTRO_OPACITY = new FloatSetting("sb_intro_opacity", 0.8f, false, false);
    private static final FloatSetting DEPRECATED_SB_CATEGORY_OUTRO_OPACITY = new FloatSetting("sb_outro_opacity", 0.8f, false, false);
    private static final FloatSetting DEPRECATED_SB_CATEGORY_PREVIEW_OPACITY = new FloatSetting("sb_preview_opacity", 0.8f, false, false);
    private static final FloatSetting DEPRECATED_SB_CATEGORY_FILLER_OPACITY = new FloatSetting("sb_filler_opacity", 0.8f, false, false);
    private static final FloatSetting DEPRECATED_SB_CATEGORY_MUSIC_OFFTOPIC_OPACITY = new FloatSetting("sb_music_offtopic_opacity", 0.8f, false, false);

    /**
     * Whether the 'Visit the Community' section of the comments was hidden in every place a video is
     * watched from. It followed the community posts of the Home feed and related videos, except when the
     * Subscriptions tab was selected. Only a user who hid the posts in both is migrated, as the
     * Home switch is on by default and a default is not told apart from a choice.
     */
    static boolean wasVisitTheCommunityHiddenEverywhere(boolean hiddenInHomeAndRelated, boolean hiddenInSubscriptions) {
        return hiddenInHomeAndRelated && hiddenInSubscriptions;
    }

    static void migrateCommentsVisitTheCommunity() {
        if (COMMENTS_VISIT_THE_COMMUNITY_MIGRATED.get()) {
            return;
        }

        if (wasVisitTheCommunityHiddenEverywhere(
                HIDE_COMMUNITY_POSTS_HOME_RELATED_VIDEOS.get(), HIDE_COMMUNITY_POSTS_SUBSCRIPTIONS.get())) {
            HIDE_COMMENTS_VISIT_THE_COMMUNITY_SECTION.save(TRUE);
        }
        COMMENTS_VISIT_THE_COMMUNITY_MIGRATED.save(TRUE);
    }

    /**
     * Converts the former independent gesture switches to the four edge actions once.
     *
     * <p>The new defaults intentionally match the old layout: brightness on the left, volume on
     * the right, seek at the top, and speed at the bottom.</p>
     */
    private static void migrateSwipeZoneSettings() {
        if (!SWIPE_BRIGHTNESS.isSetToDefault()) {
            if (SWIPE_LEFT_ZONE.isSetToDefault()) {
                SWIPE_LEFT_ZONE.save(SWIPE_BRIGHTNESS.get() ? SwipeZoneAction.BRIGHTNESS : SwipeZoneAction.OFF);
            }
            SWIPE_BRIGHTNESS.resetToDefault();
        }
        if (!SWIPE_VOLUME.isSetToDefault()) {
            if (SWIPE_RIGHT_ZONE.isSetToDefault()) {
                SWIPE_RIGHT_ZONE.save(SWIPE_VOLUME.get() ? SwipeZoneAction.VOLUME : SwipeZoneAction.OFF);
            }
            SWIPE_VOLUME.resetToDefault();
        }

        if (!SWIPE_SPEED.isSetToDefault()
                || !SWIPE_SEEK.isSetToDefault()
                || !SWIPE_SWITCH_SPEED_AND_SEEK.isSetToDefault()) {
            final SwipeZoneAction topAction;
            final SwipeZoneAction bottomAction;
            if (SWIPE_SWITCH_SPEED_AND_SEEK.get()) {
                topAction = SWIPE_SPEED.get() ? SwipeZoneAction.SPEED : SwipeZoneAction.OFF;
                bottomAction = SWIPE_SEEK.get() ? SwipeZoneAction.SEEK : SwipeZoneAction.OFF;
            } else {
                topAction = SWIPE_SEEK.get() ? SwipeZoneAction.SEEK : SwipeZoneAction.OFF;
                bottomAction = SWIPE_SPEED.get() ? SwipeZoneAction.SPEED : SwipeZoneAction.OFF;
            }
            if (SWIPE_TOP_ZONE.isSetToDefault()) SWIPE_TOP_ZONE.save(topAction);
            if (SWIPE_BOTTOM_ZONE.isSetToDefault()) SWIPE_BOTTOM_ZONE.save(bottomAction);
            SWIPE_SPEED.resetToDefault();
            SWIPE_SEEK.resetToDefault();
            SWIPE_SWITCH_SPEED_AND_SEEK.resetToDefault();
        }
    }

    static void migratePlayerControlBackgroundOpacity(SharedPrefCategory oldYouTubePrefs) {
        SharedPrefCategory currentPrefs = Setting.preferences;
        String legacyKey = LEGACY_CONTROL_BACKGROUND_OPACITY_KEY;
        boolean hasCurrentValue = currentPrefs.preferences.contains(legacyKey);
        boolean hasOlderValue = oldYouTubePrefs.preferences.contains(legacyKey);
        if (!hasCurrentValue && !hasOlderValue) return;

        SharedPrefCategory source = hasCurrentValue ? currentPrefs : oldYouTubePrefs;
        int opacity = source.getIntegerString(legacyKey, STOCK_CONTROL_BACKGROUND_OPACITY);
        if (CONTROL_BACKGROUND_OPACITY_RANGE.contains(opacity)) {
            if (!currentPrefs.preferences.contains(PLAYER_TRANSPORT_BACKGROUND_OPACITY.key)) {
                PLAYER_TRANSPORT_BACKGROUND_OPACITY.save(opacity);
            }
            if (!currentPrefs.preferences.contains(PLAYER_OTHER_OVERLAY_BACKGROUND_OPACITY.key)) {
                PLAYER_OTHER_OVERLAY_BACKGROUND_OPACITY.save(opacity);
            }
        }

        // Consume both sources so resetting a slider to stock cannot resurrect the old value.
        if (hasCurrentValue) currentPrefs.removeKey(legacyKey);
        if (hasOlderValue) oldYouTubePrefs.removeKey(legacyKey);
    }

    private static final String OLD_GLASS_STYLE = "morphe_navigation_bar_glass_style";

    // The old Liquid choice applied only to the bar. Do not change the look of other enabled glass on upgrade.
    private static List<BooleanSetting> nonNavigationGlass() {
        return List.of(LIQUID_GLASS_MINIPLAYER, LIQUID_GLASS_MENUS, LIQUID_GLASS_BADGES,
                LIQUID_GLASS_PLAYER_BUTTONS, LIQUID_GLASS_SNACKBAR, LIQUID_GLASS_TOP_BAR,
                LIQUID_GLASS_REFRESH_INDICATOR, LIQUID_GLASS_MINIPLAYER_TAB);
    }

    static void migrateLiquidGlass() {
        SharedPrefCategory prefs = Setting.preferences;
        if (!prefs.preferences.contains(OLD_GLASS_STYLE)) return;

        if ("liquid".equalsIgnoreCase(prefs.getString(OLD_GLASS_STYLE, ""))
                && !prefs.preferences.contains(LIQUID_GLASS.key)) {
            for (BooleanSetting surface : nonNavigationGlass()) {
                if (!prefs.preferences.contains(surface.key)) surface.save(FALSE);
            }
            LIQUID_GLASS.save(TRUE);
        }
        prefs.removeKey(OLD_GLASS_STYLE);
    }

    static void migrateLiquidGlassImport(JSONObject json) throws JSONException {
        String shortKey = "navigation_bar_glass_style";
        String style = json.optString(shortKey, json.optString(OLD_GLASS_STYLE));
        if ("liquid".equalsIgnoreCase(style) && !json.has("liquid_glass") && !json.has(LIQUID_GLASS.key)) {
            json.put("liquid_glass", true);
            for (BooleanSetting surface : nonNavigationGlass()) {
                String key = surface.key.substring("morphe_".length());
                if (!json.has(key) && !json.has(surface.key)) json.put(key, false);
            }
        }
        json.remove(shortKey);
        json.remove(OLD_GLASS_STYLE);
    }

    private static void migratePlayerControlBackgroundOpacityImport(JSONObject json) throws JSONException {
        String legacyKey = LEGACY_CONTROL_BACKGROUND_OPACITY_KEY;
        String shortKey = legacyKey.substring("morphe_".length());
        String importedKey = json.has(shortKey) ? shortKey : legacyKey;
        if (!json.has(importedKey)) return;

        Object opacity = json.get(importedKey);
        importOldControlBackgroundOpacity(json, PLAYER_TRANSPORT_BACKGROUND_OPACITY, opacity);
        importOldControlBackgroundOpacity(json, PLAYER_OTHER_OVERLAY_BACKGROUND_OPACITY, opacity);
        json.remove(shortKey);
        json.remove(legacyKey);
    }

    private static void importOldControlBackgroundOpacity(JSONObject json, IntegerSetting setting, Object opacity)
            throws JSONException {
        String shortKey = setting.key.substring("morphe_".length());
        if (!json.has(shortKey) && !json.has(setting.key)) {
            json.put(shortKey, opacity);
        }
    }

    private static void migratePlaylistImport(JSONObject json, String suffix) throws JSONException {
        String oldKey = "watch_later_" + suffix;
        String newKey = "playlist_" + suffix;
        if (!json.has(newKey) && !json.has("morphe_" + newKey)) {
            if (json.has(oldKey)) {
                json.put(newKey, json.get(oldKey));
            } else if (json.has("morphe_" + oldKey)) {
                json.put(newKey, json.get("morphe_" + oldKey));
            }
        }
        json.remove(oldKey);
        json.remove("morphe_" + oldKey);
    }

    /**
     * Converts legacy-only imports without overriding the new setting when both keys are present.
     */
    private static final Setting.ImportExportCallback LEGACY_SETTINGS_IMPORT_MIGRATION_CALLBACK =
            new Setting.ImportExportCallback() {
                @Override
                public void settingsImporting(JSONObject json) throws JSONException {
                    migratePlaylistImport(json, "wide_drag_handles");
                    migratePlaylistImport(json, "hide_removal_snackbar");
                    migratePlayerControlBackgroundOpacityImport(json);
                    migrateLiquidGlassImport(json);

                    // Normalize both supported key forms before import comparisons and persistence.
                    for (String key : new String[]{"miniplayer_type", MINIPLAYER_TYPE.key}) {
                        if ("phone".equalsIgnoreCase(json.optString(key))) {
                            json.put(key, "minimal");
                        }
                    }
                    if (!json.has("auto_captions_style")
                            && json.optBoolean("disable_auto_captions", false)) {
                        json.put("auto_captions_style", "both_disabled");
                    }
                }

                @Override
                public void settingsImported(@Nullable Context context) {
                }

                @Override
                public void settingsExported(@Nullable Context context) {
                }
            };

    static {
        SeekBarPreference.register(new SeekBarPreference.SeekBarConfig(ENHANCED_AMBIENT_MODE_SMOOTHING,
                0, 30, 1, "s", 10));
        SeekBarPreference.register(new SeekBarPreference.SeekBarConfig(CAPTION_SCALE, 30, 150, 5, "%"));
        SeekBarPreference.register(new SeekBarPreference.SeekBarConfig(CAPTION_TIMING_OFFSET,
                CaptionTimingPolicy.MIN_OFFSET_MS, CaptionTimingPolicy.MAX_OFFSET_MS,
                CaptionTimingPolicy.OFFSET_STEP_MS, "ms"));
        SeekBarPreference.register(new SeekBarPreference.SeekBarConfig(LIVE_CHAT_TRANSLATE_MAX_LENGTH,
                20, LIVE_CHAT_TRANSLATE_MAX_LENGTH_NO_LIMIT, 20, "", 1,
                StringRef.sfc("morphe_live_chat_translate_max_length_no_limit")));
        // region Migration initialized

        migrateOldSettingToNew(DEPRECATED_WATCH_LATER_WIDE_DRAG_HANDLES, PLAYLIST_WIDE_DRAG_HANDLES);
        migrateOldSettingToNew(DEPRECATED_WATCH_LATER_HIDE_REMOVAL_SNACKBAR, PLAYLIST_HIDE_REMOVAL_SNACKBAR);

        if (DEPRECATED_DISABLE_TRANSLUCENT_NAVIGATION_BAR.get()) {
            NAVIGATION_BAR_STYLE.save(NavigationBarStyle.OPAQUE);
            DEPRECATED_DISABLE_TRANSLUCENT_NAVIGATION_BAR.resetToDefault();
        }

        migrateSwipeZoneSettings();

        migrateOldSettingToNew(DEPRECATED_MORPHE_OVERRIDE_YOUTUBE_MUSIC_BUTTON, OVERRIDE_YOUTUBE_MUSIC_BUTTONS);
        migrateOldSettingToNew(DEPRECATED_REVANCED_OVERRIDE_YOUTUBE_MUSIC_BUTTON, OVERRIDE_YOUTUBE_MUSIC_BUTTONS);
        migrateOldSettingToNew(DEPRECATED_REVANCED_THIRD_PARTY_YOUTUBE_MUSIC_PACKAGE_NAME, MORPHE_MUSIC_PACKAGE_NAME);

        // The old setting applied to vertical zones only. Preserve its value for both directions.
        if (!DEPRECATED_SWIPE_OVERLAY_RECT_SIZE.isSetToDefault()) {
            final int oldZoneSize = Math.max(0, Math.min(50, DEPRECATED_SWIPE_OVERLAY_RECT_SIZE.get()));
            SWIPE_VERTICAL_ZONE.save(oldZoneSize);
            SWIPE_HORIZONTAL_ZONE.save(oldZoneSize);
            DEPRECATED_SWIPE_OVERLAY_RECT_SIZE.resetToDefault();
        }

        // Old spoof versions that no longer work reliably.
        boolean spoofAppVersionIncluded = PatchStatus.SpoofAppVersion();
        if (!spoofAppVersionIncluded && SPOOF_APP_VERSION.get()) {
            Logger.printInfo(() -> "Resetting spoof app version");
            SPOOF_APP_VERSION.resetToDefault();
            SPOOF_APP_VERSION_TARGET.resetToDefault();
        }
        String spoofAppVersionTarget = SPOOF_APP_VERSION_TARGET.get();
        if (spoofAppVersionIncluded && spoofAppVersionTarget.compareTo(SPOOF_APP_VERSION_TARGET.defaultValue) < 0) {
            Utils.showToastShort(str("revanced_spoof_app_version_target_invalid_toast", spoofAppVersionTarget));
            Utils.showToastShort(str("revanced_reset_to_default_toast"));
            Logger.printInfo(() -> "Resetting spoof app version target");
            SPOOF_APP_VERSION_TARGET.resetToDefault();
        }

        // AV1 device variants are selected by the spoof patch rather than directly in settings.
        ClientType client = SPOOF_VIDEO_STREAMS_CLIENT_TYPE.get();
        if (client == ClientType.ANDROID_XR_SABR || client == ClientType.ANDROID_XR_DASH
                || client == ClientType.ANDROID_XR_EXPERIMENTAL
                || client == ClientType.VISIONOS_1_03 || client == ClientType.VISIONOS_1_06_AV1) {
            SPOOF_VIDEO_STREAMS_CLIENT_TYPE.resetToDefault();
        }

        // Categories were previously saved without a 'sb_' key prefix, so they need an additional adjustment.
        Set<Setting<?>> sbCategories = new HashSet<>(Arrays.asList(
                SB_CATEGORY_SPONSOR,
                SB_CATEGORY_SPONSOR_COLOR,
                SB_CATEGORY_SELF_PROMO,
                SB_CATEGORY_SELF_PROMO_COLOR,
                SB_CATEGORY_INTERACTION,
                SB_CATEGORY_INTERACTION_COLOR,
                SB_CATEGORY_HIGHLIGHT,
                SB_CATEGORY_HIGHLIGHT_COLOR,
                SB_CATEGORY_INTRO,
                SB_CATEGORY_INTRO_COLOR,
                SB_CATEGORY_OUTRO,
                SB_CATEGORY_OUTRO_COLOR,
                SB_CATEGORY_PREVIEW,
                SB_CATEGORY_PREVIEW_COLOR,
                SB_CATEGORY_FILLER,
                SB_CATEGORY_FILLER_COLOR,
                SB_CATEGORY_MUSIC_OFFTOPIC,
                SB_CATEGORY_MUSIC_OFFTOPIC_COLOR,
                SB_CATEGORY_UNSUBMITTED,
                SB_CATEGORY_UNSUBMITTED_COLOR));

        SharedPrefCategory ytPrefs = new SharedPrefCategory("youtube");
        SharedPrefCategory rydPrefs = new SharedPrefCategory("ryd");
        SharedPrefCategory sbPrefs = new SharedPrefCategory("sponsor-block");
        for (Setting<?> setting : Setting.allLoadedSettings()) {
            String key = setting.key;
            if (setting.key.startsWith("sb_")) {
                if (sbCategories.contains(setting)) {
                    key = key.substring(3); // Remove the "sb_" prefix, as old categories are saved without it.
                }
                migrateFromOldPreferences(sbPrefs, setting, key);
            } else if (setting.key.startsWith("ryd_")) {
                migrateFromOldPreferences(rydPrefs, setting, key);
            } else {
                migrateFromOldPreferences(ytPrefs, setting, key);
            }
        }

        migratePlayerControlBackgroundOpacity(ytPrefs);
        migrateLiquidGlass();

        if (!Setting.preferences.preferences.contains(VIDEO_ACTION_BAR_LAYOUT.key)
                && (DEPRECATED_RESTORE_OLD_VIDEO_ACTION_BAR.get() || DEPRECATED_TABLET_LAYOUT_IN_PLAYER.get())) {
            VIDEO_ACTION_BAR_LAYOUT.save(VideoActionBarLayout.migrate(
                    DEPRECATED_RESTORE_OLD_VIDEO_ACTION_BAR.get(), DEPRECATED_TABLET_LAYOUT_IN_PLAYER.get()));
        }
        DEPRECATED_RESTORE_OLD_VIDEO_ACTION_BAR.resetToDefault();
        DEPRECATED_TABLET_LAYOUT_IN_PLAYER.resetToDefault();

        migrateLegacyMiniplayerType();

        // 21.29+ YouTube removed all miniplayer types except modern_4 and rebuilt minimal bars.
        if (IS_21_29_OR_GREATER && !MINIPLAYER_TYPE.isSetToDefault()
                && MINIPLAYER_TYPE.get() != MiniplayerType.MINIMAL_BAR
                && MINIPLAYER_TYPE.get() != MiniplayerType.MINIMAL_BAR_2
                && MINIPLAYER_TYPE.get() != MiniplayerType.DISABLED) {
            Logger.printInfo(() -> "Resetting miniplayer type");
            MINIPLAYER_TYPE.resetToDefault();
        }

        // Migrate the pre-20.26 switch once, while preserving an explicitly selected style.
        if (!AUTO_CAPTIONS_STYLE_MIGRATED.get()) {
            if (!Setting.preferences.preferences.contains(AUTO_CAPTIONS_STYLE.key)
                    && BaseSettings.DISABLE_AUTO_CAPTIONS.get()) {
                AUTO_CAPTIONS_STYLE.save(BOTH_DISABLED);
            }
            AUTO_CAPTIONS_STYLE_MIGRATED.save(TRUE);
        }

        // The section got its own switch, which keeps it hidden for a user who hid it with the community posts.
        migrateCommentsVisitTheCommunity();

        // Migrate old open Shorts in regular player to new Shorts player type.
        final String oldOpenShortsInRegularPlayerKey = "revanced_open_shorts_in_regular_player";
        if (ytPrefs.preferences.contains(oldOpenShortsInRegularPlayerKey)) {
            boolean oldOpenShortsInRegularPlayer = ytPrefs.getBoolean(oldOpenShortsInRegularPlayerKey, FALSE);
            ytPrefs.removeKey(oldOpenShortsInRegularPlayerKey);

            if (oldOpenShortsInRegularPlayer && SHORTS_PLAYER_TYPE.isSetToDefault()) {
                SHORTS_PLAYER_TYPE.save(ShortsPlayerType.REGULAR_PLAYER);
            }
        }

        // Migrate old saved data. Must be done here before the settings can be used by any other code.
        applyOldSbOpacityToColor(SB_CATEGORY_SPONSOR_COLOR, DEPRECATED_SB_CATEGORY_SPONSOR_OPACITY);
        applyOldSbOpacityToColor(SB_CATEGORY_SELF_PROMO_COLOR, DEPRECATED_SB_CATEGORY_SELF_PROMO_OPACITY);
        applyOldSbOpacityToColor(SB_CATEGORY_INTERACTION_COLOR, DEPRECATED_SB_CATEGORY_INTERACTION_OPACITY);
        applyOldSbOpacityToColor(SB_CATEGORY_HIGHLIGHT_COLOR, DEPRECATED_SB_CATEGORY_HIGHLIGHT_OPACITY);
        applyOldSbOpacityToColor(SB_CATEGORY_HOOK_COLOR, DEPRECATED_SB_CATEGORY_HOOK_OPACITY);
        applyOldSbOpacityToColor(SB_CATEGORY_INTRO_COLOR, DEPRECATED_SB_CATEGORY_INTRO_OPACITY);
        applyOldSbOpacityToColor(SB_CATEGORY_OUTRO_COLOR, DEPRECATED_SB_CATEGORY_OUTRO_OPACITY);
        applyOldSbOpacityToColor(SB_CATEGORY_PREVIEW_COLOR, DEPRECATED_SB_CATEGORY_PREVIEW_OPACITY);
        applyOldSbOpacityToColor(SB_CATEGORY_FILLER_COLOR, DEPRECATED_SB_CATEGORY_FILLER_OPACITY);
        applyOldSbOpacityToColor(SB_CATEGORY_MUSIC_OFFTOPIC_COLOR, DEPRECATED_SB_CATEGORY_MUSIC_OFFTOPIC_OPACITY);

        // endregion

        Setting.initializeUnsupportedSettings();

        // region SB import/export callbacks

        Setting.addImportExportCallback(LEGACY_SETTINGS_IMPORT_MIGRATION_CALLBACK);
        Setting.addImportExportCallback(SponsorBlockSettings.SB_IMPORT_EXPORT_CALLBACK);
        Setting.addImportExportCallback(GoogleVoiceOverTranslationPatch.VOT_IMPORT_EXPORT_CALLBACK);
        Setting.addImportExportCallback(PlaybackInFeedsPatch.IMPORT_EXPORT_CALLBACK);

        // endregion

        SeekBarPreference.register(new SeekBarPreference.SeekBarConfig(GOOGLE_VOT_ORIGINAL_AUDIO_VOLUME,
                0, 100, 10, "%"));
        SeekBarPreference.register(new SeekBarPreference.SeekBarConfig(GOOGLE_VOT_TRANSLATION_VOLUME,
                0, 100, 10, "%"));

    }

    /**
     * Persist the renamed type after loading legacy preferences and before player hooks read it.
     */
    @SuppressWarnings("deprecation")
    private static void migrateLegacyMiniplayerType() {
        if (MINIPLAYER_TYPE.get() == MiniplayerType.PHONE) {
            MINIPLAYER_TYPE.save(MiniplayerType.MINIMAL);
        }
    }

    private static void applyOldSbOpacityToColor(StringSetting colorSetting, FloatSetting opacitySetting) {
        String colorString = colorSetting.get();
        if (colorString.length() >= 8) {
            return; // Color is already #ARGB
        }

        colorSetting.save(SponsorBlockSettings.migrateOldColorString(colorString, opacitySetting.get()));
    }
}
