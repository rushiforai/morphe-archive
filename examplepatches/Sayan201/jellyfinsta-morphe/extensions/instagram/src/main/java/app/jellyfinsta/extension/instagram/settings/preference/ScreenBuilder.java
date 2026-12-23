/*
 * Copyright (C) 2026 Jellyfinsta / piko <https://github.com/Sayan201/jellyfinsta-morphe>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.jellyfinsta.extension.instagram.settings.preference;

import static app.jellyfinsta.extension.instagram.utils.IgStr.str;

import android.content.Context;
import android.preference.Preference;
import android.preference.PreferenceCategory;
import android.preference.PreferenceScreen;

import java.util.Map;
import java.util.TreeMap;

import app.jellyfinsta.extension.instagram.constants.Constants;
import app.jellyfinsta.extension.instagram.patches.navigation.LiquidGlassDock;
import app.jellyfinsta.extension.instagram.settings.Settings;
import app.jellyfinsta.extension.instagram.settings.SettingsRestart;
import app.jellyfinsta.extension.instagram.settings.SettingsStatus;
import app.jellyfinsta.extension.instagram.settings.SharedPref;
import app.jellyfinsta.extension.instagram.settings.preference.widgets.ButtonPref;
import app.jellyfinsta.extension.instagram.settings.preference.widgets.CategoryPref;
import app.jellyfinsta.extension.instagram.settings.preference.widgets.GlassSliderPreference;
import app.jellyfinsta.extension.instagram.settings.preference.widgets.SwitchPref;
import app.jellyfinsta.extension.instagram.utils.Pref;
import app.morphe.extension.shared.Utils;

public final class ScreenBuilder {
    private final Context context;
    private final PreferenceScreen screen;
    private final Helper helper;

    public ScreenBuilder(Context context, PreferenceScreen screen, Helper helper) {
        this.context = context;
        this.screen = screen;
        this.helper = helper;
    }

    public void buildFragment(String fragmentName) {
        if (Constants.FRAGMENT_NAVIGATION.equals(fragmentName)) {
            buildNavigationSection();
        } else if (Constants.FRAGMENT_VIDEO.equals(fragmentName)) {
            buildVideoSection();
        } else if (Constants.FRAGMENT_REFRESH.equals(fragmentName)) {
            buildRefreshSection();
        } else if (Constants.FRAGMENT_MESSAGES.equals(fragmentName)) {
            buildMessagesSection();
        } else if (Constants.FRAGMENT_ABOUT.equals(fragmentName)) {
            buildAboutSection(SettingsStatus.FLAGS);
        } else {
            buildRootSettingsPage();
        }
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

    private void buildRootSettingsPage() {
        if (SettingsStatus.liquidGlassDock) {
            addPreference(null, helper.buttonPreference(
                    str("jellyfinsta_category_navigation"),
                    str("jellyfinsta_summary_navigation"),
                    Constants.FRAGMENT_NAVIGATION
            ));
        }

        if (SettingsStatus.forceVideoSeekbar || SettingsStatus.seekbarGlowDot) {
            addPreference(null, helper.buttonPreference(
                    str("jellyfinsta_category_video"),
                    str("jellyfinsta_summary_video"),
                    Constants.FRAGMENT_VIDEO
            ));
        }

        if (SettingsStatus.refreshPullGuard) {
            addPreference(null, helper.buttonPreference(
                    str("jellyfinsta_category_refresh"),
                    str("jellyfinsta_summary_refresh"),
                    Constants.FRAGMENT_REFRESH
            ));
        }

        if (SettingsStatus.previewChats) {
            addPreference(null, helper.buttonPreference(
                    str("jellyfinsta_category_messages"),
                    str("jellyfinsta_summary_messages"),
                    Constants.FRAGMENT_MESSAGES
            ));
        }

        addPreference(null, helper.buttonPreference(
                str("jellyfinsta_category_about"),
                str("jellyfinsta_about_summary"),
                Constants.FRAGMENT_ABOUT
        ));
    }

    private void buildNavigationSection() {
        SwitchPref mainToggle = (SwitchPref) helper.switchPreference(
                str("jellyfinsta_liquid_glass_dock"),
                str("jellyfinsta_liquid_glass_dock_desc"),
                Settings.LIQUID_GLASS_DOCK
        );
        addPreference(null, mainToggle);

        SwitchPref edgeToEdgeToggle = (SwitchPref) helper.switchPreference(
                str("jellyfinsta_liquid_glass_dock_edge_to_edge"),
                str("jellyfinsta_liquid_glass_dock_edge_to_edge_desc"),
                Settings.LIQUID_GLASS_DOCK_EDGE_TO_EDGE
        );
        addPreference(null, helper.availableWhen(edgeToEdgeToggle, Pref::liquidGlassDock));

        GlassSliderPreference heightSlider = new GlassSliderPreference(
                context,
                Settings.LIQUID_GLASS_DOCK_HEIGHT,
                str("jellyfinsta_liquid_glass_dock_height"),
                null,
                80,
                135,
                "%",
                null
        );
        GlassSliderPreference maxWidthSlider = new GlassSliderPreference(
                context,
                Settings.LIQUID_GLASS_DOCK_MAX_WIDTH,
                str("jellyfinsta_liquid_glass_dock_max_width"),
                null,
                65,
                100,
                "%",
                null
        );
        GlassSliderPreference spacingSlider = new GlassSliderPreference(
                context,
                Settings.LIQUID_GLASS_DOCK_BUTTON_SPACING,
                str("jellyfinsta_liquid_glass_dock_button_spacing"),
                null,
                0,
                24,
                "dp",
                null
        );
        GlassSliderPreference frostSlider = new GlassSliderPreference(
                context,
                Settings.LIQUID_GLASS_DOCK_FROST,
                str("jellyfinsta_liquid_glass_dock_frost"),
                str("jellyfinsta_liquid_glass_dock_frost_desc"),
                0,
                100,
                "%",
                null
        );
        GlassSliderPreference rimSlider = new GlassSliderPreference(
                context,
                Settings.LIQUID_GLASS_DOCK_RIM,
                str("jellyfinsta_liquid_glass_dock_rim"),
                str("jellyfinsta_liquid_glass_dock_rim_desc"),
                0,
                100,
                "%",
                null
        );

        addPreference(null, helper.availableWhen(heightSlider, Pref::liquidGlassDock));
        addPreference(null, helper.availableWhen(
                maxWidthSlider,
                () -> Pref.liquidGlassDock() && Pref.liquidGlassDockCapsule()
        ));
        addPreference(null, helper.availableWhen(spacingSlider, Pref::liquidGlassDock));
        addPreference(null, helper.availableWhen(frostSlider, Pref::liquidGlassDock));
        addPreference(null, helper.availableWhen(rimSlider, Pref::liquidGlassDock));

        boolean premiumSupported = android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU;
        SwitchPref premiumGlassToggle = (SwitchPref) helper.switchPreference(
                str("jellyfinsta_liquid_glass_dock_premium"),
                str(premiumSupported
                        ? "jellyfinsta_liquid_glass_dock_premium_desc"
                        : "jellyfinsta_liquid_glass_dock_premium_unavailable"),
                Settings.LIQUID_GLASS_DOCK_PREMIUM_GLASS
        );
        if (!premiumSupported) {
            premiumGlassToggle.setChecked(false);
        }
        addPreference(null, helper.availableWhen(
                premiumGlassToggle,
                () -> Pref.liquidGlassDock() && premiumSupported
        ));

        Preference resetPref = new ButtonPref(context);
        resetPref.setKey("jellyfinsta_liquid_glass_dock_reset");
        resetPref.setTitle(str("jellyfinsta_liquid_glass_dock_reset"));
        resetPref.setPersistent(false);
        resetPref.setOnPreferenceClickListener(preference -> {
            boolean prevEdge = SharedPref.getBooleanPref(Settings.LIQUID_GLASS_DOCK_EDGE_TO_EDGE);
            boolean prevPremium = SharedPref.getBooleanPref(Settings.LIQUID_GLASS_DOCK_PREMIUM_GLASS);
            String prevH = SharedPref.getStringPref(Settings.LIQUID_GLASS_DOCK_HEIGHT);
            String prevW = SharedPref.getStringPref(Settings.LIQUID_GLASS_DOCK_MAX_WIDTH);
            String prevS = SharedPref.getStringPref(Settings.LIQUID_GLASS_DOCK_BUTTON_SPACING);
            String prevF = SharedPref.getStringPref(Settings.LIQUID_GLASS_DOCK_FROST);
            String prevR = SharedPref.getStringPref(Settings.LIQUID_GLASS_DOCK_RIM);

            SharedPref.setBooleanPref(
                    Settings.LIQUID_GLASS_DOCK_EDGE_TO_EDGE.key,
                    Settings.LIQUID_GLASS_DOCK_EDGE_TO_EDGE.defaultValue
            );
            SharedPref.setBooleanPref(
                    Settings.LIQUID_GLASS_DOCK_PREMIUM_GLASS.key,
                    Settings.LIQUID_GLASS_DOCK_PREMIUM_GLASS.defaultValue
            );
            SharedPref.setStringPref(Settings.LIQUID_GLASS_DOCK_HEIGHT.key, Settings.LIQUID_GLASS_DOCK_HEIGHT.defaultValue);
            SharedPref.setStringPref(Settings.LIQUID_GLASS_DOCK_MAX_WIDTH.key, Settings.LIQUID_GLASS_DOCK_MAX_WIDTH.defaultValue);
            SharedPref.setStringPref(Settings.LIQUID_GLASS_DOCK_BUTTON_SPACING.key, Settings.LIQUID_GLASS_DOCK_BUTTON_SPACING.defaultValue);
            SharedPref.setStringPref(Settings.LIQUID_GLASS_DOCK_FROST.key, Settings.LIQUID_GLASS_DOCK_FROST.defaultValue);
            SharedPref.setStringPref(Settings.LIQUID_GLASS_DOCK_RIM.key, Settings.LIQUID_GLASS_DOCK_RIM.defaultValue);

            SettingsRestart.markChanged(
                    Settings.LIQUID_GLASS_DOCK_EDGE_TO_EDGE.key,
                    prevEdge,
                    Settings.LIQUID_GLASS_DOCK_EDGE_TO_EDGE.defaultValue
            );
            SettingsRestart.markChanged(
                    Settings.LIQUID_GLASS_DOCK_PREMIUM_GLASS.key,
                    prevPremium,
                    Settings.LIQUID_GLASS_DOCK_PREMIUM_GLASS.defaultValue
            );
            SettingsRestart.markChanged(Settings.LIQUID_GLASS_DOCK_HEIGHT.key, prevH, Settings.LIQUID_GLASS_DOCK_HEIGHT.defaultValue);
            SettingsRestart.markChanged(Settings.LIQUID_GLASS_DOCK_MAX_WIDTH.key, prevW, Settings.LIQUID_GLASS_DOCK_MAX_WIDTH.defaultValue);
            SettingsRestart.markChanged(Settings.LIQUID_GLASS_DOCK_BUTTON_SPACING.key, prevS, Settings.LIQUID_GLASS_DOCK_BUTTON_SPACING.defaultValue);
            SettingsRestart.markChanged(Settings.LIQUID_GLASS_DOCK_FROST.key, prevF, Settings.LIQUID_GLASS_DOCK_FROST.defaultValue);
            SettingsRestart.markChanged(Settings.LIQUID_GLASS_DOCK_RIM.key, prevR, Settings.LIQUID_GLASS_DOCK_RIM.defaultValue);

            edgeToEdgeToggle.setChecked(Settings.LIQUID_GLASS_DOCK_EDGE_TO_EDGE.defaultValue);
            premiumGlassToggle.setChecked(Settings.LIQUID_GLASS_DOCK_PREMIUM_GLASS.defaultValue);
            heightSlider.syncFromPrefs();
            maxWidthSlider.syncFromPrefs();
            spacingSlider.syncFromPrefs();
            frostSlider.syncFromPrefs();
            rimSlider.syncFromPrefs();
            helper.updateDependencies(screen);
            LiquidGlassDock.refreshAllControllers();
            Utils.showToastShort(str("jellyfinsta_liquid_glass_dock_reset_done"));
            return true;
        });
        addPreference(null, helper.availableWhen(resetPref, Pref::liquidGlassDock));
    }

    private void buildVideoSection() {
        if (SettingsStatus.forceVideoSeekbar) {
            addPreference(null, helper.switchPreference(
                    str("jellyfinsta_force_video_seekbar"),
                    str("jellyfinsta_force_video_seekbar_desc"),
                    Settings.FORCE_VIDEO_SEEKBAR
            ));
        }
        if (SettingsStatus.seekbarGlowDot) {
            addPreference(null, helper.switchPreference(
                    str("jellyfinsta_seekbar_glow_dot"),
                    str("jellyfinsta_seekbar_glow_dot_desc"),
                    Settings.SEEKBAR_GLOW_DOT
            ));
        }
    }

    private void buildRefreshSection() {
        addPreference(null, helper.switchPreference(
                str("jellyfinsta_refresh_pull_guard"),
                str("jellyfinsta_refresh_pull_guard_desc"),
                Settings.REFRESH_PULL_GUARD
        ));

        Preference homeUndoToggle = helper.switchPreference(
                str("jellyfinsta_home_refresh_undo"),
                str("jellyfinsta_home_refresh_undo_desc"),
                Settings.HOME_REFRESH_UNDO
        );
        addPreference(null, helper.availableWhen(homeUndoToggle, Pref::refreshPullGuard));

        GlassSliderPreference undoTimerSlider = new GlassSliderPreference(
                context,
                Settings.REFRESH_UNDO_TIMEOUT,
                str("jellyfinsta_refresh_undo_timer"),
                str("jellyfinsta_refresh_undo_timer_desc"),
                1,
                10,
                "s",
                null
        );
        addPreference(null, helper.availableWhen(
                undoTimerSlider,
                () -> Pref.refreshPullGuard() && Pref.homeRefreshUndo()
        ));

        Preference reelsConfirmToggle = helper.switchPreference(
                str("jellyfinsta_reels_refresh_confirm"),
                str("jellyfinsta_reels_refresh_confirm_desc"),
                Settings.REELS_REFRESH_CONFIRM
        );
        addPreference(null, helper.availableWhen(reelsConfirmToggle, Pref::refreshPullGuard));
    }

    private void buildMessagesSection() {
        addPreference(null, helper.switchPreference(
                str("jellyfinsta_preview_chats"),
                str("jellyfinsta_preview_chats_desc"),
                Settings.PREVIEW_CHATS
        ));

        Preference ghostOpenToggle = helper.switchPreference(
                str("jellyfinsta_preview_chats_ghost_open"),
                str("jellyfinsta_preview_chats_ghost_open_desc"),
                Settings.PREVIEW_CHATS_GHOST_OPEN
        );
        addPreference(null, helper.availableWhen(ghostOpenToggle, Pref::previewChats));

        Preference replyToggle = helper.switchPreference(
                str("jellyfinsta_preview_chats_reply"),
                str("jellyfinsta_preview_chats_reply_desc"),
                Settings.PREVIEW_CHATS_REPLY
        );
        addPreference(null, helper.availableWhen(replyToggle, Pref::previewChats));

        Preference markReadToggle = helper.switchPreference(
                str("jellyfinsta_preview_chats_mark_read"),
                str("jellyfinsta_preview_chats_mark_read_desc"),
                Settings.PREVIEW_CHATS_MARK_READ
        );
        addPreference(null, helper.availableWhen(markReadToggle, Pref::previewChats));

        Preference timestampsToggle = helper.switchPreference(
                str("jellyfinsta_preview_chats_timestamps"),
                str("jellyfinsta_preview_chats_timestamps_desc"),
                Settings.PREVIEW_CHATS_TIMESTAMPS
        );
        addPreference(null, helper.availableWhen(timestampsToggle, Pref::previewChats));

        Preference hideLogsToggle = helper.switchPreference(
                str("jellyfinsta_preview_chats_hide_action_logs"),
                str("jellyfinsta_preview_chats_hide_action_logs_desc"),
                Settings.PREVIEW_CHATS_HIDE_ACTION_LOGS
        );
        addPreference(null, helper.availableWhen(hideLogsToggle, Pref::previewChats));

        addPreference(null, helper.switchPreference(
                str("jellyfinsta_preview_chats_menu_placement"),
                str("jellyfinsta_preview_chats_menu_placement_desc"),
                Settings.PREVIEW_CHATS_MENU_PLACEMENT
        ));

        Preference hideUpsellToggle = helper.switchPreference(
                str("jellyfinsta_preview_chats_hide_upsell"),
                str("jellyfinsta_preview_chats_hide_upsell_desc"),
                Settings.PREVIEW_CHATS_HIDE_UPSELL
        );
        addPreference(null, helper.availableWhen(hideUpsellToggle, Pref::previewChats));
    }

    private void buildAboutSection(TreeMap<String, Boolean> flags) {
        PreferenceCategory infoCategory = addCategory(str("jellyfinsta_about_info"));
        addPreference(infoCategory, helper.buttonPreference(
                str("jellyfinsta_about_app_version"),
                Utils.getAppVersionName(),
                "jellyfinsta_app_version"
        ));
        addPreference(infoCategory, helper.buttonPreference(
                str("jellyfinsta_about_maintainer"),
                "Sayan201 (jellyfinsta-morphe)",
                "jellyfinsta_maintainer"
        ));

        PreferenceCategory patchesCategory = addCategory(str("jellyfinsta_about_patches"));
        for (Map.Entry<String, Boolean> entry : flags.entrySet()) {
            addPreference(patchesCategory, helper.buttonPreference(
                    entry.getKey(),
                    Boolean.TRUE.equals(entry.getValue())
                            ? str("jellyfinsta_status_active")
                            : str("jellyfinsta_status_inactive"),
                    "jellyfinsta_flag_" + entry.getKey()
            ));
        }
    }
}
