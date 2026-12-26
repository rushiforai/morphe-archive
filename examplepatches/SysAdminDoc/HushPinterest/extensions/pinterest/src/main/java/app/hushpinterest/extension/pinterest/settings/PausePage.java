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

import static app.hushpinterest.extension.pinterest.settings.HushPinterestPreferenceFragment.STAYS_WHILE_PAUSED;
import static app.hushpinterest.extension.pinterest.settings.SettingsRows.category;
import static app.hushpinterest.extension.pinterest.settings.SettingsRows.info;
import static app.hushpinterest.extension.pinterest.settings.SettingsRows.mark;
import static app.hushpinterest.extension.pinterest.settings.SettingsRows.toggle;

import android.content.Context;
import android.preference.Preference;
import android.preference.PreferenceCategory;
import android.preference.PreferenceScreen;

import java.util.Set;

import app.hushpinterest.extension.pinterest.settings.SettingsRows.BackupRow;
import app.hushpinterest.extension.pinterest.settings.SettingsRows.ClearRow;
import app.hushpinterest.extension.pinterest.settings.SettingsRows.ExportRow;
import app.hushpinterest.extension.shared.L10n;
import app.hushpinterest.extension.shared.settings.BaseSettings;
import app.hushpinterest.extension.shared.settings.preference.ClearLogBufferPreference;
import app.hushpinterest.extension.shared.settings.preference.ExportDiagnosticReportPreference;

/** The Pause, backup and diagnostics page. */
@SuppressWarnings("deprecation")
final class PausePage {
    private PausePage() {}

    static void add(HushPinterestPreferenceFragment page, PreferenceScreen screen, Context context, Set<PatchFamily> build) {
        // Named for its rows: the screen's own title already says HushPinterest.
        PreferenceCategory hushpinterest = category(screen, L10n.t("Pause, backup and diagnostics"));
        hushpinterest.addPreference(mark(toggle(context, BaseSettings.PAUSED, L10n.t("Pause HushPinterest"),
                L10n.t("Turns off every HushPinterest switch except Debug logging the next time Pinterest starts. "
                    + "What you chose when you patched stays, and your choices are saved.")), SettingsIcons.PATCHED));
        hushpinterest.addPreference(mark(page.languageRow(context), SettingsIcons.SETTINGS));
        String stays = PatchFamily.staysWhilePausedSummary(build);
        // Morphe Manager can export the patch choices and the signing key, not these switches.
        // The main page shows these two again in their own card at its bottom.
        page.backupRows().clear();
        Preference exportSettings = mark(new BackupRow(page, context, SettingsBackupPreference.EXPORT,
                L10n.t("Export settings"),
                L10n.t("Save your switches and list choices to a file, with your muted words and colors. They cover "
                        + "all the accounts in this Pinterest app. Pause, Debug logging and the release check aren't "
                        + "included, and neither is anything picked from this phone, like a sound or the download folder.")),
                SettingsIcons.EXPORT);
        hushpinterest.addPreference(exportSettings);
        page.backupRows().add(exportSettings);
        Preference importSettings = mark(new BackupRow(page, context, SettingsBackupPreference.IMPORT,
                L10n.t("Import settings"),
                L10n.t("Choose a settings file. Review each setting's name and old and new values before importing. "
                        + "They apply to all accounts in this Pinterest app.")), SettingsIcons.DOWNLOADS);
        hushpinterest.addPreference(importSettings);
        page.backupRows().add(importSettings);
        hushpinterest.addPreference(mark(BackupFile.row(page, context), SettingsIcons.EXPORT));
        hushpinterest.addPreference(mark(new BackupRow(page, context, SettingsBackupPreference.UNDO,
                L10n.t("Undo import"),
                L10n.t("There's no import to undo.")), SettingsIcons.UPDATES));
        // Debug logging also fills the exported report and turns on error toasts (Logger).
        hushpinterest.addPreference(mark(toggle(context, BaseSettings.DEBUG, L10n.t("Debug logging"),
                L10n.t("Record patch activity and show errors for a bug report. Leave off during normal use.")), SettingsIcons.BUG));
        // Both rows come without a title of their own: Hushfeed's gave them one from string
        // resources that Pinterest's APK doesn't have, and untitled they showed as blank rows.
        ExportDiagnosticReportPreference export = new ExportRow(context);
        export.setTitle(L10n.t("Export diagnostic report"));
        export.setSummary(export.destinationSummary());
        hushpinterest.addPreference(mark(export, SettingsIcons.LICENSE));
        ClearLogBufferPreference clear = new ClearRow(context);
        clear.setTitle(L10n.t("Clear diagnostic data"));
        clear.setClearAndUndoSummaries(L10n.t("Clears the saved log and patch check results that a report would "
            + "include."),
                L10n.t("Diagnostic data cleared. Tap again to put it back."));
        hushpinterest.addPreference(mark(clear, SettingsIcons.DELETE));
        // Keep the detailed patch-time exception list after the controls people come here for.
        if (stays != null) hushpinterest.addPreference(mark(info(context, L10n.t(STAYS_WHILE_PAUSED), stays), SettingsIcons.ABOUT));
    }
}
