/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.settings;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.preference.Preference;

import androidx.annotation.Nullable;

import app.hushtumblr.extension.shared.L10n;
import app.hushtumblr.extension.shared.Logger;
import app.hushtumblr.extension.shared.settings.StringSetting;
import app.hushtumblr.extension.tumblr.ui.SaveFolder;

/**
 * Owns a folder row: the choice between no folder and a folder, Android's folder picker and the
 * access Tumblr keeps to the picked folder. Two rows use it: Save folder, where no folder means
 * Downloads, and Auto-export settings, where no folder means off ({@link AutoExport}). Used by
 * {@link HushTumblrPreferenceFragment}.
 */
@SuppressWarnings("deprecation")
final class SaveFolderController {
    private static final int ACCESS = Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION;

    private final HushTumblrPreferenceFragment page;
    /** The Auto-export settings row rather than Save folder. */
    private final boolean autoExport;
    private final String rowKey;
    private final int request;
    private final StringSetting setting;

    /** The Save folder row's controller. */
    static SaveFolderController saves(HushTumblrPreferenceFragment page) {
        return new SaveFolderController(page, false);
    }

    /** The Auto-export settings row's controller. */
    static SaveFolderController autoExport(HushTumblrPreferenceFragment page) {
        return new SaveFolderController(page, true);
    }

    private SaveFolderController(HushTumblrPreferenceFragment page, boolean autoExport) {
        this.page = page;
        this.autoExport = autoExport;
        rowKey = autoExport ? HushTumblrPreferenceFragment.AUTO_EXPORT_ROW : HushTumblrPreferenceFragment.SAVE_FOLDER_ROW;
        request = autoExport ? HushTumblrPreferenceFragment.AUTO_EXPORT : HushTumblrPreferenceFragment.SAVE_FOLDER;
        setting = autoExport ? TextSettings.AUTO_EXPORT_FOLDER : TextSettings.SAVE_FOLDER;
    }

    /** The row that picks the folder. Its summary names the place. */
    Preference row(Context context) {
        if (autoExport) AutoExport.watch();
        HushTumblrPreferenceFragment.Row row = new HushTumblrPreferenceFragment.Row(context);
        row.setKey(rowKey);
        row.setTitle(title());
        row.setPersistent(false);
        row.setSummary(autoExport ? autoExportSummary(context) : summary(context));
        row.setOnPreferenceClickListener(p -> {
            showPlaces(context);
            return true;
        });
        return row;
    }

    private String title() {
        return autoExport ? L10n.t("Auto-export settings") : L10n.t("Save folder");
    }

    /** Where files go now, and when Android took the folder's access back, that they go to Downloads. */
    static String summary(Context context) {
        String saved = TextSettings.SAVE_FOLDER.savedValue();
        Uri folder = SaveFolder.address(saved);
        if (folder != null && !SaveFolder.allowed(context, folder)) {
            return L10n.f("Tumblr can't save to %1$s anymore, so files go to Downloads. Tap to pick a folder again.",
                    SaveFolder.name(saved));
        }
        return L10n.f("Download all photos and saved videos go to %1$s. Tap to change.",
                folder == null ? L10n.t("Downloads") : SaveFolder.name(saved));
    }

    /** Off, the folder the copy goes to, or what kept the last copy from it. */
    static String autoExportSummary(Context context) {
        String saved = TextSettings.AUTO_EXPORT_FOLDER.savedValue();
        Uri folder = SaveFolder.address(saved);
        if (folder == null) {
            return L10n.t("Keeps a copy of your settings in a folder you pick and updates it after every change, "
                    + "so they survive an uninstall. Tap to pick a folder.");
        }
        String name = SaveFolder.name(saved);
        if (!SaveFolder.allowed(context, folder) || AutoExport.lastOutcome() == AutoExport.Outcome.NO_ACCESS) {
            return L10n.f("Tumblr can't write to %1$s anymore, so your settings aren't being copied. Tap to pick a "
                    + "folder again.", name);
        }
        if (AutoExport.lastOutcome() == AutoExport.Outcome.FAILED) {
            return L10n.f("The last copy to %1$s didn't save. Check the folder is still there, or tap to pick another.", name);
        }
        return L10n.f("Your settings are copied to %1$s as %2$s after every change. Tap to change.",
                name, L10n.isolate(AutoExport.FILE_NAME));
    }

    /** No folder or a folder, with the one in use marked. */
    @Nullable
    AlertDialog showPlaces(Context context) {
        CharSequence[] places = {autoExport ? L10n.t("Off") : L10n.t("Downloads"), L10n.t("Choose a folder")};
        int marked = SaveFolder.address(setting.savedValue()) == null ? 0 : 1;
        return page.showChoices(context, title(), places, marked, which -> {
            if (which == 0) keep(null);
            else pickFolder();
        });
    }

    private void pickFolder() {
        page.rowResult(rowKey, null);
        try {
            page.startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE)
                    .addFlags(ACCESS | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION), request);
        } catch (ActivityNotFoundException missing) {
            Logger.printInfo(() -> "No folder picker for the " + rowKey + " row");
            page.rowResult(rowKey, autoExport
                    ? L10n.t("This phone has no folder picker, so there's no folder to copy your settings to.")
                    : L10n.t("This phone has no folder picker, so files keep going to Downloads."));
        } catch (RuntimeException error) {
            Logger.printInfo(() -> "Could not open the folder picker: " + error.getClass().getSimpleName());
            page.rowResult(rowKey, L10n.t("Couldn't open the folder picker. Try again."));
        }
    }

    void onFolderPicked(int resultCode, @Nullable Intent data) {
        Uri folder = resultCode == Activity.RESULT_OK && data != null ? data.getData() : null;
        if (folder != null) keep(folder); // Null is a cancelled picker.
    }

    /** Saves [folder] as this row's folder, null for none. The new summary shows once that's done. */
    private void keep(@Nullable Uri folder) {
        page.rowResult(rowKey, null);
        Context context = page.getContext();
        if (context == null) return;
        Context app = context.getApplicationContext();
        boolean[] saved = new boolean[1];
        StringSetting other = autoExport ? TextSettings.SAVE_FOLDER : TextSettings.AUTO_EXPORT_FOLDER;
        // The Download folder itself is Downloads for saves, which go there without a copy. A
        // copy of the settings can go there like anywhere else.
        boolean downloadsIsNone = !autoExport;
        if (!HushTumblrPreferenceFragment.submitEdit(() -> saved[0] = take(app, setting, other, downloadsIsNone, folder), () -> {
            if (!saved[0]) page.rowResult(rowKey, L10n.t("Couldn't use that folder. Try another one."));
            else if (autoExport) AutoExport.folderChanged();
            if (page.isAdded()) page.refreshSwitches();
        })) {
            page.rowResult(rowKey, L10n.t("Couldn't start that. Try again in a moment."));
        }
    }

    /**
     * Keeps the access Android gave to [folder], saves it in [setting], then gives back the access
     * to the folder before it, unless [other] row's setting still uses that one. A failure leaves
     * the earlier folder in use, and logs its class alone, as its message can name the folder.
     */
    private static synchronized boolean take(Context context, StringSetting setting, StringSetting other,
                                             boolean downloadsIsNone, @Nullable Uri folder) {
        ContentResolver resolver = context.getContentResolver();
        Uri before = SaveFolder.address(setting.persistedValue());
        Uri wanted = folder == null || (downloadsIsNone && SaveFolder.isDownloads(folder)) ? null : folder;
        boolean kept = false;
        try {
            String value = "";
            if (wanted != null) {
                resolver.takePersistableUriPermission(wanted, ACCESS);
                value = SaveFolder.saved(wanted, SaveFolder.ask(context, wanted));
            }
            kept = setting.save(value);
        } catch (RuntimeException failure) {
            Logger.printInfo(() -> "Could not use the folder: " + failure.getClass().getSimpleName());
        }
        Uri unused = kept ? before : wanted;
        Uri inUse = kept ? wanted : before;
        if (unused != null && !unused.equals(inUse) && !unused.equals(SaveFolder.address(other.persistedValue()))) {
            giveBack(resolver, unused);
        }
        return kept;
    }

    private static void giveBack(ContentResolver resolver, Uri folder) {
        try {
            resolver.releasePersistableUriPermission(folder, ACCESS);
        } catch (RuntimeException gone) {
            Logger.printInfo(() -> "The earlier folder's access was already gone");
        }
    }
}
