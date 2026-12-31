/*
 * Forked from https://github.com/SysAdminDoc/HushThreads at b141524 (GPL-3.0),
 * modified for HushTelegram (Telegram), 2026.
 *
 * Forked from https://github.com/SysAdminDoc/Hushfacebook at c15d4f79 (GPL-3.0),
 * modified for HushThreads (Threads), 2026.
 *
 * Forked from:
 * https://github.com/SysAdminDoc/hushfeed/blob/bcc57ee555f4346c4eb1cbdae9f6ca8a3fa6fef4/extensions/tiktok/src/main/java/app/hushtelegram/extension/tiktok/settings/preference/SettingsBackupPreference.java
 * Copyright 2026 Hushfeed contributors (GPL-3.0).
 *
 * Modified for Hushfacebook (Facebook), 2026: two rows, Export settings and Import settings, on the
 * framework preference page inside Hushfacebook's settings dialog; an import is read and shown as a
 * preview of how many switches it changes before anything is written; no Reset or Undo.
 */
package app.hushtelegram.extension.telegram.settings;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.res.AssetFileDescriptor;
import android.net.Uri;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.os.Build;
import android.os.OperationCanceledException;
import android.preference.Preference;
import android.view.View;

import androidx.annotation.Nullable;

import java.io.Closeable;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.ref.WeakReference;
import java.nio.charset.StandardCharsets;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicReference;

import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.Logger;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.settings.IntegerSetting;
import app.hushtelegram.extension.shared.settings.BooleanSetting;
import app.hushtelegram.extension.shared.settings.Setting;
import app.hushtelegram.extension.shared.settings.StringSetting;
import app.hushtelegram.extension.shared.settings.preference.AbstractPreferenceFragment;
import app.hushtelegram.extension.shared.settings.preference.LogBufferManager;
import app.hushtelegram.extension.telegram.misc.CacheLimit;
import app.hushtelegram.extension.telegram.misc.ChatListAvatar;
import app.hushtelegram.extension.telegram.misc.HiddenPhotos;
import app.hushtelegram.extension.telegram.misc.IgnoredUsers;
import app.hushtelegram.extension.telegram.misc.KeepRemoved;
import app.hushtelegram.extension.telegram.misc.LinkPreviewRules;
import app.hushtelegram.extension.telegram.misc.PickedFilters;
import app.hushtelegram.extension.telegram.misc.Bookmarks;
import app.hushtelegram.extension.telegram.misc.ChatListBanner;
import app.hushtelegram.extension.telegram.misc.ListBackground;
import app.hushtelegram.extension.telegram.misc.LocalNames;
import app.hushtelegram.extension.telegram.misc.MessageFilters;
import app.hushtelegram.extension.telegram.misc.RecordChats;
import app.hushtelegram.extension.telegram.misc.VoiceChanger;
import app.hushtelegram.extension.telegram.misc.VoiceText;
import app.hushtelegram.extension.telegram.misc.SpeedLimit;
import app.hushtelegram.extension.telegram.misc.StickerSize;
import app.hushtelegram.extension.telegram.misc.TextReplacements;

/**
 * Export settings and Import settings.
 *
 * <p>Both open Android's file picker from the settings page. The picker is an activity of its
 * own, so Android may rebuild Telegram's activity behind it, and the settings dialog and its page
 * with it. The result still reaches the page: Android hands it to the fragment the request came
 * from by the name the framework gave it, and a rebuilt page is given the same one. So nothing
 * about a request is kept on the page. Its code says which it was, and the file's address comes
 * with the result.
 *
 * <p>An import reads the file first and shows which switches it changes. Nothing is written
 * until the person says so, and then everything is written in one commit. The preview is kept in
 * the page's saved state, so a rotation or a trip away from Telegram brings it back.
 *
 * <p>The app holding a file opens, reads and writes it on a worker. The screen waits for it
 * {@link #timeoutMs} at most, then gives the rows back, cancels the open and closes the file.
 * Whatever that app does afterwards shows nothing and changes nothing. An export is read back, so
 * a file that won't import isn't called saved.
 */
@SuppressWarnings("deprecation") // Framework preferences are what the shared settings page builds on.
public class SettingsBackupPreference extends Preference {
    static final int EXPORT = 7311;
    static final int IMPORT = 7312;

    /** What a settings file is saved as. */
    static final String MIME_TYPE = "application/json";

    /**
     * What an import offers to open. A provider that doesn't know .json files calls them text or
     * plain bytes, and a picker filtered to JSON alone greyed out a file saved there.
     */
    static final String[] OPENABLE_TYPES = {MIME_TYPE, "text/plain", "application/octet-stream"};

    /** How long the app holding a file gets to open, read or write it before the rows come back. A test sets its own. */
    static volatile long timeoutMs = 30_000L;

    /**
     * The run that holds the rows, or null. Only it may show a result or offer a preview, so a run
     * the screen stopped waiting for can't announce anything or lead to an import when it ends.
     */
    private static final AtomicReference<Run> OWNER = new AtomicReference<>();

    /**
     * A run the screen stopped waiting for. Until its file's app answers it holds a worker, so no
     * other run starts: stuck apps can't take the shared pool, and a second write can't reach a
     * file the first may still be writing.
     */
    @Nullable
    private static volatile Run stalled;

    /** One read, write or import, with what the screen needs to stop waiting for it. */
    private static final class Run {
        /** Reaches the file's app while it opens the file, for an app that honours it. */
        final CancellationSignal cancel = new CancellationSignal();
        /** The file the worker has open, closed when the screen stops waiting. */
        @Nullable
        volatile Closeable open;
        /** The worker has returned. */
        volatile boolean ended;

        /** Keeps [file] where the screen can close it, or closes it now when the screen has stopped waiting. */
        AssetFileDescriptor hold(@Nullable AssetFileDescriptor file) throws IOException {
            if (file == null) throw new FileNotFoundException("No file");
            open = file;
            if (cancel.isCanceled()) {
                file.close();
                throw new OperationCanceledException();
            }
            return file;
        }
    }

    /** The rows on the page right now, so a run can take them all out of reach. */
    private static final List<WeakReference<SettingsBackupPreference>> ROWS = new CopyOnWriteArrayList<>();

    /** The action running and the line its row shows, so a row built during a run shows it too. */
    private static volatile int runningAction;
    @Nullable
    private static volatile String runningLine;

    /**
     * The newest page, which a file read finishes on. A page rebuilt while the file was being read
     * is a new one, and the old one can no longer show anything.
     */
    private static WeakReference<HushTelegramPreferenceFragment> latestPage = new WeakReference<>(null);

    /** The page this row is on, so a run reaches every page still on screen, not only the newest. */
    private final HushTelegramPreferenceFragment page;
    private final int rowAction;
    private final CharSequence restingSummary;
    /** The line this row shows while it's the one running, else null. */
    @Nullable
    private String busyLine;

    SettingsBackupPreference(HushTelegramPreferenceFragment page, Context context, int action,
                             CharSequence title, CharSequence summary) {
        super(context);
        this.page = page;
        rowAction = action;
        restingSummary = summary;
        setKey(action == EXPORT ? "action_export_settings" : "action_import_settings");
        setPersistent(false);
        setTitle(title);
        setSummary(summary);
        setOnPreferenceClickListener(preference -> {
            // Locked settings can still be saved to a file, but not loaded from one.
            if (action == IMPORT && SettingsLock.refuses()) return true;
            // Rows are out of reach while a run is going, so this is only the race between a tap
            // and that.
            if (OWNER.get() == null && !stillStalled(action)) pickFile(page, action);
            return true;
        });
        latestPage = new WeakReference<>(page);
        ROWS.add(new WeakReference<>(this));
        int running = runningAction;
        if (running != 0) showBusy(running, runningLine);
    }

    /** A readable, sortable name for the file, stamped in UTC like the diagnostic report. */
    static String suggestedExportName() {
        return "hushtelegram-settings-" + LogBufferManager.fileTimestamp() + ".json";
    }

    private static void pickFile(HushTelegramPreferenceFragment page, int action) {
        Intent intent = new Intent(action == EXPORT ? Intent.ACTION_CREATE_DOCUMENT : Intent.ACTION_OPEN_DOCUMENT)
                .addCategory(Intent.CATEGORY_OPENABLE);
        if (action == EXPORT) {
            intent.setType(MIME_TYPE).putExtra(Intent.EXTRA_TITLE, suggestedExportName());
        } else {
            intent.setType("*/*").putExtra(Intent.EXTRA_MIME_TYPES, OPENABLE_TYPES);
        }
        try {
            page.startActivityForResult(intent, action);
        } catch (ActivityNotFoundException missing) {
            Logger.printInfo(() -> "No file picker for the settings file");
            tell(action, L10n.t("This phone has no file picker, so you can't choose a file here."));
        } catch (RuntimeException error) {
            Logger.printInfo(() -> "Could not open the file picker: " + error.getClass().getSimpleName());
            tell(action, L10n.t("Couldn't open the file picker. Try again."));
        }
    }

    /**
     * A picker's answer, from the page's onActivityResult.
     *
     * @return whether the request was one of these rows'.
     */
    static boolean onResult(HushTelegramPreferenceFragment page, int request, int result, @Nullable Intent data) {
        if (request != EXPORT && request != IMPORT) return false;
        Uri uri = result == Activity.RESULT_OK && data != null ? data.getData() : null;
        if (uri == null) return true; // Cancelled: nothing to do and nothing to say.
        if (request == EXPORT) export(page, uri);
        else readForPreview(page, uri);
        return true;
    }

    private static void export(HushTelegramPreferenceFragment page, Uri uri) {
        Context context = appContext(page);
        Run run = start(EXPORT, L10n.t("Saving the settings file"));
        if (run == null) return;
        boolean accepted = Utils.runOnBackgroundThread(() -> {
            String said = null;
            try {
                said = write(context.getContentResolver(), uri, SettingsBackup.create().getBytes(StandardCharsets.UTF_8), run);
            } catch (Exception error) {
                Logger.printInfo(() -> "Settings export failed: " + error.getClass().getSimpleName());
                said = L10n.t("Couldn't save the settings file. Try again.");
            } finally {
                String result = said;
                ended(run, result == null ? null : () -> tell(EXPORT, result));
            }
        });
        if (!accepted) notStarted(run, EXPORT);
        else watch(run, EXPORT, L10n.t("That app is slow. It may still save the file, so check it."));
    }

    /**
     * Writes over whatever is there, reads the file back and says how that went. "wt" truncates a
     * file being replaced; an app that turns the mode down gets "w", which can leave old bytes past
     * the new end. The read back catches that and anything else that keeps the file from importing.
     * An app that won't hand the file back leaves it unchecked, and the answer says so.
     */
    private static String write(ContentResolver resolver, Uri uri, byte[] bytes, Run run) throws IOException {
        AssetFileDescriptor file;
        try {
            file = resolver.openAssetFileDescriptor(uri, "wt", run.cancel);
        } catch (IllegalArgumentException | UnsupportedOperationException | FileNotFoundException unsupported) {
            file = resolver.openAssetFileDescriptor(uri, "w", run.cancel);
        }
        try (AssetFileDescriptor held = run.hold(file); OutputStream stream = held.createOutputStream()) {
            stream.write(bytes);
        }
        String back;
        try {
            back = read(resolver, uri, run);
        } catch (SettingsBackup.Rejected refused) {
            if (refused.reason == SettingsBackup.Reason.UNREADABLE) {
                return L10n.t("Settings exported but not checked. Open the file to make sure.");
            }
            back = null;
        }
        if (new String(bytes, StandardCharsets.UTF_8).equals(back)) return L10n.t("Settings exported.");
        Logger.printInfo(() -> "Settings export read back differently");
        return L10n.t("Saved, but the file doesn't match. Save it again as a new file.");
    }

    private static void readForPreview(HushTelegramPreferenceFragment page, Uri uri) {
        Context context = appContext(page);
        Run run = start(IMPORT, L10n.t("Reading the settings file"));
        if (run == null) return;
        boolean accepted = Utils.runOnBackgroundThread(() -> {
            Runnable result = null;
            try {
                SettingsBackup.Snapshot snapshot = SettingsBackup.parse(read(context.getContentResolver(), uri, run));
                result = () -> offer(snapshot);
            } catch (SettingsBackup.Rejected refused) {
                Logger.printInfo(() -> "Settings file refused: " + refused.reason);
                String said = refusal(refused.reason);
                result = () -> tell(IMPORT, said);
            } finally {
                ended(run, result);
            }
        });
        if (!accepted) notStarted(run, IMPORT);
        else watch(run, IMPORT, L10n.t("That app is slow to answer. Nothing was changed. Try again."));
    }

    /** The file's text, opened through its app with [run]'s cancel signal and held where the screen can close it. */
    private static String read(ContentResolver resolver, Uri uri, Run run) throws SettingsBackup.Rejected {
        InputStream stream;
        try {
            stream = run.hold(resolver.openAssetFileDescriptor(uri, "r", run.cancel)).createInputStream();
        } catch (IOException | RuntimeException error) {
            closeQuietly(run.open);
            // The class only: an app's message can carry the document's name or address.
            throw new SettingsBackup.Rejected(SettingsBackup.Reason.UNREADABLE, error.getClass().getSimpleName());
        }
        return SettingsBackup.read(stream);
    }

    /** One sentence per refusal, so a cut-off download and a newer version's file don't read the same. */
    static String refusal(SettingsBackup.Reason reason) {
        switch (reason) {
            case SIZE:
                return L10n.t("That file is too big for a settings file. Nothing was changed.");
            case ENCODING:
                return L10n.t("That file isn't readable text. Nothing was changed.");
            case DAMAGED:
                return L10n.t("That file is damaged. Download it again. Nothing was changed.");
            case DUPLICATE:
                return L10n.t("That file lists a setting twice. Nothing was changed.");
            case FORMAT:
                return L10n.t("That isn't a HushTelegram settings file. Nothing was changed.");
            case SCHEMA:
                return L10n.t("Update HushTelegram to read that file. Nothing was changed.");
            case VALUE:
                return L10n.t("A value in that file can't be read. Nothing was changed.");
            default:
                return L10n.t("Couldn't open that file. Nothing was changed.");
        }
    }

    /** Hands a read file to the page on screen, which shows the preview now or when it resumes. */
    private static void offer(SettingsBackup.Snapshot snapshot) {
        HushTelegramPreferenceFragment page = latestPage.get();
        if (page == null || !page.isAdded()) {
            // The settings screen was closed while the file was read.
            Logger.printInfo(() -> "Settings file read with no settings page left to preview it on");
            return;
        }
        page.pendingImport = snapshot.toBundle();
        if (page.isResumed()) showPreview(page);
    }

    /** Called when the page resumes: a preview waiting on an answer is shown again. */
    static void onPageResumed(HushTelegramPreferenceFragment page) {
        if (page.pendingImport != null) showPreview(page);
    }

    /**
     * Takes the preview off the screen without answering it, when the page's view goes. A page
     * rebuilt from the saved state shows it again.
     */
    static void closePreview(HushTelegramPreferenceFragment page) {
        AlertDialog shown = page.importPreview;
        page.importPreview = null;
        if (shown == null) return;
        shown.setOnCancelListener(null);
        shown.dismiss();
    }

    /** How many switches the waiting file changes, and what's in it that this build doesn't know. */
    static void showPreview(HushTelegramPreferenceFragment page) {
        if (page.importPreview != null) return;
        SettingsBackup.Snapshot snapshot = SettingsBackup.Snapshot.fromBundle(page.pendingImport);
        Activity activity = page.getActivity();
        if (snapshot == null || activity == null) {
            page.pendingImport = null;
            return;
        }
        int switches = snapshot.switchChanges();
        int lists = snapshot.listChanges();
        boolean size = snapshot.sizeChanges();
        boolean emoji = snapshot.titleEmojiChanges();
        boolean gallery = snapshot.galleryFolderChanges();
        boolean language = snapshot.translateTargetChanges();
        boolean storageName = snapshot.storageFolderNameChanges();
        // Every change counts, the folder icons and What to copy too, which only show as lines below.
        boolean nothing = snapshot.changes().isEmpty();
        String message = nothing
                ? L10n.t("Your switches already match that file, so nothing will change.")
                : switches == 0 ? "" : L10n.quantity(switches, "%1$d switch will change.", "%1$d switches will change.", switches);
        if (lists > 0) {
            message += (message.isEmpty() ? "" : " ") + L10n.quantity(lists,
                    "%1$d list of message filters will change.", "%1$d lists of message filters will change.", lists);
        }
        if (size) {
            message += (message.isEmpty() ? "" : " ") + L10n.t("The sticker size will change.");
        }
        if (emoji) {
            message += (message.isEmpty() ? "" : " ") + L10n.t("The emoji next to the chat list title will change.");
        }
        if (gallery) {
            message += (message.isEmpty() ? "" : " ") + L10n.t("The gallery folder will change.");
        }
        if (language) {
            message += (message.isEmpty() ? "" : " ") + L10n.t("The translation language will change.");
        }
        if (storageName) {
            message += (message.isEmpty() ? "" : " ") + L10n.t("The folder for Telegram's files will change.");
        }
        // Each switch by name, so a file someone shared can't turn Open links externally or Disable
        // analytics around without it showing here.
        List<String> details = changeLines(page, snapshot);
        if (!details.isEmpty()) message += (message.isEmpty() ? "" : "\n\n") + String.join("\n", details);
        if (snapshot.unknown > 0) {
            message += "\n\n" + L10n.quantity(snapshot.unknown,
                    "%1$d item in that file isn't a setting this version of HushTelegram knows, so it'll be left out.",
                    "%1$d items in that file aren't settings this version of HushTelegram knows, so they'll be left out.",
                    snapshot.unknown);
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(HushTelegramPreferenceFragment.themed(activity))
                .setTitle(L10n.t("Import settings"))
                .setMessage(message)
                .setOnCancelListener(dialog -> answered(page));
        if (nothing) {
            builder.setPositiveButton(L10n.t("OK"), (dialog, which) -> answered(page));
        } else {
            builder.setPositiveButton(L10n.t("Import"), (dialog, which) -> {
                Bundle chosen = page.pendingImport;
                answered(page);
                apply(page, chosen);
            });
            builder.setNegativeButton(L10n.t("Cancel"), (dialog, which) -> answered(page));
        }
        page.importPreview = builder.show();
        ScreenColors.dialog(page.importPreview);
    }

    /** One line per switch the file changes, in the order the file holds them, saying which way it goes. */
    static List<String> switchLines(HushTelegramPreferenceFragment page, SettingsBackup.Snapshot snapshot) {
        List<String> lines = new ArrayList<>();
        for (Map.Entry<Setting<?>, Object> change : snapshot.changes().entrySet()) {
            if (!(change.getKey() instanceof BooleanSetting)) continue;
            String title = switchTitle(page, (BooleanSetting) change.getKey());
            lines.add(Boolean.TRUE.equals(change.getValue())
                    ? L10n.f("%1$s turns on", title) : L10n.f("%1$s turns off", title));
        }
        return lines;
    }

    /**
     * Name the affected lists without showing their private filters, and show the actual size and
     * title emoji changes.
     */
    static List<String> changeLines(HushTelegramPreferenceFragment page, SettingsBackup.Snapshot snapshot) {
        List<String> lines = switchLines(page, snapshot);
        for (Map.Entry<Setting<?>, Object> change : snapshot.changes().entrySet()) {
            if (change.getKey() == Settings.TITLE_EMOJI) {
                lines.add(L10n.f("%1$s: %2$s to %3$s", L10n.t("Emoji next to the chat list title"),
                        TitleEmojiEditor.shown(Settings.TITLE_EMOJI.savedValue()), TitleEmojiEditor.shown((String) change.getValue())));
            } else if (change.getKey() == Settings.CHAT_LIST_TITLE_TEXT) {
                lines.add(L10n.f("%1$s: %2$s to %3$s", L10n.t("Text for the chat list title"),
                        TitleEmojiEditor.shown(Settings.CHAT_LIST_TITLE_TEXT.savedValue()),
                        TitleEmojiEditor.shown((String) change.getValue())));
            } else if (change.getKey() == Settings.DELETED_MARK) {
                lines.add(L10n.f("%1$s: %2$s to %3$s", L10n.t("Your word for deleted"),
                        TitleEmojiEditor.shown(Settings.DELETED_MARK.savedValue()), TitleEmojiEditor.shown((String) change.getValue())));
            } else if (change.getKey() == Settings.EDITED_MARK) {
                lines.add(L10n.f("%1$s: %2$s to %3$s", L10n.t("Your word for edited"),
                        TitleEmojiEditor.shown(Settings.EDITED_MARK.savedValue()), TitleEmojiEditor.shown((String) change.getValue())));
            } else if (change.getKey() == Settings.GALLERY_FOLDER) {
                lines.add(L10n.f("%1$s: %2$s to %3$s", L10n.t("Gallery folder"),
                        HushTelegramPreferenceFragment.galleryFolderLabel(Settings.GALLERY_FOLDER.savedValue()),
                        HushTelegramPreferenceFragment.galleryFolderLabel((String) change.getValue())));
            } else if (change.getKey() == Settings.STORAGE_FOLDER_NAME) {
                lines.add(L10n.f("%1$s: %2$s to %3$s", L10n.t("Folder in internal storage"),
                        StorageFolderEditor.shown(Settings.STORAGE_FOLDER_NAME.savedValue()),
                        StorageFolderEditor.shown((String) change.getValue())));
            } else if (change.getKey() == Settings.FOLDER_ICON_PACK) {
                lines.add(L10n.f("%1$s: %2$s to %3$s", L10n.t("Folder icons"),
                        HushTelegramPreferenceFragment.folderIconLabel(Settings.FOLDER_ICON_PACK.savedValue()),
                        HushTelegramPreferenceFragment.folderIconLabel((String) change.getValue())));
            } else if (change.getKey() == Settings.CODE_FONT) {
                lines.add(L10n.f("%1$s: %2$s to %3$s", L10n.t("Code font"),
                        HushTelegramPreferenceFragment.codeFontLabel(Settings.CODE_FONT.savedValue()),
                        HushTelegramPreferenceFragment.codeFontLabel((String) change.getValue())));
            } else if (change.getKey() == Settings.SAVE_KINDS_LEFT_OUT) {
                lines.add(L10n.f("%1$s: %2$s to %3$s", L10n.t("What to copy"),
                        HushTelegramPreferenceFragment.saveKindsLabel(Settings.SAVE_KINDS_LEFT_OUT.savedValue()),
                        HushTelegramPreferenceFragment.saveKindsLabel((String) change.getValue())));
            } else if (change.getKey() == Settings.REACTION_CHATS_LEFT_OUT) {
                lines.add(L10n.f("%1$s: %2$s to %3$s", L10n.t("Where to hide reactions"),
                        HushTelegramPreferenceFragment.reactionChatsLabel(Settings.REACTION_CHATS_LEFT_OUT.savedValue()),
                        HushTelegramPreferenceFragment.reactionChatsLabel((String) change.getValue())));
            } else if (change.getKey() == Settings.STORAGE_KINDS_LEFT_OUT) {
                lines.add(L10n.f("%1$s: %2$s to %3$s", L10n.t("Folders to keep in shared storage"),
                        HushTelegramPreferenceFragment.storageKindsLabel(Settings.STORAGE_KINDS_LEFT_OUT.savedValue()),
                        HushTelegramPreferenceFragment.storageKindsLabel((String) change.getValue())));
            } else if (change.getKey() == Settings.TRANSLATE_TARGET) {
                lines.add(L10n.f("%1$s: %2$s to %3$s", L10n.t("Translate into"),
                        TranslateTargetPicker.label(Settings.TRANSLATE_TARGET.savedValue()),
                        TranslateTargetPicker.label((String) change.getValue())));
            } else if (change.getKey() == Settings.TRANSLATE_TYPED_TARGET) {
                lines.add(L10n.f("%1$s: %2$s to %3$s", L10n.t("Translate what I type into"),
                        TranslateTargetPicker.typedLabel(Settings.TRANSLATE_TYPED_TARGET.savedValue()),
                        TranslateTargetPicker.typedLabel((String) change.getValue())));
            } else if (change.getKey() == Settings.READ_AS_TEXT_LANGUAGE) {
                lines.add(L10n.f("%1$s: %2$s to %3$s", L10n.t("Read as text language"),
                        VoiceText.languageLabel(Settings.READ_AS_TEXT_LANGUAGE.savedValue()),
                        VoiceText.languageLabel((String) change.getValue())));
            } else if (change.getKey() == Settings.VOICE_CHANGER) {
                lines.add(L10n.f("%1$s: %2$s to %3$s", L10n.t("Voice changer"),
                        HushTelegramPreferenceFragment.voiceChangerLabel(Settings.VOICE_CHANGER.savedValue()),
                        HushTelegramPreferenceFragment.voiceChangerLabel((String) change.getValue())));
            } else if (change.getKey() == Settings.CALL_VOICE) {
                lines.add(L10n.f("%1$s: %2$s to %3$s", L10n.t("Voice in calls"),
                        HushTelegramPreferenceFragment.callVoiceLabel(Settings.CALL_VOICE.savedValue()),
                        HushTelegramPreferenceFragment.callVoiceLabel((String) change.getValue())));
            } else if (change.getKey() == Settings.CALL_VOICE_PITCH) {
                lines.add(L10n.f("%1$s: %2$s to %3$s", L10n.t("Pitch in calls"),
                        HushTelegramPreferenceFragment.callPitchLabel(Settings.CALL_VOICE_PITCH.savedValue()),
                        HushTelegramPreferenceFragment.callPitchLabel((Integer) change.getValue())));
            } else if (change.getKey() == Settings.IP_FIRST) {
                lines.add(L10n.f("%1$s: %2$s to %3$s", L10n.t("IPv4 or IPv6"),
                        HushTelegramPreferenceFragment.ipFirstLabel(Settings.IP_FIRST.savedValue()),
                        HushTelegramPreferenceFragment.ipFirstLabel((String) change.getValue())));
            } else if (change.getKey() == Settings.RECORD_CALLS_WHICH) {
                lines.add(L10n.f("%1$s: %2$s to %3$s", L10n.t("Calls to record"),
                        HushTelegramPreferenceFragment.recordWhichLabel(RecordChats.scope()),
                        HushTelegramPreferenceFragment.recordWhichLabel((String) change.getValue())));
            } else if (change.getKey() == Settings.LOCAL_NAME_LIST) {
                // How many, not which: the names are the person's own.
                lines.add(L10n.f("%1$s: %2$s to %3$s", L10n.t("Names given on this phone"),
                        nameCount(Settings.LOCAL_NAME_LIST.savedValue()), nameCount((String) change.getValue())));
            } else if (change.getKey() == Settings.IGNORED_USERS) {
                // How many, not who.
                lines.add(L10n.f("%1$s: %2$s to %3$s", L10n.t("Ignored users"),
                        ignoredCount(Settings.IGNORED_USERS.savedValue()), ignoredCount((String) change.getValue())));
            } else if (change.getKey() == Settings.IGNORED_IN_GROUPS) {
                // How many, not who or where.
                lines.add(L10n.f("%1$s: %2$s to %3$s", L10n.t("Ignored in one group"),
                        ignoredCount(IgnoredUsers.countInGroups(Settings.IGNORED_IN_GROUPS.savedValue())),
                        ignoredCount(IgnoredUsers.countInGroups((String) change.getValue()))));
            } else if (change.getKey() == Settings.HIDDEN_VOICES) {
                // How many, not who or where.
                lines.add(L10n.f("%1$s: %2$s to %3$s", L10n.t("Voice messages hidden in groups"),
                        ignoredCount(IgnoredUsers.countInGroups(Settings.HIDDEN_VOICES.savedValue())),
                        ignoredCount(IgnoredUsers.countInGroups((String) change.getValue()))));
            } else if (change.getKey() == Settings.HIDDEN_PROFILE_PICTURES) {
                // How many, not whose.
                lines.add(L10n.f("%1$s: %2$s to %3$s", L10n.t("Hidden profile pictures"),
                        ignoredCount(HiddenPhotos.count(Settings.HIDDEN_PROFILE_PICTURES.savedValue())),
                        ignoredCount(HiddenPhotos.count((String) change.getValue()))));
            } else if (change.getKey() == Settings.PICKED_FILTERS) {
                lines.add(L10n.f("%1$s: %2$s to %3$s", L10n.t("Hidden stickers and sources"),
                        PickedFilters.quantity(PickedFilters.count(Settings.PICKED_FILTERS.savedValue())),
                        PickedFilters.quantity(PickedFilters.count((String) change.getValue()))));
            } else if (change.getKey() == Settings.KEPT_REMOVED_CHATS) {
                lines.add(L10n.f("%1$s: %2$s to %3$s", L10n.t("Chats you were removed from"),
                        keptCount(Settings.KEPT_REMOVED_CHATS.savedValue()), keptCount((String) change.getValue())));
            } else if (change.getKey() == Settings.CHAT_LIST_BANNER) {
                lines.add(L10n.f("%1$s: %2$s to %3$s", L10n.t("Chat list banner"),
                        HushTelegramPreferenceFragment.chatListBannerLabel(Settings.CHAT_LIST_BANNER.savedValue()),
                        HushTelegramPreferenceFragment.chatListBannerLabel((String) change.getValue())));
            } else if (change.getKey() == Settings.RECORD_CALLS_KEEP_DAYS) {
                lines.add(L10n.f("%1$s: %2$s to %3$s", L10n.t("Keep recordings"),
                        HushTelegramPreferenceFragment.recordKeepShort(Settings.RECORD_CALLS_KEEP_DAYS.savedValue()),
                        HushTelegramPreferenceFragment.recordKeepShort((Integer) change.getValue())));
            } else if (change.getKey() == Settings.KEEP_DELETED_DAYS) {
                lines.add(L10n.f("%1$s: %2$s to %3$s", L10n.t("Remove kept messages after"),
                        HushTelegramPreferenceFragment.keptDaysShort(Settings.KEEP_DELETED_DAYS.savedValue()),
                        HushTelegramPreferenceFragment.keptDaysShort((Integer) change.getValue())));
            } else if (change.getKey() == Settings.KEEP_EDIT_FILES_MB) {
                lines.add(L10n.f("%1$s: %2$s to %3$s", L10n.t("Replaced media to keep"),
                        HushTelegramPreferenceFragment.editMediaLabel(Settings.KEEP_EDIT_FILES_MB.savedValue()),
                        HushTelegramPreferenceFragment.editMediaLabel((Integer) change.getValue())));
            } else if (change.getKey() == Settings.KEEP_EDIT_HOURS) {
                lines.add(L10n.f("%1$s: %2$s to %3$s", L10n.t("Remove edit history after"),
                        HushTelegramPreferenceFragment.editHoursLabel(Settings.KEEP_EDIT_HOURS.savedValue()),
                        HushTelegramPreferenceFragment.editHoursLabel((Integer) change.getValue())));
            } else if (change.getKey() == Settings.KEEP_EDIT_KINDS_LEFT_OUT) {
                lines.add(L10n.f("%1$s: %2$s to %3$s", L10n.t("Where to keep edits"),
                        HushTelegramPreferenceFragment.editKindsLabel(Settings.KEEP_EDIT_KINDS_LEFT_OUT.savedValue()),
                        HushTelegramPreferenceFragment.editKindsLabel((String) change.getValue())));
            } else if (change.getKey() == Settings.LINK_PREVIEW_RULE_LIST) {
                int before = LinkPreviewRules.saved().rules.size();
                int after = LinkPreviewRules.parse((String) change.getValue()).rules.size();
                lines.add(L10n.f("%1$s: %2$s to %3$s", L10n.t("Link preview rules"),
                        L10n.quantity(before, "%1$d rule", "%1$d rules", before),
                        L10n.quantity(after, "%1$d rule", "%1$d rules", after)));
            } else if (change.getKey() == Settings.TEXT_REPLACEMENT_LIST) {
                // How many, not which: they can hold a name or an address.
                lines.add(L10n.f("%1$s: %2$s to %3$s", L10n.t("Replacement list"), TextReplacements.saved().rules.size(),
                        TextReplacements.parse((String) change.getValue()).rules.size()));
            } else if (change.getKey() == Settings.BOOKMARKS) {
                // How many, not which: they're the person's own messages.
                lines.add(L10n.f("%1$s: %2$s to %3$s", L10n.t("Bookmarks"),
                        bookmarkCount(Settings.BOOKMARKS.savedValue()), bookmarkCount((String) change.getValue())));
            } else if (change.getKey() instanceof StringSetting) {
                String title = L10n.t(change.getKey() == Settings.MESSAGE_FILTERS_GROUPS ? "Filters for groups" : "Filters for channels");
                int count = MessageFilters.lines((String) change.getValue()).size();
                lines.add(title + ": " + L10n.quantity(count, "%1$d filter", "%1$d filters", count));
            } else if (change.getKey() == Settings.STICKER_SIZE) {
                NumberFormat percent = NumberFormat.getPercentInstance(L10n.locale());
                lines.add(L10n.f("%1$s: %2$s to %3$s", L10n.t("Sticker size"),
                        percent.format(StickerSize.percent(Settings.STICKER_SIZE.savedValue()) / 100.0),
                        percent.format(((Integer) change.getValue()) / 100.0)));
            } else if (change.getKey() == Settings.CHAT_LIST_AVATAR_SIZE) {
                NumberFormat percent = NumberFormat.getPercentInstance(L10n.locale());
                lines.add(L10n.f("%1$s: %2$s to %3$s", L10n.t("Avatar size"),
                        percent.format(ChatListAvatar.percent(Settings.CHAT_LIST_AVATAR_SIZE.savedValue()) / 100.0),
                        percent.format(((Integer) change.getValue()) / 100.0)));
            } else if (change.getKey() == Settings.STICKER_PANEL_SIZE) {
                lines.add(L10n.f("%1$s: %2$s to %3$s", L10n.t("Sticker panel size"),
                        HushTelegramPreferenceFragment.stickerPanelLabel(Settings.STICKER_PANEL_SIZE.savedValue()),
                        HushTelegramPreferenceFragment.stickerPanelLabel((Integer) change.getValue())));
            } else if (change.getKey() == Settings.RECENT_STICKERS) {
                lines.add(L10n.f("%1$s: %2$s to %3$s", L10n.t("Recent stickers to keep"),
                        HushTelegramPreferenceFragment.recentStickersLabel(Settings.RECENT_STICKERS.savedValue()),
                        HushTelegramPreferenceFragment.recentStickersLabel((Integer) change.getValue())));
            } else if (change.getKey() == Settings.CACHE_SIZE_LIMIT) {
                lines.add(L10n.f("%1$s: %2$s to %3$s", L10n.t("Cache size limit"),
                        CacheLimit.label(Settings.CACHE_SIZE_LIMIT.savedValue()), CacheLimit.label((Integer) change.getValue())));
            } else if (change.getKey() == Settings.DOWNLOAD_LIMIT_WIFI || change.getKey() == Settings.DOWNLOAD_LIMIT_MOBILE) {
                IntegerSetting limit = (IntegerSetting) change.getKey();
                lines.add(L10n.f("%1$s: %2$s to %3$s", HushTelegramPreferenceFragment.speedLimitTitle(limit),
                        SpeedLimit.label(limit.savedValue()), SpeedLimit.label((Integer) change.getValue())));
            } else if (change.getKey() == Settings.LIST_BACKGROUND_DIM) {
                lines.add(L10n.f("%1$s: %2$s to %3$s", L10n.t("Background dim"),
                        HushTelegramPreferenceFragment.percent(Settings.LIST_BACKGROUND_DIM.savedValue()),
                        HushTelegramPreferenceFragment.percent((Integer) change.getValue())));
            } else if (change.getKey() == Settings.CHAT_LIST_BANNER_OPACITY) {
                lines.add(L10n.f("%1$s: %2$s to %3$s", L10n.t("Banner opacity"),
                        HushTelegramPreferenceFragment.percent(Settings.CHAT_LIST_BANNER_OPACITY.savedValue()),
                        HushTelegramPreferenceFragment.percent((Integer) change.getValue())));
            } else if (change.getKey() == Settings.CHAT_LIST_BANNER_ZOOM) {
                lines.add(L10n.f("%1$s: %2$s to %3$s", L10n.t("Banner picture zoom"),
                        HushTelegramPreferenceFragment.percent(Settings.CHAT_LIST_BANNER_ZOOM.savedValue()),
                        HushTelegramPreferenceFragment.percent((Integer) change.getValue())));
            } else if (change.getKey() == Settings.VIDEO_SEEK_SECONDS) {
                lines.add(L10n.f("%1$s: %2$s to %3$s", L10n.t("Double tap skips"),
                        HushTelegramPreferenceFragment.videoSeekLabel(Settings.VIDEO_SEEK_SECONDS.savedValue()),
                        HushTelegramPreferenceFragment.videoSeekLabel((Integer) change.getValue())));
            }
        }
        return lines;
    }

    /** "2 names" for the names Rename on this phone gave that [saved] holds. */
    private static String nameCount(String saved) {
        int count = LocalNames.count(saved);
        return L10n.quantity(count, "%1$d name", "%1$d names", count);
    }

    /** "2 people" for the people the ignore list [saved] holds. */
    private static String ignoredCount(String saved) {
        return ignoredCount(IgnoredUsers.count(saved));
    }

    private static String ignoredCount(int count) {
        return L10n.quantity(count, "%1$d person", "%1$d people", count);
    }

    /** "2 chats" for the chats Keep chats you're removed from kept that [saved] holds. */
    private static String keptCount(String saved) {
        int count = KeepRemoved.count(saved);
        return L10n.quantity(count, "%1$d chat", "%1$d chats", count);
    }

    /** "3 bookmarks" for the bookmarks [saved] holds. */
    private static String bookmarkCount(String saved) {
        int count = Bookmarks.count(saved);
        return L10n.quantity(count, "%1$d bookmark", "%1$d bookmarks", count);
    }

    /**
     * What the switch's row is called on the page, or its patch's name when this build draws no row
     * for it, so the line names the switch the way the person sees it.
     */
    static String switchTitle(HushTelegramPreferenceFragment page, BooleanSetting setting) {
        Preference row = page.findPreference(setting.key);
        if (row != null && row.getTitle() != null) return row.getTitle().toString();
        for (PatchFamily family : PatchFamily.values()) {
            if (family.switches.contains(setting)) return L10n.t(family.patchName);
        }
        return setting.key;
    }

    private static void answered(HushTelegramPreferenceFragment page) {
        page.pendingImport = null;
        page.importPreview = null;
    }

    private static void apply(HushTelegramPreferenceFragment page, @Nullable Bundle chosen) {
        SettingsBackup.Snapshot snapshot = SettingsBackup.Snapshot.fromBundle(chosen);
        // A preview read before the lock went on is answered by the lock too.
        if (snapshot == null || SettingsLock.refuses()) return;
        // The switches ask for the passcode before they show hidden chats or accounts again, and a
        // file mustn't be the way round them. Cancel leaves the whole file out.
        if (unlocksHidden(snapshot)) {
            page.askPasscode(() -> write(page, snapshot));
            return;
        }
        write(page, snapshot);
    }

    /**
     * Whether [snapshot] would turn off Hide picked chats or its passcode while that passcode is on,
     * Hide accounts or its lock while that lock is on, or Lock picked chats while it's on.
     */
    static boolean unlocksHidden(SettingsBackup.Snapshot snapshot) {
        Map<Setting<?>, Object> changes = snapshot.changes();
        return HushTelegramPreferenceFragment.passcodeOn()
                && (turnsOff(changes, Settings.HIDDEN_CHATS) || turnsOff(changes, Settings.HIDDEN_CHATS_PASSCODE))
                || HushTelegramPreferenceFragment.accountsLockOn()
                && (turnsOff(changes, Settings.HIDE_ACCOUNTS) || turnsOff(changes, Settings.HIDDEN_ACCOUNTS_LOCK))
                || HushTelegramPreferenceFragment.chatLockOn() && turnsOff(changes, Settings.CHAT_LOCK);
    }

    private static boolean turnsOff(Map<Setting<?>, Object> changes, BooleanSetting setting) {
        return Boolean.FALSE.equals(changes.get(setting));
    }

    private static void write(HushTelegramPreferenceFragment page, SettingsBackup.Snapshot snapshot) {
        // The lock may have gone on while the passcode was asked for.
        if (SettingsLock.refuses()) return;
        Run run = start(IMPORT, L10n.t("Importing settings"));
        if (run == null) return;
        // For what the file names, a page shows what the store now holds rather than reading its own
        // row back into it. Named, not only changed: which of them change is worked out again on
        // the worker. Every other switch stays the person's to change.
        Set<Setting<?>> named = new HashSet<>(snapshot.values.keySet());
        named.addAll(snapshot.lists.keySet());
        named.addAll(snapshot.numbers.keySet());
        // The title emoji is text, and it waits for a restart like a switch does.
        named.addAll(snapshot.texts.keySet());
        // What each is saved as now. A switch that waits for a restart is running that, unless a
        // change before this one already put its running value on record.
        Map<Setting<?>, Object> before = new HashMap<>();
        for (Setting<?> setting : named) before.put(setting, setting.savedValue());
        importing(named);
        boolean accepted = false;
        try {
            // Counted before the write, which makes every change match the store.
            String done = importedMessage(snapshot.switchChanges());
            accepted = Utils.runOnBackgroundThread(() -> {
                String said = null;
                try {
                    SettingsBackup.apply(snapshot);
                    said = done;
                } catch (SettingsBackup.ApplyFailed failure) {
                    Logger.printInfo(() -> "Settings import failed: " + failure.getMessage()
                            + (failure.rolledBack ? ", rolled back" : ", not rolled back"));
                    said = failure.rolledBack
                            ? L10n.t("Couldn't import the settings. Nothing was changed.")
                            : L10n.t("Couldn't import or restore old settings. Check the switches.");
                } finally {
                    String result = said;
                    Utils.runOnMainThread(() -> {
                        // A row's own change notes the restart it owes. The import's skipped that,
                        // and the card went on saying every switch was working.
                        AbstractPreferenceFragment.noteRestartPending(before);
                        // The picture behind the lists shows a change at once, as its own rows do.
                        if (named.contains(Settings.LIST_BACKGROUND) || named.contains(Settings.LIST_BACKGROUND_DIM)) {
                            ListBackground.changed();
                        }
                        if (named.contains(Settings.CHAT_LIST_BANNER)) ChatListBanner.changed();
                        if (named.contains(Settings.CHAT_LIST_BANNER_OPACITY) || named.contains(Settings.CHAT_LIST_BANNER_ZOOM)) {
                            ChatListBanner.redraw();
                        }
                        importing(null);
                        finish(run);
                        if (result != null) tell(IMPORT, result);
                    });
                }
            });
        } catch (RuntimeException error) {
            Logger.printInfo(() -> "Settings import didn't start: " + error.getClass().getSimpleName());
        } finally {
            // This path has no wait that runs out, so nothing else would give the rows back.
            if (!accepted) {
                importing(null);
                notStarted(run, IMPORT);
            }
        }
    }

    /**
     * Says which settings a running import may write, or with null that it ended, and has every
     * page on screen show it. While it runs their rows are out of reach and take their value from
     * what was written; when it ends every row shows what its switch is saved as.
     */
    private static void importing(@Nullable Set<Setting<?>> owned) {
        Set<String> keys = new HashSet<>();
        if (owned != null) for (Setting<?> setting : owned) keys.add(setting.key);
        AbstractPreferenceFragment.settingImportKeys = keys;
        AbstractPreferenceFragment.settingImportInProgress = owned != null;
        List<HushTelegramPreferenceFragment> pages = new ArrayList<>();
        for (WeakReference<SettingsBackupPreference> held : ROWS) {
            SettingsBackupPreference row = held.get();
            if (row != null && row.page.isAdded() && !pages.contains(row.page)) pages.add(row.page);
        }
        for (HushTelegramPreferenceFragment page : pages) page.refreshSwitches();
    }

    /** What the toast after an import says: how many switches changed. */
    static String importedMessage(int switches) {
        return switches == 0 ? L10n.t("Settings imported.") : L10n.quantity(switches,
                "Settings imported. %1$d switch changed.", "Settings imported. %1$d switches changed.", switches);
    }

    @Nullable
    private static Context appContext(HushTelegramPreferenceFragment page) {
        Activity activity = page.getActivity();
        return activity != null ? activity.getApplicationContext() : Utils.getContext();
    }

    /** Claims the rows for one run, or says why not. */
    @Nullable
    private static Run start(int action, String line) {
        if (stillStalled(action)) return null;
        Run run = new Run();
        if (!OWNER.compareAndSet(null, run)) {
            tell(action, L10n.t("Couldn't start that. Try again in a moment."));
            return null;
        }
        runningAction = action;
        runningLine = line;
        setRowsBusy(action, line);
        return run;
    }

    /** Gives the rows back, if [run] still holds them. */
    private static boolean finish(Run run) {
        if (!OWNER.compareAndSet(run, null)) return false;
        runningAction = 0;
        runningLine = null;
        setRowsBusy(0, null);
        return true;
    }

    /** The worker queue was full, so nothing ran: the rows come back and the person hears why. */
    private static void notStarted(Run run, int action) {
        run.ended = true;
        finish(run);
        tell(action, L10n.t("Couldn't start that. Try again in a moment."));
    }

    /**
     * A file run's worker has returned. The rows come back and [result] runs, unless the screen
     * already stopped waiting for it: then it says nothing and offers nothing.
     */
    private static void ended(Run run, @Nullable Runnable result) {
        run.ended = true;
        Utils.runOnMainThread(() -> {
            if (!finish(run)) {
                Logger.printInfo(() -> "Settings file: the app answered after the screen stopped waiting");
                return;
            }
            if (result != null) result.run();
        });
    }

    /**
     * After {@link #timeoutMs} the rows come back if [run] still holds them, the open is cancelled
     * through the file's app and the file is closed. An app can ignore both, so [message] says only
     * that the screen stopped waiting, never that the app stopped.
     */
    private static void watch(Run run, int action, String message) {
        Utils.runOnMainThreadDelayed(() -> {
            if (!finish(run)) return;
            if (!run.ended) stalled = run;
            run.cancel.cancel();
            Closeable open = run.open;
            // Closing can wait on the app too, so not on the main thread.
            if (open != null) new Thread(() -> closeQuietly(open), "hushtelegram-settings-file").start();
            Logger.printInfo(() -> "Settings file: stopped waiting on the app holding it");
            tell(action, message);
        }, timeoutMs);
    }

    /** Says so, and answers true, while a run the screen stopped waiting for still holds a worker. */
    private static boolean stillStalled(int action) {
        Run held = stalled;
        if (held == null || held.ended) return false;
        tell(action, L10n.t("That file's app still hasn't answered. Try again later."));
        return true;
    }

    /**
     * Says [line] and puts it above the summary of [action]'s row until the next run. A toast shows
     * two lines, which at large text cut most of these off, and the row keeps them whole.
     */
    private static void tell(int action, String line) {
        Utils.showToastLong(line);
        for (WeakReference<SettingsBackupPreference> held : ROWS) {
            SettingsBackupPreference row = held.get();
            if (row != null && row.rowAction == action && row.busyLine == null) {
                row.setSummary(line + "\n" + row.restingSummary);
            }
        }
    }

    private static void closeQuietly(@Nullable Closeable open) {
        if (open == null) return;
        try {
            open.close();
        } catch (IOException | RuntimeException ignored) {
            // Nothing more to do with a file that won't close.
        }
    }

    /**
     * Takes both rows out of reach while one of them runs and puts the running line on the one
     * acting. With a zero action and no line, they come back with their own summaries.
     */
    static void setRowsBusy(int action, @Nullable String line) {
        for (WeakReference<SettingsBackupPreference> held : ROWS) {
            SettingsBackupPreference row = held.get();
            if (row == null) {
                ROWS.remove(held);
                continue;
            }
            if (line == null) row.showResting();
            else row.showBusy(action, line);
        }
    }

    /** The summary this row rests on, without a running line or the result of the last run. */
    CharSequence restingSummary() {
        return restingSummary;
    }

    private void showBusy(int action, @Nullable String line) {
        busyLine = line;
        setEnabled(false);
        if (busyLine != null) setSummary(busyLine);
    }

    private void showResting() {
        busyLine = null;
        setEnabled(true);
        setSummary(restingSummary);
    }

    @Override
    protected void onBindView(View view) {
        super.onBindView(view);
        // A screen reader hears the row as unavailable, and this says why. Older versions read the
        // summary, which shows the same line.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) view.setStateDescription(busyLine);
    }
}
