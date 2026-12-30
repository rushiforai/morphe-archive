/*
 * Forked from:
 * https://github.com/ReVanced/revanced-patches/blob/377d4e15016296b45d809697f7f69bce74badd3a/extensions/tiktok/src/main/java/app/revanced/extension/tiktok/settings/preference/PineDramaPreferenceFragment.java
 * Mirror, since GitHub blocks the original: https://gitlab.com/ReVanced/revanced-patches/-/blob/main/extensions/tiktok/src/main/java/app/revanced/extension/tiktok/settings/preference/PineDramaPreferenceFragment.java
 */

package app.morphe.extension.pinedrama.settings.preference;

import app.morphe.extension.pinedrama.playback.FeedMute;
import app.morphe.extension.pinedrama.settings.L10n;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.preference.Preference;
import android.preference.PreferenceCategory;
import android.preference.PreferenceGroup;
import android.preference.PreferenceScreen;
import android.provider.DocumentsContract;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.view.Window;
import android.widget.ListView;

import androidx.annotation.NonNull;

import java.util.ArrayList;
import java.util.List;

import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.settings.BaseSettings;
import app.morphe.extension.shared.settings.HushPinePause;
import app.morphe.extension.shared.settings.Setting;
import app.morphe.extension.shared.settings.preference.AbstractPreferenceFragment;
import app.morphe.extension.pinedrama.blockauthor.BlockAuthorOverlay;
import app.morphe.extension.pinedrama.captions.CaptionTools;
import app.morphe.extension.pinedrama.comment.CommentSearch;
import app.morphe.extension.pinedrama.featuregatelab.FeatureGateLabFragment;
import app.morphe.extension.pinedrama.featuregatelab.FeatureGateLabRuntime;
import app.morphe.extension.pinedrama.settings.ProblemReport;
import app.morphe.extension.pinedrama.settings.Settings;
import app.morphe.extension.pinedrama.settings.preference.categories.CommentsPreferenceCategory;
import app.morphe.extension.pinedrama.settings.preference.categories.DebugPreferenceCategory;
import app.morphe.extension.pinedrama.settings.preference.categories.DownloadsPreferenceCategory;
import app.morphe.extension.pinedrama.settings.preference.categories.ExtensionPreferenceCategory;
import app.morphe.extension.pinedrama.settings.preference.categories.FeedFilterPreferenceCategory;
import app.morphe.extension.pinedrama.settings.preference.categories.FeedNavigationPreferenceCategory;
import app.morphe.extension.pinedrama.settings.preference.categories.InboxPreferenceCategory;
import app.morphe.extension.pinedrama.settings.preference.categories.InterfacePreferenceCategory;
import app.morphe.extension.pinedrama.settings.preference.categories.PlaybackPreferenceCategory;
import app.morphe.extension.pinedrama.settings.preference.categories.PrivacyPreferenceCategory;
import app.morphe.extension.pinedrama.settings.preference.categories.ScreenTimePreferenceCategory;
import app.morphe.extension.pinedrama.settings.preference.categories.SharePreferenceCategory;
import app.morphe.extension.pinedrama.settings.preference.categories.SimSpoofPreferenceCategory;
import app.morphe.extension.pinedrama.wellbeing.SessionBudget;
import app.morphe.extension.pinedrama.wellbeing.SessionLockOverlay;

@SuppressWarnings("deprecation")
public class PineDramaPreferenceFragment extends AbstractPreferenceFragment {
    private static final String FEATURE_GATE_LAB_KEY = "action_feature_gate_lab";
    private static final String PAUSE_SUMMARY = "Pause HushPine's switches after PineDrama restarts. Your settings stay saved. Changes made when you patched, like the app's name or icon, stay.";
    /** A switch from a patch left unticked in the Manager is on no page and in no index, and
     *  nothing else on the screen says so (#29 looked for Fill without its patch). */
    private static final String NO_MATCHES_SUMMARY = "Try a different word or clear the search. "
            + "Switches from patches you didn't tick in Morphe Manager aren't listed.";
    private static final int REQUEST_DOWNLOAD_PATH_FOLDER = 8841;
    private static final String ARG_SECTION = "morphe_settings_section";
    private static final String ARG_HUB = "morphe_settings_hub";
    private static final String ARG_SEARCH = "morphe_settings_search";
    private static final String ARG_TARGET_KEY = "morphe_settings_target_key";
    /**
     * The row a restart was pressed with at the top of the screen. The page comes back scrolled
     * to it, quietly: unlike a search result's target it isn't flashed and changes nothing else.
     */
    private static final String ARG_RETURN_ROW = "morphe_settings_return_row";
    /** Between the page and the row in a return marker: "home#hushpine_paused". */
    private static final char ROW_MARK = '#';
    /** The page names a restart's return marker carries ({@link #pageKey}). */
    public static final String PAGE_HOME = "home";
    /** The Feature Gate Lab, which the settings screen opens over home after a restart from it. */
    public static final String PAGE_LAB = "lab";
    static final String REPORT_PROBLEM_KEY = "action_report_problem";
    static final String SUPPORT_KEY = "action_support_hushpine";
    static final String SUPPORT_URL = "https://ko-fi.com/X8K126YVER";
    static final String PAGE_SEARCH = "search";
    private static final String PAGE_HUB = "hub:";
    private static final String PAGE_SECTION = "section:";
    // Volatile: a file read or write's worker looks it up to report in the page open now.
    private static volatile PineDramaPreferenceFragment activeFragment;
    private final RestartBarController restartBar = new RestartBarController();
    private final SettingsSearchController searchController = new SettingsSearchController();
    /** Summaries a parent's reason was appended to, so it can be taken off again. */
    private final java.util.Map<Preference, String> reasonSummaries = new java.util.IdentityHashMap<>();
    /**
     * Which folder setting the picker was opened for, by key rather than by the preference
     * itself. The picker is a separate activity, so this one is routinely destroyed behind it
     * and the object that was waiting no longer belongs to the screen that comes back.
     */
    private static String pendingDownloadPathKey;
    private static final String PENDING_DOWNLOAD_PATH_STATE = "morphe_pending_download_path";
    private SettingsListAdapter styledAdapter;
    /**
     * Set once this page has scrolled to where it was opened for. Back to a page another one
     * opened over brings this same instance back with a new view and no saved state, which
     * looks like an arrival; the page keeps where the reader left it instead.
     */
    private boolean arrived;
    private PreferenceScreen searchScreen;
    private List<SettingsSearchController.SearchResult> searchIndex;
    /** Set when a search result opens its page, where its setting may change. */
    private boolean searchIndexStale;
    private final List<Preference> searchRows = new ArrayList<>();
    /** The search the rows below the box show, trimmed. */
    private String shownSearch = "";
    private SettingsSearchInputPreference searchInput;
    private SettingsHeaderPreference masterHeader;
    /** The icon, name and version over the rows. The bar above the list names the page once it's gone. */
    private SettingsHeader pageHeader;
    /** The bar pinned above the list: the main header, once the page it heads is fully built. */
    private SettingsHeaderPreference barHeader;
    private android.widget.FrameLayout barSlot;
    private SettingsSearchEntryPreference searchEntry;
    private SettingsViewTogglePreference viewToggle;
    /** Show categories as a grid, beside the list switch while the categories show. */
    private SettingsViewTogglePreference gridToggle;
    /** The categories as tiles, in place of their rows while the grid is picked. */
    private CategoryGrid categoryGrid;
    /** The group names over the categories' cards, which the grid leaves out. */
    private final List<Preference> groupLabels = new ArrayList<>();
    private final java.util.Map<Section, SettingsMenuPreference> sectionMenus =
            new java.util.EnumMap<>(Section.class);
    private SettingsMenuPreference aboutMenu;
    /** Sections whose rows are built: each the first time it opens, Pause and the looks with the main page. */
    private final java.util.Set<Section> builtSections = java.util.EnumSet.noneOf(Section.class);
    /** The category whose page shows in place of the main page, or null on the main page. */
    private Section openPage;
    /**
     * The chips' pinned copy, over the top of the list: shown once the page's own chips, the row
     * right under Search, have scrolled away, so the chips stay in reach on a long page.
     */
    private android.widget.FrameLayout chipSlot;
    /** The page the pinned copy was built for, so a chip tap builds it again. */
    private Section pinnedChipsFor;
    /** The page's chips as a row of the list, under Search. */
    private CategoryStrip.Row chipsRow;
    /** Tags the slot the chips' pinned copy goes in, for tests. */
    static final String PINNED_CHIPS_TAG = "hushpine_pinned_chips";
    private RiskNoticePreference riskNotice;
    /** Reset to defaults, at the end of the open page. */
    private Preference resetRow;
    /** Rows of the main page's last part that each start a card of their own. */
    private Preference reportRow, exportRow, suspendedMenu, supportRow;
    static final String RESET_PAGE_KEY = "action_reset_page";
    static final String EXPORT_KEY = "action_export_settings";
    static final String IMPORT_KEY = "action_import_settings";
    static final String SUSPENDED_KEY = "hushpine_suspended";
    /**
     * TikTok's help page for banned accounts. PineDrama has no help center of its own, and its
     * in-app help links go to TikTok's (support.tiktok.com), which covers PineDrama accounts.
     */
    static final String SUSPENDED_HELP_URL =
            "https://support.tiktok.com/en/safety-hc/account-and-user-safety/content-violations-and-bans";
    private static final String EXPANDED_STATE = "morphe_expanded_settings";
    private static final String SEARCH_ACTIVE_STATE = "morphe_inline_search_active";
    private static final String ARG_EXPANDED = "morphe_initial_expanded_settings";
    private ArrayList<String> restoredExpanded;
    private ArrayList<String> searchExpanded;
    private boolean restoringState, restoredSearch;

    @Override public void onCreate(Bundle state) {
        restoringState = state != null;
        if (state != null) {
            restoredExpanded = state.getStringArrayList(EXPANDED_STATE);
            restoredSearch = state.getBoolean(SEARCH_ACTIVE_STATE);
        }
        super.onCreate(state);
    }

    /**
     * Each section carries one sentence, used both as the subtitle on the home row and as the
     * caption at the top of its own page. There used to be two, and they disagreed: the
     * Downloads row promised quality and subtitles while its page said path and watermark.
     */
    enum Section {
        FEED_FILTER("Feed filter", "Choose what reaches your feed", SettingsMenuPreference.Icon.FILTER),
        FEED_NAVIGATION("Feed tabs", "Arrange your feed and bottom tabs", SettingsMenuPreference.Icon.TABS),
        INTERFACE("Feed screen", "Buttons, profile grids and gestures", SettingsMenuPreference.Icon.LAYOUT),
        PLAYBACK("Playback", "Quality, speed and auto-advance", SettingsMenuPreference.Icon.PLAYBACK),
        SCREEN_TIME("Screen time", "Daily budgets, reminders and the hold", SettingsMenuPreference.Icon.SCREEN_TIME),
        COMMENTS("Comments", "Filters, translation and copy options", SettingsMenuPreference.Icon.COMMENTS),
        DOWNLOADS("Downloads", "Quality, files, sounds and hand-off", SettingsMenuPreference.Icon.DOWNLOADS),
        SHARE("Share sheet", "Duet, Stitch and Add to Story", SettingsMenuPreference.Icon.SHARE),
        INBOX("Inbox", "Choose which rows and controls appear", SettingsMenuPreference.Icon.INBOX),
        PRIVACY("Privacy", "Tracking, device access and links", SettingsMenuPreference.Icon.PRIVACY),
        REGION("Region", "Country and network preferences", SettingsMenuPreference.Icon.REGION),
        BEHAVIOR("App", "Appearance, search, profile and system", SettingsMenuPreference.Icon.BEHAVIOR),
        DIAGNOSTICS("Pause and diagnostics", "Pause HushPine, logging, hook status and reports", SettingsMenuPreference.Icon.DIAGNOSTICS),
        BACKUP("Backup and restore", "Save, restore, reset and undo your settings", SettingsMenuPreference.Icon.BACKUP);

        final String title;
        final String description;
        final SettingsMenuPreference.Icon icon;

        Section(String title, String description, SettingsMenuPreference.Icon icon) {
            this.title = title;
            this.description = description;
            this.icon = icon;
        }

        /** Whether the bundle carries the patches behind this page. */
        boolean isAvailable() {
            switch (this) {
                case FEED_FILTER: return FeedFilterPreferenceCategory.isAvailable();
                case FEED_NAVIGATION: return FeedNavigationPreferenceCategory.isAvailable();
                case INTERFACE: return InterfacePreferenceCategory.isAvailable();
                case PLAYBACK: return PlaybackPreferenceCategory.isAvailable();
                case SCREEN_TIME: return ScreenTimePreferenceCategory.isAvailable();
                case COMMENTS: return CommentsPreferenceCategory.isAvailable();
                case DOWNLOADS: return DownloadsPreferenceCategory.isAvailable();
                case SHARE: return SharePreferenceCategory.isAvailable();
                case INBOX: return InboxPreferenceCategory.isAvailable();
                case PRIVACY: return PrivacyPreferenceCategory.isAvailable();
                case REGION: return SimSpoofPreferenceCategory.isAvailable();
                case BEHAVIOR: return ExtensionPreferenceCategory.isAvailable();
                // Pause HushPine lives here, so the page is there whatever the bundle carries.
                case DIAGNOSTICS:
                case BACKUP:
                default: return true;
            }
        }

        /** Its tile's colour, from the palette every Hush package shares (HushGram's CategoryTiles). */
        int tile() {
            switch (this) {
                case PRIVACY: case FEED_NAVIGATION: case BEHAVIOR: return CategoryTiles.INDIGO;
                case SCREEN_TIME: return CategoryTiles.PURPLE;
                case INBOX: case DOWNLOADS: case DIAGNOSTICS: case BACKUP: return CategoryTiles.GREEN;
                case FEED_FILTER: case COMMENTS: return CategoryTiles.CYAN;
                case REGION: case SHARE: return CategoryTiles.TEAL;
                case INTERFACE: return CategoryTiles.PINK;
                case PLAYBACK: return CategoryTiles.ORANGE;
                default: return CategoryTiles.INDIGO;
            }
        }
    }

    /**
     * The main page's groups, by what the categories are for, each a name over one card. Privacy
     * comes first, with Ghost mode on its page; the Feature Gate Lab and About close the App group.
     */
    private enum Group {
        PRIVACY("Privacy", Section.PRIVACY, Section.REGION),
        CONTENT("Content", Section.FEED_FILTER, Section.FEED_NAVIGATION, Section.COMMENTS,
                Section.INBOX, Section.SHARE),
        MEDIA("Media and storage", Section.PLAYBACK, Section.DOWNLOADS),
        LOOK("Look", Section.INTERFACE),
        APP("App", Section.BEHAVIOR, Section.SCREEN_TIME, Section.DIAGNOSTICS, Section.BACKUP);

        final String title;
        final Section[] sections;

        Group(String title, Section... sections) {
            this.title = title;
            this.sections = sections;
        }
    }

    /**
     * The one page that isn't a section. Every section is a row on the home page (Matt,
     * 2026-10-12: at most one level below it), so the four groups that used to sit between them
     * are gone, and a restart marker naming one of those opens the home page.
     */
    private enum Hub {
        ABOUT("About HushPine", "Version, changes and licenses");

        final String title;
        final String description;

        Hub(String title, String description) {
            this.title = title;
            this.description = description;
        }
    }

    /** Import a font file, whose picker answers the page that asked. */
    public static void openImportedFontPicker() {
        if (activeFragment != null && activeFragment.isAdded()) {
            ImportedFontPreference.pickFile(activeFragment);
        } else {
            SettingsActionBanner.showNotice(Utils.getContext(), L10n.t(
                    "Reopen HushPine settings, then choose the file"));
        }
    }

    /**
     * Owes a restart for a file the next start reads rather than a setting, the way turning
     * HushPine back on owes one for its marker file, and says so on the page open now.
     */
    static void noteFileRestartPending(String key) {
        AbstractPreferenceFragment.restartPending.add(key);
        PineDramaPreferenceFragment open = active();
        if (open != null) open.refreshRestartPending();
    }

    /** Takes back a restart {@link #noteFileRestartPending} owed, once what needed it is undone. */
    static void noteFileRestartSettled(String key) {
        AbstractPreferenceFragment.restartPending.remove(key);
        PineDramaPreferenceFragment open = active();
        if (open != null) open.refreshRestartPending();
    }

    public static void openDownloadPathFolderPicker(DownloadPathPreference preference) {
        if (activeFragment == null) {
            app.morphe.extension.shared.Utils.showToastLong(L10n.t(
                    "No folder picker here. Type the folder in the row."));
            return;
        }

        pendingDownloadPathKey = preference.getKey();
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        intent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
        intent.addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        try {
            activeFragment.startActivityForResult(intent, REQUEST_DOWNLOAD_PATH_FOLDER);
        } catch (ActivityNotFoundException exception) {
            pendingDownloadPathKey = null;
            app.morphe.extension.shared.Utils.showToastLong(L10n.t(
                    "No folder picker here. Type the folder in the row."));
        }
    }

    @Override
    protected void syncPreferenceWithStoredValue(@NonNull Preference pref,
                                                @NonNull Setting<?> setting,
                                                @NonNull SharedPreferences preferences) {
        if (pref instanceof NumberInputPreference) {
            NumberInputPreference numberPref = (NumberInputPreference) pref;
            numberPref.setValueWithoutPersisting(preferences.getString(setting.key, setting.defaultValue.toString()));
        } else if (pref instanceof CreatorListPreference) {
            CreatorListPreference creatorPref = (CreatorListPreference) pref;
            creatorPref.setValue(preferences.getString(setting.key, setting.defaultValue.toString()));
        } else if (pref instanceof RangeValuePreference) {
            RangeValuePreference rangePref = (RangeValuePreference) pref;
            rangePref.setValue(preferences.getString(setting.key, setting.defaultValue.toString()));
        } else if (pref instanceof DownloadPathPreference) {
            DownloadPathPreference pathPref = (DownloadPathPreference) pref;
            pathPref.setValue(preferences.getString(setting.key, setting.defaultValue.toString()));
        } else if (pref instanceof TabSelectionPreference) {
            TabSelectionPreference tabsPref = (TabSelectionPreference) pref;
            tabsPref.setValue(preferences.getString(setting.key, setting.defaultValue.toString()));
        } else {
            super.syncPreferenceWithStoredValue(pref, setting, preferences);
        }
    }

    @Override
    protected void syncSettingWithPreference(
            @NonNull Preference pref,
            @NonNull Setting setting,
            boolean applySettingToPreference
    ) {
        if (pref instanceof NumberInputPreference) {
            NumberInputPreference numberInputPreference = (NumberInputPreference) pref;
            if (applySettingToPreference) {
                numberInputPreference.setValueWithoutPersisting(setting.savedValue().toString());
            } else {
                Setting.privateSetValueFromString(setting, numberInputPreference.getValue());
            }
        } else if (pref instanceof CreatorListPreference) {
            CreatorListPreference creatorListPreference = (CreatorListPreference) pref;
            if (applySettingToPreference) {
                creatorListPreference.setValue(setting.savedValue().toString());
            } else {
                Setting.privateSetValueFromString(setting, creatorListPreference.getValue());
            }
        } else if (pref instanceof RangeValuePreference) {
            RangeValuePreference rangeValuePref = (RangeValuePreference) pref;
            if (applySettingToPreference) {
                rangeValuePref.setValue(setting.savedValue().toString());
            } else {
                Setting.privateSetValueFromString(setting, rangeValuePref.getValue());
            }
        } else if (pref instanceof DownloadPathPreference) {
            DownloadPathPreference downloadPathPref = (DownloadPathPreference) pref;
            if (applySettingToPreference) {
                downloadPathPref.setValue(setting.savedValue().toString());
            } else {
                Setting.privateSetValueFromString(setting, downloadPathPref.getValue());
            }
        } else if (pref instanceof TabSelectionPreference) {
            TabSelectionPreference tabSelectionPref = (TabSelectionPreference) pref;
            if (applySettingToPreference) {
                tabSelectionPref.setValue(setting.savedValue().toString());
            } else {
                Setting.privateSetValueFromString(setting, tabSelectionPref.getValue());
            }
        } else {
            super.syncSettingWithPreference(pref, setting, applySettingToPreference);
        }
        if (!applySettingToPreference
                && (setting == Settings.BLOCK_AUTHOR_BUTTON
                || setting == Settings.LOCAL_HIDE_BUTTON
                || setting == Settings.BLOCK_SOUND_BUTTON
                || setting == Settings.NOT_INTERESTED_BUTTON
                || setting == Settings.FEED_MUTE_BUTTON)) {
            BlockAuthorOverlay.refresh();
        }
        if (!applySettingToPreference && setting == Settings.FEED_MUTED) {
            FeedMute.refresh();
            BlockAuthorOverlay.refresh();
        }
        if (!applySettingToPreference && (setting == Settings.COMMENT_SEARCH || setting == Settings.COMMENT_EXPORT
                || setting == Settings.COMMENT_SEARCH_FOLDED)) {
            CommentSearch.onSettingChanged();
        }
        if (!applySettingToPreference && setting == Settings.KEEP_CAPTIONS_CLEAR_DISPLAY) {
            CaptionTools.onSettingChanged();
        }
        if (!applySettingToPreference && setting == Settings.COMMENT_BATCH_TRANSLATION) {
            app.morphe.extension.pinedrama.translation.CommentTranslateButton.onAutoTranslateChanged();
        }
        if (!applySettingToPreference && (setting == Settings.SHOW_COMMENTER_HANDLE
                || setting == Settings.SHOW_COMMENTER_REGION || setting == Settings.COLOR_COMMENTER_NAMES
                || setting == Settings.REGION_AS_FLAG || setting == BaseSettings.PAUSED)) {
            app.morphe.extension.pinedrama.comment.CommenterDetails.onSettingChanged();
        }
        if (!applySettingToPreference && (setting == Settings.FEED_DESCRIPTION_TEXT_SIZE
                || setting == Settings.FEED_AUTHOR_TEXT_SIZE || setting == BaseSettings.PAUSED)) {
            app.morphe.extension.pinedrama.feed.FeedTextSize.onSettingChanged();
        }
        if (!applySettingToPreference && setting == BaseSettings.PAUSED) {
            refreshStatusCard();
        }
    }

    @Override
    protected boolean prefIsSetToDefault(Preference pref, Setting<?> setting) {
        String defaultValue = setting.defaultValue.toString();
        if (pref instanceof NumberInputPreference) {
            return defaultValue.equals(((NumberInputPreference) pref).getValue());
        }
        if (pref instanceof CreatorListPreference) {
            return defaultValue.equals(((CreatorListPreference) pref).getValue());
        }
        if (pref instanceof RangeValuePreference) {
            return defaultValue.equals(((RangeValuePreference) pref).getValue());
        }
        if (pref instanceof DownloadPathPreference) {
            return defaultValue.equals(((DownloadPathPreference) pref).getValue());
        }
        if (pref instanceof TabSelectionPreference) {
            return defaultValue.equals(((TabSelectionPreference) pref).getValue());
        }
        return super.prefIsSetToDefault(pref, setting);
    }

    @Override
    protected boolean preferenceShowsSettingValue(@NonNull Preference pref,
                                                  @NonNull Setting<?> setting) {
        String expected = setting.savedValue() instanceof Enum<?>
                ? ((Enum<?>) setting.savedValue()).name() : String.valueOf(setting.savedValue());
        if (pref instanceof NumberInputPreference) {
            return expected.equals(((NumberInputPreference) pref).getValue());
        }
        if (pref instanceof CreatorListPreference) {
            return expected.equals(((CreatorListPreference) pref).getValue());
        }
        if (pref instanceof RangeValuePreference) {
            return expected.equals(((RangeValuePreference) pref).getValue());
        }
        if (pref instanceof DownloadPathPreference) {
            return expected.equals(((DownloadPathPreference) pref).getValue());
        }
        if (pref instanceof TabSelectionPreference) {
            return expected.equals(((TabSelectionPreference) pref).getValue());
        }
        return super.preferenceShowsSettingValue(pref, setting);
    }

    @Override protected CharSequence initializationErrorTitle(Context context) {
        return L10n.t(context, "Settings couldn't open");
    }

    @Override protected CharSequence initializationErrorSummary(Context context) {
        return L10n.t(context, "Try again, or go back to PineDrama.");
    }

    @Override protected CharSequence initializationBackLabel(Context context) {
        return L10n.t(context, "Back");
    }

    @Override protected CharSequence initializationRetryLabel(Context context) {
        return L10n.t(context, "Retry");
    }

    /**
     * Draws Retry as the way forward and Back as the way out.
     *
     * <p>Both were plain rows in the same weight and colour, so the page that opens when settings
     * will not load offered two identical looking choices and no sense of which one to take.
     */
    @Override protected ErrorActionStyler errorActionStyler() {
        // SettingsListAdapter styles the rows again after this, so it applies the same helper.
        return SettingsUi::styleErrorAction;
    }

    @Override protected CharSequence preferenceChangeRecoveredMessage(Context context) {
        return L10n.t(context, "The setting couldn't finish updating. Its saved value is shown.");
    }

    @Override protected CharSequence preferenceChangeRecoveryFailedMessage(Context context) {
        return L10n.t(context,
                "Settings couldn't refresh completely. Reopen settings and try again.");
    }

    @Override
    protected void initialize() {
        final var context = getActivity();
        activeFragment = this;
        // Set again at the end. A page that fails to build shows its error rows with no bar.
        barHeader = null;

        // Nothing sets one. The framework only raises that dialog for a setting carrying a
        // userDialogMessage, and no setting in this bundle has one, so this was a translated
        // string for a screen nobody could reach. The safety net Reset and Undo do want is its
        // own item on the roadmap.
        confirmDialogTitle = null;

        // The two sentences the shared library says on this bundle's behalf. It cannot reach a
        // translation table itself, so they are handed to it once, from here, where the
        // settings screen is being built and a context is at hand.
        savedMessage = L10n.t(context, "Saved. Restart PineDrama to apply this.");
        // The green button pinned under the page is the restart a switch owes. A white bar with
        // Restart now came up beside it as well, and went after a few seconds while the button
        // stayed (S22, 12-12), so the bar is only for a page that can't show the button.
        AbstractPreferenceFragment.setRestartFeedbackPresenter((feedbackContext, ignored) -> {
            PineDramaPreferenceFragment open = active();
            if (open != null && open.restartButtonShown()) return;
            SettingsActionBanner.showRestart(feedbackContext,
                    RestartPendingPreference.label(feedbackContext));
        });
        app.morphe.extension.shared.settings.preference.LogBufferManager.clearedMessage =
                L10n.t(context, "Diagnostic data cleared. Tap again to put it back.");
        app.morphe.extension.shared.settings.preference.LogBufferManager.nothingToClearMessage =
                L10n.t(context, "There is no diagnostic data to clear");
        app.morphe.extension.shared.settings.preference.LogBufferManager.restoredMessage =
                L10n.t(context, "Diagnostic data put back");
        app.morphe.extension.shared.settings.preference.LogBufferManager.nothingToRestoreMessage =
                L10n.t(context, "There is no diagnostic data to put back");
        app.morphe.extension.shared.settings.preference.LogBufferManager.restoreFailedMessage =
                L10n.t(context, "Couldn't put back the diagnostic data. Try again.");
        // The rest of what the shared export path says, on a German phone in German. Every one
        // of these reached the reader in English, branded for the library rather than the
        // bundle, and two of them carried an exception's text.
        app.morphe.extension.shared.settings.preference.LogBufferManager.nothingToExportMessage =
                L10n.t(context, "No matching diagnostics found");
        app.morphe.extension.shared.settings.preference.LogBufferManager.copiedMessage =
                L10n.t(context, "Diagnostic report copied to the clipboard");
        app.morphe.extension.shared.settings.preference.LogBufferManager.exportFailedMessage =
                L10n.t(context, "The diagnostic report couldn't be saved. Try again.");
        app.morphe.extension.shared.settings.preference.LogBufferManager.noContextMessage =
                L10n.t(context, "The diagnostic report couldn't be saved yet. Try again in a moment.");
        app.morphe.extension.shared.settings.preference.LogBufferManager.alreadySavingMessage =
                L10n.t(context, "A diagnostic report is already being saved");
        app.morphe.extension.shared.settings.preference.LogBufferManager.savedToMessage =
                L10n.t(context, "Full report saved to %1$s");
        app.morphe.extension.shared.settings.preference.LogBufferManager.couldNotStartMessage =
                L10n.t(context, "Couldn't start the report export. Try again.");
        // Four whole sentences rather than five fragments, so each one is a row a translator
        // can move the numbers around inside. The context is asked for when a line is written
        // rather than captured here: this writer is a static and outlives the screen.
        app.morphe.extension.shared.diagnostics.HookStatus.setLineWriter(
                (family, found, missing, truncated, firstMiss) -> {
                    Context lineContext = app.morphe.extension.shared.Utils.getContext();
                    if (firstMiss == null) {
                        return truncated
                                ? L10n.f(lineContext, "%1$s: %2$d found, %3$d missing, and more it "
                                        + "stopped counting", family, found, missing)
                                : L10n.f(lineContext, "%1$s: %2$d found, %3$d missing",
                                        family, found, missing);
                    }
                    return truncated
                            ? L10n.f(lineContext, "%1$s: %2$d found, %3$d missing, and more it "
                                    + "stopped counting. First missing: %4$s",
                                    family, found, missing, firstMiss)
                            : L10n.f(lineContext, "%1$s: %2$d found, %3$d missing. First missing: "
                                    + "%4$s", family, found, missing, firstMiss);
                });

        SettingsUi.syncDarkMode(context);

        PreferenceScreen preferenceScreen = getPreferenceManager().createPreferenceScreen(context);
        setPreferenceScreen(preferenceScreen);

        sectionMenus.clear();
        builtSections.clear();
        openPage = null;
        resetRow = null;
        aboutMenu = null;
        searchScreen = null;
        searchInput = null;
        searchRows.clear();
        restartBar.clearSummaries();
        reasonSummaries.clear();
        createMasterMenu(context, preferenceScreen);
        Bundle arguments = getArguments();
        ArrayList<String> expanded = restoringState ? restoredExpanded
                : arguments == null ? null : arguments.getStringArrayList(ARG_EXPANDED);
        restoreExpanded(expanded);
        if (!restoringState) {
            openPage(getRequestedSection());
            if (getRequestedHub() == Hub.ABOUT) expandAbout();
            String row = getTargetKey();
            if (row == null && arguments != null) row = arguments.getString(ARG_RETURN_ROW);
            if (row != null) expandOwner(row);
        }
        if (restoringState ? restoredSearch
                : arguments != null && arguments.getBoolean(ARG_SEARCH, false)) {
            createSearchMenu(context, preferenceScreen);
        }
        refreshRestartPending();
        barHeader = masterHeader;
        pinBar();
        showChips();
    }

    @Override
    protected void onRestartPendingChanged() {
        refreshRestartPending();
    }

    /**
     * A choice row keeps its own summary, the chosen label with the restart note under it when
     * its setting needs one. The shared sync writes the bare label over that, which is how the
     * Proxy type and Store installer rows lost the note. A value the row has no label for still
     * takes the shared path, which shows the raw value.
     */
    @Override
    protected void updateListPreferenceSummary(android.preference.ListPreference list,
                                               Setting<?> setting) {
        if (list instanceof ChoicePreference
                && list.findIndexOfValue(setting.savedValue().toString()) >= 0) {
            ((ChoicePreference) list).showValue();
            return;
        }
        super.updateListPreferenceSummary(list, setting);
    }

    /**
     * A row its parent has greyed says which switch would turn it on.
     *
     * <p>Four rows grey out when their parent is off and said nothing about it, so the row read
     * as broken and a screen reader announced only "dimmed". The parent's own title is read off
     * its row rather than kept in a second list, because both rows are always on the same page
     * and a title kept twice is a title that drifts.
     */
    @Override
    protected void updatePreferenceAvailability(Preference pref, Setting<?> setting) {
        super.updatePreferenceAvailability(pref, setting);
        Context context = getActivity();
        if (context == null || pref.getKey() == null) return;
        String appended = reasonSummaries.remove(pref);
        if (appended != null) {
            RowMarks.noteWaiting(pref, null);
            CharSequence current = pref.getSummary();
            if (current != null && current.toString().endsWith(appended)) {
                pref.setSummary(current.toString().substring(0, current.length() - appended.length()));
            }
        }
        if (setting.isAvailable()) return;
        String parentTitle = null;
        Setting<?> named = null;
        for (Setting<?> parent : setting.getParentSettings()) {
            Preference row = findPreference(parent.key);
            CharSequence title = row == null ? null : row.getTitle();
            if (title != null && title.length() > 0) {
                parentTitle = title.toString();
                named = parent;
                break;
            }
        }
        if (parentTitle == null) return;
        // The YTDLnis rows wait on a text field holding one app's package, not on a switch, so
        // "Turn on" sent the reader looking for a toggle that isn't there.
        String note = named == Settings.EXTERNAL_DOWNLOADER_PACKAGE
                ? L10n.f(context, "Put %1$s in %2$s first.", Settings.YTDLNIS_PACKAGE_NAME, parentTitle)
                : L10n.f(context, "Turn on %1$s first.", parentTitle);
        CharSequence summary = pref.getSummary();
        String body = summary == null ? "" : summary.toString();
        // A number row's summary is lines ("0 to 1,000 videos", "Current: Off"), and a space ran
        // the note into the last of them; it gets a line of its own there, and follows the
        // sentence on a prose row. A choice row's summary is its value, "1.5x" or "Video", which
        // read as "Video Turn on ... first." run on, so it gets its own line there too.
        boolean ownLine = body.contains("\n") || pref instanceof android.preference.ListPreference;
        String reason = body.isEmpty() ? note : (ownLine ? "\n" : " ") + note;
        // The page keeps only this line in sight under a greyed row; its description waits behind "?".
        RowMarks.noteWaiting(pref, note);
        if (body.endsWith(reason)) return;
        pref.setSummary(body + reason);
        reasonSummaries.put(pref, reason);
    }

    /**
     * Shows the green button while a restart is owed and hides it when nothing is, and lets the
     * rows that owe it say "Restart pending" in place of the sentence every restart-gated row
     * carries, so the reader can see which of their changes are still waiting.
     */
    private void refreshRestartPending() {
        restartBar.refresh(getPreferenceScreen(), getActivity());
    }

    private static List<Preference> allRows(PreferenceGroup group) {
        return RestartBarController.allRows(group);
    }

    private void removeSearchRows() {
        for (Preference row : searchRows) {
            searchScreen.removePreference(row);
            reasonSummaries.remove(row);
            restartBar.removeSummary(row);
        }
        searchRows.clear();
    }

    private void updateSearchLongClicks() {
        View view = getView();
        ListView list = view == null ? null : view.findViewById(android.R.id.list);
        if (list != null) list.setLongClickable(searchScreen != null);
    }

    private static java.util.List<String> restartPendingKeys() {
        return RestartBarController.restartPendingKeys();
    }

    /**
     * The list under a bar that stays put, with the chips' pinned copy laid over the list's top
     * and the green restart button pinned under it.
     */
    @Override
    public View onCreateView(android.view.LayoutInflater inflater, android.view.ViewGroup container,
                             Bundle savedInstanceState) {
        View rows = super.onCreateView(inflater, container, savedInstanceState);
        android.widget.LinearLayout page = new android.widget.LinearLayout(inflater.getContext());
        page.setOrientation(android.widget.LinearLayout.VERTICAL);
        barSlot = new android.widget.FrameLayout(inflater.getContext());
        page.addView(barSlot, new android.widget.LinearLayout.LayoutParams(-1, -2));
        // Over the list rather than above it, so the copy coming and going never moves the rows.
        android.widget.FrameLayout stack = new android.widget.FrameLayout(inflater.getContext());
        stack.addView(rows, new android.widget.FrameLayout.LayoutParams(-1, -1));
        chipSlot = new android.widget.FrameLayout(inflater.getContext());
        chipSlot.setTag(PINNED_CHIPS_TAG);
        stack.addView(chipSlot, new android.widget.FrameLayout.LayoutParams(-1, -2, android.view.Gravity.TOP));
        page.addView(stack, new android.widget.LinearLayout.LayoutParams(-1, 0, 1f));
        page.addView(restartSlot(inflater.getContext()), new android.widget.LinearLayout.LayoutParams(-1, -2));
        pinBar();
        showChips();
        return page;
    }

    /**
     * The green Tap to apply changes button, pinned under the page on the cards' 18 dp line and
     * hidden until a restart-gated value differs from the one PineDrama is running with.
     */
    private View restartSlot(Context context) {
        return restartBar.createSlot(context);
    }

    /** Whether the green button shows under this page now, so nothing else need offer a restart. */
    public boolean restartButtonShown() {
        return restartBar.isShown() && isAdded();
    }

    /** Puts the main header's bar in its slot, again if the page was built anew under it. */
    private void pinBar() {
        if (barSlot == null) return;
        barSlot.removeAllViews();
        if (barHeader == null) return;
        barSlot.addView(barHeader.getView(null, barSlot), new android.widget.FrameLayout.LayoutParams(-1, -2));
        showTitle();
    }

    /**
     * The bar's title: Search settings while the search is open, else the page's name on a
     * category's page, else HushPine's logo and name (HushGram's SettingsListCore.showTitle, the
     * 2026-12-28 redesign: the page used to name itself beside its tile under the chips).
     */
    private void showTitle() {
        if (barHeader == null) return;
        SettingsMenuPreference page = openPage == null ? null : sectionMenus.get(openPage);
        barHeader.showTitle(searchScreen != null ? L10n.t(getActivity(), "Search settings") : null,
                page == null ? null : page.getTitle());
    }

    /**
     * The chips' pinned copy over the list's top, once the page's own chips have scrolled up out
     * of sight, and nothing while they show or on the main page.
     */
    private void showPinnedChips() {
        if (chipSlot == null) return;
        Context context = getActivity();
        View view = getView();
        ListView list = view == null ? null : view.findViewById(android.R.id.list);
        boolean pin = false;
        if (openPage != null && list != null && chipsRow != null && list.getAdapter() != null) {
            int at = -1;
            for (int position = 0; position < list.getAdapter().getCount(); position++) {
                if (list.getAdapter().getItem(position) == chipsRow) {
                    at = position;
                    break;
                }
            }
            int first = list.getFirstVisiblePosition();
            View top = list.getChildAt(0);
            pin = at >= 0 && (at < first || at == first && top != null && top.getTop() < list.getPaddingTop());
        }
        if (!pin || context == null) {
            if (chipSlot.getChildCount() > 0) chipSlot.removeAllViews();
            pinnedChipsFor = null;
            return;
        }
        if (chipSlot.getChildCount() > 0 && pinnedChipsFor == openPage) return;
        chipSlot.removeAllViews();
        chipSlot.addView(CategoryStrip.build(context, chips(context), true),
                new android.widget.FrameLayout.LayoutParams(-1, -2));
        pinnedChipsFor = openPage;
        // A jump to a row scrolls inside the list's own layout pass, which has already measured
        // this slot empty, so the chips would sit there with no height until something else moved.
        chipSlot.post(chipSlot::requestLayout);
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ListView list = view.findViewById(android.R.id.list);
        if (list != null) {
            // A layout calls this too, so the pinned chips come and go as the page's own ones do.
            list.setOnScrollListener(new android.widget.AbsListView.OnScrollListener() {
                @Override public void onScrollStateChanged(android.widget.AbsListView view, int state) {
                }

                @Override public void onScroll(android.widget.AbsListView view, int first, int count, int total) {
                    showPinnedChips();
                }
            });
            SettingsUi.styleScrollableList(list);
            // Keep the inline editor focused when the list rebuilds its search results.
            list.setItemsCanFocus(true);
            // The list itself never takes focus in touch mode (Hushfeed #696). AbsListView turns that on, and
            // ListView's layout then pulls focus onto itself and hands it back to the search field,
            // so the keyboard restarts its input on every layout. Gboard and SwiftKey change height
            // when they do, the window resizes, the list lays out again, and the keyboard flickers.
            list.setFocusableInTouchMode(false);
            list.setBackgroundColor(SettingsUi.background());
            list.setCacheColorHint(SettingsUi.background());
            list.setDivider(null);
            list.setDividerHeight(0);
            int side = 0;
            list.setPadding(SettingsUi.dp(getActivity(), side), 0,
                    SettingsUi.dp(getActivity(), side), SettingsUi.dp(getActivity(), 24));
            list.setClipToPadding(false);
            list.setScrollBarStyle(View.SCROLLBARS_INSIDE_OVERLAY);
        }

        Activity activity = getActivity();
        if (activity == null) {
            return;
        }
        Window window = activity.getWindow();
        // setStatusBarColor and setNavigationBarColor were here. Both do nothing from target 35,
        // which PineDrama is well past, so the bars are painted by the root view's own background
        // reaching behind them instead. The icon flags below still work.
        view.setBackgroundColor(SettingsUi.background());

        View decor = window.getDecorView();
        int visibility = decor.getSystemUiVisibility();
        if (SettingsUi.isDarkMode()) {
            visibility &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                visibility &= ~View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            }
        } else {
            visibility |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                visibility |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            }
        }
        decor.setSystemUiVisibility(visibility);
    }

    @SuppressWarnings("deprecation")
    @Override public android.animation.Animator onCreateAnimator(
            int transit, boolean enter, int nextAnim) {
        if ((transit == 0 && nextAnim == 0) || getActivity() == null) {
            return super.onCreateAnimator(transit, enter, nextAnim);
        }
        float dp24 = SettingsUi.dp(getActivity(), 24);
        boolean isRtl = getResources().getConfiguration().getLayoutDirection()
                == View.LAYOUT_DIRECTION_RTL;
        float endEdge = isRtl ? -dp24 : dp24;
        boolean opening = transit == android.app.FragmentTransaction.TRANSIT_FRAGMENT_OPEN;
        float fromX, toX;
        float fromAlpha, toAlpha;
        if (opening && enter) {
            fromX = endEdge; toX = 0f; fromAlpha = 0f; toAlpha = 1f;
        } else if (opening) {
            fromX = 0f; toX = -endEdge * 0.3f; fromAlpha = 1f; toAlpha = 0f;
        } else if (enter) {
            fromX = -endEdge * 0.3f; toX = 0f; fromAlpha = 0f; toAlpha = 1f;
        } else {
            fromX = 0f; toX = endEdge; fromAlpha = 1f; toAlpha = 0f;
        }
        ObjectAnimator slide = ObjectAnimator.ofFloat(null, "translationX", fromX, toX);
        ObjectAnimator fade = ObjectAnimator.ofFloat(null, "alpha", fromAlpha, toAlpha);
        AnimatorSet set = new AnimatorSet();
        set.playTogether(slide, fade);
        set.setDuration(220);
        set.setInterpolator(new android.view.animation.DecelerateInterpolator());
        return set;
    }

    @Override public void onSaveInstanceState(Bundle outState) {
        outState.putStringArrayList(EXPANDED_STATE,
                searchExpanded == null ? expandedGroups() : new ArrayList<>(searchExpanded));
        outState.putBoolean(SEARCH_ACTIVE_STATE, searchScreen != null);
        super.onSaveInstanceState(outState);
        rememberSearchPosition();
        searchController.saveState(outState, searchInput);
        outState.putString(PENDING_DOWNLOAD_PATH_STATE, pendingDownloadPathKey);
    }

    @Override public void onActivityCreated(Bundle state) {
        super.onActivityCreated(state);
        if (pendingDownloadPathKey == null && state != null) {
            pendingDownloadPathKey = state.getString(PENDING_DOWNLOAD_PATH_STATE);
        }
        if (state != null && searchInput != null) {
            String savedQuery = searchController.restoreState(state);
            if (savedQuery != null && !savedQuery.isEmpty()) {
                searchInput.setQuery(savedQuery);
                updateSearchResults(savedQuery);
            }
        }
        // Before the rows bind, so the first frame already has its dots.
        if (getActivity() != null) NewSettingDots.start(getActivity(), this::newSettingRows);
        ListView list = getView().findViewById(android.R.id.list);
        if (list != null && list.getAdapter() != null) {
            styledAdapter = new SettingsListAdapter(list.getAdapter(), searchRows);
            styledAdapter.setCardBreaks(this::startsCard);
            styledAdapter.setShown(this::shownOnPage);
            list.setAdapter(styledAdapter);
            // The platform reads a tap's row from its own list, which an open page filters, so
            // each tap goes on with the row's place in that list.
            list.setOnItemClickListener((parent, row, position, id) -> {
                PreferenceScreen screen = getPreferenceScreen();
                SettingsListAdapter adapter = styledAdapter;
                if (screen == null || adapter == null) return;
                int headers = ((ListView) parent).getHeaderViewsCount();
                screen.onItemClick(parent, row, adapter.rootPosition(position - headers) + headers, id);
            });
            {
                list.setOnItemLongClickListener((parent, row, position, id) -> {
                    if (row == null || row.getParent() != parent
                            || parent.getPositionForView(row) != position) return false;
                    Object item = parent.getItemAtPosition(position);
                    return item instanceof SearchTogglePreference
                            && ((SearchTogglePreference) item).openLocation();
                });
                list.setAccessibilityDelegate(new View.AccessibilityDelegate() {
                    @Override public void onInitializeAccessibilityNodeInfo(View host,
                            android.view.accessibility.AccessibilityNodeInfo info) {
                        super.onInitializeAccessibilityNodeInfo(host, info);
                        info.setLongClickable(false);
                        info.removeAction(android.view.accessibility.AccessibilityNodeInfo.AccessibilityAction.ACTION_LONG_CLICK);
                    }
                });
                updateSearchLongClicks();
                restoreSearchPosition(list);
            }
            String targetKey = getTargetKey();
            String returnRow = getArguments() == null ? null : getArguments().getString(ARG_RETURN_ROW);
            boolean returning = arrived;
            arrived = true;
            if (!returning && targetKey == null && returnRow != null && state == null) {
                // Only on arrival: a recreated page keeps the scroll the list saved for it.
                scrollToPreference(list, returnRow, false);
                list.post(() -> scrollToPreference(list, returnRow, false));
            }
            if (!returning && targetKey != null && state == null) {
                scrollToPreference(list, targetKey, false);
                list.post(() -> {
                    if (!isAdded() || getView() == null) return;
                    if (findPreference(targetKey) == null) {
                        SettingsActionBanner.showNotice(getActivity(), L10n.t(getActivity(),
                                "This setting isn't available. Search for another setting."));
                    } else scrollToPreference(list, targetKey);
                });
            }
        }
    }

    @Override public void onDestroyView() {
        // The search page raises the keyboard for its field, and popping the page left it up
        // over whatever page came next until Back was pressed once more. The system Back closes
        // it because the field still has focus; taking it down with the view covers the header's
        // Back and a tapped result alike, since both replace this view.
        rememberSearchPosition();
        hideKeyboard();
        if (styledAdapter != null) {
            styledAdapter.dispose();
            styledAdapter = null;
        }
        // A page another one opened over (a section, the Lab) stays on the back stack with no
        // view, and these held its whole old view tree there until it came back. The rows are
        // the screen's and stay; the next onCreateView builds the slots and the bar's title again.
        barSlot = null;
        chipSlot = null;
        restartBar.forgetViews();
        if (masterHeader != null) masterHeader.forgetViews();
        super.onDestroyView();
    }

    private void rememberSearchPosition() {
        View view = getView();
        ListView list = view == null ? null : view.findViewById(android.R.id.list);
        searchController.rememberPosition(list, searchInput);
    }

    private void restoreSearchPosition(ListView list) {
        searchController.restorePosition(
                list,
                () -> getView() == null ? null : getView().findViewById(android.R.id.list),
                () -> searchInput);
    }

    private Section getRequestedSection() {
        Bundle arguments = getArguments();
        if (arguments == null) {
            return null;
        }
        String name = arguments.getString(ARG_SECTION);
        if (name == null) {
            return null;
        }
        try {
            return Section.valueOf(name);
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    private boolean isSearchRequested() {
        return searchScreen != null;
    }

    private Hub getRequestedHub() {
        Bundle arguments = getArguments();
        String name = arguments == null ? null : arguments.getString(ARG_HUB);
        if (name == null) return null;
        try {
            return Hub.valueOf(name);
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    /** Sections stay on this screen; home() accepts old section-page markers too. */
    String pageKey() {
        return isSearchRequested() ? PAGE_SEARCH : PAGE_HOME;
    }

    String returnMarker() {
        ArrayList<String> expanded = searchExpanded == null ? expandedGroups() : searchExpanded;
        String page = pageKey();
        if (!expanded.isEmpty()) page += ":" + android.text.TextUtils.join(",", expanded);
        String row = rowInView();
        return row == null ? page : page + ROW_MARK + row;
    }

    /** The first row whole on screen, or null while the page is at its top. */
    private String rowInView() {
        View view = getView();
        ListView list = view == null ? null : view.findViewById(android.R.id.list);
        if (list == null || list.getAdapter() == null || list.getFirstVisiblePosition() == 0) return null;
        int first = list.getFirstVisiblePosition();
        // The rows behind the chips' pinned copy aren't in view either.
        int covered = chipSlot != null && chipSlot.getChildCount() > 0 ? chipSlot.getChildAt(0).getHeight() : 0;
        for (int index = 0; index < list.getChildCount(); index++) {
            Object item = list.getAdapter().getItem(first + index);
            if (list.getChildAt(index).getTop() < covered || !(item instanceof Preference)) continue;
            String key = ((Preference) item).getKey();
            if (key != null && !key.isEmpty() && key.indexOf(ROW_MARK) < 0) return key;
        }
        return null;
    }

    /** Restores current inline markers and older section-page links on the main screen. */
    public static PineDramaPreferenceFragment home(String marker) {
        PineDramaPreferenceFragment home = new PineDramaPreferenceFragment();
        Bundle arguments = new Bundle();
        if (marker != null) {
            int mark = marker.indexOf(ROW_MARK);
            String page = mark < 0 ? marker : marker.substring(0, mark);
            if (mark >= 0 && mark < marker.length() - 1)
                arguments.putString(ARG_RETURN_ROW, marker.substring(mark + 1));
            if (page.equals(PAGE_SEARCH) || page.startsWith(PAGE_SEARCH + ":"))
                arguments.putBoolean(ARG_SEARCH, true);
            if (page.startsWith(PAGE_SECTION)) {
                arguments.putString(ARG_SECTION, page.substring(PAGE_SECTION.length()));
            } else if (page.equals(PAGE_HUB + Hub.ABOUT.name())) {
                arguments.putString(ARG_HUB, Hub.ABOUT.name());
            } else if (page.startsWith(PAGE_HOME + ":") || page.startsWith(PAGE_SEARCH + ":")) {
                arguments.putStringArrayList(ARG_EXPANDED,
                        new ArrayList<>(java.util.Arrays.asList(
                                page.substring(page.indexOf(':') + 1).split(","))));
            }
        }
        if (!arguments.isEmpty()) home.setArguments(arguments);
        return home;
    }

    /** Legacy callers resolve a page marker to a configured main screen. */
    public static PineDramaPreferenceFragment forPage(String page) {
        if (page == null || page.equals(PAGE_HOME) || page.startsWith(PAGE_HOME + "#")) return null;
        String name = page.split("#", 2)[0];
        if (name.equals(PAGE_SEARCH) || name.startsWith(PAGE_SEARCH + ":")
                || name.startsWith(PAGE_HOME + ":") || name.equals(PAGE_HUB + Hub.ABOUT.name()))
            return home(page);
        if (name.startsWith(PAGE_SECTION)) {
            try {
                Section.valueOf(name.substring(PAGE_SECTION.length()));
                return home(page);
            } catch (IllegalArgumentException gone) {
                return null;
            }
        }
        return null;
    }

    private String getTargetKey() {
        Bundle arguments = getArguments();
        if (arguments == null) {
            return null;
        }
        String key = arguments.getString(ARG_TARGET_KEY);
        return key == null || key.isEmpty() ? null : key;
    }

    private void createSearchMenu(Context context, PreferenceScreen screen) {
        if (searchScreen != null) return;
        // The results show over every category, and ending the search goes back to the page it
        // started on, as HushGram's does.
        Section from = openPage;
        closePage();
        // The list view's pages are fixed open, so they fold first like every other page does.
        if (settingsAsList()) showAsList(false);
        searchExpanded = expandedGroups();
        if (from != null && !searchExpanded.contains(from.name())) searchExpanded.add(from.name());
        for (SettingsMenuPreference menu : sectionMenus.values()) menu.setExpanded(false);
        if (aboutMenu != null) aboutMenu.setExpanded(false);
        searchScreen = screen;
        screen.removePreference(searchEntry);
        // The results come right under the field, and the view a tap gives means nothing there.
        if (viewToggle != null) screen.removePreference(viewToggle);
        if (gridToggle != null) screen.removePreference(gridToggle);
        searchInput = new SettingsSearchInputPreference(context, this::updateSearchResults);
        searchInput.setKey("action_search_settings");
        searchInput.setOrder(-900);
        screen.addPreference(searchInput);
        searchIndex = searchableRows(context);
        updateSearchResults("");
        updateSearchLongClicks();
    }

    private void updateSearchResults(String query) {
        if (searchScreen == null) {
            return;
        }
        removeSearchRows();

        // Folding happens before the empty check: a query of nothing but accent marks is not
        // empty as typed but folds away to nothing, and every setting contains "".
        String typed = query == null ? "" : query.trim();
        shownSearch = typed;
        showTitle();
        String normalizedQuery = normalizeSearchText(typed);
        if (normalizedQuery.isEmpty()) {
            if (typed.isEmpty()) {
                if (searchInput != null) searchInput.hideResultCount();
                if (!addRecentSearches()) {
                    addSearchState("Start typing", "Search by name, description or category.");
                }
            } else {
                // "???" folds to nothing as well. Start typing, under a box with text in it,
                // read as if the search had ignored it.
                if (searchInput != null) searchInput.showResultCount(0);
                addSearchState("No matching settings", NO_MATCHES_SUMMARY);
            }
            return;
        }

        // Whole-word hits first, title hits ahead of description hits: SearchMatch has the why.
        List<SettingsSearchController.SearchResult> matches =
                app.morphe.extension.pinedrama.settings.SearchMatch.rank(searchIndex, typed);
        if (searchInput != null) searchInput.showResultCount(matches.size());
        if (matches.isEmpty()) {
            addSearchState("No matching settings", NO_MATCHES_SUMMARY);
            return;
        }

        int order = -700;
        java.util.Set<String> flipped = new java.util.HashSet<>();
        for (SettingsSearchController.SearchResult result : matches) {
            // A plain switch is flipped right here, the way it is on its page, and the page's
            // change handling does the rest: the restart row, availability, the saved value.
            // One row per setting, so two pages binding the same switch can't disagree.
            Setting<?> setting = result.flipsInPlace ? Setting.getSettingFromPath(result.key) : null;
            if (setting instanceof app.morphe.extension.shared.settings.BooleanSetting
                    && setting.isAvailable() && flipped.add(setting.key)) {
                SearchTogglePreference toggle = new SearchTogglePreference(getActivity(), result.title,
                        result.displaySummary(), (app.morphe.extension.shared.settings.BooleanSetting) setting, typed, () -> {
                            searchIndexStale = true;
                            openSection(result.section, result.key);
                        });
                toggle.setOrder(order++);
                mark(toggle, resultIcon(result));
                searchRows.add(toggle);
                searchScreen.addPreference(toggle);
                continue;
            }
            Preference row = new Preference(getActivity());
            row.setTitle(result.title);
            row.setSummary(result.displaySummary());
            row.setOrder(order++);
            mark(row, resultIcon(result));
            row.setOnPreferenceClickListener(preference -> {
                app.morphe.extension.pinedrama.settings.SettingsSearchHistory.add(typed);
                // A result's page can change what the rows show, so they read again on the way back.
                // A dialog or a link can't, and a plain pause (the screen going off) leaves them be.
                searchIndexStale = !LicensesPreference.KEY.equals(result.key)
                        && !MorphePineDramaAboutPreference.KEY.equals(result.key)
                        && !SUPPORT_KEY.equals(result.key);
                if (FEATURE_GATE_LAB_KEY.equals(result.key)) {
                    FeatureGateLabFragment.open(getActivity());
                } else if (LicensesPreference.KEY.equals(result.key)) {
                    LicensesPreference.show(getActivity());
                } else if (MorphePineDramaAboutPreference.KEY.equals(result.key)) {
                    Utils.openLink(MorphePineDramaAboutPreference.SOURCE_URL);
                } else if (SUPPORT_KEY.equals(result.key)) {
                    openWebPage(getActivity(), SUPPORT_URL);
                } else if (EXPORT_KEY.equals(result.key) || IMPORT_KEY.equals(result.key)) {
                    closeSearch();
                    if (!SettingsBackupPreference.start(this, EXPORT_KEY.equals(result.key))) {
                        openSection(Section.BACKUP);
                    }
                } else if (SUSPENDED_KEY.equals(result.key)) {
                    // The main page at its card, opened, as a tap on the card itself would leave it.
                    closeSearch();
                    if (suspendedMenu instanceof SettingsMenuPreference) {
                        ((SettingsMenuPreference) suspendedMenu).setExpanded(true);
                    }
                    revealInline(SUSPENDED_KEY);
                } else if (BuildDetailsPreference.KEY.equals(result.key)
                        || ReleaseNotes.KEY.equals(result.key)) {
                    openHub(Hub.ABOUT, result.key);
                } else if (result.foundByChoiceOnly(typed)) {
                    openChoices(result.section, result.key);
                } else {
                    openSection(result.section, result.key);
                }
                return true;
            });
            searchRows.add(row);
            searchScreen.addPreference(row);
        }
    }

    /**
     * Recent searches under the empty box, with a row that forgets them all (#232, after
     * OmerKurdi79's version). False when there are none, for Start typing to show instead.
     */
    private boolean addRecentSearches() {
        return SettingsSearchController.addRecentSearches(
                getActivity(),
                searchScreen,
                searchRows,
                picked -> {
                    if (searchInput != null) searchInput.setQuery(picked);
                    if (!picked.equals(shownSearch)) updateSearchResults(picked);
                },
                () -> updateSearchResults(""));
    }

    private void addSearchState(String title, String summary) {
        SettingsSearchController.addSearchState(getActivity(), searchScreen, searchRows, title, summary);
    }

    private static String resultIcon(SettingsSearchController.SearchResult result) {
        return SettingsSearchController.resultIcon(result);
    }

    /** Gives [row] the [icon] it leads with, which the list paints in the heading colour. */
    private static Preference mark(Preference row, String icon) {
        row.setIcon(SettingsIcons.icon(row.getContext(), icon, ScreenColors.current().heading));
        return row;
    }

    /**
     * Gives every row under [group] without an icon of its own one picked by the words of its
     * key, or [fallback], its section's. Headings and categories only hold rows.
     */
    private static void markRows(PreferenceGroup group, String fallback) {
        for (int i = 0; i < group.getPreferenceCount(); i++) {
            Preference row = group.getPreference(i);
            boolean holder = row instanceof SectionHeadingPreference || row instanceof PreferenceCategory;
            if (!holder && row.getIcon() == null) mark(row, SettingsIcons.forKey(row.getKey(), fallback));
            if (row instanceof PreferenceGroup) markRows((PreferenceGroup) row, fallback);
        }
    }

    /** Set by tests, which see Utils' empty release version and so never a pending What's new. */
    private static volatile String releaseVersionForTests;

    public static void setReleaseVersionForTests(String version) {
        releaseVersionForTests = version;
    }

    private static String releaseVersion() {
        String forTests = releaseVersionForTests;
        return forTests != null ? forTests : Utils.getPatchesReleaseVersion();
    }

    /**
     * The rows search looks through. In a translated language each one answers to its English name
     * as well: Morphe lists the patches in English, and so do most posts about them, and typing
     * one of those names found nothing (S25 in German, 2026-12-22). Every row also answers to the
     * name of the patch that owns its setting, in any language: Look like the store app's switch
     * is called Pass PineDrama's install checks, and typing the patch's name found nothing (#16).
     */
    private List<SettingsSearchController.SearchResult> searchableRows(Context context) {
        List<SettingsSearchController.SearchResult> rows =
                buildSearchIndex(context, FeatureGateLabRuntime.isInstalled());
        boolean translated = L10n.isTranslated(context);
        for (SettingsSearchController.SearchResult row : rows) {
            if (translated) row.alsoFoundBy(L10n.english(context, row.title));
            for (String patch : SettingsSearchController.patchNamesFor(row.key)) {
                row.alsoFoundBy(patch);
            }
        }
        return rows;
    }

    private List<SettingsSearchController.SearchResult> buildSearchIndex(
            Context context, boolean featureGateLabInstalled) {
        List<SettingsSearchController.SearchResult> results = new ArrayList<>();
        PreferenceScreen scratch = getPreferenceManager().createPreferenceScreen(context);
        for (Section section : Section.values()) {
            if (section == Section.BACKUP) {
                PreferenceScreen backupRows = getPreferenceManager().createPreferenceScreen(context);
                SettingsBackupPreference.addTo(this, backupRows);
                SettingsSearchController.indexRows(results, backupRows, section, L10n.t(context, section.title));
                continue;
            }
            PreferenceCategory category = createCategory(context, scratch, section);
            if (category == null) {
                continue;
            }
            String categoryTitle = String.valueOf(category.getTitle());
            SettingsSearchController.indexRows(results, category, section, categoryTitle);
            scratch.removePreference(category);
        }
        String homeTitle = "HushPine";
        String about = L10n.t(context, Hub.ABOUT.title);
        if (featureGateLabInstalled) {
            results.add(new SettingsSearchController.SearchResult(
                    null,
                    FEATURE_GATE_LAB_KEY,
                    L10n.t(context, "Feature Gate Lab"),
                    L10n.t(context, "Advanced. Find and force the hidden switches PineDrama uses "
                            + "to test features."),
                    homeTitle,
                    "override gates"
            ));
        }
        results.add(new SettingsSearchController.SearchResult(
                Section.DIAGNOSTICS,
                BaseSettings.PAUSED.key,
                L10n.t(context, "Pause HushPine"),
                L10n.t(context, PAUSE_SUMMARY),
                L10n.t(context, Section.DIAGNOSTICS.title)
        ));
        results.add(new SettingsSearchController.SearchResult(
                null,
                MorphePineDramaAboutPreference.KEY,
                "HushPine",
                MorphePineDramaAboutPreference.currentSummary(context).toString(),
                about
        ));
        results.add(new SettingsSearchController.SearchResult(
                null,
                BuildDetailsPreference.KEY,
                L10n.t(context, "Build details"),
                L10n.t(context, BuildDetailsPreference.SUMMARY),
                about,
                "version"
        ));
        String releaseVersion = releaseVersion();
        if (ReleaseNotes.pending(context, releaseVersion)) {
            results.add(new SettingsSearchController.SearchResult(
                    null,
                    ReleaseNotes.KEY,
                    L10n.t(context, "What's new"),
                    L10n.f(context, "Changes in HushPine %1$s", ReleaseNotes.rowVersion(context, releaseVersion)),
                    about,
                    "release notes changelog"
            ));
        }
        results.add(new SettingsSearchController.SearchResult(
                null,
                LicensesPreference.KEY,
                LicensesPreference.title(context),
                LicensesPreference.summary(context),
                about
        ));
        results.add(new SettingsSearchController.SearchResult(null, EXPORT_KEY, L10n.t(context, "Export settings"), "",
                homeTitle, "backup save file"));
        results.add(new SettingsSearchController.SearchResult(null, IMPORT_KEY, L10n.t(context, "Import settings"), "",
                homeTitle, "restore load file"));
        results.add(new SettingsSearchController.SearchResult(null, SUSPENDED_KEY, L10n.t(context, "If your account gets suspended"), "",
                homeTitle, "ban banned appeal blocked"));
        results.add(new SettingsSearchController.SearchResult(null, SUPPORT_KEY, L10n.t(context, "Support"), "",
                homeTitle, "coffee ko-fi donate tip"));
        return results;
    }

    static boolean flipsInPlace(Preference preference) {
        return SettingsSearchController.flipsInPlace(preference);
    }

    static final String LOG_DIAGNOSTICS_KEYWORDS = SettingsSearchController.LOG_DIAGNOSTICS_KEYWORDS;
    static final java.util.Map<String, String> SEARCH_ALIASES = SettingsSearchController.SEARCH_ALIASES;

    private static String normalizeSearchText(String value) {
        return SettingsSearchController.normalizeSearchText(value);
    }

    private static PreferenceCategory createCategory(
            Context context,
            PreferenceScreen screen,
            Section section
    ) {
        switch (section) {
            case FEED_FILTER:
                return new FeedFilterPreferenceCategory(context, screen);
            case FEED_NAVIGATION:
                return new FeedNavigationPreferenceCategory(context, screen);
            case INTERFACE:
                return new InterfacePreferenceCategory(context, screen);
            case COMMENTS:
                return new CommentsPreferenceCategory(context, screen);
            case DOWNLOADS:
                return new DownloadsPreferenceCategory(context, screen);
            case PLAYBACK:
                return new PlaybackPreferenceCategory(context, screen);
            case SCREEN_TIME:
                return new ScreenTimePreferenceCategory(context, screen);
            case BACKUP:
                // Its four actions are added by expandSection.
                return null;
            case INBOX:
                return new InboxPreferenceCategory(context, screen);
            case SHARE:
                return new SharePreferenceCategory(context, screen);
            case REGION:
                return new SimSpoofPreferenceCategory(context, screen);
            case PRIVACY:
                return new PrivacyPreferenceCategory(context, screen);
            case DIAGNOSTICS:
                return new DebugPreferenceCategory(context, screen);
            case BEHAVIOR:
            default:
                return new ExtensionPreferenceCategory(context, screen);
        }
    }

    private void scrollToPreference(ListView list, String key) {
        scrollToPreference(list, key, true);
    }

    /**
     * Puts [key]'s row under whatever stays pinned over the list's top. A search result's row is
     * flashed with some room above it; a restart's return row comes back as it was left.
     */
    private void scrollToPreference(ListView list, String key, boolean highlight) {
        if (list == null) return;
        SettingsRowHighlighter.scrollToPreference(list, key, rowTop(list, key, highlight), highlight);
    }

    private int rowTop(ListView list, String key, boolean highlight) {
        return pinnedChipsOver(list, key)
                + (highlight ? SettingsUi.dp(list.getContext(), SettingsRowHighlighter.ROOM_ABOVE_DP) : 0);
    }

    /**
     * How much of the list's top the chips' pinned copy covers once [key]'s row is scrolled there:
     * its height when the row comes after the page's own chips, and nothing for one above them or
     * on the main page. A row jumped to used to land right behind the copy (S25, 2026-12-22).
     */
    private int pinnedChipsOver(ListView list, String key) {
        if (openPage == null || chipSlot == null || chipsRow == null || list.getAdapter() == null) return 0;
        boolean pastChips = false;
        for (int position = 0; position < list.getAdapter().getCount(); position++) {
            Object item = list.getAdapter().getItem(position);
            if (item == chipsRow) {
                pastChips = true;
            } else if (item instanceof Preference && key.equals(((Preference) item).getKey())) {
                return pastChips ? Math.max(0, pinnedChipsHeight(list) - list.getPaddingTop()) : 0;
            }
        }
        return 0;
    }

    /** The pinned copy's height, measured on a copy of its own while none is up yet. */
    private int pinnedChipsHeight(ListView list) {
        View strip = chipSlot.getChildAt(0);
        if (strip != null && strip.getHeight() > 0) return strip.getHeight();
        strip = CategoryStrip.build(list.getContext(), chips(list.getContext()), true);
        strip.measure(View.MeasureSpec.makeMeasureSpec(Math.max(1, list.getWidth()), View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        return strip.getMeasuredHeight();
    }

    static void highlightRow(ListView list, int position) {
        SettingsRowHighlighter.highlightRow(list, position);
    }

    static void clearRowHighlight(View row) {
        SettingsRowHighlighter.clearRowHighlight(row);
    }

    static void clearRecycledHighlight(View row, Object preference) {
        SettingsRowHighlighter.clearRecycledHighlight(row, preference);
    }

    /**
     * The main page, in the order every Hush package's settings share (HushGram's SettingsDialog):
     * the header, the risk notice until Got it, Search, each group's name over one card of its
     * categories, then Report a problem, the view switch, Export and Import, If your account gets
     * suspended and Support. A category's row opens its page in place of all this.
     */
    private void createMasterMenu(Context context, PreferenceScreen screen) {
        // The bar isn't a row: onCreateView pins it above the list, so it stays as the rows scroll.
        masterHeader = SettingsHeaderPreference.master(context, this::navigateBack, this::openSearch);
        pageHeader = new SettingsHeader(context);
        pageHeader.setOrder(-1000);
        screen.addPreference(pageHeader);
        riskNotice = null;
        if (!Settings.RISK_NOTICE_DISMISSED.savedValue()) {
            riskNotice = new RiskNoticePreference(context, this::dismissRiskNotice,
                    RowMarks.anyInBuild() ? this::seeMarkedSwitches : null);
            screen.addPreference(riskNotice);
        }
        searchEntry = new SettingsSearchEntryPreference(context, preference -> {
            openSearch();
            return true;
        });
        searchEntry.setKey("action_search_settings");
        searchEntry.setOrder(-900);
        screen.addPreference(searchEntry);
        // Right under the search, shown only while a page is open: Search, then the chips.
        chipsRow = new CategoryStrip.Row(context, () -> chips(getActivity()));
        screen.addPreference(chipsRow);
        viewToggle = new SettingsViewTogglePreference(context, preference -> {
            toggleListView();
            return true;
        });
        screen.addPreference(viewToggle);
        gridToggle = new SettingsViewTogglePreference(context, SettingsViewTogglePreference.Kind.GRID,
                preference -> {
                    toggleGrid();
                    return true;
                });
        if (!settingsAsList()) screen.addPreference(gridToggle);
        groupLabels.clear();
        categoryGrid = new CategoryGrid(context, this::gridTiles);
        // Right before the groups, which it stands in for while the grid is picked.
        categoryGrid.setOrder(9_999);
        screen.addPreference(categoryGrid);

        // Search results occupy the space between the field (-900) and the groups (10000 on).
        int order = 10000;
        for (Group group : Group.values()) {
            List<Section> sections = new ArrayList<>();
            for (Section section : group.sections) if (section.isAvailable()) sections.add(section);
            boolean app = group == Group.APP;
            if (sections.isEmpty() && !app) continue;
            Preference label = SectionHeadingPreference.group(context, group.title);
            label.setOrder(order++);
            screen.addPreference(label);
            groupLabels.add(label);
            for (Section section : sections) addMenu(screen, section).setOrder(order++);
            if (app && FeatureGateLabRuntime.isInstalled()) addFeatureGateLab(screen).setOrder(order++);
            if (app) addAbout(screen).setOrder(order++);
        }
        // Detailed state and recovery, with Turn HushPine back on while paused.
        SettingsStatusPreference status = new SettingsStatusPreference(context,
                () -> openSection(Section.DIAGNOSTICS));
        status.setTurnBackOnAction(this::turnHushPineBackOn);
        status.setOrder(order);
        screen.addPreference(status);
        reportRow = addReportProblem(screen);
        reportRow.setOrder(30_000);
        // The view switch takes 30 010 here, or its place under the search in the list view.
        addExportImport(screen);
        suspendedMenu = addSuspended(screen);
        suspendedMenu.setOrder(30_030);
        supportRow = addSupport(screen);
        supportRow.setOrder(30_040);
        // Pause is on its page, built now so the row is always there to find.
        SettingsMenuPreference diagnostics = sectionMenus.get(Section.DIAGNOSTICS);
        if (diagnostics != null) {
            Preference pause = pauseRow(context);
            pause.setOrder(-1);
            diagnostics.addPreference(pause);
        }
        if (settingsAsList()) showAsList(true);
    }

    /** Got it on the risk notice: the card goes, and stays gone. */
    private void dismissRiskNotice() {
        Settings.RISK_NOTICE_DISMISSED.save(true);
        PreferenceScreen screen = getPreferenceScreen();
        if (screen != null && riskNotice != null) screen.removePreference(riskNotice);
        riskNotice = null;
    }

    /**
     * See them on the risk notice: Search opens with the red line in it, which every switch TikTok
     * can see carries, so the results are those switches (HushGram's See them; HushPine has no page
     * of them to open instead).
     */
    private void seeMarkedSwitches() {
        Activity activity = getActivity();
        if (activity == null) return;
        String line = L10n.t(activity, "TikTok can see this.");
        openSearch();
        if (searchInput != null) searchInput.setQuery(line);
        if (!line.equals(shownSearch)) updateSearchResults(line);
    }

    /** Where a card ends early on the main page: each row of its last part is a card of its own. */
    private boolean startsCard(Object item) {
        // The two view switches share a small card: the list switch starts it, the grid one joins.
        return item != null && (item == reportRow || item == viewToggle || item == exportRow
                || item == suspendedMenu || item == supportRow || item == resetRow);
    }

    /**
     * Opens [section]'s page in place of the main page: its tile and name at the top, its rows on
     * one card, Reset to defaults at the end and the chips pinned under the bar. The list view has
     * every page open already, so there it only makes sure this one's rows are built.
     */
    private void openPage(Section section) {
        if (section == null) return;
        SettingsMenuPreference menu = sectionMenus.get(section);
        if (menu == null) return;
        if (settingsAsList()) {
            expandSection(section);
            return;
        }
        if (openPage == section) return;
        if (openPage != null) leavePage();
        expandSection(section);
        openPage = section;
        menu.setHero(true);
        menu.setSelectable(false);
        addResetRow(menu, section);
        if (styledAdapter != null) styledAdapter.setShown(this::shownOnPage);
        showChips();
        showTitle();
        View view = getView();
        ListView list = view == null ? null : view.findViewById(android.R.id.list);
        if (list != null) list.setSelection(0);
    }

    /** Back on an open page: the main page again. False when none is open. */
    private boolean closePage() {
        if (openPage == null) return false;
        Section was = openPage;
        leavePage();
        if (styledAdapter != null) styledAdapter.setShown(this::shownOnPage);
        showChips();
        showTitle();
        // The main page comes back at the category the reader came from.
        SettingsMenuPreference menu = sectionMenus.get(was);
        View view = getView();
        ListView list = view == null ? null : view.findViewById(android.R.id.list);
        // In the grid, the tiles are where it came from.
        String back = gridShown() ? CategoryGrid.KEY : menu == null ? null : menu.getKey();
        if (list != null && back != null) list.post(() -> scrollToPreference(list, back, false));
        return true;
    }

    private void leavePage() {
        SettingsMenuPreference menu = sectionMenus.get(openPage);
        openPage = null;
        if (menu != null) {
            if (resetRow != null) menu.removePreference(resetRow);
            menu.setHero(false);
            menu.setSelectable(true);
            menu.setExpanded(false);
        }
        resetRow = null;
    }

    /**
     * What the list shows: on an open page the search, the chips, its own head and its rows; on
     * the main page everything but the chips, with the grid in place of the categories' rows and
     * their group names while it's picked.
     */
    private boolean shownOnPage(Object item) {
        Section page = openPage;
        if (item == chipsRow && chipsRow != null) return page != null;
        if (item == categoryGrid && categoryGrid != null) return page == null && gridShown();
        if (page == null) {
            if (!gridShown()) return true;
            return !(item instanceof SettingsMenuPreference && sectionMenus.containsValue(item)
                    || groupLabels.contains(item));
        }
        SettingsMenuPreference menu = sectionMenus.get(page);
        if (item == menu || item == searchEntry) return true;
        SettingsListAdapter adapter = styledAdapter;
        return adapter != null && adapter.menuOf(item) == menu;
    }

    /**
     * The chips while a page is open: a row of the list right under Search, and its pinned copy
     * over the list once that row scrolls away. Nothing on the main page.
     */
    private void showChips() {
        if (chipsRow != null) chipsRow.refresh();
        pinnedChipsFor = null;
        if (chipSlot != null) chipSlot.removeAllViews();
        View view = getView();
        if (view != null) view.post(this::showPinnedChips);
    }

    /** A tab per category, the open page's underlined, each opening its page in place. */
    private List<CategoryStrip.Chip> chips(Context context) {
        List<CategoryStrip.Chip> chips = new ArrayList<>();
        if (context == null || openPage == null) return chips;
        for (Group group : Group.values()) {
            for (Section section : group.sections) {
                SettingsMenuPreference menu = sectionMenus.get(section);
                if (menu == null) continue;
                chips.add(new CategoryStrip.Chip(sectionKey(section), L10n.t(context, section.title),
                        section == openPage, () -> openPage(section)));
            }
        }
        return chips;
    }

    /** Reset to defaults at the end of a page that has switches and choices of its own. */
    private void addResetRow(SettingsMenuPreference menu, Section section) {
        if (section == Section.DIAGNOSTICS || section == Section.BACKUP) return;
        Context context = getActivity();
        Preference reset = new Preference(context);
        reset.setKey(RESET_PAGE_KEY);
        reset.setPersistent(false);
        reset.setTitle(L10n.t(context, "Reset to defaults"));
        mark(reset, SettingsIcons.UPDATES);
        reset.setOrder(Integer.MAX_VALUE - 1);
        reset.setOnPreferenceClickListener(preference -> {
            resetPage(section);
            return true;
        });
        resetRow = reset;
        menu.addPreference(reset);
    }

    /**
     * The setting Reset to defaults puts back for a row: a switch, a choice, the tabs to keep or a
     * checklist's ticks. Null for a row it leaves alone.
     */
    private static Setting<?> resettable(Preference row) {
        // A checklist's row goes by a name of its own, not its setting's.
        if (row instanceof PopupLabelChecklistPreference) return Settings.POPUP_LABEL_PICKS;
        if (row instanceof ProfileShortcutChecklistPreference) return Settings.PROFILE_SHORTCUT_PICKS;
        boolean choice = row instanceof android.preference.TwoStatePreference
                || row instanceof ChoicePreference || row instanceof android.preference.ListPreference
                || row instanceof TabSelectionPreference;
        String key = row.getKey();
        if (!choice || key == null || key.equals(BaseSettings.PAUSED.key)
                || key.equals(BaseSettings.SAFE_MODE.key)) return null;
        return Setting.getSettingFromPath(key);
    }

    /**
     * Puts this page's switches and choices back to their defaults straight away, with Undo on the
     * bar that says so. Files, typed text, backups, Pause and diagnostics stay as they are, and so
     * does a screen time budget while today's is locked.
     */
    private void resetPage(Section section) {
        SettingsMenuPreference menu = sectionMenus.get(section);
        Activity activity = getActivity();
        if (menu == null || activity == null) return;
        boolean budgetHeld = section == Section.SCREEN_TIME && (SessionBudget.lockedToday()
                || Settings.SESSION_BUDGET_WAIT_TO_LOOSEN.savedValue());
        if (budgetHeld) {
            SettingsActionBanner.showNotice(activity, L10n.f(activity,
                    "Today's budget is locked. This can be changed again at %1$s.",
                    SessionLockOverlay.resetTimeLabel()));
            return;
        }
        java.util.Map<Setting<?>, Object> before = new java.util.LinkedHashMap<>();
        for (Preference row : allRows(menu)) {
            Setting<?> setting = resettable(row);
            if (setting == null || java.util.Objects.equals(setting.savedValue(), setting.defaultValue)) continue;
            before.put(setting, setting.savedValue());
        }
        if (before.isEmpty()) {
            SettingsActionBanner.showNotice(activity, L10n.t(activity, "This page is already at its defaults"));
            return;
        }
        for (Setting<?> setting : before.keySet()) setting.resetToDefault();
        onSettingsBatchChanged(before);
        SettingsActionBanner.showUndo(activity, L10n.t(activity, "Page reset to defaults"), () -> {
            java.util.Map<Setting<?>, Object> undone = new java.util.LinkedHashMap<>();
            for (java.util.Map.Entry<Setting<?>, Object> entry : before.entrySet()) {
                undone.put(entry.getKey(), entry.getKey().savedValue());
                put(entry.getKey(), entry.getValue());
            }
            onSettingsBatchChanged(undone);
        });
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void put(Setting setting, Object value) {
        setting.save(value);
    }

    /** Whether the home page shows every page's rows in one list. Pause doesn't change it. */
    private static boolean settingsAsList() {
        return Settings.SETTINGS_AS_LIST.savedValue();
    }

    /**
     * Every page open in place and fixed open, its row a heading over its rows, or every page
     * folded back under its row. About stays a fold either way: it's links and notes, not settings.
     */
    private void showAsList(boolean list) {
        if (list) closePage();
        for (java.util.Map.Entry<Section, SettingsMenuPreference> entry : sectionMenus.entrySet()) {
            SettingsMenuPreference menu = entry.getValue();
            if (list) {
                expandSection(entry.getKey());
                menu.setExpandable(false);
            } else {
                // Each page opens on its own again, with nothing left open under its row.
                menu.setExpandable(true);
                menu.setExpanded(false);
            }
            menu.setSelectable(!list);
        }
    }

    /** The row under the search: switches the view, saves it, and says what the next tap gives. */
    private void toggleListView() {
        boolean list = !settingsAsList();
        Settings.SETTINGS_AS_LIST.save(list);
        closeSearch();
        showAsList(list);
        if (list) {
            updateUIToSettingValues();
            refreshRestartPending();
        }
        if (viewToggle != null) viewToggle.refresh();
        PreferenceScreen screen = getPreferenceScreen();
        if (gridToggle != null && screen != null) {
            if (list) screen.removePreference(gridToggle);
            else if (screen.findPreference(SettingsViewTogglePreference.GRID_KEY) == null) screen.addPreference(gridToggle);
            gridToggle.refresh();
        }
        if (styledAdapter != null) styledAdapter.setShown(this::shownOnPage);
    }

    /** Whether the main page shows the categories as tiles now: picked, and not the list view. */
    private boolean gridShown() {
        return SettingsViewTogglePreference.grid();
    }

    /** The grid switch: the categories as tiles, or as rows on cards again. Saved for next time. */
    private void toggleGrid() {
        Settings.SETTINGS_CATEGORY_GRID.save(!Settings.SETTINGS_CATEGORY_GRID.savedValue());
        if (gridToggle != null) gridToggle.refresh();
        if (categoryGrid != null) categoryGrid.refresh();
        if (styledAdapter != null) styledAdapter.setShown(this::shownOnPage);
    }

    /** The categories the grid shows, in the groups' order: every one with a page. */
    private List<SettingsMenuPreference> gridTiles() {
        List<SettingsMenuPreference> tiles = new ArrayList<>();
        for (Group group : Group.values()) {
            for (Section section : group.sections) {
                SettingsMenuPreference menu = sectionMenus.get(section);
                if (menu != null) tiles.add(menu);
            }
        }
        return tiles;
    }

    /** Report a problem, after the groups: a GitHub bug report with the facts filled in. */
    private Preference addReportProblem(PreferenceScreen screen) {
        SettingsMenuPreference row = new SettingsMenuPreference(getActivity(), "Report a problem",
                "Opens a GitHub report with your versions and settings filled in. Add what happened.",
                SettingsMenuPreference.Icon.REPORT, preference -> {
                    reportProblem();
                    return true;
                });
        row.setKey(REPORT_PROBLEM_KEY);
        row.setCompact(true);
        row.setTileColor(CategoryTiles.ORANGE);
        screen.addPreference(row);
        return row;
    }

    /** Export settings and Import settings: the backup page's file actions, a tap from the main page. */
    private void addExportImport(PreferenceScreen screen) {
        Context context = getActivity();
        // What each does goes behind its "?", the way Report a problem's does.
        SettingsMenuPreference export = new SettingsMenuPreference(context, "Export settings",
                "Save your HushPine switches and list choices to a file, with your Feature Gate Lab rules. "
                        + "They cover all the accounts in this PineDrama app.",
                SettingsMenuPreference.Icon.BACKUP, preference -> {
                    if (!SettingsBackupPreference.start(this, true)) openSection(Section.BACKUP);
                    return true;
                });
        export.setKey(EXPORT_KEY);
        export.setCompact(true);
        export.setTileColor(CategoryTiles.GREEN);
        export.setOrder(30_020);
        screen.addPreference(export);
        exportRow = export;
        SettingsMenuPreference restore = new SettingsMenuPreference(context, "Import settings",
                "Choose a settings file. Its settings apply to all the accounts in this PineDrama app, "
                        + "and your current ones are kept for Undo.",
                SettingsMenuPreference.Icon.DOWNLOADS, preference -> {
                    if (!SettingsBackupPreference.start(this, false)) openSection(Section.BACKUP);
                    return true;
                });
        restore.setKey(IMPORT_KEY);
        restore.setCompact(true);
        restore.setTileColor(CategoryTiles.GREEN);
        restore.setOrder(30_021);
        screen.addPreference(restore);
    }

    /**
     * If your account gets suspended: a red card of its own that opens where it stands, with
     * PineDrama's appeal step and a link to TikTok's help page for banned accounts, since TikTok
     * makes PineDrama and its in-app help goes there.
     */
    private Preference addSuspended(PreferenceScreen screen) {
        Context context = getActivity();
        SettingsMenuPreference row = new SettingsMenuPreference(context, "If your account gets suspended",
                "", SettingsMenuPreference.Icon.BLOCKED, null);
        row.setOnPreferenceClickListener(preference -> {
            row.setExpanded(!row.isExpanded());
            return true;
        });
        row.setKey(SUSPENDED_KEY);
        row.setCompact(true);
        row.setExpandable(true);
        row.setTileColor(CategoryTiles.RED);
        screen.addPreference(row);
        Preference steps = new Preference(context);
        steps.setKey("hushpine_suspended_steps");
        steps.setPersistent(false);
        steps.setSelectable(false);
        steps.setTitle(L10n.t(context, "What to do"));
        steps.setSummary(L10n.t(context, "Open the ban notice in PineDrama and tap Appeal if it offers one. TikTok makes PineDrama, and its help page below explains how a review works. Pause HushPine while you wait."));
        // An icon like every row in a category, so the two line up (HushGram's first step wears PHONE).
        mark(steps, SettingsIcons.PHONE);
        steps.setOrder(0);
        row.addPreference(steps);
        Preference help = new Preference(context);
        help.setKey("hushpine_suspended_help");
        help.setPersistent(false);
        help.setTitle(L10n.t(context, "TikTok's help page for banned accounts"));
        help.setSummary("support.tiktok.com");
        mark(help, SettingsIcons.LINKS);
        help.setOrder(1);
        help.setOnPreferenceClickListener(preference -> {
            openWebPage(getActivity(), SUSPENDED_HELP_URL);
            return true;
        });
        row.addPreference(help);
        return row;
    }

    /** The last row of the home page: the Ko-fi page, under its title alone. */
    private Preference addSupport(PreferenceScreen screen) {
        SettingsMenuPreference row = new SettingsMenuPreference(getActivity(), "Support",
                "", SettingsMenuPreference.Icon.SUPPORT, preference -> {
                    openWebPage(getActivity(), SUPPORT_URL);
                    return true;
                });
        row.setKey(SUPPORT_KEY);
        row.setCompact(true);
        row.setTileColor(CategoryTiles.PINK);
        screen.addPreference(row);
        return row;
    }

    private void reportProblem() {
        Activity activity = getActivity();
        if (activity == null) return;
        ProblemReport.Facts facts = ProblemReport.collect(activity, switchesOnInEnglish(activity));
        openInBrowser(activity, ProblemReport.url(facts));
    }

    static Intent webPageIntent(String url) { return SettingsWebLinks.webPageIntent(url); }
    static void openWebPage(Context context, String url) { SettingsWebLinks.openWebPage(context, url); }
    static Intent anyWebPageIntent() { return SettingsWebLinks.anyWebPageIntent(); }
    static Intent browserPageIntent(Context context, String url) { return SettingsWebLinks.browserPageIntent(context, url); }
    static String browserPackage(Context context) { return SettingsWebLinks.browserPackage(context); }
    static void openInBrowser(Context context, String url) { SettingsWebLinks.openInBrowser(context, url); }

    /**
     * The title of every switch that's on, page by page, for a problem report. Read in English,
     * which is what the tracker is written in, whatever language the phone shows.
     */
    private List<String> switchesOnInEnglish(Context context) {
        Context english = context;
        try {
            android.content.res.Configuration configuration =
                    new android.content.res.Configuration(context.getResources().getConfiguration());
            configuration.setLocale(java.util.Locale.ENGLISH);
            english = context.createConfigurationContext(configuration);
        } catch (RuntimeException unavailable) {
            // The phone's own language then: a report in German still says which switches are on.
        }
        List<String> titles = new ArrayList<>();
        java.util.Set<String> seen = new java.util.HashSet<>();
        PreferenceScreen scratch = getPreferenceManager().createPreferenceScreen(context);
        for (Section section : Section.values()) {
            try {
                PreferenceCategory category = createCategory(english, scratch, section);
                if (category == null) continue;
                collectSwitchesOn(category, titles, seen);
                scratch.removePreference(category);
            } catch (RuntimeException unreadable) {
                app.morphe.extension.shared.Logger.printException(
                        () -> "Couldn't read the switches on " + section + " for the report", unreadable);
            }
        }
        return titles;
    }

    private static void collectSwitchesOn(PreferenceGroup group, List<String> titles,
            java.util.Set<String> seen) {
        for (int index = 0; index < group.getPreferenceCount(); index++) {
            Preference preference = group.getPreference(index);
            if (preference instanceof PreferenceGroup) {
                collectSwitchesOn((PreferenceGroup) preference, titles, seen);
                continue;
            }
            if (!(preference instanceof android.preference.SwitchPreference) || !preference.hasKey()) continue;
            Setting<?> setting = Setting.getSettingFromPath(preference.getKey());
            if (setting instanceof app.morphe.extension.shared.settings.BooleanSetting
                    && Boolean.TRUE.equals(setting.savedValue()) && seen.add(setting.key)) {
                titles.add(String.valueOf(preference.getTitle()));
            }
        }
    }

    private Preference addAbout(PreferenceScreen screen) {
        SettingsMenuPreference row = new SettingsMenuPreference(getActivity(), Hub.ABOUT.title,
                "", SettingsMenuPreference.Icon.ABOUT, preference -> {
                    boolean wasExpanded = aboutMenu.isExpanded();
                    closeSearch();
                    if (wasExpanded) aboutMenu.setExpanded(false);
                    else expandAbout();
                    return true;
                });
        row.setKey("hub_" + Hub.ABOUT.name().toLowerCase(java.util.Locale.ROOT));
        row.setCompact(true);
        row.setExpandable(true);
        row.setTileColor(CategoryTiles.INDIGO);
        aboutMenu = row;
        screen.addPreference(row);
        return row;
    }

    private void createAboutMenu(Context context, PreferenceGroup screen) {
        screen.addPreference(new BuildDetailsPreference(context));
        addReleaseNotes(context, screen);
        screen.addPreference(new MorphePineDramaAboutPreference(context));
        screen.addPreference(new LicensesPreference(context));
        screen.addPreference(RiskNoticePreference.againRow(context));
    }

    private Preference addFeatureGateLab(PreferenceScreen screen) {
        SettingsMenuPreference lab = new SettingsMenuPreference(getActivity(), "Feature Gate Lab",
                "Advanced. Find and force the hidden switches PineDrama uses to test features.",
                SettingsMenuPreference.Icon.LAB, preference -> {
                    FeatureGateLabFragment.open(getActivity());
                    return true;
                });
        lab.setKey(FEATURE_GATE_LAB_KEY);
        lab.setCompact(true);
        lab.setTileColor(CategoryTiles.TEAL);
        screen.addPreference(lab);
        return lab;
    }

    private void addReleaseNotes(Context context, PreferenceGroup screen) {
        String releaseVersion = releaseVersion();
        if (!ReleaseNotes.pending(context, releaseVersion)) return;
        SettingsMenuPreference notes = new SettingsMenuPreference(context, "What's new",
                L10n.f(context, "Changes in HushPine %1$s", ReleaseNotes.rowVersion(context, releaseVersion)),
                SettingsMenuPreference.Icon.NEWS, preference -> {
                    ReleaseNotes.show(context, releaseVersion, () -> screen.removePreference(preference));
                    return true;
                });
        notes.setKey(ReleaseNotes.KEY);
        // A row in About's card like the others there, not the old tile.
        notes.setCompact(true);
        screen.addPreference(notes);
    }

    /**
     * Pause HushPine. It takes the screen-time budget off with everything else, so a locked
     * day refuses it the same way it refuses every budget setting, and so does Wait a day to
     * loosen the budget, the way it refuses Start today over: paused from the next start, the
     * budget would be gone without waiting for anything.
     */
    private TogglePreference pauseRow(Context context) {
        TogglePreference pause = new TogglePreference(context, "Pause HushPine", PAUSE_SUMMARY,
                BaseSettings.PAUSED);
        mark(pause, SettingsIcons.PAUSE);
        pause.setOnPreferenceChangeListener((preference, value) -> {
            if (!Boolean.TRUE.equals(value)) return true;
            if (SessionBudget.lockedToday()) {
                SettingsActionBanner.showNotice(context, L10n.f(context,
                        "Today's budget is locked. This can be changed again at %1$s.",
                        SessionLockOverlay.resetTimeLabel()));
                return false;
            }
            if (Settings.SESSION_BUDGET_WAIT_TO_LOOSEN.savedValue()) {
                SettingsActionBanner.showNotice(context, L10n.t(context,
                        "Wait a day to loosen the budget is on, so HushPine stays on"));
                return false;
            }
            return true;
        });
        return pause;
    }

    /** The paused status card's action: safe mode, the switch and the marker file all go. */
    private void turnHushPineBackOn() {
        Context context = getActivity();
        if (context == null) return;
        boolean pausedBefore = BaseSettings.PAUSED.savedValue();
        boolean safeModeBefore = BaseSettings.SAFE_MODE.savedValue();
        // What this process runs with goes on record before the save. The store's listener
        // reaches this page as soon as the save lands and reads the value "before" the change
        // from the setting, which by then already holds the new one, so it would record the
        // switch as never having changed and the restart it owes would go unsaid.
        noteRestartPending(BaseSettings.PAUSED, pausedBefore);
        noteRestartPending(BaseSettings.SAFE_MODE, safeModeBefore);
        boolean markerGone = HushPinePause.turnBackOn(context);
        Preference row = findPreference(BaseSettings.PAUSED.key);
        if (row instanceof TogglePreference) ((TogglePreference) row).setChecked(false);
        noteRestartPending(BaseSettings.PAUSED, pausedBefore);
        noteRestartPending(BaseSettings.SAFE_MODE, safeModeBefore);
        if (markerGone && HushPinePause.reason() == HushPinePause.Reason.MARKER_FILE) {
            // The file is no setting, but the start it paused owes a restart all the same.
            AbstractPreferenceFragment.restartPending.add(HushPinePause.MARKER_FILE_NAME);
            refreshRestartPending();
        }
        refreshStatusCard();
        if (markerGone) {
            SettingsActionBanner.showRestart(context,
                    L10n.t(context, "HushPine turns back on when PineDrama restarts."));
        } else {
            SettingsActionBanner.showNotice(context, L10n.t(context,
                    "The file hushpine-safe-mode couldn't be removed. Delete it from PineDrama's folder under Android/data to turn HushPine back on."));
        }
    }

    /** The status card says again whether the next start still runs paused. */
    private void refreshStatusCard() {
        Preference status = findPreference(SettingsStatusPreference.KEY);
        if (status instanceof SettingsStatusPreference) ((SettingsStatusPreference) status).refresh();
    }

    /** A category's row on the main page: its tile and name, opening its page. */
    private SettingsMenuPreference addMenu(PreferenceScreen screen, Section section) {
        String description = L10n.t(getActivity(), section == Section.SCREEN_TIME
                ? "Budgets and reminders" : section.description);
        if (description.endsWith(".")) {
            description = description.substring(0, description.length() - 1);
        }
        SettingsMenuPreference row = new SettingsMenuPreference(
                getActivity(),
                section.title,
                description,
                section.icon,
                preference -> {
                    closeSearch();
                    openPage(section);
                    updateUIToSettingValues();
                    refreshRestartPending();
                    return true;
                }
        );
        row.setKey(sectionKey(section));
        row.setCompact(true);
        row.setExpandable(true);
        row.setOpensPage(true);
        row.setTileColor(section.tile());
        sectionMenus.put(section, row);
        screen.addPreference(row);
        return row;
    }

    private static String sectionKey(Section section) {
        return "section_" + section.name().toLowerCase(java.util.Locale.ROOT);
    }

    /**
     * Every row the settings show, with the section row it sits under, for the dots on new
     * settings (#349). A checklist row's boxes are settings of their own, each on that row.
     */
    private List<NewSettingDots.Row> newSettingRows() {
        List<NewSettingDots.Row> rows = new ArrayList<>();
        for (SettingsSearchController.SearchResult result : buildSearchIndex(getActivity(), FeatureGateLabRuntime.isInstalled())) {
            rows.add(new NewSettingDots.Row(
                    result.section == null ? null : sectionKey(result.section),
                    result.key,
                    result.key));
        }
        return rows;
    }

    private void expandSection(Section section) {
        SettingsMenuPreference menu = sectionMenus.get(section);
        if (menu == null) return;
        if (builtSections.add(section)) {
            PreferenceScreen scratch = getPreferenceManager().createPreferenceScreen(getActivity());
            PreferenceCategory category = section == Section.DIAGNOSTICS && !DebugPreferenceCategory.isAvailable()
                    ? null : createCategory(getActivity(), scratch, section);
            if (category != null) {
                while (category.getPreferenceCount() > 0) {
                    Preference child = category.getPreference(0);
                    category.removePreference(child);
                    child.setOrder(menu.getPreferenceCount());
                    menu.addPreference(child);
                }
                scratch.removePreference(category);
            }
            if (section == Section.BACKUP) {
                menu.addPreference(new SectionHeadingPreference(getActivity(), "Your settings"));
                SettingsBackupPreference.addTo(this, menu);
            }
        }
        // Each time it opens: a row a section adds while it's closed gets its icon too.
        markRows(menu, SettingsIcons.forMenu(section.icon));
        menu.setExpanded(true);
    }

    private void expandAbout() {
        if (aboutMenu == null) return;
        if (aboutMenu.getPreferenceCount() == 0) createAboutMenu(getActivity(), aboutMenu);
        markRows(aboutMenu, SettingsIcons.ABOUT);
        aboutMenu.setExpanded(true);
    }

    private ArrayList<String> expandedGroups() {
        ArrayList<String> result = new ArrayList<>();
        for (Section section : Section.values()) {
            SettingsMenuPreference menu = sectionMenus.get(section);
            if (menu != null && menu.isExpanded()) result.add(section.name());
        }
        if (aboutMenu != null && aboutMenu.isExpanded()) result.add(Hub.ABOUT.name());
        return result;
    }

    private void restoreExpanded(List<String> groups) {
        if (groups == null) return;
        for (String name : groups) {
            if (Hub.ABOUT.name().equals(name)) expandAbout();
            else {
                Section section;
                try { section = Section.valueOf(name); }
                catch (IllegalArgumentException gone) { continue; /* Removed sections stay absent. */ }
                if (settingsAsList()) expandSection(section);
                else openPage(section);
            }
        }
    }

    private void expandOwner(String key) {
        if (BuildDetailsPreference.KEY.equals(key) || ReleaseNotes.KEY.equals(key)
                || MorphePineDramaAboutPreference.KEY.equals(key) || LicensesPreference.KEY.equals(key)) {
            expandAbout();
            return;
        }
        if (findPreference(key) != null) return;
        for (SettingsSearchController.SearchResult result : buildSearchIndex(getActivity(), FeatureGateLabRuntime.isInstalled())) {
            if (key.equals(result.key)) {
                openPage(result.section);
                return;
            }
        }
    }

    void refreshBackupSettings() { updateUIToSettingValues(); }

    /**
     * The settings page in front now, or null. After a rotation or a return from the file picker
     * it is not the page a file read or write started on, and that page is gone.
     */
    static PineDramaPreferenceFragment active() {
        PineDramaPreferenceFragment current = activeFragment;
        return current != null && current.isAdded() ? current : null;
    }

    /**
     * Where a file read or write reports its outcome: the page open now, else the window it
     * started in, else the fallback, which the banner turns into a toast.
     */
    static Context reportWindow(java.lang.ref.WeakReference<Activity> started, Context fallback) {
        PineDramaPreferenceFragment open = active();
        Activity activity = open != null ? open.getActivity() : null;
        if (activity == null) activity = started.get();
        return activity != null ? activity : fallback;
    }

    /** Reconciles a preset's batch write with the controls and restart debt on this screen. */
    static void onSettingsBatchChanged(java.util.Map<Setting<?>, Object> previousValues) {
        app.morphe.extension.pinedrama.feed.FeedTextSize.onSettingChanged();
        app.morphe.extension.pinedrama.comment.CommenterDetails.onSettingChanged();
        PineDramaPreferenceFragment current = activeFragment;
        if (current == null || !current.isAdded()) return;
        for (java.util.Map.Entry<Setting<?>, Object> entry : previousValues.entrySet()) {
            Setting<?> setting = entry.getKey();
            if (setting.rebootApp && !java.util.Objects.equals(entry.getValue(), setting.savedValue())) {
                current.noteRestartPending(setting, entry.getValue());
            }
        }
        current.updateUIToSettingValues();
        current.refreshRestartPending();
    }

    private void openSearch() {
        if (searchScreen != null) return;
        createSearchMenu(getActivity(), getPreferenceScreen());
        View view = getView();
        ListView list = view == null ? null : view.findViewById(android.R.id.list);
        if (list != null) list.post(() -> scrollToPreference(list, "action_search_settings", false));
    }

    private boolean closeSearch() {
        if (searchScreen == null) return false;
        hideKeyboard();
        removeSearchRows();
        searchScreen.removePreference(searchInput);
        searchScreen.addPreference(searchEntry);
        if (viewToggle != null) searchScreen.addPreference(viewToggle);
        if (gridToggle != null && !settingsAsList()) searchScreen.addPreference(gridToggle);
        searchScreen = null;
        updateSearchLongClicks();
        searchInput = null;
        searchIndex = null;
        shownSearch = "";
        restoreExpanded(searchExpanded);
        searchExpanded = null;
        if (settingsAsList()) showAsList(true);
        updateUIToSettingValues();
        refreshRestartPending();
        showTitle();
        return true;
    }

    private void openSection(Section section) { openSection(section, null); }

    /** A row found by a choice it isn't set to opens with that list showing, so the match is visible. */
    private void openChoices(Section section, String key) {
        openSection(section, key);
        View view = getView();
        if (view == null) return;
        view.post(() -> {
            if (!isAdded() || getView() == null) return;
            Preference row = findPreference(key);
            if (row instanceof ChoicePreference) ((ChoicePreference) row).openChoices();
        });
    }

    private void openHub(Hub hub, String targetKey) {
        closeSearch();
        expandAbout();
        revealInline(targetKey == null ? aboutMenu.getKey() : targetKey);
    }

    private void openSection(Section section, String targetKey) {
        closeSearch();
        openPage(section);
        updateUIToSettingValues();
        refreshRestartPending();
        SettingsMenuPreference menu = sectionMenus.get(section);
        revealInline(targetKey == null && menu != null ? menu.getKey() : targetKey);
    }

    private void revealInline(String key) {
        if (key == null) return;
        View view = getView();
        ListView list = view == null ? null : view.findViewById(android.R.id.list);
        if (list == null) return;
        list.post(() -> {
            if (!isAdded() || getView() == null) return;
            scrollToPreference(list, key);
            scrollUntilLaidOut(list, key);
            if (findPreference(key) == null) {
                SettingsActionBanner.showNotice(getActivity(), L10n.t(getActivity(),
                        "This setting isn't available. Search for another setting."));
            }
        });
    }

    /**
     * A ListView scroll waits for the next layout, and a data change or a resize before then
     * (the rows of the opened page arriving, the keyboard closing) makes the list keep the rows
     * it was showing instead. A row deep in Feed screen opened at the page's top that way. Scroll
     * again after each layout until the row has been laid out on screen; later changes keep it.
     */
    private void scrollUntilLaidOut(ListView list, String key) {
        SettingsRowHighlighter.scrollUntilLaidOut(list, key, () -> rowTop(list, key, true));
    }

    /** Search consumes Back; expanded categories never create a navigation history. */
    public boolean closeInlineSearch() { return closeSearch() || closePage(); }

    private void navigateBack() {
        if (!closeSearch() && !closePage()) closeSettings();
    }

    private void hideKeyboard() {
        View view = getView();
        if (view == null) return;
        InputMethodManager manager = (InputMethodManager) view.getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
        if (manager != null) manager.hideSoftInputFromWindow(view.getWindowToken(), 0);
    }

    private void closeSettings() {
        Activity activity = getActivity();
        if (activity != null) {
            activity.finish();
        }
    }

    /** Redraws the Screen time rows as this screen comes to the front and once a minute after. */
    private final android.os.Handler budgetTicks = new android.os.Handler(android.os.Looper.getMainLooper());
    private final Runnable budgetTick = new Runnable() {
        @Override public void run() {
            app.morphe.extension.pinedrama.settings.preference.categories.ScreenTimePreferenceCategory.redrawOpenPages();
            budgetTicks.postDelayed(this, 60_000L);
        }
    };

    @Override
    public void onResume() {
        super.onResume();
        activeFragment = this;
        refreshStatusCard();
        // Back from a section onto the master menu: whatever was changed there is owed here.
        refreshRestartPending();
        // Back from a result's page onto the search: the index copied each row's summary when it
        // was built, so a list, number or text setting changed there still read its old value
        // (Caption background said Dark after it was set to TikTok default, S25 2026-10-18).
        if (searchIndexStale && searchScreen != null) {
            searchIndexStale = false;
            searchIndex = searchableRows(getActivity());
            updateSearchResults(searchInput == null ? "" : searchInput.getQuery());
        }
        // A phone asleep over the day's start pauses this screen, so coming back is when the
        // Screen time rows are most likely to be out of date.
        budgetTicks.removeCallbacks(budgetTick);
        budgetTick.run();
    }

    @Override
    public void onPause() {
        budgetTicks.removeCallbacks(budgetTick);
        // The new rows the person has had on screen are no longer new next time.
        NewSettingDots.commit();
        app.morphe.extension.pinedrama.feed.GridSort.settingsClosed();
        super.onPause();
    }

    @Override
    public void onDestroy() {
        budgetTicks.removeCallbacks(budgetTick);
        if (activeFragment == this) {
            activeFragment = null;
            // The pending key deliberately survives: the picker destroys this fragment while it
            // is open, and clearing it here dropped the folder the reader had just chosen.
        }
        super.onDestroy();
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (SettingsBackupPreference.onResult(this, requestCode, resultCode, data)) return;
        if (ImportedFontPreference.onResult(this, requestCode, resultCode, data)) return;
        if (requestCode != REQUEST_DOWNLOAD_PATH_FOLDER) {
            return;
        }

        String pendingKey = pendingDownloadPathKey;
        pendingDownloadPathKey = null;
        if (resultCode != Activity.RESULT_OK || data == null || data.getData() == null) {
            return;
        }

        Preference found = pendingKey == null ? null : findPreference(pendingKey);
        if (!(found instanceof DownloadPathPreference)) {
            app.morphe.extension.shared.Utils.showToastLong(
                    L10n.t("Couldn't tell which folder to update. Choose it again."));
            return;
        }
        DownloadPathPreference preference = (DownloadPathPreference) found;

        String relativePath = getRelativePrimaryStoragePath(data.getData());
        if (relativePath == null) {
            preference.applyPickedPath(null);
            return;
        }

        preference.applyPickedPath(relativePath);
    }

    private static String getRelativePrimaryStoragePath(Uri uri) {
        try {
            String treeDocumentId = DocumentsContract.getTreeDocumentId(uri);
            if (treeDocumentId == null) {
                return null;
            }

            String prefix = "primary:";
            if (!treeDocumentId.startsWith(prefix)) {
                return null;
            }

            return treeDocumentId.substring(prefix.length());
        } catch (Exception ignored) {
            return null;
        }
    }
}
