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
import app.hushtumblr.extension.tumblr.ui.SaveFolder;

/**
 * Owns the Save folder row: the choice between Downloads and a folder, Android's folder picker and
 * the access Tumblr keeps to the picked folder. Used by {@link HushTumblrPreferenceFragment}.
 */
@SuppressWarnings("deprecation")
final class SaveFolderController {
    private static final int ACCESS = Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION;
    private static final String ROW = HushTumblrPreferenceFragment.SAVE_FOLDER_ROW;

    private final HushTumblrPreferenceFragment page;

    SaveFolderController(HushTumblrPreferenceFragment page) {
        this.page = page;
    }

    /** The row that picks where saved files go. Its summary names the place. */
    Preference row(Context context) {
        HushTumblrPreferenceFragment.Row row = new HushTumblrPreferenceFragment.Row(context);
        row.setKey(ROW);
        row.setTitle(L10n.t("Save folder"));
        row.setPersistent(false);
        row.setSummary(summary(context));
        row.setOnPreferenceClickListener(p -> {
            showPlaces(context);
            return true;
        });
        return row;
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

    /** Downloads or a folder, with the one in use marked. */
    @Nullable
    AlertDialog showPlaces(Context context) {
        CharSequence[] places = {L10n.t("Downloads"), L10n.t("Choose a folder")};
        int marked = SaveFolder.address(TextSettings.SAVE_FOLDER.savedValue()) == null ? 0 : 1;
        return page.showChoices(context, L10n.t("Save folder"), places, marked, which -> {
            if (which == 0) keep(null);
            else pickFolder();
        });
    }

    private void pickFolder() {
        page.rowResult(ROW, null);
        try {
            page.startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE)
                    .addFlags(ACCESS | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION), HushTumblrPreferenceFragment.SAVE_FOLDER);
        } catch (ActivityNotFoundException missing) {
            Logger.printInfo(() -> "No folder picker for the save folder");
            page.rowResult(ROW, L10n.t("This phone has no folder picker, so files keep going to Downloads."));
        } catch (RuntimeException error) {
            Logger.printInfo(() -> "Could not open the folder picker: " + error.getClass().getSimpleName());
            page.rowResult(ROW, L10n.t("Couldn't open the folder picker. Try again."));
        }
    }

    void onFolderPicked(int resultCode, @Nullable Intent data) {
        Uri folder = resultCode == Activity.RESULT_OK && data != null ? data.getData() : null;
        if (folder != null) keep(folder); // Null is a cancelled picker.
    }

    /** Saves [folder] as the place files go to, null for Downloads. The new summary shows once that's done. */
    private void keep(@Nullable Uri folder) {
        page.rowResult(ROW, null);
        Context context = page.getContext();
        if (context == null) return;
        Context app = context.getApplicationContext();
        boolean[] saved = new boolean[1];
        if (!HushTumblrPreferenceFragment.submitEdit(() -> saved[0] = take(app, folder), () -> {
            if (!saved[0]) page.rowResult(ROW, L10n.t("Couldn't use that folder. Try another one."));
            if (page.isAdded()) page.refreshSwitches();
        })) {
            page.rowResult(ROW, L10n.t("Couldn't start that. Try again in a moment."));
        }
    }

    /**
     * Keeps the access Android gave to [folder], saves it, then gives back the access to the folder
     * before it. A failure leaves the earlier folder in use, and logs its class alone, as its message
     * can name the folder.
     */
    private static synchronized boolean take(Context context, @Nullable Uri folder) {
        ContentResolver resolver = context.getContentResolver();
        Uri before = SaveFolder.address(TextSettings.SAVE_FOLDER.persistedValue());
        Uri wanted = folder == null || SaveFolder.isDownloads(folder) ? null : folder;
        boolean kept = false;
        try {
            String value = "";
            if (wanted != null) {
                resolver.takePersistableUriPermission(wanted, ACCESS);
                value = SaveFolder.saved(wanted, SaveFolder.ask(context, wanted));
            }
            kept = TextSettings.SAVE_FOLDER.save(value);
        } catch (RuntimeException failure) {
            Logger.printInfo(() -> "Could not use the save folder: " + failure.getClass().getSimpleName());
        }
        Uri unused = kept ? before : wanted;
        if (unused != null && !unused.equals(kept ? wanted : before)) giveBack(resolver, unused);
        return kept;
    }

    private static void giveBack(ContentResolver resolver, Uri folder) {
        try {
            resolver.releasePersistableUriPermission(folder, ACCESS);
        } catch (RuntimeException gone) {
            Logger.printInfo(() -> "The earlier save folder's access was already gone");
        }
    }
}
