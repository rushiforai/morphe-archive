/*
 * Forked from https://github.com/SysAdminDoc/HushTelegram at 8c54a1d (GPL-3.0),
 * modified for HushPinterest (Pinterest), 2026.
 *
 * Forked from https://github.com/SysAdminDoc/HushThreads at b141524 (GPL-3.0),
 * modified for HushTelegram (Telegram), 2026.
 *
 * Forked from https://github.com/SysAdminDoc/Hushfacebook at c15d4f79 (GPL-3.0),
 * modified for HushThreads (Threads), 2026.
 *
 * Copyright 2026 Hushfacebook contributors
 * https://github.com/SysAdminDoc/Hushfacebook
 *
 * Built on SysAdminDoc/hushfeed (GPL-3.0).
 */
package app.hushpinterest.extension.pinterest.settings;

import static app.hushpinterest.extension.pinterest.settings.SettingsRows.category;
import static app.hushpinterest.extension.pinterest.settings.SettingsRows.mark;
import static app.hushpinterest.extension.pinterest.settings.SettingsRows.patchToggle;
import static app.hushpinterest.extension.pinterest.settings.SettingsRows.toggle;

import android.content.Context;
import android.preference.Preference;
import android.preference.PreferenceCategory;
import android.preference.PreferenceScreen;

import java.util.Collections;
import java.util.Set;

import app.hushpinterest.extension.pinterest.settings.SettingsRows.Row;
import app.hushpinterest.extension.pinterest.ui.PinPageArrows;
import app.hushpinterest.extension.pinterest.ui.SplashLogo;
import app.hushpinterest.extension.shared.L10n;
import app.hushpinterest.extension.shared.Utils;

/** The Interface page: the bottom bar, the pin page, boards, saving and Pinterest's look. */
@SuppressWarnings("deprecation")
final class InterfacePage {
    private InterfacePage() {}

    static void add(HushPinterestPreferenceFragment page, PreferenceScreen screen, Context context, Set<PatchFamily> build) {
        if (!Collections.disjoint(build, PatchFamily.INTERFACE_PAGE)) {
            PreferenceCategory ui = category(screen, L10n.t("Interface"));
            patchToggle(ui, context, build, PatchFamily.HIDE_SCREENSHOT_SHARE, Settings.HIDE_SCREENSHOT_SHARE,
                    L10n.t("No screenshot share menu"),
                    L10n.t("Stops Pinterest from suggesting you share a screenshot. Screenshots still work. Restart "
                        + "Pinterest to see the change."), SettingsIcons.BLOCK);
            patchToggle(ui, context, build, PatchFamily.HIDE_ASSISTANT, Settings.HIDE_ASSISTANT,
                    L10n.t("Hide Assistant"),
                    L10n.t("Takes Pinterest's AI Assistant out of search, boards and pins. Search works as usual. "
                        + "The change shows the next time the screen updates."), SettingsIcons.BLOCK);
            // A Pinterest experiment its lookup answers: a build where it wasn't found has no row for it.
            if (build.contains(PatchFamily.HIDE_ASSISTANT) && PatchFamily.Capability.AI_TIPS.installed()) {
                ui.addPreference(mark(toggle(context, Settings.HIDE_AI_TIPS, L10n.t("Hide AI tips on pins"),
                        L10n.t("Leaves out the box marked AI tip that Pinterest's AI writes on some pins you open. Only "
                            + "some accounts get it. The change shows on the next pin you open.")), SettingsIcons.BLOCK));
            }
            patchToggle(ui, context, build, PatchFamily.HIDE_SEARCH_HISTORY, Settings.HIDE_SEARCH_HISTORY,
                    L10n.t("Hide search history"),
                    L10n.t("Hides your recent searches. It doesn't delete your account's search history. The change "
                        + "shows the next time the screen updates."), SettingsIcons.BLOCK);
            if (build.contains(PatchFamily.HIDE_SEARCH_HISTORY) && PatchFamily.Capability.SEARCH_LANDING.installed()) {
                ui.addPreference(mark(toggle(context, Settings.BLANK_SEARCH_PAGE, L10n.t("Blank Search page"),
                        L10n.t("Leaves only the search bar on the Search page, with nothing under it. Searching works "
                            + "as usual. The change shows the next time the page updates.")), SettingsIcons.BLOCK));
            }
            if (build.contains(PatchFamily.HIDE_SEARCH_HISTORY) && PatchFamily.Capability.SEARCH_SUGGESTIONS.installed()) {
                ui.addPreference(mark(toggle(context, Settings.HIDE_SEARCH_SUGGESTIONS, L10n.t("Hide suggested searches"),
                        L10n.t("The colored searches under the search bar on search results no longer show. The filter "
                            + "button stays. The change shows the next time you search.")), SettingsIcons.BLOCK));
            }
            patchToggle(ui, context, build, PatchFamily.HIDE_NAVIGATION_BUTTONS, Settings.HIDE_NAV_CREATE,
                    L10n.t("Hide Create button"), L10n.t("Hides Create in the bottom bar and at the top of Home. The "
                        + "change shows the next time they update."), SettingsIcons.BLOCK);
            patchToggle(ui, context, build, PatchFamily.HIDE_NAVIGATION_BUTTONS, Settings.HIDE_NAV_NOTIFICATIONS,
                    L10n.t("Hide Notifications button"), L10n.t("Hides Notifications in the bottom bar, and Notifications "
                        + "or Inbox at the top of Home. The change shows the next time they update."), SettingsIcons.BLOCK);
            patchToggle(ui, context, build, PatchFamily.HIDE_NAVIGATION_BUTTONS, Settings.HIDE_NAV_SEARCH,
                    L10n.t("Hide Search button"), L10n.t("Hides Search in the bottom bar. The change shows the next "
                        + "time the bar updates."), SettingsIcons.BLOCK);
            if (build.contains(PatchFamily.HIDE_NAVIGATION_BUTTONS) && PatchFamily.Capability.MESSAGES_TAB.installed()) {
                ui.addPreference(mark(toggle(context, Settings.MESSAGES_TAB, L10n.t("Messages tab"),
                        L10n.t("Adds Messages to the end of the bottom bar. It opens Pinterest's own list of "
                            + "conversations, with a red dot on it when you have unread messages. The change shows "
                            + "the next time the bar updates.")), SettingsIcons.MENU));
            }
            if (build.contains(PatchFamily.HIDE_NAVIGATION_BUTTONS) && PatchFamily.Capability.BAR_NAMES.installed()) {
                ui.addPreference(mark(toggle(context, Settings.HIDE_BAR_NAMES, L10n.t("Hide bottom bar names"),
                        L10n.t("Takes the names out from under the icons in the bottom bar, so the bar is icons only "
                            + "and shorter again. Restart Pinterest to see the change.")), SettingsIcons.BLOCK));
            }
            if (build.contains(PatchFamily.HIDE_NAVIGATION_BUTTONS) && PatchFamily.Capability.HOME_TABS.installed()) {
                ui.addPreference(mark(toggle(context, Settings.HIDE_HOME_TABS, L10n.t("Hide Home tabs"),
                        L10n.t("Takes the row of tabs, All and your board names, off the top of Home. The change "
                            + "shows the next time Home updates.")), SettingsIcons.BLOCK));
            }
            // Pinterest's experiments for the bottom layout, answered in its lookup: no row where none was found.
            if (build.contains(PatchFamily.HIDE_NAVIGATION_BUTTONS) && PatchFamily.Capability.SEARCH_BAR_TOP.installed()) {
                ui.addPreference(mark(toggle(context, Settings.SEARCH_BAR_TOP, L10n.t("Search bar at the top"),
                        L10n.t("Some accounts have the search bar at the bottom of the screen, where the keyboard can "
                            + "cover it. This puts it back at the top and brings back the usual bottom bar. Restart "
                            + "Pinterest to see the change.")), SettingsIcons.SEARCH));
            }
            if (build.contains(PatchFamily.HIDE_NAVIGATION_BUTTONS) && PatchFamily.Capability.SEARCH_KEYBOARD.installed()) {
                ui.addPreference(mark(toggle(context, Settings.SEARCH_TAB_KEYBOARD, L10n.t("Second Search tap opens the keyboard"),
                        L10n.t("On the Search page, pressing Search in the bottom bar again puts the cursor in the "
                            + "search bar and opens the keyboard.")), SettingsIcons.SEARCH));
            }
            // Its own hook, on the dot Pinterest draws: no rows where that wasn't found.
            if (build.contains(PatchFamily.HIDE_NAVIGATION_BUTTONS) && PatchFamily.Capability.NAV_BADGE.installed()) {
                ui.addPreference(mark(toggle(context, Settings.HIDE_NAV_BADGE, L10n.t("Hide Notifications dot"),
                        L10n.t("Hides the red dot on Notifications in the bottom bar and at the top of Home. Your "
                            + "notifications still come in. The change shows the next time the dot updates.")),
                        SettingsIcons.BLOCK));
                ui.addPreference(mark(new NavBadgeColorPreference(context), SettingsIcons.DARK_MODE));
            }
            if (build.contains(PatchFamily.HIDE_NAVIGATION_BUTTONS) && PatchFamily.Capability.LANDING_TAB.installed()) {
                ui.addPreference(mark(new LandingTabPreference(context), SettingsIcons.SETTINGS));
                ui.addPreference(mark(new OpeningBoardPreference(context), SettingsIcons.SETTINGS));
            }
            patchToggle(ui, context, build, PatchFamily.HIDE_HEADER_BUTTONS, Settings.HIDE_HEADER_BUTTONS,
                    L10n.t("Hide header buttons"),
                    L10n.t("Hides the small icon buttons at the end of the top bar. Back, text buttons and account "
                        + "controls stay. The change shows the next time the bar updates."), SettingsIcons.BLOCK);
            if (build.contains(PatchFamily.HIDE_HEADER_BUTTONS) && PatchFamily.Capability.CREATOR_HUB.installed()) {
                ui.addPreference(mark(toggle(context, Settings.HIDE_CREATOR_HUB, L10n.t("Hide Creator Hub and board suggestions"),
                        L10n.t("Takes the Creator Hub button and the \"Keep track of what inspires you\" board "
                            + "suggestions off your profile. Creator Hub is still in Pinterest's settings. The change "
                            + "shows the next time your profile loads.")), SettingsIcons.BLOCK));
            }
            // Each surface has its own hook and its own switch, so a build where Pinterest's bottom bar, comments,
            // pin menu, Save to sheet, other sheets or board and profile buttons weren't found has no row for them,
            // and the rows it does have keep their own words.
            if (build.contains(PatchFamily.AMOLED_BLACK) && PatchFamily.Capability.BOTTOM_BAR.installed()) {
                ui.addPreference(mark(toggle(context, Settings.BLACK_BOTTOM_BAR, L10n.t("Black bottom bar"),
                        L10n.t("In dark mode, paints the bottom bar pure black to match the page, which also saves a "
                            + "little battery on OLED screens. Light mode stays as it is. The change shows the next time "
                            + "the bar redraws.")), SettingsIcons.DARK_MODE));
                // The strip under the bar keeps Pinterest's color unless asked for (#56, #48).
                ui.addPreference(mark(toggle(context, Settings.BLACK_GESTURE_STRIP, L10n.t("Black gesture strip"),
                        L10n.t("In dark mode, paints the strip behind the gesture bar or navigation buttons pure black "
                            + "once Pinterest's launch logo is gone. Black bottom bar alone leaves that strip in Pinterest's "
                            + "color. Light mode stays as it is.")),
                        SettingsIcons.DARK_MODE));
            }
            if (build.contains(PatchFamily.AMOLED_BLACK) && PatchFamily.Capability.BLACK_COMMENTS.installed()) {
                ui.addPreference(mark(toggle(context, Settings.BLACK_COMMENTS, L10n.t("Black comments"),
                        L10n.t("In dark mode, paints the comments sheet and its reply bar pure black. Light mode stays "
                            + "as it is. The change shows the next time you open comments.")), SettingsIcons.DARK_MODE));
            }
            if (build.contains(PatchFamily.AMOLED_BLACK) && PatchFamily.Capability.BLACK_PIN_MENU.installed()) {
                ui.addPreference(mark(toggle(context, Settings.BLACK_PIN_MENU, L10n.t("Black pin menu"),
                        L10n.t("In dark mode, paints a pin's menu pure black. Light mode stays as it is. The change "
                            + "shows the next time you open the menu.")), SettingsIcons.DARK_MODE));
            }
            if (build.contains(PatchFamily.AMOLED_BLACK) && PatchFamily.Capability.BLACK_SAVE_SHEET.installed()) {
                ui.addPreference(mark(toggle(context, Settings.BLACK_SAVE_SHEET, L10n.t("Black Save to sheet"),
                        L10n.t("In dark mode, paints the sheet that lists your boards when you save a pin pure black. "
                            + "Light mode stays as it is. The change shows the next time you save a pin.")),
                        SettingsIcons.DARK_MODE));
            }
            if (build.contains(PatchFamily.AMOLED_BLACK) && PatchFamily.Capability.BLACK_SHEETS.installed()) {
                ui.addPreference(mark(toggle(context, Settings.BLACK_SHEETS, L10n.t("Black menus and sheets"),
                        L10n.t("In dark mode, paints the other menus and sheets that slide up pure black, such as Create and "
                            + "a board's sort and options menus. Light mode stays as it is. The change shows the next time "
                            + "you open one.")),
                        SettingsIcons.DARK_MODE));
            }
            if (build.contains(PatchFamily.AMOLED_BLACK) && PatchFamily.Capability.BLACK_BOARDS.installed()) {
                ui.addPreference(mark(toggle(context, Settings.BLACK_BOARDS, L10n.t("Black board and profile buttons"),
                        L10n.t("In dark mode, paints the gray bar that floats over a board and the filter buttons on your "
                            + "profile pure black, along with the empty cover on Edit board. Light mode stays as it is. The "
                            + "change shows the next time you open a board or your profile.")),
                        SettingsIcons.DARK_MODE));
            }
            if (build.contains(PatchFamily.AMOLED_BLACK) && PatchFamily.Capability.BLACK_TOASTS.installed()) {
                ui.addPreference(mark(toggle(context, Settings.BLACK_TOASTS, L10n.t("Black toasts"),
                        L10n.t("In dark mode, paints the messages Pinterest pops up, such as the one after you save or "
                            + "download a pin, pure black. Light mode stays as it is. The change shows on the next message.")),
                        SettingsIcons.DARK_MODE));
            }
            if (build.contains(PatchFamily.AMOLED_BLACK) && (PatchFamily.Capability.BLACK_BUTTONS.installed()
                    || PatchFamily.Capability.BLACK_SEARCH_GUIDES.installed()
                    || PatchFamily.Capability.BLACK_SETTINGS_CARD.installed()
                    || PatchFamily.Capability.BLACK_SEARCH_BUBBLES.installed())) {
                ui.addPreference(mark(toggle(context, Settings.BLACK_BUTTONS, L10n.t("Black buttons"),
                        L10n.t("In dark mode, paints Pinterest's gray buttons, such as Message and Edit profile on a "
                            + "profile, pure black and keeps their labels. The chips over search results and the Refine your "
                            + "search rows go black too, and so does your account card in settings. Light mode stays as it "
                            + "is. The change shows the "
                            + "next time Pinterest draws a button.")),
                        SettingsIcons.DARK_MODE));
            }
            // Pinterest's own see-through navigation, which it shows only to some accounts (#56).
            if (build.contains(PatchFamily.AMOLED_BLACK) && PatchFamily.Capability.TRANSPARENT_GESTURE_BAR.installed()) {
                ui.addPreference(mark(toggle(context, Settings.TRANSPARENT_GESTURE_BAR, L10n.t("Transparent gesture bar"),
                        L10n.t("Lets the page show through behind the gesture bar or navigation buttons at the bottom of "
                            + "the screen. Pinterest already does this for some accounts. Its bottom bar moves up to stay "
                            + "clear of the gesture bar. A change applies the next time Pinterest starts.")),
                        SettingsIcons.DARK_MODE));
            }
            // The band behind the clock, cleared the same way, with the icons kept readable, and open
            // pins, Home and Search scrolling up under it (#56). A build whose pages weren't found
            // keeps them below the status bar, and its row doesn't promise otherwise.
            if (build.contains(PatchFamily.AMOLED_BLACK) && PatchFamily.Capability.TRANSPARENT_STATUS_BAR.installed()) {
                ui.addPreference(mark(toggle(context, Settings.TRANSPARENT_STATUS_BAR, L10n.t("Transparent status bar"),
                        !PatchFamily.Capability.PIN_UNDER_STATUS_BAR.installed()
                            ? L10n.t("Lets the page show through behind the status bar at the top of the screen, where the "
                                + "clock sits. The clock and icons stay readable on light and dark pages. A change applies "
                                + "the next time Pinterest starts.")
                            : PatchFamily.Capability.PAGES_UNDER_STATUS_BAR.installed()
                            ? L10n.t("Lets the page show through behind the status bar at the top of the screen, where the "
                                + "clock sits. Open pins, Home and Search scroll up under it. The clock and icons stay "
                                + "readable on light and dark pages. A change applies the next time Pinterest starts.")
                            : L10n.t("Lets the page show through behind the status bar at the top of the screen, where the "
                                + "clock sits. An open pin scrolls up under it. The clock and icons stay readable on light "
                                + "and dark pages. A change applies the next time Pinterest starts.")),
                        SettingsIcons.DARK_MODE));
            }
            patchToggle(ui, context, build, PatchFamily.HIDE_CLOSEUP_BUTTONS, Settings.HIDE_CLOSEUP_BACK,
                    L10n.t("Hide back arrow on pins"),
                    L10n.t("Hides the back arrow that floats over a pin you open. Your phone's back gesture or button "
                        + "still leaves the pin. The change shows on the next pin you open."), SettingsIcons.BLOCK);
            patchToggle(ui, context, build, PatchFamily.HIDE_CLOSEUP_BUTTONS, Settings.HIDE_CLOSEUP_LENS,
                    L10n.t("Hide lens button on pins"),
                    L10n.t("Hides the visual search button in the corner of a pin you open. Search image in the pin "
                        + "menu still works. The change shows on the next pin you open."), SettingsIcons.BLOCK);
            // Its own hook: a build where the label's flag wasn't found has no row for it, and both
            // buttons above still work.
            if (build.contains(PatchFamily.HIDE_CLOSEUP_BUTTONS) && PatchFamily.Capability.CLOSEUP_SEARCH_LABEL.installed()) {
                ui.addPreference(mark(toggle(context, Settings.HIDE_CLOSEUP_SEARCH_LABEL, L10n.t("Hide Search image label on pins"),
                        L10n.t("Keeps the lens button on a pin you open but leaves off its glow and the Search image "
                            + "label Pinterest adds to it on your first pins each day. Tapping the lens still searches. "
                            + "The change shows on the next pin you open.")), SettingsIcons.BLOCK));
            }
            if (build.contains(PatchFamily.HIDE_CLOSEUP_BUTTONS) && PatchFamily.Capability.CLOSEUP_ACTION_BAR.installed()) {
                ui.addPreference(mark(toggle(context, Settings.HIDE_CLOSEUP_LIKE, L10n.t("Hide like button on pins"),
                        L10n.t("Hides the heart under a pin you open, along with its count. The change shows on the "
                            + "next pin you open.")), SettingsIcons.BLOCK));
                ui.addPreference(mark(toggle(context, Settings.HIDE_CLOSEUP_COMMENTS, L10n.t("Hide comment button on pins"),
                        L10n.t("Hides the comment button under a pin you open. The change shows on the next pin you "
                            + "open.")), SettingsIcons.BLOCK));
                ui.addPreference(mark(toggle(context, Settings.HIDE_CLOSEUP_SHARE, L10n.t("Hide share button on pins"),
                        L10n.t("Hides the share button under a pin you open. The change shows on the next pin you "
                            + "open.")), SettingsIcons.BLOCK));
                ui.addPreference(mark(toggle(context, Settings.HIDE_CLOSEUP_MORE, L10n.t("Hide more button on pins"),
                        L10n.t("Hides the three dots under a pin you open. Their menu, Download pin included, can't be "
                            + "opened from that page while this is on. The change shows on the next pin you open.")),
                        SettingsIcons.BLOCK));
            }
            if (build.contains(PatchFamily.HIDE_CLOSEUP_BUTTONS) && PatchFamily.Capability.CLOSEUP_REMIX.installed()) {
                ui.addPreference(mark(toggle(context, Settings.HIDE_CLOSEUP_REMIX, L10n.t("Hide Remix button on pins"),
                        L10n.t("Hides the Remix button on a pin you open. The change shows on the next pin you open.")),
                        SettingsIcons.BLOCK));
            }
            if (build.contains(PatchFamily.HIDE_CLOSEUP_BUTTONS) && PatchFamily.Capability.CLOSEUP_SHUFFLES.installed()) {
                ui.addPreference(mark(toggle(context, Settings.HIDE_CLOSEUP_SHUFFLES, L10n.t("Hide Made with Shuffles"),
                        L10n.t("Takes the Made with Shuffles label off the picture of a pin made in Pinterest's "
                            + "Shuffles app. The change shows on the next pin you open.")), SettingsIcons.BLOCK));
            }
            if (build.contains(PatchFamily.HIDE_CLOSEUP_BUTTONS) && PatchFamily.Capability.CLOSEUP_REMIXED_FROM.installed()) {
                ui.addPreference(mark(toggle(context, Settings.HIDE_CLOSEUP_REMIXED_FROM, L10n.t("Hide Remixed from"),
                        L10n.t("Takes the Remixed from line, with the name of the pin it came from, off a remixed pin "
                            + "you open. The change shows on the next pin you open.")), SettingsIcons.BLOCK));
            }
            if (build.contains(PatchFamily.HIDE_CLOSEUP_BUTTONS) && PatchFamily.Capability.CLOSEUP_VISIT_SITE.installed()) {
                ui.addPreference(mark(toggle(context, Settings.HIDE_CLOSEUP_VISIT_SITE, L10n.t("Hide Visit site button on pins"),
                        L10n.t("Hides the Visit site button under a pin that links to a website. The change shows on "
                            + "the next pin you open.")), SettingsIcons.BLOCK));
            }
            if (build.contains(PatchFamily.HIDE_CLOSEUP_BUTTONS) && PatchFamily.Capability.CLOSEUP_SAVE_BUTTON.installed()) {
                ui.addPreference(mark(toggle(context, Settings.SMALLER_SAVE_BUTTON, L10n.t("Smaller Save button on pins"),
                        L10n.t("Shrinks the red Save button on a pin you open to four fifths of its size, keeping its "
                            + "spot at the end of the row. The change shows on the next pin you open.")),
                        SettingsIcons.TOOLS));
                ui.addPreference(mark(new SaveButtonColorPreference(context), SettingsIcons.DARK_MODE));
                ui.addPreference(mark(toggle(context, Settings.SAVE_COLOR_ON_RED_BUTTONS, L10n.t("Save color on other red buttons"),
                        L10n.t("Paints Pinterest's other red buttons, such as Follow and Done, the color you picked for "
                            + "the Save button. Pick that color first. The change shows the next time Pinterest draws a "
                            + "button.")),
                        SettingsIcons.DARK_MODE));
            }
            patchToggle(ui, context, build, PatchFamily.HIDE_CREATOR_NAME, Settings.HIDE_CREATOR_NAME,
                    L10n.t("Hide creator name on pins"),
                    L10n.t("Hides the creator's name and badge under a pin you open. Their picture stays and still "
                        + "opens their profile. The change shows on the next pin you open."), SettingsIcons.BLOCK);
            patchToggle(ui, context, build, PatchFamily.HIDE_PIN_AUTHOR, Settings.HIDE_PIN_AUTHOR,
                    L10n.t("Hide pin author"),
                    L10n.t("Removes the creator's whole row, picture and name included, from under a pin you open. The "
                        + "change shows on the next pin you open."), SettingsIcons.BLOCK);
            patchToggle(ui, context, build, PatchFamily.HIDE_PIN_DESCRIPTION, Settings.HIDE_PIN_DESCRIPTION,
                    L10n.t("Hide pin title and description"),
                    L10n.t("Removes the title and description under a pin you open. The likes and comments bar stays, "
                        + "and so do the posted date and image size when they're on. The change shows on the next pin "
                        + "you open."), SettingsIcons.BLOCK);
            // The grid's title and its "..." button each have a hook of their own (#57).
            if (build.contains(PatchFamily.HIDE_PIN_DESCRIPTION) && PatchFamily.Capability.GRID_TITLES.installed()) {
                ui.addPreference(mark(toggle(context, Settings.HIDE_GRID_TITLES, L10n.t("Hide titles under grid pins"),
                        L10n.t("Takes the title off the pins in Home, search, boards and related pins, with no space "
                            + "left behind. The change shows the next time a list loads.")), SettingsIcons.BLOCK));
            }
            if (build.contains(PatchFamily.HIDE_PIN_DESCRIPTION) && PatchFamily.Capability.GRID_MENU_BUTTON.installed()) {
                ui.addPreference(mark(toggle(context, Settings.HIDE_GRID_MENU_BUTTON, L10n.t("Hide the menu button under grid pins"),
                        L10n.t("Takes the three dots off the pins in Home, search, boards and related pins. Long-press "
                            + "a pin to open its menu. The change shows the next time a list loads.")), SettingsIcons.BLOCK));
            }
            patchToggle(ui, context, build, PatchFamily.SHOW_IMAGE_SIZE, Settings.SHOW_IMAGE_SIZE,
                    L10n.t("Show image size"),
                    L10n.t("Shows a picture's size and file type under it when you open a pin, beside the posted date "
                        + "when that's on. Pick what it shows in the next row. It reads the largest copy Pinterest sends the app, "
                        + "which can be smaller than the original upload, unless you pick the original a download "
                        + "saves. Videos show nothing. The change shows on the next pin you open."), SettingsIcons.TOOLS);
            if (build.contains(PatchFamily.SHOW_IMAGE_SIZE) && PatchFamily.Capability.IMAGE_SIZE.installed()) {
                ui.addPreference(mark(new ImageSizeShowsPreference(context), SettingsIcons.SETTINGS));
            }
            patchToggle(ui, context, build, PatchFamily.SWIPE_TO_CLOSE_PINS, Settings.SWIPE_TO_CLOSE_PINS,
                    L10n.t("Swipe down to close pins"),
                    L10n.t("Close a pin you opened by pulling it down. Pinterest built this gesture but only gives it to "
                        + "some accounts. Back and the back arrow work as before. The change shows on the next pin you "
                        + "open."), SettingsIcons.TOOLS);
            // Its own hook in Pinterest's pin pages: a build where those weren't found has no row.
            if (build.contains(PatchFamily.SWIPE_TO_CLOSE_PINS) && PatchFamily.Capability.PIN_PAGE_ARROWS.installed()) {
                ui.addPreference(mark(toggle(context, Settings.PIN_PAGE_ARROWS, L10n.t("Arrows on pin pages"),
                        L10n.t("Adds arrow buttons to a pin you opened for the pins before and after it, where a sideways "
                            + "swipe would take you. Swiping works either way. Drag an arrow to move it anywhere, and "
                            + "it stays there on every pin. The change shows on the next pin you open.")), SettingsIcons.TOOLS));
                ui.addPreference(mark(toggle(context, Settings.PLAIN_ARROWS, L10n.t("Plain arrows"),
                        L10n.t("Draws the arrows on pin pages and in View without their dark circle, with a soft shadow "
                            + "so they still show on a white picture.")), SettingsIcons.SETTINGS));
                ui.addPreference(mark(putArrowsBackRow(context), SettingsIcons.SETTINGS));
            }
            // Its own hook in Pinterest's activity: a build where that wasn't found has no row.
            if (build.contains(PatchFamily.SWIPE_TO_CLOSE_PINS) && PatchFamily.Capability.VOLUME_KEYS.installed()) {
                ui.addPreference(mark(toggle(context, Settings.VOLUME_KEYS_CHANGE_PINS, L10n.t("Volume buttons change pins"),
                        L10n.t("On a pin you opened, and in View, volume down goes to the next pin and volume up to the "
                            + "one before. While it's on, the volume buttons don't change the volume there, videos "
                            + "included. Everywhere else they work as always.")), SettingsIcons.TOOLS));
            }
            // Its own hook in the pager, which finds pin pages through the arrows' hook.
            if (build.contains(PatchFamily.SWIPE_TO_CLOSE_PINS) && PatchFamily.Capability.LOAD_AHEAD.installed()) {
                ui.addPreference(mark(toggle(context, Settings.LOAD_PINS_AHEAD, L10n.t("Load pins ahead"),
                        L10n.t("A pin you opened keeps more pins ready before and after it, so quick swipes don't wait "
                            + "for each one to load. Pinterest keeps one. Pick how many in the next row. The change "
                            + "shows on the next pin you open.")), SettingsIcons.TOOLS));
                ui.addPreference(mark(new PinsAheadPreference(context), SettingsIcons.SETTINGS));
            }
            // Its own hook in Pinterest's check for opening a pin alone: a build where that wasn't found has no row.
            if (build.contains(PatchFamily.SWIPE_TO_CLOSE_PINS) && PatchFamily.Capability.SWIPE_BETWEEN_PINS.installed()) {
                ui.addPreference(mark(toggle(context, Settings.SWIPE_BETWEEN_PINS, L10n.t("Swipe between pins"),
                        L10n.t("Swipe sideways on a pin you opened to go to the next pin or the one before. Pinterest takes "
                            + "that away from new accounts, ones back after a long break and some others. The arrows, "
                            + "the full screen button and the volume buttons need it, so they turn it on too. The "
                            + "change shows on the next pin you open.")), SettingsIcons.TOOLS));
            }
            // Rides on the arrows' hook, and on names Pinterest's pin pages keep: a build without them has no row.
            if (build.contains(PatchFamily.SWIPE_TO_CLOSE_PINS) && PatchFamily.Capability.PIN_PAGE_FULL_SCREEN.installed()) {
                ui.addPreference(mark(toggle(context, Settings.PIN_PAGE_FULL_SCREEN, L10n.t("Full screen button on pin pages"),
                        L10n.t("Adds a button to the side of a pin you opened that shows its picture full screen. It sits "
                            + "just under the next arrow and moves with it. In full screen, swipe sideways for the pins "
                            + "before and after it, and swipe up or down or press Back to leave on the last pin you saw. "
                            + "Videos are skipped. The change shows on the next pin you open.")), SettingsIcons.TOOLS));
            }
            patchToggle(ui, context, build, PatchFamily.FULL_SIZE_PROFILE_PHOTOS, Settings.FULL_SIZE_PROFILE_PHOTOS,
                    L10n.t("Full-size profile photos"),
                    L10n.t("Tap someone's profile photo on their profile to see it full size. Pinterest already does this "
                        + "for some accounts. The change shows on the next profile you open."), SettingsIcons.TOOLS);
            patchToggle(ui, context, build, PatchFamily.BEST_VIDEO_QUALITY, Settings.BEST_VIDEO_QUALITY,
                    L10n.t("Best video quality"),
                    L10n.t("Plays videos at the largest size Pinterest has instead of capping them. Pinterest already does "
                        + "this for some accounts. It uses more data. The change shows on the next video you open."), SettingsIcons.TOOLS);
            patchToggle(ui, context, build, PatchFamily.PIN_VIDEO_PLAYBACK, Settings.NO_PIN_VIDEO_AUTOPLAY,
                    L10n.t("Don't autoplay pin videos"),
                    L10n.t("A video on a pin you open or swipe to waits for you to tap play instead of starting on its own. "
                        + "A pin you go back to stays paused too. The change shows on the next pin you open."), SettingsIcons.TOOLS);
            patchToggle(ui, context, build, PatchFamily.PIN_VIDEO_PLAYBACK, Settings.START_PIN_VIDEOS_MUTED,
                    L10n.t("Start pin videos muted"),
                    L10n.t("Every pin video you open or swipe to starts with the sound off, even if you turned it on for the "
                        + "last one. Tap the speaker to hear it. The change shows on the next pin you open."), SettingsIcons.TOOLS);
            patchToggle(ui, context, build, PatchFamily.HIDE_HIGHLIGHT_RING, Settings.HIDE_HIGHLIGHT_RING,
                    L10n.t("Hide blue highlight ring"),
                    L10n.t("Stops the thick blue ring Pinterest draws over buttons such as Save to point out a feature."), SettingsIcons.BLOCK);
            patchToggle(ui, context, build, PatchFamily.HIDE_VISUAL_SEARCH_THUMBNAILS, Settings.HIDE_VISUAL_SEARCH_THUMBNAILS,
                    L10n.t("Hide visual search thumbnails"),
                    L10n.t("Keeps a pin's lens button plain, without the little stack of cropped pictures Pinterest "
                        + "puts on it. The change shows on the next pin you open."), SettingsIcons.BLOCK);
            patchToggle(ui, context, build, PatchFamily.PINCH_TO_ZOOM_ONLY, Settings.PINCH_TO_ZOOM_ONLY,
                    L10n.t("Pinch to zoom only"),
                    L10n.t("Pinching a pin's picture opens it full screen, where you can zoom in and drag it around, instead "
                        + "of loading pins that look like it. The change shows the next time you pinch a pin."), SettingsIcons.TOOLS);
            patchToggle(ui, context, build, PatchFamily.HIDE_RELATED_PINS, Settings.HIDE_RELATED_PINS,
                    L10n.t("Hide related pins"),
                    L10n.t("Leaves the grid of more pins out from under a pin you open, so it doesn't load. "
                        + "The change shows on the next pin you open."), SettingsIcons.BLOCK);
            patchToggle(ui, context, build, PatchFamily.FOLD_RELATED_PINS, Settings.FOLD_RELATED_PINS,
                    L10n.t("Fold related pins"),
                    L10n.t("Puts an arrow under a pin you open. Related pins stay folded and don't load until you tap "
                        + "it, and tapping again folds them. Your last choice is kept. Hide related pins wins when "
                        + "both are on. The change shows on the next pin you open."), SettingsIcons.TOOLS);
            patchToggle(ui, context, build, PatchFamily.LET_SCREEN_SLEEP, Settings.LET_SCREEN_SLEEP,
                    L10n.t("Let the screen sleep"),
                    L10n.t("Pinterest keeps the screen on while a video is on it, playing or not, so an open pin "
                        + "can keep the phone awake. With this on, the screen turns off after your phone's usual "
                        + "timeout, videos included. The change shows on the next pin you open."), SettingsIcons.TOOLS);
            patchToggle(ui, context, build, PatchFamily.CUSTOM_SAVE_SOUND, Settings.CUSTOM_SAVE_SOUND,
                    L10n.t("Custom save sound"),
                    L10n.t("Plays the sound you pick below when you save a pin, instead of Pinterest's. With no sound "
                        + "picked, Pinterest's plays."), SettingsIcons.BELL);
            if (build.contains(PatchFamily.CUSTOM_SAVE_SOUND)) {
                ui.addPreference(mark(new SaveSoundPreference(page, context), SettingsIcons.BELL));
                // Its own hook, on Pinterest's chime for a save into a board: no row where that wasn't found.
                if (PatchFamily.Capability.BOARD_SAVE_SOUND.installed()) {
                    ui.addPreference(mark(new SaveSoundPreference(page, context, true), SettingsIcons.BELL));
                }
                ui.addPreference(mark(new SaveSoundVolumePreference(context), SettingsIcons.BELL));
                ui.addPreference(mark(new SaveSoundVolumePreference(context, true), SettingsIcons.BELL));
            }
            if (build.contains(PatchFamily.CUSTOM_SAVE_SOUND) && PatchFamily.Capability.SILENT_SAVE_TAPS.installed()) {
                ui.addPreference(mark(toggle(context, Settings.SILENT_SAVE_TAPS, L10n.t("No tap sound when saving"),
                        L10n.t("Turns off the soft tap you hear when you tap Save on a pin or pick a board to save it "
                            + "to. A sound you picked above still plays. The change shows on the next pins and "
                            + "boards that load.")), SettingsIcons.BELL));
            }
            if (build.contains(PatchFamily.CUSTOM_SPLASH_LOGO)) {
                // Not a patchToggle: the logo works whole without the holiday hook, so its row has no part to miss.
                ui.addPreference(mark(toggle(context, Settings.CUSTOM_SPLASH_LOGO, L10n.t("Custom splash logo"),
                        SplashLogo.pickedWhenPatching(context)
                            ? L10n.t("Shows the logo you picked when patching on the screen you see while Pinterest starts. "
                                + "It's part of this build, so it can show with this off too. To get Pinterest's logo "
                                + "back, patch again without picking one.")
                            : L10n.t("Shows the logo picked when patching on the screen you see while Pinterest starts, "
                                + "instead of Pinterest's. Android 13 and newer. It shows from the next start.")),
                        SettingsIcons.OPENING));
                // Its own hook, on Pinterest's check for the animation: no row where that wasn't found.
                if (PatchFamily.Capability.HOLIDAY_LAUNCH.installed()) {
                    ui.addPreference(mark(toggle(context, Settings.HIDE_HOLIDAY_ANIMATION,
                            L10n.t("Hide holiday animation"),
                            L10n.t("Skips the seasonal animation Pinterest plays when it opens, so the app goes "
                                + "straight to Home. Pinterest's own logo stays. The change shows the next time "
                                + "Pinterest starts.")), SettingsIcons.OPENING));
                }
            }
            patchToggle(ui, context, build, PatchFamily.CUSTOM_FONT, Settings.CUSTOM_FONT,
                    L10n.t("Custom font"),
                    L10n.t("Shows Pinterest's text in the font you pick below, the system font or a font file. "
                        + "Icons keep their own font. Restart Pinterest to see the change."), SettingsIcons.TOOLS);
            if (build.contains(PatchFamily.CUSTOM_FONT)) {
                ui.addPreference(mark(new FontFilePreference(page, context), SettingsIcons.TOOLS));
            }
            patchToggle(ui, context, build, PatchFamily.BOARD_TABS, Settings.HIDE_BOARD_TAB_BUTTON,
                    L10n.t("Hide See board on board tabs"),
                    L10n.t("Takes the See board button off the picture at the top of a board tab on Home. "
                        + "The change shows the next time the tab opens."), SettingsIcons.BLOCK);
            patchToggle(ui, context, build, PatchFamily.BOARD_TABS, Settings.HIDE_BOARD_TAB_SUBTITLE,
                    L10n.t("Hide More ideas for on board tabs"),
                    L10n.t("Takes More ideas for and any other small text off that picture, so only the board "
                        + "name is left. The change shows the next time the tab opens."), SettingsIcons.BLOCK);
            if (build.contains(PatchFamily.BOARD_TABS)) {
                ui.addPreference(mark(new BoardTabPositionPreference(context), SettingsIcons.SETTINGS));
            }
            if (build.contains(PatchFamily.BOARD_TABS) && PatchFamily.Capability.BOARD_TAB_COVERS.installed()) {
                ui.addPreference(mark(toggle(context, Settings.BOARD_TAB_COVERS, L10n.t("Choose board tab covers"),
                        L10n.t("Long-press the picture at the top of a board tab on Home to keep it, use a pin "
                            + "or a photo, or go black.")), SettingsIcons.SETTINGS));
                ui.addPreference(mark(new BoardCoverDimmingPreference(context), SettingsIcons.SETTINGS));
            }
            patchToggle(ui, context, build, PatchFamily.HIDE_PIN_MENU_ITEMS, Settings.HIDE_PIN_MENU_COLLAGE,
                    L10n.t("Hide collage menu items"),
                    L10n.t("Hides Add to collage and Remix collage in pin menus you open from now on. A menu that's "
                        + "already open won't change."), SettingsIcons.BLOCK);
            patchToggle(ui, context, build, PatchFamily.HIDE_PIN_MENU_ITEMS, Settings.HIDE_PIN_MENU_VISUAL_SEARCH,
                    L10n.t("Hide Search image menu item"),
                    L10n.t("Hides Search image in pin menus you open from now on. A menu that's already open won't "
                        + "change."), SettingsIcons.BLOCK);
            patchToggle(ui, context, build, PatchFamily.HIDE_PIN_MENU_ITEMS, Settings.HIDE_PIN_MENU_PIN_BOOST,
                    L10n.t("Hide Promote pin menu item"),
                    L10n.t("Hides Promote pin in pin menus you open from now on. A menu that's already open won't "
                        + "change."), SettingsIcons.BLOCK);
            if (build.contains(PatchFamily.HIDE_PIN_MENU_ITEMS) && PatchFamily.Capability.PIN_MENU_ROWS.installed()) {
                ui.addPreference(mark(toggle(context, Settings.HIDE_PIN_MENU_ROWS, L10n.t("Hide pin menu rows"),
                        L10n.t("Hides the rows you pick below from pin menus you open from now on. A menu that's "
                            + "already open won't change.")), SettingsIcons.BLOCK));
                ui.addPreference(mark(new PinMenuRowsPreference(page, context), SettingsIcons.BLOCK));
            }
            patchToggle(ui, context, build, PatchFamily.HIDE_COMMENTS, Settings.HIDE_COMMENTS,
                    L10n.t("Hide comments"),
                    L10n.t("Hides comments and comment previews under pins. It doesn't change who can comment. The "
                        + "change shows the next time the screen updates."), SettingsIcons.BLOCK);
            // Its own hooks: a build where the suggested replies row wasn't found has no row for it, and
            // Hide comments above it still works.
            if (build.contains(PatchFamily.HIDE_COMMENTS) && PatchFamily.Capability.SUGGESTED_REPLIES.installed()) {
                ui.addPreference(mark(toggle(context, Settings.HIDE_SUGGESTED_REPLIES, L10n.t("Hide suggested replies"),
                        L10n.t("Hides the row of suggested replies next to the comment box. You can still write and "
                            + "post your own comment. The change shows the next time you open comments.")),
                        SettingsIcons.BLOCK));
            }
            // The previews collapse under Hide comments too, so with it on this switch can't bring
            // them back. The row says so then (updatePreferenceAvailability keeps that current) and
            // keeps its own saved choice for when it's off.
            if (build.contains(PatchFamily.HIDE_COMMENTS) && PatchFamily.Capability.COMMENT_PREVIEWS.installed()) {
                ui.addPreference(mark(toggle(context, Settings.HIDE_COMMENT_PREVIEWS, L10n.t("Hide comment previews"),
                        commentPreviewsSummary(Settings.HIDE_COMMENTS.savedValue())), SettingsIcons.BLOCK));
            }
            patchToggle(ui, context, build, PatchFamily.HIDE_TOPIC_SUGGESTIONS, Settings.HIDE_TOPIC_SUGGESTIONS,
                    L10n.t("Hide topic suggestions"),
                    L10n.t("Hides the \"Ideas you might love\" row of topic bubbles under pins the next time Pinterest shows it. Comments and related pins stay."), SettingsIcons.BLOCK);
            patchToggle(ui, context, build, PatchFamily.QUIET_EMAIL_REMINDER, Settings.QUIET_EMAIL_REMINDER,
                    L10n.t("Quiet email reminders"),
                    L10n.t("Dismisses the optional reminder to confirm your email. A reminder that's already open "
                        + "stays. Account checks and sign-in still work as usual."), SettingsIcons.BELL);
            patchToggle(ui, context, build, PatchFamily.HIDE_SURVEY_PROMPTS, Settings.HIDE_SURVEY_PROMPTS,
                    L10n.t("Hide survey prompts"),
                    L10n.t("Turns down Pinterest's \"Got a minute?\" survey invite before it pops up, the way Maybe later "
                        + "does, so that survey doesn't come back. Advertiser-sponsored polls don't pop up either. An "
                        + "invite that's already open stays."), SettingsIcons.BELL);
            patchToggle(ui, context, build, PatchFamily.HIDE_POPUP_BANNERS, Settings.HIDE_POPUP_BANNERS,
                    L10n.t("Hide pop-up banners"),
                    L10n.t("Closes the banners Pinterest pops up over your feed, such as \"Shop recommended merchants\", the way their X does, so that one doesn't come back. A banner that's already open stays."), SettingsIcons.BELL);
            // Its own hook, on the activity that shows the banner: no row where that wasn't found.
            if (build.contains(PatchFamily.HIDE_POPUP_BANNERS) && PatchFamily.Capability.OFFLINE_BANNER.installed()) {
                ui.addPreference(mark(toggle(context, Settings.HIDE_OFFLINE_BANNER, L10n.t("Hide offline banner"),
                        L10n.t("The bar at the top that says you're offline, then back online, no longer shows. The "
                            + "change shows the next time your connection drops.")), SettingsIcons.BELL));
            }
            // Its own hooks, on the store that keeps Pinterest's tips: no row where they weren't found.
            if (build.contains(PatchFamily.HIDE_POPUP_BANNERS) && PatchFamily.Capability.TIPS.installed()) {
                ui.addPreference(mark(toggle(context, Settings.HIDE_TIPS, L10n.t("Hide tips and tooltips"),
                        L10n.t("Turns down Pinterest's how-to tips, like the hint on the Save button, the "
                            + "first-time tours it shows again and the \"Invite collaborators\" pop-up after you save. "
                            + "A tip that's already open stays.")), SettingsIcons.BELL));
            }
            // The same hooks, by one experience's name: no row where the build doesn't name that hint.
            if (build.contains(PatchFamily.HIDE_POPUP_BANNERS) && PatchFamily.Capability.SAVE_BUTTON_HINT.installed()) {
                ui.addPreference(mark(toggle(context, Settings.HIDE_SAVE_BUTTON_HINT, L10n.t("Hide Save button hint"),
                        L10n.t("Only the save-for-later hint Pinterest shows on the Save button is turned down. "
                            + "Every other tip keeps showing. A hint that's already open stays.")), SettingsIcons.BELL));
            }
            patchToggle(ui, context, build, PatchFamily.HIDE_SAVE_TOASTS, Settings.HIDE_SAVE_TOASTS,
                    L10n.t("Hide save toasts"),
                    L10n.t("Saving a pin no longer shows the \"Saved to\" message or a suggestion to follow its creator. The pin is still saved."), SettingsIcons.BELL);
            if (build.contains(PatchFamily.HIDE_SAVE_TOASTS) && PatchFamily.Capability.DOWNLOAD_TOASTS.installed()) {
                ui.addPreference(mark(toggle(context, Settings.HIDE_DOWNLOAD_TOASTS, L10n.t("Hide download toasts"),
                        L10n.t("Downloading a pin no longer shows the message that it started or finished. Errors still "
                            + "show, and Android's own download notification stays.")), SettingsIcons.BELL));
            }
            patchToggle(ui, context, build, PatchFamily.ORIGINAL_IMAGES, Settings.ORIGINAL_IMAGES,
                    L10n.t("Original-quality images"),
                    L10n.t("Shows the original image instead of the large size in pin closeups and collages, when "
                        + "Pinterest has one. Uses more data. Pins already loaded change the next time they load."), SettingsIcons.FEED);
            patchToggle(ui, context, build, PatchFamily.SHOW_POSTED_DATE, Settings.SHOW_POSTED_DATE,
                    L10n.t("Show posted date"),
                    L10n.t("Shows the day a pin was posted under its title. It shows on the next pin you open."), SettingsIcons.ABOUT);
            patchToggle(ui, context, build, PatchFamily.HIDE_SUGGESTED_BOARDS, Settings.HIDE_SUGGESTED_BOARDS,
                    L10n.t("Hide suggested boards"),
                    L10n.t("When you save a pin, hides the board Pinterest suggests under your own boards. Your own "
                        + "boards stay. The change shows the next time you save a pin."), SettingsIcons.BLOCK);
            patchToggle(ui, context, build, PatchFamily.EXPAND_BOARD_LIST, Settings.EXPAND_BOARD_LIST,
                    L10n.t("Expand board list"),
                    L10n.t("Opens the sheet that lists your boards all the way up when you save a pin, so more boards "
                        + "show without dragging it. The change shows the next time you save a pin."), SettingsIcons.FEED);
            if (build.contains(PatchFamily.EXPAND_BOARD_LIST)) {
                ui.addPreference(mark(new BoardSheetSizePreference(context), SettingsIcons.FEED));
            }
            // Its own hook, on the pause after a board tap: no row where that wasn't found.
            if (build.contains(PatchFamily.EXPAND_BOARD_LIST) && PatchFamily.Capability.BOARD_SAVE_PAUSE.installed()) {
                ui.addPreference(mark(toggle(context, Settings.SAVE_RIGHT_AWAY, L10n.t("Save right away"),
                        L10n.t("When you save from a pin you opened, Pinterest waits a moment after you tap a board "
                            + "before it saves. With this on, it saves and closes the sheet at once. A save that "
                            + "fails still tells you.")), SettingsIcons.FEED));
            }
            // Its own experiment: no row where Pinterest no longer reads it.
            if (build.contains(PatchFamily.EXPAND_BOARD_LIST) && PatchFamily.Capability.BOARD_SEARCH.installed()) {
                ui.addPreference(mark(toggle(context, Settings.BOARD_SEARCH, L10n.t("Board search box"),
                        L10n.t("Adds Pinterest's own search box to the Save to sheet, so you can find a board by "
                            + "typing its name. Pinterest shows it once you have more than 10 boards. The change "
                            + "shows the next time you save a pin.")), SettingsIcons.FEED));
            }
            patchToggle(ui, context, build, PatchFamily.BOARD_ORDER_WHEN_SAVING, Settings.BOARD_ORDER_WHEN_SAVING,
                    L10n.t("Board order when saving"),
                    L10n.t("Lists your boards in the Save to sheet in the order your profile shows them, a custom order "
                        + "included, instead of A to Z. The change shows the next time you save a pin."), SettingsIcons.FEED);
            // Its own hooks on the saves that skip the sheet: no row where those weren't found.
            if (build.contains(PatchFamily.BOARD_ORDER_WHEN_SAVING) && PatchFamily.Capability.ALWAYS_ASK_FOR_BOARD.installed()) {
                ui.addPreference(mark(toggle(context, Settings.ALWAYS_ASK_FOR_BOARD, L10n.t("Always ask for a board"),
                        L10n.t("A Save that Pinterest would send straight to your profile opens the Save to sheet instead, "
                            + "so you pick the board. The sheet's own Profile row still saves to your profile. The change "
                            + "shows the next time you save a pin.")), SettingsIcons.FEED));
            }
        }
    }

    /** What Hide comment previews does, or why it can't while Hide comments hides the whole section. */
    static String commentPreviewsSummary(boolean hideComments) {
        if (hideComments) {
            return L10n.t("Hide comments is on and already hides the whole comments section, previews included. This "
                + "switch keeps its setting for when Hide comments is off.");
        }
        return L10n.t("Hides the comments and comment photos shown under a pin. The comment box and the way into all "
            + "comments stay. The change shows the next time the screen updates.");
    }

    /**
     * Put the arrows back (#48): a tap moves both pin page arrows back to the sides, on a pin page
     * open behind settings too. Nothing opens, so the row goes without a chevron.
     */
    private static Preference putArrowsBackRow(Context context) {
        Row row = new Row(context);
        row.setKey("action_put_arrows_back");
        row.setTitle(L10n.t("Put the arrows back"));
        row.setPersistent(false);
        row.actsAtOnce = true;
        row.setSummary(putArrowsBackSummary());
        row.setOnPreferenceClickListener(tapped -> {
            boolean moved = PinPageArrows.moved();
            PinPageArrows.putBack();
            tapped.setSummary(putArrowsBackSummary());
            Utils.showToastLong(moved ? L10n.t("The arrows are back at the sides.")
                    : L10n.t("The arrows are already at the sides."));
            return true;
        });
        return row;
    }

    static String putArrowsBackSummary() {
        return PinPageArrows.moved()
                ? L10n.t("You moved an arrow. Tap to put both back at the sides of the pin.")
                : L10n.t("Both arrows sit at the sides of the pin. Drag one on a pin page to move it.");
    }
}
