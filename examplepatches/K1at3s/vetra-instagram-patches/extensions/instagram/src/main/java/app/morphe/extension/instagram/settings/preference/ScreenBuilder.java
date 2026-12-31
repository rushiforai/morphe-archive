/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */


package app.morphe.extension.instagram.settings.preference;

import static app.morphe.extension.instagram.utils.IgStr.str;

import android.content.Context;
import android.preference.PreferenceScreen;
import android.preference.Preference;
import android.preference.PreferenceCategory;
import java.util.TreeMap;
import java.util.Map;
import java.util.List;
import app.morphe.extension.instagram.patches.devFlags.Flag;
import app.morphe.extension.instagram.patches.devFlags.RecommendedFlags;


import app.morphe.extension.crimera.legacydownloader.StorageUtils;
import app.morphe.extension.crimera.sharedPreference.SharedPref;
import app.morphe.extension.instagram.patches.Links;
import app.morphe.extension.instagram.patches.customise.font.FontStorage;
import app.morphe.extension.instagram.patches.focusLock.FocusLock;
import app.morphe.extension.instagram.patches.focusLock.FocusLockTargets;
import app.morphe.extension.instagram.settings.SettingsStatus;
import app.morphe.extension.instagram.settings.BooleanSetting;
import app.morphe.extension.instagram.settings.Settings;
import app.morphe.extension.instagram.settings.preference.fragments.FragmentHook;
import app.morphe.extension.instagram.settings.preference.widgets.*;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.instagram.utils.Pref;
import app.morphe.extension.instagram.constants.Constants;
import app.morphe.extension.instagram.theme.MaterialYouTheme;

public class ScreenBuilder {
    private final Context context;
    private final PreferenceScreen screen;
    private final Helper helper;

    public ScreenBuilder(Context context, PreferenceScreen screen, Helper helper) {
        this.context = context;
        this.screen = screen;
        this.helper = helper;
    }

    public void buildFragment(String fragmentName) {
        if (Constants.PIKO_FRAGMENT_SETTINGS.equals(fragmentName)) {
            buildSettingsPage();
        } else if (Constants.PIKO_FRAGMENT_ADS.equals(fragmentName)) {
            buildAdsSection();
        } else if (Constants.PIKO_FRAGMENT_GHOST.equals(fragmentName)) {
            ghostSection();
        } else if (Constants.PIKO_FRAGMENT_STORY.equals(fragmentName)) {
            storySection();
        } else if (Constants.PIKO_FRAGMENT_LINKS.equals(fragmentName)) {
            linksSection();
        } else if (Constants.PIKO_FRAGMENT_DISTRACTION_FREE.equals(fragmentName)) {
            distractionFreeSection();
        } else if (Constants.PIKO_FRAGMENT_APPEARANCE.equals(fragmentName)) {
            buildAppearanceSection();
        } else if (Constants.PIKO_FRAGMENT_PROFILE.equals(fragmentName)) {
            buildProfileSection();
        } else if (Constants.PIKO_FRAGMENT_POSTS.equals(fragmentName)) {
            buildPostsSection();
        } else if (Constants.PIKO_FRAGMENT_REELS.equals(fragmentName)) {
            buildReelsSection();
        } else if (Constants.PIKO_FRAGMENT_DOWNLOAD_MEDIA.equals(fragmentName)) {
            buildDownloadSection();
        } else if (Constants.PIKO_FRAGMENT_NAV_BTNS.equals(fragmentName)) {
            buildNavigationSection();
        } else if (Constants.PIKO_FRAGMENT_DEV_OPTIONS.equals(fragmentName)) {
            buildDeveloperSection();
        } else if (Constants.PIKO_FRAGMENT_LOCAL_PLUS.equals(fragmentName)) {
            buildLocalPlusSection();
        } else if (Constants.PIKO_FRAGMENT_ABOUT.equals(fragmentName)) {
            aboutSection(SettingsStatus.FLAGS);
        } else if (Constants.PIKO_FRAGMENT_ACTION_BAR.equals(fragmentName)) {
            buildActionBarSection();
        } else if (Constants.PIKO_FRAGMENT_DM.equals(fragmentName)) {
            dmSection();
        } else if (Constants.PIKO_FRAGMENT_FILTER_CONTENT.equals(fragmentName)) {
            filterContentSection();
        } else if (RecommendedFlagsScreen.isFlagsScreen(fragmentName)) {
            RecommendedFlagsScreen.build(context, screen, fragmentName, false, RecommendedFlags.getFlags(false));
        } else if (Constants.PIKO_FRAGMENT_FOCUS_LOCK.equals(fragmentName)) {
            buildFocusLockSection();
        } else if (Constants.PIKO_FRAGMENT_INSTANTS.equals(fragmentName)) {
            buildInstantsSection();
        } else if (Constants.PIKO_FRAGMENT_FONT.equals(fragmentName)) {
            buildFontSection();
        } else if (Constants.PIKO_FRAGMENT_GLASS_NAVIGATION_BAR.equals(fragmentName)) {
            buildGlassNavigationBarSection();
        } else if (Constants.PIKO_FRAGMENT_SECURITY.equals(fragmentName)) {
            buildSecuritySection();
        } else if (Constants.PIKO_FRAGMENT_SYSTEM.equals(fragmentName)) {
            PortedFeatures.addRows(this, helper, context, PortedFeatures.Page.SYSTEM);
        } else if (Constants.PIKO_FRAGMENT_SENT_REQUESTS.equals(fragmentName)) {
            PortedFeatures.addSentRequests(this, helper, context);
        }
    }

    public void buildSecuritySection() {
        if (!SettingsStatus.securitySection()) return;

        if (SettingsStatus.appLock) {
            addPreference(helper.switchPreference(
                    str("piko_app_lock"),
                    str("piko_app_lock_desc"),
                    Settings.APP_LOCK
            ));
            addPreference(helper.availableWhen(
                    helper.listPreference(
                            str("piko_app_lock_timeout"),
                            str("piko_app_lock_timeout_desc"),
                            Settings.APP_LOCK_TIMEOUT
                    ),
                    () -> SharedPref.getBooleanPref(Settings.APP_LOCK)
            ));
        }
    }

    public void buildGlassNavigationBarSection() {
        if (!SettingsStatus.glassNavigationBar) return;

        PreferenceCategory behavior = addCategory(str("piko_glass_cat_behavior"));
        addPreference(behavior, helper.switchPreference(
                str("piko_glass_solid"),
                str("piko_glass_solid_desc"),
                Settings.GLASS_SOLID
        ));
        addPreference(behavior, helper.availableWhen(
                helper.switchPreference(
                        str("piko_glass_style"),
                        str("piko_glass_style_desc"),
                        Settings.GLASS_SOUTHSTAR21_STYLE
                ),
                () -> !SharedPref.getBooleanPref(Settings.GLASS_SOLID)
        ));
        addPreference(behavior, helper.switchPreference(
                str("piko_glass_extend_content"),
                str("piko_glass_extend_content_desc"),
                Settings.GLASS_EXTEND_CONTENT
        ));
        addPreference(behavior, helper.switchPreference(
                str("piko_glass_shrink_on_scroll"),
                str("piko_glass_shrink_on_scroll_desc"),
                Settings.GLASS_SHRINK_ON_SCROLL
        ));
        addPreference(behavior, helper.switchPreference(
                str("piko_glass_switch_after_glide"),
                str("piko_glass_switch_after_glide_desc"),
                Settings.GLASS_SWITCH_AFTER_GLIDE
        ));
        addPreference(behavior, helper.switchPreference(
                str("piko_glass_haptics"),
                str("piko_glass_haptics_desc"),
                Settings.GLASS_HAPTICS
        ));
        addPreference(behavior, helper.switchPreference(
                str("piko_glass_ios_animations"),
                str("piko_glass_ios_animations_desc"),
                Settings.GLASS_IOS_ANIMATIONS
        ));
        addPreference(behavior, helper.availableWhen(
                helper.switchPreference(
                        str("piko_glass_blur_videos"),
                        str("piko_glass_blur_videos_desc"),
                        Settings.GLASS_BLUR_VIDEOS
                ),
                () -> !SharedPref.getBooleanPref(Settings.GLASS_SOLID)
        ));
        addPreference(behavior, helper.availableWhen(
                helper.switchPreference(
                        str("piko_glass_bottom_blur"),
                        str("piko_glass_bottom_blur_desc"),
                        Settings.GLASS_BOTTOM_BLUR
                ),
                () -> !SharedPref.getBooleanPref(Settings.GLASS_SOLID)
        ));

        PreferenceCategory effects = addCategory(str("piko_glass_cat_effects"));
        addPreference(effects, helper.switchPreference(
                str("piko_glass_effects"),
                str("piko_glass_effects_desc"),
                Settings.GLASS_EFFECTS
        ));
        addPreference(effects, helper.availableWhen(
                helper.switchPreference(
                        str("piko_glass_header_blur"),
                        str("piko_glass_header_blur_desc"),
                        Settings.GLASS_HEADER_BLUR
                ),
                () -> SharedPref.getBooleanPref(Settings.GLASS_EFFECTS)
        ));
        addPreference(effects, helper.availableWhen(
                helper.switchPreference(
                        str("piko_glass_header_buttons"),
                        str("piko_glass_header_buttons_desc"),
                        Settings.GLASS_HEADER_BUTTONS
                ),
                () -> SharedPref.getBooleanPref(Settings.GLASS_EFFECTS)
                        && SharedPref.getBooleanPref(Settings.GLASS_HEADER_BLUR)
        ));
        addPreference(effects, helper.availableWhen(
                helper.switchPreference(
                        str("piko_glass_white_header_title"),
                        str("piko_glass_white_header_title_desc"),
                        Settings.GLASS_WHITE_HEADER_TITLE
                ),
                () -> SharedPref.getBooleanPref(Settings.GLASS_EFFECTS)
                        && SharedPref.getBooleanPref(Settings.GLASS_HEADER_BLUR)
        ));
        addPreference(effects, helper.availableWhen(
                helper.switchPreference(
                        str("piko_glass_reels_clear_glass"),
                        str("piko_glass_reels_clear_glass_desc"),
                        Settings.GLASS_REELS_CLEAR_GLASS
                ),
                () -> SharedPref.getBooleanPref(Settings.GLASS_EFFECTS)
                        && !SharedPref.getBooleanPref(Settings.GLASS_SOLID)
        ));
        addPreference(effects, helper.availableWhen(
                helper.switchPreference(
                        str("piko_glass_dm_screen"),
                        str("piko_glass_dm_screen_desc"),
                        Settings.GLASS_DM_SCREEN
                ),
                () -> SharedPref.getBooleanPref(Settings.GLASS_EFFECTS)
        ));
        addPreference(effects, helper.availableWhen(
                helper.switchPreference(
                        str("piko_glass_share_menu"),
                        str("piko_glass_share_menu_desc"),
                        Settings.GLASS_SHARE_MENU
                ),
                () -> SharedPref.getBooleanPref(Settings.GLASS_EFFECTS)
        ));
        addPreference(effects, helper.availableWhen(
                helper.switchPreference(
                        str("piko_glass_share_buttons"),
                        str("piko_glass_share_buttons_desc"),
                        Settings.GLASS_SHARE_BUTTONS
                ),
                () -> SharedPref.getBooleanPref(Settings.GLASS_EFFECTS)
                        && SharedPref.getBooleanPref(Settings.GLASS_SHARE_MENU)
        ));
        addPreference(effects, helper.availableWhen(
                helper.switchPreference(
                        str("piko_glass_comments"),
                        str("piko_glass_comments_desc"),
                        Settings.GLASS_COMMENTS
                ),
                () -> SharedPref.getBooleanPref(Settings.GLASS_EFFECTS)
        ));
        addPreference(effects, helper.availableWhen(
                helper.switchPreference(
                        str("piko_glass_comments_field"),
                        str("piko_glass_comments_field_desc"),
                        Settings.GLASS_COMMENTS_FIELD
                ),
                () -> SharedPref.getBooleanPref(Settings.GLASS_EFFECTS)
                        && SharedPref.getBooleanPref(Settings.GLASS_COMMENTS)
        ));

        PreferenceCategory look = addCategory(str("piko_glass_cat_look"));
        addPreference(look, helper.availableWhen(
                helper.listPreference(
                        str("piko_glass_blur_radius"),
                        str("piko_glass_blur_radius_desc"),
                        Settings.GLASS_BLUR_RADIUS
                ),
                () -> !SharedPref.getBooleanPref(Settings.GLASS_SOLID)
        ));
        addPreference(look, helper.availableWhen(
                helper.listPreference(
                        str("piko_glass_refraction"),
                        str("piko_glass_refraction_desc"),
                        Settings.GLASS_REFRACTION
                ),
                () -> !SharedPref.getBooleanPref(Settings.GLASS_SOLID)
        ));
        addPreference(look, helper.availableWhen(
                helper.listPreference(
                        str("piko_glass_opacity"),
                        str("piko_glass_opacity_desc"),
                        Settings.GLASS_OPACITY
                ),
                () -> !SharedPref.getBooleanPref(Settings.GLASS_SOLID)
        ));
        addPreference(look, helper.listPreference(
                str("piko_glass_tint"),
                str("piko_glass_tint_desc"),
                Settings.GLASS_TINT
        ));
        addPreference(look, helper.availableWhen(
                helper.switchPreference(
                        str("piko_glass_tilt_light"),
                        str("piko_glass_tilt_light_desc"),
                        Settings.GLASS_TILT_LIGHT
                ),
                () -> !SharedPref.getBooleanPref(Settings.GLASS_SOLID)
        ));
        addPreference(look, helper.listPreference(
                str("piko_glass_height"),
                str("piko_glass_height_desc"),
                Settings.GLASS_PILL_HEIGHT
        ));
        addPreference(look, helper.listPreference(
                str("piko_glass_side_margin"),
                str("piko_glass_side_margin_desc"),
                Settings.GLASS_SIDE_MARGIN
        ));
        addPreference(look, helper.listPreference(
                str("piko_glass_roundness"),
                str("piko_glass_roundness_desc"),
                Settings.GLASS_ROUNDNESS
        ));

        if (SettingsStatus.reelSeekBar) {
            PreferenceCategory seekbar = addCategory(str("piko_glass_cat_seekbar"));
            addPreference(seekbar, helper.listPreference(
                    str("piko_reel_seek_bar_offset"),
                    str("piko_reel_seek_bar_offset_desc"),
                    Settings.REEL_SEEK_BAR_OFFSET_DP
            ));
            addPreference(seekbar, helper.listPreference(
                    str("piko_reel_seek_bar_touch_height"),
                    str("piko_reel_seek_bar_touch_height_desc"),
                    Settings.REEL_SEEK_BAR_TOUCH_HEIGHT
            ));
        }
    }

    public void buildFragmentForSearch(String fragmentName, List<Flag> flags) {
        if (RecommendedFlagsScreen.isFlagsScreen(fragmentName)) {
            RecommendedFlagsScreen.build(context, screen, fragmentName, true, flags);
        } else {
            buildFragment(fragmentName);
        }
    }

    void addPreference(Preference pref) {
        addPreference(null, pref);
    }

    private void addPreference(PreferenceCategory category, Preference pref) {
        if (category != null) {
            category.addPreference(pref);
        } else {
            screen.addPreference(pref);
        }
    }

    private PreferenceCategory addCategory(String title) {
        CategoryPref preferenceCategory = new CategoryPref(context);
        preferenceCategory.setFirstCategory(screen.getPreferenceCount() == 0);
        preferenceCategory.setTitle(title);
        screen.addPreference(preferenceCategory);
        return preferenceCategory;
    }

    public void buildAdsSection() {
        if (!(SettingsStatus.adsSection())) return;

        if (SettingsStatus.disableAds) {
            addPreference(
                    helper.switchPreference(
                            str("piko_disable_ads"),
                            "",
                            Settings.DISABLE_ADS
                    )
            );
        }
        if (SettingsStatus.hideSuggestedContent) {
            addPreference(
                    helper.switchPreference(
                            str("piko_hide_suggested_content"),
                            str("piko_hide_suggested_content_desc"),
                            Settings.HIDE_SUGGESTED_CONTENT
                    )
            );
        }
    }

    public void buildFontSection() {
        if (SettingsStatus.customFont) {
            // Written here rather than left to the preference framework, which persists only after
            // this listener has run - FontStorage.useSystemFont() has to read the new value straight
            // away, from load() on the next start up.
            SwitchPref useSystemFont = new SwitchPref(context);
            useSystemFont.setTitle(str("piko_use_system_font"));
            useSystemFont.setSummary(str("piko_use_system_font_desc"));
            useSystemFont.setKey(Settings.USE_SYSTEM_FONT.key);
            useSystemFont.setPersistent(false);
            useSystemFont.setChecked(FontStorage.useSystemFont());
            useSystemFont.setOnPreferenceChangeListener((preference, newValue) -> {
                FontStorage.setUseSystemFont(Boolean.TRUE.equals(newValue));
                return true;
            });
            addPreference(useSystemFont);

            addPreference(helper.buttonPreference(
                    str("piko_pref_add_font"),
                    str("piko_pref_add_font_desc"),
                    "piko_pref_add_font"
            ));

            addPreference(helper.buttonPreference(
                    str("piko_pref_delete_font"),
                    "",
                    "piko_pref_delete_font"
            ));
        }
        if (SettingsStatus.customEmojiFont) {
            addPreference(helper.buttonPreference(
                    str("piko_pref_add_emoji"),
                    str("piko_pref_add_font_desc"),
                    "piko_pref_add_emoji"
            ));
            addPreference(helper.buttonPreference(
                    str("piko_pref_delete_emoji"),
                    "",
                    "piko_pref_delete_emoji"
            ));
        }
    }

    public void buildDeveloperSection() {
        if (!(SettingsStatus.developerOptionsSection())) return;

        if (SettingsStatus.recommendedFlags) {
            addPreference(
                    helper.buttonPreference(
                            str("piko_category_rec_flags"),
                            str("piko_category_rec_flags_desc"),
                            Constants.PIKO_FRAGMENT_REC_FLAGS
                    )
            );
        }

        if (SettingsStatus.enableDeveloperOptions) {
            addPreference(
                    helper.switchPreference(
                            str("piko_enable_dev_options"),
                            str("piko_enable_dev_options_desc"),
                            Settings.DEVELOPER_OPTIONS
                    )
            );
            addPreference(
                    helper.availableWhen(
                            helper.switchPreference(
                                    str("piko_directly_open_metaconfig"),
                                    str("piko_directly_open_metaconfig_desc"),
                                    Settings.DIRECTLY_OPEN_METACONFIG
                            ),
                            () -> SharedPref.getBooleanPref(Settings.DEVELOPER_OPTIONS)
                    )
            );
            addPreference(
                    helper.buttonPreference(
                            str("piko_export_dev_overrides"),
                            "",
                            "piko_export_dev_overrides"
                    )
            );
            addPreference(
                    helper.buttonPreference(
                            str("piko_import_dev_overrides"),
                            "",
                            "piko_import_dev_overrides"
                    )
            );
            addPreference(
                    helper.buttonPreference(
                            str("piko_import_id_mapping"),
                            "",
                            "piko_import_id_mapping"
                    )
            );
            addPreference(
                    helper.buttonPreference(
                            str("piko_download_id_mapping"),
                            "",
                            "piko_download_id_mapping"
                    )
            );

            if(Pref.pikoDebug()) {
                addPreference(
                        helper.buttonPreference(
                                str("piko_export_experiment_list"),
                                "",
                                "piko_export_experiment_list"
                        )
                );

                addPreference(
                        helper.buttonPreference(
                                str("piko_export_experiment_mappings"),
                                "",
                                "piko_export_experiment_mappings"
                        )
                );
            }
        }
    }

    public void buildLocalPlusSection() {
        java.util.List<android.preference.TwoStatePreference> switches = new java.util.ArrayList<>();
        PreferenceCategory stories = addCategory(str("piko_plus_cat_stories"));
        addPlusSwitch(stories, switches, "piko_plus_story_peek", Settings.PLUS_STORY_PEEK);
        addPlusSwitch(stories, switches, "piko_plus_story_fonts", Settings.PLUS_STORY_FONTS);
        addPlusSwitch(stories, switches, "piko_plus_silent_highlight", Settings.PLUS_SILENT_HIGHLIGHT);
        addPlusSwitch(stories, switches, "piko_plus_viewer_search", Settings.PLUS_VIEWER_SEARCH);
        addPlusSwitch(stories, switches, "piko_plus_audience_lists", Settings.PLUS_AUDIENCE_LISTS);
        addPlusSwitch(stories, switches, "piko_plus_super_like", Settings.PLUS_SUPER_LIKE);
        PreferenceCategory messages = addCategory(str("piko_plus_cat_messages"));
        addPlusSwitch(messages, switches, "piko_plus_message_peek", Settings.PLUS_MESSAGE_PEEK);
        addPlusSwitch(messages, switches, "piko_plus_chat_fonts", Settings.PLUS_CHAT_FONTS);
        PreferenceCategory general = addCategory(str("piko_plus_cat_general"));
        addPlusSwitch(general, switches, "piko_plus_silent_profile", Settings.PLUS_SILENT_PROFILE);
        addPlusSwitch(general, switches, "piko_plus_bio_font", Settings.PLUS_BIO_FONT);
        addPlusSwitch(general, switches, "piko_plus_app_icons", Settings.PLUS_APP_ICONS);
        PreferenceCategory actions = addCategory(str("piko_plus_cat_actions"));
        addPlusAction(actions, "piko_plus_all_on", () -> {
            for (android.preference.TwoStatePreference s : switches) s.setChecked(true);
        });
        addPlusAction(actions, "piko_plus_all_off", () -> {
            for (android.preference.TwoStatePreference s : switches) s.setChecked(false);
        });
        addPlusAction(actions, "piko_plus_restart",
                () -> app.morphe.extension.instagram.utils.InstaUtils.restartApp(context));
    }

    private void addPlusSwitch(PreferenceCategory category,
                               java.util.List<android.preference.TwoStatePreference> switches,
                               String name, app.morphe.extension.instagram.settings.BooleanSetting setting) {
        Preference preference = helper.switchPreference(str(name), str(name + "_desc"), setting);
        switches.add((android.preference.TwoStatePreference) preference);
        addPreference(category, preference);
    }

    private void addPlusAction(PreferenceCategory category, String name, Runnable action) {
        Preference preference = new Preference(context);
        preference.setTitle(str(name));
        preference.setOnPreferenceClickListener(p -> {
            action.run();
            return true;
        });
        addPreference(category, preference);
    }

    public void dmSection() {
        if (!(SettingsStatus.dmSection())) return;

        if (SettingsStatus.disableDisappearingMessagesGesture) {
            addPreference(
                    helper.switchPreference(
                            str("piko_disable_disappearing_messages_gesture"),
                            str("piko_disable_disappearing_messages_gesture_desc"),
                            Settings.DISABLE_DISAPPEARING_MESSAGES_GESTURE
                    )
            );
        }

        if (SettingsStatus.sendKeyboardGifs) {
            addPreference(
                    helper.switchPreference(
                            str("piko_send_keyboard_gifs"),
                            str("piko_send_keyboard_gifs_desc"),
                            Settings.SEND_KEYBOARD_GIFS
                    )
            );
        }

        if (SettingsStatus.notesCustomTextColor) {
            addPreference(
                    helper.switchPreference(
                            str("piko_enable_notes_custom_text_color"),
                            str("piko_enable_notes_custom_text_color_desc"),
                            Settings.ENABLE_NOTES_CUSTOM_TEXT_COLOR
                    )
            );
        }

        if (SettingsStatus.unlimitedReplaysOnEphemeralMedia) {
            addPreference(
                    helper.switchPreference(
                            str("piko_unlimited_replays"),
                            str("piko_unlimited_replays_desc"),
                            Settings.UNLIMITED_REPLAYS
                    )
            );
            addPreference(
                    helper.switchPreference(
                            str("piko_ephemeral_caption"),
                            str("piko_ephemeral_caption_desc"),
                            Settings.EPHEMERAL_MEDIA_CAPTION
                    )
            );
        }

        if (SettingsStatus.markChatAsRead) {
            addPreference(
                    helper.switchPreference(
                            str("piko_enable_mark_chat_as_read"),
                            str("piko_enable_mark_chat_as_read_desc"),
                            Settings.ENABLE_MARK_CHAT_AS_READ
                    )
            );
        }

        if (SettingsStatus.inboxLock) {
            addPreference(
                    helper.switchPreference(
                            str("piko_inbox_lock"),
                            str("piko_inbox_lock_desc"),
                            Settings.INBOX_LOCK
                    )
            );
            addPreference(
                    helper.availableWhen(
                            helper.switchPreference(
                                    str("piko_inbox_lock_notifications"),
                                    str("piko_inbox_lock_notifications_desc"),
                                    Settings.INBOX_LOCK_NOTIFICATIONS
                            ),
                            () -> SharedPref.getBooleanPref(Settings.INBOX_LOCK)
                    )
            );
        }

        if (SettingsStatus.hiddenChats) {
            addPreference(
                    helper.switchPreference(
                            str("piko_hidden_chats"),
                            str("piko_hidden_chats_desc"),
                            Settings.HIDDEN_CHATS
                    )
            );
            addPreference(
                    helper.availableWhen(
                            helper.buttonPreference(
                                    str("piko_view_hidden_chats"),
                                    "",
                                    "view_hidden_chats"
                            ),
                            () -> SharedPref.getBooleanPref(Settings.HIDDEN_CHATS)
                    )
            );
            addPreference(
                    helper.availableWhen(
                            helper.switchPreference(
                                    str("piko_hidden_chats_mute"),
                                    str("piko_hidden_chats_mute_desc"),
                                    Settings.HIDDEN_CHATS_MUTE
                            ),
                            () -> SharedPref.getBooleanPref(Settings.HIDDEN_CHATS)
                    )
            );
        }

        if (SettingsStatus.saveDeletedMessages) {
            addPreference(
                    helper.switchPreference(
                            str("piko_save_deleted_messages"),
                            str("piko_save_deleted_messages_desc"),
                            Settings.SAVE_DELETED_MESSAGES
                    )
            );
            addPreference(
                    helper.availableWhen(
                            helper.switchPreference(
                                    str("piko_show_deleted_messages_in_chat"),
                                    str("piko_show_deleted_messages_in_chat_desc"),
                                    Settings.SHOW_DELETED_MESSAGES_IN_CHAT
                            ),
                            () -> SharedPref.getBooleanPref(Settings.SAVE_DELETED_MESSAGES)
                    )
            );
            addPreference(
                    helper.buttonPreference(
                            str("piko_view_deleted_messages"),
                            "",
                            "view_deleted_messages"
                    )
            );
        }

        if (SettingsStatus.chatMediaWalk) {
            addPreference(
                    helper.switchPreference(
                            str("piko_swipe_chat_media"),
                            str("piko_swipe_chat_media_desc"),
                            Settings.SWIPE_CHAT_MEDIA
                    )
            );
        }

        if (SettingsStatus.chatReels) {
            addPreference(
                    helper.switchPreference(
                            str("piko_swipe_chat_reels"),
                            str("piko_swipe_chat_reels_desc"),
                            Settings.SWIPE_CHAT_REELS
                    )
            );
            addPreference(
                    helper.availableWhen(
                            helper.switchPreference(
                                    str("piko_stop_after_chat_reels"),
                                    str("piko_stop_after_chat_reels_desc"),
                                    Settings.STOP_AFTER_CHAT_REELS
                            ),
                            () -> SharedPref.getBooleanPref(Settings.SWIPE_CHAT_REELS)
                    )
            );
            addPreference(
                    helper.availableWhen(
                            helper.switchPreference(
                                    str("piko_only_received_chat_reels"),
                                    str("piko_only_received_chat_reels_desc"),
                                    Settings.ONLY_RECEIVED_CHAT_REELS
                            ),
                            () -> SharedPref.getBooleanPref(Settings.SWIPE_CHAT_REELS)
                    )
            );
            addPreference(
                    helper.availableWhen(
                            helper.switchPreference(
                                    str("piko_messages_after_chat_reels"),
                                    str("piko_messages_after_chat_reels_desc"),
                                    Settings.MESSAGES_AFTER_CHAT_REELS
                            ),
                            () -> SharedPref.getBooleanPref(Settings.SWIPE_CHAT_REELS)
                    )
            );
            addPreference(
                    helper.switchPreference(
                            str("piko_block_chat_reels"),
                            str("piko_block_chat_reels_desc"),
                            Settings.BLOCK_CHAT_REELS
                    )
            );
        }

        PortedFeatures.addRows(this, helper, context, PortedFeatures.Page.DM);
    }

    public void ghostSection() {
        if (!(SettingsStatus.ghostSection())) return;

        addPreference(
                helper.switchPreference(
                        str("piko_turn_on_all_ghost_modes"),
                        "",
                        Settings.TURN_ON_ALL_GHOST_MODES
                )
        );

        if (SettingsStatus.viewStoriesAnonymously) {
            addPreference(
                    helper.switchPreference(
                            str("piko_view_stories_anonymously"),
                            "",
                            Settings.VIEW_STORIES_ANONYMOUSLY
                    )
            );
        }
        if (SettingsStatus.pauseReelsWatchHistory) {
            addPreference(
                    helper.switchPreference(
                            str("piko_pause_reels_watch_history"),
                            "",
                            Settings.PAUSE_REELS_WATCH_HISTORY
                    )
            );
        }
        if (SettingsStatus.viewLiveAnonymously) {
            addPreference(
                    helper.switchPreference(
                            str("piko_view_live_anonymously"),
                            "",
                            Settings.VIEW_LIVE_ANONYMOUSLY
                    )
            );
        }
        if (SettingsStatus.disableTypingStatus) {
            addPreference(
                    helper.switchPreference(
                            str("piko_disable_typing_status"),
                            "",
                            Settings.DISABLE_TYPING_STATUS
                    )
            );
        }
        if (SettingsStatus.disableScreenshotDetection) {
            addPreference(
                    helper.switchPreference(
                            str("piko_disable_screenshot_detection"),
                            "",
                            Settings.DISABLE_SCREENSHOT_DETECTION
                    )
            );
        }
        if (SettingsStatus.viewDmAnonymously) {
            addPreference(
                    helper.switchPreference(
                            str("piko_view_dm_anonymously"),
                            str("piko_view_dm_anonymously_desc"),
                            Settings.VIEW_DM_ANONYMOUSLY
                    )
            );
        }
        if (SettingsStatus.markAsReadAfterReply) {
            addPreference(
                    helper.availableWhen(
                            helper.switchPreference(
                                    str("piko_mark_as_read_after_reply"),
                                    str("piko_mark_as_read_after_reply_desc"),
                                    Settings.MARK_AS_READ_AFTER_REPLY
                            ),
                            () -> SharedPref.getBooleanPref(Settings.VIEW_DM_ANONYMOUSLY)
                                    || SharedPref.getBooleanPref(Settings.TURN_ON_ALL_GHOST_MODES)
                    )
            );
        }

    }

    public void linksSection() {
        if (!(SettingsStatus.linksSection())) return;

        // Older versions of Android ask which app to use instead.
        if (android.os.Build.VERSION.SDK_INT >= 31) {
            addPreference(
                    helper.buttonPreference(
                            str("piko_open_instagram_links"),
                            str("piko_open_instagram_links_desc"),
                            "piko_open_instagram_links"
                    )
            );
        }
        if (SettingsStatus.openLinksExternally) {
            addPreference(
                    helper.switchPreference(
                            str("piko_open_links_externally"),
                            str("piko_open_links_externally_desc"),
                            Settings.OPEN_LINKS_EXTERNALLY
                    )
            );
        }
        if (SettingsStatus.sanitizeShareLinks) {
            addPreference(
                    helper.switchPreference(
                            str("piko_sanitize_share_links"),
                            "",
                            Settings.SANITIZE_SHARE_LINKS
                    )
            );
        }
        if (SettingsStatus.customSharingDomain) {
            addPreference(
                    helper.listPreference(
                            str("piko_embed_viewer_provider"),
                            str("piko_embed_viewer_provider_desc"),
                            Settings.EMBED_VIEWER_PROVIDER
                    )
            );
            addPreference(
                    helper.availableWhen(
                            helper.editTextPreference(
                                    str("piko_custom_sharing_domain"),
                                    Links.customSharingDomainSummary(Pref.customSharingDomain()),
                                    Settings.CUSTOM_SHARING_DOMAIN
                            ),
                            () -> {
                                String provider = Pref.embedViewerProvider();
                                return provider.isEmpty() || "none".equals(provider) || "custom".equals(provider);
                            }
                    )
            );
        }
    }

    public void distractionFreeSection() {
        if (!(SettingsStatus.distractionFreeSection())) return;

        if (SettingsStatus.focusLock) {
            addPreference(
                    helper.buttonPreference(
                            str("piko_focus_lock"),
                            FocusLock.statusSummary(),
                            Constants.PIKO_FRAGMENT_FOCUS_LOCK
                    )
            );
        }

        if (SettingsStatus.disableStories) {
            addLockableSwitch(
                    str("piko_disable_stories"),
                    "",
                    Settings.DISABLE_STORIES
            );
        }
        if (SettingsStatus.hideStoriesTray) {
            addLockableSwitch(
                    str("piko_hide_stories_tray"),
                    str("piko_hide_stories_tray_desc"),
                    Settings.HIDE_STORIES_TRAY
            );
        }
        if (SettingsStatus.hideHiddenRequests) {
            addLockableSwitch(
                    str("piko_hide_hidden_requests"),
                    str("piko_hide_hidden_requests_desc"),
                    Settings.HIDE_HIDDEN_REQUESTS
            );
        }
        if (SettingsStatus.disableHighlights) {
            addLockableSwitch(
                    str("piko_disable_highlights"),
                    "",
                    Settings.DISABLE_HIGHLIGHTS
            );
        }
        if (SettingsStatus.hideNotesTray) {
            addLockableSwitch(
                    str("piko_hide_notes_tray"),
                    str("piko_hide_notes_tray_desc"),
                    Settings.HIDE_NOTES_TRAY
            );
        }
        if (SettingsStatus.disableExplore) {
            addLockableSwitch(
                    str("piko_disable_explore"),
                    "",
                    Settings.DISABLE_EXPLORE
            );
        }
        if (SettingsStatus.disableComments) {
            addLockableSwitch(
                    str("piko_disable_comments"),
                    "",
                    Settings.DISABLE_COMMENTS
            );
        }
        if (SettingsStatus.hideFeedPosts) {
            addPreference(
                    helper.switchPreference(
                            str("piko_hide_feed_posts"),
                            str("piko_hide_feed_posts_desc"),
                            Settings.HIDE_FEED_POSTS
                    )
            );
        }
        if (SettingsStatus.limitFollowingFeed) {
            addLockableSwitch(
                    str("piko_limit_following_feed"),
                    str("piko_limit_following_feed_desc"),
                    Settings.LIMIT_FOLLOWING_FEED
            );
        }
        if (SettingsStatus.disableDiscoverPeople || SettingsStatus.recommendedFlags) {
            BooleanSetting setting = Settings.hideSuggestedAccounts();
            SwitchPref hideSuggested = new SwitchPref(context);
            hideSuggested.setKey(setting.key);
            hideSuggested.setTitle(str("piko_disable_discover_people"));
            // A framework default would be saved on first display and outlive this patch configuration.
            hideSuggested.setChecked(setting.defaultValue);
            addPreference(hideSuggested);
        }
        if (SettingsStatus.disableReelsScrolling) {
            addLockableSwitch(
                    str("piko_disable_reels_scrolling"),
                    str("piko_disable_reels_scrolling_desc"),
                    Settings.DISABLE_REELS_SCROLLING
            );
        }
        if (SettingsStatus.disableSwipeToCreate) {
            addLockableSwitch(
                    str("piko_disable_swipe_to_create"),
                    str("piko_disable_swipe_to_create_desc"),
                    Settings.DISABLE_SWIPE_TO_CREATE
            );
        }
        if (SettingsStatus.hideGroupCreationOnSharesheet) {
            addLockableSwitch(
                    str("piko_hide_group_creation_button_on_sharesheet"),
                    "",
                    Settings.HIDE_GROUP_CREATION_BUTTON_ON_SHARESHEET
            );
        }
        if (SettingsStatus.hideMetaAi) {
            addPreference(
                    helper.switchPreference(
                            str("piko_hide_meta_ai"),
                            str("piko_hide_meta_ai_desc"),
                            Settings.HIDE_META_AI
                    )
            );
        }
        if (SettingsStatus.hideReelsFollowButton) {
            addLockableSwitch(
                    str("piko_hide_reels_follow_button"),
                    str("piko_hide_reels_follow_button_desc"),
                    Settings.HIDE_REELS_FOLLOW_BUTTON
            );
        }
        if (SettingsStatus.hideLikes) {
            addPreference(
                    helper.multiSelectListPref(
                            str("piko_hide_likes"),
                            "",
                            Settings.HIDE_LIKE_BUTTON_SURFACES
                    )
            );
        }
        if (SettingsStatus.hideShareButton) {
            addPreference(
                    helper.multiSelectListPref(
                            str("piko_hide_share_button"),
                            "",
                            Settings.HIDE_SHARE_BUTTON_SURFACES
                    )
            );
        }
        if (SettingsStatus.hideSaveButtons) {
            addPreference(
                    helper.multiSelectListPref(
                            str("piko_hide_save_buttons"),
                            "",
                            Settings.HIDE_SAVE_BUTTON_SURFACES
                    )
            );
        }
        if (SettingsStatus.hideReshareButton) {
            addPreference(
                    helper.multiSelectListPref(
                            str("piko_hide_reshare_button"),
                            "",
                            Settings.HIDE_RESHARE_BUTTON_SURFACES
                    )
            );
        }
        if (SettingsStatus.disableVideoAutoplay) {
            addPreference(
                    helper.switchPreference(
                            str("piko_disable_video_autoplay"),
                            "",
                            Settings.DISABLE_VIDEO_AUTOPLAY
                    )
            );
        }
        if (SettingsStatus.disableDoubleTapLike) {
            addLockableSwitch(
                    str("piko_disable_double_tap_like_post"),
                    "",
                    Settings.DISABLE_DOUBLE_TAP_LIKE_POST
            );

            addLockableSwitch(
                    str("piko_disable_double_tap_like_reel"),
                    "",
                    Settings.DISABLE_DOUBLE_TAP_LIKE_REEL
            );

            addLockableSwitch(
                    str("piko_disable_double_tap_like_comment"),
                    "",
                    Settings.DISABLE_DOUBLE_TAP_LIKE_COMMENT
            );

            addLockableSwitch(
                    str("piko_disable_double_tap_like_message"),
                    "",
                    Settings.DISABLE_DOUBLE_TAP_LIKE_MESSAGE
            );
        }
    }

    /** Adds a Distraction free switch, shown forced on while Focus Lock holds it. */
    private void addLockableSwitch(String title, String summary, BooleanSetting setting) {
        addPreference(
                helper.forcedSwitchPreference(
                        title,
                        summary,
                        setting,
                        FocusLock.isForced(setting),
                        str("piko_focus_lock_enforced")
                )
        );
    }

    /**
     * The picker offers only targets this build can lock. While a lock is active, its duration
     * and selected targets stay fixed so the lock cannot be weakened from this screen.
     */
    public void buildFocusLockSection() {
        if (!SettingsStatus.focusLock) return;

        boolean locked = FocusLock.isActive();

        addPreference(
                helper.buttonPreference(
                        FocusLock.buttonTitle(),
                        FocusLock.statusSummary(),
                        "piko_focus_lock_action"
                )
        );

        FocusLockDurationPreference duration = new FocusLockDurationPreference(context);
        duration.setTitle(str("piko_focus_lock_duration"));
        duration.setEnabled(!locked);
        addPreference(duration);

        PreferenceCategory targets = addCategory(str("piko_focus_lock_targets"));
        for (FocusLockTargets.Target target : FocusLockTargets.available()) {
            Preference pref = helper.switchPreference(
                    str(target.titleKey),
                    target.summaryKey == null ? "" : str(target.summaryKey),
                    Pref.focusLockSelection(target.key)
            );
            if (locked && pref instanceof SwitchPref) {
                ((SwitchPref) pref).setSwitchInteractionEnabled(false);
            }
            addPreference(targets, pref);
        }
    }

    private void buildAppearanceSection() {
        if (SettingsStatus.canChangeAppIcon(context)) {
            addPreference(new AppIconPreference(context));
        }
        if (MaterialYouTheme.isAmoledAvailable()) {
            addPreference(
                    helper.availableWhen(
                            helper.switchPreference(
                                    str("piko_amoled_title"),
                                    "",
                                    Settings.AMOLED_THEME
                            ),
                            () -> MaterialYouTheme.canEnableAmoled(context)
                    )
            );
        }
        if (MaterialYouTheme.isMaterialYouAvailable()) {
            addPreference(
                    helper.switchPreference(
                            str("piko_material_you_title"),
                            "",
                            Settings.MATERIAL_YOU_THEME
                    )
            );
        }
        if (SettingsStatus.fontSection()) {
            addPreference(
                    helper.buttonPreference(
                            str("piko_category_font"),
                            "",
                            Constants.PIKO_FRAGMENT_FONT
                    )
            );
        }
        if (SettingsStatus.changeLikeAnimation) {
            addPreference(
                    helper.listPreference(
                            str("piko_change_like_animation"),
                            str("piko_change_like_animation_desc"),
                            Settings.CHANGE_LIKE_ANIMATION
                    )
            );
        }
        if (SettingsStatus.removeEmptyBottomSpace) {
            addPreference(
                    helper.switchPreference(
                            str("piko_remove_empty_bottom_space"),
                            "",
                            Settings.REMOVE_EMPTY_BOTTOM_SPACE
                    )
            );
        }
        if (SettingsStatus.glassNavigationBar) {
            addPreference(
                    helper.switchPreference(
                            str("piko_glass_navigation_bar"),
                            str("piko_glass_navigation_bar_desc"),
                            Settings.GLASS_NAVIGATION_BAR
                    )
            );
            addPreference(
                    helper.availableWhen(
                            helper.buttonPreference(
                                    str("piko_glass_navigation_bar_customize"),
                                    str("piko_glass_navigation_bar_customize_desc"),
                                    Constants.PIKO_FRAGMENT_GLASS_NAVIGATION_BAR
                            ),
                            () -> SharedPref.getBooleanPref(Settings.GLASS_NAVIGATION_BAR)
                    )
            );
        }
    }

    private void buildProfileSection() {
        if (SettingsStatus.followBackIndicator) {
            addPreference(
                    helper.switchPreference(
                            str("piko_follow_back_indicator"),
                            str("piko_follow_back_indicator_desc"),
                            Settings.FOLLOW_BACK_INDICATOR
                    )
            );
        }
        if (SettingsStatus.followBackIndicator || SettingsStatus.followListNonFollowerBadge) {
            addPreference(
                    helper.availableWhen(
                            helper.switchPreference(
                                    str("piko_fbi_color_indicator"),
                                    "",
                                    Settings.FOLLOW_BACK_COLOR_INDICATOR
                            ),
                            () -> (SettingsStatus.followBackIndicator
                                    && SharedPref.getBooleanPref(Settings.FOLLOW_BACK_INDICATOR))
                                    || (SettingsStatus.followListNonFollowerBadge
                                    && SharedPref.getBooleanPref(Settings.FOLLOW_LIST_NON_FOLLOWER_BADGE))
                    )
            );
        }
        if (SettingsStatus.followListNonFollowerBadge) {
            addPreference(
                    helper.switchPreference(
                            str("piko_follow_list_non_follower_badge"),
                            str("piko_follow_list_non_follower_badge_desc"),
                            Settings.FOLLOW_LIST_NON_FOLLOWER_BADGE
                    )
            );
        }

        PortedFeatures.addRows(this, helper, context, PortedFeatures.Page.PROFILE);
    }

    private void buildPostsSection() {
        if (SettingsStatus.moreOptionsOnPost) {
            addPreference(
                    helper.switchPreference(
                            str("piko_enable_more_options_on_post"),
                            str("piko_enable_more_options_on_post_desc"),
                            Settings.ENABLE_MORE_OPTIONS_ON_POST
                    )
            );
        }
        if (SettingsStatus.improveImageViewing) {
            addPreference(
                    helper.switchPreference(
                            str("piko_improve_image_viewing"),
                            str("piko_improve_image_viewing_desc"),
                            Settings.IMPROVE_IMAGE_VIEWING
                    )
            );
        }
        if (SettingsStatus.copyCommentButton) {
            addPreference(
                    helper.switchPreference(
                            str("piko_copy_comment"),
                            str("piko_copy_comment_desc"),
                            Settings.COMMENT_COPY_BUTTON
                    )
            );
        }
        if (SettingsStatus.commentTapNoReply) {
            addPreference(
                    helper.switchPreference(
                            str("piko_comment_tap_no_reply"),
                            str("piko_comment_tap_no_reply_desc"),
                            Settings.COMMENT_TAP_NO_REPLY
                    )
            );
        }
        if (SettingsStatus.roundedPostCorners) {
            addPreference(
                    helper.switchPreference(
                            str("piko_rounded_post_corners"),
                            str("piko_rounded_post_corners_desc"),
                            Settings.ROUNDED_POST_CORNERS
                    )
            );
        }
        if (SettingsStatus.carouselPeek) {
            addPreference(
                    helper.switchPreference(
                            str("piko_carousel_peek"),
                            str("piko_carousel_peek_desc"),
                            Settings.CAROUSEL_PEEK
                    )
            );
        }

        PortedFeatures.addRows(this, helper, context, PortedFeatures.Page.POSTS);
    }

    private void buildReelsSection() {
        if (SettingsStatus.reelsComfort) {
            addPreference(helper.switchPreference(
                    str("piko_reels_edge_gestures"),
                    str("piko_reels_edge_gestures_desc"),
                    Settings.REELS_EDGE_GESTURES
            ));
            addPreference(helper.switchPreference(
                    str("piko_reels_clean_view"),
                    str("piko_reels_clean_view_desc"),
                    Settings.REELS_CLEAN_VIEW
            ));
            addPreference(helper.switchPreference(
                    str("piko_reels_auto_scroll"),
                    str("piko_reels_auto_scroll_desc"),
                    Settings.REELS_AUTO_SCROLL
            ));
        }
        if (SettingsStatus.resumeReelsAfterScrolling) {
            addPreference(helper.switchPreference(
                    str("piko_resume_reels_after_scrolling"),
                    str("piko_resume_reels_after_scrolling_desc"),
                    Settings.RESUME_REELS_AFTER_SCROLLING
            ));
        }
        if (SettingsStatus.findReelOrigin) {
            addPreference(helper.switchPreference(
                    str("piko_find_reel_origin"),
                    str("piko_find_reel_origin_desc"),
                    Settings.FIND_REEL_ORIGIN
            ));
            addPreference(helper.switchPreference(
                    str("piko_find_reel_origin_on_tap"),
                    str("piko_find_reel_origin_on_tap_desc"),
                    Settings.FIND_REEL_ORIGIN_ON_TAP
            ));
        }
        if (SettingsStatus.hideReelsCommentBar) {
            addPreference(helper.switchPreference(
                    str("piko_hide_reels_comment_bar"),
                    str("piko_hide_reels_comment_bar_desc"),
                    Settings.HIDE_REELS_COMMENT_BAR
            ));
        }
        if (SettingsStatus.reelSeekBar) {
            addPreference(helper.switchPreference(
                    str("piko_reel_seek_bar"),
                    str("piko_reel_seek_bar_desc"),
                    Settings.REEL_SEEK_BAR
            ));
            addPreference(helper.switchPreference(
                    str("piko_reel_seek_bar_thumb"),
                    str("piko_reel_seek_bar_thumb_desc"),
                    Settings.REEL_SEEK_BAR_THUMB
            ));
            addPreference(helper.switchPreference(
                    str("piko_reel_seek_bar_photos"),
                    str("piko_reel_seek_bar_photos_desc"),
                    Settings.REEL_SEEK_BAR_PHOTOS
            ));
        }

        PortedFeatures.addRows(this, helper, context, PortedFeatures.Page.REELS);
    }

    public void buildInstantsSection() {
        if (SettingsStatus.hideCommentEmojiRow) {
            addPreference(helper.switchPreference(
                    str("piko_hide_comment_emoji_row"),
                    str("piko_hide_comment_emoji_row_desc"),
                    Settings.HIDE_COMMENT_EMOJI_ROW
            ));
        }
        if (SettingsStatus.hideInstants) {
            addPreference(
                    helper.switchPreference(
                            str("piko_hide_instants"),
                            str("piko_hide_instants_desc"),
                            Settings.HIDE_INSTANTS
                    )
            );
        }
        if (SettingsStatus.instantsDownload) {
            addPreference(
                    helper.switchPreference(
                            str("piko_instants_download"),
                            str("piko_instants_download_desc"),
                            Settings.INSTANTS_DOWNLOAD
                    )
            );
            addPreference(
                    helper.buttonPreference(
                            str("piko_view_saved_instants"),
                            "",
                            "piko_view_saved_instants"
                    )
            );
        }
    }

    public void buildDownloadSection() {
        if (SettingsStatus.dmMediaSave) {
            addPreference(
                    helper.switchPreference(
                            str("piko_dm_media_save"),
                            str("piko_dm_media_save_desc"),
                            Settings.DM_MEDIA_SAVE
                    )
            );
        }
        boolean mediaDownloads = SettingsStatus.downloadMedia || SettingsStatus.saveMediaCommentButton;
        if (mediaDownloads) {
            addInternalDownloadPreferences();
        }
        if (mediaDownloads || SettingsStatus.downloadVoiceMessage) {
            addDownloadFilePreferences(mediaDownloads);
        }
        if (!SettingsStatus.downloadWithExternalDownloader) return;

        addPreference(
                helper.switchPreference(
                        str("piko_download_with_external_downloader"),
                        "",
                        Settings.DOWNLOAD_WITH_EXTERNAL_DOWNLOADER
                )
        );
        addPreference(
                helper.availableWhen(
                        helper.editTextPreference(
                                str("piko_external_downloader_package_name"),
                                Pref.externalDownloaderPackageName(),
                                Settings.EXTERNAL_DOWNLOADER_PACKAGE_NAME
                        ),
                        () -> SharedPref.getBooleanPref(Settings.DOWNLOAD_WITH_EXTERNAL_DOWNLOADER)
                )
        );
    }

    private void addInternalDownloadPreferences() {
        addPreference(
                helper.switchPreference(
                        str("piko_enable_download"),
                        "",
                        Settings.ENABLE_DOWNLOAD
                )
        );

        if (SettingsStatus.feedDownloadButton || SettingsStatus.reelDownloadButton
                || SettingsStatus.storyDownloadButton) {
            addPreference(
                    helper.availableWhen(
                            new DownloadButtonPreference(context),
                            () -> SharedPref.getBooleanPref(Settings.ENABLE_DOWNLOAD)
                    )
            );
        }
        if (SettingsStatus.saveMediaCommentButton) {
            addPreference(
                    helper.switchPreference(
                            str("piko_save_media_comment"),
                            str("piko_save_media_comment_desc"),
                            Settings.COMMENT_SAVE_MEDIA_BUTTON
                    )
            );
        }

        if (SettingsStatus.downloadMedia) {
            addPreference(
                    helper.switchPreference(
                            str("piko_enable_direct_download"),
                            str("piko_enable_direct_download_desc"),
                            Settings.ENABLE_DIRECT_DOWNLOAD
                    )
            );
        }

        addPreference(
                helper.switchPreference(
                        str("piko_download_username_folder"),
                        str("piko_download_username_folder_desc"),
                        Settings.DOWNLOAD_USERNAME_FOLDER
                )
        );

        addPreference(
                helper.switchPreference(
                        str("piko_prefer_dash_format"),
                        str("piko_prefer_dash_format_desc"),
                        Settings.PREFER_DASH_FORMAT
                )
        );

        addPreference(
                helper.availableWhen(
                        helper.switchPreference(
                                str("piko_dash_audio_aac_lc"),
                                str("piko_dash_audio_aac_lc_desc"),
                                Settings.DASH_AUDIO_AAC_LC
                        ),
                        () -> SharedPref.getBooleanPref(Settings.PREFER_DASH_FORMAT)
                )
        );

        addPreference(
                helper.switchPreference(
                        str("piko_embed_download_metadata"),
                        str("piko_embed_download_metadata_desc"),
                        Settings.EMBED_DOWNLOAD_METADATA
                )
        );
    }

    private void addDownloadFilePreferences(boolean showNameTemplate) {
        addPreference(
                helper.listPreference(
                        str("piko_download_conflict_policy"),
                        str("piko_download_conflict_policy_desc"),
                        Settings.DOWNLOAD_CONFLICT_POLICY
                )
        );

        if (showNameTemplate) {
            addPreference(
                    helper.downloadFileNameTemplatePreference(
                            str("piko_download_file_name_template"),
                            Pref.downloadFileNameTemplate(),
                            Settings.DOWNLOAD_FILE_NAME_TEMPLATE
                    )
            );
        }

        addPreference(
                helper.buttonPreference(
                        str("piko_download_set_path"),
                        StorageUtils.getCustomPathForDisplay(),
                        "piko_download_set_path"
                )
        );

    }

    public void buildActionBarSection() {

        addPreference(
                helper.multiSelectListPref(
                        str("piko_action_bar_main_feed"),
                        "",
                        Settings.ACTION_BAR_MAIN_FEED
                )
        );

        addPreference(
                helper.multiSelectListPref(
                        str("piko_action_bar_user_profile"),
                        "",
                        Settings.ACTION_BAR_USER_PROFILE
                )
        );

        addPreference(
                helper.multiSelectListPref(
                        str("piko_action_bar_inbox"),
                        "",
                        Settings.ACTION_BAR_INBOX
                )
        );

        addPreference(
                helper.multiSelectListPref(
                        str("piko_action_bar_chat"),
                        str("piko_action_bar_chat_desc"),
                        Settings.ACTION_BAR_CHAT
                )
        );
    }

    public void filterContentSection() {
        if(!SettingsStatus.filterContentSection()) return;

        if(SettingsStatus.storyFilters) {
            PreferenceCategory category = addCategory(str("piko_filter_story"));

            addPreference(
                    category,
                    helper.multiSelectListPref(
                            str("piko_filter_story_types_to_hide"),
                            "",
                            Settings.FILTER_STORY_BY_TYPE
                    )
            );

            addPreference(
                    category,
                    helper.multiSelectListPref(
                            str("piko_filter_story_user_types_to_hide"),
                            "",
                            Settings.FILTER_STORY_BY_USER_TYPE
                    )
            );

            addPreference(category, new StoryItemCountPreference(context, Settings.FILTER_STORY_MIN_STORY_ITEMS,
                    str("piko_filter_story_minimum_item_count"), str("piko_filter_story_minimum_item_count_desc")));
            addPreference(category, new StoryItemCountPreference(context, Settings.FILTER_STORY_MAX_STORY_ITEMS,
                    str("piko_filter_story_maximum_item_count"), str("piko_filter_story_maximum_item_count_desc")));
        }
    }

    public void buildNavigationSection() {
        if (!(SettingsStatus.hideNavigationButtons)) return;

        addPreference(
                helper.navigationBarPreference(
                        str("piko_navigation_tabs_title"),
                        str("piko_navigation_tabs_summary")
                )
        );

        addPreference(
                helper.navigationStartupPreference(
                        str("piko_navigation_startup_tab"),
                        str("piko_navigation_startup_tab_summary")
                )
        );
    }

    public void aboutSection(TreeMap<String, Boolean> flags) {

        String appVersionText = String.format(str("piko_app_version"), Utils.getAppVersionName());
        String patchVersionText = String.format(str("piko_patch_version"), Utils.getPatchesReleaseVersion());

        addPreference(
                helper.buttonPreference(
                        appVersionText,
                        "",
                        Constants.PIKO_APP_VERSION_PREFERENCE
                )
        );

        addPreference(
                helper.buttonPreference(
                        patchVersionText,
                        "",
                        Constants.PIKO_PATCH_VERSION_PREFERENCE
                )
        );

        addPreference(
                helper.buttonPreference(
                        str("piko_export_pref"),
                        "",
                        "piko_export_pref"
                )
        );

        addPreference(
                helper.buttonPreference(
                        str("piko_import_pref"),
                        "",
                        "piko_import_pref"
                )
        );

        addPreference(
                helper.buttonPreference(
                        str("piko_apply_restart"),
                        "",
                        "piko_apply_restart"
                )
        );

        addPreference(
                helper.buttonPreference(
                        str("piko_reset_pref"),
                        "",
                        "piko_reset_pref"
                )
        );

        addPreference(
                helper.switchPreference(
                        str("piko_debug"),
                        str("piko_debug_desc"),
                        Settings.PIKO_DEBUG
                )
        );

        PreferenceCategory category = addCategory(str("piko_patch_info_title"));
        category.setKey(Constants.PIKO_PATCH_INFO_PREFERENCE_CATEGORY);
        String enabledStr = str("piko_patch_enabled");
        String disabledStr = str("piko_patch_disabled");

        for (Map.Entry<String, Boolean> entry : flags.entrySet()) {
            String resName = entry.getKey();
            boolean sts = (boolean) entry.getValue();
            String status = sts ? enabledStr : disabledStr;

            addPreference(category,
                    helper.buttonPreference(
                            resName,
                            status,
                            resName
                    )
            );
        }

    }

    public void storySection() {
        if (!SettingsStatus.storySection()) return;

        if (SettingsStatus.hideStoryFollowButton) {
            addPreference(
                    helper.switchPreference(
                            str("piko_hide_story_follow_button"),
                            str("piko_hide_story_follow_button_desc"),
                            Settings.HIDE_STORY_FOLLOW_BUTTON
                    )
            );
        }
        if (SettingsStatus.viewStoryMentions) {
            addPreference(
                    helper.switchPreference(
                            str("piko_view_story_mentions"),
                            "",
                            Settings.VIEW_STORY_MENTIONS
                    )
            );
        }
        if (SettingsStatus.disableStoryFlipping) {
            addPreference(
                    helper.switchPreference(
                            str("piko_disable_story_flipping"),
                            str("piko_disable_story_flipping_desc"),
                            Settings.DISABLE_STORY_FLIPPING
                    )
            );
        }
        if (SettingsStatus.disableStorySwipeUpReply) {
            addPreference(
                    helper.switchPreference(
                            str("piko_disable_story_swipe_up_reply"),
                            "",
                            Settings.DISABLE_STORY_SWIPE_UP_REPLY
                    )
            );
        }
        if (SettingsStatus.loopStory) {
            addPreference(
                    helper.switchPreference(
                            str("piko_loop_story"),
                            str("piko_loop_story_desc"),
                            Settings.LOOP_STORY
                    )
            );
        }
        if (SettingsStatus.customiseStoryTimestamp) {
            addPreference(
                    helper.listPreference(
                            str("piko_customise_story_timestamp"),
                            str("piko_customise_story_timestamp_desc"),
                            Settings.CUSTOMISE_STORY_TIMESTAMP
                    )
            );
        }
        if (SettingsStatus.customiseStoryRingSize) {
            addPreference(
                    new StoryRingSizePreference(context,
                            str("piko_customise_story_ring_size"),
                            str("piko_customise_story_ring_size_desc")
                    )
            );
        }
        if (SettingsStatus.fixStoryPosition) {
            addPreference(
                    helper.switchPreference(
                            str("piko_fix_story_position"),
                            str("piko_fix_story_position_desc"),
                            Settings.FIX_STORY_POSITION
                    )
            );
        }
        if (SettingsStatus.roundedStoryCorners) {
            addPreference(
                    helper.switchPreference(
                            str("piko_rounded_story_corners"),
                            str("piko_rounded_story_corners_desc"),
                            Settings.ROUNDED_STORY_CORNERS
                    )
            );
        }

        PortedFeatures.addRows(this, helper, context, PortedFeatures.Page.STORY);
    }

    private void addHomeCategory(PreferenceCategory section, String key) {
        addPreference(section, helper.categoryPreference(
                str(FragmentHook.titleKeyForFragment(key)), "", key));
    }

    public void buildSettingsPage() {
        boolean ads = SettingsStatus.adsSection();
        boolean filter = SettingsStatus.filterContentSection();
        boolean distraction = SettingsStatus.distractionFreeSection();
        boolean ghost = SettingsStatus.ghostSection();
        boolean dm = SettingsStatus.dmSection();
        boolean security = SettingsStatus.securitySection();
        boolean system = PortedFeatures.any(PortedFeatures.Page.SYSTEM);
        boolean profile = SettingsStatus.profileSection();
        boolean posts = SettingsStatus.postsSection();
        boolean reels = SettingsStatus.resumeReelsAfterScrolling
                || SettingsStatus.hideReelsCommentBar
                || SettingsStatus.reelSeekBar
                || SettingsStatus.findReelOrigin
                || PortedFeatures.any(PortedFeatures.Page.REELS);
        boolean story = SettingsStatus.storySection();
        boolean instants = SettingsStatus.instantsDownload || SettingsStatus.hideInstants;
        boolean links = SettingsStatus.linksSection();
        boolean download = SettingsStatus.downloadSection();
        boolean appearance = SettingsStatus.appearanceSection(context);
        boolean navigation = SettingsStatus.hideNavigationButtons;
        boolean developer = SettingsStatus.developerOptionsSection();

        if (ads || dm || profile || posts || reels || story || instants || links || download) {
            PreferenceCategory section = addCategory(str("piko_section_instagram"));
            if (ads) addHomeCategory(section, Constants.PIKO_FRAGMENT_ADS);
            if (dm) addHomeCategory(section, Constants.PIKO_FRAGMENT_DM);
            if (profile) addHomeCategory(section, Constants.PIKO_FRAGMENT_PROFILE);
            if (posts) addHomeCategory(section, Constants.PIKO_FRAGMENT_POSTS);
            if (reels) addHomeCategory(section, Constants.PIKO_FRAGMENT_REELS);
            if (story) addHomeCategory(section, Constants.PIKO_FRAGMENT_STORY);
            if (instants) addHomeCategory(section, Constants.PIKO_FRAGMENT_INSTANTS);
            if (links) addHomeCategory(section, Constants.PIKO_FRAGMENT_LINKS);
            if (download) addHomeCategory(section, Constants.PIKO_FRAGMENT_DOWNLOAD_MEDIA);
        }

        if (filter || distraction || ghost || security) {
            PreferenceCategory section = addCategory(str("piko_section_privacy"));
            if (filter) addHomeCategory(section, Constants.PIKO_FRAGMENT_FILTER_CONTENT);
            if (distraction) addHomeCategory(section, Constants.PIKO_FRAGMENT_DISTRACTION_FREE);
            if (ghost) addHomeCategory(section, Constants.PIKO_FRAGMENT_GHOST);
            if (security) addHomeCategory(section, Constants.PIKO_FRAGMENT_SECURITY);
        }

        PreferenceCategory app = addCategory(str("piko_section_app"));
        if (system) addHomeCategory(app, Constants.PIKO_FRAGMENT_SYSTEM);
        addHomeCategory(app, Constants.PIKO_FRAGMENT_ABOUT);

        PreferenceCategory extras = addCategory(str("piko_section_extras"));
        addHomeCategory(extras, Constants.PIKO_FRAGMENT_LOCAL_PLUS);
        if (developer) addHomeCategory(extras, Constants.PIKO_FRAGMENT_DEV_OPTIONS);

        if (appearance || navigation) {
            PreferenceCategory section = addCategory(str("piko_section_appearance"));
            if (appearance) addHomeCategory(section, Constants.PIKO_FRAGMENT_APPEARANCE);
            addHomeCategory(section, Constants.PIKO_FRAGMENT_ACTION_BAR);
            if (navigation) addHomeCategory(section, Constants.PIKO_FRAGMENT_NAV_BTNS);
        }
    }
}
