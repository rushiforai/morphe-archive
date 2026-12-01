package app.template.extension.zalo.settings;

import android.app.Dialog;
import android.app.Notification;
import android.content.Context;
import android.content.SharedPreferences;
import app.template.extension.zalo.ui.ChatAvatarComet;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.util.Map;

import app.template.extension.zalo.appearance.CustomFont;
import app.template.extension.zalo.buglog.BugLogExport;
import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.chat.OnlineStatus;
import app.template.extension.zalo.messages.MessagesTab;
import app.template.extension.zalo.messages.OfficialAccounts;
import app.template.extension.zalo.navigation.DiscoveryTab;
import app.template.extension.zalo.shared.ZaloEnv;
import app.template.extension.zalo.sound.CustomSounds;
import app.template.extension.zalo.ui.ZaloUi;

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

    static final int FEATURE_DISCOVERY = 1 << 7;

    static final int FEATURE_CUSTOM_SOUNDS = 1 << 9;

    static final int FEATURE_CALL_RECORDING = 1 << 14;

    static final int FEATURE_CONVERSATION_PROTECTION = 1 << 15;

    static final int FEATURE_BUG_LOG = 1 << 16;

    static final int FEATURE_CALL_BACKGROUND = 1 << 17;

    static final int FEATURE_ZELDRIS = 1 << 18;
    static final int FEATURE_AVATAR_COMET = 1 << 19;
    static final int FEATURE_RICH_TEXT = 1 << 20;
    static final int FEATURE_APP_ICON = 1 << 21;
    static final int FEATURE_LIQUID_GLASS_NAV = 1 << 22;
    static final int FEATURE_CONVERSATION_FOLDERS = 1 << 23;

    static void attach(View root, View anchor, int feature) {
        registeredFeatures |= feature;
    }

    private static int registeredFeatures;

    public static final String PERSONAL_SHORTCUTS_TAG = "zen_personal_shortcuts";

    public static void attachPersonal(View root) {
        if (!(root instanceof LinearLayout)) return;
        LinearLayout list = (LinearLayout) root;
        if (list.getOrientation() != LinearLayout.VERTICAL ||
                list.findViewWithTag("zen_pro_personal") != null) return;
        Context context = list.getContext();
        app.template.extension.zalo.call.RecordingRetention.check(ZaloEnv.activityOf(context));
        View row = ZaloUi.row(context, "Pro Setting", ZaloUi.gearIcon(context), true,
            ZaloUi.isDarkMode(context, list), null, 49);
        row.setTag("zen_pro_personal");
        row.setOnClickListener(view -> show(context, ZaloUi.isDarkMode(context, row),
            new EntryState(FEATURE_ZELDRIS | FEATURE_TYPING | FEATURE_READ_RECEIPTS |
                FEATURE_DELIVERY_RECEIPTS | FEATURE_RECALLED_MESSAGES | FEATURE_DISCOVERY |
                FEATURE_ONLINE_STATUS | FEATURE_CUSTOM_FONT | FEATURE_CUSTOM_SOUNDS |
                FEATURE_CALL_RECORDING | FEATURE_CALL_BACKGROUND | FEATURE_AVATAR_COMET | FEATURE_BUG_LOG | registeredFeatures)));
        int recyclerId = context.getResources().getIdentifier("recyclerView", "id", context.getPackageName());
        View recycler = recyclerId == 0 ? null : list.findViewById(recyclerId);
        View menu = recycler;
        if (recycler != null && recycler.getVisibility() == View.GONE) {
            for (int index = 0; index < list.getChildCount(); index++) {
                View child = list.getChildAt(index);
                if ("com.zing.zalo.ui.maintab.me.TabMeZinstantView".equals(child.getClass().getName())) {
                    menu = child;
                    break;
                }
            }
        }
        if (menu == null || menu.getParent() != list ||
                !(menu.getLayoutParams() instanceof LinearLayout.LayoutParams)) return;
        LinearLayout.LayoutParams menuParams = (LinearLayout.LayoutParams) menu.getLayoutParams();
        menuParams.height = 0;
        menuParams.weight = 1;
        menu.setLayoutParams(menuParams);
        LinearLayout shortcuts = new LinearLayout(context);
        shortcuts.setOrientation(LinearLayout.VERTICAL);
        shortcuts.setTag(PERSONAL_SHORTCUTS_TAG);
        shortcuts.addView(row, new LinearLayout.LayoutParams(-1, -2));
        boolean darkMode = ZaloUi.isDarkMode(context, list);
        boolean vietnamese = ZaloEnv.isVietnamese(Patch.CORE, context);
        View recordings = ZaloUi.row(context, vietnamese ? "Bản ghi cuộc gọi" : "Call recordings",
            ZaloUi.zdsIcon(context, "call", darkMode), true, darkMode, null, 49);
        recordings.setOnClickListener(view -> showRecordingSettings(context, darkMode, vietnamese));
        shortcuts.addView(recordings, new LinearLayout.LayoutParams(-1, -2));
        list.addView(shortcuts, list.indexOfChild(menu) + 1, new LinearLayout.LayoutParams(-1, -2));
    }

    private static final class EntryState {
        private int features;

        private EntryState(int features) {
            this.features = features;
        }
    }

    private static void show(Context context, boolean darkMode, EntryState state) {
        boolean vietnamese = ZaloEnv.isVietnamese(Patch.CORE, context);
        int features = state.features;
        boolean hasChatFeatures = (features & (FEATURE_ONLINE_STATUS | FEATURE_REACTION |
            FEATURE_TYPING | FEATURE_READ_RECEIPTS | FEATURE_DELIVERY_RECEIPTS |
            FEATURE_RECALLED_MESSAGES | FEATURE_CONVERSATION_PROTECTION)) != 0;
        String typingLabel = vietnamese ? "Ẩn trạng thái đang nhập" : "Hide typing status";
        String readLabel = vietnamese ? "Ẩn trạng thái đã xem" : "Hide read receipts";
        String markAsReadLabel = vietnamese ? "Hiện nút Đánh dấu đã xem" : "Show Mark as read button";
        String deliveryLabel = vietnamese ? "Ẩn trạng thái đã nhận" : "Hide delivery receipts";
        String recalledMessagesLabel = vietnamese ? "Giữ tin nhắn đã thu hồi" :
            "Keep recalled messages";
        String onlineLabel = vietnamese ? "Ẩn trạng thái hoạt động" : "Hide activity status";
        String discoveryLabel = vietnamese ? "Ẩn tab Khám phá" : "Hide Discovery tab";
        SharedPreferences prefs = NezumiPrefs.of(context);
        if ((features & FEATURE_CUSTOM_FONT) != 0) CustomFont.trackForRestart(context);
        Map<String, Object> restartSnapshot = RestartPrompt.snapshot();
        Dialog page = ZaloUi.page(context, "Pro Setting", darkMode);
        boolean[] liquidGlassChanged = { false };
        boolean[] discoveryChanged = { false };
        page.setOnDismissListener(dialog -> {
            Runnable rebuildTabs = () -> {
                if (discoveryChanged[0]) DiscoveryTab.recreateAfterChange(context);
                else if (liquidGlassChanged[0]) app.template.extension.zalo.navigation.LiquidGlassNav.recreateAfterChange(context);
            };
            if (RestartPrompt.changedSince(restartSnapshot)) RestartPrompt.ask(context, darkMode, rebuildTabs);
            else rebuildTabs.run();
        });
        LinearLayout list = page.findViewById(android.R.id.content).findViewWithTag("nezumi-list");

        if (NezumiLog.hasApplied(Patch.RICH_TEXT_FORMATTING) || NezumiLog.hasApplied(Patch.CUSTOM_APP_ICON)
                || NezumiLog.hasApplied(Patch.LIQUID_GLASS_NAVIGATION_BAR)) {
            ZaloUi.addGroup(list, context, vietnamese ? "Thử nghiệm" : "Experiments", darkMode);
            if (NezumiLog.hasApplied(Patch.RICH_TEXT_FORMATTING)) {
                ZaloUi.toggleRow(list, context, vietnamese ? "Thanh định dạng văn bản" : "Text formatting toolbar",
                    "edit_text", prefs.getBoolean(NezumiPrefs.RICH_TEXT, true), darkMode,
                    (button, checked) -> prefs.edit().putBoolean(NezumiPrefs.RICH_TEXT, checked).apply());
            }
            if (NezumiLog.hasApplied(Patch.CUSTOM_APP_ICON)) {
                list.addView(app.template.extension.zalo.appearance.AppIconPage.settingsRow(context, darkMode, vietnamese));
            }
            if (NezumiLog.hasApplied(Patch.LIQUID_GLASS_NAVIGATION_BAR)) {
                ZaloUi.toggleRow(list, context, vietnamese ? "Thanh điều hướng kính lỏng" : "Liquid glass navigation bar",
                    "magic_stick", prefs.getBoolean(NezumiPrefs.LIQUID_GLASS_NAV, true), darkMode, (button, checked) -> {
                        if (prefs.getBoolean(NezumiPrefs.LIQUID_GLASS_NAV, true) == checked) return;
                        prefs.edit().putBoolean(NezumiPrefs.LIQUID_GLASS_NAV, checked).apply();
                        liquidGlassChanged[0] = true;
                    });
                View customize = ZaloUi.row(context, vietnamese ? "Tùy chỉnh kính lỏng" : "Customize liquid glass",
                    ZaloUi.gearIcon(context), true, darkMode, null);
                customize.setOnClickListener(view -> {
                    if (prefs.getBoolean(NezumiPrefs.LIQUID_GLASS_NAV, true)) {
                        app.template.extension.zalo.navigation.LiquidGlassDialog.show(context, darkMode, vietnamese, () -> {});
                    }
                });
                list.addView(customize);
            }
        }

        if ((features & FEATURE_ZELDRIS) != 0) {
            ZaloUi.addGroup(list, context, vietnamese ? "Điều hướng và thông báo" : "Navigation and notifications", darkMode);
            app.zeldrisho.zalo.extension.ZeldrisSettingsContent.build(list, (features & FEATURE_DISCOVERY) != 0);
        }
        if (RestartPrompt.anyPending()) {
            list.addView(ZaloUi.banner(context,
                vietnamese ? "Một số thay đổi cần khởi động lại Zalo để áp dụng." : "Some changes need a Zalo restart to apply.",
                vietnamese ? "Khởi động lại" : "Restart", darkMode, () -> RestartPrompt.restart(context)));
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
        if ((features & FEATURE_RECALLED_MESSAGES) != 0) {
            ZaloUi.toggleRow(list, context, recalledMessagesLabel, "recall",
                prefs.getBoolean(NezumiPrefs.KEEP_RECALLED_MESSAGES, false), darkMode,
                (button, checked) -> {
                prefs.edit().putBoolean(NezumiPrefs.KEEP_RECALLED_MESSAGES, checked).apply();
                NezumiLog.i(Patch.KEEP_RECALLED_MESSAGES, "NezumiSettingsPage", "setting keep_recalled_messages=" + checked);
            });
        }
        if ((features & FEATURE_DISCOVERY) != 0) {
            ZaloUi.addGroup(list, context, vietnamese ? "Điều hướng" : "Navigation", darkMode);
            boolean zeldris = (features & FEATURE_ZELDRIS) != 0;
            boolean hidden = prefs.getBoolean(NezumiPrefs.HIDE_DISCOVERY, true)
                || (zeldris && app.zeldrisho.zalo.extension.ZeldrisSettings.isDiscoveryHidden(context));
            ZaloUi.toggleRow(list, context, discoveryLabel, "grid_view", hidden, darkMode,
                (button, checked) -> {
                    prefs.edit().putBoolean(NezumiPrefs.HIDE_DISCOVERY, checked).apply();
                    if (zeldris) app.zeldrisho.zalo.extension.ZeldrisSettings.setDiscoveryHidden(context, checked);
                    discoveryChanged[0] = true;
                });
        }
        if ((features & FEATURE_CUSTOM_FONT) != 0) {
            ZaloUi.addGroup(list, context, vietnamese ? "Giao diện" : "Appearance", darkMode);
            String fontTitle = vietnamese ? "Phông chữ tùy chọn" : "Custom font";
            View fontItem = ZaloUi.row(context, fontTitle, ZaloUi.zdsIcon(context, "edit_text", darkMode), true, darkMode, null);
            TextView fontLabel = ZaloUi.rowTitle(fontItem);
            Runnable updateFontLabel = () -> {
                String label = fontTitle + (CustomFont.isSelected(context) ? (vietnamese ? " (đã chọn)" : " (selected)") : "");
                boolean pending = RestartPrompt.isPending(CustomFont.FONT);
                String note = pending ? (vietnamese ? "Đang chờ khởi động lại" : "Waiting for restart")
                    : (vietnamese ? "Cần khởi động lại để áp dụng" : "Restart required to apply");
                addRowNote(fontLabel, label, note, pending ? (darkMode ? 0xFF3D8BFF : 0xFF0068FF)
                    : (darkMode ? 0xFFA3A9B1 : 0xFF6B7280));
            };
            updateFontLabel.run();
            fontItem.setOnClickListener(view -> {
                if (!CustomFont.pick(context, updateFontLabel)) {
                    Toast.makeText(context, vietnamese ? "Không thể mở trình chọn phông chữ" : "Cannot open font picker",
                        Toast.LENGTH_SHORT).show();
                }
            });
            list.addView(fontItem);
            View resetFont = ZaloUi.row(context, vietnamese ? "Dùng phông chữ mặc định" : "Restore default font",
                ZaloUi.zdsIcon(context, "auto_counter_clockwise", darkMode), false, darkMode, null);
            resetFont.setOnClickListener(view -> {
                CustomFont.reset(context);
                updateFontLabel.run();
            });
            list.addView(resetFont);
        }
        if ((features & FEATURE_CUSTOM_SOUNDS) != 0) {
            ZaloUi.addGroup(list, context, vietnamese ? "Âm thanh" : "Sounds", darkMode);
            addSoundRows(list, context, CustomSounds.NOTIFICATION, "notif",
                vietnamese ? "Âm báo tin nhắn" : "Notification sound", darkMode, vietnamese);
            addSoundRows(list, context, CustomSounds.RINGTONE, "call",
                vietnamese ? "Nhạc chuông cuộc gọi" : "Incoming-call ringtone", darkMode, vietnamese);
        }
        if ((features & (FEATURE_CALL_RECORDING | FEATURE_CALL_BACKGROUND)) != 0) {
            ZaloUi.addGroup(list, context, vietnamese ? "Cuộc gọi" : "Calls", darkMode);
        }
        if ((features & FEATURE_CONVERSATION_FOLDERS) != 0) {
            ZaloUi.addGroup(list, context, vietnamese ? "Hội thoại" : "Conversations", darkMode);
            ZaloUi.toggleRow(list, context,
                vietnamese ? "Tab hội thoại tùy chọn" : "Custom conversation tabs", "chat",
                app.template.extension.zalo.navigation.ConversationFolders.isEnabled(context), darkMode,
                (button, checked) -> app.template.extension.zalo.navigation.ConversationFolders.setEnabled(context, checked));
        }
        if ((features & FEATURE_AVATAR_COMET) != 0) {
            ZaloUi.toggleRow(list, context,
                vietnamese ? "Viền sao băng trong cuộc trò chuyện" : "Avatar comet in chats", "chat",
                prefs.getBoolean(ChatAvatarComet.ENABLED, true), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ChatAvatarComet.ENABLED, checked).apply());
            ZaloUi.toggleRow(list, context,
                vietnamese ? "Viền sao băng ở danh sách hội thoại" : "Avatar comet in chat list", "chat",
                prefs.getBoolean(ChatAvatarComet.LIST_ENABLED, true), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ChatAvatarComet.LIST_ENABLED, checked).apply());
            String label = vietnamese ? "Màu viền avatar" : "Avatar border color";
            String[] colors = vietnamese
                ? new String[] {"Bạc ánh xanh", "Xanh lam", "Champagne"}
                : new String[] {"Blue silver", "Blue", "Champagne"};
            View color = ZaloUi.row(context, label, ZaloUi.zdsIcon(context, "edit", darkMode),
                true, darkMode, null);
            color.setOnClickListener(view -> new android.app.AlertDialog.Builder(context)
                .setTitle(label)
                .setSingleChoiceItems(colors, prefs.getInt(ChatAvatarComet.COLOR, 0), (dialog, which) -> {
                    prefs.edit().putInt(ChatAvatarComet.COLOR, which).apply();
                    dialog.dismiss();
                })
                .setNegativeButton(vietnamese ? "Đóng" : "Close", null)
                .show());
            list.addView(color);
        }
        if ((features & FEATURE_CALL_BACKGROUND) != 0) {
            String callBackgroundLabel = vietnamese ? "Nền đen cho màn hình cuộc gọi" : "True-black call screen";
            String callBackgroundNote = vietnamese ? "Chỉ áp dụng khi dùng giao diện tối" : "Dark theme only";
            View callBackground = ZaloUi.toggleRow(list, context, callBackgroundLabel, "call",
                prefs.getBoolean(NezumiPrefs.TRUE_BLACK_CALL_SCREEN, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(NezumiPrefs.TRUE_BLACK_CALL_SCREEN, checked).apply());
            addRowNote(ZaloUi.rowTitle(callBackground), callBackgroundLabel, callBackgroundNote);
        }
        if ((features & FEATURE_BUG_LOG) != 0 && NezumiLog.isAvailable()) {
            addBugLogRows(list, context, darkMode, vietnamese);
        }
        ZaloUi.trimGroupDividers(list);
        ZenSupport.addRow(list, context, darkMode);
        page.show();
        page.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
    }

    private static void showRecordingSettings(Context context, boolean darkMode, boolean vietnamese) {
        Dialog page = ZaloUi.page(context, vietnamese ? "Bản ghi cuộc gọi" : "Call recordings", darkMode);
        LinearLayout list = page.findViewById(android.R.id.content).findViewWithTag("nezumi-list");
        SharedPreferences prefs = NezumiPrefs.of(context);
        View library = ZaloUi.row(context, vietnamese ? "Xem tất cả bản ghi" : "View all recordings",
            ZaloUi.zdsIcon(context, "grid_view", darkMode), true, darkMode, null);
        library.setOnClickListener(view -> {
            android.app.Activity activity = ZaloEnv.activityOf(context);
            if (activity != null) app.template.extension.zalo.call.RecordingLibrary.openAll(activity);
        });
        list.addView(library);
        View retention = ZaloUi.row(context,
            "Tự xóa bản ghi · " + app.template.extension.zalo.call.RecordingRetention.label(context),
            ZaloUi.zdsIcon(context, "call", darkMode), true, darkMode, null);
        retention.setOnClickListener(view -> {
            android.app.Activity activity = ZaloEnv.activityOf(context);
            if (activity != null) app.template.extension.zalo.call.RecordingRetention.choose(activity);
        });
        list.addView(retention);
        ZaloUi.toggleRow(list, context,
            vietnamese ? "Ghi âm cuộc gọi" : "Call recording", "call",
            prefs.getBoolean(NezumiPrefs.AUTO_CALL_RECORDING, true), darkMode,
            (button, checked) -> prefs.edit().putBoolean(NezumiPrefs.AUTO_CALL_RECORDING, checked).apply());
        View folder = ZaloUi.row(context, vietnamese ? "Chuyển bản ghi vào bộ nhớ riêng" : "Move recordings to private storage",
            ZaloUi.zdsIcon(context, "grid_view", darkMode), true, darkMode, null);
        View filename = ZaloUi.row(context, vietnamese ? "Mẫu tên file" : "Filename template",
            ZaloUi.zdsIcon(context, "edit", darkMode), true, darkMode, null);
        filename.setOnClickListener(view -> {
            android.widget.EditText input = new android.widget.EditText(context);
            input.setSingleLine(true);
            input.setFilters(new android.text.InputFilter[] {new android.text.InputFilter.LengthFilter(100)});
            input.setText(prefs.getString("recording_filename_template", "Cuoc_goi_{name}_{date}_{direction}"));
            new android.app.AlertDialog.Builder(context)
                .setTitle(vietnamese ? "Mẫu tên file ghi âm" : "Recording filename template")
                .setMessage("{name} · " + (vietnamese ? "tên liên hệ" : "contact name") + "\n{direction} · in/out\n{date} · yyyyMMdd_HHmmss")
                .setView(input)
                .setNegativeButton(vietnamese ? "Hủy" : "Cancel", null)
                .setNeutralButton(vietnamese ? "Mặc định" : "Reset",
                    (dialog, which) -> prefs.edit().remove("recording_filename_template").apply())
                .setPositiveButton(vietnamese ? "Lưu" : "Save", (dialog, which) ->
                    prefs.edit().putString("recording_filename_template", input.getText().toString().trim()).apply())
                .show();
        });
        list.addView(filename);
        folder.setOnClickListener(view -> {
            android.app.Activity activity = ZaloEnv.activityOf(context);
            if (activity != null) app.template.extension.zalo.call.RecordingMigration.confirm(activity);
        });
        list.addView(folder);
        ZenSupport.addRow(list, context, darkMode);
        page.show();
        page.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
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
        addRowNote(ZaloUi.rowTitle(detailed), detailedLabel, detailedNote);
        String offLabel = vietnamese ? "Tắt hoàn toàn log lỗi" : "Turn off bug log completely";
        String offNote = vietnamese ? "Không ghi lại gì, kể cả sự cố" : "Nothing is recorded, not even crashes";
        View off = ZaloUi.toggleRow(list, context, offLabel, "hide",
            NezumiLog.isOff(), darkMode, (button, checked) -> {
                if (NezumiLog.isOff() == checked) return;
                NezumiLog.setOff(context, checked);
            });
        addRowNote(ZaloUi.rowTitle(off), offLabel, offNote);
        String exportTitle = vietnamese ? "Xuất log Zen" : "Export Zen log";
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

    /** Shows {@code note} as a smaller second line under a row title. */
    private static void addRowNote(TextView title, String label, String note) {
        addRowNote(title, label, note, 0);
    }

    /** As above, with the note drawn in {@code noteColor} (0 keeps the title colour). */
    private static void addRowNote(TextView title, String label, String note, int noteColor) {
        SpannableString text = new SpannableString(label + "\n" + note);
        text.setSpan(new RelativeSizeSpan(0.8f), label.length() + 1, text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        if (noteColor != 0) {
            text.setSpan(new ForegroundColorSpan(noteColor), label.length() + 1, text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        title.setSingleLine(false);
        title.setMaxLines(2);
        title.setText(text);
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
        Runnable update = () -> text.setText(title + (CustomSounds.isSelected(context, kind)
            ? (vietnamese ? " (đã chọn)" : " (selected)") : ""));
        update.run();
        item.setOnClickListener(view -> {
            if (!CustomSounds.pick(context, kind, update)) {
                Toast.makeText(context, vietnamese ? "Không thể mở trình chọn âm thanh"
                    : "Cannot open audio picker", Toast.LENGTH_SHORT).show();
            }
        });
        list.addView(item);
        View reset = ZaloUi.row(context, vietnamese ? "Khôi phục: " + title : "Restore: " + title,
            ZaloUi.zdsIcon(context, "auto_counter_clockwise", darkMode), false, darkMode, null);
        reset.setOnClickListener(view -> {
            CustomSounds.reset(context, kind);
            update.run();
        });
        list.addView(reset);
    }
}
