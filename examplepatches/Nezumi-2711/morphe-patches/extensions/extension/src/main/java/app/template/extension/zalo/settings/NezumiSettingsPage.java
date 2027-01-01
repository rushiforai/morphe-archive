package app.template.extension.zalo.settings;

import android.app.Activity;
import android.app.Dialog;
import android.app.Notification;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.text.InputType;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import app.template.extension.zalo.appearance.AccentColor;
import app.template.extension.zalo.appearance.AccentColorPage;
import app.template.extension.zalo.appearance.AppIconPage;
import app.template.extension.zalo.appearance.CustomFont;
import app.template.extension.zalo.buglog.BugLogExport;
import app.template.extension.zalo.autoreply.AutoReply;
import app.template.extension.zalo.autoreply.AutoReplyPage;
import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.call.CallRecorder;
import app.template.extension.zalo.call.RecordingFolder;
import app.template.extension.zalo.chat.ChatOptions;
import app.template.extension.zalo.chat.DefaultReaction;
import app.template.extension.zalo.chat.MessageInputLines;
import app.template.extension.zalo.chat.MuteMentionAll;
import app.template.extension.zalo.chat.NotificationKeywordFilter;
import app.template.extension.zalo.chat.ReactionGridDialog;
import app.template.extension.zalo.chat.NotificationKeywords;
import app.template.extension.zalo.chat.OnlineStatus;
import app.template.extension.zalo.messages.MessagesTab;
import app.template.extension.zalo.messages.OfficialAccounts;
import app.template.extension.zalo.metab.MeTab;
import app.template.extension.zalo.navigation.NavigationTabs;
import app.template.extension.zalo.navigation.NavigationTabsPage;
import app.template.extension.zalo.navigation.TabDots;
import app.template.extension.zalo.navigation.LiquidGlassDialog;
import app.template.extension.zalo.labels.LabelTabs;
import app.template.extension.zalo.labels.LabelsPage;
import app.template.extension.zalo.labels.LegacyFolders;
import app.template.extension.zalo.navigation.LiquidGlassNav;
import app.template.extension.zalo.schedule.ScheduleMessages;
import app.template.extension.zalo.schedule.SchedulePage;
import app.template.extension.zalo.shared.Browser;
import app.template.extension.zalo.shared.ZaloEnv;
import app.template.extension.zalo.sound.CustomSounds;
import app.template.extension.zalo.translate.TranslateSettings;
import app.template.extension.zalo.ui.ZaloForm;
import app.template.extension.zalo.ui.ZaloUi;
import app.template.extension.zalo.update.UpdateChecker;
import app.template.extension.zalo.update.WhatsNewPrompt;
import app.template.extension.zalo.lock.LockChoiceDialog;
import app.template.extension.zalo.lock.LockedChatsSettings;
import app.template.extension.zalo.vault.ZVaultSettings;

/** The Nezumi's Settings entry row and the full-screen settings page it opens. */
public final class NezumiSettingsPage {
    private NezumiSettingsPage() { }

    static final long FEATURE_REACTION = 1L;

    static final long FEATURE_TYPING = 1L << 1;

    static final long FEATURE_READ_RECEIPTS = 1L << 2;

    static final long FEATURE_DELIVERY_RECEIPTS = 1L << 3;

    static final long FEATURE_MEDIA_BOX = 1L << 4;

    static final long FEATURE_BUSINESS_BOX = 1L << 10;

    static final long FEATURE_OA_MESSAGES = 1L << 12;

    static final long FEATURE_MESSAGE_ADS = 1L << 13;

    static final long FEATURE_FEED_ADS = 1L << 11;

    static final long FEATURE_RECALLED_MESSAGES = 1L << 8;

    static final long FEATURE_ONLINE_STATUS = 1L << 5;

    static final long FEATURE_CUSTOM_FONT = 1L << 6;

    static final long FEATURE_NAVIGATION_TABS = 1L << 7;

    static final long FEATURE_CUSTOM_SOUNDS = 1L << 9;

    static final long FEATURE_CALL_RECORDING = 1L << 14;

    static final long FEATURE_CONVERSATION_PROTECTION = 1L << 15;

    static final long FEATURE_BUG_LOG = 1L << 16;

    static final long FEATURE_CALL_BACKGROUND = 1L << 17;

    static final long FEATURE_RICH_TEXT = 1L << 18;

    static final long FEATURE_MUTE_MENTION_ALL = 1L << 19;

    static final long FEATURE_APP_ICON = 1L << 20;

    static final long FEATURE_LIQUID_GLASS_NAV = 1L << 21;

    static final long FEATURE_VIDEO_ADS = 1L << 22;

    static final long FEATURE_ZVAULT = 1L << 23;

    static final long FEATURE_ACCENT_COLOR = 1L << 24;

    static final long FEATURE_MESSAGE_INPUT_LINES = 1L << 25;

    static final long FEATURE_BACKUP_FREQUENCY = 1L << 26;

    static final long FEATURE_NOTIFICATION_KEYWORD_FILTER = 1L << 27;

    static final long FEATURE_LOCKED_CHATS = 1L << 28;

    static final long FEATURE_CONVERSATION_LABELS = 1L << 29;

    static final long FEATURE_AUTO_SKIN_FILTER = 1L << 30;
    static final long FEATURE_CAMERA_CAPTURE = 1L << 32;
    static final long FEATURE_FEED_ZALO_VIDEO = 1L << 33;
    static final long FEATURE_SEND_LONG_TEXT_AS_FILE = 1L << 34;
    static final long FEATURE_CONFIRM_BEFORE_CALLING = 1L << 35;
    static final long FEATURE_GROUP_NOTIFICATIONS = 1L << 36;
    static final long FEATURE_COLLAPSE_CHAT_HEADER = 1L << 37;
    static final long FEATURE_ME_TAB = 1L << 38;
    static final long FEATURE_AUTO_REPLIES = 1L << 39;
    static final long FEATURE_UPDATE_PROMPTS = 1L << 40;
    static final long FEATURE_ANONYMOUS_STORIES = 1L << 41;
    static final long FEATURE_HIGH_QUALITY_VOICE = 1L << 42;
    static final long FEATURE_PHOTO_METADATA = 1L << 43;
    static final long FEATURE_VIDEO_QUALITY = 1L << 44;
    static final long FEATURE_TELEMETRY = 1L << 45;
    static final long FEATURE_TRANSLATE = 1L << 46;
    static final long FEATURE_SCHEDULE = 1L << 47;
    static final long FEATURE_RETRY_EXPIRED_MEDIA = 1L << 48;
    static final long FEATURE_TAB_DOTS = 1L << 49;
    static final long FEATURE_RATING_PROMPTS = 1L << 50;
    static final long FEATURE_SEARCH_PROMOTIONS = 1L << 51;
    static final long FEATURE_FRIEND_SUGGESTIONS = 1L << 52;
    static final long FEATURE_CHAT_TIPS = 1L << 53;
    static final long FEATURE_KEYBOARD_ON_SCROLL = 1L << 54;
    static final long FEATURE_BACKGROUND_TRACKERS = 1L << 55;
    static final long FEATURE_COMPACT_MINI_CHAT = 1L << 56;
    static final long FEATURE_CALL_LIVE_UPDATES = 1L << 57;
    static final long FEATURE_COLLAPSE_COMPOSER = 1L << 58;
    /** Modern UI (the last bit of an int; the feature mask is a long). */
    static final long FEATURE_MODERN_UI = 1L << 31;
    /** Everything shown on the Appearance page. */
    static final long FEATURES_APPEARANCE = FEATURE_NAVIGATION_TABS | FEATURE_LIQUID_GLASS_NAV
        | FEATURE_MODERN_UI | FEATURE_CUSTOM_FONT | FEATURE_APP_ICON | FEATURE_ACCENT_COLOR | FEATURE_TAB_DOTS;

    static void attach(View root, View anchor, long feature) {
        if (root == null || anchor == null || !(anchor.getParent() instanceof ViewGroup)) return;
        ViewGroup parent = (ViewGroup) anchor.getParent();
        for (int index = 0; index < parent.getChildCount(); index++) {
            Object tag = parent.getChildAt(index).getTag();
            if (tag instanceof EntryState) {
                ((EntryState) tag).features |= feature;
                return;
            }
        }
        Context context = anchor.getContext();
        boolean darkMode = ZaloUi.isDarkMode(context, anchor);
        int titleId = context.getResources().getIdentifier("list_title", "id", context.getPackageName());
        View title = titleId == 0 ? null : anchor.findViewById(titleId);
        TextView nativeTitle = title instanceof TextView ? (TextView) title : null;
        View entry = ZaloUi.row(context, SettingsLabel.current(context), ZaloUi.icon(context, "gear", darkMode), true, darkMode, nativeTitle, 49);
        Drawable background = anchor.getBackground();
        if (background != null && background.getConstantState() != null) {
            entry.setBackground(background.getConstantState().newDrawable(context.getResources()).mutate());
        }
        EntryState state = new EntryState(feature, ZaloUi.rowTitle(entry));
        entry.setTag(state);
        entry.setOnClickListener(view -> show(context, darkMode, state, null));
        parent.addView(entry, parent.indexOfChild(anchor) + 1);
        int dividerId = context.getResources().getIdentifier("list_divider", "id", context.getPackageName());
        View divider = dividerId == 0 ? null : anchor.findViewById(dividerId);
        if (divider != null) divider.post(() -> divider.setVisibility(View.VISIBLE));
    }

    private static final class EntryState {
        private long features;
        /** Title of the entry row in Zalo's settings screen, renamed live from the page. */
        private final TextView title;

        private EntryState(long features, TextView title) {
            this.features = features;
            this.title = title;
        }
    }

    /**
     * Opens Nezumi's Settings from a Settings-search result, without the entry row: the page of the
     * features this APK was patched with, then the group page of {@code key} on top of it, scrolled to
     * the row with the row flashed. Unknown keys just open the page.
     */
    public static void open(Context context, String key) {
        boolean darkMode = ZaloUi.isDarkMode(context);
        SearchIndex.Entry focus = SearchIndex.of(key);
        show(context, darkMode, new EntryState(SearchIndex.appliedMask(), null), focus);
    }

    private static void show(Context context, boolean darkMode, EntryState state, SearchIndex.Entry focus) {
        boolean vietnamese = ZaloEnv.isVietnamese(Patch.CORE, context);
        long features = state.features;
        if ((features & FEATURE_CUSTOM_FONT) != 0) CustomFont.trackForRestart(context);
        if ((features & FEATURE_ACCENT_COLOR) != 0) AccentColor.trackForRestart(context);
        Map<String, Object> restartSnapshot = RestartPrompt.snapshot();
        Dialog page = ZaloUi.page(context, SettingsLabel.current(context), darkMode);
        boolean[] navigationTabsChanged = { false };
        boolean[] liquidGlassChanged = { false };
        page.setOnDismissListener(dialog -> {
            Runnable rebuildTabs = () -> {
                // One rebuild covers both: the tabs path rebuilds the tab list and relaunches the screen.
                if (navigationTabsChanged[0]) NavigationTabs.applyAfterChange(context);
                else if (liquidGlassChanged[0]) LiquidGlassNav.recreateAfterChange(context);
            };
            if (RestartPrompt.changedSince(restartSnapshot)) RestartPrompt.ask(context, darkMode, rebuildTabs);
            else rebuildTabs.run();
        });
        LinearLayout list = page.findViewById(android.R.id.content).findViewWithTag("nezumi-list");
        if (RestartPrompt.anyPending()) {
            list.addView(ZaloUi.banner(context,
                vietnamese ? "Một số thay đổi cần khởi động lại Zalo để áp dụng." : "Some changes need a Zalo restart to apply.",
                vietnamese ? "Khởi động lại" : "Restart", darkMode, () -> RestartPrompt.restart(context)));
        }
        addAboutRow(list, context, darkMode, vietnamese);
        GroupOpener openGroup = (group, focusKey) -> showGroup(group, page, state, context, darkMode, vietnamese,
            navigationTabsChanged, liquidGlassChanged, focusKey);
        for (SearchIndex.Location[] cluster : CLUSTERS) {
            boolean first = true;
            for (SearchIndex.Location group : cluster) {
                if (!SearchIndex.hasRows(group, features)) continue;
                if (group == SearchIndex.Location.DEBUGGING && !NezumiLog.isAvailable()) continue;
                if (first) addSpacer(list, context, darkMode);
                first = false;
                // The Appearance button is also a search result of its own.
                View button = group == SearchIndex.Location.APPEARANCE
                    ? SearchIndex.row(context, SearchIndex.of("appearance"), true, darkMode)
                    : ZaloUi.row(context, group.title(vietnamese), ZaloUi.icon(context, group.icon, darkMode), true, darkMode, null);
                button.setOnClickListener(view -> openGroup.open(group, null));
                list.addView(button);
            }
        }
        ZaloUi.trimGroupDividers(list);
        page.show();
        page.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        if (focus == null || focus.location() == SearchIndex.Location.PAGE) return;
        if (focus.location() == SearchIndex.Location.MAIN) SearchReveal.reveal(page, focus.key());
        else openGroup.open(focus.location(), focus.key());
    }

    /** The group buttons of the main page, in order; a gap separates the clusters. */
    static final SearchIndex.Location[][] CLUSTERS = {
        { SearchIndex.Location.GENERAL, SearchIndex.Location.APPEARANCE, SearchIndex.Location.PRIVACY },
        { SearchIndex.Location.CHAT, SearchIndex.Location.MESSAGES, SearchIndex.Location.CALLS,
            SearchIndex.Location.SOUNDS, SearchIndex.Location.CAMERA },
        { SearchIndex.Location.FEED, SearchIndex.Location.ME_TAB },
        { SearchIndex.Location.CHAT_BACKUP, SearchIndex.Location.SETTINGS_BACKUP },
        { SearchIndex.Location.UPDATES, SearchIndex.Location.DEBUGGING }
    };

    private static void addSpacer(LinearLayout list, Context context, boolean darkMode) {
        View spacer = new View(context);
        spacer.setBackgroundColor(ZaloUi.section(context, darkMode));
        list.addView(spacer, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ZaloUi.px(context, 8)));
    }

    /** Opens the sub-page of a group on top of the main page, optionally revealing a row. */
    private interface GroupOpener {
        void open(SearchIndex.Location group, String focusKey);
    }

    /**
     * The sub-page of {@code group}, on top of {@code main}. Changes that need the main screen rebuilt are
     * recorded in the caller's flags and applied when Nezumi's Settings closes.
     */
    private static void showGroup(SearchIndex.Location group, Dialog main, EntryState state, Context context,
            boolean darkMode, boolean vietnamese, boolean[] navigationTabsChanged, boolean[] liquidGlassChanged,
            String focusKey) {
        long features = state.features;
        SharedPreferences prefs = NezumiPrefs.of(context);
        Dialog page = ZaloUi.page(context, group.title(vietnamese), darkMode);
        LinearLayout list = page.findViewById(android.R.id.content).findViewWithTag("nezumi-list");
        try {
            switch (group) {
                case GENERAL: addGeneralRows(list, main, state, context, darkMode, vietnamese); break;
                case APPEARANCE: addAppearanceRows(list, context, darkMode, vietnamese, features, prefs,
                    navigationTabsChanged, liquidGlassChanged); break;
                case PRIVACY: addPrivacyRows(list, context, darkMode, vietnamese, features, prefs); break;
                case CHAT: addChatRows(list, context, darkMode, vietnamese, features, prefs); break;
                case MESSAGES: addMessagesRows(list, context, darkMode, vietnamese, features, prefs, liquidGlassChanged); break;
                case CALLS: addCallRows(list, context, darkMode, vietnamese, features, prefs); break;
                case SOUNDS:
                    addSoundRows(list, context, CustomSounds.NOTIFICATION,
                        SearchIndex.of("sound_notification"), darkMode, vietnamese);
                    addSoundRows(list, context, CustomSounds.RINGTONE,
                        SearchIndex.of("sound_ringtone"), darkMode, vietnamese);
                    break;
                case CAMERA: addCameraRows(list, context, darkMode, vietnamese, prefs); break;
                case FEED: addFeedRows(list, context, darkMode, vietnamese, features, prefs); break;
                case ME_TAB: addMeTabRows(list, context, darkMode, vietnamese, prefs); break;
                case CHAT_BACKUP: addChatBackupRows(list, context, darkMode, vietnamese, features); break;
                case SETTINGS_BACKUP: SettingsBackupUi.addRows(list, context, darkMode, vietnamese); break;
                case UPDATES: addUpdateRows(list, context, darkMode, vietnamese, features); break;
                case DEBUGGING: addBugLogRows(list, context, darkMode, vietnamese); break;
                default: break;
            }
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.e(Patch.CORE, "NezumiSettingsPage", group + " page failed", failure);
        }
        ZaloUi.trimGroupDividers(list);
        page.show();
        page.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        if (focusKey != null) SearchReveal.reveal(page, focusKey);
    }

    /**
     * A headed section of a group page: the heading, then what {@code rows} adds to {@code list}. The
     * heading sits in its own box so it can be hidden like a row; the box is returned, or removed again
     * (null) when no row shows, e.g. because the patch is not applied.
     */
    private static View section(LinearLayout list, Context context, String title, boolean darkMode, Runnable rows) {
        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);
        ZaloUi.addGroup(box, context, title, darkMode);
        list.addView(box, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        int start = list.getChildCount();
        try {
            rows.run();
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.e(Patch.CORE, "NezumiSettingsPage", title + " section failed", failure);
        }
        for (int index = start; index < list.getChildCount(); index++) {
            if (list.getChildAt(index).getVisibility() != View.GONE) return box;
        }
        list.removeView(box);
        return null;
    }

    private static void addPrivacyRows(LinearLayout list, Context context, boolean darkMode, boolean vietnamese,
            long features, SharedPreferences prefs) {
        section(list, context, vietnamese ? "Trạng thái của bạn" : "Your status", darkMode,
            () -> addStatusRows(list, context, darkMode, vietnamese, features, prefs));
        section(list, context, vietnamese ? "Dữ liệu & theo dõi" : "Data & tracking", darkMode,
            () -> addTrackingRows(list, context, darkMode, vietnamese, features, prefs));
        // Last: it brings its own heading.
        if ((features & FEATURE_LOCKED_CHATS) != 0) LockedChatsSettings.addRows(list, context, darkMode, vietnamese);
    }

    /** What others see of this account. */
    private static void addStatusRows(LinearLayout list, Context context, boolean darkMode, boolean vietnamese,
            long features, SharedPreferences prefs) {
        if ((features & FEATURE_ONLINE_STATUS) != 0) {
            View onlineItem = SearchIndex.toggleRow(list, context, SearchIndex.of("online_status"),
                prefs.getBoolean(NezumiPrefs.HIDE_ONLINE_STATUS, false), darkMode, (button, checked) -> {
                if (prefs.getBoolean(NezumiPrefs.HIDE_ONLINE_STATUS, false) == checked) return;
                boolean originalSharing = OnlineStatus.originalOnlineSharing();
                boolean hasSavedSharing = prefs.contains(NezumiPrefs.SAVED_ONLINE_SHARING);
                boolean savedSharing = hasSavedSharing ? prefs.getBoolean(NezumiPrefs.SAVED_ONLINE_SHARING, true) : originalSharing;
                prefs.edit().putBoolean(NezumiPrefs.HIDE_ONLINE_STATUS, checked).apply();
                try {
                    if (checked) {
                        if (!hasSavedSharing) {
                            prefs.edit().putBoolean(NezumiPrefs.SAVED_ONLINE_SHARING, originalSharing).apply();
                        }
                        OnlineStatus.applyOriginalOnlineSharing(false);
                    } else {
                        OnlineStatus.applyOriginalOnlineSharing(savedSharing);
                        prefs.edit().remove(NezumiPrefs.SAVED_ONLINE_SHARING).apply();
                    }
                    OnlineStatus.publishOnlineState(103);
                } catch (LinkageError | RuntimeException failure) {
                    NezumiLog.e(Patch.VIEW_ONLINE_STATUS_PRIVATELY, "NezumiSettingsPage", "online status toggle failed, reverted", failure);
                    OnlineStatus.applyOriginalOnlineSharing(originalSharing);
                    prefs.edit().putBoolean(NezumiPrefs.HIDE_ONLINE_STATUS, !checked).apply();
                    button.setChecked(!checked);
                    Toast.makeText(context, vietnamese ? "Không thể cập nhật trạng thái kết nối" :
                        "Unable to update connection status", Toast.LENGTH_SHORT).show();
                }
            });
            onlineItem.setVisibility(OnlineStatus.isOnlinePatchAvailable() ? View.VISIBLE : View.GONE);
        }
        if ((features & FEATURE_TYPING) != 0) {
            SearchIndex.toggleRow(list, context, SearchIndex.of("typing"), prefs.getBoolean(NezumiPrefs.HIDE_TYPING, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(NezumiPrefs.HIDE_TYPING, checked).apply());
        }
        if ((features & FEATURE_READ_RECEIPTS) != 0) {
            LinearLayout readGroup = ZaloUi.linkedRows(list, context, darkMode);
            View[] markAsReadItem = { null };
            SearchIndex.toggleRow(readGroup, context, SearchIndex.of("read_receipts"), prefs.getBoolean(NezumiPrefs.HIDE_READ_RECEIPTS, false), darkMode,
                (button, checked) -> {
                prefs.edit().putBoolean(NezumiPrefs.HIDE_READ_RECEIPTS, checked).apply();
                if (markAsReadItem[0] != null) ZaloUi.setChildRowVisible(list, markAsReadItem[0], checked, true);
            });
            markAsReadItem[0] = SearchIndex.toggleRow(readGroup, context, SearchIndex.of("mark_as_read"),
                prefs.getBoolean(NezumiPrefs.SHOW_MARK_AS_READ_BUTTON, true), darkMode,
                (button, checked) -> prefs.edit().putBoolean(NezumiPrefs.SHOW_MARK_AS_READ_BUTTON, checked).apply());
            markAsReadItem[0].setVisibility(prefs.getBoolean(NezumiPrefs.HIDE_READ_RECEIPTS, false) ? View.VISIBLE : View.GONE);
        }
        if ((features & FEATURE_DELIVERY_RECEIPTS) != 0) {
            SearchIndex.toggleRow(list, context, SearchIndex.of("delivery_receipts"), prefs.getBoolean(NezumiPrefs.HIDE_DELIVERY_RECEIPTS, false),
                darkMode, (button, checked) -> prefs.edit().putBoolean(NezumiPrefs.HIDE_DELIVERY_RECEIPTS, checked).apply());
        }
        if ((features & FEATURE_ANONYMOUS_STORIES) != 0) {
            SearchIndex.Entry storiesEntry = SearchIndex.of("view_stories_anonymously");
            View storiesRow = SearchIndex.toggleRow(list, context, storiesEntry,
                prefs.getBoolean(NezumiPrefs.VIEW_STORIES_ANONYMOUSLY, true), darkMode,
                (button, checked) -> prefs.edit().putBoolean(NezumiPrefs.VIEW_STORIES_ANONYMOUSLY, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(storiesRow), storiesEntry.title(vietnamese), vietnamese
                ? "Người đăng không thấy bạn đã xem. Thả cảm xúc hoặc trả lời vẫn làm lộ bạn"
                : "The poster does not see that you viewed. Reacting or replying still reveals you", darkMode);
        }
    }

    private static void addTrackingRows(LinearLayout list, Context context, boolean darkMode, boolean vietnamese,
            long features, SharedPreferences prefs) {
        if ((features & FEATURE_PHOTO_METADATA) != 0) {
            SearchIndex.Entry photoEntry = SearchIndex.of("remove_photo_metadata");
            View photoRow = SearchIndex.toggleRow(list, context, photoEntry,
                prefs.getBoolean(NezumiPrefs.REMOVE_PHOTO_METADATA, true), darkMode,
                (button, checked) -> prefs.edit().putBoolean(NezumiPrefs.REMOVE_PHOTO_METADATA, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(photoRow), photoEntry.title(vietnamese), vietnamese
                ? "Xóa vị trí, thiết bị, thời gian chụp và video của ảnh động. Trừ ảnh gửi dạng tệp"
                : "Removes location, device, capture time and motion photo video. Not for photos sent as files", darkMode);
        }
        if ((features & FEATURE_TELEMETRY) != 0) {
            SearchIndex.Entry telemetryEntry = SearchIndex.of("block_telemetry");
            View telemetryRow = SearchIndex.toggleRow(list, context, telemetryEntry,
                prefs.getBoolean(NezumiPrefs.BLOCK_TELEMETRY, true), darkMode, (button, checked) -> {
                prefs.edit().putBoolean(NezumiPrefs.BLOCK_TELEMETRY, checked).apply();
                RestartPrompt.changed(NezumiPrefs.BLOCK_TELEMETRY, checked);
            });
            ZaloUi.setRowNote(ZaloUi.rowTitle(telemetryRow), telemetryEntry.title(vietnamese), vietnamese
                ? "Không gửi nhật ký sử dụng và báo cáo lỗi cho Zalo. Cần khởi động lại để áp dụng"
                : "Don't send usage tracking and crash reports to Zalo. Restart required to apply", darkMode);
            SearchIndex.Entry endpointsEntry = SearchIndex.of("block_ad_log_endpoints");
            View endpointsRow = SearchIndex.toggleRow(list, context, endpointsEntry,
                prefs.getBoolean(NezumiPrefs.BLOCK_AD_LOG_ENDPOINTS, false), darkMode, (button, checked) -> {
                prefs.edit().putBoolean(NezumiPrefs.BLOCK_AD_LOG_ENDPOINTS, checked).apply();
                RestartPrompt.changed(NezumiPrefs.BLOCK_AD_LOG_ENDPOINTS, checked);
            });
            ZaloUi.setRowNote(ZaloUi.rowTitle(endpointsRow), endpointsEntry.title(vietnamese), vietnamese
                ? "Thử nghiệm, có thể làm hỏng mini app cần xem quảng cáo. Cần khởi động lại để áp dụng"
                : "Experimental, may break mini apps that require watching ads. Restart required to apply", darkMode);
        }
        if ((features & FEATURE_BACKGROUND_TRACKERS) != 0) {
            SearchIndex.Entry trackersEntry = SearchIndex.of("block_background_trackers");
            View trackersRow = SearchIndex.toggleRow(list, context, trackersEntry,
                prefs.getBoolean(NezumiPrefs.BLOCK_BACKGROUND_TRACKERS, false), darkMode, (button, checked) -> {
                prefs.edit().putBoolean(NezumiPrefs.BLOCK_BACKGROUND_TRACKERS, checked).apply();
                RestartPrompt.changed(NezumiPrefs.BLOCK_BACKGROUND_TRACKERS, checked);
            });
            ZaloUi.setRowNote(ZaloUi.rowTitle(trackersRow), trackersEntry.title(vietnamese), vietnamese
                ? "Vị trí, CPU, bộ nhớ, cuộc gọi điện thoại, sao lưu. Cần khởi động lại để áp dụng"
                : "Location, CPU, memory, phone calls, backups. Restart required to apply", darkMode);
        }
    }

    private static void addChatRows(LinearLayout list, Context context, boolean darkMode, boolean vietnamese,
            long features, SharedPreferences prefs) {
        section(list, context, vietnamese ? "Tin nhắn" : "Messages", darkMode,
            () -> addChatMessageRows(list, context, darkMode, vietnamese, features, prefs));
        section(list, context, vietnamese ? "Soạn tin" : "Composing", darkMode,
            () -> addComposingRows(list, context, darkMode, vietnamese, features, prefs));
        section(list, context, vietnamese ? "Gửi tin" : "Sending", darkMode,
            () -> addSendingRows(list, context, darkMode, vietnamese, features, prefs));
        section(list, context, vietnamese ? "Ảnh, video & thoại" : "Photos, videos & voice", darkMode,
            () -> addChatMediaRows(list, context, darkMode, vietnamese, features, prefs));
        section(list, context, vietnamese ? "Màn hình chat" : "Chat screen", darkMode,
            () -> addChatScreenRows(list, context, darkMode, vietnamese, features, prefs));
    }

    private static void addChatMessageRows(LinearLayout list, Context context, boolean darkMode, boolean vietnamese,
            long features, SharedPreferences prefs) {
        if ((features & FEATURE_REACTION) != 0) {
            SearchIndex.toggleRow(list, context, SearchIndex.of("reaction"), prefs.getBoolean(NezumiPrefs.REACTION, true), darkMode,
                (button, checked) -> prefs.edit().putBoolean(NezumiPrefs.REACTION, checked).apply());
            addDefaultReactionRow(list, context, darkMode, vietnamese);
        }
        if ((features & FEATURE_RECALLED_MESSAGES) != 0) {
            SearchIndex.toggleRow(list, context, SearchIndex.of("recalled_messages"),
                prefs.getBoolean(NezumiPrefs.KEEP_RECALLED_MESSAGES, false), darkMode,
                (button, checked) -> {
                prefs.edit().putBoolean(NezumiPrefs.KEEP_RECALLED_MESSAGES, checked).apply();
                NezumiLog.i(Patch.KEEP_RECALLED_MESSAGES, "NezumiSettingsPage", "setting keep_recalled_messages=" + checked);
            });
        }
        if ((features & FEATURE_CONVERSATION_PROTECTION) != 0) {
            SearchIndex.toggleRow(list, context, SearchIndex.of("conversation_protection"), prefs.getBoolean(NezumiPrefs.BYPASS_CONVERSATION_PROTECTION, true), darkMode,
                (button, checked) -> prefs.edit().putBoolean(NezumiPrefs.BYPASS_CONVERSATION_PROTECTION, checked).apply());
        }
        if ((features & FEATURE_TRANSLATE) != 0) {
            try {
                addTranslateRows(list, context, prefs, darkMode, vietnamese);
            } catch (RuntimeException | LinkageError failure) {
                NezumiLog.e(Patch.TRANSLATE_MESSAGES_WITH_GOOGLE, "NezumiSettingsPage", "translate rows failed", failure);
            }
        }
    }

    private static void addComposingRows(LinearLayout list, Context context, boolean darkMode, boolean vietnamese,
            long features, SharedPreferences prefs) {
        // Set by the collapse rows further down: their Aa row follows the rich text switch.
        Runnable[] richTextChanged = { null };
        if ((features & FEATURE_RICH_TEXT) != 0) {
            SearchIndex.Entry richTextEntry = SearchIndex.of("rich_text");
            String richTextLabel = richTextEntry.title(vietnamese);
            String richTextNote = vietnamese ? "Hiện nút Aa trên thanh soạn tin" : "Shows the Aa button on the message bar";
            View richText = SearchIndex.toggleRow(list, context, richTextEntry,
                prefs.getBoolean(NezumiPrefs.RICH_TEXT, true), darkMode,
                (button, checked) -> {
                    prefs.edit().putBoolean(NezumiPrefs.RICH_TEXT, checked).apply();
                    if (richTextChanged[0] != null) richTextChanged[0].run();
                });
            ZaloUi.setRowNote(ZaloUi.rowTitle(richText), richTextLabel, richTextNote, darkMode);
        }
        if ((features & FEATURE_MESSAGE_INPUT_LINES) != 0) {
            try {
                addMessageInputLinesRow(list, context, prefs, darkMode, vietnamese);
            } catch (RuntimeException | LinkageError failure) {
                NezumiLog.e(Patch.MESSAGE_INPUT_LINES, "NezumiSettingsPage", "message input lines row failed", failure);
            }
        }
        if ((features & FEATURE_COLLAPSE_COMPOSER) != 0) {
            try {
                richTextChanged[0] = addComposerCollapseRows(list, context, prefs, features, darkMode, vietnamese);
            } catch (RuntimeException | LinkageError failure) {
                NezumiLog.e(Patch.COLLAPSE_COMPOSER_BUTTONS, "NezumiSettingsPage", "collapse composer rows failed", failure);
            }
        }
    }

    private static void addSendingRows(LinearLayout list, Context context, boolean darkMode, boolean vietnamese,
            long features, SharedPreferences prefs) {
        if ((features & FEATURE_SCHEDULE) != 0) {
            try {
                addScheduleRows(list, context, prefs, darkMode, vietnamese);
            } catch (RuntimeException | LinkageError failure) {
                NezumiLog.e(Patch.SCHEDULE_MESSAGES, "NezumiSettingsPage", "schedule rows failed", failure);
            }
        }
        if ((features & FEATURE_AUTO_REPLIES) != 0) {
            try {
                addAutoReplyIntervalRow(list, context, darkMode, vietnamese);
            } catch (RuntimeException | LinkageError failure) {
                NezumiLog.e(Patch.CUSTOM_AUTO_REPLIES, "NezumiSettingsPage", "auto-reply row failed", failure);
            }
        }
        if ((features & FEATURE_SEND_LONG_TEXT_AS_FILE) != 0) {
            try {
                SearchIndex.Entry longTextEntry = SearchIndex.of("long_text_as_file");
                View longText = SearchIndex.toggleRow(list, context, longTextEntry,
                    prefs.getBoolean(NezumiPrefs.SEND_LONG_TEXT_AS_FILE, true), darkMode,
                    (button, checked) -> prefs.edit().putBoolean(NezumiPrefs.SEND_LONG_TEXT_AS_FILE, checked).apply());
                ZaloUi.setRowNote(ZaloUi.rowTitle(longText), longTextEntry.title(vietnamese), vietnamese
                    ? "Gửi tin quá dài thành tệp .txt, trừ tin trả lời và tin có @nhắc tên"
                    : "Sends over-long messages as a .txt file, except replies and @mentions",
                    darkMode);
            } catch (RuntimeException | LinkageError failure) {
                NezumiLog.e(Patch.SEND_LONG_TEXT_AS_FILE, "NezumiSettingsPage", "send long text as file row failed", failure);
            }
        }
    }

    private static void addChatMediaRows(LinearLayout list, Context context, boolean darkMode, boolean vietnamese,
            long features, SharedPreferences prefs) {
        if ((features & FEATURE_VIDEO_QUALITY) != 0) {
            SearchIndex.Entry videoEntry = SearchIndex.of("send_videos_in_high_quality");
            View videoRow = SearchIndex.toggleRow(list, context, videoEntry,
                prefs.getBoolean(NezumiPrefs.SEND_VIDEOS_IN_HIGH_QUALITY, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(NezumiPrefs.SEND_VIDEOS_IN_HIGH_QUALITY, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(videoRow), videoEntry.title(vietnamese), vietnamese
                ? "Tối đa 1080p, 60 fps. Video dài tự giảm bitrate để vừa giới hạn của Zalo"
                : "Up to 1080p, 60 fps. Long videos get a lower bitrate to fit Zalo's limit", darkMode);
        }
        if ((features & FEATURE_HIGH_QUALITY_VOICE) != 0) {
            SearchIndex.Entry voiceEntry = SearchIndex.of("high_quality_voice");
            View voiceRow = SearchIndex.toggleRow(list, context, voiceEntry,
                prefs.getBoolean(NezumiPrefs.HIGH_QUALITY_VOICE, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(NezumiPrefs.HIGH_QUALITY_VOICE, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(voiceRow), voiceEntry.title(vietnamese), vietnamese
                ? "Thu ở 44,1 kHz, 128 kbps. Tin nhắn thoại sẽ nặng hơn"
                : "Records at 44.1 kHz, 128 kbps. Voice messages take more data", darkMode);
        }
        if ((features & FEATURE_RETRY_EXPIRED_MEDIA) != 0) {
            SearchIndex.Entry expiredEntry = SearchIndex.of("retry_expired_media");
            View expiredRow = SearchIndex.toggleRow(list, context, expiredEntry,
                prefs.getBoolean(NezumiPrefs.RETRY_EXPIRED_MEDIA, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(NezumiPrefs.RETRY_EXPIRED_MEDIA, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(expiredRow), expiredEntry.title(vietnamese), vietnamese
                ? "Tải lại từ máy chủ Zalo. Tệp máy chủ đã xóa thì không cứu được"
                : "Retries from Zalo's server. Files the server deleted cannot be recovered", darkMode);
        }
    }

    private static void addChatScreenRows(LinearLayout list, Context context, boolean darkMode, boolean vietnamese,
            long features, SharedPreferences prefs) {
        if ((features & FEATURE_COLLAPSE_CHAT_HEADER) != 0) {
            try {
                addHeaderAutoCollapseRow(list, context, darkMode, vietnamese);
            } catch (RuntimeException | LinkageError failure) {
                NezumiLog.e(Patch.COLLAPSE_CHAT_HEADER_BUTTONS, "NezumiSettingsPage", "header auto-collapse row failed", failure);
            }
        }
        if ((features & FEATURE_KEYBOARD_ON_SCROLL) != 0) {
            SearchIndex.Entry keyboardEntry = SearchIndex.of("hide_keyboard_on_scroll");
            View keyboardRow = SearchIndex.toggleRow(list, context, keyboardEntry,
                prefs.getBoolean(NezumiPrefs.HIDE_KEYBOARD_ON_SCROLL, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(NezumiPrefs.HIDE_KEYBOARD_ON_SCROLL, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(keyboardRow), keyboardEntry.title(vietnamese), vietnamese
                ? "Khi kéo về tin nhắn cũ hơn"
                : "When you drag towards older messages", darkMode);
        }
        if ((features & FEATURE_COMPACT_MINI_CHAT) != 0) {
            SearchIndex.Entry miniChatEntry = SearchIndex.of("compact_mini_chat");
            View miniChatRow = SearchIndex.toggleRow(list, context, miniChatEntry,
                prefs.getBoolean(NezumiPrefs.COMPACT_MINI_CHAT, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(NezumiPrefs.COMPACT_MINI_CHAT, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(miniChatRow), miniChatEntry.title(vietnamese), vietnamese
                ? "Cửa sổ nhỏ hơn, bo tròn góc. Chỉ khi màn hình dọc"
                : "Smaller window with rounded corners. Portrait only", darkMode);
        }
        if ((features & FEATURE_CHAT_TIPS) != 0) {
            SearchIndex.Entry hideChatTipsEntry = SearchIndex.of("hide_chat_tips");
            View hideChatTips = SearchIndex.toggleRow(list, context, hideChatTipsEntry,
                prefs.getBoolean(NezumiPrefs.HIDE_CHAT_TIPS, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(NezumiPrefs.HIDE_CHAT_TIPS, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(hideChatTips), hideChatTipsEntry.title(vietnamese), vietnamese
                ? "Ẩn tooltip quảng bá, gợi ý gửi ảnh HD và gợi ý xóa bạn"
                : "Hides promotional tooltips, the HD photo suggestion and unfriend suggestions", darkMode);
        }
    }

    private static void addFeedRows(LinearLayout list, Context context, boolean darkMode, boolean vietnamese,
            long features, SharedPreferences prefs) {
        if ((features & FEATURE_FEED_ADS) != 0) {
            SearchIndex.toggleRow(list, context, SearchIndex.of("feed_ads"), prefs.getBoolean(NezumiPrefs.HIDE_FEED_ADS, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(NezumiPrefs.HIDE_FEED_ADS, checked).apply());
        }
        if ((features & FEATURE_FEED_ZALO_VIDEO) != 0) {
            SearchIndex.toggleRow(list, context, SearchIndex.of("feed_zalo_video"), prefs.getBoolean(NezumiPrefs.HIDE_ZALO_VIDEO_IN_FEED, true), darkMode,
                (button, checked) -> prefs.edit().putBoolean(NezumiPrefs.HIDE_ZALO_VIDEO_IN_FEED, checked).apply());
        }
        if ((features & FEATURE_VIDEO_ADS) != 0) {
            SearchIndex.toggleRow(list, context, SearchIndex.of("video_ads"), prefs.getBoolean(NezumiPrefs.HIDE_ZALO_VIDEO_ADS, true), darkMode,
                (button, checked) -> prefs.edit().putBoolean(NezumiPrefs.HIDE_ZALO_VIDEO_ADS, checked).apply());
        }
    }

    private static void addMeTabRows(LinearLayout list, Context context, boolean darkMode, boolean vietnamese,
            SharedPreferences prefs) {
        SearchIndex.toggleRow(list, context, SearchIndex.of("me_tab_zbusiness"),
            prefs.getBoolean(NezumiPrefs.HIDE_ME_TAB_ZBUSINESS, true), darkMode,
            (button, checked) -> prefs.edit().putBoolean(NezumiPrefs.HIDE_ME_TAB_ZBUSINESS, checked).apply());
        SearchIndex.Entry cloudEntry = SearchIndex.of("me_tab_zcloud");
        View cloudRow = SearchIndex.toggleRow(list, context, cloudEntry,
            prefs.getBoolean(NezumiPrefs.HIDE_ME_TAB_ZCLOUD, false), darkMode, (button, checked) -> {
                prefs.edit().putBoolean(NezumiPrefs.HIDE_ME_TAB_ZCLOUD, checked).apply();
                MeTab.refreshCloudDot();
            });
        ZaloUi.setRowNote(ZaloUi.rowTitle(cloudRow), cloudEntry.title(vietnamese), vietnamese
            ? "Ẩn cả chấm đỏ và lời nhắc zCloud" : "Also hides the zCloud red dot and reminder", darkMode);
        SearchIndex.Entry styleEntry = SearchIndex.of("me_tab_zstyle");
        View styleRow = SearchIndex.toggleRow(list, context, styleEntry,
            prefs.getBoolean(NezumiPrefs.HIDE_ME_TAB_ZSTYLE, false), darkMode,
            (button, checked) -> prefs.edit().putBoolean(NezumiPrefs.HIDE_ME_TAB_ZSTYLE, checked).apply());
        ZaloUi.setRowNote(ZaloUi.rowTitle(styleRow), styleEntry.title(vietnamese), vietnamese
            ? "Ẩn cả nút zStyle và gợi ý nhạc trên trang cá nhân" : "Also hides the zStyle buttons and music suggestions on the profile page", darkMode);
    }

    private static void addMessagesRows(LinearLayout list, Context context, boolean darkMode, boolean vietnamese,
            long features, SharedPreferences prefs, boolean[] liquidGlassChanged) {
        section(list, context, vietnamese ? "Thẻ phân loại" : "Labels", darkMode,
            () -> addLabelRows(list, context, darkMode, vietnamese, features, prefs, liquidGlassChanged));
        section(list, context, vietnamese ? "Ẩn khỏi danh sách" : "Hide from the list", darkMode,
            () -> addHiddenListRows(list, context, darkMode, vietnamese, features, prefs));
        section(list, context, vietnamese ? "Thông báo" : "Notifications", darkMode,
            () -> addNotificationRows(list, context, darkMode, vietnamese, features, prefs));
    }

    private static void addLabelRows(LinearLayout list, Context context, boolean darkMode, boolean vietnamese,
            long features, SharedPreferences prefs, boolean[] liquidGlassChanged) {
        if ((features & FEATURE_CONVERSATION_LABELS) != 0) {
            try {
                SearchIndex.Entry labelsEntry = SearchIndex.of("labels_tab_bar");
                String labelsLabel = labelsEntry.title(vietnamese);
                String labelsNote = vietnamese
                    ? "Hiện Tất cả, Chưa đọc, Nhóm và các thẻ phân loại trên đầu danh sách"
                    : "Shows All, Unread, Groups and your labels above the list";
                LinearLayout labelsGroup = ZaloUi.linkedRows(list, context, darkMode);
                View[] arrangeItem = { null };
                View labels = SearchIndex.toggleRow(labelsGroup, context, labelsEntry,
                    prefs.getBoolean(NezumiPrefs.CONVERSATION_LABELS_TABS, true), darkMode, (button, checked) -> {
                    if (arrangeItem[0] != null) ZaloUi.setChildRowVisible(list, arrangeItem[0], checked, true);
                    if (prefs.getBoolean(NezumiPrefs.CONVERSATION_LABELS_TABS, true) == checked) return;
                    prefs.edit().putBoolean(NezumiPrefs.CONVERSATION_LABELS_TABS, checked).apply();
                    LabelTabs.resetChatLabels();
                    liquidGlassChanged[0] = true;
                });
                ZaloUi.setRowNote(ZaloUi.rowTitle(labels), labelsLabel, labelsNote, darkMode);
                arrangeItem[0] = LabelsPage.settingsRow(context, darkMode, vietnamese);
                labelsGroup.addView(arrangeItem[0]);
                arrangeItem[0].setVisibility(prefs.getBoolean(NezumiPrefs.CONVERSATION_LABELS_TABS, true) ? View.VISIBLE : View.GONE);
                // Hook point of the folder migration: only while old folders still wait to be moved.
                if (LegacyFolders.hasPending(context)) list.addView(LabelsPage.migrateRow(context, darkMode, vietnamese));
            } catch (RuntimeException | LinkageError failure) {
                NezumiLog.e(Patch.CONVERSATION_LABELS, "NezumiSettingsPage", "conversation labels rows failed", failure);
            }
        }
    }

    private static void addHiddenListRows(LinearLayout list, Context context, boolean darkMode, boolean vietnamese,
            long features, SharedPreferences prefs) {
        if ((features & FEATURE_MEDIA_BOX) != 0) {
            SearchIndex.toggleRow(list, context, SearchIndex.of("media_box"), prefs.getBoolean(NezumiPrefs.HIDE_MEDIA_BOX, false), darkMode,
                (button, checked) -> {
                prefs.edit().putBoolean(NezumiPrefs.HIDE_MEDIA_BOX, checked).apply();
                MessagesTab.refreshList(Patch.HIDE_MEDIA_BOX_IN_MESSAGES);
            });
        }
        if ((features & FEATURE_BUSINESS_BOX) != 0) {
            SearchIndex.toggleRow(list, context, SearchIndex.of("business_box"), prefs.getBoolean(NezumiPrefs.HIDE_BUSINESS_BOX, false),
                darkMode, (button, checked) -> {
                prefs.edit().putBoolean(NezumiPrefs.HIDE_BUSINESS_BOX, checked).apply();
                MessagesTab.refreshList(Patch.HIDE_BUSINESS_BOX_IN_MESSAGES);
            });
        }
        if ((features & FEATURE_OA_MESSAGES) != 0) {
            SearchIndex.toggleRow(list, context, SearchIndex.of("oa_hide"), prefs.getBoolean(NezumiPrefs.HIDE_OA_MESSAGES, true), darkMode,
                (button, checked) -> OfficialAccounts.setOAMessagesHidden(context, checked));
        }
        if ((features & FEATURE_MESSAGE_ADS) != 0) {
            SearchIndex.toggleRow(list, context, SearchIndex.of("message_ads"), prefs.getBoolean(NezumiPrefs.HIDE_MESSAGE_ADS, false),
                darkMode, (button, checked) -> {
                prefs.edit().putBoolean(NezumiPrefs.HIDE_MESSAGE_ADS, checked).apply();
                MessagesTab.refreshList(Patch.HIDE_ADS_IN_MESSAGES);
            });
        }
        if ((features & FEATURE_FRIEND_SUGGESTIONS) != 0) {
            SearchIndex.toggleRow(list, context, SearchIndex.of("hide_friend_suggestions"),
                prefs.getBoolean(NezumiPrefs.HIDE_FRIEND_SUGGESTIONS, false), darkMode, (button, checked) -> {
                prefs.edit().putBoolean(NezumiPrefs.HIDE_FRIEND_SUGGESTIONS, checked).apply();
                MessagesTab.refreshList(Patch.HIDE_FRIEND_SUGGESTIONS_IN_MESSAGES);
            });
        }
    }

    private static void addNotificationRows(LinearLayout list, Context context, boolean darkMode, boolean vietnamese,
            long features, SharedPreferences prefs) {
        if ((features & FEATURE_OA_MESSAGES) != 0) {
            SearchIndex.toggleRow(list, context, SearchIndex.of("oa_mute"), prefs.getBoolean(NezumiPrefs.MUTE_OA_MESSAGES, true), darkMode,
                (button, checked) -> OfficialAccounts.setOAMessagesMuted(context, checked));
        }
        if ((features & FEATURE_MUTE_MENTION_ALL) != 0) {
            SearchIndex.Entry muteAllEntry = SearchIndex.of("mute_mention_all");
            String muteAllLabel = muteAllEntry.title(vietnamese);
            String muteAllNote = vietnamese ? "Chặn cả thông báo bắt buộc. Có thể đặt riêng cho từng nhóm"
                : "Also blocks forced notifications. Can be set per group";
            View muteAll = SearchIndex.toggleRow(list, context, muteAllEntry,
                MuteMentionAll.isEnabledGlobally(context), darkMode,
                (button, checked) -> MuteMentionAll.setEnabledGlobally(context, checked));
            ZaloUi.setRowNote(ZaloUi.rowTitle(muteAll), muteAllLabel, muteAllNote, darkMode);
        }
        if ((features & FEATURE_GROUP_NOTIFICATIONS) != 0) {
            try {
                SearchIndex.Entry groupEntry = SearchIndex.of("group_notifications");
                View groupRow = SearchIndex.toggleRow(list, context, groupEntry,
                    prefs.getBoolean(NezumiPrefs.GROUP_NOTIFICATIONS_BY_CONVERSATION, true), darkMode,
                    (button, checked) -> prefs.edit().putBoolean(NezumiPrefs.GROUP_NOTIFICATIONS_BY_CONVERSATION, checked).apply());
                ZaloUi.setRowNote(ZaloUi.rowTitle(groupRow), groupEntry.title(vietnamese), vietnamese
                    ? "Mỗi cuộc trò chuyện là một thông báo riêng"
                    : "Each conversation gets its own notification", darkMode);
            } catch (RuntimeException | LinkageError failure) {
                NezumiLog.e(Patch.GROUP_NOTIFICATIONS_BY_CONVERSATION, "NezumiSettingsPage", "group notifications row failed", failure);
            }
        }
        if ((features & FEATURE_NOTIFICATION_KEYWORD_FILTER) != 0) {
            try {
                addKeywordFilterRows(list, context, darkMode, vietnamese);
            } catch (RuntimeException | LinkageError failure) {
                NezumiLog.e(Patch.NOTIFICATION_KEYWORD_FILTER, "NezumiSettingsPage", "keyword filter rows failed", failure);
            }
        }
    }

    private static void addCameraRows(LinearLayout list, Context context, boolean darkMode, boolean vietnamese,
            SharedPreferences prefs) {
        SearchIndex.Entry realPhotoEntry = SearchIndex.of("camera_real_photo");
        String realPhotoLabel = realPhotoEntry.title(vietnamese);
        String realPhotoNote = vietnamese
            ? "Lấy ảnh thật từ camera thay vì chụp lại khung xem trước (ảnh nhỏ, mờ)"
            : "Take the photo from the camera instead of grabbing the preview frame (small, blurry)";
        View realPhoto = SearchIndex.toggleRow(list, context, realPhotoEntry,
            prefs.getBoolean(NezumiPrefs.CAMERA_REAL_PHOTO, true), darkMode,
            (button, checked) -> prefs.edit().putBoolean(NezumiPrefs.CAMERA_REAL_PHOTO, checked).apply());
        ZaloUi.setRowNote(ZaloUi.rowTitle(realPhoto), realPhotoLabel, realPhotoNote, darkMode);
        SearchIndex.Entry maxQualityEntry = SearchIndex.of("camera_max_quality");
        String maxQualityLabel = maxQualityEntry.title(vietnamese);
        String maxQualityNote = vietnamese
            ? "CameraX ưu tiên chất lượng hơn tốc độ chụp"
            : "CameraX capture prioritises quality over shutter speed";
        View maxQuality = SearchIndex.toggleRow(list, context, maxQualityEntry,
            prefs.getBoolean(NezumiPrefs.CAMERA_MAX_QUALITY, true), darkMode,
            (button, checked) -> prefs.edit().putBoolean(NezumiPrefs.CAMERA_MAX_QUALITY, checked).apply());
        ZaloUi.setRowNote(ZaloUi.rowTitle(maxQuality), maxQualityLabel, maxQualityNote, darkMode);
    }

    private static void addCallRows(LinearLayout list, Context context, boolean darkMode, boolean vietnamese,
            long features, SharedPreferences prefs) {
        section(list, context, vietnamese ? "Cuộc gọi" : "Calls", darkMode,
            () -> addInCallRows(list, context, darkMode, vietnamese, features, prefs));
        if ((features & FEATURE_CALL_RECORDING) != 0) addCallRecordingRows(list, context, prefs, darkMode, vietnamese);
    }

    private static void addInCallRows(LinearLayout list, Context context, boolean darkMode, boolean vietnamese,
            long features, SharedPreferences prefs) {
        if ((features & FEATURE_CONFIRM_BEFORE_CALLING) != 0) {
            try {
                SearchIndex.Entry confirmEntry = SearchIndex.of("confirm_before_calling");
                View confirmCall = SearchIndex.toggleRow(list, context, confirmEntry,
                    prefs.getBoolean(NezumiPrefs.CONFIRM_BEFORE_CALLING, true), darkMode,
                    (button, checked) -> prefs.edit().putBoolean(NezumiPrefs.CONFIRM_BEFORE_CALLING, checked).apply());
                ZaloUi.setRowNote(ZaloUi.rowTitle(confirmCall), confirmEntry.title(vietnamese), vietnamese
                    ? "Hỏi lại trước khi bắt đầu cuộc gọi thoại, video hoặc nhóm"
                    : "Ask before starting a voice, video or group call", darkMode);
            } catch (RuntimeException | LinkageError failure) {
                NezumiLog.e(Patch.CONFIRM_BEFORE_CALLING, "NezumiSettingsPage", "confirm before calling row failed", failure);
            }
        }
        if ((features & FEATURE_CALL_LIVE_UPDATES) != 0) {
            try {
                SearchIndex.Entry liveEntry = SearchIndex.of("call_live_updates");
                View liveRow = SearchIndex.toggleRow(list, context, liveEntry,
                    prefs.getBoolean(NezumiPrefs.CALL_LIVE_UPDATES, true), darkMode,
                    (button, checked) -> prefs.edit().putBoolean(NezumiPrefs.CALL_LIVE_UPDATES, checked).apply());
                ZaloUi.setRowNote(ZaloUi.rowTitle(liveRow), liveEntry.title(vietnamese), vietnamese
                    ? "Hiện cuộc gọi trên thanh trạng thái. Cần Android 16 trở lên và bật thông báo theo thời gian thực của Zalo"
                    : "Shows calls in the status bar. Needs Android 16 or later and Zalo's live notifications turned on", darkMode);
            } catch (RuntimeException | LinkageError failure) {
                NezumiLog.e(Patch.SHOW_CALLS_IN_LIVE_UPDATES, "NezumiSettingsPage", "call live updates row failed", failure);
            }
        }
        if ((features & FEATURE_CALL_BACKGROUND) != 0) {
            SearchIndex.Entry callBackgroundEntry = SearchIndex.of("call_background");
            String callBackgroundLabel = callBackgroundEntry.title(vietnamese);
            String callBackgroundNote = vietnamese ? "Chỉ áp dụng khi dùng giao diện tối" : "Dark theme only";
            View callBackground = SearchIndex.toggleRow(list, context, callBackgroundEntry,
                prefs.getBoolean(NezumiPrefs.TRUE_BLACK_CALL_SCREEN, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(NezumiPrefs.TRUE_BLACK_CALL_SCREEN, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(callBackground), callBackgroundLabel, callBackgroundNote, darkMode);
        }
        if ((features & FEATURE_AUTO_SKIN_FILTER) != 0) {
            SearchIndex.Entry skinEntry = SearchIndex.of("auto_skin_filter");
            String skinLabel = skinEntry.title(vietnamese);
            String skinNote = vietnamese ? "Chỉ hoạt động khi Zalo hỗ trợ Mịn da trên máy" : "Only where Zalo offers skin smoothing";
            View skinFilter = SearchIndex.toggleRow(list, context, skinEntry,
                prefs.getBoolean(NezumiPrefs.AUTO_SKIN_FILTER, true), darkMode,
                (button, checked) -> prefs.edit().putBoolean(NezumiPrefs.AUTO_SKIN_FILTER, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(skinFilter), skinLabel, skinNote, darkMode);
        }
    }

    private static void addChatBackupRows(LinearLayout list, Context context, boolean darkMode, boolean vietnamese,
            long features) {
        if ((features & FEATURE_BACKUP_FREQUENCY) != 0) {
            try {
                addBackupFrequencyRow(list, context, darkMode, vietnamese);
            } catch (RuntimeException | LinkageError failure) {
                NezumiLog.e(Patch.BACKUP_FREQUENCY, "NezumiSettingsPage", "backup frequency row failed", failure);
            }
        }
        if ((features & FEATURE_ZVAULT) != 0) ZVaultSettings.addRows(list, context, darkMode, vietnamese);
    }

    /** "Customize liquid glass" child row: opens the dialog; the note shows the current style. */
    private static final String REPO_URL = "https://github.com/Nezumi-2711/morphe-patches";

    private static final String REPO_NAME = "Nezumi-2711/morphe-patches";

    /** The "Nezumi Patches" row at the top of the page: avatar, repository, bundle version; opens {@link #showInfo}. */
    private static void addAboutRow(LinearLayout list, Context context, boolean darkMode, boolean vietnamese) {
        addSpacer(list, context, darkMode);
        View row = SearchIndex.row(context, SearchIndex.of("about"), NezumiAvatar.drawable(context, 32, darkMode), true,
            darkMode, null);
        TextView title = ZaloUi.rowTitle(row);
        ZaloUi.setRowNote(title, "Nezumi Patches", REPO_NAME, ZaloUi.secondaryText(darkMode));
        if (title.getParent() instanceof LinearLayout) {
            LinearLayout content = (LinearLayout) title.getParent();
            View avatar = content.getChildAt(0);
            ViewGroup.MarginLayoutParams avatarParams = (ViewGroup.MarginLayoutParams) avatar.getLayoutParams();
            avatarParams.width = ZaloUi.px(context, 32);
            avatarParams.height = ZaloUi.px(context, 32);
            avatarParams.rightMargin = ZaloUi.px(context, 14);
            avatar.setLayoutParams(avatarParams);
            TextView version = ZaloUi.text(context, NezumiBuildInfo.version(), darkMode);
            version.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            version.setTextColor(ZaloUi.secondaryText(darkMode));
            version.setSingleLine(true);
            LinearLayout.LayoutParams versionParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            versionParams.leftMargin = ZaloUi.px(context, 8);
            versionParams.rightMargin = ZaloUi.px(context, 8);
            // Before the trailing chevron.
            content.addView(version, content.getChildCount() - 1, versionParams);
        }
        row.setOnClickListener(view -> showInfo(context, darkMode, vietnamese));
        // Hidden: replays every What's new entry, seen or not (demo and testing). On the inner content too:
        // it takes the touches and forwards only plain clicks to the row.
        View.OnLongClickListener replay = view -> {
            WhatsNewPrompt.showAll(context);
            return true;
        };
        row.setOnLongClickListener(replay);
        if (title.getParent() instanceof View) ((View) title.getParent()).setOnLongClickListener(replay);
        list.addView(row);
    }

    /**
     * General page: "Rename settings entry", then the rating and search promotion switches. The first row's note
     * shows the current name; saving a new one renames the main page's title and the entry row in Zalo's settings screen at once, no restart.
     */
    private static void addGeneralRows(LinearLayout list, Dialog page, EntryState state, Context context,
            boolean darkMode, boolean vietnamese) {
        SearchIndex.Entry entry = SearchIndex.of("rename_entry");
        String title = entry.title(vietnamese);
        View row = SearchIndex.row(context, entry, true, darkMode);
        TextView label = ZaloUi.rowTitle(row);
        View pageTitle = page.findViewById(android.R.id.content).findViewWithTag(ZaloUi.PAGE_TITLE_TAG);
        Runnable update = () -> {
            String name = SettingsLabel.current(context);
            ZaloUi.setRowNote(label, title, name, ZaloUi.secondaryText(darkMode));
            if (pageTitle instanceof TextView) ((TextView) pageTitle).setText(name);
            if (state.title != null) state.title.setText(name);
        };
        update.run();
        row.setOnClickListener(view -> SettingsLabelDialog.show(context, darkMode, vietnamese, update));
        list.addView(row);
        if ((state.features & FEATURE_RATING_PROMPTS) != 0) {
            SharedPreferences prefs = NezumiPrefs.of(context);
            SearchIndex.Entry hideRatingPromptsEntry = SearchIndex.of("hide_rating_prompts");
            View hideRatingPrompts = SearchIndex.toggleRow(list, context, hideRatingPromptsEntry,
                prefs.getBoolean(NezumiPrefs.HIDE_RATING_PROMPTS, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(NezumiPrefs.HIDE_RATING_PROMPTS, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(hideRatingPrompts), hideRatingPromptsEntry.title(vietnamese), vietnamese
                ? "Ẩn popup đánh giá ứng dụng và màn đánh giá sau cuộc gọi"
                : "Hides the app review popup and the rating screen after a call", darkMode);
        }
        if ((state.features & FEATURE_SEARCH_PROMOTIONS) != 0) {
            SharedPreferences prefs = NezumiPrefs.of(context);
            SearchIndex.Entry hideSearchPromotionsEntry = SearchIndex.of("hide_search_promotions");
            View hideSearchPromotions = SearchIndex.toggleRow(list, context, hideSearchPromotionsEntry,
                prefs.getBoolean(NezumiPrefs.HIDE_SEARCH_PROMOTIONS, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(NezumiPrefs.HIDE_SEARCH_PROMOTIONS, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(hideSearchPromotions), hideSearchPromotionsEntry.title(vietnamese), vietnamese
                ? "Ẩn quảng cáo OA, xu hướng và chặn tự thêm lối tắt. Lối tắt đã có vẫn giữ nguyên"
                : "Hides Official Account ads and trends, and stops shortcuts from being added. Existing ones stay", darkMode);
        }
    }

    /** The info dialog: avatar, patch-bundle and Zalo versions, plus GitHub and bug-report links. */
    private static void showInfo(Context context, boolean darkMode, boolean vietnamese) {
        String patchVersion = NezumiBuildInfo.version();
        String zaloVersion = zaloVersion(context);
        Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER_HORIZONTAL);
        box.setPadding(ZaloUi.px(context, 20), ZaloUi.px(context, 22), ZaloUi.px(context, 20), ZaloUi.px(context, 16));
        GradientDrawable background = new GradientDrawable();
        background.setColor(ZaloUi.dialogColor(context, darkMode));
        background.setCornerRadius(ZaloUi.px(context, 12));
        box.setBackground(background);
        View avatar = new View(context);
        avatar.setBackground(NezumiAvatar.drawable(context, 72, darkMode));
        box.addView(avatar, new LinearLayout.LayoutParams(ZaloUi.px(context, 72), ZaloUi.px(context, 72)));
        TextView heading = ZaloUi.text(context, "Nezumi Patches", darkMode);
        heading.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        heading.setTypeface(Typeface.create(heading.getTypeface(), Typeface.BOLD));
        heading.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams headingParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        headingParams.topMargin = ZaloUi.px(context, 12);
        box.addView(heading, headingParams);
        TextView repo = ZaloUi.text(context, REPO_NAME, darkMode);
        repo.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        repo.setTextColor(ZaloUi.secondaryText(darkMode));
        repo.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams repoParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        repoParams.topMargin = ZaloUi.px(context, 2);
        box.addView(repo, repoParams);
        LinearLayout panel = new LinearLayout(context);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(ZaloUi.px(context, 14), ZaloUi.px(context, 6), ZaloUi.px(context, 14), ZaloUi.px(context, 6));
        GradientDrawable panelBackground = new GradientDrawable();
        panelBackground.setColor(ZaloUi.section(context, darkMode));
        panelBackground.setCornerRadius(ZaloUi.px(context, 10));
        panel.setBackground(panelBackground);
        addInfoLine(panel, context, darkMode, vietnamese ? "Phiên bản patch" : "Patch version", patchVersion);
        addInfoLine(panel, context, darkMode, vietnamese ? "Phiên bản Zalo" : "Zalo version", zaloVersion);
        LinearLayout.LayoutParams panelParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        panelParams.topMargin = ZaloUi.px(context, 16);
        panelParams.bottomMargin = ZaloUi.px(context, 18);
        box.addView(panel, panelParams);
        LinearLayout actions = new LinearLayout(context);
        actions.setGravity(Gravity.CENTER_VERTICAL);
        TextView close = ZaloUi.button(context, vietnamese ? "Đóng" : "Close", false, darkMode);
        TextView github = ZaloUi.button(context, "GitHub", false, darkMode);
        TextView report = ZaloUi.button(context, vietnamese ? "Báo lỗi" : "Report bug", true, darkMode);
        TextView[] buttons = { close, github, report };
        for (int index = 0; index < buttons.length; index++) {
            TextView button = buttons[index];
            button.setPadding(ZaloUi.px(context, 8), button.getPaddingTop(), ZaloUi.px(context, 8), button.getPaddingBottom());
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
            if (index > 0) params.leftMargin = ZaloUi.px(context, 8);
            actions.addView(button, params);
        }
        box.addView(actions, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        close.setOnClickListener(view -> dialog.dismiss());
        github.setOnClickListener(view -> openLink(context, REPO_URL));
        report.setOnClickListener(view -> openLink(context, REPO_URL + "/issues/new?template=bug_report.yml"
            + "&patch-version=" + urlEncode(patchVersion) + "&zalo-version=" + urlEncode(zaloVersion)));
        dialog.setContentView(box);
        Window window = dialog.getWindow();
        window.setBackgroundDrawable(new ColorDrawable(0x00000000));
        dialog.show();
        int width = Math.min(context.getResources().getDisplayMetrics().widthPixels - ZaloUi.px(context, 48),
            ZaloUi.px(context, 320));
        window.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    /** One label/value line of the info dialog's panel, the value right-aligned. */
    private static void addInfoLine(LinearLayout panel, Context context, boolean darkMode, String label, String value) {
        LinearLayout line = new LinearLayout(context);
        line.setGravity(Gravity.CENTER_VERTICAL);
        line.setPadding(0, ZaloUi.px(context, 8), 0, ZaloUi.px(context, 8));
        TextView name = ZaloUi.text(context, label, darkMode);
        name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        name.setSingleLine(true);
        line.addView(name, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        TextView shown = ZaloUi.text(context, value, darkMode);
        shown.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        shown.setTextColor(ZaloUi.secondaryText(darkMode));
        shown.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams shownParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        shownParams.leftMargin = ZaloUi.px(context, 12);
        line.addView(shown, shownParams);
        panel.addView(line);
    }

    /** {@code versionName (versionCode)} of the running Zalo, or "unknown". */
    private static String zaloVersion(Context context) {
        try {
            PackageInfo info = context.getPackageManager().getPackageInfo(context.getPackageName(), 0);
            long code = Build.VERSION.SDK_INT >= 28 ? info.getLongVersionCode() : info.versionCode;
            return info.versionName + " (" + code + ")";
        } catch (Exception failure) {
            NezumiLog.swallowedOnce(Patch.CORE, "NezumiSettingsPage", "Zalo version unavailable", failure);
            return "unknown";
        }
    }

    private static String urlEncode(String value) {
        try {
            return URLEncoder.encode(value, "UTF-8");
        } catch (UnsupportedEncodingException failure) {
            return "";
        }
    }

    private static void openLink(Context context, String url) {
        Browser.open(context, url, Patch.CORE);
    }

    /**
     * Call recording sections of the "Calls" group: the record button and auto-record with its
     * voice/video/group children, then the recording format, then sending and saving. The last two
     * sections, headings included, only show while recording can happen (record button shown or
     * auto-record on); hidden rows keep their stored values.
     */
    private static void addCallRecordingRows(LinearLayout list, Context context, SharedPreferences prefs,
            boolean darkMode, boolean vietnamese) {
        List<View> options = new ArrayList<>();
        Runnable updateOptions = () -> {
            boolean recording = prefs.getBoolean(NezumiPrefs.CALL_RECORDING, true)
                || prefs.getBoolean(NezumiPrefs.CALL_RECORDING_AUTO, false);
            for (View option : options) ZaloUi.setChildRowVisible(list, option, recording, true);
        };
        section(list, context, vietnamese ? "Ghi âm cuộc gọi" : "Call recording", darkMode,
            () -> addRecordingTriggerRows(list, context, prefs, darkMode, vietnamese, updateOptions));
        View formatHeading = section(list, context, vietnamese ? "Định dạng bản ghi" : "Recording format", darkMode,
            () -> addRecordingFormatRows(list, context, prefs, darkMode, vietnamese, options));
        if (formatHeading != null) options.add(formatHeading);
        View savingHeading = section(list, context, vietnamese ? "Gửi & lưu bản ghi" : "Sending & saving recordings",
            darkMode, () -> addRecordingSavingRows(list, context, prefs, darkMode, vietnamese, options));
        if (savingHeading != null) options.add(savingHeading);

        // First render: plain visibility, the page is not attached yet so nothing animates.
        boolean recording = prefs.getBoolean(NezumiPrefs.CALL_RECORDING, true)
            || prefs.getBoolean(NezumiPrefs.CALL_RECORDING_AUTO, false);
        for (View option : options) option.setVisibility(recording ? View.VISIBLE : View.GONE);
    }

    private static void addRecordingTriggerRows(LinearLayout list, Context context, SharedPreferences prefs,
            boolean darkMode, boolean vietnamese, Runnable updateOptions) {
        SearchIndex.toggleRow(list, context, SearchIndex.of("call_record_button"),
            prefs.getBoolean(NezumiPrefs.CALL_RECORDING, true), darkMode,
            (button, checked) -> {
                prefs.edit().putBoolean(NezumiPrefs.CALL_RECORDING, checked).apply();
                updateOptions.run();
            });
        boolean autoRecord = prefs.getBoolean(NezumiPrefs.CALL_RECORDING_AUTO, false);
        LinearLayout autoGroup = ZaloUi.linkedRows(list, context, darkMode);
        View[] autoChildren = { null, null, null };
        SearchIndex.toggleRow(autoGroup, context, SearchIndex.of("call_record_auto"),
            autoRecord, darkMode, (button, checked) -> {
                prefs.edit().putBoolean(NezumiPrefs.CALL_RECORDING_AUTO, checked).apply();
                for (View child : autoChildren) {
                    if (child != null) ZaloUi.setChildRowVisible(list, child, checked, true);
                }
                updateOptions.run();
            });
        autoChildren[0] = SearchIndex.toggleRow(autoGroup, context, SearchIndex.of("call_record_auto_voice"),
            prefs.getBoolean(NezumiPrefs.CALL_RECORDING_AUTO_VOICE, true), darkMode,
            (button, checked) -> prefs.edit().putBoolean(NezumiPrefs.CALL_RECORDING_AUTO_VOICE, checked).apply());
        autoChildren[1] = SearchIndex.toggleRow(autoGroup, context, SearchIndex.of("call_record_auto_video"),
            prefs.getBoolean(NezumiPrefs.CALL_RECORDING_AUTO_VIDEO, true), darkMode,
            (button, checked) -> prefs.edit().putBoolean(NezumiPrefs.CALL_RECORDING_AUTO_VIDEO, checked).apply());
        // Group calls are recorded through WebRTC's Java audio path; off by default.
        autoChildren[2] = SearchIndex.toggleRow(autoGroup, context, SearchIndex.of("call_record_auto_group"),
            prefs.getBoolean(NezumiPrefs.CALL_RECORDING_AUTO_GROUP, false), darkMode,
            (button, checked) -> prefs.edit().putBoolean(NezumiPrefs.CALL_RECORDING_AUTO_GROUP, checked).apply());
        for (View child : autoChildren) child.setVisibility(autoRecord ? View.VISIBLE : View.GONE);
    }

    private static void addRecordingFormatRows(LinearLayout list, Context context, SharedPreferences prefs,
            boolean darkMode, boolean vietnamese, List<View> options) {
        SearchIndex.Entry audioFormatEntry = SearchIndex.of("call_audio_format");
        String audioFormatTitle = audioFormatEntry.title(vietnamese);
        View audioFormat = SearchIndex.row(context, audioFormatEntry, true, darkMode);
        TextView audioFormatLabel = ZaloUi.rowTitle(audioFormat);
        Runnable updateAudioFormat = () -> {
            boolean[] warning = { false };
            String note = AudioFormatDialog.summary(context, vietnamese, warning);
            ZaloUi.setRowNote(audioFormatLabel, audioFormatTitle, note,
                warning[0] ? CodecChoice.WARNING : ZaloUi.secondaryText(darkMode));
        };
        audioFormat.setOnClickListener(view -> AudioFormatDialog.show(context, darkMode, vietnamese, updateAudioFormat));
        list.addView(audioFormat);
        updateAudioFormat.run();
        options.add(audioFormat);

        boolean videoRecord = prefs.getBoolean(NezumiPrefs.CALL_RECORDING_VIDEO, true);
        LinearLayout videoGroup = ZaloUi.linkedRows(list, context, darkMode);
        View[] videoChildren = { null, null }; // remote-only, quality
        SearchIndex.Entry videoEntry = SearchIndex.of("call_record_video");
        String videoLabel = videoEntry.title(vietnamese);
        View videoRow = SearchIndex.toggleRow(videoGroup, context, videoEntry, videoRecord, darkMode,
            (button, checked) -> {
                prefs.edit().putBoolean(NezumiPrefs.CALL_RECORDING_VIDEO, checked).apply();
                for (View child : videoChildren) {
                    if (child != null) ZaloUi.setChildRowVisible(list, child, checked, true);
                }
            });
        ZaloUi.setRowNote(ZaloUi.rowTitle(videoRow), videoLabel, vietnamese
            ? "Lưu mp4 khi đang mở màn hình cuộc gọi. Có thể giật lag trên máy yếu"
            : "Saves an mp4 while the call screen is open. May lag on weak phones", darkMode);
        SearchIndex.Entry remoteOnlyEntry = SearchIndex.of("call_record_remote_only");
        String remoteOnlyLabel = remoteOnlyEntry.title(vietnamese);
        videoChildren[0] = SearchIndex.toggleRow(videoGroup, context, remoteOnlyEntry,
            prefs.getBoolean(NezumiPrefs.CALL_RECORDING_REMOTE_ONLY, false), darkMode,
            (button, checked) -> prefs.edit().putBoolean(NezumiPrefs.CALL_RECORDING_REMOTE_ONLY, checked).apply());
        ZaloUi.setRowNote(ZaloUi.rowTitle(videoChildren[0]), remoteOnlyLabel, vietnamese
            ? "Bỏ khung camera của bạn. Áp dụng từ lần ghi sau"
            : "Leaves your own camera out. Applies from the next recording", darkMode);
        SearchIndex.Entry qualityEntry = SearchIndex.of("call_video_quality");
        String qualityTitle = qualityEntry.title(vietnamese);
        View quality = SearchIndex.row(context, qualityEntry, true, darkMode);
        TextView qualityLabel = ZaloUi.rowTitle(quality);
        Runnable updateQuality = () -> {
            boolean[] warning = { false };
            String note = VideoQualityDialog.summary(context, vietnamese, warning);
            ZaloUi.setRowNote(qualityLabel, qualityTitle, note,
                warning[0] ? CodecChoice.WARNING : ZaloUi.secondaryText(darkMode));
        };
        quality.setOnClickListener(view -> VideoQualityDialog.show(context, darkMode, vietnamese, updateQuality));
        videoGroup.addView(quality);
        videoChildren[1] = quality;
        updateQuality.run();
        for (View child : videoChildren) child.setVisibility(videoRecord ? View.VISIBLE : View.GONE);
        options.add(videoGroup);
    }

    private static void addRecordingSavingRows(LinearLayout list, Context context, SharedPreferences prefs,
            boolean darkMode, boolean vietnamese, List<View> options) {
        boolean autoSend = prefs.getBoolean(NezumiPrefs.CALL_RECORDING_AUTO_SEND, false);
        LinearLayout sendGroup = ZaloUi.linkedRows(list, context, darkMode);
        View[] deleteItem = { null };
        SearchIndex.Entry autoSendEntry = SearchIndex.of("call_auto_send");
        String autoSendLabel = autoSendEntry.title(vietnamese);
        View autoSendRow = SearchIndex.toggleRow(sendGroup, context, autoSendEntry, autoSend, darkMode,
            (button, checked) -> {
                prefs.edit().putBoolean(NezumiPrefs.CALL_RECORDING_AUTO_SEND, checked).apply();
                if (deleteItem[0] != null) ZaloUi.setChildRowVisible(list, deleteItem[0], checked, true);
            });
        ZaloUi.setRowNote(ZaloUi.rowTitle(autoSendRow), autoSendLabel,
            vietnamese ? "Gửi dạng file vào cuộc trò chuyện khi kết thúc cuộc gọi" : "Sent as a file to your chat when the call ends", darkMode);
        SearchIndex.Entry deleteEntry = SearchIndex.of("call_delete_after_send");
        String deleteLabel = deleteEntry.title(vietnamese);
        deleteItem[0] = SearchIndex.toggleRow(sendGroup, context, deleteEntry,
            prefs.getBoolean(NezumiPrefs.CALL_RECORDING_DELETE_AFTER_SEND, false), darkMode,
            (button, checked) -> prefs.edit().putBoolean(NezumiPrefs.CALL_RECORDING_DELETE_AFTER_SEND, checked).apply());
        ZaloUi.setRowNote(ZaloUi.rowTitle(deleteItem[0]), deleteLabel,
            vietnamese ? "Chỉ xóa khi đã gửi thành công" : "Only after the send succeeds", darkMode);
        deleteItem[0].setVisibility(autoSend ? View.VISIBLE : View.GONE);
        options.add(sendGroup);

        SearchIndex.Entry progressEntry = SearchIndex.of("call_progress");
        String progressLabel = progressEntry.title(vietnamese);
        View progressRow = SearchIndex.toggleRow(list, context, progressEntry,
            prefs.getBoolean(NezumiPrefs.CALL_RECORDING_PROGRESS, true), darkMode,
            (button, checked) -> prefs.edit().putBoolean(NezumiPrefs.CALL_RECORDING_PROGRESS, checked).apply());
        ZaloUi.setRowNote(ZaloUi.rowTitle(progressRow), progressLabel, vietnamese
            ? "Nút tròn nhỏ, chạm để xem chi tiết"
            : "A small circle; tap it for details", darkMode);
        options.add(progressRow);

        SearchIndex.Entry saveFolderEntry = SearchIndex.of("call_folder");
        String saveFolderTitle = saveFolderEntry.title(vietnamese);
        View saveFolder = SearchIndex.row(context, saveFolderEntry, true, darkMode);
        TextView saveFolderLabel = ZaloUi.rowTitle(saveFolder);
        View resetFolder = ZaloUi.row(context, vietnamese ? "Dùng thư mục mặc định" : "Use default folder",
            ZaloUi.icon(context, "auto_counter_clockwise", darkMode), false, darkMode, null);
        Runnable updateFolder = () -> {
            String custom = RecordingFolder.describe(context);
            String note = custom != null ? custom
                : "Music/ + Movies/ZaloRecordings" + (vietnamese ? " (mặc định)" : " (default)");
            ZaloUi.setRowNote(saveFolderLabel, saveFolderTitle, note, custom != null
                ? ZaloUi.accentColor(darkMode) : (ZaloUi.secondaryText(darkMode)));
            resetFolder.setVisibility(custom != null ? View.VISIBLE : View.GONE);
            ZaloUi.trimGroupDividers(list);
        };
        saveFolder.setOnClickListener(view -> {
            if (!RecordingFolder.pick(context, updateFolder)) {
                Toast.makeText(context, vietnamese ? "Không thể mở trình chọn thư mục" : "Cannot open folder picker",
                    Toast.LENGTH_SHORT).show();
            }
        });
        resetFolder.setOnClickListener(view -> {
            RecordingFolder.reset(context);
            updateFolder.run();
            Toast.makeText(context, vietnamese ? "Đã quay về thư mục mặc định" : "Back to the default folder",
                Toast.LENGTH_SHORT).show();
        });
        LinearLayout folderGroup = ZaloUi.linkedRows(list, context, darkMode);
        folderGroup.addView(saveFolder);
        folderGroup.addView(resetFolder);
        updateFolder.run();
        options.add(folderGroup);

        View folder = SearchIndex.row(context, SearchIndex.of("call_open_folder"), true, darkMode);
        folder.setOnClickListener(view -> CallRecorder.openFolder(context));
        list.addView(folder);
        options.add(folder);
    }

    /**
     * "Message input lines": 1-25 lines before the chat input scrolls (larger values are clamped to 25),
     * 0 for as tall as the space up to the header. Read when the input changes state, so a change shows
     * the next time a chat's input grows.
     */
    private static void addMessageInputLinesRow(LinearLayout list, Context context, SharedPreferences prefs,
            boolean darkMode, boolean vietnamese) {
        SearchIndex.Entry entry = SearchIndex.of("message_input_lines");
        String label = entry.title(vietnamese);
        String fill = vietnamese ? "0 = cao tối đa" : "0 = as tall as possible";
        SearchIndex.tag(ZaloForm.numberRow(list, context, darkMode, vietnamese, prefs, NezumiPrefs.MESSAGE_INPUT_LINES, label, entry.icon(),
            vietnamese
                ? "Số dòng ô nhập hiện trước khi cuộn, từ 1 đến " + MessageInputLines.MAX_LINES
                    + ". Nhập 0 để ô nhập cao tối đa, tới thanh tiêu đề. Mặc định " + MessageInputLines.DEFAULT_LINES + "."
                : "Lines the input shows before it scrolls, 1 to " + MessageInputLines.MAX_LINES
                    + ". Enter 0 to let it grow up to the chat header. Default " + MessageInputLines.DEFAULT_LINES + ".",
            vietnamese ? "Số dòng" : "Lines",
            value -> {
                int lines = MessageInputLines.clamp(value);
                if (lines == MessageInputLines.FILL) return vietnamese ? "Cao tối đa (0)" : "As tall as possible (0)";
                return lines + (vietnamese ? " dòng · " : (lines == 1 ? " line · " : " lines · ")) + fill;
            },
            MessageInputLines.DEFAULT_LINES, MessageInputLines.FILL, MessageInputLines.MAX_LINES, true,
            Patch.MESSAGE_INPUT_LINES, "NezumiSettingsPage"), entry);
    }

    /**
     * "Notification keyword filter": the master switch with its linked "Keywords" child, shown while the
     * switch is on. The child's note is the keyword count; tapping it opens a multi-line form, one keyword
     * per line (trimmed; empty and 1-character lines are dropped on save).
     */
    private static void addKeywordFilterRows(LinearLayout list, Context context, boolean darkMode, boolean vietnamese) {
        SearchIndex.Entry switchEntry = SearchIndex.of("keyword_filter");
        String switchLabel = switchEntry.title(vietnamese);
        String switchNote = vietnamese ? "Ẩn thông báo chứa từ khóa, trừ tin nhắn nhắc đến bạn"
            : "Hides notifications with a keyword, except messages that mention you";
        SearchIndex.Entry keywordsEntry = SearchIndex.of("keyword_list");
        String keywordsLabel = keywordsEntry.title(vietnamese);
        LinearLayout group = ZaloUi.linkedRows(list, context, darkMode);
        View[] keywordsItem = { null };
        View switchRow = SearchIndex.toggleRow(group, context, switchEntry,
            NotificationKeywordFilter.isSwitchOn(context), darkMode, (button, checked) -> {
                NotificationKeywordFilter.setSwitchOn(context, checked);
                if (keywordsItem[0] != null) ZaloUi.setChildRowVisible(list, keywordsItem[0], checked, true);
            });
        ZaloUi.setRowNote(ZaloUi.rowTitle(switchRow), switchLabel, switchNote, darkMode);
        View keywords = SearchIndex.row(context, keywordsEntry, true, darkMode);
        TextView keywordsTitle = ZaloUi.rowTitle(keywords);
        Runnable updateNote = () -> {
            int count = NotificationKeywordFilter.keywordCount(context);
            String note = count == 0 ? (vietnamese ? "Chưa có từ khóa" : "No keywords yet")
                : count + (vietnamese ? " từ khóa" : (count == 1 ? " keyword" : " keywords"));
            ZaloUi.setRowNote(keywordsTitle, keywordsLabel, note, ZaloUi.secondaryText(darkMode));
        };
        keywords.setOnClickListener(view -> ZaloForm.formDialog(context, darkMode, keywordsLabel,
            vietnamese
                ? "Mỗi dòng một từ khóa. Không phân biệt hoa thường và dấu. Từ khóa dưới " + NotificationKeywords.MIN_LENGTH
                    + " ký tự bị bỏ qua. Chỉ so với nội dung, không so với tên người gửi hay tên nhóm."
                : "One keyword per line. Case and accents are ignored. Keywords under " + NotificationKeywords.MIN_LENGTH
                    + " characters are skipped. Only the content is checked, not the sender or group name.",
            new String[] { vietnamese ? "Danh sách từ khóa" : "Keyword list" },
            new String[] { NotificationKeywordFilter.keywordText(context) },
            new String[] { vietnamese ? "quảng cáo\nkhuyến mãi" : "promo\nsale" },
            new int[] { InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE },
            vietnamese, Patch.NOTIFICATION_KEYWORD_FILTER, "NezumiSettingsPage", values -> {
                NotificationKeywordFilter.saveKeywordText(context, values[0]);
                updateNote.run();
                return null;
            }));
        group.addView(keywords);
        keywordsItem[0] = keywords;
        updateNote.run();
        keywords.setVisibility(NotificationKeywordFilter.isSwitchOn(context) ? View.VISIBLE : View.GONE);
    }

    /**
     * "Auto-collapse header buttons": how long the chat header buttons stay revealed after the more button is
     * tapped (3/5/10/15 seconds), or never collapsing them. A change applies without a restart.
     */
    private static void addHeaderAutoCollapseRow(LinearLayout list, Context context, boolean darkMode, boolean vietnamese) {
        SearchIndex.Entry entry = SearchIndex.of("chat_header_auto_collapse");
        String title = entry.title(vietnamese);
        View item = SearchIndex.row(context, entry, true, darkMode);
        TextView label = ZaloUi.rowTitle(item);
        Runnable updateNote = () -> ZaloUi.setRowNote(label, title,
            ChatOptions.headerAutoCollapseLabel((int) ChatOptions.headerAutoCollapseMs(context), vietnamese),
            ZaloUi.secondaryText(darkMode));
        item.setOnClickListener(view -> {
            int[] options = ChatOptions.HEADER_AUTO_COLLAPSE_CHOICES;
            String[] labels = new String[options.length];
            int selected = 0;
            for (int index = 0; index < options.length; index++) {
                labels[index] = ChatOptions.headerAutoCollapseLabel(options[index], vietnamese)
                    + (options[index] == ChatOptions.HEADER_AUTO_COLLAPSE_DEFAULT ? (vietnamese ? " (mặc định)" : " (default)") : "");
                if (options[index] == ChatOptions.headerAutoCollapseMs(context)) selected = index;
            }
            LockChoiceDialog.show(context, darkMode, title, vietnamese
                ? "Thời gian các nút trên thanh tiêu đề tự thu gọn sau khi bấm nút ⋮. Chọn \"Không thu gọn\" để các nút luôn hiện."
                : "How long the header buttons stay open after tapping the ⋮ button. Choose \"Never collapse\" to always show them.",
                labels, selected, index -> {
                    NezumiPrefs.of(context).edit().putInt(NezumiPrefs.CHAT_HEADER_AUTO_COLLAPSE_MS, options[index]).apply();
                    NezumiLog.i(Patch.COLLAPSE_CHAT_HEADER_BUTTONS, "NezumiSettingsPage",
                        "setting chat_header_auto_collapse_ms=" + options[index]);
                    updateNote.run();
                });
        });
        list.addView(item);
        updateNote.run();
    }

    /**
     * "Collapse composer buttons": the switch with its linked children (auto-collapse time, and which buttons
     * fold), shown while it is on. A change applies the next time a chat opens. Returns what to run when the
     * rich text switch changes: the Aa row is there only while that feature is.
     */
    private static Runnable addComposerCollapseRows(LinearLayout list, Context context, SharedPreferences prefs,
            long features, boolean darkMode, boolean vietnamese) {
        LinearLayout group = ZaloUi.linkedRows(list, context, darkMode);
        List<View> children = new ArrayList<>();
        SearchIndex.Entry entry = SearchIndex.of("collapse_composer");
        View[] aa = { null };
        View main = SearchIndex.toggleRow(group, context, entry,
            prefs.getBoolean(NezumiPrefs.COLLAPSE_COMPOSER_BUTTONS, false), darkMode, (button, checked) -> {
                prefs.edit().putBoolean(NezumiPrefs.COLLAPSE_COMPOSER_BUTTONS, checked).apply();
                NezumiLog.i(Patch.COLLAPSE_COMPOSER_BUTTONS, "NezumiSettingsPage",
                    "setting collapse_composer_buttons=" + checked);
                for (View child : children) {
                    boolean visible = checked && (child != aa[0] || ChatOptions.isRichTextEnabled(context));
                    ZaloUi.setChildRowVisible(list, child, visible, true);
                }
            });
        ZaloUi.setRowNote(ZaloUi.rowTitle(main), entry.title(vietnamese), vietnamese
            ? "Gộp các nút bên phải ô nhập vào nút ‹. Áp dụng khi mở lại đoạn chat"
            : "Folds the buttons right of the message field behind ‹. Applies the next time a chat opens", darkMode);

        View delay = composerAutoCollapseRow(context, prefs, darkMode, vietnamese);
        group.addView(delay);
        children.add(delay);
        if ((features & FEATURE_RICH_TEXT) != 0) {
            aa[0] = composerButtonRow(group, context, prefs, "collapse_composer_aa", NezumiPrefs.COLLAPSE_COMPOSER_AA,
                darkMode);
            children.add(aa[0]);
        }
        children.add(composerButtonRow(group, context, prefs, "collapse_composer_more",
            NezumiPrefs.COLLAPSE_COMPOSER_MORE, darkMode));
        children.add(composerButtonRow(group, context, prefs, "collapse_composer_mic",
            NezumiPrefs.COLLAPSE_COMPOSER_MIC, darkMode));
        // The floating composer keeps the photo button in its circle.
        boolean floating = (features & FEATURE_MODERN_UI) != 0 && NezumiPrefs.modernUi(context)
            && prefs.getBoolean(NezumiPrefs.FLOATING_CHAT_COMPOSER, true);
        if (!floating) {
            children.add(composerButtonRow(group, context, prefs, "collapse_composer_photo",
                NezumiPrefs.COLLAPSE_COMPOSER_PHOTO, darkMode));
        }

        boolean on = prefs.getBoolean(NezumiPrefs.COLLAPSE_COMPOSER_BUTTONS, false);
        for (View child : children) {
            boolean visible = on && (child != aa[0] || ChatOptions.isRichTextEnabled(context));
            child.setVisibility(visible ? View.VISIBLE : View.GONE);
        }
        return () -> {
            if (aa[0] == null) return;
            ZaloUi.setChildRowVisible(list, aa[0], prefs.getBoolean(NezumiPrefs.COLLAPSE_COMPOSER_BUTTONS, false)
                && ChatOptions.isRichTextEnabled(context), true);
        };
    }

    /** One button's switch of {@link #addComposerCollapseRows}. */
    private static View composerButtonRow(LinearLayout group, Context context, SharedPreferences prefs, String entry,
            String key, boolean darkMode) {
        return SearchIndex.toggleRow(group, context, SearchIndex.of(entry), prefs.getBoolean(key, true), darkMode,
            (button, checked) -> prefs.edit().putBoolean(key, checked).apply());
    }

    /** "Auto-collapse after": 3, 5 or 10 seconds. */
    private static View composerAutoCollapseRow(Context context, SharedPreferences prefs, boolean darkMode,
            boolean vietnamese) {
        SearchIndex.Entry entry = SearchIndex.of("composer_auto_collapse");
        String title = entry.title(vietnamese);
        View item = SearchIndex.row(context, entry, true, darkMode);
        TextView label = ZaloUi.rowTitle(item);
        int[] options = { 3000, 5000, 10000 };
        String[] labels = vietnamese
            ? new String[] { "Sau 3 giây", "Sau 5 giây", "Sau 10 giây" }
            : new String[] { "After 3 seconds", "After 5 seconds", "After 10 seconds" };
        int[] selected = { 1 };
        int stored = NezumiPrefs.integer(context, NezumiPrefs.COMPOSER_AUTO_COLLAPSE_MS, options[1]);
        for (int index = 0; index < options.length; index++) {
            if (options[index] == stored) selected[0] = index;
        }
        Runnable updateNote = () -> ZaloUi.setRowNote(label, title, labels[selected[0]], ZaloUi.secondaryText(darkMode));
        item.setOnClickListener(view -> {
            String[] choices = labels.clone();
            choices[1] += vietnamese ? " (mặc định)" : " (default)";
            LockChoiceDialog.show(context, darkMode, title, vietnamese
                ? "Thời gian các nút trên khung chat tự thu gọn sau khi bấm ‹."
                : "How long the composer buttons stay open after tapping ‹.",
                choices, selected[0], index -> {
                    selected[0] = index;
                    prefs.edit().putInt(NezumiPrefs.COMPOSER_AUTO_COLLAPSE_MS, options[index]).apply();
                    NezumiLog.i(Patch.COLLAPSE_COMPOSER_BUTTONS, "NezumiSettingsPage",
                        "setting composer_auto_collapse_ms=" + options[index]);
                    updateNote.run();
                });
        });
        updateNote.run();
        return item;
    }

    /** The emoji a double tap sends in every chat without its own; a chat's own is chosen in its options. */
    private static void addDefaultReactionRow(LinearLayout list, Context context, boolean darkMode, boolean vietnamese) {
        LinearLayout group = ZaloUi.linkedRows(list, context, darkMode);
        SearchIndex.Entry entry = SearchIndex.of("default_reaction");
        String title = entry.title(vietnamese);
        View item = SearchIndex.row(context, entry, true, darkMode);
        TextView label = ZaloUi.rowTitle(item);
        Runnable updateNote = () -> {
            String chosen = DefaultReaction.global(context);
            ZaloUi.setRowNote(label, title, TextUtils.concat(
                DefaultReaction.picture(chosen.isEmpty() ? DefaultReaction.HEART : chosen, label.getTextSize()),
                vietnamese ? " · Gửi khi nhấn đúp. Có thể đặt riêng cho từng đoạn chat"
                    : " · Sent by a double tap. Each chat can have its own"),
                ZaloUi.secondaryText(darkMode));
        };
        item.setOnClickListener(view -> ReactionGridDialog.showGlobal(context, darkMode, vietnamese, title, updateNote));
        group.addView(item);
        updateNote.run();
        addReactionForAllChatsRow(group, context, darkMode, vietnamese);
    }

    /** Drops the default reaction chosen in single chats, after a confirmation. */
    private static void addReactionForAllChatsRow(LinearLayout group, Context context, boolean darkMode, boolean vietnamese) {
        SearchIndex.Entry entry = SearchIndex.of("default_reaction_all_chats");
        View item = SearchIndex.row(context, entry, false, darkMode);
        ZaloUi.setRowNote(ZaloUi.rowTitle(item), entry.title(vietnamese),
            vietnamese ? "Thay cả biểu tượng đã đặt riêng trong từng đoạn chat"
                : "Also replaces the reaction chosen in single chats", darkMode);
        item.setOnClickListener(view -> {
            int count = DefaultReaction.ownCount(context);
            if (count == 0) {
                Toast.makeText(context, vietnamese ? "Mọi đoạn chat đều đang dùng mặc định chung"
                    : "All chats already use this default reaction", Toast.LENGTH_SHORT).show();
                return;
            }
            ZaloUi.confirm(context, darkMode, vietnamese ? "Áp dụng cho mọi đoạn chat?" : "Apply to all chats?",
                vietnamese ? count + " đoạn chat có biểu tượng cảm xúc riêng sẽ chuyển sang dùng mặc định chung. Không thể hoàn tác."
                    : "Chats with their own reaction: " + count + ". They will use the default for all chats instead. This cannot be undone.",
                vietnamese ? "Hủy" : "Cancel", vietnamese ? "Áp dụng" : "Apply", null, () -> {
                    DefaultReaction.clearOwn(context);
                    Toast.makeText(context, vietnamese ? "Đã áp dụng cho mọi đoạn chat" : "Applied to all chats",
                        Toast.LENGTH_SHORT).show();
                });
        });
        group.addView(item);
    }

    /** How long Custom auto replies leaves a person alone after this account last wrote to them. */
    private static void addAutoReplyIntervalRow(LinearLayout list, Context context, boolean darkMode, boolean vietnamese) {
        SearchIndex.Entry entry = SearchIndex.of("auto_reply_interval");
        String title = entry.title(vietnamese);
        View item = SearchIndex.row(context, entry, true, darkMode);
        TextView label = ZaloUi.rowTitle(item);
        Runnable updateNote = () -> ZaloUi.setRowNote(label, title,
            AutoReply.intervalLabel(AutoReply.intervalMinutes(context), vietnamese) + (vietnamese
                ? " · Soạn mẫu trong Cài đặt → Tin nhắn → Trả lời tự động"
                : " · Edit the replies in Settings → Messages → Auto replies"),
            ZaloUi.secondaryText(darkMode));
        item.setOnClickListener(view -> AutoReplyPage.chooseInterval(context, darkMode, vietnamese, updateNote));
        list.addView(item);
        updateNote.run();
    }

    /**
     * "Auto-backup frequency": Zalo default or every 1/2/6/12 hours, applied as the
     * shorter of Zalo's interval and the choice. The note carries the data-use warning.
     */
    private static void addBackupFrequencyRow(LinearLayout list, Context context, boolean darkMode, boolean vietnamese) {
        SearchIndex.Entry entry = SearchIndex.of("backup_frequency");
        String title = entry.title(vietnamese);
        View item = SearchIndex.row(context, entry, true, darkMode);
        TextView label = ZaloUi.rowTitle(item);
        Runnable updateNote = () -> ZaloUi.setRowNote(label, title, BackupFrequencyDialog.summary(context, vietnamese),
            ZaloUi.secondaryText(darkMode));
        item.setOnClickListener(view -> BackupFrequencyDialog.show(context, darkMode, vietnamese, updateNote));
        list.addView(item);
        updateNote.run();
    }

    /** "Translate messages with Google" and its linked language row, shown while the switch is on. */
    private static void addTranslateRows(LinearLayout list, Context context, SharedPreferences prefs,
            boolean darkMode, boolean vietnamese) {
        SearchIndex.Entry switchEntry = SearchIndex.of("translate_with_google");
        SearchIndex.Entry languageEntry = SearchIndex.of("translate_language");
        String languageLabel = languageEntry.title(vietnamese);
        LinearLayout group = ZaloUi.linkedRows(list, context, darkMode);
        View[] languageItem = { null };
        boolean on = prefs.getBoolean(NezumiPrefs.TRANSLATE_WITH_GOOGLE, false);
        View switchRow = SearchIndex.toggleRow(group, context, switchEntry, on, darkMode, (button, checked) -> {
            prefs.edit().putBoolean(NezumiPrefs.TRANSLATE_WITH_GOOGLE, checked).apply();
            if (languageItem[0] != null) ZaloUi.setChildRowVisible(list, languageItem[0], checked, true);
        });
        ZaloUi.setRowNote(ZaloUi.rowTitle(switchRow), switchEntry.title(vietnamese), vietnamese
            ? "Nút Dịch gửi tin nhắn tới Google. Bật tự động dịch trong Tùy chọn của từng đoạn chat"
            : "The Translate button sends the message to Google. Turn on auto-translation in each chat's options",
            darkMode);
        View language = SearchIndex.row(context, languageEntry, true, darkMode);
        TextView label = ZaloUi.rowTitle(language);
        Runnable updateNote = () -> ZaloUi.setRowNote(label, languageLabel,
            TranslateSettings.languageName(TranslateSettings.target(context), vietnamese), ZaloUi.secondaryText(darkMode));
        language.setOnClickListener(view -> {
            LockChoiceDialog.show(context, darkMode, languageLabel, null, TranslateSettings.languageNames(vietnamese),
                Arrays.asList(TranslateSettings.LANGUAGES).indexOf(TranslateSettings.target(context)), index -> {
                    prefs.edit().putString(NezumiPrefs.TRANSLATE_LANGUAGE, TranslateSettings.LANGUAGES[index]).apply();
                    updateNote.run();
                });
        });
        updateNote.run();
        group.addView(language);
        languageItem[0] = language;
        language.setVisibility(on ? View.VISIBLE : View.GONE);
    }

    /** "Schedule messages" and the list of what is scheduled, reachable while the switch is off too. */
    private static void addScheduleRows(LinearLayout list, Context context, SharedPreferences prefs,
            boolean darkMode, boolean vietnamese) {
        SearchIndex.Entry switchEntry = SearchIndex.of("schedule_messages");
        LinearLayout group = ZaloUi.linkedRows(list, context, darkMode);
        View switchRow = SearchIndex.toggleRow(group, context, switchEntry,
            prefs.getBoolean(NezumiPrefs.SCHEDULE_MESSAGES, true), darkMode,
            (button, checked) -> ScheduleMessages.setEnabled(context, checked));
        ZaloUi.setRowNote(ZaloUi.rowTitle(switchRow), switchEntry.title(vietnamese), vietnamese
            ? "Bấm ⋯ để hẹn tin và tệp, giữ nút Gửi để hẹn ảnh và video"
            : "Tap ⋯ to schedule text and files, hold Send for photos and videos",
            darkMode);
        SearchIndex.Entry listEntry = SearchIndex.of("scheduled_list");
        View listRow = SearchIndex.row(context, listEntry, true, darkMode);
        TextView label = ZaloUi.rowTitle(listRow);
        Runnable updateNote = () -> ZaloUi.setRowNote(label, listEntry.title(vietnamese), ScheduleMessages.summary(context), darkMode);
        updateNote.run();
        listRow.setOnClickListener(view -> {
            Activity activity = ZaloEnv.activityOf(context);
            if (activity != null) SchedulePage.show(activity, null, updateNote);
        });
        group.addView(listRow);
    }

    /** The Appearance group: navigation, header and appearance rows in one place. */
    private static void addAppearanceRows(LinearLayout list, Context context, boolean darkMode, boolean vietnamese,
            long features, SharedPreferences prefs, boolean[] navigationTabsChanged, boolean[] liquidGlassChanged) {
        if ((features & FEATURE_MODERN_UI) != 0) {
            LinearLayout modernGroup = ZaloUi.linkedRows(list, context, darkMode);
            View[] headerAvatarItem = { null };
            View[] floatingHeaderItem = { null };
            View[] floatingComposerItem = { null };
            SearchIndex.toggleRow(modernGroup, context, SearchIndex.of("modern_ui"),
                NezumiPrefs.modernUi(context), darkMode, (button, checked) -> {
                if (floatingHeaderItem[0] != null) ZaloUi.setChildRowVisible(list, floatingHeaderItem[0], checked, true);
                if (floatingComposerItem[0] != null) ZaloUi.setChildRowVisible(list, floatingComposerItem[0], checked, true);
                if (headerAvatarItem[0] != null) ZaloUi.setChildRowVisible(list, headerAvatarItem[0], checked, true);
                // The main screen is recreated when Settings closes; chats pick it up when reopened.
                if (NezumiPrefs.modernUi(context) == checked) return;
                prefs.edit().putBoolean(NezumiPrefs.MODERN_UI, checked).apply();
                liquidGlassChanged[0] = true;
            });
            floatingHeaderItem[0] = SearchIndex.toggleRow(modernGroup, context, SearchIndex.of("floating_chat_header"),
                prefs.getBoolean(NezumiPrefs.FLOATING_CHAT_HEADER, true), darkMode,
                (button, checked) -> prefs.edit().putBoolean(NezumiPrefs.FLOATING_CHAT_HEADER, checked).apply());
            floatingHeaderItem[0].setVisibility(NezumiPrefs.modernUi(context) ? View.VISIBLE : View.GONE);
            floatingComposerItem[0] = SearchIndex.toggleRow(modernGroup, context, SearchIndex.of("floating_chat_composer"),
                prefs.getBoolean(NezumiPrefs.FLOATING_CHAT_COMPOSER, true), darkMode,
                (button, checked) -> prefs.edit().putBoolean(NezumiPrefs.FLOATING_CHAT_COMPOSER, checked).apply());
            floatingComposerItem[0].setVisibility(NezumiPrefs.modernUi(context) ? View.VISIBLE : View.GONE);
            headerAvatarItem[0] = SearchIndex.toggleRow(modernGroup, context, SearchIndex.of("show_header_avatar"),
                prefs.getBoolean(NezumiPrefs.SHOW_HEADER_AVATAR, true), darkMode,
                (button, checked) -> prefs.edit().putBoolean(NezumiPrefs.SHOW_HEADER_AVATAR, checked).apply());
            headerAvatarItem[0].setVisibility(NezumiPrefs.modernUi(context) ? View.VISIBLE : View.GONE);
        }
        if ((features & (FEATURE_NAVIGATION_TABS | FEATURE_LIQUID_GLASS_NAV | FEATURE_TAB_DOTS)) != 0) {
            ZaloUi.addGroup(list, context, vietnamese ? "Điều hướng" : "Navigation", darkMode);
        }
        if ((features & FEATURE_NAVIGATION_TABS) != 0) {
            try {
                list.addView(NavigationTabsPage.settingsRow(context, darkMode, vietnamese,
                    () -> navigationTabsChanged[0] = true));
            } catch (RuntimeException | LinkageError failure) {
                NezumiLog.e(Patch.CUSTOMIZE_NAVIGATION_TABS, "NezumiSettingsPage", "navigation tabs row failed", failure);
            }
        }
        if ((features & FEATURE_LIQUID_GLASS_NAV) != 0) {
            LinearLayout glassGroup = ZaloUi.linkedRows(list, context, darkMode);
            View[] customizeItem = { null };
            SearchIndex.toggleRow(glassGroup, context, SearchIndex.of("liquid_glass"),
                prefs.getBoolean(NezumiPrefs.LIQUID_GLASS_NAV, true), darkMode, (button, checked) -> {
                if (customizeItem[0] != null) ZaloUi.setChildRowVisible(list, customizeItem[0], checked, true);
                if (prefs.getBoolean(NezumiPrefs.LIQUID_GLASS_NAV, true) == checked) return;
                prefs.edit().putBoolean(NezumiPrefs.LIQUID_GLASS_NAV, checked).apply();
                liquidGlassChanged[0] = true;
            });
            customizeItem[0] = addLiquidGlassCustomizeRow(glassGroup, context, darkMode, vietnamese);
            customizeItem[0].setVisibility(prefs.getBoolean(NezumiPrefs.LIQUID_GLASS_NAV, true) ? View.VISIBLE : View.GONE);
        }
        if ((features & FEATURE_TAB_DOTS) != 0) {
            SearchIndex.Entry hideTabRedDotsEntry = SearchIndex.of("hide_tab_red_dots");
            View hideTabRedDots = SearchIndex.toggleRow(list, context, hideTabRedDotsEntry,
                prefs.getBoolean(NezumiPrefs.HIDE_TAB_RED_DOTS, false), darkMode, (button, checked) -> {
                prefs.edit().putBoolean(NezumiPrefs.HIDE_TAB_RED_DOTS, checked).apply();
                TabDots.refresh();
            });
            ZaloUi.setRowNote(ZaloUi.rowTitle(hideTabRedDots), hideTabRedDotsEntry.title(vietnamese), vietnamese
                ? "Ẩn chữ \"N\" ở mọi tab và chấm đỏ của tab Khám phá. Số tin chưa đọc và chấm của các tab khác vẫn hiện"
                : "Hides the \"N\" of every tab and the red dot of Discovery. Unread counts and the dots of other tabs stay", darkMode);
        }
        if ((features & (FEATURE_CUSTOM_FONT | FEATURE_APP_ICON | FEATURE_ACCENT_COLOR)) != 0) {
            ZaloUi.addGroup(list, context, vietnamese ? "Màu sắc & phông chữ" : "Colors & font", darkMode);
        }
        if ((features & FEATURE_APP_ICON) != 0) {
            AppIconPage.addRows(list, context, darkMode, vietnamese);
        }
        if ((features & FEATURE_ACCENT_COLOR) != 0) {
            try {
                AccentColorPage.addRows(list, context, darkMode, vietnamese);
            } catch (RuntimeException | LinkageError failure) {
                NezumiLog.e(Patch.CUSTOM_ACCENT_COLOR, "NezumiSettingsPage", "accent color rows failed", failure);
            }
        }
        if ((features & FEATURE_CUSTOM_FONT) != 0) {
            SearchIndex.Entry fontEntry = SearchIndex.of("custom_font");
            String fontTitle = fontEntry.title(vietnamese);
            View fontItem = SearchIndex.row(context, fontEntry, true, darkMode);
            TextView fontLabel = ZaloUi.rowTitle(fontItem);
            View resetFont = ZaloUi.row(context, vietnamese ? "Dùng phông chữ mặc định" : "Restore default font",
                ZaloUi.icon(context, "auto_counter_clockwise", darkMode), false, darkMode, null);
            // The restore row is linked under the font row and only appears once a custom font is chosen;
            // it expands in or collapses out (no animation on first render, before the page is attached).
            Runnable updateFontLabel = () -> {
                boolean selected = CustomFont.isSelected(context);
                ZaloUi.setChildRowVisible(list, resetFont, selected, true);
                String label = fontTitle + (selected ? (vietnamese ? " (đã chọn)" : " (selected)") : "");
                boolean pending = RestartPrompt.isPending(CustomFont.FONT);
                String note = pending ? (vietnamese ? "Đang chờ khởi động lại" : "Waiting for restart")
                    : (vietnamese ? "Cần khởi động lại để áp dụng" : "Restart required to apply");
                ZaloUi.setRowNote(fontLabel, label, note, pending ? ZaloUi.accentColor(darkMode)
                    : (ZaloUi.secondaryText(darkMode)));
            };
            fontItem.setOnClickListener(view -> {
                if (!CustomFont.pick(context, updateFontLabel)) {
                    Toast.makeText(context, vietnamese ? "Không thể mở trình chọn phông chữ" : "Cannot open font picker",
                        Toast.LENGTH_SHORT).show();
                }
            });
            resetFont.setOnClickListener(view -> {
                CustomFont.reset(context);
                updateFontLabel.run();
            });
            LinearLayout fontGroup = ZaloUi.linkedRows(list, context, darkMode);
            fontGroup.addView(fontItem);
            fontGroup.addView(resetFont);
            updateFontLabel.run();
        }
    }

    private static View addLiquidGlassCustomizeRow(LinearLayout group, Context context, boolean darkMode, boolean vietnamese) {
        SearchIndex.Entry entry = SearchIndex.of("liquid_glass_customize");
        String title = entry.title(vietnamese);
        View item = SearchIndex.row(context, entry, true, darkMode);
        TextView label = ZaloUi.rowTitle(item);
        Runnable updateNote = () -> {
            try {
                ZaloUi.setRowNote(label, title, LiquidGlassDialog.styleName(LiquidGlassNav.GlassConfig.fromPrefs(context), vietnamese),
                    ZaloUi.secondaryText(darkMode));
            } catch (RuntimeException | LinkageError failure) {
                NezumiLog.swallowedOnce(Patch.LIQUID_GLASS_NAVIGATION_BAR, "NezumiSettingsPage", "style note failed", failure);
                label.setText(title);
            }
        };
        updateNote.run();
        item.setOnClickListener(view -> LiquidGlassDialog.show(context, darkMode, vietnamese, updateNote));
        group.addView(item);
        return item;
    }

    /**
     * "Updates": the new-patch notification toggle with its two linked children, "Receive preview
     * versions" and "Check for updates now", hidden while notifications are off (the preview value is kept).
     */
    private static void addUpdateRows(LinearLayout list, Context context, boolean darkMode, boolean vietnamese,
            long features) {
        SharedPreferences prefs = NezumiPrefs.of(context);
        boolean notify = UpdateChecker.isNotifyEnabled(context);
        LinearLayout group = ZaloUi.linkedRows(list, context, darkMode);
        View[] children = { null, null };
        SearchIndex.Entry notifyEntry = SearchIndex.of("update_notify");
        String notifyLabel = notifyEntry.title(vietnamese);
        View notifyRow = SearchIndex.toggleRow(group, context, notifyEntry, notify, darkMode, (button, checked) -> {
            prefs.edit().putBoolean(NezumiPrefs.UPDATE_NOTIFY, checked).apply();
            for (View child : children) {
                if (child != null) ZaloUi.setChildRowVisible(list, child, checked, true);
            }
        });
        ZaloUi.setRowNote(ZaloUi.rowTitle(notifyRow), notifyLabel, (vietnamese ? "Đang dùng " : "Using ")
            + UpdateChecker.installedVersion() + " · " + (UpdateChecker.isInstalledPreview() ? "Preview" : "Stable"), darkMode);

        SearchIndex.Entry previewEntry = SearchIndex.of("update_preview");
        String previewLabel = previewEntry.title(vietnamese);
        children[0] = SearchIndex.toggleRow(group, context, previewEntry, UpdateChecker.isPreviewEnabled(context),
            darkMode, (button, checked) -> UpdateChecker.setPreviewEnabled(context, checked));
        ZaloUi.setRowNote(ZaloUi.rowTitle(children[0]), previewLabel,
            vietnamese ? "Bản thử nghiệm, có thể còn lỗi" : "Test builds, may have bugs", darkMode);

        SearchIndex.Entry checkEntry = SearchIndex.of("update_check");
        String checkLabel = checkEntry.title(vietnamese);
        View check = SearchIndex.row(context, checkEntry, false, darkMode);
        TextView checkTitle = ZaloUi.rowTitle(check);
        Runnable updateCheckNote = () -> ZaloUi.setRowNote(checkTitle, checkLabel, UpdateChecker.isChecking()
            ? (vietnamese ? "Đang kiểm tra…" : "Checking…")
            : (vietnamese ? "Lần kiểm tra gần nhất: " : "Last checked: ")
                + lastCheckedText(UpdateChecker.lastCheck(context), vietnamese), darkMode);
        updateCheckNote.run();
        check.setOnClickListener(view -> {
            if (UpdateChecker.isChecking()) return;
            UpdateChecker.checkNow(context, updateCheckNote);
            updateCheckNote.run();
        });
        group.addView(check);
        children[1] = check;
        for (View child : children) child.setVisibility(notify ? View.VISIBLE : View.GONE);
        if ((features & FEATURE_UPDATE_PROMPTS) != 0) {
            SearchIndex.Entry hideEntry = SearchIndex.of("hide_zalo_update_prompts");
            View hideRow = SearchIndex.toggleRow(list, context, hideEntry,
                prefs.getBoolean(NezumiPrefs.HIDE_ZALO_UPDATE_PROMPTS, true), darkMode,
                (button, checked) -> prefs.edit().putBoolean(NezumiPrefs.HIDE_ZALO_UPDATE_PROMPTS, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(hideRow), hideEntry.title(vietnamese), vietnamese
                ? "Ẩn thông báo và chấm đỏ báo có bản Zalo mới"
                : "Hide the notification and red dots for new Zalo versions", darkMode);
        }
    }

    /** "just now" within the hour, then whole hours ago; "never" without a check. */
    private static String lastCheckedText(long last, boolean vietnamese) {
        if (last <= 0) return vietnamese ? "chưa có" : "never";
        long hours = Math.max(0, System.currentTimeMillis() - last) / (60L * 60 * 1000);
        if (hours < 1) return vietnamese ? "vừa xong" : "just now";
        return vietnamese ? hours + " giờ trước" : hours + " h ago";
    }

    private static void addBugLogRows(LinearLayout list, Context context, boolean darkMode, boolean vietnamese) {
        SearchIndex.Entry detailedEntry = SearchIndex.of("bug_detailed");
        String detailedLabel = detailedEntry.title(vietnamese);
        String detailedNote = vietnamese ? "Lỗi và sự cố luôn được ghi lại" : "Errors and crashes are always recorded";
        View detailed = SearchIndex.toggleRow(list, context, detailedEntry,
            NezumiLog.isDetailed(), darkMode, (button, checked) -> {
                if (NezumiLog.isDetailed() == checked) return;
                NezumiLog.setDetailed(context, checked);
            });
        ZaloUi.setRowNote(ZaloUi.rowTitle(detailed), detailedLabel, detailedNote, darkMode);
        SearchIndex.Entry offEntry = SearchIndex.of("bug_off");
        String offLabel = offEntry.title(vietnamese);
        String offNote = vietnamese ? "Không ghi lại gì, kể cả sự cố" : "Nothing is recorded, not even crashes";
        View off = SearchIndex.toggleRow(list, context, offEntry,
            NezumiLog.isOff(), darkMode, (button, checked) -> {
                if (NezumiLog.isOff() == checked) return;
                NezumiLog.setOff(context, checked);
            });
        ZaloUi.setRowNote(ZaloUi.rowTitle(off), offLabel, offNote, darkMode);
        SearchIndex.Entry exportEntry = SearchIndex.of("bug_export");
        String exportTitle = exportEntry.title(vietnamese);
        View export = SearchIndex.row(context, exportEntry, true, darkMode);
        TextView exportLabel = ZaloUi.rowTitle(export);
        Runnable updateSize = () -> exportLabel.setText(exportTitle + " (" + formatSize(BugLogExport.totalBytes(context)) + ")");
        updateSize.run();
        export.setOnClickListener(view -> {
            export.setEnabled(false);
            BugLogExport.export(context, path -> {
                export.setEnabled(true);
                String message = path != null
                    ? (vietnamese ? "Đã lưu log tại: " : "Log saved to: ") + path
                    : (vietnamese ? "Không thể xuất log" : "Unable to export log");
                Toast.makeText(context, message, Toast.LENGTH_LONG).show();
            });
        });
        list.addView(export);
        View clear = SearchIndex.row(context, SearchIndex.of("bug_clear"), false, darkMode);
        clear.setOnClickListener(view -> {
            BugLogExport.clear(context);
            updateSize.run();
            Toast.makeText(context, vietnamese ? "Đã xóa log" : "Log cleared", Toast.LENGTH_SHORT).show();
        });
        list.addView(clear);
    }

    private static String formatSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return (bytes / 1024) + " KB";
        return String.format(java.util.Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0));
    }

    private static void addSoundRows(LinearLayout list, Context context, String kind, SearchIndex.Entry entry,
            boolean darkMode, boolean vietnamese) {
        String title = entry.title(vietnamese);
        View item = SearchIndex.row(context, entry, true, darkMode);
        TextView text = ZaloUi.rowTitle(item);
        String resetIcon = CustomSounds.RINGTONE.equals(kind) ? "retry" : "auto_counter_clockwise";
        View reset = ZaloUi.row(context, vietnamese ? "Khôi phục: " + title : "Restore: " + title,
            ZaloUi.icon(context, resetIcon, darkMode), false, darkMode, null);
        // Each sound gets its own linked group, so the notification and ringtone pairs show separate
        // link bars. The restore row only appears once a custom sound is chosen and expands/collapses.
        Runnable update = () -> {
            boolean selected = CustomSounds.isSelected(context, kind);
            text.setText(title + (selected ? (vietnamese ? " (đã chọn)" : " (selected)") : ""));
            ZaloUi.setChildRowVisible(list, reset, selected, true);
        };
        item.setOnClickListener(view -> {
            if (!CustomSounds.pick(context, kind, update)) {
                Toast.makeText(context, vietnamese ? "Không thể mở trình chọn âm thanh"
                    : "Cannot open audio picker", Toast.LENGTH_SHORT).show();
            }
        });
        reset.setOnClickListener(view -> {
            CustomSounds.reset(context, kind);
            update.run();
        });
        LinearLayout group = ZaloUi.linkedRows(list, context, darkMode);
        group.addView(item);
        group.addView(reset);
        update.run();
    }
}
