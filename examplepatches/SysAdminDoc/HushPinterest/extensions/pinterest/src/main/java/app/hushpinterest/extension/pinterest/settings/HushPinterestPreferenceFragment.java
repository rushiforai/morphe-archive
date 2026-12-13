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
 * Copyright 2026 Hushfacebook contributors
 * https://github.com/SysAdminDoc/Hushfacebook
 *
 * Built on SysAdminDoc/hushfeed (GPL-3.0).
 */
package app.hushpinterest.extension.pinterest.settings;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.preference.Preference;
import android.preference.PreferenceCategory;
import android.preference.PreferenceScreen;
import android.preference.SwitchPreference;
import android.preference.TwoStatePreference;
import android.text.Layout;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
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

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.hushpinterest.extension.pinterest.ads.BlockedPeople;
import app.hushpinterest.extension.pinterest.ads.SeenPins;
import app.hushpinterest.extension.pinterest.ui.PinPageArrows;
import app.hushpinterest.extension.shared.L10n;
import app.hushpinterest.extension.shared.Logger;
import app.hushpinterest.extension.shared.Utils;
import app.hushpinterest.extension.shared.settings.AppLanguage;
import app.hushpinterest.extension.shared.settings.BaseSettings;
import app.hushpinterest.extension.shared.settings.BooleanSetting;
import app.hushpinterest.extension.shared.settings.HushPinterestPause;
import app.hushpinterest.extension.shared.settings.Setting;
import app.hushpinterest.extension.shared.settings.preference.AbstractPreferenceFragment;
import app.hushpinterest.extension.shared.settings.preference.ClearLogBufferPreference;
import app.hushpinterest.extension.shared.settings.preference.ExportDiagnosticReportPreference;
import app.hushpinterest.extension.shared.settings.preference.ImmediateAction;
import app.hushpinterest.extension.shared.settings.preference.LogBufferManager;
import app.hushpinterest.extension.shared.settings.preference.QuickSetups;

/**
 * The preference list, built in code rather than from an XML resource so the bundle adds no
 * resources to Pinterest. A switch appears only when its patch is in this build
 * ({@link PatchFamily}), but for the settings entry's own ({@link PatchFamily#ENTRY_SWITCHES}),
 * which every build has; a patch that works entirely at patch time gets a line saying so, and what
 * Pause can't reach is listed under the Pause switch. Switches are keyed by their setting, which is
 * how the shared fragment keeps them in sync with stored values. Every word is read from
 * {@link L10n} in the phone's language; the product names and the address stay as they are.
 */
@SuppressWarnings("deprecation")
public final class HushPinterestPreferenceFragment extends AbstractPreferenceFragment
        implements ReleaseCheck.Listener {
    /** The repository as a link, and as a person reads it. ExtensionHostsTest reads the link. */
    static final String SOURCE_URL = "https://github.com/SysAdminDoc/HushPinterest";
    static final String SOURCE_ADDRESS = SOURCE_URL.substring(SOURCE_URL.indexOf("://") + 3);
    /** Where Support HushPinterest goes: the maintainer's Ko-fi page. ExtensionHostsTest reads the link. */
    static final String SUPPORT_URL = "https://ko-fi.com/X8K126YVER";
    static final String SUPPORT_ADDRESS = SUPPORT_URL.substring(SUPPORT_URL.indexOf("://") + 3);
    /** Pinterest's Gen AI interests page: `homefeed/edit/gen_ai_topics` opens the tuner on that tab (14.41.0). */
    static final String GEN_AI_INTERESTS_URL = "https://www.pinterest.com/homefeed/edit/gen_ai_topics";
    /** The key of Support HushPinterest, the settings home page's last row. It stores nothing. */
    static final String SUPPORT = "action_support_hushpinterest";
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
    /** The Android notification settings row's key, under Notifications. It stores nothing. */
    static final String NOTIFICATION_SETTINGS = "action_notification_settings";
    /** The HushPinterest language row's key. The choice is saved by its own setting, not under this name. */
    static final String LANGUAGE = "action_hushpinterest_language";
    /** The row that shows or hides Quick setups on the home page. The choice is saved by its own setting. */
    static final String QUICK_SETUPS_HOME = "action_quick_setups_home";

    /** Thrown by the next initialize() and then cleared: how a test reaches the recovery page. */
    static volatile RuntimeException failNextInitialization;

    /** The first row, which says whether HushPinterest runs now and whether the next start changes that. */
    @Nullable
    private Preference statusCard;

    /** The row that asks GitHub for the newest release now, and says what the last try found. */
    @Nullable
    private Preference checkNowRow;

    /** Where a settings file waiting on the person's answer is kept across the page being rebuilt. */
    static final String PENDING_IMPORT_STATE = "hushpinterest_pending_import";

    /**
     * A settings file that was read and waits on the person's answer, as
     * {@link SettingsBackup.Snapshot#toBundle()} wrote it, or null.
     */
    @Nullable
    Bundle pendingImport;

    /** The preview of {@link #pendingImport} while it's on screen. */
    @Nullable
    AlertDialog importPreview;

    /** The page's other dialogs that may still be on screen: the sections and Licenses. */
    private final List<Dialog> shownDialogs = new ArrayList<>();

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
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        if (savedInstanceState != null) pendingImport = savedInstanceState.getBundle(PENDING_IMPORT_STATE);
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
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        SettingsBackupPreference.onPageResumed(this);
        showSupportedLinks();
        showNotificationReadiness();
    }

    @Override
    public void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (pendingImport != null) outState.putBundle(PENDING_IMPORT_STATE, pendingImport);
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
        if (checkNowRow != null) {
            String result = ReleaseCheck.checkNowSummary();
            checkNowRow.setSummary(result);
            // Read as well as shown, but only for a check the user asked for: the daily check
            // that settings starts on its own ends the same way, and nobody is waiting on that.
            if (announceCheckResult && result != null) {
                announceCheckResult = false;
                sayCheckResult(result);
            }
        }
    }

    /**
     * The file picker's answer. Android finds this page by the name the framework gave it when
     * the picker was opened, and a page rebuilt while the picker was up is given the same name.
     */
    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (!DownloadFolderPreference.onResult(this, requestCode, resultCode, data)
                && !SaveSoundPreference.onResult(this, requestCode, resultCode, data)
                && !FontFilePreference.onResult(this, requestCode, resultCode, data)) {
            SettingsBackupPreference.onResult(this, requestCode, resultCode, data);
        }
    }

    /** Shows what the switches are saved as, after an import wrote them. */
    void refreshSwitches() {
        updateUIToSettingValues();
    }

    /** A picked font turned Custom font on: the switch shows it, and the restart row counts it. */
    void customFontTurnedOn() {
        refreshSwitches();
        noteRestartPending(Settings.CUSTOM_FONT, false);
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

        // Every row carries an icon, so all pages share one text edge. A switch that stops something
        // Pinterest does takes the stop sign.
        if (!Collections.disjoint(build, PatchFamily.FEED_PAGE)) {
            PreferenceCategory feed = category(screen, L10n.t("Feed"));
            if (build.contains(PatchFamily.HIDE_ADS)) {
                feed.addPreference(mark(toggle(context, Settings.HIDE_ADS, L10n.t("Hide ads"),
                        PatchFamily.HIDE_ADS.coverageSummary(L10n.t("Removes promoted pins from your home feed, "
                            + "search, related pins and boards, and hides "
                            + "panels that only hold ads."))), SettingsIcons.BLOCK));
            }
            if (build.contains(PatchFamily.HIDE_AI_PINS)) {
                feed.addPreference(mark(toggle(context, Settings.HIDE_AI_PINS, L10n.t("Hide AI-labeled pins"),
                        PatchFamily.HIDE_AI_PINS.coverageSummary(L10n.t("Removes pins that Pinterest labels as made "
                            + "or changed with AI from your home feed, search, related pins and other people's boards. "
                            + "AI images without the label still show."))), SettingsIcons.BLOCK));
                // Its own switch on the same list hook, so a build where that hook didn't go in has no row for it.
                if (PatchFamily.Capability.FEED_AI_PINS.installed()) {
                    feed.addPreference(mark(toggle(context, Settings.HIDE_AI_SELF_DESCRIBED, L10n.t("Hide pins that say they're AI"),
                            L10n.t("Removes pins without the label whose title or description calls them AI art, "
                                + "or that come from an AI image site. It goes by their words, so some still show.")),
                            SettingsIcons.BLOCK));
                }
                // The grid cell's draw, touch and click hooks: no row where they didn't go in.
                if (PatchFamily.Capability.BLUR_AI_PINS.installed()) {
                    feed.addPreference(mark(toggle(context, Settings.BLUR_AI_PINS, L10n.t("Blur AI pins instead"),
                            L10n.t("Pins the two switches above would take out stay in place, blurred, with the reason "
                                + "on top. Tap one to see it until you restart Pinterest. Video pins still go.")), SettingsIcons.BLOCK));
                }
                // Pinterest's Gen AI interests cut AI pins where they're picked, before any list reaches the hook.
                feed.addPreference(mark(pinterestAiSetting(context), SettingsIcons.OPENING));
                // The pin's label getter has a hook of its own, so a build without it has no row for it (#48).
                if (PatchFamily.Capability.AI_LABEL.installed()) {
                    feed.addPreference(mark(new AiLabelPreference(context), SettingsIcons.SETTINGS));
                }
                // The label's request field and early bind go in together or not at all (#48).
                if (PatchFamily.Capability.AI_LABEL_FIRST.installed()) {
                    feed.addPreference(mark(toggle(context, Settings.AI_LABEL_FIRST, L10n.t("Show the AI label right away"),
                            L10n.t("A pin Pinterest labels as AI shows its label as soon as its page opens, not after "
                                + "the likes load. Restart Pinterest to see the change.")), SettingsIcons.OPENING));
                }
            }
            patchToggle(feed, context, build, PatchFamily.HIDE_SHOPPING, Settings.HIDE_SHOPPING,
                    L10n.t("Hide shopping and product pins"), L10n.t("Hides product pins, shopping stories, other "
                        + "people's shop boards and Shop the look under pins. Your own boards and a pin's Visit "
                        + "button stay."), SettingsIcons.BLOCK);
            // Its own switch on Hide shopping's list hook, so a build where that hook didn't go in has no row for it (#6).
            if (build.contains(PatchFamily.HIDE_SHOPPING) && PatchFamily.Capability.FEED_SHOPPING.installed()) {
                feed.addPreference(mark(toggle(context, Settings.HIDE_PAID_LINKS, L10n.t("Hide Paid link pins"),
                        L10n.t("Removes pins tagged Paid link, whose links pay their creator, from your home feed, "
                            + "search, related pins and other people's boards. Your own pins stay.")), SettingsIcons.BLOCK));
            }
            patchToggle(feed, context, build, PatchFamily.FILTER_FEED, Settings.HIDE_VIDEO_PINS,
                    L10n.t("Hide video pins"), L10n.t("Removes pins that play a video from your home feed, search, "
                        + "related pins and other people's boards. Photos and GIFs stay."), SettingsIcons.BLOCK);
            // Its own hooks, on Home's request and pages: no row where they didn't go in.
            if (build.contains(PatchFamily.FILTER_FEED) && PatchFamily.Capability.FEED_SAVED_PINS.installed()) {
                feed.addPreference(mark(toggle(context, Settings.HIDE_SAVED_PINS, L10n.t("Hide pins you've already saved"),
                        L10n.t("Takes pins you've saved out of your home feed. Your boards still show them.")),
                        SettingsIcons.BLOCK));
            }
            // Its own hooks, on the search and More to explore requests and lists: no row where neither went in.
            if (build.contains(PatchFamily.FILTER_FEED) && (PatchFamily.Capability.FEED_SAVED_SEARCH.installed()
                    || PatchFamily.Capability.FEED_SAVED_RELATED.installed())) {
                feed.addPreference(mark(toggle(context, Settings.HIDE_SAVED_PINS_ELSEWHERE,
                        L10n.t("Hide saved pins in search and More to explore"),
                        L10n.t("Takes pins you've saved out of search results and the More to explore pins under a pin "
                            + "you open. Your boards still show them.")),
                        SettingsIcons.BLOCK));
            }
            // Its own hook on every pin cell, read with Home's page hook (#52): no rows where they didn't go in.
            if (build.contains(PatchFamily.FILTER_FEED) && PatchFamily.Capability.FEED_SEEN_PINS.installed()) {
                feed.addPreference(mark(toggle(context, Settings.HIDE_SEEN_PINS, L10n.t("Hide pins you've already seen"),
                        L10n.t("Takes pins you've scrolled past or opened on Home out of your home feed from then on. "
                            + "Boards still show them. The change shows the next time Home loads.")),
                        SettingsIcons.BLOCK));
                // Search's page hook carries it there too.
                if (PatchFamily.Capability.FEED_SAVED_SEARCH.installed()) {
                    feed.addPreference(mark(toggle(context, Settings.HIDE_SEEN_PINS_SEARCH, L10n.t("Hide seen pins in search"),
                            L10n.t("Search results leave out pins you've already seen, and pins you scroll past in search "
                                + "count as seen too.")),
                            SettingsIcons.BLOCK));
                }
                feed.addPreference(mark(new SeenPinsForPreference(context), SettingsIcons.SETTINGS));
                feed.addPreference(mark(new SeenPinsLimitPreference(context), SettingsIcons.SETTINGS));
                feed.addPreference(mark(forgetSeenPinsRow(context), SettingsIcons.DELETE));
            }
            // Its own hooks, on the list hook and the pin's feedback bubble: no row where neither went in.
            if (build.contains(PatchFamily.FILTER_FEED) && (PatchFamily.Capability.FEED_HOME_SUGGESTIONS.installed()
                    || PatchFamily.Capability.FEEDBACK_FLYOUT.installed())) {
                feed.addPreference(mark(toggle(context, Settings.HIDE_HOME_SUGGESTIONS, L10n.t("Hide Home suggestions"),
                        L10n.t("Takes the \"More ideas for your board\" and \"Inspired by your interests\" rows off Home, "
                            + "and the \"See more like this?\" bubble off pins. The change shows the next time Home loads.")),
                        SettingsIcons.BLOCK));
            }
            // Read off each page's story types on the list hook, the way Home suggestions are: no row without it.
            if (build.contains(PatchFamily.FILTER_FEED) && PatchFamily.Capability.FEED_HOME_SUGGESTIONS.installed()) {
                feed.addPreference(mark(toggle(context, Settings.HIDE_REFINE_SEARCH, L10n.t("Hide Refine your search"),
                        L10n.t("Takes the \"Refine your search\" lists of suggested searches out of search results, and "
                            + "the pins close up where they were. The change shows the next time results load.")),
                        SettingsIcons.BLOCK));
            }
            // A list rather than a switch, on Filter feed's hook: no row where that capability didn't go in.
            if (build.contains(PatchFamily.FILTER_FEED) && PatchFamily.Capability.FEED_MUTED_WORDS.installed()) {
                feed.addPreference(mark(new MutedWordsPreference(context), SettingsIcons.BLOCK));
                // Filter feed's grid cell hooks, the same ones Blur AI pins uses: no row where they didn't go in.
                if (PatchFamily.Capability.BLUR_FILTERED_PINS.installed()) {
                    feed.addPreference(mark(toggle(context, Settings.BLUR_MUTED_PINS, L10n.t("Blur muted pins instead"),
                            L10n.t("Pins your muted words would take out stay in place, blurred, with the reason on top. "
                                + "Tap one to see it until you restart Pinterest. Video pins still go.")), SettingsIcons.BLOCK));
                }
            }
            // Its own hooks, on block results and the Blocked accounts list (#65): no rows where they didn't go in.
            if (build.contains(PatchFamily.FILTER_FEED) && PatchFamily.Capability.FEED_BLOCKED_PEOPLE.installed()) {
                feed.addPreference(mark(toggle(context, Settings.HIDE_BLOCKED_PEOPLE,
                        L10n.t("Hide pins from people you've blocked"), blockedPeopleSummary()), SettingsIcons.BLOCK));
                if (PatchFamily.Capability.BLUR_FILTERED_PINS.installed()) {
                    feed.addPreference(mark(toggle(context, Settings.BLUR_BLOCKED_PINS, L10n.t("Blur blocked people's pins instead"),
                            L10n.t("Pins from people you've blocked stay in place, blurred, with the reason on top. "
                                + "Tap one to see it until you restart Pinterest. Video pins still go.")), SettingsIcons.BLOCK));
                }
                feed.addPreference(mark(forgetBlockedPeopleRow(context), SettingsIcons.DELETE));
            }
            // Its own hook, on the board's tab select: no row where it wasn't found.
            if (build.contains(PatchFamily.FILTER_FEED) && PatchFamily.Capability.BOARDS_OPEN_ON_SAVES.installed()) {
                feed.addPreference(mark(toggle(context, Settings.BOARDS_OPEN_ON_SAVES, L10n.t("Open boards on All saves"),
                        L10n.t("Boards open on All saves even when Pinterest's \"Show recommendations first\" is on for them, so "
                            + "its suggestions don't come first. The ideas tab is still one tap away, and nothing changes on your "
                            + "account. The change shows the next time you open a board.")), SettingsIcons.BLOCK));
            }
            patchToggle(feed, context, build, PatchFamily.KEEP_HOME_FEED, Settings.KEEP_HOME_FEED,
                    L10n.t("Keep Home feed"), L10n.t("Home keeps the pins you were looking at when you come back to "
                        + "Pinterest or to the Home tab. Pull down on Home to load new pins."), SettingsIcons.BLOCK);
            // Its own hook, on Home's Back handler: no row where that wasn't found.
            if (build.contains(PatchFamily.KEEP_HOME_FEED) && PatchFamily.Capability.HOME_BACK.installed()) {
                feed.addPreference(mark(toggle(context, Settings.BACK_LEAVES_HOME, L10n.t("Back leaves Home right away"),
                        L10n.t("When you've scrolled down Home, Back leaves Pinterest instead of jumping to the top "
                            + "and loading new pins first.")), SettingsIcons.BLOCK));
            }
            // Its own hook, on Home's refresh prompt: no row where that wasn't found.
            if (build.contains(PatchFamily.KEEP_HOME_FEED) && PatchFamily.Capability.REFRESH_PILL.installed()) {
                feed.addPreference(mark(toggle(context, Settings.HIDE_REFRESH_PILL, L10n.t("Hide the refresh pill"),
                        L10n.t("Home no longer shows the pill that offers new pins after you've been away. Pull down "
                            + "on Home when you want them.")), SettingsIcons.BLOCK));
            }
        }

        if (!Collections.disjoint(build, PatchFamily.PRIVACY_PAGE)) {
            PreferenceCategory privacy = category(screen, L10n.t("Privacy"));
            patchToggle(privacy, context, build, PatchFamily.DISABLE_ANALYTICS, Settings.DISABLE_ANALYTICS,
                    L10n.t("Disable analytics"), L10n.t("Stops usage reports and analytics tasks. Restart after turning "
                        + "off or pausing. Google's analytics stays off "
                        + "until you patch again without Disable analytics."), SettingsIcons.BLOCK);
            // Its own hooks: a build where Pinterest's invite logger or direct share wasn't found has no row
            // for Plain pin links, and then the row above it doesn't point at a switch that isn't there.
            boolean plainLinks = build.contains(PatchFamily.STRIP_LINK_TRACKING) && PatchFamily.Capability.PLAIN_PIN_LINKS.installed();
            patchToggle(privacy, context, build, PatchFamily.STRIP_LINK_TRACKING, Settings.STRIP_LINK_TRACKING,
                    L10n.t("Strip link tracking"), plainLinks
                        ? L10n.t("Removes tracking tags from copied and shared links. "
                            + "Short pin.it links stay unchanged unless Plain pin links is on.")
                        : L10n.t("Removes tracking tags from copied and shared links. "
                            + "Short pin.it links stay unchanged."), SettingsIcons.LINKS);
            if (plainLinks) {
                privacy.addPreference(mark(toggle(context, Settings.PLAIN_PIN_LINKS, L10n.t("Plain pin links"),
                        L10n.t("Replaces short and country-site pin links with pinterest.com links that don't identify who shared them. "
                                + "Unknown copied short links change only if a background check finds the pin. "
                                + "Sharing doesn't wait for that check.")),
                        SettingsIcons.LINKS));
            }
            patchToggle(privacy, context, build, PatchFamily.HIDE_ADVERTISING_ID, Settings.HIDE_ADVERTISING_ID,
                    L10n.t("Hide advertising ID"), L10n.t("Shows an empty ad ID with tracking limited, as if you deleted "
                        + "it in Android. Also stops Google's Block Store from keeping Pinterest's browser ID across reinstalls."),
                        SettingsIcons.BLOCK);
            patchToggle(privacy, context, build, PatchFamily.LIKE_COMMENT_HISTORY, Settings.LIKE_COMMENT_HISTORY,
                    L10n.t("Like and comment history"),
                    L10n.t("Keeps a list of the pins you like and the comments you post. Open it from Your likes and "
                        + "comments below. The list stays on this phone."), SettingsIcons.UPDATES);
            // The list it keeps, on the phone only, whether the switch is on or not.
            if (build.contains(PatchFamily.LIKE_COMMENT_HISTORY)) {
                privacy.addPreference(mark(new ActivityHistoryPreference(context), SettingsIcons.UPDATES));
            }
            // A patch-time fact with no switch: an explanation, so it takes the info mark.
            if (build.contains(PatchFamily.REMOVE_AD_TRACKING_PERMISSIONS)) {
                privacy.addPreference(mark(info(context, L10n.t("Remove ad tracking permissions"),
                        L10n.t("Pinterest can no longer use Google's ad ID permission or Android's ad services. "
                            + "This was set when you patched. Patch again without it to bring them back.")),
                        SettingsIcons.ABOUT));
            }
            if (build.contains(PatchFamily.SPOOF_SIGNATURE)) {
                privacy.addPreference(mark(info(context, L10n.t("Spoof signature for Google sign-in"),
                        L10n.t("Helps Google sign-in with XSpoofSignatures, or with microG-RE when GmsCore support is "
                            + "patched in too. Stock Google Play services ignores it. Set when patching. Patch again "
                            + "without it to remove it.")),
                        SettingsIcons.ABOUT));
            }
            if (build.contains(PatchFamily.GMS_CORE_SUPPORT)) {
                privacy.addPreference(mark(info(context, L10n.t("GmsCore support"),
                        L10n.t("Google sign-in and push notifications go through microG-RE instead of Google Play "
                            + "services, so microG-RE has to stay installed. Set when patching. Patch again without it "
                            + "to go back.")),
                        SettingsIcons.ABOUT));
            }
        }

        if (!Collections.disjoint(build, PatchFamily.ACTIONS_PAGE)) {
            PreferenceCategory actions = category(screen, L10n.t("Pin actions"));
            patchToggle(actions, context, build, PatchFamily.DOWNLOAD_PINS, Settings.DOWNLOAD_PINS,
                    L10n.t("Download pins"), L10n.t("Download a pin, or select several pins in a grid. Saves videos "
                        + "and original images, or the largest size Pinterest has."), SettingsIcons.DOWNLOADS);
            if (build.contains(PatchFamily.DOWNLOAD_PINS)) {
                // Download pins' second switch, drawn like Plain pin links: Pause turns it off with the first.
                actions.addPreference(mark(toggle(context, Settings.SAVE_IN_PINTEREST_FOLDER, L10n.t("Save in Pinterest's folder"),
                        L10n.t("Saves to Pictures/100PINT/Pins with Pinterest's own images, instead of the Download folder.")),
                        SettingsIcons.DOWNLOADS));
                actions.addPreference(mark(new DownloadFolderPreference(this, context), SettingsIcons.DOWNLOADS));
                // Android holds each download to the limits it was queued with, so the summaries say "new".
                actions.addPreference(mark(toggle(context, Settings.DOWNLOAD_UNMETERED_ONLY,
                        L10n.t("Download on unmetered networks only"),
                        L10n.t("New downloads wait for an unmetered network, usually home Wi-Fi. Metered Wi-Fi and most "
                            + "hotspots don't qualify. Queued downloads keep their original rule.")),
                        SettingsIcons.DOWNLOADS));
                actions.addPreference(mark(toggle(context, Settings.DOWNLOAD_NO_ROAMING, L10n.t("No downloads while roaming"),
                        L10n.t("New downloads avoid roaming data. They wait for Wi-Fi or your home mobile network. "
                            + "Queued downloads keep their original rule.")),
                        SettingsIcons.DOWNLOADS));
                actions.addPreference(mark(new DownloadHistoryPreference(context), SettingsIcons.DOWNLOADS));
                // Its own hook is the pin menu row Download pins already adds, so it shows wherever that is installed.
                if (PatchFamily.Capability.COPY_IMAGE.installed()) {
                    actions.addPreference(mark(toggle(context, Settings.COPY_IMAGE, L10n.t("Copy image"),
                            L10n.t("Adds Copy image to the pin menu. It puts the full-size picture on the clipboard, "
                                + "ready to paste into other apps. Needs Download pins on. Videos don't get the row.")),
                            SettingsIcons.DOWNLOADS));
                }
                if (PatchFamily.Capability.SHARE_IMAGE.installed()) {
                    actions.addPreference(mark(toggle(context, Settings.SHARE_IMAGE, L10n.t("Share image"),
                            L10n.t("Adds Share image to the pin menu. It sends the full-size picture itself, not a link, "
                                + "through Android's share menu. Needs Download pins on. Videos don't get the row.")),
                            SettingsIcons.DOWNLOADS));
                }
                if (PatchFamily.Capability.SAVE_AND_DOWNLOAD.installed()) {
                    actions.addPreference(mark(toggle(context, Settings.SAVE_DOWNLOADED_PINS, L10n.t("Save pins you download"),
                            L10n.t("Downloading a pin from its menu also saves it to your profile, unless it's saved already. "
                                + "Grid and board downloads aren't saved. Needs Download pins on.")),
                            SettingsIcons.DOWNLOADS));
                    actions.addPreference(mark(toggle(context, Settings.DOWNLOAD_SAVED_PINS, L10n.t("Download pins you save"),
                            L10n.t("Saving a pin also downloads it, from any screen. Needs Download pins on.")),
                            SettingsIcons.DOWNLOADS));
                }
            }
            patchToggle(actions, context, build, PatchFamily.DOWNLOAD_BOARD, Settings.DOWNLOAD_BOARD,
                    L10n.t("Download board"), L10n.t("Downloads up to 500 loaded pins, skipping those in Download history. "
                        + "Needs Download pins on. Scroll the board to load more."), SettingsIcons.DOWNLOADS);
            patchToggle(actions, context, build, PatchFamily.LONG_PRESS_DOWNLOAD, Settings.LONG_PRESS_DOWNLOAD,
                    L10n.t("Long-press download"), L10n.t("Adds Download to a grid pin's long-press menu. Slide onto it "
                        + "and release. Needs Download pins on."),
                    SettingsIcons.DOWNLOADS);
            // View has its own capability: a build without Pinterest's full-screen icon has no row for it.
            if (build.contains(PatchFamily.LONG_PRESS_DOWNLOAD) && PatchFamily.Capability.LONG_PRESS_VIEW.installed()) {
                actions.addPreference(mark(toggle(context, Settings.LONG_PRESS_VIEW, L10n.t("Long-press view"),
                        L10n.t("Adds View to a grid pin's long-press menu. It shows the picture full screen without "
                            + "opening the pin. Pinch or double-tap to zoom. Swipe sideways for the next pin, or up or "
                            + "down to close.")), SettingsIcons.SEARCH));
                actions.addPreference(mark(toggle(context, Settings.VIEWER_ARROWS, L10n.t("Arrows in View"),
                        L10n.t("Adds arrow buttons to View's full-screen picture for the pins before and after it in the "
                            + "grid. Swiping sideways works either way.")), SettingsIcons.SEARCH));
            }
            // Its own hook in the menu's touch handling: a build where that wasn't found has no row.
            if (build.contains(PatchFamily.LONG_PRESS_DOWNLOAD) && PatchFamily.Capability.LONG_PRESS_STAYS.installed()) {
                actions.addPreference(mark(toggle(context, Settings.LONG_PRESS_STAYS, L10n.t("Keep the long-press menu open"),
                        L10n.t("Lifting your finger off a grid pin's long-press menu without choosing leaves it open, "
                            + "so you can tap a button. Tap outside it or press Back to close it.")), SettingsIcons.DOWNLOADS));
            }
            // Their own hook: a build where the buttons' ids weren't found has no rows for them, and
            // Long-press download still works.
            if (build.contains(PatchFamily.LONG_PRESS_DOWNLOAD) && PatchFamily.Capability.LONG_PRESS_CHOICES.installed()) {
                actions.addPreference(mark(longPressChoice(context, Settings.LONG_PRESS_HIDE_SAVE,
                        L10n.t("Hide Save in the long-press menu"), L10n.t("Takes Pinterest's Save button out of a grid "
                            + "pin's long-press menu. Saving from the pin itself still works.")), SettingsIcons.BLOCK));
                actions.addPreference(mark(longPressChoice(context, Settings.LONG_PRESS_HIDE_SEND,
                        L10n.t("Hide Send in the long-press menu"), L10n.t("Takes Pinterest's Send button out of a grid "
                            + "pin's long-press menu. Sharing from the pin itself still works.")), SettingsIcons.BLOCK));
                actions.addPreference(mark(longPressChoice(context, Settings.LONG_PRESS_HIDE_SEND_APP,
                        L10n.t("Hide Send with an app in the long-press menu"), L10n.t("Takes the button that sends a pin "
                            + "straight to WhatsApp or the app you last shared with out of a grid pin's long-press menu. "
                            + "Send still lists every app.")), SettingsIcons.BLOCK));
                actions.addPreference(mark(longPressChoice(context, Settings.LONG_PRESS_HIDE_SEARCH,
                        L10n.t("Hide Search image in the long-press menu"), L10n.t("Takes Pinterest's Search image button "
                            + "out of a grid pin's long-press menu. The lens on a pin you open still searches.")), SettingsIcons.BLOCK));
            }
            patchToggle(actions, context, build, PatchFamily.SYSTEM_SHARE, Settings.SYSTEM_SHARE,
                    L10n.t("System share sheet"), L10n.t("Sharing a pin link opens Android's own share menu."), SettingsIcons.EXPORT);
        }

        if (!Collections.disjoint(build, PatchFamily.INTERFACE_PAGE)) {
            PreferenceCategory ui = category(screen, L10n.t("Interface"));
            patchToggle(ui, context, build, PatchFamily.HIDE_SCREENSHOT_SHARE, Settings.HIDE_SCREENSHOT_SHARE,
                    L10n.t("No screenshot share menu"),
                    L10n.t("Stops Pinterest from suggesting you share a screenshot. Screenshots still work. Restart "
                        + "Pinterest to see the change."), SettingsIcons.BLOCK);
            patchToggle(ui, context, build, PatchFamily.HIDE_ASSISTANT, Settings.HIDE_ASSISTANT,
                    L10n.t("Hide Assistant"),
                    L10n.t("Takes Pinterest's AI Assistant out of search, boards and pins. Search works as usual. "
                        + "The change shows the next time the screen updates."), SettingsIcons.BLOCK);
            patchToggle(ui, context, build, PatchFamily.HIDE_SEARCH_HISTORY, Settings.HIDE_SEARCH_HISTORY,
                    L10n.t("Hide search history"),
                    L10n.t("Hides your recent searches. It doesn't delete your account's search history. The change "
                        + "shows the next time the screen updates."), SettingsIcons.BLOCK);
            if (build.contains(PatchFamily.HIDE_SEARCH_HISTORY) && PatchFamily.Capability.SEARCH_LANDING.installed()) {
                ui.addPreference(mark(toggle(context, Settings.BLANK_SEARCH_PAGE, L10n.t("Blank Search page"),
                        L10n.t("Leaves only the search bar on the Search page, with nothing under it. Searching works "
                            + "as usual. The change shows the next time the page updates.")), SettingsIcons.BLOCK));
            }
            if (build.contains(PatchFamily.HIDE_SEARCH_HISTORY) && PatchFamily.Capability.SEARCH_SUGGESTIONS.installed()) {
                ui.addPreference(mark(toggle(context, Settings.HIDE_SEARCH_SUGGESTIONS, L10n.t("Hide suggested searches"),
                        L10n.t("The colored searches under the search bar on search results no longer show. The filter "
                            + "button stays. The change shows the next time you search.")), SettingsIcons.BLOCK));
            }
            patchToggle(ui, context, build, PatchFamily.HIDE_NAVIGATION_BUTTONS, Settings.HIDE_NAV_CREATE,
                    L10n.t("Hide Create button"), L10n.t("Hides Create in the bottom bar and at the top of Home. The "
                        + "change shows the next time they update."), SettingsIcons.BLOCK);
            patchToggle(ui, context, build, PatchFamily.HIDE_NAVIGATION_BUTTONS, Settings.HIDE_NAV_NOTIFICATIONS,
                    L10n.t("Hide Notifications button"), L10n.t("Hides Notifications in the bottom bar, and Notifications "
                        + "or Inbox at the top of Home. The change shows the next time they update."), SettingsIcons.BLOCK);
            patchToggle(ui, context, build, PatchFamily.HIDE_NAVIGATION_BUTTONS, Settings.HIDE_NAV_SEARCH,
                    L10n.t("Hide Search button"), L10n.t("Hides Search in the bottom bar. The change shows the next "
                        + "time the bar updates."), SettingsIcons.BLOCK);
            if (build.contains(PatchFamily.HIDE_NAVIGATION_BUTTONS) && PatchFamily.Capability.HOME_TABS.installed()) {
                ui.addPreference(mark(toggle(context, Settings.HIDE_HOME_TABS, L10n.t("Hide Home tabs"),
                        L10n.t("Takes the row of tabs, All and your board names, off the top of Home. The change "
                            + "shows the next time Home updates.")), SettingsIcons.BLOCK));
            }
            if (build.contains(PatchFamily.HIDE_NAVIGATION_BUTTONS) && PatchFamily.Capability.SEARCH_KEYBOARD.installed()) {
                ui.addPreference(mark(toggle(context, Settings.SEARCH_TAB_KEYBOARD, L10n.t("Second Search tap opens the keyboard"),
                        L10n.t("On the Search page, pressing Search in the bottom bar again puts the cursor in the "
                            + "search bar and opens the keyboard.")), SettingsIcons.SEARCH));
            }
            // Its own hook, on the dot Pinterest draws: no rows where that wasn't found.
            if (build.contains(PatchFamily.HIDE_NAVIGATION_BUTTONS) && PatchFamily.Capability.NAV_BADGE.installed()) {
                ui.addPreference(mark(toggle(context, Settings.HIDE_NAV_BADGE, L10n.t("Hide Notifications dot"),
                        L10n.t("Hides the red dot on Notifications in the bottom bar and at the top of Home. Your "
                            + "notifications still come in. The change shows the next time the dot updates.")),
                        SettingsIcons.BLOCK));
                ui.addPreference(mark(new NavBadgeColorPreference(context), SettingsIcons.DARK_MODE));
            }
            if (build.contains(PatchFamily.HIDE_NAVIGATION_BUTTONS) && PatchFamily.Capability.LANDING_TAB.installed()) {
                ui.addPreference(mark(new LandingTabPreference(context), SettingsIcons.SETTINGS));
            }
            patchToggle(ui, context, build, PatchFamily.HIDE_HEADER_BUTTONS, Settings.HIDE_HEADER_BUTTONS,
                    L10n.t("Hide header buttons"),
                    L10n.t("Hides the small icon buttons at the end of the top bar. Back, text buttons and account "
                        + "controls stay. The change shows the next time the bar updates."), SettingsIcons.BLOCK);
            if (build.contains(PatchFamily.HIDE_HEADER_BUTTONS) && PatchFamily.Capability.CREATOR_HUB.installed()) {
                ui.addPreference(mark(toggle(context, Settings.HIDE_CREATOR_HUB, L10n.t("Hide Creator Hub and board suggestions"),
                        L10n.t("Takes the Creator Hub button and the \"Keep track of what inspires you\" board "
                            + "suggestions off your profile. Creator Hub is still in Pinterest's settings. The change "
                            + "shows the next time your profile loads.")), SettingsIcons.BLOCK));
            }
            // Each surface has its own hook and its own switch, so a build where Pinterest's bottom bar, comments,
            // pin menu, Save to sheet, other sheets or board and profile buttons weren't found has no row for them,
            // and the rows it does have keep their own words.
            if (build.contains(PatchFamily.AMOLED_BLACK) && PatchFamily.Capability.BOTTOM_BAR.installed()) {
                ui.addPreference(mark(toggle(context, Settings.BLACK_BOTTOM_BAR, L10n.t("Black bottom bar"),
                        L10n.t("In dark mode, paints the bottom bar pure black to match the page, which also saves a "
                            + "little battery on OLED screens. Light mode stays as it is. The change shows the next time "
                            + "the bar redraws.")), SettingsIcons.DARK_MODE));
                // The strip under the bar keeps Pinterest's color unless asked for (#56, #48).
                ui.addPreference(mark(toggle(context, Settings.BLACK_GESTURE_STRIP, L10n.t("Black gesture strip"),
                        L10n.t("In dark mode, paints the strip behind the gesture bar or navigation buttons pure black "
                            + "once Pinterest's launch logo is gone. Black bottom bar alone leaves that strip in Pinterest's "
                            + "color. Light mode stays as it is.")),
                        SettingsIcons.DARK_MODE));
            }
            if (build.contains(PatchFamily.AMOLED_BLACK) && PatchFamily.Capability.BLACK_COMMENTS.installed()) {
                ui.addPreference(mark(toggle(context, Settings.BLACK_COMMENTS, L10n.t("Black comments"),
                        L10n.t("In dark mode, paints the comments sheet and its reply bar pure black. Light mode stays "
                            + "as it is. The change shows the next time you open comments.")), SettingsIcons.DARK_MODE));
            }
            if (build.contains(PatchFamily.AMOLED_BLACK) && PatchFamily.Capability.BLACK_PIN_MENU.installed()) {
                ui.addPreference(mark(toggle(context, Settings.BLACK_PIN_MENU, L10n.t("Black pin menu"),
                        L10n.t("In dark mode, paints a pin's menu pure black. Light mode stays as it is. The change "
                            + "shows the next time you open the menu.")), SettingsIcons.DARK_MODE));
            }
            if (build.contains(PatchFamily.AMOLED_BLACK) && PatchFamily.Capability.BLACK_SAVE_SHEET.installed()) {
                ui.addPreference(mark(toggle(context, Settings.BLACK_SAVE_SHEET, L10n.t("Black Save to sheet"),
                        L10n.t("In dark mode, paints the sheet that lists your boards when you save a pin pure black. "
                            + "Light mode stays as it is. The change shows the next time you save a pin.")),
                        SettingsIcons.DARK_MODE));
            }
            if (build.contains(PatchFamily.AMOLED_BLACK) && PatchFamily.Capability.BLACK_SHEETS.installed()) {
                ui.addPreference(mark(toggle(context, Settings.BLACK_SHEETS, L10n.t("Black menus and sheets"),
                        L10n.t("In dark mode, paints the other menus and sheets that slide up pure black, such as Create and "
                            + "a board's sort and options menus. Light mode stays as it is. The change shows the next time "
                            + "you open one.")),
                        SettingsIcons.DARK_MODE));
            }
            if (build.contains(PatchFamily.AMOLED_BLACK) && PatchFamily.Capability.BLACK_BOARDS.installed()) {
                ui.addPreference(mark(toggle(context, Settings.BLACK_BOARDS, L10n.t("Black board and profile buttons"),
                        L10n.t("In dark mode, paints the gray bar that floats over a board and the filter buttons on your "
                            + "profile pure black, along with the empty cover on Edit board. Light mode stays as it is. The "
                            + "change shows the next time you open a board or your profile.")),
                        SettingsIcons.DARK_MODE));
            }
            if (build.contains(PatchFamily.AMOLED_BLACK) && PatchFamily.Capability.BLACK_TOASTS.installed()) {
                ui.addPreference(mark(toggle(context, Settings.BLACK_TOASTS, L10n.t("Black toasts"),
                        L10n.t("In dark mode, paints the messages Pinterest pops up, such as the one after you save or "
                            + "download a pin, pure black. Light mode stays as it is. The change shows on the next message.")),
                        SettingsIcons.DARK_MODE));
            }
            if (build.contains(PatchFamily.AMOLED_BLACK) && (PatchFamily.Capability.BLACK_BUTTONS.installed()
                    || PatchFamily.Capability.BLACK_SEARCH_GUIDES.installed()
                    || PatchFamily.Capability.BLACK_SETTINGS_CARD.installed()
                    || PatchFamily.Capability.BLACK_SEARCH_BUBBLES.installed())) {
                ui.addPreference(mark(toggle(context, Settings.BLACK_BUTTONS, L10n.t("Black buttons"),
                        L10n.t("In dark mode, paints Pinterest's gray buttons, such as Message and Edit profile on a "
                            + "profile, pure black and keeps their labels. The chips over search results and the Refine your "
                            + "search rows go black too, and so does your account card in settings. Light mode stays as it "
                            + "is. The change shows the "
                            + "next time Pinterest draws a button.")),
                        SettingsIcons.DARK_MODE));
            }
            // Pinterest's own see-through navigation, which it shows only to some accounts (#56).
            if (build.contains(PatchFamily.AMOLED_BLACK) && PatchFamily.Capability.TRANSPARENT_GESTURE_BAR.installed()) {
                ui.addPreference(mark(toggle(context, Settings.TRANSPARENT_GESTURE_BAR, L10n.t("Transparent gesture bar"),
                        L10n.t("Lets the page show through behind the gesture bar or navigation buttons at the bottom of "
                            + "the screen. Pinterest already does this for some accounts. Its bottom bar moves up to stay "
                            + "clear of the gesture bar. A change applies the next time Pinterest starts.")),
                        SettingsIcons.DARK_MODE));
            }
            // The band behind the clock, cleared the same way, with the icons kept readable, and an
            // open pin scrolling up under it (#56). A build whose pin pages weren't found keeps pins
            // below the status bar, and its row doesn't promise otherwise.
            if (build.contains(PatchFamily.AMOLED_BLACK) && PatchFamily.Capability.TRANSPARENT_STATUS_BAR.installed()) {
                ui.addPreference(mark(toggle(context, Settings.TRANSPARENT_STATUS_BAR, L10n.t("Transparent status bar"),
                        PatchFamily.Capability.PIN_UNDER_STATUS_BAR.installed()
                            ? L10n.t("Lets the page show through behind the status bar at the top of the screen, where the "
                                + "clock sits. An open pin scrolls up under it. The clock and icons stay readable on light "
                                + "and dark pages. A change applies the next time Pinterest starts.")
                            : L10n.t("Lets the page show through behind the status bar at the top of the screen, where the "
                                + "clock sits. The clock and icons stay readable on light and dark pages. A change applies "
                                + "the next time Pinterest starts.")),
                        SettingsIcons.DARK_MODE));
            }
            patchToggle(ui, context, build, PatchFamily.HIDE_CLOSEUP_BUTTONS, Settings.HIDE_CLOSEUP_BACK,
                    L10n.t("Hide back arrow on pins"),
                    L10n.t("Hides the back arrow that floats over a pin you open. Your phone's back gesture or button "
                        + "still leaves the pin. The change shows on the next pin you open."), SettingsIcons.BLOCK);
            patchToggle(ui, context, build, PatchFamily.HIDE_CLOSEUP_BUTTONS, Settings.HIDE_CLOSEUP_LENS,
                    L10n.t("Hide lens button on pins"),
                    L10n.t("Hides the visual search button in the corner of a pin you open. Search image in the pin "
                        + "menu still works. The change shows on the next pin you open."), SettingsIcons.BLOCK);
            // Its own hook: a build where the label's flag wasn't found has no row for it, and both
            // buttons above still work.
            if (build.contains(PatchFamily.HIDE_CLOSEUP_BUTTONS) && PatchFamily.Capability.CLOSEUP_SEARCH_LABEL.installed()) {
                ui.addPreference(mark(toggle(context, Settings.HIDE_CLOSEUP_SEARCH_LABEL, L10n.t("Hide Search image label on pins"),
                        L10n.t("Keeps the lens button on a pin you open but leaves off its glow and the Search image "
                            + "label Pinterest adds to it on your first pins each day. Tapping the lens still searches. "
                            + "The change shows on the next pin you open.")), SettingsIcons.BLOCK));
            }
            if (build.contains(PatchFamily.HIDE_CLOSEUP_BUTTONS) && PatchFamily.Capability.CLOSEUP_ACTION_BAR.installed()) {
                ui.addPreference(mark(toggle(context, Settings.HIDE_CLOSEUP_LIKE, L10n.t("Hide like button on pins"),
                        L10n.t("Hides the heart under a pin you open, along with its count. The change shows on the "
                            + "next pin you open.")), SettingsIcons.BLOCK));
                ui.addPreference(mark(toggle(context, Settings.HIDE_CLOSEUP_COMMENTS, L10n.t("Hide comment button on pins"),
                        L10n.t("Hides the comment button under a pin you open. The change shows on the next pin you "
                            + "open.")), SettingsIcons.BLOCK));
                ui.addPreference(mark(toggle(context, Settings.HIDE_CLOSEUP_SHARE, L10n.t("Hide share button on pins"),
                        L10n.t("Hides the share button under a pin you open. The change shows on the next pin you "
                            + "open.")), SettingsIcons.BLOCK));
                ui.addPreference(mark(toggle(context, Settings.HIDE_CLOSEUP_MORE, L10n.t("Hide more button on pins"),
                        L10n.t("Hides the three dots under a pin you open. Their menu, Download pin included, can't be "
                            + "opened from that page while this is on. The change shows on the next pin you open.")),
                        SettingsIcons.BLOCK));
            }
            if (build.contains(PatchFamily.HIDE_CLOSEUP_BUTTONS) && PatchFamily.Capability.CLOSEUP_REMIX.installed()) {
                ui.addPreference(mark(toggle(context, Settings.HIDE_CLOSEUP_REMIX, L10n.t("Hide Remix button on pins"),
                        L10n.t("Hides the Remix button on a pin you open. The change shows on the next pin you open.")),
                        SettingsIcons.BLOCK));
            }
            if (build.contains(PatchFamily.HIDE_CLOSEUP_BUTTONS) && PatchFamily.Capability.CLOSEUP_SHUFFLES.installed()) {
                ui.addPreference(mark(toggle(context, Settings.HIDE_CLOSEUP_SHUFFLES, L10n.t("Hide Made with Shuffles"),
                        L10n.t("Takes the Made with Shuffles label off the picture of a pin made in Pinterest's "
                            + "Shuffles app. The change shows on the next pin you open.")), SettingsIcons.BLOCK));
            }
            if (build.contains(PatchFamily.HIDE_CLOSEUP_BUTTONS) && PatchFamily.Capability.CLOSEUP_REMIXED_FROM.installed()) {
                ui.addPreference(mark(toggle(context, Settings.HIDE_CLOSEUP_REMIXED_FROM, L10n.t("Hide Remixed from"),
                        L10n.t("Takes the Remixed from line, with the name of the pin it came from, off a remixed pin "
                            + "you open. The change shows on the next pin you open.")), SettingsIcons.BLOCK));
            }
            if (build.contains(PatchFamily.HIDE_CLOSEUP_BUTTONS) && PatchFamily.Capability.CLOSEUP_VISIT_SITE.installed()) {
                ui.addPreference(mark(toggle(context, Settings.HIDE_CLOSEUP_VISIT_SITE, L10n.t("Hide Visit site button on pins"),
                        L10n.t("Hides the Visit site button under a pin that links to a website. The change shows on "
                            + "the next pin you open.")), SettingsIcons.BLOCK));
            }
            if (build.contains(PatchFamily.HIDE_CLOSEUP_BUTTONS) && PatchFamily.Capability.CLOSEUP_SAVE_BUTTON.installed()) {
                ui.addPreference(mark(toggle(context, Settings.SMALLER_SAVE_BUTTON, L10n.t("Smaller Save button on pins"),
                        L10n.t("Shrinks the red Save button on a pin you open to four fifths of its size, keeping its "
                            + "spot at the end of the row. The change shows on the next pin you open.")),
                        SettingsIcons.TOOLS));
                ui.addPreference(mark(new SaveButtonColorPreference(context), SettingsIcons.DARK_MODE));
                ui.addPreference(mark(toggle(context, Settings.SAVE_COLOR_ON_RED_BUTTONS, L10n.t("Save color on other red buttons"),
                        L10n.t("Paints Pinterest's other red buttons, such as Follow and Done, the color you picked for "
                            + "the Save button. Pick that color first. The change shows the next time Pinterest draws a "
                            + "button.")),
                        SettingsIcons.DARK_MODE));
            }
            patchToggle(ui, context, build, PatchFamily.HIDE_CREATOR_NAME, Settings.HIDE_CREATOR_NAME,
                    L10n.t("Hide creator name on pins"),
                    L10n.t("Hides the creator's name and badge under a pin you open. Their picture stays and still "
                        + "opens their profile. The change shows on the next pin you open."), SettingsIcons.BLOCK);
            patchToggle(ui, context, build, PatchFamily.HIDE_PIN_AUTHOR, Settings.HIDE_PIN_AUTHOR,
                    L10n.t("Hide pin author"),
                    L10n.t("Removes the creator's whole row, picture and name included, from under a pin you open. The "
                        + "change shows on the next pin you open."), SettingsIcons.BLOCK);
            patchToggle(ui, context, build, PatchFamily.HIDE_PIN_DESCRIPTION, Settings.HIDE_PIN_DESCRIPTION,
                    L10n.t("Hide pin title and description"),
                    L10n.t("Removes the title and description under a pin you open. The likes and comments bar stays, "
                        + "and so do the posted date and image size when they're on. The change shows on the next pin "
                        + "you open."), SettingsIcons.BLOCK);
            // The grid's title and its "..." button each have a hook of their own (#57).
            if (build.contains(PatchFamily.HIDE_PIN_DESCRIPTION) && PatchFamily.Capability.GRID_TITLES.installed()) {
                ui.addPreference(mark(toggle(context, Settings.HIDE_GRID_TITLES, L10n.t("Hide titles under grid pins"),
                        L10n.t("Takes the title off the pins in Home, search, boards and related pins, with no space "
                            + "left behind. The change shows the next time a list loads.")), SettingsIcons.BLOCK));
            }
            if (build.contains(PatchFamily.HIDE_PIN_DESCRIPTION) && PatchFamily.Capability.GRID_MENU_BUTTON.installed()) {
                ui.addPreference(mark(toggle(context, Settings.HIDE_GRID_MENU_BUTTON, L10n.t("Hide the menu button under grid pins"),
                        L10n.t("Takes the three dots off the pins in Home, search, boards and related pins. Long-press "
                            + "a pin to open its menu. The change shows the next time a list loads.")), SettingsIcons.BLOCK));
            }
            patchToggle(ui, context, build, PatchFamily.SHOW_IMAGE_SIZE, Settings.SHOW_IMAGE_SIZE,
                    L10n.t("Show image size"),
                    L10n.t("Shows a picture's size under it when you open a pin, beside the posted date when that's "
                        + "on. Pick width and height, file size or both in the next row. It reads the largest copy "
                        + "Pinterest sends the app, which can be smaller than the original upload. Videos show "
                        + "nothing. The change shows on the next pin you open."), SettingsIcons.TOOLS);
            if (build.contains(PatchFamily.SHOW_IMAGE_SIZE) && PatchFamily.Capability.IMAGE_SIZE.installed()) {
                ui.addPreference(mark(new ImageSizeShowsPreference(context), SettingsIcons.SETTINGS));
            }
            patchToggle(ui, context, build, PatchFamily.SWIPE_TO_CLOSE_PINS, Settings.SWIPE_TO_CLOSE_PINS,
                    L10n.t("Swipe down to close pins"),
                    L10n.t("Close a pin you opened by pulling it down. Pinterest built this gesture but only gives it to "
                        + "some accounts. Back and the back arrow work as before. The change shows on the next pin you "
                        + "open."), SettingsIcons.TOOLS);
            // Its own hook in Pinterest's pin pages: a build where those weren't found has no row.
            if (build.contains(PatchFamily.SWIPE_TO_CLOSE_PINS) && PatchFamily.Capability.PIN_PAGE_ARROWS.installed()) {
                ui.addPreference(mark(toggle(context, Settings.PIN_PAGE_ARROWS, L10n.t("Arrows on pin pages"),
                        L10n.t("Adds arrow buttons to a pin you opened for the pins before and after it, where a sideways "
                            + "swipe would take you. Swiping works either way. Drag an arrow to move it anywhere, and "
                            + "it stays there on every pin. The change shows on the next pin you open.")), SettingsIcons.TOOLS));
                ui.addPreference(mark(toggle(context, Settings.PLAIN_ARROWS, L10n.t("Plain arrows"),
                        L10n.t("Draws the arrows on pin pages without their dark circle, with a soft shadow so they still "
                            + "show on a white picture.")), SettingsIcons.SETTINGS));
                ui.addPreference(mark(putArrowsBackRow(context), SettingsIcons.SETTINGS));
            }
            // Its own hook in Pinterest's activity: a build where that wasn't found has no row.
            if (build.contains(PatchFamily.SWIPE_TO_CLOSE_PINS) && PatchFamily.Capability.VOLUME_KEYS.installed()) {
                ui.addPreference(mark(toggle(context, Settings.VOLUME_KEYS_CHANGE_PINS, L10n.t("Volume buttons change pins"),
                        L10n.t("On a pin you opened, and in View, volume down goes to the next pin and volume up to the "
                            + "one before. While it's on, the volume buttons don't change the volume there, videos "
                            + "included. Everywhere else they work as always.")), SettingsIcons.TOOLS));
            }
            patchToggle(ui, context, build, PatchFamily.FULL_SIZE_PROFILE_PHOTOS, Settings.FULL_SIZE_PROFILE_PHOTOS,
                    L10n.t("Full-size profile photos"),
                    L10n.t("Tap someone's profile photo on their profile to see it full size. Pinterest already does this "
                        + "for some accounts. The change shows on the next profile you open."), SettingsIcons.TOOLS);
            patchToggle(ui, context, build, PatchFamily.BEST_VIDEO_QUALITY, Settings.BEST_VIDEO_QUALITY,
                    L10n.t("Best video quality"),
                    L10n.t("Plays videos at the largest size Pinterest has instead of capping them. Pinterest already does "
                        + "this for some accounts. It uses more data. The change shows on the next video you open."), SettingsIcons.TOOLS);
            patchToggle(ui, context, build, PatchFamily.PIN_VIDEO_PLAYBACK, Settings.NO_PIN_VIDEO_AUTOPLAY,
                    L10n.t("Don't autoplay pin videos"),
                    L10n.t("A video on a pin you open or swipe to waits for you to tap play instead of starting on its own. "
                        + "A pin you go back to stays paused too. The change shows on the next pin you open."), SettingsIcons.TOOLS);
            patchToggle(ui, context, build, PatchFamily.PIN_VIDEO_PLAYBACK, Settings.START_PIN_VIDEOS_MUTED,
                    L10n.t("Start pin videos muted"),
                    L10n.t("Every pin video you open or swipe to starts with the sound off, even if you turned it on for the "
                        + "last one. Tap the speaker to hear it. The change shows on the next pin you open."), SettingsIcons.TOOLS);
            patchToggle(ui, context, build, PatchFamily.HIDE_HIGHLIGHT_RING, Settings.HIDE_HIGHLIGHT_RING,
                    L10n.t("Hide blue highlight ring"),
                    L10n.t("Stops the thick blue ring Pinterest draws over buttons such as Save to point out a feature."), SettingsIcons.BLOCK);
            patchToggle(ui, context, build, PatchFamily.HIDE_VISUAL_SEARCH_THUMBNAILS, Settings.HIDE_VISUAL_SEARCH_THUMBNAILS,
                    L10n.t("Hide visual search thumbnails"),
                    L10n.t("Keeps a pin's lens button plain, without the little stack of cropped pictures Pinterest "
                        + "puts on it. The change shows on the next pin you open."), SettingsIcons.BLOCK);
            patchToggle(ui, context, build, PatchFamily.PINCH_TO_ZOOM_ONLY, Settings.PINCH_TO_ZOOM_ONLY,
                    L10n.t("Pinch to zoom only"),
                    L10n.t("Pinching a pin's picture opens it full screen, where you can zoom in and drag it around, instead "
                        + "of loading pins that look like it. The change shows the next time you pinch a pin."), SettingsIcons.TOOLS);
            patchToggle(ui, context, build, PatchFamily.HIDE_RELATED_PINS, Settings.HIDE_RELATED_PINS,
                    L10n.t("Hide related pins"),
                    L10n.t("Leaves the grid of more pins out from under a pin you open, so it doesn't load. "
                        + "The change shows on the next pin you open."), SettingsIcons.BLOCK);
            patchToggle(ui, context, build, PatchFamily.FOLD_RELATED_PINS, Settings.FOLD_RELATED_PINS,
                    L10n.t("Fold related pins"),
                    L10n.t("Puts an arrow under a pin you open. Related pins stay folded and don't load until you tap "
                        + "it, and tapping again folds them. Your last choice is kept. Hide related pins wins when "
                        + "both are on. The change shows on the next pin you open."), SettingsIcons.TOOLS);
            patchToggle(ui, context, build, PatchFamily.LET_SCREEN_SLEEP, Settings.LET_SCREEN_SLEEP,
                    L10n.t("Let the screen sleep"),
                    L10n.t("Pinterest keeps the screen on while a video is on it, playing or not, so an open pin "
                        + "can keep the phone awake. With this on, the screen turns off after your phone's usual "
                        + "timeout, videos included. The change shows on the next pin you open."), SettingsIcons.TOOLS);
            patchToggle(ui, context, build, PatchFamily.CUSTOM_SAVE_SOUND, Settings.CUSTOM_SAVE_SOUND,
                    L10n.t("Custom save sound"),
                    L10n.t("Plays the sound you pick below when you save a pin, instead of Pinterest's. With no sound "
                        + "picked, Pinterest's plays."), SettingsIcons.BELL);
            if (build.contains(PatchFamily.CUSTOM_SAVE_SOUND)) {
                ui.addPreference(mark(new SaveSoundPreference(this, context), SettingsIcons.BELL));
                // Its own hook, on Pinterest's chime for a save into a board: no row where that wasn't found.
                if (PatchFamily.Capability.BOARD_SAVE_SOUND.installed()) {
                    ui.addPreference(mark(new SaveSoundPreference(this, context, true), SettingsIcons.BELL));
                }
                ui.addPreference(mark(new SaveSoundVolumePreference(context), SettingsIcons.BELL));
                ui.addPreference(mark(new SaveSoundVolumePreference(context, true), SettingsIcons.BELL));
            }
            patchToggle(ui, context, build, PatchFamily.CUSTOM_SPLASH_LOGO, Settings.CUSTOM_SPLASH_LOGO,
                    L10n.t("Custom splash logo"),
                    L10n.t("Shows the logo picked when patching on the screen you see while Pinterest starts, "
                        + "instead of Pinterest's. Android 13 and newer. It shows from the next start."),
                    SettingsIcons.OPENING);
            patchToggle(ui, context, build, PatchFamily.CUSTOM_FONT, Settings.CUSTOM_FONT,
                    L10n.t("Custom font"),
                    L10n.t("Shows Pinterest's text in the font you pick below, the system font or a font file. "
                        + "Icons keep their own font. Restart Pinterest to see the change."), SettingsIcons.TOOLS);
            if (build.contains(PatchFamily.CUSTOM_FONT)) {
                ui.addPreference(mark(new FontFilePreference(this, context), SettingsIcons.TOOLS));
            }
            patchToggle(ui, context, build, PatchFamily.BOARD_TABS, Settings.HIDE_BOARD_TAB_BUTTON,
                    L10n.t("Hide See board on board tabs"),
                    L10n.t("Takes the See board button off the picture at the top of a board tab on Home. "
                        + "The change shows the next time the tab opens."), SettingsIcons.BLOCK);
            patchToggle(ui, context, build, PatchFamily.BOARD_TABS, Settings.HIDE_BOARD_TAB_SUBTITLE,
                    L10n.t("Hide More ideas for on board tabs"),
                    L10n.t("Takes More ideas for and any other small text off that picture, so only the board "
                        + "name is left. The change shows the next time the tab opens."), SettingsIcons.BLOCK);
            if (build.contains(PatchFamily.BOARD_TABS)) {
                ui.addPreference(mark(new BoardTabPositionPreference(context), SettingsIcons.SETTINGS));
            }
            if (build.contains(PatchFamily.BOARD_TABS) && PatchFamily.Capability.BOARD_TAB_COVERS.installed()) {
                ui.addPreference(mark(toggle(context, Settings.BOARD_TAB_COVERS, L10n.t("Choose board tab covers"),
                        L10n.t("Long-press the picture at the top of a board tab on Home to keep it, use a pin "
                            + "or a photo, or go black.")), SettingsIcons.SETTINGS));
            }
            patchToggle(ui, context, build, PatchFamily.HIDE_PIN_MENU_ITEMS, Settings.HIDE_PIN_MENU_COLLAGE,
                    L10n.t("Hide collage menu items"),
                    L10n.t("Hides Add to collage and Remix collage in pin menus you open from now on. A menu that's "
                        + "already open won't change."), SettingsIcons.BLOCK);
            patchToggle(ui, context, build, PatchFamily.HIDE_PIN_MENU_ITEMS, Settings.HIDE_PIN_MENU_VISUAL_SEARCH,
                    L10n.t("Hide Search image menu item"),
                    L10n.t("Hides Search image in pin menus you open from now on. A menu that's already open won't "
                        + "change."), SettingsIcons.BLOCK);
            patchToggle(ui, context, build, PatchFamily.HIDE_PIN_MENU_ITEMS, Settings.HIDE_PIN_MENU_PIN_BOOST,
                    L10n.t("Hide Promote pin menu item"),
                    L10n.t("Hides Promote pin in pin menus you open from now on. A menu that's already open won't "
                        + "change."), SettingsIcons.BLOCK);
            if (build.contains(PatchFamily.HIDE_PIN_MENU_ITEMS) && PatchFamily.Capability.PIN_MENU_ROWS.installed()) {
                ui.addPreference(mark(toggle(context, Settings.HIDE_PIN_MENU_ROWS, L10n.t("Hide pin menu rows"),
                        L10n.t("Hides the rows you pick below from pin menus you open from now on. A menu that's "
                            + "already open won't change.")), SettingsIcons.BLOCK));
                ui.addPreference(mark(new PinMenuRowsPreference(this, context), SettingsIcons.BLOCK));
            }
            patchToggle(ui, context, build, PatchFamily.HIDE_COMMENTS, Settings.HIDE_COMMENTS,
                    L10n.t("Hide comments"),
                    L10n.t("Hides comments and comment previews under pins. It doesn't change who can comment. The "
                        + "change shows the next time the screen updates."), SettingsIcons.BLOCK);
            // Its own hooks: a build where the suggested replies row wasn't found has no row for it, and
            // Hide comments above it still works.
            if (build.contains(PatchFamily.HIDE_COMMENTS) && PatchFamily.Capability.SUGGESTED_REPLIES.installed()) {
                ui.addPreference(mark(toggle(context, Settings.HIDE_SUGGESTED_REPLIES, L10n.t("Hide suggested replies"),
                        L10n.t("Hides the row of suggested replies next to the comment box. You can still write and "
                            + "post your own comment. The change shows the next time you open comments.")),
                        SettingsIcons.BLOCK));
            }
            // The previews collapse under Hide comments too, so with it on this switch can't bring
            // them back. The row says so then (updatePreferenceAvailability keeps that current) and
            // keeps its own saved choice for when it's off.
            if (build.contains(PatchFamily.HIDE_COMMENTS) && PatchFamily.Capability.COMMENT_PREVIEWS.installed()) {
                ui.addPreference(mark(toggle(context, Settings.HIDE_COMMENT_PREVIEWS, L10n.t("Hide comment previews"),
                        commentPreviewsSummary(Settings.HIDE_COMMENTS.savedValue())), SettingsIcons.BLOCK));
            }
            patchToggle(ui, context, build, PatchFamily.HIDE_TOPIC_SUGGESTIONS, Settings.HIDE_TOPIC_SUGGESTIONS,
                    L10n.t("Hide topic suggestions"),
                    L10n.t("Hides the \"Ideas you might love\" row of topic bubbles under pins the next time Pinterest shows it. Comments and related pins stay."), SettingsIcons.BLOCK);
            patchToggle(ui, context, build, PatchFamily.QUIET_EMAIL_REMINDER, Settings.QUIET_EMAIL_REMINDER,
                    L10n.t("Quiet email reminders"),
                    L10n.t("Dismisses the optional reminder to confirm your email. A reminder that's already open "
                        + "stays. Account checks and sign-in still work as usual."), SettingsIcons.BELL);
            patchToggle(ui, context, build, PatchFamily.HIDE_SURVEY_PROMPTS, Settings.HIDE_SURVEY_PROMPTS,
                    L10n.t("Hide survey prompts"),
                    L10n.t("Turns down Pinterest's \"Got a minute?\" survey invite before it pops up, the way Maybe later "
                        + "does, so that survey doesn't come back. Advertiser-sponsored polls don't pop up either. An "
                        + "invite that's already open stays."), SettingsIcons.BELL);
            patchToggle(ui, context, build, PatchFamily.HIDE_POPUP_BANNERS, Settings.HIDE_POPUP_BANNERS,
                    L10n.t("Hide pop-up banners"),
                    L10n.t("Closes the banners Pinterest pops up over your feed, such as \"Shop recommended merchants\", the way their X does, so that one doesn't come back. A banner that's already open stays."), SettingsIcons.BELL);
            // Its own hook, on the activity that shows the banner: no row where that wasn't found.
            if (build.contains(PatchFamily.HIDE_POPUP_BANNERS) && PatchFamily.Capability.OFFLINE_BANNER.installed()) {
                ui.addPreference(mark(toggle(context, Settings.HIDE_OFFLINE_BANNER, L10n.t("Hide offline banner"),
                        L10n.t("The bar at the top that says you're offline, then back online, no longer shows. The "
                            + "change shows the next time your connection drops.")), SettingsIcons.BELL));
            }
            // Its own hooks, on the store that keeps Pinterest's tips: no row where they weren't found.
            if (build.contains(PatchFamily.HIDE_POPUP_BANNERS) && PatchFamily.Capability.TIPS.installed()) {
                ui.addPreference(mark(toggle(context, Settings.HIDE_TIPS, L10n.t("Hide tips and tooltips"),
                        L10n.t("Turns down Pinterest's how-to tips, like the hint on the Save button, the "
                            + "first-time tours it shows again and the \"Invite collaborators\" pop-up after you save. "
                            + "A tip that's already open stays.")), SettingsIcons.BELL));
            }
            // The same hooks, by one experience's name: no row where the build doesn't name that hint.
            if (build.contains(PatchFamily.HIDE_POPUP_BANNERS) && PatchFamily.Capability.SAVE_BUTTON_HINT.installed()) {
                ui.addPreference(mark(toggle(context, Settings.HIDE_SAVE_BUTTON_HINT, L10n.t("Hide Save button hint"),
                        L10n.t("Only the save-for-later hint Pinterest shows on the Save button is turned down. "
                            + "Every other tip keeps showing. A hint that's already open stays.")), SettingsIcons.BELL));
            }
            patchToggle(ui, context, build, PatchFamily.HIDE_SAVE_TOASTS, Settings.HIDE_SAVE_TOASTS,
                    L10n.t("Hide save toasts"),
                    L10n.t("Saving a pin no longer shows the \"Saved to\" message or a suggestion to follow its creator. The pin is still saved."), SettingsIcons.BELL);
            if (build.contains(PatchFamily.HIDE_SAVE_TOASTS) && PatchFamily.Capability.DOWNLOAD_TOASTS.installed()) {
                ui.addPreference(mark(toggle(context, Settings.HIDE_DOWNLOAD_TOASTS, L10n.t("Hide download toasts"),
                        L10n.t("Downloading a pin no longer shows the message that it started or finished. Errors still "
                            + "show, and Android's own download notification stays.")), SettingsIcons.BELL));
            }
            patchToggle(ui, context, build, PatchFamily.ORIGINAL_IMAGES, Settings.ORIGINAL_IMAGES,
                    L10n.t("Original-quality images"),
                    L10n.t("Shows the original image instead of the large size in pin closeups and collages, when "
                        + "Pinterest has one. Uses more data. Pins already loaded change the next time they load."), SettingsIcons.FEED);
            patchToggle(ui, context, build, PatchFamily.SHOW_POSTED_DATE, Settings.SHOW_POSTED_DATE,
                    L10n.t("Show posted date"),
                    L10n.t("Shows the day a pin was posted under its title. It shows on the next pin you open."), SettingsIcons.ABOUT);
            patchToggle(ui, context, build, PatchFamily.HIDE_SUGGESTED_BOARDS, Settings.HIDE_SUGGESTED_BOARDS,
                    L10n.t("Hide suggested boards"),
                    L10n.t("When you save a pin, hides the board Pinterest suggests under your own boards. Your own "
                        + "boards stay. The change shows the next time you save a pin."), SettingsIcons.BLOCK);
            patchToggle(ui, context, build, PatchFamily.EXPAND_BOARD_LIST, Settings.EXPAND_BOARD_LIST,
                    L10n.t("Expand board list"),
                    L10n.t("Opens the sheet that lists your boards all the way up when you save a pin, so more boards "
                        + "show without dragging it. The change shows the next time you save a pin."), SettingsIcons.FEED);
            if (build.contains(PatchFamily.EXPAND_BOARD_LIST)) {
                ui.addPreference(mark(new BoardSheetSizePreference(context), SettingsIcons.FEED));
            }
            // Its own hook, on the pause after a board tap: no row where that wasn't found.
            if (build.contains(PatchFamily.EXPAND_BOARD_LIST) && PatchFamily.Capability.BOARD_SAVE_PAUSE.installed()) {
                ui.addPreference(mark(toggle(context, Settings.SAVE_RIGHT_AWAY, L10n.t("Save right away"),
                        L10n.t("When you save from a pin you opened, Pinterest waits a moment after you tap a board "
                            + "before it saves. With this on, it saves and closes the sheet at once. A save that "
                            + "fails still tells you.")), SettingsIcons.FEED));
            }
            patchToggle(ui, context, build, PatchFamily.BOARD_ORDER_WHEN_SAVING, Settings.BOARD_ORDER_WHEN_SAVING,
                    L10n.t("Board order when saving"),
                    L10n.t("Lists your boards in the Save to sheet in the order your profile shows them, a custom order "
                        + "included, instead of A to Z. The change shows the next time you save a pin."), SettingsIcons.FEED);
            // Its own hooks on the saves that skip the sheet: no row where those weren't found.
            if (build.contains(PatchFamily.BOARD_ORDER_WHEN_SAVING) && PatchFamily.Capability.ALWAYS_ASK_FOR_BOARD.installed()) {
                ui.addPreference(mark(toggle(context, Settings.ALWAYS_ASK_FOR_BOARD, L10n.t("Always ask for a board"),
                        L10n.t("A Save that Pinterest would send straight to your profile opens the Save to sheet instead, "
                            + "so you pick the board. The sheet's own Profile row still saves to your profile. The change "
                            + "shows the next time you save a pin.")), SettingsIcons.FEED));
            }
        }

        // In every build: a patched Pinterest isn't verified for its own links, so Android opens them
        // here only for the addresses selected on the app's Open by default page.
        PreferenceCategory links = category(screen, L10n.t("Links"));
        patchToggle(links, context, build, PatchFamily.EXTERNAL_BROWSER, Settings.EXTERNAL_BROWSER,
                L10n.t("Open links in your browser"), L10n.t("Opens a pin's Visit link and profile websites in your browser."), SettingsIcons.LINKS);
        links.addPreference(mark(supportedLinksRow(context), SettingsIcons.LINKS));
        // An explanation, not a control: the info mark says so, as it does for Version on About.
        links.addPreference(mark(info(context, L10n.t("Selecting links by hand"),
                L10n.t("Android sends pinterest.com and pin.it links to a patched Pinterest only after you select "
                    + "those addresses for it. Selecting them sends their links here. Your other link settings "
                    + "stay as they are.")),
                SettingsIcons.ABOUT));

        // Only with one of its patches: Firebase signs a patched Pinterest up for push notifications
        // only when it names Pinterest's own certificate (PushNotifications), and the Inbox's Updates
        // section is Pinterest's own list of notices.
        if (build.contains(PatchFamily.FIX_PUSH_NOTIFICATIONS) || build.contains(PatchFamily.HIDE_INBOX_UPDATES)) {
            PreferenceCategory notifications = category(screen, L10n.t("Notifications"));
            patchToggle(notifications, context, build, PatchFamily.FIX_PUSH_NOTIFICATIONS, Settings.FIX_PUSH_NOTIFICATIONS,
                    L10n.t("Fix push notifications"),
                    L10n.t("Lets a patched Pinterest sign up for push notifications, which it can't do on its own. A "
                        + "change applies the next time Pinterest starts."), SettingsIcons.BELL);
            patchToggle(notifications, context, build, PatchFamily.HIDE_INBOX_UPDATES, Settings.HIDE_INBOX_UPDATES,
                    L10n.t("Hide Inbox updates"),
                    L10n.t("Leaves the Updates section out of your Inbox, and Pinterest doesn't load it. Your messages "
                        + "stay. The change shows the next time you open the Inbox."), SettingsIcons.BELL);
            notifications.addPreference(mark(notificationSettingsRow(context), SettingsIcons.BELL));
        }

        // In every build: where Pinterest keeps its own controls for what no switch here covers. The
        // rows name each path in Pinterest's own words where the build has them (NativeControls).
        PreferenceCategory pinterest = category(screen, L10n.t("Pinterest's own settings"));
        pinterest.addPreference(mark(info(context, L10n.t("Finding them"),
                L10n.t("Open Pinterest's settings from the gear on your Saved tab. HushPinterest doesn't change any of "
                    + "these.")), SettingsIcons.ABOUT));
        for (NativeControls.Control control : NativeControls.controls()) {
            pinterest.addPreference(mark(info(context, control.title, NativeControls.summary(context, control)),
                    SettingsIcons.SETTINGS));
        }

        // In every build: the release check is the settings entry's own, not a patch's. Its switch
        // is one Pause turns off, so it sits above the Pause row with the rest.
        PreferenceCategory updates = category(screen, L10n.t("Updates"));
        patchToggle(updates, context, build, PatchFamily.DISABLE_UPDATE_NAG, Settings.DISABLE_UPDATE_NAG,
                L10n.t("Disable update nag"), L10n.t("Hides Play Store pop-ups asking you to update Pinterest. A "
                    + "pop-up that's already open stays."), SettingsIcons.BLOCK);
        updates.addPreference(mark(toggle(context, Settings.CHECK_FOR_RELEASES, L10n.t("Check for new HushPinterest releases"),
                L10n.t("Once a day, when Pinterest starts, checks GitHub for a newer HushPinterest and tells you at "
                    + "the top of these settings. Nothing is downloaded.")), SettingsIcons.BELL));
        updates.addPreference(mark(checkNowRow(context), SettingsIcons.UPDATES));
        updates.addPreference(mark(releaseLink(context, RELEASE_NOTES, L10n.t("Release notes"),
                L10n.t("Read HushPinterest releases on GitHub. Nothing is downloaded here."), RELEASE_NOTES_URL), SettingsIcons.OPENING));
        updates.addPreference(mark(releaseLink(context, UPDATE_INSTRUCTIONS, L10n.t("Update instructions"),
                L10n.t("Open the installation steps on GitHub."), UPDATE_INSTRUCTIONS_URL), SettingsIcons.OPENING));
        ReleaseCheck.watch(this);

        // Named for its rows: the screen's own title already says HushPinterest.
        PreferenceCategory hushpinterest = category(screen, L10n.t("Pause, backup and diagnostics"));
        hushpinterest.addPreference(mark(toggle(context, BaseSettings.PAUSED, L10n.t("Pause HushPinterest"),
                L10n.t("Turns off every HushPinterest switch except Debug logging the next time Pinterest starts. "
                    + "What you chose when you patched stays, and your choices are saved.")), SettingsIcons.PATCHED));
        hushpinterest.addPreference(mark(languageRow(context), SettingsIcons.SETTINGS));
        hushpinterest.addPreference(mark(quickSetupsHomeRow(context), SettingsIcons.TOOLS));
        String stays = PatchFamily.staysWhilePausedSummary(build);
        // Morphe Manager can export the patch choices and the signing key, not these switches.
        hushpinterest.addPreference(mark(new BackupRow(this, context, SettingsBackupPreference.EXPORT,
                L10n.t("Export settings"),
                L10n.t("Save your switches to a file. They cover all the accounts in this Pinterest app. Pause and "
                        + "Debug logging aren't included, and neither is the release check.")), SettingsIcons.EXPORT));
        hushpinterest.addPreference(mark(new BackupRow(this, context, SettingsBackupPreference.IMPORT,
                L10n.t("Import settings"),
                L10n.t("Choose a settings file. Review each switch's name and old and new values before importing. "
                        + "Your choices apply to all accounts in this Pinterest app.")), SettingsIcons.DOWNLOADS));
        hushpinterest.addPreference(mark(new BackupRow(this, context, SettingsBackupPreference.UNDO,
                L10n.t("Undo import"),
                L10n.t("There's no import to undo.")), SettingsIcons.UPDATES));
        // Debug logging also fills the exported report and turns on error toasts (Logger).
        hushpinterest.addPreference(mark(toggle(context, BaseSettings.DEBUG, L10n.t("Debug logging"),
                L10n.t("Record patch activity and show errors for a bug report. Leave off during normal use.")), SettingsIcons.BUG));
        // Both rows come without a title of their own: Hushfeed's gave them one from string
        // resources that Pinterest's APK doesn't have, and untitled they showed as blank rows.
        ExportDiagnosticReportPreference export = new ExportRow(context);
        export.setTitle(L10n.t("Export diagnostic report"));
        export.setSummary(export.destinationSummary());
        hushpinterest.addPreference(mark(export, SettingsIcons.LICENSE));
        ClearLogBufferPreference clear = new ClearRow(context);
        clear.setTitle(L10n.t("Clear diagnostic data"));
        clear.setClearAndUndoSummaries(L10n.t("Clears the saved log and patch check results that a report would "
            + "include."),
                L10n.t("Diagnostic data cleared. Tap again to put it back."));
        hushpinterest.addPreference(mark(clear, SettingsIcons.DELETE));
        // Keep the detailed patch-time exception list after the controls people come here for.
        if (stays != null) hushpinterest.addPreference(mark(info(context, L10n.t(STAYS_WHILE_PAUSED), stays), SettingsIcons.ABOUT));

        PreferenceCategory about = category(screen, L10n.t("About"));
        about.addPreference(mark(info(context, L10n.t("Version"), L10n.f("HushPinterest %1$s on Pinterest %2$s",
                L10n.isolate(Utils.getPatchesReleaseVersion()), L10n.isolate(Utils.getAppVersionName()))), SettingsIcons.ABOUT));
        // Switches live in one application-wide store, while Pinterest can hold several accounts.
        about.addPreference(mark(info(context, L10n.t("Accounts"), L10n.t("Every switch here applies to all the "
                + "accounts in this Pinterest app, not only the one you have open.")), SettingsIcons.ABOUT));
        // A patch-time fact with no switch: which app this copy is, beside the stock one.
        if (build.contains(PatchFamily.CHANGE_PACKAGE_NAME)) {
            about.addPreference(mark(info(context, L10n.t("Change package name"), L10n.f("This copy runs as %1$s, so it "
                    + "installs beside Pinterest with its own sign-in. Set when patching.",
                    L10n.isolate(context.getPackageName()))), SettingsIcons.ABOUT));
        }

        about.addPreference(mark(new SetupGuidancePreference(context), SettingsIcons.ABOUT));

        Preference source = new Row(context);
        source.setTitle(L10n.t("Source code and issues"));
        source.setSummary(SOURCE_ADDRESS);
        source.setPersistent(false);
        source.setOnPreferenceClickListener(p -> {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(SOURCE_URL)));
            } catch (ActivityNotFoundException | SecurityException missing) {
                // No browser, or none switched on. Uncaught, Android's exception closed Pinterest.
                Logger.printInfo(() -> "No app opened the source code link");
                Utils.showToastLong(L10n.f("No app can open %1$s.",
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
    @Nullable
    private AlertDialog show(AlertDialog.Builder builder) {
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
     * The first row: whether HushPinterest is on, and why not when it isn't. Paused by safe mode or
     * the marker file, a tap turns it back on from the next start.
     */
    private Preference statusCard(Context context) {
        Row card = new Row(context);
        card.setPersistent(false);
        boolean paused = HushPinterestPause.isPaused();
        ScreenColors palette = ScreenColors.DEFAULT;
        card.setIcon(SettingsIcons.icon(context, paused ? SettingsIcons.PAUSE : SettingsIcons.PATCHED,
                paused ? palette.summary : palette.heading));
        statusCard = card;
        if (!paused) {
            card.setTitle(L10n.t("HushPinterest is on"));
            card.setSelectable(false);
            showStatus(card, context);
            return card;
        }
        card.setTitle(L10n.t("HushPinterest is paused"));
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
        Context context = getContext();
        if (context == null || statusCard == null) return;
        HushPinterestPause.Reason still = HushPinterestPause.turnBackOn(context);
        // The switch shows what was kept. Setting it to off here would write off through the
        // preference itself when the store had just refused to.
        Preference pause = findPreference(BaseSettings.PAUSED.key);
        if (pause instanceof SwitchPreference) ((SwitchPreference) pause).setChecked(BaseSettings.PAUSED.savedValue());
        if (still == HushPinterestPause.Reason.MARKER_FILE) {
            String file = L10n.isolate(HushPinterestPause.MARKER_FILE_NAME);
            String folder = L10n.isolate(markerFolder(context.getPackageName()));
            // The switches stay as they were until the file goes, so say when they still pause.
            String left = BaseSettings.PAUSED.savedValue() || BaseSettings.SAFE_MODE.savedValue()
                    ? L10n.f("Delete %1$s from %2$s, then tap Resume again.", file, folder)
                    : L10n.f("Delete %1$s from %2$s to turn HushPinterest back on.",
                    file, folder);
            statusCard.setSummary(left);
            // Resume can be tapped on a category page too, where the card isn't in view.
            Utils.showToastLong(left);
            return;
        }
        if (still != HushPinterestPause.Reason.NONE) {
            Utils.showToastLong(L10n.t("Couldn't turn HushPinterest back on. Try again."));
        }
        showStatus(statusCard, context);
    }

    /**
     * The card's line under its title: this start's state, and the next start's when a change on
     * this screen makes it differ. Pause switched on said "HushPinterest is on" and nothing more,
     * and Pause switched back on after a tap on the card still said it turns back on at restart.
     * A newer release the release check found goes on a line of its own under that, paused or
     * not: a newer release can be the fix for what a pause is working around.
     */
    private void showStatus(Preference card, Context context) {
        boolean pausedNext = HushPinterestPause.pausesNextStart(context);
        String status;
        if (!HushPinterestPause.isPaused()) {
            // The version lives on the About page. Here it pushed the line that matters below it.
            status = pausedNext ? L10n.t("HushPinterest pauses when Pinterest restarts.") : L10n.t("Your switches "
                + "are working.");
        } else if (pausedNext) {
            status = pausedSummary(HushPinterestPause.reason(), context.getPackageName())
                    + " " + L10n.t("Tap to turn it back on.");
        } else {
            status = L10n.t("HushPinterest turns back on when Pinterest restarts.");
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
            // Set before the check starts, so the result is read even when it lands at once.
            announceCheckResult = true;
            // Cleared, so an answer worded like the last one is still a change to read.
            sayCheckResult(null);
            if (!ReleaseCheck.checkNow()) Utils.showToastLong(L10n.t("Couldn't start that. Try again in a moment."));
            p.setSummary(ReleaseCheck.checkNowSummary());
            return true;
        });
        checkNowRow = row;
        return row;
    }

    /** True from a tap on Check now until the next result is read. The automatic check stays quiet. */
    private boolean announceCheckResult;

    /**
     * Hands a tapped check's result to the screen's live status, which a screen reader reads once
     * without moving focus. The row that shows it is built again on every change, so its own text
     * is never a change to read.
     */
    private void sayCheckResult(@Nullable String result) {
        if (getParentFragment() instanceof SettingsDialog) ((SettingsDialog) getParentFragment()).showCheckResult(result);
    }

    /**
     * Opens Pinterest's own Gen AI interests page, the tab of Refine your recommendations that 14.41.0's
     * link handler opens for this address. The link goes to Pinterest itself, never a browser, and these
     * settings close behind it, since the page opens under them.
     */
    private Preference pinterestAiSetting(Context context) {
        Row row = new Row(context);
        row.setKey("action_pinterest_ai_setting");
        row.setTitle(L10n.t("Pinterest's own AI setting"));
        row.setSummary(L10n.t("Pinterest can show you fewer AI pins among the ones it picks for you. It works "
                + "alongside the switches above, and neither one catches every AI pin. Tap to open it."));
        row.setPersistent(false);
        row.setOnPreferenceClickListener(ignored -> {
            Activity activity = getActivity();
            try {
                if (activity == null) throw new ActivityNotFoundException("no activity");
                activity.startActivity(genAiInterests(context));
            } catch (ActivityNotFoundException | SecurityException missing) {
                Logger.printInfo(() -> "Pinterest didn't open its Gen AI interests page: " + missing.getClass().getSimpleName());
                Utils.showToastLong(L10n.t("Pinterest couldn't open that page."));
                return true;
            }
            if (getParentFragment() instanceof SettingsDialog) ((SettingsDialog) getParentFragment()).closeForPinterest();
            return true;
        });
        return row;
    }

    /** The view of [GEN_AI_INTERESTS_URL] that only this Pinterest takes. */
    static Intent genAiInterests(Context context) {
        return new Intent(Intent.ACTION_VIEW, Uri.parse(GEN_AI_INTERESTS_URL)).setPackage(context.getPackageName());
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
            } catch (ActivityNotFoundException | SecurityException missing) {
                Logger.printInfo(() -> "No app opened the release help link");
                String address = url.substring(url.indexOf("://") + 3);
                Utils.showToastLong(L10n.f("No app can open %1$s.",
                        L10n.isolate(address)));
            }
            return true;
        });
        return row;
    }

    /**
     * What Android says about sending Pinterest's web addresses here, and the way to its page for
     * them (Morphe Manager #1028). The page opens over Pinterest, so the row reads the state again
     * on the way back.
     */
    private Preference supportedLinksRow(Context context) {
        Row row = new Row(context);
        row.setKey(SUPPORTED_LINKS);
        row.setTitle(L10n.t("Supported links"));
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
        Utils.showToastLong(L10n.t("Couldn't show Open by default. It's in Pinterest's App info."));
    }

    /**
     * What Android lets this app show, and the way to its notification page (PushReadiness), so
     * nobody has to find it by hand. The page opens over Pinterest, so the row reads the answer again
     * on the way back. The tap changes no permission or setting itself.
     */
    private Preference notificationSettingsRow(Context context) {
        Row row = new Row(context);
        row.setKey(NOTIFICATION_SETTINGS);
        row.setTitle(L10n.t("Android notification settings"));
        row.setPersistent(false);
        row.setSummary(PushReadiness.summary(PushReadiness.notificationsEnabled(context)));
        row.setOnPreferenceClickListener(p -> {
            openNotificationSettings(context);
            return true;
        });
        return row;
    }

    private void showNotificationReadiness() {
        if (getPreferenceScreen() == null) return;
        Preference row = findPreference(NOTIFICATION_SETTINGS);
        if (row != null) row.setSummary(PushReadiness.summary(PushReadiness.notificationsEnabled(row.getContext())));
    }

    private void openNotificationSettings(Context context) {
        for (Intent page : PushReadiness.settingsIntents(context)) {
            try {
                startActivity(page);
                return;
            } catch (ActivityNotFoundException | SecurityException missing) {
                // A phone without the notification page still has App info, which leads there.
            }
        }
        Logger.printInfo(() -> "No settings page opened for notifications");
        Utils.showToastLong(L10n.t("Couldn't show Notifications. It's in Pinterest's App info."));
    }

    /**
     * A switch whose change waits for a restart: the card says what the next start brings, and the
     * restart row comes, goes or counts again.
     */
    @Override
    protected void onRestartPendingChanged() {
        Preference card = statusCard;
        Context context = getContext();
        if (card != null && context != null) showStatus(card, context);
        if (navigation != null) navigation.restartChanged();
    }

    /**
     * Quick setups: Quiet, Privacy or Back to defaults, each changing its switches at once
     * ({@link QuickSetupKeys}), then a toast saying how many changed. A switch that needs a restart
     * brings up the restart row the way a tap on it would.
     */
    void showQuickSetups() {
        Context context = getContext();
        if (context == null) return;
        List<Map<BooleanSetting, Boolean>> choices = Arrays.asList(
                QuickSetupKeys.quiet(), QuickSetupKeys.privacy(), QuickSetupKeys.defaults());
        CharSequence[] names = {L10n.t("Quiet"), L10n.t("Privacy"), L10n.t("Back to defaults")};
        CharSequence[] details = {
                L10n.t("Hides ads, suggestions, nags and pop-ups."),
                L10n.t("Strips tracking from links and stops usage reports and the ad ID."),
                L10n.t("Puts every feature switch back the way it started.")};
        AlertDialog dialog = show(new AlertDialog.Builder(themed(context))
                .setTitle(L10n.t("Quick setups"))
                .setAdapter(new ChoiceCards(ScreenColors.DEFAULT, names, details, new boolean[]{false, false, false}),
                        (shown, which) -> applyQuickSetup(choices.get(which)))
                .setNegativeButton(L10n.t("Cancel"), null));
        ListView list = dialog == null ? null : dialog.getListView();
        if (list != null) {
            // The cards bring their own spacing and press ripple, as in the diagnostic report's choices.
            list.setDivider(null);
            list.setSelector(new ColorDrawable(Color.TRANSPARENT));
        }
    }

    /**
     * Applies one Quick setups choice to the switches on this page, says how many changed and
     * answers that count. A switch whose change didn't land isn't in it. The one toast then counts
     * those as well, and says whether the page shows their saved values again or has to be opened
     * again first. It's the only word on the run: no switch shows a toast of its own, and each
     * text fits the two lines a toast gets.
     */
    int applyQuickSetup(Map<BooleanSetting, Boolean> values) {
        PreferenceScreen screen = getPreferenceScreen();
        if (screen == null) return 0;
        QuickSetups.Outcome outcome = QuickSetups.apply(screen, values);
        String message;
        if (outcome.failed == 0) {
            message = L10n.quantity(outcome.accepted, "Changed %1$d setting", "Changed %1$d settings", outcome.accepted);
        } else if (outcome.settled) {
            message = L10n.quantity(outcome.failed, "%1$d changed. %2$d setting is still on its saved value.",
                    "%1$d changed. %2$d settings are still on their saved values.", outcome.accepted, outcome.failed);
        } else {
            message = L10n.quantity(outcome.failed, "%1$d changed. %2$d setting didn't. Reopen settings and try again.",
                    "%1$d changed. %2$d settings didn't. Reopen settings and try again.", outcome.accepted, outcome.failed);
        }
        Utils.showToastLong(message);
        return outcome.accepted;
    }

    /**
     * HushPinterest's own language: Pinterest's, or English whatever Pinterest is in. It's the
     * extension's own state, so it works while paused and stays out of settings files and Quick
     * setups. The row's line names the choice in force.
     */
    private Preference languageRow(Context context) {
        Row row = new Row(context);
        row.setKey(LANGUAGE);
        row.setTitle(L10n.t("HushPinterest language"));
        row.setSummary(languageName(BaseSettings.HUSH_LANGUAGE.savedValue()));
        row.setPersistent(false);
        row.setOnPreferenceClickListener(p -> {
            showLanguages();
            return true;
        });
        return row;
    }

    /**
     * Whether Quick setups sits on the home page. A tap flips it; a long press on the home row
     * hides it too. Like the language it's the screen's own state, so it works while paused and
     * stays out of settings files.
     */
    private Preference quickSetupsHomeRow(Context context) {
        Row row = new Row(context);
        row.setKey(QUICK_SETUPS_HOME);
        row.setTitle(L10n.t("Quick setups on the home page"));
        row.setSummary(quickSetupsHomeSummary());
        row.setPersistent(false);
        // A tap changes it at once, so the row goes without a chevron.
        row.actsAtOnce = true;
        row.setOnPreferenceClickListener(p -> {
            setQuickSetupsHidden(!BaseSettings.HIDE_QUICK_SETUPS.savedValue());
            return true;
        });
        return row;
    }

    private static String quickSetupsHomeSummary() {
        return BaseSettings.HIDE_QUICK_SETUPS.savedValue()
                ? L10n.t("Hidden. Tap to show it again.") : L10n.t("Shown. Tap to hide it.");
    }

    /** The home row's long press: Quick setups leaves the home page, and a toast says where it comes back from. */
    void hideQuickSetups() {
        if (setQuickSetupsHidden(true)) {
            Utils.showToastLong(L10n.t("Quick setups hidden. Show it from Pause, backup and diagnostics."));
        }
    }

    /**
     * Saves whether Quick setups is hidden and redraws the rows that show it. False when the
     * choice couldn't be saved, which a toast says, and then nothing on screen changes.
     */
    boolean setQuickSetupsHidden(boolean hidden) {
        if (!BaseSettings.HIDE_QUICK_SETUPS.save(hidden)) {
            Utils.showToastLong(L10n.t("The setting couldn't finish updating. Its saved value is shown."));
            return false;
        }
        Preference row = findPreference(QUICK_SETUPS_HOME);
        if (row != null) row.setSummary(quickSetupsHomeSummary());
        if (navigation != null) navigation.quickSetupsChanged();
        return true;
    }

    private static String languageName(AppLanguage language) {
        return language == AppLanguage.EN ? L10n.t("English") : L10n.t("Same as Pinterest");
    }

    /** The two choices, the one in force marked. A tap on one applies it and closes the list. */
    void showLanguages() {
        Context context = getContext();
        if (context == null) return;
        AppLanguage[] choices = {AppLanguage.DEFAULT, AppLanguage.EN};
        CharSequence[] names = {languageName(AppLanguage.DEFAULT), languageName(AppLanguage.EN)};
        show(new AlertDialog.Builder(themed(context))
                .setTitle(L10n.t("HushPinterest language"))
                .setSingleChoiceItems(names, BaseSettings.HUSH_LANGUAGE.savedValue() == AppLanguage.EN ? 1 : 0,
                        (shown, which) -> {
                            shown.dismiss();
                            chooseLanguage(choices[which]);
                        })
                .setNegativeButton(L10n.t("Cancel"), null));
    }

    /**
     * Saves [language] and draws the screen again in it at once: {@link L10n} reads the choice for
     * every string from here on, and every row on show was built before it. Pinterest's own language
     * is never set, so its screens and the words these rows quote from it stay as they are.
     */
    void chooseLanguage(AppLanguage language) {
        if (BaseSettings.HUSH_LANGUAGE.savedValue() == language) return;
        if (!BaseSettings.HUSH_LANGUAGE.save(language)) {
            Utils.showToastLong(L10n.t("The setting couldn't finish updating. Its saved value is shown."));
            return;
        }
        Context context = getContext();
        // The launcher shortcut's label is HushPinterest's too.
        if (context != null) SettingsEntry.relabelIfStale(context);
        if (getParentFragment() instanceof SettingsDialog) {
            ((SettingsDialog) getParentFragment()).languageChanged();
            return;
        }
        Preference row = findPreference(LANGUAGE);
        if (row != null) row.setSummary(languageName(language));
    }

    /**
     * Why this start runs paused, what a pause does and doesn't reach, and that nothing the reader
     * saved has changed.
     */
    static String pausedSummary(HushPinterestPause.Reason reason, String packageName) {
        String why;
        switch (reason) {
            case CRASH_LOOP:
                // Only a crash, a native crash or a hang counts toward safe mode (HushPinterestPause).
                why = L10n.t("Pinterest crashed or froze within a minute of starting three times in a row, so "
                        + "HushPinterest paused itself.");
                break;
            case MARKER_FILE:
                why = L10n.f("A file named %1$s in %2$s paused HushPinterest.",
                        L10n.isolate(HushPinterestPause.MARKER_FILE_NAME), L10n.isolate(markerFolder(packageName)));
                break;
            default:
                why = L10n.t("You paused HushPinterest.");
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

    /** The Ko-fi page, for a browser, in a task of its own so it never opens inside Pinterest's. */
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
            // No browser, or none switched on. Uncaught, Android's exception closed Pinterest.
            Logger.printInfo(() -> "No app opened the support link");
            Utils.showToastLong(L10n.f("No app can open %1$s.",
                    L10n.isolate(SUPPORT_ADDRESS)));
        }
    }

    /**
     * The theme every row and dialog on this screen is built with, over Pinterest's own: dark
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

    private static void patchToggle(PreferenceCategory category, Context context, Set<PatchFamily> build,
                                    PatchFamily family, BooleanSetting setting, String title, String summary, String icon) {
        if (build.contains(family)) {
            category.addPreference(mark(toggle(context, setting, title, family.coverageSummary(summary)), icon));
        }
    }

    /**
     * Every saved change, an import, its Undo and a change from another open page end here for each
     * row, so Hide comment previews follows Hide comments however that switch changed.
     */
    @Override
    protected void updatePreferenceAvailability(@NonNull Preference pref, @NonNull Setting<?> setting) {
        super.updatePreferenceAvailability(pref, setting);
        if (setting == Settings.HIDE_COMMENT_PREVIEWS) {
            pref.setSummary(commentPreviewsSummary(Settings.HIDE_COMMENTS.savedValue()));
        }
    }

    /** What Hide comment previews does, or why it can't while Hide comments hides the whole section. */
    static String commentPreviewsSummary(boolean hideComments) {
        if (hideComments) {
            return L10n.t("Hide comments is on and already hides the whole comments section, previews included. This "
                + "switch keeps its setting for when Hide comments is off.");
        }
        return L10n.t("Hides the comments and comment photos shown under a pin. The comment box and the way into all "
            + "comments stay. The change shows the next time the screen updates.");
    }

    /**
     * Put the arrows back (#48): a tap moves both pin page arrows back to the sides, on a pin page
     * open behind settings too. Nothing opens, so the row goes without a chevron.
     */
    private static Preference putArrowsBackRow(Context context) {
        Row row = new Row(context);
        row.setKey("action_put_arrows_back");
        row.setTitle(L10n.t("Put the arrows back"));
        row.setPersistent(false);
        row.actsAtOnce = true;
        row.setSummary(putArrowsBackSummary());
        row.setOnPreferenceClickListener(tapped -> {
            boolean moved = PinPageArrows.moved();
            PinPageArrows.putBack();
            tapped.setSummary(putArrowsBackSummary());
            Utils.showToastLong(moved ? L10n.t("The arrows are back at the sides.")
                    : L10n.t("The arrows are already at the sides."));
            return true;
        });
        return row;
    }

    static String putArrowsBackSummary() {
        return PinPageArrows.moved()
                ? L10n.t("You moved an arrow. Tap to put both back at the sides of the pin.")
                : L10n.t("Both arrows sit at the sides of the pin. Drag one on a pin page to move it.");
    }

    /**
     * Forget pins you've seen (#52): a tap forgets them at once, so each can show again, and the next
     * tap brings them back until Pinterest restarts. Nothing opens, so the row goes without a chevron.
     */
    private static Preference forgetSeenPinsRow(Context context) {
        Row row = new Row(context);
        row.setKey("action_forget_seen_pins");
        row.setTitle(L10n.t("Forget pins you've seen"));
        row.setPersistent(false);
        row.actsAtOnce = true;
        row.setSummary(forgetSeenPinsSummary());
        row.setOnPreferenceClickListener(tapped -> {
            String said;
            if (SeenPins.forgotten() > 0) {
                int back = SeenPins.bringBack();
                said = L10n.quantity(back, "Brought back one pin you've seen.", "Brought back %d pins you've seen.", back);
            } else {
                int gone = SeenPins.forget();
                said = gone == 0 ? L10n.t("No pins remembered yet.")
                        : L10n.quantity(gone, "Forgot one pin you've seen.", "Forgot %d pins you've seen.", gone);
            }
            tapped.setSummary(forgetSeenPinsSummary());
            Utils.showToastLong(said);
            return true;
        });
        return row;
    }

    static String forgetSeenPinsSummary() {
        int gone = SeenPins.forgotten();
        if (gone > 0) {
            return L10n.quantity(gone, "Forgot one pin. Tap again to bring it back.",
                    "Forgot %d pins. Tap again to bring them back.", gone);
        }
        int kept = SeenPins.remembered();
        if (kept == 0) return L10n.t("No pins remembered yet.");
        return L10n.quantity(kept, "Remembers one pin you've seen. Tap to forget it, so it can show again.",
                "Remembers %d pins you've seen. Tap to forget them, so they can show again.", kept);
    }

    /**
     * Hide pins from people you've blocked (#65): what it does, where it learns who they are, and
     * how many it knows, which is what a person checks against Pinterest's own list.
     */
    static String blockedPeopleSummary() {
        int known = BlockedPeople.remembered();
        return L10n.t("Takes pins saved or made by accounts you've blocked out of your home feed, search and "
                + "related pins. Open Blocked accounts in Pinterest's settings once so it knows who they are.")
                + "\n\n" + (known == 0 ? L10n.t("Knows no blocked accounts yet.")
                : L10n.quantity(known, "Knows one blocked account.", "Knows %d blocked accounts.", known));
    }

    /**
     * Forget blocked accounts (#65): a tap forgets every account the switch above learned, so their
     * pins show again until it learns them again, and the next tap brings them back until Pinterest
     * restarts. Nothing opens, so the row goes without a chevron.
     */
    private static Preference forgetBlockedPeopleRow(Context context) {
        Row row = new Row(context);
        row.setKey("action_forget_blocked_people");
        row.setTitle(L10n.t("Forget blocked accounts"));
        row.setPersistent(false);
        row.actsAtOnce = true;
        row.setSummary(forgetBlockedPeopleSummary());
        row.setOnPreferenceClickListener(tapped -> {
            String said;
            if (BlockedPeople.forgotten() > 0) {
                int back = BlockedPeople.bringBack();
                said = L10n.quantity(back, "Brought back one blocked account.", "Brought back %d blocked accounts.", back);
            } else {
                int gone = BlockedPeople.forget();
                said = gone == 0 ? L10n.t("Knows no blocked accounts yet.")
                        : L10n.quantity(gone, "Forgot one blocked account.", "Forgot %d blocked accounts.", gone);
            }
            tapped.setSummary(forgetBlockedPeopleSummary());
            Preference toggle = tapped.getPreferenceManager() == null ? null
                    : tapped.getPreferenceManager().findPreference(Settings.HIDE_BLOCKED_PEOPLE.key);
            if (toggle != null) toggle.setSummary(blockedPeopleSummary());
            Utils.showToastLong(said);
            return true;
        });
        return row;
    }

    static String forgetBlockedPeopleSummary() {
        int gone = BlockedPeople.forgotten();
        if (gone > 0) {
            return L10n.quantity(gone, "Forgot one account. Tap again to bring it back.",
                    "Forgot %d accounts. Tap again to bring them back.", gone);
        }
        return L10n.t("Tap to forget the accounts it knows, so their pins can show again.");
    }

    static SwitchPreference toggle(Context context, BooleanSetting setting, String title, String summary) {
        SwitchPreference preference = new Toggle(context);
        preference.setKey(setting.key);
        preference.setTitle(title);
        preference.setSummary(summary);
        return preference;
    }

    /**
     * A switch for one of Pinterest's long-press buttons. Turning on the last of the three while
     * Long-press download and Long-press view are off would leave a menu with nothing in it, which
     * keeps Pinterest's whole menu instead, so a toast says so then.
     */
    static SwitchPreference longPressChoice(Context context, BooleanSetting setting, String title, String summary) {
        SwitchPreference row = toggle(context, setting, title, summary);
        row.setOnPreferenceChangeListener((changed, value) -> {
            if (Boolean.TRUE.equals(value) && !Settings.LONG_PRESS_DOWNLOAD.savedValue() && !Settings.LONG_PRESS_VIEW.savedValue()) {
                boolean rest = true;
                for (BooleanSetting other : new BooleanSetting[]{Settings.LONG_PRESS_HIDE_SAVE, Settings.LONG_PRESS_HIDE_SEND,
                        Settings.LONG_PRESS_HIDE_SEARCH}) {
                    if (other != setting && !other.savedValue()) rest = false;
                }
                if (rest) Utils.showToastLong(L10n.t("With nothing left in it, the menu keeps Pinterest's buttons."));
            }
            return true;
        });
        return row;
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

    /** A row of text, which a screen reader calls a button when a tap does something. */
    static final class Row extends Preference implements ImmediateAction {
        /** Set on a row whose tap does what it says at once, which then goes without a chevron. */
        boolean actsAtOnce;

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

    /** A switch row, which a screen reader calls a switch and reads as on or off. */
    static final class Toggle extends SwitchPreference {
        Toggle(Context context) {
            super(context);
        }

        @Override
        protected void onBindView(View view) {
            super.onBindView(view);
            showAllText(view);
            ScreenColors.row(view, this);
            view.setAccessibilityDelegate(new RowSemantics(this, Switch.class));
        }
    }

    static final class ExportRow extends ExportDiagnosticReportPreference {
        ExportRow(Context context) {
            super(context);
        }

        /** The two choices as cards, each saying what it does under its name. */
        @Override
        protected ListAdapter choices(Context dialogContext) {
            ScreenColors colors = ScreenColors.DEFAULT;
            // Copy acts at once; only Save opens the file picker, so only it carries the chevron.
            return new ChoiceCards(colors,
                    new CharSequence[]{L10n.t(getContext(), "Copy quick report"),
                            L10n.t(getContext(), "Save full report")},
                    new CharSequence[]{L10n.t(getContext(), "Copy a short report to the clipboard."),
                            fullReportSummary()},
                    new boolean[]{false, true});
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
        protected void onBindView(View view) {
            super.onBindView(view);
            showAllText(view);
            ScreenColors.row(view, this);
            view.setAccessibilityDelegate(new RowSemantics(this, Button.class));
        }
    }

    /** Export settings or Import settings. */
    static final class BackupRow extends SettingsBackupPreference {
        BackupRow(HushPinterestPreferenceFragment page, Context context, int action, String title, String summary) {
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
                .setPositiveButton(L10n.t("Close"), null));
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
        return L10n.t(context, "HushPinterest settings couldn't open");
    }
}
