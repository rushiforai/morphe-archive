package app.aqua.extension.zalo.settings;

import android.app.Activity;
import app.aqua.extension.zalo.backup.DriveConnection;
import android.app.Dialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import app.aqua.extension.glass.GlassPreviewPanel;
import app.aqua.extension.zalo.call.CallRecorder;
import app.aqua.extension.zalo.chat.OnlineStatus;
import app.aqua.extension.zalo.messages.MessagesTab;
import app.aqua.extension.zalo.shared.ZaloEnv;
import app.aqua.extension.zalo.ui.FoldableLayout;
import app.aqua.extension.zalo.ui.LiquidGlassNavBar;
import app.aqua.extension.zalo.ui.ZaloAppIconSwitcher;
import app.aqua.extension.zalo.ui.ZaloUi;
import app.aqua.extension.zalo.update.PatchUpdateChecker;

/**
 * Adds a single native-styled "Aqua Settings" preference entry inside Zalo's Settings
 * screen. Tapping it opens a dedicated full-screen settings page containing all Aqua options.
 */
public final class AquaSettingsPage {
    private static final String TAG = "AquaSettingsPage";

    private AquaSettingsPage() { }

    static final int FEATURE_REACTION = 1;
    static final int FEATURE_READ_RECEIPTS = 1 << 1;
    static final int FEATURE_ONLINE_STATUS = 1 << 2;
    static final int FEATURE_CONVERSATION_PROTECTION = 1 << 3;
    static final int FEATURE_RECALLED_MESSAGES = 1 << 4;
    static final int FEATURE_FEED_ADS = 1 << 5;
    static final int FEATURE_MESSAGE_ADS = 1 << 6;
    static final int FEATURE_VIDEO_ADS = 1 << 7;
    static final int FEATURE_LIQUID_GLASS_NAV_BAR = 1 << 8;
    static final int FEATURE_ORIGINAL_PHOTOS = 1 << 9;
    static final int FEATURE_TYPING_INDICATOR = 1 << 10;
    static final int FEATURE_CALL_CONFIRMATION = 1 << 11;
    static final int FEATURE_HIDE_TABS = 1 << 12;
    static final int FEATURE_DISABLE_UPDATE_POPUPS = 1 << 13;
    static final int FEATURE_PATCH_UPDATES = 1 << 14;
    static final int FEATURE_CHAT_PREVIEW = 1 << 15;
    static final int FEATURE_ZCLOUD = 1 << 16;
    static final int FEATURE_ZSTYLE = 1 << 17;
    static final int FEATURE_FOLDABLE_TWO_COLUMN = 1 << 18;
    static final int FEATURE_APP_ICON = 1 << 19;
    static final int FEATURE_CALL_RECORDING = 1 << 20;
    static final int FEATURE_DRIVE_BACKUP = 1 << 21;

    static void attach(View root, View anchor, int feature) {
        try {
            attachInternal(root, anchor, feature);
        } catch (Throwable failure) {
            Log.e(TAG, "Failed to attach Aqua settings", failure);
        }
    }

    private static void attachInternal(View root, View anchor, int feature) {
        if (root == null || anchor == null || !(anchor.getParent() instanceof ViewGroup)) return;
        ViewGroup parent = (ViewGroup) anchor.getParent();
        Context context = anchor.getContext();
        for (int index = 0; index < parent.getChildCount(); index++) {
            Object tag = parent.getChildAt(index).getTag();
            if (tag instanceof InlineState) {
                InlineState state = (InlineState) tag;
                if ((state.features & feature) == 0) {
                    state.features |= feature;
                    populateEntry(context, state);
                }
                return;
            }
        }

        boolean darkMode = ZaloUi.isDarkMode(context, anchor);
        int titleId = context.getResources().getIdentifier("list_title", "id", context.getPackageName());
        View title = titleId == 0 ? null : anchor.findViewById(titleId);
        TextView nativeTitle = title instanceof TextView ? (TextView) title : null;
        int dividerId = context.getResources().getIdentifier("list_divider", "id", context.getPackageName());
        View anchorDivider = dividerId == 0 ? null : anchor.findViewById(dividerId);

        int insertIndex = parent.indexOfChild(anchor) + 1;
        boolean needsBottomSpacer = hasFollowingRow(parent, insertIndex);

        LinearLayout section = new LinearLayout(context);
        section.setOrientation(LinearLayout.VERTICAL);
        section.setLayoutParams(new ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        InlineState state = new InlineState(feature, section, darkMode, nativeTitle, anchorDivider, needsBottomSpacer);
        section.setTag(state);
        parent.addView(section, insertIndex);
        populateEntry(context, state);
    }

    private static boolean hasFollowingRow(ViewGroup parent, int startIndex) {
        for (int index = startIndex; index < parent.getChildCount(); index++) {
            View sibling = parent.getChildAt(index);
            if (sibling.getVisibility() == View.GONE) continue;
            return sibling instanceof ViewGroup;
        }
        return false;
    }

    private static final class InlineState {
        private int features;
        private final LinearLayout section;
        private final boolean darkMode;
        private final TextView nativeTitle;
        private final View anchorDivider;
        private final boolean needsBottomSpacer;
        private Dialog activeDialog;

        private InlineState(int features, LinearLayout section, boolean darkMode, TextView nativeTitle,
                            View anchorDivider, boolean needsBottomSpacer) {
            this.features = features;
            this.section = section;
            this.darkMode = darkMode;
            this.nativeTitle = nativeTitle;
            this.anchorDivider = anchorDivider;
            this.needsBottomSpacer = needsBottomSpacer;
        }
    }

    /** Renders a single preference entry inside Zalo's root Settings screen. */
    private static void populateEntry(Context context, InlineState state) {
        LinearLayout container = state.section;
        container.removeAllViews();

        int features = state.features;
        boolean onlineVisible = (features & FEATURE_ONLINE_STATUS) != 0 && OnlineStatus.isOnlinePatchAvailable();
        boolean hasOtherFeatures = (features & ~FEATURE_ONLINE_STATUS) != 0;
        if (!onlineVisible && !hasOtherFeatures) {
            container.setVisibility(View.GONE);
            return;
        }

        container.setVisibility(View.VISIBLE);
        if (state.anchorDivider != null) {
            state.anchorDivider.post(() -> state.anchorDivider.setVisibility(View.GONE));
        }

        boolean darkMode = state.darkMode;
        boolean vietnamese = ZaloEnv.isVietnamese(context);
        String entryTitle = vietnamese ? "Cài đặt Aqua" : "Aqua Settings";

        ZaloUi.addSectionSpacer(container, context, darkMode);
        ZaloUi.navigationRow(
            container, context, entryTitle, "tune", darkMode, state.nativeTitle,
            view -> openSettingsScreen(view.getContext(), state)
        );
        if (state.needsBottomSpacer) {
            ZaloUi.addSectionSpacer(container, context, darkMode);
        }
        ZaloUi.trimGroupDividers(container);
    }

    /** Opens a dedicated full-screen settings page styled like Zalo's sub-settings screens. */
    private static void openSettingsScreen(Context context, InlineState state) {
        try {
            if (state.activeDialog != null && state.activeDialog.isShowing()) return;
            Activity activity = ZaloEnv.activityOf(context);
            Context dialogContext = activity != null ? activity : context;
            boolean darkMode = state.darkMode;
            boolean vietnamese = ZaloEnv.isVietnamese(dialogContext);

            Dialog dialog = new Dialog(dialogContext, android.R.style.Theme_DeviceDefault_NoActionBar);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

            int sectionBg = darkMode ? 0xFF000000 : 0xFFF0F1F2;
            int surface = sectionBg;
            int titleColor = darkMode ? 0xE6FFFFFF : 0xE6000000;

            LinearLayout root = new LinearLayout(dialogContext);
            root.setOrientation(LinearLayout.VERTICAL);
            root.setBackgroundColor(sectionBg);
            root.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            ));

            // Top App Bar (seamless ColorOS 17 style with floating circular back button)
            LinearLayout headerHost = new LinearLayout(dialogContext);
            headerHost.setOrientation(LinearLayout.VERTICAL);
            headerHost.setBackgroundColor(surface);

            LinearLayout appBar = new LinearLayout(dialogContext);
            appBar.setOrientation(LinearLayout.HORIZONTAL);
            appBar.setGravity(Gravity.CENTER_VERTICAL);
            appBar.setPadding(ZaloUi.dp(dialogContext, 16), ZaloUi.dp(dialogContext, 8), ZaloUi.dp(dialogContext, 16), ZaloUi.dp(dialogContext, 8));

            FrameLayout backButton = new FrameLayout(dialogContext);
            android.graphics.drawable.GradientDrawable circleBg = new android.graphics.drawable.GradientDrawable();
            circleBg.setShape(android.graphics.drawable.GradientDrawable.OVAL);
            circleBg.setColor(darkMode ? 0xFF202022 : 0xFFFFFFFF);
            backButton.setBackground(circleBg);
            backButton.setContentDescription(vietnamese ? "Quay lại" : "Back");
            backButton.setOnClickListener(v -> dialog.dismiss());

            Drawable backDrawable = ZaloUi.zdsIconTinted(dialogContext, "arrow_left", titleColor);
            if (backDrawable != null) {
                View iconView = new View(dialogContext);
                iconView.setBackground(backDrawable);
                FrameLayout.LayoutParams iconLp = new FrameLayout.LayoutParams(
                    ZaloUi.dp(dialogContext, 22), ZaloUi.dp(dialogContext, 22), Gravity.CENTER);
                backButton.addView(iconView, iconLp);
            } else {
                TextView fallbackBack = ZaloUi.label(dialogContext, "←", darkMode);
                fallbackBack.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
                fallbackBack.setGravity(Gravity.CENTER);
                backButton.addView(fallbackBack, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            }
            LinearLayout.LayoutParams backLp = new LinearLayout.LayoutParams(
                ZaloUi.dp(dialogContext, 42), ZaloUi.dp(dialogContext, 42));
            backLp.rightMargin = ZaloUi.dp(dialogContext, 12);
            appBar.addView(backButton, backLp);

            TextView headerTitle = ZaloUi.label(
                dialogContext,
                vietnamese ? "Cài đặt Aqua" : "Aqua Settings",
                darkMode
            );
            headerTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 21);
            headerTitle.setTypeface(headerTitle.getTypeface(), Typeface.BOLD);
            headerTitle.setTextColor(titleColor);
            appBar.addView(headerTitle, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));

            headerHost.addView(appBar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ZaloUi.dp(dialogContext, 58)));

            root.addView(headerHost, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            // Scrollable settings list
            ScrollView scroll = new ScrollView(dialogContext);
            scroll.setFillViewport(true);
            scroll.setClipToPadding(false);
            scroll.setBackgroundColor(sectionBg);

            LinearLayout list = new LinearLayout(dialogContext);
            list.setOrientation(LinearLayout.VERTICAL);
            list.setBackgroundColor(sectionBg);
            populateSettingsList(dialogContext, list, state);

            scroll.addView(list, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            root.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));

            // Respect status bar and navigation bar insets
            root.setOnApplyWindowInsetsListener((view, insets) -> {
                int top;
                int bottom;
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    android.graphics.Insets sys = insets.getInsets(WindowInsets.Type.systemBars());
                    top = sys.top;
                    bottom = sys.bottom;
                } else {
                    top = insets.getSystemWindowInsetTop();
                    bottom = insets.getSystemWindowInsetBottom();
                }
                headerHost.setPadding(0, top, 0, 0);
                scroll.setPadding(0, 0, 0, bottom + ZaloUi.dp(dialogContext, 16));
                return insets;
            });

            dialog.setContentView(root);
            Window window = dialog.getWindow();
            if (window != null) {
                window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
                window.setBackgroundDrawable(new ColorDrawable(sectionBg));
                window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
                window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
                window.setStatusBarColor(surface);
                window.setNavigationBarColor(sectionBg);
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    window.setDecorFitsSystemWindows(false);
                    WindowInsetsController controller = window.getInsetsController();
                    if (controller != null) {
                        int lightFlags = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                            | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                        controller.setSystemBarsAppearance(darkMode ? 0 : lightFlags, lightFlags);
                    }
                } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !darkMode) {
                    View decor = window.getDecorView();
                    int flags = decor.getSystemUiVisibility() | View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
                    }
                    decor.setSystemUiVisibility(flags);
                }
            }

            dialog.setOnDismissListener(d -> {
                if (state.activeDialog == d) state.activeDialog = null;
            });
            state.activeDialog = dialog;
            dialog.show();
            root.requestApplyInsets();
        } catch (Throwable failure) {
            Log.e(TAG, "Failed to open Aqua settings screen", failure);
        }
    }

    private static void populateSettingsList(Context context, LinearLayout list, InlineState state) {
        int features = state.features;
        boolean darkMode = state.darkMode;
        TextView nativeTitle = state.nativeTitle;
        boolean vietnamese = ZaloEnv.isVietnamese(context);
        SharedPreferences prefs = AquaPrefs.of(context);

        boolean onlineVisible = (features & FEATURE_ONLINE_STATUS) != 0 && OnlineStatus.isOnlinePatchAvailable();
        boolean hasPrivacy = onlineVisible
            || (features & (FEATURE_READ_RECEIPTS | FEATURE_TYPING_INDICATOR
                | FEATURE_CONVERSATION_PROTECTION | FEATURE_RECALLED_MESSAGES)) != 0;
        boolean hasChatMedia = (features & (FEATURE_CHAT_PREVIEW | FEATURE_CALL_CONFIRMATION
            | FEATURE_CALL_RECORDING | FEATURE_REACTION | FEATURE_ORIGINAL_PHOTOS)) != 0;
        boolean hasAds = (features & (FEATURE_FEED_ADS | FEATURE_VIDEO_ADS | FEATURE_MESSAGE_ADS)) != 0;
        boolean hasUnlocked = (features & (FEATURE_ZCLOUD | FEATURE_ZSTYLE)) != 0;
        boolean hasAppearance = (features & (FEATURE_LIQUID_GLASS_NAV_BAR | FEATURE_HIDE_TABS
            | FEATURE_FOLDABLE_TWO_COLUMN | FEATURE_APP_ICON)) != 0;
        boolean hasUpdates = (features & (FEATURE_DISABLE_UPDATE_POPUPS | FEATURE_PATCH_UPDATES)) != 0;

        boolean firstGroup = true;

        if (hasPrivacy) {
            ZaloUi.addGroup(list, context, vietnamese ? "Quyền riêng tư" : "Privacy", darkMode, !firstGroup);
            firstGroup = false;

            if (onlineVisible) {
                String onlineLabel = vietnamese ? "Ẩn trạng thái hoạt động" : "Hide activity status";
                ZaloUi.toggleRow(
                    list, context, onlineLabel, "user_status",
                    prefs.getBoolean(AquaPrefs.HIDE_ONLINE_STATUS, AquaPrefs.DEFAULT_HIDE_ONLINE_STATUS),
                    darkMode, nativeTitle,
                    (button, checked) -> {
                        if (prefs.getBoolean(AquaPrefs.HIDE_ONLINE_STATUS, AquaPrefs.DEFAULT_HIDE_ONLINE_STATUS) == checked) {
                            return;
                        }
                        boolean originalSharing = OnlineStatus.originalOnlineSharing();
                        boolean hasSavedSharing = prefs.contains(AquaPrefs.SAVED_ONLINE_SHARING);
                        boolean savedSharing = hasSavedSharing
                            ? prefs.getBoolean(AquaPrefs.SAVED_ONLINE_SHARING, true) : originalSharing;
                        prefs.edit().putBoolean(AquaPrefs.HIDE_ONLINE_STATUS, checked).apply();
                        try {
                            if (checked) {
                                if (!hasSavedSharing) {
                                    prefs.edit().putBoolean(AquaPrefs.SAVED_ONLINE_SHARING, originalSharing).apply();
                                }
                                OnlineStatus.applyOriginalOnlineSharing(false);
                            } else {
                                OnlineStatus.applyOriginalOnlineSharing(savedSharing);
                                prefs.edit().remove(AquaPrefs.SAVED_ONLINE_SHARING).apply();
                            }
                            OnlineStatus.publishOnlineState(103);
                        } catch (LinkageError | RuntimeException failure) {
                            Log.e(TAG, "Online status toggle failed, reverted", failure);
                            try {
                                OnlineStatus.applyOriginalOnlineSharing(originalSharing);
                            } catch (LinkageError | RuntimeException ignored) {
                                // Best effort revert.
                            }
                            prefs.edit().putBoolean(AquaPrefs.HIDE_ONLINE_STATUS, !checked).apply();
                            button.setChecked(!checked);
                            Toast.makeText(
                                context,
                                vietnamese ? "Không thể cập nhật trạng thái kết nối" : "Unable to update connection status",
                                Toast.LENGTH_SHORT
                            ).show();
                        }
                    }
                );
            }

            if ((features & FEATURE_READ_RECEIPTS) != 0) {
                String readLabel = vietnamese ? "Ẩn trạng thái đã xem" : "Hide read receipts";
                String markAsReadLabel = vietnamese ? "Hiện nút Đánh dấu đã xem" : "Show Mark as read button";
                LinearLayout readGroup = ZaloUi.linkedRows(list, context, darkMode);
                View[] markAsReadItem = { null };
                boolean hideRead = prefs.getBoolean(AquaPrefs.HIDE_READ_RECEIPTS, AquaPrefs.DEFAULT_HIDE_READ_RECEIPTS);
                ZaloUi.toggleRow(
                    readGroup, context, readLabel, "read_message", hideRead, darkMode, nativeTitle,
                    (button, checked) -> {
                        prefs.edit().putBoolean(AquaPrefs.HIDE_READ_RECEIPTS, checked).apply();
                        if (markAsReadItem[0] != null) ZaloUi.setChildRowVisible(list, markAsReadItem[0], checked, true);
                    }
                );
                markAsReadItem[0] = ZaloUi.toggleRow(
                    readGroup, context, markAsReadLabel, "bubble_multiselect",
                    prefs.getBoolean(AquaPrefs.SHOW_MARK_AS_READ_BUTTON, AquaPrefs.DEFAULT_SHOW_MARK_AS_READ_BUTTON),
                    darkMode, nativeTitle,
                    (button, checked) -> prefs.edit().putBoolean(AquaPrefs.SHOW_MARK_AS_READ_BUTTON, checked).apply()
                );
                markAsReadItem[0].setVisibility(hideRead ? View.VISIBLE : View.GONE);
            }

            if ((features & FEATURE_TYPING_INDICATOR) != 0) {
                String typingLabel = vietnamese ? "Ẩn trạng thái đang soạn tin..." : "Hide typing indicator";
                ZaloUi.toggleRow(
                    list, context, typingLabel, "edit_text",
                    prefs.getBoolean(
                        AquaPrefs.HIDE_TYPING_INDICATOR,
                        AquaPrefs.DEFAULT_HIDE_TYPING_INDICATOR
                    ),
                    darkMode, nativeTitle,
                    (button, checked) -> prefs.edit().putBoolean(AquaPrefs.HIDE_TYPING_INDICATOR, checked).apply()
                );
            }

            if ((features & FEATURE_CONVERSATION_PROTECTION) != 0) {
                String protectionLabel = vietnamese ? "Gỡ giới hạn hội thoại được bảo vệ" : "Bypass conversation protection";
                ZaloUi.toggleRow(
                    list, context, protectionLabel, "shield",
                    prefs.getBoolean(
                        AquaPrefs.BYPASS_CONVERSATION_PROTECTION,
                        AquaPrefs.DEFAULT_BYPASS_CONVERSATION_PROTECTION
                    ),
                    darkMode, nativeTitle,
                    (button, checked) -> prefs.edit().putBoolean(AquaPrefs.BYPASS_CONVERSATION_PROTECTION, checked).apply()
                );
            }

            if ((features & FEATURE_RECALLED_MESSAGES) != 0) {
                String recalledLabel = vietnamese ? "Giữ & khôi phục tin nhắn đã thu hồi" : "Keep & restore recalled messages";
                ZaloUi.toggleRow(
                    list, context, recalledLabel, "recall",
                    prefs.getBoolean(AquaPrefs.KEEP_RECALLED_MESSAGES, AquaPrefs.DEFAULT_KEEP_RECALLED_MESSAGES),
                    darkMode, nativeTitle,
                    (button, checked) -> prefs.edit().putBoolean(AquaPrefs.KEEP_RECALLED_MESSAGES, checked).apply()
                );
            }
        }

        if (hasChatMedia) {
            ZaloUi.addGroup(list, context, vietnamese ? "Trò chuyện & Ảnh" : "Chat & Media", darkMode, !firstGroup);
            firstGroup = false;

            if ((features & FEATURE_CHAT_PREVIEW) != 0) {
                String chatPreviewLabel = vietnamese
                    ? "Xem trước đoạn chat khi nhấn giữ"
                    : "Preview chat on long press";
                ZaloUi.toggleRow(
                    list, context, chatPreviewLabel, "chat_view",
                    prefs.getBoolean(
                        AquaPrefs.PREVIEW_CHAT_ON_LONG_PRESS,
                        AquaPrefs.DEFAULT_PREVIEW_CHAT_ON_LONG_PRESS
                    ),
                    darkMode, nativeTitle,
                    (button, checked) -> prefs.edit().putBoolean(AquaPrefs.PREVIEW_CHAT_ON_LONG_PRESS, checked).apply()
                );
            }

            if ((features & FEATURE_CALL_CONFIRMATION) != 0) {
                String callConfirmLabel = vietnamese
                    ? "Xác nhận trước khi gọi thoại / video"
                    : "Confirm before voice / video calls";
                ZaloUi.toggleRow(
                    list, context, callConfirmLabel, "call",
                    prefs.getBoolean(
                        AquaPrefs.CONFIRM_BEFORE_CALLING,
                        AquaPrefs.DEFAULT_CONFIRM_BEFORE_CALLING
                    ),
                    darkMode, nativeTitle,
                    (button, checked) -> prefs.edit().putBoolean(AquaPrefs.CONFIRM_BEFORE_CALLING, checked).apply()
                );
            }

            if ((features & FEATURE_REACTION) != 0) {
                String reactionLabel = vietnamese ? "Mở khóa biểu tượng cảm xúc" : "Unlock reaction icons";
                ZaloUi.toggleRow(
                    list, context, reactionLabel, "face_smile",
                    prefs.getBoolean(AquaPrefs.REACTION, AquaPrefs.DEFAULT_REACTION),
                    darkMode, nativeTitle,
                    (button, checked) -> prefs.edit().putBoolean(AquaPrefs.REACTION, checked).apply()
                );
            }

            if ((features & FEATURE_ORIGINAL_PHOTOS) != 0) {
                String originalPhotosLabel = vietnamese ? "Mở khóa gửi ảnh chất lượng gốc" : "Unlock original quality photos";
                ZaloUi.toggleRow(
                    list, context, originalPhotosLabel, "photo",
                    prefs.getBoolean(
                        AquaPrefs.UNLOCK_ORIGINAL_PHOTOS,
                        AquaPrefs.DEFAULT_UNLOCK_ORIGINAL_PHOTOS
                    ),
                    darkMode, nativeTitle,
                    (button, checked) -> prefs.edit().putBoolean(AquaPrefs.UNLOCK_ORIGINAL_PHOTOS, checked).apply()
                );
            }

            if ((features & FEATURE_CALL_RECORDING) != 0) {
                ZaloUi.toggleRow(
                    list, context,
                    vietnamese ? "Ghi âm cuộc gọi" : "Call recording",
                    "call",
                    prefs.getBoolean(AquaPrefs.CALL_RECORDING_ENABLED, AquaPrefs.DEFAULT_CALL_RECORDING_ENABLED),
                    darkMode, nativeTitle,
                    (button, checked) -> prefs.edit().putBoolean(AquaPrefs.CALL_RECORDING_ENABLED, checked).apply()
                );
                ZaloUi.toggleRow(
                    list, context,
                    vietnamese ? "Tự động ghi âm khi có cuộc gọi" : "Auto-record calls",
                    "call",
                    prefs.getBoolean(AquaPrefs.CALL_RECORDING_AUTO, AquaPrefs.DEFAULT_CALL_RECORDING_AUTO),
                    darkMode, nativeTitle,
                    (button, checked) -> prefs.edit().putBoolean(AquaPrefs.CALL_RECORDING_AUTO, checked).apply()
                );
                ZaloUi.optionRow(
                    list, context,
                    vietnamese ? "Định dạng ghi âm" : "Recording format",
                    "tune",
                    new String[]{"AAC (.m4a)", "Opus (.ogg)"},
                    prefs.getInt(AquaPrefs.CALL_RECORDING_FORMAT, AquaPrefs.DEFAULT_CALL_RECORDING_FORMAT),
                    darkMode, nativeTitle,
                    selected -> prefs.edit().putInt(AquaPrefs.CALL_RECORDING_FORMAT, selected).apply()
                );
                final int[] bitrates = {64, 96, 128, 192};
                int currentBitrate = prefs.getInt(AquaPrefs.CALL_RECORDING_BITRATE, AquaPrefs.DEFAULT_CALL_RECORDING_BITRATE);
                int bitrateIdx = 2;
                for (int i = 0; i < bitrates.length; i++) {
                    if (bitrates[i] == currentBitrate) bitrateIdx = i;
                }
                ZaloUi.optionRow(
                    list, context,
                    vietnamese ? "Chất lượng âm thanh (bitrate)" : "Audio bitrate",
                    "tune",
                    new String[]{"64 kbps", "96 kbps", "128 kbps", "192 kbps"},
                    bitrateIdx,
                    darkMode, nativeTitle,
                    selected -> prefs.edit().putInt(AquaPrefs.CALL_RECORDING_BITRATE, bitrates[selected]).apply()
                );
                ZaloUi.navigationRow(
                    list, context,
                    vietnamese ? "Ghi âm và Ghi chú (Quản lý bản ghi)" : "Call recordings manager",
                    "download",
                    darkMode, nativeTitle,
                    view -> {
                        Activity act = ZaloEnv.activityOf(view.getContext());
                        if (act != null) CallRecorder.showRecordingsDialog(act, darkMode, vietnamese);
                    }
                );
            }
        }

        if ((features & FEATURE_DRIVE_BACKUP) != 0) {
            ZaloUi.addGroup(list, context, vietnamese ? "Sao lưu ảnh Google Drive" : "Google Drive photo backup",
                darkMode, !firstGroup);
            firstGroup = false;
            ZaloUi.optionRow(list, context, "microG", "tune",
                new String[]{vietnamese ? "Tự động" : "Automatic", "Morphe MicroG 8+", "microG-RE 7.6"},
                DriveConnection.mode(context), darkMode, nativeTitle,
                selected -> DriveConnection.select(context, selected, vietnamese));
            ZaloUi.navigationRow(list, context,
                vietnamese ? "Trạng thái kết nối Drive" : "Drive connection status", "download",
                darkMode, nativeTitle, view -> {
                    Activity act = ZaloEnv.activityOf(view.getContext());
                    if (act != null) DriveConnection.show(act, vietnamese);
                });
        }

        if (hasUnlocked) {
            ZaloUi.addGroup(list, context, vietnamese ? "Mở khóa tính năng" : "Unlocked Features", darkMode, !firstGroup);
            firstGroup = false;

            if ((features & FEATURE_ZCLOUD) != 0) {
                ZaloUi.toggleRow(
                    list, context,
                    vietnamese ? "Unlock zCloud (không tăng dung lượng server)" : "Unlock zCloud (client-side features)",
                    "magic_stick",
                    prefs.getBoolean(AquaPrefs.UNLOCK_ZCLOUD, AquaPrefs.DEFAULT_UNLOCK_ZCLOUD),
                    darkMode, nativeTitle,
                    (button, checked) -> {
                        prefs.edit().putBoolean(AquaPrefs.UNLOCK_ZCLOUD, checked).apply();
                        Toast.makeText(
                            context,
                            vietnamese ? "Khởi động lại Zalo để áp dụng zCloud" : "Restart Zalo to apply zCloud",
                            Toast.LENGTH_SHORT
                        ).show();
                    }
                );
            }

            if ((features & FEATURE_ZSTYLE) != 0) {
                ZaloUi.toggleRow(
                    list, context,
                    vietnamese ? "Unlock zStyle (không gồm tùy biến hồ sơ server)" : "Unlock zStyle (client-side features)",
                    "magic_stick",
                    prefs.getBoolean(AquaPrefs.UNLOCK_ZSTYLE, AquaPrefs.DEFAULT_UNLOCK_ZSTYLE),
                    darkMode, nativeTitle,
                    (button, checked) -> {
                        prefs.edit().putBoolean(AquaPrefs.UNLOCK_ZSTYLE, checked).apply();
                        Toast.makeText(
                            context,
                            vietnamese ? "Khởi động lại Zalo để áp dụng zStyle" : "Restart Zalo to apply zStyle",
                            Toast.LENGTH_SHORT
                        ).show();
                    }
                );
            }
        }

        if (hasAds) {
            ZaloUi.addGroup(list, context, vietnamese ? "Chặn quảng cáo" : "Ad Blocker", darkMode, !firstGroup);
            firstGroup = false;

            if ((features & FEATURE_FEED_ADS) != 0) {
                String feedAdsLabel = vietnamese ? "Ẩn quảng cáo Bảng tin" : "Hide feed ads";
                ZaloUi.toggleRow(
                    list, context, feedAdsLabel, "new_feed",
                    prefs.getBoolean(AquaPrefs.HIDE_FEED_ADS, AquaPrefs.DEFAULT_HIDE_FEED_ADS),
                    darkMode, nativeTitle,
                    (button, checked) -> prefs.edit().putBoolean(AquaPrefs.HIDE_FEED_ADS, checked).apply()
                );
            }

            if ((features & FEATURE_VIDEO_ADS) != 0) {
                String videoAdsLabel = vietnamese ? "Ẩn quảng cáo Zalo Video" : "Hide Zalo Video ads";
                ZaloUi.toggleRow(
                    list, context, videoAdsLabel, "video",
                    prefs.getBoolean(AquaPrefs.HIDE_ZALO_VIDEO_ADS, AquaPrefs.DEFAULT_HIDE_ZALO_VIDEO_ADS),
                    darkMode, nativeTitle,
                    (button, checked) -> prefs.edit().putBoolean(AquaPrefs.HIDE_ZALO_VIDEO_ADS, checked).apply()
                );
            }

            if ((features & FEATURE_MESSAGE_ADS) != 0) {
                String messageAdsLabel = vietnamese ? "Ẩn quảng cáo trong Tin nhắn" : "Hide ads in Messages";
                ZaloUi.toggleRow(
                    list, context, messageAdsLabel, "chat_block",
                    prefs.getBoolean(AquaPrefs.HIDE_MESSAGE_ADS, AquaPrefs.DEFAULT_HIDE_MESSAGE_ADS),
                    darkMode, nativeTitle,
                    (button, checked) -> {
                        prefs.edit().putBoolean(AquaPrefs.HIDE_MESSAGE_ADS, checked).apply();
                        MessagesTab.refreshList();
                    }
                );
            }
        }

        if (hasAppearance) {
            ZaloUi.addGroup(list, context, vietnamese ? "Giao diện" : "Appearance", darkMode, !firstGroup);
            firstGroup = false;

            if ((features & FEATURE_LIQUID_GLASS_NAV_BAR) != 0) {
                final GlassPreviewPanel.Controller[] previewCtrl = new GlassPreviewPanel.Controller[1];
                String liquidGlassLabel = vietnamese ? "Thanh điều hướng kính lỏng" : "Liquid Glass navigation bar";
                ZaloUi.toggleRow(
                    list, context, liquidGlassLabel, "magic_stick",
                    prefs.getBoolean(AquaPrefs.LIQUID_GLASS_NAV_BAR, AquaPrefs.DEFAULT_LIQUID_GLASS_NAV_BAR),
                    darkMode, nativeTitle,
                    (button, checked) -> {
                        prefs.edit().putBoolean(AquaPrefs.LIQUID_GLASS_NAV_BAR, checked).apply();
                        LiquidGlassNavBar.refreshAll();
                    }
                );

                int currentStyle = prefs.getInt(AquaPrefs.LIQUID_GLASS_STYLE, AquaPrefs.DEFAULT_LIQUID_GLASS_STYLE);
                ZaloUi.optionRow(
                    list, context,
                    vietnamese ? "Kiểu kính thanh tab" : "Glass surface style",
                    "magic_stick",
                    vietnamese
                        ? new String[]{"Kính mờ cổ điển", "Kính khúc xạ"}
                        : new String[]{"Classic Frosted", "Liquid Glass"},
                    currentStyle,
                    darkMode,
                    nativeTitle,
                    selected -> {
                        prefs.edit().putInt(AquaPrefs.LIQUID_GLASS_STYLE, selected).apply();
                        if (previewCtrl[0] != null) {
                            previewCtrl[0].update(selected == AquaPrefs.GLASS_STYLE_LIQUID);
                        }
                        LiquidGlassNavBar.refreshAll();
                    }
                );

                previewCtrl[0] = GlassPreviewPanel.add(
                    list,
                    context,
                    darkMode,
                    vietnamese,
                    ZaloUi.accentColor(darkMode),
                    currentStyle == AquaPrefs.GLASS_STYLE_LIQUID,
                    prefs.getInt(AquaPrefs.LIQUID_GLASS_TRANSPARENCY, AquaPrefs.DEFAULT_LIQUID_GLASS_TRANSPARENCY),
                    pct -> {
                        prefs.edit().putInt(AquaPrefs.LIQUID_GLASS_TRANSPARENCY, pct).apply();
                        LiquidGlassNavBar.refreshAll();
                    }
                );
            }

            if ((features & FEATURE_HIDE_TABS) != 0) {
                String restartHint = vietnamese
                    ? "Khởi động lại Zalo để áp dụng thay đổi tab"
                    : "Restart Zalo to apply tab changes";

                String hideDiscoveryLabel = vietnamese ? "Ẩn tab Khám phá" : "Hide Discovery tab";
                ZaloUi.toggleRow(
                    list, context, hideDiscoveryLabel, "hide",
                    prefs.getBoolean(AquaPrefs.HIDE_DISCOVERY_TAB, AquaPrefs.DEFAULT_HIDE_DISCOVERY_TAB),
                    darkMode, nativeTitle,
                    (button, checked) -> {
                        prefs.edit().putBoolean(AquaPrefs.HIDE_DISCOVERY_TAB, checked).apply();
                        Toast.makeText(context, restartHint, Toast.LENGTH_SHORT).show();
                    }
                );

                String hideVideoLabel = vietnamese ? "Ẩn tab Zalo Video" : "Hide Zalo Video tab";
                ZaloUi.toggleRow(
                    list, context, hideVideoLabel, "video",
                    prefs.getBoolean(AquaPrefs.HIDE_VIDEO_TAB, AquaPrefs.DEFAULT_HIDE_VIDEO_TAB),
                    darkMode, nativeTitle,
                    (button, checked) -> {
                        prefs.edit().putBoolean(AquaPrefs.HIDE_VIDEO_TAB, checked).apply();
                        Toast.makeText(context, restartHint, Toast.LENGTH_SHORT).show();
                    }
                );

                String hideTimelineLabel = vietnamese ? "Ẩn tab Nhật ký" : "Hide Timeline tab";
                ZaloUi.toggleRow(
                    list, context, hideTimelineLabel, "clock_1",
                    prefs.getBoolean(AquaPrefs.HIDE_TIMELINE_TAB, AquaPrefs.DEFAULT_HIDE_TIMELINE_TAB),
                    darkMode, nativeTitle,
                    (button, checked) -> {
                        prefs.edit().putBoolean(AquaPrefs.HIDE_TIMELINE_TAB, checked).apply();
                        Toast.makeText(context, restartHint, Toast.LENGTH_SHORT).show();
                    }
                );
            }

            if ((features & FEATURE_FOLDABLE_TWO_COLUMN) != 0) {
                ZaloUi.toggleRow(
                    list, context,
                    vietnamese ? "Tin nhắn hai cột cho máy gập" : "Two-column messages for foldables",
                    "tune",
                    prefs.getBoolean(AquaPrefs.FOLDABLE_TWO_COLUMN, AquaPrefs.DEFAULT_FOLDABLE_TWO_COLUMN),
                    darkMode, nativeTitle,
                    (button, checked) -> {
                        prefs.edit().putBoolean(AquaPrefs.FOLDABLE_TWO_COLUMN, checked).apply();
                        Toast.makeText(
                            context,
                            vietnamese ? "Khởi động lại Zalo để áp dụng bố cục hai cột" : "Restart Zalo to apply two-column layout",
                            Toast.LENGTH_SHORT
                        ).show();
                    }
                );
                ZaloUi.toggleRow(
                    list, context,
                    vietnamese ? "Hai cột khi xoay ngang điện thoại" : "Two-column in phone landscape",
                    "tune",
                    prefs.getBoolean(AquaPrefs.FOLDABLE_TWO_COLUMN_LANDSCAPE, AquaPrefs.DEFAULT_FOLDABLE_TWO_COLUMN_LANDSCAPE),
                    darkMode, nativeTitle,
                    (button, checked) -> prefs.edit().putBoolean(AquaPrefs.FOLDABLE_TWO_COLUMN_LANDSCAPE, checked).apply()
                );
                final int[] ratios = {30, 38, 45, 50};
                int currentRatio = FoldableLayout.getSplitRatio(context);
                int ratioIdx = 1;
                for (int i = 0; i < ratios.length; i++) {
                    if (Math.abs(ratios[i] - currentRatio) < Math.abs(ratios[ratioIdx] - currentRatio)) {
                        ratioIdx = i;
                    }
                }
                ZaloUi.optionRow(
                    list, context,
                    vietnamese ? "Tỉ lệ chiều rộng cột danh sách" : "Left column width ratio",
                    "tune",
                    new String[]{"30%", "38%", "45%", "50%"},
                    ratioIdx,
                    darkMode, nativeTitle,
                    selected -> FoldableLayout.setSplitRatio(context, ratios[selected])
                );
            }

            if ((features & FEATURE_APP_ICON) != 0) {
                String iconPrefix = vietnamese ? "Đổi biểu tượng Zalo: " : "Zalo app icon: ";
                ZaloUi.navigationRow(
                    list, context, iconPrefix + ZaloAppIconSwitcher.getActiveLabel(context, vietnamese),
                    "magic_stick", darkMode, nativeTitle,
                    view -> {
                        Activity act = ZaloEnv.activityOf(view.getContext());
                        if (act == null) return;
                        ZaloAppIconSwitcher.showPickerDialog(act, darkMode, vietnamese, () ->
                            ZaloUi.setRowTitle(view, iconPrefix + ZaloAppIconSwitcher.getActiveLabel(context, vietnamese))
                        );
                    }
                );
                ZaloUi.toggleRow(
                    list, context,
                    vietnamese ? "Đồng bộ biểu tượng thông báo" : "Sync notification icon",
                    "notif",
                    prefs.getBoolean(AquaPrefs.ZALO_APP_ICON_SYNC_NOTIF, AquaPrefs.DEFAULT_ZALO_APP_ICON_SYNC_NOTIF),
                    darkMode, nativeTitle,
                    (button, checked) -> prefs.edit().putBoolean(AquaPrefs.ZALO_APP_ICON_SYNC_NOTIF, checked).apply()
                );
            }
        }

        if (hasUpdates) {
            ZaloUi.addGroup(list, context, vietnamese ? "Cập nhật & Tiện ích" : "Updates & Utilities", darkMode, !firstGroup);

            if ((features & FEATURE_DISABLE_UPDATE_POPUPS) != 0) {
                String disableUpdatesLabel = vietnamese
                    ? "Chặn popup nhắc cập nhật Zalo"
                    : "Disable Zalo update popups";
                ZaloUi.toggleRow(
                    list, context, disableUpdatesLabel, "ban",
                    prefs.getBoolean(
                        AquaPrefs.DISABLE_UPDATE_POPUPS,
                        AquaPrefs.DEFAULT_DISABLE_UPDATE_POPUPS
                    ),
                    darkMode, nativeTitle,
                    (button, checked) -> prefs.edit().putBoolean(AquaPrefs.DISABLE_UPDATE_POPUPS, checked).apply()
                );
            }

            if ((features & FEATURE_PATCH_UPDATES) != 0) {
                String autoCheckLabel = vietnamese
                    ? "Thông báo khi có bản patch mới"
                    : "Notify when a new patch is available";
                ZaloUi.toggleRow(
                    list, context, autoCheckLabel, "notif",
                    prefs.getBoolean(
                        AquaPrefs.CHECK_PATCH_UPDATES,
                        AquaPrefs.DEFAULT_CHECK_PATCH_UPDATES
                    ),
                    darkMode, nativeTitle,
                    (button, checked) -> prefs.edit().putBoolean(AquaPrefs.CHECK_PATCH_UPDATES, checked).apply()
                );

                String version = PatchUpdateChecker.currentVersion();
                String versionSuffix = version.isEmpty() ? "" : " (v" + version + ")";
                String checkNowLabel = (vietnamese ? "Kiểm tra bản patch mới" : "Check for patch updates") + versionSuffix;
                ZaloUi.navigationRow(
                    list, context, checkNowLabel, "download", darkMode, nativeTitle,
                    view -> PatchUpdateChecker.checkNow(view.getContext())
                );
            }
        }

        ZaloUi.trimGroupDividers(list);
    }
}
