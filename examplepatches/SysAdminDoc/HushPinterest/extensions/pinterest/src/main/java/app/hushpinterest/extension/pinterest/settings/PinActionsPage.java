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
import android.preference.PreferenceCategory;
import android.preference.PreferenceScreen;
import android.preference.SwitchPreference;

import java.util.Collections;
import java.util.Set;

import app.hushpinterest.extension.shared.L10n;
import app.hushpinterest.extension.shared.Utils;
import app.hushpinterest.extension.shared.settings.BooleanSetting;

/** The Pin actions page: downloads, the long-press menu and sharing. */
@SuppressWarnings("deprecation")
final class PinActionsPage {
    private PinActionsPage() {}

    static void add(HushPinterestPreferenceFragment page, PreferenceScreen screen, Context context, Set<PatchFamily> build) {
        if (!Collections.disjoint(build, PatchFamily.ACTIONS_PAGE)) {
            PreferenceCategory actions = category(screen, L10n.t("Pin actions"));
            patchToggle(actions, context, build, PatchFamily.DOWNLOAD_PINS, Settings.DOWNLOAD_PINS,
                    L10n.t("Download pins"), L10n.t("Download a pin, or select several pins in a grid. Saves videos "
                        + "and original images, or the largest size Pinterest has."), SettingsIcons.DOWNLOADS);
            if (build.contains(PatchFamily.DOWNLOAD_PINS)) {
                // Download pins' second switch, drawn like Plain pin links: Pause turns it off with the first.
                actions.addPreference(mark(toggle(context, Settings.SAVE_IN_PINTEREST_FOLDER, L10n.t("Save in Pinterest's folder"),
                        L10n.t("Saves to Pictures/100PINT/Pins with Pinterest's own images, instead of the Download folder.")),
                        SettingsIcons.DOWNLOADS));
                actions.addPreference(mark(new DownloadFolderPreference(page, context), SettingsIcons.DOWNLOADS));
                // Android holds each download to the limits it was queued with, so the summaries say "new".
                actions.addPreference(mark(toggle(context, Settings.DOWNLOAD_UNMETERED_ONLY,
                        L10n.t("Download on unmetered networks only"),
                        L10n.t("New downloads wait for an unmetered network, usually home Wi-Fi. Metered Wi-Fi and most "
                            + "hotspots don't qualify. Queued downloads keep their original rule.")),
                        SettingsIcons.DOWNLOADS));
                actions.addPreference(mark(toggle(context, Settings.DOWNLOAD_NO_ROAMING, L10n.t("No downloads while roaming"),
                        L10n.t("New downloads avoid roaming data. They wait for Wi-Fi or your home mobile network. "
                            + "Queued downloads keep their original rule.")),
                        SettingsIcons.DOWNLOADS));
                actions.addPreference(mark(new DownloadHistoryPreference(context), SettingsIcons.DOWNLOADS));
                // Its own hook is the pin menu row Download pins already adds, so it shows wherever that is installed.
                if (PatchFamily.Capability.COPY_IMAGE.installed()) {
                    actions.addPreference(mark(toggle(context, Settings.COPY_IMAGE, L10n.t("Copy image"),
                            L10n.t("Adds Copy image to the pin menu. It puts the full-size picture on the clipboard, "
                                + "ready to paste into other apps. Needs Download pins on. Videos don't get the row.")),
                            SettingsIcons.DOWNLOADS));
                }
                if (PatchFamily.Capability.SHARE_IMAGE.installed()) {
                    actions.addPreference(mark(toggle(context, Settings.SHARE_IMAGE, L10n.t("Share image"),
                            L10n.t("Adds Share image to the pin menu. It sends the full-size picture itself, not a link, "
                                + "through Android's share menu. Needs Download pins on. Videos don't get the row.")),
                            SettingsIcons.DOWNLOADS));
                }
                if (PatchFamily.Capability.SAVE_AND_DOWNLOAD.installed()) {
                    actions.addPreference(mark(toggle(context, Settings.SAVE_DOWNLOADED_PINS, L10n.t("Save pins you download"),
                            L10n.t("Downloading a pin from its menu also saves it to your profile, unless it's saved already. "
                                + "Grid and board downloads aren't saved. Needs Download pins on.")),
                            SettingsIcons.DOWNLOADS));
                    actions.addPreference(mark(toggle(context, Settings.DOWNLOAD_SAVED_PINS, L10n.t("Download pins you save"),
                            L10n.t("Saving a pin also downloads it, from any screen. Needs Download pins on.")),
                            SettingsIcons.DOWNLOADS));
                }
            }
            patchToggle(actions, context, build, PatchFamily.DOWNLOAD_BOARD, Settings.DOWNLOAD_BOARD,
                    L10n.t("Download board"), L10n.t("Loads the whole board, then downloads up to 5,000 pins, skipping "
                        + "those in Download history. Needs Download pins on."), SettingsIcons.DOWNLOADS);
            if (build.contains(PatchFamily.DOWNLOAD_BOARD)) {
                actions.addPreference(mark(toggle(context, Settings.BOARD_FOLDERS, L10n.t("Board folders"),
                        L10n.t("Puts each board's pins in a folder with the board's name, inside your download folder. "
                            + "Needs Download board on.")), SettingsIcons.DOWNLOADS));
            }
            if (build.contains(PatchFamily.DOWNLOAD_BOARD) && PatchFamily.Capability.BOARD_SHUFFLE.installed()) {
                actions.addPreference(mark(toggle(context, Settings.SHUFFLE_BOARDS, L10n.t("Shuffle boards"),
                        L10n.t("Adds Shuffle to a board's menu to mix up the pins loaded so far. The same row then reads "
                            + "Original order and puts them back. Nothing changes on Pinterest.")), SettingsIcons.DOWNLOADS));
            }
            patchToggle(actions, context, build, PatchFamily.LONG_PRESS_DOWNLOAD, Settings.LONG_PRESS_DOWNLOAD,
                    L10n.t("Long-press download"), L10n.t("Adds Download to a grid pin's long-press menu. Slide onto it "
                        + "and release. Needs Download pins on."),
                    SettingsIcons.DOWNLOADS);
            // View has its own capability: a build without Pinterest's full-screen icon has no row for it.
            if (build.contains(PatchFamily.LONG_PRESS_DOWNLOAD) && PatchFamily.Capability.LONG_PRESS_VIEW.installed()) {
                actions.addPreference(mark(toggle(context, Settings.LONG_PRESS_VIEW, L10n.t("Long-press view"),
                        L10n.t("Adds View to a grid pin's long-press menu. It shows the picture full screen without "
                            + "opening the pin. Pinch or double-tap to zoom. Swipe sideways for the next pin, or up or "
                            + "down to close.")), SettingsIcons.SEARCH));
                actions.addPreference(mark(toggle(context, Settings.VIEWER_ARROWS, L10n.t("Arrows in View"),
                        L10n.t("Adds arrow buttons to View's full-screen picture for the pins before and after it in the "
                            + "grid. Swiping sideways works either way.")), SettingsIcons.SEARCH));
            }
            // Copy (#72) likewise: a build without Pinterest's clipboard icon has no row for it.
            if (build.contains(PatchFamily.LONG_PRESS_DOWNLOAD) && PatchFamily.Capability.LONG_PRESS_COPY.installed()) {
                actions.addPreference(mark(toggle(context, Settings.LONG_PRESS_COPY, L10n.t("Long-press copy"),
                        L10n.t("Adds Copy to a grid pin's long-press menu. It puts the full-size picture on the clipboard, "
                            + "ready to paste into other apps. Videos don't get it.")), SettingsIcons.DOWNLOADS));
            }
            // Delete stands on Pinterest's edit screen: a build where its alert wasn't found has no row for it.
            if (build.contains(PatchFamily.LONG_PRESS_DOWNLOAD) && PatchFamily.Capability.LONG_PRESS_DELETE.installed()) {
                actions.addPreference(mark(toggle(context, Settings.LONG_PRESS_DELETE, L10n.t("Long-press delete"),
                        L10n.t("Adds Delete to the long-press menu on pins you made, and Unsave Pin on pins you saved. "
                            + "Pinterest asks before it removes one. Other people's pins don't get it.")), SettingsIcons.DELETE));
            }
            // Its own hook in the menu's touch handling: a build where that wasn't found has no row.
            if (build.contains(PatchFamily.LONG_PRESS_DOWNLOAD) && PatchFamily.Capability.LONG_PRESS_STAYS.installed()) {
                actions.addPreference(mark(toggle(context, Settings.LONG_PRESS_STAYS, L10n.t("Keep the long-press menu open"),
                        L10n.t("Lifting your finger off a grid pin's long-press menu without choosing leaves it open, "
                            + "so you can tap a button. Tap outside it or press Back to close it.")), SettingsIcons.DOWNLOADS));
            }
            // Their own hook: a build where the buttons' ids weren't found has no rows for them, and
            // Long-press download still works.
            if (build.contains(PatchFamily.LONG_PRESS_DOWNLOAD) && PatchFamily.Capability.LONG_PRESS_CHOICES.installed()) {
                actions.addPreference(mark(longPressChoice(context, Settings.LONG_PRESS_HIDE_SAVE,
                        L10n.t("Hide Save in the long-press menu"), L10n.t("Takes Pinterest's Save button out of a grid "
                            + "pin's long-press menu. Saving from the pin itself still works.")), SettingsIcons.BLOCK));
                actions.addPreference(mark(longPressChoice(context, Settings.LONG_PRESS_HIDE_SEND,
                        L10n.t("Hide Send in the long-press menu"), L10n.t("Takes Pinterest's Send button out of a grid "
                            + "pin's long-press menu. Sharing from the pin itself still works.")), SettingsIcons.BLOCK));
                actions.addPreference(mark(longPressChoice(context, Settings.LONG_PRESS_HIDE_SEND_APP,
                        L10n.t("Hide Send with an app in the long-press menu"), L10n.t("Takes the button that sends a pin "
                            + "straight to WhatsApp or the app you last shared with out of a grid pin's long-press menu. "
                            + "Send still lists every app.")), SettingsIcons.BLOCK));
                actions.addPreference(mark(longPressChoice(context, Settings.LONG_PRESS_HIDE_SEARCH,
                        L10n.t("Hide Search image in the long-press menu"), L10n.t("Takes Pinterest's Search image button "
                            + "out of a grid pin's long-press menu. The lens on a pin you open still searches.")), SettingsIcons.BLOCK));
            }
            // Both are Pinterest experiments its lookup answers (#69): a build where the lookup or the
            // experiment wasn't found has no row for it.
            if (build.contains(PatchFamily.LONG_PRESS_DOWNLOAD) && PatchFamily.Capability.LONG_PRESS_SEE_MORE.installed()) {
                actions.addPreference(mark(toggle(context, Settings.LONG_PRESS_HIDE_SEE_MORE,
                        L10n.t("Hide See more and See less in the long-press menu"), L10n.t("Takes the heart and the crossed-out "
                            + "eye out of a grid pin's long-press menu.")), SettingsIcons.BLOCK));
            }
            if (build.contains(PatchFamily.LONG_PRESS_DOWNLOAD) && PatchFamily.Capability.LONG_PRESS_LIST.installed()) {
                actions.addPreference(mark(new LongPressMenuPreference(context), SettingsIcons.DOWNLOADS));
            }
            patchToggle(actions, context, build, PatchFamily.SYSTEM_SHARE, Settings.SYSTEM_SHARE,
                    L10n.t("System share sheet"), L10n.t("Sharing a pin link opens Android's own share menu."), SettingsIcons.EXPORT);
        }
    }

    /**
     * A switch for one of Pinterest's long-press buttons. Turning on the last of the three while
     * Long-press download, view and copy are all off would leave a menu with nothing in it, which
     * keeps Pinterest's whole menu instead, so a toast says so then. Long-press delete doesn't count,
     * since most pins aren't yours and never get its button.
     */
    static SwitchPreference longPressChoice(Context context, BooleanSetting setting, String title, String summary) {
        SwitchPreference row = toggle(context, setting, title, summary);
        row.setOnPreferenceChangeListener((changed, value) -> {
            if (Boolean.TRUE.equals(value) && !Settings.LONG_PRESS_DOWNLOAD.savedValue() && !Settings.LONG_PRESS_VIEW.savedValue()
                    && !Settings.LONG_PRESS_COPY.savedValue()) {
                boolean rest = true;
                for (BooleanSetting other : new BooleanSetting[]{Settings.LONG_PRESS_HIDE_SAVE, Settings.LONG_PRESS_HIDE_SEND,
                        Settings.LONG_PRESS_HIDE_SEARCH}) {
                    if (other != setting && !other.savedValue()) rest = false;
                }
                if (rest) Utils.showToastLong(L10n.t("With nothing left in it, the menu keeps Pinterest's buttons."));
            }
            return true;
        });
        return row;
    }
}
