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
import android.graphics.Typeface;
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
import android.widget.ListView;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.hushpinterest.extension.pinterest.settings.SettingsRows.Row;
import app.hushpinterest.extension.shared.L10n;
import app.hushpinterest.extension.shared.Logger;
import app.hushpinterest.extension.shared.Utils;
import app.hushpinterest.extension.shared.settings.AppLanguage;
import app.hushpinterest.extension.shared.settings.BaseSettings;
import app.hushpinterest.extension.shared.settings.BooleanSetting;
import app.hushpinterest.extension.shared.settings.HushPinterestPause;
import app.hushpinterest.extension.shared.settings.Setting;
import app.hushpinterest.extension.shared.settings.StringSetting;
import app.hushpinterest.extension.shared.settings.preference.AbstractPreferenceFragment;
import app.hushpinterest.extension.shared.settings.preference.LogBufferManager;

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
    /** About your account under About, which opens the whole note. It stores nothing. */
    static final String ABOUT_ACCOUNT = "action_about_your_account";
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
    /**
     * Pinterest's help page for a turned off account, which the main page's "If your account gets
     * suspended" opens. ExtensionHostsTest reads the link.
     */
    static final String SUSPENDED_HELP_URL = "https://help.pinterest.com/en/article/account-suspension";
    static final String SUSPENDED_HELP_ADDRESS = SUSPENDED_HELP_URL.substring(SUSPENDED_HELP_URL.indexOf("://") + 3);

    /** Export and Import, which the main page shows in its own card at the bottom. */
    private final List<Preference> backupRows = new ArrayList<>();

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
            SettingsDialog host = (SettingsDialog) getParentFragment();
            Bundle spot = savedInstanceState != null ? null : host.spot();
            navigation = new SettingsNavigation(this, host, spot != null ? spot : savedInstanceState);
            // A page Android puts back opens its own list again. This one is put back by Back on a pin.
            if (spot != null) HistoryReturn.openList(this, spot);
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
            // Pinterest's style for lists reads left to right in every language, so the rows did too.
            list.setLayoutDirection(View.LAYOUT_DIRECTION_INHERIT);
            // Set here rather than in initialize(), so a page whose initialize() failed, the
            // recovery page, is drawn on the same black.
            list.setBackgroundColor(ScreenColors.DEFAULT.background);
            // The header over the list slides up under the bar as the rows scroll.
            if (getParentFragment() instanceof SettingsDialog) ((SettingsDialog) getParentFragment()).followList(list);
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
                && !FontFilePreference.onResult(this, requestCode, resultCode, data)
                && !BackupFile.onResult(this, requestCode, resultCode, data)) {
            SettingsBackupPreference.onResult(this, requestCode, resultCode, data);
        }
    }

    /**
     * Shows what the switches are saved as, after an import wrote them. The list choice rows read
     * theirs when they're drawn; Put the arrows back holds a summary, so it's set again here.
     */
    void refreshSwitches() {
        updateUIToSettingValues();
        Preference arrows = findPreference("action_put_arrows_back");
        if (arrows != null) arrows.setSummary(InterfacePage.putArrowsBackSummary());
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

        FeedPage.add(this, screen, context, build);
        PrivacyPage.add(this, screen, context, build);
        PinActionsPage.add(this, screen, context, build);
        InterfacePage.add(this, screen, context, build);
        LinksPage.add(this, screen, context, build);
        UpdatesPage.add(this, screen, context, build);
        PausePage.add(this, screen, context, build);
        AboutPage.add(this, screen, context, build);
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
    Preference checkNowRow(Context context) {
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
    Preference pinterestAiSetting(Context context) {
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
    Preference releaseLink(Context context, String key, String title, String summary, String url) {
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
    Preference supportedLinksRow(Context context) {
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
    Preference notificationSettingsRow(Context context) {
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
     * HushPinterest's own language: Pinterest's, or one of its own whatever Pinterest is in. It's the
     * extension's own state, so it works while paused and stays out of settings files. The row's
     * line names the choice in force.
     */
    Preference languageRow(Context context) {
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

    private static String languageName(AppLanguage language) {
        return language == AppLanguage.DEFAULT ? L10n.t("Same as Pinterest") : L10n.nameOf(language);
    }

    /** Pinterest's language, then each one there's text in, the one in force marked. A tap applies it and closes the list. */
    void showLanguages() {
        Context context = getContext();
        if (context == null) return;
        List<AppLanguage> choices = new ArrayList<>();
        choices.add(AppLanguage.DEFAULT);
        choices.addAll(L10n.languages());
        CharSequence[] names = new CharSequence[choices.size()];
        for (int i = 0; i < names.length; i++) names[i] = languageName(choices.get(i));
        show(new AlertDialog.Builder(themed(context))
                .setTitle(L10n.t("HushPinterest language"))
                .setSingleChoiceItems(names, choices.indexOf(BaseSettings.HUSH_LANGUAGE.savedValue()),
                        (shown, which) -> {
                            shown.dismiss();
                            chooseLanguage(choices.get(which));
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

    /** Opens Pinterest's help page on a turned off account, or says no app here can. */
    static void openSuspendedHelp(Context context) {
        try {
            context.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(SUSPENDED_HELP_URL))
                    .addCategory(Intent.CATEGORY_BROWSABLE)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (ActivityNotFoundException | SecurityException missing) {
            // No browser, or none switched on. Uncaught, Android's exception closed Pinterest.
            Logger.printInfo(() -> "No app opened the help page");
            Utils.showToastLong(L10n.f("No app can open %1$s.",
                    L10n.isolate(SUSPENDED_HELP_ADDRESS)));
        }
    }

    /** Export settings and Import settings, in that order. */
    List<Preference> backupRows() {
        return backupRows;
    }

    /**
     * A row that picks one of a few values, which Reset to defaults puts back. Typed colors and
     * words, picked files and folders, and the seen pins limit (a smaller one forgets pins) aren't
     * picks and stay as they are.
     */
    interface Pick {
        /** The setting the row saves its pick in. */
        StringSetting picks();

        /** Saves [value] and redraws the row, as a tap on it in the list would. */
        void choose(String value);
    }

    /**
     * Whether Reset to defaults puts [row] back: a {@link Pick}, or a switch for a feature, not
     * Pause, Debug logging or Keep a backup file, which stay as they are.
     */
    boolean resettable(Preference row) {
        if (row instanceof Pick) return true;
        if (!(row instanceof TwoStatePreference) || !row.hasKey()) return false;
        Setting<?> setting = Setting.getSettingFromPath(row.getKey());
        if (!(setting instanceof BooleanSetting)) return false;
        return setting != BaseSettings.PAUSED && setting != BaseSettings.DEBUG && setting != Settings.KEEP_BACKUP;
    }

    /** What a resettable [row] holds now: its switch, or its pick. */
    Object valueOf(Preference row) {
        if (row instanceof Pick) return ((Pick) row).picks().get();
        return row instanceof TwoStatePreference && ((TwoStatePreference) row).isChecked();
    }

    /** What a resettable [row] started with. */
    Object defaultOf(Preference row) {
        if (row instanceof Pick) return ((Pick) row).picks().defaultValue;
        Setting<?> setting = row.hasKey() ? Setting.getSettingFromPath(row.getKey()) : null;
        return setting instanceof BooleanSetting && ((BooleanSetting) setting).defaultValue;
    }

    /** Whether a resettable [row] is where it started. */
    boolean atDefault(Preference row) {
        return Objects.equals(valueOf(row), defaultOf(row));
    }

    /**
     * Puts [value] in a resettable [row] the way a tap would: a switch through its row, so it's
     * saved and a restart noted where one's needed, a pick through its own choose.
     */
    void putBack(Preference row, Object value) {
        if (row instanceof Pick) {
            if (value instanceof String) ((Pick) row).choose((String) value);
        } else if (row instanceof TwoStatePreference) {
            ((TwoStatePreference) row).setChecked(Boolean.TRUE.equals(value));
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

    /**
     * Every saved change, an import, its Undo and a change from another open page end here for each
     * row, so Hide comment previews follows Hide comments however that switch changed.
     */
    @Override
    protected void updatePreferenceAvailability(@NonNull Preference pref, @NonNull Setting<?> setting) {
        super.updatePreferenceAvailability(pref, setting);
        if (setting == Settings.HIDE_COMMENT_PREVIEWS) {
            pref.setSummary(InterfacePage.commentPreviewsSummary(Settings.HIDE_COMMENTS.savedValue()));
        }
    }

    /**
     * The whole note the main page's About your account card puts in one line, here for good,
     * whether or not Got it was tapped.
     */
    void showAccountNote(Context context) {
        show(new AlertDialog.Builder(context)
                .setTitle(L10n.t("About your account"))
                .setMessage(SettingsDialog.riskText())
                .setPositiveButton(L10n.t("Close"), null));
    }

    /**
     * The notice itself stays in English, as the licence texts it carries are: a translation of
     * the GPL is not the licence.
     */
    void showNotice(Context context) {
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
