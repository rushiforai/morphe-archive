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
 * Forked from:
 * https://github.com/SysAdminDoc/hushfeed/blob/bcc57ee555f4346c4eb1cbdae9f6ca8a3fa6fef4/extensions/tiktok/src/main/java/app/hushpinterest/extension/tiktok/settings/preference/SettingsBackupPreference.java
 * Copyright 2026 Hushfeed contributors (GPL-3.0).
 *
 * Modified for Hushfacebook (Facebook), 2026: two rows, Export settings and Import settings, on the
 * framework preference page inside Hushfacebook's settings dialog; an import is read and shown as a
 * preview of named switch changes before anything is written, with one-step Undo after import.
 * Modified for HushPinterest (Pinterest), 2026: named before/after review and a nonmodal one-step
 * Undo row that expires when a later saved-switch edit would be overwritten.
 */
package app.hushpinterest.extension.pinterest.settings;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.AssetFileDescriptor;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.os.Build;
import android.os.OperationCanceledException;
import android.preference.Preference;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.text.style.TypefaceSpan;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.io.Closeable;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.ref.WeakReference;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicReference;

import app.hushpinterest.extension.pinterest.ads.AiPins;
import app.hushpinterest.extension.pinterest.ads.SeenPins;
import app.hushpinterest.extension.pinterest.ui.BoardSheet;
import app.hushpinterest.extension.pinterest.ui.BoardTabCovers;
import app.hushpinterest.extension.pinterest.ui.BoardTabs;
import app.hushpinterest.extension.pinterest.ui.LandingTab;
import app.hushpinterest.extension.pinterest.ui.LoadAhead;
import app.hushpinterest.extension.pinterest.ui.PinMenuRows;
import app.hushpinterest.extension.pinterest.ui.PinPageArrows;
import app.hushpinterest.extension.pinterest.ui.PostedDate;
import app.hushpinterest.extension.pinterest.ui.SaveSound;
import app.hushpinterest.extension.shared.L10n;
import app.hushpinterest.extension.shared.Logger;
import app.hushpinterest.extension.shared.Utils;
import app.hushpinterest.extension.shared.settings.BooleanSetting;
import app.hushpinterest.extension.shared.settings.Setting;
import app.hushpinterest.extension.shared.settings.StringSetting;
import app.hushpinterest.extension.shared.settings.preference.AbstractPreferenceFragment;
import app.hushpinterest.extension.shared.settings.preference.ImmediateAction;
import app.hushpinterest.extension.shared.settings.preference.LogBufferManager;

import static app.hushpinterest.extension.pinterest.settings.SaveButtonColorSetting.NAV_BADGE_COLOR;
import static app.hushpinterest.extension.pinterest.settings.SaveButtonColorSetting.SAVE_BUTTON_COLOR;

/**
 * Export settings, Import settings and Undo import.
 *
 * <p>Export and Import open Android's file picker from the settings page. The picker is an activity of its
 * own, so Android may rebuild Pinterest's activity behind it, and the settings dialog and its page
 * with it. The result still reaches the page: Android hands it to the fragment the request came
 * from by the name the framework gave it, and a rebuilt page is given the same one. So nothing
 * about a request is kept on the page. Its code says which it was, and the file's address comes
 * with the result.
 *
 * <p>An import reads the file first and shows each saved-switch change by name. Nothing is written
 * until the person says so, and then everything is written in one commit. The preview is kept in
 * the page's saved state, so a rotation or a trip away from Pinterest brings it back.
 *
 * <p>The app holding a file opens, reads and writes it on a worker. The screen waits for it
 * {@link #timeoutMs} at most, then gives the rows back, cancels the open and closes the file.
 * Whatever that app does afterwards shows nothing and changes nothing. An export is read back, so
 * a file that won't import isn't called saved.
 */
@SuppressWarnings("deprecation") // Framework preferences are what the shared settings page builds on.
public class SettingsBackupPreference extends Preference implements ImmediateAction {
    static final int EXPORT = 7311;
    static final int IMPORT = 7312;
    static final int UNDO = 7313;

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
    static final class Run {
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

        /** Cancels the open through the file's app and closes the file. An app can ignore both. */
        void abandon() {
            cancel.cancel();
            Closeable held = open;
            // Closing can wait on the app too, so not on the main thread.
            if (held != null) new Thread(() -> closeQuietly(held), "hushpinterest-settings-file").start();
        }
    }

    /** What reading a written file back showed. */
    enum Written {
        CHECKED,
        /** The app holding the file took it and won't hand it back. */
        UNCHECKED,
        DIFFERENT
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
    private static WeakReference<HushPinterestPreferenceFragment> latestPage = new WeakReference<>(null);

    @Nullable private static SharedPreferences observedStore;
    private static final SharedPreferences.OnSharedPreferenceChangeListener undoListener = (store, key) -> {
        if (!SettingsBackup.carries(key)) return;
        Utils.runOnMainThread(() -> {
            // Review successful saved revisions after the write and any rollback finish.
            if (OWNER.get() == null) setRowsBusy(0, null);
        });
    };

    private final int rowAction;
    private final CharSequence restingSummary;
    /** The line this row shows while it's the one running, else null. */
    @Nullable
    private String busyLine;

    SettingsBackupPreference(HushPinterestPreferenceFragment page, Context context, int action,
                             CharSequence title, CharSequence summary) {
        super(context);
        rowAction = action;
        restingSummary = summary;
        switch (action) {
            case EXPORT: setKey("action_export_settings"); break;
            case IMPORT: setKey("action_import_settings"); break;
            case UNDO: setKey("action_undo_import"); break;
            default: throw new IllegalArgumentException("Unknown backup action");
        }
        setPersistent(false);
        setTitle(title);
        setSummary(summary);
        setOnPreferenceClickListener(preference -> {
            // Rows are out of reach while a run is going, so this is only the race between a tap
            // and that.
            if (OWNER.get() == null && !stillStalled()) {
                if (action == UNDO) undo();
                else pickFile(page, action);
            }
            return true;
        });
        latestPage = new WeakReference<>(page);
        ROWS.add(new WeakReference<>(this));
        observeUndo();
        int running = runningAction;
        if (running != 0) showBusy(running, runningLine);
        else showResting();
    }

    @Override public boolean actsOnTap() { return rowAction == UNDO; }

    private static void observeUndo() {
        SharedPreferences current = Setting.preferences.preferences;
        if (observedStore == current) return;
        if (observedStore != null) observedStore.unregisterOnSharedPreferenceChangeListener(undoListener);
        observedStore = current;
        current.registerOnSharedPreferenceChangeListener(undoListener);
    }

    /**
     * A readable name for the file: the HushPinterest and Pinterest versions it was saved from, then
     * the time in UTC like the diagnostic report.
     */
    static String suggestedExportName() {
        return "hushpinterest-settings-" + inFileName("", ReleaseCheck.runningVersion())
                + inFileName("pinterest-", ReleaseCheck.runningPinterest()) + LogBufferManager.fileTimestamp() + ".json";
    }

    /** [version] after [label] and with nothing a file name can't hold, or nothing for a version nobody knows. */
    private static String inFileName(String label, @Nullable String version) {
        String kept = version == null ? "" : version.replaceAll("[^A-Za-z0-9._-]", "");
        return kept.isEmpty() ? "" : label + kept + "-";
    }

    private static void pickFile(HushPinterestPreferenceFragment page, int action) {
        Intent intent = new Intent(action == EXPORT ? Intent.ACTION_CREATE_DOCUMENT : Intent.ACTION_OPEN_DOCUMENT)
                .addCategory(Intent.CATEGORY_OPENABLE);
        if (action == EXPORT) {
            intent.setType(MIME_TYPE).putExtra(Intent.EXTRA_TITLE, suggestedExportName());
        } else {
            intent.setType("*/*").putExtra(Intent.EXTRA_MIME_TYPES, OPENABLE_TYPES);
        }
        openPicker(page, intent, action);
    }

    /** Opens Android's file picker for [request], or says why it didn't open. */
    static void openPicker(HushPinterestPreferenceFragment page, Intent intent, int request) {
        try {
            page.startActivityForResult(intent, request);
        } catch (ActivityNotFoundException missing) {
            Logger.printInfo(() -> "No file picker for the settings file");
            Utils.showToastLong(L10n.t("This phone has no file picker, so a file can't be chosen."));
        } catch (RuntimeException error) {
            Logger.printInfo(() -> "Could not open the file picker: " + error.getClass().getSimpleName());
            Utils.showToastLong(L10n.t("Couldn't open the file picker. Try again."));
        }
    }

    /**
     * A picker's answer, from the page's onActivityResult.
     *
     * @return whether the request was one of these rows'.
     */
    static boolean onResult(HushPinterestPreferenceFragment page, int request, int result, @Nullable Intent data) {
        if (request != EXPORT && request != IMPORT) return false;
        Uri uri = result == Activity.RESULT_OK && data != null ? data.getData() : null;
        if (uri == null) return true; // Cancelled: nothing to do and nothing to say.
        if (request == EXPORT) export(page, uri);
        else readForPreview(page, uri);
        return true;
    }

    private static void export(HushPinterestPreferenceFragment page, Uri uri) {
        Context context = appContext(page);
        Run run = start(EXPORT, L10n.t("Saving the settings file"));
        if (run == null) return;
        boolean accepted = Utils.runOnBackgroundThread(() -> {
            String said = null;
            try {
                switch (write(context.getContentResolver(), uri, SettingsBackup.create().getBytes(StandardCharsets.UTF_8), run)) {
                    case CHECKED: said = L10n.t("Settings exported."); break;
                    case UNCHECKED: said = L10n.t("Settings exported, but the app holding it blocked the check."); break;
                    default: said = L10n.t("Settings file saved but reads back wrong. Save it as a new file.");
                }
            } catch (Exception error) {
                Logger.printInfo(() -> "Settings export failed: " + error.getClass().getSimpleName());
                said = L10n.t("Couldn't save the settings file. Try again.");
            } finally {
                String result = said;
                ended(run, result == null ? null : () -> Utils.showToastLong(result));
            }
        });
        if (!accepted) notStarted(run);
        else watch(run, L10n.t("The file's app is too slow. Check the file before you use it."));
    }

    /**
     * Writes over whatever is there, reads the file back and says how that went. "wt" truncates a
     * file being replaced; an app that turns the mode down gets "w", which can leave old bytes past
     * the new end. The read back catches that and anything else that keeps the file from importing.
     * An app that won't hand the file back leaves it unchecked, and the answer says so.
     */
    static Written write(ContentResolver resolver, Uri uri, byte[] bytes, Run run) throws IOException {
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
            if (refused.reason == SettingsBackup.Reason.UNREADABLE) return Written.UNCHECKED;
            back = null;
        }
        if (new String(bytes, StandardCharsets.UTF_8).equals(back)) return Written.CHECKED;
        Logger.printInfo(() -> "Settings file read back differently");
        return Written.DIFFERENT;
    }

    private static void readForPreview(HushPinterestPreferenceFragment page, Uri uri) {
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
                result = () -> Utils.showToastLong(said);
            } finally {
                ended(run, result);
            }
        });
        if (!accepted) notStarted(run);
        else watch(run, L10n.t("The file's app is too slow. Nothing was changed."));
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
                return L10n.t("That file is too large for a settings file. Nothing was changed.");
            case ENCODING:
                return L10n.t("That file isn't readable text. Nothing was changed.");
            case DAMAGED:
                return L10n.t("That file is damaged or partly downloaded. Nothing was changed.");
            case DUPLICATE:
                return L10n.t("That file lists a setting twice. Nothing was changed.");
            case FORMAT:
                return L10n.t("That isn't a HushPinterest settings file. Nothing was changed.");
            case SCHEMA:
                return L10n.t("That file is from a newer HushPinterest. Nothing was changed.");
            case VALUE:
                return L10n.t("A value in that file can't be read. Nothing was changed.");
            default:
                return L10n.t("Couldn't open that file. Nothing was changed.");
        }
    }

    /** Hands a read file to the page on screen, which shows the preview now or when it resumes. */
    private static void offer(SettingsBackup.Snapshot snapshot) {
        HushPinterestPreferenceFragment page = latestPage.get();
        if (page == null || !page.isAdded()) {
            // The settings screen was closed while the file was read.
            Logger.printInfo(() -> "Settings file read with no settings page left to preview it on");
            return;
        }
        page.pendingImport = snapshot.toBundle();
        if (page.isResumed()) showPreview(page);
    }

    /** Called when the page resumes: a preview waiting on an answer is shown again. */
    static void onPageResumed(HushPinterestPreferenceFragment page) {
        if (page.pendingImport != null) showPreview(page);
    }

    /**
     * Takes the preview off the screen without answering it, when the page's view goes. A page
     * rebuilt from the saved state shows it again.
     */
    static void closePreview(HushPinterestPreferenceFragment page) {
        AlertDialog shown = page.importPreview;
        page.importPreview = null;
        if (shown == null) return;
        shown.setOnCancelListener(null);
        shown.dismiss();
    }

    /** Named saved-value changes, including settings whose patch isn't installed in this build. */
    static String previewMessage(SettingsBackup.Snapshot snapshot) {
        synchronized (Setting.class) {
            Map<Setting<?>, Object> changes = snapshot.changes();
            int switches = SettingsBackup.switchesIn(changes);
            StringBuilder message = new StringBuilder(switches > 0
                    ? L10n.quantity(switches, "%1$d switch will change.", "%1$d switches will change.", switches)
                    : changes.isEmpty()
                    ? L10n.t("Your settings already match that file, so nothing will change.")
                    : textsHeader(changes));
            for (Map.Entry<Setting<?>, Object> entry : changes.entrySet()) {
                boolean installed;
                if (entry.getKey() instanceof MutedWordsSetting) {
                    MutedWordsSetting list = (MutedWordsSetting) entry.getKey();
                    message.append("\n\n").append(L10n.f("%1$s (%2$s to %3$s)", L10n.t("Muted words"),
                            listSize(list.persistedValue()), listSize((String) entry.getValue())));
                    installed = PatchFamily.Capability.FEED_MUTED_WORDS.installed();
                } else if (entry.getKey() == SAVE_BUTTON_COLOR) {
                    message.append("\n\n").append(L10n.f("%1$s (%2$s to %3$s)", L10n.t("Save button color"),
                            colorName(SAVE_BUTTON_COLOR.persistedValue()), colorName((String) entry.getValue())));
                    installed = PatchFamily.Capability.CLOSEUP_SAVE_BUTTON.installed();
                } else if (entry.getKey() == NAV_BADGE_COLOR) {
                    message.append("\n\n").append(L10n.f("%1$s (%2$s to %3$s)", L10n.t("Notifications dot color"),
                            colorName(NAV_BADGE_COLOR.persistedValue()), colorName((String) entry.getValue())));
                    installed = PatchFamily.Capability.NAV_BADGE.installed();
                } else if (entry.getKey() instanceof StringSetting) {
                    StringSetting choice = (StringSetting) entry.getKey();
                    message.append("\n\n").append(L10n.f("%1$s (%2$s to %3$s)", choiceTitle(choice),
                            choiceLabel(choice, choice.persistedValue()), choiceLabel(choice, (String) entry.getValue())));
                    installed = choiceInstalled(choice);
                } else {
                    BooleanSetting setting = (BooleanSetting) entry.getKey();
                    message.append("\n\n").append(L10n.f("%1$s (%2$s to %3$s)", switchName(setting),
                            switchValue(setting.persistedValue()), switchValue((Boolean) entry.getValue())));
                    installed = available(setting);
                }
                if (!installed) {
                    message.append('\n').append(L10n.t("Your choice is saved, but this build doesn't include the "
                        + "patch for it."));
                }
            }
            if (snapshot.unknown > 0) {
                message.append("\n\n").append(L10n.quantity(snapshot.unknown,
                        "%1$d item in that file isn't a setting this version of HushPinterest knows, so it'll be left out.",
                        "%1$d items in that file aren't settings this version of HushPinterest knows, so they'll be left out.",
                        snapshot.unknown));
            }
            return message.toString();
        }
    }

    /** The preview's first line when a file changes no switch, only muted words, colors or list choices. */
    private static String textsHeader(Map<Setting<?>, Object> changes) {
        int choices = 0;
        for (Setting<?> setting : changes.keySet()) {
            if (SettingsBackup.CHOICES.contains(setting)) choices++;
        }
        if (choices == changes.size()) {
            return L10n.quantity(choices, "%1$d choice will change.", "%1$d choices will change.", choices);
        }
        if (choices > 0) return L10n.t("Your settings will change.");
        boolean words = changes.containsKey(Settings.MUTED_WORDS);
        boolean save = changes.containsKey(SAVE_BUTTON_COLOR);
        boolean badge = changes.containsKey(NAV_BADGE_COLOR);
        if (!badge) {
            return !save ? L10n.t("Your muted words will change.")
                    : words ? L10n.t("Your muted words and Save button color will change.")
                    : L10n.t("Your Save button color will change.");
        }
        return words ? L10n.t("Your muted words and colors will change.")
                : save ? L10n.t("Your colors will change.")
                : L10n.t("Your Notifications dot color will change.");
    }

    private static String switchValue(boolean value) {
        return value ? L10n.t("On") : L10n.t("Off");
    }

    /** A saved list in the preview: how many words it holds. */
    private static String listSize(String saved) {
        int count = MutedWordsSetting.entries(saved).size();
        return count == 0 ? L10n.t("none") : L10n.quantity(count, "%1$d word", "%1$d words", count);
    }

    /** A saved Save button color in the preview: its code, or Pinterest's red when there's none. */
    private static String colorName(String saved) {
        return saved.isEmpty() ? L10n.t("Pinterest's red") : L10n.isolate(saved);
    }

    /** A list choice in the preview, by the title of the row that sets it. */
    static String choiceTitle(StringSetting choice) {
        if (choice == AiPins.LABEL) return L10n.t("AI label");
        if (choice == SeenPins.FOR) return L10n.t("Hide seen pins for");
        if (choice == SeenPins.KEEP) return L10n.t("Seen pins to remember");
        if (choice == LandingTab.TAB) return L10n.t("Opening tab");
        if (choice == PostedDate.SIZE_SHOWS) return L10n.t("Image size shows");
        if (choice == PinPageArrows.PREVIOUS_SPOT) return L10n.t("Previous pin arrow");
        if (choice == PinPageArrows.NEXT_SPOT) return L10n.t("Next pin arrow");
        if (choice == LoadAhead.PINS_AHEAD) return L10n.t("Pins loaded ahead");
        if (choice == SaveSound.VOLUME) return L10n.t("Save sound volume");
        if (choice == SaveSound.STREAM) return L10n.t("Save sound follows");
        if (choice == BoardTabs.POSITION) return L10n.t("Board name position");
        if (choice == BoardTabCovers.DIMMING) return L10n.t("Board cover dimming");
        if (choice == PinMenuRows.PICKED) return L10n.t("Pick pin menu rows");
        if (choice == BoardSheet.SIZE) return L10n.t("Board list height");
        if (choice == LongPressMenuSetting.PICKED) return L10n.t("Long-press menu");
        throw new IllegalArgumentException("Unlisted backup choice");
    }

    /** A saved list choice in the preview, named the way its row's list names it. */
    static String choiceLabel(StringSetting choice, String saved) {
        if (choice == AiPins.LABEL) return AiLabelPreference.label(saved);
        if (choice == SeenPins.FOR) return SeenPinsForPreference.label(saved);
        if (choice == SeenPins.KEEP) return SeenPinsLimitPreference.label(saved);
        if (choice == LandingTab.TAB) return LandingTabPreference.label(saved);
        if (choice == PostedDate.SIZE_SHOWS) return ImageSizeShowsPreference.label(saved);
        if (choice == PinPageArrows.PREVIOUS_SPOT || choice == PinPageArrows.NEXT_SPOT) return spotName(saved);
        if (choice == LoadAhead.PINS_AHEAD) return PinsAheadPreference.label(saved);
        if (choice == SaveSound.VOLUME) return SaveSoundVolumePreference.label(saved);
        if (choice == SaveSound.STREAM) {
            return SaveSoundVolumePreference.label(SaveSound.NOTIFICATION.equals(saved) ? SaveSound.NOTIFICATION
                    : SaveSound.MEDIA);
        }
        if (choice == BoardTabs.POSITION) return BoardTabPositionPreference.label(saved);
        if (choice == BoardTabCovers.DIMMING) return BoardCoverDimmingPreference.label(saved);
        if (choice == PinMenuRows.PICKED) return rowCount(saved);
        if (choice == BoardSheet.SIZE) return BoardSheetSizePreference.label(saved);
        if (choice == LongPressMenuSetting.PICKED) return LongPressMenuPreference.label(saved);
        throw new IllegalArgumentException("Unlisted backup choice");
    }

    /** Hidden pin menu rows in the preview: how many, since their names depend on the Pinterest build. */
    private static String rowCount(String saved) {
        Set<String> rows = new HashSet<>();
        for (String key : saved.split(",")) {
            if (!key.trim().isEmpty()) rows.add(key.trim());
        }
        return rows.isEmpty() ? L10n.t("none") : L10n.quantity(rows.size(), "%1$d row", "%1$d rows", rows.size());
    }

    /** A dragged pin page arrow in the preview: where it sits as shares of the page, or its own place. */
    private static String spotName(String saved) {
        float[] spot = PinPageArrows.spot(saved);
        if (spot == null) return L10n.t("At the side");
        return L10n.f("%1$d%% across, %2$d%% down", Math.round(spot[0] * 100), Math.round(spot[1] * 100));
    }

    /** Whether this build has the row that sets [choice], the way the settings page decides it. */
    private static boolean choiceInstalled(StringSetting choice) {
        if (choice == AiPins.LABEL) {
            return PatchFamily.HIDE_AI_PINS.inBuild() && PatchFamily.Capability.AI_LABEL.installed();
        }
        if (choice == SeenPins.FOR || choice == SeenPins.KEEP) {
            return PatchFamily.FILTER_FEED.inBuild() && PatchFamily.Capability.FEED_SEEN_PINS.installed();
        }
        if (choice == LandingTab.TAB) {
            return PatchFamily.HIDE_NAVIGATION_BUTTONS.inBuild() && PatchFamily.Capability.LANDING_TAB.installed();
        }
        if (choice == PostedDate.SIZE_SHOWS) {
            return PatchFamily.SHOW_IMAGE_SIZE.inBuild() && PatchFamily.Capability.IMAGE_SIZE.installed();
        }
        if (choice == PinPageArrows.PREVIOUS_SPOT || choice == PinPageArrows.NEXT_SPOT) {
            return PatchFamily.SWIPE_TO_CLOSE_PINS.inBuild() && PatchFamily.Capability.PIN_PAGE_ARROWS.installed();
        }
        if (choice == LoadAhead.PINS_AHEAD) {
            return PatchFamily.SWIPE_TO_CLOSE_PINS.inBuild() && PatchFamily.Capability.LOAD_AHEAD.installed();
        }
        if (choice == SaveSound.VOLUME || choice == SaveSound.STREAM) return PatchFamily.CUSTOM_SAVE_SOUND.inBuild();
        if (choice == BoardTabs.POSITION) return PatchFamily.BOARD_TABS.inBuild();
        if (choice == BoardTabCovers.DIMMING) {
            return PatchFamily.BOARD_TABS.inBuild() && PatchFamily.Capability.BOARD_TAB_COVERS.installed();
        }
        if (choice == PinMenuRows.PICKED) {
            return PatchFamily.HIDE_PIN_MENU_ITEMS.inBuild() && PatchFamily.Capability.PIN_MENU_ROWS.installed();
        }
        if (choice == LongPressMenuSetting.PICKED) {
            return PatchFamily.LONG_PRESS_DOWNLOAD.inBuild() && PatchFamily.Capability.LONG_PRESS_LIST.installed();
        }
        return PatchFamily.EXPAND_BOARD_LIST.inBuild();
    }

    static String switchName(BooleanSetting setting) {
        switch (setting.key) {
            case "hushpinterest_hide_ads": return L10n.t("Hide ads");
            case "hushpinterest_hide_ai_pins": return L10n.t("Hide AI-labeled pins");
            case "hushpinterest_hide_ai_self_described": return L10n.t("Hide pins that say they're AI");
            case "hushpinterest_early_ai_label": return L10n.t("Show the AI label right away");
            case "hushpinterest_blur_ai_pins": return L10n.t("Blur AI pins instead");
            case "hushpinterest_hide_shopping": return L10n.t("Hide shopping and product pins");
            case "hushpinterest_hide_paid_links": return L10n.t("Hide Paid link pins");
            case "hushpinterest_hide_video_pins": return L10n.t("Hide video pins");
            case "hushpinterest_hide_saved_pins": return L10n.t("Hide pins you've already saved");
            case "hushpinterest_hide_saved_pins_elsewhere": return L10n.t("Hide saved pins in search and More to explore");
            case "hushpinterest_hide_seen_pins": return L10n.t("Hide pins you've already seen");
            case "hushpinterest_hide_seen_pins_search": return L10n.t("Hide seen pins in search");
            case "hushpinterest_hide_home_suggestions": return L10n.t("Hide Home suggestions");
            case "hushpinterest_hide_refine_search": return L10n.t("Hide Refine your search");
            case "hushpinterest_hide_blocked_people": return L10n.t("Hide pins from people you've blocked");
            case "hushpinterest_boards_open_on_saves": return L10n.t("Open boards on All saves");
            case "hushpinterest_blur_muted_pins": return L10n.t("Blur muted pins instead");
            case "hushpinterest_blur_blocked_pins": return L10n.t("Blur blocked people's pins instead");
            case "hushpinterest_keep_home_feed": return L10n.t("Keep Home feed");
            case "hushpinterest_back_leaves_home": return L10n.t("Back leaves Home right away");
            case "hushpinterest_hide_refresh_pill": return L10n.t("Hide the refresh pill");
            case "hushpinterest_disable_analytics": return L10n.t("Disable analytics");
            case "hushpinterest_strip_link_tracking": return L10n.t("Strip link tracking");
            case "hushpinterest_plain_pin_links": return L10n.t("Plain pin links");
            case "hushpinterest_hide_ad_id": return L10n.t("Hide advertising ID");
            case "hushpinterest_hide_recents_preview": return L10n.t("Hide recent apps preview");
            case "hushpinterest_like_comment_history": return L10n.t("Like and comment history");
            case "hushpinterest_download_pins": return L10n.t("Download pins");
            case "hushpinterest_save_in_pinterest_folder": return L10n.t("Save in Pinterest's folder");
            case "hushpinterest_download_unmetered_only": return L10n.t("Download on unmetered networks only");
            case "hushpinterest_download_no_roaming": return L10n.t("No downloads while roaming");
            case "hushpinterest_download_board": return L10n.t("Download board");
            case "hushpinterest_board_folders": return L10n.t("Board folders");
            case "hushpinterest_shuffle_boards": return L10n.t("Shuffle boards");
            case "hushpinterest_copy_image": return L10n.t("Copy image");
            case "hushpinterest_share_image": return L10n.t("Share image");
            case "hushpinterest_save_downloaded_pins": return L10n.t("Save pins you download");
            case "hushpinterest_download_saved_pins": return L10n.t("Download pins you save");
            case "hushpinterest_long_press_download": return L10n.t("Long-press download");
            case "hushpinterest_long_press_view": return L10n.t("Long-press view");
            case "hushpinterest_viewer_arrows": return L10n.t("Arrows in View");
            case "hushpinterest_long_press_copy": return L10n.t("Long-press copy");
            case "hushpinterest_long_press_delete": return L10n.t("Long-press delete");
            case "hushpinterest_long_press_menu_stays": return L10n.t("Keep the long-press menu open");
            case "hushpinterest_long_press_hide_save": return L10n.t("Hide Save in the long-press menu");
            case "hushpinterest_long_press_hide_send": return L10n.t("Hide Send in the long-press menu");
            case "hushpinterest_long_press_hide_search": return L10n.t("Hide Search image in the long-press menu");
            case "hushpinterest_long_press_hide_send_app": return L10n.t("Hide Send with an app in the long-press menu");
            case "hushpinterest_long_press_hide_see_more": return L10n.t("Hide See more and See less in the long-press menu");
            case "hushpinterest_external_browser": return L10n.t("Open links in your browser");
            case "hushpinterest_system_share": return L10n.t("System share sheet");
            case "hushpinterest_hide_screenshot_share": return L10n.t("No screenshot share menu");
            case "hushpinterest_hide_assistant": return L10n.t("Hide Assistant");
            case "hushpinterest_hide_ai_tips": return L10n.t("Hide AI tips on pins");
            case "hushpinterest_hide_search_history": return L10n.t("Hide search history");
            case "hushpinterest_hide_nav_create": return L10n.t("Hide Create button");
            case "hushpinterest_hide_nav_notifications": return L10n.t("Hide Notifications button");
            case "hushpinterest_hide_nav_search": return L10n.t("Hide Search button");
            case "hushpinterest_blank_search_page": return L10n.t("Blank Search page");
            case "hushpinterest_hide_search_suggestions": return L10n.t("Hide suggested searches");
            case "hushpinterest_hide_home_tabs": return L10n.t("Hide Home tabs");
            case "hushpinterest_search_bar_top": return L10n.t("Search bar at the top");
            case "hushpinterest_search_tab_keyboard": return L10n.t("Second Search tap opens the keyboard");
            case "hushpinterest_hide_nav_badge": return L10n.t("Hide Notifications dot");
            case "hushpinterest_messages_tab": return L10n.t("Messages tab");
            case "hushpinterest_hide_bar_names": return L10n.t("Hide bottom bar names");
            case "hushpinterest_hide_header_buttons": return L10n.t("Hide header buttons");
            case "hushpinterest_hide_creator_hub": return L10n.t("Hide Creator Hub and board suggestions");
            case "hushpinterest_black_bottom_bar": return L10n.t("Black bottom bar");
            case "hushpinterest_black_gesture_strip": return L10n.t("Black gesture strip");
            case "hushpinterest_black_comments": return L10n.t("Black comments");
            case "hushpinterest_black_pin_menu": return L10n.t("Black pin menu");
            case "hushpinterest_black_save_sheet": return L10n.t("Black Save to sheet");
            case "hushpinterest_black_sheets": return L10n.t("Black menus and sheets");
            case "hushpinterest_black_boards": return L10n.t("Black board and profile buttons");
            case "hushpinterest_black_toasts": return L10n.t("Black toasts");
            case "hushpinterest_black_buttons": return L10n.t("Black buttons");
            case "hushpinterest_transparent_gesture_bar": return L10n.t("Transparent gesture bar");
            case "hushpinterest_transparent_status_bar": return L10n.t("Transparent status bar");
            case "hushpinterest_hide_closeup_back": return L10n.t("Hide back arrow on pins");
            case "hushpinterest_hide_closeup_lens": return L10n.t("Hide lens button on pins");
            case "hushpinterest_hide_closeup_search_label": return L10n.t("Hide Search image label on pins");
            case "hushpinterest_hide_closeup_like": return L10n.t("Hide like button on pins");
            case "hushpinterest_hide_closeup_comments": return L10n.t("Hide comment button on pins");
            case "hushpinterest_hide_closeup_share": return L10n.t("Hide share button on pins");
            case "hushpinterest_hide_closeup_more": return L10n.t("Hide more button on pins");
            case "hushpinterest_hide_closeup_remix": return L10n.t("Hide Remix button on pins");
            case "hushpinterest_hide_closeup_shuffles": return L10n.t("Hide Made with Shuffles");
            case "hushpinterest_hide_closeup_remixed_from": return L10n.t("Hide Remixed from");
            case "hushpinterest_hide_closeup_visit_site": return L10n.t("Hide Visit site button on pins");
            case "hushpinterest_smaller_save_button": return L10n.t("Smaller Save button on pins");
            case "hushpinterest_save_color_on_red_buttons": return L10n.t("Save color on other red buttons");
            case "hushpinterest_hide_pin_menu_collage": return L10n.t("Hide collage menu items");
            case "hushpinterest_hide_pin_menu_visual_search": return L10n.t("Hide Search image menu item");
            case "hushpinterest_hide_pin_menu_pin_boost": return L10n.t("Hide Promote pin menu item");
            case "hushpinterest_hide_pin_menu_rows": return L10n.t("Hide pin menu rows");
            case "hushpinterest_hide_comments": return L10n.t("Hide comments");
            case "hushpinterest_hide_suggested_replies": return L10n.t("Hide suggested replies");
            case "hushpinterest_hide_comment_previews": return L10n.t("Hide comment previews");
            case "hushpinterest_hide_topic_suggestions": return L10n.t("Hide topic suggestions");
            case "hushpinterest_hide_inbox_updates": return L10n.t("Hide Inbox updates");
            case "hushpinterest_quiet_email_reminder": return L10n.t("Quiet email reminders");
            case "hushpinterest_hide_survey_prompts": return L10n.t("Hide survey prompts");
            case "hushpinterest_hide_popup_banners": return L10n.t("Hide pop-up banners");
            case "hushpinterest_hide_offline_banner": return L10n.t("Hide offline banner");
            case "hushpinterest_hide_tips": return L10n.t("Hide tips and tooltips");
            case "hushpinterest_hide_save_button_hint": return L10n.t("Hide Save button hint");
            case "hushpinterest_hide_related_pins": return L10n.t("Hide related pins");
            case "hushpinterest_hide_creator_name": return L10n.t("Hide creator name on pins");
            case "hushpinterest_hide_pin_creator": return L10n.t("Hide pin author");
            case "hushpinterest_hide_pin_description": return L10n.t("Hide pin title and description");
            case "hushpinterest_hide_grid_titles": return L10n.t("Hide titles under grid pins");
            case "hushpinterest_hide_grid_menu_button": return L10n.t("Hide the menu button under grid pins");
            case "hushpinterest_show_image_size": return L10n.t("Show image size");
            case "hushpinterest_swipe_to_close_pins": return L10n.t("Swipe down to close pins");
            case "hushpinterest_pin_page_arrows": return L10n.t("Arrows on pin pages");
            case "hushpinterest_plain_pin_page_arrows": return L10n.t("Plain arrows");
            case "hushpinterest_volume_keys_change_pins": return L10n.t("Volume buttons change pins");
            case "hushpinterest_load_pins_ahead": return L10n.t("Load pins ahead");
            case "hushpinterest_swipe_between_pins": return L10n.t("Swipe between pins");
            case "hushpinterest_pin_page_full_screen": return L10n.t("Full screen button on pin pages");
            case "hushpinterest_full_size_profile_photos": return L10n.t("Full-size profile photos");
            case "hushpinterest_best_video_quality": return L10n.t("Best video quality");
            case "hushpinterest_hide_highlight_ring": return L10n.t("Hide blue highlight ring");
            case "hushpinterest_hide_visual_search_thumbnails": return L10n.t("Hide visual search thumbnails");
            case "hushpinterest_fold_related_pins": return L10n.t("Fold related pins");
            case "hushpinterest_let_screen_sleep": return L10n.t("Let the screen sleep");
            case "hushpinterest_custom_save_sound": return L10n.t("Custom save sound");
            case "hushpinterest_silent_save_taps": return L10n.t("No tap sound when saving");
            case "hushpinterest_custom_splash_logo": return L10n.t("Custom splash logo");
            case "hushpinterest_hide_holiday_animation": return L10n.t("Hide holiday animation");
            case "hushpinterest_custom_font": return L10n.t("Custom font");
            case "hushpinterest_hide_board_tab_button": return L10n.t("Hide See board on board tabs");
            case "hushpinterest_hide_board_tab_subtitle": return L10n.t("Hide More ideas for on board tabs");
            case "hushpinterest_board_tab_covers_on": return L10n.t("Choose board tab covers");
            case "hushpinterest_hide_save_toasts": return L10n.t("Hide save toasts");
            case "hushpinterest_hide_download_toasts": return L10n.t("Hide download toasts");
            case "hushpinterest_original_images": return L10n.t("Original-quality images");
            case "hushpinterest_show_posted_date": return L10n.t("Show posted date");
            case "hushpinterest_hide_suggested_boards": return L10n.t("Hide suggested boards");
            case "hushpinterest_expand_board_list": return L10n.t("Expand board list");
            case "hushpinterest_save_right_away": return L10n.t("Save right away");
            case "hushpinterest_board_search": return L10n.t("Board search box");
            case "hushpinterest_board_order_when_saving": return L10n.t("Board order when saving");
            case "hushpinterest_always_ask_for_board": return L10n.t("Always ask for a board");
            case "hushpinterest_no_pin_video_autoplay": return L10n.t("Don't autoplay pin videos");
            case "hushpinterest_start_pin_videos_muted": return L10n.t("Start pin videos muted");
            case "hushpinterest_pinch_to_zoom_only": return L10n.t("Pinch to zoom only");
            case "hushpinterest_disable_update_nag": return L10n.t("Disable update nag");
            case "hushpinterest_fix_push_notifications": return L10n.t("Fix push notifications");
            default: throw new IllegalArgumentException("Unlisted backup switch");
        }
    }

    /**
     * Whether this build does anything with [setting]. A patch whose hooks aren't told apart, such as
     * Custom font, is there as soon as the build carries it, and so is Custom splash logo, whose one
     * told-apart hook belongs to the holiday switch alone.
     */
    private static boolean available(BooleanSetting setting) {
        if (setting == Settings.HIDE_HOLIDAY_ANIMATION) {
            return PatchFamily.CUSTOM_SPLASH_LOGO.inBuild() && PatchFamily.Capability.HOLIDAY_LAUNCH.installed();
        }
        for (PatchFamily family : PatchFamily.values()) {
            if (family.switches.contains(setting)) {
                return family.inBuild() && (setting == Settings.CUSTOM_SPLASH_LOGO
                        || family.expectedCapabilities().isEmpty() || !family.installedCapabilities().isEmpty());
            }
        }
        return false;
    }

    /** The existing import review; no second confirmation follows it. */
    static void showPreview(HushPinterestPreferenceFragment page) {
        if (page.importPreview != null) return;
        SettingsBackup.Snapshot snapshot = SettingsBackup.Snapshot.fromBundle(page.pendingImport);
        Activity activity = page.getActivity();
        if (snapshot == null || activity == null) {
            page.pendingImport = null;
            return;
        }
        boolean unchanged = snapshot.changes().isEmpty();
        AlertDialog.Builder builder = new AlertDialog.Builder(HushPinterestPreferenceFragment.themed(activity))
                .setTitle(L10n.t("Import settings"))
                .setMessage(previewMessage(snapshot))
                .setOnCancelListener(dialog -> answered(page));
        if (unchanged) {
            builder.setPositiveButton(L10n.t("Close"), (dialog, which) -> answered(page));
        } else {
            builder.setPositiveButton(L10n.t("Import"), (dialog, which) -> {
                Bundle chosen = page.pendingImport;
                answered(page);
                apply(page, chosen);
            });
            builder.setNegativeButton(L10n.t("Cancel"), (dialog, which) -> answered(page));
        }
        page.importPreview = builder.create();
        page.importPreview.create();
        framePreview(page.importPreview);
        ScreenColors.dialog(page.importPreview);
        page.importPreview.show();
    }

    /** Keeps the native message and its scroll behavior, with the changes on one framed card. */
    private static void framePreview(AlertDialog dialog) {
        TextView message = dialog.findViewById(android.R.id.message);
        if (message == null) return;
        Context context = dialog.getContext();
        GradientDrawable surface = new GradientDrawable();
        surface.setColor(ScreenColors.DEFAULT.card);
        surface.setStroke(dp(context, 1), ScreenColors.DEFAULT.outline);
        surface.setCornerRadius(dp(context, ScreenColors.RADIUS_DP));
        message.setBackground(surface);
        int padding = dp(context, ScreenColors.CONTENT_DP);
        message.setPaddingRelative(padding, padding, padding, padding);
        message.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        message.setSingleLine(false);
        message.setMaxLines(Integer.MAX_VALUE);
        message.setEllipsize(null);
        message.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);
        message.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        message.setLineSpacing(dp(context, 2), 1);
        SpannableString text = new SpannableString(message.getText());
        int headingEnd = text.toString().indexOf("\n\n");
        if (headingEnd < 0) headingEnd = text.length();
        text.setSpan(new ForegroundColorSpan(ScreenColors.DEFAULT.heading), 0, headingEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        text.setSpan(new TypefaceSpan("sans-serif-medium"), 0, headingEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        text.setSpan(new RelativeSizeSpan(16f / 14f), 0, headingEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        message.setText(text);
        if (message.getParent() instanceof View) {
            View body = (View) message.getParent();
            int side = dp(context, ScreenColors.SIDE_DP);
            body.setPaddingRelative(side, dp(context, 8), side, dp(context, 8));
        }
        ViewGroup.LayoutParams size = message.getLayoutParams();
        size.width = ViewGroup.LayoutParams.MATCH_PARENT;
        if (size instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams margins = (ViewGroup.MarginLayoutParams) size;
            margins.setMarginStart(0);
            margins.setMarginEnd(0);
        }
        message.setLayoutParams(size);
    }

    private static int dp(Context context, int value) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                context.getResources().getDisplayMetrics()));
    }

    private static void answered(HushPinterestPreferenceFragment page) {
        page.pendingImport = null;
        page.importPreview = null;
    }

    private static void apply(HushPinterestPreferenceFragment page, @Nullable Bundle chosen) {
        SettingsBackup.Snapshot snapshot = SettingsBackup.Snapshot.fromBundle(chosen);
        if (snapshot == null) return;
        Run run = start(IMPORT, L10n.t("Importing settings"));
        if (run == null) return;
        // The page shows what the store now holds rather than reading its own switches back into it.
        AbstractPreferenceFragment.settingImportInProgress = true;
        boolean accepted = false;
        try {
            accepted = Utils.runOnBackgroundThread(() -> {
                try {
                    int changed = SettingsBackup.apply(snapshot);
                    Utils.showToastLong(importedMessage(changed));
                } catch (SettingsBackup.ApplyFailed failure) {
                    Logger.printInfo(() -> "Settings import failed: " + failure.getMessage()
                            + (failure.rolledBack ? ", rolled back" : ", not rolled back"));
                    Utils.showToastLong(failure.rolledBack
                            ? L10n.t("Couldn't import the settings. Nothing was changed.")
                            : L10n.t("Couldn't import or put back your old switches. Check them here."));
                } finally {
                    Utils.runOnMainThread(() -> {
                        AbstractPreferenceFragment.settingImportInProgress = false;
                        finish(run);
                        HushPinterestPreferenceFragment current = latestPage.get();
                        if (current != null && current.isAdded()) current.refreshSwitches();
                    });
                }
            });
        } catch (RuntimeException error) {
            Logger.printInfo(() -> "Settings import didn't start: " + error.getClass().getSimpleName());
        } finally {
            // This path has no wait that runs out, so nothing else would give the rows back.
            if (!accepted) {
                AbstractPreferenceFragment.settingImportInProgress = false;
                notStarted(run);
            }
        }
    }

    /** What the toast after an import says: how many switches changed. */
    static String importedMessage(int switches) {
        return switches == 0 ? L10n.t("Settings imported.") : L10n.quantity(switches,
                "Settings imported. %1$d switch changed.", "Settings imported. %1$d switches changed.", switches);
    }

    /** Restoring an import is an immediate row action with the same atomic write/recovery path. */
    private static void undo() {
        Run run = start(UNDO, L10n.t("Undoing import"));
        if (run == null) return;
        AbstractPreferenceFragment.settingImportInProgress = true;
        boolean accepted = false;
        try {
            accepted = Utils.runOnBackgroundThread(() -> {
                try {
                    switch (SettingsBackup.undo()) {
                        case UNDONE: Utils.showToastLong(L10n.t("Import undone. Your earlier settings are back.")); break;
                        case EXPIRED: Utils.showToastLong(L10n.t("Undo ended because a saved setting changed.")); break;
                        case NOTHING: Utils.showToastLong(L10n.t("There's no import to undo.")); break;
                    }
                } catch (SettingsBackup.ApplyFailed failure) {
                    Logger.printInfo(() -> "Settings import undo failed: " + failure.getMessage()
                            + (failure.rolledBack ? ", rolled back" : ", not rolled back"));
                    Utils.showToastLong(failure.rolledBack
                            ? L10n.t("Couldn't undo the import. Your imported switches are unchanged.")
                            : L10n.t("Couldn't undo the import or restore it. Check the switches here."));
                } finally {
                    Utils.runOnMainThread(() -> {
                        AbstractPreferenceFragment.settingImportInProgress = false;
                        finish(run);
                        HushPinterestPreferenceFragment current = latestPage.get();
                        if (current != null && current.isAdded()) current.refreshSwitches();
                    });
                }
            });
        } catch (RuntimeException error) {
            Logger.printInfo(() -> "Settings import undo didn't start: " + error.getClass().getSimpleName());
        } finally {
            if (!accepted) {
                AbstractPreferenceFragment.settingImportInProgress = false;
                notStarted(run);
            }
        }
    }

    @Nullable
    private static Context appContext(HushPinterestPreferenceFragment page) {
        Activity activity = page.getActivity();
        return activity != null ? activity.getApplicationContext() : Utils.getContext();
    }

    /** Claims the rows for one run, or says why not. */
    @Nullable
    private static Run start(int action, String line) {
        if (stillStalled()) return null;
        Run run = new Run();
        if (!OWNER.compareAndSet(null, run)) {
            Utils.showToastLong(L10n.t("Couldn't start that. Try again in a moment."));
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
    private static void notStarted(Run run) {
        run.ended = true;
        finish(run);
        Utils.showToastLong(L10n.t("Couldn't start that. Try again in a moment."));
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
    private static void watch(Run run, String message) {
        Utils.runOnMainThreadDelayed(() -> {
            if (!finish(run)) return;
            if (!run.ended) stalled = run;
            run.abandon();
            Logger.printInfo(() -> "Settings file: stopped waiting on the app holding it");
            Utils.showToastLong(message);
        }, timeoutMs);
    }

    /** Says so, and answers true, while a run the screen stopped waiting for still holds a worker. */
    private static boolean stillStalled() {
        Run held = stalled;
        if (held == null || held.ended) return false;
        Utils.showToastLong(L10n.t("The app with the last settings file hasn't answered. Try later."));
        return true;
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
     * Takes the backup rows out of reach while one of them runs and puts the running line on the one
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

    private void showBusy(int action, @Nullable String line) {
        busyLine = rowAction == action ? line : null;
        setEnabled(false);
        if (busyLine != null) setSummary(busyLine);
    }

    /** The line the row shows while nothing is running: what it does. */
    CharSequence restingSummary() {
        return restingSummary;
    }

    private void showResting() {
        busyLine = null;
        if (rowAction != UNDO) {
            setEnabled(true);
            setSummary(restingSummary);
            return;
        }
        SettingsBackup.UndoState state = SettingsBackup.undoState();
        setEnabled(state == SettingsBackup.UndoState.AVAILABLE);
        switch (state) {
            case AVAILABLE:
                setSummary(L10n.t("Restore your settings from before the last import. Changing one of them or restarting "
                        + "Pinterest ends Undo."));
                break;
            case EXPIRED: setSummary(L10n.t("Undo ended because a saved setting changed.")); break;
            case NONE: setSummary(restingSummary); break;
        }
    }

    @Override
    protected void onBindView(View view) {
        super.onBindView(view);
        // A screen reader hears the row as unavailable, and this says why. Older versions read the
        // summary, which shows the same line.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) view.setStateDescription(busyLine);
    }
}
