package app.aqua.extension.messenger.settings;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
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
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import app.aqua.extension.messenger.shared.MessengerEnv;
import app.aqua.extension.messenger.shared.MessengerUi;
import app.aqua.extension.messenger.update.MessengerPatchUpdateChecker;

/**
 * Injects a single native-styled "Cài đặt Aqua" preference entry inside Messenger's
 * Settings activity. Tapping it opens a dedicated full-screen categorized settings page.
 */
public final class MessengerSettingsPage {
    private static final String TAG = "AquaMsgSettings";
    private static final int ENTRY_TAG = 0x7E5A7210;

    static final int FEATURE_READ_RECEIPTS = 1;
    static final int FEATURE_TYPING_INDICATOR = 1 << 1;
    static final int FEATURE_ANONYMOUS_STORY = 1 << 2;
    static final int FEATURE_SCREENSHOT_DETECTION = 1 << 3;
    static final int FEATURE_ALLOW_SCREENSHOTS = 1 << 4;
    static final int FEATURE_INBOX_ADS = 1 << 5;
    static final int FEATURE_HIDE_META_AI = 1 << 6;
    static final int FEATURE_HIDE_TRAY_AND_TABS = 1 << 7;
    static final int FEATURE_PREVIEW_CHAT = 1 << 8;
    static final int FEATURE_BIGGER_PREVIEW = 1 << 9;
    static final int FEATURE_CONFIRM_CALL = 1 << 10;
    static final int FEATURE_EXTERNAL_BROWSER = 1 << 11;
    static final int FEATURE_DISABLE_UPDATES = 1 << 12;
    static final int FEATURE_PATCH_UPDATES = 1 << 13;
    static final int FEATURE_LIQUID_GLASS = 1 << 14;
    static final int FEATURE_KEEP_UNSENT = 1 << 15;
    static final int FEATURE_APPEAR_OFFLINE = 1 << 16;
    static final int FEATURE_HOLD_STORIES = 1 << 17;
    static final int FEATURE_ORIGINAL_VIDEO = 1 << 18;

    private MessengerSettingsPage() { }

    static void attach(Activity activity, ViewGroup container, int feature) {
        if (activity == null) return;
        MessengerEnv.init(activity);
        try {
            ViewGroup target = container;
            if (target == null) {
                View content = activity.findViewById(android.R.id.content);
                if (content instanceof ViewGroup) target = findLinearContainer((ViewGroup) content);
            }
            if (target == null) return;
            attachInternal(activity, target, feature);
        } catch (Throwable failure) {
            Log.e(TAG, "Failed to attach Aqua Messenger settings entry", failure);
        }
    }

    private static ViewGroup findLinearContainer(ViewGroup root) {
        for (int i = 0; i < root.getChildCount(); i++) {
            View child = root.getChildAt(i);
            if (child instanceof LinearLayout) return (LinearLayout) child;
            if (child instanceof ViewGroup) {
                ViewGroup nested = findLinearContainer((ViewGroup) child);
                if (nested != null) return nested;
            }
        }
        return root;
    }

    private static void attachInternal(Activity activity, ViewGroup container, int feature) {
        for (int i = 0; i < container.getChildCount(); i++) {
            Object tag = container.getChildAt(i).getTag(ENTRY_TAG);
            if (tag instanceof EntryState) {
                EntryState state = (EntryState) tag;
                state.features |= feature;
                return;
            }
        }

        boolean dark = MessengerEnv.isDarkMode(activity, container);
        boolean vi = MessengerEnv.isVietnamese(activity);

        LinearLayout wrapper = new LinearLayout(activity);
        wrapper.setOrientation(LinearLayout.VERTICAL);
        int hPad = MessengerUi.dp(activity, 14);
        int vPad = MessengerUi.dp(activity, 8);
        wrapper.setPadding(hPad, vPad, hPad, MessengerUi.dp(activity, 4));

        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(
            MessengerUi.dp(activity, 14),
            MessengerUi.dp(activity, 12),
            MessengerUi.dp(activity, 14),
            MessengerUi.dp(activity, 12)
        );
        card.setBackground(MessengerUi.roundedRect(
            dark ? 0xFF1A2230 : 0xFFEBF4FF,
            MessengerUi.dp(activity, 16),
            MessengerUi.dp(activity, 1),
            dark ? 0x3A58A6FF : 0x300084FF
        ));
        card.setClickable(true);
        card.setFocusable(true);

        // Aqua droplet emblem
        TextView badge = new TextView(activity);
        badge.setText("AQ");
        badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        badge.setTypeface(Typeface.DEFAULT_BOLD);
        badge.setTextColor(0xFFFFFFFF);
        badge.setGravity(Gravity.CENTER);
        badge.setBackground(MessengerUi.roundedRect(
            MessengerUi.ACCENT_BLUE, MessengerUi.dp(activity, 12), 0, 0
        ));
        LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(
            MessengerUi.dp(activity, 38), MessengerUi.dp(activity, 38)
        );
        badgeLp.rightMargin = MessengerUi.dp(activity, 12);
        card.addView(badge, badgeLp);

        LinearLayout texts = new LinearLayout(activity);
        texts.setOrientation(LinearLayout.VERTICAL);

        TextView title = new TextView(activity);
        title.setText(vi ? "Cài đặt Aqua" : "Aqua Settings");
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        title.setTextColor(MessengerUi.primaryText(dark));
        texts.addView(title);

        TextView subtitle = new TextView(activity);
        subtitle.setText(vi
            ? "Quyền riêng tư, chặn quảng cáo, xem trước & thanh nổi"
            : "Privacy, ad blocker, chat previews & floating nav"
        );
        subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.2f);
        subtitle.setTextColor(MessengerUi.secondaryText(dark));
        texts.addView(subtitle);

        card.addView(texts, new LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        ));

        TextView chevron = new TextView(activity);
        chevron.setText("›");
        chevron.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f);
        chevron.setTextColor(dark ? 0xFF6EB5FF : MessengerUi.ACCENT_BLUE);
        card.addView(chevron);

        EntryState state = new EntryState(feature);
        wrapper.setTag(ENTRY_TAG, state);
        card.setOnClickListener(v -> openSettingsDialog(activity, container, state));

        wrapper.addView(card, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        // Insert right below toolbar (index 1) when container is a vertical LinearLayout with children.
        int insertIdx = (container instanceof LinearLayout && container.getChildCount() >= 1) ? 1 : 0;
        insertIdx = Math.min(insertIdx, container.getChildCount());
        ViewGroup.LayoutParams wrapperLp = container instanceof LinearLayout
            ? new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            )
            : new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            );
        container.addView(wrapper, insertIdx, wrapperLp);
    }

    private static void openSettingsDialog(Activity activity, View anchorView, EntryState state) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (state.activeDialog != null && state.activeDialog.isShowing()) return;

        try {
            boolean dark = MessengerEnv.isDarkMode(activity, anchorView);
            boolean vi = MessengerEnv.isVietnamese(activity);

            Dialog dialog = new Dialog(activity, android.R.style.Theme_DeviceDefault_NoActionBar);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

            LinearLayout root = new LinearLayout(activity);
            root.setOrientation(LinearLayout.VERTICAL);
            root.setBackgroundColor(MessengerUi.screenBackground(dark));
            root.setOnApplyWindowInsetsListener((v, insets) -> {
                int top;
                int bottom;
                if (Build.VERSION.SDK_INT >= 30) {
                    android.graphics.Insets sys = insets.getInsets(WindowInsets.Type.systemBars());
                    top = sys.top;
                    bottom = sys.bottom;
                } else {
                    top = insets.getSystemWindowInsetTop();
                    bottom = insets.getSystemWindowInsetBottom();
                }
                v.setPadding(0, top, 0, bottom);
                return insets;
            });

            // Sticky top bar
            LinearLayout topBar = new LinearLayout(activity);
            topBar.setOrientation(LinearLayout.HORIZONTAL);
            topBar.setGravity(Gravity.CENTER_VERTICAL);
            topBar.setPadding(
                MessengerUi.dp(activity, 10),
                MessengerUi.dp(activity, 10),
                MessengerUi.dp(activity, 16),
                MessengerUi.dp(activity, 10)
            );

            TextView backBtn = new TextView(activity);
            backBtn.setText("←");
            backBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f);
            backBtn.setTextColor(MessengerUi.primaryText(dark));
            backBtn.setGravity(Gravity.CENTER);
            backBtn.setClickable(true);
            backBtn.setFocusable(true);
            backBtn.setBackground(MessengerUi.roundedRect(
                dark ? 0xFF202022 : 0xFFFFFFFF,
                MessengerUi.dp(activity, 999f),
                0,
                0
            ));
            backBtn.setOnClickListener(v -> dialog.dismiss());
            LinearLayout.LayoutParams bbLp = new LinearLayout.LayoutParams(
                MessengerUi.dp(activity, 42), MessengerUi.dp(activity, 42)
            );
            bbLp.rightMargin = MessengerUi.dp(activity, 8);
            topBar.addView(backBtn, bbLp);

            LinearLayout headerTitles = new LinearLayout(activity);
            headerTitles.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams htLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
            );
            htLp.leftMargin = MessengerUi.dp(activity, 6);

            TextView headerTitle = new TextView(activity);
            headerTitle.setText(vi ? "Cài đặt Aqua" : "Aqua Settings");
            headerTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19f);
            headerTitle.setTypeface(Typeface.DEFAULT_BOLD);
            headerTitle.setTextColor(MessengerUi.primaryText(dark));
            headerTitles.addView(headerTitle);

            String ver = MessengerPatchUpdateChecker.currentVersion();
            TextView headerSub = new TextView(activity);
            headerSub.setText(ver != null && !ver.isEmpty()
                ? "Messenger Patch Suite • v" + ver
                : "Messenger Patch Suite");
            headerSub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            headerSub.setTextColor(MessengerUi.secondaryText(dark));
            headerTitles.addView(headerSub);

            topBar.addView(headerTitles, htLp);
            root.addView(topBar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ));

            ScrollView scroll = new ScrollView(activity);
            scroll.setFillViewport(true);
            LinearLayout content = new LinearLayout(activity);
            content.setOrientation(LinearLayout.VERTICAL);
            int pad = MessengerUi.dp(activity, 16);
            content.setPadding(pad, MessengerUi.dp(activity, 4), pad, MessengerUi.dp(activity, 28));

            buildCategories(activity, content, state.features, dark, vi);

            scroll.addView(content, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ));
            root.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
            ));

            dialog.setContentView(root);

            Window window = dialog.getWindow();
            if (window != null) {
                window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
                window.setBackgroundDrawable(new ColorDrawable(MessengerUi.screenBackground(dark)));
                window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
                window.setStatusBarColor(MessengerUi.screenBackground(dark));
                window.setNavigationBarColor(MessengerUi.screenBackground(dark));
                if (Build.VERSION.SDK_INT >= 30) {
                    window.setDecorFitsSystemWindows(false);
                }
            }

            dialog.setOnDismissListener(d -> state.activeDialog = null);
            state.activeDialog = dialog;
            dialog.show();

            if (window != null) {
                if (Build.VERSION.SDK_INT >= 30) {
                    WindowInsetsController ctrl = window.getInsetsController();
                    if (ctrl != null) {
                        int appearance = dark
                            ? 0
                            : (WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                                | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS);
                        ctrl.setSystemBarsAppearance(
                            appearance,
                            WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                                | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS
                        );
                    }
                } else {
                    int flags = View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN;
                    if (!dark) {
                        flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
                    }
                    window.getDecorView().setSystemUiVisibility(flags);
                }
            }
            root.requestApplyInsets();
        } catch (Throwable failure) {
            state.activeDialog = null;
            Log.e(TAG, "Failed to open Aqua Messenger settings dialog", failure);
        }
    }

    private static void buildCategories(
        Activity activity,
        LinearLayout content,
        int features,
        boolean dark,
        boolean vi
    ) {
        SharedPreferences prefs = MessengerPrefs.of(activity);

        // 1. Privacy
        int privacyMask = FEATURE_READ_RECEIPTS | FEATURE_TYPING_INDICATOR | FEATURE_ANONYMOUS_STORY
            | FEATURE_SCREENSHOT_DETECTION | FEATURE_ALLOW_SCREENSHOTS | FEATURE_KEEP_UNSENT
            | FEATURE_APPEAR_OFFLINE;
        if ((features & privacyMask) != 0) {
            MessengerUi.addCategoryHeader(content, activity, vi ? "Quyền riêng tư" : "Privacy", dark);
            LinearLayout card = MessengerUi.createGroupCard(content, activity, dark);

            if ((features & FEATURE_READ_RECEIPTS) != 0) {
                MessengerUi.addToggleRow(
                    card, activity,
                    vi ? "Ẩn trạng thái \"Đã xem\"" : "Hide read receipts",
                    vi ? "Đọc tin nhắn mà không gửi dấu hiệu đã xem cho đối phương."
                        : "Read messages without sending seen receipts.",
                    prefs.getBoolean(MessengerPrefs.HIDE_READ_RECEIPTS, MessengerPrefs.DEFAULT_HIDE_READ_RECEIPTS),
                    true, dark,
                    enabled -> prefs.edit().putBoolean(MessengerPrefs.HIDE_READ_RECEIPTS, enabled).apply()
                );
            }
            if ((features & FEATURE_TYPING_INDICATOR) != 0) {
                MessengerUi.addToggleRow(
                    card, activity,
                    vi ? "Ẩn \"Đang nhập...\"" : "Hide typing indicator",
                    vi ? "Không hiển thị trạng thái đang soạn tin trong cuộc trò chuyện."
                        : "Do not send typing indicator while composing messages.",
                    prefs.getBoolean(MessengerPrefs.HIDE_TYPING_INDICATOR, MessengerPrefs.DEFAULT_HIDE_TYPING_INDICATOR),
                    true, dark,
                    enabled -> prefs.edit().putBoolean(MessengerPrefs.HIDE_TYPING_INDICATOR, enabled).apply()
                );
            }
            if ((features & FEATURE_ANONYMOUS_STORY) != 0) {
                MessengerUi.addToggleRow(
                    card, activity,
                    vi ? "Xem Story ẩn danh" : "Anonymous story viewing",
                    vi ? "Xem tin (Story) mà không hiện tên trong danh sách người xem."
                        : "View stories without marking them as seen.",
                    prefs.getBoolean(MessengerPrefs.ANONYMOUS_STORY_VIEW, MessengerPrefs.DEFAULT_ANONYMOUS_STORY_VIEW),
                    true, dark,
                    enabled -> prefs.edit().putBoolean(MessengerPrefs.ANONYMOUS_STORY_VIEW, enabled).apply()
                );
            }
            if ((features & FEATURE_SCREENSHOT_DETECTION) != 0) {
                MessengerUi.addToggleRow(
                    card, activity,
                    vi ? "Chặn phát hiện chụp màn hình" : "Disable screenshot detection",
                    vi ? "Ngăn Messenger gửi cảnh báo khi bạn chụp/quay màn hình trong chat tự hủy hoặc E2EE."
                        : "Prevent screenshot and recording alerts in disappearing/E2EE chats.",
                    prefs.getBoolean(
                        MessengerPrefs.DISABLE_SCREENSHOT_DETECTION,
                        MessengerPrefs.DEFAULT_DISABLE_SCREENSHOT_DETECTION
                    ),
                    true, dark,
                    enabled -> prefs.edit().putBoolean(MessengerPrefs.DISABLE_SCREENSHOT_DETECTION, enabled).apply()
                );
            }
            if ((features & FEATURE_ALLOW_SCREENSHOTS) != 0) {
                MessengerUi.addToggleRow(
                    card, activity,
                    vi ? "Cho phép chụp & quay màn hình" : "Allow screenshots & screen recording",
                    vi ? "Gỡ bỏ FLAG_SECURE trên ảnh xem một lần, tin tự hủy, Quicksnap và cuộc gọi video."
                        : "Removes FLAG_SECURE restrictions on ephemeral, View Once, and Quicksnap viewers.",
                    prefs.getBoolean(MessengerPrefs.ALLOW_SCREENSHOTS, MessengerPrefs.DEFAULT_ALLOW_SCREENSHOTS),
                    true, dark,
                    enabled -> {
                        prefs.edit().putBoolean(MessengerPrefs.ALLOW_SCREENSHOTS, enabled).apply();
                        invokeStaticRefresh("app.aqua.extension.messenger.privacy.MessengerScreenshots");
                    }
                );
            }
            if ((features & FEATURE_KEEP_UNSENT) != 0) {
                MessengerUi.addToggleRow(
                    card, activity,
                    vi ? "Giữ tin nhắn đã thu hồi" : "Keep unsent messages",
                    vi ? "Giữ tin nhắn trên màn hình sau khi đối phương thu hồi (gắn nhãn [unsent]). Với chat E2EE chỉ giữ lại nội dung chữ đã hiển thị."
                        : "Keeps messages on screen after someone unsends them, marked [unsent]. In E2EE chats it keeps text already shown.",
                    prefs.getBoolean(MessengerPrefs.KEEP_UNSENT, MessengerPrefs.DEFAULT_KEEP_UNSENT),
                    true, dark,
                    enabled -> prefs.edit().putBoolean(MessengerPrefs.KEEP_UNSENT, enabled).apply()
                );
            }
            if ((features & FEATURE_APPEAR_OFFLINE) != 0) {
                MessengerUi.addToggleRow(
                    card, activity,
                    vi ? "Ẩn trạng thái hoạt động (Appear offline)" : "Appear offline",
                    vi ? "Ngừng báo trạng thái đang online nhưng vẫn thấy chấm xanh của người khác (hiệu lực khi đổi nền/mở lại app)."
                        : "Stop reporting your active status while still seeing others' active dots (restart or background to apply).",
                    prefs.getBoolean(MessengerPrefs.APPEAR_OFFLINE, MessengerPrefs.DEFAULT_APPEAR_OFFLINE),
                    false, dark,
                    enabled -> {
                        prefs.edit().putBoolean(MessengerPrefs.APPEAR_OFFLINE, enabled).apply();
                        toastRestart(activity, vi);
                    }
                );
            }
        }

        // 2. Chat Preview
        if ((features & (FEATURE_PREVIEW_CHAT | FEATURE_BIGGER_PREVIEW)) != 0) {
            MessengerUi.addCategoryHeader(content, activity, vi ? "Xem trước đoạn chat" : "Chat Preview", dark);
            LinearLayout card = MessengerUi.createGroupCard(content, activity, dark);

            if ((features & FEATURE_PREVIEW_CHAT) != 0) {
                MessengerUi.addToggleRow(
                    card, activity,
                    vi ? "Xem trước chat khi nhấn giữ" : "Preview chat on long press",
                    vi ? "Mở khóa khung xem nhanh cuộc trò chuyện khi nhấn giữ trong Hộp thư (gồm cả E2EE)."
                        : "Unlock quick chat preview when long-pressing conversations in Inbox (including E2EE).",
                    prefs.getBoolean(
                        MessengerPrefs.PREVIEW_CHAT_ON_LONG_PRESS,
                        MessengerPrefs.DEFAULT_PREVIEW_CHAT_ON_LONG_PRESS
                    ),
                    true, dark,
                    enabled -> prefs.edit().putBoolean(MessengerPrefs.PREVIEW_CHAT_ON_LONG_PRESS, enabled).apply()
                );
            }
            if ((features & FEATURE_BIGGER_PREVIEW) != 0) {
                MessengerUi.addToggleRow(
                    card, activity,
                    vi ? "Khung xem trước lớn hơn & cuộn chat" : "Bigger scrollable chat preview",
                    vi ? "Mở rộng khung chat lên 65%, giữ nguyên kích thước khi menu dài và vuốt để cuộn tin nhắn ngay trong preview."
                        : "Gives the chat 65% of preview height without shrinking for long menus, and lets you scroll inside the preview.",
                    prefs.getBoolean(MessengerPrefs.BIGGER_CHAT_PREVIEW, MessengerPrefs.DEFAULT_BIGGER_CHAT_PREVIEW),
                    true, dark,
                    enabled -> prefs.edit().putBoolean(MessengerPrefs.BIGGER_CHAT_PREVIEW, enabled).apply()
                );
            }
        }

        // 3. Ad Blocker & Clean UI
        int cleanMask = FEATURE_INBOX_ADS | FEATURE_HIDE_META_AI | FEATURE_HIDE_TRAY_AND_TABS;
        if ((features & cleanMask) != 0) {
            MessengerUi.addCategoryHeader(
                content, activity,
                vi ? "Chặn quảng cáo & Dọn giao diện" : "Ad Blocker & Clean UI",
                dark
            );
            LinearLayout card = MessengerUi.createGroupCard(content, activity, dark);

            if ((features & FEATURE_INBOX_ADS) != 0) {
                MessengerUi.addToggleRow(
                    card, activity,
                    vi ? "Chặn quảng cáo & đề xuất hộp thư" : "Hide inbox ads & promos",
                    vi ? "Loại bỏ bài tài trợ, banner quảng cáo, gợi ý kết bạn (PYMK) và kênh đề xuất."
                        : "Hide sponsored items, promo banners, PYMK, and suggested chats in Inbox.",
                    prefs.getBoolean(MessengerPrefs.HIDE_INBOX_ADS, MessengerPrefs.DEFAULT_HIDE_INBOX_ADS),
                    false, dark,
                    enabled -> {
                        prefs.edit().putBoolean(MessengerPrefs.HIDE_INBOX_ADS, enabled).apply();
                        toastRestart(activity, vi);
                    }
                );
            }
            if ((features & FEATURE_HIDE_META_AI) != 0) {
                MessengerUi.addToggleRow(
                    card, activity,
                    vi ? "Ẩn Meta AI" : "Hide Meta AI",
                    vi ? "Ẩn nút tròn Meta AI nổi ở Hộp thư và các tab Meta AI ở thanh điều hướng."
                        : "Hide the floating Meta AI Inbox button and AI navigation tabs.",
                    prefs.getBoolean(MessengerPrefs.HIDE_META_AI, MessengerPrefs.DEFAULT_HIDE_META_AI),
                    false, dark,
                    enabled -> {
                        prefs.edit().putBoolean(MessengerPrefs.HIDE_META_AI, enabled).apply();
                        toastRestart(activity, vi);
                    }
                );
            }
            if ((features & FEATURE_HIDE_TRAY_AND_TABS) != 0) {
                MessengerUi.addToggleRow(
                    card, activity,
                    vi ? "Ẩn khay Stories & Ghi chú" : "Hide Stories & Notes tray",
                    vi ? "Ẩn hàng vòng tròn Stories / Ghi chú / Đang hoạt động ở đầu danh sách chat."
                        : "Hide the top Stories / Notes / Active Now tray in Inbox.",
                    prefs.getBoolean(MessengerPrefs.HIDE_STORIES_TRAY, MessengerPrefs.DEFAULT_HIDE_STORIES_TRAY),
                    false, dark,
                    enabled -> {
                        prefs.edit().putBoolean(MessengerPrefs.HIDE_STORIES_TRAY, enabled).apply();
                        toastRestart(activity, vi);
                    }
                );
                MessengerUi.addToggleRow(
                    card, activity,
                    vi ? "Ẩn tab Tin (Stories)" : "Hide Stories tab",
                    vi ? "Ẩn tab Stories ở thanh điều hướng dưới cùng."
                        : "Remove Stories from bottom navigation bar.",
                    prefs.getBoolean(MessengerPrefs.HIDE_STORIES_TAB, MessengerPrefs.DEFAULT_HIDE_STORIES_TAB),
                    false, dark,
                    enabled -> {
                        prefs.edit().putBoolean(MessengerPrefs.HIDE_STORIES_TAB, enabled).apply();
                        toastRestart(activity, vi);
                    }
                );
                MessengerUi.addToggleRow(
                    card, activity,
                    vi ? "Ẩn tab Cuộc gọi" : "Hide Calls tab",
                    vi ? "Ẩn tab Cuộc gọi ở thanh điều hướng dưới cùng."
                        : "Remove Calls from bottom navigation bar.",
                    prefs.getBoolean(MessengerPrefs.HIDE_CALLS_TAB, MessengerPrefs.DEFAULT_HIDE_CALLS_TAB),
                    false, dark,
                    enabled -> {
                        prefs.edit().putBoolean(MessengerPrefs.HIDE_CALLS_TAB, enabled).apply();
                        toastRestart(activity, vi);
                    }
                );
                MessengerUi.addToggleRow(
                    card, activity,
                    vi ? "Ẩn tab Mọi người" : "Hide People tab",
                    vi ? "Ẩn tab Danh bạ / Mọi người ở thanh điều hướng."
                        : "Remove People from bottom navigation bar.",
                    prefs.getBoolean(MessengerPrefs.HIDE_PEOPLE_TAB, MessengerPrefs.DEFAULT_HIDE_PEOPLE_TAB),
                    false, dark,
                    enabled -> {
                        prefs.edit().putBoolean(MessengerPrefs.HIDE_PEOPLE_TAB, enabled).apply();
                        toastRestart(activity, vi);
                    }
                );
                MessengerUi.addToggleRow(
                    card, activity,
                    vi ? "Ẩn tab Trò chơi" : "Hide Games tab",
                    vi ? "Ẩn tab Trò chơi ở thanh điều hướng."
                        : "Remove Games from bottom navigation bar.",
                    prefs.getBoolean(MessengerPrefs.HIDE_GAMES_TAB, MessengerPrefs.DEFAULT_HIDE_GAMES_TAB),
                    false, dark,
                    enabled -> {
                        prefs.edit().putBoolean(MessengerPrefs.HIDE_GAMES_TAB, enabled).apply();
                        toastRestart(activity, vi);
                    }
                );
            }
        }

        // 4. UX & Utilities
        int uxMask = FEATURE_CONFIRM_CALL | FEATURE_EXTERNAL_BROWSER | FEATURE_DISABLE_UPDATES
            | FEATURE_HOLD_STORIES | FEATURE_ORIGINAL_VIDEO;
        if ((features & uxMask) != 0) {
            MessengerUi.addCategoryHeader(
                content, activity,
                vi ? "Trải nghiệm & Tiện ích" : "UX & Utilities",
                dark
            );
            LinearLayout card = MessengerUi.createGroupCard(content, activity, dark);

            if ((features & FEATURE_CONFIRM_CALL) != 0) {
                MessengerUi.addToggleRow(
                    card, activity,
                    vi ? "Xác nhận trước khi gọi" : "Confirm before calling",
                    vi ? "Hỏi lại trước khi thực hiện cuộc gọi thoại hoặc video để tránh bấm nhầm."
                        : "Show a confirmation prompt before placing voice or video calls.",
                    prefs.getBoolean(MessengerPrefs.CONFIRM_BEFORE_CALLING, MessengerPrefs.DEFAULT_CONFIRM_BEFORE_CALLING),
                    true, dark,
                    enabled -> prefs.edit().putBoolean(MessengerPrefs.CONFIRM_BEFORE_CALLING, enabled).apply()
                );
            }
            if ((features & FEATURE_EXTERNAL_BROWSER) != 0) {
                MessengerUi.addToggleRow(
                    card, activity,
                    vi ? "Mở link bằng trình duyệt ngoài" : "Open links in external browser",
                    vi ? "Bỏ qua trình duyệt tích hợp của Messenger và mở thẳng bằng trình duyệt mặc định."
                        : "Bypass Messenger's in-app browser and open URLs in your default browser.",
                    prefs.getBoolean(MessengerPrefs.OPEN_LINKS_EXTERNAL, MessengerPrefs.DEFAULT_OPEN_LINKS_EXTERNAL),
                    true, dark,
                    enabled -> prefs.edit().putBoolean(MessengerPrefs.OPEN_LINKS_EXTERNAL, enabled).apply()
                );
                MessengerUi.addToggleRow(
                    card, activity,
                    vi ? "Gỡ tham số theo dõi link" : "Clean link tracking parameters",
                    vi ? "Tự động gỡ chuyển hướng l.facebook.com và xóa fbclid, utm_*, mibextid..."
                        : "Unwrap l.facebook.com redirects and strip fbclid, utm_*, mibextid.",
                    prefs.getBoolean(MessengerPrefs.CLEAN_TRACKING_LINKS, MessengerPrefs.DEFAULT_CLEAN_TRACKING_LINKS),
                    true, dark,
                    enabled -> prefs.edit().putBoolean(MessengerPrefs.CLEAN_TRACKING_LINKS, enabled).apply()
                );
            }
            if ((features & FEATURE_DISABLE_UPDATES) != 0) {
                MessengerUi.addToggleRow(
                    card, activity,
                    vi ? "Chặn nhắc cập nhật Messenger" : "Disable app update prompts",
                    vi ? "Chặn hộp thoại ép cập nhật Messenger qua Play Core."
                        : "Suppress Play Core and in-app Messenger update prompts.",
                    prefs.getBoolean(MessengerPrefs.DISABLE_UPDATE_PROMPTS, MessengerPrefs.DEFAULT_DISABLE_UPDATE_PROMPTS),
                    true, dark,
                    enabled -> prefs.edit().putBoolean(MessengerPrefs.DISABLE_UPDATE_PROMPTS, enabled).apply()
                );
            }
            if ((features & FEATURE_HOLD_STORIES) != 0) {
                MessengerUi.addToggleRow(
                    card, activity,
                    vi ? "Giữ Story không tự chuyển" : "Hold stories at the end",
                    vi ? "Giữ Story đứng yên khi hết thời lượng thay vì tự chuyển sang Story tiếp theo."
                        : "Keep a story on screen when it ends instead of auto-advancing.",
                    prefs.getBoolean(MessengerPrefs.HOLD_STORIES, MessengerPrefs.DEFAULT_HOLD_STORIES),
                    true, dark,
                    enabled -> prefs.edit().putBoolean(MessengerPrefs.HOLD_STORIES, enabled).apply()
                );
            }
            if ((features & FEATURE_ORIGINAL_VIDEO) != 0) {
                MessengerUi.addToggleRow(
                    card, activity,
                    vi ? "Gửi video chất lượng gốc (≤ 25 MB)" : "Send original quality videos (≤ 25 MB)",
                    vi ? "Bỏ qua bước nén lại của Messenger để giữ nguyên chất lượng video gốc."
                        : "Skip Messenger video re-encoding and send original files up to 25 MB.",
                    prefs.getBoolean(MessengerPrefs.ORIGINAL_VIDEO, MessengerPrefs.DEFAULT_ORIGINAL_VIDEO),
                    true, dark,
                    enabled -> prefs.edit().putBoolean(MessengerPrefs.ORIGINAL_VIDEO, enabled).apply()
                );
            }
        }

        // 5. Appearance (Native Floating Frosted Tab Bar & Scroll-Away)
        if ((features & FEATURE_LIQUID_GLASS) != 0) {
            MessengerUi.addCategoryHeader(content, activity, vi ? "Thanh điều hướng dưới" : "Bottom Tab Bar", dark);
            LinearLayout card = MessengerUi.createGroupCard(content, activity, dark);

            MessengerUi.addToggleRow(
                card, activity,
                vi ? "Thanh tab nổi dạng viên thuốc (Floating pill)" : "Floating pill tab bar",
                vi ? "Dùng thanh điều hướng nổi nguyên bản của Messenger với hiệu ứng bo tròn gọn đẹp."
                    : "Enable Messenger's native floating pill bottom tab bar.",
                prefs.getBoolean(MessengerPrefs.LIQUID_GLASS_NAV_BAR, MessengerPrefs.DEFAULT_LIQUID_GLASS_NAV_BAR),
                false, dark,
                enabled -> {
                    prefs.edit().putBoolean(MessengerPrefs.LIQUID_GLASS_NAV_BAR, enabled).apply();
                    toastRestart(activity, vi);
                }
            );
            MessengerUi.addToggleRow(
                card, activity,
                vi ? "Kính mờ xuyên thấu (Frosted pill)" : "Frosted see-through tab bar",
                vi ? "Làm mờ GPU thời gian thực danh sách chat phía sau thanh tab nổi (Android 12+)."
                    : "Real-time GPU frosted blur behind the floating pill over chats (Android 12+).",
                prefs.getBoolean(MessengerPrefs.SEE_THROUGH_TAB_BAR, MessengerPrefs.DEFAULT_SEE_THROUGH_TAB_BAR),
                true, dark,
                enabled -> {
                    prefs.edit().putBoolean(MessengerPrefs.SEE_THROUGH_TAB_BAR, enabled).apply();
                    invokeStaticRefresh("app.aqua.extension.messenger.ui.MessengerLiquidGlassNavBar");
                }
            );
            MessengerUi.addToggleRow(
                card, activity,
                vi ? "Tự ẩn thanh tab khi cuộn" : "Hide tab bar while scrolling",
                vi ? "Tự động trượt ẩn thanh điều hướng dưới khi cuộn danh sách đoạn chat."
                    : "Automatically slide the bottom tab bar away while scrolling Chats.",
                prefs.getBoolean(MessengerPrefs.TAB_BAR_SCROLL_AWAY, MessengerPrefs.DEFAULT_TAB_BAR_SCROLL_AWAY),
                false, dark,
                enabled -> {
                    prefs.edit().putBoolean(MessengerPrefs.TAB_BAR_SCROLL_AWAY, enabled).apply();
                    toastRestart(activity, vi);
                }
            );
        }

        // 6. Patch Updates
        if ((features & FEATURE_PATCH_UPDATES) != 0) {
            MessengerUi.addCategoryHeader(content, activity, vi ? "Cập nhật Aqua" : "Aqua Updates", dark);
            LinearLayout card = MessengerUi.createGroupCard(content, activity, dark);

            MessengerUi.addToggleRow(
                card, activity,
                vi ? "Thông báo khi có bản patch mới" : "Notify on new patch releases",
                vi ? "Tự động kiểm tra bản phát hành Aqua mới trên GitHub."
                    : "Automatically check GitHub for newer Aqua patch releases.",
                prefs.getBoolean(MessengerPrefs.CHECK_PATCH_UPDATES, MessengerPrefs.DEFAULT_CHECK_PATCH_UPDATES),
                true, dark,
                enabled -> prefs.edit().putBoolean(MessengerPrefs.CHECK_PATCH_UPDATES, enabled).apply()
            );
            String ver = MessengerPatchUpdateChecker.currentVersion();
            MessengerUi.addActionRow(
                card, activity,
                vi ? "Kiểm tra bản cập nhật ngay" : "Check for updates now",
                ver != null && !ver.isEmpty()
                    ? (vi ? "Phiên bản hiện tại: v" + ver : "Installed version: v" + ver)
                    : (vi ? "Kiểm tra bản phát hành mới nhất" : "Check latest GitHub release"),
                vi ? "Kiểm tra" : "Check",
                dark,
                v -> MessengerPatchUpdateChecker.checkNow(activity)
            );
        }
    }

    private static void invokeStaticRefresh(String className) {
        try {
            Class<?> cls = Class.forName(className);
            cls.getMethod("refreshAll").invoke(null);
        } catch (Throwable ignored) {
            // Optional module not bundled.
        }
    }

    private static void toastRestart(Context context, boolean vi) {
        Toast.makeText(
            context,
            vi ? "Đã lưu — khởi động lại Messenger để áp dụng đầy đủ" : "Saved — restart Messenger to fully apply",
            Toast.LENGTH_SHORT
        ).show();
    }

    private static final class EntryState {
        int features;
        Dialog activeDialog;

        EntryState(int features) {
            this.features = features;
        }
    }
}
