/*
 * Forked from https://github.com/SysAdminDoc/HushPinterest at debdac4 (GPL-3.0),
 * modified for HushTumblr (Tumblr), 2026.
 *
 * Settings look ported from https://github.com/SysAdminDoc/HushGram at ba0a3f1 (GPL-3.0),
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
 * Copyright 2026 Hushfacebook contributors
 * https://github.com/SysAdminDoc/Hushfacebook
 *
 * Built on SysAdminDoc/hushfeed (GPL-3.0).
 */
package app.hushtumblr.extension.tumblr.settings;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.ActivityNotFoundException;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.preference.Preference;
import android.preference.PreferenceCategory;
import android.preference.PreferenceGroup;
import android.preference.PreferenceScreen;
import android.preference.SwitchPreference;
import android.preference.TwoStatePreference;
import android.provider.OpenableColumns;
import android.text.InputType;
import android.text.Layout;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.text.util.Linkify;
import android.util.TypedValue;
import android.view.ContextThemeWrapper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.inputmethod.EditorInfo;
import android.widget.AbsListView;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.io.IOException;
import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.hushtumblr.extension.shared.L10n;
import app.hushtumblr.extension.shared.Logger;
import app.hushtumblr.extension.shared.Utils;
import app.hushtumblr.extension.shared.settings.BaseSettings;
import app.hushtumblr.extension.shared.settings.BooleanSetting;
import app.hushtumblr.extension.shared.settings.HushTumblrPause;
import app.hushtumblr.extension.shared.settings.preference.AbstractPreferenceFragment;
import app.hushtumblr.extension.shared.settings.preference.ClearLogBufferPreference;
import app.hushtumblr.extension.shared.settings.preference.ExportDiagnosticReportPreference;
import app.hushtumblr.extension.shared.settings.preference.ImmediateAction;
import app.hushtumblr.extension.shared.settings.preference.LogBufferManager;
import app.hushtumblr.extension.shared.settings.preference.ReopenSettingsAfterRestart;
import app.hushtumblr.extension.tumblr.rootmute.RootPostMutePreference;
import app.hushtumblr.extension.tumblr.timeline.PostRules;
import app.hushtumblr.extension.tumblr.timeline.RebloggedPosts;
import app.hushtumblr.extension.tumblr.ui.AppFont;
import app.hushtumblr.extension.tumblr.ui.BottomBarTabs;
import app.hushtumblr.extension.tumblr.ui.TextSize;
import app.hushtumblr.extension.shared.settings.Setting;
import app.hushtumblr.extension.shared.settings.StringSetting;
import app.hushtumblr.extension.tumblr.timeline.SeenPosts;

/**
 * The preference list, built in code rather than from an XML resource so the bundle adds no
 * resources to Tumblr. A switch appears only when its patch is in this build
 * ({@link PatchFamily}), but for the settings entry's own ({@link PatchFamily#ENTRY_SWITCHES}),
 * which every build has; a patch that works entirely at patch time gets a line saying so, and what
 * Pause can't reach is listed under the Pause switch. Switches are keyed by their setting, which is
 * how the shared fragment keeps them in sync with stored values. Every word is read from
 * {@link L10n} in the phone's language; the product names and the address stay as they are.
 */
@SuppressWarnings("deprecation")
public final class HushTumblrPreferenceFragment extends AbstractPreferenceFragment
        implements ReleaseCheck.Listener {
    /** The repository as a link, and as a person reads it. ExtensionHostsTest reads the link. */
    static final String SOURCE_URL = "https://github.com/SysAdminDoc/HushTumblr";
    static final String SOURCE_ADDRESS = SOURCE_URL.substring(SOURCE_URL.indexOf("://") + 3);
    /** Where Support HushTumblr goes: the maintainer's Ko-fi page. ExtensionHostsTest reads the link. */
    static final String SUPPORT_URL = "https://ko-fi.com/X8K126YVER";
    /** The key of Support HushTumblr, the settings home page's last row. It stores nothing. */
    static final String SUPPORT = "action_support_hushtumblr";
    /** The English of the row listing what Pause can't reach, and its key in {@link L10n}. */
    static final String STAYS_WHILE_PAUSED = "Stays in while paused";
    /** The Check now row's key. It stores nothing: no setting has this name. */
    static final String CHECK_NOW = "action_check_for_release";
    static final String RELEASE_NOTES = "action_release_notes";
    static final String UPDATE_INSTRUCTIONS = "action_update_instructions";
    static final String RELEASE_NOTES_URL = SOURCE_URL + "/releases";
    static final String UPDATE_INSTRUCTIONS_URL = SOURCE_URL + "#install";
    /** The Supported links row's key. It stores nothing either. */
    static final String SUPPORTED_LINKS = "action_supported_links";
    /** The Words to hide row's key. The list itself is {@link TextSettings#HIDDEN_WORDS}. */
    static final String HIDDEN_WORDS_ROW = "action_hidden_words";
    static final String ALLOWED_WORDS_ROW = "action_allowed_words";
    static final String REBLOG_ALLOWED_BLOGS_ROW = "action_reblog_allowed_blogs";
    static final String TAG_SETS_ROW = "action_tag_sets";
    /** The Your name for Y/N row's key. The name itself is {@link TextSettings#READER_NAME}. */
    static final String READER_NAME_ROW = "action_reader_name";
    static final String TAB_ORDER_ROW = "action_tab_order";
    /** The Collapsed post length row's key. What it picked is {@link TextSettings#LONG_POST_SIZE}. */
    static final String LONG_POST_SIZE_ROW = "action_long_post_size";
    /** The Start tab row's key. What it picked is {@link TextSettings#START_TAB_CHOICE}. */
    static final String START_TAB_ROW = "action_start_tab";
    /** The Clear seen posts row's key. It stores nothing: {@link SeenPosts} keeps the list. */
    static final String CLEAR_SEEN_POSTS = "action_clear_seen_posts";
    /** The Forget reblogged posts row's key. It stores nothing: {@link RebloggedPosts} keeps the list. */
    static final String CLEAR_REBLOGGED_POSTS = "action_clear_reblogged_posts";
    /** The Text size row's key. What it picked is {@link TextSettings#TEXT_SIZE_PERCENT}. */
    static final String TEXT_SIZE_ROW = "action_text_size";
    /** The Choose a font file row's key. What it chose is {@link TextSettings#APP_FONT_FILE}. */
    static final String FONT_FILE_ROW = "action_font_file";
    static final String PHONE_FONT_ROW = "action_phone_font";
    /** The font picker's request. The settings file's actions are 7311..7313 in {@link SettingsBackupPreference}. */
    static final int FONT_FILE = 7314;

    /** The Save folder row's key. What it picked is {@link TextSettings#SAVE_FOLDER}. */
    static final String SAVE_FOLDER_ROW = "action_save_folder";

    /** The folder picker's request, one past {@link #FONT_FILE}. */
    static final int SAVE_FOLDER = 7315;

    /** The Auto-export settings row's key. What it picked is {@link TextSettings#AUTO_EXPORT_FOLDER}. */
    static final String AUTO_EXPORT_ROW = "action_auto_export";

    /** Its folder picker's request, one past {@link #SAVE_FOLDER}. */
    static final int AUTO_EXPORT = 7316;

    /** Thrown by the next initialize() and then cleared: how a test reaches the recovery page. */
    static volatile RuntimeException failNextInitialization;

    /** The first row, which says whether HushTumblr runs now and whether the next start changes that. */
    @Nullable
    private Preference statusCard;
    @Nullable
    private RootPostMutePreference manageMutedPosts;

    /** The row that asks GitHub for the newest release now, and says what the last try found. */
    @Nullable
    private Preference checkNowRow;

    /** Where a settings file waiting on the person's answer is kept across the page being rebuilt. */
    static final String PENDING_IMPORT_STATE = "hushtumblr_pending_import";
    static final long TAB_ORDER_WAIT_STEP = TabOrderEditor.WAIT_STEP;
    static final long TAB_ORDER_WAIT_LIMIT = TabOrderEditor.WAIT_LIMIT;

    private final WordListEditor wordListEditor = new WordListEditor(this);
    private final AppFontController appFontController = new AppFontController(this);
    private final SaveFolderController saveFolderController = SaveFolderController.saves(this);
    private final SaveFolderController autoExportController = SaveFolderController.autoExport(this);
    private final TabOrderEditor tabOrderEditor = new TabOrderEditor(this);

    @Nullable static Consumer<Runnable> editWorkerForTests;
    private static final java.util.concurrent.atomic.AtomicInteger pendingEdits =
            new java.util.concurrent.atomic.AtomicInteger();
    /** Stop rescheduling saved-change refreshes if the worker pool stays full. */
    static final int MAX_SAVED_REFRESH_RETRIES = 16;
    private static volatile boolean savedRefreshRetryScheduled;
    private static int savedRefreshRetries;

    static boolean hasPendingEdits() {
        return pendingEdits.get() != 0 || savedRefreshRetryScheduled;
    }

    static boolean submitEdit(Runnable task) {
        return submitEdit(task, true);
    }

    static boolean submitEdit(Runnable task, Runnable completion) {
        return submitEdit(task, true, completion);
    }

    private static boolean submitEdit(Runnable task, boolean refreshOnRejection) {
        return submitEdit(task, refreshOnRejection, null);
    }

    private static boolean submitEdit(Runnable task, boolean refreshOnRejection, @Nullable Runnable completion) {
        pendingEdits.incrementAndGet();
        SettingsBackupPreference.refreshCurrentPage();
        java.util.concurrent.atomic.AtomicBoolean completed = new java.util.concurrent.atomic.AtomicBoolean();
        Runnable finish = () -> {
            if (!completed.compareAndSet(false, true)) return;
            pendingEdits.decrementAndGet();
            if (completion == null) {
                SettingsBackupPreference.refreshCurrentPage();
            } else {
                Utils.runOnMainThreadNowOrLater(() -> {
                    SettingsBackupPreference.refreshCurrentPage();
                    completion.run();
                });
            }
        };
        Runnable guarded = () -> {
            try {
                task.run();
            } finally {
                finish.run();
            }
        };
        Consumer<Runnable> worker = editWorkerForTests;
        boolean accepted = false;
        try {
            if (worker == null) accepted = Utils.runOnBackgroundThread(guarded);
            else {
                worker.accept(guarded);
                accepted = true;
            }
            return accepted;
        } catch (java.util.concurrent.RejectedExecutionException rejected) {
            return false;
        } finally {
            if (!accepted && completed.compareAndSet(false, true)) {
                pendingEdits.decrementAndGet();
                if (refreshOnRejection) SettingsBackupPreference.refreshCurrentPage();
            }
        }
    }

    /** Wait for external writes and rollback off main before refreshing an app-owned row. */
    static void scheduleSavedChangeRefresh() {
        if (pendingEdits.get() != 0) {
            savedRefreshRetries = 0;
            return;
        }
        if (savedRefreshRetryScheduled) return;
        if (submitEdit(() -> {
            synchronized (app.hushtumblr.extension.shared.settings.Setting.class) {
                // The transaction that sent the notification must release its rollback lock.
            }
        }, false)) {
            savedRefreshRetries = 0;
            return;
        }
        if (savedRefreshRetries >= MAX_SAVED_REFRESH_RETRIES) {
            Logger.printInfo(() -> "Settings refresh skipped after " + savedRefreshRetries + " rejected attempts");
            savedRefreshRetries = 0;
            SettingsBackupPreference.refreshCurrentPage();
            return;
        }
        savedRefreshRetries++;
        savedRefreshRetryScheduled = true;
        Utils.runOnMainThreadDelayed(() -> {
            savedRefreshRetryScheduled = false;
            scheduleSavedChangeRefresh();
        }, 250);
    }

    /**
     * A settings file that was read and waits on the person's answer, as
     * {@link SettingsBackup.Snapshot#toBundle()} wrote it, or null.
     */
    @Nullable
    Bundle pendingImport;

    /**
     * True when {@link #pendingImport} was already answered with Import and kept because the import
     * failed or didn't start. It waits for an Import tap then, rather than coming back on its own
     * over the row that says what happened.
     */
    boolean importRetained;

    /** The preview of {@link #pendingImport} while it's on screen. */
    @Nullable
    AlertDialog importPreview;

    /** The page's other dialogs that may still be on screen: the sections and Licenses. */
    final List<Dialog> shownDialogs = new ArrayList<>();

    /**
     * Where the list was before the last section jump, as its first visible position and that row's
     * top, which Back goes back to once; null when there's been no jump since.
     */
    @Nullable
    int[] beforeJump;

    @Nullable
    SettingsNavigation navigation;

    @Override
    public void onActivityCreated(Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        // The complete model remains usable as a standalone preference page. The dialog adds
        // its navigation shell only after the framework has bound that model to the list.
        if (getParentFragment() instanceof SettingsDialog && !sections().isEmpty()) {
            navigation = new SettingsNavigation(this, (SettingsDialog) getParentFragment(), savedInstanceState);
        }
        Bundle results = savedInstanceState == null ? null : savedInstanceState.getBundle(FEEDBACK_STATE);
        if (results != null && getPreferenceScreen() != null) {
            forEachFeedback(getPreferenceScreen(), (key, feedback) -> feedback.restore(results, key));
        }
        livePage = new WeakReference<>(this);
        showUnseenResults();
    }

    /**
     * Results that came back after their screen closed, by row key. A toast says each one then,
     * and only two lines of it on Android 12 and later, so the row shows it in full the next time
     * settings opens. Touched on the main thread only.
     */
    private static final Map<String, String> UNSEEN_RESULTS = new HashMap<>();

    /** The page built last, which a result whose own page was replaced (a rotation, say) lands on. */
    private static WeakReference<HushTumblrPreferenceFragment> livePage = new WeakReference<>(null);

    /**
     * Shows [message] under the row with [key] on the page on screen now. With none, says it now
     * and keeps it for that row on the next settings screen.
     */
    static void unseenResult(String key, String message) {
        Utils.runOnMainThreadNowOrLater(() -> {
            if (shownOnScreen(key, message)) return;
            Utils.showToastLong(message);
            UNSEEN_RESULTS.put(key, message);
        });
    }

    /**
     * True when the page in view has a row with [key] and now shows [message] under it. A row on
     * another page of settings, built but not drawn, doesn't count.
     */
    private static boolean shownOnScreen(String key, String message) {
        HushTumblrPreferenceFragment page = livePage.get();
        SettingsFeedback row = page != null && page.onScreen() && page.inView(key) ? page.feedbackFor(key) : null;
        if (row == null) return false;
        row.show(message);
        return true;
    }

    static {
        // The diagnostic report's and clear row's results go under those rows too. One the
        // reader needs later (a failure, or where a file was saved) waits for its row when that
        // isn't in view, and anything else is a toast as before.
        LogBufferManager.resultPresenter = (key, message, keep) -> {
            if (shownOnScreen(key, message)) return true;
            if (!keep) return false;
            unseenResult(key, message);
            return true;
        };
    }

    @Override
    protected void preferenceChangeFailed(@Nullable Preference pref, CharSequence message) {
        if (pref != null && pref.getKey() != null) unseenResult(pref.getKey(), String.valueOf(message));
        else super.preferenceChangeFailed(pref, message);
    }

    private boolean onScreen() {
        if (!isAdded() || isRemoving() || getPreferenceScreen() == null) return false;
        if (!(getParentFragment() instanceof SettingsDialog)) return isResumed();
        Dialog dialog = ((SettingsDialog) getParentFragment()).getDialog();
        return dialog != null && dialog.isShowing();
    }

    @Nullable
    SettingsFeedback feedbackFor(String key) {
        SettingsFeedback[] found = {null};
        forEachFeedback(getPreferenceScreen(), (rowKey, feedback) -> {
            if (rowKey.equals(key)) found[0] = feedback;
        });
        if (found[0] == null && navigation != null) {
            Row row = navigation.ownRow(key);
            if (row != null) found[0] = row.feedback;
        }
        return found[0];
    }

    /** The row with [key] is on the page in view, or this screen has only one page. */
    boolean inView(String key) {
        return navigation == null || navigation.shows(key);
    }

    /** The row with [key] starts something new, which says its own result, so the waiting one goes. */
    static void forgetUnseen(@Nullable String key) {
        if (key != null) UNSEEN_RESULTS.remove(key);
    }

    /** Puts each waiting result under its row once that row's page is the one in view. */
    void showUnseenResults() {
        if (UNSEEN_RESULTS.isEmpty() || getPreferenceScreen() == null || livePage.get() != this) return;
        // Settings that couldn't be built show a page with none of these rows. The results wait
        // for the Retry that builds them.
        if (navigation == null && getParentFragment() instanceof SettingsDialog) return;
        for (String key : new ArrayList<>(UNSEEN_RESULTS.keySet())) {
            SettingsFeedback feedback = feedbackFor(key);
            if (feedback == null) {
                // No row of these settings can show it (its patch isn't in this build), and the
                // toast already said it.
                UNSEEN_RESULTS.remove(key);
                continue;
            }
            if (!inView(key)) continue;
            // Taken out before it shows: showing rebuilds the page, which drains this map again
            // from inside this loop, and a key read twice would clear the result it just showed.
            String waiting = UNSEEN_RESULTS.remove(key);
            if (waiting != null) feedback.show(waiting);
        }
    }

    /** Each row's result, saved by key, so a screen Android rebuilds still says what to do next. */
    static final String FEEDBACK_STATE = "hushtumblr_feedback";
    /** Keys for rows that store no setting but can still hold a result. */
    static final String SOURCE_ROW = "action_source_code";
    static final String STATUS_CARD = "hushtumblr_status";
    /** About your Tumblr account under About, which opens the whole note. It stores nothing. */
    static final String ABOUT_ACCOUNT = "action_about_your_account";

    static void forEachFeedback(PreferenceGroup group, java.util.function.BiConsumer<String, SettingsFeedback> each) {
        for (int i = 0; i < group.getPreferenceCount(); i++) {
            Preference row = group.getPreference(i);
            SettingsFeedback feedback = row instanceof Row ? ((Row) row).feedback
                    : row instanceof Toggle ? ((Toggle) row).feedback
                    : row instanceof SettingsBackupPreference ? ((SettingsBackupPreference) row).feedback
                    : row instanceof SetupGuidancePreference ? ((SetupGuidancePreference) row).feedback
                    : row instanceof ExportRow ? ((ExportRow) row).feedback
                    : row instanceof ClearRow ? ((ClearRow) row).feedback : null;
            if (feedback != null && row.getKey() != null) each.accept(row.getKey(), feedback);
            if (row instanceof PreferenceGroup) forEachFeedback((PreferenceGroup) row, each);
        }
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        if (savedInstanceState != null) {
            pendingImport = savedInstanceState.getBundle(PENDING_IMPORT_STATE);
            importRetained = savedInstanceState.getBoolean(PENDING_IMPORT_STATE + "_retained");
            wordListEditor.restoreState(savedInstanceState);
            tabOrderEditor.restoreState(savedInstanceState);
        }
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup parent, Bundle savedInstanceState) {
        return super.onCreateView(inflater.cloneInContext(themed(inflater.getContext())), parent, savedInstanceState);
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        ListView list = view.findViewById(android.R.id.list);
        if (list != null) {
            list.setDivider(null);
            list.setDividerHeight(0);
            // Set here rather than in initialize(), so a page whose initialize() failed, the
            // recovery page, is drawn on the same black.
            list.setBackgroundColor(ScreenColors.DEFAULT.background);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        SettingsBackupPreference.onPageResumed(this);
        showSupportedLinks();
        // A result that came back while Tumblr was in the background shows now that settings is back.
        showUnseenResults();
        if (!wordListEditor.resumeIfPending()) {
            tabOrderEditor.resumeIfPending();
        }
    }

    @Override
    public void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (pendingImport != null) {
            outState.putBundle(PENDING_IMPORT_STATE, pendingImport);
            outState.putBoolean(PENDING_IMPORT_STATE + "_retained", importRetained);
        }
        if (navigation != null) navigation.save(outState);
        if (getPreferenceScreen() != null) {
            Bundle results = new Bundle();
            forEachFeedback(getPreferenceScreen(), (key, feedback) -> feedback.save(results, key));
            if (!results.isEmpty()) outState.putBundle(FEEDBACK_STATE, results);
        }
        wordListEditor.saveState(outState);
        tabOrderEditor.saveState(outState);
    }

    @Override
    public void onDestroyView() {
        closeOwnedDialogs();
        ReleaseCheck.unwatch(this);
        if (navigation != null) navigation.close();
        navigation = null;
        if (livePage.get() == this) livePage = new WeakReference<>(null);
        super.onDestroyView();
    }

    /** Also called synchronously when the parent window closes, before fragment removal runs. */
    void closeOwnedDialogs() {
        // The preview is drawn over this page's window. It stays unanswered, and the page that
        // replaces this one shows it again.
        SettingsBackupPreference.closePreview(this);
        Preference guide = findPreference(SetupGuidancePreference.KEY);
        if (guide instanceof SetupGuidancePreference) ((SetupGuidancePreference) guide).closeDialog();
        if (manageMutedPosts != null) manageMutedPosts.closeDialogs();
        manageMutedPosts = null;
        wordListEditor.close();
        tabOrderEditor.close();
        // The page's other dialogs are drawn over its window too, and would outlive it.
        DescriptionInfo.dismissOpen();
        for (Dialog dialog : new ArrayList<>(shownDialogs)) dialog.dismiss();
        shownDialogs.clear();
    }

    /** A release check ended: the card and the Check now row say what it found. */
    @Override
    public void releaseCheckFinished() {
        Context context = getContext();
        if (context == null) return;
        if (statusCard != null) showStatus(statusCard, context);
        if (checkNowRow != null) checkNowRow.setSummary(ReleaseCheck.checkNowSummary());
    }

    /**
     * The file picker's answer. Android finds this page by the name the framework gave it when
     * the picker was opened, and a page rebuilt while the picker was up is given the same name.
     */
    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        // Picked or cancelled, a screen reader goes back to the row that opened the picker.
        if (navigation != null) {
            navigation.focusOnReturn(requestCode == FONT_FILE ? FONT_FILE_ROW : requestCode == SAVE_FOLDER ? SAVE_FOLDER_ROW
                    : requestCode == AUTO_EXPORT ? AUTO_EXPORT_ROW : SettingsBackupPreference.rowFor(requestCode));
        }
        if (requestCode == FONT_FILE) {
            appFontController.onFontFilePicked(resultCode, data);
            return;
        }
        if (requestCode == SAVE_FOLDER) {
            saveFolderController.onFolderPicked(resultCode, data);
            return;
        }
        if (requestCode == AUTO_EXPORT) {
            autoExportController.onFolderPicked(resultCode, data);
            return;
        }
        SettingsBackupPreference.onResult(this, requestCode, resultCode, data);
    }

    /** Shows what the switches are saved as, after an import wrote them. */
    void refreshSwitches() {
        updateUIToSettingValues();
        Preference words = findPreference(HIDDEN_WORDS_ROW);
        if (words != null) words.setSummary(wordsSummary(TextSettings.HIDDEN_WORDS.savedValue()));
        Preference allowed = findPreference(ALLOWED_WORDS_ROW);
        if (allowed != null) allowed.setSummary(wordsSummary(TextSettings.ALLOWED_WORDS.savedValue()));
        Preference reblogBlogs = findPreference(REBLOG_ALLOWED_BLOGS_ROW);
        if (reblogBlogs != null) reblogBlogs.setSummary(WordListEditor.blogSummary(TextSettings.REBLOG_ALLOWED_BLOGS.savedValue()));
        Preference tagSets = findPreference(TAG_SETS_ROW);
        if (tagSets != null) tagSets.setSummary(WordListEditor.tagSetSummary(TextSettings.TAG_SETS.savedValue()));
        Preference readerName = findPreference(READER_NAME_ROW);
        if (readerName != null) readerName.setSummary(WordListEditor.readerNameSummary(TextSettings.READER_NAME.savedValue()));
        Preference tabs = findPreference(TAB_ORDER_ROW);
        if (tabs != null) tabs.setSummary(tabOrderSummary(TextSettings.TAB_ORDER.savedValue()));
        Preference startTab = findPreference(START_TAB_ROW);
        if (startTab != null) startTab.setSummary(startTabSummary(TextSettings.START_TAB_CHOICE.savedValue()));
        Preference size = findPreference(LONG_POST_SIZE_ROW);
        if (size != null) size.setSummary(longPostSizeSummary(TextSettings.LONG_POST_SIZE.savedValue()));
        Preference textSize = findPreference(TEXT_SIZE_ROW);
        if (textSize != null) textSize.setSummary(textSizeSummary(TextSettings.TEXT_SIZE_PERCENT.savedValue()));
        Preference saveFolder = findPreference(SAVE_FOLDER_ROW);
        if (saveFolder != null) saveFolder.setSummary(SaveFolderController.summary(getContext()));
        Preference autoExport = findPreference(AUTO_EXPORT_ROW);
        if (autoExport != null) autoExport.setSummary(SaveFolderController.autoExportSummary(getContext()));
        String font = TextSettings.APP_FONT_FILE.savedValue();
        Preference fontFile = findPreference(FONT_FILE_ROW);
        if (fontFile != null) fontFile.setSummary(AppFontController.fontFileSummary(font));
        Preference phoneFont = findPreference(PHONE_FONT_ROW);
        if (phoneFont != null) phoneFont.setEnabled(!font.isEmpty());
        onRestartPendingChanged();
    }

    @Override
    protected void initialize() {
        RuntimeException fault = failNextInitialization;
        if (fault != null) {
            failNextInitialization = null;
            throw fault;
        }
        // Loads the switches before the shared fragment syncs them to the screen.
        Settings.HIDE_ADVERTISING_ID.get();

        // Every row inflates with the theme of the context it was built with. The host activity's
        // theme can be light, and its near-black primary text vanished on this screen's black
        // background on a phone (2026-09-24). The rows get the dark Material theme instead.
        Context context = themed(getContext());
        PreferenceScreen screen = getPreferenceManager().createPreferenceScreen(context);
        setPreferenceScreen(screen);

        screen.addPreference(statusCard(context));
        screen.addPreference(jumpRow(context));
        // The export row below reads these; registering twice keeps one.
        PatchFamily.registerDiagnostics();
        LogBufferManager.registerReportSection(ReleaseCheck.REPORT);
        Set<PatchFamily> build = PatchFamily.inThisBuild();

        // Every row carries an icon, so all pages share one text edge. A switch that stops something
        // Tumblr does takes the stop sign.
        if (!Collections.disjoint(build, PatchFamily.FEED_PAGE)) {
            PreferenceCategory feed = category(screen, L10n.t("Feed"));
            patchToggle(feed, context, build, PatchFamily.HIDE_ADS, Settings.HIDE_ADS, L10n.t("Hide ads"),
                    L10n.t("Takes ads and paid Blaze posts out of your dashboard and other feeds. Once Tumblr "
                        + "restarts, it stops asking for ads and its ad networks don't start."), SettingsIcons.BLOCK);
            // Read with each page (TimelineFilter), so it needs no restart of its own.
            patchToggle(feed, context, build, PatchFamily.HIDE_ADS, Settings.KEEP_BLAZE_POSTS,
                    L10n.t("Keep Blaze posts"),
                    L10n.t("When ads are hidden, keep posts people paid to promote with Blaze. Other ads and post "
                        + "filters still apply."),
                    SettingsIcons.BLOCK);
            patchToggle(feed, context, build, PatchFamily.HIDE_AD_FREE_BANNER, Settings.HIDE_AD_FREE_BANNER,
                    L10n.t("Hide the ad-free banner"), L10n.t("Hides the dashboard banner that asks you to pay for "
                        + "Ad-Free Browsing."), SettingsIcons.BLOCK);
            // The card switches act on each page as it loads (TimelineFilter), so they need no restart.
            patchToggle(feed, context, build, PatchFamily.HIDE_SUGGESTED_BLOGS, Settings.HIDE_SUGGESTED_BLOGS,
                    L10n.t("Hide suggested blogs"), L10n.t("Takes the blogs Tumblr suggests you follow, and their "
                        + "headings, out of your dashboard and other feeds."), SettingsIcons.BLOCK);
            patchToggle(feed, context, build, PatchFamily.HIDE_SUGGESTED_COMMUNITIES,
                    Settings.HIDE_SUGGESTED_COMMUNITIES, L10n.t("Hide suggested communities"),
                    L10n.t("Takes the communities Tumblr suggests you join, and their headings, out of your "
                        + "dashboard and other feeds."), SettingsIcons.BLOCK);
            // The community post switches act on the pages of the dashboard, Explore, a tag and a search as
            // they arrive (DashboardPosts).
            patchToggle(feed, context, build, PatchFamily.HIDE_SUGGESTED_COMMUNITIES, Settings.HIDE_COMMUNITY_POSTS,
                    L10n.t("Hide community posts"),
                    L10n.t("Takes every post shared to a community out of your dashboard, Explore, tag pages and "
                        + "search results. A community's own page still shows its posts."), SettingsIcons.BLOCK);
            patchToggle(feed, context, build, PatchFamily.HIDE_SUGGESTED_COMMUNITIES,
                    Settings.HIDE_UNJOINED_COMMUNITY_POSTS, L10n.t("Hide posts from communities you haven't joined"),
                    L10n.t("Takes posts from communities you aren't in out of your dashboard, Explore, tag pages and "
                        + "search results, and keeps the ones you joined. Adds nothing while Hide community posts "
                        + "is on."), SettingsIcons.BLOCK);
            patchToggle(feed, context, build, PatchFamily.HIDE_SUGGESTED_TAGS, Settings.HIDE_SUGGESTED_TAGS,
                    L10n.t("Hide suggested tags"), L10n.t("Takes the tags Tumblr suggests you follow, and their "
                        + "headings, out of your dashboard and other feeds."), SettingsIcons.BLOCK);
            patchToggle(feed, context, build, PatchFamily.HIDE_FOLLOWED_TAGS_ROW, Settings.HIDE_FOLLOWED_TAGS_ROW,
                    L10n.t("Hide the followed tags row"), L10n.t("Takes the row of tag cards like Staff Picks and "
                        + "Trending, and its heading, out of your dashboard. Tumblr gives that row different headings, "
                        + "like Have you seen these lately?"), SettingsIcons.BLOCK);
            patchToggle(feed, context, build, PatchFamily.HIDE_WATCH_IT_ROWS, Settings.HIDE_WATCH_IT_ROWS,
                    L10n.t("Hide Watch it rows"), L10n.t("Takes Tumblr TV's Watch it rows and video hub cards, and "
                        + "their headings, out of your dashboard and other feeds."), SettingsIcons.BLOCK);
            patchToggle(feed, context, build, PatchFamily.HIDE_FEATURED_POSTS, Settings.HIDE_FEATURED_POSTS,
                    L10n.t("Hide Featured posts"), L10n.t("Takes the posts Tumblr's staff feature under a Featured "
                        + "header out of your dashboard and other feeds."), SettingsIcons.BLOCK);
            // The post switches act on each page as it loads too (PostRules). A post's kind counts
            // the part it reblogs, and the word list is read with each page.
            patchToggle(feed, context, build, PatchFamily.HIDE_REBLOGS, Settings.HIDE_REBLOGS, L10n.t("Hide reblogs"),
                    L10n.t("Takes reblogs out of your dashboard and other feeds, and keeps the posts people made "
                        + "themselves."), SettingsIcons.BLOCK);
            patchToggle(feed, context, build, PatchFamily.HIDE_REBLOGS, Settings.KEEP_TAGGED_REBLOGS,
                    L10n.t("Keep tagged reblogs"),
                    L10n.t("When reblogs are hidden, keep ones with tags. Other post filters still apply."),
                    SettingsIcons.BLOCK);
            patchToggle(feed, context, build, PatchFamily.HIDE_REBLOGS, Settings.KEEP_REBLOGS_WITH_CONTENT,
                    L10n.t("Keep reblogs with added content"),
                    L10n.t("When reblogs are hidden, keep ones where the reblogger added something of their own. "
                        + "Other post filters still apply."),
                    SettingsIcons.BLOCK);
            patchToggle(feed, context, build, PatchFamily.HIDE_REBLOGS, Settings.KEEP_COMMUNITY_REBLOGS,
                    L10n.t("Keep reblogs in communities"),
                    L10n.t("When reblogs are hidden, keep ones shared to a community. Other post filters still apply."),
                    SettingsIcons.BLOCK);
            if (build.contains(PatchFamily.HIDE_REBLOGS)) {
                feed.addPreference(mark(wordListEditor.reblogAllowedBlogsRow(context), SettingsIcons.BLOCK));
            }
            patchToggle(feed, context, build, PatchFamily.HIDE_OWN_REBLOGS, Settings.HIDE_OWN_REBLOGS,
                    L10n.t("Hide your own reblogs"), L10n.t("Takes the reblogs you made out of your dashboard. "
                        + "Your blog and the rest of Tumblr still show them."), SettingsIcons.BLOCK);
            patchToggle(feed, context, build, PatchFamily.HIDE_OWN_REBLOGS, Settings.HIDE_OWN_POSTS,
                    L10n.t("Hide your own posts"), L10n.t("Takes all of your own posts, originals and reblogs, out of your dashboard. "
                        + "Your blog, Drafts, Queue and single-post views still show them."), SettingsIcons.BLOCK);
            patchToggle(feed, context, build, PatchFamily.HIDE_REBLOGS_OF_YOURS, Settings.HIDE_REBLOGS_OF_YOURS,
                    L10n.t("Hide reblogs of your posts"), L10n.t("Takes other people's reblogs of your posts out of your dashboard. "
                        + "Your blog and the rest of Tumblr still show them."), SettingsIcons.BLOCK);
            patchToggle(feed, context, build, PatchFamily.HIDE_REPEATED_REBLOGS, Settings.HIDE_REPEATED_REBLOGS,
                    L10n.t("Hide repeated reblogs"),
                    L10n.t("When several blogs you follow reblog the same post, your dashboard shows the first one and skips the rest "
                        + "until you refresh. Reblogs with something added stay."), SettingsIcons.BLOCK);
            patchToggle(feed, context, build, PatchFamily.HIDE_REPEATED_REBLOGS, Settings.HIDE_REPEATS_WITH_COMMENTS,
                    L10n.t("Hide repeats with comments too"),
                    L10n.t("When repeated reblogs are hidden, hide the ones where the blogger added something as well."), SettingsIcons.BLOCK);
            patchToggle(feed, context, build, PatchFamily.DIM_SEEN_POSTS, Settings.DIM_SEEN_POSTS,
                    L10n.t("Dim seen posts"),
                    L10n.t("Posts you scrolled past on your dashboard are dimmed the next time it loads. The list of what you've seen "
                        + "stays on this phone, for up to 30 days."), SettingsIcons.FEED);
            patchToggle(feed, context, build, PatchFamily.DIM_SEEN_POSTS, Settings.HIDE_SEEN_POSTS,
                    L10n.t("Hide seen posts instead"),
                    L10n.t("With Dim seen posts on, a refresh leaves them out. Posts still there from your last visit stay dimmed "
                        + "until you refresh."), SettingsIcons.BLOCK);
            if (build.contains(PatchFamily.DIM_SEEN_POSTS)) feed.addPreference(mark(clearSeenRow(context), SettingsIcons.DELETE));
            patchToggle(feed, context, build, PatchFamily.MARK_REBLOGGED_POSTS, Settings.MARK_REBLOGGED_POSTS,
                    L10n.t("Mark posts you already reblogged"),
                    L10n.t("A post you reblogged from this phone, and any other reblog of it, shows its reblog button lit, and "
                        + "TalkBack reads it as reblogged before. The list stays on this phone, 5,000 posts at most."), SettingsIcons.FEED);
            patchToggle(feed, context, build, PatchFamily.MARK_REBLOGGED_POSTS, Settings.HIDE_REBLOGGED_POSTS,
                    L10n.t("Hide posts you already reblogged"),
                    L10n.t("With Mark posts you already reblogged on, they're left out of your dashboard the next time it loads. "
                        + "Your own posts and reblogs stay."), SettingsIcons.BLOCK);
            if (build.contains(PatchFamily.MARK_REBLOGGED_POSTS)) feed.addPreference(mark(clearRebloggedRow(context), SettingsIcons.DELETE));
            patchToggle(feed, context, build, PatchFamily.HIDE_LIKED_POSTS, Settings.HIDE_LIKED_POSTS,
                    L10n.t("Hide liked posts"), L10n.t("Takes the posts you've already liked out of your dashboard. "
                        + "Your likes and the rest of Tumblr still show them."), SettingsIcons.BLOCK);
            patchToggle(feed, context, build, PatchFamily.HIDE_FOLLOWED_IN_FOR_YOU, Settings.HIDE_FOLLOWED_IN_FOR_YOU,
                    L10n.t("Hide followed blogs in For you"), L10n.t("Takes posts from blogs you follow out of the For you tab. "
                        + "Following still shows them."), SettingsIcons.BLOCK);
            patchToggle(feed, context, build, PatchFamily.MUTE_ROOT_POSTS, Settings.MUTE_ROOT_POSTS,
                    L10n.t("Mute posts locally"),
                    L10n.t("Add posts to a private list from their menu. Originals and their reblogs stay hidden for this account. "
                        + "On the dashboard, the menu can also hide one blog's reblogs or originals."),
                    SettingsIcons.BLOCK);
            if (build.contains(PatchFamily.MUTE_ROOT_POSTS)) {
                manageMutedPosts = new ManageMuteRow(context);
                feed.addPreference(mark(manageMutedPosts, SettingsIcons.BLOCK));
            }
            patchToggle(feed, context, build, PatchFamily.HIDE_VIDEO_POSTS, Settings.HIDE_VIDEO_POSTS,
                    L10n.t("Hide video posts"), L10n.t("Takes posts with a video anywhere in them, the reblogged part "
                        + "included, out of your dashboard and other feeds."), SettingsIcons.BLOCK);
            patchToggle(feed, context, build, PatchFamily.HIDE_PHOTO_POSTS, Settings.HIDE_PHOTO_POSTS,
                    L10n.t("Hide photo posts"), L10n.t("Takes posts with pictures and no video, the reblogged part "
                        + "included, out of your dashboard and other feeds."), SettingsIcons.BLOCK);
            patchToggle(feed, context, build, PatchFamily.HIDE_TEXT_POSTS, Settings.HIDE_TEXT_POSTS,
                    L10n.t("Hide text posts"), L10n.t("Takes posts with no pictures or video, the reblogged part "
                        + "included, out of your dashboard and other feeds."), SettingsIcons.BLOCK);
            patchToggle(feed, context, build, PatchFamily.HIDE_TEXT_POSTS, Settings.TEXT_POSTS_ONLY_FOLLOWED,
                    L10n.t("Text posts only from blogs you follow"),
                    L10n.t("Keeps text posts on your dashboard only from blogs you follow, your own blogs and "
                        + "communities you're in. Works without Hide text posts."), SettingsIcons.BLOCK);
            patchToggle(feed, context, build, PatchFamily.HIDE_TEXT_POSTS, Settings.HIDE_COMMUNITY_TEXT_POSTS,
                    L10n.t("Hide text posts in communities"),
                    L10n.t("Takes text posts shared to a community out of your dashboard and keeps the community's "
                        + "photo and video posts."), SettingsIcons.BLOCK);
            patchToggle(feed, context, build, PatchFamily.HIDE_ASKS, Settings.HIDE_ASKS,
                    L10n.t("Hide asks"), L10n.t("Takes answered asks, and reblogs of them, out of your dashboard. "
                        + "Blogs, tags, search and your inbox still show them."), SettingsIcons.BLOCK);
            patchToggle(feed, context, build, PatchFamily.HIDE_POSTS_WITH_WORDS, Settings.HIDE_POSTS_WITH_WORDS,
                    L10n.t("Hide posts with these words"), L10n.t("Takes posts out of your feeds when a hidden word "
                        + "matches one of the selected fields below."), SettingsIcons.BLOCK);
            if (build.contains(PatchFamily.HIDE_POSTS_WITH_WORDS)) feed.addPreference(mark(wordsRow(context), SettingsIcons.SEARCH));
            if (build.contains(PatchFamily.HIDE_POSTS_WITH_WORDS)) {
                feed.addPreference(mark(allowedWordsRow(context), SettingsIcons.SEARCH));
                String scopeSummary = L10n.t("Hidden and allowed words use the same selected fields. Other post filters still apply.");
                patchToggle(feed, context, build, PatchFamily.HIDE_POSTS_WITH_WORDS, Settings.WORDS_CURRENT_TEXT,
                        L10n.t("Match current post text"), scopeSummary, SettingsIcons.SEARCH);
                patchToggle(feed, context, build, PatchFamily.HIDE_POSTS_WITH_WORDS, Settings.WORDS_REBLOG_TRAIL,
                        L10n.t("Match reblog trail text"), scopeSummary, SettingsIcons.SEARCH);
                patchToggle(feed, context, build, PatchFamily.HIDE_POSTS_WITH_WORDS, Settings.WORDS_TAGS,
                        L10n.t("Match current post tags"), scopeSummary, SettingsIcons.SEARCH);
                patchToggle(feed, context, build, PatchFamily.HIDE_POSTS_WITH_WORDS, Settings.WORDS_SUMMARY,
                        L10n.t("Match post summaries"), scopeSummary, SettingsIcons.SEARCH);
                patchToggle(feed, context, build, PatchFamily.HIDE_POSTS_WITH_WORDS, Settings.TAG_PRESS_TO_HIDE,
                        L10n.t("Touch and hold a tag to hide it"), L10n.t("Adds the tag under a post to Words to hide, with an Undo. "
                            + "Works while Match current post tags is on. A tap still opens the tag."), SettingsIcons.BLOCK);
            }
            patchToggle(feed, context, build, PatchFamily.HIDE_FILTERED_POSTS, Settings.HIDE_FILTERED_POSTS,
                    L10n.t("Hide filtered posts"), L10n.t("Takes the posts Tumblr covers for your filtered tags "
                        + "and words out of your feeds."), SettingsIcons.BLOCK);
            patchToggle(feed, context, build, PatchFamily.SHOW_FILTERED_POST_TAGS, Settings.SHOW_FILTERED_POST_TAGS,
                    L10n.t("Show tags on filtered posts"), L10n.t("Lists a post's tags on the cover Tumblr puts over it for "
                        + "your filters, the ones that matched first. Works while Hide filtered posts is off."), SettingsIcons.ABOUT);
        }

        // Parts of each post card. Tags, the Follow button and the counts are read as each card is drawn,
        // so they need no restart. The footer's buttons keep their first answer until Tumblr restarts
        // (PostFooter), since Compose expects a footer to draw the same buttons each time.
        if (!Collections.disjoint(build, PatchFamily.POSTS_PAGE)) {
            PreferenceCategory posts = category(screen, L10n.t("Posts"));
            patchToggle(posts, context, build, PatchFamily.SHOW_MUTUAL_MARKERS, Settings.SHOW_MUTUAL_MARKERS,
                    L10n.t("Show mutual markers"),
                    L10n.t("Marks blogs that follow your primary blog when you follow them."), SettingsIcons.ABOUT);
            patchToggle(posts, context, build, PatchFamily.SHOW_POST_TIMESTAMPS, Settings.SHOW_POST_TIMESTAMPS,
                    L10n.t("Show post timestamps"),
                    L10n.t("Shows Tumblr's own timestamps on newly drawn post cards."), SettingsIcons.ABOUT);
            patchToggle(posts, context, build, PatchFamily.VISIBLE_ALT_TEXT, Settings.SHOW_IMAGE_DESCRIPTIONS,
                    L10n.t("Visible image descriptions"),
                    L10n.t("Shows author-provided image descriptions below images."), SettingsIcons.ABOUT);
            patchToggle(posts, context, build, PatchFamily.SHARE_VIDEO_LINKS, Settings.SHARE_VIDEO_LINKS,
                    L10n.t("Share video links"),
                    L10n.t("Long-press a video in a post to share or copy its link, or save it."), SettingsIcons.LINKS);
            patchToggle(posts, context, build, PatchFamily.SAVE_ALL_PHOTOS, Settings.SAVE_ALL_PHOTOS,
                    L10n.t("Download all photos"),
                    L10n.t("Adds a choice to the menu you get when you long-press a photo, to save every photo in the post at once."), SettingsIcons.DOWNLOADS);
            patchToggle(posts, context, build, PatchFamily.SAVE_ALL_PHOTOS, Settings.SAVE_NAMES_BY_POST,
                    L10n.t("Name photos after the blog and post"),
                    L10n.t("Photos saved with Download all photos get names like staff_7654321_2.png: the blog, the post's number and "
                        + "the photo's place in it."), SettingsIcons.DOWNLOADS);
            if (build.contains(PatchFamily.SAVE_ALL_PHOTOS)) posts.addPreference(mark(saveFolderController.row(context), SettingsIcons.DOWNLOADS));
            patchToggle(posts, context, build, PatchFamily.QUICK_TAGS, Settings.QUICK_TAGS,
                    L10n.t("Quick tags"),
                    L10n.t("Adds a row of your own tag sets to the screen where you tag a post. One tap puts a whole set on it."), SettingsIcons.POSTS);
            patchToggle(posts, context, build, PatchFamily.QUICK_TAGS, Settings.QUICK_TAGS_ASKER,
                    L10n.t("Tag the asker"),
                    L10n.t("When you answer an ask, the Quick tags row also offers the asker's blog name as a tag. Anonymous asks offer nothing."),
                    SettingsIcons.POSTS);
            if (build.contains(PatchFamily.QUICK_TAGS)) posts.addPreference(mark(wordListEditor.tagSetsRow(context), SettingsIcons.POSTS));
            patchToggle(posts, context, build, PatchFamily.SHARPER_IMAGES, Settings.SHARPER_IMAGES,
                    L10n.t("Sharper images"),
                    L10n.t("Loads images in posts at a higher resolution. Uses more data."), SettingsIcons.SEARCH);
            patchToggle(posts, context, build, PatchFamily.SHARPER_IMAGES, Settings.PAUSE_FEED_GIFS,
                    L10n.t("Pause feed GIFs"),
                    L10n.t("Loads a still frame for animated GIFs in feeds when Tumblr has one. Full-screen view still animates."),
                    SettingsIcons.POSTS);
            patchToggle(posts, context, build, PatchFamily.COLLAPSE_LONG_POSTS, Settings.COLLAPSE_LONG_POSTS,
                    L10n.t("Collapse long posts"),
                    L10n.t("Cuts long posts with a Read more row, at the length below. Tap it to open the whole post."),
                    SettingsIcons.POSTS);
            if (build.contains(PatchFamily.COLLAPSE_LONG_POSTS)) posts.addPreference(mark(longPostSizeRow(context), SettingsIcons.POSTS));
            // An option of the switch above, read with each post (LongPosts).
            patchToggle(posts, context, build, PatchFamily.COLLAPSE_LONG_POSTS, Settings.LONG_POSTS_SKIP_PHOTOS,
                    L10n.t("Don't count photos"),
                    L10n.t("When long posts are collapsed, photos don't count toward the length, so a post is cut for its text alone."),
                    SettingsIcons.POSTS);
            patchToggle(posts, context, build, PatchFamily.UNFOLD_LONG_TEXT, Settings.UNFOLD_LONG_TEXT,
                    L10n.t("Unfold long text"),
                    L10n.t("Shows whole posts instead of Keep reading or View post, and the full text of blog descriptions, Tumblr TV captions and reply previews."),
                    SettingsIcons.POSTS);
            // Read on each long press (SelectableText), so it needs no restart.
            patchToggle(posts, context, build, PatchFamily.SELECT_POST_TEXT, Settings.SELECT_POST_TEXT,
                    L10n.t("Select post text"),
                    L10n.t("Touch and hold a word in a post to select it, then drag the handles and copy, share or translate the text."),
                    SettingsIcons.POSTS);
            // Read as each notes screen opens (ReplyKeyboard), so it needs no restart.
            patchToggle(posts, context, build, PatchFamily.NO_REPLY_KEYBOARD, Settings.NO_REPLY_KEYBOARD,
                    L10n.t("Open replies without the keyboard"),
                    L10n.t("Opens a post's replies with the keyboard down. Tap the reply box when you want to type."),
                    SettingsIcons.POSTS);
            // Answers one of Tumblr's feature flags, read once a run, so it gets the page's restart line.
            patchToggle(posts, context, build, PatchFamily.REMEMBER_COMMENT_SORT, Settings.REMEMBER_COMMENT_SORT,
                    L10n.t("Remember the comment sort"),
                    L10n.t("Opens every post's replies sorted the way you picked last, instead of Best first each time."),
                    SettingsIcons.POSTS);
            patchToggle(posts, context, build, PatchFamily.OPEN_EXACT_REBLOG, Settings.OPEN_EXACT_REBLOG,
                    L10n.t("Open the exact reblog"),
                    L10n.t("Tapping the blog a post was reblogged from, in its header, opens that reblog instead of the blog's newest posts."),
                    SettingsIcons.POSTS);
            patchToggle(posts, context, build, PatchFamily.REVEAL_ALLOWED_MATURE_CONTENT,
                    Settings.REVEAL_ALLOWED_MATURE_CONTENT, L10n.t("Reveal allowed mature content"),
                    L10n.t("Removes the tap-to-reveal blur only when Tumblr confirms this account may view the content."),
                    SettingsIcons.ABOUT);
            patchToggle(posts, context, build, PatchFamily.HIDE_HASHTAGS, Settings.HIDE_HASHTAGS,
                    L10n.t("Hide hashtags"), L10n.t("Takes the tags off the bottom of posts in your dashboard "
                        + "and other feeds, and keeps the source link."), SettingsIcons.BLOCK);
            patchToggle(posts, context, build, PatchFamily.TAG_BLOG_SEARCH, Settings.TAG_BLOG_SEARCH,
                    L10n.t("Tags open the blog's tag search"), L10n.t("Tapping a tag under a post searches that "
                        + "blog's posts for the tag, in the dashboard, other feeds and a post opened by itself."),
                    SettingsIcons.SEARCH);
            patchToggle(posts, context, build, PatchFamily.HIDE_FOLLOW_BUTTON, Settings.HIDE_FOLLOW_BUTTON,
                    L10n.t("Hide the Follow button"), L10n.t("Takes the Follow button out of the header of "
                        + "posts from blogs you don't follow yet."), SettingsIcons.BLOCK);
            patchToggle(posts, context, build, PatchFamily.HIDE_FOLLOW_BUTTON, Settings.HIDE_JOIN_BUTTONS,
                    L10n.t("Hide Join buttons"), L10n.t("Takes the Join button out of the header of community "
                        + "posts in your feeds."), SettingsIcons.BLOCK);
            patchToggle(posts, context, build, PatchFamily.HIDE_NOTE_COUNTS, Settings.HIDE_NOTE_COUNTS,
                    L10n.t("Hide note counts"), L10n.t("Takes the like, reblog and comment counts off the footer "
                        + "under posts and off a post's notes, and keeps the buttons."), SettingsIcons.BLOCK);
            // Read as each footer is built (PostFooter), so it shows on the next post that scrolls in.
            patchToggle(posts, context, build, PatchFamily.HIDE_NOTE_COUNTS, Settings.ONE_NOTES_COUNT,
                    L10n.t("One notes count"), L10n.t("Shows a post's notes as one count beside the comment "
                        + "button, in place of the separate reply, reblog and like counts."), SettingsIcons.POSTS);
            patchToggle(posts, context, build, PatchFamily.HIDE_LIKE_BUTTON, Settings.HIDE_LIKE_BUTTON,
                    L10n.t("Hide the like button"), L10n.t("Takes the like button out of the footer under posts, "
                        + "and the reactions off community posts."),
                    SettingsIcons.BLOCK);
            patchToggle(posts, context, build, PatchFamily.HIDE_REBLOG_BUTTON, Settings.HIDE_REBLOG_BUTTON,
                    L10n.t("Hide the reblog button"), L10n.t("Takes the reblog button out of the footer under "
                        + "posts."), SettingsIcons.BLOCK);
            patchToggle(posts, context, build, PatchFamily.HIDE_COMMENT_BUTTON, Settings.HIDE_COMMENT_BUTTON,
                    L10n.t("Hide the comment button"), L10n.t("Takes the comment button out of the footer under "
                        + "posts."), SettingsIcons.BLOCK);
            patchToggle(posts, context, build, PatchFamily.HIDE_SHARE_BUTTON, Settings.HIDE_SHARE_BUTTON,
                    L10n.t("Hide the share button"), L10n.t("Takes the share button out of the footer under "
                        + "posts."), SettingsIcons.BLOCK);
            patchToggle(posts, context, build, PatchFamily.HIDE_SAVE_BUTTON, Settings.HIDE_SAVE_BUTTON,
                    L10n.t("Hide the Save button"), L10n.t("Takes the Save button out of the footer under posts, "
                        + "when Tumblr shows one."), SettingsIcons.BLOCK);
            patchToggle(posts, context, build, PatchFamily.FOOTER_BUTTONS_RIGHT, Settings.FOOTER_BUTTONS_RIGHT,
                    L10n.t("Footer buttons on the right"), L10n.t("Groups the reply, reblog and like buttons together "
                        + "at the right of the footer under posts, the way older Tumblr versions did, instead of "
                        + "spreading them across it."), SettingsIcons.POSTS);
        }

        // Tabs, buttons, prompts and pop-ups. A switch that answers one of Tumblr's own feature flags is
        // read once a run, so its change gets the page's shared restart line and toast (rebootApp in
        // Settings) instead of a sentence of its own. Skip review prompts is read each time the prompt
        // would open, so it needs none.
        // The page is in every build: the menu on Tumblr's launcher icon is the settings entry's own,
        // and its two switches come last here.
        PreferenceCategory ui = category(screen, L10n.t("Interface"));
        if (!Collections.disjoint(build, PatchFamily.INTERFACE_PAGE)) {
            patchToggle(ui, context, build, PatchFamily.HIDE_TUMBLR_TV, Settings.HIDE_TUMBLR_TV, L10n.t("Hide Tumblr TV"),
                    L10n.t("Takes the Tumblr TV tab out of the bottom bar, and keeps sign-up from sending you there."),
                    SettingsIcons.BLOCK);
            patchToggle(ui, context, build, PatchFamily.HIDE_COMMUNITIES_TAB, Settings.HIDE_COMMUNITIES_TAB,
                    L10n.t("Hide the Communities tab"), L10n.t("Takes the Communities tab out of the bottom bar and "
                        + "stops Communities tips in the post editor."), SettingsIcons.BLOCK);
            // The bar is built once a run (BottomBarTabs), so these show after a restart.
            patchToggle(ui, context, build, PatchFamily.HIDE_EXPLORE_TAB, Settings.HIDE_EXPLORE_TAB,
                    L10n.t("Hide the Explore tab"), L10n.t("Takes the Explore and search button off the bottom bar."), SettingsIcons.BLOCK);
            patchToggle(ui, context, build, PatchFamily.HIDE_NOTIFICATIONS_TAB, Settings.HIDE_NOTIFICATIONS_TAB,
                    L10n.t("Hide the Notifications tab"), L10n.t("Takes the Notifications button off the bottom bar."), SettingsIcons.BLOCK);
            // The dashboard's tabs are read as it starts (DashboardTabs), so this shows after a restart.
            patchToggle(ui, context, build, PatchFamily.HIDE_FOR_YOU_TAB, Settings.HIDE_FOR_YOU_TAB,
                    L10n.t("Hide the For you tab"), L10n.t("Takes For you out of the tabs at the top of your dashboard."), SettingsIcons.BLOCK);
            // The row is hidden as the dashboard's view is made (DashboardTabRow), so this shows after a restart.
            patchToggle(ui, context, build, PatchFamily.HIDE_DASHBOARD_TAB_ROW, Settings.HIDE_DASHBOARD_TAB_ROW,
                    L10n.t("Hide the dashboard tab row"), L10n.t("Takes the row of tabs off the top of your dashboard. "
                        + "You can still swipe sideways from tab to tab."), SettingsIcons.BLOCK);
            // Flag-backed, and the menu's rows are built with the header, so both show after a restart.
            patchToggle(ui, context, build, PatchFamily.HIDE_SIDE_MENU, Settings.HIDE_SIDE_MENU,
                    L10n.t("Hide the side menu"), L10n.t("Keeps the dashboard's classic header in place of the new one "
                        + "with a menu button. While the menu stays, it leaves out the tabs and TumblrMart you've hidden."),
                    SettingsIcons.BLOCK);
            patchToggle(ui, context, build, PatchFamily.REORDER_TABS, Settings.REORDER_TABS,
                    L10n.t("Reorder the bottom bar"), L10n.t("Puts the bottom bar's tabs in the order set below."), SettingsIcons.INTERFACE);
            if (build.contains(PatchFamily.REORDER_TABS)) ui.addPreference(mark(tabOrderRow(context), SettingsIcons.INTERFACE));
            patchToggle(ui, context, build, PatchFamily.START_TAB, Settings.START_TAB,
                    L10n.t("Start on another tab"),
                    L10n.t("Opens Tumblr on the tab picked below when you start it from its icon. Links and notifications still open "
                        + "where they lead."), SettingsIcons.INTERFACE);
            if (build.contains(PatchFamily.START_TAB)) ui.addPreference(mark(startTabRow(context), SettingsIcons.INTERFACE));
            patchToggle(ui, context, build, PatchFamily.RESTORE_DASHBOARD_PLACE, Settings.RESTORE_DASHBOARD_PLACE,
                    L10n.t("Restore the dashboard position"),
                    L10n.t("After Android or a force stop ends Tumblr, Following opens at the post you were reading instead of the top. "
                        + "Only that post's id is kept, on your phone."), SettingsIcons.INTERFACE);
            // One patch, a switch per tab's badge. Read each time Tumblr's unread counts come in
            // (BottomBar), so they need no restart.
            patchToggle(ui, context, build, PatchFamily.HIDE_UNREAD_DOTS, Settings.HIDE_DASHBOARD_COUNT,
                    L10n.t("Hide the Dashboard count"), L10n.t("Hides the unread count on the bottom bar's Dashboard "
                        + "tab and its row in the side menu. One already showing goes when Tumblr next updates its counts."), SettingsIcons.BLOCK);
            patchToggle(ui, context, build, PatchFamily.HIDE_UNREAD_DOTS, Settings.HIDE_COMMUNITIES_COUNT,
                    L10n.t("Hide the Communities count"), L10n.t("Hides the unread count on the bottom bar's "
                        + "Communities tab and its row in the side menu. One already showing goes when Tumblr next updates its "
                        + "counts."),
                    SettingsIcons.BLOCK);
            patchToggle(ui, context, build, PatchFamily.HIDE_UNREAD_DOTS, Settings.HIDE_NOTIFICATIONS_COUNT,
                    L10n.t("Hide the Notifications count"), L10n.t("Hides the unread count on the bottom bar's "
                        + "Notifications tab and its row in the side menu. One already showing goes when Tumblr next updates its "
                        + "counts."),
                    SettingsIcons.BLOCK);
            patchToggle(ui, context, build, PatchFamily.HIDE_BLAZE_PROMPTS, Settings.HIDE_BLAZE_PROMPTS,
                    L10n.t("Hide Blaze prompts"), L10n.t("Hides the Blaze buttons and banners, the nudge to promote "
                        + "a post after you share it, and Blaze in post menus and the share sheet."),
                    SettingsIcons.BLOCK);
            // Not flag-backed, but the TumblrMart button is only placed when its screen is made.
            patchToggle(ui, context, build, PatchFamily.HIDE_TUMBLRMART, Settings.HIDE_TUMBLRMART,
                    L10n.t("Hide the diamond and TumblrMart"), L10n.t("Hides the Premium diamond on your dashboard, "
                        + "Explore and notifications when you return to them. Open screens keep their TumblrMart button until Tumblr restarts."), SettingsIcons.BLOCK);
            patchToggle(ui, context, build, PatchFamily.TURN_OFF_SCREENSHOT_SHARING,
                    Settings.TURN_OFF_SCREENSHOT_SHARING, L10n.t("Turn off screenshot sharing"),
                    L10n.t("Stops Tumblr watching for screenshots and offering to save the post as an image."),
                    SettingsIcons.BLOCK);
            patchToggle(ui, context, build, PatchFamily.SKIP_REVIEW_PROMPTS, Settings.SKIP_REVIEW_PROMPTS,
                    L10n.t("Skip review prompts"), L10n.t("Stops the pop-up that asks what you think of the Tumblr "
                        + "app and then asks for a rating or feedback."), SettingsIcons.BLOCK);
            patchToggle(ui, context, build, PatchFamily.HIDE_BLOG_NOTIFICATION_REMINDERS,
                    Settings.HIDE_BLOG_NOTIFICATION_REMINDERS, L10n.t("Hide blog notification reminders"),
                    L10n.t("Hides the pop-up suggesting you turn on notifications for a blog. Your subscriptions and notification settings stay as they are."),
                    SettingsIcons.BELL);
            patchToggle(ui, context, build, PatchFamily.HIDE_GIFT_MESSAGE_POPUPS,
                    Settings.HIDE_GIFT_MESSAGE_POPUPS, L10n.t("Hide gift purchase popups"),
                    L10n.t("Hides the pop-up suggesting you buy a gift for a blog. You can still open gifting yourself."),
                    SettingsIcons.BLOCK);
            patchToggle(ui, context, build, PatchFamily.FIT_FULL_SCREEN_VIDEOS, Settings.FIT_FULL_SCREEN_VIDEOS,
                    L10n.t("Fit full-screen videos"),
                    L10n.t("Shows tall videos whole when you open them full screen, instead of cutting off the sides."),
                    SettingsIcons.INTERFACE);
            patchToggle(ui, context, build, PatchFamily.FULL_SCREEN_STAYS_ON_BLOG, Settings.FULL_SCREEN_STAYS_ON_BLOG,
                    L10n.t("Full screen stays on the blog"),
                    L10n.t("When you open a blog's post full screen, swiping goes on through that blog's posts in order, instead of related posts from elsewhere."),
                    SettingsIcons.INTERFACE);
            patchToggle(ui, context, build, PatchFamily.TAP_TO_PLAY_FEED_VIDEOS, Settings.TAP_TO_PLAY_FEED_VIDEOS,
                    L10n.t("Tap to play feed videos"),
                    L10n.t("Tap a stopped video in your feed to play it right there. Tap it again while it plays to open it full screen."),
                    SettingsIcons.INTERFACE);
            patchToggle(ui, context, build, PatchFamily.HIDE_MORE_POSTS_LIKE_THIS, Settings.HIDE_MORE_POSTS_LIKE_THIS,
                    L10n.t("Hide More posts like this"),
                    L10n.t("Takes the More posts like this grid out from under a post you open, along with its heading."),
                    SettingsIcons.BLOCK);
            patchToggle(ui, context, build, PatchFamily.LINE_BETWEEN_POSTS,
                    Settings.LINE_BETWEEN_POSTS, L10n.t("Line between posts"),
                    L10n.t("Draws a thin line in the gap between posts, so it's easier to see where one ends and the next begins."),
                    SettingsIcons.INTERFACE);
            patchToggle(ui, context, build, PatchFamily.PAUSE_ANIMATED_AVATARS, Settings.PAUSE_ANIMATED_AVATARS,
                    L10n.t("Pause animated avatars"),
                    L10n.t("Shows a still picture for blogs with a moving avatar."), SettingsIcons.INTERFACE);
            patchToggle(ui, context, build, PatchFamily.SQUARE_AVATARS, Settings.SQUARE_AVATARS,
                    L10n.t("Square avatars"),
                    L10n.t("Draws profile pictures as rounded squares instead of circles, the way older Tumblr versions did. "
                        + "Your blog's own avatar shape stays as you set it."), SettingsIcons.INTERFACE);
            // Read each time a name is drawn (NameBadges), so it needs no restart.
            patchToggle(ui, context, build, PatchFamily.HIDE_NAME_BADGES, Settings.HIDE_NAME_BADGES,
                    L10n.t("Hide badges beside names"),
                    L10n.t("Leaves the badges out after blog names in posts, replies and messages. A blog's own page still shows its badges."),
                    SettingsIcons.INTERFACE);
            patchToggle(ui, context, build, PatchFamily.APP_FONT, Settings.APP_FONT, L10n.t("App font"),
                    L10n.t("Replaces Tumblr's own font with your phone's font, or a font file you choose below. Fonts a post's author picked stay as they are."),
                    SettingsIcons.INTERFACE);
            if (build.contains(PatchFamily.APP_FONT)) {
                ui.addPreference(mark(fontFileRow(context), SettingsIcons.INTERFACE));
                ui.addPreference(mark(phoneFontRow(context), SettingsIcons.INTERFACE));
            }
            patchToggle(ui, context, build, PatchFamily.TEXT_SIZE, Settings.TEXT_SIZE, L10n.t("Text size"),
                    L10n.t("Makes Tumblr's text bigger or smaller than your phone's font size makes it. Pick how big below."),
                    SettingsIcons.INTERFACE);
            if (build.contains(PatchFamily.TEXT_SIZE)) ui.addPreference(mark(textSizeRow(context), SettingsIcons.INTERFACE));
            patchToggle(ui, context, build, PatchFamily.MORE_IMAGES_PER_POST, Settings.MORE_IMAGES_PER_POST,
                    L10n.t("More images per post"),
                    L10n.t("Lets you add up to 30 images to a post, as Tumblr's website does, instead of 10."),
                    SettingsIcons.INTERFACE);
            patchToggle(ui, context, build, PatchFamily.FIX_HARD_TO_READ_TEXT, Settings.FIX_HARD_TO_READ_TEXT,
                    L10n.t("Fix hard-to-read text"),
                    L10n.t("Fits the related tags under a trending topic at bigger text sizes, where Tumblr cuts them in half, and keeps the counts under a post on one line, a little smaller when there's no room, so their last digits don't wrap onto a second line. It also shades the box you type in when you search a blog so the words show over a bright header. The row of tabs across the top of a screen grows when their names don't fit."),
                    SettingsIcons.INTERFACE);
            patchToggle(ui, context, build, PatchFamily.PLAIN_POST_TEXT, Settings.PLAIN_POST_TEXT,
                    L10n.t("Plain post text"),
                    L10n.t("Shows post text in the app's font and color instead of the script, serif and chat fonts and the colors its "
                        + "author picked. Links and code stay as they are."), SettingsIcons.INTERFACE);
            patchToggle(ui, context, build, PatchFamily.FILL_READER_NAME, Settings.FILL_READER_NAME,
                    L10n.t("Fill in Y/N"),
                    L10n.t("Shows Y/N in reader-insert fics as the name you set below. Only the screen changes: what you copy, "
                        + "reblog or edit keeps Y/N."), SettingsIcons.INTERFACE);
            if (build.contains(PatchFamily.FILL_READER_NAME)) ui.addPreference(mark(wordListEditor.readerNameRow(context), SettingsIcons.INTERFACE));
            // Explore keeps its screen, so the two bar switches show after a restart. A blog reads its switch as it opens.
            patchToggle(ui, context, build, PatchFamily.DARK_SEARCH_BAR_AND_FOLLOW, Settings.DARK_SEARCH_BAR,
                    L10n.t("Dark search bar"), L10n.t("Turns the white search bar on Explore dark."),
                    SettingsIcons.INTERFACE);
            patchToggle(ui, context, build, PatchFamily.DARK_SEARCH_BAR_AND_FOLLOW, Settings.HIDE_SEARCH_BAR_LABEL,
                    L10n.t("Hide the Search Tumblr label"),
                    L10n.t("Takes the Search Tumblr text off Explore's search bar and leaves the icon."),
                    SettingsIcons.INTERFACE);
            patchToggle(ui, context, build, PatchFamily.DARK_SEARCH_BAR_AND_FOLLOW, Settings.DARK_BLOG_FOLLOW_BUTTON,
                    L10n.t("Dark Follow button on blogs"),
                    L10n.t("Turns the white Follow button at the top of a blog dark."),
                    SettingsIcons.INTERFACE);
            // Read when a screen's theme is made (DarkBackground), so screens already open keep their colors.
            patchToggle(ui, context, build, PatchFamily.DARK_BACKGROUND, Settings.DARK_BACKGROUND,
                    L10n.t("Dark background color"), L10n.t("Makes newly opened Dark Mode screens black, or the dark "
                        + "color picked when patching. Open screens keep their colors until Tumblr restarts."), SettingsIcons.INTERFACE);
            patchToggle(ui, context, build, PatchFamily.DARK_BACKGROUND, Settings.DARK_BACKGROUND_WALLPAPER,
                    L10n.t("Match my wallpaper"), L10n.t("Takes the dark background from your wallpaper's colors in place of "
                        + "the one picked when patching. Needs Android 12 or newer and Dark background color on. "
                        + "A new wallpaper shows after Tumblr restarts."), SettingsIcons.INTERFACE);
            patchToggle(ui, context, build, PatchFamily.DARK_BACKGROUND, Settings.HIDE_BLOG_HEADER_IMAGES,
                    L10n.t("Hide blog header images"), L10n.t("Leaves the picture off the top of a blog's page, yours "
                        + "included, and moves the avatar and name up. The page's color shows there, black with Dark "
                        + "background color on."), SettingsIcons.INTERFACE);
        }
        // The settings entry's own (SettingsEntry), which Pause turns off with the rest: a paused
        // Tumblr gets its whole menu back.
        ui.addPreference(mark(toggle(context, Settings.HIDE_LAUNCHER_SHORTCUT, L10n.t("Hide the HushTumblr shortcut"),
                L10n.t("Takes HushTumblr settings out of the menu that opens when you long-press Tumblr's icon. "
                    + "The Tumblr logo, the Home tab and Tumblr's settings still open this screen.")), SettingsIcons.BLOCK));
        ui.addPreference(mark(toggle(context, Settings.HIDE_PEOPLE_SHORTCUTS, L10n.t("Hide people shortcuts"),
                L10n.t("Takes the people Tumblr adds out of the menu that opens when you long-press Tumblr's icon. "
                    + "They leave the share sheet's suggestions too.")), SettingsIcons.BLOCK));

        if (!Collections.disjoint(build, PatchFamily.PRIVACY_PAGE)) {
            PreferenceCategory privacy = category(screen, L10n.t("Privacy"));
            // The switch covers Tumblr's own tracking flags, so a change gets the shared restart line.
            // The manifest half was set when patching, and the summary says so.
            patchToggle(privacy, context, build, PatchFamily.DISABLE_ANALYTICS, Settings.DISABLE_ANALYTICS,
                    L10n.t("Disable analytics"), L10n.t("Stops Tumblr's own tracking and ad measurement, and keeps "
                        + "LiveRamp's tracker from starting. Crashlytics crash reports stay off while this is on. "
                        + "Firebase and Google's analytics collection stay off until you patch again without it."),
                    SettingsIcons.BLOCK);
            patchToggle(privacy, context, build, PatchFamily.HIDE_ADVERTISING_ID, Settings.HIDE_ADVERTISING_ID,
                    L10n.t("Hide advertising ID"), L10n.t("Tumblr and the ad companies inside it see an empty "
                        + "advertising ID with ad tracking limited, as if you deleted your ad ID in Android "
                        + "settings."), SettingsIcons.BLOCK);
            patchToggle(privacy, context, build, PatchFamily.SANITIZE_SHARING_LINKS, Settings.SANITIZE_SHARING_LINKS,
                    L10n.t("Sanitize sharing links"), L10n.t("Links you share or copy leave out the share tag "
                        + "Tumblr adds to them. They still open the same post."), SettingsIcons.LINKS);
            patchToggle(privacy, context, build, PatchFamily.STRIP_PHOTO_LOCATION, Settings.STRIP_PHOTO_LOCATION,
                    L10n.t("Strip photo location"), L10n.t("JPEG photos you post go up without where they were "
                        + "taken, the camera's serial numbers or its maker notes. They keep their rotation, and the "
                        + "copy on your phone stays as it is."), SettingsIcons.BLOCK);
            if (build.contains(PatchFamily.REMOVE_AD_TRACKING_PERMISSIONS)) {
                privacy.addPreference(info(context, L10n.t("Remove ad tracking permissions"),
                        L10n.t("Tumblr can no longer use Google's ad ID permission or Android's ad services. "
                            + "This was set when you patched. Patch again without it to bring them back.")));
            }
            if (build.contains(PatchFamily.SPOOF_SIGNATURE)) {
                privacy.addPreference(info(context, L10n.t("Spoof signature for Google sign-in"),
                        L10n.t("Tells Android this is the original Tumblr, so Google sign-in can work with "
                            + "Morphe MicroG or the XSpoofSignatures module. Stock Google Play services ignores it. "
                            + "This was set when you patched. Patch again without it to take it out.")));
            }
        }

        // In every build: a patched Tumblr isn't verified for its own links, so Android opens them
        // here only for the addresses selected on the app's Open by default page.
        PreferenceCategory links = category(screen, L10n.t("Links"));
        links.addPreference(mark(supportedLinksRow(context), SettingsIcons.LINKS));
        // An explanation, not a control: the info mark says so, as it does for Version on About.
        links.addPreference(mark(info(context, L10n.t("Selecting links by hand"),
                L10n.t("Android sends tumblr.com links to a patched Tumblr only after you select those addresses "
                    + "for it. Selecting them sends their links here. Your other link settings stay as they are.")),
                SettingsIcons.ABOUT));

        // Only with the patch: Firebase can refuse a patched Tumblr's sign-up for push notifications
        // unless it names Tumblr's own certificate (PushNotifications).
        if (build.contains(PatchFamily.FIX_PUSH_NOTIFICATIONS)
                || build.contains(PatchFamily.FILTER_ACTIVITY_NOTIFICATIONS)) {
            PreferenceCategory notifications = category(screen, L10n.t("Notifications"));
            String activitySummary = L10n.t("Hides these from newly loaded activity pages. Push notifications keep Tumblr's settings.");
            patchToggle(notifications, context, build, PatchFamily.FILTER_ACTIVITY_NOTIFICATIONS,
                    Settings.HIDE_NOTIFICATION_LIKES, L10n.t("Hide likes"), activitySummary, SettingsIcons.BELL);
            patchToggle(notifications, context, build, PatchFamily.FILTER_ACTIVITY_NOTIFICATIONS,
                    Settings.HIDE_NOTIFICATION_REBLOGS, L10n.t("Hide reblog notifications"), activitySummary, SettingsIcons.BELL);
            patchToggle(notifications, context, build, PatchFamily.FILTER_ACTIVITY_NOTIFICATIONS,
                    Settings.HIDE_NOTIFICATION_REPLIES, L10n.t("Hide reply notifications"), activitySummary, SettingsIcons.BELL);
            patchToggle(notifications, context, build, PatchFamily.FILTER_ACTIVITY_NOTIFICATIONS,
                    Settings.HIDE_NOTIFICATION_FOLLOWS, L10n.t("Hide follow notifications"), activitySummary, SettingsIcons.BELL);
            patchToggle(notifications, context, build, PatchFamily.FILTER_ACTIVITY_NOTIFICATIONS,
                    Settings.HIDE_NOTIFICATION_MENTIONS, L10n.t("Hide mention notifications"), activitySummary, SettingsIcons.BELL);
            patchToggle(notifications, context, build, PatchFamily.FILTER_ACTIVITY_NOTIFICATIONS,
                    Settings.HIDE_NOTIFICATION_ASKS, L10n.t("Hide ask notifications"), activitySummary, SettingsIcons.BELL);
            patchToggle(notifications, context, build, PatchFamily.FILTER_ACTIVITY_NOTIFICATIONS,
                    Settings.HIDE_NOTIFICATION_BOOPS, L10n.t("Hide boop notifications"), activitySummary, SettingsIcons.BELL);
            patchToggle(notifications, context, build, PatchFamily.FILTER_ACTIVITY_NOTIFICATIONS, Settings.ACTIVITY_FROM_MUTUALS,
                    L10n.t("Activity only from mutuals"),
                    L10n.t("Hides likes, reblogs, replies, follows, mentions, asks and boops from everyone else. Anonymous asks go "
                        + "too, but they're still in your inbox. The button above the list says when this is on."), SettingsIcons.BELL);
            patchToggle(notifications, context, build, PatchFamily.FILTER_ACTIVITY_NOTIFICATIONS, Settings.HIDE_MUTED_ACTIVITY,
                    L10n.t("Hide activity on muted posts"),
                    L10n.t("Hides likes, reblogs, replies and reactions on posts where you've picked Tumblr's Mute notifications, "
                        + "and on your own posts you've muted locally. By itself, Tumblr's choice only stops push notifications."),
                    SettingsIcons.BELL);
            patchToggle(notifications, context, build, PatchFamily.FIX_PUSH_NOTIFICATIONS, Settings.FIX_PUSH_NOTIFICATIONS,
                    L10n.t("Fix push notifications"),
                    L10n.t("Lets a patched Tumblr sign up for push notifications when Google would turn it away."), SettingsIcons.BELL);
        }

        // In every build: where Tumblr keeps its own controls for what no switch here covers. The
        // rows name each path in Tumblr's own words where the build has them (NativeControls).
        PreferenceCategory tumblr = category(screen, L10n.t("Tumblr's own settings"));
        tumblr.addPreference(mark(info(context, L10n.t("Finding them"),
                L10n.t("Open Tumblr's settings from the gear on your account tab. HushTumblr doesn't change any of "
                    + "these.")), SettingsIcons.ABOUT));
        for (NativeControls.Control control : NativeControls.controls()) {
            tumblr.addPreference(mark(info(context, control.title, NativeControls.summary(context, control)),
                    SettingsIcons.SETTINGS));
        }

        // In every build: the release check is the settings entry's own, not a patch's. Its switch
        // is one Pause turns off, so it sits above the Pause row with the rest.
        PreferenceCategory updates = category(screen, L10n.t("Updates"));
        // Only with the patch, and first: Tumblr's own update check, which answers one of Tumblr's
        // feature flags, so a change gets the shared restart line.
        patchToggle(updates, context, build, PatchFamily.DISABLE_UPDATE_PROMPTS, Settings.DISABLE_UPDATE_PROMPTS,
                L10n.t("Disable update prompts"), L10n.t("Stops Tumblr asking Google Play for a newer Tumblr and "
                    + "showing Play's update prompt."), SettingsIcons.BLOCK);
        updates.addPreference(mark(toggle(context, Settings.CHECK_FOR_RELEASES, L10n.t("Check for new HushTumblr releases"),
                L10n.t("Once a day, when Tumblr starts, checks GitHub for a newer HushTumblr and tells you at "
                    + "the top of these settings. Nothing is downloaded.")), SettingsIcons.BELL));
        updates.addPreference(mark(checkNowRow(context), SettingsIcons.UPDATES));
        updates.addPreference(mark(releaseLink(context, RELEASE_NOTES, L10n.t("Release notes"),
                L10n.t("Read HushTumblr releases on GitHub. Nothing is downloaded here."), RELEASE_NOTES_URL), SettingsIcons.OPENING));
        updates.addPreference(mark(releaseLink(context, UPDATE_INSTRUCTIONS, L10n.t("Update instructions"),
                L10n.t("Open the installation steps on GitHub."), UPDATE_INSTRUCTIONS_URL), SettingsIcons.OPENING));
        ReleaseCheck.watch(this);

        // Named for its rows: the screen's own title already says HushTumblr.
        PreferenceCategory hushtumblr = category(screen, L10n.t("Pause, backup and diagnostics"));
        hushtumblr.addPreference(mark(toggle(context, BaseSettings.PAUSED, L10n.t("Pause HushTumblr"),
                L10n.t("Turns off every HushTumblr switch except Debug logging the next time Tumblr starts. "
                    + "What you chose when you patched stays, and your choices are saved.")), SettingsIcons.PATCHED));
        String stays = PatchFamily.staysWhilePausedSummary(build);
        // Morphe Manager can export the patch choices and the signing key, not these switches.
        hushtumblr.addPreference(mark(new BackupRow(this, context, SettingsBackupPreference.EXPORT,
                L10n.t("Export settings"),
                L10n.t("Save your settings to a file, including word lists and tab order. These choices apply to all "
                        + "accounts in this Tumblr app. Pause, Debug logging and release checks aren't included.")), SettingsIcons.EXPORT));
        hushtumblr.addPreference(mark(new BackupRow(this, context, SettingsBackupPreference.IMPORT,
                L10n.t("Import settings"),
                L10n.t("Choose a settings file. Review each setting's name and old and new values before importing. "
                        + "Your choices apply to all accounts in this Tumblr app.")), SettingsIcons.DOWNLOADS));
        hushtumblr.addPreference(mark(new BackupRow(this, context, SettingsBackupPreference.UNDO,
                L10n.t("Undo import"),
                L10n.t("There's no import to undo.")), SettingsIcons.UPDATES));
        hushtumblr.addPreference(mark(autoExportController.row(context), SettingsIcons.EXPORT));
        // Debug logging also fills the exported report and turns on error toasts (Logger).
        hushtumblr.addPreference(mark(toggle(context, BaseSettings.DEBUG, L10n.t("Debug logging"),
                L10n.t("Record patch activity and show errors for a bug report. Leave off during normal use.")), SettingsIcons.BUG));
        // Both rows come without a title of their own: Hushfeed's gave them one from string
        // resources that Tumblr's APK doesn't have, and untitled they showed as blank rows.
        ExportDiagnosticReportPreference export = new ExportRow(context);
        export.setTitle(L10n.t("Export diagnostic report"));
        export.setSummary(export.destinationSummary());
        hushtumblr.addPreference(mark(export, SettingsIcons.LICENSE));
        ClearLogBufferPreference clear = new ClearRow(context);
        clear.setTitle(L10n.t("Clear diagnostic data"));
        clear.setClearAndUndoSummaries(L10n.t("Clears the saved log and patch check results that a report would "
            + "include."),
                L10n.t("Diagnostic data cleared. Tap again to put it back."));
        hushtumblr.addPreference(mark(clear, SettingsIcons.DELETE));
        // Keep the detailed patch-time exception list after the controls people come here for.
        if (stays != null) hushtumblr.addPreference(mark(info(context, L10n.t(STAYS_WHILE_PAUSED), stays), SettingsIcons.ABOUT));

        PreferenceCategory about = category(screen, L10n.t("About"));
        about.addPreference(mark(info(context, L10n.t("Version"), L10n.f("HushTumblr %1$s on Tumblr %2$s",
                L10n.isolate(Utils.getPatchesReleaseVersion()), L10n.isolate(Utils.getAppVersionName()))), SettingsIcons.ABOUT));
        // Switches live in one application-wide store, while Tumblr can hold several accounts.
        about.addPreference(mark(info(context, L10n.t("Accounts"), L10n.t("Every switch here applies to all the "
                + "accounts in this Tumblr app, not only the one you have open.")), SettingsIcons.ABOUT));

        about.addPreference(mark(new SetupGuidancePreference(context), SettingsIcons.ABOUT));

        // The whole note the main page's notice puts in one line, here for good, Got it or not.
        Row account = new Row(context);
        account.setKey(ABOUT_ACCOUNT);
        account.setTitle(L10n.t("About your Tumblr account"));
        account.setPersistent(false);
        account.setOnPreferenceClickListener(p -> {
            show(new AlertDialog.Builder(context)
                    .setTitle(L10n.t("About your Tumblr account"))
                    .setMessage(SettingsDialog.riskText())
                    .setPositiveButton(L10n.t("OK"), null));
            return true;
        });
        about.addPreference(mark(account, SettingsIcons.ABOUT));

        Row source = new Row(context);
        // Keyed so a link that couldn't open still says where to go after Android rebuilds the screen.
        source.setKey(SOURCE_ROW);
        source.setTitle(L10n.t("Source code and issues"));
        source.setSummary(SOURCE_ADDRESS);
        source.setPersistent(false);
        source.setOnPreferenceClickListener(p -> {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(SOURCE_URL)));
                source.feedback.clear();
            } catch (ActivityNotFoundException | SecurityException missing) {
                // No browser, or none switched on. Uncaught, Android's exception closed Tumblr.
                Logger.printInfo(() -> "No app opened the source code link");
                source.feedback.show(L10n.f("No app on this phone can open the link. The address is %1$s.",
                        L10n.isolate(SOURCE_ADDRESS)), SOURCE_URL);
            }
            return true;
        });
        about.addPreference(mark(source, SettingsIcons.OPENING));

        // Section 7b asks that its notice reach the person using the software, and a file in the
        // repository does not reach them.
        Preference licenses = new Row(context);
        licenses.setTitle(L10n.t("Licenses"));
        licenses.setSummary(L10n.t("GPL-3.0, with the notices of the projects this is built on"));
        licenses.setPersistent(false);
        licenses.setOnPreferenceClickListener(p -> {
            showNotice(context);
            return true;
        });
        about.addPreference(mark(licenses, SettingsIcons.LICENSE));
    }

    /**
     * Straight to one section: two taps reach any section from the top, and Back goes back once to
     * where the list was.
     */
    private Preference jumpRow(Context context) {
        Row row = new Row(context);
        row.setKey("action_jump_to_section");
        row.setPersistent(false);
        row.setTitle(L10n.t("Jump to a section"));
        row.setSummary(L10n.t("Go straight to one group of settings. Back returns to where you were."));
        row.setOnPreferenceClickListener(p -> {
            showSections(context);
            return true;
        });
        return row;
    }

    /** The page's section titles in the order they're on the page; a tap on one goes there. */
    void showSections(Context context) {
        List<Preference> sections = sections();
        CharSequence[] titles = new CharSequence[sections.size()];
        for (int i = 0; i < titles.length; i++) titles[i] = sections.get(i).getTitle();
        show(new AlertDialog.Builder(context)
                .setTitle(L10n.t("Jump to a section"))
                .setItems(titles, (dialog, which) -> jumpTo(sections.get(which)))
                .setNegativeButton(L10n.t("Cancel"), null));
    }

    /**
     * Shows [builder]'s dialog in the screen's colours, and closes it with the page's view. Nothing
     * shows once the view is gone or the activity is finishing: the dialog would come up over a
     * window that's gone. Answers the dialog, or null when none showed.
     */
    @Nullable
    AlertDialog show(AlertDialog.Builder builder) {
        Activity activity = getActivity();
        if (getView() == null || activity == null || activity.isFinishing() || activity.isDestroyed()) return null;
        AlertDialog dialog = builder.show();
        ScreenColors.dialog(dialog);
        shownDialogs.add(dialog);
        dialog.setOnDismissListener(shownDialogs::remove);
        return dialog;
    }

    /** The section headings on the page, in order. */
    List<Preference> sections() {
        List<Preference> sections = new ArrayList<>();
        PreferenceScreen screen = getPreferenceScreen();
        for (int i = 0; screen != null && i < screen.getPreferenceCount(); i++) {
            Preference preference = screen.getPreference(i);
            if (preference instanceof PreferenceCategory) sections.add(preference);
        }
        return sections;
    }

    /**
     * Scrolls [section]'s heading to the top of the list, and remembers where the list was for
     * Back. Looked up in the list's own adapter, so it lands right however the page is flattened.
     */
    boolean jumpTo(Preference section) {
        if (navigation != null) return navigation.open(section);
        ListView list = listView();
        if (list == null || list.getAdapter() == null) return false;
        for (int position = 0; position < list.getAdapter().getCount(); position++) {
            if (list.getAdapter().getItem(position) != section) continue;
            View first = list.getChildAt(0);
            beforeJump = new int[] {list.getFirstVisiblePosition(), first == null ? 0 : first.getTop()};
            list.setSelectionFromTop(position, 0);
            return true;
        }
        return false;
    }

    /** Back after a jump: the list goes back to where it was, once, and the page stays open. */
    boolean backFromJump() {
        if (navigation != null) return navigation.back();
        int[] before = beforeJump;
        if (before == null) return false;
        beforeJump = null;
        ListView list = listView();
        if (list == null) return false;
        list.setSelectionFromTop(before[0], before[1]);
        return true;
    }

    @Nullable
    private ListView listView() {
        View view = getView();
        return view == null ? null : view.findViewById(android.R.id.list);
    }

    /**
     * The first row: whether HushTumblr is on, and why not when it isn't. Paused by safe mode or
     * the marker file, a tap turns it back on from the next start.
     */
    private Preference statusCard(Context context) {
        Row card = new Row(context);
        // Keyed so a Resume that didn't take still says so after Android rebuilds the screen.
        card.setKey(STATUS_CARD);
        card.setPersistent(false);
        boolean paused = HushTumblrPause.isPaused();
        ScreenColors palette = ScreenColors.DEFAULT;
        card.setIcon(SettingsIcons.icon(context, paused ? SettingsIcons.PAUSE : SettingsIcons.PATCHED,
                paused ? palette.summary : palette.heading));
        statusCard = card;
        if (!paused) {
            card.setTitle(L10n.t("HushTumblr is on"));
            card.setSelectable(false);
            showStatus(card, context);
            return card;
        }
        card.setTitle(L10n.t("HushTumblr is paused"));
        showStatus(card, context);
        // A tap acts at once, taking the pause off the next start, and the card says so in words.
        card.actsAtOnce = true;
        card.setOnPreferenceClickListener(p -> {
            resumeFromOverview();
            return true;
        });
        return card;
    }

    void resumeFromOverview() {
        resumeFromOverview(null);
    }

    /**
     * Resume, tapped on [tapped] (a page's pause line) or on the home card when null. What it
     * leaves to do goes under the row that was tapped, which is the one in view.
     */
    void resumeFromOverview(@Nullable Preference tapped) {
        Context context = getContext();
        Preference card = statusCard;
        if (context == null || card == null || hasPendingEdits() || !ownsStatusCard(card)) return;
        Preference said = tapped != null ? tapped : card;
        String saidKey = said.getKey() != null ? said.getKey() : STATUS_CARD;
        clearStatusResults();
        card.setEnabled(false);
        card.setSummary(L10n.t("Saving changes"));
        java.util.concurrent.atomic.AtomicReference<HushTumblrPause.Reason> outcome =
                new java.util.concurrent.atomic.AtomicReference<>(HushTumblrPause.Reason.SWITCH);
        if (!submitEdit(() -> {
            try {
                outcome.set(HushTumblrPause.turnBackOn(context));
            } catch (RuntimeException failure) {
                Logger.printInfo(() -> "HushTumblr resume failed", failure);
            }
        }, () -> {
            String left = null;
            if (outcome.get() == HushTumblrPause.Reason.MARKER_FILE) {
                String file = L10n.isolate(HushTumblrPause.MARKER_FILE_NAME);
                String folder = L10n.isolate(markerFolder(context.getPackageName()));
                left = BaseSettings.PAUSED.savedValue() || BaseSettings.SAFE_MODE.savedValue()
                        ? L10n.f("The file %1$s couldn't be removed. Delete it from %2$s, then tap Resume again.", file, folder)
                        : L10n.f("The file %1$s couldn't be removed. Delete it from %2$s to turn HushTumblr back on.",
                        file, folder);
            } else if (outcome.get() != HushTumblrPause.Reason.NONE) {
                left = L10n.t("Couldn't turn HushTumblr back on. Try again.");
            }
            // The worker has refreshed a replacement page before this owned result runs. What's
            // left to do goes under that page's card, or the next one's.
            if (!ownsStatusCard(card)) {
                if (left != null) unseenResult(saidKey, left);
                return;
            }
            card.setEnabled(true);
            // Show the value actually kept, including a failed write or rollback.
            Preference pause = findPreference(BaseSettings.PAUSED.key);
            if (pause instanceof SwitchPreference) {
                ((SwitchPreference) pause).setChecked(BaseSettings.PAUSED.savedValue());
            }
            // Under the row tapped, where a rebuilt screen keeps it and a toast's two lines can't
            // cut the folder off.
            if (left != null) statusResult(saidKey, left);
            showStatus(card, context);
        })) {
            card.setEnabled(true);
            showStatus(card, context);
            cardResult(said, L10n.t("Couldn't start that. Try again in a moment."));
        }
    }

    /** What a Resume tap left to do, under the card it was tapped on until the next tap. */
    private static void cardResult(@Nullable Preference card, @Nullable String message) {
        SettingsFeedback feedback = card instanceof Row ? ((Row) card).feedback : null;
        if (feedback != null && (message != null || feedback.message() != null)) feedback.show(message);
    }

    /**
     * A new Resume, Pause or Undo answers for itself. Both status rows tell the same pause, so
     * neither keeps the note the last tap left on either.
     */
    void clearStatusResults() {
        forgetUnseen(STATUS_CARD);
        forgetUnseen(SettingsNavigation.PAGE_STATUS);
        cardResult(statusCard, null);
        if (navigation != null) cardResult(navigation.ownRow(SettingsNavigation.PAGE_STATUS), null);
    }

    /**
     * What a Resume left to do, under whichever status row is in view now: the reader may have
     * opened another page while it ran. With neither in view, it waits for the row tapped.
     */
    private void statusResult(String saidKey, String message) {
        for (String key : new String[] {saidKey, STATUS_CARD, SettingsNavigation.PAGE_STATUS}) {
            if (!inView(key)) continue;
            Preference row = STATUS_CARD.equals(key) ? statusCard
                    : navigation != null ? navigation.ownRow(key) : null;
            if (row instanceof Row) {
                cardResult(row, message);
                return;
            }
        }
        unseenResult(saidKey, message);
    }

    private boolean ownsStatusCard(Preference card) {
        if (!isAdded() || getView() == null || statusCard != card) return false;
        if (!(getParentFragment() instanceof SettingsDialog)) return true;
        Dialog dialog = ((SettingsDialog) getParentFragment()).getDialog();
        return dialog != null && dialog.isShowing();
    }

    /**
     * The card's line under its title: this start's state, and the next start's when a change on
     * this screen makes it differ. Pause switched on said "HushTumblr is on" and nothing more,
     * and Pause switched back on after a tap on the card still said it turns back on at restart.
     * A newer release the release check found goes on a line of its own under that, paused or
     * not: a newer release can be the fix for what a pause is working around.
     */
    private void showStatus(Preference card, Context context) {
        boolean pausedNext = HushTumblrPause.pausesNextStart(context);
        String status;
        if (!HushTumblrPause.isPaused()) {
            // The version lives on the About page. Here it pushed the line that matters below it.
            status = pausedNext ? L10n.t("HushTumblr pauses when Tumblr restarts.") : L10n.t("Your switches "
                + "are working.");
        } else if (pausedNext) {
            status = pausedSummary(HushTumblrPause.reason(), context.getPackageName())
                    + " " + L10n.t("Tap to turn it back on.");
        } else {
            status = L10n.t("HushTumblr turns back on when Tumblr restarts.");
        }
        String release = ReleaseCheck.statusLine();
        card.setSummary(release == null ? status : status + "\n" + release);
    }

    /**
     * Asks GitHub for the newest release now, and says what the last try found. The tap is the
     * request for that one check, so it runs with the switch off too.
     */
    private Preference checkNowRow(Context context) {
        Row row = new Row(context);
        row.setKey(CHECK_NOW);
        row.setTitle(L10n.t("Check now"));
        row.setPersistent(false);
        // The tap starts the check and the row says how it went: nothing opens, so no chevron.
        row.actsAtOnce = true;
        row.setSummary(ReleaseCheck.checkNowSummary());
        row.setOnPreferenceClickListener(p -> {
            if (!ReleaseCheck.checkNow()) row.feedback.show(L10n.t("Couldn't start that. Try again in a moment."));
            else row.feedback.clear();
            p.setSummary(ReleaseCheck.checkNowSummary());
            return true;
        });
        checkNowRow = row;
        return row;
    }

    private Preference wordsRow(Context context) {
        return wordListEditor.wordsRow(context);
    }

    private Preference allowedWordsRow(Context context) {
        return wordListEditor.allowedWordsRow(context);
    }

    /**
     * A saving editor can't be closed with Back or a tap outside. Its buttons stay on, as a button
     * switched off lets go of keyboard focus and Android hands it to the next one. Their listeners
     * check the save instead.
     */
    static void setEditorBusy(AlertDialog dialog, boolean busy) {
        dialog.setCancelable(!busy);
        dialog.setCanceledOnTouchOutside(!busy);
    }

    static void noteRestartPending(Map<Setting<?>, Object> previous) {
        recordRestartPendingChanges(previous);
    }

    static String restartMessageText(@Nullable Context context) {
        return String.valueOf(restartMessage(context));
    }

    private Preference fontFileRow(Context context) {
        return appFontController.fontFileRow(context);
    }

    private Preference phoneFontRow(Context context) {
        return appFontController.phoneFontRow(context);
    }

    /**
     * Says [message] under the row with [key], where it stays until that row's next action, or
     * clears it when [message] is null. With the screen closed, the row shows it when settings
     * next opens.
     */
    void rowResult(String key, @Nullable String message) {
        if (message != null) {
            // On this page when it's in view, and otherwise kept for the row's page.
            unseenResult(key, message);
            return;
        }
        UNSEEN_RESULTS.remove(key);
        Preference row = isAdded() ? findPreference(key) : null;
        // Reset to defaults and the page links belong to the navigation, not the preference screen.
        if (row == null && isAdded() && navigation != null) row = navigation.ownRow(key);
        if (row instanceof Row && ((Row) row).feedback.message() != null) ((Row) row).feedback.clear();
    }

    /**
     * Says the change made from the row with [key] was saved and waits for a restart. The note
     * goes under that row, where the reader is, and is read from there once. In the settings screen
     * a row out of view says nothing more, since the green button under the page already shows;
     * only a page without that button says it as a toast.
     */
    void restartOwed(@Nullable String key, String note) {
        // A change the next start makes anyway, like Pause while safe mode already pauses, owes nothing.
        Context context = getContext();
        if (context != null && ReopenSettingsAfterRestart.changesWaiting(context) <= 0) return;
        SettingsFeedback row = isAdded() && key != null && inView(key) ? feedbackFor(key) : null;
        if (row != null) row.show(note);
        else if (navigation == null) Utils.showToastLong(note);
    }

    /** The restart line that follows what an action said about itself, such as a saved file. */
    static String afterResult(String result) {
        return result + "\n" + L10n.t("Restart Tumblr to apply this change.");
    }

    /** Once no change waits for a restart, what each row said about one is done with. */
    private void clearRestartNotes(Context context) {
        boolean nothingWaits = ReopenSettingsAfterRestart.changesWaiting(context) <= 0;
        String alone = String.valueOf(restartMessage(context));
        String after = "\n" + L10n.t("Restart Tumblr to apply this change.");
        Map<SettingsFeedback, String> rows = new java.util.LinkedHashMap<>();
        if (getPreferenceScreen() != null) forEachFeedback(getPreferenceScreen(), (key, feedback) -> rows.put(feedback, key));
        Row own = navigation == null ? null : navigation.ownRow(SettingsNavigation.RESET);
        if (own != null) rows.put(own.feedback, SettingsNavigation.RESET);
        for (Map.Entry<SettingsFeedback, String> row : rows.entrySet()) {
            String said = row.getKey().message();
            if (said == null || !(said.equals(alone) || said.endsWith(after))) continue;
            // A row's own note goes once its change is undone, though another change still waits.
            String waitsOn = restartKeyOf(row.getValue());
            if (nothingWaits || (waitsOn != null && !restartPending.contains(waitsOn))) row.getKey().clear();
        }
    }

    /** The one setting a row's restart note is about, or null for a row that speaks for several. */
    @Nullable
    static String restartKeyOf(@Nullable String rowKey) {
        if (rowKey == null) return null;
        if (FONT_FILE_ROW.equals(rowKey) || PHONE_FONT_ROW.equals(rowKey)) return TextSettings.APP_FONT_FILE.key;
        if (TEXT_SIZE_ROW.equals(rowKey)) return TextSettings.TEXT_SIZE_PERCENT.key;
        return app.hushtumblr.extension.shared.settings.Setting.getSettingFromPath(rowKey) == null ? null : rowKey;
    }

    /**
     * The row that picks how much of a long post Collapse long posts keeps. A tap opens the list of
     * lengths with the saved one marked, and its summary names the one saved.
     */
    private Preference longPostSizeRow(Context context) {
        Row row = new Row(context);
        row.setKey(LONG_POST_SIZE_ROW);
        row.setTitle(L10n.t("Collapsed post length"));
        row.setPersistent(false);
        row.setSummary(longPostSizeSummary(TextSettings.LONG_POST_SIZE.savedValue()));
        row.holdsValue = true;
        row.setOnPreferenceClickListener(p -> {
            showLongPostSizes(context);
            return true;
        });
        return row;
    }

    /** The saved length alone, which sits at the end of the row's title line. */
    private static String longPostSizeSummary(String saved) {
        return longPostSizeShown(saved);
    }

    /** About how much of a long post [size] keeps, read as {@link app.hushtumblr.extension.tumblr.timeline.LongPosts} reads it. */
    static String longPostSizeShown(String size) {
        if (size.equals("5")) return L10n.t("About 5 lines");
        if (size.equals("10")) return L10n.t("About 10 lines");
        if (size.equals("20")) return L10n.t("About half a screen");
        if (size.equals("80")) return L10n.t("About two screens");
        return L10n.t("About a screen");
    }

    /** Where [saved] sits in [sizes]. One its row never offers reads as [fallback], the default. */
    static int choiceOf(List<String> sizes, String saved, String fallback) {
        int at = sizes.indexOf(saved);
        return at >= 0 ? at : sizes.indexOf(fallback);
    }

    /**
     * Shows [labels] as a list where one is marked, [marked]. A pick closes the list and hands its
     * place to [picked]. Cancel and a tap outside change nothing. Answers the list, or null when
     * none showed.
     */
    @Nullable
    AlertDialog showChoices(Context context, CharSequence title, CharSequence[] labels, int marked, IntConsumer picked) {
        return show(new AlertDialog.Builder(context)
                .setTitle(title)
                .setSingleChoiceItems(labels, marked, (dialog, which) -> {
                    dialog.dismiss();
                    picked.accept(which);
                })
                .setNegativeButton(L10n.t("Cancel"), null));
    }

    /** The lengths as a list, shortest first, with the saved one marked. A pick saves it at once. */
    @Nullable
    AlertDialog showLongPostSizes(Context context) {
        List<String> sizes = TextSettings.LONG_POST_SIZES;
        CharSequence[] labels = new CharSequence[sizes.size()];
        for (int i = 0; i < labels.length; i++) labels[i] = longPostSizeShown(sizes.get(i));
        int marked = choiceOf(sizes, TextSettings.LONG_POST_SIZE.savedValue(), TextSettings.LONG_POST_SIZE.defaultValue);
        return showChoices(context, L10n.t("Collapsed post length"), labels, marked, which -> saveLongPostSize(sizes.get(which)));
    }

    /** Saves [size] as the collapsed length. The new summary shows once the save is done. */
    private void saveLongPostSize(String size) {
        rowResult(LONG_POST_SIZE_ROW, null);
        boolean[] saved = new boolean[1];
        if (!submitEdit(() -> {
            try {
                synchronized (app.hushtumblr.extension.shared.settings.Setting.class) {
                    saved[0] = SettingsBackup.saveText(TextSettings.LONG_POST_SIZE, size);
                }
            } catch (SettingsBackup.Rejected | RuntimeException failure) {
                Logger.printInfo(() -> "Could not save the collapsed post length: " + failure.getClass().getSimpleName());
            }
        }, () -> {
            if (!saved[0]) rowResult(LONG_POST_SIZE_ROW, L10n.t("Couldn't save the length. Try again."));
        })) {
            rowResult(LONG_POST_SIZE_ROW, L10n.t("Couldn't start that. Try again in a moment."));
        }
    }

    /** Empties the list Dim seen posts keeps, at once. Until another post is seen, the next tap brings it back. */
    private static Preference clearSeenRow(Context context) {
        Row row = new Row(context);
        row.setKey(CLEAR_SEEN_POSTS);
        row.setTitle(L10n.t("Clear seen posts"));
        row.setPersistent(false);
        row.actsAtOnce = true;
        showSeen(row);
        row.setOnPreferenceClickListener(p -> {
            SeenPosts.clearOrPutBack();
            showSeen(row);
            return true;
        });
        return row;
    }

    private static void showSeen(Preference row) {
        int count = SeenPosts.remembered();
        boolean back = SeenPosts.canPutBack();
        row.setSummary(back ? L10n.t("Seen posts cleared. Tap again to put them back.") : count == 0 ? L10n.t("Nothing to clear yet.")
                : L10n.f("Forgets the %1$s posts this phone has marked as seen.", NumberFormat.getIntegerInstance().format(count)));
        row.setEnabled(back || count > 0);
    }

    /** Empties the list Mark posts you already reblogged keeps, at once. Until another reblog, the next tap brings it back. */
    private static Preference clearRebloggedRow(Context context) {
        Row row = new Row(context);
        row.setKey(CLEAR_REBLOGGED_POSTS);
        row.setTitle(L10n.t("Forget reblogged posts"));
        row.setPersistent(false);
        row.actsAtOnce = true;
        showReblogged(row);
        row.setOnPreferenceClickListener(p -> {
            RebloggedPosts.clearOrPutBack();
            showReblogged(row);
            return true;
        });
        return row;
    }

    private static void showReblogged(Preference row) {
        int count = RebloggedPosts.remembered();
        boolean back = RebloggedPosts.canPutBack();
        row.setSummary(back ? L10n.t("Reblogged posts forgotten. Tap again to put them back.") : count == 0 ? L10n.t("Nothing to clear yet.")
                : L10n.f("Forgets the %1$s posts this phone has marked as reblogged.", NumberFormat.getIntegerInstance().format(count)));
        row.setEnabled(back || count > 0);
    }

    /** The row that picks the tab Start on another tab opens. A tap lists them with the saved one marked. */
    private Preference startTabRow(Context context) {
        Row row = new Row(context);
        row.setKey(START_TAB_ROW);
        row.setTitle(L10n.t("Start tab"));
        row.setPersistent(false);
        row.setSummary(startTabSummary(TextSettings.START_TAB_CHOICE.savedValue()));
        row.holdsValue = true;
        row.setOnPreferenceClickListener(p -> {
            showStartTabs(context);
            return true;
        });
        return row;
    }

    /** The saved tab alone, which sits at the end of the row's title line. */
    private static String startTabSummary(String saved) {
        return startTabShown(saved);
    }

    /** The tab [saved] names. One its row never offers reads as the default. */
    static String startTabShown(String saved) {
        return tabLabel(TextSettings.START_TABS.contains(saved) ? saved : TextSettings.START_TAB_CHOICE.defaultValue);
    }

    /** The tabs as a list, with the saved one marked. A pick saves it at once. */
    @Nullable
    AlertDialog showStartTabs(Context context) {
        List<String> tabs = TextSettings.START_TABS;
        CharSequence[] labels = new CharSequence[tabs.size()];
        for (int i = 0; i < labels.length; i++) labels[i] = tabLabel(tabs.get(i));
        int marked = choiceOf(tabs, TextSettings.START_TAB_CHOICE.savedValue(), TextSettings.START_TAB_CHOICE.defaultValue);
        return showChoices(context, L10n.t("Start tab"), labels, marked, which -> saveStartTab(tabs.get(which)));
    }

    /** Saves [tab] as the start tab. The new summary shows once the save is done. */
    private void saveStartTab(String tab) {
        rowResult(START_TAB_ROW, null);
        boolean[] saved = new boolean[1];
        if (!submitEdit(() -> {
            try {
                synchronized (app.hushtumblr.extension.shared.settings.Setting.class) {
                    saved[0] = SettingsBackup.saveText(TextSettings.START_TAB_CHOICE, tab);
                }
            } catch (SettingsBackup.Rejected | RuntimeException failure) {
                Logger.printInfo(() -> "Could not save the start tab: " + failure.getClass().getSimpleName());
            }
        }, () -> {
            if (!saved[0]) rowResult(START_TAB_ROW, L10n.t("Couldn't save the tab. Try again."));
        })) {
            rowResult(START_TAB_ROW, L10n.t("Couldn't start that. Try again in a moment."));
        }
    }

    /**
     * The row that picks how big Text size makes Tumblr's text. A tap opens the list of sizes with
     * the saved one marked, and its summary names the one saved. While the switch is on, a new
     * size waits for a restart, so every screen draws at one size.
     */
    private Preference textSizeRow(Context context) {
        Row row = new Row(context);
        row.setKey(TEXT_SIZE_ROW);
        row.setTitle(L10n.t("Size"));
        row.setPersistent(false);
        row.setSummary(textSizeSummary(TextSettings.TEXT_SIZE_PERCENT.savedValue()));
        row.holdsValue = true;
        row.setOnPreferenceClickListener(p -> {
            showTextSizes(context);
            return true;
        });
        return row;
    }

    /** The saved percentage alone, as the list of sizes names it, at the end of the row's title line. */
    private static String textSizeSummary(String saved) {
        return textSizeShown(saved);
    }

    /** The size [saved] names as the phone writes a percentage. One its row never offers reads as the default. */
    static String textSizeShown(String saved) {
        String size = TextSettings.TEXT_SIZES.contains(saved) ? saved : TextSettings.TEXT_SIZE_PERCENT.defaultValue;
        TextSize.Scale scale = TextSize.Scale.fromFile(size);
        return scale == null ? size : scale.label();
    }

    /** The sizes as a list, smallest first, with the saved one marked. A pick saves it at once. */
    @Nullable
    AlertDialog showTextSizes(Context context) {
        List<String> sizes = TextSettings.TEXT_SIZES;
        CharSequence[] labels = new CharSequence[sizes.size()];
        for (int i = 0; i < labels.length; i++) labels[i] = textSizeShown(sizes.get(i));
        int marked = choiceOf(sizes, TextSettings.TEXT_SIZE_PERCENT.savedValue(), TextSettings.TEXT_SIZE_PERCENT.defaultValue);
        return showChoices(context, L10n.t("Text size"), labels, marked, which -> saveTextSize(sizes.get(which)));
    }

    /** Saves [size] as the text size. With the switch on, the restart it waits for is said under the row. */
    private void saveTextSize(String size) {
        rowResult(TEXT_SIZE_ROW, null);
        boolean[] saved = new boolean[1];
        if (!submitEdit(() -> {
            try {
                synchronized (app.hushtumblr.extension.shared.settings.Setting.class) {
                    String before = TextSettings.TEXT_SIZE_PERCENT.persistedValue();
                    saved[0] = SettingsBackup.saveText(TextSettings.TEXT_SIZE_PERCENT, size);
                    if (saved[0] && Settings.TEXT_SIZE.savedValue()) {
                        recordRestartPendingChanges(Collections.singletonMap(TextSettings.TEXT_SIZE_PERCENT, before));
                    }
                }
            } catch (SettingsBackup.Rejected | RuntimeException failure) {
                Logger.printInfo(() -> "Could not save the text size: " + failure.getClass().getSimpleName());
            }
        }, () -> {
            if (!saved[0]) {
                rowResult(TEXT_SIZE_ROW, L10n.t("Couldn't save the size. Try again."));
                return;
            }
            if (!isAdded()) return;
            if (restartPending.contains(TextSettings.TEXT_SIZE_PERCENT.key)) {
                restartOwed(TEXT_SIZE_ROW, String.valueOf(restartMessage(getContext())));
            }
            onRestartPendingChanged();
        })) {
            rowResult(TEXT_SIZE_ROW, L10n.t("Couldn't start that. Try again in a moment."));
        }
    }

    private Preference tabOrderRow(Context context) {
        return tabOrderEditor.row(context);
    }

    static void placeUnderList(AlertDialog dialog, View region) {
        TabOrderEditor.placeUnderList(dialog, region);
    }

    static String tabOrderSummary(String saved) {
        return TabOrderEditor.summary(saved);
    }

    static String tabsShown(String saved) {
        return TabOrderEditor.tabsShown(saved);
    }

    static String tabLabel(String name) {
        return TabOrderEditor.tabLabel(name);
    }

    static String wordsSummary(String saved) {
        return WordListEditor.summary(saved);
    }

    static String wordsShown(List<String> words) {
        return WordListEditor.shown(words);
    }

    /** Fixed project pages. Neither a release's body nor its html_url can choose the destination. */
    private Preference releaseLink(Context context, String key, String title, String summary, String url) {
        Row row = new Row(context);
        row.setKey(key);
        row.setTitle(title);
        row.setSummary(summary);
        row.setPersistent(false);
        row.setOnPreferenceClickListener(ignored -> {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
                row.feedback.clear();
            } catch (ActivityNotFoundException | SecurityException missing) {
                Logger.printInfo(() -> "No app opened the release help link");
                String address = url.substring(url.indexOf("://") + 3);
                row.feedback.show(L10n.f("No app on this phone can open the link. The address is %1$s.",
                        L10n.isolate(address)), url);
            }
            return true;
        });
        return row;
    }

    /**
     * What Android says about sending Tumblr's web addresses here, and the way to its page for
     * them (Morphe Manager #1028). The page opens over Tumblr, so the row reads the state again
     * on the way back.
     */
    private Preference supportedLinksRow(Context context) {
        Row row = new Row(context);
        row.setKey(SUPPORTED_LINKS);
        row.setTitle(L10n.t("Supported links"));
        row.setPersistent(false);
        row.setSummary(SupportedLinks.summary(SupportedLinks.read(context)));
        row.setOnPreferenceClickListener(p -> {
            openLinkSettings(context, row);
            return true;
        });
        return row;
    }

    private void showSupportedLinks() {
        if (getPreferenceScreen() == null) return;
        Preference row = findPreference(SUPPORTED_LINKS);
        if (row != null) row.setSummary(SupportedLinks.summary(SupportedLinks.read(row.getContext())));
    }

    private void openLinkSettings(Context context, Row owner) {
        for (Intent page : SupportedLinks.settingsIntents(context)) {
            try {
                startActivity(page);
                owner.feedback.clear();
                return;
            } catch (ActivityNotFoundException | SecurityException missing) {
                // A phone without Open by default still has the app's own page, which leads there.
            }
        }
        Logger.printInfo(() -> "No settings page opened for supported links");
        owner.feedback.show(L10n.t("Android's settings for this app didn't open. Open App info from Tumblr's icon, "
                + "then Open by default."));
    }

    /**
     * A switch whose change waits for a restart: the card says what the next start brings, and the
     * green button comes or goes. With nothing left waiting, the rows' restart notes go.
     */
    @Override
    protected void onRestartPendingChanged() {
        Preference card = statusCard;
        Context context = getContext();
        if (card != null && context != null) showStatus(card, context);
        if (navigation != null) navigation.restartChanged();
        if (context != null) clearRestartNotes(context);
    }

    /**
     * Reset to defaults at the end of a category's page: every switch and choice on [category]
     * goes back to the value it started with, at once and with no dialog, and Undo on the bar
     * under the page brings each one back. Pause, diagnostics, word lists, the tab order, a
     * picked font and backups stay as they are. The save runs on the settings worker in one
     * commit, as a tap on a switch does. Ported from HushGram's resetPage() (GPL-3.0), modified
     * for HushTumblr, 2026.
     */
    void resetPage(PreferenceCategory category) {
        if (getContext() == null || category == null) return;
        if (hasPendingEdits()) {
            // A switch is still saving. Its own save would land after this one and undo part of it.
            rowResult(SettingsNavigation.RESET, L10n.t("Couldn't start that. Try again in a moment."));
            return;
        }
        rowResult(SettingsNavigation.RESET, null);
        Map<Setting<?>, Object> wanted = new LinkedHashMap<>();
        for (int i = 0; i < category.getPreferenceCount(); i++) {
            Setting<?> setting = resetSetting(category.getPreference(i));
            if (setting != null) wanted.put(setting, setting.defaultValue);
        }
        Map<Setting<?>, Object> before = new LinkedHashMap<>();
        boolean[] failed = {false};
        boolean accepted = submitEdit(() -> {
            try {
                before.putAll(saveValues(wanted));
            } catch (java.io.IOException | RuntimeException failure) {
                failed[0] = true;
                Logger.printInfo(() -> "Reset to defaults failed", failure);
            }
        }, () -> {
            if (isAdded()) {
                refreshSwitches();
                updateUIAvailability();
                onRestartPendingChanged();
            }
            if (failed[0]) {
                rowResult(SettingsNavigation.RESET, String.valueOf(preferenceChangeRecoveredMessage(getContext())));
                return;
            }
            if (before.isEmpty()) {
                rowResult(SettingsNavigation.RESET, L10n.t("Everything here is already at its default."));
                return;
            }
            SettingsDialog host = getParentFragment() instanceof SettingsDialog ? (SettingsDialog) getParentFragment() : null;
            if (host != null && isAdded()) {
                host.showUndo(L10n.t("Settings on this page are back to their defaults."), () -> undoReset(before));
            }
        });
        if (!accepted) rowResult(SettingsNavigation.RESET, L10n.t("Couldn't start that. Try again in a moment."));
    }

    /** Undo on the bar after Reset to defaults: every value the reset changed comes back. */
    void undoReset(Map<Setting<?>, Object> before) {
        if (hasPendingEdits()) {
            rowResult(SettingsNavigation.RESET, L10n.t("Couldn't start that. Try again in a moment."));
            return;
        }
        boolean[] failed = {false};
        boolean accepted = submitEdit(() -> {
            try {
                saveValues(before);
            } catch (java.io.IOException | RuntimeException failure) {
                failed[0] = true;
                Logger.printInfo(() -> "Undo of Reset to defaults failed", failure);
            }
        }, () -> {
            if (isAdded()) {
                refreshSwitches();
                updateUIAvailability();
                onRestartPendingChanged();
            }
            if (failed[0]) rowResult(SettingsNavigation.RESET, String.valueOf(preferenceChangeRecoveredMessage(getContext())));
        });
        if (!accepted) rowResult(SettingsNavigation.RESET, L10n.t("Couldn't start that. Try again in a moment."));
    }

    /**
     * The setting Reset to defaults puts back for [row], or null for one it leaves alone: a switch,
     * or the Start tab, Collapsed post length and Text size choices. Pause and the diagnostic switches stay.
     */
    @Nullable
    static Setting<?> resetSetting(Preference row) {
        if (LONG_POST_SIZE_ROW.equals(row.getKey())) return TextSettings.LONG_POST_SIZE;
        if (START_TAB_ROW.equals(row.getKey())) return TextSettings.START_TAB_CHOICE;
        if (SAVE_FOLDER_ROW.equals(row.getKey())) return TextSettings.SAVE_FOLDER;
        if (TEXT_SIZE_ROW.equals(row.getKey())) return TextSettings.TEXT_SIZE_PERCENT;
        if (!(row instanceof TwoStatePreference) || !row.hasKey()) return null;
        Setting<?> setting = Setting.getSettingFromPath(row.getKey());
        if (!(setting instanceof BooleanSetting) || setting == BaseSettings.PAUSED
                || setting.key.startsWith("morphe_")) {
            return null;
        }
        return setting;
    }

    /**
     * Saves each of [values] that holds something else, in one commit, notes a restart for the
     * changed ones that need one, and answers what each changed one held before. Call on a worker.
     *
     * @throws java.io.IOException when the commit didn't land. Nothing is noted then, and the store
     *                             keeps what {@link Setting#saveAll} could put back.
     */
    static Map<Setting<?>, Object> saveValues(Map<Setting<?>, Object> values) throws java.io.IOException {
        synchronized (Setting.class) {
            Map<Setting<?>, Object> changes = new LinkedHashMap<>();
            Map<Setting<?>, Object> before = new LinkedHashMap<>();
            for (Map.Entry<Setting<?>, Object> value : values.entrySet()) {
                Setting<?> setting = value.getKey();
                if (setting == null || value.getValue() == null) continue;
                Object was = setting.persistedValue();
                if (value.getValue().equals(was)) continue;
                changes.put(setting, value.getValue());
                before.put(setting, was);
            }
            if (changes.isEmpty()) return before;
            Setting.saveAll(changes);
            AbstractPreferenceFragment.recordRestartPendingChanges(before);
            return before;
        }
    }

    /**
     * Why this start runs paused, what a pause does and doesn't reach, and that nothing the reader
     * saved has changed.
     */
    static String pausedSummary(HushTumblrPause.Reason reason, String packageName) {
        String why;
        switch (reason) {
            case CRASH_LOOP:
                // Only a crash, a native crash or a hang counts toward safe mode (HushTumblrPause).
                why = L10n.t("Tumblr crashed or froze within a minute of starting three times in a row, so "
                        + "HushTumblr paused itself.");
                break;
            case MARKER_FILE:
                why = L10n.f("A file named %1$s in %2$s paused HushTumblr.",
                        L10n.isolate(HushTumblrPause.MARKER_FILE_NAME), L10n.isolate(markerFolder(packageName)));
                break;
            default:
                why = L10n.t("You paused HushTumblr.");
                break;
        }
        return why + " " + L10n.t("Every switch but Debug logging acts as if it were off, and what was set when you "
                + "patched stays in. Your settings stay as they are.");
    }

    /**
     * Where the marker file goes, the way a file manager shows it: the app's own files folder, not
     * the folder above it, which is the one a person finds first.
     */
    static String markerFolder(String packageName) {
        return "Android/data/" + packageName + "/files";
    }

    /** Opens the Ko-fi page, or says no app here can, as Source code and issues does. */
    static void openSupport(Context context, SettingsFeedback feedback) {
        openLink(context, SUPPORT_URL, feedback);
    }

    /**
     * Opens [url] in a browser, in a task of its own, or says under the row that no app here can,
     * with the address to type in elsewhere.
     */
    static void openLink(Context context, String url, SettingsFeedback feedback) {
        try {
            context.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))
                    .addCategory(Intent.CATEGORY_BROWSABLE)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            feedback.clear();
        } catch (ActivityNotFoundException | SecurityException missing) {
            // No browser, or none switched on. Uncaught, Android's exception closed Tumblr.
            Logger.printInfo(() -> "No app opened the link " + url);
            String address = url.substring(url.indexOf(':') + 3);
            feedback.show(L10n.f("No app on this phone can open the link. The address is %1$s.",
                    L10n.isolate(address)), url);
        }
    }

    /**
     * The theme every row and dialog on this screen is built with, over Tumblr's own: dark
     * Material, which the black page reads on whatever the host activity's theme is.
     */
    public static Context themed(Context base) {
        // Tumblr omits supportsRtl. Only views built for this screen opt in; the host stays intact.
        ApplicationInfo settingsInfo = new ApplicationInfo(base.getApplicationInfo());
        settingsInfo.flags |= ApplicationInfo.FLAG_SUPPORTS_RTL;
        return new ContextThemeWrapper(base, ScreenColors.THEME) {
            @Override public ApplicationInfo getApplicationInfo() { return settingsInfo; }
        };
    }

    /** The recovery page draws on the same page as the rows, so it gets the same theme. */
    @Override
    protected Context pageContext(Activity activity) {
        return themed(activity);
    }

    @Override
    protected ErrorActionStyler errorActionStyler() {
        return ScreenColors::recoveryAction;
    }

    @Override
    protected void styleInitializationMessage(View row) {
        ScreenColors.recoveryMessage(row);
    }

    private static PreferenceCategory category(PreferenceScreen screen, String title) {
        PreferenceCategory category = new Heading(screen.getContext());
        category.setTitle(title);
        screen.addPreference(category);
        return category;
    }

    private void patchToggle(PreferenceCategory category, Context context, Set<PatchFamily> build,
                                    PatchFamily family, BooleanSetting setting, String title, String summary, String icon) {
        if (build.contains(family)) {
            category.addPreference(mark(toggle(context, setting, title, family.coverageSummary(summary)), icon));
        }
    }

    private SwitchPreference toggle(Context context, BooleanSetting setting, String title, String summary) {
        SwitchPreference preference = new Toggle(context, this, setting);
        preference.setKey(setting.key);
        preference.setTitle(title);
        preference.setSummary(summary);
        return preference;
    }

    /**
     * Gives [row] its icon. A category's rows start with their names and don't draw it
     * ({@link ScreenColors#paintRow}); Export and Import show theirs as the main page's grey glyph.
     */
    private static Preference mark(Preference row, String icon) {
        row.setIcon(SettingsIcons.icon(row.getContext(), icon, ScreenColors.DEFAULT.heading));
        return row;
    }

    private static Preference info(Context context, String title, String summary) {
        Preference preference = new Row(context);
        preference.setTitle(title);
        preference.setSummary(summary);
        preference.setSelectable(false);
        preference.setPersistent(false);
        return preference;
    }

    /**
     * Lets a row's title and summary wrap to as many lines as they need. Android draws a row's
     * title on one line and cuts its summary at ten, and at 200% text size the paused card, the
     * Pause row and the list of what Pause can't reach ran past ten lines and lost their ends.
     */
    static void showAllText(View row) {
        TextView title = row.findViewById(android.R.id.title);
        if (title != null) {
            title.setSingleLine(false);
            title.setMaxLines(Integer.MAX_VALUE);
        }
        TextView summary = row.findViewById(android.R.id.summary);
        if (summary != null) summary.setMaxLines(Integer.MAX_VALUE);
    }

    /** A section title, which a screen reader announces as a heading so a reader can jump between sections. */
    static final class Heading extends PreferenceCategory {
        Heading(Context context) {
            super(context);
        }

        @Override
        protected void onBindView(View view) {
            super.onBindView(view);
            markHeading(view);
            showAllText(view);
            ScreenColors.heading(view);
        }
    }

    /** A row of text, which a screen reader calls a button when a tap does something. */
    static final class Row extends Preference implements ImmediateAction {
        final SettingsFeedback feedback = new SettingsFeedback(this::notifyChanged);
        /** Set on a row whose tap does what it says at once, which then goes without a chevron. */
        boolean actsAtOnce;
        /** Set on a row whose line is the choice it holds, shown at the end of the title's line when short. */
        boolean holdsValue;
        /**
         * What the row is for, on Report a problem under the main page's categories. While it's the
         * summary it goes behind the row's "?", so the row is its title alone (the 2026-12-28
         * review). A line put there later shows as before.
         */
        @Nullable CharSequence explained;

        Row(Context context) {
            super(context);
        }

        @Override
        public boolean actsOnTap() {
            return actsAtOnce;
        }

        @Override
        protected void onBindView(View view) {
            super.onBindView(view);
            showAllText(view);
            ScreenColors.row(view, this);
            view.setAccessibilityDelegate(isSelectable() ? new RowSemantics(this, Button.class) : null);
            feedback.bind(view);
            // A row of choices with a picture (Size, Collapsed post length) gets a "?" for it; its
            // summary names the saved choice, so it stays in sight. Report a problem keeps what it's
            // for behind its "?". Others are put back as drawn.
            boolean behind = explained != null && TextUtils.equals(explained, getSummary());
            DescriptionInfo.bind(view, behind ? getSummary() : null, getKey());
        }
    }

    static final class ManageMuteRow extends RootPostMutePreference {
        ManageMuteRow(Context context) {
            super(context);
        }

        @Override
        protected void onBindView(View view) {
            super.onBindView(view);
            showAllText(view);
            ScreenColors.row(view, this);
            view.setAccessibilityDelegate(new RowSemantics(this, Button.class));
        }
    }

    @Override protected void onNonPersistentPreferenceChanged(String key) {
        if (!settingImportInProgress) scheduleSavedChangeRefresh();
    }

    /** A switch row, which a screen reader calls a switch and reads as on or off. */
    static final class Toggle extends SwitchPreference {
        /** A save that failed or never started, said under the switch until its next flip. */
        final SettingsFeedback feedback = new SettingsFeedback(this::notifyChanged);
        private final HushTumblrPreferenceFragment owner;
        private final BooleanSetting setting;
        private boolean saving;
        private boolean available = true;

        Toggle(Context context, HushTumblrPreferenceFragment owner, BooleanSetting setting) {
            super(context);
            this.owner = owner;
            this.setting = setting;
            // Framework persistence uses apply(), whose default cleanup then commits on the UI
            // thread. Keep the visible value until our durable save and rollback have finished.
            setPersistent(false);
            setChecked(setting.savedValue());
            setOnPreferenceChangeListener((preference, value) -> {
                if (!(value instanceof Boolean) || saving || !isEnabled() || !ownsVisibleRow()) return false;
                CharSequence summary = getSummary();
                if (feedback.message() != null) feedback.clear();
                forgetUnseen(getKey());
                // The Pause switch answers for the pause, so what the last Resume said is done with.
                if (setting == BaseSettings.PAUSED) owner.clearStatusResults();
                saving = true;
                super.setEnabled(false);
                setSummary(L10n.t("Saving the setting"));
                boolean[] success = {false};
                boolean accepted = submitEdit(() -> {
                    boolean saved = false;
                    try {
                        synchronized (app.hushtumblr.extension.shared.settings.Setting.class) {
                            boolean before = setting.persistedValue();
                            saved = setting.save((Boolean) value);
                            if (saved) recordRestartPendingChanges(Collections.singletonMap(setting, before));
                        }
                        // The launcher icon's menu follows its two switches now, on this worker.
                        if (saved) SettingsEntry.switchSaved(setting, getContext());
                    } catch (RuntimeException failure) {
                        Logger.printInfo(() -> "Settings switch save failed", failure);
                    }
                    success[0] = saved;
                }, () -> {
                    saving = false;
                    setSummary(summary);
                    super.setEnabled(available);
                    if (!success[0]) {
                        String failed = String.valueOf(owner.preferenceChangeRecoveredMessage(getContext()));
                        // Under the switch when its page is in view. Closed settings, or another
                        // page, show the saved value and say this under it once it's back.
                        unseenResult(getKey(), failed);
                    }
                    if (!ownsVisibleRow()) return;
                    setChecked(setting.savedValue());
                    owner.updateUIAvailability();
                    owner.onRestartPendingChanged();
                    if (success[0] && restartPending.contains(setting.key)) {
                        owner.restartOwed(getKey(), String.valueOf(restartMessage(getContext())));
                    }
                });
                if (!accepted) {
                    saving = false;
                    setSummary(summary);
                    super.setEnabled(available);
                    feedback.show(L10n.t("Couldn't start that. Try again in a moment."));
                }
                return false;
            });
        }

        @Override public void setEnabled(boolean enabled) {
            available = enabled;
            super.setEnabled(enabled && !saving);
        }

        /** While the switch's save runs, its summary says so in place of its own. */
        boolean isSaving() { return saving; }

        @Override public void setChecked(boolean checked) {
            if (!saving) super.setChecked(checked);
        }

        private boolean ownsVisibleRow() {
            if (!owner.isAdded() || owner.findPreference(getKey()) != this) return false;
            if (!(owner.getParentFragment() instanceof SettingsDialog)) return true;
            Dialog dialog = ((SettingsDialog) owner.getParentFragment()).getDialog();
            return dialog != null && dialog.isShowing();
        }

        @Override
        protected void onBindView(View view) {
            super.onBindView(view);
            showAllText(view);
            ScreenColors.row(view, this);
            TumblrSees.paint(view, this);
            view.setAccessibilityDelegate(new RowSemantics(this, Switch.class));
            // The row says it's a switch and whether it's on, so the switch drawn in it said both
            // again ("on, Switch, Hide ads, ... ON, Switch").
            View drawn = view.findViewById(android.R.id.switch_widget);
            if (drawn != null) drawn.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            feedback.bind(view);
            // The description waits behind a "?" after the title. A save in progress, and a row
            // that can't be used yet, keep their line in view, since it says what's happening. A
            // switch waiting on another one says which under its title, its description behind the "?".
            if (!isEnabled() && ScreenColors.restingLine(this) != getSummary()) {
                DescriptionInfo.bindResting(view, getSummary(), getKey());
            } else {
                DescriptionInfo.bind(view, isSaving() || !isEnabled() ? null : getSummary(), getKey());
            }
        }
    }

    /** A tap starts the next report or clear, which says its own result, so the last one goes. */
    static void clearsResultOnTap(Preference row, SettingsFeedback feedback) {
        Preference.OnPreferenceClickListener tap = row.getOnPreferenceClickListener();
        row.setOnPreferenceClickListener(tapped -> {
            if (feedback.message() != null) feedback.clear();
            forgetUnseen(row.getKey());
            return tap == null || tap.onPreferenceClick(tapped);
        });
    }

    final class ExportRow extends ExportDiagnosticReportPreference {
        final SettingsFeedback feedback = new SettingsFeedback(this::notifyChanged);

        ExportRow(Context context) {
            super(context);
            clearsResultOnTap(this, feedback);
        }

        /** The two choices as cards, each saying what it does under its name. */
        @Override
        protected ListAdapter choices(Context dialogContext) {
            ScreenColors colors = ScreenColors.DEFAULT;
            return new ChoiceCards(colors,
                    new CharSequence[]{L10n.t(getContext(), "Copy quick report"),
                            L10n.t(getContext(), "Save full report")},
                    new CharSequence[]{L10n.t(getContext(), "Copy a short report to the clipboard."),
                            fullReportSummary()});
        }

        /**
         * The screen's colours, before the dialog is shown so its first layout measures them. The
         * cards bring their own spacing and press ripple, so the list draws no divider and no
         * highlight of its own over them.
         */
        @Override
        protected void onDialogCreated(AlertDialog dialog) {
            shownDialogs.add(dialog);
            ListView list = dialog.getListView();
            if (list != null) {
                list.setDivider(null);
                list.setSelector(new ColorDrawable(Color.TRANSPARENT));
            }
            ScreenColors.dialog(dialog);
        }

        @Override
        protected void onDialogDismissed(AlertDialog dialog) {
            shownDialogs.remove(dialog);
        }

        @Override
        protected void onBindView(View view) {
            super.onBindView(view);
            showAllText(view);
            ScreenColors.row(view, this);
            view.setAccessibilityDelegate(new RowSemantics(this, Button.class));
            feedback.bind(view);
        }
    }

    static final class ClearRow extends ClearLogBufferPreference {
        final SettingsFeedback feedback = new SettingsFeedback(this::notifyChanged);

        ClearRow(Context context) {
            super(context);
            clearsResultOnTap(this, feedback);
        }

        @Override
        protected void onBindView(View view) {
            super.onBindView(view);
            showAllText(view);
            ScreenColors.row(view, this);
            view.setAccessibilityDelegate(new RowSemantics(this, Button.class));
            feedback.bind(view);
        }
    }

    /** Export settings or Import settings. */
    static final class BackupRow extends SettingsBackupPreference {
        BackupRow(HushTumblrPreferenceFragment page, Context context, int action, String title, String summary) {
            super(page, context, action, title, summary);
        }

        /**
         * What Export or Import does goes behind the row's "?" while it's the whole line, so the
         * main page's bottom rows are their names alone (the 2026-12-28 review). A run's line or
         * result shows under the title as before.
         */
        @Override
        protected void onBindView(View view) {
            super.onBindView(view);
            showAllText(view);
            ScreenColors.row(view, this);
            view.setAccessibilityDelegate(new RowSemantics(this, Button.class));
            boolean behind = action() != UNDO && isEnabled() && TextUtils.equals(restingSummary(), getSummary());
            DescriptionInfo.bind(view, behind ? getSummary() : null, getKey());
        }
    }

    /**
     * Tells a screen reader [view] is a heading, so it can jump between them. Android 8 has no
     * heading flag to set, so there the title is read as ordinary text; calling for the flag
     * anyway would end the screen with NoSuchMethodError.
     */
    static void markHeading(View view) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) view.setAccessibilityHeading(true);
    }

    /**
     * What a screen reader hears about a row a tap acts on. The list itself gives such a row its
     * place and a click action and no role, and the switch drawn in a switch row can't take
     * focus, so on its own a switch row said neither that it was a switch nor whether it was on.
     * A double tap goes through the list, the way a tap does, so the preference's own click runs.
     */
    static final class RowSemantics extends View.AccessibilityDelegate {
        private final Preference preference;
        private final Class<? extends View> role;

        RowSemantics(Preference preference, Class<? extends View> role) {
            this.preference = preference;
            this.role = role;
        }

        @Override
        public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
            super.onInitializeAccessibilityNodeInfo(host, info);
            AbsListView list = listOf(host);
            int position = list == null ? AdapterView.INVALID_POSITION : list.getPositionForView(host);
            if (position != AdapterView.INVALID_POSITION) {
                list.onInitializeAccessibilityNodeInfoForItem(host, position, info);
            }
            info.setClassName(role.getName());
            if (preference instanceof TwoStatePreference) {
                info.setCheckable(true);
                info.setChecked(((TwoStatePreference) preference).isChecked());
            }
            if (preference.isEnabled() && !info.getActionList().contains(AccessibilityNodeInfo.AccessibilityAction.ACTION_CLICK)) {
                info.setClickable(true);
                info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_CLICK);
            }
        }

        @Override
        public void onInitializeAccessibilityEvent(View host, AccessibilityEvent event) {
            super.onInitializeAccessibilityEvent(host, event);
            // The click event is what a screen reader answers a double tap with, so it carries the
            // state the tap left.
            event.setClassName(role.getName());
            if (preference instanceof TwoStatePreference) {
                event.setChecked(((TwoStatePreference) preference).isChecked());
            }
        }

        @Override
        public boolean performAccessibilityAction(View host, int action, Bundle arguments) {
            AbsListView list = listOf(host);
            if (action == AccessibilityNodeInfo.ACTION_CLICK && list != null && preference.isEnabled()) {
                int position = list.getPositionForView(host);
                if (position != AdapterView.INVALID_POSITION) {
                    return list.performItemClick(host, position, list.getItemIdAtPosition(position));
                }
            }
            return super.performAccessibilityAction(host, action, arguments);
        }

        @Nullable
        private static AbsListView listOf(View row) {
            return row.getParent() instanceof AbsListView ? (AbsListView) row.getParent() : null;
        }
    }

    /**
     * The notice itself stays in English, as the licence texts it carries are: a translation of
     * the GPL is not the licence.
     */
    private void showNotice(Context context) {
        TextView text = new TextView(context);
        // NOTICE is hard-wrapped for a source file. Reflow prose on a narrow screen while keeping
        // blank lines, headings, lists and the generated notice itself intact.
        String notice = LicenseNotice.TEXT.replaceAll("(?<=[\\p{L}.,;])\\n(?=\\p{L})", " ")
                .replaceAll("(?m)^(  .+?) {2,}(https?://[^\\n]+)$", "$1\n$2\n");
        ScreenColors colors = ScreenColors.DEFAULT;
        text.setText(noticeForScreen(notice, colors.title));
        text.setTextIsSelectable(true);
        text.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        text.setBreakStrategy(Layout.BREAK_STRATEGY_HIGH_QUALITY);
        int pad = Math.round(16 * context.getResources().getDisplayMetrics().density);
        text.setPadding(pad, pad, pad, pad);
        text.setLineSpacing(Math.round(2 * context.getResources().getDisplayMetrics().density), 1.04f);
        ScrollView scroll = new ScrollView(context);
        scroll.addView(text);
        text.setTextColor(colors.summary);
        text.setLinkTextColor(colors.heading);
        Linkify.addLinks(text, Linkify.WEB_URLS);
        show(new AlertDialog.Builder(context)
                .setTitle(L10n.t("Licenses"))
                .setView(scroll)
                .setPositiveButton(L10n.t("OK"), null));
    }

    /**
     * NOTICE marks its headings with a line of = or - under them, which reads as a heading in a
     * text file and as a row of symbols on a phone. The heading turns bold and the rule goes, and
     * so does a rule standing alone between notices, since the blank lines already part them.
     */
    static CharSequence noticeForScreen(String notice, int headingColor) {
        Matcher heading = Pattern.compile("(?m)^(\\S[^\\n]*)\\n[=-]{3,}$").matcher(notice);
        SpannableStringBuilder shown = new SpannableStringBuilder();
        int at = 0;
        while (heading.find()) {
            shown.append(notice, at, heading.start());
            int start = shown.length();
            shown.append(heading.group(1));
            shown.setSpan(new StyleSpan(Typeface.BOLD), start, shown.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            shown.setSpan(new ForegroundColorSpan(headingColor), start, shown.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            at = heading.end();
        }
        shown.append(notice, at, notice.length());
        for (Matcher rule = Pattern.compile("(?m)^[=-]{3,}\\n").matcher(shown); rule.find(); rule.reset(shown)) {
            shown.delete(rule.start(), rule.end());
        }
        for (Matcher gap = Pattern.compile("\\n{4,}").matcher(shown); gap.find(); gap.reset(shown)) {
            shown.replace(gap.start(), gap.end(), "\n\n\n");
        }
        return shown;
    }

    @Override
    protected CharSequence initializationErrorTitle(@Nullable Context context) {
        return L10n.t(context, "HushTumblr settings couldn't open");
    }
}
