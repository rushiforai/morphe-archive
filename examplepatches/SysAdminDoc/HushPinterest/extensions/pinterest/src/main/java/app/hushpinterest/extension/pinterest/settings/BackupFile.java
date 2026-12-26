/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.settings;

import static app.hushpinterest.extension.pinterest.settings.SettingsRows.toggle;

import android.app.Activity;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.preference.SwitchPreference;
import android.util.Base64;

import androidx.annotation.Nullable;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

import app.hushpinterest.extension.pinterest.settings.SettingsBackupPreference.Run;
import app.hushpinterest.extension.pinterest.settings.SettingsBackupPreference.Written;
import app.hushpinterest.extension.shared.L10n;
import app.hushpinterest.extension.shared.Logger;
import app.hushpinterest.extension.shared.Utils;
import app.hushpinterest.extension.shared.settings.Setting;
import app.hushpinterest.extension.shared.settings.StringSetting;

/**
 * Keep a backup file: a settings file picked once with Android's picker and written over a moment
 * after any setting it carries changes ({@link SettingsBackup}). The grant for it outlives a
 * restart, and it holds what Export settings saves, so Import settings reads it back.
 *
 * <p>Each Pinterest start writes it too when it's behind, for a change made just before the process
 * ended. A write that fails is tried once more. After that the switch goes off, the file is
 * forgotten and one toast says so.
 *
 * <p>Everything but the write itself runs on the main thread, which is where Android tells about a
 * changed setting as well.
 */
@SuppressWarnings("deprecation") // Framework preferences are what the shared settings page builds on.
final class BackupFile {
    static final int PICK = 7318;

    /** How long changes are collected before one write covers them. */
    static final long SETTLE_MS = 2_000L;
    /** How long after a failed write the one more try comes. */
    static final long RETRY_MS = 5_000L;

    private static final int GRANT = Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION;

    /**
     * What HushPinterest keeps about the file. A class of its own, so nothing here loads a setting
     * before the context is set. Neither ever goes in a settings file.
     */
    static final class Stored {
        /** The picked file's address, or empty with none picked. */
        static final StringSetting FILE = new StringSetting("hushpinterest_backup_file", "", false, false);
        /** A digest of what was last written to it whole, or empty when it has to be written. */
        static final StringSetting WRITTEN = new StringSetting("hushpinterest_backup_written", "", false, false);

        static {
            Setting.keepWhenPaused(FILE, WRITTEN);
        }

        private Stored() {
        }
    }

    /** A write is due. */
    private static boolean waiting;
    /** The file was just picked: its first write goes out even while paused, and is announced. */
    private static boolean justPicked;
    /** The last write failed and its second try is still to come. */
    private static boolean failedOnce;
    /** A write came due while another was going, so one more follows it. */
    private static boolean dueAgain;
    /** The write going on now, or null. */
    @Nullable
    private static Run writing;
    /** A write nobody waits for any more. While its file's app holds the worker, no file is picked. */
    @Nullable
    private static Run dropped;

    @Nullable
    private static SharedPreferences observedStore;
    private static final SharedPreferences.OnSharedPreferenceChangeListener LISTENER = (store, key) -> {
        try {
            if (SettingsBackup.carries(key) && Settings.KEEP_BACKUP.get()) writeSoon(SETTLE_MS);
        } catch (Throwable error) {
            Logger.printInfo(() -> "Backup file: could not follow a change: " + error.getClass().getSimpleName());
        }
    };

    private BackupFile() {
    }

    /** A Pinterest start: follows the settings from here on, and catches up with the last ones. */
    static void onPinterestStart() {
        try {
            if (!Utils.settingsReady() || !Utils.isMainProcess() || !Settings.KEEP_BACKUP.get()) return;
            observe();
            writeSoon(SETTLE_MS);
        } catch (Throwable error) {
            Logger.printInfo(() -> "Backup file: could not start: " + error.getClass().getSimpleName());
        }
    }

    /** The switch. Turning it on opens the picker, and it's on once a file is picked. */
    static SwitchPreference row(HushPinterestPreferenceFragment page, Context context) {
        SwitchPreference row = toggle(context, Settings.KEEP_BACKUP, L10n.t("Keep a backup file"),
                L10n.t("Pick a file once, and HushPinterest saves your settings to it again a few seconds after you "
                        + "change one. It holds what Export settings saves, so you can import it after a reinstall. "
                        + "If the file can't be written, this turns itself off and tells you."));
        row.setOnPreferenceChangeListener((changed, value) -> {
            if (Boolean.TRUE.equals(value)) {
                pick(page);
                return false;
            }
            forget();
            return true;
        });
        return row;
    }

    private static void pick(HushPinterestPreferenceFragment page) {
        if (dropped != null && !dropped.ended) {
            Utils.showToastLong(L10n.t("The app with the last settings file hasn't answered. Try later."));
            return;
        }
        SettingsBackupPreference.openPicker(page, new Intent(Intent.ACTION_CREATE_DOCUMENT)
                .addCategory(Intent.CATEGORY_OPENABLE)
                .setType(SettingsBackupPreference.MIME_TYPE)
                .putExtra(Intent.EXTRA_TITLE, SettingsBackupPreference.suggestedExportName())
                .addFlags(GRANT | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION), PICK);
    }

    /**
     * A picker's answer, from the page's onActivityResult.
     *
     * @return whether the request was this row's.
     */
    static boolean onResult(HushPinterestPreferenceFragment page, int request, int result, @Nullable Intent data) {
        if (request != PICK) return false;
        Uri file = result == Activity.RESULT_OK && data != null ? data.getData() : null;
        if (file == null) return true; // Cancelled: the switch stays off.
        forget();
        try {
            Utils.getContext().getContentResolver().takePersistableUriPermission(file, GRANT);
        } catch (RuntimeException refused) {
            // Without a lasting grant the file would stop updating with the next restart.
            Logger.printInfo(() -> "Backup file: no lasting grant: " + refused.getClass().getSimpleName());
            Utils.showToastLong(L10n.t("That app can't keep a backup file. Pick a place on this phone."));
            return true;
        }
        Stored.FILE.save(file.toString());
        Settings.KEEP_BACKUP.save(true);
        page.refreshSwitches();
        justPicked = true;
        observe();
        write();
        return true;
    }

    private static void observe() {
        SharedPreferences current = Setting.preferences.preferences;
        if (observedStore == current) return;
        if (observedStore != null) observedStore.unregisterOnSharedPreferenceChangeListener(LISTENER);
        observedStore = current;
        current.registerOnSharedPreferenceChangeListener(LISTENER);
    }

    private static void writeSoon(long delay) {
        if (waiting) return;
        waiting = true;
        Utils.runOnMainThreadDelayed(() -> {
            if (!waiting) return;
            waiting = false;
            write();
        }, delay);
    }

    /** Whether a write is due, for tests. */
    static boolean isWaiting() {
        return waiting;
    }

    /** Drops a write that's due, as the process ending does, for tests. */
    static void forgetTheWaitForTests() {
        waiting = false;
    }

    private static void write() {
        String address = Stored.FILE.savedValue();
        if (address.isEmpty() || !justPicked && !Settings.KEEP_BACKUP.get()) return;
        if (writing != null) {
            dueAgain = true;
            return;
        }
        Run run = new Run();
        writing = run;
        ContentResolver resolver = Utils.getContext().getContentResolver();
        String last = Stored.WRITTEN.savedValue();
        boolean accepted = Utils.runOnBackgroundThread(() -> {
            String written = null;
            try {
                byte[] settings = SettingsBackup.create().getBytes(StandardCharsets.UTF_8);
                String digest = digest(settings);
                if (digest.equals(last) || SettingsBackupPreference.write(resolver, Uri.parse(address), settings, run)
                        != Written.DIFFERENT) {
                    written = digest;
                }
            } catch (Throwable error) {
                // The class only: an app's message can carry the document's name or address.
                Logger.printInfo(() -> "Backup file: write failed: " + error.getClass().getSimpleName());
            } finally {
                run.ended = true;
                String result = written;
                Utils.runOnMainThread(() -> landed(run, result));
            }
        });
        if (!accepted) {
            run.ended = true;
            landed(run, null);
            return;
        }
        Utils.runOnMainThreadDelayed(() -> {
            if (run.ended) return;
            run.abandon();
            if (writing == run) turnOff();
        }, SettingsBackupPreference.timeoutMs);
    }

    /** [run]'s worker has returned, with the digest of what the file holds now, or null when it failed. */
    private static void landed(Run run, @Nullable String written) {
        if (writing != run) return;
        writing = null;
        if (written == null) {
            // Whatever the file holds now, it isn't what was last written whole.
            Stored.WRITTEN.resetToDefault();
            if (failedOnce) {
                turnOff();
            } else {
                failedOnce = true;
                writeSoon(RETRY_MS);
            }
            return;
        }
        failedOnce = false;
        Stored.WRITTEN.save(written);
        if (justPicked) {
            justPicked = false;
            Utils.showToastLong(L10n.t("Backup file saved. It updates when you change a setting."));
        }
        if (dueAgain) {
            dueAgain = false;
            writeSoon(SETTLE_MS);
        }
    }

    private static void turnOff() {
        forget();
        Settings.KEEP_BACKUP.save(false);
        Utils.showToastLong(L10n.t("Couldn't update the backup file, so Keep a backup file is off."));
    }

    /** Stops writing and hands the grant back. The file itself stays as it was last written. */
    static void forget() {
        waiting = false;
        justPicked = false;
        failedOnce = false;
        dueAgain = false;
        if (writing != null) dropped = writing;
        writing = null;
        String address = Stored.FILE.savedValue();
        Stored.FILE.resetToDefault();
        Stored.WRITTEN.resetToDefault();
        if (address.isEmpty()) return;
        try {
            Utils.getContext().getContentResolver().releasePersistableUriPermission(Uri.parse(address), GRANT);
        } catch (RuntimeException gone) {
            Logger.printInfo(() -> "Backup file: the grant was already gone: " + gone.getClass().getSimpleName());
        }
    }

    private static String digest(byte[] settings) throws NoSuchAlgorithmException {
        return Base64.encodeToString(MessageDigest.getInstance("SHA-256").digest(settings), Base64.NO_WRAP);
    }
}
