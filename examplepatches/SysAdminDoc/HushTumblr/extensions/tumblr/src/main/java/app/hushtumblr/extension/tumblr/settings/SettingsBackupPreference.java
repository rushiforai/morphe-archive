/*
 * Forked from https://github.com/SysAdminDoc/HushPinterest at debdac4 (GPL-3.0),
 * modified for HushTumblr (Tumblr), 2026.
 *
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
package app.hushtumblr.extension.tumblr.settings;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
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
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicReference;

import app.hushtumblr.extension.shared.L10n;
import app.hushtumblr.extension.shared.Logger;
import app.hushtumblr.extension.shared.Utils;
import app.hushtumblr.extension.shared.settings.BooleanSetting;
import app.hushtumblr.extension.shared.settings.Setting;
import app.hushtumblr.extension.shared.settings.StringSetting;
import app.hushtumblr.extension.shared.settings.preference.AbstractPreferenceFragment;
import app.hushtumblr.extension.shared.settings.preference.ImmediateAction;
import app.hushtumblr.extension.shared.settings.preference.LogBufferManager;
import app.hushtumblr.extension.tumblr.timeline.PostRules;
import app.hushtumblr.extension.tumblr.ui.BottomBarTabs;

/**
 * Export settings, Import settings and Undo import.
 *
 * <p>Export and Import open Android's file picker from the settings page. The picker is an activity of its
 * own, so Android may rebuild Tumblr's activity behind it, and the settings dialog and its page
 * with it. The result still reaches the page: Android hands it to the fragment the request came
 * from by the name the framework gave it, and a rebuilt page is given the same one. So nothing
 * about a request is kept on the page. Its code says which it was, and the file's address comes
 * with the result.
 *
 * <p>An import reads the file first and shows each saved-setting change by name. Nothing is written
 * until the person says so, and then everything is written in one commit. The preview is kept in
 * the page's saved state, so a rotation or a trip away from Tumblr brings it back.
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
    private static final class Run {
        final int action;
        Run(int action) { this.action = action; }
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
    private static WeakReference<HushTumblrPreferenceFragment> latestPage = new WeakReference<>(null);

    /** An accepted edit can finish after its original page has been replaced. */
    static void refreshCurrentPage() {
        Utils.runOnMainThreadNowOrLater(() -> {
            if (OWNER.get() == null) setRowsBusy(0, null);
            if (HushTumblrPreferenceFragment.hasPendingEdits()) return;
            HushTumblrPreferenceFragment current = latestPage.get();
            if (current != null && current.isAdded()) current.refreshSwitches();
        });
    }

    @Nullable private static SharedPreferences observedStore;
    private static final SharedPreferences.OnSharedPreferenceChangeListener undoListener = (store, key) -> {
        if (key != null && !SettingsBackup.carries(key)) return;
        Utils.runOnMainThread(() -> {
            // Review successful saved revisions after the write and any rollback finish.
            if (OWNER.get() == null) HushTumblrPreferenceFragment.scheduleSavedChangeRefresh();
        });
    };

    private final int rowAction;
    final SettingsFeedback feedback = new SettingsFeedback(this::notifyChanged);
    private final CharSequence restingSummary;
    /** The line this row shows while it's the one running, else null. */
    @Nullable
    private String busyLine;

    SettingsBackupPreference(HushTumblrPreferenceFragment page, Context context, int action,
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
            if (OWNER.get() == null && !stillStalled(action)) {
                if (action == UNDO) undo();
                else if (action == IMPORT && page.pendingImport != null) showPreview(page);
                else pickFile(page, action);
            }
            return true;
        });
        latestPage = new WeakReference<>(page);
        if (unseenResult != null && unseenAction == action) {
            feedback.show(unseenResult);
            unseenResult = null;
        }
        ROWS.removeIf(ref -> ref.get() == null);
        ROWS.add(new WeakReference<>(this));
        observeUndo();
        int running = runningAction;
        if (running != 0) showBusy(running, runningLine);
        else showResting();
    }

    @Override public boolean actsOnTap() { return rowAction == UNDO; }

    /** Which of {@link #EXPORT}, {@link #IMPORT} and {@link #UNDO} this row runs. */
    int action() { return rowAction; }

    /** The row's own line, shown while nothing is running or waiting to be undone. */
    CharSequence restingSummary() { return restingSummary; }

    private static void observeUndo() {
        if (Setting.preferences == null || Setting.preferences.preferences == null) return;
        SharedPreferences current = Setting.preferences.preferences;
        if (observedStore == current) return;
        if (observedStore != null) observedStore.unregisterOnSharedPreferenceChangeListener(undoListener);
        observedStore = current;
        current.registerOnSharedPreferenceChangeListener(undoListener);
    }

    /**
     * A readable, sortable name for the file, with the HushTumblr and Tumblr versions that wrote it
     * and a UTC stamp like the diagnostic report's.
     */
    static String suggestedExportName() {
        return exportName(Utils.getPatchesReleaseVersion(), Utils.getAppVersionName(), LogBufferManager.fileTimestamp());
    }

    static String exportName(@Nullable String hushTumblr, @Nullable String tumblr, String stamp) {
        StringBuilder name = new StringBuilder("hushtumblr-settings-");
        String hush = namePart(hushTumblr);
        if (!hush.isEmpty()) name.append(hush).append('-');
        String host = namePart(tumblr);
        if (!host.isEmpty()) name.append("tumblr-").append(host).append('-');
        return name.append(stamp).append(".json").toString();
    }

    /** [version] in ASCII letters, digits and dots, the rest as underscores, so every file app keeps the name as given. */
    private static String namePart(@Nullable String version) {
        if (version == null) return "";
        StringBuilder part = new StringBuilder(version.length());
        for (int i = 0; i < version.length(); i++) {
            char c = version.charAt(i);
            boolean plain = (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9') || c == '.';
            part.append(plain ? c : '_');
        }
        return part.toString();
    }

    private static void pickFile(HushTumblrPreferenceFragment page, int action) {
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
            result(action, L10n.t("This phone has no file picker, so there's no way to choose a file here."));
        } catch (RuntimeException error) {
            Logger.printInfo(() -> "Could not open the file picker: " + error.getClass().getSimpleName());
            result(action, L10n.t("Couldn't open the file picker. Try again."));
        }
    }

    /**
     * A picker's answer, from the page's onActivityResult.
     *
     * @return whether the request was one of these rows'.
     */
    static boolean onResult(HushTumblrPreferenceFragment page, int request, int result, @Nullable Intent data) {
        if (request != EXPORT && request != IMPORT) return false;
        Uri uri = result == Activity.RESULT_OK && data != null ? data.getData() : null;
        if (uri == null) return true; // Cancelled: nothing to do and nothing to say.
        if (request == EXPORT) export(page, uri);
        else readForPreview(page, uri);
        return true;
    }

    private static void export(HushTumblrPreferenceFragment page, Uri uri) {
        Context context = appContext(page);
        if (context == null) {
            result(EXPORT, L10n.t("Couldn't save the settings file. Try again."));
            return;
        }
        Run run = start(EXPORT, L10n.t("Saving the settings file"));
        if (run == null) return;
        boolean accepted = Utils.runOnBackgroundThread(() -> {
            String said = null;
            try {
                said = write(context.getContentResolver(), uri, SettingsBackup.create().getBytes(StandardCharsets.UTF_8), run);
            } catch (SettingsBackup.Rejected refused) {
                said = refused.reason == SettingsBackup.Reason.SIZE
                        ? L10n.t("Your saved lists are too large for a settings backup. Shorten them before exporting. The existing file wasn't changed.")
                        : L10n.t("Couldn't save the settings file. Try again.");
            } catch (Exception error) {
                Logger.printInfo(() -> "Settings export failed: " + error.getClass().getSimpleName());
                said = L10n.t("Couldn't save the settings file. Try again.");
            } finally {
                String result = said;
                ended(run, result == null ? null : () -> result(EXPORT, result));
            }
        });
        if (!accepted) notStarted(run);
        else watch(run, L10n.t("The app holding the settings file is taking too long, so HushTumblr stopped waiting. "
                + "That app may still finish saving it, so check the file before you rely on it."));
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
                return L10n.t("Settings exported. The app holding the file wouldn't let HushTumblr read it back, "
                        + "so it wasn't checked.");
            }
            back = null;
        }
        if (new String(bytes, StandardCharsets.UTF_8).equals(back)) return L10n.t("Settings exported.");
        Logger.printInfo(() -> "Settings export read back differently");
        return L10n.t("The settings file was saved, but it doesn't read back as what was written. "
                + "Save it again as a new file.");
    }

    private static void readForPreview(HushTumblrPreferenceFragment page, Uri uri) {
        Context context = appContext(page);
        if (context == null) {
            result(IMPORT, L10n.t("Couldn't open that file. Nothing was changed."));
            return;
        }
        Run run = start(IMPORT, L10n.t("Reading the settings file"));
        if (run == null) return;
        boolean accepted = Utils.runOnBackgroundThread(() -> {
            Runnable result = null;
            try {
                SettingsBackup.Snapshot snapshot = SettingsBackup.parse(read(context.getContentResolver(), uri, run));
                for (StringSetting skipped : snapshot.skipped) {
                    // The key only: the value is the person's own text.
                    Logger.printInfo(() -> "Settings file: a value left out for " + skipped.key);
                }
                result = () -> offer(snapshot);
            } catch (SettingsBackup.Rejected refused) {
                Logger.printInfo(() -> "Settings file refused: " + refused.reason);
                String said = refusal(refused.reason);
                result = () -> result(IMPORT, said);
            } finally {
                ended(run, result);
            }
        });
        if (!accepted) notStarted(run);
        else watch(run, L10n.t("The app holding that file is taking too long, so HushTumblr stopped waiting. "
                + "Nothing was changed."));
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
                return L10n.t("That file is too large to be a settings file. Nothing was changed.");
            case ENCODING:
                return L10n.t("That file isn't readable text, so it may have been damaged on the way. Nothing was changed.");
            case DAMAGED:
                return L10n.t("That settings file is damaged or only partly downloaded. Nothing was changed.");
            case DUPLICATE:
                return L10n.t("That file lists a setting twice, so there's no telling which value to use. Nothing was changed.");
            case FORMAT:
                return L10n.t("That isn't a HushTumblr settings file. Nothing was changed.");
            case SCHEMA:
                return L10n.t("That settings file was written by a newer HushTumblr than this one. Nothing was changed.");
            case VALUE:
                return L10n.t("That settings file holds a value HushTumblr can't read. Nothing was changed.");
            default:
                return L10n.t("Couldn't open that file. Nothing was changed.");
        }
    }

    /** Hands a read file to the page on screen, which shows the preview now or when it resumes. */
    private static void offer(SettingsBackup.Snapshot snapshot) {
        HushTumblrPreferenceFragment page = latestPage.get();
        if (page == null || !page.isAdded()) {
            // The settings screen was closed while the file was read.
            Logger.printInfo(() -> "Settings file read with no settings page left to preview it on");
            return;
        }
        page.pendingImport = snapshot.toBundle();
        page.importRetained = false;
        if (page.isResumed()) showPreview(page);
    }

    /**
     * Called when the page resumes: a preview waiting on an answer is shown again. A file kept
     * after its import failed waits for an Import tap, under the row that says what happened.
     */
    static void onPageResumed(HushTumblrPreferenceFragment page) {
        if (page.pendingImport != null && !page.importRetained) showPreview(page);
    }

    /**
     * Takes the preview off the screen without answering it, when the page's view goes. A page
     * rebuilt from the saved state shows it again.
     */
    static void closePreview(HushTumblrPreferenceFragment page) {
        AlertDialog shown = page.importPreview;
        page.importPreview = null;
        if (shown == null) return;
        shown.setOnCancelListener(null);
        shown.dismiss();
    }

    /**
     * Named saved-value changes, including switches whose patch isn't installed in this build, then
     * the text settings the file changes and any whose value is left out.
     */
    static String previewMessage(SettingsBackup.Snapshot snapshot) {
        synchronized (Setting.class) {
            Map<Setting<?>, Object> changes = snapshot.changes();
            int changed = changes.size();
            StringBuilder message = new StringBuilder(changes.isEmpty()
                    ? L10n.t("Your settings already match that file, so nothing will change.")
                    : L10n.quantity(changed, "%1$d setting will change.", "%1$d settings will change.", changed));
            for (Map.Entry<Setting<?>, Object> entry : changes.entrySet()) {
                if (entry.getKey() instanceof StringSetting) {
                    StringSetting text = (StringSetting) entry.getKey();
                    paragraph(message, L10n.f("%1$s (%2$s to %3$s)", textName(text),
                            textShown(text, text.persistedValue()), textShown(text, (String) entry.getValue())));
                    continue;
                }
                BooleanSetting setting = (BooleanSetting) entry.getKey();
                paragraph(message, L10n.f("%1$s (%2$s to %3$s)", switchName(setting),
                        switchValue(setting.persistedValue()), switchValue((Boolean) entry.getValue())));
                if (!available(setting)) {
                    message.append('\n').append(L10n.t("Your choice is saved, but this build doesn't include the "
                        + "patch for it."));
                }
            }
            for (StringSetting text : snapshot.skipped) {
                paragraph(message, L10n.f("%1$s: the value in that file can't be used, so it'll be left out.",
                        textName(text)));
            }
            if (snapshot.unknown > 0) {
                paragraph(message, L10n.quantity(snapshot.unknown,
                        "%1$d item in that file isn't a setting this version of HushTumblr knows, so it'll be left out.",
                        "%1$d items in that file aren't settings this version of HushTumblr knows, so they'll be left out.",
                        snapshot.unknown));
            }
            return message.toString();
        }
    }

    /** Adds [text] to [message] as a paragraph of its own. */
    private static void paragraph(StringBuilder message, String text) {
        if (message.length() > 0) message.append("\n\n");
        message.append(text);
    }

    /** A text setting's name, as its row on the settings screen gives it. */
    static String textName(StringSetting setting) {
        if (setting == TextSettings.ALLOWED_WORDS) return L10n.t("Allowed words");
        if (setting == TextSettings.REBLOG_ALLOWED_BLOGS) return L10n.t("Always show reblogs from these blogs");
        if (setting == TextSettings.TAG_SETS) return L10n.t("Your tag sets");
        if (setting == TextSettings.READER_NAME) return L10n.t("Your name for Y/N");
        if (setting == TextSettings.LONG_POST_SIZE) return L10n.t("Collapsed post length");
        if (setting == TextSettings.START_TAB_CHOICE) return L10n.t("Start tab");
        if (setting == TextSettings.TEXT_SIZE_PERCENT) return L10n.t("Text size percentage");
        return setting == TextSettings.TAB_ORDER ? L10n.t("Tab order") : L10n.t("Words to hide");
    }

    /**
     * What [value] of [setting] reads as in the preview: the words, the tabs in the bar's order, or
     * about how much of a long post stays.
     */
    static String textShown(StringSetting setting, String value) {
        if (setting == TextSettings.LONG_POST_SIZE) return HushTumblrPreferenceFragment.longPostSizeShown(value);
        if (setting == TextSettings.TEXT_SIZE_PERCENT) return HushTumblrPreferenceFragment.textSizeShown(value);
        if (setting == TextSettings.START_TAB_CHOICE) return HushTumblrPreferenceFragment.startTabShown(value);
        if (setting == TextSettings.TAB_ORDER) {
            if (BottomBarTabs.parse(value).isEmpty()) return L10n.t("Tumblr's order");
            return HushTumblrPreferenceFragment.tabsShown(value);
        }
        if (setting == TextSettings.REBLOG_ALLOWED_BLOGS) {
            List<String> blogs = PostRules.blogList(value);
            return blogs.isEmpty() ? L10n.t("None") : HushTumblrPreferenceFragment.wordsShown(blogs);
        }
        if (setting == TextSettings.TAG_SETS) {
            List<String> names = TagSets.names(value);
            return names.isEmpty() ? L10n.t("None") : HushTumblrPreferenceFragment.wordsShown(names);
        }
        if (setting == TextSettings.READER_NAME) return value.trim().isEmpty() ? L10n.t("None") : L10n.isolate(value.trim());
        List<String> words = PostRules.wordList(value);
        return words.isEmpty() ? L10n.t("None") : HushTumblrPreferenceFragment.wordsShown(words);
    }

    private static String switchValue(boolean value) {
        return value ? L10n.t("On") : L10n.t("Off");
    }

    static String switchName(BooleanSetting setting) {
        switch (setting.key) {
            case "hushtumblr_hide_ads": return L10n.t("Hide ads");
            case "hushtumblr_hide_ad_id": return L10n.t("Hide advertising ID");
            case "hushtumblr_sanitize_sharing_links": return L10n.t("Sanitize sharing links");
            case "hushtumblr_strip_photo_location": return L10n.t("Strip photo location");
            case "hushtumblr_disable_analytics": return L10n.t("Disable analytics");
            case "hushtumblr_hide_ad_free_banner": return L10n.t("Hide the ad-free banner");
            case "hushtumblr_hide_tumblr_tv": return L10n.t("Hide Tumblr TV");
            case "hushtumblr_hide_communities_tab": return L10n.t("Hide the Communities tab");
            case "hushtumblr_hide_blaze_prompts": return L10n.t("Hide Blaze prompts");
            case "hushtumblr_skip_review_prompts": return L10n.t("Skip review prompts");
            case "hushtumblr_hide_blog_notification_reminders": return L10n.t("Hide blog notification reminders");
            case "hushtumblr_hide_gift_message_popups": return L10n.t("Hide gift purchase popups");
            case "hushtumblr_line_between_posts": return L10n.t("Line between posts");
            case "hushtumblr_pause_animated_avatars": return L10n.t("Pause animated avatars");
            case "hushtumblr_square_avatars": return L10n.t("Square avatars");
            case "hushtumblr_hide_name_badges": return L10n.t("Hide badges beside names");
            case "hushtumblr_app_font": return L10n.t("App font");
            case "hushtumblr_turn_off_screenshot_sharing": return L10n.t("Turn off screenshot sharing");
            case "hushtumblr_disable_update_prompts": return L10n.t("Disable update prompts");
            case "hushtumblr_hide_suggested_blogs": return L10n.t("Hide suggested blogs");
            case "hushtumblr_hide_suggested_communities": return L10n.t("Hide suggested communities");
            case "hushtumblr_hide_community_posts": return L10n.t("Hide community posts");
            case "hushtumblr_hide_unjoined_community_posts": return L10n.t("Hide posts from communities you haven't joined");
            case "hushtumblr_hide_suggested_tags": return L10n.t("Hide suggested tags");
            case "hushtumblr_hide_followed_tags_row": return L10n.t("Hide the followed tags row");
            case "hushtumblr_hide_watch_it_rows": return L10n.t("Hide Watch it rows");
            case "hushtumblr_hide_more_posts_like_this": return L10n.t("Hide More posts like this");
            case "hushtumblr_text_size": return L10n.t("Text size");
            case "hushtumblr_more_images_per_post": return L10n.t("More images per post");
            case "hushtumblr_fix_hard_to_read_text": return L10n.t("Fix hard-to-read text");
            case "hushtumblr_plain_post_text": return L10n.t("Plain post text");
            case "hushtumblr_fill_reader_name": return L10n.t("Fill in Y/N");
            case "hushtumblr_dark_search_bar": return L10n.t("Dark search bar");
            case "hushtumblr_hide_search_bar_label": return L10n.t("Hide the Search Tumblr label");
            case "hushtumblr_dark_blog_follow_button": return L10n.t("Dark Follow button on blogs");
            case "hushtumblr_hide_featured_posts": return L10n.t("Hide Featured posts");
            case "hushtumblr_hide_hashtags": return L10n.t("Hide hashtags");
            case "hushtumblr_hide_follow_button": return L10n.t("Hide the Follow button");
            case "hushtumblr_hide_join_buttons": return L10n.t("Hide Join buttons");
            case "hushtumblr_tag_blog_search": return L10n.t("Tags open the blog's tag search");
            case "hushtumblr_hide_tumblrmart": return L10n.t("Hide the diamond and TumblrMart");
            case "hushtumblr_hide_note_counts": return L10n.t("Hide note counts");
            case "hushtumblr_one_notes_count": return L10n.t("One notes count");
            case "hushtumblr_hide_like_button": return L10n.t("Hide the like button");
            case "hushtumblr_hide_reblog_button": return L10n.t("Hide the reblog button");
            case "hushtumblr_hide_comment_button": return L10n.t("Hide the comment button");
            case "hushtumblr_hide_share_button": return L10n.t("Hide the share button");
            case "hushtumblr_hide_save_button": return L10n.t("Hide the Save button");
            case "hushtumblr_footer_buttons_right": return L10n.t("Footer buttons on the right");
            case "hushtumblr_hide_dashboard_count": return L10n.t("Hide the Dashboard count");
            case "hushtumblr_hide_communities_count": return L10n.t("Hide the Communities count");
            case "hushtumblr_hide_notifications_count": return L10n.t("Hide the Notifications count");
            case "hushtumblr_hide_reblogs": return L10n.t("Hide reblogs");
            case "hushtumblr_keep_tagged_reblogs": return L10n.t("Keep tagged reblogs");
            case "hushtumblr_keep_blaze_posts": return L10n.t("Keep Blaze posts");
            case "hushtumblr_keep_reblogs_with_content": return L10n.t("Keep reblogs with added content");
            case "hushtumblr_keep_community_reblogs": return L10n.t("Keep reblogs in communities");
            case "hushtumblr_hide_own_reblogs": return L10n.t("Hide your own reblogs");
            case "hushtumblr_hide_own_posts": return L10n.t("Hide your own posts");
            case "hushtumblr_hide_reblogs_of_yours": return L10n.t("Hide reblogs of your posts");
            case "hushtumblr_hide_repeated_reblogs": return L10n.t("Hide repeated reblogs");
            case "hushtumblr_hide_repeats_with_comments": return L10n.t("Hide repeats with comments too");
            case "hushtumblr_dim_seen_posts": return L10n.t("Dim seen posts");
            case "hushtumblr_hide_seen_posts": return L10n.t("Hide seen posts instead");
            case "hushtumblr_mark_reblogged_posts": return L10n.t("Mark posts you already reblogged");
            case "hushtumblr_hide_reblogged_posts": return L10n.t("Hide posts you already reblogged");
            case "hushtumblr_hide_liked_posts": return L10n.t("Hide liked posts");
            case "hushtumblr_hide_followed_in_for_you": return L10n.t("Hide followed blogs in For you");
            case "hushtumblr_hide_notification_likes": return L10n.t("Hide likes");
            case "hushtumblr_hide_notification_reblogs": return L10n.t("Hide reblog notifications");
            case "hushtumblr_hide_notification_replies": return L10n.t("Hide reply notifications");
            case "hushtumblr_hide_notification_follows": return L10n.t("Hide follow notifications");
            case "hushtumblr_hide_notification_mentions": return L10n.t("Hide mention notifications");
            case "hushtumblr_hide_notification_asks": return L10n.t("Hide ask notifications");
            case "hushtumblr_hide_notification_boops": return L10n.t("Hide boop notifications");
            case "hushtumblr_activity_from_mutuals": return L10n.t("Activity only from mutuals");
            case "hushtumblr_hide_muted_activity": return L10n.t("Hide activity on muted posts");
            case "hushtumblr_words_current_text": return L10n.t("Match current post text");
            case "hushtumblr_words_reblog_trail": return L10n.t("Match reblog trail text");
            case "hushtumblr_words_tags": return L10n.t("Match current post tags");
            case "hushtumblr_words_summary": return L10n.t("Match post summaries");
            case "hushtumblr_tag_press_to_hide": return L10n.t("Touch and hold a tag to hide it");
            case "hushtumblr_show_post_timestamps": return L10n.t("Show post timestamps");
            case "hushtumblr_show_image_descriptions": return L10n.t("Visible image descriptions");
            case "hushtumblr_share_video_links": return L10n.t("Share video links");
            case "hushtumblr_save_all_photos": return L10n.t("Download all photos");
            case "hushtumblr_save_names_by_post": return L10n.t("Name photos after the blog and post");
            case "hushtumblr_quick_tags": return L10n.t("Quick tags");
            case "hushtumblr_tag_the_asker": return L10n.t("Tag the asker");
            case "hushtumblr_fit_full_screen_videos": return L10n.t("Fit full-screen videos");
            case "hushtumblr_full_screen_stays_on_blog": return L10n.t("Full screen stays on the blog");
            case "hushtumblr_tap_to_play_feed_videos": return L10n.t("Tap to play feed videos");
            case "hushtumblr_sharper_images": return L10n.t("Sharper images");
            case "hushtumblr_pause_feed_gifs": return L10n.t("Pause feed GIFs");
            case "hushtumblr_collapse_long_posts": return L10n.t("Collapse long posts");
            case "hushtumblr_long_posts_skip_photos": return L10n.t("Don't count photos");
            case "hushtumblr_unfold_long_text": return L10n.t("Unfold long text");
            case "hushtumblr_select_post_text": return L10n.t("Select post text");
            case "hushtumblr_no_reply_keyboard": return L10n.t("Open replies without the keyboard");
            case "hushtumblr_remember_comment_sort": return L10n.t("Remember the comment sort");
            case "hushtumblr_open_exact_reblog": return L10n.t("Open the exact reblog");
            case "hushtumblr_restore_dashboard_place": return L10n.t("Restore the dashboard position");
            case "hushtumblr_mute_root_posts": return L10n.t("Mute posts locally");
            case "hushtumblr_reveal_allowed_mature_content": return L10n.t("Reveal allowed mature content");
            case "hushtumblr_show_mutual_markers": return L10n.t("Show mutual markers");
            case "hushtumblr_hide_video_posts": return L10n.t("Hide video posts");
            case "hushtumblr_hide_photo_posts": return L10n.t("Hide photo posts");
            case "hushtumblr_hide_text_posts": return L10n.t("Hide text posts");
            case "hushtumblr_hide_asks": return L10n.t("Hide asks");
            case "hushtumblr_text_posts_only_followed": return L10n.t("Text posts only from blogs you follow");
            case "hushtumblr_hide_community_text_posts": return L10n.t("Hide text posts in communities");
            case "hushtumblr_hide_posts_with_words": return L10n.t("Hide posts with these words");
            case "hushtumblr_hide_filtered_posts": return L10n.t("Hide filtered posts");
            case "hushtumblr_filtered_post_tags": return L10n.t("Show tags on filtered posts");
            case "hushtumblr_dark_background": return L10n.t("Dark background color");
            case "hushtumblr_dark_background_wallpaper": return L10n.t("Match my wallpaper");
            case "hushtumblr_hide_blog_header_images": return L10n.t("Hide blog header images");
            case "hushtumblr_hide_explore_tab": return L10n.t("Hide the Explore tab");
            case "hushtumblr_hide_notifications_tab": return L10n.t("Hide the Notifications tab");
            case "hushtumblr_hide_for_you_tab": return L10n.t("Hide the For you tab");
            case "hushtumblr_hide_dashboard_tab_row": return L10n.t("Hide the dashboard tab row");
            case "hushtumblr_hide_launcher_shortcut": return L10n.t("Hide the HushTumblr shortcut");
            case "hushtumblr_hide_people_shortcuts": return L10n.t("Hide people shortcuts");
            case "hushtumblr_hide_menu_drawer": return L10n.t("Hide the side menu");
            case "hushtumblr_reorder_tabs": return L10n.t("Reorder the bottom bar");
            case "hushtumblr_start_tab": return L10n.t("Start on another tab");
            case "hushtumblr_fix_push_notifications": return L10n.t("Fix push notifications");
            default: throw new IllegalArgumentException("Unlisted backup switch");
        }
    }

    private static boolean available(BooleanSetting setting) {
        // The settings entry's own switches, the launcher menu's two, are in every build.
        if (PatchFamily.ENTRY_SWITCHES.contains(setting)) return true;
        for (PatchFamily family : PatchFamily.values()) {
            if (family.switches.contains(setting)) {
                return family.inBuild() && !family.installedCapabilities().isEmpty();
            }
        }
        return false;
    }

    /** The existing import review; no second confirmation follows it. */
    static void showPreview(HushTumblrPreferenceFragment page) {
        if (page.importPreview != null) return;
        SettingsBackup.Snapshot snapshot = SettingsBackup.Snapshot.fromBundle(page.pendingImport);
        Activity activity = page.getActivity();
        if (snapshot == null || activity == null) {
            page.pendingImport = null;
            page.importRetained = false;
            return;
        }
        int changed = snapshot.switchChanges();
        AlertDialog.Builder builder = new AlertDialog.Builder(HushTumblrPreferenceFragment.themed(activity))
                .setTitle(L10n.t("Import settings"))
                .setMessage(previewMessage(snapshot))
                .setOnCancelListener(dialog -> answered(page));
        if (changed == 0) {
            builder.setPositiveButton(L10n.t("OK"), (dialog, which) -> answered(page));
        } else {
            builder.setPositiveButton(L10n.t("Import"), (dialog, which) -> {
                Bundle chosen = page.pendingImport;
                page.importPreview = null;
                // Answered: if it's kept for another try, it waits for a tap from here on.
                page.importRetained = true;
                apply(page, chosen);
            });
            builder.setNegativeButton(L10n.t("Cancel"), (dialog, which) -> answered(page));
            if (page.importRetained) {
                // A file whose import failed comes back here, so a corrected one is a tap away.
                builder.setNeutralButton(L10n.t("Choose another file"), (dialog, which) -> {
                    answered(page);
                    pickFile(page, IMPORT);
                });
            }
        }
        page.importPreview = builder.show();
        // A small file can be read before the list's first layout back from the picker.
        if (page.navigation != null) page.navigation.dialogOpened();
        ScreenColors.dialog(page.importPreview);
    }

    private static void answered(HushTumblrPreferenceFragment page) {
        page.pendingImport = null;
        page.importRetained = false;
        page.importPreview = null;
    }

    private static void apply(HushTumblrPreferenceFragment page, @Nullable Bundle chosen) {
        SettingsBackup.Snapshot snapshot = SettingsBackup.Snapshot.fromBundle(chosen);
        if (snapshot == null) return;
        Run run = start(IMPORT, L10n.t("Importing settings"));
        if (run == null) return;
        // The page shows what the store now holds rather than reading its own switches back into it.
        AbstractPreferenceFragment.settingImportInProgress = true;
        boolean accepted = false;
        try {
            accepted = Utils.runOnBackgroundThread(() -> {
                String message = null;
                // Only a write that failed part way is worth another go with the same file. A
                // refused file would be refused again.
                boolean retry = false;
                try {
                    int changed = SettingsBackup.apply(snapshot);
                    message = importedMessage(changed);
                } catch (SettingsBackup.Rejected refused) {
                    message = refusal(refused.reason);
                } catch (SettingsBackup.ApplyFailed failure) {
                    Logger.printInfo(() -> "Settings import failed: " + failure.getMessage()
                            + (failure.rolledBack ? ", rolled back" : ", not rolled back"));
                    message = failure.rolledBack
                            ? L10n.t("Couldn't import the settings. Nothing was changed.")
                            : L10n.t("Couldn't import the settings, and couldn't put back the ones you had. "
                                    + "Check the settings on this screen.");
                    retry = true;
                } finally {
                    String outcome = message;
                    boolean offerAgain = retry;
                    Utils.runOnMainThread(() -> {
                        if (!finish(run)) return;
                        HushTumblrPreferenceFragment current = latestPage.get();
                        if (current != null && current.isAdded()) {
                            if (offerAgain) {
                                current.pendingImport = chosen;
                                current.importRetained = true;
                            }
                            current.refreshSwitches();
                        }
                        if (outcome != null) result(IMPORT, outcome);
                    });
                }
            });
            if (accepted) {
                page.pendingImport = null;
                page.importRetained = false;
            }
        } catch (RuntimeException error) {
            Logger.printInfo(() -> "Settings import didn't start: " + error.getClass().getSimpleName());
        } finally {
            // This path has no wait that runs out, so nothing else would give the rows back.
            if (!accepted) {
                notStarted(run);
            }
        }
    }

    /** What the retained result after an import says: how many saved settings changed. */
    static String importedMessage(int changed) {
        return afterBulk(changed == 0 ? L10n.t("Settings imported.") : L10n.quantity(changed,
                "Settings imported. %1$d setting changed.", "Settings imported. %1$d settings changed.", changed));
    }

    private static String afterBulk(String message) {
        return AbstractPreferenceFragment.restartPending.isEmpty() ? message
                : message + " " + L10n.t("Restart Tumblr to apply these settings.");
    }

    /** Restoring an import is an immediate row action with the same atomic write/recovery path. */
    private static void undo() {
        Run run = start(UNDO, L10n.t("Undoing import"));
        if (run == null) return;
        AbstractPreferenceFragment.settingImportInProgress = true;
        boolean accepted = false;
        try {
            accepted = Utils.runOnBackgroundThread(() -> {
                String message = null;
                try {
                    switch (SettingsBackup.undo()) {
                        case UNDONE: message = afterBulk(L10n.t("Import undone. Your earlier settings are back.")); break;
                        case EXPIRED: message = L10n.t("Undo ended because a saved setting changed."); break;
                        case NOTHING: message = L10n.t("There's no import to undo."); break;
                    }
                } catch (SettingsBackup.ApplyFailed failure) {
                    Logger.printInfo(() -> "Settings import undo failed: " + failure.getMessage()
                            + (failure.rolledBack ? ", rolled back" : ", not rolled back"));
                    message = failure.rolledBack
                            ? L10n.t("Couldn't undo the import. Your imported settings are unchanged.")
                            : L10n.t("Couldn't undo the import or restore the imported settings. Check the settings on this screen.");
                } finally {
                    String outcome = message;
                    Utils.runOnMainThread(() -> {
                        if (!finish(run)) return;
                        HushTumblrPreferenceFragment current = latestPage.get();
                        if (current != null && current.isAdded()) current.refreshSwitches();
                        if (outcome != null) result(UNDO, outcome);
                    });
                }
            });
        } catch (RuntimeException error) {
            Logger.printInfo(() -> "Settings import undo didn't start: " + error.getClass().getSimpleName());
        } finally {
            if (!accepted) {
                notStarted(run);
            }
        }
    }

    @Nullable
    private static Context appContext(HushTumblrPreferenceFragment page) {
        Activity activity = page.getActivity();
        return activity != null ? activity.getApplicationContext() : Utils.getContext();
    }

    /** Claims the rows for one run, or says why not. */
    @Nullable
    private static Run start(int action, String line) {
        if (stillStalled(action)) return null;
        Run run = new Run(action);
        if (!OWNER.compareAndSet(null, run)) {
            result(action, L10n.t("Couldn't start that. Try again in a moment."));
            return null;
        }
        runningAction = action;
        runningLine = line;
        setRowsBusy(action, line);
        // The last result is about the run before, and this one will say how it went.
        SettingsBackupPreference acting = row(action);
        if (acting != null) acting.feedback.clear();
        if (unseenAction == action) unseenResult = null;
        return run;
    }

    /** Gives the rows back, if [run] still holds them. */
    private static boolean finish(Run run) {
        if (!OWNER.compareAndSet(run, null)) return false;
        if (run.action == IMPORT || run.action == UNDO) AbstractPreferenceFragment.settingImportInProgress = false;
        runningAction = 0;
        runningLine = null;
        setRowsBusy(0, null);
        return true;
    }

    /** The worker queue was full, so nothing ran: the rows come back and the person hears why. */
    private static void notStarted(Run run) {
        run.ended = true;
        finish(run);
        result(run.action, L10n.t("Couldn't start that. Try again in a moment."));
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
            run.cancel.cancel();
            Closeable open = run.open;
            // Closing can wait on the app too, so not on the main thread.
            if (open != null) new Thread(() -> closeQuietly(open), "hushtumblr-settings-file").start();
            Logger.printInfo(() -> "Settings file: stopped waiting on the app holding it");
            result(run.action, message);
        }, timeoutMs);
    }

    /** Says so, and answers true, while a run the screen stopped waiting for still holds a worker. */
    private static boolean stillStalled(int action) {
        Run held = stalled;
        if (held == null || held.ended) return false;
        result(action, L10n.t("The app holding the last settings file still hasn't answered. Try again later."));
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

    /** Whether the row shows a running or waiting line in place of its own summary. */
    boolean isBusy() { return busyLine != null; }

    private void showBusy(int action, @Nullable String line) {
        busyLine = rowAction == action ? line : null;
        setEnabled(false);
        if (busyLine != null) setSummary(busyLine);
    }

    private void showResting() {
        if (HushTumblrPreferenceFragment.hasPendingEdits()) {
            busyLine = L10n.t("Saving changes");
            setEnabled(false);
            setSummary(busyLine);
            return;
        }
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
                setSummary(L10n.t("Restore the settings from before the last import. Editing a setting or restarting Tumblr ends Undo."));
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
        HushTumblrPreferenceFragment.showAllText(view);
        feedback.bind(view);
    }

    /** A result that came while no settings page was open, kept for that action's row on the next one. */
    private static int unseenAction;
    @Nullable
    private static String unseenResult;

    /** The full result stays with its action after busy/resting summaries refresh. */
    private static void result(int action, String message) {
        Utils.runOnMainThreadNowOrLater(() -> {
            SettingsBackupPreference row = row(action);
            if (row != null) {
                if (unseenAction == action) unseenResult = null;
                row.feedback.show(message);
                HushTumblrPreferenceFragment page = latestPage.get();
                // A row on another settings page is built but not drawn. It keeps the result for
                // when its page opens, and a toast says it now.
                if (page != null && !page.inView(keyOf(action))) Utils.showToastLong(message);
                return;
            }
            // Nowhere to put it yet: said now, and shown under the row once the screen is back.
            Utils.showToastLong(message);
            unseenAction = action;
            unseenResult = message;
        });
    }

    static void forgetUnseenResultForTests() { unseenResult = null; }

    /** The row for [action] on the open settings page, or null. */
    @Nullable
    private static SettingsBackupPreference row(int action) {
        HushTumblrPreferenceFragment current = latestPage.get();
        if (current == null || !current.isAdded()) return null;
        Preference row = current.findPreference(keyOf(action));
        return row instanceof SettingsBackupPreference ? (SettingsBackupPreference) row : null;
    }

    /** The key of the row whose file picker answers with [request], or null for another request. */
    @Nullable
    static String rowFor(int request) {
        return request == EXPORT || request == IMPORT ? keyOf(request) : null;
    }

    private static String keyOf(int action) {
        return action == EXPORT ? "action_export_settings"
                : action == IMPORT ? "action_import_settings" : "action_undo_import";
    }
}
