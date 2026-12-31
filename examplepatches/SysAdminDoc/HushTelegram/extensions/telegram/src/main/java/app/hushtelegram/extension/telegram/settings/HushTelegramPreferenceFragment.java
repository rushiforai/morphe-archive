/*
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
package app.hushtelegram.extension.telegram.settings;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.preference.Preference;
import android.preference.PreferenceCategory;
import android.preference.PreferenceGroup;
import android.preference.PreferenceScreen;
import android.preference.SwitchPreference;
import android.preference.TwoStatePreference;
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
import android.view.ViewGroup;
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

import java.lang.ref.WeakReference;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.function.IntSupplier;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.Logger;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.settings.BaseSettings;
import app.hushtelegram.extension.shared.settings.BooleanSetting;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.IntegerSetting;
import app.hushtelegram.extension.shared.settings.Setting;
import app.hushtelegram.extension.shared.settings.StringSetting;
import app.hushtelegram.extension.shared.settings.preference.AbstractPreferenceFragment;
import app.hushtelegram.extension.shared.settings.preference.ClearLogBufferPreference;
import app.hushtelegram.extension.shared.settings.preference.ExportDiagnosticReportPreference;
import app.hushtelegram.extension.shared.settings.preference.ImmediateAction;
import app.hushtelegram.extension.shared.settings.preference.LogBufferManager;
import app.hushtelegram.extension.telegram.misc.AppPasscode;
import app.hushtelegram.extension.telegram.misc.AccountGuard;
import app.hushtelegram.extension.telegram.misc.Accounts;
import app.hushtelegram.extension.telegram.misc.AutoForwarding;
import app.hushtelegram.extension.telegram.misc.CallRecorder;
import app.hushtelegram.extension.telegram.misc.CallVoice;
import app.hushtelegram.extension.telegram.misc.ChatListAvatar;
import app.hushtelegram.extension.telegram.misc.ChatListBanner;
import app.hushtelegram.extension.telegram.misc.AdminFolder;
import app.hushtelegram.extension.telegram.misc.ChatTypeFolders;
import app.hushtelegram.extension.telegram.misc.ClearUrls;
import app.hushtelegram.extension.telegram.misc.CustomFont;
import app.hushtelegram.extension.telegram.misc.DataSaverDownloads;
import app.hushtelegram.extension.telegram.misc.DecoyAccounts;
import app.hushtelegram.extension.telegram.misc.DeleteAccount;
import app.hushtelegram.extension.telegram.misc.DuressWipe;
import app.hushtelegram.extension.telegram.misc.DynamicColors;
import app.hushtelegram.extension.telegram.misc.DoNotDisturb;
import app.hushtelegram.extension.telegram.misc.FirebasePush;
import app.hushtelegram.extension.telegram.misc.FolderIcons;
import app.hushtelegram.extension.telegram.misc.FreeProxies;
import app.hushtelegram.extension.telegram.misc.GalleryFolder;
import app.hushtelegram.extension.telegram.misc.HiddenAccounts;
import app.hushtelegram.extension.telegram.misc.GhostChats;
import app.hushtelegram.extension.telegram.misc.HiddenChats;
import app.hushtelegram.extension.telegram.misc.HiddenMessages;
import app.hushtelegram.extension.telegram.misc.IgnoredUsers;
import app.hushtelegram.extension.telegram.misc.IpFirst;
import app.hushtelegram.extension.telegram.misc.KeepAlive;
import app.hushtelegram.extension.telegram.misc.KeepDeleted;
import app.hushtelegram.extension.telegram.misc.KeepEdits;
import app.hushtelegram.extension.telegram.misc.LaunchFolder;
import app.hushtelegram.extension.telegram.misc.ListBackground;
import app.hushtelegram.extension.telegram.misc.OutsideTranslate;
import app.hushtelegram.extension.telegram.misc.PickedChats;
import app.hushtelegram.extension.telegram.misc.PickedFilters;
import app.hushtelegram.extension.telegram.misc.ProxyOrder;
import app.hushtelegram.extension.telegram.misc.RecentStickers;
import app.hushtelegram.extension.telegram.misc.CacheLimit;
import app.hushtelegram.extension.telegram.misc.RecordChats;
import app.hushtelegram.extension.telegram.misc.VoiceChanger;
import app.hushtelegram.extension.telegram.misc.ReactionChats;
import app.hushtelegram.extension.telegram.misc.SaveDownloads;
import app.hushtelegram.extension.telegram.misc.SavedPicture;
import app.hushtelegram.extension.telegram.misc.SpecialContacts;
import app.hushtelegram.extension.telegram.misc.SpeedLimit;
import app.hushtelegram.extension.telegram.misc.StickerPanel;
import app.hushtelegram.extension.telegram.misc.StickerSize;
import app.hushtelegram.extension.telegram.misc.StorageFolder;
import app.hushtelegram.extension.telegram.misc.SystemFont;
import app.hushtelegram.extension.telegram.misc.BottomFolderTabs;
import app.hushtelegram.extension.telegram.misc.TabFit;
import app.hushtelegram.extension.telegram.misc.UltraLite;
import app.hushtelegram.extension.telegram.misc.UnifiedPush;
import app.hushtelegram.extension.telegram.misc.V2RayProxies;
import app.hushtelegram.extension.telegram.misc.VideoSeek;
import app.hushtelegram.extension.telegram.misc.VpnProxy;

/**
 * The preference list, built in code rather than from an XML resource so the bundle adds no
 * resources to Telegram. A switch appears only when its patch is in this build
 * ({@link PatchFamily}), but for the settings entry's own ({@link PatchFamily#ENTRY_SWITCHES}),
 * which every build has; a patch that works entirely at patch time gets a line saying so, and what
 * Pause can't reach is listed under the Pause switch. Switches are keyed by their setting, which is
 * how the shared fragment keeps them in sync with stored values. Every word is read from
 * {@link L10n} in the phone's language; the product names and the address stay as they are.
 */
@SuppressWarnings("deprecation")
public final class HushTelegramPreferenceFragment extends AbstractPreferenceFragment
        implements ReleaseCheck.Listener, FreeProxies.Listener, V2RayProxies.Listener {
    /** The repository as a link, and as a person reads it. ExtensionHostsTest reads the link. */
    static final String SOURCE_URL = "https://github.com/SysAdminDoc/HushTelegram";
    static final String SOURCE_ADDRESS = SOURCE_URL.substring(SOURCE_URL.indexOf("://") + 3);
    /** Where Support HushTelegram goes: the maintainer's Ko-fi page. */
    static final String SUPPORT_URL = "https://ko-fi.com/X8K126YVER";
    static final String SUPPORT_ADDRESS = SUPPORT_URL.substring(SUPPORT_URL.indexOf("://") + 3);
    /** The key of Support HushTelegram, the settings home page's last row. It stores nothing. */
    static final String SUPPORT = "action_support_hushtelegram";
    /** About your account under About, which opens the whole warning. It stores nothing. */
    static final String ABOUT_ACCOUNT = "action_about_your_account";
    /** Telegram's own page on limited and banned accounts, which If your account gets suspended links. */
    static final String SUSPENDED_HELP_URL = "https://telegram.org/faq_spam";
    static final String SUSPENDED_HELP_ADDRESS = SUSPENDED_HELP_URL.substring(SUSPENDED_HELP_URL.indexOf("://") + 3);
    /** The English of the row listing what Pause can't reach, and its key in {@link L10n}. */
    static final String STAYS_WHILE_PAUSED = "Stays in while paused";
    /** The Check now row's key. It stores nothing: no setting has this name. */
    static final String CHECK_NOW = "action_check_for_release";
    static final String FIND_PROXIES_NOW = "action_find_free_proxies";
    /** The Supported links row's key. It stores nothing either. */
    static final String SUPPORTED_LINKS = "action_supported_links";
    /** The Clear kept messages row's key, which stores nothing. */
    static final String CLEAR_KEPT = "action_clear_kept_messages";
    /** The Remove kept messages after row's key. The days are saved under {@link Settings#KEEP_DELETED_DAYS}. */
    static final String KEPT_DAYS_ROW = "action_keep_deleted_days";
    /** The Show hidden messages row's key, which stores nothing. */
    static final String SHOW_HIDDEN = "action_show_hidden_messages";
    /** The Clear edit history row's key, which stores nothing. */
    static final String CLEAR_EDITS = "action_clear_edit_history";
    /** The Replaced media to keep row's key. The size is saved under {@link Settings#KEEP_EDIT_FILES_MB}. */
    static final String EDIT_MEDIA_ROW = "action_keep_edit_media";
    /** The Where to keep edits row's key. The kinds left out are saved under {@link Settings#KEEP_EDIT_KINDS_LEFT_OUT}. */
    static final String EDIT_KINDS_ROW = "action_keep_edit_kinds";
    /** The Remove edit history after row's key. The hours are saved under {@link Settings#KEEP_EDIT_HOURS}. */
    static final String EDIT_HOURS_ROW = "action_keep_edit_hours";
    /** The keys of the three rows that list chats for Keep edit history. The chats are {@link PickedChats}'s. */
    static final String EDITS_KEPT_ROW = "action_edit_chats_kept";
    static final String EDITS_LEFT_OUT_ROW = "action_edit_chats_left_out";
    static final String EDITS_FOREVER_ROW = "action_edit_chats_forever";
    /** Lists the chats Ultra lite mode leaves alone. They're {@link PickedChats#ESSENTIAL}. */
    static final String ESSENTIAL_ROW = "action_essential_chats";
    /** The Sticker size row's key. The size itself is saved under {@link Settings#STICKER_SIZE}. */
    static final String STICKER_SIZE_ROW = "action_sticker_size";
    /** The Sticker panel size row's key. The size itself is saved under {@link Settings#STICKER_PANEL_SIZE}. */
    static final String STICKER_PANEL_ROW = "action_sticker_panel_size";
    /** The Recent stickers to keep row's key. The number itself is saved under {@link Settings#RECENT_STICKERS}. */
    static final String RECENT_STICKERS_ROW = "action_recent_stickers";
    /** The Cache size limit row's key. The size itself is saved under {@link Settings#CACHE_SIZE_LIMIT}. */
    static final String CACHE_SIZE_ROW = "action_cache_size_limit";
    /** The Wi-Fi speed limit row's key. The speed itself is saved under {@link Settings#DOWNLOAD_LIMIT_WIFI}. */
    static final String WIFI_LIMIT_ROW = "action_download_limit_wifi";
    /** The mobile data speed limit row's key. The speed itself is saved under {@link Settings#DOWNLOAD_LIMIT_MOBILE}. */
    static final String MOBILE_LIMIT_ROW = "action_download_limit_mobile";
    /** The Avatar size row's key. The size itself is saved under {@link Settings#CHAT_LIST_AVATAR_SIZE}. */
    static final String AVATAR_SIZE_ROW = "action_chat_list_avatar_size";
    /** The Gallery folder row's key. The choice itself is saved under {@link Settings#GALLERY_FOLDER}. */
    static final String GALLERY_FOLDER_ROW = "action_gallery_folder";
    /** The Where to hide reactions row's key. The kinds of chats left out are saved under {@link Settings#REACTION_CHATS_LEFT_OUT}. */
    static final String REACTION_CHATS_ROW = "action_reaction_chats";
    /** The What to copy row's key. The kinds left out are saved under {@link Settings#SAVE_KINDS_LEFT_OUT}. */
    static final String SAVE_KINDS_ROW = "action_save_kinds";
    /** The Folders to keep in shared storage row's key. The kinds left in Android/data are saved under {@link Settings#STORAGE_KINDS_LEFT_OUT}. */
    static final String STORAGE_KINDS_ROW = "action_storage_kinds";
    /** The Folder to open row's key. The picks are kept by {@link LaunchFolder}, one for each account. */
    static final String LAUNCH_FOLDER_ROW = "action_launch_folder";
    /** The Folder icons row's key. The choice itself is saved under {@link Settings#FOLDER_ICON_PACK}. */
    static final String FOLDER_ICON_ROW = "action_folder_icons";
    static final String HIDDEN_CHATS_ROW = "action_hidden_chats";
    static final String GHOST_CHATS_ROW = "action_ghost_chats";
    /** The Calls to record row's key. The choice itself is saved under {@link Settings#RECORD_CALLS_WHICH}. */
    static final String RECORD_WHICH_ROW = "action_record_calls_which";
    /** The IPv4 or IPv6 row's key. The choice itself is saved under {@link Settings#IP_FIRST}. */
    static final String IP_FIRST_ROW = "action_ip_first";
    /** The Voice changer row's key. The voice itself is saved under {@link Settings#VOICE_CHANGER}. */
    static final String VOICE_CHANGER_ROW = "action_voice_changer";
    /** The Chats to record row's key. The chats are kept by {@link RecordChats}. */
    static final String RECORD_CHATS_ROW = "action_record_chats";
    /** The Keep recordings row's key. The days are saved under {@link Settings#RECORD_CALLS_KEEP_DAYS}. */
    static final String RECORD_KEEP_ROW = "action_record_calls_keep";
    /** The Voice in calls and Pitch in calls rows' keys, saved under {@link Settings#CALL_VOICE} and {@link Settings#CALL_VOICE_PITCH}. */
    static final String CALL_VOICE_ROW = "action_call_voice";
    static final String CALL_PITCH_ROW = "action_call_voice_pitch";
    static final String VIDEO_SEEK_ROW = "action_video_seek";
    /** The Recordings folder row's key. The folder is saved under {@link Settings#RECORD_CALLS_FOLDER}. */
    static final String RECORD_FOLDER_ROW = "action_record_calls_folder";
    /** The folder picker's request, next to the settings file's 7311 and 7312. */
    static final int RECORD_FOLDER_REQUEST = 7313;
    /** The Background picture row's key. The picture is kept by {@link SavedPicture}, its dim under {@link Settings#LIST_BACKGROUND_DIM}. */
    static final String LIST_BACKGROUND_ROW = "action_list_background";
    /** The gallery picker for the picture behind the lists. */
    static final int LIST_BACKGROUND_REQUEST = 7314;
    /** The Chat list banner row's key. The choice is saved under {@link Settings#CHAT_LIST_BANNER}, its picture by {@link SavedPicture}. */
    static final String CHAT_LIST_BANNER_ROW = "action_chat_list_banner";
    /** The gallery picker for the chat list banner's picture. */
    static final int CHAT_LIST_BANNER_REQUEST = 7315;
    /** The Banner opacity row's key. The opacity is saved under {@link Settings#CHAT_LIST_BANNER_OPACITY}. */
    static final String BANNER_OPACITY_ROW = "action_chat_list_banner_opacity";
    /** The Banner picture zoom row's key. The zoom is saved under {@link Settings#CHAT_LIST_BANNER_ZOOM}. */
    static final String BANNER_ZOOM_ROW = "action_chat_list_banner_zoom";
    /** The Font file row's key. The file is kept by {@link CustomFont}, its name under {@link Settings#CUSTOM_FONT}. */
    static final String FONT_FILE_ROW = "action_custom_font";
    /** The Code font row's key. The choice itself is saved under {@link Settings#CODE_FONT}. */
    static final String CODE_FONT_ROW = "action_code_font";
    /** The file picker for the font file. */
    static final int FONT_FILE_REQUEST = 7316;
    /** The ClearURLs rules file row's key (#142). The file is kept by {@link ClearUrls}. */
    static final String CLEARURLS_FILE_ROW = "action_clearurls_file";
    /** The Use the built-in list row's key, which forgets the rules file. */
    static final String CLEARURLS_BUILT_IN_ROW = "action_clearurls_built_in";
    /** The file picker for the ClearURLs rules file. */
    static final int CLEARURLS_FILE_REQUEST = 7317;
    static final String HIDDEN_ACCOUNTS_ROW = "action_hidden_accounts";
    /** The Delete account row's key. Nothing is saved: a tap asks, then sends the deletion. */
    static final String DELETE_ACCOUNT_ROW = "action_delete_account";
    /** The Set duress passcode row's key. The code itself is kept only as a salted hash, by {@link DuressWipe}. */
    static final String DURESS_PASSCODE_ROW = "action_duress_passcode";
    /** The What the duress passcode does row's key. The choice itself is saved under {@link Settings#DURESS_ACTION}. */
    static final String DURESS_ACTION_ROW = "action_duress_action";
    /** The Accounts to keep showing row's key. The picks are saved by {@link DecoyAccounts}. */
    static final String DECOY_ACCOUNTS_ROW = "action_decoy_accounts";
    /** The Forwarding rules row's key. The rules themselves are saved under {@link Settings#AUTO_FORWARDING_RULES}. */
    static final String FORWARDING_RULES_ROW = "action_forwarding_rules";
    /** The Tracked people row's key. The people themselves are kept by {@link SpecialContacts}, one list for each account. */
    static final String SPECIAL_CONTACTS_ROW = "action_special_contacts";
    /** The Ignored users row's key. The people themselves are saved under {@link Settings#IGNORED_USERS}. */
    static final String IGNORED_USERS_ROW = "action_ignored_users";
    /** The Hidden stickers and sources row's key. What it lists is saved under {@link Settings#PICKED_FILTERS}. */
    static final String PICKED_FILTERS_ROW = "action_picked_filters";

    /** Thrown by the next initialize() and then cleared: how a test reaches the recovery page. */
    static volatile RuntimeException failNextInitialization;

    /** The first row, which says whether HushTelegram runs now and whether the next start changes that. */
    @Nullable
    private Preference statusCard;

    /** The row that asks GitHub for the newest release now, and says what the last try found. */
    @Nullable
    private Preference checkNowRow;

    /** The row that looks for free proxies now, and says what the last try found. */
    @Nullable
    private Preference findProxiesRow;

    /** The row that picks the V2Ray-style server, and says what the last test found. */
    @Nullable
    private Preference v2rayServerRow;

    @Nullable
    private Preference localNotificationStatus;

    /** Where a settings file waiting on the person's answer is kept across the page being rebuilt. */
    static final String PENDING_IMPORT_STATE = "hushtelegram_pending_import";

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
    /** Export settings and Import settings, which the main page also shows at its bottom. */
    private final List<Preference> backupRows = new ArrayList<>();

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
            // The list keeps a keyboard's focus and moves it row to row, the status rows included,
            // where Enter presses their Pause, Resume or Undo button. Focus inside a row is no
            // good: moving on from a row's button, the list hands focus to the window's first view.
            list.setItemsCanFocus(false);
            // Set here rather than in initialize(), so a page whose initialize() failed, the
            // recovery page, is drawn on the same black.
            list.setBackgroundColor(ScreenColors.DEFAULT.background);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup parent, Bundle savedInstanceState) {
        Context context = themed(getContext());
        View view = super.onCreateView(inflater.cloneInContext(context), parent, savedInstanceState);
        // From the language: Telegram leaves the activity's configuration left to right in Arabic.
        view.setLayoutDirection(Utils.languageLayoutDirection());
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        SettingsBackupPreference.onPageResumed(this);
        showSupportedLinks();
        showPushApp();
        if (localNotificationStatus != null) localNotificationStatus.setSummary(notificationSummary(FirebasePush.localStatus(getContext())));
        // Back from All files access, the row says what Android gives now.
        Preference storage = findPreference(Settings.STORAGE_FOLDER.key);
        if (storage != null) storage.setSummary(storageFolderSummary(StorageFolder.allFilesAccess()));
        // Back from a profile where someone was tracked, the row counts them.
        Preference tracked = findPreference(SPECIAL_CONTACTS_ROW);
        if (tracked != null) tracked.setSummary(SpecialContacts.summary());
        // And back from one where someone was ignored, so does this one.
        Preference ignored = findPreference(IGNORED_USERS_ROW);
        if (ignored != null) ignored.setSummary(IgnoredUsers.summary());
        // And back from a chat where a sticker or source was hidden.
        Preference picked = findPreference(PICKED_FILTERS_ROW);
        if (picked != null) picked.setSummary(PickedFilters.summary());
        // And back from Storage Usage, whose cache size slider saves its pick here too.
        Preference cacheSize = findPreference(CACHE_SIZE_ROW);
        if (cacheSize != null) cacheSize.setSummary(cacheSizeSummary());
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
        FreeProxies.unwatch(this);
        V2RayProxies.unwatch(this);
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

    /** A free proxy try ended: the Find free proxies now row says what it found. */
    @Override
    public void freeProxiesFinished() {
        if (getContext() == null) return;
        if (findProxiesRow != null) findProxiesRow.setSummary(FreeProxies.summary());
    }

    /** A V2Ray-style server test ended, or the local proxy started or stopped: the V2Ray server row says so. */
    @Override
    public void v2rayProxiesChanged() {
        if (getContext() == null) return;
        if (v2rayServerRow != null) v2rayServerRow.setSummary(V2RayProxies.serverSummary());
    }

    /**
     * The file picker's answer. Android finds this page by the name the framework gave it when
     * the picker was opened, and a page rebuilt while the picker was up is given the same name.
     */
    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == RECORD_FOLDER_REQUEST) {
            // Cancelled: nothing to do and nothing to say.
            Uri tree = resultCode == Activity.RESULT_OK && data != null ? data.getData() : null;
            if (tree != null) recordFolderChosen(tree);
            return;
        }
        if (requestCode == LIST_BACKGROUND_REQUEST) {
            Uri picture = resultCode == Activity.RESULT_OK && data != null ? data.getData() : null;
            if (picture != null) pictureChosen(picture, SavedPicture.LIST_BACKGROUND);
            return;
        }
        if (requestCode == CHAT_LIST_BANNER_REQUEST) {
            Uri picture = resultCode == Activity.RESULT_OK && data != null ? data.getData() : null;
            if (picture != null) pictureChosen(picture, SavedPicture.CHAT_LIST_BANNER);
            return;
        }
        if (requestCode == FONT_FILE_REQUEST) {
            Uri font = resultCode == Activity.RESULT_OK && data != null ? data.getData() : null;
            if (font != null) fontChosen(font);
            return;
        }
        if (requestCode == CLEARURLS_FILE_REQUEST) {
            Uri rules = resultCode == Activity.RESULT_OK && data != null ? data.getData() : null;
            if (rules != null) clearUrlsFileChosen(rules);
            return;
        }
        SettingsBackupPreference.onResult(this, requestCode, resultCode, data);
    }

    /**
     * Shows what the switches are saved as, which are in reach and whether a restart is owed, as an
     * import starts and when it ends.
     */
    void refreshSwitches() {
        updateUIToSettingValues();
        onRestartPendingChanged();
        // An import and Reset to defaults change the choices, lists and texts too, and their rows say so.
        if (getPreferenceScreen() == null) return;
        Preference groups = findPreference(FilterEditor.GROUPS);
        if (groups != null) groups.setSummary(FilterEditor.summary(Settings.MESSAGE_FILTERS_GROUPS));
        Preference channels = findPreference(FilterEditor.CHANNELS);
        if (channels != null) channels.setSummary(FilterEditor.summary(Settings.MESSAGE_FILTERS_CHANNELS));
        Preference size = findPreference(STICKER_SIZE_ROW);
        if (size != null) size.setSummary(stickerSizeSummary());
        Preference avatarSize = findPreference(AVATAR_SIZE_ROW);
        if (avatarSize != null) avatarSize.setSummary(avatarSizeSummary());
        Preference panelSize = findPreference(STICKER_PANEL_ROW);
        if (panelSize != null) panelSize.setSummary(stickerPanelSummary());
        Preference recentStickers = findPreference(RECENT_STICKERS_ROW);
        if (recentStickers != null) recentStickers.setSummary(recentStickersSummary());
        Preference cacheSize = findPreference(CACHE_SIZE_ROW);
        if (cacheSize != null) cacheSize.setSummary(cacheSizeSummary());
        Preference wifiLimit = findPreference(WIFI_LIMIT_ROW);
        if (wifiLimit != null) wifiLimit.setSummary(speedLimitSummary(Settings.DOWNLOAD_LIMIT_WIFI));
        Preference mobileLimit = findPreference(MOBILE_LIMIT_ROW);
        if (mobileLimit != null) mobileLimit.setSummary(speedLimitSummary(Settings.DOWNLOAD_LIMIT_MOBILE));
        Preference emoji = findPreference(TitleEmojiEditor.KEY);
        if (emoji != null) emoji.setSummary(TitleEmojiEditor.summary(Settings.TITLE_EMOJI.savedValue()));
        Preference ownTitle = findPreference(TitleEmojiEditor.TITLE_KEY);
        if (ownTitle != null) ownTitle.setSummary(TitleEmojiEditor.titleSummary(Settings.CHAT_LIST_TITLE_TEXT.savedValue()));
        Preference deletedMark = findPreference(MarkEditor.DELETED_KEY);
        if (deletedMark != null) deletedMark.setSummary(MarkEditor.summary(Settings.DELETED_MARK));
        Preference editedMark = findPreference(MarkEditor.EDITED_KEY);
        if (editedMark != null) editedMark.setSummary(MarkEditor.summary(Settings.EDITED_MARK));
        Preference proxyOrder = findPreference(ProxyOrderEditor.KEY);
        if (proxyOrder != null) proxyOrder.setSummary(ProxyOrder.summary());
        Preference previewRules = findPreference(LinkPreviewRulesEditor.KEY);
        if (previewRules != null) previewRules.setSummary(LinkPreviewRulesEditor.summary());
        Preference replacements = findPreference(TextReplacementsEditor.KEY);
        if (replacements != null) replacements.setSummary(TextReplacementsEditor.summary());
        Preference gallery = findPreference(GALLERY_FOLDER_ROW);
        if (gallery != null) gallery.setSummary(galleryFolderSummary());
        Preference recordWhich = findPreference(RECORD_WHICH_ROW);
        if (recordWhich != null) recordWhich.setSummary(recordWhichLabel(RecordChats.scope()));
        Preference ipFirst = findPreference(IP_FIRST_ROW);
        if (ipFirst != null) ipFirst.setSummary(ipFirstSummary(Settings.IP_FIRST.savedValue()));
        Preference voiceChanger = findPreference(VOICE_CHANGER_ROW);
        if (voiceChanger != null) voiceChanger.setSummary(voiceChangerLabel(Settings.VOICE_CHANGER.savedValue()));
        Preference recordKeep = findPreference(RECORD_KEEP_ROW);
        if (recordKeep != null) recordKeep.setSummary(recordKeepLabel(Settings.RECORD_CALLS_KEEP_DAYS.savedValue()));
        Preference callVoice = findPreference(CALL_VOICE_ROW);
        if (callVoice != null) callVoice.setSummary(callVoiceLabel(Settings.CALL_VOICE.savedValue()));
        Preference callPitch = findPreference(CALL_PITCH_ROW);
        if (callPitch != null) callPitch.setSummary(callPitchLabel(Settings.CALL_VOICE_PITCH.savedValue()));
        Preference videoSeek = findPreference(VIDEO_SEEK_ROW);
        if (videoSeek != null) videoSeek.setSummary(videoSeekSummary(Settings.VIDEO_SEEK_SECONDS.savedValue()));
        Preference keptDays = findPreference(KEPT_DAYS_ROW);
        if (keptDays != null) keptDays.setSummary(keptDaysLabel(Settings.KEEP_DELETED_DAYS.savedValue()));
        Preference reactionChats = findPreference(REACTION_CHATS_ROW);
        if (reactionChats != null) reactionChats.setSummary(reactionChatsSummary());
        Preference editMedia = findPreference(EDIT_MEDIA_ROW);
        if (editMedia != null) editMedia.setSummary(editMediaSummary());
        Preference editKinds = findPreference(EDIT_KINDS_ROW);
        if (editKinds != null) editKinds.setSummary(editKindsSummary());
        Preference editHours = findPreference(EDIT_HOURS_ROW);
        if (editHours != null) editHours.setSummary(editHoursSummary());
        Preference editsKept = findPreference(CLEAR_EDITS);
        if (editsKept != null) showEditsKept(editsKept);
        Preference kinds = findPreference(SAVE_KINDS_ROW);
        if (kinds != null) kinds.setSummary(saveKindsSummary());
        Preference storageName = findPreference(StorageFolderEditor.KEY);
        if (storageName != null) storageName.setSummary(StorageFolderEditor.summary(Settings.STORAGE_FOLDER_NAME.savedValue()));
        Preference storageKinds = findPreference(STORAGE_KINDS_ROW);
        if (storageKinds != null) storageKinds.setSummary(storageKindsSummary());
        Preference icons = findPreference(FOLDER_ICON_ROW);
        if (icons != null) icons.setSummary(folderIconSummary());
        Preference target = findPreference(TranslateTargetPicker.KEY);
        if (target != null) target.setSummary(TranslateTargetPicker.summary(Settings.TRANSLATE_TARGET.savedValue()));
        Preference picture = findPreference(LIST_BACKGROUND_ROW);
        if (picture != null) picture.setSummary(listBackgroundSummary(getContext()));
        Preference banner = findPreference(CHAT_LIST_BANNER_ROW);
        if (banner != null) banner.setSummary(chatListBannerSummary(getContext()));
        Preference bannerOpacity = findPreference(BANNER_OPACITY_ROW);
        if (bannerOpacity != null) bannerOpacity.setSummary(bannerOpacitySummary());
        Preference bannerZoom = findPreference(BANNER_ZOOM_ROW);
        if (bannerZoom != null) bannerZoom.setSummary(bannerZoomSummary());
        Preference ignored = findPreference(IGNORED_USERS_ROW);
        if (ignored != null) ignored.setSummary(IgnoredUsers.summary());
        Preference picked = findPreference(PICKED_FILTERS_ROW);
        if (picked != null) picked.setSummary(PickedFilters.summary());
        Preference font = findPreference(FONT_FILE_ROW);
        if (font != null) font.setSummary(fontFileSummary(getContext()));
        Preference code = findPreference(CODE_FONT_ROW);
        if (code != null) code.setSummary(codeFontSummary());
        // Their passcode switches lock these lists, and a row naming the chats must say so at once.
        refreshHiddenChatsRow();
        refreshHiddenAccountsRow();
        refreshClearUrlsRows();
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
        localNotificationStatus = null;

        // One page per group of Morphe Manager categories, drawn in PatchFamily.Page order; a page
        // this build put nothing on isn't drawn. Notifications and Privacy lead with their own rows.
        // Rows on these pages carry no icon. The home page's icon already names the page, the same
        // stop sign or chat bubble on every row said nothing and narrowed the text beside it, and a
        // lone icon pushed its row's text out of line with the rows around it. Conversations and
        // Look and feel are split under headings in SettingsNavigation, from PatchFamily.Group.
        Map<PatchFamily.Page, PreferenceCategory> pages = new EnumMap<>(PatchFamily.Page.class);
        for (PatchFamily.Page page : PatchFamily.Page.values()) {
            if (page.inBuild(build)) pages.put(page, category(screen, page.label()));
        }
        addAdsPage(context, pages, build);
        addChatListPage(context, pages, build);
        addConversationsPage(context, pages, build);
        addPlaybackPage(context, pages, build);
        addNotificationsPage(context, pages, build);
        addLookPage(context, pages, build);
        addPrivacyPage(context, pages, build);

        addLinksPage(context, screen, build);
        addUpdatesPage(context, screen, build);
        addRoutesPage(context, screen);
        addPausePage(context, screen, build);
        addBackupPage(context, screen, build);
        addDiagnosticsPage(context, screen);
        addAboutPage(context, screen);
    }

    /** The Ads page: what Telegram sells or promotes, from sponsored messages to popular apps. */
    private void addAdsPage(Context context, Map<PatchFamily.Page, PreferenceCategory> pages, Set<PatchFamily> build) {
        if (build.contains(PatchFamily.HIDE_ADS)) {
            on(pages, PatchFamily.HIDE_ADS).addPreference(toggle(context, Settings.HIDE_ADS, L10n.t("Hide ads"),
                    PatchFamily.HIDE_ADS.coverageSummary(L10n.t("Removes sponsored messages in channels, sponsored accounts in search and ads in "
                            + "videos. They're never loaded, so none count as seen."))));
        }
        if (build.contains(PatchFamily.HIDE_COMMERCE)) {
            on(pages, PatchFamily.HIDE_COMMERCE).addPreference(toggle(context, Settings.HIDE_COMMERCE, L10n.t("Hide Premium, gifts and Stars"),
                    PatchFamily.HIDE_COMMERCE.coverageSummary(L10n.t("Removes Premium, Stars, My Grams, Wallet, Business and Send a Gift from Settings, "
                            + "Wallet and Send Gram from the chat, profile and link menus, Gifts tabs on profiles, the Gift button in channels, "
                            + "and Premium stickers, their effects and Premium emoji packs if you don't have Premium."))));
            if (PatchFamily.Capability.COMMERCE_EMOJI_STATUS.installed()) {
                on(pages, PatchFamily.HIDE_COMMERCE).addPreference(toggle(context, Settings.HIDE_EMOJI_STATUS,
                        L10n.t("Hide emoji statuses"), L10n.t("The emoji a Premium account puts next to its name goes away in chats, "
                                + "the chat list and profiles, and the Premium star shows instead. Your own status hides too but stays "
                                + "set for everyone else. A chat picks this up the next time you open it.")));
            }
            if (PatchFamily.Capability.COMMERCE_MOVING_EMOJI_STATUS.installed()) {
                on(pages, PatchFamily.HIDE_COMMERCE).addPreference(toggle(context, Settings.MOVING_EMOJI_STATUS,
                        L10n.t("Keep emoji statuses moving"), L10n.t("Emoji statuses next to names keep playing instead of "
                                + "stopping after two plays. It uses a little more battery. Restart Telegram to see the change.")));
            }
        }
        if (build.contains(PatchFamily.HIDE_PROMOTIONAL_BANNERS)) {
            on(pages, PatchFamily.HIDE_PROMOTIONAL_BANNERS).addPreference(toggle(context, Settings.HIDE_PROMOTIONAL_BANNERS, L10n.t("Hide promotional banners"),
                    PatchFamily.HIDE_PROMOTIONAL_BANNERS.coverageSummary(L10n.t("Hides the Premium, birthday and low Stars balance banners above your chat list. "
                            + "Account security notices and other suggestions still show."))));
        }
        if (build.contains(PatchFamily.HIDE_SPONSORED_PROXY)) {
            SwitchPreference proxy = toggle(context, Settings.HIDE_SPONSORED_PROXY, L10n.t("Hide sponsored proxy channel"),
                    PatchFamily.HIDE_SPONSORED_PROXY.coverageSummary(L10n.t("Hides the sponsored channel a proxy adds to your chat list and folders. Your "
                            + "proxy settings aren't touched.")));
            proxy.setOnPreferenceChangeListener((row, value) -> {
                // The channel is put in or left out while Telegram sorts the chats, so they're sorted again once the switch is saved.
                Utils.runOnMainThreadDelayed(HiddenChats::refreshAll, 0);
                return true;
            });
            on(pages, PatchFamily.HIDE_SPONSORED_PROXY).addPreference(proxy);
        }
        if (build.contains(PatchFamily.HIDE_POPULAR_APPS)) {
            on(pages, PatchFamily.HIDE_POPULAR_APPS).addPreference(toggle(context, Settings.HIDE_POPULAR_APPS, L10n.t("Hide popular apps"),
                    PatchFamily.HIDE_POPULAR_APPS.coverageSummary(L10n.t("Hides the Popular apps list on the Apps tab of search, and doesn't ask Telegram "
                            + "for it. Apps you've opened and other results stay."))));
            if (PatchFamily.Capability.MY_CHATS_SEARCH.installed()) {
                on(pages, PatchFamily.HIDE_POPULAR_APPS).addPreference(toggle(context, Settings.SEARCH_ONLY_MY_CHATS,
                        L10n.t("Search only my chats"),
                        L10n.t("Search finds your chats, contacts and messages from chats you're in, and nothing public. The "
                                + "Channels, Apps and Posts tabs go away, and a hashtag's public posts don't load.")));
            }
            if (PatchFamily.Capability.NAME_FOLD.installed()) {
                on(pages, PatchFamily.HIDE_POPULAR_APPS).addPreference(toggle(context, Settings.SEARCH_STYLED_NAMES,
                        L10n.t("Find names in styled letters"),
                        L10n.t("Searching your chats and contacts also finds names written in letters like 𝐁𝐨𝐥𝐝, 𝘐𝘵𝘢𝘭𝘪𝘤 or "
                                + "Ｗｉｄｅ when you type plain ones. Names still show as they're written and numbers aren't "
                                + "changed. A name found this way isn't highlighted.")));
            }
            // A parental control: the settings lock is what keeps it on, so the row says to set it.
            if (PatchFamily.Capability.BLOCK_NEW_CHATS.installed()) {
                on(pages, PatchFamily.HIDE_POPULAR_APPS).addPreference(toggle(context, Settings.BLOCK_NEW_CHATS,
                        L10n.t("Block new channels and groups"),
                        L10n.t("Stops joining channels and groups, from search, a link or a shared folder, and opening ones "
                                + "you aren't in. Chats you're already in stay. To keep this on, also turn on Lock HushTelegram "
                                + "settings.")));
            }
            if (PatchFamily.Capability.DISABLE_SECRET_CHATS.installed()) {
                on(pages, PatchFamily.HIDE_POPULAR_APPS).addPreference(toggle(context, Settings.DISABLE_SECRET_CHATS,
                        L10n.t("Disable secret chats"),
                        L10n.t("When someone asks for a secret chat, this phone ignores it. Nothing is saved or shown, and "
                                + "nothing is sent back, so they just see it waiting. Secret chats you already have keep working.")));
            }
        }
    }

    /** The Chat list page: Stories, swipes, pulls, folders and the contacts under a short list. */
    private void addChatListPage(Context context, Map<PatchFamily.Page, PreferenceCategory> pages, Set<PatchFamily> build) {
        if (build.contains(PatchFamily.HIDE_STORIES)) {
            on(pages, PatchFamily.HIDE_STORIES).addPreference(toggle(context, Settings.HIDE_STORIES, L10n.t("Hide Stories"),
                    PatchFamily.HIDE_STORIES.coverageSummary(L10n.t("Removes the story bar above your chats, the rings around profile pictures and "
                            + "the Post Story button. Profile stories and archives stay."))));
            if (PatchFamily.Capability.STORY_ROW_MEMBERS.installed()) {
                on(pages, PatchFamily.HIDE_STORIES).addPreference(toggle(context, Settings.STORIES_JOINED_ONLY,
                        L10n.t("Only stories from chats you're in"),
                        L10n.t("Channels and groups you haven't joined, like one you only opened from a link, stay out of the "
                                + "story bar above your chats. Their profiles still show their stories.")));
            }
        }
        if (build.contains(PatchFamily.HIDE_CONTACTS_BLOCK)) {
            on(pages, PatchFamily.HIDE_CONTACTS_BLOCK).addPreference(toggle(context, Settings.HIDE_CONTACTS_BLOCK, L10n.t("Hide contacts on Telegram"),
                    PatchFamily.HIDE_CONTACTS_BLOCK.coverageSummary(L10n.t("When your chat list is short, Telegram lists your contacts below it. This hides "
                            + "that list and its heading. Chats, folders and search stay."))));
        }
        if (build.contains(PatchFamily.DISABLE_CHAT_SWIPE)) {
            on(pages, PatchFamily.DISABLE_CHAT_SWIPE).addPreference(toggle(context, Settings.DISABLE_CHAT_SWIPE, L10n.t("No swipe actions on chats"),
                    PatchFamily.DISABLE_CHAT_SWIPE.coverageSummary(L10n.t("Swiping a chat in your list no longer archives, mutes, pins, deletes or marks it"
                            + " read. Press and hold still offers every action."))));
        }
        if (build.contains(PatchFamily.CHAT_PREVIEW_BUTTONS)) {
            on(pages, PatchFamily.CHAT_PREVIEW_BUTTONS).addPreference(toggle(context, Settings.CHAT_PREVIEW_BUTTONS,
                    L10n.t("Buttons in chat previews"), PatchFamily.CHAT_PREVIEW_BUTTONS.coverageSummary(L10n.t(
                            "Pressing and holding a chat adds Open chat and Close preview to the menu under its preview."))));
        }
        if (build.contains(PatchFamily.HIDE_FOLDER_COUNTERS)) {
            PreferenceCategory folderTabs = on(pages, PatchFamily.HIDE_FOLDER_COUNTERS);
            SwitchPreference counters = toggle(context, Settings.HIDE_FOLDER_COUNTERS, L10n.t("Hide folder tab counters"),
                    PatchFamily.HIDE_FOLDER_COUNTERS.coverageSummary(L10n.t("Folder tabs above the chat list show just their names, without unread counts. "
                            + "Chats stay unread and the app icon badge doesn't change.")));
            counters.setOnPreferenceChangeListener((row, value) -> {
                // The tabs only ask for their counts when the counts change, so they're counted again once the switch is saved.
                Utils.runOnMainThreadDelayed(HiddenChats::refreshAll, 0);
                return true;
            });
            folderTabs.addPreference(counters);
            if (PatchFamily.Capability.LAUNCH_FOLDER.installed()) {
                folderTabs.addPreference(toggle(context, Settings.LAUNCH_FOLDER, L10n.t("Open a folder at launch"),
                        L10n.t("The chat list opens on the folder you pick below instead of All Chats. Each account keeps its "
                                + "own pick, and the folder order doesn't change. If that folder is gone, renamed or locked, "
                                + "All Chats opens as usual.")));
                folderTabs.addPreference(launchFolderRow(context));
            }
            if (PatchFamily.Capability.HIDE_ALL_CHATS.installed()) {
                folderTabs.addPreference(toggle(context, Settings.HIDE_ALL_CHATS, L10n.t("Hide All Chats"), hideAllChatsSummary()));
            }
            if (PatchFamily.Capability.HIDDEN_CHATS.installed()) {
                SwitchPreference hide = toggle(context, Settings.HIDDEN_CHATS, L10n.t("Hide picked chats"),
                        L10n.t("The chats you pick below leave All Chats, your folders, archived chats and the forward and share lists. They keep their "
                                + "messages and notifications, search still finds them, and nothing changes on your other "
                                + "devices. Each account keeps its own list.") + " "
                                // The badge follows their notifications, which they keep.
                                + (PatchFamily.Capability.HIDDEN_UNREAD.installed()
                                        ? L10n.t("Folder tab counts leave them out, but the app badge still counts their unread messages.")
                                        : L10n.t("Folder tab counts and the app badge still count their unread messages.")));
                hide.setOnPreferenceChangeListener((row, value) -> {
                    if (Boolean.FALSE.equals(value) && passcodeOn()) {
                        // Showing the hidden chats again takes the passcode, or the switch would be the way round it.
                        askPasscode(() -> {
                            ((SwitchPreference) row).setChecked(false);
                            Utils.runOnMainThreadDelayed(HiddenChats::refreshAll, 0);
                        });
                        return false;
                    }
                    // Once the switch is saved, so the chat list sorts by what it says.
                    Utils.runOnMainThreadDelayed(HiddenChats::refreshAll, 0);
                    return true;
                });
                folderTabs.addPreference(hide);
                folderTabs.addPreference(hiddenChatsRow(context));
                if (PatchFamily.Capability.HIDDEN_PASSCODE.installed()) {
                    SwitchPreference passcode = toggle(context, Settings.HIDDEN_CHATS_PASSCODE, L10n.t("Passcode for hidden chats"),
                            L10n.t("Opening the list of hidden chats, and turning off Hide picked chats or this switch, asks for "
                                    + "your Telegram passcode first. It uses the passcode you already set in Telegram, and it only "
                                    + "guards this settings page. Anyone who can open Telegram can still find the hidden chats "
                                    + "through search."));
                    passcode.setOnPreferenceChangeListener((row, value) -> {
                        if (Boolean.TRUE.equals(value) && !AppPasscode.isSet()) {
                            Utils.showToastLong(L10n.t("Set a Telegram passcode first."));
                            return false;
                        }
                        if (Boolean.FALSE.equals(value) && passcodeOn()) {
                            askPasscode(() -> {
                                ((SwitchPreference) row).setChecked(false);
                                refreshHiddenChatsRow();
                            });
                            return false;
                        }
                        Utils.runOnMainThreadDelayed(this::refreshHiddenChatsRow, 0);
                        return true;
                    });
                    folderTabs.addPreference(passcode);
                }
                if (PatchFamily.Capability.CHAT_LOCK.installed()) {
                    SwitchPreference chatLock = toggle(context, Settings.CHAT_LOCK, L10n.t("Lock picked chats"),
                            L10n.t("Chats you lock from the chat list's long press menu ask for your Telegram passcode before "
                                    + "they open, from the chat list, search, a notification or a link alike. If Telegram "
                                    + "unlocks with your fingerprint, so do locked chats. A chat stays unlocked until you leave "
                                    + "Telegram. Turning this off asks for the passcode, and so does pausing HushTelegram while "
                                    + "it's on. Names and message previews still show in the chat list and in notifications."));
                    chatLock.setOnPreferenceChangeListener((row, value) -> {
                        if (Boolean.TRUE.equals(value) && !AppPasscode.isSet()) {
                            Utils.showToastLong(L10n.t("Set a Telegram passcode first."));
                            return false;
                        }
                        if (Boolean.FALSE.equals(value) && chatLockOn()) {
                            // Off, every locked chat opens freely, so it takes the passcode they ask for.
                            askPasscode(() -> ((SwitchPreference) row).setChecked(false));
                            return false;
                        }
                        return true;
                    });
                    folderTabs.addPreference(chatLock);
                }
            }
            if (PatchFamily.Capability.ADMIN_CHATS.installed()) {
                folderTabs.addPreference(toggle(context, Settings.ADMIN_CHATS, L10n.t("Administrators row in the side menu"),
                        L10n.t("Adds an Administrators row to the side menu, so one tap lists only the groups and channels you "
                                + "own or manage and another brings every chat back. It needs the side menu switch on, only "
                                + "changes how this phone lists chats, and starts off again when Telegram restarts.")));
            }
            if (PatchFamily.Capability.HIDDEN_ACCOUNTS.installed()) {
                SwitchPreference hideAccounts = toggle(context, Settings.HIDE_ACCOUNTS, L10n.t("Hide accounts"),
                        L10n.t("The accounts you pick below leave Telegram's account lists, but only there. Each one stays "
                                + "signed in, keeps syncing, and its notifications follow Telegram's own settings. Nothing is "
                                + "signed out or deleted, and the account you're using always shows."));
                hideAccounts.setOnPreferenceChangeListener((row, value) -> {
                    if (Boolean.FALSE.equals(value) && accountsLockOn()) {
                        // Showing the hidden accounts again takes the passcode, or the switch would be the way round it.
                        askPasscode(() -> ((SwitchPreference) row).setChecked(false));
                        return false;
                    }
                    return true;
                });
                folderTabs.addPreference(hideAccounts);
                folderTabs.addPreference(hiddenAccountsRow(context));
                if (PatchFamily.Capability.HIDDEN_PASSCODE.installed()) {
                    SwitchPreference lock = toggle(context, Settings.HIDDEN_ACCOUNTS_LOCK, L10n.t("Passcode for hidden accounts"),
                            L10n.t("Opening the list of hidden accounts, and turning off Hide accounts or this switch, asks for "
                                    + "your Telegram passcode first. It uses the passcode you already set in Telegram, and it "
                                    + "only guards this settings page."));
                    lock.setOnPreferenceChangeListener((row, value) -> {
                        if (Boolean.TRUE.equals(value) && !AppPasscode.isSet()) {
                            Utils.showToastLong(L10n.t("Set a Telegram passcode first."));
                            return false;
                        }
                        if (Boolean.FALSE.equals(value) && accountsLockOn()) {
                            askPasscode(() -> {
                                ((SwitchPreference) row).setChecked(false);
                                refreshHiddenAccountsRow();
                            });
                            return false;
                        }
                        Utils.runOnMainThreadDelayed(this::refreshHiddenAccountsRow, 0);
                        return true;
                    });
                    folderTabs.addPreference(lock);
                }
            }
            if (PatchFamily.Capability.FIT_TABS.installed()) {
                SwitchPreference fit = toggle(context, Settings.FIT_ALL_TABS, L10n.t("Fit all folder tabs"),
                        L10n.t("Shrinks the folder tabs above the chat list until all of them fit on the screen, so you never "
                                + "scroll sideways to find one. With only a few folders nothing changes."));
                fit.setOnPreferenceChangeListener((row, value) -> {
                    Utils.runOnMainThreadDelayed(TabFit::refreshAll, 0);
                    return true;
                });
                folderTabs.addPreference(fit);
            }
            if (PatchFamily.Capability.BOTTOM_TABS.installed()) {
                SwitchPreference bottom = toggle(context, Settings.FOLDER_TABS_BOTTOM, L10n.t("Folder tabs at the bottom"),
                        L10n.t("Moves the folder tabs from the top of the chat list to just above the bottom bar, "
                                + "where your thumb can reach them."));
                bottom.setOnPreferenceChangeListener((row, value) -> {
                    Utils.runOnMainThreadDelayed(BottomFolderTabs::refreshAll, 0);
                    return true;
                });
                folderTabs.addPreference(bottom);
            }
            if (PatchFamily.Capability.TAB_ICONS.installed()) {
                folderTabs.addPreference(toggle(context, Settings.FOLDER_TAB_ICONS, L10n.t("Folder icons on tabs"),
                        L10n.t("Puts a small icon in front of each folder tab's name: a chat bubble for All Chats, and a person, "
                                + "group, channel or bot for a folder of that kind of chat. Other folders get a folder icon. "
                                + "With a pack picked under Folder icons, the tabs use that pack instead.")));
            }
            if (PatchFamily.Capability.SORT_BY_DATE.installed()) {
                SwitchPreference sort = toggle(context, Settings.SORT_BY_DATE, L10n.t("Sort chats by date"),
                        L10n.t("Orders your unpinned chats by the date of their last message. Pinned chats and the archive row keep "
                                + "their places. It only changes how this phone shows the list, and nothing is sent to Telegram."));
                SwitchPreference oldest = toggle(context, Settings.SORT_OLDEST_FIRST, L10n.t("Oldest chats first"),
                        L10n.t("With Sort chats by date on, the chat with the oldest last message comes first instead of the newest."));
                Preference.OnPreferenceChangeListener resort = (row, value) -> {
                    // Once the switch is saved, so the chat list sorts by what it says.
                    Utils.runOnMainThreadDelayed(HiddenChats::refreshAll, 0);
                    return true;
                };
                sort.setOnPreferenceChangeListener(resort);
                oldest.setOnPreferenceChangeListener(resort);
                folderTabs.addPreference(sort);
                folderTabs.addPreference(oldest);
            }
            if (PatchFamily.Capability.CHAT_LIST_AVATAR.installed()) {
                SwitchPreference avatars = toggle(context, Settings.CHAT_LIST_AVATAR, L10n.t("Change avatar size"),
                        L10n.t("Chat pictures in the chat list show at the size you pick below. Each row keeps its height, "
                                + "and the picture stays centered where Telegram puts it."));
                avatars.setOnPreferenceChangeListener((row, value) -> {
                    // Once the switch is saved, so the rows on screen take the new size.
                    Utils.runOnMainThreadDelayed(ChatListAvatar::resizeAll, 0);
                    return true;
                });
                folderTabs.addPreference(avatars);
                folderTabs.addPreference(avatarSizeRow(context));
            }
            if (PatchFamily.Capability.SAVED_MEDIA_FIRST.installed()) {
                folderTabs.addPreference(toggle(context, Settings.SAVED_MEDIA_FIRST, L10n.t("Open Saved Messages on its media"),
                        L10n.t("Tapping Saved Messages in the chat list opens its shared media page, with your saved chats, "
                                + "media, files, links, music and voice messages. To open the chat itself, tap the menu on "
                                + "the Chats tab and pick View as Messages.")));
            }
            folderTabs.addPreference(folderIconRow(context));
        }
        if (build.contains(PatchFamily.CHAT_TYPE_FOLDERS)) {
            SwitchPreference folders = toggle(context, Settings.CHAT_TYPE_FOLDERS, L10n.t("Folders by chat type"),
                    PatchFamily.CHAT_TYPE_FOLDERS.coverageSummary(L10n.t("Turning this on makes Private, Groups, Channels and Bots "
                            + "folders, as tabs above the chat list and on your other devices. Turning it off removes the ones it "
                            + "made, unless you renamed or changed them.") + " "
                            + L10n.t("Both work on the account you have open.")));
            folders.setOnPreferenceChangeListener((row, value) -> {
                // Once the switch is saved, so the folders follow what it says.
                Utils.runOnMainThreadDelayed(() -> {
                    String said = ChatTypeFolders.apply(context);
                    if (said != null) Utils.showToastLong(said);
                }, 0);
                return true;
            });
            on(pages, PatchFamily.CHAT_TYPE_FOLDERS).addPreference(folders);
            if (PatchFamily.Capability.ADMIN_FOLDER.installed()) {
                SwitchPreference admin = toggle(context, Settings.ADMIN_FOLDER, L10n.t("Admin folder"),
                        L10n.t("Turning this on makes an Admin folder with the groups and channels you own or manage, and keeps "
                                + "it up to date as that changes. Turning it off removes it, unless you renamed or changed it.") + " "
                                + L10n.t("Both work on the account you have open."));
                admin.setOnPreferenceChangeListener((row, value) -> {
                    // Once the switch is saved, so the folder follows what it says.
                    Utils.runOnMainThreadDelayed(() -> {
                        String said = AdminFolder.apply(context);
                        if (said != null) Utils.showToastLong(said);
                    }, 0);
                    return true;
                });
                on(pages, PatchFamily.CHAT_TYPE_FOLDERS).addPreference(admin);
            }
        }
        if (build.contains(PatchFamily.DISABLE_ARCHIVE_PULL)) {
            on(pages, PatchFamily.DISABLE_ARCHIVE_PULL).addPreference(toggle(context, Settings.DISABLE_ARCHIVE_PULL, L10n.t("Disable pull to archive"),
                    PatchFamily.DISABLE_ARCHIVE_PULL.coverageSummary(L10n.t("Pulling down the chat list no longer opens the archive. Use Archived chats in "
                            + "the list's menu instead. Restart Telegram to see the change."))));
        }
        if (build.contains(PatchFamily.HIDE_CONTACTS_TAB)) {
            on(pages, PatchFamily.HIDE_CONTACTS_TAB).addPreference(toggle(context, Settings.HIDE_CONTACTS_TAB, L10n.t("Hide Contacts tab"),
                    PatchFamily.HIDE_CONTACTS_TAB.coverageSummary(L10n.t("The Contacts tab leaves the bar at the bottom of the main screen, and "
                            + "swiping doesn't open its page either. The Calls or Settings tab stays as Telegram has it, and the chat "
                            + "list's new message button still opens your contacts. Restart Telegram to see the change."))));
            if (PatchFamily.Capability.HIDE_NEWS_TAB.installed()) {
                on(pages, PatchFamily.HIDE_CONTACTS_TAB).addPreference(toggle(context, Settings.HIDE_NEWS_TAB,
                        L10n.t("Hide News tab"),
                        L10n.t("Removes the News tab from the bottom bar and puts Chats back first so swiping opens the side menu. "
                                + "Restart Telegram to see the change.")));
            }
            if (PatchFamily.Capability.COMPACT_TAB_BAR.installed()) {
                on(pages, PatchFamily.HIDE_CONTACTS_TAB).addPreference(toggle(context, Settings.COMPACT_TAB_BAR,
                        L10n.t("Compact bottom bar"),
                        L10n.t("The bar at the bottom of the main screen gets shorter and only as wide as its tabs need. "
                                + "The tabs keep their full height, so they're just as easy to tap. Restart Telegram to see the change.")));
            }
            if (PatchFamily.Capability.BAR_OUTLINE.installed()) {
                on(pages, PatchFamily.HIDE_CONTACTS_TAB).addPreference(toggle(context, Settings.BAR_OUTLINE,
                        L10n.t("Outline the bottom bar"),
                        L10n.t("Draws a thin Telegram blue line around the bar at the bottom of the main screen, so it stands "
                                + "out on a black background. Restart Telegram to see the change.")));
            }
            if (PatchFamily.Capability.SIDE_MENU.installed()) {
                on(pages, PatchFamily.HIDE_CONTACTS_TAB).addPreference(toggle(context, Settings.SIDE_MENU,
                        L10n.t("Side menu"),
                        L10n.t("Swipe right on your first chat folder and a menu slides in, like the one older Telegram had. It has "
                                + "your profile, new message, contacts, calls, saved messages and settings, plus a way to switch "
                                + "accounts. Back or a tap beside it closes it.")));
            }
            if (PatchFamily.Capability.HIDE_NEW_MESSAGE.installed()) {
                on(pages, PatchFamily.HIDE_CONTACTS_TAB).addPreference(toggle(context, Settings.HIDE_NEW_MESSAGE,
                        L10n.t("Hide new message button"),
                        L10n.t("Removes the round pencil button from the chat list. Start a chat from the menu or search. "
                                + "Restart Telegram to see the change.")));
            }
            if (PatchFamily.Capability.HIDE_DOWNLOADS_BUTTON.installed()) {
                on(pages, PatchFamily.HIDE_CONTACTS_TAB).addPreference(toggle(context, Settings.HIDE_DOWNLOADS_BUTTON,
                        L10n.t("Hide Downloads button"),
                        L10n.t("The Downloads button stays out of the bar at the top of the chat list, even while a file "
                                + "downloads. Your downloads are still in the Downloads tab when you search.")));
            }
            if (PatchFamily.Capability.ALWAYS_SHOW_DOWNLOADS_BUTTON.installed()) {
                on(pages, PatchFamily.HIDE_CONTACTS_TAB).addPreference(toggle(context, Settings.ALWAYS_SHOW_DOWNLOADS_BUTTON,
                        L10n.t("Always show Downloads button"),
                        L10n.t("The Downloads button stays in the bar at the top of the chat list even when nothing is "
                                + "downloading, so your downloads are one tap away. Hide Downloads button wins.")));
            }
            if (PatchFamily.Capability.KEEP_SEARCH_FIELD.installed()) {
                on(pages, PatchFamily.HIDE_CONTACTS_TAB).addPreference(toggle(context, Settings.KEEP_SEARCH_FIELD,
                        L10n.t("Keep the search field showing"),
                        L10n.t("The search field at the top of the chat list stays in place while you scroll, and so do the "
                                + "folder tabs under it. The story bar still folds away as you scroll.")));
            }
        }
        if (build.contains(PatchFamily.PROXY_MENU)) {
            on(pages, PatchFamily.PROXY_MENU).addPreference(toggle(context, Settings.PROXY_MENU, L10n.t("Proxy in the chat list menu"),
                    PatchFamily.PROXY_MENU.coverageSummary(L10n.t("The menu at the top of the chat list always has Proxy, so your "
                            + "proxies are one tap away even where Telegram isn't blocked."))));
            if (PatchFamily.Capability.DO_NOT_DISTURB.installed()) {
                SwitchPreference dnd = toggle(context, Settings.DND_MENU, L10n.t("Do Not Disturb in the chat list menu"),
                        L10n.t("Adds Do Not Disturb to the menu at the top of the chat list. While it's on, no message "
                                + "notification shows or makes a sound, and messages still arrive. Calls ring as usual."));
                dnd.setOnPreferenceChangeListener((row, value) -> {
                    // Each change of the switch starts with Do Not Disturb off.
                    DoNotDisturb.switched();
                    return true;
                });
                on(pages, PatchFamily.PROXY_MENU).addPreference(dnd);
            }
        }
        if (build.contains(PatchFamily.FREE_PROXIES)) {
            PreferenceGroup proxies = on(pages, PatchFamily.FREE_PROXIES);
            proxies.addPreference(toggle(context, Settings.FREE_PROXIES, L10n.t("Free proxies"),
                    PatchFamily.FREE_PROXIES.coverageSummary(L10n.t("Every 6 hours, downloads a public list of proxies and "
                            + "adds the 10 fastest to Telegram's proxy list, and Telegram connects through them unless "
                            + "you use a proxy of your own. Whoever runs a proxy can see your IP address. Turning this "
                            + "off leaves them in the list."))));
            proxies.addPreference(findProxiesRow(context));
            proxies.addPreference(proxyListsRow(context));
            if (PatchFamily.Capability.PROXY_ORDER.installed()) proxies.addPreference(proxyOrderRow(context));
            if (PatchFamily.Capability.V2RAY_PROXIES.installed()) {
                SwitchPreference v2ray = toggle(context, Settings.V2RAY_PROXIES, L10n.t("V2Ray-style servers"),
                        PatchFamily.FREE_PROXIES.coverageSummary(L10n.t("Telegram connects through your own VMess, VLESS, "
                                + "Trojan and Shadowsocks servers by way of a proxy that runs inside Telegram, with one entry "
                                + "for it in Telegram's proxy list. It's used unless you use a proxy of your own. Calls don't "
                                + "go through it.")));
                v2ray.setOnPreferenceChangeListener((row, value) -> {
                    // Once the switch is saved, so the proxy reads what it says.
                    Utils.runOnMainThreadDelayed(V2RayProxies::switched, 0);
                    return true;
                });
                proxies.addPreference(v2ray);
                proxies.addPreference(v2rayLinksRow(context));
                proxies.addPreference(v2rayServerRow(context));
                V2RayProxies.watch(this);
            }
            proxies.addPreference(toggle(context, Settings.SIGN_IN_PROXY, L10n.t("Proxy button when signing in"),
                    PatchFamily.FREE_PROXIES.coverageSummary(L10n.t("The phone number screen always has the proxy "
                            + "button, so you can add a proxy before you sign in."))));
            SwitchPreference vpn = toggle(context, Settings.VPN_PROXY_OFF, L10n.t("Turn off the proxy while a VPN is on"),
                    PatchFamily.FREE_PROXIES.coverageSummary(L10n.t("While Telegram's connection goes through a VPN, the proxy "
                            + "in use is turned off, and the same proxy comes back on once the VPN is gone. If you change "
                            + "the proxy yourself in between, it stays the way you left it.")));
            vpn.setOnPreferenceChangeListener((row, value) -> {
                // Once the switch is saved, so the proxy follows what it says.
                Utils.runOnMainThreadDelayed(VpnProxy::switched, 0);
                return true;
            });
            proxies.addPreference(vpn);
            if (PatchFamily.Capability.PROXY_CHECK_ALL.installed()) {
                proxies.addPreference(toggle(context, Settings.PROXY_CHECK_ALL, L10n.t("Check all now on the proxy screen"),
                        PatchFamily.FREE_PROXIES.coverageSummary(L10n.t("Telegram's proxy screen gets a Check all now button. "
                                + "A tap has Telegram check every saved proxy again, even ones it checked in the last 2 minutes."))));
            }
            if (PatchFamily.Capability.IP_FIRST.installed()) proxies.addPreference(ipFirstRow(context));
            FreeProxies.watch(this);
        }
        if (build.contains(PatchFamily.TEST_SERVER_SIGN_IN)) {
            on(pages, PatchFamily.TEST_SERVER_SIGN_IN).addPreference(toggle(context, Settings.TEST_SERVER_SIGN_IN, L10n.t("Test server sign-in"),
                    PatchFamily.TEST_SERVER_SIGN_IN.coverageSummary(L10n.t("Signing in or adding an account shows Telegram's Test Backend box "
                            + "on the phone number screen. Tick it to sign that account in on Telegram's test servers, kept apart from "
                            + "your other accounts."))));
        }
        if (build.contains(PatchFamily.BOT_TOKEN_SIGN_IN)) {
            on(pages, PatchFamily.BOT_TOKEN_SIGN_IN).addPreference(toggle(context, Settings.BOT_TOKEN_SIGN_IN, L10n.t("Bot token sign-in"),
                    PatchFamily.BOT_TOKEN_SIGN_IN.coverageSummary(L10n.t("Signing in or adding an account shows a Sign in with a bot token "
                            + "button on the phone number screen. Paste the token from @BotFather to use that account as your bot. "
                            + "A chat shows up once someone messages the bot, without older history, and a bot has no contacts, "
                            + "stickers or folders. A bot with a webhook set, or one another program is reading, may not get its "
                            + "messages here. Turning this off only hides the button."))));
        }
    }

    /** The Conversations page: in a chat, its menus, sending, translation, hidden and kept messages. */
    private void addConversationsPage(Context context, Map<PatchFamily.Page, PreferenceCategory> pages, Set<PatchFamily> build) {
        if (build.contains(PatchFamily.HIDE_GREETING_STICKERS)) {
            on(pages, PatchFamily.HIDE_GREETING_STICKERS).addPreference(toggle(context, Settings.HIDE_GREETING_STICKERS, L10n.t("Hide greeting stickers"),
                    PatchFamily.HIDE_GREETING_STICKERS.coverageSummary(L10n.t("Empty private chats stop suggesting a sticker to say hello. Their other text and"
                            + " notices, and the sticker picker, stay."))));
        }
        if (build.contains(PatchFamily.DISABLE_CHANNEL_PULL)) {
            on(pages, PatchFamily.DISABLE_CHANNEL_PULL).addPreference(toggle(context, Settings.DISABLE_CHANNEL_PULL, L10n.t("Stop pull to next channel"),
                    L10n.t("Pulling up at the bottom of a channel only scrolls. Open the next channel from your chat list.")));
            on(pages, PatchFamily.DISABLE_CHANNEL_PULL).addPreference(toggle(context, Settings.DISABLE_TOPIC_PULL, L10n.t("Stop pull to next topic"),
                    L10n.t("Pulling up at the bottom of a forum topic only scrolls. Open the next topic from"
                            + " the topic list.")));
            if (PatchFamily.Capability.PINNED_RETURN.installed()) {
                on(pages, PatchFamily.DISABLE_CHANNEL_PULL).addPreference(toggle(context, Settings.PINNED_RETURN, L10n.t("Go back after a pinned message"),
                        L10n.t("After a tap on the pinned message bar moves the chat, Back takes you to where you were, "
                                + "once. The down button does too.")));
            }
        }
        if (build.contains(PatchFamily.NORMAL_PASTE)) {
            on(pages, PatchFamily.NORMAL_PASTE).addPreference(toggle(context, Settings.NORMAL_PASTE, L10n.t("Use normal paste"),
                    PatchFamily.NORMAL_PASTE.coverageSummary(L10n.t("Pastes text exactly as you copied it, without Telegram adding formatting, tables"
                            + " or code styling. Spaces and links stay as they were."))));
            if (PatchFamily.Capability.MENTION_BY_ID.installed()) {
                on(pages, PatchFamily.NORMAL_PASTE).addPreference(toggle(context, Settings.MENTION_BY_ID, L10n.t("Mention by ID"),
                        L10n.t("Typing @ and a user ID, or tg://user?id= and the ID, turns into a real mention. It only works "
                                + "for people this app has already seen, such as in a chat or group. Anyone else is sent as typed.")));
            }
            if (PatchFamily.Capability.TEXT_REPLACEMENTS.installed()) {
                on(pages, PatchFamily.NORMAL_PASTE).addPreference(toggle(context, Settings.TEXT_REPLACEMENTS, L10n.t("Text replacements"),
                        L10n.t("A short text from your list turns into the longer one when you type a space, a new line or "
                                + "punctuation after it in the message box or a caption. Backspace right after puts back what you typed.")));
                on(pages, PatchFamily.NORMAL_PASTE).addPreference(textReplacementsRow(context));
            }
            if (PatchFamily.Capability.LENGTH_COUNTER.installed()) {
                on(pages, PatchFamily.NORMAL_PASTE).addPreference(toggle(context, Settings.LENGTH_COUNTER, L10n.t("Count characters from the start"),
                        L10n.t("The message box and captions show how many characters you've used from the first one. "
                                + "Near the limit Telegram's own countdown takes over.")));
            }
            if (PatchFamily.Capability.MESSAGE_UNDO.installed()) {
                on(pages, PatchFamily.NORMAL_PASTE).addPreference(toggle(context, Settings.MESSAGE_UNDO, L10n.t("Undo and redo in the text menu"),
                        L10n.t("Tap the cursor or hold a word in the message box or a caption to find them. They bring back text with its "
                                + "formatting, even a message you just sent or cleared, but never in another chat.")));
            }
        }
        if (build.contains(PatchFamily.DISABLE_DOUBLE_TAP_REACTIONS)) {
            on(pages, PatchFamily.DISABLE_DOUBLE_TAP_REACTIONS).addPreference(toggle(context, Settings.DISABLE_DOUBLE_TAP_REACTIONS, L10n.t("Disable double-tap reactions"),
                    PatchFamily.DISABLE_DOUBLE_TAP_REACTIONS.coverageSummary(L10n.t("Double-tapping a message no longer adds a reaction. Scrolling, normal taps, "
                            + "selecting and the reaction menu work as before."))));
            if (PatchFamily.Capability.REACTION_ROWS.installed()) {
                on(pages, PatchFamily.DISABLE_DOUBLE_TAP_REACTIONS).addPreference(toggle(context, Settings.HIDE_REACTION_ROWS,
                        L10n.t("Hide reactions under messages"), L10n.t("The row of reactions under each message isn't drawn. "
                                + "Nothing is removed, so turn it off and they're back. Tags in Saved Messages stay.")));
            }
            if (PatchFamily.Capability.REACTION_PICKER.installed()) {
                on(pages, PatchFamily.DISABLE_DOUBLE_TAP_REACTIONS).addPreference(toggle(context, Settings.HIDE_REACTION_PICKER,
                        L10n.t("Hide the reaction picker"), L10n.t("The row of reactions at the top of the long-press menu, the "
                                + "panel it opens and the reaction bubble over a selected message are gone. The rest of the menu works as before.")));
            }
            if (PatchFamily.Capability.REACTION_CHATS.installed()) {
                on(pages, PatchFamily.DISABLE_DOUBLE_TAP_REACTIONS).addPreference(reactionChatsRow(context));
            }
            if (PatchFamily.Capability.EMOJI_PACK_NOTE.installed()) {
                on(pages, PatchFamily.DISABLE_DOUBLE_TAP_REACTIONS).addPreference(toggle(context, Settings.HIDE_EMOJI_PACK_NOTE,
                        L10n.t("Hide the emoji pack line"), L10n.t("The line at the bottom of the long-press menu that names a "
                                + "message's emoji pack is gone. The rest of the menu works as before.")));
            }
        }
        if (build.contains(PatchFamily.HIDE_TRANSLATE_BAR)) {
            on(pages, PatchFamily.HIDE_TRANSLATE_BAR).addPreference(toggle(context, Settings.HIDE_TRANSLATE_BAR, L10n.t("Hide translate bar"),
                    PatchFamily.HIDE_TRANSLATE_BAR.coverageSummary(L10n.t("Chats in another language stop showing the translate bar at the top. Translate "
                            + "moves to the chat's menu, and a chat you're translating keeps its bar."))));
            if (PatchFamily.Capability.HIDE_PINNED_BAR.installed()) {
                on(pages, PatchFamily.HIDE_TRANSLATE_BAR).addPreference(toggle(context, Settings.HIDE_PINNED_BAR,
                        L10n.t("Hide pinned message bar"), L10n.t("The bar under a chat's top bar that shows pinned messages is gone, "
                                + "along with its counter and list button. Messages stay pinned and nothing is marked as read.")));
            }
            if (PatchFamily.Capability.ALWAYS_TRANSLATE_BAR.installed()) {
                on(pages, PatchFamily.HIDE_TRANSLATE_BAR).addPreference(toggle(context, Settings.ALWAYS_SHOW_TRANSLATE_BAR,
                        L10n.t("Always show translate bar"), L10n.t("Every chat gets the translate bar, even when Telegram doesn't "
                                + "spot another language. It needs Premium or an outside translation service, and Hide translate bar wins.")));
            }
        }
        if (build.contains(PatchFamily.REVEAL_SPOILERS)) {
            on(pages, PatchFamily.REVEAL_SPOILERS).addPreference(toggle(context, Settings.REVEAL_SPOILERS, L10n.t("Reveal spoilers"),
                    PatchFamily.REVEAL_SPOILERS.coverageSummary(L10n.t("Spoiler text, photos and videos show right away without a tap. View-once media, "
                            + "sensitive content and login codes stay covered."))));
            if (PatchFamily.Capability.CHAT_REVEAL_MENU.installed()) {
                on(pages, PatchFamily.REVEAL_SPOILERS).addPreference(toggle(context, Settings.REVEAL_MENU,
                        L10n.t("Show all spoilers and quotes"), L10n.t("A chat's menu at the top gets Show all spoilers and Expand"
                                + " all quotes, for the messages loaded so far.")));
            }
            if (PatchFamily.Capability.SEARCH_HIT_QUOTES.installed()) {
                on(pages, PatchFamily.REVEAL_SPOILERS).addPreference(toggle(context, Settings.SEARCH_OPENS_QUOTES,
                        L10n.t("Open quotes on search hits"), L10n.t("When a chat search lands on a match inside a collapsed"
                                + " quote, the quote opens so the highlighted match stays in view.")));
            }
            if (PatchFamily.Capability.REVEAL_TIMED_MEDIA.installed()) {
                on(pages, PatchFamily.REVEAL_SPOILERS).addPreference(toggle(context, Settings.REVEAL_TIMED_MEDIA,
                        L10n.t("Show view-once and timed media unblurred"), L10n.t("View-once and self-destructing photos and videos"
                                + " show clearly in the chat, even with Reveal spoilers off. Tapping one still opens it the way"
                                + " Telegram does. Paid and sensitive media stay covered.")));
            }
            if (PatchFamily.Capability.FILTER_ZALGO.installed()) {
                on(pages, PatchFamily.REVEAL_SPOILERS).addPreference(toggle(context, Settings.FILTER_ZALGO, L10n.t("Filter zalgo text"),
                        L10n.t("Some messages pile marks on every letter until they run over the messages around them. This leaves the extra marks out "
                                + "and keeps normal accents. Messages you sent aren't changed. Applies to chats you open after turning it on.")));
            }
        }
        if (build.contains(PatchFamily.MY_MESSAGES)) {
            on(pages, PatchFamily.MY_MESSAGES).addPreference(toggle(context, Settings.MY_MESSAGES, L10n.t("My messages"),
                    PatchFamily.MY_MESSAGES.coverageSummary(L10n.t("A group's menu at the top gets My messages, which shows the messages "
                            + "you sent there in the chat's search."))));
            if (PatchFamily.Capability.ADMIN_TOOLS.installed()) {
                on(pages, PatchFamily.MY_MESSAGES).addPreference(toggle(context, Settings.ADMIN_TOOLS, L10n.t("Admin tools"),
                        L10n.t("A group or channel you own or manage gets Admin tools in its menu at the top. It opens Recent "
                                + "Actions, the member lists and Invite Links, as far as your rights there go.")));
            }
            if (PatchFamily.Capability.BOT_TOPICS.installed()) {
                on(pages, PatchFamily.MY_MESSAGES).addPreference(toggle(context, Settings.BOT_TOPICS, L10n.t("Open bot topics as a list"),
                        L10n.t("A bot with topics opens on the full list of them, with unread counts, times and previews. View as "
                                + "messages in the list's menu keeps that bot as a chat, and View as topics in the chat's menu "
                                + "brings the list back.")));
            }
            if (PatchFamily.Capability.FIRST_MESSAGE.installed()) {
                on(pages, PatchFamily.MY_MESSAGES).addPreference(toggle(context, Settings.FIRST_MESSAGE, L10n.t("Jump to the first message"),
                        L10n.t("A chat's menu at the top gets Jump to first message. It goes to the oldest message you can see "
                                + "there, in private chats, groups, channels and topics. Secret chats don't get it.")));
            }
            if (PatchFamily.Capability.DELETE_MINE.installed()) {
                on(pages, PatchFamily.MY_MESSAGES).addPreference(toggle(context, Settings.DELETE_MY_MESSAGES, L10n.t("Delete my messages here"),
                        L10n.t("A group's menu at the top gets Delete my messages here. It counts the messages you sent in the "
                                + "group, asks first, then deletes them for everyone, a page at a time. It ends when you tap "
                                + "Stop, or when Telegram asks it to wait.")));
            }
        }
        if (build.contains(PatchFamily.TEXT_DIRECTION)) {
            on(pages, PatchFamily.TEXT_DIRECTION).addPreference(toggle(context, Settings.TEXT_DIRECTION, L10n.t("Text direction"),
                    PatchFamily.TEXT_DIRECTION.coverageSummary(L10n.t("The message box's text menu gets Right to left and Left to right "
                            + "for the lines you selected, and Control character for invisible marks like RLM or ZWJ."))));
        }
        if (build.contains(PatchFamily.FORWARD_HIDE_SENDER)) {
            on(pages, PatchFamily.FORWARD_HIDE_SENDER).addPreference(toggle(context, Settings.FORWARD_HIDE_SENDER, L10n.t("Hide sender names when forwarding"),
                    PatchFamily.FORWARD_HIDE_SENDER.coverageSummary(L10n.t("Each new forward starts with Hide sender's name turned on, so copies arrive "
                            + "without the original author, even when you pick several chats at once. You can still turn it off in the "
                            + "forward preview, or by holding the send button in the Share sheet. Forwards to Saved Messages keep the sender."))));
        }
        if (build.contains(PatchFamily.REAR_CAMERA_FIRST)) {
            on(pages, PatchFamily.REAR_CAMERA_FIRST).addPreference(toggle(context, Settings.REAR_CAMERA_FIRST, L10n.t("Start the camera on the rear lens"),
                    PatchFamily.REAR_CAMERA_FIRST.coverageSummary(L10n.t("The camera in the attachment menu always opens on the rear lens, not the lens "
                            + "you used last. You can still flip it."))));
            if (PatchFamily.Capability.CAMERA_SHUTTER.installed()) {
                on(pages, PatchFamily.REAR_CAMERA_FIRST).addPreference(toggle(context, Settings.MUTE_CAMERA_SHUTTER,
                        L10n.t("Mute the camera shutter"), L10n.t("Photos you take with Telegram's camera, in the attachment "
                                + "menu or for a story, make no shutter sound. Phones sold where the law requires the sound "
                                + "still play it.")));
            }
        }
        if (build.contains(PatchFamily.HIDE_GALLERY_CAMERA_TILE)) {
            on(pages, PatchFamily.HIDE_GALLERY_CAMERA_TILE).addPreference(toggle(context, Settings.HIDE_GALLERY_CAMERA_TILE, L10n.t("Hide gallery camera tile"),
                    PatchFamily.HIDE_GALLERY_CAMERA_TILE.coverageSummary(L10n.t("The attachment menu's photo grid starts with your photos instead of a live "
                            + "camera tile. A chat picks this up the next time you open it."))));
        }
        if (build.contains(PatchFamily.HIDE_BLOCKED_IN_GROUPS)) {
            PreferenceCategory page = on(pages, PatchFamily.HIDE_BLOCKED_IN_GROUPS);
            page.addPreference(toggle(context, Settings.HIDE_BLOCKED_IN_GROUPS, L10n.t("Hide blocked users in groups"),
                    PatchFamily.HIDE_BLOCKED_IN_GROUPS.coverageSummary(L10n.t("Messages from people you've blocked are left out of groups and supergroups you "
                            + "open, and don't notify you. Nothing is deleted. Private chats and channel posts stay as they are."))));
            // People go on the ignore list from their profile's menu, which only Show user and chat IDs adds to.
            if (PatchFamily.Capability.PROFILE_LOCAL_IDS.installed()) {
                page.addPreference(toggle(context, Settings.IGNORE_LIST, L10n.t("Ignore list for groups"),
                        PatchFamily.HIDE_BLOCKED_IN_GROUPS.coverageSummary(L10n.t("A person's profile menu gets Ignore in groups, and a "
                                + "long press on their picture in a group can ignore them there alone. What they write in groups and "
                                + "supergroups is left out, with their media, joins, quotes in replies, reactions and typing, and it "
                                + "doesn't notify you. Nobody is blocked or told, and the list stays on this phone."))));
                page.addPreference(ignoredUsersRow(context));
            }
            if (PatchFamily.Capability.HIDDEN_REPLIES.installed()) {
                page.addPreference(toggle(context, Settings.HIDE_BLOCKED_REPLIES, L10n.t("Hide replies to hidden people"),
                        L10n.t("What others in a group write in reply to someone left out is left out too, and doesn't "
                                + "notify you. Your own messages stay. A reply can still show while this phone hasn't "
                                + "loaded the message it answers.")));
            }
            if (PatchFamily.Capability.UNBLOCK_ALL.installed()) {
                page.addPreference(toggle(context, Settings.UNBLOCK_ALL, L10n.t("Unblock all button"),
                        L10n.t("Telegram's list of blocked users gets an Unblock all button. It counts them, asks first, then "
                                + "unblocks them one at a time. It ends when you tap Stop, or when Telegram asks it to wait.")));
            }
        }
        if (build.contains(PatchFamily.HIDE_BY_KEYWORD)) {
            PreferenceCategory page = on(pages, PatchFamily.HIDE_BY_KEYWORD);
            page.addPreference(toggle(context, Settings.HIDE_BY_KEYWORD, L10n.t("Hide messages by keyword"),
                    PatchFamily.HIDE_BY_KEYWORD.coverageSummary(L10n.t("Messages in groups and channels that match one of your "
                            + "filters are left out when you open the chat. Private chats and your own messages stay as they "
                            + "are. Nothing is deleted, and your filters stay on this phone."))));
            page.addPreference(filtersRow(context, Settings.MESSAGE_FILTERS_GROUPS, FilterEditor.GROUPS,
                    L10n.t("Filters for groups")));
            page.addPreference(filtersRow(context, Settings.MESSAGE_FILTERS_CHANNELS, FilterEditor.CHANNELS,
                    L10n.t("Filters for channels")));
        }
        if (build.contains(PatchFamily.MESSAGE_MENU_REPEAT)) {
            on(pages, PatchFamily.MESSAGE_MENU_REPEAT).addPreference(toggle(context, Settings.MESSAGE_MENU_REPEAT, L10n.t("Add Repeat to the message menu"),
                    PatchFamily.MESSAGE_MENU_REPEAT.coverageSummary(L10n.t("Adds Repeat under Forward in a message's menu. It sends the same "
                            + "message again to the chat. Not shown in protected or secret chats."))));
            on(pages, PatchFamily.MESSAGE_MENU_REPEAT).addPreference(toggle(context, Settings.MESSAGE_MENU_COPY_PHOTO, L10n.t("Add Copy photo to the message menu"),
                    PatchFamily.MESSAGE_MENU_REPEAT.coverageSummary(L10n.t("Adds Copy photo to a downloaded photo's menu, so you can paste "
                            + "the picture into another app. Not shown in protected or secret chats."))));
            on(pages, PatchFamily.MESSAGE_MENU_REPEAT).addPreference(toggle(context, Settings.MESSAGE_MENU_DETAILS, L10n.t("Add Message details to the message menu"),
                    PatchFamily.MESSAGE_MENU_REPEAT.coverageSummary(L10n.t("Adds Message details to a message's menu. It shows IDs, send and "
                            + "edit times, where it was forwarded from, and file info."))));
            on(pages, PatchFamily.MESSAGE_MENU_REPEAT).addPreference(toggle(context, Settings.MESSAGE_MENU_QUICK_FORWARD, L10n.t("Add Quick forward to the message menu"),
                    PatchFamily.MESSAGE_MENU_REPEAT.coverageSummary(L10n.t("Adds Quick forward to a message's menu. One tap sends it to Saved"
                            + " Messages or a recent chat. Not in protected or secret chats."))));
            on(pages, PatchFamily.MESSAGE_MENU_REPEAT).addPreference(toggle(context, Settings.MESSAGE_MENU_COPY_PROTECTED, L10n.t("Copy text from chats that don't allow saving"),
                    PatchFamily.MESSAGE_MENU_REPEAT.coverageSummary(PatchFamily.Capability.COPY_SELECTION.installed()
                            ? L10n.t("Puts Copy back in the menu of a message in a chat that doesn't allow saving, and lets you copy "
                                    + "selected text there. Secret chats stay as they are.")
                            : L10n.t("Puts Copy back in the menu of a message in a chat that doesn't allow saving. Secret chats stay "
                                    + "as they are."))));
            if (PatchFamily.Capability.SCREENSHOTS.installed()) {
                on(pages, PatchFamily.MESSAGE_MENU_REPEAT).addPreference(toggle(context, Settings.ALLOW_SCREENSHOTS, L10n.t("Allow screenshots in chats that don't allow saving"),
                        PatchFamily.MESSAGE_MENU_REPEAT.coverageSummary(L10n.t("Screenshots and screen recording work in those chats, their photos, profiles "
                                + "and stories. Telegram doesn't tell anyone. Secret chats need Also allow screenshots in secret chats. "
                                + "View-once media and the passcode screen stay blocked."))));
                on(pages, PatchFamily.MESSAGE_MENU_REPEAT).addPreference(toggle(context, Settings.SECRET_CHAT_SCREENSHOTS, L10n.t("Also allow screenshots in secret chats"),
                        PatchFamily.MESSAGE_MENU_REPEAT.coverageSummary(L10n.t("Works with Allow screenshots in chats that don't allow saving on. "
                                + "Secret chats, their photos and profiles can be captured too. Telegram tells the other person when you take one, "
                                + "unless Suppress screenshot notification is on. Their view-once media stays blocked."))));
                if (PatchFamily.Capability.TIMED_SCREENSHOTS.installed()) {
                    on(pages, PatchFamily.MESSAGE_MENU_REPEAT).addPreference(toggle(context, Settings.TIMED_MEDIA_SCREENSHOTS, L10n.t("Also allow screenshots of view-once and timed media"),
                            PatchFamily.MESSAGE_MENU_REPEAT.coverageSummary(L10n.t("Works with Allow screenshots in chats that don't allow saving on. "
                                    + "The screen that opens view-once and self-destructing photos and videos can be captured too. "
                                    + "In a secret chat it also needs Also allow screenshots in secret chats, and Telegram tells the other "
                                    + "person unless Suppress screenshot notification is on."))));
                }
            }
            on(pages, PatchFamily.MESSAGE_MENU_REPEAT).addPreference(toggle(context, Settings.MESSAGE_MENU_SAVE_PROTECTED, L10n.t("Add Save to Downloads to the message menu"),
                    PatchFamily.MESSAGE_MENU_REPEAT.coverageSummary(L10n.t("Adds Save to Downloads to a downloaded photo, video, file or song "
                            + "in a chat that doesn't allow saving. Nothing is copied until you tap it."))));
            on(pages, PatchFamily.MESSAGE_MENU_REPEAT).addPreference(toggle(context, Settings.MESSAGE_MENU_FORWARD_COPY, L10n.t("Add Forward as copy to the message menu"),
                    PatchFamily.MESSAGE_MENU_REPEAT.coverageSummary(L10n.t("Adds Forward as copy to a message in a chat that doesn't allow forwarding. "
                            + "Pick a chat and the message's text, or its downloaded photo or file, is sent there as a new message."))));
            on(pages, PatchFamily.MESSAGE_MENU_REPEAT).addPreference(toggle(context, Settings.MESSAGE_MENU_FAST_FORWARD, L10n.t("Add Fast forward to the message menu"),
                    PatchFamily.MESSAGE_MENU_REPEAT.coverageSummary(L10n.t("Adds Fast forward to a message you can forward. Pick without the sender's name, without the caption, or both, then pick a chat."))));
            on(pages, PatchFamily.MESSAGE_MENU_REPEAT).addPreference(toggle(context, Settings.MESSAGE_MENU_FORWARD_SAVED, L10n.t("Add Forward to Saved Messages to the message menu"),
                    PatchFamily.MESSAGE_MENU_REPEAT.coverageSummary(L10n.t("Adds Forward to Saved Messages to a message you can forward. Pick as is, without the sender's name, without the caption, or both, and it lands in your Saved Messages at once."))));
            on(pages, PatchFamily.MESSAGE_MENU_REPEAT).addPreference(toggle(context, Settings.MESSAGE_MENU_PLAIN_FORWARD, L10n.t("Add Forward as plain text to the message menu"),
                    PatchFamily.MESSAGE_MENU_REPEAT.coverageSummary(L10n.t("Adds Forward as plain text to a message you can forward. Pick a chat and its text is sent there "
                            + "as a new message, with no formatting or sender name. Custom emoji become regular ones."))));
            on(pages, PatchFamily.MESSAGE_MENU_REPEAT).addPreference(toggle(context, Settings.MESSAGE_MENU_SAVE_COVER, L10n.t("Add Save video cover to the message menu"),
                    PatchFamily.MESSAGE_MENU_REPEAT.coverageSummary(L10n.t("Adds Save video cover to a video message. The biggest cover or thumbnail Telegram has goes to Pictures, fetched first if it is not on the phone yet."))));
            on(pages, PatchFamily.MESSAGE_MENU_REPEAT).addPreference(toggle(context, Settings.MESSAGE_MENU_SAVE_ART, L10n.t("Add Save album art to the message menu"),
                    PatchFamily.MESSAGE_MENU_REPEAT.coverageSummary(L10n.t("Adds Save album art to a song that has art, inside the file or on Telegram. The picture goes to Pictures."))));
            on(pages, PatchFamily.MESSAGE_MENU_REPEAT).addPreference(toggle(context, Settings.MESSAGE_MENU_CLEAR_CACHE, L10n.t("Add Clear from cache to the message menu"),
                    PatchFamily.MESSAGE_MENU_REPEAT.coverageSummary(L10n.t("Adds Clear from cache to a video or file message. It stops a running download, deletes what Telegram kept of it and brings the download arrow back. Saved copies in Downloads or Pictures stay."))));
            if (PatchFamily.Capability.HIDE_FOR_ME.installed()) {
                on(pages, PatchFamily.MESSAGE_MENU_REPEAT).addPreference(toggle(context, Settings.MESSAGE_MENU_HIDE, L10n.t("Add Hide for me to the message menu"),
                        L10n.t("Adds Hide for me to a message. It leaves the chat on this phone only, with nothing sent to Telegram, "
                                + "so everyone else still sees it. Turn this off and hidden messages show again.")));
                on(pages, PatchFamily.MESSAGE_MENU_REPEAT).addPreference(showHiddenRow(context));
                // The items read the message through View JSON's stub and leave it out through Hide for me's.
                if (PatchFamily.Capability.VIEW_JSON.installed()) {
                    on(pages, PatchFamily.MESSAGE_MENU_REPEAT).addPreference(toggle(context, Settings.HIDE_PICKED,
                            L10n.t("Hide stickers and forwards you pick"),
                            L10n.t("A message's menu in groups and channels gets Hide this sticker, GIF or media, Hide this sticker "
                                    + "pack and Hide forwards from this source. What you pick is left out of every group and channel on "
                                    + "this phone, from the next time a chat opens. Your own messages stay, and nothing is sent to Telegram.")));
                    on(pages, PatchFamily.MESSAGE_MENU_REPEAT).addPreference(pickedFiltersRow(context));
                }
                if (build.contains(PatchFamily.KEEP_DELETED_MESSAGES)) {
                    on(pages, PatchFamily.MESSAGE_MENU_REPEAT).addPreference(toggle(context, Settings.MESSAGE_MENU_DELETE_FOR_THEM,
                            L10n.t("Add Delete for them to the message menu"),
                            L10n.t("Adds Delete for them to your own messages in chats and groups. It deletes the message for everyone else "
                                    + "and keeps it on this phone, marked deleted. Clear kept messages removes it here too.")));
                }
            }
            // What it adds is a filter, so it needs the patch that reads them.
            if (build.contains(PatchFamily.HIDE_BY_KEYWORD)) {
                on(pages, PatchFamily.MESSAGE_MENU_REPEAT).addPreference(toggle(context, Settings.MESSAGE_MENU_ADD_FILTER,
                        L10n.t("Add Filter these words to the message menu"),
                        L10n.t("Adds Filter these words to other people's messages in groups and channels. Keep the part you don't "
                                + "want to see again, and it joins your keyword filters. Works with Hide messages by keyword on.")));
            }
            if (PatchFamily.Capability.ALSO_DELETE_CHECKED.installed()) {
                on(pages, PatchFamily.MESSAGE_MENU_REPEAT).addPreference(toggle(context, Settings.ALSO_DELETE_CHECKED,
                        L10n.t("Check Also delete for by default"),
                        L10n.t("When you delete messages in a chat with a person, Telegram's Also delete for box starts checked, "
                                + "so they're deleted for both of you. Uncheck it to delete them just for you.")));
            }
            if (PatchFamily.Capability.RELOAD_MESSAGE.installed()) {
                on(pages, PatchFamily.MESSAGE_MENU_REPEAT).addPreference(toggle(context, Settings.MESSAGE_MENU_RELOAD,
                        L10n.t("Add Reload this message to the message menu"),
                        L10n.t("Asks Telegram for a message again, so an edit, view count or reactions the app missed show up. "
                                + "It marks nothing read. If the message was deleted, you're told and it stays as it is. Not in secret chats.")));
            }
            if (PatchFamily.Capability.BOOKMARKS.installed()) {
                on(pages, PatchFamily.MESSAGE_MENU_REPEAT).addPreference(toggle(context, Settings.MESSAGE_MENU_BOOKMARKS,
                        L10n.t("Add Bookmark to the message menu"),
                        L10n.t("Adds Bookmark to any message, post, photo, video or file. Bookmarks stay on this phone only. "
                                + "Tap one on the Bookmarks page to open its chat at that message.")));
                on(pages, PatchFamily.MESSAGE_MENU_REPEAT).addPreference(bookmarksRow(context));
            }
            if (PatchFamily.Capability.REMIND_ME.installed()) {
                on(pages, PatchFamily.MESSAGE_MENU_REPEAT).addPreference(toggle(context, Settings.MESSAGE_MENU_REMIND,
                        L10n.t("Add Remind me to the message menu"),
                        L10n.t("Pick a time, and Telegram sends the message to your Saved Messages then, as one of its scheduled "
                                + "messages. From a group or channel that doesn't allow saving, only a link is sent. Secret chats "
                                + "don't have it.")));
            }
            if (PatchFamily.Capability.MESSAGE_HISTORY.installed()) {
                on(pages, PatchFamily.MESSAGE_MENU_REPEAT).addPreference(toggle(context, Settings.MESSAGE_MENU_HISTORY,
                        L10n.t("Add Message history to the message menu"),
                        L10n.t("Opens Telegram's search in the chat with the message's sender already picked, so you see "
                                + "everything they sent there. Works on your own messages and on posts sent as a channel. "
                                + "Secret chats, Saved Messages and channel posts don't have it.")));
            }
            if (PatchFamily.Capability.PHOTO_EDIT.installed()) {
                on(pages, PatchFamily.MESSAGE_MENU_REPEAT).addPreference(toggle(context, Settings.MESSAGE_MENU_EDIT_COPY,
                        L10n.t("Add Edit a copy to the message menu"),
                        L10n.t("Opens a photo from a chat in Telegram's photo editor, where you can draw, add text or blur parts. "
                                + "Sending it sends the edited copy to the chat. The photo in the chat stays as it was.")));
            }
            if (PatchFamily.Capability.READ_AS_TEXT.installed()) {
                on(pages, PatchFamily.MESSAGE_MENU_REPEAT).addPreference(toggle(context, Settings.MESSAGE_MENU_READ_AS_TEXT,
                        L10n.t("Add Read as text to the message menu"),
                        L10n.t("Adds Read as text to a downloaded voice message or round video. The phone's own offline speech recognizer "
                                + "writes it out, and the text shows under the message. Nothing is sent, and the texts stay on this phone "
                                + "for 90 days. Needs Android 13 or newer.")));
                if (PatchFamily.Capability.ASSISTANT.installed()) {
                    on(pages, PatchFamily.MESSAGE_MENU_REPEAT).addPreference(toggle(context, Settings.READ_AS_TEXT_SERVICE,
                            L10n.t("Read voice messages with your AI service"),
                            L10n.t("Read as text sends the sound to a service you set up under Assistant service, so it works on any phone "
                                    + "and in more languages. Give the service a model for voice messages first. Of a round video only the "
                                    + "sound goes. Secret chats and chats that don't allow saving are still read on the phone.")));
                }
            }
            if (PatchFamily.Capability.LINK_PREVIEW_PHOTO.installed()) {
                on(pages, PatchFamily.MESSAGE_MENU_REPEAT).addPreference(toggle(context, Settings.LINK_PREVIEW_PHOTO,
                        L10n.t("Add Send photo to the link preview menu"),
                        L10n.t("When the link preview above the message box has a picture, its menu gets Send photo. The picture "
                                + "goes to the chat with what you typed as its caption, and the preview is removed. Text too long for "
                                + "a caption stays in the box.")));
            }
            if (PatchFamily.Capability.VIEW_JSON.installed()) {
                on(pages, PatchFamily.MESSAGE_MENU_REPEAT).addPreference(toggle(context, Settings.VIEW_JSON,
                        L10n.t("Add View JSON to message and profile menus"),
                        L10n.t("A message's menu gets View JSON, and so does the menu on a person's, bot's, group's or channel's profile when "
                                + "Show user and chat IDs is in. It shows the Telegram data this phone holds for it, IDs, flags, entities, "
                                + "media and rights included, with a search box, Copy and Share as a .json file.")));
            }
            if (PatchFamily.Capability.ASSISTANT.installed()) {
                on(pages, PatchFamily.MESSAGE_MENU_REPEAT).addPreference(toggle(context, Settings.MESSAGE_MENU_ASSISTANT,
                        L10n.t("Add Ask assistant to the message menu"),
                        L10n.t("Runs a prompt like Summarize, Explain or Fact-check on a message, or on several you select. The text goes to the "
                                + "service you set up below and nowhere else. Only you see the answer, and you can copy it or put it in the "
                                + "message box. Not in secret chats.")));
                on(pages, PatchFamily.MESSAGE_MENU_REPEAT).addPreference(assistantServiceRow(context));
                on(pages, PatchFamily.MESSAGE_MENU_REPEAT).addPreference(assistantPromptsRow(context));
                on(pages, PatchFamily.MESSAGE_MENU_REPEAT).addPreference(toggle(context, Settings.MESSAGE_MENU_ASSISTANT_FILES,
                        L10n.t("Let Ask assistant see pictures and files"),
                        L10n.t("Photos and text files like .txt, .csv or .json go to your service with the text when you tap a prompt. Up to 10 "
                                + "pictures at a time, made smaller first and without their location and camera details. Your model has to be one "
                                + "that reads pictures. View-once and timed media never goes.")));
                // The item sits in the long press menu, which Hide folder tab counters hooks.
                if (PatchFamily.Capability.ASSISTANT_UNREAD.installed() && PatchFamily.Capability.CHAT_LIST_MENU.installed()) {
                    on(pages, PatchFamily.MESSAGE_MENU_REPEAT).addPreference(toggle(context, Settings.MESSAGE_MENU_ASSISTANT_UNREAD,
                            L10n.t("Ask assistant about unread messages"),
                            L10n.t("Long press a chat in the chat list, tap the three dots and pick Ask assistant. The text of its unread "
                                    + "messages goes to your service, the newest first when not all of it fits, and the chat stays unread. Not in "
                                    + "secret chats, groups with topics or chats that don't allow saving.")));
                }
            }
            if (PatchFamily.Capability.MESSAGE_COMBINE.installed()) {
                on(pages, PatchFamily.MESSAGE_MENU_REPEAT).addPreference(toggle(context, Settings.MESSAGE_COMBINE,
                        L10n.t("Add Combine to the selection bar"),
                        L10n.t("Puts the text of the messages you select in the message box as one draft, oldest first and each on its own "
                                + "line, after anything you typed. Nothing is sent or deleted. Not in secret chats.")));
            }
            if (PatchFamily.Capability.VIEW_THREAD.installed()) {
                on(pages, PatchFamily.MESSAGE_MENU_REPEAT).addPreference(toggle(context, Settings.MESSAGE_MENU_VIEW_THREAD,
                        L10n.t("Add View Thread to replies in every group"),
                        L10n.t("In a group with no linked channel, Telegram only opens a reply thread from its first message. This puts "
                                + "Telegram's own View Thread in the menu of every reply as well, opening that same thread.")));
            }
            if (PatchFamily.Capability.MENU_GROUP.installed()) {
                on(pages, PatchFamily.MESSAGE_MENU_REPEAT).addPreference(toggle(context, Settings.MESSAGE_MENU_GROUP,
                        L10n.t("Group HushTelegram's items under More"),
                        L10n.t("Keeps a message's menu short. The items HushTelegram adds go on a second page that one More row opens. "
                                + "Telegram's own items stay where they are, and a single added item stays in the menu.")));
            }
            if (PatchFamily.Capability.CHAT_BUTTONS.installed()) {
                on(pages, PatchFamily.MESSAGE_MENU_REPEAT).addPreference(toggle(context, Settings.CHAT_SEARCH_BUTTON,
                        L10n.t("Floating Search button in chats"),
                        L10n.t("A small round button on the right, just above the message field, that opens Telegram's search in the open chat. "
                                + "It sits above Telegram's own round buttons and steps aside while you type, select messages or search.")));
                on(pages, PatchFamily.MESSAGE_MENU_REPEAT).addPreference(toggle(context, Settings.CHAT_MEDIA_BUTTON,
                        L10n.t("Floating Media button in chats"),
                        L10n.t("A small round button above the message field that opens Telegram's shared media screen for the open chat. "
                                + "It sits with the Search button and steps aside while you type, select messages or search.")));
            }
            if (PatchFamily.Capability.SELECT_BETWEEN.installed()) {
                on(pages, PatchFamily.MESSAGE_MENU_REPEAT).addPreference(toggle(context, Settings.SELECT_BETWEEN, L10n.t("Select between"),
                        L10n.t("Adds a Select between button to the bar that shows while you pick messages. It selects everything between the first and"
                                + " last one you picked. Pick one past the end and the gap fills in.")));
            }
            if (PatchFamily.Capability.SELECTION_SCREENSHOT.installed()) {
                on(pages, PatchFamily.MESSAGE_MENU_REPEAT).addPreference(toggle(context, Settings.SELECTION_SCREENSHOT,
                        L10n.t("Screenshot selected messages"),
                        L10n.t("Adds a Screenshot button to the bar that shows while you pick messages. It saves a picture of them as the chat"
                                + " shows them, background, dates and times included, to Pictures/Telegram.")));
            }
            if (PatchFamily.Capability.SELECTION_REDACTION.installed()) {
                on(pages, PatchFamily.MESSAGE_MENU_REPEAT).addPreference(toggle(context, Settings.SELECTION_REDACTION,
                        L10n.t("Hide names and photos in the screenshot"),
                        L10n.t("The saved picture shows Person 1, Person 2 and Me instead of names, and plain circles instead of profile photos."
                                + " Phone numbers and usernames are blocked out. The chat itself doesn't change. Works while Screenshot selected"
                                + " messages is on.")));
            }
            if (PatchFamily.Capability.SELECT_ALL.installed() || PatchFamily.Capability.SHARED_MEDIA_SELECT_ALL.installed()) {
                on(pages, PatchFamily.MESSAGE_MENU_REPEAT).addPreference(toggle(context, Settings.SELECT_ALL, L10n.t("Select all"),
                        L10n.t("Adds a Select all button to the bar that shows while you pick messages, in chats and in a chat's shared media."
                                + " It selects everything loaded, newest first, up to Telegram's limit of 100.")));
            }
            if (PatchFamily.Capability.SELECTION_HIDE.installed()) {
                on(pages, PatchFamily.MESSAGE_MENU_REPEAT).addPreference(toggle(context, Settings.SELECTION_HIDE, L10n.t("Hide selected messages"),
                        L10n.t("Adds a Hide for me button to the bar that shows while you pick messages. Everything you picked leaves the chat"
                                + " on this phone at once, with nothing sent to Telegram. Works while Add Hide for me to the message menu is on.")));
            }
        }
        if (build.contains(PatchFamily.KEEP_DELETED_MESSAGES)) {
            on(pages, PatchFamily.KEEP_DELETED_MESSAGES).addPreference(toggle(context, Settings.KEEP_DELETED_MESSAGES, L10n.t("Keep deleted messages"),
                    PatchFamily.KEEP_DELETED_MESSAGES.coverageSummary(L10n.t("Messages others delete stay in your chat on this phone, marked deleted next to "
                            + "the time. Your own deletes and disappearing messages work as usual."))));
            if (PatchFamily.Capability.RED_DELETED_LABEL.installed()) {
                on(pages, PatchFamily.KEEP_DELETED_MESSAGES).addPreference(toggle(context, Settings.RED_DELETED_LABEL,
                        L10n.t("Show deleted in red"), L10n.t("The deleted label next to a kept message's time turns red, so"
                                + " it stands out in the chat. Works with Keep deleted messages on.")));
            }
            if (PatchFamily.Capability.FADE_DELETED.installed()) {
                on(pages, PatchFamily.KEEP_DELETED_MESSAGES).addPreference(toggle(context, Settings.FADE_DELETED,
                        L10n.t("Fade deleted messages"), L10n.t("A kept message's whole bubble shows at half strength, so you can"
                                + " tell it apart at a glance. A chat that's open changes once you open it again. Works with Keep"
                                + " deleted messages on.")));
            }
            on(pages, PatchFamily.KEEP_DELETED_MESSAGES).addPreference(markRow(context, MarkEditor.DELETED_KEY, Settings.DELETED_MARK));
            if (PatchFamily.Capability.EDITED_MARK.installed()) {
                on(pages, PatchFamily.KEEP_DELETED_MESSAGES).addPreference(markRow(context, MarkEditor.EDITED_KEY, Settings.EDITED_MARK));
            }
            on(pages, PatchFamily.KEEP_DELETED_MESSAGES).addPreference(clearKeptRow(context));
            on(pages, PatchFamily.KEEP_DELETED_MESSAGES).addPreference(keptDaysRow(context));
            on(pages, PatchFamily.KEEP_DELETED_MESSAGES).addPreference(toggle(context, Settings.KEEP_OWN_DELETED,
                    L10n.t("Keep my messages too"), L10n.t("When someone deletes a whole chat for both of you, your own messages"
                            + " stay here along with theirs. So do messages you delete on another of your devices. Works with Keep"
                            + " deleted messages on.")));
            if (PatchFamily.Capability.SKIP_BOTS.installed()) {
                on(pages, PatchFamily.KEEP_DELETED_MESSAGES).addPreference(toggle(context, Settings.KEEP_DELETED_SKIP_BOTS,
                        L10n.t("Leave out messages from bots"), L10n.t("A message a bot sent goes when it's deleted, the way Telegram"
                                + " does it. Bots often clean up after themselves, so this keeps those out of your chats. Messages"
                                + " already kept stay. Works with Keep deleted messages on.")));
            }
            // The earlier text shows in Message details, which the message menu patch adds.
            if (PatchFamily.Capability.EDIT_HISTORY.installed()) {
                on(pages, PatchFamily.KEEP_DELETED_MESSAGES).addPreference(toggle(context, Settings.KEEP_EDIT_HISTORY,
                        L10n.t("Keep edit history"), editHistoryHelp()));
                on(pages, PatchFamily.KEEP_DELETED_MESSAGES).addPreference(choiceRow(context, EDIT_MEDIA_ROW,
                        L10n.t("Replaced media to keep"), editMediaSummary(), this::showEditMedia));
                on(pages, PatchFamily.KEEP_DELETED_MESSAGES).addPreference(choiceRow(context, EDIT_KINDS_ROW,
                        L10n.t("Where to keep edits"), editKindsSummary(), this::showEditKinds));
                boolean chats = PatchFamily.Capability.HIDDEN_CHATS.installed();
                if (chats) {
                    on(pages, PatchFamily.KEEP_DELETED_MESSAGES).addPreference(chatsRow(context, EDITS_KEPT_ROW,
                            L10n.t("Always keep edits in"), PickedChats.EDITS_KEPT));
                    on(pages, PatchFamily.KEEP_DELETED_MESSAGES).addPreference(chatsRow(context, EDITS_LEFT_OUT_ROW,
                            L10n.t("Never keep edits in"), PickedChats.EDITS_LEFT_OUT));
                }
                on(pages, PatchFamily.KEEP_DELETED_MESSAGES).addPreference(choiceRow(context, EDIT_HOURS_ROW,
                        L10n.t("Remove edit history after"), editHoursSummary(), this::showEditHours));
                if (chats) {
                    on(pages, PatchFamily.KEEP_DELETED_MESSAGES).addPreference(chatsRow(context, EDITS_FOREVER_ROW,
                            L10n.t("Never remove edits from"), PickedChats.EDITS_FOREVER));
                }
                on(pages, PatchFamily.KEEP_DELETED_MESSAGES).addPreference(clearEditsRow(context));
            }
            if (PatchFamily.Capability.TIMED_MEDIA.installed()) {
                on(pages, PatchFamily.KEEP_DELETED_MESSAGES).addPreference(toggle(context, Settings.KEEP_TIMED_MEDIA,
                        L10n.t("Keep view-once and timed media"), L10n.t("View-once and timed photos, videos and voice messages"
                                + " someone sends you stay in the chat after you open them, with no timer. The sender doesn't"
                                + " see them opened. Secret chats work as usual.")));
                // Off by default: it lets the sender see kept media opened (#82). Its title names the
                // media, since search results show it away from the switch above.
                on(pages, PatchFamily.KEEP_DELETED_MESSAGES).addPreference(toggle(context, Settings.KEEP_TIMED_OPENED,
                        L10n.t("Mark kept media opened with your read receipts"), L10n.t("Opening kept media tells the sender it was"
                                + " opened whenever your read receipts go out, so it's gone for them as usual. Your copy stays."
                                + " Mark as opened also sends that message's read receipt when Ghost mode holds it back.")));
            }
            if (PatchFamily.Capability.SECRET_TIMED.installed()) {
                String secretSummary = L10n.t("Messages, photos and videos in secret chats"
                        + " stay on this phone when their self-destruct timer runs out. The other person's copy still"
                        + " disappears on their own timer, and they aren't told.");
                if (PatchFamily.Capability.SECRET_DELETES.installed() && PatchFamily.Capability.SECRET_HISTORY.installed()
                        && PatchFamily.Capability.SECRET_CLEARED.installed()) {
                    // With all three below kept, one pair of sentences names the page once instead of four that each
                    // open with it (device pass, 2026-12-30). A build missing one keeps the sentences it has.
                    secretSummary += " " + L10n.t("With Keep deleted messages on, a message whose timer ran out is marked"
                            + " deleted, and one the other person deletes stays too, marked deleted. A secret chat they"
                            + " delete stays in your chats with its messages, and if they clear its history for both of you,"
                            + " its messages stay, marked deleted.");
                } else {
                    secretSummary += " " + L10n.t("With Keep deleted messages on, a message whose timer ran out is marked"
                            + " deleted.");
                    // The other person's deletes in a secret chat are held only where the patch found them (#120).
                    if (PatchFamily.Capability.SECRET_DELETES.installed()) {
                        secretSummary += " " + L10n.t("With Keep deleted messages on, a message the other person deletes"
                                + " in a secret chat stays too, marked deleted.");
                    }
                    // So is a whole secret chat they delete for both of you, where the patch found it (#82).
                    if (PatchFamily.Capability.SECRET_HISTORY.installed()) {
                        secretSummary += " " + L10n.t("With Keep deleted messages on, a secret chat the other person"
                                + " deletes stays in your chats with its messages.");
                    }
                    // And a secret chat's history they clear for both of you, where the patch found it (#82).
                    if (PatchFamily.Capability.SECRET_CLEARED.installed()) {
                        secretSummary += " " + L10n.t("With Keep deleted messages on, a secret chat's messages stay,"
                                + " marked deleted, when the other person clears its history for both of you.");
                    }
                }
                on(pages, PatchFamily.KEEP_DELETED_MESSAGES).addPreference(toggle(context, Settings.KEEP_SECRET_TIMED,
                        L10n.t("Keep self-destructing secret chat messages"), secretSummary));
            }
            if (PatchFamily.Capability.REMOVED_CHATS.installed()) {
                on(pages, PatchFamily.KEEP_DELETED_MESSAGES).addPreference(toggle(context, Settings.KEEP_REMOVED_CHATS,
                        L10n.t("Keep chats you're removed from"), L10n.t("When a group or channel removes or bans you, it"
                                + " stays in your chats with what this phone saved, and you can still open and scroll it."
                                + " Delete it from the chat list to let it go.")));
            }
        }
        if (build.contains(PatchFamily.ASK_BEFORE_STICKER)) {
            on(pages, PatchFamily.ASK_BEFORE_STICKER).addPreference(toggle(context, Settings.ASK_BEFORE_STICKER, L10n.t("Ask before sending a sticker"),
                    PatchFamily.ASK_BEFORE_STICKER.coverageSummary(L10n.t("Asks Send or Cancel before a sticker you tap goes into a chat. Cancel drops it. "
                            + "Scheduled stickers go out without asking."))));
            on(pages, PatchFamily.ASK_BEFORE_STICKER).addPreference(toggle(context, Settings.ASK_BEFORE_GIF, L10n.t("Ask before sending a GIF"),
                    PatchFamily.ASK_BEFORE_STICKER.coverageSummary(L10n.t("Asks Send or Cancel before a GIF you tap goes into a chat. Cancel drops it. "
                            + "Scheduled GIFs go out without asking."))));
            on(pages, PatchFamily.ASK_BEFORE_STICKER).addPreference(toggle(context, Settings.ASK_BEFORE_VOICE_VIDEO, L10n.t("Ask before sending a voice message"),
                    PatchFamily.ASK_BEFORE_STICKER.coverageSummary(L10n.t("Asks Send or Cancel before a voice message you recorded goes out. "
                            + "The recording pauses first, and Cancel leaves it paused, ready to play, delete or send."))));
            on(pages, PatchFamily.ASK_BEFORE_STICKER).addPreference(toggle(context, Settings.ASK_BEFORE_ROUND_VIDEO, L10n.t("Ask before sending a round video message"),
                    PatchFamily.ASK_BEFORE_STICKER.coverageSummary(L10n.t("Asks Send or Cancel before a round video message you recorded goes out. "
                            + "The recording pauses first, and Cancel leaves it paused, ready to play, delete or send."))));
            if (PatchFamily.Capability.HIDE_RECORD.installed()) {
                on(pages, PatchFamily.ASK_BEFORE_STICKER).addPreference(toggle(context, Settings.HIDE_RECORD_BUTTON, L10n.t("Hide the record button"),
                        PatchFamily.ASK_BEFORE_STICKER.coverageSummary(L10n.t("The microphone and camera button in a chat's message box goes away, so "
                                + "no voice or round video message starts by accident. Typing still brings up Send, and attachments work as before."))));
            }
            if (PatchFamily.Capability.VOICE_ONLY.installed()) {
                on(pages, PatchFamily.ASK_BEFORE_STICKER).addPreference(toggle(context, Settings.RECORD_VOICE_ONLY, L10n.t("Record voice messages only"),
                        PatchFamily.ASK_BEFORE_STICKER.coverageSummary(L10n.t("The record button in a chat's message box stays a microphone. A tap "
                                + "no longer switches it to round video. Applies to chats you open after turning it on."))));
            }
            if (PatchFamily.Capability.ROUND_ONLY.installed()) {
                on(pages, PatchFamily.ASK_BEFORE_STICKER).addPreference(toggle(context, Settings.RECORD_ROUND_ONLY, L10n.t("Record round video messages only"),
                        PatchFamily.ASK_BEFORE_STICKER.coverageSummary(L10n.t("The record button in a chat's message box opens on round video, and holding "
                                + "it never records a voice message. Applies to chats you open after turning it on."))));
            }
            if (PatchFamily.Capability.ASK_TEXT.installed()) {
                on(pages, PatchFamily.ASK_BEFORE_STICKER).addPreference(toggle(context, Settings.ASK_BEFORE_MESSAGE, L10n.t("Ask before sending a message"),
                        PatchFamily.ASK_BEFORE_STICKER.coverageSummary(L10n.t("Asks Send or Cancel before the send button or the keyboard's send key sends what "
                                + "you typed. Cancel leaves the text as it was. Scheduled and silent messages, edits and forwards go out without asking."))));
            }
            if (PatchFamily.Capability.ASK_COMMAND.installed()) {
                on(pages, PatchFamily.ASK_BEFORE_STICKER).addPreference(toggle(context, Settings.ASK_BEFORE_COMMAND, L10n.t("Ask before sending a tapped command"),
                        PatchFamily.ASK_BEFORE_STICKER.coverageSummary(L10n.t("Asks Send or Cancel before a /command you tap in a message goes into the chat. "
                                + "Holding it still writes it in the message box, and picks from the bot's menu go out without asking."))));
            }
            on(pages, PatchFamily.ASK_BEFORE_STICKER).addPreference(toggle(context, Settings.ASK_BEFORE_CALL, L10n.t("Ask before starting a call"),
                    PatchFamily.ASK_BEFORE_STICKER.coverageSummary(L10n.t("Asks Call or Cancel before the call button in a chat or on a profile starts a "
                            + "call."))));
            if (PatchFamily.Capability.ASK_JOIN.installed()) {
                on(pages, PatchFamily.ASK_BEFORE_STICKER).addPreference(toggle(context, Settings.ASK_BEFORE_JOIN, L10n.t("Ask before joining a voice chat"),
                        PatchFamily.ASK_BEFORE_STICKER.coverageSummary(L10n.t("Asks Join or Cancel before you join a group's voice chat or a channel's live "
                                + "stream. Starting a new one doesn't ask."))));
            }
            if (PatchFamily.Capability.SEND_SILENTLY.installed()) {
                on(pages, PatchFamily.ASK_BEFORE_STICKER).addPreference(toggle(context, Settings.SEND_SILENTLY, L10n.t("Send without sound"),
                        PatchFamily.ASK_BEFORE_STICKER.coverageSummary(L10n.t("Everything you send arrives without a sound for the other person, as if you'd "
                                + "picked Send without sound each time. In a channel you post in, the bell in the message box still decides, and starts "
                                + "out silent."))));
            }
        }
        if (build.contains(PatchFamily.CROP_GUARD)) {
            on(pages, PatchFamily.CROP_GUARD).addPreference(toggle(context, Settings.CROP_GUARD, L10n.t("Never send an uncropped photo"),
                    PatchFamily.CROP_GUARD.coverageSummary(L10n.t("When Telegram can't finish a crop, the editor stays open and asks you to try "
                            + "again, so the part you cropped out never gets sent. Covers photos and profile pictures. Videos crop as usual."))));
        }
        if (build.contains(PatchFamily.CAPTION_ORDER)) {
            on(pages, PatchFamily.CAPTION_ORDER).addPreference(toggle(context, Settings.CAPTION_ORDER, L10n.t("Keep captions with their photos"),
                    PatchFamily.CAPTION_ORDER.coverageSummary(L10n.t("When you remove or reorder photos that each have a caption, "
                            + "every caption stays with its own photo."))));
        }
        if (build.contains(PatchFamily.OUTSIDE_TRANSLATE)) {
            SwitchPreference outside = toggle(context, Settings.OUTSIDE_TRANSLATE, L10n.t("Translate with an outside service"),
                    PatchFamily.OUTSIDE_TRANSLATE.coverageSummary(L10n.t("Adds Translate here to a message's menu and Translate this chat to a chat's menu, "
                            + "using the translation service you choose. The text you ask to translate is sent to that service, "
                            + "one message at a time. Nothing leaves your "
                            + "phone until you turn a chat or message on.") + " "
                            + L10n.t("A chat or message you turn on stays on only in the account you turned it on in.")));
            // Off means off: switching back on later starts with no chat or message turned on.
            outside.setOnPreferenceChangeListener((row, value) -> {
                if (Boolean.FALSE.equals(value)) OutsideTranslate.forgetChats();
                return true;
            });
            on(pages, PatchFamily.OUTSIDE_TRANSLATE).addPreference(outside);
            on(pages, PatchFamily.OUTSIDE_TRANSLATE).addPreference(translateServiceRow(context));
            on(pages, PatchFamily.OUTSIDE_TRANSLATE).addPreference(translateTargetRow(context));
            on(pages, PatchFamily.OUTSIDE_TRANSLATE).addPreference(toggle(context, Settings.TRANSLATE_MARK, L10n.t("Mark translated messages"),
                    L10n.t("Puts a small Translated under each message shown in another language. "
                            + "Show original in the message's menu brings the first text back either way. "
                            + "A message already on screen changes the next time you open its chat.")));
            if (PatchFamily.Capability.TRANSLATE_TYPED.installed()) {
                on(pages, PatchFamily.OUTSIDE_TRANSLATE).addPreference(toggle(context, Settings.TRANSLATE_TYPED, L10n.t("Translate what I type"),
                        L10n.t("Adds Translate to the message box's text menu while Translate with an outside service is on. "
                                + "Tap the cursor or hold a word to find it. You see the translation before it replaces anything. "
                                + "Not in secret chats.")));
            }
        }
    }

    /** The Playback page: voice and video messages, and downloads. */
    private void addPlaybackPage(Context context, Map<PatchFamily.Page, PreferenceCategory> pages, Set<PatchFamily> build) {
        if (build.contains(PatchFamily.KEEP_VIDEOS_MUTED)) {
            on(pages, PatchFamily.KEEP_VIDEOS_MUTED).addPreference(toggle(context, Settings.KEEP_VIDEOS_MUTED, L10n.t("Keep videos muted on volume keys"),
                    PatchFamily.KEEP_VIDEOS_MUTED.coverageSummary(L10n.t("Volume keys only change the volume. They no longer start the video or round "
                            + "video on screen with sound. Tap a video to hear it."))));
            if (PatchFamily.Capability.VIDEO_STARTS_SILENT.installed()) {
                on(pages, PatchFamily.KEEP_VIDEOS_MUTED).addPreference(toggle(context, Settings.VIDEO_STARTS_SILENT,
                        L10n.t("Start videos without sound"), L10n.t("A video you open plays muted until you press a"
                                + " volume key. Round videos keep their sound.")));
            }
            if (PatchFamily.Capability.VIDEO_TRACKS.installed()) {
                on(pages, PatchFamily.KEEP_VIDEOS_MUTED).addPreference(toggle(context, Settings.VIDEO_TRACKS,
                        L10n.t("Audio track and subtitles"), L10n.t("A video's settings menu gets Audio track when the"
                                + " video has more than one, and Subtitles when it has any. The subtitles you pick show over"
                                + " the video.")));
            }
            if (PatchFamily.Capability.VIDEO_MUTE_BUTTON.installed()) {
                on(pages, PatchFamily.KEEP_VIDEOS_MUTED).addPreference(toggle(context, Settings.VIDEO_MUTE_BUTTON,
                        L10n.t("Mute button for videos"), L10n.t("A speaker button sits beside a video's settings button"
                                + " at the top while it plays. One tap mutes or unmutes that video without changing the"
                                + " phone's volume. The next video plays as usual, and a volume key brings the sound back.")));
            }
            if (PatchFamily.Capability.EXTERNAL_PLAYER.installed()) {
                on(pages, PatchFamily.KEEP_VIDEOS_MUTED).addPreference(toggle(context, Settings.EXTERNAL_PLAYER,
                        L10n.t("Play videos in another app"), L10n.t("Tapping a video in a chat opens it in a player"
                                + " app like VLC or MX Player. Videos that aren't downloaded stream as they play. Secret,"
                                + " view-once and protected videos stay in Telegram's player.")));
            }
            if (PatchFamily.Capability.VIDEO_FILES.installed()) {
                on(pages, PatchFamily.KEEP_VIDEOS_MUTED).addPreference(toggle(context, Settings.VIDEO_FILES,
                        L10n.t("Play video files in Telegram"), L10n.t("A video sent as a file (MP4, MOV, MKV or WebM) shows"
                                + " as a video in the chat, and tapping it plays it in Telegram's player while it loads. Its"
                                + " arrow still saves it. Telegram's auto-download rules for videos apply to it.")));
            }
            if (PatchFamily.Capability.VIDEO_EITHER_LANDSCAPE.installed()) {
                on(pages, PatchFamily.KEEP_VIDEOS_MUTED).addPreference(toggle(context, Settings.VIDEO_EITHER_LANDSCAPE,
                        L10n.t("Full screen videos turn either way"), L10n.t("After you tap full screen, a video follows"
                                + " your phone to either landscape side, even with auto-rotate off. Turning your phone"
                                + " upright doesn't end full screen. Tap the button to leave it.")));
            }
            if (PatchFamily.Capability.VIDEO_ONLY_FROM_BUTTON.installed()) {
                on(pages, PatchFamily.KEEP_VIDEOS_MUTED).addPreference(toggle(context, Settings.VIDEO_ONLY_FROM_BUTTON,
                        L10n.t("Turn videos only from the full screen button"), L10n.t("An open video stays upright when you"
                                + " turn your phone. It goes landscape only when you tap full screen, and back only when"
                                + " you tap the button again.")));
            }
            if (PatchFamily.Capability.VIDEO_SEEK.installed()) {
                on(pages, PatchFamily.KEEP_VIDEOS_MUTED).addPreference(videoSeekRow(context));
            }
            if (PatchFamily.Capability.BACKGROUND_VIDEO.installed()) {
                on(pages, PatchFamily.KEEP_VIDEOS_MUTED).addPreference(toggle(context, Settings.PAUSE_BACKGROUND_VIDEO,
                        L10n.t("Pause videos when you leave Telegram"), L10n.t("A round video, or a video playing with sound"
                                + " in a chat, pauses when you switch apps or lock your phone, and stays paused until you"
                                + " tap it. Voice messages and music keep playing.")));
            }
            if (PatchFamily.Capability.STOP_VIDEO_DOWNLOADS.installed()) {
                on(pages, PatchFamily.KEEP_VIDEOS_MUTED).addPreference(toggle(context, Settings.STOP_VIDEO_DOWNLOADS,
                        L10n.t("Stop a video's download when you close it"), L10n.t("A video you only watched stops"
                                + " downloading when you close it or swipe to the next one. A download you started with"
                                + " its arrow, or one Telegram started on its own, keeps going.")));
            }
        }
        if (build.contains(PatchFamily.VOICE_ONE_AT_A_TIME)) {
            on(pages, PatchFamily.VOICE_ONE_AT_A_TIME).addPreference(toggle(context, Settings.VOICE_ONE_AT_A_TIME, L10n.t("Play voice messages one at a time"),
                    PatchFamily.VOICE_ONE_AT_A_TIME.coverageSummary(L10n.t("When a voice or video message ends, the next one doesn't start by itself."))));
            if (PatchFamily.Capability.LOCKED_VOICE.installed()) {
                on(pages, PatchFamily.VOICE_ONE_AT_A_TIME).addPreference(toggle(context, Settings.LOCKED_VOICE_GUARD,
                        L10n.t("Keep voice messages quiet while locked"),
                        L10n.t("While your phone is locked, voice and round video messages don't start, resume or skip to the next one, "
                                + "whether from headphones, a car, the notification or the lock screen. One that's already playing "
                                + "finishes. Music and other videos play as usual.")));
            }
            if (PatchFamily.Capability.PROFILE_MUSIC.installed()) {
                on(pages, PatchFamily.VOICE_ONE_AT_A_TIME).addPreference(toggle(context, Settings.PROFILE_MUSIC_KEEPS_PLAYING,
                        L10n.t("Keep my music playing when I tap a profile's track"),
                        L10n.t("A tap on the music on someone's profile opens the player without stopping what's playing. "
                                + "With nothing playing, their track starts as usual.")));
            }
            if (PatchFamily.Capability.VOICE_CHANGER.installed()) {
                on(pages, PatchFamily.VOICE_ONE_AT_A_TIME).addPreference(voiceChangerRow(context));
            }
        }
        if (build.contains(PatchFamily.VOICE_MUSIC_PLAYER)) {
            on(pages, PatchFamily.VOICE_MUSIC_PLAYER).addPreference(toggle(context, Settings.VOICE_MUSIC_PLAYER, L10n.t("Voice messages in the music player"),
                    PatchFamily.VOICE_MUSIC_PLAYER.coverageSummary(L10n.t("While a voice message plays, tapping the bar above the chat opens the full music"
                            + " player, where you can drag to skip around, instead of jumping to the message."))));
            if (PatchFamily.Capability.PLAYBACK_POSITION.installed()) {
                on(pages, PatchFamily.VOICE_MUSIC_PLAYER).addPreference(toggle(context, Settings.PLAYBACK_POSITION,
                        L10n.t("Remember where playback stopped"), L10n.t("Videos, voice messages and music pick up where you left off, even short ones."
                                + " Telegram only does that for long ones.")));
            }
            if (PatchFamily.Capability.VOICE_SKIP.installed()) {
                on(pages, PatchFamily.VOICE_MUSIC_PLAYER).addPreference(toggle(context, Settings.VOICE_SKIP,
                        L10n.t("Skip between voice messages"), L10n.t("Next and previous on headphones, in a car, in the notification,"
                                + " on the lock screen and in the full player move between a chat's voice messages, as they do for songs.")));
            }
        }
        if (build.contains(PatchFamily.LYRICS)) {
            on(pages, PatchFamily.LYRICS).addPreference(toggle(context, Settings.LYRICS, L10n.t("Lyrics in the music player"),
                    PatchFamily.LYRICS.coverageSummary(L10n.t("The music player's menu gets Lyrics. They come from lrclib.net,"
                            + " and timed ones follow along with the song."))));
            if (PatchFamily.Capability.SONG_DATES.installed()) {
                on(pages, PatchFamily.LYRICS).addPreference(toggle(context, Settings.SONG_DATES,
                        L10n.t("Dates on your profile songs"), L10n.t("Songs you add to your profile from now on show the day"
                                + " you added them, after the artist. The days are kept on this phone only.")));
            }
            if (PatchFamily.Capability.SLEEP_TIMER.installed()) {
                on(pages, PatchFamily.LYRICS).addPreference(toggle(context, Settings.SLEEP_TIMER,
                        L10n.t("Sleep timer in the music player"), L10n.t("The music player's menu gets Sleep timer. It pauses music"
                                + " and voice messages after 5 to 60 minutes, or when the track playing ends.")));
            }
        }
        if (build.contains(PatchFamily.FASTER_DOWNLOADS)) {
            on(pages, PatchFamily.FASTER_DOWNLOADS).addPreference(toggle(context, Settings.FASTER_DOWNLOADS, L10n.t("Faster downloads"),
                    PatchFamily.FASTER_DOWNLOADS.coverageSummary(L10n.t("Files download in 512 KB pieces, 8 at a time, instead of 128 KB pieces"
                            + " 4 at a time. If a big piece fails, Telegram goes back to small ones. The next download picks this up."))));
            if (PatchFamily.Capability.DATA_SAVER_DOWNLOADS.installed()) {
                SwitchPreference dataSaver = toggle(context, Settings.DATA_SAVER_DOWNLOADS,
                        L10n.t("Hold automatic downloads on Data Saver"), dataSaverSummary(DataSaverDownloads.status(context)));
                dataSaver.setOnPreferenceChangeListener((row, value) -> {
                    // Once the switch is saved, so Telegram's queue follows it now rather than at the next network change.
                    Utils.runOnMainThreadDelayed(DataSaverDownloads::switched, 0);
                    return true;
                });
                on(pages, PatchFamily.FASTER_DOWNLOADS).addPreference(dataSaver);
            }
            if (PatchFamily.Capability.SPEED_LIMIT.installed()) {
                on(pages, PatchFamily.FASTER_DOWNLOADS).addPreference(speedLimitRow(context, WIFI_LIMIT_ROW, Settings.DOWNLOAD_LIMIT_WIFI));
                on(pages, PatchFamily.FASTER_DOWNLOADS).addPreference(speedLimitRow(context, MOBILE_LIMIT_ROW, Settings.DOWNLOAD_LIMIT_MOBILE));
            }
            if (PatchFamily.Capability.ULTRA_LITE.installed()) {
                SwitchPreference lite = toggle(context, Settings.ULTRA_LITE, L10n.t("Ultra lite mode"),
                        L10n.t("For a slow or costly connection. Profile photos, pictures, stickers and custom emoji stay as"
                                + " placeholders, and videos, files, voice messages and stories load only when you open them."
                                + " Channels and big groups outside your essential chats update when you open them, and only"
                                + " essential chats notify you. Turn it off and everything is back the way you had it."));
                lite.setOnPreferenceChangeListener((row, value) -> {
                    // Once the switch is saved, so what waited loads now and the status card says it.
                    Utils.runOnMainThreadDelayed(() -> {
                        UltraLite.switched();
                        refreshStatus();
                    }, 0);
                    return true;
                });
                on(pages, PatchFamily.FASTER_DOWNLOADS).addPreference(lite);
                // The essential chats are picked from the hidden chats' list.
                if (PatchFamily.Capability.HIDDEN_CHATS.installed()) {
                    on(pages, PatchFamily.FASTER_DOWNLOADS).addPreference(choiceRow(context, ESSENTIAL_ROW,
                            L10n.t("Essential chats"), essentialSummary(HiddenChats.shown()), this::showEssential));
                }
                on(pages, PatchFamily.FASTER_DOWNLOADS).addPreference(toggle(context, Settings.ULTRA_LITE_BUTTON,
                        L10n.t("Ultra lite mode button"), L10n.t("A leaf at the top of the chat list turns Ultra lite mode on"
                                + " and off with a tap. It's filled while the mode is on.")));
            }
            if (PatchFamily.Capability.FASTER_UPLOADS.installed()) {
                on(pages, PatchFamily.FASTER_DOWNLOADS).addPreference(toggle(context, Settings.FASTER_UPLOADS, L10n.t("Faster uploads"),
                        L10n.t("Uploads keep four times as many pieces on their way at once. Telegram's servers still decide how fast"
                                + " an account can send. The next upload picks this up.")));
            }
            if (PatchFamily.Capability.DOWNLOAD_MANAGER.installed()) {
                on(pages, PatchFamily.FASTER_DOWNLOADS).addPreference(toggle(context, Settings.DOWNLOAD_MANAGER,
                        L10n.t("Download manager"), L10n.t("Files download one at a time, in the order you asked for them."
                                + " Adds a Downloads row to the side menu, which needs Side menu on too.")));
            }
            if (PatchFamily.Capability.BEST_QUALITY_MEDIA.installed()) {
                on(pages, PatchFamily.FASTER_DOWNLOADS).addPreference(toggle(context, Settings.BEST_QUALITY_MEDIA,
                        L10n.t("Send photos and videos in the best quality"), L10n.t("Photos go out in HD and videos at their own"
                                + " size and quality, without touching the quality button first. You can still lower one before"
                                + " sending. Only sending as a file keeps a photo exactly as it is.")));
            }
            if (PatchFamily.Capability.BEST_QUALITY_STORIES.installed()) {
                on(pages, PatchFamily.FASTER_DOWNLOADS).addPreference(toggle(context, Settings.BEST_QUALITY_STORIES,
                        L10n.t("Watch stories in the best quality"), L10n.t("On a slow or roaming connection Telegram plays a smaller"
                                + " copy of a story video when there is one. This keeps the best copy your account is offered,"
                                + " which uses more data. The full-size version is still part of Telegram Premium.")));
            }
            if (PatchFamily.Capability.BEST_QUALITY_STORY_POSTS.installed()) {
                on(pages, PatchFamily.FASTER_DOWNLOADS).addPreference(toggle(context, Settings.BEST_QUALITY_STORY_POSTS,
                        L10n.t("Post stories in the best quality"), L10n.t("Your story videos go out at the highest bitrate Telegram"
                                + " uses for stories, and photos at 1080 x 1920 even when the picture is small. Telegram still"
                                + " limits story videos to 720 x 1280. Uploads get bigger.")));
            }
        }
        if (build.contains(PatchFamily.SAVE_DOWNLOADS)) {
            on(pages, PatchFamily.SAVE_DOWNLOADS).addPreference(toggle(context, Settings.SAVE_DOWNLOADS, L10n.t("Save downloaded files"),
                    PatchFamily.SAVE_DOWNLOADS.coverageSummary(L10n.t("Each file or song you download also goes to Download/Telegram on your"
                            + " phone, where file managers and other apps can open it. Files from secret chats and chats that don't"
                            + " allow saving stay in Telegram."))));
            on(pages, PatchFamily.SAVE_DOWNLOADS).addPreference(saveKindsRow(context));
            on(pages, PatchFamily.SAVE_DOWNLOADS).addPreference(toggle(context, Settings.SAVE_RESTRICTED_DOWNLOADS,
                    L10n.t("Also save from chats that don't allow saving"),
                    L10n.t("With Save downloaded files on, files from chats whose owner turned off saving get copied too. Only use"
                            + " it where the owner is fine with you keeping a copy, since it goes past their setting. Secret chats"
                            + " need Also save from secret chats too.")));
            on(pages, PatchFamily.SAVE_DOWNLOADS).addPreference(toggle(context, Settings.SAVE_TIMED_MEDIA,
                    L10n.t("Also save view-once and timed media"),
                    L10n.t("With Save downloaded files on, view-once and self-destructing photos, videos, voice and video"
                            + " messages get copied to Download/Telegram when they download. The message menu's Save to Downloads"
                            + " shows up on them too. The sender meant them to disappear,"
                            + " so only use it where they're fine with you keeping a copy. Secret chats need Also save from secret"
                            + " chats too.")));
            on(pages, PatchFamily.SAVE_DOWNLOADS).addPreference(toggle(context, Settings.SAVE_SECRET_CHATS,
                    L10n.t("Also save from secret chats"),
                    L10n.t("Works with Also save from chats that don't allow saving on. Files, photos and videos from secret chats"
                            + " get copied too, and the message menu's Save to Downloads shows up there. Their view-once and timed"
                            + " media also need Also save view-once and timed media. A secret chat is meant to stay on your two"
                            + " phones, so only use it where the other person is fine with that.")));
            if (PatchFamily.Capability.GALLERY_FOLDER.installed()) {
                on(pages, PatchFamily.SAVE_DOWNLOADS).addPreference(galleryFolderRow(context));
            }
            // Before Android 11 Telegram already keeps its files in Internal storage/Telegram.
            if (PatchFamily.Capability.STORAGE_FOLDER.installed() && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                SwitchPreference storage = toggle(context, Settings.STORAGE_FOLDER,
                        L10n.t("Keep Telegram's files in internal storage"), storageFolderSummary(StorageFolder.allFilesAccess()));
                storage.setOnPreferenceChangeListener((row, value) -> {
                    if (Boolean.TRUE.equals(value) && !StorageFolder.allFilesAccess()) openAllFilesAccess(context);
                    return true;
                });
                on(pages, PatchFamily.SAVE_DOWNLOADS).addPreference(storage);
                on(pages, PatchFamily.SAVE_DOWNLOADS).addPreference(storageFolderNameRow(context));
                if (PatchFamily.Capability.STORAGE_KINDS.installed()) {
                    on(pages, PatchFamily.SAVE_DOWNLOADS).addPreference(storageKindsRow(context));
                }
            }
            if (PatchFamily.Capability.FILE_ICONS_CHAT.installed() || PatchFamily.Capability.FILE_ICONS_SHARED.installed()) {
                on(pages, PatchFamily.SAVE_DOWNLOADS).addPreference(toggle(context, Settings.FILE_ICONS,
                        L10n.t("File icons and thumbnails"),
                        L10n.t("APK and EXE files get their own icon in chats and in Shared media. Once downloaded, a PDF"
                                + " shows its first page and a video a frame from it. Files with a thumbnail from Telegram"
                                + " keep it.")));
            }
            if (PatchFamily.Capability.FILE_TYPES.installed()) {
                on(pages, PatchFamily.SAVE_DOWNLOADS).addPreference(toggle(context, Settings.FILE_TYPES,
                        L10n.t("Sort files by type"),
                        L10n.t("The Files tab in a chat's shared media gets a search box and buttons for documents, ebooks,"
                                + " archives, APKs, playlists and other files. Picking a type loads older files until"
                                + " there are enough to fill the screen.")));
            }
            if (PatchFamily.Capability.KNOWN_FILES.installed()) {
                on(pages, PatchFamily.SAVE_DOWNLOADS).addPreference(toggle(context, Settings.KNOWN_FILES,
                        L10n.t("Recognize files you already have"),
                        L10n.t("A file Telegram already downloaded, in another account for example, shows as downloaded"
                                + " here too when its folders hold one with the same name and size. With Keep Telegram's files"
                                + " in internal storage on, files from before a reinstall count too.")));
            }
            if (PatchFamily.Capability.SAME_NAME_FILES.installed()) {
                on(pages, PatchFamily.SAVE_DOWNLOADS).addPreference(toggle(context, Settings.SAME_NAME_FILES,
                        L10n.t("Keep files with the same name apart"),
                        L10n.t("When a document has the same name and size as one you already downloaded, Telegram opens"
                                + " that first file for both. With this on, it downloads too and is saved with a number after"
                                + " its name, like report (1).pdf.")));
            }
            // Plus Messenger moves its own folder, behind rows its Play build hides (#125).
            if (PatchFamily.Capability.PLUS_STORAGE_ROWS.installed() && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                on(pages, PatchFamily.SAVE_DOWNLOADS).addPreference(toggle(context, Settings.PLUS_STORAGE_ROWS,
                        L10n.t("Plus's own storage folder settings"),
                        L10n.t("Plus Settings > Shared Media shows Use external main folder, Use Telegram data path and Move Files"
                                + " Now again, which this Plus build hides. Use external main folder moves Plus's files out of"
                                + " Android/data into Internal storage, where file managers can open them, and asks for All files"
                                + " access the first time.")));
            }
        }
    }

    /** What the storage folder switch does, then whether Android gives Telegram the access it needs, read when the page shows. */
    static String storageFolderSummary(boolean access) {
        return L10n.t("New photos, videos and files Telegram downloads go to the folder below in Internal storage, where file"
                + " managers and other apps can open them, instead of Android/data. Files downloaded before stay where they are,"
                + " and Telegram still opens them from there. Needs All files access and a restart.")
                + "\n" + (access ? L10n.t("All files access is on.")
                : L10n.t("All files access is off, so Telegram's files stay in Android/data. Turning this on opens the setting."));
    }

    /** Android's All files access page for Telegram, or the list of every app's when that won't open. Opening either changes nothing. */
    static void openAllFilesAccess(Context context) {
        Intent app = new Intent(android.provider.Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                Uri.parse("package:" + context.getPackageName()));
        Intent list = new Intent(android.provider.Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION);
        for (Intent intent : new Intent[]{app, list}) {
            try {
                context.startActivity(intent);
                return;
            } catch (ActivityNotFoundException | SecurityException exception) {
                Logger.printException(() -> "Could not open all files access", exception);
            }
        }
        Utils.showToastLong(L10n.t("Couldn't open All files access."));
    }

    /** The Notifications page: the status on this phone and the two push switches lead. */
    static String notificationSummary(FirebasePush.LocalStatus status) {
        return status.permissionLine() + "\n" + status.backgroundLine()
                + "\n" + L10n.f("Signed-in accounts: %1$s", status.activeAccounts < 0 ? L10n.t("Unknown") : status.activeAccounts)
                + "\n" + L10n.t("Tap for details and Android settings.");
    }

    /**
     * Whether the battery optimization list is where the person can let Telegram run. Before Android
     * 12, App info holds the background setting and only reaches battery optimization a few taps in,
     * so when only that applies, the list itself is the shorter way.
     */
    static boolean batteryListFirst(FirebasePush.LocalStatus status) {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.S && !Boolean.TRUE.equals(status.backgroundRestricted)
                && Boolean.TRUE.equals(status.batteryOptimized);
    }

    /** Android's battery optimization list, or App info when the list won't open. Opening either changes nothing. */
    static void openBatteryOptimization(Context context) {
        Intent list = new Intent(android.provider.Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS);
        Intent details = new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:" + context.getPackageName()));
        for (Intent intent : new Intent[]{list, details}) {
            try {
                context.startActivity(intent);
                return;
            } catch (ActivityNotFoundException | SecurityException exception) {
                Logger.printException(() -> "Could not open battery optimization", exception);
            }
        }
        Utils.showToastLong(L10n.t("Couldn't open battery optimization. Open Android settings."));
    }

    /** App info, where Android keeps an app's background setting, and from Android 12 its battery one. Opening it changes nothing. */
    static void openAppInfo(Context context) {
        try {
            context.startActivity(new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.parse("package:" + context.getPackageName())));
        } catch (ActivityNotFoundException | SecurityException exception) {
            Logger.printException(() -> "Could not open app info", exception);
            Utils.showToastLong(L10n.t("Couldn't open app info. Open Android settings."));
        }
    }

    void openNotificationSettings(Context context) {
        Intent notifications = new Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, context.getPackageName());
        Intent details = new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:" + context.getPackageName()));
        for (Intent intent : new Intent[]{notifications, details}) {
            try {
                context.startActivity(intent);
                return;
            } catch (ActivityNotFoundException | SecurityException exception) {
                Logger.printException(() -> "Could not open notification settings", exception);
            }
        }
        Utils.showToastLong(L10n.t("Couldn't open notification settings. Open Android settings."));
    }

    private void addNotificationsPage(Context context, Map<PatchFamily.Page, PreferenceCategory> pages, Set<PatchFamily> build) {
        if (build.contains(PatchFamily.REPAIR_FIREBASE_PUSH)) {
            PreferenceCategory notifications = pages.get(PatchFamily.Page.NOTIFICATIONS);
            localNotificationStatus = new Row(context);
            localNotificationStatus.setTitle(L10n.t("Notification status on this phone"));
            localNotificationStatus.setPersistent(false);
            localNotificationStatus.setSummary(notificationSummary(FirebasePush.localStatus(context)));
            localNotificationStatus.setKey("local_notification_status");
            localNotificationStatus.setIcon(SettingsIcons.icon(context, SettingsIcons.ABOUT, ScreenColors.DEFAULT.heading));
            localNotificationStatus.setOnPreferenceClickListener(row -> {
                FirebasePush.LocalStatus status = FirebasePush.localStatus(context);
                AlertDialog.Builder details = new AlertDialog.Builder(themed(context))
                        .setTitle(L10n.t("Notification status on this phone"))
                        .setMessage(status.summary())
                        .setPositiveButton(L10n.t("Open notification settings"), (dialog, which) -> openNotificationSettings(context))
                        .setNegativeButton(L10n.t("Close"), null);
                // Only when Android holds Telegram back, and to the page where the person can change that.
                if (batteryListFirst(status)) {
                    details.setNeutralButton(L10n.t("Open battery optimization"), (dialog, which) -> openBatteryOptimization(context));
                } else if (status.androidLimitsBackground()) {
                    details.setNeutralButton(L10n.t("Open app info"), (dialog, which) -> openAppInfo(context));
                }
                show(details);
                return true;
            });
            notifications.addPreference(localNotificationStatus);
            notifications.addPreference(toggle(context, Settings.REPAIR_FIREBASE_PUSH, L10n.t("Repair Firebase push registration"),
                    PatchFamily.REPAIR_FIREBASE_PUSH.coverageSummary(L10n.t("Tries to help this patched Telegram sign up for push notifications with Firebase, "
                            + "Google's notification service, using Telegram's original certificate. Notification "
                            + "permission and battery settings still apply.") + " "
                            + L10n.t("A change here applies after Telegram restarts."))));
            if (PatchFamily.Capability.KEEP_ALIVE_RUNNING.installed()) {
                SwitchPreference keepAlive = toggle(context, Settings.KEEP_ALIVE_RUNNING, L10n.t("Keep the Keep-Alive Service running"),
                        L10n.t("Android stops Telegram's Keep-Alive Service soon after you leave the app, so messages wait "
                                + "until you open it again. With this on, the service shows a quiet notification and keeps "
                                + "running. It only does something while Keep-Alive Service is on in Telegram's own "
                                + "Settings > Notifications, under Other."));
                keepAlive.setOnPreferenceChangeListener((row, value) -> {
                    // Once the switch is saved, so Telegram's own start reads what it says.
                    Utils.runOnMainThreadDelayed(KeepAlive::switched, 0);
                    return true;
                });
                notifications.addPreference(keepAlive);
            }
        }
        if (build.contains(PatchFamily.UNIFIED_PUSH)) {
            SwitchPreference push = toggle(context, Settings.UNIFIED_PUSH, L10n.t("UnifiedPush notifications"),
                    PatchFamily.UNIFIED_PUSH.coverageSummary(L10n.t("For phones where Firebase notifications don't arrive. Telegram signs up an "
                            + "address from a UnifiedPush app like ntfy, and Telegram's servers call it to wake Telegram when "
                            + "something arrives. The messages still come from Telegram itself. It also turns on Telegram's own "
                            + "Keep-Alive Service and Background Connection, unless you've set either one yourself. Turned "
                            + "off, Telegram goes back to Firebase the next time it starts.")));
            Preference app = pushAppRow(context);
            push.setOnPreferenceChangeListener((row, value) -> {
                boolean on = Boolean.TRUE.equals(value);
                UnifiedPush.switched(context, on);
                // The app answers in a moment, so the row reads its state again after.
                app.setSummary(UnifiedPush.status(context, on));
                Utils.runOnMainThreadDelayed(() -> {
                    // A page closed in the meantime has nothing to show it on.
                    if (isAdded()) app.setSummary(UnifiedPush.status(context, Settings.UNIFIED_PUSH.savedValue()));
                }, 2000);
                return true;
            });
            on(pages, PatchFamily.UNIFIED_PUSH).addPreference(push);
            on(pages, PatchFamily.UNIFIED_PUSH).addPreference(app);
            // Works with or without UnifiedPush, for builds where no push arrives at all.
            if (PatchFamily.Capability.REACTION_ALERTS.installed()) {
                on(pages, PatchFamily.UNIFIED_PUSH).addPreference(toggle(context, Settings.REACTION_ALERTS,
                        L10n.t("Reaction notifications without push"), L10n.t("Shows a notification when someone reacts to your"
                                + " message while Telegram is connected, even when no push arrives. A reaction that also"
                                + " comes by push shows once.")));
            }
            // Pushed reactions too: Telegram keeps every reaction notification silent.
            if (PatchFamily.Capability.REACTION_SOUND.installed()) {
                on(pages, PatchFamily.UNIFIED_PUSH).addPreference(toggle(context, Settings.REACTION_SOUND,
                        L10n.t("Sound for reaction notifications"), L10n.t("Telegram's reaction notifications make no sound."
                                + " Turned on, they play the sound and vibration set in Telegram's Notifications and Sounds"
                                + " > Reactions.")));
            }
        }
        if (build.contains(PatchFamily.SILENCE_NON_CONTACTS)) {
            on(pages, PatchFamily.SILENCE_NON_CONTACTS).addPreference(toggle(context, Settings.SILENCE_NON_CONTACTS, L10n.t("Silence people outside your contacts"),
                    PatchFamily.SILENCE_NON_CONTACTS.coverageSummary(L10n.t("Private messages from people not in your contacts still show a notification, but"
                            + " without sound or vibration. Bots, reminders and login codes keep their sound."))));
            if (PatchFamily.Capability.READ_NOTICES.installed()) {
                on(pages, PatchFamily.SILENCE_NON_CONTACTS).addPreference(toggle(context, Settings.READ_NOTICES, L10n.t("Tell me when my message is read"),
                        L10n.t("A silent notification says who read your message, and a tap opens the chat. Not while that chat is on screen,"
                                + " and never for Saved Messages, bots or channels. It shows once Telegram is connected.")));
                on(pages, PatchFamily.SILENCE_NON_CONTACTS).addPreference(toggle(context, Settings.READ_NOTICES_GROUPS, L10n.t("Tell me in groups too"),
                        L10n.t("Works with Tell me when my message is read on. A group's notification comes with its first reader and"
                                + " doesn't say who that was.")));
                on(pages, PatchFamily.SILENCE_NON_CONTACTS).addPreference(toggle(context, Settings.READ_NOTICES_PICKED, L10n.t("Only tell me in chats I pick"),
                        L10n.t("Works with Tell me when my message is read on. Open a chat and pick it with Tell me when read in the menu at"
                                + " its top. Each account keeps its own picks.")));
            }
        }
        if (build.contains(PatchFamily.IGNORE_MUTED_MENTIONS)) {
            on(pages, PatchFamily.IGNORE_MUTED_MENTIONS).addPreference(toggle(context, Settings.IGNORE_MUTED_MENTIONS, L10n.t("Ignore mentions in muted chats"),
                    PatchFamily.IGNORE_MUTED_MENTIONS.coverageSummary(L10n.t("Mentions and replies in groups or channels you've muted no longer notify you. "
                            + "Chats you haven't muted notify as before."))));
        }
    }

    /**
     * The Look and feel page: theme, messages and stickers, profiles, touch, less clutter. Its first
     * row is the look of these settings themselves, which sits on Settings backup instead in a build
     * without the page.
     */
    private void addLookPage(Context context, Map<PatchFamily.Page, PreferenceCategory> pages, Set<PatchFamily> build) {
        PreferenceCategory look = pages.get(PatchFamily.Page.LOOK);
        if (look != null) look.addPreference(settingsLookRow(context));
        if (build.contains(PatchFamily.HIDE_RECOMMENDATIONS)) {
            on(pages, PatchFamily.HIDE_RECOMMENDATIONS).addPreference(toggle(context, Settings.HIDE_RECOMMENDATIONS, L10n.t("Hide recommendations"),
                    PatchFamily.HIDE_RECOMMENDATIONS.coverageSummary(L10n.t("Hides suggested similar channels and bots, including ones already saved, and "
                            + "stops asking Telegram for new ones."))));
            if (PatchFamily.Capability.KEYBOARD_FEATURED.installed()) {
                on(pages, PatchFamily.HIDE_RECOMMENDATIONS).addPreference(toggle(context, Settings.HIDE_KEYBOARD_FEATURED,
                        L10n.t("Hide trending packs"), L10n.t("The sticker keyboard's Trending tab and row and the emoji keyboard's "
                                + "trending packs go away, so both list only packs you've added. Search and the Stickers and Emoji "
                                + "screen still show them. A chat picks this up the next time you open it.")));
            }
        }
        if (build.contains(PatchFamily.QUIET_CONTACTS_NAG)) {
            on(pages, PatchFamily.QUIET_CONTACTS_NAG).addPreference(toggle(context, Settings.QUIET_CONTACTS_NAG, L10n.t("Quiet contacts prompts"),
                    PatchFamily.QUIET_CONTACTS_NAG.coverageSummary(L10n.t("After you say no to contacts access, the Contacts tab stops asking again and its"
                            + " warning badge goes away."))));
        }
        if (build.contains(PatchFamily.SHOW_LOCAL_IDS)) {
            on(pages, PatchFamily.SHOW_LOCAL_IDS).addPreference(toggle(context, Settings.SHOW_LOCAL_IDS, L10n.t("Show user and chat IDs"),
                    PatchFamily.SHOW_LOCAL_IDS.coverageSummary(L10n.t("Adds a copyable ID number for a user or chat to the profile's menu. Telegram "
                            + "isn't asked for anything extra."))));
            on(pages, PatchFamily.SHOW_LOCAL_IDS).addPreference(toggle(context, Settings.PROFILE_DATA_CENTER, L10n.t("Show where a profile photo is stored"),
                    L10n.t("A profile's menu also shows which of Telegram's five data centers (its server "
                            + "locations) stores the profile photo. No photo, no number.")));
            if (PatchFamily.Capability.REGISTRATION_DATE.installed()) {
                on(pages, PatchFamily.SHOW_LOCAL_IDS).addPreference(toggle(context, Settings.REGISTRATION_DATE, L10n.t("Show when an account was made"),
                        L10n.t("A person's profile menu also shows about which month they joined Telegram, worked out from their "
                                + "user ID. It's an estimate, and nothing is asked of Telegram. Bots, groups and channels get none.")));
            }
            if (PatchFamily.Capability.MEMBER_JOIN_DATES.installed()) {
                on(pages, PatchFamily.SHOW_LOCAL_IDS).addPreference(toggle(context, Settings.MEMBER_JOIN_DATES, L10n.t("Show when members joined"),
                        L10n.t("A group's member lists, on its profile and its Members page, also show when each person joined, "
                                + "next to their last seen. The date comes with the list, so nothing more is asked of Telegram. "
                                + "Admins and the owner keep their role.")));
            }
            if (PatchFamily.Capability.FORWARD_DATES.installed()) {
                on(pages, PatchFamily.SHOW_LOCAL_IDS).addPreference(toggle(context, Settings.FORWARD_DATES, L10n.t("Show when forwards were first sent"),
                        L10n.t("A forwarded message's header also shows the date and time it was first sent, after Forwarded from. "
                                + "The date comes with the message, so nothing more is asked of Telegram.")));
            }
            if (PatchFamily.Capability.FORWARD_COUNTS.installed()) {
                on(pages, PatchFamily.SHOW_LOCAL_IDS).addPreference(toggle(context, Settings.FORWARD_COUNTS, L10n.t("Show how often posts were forwarded"),
                        L10n.t("A channel post shows how many times it was forwarded, after its view count. "
                                + "The number comes with the post, so nothing more is asked of Telegram.")));
            }
            if (PatchFamily.Capability.MEDIA_SIZES.installed()) {
                on(pages, PatchFamily.SHOW_LOCAL_IDS).addPreference(toggle(context, Settings.MEDIA_SIZES, L10n.t("Show file sizes on media"),
                        L10n.t("Photos, videos and GIFs show their file size in the top corner, every item of an album included. "
                                + "Voice messages, round videos and music show it after their length. The size comes with the message, "
                                + "so nothing is downloaded or asked of Telegram.")));
                on(pages, PatchFamily.SHOW_LOCAL_IDS).addPreference(toggle(context, Settings.STICKER_SIZES,
                        L10n.t("Show file sizes on stickers too"), L10n.t("Works with Show file sizes on media on.")));
            }
            on(pages, PatchFamily.SHOW_LOCAL_IDS).addPreference(openByIdRow(context));
            if (PatchFamily.Capability.SPECIAL_CONTACTS.installed()) {
                on(pages, PatchFamily.SHOW_LOCAL_IDS).addPreference(toggle(context, Settings.SPECIAL_CONTACTS, L10n.t("Special contacts"),
                        L10n.t("A person's profile menu gets Track this user. For anyone you track, a history builds up from what "
                                + "Telegram already shows you: coming online and going offline, typing, and changes to their name, "
                                + "username, phone number, photo or contacts. Nothing extra is asked of Telegram, and the history "
                                + "stays on this phone.")));
                on(pages, PatchFamily.SHOW_LOCAL_IDS).addPreference(specialContactsRow(context));
            }
            if (PatchFamily.Capability.LOCAL_NAMES.installed()) {
                on(pages, PatchFamily.SHOW_LOCAL_IDS).addPreference(toggle(context, Settings.LOCAL_NAMES, L10n.t("Rename on this phone"),
                        L10n.t("A profile's menu and the chat list's long press menu get Rename on this phone. The name you give a "
                                + "person, bot, group or channel shows in place of theirs everywhere in Telegram on this phone. "
                                + "Telegram and the other person never see it.")));
            }
            if (PatchFamily.Capability.HIDDEN_PHOTOS.installed()) {
                on(pages, PatchFamily.SHOW_LOCAL_IDS).addPreference(toggle(context, Settings.HIDE_PROFILE_PICTURES,
                        L10n.t("Hide a person's profile picture"),
                        L10n.t("A person's profile menu gets Hide profile picture. You then see their first letters on a colored circle "
                                + "instead of their picture, everywhere Telegram shows it, on the account you picked it on. "
                                + "Only this phone changes. Undo it from the same menu.")));
            }
            // The menu row rides on the ID rows; the long press on the name needs its own hook.
            on(pages, PatchFamily.SHOW_LOCAL_IDS).addPreference(toggle(context, Settings.COPY_PROFILE_NAME, L10n.t("Copy profile names"),
                    PatchFamily.Capability.PROFILE_NAME_PRESS.installed()
                            ? L10n.t("Long press the name at the top of a person's, bot's, group's or channel's profile to copy it. "
                                    + "The profile's menu gets Copy name too.")
                            : L10n.t("A profile's menu gets Copy name, which copies the name of a person, bot, group or channel.")));
            if (PatchFamily.Capability.ADMIN_LIST.installed()) {
                on(pages, PatchFamily.SHOW_LOCAL_IDS).addPreference(toggle(context, Settings.ADMIN_LIST, L10n.t("Show a group's or channel's administrators"),
                        L10n.t("A group's or channel's profile menu gets Administrators, with the count, even when you aren't an "
                                + "admin there. It lists each admin with their title, and tapping one shows the admin rights "
                                + "Telegram reports for them. Telegram is asked for the list when you open it. Some chats only "
                                + "share it with their admins.")));
            }
            if (PatchFamily.Capability.PACK_CREATOR.installed()) {
                on(pages, PatchFamily.SHOW_LOCAL_IDS).addPreference(toggle(context, Settings.SHOW_PACK_CREATOR, L10n.t("Show who made a sticker pack"),
                        L10n.t("A sticker or emoji pack's menu gets Pack creator. It opens a chat with the account that "
                                + "made the pack when Telegram already knows them on this phone, and copies their ID when it "
                                + "doesn't. Nothing is asked of Telegram. Telegram's own packs don't get it.")));
            }
        }
        if (build.contains(PatchFamily.HOLIDAY_LOOK)) {
            on(pages, PatchFamily.HOLIDAY_LOOK).addPreference(toggle(context, Settings.HOLIDAY_LOOK, L10n.t("New Year look all year"),
                    PatchFamily.HOLIDAY_LOOK.coverageSummary(L10n.t("Shows Telegram's Santa hat and New Year snow all year, not only around New Year."
                            + " Snow falls on the chat list's top bar and on chat backgrounds once Wallpaper rotation is on under Power Saving, in Effects in Chats."))));
            if (PatchFamily.Capability.TITLE_EMOJI.installed()) {
                on(pages, PatchFamily.HOLIDAY_LOOK).addPreference(titleEmojiRow(context));
            }
            if (PatchFamily.Capability.CHAT_LIST_TITLE.installed()) {
                on(pages, PatchFamily.HOLIDAY_LOOK).addPreference(toggle(context, Settings.CHAT_LIST_TITLE, L10n.t("Your own chat list title"),
                        L10n.t("Shows text of your choice in place of Telegram's name at the top of the chat list, in the title's own "
                                + "font and color. It stays on this phone. Restart Telegram to see the change.")));
                on(pages, PatchFamily.HOLIDAY_LOOK).addPreference(chatListTitleRow(context));
            }
            if (PatchFamily.Capability.CHAT_LIST_BANNER.installed()) {
                on(pages, PatchFamily.HOLIDAY_LOOK).addPreference(chatListBannerRow(context));
                on(pages, PatchFamily.HOLIDAY_LOOK).addPreference(bannerPercentRow(context, BANNER_OPACITY_ROW,
                        L10n.t("Banner opacity"), Settings.CHAT_LIST_BANNER_OPACITY, ChatListBanner.OPACITIES,
                        HushTelegramPreferenceFragment::bannerOpacitySummary));
                on(pages, PatchFamily.HOLIDAY_LOOK).addPreference(bannerPercentRow(context, BANNER_ZOOM_ROW,
                        L10n.t("Banner picture zoom"), Settings.CHAT_LIST_BANNER_ZOOM, ChatListBanner.ZOOMS,
                        HushTelegramPreferenceFragment::bannerZoomSummary));
            }
            if (PatchFamily.Capability.CENTERED_TITLES.installed()) {
                on(pages, PatchFamily.HOLIDAY_LOOK).addPreference(toggle(context, Settings.CENTERED_TITLES, L10n.t("Centered titles"),
                        L10n.t("Puts each screen's title in the middle of the top bar, with its subtitle under it. A title too long "
                                + "to sit in the middle without running under the back arrow or the buttons stays where Telegram puts "
                                + "it. Restart Telegram to see the change.")));
            }
        }
        if (build.contains(PatchFamily.USE_SYSTEM_FONT)) {
            on(pages, PatchFamily.USE_SYSTEM_FONT).addPreference(toggle(context, Settings.USE_SYSTEM_FONT, L10n.t("Use system font"),
                    PatchFamily.USE_SYSTEM_FONT.coverageSummary(L10n.t("Bold, italic and code text use your phone's font instead of Telegram's built-in "
                            + "one. Restart Telegram to see the change."))));
            if (PatchFamily.Capability.CUSTOM_FONT.installed()) {
                on(pages, PatchFamily.USE_SYSTEM_FONT).addPreference(fontFileRow(context));
            }
            if (PatchFamily.Capability.CODE_FONT.installed()) {
                on(pages, PatchFamily.USE_SYSTEM_FONT).addPreference(codeFontRow(context));
            }
            if (PatchFamily.Capability.SYSTEM_EMOJI.installed()) {
                on(pages, PatchFamily.USE_SYSTEM_FONT).addPreference(toggle(context, Settings.USE_SYSTEM_EMOJI, L10n.t("Use system emoji"),
                        L10n.t("Emoji in chats, the chat list, the message box and the emoji keyboard are drawn in your phone's style "
                                + "instead of Telegram's. Animated and custom emoji stay as they are, and so does any emoji your phone "
                                + "can't draw. Restart Telegram to see the change.")));
            }
        }
        if (build.contains(PatchFamily.AMOLED_BLACK)) {
            on(pages, PatchFamily.AMOLED_BLACK).addPreference(toggle(context, Settings.AMOLED_BLACK, L10n.t("AMOLED black"),
                    PatchFamily.AMOLED_BLACK.coverageSummary(L10n.t("Night and Dark themes use pure black screens. Message bubbles and menus keep "
                            + "their colors. Restart Telegram to see the change."))));
            // Finding the list pages' colors takes Android 13, so older phones don't get the rows.
            if (PatchFamily.Capability.LIST_BACKGROUND.installed() && ListBackground.supported()) {
                SwitchPreference lists = toggle(context, Settings.LIST_BACKGROUND, L10n.t("Picture behind the lists"),
                        L10n.t("Shows a picture from your gallery behind the chat list, Settings, profiles and the other lists. "
                                + "Chats keep their wallpaper, and menus and dialogs stay solid. Works with Telegram's built-in themes."));
                lists.setOnPreferenceChangeListener((row, value) -> {
                    // Turned on with no picture yet: straight to the gallery, the way the row goes.
                    if (Boolean.TRUE.equals(value) && !SavedPicture.present(context, SavedPicture.LIST_BACKGROUND)) {
                        pickPicture(LIST_BACKGROUND_REQUEST);
                    }
                    Utils.runOnMainThreadDelayed(ListBackground::changed, 0);
                    return true;
                });
                on(pages, PatchFamily.AMOLED_BLACK).addPreference(lists);
                on(pages, PatchFamily.AMOLED_BLACK).addPreference(listBackgroundRow(context));
            }
            if (PatchFamily.Capability.CHAT_WALLPAPERS.installed()) {
                on(pages, PatchFamily.AMOLED_BLACK).addPreference(toggle(context, Settings.IGNORE_CHAT_WALLPAPERS, L10n.t("Ignore wallpapers others set"),
                        L10n.t("A wallpaper the other person picked for your chat, or one an admin set for a group or channel, doesn't show. "
                                + "Your own wallpaper shows instead, and nothing changes for them. Applies to chats you open after turning it on.")));
            }
            if (PatchFamily.Capability.PLAIN_REPLIES.installed()) {
                on(pages, PatchFamily.AMOLED_BLACK).addPreference(toggle(context, Settings.PLAIN_REPLIES, L10n.t("Plain replies and quotes"),
                        L10n.t("Replies, quotes and link previews use your theme's color instead of the one each person or channel picked for "
                                + "their name. The two-color stripes and the emoji behind them go away too.")));
            }
        }
        if (build.contains(PatchFamily.DYNAMIC_COLORS)) {
            SwitchPreference dynamic = toggle(context, Settings.DYNAMIC_COLORS, L10n.t("Dynamic colors"), DynamicColors.supported()
                    ? PatchFamily.DYNAMIC_COLORS.coverageSummary(L10n.t("Telegram's built-in themes use the colors your phone takes from its "
                            + "wallpaper. Themes you installed keep their own. Restart Telegram to see the change."))
                    : L10n.t("Needs Android 12 or newer."));
            dynamic.setEnabled(DynamicColors.supported());
            on(pages, PatchFamily.DYNAMIC_COLORS).addPreference(dynamic);
        }
        if (build.contains(PatchFamily.EXACT_NUMBERS)) {
            on(pages, PatchFamily.EXACT_NUMBERS).addPreference(toggle(context, Settings.EXACT_NUMBERS, L10n.t("Exact numbers"),
                    PatchFamily.EXACT_NUMBERS.coverageSummary(L10n.t("Member, subscriber, view, reply and reaction counts show in full, like 12,345 "
                            + "instead of 12.3K."))));
        }
        if (build.contains(PatchFamily.HIDE_KEYBOARD_ON_SCROLL)) {
            on(pages, PatchFamily.HIDE_KEYBOARD_ON_SCROLL).addPreference(toggle(context, Settings.HIDE_KEYBOARD_ON_SCROLL, L10n.t("Hide keyboard on scroll"),
                    PatchFamily.HIDE_KEYBOARD_ON_SCROLL.coverageSummary(L10n.t("The keyboard closes when you start scrolling a chat. The emoji and sticker panel"
                            + " stays open."))));
        }
        if (build.contains(PatchFamily.SWIPE_BACK_ON_PROFILES)) {
            on(pages, PatchFamily.SWIPE_BACK_ON_PROFILES).addPreference(toggle(context, Settings.SWIPE_BACK_ON_PROFILES, L10n.t("Swipe back on profiles"),
                    PatchFamily.SWIPE_BACK_ON_PROFILES.coverageSummary(L10n.t("Swiping right on a profile's photos or media tabs goes back, like the rest of "
                            + "the profile, instead of showing the previous photo or tab."))));
        }
        if (build.contains(PatchFamily.MESSAGE_SECONDS)) {
            on(pages, PatchFamily.MESSAGE_SECONDS).addPreference(toggle(context, Settings.MESSAGE_SECONDS, L10n.t("Message times with seconds"),
                    PatchFamily.MESSAGE_SECONDS.coverageSummary(L10n.t("Each message's time includes seconds, like 9:41:27 PM, so messages sent close "
                            + "together are easy to tell apart."))));
        }
        if (build.contains(PatchFamily.ALLOW_CHAT_BLUR)) {
            on(pages, PatchFamily.ALLOW_CHAT_BLUR).addPreference(toggle(context, Settings.ALLOW_CHAT_BLUR, L10n.t("Allow chat blur on slower phones"),
                    PatchFamily.ALLOW_CHAT_BLUR.coverageSummary(L10n.t("Telegram only blurs chat headers and panels on fast phones. This lets any phone "
                            + "do it, once Blur in chat is on under Power saving."))));
            if (PatchFamily.Capability.SLOWER_PHONE.installed()) {
                on(pages, PatchFamily.ALLOW_CHAT_BLUR).addPreference(toggle(context, Settings.SLOWER_PHONE,
                        L10n.t("Treat this phone as a slower one"), L10n.t("Telegram does less, as on a slow phone. Animated "
                                + "stickers and emoji play at 30 frames a second, the camera uses a lower resolution, and Power "
                                + "saving starts from its low preset until you change it. Allow chat blur on slower phones "
                                + "still keeps the blur. Restart Telegram to see the change.")));
            }
            if (PatchFamily.Capability.LIMIT_60_HZ.installed()) {
                on(pages, PatchFamily.ALLOW_CHAT_BLUR).addPreference(toggle(context, Settings.LIMIT_60_HZ,
                        L10n.t("Limit the screen to 60 Hz"), L10n.t("Telegram asks the screen for 60 Hz instead of its top "
                                + "rate. It uses less battery, and scrolling looks less smooth. Restart Telegram to see the "
                                + "change.")));
            }
            if (PatchFamily.Capability.PHONE_LAYOUT.installed()) {
                on(pages, PatchFamily.ALLOW_CHAT_BLUR).addPreference(toggle(context, Settings.PHONE_LAYOUT,
                        L10n.t("Use the phone layout on a tablet"), L10n.t("On a tablet, Telegram shows one screen at a "
                                + "time like it does on a phone, instead of the chat list beside the open chat. Phones "
                                + "don't change. Restart Telegram to see the change.")));
            }
        }
        if (build.contains(PatchFamily.NO_HAPTICS)) {
            on(pages, PatchFamily.NO_HAPTICS).addPreference(toggle(context, Settings.NO_HAPTICS, L10n.t("Stop vibrations on taps"),
                    PatchFamily.NO_HAPTICS.coverageSummary(L10n.t("Taps, long presses, swipes and wrong entries no longer vibrate the phone. "
                            + "Incoming calls still vibrate, and notifications follow your own settings."))));
        }
        if (build.contains(PatchFamily.REACTION_EFFECTS_OFF)) {
            on(pages, PatchFamily.REACTION_EFFECTS_OFF).addPreference(toggle(context, Settings.REACTION_EFFECTS_OFF, L10n.t("Turn off reaction effects"),
                    PatchFamily.REACTION_EFFECTS_OFF.coverageSummary(L10n.t("When someone reacts to a message, the emoji doesn't fly across the screen and "
                            + "burst. The reaction still shows on the message."))));
        }
        if (build.contains(PatchFamily.HIDE_STICKER_TIME)) {
            on(pages, PatchFamily.HIDE_STICKER_TIME).addPreference(toggle(context, Settings.HIDE_STICKER_TIME, L10n.t("Hide time on stickers"),
                    PatchFamily.HIDE_STICKER_TIME.coverageSummary(L10n.t("Stickers and big animated emoji no longer show the time and read checks in their"
                            + " corner. Other messages keep their time."))));
        }
        if (build.contains(PatchFamily.CHANGE_STICKER_SIZE)) {
            PreferenceCategory page = on(pages, PatchFamily.CHANGE_STICKER_SIZE);
            page.addPreference(toggle(context, Settings.CHANGE_STICKER_SIZE, L10n.t("Change sticker size"),
                    PatchFamily.CHANGE_STICKER_SIZE.coverageSummary(L10n.t("Stickers in chats show at the size you pick below. "
                            + "Animated emoji and dice keep Telegram's size. A chat picks this up the next time you open it."))));
            page.addPreference(stickerSizeRow(context));
            if (PatchFamily.Capability.KEEP_STICKER_CACHE.installed()) {
                page.addPreference(toggle(context, Settings.KEEP_STICKER_CACHE, L10n.t("Keep downloaded stickers"),
                        L10n.t("Telegram's automatic cache cleanup leaves sticker files alone, so sticker packs you've used don't "
                                + "download again. Clearing the cache yourself still removes them.")));
            }
            if (PatchFamily.Capability.STICKER_PANEL_SIZE.installed()) page.addPreference(stickerPanelRow(context));
            if (PatchFamily.Capability.RECENT_STICKERS.installed()) page.addPreference(recentStickersRow(context));
            if (PatchFamily.Capability.CACHE_SIZE_LIMIT.installed()) page.addPreference(cacheSizeRow(context));
        }
        if (build.contains(PatchFamily.HIDE_CHANNEL_BUTTONS)) {
            on(pages, PatchFamily.HIDE_CHANNEL_BUTTONS).addPreference(toggle(context, Settings.HIDE_CHANNEL_BUTTONS, L10n.t("Hide channel bar buttons"),
                    L10n.t("Search, Direct messages and Info leave the bar at the bottom of a channel. "
                            + "Mute and Join stay, and tapping the channel's name at the top still opens its info. A channel picks "
                            + "this up the next time you open it.")));
            if (PatchFamily.Capability.HIDE_CHANNEL_MUTE.installed()) {
                on(pages, PatchFamily.HIDE_CHANNEL_BUTTONS).addPreference(toggle(context, Settings.HIDE_CHANNEL_MUTE,
                        L10n.t("Hide channel Mute button"), L10n.t("The bar at the bottom of a channel you've joined goes away, along with its "
                                + "Mute button and the Search and Info buttons beside it. Channels you haven't joined still show "
                                + "Join. To mute a channel, open its info. A channel picks this up the next time you open it.")));
            }
            if (PatchFamily.Capability.HIDE_CHANNEL_SHARE.installed()) {
                on(pages, PatchFamily.HIDE_CHANNEL_BUTTONS).addPreference(toggle(context, Settings.HIDE_CHANNEL_SHARE,
                        L10n.t("Hide channel share button"), L10n.t("The round share button beside channel posts goes away, in the "
                                + "channel and wherever a post is forwarded. A post's own menu still forwards it. Bots and Saved "
                                + "Messages keep theirs. A chat picks this up the next time you open it.")));
            }
            if (PatchFamily.Capability.CLASSIC_CHANNEL_BAR.installed()) {
                on(pages, PatchFamily.HIDE_CHANNEL_BUTTONS).addPreference(toggle(context, Settings.CLASSIC_CHANNEL_BAR,
                        L10n.t("Classic channel bottom bar"), L10n.t("Shows the classic Join and Mute buttons at the bottom of "
                                + "channels instead of the News menu, with Add to News in the chat menu. A channel picks this up "
                                + "the next time you open it.")));
            }
        }
        if (build.contains(PatchFamily.HIDE_SEND_AS)) {
            on(pages, PatchFamily.HIDE_SEND_AS).addPreference(toggle(context, Settings.HIDE_SEND_AS, L10n.t("Hide Send as button"),
                    PatchFamily.HIDE_SEND_AS.coverageSummary(L10n.t("Your picture next to the message box goes away in groups and channels where you "
                            + "could post as a channel, while you're posting as yourself. Once you pick a channel it shows again, so you "
                            + "can always see who you're posting as. To pick one, turn this off first. A chat picks this up the next "
                            + "time you open it."))));
            if (PatchFamily.Capability.MESSAGE_BAR_BUTTONS.installed()) {
                on(pages, PatchFamily.HIDE_SEND_AS).addPreference(toggle(context, Settings.HIDE_GIFT_BUTTON, L10n.t("Hide gift button"),
                        L10n.t("The gift next to the message box goes away in private chats. You can still send one from someone's profile. "
                                + "A chat picks this up the next time you open it.")));
                on(pages, PatchFamily.HIDE_SEND_AS).addPreference(toggle(context, Settings.HIDE_COMMANDS_BUTTON, L10n.t("Hide bot commands button"),
                        L10n.t("The / button next to the message box goes away. Typing / still lists the bot commands or your quick replies, "
                                + "and a bot's own keyboard button stays. A chat picks this up the next time you open it.")));
                on(pages, PatchFamily.HIDE_SEND_AS).addPreference(toggle(context, Settings.HIDE_SILENT_BELL, L10n.t("Hide channel bell"),
                        L10n.t("In channels you post in, the bell next to the message box goes away and keeps the setting it had. Holding the send "
                                + "button still sends one post without sound. A channel picks this up the next time you open it.")));
            }
            if (PatchFamily.Capability.AI_BUTTONS.installed()) {
                on(pages, PatchFamily.HIDE_SEND_AS).addPreference(toggle(context, Settings.HIDE_AI_BUTTONS, L10n.t("Hide AI buttons"),
                        L10n.t("Telegram's AI buttons go away from the message box, captions and the format editor, and so do Rewrite with AI "
                                + "on the send button and Enhance on voice recordings and dictation. Everything else about writing, dictating "
                                + "and sending stays the same. A chat picks this up the next time you open it.")));
            }
        }
        if (build.contains(PatchFamily.HIDE_FEATURES_AND_INVITE)) {
            on(pages, PatchFamily.HIDE_FEATURES_AND_INVITE).addPreference(toggle(context, Settings.HIDE_FEATURES_AND_INVITE, L10n.t("Hide Telegram Features and Invite Friends"),
                    PatchFamily.HIDE_FEATURES_AND_INVITE.coverageSummary(L10n.t("Removes the Telegram Features row from Settings and Invite Friends from "
                            + "Contacts. With no contacts yet, the invite list goes too."))));
        }
    }

    /** The Privacy page: the report and preview switches lead. */
    private void addPrivacyPage(Context context, Map<PatchFamily.Page, PreferenceCategory> pages, Set<PatchFamily> build) {
        if (build.contains(PatchFamily.DISABLE_ANALYTICS) || build.contains(PatchFamily.DISABLE_CALL_DEBUG)
                || build.contains(PatchFamily.DISABLE_DRAFT_PREVIEWS) || build.contains(PatchFamily.GALLERY_CAMERA_ON_TAP)) {
            PreferenceCategory privacy = pages.get(PatchFamily.Page.PRIVACY);
            if (build.contains(PatchFamily.DISABLE_ANALYTICS)) {
                privacy.addPreference(toggle(context, Settings.DISABLE_ANALYTICS, L10n.t("Stop usage reports"),
                    PatchFamily.DISABLE_ANALYTICS.coverageSummary(L10n.t("Stops usage reports to Telegram, like how long you read each channel post and what "
                            + "you tap on Premium screens. Messages and calls work as before."))));
                // Ghost mode and its parts: each part needs Ghost mode on, which starts off.
                if (PatchFamily.Capability.GHOST_MODE.installed()) {
                    privacy.addPreference(toggle(context, Settings.GHOST_MODE, L10n.t("Ghost mode"),
                            L10n.t("Read chats and watch stories without anyone being told. Sending a message in a chat still marks "
                                    + "it read, and your other devices keep showing it unread.")));
                    privacy.addPreference(toggle(context, Settings.GHOST_READS, L10n.t("No read receipts"),
                            L10n.t("Messages you read stay unread for the people who sent them, in private chats, groups and secret "
                                    + "chats, and voice messages you play stay unplayed. Works with Ghost mode on.")));
                    privacy.addPreference(toggle(context, Settings.GHOST_READ_AFTER_SEND, L10n.t("Read after you reply"),
                            L10n.t("When you send a message in a chat, the read receipt Ghost mode held back there goes out too, so your "
                                    + "other devices stop showing it unread. Works with Ghost mode and No read receipts on.")));
                    privacy.addPreference(toggle(context, Settings.GHOST_STORIES, L10n.t("View stories anonymously"),
                            L10n.t("Stories you watch don't add you to their viewer list. Works with Ghost mode on.")));
                    privacy.addPreference(toggle(context, Settings.GHOST_TYPING, L10n.t("Hide typing"),
                            L10n.t("Other people don't see that you're typing, recording or sending a file. Works with Ghost mode on.")));
                    privacy.addPreference(toggle(context, Settings.GHOST_ONLINE, L10n.t("Hide online status"),
                            L10n.t("Telegram isn't told that you're online while you use it. Going offline still goes out. Works with Ghost mode on.")));
                    privacy.addPreference(toggle(context, Settings.GHOST_BUTTON, L10n.t("Ghost mode button"),
                            L10n.t("A ghost at the top of the chat list turns Ghost mode on and off with a tap. It's filled while Ghost mode is on.")));
                    privacy.addPreference(toggle(context, Settings.GHOST_READS_BUTTON, L10n.t("Read receipts button"),
                            L10n.t("A double check at the top of the chat list sends the read receipts Ghost mode is holding for the "
                                    + "account you're on, from chats read since Telegram last started. Send read receipts in a "
                                    + "chat's menu sends just that chat's. Shows with Ghost mode and No read receipts on.")));
                    // The exceptions are picked from the hidden chats' list and long press item.
                    if (PatchFamily.Capability.HIDDEN_CHATS.installed()) {
                        privacy.addPreference(toggle(context, Settings.GHOST_CHATS, L10n.t("Ghost mode exceptions"),
                                L10n.t("The chats you pick work the other way around. While Ghost mode is on they act as usual, "
                                        + "and while it's off the Ghost mode switches above apply there. Long press chats in the chat "
                                        + "list and use the three dots to add them. Online status follows Ghost mode everywhere.")));
                        privacy.addPreference(ghostChatsRow(context));
                        privacy.addPreference(toggle(context, Settings.FAKE_TYPING, L10n.t("Fake typing"),
                                L10n.t("Adds Fake typing to the three dots menu when you long press chats in the chat list. The chats you "
                                        + "pick show you typing for 10 minutes, or until you pick them again, even with Ghost mode on.")));
                    }
                }
                if (PatchFamily.Capability.RECEIVE_ONLY.installed()) {
                    privacy.addPreference(toggle(context, Settings.RECEIVE_ONLY, L10n.t("Receive only mode"),
                            L10n.t("The accounts you pick below can read but not write. Messages, reactions, drafts and typing "
                                    + "stay on this phone and show an error. Reading, files and read receipts work. Works with this switch on.")));
                    addAccountRows(context, privacy, false);
                }
                if (PatchFamily.Capability.POWER_OFF_ACCOUNTS.installed()) {
                    SwitchPreference powerOff = toggle(context, Settings.POWER_OFF_ACCOUNTS, L10n.t("Power off accounts"),
                            L10n.t("The accounts you pick below send nothing. Telegram's connection can still stay open in the "
                                    + "background, so it may still receive messages and notifications. Works with this switch on."));
                    powerOff.setOnPreferenceChangeListener((row, value) -> {
                        AccountGuard.masterChanged(Boolean.TRUE.equals(value));
                        return true;
                    });
                    privacy.addPreference(powerOff);
                    addAccountRows(context, privacy, true);
                }
                if (PatchFamily.Capability.INSTANT_LOCK.installed()) {
                    privacy.addPreference(toggle(context, Settings.INSTANT_LOCK, L10n.t("Instant lock"),
                            L10n.t("With a Telegram passcode set, Telegram locks a second or two after you leave it instead "
                                    + "of waiting for Auto-lock. Turning this off brings your Auto-lock time back.")));
                }
                if (PatchFamily.Capability.SENT_PHOTO_DETAILS.installed()) {
                    privacy.addPreference(toggle(context, Settings.CLEAN_SENT_PHOTOS, L10n.t("Clean photos sent as files"),
                            L10n.t("A photo you send as a file (JPEG, PNG, WebP or HEIC) loses its location, camera model and other "
                                    + "hidden details first. The picture stays the same, but a JPEG's extra HDR brightness and motion "
                                    + "clip go too. A photo that can't be cleaned isn't sent.")));
                }
                if (PatchFamily.Capability.DURESS_WIPE.installed()) {
                    SwitchPreference duress = toggle(context, Settings.DURESS_WIPE, L10n.t("Duress passcode"),
                            L10n.t("Typing the duress passcode on Telegram's lock screen logs out or deletes accounts, as "
                                    + "picked below, and clears what HushTelegram kept, like deleted messages, edit history "
                                    + "and call recordings. It needs a Telegram passcode and starts off."));
                    duress.setOnPreferenceChangeListener((row, value) -> {
                        if (!Boolean.TRUE.equals(value)) return true;
                        if (!AppPasscode.isSet()) {
                            Utils.showToastLong(L10n.t("Set a Telegram passcode first."));
                            return false;
                        }
                        if (DuressWipe.isSet()) {
                            warnIfDuressDeletes();
                            return true;
                        }
                        // Nothing to type yet: the switch goes on once a code is saved.
                        askDuressPasscode(() -> {
                            ((SwitchPreference) row).setChecked(true);
                            warnIfDuressDeletes();
                        });
                        return false;
                    });
                    privacy.addPreference(duress);
                    privacy.addPreference(duressPasscodeRow(context));
                    privacy.addPreference(duressActionRow(context));
                    // Left on by an earlier build, it still keeps the passcode from logging out, so it shows to be turned off.
                    if (DecoyAccounts.installed() || Settings.DECOY_ACCOUNTS.savedValue()) {
                        privacy.addPreference(decoyAccountsSwitch(context));
                        privacy.addPreference(decoyAccountsRow(context));
                    }
                }
                if (PatchFamily.Capability.QUIET_SIGN_UP.installed()) {
                    privacy.addPreference(toggle(context, Settings.QUIET_SIGN_UP, L10n.t("Don't notify contacts"),
                            L10n.t("When you sign up a phone number that's new to Telegram, people who have it saved aren't "
                                    + "told you joined. Accounts that already exist aren't affected.")));
                }
                if (PatchFamily.Capability.SESSION_DEVICE.installed()) privacy.addPreference(sessionDeviceRow(context));
                if (PatchFamily.Capability.DELETE_ACCOUNT.installed()) privacy.addPreference(deleteAccountRow(context));
            }
            if (build.contains(PatchFamily.DISABLE_CALL_DEBUG)) {
                privacy.addPreference(toggle(context, Settings.DISABLE_CALL_DEBUG, L10n.t("Stop call diagnostics"),
                        PatchFamily.DISABLE_CALL_DEBUG.coverageSummary(L10n.t("Stops your phone from automatically sending call problem reports and log files "
                                + "when Telegram's server asks for them."))));
                // Off as shipped: saving a call is the user's choice, and the other person isn't asked.
                if (PatchFamily.Capability.CALL_RECORDING.installed()) {
                    privacy.addPreference(toggle(context, Settings.RECORD_CALLS, L10n.t("Record calls"), recordCallsSummary()));
                    privacy.addPreference(recordWhichRow(context));
                    // The chats are picked from the hidden chats' list and long press item, as Ghost mode exceptions are.
                    if (PatchFamily.Capability.HIDDEN_CHATS.installed()) privacy.addPreference(recordChatsRow(context));
                    privacy.addPreference(recordKeepRow(context));
                }
                if (PatchFamily.Capability.CALL_RECORD_BUTTON.installed()) {
                    privacy.addPreference(toggle(context, Settings.RECORD_CALL_BUTTON, L10n.t("Record button on calls"),
                            L10n.t("A button on the call and voice chat screens records just that call, or stops recording it when Record calls is on.")));
                }
                if (PatchFamily.Capability.CALL_VIDEO_RECORDING.installed()) {
                    privacy.addPreference(toggle(context, Settings.RECORD_CALLS_VIDEO, L10n.t("Record video too"),
                            L10n.f("Saves the camera or shared screen that's on stage with the call's sound in one .mp4. With several on "
                                    + "and none on stage, you pick one. The record button shows on every call, and Opus isn't used. "
                                    + "Files go to %1$s, or the folder you picked.", L10n.isolate(CallRecorder.videoFolder()))));
                }
                if (PatchFamily.Capability.CALL_RECORDING.installed() || PatchFamily.Capability.CALL_RECORD_BUTTON.installed()) {
                    privacy.addPreference(recordFolderRow(context));
                    // Android 9 can't write an .ogg, so it has nothing to choose.
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        privacy.addPreference(toggle(context, Settings.RECORD_CALLS_OPUS, L10n.t("Save recordings as Opus"),
                                L10n.t("Files about half the size, ending in .ogg. Some older players can't open them.")));
                    }
                    privacy.addPreference(toggle(context, Settings.RECORD_CALLS_NOTIFY, L10n.t("Notify when a call is saved"),
                            L10n.t("A tap on the notification plays the recording. Its buttons share it or send it to your Saved Messages.")));
                }
                if (PatchFamily.Capability.CALL_VOICE_CHANGER.installed()) {
                    privacy.addPreference(toggle(context, Settings.CALL_VOICE_CHANGER, L10n.t("Change my voice in calls"),
                            L10n.t("Everyone else in calls, voice chats and live streams hears you in the voice below. Turn this on "
                                    + "before you join. The voice chat menu has a row that turns it off for that call.")));
                    privacy.addPreference(callVoiceRow(context));
                    privacy.addPreference(callPitchRow(context));
                }
            }
            if (build.contains(PatchFamily.DISABLE_DRAFT_PREVIEWS)) {
                privacy.addPreference(toggle(context, Settings.DISABLE_DRAFT_PREVIEWS, L10n.t("No previews before sending"),
                        PatchFamily.DISABLE_DRAFT_PREVIEWS.coverageSummary(L10n.t("Telegram doesn't look up link previews for messages you haven't sent yet, "
                                + "including shares, polls, story links and bots. Sent messages still get one."))));
                if (PatchFamily.Capability.LOCAL_DRAFTS.installed()) {
                    privacy.addPreference(toggle(context, Settings.LOCAL_DRAFTS, L10n.t("Keep drafts on this phone"),
                            L10n.t("A message you start but don't send stays on this phone and stops syncing to your other "
                                    + "devices. Clearing a draft still clears it there.") + " "
                                    + L10n.t("This covers every account in this Telegram app.")));
                }
                if (PatchFamily.Capability.LOCAL_SEARCH.installed()) {
                    privacy.addPreference(toggle(context, Settings.LOCAL_SEARCH, L10n.t("Keep searches on this phone"),
                            L10n.t("What you type in the main search isn't sent to Telegram, except in the Posts tab. The "
                                    + "Chats tab finds your chats and contacts on this phone, plus recent searches, but not "
                                    + "messages or public accounts. Channels, Apps, the media tabs and chat or date filters "
                                    + "don't search for typed text. Search inside a chat still goes to Telegram.")));
                }
                if (PatchFamily.Capability.ADVANCED_SEARCH.installed()) {
                    privacy.addPreference(toggle(context, Settings.ADVANCED_SEARCH, L10n.t("Search operators and regex"),
                            L10n.t("Message search takes from:@name, type:photo (or video, voice, round, music, gif, sticker, "
                                    + "file, link, forwarded), ext:pdf, after:2026-01-31, before:2026-02-28, -word and "
                                    + "\"exact phrase\". Search bars get a Regex and a Match case button.") + "\n\n"
                            + L10n.t("Telegram's server handles the words, the dates, one type and, inside a chat, the "
                                    + "sender. This phone checks the rest on the results as they load, in file names and "
                                    + "link addresses too. Regex and searches without a word also look through messages "
                                    + "saved on this phone.") + "\n\n"
                            + L10n.t("While Keep searches on this phone is on, the main search still finds no messages.")));
                }
                if (PatchFamily.Capability.LINK_PREVIEW_RULES.installed()) {
                    privacy.addPreference(toggle(context, Settings.LINK_PREVIEW_RULES, L10n.t("Fix link previews"),
                            L10n.t("When you send a link to a site in your rules, its preview comes from the other site "
                                    + "the rule names, like fixupx.com for x.com. Your message keeps the link you typed.")));
                    privacy.addPreference(linkPreviewRulesRow(context));
                }
            }
            if (build.contains(PatchFamily.GALLERY_CAMERA_ON_TAP)) {
                privacy.addPreference(toggle(context, Settings.GALLERY_CAMERA_ON_TAP, L10n.t("Camera only on tap"),
                        PatchFamily.GALLERY_CAMERA_ON_TAP.coverageSummary(L10n.t("Opening the attachment gallery doesn't start the camera or ask for camera "
                                + "access. Tap the camera tile to start it."))));
            }
        }
        if (build.contains(PatchFamily.HIDE_PHONE_NUMBER)) {
            on(pages, PatchFamily.HIDE_PHONE_NUMBER).addPreference(toggle(context, Settings.HIDE_PHONE_NUMBER, L10n.t("Hide phone number"),
                    PatchFamily.HIDE_PHONE_NUMBER.coverageSummary(L10n.t("Your own phone number shows as dots in Settings and your profile,"
                            + " which helps with screenshots. Others' numbers stay visible."))));
            if (PatchFamily.Capability.SHARE_NUMBER_UNTICKED.installed()) {
                on(pages, PatchFamily.HIDE_PHONE_NUMBER).addPreference(toggle(context, Settings.SHARE_NUMBER_UNTICKED,
                        L10n.t("Don't share my number by default"),
                        L10n.t("When you add someone as a contact from their chat, Telegram ticks the box that shares your phone "
                                + "number with them. With this on, the box starts clear and your number goes only if you tick it.")));
            }
        }
        if (build.contains(PatchFamily.SUPPRESS_SCREENSHOT_NOTIFICATION)) {
            on(pages, PatchFamily.SUPPRESS_SCREENSHOT_NOTIFICATION).addPreference(toggle(context,
                    Settings.SUPPRESS_SCREENSHOT_NOTIFICATION, L10n.t("Suppress screenshot notification"),
                    PatchFamily.SUPPRESS_SCREENSHOT_NOTIFICATION.coverageSummary(L10n.t(
                            "Telegram no longer tells the other person in a secret chat when you take a screenshot."))));
            if (PatchFamily.Capability.SECURE_WINDOWS.installed()) {
                on(pages, PatchFamily.SUPPRESS_SCREENSHOT_NOTIFICATION).addPreference(toggle(context,
                        Settings.HIDE_FROM_SCREENSHOTS, L10n.t("Hide Telegram from screenshots"),
                        L10n.t("Screenshots are blocked, and screen recordings, casts, shared screens and the recent apps list show a "
                                + "blank screen instead of Telegram. It overrides Allow screenshots. Notifications and the keyboard "
                                + "aren't covered.")));
            }
        }
        if (build.contains(PatchFamily.BYPASS_CHANNEL_RESTRICTIONS)) {
            on(pages, PatchFamily.BYPASS_CHANNEL_RESTRICTIONS).addPreference(toggle(context,
                    Settings.BYPASS_CHANNEL_RESTRICTIONS, L10n.t("Bypass channel restrictions"),
                    PatchFamily.BYPASS_CHANNEL_RESTRICTIONS.coverageSummary(L10n.t(
                            "Channels and chats that block forwarding and saving let you forward messages and save media."))));
            boolean restricted = PatchFamily.Capability.OPEN_RESTRICTED_CHATS.installed();
            boolean banned = PatchFamily.Capability.BANNED_CHANNEL_WEB.installed();
            if (restricted || banned) {
                List<String> summary = new ArrayList<>();
                if (restricted) {
                    summary.add(L10n.t("Channels, groups and messages Telegram says are unavailable for copyright or local "
                            + "law open anyway, as long as Telegram still sends them."));
                }
                if (banned) {
                    summary.add(L10n.t("A channel that banned you offers Open on the web, which shows its public posts in your browser."));
                }
                on(pages, PatchFamily.BYPASS_CHANNEL_RESTRICTIONS).addPreference(toggle(context, Settings.OPEN_RESTRICTED_CHATS,
                        L10n.t("Open restricted channels"), String.join(" ", summary)));
            }
        }
        if (build.contains(PatchFamily.BYPASS_INTEGRITY_CHECK)) {
            on(pages, PatchFamily.BYPASS_INTEGRITY_CHECK).addPreference(toggle(context,
                    Settings.BYPASS_INTEGRITY_CHECK, L10n.t("Bypass integrity check"),
                    PatchFamily.BYPASS_INTEGRITY_CHECK.coverageSummary(L10n.t(
                            "Telegram's two emulator checks always say this phone isn't an emulator."))));
        }
        if (build.contains(PatchFamily.AUTO_FORWARDING)) {
            on(pages, PatchFamily.AUTO_FORWARDING).addPreference(toggle(context, Settings.AUTO_FORWARDING,
                    L10n.t("Auto-forwarding rules"),
                    PatchFamily.AUTO_FORWARDING.coverageSummary(L10n.t(
                            "New messages in a chat are forwarded to another chat by the rules below. Your own "
                                    + "forwards are never forwarded again, and at most 20 go out a minute."))));
            on(pages, PatchFamily.AUTO_FORWARDING).addPreference(forwardingRulesRow(context));
        }
    }

    /** Links, in every build: the link switches, Supported links and how t.me links get here. */
    private void addLinksPage(Context context, PreferenceScreen screen, Set<PatchFamily> build) {
        // In every build: Telegram's own links are never verified for an app, so Android opens them
        // here only for the addresses selected on the app's Open by default page.
        PreferenceCategory links = category(screen, L10n.t("Links"));
        if (build.contains(PatchFamily.OPEN_EXTERNAL_LINKS)) {
            SwitchPreference external = toggle(context, Settings.OPEN_EXTERNAL_LINKS, L10n.t("Open links externally"),
                    PatchFamily.OPEN_EXTERNAL_LINKS.coverageSummary(L10n.t("Opens normal web links in your browser. Telegram links, sign-in and payment pages "
                            + "keep working the way they did.")));
            links.addPreference(mark(external, SettingsIcons.LINKS));
            if (PatchFamily.Capability.MINI_APP_LOCATION.installed()) {
                links.addPreference(toggle(context, Settings.MINI_APP_LOCATION_OFF, L10n.t("Keep your location from Mini Apps"),
                        L10n.t("Mini Apps are told your phone's location isn't available, and web pages opened in Telegram are "
                                + "refused it. A page that already had it keeps it until you close it. Sites can still guess a "
                                + "rough area from your connection. Sending your location in a chat works as before.")));
            }
            if (PatchFamily.Capability.LINK_CONFIRM_SKIP.installed()) {
                links.addPreference(toggle(context, Settings.SKIP_LINK_CONFIRM, L10n.t("Open links without asking"),
                        L10n.t("A link hidden behind text, or a bot's link button, opens on the first tap without Telegram's Open Link "
                                + "question. An address that could pass for another site still asks first. Open links externally still "
                                + "decides where it opens.")));
            }
            if (PatchFamily.Capability.INSTANT_VIEW_LINKS.installed()) {
                SwitchPreference instantView = toggle(context, Settings.INSTANT_VIEW_LINKS, L10n.t("Open links in Instant View"),
                        L10n.t("An article you open in Telegram's own browser turns into an Instant View once its page has loaded. Go back "
                                + "to see the web page. Other pages stay as they are. This and Open links externally can't both be on."));
                links.addPreference(instantView);
                turnsOff(external, instantView);
                turnsOff(instantView, external);
            }
        }
        if (build.contains(PatchFamily.STRIP_LINK_TRACKING)) {
            links.addPreference(toggle(context, Settings.STRIP_LINK_TRACKING, L10n.t("Remove link tracking tags"),
                    PatchFamily.STRIP_LINK_TRACKING.coverageSummary(L10n.t("Removes tracking tags like utm_source, gclid and fbclid from links you open or "
                            + "share. A link with any other tag is left unchanged."))));
            if (PatchFamily.Capability.COPIED_LINK_TRACKING.installed() || PatchFamily.Capability.PASTED_LINK_TRACKING.installed()) {
                links.addPreference(toggle(context, Settings.STRIP_LINK_COPY_PASTE, L10n.t("Clean links when you copy or paste"),
                        L10n.t("A link you copy in Telegram, or paste into the message box, loses the same tracking tags. "
                                + "Only text that is one link and nothing else is changed.")));
            }
            if (PatchFamily.Capability.SENT_LINK_TRACKING.installed()) {
                links.addPreference(toggle(context, Settings.CLEAN_SENT_LINKS, L10n.t("Clean links in messages you send"),
                        L10n.t("Links in a message you send lose their tracking tags before it goes out, links hidden behind "
                                + "words too. Bold, italics and other formatting stay where they were.")));
            }
            links.addPreference(toggle(context, Settings.CLEARURLS_RULES, L10n.t("Use the ClearURLs list"),
                    L10n.t("Wherever links are cleaned, the ClearURLs rule list picks which tags go. It knows the tracking "
                            + "tags of about 200 sites and leaves the rest of a link alone. The list is built into this app "
                            + "and never downloaded.")));
            links.addPreference(toggle(context, Settings.UNWRAP_REDIRECTS, L10n.t("Skip redirect links"),
                    L10n.t("Wherever links are cleaned, a link that only bounces you through a tracker, like Google's or "
                            + "YouTube's, becomes the address it leads to.")));
            links.addPreference(clearUrlsFileRow(context));
            links.addPreference(builtInListRow(context));
            if (PatchFamily.Capability.SKIP_AUTOLOGIN.installed()) {
                links.addPreference(toggle(context, Settings.SKIP_AUTOLOGIN, L10n.t("No automatic sign-in on Telegram's sites"),
                        L10n.t("Telegram adds a sign-in token for your account to links to some of its own websites. With this on, "
                                + "those links open without it, and you can sign in there yourself.")));
            }
        }
        links.addPreference(mark(supportedLinksRow(context), SettingsIcons.LINKS));
        // An explanation, not a control: the info mark says so, as it does for Version on About.
        links.addPreference(mark(info(context, L10n.t("Selecting links by hand"),
                L10n.t("Android opens t.me links in this Telegram app only if you select their addresses on its Open by "
                        + "default page. Other link settings don't change.")),
                SettingsIcons.ABOUT));
    }

    /** Updates: Telegram's own update check, the HushTelegram release check and Check now. */
    private void addUpdatesPage(Context context, PreferenceScreen screen, Set<PatchFamily> build) {
        // In every build: the release check is the settings entry's own, not a patch's. Its switch
        // is one Pause turns off, so it sits above the Pause row with the rest.
        PreferenceCategory updates = category(screen, L10n.t("Updates"));
        if (build.contains(PatchFamily.DISABLE_UPDATE_CHECKS)) {
            updates.addPreference(toggle(context, Settings.DISABLE_UPDATE_CHECKS, L10n.t("Turn off Telegram's update checks"),
                    L10n.t("Telegram stops offering updates from telegram.org. Those can't install over this patched "
                            + "build, so patch each new version in Morphe Manager instead.")));
        }
        updates.addPreference(toggle(context, Settings.CHECK_FOR_RELEASES, L10n.t("Check for new HushTelegram releases"),
                L10n.t("Once a day, when Telegram starts, checks GitHub for a newer HushTelegram and shows it at"
                        + " the top of these settings. Nothing is downloaded.")));
        updates.addPreference(mark(checkNowRow(context), SettingsIcons.UPDATES));
        ReleaseCheck.watch(this);
    }

    /**
     * Ways in (#29): which of the four ways open these settings. The last one on can't be turned off,
     * and the settings lock holds these switches like the rest. None of them needs a restart.
     */
    private void addRoutesPage(Context context, PreferenceScreen screen) {
        PreferenceCategory ways = category(screen, L10n.t("Ways in"));
        ways.addPreference(info(context, L10n.t("Ways to open these settings"),
                L10n.t("One way always stays on, so you can always get back here.")));
        ways.addPreference(routeToggle(context, SettingsRoutes.SETTINGS_ROW, L10n.t("Row in Telegram's Settings"),
                L10n.t("Adds a HushTelegram row to Telegram's Settings page.")));
        ways.addPreference(routeToggle(context, SettingsRoutes.TITLE_PRESS, L10n.t("Long press on the chat list title"),
                L10n.t("Hold the Telegram title at the top of your chats.")));
        ways.addPreference(routeToggle(context, SettingsRoutes.SIDE_MENU_ROW, L10n.t("Row in the side menu"),
                L10n.t("Adds a HushTelegram row to the side menu, which has its own switch.")));
        ways.addPreference(routeToggle(context, SettingsRoutes.SHORTCUT, L10n.t("Home screen shortcut"),
                L10n.t("Adds HushTelegram to the menu you get from holding Telegram's icon.")));
    }

    private static SwitchPreference routeToggle(Context context, BooleanSetting way, String title, String summary) {
        SwitchPreference preference = toggle(context, way, title, summary);
        preference.setOnPreferenceChangeListener((row, value) -> {
            if (Boolean.FALSE.equals(value) && SettingsRoutes.wouldBeTheLast(way)) {
                // The switch goes back on its own when the change is refused.
                Utils.showToastLong(L10n.t("Keep one way into HushTelegram settings"));
                return false;
            }
            if (way == SettingsRoutes.SHORTCUT) {
                // Once the switch is saved, so the launcher follows what it says.
                Utils.runOnMainThreadDelayed(() -> SettingsEntry.syncShortcut(context), 0);
            }
            return true;
        });
        return preference;
    }

    /** Pause, what it can't reach in this build, and the settings lock, which holds Pause too. */
    private void addPausePage(Context context, PreferenceScreen screen, Set<PatchFamily> build) {
        PreferenceCategory pause = category(screen, L10n.t("Pause"));
        SwitchPreference paused = toggle(context, BaseSettings.PAUSED, L10n.t("Pause HushTelegram"),
                L10n.t("After Telegram restarts, every switch except Debug logging acts as if it were off. Your "
                        + "choices stay saved. Edits made when you patched stay in."));
        paused.setOnPreferenceChangeListener((row, value) -> {
            if (Boolean.TRUE.equals(value) && pauseOpensALock()) {
                // Paused, locked chats open and hidden chats and accounts show after the restart, so pausing takes the passcode they ask for.
                askPasscode(() -> ((SwitchPreference) row).setChecked(true));
                return false;
            }
            return true;
        });
        pause.addPreference(mark(paused, SettingsIcons.PATCHED));
        String stays = PatchFamily.staysWhilePausedSummary(build);
        if (stays != null) pause.addPreference(mark(info(context, L10n.t(STAYS_WHILE_PAUSED), stays), SettingsIcons.ABOUT));
        pause.addPreference(mark(new LockRow(context), SettingsIcons.PRIVACY));
    }

    /** Settings backup: the switches to a file and back. */
    private void addBackupPage(Context context, PreferenceScreen screen, Set<PatchFamily> build) {
        PreferenceCategory backup = category(screen, L10n.t("Settings backup"));
        backupRows.clear();
        // Morphe Manager can export the patch choices and the signing key, not these switches.
        Preference export = mark(new BackupRow(this, context, SettingsBackupPreference.EXPORT,
                L10n.t("Export settings"), exportSummary(build)), SettingsIcons.EXPORT);
        backup.addPreference(export);
        backupRows.add(export);
        // The preview gives the count of the switches and each one by name.
        Preference load = mark(new BackupRow(this, context, SettingsBackupPreference.IMPORT,
                L10n.t("Import settings"),
                L10n.t("Loads your switches, filter lists and sticker size from a saved file. You see what will "
                        + "change before anything is applied. It applies to all accounts.")), SettingsIcons.DOWNLOADS);
        backup.addPreference(load);
        backupRows.add(load);
        if (!PatchFamily.Page.LOOK.inBuild(build)) backup.addPreference(settingsLookRow(context));
    }

    /**
     * What Export settings says it saves and what it leaves out. The left-out list follows
     * SettingsBackup's own decisions and names only what this build has, so the row never promises
     * a backup of Telegram itself or names a switch that isn't there.
     */
    static String exportSummary(Set<PatchFamily> build) {
        List<String> leftOut = new ArrayList<>(Arrays.asList(L10n.t("Pause HushTelegram"), L10n.t("Debug logging"),
                L10n.t("Check for new HushTelegram releases"), L10n.t("Lock HushTelegram settings"),
                L10n.t("Settings look")));
        if (build.contains(PatchFamily.UNIFIED_PUSH)) leftOut.add(L10n.t("UnifiedPush notifications"));
        if (build.contains(PatchFamily.CHAT_TYPE_FOLDERS)) leftOut.add(L10n.t("Folders by chat type"));
        if (build.contains(PatchFamily.CHAT_TYPE_FOLDERS) && PatchFamily.Capability.ADMIN_FOLDER.installed()) {
            leftOut.add(L10n.t("Admin folder"));
        }
        if (build.contains(PatchFamily.DISABLE_ANALYTICS) && PatchFamily.Capability.DURESS_WIPE.installed()) {
            leftOut.add(L10n.t("Duress passcode"));
            if (DecoyAccounts.installed()) leftOut.add(L10n.t("Decoy accounts"));
        }
        if (build.contains(PatchFamily.FREE_PROXIES)) leftOut.add(L10n.t("Free proxies"));
        if (build.contains(PatchFamily.FREE_PROXIES) && PatchFamily.Capability.PROXY_ORDER.installed()) {
            leftOut.add(L10n.t("Proxy order"));
        }
        if (build.contains(PatchFamily.FREE_PROXIES) && PatchFamily.Capability.V2RAY_PROXIES.installed()) {
            leftOut.add(L10n.t("V2Ray-style servers"));
        }
        if (build.contains(PatchFamily.OUTSIDE_TRANSLATE)) {
            leftOut.add(L10n.t("the translation service, its key and the chats you turned translation on for"));
        }
        if (inBuild(build, PatchFamily.Capability.ASSISTANT)) {
            leftOut.add(L10n.t("Assistant service"));
            leftOut.add(L10n.t("Assistant prompts"));
        }
        if (build.contains(PatchFamily.AUTO_FORWARDING)) leftOut.add(L10n.t("Forwarding rules"));
        if (inBuild(build, PatchFamily.Capability.SPECIAL_CONTACTS)) leftOut.add(L10n.t("Tracked people"));
        if (inBuild(build, PatchFamily.Capability.CALL_RECORDING) || inBuild(build, PatchFamily.Capability.CALL_RECORD_BUTTON)) {
            leftOut.add(L10n.t("Recordings folder"));
        }
        if (inBuild(build, PatchFamily.Capability.SESSION_DEVICE)) leftOut.add(L10n.t("Device in Active sessions"));
        if (inBuild(build, PatchFamily.Capability.CUSTOM_FONT)) leftOut.add(L10n.t("Font file"));
        if (inBuild(build, PatchFamily.Capability.CHAT_LIST_BANNER)
                || (inBuild(build, PatchFamily.Capability.LIST_BACKGROUND) && ListBackground.supported())) {
            leftOut.add(L10n.t("the pictures you picked"));
        }
        // Hidden chats' list is where the others pick theirs: Ghost mode, call recording, edits kept, essential chats.
        if (inBuild(build, PatchFamily.Capability.HIDDEN_CHATS) || inBuild(build, PatchFamily.Capability.READ_NOTICES)
                || inBuild(build, PatchFamily.Capability.RECEIVE_ONLY)
                || inBuild(build, PatchFamily.Capability.POWER_OFF_ACCOUNTS)) {
            leftOut.add(L10n.t("the chats and accounts you picked"));
        }
        return L10n.t("Saves your switches, filter lists, sticker size and chat list emoji to a file, for all the accounts "
                + "in this Telegram app. Your chats, drafts and kept messages aren't in it.") + " "
                + L10n.f("Left out of the file: %1$s.", L10n.join(leftOut));
    }

    /** Whether [build] has the capability's patch and that patch found what it needs. */
    private static boolean inBuild(Set<PatchFamily> build, PatchFamily.Capability capability) {
        return build.contains(capability.family) && capability.installed();
    }

    /**
     * Switches these pages between cards and plain rows with a thin line between them (#18). The
     * new summary redraws the list, and every row is painted again as it's drawn.
     */
    private static Preference settingsLookRow(Context context) {
        Row row = new Row(context);
        row.setKey(SettingsNavigation.SETTINGS_LOOK);
        row.setTitle(L10n.t("Settings look"));
        row.setSummary(settingsLookSummary());
        row.setPersistent(false);
        row.actsAtOnce = true;
        row.setOnPreferenceClickListener(p -> {
            SettingsNavigation.PLAIN_ROWS.save(!SettingsNavigation.PLAIN_ROWS.get());
            p.setSummary(settingsLookSummary());
            return true;
        });
        return row;
    }

    static String settingsLookSummary() {
        return SettingsNavigation.PLAIN_ROWS.get() ? L10n.t("Plain rows. Tap for cards.") : L10n.t("Cards. Tap for plain rows.");
    }

    /** Diagnostics: Debug logging, the report, and clearing what a report would hold. */
    private void addDiagnosticsPage(Context context, PreferenceScreen screen) {
        PreferenceCategory diagnostics = category(screen, L10n.t("Diagnostics"));
        // Debug logging also fills the exported report and turns on error toasts (Logger).
        diagnostics.addPreference(mark(toggle(context, BaseSettings.DEBUG, L10n.t("Debug logging"),
                L10n.t("Records what HushTelegram does and shows error messages, to help with a bug report. "
                        + "Leave it off for everyday use.")), SettingsIcons.BUG));
        // Both rows come without a title of their own: Hushfeed's gave them one from string
        // resources that Telegram's APK doesn't have, and untitled they showed as blank rows.
        ExportDiagnosticReportPreference export = new ExportRow(this, context);
        export.setTitle(L10n.t("Export diagnostic report"));
        export.setSummary(L10n.t("Copy a short report or save the full one to a file. The saved location is shown afterward. Links, IDs and sign-in details are "
                + "left out. Look it over before sharing."));
        diagnostics.addPreference(mark(export, SettingsIcons.LICENSE));
        ClearLogBufferPreference clear = new ClearRow(this, context);
        clear.setTitle(L10n.t("Clear diagnostic data"));
        clear.setClearAndUndoSummaries(L10n.t("Clears the activity log and patch checks that a report would include."),
                L10n.t("Diagnostic data cleared. Tap again to put it back."));
        diagnostics.addPreference(mark(clear, SettingsIcons.DELETE));
    }

    /** About: the version, accounts, source code and licenses. */
    private void addAboutPage(Context context, PreferenceScreen screen) {
        PreferenceCategory about = category(screen, L10n.t("About"));
        about.addPreference(mark(info(context, L10n.t("Version"), L10n.f("HushTelegram %1$s on Telegram %2$s",
                L10n.isolate(Utils.getPatchesReleaseVersion()), L10n.isolate(Utils.getAppVersionName()))), SettingsIcons.ABOUT));
        // Switches live in one application-wide store, while Telegram can hold several accounts.
        about.addPreference(mark(info(context, L10n.t("Accounts"), L10n.t("Every switch here applies to all the "
                + "accounts in this Telegram app, not only the one you have open.") + " "
                + L10n.t("A few things belong to the account you have open instead, and their descriptions say so.")),
                SettingsIcons.ABOUT));

        // The whole warning the main page's notice puts in one line, here for good, Got it or not.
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
                // No browser, or none switched on. Uncaught, Android's exception closed Telegram.
                Logger.printInfo(() -> "No app opened the source code link");
                Utils.showToastLong(L10n.f("Can't open the link. Go to %1$s.",
                        L10n.isolate(SOURCE_ADDRESS)));
            }
            return true;
        });
        about.addPreference(mark(source, SettingsIcons.OPENING));

        // Section 7b asks that its notice reach the person using the software, and a file in the
        // repository does not reach them.
        Preference licenses = new Row(context);
        licenses.setTitle(L10n.t("Licenses"));
        licenses.setSummary(L10n.t("The GPL-3.0 license, and credits for the projects HushTelegram is built on"));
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
        own(dialog);
        return dialog;
    }

    private void own(Dialog dialog) {
        shownDialogs.add(dialog);
        dialog.setOnDismissListener(shownDialogs::remove);
    }

    /** The dialogs with a save still on its way. Read and written on the main thread only. */
    private static final Set<Dialog> SAVING = Collections.newSetFromMap(new WeakHashMap<>());

    /**
     * Runs [write], the save one of [dialog]'s actions asked for, off the main thread and behind
     * every save asked for before it, then hands [then] whether it was saved. Until the answer is
     * back the dialog's actions wait dimmed and it can't be closed, so a second tap starts nothing.
     * A dialog that went with its page in the meantime is told nothing: there's no row left to show
     * it on. A save the worker has no room for counts as not saved.
     *
     * <p>While a settings import is writing, nothing is saved and the dialog stays as it is: the
     * import runs on another worker, so a save in between could be written over after it said it
     * was saved.
     *
     * @return whether the save started; false when it was held back for an import or one is already on its way
     */
    static boolean save(AlertDialog dialog, BooleanSupplier write, Consumer<Boolean> then) {
        return startSave(dialog, write, saved -> {
            reach(dialog, true);
            then.accept(saved);
        });
    }

    /**
     * {@link #save} for a dialog that closes once its pick is saved, written so the frame that takes
     * it away has little else to draw (a sticker size pick took 62 to 74 ms to close against Cancel's
     * 22). Once saved, the dialog goes first, with its controls left as they are since it's going.
     * On the next turn of the main thread [row] shows [line] by drawing itself again rather than the
     * whole page, then [done] runs. A save that didn't land puts the controls back in reach and runs
     * [kept].
     *
     * <p>The line is read on that turn rather than with the write on the worker: it's a few words,
     * and read there a pick saved right after this one would leave the row showing this one.
     *
     * @return whether the save started, as {@link #save} says
     */
    static boolean saveThenClose(AlertDialog dialog, BooleanSupplier write, Supplier<? extends CharSequence> line,
                                 Preference row, Runnable done, Runnable kept) {
        return startSave(dialog, write, saved -> {
            if (!saved) {
                reach(dialog, true);
                kept.run();
                return;
            }
            dialog.dismiss();
            Utils.runOnMainThread(() -> {
                CharSequence text = line.get();
                if (row instanceof Row) ((Row) row).showLine(text);
                else row.setSummary(text);
                done.run();
            });
        });
    }

    /** The save behind {@link #save} and {@link #saveThenClose}, handing [finish] whether it was saved. */
    private static boolean startSave(AlertDialog dialog, BooleanSupplier write, Consumer<Boolean> finish) {
        if (heldForImport()) return false;
        if (!SAVING.add(dialog)) return false;
        reach(dialog, false);
        Consumer<Boolean> landed = saved -> {
            SAVING.remove(dialog);
            if (!dialog.isShowing()) return;
            finish.accept(saved);
        };
        boolean queued = Utils.runInOrderOnBackgroundThread(() -> {
            boolean saved = false;
            try {
                saved = write.getAsBoolean();
            } finally {
                boolean result = saved;
                Utils.runOnMainThread(() -> landed.accept(result));
            }
        });
        if (!queued) landed.accept(false);
        return true;
    }

    /** Whether a settings import is writing, which nothing may save beside. It says so when it is. */
    static boolean heldForImport() {
        if (!AbstractPreferenceFragment.settingImportInProgress) return false;
        Utils.showToastLong(L10n.t("Wait for the settings import to finish, then save again."));
        return true;
    }

    /** Puts [dialog]'s buttons and list, and the way out of it, in or out of reach. */
    private static void reach(AlertDialog dialog, boolean inReach) {
        dialog.setCancelable(inReach);
        for (View control : new View[]{dialog.getButton(AlertDialog.BUTTON_POSITIVE),
                dialog.getButton(AlertDialog.BUTTON_NEUTRAL), dialog.getButton(AlertDialog.BUTTON_NEGATIVE),
                dialog.getListView()}) {
            if (control == null) continue;
            control.setEnabled(inReach);
            // A dialog's actions are painted one colour whatever their state, so a waiting one is dimmed.
            control.setAlpha(inReach ? 1f : 0.5f);
        }
    }

    /** Export settings and Import settings, in that order, which the main page shows at its bottom. */
    List<Preference> backupRows() {
        return backupRows;
    }

    /**
     * Whether Reset to defaults puts [row] back: a switch for a feature. Pause, Debug logging, the
     * ways into these settings and the locks stay as they are, and so do Hide picked chats and Hide
     * accounts while turning them off takes the passcode.
     */
    static boolean resettable(Preference row) {
        if (!(row instanceof TwoStatePreference) || !row.hasKey()) return false;
        Setting<?> setting = Setting.getSettingFromPath(row.getKey());
        if (!(setting instanceof BooleanSetting)) return false;
        if (setting == BaseSettings.PAUSED || setting == BaseSettings.DEBUG) return false;
        if (setting == Settings.HIDDEN_CHATS && passcodeOn() || setting == Settings.HIDE_ACCOUNTS && accountsLockOn()) return false;
        return !setting.key.endsWith("_lock") && setting != Settings.INSTANT_LOCK && setting != Settings.DURESS_WIPE
                && setting != Settings.DECOY_ACCOUNTS;
    }

    /** The value [row]'s switch started with. */
    static boolean defaultOf(TwoStatePreference row) {
        Setting<?> setting = Setting.getSettingFromPath(row.getKey());
        return setting instanceof BooleanSetting && ((BooleanSetting) setting).defaultValue;
    }

    /**
     * The choices Reset to defaults puts back along with the switches, each under the key of the
     * row that shows it. What was typed, listed or picked from the phone's files stays, as do what
     * the duress passcode does, the folder each account opens on and the services Telegram's
     * traffic goes through.
     */
    static Map<String, Setting<?>> resettableChoices() {
        Map<String, Setting<?>> choices = new HashMap<>();
        choices.put(KEPT_DAYS_ROW, Settings.KEEP_DELETED_DAYS);
        choices.put(EDIT_MEDIA_ROW, Settings.KEEP_EDIT_FILES_MB);
        choices.put(EDIT_KINDS_ROW, Settings.KEEP_EDIT_KINDS_LEFT_OUT);
        choices.put(EDIT_HOURS_ROW, Settings.KEEP_EDIT_HOURS);
        choices.put(STICKER_SIZE_ROW, Settings.STICKER_SIZE);
        choices.put(STICKER_PANEL_ROW, Settings.STICKER_PANEL_SIZE);
        choices.put(RECENT_STICKERS_ROW, Settings.RECENT_STICKERS);
        choices.put(CACHE_SIZE_ROW, Settings.CACHE_SIZE_LIMIT);
        choices.put(WIFI_LIMIT_ROW, Settings.DOWNLOAD_LIMIT_WIFI);
        choices.put(MOBILE_LIMIT_ROW, Settings.DOWNLOAD_LIMIT_MOBILE);
        choices.put(AVATAR_SIZE_ROW, Settings.CHAT_LIST_AVATAR_SIZE);
        choices.put(REACTION_CHATS_ROW, Settings.REACTION_CHATS_LEFT_OUT);
        choices.put(SAVE_KINDS_ROW, Settings.SAVE_KINDS_LEFT_OUT);
        choices.put(STORAGE_KINDS_ROW, Settings.STORAGE_KINDS_LEFT_OUT);
        choices.put(GALLERY_FOLDER_ROW, Settings.GALLERY_FOLDER);
        choices.put(FOLDER_ICON_ROW, Settings.FOLDER_ICON_PACK);
        choices.put(CODE_FONT_ROW, Settings.CODE_FONT);
        choices.put(IP_FIRST_ROW, Settings.IP_FIRST);
        choices.put(RECORD_WHICH_ROW, Settings.RECORD_CALLS_WHICH);
        choices.put(RECORD_KEEP_ROW, Settings.RECORD_CALLS_KEEP_DAYS);
        choices.put(VOICE_CHANGER_ROW, Settings.VOICE_CHANGER);
        choices.put(CALL_VOICE_ROW, Settings.CALL_VOICE);
        choices.put(CALL_PITCH_ROW, Settings.CALL_VOICE_PITCH);
        choices.put(VIDEO_SEEK_ROW, Settings.VIDEO_SEEK_SECONDS);
        choices.put(TranslateTargetPicker.KEY, Settings.TRANSLATE_TARGET);
        choices.put(LIST_BACKGROUND_ROW, Settings.LIST_BACKGROUND_DIM);
        choices.put(CHAT_LIST_BANNER_ROW, Settings.CHAT_LIST_BANNER);
        choices.put(BANNER_OPACITY_ROW, Settings.CHAT_LIST_BANNER_OPACITY);
        choices.put(BANNER_ZOOM_ROW, Settings.CHAT_LIST_BANNER_ZOOM);
        return choices;
    }

    /** The choice of [choices] that [row] shows, or null. A banner showing a picked picture stays. */
    @Nullable
    static Setting<?> resettableChoice(Map<String, Setting<?>> choices, Preference row) {
        Setting<?> choice = row.hasKey() ? choices.get(row.getKey()) : null;
        boolean picked = choice == Settings.CHAT_LIST_BANNER
                && ChatListBanner.PICTURE.equals(Settings.CHAT_LIST_BANNER.savedValue());
        return picked ? null : choice;
    }

    /**
     * Saves [values], the choices Reset to defaults puts back or its Undo brings back, off the main
     * thread and behind every save asked for before them. Then their rows, the lists and the bars
     * show what's saved, and a choice Telegram reads once at its start asks for a restart.
     */
    void saveChoices(Map<Setting<?>, Object> values) {
        if (values.isEmpty()) return;
        boolean queued = Utils.runInOrderOnBackgroundThread(() -> {
            Map<Setting<?>, Object> before = new HashMap<>();
            boolean saved = false;
            try {
                for (Setting<?> choice : values.keySet()) before.put(choice, choice.savedValue());
                saved = saveEach(values);
            } finally {
                boolean result = saved;
                Utils.runOnMainThread(() -> {
                    for (Map.Entry<Setting<?>, Object> choice : before.entrySet()) {
                        noteRestartPending(choice.getKey(), choice.getValue());
                    }
                    choicesSaved(values.keySet(), result);
                });
            }
        });
        if (!queued) choicesSaved(values.keySet(), false);
    }

    private static boolean saveEach(Map<Setting<?>, Object> values) {
        boolean saved = true;
        for (Map.Entry<Setting<?>, Object> choice : values.entrySet()) saved &= saveOne(choice.getKey(), choice.getValue());
        return saved;
    }

    @SuppressWarnings("unchecked") // The value came from this setting: its default, or what it was saved as.
    private static <T> boolean saveOne(Setting<T> choice, Object value) {
        return choice.saveCommitted((T) value);
    }

    private void choicesSaved(Set<Setting<?>> choices, boolean saved) {
        if (!saved) Utils.showToastLong(L10n.t("Couldn't save the choice. Try again in a moment."));
        if (choices.contains(Settings.CHAT_LIST_AVATAR_SIZE)) Utils.runOnMainThreadDelayed(ChatListAvatar::resizeAll, 0);
        if (choices.contains(Settings.IP_FIRST)) IpFirst.changed();
        if (choices.contains(Settings.LIST_BACKGROUND_DIM)) ListBackground.redraw();
        if (choices.contains(Settings.CHAT_LIST_BANNER)) ChatListBanner.changed();
        if (choices.contains(Settings.CHAT_LIST_BANNER_OPACITY) || choices.contains(Settings.CHAT_LIST_BANNER_ZOOM)) {
            ChatListBanner.redraw();
        }
        if (getPreferenceScreen() != null) refreshSwitches();
    }

    /** Opens Telegram's help page on limited and banned accounts, or says no app here can. */
    static void openSuspendedHelp(Context context) {
        try {
            context.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(SUSPENDED_HELP_URL))
                    .addCategory(Intent.CATEGORY_BROWSABLE)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (ActivityNotFoundException | SecurityException missing) {
            // No browser, or none switched on. Uncaught, Android's exception closed Telegram.
            Logger.printInfo(() -> "No app opened the help page");
            Utils.showToastLong(L10n.f("Can't open the link. Go to %1$s.", L10n.isolate(SUSPENDED_HELP_ADDRESS)));
        }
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
     * The first row: whether HushTelegram is on, and why not when it isn't. Paused by safe mode or
     * the marker file, a tap turns it back on from the next start.
     */
    private Preference statusCard(Context context) {
        Row card = new Row(context);
        card.setPersistent(false);
        boolean paused = HushTelegramPause.isPaused();
        ScreenColors palette = ScreenColors.DEFAULT;
        card.setIcon(SettingsIcons.icon(context, paused ? SettingsIcons.PAUSE : SettingsIcons.PATCHED,
                paused ? palette.summary : palette.heading));
        statusCard = card;
        if (!paused) {
            card.setTitle(L10n.t("HushTelegram is on"));
            card.setSelectable(false);
            showStatus(card, context);
            return card;
        }
        card.setTitle(L10n.t("HushTelegram is paused"));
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
        HushTelegramPause.Reason still = HushTelegramPause.turnBackOn(context);
        // The switch shows what was kept. Setting it to off here would write off through the
        // preference itself when the store had just refused to.
        Preference pause = findPreference(BaseSettings.PAUSED.key);
        if (pause instanceof SwitchPreference) ((SwitchPreference) pause).setChecked(BaseSettings.PAUSED.savedValue());
        if (still == HushTelegramPause.Reason.MARKER_FILE) {
            String file = L10n.isolate(HushTelegramPause.MARKER_FILE_NAME);
            String folder = L10n.isolate(markerFolder(context.getPackageName()));
            // The switches stay as they were until the file goes, so say when they still pause.
            String left = BaseSettings.PAUSED.savedValue() || BaseSettings.SAFE_MODE.savedValue()
                    ? L10n.f("The file %1$s couldn't be removed. Delete it from %2$s, then tap Resume again.", file, folder)
                    : L10n.f("The file %1$s couldn't be removed. Delete it from %2$s to turn HushTelegram back on.",
                    file, folder);
            statusCard.setSummary(left);
            // Resume can be tapped on a category page too, where the card isn't in view. The toast
            // holds the file name only, since the card has the folder.
            Utils.showToastLong(L10n.f("Couldn't remove %1$s. Delete it by hand.", file));
            return;
        }
        if (still != HushTelegramPause.Reason.NONE) {
            Utils.showToastLong(L10n.t("Couldn't turn HushTelegram back on. Try again."));
        }
        showStatus(statusCard, context);
    }

    /**
     * The card's line under its title: this start's state, and the next start's when a change on
     * this screen makes it differ. Pause switched on said "HushTelegram is on" and nothing more,
     * and Pause switched back on after a tap on the card still said it turns back on at restart.
     * A newer release the release check found goes on a line of its own under that, paused or
     * not: a newer release can be the fix for what a pause is working around.
     */
    private void showStatus(Preference card, Context context) {
        boolean pausedNext = HushTelegramPause.pausesNextStart(context);
        String status;
        if (!HushTelegramPause.isPaused()) {
            // The version lives on the About page. Here it pushed the line that matters below it.
            status = pausedNext ? L10n.t("HushTelegram pauses when Telegram restarts.")
                    : restartPending.isEmpty() ? L10n.t("Your switches are working.")
                    : L10n.t("A change here applies after Telegram restarts.");
        } else if (pausedNext) {
            status = pausedSummary(HushTelegramPause.reason(), context.getPackageName())
                    + " " + L10n.t("Tap to turn it back on.");
        } else {
            status = L10n.t("HushTelegram turns back on when Telegram restarts.");
        }
        for (String line : new String[]{UltraLite.statusLine(), ReleaseCheck.statusLine()}) {
            if (line != null) status += "\n" + line;
        }
        card.setSummary(status);
    }

    /** Ultra lite mode was turned on or off from its row: the card says so. */
    private void refreshStatus() {
        Context context = getContext();
        if (context != null && statusCard != null) showStatus(statusCard, context);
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
            if (!ReleaseCheck.checkNow()) Utils.showToastLong(L10n.t("Couldn't start that. Try again in a moment."));
            p.setSummary(ReleaseCheck.checkNowSummary());
            return true;
        });
        checkNowRow = row;
        return row;
    }

    /**
     * Looks for free proxies now, and says what the last try found. The tap asks for that one try,
     * so it runs with the Free proxies switch off too, and only adds them to the list then.
     */
    private Preference findProxiesRow(Context context) {
        Row row = new Row(context);
        row.setKey(FIND_PROXIES_NOW);
        row.setTitle(L10n.t("Find free proxies now"));
        row.setPersistent(false);
        row.actsAtOnce = true;
        row.setSummary(FreeProxies.summary());
        row.setOnPreferenceClickListener(p -> {
            if (!FreeProxies.findNow()) Utils.showToastLong(L10n.t("Couldn't start that. Try again in a moment."));
            p.setSummary(FreeProxies.summary());
            return true;
        });
        findProxiesRow = row;
        return row;
    }

    private Preference proxyListsRow(Context context) {
        Row row = new Row(context);
        row.setKey(ProxyListsEditor.KEY);
        row.setTitle(L10n.t("Your proxy lists"));
        row.setPersistent(false);
        row.setSummary(ProxyListsEditor.summary());
        row.setOnPreferenceClickListener(p -> {
            Activity activity = getActivity();
            if (SettingsLock.refuses()) return true;
            if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                own(ProxyListsEditor.open(activity, p));
            }
            return true;
        });
        return row;
    }

    /** The links V2Ray-style servers goes through: the row says how many are saved, and a tap opens the box. */
    private Preference v2rayLinksRow(Context context) {
        Row row = new Row(context);
        row.setKey(V2RayEditor.LINKS_KEY);
        row.setTitle(L10n.t("Your V2Ray links"));
        row.setPersistent(false);
        row.setSummary(V2RayProxies.linksSummary());
        row.setOnPreferenceClickListener(p -> {
            Activity activity = getActivity();
            if (SettingsLock.refuses()) return true;
            if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                own(V2RayEditor.openLinks(activity, p));
            }
            return true;
        });
        return row;
    }

    /** Which V2Ray-style server Telegram goes through: the row says what the last test found, and a tap opens the picker. */
    private Preference v2rayServerRow(Context context) {
        Row row = new Row(context);
        row.setKey(V2RayEditor.SERVER_KEY);
        row.setTitle(L10n.t("V2Ray server"));
        row.setPersistent(false);
        row.setSummary(V2RayProxies.serverSummary());
        row.setOnPreferenceClickListener(p -> {
            Activity activity = getActivity();
            if (SettingsLock.refuses()) return true;
            if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                own(V2RayEditor.openServers(activity, p));
            }
            return true;
        });
        v2rayServerRow = row;
        return row;
    }

    private Preference linkPreviewRulesRow(Context context) {
        Row row = new Row(context);
        row.setKey(LinkPreviewRulesEditor.KEY);
        row.setTitle(L10n.t("Link preview rules"));
        row.setPersistent(false);
        row.setSummary(LinkPreviewRulesEditor.summary());
        row.setOnPreferenceClickListener(p -> {
            Activity activity = getActivity();
            if (SettingsLock.refuses()) return true;
            if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                own(LinkPreviewRulesEditor.open(activity, p));
            }
            return true;
        });
        return row;
    }

    private Preference textReplacementsRow(Context context) {
        Row row = new Row(context);
        row.setKey(TextReplacementsEditor.KEY);
        row.setTitle(L10n.t("Replacement list"));
        row.setPersistent(false);
        row.setSummary(TextReplacementsEditor.summary());
        row.setOnPreferenceClickListener(p -> {
            Activity activity = getActivity();
            if (SettingsLock.refuses()) return true;
            if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                own(TextReplacementsEditor.open(activity, p));
            }
            return true;
        });
        return row;
    }

    /** The Bookmarks page: every bookmarked message, opened or removed from there. */
    private Preference bookmarksRow(Context context) {
        Row row = new Row(context);
        row.setKey(BookmarksPage.KEY);
        row.setTitle(L10n.t("Bookmarks"));
        row.setPersistent(false);
        row.setSummary(L10n.t("Every message you bookmarked, newest first. Tap one to open it, or long-press it to remove it."));
        row.setOnPreferenceClickListener(p -> {
            Activity activity = getActivity();
            if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                AlertDialog page = BookmarksPage.show(activity);
                if (page != null) own(page);
            }
            return true;
        });
        return row;
    }

    private Preference openByIdRow(Context context) {
        Row row = new Row(context);
        row.setKey(OpenByIdEditor.KEY);
        row.setTitle(L10n.t("Open a chat by ID"));
        row.setPersistent(false);
        row.setSummary(L10n.t("Type a user, group or channel ID to open that chat. It works for anyone this app has "
                + "already seen, such as someone who wrote in a group you opened."));
        row.setOnPreferenceClickListener(p -> {
            Activity activity = getActivity();
            if (SettingsLock.refuses()) return true;
            if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                own(OpenByIdEditor.open(activity));
            }
            return true;
        });
        return row;
    }

    /** Telegram's proxy list in an order of the person's own: the row says what's kept, and a tap opens its editor. */
    private Preference proxyOrderRow(Context context) {
        Row row = new Row(context);
        row.setKey(ProxyOrderEditor.KEY);
        row.setTitle(L10n.t("Proxy order"));
        row.setPersistent(false);
        row.setSummary(ProxyOrder.summary());
        row.setOnPreferenceClickListener(p -> {
            Activity activity = getActivity();
            if (SettingsLock.refuses()) return true;
            if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                own(ProxyOrderEditor.open(activity, p));
            }
            return true;
        });
        return row;
    }

    /**
     * The way out of Keep deleted messages: a tap hands every message it kept, in every signed-in
     * account, to Telegram's own deletion and says how many are on their way, then again how many
     * went once Telegram has deleted them. The tap is the whole request, so nothing asks first and
     * nothing opens.
     */
    private static Preference clearKeptRow(Context context) {
        Row row = new Row(context);
        row.setKey(CLEAR_KEPT);
        row.setPersistent(false);
        row.setTitle(L10n.t("Clear kept messages"));
        row.setSummary(L10n.t("Deletes the messages this phone kept after others deleted them, in every account, the way "
                + "Telegram would have."));
        row.actsAtOnce = true;
        row.setOnPreferenceClickListener(p -> {
            Utils.showToastLong(KeepDeleted.clearedMessage(KeepDeleted.clear()));
            return true;
        });
        return row;
    }

    /** How long kept deleted messages stay (#91): the row names it, and a tap lists the choices. */
    private Preference keptDaysRow(Context context) {
        Row row = new Row(context);
        row.setKey(KEPT_DAYS_ROW);
        row.setTitle(L10n.t("Remove kept messages after"));
        row.setPersistent(false);
        row.setSummary(keptDaysLabel(Settings.KEEP_DELETED_DAYS.savedValue()));
        row.setOnPreferenceClickListener(p -> {
            showKeptDays(context, p);
            return true;
        });
        return row;
    }

    /** A pick that saves hands over the messages already past it at once, and says how many go. */
    void showKeptDays(Context context, Preference row) {
        if (SettingsLock.refuses()) return;
        CharSequence[] labels = new CharSequence[KeepDeleted.DAYS.size()];
        for (int i = 0; i < labels.length; i++) labels[i] = keptDaysShort(KeepDeleted.DAYS.get(i));
        show(new AlertDialog.Builder(context)
                .setTitle(L10n.t("Remove kept messages after"))
                .setSingleChoiceItems(labels, savedKeptDaysChoice(), (dialog, which) -> {
                    boolean started = save((AlertDialog) dialog,
                            () -> Settings.KEEP_DELETED_DAYS.saveCommitted(KeepDeleted.DAYS.get(which)), landed -> {
                                if (landed) {
                                    row.setSummary(keptDaysLabel(Settings.KEEP_DELETED_DAYS.savedValue()));
                                    dialog.dismiss();
                                    int going = KeepDeleted.sweep();
                                    if (going > 0) Utils.showToastLong(KeepDeleted.clearedMessage(going));
                                } else {
                                    checkSaved((AlertDialog) dialog, savedKeptDaysChoice());
                                    Utils.showToastLong(L10n.t("Couldn't save the choice. Try again in a moment."));
                                }
                            });
                    if (!started) checkSaved((AlertDialog) dialog, savedKeptDaysChoice());
                })
                .setNegativeButton(L10n.t("Cancel"), null));
    }

    /** Where the saved days sit in the list. A number that isn't one of them reads as Never. */
    static int savedKeptDaysChoice() {
        return Math.max(0, KeepDeleted.DAYS.indexOf(Settings.KEEP_DELETED_DAYS.savedValue()));
    }

    static String keptDaysLabel(int days) {
        if (days <= 0 || !KeepDeleted.DAYS.contains(days)) return L10n.t("Kept messages stay until you clear them.");
        return L10n.quantity(days, "Kept messages are removed %1$d day after they were deleted.",
                "Kept messages are removed %1$d days after they were deleted.", days);
    }

    /** The days as a choice in the list and in a settings file's preview. */
    static String keptDaysShort(int days) {
        if (days <= 0 || !KeepDeleted.DAYS.contains(days)) return L10n.t("Never");
        return L10n.quantity(days, "%1$d day", "%1$d days", days);
    }

    /** Brings back every message Hide for me hid, in every account, and says how many. */
    private static Preference showHiddenRow(Context context) {
        Row row = new Row(context);
        row.setKey(SHOW_HIDDEN);
        row.setPersistent(false);
        row.setTitle(L10n.t("Show hidden messages"));
        row.setSummary(L10n.t("Brings back every message you hid with Hide for me, in every account. Open the chat again to see them."));
        row.actsAtOnce = true;
        row.setOnPreferenceClickListener(p -> {
            Utils.showToastLong(HiddenMessages.shownMessage(HiddenMessages.showAll()));
            return true;
        });
        return row;
    }

    /** A row that names a choice and lists the others on a tap. */
    private Preference choiceRow(Context context, String key, String title, String summary, BiConsumer<Context, Preference> list) {
        Row row = new Row(context);
        row.setKey(key);
        row.setTitle(title);
        row.setPersistent(false);
        row.setSummary(summary);
        row.holdsValue = true;
        row.setOnPreferenceClickListener(p -> {
            list.accept(context, p);
            return true;
        });
        return row;
    }

    /** A row that names the chats [picked] holds and lists the account's chats to tick on a tap. */
    private Preference chatsRow(Context context, String key, String title, PickedChats picked) {
        return choiceRow(context, key, title, ghostChatsSummary(HiddenChats.shown(), picked.chats(), passcodeOn()),
                (within, row) -> showPickedChats(within, row, title, picked::chats, picked::save));
    }

    /**
     * One of [setting]'s [choices] as [labels], under [title]. A pick that saves closes the list,
     * puts [summary] on the row and runs [after].
     */
    private void showNumbers(Context context, Preference row, String title, IntegerSetting setting, List<Integer> choices,
            IntFunction<String> labels, Supplier<String> summary, Runnable after) {
        if (SettingsLock.refuses()) return;
        CharSequence[] shown = new CharSequence[choices.size()];
        for (int i = 0; i < shown.length; i++) shown[i] = labels.apply(choices.get(i));
        // A number that isn't one of the choices reads as the first.
        IntSupplier saved = () -> Math.max(0, choices.indexOf(setting.savedValue()));
        show(new AlertDialog.Builder(context)
                .setTitle(title)
                .setSingleChoiceItems(shown, saved.getAsInt(), (dialog, which) -> {
                    boolean started = save((AlertDialog) dialog, () -> setting.saveCommitted(choices.get(which)), landed -> {
                        if (landed) {
                            row.setSummary(summary.get());
                            dialog.dismiss();
                            after.run();
                        } else {
                            checkSaved((AlertDialog) dialog, saved.getAsInt());
                            Utils.showToastLong(L10n.t("Couldn't save the choice. Try again in a moment."));
                        }
                    });
                    if (!started) checkSaved((AlertDialog) dialog, saved.getAsInt());
                })
                .setNegativeButton(L10n.t("Cancel"), null));
    }

    /** What Keep edit history says it does. A build without the bar under edited messages doesn't name it. */
    static String editHistoryHelp() {
        String help = L10n.t("Keeps the text and photo a message had before someone else edited it, on this phone only. Edit"
                + " history in Message details shows them.");
        return PatchFamily.Capability.EDIT_BAR.installed()
                ? help + " " + L10n.t("So does the View edits bar under the message.") : help;
    }

    /** Which files Keep edit history keeps besides photos (#137), by the largest one it takes. */
    void showEditMedia(Context context, Preference row) {
        showNumbers(context, row, L10n.t("Replaced media to keep"), Settings.KEEP_EDIT_FILES_MB, KeepEdits.FILES_MB,
                HushTelegramPreferenceFragment::editMediaLabel, HushTelegramPreferenceFragment::editMediaSummary, () -> { });
    }

    /** The size as a choice in the list and in a settings file's preview. */
    static String editMediaLabel(int megabytes) {
        if (megabytes <= 0 || !KeepEdits.FILES_MB.contains(megabytes)) return L10n.t("Photos only");
        return L10n.f("All media up to %1$d MB", megabytes);
    }

    static String editMediaSummary() {
        int megabytes = Settings.KEEP_EDIT_FILES_MB.savedValue();
        if (megabytes <= 0 || !KeepEdits.FILES_MB.contains(megabytes)) return L10n.t("Photos only. Videos and files aren't kept.");
        return L10n.f("Photos, and videos and files up to %1$d MB each.", megabytes);
    }

    static String editKindLabel(KeepEdits.Kind kind) {
        switch (kind) {
            case PRIVATE: return L10n.t("Private chats");
            case GROUPS: return L10n.t("Groups");
            case CHANNELS: return L10n.t("Channels");
            default: return L10n.t("Bots");
        }
    }

    /** The kinds of chats a Where to keep edits value still keeps edits in, by name. */
    static String editKindsLabel(String leftOut) {
        Set<KeepEdits.Kind> out = KeepEdits.leftOut(leftOut);
        if (out.isEmpty()) return L10n.t("All chats");
        List<String> ticked = new ArrayList<>();
        for (KeepEdits.Kind kind : KeepEdits.Kind.values()) if (!out.contains(kind)) ticked.add(editKindLabel(kind));
        return ticked.isEmpty() ? L10n.t("Only chats you pick") : L10n.join(ticked);
    }

    static String editKindsSummary() {
        return editKindsLabel(Settings.KEEP_EDIT_KINDS_LEFT_OUT.savedValue());
    }

    /** The kinds of chats with the kept ones ticked (#137). None ticked leaves the chats picked by hand. */
    void showEditKinds(Context context, Preference row) {
        if (SettingsLock.refuses()) return;
        KeepEdits.Kind[] kinds = KeepEdits.Kind.values();
        Set<KeepEdits.Kind> out = KeepEdits.leftOut(Settings.KEEP_EDIT_KINDS_LEFT_OUT.savedValue());
        CharSequence[] labels = new CharSequence[kinds.length];
        boolean[] ticked = new boolean[kinds.length];
        for (int i = 0; i < kinds.length; i++) {
            labels[i] = editKindLabel(kinds[i]);
            ticked[i] = !out.contains(kinds[i]);
        }
        AlertDialog dialog = show(new AlertDialog.Builder(context)
                .setTitle(L10n.t("Where to keep edits"))
                .setMultiChoiceItems(labels, ticked, (d, which, checked) -> ticked[which] = checked)
                .setPositiveButton(L10n.t("Save"), null)
                .setNegativeButton(L10n.t("Cancel"), null));
        if (dialog == null) return;
        // Set here rather than on the builder, so a tap waits for the save instead of closing the list.
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            Set<KeepEdits.Kind> leftOut = EnumSet.noneOf(KeepEdits.Kind.class);
            for (int i = 0; i < kinds.length; i++) if (!ticked[i]) leftOut.add(kinds[i]);
            String value = KeepEdits.leftOutValue(leftOut);
            save(dialog, () -> Settings.KEEP_EDIT_KINDS_LEFT_OUT.saveCommitted(value), landed -> {
                row.setSummary(editKindsSummary());
                if (landed) dialog.dismiss();
                else Utils.showToastLong(L10n.t("Couldn't save the choice. Try again in a moment."));
            });
        });
    }

    /** How long the history stays (#137). A pick that saves removes what's already past it at once. */
    void showEditHours(Context context, Preference row) {
        showNumbers(context, row, L10n.t("Remove edit history after"), Settings.KEEP_EDIT_HOURS, KeepEdits.HOURS,
                HushTelegramPreferenceFragment::editHoursLabel, HushTelegramPreferenceFragment::editHoursSummary, () -> {
                    Preference clear = findPreference(CLEAR_EDITS);
                    Utils.runOnBackgroundThread(() -> {
                        KeepEdits.sweep();
                        if (clear != null) showEditsKept(clear);
                    });
                });
    }

    /** The hours as a choice in the list and in a settings file's preview. */
    static String editHoursLabel(int hours) {
        if (hours <= 0 || !KeepEdits.HOURS.contains(hours)) return L10n.t("Never");
        if (hours <= 24) return L10n.quantity(hours, "%1$d hour", "%1$d hours", hours);
        return L10n.quantity(hours / 24, "%1$d day", "%1$d days", hours / 24);
    }

    static String editHoursSummary() {
        int hours = Settings.KEEP_EDIT_HOURS.savedValue();
        if (hours <= 0 || !KeepEdits.HOURS.contains(hours)) return L10n.t("Edit history stays until you clear it.");
        return L10n.f("Edit history is removed after %1$s.", editHoursLabel(hours));
    }

    /** Forgets everything Keep edit history kept, in every account, and says how many messages had some. */
    private static Preference clearEditsRow(Context context) {
        Row row = new Row(context);
        row.setKey(CLEAR_EDITS);
        row.setPersistent(false);
        row.setTitle(L10n.t("Clear edit history"));
        row.setSummary(L10n.t("Forgets the earlier text and media this phone kept for edited messages, in every account."));
        showEditsKept(row);
        row.actsAtOnce = true;
        row.setOnPreferenceClickListener(p -> {
            Utils.showToastLong(KeepEdits.clearedMessage(KeepEdits.clear()));
            showEditsKept(p);
            return true;
        });
        return row;
    }

    /** Puts how much there is to clear on the row, read off the main thread since the copies are files. */
    private static void showEditsKept(Preference row) {
        Utils.runOnBackgroundThread(() -> {
            String summary = editsKeptSummary(KeepEdits.messages(), KeepEdits.bytes());
            Utils.runOnMainThread(() -> row.setSummary(summary));
        });
    }

    static String editsKeptSummary(int messages, long bytes) {
        String clears = L10n.t("Forgets the earlier text and media this phone kept for edited messages, in every account.");
        if (messages == 0) return clears;
        return clears + " " + L10n.quantity(messages, "%1$d message now, %2$s.", "%1$d messages now, %2$s.", messages,
                android.text.format.Formatter.formatShortFileSize(Utils.getContext(), bytes));
    }

    /** The size stickers show at: the row says the one picked, and a tap lists the others. */
    private Preference stickerSizeRow(Context context) {
        Row row = new Row(context);
        row.setKey(STICKER_SIZE_ROW);
        row.setTitle(L10n.t("Sticker size"));
        row.setPersistent(false);
        row.setSummary(stickerSizeSummary());
        row.setOnPreferenceClickListener(p -> {
            showStickerSizes(context, p);
            return true;
        });
        return row;
    }

    /**
     * The choices with the saved one checked. A tap saves it and the list closes once it's saved;
     * a pick that can't be saved, or is held back while a settings import writes, leaves the list
     * open with what's saved by then checked again, which an import may have changed.
     */
    void showStickerSizes(Context context, Preference row) {
        if (SettingsLock.refuses()) return;
        CharSequence[] labels = new CharSequence[StickerSize.CHOICES.length];
        for (int i = 0; i < labels.length; i++) labels[i] = percent(StickerSize.CHOICES[i]);
        show(new AlertDialog.Builder(context)
                .setTitle(L10n.t("Sticker size"))
                .setSingleChoiceItems(labels, savedStickerChoice(), (dialog, which) -> {
                    boolean started = saveThenClose((AlertDialog) dialog,
                            () -> Settings.STICKER_SIZE.saveCommitted(StickerSize.CHOICES[which]),
                            HushTelegramPreferenceFragment::stickerSizeSummary, row, () -> { }, () -> {
                                checkSavedStickerSize((AlertDialog) dialog);
                                Utils.showToastLong(L10n.t("Couldn't save the size. Try again in a moment."));
                            });
                    if (!started) checkSavedStickerSize((AlertDialog) dialog);
                })
                .setNegativeButton(L10n.t("Cancel"), null));
    }

    /** Where the saved sticker size sits among the choices. One that's none of them reads as the default. */
    static int savedStickerChoice() {
        int saved = StickerSize.percent(Settings.STICKER_SIZE.savedValue());
        for (int i = 0; i < StickerSize.CHOICES.length; i++) {
            if (StickerSize.CHOICES[i] == saved) return i;
        }
        return -1;
    }

    /** Checks the size saved now, read at the moment a pick is refused rather than when the list opened. */
    private static void checkSavedStickerSize(AlertDialog dialog) {
        dialog.getListView().setItemChecked(savedStickerChoice(), true);
    }

    static String stickerSizeSummary() {
        return L10n.f("%1$s of Telegram's size", percent(StickerSize.percent(Settings.STICKER_SIZE.savedValue())));
    }

    /**
     * How big stickers show in the sticker panel and its search (#110): the row says the size
     * picked, and a tap lists the others.
     */
    private Preference stickerPanelRow(Context context) {
        Row row = new Row(context);
        row.setKey(STICKER_PANEL_ROW);
        row.setTitle(L10n.t("Sticker panel size"));
        row.setPersistent(false);
        row.setSummary(stickerPanelSummary());
        row.setOnPreferenceClickListener(p -> {
            showStickerPanelSizes(context, p);
            return true;
        });
        return row;
    }

    /** The sticker panel sizes, picked the way {@link #showStickerSizes} picks a sticker size. */
    void showStickerPanelSizes(Context context, Preference row) {
        if (SettingsLock.refuses()) return;
        CharSequence[] labels = new CharSequence[StickerPanel.CHOICES.length];
        for (int i = 0; i < labels.length; i++) labels[i] = stickerPanelLabel(StickerPanel.CHOICES[i]);
        show(new AlertDialog.Builder(context)
                .setTitle(L10n.t("Sticker panel size"))
                .setSingleChoiceItems(labels, savedStickerPanelChoice(), (dialog, which) -> {
                    boolean started = save((AlertDialog) dialog,
                            () -> Settings.STICKER_PANEL_SIZE.saveCommitted(StickerPanel.CHOICES[which]), landed -> {
                                if (landed) {
                                    row.setSummary(stickerPanelSummary());
                                    dialog.dismiss();
                                } else {
                                    checkSavedStickerPanelSize((AlertDialog) dialog);
                                    Utils.showToastLong(L10n.t("Couldn't save the size. Try again in a moment."));
                                }
                            });
                    if (!started) checkSavedStickerPanelSize((AlertDialog) dialog);
                })
                .setNegativeButton(L10n.t("Cancel"), null));
    }

    /** Where the saved panel size sits among the choices. One that's none of them reads as Telegram's. */
    static int savedStickerPanelChoice() {
        int saved = StickerPanel.choice(Settings.STICKER_PANEL_SIZE.savedValue());
        for (int i = 0; i < StickerPanel.CHOICES.length; i++) {
            if (StickerPanel.CHOICES[i] == saved) return i;
        }
        return -1;
    }

    private static void checkSavedStickerPanelSize(AlertDialog dialog) {
        dialog.getListView().setItemChecked(savedStickerPanelChoice(), true);
    }

    static String stickerPanelSummary() {
        return L10n.f("%1$s. A bigger size shows fewer, bigger stickers in the sticker panel and its search. "
                + "A chat picks this up the next time you open it.", stickerPanelLabel(Settings.STICKER_PANEL_SIZE.savedValue()));
    }

    /** A panel size's name: Telegram's size, Large or Larger. One that isn't a choice reads as Telegram's. */
    static String stickerPanelLabel(int size) {
        int choice = StickerPanel.choice(size);
        if (choice == StickerPanel.CHOICES[1]) return L10n.t("Large");
        if (choice == StickerPanel.CHOICES[2]) return L10n.t("Larger");
        return L10n.t("Telegram's size");
    }

    /**
     * How many recent stickers the sticker panel shows (#141): the row says the number picked, and a
     * tap lists the others.
     */
    private Preference recentStickersRow(Context context) {
        Row row = new Row(context);
        row.setKey(RECENT_STICKERS_ROW);
        row.setTitle(L10n.t("Recent stickers to keep"));
        row.setPersistent(false);
        row.setSummary(recentStickersSummary());
        row.setOnPreferenceClickListener(p -> {
            showRecentStickerCounts(context, p);
            return true;
        });
        return row;
    }

    /** The recent sticker counts, picked the way {@link #showStickerPanelSizes} picks a panel size. */
    void showRecentStickerCounts(Context context, Preference row) {
        if (SettingsLock.refuses()) return;
        CharSequence[] labels = new CharSequence[RecentStickers.CHOICES.length];
        for (int i = 0; i < labels.length; i++) labels[i] = recentStickersLabel(RecentStickers.CHOICES[i]);
        show(new AlertDialog.Builder(context)
                .setTitle(L10n.t("Recent stickers to keep"))
                .setSingleChoiceItems(labels, savedRecentStickersChoice(), (dialog, which) -> {
                    boolean started = save((AlertDialog) dialog,
                            () -> Settings.RECENT_STICKERS.saveCommitted(RecentStickers.CHOICES[which]), landed -> {
                                if (landed) {
                                    row.setSummary(recentStickersSummary());
                                    dialog.dismiss();
                                } else {
                                    checkSavedRecentStickers((AlertDialog) dialog);
                                    Utils.showToastLong(L10n.t("Couldn't save the choice. Try again in a moment."));
                                }
                            });
                    if (!started) checkSavedRecentStickers((AlertDialog) dialog);
                })
                .setNegativeButton(L10n.t("Cancel"), null));
    }

    /** Where the saved number sits among the choices. One that's none of them reads as Telegram's. */
    static int savedRecentStickersChoice() {
        int saved = RecentStickers.choice(Settings.RECENT_STICKERS.savedValue());
        for (int i = 0; i < RecentStickers.CHOICES.length; i++) {
            if (RecentStickers.CHOICES[i] == saved) return i;
        }
        return -1;
    }

    private static void checkSavedRecentStickers(AlertDialog dialog) {
        dialog.getListView().setItemChecked(savedRecentStickersChoice(), true);
    }

    static String recentStickersSummary() {
        return L10n.f("%1$s. The sticker panel's Recently Used section shows up to this many stickers you've sent. Telegram's "
                + "servers keep their own limit, and any past it stay on this phone only, where a refresh can drop them.",
                recentStickersLabel(Settings.RECENT_STICKERS.savedValue()));
    }

    /** A recent sticker count's name: Telegram's 20, or the number. One that isn't a choice reads as Telegram's. */
    static String recentStickersLabel(int count) {
        int choice = RecentStickers.choice(count);
        if (choice == RecentStickers.TELEGRAM) return L10n.f("Telegram's %1$s", String.valueOf(RecentStickers.TELEGRAM));
        return String.valueOf(choice);
    }

    /**
     * The most Telegram's media cache may hold (#166): the row says the size picked, and a tap lists
     * the others.
     */
    private Preference cacheSizeRow(Context context) {
        Row row = new Row(context);
        row.setKey(CACHE_SIZE_ROW);
        row.setTitle(L10n.t("Cache size limit"));
        row.setPersistent(false);
        row.setSummary(cacheSizeSummary());
        row.setOnPreferenceClickListener(p -> {
            showCacheSizes(context, p);
            return true;
        });
        return row;
    }

    /** The cache sizes, picked the way {@link #showRecentStickerCounts} picks a count. */
    void showCacheSizes(Context context, Preference row) {
        if (SettingsLock.refuses()) return;
        CharSequence[] labels = new CharSequence[CacheLimit.CHOICES.length];
        for (int i = 0; i < labels.length; i++) labels[i] = CacheLimit.label(CacheLimit.CHOICES[i]);
        show(new AlertDialog.Builder(context)
                .setTitle(L10n.t("Cache size limit"))
                .setSingleChoiceItems(labels, savedCacheSizeChoice(), (dialog, which) -> {
                    boolean started = save((AlertDialog) dialog,
                            () -> Settings.CACHE_SIZE_LIMIT.saveCommitted(CacheLimit.CHOICES[which]), landed -> {
                                if (landed) {
                                    row.setSummary(cacheSizeSummary());
                                    dialog.dismiss();
                                } else {
                                    checkSavedCacheSize((AlertDialog) dialog);
                                    Utils.showToastLong(L10n.t("Couldn't save the choice. Try again in a moment."));
                                }
                            });
                    if (!started) checkSavedCacheSize((AlertDialog) dialog);
                })
                .setNegativeButton(L10n.t("Cancel"), null));
    }

    /** Where the saved size sits among the choices. One that's none of them reads as Telegram's. */
    static int savedCacheSizeChoice() {
        int saved = CacheLimit.choice(Settings.CACHE_SIZE_LIMIT.savedValue());
        for (int i = 0; i < CacheLimit.CHOICES.length; i++) {
            if (CacheLimit.CHOICES[i] == saved) return i;
        }
        return -1;
    }

    private static void checkSavedCacheSize(AlertDialog dialog) {
        dialog.getListView().setItemChecked(savedCacheSizeChoice(), true);
    }

    static String cacheSizeSummary() {
        return L10n.f("%1$s. Once Telegram's cache of downloaded media grows past this size, its automatic cleanup deletes the "
                + "files used longest ago. While a size is picked here, Telegram's own cache size slider offers these sizes and "
                + "shows the pick.", CacheLimit.label(Settings.CACHE_SIZE_LIMIT.savedValue()));
    }

    /** How fast downloads may go on one kind of network: the row says the speed picked, and a tap lists the others. */
    private Preference speedLimitRow(Context context, String key, IntegerSetting limit) {
        return choiceRow(context, key, speedLimitTitle(limit), speedLimitSummary(limit),
                (within, row) -> showSpeedLimits(within, row, limit));
    }

    /** The speeds for the network [limit] is for, picked the way {@link #showCacheSizes} picks a size. */
    void showSpeedLimits(Context context, Preference row, IntegerSetting limit) {
        if (SettingsLock.refuses()) return;
        CharSequence[] labels = new CharSequence[SpeedLimit.CHOICES.size()];
        for (int i = 0; i < labels.length; i++) labels[i] = SpeedLimit.label(SpeedLimit.CHOICES.get(i));
        show(new AlertDialog.Builder(context)
                .setTitle(speedLimitTitle(limit))
                .setSingleChoiceItems(labels, savedSpeedLimit(limit), (dialog, which) -> {
                    boolean started = save((AlertDialog) dialog, () -> limit.saveCommitted(SpeedLimit.CHOICES.get(which)), landed -> {
                        if (landed) {
                            row.setSummary(speedLimitSummary(limit));
                            dialog.dismiss();
                        } else {
                            checkSavedSpeedLimit((AlertDialog) dialog, limit);
                            Utils.showToastLong(L10n.t("Couldn't save the choice. Try again in a moment."));
                        }
                    });
                    if (!started) checkSavedSpeedLimit((AlertDialog) dialog, limit);
                })
                .setNegativeButton(L10n.t("Cancel"), null));
    }

    /** Where the saved speed sits among the choices. One that's none of them reads as no limit. */
    static int savedSpeedLimit(IntegerSetting limit) {
        return SpeedLimit.CHOICES.indexOf(SpeedLimit.choice(limit.savedValue()));
    }

    private static void checkSavedSpeedLimit(AlertDialog dialog, IntegerSetting limit) {
        dialog.getListView().setItemChecked(savedSpeedLimit(limit), true);
    }

    static String speedLimitTitle(IntegerSetting limit) {
        return limit == Settings.DOWNLOAD_LIMIT_WIFI ? L10n.t("Download speed limit on Wi-Fi")
                : L10n.t("Download speed limit on mobile data");
    }

    static String speedLimitSummary(IntegerSetting limit) {
        String speed = SpeedLimit.label(limit.savedValue());
        return limit == Settings.DOWNLOAD_LIMIT_WIFI
                ? L10n.f("%1$s. All downloads together stay under this speed. A video or song you're playing and small pictures"
                        + " like profile photos aren't held back.", speed)
                : L10n.f("%1$s. Works the same way while you're on mobile data.", speed);
    }

    /** The size chat list avatars show at: the row says the one picked, and a tap lists the others. */
    private Preference avatarSizeRow(Context context) {
        Row row = new Row(context);
        row.setKey(AVATAR_SIZE_ROW);
        row.setTitle(L10n.t("Avatar size"));
        row.setPersistent(false);
        row.setSummary(avatarSizeSummary());
        row.setOnPreferenceClickListener(p -> {
            showAvatarSizes(context, p);
            return true;
        });
        return row;
    }

    /** The avatar sizes, picked the way {@link #showStickerSizes} picks a sticker size. */
    void showAvatarSizes(Context context, Preference row) {
        if (SettingsLock.refuses()) return;
        CharSequence[] labels = new CharSequence[ChatListAvatar.CHOICES.length];
        for (int i = 0; i < labels.length; i++) labels[i] = percent(ChatListAvatar.CHOICES[i]);
        show(new AlertDialog.Builder(context)
                .setTitle(L10n.t("Avatar size"))
                .setSingleChoiceItems(labels, savedAvatarChoice(), (dialog, which) -> {
                    boolean started = save((AlertDialog) dialog,
                            () -> Settings.CHAT_LIST_AVATAR_SIZE.saveCommitted(ChatListAvatar.CHOICES[which]), landed -> {
                                if (landed) {
                                    row.setSummary(avatarSizeSummary());
                                    dialog.dismiss();
                                    // The rows on screen take the new size.
                                    Utils.runOnMainThreadDelayed(ChatListAvatar::resizeAll, 0);
                                } else {
                                    checkSavedAvatarSize((AlertDialog) dialog);
                                    Utils.showToastLong(L10n.t("Couldn't save the size. Try again in a moment."));
                                }
                            });
                    if (!started) checkSavedAvatarSize((AlertDialog) dialog);
                })
                .setNegativeButton(L10n.t("Cancel"), null));
    }

    /** Where the saved avatar size sits among the choices. One that's none of them reads as the default. */
    static int savedAvatarChoice() {
        int saved = ChatListAvatar.percent(Settings.CHAT_LIST_AVATAR_SIZE.savedValue());
        for (int i = 0; i < ChatListAvatar.CHOICES.length; i++) {
            if (ChatListAvatar.CHOICES[i] == saved) return i;
        }
        return -1;
    }

    private static void checkSavedAvatarSize(AlertDialog dialog) {
        dialog.getListView().setItemChecked(savedAvatarChoice(), true);
    }

    static String avatarSizeSummary() {
        return L10n.f("%1$s of Telegram's size", percent(ChatListAvatar.percent(Settings.CHAT_LIST_AVATAR_SIZE.savedValue())));
    }

    /** The folder the storage switch moves Telegram's files to: the row names it, and a tap opens its editor. */
    private Preference storageFolderNameRow(Context context) {
        Row row = new Row(context);
        row.setKey(StorageFolderEditor.KEY);
        row.setTitle(L10n.t("Folder in internal storage"));
        row.setPersistent(false);
        row.setSummary(StorageFolderEditor.summary(Settings.STORAGE_FOLDER_NAME.savedValue()));
        row.setOnPreferenceClickListener(p -> {
            Activity activity = getActivity();
            if (SettingsLock.refuses()) return true;
            if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                own(StorageFolderEditor.open(activity, p, before -> storageFolderNameSaved(activity, before)));
            }
            return true;
        });
        return row;
    }

    /** The device the other sessions see: the row says what goes out, and a tap opens its editor (#79). */
    private Preference sessionDeviceRow(Context context) {
        Row row = new Row(context);
        row.setKey(SessionDeviceEditor.KEY);
        row.setTitle(L10n.t("Device in Active sessions"));
        row.setPersistent(false);
        row.setSummary(SessionDeviceEditor.summary(Settings.SESSION_DEVICE_NAME.savedValue(),
                Settings.SESSION_SYSTEM_VERSION.savedValue()));
        row.setOnPreferenceClickListener(p -> {
            Activity activity = getActivity();
            if (SettingsLock.refuses()) return true;
            if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                own(SessionDeviceEditor.open(activity, p, (name, system) -> sessionDeviceSaved(activity, name, system)));
            }
            return true;
        });
        return row;
    }

    /** Each account sends its device once per launch, so a change waits for a restart unless it's the one running. */
    private void sessionDeviceSaved(Context context, String nameBefore, String systemBefore) {
        boolean name = noteRestartPending(Settings.SESSION_DEVICE_NAME, nameBefore);
        boolean system = noteRestartPending(Settings.SESSION_SYSTEM_VERSION, systemBefore);
        if (name || system) showRestartDialog(context);
        else Utils.showToastShort(L10n.t("Saved."));
    }

    /** Telegram reads its folder once, so a new name waits for a restart unless it's the one running. */
    private void storageFolderNameSaved(Context context, String before) {
        if (noteRestartPending(Settings.STORAGE_FOLDER_NAME, before)) showRestartDialog(context);
        else Utils.showToastShort(L10n.t("Saved."));
    }

    /** The folders a Folders to keep in shared storage value still moves, by name, or every folder when it keeps none back. */
    static String storageKindsLabel(String leftOut) {
        Set<StorageFolder.Kind> out = StorageFolder.kindsLeftOut(leftOut);
        if (out.isEmpty()) return L10n.t("Every folder");
        List<String> ticked = new ArrayList<>();
        for (StorageFolder.Kind kind : StorageFolder.Kind.values()) if (!out.contains(kind)) ticked.add(kind.folder);
        return L10n.join(ticked);
    }

    /**
     * What the Folders to keep in shared storage row says: every folder or the ticked ones by name,
     * then that Save to Gallery copies photos and videos to the gallery whichever is ticked.
     */
    static String storageKindsSummary() {
        String leftOut = Settings.STORAGE_KINDS_LEFT_OUT.savedValue();
        String moving = StorageFolder.kindsLeftOut(leftOut).isEmpty() ? L10n.t("Every folder moves to internal storage.")
                : L10n.f("Moves to internal storage: %1$s. The rest stays in Android/data, where only Telegram can open it.",
                        storageKindsLabel(leftOut));
        return moving + " " + L10n.t("Photos and videos you save to the gallery are copied there either way.");
    }

    /** Which of Telegram's folders the storage switch moves (#164): the row names them, and a tap lists them to tick. */
    private Preference storageKindsRow(Context context) {
        Row row = new Row(context);
        row.setKey(STORAGE_KINDS_ROW);
        row.setTitle(L10n.t("Folders to keep in shared storage"));
        row.setPersistent(false);
        row.setSummary(storageKindsSummary());
        row.setOnPreferenceClickListener(p -> {
            showStorageKinds(context, p);
            return true;
        });
        return row;
    }

    /**
     * Telegram's folders with the moving ones ticked. Save writes the ticks, leaving none ticked is
     * refused, and since Telegram reads its folders once a change waits for a restart.
     */
    void showStorageKinds(Context context, Preference row) {
        if (SettingsLock.refuses()) return;
        StorageFolder.Kind[] kinds = StorageFolder.Kind.values();
        String before = Settings.STORAGE_KINDS_LEFT_OUT.savedValue();
        Set<StorageFolder.Kind> out = StorageFolder.kindsLeftOut(before);
        CharSequence[] labels = new CharSequence[kinds.length];
        boolean[] ticked = new boolean[kinds.length];
        for (int i = 0; i < kinds.length; i++) {
            labels[i] = kinds[i].folder;
            ticked[i] = !out.contains(kinds[i]);
        }
        AlertDialog dialog = show(new AlertDialog.Builder(context)
                .setTitle(L10n.t("Folders to keep in shared storage"))
                .setMultiChoiceItems(labels, ticked, (d, which, checked) -> ticked[which] = checked)
                .setPositiveButton(L10n.t("Save"), null)
                .setNegativeButton(L10n.t("Cancel"), null));
        if (dialog == null) return;
        // Set here rather than on the builder, so a tap waits for the save instead of closing the list.
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            boolean any = false;
            for (boolean tick : ticked) any |= tick;
            if (!any) {
                Utils.showToastLong(L10n.t("Tick at least one folder."));
                return;
            }
            Set<StorageFolder.Kind> leftOut = EnumSet.noneOf(StorageFolder.Kind.class);
            for (int i = 0; i < kinds.length; i++) if (!ticked[i]) leftOut.add(kinds[i]);
            String value = StorageFolder.kindsLeftOutValue(leftOut);
            save(dialog, () -> Settings.STORAGE_KINDS_LEFT_OUT.saveCommitted(value), landed -> {
                row.setSummary(storageKindsSummary());
                if (!landed) {
                    Utils.showToastLong(L10n.t("Couldn't save the folders. Try again in a moment."));
                    return;
                }
                dialog.dismiss();
                if (noteRestartPending(Settings.STORAGE_KINDS_LEFT_OUT, before)) showRestartDialog(context);
            });
        });
    }

    private static String saveKindLabel(SaveDownloads.Kind kind) {
        switch (kind) {
            case DOCUMENTS: return L10n.t("Documents");
            case MUSIC: return L10n.t("Music");
            case PHOTOS: return L10n.t("Photos");
            case VIDEOS: return L10n.t("Videos");
            default: return L10n.t("Voice messages");
        }
    }

    private static String reactionChatLabel(ReactionChats.Kind kind) {
        switch (kind) {
            case PRIVATE: return L10n.t("Private chats");
            case GROUPS: return L10n.t("Groups");
            default: return L10n.t("Channels");
        }
    }

    /** The kinds of chats a Where to hide reactions value covers, by name, or every chat when it leaves none out. */
    static String reactionChatsLabel(String leftOut) {
        Set<ReactionChats.Kind> out = ReactionChats.leftOut(leftOut);
        if (out.isEmpty()) return L10n.t("Every chat");
        List<String> ticked = new ArrayList<>();
        for (ReactionChats.Kind kind : ReactionChats.Kind.values()) if (!out.contains(kind)) ticked.add(reactionChatLabel(kind));
        return L10n.join(ticked);
    }

    /** What the Where to hide reactions row says: the chats, and which two switches it means. */
    static String reactionChatsSummary() {
        String leftOut = Settings.REACTION_CHATS_LEFT_OUT.savedValue();
        if (ReactionChats.leftOut(leftOut).isEmpty()) return L10n.t("Every chat. Goes for the reactions under messages and the picker.");
        return L10n.f("Only %1$s. Goes for the reactions under messages and the picker.", reactionChatsLabel(leftOut));
    }

    /** Which kinds of chats the two reaction switches work in: the row names them, and a tap lists them to tick. */
    private Preference reactionChatsRow(Context context) {
        Row row = new Row(context);
        row.setKey(REACTION_CHATS_ROW);
        row.setTitle(L10n.t("Where to hide reactions"));
        row.setPersistent(false);
        row.setSummary(reactionChatsSummary());
        row.setOnPreferenceClickListener(p -> {
            showReactionChats(context, p);
            return true;
        });
        return row;
    }

    /** The kinds of chats with the covered ones ticked. Save writes the ticks; leaving none ticked is refused. */
    void showReactionChats(Context context, Preference row) {
        if (SettingsLock.refuses()) return;
        ReactionChats.Kind[] kinds = ReactionChats.Kind.values();
        Set<ReactionChats.Kind> out = ReactionChats.leftOut(Settings.REACTION_CHATS_LEFT_OUT.savedValue());
        CharSequence[] labels = new CharSequence[kinds.length];
        boolean[] ticked = new boolean[kinds.length];
        for (int i = 0; i < kinds.length; i++) {
            labels[i] = reactionChatLabel(kinds[i]);
            ticked[i] = !out.contains(kinds[i]);
        }
        AlertDialog dialog = show(new AlertDialog.Builder(context)
                .setTitle(L10n.t("Where to hide reactions"))
                .setMultiChoiceItems(labels, ticked, (d, which, checked) -> ticked[which] = checked)
                .setPositiveButton(L10n.t("Save"), null)
                .setNegativeButton(L10n.t("Cancel"), null));
        if (dialog == null) return;
        // Set here rather than on the builder, so a tap waits for the save instead of closing the list.
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            Set<ReactionChats.Kind> leftOut = EnumSet.noneOf(ReactionChats.Kind.class);
            for (int i = 0; i < kinds.length; i++) if (!ticked[i]) leftOut.add(kinds[i]);
            if (leftOut.size() == kinds.length) {
                Utils.showToastLong(L10n.t("Tick at least one kind of chat."));
                return;
            }
            String value = ReactionChats.leftOutValue(leftOut);
            save(dialog, () -> Settings.REACTION_CHATS_LEFT_OUT.saveCommitted(value), landed -> {
                row.setSummary(reactionChatsSummary());
                if (landed) dialog.dismiss();
                else Utils.showToastLong(L10n.t("Couldn't save the choice. Try again in a moment."));
            });
        });
    }

    /** The kinds a What to copy value still copies, by name, or every kind when it leaves none out. */
    static String saveKindsLabel(String leftOut) {
        Set<SaveDownloads.Kind> out = SaveDownloads.leftOut(leftOut);
        if (out.isEmpty()) return L10n.t("Every kind");
        List<String> ticked = new ArrayList<>();
        for (SaveDownloads.Kind kind : SaveDownloads.Kind.values()) if (!out.contains(kind)) ticked.add(saveKindLabel(kind));
        return L10n.join(ticked);
    }

    /** What the What to copy row says: every kind, or the ticked ones by name. */
    static String saveKindsSummary() {
        String leftOut = Settings.SAVE_KINDS_LEFT_OUT.savedValue();
        if (SaveDownloads.leftOut(leftOut).isEmpty()) return L10n.t("Every kind of file.");
        return L10n.f("Only %1$s. The rest stay in Telegram.", saveKindsLabel(leftOut));
    }

    /** Which kinds of files Save downloaded files copies (#57): the row names them, and a tap lists them to tick. */
    private Preference saveKindsRow(Context context) {
        Row row = new Row(context);
        row.setKey(SAVE_KINDS_ROW);
        row.setTitle(L10n.t("What to copy"));
        row.setPersistent(false);
        row.setSummary(saveKindsSummary());
        row.setOnPreferenceClickListener(p -> {
            showSaveKinds(context, p);
            return true;
        });
        return row;
    }

    /** The kinds with the copied ones ticked. Save writes the ticks; leaving none ticked is refused. */
    void showSaveKinds(Context context, Preference row) {
        if (SettingsLock.refuses()) return;
        SaveDownloads.Kind[] kinds = SaveDownloads.Kind.values();
        Set<SaveDownloads.Kind> out = SaveDownloads.leftOut(Settings.SAVE_KINDS_LEFT_OUT.savedValue());
        CharSequence[] labels = new CharSequence[kinds.length];
        boolean[] ticked = new boolean[kinds.length];
        for (int i = 0; i < kinds.length; i++) {
            labels[i] = saveKindLabel(kinds[i]);
            ticked[i] = !out.contains(kinds[i]);
        }
        AlertDialog dialog = show(new AlertDialog.Builder(context)
                .setTitle(L10n.t("What to copy"))
                .setMultiChoiceItems(labels, ticked, (d, which, checked) -> ticked[which] = checked)
                .setPositiveButton(L10n.t("Save"), null)
                .setNegativeButton(L10n.t("Cancel"), null));
        if (dialog == null) return;
        // Set here rather than on the builder, so a tap waits for the save instead of closing the list.
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            boolean any = false;
            for (boolean tick : ticked) any |= tick;
            if (!any) {
                Utils.showToastLong(L10n.t("Tick at least one kind of file."));
                return;
            }
            Set<SaveDownloads.Kind> leftOut = EnumSet.noneOf(SaveDownloads.Kind.class);
            for (int i = 0; i < kinds.length; i++) if (!ticked[i]) leftOut.add(kinds[i]);
            String value = SaveDownloads.leftOutValue(leftOut);
            save(dialog, () -> Settings.SAVE_KINDS_LEFT_OUT.saveCommitted(value), landed -> {
                row.setSummary(saveKindsSummary());
                if (landed) dialog.dismiss();
                else Utils.showToastLong(L10n.t("Couldn't save the kinds. Try again in a moment."));
            });
        });
    }

    /** Where Save to gallery puts photos and videos: the row names the folders, and a tap lists the others. */
    private Preference galleryFolderRow(Context context) {
        Row row = new Row(context);
        row.setKey(GALLERY_FOLDER_ROW);
        row.setTitle(L10n.t("Gallery folder"));
        row.setPersistent(false);
        row.setSummary(galleryFolderSummary());
        row.setOnPreferenceClickListener(p -> {
            showGalleryFolders(context, p);
            return true;
        });
        return row;
    }

    /** The folder choices with the saved one checked, saved and closed the way the sticker sizes are. */
    void showGalleryFolders(Context context, Preference row) {
        if (SettingsLock.refuses()) return;
        CharSequence[] labels = new CharSequence[GalleryFolder.CHOICES.size()];
        for (int i = 0; i < labels.length; i++) labels[i] = galleryFolderLabel(GalleryFolder.CHOICES.get(i));
        show(new AlertDialog.Builder(context)
                .setTitle(L10n.t("Gallery folder"))
                .setSingleChoiceItems(labels, savedGalleryChoice(), (dialog, which) -> {
                    boolean started = save((AlertDialog) dialog,
                            () -> Settings.GALLERY_FOLDER.saveCommitted(GalleryFolder.CHOICES.get(which)), landed -> {
                                if (landed) {
                                    row.setSummary(galleryFolderSummary());
                                    dialog.dismiss();
                                } else {
                                    checkSavedGalleryFolder((AlertDialog) dialog);
                                    Utils.showToastLong(L10n.t("Couldn't save the folder. Try again in a moment."));
                                }
                            });
                    if (!started) checkSavedGalleryFolder((AlertDialog) dialog);
                })
                .setNegativeButton(L10n.t("Cancel"), null));
    }

    /** Where the saved folder choice sits in the list. One that's none of them reads as Telegram's. */
    static int savedGalleryChoice() {
        String saved = Settings.GALLERY_FOLDER.savedValue();
        return GalleryFolder.CHOICES.indexOf(GalleryFolder.allowed(saved) ? saved : GalleryFolder.TELEGRAM);
    }

    private static void checkSavedGalleryFolder(AlertDialog dialog) {
        dialog.getListView().setItemChecked(savedGalleryChoice(), true);
    }

    /**
     * A choice as the list, the row and an import preview name it, with anything that isn't one read
     * as Telegram's. The folder names are the ones on the phone and stay as they are.
     */
    static String galleryFolderLabel(String choice) {
        if (GalleryFolder.DCIM.equals(choice)) return "DCIM/Telegram";
        if (GalleryFolder.DCIM_APART.equals(choice)) return L10n.join(Arrays.asList("DCIM/Telegram/Photos", "DCIM/Telegram/Videos"));
        return L10n.t("Pictures/Telegram and Movies/Telegram (Telegram's own)");
    }

    static String galleryFolderSummary() {
        String label = galleryFolderLabel(Settings.GALLERY_FOLDER.savedValue());
        if (PatchFamily.Capability.GALLERY_SCAN.installed()) {
            return L10n.f("Photos and videos you save to the gallery go to %1$s. A folder you pick also gets a copy of"
                    + " camera photos and automatic saves.", label);
        }
        return L10n.f("Photos and videos you save to the gallery go to %1$s. Camera photos and automatic saving keep"
                + " Telegram's folders.", label);
    }

    /** The folder names as a choice list, each with its icon in the chosen pack beside it, or plain names with none chosen. */
    private static android.widget.ListAdapter folderListAdapter(Context context, CharSequence[] labels) {
        String pack = FolderIcons.pack();
        int size = Math.round(24 * context.getResources().getDisplayMetrics().density);
        return new android.widget.ArrayAdapter<CharSequence>(context, android.R.layout.simple_list_item_single_choice, labels) {
            @Override
            public View getView(int position, View convert, ViewGroup parent) {
                TextView view = (TextView) super.getView(position, convert, parent);
                String name = position == 0 ? "All Chats" : getItem(position).toString();
                android.graphics.drawable.Drawable icon = position == 0 && !pack.isEmpty()
                        ? FolderIcons.drawable(pack, "chat-circle", size, view.getCurrentTextColor())
                        : FolderIcons.forFolder(pack, name, size, view.getCurrentTextColor());
                view.setCompoundDrawables(icon, null, null, null);
                view.setCompoundDrawablePadding(icon == null ? 0 : size / 2);
                return view;
            }
        };
    }

    /** The icon pack row: it names the pack, and a tap lists them with a few of each pack's icons beside the name. */
    private Preference folderIconRow(Context context) {
        Row row = new Row(context);
        row.setKey(FOLDER_ICON_ROW);
        row.setTitle(L10n.t("Folder icons"));
        row.setPersistent(false);
        row.setSummary(folderIconSummary());
        row.setOnPreferenceClickListener(p -> {
            showFolderIcons(context, p);
            return true;
        });
        return row;
    }

    /** The packs with the saved one checked, each drawn under its name so the choice is seen before it's made. */
    void showFolderIcons(Context context, Preference row) {
        if (SettingsLock.refuses()) return;
        CharSequence[] labels = new CharSequence[FolderIcons.CHOICES.size()];
        for (int i = 0; i < labels.length; i++) labels[i] = folderIconLabel(FolderIcons.CHOICES.get(i));
        float density = context.getResources().getDisplayMetrics().density;
        int size = Math.round(28 * density);
        int gap = Math.round(10 * density);
        android.widget.ArrayAdapter<CharSequence> adapter = new android.widget.ArrayAdapter<CharSequence>(
                context, android.R.layout.simple_list_item_single_choice, labels) {
            @Override
            public View getView(int position, View convert, ViewGroup parent) {
                TextView view = (TextView) super.getView(position, convert, parent);
                android.graphics.drawable.Drawable preview = FolderIcons.preview(
                        FolderIcons.CHOICES.get(position), size, gap, view.getCurrentTextColor());
                view.setCompoundDrawables(null, null, null, preview);
                view.setCompoundDrawablePadding(preview == null ? 0 : gap);
                return view;
            }
        };
        show(new AlertDialog.Builder(context)
                .setTitle(L10n.t("Folder icons"))
                .setSingleChoiceItems(adapter, savedFolderIconChoice(), (dialog, which) -> {
                    boolean started = save((AlertDialog) dialog,
                            () -> Settings.FOLDER_ICON_PACK.saveCommitted(FolderIcons.CHOICES.get(which)), landed -> {
                                if (landed) {
                                    row.setSummary(folderIconSummary());
                                    dialog.dismiss();
                                } else {
                                    checkSavedFolderIcons((AlertDialog) dialog);
                                    Utils.showToastLong(L10n.t("Couldn't save the choice. Try again in a moment."));
                                }
                            });
                    if (!started) checkSavedFolderIcons((AlertDialog) dialog);
                })
                .setNegativeButton(L10n.t("Cancel"), null));
    }

    static int savedFolderIconChoice() {
        String saved = Settings.FOLDER_ICON_PACK.savedValue();
        return FolderIcons.CHOICES.indexOf(FolderIcons.allowed(saved) ? saved : FolderIcons.OFF);
    }

    private static void checkSavedFolderIcons(AlertDialog dialog) {
        dialog.getListView().setItemChecked(savedFolderIconChoice(), true);
    }

    /** A pack as the list, the row and an import preview name it; anything that isn't a pack reads as none. */
    static String folderIconLabel(String pack) {
        if (FolderIcons.REGULAR.equals(pack)) return L10n.t("Regular");
        if (FolderIcons.BOLD.equals(pack)) return L10n.t("Bold");
        if (FolderIcons.FILL.equals(pack)) return L10n.t("Filled");
        return L10n.t("None");
    }

    static String folderIconSummary() {
        String pack = folderIconLabel(Settings.FOLDER_ICON_PACK.savedValue());
        if (PatchFamily.Capability.TAB_ICONS.installed()) {
            return L10n.f("%1$s. Icons show beside folder names in HushTelegram's own lists, and on the folder tabs"
                    + " with Folder icons on tabs on.", pack);
        }
        return L10n.f("%1$s. Icons show beside folder names in HushTelegram's own lists."
                + " Telegram's folder tabs stay as they are.", pack);
    }

    /** The folder the chat list opens on for the account shown now: the row says which, and a tap lists the others. */
    private Preference launchFolderRow(Context context) {
        Row row = new Row(context);
        row.setKey(LAUNCH_FOLDER_ROW);
        row.setTitle(L10n.t("Folder to open"));
        row.setPersistent(false);
        row.setSummary(launchFolderSummary());
        row.setOnPreferenceClickListener(p -> {
            showLaunchFolders(context, p);
            return true;
        });
        return row;
    }

    /**
     * All Chats and the account's folders, with its pick checked. A tap saves it and the list closes
     * once it's saved; a pick that can't be saved leaves the list open with the saved one checked.
     */
    void showLaunchFolders(Context context, Preference row) {
        if (SettingsLock.refuses()) return;
        LaunchFolder.Shown shown = LaunchFolder.shown();
        if (shown == null) {
            Utils.showToastLong(L10n.t("Couldn't read your folders."));
            return;
        }
        if (shown.user == 0) {
            Utils.showToastLong(L10n.t("Sign in to Telegram first."));
            return;
        }
        List<LaunchFolder.Folder> folders = shown.folders;
        if (folders.isEmpty()) {
            Utils.showToastLong(L10n.t("You don't have any folders yet."));
            return;
        }
        CharSequence[] labels = new CharSequence[folders.size() + 1];
        labels[0] = L10n.t("All Chats");
        for (int i = 0; i < folders.size(); i++) labels[i + 1] = folders.get(i).name;
        show(new AlertDialog.Builder(context)
                .setTitle(L10n.t("Folder to open"))
                .setSingleChoiceItems(folderListAdapter(context, labels), shown.choice(), (dialog, which) -> {
                    LaunchFolder.Folder folder = which == 0 ? null : folders.get(which - 1);
                    boolean started = save((AlertDialog) dialog, () -> LaunchFolder.pick(shown.user, folder), landed -> {
                        if (landed) {
                            row.setSummary(launchFolderSummary());
                            dialog.dismiss();
                        } else {
                            ((AlertDialog) dialog).getListView().setItemChecked(savedChoice(shown), true);
                            Utils.showToastLong(L10n.t("Couldn't save the folder. Try again in a moment."));
                        }
                    });
                    if (!started) ((AlertDialog) dialog).getListView().setItemChecked(savedChoice(shown), true);
                })
                .setNegativeButton(L10n.t("Cancel"), null));
    }

    /** Where the saved pick sits in the list [shown] drew, read again after a pick that didn't land. */
    private static int savedChoice(LaunchFolder.Shown shown) {
        return shown.choiceOf(LaunchFolder.picked(shown.user));
    }

    /** The picked folder's name for the account shown now, or All Chats, for a pick that's gone too. */
    static String launchFolderSummary() {
        LaunchFolder.Shown shown = LaunchFolder.shown();
        int choice = shown == null ? 0 : shown.choice();
        return choice == 0 ? L10n.t("All Chats") : shown.folders.get(choice - 1).name;
    }

    /** What Hide All Chats does, and with it on, why the chat list kept All Chats when it did. */
    static String hideAllChatsSummary() {
        String summary = L10n.t("The folder tabs leave out All Chats, so the chat list opens on the folder picked above or "
                + "your first one. Archived Chats moves to the chat list's menu, and to the side menu when "
                + "that's on. Tabs can't be dragged into a new order while this is on. Restart Telegram to "
                + "see the change.");
        LaunchFolder.Kept kept = Settings.HIDE_ALL_CHATS.get() ? LaunchFolder.kept() : null;
        if (kept == null) return summary;
        String why;
        if (kept == LaunchFolder.Kept.NO_ARCHIVE) {
            // With the side menu in the build, it's off: Disable pull to archive is the other way in.
            why = PatchFamily.Capability.SIDE_MENU.installed()
                    ? L10n.t("All Chats is still showing because it holds your only way to Archived Chats. Turn on the "
                            + "side menu to give the archive another way in.")
                    : L10n.t("All Chats is still showing because it holds your only way to Archived Chats. Patch again "
                            + "with Disable pull to archive to give the archive another way in.");
        } else if (kept == LaunchFolder.Kept.NO_FOLDER) {
            why = L10n.t("All Chats is still showing because this account has no folder of its own to open, or each "
                    + "one is locked.");
        } else {
            why = L10n.t("All Chats is still showing because the folder tabs couldn't be read. The diagnostic report "
                    + "has the details.");
        }
        return summary + " " + why;
    }

    /** The chats hidden for the account shown now: the row names them, and a tap lists every chat to tick. */
    private Preference hiddenChatsRow(Context context) {
        Row row = new Row(context);
        row.setKey(HIDDEN_CHATS_ROW);
        row.setTitle(L10n.t("Chats to hide"));
        row.setPersistent(false);
        row.setSummary(hiddenChatsSummaryNow());
        row.setOnPreferenceClickListener(p -> {
            if (passcodeOn()) askPasscode(() -> showHiddenChats(context, p));
            else showHiddenChats(context, p);
            return true;
        });
        return row;
    }

    /** The accounts hidden from the account lists: the row names them, and a tap lists every signed-in account to tick. */
    private Preference hiddenAccountsRow(Context context) {
        Row row = new Row(context);
        row.setKey(HIDDEN_ACCOUNTS_ROW);
        row.setTitle(L10n.t("Accounts to hide"));
        row.setPersistent(false);
        row.setSummary(hiddenAccountsSummaryNow());
        row.setOnPreferenceClickListener(p -> {
            if (accountsLockOn()) askPasscode(() -> showHiddenAccounts(context, p));
            else showHiddenAccounts(context, p);
            return true;
        });
        return row;
    }

    /** The people Special contacts tracks for the account shown now: the row counts them, and a tap lists them. */
    private Preference specialContactsRow(Context context) {
        Row row = new Row(context);
        row.setKey(SPECIAL_CONTACTS_ROW);
        row.setTitle(L10n.t("Tracked people"));
        row.setPersistent(false);
        row.setSummary(SpecialContacts.summary());
        row.setOnPreferenceClickListener(p -> {
            showSpecialContacts(context, p);
            return true;
        });
        return row;
    }

    /** Everyone tracked, the most recently active first. A tap opens that person's history. */
    void showSpecialContacts(Context context, Preference row) {
        if (SettingsLock.refuses()) return;
        List<SpecialContacts.Tracked> people = SpecialContacts.people(context);
        if (people == null) {
            Utils.showToastLong(L10n.t("Couldn't read the list."));
            return;
        }
        row.setSummary(SpecialContacts.summary());
        if (people.isEmpty()) {
            Utils.showToastLong(L10n.t("Nobody tracked yet"));
            return;
        }
        CharSequence[] labels = new CharSequence[people.size()];
        for (int i = 0; i < labels.length; i++) labels[i] = people.get(i).label;
        show(new AlertDialog.Builder(context)
                .setTitle(L10n.t("Tracked people"))
                .setItems(labels, (dialog, which) -> showSpecialHistory(context, row, people.get(which)))
                .setNegativeButton(L10n.t("Close"), null));
    }

    /** The ignore list: the row counts the people on it, and a tap lists them. */
    private Preference ignoredUsersRow(Context context) {
        Row row = new Row(context);
        row.setKey(IGNORED_USERS_ROW);
        row.setTitle(L10n.t("Ignored users"));
        row.setPersistent(false);
        row.setSummary(IgnoredUsers.summary());
        row.setOnPreferenceClickListener(p -> {
            showIgnoredUsers(context, p);
            return true;
        });
        return row;
    }

    /**
     * Everyone on the ignore list, the most recently added first, then the people ignored in one
     * group only, each with the group, then the people whose voice messages alone are hidden in one
     * group, marked so. A tap takes that entry off at once and says so.
     */
    void showIgnoredUsers(Context context, Preference row) {
        if (SettingsLock.refuses()) return;
        List<IgnoredUsers.Entry> people = IgnoredUsers.entries();
        row.setSummary(IgnoredUsers.summary());
        if (people.isEmpty()) {
            Utils.showToastLong(L10n.t("Nobody ignored yet"));
            return;
        }
        CharSequence[] labels = new CharSequence[people.size()];
        for (int i = 0; i < labels.length; i++) labels[i] = people.get(i).label;
        show(new AlertDialog.Builder(context)
                .setTitle(L10n.t("Tap someone to stop ignoring them"))
                .setItems(labels, (dialog, which) -> {
                    Utils.showToastShort(IgnoredUsers.remove(people.get(which)));
                    row.setSummary(IgnoredUsers.summary());
                })
                .setNegativeButton(L10n.t("Close"), null));
    }

    /** What Hide this sticker and the items beside it picked: the row counts them, and a tap lists them. */
    private Preference pickedFiltersRow(Context context) {
        Row row = new Row(context);
        row.setKey(PICKED_FILTERS_ROW);
        row.setTitle(L10n.t("Hidden stickers and sources"));
        row.setPersistent(false);
        row.setSummary(PickedFilters.summary());
        row.setOnPreferenceClickListener(p -> {
            showPickedFilters(context, p);
            return true;
        });
        return row;
    }

    /** Everything picked to hide, the most recent first. A tap shows that one again at once and says so. */
    void showPickedFilters(Context context, Preference row) {
        if (SettingsLock.refuses()) return;
        List<PickedFilters.Entry> entries = PickedFilters.entries();
        row.setSummary(PickedFilters.summary());
        if (entries.isEmpty()) {
            Utils.showToastLong(L10n.t("Nothing hidden yet"));
            return;
        }
        CharSequence[] labels = new CharSequence[entries.size()];
        for (int i = 0; i < labels.length; i++) labels[i] = PickedFilters.describe(entries.get(i));
        show(new AlertDialog.Builder(context)
                .setTitle(L10n.t("Tap one to show it again"))
                .setItems(labels, (dialog, which) -> {
                    Utils.showToastShort(PickedFilters.remove(entries.get(which)));
                    row.setSummary(PickedFilters.summary());
                })
                .setNegativeButton(L10n.t("Close"), null));
    }

    /** One person's history, newest first. Clear history and Stop tracking act at once and say so in a toast. */
    void showSpecialHistory(Context context, Preference row, SpecialContacts.Tracked person) {
        show(new AlertDialog.Builder(context)
                .setTitle(person.title)
                .setMessage(SpecialContacts.history(context, person.id))
                .setPositiveButton(L10n.t("Close"), null)
                .setNeutralButton(L10n.t("Clear history"), (dialog, which) -> Utils.showToastShort(
                        SpecialContacts.clearHistory(person.id) ? L10n.t("History cleared") : L10n.t("Couldn't save that. Try again.")))
                .setNegativeButton(L10n.t("Stop tracking"), (dialog, which) -> {
                    boolean done = SpecialContacts.stopTracking(person.id);
                    Utils.showToastShort(done ? L10n.t("Stopped tracking") : L10n.t("Couldn't save that. Try again."));
                    row.setSummary(SpecialContacts.summary());
                }));
    }

    /** Whether the hidden accounts are behind Telegram's passcode: the switch is on and there is a passcode to ask for. */
    static boolean accountsLockOn() {
        return Settings.HIDDEN_ACCOUNTS_LOCK.savedValue() && AppPasscode.isSet();
    }

    /** What the Accounts to hide row says: the accounts' names, or only that the list is locked. */
    private static String hiddenAccountsSummaryNow() {
        return accountsLockOn() ? L10n.t("Locked with your Telegram passcode.") : HiddenAccounts.summary(HiddenAccounts.accounts());
    }

    private void refreshHiddenAccountsRow() {
        Preference row = findPreference(HIDDEN_ACCOUNTS_ROW);
        if (row != null) row.setSummary(hiddenAccountsSummaryNow());
    }

    /**
     * Every signed-in account with the hidden ones ticked. Save writes the ticks and closes the
     * list once they're saved. Picking every account is refused, so one always shows.
     */
    void showHiddenAccounts(Context context, Preference row) {
        if (SettingsLock.refuses()) return;
        List<HiddenAccounts.Account> accounts = HiddenAccounts.accounts();
        if (accounts == null) {
            Utils.showToastLong(L10n.t("Couldn't read your accounts."));
            return;
        }
        if (accounts.size() < 2) {
            Utils.showToastLong(L10n.t("Sign in to a second account first."));
            return;
        }
        Set<Long> hidden = HiddenAccounts.hidden();
        CharSequence[] labels = new CharSequence[accounts.size()];
        boolean[] ticked = new boolean[accounts.size()];
        for (int i = 0; i < ticked.length; i++) {
            labels[i] = accounts.get(i).name;
            ticked[i] = hidden.contains(accounts.get(i).user);
        }
        AlertDialog dialog = show(new AlertDialog.Builder(context)
                .setTitle(L10n.t("Accounts to hide"))
                .setMultiChoiceItems(labels, ticked, (d, which, checked) -> ticked[which] = checked)
                .setPositiveButton(L10n.t("Save"), null)
                .setNegativeButton(L10n.t("Cancel"), null));
        if (dialog == null) return;
        // Set here rather than on the builder, so a tap waits for the save instead of closing the list.
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            Set<Long> hide = new LinkedHashSet<>();
            for (int i = 0; i < ticked.length; i++) {
                if (ticked[i]) hide.add(accounts.get(i).user);
            }
            if (!HiddenAccounts.leavesOne(accounts, hide)) {
                Utils.showToastLong(L10n.t("Keep at least one account showing."));
                return;
            }
            save(dialog, () -> HiddenAccounts.hide(hide), landed -> {
                if (landed) {
                    row.setSummary(hiddenAccountsSummaryNow());
                    dialog.dismiss();
                } else {
                    Utils.showToastLong(L10n.t("Couldn't save the accounts. Try again in a moment."));
                }
            });
        });
    }

    /** Whether the hidden chats are behind Telegram's passcode: the switch is on and there is a passcode to ask for. */
    static boolean passcodeOn() {
        return Settings.HIDDEN_CHATS_PASSCODE.savedValue() && AppPasscode.isSet();
    }

    /**
     * Whether locked chats ask for Telegram's passcode: the lock is in this build, its switch is on and
     * there is a passcode to ask for. Saved, not paused, since a pause would let them open freely.
     */
    static boolean chatLockOn() {
        return PatchFamily.Capability.CHAT_LOCK.installed() && Settings.CHAT_LOCK.savedValue() && AppPasscode.isSet();
    }

    /**
     * Whether pausing would open something Telegram's passcode guards: locked chats, or hidden chats or
     * accounts behind their passcode switch. Paused from the switch, those all act as off after the restart.
     */
    static boolean pauseOpensALock() {
        return chatLockOn()
                || passcodeOn() && Settings.HIDDEN_CHATS.savedValue()
                || accountsLockOn() && Settings.HIDE_ACCOUNTS.savedValue();
    }

    /** Asks for Telegram's passcode over the page, then runs [granted]. */
    void askPasscode(Runnable granted) {
        Activity activity = getActivity();
        if (getView() == null || activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        Dialog prompt = PasscodePrompt.ask(activity, L10n.t("Passcode needed"), granted);
        if (prompt != null) own(prompt);
    }

    /** What the Chats to hide row says: the chats' names, or only that the list is locked. */
    private static String hiddenChatsSummaryNow() {
        return passcodeOn() ? L10n.t("Locked with your Telegram passcode.") : hiddenChatsSummary(HiddenChats.shown());
    }

    private void refreshHiddenChatsRow() {
        Preference row = findPreference(HIDDEN_CHATS_ROW);
        if (row != null) row.setSummary(hiddenChatsSummaryNow());
    }

    /**
     * The account's chats, archived ones too, with the hidden ones ticked. Save writes the ticks and
     * the list closes once they're saved; ticks that can't be saved leave the list open as it was.
     */
    void showHiddenChats(Context context, Preference row) {
        if (SettingsLock.refuses()) return;
        HiddenChats.Shown shown = HiddenChats.shown();
        if (shown == null) {
            Utils.showToastLong(L10n.t("Couldn't read your chats."));
            return;
        }
        if (shown.user == 0) {
            Utils.showToastLong(L10n.t("Sign in to Telegram first."));
            return;
        }
        List<HiddenChats.Chat> chats = shown.chats;
        if (chats.isEmpty()) {
            Utils.showToastLong(L10n.t("You don't have any chats yet."));
            return;
        }
        CharSequence[] labels = new CharSequence[chats.size()];
        for (int i = 0; i < chats.size(); i++) labels[i] = chats.get(i).name;
        boolean[] ticked = shown.ticked();
        AlertDialog dialog = show(new AlertDialog.Builder(context)
                .setTitle(L10n.t("Chats to hide"))
                .setMultiChoiceItems(labels, ticked, (d, which, checked) -> ticked[which] = checked)
                .setPositiveButton(L10n.t("Save"), null)
                .setNegativeButton(L10n.t("Cancel"), null));
        if (dialog == null) return;
        // Set here rather than on the builder, so a tap waits for the save instead of closing the list.
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            Set<Long> hide = new LinkedHashSet<>();
            for (int i = 0; i < ticked.length; i++) {
                if (ticked[i]) hide.add(chats.get(i).id);
            }
            save(dialog, () -> HiddenChats.hide(shown.user, hide), landed -> {
                if (landed) {
                    HiddenChats.refresh(shown.account);
                    row.setSummary(hiddenChatsSummaryNow());
                    dialog.dismiss();
                } else {
                    Utils.showToastLong(L10n.t("Couldn't save the chats. Try again in a moment."));
                }
            });
        });
    }

    /** The hidden chats' names for the account shown now, or that there are none. */
    static String hiddenChatsSummary(@Nullable HiddenChats.Shown shown) {
        List<String> names = new ArrayList<>();
        if (shown != null) {
            for (HiddenChats.Chat chat : shown.chats) {
                if (shown.hidden.contains(chat.id)) names.add(chat.name);
            }
        }
        return names.isEmpty() ? L10n.t("No chats hidden yet.") : TextUtils.join(", ", names);
    }

    /** The Ghost mode exceptions among the account shown now: the row names them, and a tap lists every chat to tick. */
    private Preference ghostChatsRow(Context context) {
        Row row = new Row(context);
        row.setKey(GHOST_CHATS_ROW);
        row.setTitle(L10n.t("Exception chats"));
        row.setPersistent(false);
        row.setSummary(ghostChatsSummary(HiddenChats.shown(), GhostChats.chats(), passcodeOn()));
        row.setOnPreferenceClickListener(p -> {
            showGhostChats(context, p);
            return true;
        });
        return row;
    }

    /**
     * The account's chats with the exceptions ticked. Save writes the ticks, keeping the exceptions
     * this account doesn't list, and the list closes once they're saved.
     */
    void showGhostChats(Context context, Preference row) {
        showPickedChats(context, row, L10n.t("Exception chats"), GhostChats::chats, GhostChats::save);
    }

    /**
     * The account's chats with [current]'s ticked, under [title]. Save hands the ticks to [write],
     * keeping the picks this account doesn't list, and the list closes once they're saved.
     */
    private void showPickedChats(Context context, Preference row, String title, Supplier<Set<Long>> current,
            Predicate<Set<Long>> write) {
        showPickedChats(context, row, title, current, write, shown -> ghostChatsSummary(shown, current.get(), passcodeOn()));
    }

    /** The same, with [summary] naming the picks on the row once they're saved. */
    private void showPickedChats(Context context, Preference row, String title, Supplier<Set<Long>> current,
            Predicate<Set<Long>> write, Function<HiddenChats.Shown, String> summary) {
        if (SettingsLock.refuses()) return;
        HiddenChats.Shown shown = HiddenChats.shown();
        if (shown == null) {
            Utils.showToastLong(L10n.t("Couldn't read your chats."));
            return;
        }
        if (shown.user == 0) {
            Utils.showToastLong(L10n.t("Sign in to Telegram first."));
            return;
        }
        List<HiddenChats.Chat> chats = ghostChoices(shown, passcodeOn());
        if (chats.isEmpty()) {
            Utils.showToastLong(L10n.t("You don't have any chats yet."));
            return;
        }
        Set<Long> before = current.get();
        CharSequence[] labels = new CharSequence[chats.size()];
        boolean[] ticked = new boolean[chats.size()];
        for (int i = 0; i < chats.size(); i++) {
            labels[i] = chats.get(i).name;
            ticked[i] = before.contains(chats.get(i).id);
        }
        AlertDialog dialog = show(new AlertDialog.Builder(context)
                .setTitle(title)
                .setMultiChoiceItems(labels, ticked, (d, which, checked) -> ticked[which] = checked)
                .setPositiveButton(L10n.t("Save"), null)
                .setNegativeButton(L10n.t("Cancel"), null));
        if (dialog == null) return;
        // Set here rather than on the builder, so a tap waits for the save instead of closing the list.
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            Set<Long> picked = new LinkedHashSet<>(before);
            for (int i = 0; i < ticked.length; i++) {
                if (ticked[i]) picked.add(chats.get(i).id);
                else picked.remove(chats.get(i).id);
            }
            save(dialog, () -> write.test(picked), landed -> {
                if (landed) {
                    row.setSummary(summary.apply(shown));
                    dialog.dismiss();
                } else {
                    Utils.showToastLong(L10n.t("Couldn't save the chats. Try again in a moment."));
                }
            });
        });
    }

    /** The account's chats with the essential ones ticked. One added while the mode is on catches up once it's saved. */
    private void showEssential(Context context, Preference row) {
        showPickedChats(context, row, L10n.t("Essential chats"), PickedChats.ESSENTIAL::chats, ids -> {
            if (!PickedChats.ESSENTIAL.save(ids)) return false;
            UltraLite.essentialsChanged();
            return true;
        }, HushTelegramPreferenceFragment::essentialSummary);
    }

    /** The essential chats' names, then what picking one does and what the phone can't choose. */
    static String essentialSummary(@Nullable HiddenChats.Shown shown) {
        return ghostChatsSummary(shown, PickedChats.ESSENTIAL.chats(), passcodeOn()) + "\n"
                + L10n.t("With Ultra lite mode on, these still update in the background and notify you. Calls and login codes always"
                + " get through. What you missed elsewhere shows as unread, without a late notification. Telegram also sends new"
                + " messages from private chats and small groups to a connected phone, and the phone can't turn that down.");
    }

    /**
     * The chats the exceptions list offers: all of the account's, less the hidden ones while they're
     * behind the passcode, so this list doesn't name them. Their exceptions stay as they were.
     */
    static List<HiddenChats.Chat> ghostChoices(HiddenChats.Shown shown, boolean locked) {
        if (!locked) return shown.chats;
        List<HiddenChats.Chat> open = new ArrayList<>();
        for (HiddenChats.Chat chat : shown.chats) {
            if (!shown.hidden.contains(chat.id)) open.add(chat);
        }
        return open;
    }

    /** The exceptions' names among the chats the account shown now offers, or that there are none. */
    static String ghostChatsSummary(@Nullable HiddenChats.Shown shown, Set<Long> exceptions, boolean locked) {
        List<String> names = new ArrayList<>();
        if (shown != null) {
            for (HiddenChats.Chat chat : ghostChoices(shown, locked)) {
                if (exceptions.contains(chat.id)) names.add(chat.name);
            }
        }
        return names.isEmpty() ? L10n.t("No chats picked yet.") : TextUtils.join(", ", names);
    }

    /** Which calls Record calls saves: the row names the choice, and a tap lists them. */
    private Preference recordWhichRow(Context context) {
        Row row = new Row(context);
        row.setKey(RECORD_WHICH_ROW);
        row.setTitle(L10n.t("Calls to record"));
        row.setPersistent(false);
        row.setSummary(recordWhichLabel(RecordChats.scope()));
        row.setOnPreferenceClickListener(p -> {
            showRecordWhich(context, p);
            return true;
        });
        return row;
    }

    /** The choices with the saved one checked, saved and closed the way the gallery folders are. */
    void showRecordWhich(Context context, Preference row) {
        if (SettingsLock.refuses()) return;
        List<String> choices = recordScopes();
        CharSequence[] labels = new CharSequence[choices.size()];
        for (int i = 0; i < labels.length; i++) labels[i] = recordWhichLabel(choices.get(i));
        show(new AlertDialog.Builder(context)
                .setTitle(L10n.t("Calls to record"))
                .setSingleChoiceItems(labels, Math.max(0, choices.indexOf(RecordChats.scope())), (dialog, which) -> {
                    boolean started = save((AlertDialog) dialog,
                            () -> Settings.RECORD_CALLS_WHICH.saveCommitted(choices.get(which)), landed -> {
                                if (landed) {
                                    row.setSummary(recordWhichLabel(RecordChats.scope()));
                                    dialog.dismiss();
                                } else {
                                    checkSaved((AlertDialog) dialog, Math.max(0, choices.indexOf(RecordChats.scope())));
                                    Utils.showToastLong(L10n.t("Couldn't save the choice. Try again in a moment."));
                                }
                            });
                    if (!started) checkSaved((AlertDialog) dialog, Math.max(0, choices.indexOf(RecordChats.scope())));
                })
                .setNegativeButton(L10n.t("Cancel"), null));
    }

    /** The scopes this build offers: picking chats needs the hidden chats' list and long press item. */
    static List<String> recordScopes() {
        return PatchFamily.Capability.HIDDEN_CHATS.installed() ? RecordChats.SCOPES : RecordChats.SCOPES.subList(0, 3);
    }

    static String recordWhichLabel(String scope) {
        if (RecordChats.PRIVATE.equals(scope)) return L10n.t("Private calls only");
        if (RecordChats.GROUPS.equals(scope)) return L10n.t("Voice chats and live streams only");
        if (RecordChats.CHOSEN.equals(scope)) return L10n.t("Only calls in the chats you pick below");
        return L10n.t("Every call");
    }

    /** Which kind of address Telegram connects over first: the row says what the choice does, and a tap lists all three. */
    private Preference ipFirstRow(Context context) {
        Row row = new Row(context);
        row.setKey(IP_FIRST_ROW);
        row.setTitle(L10n.t("IPv4 or IPv6"));
        row.setPersistent(false);
        row.setSummary(ipFirstSummary(Settings.IP_FIRST.savedValue()));
        row.setOnPreferenceClickListener(p -> {
            showIpFirst(context, p);
            return true;
        });
        return row;
    }

    /** The three with the saved one checked, saved and closed the way the calls to record are. Telegram picks again at once. */
    void showIpFirst(Context context, Preference row) {
        if (SettingsLock.refuses()) return;
        CharSequence[] labels = new CharSequence[IpFirst.CHOICES.size()];
        for (int i = 0; i < labels.length; i++) labels[i] = ipFirstLabel(IpFirst.CHOICES.get(i));
        show(new AlertDialog.Builder(context)
                .setTitle(L10n.t("IPv4 or IPv6"))
                .setSingleChoiceItems(labels, ipFirstSaved(), (dialog, which) -> {
                    boolean started = save((AlertDialog) dialog,
                            () -> Settings.IP_FIRST.saveCommitted(IpFirst.CHOICES.get(which)), landed -> {
                                if (landed) {
                                    row.setSummary(ipFirstSummary(Settings.IP_FIRST.savedValue()));
                                    IpFirst.changed();
                                    dialog.dismiss();
                                } else {
                                    checkSaved((AlertDialog) dialog, ipFirstSaved());
                                    Utils.showToastLong(L10n.t("Couldn't save the choice. Try again in a moment."));
                                }
                            });
                    if (!started) checkSaved((AlertDialog) dialog, ipFirstSaved());
                })
                .setNegativeButton(L10n.t("Cancel"), null));
    }

    private static int ipFirstSaved() {
        return Math.max(0, IpFirst.CHOICES.indexOf(Settings.IP_FIRST.savedValue()));
    }

    static String ipFirstLabel(String choice) {
        if (IpFirst.IPV4.equals(choice)) return L10n.t("IPv4 first");
        if (IpFirst.IPV6.equals(choice)) return L10n.t("IPv6 first");
        return L10n.t("Telegram's own choice");
    }

    private static String ipFirstSummary(String choice) {
        if (IpFirst.IPV4.equals(choice)) {
            return L10n.t("Telegram connects over IPv4 when your network has it, and tries IPv6 when that doesn't answer.");
        }
        if (IpFirst.IPV6.equals(choice)) {
            return L10n.t("Telegram connects over IPv6 when your network has it, and tries IPv4 when that doesn't answer.");
        }
        return L10n.t("Telegram picks which one it connects over.");
    }

    /** The voice changer (#79): the row names the voice, and a tap lists them. */
    private Preference voiceChangerRow(Context context) {
        Row row = new Row(context);
        row.setKey(VOICE_CHANGER_ROW);
        row.setTitle(L10n.t("Voice changer"));
        row.setPersistent(false);
        row.setSummary(voiceChangerLabel(Settings.VOICE_CHANGER.savedValue()));
        row.setOnPreferenceClickListener(p -> {
            showVoiceChanger(context, p);
            return true;
        });
        return row;
    }

    /** The voices with the saved one checked, saved and closed the way Calls to record is. */
    void showVoiceChanger(Context context, Preference row) {
        if (SettingsLock.refuses()) return;
        List<String> choices = VoiceChanger.PRESETS;
        CharSequence[] labels = new CharSequence[choices.size()];
        for (int i = 0; i < labels.length; i++) labels[i] = voiceChangerLabel(choices.get(i));
        show(new AlertDialog.Builder(context)
                .setTitle(L10n.t("Voice changer"))
                .setSingleChoiceItems(labels, savedVoice(), (dialog, which) -> {
                    boolean started = save((AlertDialog) dialog,
                            () -> Settings.VOICE_CHANGER.saveCommitted(choices.get(which)), landed -> {
                                if (landed) {
                                    row.setSummary(voiceChangerLabel(Settings.VOICE_CHANGER.savedValue()));
                                    dialog.dismiss();
                                } else {
                                    checkSaved((AlertDialog) dialog, savedVoice());
                                    Utils.showToastLong(L10n.t("Couldn't save the choice. Try again in a moment."));
                                }
                            });
                    if (!started) checkSaved((AlertDialog) dialog, savedVoice());
                })
                .setNegativeButton(L10n.t("Cancel"), null));
    }

    private static int savedVoice() {
        return Math.max(0, VoiceChanger.PRESETS.indexOf(VoiceChanger.normalized(Settings.VOICE_CHANGER.savedValue())));
    }

    static String voiceChangerLabel(String preset) {
        switch (VoiceChanger.normalized(preset)) {
            case "baby": return L10n.t("Baby");
            case "woman": return L10n.t("Woman");
            case "man": return L10n.t("Man");
            case "horror": return L10n.t("Horror movie");
            case "robot": return L10n.t("Robot");
            default: return L10n.t("Off");
        }
    }

    /** The voice for calls (#132): the row names it, and a tap lists the voice changer's voices. */
    private Preference callVoiceRow(Context context) {
        Row row = new Row(context);
        row.setKey(CALL_VOICE_ROW);
        row.setTitle(L10n.t("Voice in calls"));
        row.setPersistent(false);
        row.setSummary(callVoiceLabel(Settings.CALL_VOICE.savedValue()));
        row.setOnPreferenceClickListener(p -> {
            List<String> voices = CallVoice.voices();
            pickForCalls(context, p, HushTelegramPreferenceFragment::callVoiceLabel, voices,
                    () -> CallVoice.normalized(Settings.CALL_VOICE.savedValue()), Settings.CALL_VOICE::saveCommitted);
            return true;
        });
        return row;
    }

    /** How much higher or lower than its own pitch the voice in calls is (#132). */
    private Preference callPitchRow(Context context) {
        Row row = new Row(context);
        row.setKey(CALL_PITCH_ROW);
        row.setTitle(L10n.t("Pitch in calls"));
        row.setPersistent(false);
        row.setSummary(callPitchLabel(Settings.CALL_VOICE_PITCH.savedValue()));
        row.setOnPreferenceClickListener(p -> {
            List<Integer> steps = new ArrayList<>();
            for (int step = CallVoice.HIGHEST; step >= CallVoice.LOWEST; step--) steps.add(step);
            pickForCalls(context, p, HushTelegramPreferenceFragment::callPitchLabel, steps,
                    Settings.CALL_VOICE_PITCH::savedValue, Settings.CALL_VOICE_PITCH::saveCommitted);
            return true;
        });
        return row;
    }

    /** [choices] with the saved one checked, saved and closed the way Calls to record is. */
    private <T> void pickForCalls(Context context, Preference row, Function<T, String> label, List<T> choices, Supplier<T> saved, Predicate<T> save) {
        if (SettingsLock.refuses()) return;
        CharSequence[] labels = new CharSequence[choices.size()];
        for (int i = 0; i < labels.length; i++) labels[i] = label.apply(choices.get(i));
        show(new AlertDialog.Builder(context)
                .setTitle(row.getTitle())
                .setSingleChoiceItems(labels, choices.indexOf(saved.get()), (dialog, which) -> {
                    boolean started = save((AlertDialog) dialog, () -> save.test(choices.get(which)), landed -> {
                        if (landed) {
                            row.setSummary(label.apply(saved.get()));
                            dialog.dismiss();
                        } else {
                            checkSaved((AlertDialog) dialog, choices.indexOf(saved.get()));
                            Utils.showToastLong(L10n.t("Couldn't save the choice. Try again in a moment."));
                        }
                    });
                    if (!started) checkSaved((AlertDialog) dialog, choices.indexOf(saved.get()));
                })
                .setNegativeButton(L10n.t("Cancel"), null));
    }

    /** What the voice for calls is called, in settings and in the voice chat menu. */
    public static String callVoiceLabel(String voice) {
        return voiceChangerLabel(CallVoice.normalized(voice));
    }

    static String callPitchLabel(int steps) {
        if (steps == 0) return L10n.t("The voice's own pitch");
        return steps > 0 ? L10n.f("Higher by %1$d", steps) : L10n.f("Lower by %1$d", -steps);
    }

    private static void checkSaved(AlertDialog dialog, int position) {
        dialog.getListView().setItemChecked(position, true);
    }

    /** The chats Record calls saves when it's kept to picked ones: the row names them, and a tap lists every chat to tick. */
    private Preference recordChatsRow(Context context) {
        Row row = new Row(context);
        row.setKey(RECORD_CHATS_ROW);
        row.setTitle(L10n.t("Chats to record"));
        row.setPersistent(false);
        row.setSummary(ghostChatsSummary(HiddenChats.shown(), RecordChats.chats(), passcodeOn()));
        row.setOnPreferenceClickListener(p -> {
            showRecordChats(context, p);
            return true;
        });
        return row;
    }

    void showRecordChats(Context context, Preference row) {
        showPickedChats(context, row, L10n.t("Chats to record"), RecordChats::chats, RecordChats::save);
    }

    /** How long recordings are kept, in days, with 0 for always. */
    static final List<Integer> RECORD_KEEP_DAYS = Arrays.asList(0, 7, 30, 90);

    /** How long call recordings are kept: the row names it, and a tap lists the choices. */
    private Preference recordKeepRow(Context context) {
        Row row = new Row(context);
        row.setKey(RECORD_KEEP_ROW);
        row.setTitle(L10n.t("Keep recordings"));
        row.setPersistent(false);
        row.setSummary(recordKeepLabel(Settings.RECORD_CALLS_KEEP_DAYS.savedValue()));
        row.setOnPreferenceClickListener(p -> {
            showRecordKeep(context, p);
            return true;
        });
        return row;
    }

    void showRecordKeep(Context context, Preference row) {
        if (SettingsLock.refuses()) return;
        CharSequence[] labels = new CharSequence[RECORD_KEEP_DAYS.size()];
        for (int i = 0; i < labels.length; i++) labels[i] = recordKeepLabel(RECORD_KEEP_DAYS.get(i));
        show(new AlertDialog.Builder(context)
                .setTitle(L10n.t("Keep recordings"))
                .setSingleChoiceItems(labels, savedKeepChoice(), (dialog, which) -> {
                    boolean started = save((AlertDialog) dialog,
                            () -> Settings.RECORD_CALLS_KEEP_DAYS.saveCommitted(RECORD_KEEP_DAYS.get(which)), landed -> {
                                if (landed) {
                                    row.setSummary(recordKeepLabel(Settings.RECORD_CALLS_KEEP_DAYS.savedValue()));
                                    dialog.dismiss();
                                } else {
                                    checkSaved((AlertDialog) dialog, savedKeepChoice());
                                    Utils.showToastLong(L10n.t("Couldn't save the choice. Try again in a moment."));
                                }
                            });
                    if (!started) checkSaved((AlertDialog) dialog, savedKeepChoice());
                })
                .setNegativeButton(L10n.t("Cancel"), null));
    }

    /** Where the saved days sit in the list. A number that isn't one of them reads as keeping them all. */
    static int savedKeepChoice() {
        return Math.max(0, RECORD_KEEP_DAYS.indexOf(Settings.RECORD_CALLS_KEEP_DAYS.savedValue()));
    }

    static String recordKeepLabel(int days) {
        if (days <= 0 || !RECORD_KEEP_DAYS.contains(days)) return L10n.t("Recordings stay until you delete them.");
        return L10n.quantity(days, "Recordings older than %1$d day are deleted when the next one is saved.",
                "Recordings older than %1$d days are deleted when the next one is saved.", days);
    }

    /** How far a double tap at either side of a video skips: the row names it, and a tap lists the lengths. */
    private Preference videoSeekRow(Context context) {
        Row row = new Row(context);
        row.setKey(VIDEO_SEEK_ROW);
        row.setTitle(L10n.t("Double tap skips"));
        row.setPersistent(false);
        row.setSummary(videoSeekSummary(Settings.VIDEO_SEEK_SECONDS.savedValue()));
        row.setOnPreferenceClickListener(p -> {
            showVideoSeek(context, p);
            return true;
        });
        return row;
    }

    void showVideoSeek(Context context, Preference row) {
        if (SettingsLock.refuses()) return;
        CharSequence[] labels = new CharSequence[VideoSeek.CHOICES.size()];
        for (int i = 0; i < labels.length; i++) labels[i] = videoSeekLabel(VideoSeek.CHOICES.get(i));
        show(new AlertDialog.Builder(context)
                .setTitle(L10n.t("Double tap skips"))
                .setSingleChoiceItems(labels, savedSeekChoice(), (dialog, which) -> {
                    boolean started = save((AlertDialog) dialog,
                            () -> Settings.VIDEO_SEEK_SECONDS.saveCommitted(VideoSeek.CHOICES.get(which)), landed -> {
                                if (landed) {
                                    row.setSummary(videoSeekSummary(Settings.VIDEO_SEEK_SECONDS.savedValue()));
                                    dialog.dismiss();
                                } else {
                                    checkSaved((AlertDialog) dialog, savedSeekChoice());
                                    Utils.showToastLong(L10n.t("Couldn't save the choice. Try again in a moment."));
                                }
                            });
                    if (!started) checkSaved((AlertDialog) dialog, savedSeekChoice());
                })
                .setNegativeButton(L10n.t("Cancel"), null));
    }

    /** Where the saved length sits in the list. A number that isn't one of them reads as Telegram's 10 seconds. */
    static int savedSeekChoice() {
        return VideoSeek.CHOICES.indexOf(VideoSeek.choice(Settings.VIDEO_SEEK_SECONDS.savedValue()));
    }

    /** A length in a few words, for the choice list and a line in the import preview. */
    static String videoSeekLabel(int seconds) {
        int s = VideoSeek.choice(seconds);
        if (s == VideoSeek.STOCK) return L10n.t("10 seconds, like Telegram");
        return L10n.quantity(s, "%1$d second", "%1$d seconds", s);
    }

    static String videoSeekSummary(int seconds) {
        return L10n.f("Double-tapping the left or right side of a playing video skips back or ahead %1$s.",
                videoSeekLabel(seconds));
    }

    static String recordCallsSummary() {
        return L10n.f("Saves both sides of each call to %1$s on this phone. The other person isn't told.",
                L10n.isolate(CallRecorder.folder()));
    }

    /** What the duress passcode does (#79): the row names the choice, and a tap lists them. */
    private Preference duressActionRow(Context context) {
        Row row = new Row(context);
        row.setKey(DURESS_ACTION_ROW);
        row.setTitle(L10n.t("What the duress passcode does"));
        row.setPersistent(false);
        row.setSummary(duressActionSummaryNow());
        row.setOnPreferenceClickListener(p -> {
            showDuressAction(context, p);
            return true;
        });
        return row;
    }

    /** The choices with the saved one checked, saved the way Calls to record is, with the warning for a deletion. */
    void showDuressAction(Context context, Preference row) {
        if (SettingsLock.refuses()) return;
        List<String> choices = DuressWipe.ACTIONS;
        CharSequence[] labels = new CharSequence[choices.size()];
        for (int i = 0; i < labels.length; i++) labels[i] = duressActionLabel(choices.get(i));
        show(new AlertDialog.Builder(context)
                .setTitle(L10n.t("What the duress passcode does"))
                .setSingleChoiceItems(labels, choices.indexOf(DuressWipe.action()), (dialog, which) -> {
                    boolean started = save((AlertDialog) dialog,
                            () -> Settings.DURESS_ACTION.saveCommitted(choices.get(which)), landed -> {
                                if (landed) {
                                    row.setSummary(duressActionSummaryNow());
                                    dialog.dismiss();
                                    warnIfDuressDeletes();
                                } else {
                                    checkSaved((AlertDialog) dialog, choices.indexOf(DuressWipe.action()));
                                    Utils.showToastLong(L10n.t("Couldn't save the choice. Try again in a moment."));
                                }
                            });
                    if (!started) checkSaved((AlertDialog) dialog, choices.indexOf(DuressWipe.action()));
                })
                .setNegativeButton(L10n.t("Cancel"), null));
    }

    static String duressActionLabel(String action) {
        if (DuressWipe.LOG_OUT_OPEN.equals(action)) return L10n.t("Log out the open account");
        if (DuressWipe.DELETE_ALL.equals(action)) return L10n.t("Delete every account");
        if (DuressWipe.DELETE_OPEN.equals(action)) return L10n.t("Delete the open account");
        return L10n.t("Log out every account");
    }

    /** The row's summary: the choice, and for a deletion the warning, which stays in sight under it. */
    static String duressActionSummary(String action) {
        if (!DuressWipe.deletes(action)) return duressActionLabel(action);
        return duressActionLabel(action) + "\n" + L10n.t("Typed once, the duress passcode looks wrong. Typed again, it "
                + "deletes for good. If an account has a cloud password, Telegram waits a week first.");
    }

    /** With Decoy accounts on the choice waits, so the row says what the passcode does instead. */
    private static String duressActionSummaryNow() {
        return Settings.DECOY_ACCOUNTS.savedValue() ? L10n.t("Opens the accounts picked below. Nothing is logged out or deleted.")
                : duressActionSummary(DuressWipe.action());
    }

    /** The short warning a deletion gets each time it's picked or the switch goes on with it. */
    static void warnIfDuressDeletes() {
        if (Settings.DECOY_ACCOUNTS.savedValue() || !DuressWipe.deletes(DuressWipe.action())) return;
        Utils.showToastLong(L10n.t("Typed twice, the duress passcode deletes for good."));
    }

    /** Decoy accounts (#136): needs the duress passcode on and at least one account picked, and asks for the pick itself. */
    private SwitchPreference decoyAccountsSwitch(Context context) {
        SwitchPreference decoy = toggle(context, Settings.DECOY_ACCOUNTS, L10n.t("Decoy accounts"),
                L10n.t("With this on, the duress passcode opens Telegram with only the accounts you pick below, and nothing "
                        + "is logged out or deleted. The others stay hidden, with no notifications and no ringing calls, "
                        + "until your Telegram passcode is typed. A fingerprint keeps whichever of the two was used last."));
        decoy.setOnPreferenceChangeListener((row, value) -> {
            boolean on = Boolean.TRUE.equals(value);
            if (on && !(Settings.DURESS_WIPE.savedValue() && DuressWipe.isSet())) {
                Utils.showToastLong(L10n.t("Turn on Duress passcode first."));
                return false;
            }
            Runnable changed = () -> {
                Preference action = findPreference(DURESS_ACTION_ROW);
                if (action != null) action.setSummary(duressActionSummaryNow());
                // Off, the passcode does what's picked above again.
                if (!on && Settings.DURESS_WIPE.savedValue()) warnIfDuressDeletes();
            };
            if (on && !DecoyAccounts.anyPicked(HiddenAccounts.accounts())) {
                // Nothing to open yet: the switch goes on once an account is picked.
                showDecoyAccounts(context, findPreference(DECOY_ACCOUNTS_ROW), () -> {
                    ((SwitchPreference) row).setChecked(true);
                    changed.run();
                });
                return false;
            }
            Utils.runOnMainThreadDelayed(changed, 0);
            return true;
        });
        return decoy;
    }

    /** The accounts that keep showing: the row names them, and a tap lists every signed-in account to tick. */
    private Preference decoyAccountsRow(Context context) {
        Row row = new Row(context);
        row.setKey(DECOY_ACCOUNTS_ROW);
        row.setTitle(L10n.t("Accounts to keep showing"));
        row.setPersistent(false);
        row.setSummary(DecoyAccounts.summary(HiddenAccounts.accounts()));
        row.setOnPreferenceClickListener(p -> {
            showDecoyAccounts(context, p, null);
            return true;
        });
        return row;
    }

    /** Every signed-in account with the picked ones ticked. Save needs one tick and closes the list once it's saved. */
    void showDecoyAccounts(Context context, Preference row, @Nullable Runnable saved) {
        if (SettingsLock.refuses()) return;
        List<HiddenAccounts.Account> accounts = HiddenAccounts.accounts();
        if (accounts == null) {
            Utils.showToastLong(L10n.t("Couldn't read your accounts."));
            return;
        }
        if (accounts.size() < 2) {
            Utils.showToastLong(L10n.t("Sign in to a second account first."));
            return;
        }
        Set<Long> picks = DecoyAccounts.picks();
        CharSequence[] labels = new CharSequence[accounts.size()];
        boolean[] ticked = new boolean[accounts.size()];
        for (int i = 0; i < ticked.length; i++) {
            labels[i] = accounts.get(i).name;
            ticked[i] = picks.contains(accounts.get(i).user);
        }
        AlertDialog dialog = show(new AlertDialog.Builder(context)
                .setTitle(L10n.t("Accounts to keep showing"))
                .setMultiChoiceItems(labels, ticked, (d, which, checked) -> ticked[which] = checked)
                .setPositiveButton(L10n.t("Save"), null)
                .setNegativeButton(L10n.t("Cancel"), null));
        if (dialog == null) return;
        // Set here rather than on the builder, so a tap waits for the save instead of closing the list.
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            Set<Long> keep = new LinkedHashSet<>();
            for (int i = 0; i < ticked.length; i++) {
                if (ticked[i]) keep.add(accounts.get(i).user);
            }
            if (keep.isEmpty()) {
                Utils.showToastLong(L10n.t("Keep at least one account showing."));
                return;
            }
            save(dialog, () -> DecoyAccounts.pick(keep), landed -> {
                if (landed) {
                    if (row != null) row.setSummary(DecoyAccounts.summary(HiddenAccounts.accounts()));
                    dialog.dismiss();
                    if (saved != null) saved.run();
                } else {
                    Utils.showToastLong(L10n.t("Couldn't save the accounts. Try again in a moment."));
                }
            });
        });
    }

    /** Set duress passcode (#79): a tap asks for the code twice and keeps only its salted hash. */
    private Preference duressPasscodeRow(Context context) {
        Row row = new Row(context);
        row.setKey(DURESS_PASSCODE_ROW);
        row.setTitle(L10n.t("Set duress passcode"));
        row.setPersistent(false);
        row.setSummary(duressPasscodeSummary());
        row.setOnPreferenceClickListener(p -> {
            askDuressPasscode(null);
            return true;
        });
        return row;
    }

    /** What the Set duress passcode row says: whether a code is saved, or that Telegram's passcode comes first. */
    static String duressPasscodeSummary() {
        if (!AppPasscode.isSet()) return L10n.t("Set a Telegram passcode first.");
        return DuressWipe.isSet() ? L10n.t("A duress passcode is set. Tap to change it.")
                : L10n.t("No duress passcode yet. Tap to pick one.");
    }

    /** Opens the duress passcode dialog. [saved] runs once a code is saved, after the row's summary is redrawn. */
    void askDuressPasscode(@Nullable Runnable saved) {
        if (SettingsLock.refuses()) return;
        Activity activity = getActivity();
        if (getView() == null || activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (!AppPasscode.isSet()) {
            Utils.showToastLong(L10n.t("Set a Telegram passcode first."));
            return;
        }
        Dialog prompt = PasscodePrompt.chooseDuress(activity, () -> {
            Preference row = findPreference(DURESS_PASSCODE_ROW);
            if (row != null) row.setSummary(duressPasscodeSummary());
            if (saved != null) saved.run();
        });
        own(prompt);
    }

    /** Delete account (#71): a tap asks about the account in use, then deletes it. */
    private Preference deleteAccountRow(Context context) {
        Row row = new Row(context);
        row.setKey(DELETE_ACCOUNT_ROW);
        row.setTitle(L10n.t("Delete account"));
        row.setPersistent(false);
        row.setSummary(L10n.t("Deletes the account you're using now, with its messages and contacts. If it has a cloud "
                + "password, Telegram waits a week first."));
        row.setOnPreferenceClickListener(p -> {
            showDeleteAccount(context);
            return true;
        });
        return row;
    }

    /**
     * Asks before deleting the account in use, by name, since nothing brings it back. Delete waits
     * dimmed for Telegram's answer, and a refusal leaves the dialog up to try again or cancel.
     */
    void showDeleteAccount(Context context) {
        if (SettingsLock.refuses()) return;
        Accounts.Entry account = DeleteAccount.account();
        if (account == null) {
            Utils.showToastLong(L10n.t("Sign in to Telegram first."));
            return;
        }
        String asked = L10n.f("Telegram deletes %1$s with all its messages and contacts. This can't be undone.",
                L10n.isolate(account.name));
        AlertDialog dialog = show(new AlertDialog.Builder(context)
                .setTitle(L10n.t("Delete this account?"))
                .setMessage(asked)
                .setPositiveButton(L10n.t("Delete account"), null)
                .setNegativeButton(L10n.t("Cancel"), null));
        if (dialog == null) return;
        Button delete = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        DeleteAccount.Answer answer = new DeleteAccount.Answer() {
            @Override public void done(String said) {
                if (dialog.isShowing()) dialog.dismiss();
                Utils.showToastLong(said);
            }

            @Override public void refused(String refused) {
                delete.setEnabled(true);
                dialog.setMessage(asked);
                Utils.showToastLong(refused);
            }
        };
        // Set after show, so a refusal keeps the dialog.
        delete.setOnClickListener(v -> {
            String refused = DeleteAccount.send(account.index, answer);
            if (refused != null) {
                Utils.showToastLong(refused);
                return;
            }
            delete.setEnabled(false);
            dialog.setMessage(L10n.t("Waiting for Telegram."));
        });
    }

    /** Where call recordings are saved: the row names the folder, and a tap picks another. */
    private Preference recordFolderRow(Context context) {
        Row row = new Row(context);
        row.setKey(RECORD_FOLDER_ROW);
        row.setTitle(L10n.t("Recordings folder"));
        row.setPersistent(false);
        row.setSummary(L10n.isolate(CallRecorder.folder()));
        row.setOnPreferenceClickListener(p -> {
            showRecordFolder(context);
            return true;
        });
        return row;
    }

    /** With a folder picked, another or the usual one. With none, straight to the picker. */
    void showRecordFolder(Context context) {
        if (SettingsLock.refuses()) return;
        if (CallRecorder.chosenFolder() == null) {
            pickRecordFolder();
            return;
        }
        show(new AlertDialog.Builder(context)
                .setTitle(L10n.t("Recordings folder"))
                .setMessage(L10n.f("Recordings go to %1$s. The usual folder is %2$s.",
                        L10n.isolate(CallRecorder.folder()), L10n.isolate(CallRecorder.usualFolder())))
                .setPositiveButton(L10n.t("Choose another folder"), (dialog, which) -> pickRecordFolder())
                .setNeutralButton(L10n.t("Use the usual folder"), (dialog, which) -> recordFolderChosen(null))
                .setNegativeButton(L10n.t("Cancel"), null));
    }

    /** The picture behind the lists: the row says how dim it is, and a tap picks one or changes it. */
    private Preference listBackgroundRow(Context context) {
        Row row = new Row(context);
        row.setKey(LIST_BACKGROUND_ROW);
        row.setTitle(L10n.t("Background picture"));
        row.setPersistent(false);
        row.setSummary(listBackgroundSummary(context));
        row.setOnPreferenceClickListener(p -> {
            showListBackground(context, p);
            return true;
        });
        return row;
    }

    static String listBackgroundSummary(@Nullable Context context) {
        if (!SavedPicture.present(context, SavedPicture.LIST_BACKGROUND)) return L10n.t("No picture yet. Tap to pick one.");
        int dim = Settings.LIST_BACKGROUND_DIM.savedValue();
        if (dim == 0) return L10n.t("Picture not dimmed. Tap to change it.");
        return L10n.f("Picture dimmed by %1$s. A lower number is clearer. Tap to change it.", percent(dim));
    }

    /** One choice in the list of dims, worded so its number can't be read as the picture's quality (#173). */
    static String dimLabel(int dim) {
        return dim == 0 ? L10n.t("Not dimmed") : L10n.f("Dimmed by %1$s", percent(dim));
    }

    /**
     * With no picture, straight to the gallery. With one, the dims with the saved one checked, and
     * another picture or none. A dim shows at once; the list closes once it's saved.
     */
    void showListBackground(Context context, Preference row) {
        if (SettingsLock.refuses()) return;
        if (!SavedPicture.present(context, SavedPicture.LIST_BACKGROUND)) {
            pickPicture(LIST_BACKGROUND_REQUEST);
            return;
        }
        CharSequence[] labels = new CharSequence[ListBackground.DIM_STEPS.length];
        for (int i = 0; i < labels.length; i++) labels[i] = dimLabel(ListBackground.DIM_STEPS[i]);
        show(new AlertDialog.Builder(context)
                .setTitle(L10n.t("How much to dim the picture"))
                .setSingleChoiceItems(labels, savedDimChoice(), (dialog, which) -> {
                    boolean started = save((AlertDialog) dialog,
                            () -> Settings.LIST_BACKGROUND_DIM.saveCommitted(ListBackground.DIM_STEPS[which]), landed -> {
                                if (landed) {
                                    ListBackground.redraw();
                                    row.setSummary(listBackgroundSummary(context));
                                    dialog.dismiss();
                                } else {
                                    ((AlertDialog) dialog).getListView().setItemChecked(savedDimChoice(), true);
                                    Utils.showToastLong(L10n.t("Couldn't save the dim. Try again in a moment."));
                                }
                            });
                    if (!started) ((AlertDialog) dialog).getListView().setItemChecked(savedDimChoice(), true);
                })
                .setPositiveButton(L10n.t("Choose another picture"), (dialog, which) -> pickPicture(LIST_BACKGROUND_REQUEST))
                .setNeutralButton(L10n.t("Remove background"), (dialog, which) -> removeListBackground(context))
                .setNegativeButton(L10n.t("Cancel"), null));
    }

    /** Where the saved dim sits among the choices, or -1 for one that's none of them. */
    static int savedDimChoice() {
        int saved = Settings.LIST_BACKGROUND_DIM.savedValue();
        for (int i = 0; i < ListBackground.DIM_STEPS.length; i++) {
            if (ListBackground.DIM_STEPS[i] == saved) return i;
        }
        return -1;
    }

    /** Takes the picture away and turns the switch off, so the lists look like Telegram's again at once. */
    void removeListBackground(Context context) {
        if (SettingsLock.refuses()) return;
        boolean removed = Settings.LIST_BACKGROUND.save(false) && SavedPicture.remove(context, SavedPicture.LIST_BACKGROUND);
        ListBackground.changed();
        Utils.showToastShort(removed ? L10n.t("Background removed.") : L10n.t("Couldn't save that. Try again."));
        refreshSwitches();
    }

    /** Android's photo picker, or the gallery on a phone without one, for a picture saved as [requestCode] says. */
    void pickPicture(int requestCode) {
        Intent picker = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                ? new Intent(MediaStore.ACTION_PICK_IMAGES).setType("image/*")
                : new Intent(Intent.ACTION_GET_CONTENT).setType("image/*").addCategory(Intent.CATEGORY_OPENABLE);
        try {
            startActivityForResult(picker, requestCode);
        } catch (ActivityNotFoundException | IllegalStateException missing) {
            Logger.printInfo(() -> "No picture picker: " + missing.getClass().getSimpleName());
            Utils.showToastLong(L10n.t("This phone has no gallery picker."));
        }
    }

    /**
     * Copies [picture], the picker's answer, into Telegram's own files as [name] off the main
     * thread, then says how it went. The picker's permission to read it lasts as long as the page.
     */
    void pictureChosen(Uri picture, String name) {
        Activity activity = getActivity();
        Context context = activity != null ? activity.getApplicationContext() : Utils.getContext();
        if (context == null) return;
        boolean queued = Utils.runOnBackgroundThread(() -> {
            SavedPicture.Saved saved = SavedPicture.Saved.FAILED;
            try {
                saved = SavedPicture.save(context, picture, name);
            } finally {
                SavedPicture.Saved result = saved;
                Utils.runOnMainThread(() -> pictureSaved(name, result));
            }
        });
        if (!queued) pictureSaved(name, SavedPicture.Saved.FAILED);
    }

    void pictureSaved(String name, SavedPicture.Saved saved) {
        if (saved != SavedPicture.Saved.SAVED) {
            Utils.showToastLong(saved == SavedPicture.Saved.NOT_A_PICTURE ? L10n.t("That file isn't a picture.")
                    : saved == SavedPicture.Saved.TOO_LARGE ? L10n.t("That picture is too large.")
                    : L10n.t("Couldn't save the picture. Try again."));
            return;
        }
        if (SavedPicture.LIST_BACKGROUND.equals(name)) {
            boolean on = Settings.LIST_BACKGROUND.save(true);
            ListBackground.changed();
            Utils.showToastShort(on ? L10n.t("Background picture saved.") : L10n.t("Couldn't save the picture. Try again."));
        }
        if (SavedPicture.CHAT_LIST_BANNER.equals(name)) {
            boolean on = Settings.CHAT_LIST_BANNER.save(ChatListBanner.PICTURE);
            ChatListBanner.changed();
            Utils.showToastShort(on ? L10n.t("Banner picture saved.") : L10n.t("Couldn't save the picture. Try again."));
        }
        if (getPreferenceScreen() != null) refreshSwitches();
    }

    /** A font file of your own (#79): the row names it, and a tap picks one or changes it. */
    private Preference fontFileRow(Context context) {
        Row row = new Row(context);
        row.setKey(FONT_FILE_ROW);
        row.setTitle(L10n.t("Font file"));
        row.setPersistent(false);
        row.setSummary(fontFileSummary(context));
        row.setOnPreferenceClickListener(p -> {
            showFontFile(context);
            return true;
        });
        return row;
    }

    /** The saved font's name, or what a tap does with none. A name whose file is gone counts as none. */
    static String fontFileSummary(@Nullable Context context) {
        String name = Settings.CUSTOM_FONT.savedValue();
        if (name.isEmpty() || !CustomFont.present(context)) {
            return L10n.t("No font file yet. Tap to pick a .ttf or .otf file for all of Telegram's text.");
        }
        return L10n.f("%1$s, used for all of Telegram's text while Use system font is on. Tap to change it.", L10n.isolate(name));
    }

    /** What code in messages is drawn in: the row names the choice, and a tap lists them. */
    private Preference codeFontRow(Context context) {
        Row row = new Row(context);
        row.setKey(CODE_FONT_ROW);
        row.setTitle(L10n.t("Code font"));
        row.setPersistent(false);
        row.setSummary(codeFontSummary());
        row.setOnPreferenceClickListener(p -> {
            showCodeFonts(context, p);
            return true;
        });
        return row;
    }

    /** The choices with the saved one checked, each name in its own face so the pick is seen before it's made. */
    void showCodeFonts(Context context, Preference row) {
        if (SettingsLock.refuses()) return;
        String before = Settings.CODE_FONT.savedValue();
        CharSequence[] labels = new CharSequence[SystemFont.CODE_FONTS.size()];
        for (int i = 0; i < labels.length; i++) labels[i] = codeFontLabel(SystemFont.CODE_FONTS.get(i));
        android.widget.ArrayAdapter<CharSequence> adapter = new android.widget.ArrayAdapter<CharSequence>(
                context, android.R.layout.simple_list_item_single_choice, labels) {
            @Override
            public View getView(int position, View convert, ViewGroup parent) {
                TextView view = (TextView) super.getView(position, convert, parent);
                Typeface face = SystemFont.preview(context, SystemFont.CODE_FONTS.get(position));
                if (face != null) view.setTypeface(face);
                return view;
            }
        };
        show(new AlertDialog.Builder(context)
                .setTitle(L10n.t("Code font"))
                .setSingleChoiceItems(adapter, savedCodeFont(), (dialog, which) -> {
                    boolean started = save((AlertDialog) dialog,
                            () -> Settings.CODE_FONT.saveCommitted(SystemFont.CODE_FONTS.get(which)), landed -> {
                                if (!landed) {
                                    checkSavedCodeFont((AlertDialog) dialog);
                                    Utils.showToastLong(L10n.t("Couldn't save the choice. Try again in a moment."));
                                    return;
                                }
                                row.setSummary(codeFontSummary());
                                dialog.dismiss();
                                // Telegram's own files are in use while the switch is off, and turning it on asks for a restart itself.
                                boolean owed = noteRestartPending(Settings.CODE_FONT, before);
                                if (owed && Settings.USE_SYSTEM_FONT.savedValue()) showRestartDialog(context);
                            });
                    if (!started) checkSavedCodeFont((AlertDialog) dialog);
                })
                .setNegativeButton(L10n.t("Cancel"), null));
    }

    private static int savedCodeFont() {
        return Math.max(0, SystemFont.CODE_FONTS.indexOf(Settings.CODE_FONT.savedValue()));
    }

    private static void checkSavedCodeFont(AlertDialog dialog) {
        dialog.getListView().setItemChecked(savedCodeFont(), true);
    }

    /** A choice as the list, the row and an import preview name it; anything unknown reads as the phone's. */
    static String codeFontLabel(String choice) {
        if (SystemFont.CODE_TELEGRAM.equals(choice)) return L10n.t("Telegram's Roboto Mono");
        if (SystemFont.CODE_SERIF.equals(choice)) return L10n.t("Typewriter");
        return L10n.t("Your phone's monospace");
    }

    static String codeFontSummary() {
        return L10n.f("%1$s, used for code in messages while Use system font is on.", codeFontLabel(Settings.CODE_FONT.savedValue()));
    }

    /** With no font, straight to the file picker. With one, another font or none. */
    void showFontFile(Context context) {
        if (SettingsLock.refuses()) return;
        String name = Settings.CUSTOM_FONT.savedValue();
        if (name.isEmpty() || !CustomFont.present(context)) {
            pickFont();
            return;
        }
        show(new AlertDialog.Builder(context)
                .setTitle(L10n.isolate(name))
                .setPositiveButton(L10n.t("Choose another font"), (dialog, which) -> pickFont())
                .setNeutralButton(L10n.t("Remove font"), (dialog, which) -> removeFont(context))
                .setNegativeButton(L10n.t("Cancel"), null));
    }

    /** The phone's file picker, open to any file: phones don't agree on a type for fonts, and the save checks it. */
    void pickFont() {
        Intent picker = new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("*/*").addCategory(Intent.CATEGORY_OPENABLE);
        try {
            startActivityForResult(picker, FONT_FILE_REQUEST);
        } catch (ActivityNotFoundException | IllegalStateException missing) {
            Logger.printInfo(() -> "No file picker: " + missing.getClass().getSimpleName());
            Utils.showToastLong(L10n.t("Couldn't open the file picker. Try again."));
        }
    }

    /** Copies [font], the picker's answer, into Telegram's own files off the main thread, then says how it went. */
    void fontChosen(Uri font) {
        Activity activity = getActivity();
        Context context = activity != null ? activity.getApplicationContext() : Utils.getContext();
        if (context == null) return;
        boolean queued = Utils.runOnBackgroundThread(() -> {
            CustomFont.Saved saved = CustomFont.Saved.FAILED;
            String name = null;
            try {
                name = CustomFont.name(context, font);
                saved = CustomFont.save(context, font);
            } finally {
                CustomFont.Saved result = saved;
                String named = name;
                Utils.runOnMainThread(() -> fontSaved(context, named, result));
            }
        });
        if (!queued) fontSaved(context, null, CustomFont.Saved.FAILED);
    }

    /**
     * A saved font turns Use system font on too, since it's drawn only while that's on. Telegram
     * keeps the faces it has, so either way the font shows after a restart.
     */
    void fontSaved(Context context, @Nullable String name, CustomFont.Saved saved) {
        if (saved != CustomFont.Saved.SAVED || name == null) {
            Utils.showToastLong(saved == CustomFont.Saved.NOT_A_FONT ? L10n.t("That file isn't a font.")
                    : saved == CustomFont.Saved.TOO_LARGE ? L10n.t("That font file is too large.")
                    : L10n.t("Couldn't save the font. Try again."));
            return;
        }
        String fontBefore = Settings.CUSTOM_FONT.savedValue();
        boolean switchBefore = Settings.USE_SYSTEM_FONT.savedValue();
        // The switch's own row hears this save only once the Setting already holds it, and would
        // take the new value for the one the process runs with: note the running one first.
        noteRestartPending(Settings.USE_SYSTEM_FONT, switchBefore);
        boolean kept = Settings.CUSTOM_FONT.save(name) && Settings.USE_SYSTEM_FONT.save(true);
        noteRestartPending(Settings.CUSTOM_FONT, fontBefore);
        noteRestartPending(Settings.USE_SYSTEM_FONT, switchBefore);
        if (getPreferenceScreen() != null) refreshSwitches();
        if (!kept) {
            Utils.showToastLong(L10n.t("Couldn't save the font. Try again."));
            return;
        }
        Activity activity = getActivity();
        showRestartDialog(activity != null ? activity : context);
    }

    /** A ClearURLs rules file of your own (#142): the row says which list is in use, and a tap picks a file. */
    private Preference clearUrlsFileRow(Context context) {
        Row row = new Row(context);
        row.setKey(CLEARURLS_FILE_ROW);
        row.setTitle(L10n.t("ClearURLs rules file"));
        row.setPersistent(false);
        row.setSummary(clearUrlsFileSummary(context));
        row.setOnPreferenceClickListener(p -> {
            if (!SettingsLock.refuses()) pickClearUrlsFile();
            return true;
        });
        return row;
    }

    /** Which list the ClearURLs rules come from, and how much of a picked file is in use. */
    static String clearUrlsFileSummary(@Nullable Context context) {
        int[] counts = ClearUrls.pickedCounts(context);
        if (counts == null) {
            return L10n.t("Using the built-in list. Tap to pick a ClearURLs rules file, like data.min.json, from this phone.");
        }
        return counts[1] == 0 ? L10n.f("Using your file. Sites: %1$d. Tap to pick another.", counts[0])
                : L10n.f("Using your file. Sites: %1$d, patterns skipped: %2$d. Tap to pick another.", counts[0], counts[1]);
    }

    /** Forgets the rules file at once; there's nothing to forget without one. */
    private Preference builtInListRow(Context context) {
        Row row = new Row(context);
        row.actsAtOnce = true;
        row.setKey(CLEARURLS_BUILT_IN_ROW);
        row.setTitle(L10n.t("Use the built-in list"));
        row.setPersistent(false);
        row.setSummary(L10n.t("Forgets your rules file and goes back to the list built into this app."));
        row.setEnabled(ClearUrls.pickedCounts(context) != null);
        row.setOnPreferenceClickListener(p -> {
            useBuiltInList(context);
            return true;
        });
        return row;
    }

    private void refreshClearUrlsRows() {
        Preference file = findPreference(CLEARURLS_FILE_ROW);
        if (file != null) file.setSummary(clearUrlsFileSummary(getContext()));
        Preference builtIn = findPreference(CLEARURLS_BUILT_IN_ROW);
        if (builtIn != null) builtIn.setEnabled(ClearUrls.pickedCounts(getContext()) != null);
    }

    /**
     * The phone's file picker, for JSON. Phones label a .json file as JSON, text or plain bytes, so
     * all three are offered and the file's contents decide.
     */
    void pickClearUrlsFile() {
        Intent picker = new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("*/*").addCategory(Intent.CATEGORY_OPENABLE)
                .putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"application/json", "text/plain", "application/octet-stream"});
        try {
            startActivityForResult(picker, CLEARURLS_FILE_REQUEST);
        } catch (ActivityNotFoundException | IllegalStateException missing) {
            Logger.printInfo(() -> "No file picker: " + missing.getClass().getSimpleName());
            Utils.showToastLong(L10n.t("Couldn't open the file picker. Try again."));
        }
    }

    /** Reads [rules], the picker's answer, off the main thread, then says how it went. */
    void clearUrlsFileChosen(Uri rules) {
        Activity activity = getActivity();
        Context context = activity != null ? activity.getApplicationContext() : Utils.getContext();
        if (context == null) return;
        boolean queued = Utils.runOnBackgroundThread(() -> {
            ClearUrls.Picked picked = null;
            try {
                picked = ClearUrls.pick(context, rules);
            } finally {
                ClearUrls.Picked result = picked;
                Utils.runOnMainThread(() -> clearUrlsFileLoaded(result));
            }
        });
        if (!queued) clearUrlsFileLoaded(null);
    }

    void clearUrlsFileLoaded(@Nullable ClearUrls.Picked picked) {
        ClearUrls.Loaded result = picked == null ? ClearUrls.Loaded.FAILED : picked.result;
        if (result == ClearUrls.Loaded.LOADED) {
            Utils.showToastLong(picked.skipped == 0 ? L10n.f("Rules file loaded. Sites: %1$d", picked.sites)
                    : L10n.f("Rules file loaded. Sites: %1$d, patterns skipped: %2$d", picked.sites, picked.skipped));
        } else {
            Utils.showToastLong(result == ClearUrls.Loaded.NOT_A_LIST ? L10n.t("That file isn't a ClearURLs rules list.")
                    : result == ClearUrls.Loaded.TOO_LARGE ? L10n.t("That rules file is too large.")
                    : L10n.t("Couldn't load the rules file. Try again."));
        }
        if (getPreferenceScreen() != null) refreshClearUrlsRows();
    }

    void useBuiltInList(Context context) {
        if (SettingsLock.refuses()) return;
        if (ClearUrls.useBuiltIn(context)) {
            Utils.showToastLong(L10n.t("Back to the built-in list."));
        } else {
            Utils.showToastLong(L10n.t("Couldn't remove the rules file. Try again."));
        }
        refreshClearUrlsRows();
    }

    /** Deletes the font. Text that already has it keeps it until Telegram restarts. */
    void removeFont(Context context) {
        if (SettingsLock.refuses()) return;
        if (!CustomFont.remove(context)) {
            Utils.showToastShort(L10n.t("Couldn't save that. Try again."));
            return;
        }
        String before = Settings.CUSTOM_FONT.savedValue();
        Settings.CUSTOM_FONT.save("");
        refreshSwitches();
        if (noteRestartPending(Settings.CUSTOM_FONT, before)) showRestartDialog(context);
        else Utils.showToastShort(L10n.t("Font removed."));
    }

    /** The chat list banner: the row says which one shows, and a tap offers colors, a picture or none. */
    private Preference chatListBannerRow(Context context) {
        Row row = new Row(context);
        row.setKey(CHAT_LIST_BANNER_ROW);
        row.setTitle(L10n.t("Chat list banner"));
        row.setPersistent(false);
        row.setSummary(chatListBannerSummary(context));
        row.setOnPreferenceClickListener(p -> {
            showChatListBanner(context, p);
            return true;
        });
        return row;
    }

    /** The banner's choices in the order the list shows them: none, each gradient, then the picture. */
    static String[] chatListBannerChoices() {
        String[] choices = new String[ChatListBanner.GRADIENTS.length + 2];
        choices[0] = ChatListBanner.NONE;
        System.arraycopy(ChatListBanner.GRADIENTS, 0, choices, 1, ChatListBanner.GRADIENTS.length);
        choices[choices.length - 1] = ChatListBanner.PICTURE;
        return choices;
    }

    /** What [saved] is called in the banner's list, the settings file's preview and the row. */
    static String chatListBannerLabel(@Nullable String saved) {
        if (ChatListBanner.PICTURE.equals(saved)) return L10n.t("Your picture");
        switch (ChatListBanner.gradientName(saved)) {
            case "dusk": return L10n.t("Dusk");
            case "ocean": return L10n.t("Ocean");
            case "forest": return L10n.t("Forest");
            case "ember": return L10n.t("Ember");
            case "slate": return L10n.t("Slate");
            default: return L10n.t("None");
        }
    }

    static String chatListBannerSummary(@Nullable Context context) {
        String saved = Settings.CHAT_LIST_BANNER.savedValue();
        boolean picture = ChatListBanner.PICTURE.equals(saved) && SavedPicture.present(context, SavedPicture.CHAT_LIST_BANNER);
        if (ChatListBanner.showsSomething(saved, picture)) return chatListBannerLabel(saved);
        return L10n.t("None. Tap to pick colors or a picture.");
    }

    /** Where the saved banner sits among the choices; a picture that's gone counts as none. */
    static int savedBannerChoice(@Nullable Context context) {
        String saved = Settings.CHAT_LIST_BANNER.savedValue();
        boolean picture = ChatListBanner.PICTURE.equals(saved) && SavedPicture.present(context, SavedPicture.CHAT_LIST_BANNER);
        if (!ChatListBanner.showsSomething(saved, picture)) return 0;
        return Arrays.asList(chatListBannerChoices()).indexOf(saved);
    }

    /**
     * None, the gradients and a picture, with the one showing checked. A gradient or a picture
     * that's already saved shows at once; a picture not picked yet opens the gallery first. None
     * takes the picture away too.
     */
    void showChatListBanner(Context context, Preference row) {
        if (SettingsLock.refuses()) return;
        String[] choices = chatListBannerChoices();
        CharSequence[] labels = new CharSequence[choices.length];
        for (int i = 0; i < choices.length; i++) {
            labels[i] = ChatListBanner.PICTURE.equals(choices[i]) ? L10n.t("Picture from your gallery") : chatListBannerLabel(choices[i]);
        }
        boolean hasPicture = SavedPicture.present(context, SavedPicture.CHAT_LIST_BANNER);
        AlertDialog.Builder builder = new AlertDialog.Builder(context)
                .setTitle(L10n.t("Chat list banner"))
                .setSingleChoiceItems(labels, savedBannerChoice(context), (dialog, which) -> {
                    String choice = choices[which];
                    if (ChatListBanner.NONE.equals(choice)) {
                        dialog.dismiss();
                        removeChatListBanner(context);
                        return;
                    }
                    if (ChatListBanner.PICTURE.equals(choice) && !SavedPicture.present(context, SavedPicture.CHAT_LIST_BANNER)) {
                        dialog.dismiss();
                        pickPicture(CHAT_LIST_BANNER_REQUEST);
                        return;
                    }
                    boolean started = save((AlertDialog) dialog, () -> Settings.CHAT_LIST_BANNER.saveCommitted(choice), landed -> {
                        if (landed) {
                            ChatListBanner.changed();
                            row.setSummary(chatListBannerSummary(context));
                            dialog.dismiss();
                        } else {
                            ((AlertDialog) dialog).getListView().setItemChecked(savedBannerChoice(context), true);
                            Utils.showToastLong(L10n.t("Couldn't save the choice. Try again in a moment."));
                        }
                    });
                    if (!started) ((AlertDialog) dialog).getListView().setItemChecked(savedBannerChoice(context), true);
                })
                .setNegativeButton(L10n.t("Cancel"), null);
        if (hasPicture) builder.setPositiveButton(L10n.t("Choose another picture"), (dialog, which) -> pickPicture(CHAT_LIST_BANNER_REQUEST));
        show(builder);
    }

    /** Takes the banner and its picture away, so the chat list's bar looks like Telegram's again at once. */
    void removeChatListBanner(Context context) {
        if (SettingsLock.refuses()) return;
        boolean removed = Settings.CHAT_LIST_BANNER.save(ChatListBanner.NONE)
                && SavedPicture.remove(context, SavedPicture.CHAT_LIST_BANNER);
        ChatListBanner.changed();
        Utils.showToastShort(removed ? L10n.t("Banner removed.") : L10n.t("Couldn't save that. Try again."));
        refreshSwitches();
    }

    /**
     * One of the chat list banner's percents (#116), saved under [setting]: the row says the one
     * picked, and a tap lists [choices].
     */
    private Preference bannerPercentRow(Context context, String key, String title, IntegerSetting setting, int[] choices,
            Supplier<String> summary) {
        Row row = new Row(context);
        row.setKey(key);
        row.setTitle(title);
        row.setPersistent(false);
        row.setSummary(summary.get());
        row.setOnPreferenceClickListener(p -> {
            showBannerPercents(context, p, title, setting, choices, summary);
            return true;
        });
        return row;
    }

    /** [choices] as percents with the saved one checked. A pick is saved, and the chat list's bar shows it at once. */
    void showBannerPercents(Context context, Preference row, String title, IntegerSetting setting, int[] choices,
            Supplier<String> summary) {
        if (SettingsLock.refuses()) return;
        CharSequence[] labels = new CharSequence[choices.length];
        for (int i = 0; i < labels.length; i++) labels[i] = percent(choices[i]);
        show(new AlertDialog.Builder(context)
                .setTitle(title)
                .setSingleChoiceItems(labels, savedPercentChoice(setting, choices), (dialog, which) -> {
                    boolean started = save((AlertDialog) dialog, () -> setting.saveCommitted(choices[which]), landed -> {
                        if (landed) {
                            ChatListBanner.redraw();
                            row.setSummary(summary.get());
                            dialog.dismiss();
                        } else {
                            ((AlertDialog) dialog).getListView().setItemChecked(savedPercentChoice(setting, choices), true);
                            Utils.showToastLong(L10n.t("Couldn't save the choice. Try again in a moment."));
                        }
                    });
                    if (!started) ((AlertDialog) dialog).getListView().setItemChecked(savedPercentChoice(setting, choices), true);
                })
                .setNegativeButton(L10n.t("Cancel"), null));
    }

    /** Where [setting]'s saved percent sits among [choices], or -1 for one that's none of them. */
    static int savedPercentChoice(IntegerSetting setting, int[] choices) {
        int saved = setting.savedValue();
        for (int i = 0; i < choices.length; i++) {
            if (choices[i] == saved) return i;
        }
        return -1;
    }

    static String bannerOpacitySummary() {
        return L10n.f("%1$s. Lower lets Telegram's bar show through.", percent(Settings.CHAT_LIST_BANNER_OPACITY.savedValue()));
    }

    static String bannerZoomSummary() {
        return L10n.f("%1$s. Higher shows the middle of your picture larger.", percent(Settings.CHAT_LIST_BANNER_ZOOM.savedValue()));
    }

    /** Android's folder picker, asked for a folder Telegram can keep writing to after a restart. */
    private void pickRecordFolder() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION
                | Intent.FLAG_GRANT_WRITE_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION
                | Intent.FLAG_GRANT_PREFIX_URI_PERMISSION);
        try {
            startActivityForResult(intent, RECORD_FOLDER_REQUEST);
        } catch (ActivityNotFoundException missing) {
            Logger.printInfo(() -> "No folder picker for call recordings");
            Utils.showToastLong(L10n.t("This phone has no folder picker."));
        }
    }

    /**
     * Saves [tree], the picker's answer, as the recordings folder with a permission that lasts, or
     * with null goes back to the usual folder. The permission for the folder it replaces is let go
     * once the new choice is saved, and the one just taken is let go if it isn't.
     */
    void recordFolderChosen(@Nullable Uri tree) {
        Activity activity = getActivity();
        Context context = activity != null ? activity.getApplicationContext() : Utils.getContext();
        if (context == null) return;
        if (tree != null) {
            try {
                context.getContentResolver().takePersistableUriPermission(tree, FOLDER_ACCESS);
            } catch (SecurityException refused) {
                Logger.printInfo(() -> "The picked folder came without a lasting permission");
                Utils.showToastLong(L10n.t("Couldn't use that folder. Pick another one."));
                return;
            }
        }
        Uri before = CallRecorder.chosenFolder();
        String value = tree == null ? "" : tree.toString();
        boolean queued = Utils.runInOrderOnBackgroundThread(() -> {
            boolean saved = false;
            try {
                saved = Settings.RECORD_CALLS_FOLDER.saveCommitted(value);
            } finally {
                boolean result = saved;
                Utils.runOnMainThread(() -> recordFolderSaved(context, result, before, tree));
            }
        });
        if (!queued) recordFolderSaved(context, false, before, tree);
    }

    private static final int FOLDER_ACCESS = Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION;

    private void recordFolderSaved(Context context, boolean saved, @Nullable Uri before, @Nullable Uri tree) {
        Uri kept = saved ? tree : before;
        Uri dropped = saved ? before : tree;
        if (dropped != null && !dropped.equals(kept)) {
            try {
                context.getContentResolver().releasePersistableUriPermission(dropped, FOLDER_ACCESS);
            } catch (SecurityException notHeld) {
                // Already gone with the folder.
            }
        }
        if (!saved) {
            Utils.showToastLong(L10n.t("Couldn't save the folder. Try again in a moment."));
            return;
        }
        if (getPreferenceScreen() == null) return;
        Preference row = findPreference(RECORD_FOLDER_ROW);
        if (row != null) row.setSummary(L10n.isolate(CallRecorder.folder()));
        Preference record = findPreference(Settings.RECORD_CALLS.key);
        if (record != null) record.setSummary(recordCallsSummary());
    }

    /** The same choice in a few words, for a line in the import preview. */
    static String recordKeepShort(int days) {
        if (days <= 0 || !RECORD_KEEP_DAYS.contains(days)) return L10n.t("Until you delete them");
        return L10n.quantity(days, "%1$d day", "%1$d days", days);
    }

    /** The forwarding rules for the account shown now: the row names them, and a tap lists them to add to or take from. */
    private Preference forwardingRulesRow(Context context) {
        Row row = new Row(context);
        row.setKey(FORWARDING_RULES_ROW);
        row.setTitle(L10n.t("Forwarding rules"));
        row.setPersistent(false);
        row.setSummary(forwardingRulesSummary(AutoForwarding.shown()));
        row.setOnPreferenceClickListener(p -> {
            showForwardingRules(context);
            return true;
        });
        return row;
    }

    private void refreshForwardingRulesRow() {
        Preference row = findPreference(FORWARDING_RULES_ROW);
        if (row != null) row.setSummary(forwardingRulesSummary(AutoForwarding.shown()));
    }

    /** The rules for the account shown now, one a line, or that there are none. */
    static String forwardingRulesSummary(@Nullable AutoForwarding.Shown shown) {
        if (shown == null || shown.rules.isEmpty()) return L10n.t("No rules yet.");
        List<String> rules = new ArrayList<>();
        for (AutoForwarding.Rule rule : shown.rules) rules.add(ruleLabel(shown, rule));
        return TextUtils.join("\n", rules);
    }

    private static String ruleLabel(AutoForwarding.Shown shown, AutoForwarding.Rule rule) {
        String from = shown.name(rule.source);
        String to = shown.name(rule.destination);
        if (rule.hideCaption) {
            return rule.mediaOnly ? L10n.f("%1$s to %2$s, media only, without sender name or caption", from, to)
                    : L10n.f("%1$s to %2$s, without sender name or caption", from, to);
        }
        if (rule.hideSender) {
            return rule.mediaOnly ? L10n.f("%1$s to %2$s, media only, without sender name", from, to)
                    : L10n.f("%1$s to %2$s, without sender name", from, to);
        }
        return rule.mediaOnly ? L10n.f("%1$s to %2$s, media only", from, to) : L10n.f("%1$s to %2$s", from, to);
    }

    /**
     * The account's rules: a tap on one opens its choices, where it can also be removed, and Add
     * rule picks the chat new messages come from, the chat they go to, what goes and how.
     */
    void showForwardingRules(Context context) {
        if (SettingsLock.refuses()) return;
        AutoForwarding.Shown shown = AutoForwarding.shown();
        if (shown == null) {
            Utils.showToastLong(L10n.t("Couldn't read your chats."));
            return;
        }
        if (shown.user == 0) {
            Utils.showToastLong(L10n.t("Sign in to Telegram first."));
            return;
        }
        List<AutoForwarding.Rule> rules = shown.rules;
        AlertDialog.Builder builder = new AlertDialog.Builder(context)
                .setPositiveButton(L10n.t("Add rule"), (d, which) -> pickForwardingSource(context, shown))
                .setNegativeButton(L10n.t("Close"), null);
        if (rules.isEmpty()) {
            builder.setTitle(L10n.t("Forwarding rules")).setMessage(L10n.t("No rules yet."));
        } else {
            CharSequence[] labels = new CharSequence[rules.size()];
            for (int i = 0; i < rules.size(); i++) labels[i] = ruleLabel(shown, rules.get(i));
            builder.setTitle(L10n.t("Tap a rule to change or remove it"))
                    .setItems(labels, (d, which) -> forwardingRuleChoices(context, shown, rules.get(which), true));
        }
        show(builder);
    }

    /**
     * A rule's two choices, the ones Telegram's Forward options offer: without the sender's name,
     * and without captions, which as there takes the sender's name too. Save keeps them, and on a
     * saved rule Remove takes it off the list.
     */
    void forwardingRuleChoices(Context context, AutoForwarding.Shown shown, AutoForwarding.Rule rule, boolean saved) {
        boolean[] ticked = {rule.hideSender, rule.hideCaption};
        AlertDialog.Builder builder = new AlertDialog.Builder(context)
                .setTitle(ruleLabel(shown, rule.with(false, false)))
                .setMultiChoiceItems(new CharSequence[]{L10n.t("Without sender name"), L10n.t("Without caption")}, ticked,
                        (d, which, checked) -> {
                            if (which == 1 && checked) ticked[0] = true;
                            if (which == 0 && !checked) ticked[1] = false;
                            ListView list = ((AlertDialog) d).getListView();
                            list.setItemChecked(0, ticked[0]);
                            list.setItemChecked(1, ticked[1]);
                        })
                .setPositiveButton(L10n.t("Save"), null)
                .setNegativeButton(L10n.t("Cancel"), null);
        if (saved) builder.setNeutralButton(L10n.t("Remove"), null);
        AlertDialog dialog = show(builder);
        if (dialog == null) return;
        // Set here rather than on the builder, so a tap waits for the save instead of closing the dialog.
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            AutoForwarding.Rule chosen = rule.with(ticked[0], ticked[1]);
            save(dialog, () -> saved ? AutoForwarding.change(chosen) : AutoForwarding.add(chosen), landed -> {
                if (!landed) {
                    Utils.showToastLong(L10n.t("Couldn't save the rules. Try again in a moment."));
                    return;
                }
                Utils.showToastShort(L10n.t("Rule saved"));
                refreshForwardingRulesRow();
                dialog.dismiss();
                if (saved) showForwardingRules(context);
            });
        });
        if (!saved) return;
        dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(v ->
                save(dialog, () -> AutoForwarding.remove(rule), landed -> {
                    if (!landed) {
                        Utils.showToastLong(L10n.t("Couldn't save the rules. Try again in a moment."));
                        return;
                    }
                    Utils.showToastShort(L10n.t("Rule removed"));
                    refreshForwardingRulesRow();
                    dialog.dismiss();
                    showForwardingRules(context);
                }));
    }

    /** Add rule, first: the chat new messages come from. */
    private void pickForwardingSource(Context context, AutoForwarding.Shown shown) {
        List<AutoForwarding.Chat> chats = shown.sources();
        if (chats.isEmpty() || shown.chats.size() < 2) {
            Utils.showToastLong(L10n.t("A rule needs two chats."));
            return;
        }
        show(new AlertDialog.Builder(context)
                .setTitle(L10n.t("Forward new messages from"))
                .setItems(chatNames(chats), (d, which) -> pickForwardingDestination(context, shown, chats.get(which).id))
                .setNegativeButton(L10n.t("Cancel"), null));
    }

    /** Then the chat they go to, any you can post in but the first. */
    private void pickForwardingDestination(Context context, AutoForwarding.Shown shown, long source) {
        List<AutoForwarding.Chat> chats = shown.destinations(source);
        if (chats.isEmpty()) {
            Utils.showToastLong(L10n.t("A rule needs two chats."));
            return;
        }
        show(new AlertDialog.Builder(context)
                .setTitle(L10n.t("Forward them to"))
                .setItems(chatNames(chats), (d, which) -> pickForwardingKind(context, shown, source, chats.get(which).id))
                .setNegativeButton(L10n.t("Cancel"), null));
    }

    /** Then what goes: every message, or only the ones with media. A tap moves on to the rule's choices, where Save saves it. */
    private void pickForwardingKind(Context context, AutoForwarding.Shown shown, long source, long destination) {
        AutoForwarding.Rule every = new AutoForwarding.Rule(shown.user, source, destination, false);
        for (AutoForwarding.Rule held : shown.rules) {
            if (held.samePair(every)) {
                Utils.showToastLong(L10n.t("Those chats already have a rule."));
                return;
            }
        }
        show(new AlertDialog.Builder(context)
                .setTitle(L10n.t("What to forward"))
                .setItems(new CharSequence[]{L10n.t("Every message"), L10n.t("Only messages with media")}, (d, which) ->
                        forwardingRuleChoices(context, shown, new AutoForwarding.Rule(shown.user, source, destination, which == 1), false))
                .setNegativeButton(L10n.t("Cancel"), null));
    }

    private static CharSequence[] chatNames(List<AutoForwarding.Chat> chats) {
        CharSequence[] names = new CharSequence[chats.size()];
        for (int i = 0; i < chats.size(); i++) names[i] = chats.get(i).name;
        return names;
    }

    /** What the Data Saver switch does, then what Android reports right now, read when the page opens. */
    static String dataSaverSummary(DataSaverDownloads.Status status) {
        String saver;
        switch (status.dataSaver) {
            case ON:
                saver = L10n.t("Android's Data Saver is on.");
                break;
            case OFF:
                saver = L10n.t("Android's Data Saver is off.");
                break;
            case ALLOWED:
                saver = L10n.t("Android's Data Saver is on, but Telegram may use data freely.");
                break;
            default:
                saver = L10n.t("Android doesn't say whether Data Saver is on.");
                break;
        }
        String metered = status.metered == null
                ? L10n.t("Android doesn't say whether this network is metered.")
                : status.metered ? L10n.t("This network is metered.") : L10n.t("This network isn't metered.");
        return L10n.t("While Android's Data Saver is on and the network is metered, Telegram doesn't start photos, videos,"
                + " files, voice messages, music or stories downloading on its own, and stops the ones in its download queue."
                + " What you tap still downloads.") + "\n" + saver + " " + metered;
    }

    /** A percent the way this language writes one. */
    static String percent(int value) {
        return NumberFormat.getPercentInstance(L10n.locale()).format(value / 100.0);
    }

    /** One list of message filters: the row says how many it holds, and a tap opens the list to edit. */
    private Preference filtersRow(Context context, StringSetting list, String key, String title) {
        Row row = new Row(context);
        row.setKey(key);
        row.setTitle(title);
        row.setPersistent(false);
        row.setSummary(FilterEditor.summary(list));
        row.setOnPreferenceClickListener(p -> {
            Activity activity = getActivity();
            if (SettingsLock.refuses()) return true;
            if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) own(FilterEditor.open(activity, p, list, title));
            return true;
        });
        return row;
    }

    /** The text beside the chat list's title: the row shows it, and a tap opens its editor. */
    private Preference titleEmojiRow(Context context) {
        Row row = new Row(context);
        row.setKey(TitleEmojiEditor.KEY);
        row.setTitle(L10n.t("Emoji next to the chat list title"));
        row.setPersistent(false);
        row.setSummary(TitleEmojiEditor.summary(Settings.TITLE_EMOJI.savedValue()));
        row.setOnPreferenceClickListener(p -> {
            Activity activity = getActivity();
            if (SettingsLock.refuses()) return true;
            if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                own(TitleEmojiEditor.open(activity, p, before -> titleEmojiSaved(activity, before)));
            }
            return true;
        });
        return row;
    }

    /** The chat list builds its title once, so a new text waits for a restart unless it's the one running. */
    private void titleEmojiSaved(Context context, String before) {
        if (noteRestartPending(Settings.TITLE_EMOJI, before)) showRestartDialog(context);
        else Utils.showToastShort(L10n.t("Saved."));
    }

    /** The text shown in place of Telegram's name: the row shows it, and a tap opens its editor. */
    private Preference chatListTitleRow(Context context) {
        Row row = new Row(context);
        row.setKey(TitleEmojiEditor.TITLE_KEY);
        row.setTitle(L10n.t("Text for the chat list title"));
        row.setPersistent(false);
        row.setSummary(TitleEmojiEditor.titleSummary(Settings.CHAT_LIST_TITLE_TEXT.savedValue()));
        row.setOnPreferenceClickListener(p -> {
            Activity activity = getActivity();
            if (SettingsLock.refuses()) return true;
            if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                own(TitleEmojiEditor.openTitle(activity, p, before -> chatListTitleSaved(activity, before)));
            }
            return true;
        });
        return row;
    }

    /** Like the emoji, the title text waits for a restart unless it's the one running. */
    private void chatListTitleSaved(Context context, String before) {
        if (noteRestartPending(Settings.CHAT_LIST_TITLE_TEXT, before)) showRestartDialog(context);
        else Utils.showToastShort(L10n.t("Saved."));
    }

    /** One of the words next to a message's time: the row shows it, and a tap opens its editor. */
    private Preference markRow(Context context, String key, StringSetting setting) {
        Row row = new Row(context);
        row.setKey(key);
        row.setTitle(MarkEditor.title(setting));
        row.setPersistent(false);
        row.setSummary(MarkEditor.summary(setting));
        row.setOnPreferenceClickListener(p -> {
            Activity activity = getActivity();
            if (SettingsLock.refuses()) return true;
            if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) own(MarkEditor.open(activity, p, setting));
            return true;
        });
        return row;
    }

    /** Where the outside translate sends text: the row names the service, and a tap opens its editor. */
    private Preference translateServiceRow(Context context) {
        Row row = new Row(context);
        row.setKey(TranslateServiceEditor.KEY);
        row.setTitle(L10n.t("Translation service"));
        row.setPersistent(false);
        row.setSummary(TranslateServiceEditor.summary(OutsideTranslate.service()));
        row.setOnPreferenceClickListener(p -> {
            Activity activity = getActivity();
            if (SettingsLock.refuses()) return true;
            if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) own(TranslateServiceEditor.open(activity, p));
            return true;
        });
        return row;
    }

    /** Where Ask assistant sends messages: the row names the service in use, and a tap lists the saved ones or adds the first. */
    private Preference assistantServiceRow(Context context) {
        Row row = new Row(context);
        row.setKey(AssistantEditor.SERVICE_KEY);
        row.setTitle(L10n.t("Assistant service"));
        row.setPersistent(false);
        row.setSummary(AssistantEditor.serviceSummary());
        row.setOnPreferenceClickListener(p -> {
            Activity activity = getActivity();
            if (SettingsLock.refuses()) return true;
            if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) AssistantEditor.openServices(activity, p, this::own);
            return true;
        });
        return row;
    }

    /** What Ask assistant can ask: the row names the prompts, and a tap lists them to change or add to. */
    private Preference assistantPromptsRow(Context context) {
        Row row = new Row(context);
        row.setKey(AssistantEditor.PROMPTS_KEY);
        row.setTitle(L10n.t("Assistant prompts"));
        row.setPersistent(false);
        row.setSummary(AssistantEditor.promptsSummary());
        row.setOnPreferenceClickListener(p -> {
            Activity activity = getActivity();
            if (SettingsLock.refuses()) return true;
            if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) AssistantEditor.openPrompts(activity, p, this::own);
            return true;
        });
        return row;
    }

    /** The language the outside translate writes in: the row names it, and a tap lists every one with a search. */
    private Preference translateTargetRow(Context context) {
        Row row = new Row(context);
        row.setKey(TranslateTargetPicker.KEY);
        row.setTitle(L10n.t("Translate into"));
        row.setPersistent(false);
        row.setSummary(TranslateTargetPicker.summary(Settings.TRANSLATE_TARGET.savedValue()));
        row.setOnPreferenceClickListener(p -> {
            Activity activity = getActivity();
            if (SettingsLock.refuses()) return true;
            if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) own(TranslateTargetPicker.open(activity, p));
            return true;
        });
        return row;
    }

    /**
     * The push app can end the sign-up, or be removed, while Telegram is in the background, so the
     * row reads its state again on the way back.
     */
    private void showPushApp() {
        if (getPreferenceScreen() == null) return;
        Preference row = findPreference(UnifiedPushPicker.KEY);
        if (row != null) row.setSummary(UnifiedPush.status(row.getContext(), Settings.UNIFIED_PUSH.savedValue()));
    }

    /** Which UnifiedPush app the sign-up goes to, and how it's going. Tapping it picks another app. */
    private Preference pushAppRow(Context context) {
        Row row = new Row(context);
        row.setKey(UnifiedPushPicker.KEY);
        row.setTitle(L10n.t("Push app"));
        row.setPersistent(false);
        row.setSummary(UnifiedPush.status(context, Settings.UNIFIED_PUSH.savedValue()));
        row.setOnPreferenceClickListener(p -> {
            Activity activity = getActivity();
            if (SettingsLock.refuses()) return true;
            if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                AlertDialog picker = UnifiedPushPicker.open(activity, p);
                if (picker != null) own(picker);
            }
            return true;
        });
        return row;
    }

    /**
     * What Android says about sending Telegram's web addresses here, and the way to its page for
     * them (Morphe Manager #1028). The page opens over Telegram, so the row reads the state again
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
        Utils.showToastLong(L10n.t("App settings didn't open. Try App info, then Open by default."));
    }

    /** The Ko-fi page, for a browser, in a task of its own so it never opens inside Telegram's. */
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
            // No browser, or none switched on. Uncaught, Android's exception closed Telegram.
            Logger.printInfo(() -> "No app opened the support link");
            Utils.showToastLong(L10n.f("Can't open the link. Go to %1$s.",
                    L10n.isolate(SUPPORT_ADDRESS)));
        }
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
     * Why this start runs paused, what a pause does and doesn't reach, and that nothing the reader
     * saved has changed.
     */
    static String pausedSummary(HushTelegramPause.Reason reason, String packageName) {
        String why;
        switch (reason) {
            case CRASH_LOOP:
                // Only a crash, a native crash or a hang counts toward safe mode (HushTelegramPause).
                why = L10n.t("Telegram crashed or froze within a minute of starting three times in a row, so "
                        + "HushTelegram paused itself.");
                break;
            case MARKER_FILE:
                why = L10n.f("A file named %1$s in %2$s paused HushTelegram.",
                        L10n.isolate(HushTelegramPause.MARKER_FILE_NAME), L10n.isolate(markerFolder(packageName)));
                break;
            default:
                why = L10n.t("You paused HushTelegram.");
                break;
        }
        return why + " " + L10n.t("Every switch except Debug logging acts as if it were off. Your choices stay saved. "
                + "Edits made when you patched stay in.");
    }

    /**
     * Where the marker file goes, the way a file manager shows it: the app's own files folder, not
     * the folder above it, which is the one a person finds first.
     */
    static String markerFolder(String packageName) {
        return "Android/data/" + packageName + "/files";
    }

    /**
     * The theme every row and dialog on this screen is built with, over Telegram's own: dark
     * Material, which the black page reads on whatever the host activity's theme is.
     */
    static Context themed(Context base) {
        // Telegram mirrors its own widgets and disables framework RTL in its manifest. Only
        // these platform settings views opt in; the host's ApplicationInfo stays untouched.
        return new ContextThemeWrapper(base, ScreenColors.THEME) {
            private final android.content.pm.ApplicationInfo info =
                    new android.content.pm.ApplicationInfo(base.getApplicationInfo());
            { info.flags |= android.content.pm.ApplicationInfo.FLAG_SUPPORTS_RTL; }
            @Override public android.content.pm.ApplicationInfo getApplicationInfo() { return info; }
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

    /** The page is black in every Telegram theme (the AMOLED rule), so a confirm over it is dark too. */
    @Override
    protected boolean alwaysDark() {
        return true;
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

    /**
     * One switch for each signed-in account under Receive only mode or Power off accounts. The
     * list is Telegram's own, read when the page is drawn, and each switch saves at once.
     */
    private static void addAccountRows(Context context, PreferenceCategory page, boolean power) {
        for (Accounts.Entry account : Accounts.signedIn()) {
            SwitchPreference row = new Toggle(context);
            row.setPersistent(false);
            row.setTitle(account.name);
            row.setSummary(power ? L10n.t("Powered off") : L10n.t("Receive only"));
            row.setChecked(power ? AccountGuard.isListedOff(account.index) : AccountGuard.isListedReceiveOnly(account.index));
            row.setOnPreferenceChangeListener((changed, value) -> {
                boolean on = Boolean.TRUE.equals(value);
                boolean saved = power ? AccountGuard.setPoweredOff(account.index, on) : AccountGuard.setReceiveOnly(account.index, on);
                if (!saved) Utils.showToastShort(L10n.t("Couldn't save that. Try again."));
                return saved;
            });
            page.addPreference(row);
        }
    }

    static SwitchPreference toggle(Context context, BooleanSetting setting, String title, String summary) {
        SwitchPreference preference = new Toggle(context);
        preference.setKey(setting.key);
        preference.setTitle(title);
        preference.setSummary(summary);
        // A switch Telegram can see leads its red line with a red ! when bound ({@link TelegramSees}).
        return preference;
    }

    /** The page a family's rows go on: only asked for a family in this build, so its page is drawn. */
    private static PreferenceCategory on(Map<PatchFamily.Page, PreferenceCategory> pages, PatchFamily family) {
        return pages.get(PatchFamily.Page.of(family));
    }

    /** Turning [row] on turns [other] off, for two switches that can't both be on. */
    private static void turnsOff(SwitchPreference row, SwitchPreference other) {
        row.setOnPreferenceChangeListener((changed, value) -> {
            if (Boolean.TRUE.equals(value) && other.isChecked()) other.setChecked(false);
            return true;
        });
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
     * Long words break where their language hyphenates them.
     */
    static void showAllText(View row) {
        TextView title = row.findViewById(android.R.id.title);
        if (title != null) {
            title.setSingleLine(false);
            title.setMaxLines(Integer.MAX_VALUE);
            L10n.hyphenate(title);
        }
        TextView summary = row.findViewById(android.R.id.summary);
        if (summary != null) {
            summary.setMaxLines(Integer.MAX_VALUE);
            L10n.hyphenate(summary);
        }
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
    static class Row extends Preference implements ImmediateAction {
        /** Set on a row whose tap does what it says at once, which then goes without a chevron. */
        boolean actsAtOnce;
        /** Set on a row whose line is the choice it holds, shown at the end of the title's line when short. */
        boolean holdsValue;
        /**
         * What the row is for, on the main page's rows under the categories (Report a problem). While
         * it's the summary it goes behind the row's "?", so the row is its title alone (the 2026-12-28
         * review). A line put there later shows as before.
         */
        @Nullable CharSequence explained;
        /** The line {@link #showLine} put in place of the summary, until the next setSummary. */
        @Nullable private CharSequence shownLine;
        /** The view this row was last drawn into, which the list may have handed to another row since. */
        @Nullable private WeakReference<View> drawnInto;

        Row(Context context) {
            super(context);
        }

        @Override
        public boolean actsOnTap() {
            return actsAtOnce;
        }

        @Override
        public CharSequence getSummary() {
            return shownLine != null ? shownLine : super.getSummary();
        }

        @Override
        public void setSummary(CharSequence summary) {
            if (shownLine == null) {
                super.setSummary(summary);
                return;
            }
            shownLine = null;
            CharSequence stored = super.getSummary();
            super.setSummary(summary);
            // The row shows the line, not the stored summary this may equal, so it's drawn again anyway.
            if (TextUtils.equals(stored, summary)) notifyChanged();
        }

        /**
         * Shows [line] as the summary by drawing only this row again, in the view it's on. A
         * setSummary has the list build every row on show again, which a dialog closing over the
         * page then waits for. A row that's off screen, or whose view now shows another row, takes
         * the line the usual way.
         */
        void showLine(CharSequence line) {
            View view = drawnInto == null ? null : drawnInto.get();
            ListView list = view != null && view.getParent() instanceof ListView ? (ListView) view.getParent() : null;
            int position = list == null ? AdapterView.INVALID_POSITION : list.getPositionForView(view);
            if (position == AdapterView.INVALID_POSITION || list.getItemAtPosition(position) != this) {
                setSummary(line);
                return;
            }
            shownLine = line;
            getView(view, list);
        }

        @Override
        protected void onBindView(View view) {
            super.onBindView(view);
            drawnInto = new WeakReference<>(view);
            showAllText(view);
            ScreenColors.row(view, this);
            boolean behind = explained != null && TextUtils.equals(explained, getSummary());
            if (behind) DescriptionInfo.bind(view, this, ScreenColors.DEFAULT);
            else DescriptionInfo.clear(view);
            view.setAccessibilityDelegate(!isSelectable() ? null
                    : behind ? new DescribedSemantics(this, Button.class) : new RowSemantics(this, Button.class));
        }
    }

    /**
     * The settings lock's row on the Pause page (#17). Its title and line are read from the lock
     * each time they're asked for, so the page, search and the time left always say where it
     * stands. A tap locks, starts the unlock's wait or cancels it, and a note says which.
     */
    static final class LockRow extends Row {
        LockRow(Context context) {
            super(context);
            setKey(SettingsNavigation.LOCK);
            setPersistent(false);
            // A tap does what the title says at once, so the row goes without a chevron.
            actsAtOnce = true;
            setOnPreferenceClickListener(ignored -> {
                Utils.showToastLong(SettingsLock.advance());
                // The page draws again, with the new title and line.
                notifyChanged();
                return true;
            });
        }

        @Override
        public CharSequence getTitle() {
            return SettingsLock.title(SettingsLock.state());
        }

        @Override
        public CharSequence getSummary() {
            return SettingsLock.summary(SettingsLock.state());
        }
    }

    /** A switch row, which a screen reader calls a switch and reads as on or off. */
    static final class Toggle extends SwitchPreference {
        Toggle(Context context) {
            super(context);
        }

        @Override
        protected View onCreateView(ViewGroup parent) {
            return ScreenColors.switchRow(getContext());
        }

        /**
         * A tap on the row or its switch asks here first. While the settings are locked the switch
         * stays as it is and a note says why, with two exceptions ({@link SettingsLock#exempts}).
         * A switch the person flips is no longer new, so its dot goes for good (#167).
         */
        @Override
        protected boolean callChangeListener(Object newValue) {
            if (!SettingsLock.exempts(getKey(), newValue) && SettingsLock.refuses()) return false;
            boolean flips = super.callChangeListener(newValue);
            if (flips) NewRowDots.flipped(getContext(), getKey());
            return flips;
        }

        @Override
        protected void onBindView(View view) {
            super.onBindView(view);
            View icon = view.findViewById(android.R.id.icon);
            if (icon != null && icon.getParent() instanceof View) {
                ((View) icon.getParent()).setVisibility(getIcon() == null ? View.GONE : View.VISIBLE);
            }
            showAllText(view);
            ScreenColors.row(view, this);
            boolean behind = DescriptionInfo.behindInfo(this);
            if (behind) DescriptionInfo.bind(view, this, ScreenColors.DEFAULT);
            else DescriptionInfo.clear(view);
            // With the description behind the ?, a marked switch keeps only its red line in sight.
            TelegramSees.paint(view, this, ScreenColors.DEFAULT, behind && isEnabled()
                    && !DescriptionInfo.descriptionsShown(view.getContext()));
            view.setAccessibilityDelegate(behind ? new DescribedSemantics(this) : new RowSemantics(this, Switch.class));
        }
    }

    /** A switch row's semantics with Show description, which opens the sheet the ? opens. */
    static final class DescribedSemantics extends RowSemantics {
        private final Preference row;

        DescribedSemantics(Preference row) {
            this(row, Switch.class);
        }

        DescribedSemantics(Preference row, Class<? extends View> role) {
            super(row, role);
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
        private final HushTelegramPreferenceFragment page;

        ExportRow(HushTelegramPreferenceFragment page, Context context) {
            super(context);
            this.page = page;
        }

        @Override
        protected boolean canStartExport() {
            Activity activity = page.getActivity();
            return page.getView() != null && activity != null && !activity.isFinishing() && !activity.isDestroyed();
        }

        /** The three choices as cards, each saying what it does under its name. */
        @Override
        protected ListAdapter choices(Context dialogContext) {
            ScreenColors colors = ScreenColors.DEFAULT;
            return new ChoiceCards(colors,
                    new CharSequence[]{L10n.t(getContext(), "Copy quick report"),
                            L10n.t(getContext(), "Save full report"), L10n.t(getContext(), "Preview the report")},
                    new CharSequence[]{L10n.t(getContext(), "Copy a short report to the clipboard."),
                            L10n.t(getContext(), "Save the full report to a file. The saved location is shown afterward."),
                            L10n.t(getContext(), "See the report first and leave out any part you'd rather not share, "
                                    + "then copy or save it.")});
        }

        /**
         * The screen's colours, before the dialog is shown so its first layout measures them. The
         * cards bring their own spacing and press ripple, so the list draws no divider and, under
         * a finger, no highlight of its own over them. A keyboard's place shows as a ring. The
         * preview's text and boxes take the screen's colours too.
         */
        @Override
        protected void onDialogCreated(AlertDialog dialog) {
            page.own(dialog);
            ListView list = dialog.getListView();
            if (list != null) {
                list.setDivider(null);
                list.setSelector(ChoiceCards.Card.focusRing(dialog.getContext(), ScreenColors.DEFAULT));
                list.setDrawSelectorOnTop(true);
            }
            ScreenColors.dialog(dialog);
            View preview = dialog.getWindow() == null ? null
                    : dialog.getWindow().getDecorView().findViewWithTag(ExportDiagnosticReportPreference.PREVIEW_TAG);
            if (preview instanceof ViewGroup) paintPreview((ViewGroup) preview, ScreenColors.DEFAULT);
        }

        private static void paintPreview(ViewGroup preview, ScreenColors colors) {
            for (int i = 0; i < preview.getChildCount(); i++) {
                View child = preview.getChildAt(i);
                if (child instanceof android.widget.CheckBox) {
                    ((android.widget.CheckBox) child).setTextColor(colors.title);
                    ((android.widget.CheckBox) child).setButtonTintList(android.content.res.ColorStateList.valueOf(colors.accent));
                } else if (child instanceof TextView) {
                    ((TextView) child).setTextColor(colors.summary);
                }
            }
        }

        @Override
        protected void onBindView(View view) {
            super.onBindView(view);
            showAllText(view);
            ScreenColors.row(view, this);
            view.setAccessibilityDelegate(new RowSemantics(this, Button.class));
            // While a report is built a screen reader hears the row as unavailable, and this says
            // why. Older versions read the summary, which shows the same line.
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
                view.setStateDescription(isBusy() ? getSummary() : null);
            }
        }
    }

    static final class ClearRow extends ClearLogBufferPreference {
        private final HushTelegramPreferenceFragment page;

        ClearRow(HushTelegramPreferenceFragment page, Context context) {
            super(context);
            this.page = page;
        }

        @Override
        protected boolean isOwned() {
            Activity activity = page.getActivity();
            return page.getView() != null && activity != null && !activity.isFinishing() && !activity.isDestroyed();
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
        BackupRow(HushTelegramPreferenceFragment page, Context context, int action, String title, String summary) {
            super(page, context, action, title, summary);
        }

        /**
         * What Export or Import does goes behind the row's "?" while it's the whole line, so the
         * main page's bottom rows are their names alone (the 2026-12-28 review). A run's result put
         * above it shows the line again.
         */
        @Override
        protected void onBindView(View view) {
            super.onBindView(view);
            showAllText(view);
            ScreenColors.row(view, this);
            boolean behind = isEnabled() && TextUtils.equals(restingSummary(), getSummary());
            if (behind) DescriptionInfo.bind(view, this, ScreenColors.DEFAULT);
            else DescriptionInfo.clear(view);
            view.setAccessibilityDelegate(behind ? new DescribedSemantics(this, Button.class)
                    : new RowSemantics(this, Button.class));
        }
    }

    /**
     * What a screen reader hears about a row a tap acts on. The list itself gives such a row its
     * place and a click action and no role, and the switch drawn in a switch row can't take
     * focus, so on its own a switch row said neither that it was a switch nor whether it was on.
     * A double tap goes through the list, the way a tap does, so the preference's own click runs.
     * A dialog's choice card has no preference behind it, and is always there to tap.
     */
    static class RowSemantics extends View.AccessibilityDelegate {
        @Nullable private final Preference preference;
        private final Class<? extends View> role;

        RowSemantics(@Nullable Preference preference, Class<? extends View> role) {
            this.preference = preference;
            this.role = role;
        }

        private boolean tappable() {
            return preference == null || preference.isEnabled();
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
            if (tappable() && !info.getActionList().contains(AccessibilityNodeInfo.AccessibilityAction.ACTION_CLICK)) {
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
            if (action == AccessibilityNodeInfo.ACTION_CLICK && list != null && tappable()) {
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
        return L10n.t(context, "HushTelegram settings couldn't open");
    }
}
