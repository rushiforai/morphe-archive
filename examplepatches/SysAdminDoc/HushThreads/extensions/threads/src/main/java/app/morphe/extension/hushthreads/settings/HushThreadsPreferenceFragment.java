/*
 * Forked from https://github.com/SysAdminDoc/Hushfacebook at a788c516 (GPL-3.0),
 * modified for HushThreads (Threads), 2026.
 *
 * Copyright 2026 Hushfacebook contributors
 * https://github.com/SysAdminDoc/Hushfacebook
 *
 * Built on SysAdminDoc/hushfeed (GPL-3.0).
 *
 * The risk notice, the ? that keeps a switch's description in a sheet and the red "Meta can see
 * this." lines follow HushGram's settings screen (https://github.com/SysAdminDoc/HushGram,
 * HushgramPreferenceFragment.java).
 */
package app.morphe.extension.hushthreads.settings;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.preference.EditTextPreference;
import android.preference.ListPreference;
import android.preference.Preference;
import android.preference.PreferenceCategory;
import android.preference.PreferenceScreen;
import android.preference.SwitchPreference;
import android.preference.TwoStatePreference;
import android.text.Layout;
import android.text.util.Linkify;
import android.util.TypedValue;
import android.view.ContextThemeWrapper;
import android.view.View;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.AbsListView;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import app.morphe.extension.hushthreads.coexist.FamilySignatureTrust;
import app.morphe.extension.hushthreads.download.SaveFolder;
import app.morphe.extension.hushthreads.theme.CustomFont;
import app.morphe.extension.shared.L10n;
import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.settings.BaseSettings;
import app.morphe.extension.shared.settings.BooleanSetting;
import app.morphe.extension.shared.settings.HushThreadsPause;
import app.morphe.extension.shared.settings.Setting;
import app.morphe.extension.shared.settings.preference.AbstractPreferenceFragment;
import app.morphe.extension.shared.settings.preference.ClearLogBufferPreference;
import app.morphe.extension.shared.settings.preference.ExportDiagnosticReportPreference;
import app.morphe.extension.shared.settings.preference.ImmediateAction;
import app.morphe.extension.shared.settings.preference.LogBufferManager;

/**
 * The preference list, built in code rather than from an XML resource so the bundle adds no
 * resources to Threads. A switch appears only when its patch is in this build
 * ({@link PatchFamily}), but for the settings entry's own ({@link PatchFamily#ENTRY_SWITCHES}),
 * which every build has; a patch that works entirely at patch time gets a line saying so, and what
 * Pause can't reach is listed under the Pause switch. Switches are keyed by their setting, which is
 * how the shared fragment keeps them in sync with stored values. Every word is read from
 * {@link L10n} in the phone's language; the product names and the address stay as they are.
 */
@SuppressWarnings("deprecation")
public final class HushThreadsPreferenceFragment extends AbstractPreferenceFragment
        implements ReleaseCheck.Listener {
    /** The repository as a link, and as a person reads it. ExtensionHostsTest reads the link. */
    static final String SOURCE_URL = "https://github.com/SysAdminDoc/HushThreads";
    static final String SOURCE_ADDRESS = SOURCE_URL.substring(SOURCE_URL.indexOf("://") + 3);
    /** Where Support HushThreads goes: the maintainer's Ko-fi page. */
    static final String SUPPORT_URL = "https://ko-fi.com/X8K126YVER";
    static final String SUPPORT_ADDRESS = SUPPORT_URL.substring(SUPPORT_URL.indexOf("://") + 3);
    /** The key of Support HushThreads, the settings home page's last row. It stores nothing. */
    static final String SUPPORT = "action_support_hushthreads";
    /** The English of the row listing what Pause can't reach, and its key in {@link L10n}. */
    static final String STAYS_WHILE_PAUSED = "Stays in while paused";
    /** The Check now row's key. It stores nothing: no setting has this name. */
    static final String CHECK_NOW = "action_check_for_release";
    /** The Supported links row's key. It stores nothing either. */
    static final String SUPPORTED_LINKS = "action_supported_links";
    /** The overview row naming omitted default patches. It stores nothing. */
    static final String MISSING_DEFAULTS = "action_missing_default_patches";
    /** About your account under About, which opens the whole warning. It stores nothing. */
    static final String ABOUT_ACCOUNT = "action_about_your_account";
    /** Threads' help page on a disabled or suspended profile and how to ask for a review. */
    static final String SUSPENDED_HELP_URL = "https://help.instagram.com/494292066734215";
    static final String SUSPENDED_HELP_ADDRESS = SUSPENDED_HELP_URL.substring(SUSPENDED_HELP_URL.indexOf("://") + 3);

    /** Thrown by the next initialize() and then cleared: how a test reaches the recovery page. */
    static volatile RuntimeException failNextInitialization;

    /**
     * Thrown by the next onAttach() and then cleared: a page that fails inside the dialog's
     * transaction, before initialize() and so before it could show its own recovery.
     */
    static volatile RuntimeException failNextAttachment;

    /** The first row, which says whether HushThreads runs now and whether the next start changes that. */
    @Nullable
    private Preference statusCard;

    /** The switches for the ways into these settings, on the Pause page. */
    @Nullable
    private WaysIn ways;
    /**
     * Export settings and Import settings, which the Pause, backup and diagnostics category holds.
     * The main page shows them at its bottom too, on one card.
     */
    private final List<Preference> backupRows = new ArrayList<>();

    /** The row that asks GitHub for the newest release now, and says what the last try found. */
    @Nullable
    private Preference checkNowRow;

    /** Where a settings file waiting on the person's answer is kept across the page being rebuilt. */
    static final String PENDING_IMPORT_STATE = "hushthreads_pending_import";

    /**
     * A settings file that was read and waits on the person's answer, as
     * {@link SettingsBackup.Snapshot#toBundle()} wrote it, or null.
     */
    @Nullable
    Bundle pendingImport;

    /** The preview of {@link #pendingImport} while it's on screen. */
    @Nullable
    AlertDialog importPreview;

    /** Where the last export or import's outcome is kept across the page being rebuilt. */
    static final String BACKUP_OUTCOME_STATE = "hushthreads_backup_outcome";
    static final String BACKUP_OUTCOME_ACTION_STATE = "hushthreads_backup_outcome_action";

    /**
     * How the last export or import ended, shown under the row it started from until another
     * starts, or null; {@link #backupOutcomeAction} says which row.
     */
    @Nullable
    String backupOutcome;
    int backupOutcomeAction;

    /** The page's other dialogs that may still be on screen, including the report chooser. */
    private final List<Dialog> shownDialogs = new ArrayList<>();
    /** The Saved posts list opened last. */
    @Nullable private Dialog savedPosts;

    /**
     * Where the list was before the last section jump, as its first visible position and that row's
     * top, which Back goes back to once; null when there's been no jump since.
     */
    @Nullable
    int[] beforeJump;

    @Nullable
    SettingsNavigation navigation;

    /** The saves listed in Downloads, or null when this build has no save patch. */
    @Nullable
    SaveSettingsRows.Saves saves;

    @Override
    public void onActivityCreated(Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        // The complete model remains usable as a standalone preference page. The dialog adds
        // its navigation shell only after the framework has bound that model to the list.
        if (getParentFragment() instanceof SettingsDialog && !sections().isEmpty()) {
            navigation = new SettingsNavigation(this, (SettingsDialog) getParentFragment(), savedInstanceState);
        }
    }

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        RuntimeException fault = failNextAttachment;
        if (fault != null) {
            failNextAttachment = null;
            throw fault;
        }
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        if (savedInstanceState != null) {
            pendingImport = savedInstanceState.getBundle(PENDING_IMPORT_STATE);
            backupOutcome = savedInstanceState.getString(BACKUP_OUTCOME_STATE);
            backupOutcomeAction = savedInstanceState.getInt(BACKUP_OUTCOME_ACTION_STATE);
        }
        super.onCreate(savedInstanceState);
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
            // Room under the last row, which scrolls through it, so the row clears the gesture bar.
            int room = Math.round(24 * getResources().getDisplayMetrics().density);
            list.setClipToPadding(false);
            list.setPaddingRelative(list.getPaddingStart(), list.getPaddingTop(), list.getPaddingEnd(), room);
            // The header over the list slides up under the bar as the rows scroll.
            if (getParentFragment() instanceof SettingsDialog) ((SettingsDialog) getParentFragment()).followList(list);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        SettingsBackupPreference.onPageResumed(this);
        showSupportedLinks();
        if (saves != null) saves.resume(getContext());
    }

    @Override
    public void onPause() {
        if (saves != null) saves.pause();
        super.onPause();
    }

    @Override
    public void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (pendingImport != null) outState.putBundle(PENDING_IMPORT_STATE, pendingImport);
        if (backupOutcome != null) {
            outState.putString(BACKUP_OUTCOME_STATE, backupOutcome);
            outState.putInt(BACKUP_OUTCOME_ACTION_STATE, backupOutcomeAction);
        }
        if (navigation != null) navigation.save(outState);
    }

    @Override
    public void onDestroyView() {
        // The preview is drawn over this page's window. It stays unanswered, and the page that
        // replaces this one shows it again.
        SettingsBackupPreference.closePreview(this);
        // The page's other dialogs are drawn over its window too, and would outlive it.
        for (Dialog dialog : new ArrayList<>(shownDialogs)) dialog.dismiss();
        shownDialogs.clear();
        ReleaseCheck.unwatch(this);
        if (navigation != null) navigation.close();
        navigation = null;
        super.onDestroyView();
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
     * The file picker's answer, when the page asked from this fragment because SettingsFilePicker
     * isn't in Threads' manifest. Android finds this page by the name the framework gave it when
     * the picker was opened. Threads drops fragment state from an activity it rebuilds, so a page
     * rebuilt while the picker was up has another name and never gets the answer.
     */
    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        SettingsBackupPreference.onResult(this, requestCode, resultCode, data);
    }

    /** Shows what the switches are saved as, after an import wrote them. */
    void refreshSwitches() {
        updateUIToSettingValues();
    }

    /** The shared fragment enables each row it syncs, and the last way in stays greyed out. */
    @Override
    protected void updatePreferenceAvailability(Preference pref, Setting<?> setting) {
        super.updatePreferenceAvailability(pref, setting);
        if (ways != null && ways.has(pref)) ways.refresh();
    }

    @Override
    protected void initialize() {
        RuntimeException fault = failNextInitialization;
        if (fault != null) {
            failNextInitialization = null;
            throw fault;
        }
        // Loads the switches before the shared fragment syncs them to the screen.
        Settings.HIDE_ADS.get();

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

        if (build.contains(PatchFamily.HIDE_ADS) || build.contains(PatchFamily.HIDE_SUGGESTED_USERS)
                || build.contains(PatchFamily.HIDE_INTEREST_PROMPTS) || build.contains(PatchFamily.HIDE_LIVE_CHATS) || build.contains(PatchFamily.HIDE_REPOSTS)
                || build.contains(PatchFamily.HIDE_AI_LABELED_POSTS)
                || build.contains(PatchFamily.HIDE_META_AI)
                || build.contains(PatchFamily.HIDE_TRENDS)
                || build.contains(PatchFamily.HIDE_ACTIVITY_SUGGESTIONS)
                || build.contains(PatchFamily.RETURN_REFRESH) || build.contains(PatchFamily.VIDEO_AUTOPLAY)
                || build.contains(PatchFamily.VIDEO_LOOPING)
                || build.contains(PatchFamily.MAX_IMAGE_QUALITY) || build.contains(PatchFamily.SWIPE_TO_SEARCH)) {
            PreferenceCategory feed = category(screen, L10n.t("Feed"));
            if (build.contains(PatchFamily.HIDE_ADS)) feed.addPreference(toggle(context, Settings.HIDE_ADS, L10n.t("Hide ads"),
                    L10n.t("Sponsored posts come out of For you, Following and the posts you open before Threads "
                            + "shows them, so no gap is left.")));
            if (build.contains(PatchFamily.HIDE_SUGGESTED_USERS)) {
                feed.addPreference(toggle(context, Settings.HIDE_SUGGESTED_USERS, L10n.t("Hide suggested users"),
                        L10n.t("Removes the cards that suggest accounts to follow, in your feed and on "
                                + "profiles. Normal posts and reposts stay.")));
                feed.addPreference(toggle(context, Settings.HIDE_SEARCH_SUGGESTIONS,
                        L10n.t("Hide follow suggestions in Search"),
                        L10n.t("Takes the Follow suggestions row off the Search screen. Your searches and topics stay.")));
                feed.addPreference(toggle(context, Settings.HIDE_SUGGESTED_THREADS,
                        L10n.t("Hide suggested threads"),
                        L10n.t("Takes the suggested threads off the bottom of a post you open. The post and its replies stay.")));
            }
            if (build.contains(PatchFamily.HIDE_INTEREST_PROMPTS)) {
                // Read each time Threads draws a post, so no restart line.
                feed.addPreference(toggle(context, Settings.HIDE_INTEREST_PROMPTS,
                        L10n.t("Hide interest prompts"),
                        L10n.t("Takes away the cards that ask if you're interested in a post, or if search "
                                + "results were relevant. Nothing is answered for you.")));
            }
            if (build.contains(PatchFamily.HIDE_LIVE_CHATS)) {
                feed.addPreference(toggle(context, Settings.HIDE_LIVE_CHATS,
                        L10n.t("Hide live chats"),
                        L10n.t("Live Chats cards come out of your feed before Threads shows them, leaving "
                                + "ordinary posts untouched.")));
            }
            if (build.contains(PatchFamily.HIDE_REPOSTS)) {
                // Read for each page Threads loads, so no restart line.
                feed.addPreference(toggle(context, Settings.HIDE_REPOSTS, L10n.t("Hide reposts"),
                        L10n.t("Reposts come out of For you and Following, every one or only those by the "
                                + "accounts below. Original posts and quotes stay.")));
                EditTextPreference accounts = CommentSettingsRows.repostAccountsRow(context);
                feed.addPreference(accounts);
                accounts.setDependency(Settings.HIDE_REPOSTS.key);
            }
            if (build.contains(PatchFamily.HIDE_AI_LABELED_POSTS)) {
                // Read for each page Threads loads, so no restart line.
                feed.addPreference(toggle(context, Settings.HIDE_AI_LABELED_POSTS, L10n.t("Hide AI-labeled posts"),
                        L10n.t("Posts with an AI label, and reposts of them, come out of For you and "
                                + "Following. One nobody labeled still shows.")));
            }
            if (build.contains(PatchFamily.HIDE_META_AI)) {
                // Read each time Threads draws or builds one, so no restart line.
                feed.addPreference(toggle(context, Settings.HIDE_META_AI, L10n.t("Hide Meta AI"),
                        L10n.t("Takes away Ask Meta AI in search, in an empty inbox, on a post's page and in "
                                + "a post's menu. Search, your messages and the post stay as they are.")));
            }
            if (build.contains(PatchFamily.HIDE_TRENDS)) {
                // The ticker and the welcome card are fetched as the feed starts, so this one asks for a restart.
                feed.addPreference(toggle(context, Settings.HIDE_TRENDS, L10n.t("Hide trends and promo cards"),
                        L10n.t("Takes the trends ticker and the welcome card off the top of For you, and trending topic "
                                + "cards out of your feed. Restart Threads to see the change.")));
            }
            if (build.contains(PatchFamily.HIDE_ACTIVITY_SUGGESTIONS)) {
                // Read each time Activity loads, so no restart line.
                feed.addPreference(toggle(context, Settings.HIDE_ACTIVITY_SUGGESTIONS, L10n.t("Hide Activity suggestions"),
                        L10n.t("Takes accounts to follow and suggested threads out of your Activity list. Likes, "
                                + "replies, follows and requests stay. Pull down in Activity to see the change.")));
            }
            if (build.contains(PatchFamily.RETURN_REFRESH)) {
                feed.addPreference(toggle(context, Settings.BLOCK_RETURN_REFRESH,
                        L10n.t("Keep feed position on return"),
                        L10n.t("Returning to Threads within ten minutes keeps your place. Pull to refresh still works.")));
                SwitchPreference noLimit = toggle(context, Settings.RETURN_REFRESH_NO_LIMIT,
                        L10n.t("No time limit"),
                        L10n.t("With the switch above on, your place stays however long you're away. Pull to refresh and a fresh start still load new posts."));
                feed.addPreference(noLimit);
                noLimit.setDependency(Settings.BLOCK_RETURN_REFRESH.key);
            }
            if (build.contains(PatchFamily.VIDEO_AUTOPLAY)) {
                feed.addPreference(toggle(context, Settings.DISABLE_VIDEO_AUTOPLAY, L10n.t("Tap to play videos"),
                        L10n.t("Videos in your feed wait for a tap instead of playing as you scroll.")));
            }
            if (build.contains(PatchFamily.VIDEO_LOOPING)) {
                feed.addPreference(toggle(context, Settings.DISABLE_VIDEO_LOOPING, L10n.t("Play videos once"),
                        L10n.t("Videos stop at the end instead of starting over.")));
            }
            if (build.contains(PatchFamily.MAX_IMAGE_QUALITY)) {
                feed.addPreference(toggle(context, Settings.MAX_IMAGE_QUALITY, L10n.t("Full size photos"),
                        L10n.t("Photos load at the largest size Threads has, not one picked for your screen. They look sharper and use more data.")));
            }
            if (build.contains(PatchFamily.SWIPE_TO_SEARCH)) {
                feed.addPreference(toggle(context, Settings.DISABLE_SWIPE_TO_SEARCH, L10n.t("No swipe into Search"),
                        L10n.t("A sideways swipe on your feed no longer slides into Search. The Search button still opens it. "
                            + "Restart Threads to see the change.")));
            }
        }

        if (build.contains(PatchFamily.SANITIZE_SHARING_LINKS) || build.contains(PatchFamily.EXTERNAL_BROWSER)
                || build.contains(PatchFamily.DISABLE_ANALYTICS) || build.contains(PatchFamily.SCREENSHOT_DETECTION)
                || build.contains(PatchFamily.STRIP_PHOTO_METADATA) || build.contains(PatchFamily.SPOOF_SIM_REGION)
                || build.contains(PatchFamily.DONT_SAVE_RECENT_SEARCHES) || build.contains(PatchFamily.HIDE_TYPING)
                || build.contains(PatchFamily.HIDE_SEEN)) {
            PreferenceCategory privacy = category(screen, L10n.t("Privacy"));
            if (build.contains(PatchFamily.SANITIZE_SHARING_LINKS)) {
                privacy.addPreference(toggle(context, Settings.SANITIZE_SHARING_LINKS,
                        L10n.t("Remove tracking from shared links"),
                        L10n.t("Takes tracking tags such as xmt and slof off the post links you copy or share. A short "
                                + "share link becomes the post's own link.")));
                ShareDomainRow website = ShareDomainRow.create(context);
                privacy.addPreference(website);
                website.setDependency(Settings.SANITIZE_SHARING_LINKS.key);
            }
            if (build.contains(PatchFamily.EXTERNAL_BROWSER)) {
                privacy.addPreference(toggle(context, Settings.OPEN_LINKS_EXTERNALLY,
                        L10n.t("Open links in your browser"),
                        L10n.t("Links you tap open in your browser or the site's app, skipping Threads' link "
                            + "tracking. Threads and Instagram pages still open in Threads.")));
            }
            if (build.contains(PatchFamily.DISABLE_ANALYTICS)) {
                privacy.addPreference(toggle(context, Settings.DISABLE_ANALYTICS, L10n.t("Stop analytics uploads"),
                        L10n.t("Stops most usage reports from reaching Meta. Some may still get through. Turn this "
                            + "off to send them as before.")));
                int mask = SettingsStatus.analyticsAddressMask();
                String coverage;
                if (mask <= 0 || (mask & ~15) != 0) {
                    coverage = L10n.t("This build didn't record which report types it covers. Patch again to see "
                        + "them.");
                } else {
                    List<String> matched = new ArrayList<>();
                    List<String> missing = new ArrayList<>();
                    String[] kinds = {"PIGEON", "DEFAULT", "MQTT", "NATIVE"};
                    for (int i = 0; i < kinds.length; i++) {
                        ((mask & (1 << i)) != 0 ? matched : missing).add(kinds[i]);
                    }
                    String found = L10n.isolate(String.join(", ", matched));
                    String absent = missing.isEmpty() ? L10n.t("none") : L10n.isolate(String.join(", ", missing));
                    coverage = L10n.f("Blocked: %1$s. Not found in this build: %2$s.", found, absent);
                }
                privacy.addPreference(info(context, L10n.t("Analytics address coverage"), coverage));
            }
            if (build.contains(PatchFamily.SCREENSHOT_DETECTION)) {
                privacy.addPreference(toggle(context, Settings.DISABLE_SCREENSHOT_DETECTION,
                        L10n.t("Hide screenshots from Threads"),
                        L10n.t("Threads isn't told when you take a screenshot, so it can't log it or react to it.")));
            }
            if (build.contains(PatchFamily.STRIP_PHOTO_METADATA)) {
                privacy.addPreference(toggle(context, Settings.STRIP_PHOTO_METADATA,
                        L10n.t("Remove location from photos"),
                        L10n.t("Photos you post go up without the GPS location and camera details saved in them. "
                            + "The picture itself doesn't change.")));
            }
            if (build.contains(PatchFamily.SPOOF_SIM_REGION)) {
                privacy.addPreference(toggle(context, Settings.SPOOF_SIM_REGION, L10n.t("Spoof SIM region"),
                        L10n.t("Threads sees your SIM and network as the region picked below. Meta can still go by "
                            + "your connection and your account. Restart Threads to see the change.")));
                privacy.addPreference(SimRegionRows.regionRow(context));
            }
            if (build.contains(PatchFamily.DONT_SAVE_RECENT_SEARCHES)) {
                // Read on each search, so no restart line.
                privacy.addPreference(toggle(context, Settings.DONT_SAVE_RECENT_SEARCHES,
                        L10n.t("Don't save recent searches"),
                        L10n.t("Accounts and words you search for stay out of your Recent list, in Search and in "
                            + "messages. Searches already there stay until you clear them.")));
            }
            if (build.contains(PatchFamily.HIDE_TYPING)) {
                // Read each time you start typing, so no restart line.
                privacy.addPreference(toggle(context, Settings.HIDE_TYPING, L10n.t("Hide that you're typing"),
                        L10n.t("The people you're chatting with don't see when you're typing. You still see when "
                            + "they type.")));
            }
            if (build.contains(PatchFamily.HIDE_SEEN)) {
                // Read for each receipt, so no restart line.
                privacy.addPreference(toggle(context, Settings.HIDE_SEEN, L10n.t("Hide that you've seen messages"),
                        L10n.t("People don't see that you've seen their messages. You still see when they've seen "
                            + "yours. A chat you've read can show as unread again later.")));
            }
        }

        boolean filtersReplies = build.contains(PatchFamily.FILTER_COMMENTS);
        boolean filtersFeed = build.contains(PatchFamily.FILTER_FEED_POSTS);
        if (filtersReplies || filtersFeed) {
            PreferenceCategory comments = category(screen, L10n.t("Comments"));
            // Read for each page Threads loads, so its summary carries no restart line.
            SwitchPreference feed = !filtersFeed ? null : toggle(context, Settings.FILTER_FEED_POSTS,
                    L10n.t("Filter feed posts"),
                    L10n.t("Posts in For you and Following that match your blocked words and domains are left "
                        + "out before Threads shows them. The posts that stay keep their order."));
            if (filtersReplies) {
                comments.addPreference(toggle(context, Settings.FILTER_COMMENTS, L10n.t("Filter comments"),
                        L10n.t("Replies matching the patterns below are left out of a post's replies, so a "
                            + "spam reply never shows. A reply and the replies shown under it are checked and left "
                            + "out as one. Normal replies keep their order.")));
            } else {
                comments.addPreference(feed);
            }
            EditTextPreference patterns = CommentSettingsRows.patternsRow(context);
            comments.addPreference(patterns);
            if (filtersReplies) {
                SwitchPreference links = toggle(context, Settings.HIDE_COMMENT_LINKS,
                        L10n.t("Hide comments with links"),
                        L10n.t("Replies with a web link are left out, whatever the patterns say. "
                            + "Add a bare site name such as shopee.vn as a pattern."));
                comments.addPreference(links);
                links.setDependency(Settings.FILTER_COMMENTS.key);
                if (feed != null) comments.addPreference(feed);
            }
            // The list grays out with the one switch that reads it. With both, it stays open, since
            // either can be on without the other, and search finds it by either patch's name.
            if (filtersReplies != filtersFeed) {
                patterns.setDependency((filtersReplies ? Settings.FILTER_COMMENTS : Settings.FILTER_FEED_POSTS).key);
            } else {
                SettingsNavigation.sharedBy(patterns, PatchFamily.FILTER_COMMENTS, PatchFamily.FILTER_FEED_POSTS);
            }
        }

        saves = null;
        if (build.contains(PatchFamily.SAVE_MEDIA)) {
            PreferenceCategory downloads = category(screen, L10n.t("Downloads"));
            // The saved videos and what their text files kept, read from this phone only.
            Row gallery = new Row(context);
            gallery.setKey("hushthreads_saved_posts");
            gallery.setTitle(L10n.t("Saved posts"));
            gallery.setSummary(L10n.t("Open saved videos and their comments."));
            gallery.setPersistent(false);
            gallery.setOnPreferenceClickListener(p -> {
                // A second quick tap lands before the first one's window is up.
                if (savedPosts == null || !savedPosts.isShowing()) savedPosts = SavedPostsGallery.show(context, this);
                return true;
            });
            downloads.addPreference(mark(gallery, SettingsIcons.DOWNLOADS));
            downloads.addPreference(toggle(context, Settings.SAVE_MEDIA, L10n.t("Save photos and videos"),
                    L10n.t("Adds Save to a post's menu. A post with several photos or videos saves them all. Off or "
                        + "paused, you get Threads' normal menu.")));
            // Every save reads it, so it's here above the quality it keeps within.
            downloads.addPreference(toggle(context, Settings.DOWNLOAD_COMPATIBLE, L10n.t("Save videos other apps can open"),
                    L10n.t("Helps if WhatsApp, an editor like CapCut or InShot, or a gallery plays your saved video "
                        + "without sound. May lower quality.")));
            downloads.addPreference(SaveSettingsRows.qualityRow(context));
            downloads.addPreference(SaveSettingsRows.folderRow(context));
            downloads.addPreference(SaveSettingsRows.fileNameRow(context));
            // A saved video's text file, named like the video. The folder row keeps the summaries
            // naming its folder under Documents.
            String leaf = SaveFolder.leaf();
            downloads.addPreference(toggle(context, Settings.SAVE_POST_AUTHOR, L10n.t("Save the author with a video"),
                    SaveSettingsRows.textFileSummary(Settings.SAVE_POST_AUTHOR.key, leaf)));
            downloads.addPreference(toggle(context, Settings.SAVE_POST_TEXT, L10n.t("Save the post's text with a video"),
                    SaveSettingsRows.textFileSummary(Settings.SAVE_POST_TEXT.key, leaf)));
            downloads.addPreference(toggle(context, Settings.SAVE_POST_LIKES, L10n.t("Save dates and counts with a video"),
                    SaveSettingsRows.textFileSummary(Settings.SAVE_POST_LIKES.key, leaf)));
            // The replies are the ones Filter comments' hook kept, so without it the switch and
            // its two rows stay greyed out and say why.
            boolean replies = build.contains(PatchFamily.FILTER_COMMENTS);
            Toggle repliesRow = (Toggle) toggle(context, Settings.SAVE_POST_REPLIES, L10n.t("Save replies with a video"),
                    replies ? SaveSettingsRows.textFileSummary(Settings.SAVE_POST_REPLIES.key, leaf)
                            : SaveSettingsRows.needsFilterComments());
            repliesRow.unavailable = !replies;
            downloads.addPreference(repliesRow);
            ListPreference limit = SaveSettingsRows.replyLimitRow(context, replies);
            downloads.addPreference(limit);
            limit.setDependency(Settings.SAVE_POST_REPLIES.key);
            ListPreference depth = SaveSettingsRows.replyDepthRow(context, replies);
            downloads.addPreference(depth);
            depth.setDependency(Settings.SAVE_POST_REPLIES.key);
            saves = new SaveSettingsRows.Saves(downloads);
        }

        if (build.contains(PatchFamily.PURE_BLACK) || build.contains(PatchFamily.HEADER_LOGO)
                || build.contains(PatchFamily.CUSTOM_FONT) || build.contains(PatchFamily.HIDE_INSTAGRAM_BUTTON)
                || build.contains(PatchFamily.HIDE_CREATE_GROUP_BUTTON)
                || build.contains(PatchFamily.HIDE_SHARE_SUGGESTIONS)
                || build.contains(PatchFamily.HIDE_ACTIVITY_BADGE)
                || build.contains(PatchFamily.HIDE_NOTIFICATION_PROMPTS)
                || build.contains(PatchFamily.FLOATING_TAB_BAR)
                || build.contains(PatchFamily.HIDE_GHOST_POST_BUBBLES)
                || build.contains(PatchFamily.FULL_SIZE_PROFILE_PICTURES)) {
            PreferenceCategory appearance = category(screen, L10n.t("Appearance"));
            if (build.contains(PatchFamily.PURE_BLACK)) {
                appearance.addPreference(toggle(context, Settings.PURE_BLACK, L10n.t("Pure black dark mode"),
                        L10n.t("Dark mode uses true black instead of dark gray. Turn on dark mode in Threads to see it. "
                            + "Restart Threads to see the change.")));
            }
            if (build.contains(PatchFamily.HEADER_LOGO)) {
                appearance.addPreference(toggle(context, Settings.HEADER_LOGO, L10n.t("Use the HushThreads logo"),
                        L10n.t("Shows the HushThreads logo at the top of your feed in place of the Threads logo. "
                            + "It doesn't spin while the feed refreshes. Restart Threads to see the change.")));
            }
            if (build.contains(PatchFamily.CUSTOM_FONT)) {
                appearance.addPreference(toggle(context, Settings.CUSTOM_FONT, L10n.t("Custom font"),
                        L10n.t("Shows Threads' text in the font file you pick below. Icons keep their own font. "
                            + "Restart Threads to see the change.")));
                // Picked through the same file picker as the settings file, and copied into Threads' files.
                appearance.addPreference(mark(new BackupRow(this, context, SettingsBackupPreference.FONT,
                        L10n.t("Font file"), fontFileSummary(context)), SettingsIcons.APPEARANCE));
            }
            if (build.contains(PatchFamily.HIDE_INSTAGRAM_BUTTON)) {
                appearance.addPreference(toggle(context, Settings.HIDE_INSTAGRAM_BUTTON, L10n.t("Hide the Instagram button"),
                        L10n.t("Takes the Instagram button off the top of profiles, yours and other people's. "
                            + "Restart Threads to see the change.")));
            }
            if (build.contains(PatchFamily.HIDE_CREATE_GROUP_BUTTON)) {
                // Read each time the share sheet draws its bar, so no restart line.
                appearance.addPreference(toggle(context, Settings.HIDE_CREATE_GROUP_BUTTON,
                        L10n.t("Hide the Create group button"),
                        L10n.t("The share sheet drops its Create group buttons, the one beside the search box and the one "
                            + "under Send separately when two people or more are picked. You can still start "
                            + "a group from your messages.")));
            }
            if (build.contains(PatchFamily.HIDE_SHARE_SUGGESTIONS)) {
                // Read for each list the share sheet gets, so no restart line.
                appearance.addPreference(toggle(context, Settings.HIDE_SHARE_SUGGESTIONS,
                        L10n.t("Hide suggested people when sharing"),
                        L10n.t("The share sheet lists only chats you already have, without people Threads suggests. "
                            + "Search still finds anyone.")));
            }
            if (build.contains(PatchFamily.HIDE_ACTIVITY_BADGE)) {
                appearance.addPreference(toggle(context, Settings.HIDE_ACTIVITY_BADGE, L10n.t("Hide the Activity badge"),
                        L10n.t("Takes the red dot or number off the Activity tab, so new replies and likes don't show a "
                            + "badge. Messages keep theirs. Restart Threads to see the change.")));
            }
            if (build.contains(PatchFamily.HIDE_NOTIFICATION_PROMPTS)) {
                // Read each time Threads decides on a prompt, so no restart line.
                appearance.addPreference(toggle(context, Settings.HIDE_NOTIFICATION_PROMPTS,
                        L10n.t("Hide notification prompts"),
                        L10n.t("Threads stops asking you to turn on notifications, in Activity and in your messages. "
                            + "Your notification settings stay as they are.")));
            }
            if (build.contains(PatchFamily.FLOATING_TAB_BAR)) {
                appearance.addPreference(toggle(context, Settings.FLOATING_TAB_BAR, L10n.t("Floating tab bar"),
                        L10n.t("The tab bar floats over your feed as a rounded, see-through bar, with the tab "
                            + "you're on highlighted. It slides away as you scroll down and comes back when you "
                            + "scroll up. Restart Threads to see the change.")));
            }
            if (build.contains(PatchFamily.HIDE_GHOST_POST_BUBBLES)) {
                appearance.addPreference(toggle(context, Settings.HIDE_GHOST_POST_BUBBLES, L10n.t("Hide ghost post bubbles"),
                        L10n.t("Takes the ghost post bubbles off profile pictures, on profiles and in the row at the top "
                            + "of your feed. Restart Threads to see the change.")));
            }
            if (build.contains(PatchFamily.FULL_SIZE_PROFILE_PICTURES)) {
                // Read each time a picture opens, so no restart line.
                appearance.addPreference(toggle(context, Settings.FULL_SIZE_PROFILE_PICTURES,
                        L10n.t("Full size profile pictures"),
                        L10n.t("A profile picture you open on a profile shows full size, where you can zoom in "
                            + "and save it, instead of the small circle.")));
            }
        }

        // In every build: the settings patch carries Copy text's hooks (#9).
        PreferenceCategory posts = category(screen, L10n.t("Posts"));
        posts.addPreference(toggle(context, Settings.COPY_TEXT, L10n.t("Copy text on long press"),
                L10n.t("Holding a post's text opens Copy text, on an opened post too, so you get the whole post "
                    + "with its links instead of picking out words.")));
        if (build.contains(PatchFamily.EXACT_POST_TIMES)) {
            posts.addPreference(toggle(context, Settings.EXACT_POST_TIMES, L10n.t("Show the date and time"),
                    L10n.t("Posts and replies show the date and time they went up instead of 3h or 2d, "
                        + "in your phone's 12 or 24-hour format.")));
            SwitchPreference keepShort = toggle(context, Settings.EXACT_POST_TIMES_KEEP_SHORT, L10n.t("Keep 3h or 2d too"),
                    L10n.t("With the switch above on, posts from the past week show 3h or 2d next to the date "
                        + "and time. Older posts show just the date and time."));
            posts.addPreference(keepShort);
            keepShort.setDependency(Settings.EXACT_POST_TIMES.key);
        }

        if (build.contains(PatchFamily.HIDE_POST_BUTTONS)) {
            posts.addPreference(toggle(context, Settings.HIDE_LIKE_BUTTON, L10n.t("Hide the like button"),
                    L10n.t("Takes the like button off posts and replies, with its count. Restart Threads to see the change.")));
            posts.addPreference(toggle(context, Settings.HIDE_REPLY_BUTTON, L10n.t("Hide the reply button"),
                    L10n.t("Takes the reply button off posts and replies, with its count. Restart Threads to see the change.")));
            posts.addPreference(toggle(context, Settings.HIDE_REPOST_BUTTON, L10n.t("Hide the repost button"),
                    L10n.t("Takes the repost button off posts and replies, with its count. Restart Threads to see the change.")));
            posts.addPreference(toggle(context, Settings.HIDE_SHARE_BUTTON, L10n.t("Hide the share button"),
                    L10n.t("Takes the share button off posts and replies. Restart Threads to see the change.")));
            posts.addPreference(toggle(context, Settings.HIDE_SAVE_BUTTON, L10n.t("Hide the save button"),
                    L10n.t("Takes the save button off posts and replies, so you can't tap it by mistake. "
                        + "Restart Threads to see the change.")));
        }
        if (build.contains(PatchFamily.HOLD_TO_REPOST)) {
            posts.addPreference(toggle(context, Settings.HOLD_TO_REPOST, L10n.t("Hold to repost"),
                    L10n.t("Holding the repost button reposts right away instead of starting a quote. "
                        + "Tapping it works as before.")));
        }

        // In every build: Android checks Threads' links against Meta's signing key, which no
        // re-signed build has, whatever its patches.
        PreferenceCategory links = category(screen, L10n.t("Links"));
        links.addPreference(supportedLinksRow(context));
        links.addPreference(info(context, L10n.t("Selecting links by hand"),
                L10n.t("Android only sends Threads links to an app signed by Meta. Selecting the addresses sends "
                    + "their links here instead. Your other link settings stay as they are.")));
        // Only beside a Meta-signed Instagram, which won't hand this build a post or a profile (#8).
        if (FamilySignatureTrust.metaInstagramRefusesThisBuild(context)) {
            links.addPreference(info(context, L10n.t("Instagram won't open posts here"),
                    L10n.t("Your Instagram is signed by Meta, and it only opens Threads posts and profiles in a Threads "
                        + "signed by Meta. Tapping one in Instagram shows an error saying it couldn't load the website. "
                        + "Posts you open in Threads itself work as usual. Patch Instagram with HushGram, signed with the "
                        + "same key as HushThreads, and it opens them here.")));
        }

        // In every build: the release check is the settings entry's own, not a patch's. Its switch
        // is one Pause turns off, so it sits above the Pause row with the rest.
        PreferenceCategory updates = category(screen, L10n.t("Updates"));
        updates.addPreference(toggle(context, Settings.CHECK_FOR_RELEASES, L10n.t("Check for new HushThreads releases"),
                L10n.t("Once a day, when Threads starts, checks GitHub for a newer HushThreads and tells you here. "
                    + "Nothing is downloaded.")));
        updates.addPreference(checkNowRow(context));
        ReleaseCheck.watch(this);

        if (build.contains(PatchFamily.REMOVE_AD_ID) || build.contains(PatchFamily.RESTORE_TRUST)
                || build.contains(PatchFamily.PUSH_REGISTRATION)
                || build.contains(PatchFamily.VERSION_CODE) || build.contains(PatchFamily.REMOVE_SHARE_TARGETS)
                || build.contains(PatchFamily.TRUST_USER_CERTIFICATES)
                || build.contains(PatchFamily.CHANGE_PACKAGE_NAME) || build.contains(PatchFamily.CHANGE_APP_NAME)
                || build.contains(PatchFamily.CUSTOM_LAUNCHER_ICON)) {
            PreferenceCategory patched = category(screen, L10n.t("Set when you patched"));
            // Each shows its value as Android has it, which is what the patch set, isolated so it
            // reads the same way round in a right-to-left sentence.
            if (build.contains(PatchFamily.CHANGE_PACKAGE_NAME)) {
                patched.addPreference(mark(info(context, L10n.t("Own package name"),
                        L10n.t("This copy installs beside Threads as an app of its own, with its own sign-in.") + "\n"
                                + L10n.isolate(context.getPackageName())), SettingsIcons.BUILD));
            }
            if (build.contains(PatchFamily.CHANGE_APP_NAME)) {
                patched.addPreference(mark(info(context, L10n.t("Own app name"),
                        L10n.t("The name under the app's icon.") + "\n"
                                + L10n.isolate(context.getApplicationInfo().loadLabel(context.getPackageManager()))),
                        SettingsIcons.BUILD));
            }
            if (build.contains(PatchFamily.CUSTOM_LAUNCHER_ICON)) {
                patched.addPreference(mark(info(context, L10n.t("HushThreads icon"),
                        L10n.t("The app's icon on your home screen is the HushThreads logo.")), SettingsIcons.APPEARANCE));
            }
            if (build.contains(PatchFamily.REMOVE_AD_ID)) {
                patched.addPreference(mark(info(context, L10n.t("Advertising ID removed"),
                        L10n.t("Threads can't read your phone's advertising ID. The permission for it is gone from this "
                                + "build.")), SettingsIcons.BLOCK));
            }
            if (build.contains(PatchFamily.RESTORE_TRUST)) {
                patched.addPreference(mark(info(context, L10n.t("Re-signed build fix"),
                        L10n.t("Some Threads screens check who signed the app and fail on a patched one. This fix "
                            + "makes them open again.")),
                        SettingsIcons.BUILD));
            }
            if (build.contains(PatchFamily.PUSH_REGISTRATION)) {
                patched.addPreference(mark(info(context, L10n.t("Notification setup fix"),
                        L10n.t("Threads' older way of signing up for notifications could crash on Android 12 and "
                            + "later. This fix stops that crash.")),
                        SettingsIcons.BUILD));
            }
            if (build.contains(PatchFamily.VERSION_CODE)) {
                patched.addPreference(mark(info(context, L10n.t("Version code raised"),
                        L10n.t("The version number is set as high as Android allows, so Google Play won't offer "
                            + "Meta's updates over this build. Threads still sees its real version. To go back to "
                            + "stock Threads, uninstall this one first, which deletes Threads' data on this phone. "
                            + "Later HushThreads builds need Change version code too, or they won't install over "
                            + "this one.")), SettingsIcons.UPDATES));
            }
            if (build.contains(PatchFamily.REMOVE_SHARE_TARGETS)) {
                patched.addPreference(mark(info(context, L10n.t("Share sheet entry removed"),
                        L10n.t("Threads doesn't show up when you share from other apps. Sharing from Threads to other "
                                + "apps still works.")), SettingsIcons.SHARE));
            }
            if (build.contains(PatchFamily.TRUST_USER_CERTIFICATES)) {
                patched.addPreference(mark(info(context, L10n.t("User certificates trusted"),
                        L10n.t("Threads accepts security certificates you added to your phone. Its own checks on "
                            + "Meta's certificates are unchanged, so a proxy still can't read most of its traffic.")), SettingsIcons.PATCHED));
            }
            patched.addPreference(info(context, L10n.t("Changing these"),
                    L10n.t("They're chosen in Morphe Manager when you patch, and Pause doesn't turn them off. "
                            + "Patch again to change them.")));
        }

        // Named for its rows: the screen's own title already says HushThreads.
        PreferenceCategory hushthreads = category(screen, L10n.t("Pause, backup and diagnostics"));
        hushthreads.addPreference(mark(toggle(context, BaseSettings.PAUSED, L10n.t("Pause HushThreads"),
                L10n.t("Turns off every HushThreads switch except Debug logging the next time Threads starts. What "
                    + "you chose when you patched stays, and your choices are saved.")), SettingsIcons.PAUSE));
        // A switch for each way into these settings this build has (HushFacebook#146). They're the
        // settings entry's own, so a pause leaves them as they are.
        ways = new WaysIn();
        ways.add(hushthreads, context, BaseSettings.SETTINGS_SHORTCUT, L10n.t("Settings shortcut on the app icon"),
                L10n.t("Puts HushThreads settings in the menu you get by holding Threads' icon. Off, it leaves that "
                        + "menu."), SettingsIcons.OPENING);
        if (ThreadsSettingsRow.shows()) {
            ways.add(hushthreads, context, BaseSettings.SETTINGS_ROW, L10n.t("Settings row in Threads' settings"),
                    L10n.t("Adds a HushThreads row just above More settings in Threads' settings. Off, the row is gone "
                            + "the next time you open Threads' settings."), SettingsIcons.SETTINGS);
        }
        if (ThreadsLogo.inBuild()) {
            ways.add(hushthreads, context, BaseSettings.SETTINGS_LOGO_PRESS, L10n.t("Open settings from the logo"),
                    L10n.t("A long press on the Threads logo at the top of the feed opens these settings. Off, the "
                            + "long press does nothing."), SettingsIcons.FEED);
        }
        ways.refresh();
        String stays = PatchFamily.staysWhilePausedSummary(build);
        // Morphe Manager can export the patch choices and the signing key, not these switches.
        backupRows.clear();
        Preference exportSettings = mark(new BackupRow(this, context, SettingsBackupPreference.EXPORT,
                L10n.t("Export settings"),
                L10n.t("Save your switches to a file. Pause and Debug logging aren't included, and neither is the "
                        + "release check.")), SettingsIcons.EXPORT);
        backupRows.add(exportSettings);
        hushthreads.addPreference(exportSettings);
        // The preview gives a count of the switches, not each switch by name.
        Preference importSettings = mark(new BackupRow(this, context, SettingsBackupPreference.IMPORT,
                L10n.t("Import settings"),
                L10n.t("Choose a settings file. Before anything is imported, you'll see how many switches it "
                        + "changes.")), SettingsIcons.DOWNLOADS);
        backupRows.add(importSettings);
        hushthreads.addPreference(importSettings);
        // Debug logging also fills the exported report and turns on error toasts (Logger).
        hushthreads.addPreference(mark(toggle(context, BaseSettings.DEBUG, L10n.t("Debug logging"),
                L10n.t("Record patch activity and show errors for a bug report. Leave off during normal use.")), SettingsIcons.BUG));
        // Both rows come without a title of their own: Hushfeed's gave them one from string
        // resources that Threads' APK doesn't have, and untitled they showed as blank rows.
        ExportDiagnosticReportPreference export = new ExportRow(this, context);
        export.setTitle(L10n.t("Export diagnostic report"));
        export.setSummary(reportSummary(context));
        hushthreads.addPreference(mark(export, SettingsIcons.LICENSE));
        ClearLogBufferPreference clear = new ClearRow(context);
        clear.setTitle(L10n.t("Clear diagnostic data"));
        clear.setClearAndUndoSummaries(L10n.t("Clears the saved log, patch check results and any kept crash that "
            + "a report would include."),
                L10n.t("Diagnostic data cleared. Tap again to put it back."));
        hushthreads.addPreference(mark(clear, SettingsIcons.DELETE));
        // Keep the detailed patch-time exception list after the controls people come here for.
        if (stays != null) hushthreads.addPreference(info(context, L10n.t(STAYS_WHILE_PAUSED), stays));

        PreferenceCategory about = category(screen, L10n.t("About"));
        about.addPreference(mark(info(context, L10n.t("Version"), L10n.f("HushThreads %1$s on Threads %2$s",
                L10n.isolate(Utils.getPatchesReleaseVersion()), L10n.isolate(Utils.getAppVersionName()))
                + "\n" + L10n.f("Build %1$s", L10n.isolate(Utils.getPatchesBuildIdentity()))), SettingsIcons.ABOUT));

        // The whole warning the main page's card puts in one line, here for good, Got it or not.
        Preference account = new Row(context);
        account.setKey(ABOUT_ACCOUNT);
        account.setTitle(L10n.t("About your account"));
        account.setPersistent(false);
        account.setOnPreferenceClickListener(p -> {
            show(new AlertDialog.Builder(context)
                    .setTitle(L10n.t("About your account"))
                    .setMessage(SettingsDialog.riskText())
                    .setPositiveButton(L10n.t("OK"), null));
            return true;
        });
        about.addPreference(mark(account, SettingsIcons.ABOUT));

        Preference source = new Row(context);
        source.setTitle(L10n.t("Source code and issues"));
        source.setSummary(SOURCE_ADDRESS);
        source.setPersistent(false);
        source.setOnPreferenceClickListener(p -> {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(SOURCE_URL)));
            } catch (ActivityNotFoundException | SecurityException missing) {
                // No browser, or none switched on. Uncaught, Android's exception closed Threads.
                Logger.printInfo(() -> "No app opened the source code link");
                Utils.showToastLong(L10n.f("No app on this phone can open the link. The address is %1$s.",
                        L10n.isolate(SOURCE_ADDRESS)));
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

        // Appended to the model; the overview draws it immediately below its status card.
        Preference lacking = missingDefaultsRow(context, build);
        if (lacking != null) screen.addPreference(lacking);
    }

    /** The Ko-fi page, for a browser, in a task of its own so it never opens inside Threads'. */
    static Intent supportIntent() {
        return new Intent(Intent.ACTION_VIEW, Uri.parse(SUPPORT_URL))
                .addCategory(Intent.CATEGORY_BROWSABLE)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
    }

    /** Opens the Ko-fi page, or says no app here can, as Source code and issues does. */
    static void openSupport(Context context) {
        try {
            context.startActivity(supportIntent());
        } catch (ActivityNotFoundException | SecurityException missing) {
            // No browser, or none switched on. Uncaught, Android's exception closed Threads.
            Logger.printInfo(() -> "No app opened the support link");
            Utils.showToastLong(L10n.f("No app on this phone can open the link. The address is %1$s.",
                    L10n.isolate(SUPPORT_ADDRESS)));
        }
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
     * window that's gone.
     */
    private AlertDialog show(AlertDialog.Builder builder) {
        Activity activity = getActivity();
        if (getView() == null || activity == null || activity.isFinishing() || activity.isDestroyed()) return null;
        AlertDialog dialog = builder.show();
        ScreenColors.dialog(dialog);
        trackDialog(dialog);
        return dialog;
    }

    /** Export settings and Import settings, in that order. */
    List<Preference> backupRows() {
        return backupRows;
    }

    /**
     * Whether Reset to defaults puts [row] back: a switch for a feature, not Pause, Debug logging or
     * a way into these settings, which stay as they are.
     */
    boolean resettable(Preference row) {
        if (!(row instanceof TwoStatePreference) || !row.hasKey()) return false;
        Setting<?> setting = Setting.getSettingFromPath(row.getKey());
        if (!(setting instanceof BooleanSetting)) return false;
        if (setting == BaseSettings.PAUSED || setting == BaseSettings.DEBUG) return false;
        return ways == null || !ways.has(row);
    }

    /** The value [row]'s switch started with. */
    boolean defaultOf(TwoStatePreference row) {
        Setting<?> setting = Setting.getSettingFromPath(row.getKey());
        return setting instanceof BooleanSetting && ((BooleanSetting) setting).defaultValue;
    }

    /** Opens Threads' help page on a suspended profile, or says no app here can. */
    static void openSuspendedHelp(Context context) {
        try {
            context.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(SUSPENDED_HELP_URL))
                    .addCategory(Intent.CATEGORY_BROWSABLE)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (ActivityNotFoundException | SecurityException missing) {
            // No browser, or none switched on. Uncaught, Android's exception closed Threads.
            Logger.printInfo(() -> "No app opened the help page");
            Utils.showToastLong(L10n.f("No app on this phone can open the link. The address is %1$s.",
                    L10n.isolate(SUSPENDED_HELP_ADDRESS)));
        }
    }

    /** A manually created dialog must leave with the view that owns it. */
    private void trackDialog(Dialog dialog) {
        trackDialog(dialog, null);
    }

    /** {@link #trackDialog(Dialog)}, running [cleanup] once the dialog goes, whoever closes it. */
    void trackDialog(Dialog dialog, @Nullable Runnable cleanup) {
        shownDialogs.add(dialog);
        dialog.setOnDismissListener(closed -> {
            shownDialogs.remove(closed);
            if (cleanup != null) cleanup.run();
        });
    }

    /** Android 9 saves reports in the app's own folder rather than the shared Downloads folder. */
    private static String reportSummary(Context context) {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.Q
                ? L10n.t(context, "Copy a quick report or save the full one in Threads' own Downloads folder. "
                        + "Links, IDs, cookies and sign-in tokens are left out. Check it for other private text before you share it.")
                : L10n.t(context, "Copy a quick report or save the full one to Download/Morphe. Links, IDs, cookies "
                        + "and sign-in tokens are left out. Check it for other private text before you share it.");
    }

    private static String reportFileSummary(Context context) {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.Q
                ? L10n.t(context, "Save the full report in Threads' own Downloads folder.")
                : L10n.t(context, "Save the full report in Download/Morphe.");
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
     * The first row: whether HushThreads is on, and why not when it isn't. Paused by safe mode or
     * the marker file, a tap turns it back on from the next start.
     */
    private Preference statusCard(Context context) {
        Row card = new Row(context);
        card.setPersistent(false);
        boolean paused = HushThreadsPause.isPaused();
        ScreenColors palette = ScreenColors.DEFAULT;
        card.setIcon(SettingsIcons.icon(context, paused ? SettingsIcons.PAUSE : SettingsIcons.PATCHED,
                paused ? palette.summary : palette.heading));
        statusCard = card;
        if (!paused) {
            card.setTitle(L10n.t("HushThreads is on"));
            card.setSelectable(false);
            showStatus(card, context);
            return card;
        }
        card.setTitle(L10n.t("HushThreads is paused"));
        showStatus(card, context);
        // A tap acts at once, taking the pause off the next start, and the card says so in words.
        card.actsAtOnce = true;
        card.setOnPreferenceClickListener(p -> {
            resumeFromOverview();
            return true;
        });
        return card;
    }

    /** Missing-default disclosure ported from Hushfacebook 814acd23. */
    @Nullable
    private static Preference missingDefaultsRow(Context context, Set<PatchFamily> build) {
        List<String> missing = PatchFamily.missingDefaults(build);
        if (missing.isEmpty()) return null;
        List<String> names = new ArrayList<>();
        for (String name : missing) names.add(L10n.isolate(name));
        String closed = L10n.t("Tap to see which.");
        String open = L10n.quantity(missing.size(),
                "Not in this build: %1$s. Morphe Manager selects it by default. Patch again with it selected to "
                        + "get what it does.",
                "Not in this build: %1$s. Morphe Manager selects them by default. Patch again with them selected to "
                        + "get what they do.",
                L10n.join(names));
        Row row = new Row(context);
        row.setKey(MISSING_DEFAULTS);
        row.setPersistent(false);
        // The tap only opens or closes the list, so the row goes without a chevron.
        row.actsAtOnce = true;
        row.setTitle(L10n.quantity(missing.size(), "%1$d default patch isn't in this build",
                "%1$d default patches aren't in this build", missing.size()));
        row.setSummary(closed);
        row.setOnPreferenceClickListener(p -> {
            p.setSummary(closed.contentEquals(p.getSummary()) ? open : closed);
            return true;
        });
        return row;
    }

    void resumeFromOverview() {
        Context context = getContext();
        if (context == null || statusCard == null) return;
        HushThreadsPause.Reason still = HushThreadsPause.turnBackOn(context);
        // The switch shows what was kept. Setting it to off here would write off through the
        // preference itself when the store had just refused to.
        Preference pause = findPreference(BaseSettings.PAUSED.key);
        if (pause instanceof SwitchPreference) ((SwitchPreference) pause).setChecked(BaseSettings.PAUSED.savedValue());
        if (still == HushThreadsPause.Reason.MARKER_FILE) {
            String file = L10n.isolate(HushThreadsPause.MARKER_FILE_NAME);
            String folder = L10n.isolate(markerFolder(context.getPackageName()));
            // The switches stay as they were until the file goes, so say when they still pause.
            String left = BaseSettings.PAUSED.savedValue() || BaseSettings.SAFE_MODE.savedValue()
                    ? L10n.f("The file %1$s couldn't be removed. Delete it from %2$s, then tap Resume again.", file, folder)
                    : L10n.f("The file %1$s couldn't be removed. Delete it from %2$s to turn HushThreads back on.",
                    file, folder);
            statusCard.setSummary(left);
            // Resume can be tapped on a category page too, where the card isn't in view.
            Utils.showToastLong(left);
            return;
        }
        if (still != HushThreadsPause.Reason.NONE) {
            Utils.showToastLong(L10n.t("Couldn't turn HushThreads back on. Try again."));
        }
        showStatus(statusCard, context);
    }

    /**
     * The card's line under its title: this start's state, and the next start's when a change on
     * this screen makes it differ. Pause switched on said "HushThreads is on" and nothing more,
     * and Pause switched back on after a tap on the card still said it turns back on at restart.
     * A newer release the release check found goes on a line of its own under that, paused or
     * not: a newer release can be the fix for what a pause is working around.
     */
    private void showStatus(Preference card, Context context) {
        boolean pausedNext = HushThreadsPause.pausesNextStart(context);
        String status;
        if (!HushThreadsPause.isPaused()) {
            // The header names the versions and the build line sits under the list, so a card
            // that shows for nothing but a newer release holds only that release's line.
            status = pausedNext ? L10n.t("HushThreads pauses when Threads restarts.") : null;
        } else if (pausedNext) {
            status = pausedSummary(HushThreadsPause.reason(), context.getPackageName())
                    + " " + L10n.t("Tap to turn it back on.");
        } else {
            status = L10n.t("HushThreads turns back on when Threads restarts.");
        }
        // The build is the line under everything else on the main list, so the card leaves it out.
        String release = ReleaseCheck.statusLine();
        card.setSummary(status == null ? release : release == null ? status : status + "\n" + release);
    }

    private static final java.util.regex.Pattern BUILD_IDENTITY = java.util.regex.Pattern.compile(
            "sha256=([0-9a-f]{64}); source=(?:(clean|dirty):[0-9a-f]{40}; tree=[0-9a-f]{40}|(unknown)); inputs=[0-9a-f]{64}");

    /**
     * The line under everything on the main list: the version, then the build's first eight hash
     * characters and whether its source is known. Only this line abbreviates the identity. About
     * and exported diagnostics keep the original bytes. Ported from Hushfacebook 837bac40.
     */
    static String overviewBuildDetails() {
        String value = Utils.getPatchesBuildIdentity();
        java.util.regex.Matcher identity = BUILD_IDENTITY.matcher(value == null ? "" : value);
        String build;
        if (identity.matches()) {
            String shortId = L10n.isolate(identity.group(1).substring(0, 8));
            build = "dirty".equals(identity.group(2)) ? L10n.f("Build %1$s (modified)", shortId)
                    : "clean".equals(identity.group(2)) ? L10n.f("Build %1$s (source known)", shortId)
                    : L10n.f("Build %1$s (source unknown)", shortId);
        } else {
            String state = value == null || value.isEmpty() || "unknown".equals(value) ? "unknown" : "unverified";
            build = L10n.f("Build %1$s", L10n.isolate(state));
        }
        return L10n.f("Version %1$s", L10n.isolate(Utils.getPatchesReleaseVersion())) + "\n" + build;
    }

    /**
     * Asks GitHub for the newest release now, and says what the last try found. The tap is the
     * request for that one check, so it runs with the switch off too.
     */
    private Preference checkNowRow(Context context) {
        Row row = new Row(context);
        row.setKey(CHECK_NOW);
        row.setTitle(L10n.t("Check now"));
        row.setIcon(SettingsIcons.icon(context, SettingsIcons.OPENING, ScreenColors.DEFAULT.heading));
        row.setPersistent(false);
        // The tap starts the check and the row says how it went: nothing opens, so no chevron.
        row.actsAtOnce = true;
        row.setSummary(ReleaseCheck.checkNowSummary());
        row.setOnPreferenceClickListener(p -> {
            if (!ReleaseCheck.checkNow()) Utils.showToastLong(L10n.t("Couldn't start that. Try again in a moment."));
            p.setSummary(ReleaseCheck.checkNowSummary());
            return true;
        });
        checkNowRow = row;
        return row;
    }

    /**
     * What Android says about sending Threads' web addresses here, and the way to its page for
     * them (Morphe Manager #1028). The page opens over Threads, so the row reads the state again
     * on the way back.
     */
    private Preference supportedLinksRow(Context context) {
        Row row = new Row(context);
        row.setKey(SUPPORTED_LINKS);
        row.setTitle(L10n.t("Supported links"));
        row.setIcon(SettingsIcons.icon(context, SettingsIcons.LINKS, ScreenColors.DEFAULT.heading));
        row.setPersistent(false);
        row.setSummary(SupportedLinks.summary(SupportedLinks.read(context)));
        row.setOnPreferenceClickListener(p -> {
            openLinkSettings(context);
            return true;
        });
        return row;
    }

    private void showSupportedLinks() {
        if (getPreferenceScreen() == null) return;
        Preference row = findPreference(SUPPORTED_LINKS);
        if (row != null) row.setSummary(SupportedLinks.summary(SupportedLinks.read(row.getContext())));
    }

    private void openLinkSettings(Context context) {
        for (Intent page : SupportedLinks.settingsIntents(context)) {
            try {
                startActivity(page);
                return;
            } catch (ActivityNotFoundException | SecurityException missing) {
                // A phone without Open by default still has the app's own page, which leads there.
            }
        }
        Logger.printInfo(() -> "No settings page opened for supported links");
        Utils.showToastLong(L10n.t("Android's settings for this app didn't open. Open App info from Threads' icon, "
                + "then Open by default."));
    }

    /**
     * What the font file row says when nothing is running: the picked file's name and how to remove
     * it, or how to pick one.
     */
    static String fontFileSummary(Context context) {
        String name = CustomFont.keptName(context);
        if (name == null) return L10n.t("No font picked yet. Pick a .ttf or .otf file.");
        if (name.isEmpty()) return L10n.t("A font file is picked. Tap to pick another, or hold to remove it.");
        return L10n.f("%1$s is picked. Tap to pick another, or hold to remove it.", L10n.isolate(name));
    }

    /**
     * A switch whose change waits for a restart: the card says what the next start brings, and
     * the restart row comes, goes or counts again.
     */
    @Override
    protected void onRestartPendingChanged() {
        Preference card = statusCard;
        Context context = getContext();
        if (card != null && context != null) showStatus(card, context);
        if (navigation != null) navigation.restartChanged();
    }

    /**
     * Why this start runs paused, what a pause does and doesn't reach, and that nothing the reader
     * saved has changed.
     */
    static String pausedSummary(HushThreadsPause.Reason reason, String packageName) {
        String why;
        switch (reason) {
            case CRASH_LOOP:
                // Only a crash, a native crash or a hang counts toward safe mode (HushThreadsPause).
                why = L10n.t("Threads crashed or froze within a minute of starting three times in a row, so "
                        + "HushThreads paused itself.");
                break;
            case MARKER_FILE:
                why = L10n.f("A file named %1$s in %2$s paused HushThreads.",
                        L10n.isolate(HushThreadsPause.MARKER_FILE_NAME), L10n.isolate(markerFolder(packageName)));
                break;
            default:
                why = L10n.t("You paused HushThreads.");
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

    /**
     * The theme every row and dialog on this screen is built with, over Threads' own: dark
     * Material, which the black page reads on whatever the host activity's theme is.
     */
    static Context themed(Context base) {
        return new ContextThemeWrapper(base, ScreenColors.THEME);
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

    /** The save rows say what their choice does, where the shared page would show only its name. */
    @Override
    protected void updateListPreferenceSummary(ListPreference listPreference, Setting<?> setting) {
        if (listPreference instanceof SaveSettingsRows.QualityRow) {
            ((SaveSettingsRows.QualityRow) listPreference).showSummary();
        } else if (listPreference instanceof SaveSettingsRows.ReplyChoiceRow) {
            ((SaveSettingsRows.ReplyChoiceRow) listPreference).showSummary();
        } else {
            super.updateListPreferenceSummary(listPreference, setting);
        }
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

    static SwitchPreference toggle(Context context, BooleanSetting setting, String title, String summary) {
        SwitchPreference preference = new Toggle(context);
        preference.setKey(setting.key);
        preference.setTitle(title);
        preference.setSummary(summary);
        String icon = SettingsIcons.SETTINGS;
        if (setting == Settings.HIDE_ADS) icon = SettingsIcons.BLOCK;
        else if (setting == Settings.FILTER_COMMENTS) icon = SettingsIcons.BLOCK;
        else if (setting == Settings.HIDE_COMMENT_LINKS) icon = SettingsIcons.LINKS;
        else if (setting == Settings.FILTER_FEED_POSTS) icon = SettingsIcons.BLOCK;
        else if (setting == Settings.HIDE_SUGGESTED_USERS) icon = SettingsIcons.PERSON;
        else if (setting == Settings.HIDE_SEARCH_SUGGESTIONS) icon = SettingsIcons.SEARCH;
        else if (setting == Settings.HIDE_SUGGESTED_THREADS) icon = SettingsIcons.FEED;
        else if (setting == Settings.HIDE_INTEREST_PROMPTS) icon = SettingsIcons.HELP;
        else if (setting == Settings.HIDE_LIVE_CHATS) icon = SettingsIcons.BLOCK;
        else if (setting == Settings.HIDE_REPOSTS) icon = SettingsIcons.UPDATES;
        else if (setting == Settings.HIDE_AI_LABELED_POSTS) icon = SettingsIcons.PHOTO;
        else if (setting == Settings.HIDE_META_AI) icon = SettingsIcons.CHAT;
        else if (setting == Settings.HIDE_TRENDS) icon = SettingsIcons.ANALYTICS;
        else if (setting == Settings.HIDE_ACTIVITY_SUGGESTIONS) icon = SettingsIcons.HEART;
        else if (setting == Settings.BLOCK_RETURN_REFRESH) icon = SettingsIcons.BOOKMARK;
        else if (setting == Settings.RETURN_REFRESH_NO_LIMIT) icon = SettingsIcons.CLOCK;
        else if (setting == Settings.DISABLE_VIDEO_AUTOPLAY || setting == Settings.DISABLE_VIDEO_LOOPING
                || setting == Settings.DOWNLOAD_COMPATIBLE) icon = SettingsIcons.PLAY;
        else if (setting == Settings.MAX_IMAGE_QUALITY) icon = SettingsIcons.PHOTO;
        else if (setting == Settings.DISABLE_SWIPE_TO_SEARCH) icon = SettingsIcons.SEARCH;
        else if (setting == Settings.SANITIZE_SHARING_LINKS) icon = SettingsIcons.LINKS;
        else if (setting == Settings.OPEN_LINKS_EXTERNALLY) icon = SettingsIcons.OPENING;
        else if (setting == Settings.DISABLE_ANALYTICS) icon = SettingsIcons.ANALYTICS;
        else if (setting == Settings.DISABLE_SCREENSHOT_DETECTION) icon = SettingsIcons.SCREENSHOT;
        else if (setting == Settings.STRIP_PHOTO_METADATA) icon = SettingsIcons.PHOTO;
        else if (setting == Settings.SPOOF_SIM_REGION) icon = SettingsIcons.SIM_CARD;
        else if (setting == Settings.DONT_SAVE_RECENT_SEARCHES) icon = SettingsIcons.SEARCH;
        else if (setting == Settings.HIDE_TYPING) icon = SettingsIcons.CHAT;
        else if (setting == Settings.HIDE_SEEN) icon = SettingsIcons.CHAT;
        else if (setting == Settings.SAVE_MEDIA) icon = SettingsIcons.DOWNLOADS;
        else if (setting == Settings.SAVE_POST_AUTHOR) icon = SettingsIcons.PERSON;
        else if (setting == Settings.SAVE_POST_TEXT) icon = SettingsIcons.CHAT;
        else if (setting == Settings.SAVE_POST_LIKES) icon = SettingsIcons.HEART;
        else if (setting == Settings.SAVE_POST_REPLIES) icon = SettingsIcons.CHAT;
        else if (setting == Settings.PURE_BLACK) icon = SettingsIcons.MOON;
        else if (setting == Settings.HEADER_LOGO) icon = SettingsIcons.APPEARANCE;
        else if (setting == Settings.CUSTOM_FONT) icon = SettingsIcons.APPEARANCE;
        else if (setting == Settings.HIDE_INSTAGRAM_BUTTON) icon = SettingsIcons.CAMERA;
        else if (setting == Settings.HIDE_CREATE_GROUP_BUTTON) icon = SettingsIcons.SHARE;
        else if (setting == Settings.HIDE_SHARE_SUGGESTIONS) icon = SettingsIcons.SHARE;
        else if (setting == Settings.HIDE_ACTIVITY_BADGE) icon = SettingsIcons.HEART;
        else if (setting == Settings.HIDE_NOTIFICATION_PROMPTS) icon = SettingsIcons.BLOCK;
        else if (setting == Settings.FLOATING_TAB_BAR) icon = SettingsIcons.APPEARANCE;
        else if (setting == Settings.HIDE_GHOST_POST_BUBBLES) icon = SettingsIcons.CHAT;
        else if (setting == Settings.FULL_SIZE_PROFILE_PICTURES) icon = SettingsIcons.PERSON;
        else if (setting == Settings.COPY_TEXT) icon = SettingsIcons.CHAT;
        else if (setting == Settings.EXACT_POST_TIMES) icon = SettingsIcons.CALENDAR;
        else if (setting == Settings.EXACT_POST_TIMES_KEEP_SHORT) icon = SettingsIcons.CLOCK;
        else if (setting == Settings.HIDE_LIKE_BUTTON) icon = SettingsIcons.HEART;
        else if (setting == Settings.HIDE_REPLY_BUTTON) icon = SettingsIcons.CHAT;
        else if (setting == Settings.HIDE_REPOST_BUTTON) icon = SettingsIcons.UPDATES;
        else if (setting == Settings.HIDE_SHARE_BUTTON) icon = SettingsIcons.SHARE;
        else if (setting == Settings.HIDE_SAVE_BUTTON) icon = SettingsIcons.BOOKMARK;
        else if (setting == Settings.HOLD_TO_REPOST) icon = SettingsIcons.UPDATES;
        else if (setting == Settings.CHECK_FOR_RELEASES) icon = SettingsIcons.UPDATES;
        mark(preference, icon);
        return preference;
    }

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
        mark(preference, SettingsIcons.ABOUT);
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
            view.setAccessibilityHeading(true);
            showAllText(view);
            ScreenColors.heading(view);
        }
    }

    /**
     * A heading inside a section, drawn like a section title over the rows it names. It belongs to
     * no category of its own, so the rows under it stay in their section's card.
     */
    static final class Subheading extends Preference {
        Subheading(Context context) {
            super(context);
            setSelectable(false);
            setPersistent(false);
        }

        @Override
        protected void onBindView(View view) {
            super.onBindView(view);
            view.setAccessibilityHeading(true);
            showAllText(view);
            ScreenColors.heading(view);
        }
    }

    /** A row of text, which a screen reader calls a button when a tap does something. */
    static final class Row extends Preference implements ImmediateAction {
        /** Set on a row whose tap does what it says at once, which then goes without a chevron. */
        boolean actsAtOnce;
        /**
         * What a press and hold on this row does, run for a touch through the list and for a
         * screen reader's long press action. A row without one offers no long press.
         */
        @Nullable Runnable longPress;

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
        }
    }

    /**
     * The switches for the ways into these settings. The last one that's on can't be turned off:
     * its row is greyed out and says so, and a change that reaches it anyway is refused.
     */
    static final class WaysIn {
        private final Map<BooleanSetting, SwitchPreference> rows = new LinkedHashMap<>();
        private final Map<BooleanSetting, String> summaries = new LinkedHashMap<>();

        void add(PreferenceCategory category, Context context, BooleanSetting way, String title, String summary,
                 String icon) {
            SwitchPreference row = toggle(context, way, title, summary);
            row.setOnPreferenceChangeListener((preference, value) -> {
                boolean on = (Boolean) value;
                if (!on && SettingsEntry.isLastWayIn(way)) return false;
                way.save(on);
                // The shortcut is also published while every way is off, so any of the three can
                // change whether it's in the launcher's menu.
                SettingsEntry.shortcutSwitchChanged(context);
                refresh();
                return true;
            });
            rows.put(way, row);
            summaries.put(way, summary);
            category.addPreference(mark(row, icon));
        }

        boolean has(Preference row) {
            return rows.containsValue(row);
        }

        void refresh() {
            for (Map.Entry<BooleanSetting, SwitchPreference> entry : rows.entrySet()) {
                boolean last = SettingsEntry.isLastWayIn(entry.getKey());
                entry.getValue().setEnabled(!last);
                entry.getValue().setSummary(last ? L10n.t("Stays on, since it's the only way left into these settings.")
                        : summaries.get(entry.getKey()));
            }
        }
    }

    /** A switch row, which a screen reader calls a switch and reads as on or off. */
    static final class Toggle extends SwitchPreference {
        /**
         * Set for a switch that needs a patch this build doesn't have. The shared page enables
         * every row it syncs, so the row answers greyed out here instead, and its summary says
         * what it needs.
         */
        boolean unavailable;

        Toggle(Context context) {
            super(context);
        }

        /** Whether [row] is a switch greyed out for a patch this build doesn't have. */
        static boolean unavailable(Preference row) {
            return row instanceof Toggle && ((Toggle) row).unavailable;
        }

        @Override
        public boolean isEnabled() {
            return !unavailable && super.isEnabled();
        }

        @Override
        protected void onBindView(View view) {
            super.onBindView(view);
            showAllText(view);
            ScreenColors.row(view, this);
            boolean behind = DescriptionInfo.behindInfo(this);
            if (behind) DescriptionInfo.bind(view, this, ScreenColors.DEFAULT);
            else DescriptionInfo.clear(view);
            // With the description behind the ?, a marked switch keeps only its red line in sight.
            MetaSees.paint(view, this, ScreenColors.DEFAULT, behind && isEnabled()
                    && !DescriptionInfo.descriptionsShown(view.getContext()));
            ScreenColors.placeSwitch(view);
            view.setAccessibilityDelegate(behind ? new DescribedSemantics(this) : new RowSemantics(this, Switch.class));
        }
    }

    /** A switch row's semantics with Show description, which opens the sheet the ? opens. */
    static final class DescribedSemantics extends RowSemantics {
        private final Preference row;

        DescribedSemantics(Preference row) {
            super(row, Switch.class);
            this.row = row;
        }

        @Override
        public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
            super.onInitializeAccessibilityNodeInfo(host, info);
            info.addAction(new AccessibilityNodeInfo.AccessibilityAction(DescriptionInfo.SHOW_ACTION,
                    DescriptionInfo.actionLabel()));
        }

        @Override
        public boolean performAccessibilityAction(View host, int action, Bundle arguments) {
            if (action == DescriptionInfo.SHOW_ACTION) {
                DescriptionInfo.open(host.getContext(), row);
                return true;
            }
            return super.performAccessibilityAction(host, action, arguments);
        }
    }

    static final class ExportRow extends ExportDiagnosticReportPreference {
        private final HushThreadsPreferenceFragment page;

        ExportRow(HushThreadsPreferenceFragment page, Context context) {
            super(context);
            this.page = page;
        }

        /** The two choices as cards, each saying what it does under its name. */
        @Override
        protected ListAdapter choices(Context dialogContext) {
            ScreenColors colors = ScreenColors.DEFAULT;
            return new ChoiceCards(colors,
                    new CharSequence[]{L10n.t(getContext(), "Copy quick report"),
                            L10n.t(getContext(), "Save full report")},
                    new CharSequence[]{L10n.t(getContext(), "Copy a short report to the clipboard."),
                            reportFileSummary(getContext())});
        }

        /**
         * The screen's colours, before the dialog is shown so its first layout measures them. The
         * cards bring their own spacing and press ripple, so the list draws no divider and no
         * highlight of its own over them.
         */
        @Override
        protected void onDialogCreated(AlertDialog dialog) {
            ListView list = dialog.getListView();
            if (list != null) {
                list.setDivider(null);
                list.setSelector(new ColorDrawable(Color.TRANSPARENT));
            }
            ScreenColors.dialog(dialog);
            page.trackDialog(dialog);
        }

        @Override
        protected void onBindView(View view) {
            super.onBindView(view);
            showAllText(view);
            ScreenColors.row(view, this);
            view.setAccessibilityDelegate(new RowSemantics(this, Button.class));
        }
    }

    static final class ClearRow extends ClearLogBufferPreference {
        ClearRow(Context context) {
            super(context);
        }

        @Override
        public CharSequence getTitle() {
            return LogBufferManager.canUndoClear()
                    ? L10n.t(getContext(), "Restore diagnostic data") : super.getTitle();
        }

        @Override
        protected void onBindView(View view) {
            super.onBindView(view);
            showAllText(view);
            ScreenColors.row(view, this);
            view.setAccessibilityDelegate(new RowSemantics(this, Button.class));
        }
    }

    /** Export settings, Import settings or Font file. */
    static final class BackupRow extends SettingsBackupPreference {
        BackupRow(HushThreadsPreferenceFragment page, Context context, int action, String title, String summary) {
            super(page, context, action, title, summary);
        }

        @Override
        protected void onBindView(View view) {
            super.onBindView(view);
            showAllText(view);
            ScreenColors.row(view, this);
            view.setAccessibilityDelegate(new RowSemantics(this, Button.class));
        }
    }

    /**
     * What a screen reader hears about a row a tap acts on. The list itself gives such a row its
     * place and a click action and no role, and the switch drawn in a switch row can't take
     * focus, so on its own a switch row said neither that it was a switch nor whether it was on.
     * A double tap goes through the list, the way a tap does, so the preference's own click runs.
     */
    static class RowSemantics extends View.AccessibilityDelegate {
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
            // The list is long-clickable for the rows with a press and hold of their own, and it
            // hands that to every row it describes. Only a row with a long press keeps it.
            boolean holds = preference.isEnabled() && longPressOf(preference) != null;
            info.setLongClickable(holds);
            if (!holds) info.removeAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_LONG_CLICK);
            else if (!info.getActionList().contains(AccessibilityNodeInfo.AccessibilityAction.ACTION_LONG_CLICK)) {
                info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_LONG_CLICK);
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
            Runnable longPress = longPressOf(preference);
            if (action == AccessibilityNodeInfo.ACTION_LONG_CLICK && longPress != null && preference.isEnabled()) {
                longPress.run();
                return true;
            }
            return super.performAccessibilityAction(host, action, arguments);
        }

        @Nullable
        static Runnable longPressOf(Object preference) {
            if (preference instanceof SettingsBackupPreference) return ((SettingsBackupPreference) preference).longPress();
            return preference instanceof Row ? ((Row) preference).longPress : null;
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
        text.setText(notice);
        text.setTextIsSelectable(true);
        text.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        text.setBreakStrategy(Layout.BREAK_STRATEGY_HIGH_QUALITY);
        int pad = Math.round(16 * context.getResources().getDisplayMetrics().density);
        text.setPadding(pad, pad, pad, pad);
        text.setLineSpacing(Math.round(2 * context.getResources().getDisplayMetrics().density), 1.04f);
        ScrollView scroll = new ScrollView(context);
        scroll.addView(text);
        ScreenColors colors = ScreenColors.DEFAULT;
        text.setTextColor(colors.summary);
        text.setLinkTextColor(colors.heading);
        Linkify.addLinks(text, Linkify.WEB_URLS);
        show(new AlertDialog.Builder(context)
                .setTitle(L10n.t("Licenses"))
                .setView(scroll)
                .setPositiveButton(L10n.t("OK"), null));
    }

    @Override
    protected CharSequence initializationErrorTitle(@Nullable Context context) {
        return L10n.t(context, "HushThreads settings couldn't open");
    }
}
