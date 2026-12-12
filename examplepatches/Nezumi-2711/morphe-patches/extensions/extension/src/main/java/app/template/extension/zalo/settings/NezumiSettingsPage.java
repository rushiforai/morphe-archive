package app.template.extension.zalo.settings;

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
import java.util.List;
import java.util.Map;

import app.template.extension.zalo.appearance.AccentColor;
import app.template.extension.zalo.appearance.AccentColorPage;
import app.template.extension.zalo.appearance.AppIconPage;
import app.template.extension.zalo.appearance.CustomFont;
import app.template.extension.zalo.buglog.BugLogExport;
import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.call.CallRecorder;
import app.template.extension.zalo.call.RecordingFolder;
import app.template.extension.zalo.chat.MessageInputLines;
import app.template.extension.zalo.chat.MuteMentionAll;
import app.template.extension.zalo.chat.NotificationKeywordFilter;
import app.template.extension.zalo.chat.NotificationKeywords;
import app.template.extension.zalo.chat.OnlineStatus;
import app.template.extension.zalo.messages.MessagesTab;
import app.template.extension.zalo.messages.OfficialAccounts;
import app.template.extension.zalo.navigation.NavigationTabs;
import app.template.extension.zalo.navigation.NavigationTabsPage;
import app.template.extension.zalo.navigation.LiquidGlassDialog;
import app.template.extension.zalo.folders.Folders;
import app.template.extension.zalo.folders.FoldersPage;
import app.template.extension.zalo.navigation.LiquidGlassNav;
import app.template.extension.zalo.shared.Browser;
import app.template.extension.zalo.shared.ZaloEnv;
import app.template.extension.zalo.sound.CustomSounds;
import app.template.extension.zalo.ui.ZaloForm;
import app.template.extension.zalo.ui.ZaloUi;
import app.template.extension.zalo.update.UpdateChecker;
import app.template.extension.zalo.lock.LockedChatsSettings;
import app.template.extension.zalo.vault.ZVaultSettings;

/** The Nezumi's Settings entry row and the full-screen settings page it opens. */
public final class NezumiSettingsPage {
    private NezumiSettingsPage() { }

    static final int FEATURE_REACTION = 1;

    static final int FEATURE_TYPING = 1 << 1;

    static final int FEATURE_READ_RECEIPTS = 1 << 2;

    static final int FEATURE_DELIVERY_RECEIPTS = 1 << 3;

    static final int FEATURE_MEDIA_BOX = 1 << 4;

    static final int FEATURE_BUSINESS_BOX = 1 << 10;

    static final int FEATURE_OA_MESSAGES = 1 << 12;

    static final int FEATURE_MESSAGE_ADS = 1 << 13;

    static final int FEATURE_FEED_ADS = 1 << 11;

    static final int FEATURE_RECALLED_MESSAGES = 1 << 8;

    static final int FEATURE_ONLINE_STATUS = 1 << 5;

    static final int FEATURE_CUSTOM_FONT = 1 << 6;

    static final int FEATURE_NAVIGATION_TABS = 1 << 7;

    static final int FEATURE_CUSTOM_SOUNDS = 1 << 9;

    static final int FEATURE_CALL_RECORDING = 1 << 14;

    static final int FEATURE_CONVERSATION_PROTECTION = 1 << 15;

    static final int FEATURE_BUG_LOG = 1 << 16;

    static final int FEATURE_CALL_BACKGROUND = 1 << 17;

    static final int FEATURE_RICH_TEXT = 1 << 18;

    static final int FEATURE_MUTE_MENTION_ALL = 1 << 19;

    static final int FEATURE_APP_ICON = 1 << 20;

    static final int FEATURE_LIQUID_GLASS_NAV = 1 << 21;

    static final int FEATURE_VIDEO_ADS = 1 << 22;

    static final int FEATURE_ZVAULT = 1 << 23;

    static final int FEATURE_ACCENT_COLOR = 1 << 24;

    static final int FEATURE_MESSAGE_INPUT_LINES = 1 << 25;

    static final int FEATURE_BACKUP_FREQUENCY = 1 << 26;

    static final int FEATURE_NOTIFICATION_KEYWORD_FILTER = 1 << 27;

    static final int FEATURE_LOCKED_CHATS = 1 << 28;

    static final int FEATURE_CONVERSATION_FOLDERS = 1 << 29;

    static final int FEATURE_AUTO_SKIN_FILTER = 1 << 30;
    /** Modern UI; the last free bit. */
    static final int FEATURE_MODERN_UI = 1 << 31;
    /** Everything shown on the "Customize appearance" sub-page. */
    private static final int FEATURES_APPEARANCE = FEATURE_NAVIGATION_TABS | FEATURE_LIQUID_GLASS_NAV
        | FEATURE_MODERN_UI | FEATURE_CUSTOM_FONT | FEATURE_APP_ICON | FEATURE_ACCENT_COLOR;

    static void attach(View root, View anchor, int feature) {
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
        View entry = ZaloUi.row(context, SettingsLabel.current(context), ZaloUi.gearIcon(context), true, darkMode, nativeTitle, 49);
        Drawable background = anchor.getBackground();
        if (background != null && background.getConstantState() != null) {
            entry.setBackground(background.getConstantState().newDrawable(context.getResources()).mutate());
        }
        EntryState state = new EntryState(feature, ZaloUi.rowTitle(entry));
        entry.setTag(state);
        entry.setOnClickListener(view -> show(context, darkMode, state));
        parent.addView(entry, parent.indexOfChild(anchor) + 1);
        int dividerId = context.getResources().getIdentifier("list_divider", "id", context.getPackageName());
        View divider = dividerId == 0 ? null : anchor.findViewById(dividerId);
        if (divider != null) divider.post(() -> divider.setVisibility(View.VISIBLE));
    }

    private static final class EntryState {
        private int features;
        /** Title of the entry row in Zalo's settings screen, renamed live from the page. */
        private final TextView title;

        private EntryState(int features, TextView title) {
            this.features = features;
            this.title = title;
        }
    }

    private static void show(Context context, boolean darkMode, EntryState state) {
        boolean vietnamese = ZaloEnv.isVietnamese(Patch.CORE, context);
        int features = state.features;
        boolean hasChatFeatures = (features & (FEATURE_ONLINE_STATUS | FEATURE_REACTION |
            FEATURE_TYPING | FEATURE_READ_RECEIPTS | FEATURE_DELIVERY_RECEIPTS |
            FEATURE_RECALLED_MESSAGES | FEATURE_CONVERSATION_PROTECTION | FEATURE_RICH_TEXT |
            FEATURE_MESSAGE_INPUT_LINES)) != 0;
        String reactionLabel = vietnamese ? "Mở khóa biểu tượng cảm xúc" : "Unlock reaction icons";
        String typingLabel = vietnamese ? "Ẩn trạng thái đang nhập" : "Hide typing status";
        String readLabel = vietnamese ? "Ẩn trạng thái đã xem" : "Hide read receipts";
        String markAsReadLabel = vietnamese ? "Hiện nút Đánh dấu đã xem" : "Show Mark as read button";
        String deliveryLabel = vietnamese ? "Ẩn trạng thái đã nhận" : "Hide delivery receipts";
        String protectionLabel = vietnamese ? "Gỡ giới hạn hội thoại được bảo vệ" : "Bypass conversation protection";
        String mediaBoxLabel = vietnamese ? "Ẩn Media Box" : "Hide Media Box";
        String businessBoxLabel = vietnamese ? "Ẩn Business Box" : "Hide Business Box";
        String oaMessagesLabel = vietnamese ? "Ẩn tài khoản OA" : "Hide OA accounts";
        String oaMuteLabel = vietnamese ? "Tắt thông báo tài khoản OA" : "Mute OA accounts";
        String feedAdsLabel = vietnamese ? "Ẩn quảng cáo Bảng tin" : "Hide feed ads";
        String videoAdsLabel = vietnamese ? "Ẩn quảng cáo Zalo Video" : "Hide Zalo Video ads";
        String recalledMessagesLabel = vietnamese ? "Giữ tin nhắn đã thu hồi" :
            "Keep recalled messages";
        String onlineLabel = vietnamese ? "Ẩn trạng thái hoạt động" : "Hide activity status";
        String messageAdsLabel = vietnamese ? "Ẩn quảng cáo trong Messages" : "Hide ads in Messages";
        SharedPreferences prefs = NezumiPrefs.of(context);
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
        // Always present with the page, not gated by a feature bit.
        try {
            addGeneralRows(list, page, state, context, darkMode, vietnamese);
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.e(Patch.CORE, "NezumiSettingsPage", "general section failed", failure);
        }
        if (hasChatFeatures) ZaloUi.addGroup(list, context, vietnamese ? "Trò chuyện" : "Chat", darkMode);
        if ((features & FEATURE_ONLINE_STATUS) != 0) {
            View onlineItem = ZaloUi.toggleRow(list, context, onlineLabel, "user_status",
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
        if ((features & FEATURE_REACTION) != 0) {
            ZaloUi.toggleRow(list, context, reactionLabel, "face_smile", prefs.getBoolean(NezumiPrefs.REACTION, true), darkMode,
                (button, checked) -> prefs.edit().putBoolean(NezumiPrefs.REACTION, checked).apply());
        }
        if ((features & FEATURE_TYPING) != 0) {
            ZaloUi.toggleRow(list, context, typingLabel, "more_horizontal", prefs.getBoolean(NezumiPrefs.HIDE_TYPING, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(NezumiPrefs.HIDE_TYPING, checked).apply());
        }
        if ((features & FEATURE_READ_RECEIPTS) != 0) {
            LinearLayout readGroup = ZaloUi.linkedRows(list, context, darkMode);
            View[] markAsReadItem = { null };
            ZaloUi.toggleRow(readGroup, context, readLabel, "read_message", prefs.getBoolean(NezumiPrefs.HIDE_READ_RECEIPTS, false), darkMode,
                (button, checked) -> {
                prefs.edit().putBoolean(NezumiPrefs.HIDE_READ_RECEIPTS, checked).apply();
                if (markAsReadItem[0] != null) ZaloUi.setChildRowVisible(list, markAsReadItem[0], checked, true);
            });
            markAsReadItem[0] = ZaloUi.toggleRow(readGroup, context, markAsReadLabel, "bubble_multiselect",
                prefs.getBoolean(NezumiPrefs.SHOW_MARK_AS_READ_BUTTON, true), darkMode,
                (button, checked) -> prefs.edit().putBoolean(NezumiPrefs.SHOW_MARK_AS_READ_BUTTON, checked).apply());
            markAsReadItem[0].setVisibility(prefs.getBoolean(NezumiPrefs.HIDE_READ_RECEIPTS, false) ? View.VISIBLE : View.GONE);
        }
        if ((features & FEATURE_DELIVERY_RECEIPTS) != 0) {
            ZaloUi.toggleRow(list, context, deliveryLabel, "check_circle", prefs.getBoolean(NezumiPrefs.HIDE_DELIVERY_RECEIPTS, false),
                darkMode, (button, checked) -> prefs.edit().putBoolean(NezumiPrefs.HIDE_DELIVERY_RECEIPTS, checked).apply());
        }
        if ((features & FEATURE_CONVERSATION_PROTECTION) != 0) {
            ZaloUi.toggleRow(list, context, protectionLabel, "shield", prefs.getBoolean(NezumiPrefs.BYPASS_CONVERSATION_PROTECTION, true), darkMode,
                (button, checked) -> prefs.edit().putBoolean(NezumiPrefs.BYPASS_CONVERSATION_PROTECTION, checked).apply());
        }
        if ((features & FEATURE_RECALLED_MESSAGES) != 0) {
            ZaloUi.toggleRow(list, context, recalledMessagesLabel, "recall",
                prefs.getBoolean(NezumiPrefs.KEEP_RECALLED_MESSAGES, false), darkMode,
                (button, checked) -> {
                prefs.edit().putBoolean(NezumiPrefs.KEEP_RECALLED_MESSAGES, checked).apply();
                NezumiLog.i(Patch.KEEP_RECALLED_MESSAGES, "NezumiSettingsPage", "setting keep_recalled_messages=" + checked);
            });
        }
        if ((features & FEATURE_RICH_TEXT) != 0) {
            String richTextLabel = vietnamese ? "Thanh định dạng văn bản" : "Text formatting toolbar";
            String richTextNote = vietnamese ? "Hiện nút Aa trên thanh soạn tin" : "Shows the Aa button on the message bar";
            View richText = ZaloUi.toggleRow(list, context, richTextLabel, "edit_text",
                prefs.getBoolean(NezumiPrefs.RICH_TEXT, true), darkMode,
                (button, checked) -> prefs.edit().putBoolean(NezumiPrefs.RICH_TEXT, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(richText), richTextLabel, richTextNote, darkMode);
        }
        if ((features & FEATURE_MESSAGE_INPUT_LINES) != 0) {
            try {
                addMessageInputLinesRow(list, context, prefs, darkMode, vietnamese);
            } catch (RuntimeException | LinkageError failure) {
                NezumiLog.e(Patch.MESSAGE_INPUT_LINES, "NezumiSettingsPage", "message input lines row failed", failure);
            }
        }
        if ((features & FEATURES_APPEARANCE) != 0) {
            ZaloUi.addGroup(list, context, vietnamese ? "Giao diện" : "Appearance", darkMode);
            View appearanceRow = ZaloUi.row(context, vietnamese ? "Tùy chỉnh giao diện" : "Customize appearance",
                ZaloUi.zdsIcon(context, "magic_stick", darkMode), true, darkMode, null);
            appearanceRow.setOnClickListener(view -> showAppearance(context, darkMode, vietnamese, features, prefs,
                navigationTabsChanged, liquidGlassChanged));
            list.addView(appearanceRow);
        }
        if ((features & FEATURE_FEED_ADS) != 0) {
            ZaloUi.addGroup(list, context, vietnamese ? "Bảng tin" : "Feed", darkMode);
            ZaloUi.toggleRow(list, context, feedAdsLabel, "new_feed", prefs.getBoolean(NezumiPrefs.HIDE_FEED_ADS, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(NezumiPrefs.HIDE_FEED_ADS, checked).apply());
        }
        if ((features & FEATURE_VIDEO_ADS) != 0) {
            ZaloUi.addGroup(list, context, "Zalo Video", darkMode);
            ZaloUi.toggleRow(list, context, videoAdsLabel, "video", prefs.getBoolean(NezumiPrefs.HIDE_ZALO_VIDEO_ADS, true), darkMode,
                (button, checked) -> prefs.edit().putBoolean(NezumiPrefs.HIDE_ZALO_VIDEO_ADS, checked).apply());
        }
        if ((features & (FEATURE_MEDIA_BOX | FEATURE_BUSINESS_BOX | FEATURE_OA_MESSAGES | FEATURE_MESSAGE_ADS
                | FEATURE_MUTE_MENTION_ALL | FEATURE_NOTIFICATION_KEYWORD_FILTER | FEATURE_CONVERSATION_FOLDERS)) != 0) {
            ZaloUi.addGroup(list, context, vietnamese ? "Hội thoại" : "Conversation", darkMode);
        }
        if ((features & FEATURE_CONVERSATION_FOLDERS) != 0) {
            try {
                String foldersLabel = vietnamese ? "Thư mục hội thoại" : "Conversation folders";
                String foldersNote = vietnamese ? "Thanh tab trên đầu danh sách tin nhắn" : "Tab bar above the Messages list";
                LinearLayout foldersGroup = ZaloUi.linkedRows(list, context, darkMode);
                View[] manageItem = { null };
                View folders = ZaloUi.toggleRow(foldersGroup, context, foldersLabel, "tag_horizontal",
                    prefs.getBoolean(NezumiPrefs.CONVERSATION_FOLDERS, true), darkMode, (button, checked) -> {
                    if (manageItem[0] != null) ZaloUi.setChildRowVisible(list, manageItem[0], checked, true);
                    if (prefs.getBoolean(NezumiPrefs.CONVERSATION_FOLDERS, true) == checked) return;
                    prefs.edit().putBoolean(NezumiPrefs.CONVERSATION_FOLDERS, checked).apply();
                    Folders.resetChatLabels();
                    liquidGlassChanged[0] = true;
                });
                ZaloUi.setRowNote(ZaloUi.rowTitle(folders), foldersLabel, foldersNote, darkMode);
                manageItem[0] = FoldersPage.settingsRow(context, darkMode, vietnamese);
                foldersGroup.addView(manageItem[0]);
                manageItem[0].setVisibility(prefs.getBoolean(NezumiPrefs.CONVERSATION_FOLDERS, true) ? View.VISIBLE : View.GONE);
            } catch (RuntimeException | LinkageError failure) {
                NezumiLog.e(Patch.CONVERSATION_FOLDERS, "NezumiSettingsPage", "conversation folders rows failed", failure);
            }
        }
        if ((features & FEATURE_MEDIA_BOX) != 0) {
            ZaloUi.toggleRow(list, context, mediaBoxLabel, "photo", prefs.getBoolean(NezumiPrefs.HIDE_MEDIA_BOX, false), darkMode,
                (button, checked) -> {
                prefs.edit().putBoolean(NezumiPrefs.HIDE_MEDIA_BOX, checked).apply();
                MessagesTab.refreshList(Patch.HIDE_MEDIA_BOX_IN_MESSAGES);
            });
        }
        if ((features & FEATURE_BUSINESS_BOX) != 0) {
            ZaloUi.toggleRow(list, context, businessBoxLabel, "business_suite", prefs.getBoolean(NezumiPrefs.HIDE_BUSINESS_BOX, false),
                darkMode, (button, checked) -> {
                prefs.edit().putBoolean(NezumiPrefs.HIDE_BUSINESS_BOX, checked).apply();
                MessagesTab.refreshList(Patch.HIDE_BUSINESS_BOX_IN_MESSAGES);
            });
        }
        if ((features & FEATURE_OA_MESSAGES) != 0) {
            ZaloUi.toggleRow(list, context, oaMessagesLabel, "hide", prefs.getBoolean(NezumiPrefs.HIDE_OA_MESSAGES, true), darkMode,
                (button, checked) -> OfficialAccounts.setOAMessagesHidden(context, checked));
            ZaloUi.toggleRow(list, context, oaMuteLabel, "notif_off", prefs.getBoolean(NezumiPrefs.MUTE_OA_MESSAGES, true), darkMode,
                (button, checked) -> OfficialAccounts.setOAMessagesMuted(context, checked));
        }
        if ((features & FEATURE_MUTE_MENTION_ALL) != 0) {
            String muteAllLabel = vietnamese ? "Chặn @All trong nhóm đã tắt thông báo" : "Block @All in muted chats";
            String muteAllNote = vietnamese ? "Chặn cả thông báo bắt buộc. Có thể đặt riêng trong Tùy chọn của từng nhóm"
                : "Also blocks forced notifications. Can be set per group in its options";
            View muteAll = ZaloUi.toggleRow(list, context, muteAllLabel, "mentioned_message",
                MuteMentionAll.isEnabledGlobally(context), darkMode,
                (button, checked) -> MuteMentionAll.setEnabledGlobally(context, checked));
            ZaloUi.setRowNote(ZaloUi.rowTitle(muteAll), muteAllLabel, muteAllNote, darkMode);
        }
        if ((features & FEATURE_NOTIFICATION_KEYWORD_FILTER) != 0) {
            try {
                addKeywordFilterRows(list, context, darkMode, vietnamese);
            } catch (RuntimeException | LinkageError failure) {
                NezumiLog.e(Patch.NOTIFICATION_KEYWORD_FILTER, "NezumiSettingsPage", "keyword filter rows failed", failure);
            }
        }
        if ((features & FEATURE_MESSAGE_ADS) != 0) {
            ZaloUi.toggleRow(list, context, messageAdsLabel, "chat_block", prefs.getBoolean(NezumiPrefs.HIDE_MESSAGE_ADS, false),
                darkMode, (button, checked) -> {
                prefs.edit().putBoolean(NezumiPrefs.HIDE_MESSAGE_ADS, checked).apply();
                MessagesTab.refreshList(Patch.HIDE_ADS_IN_MESSAGES);
            });
        }
        if ((features & FEATURE_CUSTOM_SOUNDS) != 0) {
            ZaloUi.addGroup(list, context, vietnamese ? "Âm thanh" : "Sounds", darkMode);
            addSoundRows(list, context, CustomSounds.NOTIFICATION, "notif",
                vietnamese ? "Âm báo tin nhắn" : "Notification sound", darkMode, vietnamese);
            addSoundRows(list, context, CustomSounds.RINGTONE, "call",
                vietnamese ? "Nhạc chuông cuộc gọi" : "Incoming-call ringtone", darkMode, vietnamese);
        }
        if ((features & (FEATURE_CALL_RECORDING | FEATURE_CALL_BACKGROUND | FEATURE_AUTO_SKIN_FILTER)) != 0) {
            ZaloUi.addGroup(list, context, vietnamese ? "Cuộc gọi" : "Calls", darkMode);
        }
        if ((features & FEATURE_CALL_BACKGROUND) != 0) {
            String callBackgroundLabel = vietnamese ? "Nền đen cho màn hình cuộc gọi" : "True-black call screen";
            String callBackgroundNote = vietnamese ? "Chỉ áp dụng khi dùng giao diện tối" : "Dark theme only";
            View callBackground = ZaloUi.toggleRow(list, context, callBackgroundLabel, "call",
                prefs.getBoolean(NezumiPrefs.TRUE_BLACK_CALL_SCREEN, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(NezumiPrefs.TRUE_BLACK_CALL_SCREEN, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(callBackground), callBackgroundLabel, callBackgroundNote, darkMode);
        }
        if ((features & FEATURE_AUTO_SKIN_FILTER) != 0) {
            String skinLabel = vietnamese ? "Tự bật Mịn da khi gọi video" : "Auto skin smoothing in video calls";
            String skinNote = vietnamese ? "Chỉ hoạt động khi Zalo hỗ trợ Mịn da trên máy" : "Only where Zalo offers skin smoothing";
            View skinFilter = ZaloUi.toggleRow(list, context, skinLabel, "face_filter",
                prefs.getBoolean(NezumiPrefs.AUTO_SKIN_FILTER, true), darkMode,
                (button, checked) -> prefs.edit().putBoolean(NezumiPrefs.AUTO_SKIN_FILTER, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(skinFilter), skinLabel, skinNote, darkMode);
        }
        if ((features & FEATURE_CALL_RECORDING) != 0) addCallRecordingRows(list, context, prefs, darkMode, vietnamese);
        if ((features & FEATURE_BACKUP_FREQUENCY) != 0) {
            try {
                addBackupFrequencyRow(list, context, darkMode, vietnamese);
            } catch (RuntimeException | LinkageError failure) {
                NezumiLog.e(Patch.BACKUP_FREQUENCY, "NezumiSettingsPage", "backup frequency row failed", failure);
            }
        }
        if ((features & FEATURE_ZVAULT) != 0) ZVaultSettings.addRows(list, context, darkMode, vietnamese);
        if ((features & FEATURE_LOCKED_CHATS) != 0) LockedChatsSettings.addRows(list, context, darkMode, vietnamese);
        // Always present with the page, not gated by a feature bit.
        try {
            addUpdateRows(list, context, darkMode, vietnamese);
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.e(Patch.CORE, "NezumiSettingsPage", "updates section failed", failure);
        }
        if ((features & FEATURE_BUG_LOG) != 0 && NezumiLog.isAvailable()) {
            addBugLogRows(list, context, darkMode, vietnamese);
        }
        ZaloUi.trimGroupDividers(list);
        page.show();
        page.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
    }

    /** "Customize liquid glass" child row: opens the dialog; the note shows the current style. */
    private static final String REPO_URL = "https://github.com/Nezumi-2711/morphe-patches";

    private static final String REPO_NAME = "Nezumi-2711/morphe-patches";

    /** The "Nezumi Patches" row at the top of the page: avatar, repository, bundle version; opens {@link #showInfo}. */
    private static void addAboutRow(LinearLayout list, Context context, boolean darkMode, boolean vietnamese) {
        View spacer = new View(context);
        spacer.setBackgroundColor(ZaloUi.section(context, darkMode));
        list.addView(spacer, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ZaloUi.px(context, 8)));
        View row = ZaloUi.row(context, "Nezumi Patches", NezumiAvatar.drawable(context, 32, darkMode), true,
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
        list.addView(row);
    }

    /**
     * "General": the "Rename settings entry" row. Its note shows the current name; saving a new one
     * renames this page's title and the entry row in Zalo's settings screen at once, no restart.
     */
    private static void addGeneralRows(LinearLayout list, Dialog page, EntryState state, Context context,
            boolean darkMode, boolean vietnamese) {
        ZaloUi.addGroup(list, context, vietnamese ? "Chung" : "General", darkMode);
        String title = vietnamese ? "Đổi tên mục cài đặt" : "Rename settings entry";
        Drawable icon = ZaloUi.zdsIcon(context, "edit", darkMode);
        if (icon == null) icon = ZaloUi.zdsIcon(context, "edit_text", darkMode);
        View row = ZaloUi.row(context, title, icon, true, darkMode, null);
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
     * Call recording rows of the "Calls" group: the record button, auto-record with its voice/video/group
     * children, then the recording options. The options only show while recording can happen (record
     * button shown or auto-record on); hidden rows keep their stored values.
     */
    private static void addCallRecordingRows(LinearLayout list, Context context, SharedPreferences prefs,
            boolean darkMode, boolean vietnamese) {
        List<View> options = new ArrayList<>();
        Runnable updateOptions = () -> {
            boolean recording = prefs.getBoolean(NezumiPrefs.CALL_RECORDING, true)
                || prefs.getBoolean(NezumiPrefs.CALL_RECORDING_AUTO, false);
            for (View option : options) ZaloUi.setChildRowVisible(list, option, recording, true);
        };
        ZaloUi.toggleRow(list, context, vietnamese ? "Hiện nút ghi âm" : "Show record button", "mic",
            prefs.getBoolean(NezumiPrefs.CALL_RECORDING, true), darkMode,
            (button, checked) -> {
                prefs.edit().putBoolean(NezumiPrefs.CALL_RECORDING, checked).apply();
                updateOptions.run();
            });
        boolean autoRecord = prefs.getBoolean(NezumiPrefs.CALL_RECORDING_AUTO, false);
        LinearLayout autoGroup = ZaloUi.linkedRows(list, context, darkMode);
        View[] autoChildren = { null, null, null };
        ZaloUi.toggleRow(autoGroup, context, vietnamese ? "Tự động ghi âm cuộc gọi" : "Auto-record calls", "auto_clockwise",
            autoRecord, darkMode, (button, checked) -> {
                prefs.edit().putBoolean(NezumiPrefs.CALL_RECORDING_AUTO, checked).apply();
                for (View child : autoChildren) {
                    if (child != null) ZaloUi.setChildRowVisible(list, child, checked, true);
                }
                updateOptions.run();
            });
        autoChildren[0] = ZaloUi.toggleRow(autoGroup, context, vietnamese ? "Cuộc gọi thoại" : "Voice calls", "call",
            prefs.getBoolean(NezumiPrefs.CALL_RECORDING_AUTO_VOICE, true), darkMode,
            (button, checked) -> prefs.edit().putBoolean(NezumiPrefs.CALL_RECORDING_AUTO_VOICE, checked).apply());
        autoChildren[1] = ZaloUi.toggleRow(autoGroup, context, vietnamese ? "Cuộc gọi video" : "Video calls", "video",
            prefs.getBoolean(NezumiPrefs.CALL_RECORDING_AUTO_VIDEO, true), darkMode,
            (button, checked) -> prefs.edit().putBoolean(NezumiPrefs.CALL_RECORDING_AUTO_VIDEO, checked).apply());
        // Group calls are recorded through WebRTC's Java audio path; off by default.
        autoChildren[2] = ZaloUi.toggleRow(autoGroup, context, vietnamese ? "Cuộc gọi nhóm" : "Group calls", "group",
            prefs.getBoolean(NezumiPrefs.CALL_RECORDING_AUTO_GROUP, false), darkMode,
            (button, checked) -> prefs.edit().putBoolean(NezumiPrefs.CALL_RECORDING_AUTO_GROUP, checked).apply());
        for (View child : autoChildren) child.setVisibility(autoRecord ? View.VISIBLE : View.GONE);

        // Recording options.
        String audioFormatTitle = vietnamese ? "Định dạng âm thanh" : "Audio format";
        View audioFormat = ZaloUi.row(context, audioFormatTitle, ZaloUi.zdsIcon(context, "voice_to_text", darkMode), true,
            darkMode, null);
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
        String videoLabel = vietnamese ? "Ghi hình video call" : "Record video of video calls";
        View videoRow = ZaloUi.toggleRow(videoGroup, context, videoLabel, "video", videoRecord, darkMode,
            (button, checked) -> {
                prefs.edit().putBoolean(NezumiPrefs.CALL_RECORDING_VIDEO, checked).apply();
                for (View child : videoChildren) {
                    if (child != null) ZaloUi.setChildRowVisible(list, child, checked, true);
                }
            });
        ZaloUi.setRowNote(ZaloUi.rowTitle(videoRow), videoLabel, vietnamese
            ? "Lưu mp4 có hình và tiếng, chỉ ghi khi đang mở màn hình cuộc gọi. Có thể gây giật lag trên máy yếu. Tắt để chỉ ghi âm"
            : "Saves an mp4 with picture and sound, only while the call screen is open. May lag on weak phones. Off records audio only", darkMode);
        String remoteOnlyLabel = vietnamese ? "Chỉ ghi hình người bên kia" : "Record only the other person";
        videoChildren[0] = ZaloUi.toggleRow(videoGroup, context, remoteOnlyLabel, "hide",
            prefs.getBoolean(NezumiPrefs.CALL_RECORDING_REMOTE_ONLY, false), darkMode,
            (button, checked) -> prefs.edit().putBoolean(NezumiPrefs.CALL_RECORDING_REMOTE_ONLY, checked).apply());
        ZaloUi.setRowNote(ZaloUi.rowTitle(videoChildren[0]), remoteOnlyLabel, vietnamese
            ? "Ẩn khung camera của bạn trong video ghi lại. Áp dụng từ lần ghi sau"
            : "Leaves your own camera out of the recorded video. Applies from the next recording", darkMode);
        String qualityTitle = vietnamese ? "Chất lượng video" : "Video quality";
        View quality = ZaloUi.row(context, qualityTitle, ZaloUi.zdsIcon(context, "setting", darkMode), true, darkMode, null);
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

        boolean autoSend = prefs.getBoolean(NezumiPrefs.CALL_RECORDING_AUTO_SEND, false);
        LinearLayout sendGroup = ZaloUi.linkedRows(list, context, darkMode);
        View[] deleteItem = { null };
        String autoSendLabel = vietnamese ? "Tự động gửi bản ghi cho người nhận" : "Auto-send recording to the other person";
        View autoSendRow = ZaloUi.toggleRow(sendGroup, context, autoSendLabel, "share", autoSend, darkMode,
            (button, checked) -> {
                prefs.edit().putBoolean(NezumiPrefs.CALL_RECORDING_AUTO_SEND, checked).apply();
                if (deleteItem[0] != null) ZaloUi.setChildRowVisible(list, deleteItem[0], checked, true);
            });
        ZaloUi.setRowNote(ZaloUi.rowTitle(autoSendRow), autoSendLabel,
            vietnamese ? "Gửi dạng file vào cuộc trò chuyện khi kết thúc cuộc gọi" : "Sent as a file to your chat when the call ends", darkMode);
        String deleteLabel = vietnamese ? "Xóa bản ghi trên máy sau khi gửi" : "Delete recording after sending";
        deleteItem[0] = ZaloUi.toggleRow(sendGroup, context, deleteLabel, "delete",
            prefs.getBoolean(NezumiPrefs.CALL_RECORDING_DELETE_AFTER_SEND, false), darkMode,
            (button, checked) -> prefs.edit().putBoolean(NezumiPrefs.CALL_RECORDING_DELETE_AFTER_SEND, checked).apply());
        ZaloUi.setRowNote(ZaloUi.rowTitle(deleteItem[0]), deleteLabel,
            vietnamese ? "Chỉ xóa khi đã gửi thành công" : "Only after the send succeeds", darkMode);
        deleteItem[0].setVisibility(autoSend ? View.VISIBLE : View.GONE);
        options.add(sendGroup);

        String progressLabel = vietnamese ? "Hiện tiến trình xử lý bản ghi" : "Show recording progress";
        View progressRow = ZaloUi.toggleRow(list, context, progressLabel, "info_circle",
            prefs.getBoolean(NezumiPrefs.CALL_RECORDING_PROGRESS, true), darkMode,
            (button, checked) -> prefs.edit().putBoolean(NezumiPrefs.CALL_RECORDING_PROGRESS, checked).apply());
        ZaloUi.setRowNote(ZaloUi.rowTitle(progressRow), progressLabel, vietnamese
            ? "Nút tròn nhỏ hiện tiến trình khi lưu và gửi bản ghi cuộc gọi, chạm để xem chi tiết. Tắt để chỉ hiện thông báo ngắn như trước"
            : "Small circle showing progress while a call recording is saved and sent; tap it for details. Off shows the short toasts as before", darkMode);
        options.add(progressRow);

        String saveFolderTitle = vietnamese ? "Thư mục lưu bản ghi" : "Recordings folder";
        View saveFolder = ZaloUi.row(context, saveFolderTitle, ZaloUi.zdsIcon(context, "my_documents", darkMode),
            true, darkMode, null);
        TextView saveFolderLabel = ZaloUi.rowTitle(saveFolder);
        View resetFolder = ZaloUi.row(context, vietnamese ? "Dùng thư mục mặc định" : "Use default folder",
            ZaloUi.zdsIcon(context, "auto_counter_clockwise", darkMode), false, darkMode, null);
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

        View folder = ZaloUi.row(context, vietnamese ? "Mở thư mục bản ghi" : "Open recordings folder",
            ZaloUi.zdsIcon(context, "grid_view", darkMode), true, darkMode, null);
        folder.setOnClickListener(view -> CallRecorder.openFolder(context));
        list.addView(folder);
        options.add(folder);

        // First render: plain visibility, the page is not attached yet so nothing animates.
        boolean recording = prefs.getBoolean(NezumiPrefs.CALL_RECORDING, true) || autoRecord;
        for (View option : options) option.setVisibility(recording ? View.VISIBLE : View.GONE);
    }

    /**
     * "Message input lines": 1-25 lines before the chat input scrolls (larger values are clamped to 25),
     * 0 for as tall as the space up to the header. Read when the input changes state, so a change shows
     * the next time a chat's input grows.
     */
    private static void addMessageInputLinesRow(LinearLayout list, Context context, SharedPreferences prefs,
            boolean darkMode, boolean vietnamese) {
        String label = vietnamese ? "Số dòng ô nhập tin nhắn" : "Message input lines";
        String fill = vietnamese ? "0 = cao tối đa" : "0 = as tall as possible";
        ZaloForm.numberRow(list, context, darkMode, vietnamese, prefs, NezumiPrefs.MESSAGE_INPUT_LINES, label, "full_view",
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
            Patch.MESSAGE_INPUT_LINES, "NezumiSettingsPage");
    }

    /**
     * "Notification keyword filter": the master switch with its linked "Keywords" child, shown while the
     * switch is on. The child's note is the keyword count; tapping it opens a multi-line form, one keyword
     * per line (trimmed; empty and 1-character lines are dropped on save).
     */
    private static void addKeywordFilterRows(LinearLayout list, Context context, boolean darkMode, boolean vietnamese) {
        String switchLabel = vietnamese ? "Lọc thông báo theo từ khóa" : "Notification keyword filter";
        String switchNote = vietnamese ? "Ẩn thông báo có chứa từ khóa. Tin nhắn nhắc đến bạn vẫn được thông báo"
            : "Hides notifications containing a keyword. Messages that mention you still notify";
        String keywordsLabel = vietnamese ? "Từ khóa" : "Keywords";
        LinearLayout group = ZaloUi.linkedRows(list, context, darkMode);
        View[] keywordsItem = { null };
        View switchRow = ZaloUi.toggleRow(group, context, switchLabel, "notif_off",
            NotificationKeywordFilter.isSwitchOn(context), darkMode, (button, checked) -> {
                NotificationKeywordFilter.setSwitchOn(context, checked);
                if (keywordsItem[0] != null) ZaloUi.setChildRowVisible(list, keywordsItem[0], checked, true);
            });
        ZaloUi.setRowNote(ZaloUi.rowTitle(switchRow), switchLabel, switchNote, darkMode);
        View keywords = ZaloUi.row(context, keywordsLabel, ZaloUi.zdsIcon(context, "edit_text", darkMode), true,
            darkMode, null);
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
     * "Backup" group with "Auto-backup frequency": Zalo default or every 1/2/6/12 hours, applied as the
     * shorter of Zalo's interval and the choice. The note carries the data-use warning.
     */
    private static void addBackupFrequencyRow(LinearLayout list, Context context, boolean darkMode, boolean vietnamese) {
        ZaloUi.addGroup(list, context, vietnamese ? "Sao lưu" : "Backup", darkMode);
        String title = vietnamese ? "Tần suất sao lưu tự động" : "Auto-backup frequency";
        View item = ZaloUi.row(context, title, ZaloUi.zdsIcon(context, "cloud_upload", darkMode), true, darkMode, null);
        TextView label = ZaloUi.rowTitle(item);
        Runnable updateNote = () -> ZaloUi.setRowNote(label, title, BackupFrequencyDialog.summary(context, vietnamese),
            ZaloUi.secondaryText(darkMode));
        item.setOnClickListener(view -> BackupFrequencyDialog.show(context, darkMode, vietnamese, updateNote));
        list.addView(item);
        updateNote.run();
    }

    /**
     * The "Customize appearance" sub-page: navigation, header and appearance rows in one place.
     * Changes are recorded in the caller's flags and applied when Nezumi's Settings closes.
     */
    private static void showAppearance(Context context, boolean darkMode, boolean vietnamese, int features,
            SharedPreferences prefs, boolean[] navigationTabsChanged, boolean[] liquidGlassChanged) {
        Dialog page = ZaloUi.page(context, vietnamese ? "Giao diện" : "Appearance", darkMode);
        LinearLayout list = page.findViewById(android.R.id.content).findViewWithTag("nezumi-list");
        if ((features & FEATURE_MODERN_UI) != 0) {
            ZaloUi.addGroup(list, context, "Modern UI", darkMode);
            LinearLayout headerGroup = ZaloUi.linkedRows(list, context, darkMode);
            View[] glassItem = { null };
            ZaloUi.toggleRow(headerGroup, context, vietnamese ? "Header chính" : "Main header", "search",
                prefs.getBoolean(NezumiPrefs.MODERN_UI_HEADER, true), darkMode, (button, checked) -> {
                if (glassItem[0] != null) ZaloUi.setChildRowVisible(list, glassItem[0], checked, true);
                if (prefs.getBoolean(NezumiPrefs.MODERN_UI_HEADER, true) == checked) return;
                prefs.edit().putBoolean(NezumiPrefs.MODERN_UI_HEADER, checked).apply();
                liquidGlassChanged[0] = true;
            });
            ZaloUi.toggleRow(headerGroup, context, vietnamese ? "Màn hình chat" : "Chat", "chat",
                prefs.getBoolean(NezumiPrefs.MODERN_UI_CHAT, true), darkMode, (button, checked) -> {
                // Read when a chat row is bound: applies the next time a chat is opened.
                if (prefs.getBoolean(NezumiPrefs.MODERN_UI_CHAT, true) == checked) return;
                prefs.edit().putBoolean(NezumiPrefs.MODERN_UI_CHAT, checked).apply();
            });
            glassItem[0] = ZaloUi.toggleRow(headerGroup, context, vietnamese ? "Hiệu ứng kính cho header" : "Glass header",
                "magic_stick", prefs.getBoolean(NezumiPrefs.MODERN_UI_HEADER_GLASS, false), darkMode, (button, checked) -> {
                if (prefs.getBoolean(NezumiPrefs.MODERN_UI_HEADER_GLASS, false) == checked) return;
                prefs.edit().putBoolean(NezumiPrefs.MODERN_UI_HEADER_GLASS, checked).apply();
                liquidGlassChanged[0] = true;
            });
            glassItem[0].setVisibility(prefs.getBoolean(NezumiPrefs.MODERN_UI_HEADER, true) ? View.VISIBLE : View.GONE);
        }
        if ((features & (FEATURE_NAVIGATION_TABS | FEATURE_LIQUID_GLASS_NAV)) != 0) {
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
            String liquidGlassLabel = vietnamese ? "Thanh điều hướng kính lỏng" : "Liquid glass navigation bar";
            LinearLayout glassGroup = ZaloUi.linkedRows(list, context, darkMode);
            View[] customizeItem = { null };
            ZaloUi.toggleRow(glassGroup, context, liquidGlassLabel, "magic_stick",
                prefs.getBoolean(NezumiPrefs.LIQUID_GLASS_NAV, true), darkMode, (button, checked) -> {
                if (customizeItem[0] != null) ZaloUi.setChildRowVisible(list, customizeItem[0], checked, true);
                if (prefs.getBoolean(NezumiPrefs.LIQUID_GLASS_NAV, true) == checked) return;
                prefs.edit().putBoolean(NezumiPrefs.LIQUID_GLASS_NAV, checked).apply();
                liquidGlassChanged[0] = true;
            });
            customizeItem[0] = addLiquidGlassCustomizeRow(glassGroup, context, darkMode, vietnamese);
            customizeItem[0].setVisibility(prefs.getBoolean(NezumiPrefs.LIQUID_GLASS_NAV, true) ? View.VISIBLE : View.GONE);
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
            String fontTitle = vietnamese ? "Phông chữ tùy chọn" : "Custom font";
            View fontItem = ZaloUi.row(context, fontTitle, ZaloUi.zdsIcon(context, "edit_text", darkMode), true, darkMode, null);
            TextView fontLabel = ZaloUi.rowTitle(fontItem);
            View resetFont = ZaloUi.row(context, vietnamese ? "Dùng phông chữ mặc định" : "Restore default font",
                ZaloUi.zdsIcon(context, "auto_counter_clockwise", darkMode), false, darkMode, null);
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
        ZaloUi.trimGroupDividers(list);
        page.show();
        page.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
    }

    private static View addLiquidGlassCustomizeRow(LinearLayout group, Context context, boolean darkMode, boolean vietnamese) {
        String title = vietnamese ? "Tuỳ chỉnh kính lỏng" : "Customize liquid glass";
        View item = ZaloUi.row(context, title, ZaloUi.zdsIcon(context, "setting", darkMode), true, darkMode, null);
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
    private static void addUpdateRows(LinearLayout list, Context context, boolean darkMode, boolean vietnamese) {
        ZaloUi.addGroup(list, context, vietnamese ? "Cập nhật" : "Updates", darkMode);
        SharedPreferences prefs = NezumiPrefs.of(context);
        boolean notify = UpdateChecker.isNotifyEnabled(context);
        LinearLayout group = ZaloUi.linkedRows(list, context, darkMode);
        View[] children = { null, null };
        String notifyLabel = vietnamese ? "Thông báo bản patch mới" : "New patch notifications";
        View notifyRow = ZaloUi.toggleRow(group, context, notifyLabel, "notif", notify, darkMode, (button, checked) -> {
            prefs.edit().putBoolean(NezumiPrefs.UPDATE_NOTIFY, checked).apply();
            for (View child : children) {
                if (child != null) ZaloUi.setChildRowVisible(list, child, checked, true);
            }
        });
        ZaloUi.setRowNote(ZaloUi.rowTitle(notifyRow), notifyLabel, (vietnamese ? "Đang dùng " : "Using ")
            + UpdateChecker.installedVersion() + " · " + (UpdateChecker.isInstalledPreview() ? "Preview" : "Stable"), darkMode);

        String previewLabel = vietnamese ? "Nhận bản preview" : "Receive preview versions";
        children[0] = ZaloUi.toggleRow(group, context, previewLabel, "flag", UpdateChecker.isPreviewEnabled(context),
            darkMode, (button, checked) -> UpdateChecker.setPreviewEnabled(context, checked));
        ZaloUi.setRowNote(ZaloUi.rowTitle(children[0]), previewLabel,
            vietnamese ? "Bản thử nghiệm, có thể còn lỗi" : "Test builds, may have bugs", darkMode);

        String checkLabel = vietnamese ? "Kiểm tra cập nhật ngay" : "Check for updates now";
        View check = ZaloUi.row(context, checkLabel, ZaloUi.zdsIcon(context, "retry", darkMode), false, darkMode, null);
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
    }

    /** "just now" within the hour, then whole hours ago; "never" without a check. */
    private static String lastCheckedText(long last, boolean vietnamese) {
        if (last <= 0) return vietnamese ? "chưa có" : "never";
        long hours = Math.max(0, System.currentTimeMillis() - last) / (60L * 60 * 1000);
        if (hours < 1) return vietnamese ? "vừa xong" : "just now";
        return vietnamese ? hours + " giờ trước" : hours + " h ago";
    }

    private static void addBugLogRows(LinearLayout list, Context context, boolean darkMode, boolean vietnamese) {
        ZaloUi.addGroup(list, context, vietnamese ? "Gỡ lỗi" : "Debugging", darkMode);
        String detailedLabel = vietnamese ? "Ghi log chi tiết" : "Detailed logging";
        String detailedNote = vietnamese ? "Lỗi và sự cố luôn được ghi lại" : "Errors and crashes are always recorded";
        View detailed = ZaloUi.toggleRow(list, context, detailedLabel, "warning",
            NezumiLog.isDetailed(), darkMode, (button, checked) -> {
                if (NezumiLog.isDetailed() == checked) return;
                NezumiLog.setDetailed(context, checked);
            });
        ZaloUi.setRowNote(ZaloUi.rowTitle(detailed), detailedLabel, detailedNote, darkMode);
        String offLabel = vietnamese ? "Tắt hoàn toàn log lỗi" : "Turn off bug log completely";
        String offNote = vietnamese ? "Không ghi lại gì, kể cả sự cố" : "Nothing is recorded, not even crashes";
        View off = ZaloUi.toggleRow(list, context, offLabel, "hide",
            NezumiLog.isOff(), darkMode, (button, checked) -> {
                if (NezumiLog.isOff() == checked) return;
                NezumiLog.setOff(context, checked);
            });
        ZaloUi.setRowNote(ZaloUi.rowTitle(off), offLabel, offNote, darkMode);
        String exportTitle = vietnamese ? "Xuất log" : "Export log";
        View export = ZaloUi.row(context, exportTitle, ZaloUi.zdsIcon(context, "download", darkMode), true, darkMode, null);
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
        View clear = ZaloUi.row(context, vietnamese ? "Xóa log" : "Clear log",
            ZaloUi.zdsIcon(context, "delete", darkMode), false, darkMode, null);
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

    private static void addSoundRows(LinearLayout list, Context context, String kind, String icon, String title,
            boolean darkMode, boolean vietnamese) {
        View item = ZaloUi.row(context, title, ZaloUi.zdsIcon(context, icon, darkMode), true, darkMode, null);
        TextView text = ZaloUi.rowTitle(item);
        View reset = ZaloUi.row(context, vietnamese ? "Khôi phục: " + title : "Restore: " + title,
            ZaloUi.zdsIcon(context, "auto_counter_clockwise", darkMode), false, darkMode, null);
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
