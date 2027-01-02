/*
 * Copyright (C) 2026 toidicakhia
 * Copyright (C) 2026 RyuuseiAkira
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
// Java / Android API 27+ / Locket-native bottom-sheet Settings GUI matching old LocketPatchesDialog

package me.toidicakhia.extension.locket.extra;

import android.app.Activity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.camera.LocketStreakKeeper;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.debug.LocketUploadDebug;
import me.toidicakhia.extension.locket.account.LocketAccounts;
import me.toidicakhia.extension.locket.friends.LocketFriendBirthdays;
import me.toidicakhia.extension.locket.friends.LocketPins;
import me.toidicakhia.extension.locket.widget.LocketWidgetFriends;
import me.toidicakhia.extension.locket.widget.LocketWidgetTap;
import me.toidicakhia.extension.locket.history.LocketQuickActionPill;
import me.toidicakhia.extension.locket.privacy.LocketAccountPrivacy;
import me.toidicakhia.extension.locket.privacy.LocketGhostMode;
import me.toidicakhia.extension.locket.privacy.LocketHideFromRecents;
import me.toidicakhia.extension.locket.privacy.LocketScreenshotPrivacy;
import me.toidicakhia.extension.locket.settings.FeatureIntSetting;
import me.toidicakhia.extension.locket.settings.LocketPreferences;
import me.toidicakhia.extension.locket.spoof.LocketSpoofDialogs;
import me.toidicakhia.extension.locket.ui.LocketIcons;
import me.toidicakhia.extension.locket.ui.LocketSheetComponents;
import me.toidicakhia.extension.locket.ui.LocketSheetComponents.OptionGroupViews;
import me.toidicakhia.extension.locket.ui.LocketSheetComponents.ToggleMode;
import me.toidicakhia.extension.locket.ui.LocketTheme;

/** Builds the Friends, Privacy, Widget and About sections of the Locket Extra sheet. */
final class LocketExtraSystemSections {
    private final LocketExtraDialog self;

    LocketExtraSystemSections(LocketExtraDialog self) {
        this.self = self;
    }

    // ------------------------------------------------------------------
    // Section 7: Friends & Network
    // ------------------------------------------------------------------

    void buildFriendsAndNetworkSection(Activity host, LinearLayout content) {
        LinearLayout card = self.ui.buildCard();

        if (LocketSettings.isAccountSwitcherPatchApplied()) {
            TextView accounts = self.ui.addActionRow(card, "ic_person", LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT, LocketStrings.t("locket.accounts"),
                    LocketStrings.t("locket.accounts_note"), LocketTheme.COLOR_WHITE,
                    () -> LocketAccounts.showManager(host));
            self.search.registerSearchEntry(LocketExtraFormat.rowFromSubtitle(accounts), null,
                    "account switcher multiple login sign in profile", "", LocketExtraDialog.FilterCategory.SYSTEM, null);
        }
        self.search.addFeatureToggle(host, card, LocketSettings.ACCOUNT_MENU_ROW, "ic_person", true,
                LocketStrings.t("locket.account_menu_toggle"), ToggleMode.LIVE, LocketExtraDialog.FilterCategory.SYSTEM,
                "account switcher danger zone menu row log in register sign up", null);
        self.search.addFeatureToggle(host, card, LocketSettings.PIN_FRIENDS, "ic_people", true,
                LocketStrings.t("locket.pin_friends_groups"), ToggleMode.LIVE, LocketExtraDialog.FilterCategory.PRIVACY,
                "friends groups chats pin top favourite favorite sort", enabled -> LocketPins.refreshLists());
        if (LocketSettings.PIN_FRIENDS.isApplied()) {
            TextView chip = self.ui.addOptionValueRow(card, LocketStrings.t("locket.manage_pins"),
                    LocketStrings.t("locket.edit"), false, () -> LocketPins.showManager(host));
            self.search.registerSearchEntry(LocketExtraFormat.rowFromChip(chip), null,
                    "pinned friends groups", "", LocketExtraDialog.FilterCategory.PRIVACY, null);
        }
        if (LocketFriendBirthdays.isApplied()) {
            TextView birthday = self.ui.addActionRow(card, "ic_clock", LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT, LocketStrings.t("locket.friend_birthday_tracker"),
                    LocketStrings.t("locket.friend_birthday_note"), LocketTheme.COLOR_WHITE,
                    () -> LocketFriendBirthdays.showManager(host));
            View row = LocketExtraFormat.rowFromSubtitle(birthday);
            self.pauseAffectedRows.add(row);
            self.search.registerSearchEntry(row, null, "friend birthday date cake", "",
                    LocketExtraDialog.FilterCategory.PRIVACY, null);
        }
        self.search.addFeatureToggle(host, card, LocketSettings.UNLOCK_SOCIAL, "ic_people", true,
                LocketStrings.t("locket.unlock_groups_rollcall_birthday"), ToggleMode.RESTART, LocketExtraDialog.FilterCategory.PRIVACY,
                "friends groups rollcall birthday frame", null);
        self.search.addFeatureToggle(host, card, LocketSettings.QR_SCANNER, "ic_qr_code", true, LocketStrings.t("locket.qr_code_scanner"),
                ToggleMode.RESTART, LocketExtraDialog.FilterCategory.CAMERA, "friends profile qr scan", null);
        self.search.addFeatureToggle(host, card, LocketSettings.RAISE_FRIEND_LIMIT, "ic_people", false, LocketStrings.t("locket.raise_friend_limit"),
                ToggleMode.RESTART, LocketExtraDialog.FilterCategory.PRIVACY, "friends cap 20 1000", null);
        self.search.addFeatureToggle(host, card, LocketSettings.USERNAME_SUGGESTIONS, "ic_person", false, LocketStrings.t("locket.username_suggestions"),
                ToggleMode.RESTART, LocketExtraDialog.FilterCategory.PRIVACY, "friends handle claim", null);
        self.search.addFeatureToggle(host, card, LocketSettings.FOF_SUGGESTIONS, "ic_people", false,
                LocketStrings.t("locket.friends_of_friends_suggestions"), ToggleMode.RESTART, LocketExtraDialog.FilterCategory.PRIVACY,
                "mutual friends add", null);
        self.search.addFeatureToggle(host, card, LocketSettings.FRESHER_CACHE, "ic_refresh", false,
                LocketStrings.t("locket.fresher_friend_profile_cache"), ToggleMode.RESTART, LocketExtraDialog.FilterCategory.SYSTEM,
                "network cache refresh 1 hour", null);
        self.search.addFeatureToggle(host, card, LocketSettings.GROUPS_HEARTBEAT, "ic_flash_small", false,
                LocketStrings.t("locket.groups_heartbeat_data_saver"), ToggleMode.RESTART, LocketExtraDialog.FilterCategory.SYSTEM,
                "network websocket 5 minutes battery", null);
        self.search.addFeatureToggle(host, card, LocketSettings.LOW_DATA, "ic_flash_small", false,
                LocketStrings.t("locket.low_data"), ToggleMode.LIVE, LocketExtraDialog.FilterCategory.SYSTEM,
                "network mobile data hotspot metered video autoplay", null);
        self.search.addFeatureToggle(host, card, LocketSettings.DATA_SAVER, "ic_flash_small", false,
                LocketStrings.t("locket.data_saver_lower_image_quality"), ToggleMode.RESTART, LocketExtraDialog.FilterCategory.SYSTEM,
                "network mobile data upload size", null);

        if (LocketSettings.FRIEND_NICKNAMES_ENABLED.isApplied()) {
            View nickRow = self.ui.addToggleRow(card, "ic_text", LocketTheme.COLOR_GOLD, LocketTheme.COLOR_GOLD_TINT,
                    LocketStrings.t("locket.custom_friend_nicknames"), LocketSettings.FRIEND_NICKNAMES_ENABLED.localizedDescription(), ToggleMode.LIVE,
                    LocketSettings.FRIEND_NICKNAMES_ENABLED.get(),
                    checked -> LocketSettings.FRIEND_NICKNAMES_ENABLED.set(host, checked), null);
            self.pauseAffectedRows.add(nickRow);
            OptionGroupViews nickGroup = self.ui.addCollapsibleOptionGroup(card, LocketStrings.t("locket.manage_custom_friend_nicknames"));
            self.pauseAffectedOptionGroups.add(nickGroup);
            nickGroup.setLazyContentBuilder(() -> self.ui.addOptionValueRow(nickGroup.trayContainer,
                    LocketStrings.t("locket.manage_friend_nicknames"), LocketStrings.t("locket.edit"), false, () -> self.pickers.showFriendNicknamesSheet(host)));
            self.search.registerSearchEntry(
                    nickRow,
                    nickGroup,
                    "friends custom nicknames rename display name",
                    "manage friend nicknames",
                    LocketExtraDialog.FilterCategory.PRIVACY,
                    () -> LocketExtraFormat.isBoolModified(LocketSettings.FRIEND_NICKNAMES_ENABLED)
                            || !"{}".equals(LocketSettings.getFriendNicknamesJson()));
        }

        if (LocketSettings.FRIEND_LAST_SEND_ENABLED.isApplied()) {
            View lastSendRow = self.ui.addToggleRow(card, "ic_clock", LocketTheme.COLOR_WHITE_88, LocketTheme.COLOR_WHITE_08,
                    LocketStrings.t("locket.friend_last_locket_timestamp"), LocketSettings.FRIEND_LAST_SEND_ENABLED.localizedDescription(),
                    ToggleMode.LIVE, LocketSettings.FRIEND_LAST_SEND_ENABLED.get(),
                    checked -> LocketSettings.FRIEND_LAST_SEND_ENABLED.set(host, checked), null);
            self.pauseAffectedRows.add(lastSendRow);
            OptionGroupViews lastSendGroup = self.ui.addCollapsibleOptionGroup(card, LocketStrings.t("locket.view_recent_friend_send_timestamps"));
            self.pauseAffectedOptionGroups.add(lastSendGroup);
            lastSendGroup.setLazyContentBuilder(() -> self.ui.addOptionValueRow(lastSendGroup.trayContainer,
                    LocketStrings.t("locket.friend_last_locket_sent"), LocketStrings.t("locket.view"), false, () -> self.pickers.showFriendLastSendSheet(host)));
            self.search.registerSearchEntry(lastSendRow, lastSendGroup, "friends last locket timestamp date relative time",
                    "friend last locket sent",
                    LocketExtraDialog.FilterCategory.PRIVACY, () -> LocketExtraFormat.isBoolModified(LocketSettings.FRIEND_LAST_SEND_ENABLED));
        }

        self.search.registerSection(content, LocketStrings.t("locket.friends_network"), card);
        LocketExtraLocalFeatureSections.buildFeatures(self, host, content);
    }

    // ------------------------------------------------------------------
    // Section 8: Privacy & Spoofers
    // ------------------------------------------------------------------

    private void addPrivacyPair(Activity host, LinearLayout card, LocketTogglePair pair) {
        int installed = pair.installed();
        if (installed == 0) return;

        boolean ghost = pair == LocketTogglePair.GHOST;
        String title = ghost ? "locket.ghost_mode" : "locket.mute_reminders";
        String first = ghost ? "locket.for_lockets" : "locket.streak_reminders";
        String second = ghost ? "locket.for_chat" : "locket.daily_reminders";
        String icon = "locket.manual_mark_icon";
        boolean both = installed == 3;
        int selected = pair.selected();
        View[] rows = new View[3];
        OptionGroupViews[] tray = new OptionGroupViews[1];
        Runnable sync = () -> {
            int current = pair.selected();
            LocketSheetComponents.findToggleView(rows[0]).setChecked(current != 0, false);
            if (both) {
                LocketSheetComponents.findToggleView(rows[1]).setChecked((current & 1) != 0, false);
                LocketSheetComponents.findToggleView(rows[2]).setChecked((current & 2) != 0, false);
            }
            if (tray[0] != null) tray[0].refreshSummary(pairSummary(current, first, second));
            if (ghost) {
                LocketPreferences.flush(host);
                LocketQuickActionPill.refresh();
                LocketGhostMode.install(host);
            } else {
                self.subtitles.showRestartBanner();
            }
        };
        rows[0] = self.ui.addToggleRow(card, ghost ? "ic_eye_slash" : "ic_mute",
                ghost ? LocketTheme.COLOR_GOLD : LocketTheme.COLOR_WHITE_88,
                ghost ? LocketTheme.COLOR_GOLD_TINT : LocketTheme.COLOR_WHITE_08,
                title, both ? null : LocketStrings.t(installed == 1 ? first : second),
                ghost ? null : ToggleMode.RESTART, selected != 0, checked -> {
                    pair.setEnabled(host, checked);
                    sync.run();
                }, null);
        if (both) LocketSheetComponents.findSubtitleView(rows[0]).setVisibility(View.GONE);
        self.pauseAffectedRows.add(rows[0]);
        StringBuilder options = new StringBuilder();
        if ((installed & 1) != 0) {
            options.append(pairSearchTerms(first, ghost ? "locket.ghost_mode_for_lockets" : "locket.streak_nudge_silencer"));
            options.append(ghost ? " viewed receipts silent view ghost lockets" : " daily streak reminder silence");
        }
        if ((installed & 2) != 0) {
            options.append(pairSearchTerms(second, ghost ? "locket.ghost_mode_for_chat" : "locket.disable_daily_reminders"));
            options.append(ghost ? " read receipts dm unseen ghost chat" : " notifications silence daily");
        }
        if (both || ghost) {
            OptionGroupViews group = self.ui.addInlineOptionGroup(card, pairSummary(selected, first, second));
            tray[0] = group;
            self.pauseAffectedOptionGroups.add(group);
            if (both) {
                rows[1] = self.ui.addOptionToggleRow(group.trayContainer, first, LocketStrings.t(ghost ? "locket.ghost_lockets_short" : "locket.streak_reminders_short"),
                        (selected & 1) != 0, checked -> {
                            pair.setTarget(host, 1, checked);
                            sync.run();
                        }, null);
                rows[2] = self.ui.addOptionToggleRow(group.trayContainer, second, LocketStrings.t(ghost ? "locket.ghost_chat_short" : "locket.daily_reminders_short"),
                        (selected & 2) != 0, checked -> {
                            pair.setTarget(host, 2, checked);
                            sync.run();
                        }, null);
            }
            if (ghost) {
                self.ui.addOptionToggleRow(group.trayContainer, icon, LocketStrings.t("locket.manual_mark_icon_short"),
                        LocketSettings.GHOST_SHOW_MARK_ICON.get(), checked -> {
                            LocketSettings.GHOST_SHOW_MARK_ICON.set(host, checked);
                            sync.run();
                        }, null);
                options.append(pairSearchTerms(icon, "locket.show_mark_as_viewed_read_icon")).append(" show mark as viewed read eye icon");
            }
        }
        self.search.registerSearchEntry(rows[0], tray[0], pairSearchTerms(title, "locket.privacy"), options.toString(),
                LocketExtraDialog.FilterCategory.PRIVACY,
                () -> ((installed & 1) != 0 && LocketExtraFormat.isBoolModified(pair.first))
                        || ((installed & 2) != 0 && LocketExtraFormat.isBoolModified(pair.second))
                        || (ghost && LocketExtraFormat.isBoolModified(LocketSettings.GHOST_SHOW_MARK_ICON)));
    }

    private static String pairSummary(int selected, String first, String second) {
        String summary = switch (selected) {
            case 1 -> LocketStrings.t(first);
            case 2 -> LocketStrings.t(second);
            case 3 -> LocketStrings.t(first) + ", " + LocketStrings.t(second);
            default -> LocketStrings.t("locket.off");
        };
        return LocketStrings.t("locket.inline_options_summary", summary);
    }

    private static String pairSearchTerms(String current, String original) {
        return " " + LocketStrings.t(current) + " " + LocketStrings.t(original)
                + " " + LocketStrings.tForLanguage(LocketStrings.LANG_EN, current)
                + " " + LocketStrings.tForLanguage(LocketStrings.LANG_EN, original);
    }

    void buildPrivacyAndSpoofersSection(Activity host, LinearLayout content) {
        LinearLayout card = self.ui.buildCard();

        self.search.addFeatureToggle(host, card, LocketSettings.PRIVATE_UPLOAD, "ic_eye_slash", true,
                LocketStrings.t("locket.private_upload"), ToggleMode.LIVE, LocketExtraDialog.FilterCategory.PRIVACY,
                "only me self private send nobody hidden", null);

        addPrivacyPair(host, card, LocketTogglePair.GHOST);
        self.search.addFeatureToggle(host, card, LocketSettings.EXIF_SCRUBBER, "ic_shield_verified", true, LocketStrings.t("locket.strip_upload_metadata"),
                ToggleMode.LIVE, LocketExtraDialog.FilterCategory.PRIVACY, "exif gps scrubber jpeg mp4", null);

        if (LocketSettings.LOCATION_SPOOF_ENABLED.isApplied()) {
            View locRow = self.ui.addToggleRow(
                    card,
                    "ic_location",
                    LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT,
                    LocketStrings.t("locket.spoof_location"),
                    LocketSettings.LOCATION_SPOOF_ENABLED.localizedDescription(),
                    ToggleMode.RESTART,
                    LocketSettings.LOCATION_SPOOF_ENABLED.get(),
                    checked -> {
                        LocketSettings.LOCATION_SPOOF_ENABLED.set(host, checked);
                        self.subtitles.syncSpoofSubtitles();
                    },
                    self.subtitles::showRestartBanner);
            self.locationSpoofSwitch = LocketSheetComponents.findToggleView(locRow);
            self.pauseAffectedRows.add(locRow);
            OptionGroupViews locGroup = self.ui.addCollapsibleOptionGroup(card, self.fmt.buildLocationSpoofChip());
            self.pauseAffectedOptionGroups.add(locGroup);
            locGroup.setLazyContentBuilder(() -> self.locationSpoofOptionChip = self.ui.addOptionValueRow(
                    locGroup.trayContainer,
                    LocketStrings.t("locket.spoof_coordinates"),
                    self.fmt.buildLocationSpoofChip(),
                    false,
                    () -> self.trackChildDialog(LocketSpoofDialogs.showLocationSpoofer(host, () -> {
                        self.subtitles.syncSpoofSubtitles();
                        self.subtitles.showRestartBanner();
                    }))));
            self.liveRefreshCallbacks.add(() -> locGroup.refreshSummary(self.fmt.buildLocationSpoofChip()));
            self.search.registerSearchEntry(
                    locRow,
                    locGroup,
                    "privacy spoof location coordinates weather city",
                    "spoof coordinates latitude longitude",
                    LocketExtraDialog.FilterCategory.PRIVACY,
                    () -> LocketExtraFormat.isBoolModified(LocketSettings.LOCATION_SPOOF_ENABLED)
                            || LocketSettings.hasSpoofCoordinates());
        }

        self.search.addFeatureToggle(host, card, LocketSettings.STREAK_KEEPER, "ic_flame", true,
                LocketStrings.t("locket.streak_keeper"), ToggleMode.LIVE, LocketExtraDialog.FilterCategory.SYSTEM,
                "streak alive blank photo only me automatic daily", enabled -> LocketStreakKeeper.onResume());

        self.search.addFeatureToggle(host, card, LocketSettings.STREAK_REMINDER, "ic_flame", true,
                LocketStrings.t("locket.streak_reminder"), ToggleMode.LIVE, LocketExtraDialog.FilterCategory.SYSTEM,
                "streak reminder notification", enabled ->
                    me.toidicakhia.extension.locket.camera.LocketStreakReminder.configure(host));

        if (LocketSettings.STREAK_REMINDER.isApplied()) {
            TextView[] value = new TextView[1];
            value[0] = self.ui.addOptionValueRow(card, LocketStrings.t("locket.streak_reminder_time"),
                    LocketSettings.STREAK_REMINDER_TIME.get(), false,
                    () -> me.toidicakhia.extension.locket.camera.LocketStreakReminder.chooseTime(host,
                        () -> value[0].setText(LocketSettings.STREAK_REMINDER_TIME.get())));
        }

        if (LocketSettings.STREAK_SPOOF_ENABLED.isApplied()) {
            View strRow = self.ui.addToggleRow(
                    card,
                    "ic_flame",
                    LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT,
                    LocketStrings.t("locket.spoof_streak"),
                    LocketSettings.STREAK_SPOOF_ENABLED.localizedDescription(),
                    ToggleMode.LIVE,
                    LocketSettings.STREAK_SPOOF_ENABLED.get(),
                    checked -> {
                        LocketSettings.STREAK_SPOOF_ENABLED.set(host, checked);
                        self.subtitles.syncSpoofSubtitles();
                    },
                    null);
            self.streakSpoofSwitch = LocketSheetComponents.findToggleView(strRow);
            self.pauseAffectedRows.add(strRow);
            OptionGroupViews strGroup = self.ui.addCollapsibleOptionGroup(card, LocketSettings.STREAK_SPOOF_DAYS.localizedDescription());
            self.pauseAffectedOptionGroups.add(strGroup);
            strGroup.setLazyContentBuilder(() -> self.streakSpoofOptionChip = self.ui.addOptionValueRow(strGroup.trayContainer,
                    LocketStrings.t("locket.streak_days"), LocketSettings.STREAK_SPOOF_DAYS.localizedDescription(), false,
                    () -> self.trackChildDialog(LocketSpoofDialogs.showStreakSpoofer(host, self.subtitles::syncSpoofSubtitles))));
            self.liveRefreshCallbacks.add(() -> strGroup.refreshSummary(LocketSettings.STREAK_SPOOF_DAYS.localizedDescription()));
            self.search.registerSearchEntry(
                    strRow,
                    strGroup,
                    "privacy spoof streak count flame",
                    "streak days",
                    LocketExtraDialog.FilterCategory.PRIVACY,
                    () -> LocketExtraFormat.isBoolModified(LocketSettings.STREAK_SPOOF_ENABLED)
                            || LocketSettings.STREAK_SPOOF_DAYS.get() > 0);
        }

        if (LocketSettings.TIME_SPOOF_ENABLED.isApplied()) {
            View timeRow = self.ui.addToggleRow(
                    card,
                    "ic_clock",
                    LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT,
                    LocketStrings.t("locket.spoof_time"),
                    LocketSettings.TIME_SPOOF_ENABLED.localizedDescription(),
                    ToggleMode.RESTART,
                    LocketSettings.TIME_SPOOF_ENABLED.get(),
                    checked -> {
                        LocketSettings.TIME_SPOOF_ENABLED.set(host, checked);
                        self.subtitles.syncSpoofSubtitles();
                    },
                    self.subtitles::showRestartBanner);
            self.timeSpoofSwitch = LocketSheetComponents.findToggleView(timeRow);
            self.pauseAffectedRows.add(timeRow);
            OptionGroupViews timeGroup = self.ui.addCollapsibleOptionGroup(card, LocketSettings.TIME_SPOOF_MILLIS.localizedDescription());
            self.pauseAffectedOptionGroups.add(timeGroup);
            timeGroup.setLazyContentBuilder(() -> self.timeSpoofOptionChip = self.ui.addOptionValueRow(
                    timeGroup.trayContainer,
                    LocketStrings.t("locket.spoofed_time"),
                    LocketSettings.TIME_SPOOF_MILLIS.localizedDescription(),
                    false,
                    () -> self.trackChildDialog(LocketSpoofDialogs.showTimeSpoofer(host, () -> {
                        self.subtitles.syncSpoofSubtitles();
                        self.subtitles.showRestartBanner();
                    }))));
            self.liveRefreshCallbacks.add(() -> timeGroup.refreshSummary(LocketSettings.TIME_SPOOF_MILLIS.localizedDescription()));
            self.search.registerSearchEntry(
                    timeRow,
                    timeGroup,
                    "privacy spoof time clock date",
                    "spoofed time timestamp",
                    LocketExtraDialog.FilterCategory.PRIVACY,
                    () -> LocketExtraFormat.isBoolModified(LocketSettings.TIME_SPOOF_ENABLED)
                            || LocketSettings.TIME_SPOOF_MILLIS.get() > 0L);
        }

        self.search.addFeatureToggle(host, card, LocketSettings.HIDE_ACCOUNT_DETAILS, "ic_shield_locked", false,
                LocketStrings.t("locket.hide_name_email_phone_in_settings"), ToggleMode.LIVE, LocketExtraDialog.FilterCategory.PRIVACY,
                "account privacy cover name email phone", enabled -> LocketAccountPrivacy.invalidate(host));
        self.search.addFeatureToggle(host, card, LocketSettings.SCREENSHOT_PRIVACY, "ic_no_photography", false,
                LocketStrings.t("locket.screenshot_privacy"), ToggleMode.LIVE, LocketExtraDialog.FilterCategory.PRIVACY,
                "screen recording capture secure flag", enabled -> LocketScreenshotPrivacy.apply(host));
        self.search.addFeatureToggle(host, card, LocketSettings.HIDE_FROM_RECENTS, "ic_eye_slash", false, LocketStrings.t("locket.hide_locket_in_recents"),
                ToggleMode.LIVE, LocketExtraDialog.FilterCategory.PRIVACY,
                "app switcher overview blank", enabled -> LocketHideFromRecents.apply(host));

        if (LocketSettings.BIOMETRIC_LOCK.isApplied()) {
            View bioRow = self.ui.addToggleRow(card, "ic_shield_locked", LocketTheme.COLOR_GOLD, LocketTheme.COLOR_GOLD_TINT,
                    LocketStrings.t("locket.app_biometric_lock"), LocketSettings.BIOMETRIC_LOCK.localizedDescription(), ToggleMode.LIVE,
                    LocketSettings.BIOMETRIC_LOCK.get(),
                    checked -> LocketSettings.BIOMETRIC_LOCK.set(host, checked), null);
            self.pauseAffectedRows.add(bioRow);
            OptionGroupViews bioGroup = self.ui.addCollapsibleOptionGroup(card,
                    LocketStrings.t("locket.lock_timeout_s", LocketSettings.BIOMETRIC_TIMEOUT.localizedDescription()));
            self.pauseAffectedOptionGroups.add(bioGroup);
            bioGroup.setLazyContentBuilder(() -> {
                final TextView[] timeoutChip = new TextView[1];
                timeoutChip[0] = self.ui.addOptionValueRow(
                        bioGroup.trayContainer,
                        LocketStrings.t("locket.lock_timeout"),
                        LocketSettings.BIOMETRIC_TIMEOUT.localizedDescription(),
                        false,
                        () -> self.pickers.showBiometricTimeoutPicker(host, () -> {
                            String d = LocketSettings.BIOMETRIC_TIMEOUT.localizedDescription();
                            if (timeoutChip[0] != null) {
                                timeoutChip[0].setText(d);
                            }
                            bioGroup.refreshSummary(LocketStrings.t("locket.lock_timeout_s", d));
                        }));
            });
            self.search.registerSearchEntry(
                    bioRow,
                    bioGroup,
                    "privacy app biometric lock fingerprint face pin",
                    "lock timeout seconds minutes",
                    LocketExtraDialog.FilterCategory.PRIVACY,
                    () -> LocketExtraFormat.isBoolModified(LocketSettings.BIOMETRIC_LOCK)
                            || LocketSettings.BIOMETRIC_TIMEOUT.get()
                                    != LocketSettings.BIOMETRIC_TIMEOUT.defaultValue());
        }

        self.search.addFeatureToggle(host, card, LocketSettings.NOTIFICATION_SHIELD, "ic_shield_locked", true,
                LocketStrings.t("locket.notification_privacy_shield"), ToggleMode.LIVE, LocketExtraDialog.FilterCategory.PRIVACY,
                "silence push preview hide", null);
        self.search.addFeatureToggle(host, card, LocketSettings.DISABLE_HISTORY_ADS, "ic_block", false, LocketStrings.t("locket.disable_history_ads"),
                ToggleMode.RESTART, LocketExtraDialog.FilterCategory.PRIVACY, "sponsored cards remove ads", null);
        self.search.addFeatureToggle(host, card, LocketSettings.DISABLE_TELEMETRY, "ic_shield_verified", false, LocketStrings.t("locket.disable_telemetry"),
                ToggleMode.LIVE, LocketExtraDialog.FilterCategory.PRIVACY,
                "analytics firebase sentry appsflyer amplitude", null);
        addPrivacyPair(host, card, LocketTogglePair.REMINDERS);
        self.search.addFeatureToggle(host, card, LocketSettings.STORE_REVIEW_SILENCER, "ic_mute", false,
                LocketStrings.t("locket.disable_store_review_prompts"), ToggleMode.RESTART, LocketExtraDialog.FilterCategory.PRIVACY,
                "play store rating popup", null);
        self.search.addFeatureToggle(host, card, LocketSettings.HIDE_REFERRAL_POPUPS, "ic_block", false,
                LocketStrings.t("locket.hide_rewarded_referral_popups"), ToggleMode.RESTART, LocketExtraDialog.FilterCategory.PRIVACY,
                "invite referral prompt", null);
        self.search.addFeatureToggle(host, card, LocketSettings.HIDE_BIRTHDAY_PROMPT, "ic_block", false, LocketStrings.t("locket.hide_birthday_prompt"),
                ToggleMode.LIVE, LocketExtraDialog.FilterCategory.PRIVACY, "birthday modal bottom sheet popup nag celebrate", null);
        self.search.addFeatureToggle(host, card, LocketSettings.PRIVACY_CHOICES, "ic_shield_verified", false,
                LocketStrings.t("locket.privacy_choices_setting"), ToggleMode.RESTART, LocketExtraDialog.FilterCategory.PRIVACY, "gdpr consent choices", null);
        self.search.addFeatureToggle(host, card, LocketSettings.ACCOUNT_DATA_EXPORT, "ic_save", false, LocketStrings.t("locket.account_data_export"),
                ToggleMode.RESTART, LocketExtraDialog.FilterCategory.PRIVACY, "download data gdpr export", null);
        self.search.addFeatureToggle(host, card, LocketSettings.BYPASS_RECAPTCHA, "ic_shield_verified", false,
                LocketStrings.t("locket.bypass_recaptcha_gates"), ToggleMode.RESTART, LocketExtraDialog.FilterCategory.PRIVACY,
                "captcha verification skip", null);
        self.search.addFeatureToggle(host, card, LocketSettings.UPLOAD_FAILURE_NOTIFICATIONS, "ic_info", false,
                LocketStrings.t("locket.upload_failure_notifications"), ToggleMode.RESTART, LocketExtraDialog.FilterCategory.PRIVACY,
                "moment upload failed alert", null);

        self.search.registerSection(content, LocketStrings.t("locket.privacy_spoofers"), card);
    }

    // ------------------------------------------------------------------
    // Section 9: Widget & System
    // ------------------------------------------------------------------

    void buildWidgetAndSystemSection(Activity host, LinearLayout content) {
        LinearLayout card = self.ui.buildCard();

        if (LocketSettings.WIDGET_REFRESH_MINUTES.isApplied()) {
            final TextView[] refreshChipRef = new TextView[1];
            TextView refreshChip = self.ui.addModeChoiceRow(card, "ic_clock", LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT, LocketStrings.t("locket.widget_refresh_interval"),
                    LocketStrings.t("locket.how_often_the_home_screen_widget_checks_for_new_lockets"), ToggleMode.RESTART,
                    LocketSettings.WIDGET_REFRESH_MINUTES.get() + LocketStrings.t("locket.min"),
                    () -> self.pickers.showWidgetRefreshPicker(host, refreshChipRef[0]));
            refreshChipRef[0] = refreshChip;
            View row = LocketExtraFormat.rowFromChip(refreshChip);
            self.pauseAffectedRows.add(row);
            self.search.registerSearchEntry(
                    row,
                    null,
                    "system widget refresh interval minutes background alarm",
                    "",
                    LocketExtraDialog.FilterCategory.SYSTEM,
                    () -> LocketSettings.WIDGET_REFRESH_MINUTES.get()
                            != LocketSettings.WIDGET_REFRESH_MINUTES.defaultValue());

            View nightRow = self.ui.addToggleRow(card, "ic_moon_stars", LocketTheme.COLOR_WHITE_88,
                    LocketTheme.COLOR_WHITE_08, LocketStrings.t("locket.pause_widget_refreshes_at_night"),
                    LocketSettings.WIDGET_PAUSE_NIGHT.localizedDescription(), ToggleMode.LIVE,
                    LocketSettings.WIDGET_PAUSE_NIGHT.get(),
                    checked -> LocketSettings.WIDGET_PAUSE_NIGHT.set(host, checked), null);
            self.pauseAffectedRows.add(nightRow);
            OptionGroupViews nightGroup = self.ui.addCollapsibleOptionGroup(card, LocketStrings.t("locket.sleep_window_s", self.fmt.formatWidgetNightHours()));
            self.pauseAffectedOptionGroups.add(nightGroup);
            nightGroup.setLazyContentBuilder(() -> {
                final TextView[] windowChip = new TextView[1];
                windowChip[0] = self.ui.addOptionValueRow(
                        nightGroup.trayContainer,
                        LocketStrings.t("locket.sleep_hours_window"),
                        self.fmt.formatWidgetNightHours(),
                        false,
                        () -> self.pickers.showWidgetNightHoursSheet(host, () -> {
                            String w = self.fmt.formatWidgetNightHours();
                            if (windowChip[0] != null) {
                                windowChip[0].setText(w);
                            }
                            nightGroup.refreshSummary(LocketStrings.t("locket.sleep_window_s", w));
                        }));
            });
            self.search.registerSearchEntry(
                    nightRow,
                    nightGroup,
                    "system widget pause night sleep hours",
                    "sleep hours window start end",
                    LocketExtraDialog.FilterCategory.SYSTEM,
                    () -> LocketExtraFormat.isBoolModified(LocketSettings.WIDGET_PAUSE_NIGHT)
                            || isWidgetSleepWindowModified());

            View battRow = self.ui.addToggleRow(card, "ic_battery", LocketTheme.COLOR_WHITE_88, LocketTheme.COLOR_WHITE_08,
                    LocketStrings.t("locket.pause_widget_on_low_battery"), LocketSettings.WIDGET_PAUSE_LOW_BATTERY.localizedDescription(),
                    ToggleMode.LIVE, LocketSettings.WIDGET_PAUSE_LOW_BATTERY.get(),
                    checked -> LocketSettings.WIDGET_PAUSE_LOW_BATTERY.set(host, checked), null);
            self.pauseAffectedRows.add(battRow);
            OptionGroupViews battGroup = self.ui.addCollapsibleOptionGroup(card,
                    LocketStrings.t("locket.threshold_s", LocketSettings.WIDGET_LOW_BATTERY_PCT.get() + "%"));
            self.pauseAffectedOptionGroups.add(battGroup);
            battGroup.setLazyContentBuilder(() -> {
                final TextView[] battChip = new TextView[1];
                battChip[0] = self.ui.addOptionValueRow(
                        battGroup.trayContainer,
                        LocketStrings.t("locket.low_battery_threshold"),
                        LocketSettings.WIDGET_LOW_BATTERY_PCT.get() + "%",
                        false,
                        () -> self.pickers.showWidgetBatteryThresholdPicker(host, () -> {
                            String pct = LocketSettings.WIDGET_LOW_BATTERY_PCT.get() + "%";
                            if (battChip[0] != null) {
                                battChip[0].setText(pct);
                            }
                            battGroup.refreshSummary(LocketStrings.t("locket.threshold_s", pct));
                        }));
            });
            self.search.registerSearchEntry(
                    battRow,
                    battGroup,
                    "system widget pause low battery power saver",
                    "low battery threshold percent",
                    LocketExtraDialog.FilterCategory.SYSTEM,
                    () -> LocketExtraFormat.isBoolModified(LocketSettings.WIDGET_PAUSE_LOW_BATTERY)
                            || LocketSettings.WIDGET_LOW_BATTERY_PCT.get()
                                    != LocketSettings.WIDGET_LOW_BATTERY_PCT.defaultValue());
        }

        self.search.addFeatureToggle(host, card, LocketSettings.WIDGET_FRIENDS, "ic_people", true,
                LocketStrings.t("locket.widget_friends"), ToggleMode.LIVE, LocketExtraDialog.FilterCategory.SYSTEM,
                "home screen widget only some friends choose filter", enabled -> LocketWidgetFriends.changed(host));
        if (LocketSettings.WIDGET_FRIENDS.isApplied()) {
            TextView[] chip = new TextView[1];
            chip[0] = self.ui.addOptionValueRow(card, LocketStrings.t("locket.widget_friends_choose"),
                    LocketWidgetFriends.summary(), false, () -> LocketWidgetFriends.showManager(host,
                            () -> chip[0].setText(LocketWidgetFriends.summary())));
            self.search.registerSearchEntry(LocketExtraFormat.rowFromChip(chip[0]), null,
                    "widget friends choose filter", "", LocketExtraDialog.FilterCategory.SYSTEM, null);
        }
        self.search.addFeatureToggle(host, card, LocketSettings.WIDGET_DOUBLE_TAP, "ic_heart", true,
                LocketStrings.t("locket.widget_double_tap"), ToggleMode.LIVE, LocketExtraDialog.FilterCategory.SYSTEM,
                "home screen widget like react yellow heart", enabled -> LocketWidgetTap.refresh(host));

        if (LocketSettings.CUSTOM_WIDGET.isApplied()) {
            self.search.addFeatureToggle(host, card, LocketSettings.WIDGET_HIDE_CAPTIONS, "ic_text", false, LocketStrings.t("locket.widget_hide_captions"),
                    ToggleMode.LIVE, LocketExtraDialog.FilterCategory.SYSTEM,
                    "home screen widget text overlay", enabled -> self.fmt.notifyWidgetChanged(host));
            self.search.addFeatureToggle(host, card, LocketSettings.WIDGET_HIDE_SENDER_AVATAR, "ic_eye_slash", false,
                    LocketStrings.t("locket.widget_hide_sender_avatar"), ToggleMode.LIVE, LocketExtraDialog.FilterCategory.SYSTEM,
                    "home screen widget profile picture", enabled -> self.fmt.notifyWidgetChanged(host));
            self.search.addFeatureToggle(host, card, LocketSettings.WIDGET_HIDE_TIMESTAMP, "ic_clock", false,
                    LocketStrings.t("locket.widget_hide_timestamp"), ToggleMode.LIVE,
                    LocketExtraDialog.FilterCategory.SYSTEM, "home screen widget hide timestamp date time age",
                    enabled -> self.fmt.notifyWidgetChanged(host));
            self.search.addFeatureToggle(host, card, LocketSettings.WIDGET_EXACT_TIMESTAMP, "ic_clock", false,
                    LocketStrings.t("locket.widget_exact_timestamp"), ToggleMode.LIVE,
                    LocketExtraDialog.FilterCategory.SYSTEM, "home screen widget relative exact timestamp date time",
                    enabled -> self.fmt.notifyWidgetChanged(host));
            self.search.addFeatureToggle(host, card, LocketSettings.WIDGET_HIDE_BADGES, "ic_sparkle", false,
                    LocketStrings.t("locket.widget_hide_badges_streak"), ToggleMode.LIVE, LocketExtraDialog.FilterCategory.SYSTEM,
                    "home screen widget badge", enabled -> self.fmt.notifyWidgetChanged(host));
            self.search.addFeatureToggle(host, card, LocketSettings.WIDGET_HIDE_FRAME, "ic_widget", false,
                    LocketStrings.t("locket.widget_hide_widget_frame"), ToggleMode.LIVE, LocketExtraDialog.FilterCategory.SYSTEM,
                    "home screen widget decorative border", enabled -> self.fmt.notifyWidgetChanged(host));

            View blurRow = self.ui.addToggleRow(
                    card,
                    "ic_eye_slash",
                    LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT,
                    LocketStrings.t("locket.widget_privacy_blur"),
                    LocketSettings.WIDGET_PRIVACY_BLUR.localizedDescription(),
                    ToggleMode.LIVE,
                    LocketSettings.WIDGET_PRIVACY_BLUR.get(),
                    checked -> {
                        LocketSettings.WIDGET_PRIVACY_BLUR.set(host, checked);
                        self.fmt.notifyWidgetChanged(host);
                    },
                    null);
            self.pauseAffectedRows.add(blurRow);
            OptionGroupViews blurGroup = self.ui.addCollapsibleOptionGroup(card,
                    LocketStrings.t("locket.blur_strength_s", LocketSettings.WIDGET_BLUR_STRENGTH.localizedDescription()));
            self.pauseAffectedOptionGroups.add(blurGroup);
            blurGroup.setLazyContentBuilder(() -> {
                final TextView[] blurChip = new TextView[1];
                blurChip[0] = self.ui.addOptionValueRow(
                        blurGroup.trayContainer,
                        LocketStrings.t("locket.blur_strength"),
                        LocketSettings.WIDGET_BLUR_STRENGTH.localizedDescription(),
                        false,
                        () -> self.pickers.showWidgetBlurStrengthPicker(host, () -> {
                            String d = LocketSettings.WIDGET_BLUR_STRENGTH.localizedDescription();
                            if (blurChip[0] != null) {
                                blurChip[0].setText(d);
                            }
                            blurGroup.refreshSummary(LocketStrings.t("locket.blur_strength_s", d));
                        }));
            });
            self.search.registerSearchEntry(
                    blurRow,
                    blurGroup,
                    "system widget privacy blur home screen",
                    "blur strength light medium heavy",
                    LocketExtraDialog.FilterCategory.SYSTEM,
                    () -> LocketExtraFormat.isBoolModified(LocketSettings.WIDGET_PRIVACY_BLUR)
                            || LocketSettings.WIDGET_BLUR_STRENGTH.get()
                                    != LocketSettings.WIDGET_BLUR_STRENGTH.defaultValue());

            self.search.addFeatureToggle(host, card, LocketSettings.WIDGET_NIGHT_DIMMING, "ic_moon_stars", false,
                    LocketStrings.t("locket.widget_night_dimming"), ToggleMode.LIVE,
                    LocketExtraDialog.FilterCategory.SYSTEM, "system widget dimming bedtime night",
                    enabled -> self.fmt.notifyWidgetChanged(host));
            if (!LocketSettings.WIDGET_REFRESH_MINUTES.isApplied()) {
                TextView[] sleepChip = new TextView[1];
                sleepChip[0] = self.ui.addOptionValueRow(card, LocketStrings.t("locket.sleep_hours_window"),
                        self.fmt.formatWidgetNightHours(), false,
                        () -> self.pickers.showWidgetNightHoursSheet(host,
                                () -> sleepChip[0].setText(self.fmt.formatWidgetNightHours())));
                View sleepRow = LocketExtraFormat.rowFromChip(sleepChip[0]);
                self.pauseAffectedRows.add(sleepRow);
                self.search.registerSearchEntry(sleepRow, null, "system widget dimming sleep hours window start end",
                        "", LocketExtraDialog.FilterCategory.SYSTEM, LocketExtraSystemSections::isWidgetSleepWindowModified);
            }
            addWidgetDimmingLevel(host, card, "locket.widget_night_brightness", LocketSettings.WIDGET_NIGHT_BRIGHTNESS,
                    "system widget dimming night photo brightness");
            addWidgetDimmingLevel(host, card, "locket.widget_night_opacity", LocketSettings.WIDGET_NIGHT_OPACITY,
                    "system widget dimming night photo opacity transparency");
        }

        self.search.addFeatureToggle(host, card, LocketSettings.CONFIG_OVERRIDES_ENABLED, "ic_settings", false, LocketStrings.t("locket.config_overrides"),
                ToggleMode.RESTART, LocketExtraDialog.FilterCategory.SYSTEM, "debug hidden feature config", null);

        if (LocketSettings.UPLOAD_DEBUG.isApplied()) {
            self.search.addFeatureToggle(host, card, LocketSettings.UPLOAD_DEBUG, "ic_bug", false, LocketStrings.t("locket.upload_size_debug"),
                    ToggleMode.LIVE, LocketExtraDialog.FilterCategory.SYSTEM, "debug toast file size logcat", null);
            TextView lastUpSub = self.ui.addActionRow(card, "ic_save", LocketTheme.COLOR_WHITE_88,
                    LocketTheme.COLOR_WHITE_08, LocketStrings.t("locket.last_upload"), LocketUploadDebug.getLastUploadLocalized(),
                    LocketTheme.COLOR_WHITE, null);
            self.search.registerSearchEntry(LocketExtraFormat.rowFromSubtitle(lastUpSub), null, "system debug last upload size", "", LocketExtraDialog.FilterCategory.SYSTEM, null);
        }

        String lastExit = LocketLogger.getLastExitSummary();
        if (lastExit != null) {
            TextView exitSub = self.ui.addActionRow(card, "ic_info", LocketTheme.COLOR_DANGER, LocketTheme.COLOR_DANGER_TINT,
                    LocketStrings.t("locket.last_exit"), lastExit, LocketTheme.COLOR_WHITE, null);
            self.search.registerSearchEntry(LocketExtraFormat.rowFromSubtitle(exitSub), null, "system debug last exit crash anr", "", LocketExtraDialog.FilterCategory.SYSTEM, null);
        }

        TextView restartSub = self.ui.addActionRow(card, "ic_refresh", LocketTheme.COLOR_GOLD, LocketTheme.COLOR_GOLD_TINT,
                LocketStrings.t("locket.restart_locket"), LocketStrings.t("locket.closes_and_reopens_locket_so_changed_settings_take_effect"),
                LocketTheme.COLOR_WHITE, () -> self.pickers.confirmRestart(host));
        self.search.registerSearchEntry(LocketExtraFormat.rowFromSubtitle(restartSub), null, "system restart locket relaunch apply changes", "", LocketExtraDialog.FilterCategory.SYSTEM, null);

        TextView resetSub = self.ui.addActionRow(card, "ic_reset", LocketTheme.COLOR_DANGER, LocketTheme.COLOR_DANGER_TINT,
                LocketStrings.t("locket.reset_settings"), LocketStrings.t("locket.clears_all_saved_locket_extra_settings_back_to_defaults"),
                LocketTheme.COLOR_DANGER, () -> self.pickers.confirmReset(host));
        self.search.registerSearchEntry(LocketExtraFormat.rowFromSubtitle(resetSub), null, "system reset settings defaults clear preferences", "", LocketExtraDialog.FilterCategory.SYSTEM, null);

        self.search.registerSection(content, LocketStrings.t("locket.widget_system"), card);
    }

    private static boolean isWidgetSleepWindowModified() {
        return LocketSettings.WIDGET_NIGHT_START_HOUR.get() != LocketSettings.WIDGET_NIGHT_START_HOUR.defaultValue()
                || LocketSettings.WIDGET_NIGHT_END_HOUR.get() != LocketSettings.WIDGET_NIGHT_END_HOUR.defaultValue();
    }

    private void addWidgetDimmingLevel(Activity host, LinearLayout card, String titleKey, FeatureIntSetting setting,
            String searchText) {
        String title = LocketStrings.t(titleKey);
        TextView[] chip = new TextView[1];
        chip[0] = self.ui.addOptionValueRow(card, title, setting.get() + "%", false,
                () -> self.pickers.showWidgetDimmingLevelPicker(host, title, setting,
                        () -> chip[0].setText(setting.get() + "%")));
        View row = LocketExtraFormat.rowFromChip(chip[0]);
        self.pauseAffectedRows.add(row);
        self.search.registerSearchEntry(row, null, searchText, "", LocketExtraDialog.FilterCategory.SYSTEM,
                () -> setting.get() != setting.defaultValue());
    }

    // ------------------------------------------------------------------
    // Section 10: About & Credits
    // ------------------------------------------------------------------

    void buildAboutSection(Activity host, LinearLayout content) {
        LinearLayout card = self.ui.buildCard();
        float d = self.theme.density();

        View hero = self.ui.addAuthorSpotlightCard(card, "T", "toidicakhia", LocketStrings.t("locket.owner"),
                LocketStrings.t("locket.morphe_app_patches_s", self.fmt.bundleVersion()),
                LocketStrings.t("locket.s_app_v_s", LocketExtraDialog.OWNER_REPO_LABEL, self.fmt.appVersion(host)),
                LocketIcons.buildGitHubDrawable(d, LocketTheme.COLOR_GOLD), LocketStrings.t("locket.github"),
                () -> self.fmt.openExternalUrl(host, LocketExtraDialog.OWNER_REPO_URL, LocketStrings.t("locket.github_url")),
                () -> self.fmt.copyTextWithToast(host, LocketStrings.t("locket.github_url"), LocketExtraDialog.OWNER_REPO_URL, LocketStrings.t("locket.copied_repository_url")),
                LocketIcons.buildKofiDrawable(d, LocketTheme.COLOR_WHITE), LocketStrings.t("locket.donate_ko_fi"),
                () -> self.fmt.openExternalUrl(host, LocketExtraDialog.DONATION_URL, LocketStrings.t("locket.ko_fi_url")),
                () -> self.fmt.copyTextWithToast(host, LocketStrings.t("locket.ko_fi_url"), LocketExtraDialog.DONATION_URL, LocketStrings.t("locket.copied_ko_fi_url")));
        self.search.registerSearchEntry(hero, null,
                "about credits owner toidicakhia morphe app patches github donate ko-fi version bundle", "",
                LocketExtraDialog.FilterCategory.SYSTEM, null);

        View dinoRow = self.ui.addCompactCreditRow(card, LocketIcons.buildGitHubDrawable(d, LocketTheme.COLOR_WHITE_60),
                "dinokhoa", LocketStrings.t("locket.collaborator_maintainer_github_com_n0td1n0kh0a"), "ic_chevron_right",
                () -> self.fmt.openExternalUrl(host, LocketExtraDialog.MAINTAINER_URL, "dinokhoa GitHub"),
                () -> self.fmt.copyTextWithToast(host, LocketStrings.t("locket.github_url"), LocketExtraDialog.MAINTAINER_URL, LocketStrings.t("locket.copied_maintainer_url")));
        self.search.registerSearchEntry(dinoRow, null, "about credits collaborator maintainer dinokhoa", "", LocketExtraDialog.FilterCategory.SYSTEM, null);

        View akiraRow = self.ui.addCompactCreditRow(card, LocketIcons.buildGitHubDrawable(d, LocketTheme.COLOR_WHITE_60),
                "RyuuseiAkira", LocketStrings.t("locket.settings_ui_restored_features_adapted_from_ryuuseiakira_lock"),
                "ic_chevron_right", () -> self.fmt.openExternalUrl(host, LocketExtraDialog.AKIRA_REPO_URL, "locket-patches GitHub"),
                () -> self.fmt.copyTextWithToast(host, LocketStrings.t("locket.github_url"), LocketExtraDialog.AKIRA_REPO_URL, LocketStrings.t("locket.copied_locket_patches_url")));
        self.search.registerSearchEntry(akiraRow, null, "about credits akira ryuuseiakira locket-patches ui", "", LocketExtraDialog.FilterCategory.SYSTEM, null);

        View kazeRow = self.ui.addCompactCreditRow(card, LocketIcons.buildGitHubDrawable(d, LocketTheme.COLOR_WHITE_60),
                "k4z3x0r", LocketStrings.t("locket.upstream_credits_k4z3x0r_kazexor_patches_gpl_3_0"), "ic_chevron_right",
                () -> self.fmt.openExternalUrl(host, LocketExtraDialog.KAZEXOR_REPO_URL, "kazexor-patches GitHub"),
                () -> self.fmt.copyTextWithToast(host, LocketStrings.t("locket.github_url"), LocketExtraDialog.KAZEXOR_REPO_URL, LocketStrings.t("locket.copied_kazexor_patches_url")));
        self.search.registerSearchEntry(kazeRow, null, "about credits upstream kazexor k4z3x0r", "", LocketExtraDialog.FilterCategory.SYSTEM, null);

        TextView discSub = self.ui.addActionRow(card, "ic_shield_verified", LocketTheme.COLOR_WHITE_60,
                LocketTheme.COLOR_WHITE_08, LocketStrings.t("locket.official_source_disclaimer"),
                LocketStrings.t("locket.if_you_paid_for_this_build_or_got_it_from_anywhere_other_tha"),
                LocketTheme.COLOR_WHITE_88, null);
        self.search.registerSearchEntry(LocketExtraFormat.rowFromSubtitle(discSub), null, "about disclaimer official source free gpl", "", LocketExtraDialog.FilterCategory.SYSTEM, null);

        self.search.registerSection(content, LocketStrings.t("locket.about_credits"), card);
    }
}
