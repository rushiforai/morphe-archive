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

import static app.hushpinterest.extension.pinterest.settings.HushPinterestPreferenceFragment.RELEASE_NOTES;
import static app.hushpinterest.extension.pinterest.settings.HushPinterestPreferenceFragment.RELEASE_NOTES_URL;
import static app.hushpinterest.extension.pinterest.settings.HushPinterestPreferenceFragment.UPDATE_INSTRUCTIONS;
import static app.hushpinterest.extension.pinterest.settings.HushPinterestPreferenceFragment.UPDATE_INSTRUCTIONS_URL;
import static app.hushpinterest.extension.pinterest.settings.SettingsRows.category;
import static app.hushpinterest.extension.pinterest.settings.SettingsRows.mark;
import static app.hushpinterest.extension.pinterest.settings.SettingsRows.patchToggle;
import static app.hushpinterest.extension.pinterest.settings.SettingsRows.toggle;

import android.content.Context;
import android.preference.PreferenceCategory;
import android.preference.PreferenceScreen;

import java.util.Set;

import app.hushpinterest.extension.shared.L10n;

/** The Updates page: the release check and its links. */
@SuppressWarnings("deprecation")
final class UpdatesPage {
    private UpdatesPage() {}

    static void add(HushPinterestPreferenceFragment page, PreferenceScreen screen, Context context, Set<PatchFamily> build) {
        // In every build: the release check is the settings entry's own, not a patch's. Its switch
        // is one Pause turns off, so it sits above the Pause row with the rest.
        PreferenceCategory updates = category(screen, L10n.t("Updates"));
        patchToggle(updates, context, build, PatchFamily.DISABLE_UPDATE_NAG, Settings.DISABLE_UPDATE_NAG,
                L10n.t("Disable update nag"), L10n.t("Hides Play Store pop-ups asking you to update Pinterest. A "
                    + "pop-up that's already open stays."), SettingsIcons.BLOCK);
        updates.addPreference(mark(toggle(context, Settings.CHECK_FOR_RELEASES, L10n.t("Check for new HushPinterest releases"),
                L10n.t("Once a day, when Pinterest starts, checks GitHub for a newer HushPinterest and tells you at "
                    + "the top of these settings. Nothing is downloaded.")), SettingsIcons.BELL));
        updates.addPreference(mark(page.checkNowRow(context), SettingsIcons.UPDATES));
        updates.addPreference(mark(page.releaseLink(context, RELEASE_NOTES, L10n.t("Release notes"),
                L10n.t("Read HushPinterest releases on GitHub. Nothing is downloaded here."), RELEASE_NOTES_URL), SettingsIcons.OPENING));
        updates.addPreference(mark(page.releaseLink(context, UPDATE_INSTRUCTIONS, L10n.t("Update instructions"),
                L10n.t("Open the installation steps on GitHub."), UPDATE_INSTRUCTIONS_URL), SettingsIcons.OPENING));
        ReleaseCheck.watch(page);
    }
}
