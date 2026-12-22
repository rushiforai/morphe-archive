/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.settings;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.preference.Preference;
import android.provider.OpenableColumns;

import androidx.annotation.Nullable;

import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;

import app.hushtumblr.extension.shared.L10n;
import app.hushtumblr.extension.shared.Logger;
import app.hushtumblr.extension.shared.settings.Setting;
import app.hushtumblr.extension.shared.settings.preference.AbstractPreferenceFragment;
import app.hushtumblr.extension.tumblr.ui.AppFont;

/**
 * Owns the App font file rows, file picker handoff, staged installation and reset back to the
 * phone's font for {@link HushTumblrPreferenceFragment}.
 */
@SuppressWarnings("deprecation")
final class AppFontController {
    /**
     * One font file change at a time. Picks share the staged file, and a pick that ran alongside
     * another, or alongside going back to the phone's font, could leave a name saved over a mixed
     * or missing file. A second pick waits for the first, and the later one stays.
     */
    private static final Object FONT_FILES = new Object();

    private final HushTumblrPreferenceFragment page;

    AppFontController(HushTumblrPreferenceFragment page) {
        this.page = page;
    }

    /** The row that opens the file picker for a font. Its summary names the file in use. */
    Preference fontFileRow(Context context) {
        HushTumblrPreferenceFragment.Row row = new HushTumblrPreferenceFragment.Row(context);
        row.setKey(HushTumblrPreferenceFragment.FONT_FILE_ROW);
        row.setTitle(L10n.t("Choose a font file"));
        row.setPersistent(false);
        row.setSummary(fontFileSummary(TextSettings.APP_FONT_FILE.savedValue()));
        row.setOnPreferenceClickListener(p -> {
            pickFontFile();
            return true;
        });
        return row;
    }

    static String fontFileSummary(String saved) {
        return saved.isEmpty() ? L10n.t("Uses your phone's font. Tap to pick a .ttf or .otf file.")
                : L10n.f("Using %1$s. Tap to pick another.", AppFont.shownName(saved));
    }

    /** The row that goes back to the phone's font, with nothing to do until a file is chosen. */
    Preference phoneFontRow(Context context) {
        HushTumblrPreferenceFragment.Row row = new HushTumblrPreferenceFragment.Row(context);
        row.actsAtOnce = true;
        row.setKey(HushTumblrPreferenceFragment.PHONE_FONT_ROW);
        row.setTitle(L10n.t("Use the phone's font"));
        row.setSummary(L10n.t("Forgets the chosen font file."));
        row.setPersistent(false);
        row.setEnabled(!TextSettings.APP_FONT_FILE.savedValue().isEmpty());
        row.setOnPreferenceClickListener(p -> {
            forgetFontFile();
            return true;
        });
        return row;
    }

    /** Every file is offered, as a font's type depends on the app holding it. The file itself gets checked. */
    private void pickFontFile() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*");
        clearFontResults();
        try {
            page.startActivityForResult(intent, HushTumblrPreferenceFragment.FONT_FILE);
        } catch (ActivityNotFoundException missing) {
            Logger.printInfo(() -> "No file picker for the font file");
            page.rowResult(HushTumblrPreferenceFragment.FONT_FILE_ROW,
                    L10n.t("This phone has no file picker, so there's no way to choose a file here."));
        } catch (RuntimeException error) {
            Logger.printInfo(() -> "Could not open the file picker: " + error.getClass().getSimpleName());
            page.rowResult(HushTumblrPreferenceFragment.FONT_FILE_ROW,
                    L10n.t("Couldn't open the file picker. Try again."));
        }
    }

    /** Either font row's last result is about a file that a new pick or a forget replaces. */
    private void clearFontResults() {
        page.rowResult(HushTumblrPreferenceFragment.FONT_FILE_ROW, null);
        page.rowResult(HushTumblrPreferenceFragment.PHONE_FONT_ROW, null);
    }

    void onFontFilePicked(int resultCode, @Nullable Intent data) {
        Uri uri = resultCode == Activity.RESULT_OK && data != null ? data.getData() : null;
        if (uri == null) return; // Cancelled.
        Context context = page.getContext();
        if (context == null) return;
        Context app = context.getApplicationContext();
        String[] outcome = new String[1];
        boolean[] saved = new boolean[1];
        if (!HushTumblrPreferenceFragment.submitEdit(() -> outcome[0] = installFontFile(app, uri, saved),
                () -> showFontOutcome(HushTumblrPreferenceFragment.FONT_FILE_ROW, outcome[0], saved[0]))) {
            page.rowResult(HushTumblrPreferenceFragment.FONT_FILE_ROW,
                    L10n.t("Couldn't start that. Try again in a moment."));
        }
    }

    /**
     * Takes the picked file and says how that went, with [saved] set once it's kept. A failure
     * logs its class alone, as its message can name the file.
     */
    private static String installFontFile(Context context, Uri uri, boolean[] saved) {
        synchronized (FONT_FILES) {
            return installFontFileNow(context, uri, saved);
        }
    }

    private static String installFontFileNow(Context context, Uri uri, boolean[] saved) {
        ContentResolver resolver = context.getContentResolver();
        try {
            String value;
            try (InputStream source = resolver.openInputStream(uri)) {
                if (source == null) throw new IOException("no stream");
                value = AppFont.stage(context, source, fontFileName(resolver, uri));
            } catch (AppFont.Refused refused) {
                return refused.getMessage();
            } catch (AppFont.Unwritable unwritable) {
                Logger.printInfo(() -> "Could not copy the font file: " + unwritable.getClass().getSimpleName());
                return L10n.t("Couldn't change the font. Try again.");
            } catch (IOException | RuntimeException failure) {
                Logger.printInfo(() -> "Could not take the font file: " + failure.getClass().getSimpleName());
                return L10n.t("Couldn't read that file. Try again.");
            }
            try {
                keepFontFile(context, value);
            } catch (IOException | RuntimeException failure) {
                Logger.printInfo(() -> "Could not keep the font file: " + failure.getClass().getSimpleName());
                return L10n.t("Couldn't change the font. Try again.");
            }
            saved[0] = true;
            return Settings.APP_FONT.savedValue()
                    ? L10n.t("Font file saved.")
                    : L10n.t("Font file saved. Turn on App font to use it.");
        } finally {
            AppFont.discard(context);
        }
    }

    /**
     * Saves the staged file's [value], then puts the file in place. A refused save leaves the font
     * in use alone. Anything that fails once the value is saved takes the earlier value back, so a
     * name never stays saved over another file.
     */
    private static void keepFontFile(Context context, String value) throws IOException {
        synchronized (Setting.class) {
            String before = TextSettings.APP_FONT_FILE.persistedValue();
            try {
                saveFontFile(value);
                AppFont.place(context);
            } catch (IOException | RuntimeException failure) {
                if (!before.equals(TextSettings.APP_FONT_FILE.persistedValue())) {
                    try {
                        saveFontFile(before);
                    } catch (IOException | RuntimeException undone) {
                        Logger.printInfo(() -> "Could not take the font file's name back: "
                                + undone.getClass().getSimpleName());
                    }
                }
                throw failure;
            }
        }
    }

    /** What the picked file is called, or null when the app holding it won't say. */
    @Nullable
    private static String fontFileName(ContentResolver resolver, Uri uri) {
        try (Cursor cursor = resolver.query(uri, new String[] {OpenableColumns.DISPLAY_NAME}, null, null, null)) {
            return cursor != null && cursor.moveToFirst() && !cursor.isNull(0) ? cursor.getString(0) : null;
        } catch (RuntimeException unsupported) {
            return null;
        }
    }

    private void forgetFontFile() {
        clearFontResults();
        Context context = page.getContext();
        if (context == null) return;
        Context app = context.getApplicationContext();
        String[] outcome = new String[1];
        boolean[] saved = new boolean[1];
        if (!HushTumblrPreferenceFragment.submitEdit(() -> {
            synchronized (FONT_FILES) {
                try {
                    // An empty value stops the file being read, so a delete that fails does no harm.
                    saveFontFile("");
                    AppFont.forget(app);
                    saved[0] = true;
                    outcome[0] = L10n.t("Back to the phone's font.");
                } catch (IOException | RuntimeException failure) {
                    Logger.printInfo(() -> "Could not forget the font file: " + failure.getClass().getSimpleName());
                    outcome[0] = L10n.t("Couldn't change the font. Try again.");
                }
            }
        }, () -> showFontOutcome(HushTumblrPreferenceFragment.PHONE_FONT_ROW, outcome[0], saved[0]))) {
            page.rowResult(HushTumblrPreferenceFragment.PHONE_FONT_ROW,
                    L10n.t("Couldn't start that. Try again in a moment."));
        }
    }

    /** A new file only needs a restart while the switch is on. With it off, Tumblr isn't reading one. */
    private static void saveFontFile(String value) throws IOException {
        synchronized (Setting.class) {
            String before = TextSettings.APP_FONT_FILE.persistedValue();
            if (!TextSettings.APP_FONT_FILE.save(value)) throw new IOException("not saved");
            if (Settings.APP_FONT.savedValue()) {
                HushTumblrPreferenceFragment.noteRestartPending(
                        Collections.singletonMap(TextSettings.APP_FONT_FILE, before));
            }
        }
    }

    /**
     * Says how a font change went under its row. A saved one that waits for a restart says that
     * after it. A refused one doesn't, even with an earlier change still waiting.
     */
    private void showFontOutcome(String key, @Nullable String message, boolean saved) {
        boolean restart = page.isAdded() && saved
                && AbstractPreferenceFragment.restartPending.contains(TextSettings.APP_FONT_FILE.key);
        if (restart) {
            page.restartOwed(key, message == null
                    ? HushTumblrPreferenceFragment.restartMessageText(page.getContext())
                    : HushTumblrPreferenceFragment.afterResult(message));
        } else if (message != null) {
            page.rowResult(key, message);
        }
        if (!page.isAdded()) return;
        page.refreshSwitches();
        page.onRestartPendingChanged();
    }
}
