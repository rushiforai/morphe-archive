/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ui;

import app.hushpinterest.extension.pinterest.settings.FamilyNames;
import app.hushpinterest.extension.pinterest.settings.LongPressMenuSetting;
import app.hushpinterest.extension.pinterest.settings.PatchFamily;
import app.hushpinterest.extension.pinterest.settings.Settings;
import app.hushpinterest.extension.shared.Utils;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;
import app.hushpinterest.extension.shared.settings.BooleanSetting;

/**
 * Features Pinterest has built and shows only to the accounts its servers put in an experiment
 * (#48). Pinterest asks one method for every experiment's group and checks the answer starts with
 * "enabled". The hook answers first for the experiments behind a HushPinterest switch, and only
 * while that switch is on. Off, paused or any other experiment, Pinterest's own answer stands.
 */
public final class Experiments {
    private Experiments() {}

    /** Pulling a pin you opened down closes it. */
    static final String PULL_TO_DISMISS = "android_closeup_pull_to_dismiss";
    /** Tapping someone else's profile photo on their profile opens it full size. */
    static final String PROFILE_PHOTO = "ce_android_enlarge_other_user_profile_pic";
    /** Videos play at the largest size Pinterest has instead of its usual cap. */
    static final String VIDEO_SIZE = "android_video_remove_track_selector_max_video_size";
    /**
     * Pages run under the gesture bar, which turns see-through, and the bottom bar moves up clear of
     * it (#56). Plain "enabled" leaves out what Pinterest's "enabled_denim_scrim" group adds on top.
     */
    static final String TRANSPARENT_NAV = "hfp_global_nav_transparent_navbar_android";
    /**
     * See more and See less in a grid pin's long-press menu (#69), both behind this one experiment.
     * Its switch hides them, so it answers the group of accounts outside the test.
     */
    static final String SEE_MORE_SEE_LESS = "android_see_more_see_less_long_press";
    /** Whether a long-press opens Pinterest's list menu or the round one (#69), picked by a choice row. */
    static final String LONG_PRESS_LIST = "android_longpress_menu_v2";
    /**
     * The search field in the list Save to sheet. Pinterest adds it to a sheet it has finished
     * loading, for an account with more than ten boards, secret ones included.
     */
    static final String BOARD_SEARCH = "hfp_android_board_picker_searchbar";
    /** The box marked "AI tip" on a pin page, written by Pinterest's AI. */
    static final String AI_TIPS = "android_closeup_genai_insights";
    /**
     * The five tests that move the search bar to the bottom and give the bottom bar fewer buttons.
     * Pinterest uses that layout when any one of them is on, so the switch answers all five.
     */
    static final String BOTTOM_SEARCH_PREFETCHING = "android_search_fos_parity_prefetching";
    static final String BOTTOM_SEARCH_PARITY = "android_search_fos_parity_v3";
    static final String BOTTOM_SEARCH_LANGUAGES = "android_fos_global_i18n";
    static final String BOTTOM_SEARCH_SECOND = "android_search_fos2";
    static final String BOTTOM_SEARCH_ADS = "ads_l13d_main";
    /** The group every check of these experiments looks for. */
    static final String ENABLED = "enabled";
    /** A group no check looks for: Pinterest's answer for an account outside an experiment. */
    static final String CONTROL = "control";
    /**
     * The long-press list's other group: Pinterest checks it exactly, for a list a lift doesn't
     * close, and the check that shows the list still sees it start with "enabled".
     */
    static final String PERSISTING = "enabled_persisting";
    /**
     * A group Pinterest has for nothing, for an experiment that does something in "control" too.
     * One word: Pinterest reads the number after a group's last underscore, and anything else there
     * throws.
     */
    static final String NONE = "none";

    /**
     * Injected first thing in Pinterest's experiment group lookup, with the experiment's name. A
     * group answers for Pinterest; null lets Pinterest look the group up as usual.
     */
    public static String group(String experiment) {
        if (experiment == null) return null;
        switch (experiment) {
            case PULL_TO_DISMISS:
                return answer(FamilyNames.SWIPE_TO_CLOSE_PINS, Settings.SWIPE_TO_CLOSE_PINS);
            case PROFILE_PHOTO:
                return answer(FamilyNames.FULL_SIZE_PROFILE_PHOTOS, Settings.FULL_SIZE_PROFILE_PHOTOS);
            case VIDEO_SIZE:
                return answer(FamilyNames.BEST_VIDEO_QUALITY, Settings.BEST_VIDEO_QUALITY);
            case TRANSPARENT_NAV:
                return answer(FamilyNames.AMOLED_BLACK, Settings.TRANSPARENT_GESTURE_BAR);
            case SEE_MORE_SEE_LESS:
                return installed(PatchFamily.Capability.LONG_PRESS_SEE_MORE)
                        ? answer(FamilyNames.LONG_PRESS_DOWNLOAD, Settings.LONG_PRESS_HIDE_SEE_MORE, CONTROL) : null;
            case LONG_PRESS_LIST:
                return installed(PatchFamily.Capability.LONG_PRESS_LIST) ? longPressMenu() : null;
            case BOARD_SEARCH:
                return installed(PatchFamily.Capability.BOARD_SEARCH)
                        ? answer(FamilyNames.EXPAND_BOARD_LIST, Settings.BOARD_SEARCH) : null;
            case AI_TIPS:
                // "control" still asks the servers for the tip, and the newer pin page draws whatever a
                // pin carries without asking about the experiment.
                return installed(PatchFamily.Capability.AI_TIPS)
                        ? answer(FamilyNames.HIDE_ASSISTANT, Settings.HIDE_AI_TIPS, NONE) : null;
            case BOTTOM_SEARCH_PREFETCHING:
            case BOTTOM_SEARCH_PARITY:
            case BOTTOM_SEARCH_LANGUAGES:
            case BOTTOM_SEARCH_SECOND:
            case BOTTOM_SEARCH_ADS:
                return installed(PatchFamily.Capability.SEARCH_BAR_TOP)
                        ? answer(FamilyNames.HIDE_NAVIGATION_BUTTONS, Settings.SEARCH_BAR_TOP, CONTROL) : null;
            default:
                return null;
        }
    }

    private static String answer(String family, BooleanSetting setting) {
        return answer(family, setting, ENABLED);
    }

    private static String answer(String family, BooleanSetting setting, String group) {
        try {
            if (!UiHooks.enabled(family, setting)) return null;
            HookStatus.counted(family, "experiment answered");
            return group;
        } catch (Throwable failure) {
            HookStatus.threw(family, "experiment answer", failure);
            return null;
        }
    }

    /** The group for the long-press menu that was picked, or null to leave it to Pinterest. */
    private static String longPressMenu() {
        HookStatus.invoked(FamilyNames.LONG_PRESS_DOWNLOAD);
        try {
            if (!Utils.settingsReady()) return null;
            String menu = LongPressMenuSetting.PICKED.get();
            boolean list = LongPressMenuSetting.LIST.equals(menu);
            if (!list && !LongPressMenuSetting.ROUND.equals(menu)) return null;
            HookStatus.counted(FamilyNames.LONG_PRESS_DOWNLOAD, "experiment answered");
            if (!list) return CONTROL;
            // Pinterest's own staying variant of the list: a lift on no row leaves it open, and a tap
            // outside closes it, which is what Keep the long-press menu open does for the round menu.
            return installed(PatchFamily.Capability.LONG_PRESS_STAYS) && Settings.LONG_PRESS_STAYS.get()
                    ? PERSISTING : ENABLED;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.LONG_PRESS_DOWNLOAD, "experiment answer", failure);
            return null;
        }
    }

    /**
     * A switch that sits beside other hooks in its patch shares the lookup with other patches, so a
     * build that went in without its own hook (an imported settings file can still hold it on)
     * leaves Pinterest's answer.
     */
    private static boolean installed(PatchFamily.Capability capability) {
        try {
            return capability.installed();
        } catch (Throwable failure) {
            HookStatus.threw(capability.family.patchName, "capability read", failure);
            return false;
        }
    }
}
