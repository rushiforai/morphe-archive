/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.settings;

import android.content.ContentResolver;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.Uri;
import android.provider.DocumentsContract;

import androidx.annotation.Nullable;

import org.json.JSONException;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicInteger;

import app.hushtumblr.extension.shared.Logger;
import app.hushtumblr.extension.shared.Utils;
import app.hushtumblr.extension.shared.settings.Setting;
import app.hushtumblr.extension.tumblr.ui.SaveFolder;

/**
 * Auto-export: one copy of the settings file, {@link #FILE_NAME}, kept in a folder the person
 * picked ({@link TextSettings#AUTO_EXPORT_FOLDER}). A signature conflict or a key change forces an
 * uninstall, and an uninstall erases Tumblr's data, the switches with it. The copy survives that,
 * and Import settings reads it back.
 *
 * <p>The copy is exactly what Export settings writes ({@link SettingsBackup#create()}), written
 * {@link #QUIET_MS} after the last change to a setting the file carries, over the copy before it.
 * A run of taps makes one write. Changes made outside the settings screen count too (a tag hidden
 * from a post), so the store is watched from Tumblr's start.
 *
 * <p>A folder that's gone, or one Android closed to Tumblr, ends that write and nothing else. The
 * row says what the last write found ({@link #lastOutcome()}).
 */
public final class AutoExport {
    private AutoExport() {}

    /** The one file kept in the folder, replaced on every write. */
    public static final String FILE_NAME = "hushtumblr-settings-auto.json";

    /** How long the settings stay unchanged before the copy is written. */
    static final long QUIET_MS = 3_000L;

    /** What the last write found. */
    enum Outcome { NONE, SAVED, NO_ACCESS, FAILED }

    private static volatile Outcome last = Outcome.NONE;

    /** Counts changes, so a delayed write that a later change overtook does nothing. */
    private static final AtomicInteger changes = new AtomicInteger();

    @Nullable
    private static SharedPreferences watched;

    private static final SharedPreferences.OnSharedPreferenceChangeListener CHANGED = (store, key) -> {
        // Null is the store cleared as a whole.
        if (key == null || SettingsBackup.carries(key)) schedule(QUIET_MS);
    };

    /**
     * Watches the settings store, once per store. Called as Tumblr starts and as the row is built.
     * The listener stays registered with auto-export off: it does nothing then but return.
     */
    static void watch() {
        try {
            if (Setting.preferences == null || Setting.preferences.preferences == null) return;
            SharedPreferences current = Setting.preferences.preferences;
            synchronized (AutoExport.class) {
                if (watched == current) return;
                if (watched != null) watched.unregisterOnSharedPreferenceChangeListener(CHANGED);
                watched = current;
                current.registerOnSharedPreferenceChangeListener(CHANGED);
            }
        } catch (RuntimeException failure) {
            Logger.printInfo(() -> "Auto-export: could not watch the settings: " + failure.getClass().getSimpleName());
        }
    }

    /** A new folder, or off: the last outcome is about the folder before, and a copy goes to the new one now. */
    static void folderChanged() {
        last = Outcome.NONE;
        schedule(0);
    }

    /** The copy is written once nothing else has changed for [delayMs]. */
    static void schedule(long delayMs) {
        int mine = changes.incrementAndGet();
        Utils.runOnMainThreadDelayed(() -> {
            if (changes.get() == mine) writeSoon();
        }, delayMs);
    }

    private static void writeSoon() {
        if (TextSettings.AUTO_EXPORT_FOLDER.persistedValue().isEmpty()) return;
        Context context = Utils.getContext();
        if (context == null) return;
        Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        if (!Utils.runOnBackgroundThread(() -> finish(write(app)))) finish(Outcome.FAILED);
    }

    private static void finish(Outcome outcome) {
        Outcome before = last;
        last = outcome;
        if (outcome != before) SettingsBackupPreference.refreshCurrentPage();
    }

    /** What the last write found, for the row. */
    static Outcome lastOutcome() {
        return last;
    }

    /**
     * Writes the copy into the picked folder now, over the one there. Call on a worker. A failure
     * logs its class alone, as a provider's message can name the folder.
     */
    static synchronized Outcome write(Context context) {
        Uri folder = SaveFolder.address(TextSettings.AUTO_EXPORT_FOLDER.persistedValue());
        if (folder == null) return Outcome.NONE;
        try {
            if (!SaveFolder.allowed(context, folder)) return Outcome.NO_ACCESS;
            replace(context.getContentResolver(), folder, SettingsBackup.create().getBytes(StandardCharsets.UTF_8));
            return Outcome.SAVED;
        } catch (IOException | RuntimeException | JSONException | SettingsBackup.Rejected failure) {
            Logger.printInfo(() -> "Auto-export failed: " + failure.getClass().getSimpleName());
            return Outcome.FAILED;
        }
    }

    /**
     * Writes [bytes] over {@link #FILE_NAME} in [folder], or into a new file by that name. "wt"
     * truncates the old copy. A provider that refuses it gets a fresh file instead, since "w" over
     * a longer old copy can leave its tail past the new end.
     */
    private static void replace(ContentResolver resolver, Uri folder, byte[] bytes) throws IOException {
        Uri file = find(resolver, folder);
        if (file != null) {
            try {
                writeTo(resolver, file, "wt", bytes);
                return;
            } catch (IllegalArgumentException | UnsupportedOperationException | FileNotFoundException refused) {
                if (!DocumentsContract.deleteDocument(resolver, file)) throw new IOException("The old copy stayed");
            }
        }
        Uri folderDocument = DocumentsContract.buildDocumentUriUsingTree(folder, DocumentsContract.getTreeDocumentId(folder));
        Uri made = DocumentsContract.createDocument(resolver, folderDocument, SettingsBackupPreference.MIME_TYPE, FILE_NAME);
        if (made == null) throw new FileNotFoundException("The folder made no file");
        writeTo(resolver, made, "w", bytes);
    }

    /** The copy already in [folder], or null. */
    @Nullable
    private static Uri find(ContentResolver resolver, Uri folder) {
        Uri children = DocumentsContract.buildChildDocumentsUriUsingTree(folder, DocumentsContract.getTreeDocumentId(folder));
        String[] columns = {DocumentsContract.Document.COLUMN_DOCUMENT_ID, DocumentsContract.Document.COLUMN_DISPLAY_NAME};
        try (Cursor rows = resolver.query(children, columns, null, null, null)) {
            while (rows != null && rows.moveToNext()) {
                if (FILE_NAME.equals(rows.getString(1))) return DocumentsContract.buildDocumentUriUsingTree(folder, rows.getString(0));
            }
        }
        return null;
    }

    private static void writeTo(ContentResolver resolver, Uri file, String mode, byte[] bytes) throws IOException {
        try (OutputStream out = resolver.openOutputStream(file, mode)) {
            if (out == null) throw new FileNotFoundException("The copy can't be written");
            out.write(bytes);
        }
    }

    static void resetForTests() {
        last = Outcome.NONE;
        changes.incrementAndGet();
    }
}
