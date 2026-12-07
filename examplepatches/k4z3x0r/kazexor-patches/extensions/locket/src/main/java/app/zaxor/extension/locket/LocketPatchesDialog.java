// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketPatchesDialog.java
// Java / Android API 26+ / Data-driven Locket-native bottom-sheet Settings GUI

package app.zaxor.extension.locket;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.graphics.PorterDuff;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Process;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Bottom-sheet modal styled after Locket's {@code AccountManagementSheet}, rendering toggle
 * sections directly from {@link LocketPatchFeature} via {@link LocketTheme} and
 * {@link LocketSheetComponents}.
 */
final class LocketPatchesDialog extends Dialog {

    static final String GITHUB_ZAXOR_URL = "https://github.com/K4Z3X0R/kazexor-patches";
    static final String GITHUB_ZAXOR_LABEL = "K4Z3X0R/kazexor-patches";

    private interface RowGate {
        boolean isAllowed();
    }

    private static final class SearchEntry {
        final View rowView;
        final LocketSheetComponents.OptionGroupViews optionGroup;
        final String primaryText;
        final String subOptionsText;
        final RowGate gate;

        SearchEntry(
                View rowView,
                LocketSheetComponents.OptionGroupViews optionGroup,
                String primaryText,
                String subOptionsText,
                RowGate gate
        ) {
            this.rowView = rowView;
            this.optionGroup = optionGroup;
            this.primaryText = primaryText;
            this.subOptionsText = subOptionsText;
            this.gate = gate;
        }
    }

    private static final class SearchSection {
        final TextView headerView;
        final LinearLayout card;

        SearchSection(TextView headerView, LinearLayout card) {
            this.headerView = headerView;
            this.card = card;
        }
    }

    private final Activity hostActivity;
    private final LocketTheme theme;
    private final LocketSheetComponents ui;
    private final List<View> pauseAffectedRows = new ArrayList<>();
    private final Map<LocketPatchFeature, LocketSheetComponents.OptionGroupViews> featureOptionGroups =
            new EnumMap<>(LocketPatchFeature.class);
    private final Map<LocketPatchFeature, List<Runnable>> featureOptionRefreshers =
            new EnumMap<>(LocketPatchFeature.class);
    private final List<SearchEntry> searchEntries = new ArrayList<>();
    private final List<SearchSection> searchSections = new ArrayList<>();

    private View sheetContainer;
    private View restartBanner;
    private ScrollView contentScrollView;
    private EditText searchInput;
    private View searchClearBtn;
    private View emptySearchView;
    private TextView legendView;
    private TextView headerPausedPill;
    private TextView logModeChip;
    private TextView rcExplorerSubtitle;
    private TextView clearUnsentSubtitle;
    private TextView friendMuteSubtitle;
    private TextView bulkSaveSubtitle;
    private TextView chatExportSubtitle;
    private TextView customCaptionsSubtitle;
    private TextView appIconStudioSubtitle;
    private TextView spooferStudioSubtitle;
    private TextView vipAutoSaveSubtitle;
    private TextView lutStudioSubtitle;
    private TextView signatureStudioSubtitle;
    private TextView draftsVaultSubtitle;
    private TextView vipWidgetStudioSubtitle;
    private TextView cacheManagerSubtitle;
    private TextView exportLogSubtitle;
    private View exportLogRow;
    private TextView clearLogsSubtitle;
    private float dragStartRawY;
    private boolean isDraggingSheet;

    LocketPatchesDialog(Activity activity) {
        super(activity, android.R.style.Theme_Translucent_NoTitleBar);
        this.hostActivity = activity;
        this.theme = new LocketTheme(activity);
        this.ui = new LocketSheetComponents(theme);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setCanceledOnTouchOutside(true);
        buildUi();
    }

    @Override
    protected void onStart() {
        super.onStart();
        Window window = getWindow();
        if (window != null) {
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            window.setBackgroundDrawable(new ColorDrawable(LocketTheme.COLOR_BACKDROP));
            window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                WindowManager.LayoutParams lp = window.getAttributes();
                lp.layoutInDisplayCutoutMode =
                        WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
                window.setAttributes(lp);
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                window.getDecorView();
                window.setDecorFitsSystemWindows(false);
                WindowInsetsController controller = window.getInsetsController();
                if (controller != null) {
                    controller.setSystemBarsAppearance(
                            0,
                            WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                                    | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS
                    );
                }
            } else {
                applyLegacySystemBarColors(window);
            }
        }
        if (sheetContainer != null) {
            sheetContainer.setTranslationY(theme.dp(64));
            sheetContainer.setAlpha(0f);
            sheetContainer.animate()
                    .translationY(0f)
                    .alpha(1f)
                    .setDuration(220L)
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
        }
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            if (friendMuteSubtitle != null) {
                friendMuteSubtitle.setText(buildFriendMuteSubtitle());
            }
            if (bulkSaveSubtitle != null) {
                bulkSaveSubtitle.setText(buildBulkSaveSubtitle());
            }
            if (restartBanner != null && LocketPatchesSettings.isPendingRestart()) {
                restartBanner.setVisibility(View.VISIBLE);
            }
        }
    }

    @SuppressWarnings("deprecation")
    private static void applyLegacySystemBarColors(Window window) {
        window.setStatusBarColor(0x00000000);
        window.setNavigationBarColor(LocketTheme.COLOR_SHEET_BG);
    }

    @SuppressWarnings("deprecation")
    private static int legacyTopInset(WindowInsets insets) {
        return insets.getSystemWindowInsetTop();
    }

    @SuppressWarnings("deprecation")
    private static int legacyBottomInset(WindowInsets insets) {
        return insets.getSystemWindowInsetBottom();
    }

    private void buildUi() {
        FrameLayout backdrop = new FrameLayout(hostActivity);
        backdrop.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        backdrop.setOnClickListener(v -> dismiss());

        LinearLayout sheet = new LinearLayout(hostActivity);
        sheet.setOrientation(LinearLayout.VERTICAL);
        sheet.setClickable(true);
        sheet.setFocusable(true);
        sheet.setFocusableInTouchMode(true);
        sheet.setBackground(theme.buildSheetBackground());
        FrameLayout.LayoutParams sheetLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        sheetLp.topMargin = theme.dp(48);
        sheet.setLayoutParams(sheetLp);
        this.sheetContainer = sheet;

        backdrop.setOnApplyWindowInsetsListener((v, insets) -> {
            int topInset;
            int bottomInset;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                android.graphics.Insets sys = insets.getInsets(
                        WindowInsets.Type.systemBars() | WindowInsets.Type.ime());
                topInset = sys.top;
                bottomInset = sys.bottom;
            } else {
                topInset = legacyTopInset(insets);
                bottomInset = legacyBottomInset(insets);
            }
            FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) sheet.getLayoutParams();
            lp.topMargin = topInset + theme.dp(28);
            sheet.setLayoutParams(lp);
            sheet.setPadding(0, 0, 0, bottomInset);
            return insets;
        });

        LinearLayout dragHandle = new LinearLayout(hostActivity);
        dragHandle.setOrientation(LinearLayout.VERTICAL);
        dragHandle.addView(ui.buildGrabber());
        dragHandle.addView(buildHeader());
        attachSwipeToDismiss(dragHandle);
        sheet.addView(dragHandle);

        sheet.addView(buildSearchBar());

        restartBanner = buildRestartBanner();
        restartBanner.setVisibility(LocketPatchesSettings.isPendingRestart() ? View.VISIBLE : View.GONE);
        sheet.addView(restartBanner);

        ScrollView scrollView = new ScrollView(hostActivity);
        scrollView.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        scrollView.setFillViewport(true);
        scrollView.setVerticalScrollBarEnabled(false);
        this.contentScrollView = scrollView;

        LinearLayout content = new LinearLayout(hostActivity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(theme.dp(16), theme.dp(4), theme.dp(16), theme.dp(28));

        // 1. Master control
        LinearLayout masterCard = ui.buildCard();
        TextView langChip = ui.addModeChoiceRow(
                masterCard,
                "ic_text",
                LocketTheme.COLOR_GOLD,
                LocketTheme.COLOR_GOLD_TINT,
                LocketI18n.tr("Ngôn ngữ giao diện", "Interface language"),
                LocketI18n.tr(
                        "Tự động theo máy hoặc chọn cố định Tiếng Việt / English",
                        "Follow system language or choose Vietnamese / English"
                ),
                LocketPatchFeature.ToggleMode.LIVE,
                LocketPatchesSettings.getLanguage().chipLabel(),
                () -> LocketOptionPickerDialog.forLanguage(
                        hostActivity,
                        theme,
                        () -> {
                            LocketPatchesEntry.refreshLauncherShortcuts(hostActivity);
                            dismiss();
                            LocketPatchesEntry.show(hostActivity);
                        }
                ).show()
        );
        registerSearchEntry(
                (View) langChip.getParent(),
                null,
                "master chung ngon ngu giao dien interface language tieng viet english auto live",
                ""
        );
        final View[] pauseRowRef = new View[1];
        View pauseRow = ui.addToggleRow(
                masterCard,
                "ic_settings",
                LocketTheme.COLOR_GOLD,
                LocketTheme.COLOR_GOLD_TINT,
                LocketI18n.tr("Tạm dừng tất cả bản vá", "Pause all patches"),
                LocketI18n.tr(
                        "Tạm thời khôi phục hành vi Locket gốc cho các bản vá có thể bật/tắt",
                        "Temporarily restore stock Locket behavior across toggleable patches"
                ),
                LocketPatchFeature.ToggleMode.RESTART,
                LocketPatchesSettings.isPaused(),
                checked -> {
                    if (checked
                            && LocketPatchesSettings.isApplied(LocketPatchFeature.APP_CHAT_LOCK)
                            && LocketPatchesSettings.isActive(LocketPatchFeature.APP_CHAT_LOCK)) {
                        LocketAppLock.authenticateAction(
                                hostActivity,
                                LocketI18n.tr("Xác thực tạm dừng bản vá", "Authenticate to pause patches"),
                                LocketI18n.tr("Khóa ứng dụng đang bật — xác thực để tạm dừng", "App lock is active — verify identity to pause"),
                                () -> {
                                    LocketPatchesSettings.setPaused(hostActivity, true);
                                    applyPausedVisualState(true);
                                    showRestartBanner();
                                },
                                () -> revertRowToggle(pauseRowRef[0], false)
                        );
                        return;
                    }
                    LocketPatchesSettings.setPaused(hostActivity, checked);
                    applyPausedVisualState(checked);
                    showRestartBanner();
                },
                null
        );
        pauseRowRef[0] = pauseRow;
        registerSearchEntry(pauseRow, null, "master chung tam dung tat ca ban va pause all patches stock restore restart", "");
        if (LocketPatchesSettings.hasAnyViewfinderIconFeatureApplied()) {
            View vfRow = ui.addToggleRow(
                    masterCard,
                    "ic_photo_camera",
                    LocketTheme.COLOR_WHITE,
                    LocketTheme.COLOR_WHITE_08,
                    LocketI18n.tr("Biểu tượng trên khung ngắm", "Viewfinder icons"),
                    LocketI18n.tr(
                            "Hiển thị nút công cụ nổi trên camera (lưới, hẹn giờ, micro...)",
                            "Show overlay buttons on the camera viewfinder (grid, timer, mic...)"
                    ),
                    LocketPatchFeature.ToggleMode.LIVE,
                    LocketPatchesSettings.isViewfinderIconsVisible(),
                    checked -> LocketPatchesSettings.setViewfinderIconsVisible(hostActivity, checked),
                    null
            );
            pauseAffectedRows.add(vfRow);
            registerSearchEntry(vfRow, null, "master chung bieu tuong khung ngam viewfinder icons overlay buttons camera grid timer mic live", "");
        }
        registerSearchSection(ui.addSection(content, LocketI18n.tr("CHUNG", "MASTER"), masterCard), masterCard);

        // 2. Data-driven feature sections from LocketPatchFeature registry
        final LocketPatchFeature friendMuteAnchor =
                LocketPatchesSettings.isApplied(LocketPatchFeature.LOCAL_FRIEND_MUTE)
                        ? LocketPatchFeature.LOCAL_FRIEND_MUTE
                        : (LocketPatchesSettings.isApplied(LocketPatchFeature.FRIEND_NOTIF_MUTE)
                        ? LocketPatchFeature.FRIEND_NOTIF_MUTE
                        : null);
        for (LocketPatchFeature.Section section : LocketPatchFeature.Section.values()) {
            LinearLayout card = ui.buildCard();
            for (LocketPatchFeature feature : LocketPatchFeature.values()) {
                if (feature.section != section || !LocketPatchesSettings.isApplied(feature)) {
                    continue;
                }
                int iconTint;
                int iconBg;
                if (!feature.isToggleable()) {
                    iconTint = LocketTheme.COLOR_WHITE_60;
                    iconBg = LocketTheme.COLOR_WHITE_08;
                } else if (feature.goldAccent) {
                    iconTint = LocketTheme.COLOR_GOLD;
                    iconBg = LocketTheme.COLOR_GOLD_TINT;
                } else {
                    iconTint = LocketTheme.COLOR_WHITE;
                    iconBg = LocketTheme.COLOR_WHITE_08;
                }

                final LocketPatchFeature currentFeature = feature;
                final View[] featureRowRef = new View[1];
                LocketSheetComponents.ToggleListener listener = feature.isToggleable()
                        ? checked -> {
                            if (currentFeature == LocketPatchFeature.APP_CHAT_LOCK && !checked) {
                                LocketAppLock.authenticateAction(
                                        hostActivity,
                                        LocketI18n.tr("Tắt Khóa ứng dụng & Chat", "Disable App & Chat Lock"),
                                        LocketI18n.tr("Xác thực danh tính để tắt khóa bảo mật", "Verify identity to disable protection"),
                                        () -> {
                                            LocketPatchesSettings.setEnabled(hostActivity, currentFeature, false);
                                            updateFeatureOptionRowStates(currentFeature);
                                            refreshConditionalActionRows();
                                        },
                                        () -> revertRowToggle(featureRowRef[0], true)
                                );
                                return;
                            }
                            boolean wasPendingRestart = LocketPatchesSettings.isPendingRestart();
                            LocketPatchesSettings.setEnabled(hostActivity, currentFeature, checked);
                            updateFeatureOptionRowStates(currentFeature);
                            refreshConditionalActionRows();
                            if (currentFeature == LocketPatchFeature.APP_CHAT_LOCK
                                    && checked
                                    && !LocketAppLock.isDeviceSecure(hostActivity)) {
                                Toast.makeText(
                                        hostActivity,
                                        LocketI18n.tr(
                                                "Thiết bị chưa đặt khóa màn hình — Khóa ứng dụng sẽ tạm bỏ qua cho tới khi bạn đặt PIN hoặc vân tay",
                                                "No device screen lock set — App & chat lock stays bypassed until you add a PIN or biometric"
                                        ),
                                        Toast.LENGTH_LONG
                                ).show();
                            } else if (!wasPendingRestart && LocketPatchesSettings.isPendingRestart()) {
                                showRestartBanner();
                            }
                        }
                        : null;

                String featTitle = LocketI18n.featureTitle(feature);
                String featSubtitle = LocketI18n.featureSubtitle(feature);
                View row = ui.addToggleRow(
                        card,
                        feature.iconDrawable,
                        iconTint,
                        iconBg,
                        featTitle,
                        featSubtitle,
                        feature.mode,
                        LocketPatchesSettings.isEnabled(feature),
                        listener,
                        this::showRestartBanner
                );
                featureRowRef[0] = row;
                if (feature.isToggleable()) {
                    pauseAffectedRows.add(row);
                }

                LocketSheetComponents.OptionGroupViews group = null;
                StringBuilder optionKeywords = new StringBuilder();
                List<LocketPatchOption> options = LocketPatchOption.forFeature(feature);
                if (!options.isEmpty()) {
                    // Tighten parent bottom padding so the nested summary strip groups cleanly with its owner.
                    row.setPadding(theme.dp(14), theme.dp(13), theme.dp(14), theme.dp(8));

                    final LocketSheetComponents.OptionGroupViews createdGroup = ui.addCollapsibleOptionGroup(
                            card,
                            LocketPatchesSettings.formatFeatureOptionsSummary(currentFeature)
                    );
                    group = createdGroup;
                    final List<Runnable> optRefreshers = new ArrayList<>();
                    for (final LocketPatchOption option : options) {
                        String optTitle = LocketI18n.optionTitle(option);
                        String optSubtitle = LocketI18n.optionSubtitle(option);
                        optionKeywords.append(' ').append(optTitle).append(' ').append(optSubtitle)
                                .append(' ').append(option.title).append(' ').append(option.subtitle);
                        Runnable restartHook = option.isLive() ? null : this::showRestartBanner;
                        if (option.type == LocketPatchOption.Type.BOOL) {
                            final View optRow = ui.addOptionToggleRow(
                                    createdGroup.trayContainer,
                                    optTitle,
                                    optSubtitle,
                                    LocketPatchesSettings.getOptionBoolean(option),
                                    checked -> {
                                        LocketPatchesSettings.setOptionBoolean(hostActivity, option, checked);
                                        createdGroup.refreshSummary(LocketPatchesSettings.formatFeatureOptionsSummary(currentFeature));
                                    },
                                    restartHook
                            );
                            optRefreshers.add(() -> syncRowToggle(optRow, LocketPatchesSettings.getOptionBoolean(option)));
                        } else {
                            final TextView[] chipRef = new TextView[1];
                            boolean isEmoji = option.type == LocketPatchOption.Type.EMOJI_TEXT;
                            TextView chip = ui.addOptionValueRow(
                                    createdGroup.trayContainer,
                                    optTitle,
                                    LocketPatchesSettings.formatOptionValue(option),
                                    isEmoji,
                                    () -> {
                                        Runnable openPicker = () -> new LocketOptionPickerDialog(
                                                hostActivity,
                                                theme,
                                                option,
                                                () -> {
                                                    if (chipRef[0] != null) {
                                                        chipRef[0].setText(LocketPatchesSettings.formatOptionValue(option));
                                                    }
                                                    createdGroup.refreshSummary(LocketPatchesSettings.formatFeatureOptionsSummary(currentFeature));
                                                    if (currentFeature == LocketPatchFeature.ANTI_UNSEND && clearUnsentSubtitle != null) {
                                                        clearUnsentSubtitle.setText(buildClearUnsentSubtitle());
                                                    }
                                                    if (restartHook != null) {
                                                        restartHook.run();
                                                    }
                                                }
                                        ).show();
                                        if (option == LocketPatchOption.APP_LOCK_SCOPE
                                                || option == LocketPatchOption.APP_LOCK_TIMEOUT_SEC) {
                                            LocketAppLock.authenticateAction(
                                                    hostActivity,
                                                    LocketI18n.tr("Xác thực thay đổi khóa", "Authenticate lock settings"),
                                                    LocketI18n.tr("Xác nhận danh tính trước khi đổi phạm vi hoặc thời gian khóa", "Verify identity before changing lock scope or timeout"),
                                                    openPicker
                                            );
                                        } else {
                                            openPicker.run();
                                        }
                                    }
                            );
                            chipRef[0] = chip;
                            optRefreshers.add(() -> {
                                if (chipRef[0] != null) {
                                    chipRef[0].setText(LocketPatchesSettings.formatOptionValue(option));
                                }
                            });
                        }
                    }
                    featureOptionGroups.put(currentFeature, createdGroup);
                    featureOptionRefreshers.put(currentFeature, optRefreshers);
                }

                registerSearchEntry(
                        row,
                        group,
                        LocketI18n.sectionHeader(section) + " " + section.header + " "
                                + featTitle + " " + featSubtitle + " "
                                + feature.title + " " + feature.subtitle + " "
                                + LocketI18n.toggleModeLabel(feature.mode) + " " + feature.mode.label,
                        optionKeywords.toString()
                );

                if (feature == LocketPatchFeature.VIETNAMESE_CAPTION_PRESETS) {
                    customCaptionsSubtitle = ui.addActionRow(
                            card,
                            "ic_sparkle",
                            LocketTheme.COLOR_GOLD,
                            LocketTheme.COLOR_GOLD_TINT,
                            LocketI18n.tr("Studio thẻ chú thích tự tạo", "Custom caption card studio"),
                            buildCustomCaptionsSubtitle(),
                            LocketTheme.COLOR_WHITE,
                            () -> new LocketCustomCaptionsDialog(
                                    hostActivity,
                                    theme,
                                    () -> {
                                        if (customCaptionsSubtitle != null) {
                                            customCaptionsSubtitle.setText(buildCustomCaptionsSubtitle());
                                        }
                                        showRestartBanner();
                                    }
                            ).show()
                    );
                    View customCapRow = (View) customCaptionsSubtitle.getParent().getParent();
                    registerSearchEntry(
                            customCapRow,
                            null,
                            LocketI18n.sectionHeader(section) + " " + featTitle + " studio the chu thich tu tao custom caption card gradient emoji overlay",
                            "",
                            this::isCustomCaptionsLauncherActive
                    );
                }
                if (feature == LocketPatchFeature.ANTI_UNSEND) {
                    clearUnsentSubtitle = ui.addActionRow(
                            card,
                            "ic_delete",
                            LocketTheme.COLOR_WHITE,
                            LocketTheme.COLOR_WHITE_08,
                            LocketI18n.tr("Xóa tin nhắn thu hồi đã lưu", "Clear saved unsent messages"),
                            buildClearUnsentSubtitle(),
                            LocketTheme.COLOR_WHITE,
                            this::confirmClearSavedUnsent
                    );
                    View clearUnsentRow = (View) clearUnsentSubtitle.getParent().getParent();
                    registerSearchEntry(
                            clearUnsentRow,
                            null,
                            LocketI18n.sectionHeader(section) + " " + featTitle + " xoa tin nhan thu hoi clear saved unsent messages erase disk vault",
                            ""
                    );
                }
                if (feature == friendMuteAnchor) {
                    LocketFriendMuteStore.init(hostActivity);
                    friendMuteSubtitle = ui.addActionRow(
                            card,
                            "ic_eye_slash",
                            LocketTheme.COLOR_GOLD,
                            LocketTheme.COLOR_GOLD_TINT,
                            LocketI18n.tr("Quản lý bạn bè đã tắt tiếng / ẩn", "Manage muted friends"),
                            buildFriendMuteSubtitle(),
                            LocketTheme.COLOR_WHITE,
                            this::openFriendMuteDialog
                    );
                    View friendMuteRow = (View) friendMuteSubtitle.getParent().getParent();
                    registerSearchEntry(
                            friendMuteRow,
                            null,
                            LocketI18n.sectionHeader(section) + " quan ly ban be an tat tieng local friend feed mute per-friend notification mute manage muted friends hide silence uid",
                            "",
                            this::isFriendMuteLauncherActive
                    );
                }
                if (feature == LocketPatchFeature.BULK_SAVE_MOMENTS) {
                    bulkSaveSubtitle = ui.addActionRow(
                            card,
                            "ic_save",
                            LocketTheme.COLOR_GOLD,
                            LocketTheme.COLOR_GOLD_TINT,
                            LocketI18n.tr("Mở trình tải hàng loạt khoảnh khắc", "Open bulk moment downloader"),
                            buildBulkSaveSubtitle(),
                            LocketTheme.COLOR_WHITE,
                            () -> LocketBulkSaveDialog.show(hostActivity)
                    );
                    View bulkSaveRow = (View) bulkSaveSubtitle.getParent().getParent();
                    registerSearchEntry(
                            bulkSaveRow,
                            null,
                            LocketI18n.sectionHeader(section) + " " + featTitle + " tai hang loat khoanh khac open bulk moment downloader batch save photos videos dcim gallery",
                            "",
                            this::isBulkSaveLauncherActive
                    );
                }
                if (feature == LocketPatchFeature.CHAT_EXPORT) {
                    chatExportSubtitle = ui.addActionRow(
                            card,
                            "ic_nav_share",
                            LocketTheme.COLOR_GOLD,
                            LocketTheme.COLOR_GOLD_TINT,
                            LocketI18n.tr("Xuất lịch sử hội thoại chat", "Export chat conversations"),
                            LocketI18n.tr(
                                    "Chọn tin nhắn 1-1 và Nhóm chat để xuất ra tệp .txt hoặc .json",
                                    "Select 1-on-1 DM and Group Chat threads to export as .txt or .json"
                            ),
                            LocketTheme.COLOR_WHITE,
                            () -> LocketAppLock.authenticateAction(
                                    hostActivity,
                                    LocketI18n.tr("Xác thực xuất hội thoại", "Authenticate chat export"),
                                    LocketI18n.tr("Xác nhận danh tính để mở lịch sử chat", "Verify identity before exporting chat history"),
                                    () -> LocketChatExportDialog.show(hostActivity)
                            )
                    );
                    View chatExportRow = (View) chatExportSubtitle.getParent().getParent();
                    registerSearchEntry(
                            chatExportRow,
                            null,
                            LocketI18n.sectionHeader(section) + " " + featTitle + " xuat lich su hoi thoai export chat conversations dm direct messages group chats txt json unsent",
                            "",
                            this::isChatExportLauncherActive
                    );
                }
                if (feature == LocketPatchFeature.REMOTE_CONFIG_EXPLORER) {
                    rcExplorerSubtitle = ui.addActionRow(
                            card,
                            "ic_admin_panel_settings",
                            LocketTheme.COLOR_GOLD,
                            LocketTheme.COLOR_GOLD_TINT,
                            LocketI18n.tr("Mở trình duyệt Remote Config", "Open Remote Config explorer"),
                            buildRcExplorerSubtitle(),
                            LocketTheme.COLOR_WHITE,
                            () -> new LocketRemoteConfigDialog(
                                    hostActivity,
                                    theme,
                                    () -> {
                                        if (rcExplorerSubtitle != null) {
                                            rcExplorerSubtitle.setText(buildRcExplorerSubtitle());
                                        }
                                        showRestartBanner();
                                    }
                            ).show()
                    );
                    View rcRow = (View) rcExplorerSubtitle.getParent().getParent();
                    registerSearchEntry(
                            rcRow,
                            null,
                            LocketI18n.sectionHeader(section) + " " + featTitle + " mo trinh duyet open remote config explorer firebase override keys",
                            ""
                    );
                }
                if (feature == LocketPatchFeature.APP_ICON_STUDIO) {
                    appIconStudioSubtitle = ui.addActionRow(
                            card,
                            "ic_gold_heart",
                            LocketTheme.COLOR_GOLD,
                            LocketTheme.COLOR_GOLD_TINT,
                            LocketI18n.tr("Mở kho chọn 35 biểu tượng", "Open 35-icon launcher picker"),
                            buildAppIconStudioSubtitle(),
                            LocketTheme.COLOR_WHITE,
                            () -> new LocketAppIconDialog(hostActivity, theme, () -> {
                                if (appIconStudioSubtitle != null) {
                                    appIconStudioSubtitle.setText(buildAppIconStudioSubtitle());
                                }
                            }).show()
                    );
                    View iconRow = (View) appIconStudioSubtitle.getParent().getParent();
                    registerSearchEntry(
                            iconRow,
                            null,
                            LocketI18n.sectionHeader(section) + " " + featTitle + " doi bieu tuong app icon studio gold pastel neon waves flowers year of the horse",
                            "",
                            () -> LocketPatchesSettings.isApplied(LocketPatchFeature.APP_ICON_STUDIO)
                                    && LocketPatchesSettings.isActive(LocketPatchFeature.APP_ICON_STUDIO)
                    );
                }
                if (feature == LocketPatchFeature.WEATHER_LOCATION_SPOOFER) {
                    spooferStudioSubtitle = ui.addActionRow(
                            card,
                            "ic_search",
                            LocketTheme.COLOR_GOLD,
                            LocketTheme.COLOR_GOLD_TINT,
                            LocketI18n.tr("Cài đặt địa điểm giả lập tùy chỉnh", "Configure custom spoofed location"),
                            buildSpooferStudioSubtitle(),
                            LocketTheme.COLOR_WHITE,
                            () -> new LocketOverlaySpooferDialog(hostActivity, theme, () -> {
                                if (spooferStudioSubtitle != null) {
                                    spooferStudioSubtitle.setText(buildSpooferStudioSubtitle());
                                }
                                updateFeatureOptionRowStates(LocketPatchFeature.WEATHER_LOCATION_SPOOFER);
                            }).show()
                    );
                    View spoofRow = (View) spooferStudioSubtitle.getParent().getParent();
                    registerSearchEntry(
                            spoofRow,
                            null,
                            LocketI18n.sectionHeader(section) + " " + featTitle + " gia lap dia diem thoi tiet weather location spoofer tokyo paris da lat",
                            "",
                            () -> LocketPatchesSettings.isApplied(LocketPatchFeature.WEATHER_LOCATION_SPOOFER)
                                    && LocketPatchesSettings.isActive(LocketPatchFeature.WEATHER_LOCATION_SPOOFER)
                    );
                }
                if (feature == LocketPatchFeature.PRO_CAMERA_STUDIO) {
                    TextView photoSub = ui.addActionRow(
                            card,
                            "ic_photo_library",
                            LocketTheme.COLOR_GOLD,
                            LocketTheme.COLOR_GOLD_TINT,
                            LocketI18n.tr("Mở Studio Ghép ảnh Photobooth (2×2 / 4-Strip)", "Open Photobooth & Collage Studio (2×2 / 4-Strip)"),
                            LocketI18n.tr(
                                    "Ghép 2–4 ảnh vuông 1440×1440px lưu thẳng vào DCIM/Locket để đăng ngay",
                                    "Craft 2–4 photo 1440×1440px collages saved straight to DCIM/Locket"
                            ),
                            LocketTheme.COLOR_WHITE,
                            () -> new LocketPhotoboothDialog(hostActivity, theme).show()
                    );
                    View photoRow = (View) photoSub.getParent().getParent();
                    registerSearchEntry(
                            photoRow,
                            null,
                            LocketI18n.sectionHeader(section) + " " + featTitle + " photobooth collage ghep anh 2x2 4 strip polaroid leica studio",
                            "",
                            () -> LocketPatchesSettings.isApplied(LocketPatchFeature.PRO_CAMERA_STUDIO)
                                    && LocketPatchesSettings.isActive(LocketPatchFeature.PRO_CAMERA_STUDIO)
                    );
                }
                if (feature == LocketPatchFeature.AUTO_SAVE_VIP_MOMENTS) {
                    LocketVipStore.init(hostActivity);
                    vipAutoSaveSubtitle = ui.addActionRow(
                            card,
                            "ic_sparkle",
                            LocketTheme.COLOR_GOLD,
                            LocketTheme.COLOR_GOLD_TINT,
                            LocketI18n.tr("Chọn danh sách bạn bè VIP tự lưu", "Manage VIP friends auto-save list"),
                            buildVipAutoSaveSubtitle(),
                            LocketTheme.COLOR_WHITE,
                            () -> new LocketVipDialog(hostActivity, theme, () -> {
                                if (vipAutoSaveSubtitle != null) {
                                    vipAutoSaveSubtitle.setText(buildVipAutoSaveSubtitle());
                                }
                            }).show()
                    );
                    View vipRow = (View) vipAutoSaveSubtitle.getParent().getParent();
                    registerSearchEntry(
                            vipRow,
                            null,
                            LocketI18n.sectionHeader(section) + " " + featTitle + " vip friends crush auto save tu dong luu anh ban than",
                            "",
                            () -> LocketPatchesSettings.isApplied(LocketPatchFeature.AUTO_SAVE_VIP_MOMENTS)
                                    && LocketPatchesSettings.isActive(LocketPatchFeature.AUTO_SAVE_VIP_MOMENTS)
                    );
                }
                if (feature == LocketPatchFeature.LOCKET_WRAPPED_STATS) {
                    TextView statsSub = ui.addActionRow(
                            card,
                            "ic_sparkle",
                            LocketTheme.COLOR_GOLD,
                            LocketTheme.COLOR_GOLD_TINT,
                            LocketI18n.tr("Mở bảng thống kê Locket Wrapped", "Open Locket Wrapped Analytics"),
                            LocketI18n.tr(
                                    "Xem BXH Top 10 bạn thân, chuỗi ngày, khung giờ đỉnh & xuất thẻ 1080×1080",
                                    "View Top 10 Friends leaderboard, streak, peak hour & export 1080×1080 card"
                            ),
                            LocketTheme.COLOR_WHITE,
                            () -> new LocketStatsDialog(hostActivity, theme).show()
                    );
                    View statsRow = (View) statsSub.getParent().getParent();
                    registerSearchEntry(
                            statsRow,
                            null,
                            LocketI18n.sectionHeader(section) + " " + featTitle + " locket wrapped stats analytics thong ke bxh ban than streak export card",
                            "",
                            () -> LocketPatchesSettings.isApplied(LocketPatchFeature.LOCKET_WRAPPED_STATS)
                                    && LocketPatchesSettings.isActive(LocketPatchFeature.LOCKET_WRAPPED_STATS)
                    );
                }
                if (feature == LocketPatchFeature.CUSTOM_LUT_3D_STUDIO) {
                    LocketLutEngine.init(hostActivity);
                    lutStudioSubtitle = ui.addActionRow(
                            card,
                            "ic_sparkle",
                            LocketTheme.COLOR_GOLD,
                            LocketTheme.COLOR_GOLD_TINT,
                            LocketI18n.tr("Mở Studio Màu Điện Ảnh 3D LUT (.cube)", "Open Cinema 3D LUT (.cube) Studio"),
                            buildLutStudioSubtitle(),
                            LocketTheme.COLOR_WHITE,
                            () -> new LocketLutStudioDialog(hostActivity, theme, () -> {
                                if (lutStudioSubtitle != null) {
                                    lutStudioSubtitle.setText(buildLutStudioSubtitle());
                                }
                                updateFeatureOptionRowStates(LocketPatchFeature.CUSTOM_LUT_3D_STUDIO);
                            }).show()
                    );
                    View lutRow = (View) lutStudioSubtitle.getParent().getParent();
                    registerSearchEntry(
                            lutRow,
                            null,
                            LocketI18n.sectionHeader(section) + " " + featTitle + " lut 3d cube kodak 2383 fuji eterna tokyo neon pastel nhap file mau dien anh",
                            "",
                            () -> LocketPatchesSettings.isApplied(LocketPatchFeature.CUSTOM_LUT_3D_STUDIO)
                                    && LocketPatchesSettings.isActive(LocketPatchFeature.CUSTOM_LUT_3D_STUDIO)
                    );
                }
                if (feature == LocketPatchFeature.EXIF_WATERMARK_SIGNATURE) {
                    signatureStudioSubtitle = ui.addActionRow(
                            card,
                            "ic_text",
                            LocketTheme.COLOR_GOLD,
                            LocketTheme.COLOR_GOLD_TINT,
                            LocketI18n.tr("Tùy chỉnh EXIF & Chữ ký nhiếp ảnh", "Customize EXIF & Photography Signature"),
                            buildSignatureStudioSubtitle(),
                            LocketTheme.COLOR_WHITE,
                            () -> new LocketSignatureDialog(hostActivity, theme, () -> {
                                if (signatureStudioSubtitle != null) {
                                    signatureStudioSubtitle.setText(buildSignatureStudioSubtitle());
                                }
                                updateFeatureOptionRowStates(LocketPatchFeature.EXIF_WATERMARK_SIGNATURE);
                            }).show()
                    );
                    View sigRow = (View) signatureStudioSubtitle.getParent().getParent();
                    registerSearchEntry(
                            sigRow,
                            null,
                            LocketI18n.sectionHeader(section) + " " + featTitle + " exif watermark signature chu ky nhiep anh leica fujifilm hasselblad thong so",
                            "",
                            () -> LocketPatchesSettings.isApplied(LocketPatchFeature.EXIF_WATERMARK_SIGNATURE)
                                    && LocketPatchesSettings.isActive(LocketPatchFeature.EXIF_WATERMARK_SIGNATURE)
                    );
                }
                if (feature == LocketPatchFeature.LOCAL_DRAFTS_VAULT) {
                    LocketDraftsManager.init(hostActivity);
                    draftsVaultSubtitle = ui.addActionRow(
                            card,
                            "ic_save",
                            LocketTheme.COLOR_GOLD,
                            LocketTheme.COLOR_GOLD_TINT,
                            LocketI18n.tr("Mở Kho Nháp Cục Bộ (Drafts Vault)", "Open Local Drafts Vault"),
                            buildDraftsVaultSubtitle(),
                            LocketTheme.COLOR_WHITE,
                            () -> new LocketDraftsDialog(hostActivity, theme, () -> {
                                if (draftsVaultSubtitle != null) {
                                    draftsVaultSubtitle.setText(buildDraftsVaultSubtitle());
                                }
                            }).show()
                    );
                    View draftRow = (View) draftsVaultSubtitle.getParent().getParent();
                    registerSearchEntry(
                            draftRow,
                            null,
                            LocketI18n.sectionHeader(section) + " " + featTitle + " kho nhap drafts vault luu anh chup khong mat anh khi huy",
                            "",
                            () -> LocketPatchesSettings.isApplied(LocketPatchFeature.LOCAL_DRAFTS_VAULT)
                    );
                }
                if (feature == LocketPatchFeature.DOODLE_BLUR_EDITOR) {
                    TextView editorSub = ui.addActionRow(
                            card,
                            "ic_photo_library",
                            LocketTheme.COLOR_GOLD,
                            LocketTheme.COLOR_GOLD_TINT,
                            LocketI18n.tr("Mở Xưởng Vẽ Tay & Làm Mờ Riêng Tư", "Open Doodle & Privacy Blur Studio"),
                            LocketI18n.tr(
                                    "Vẽ tay 8 màu, cọ làm mờ Mosaic che mặt/biển số xe, đóng chữ & xuất DCIM/Locket",
                                    "8-color freehand draw, mosaic privacy blur brush, text stamps & DCIM/Locket export"
                            ),
                            LocketTheme.COLOR_WHITE,
                            () -> new LocketPhotoEditorDialog(hostActivity, theme, null).show()
                    );
                    View edRow = (View) editorSub.getParent().getParent();
                    registerSearchEntry(
                            edRow,
                            null,
                            LocketI18n.sectionHeader(section) + " " + featTitle + " doodle ve tay lam mo mosaic privacy blur editor chinh anh che mat bien so",
                            "",
                            () -> LocketPatchesSettings.isApplied(LocketPatchFeature.DOODLE_BLUR_EDITOR)
                                    && LocketPatchesSettings.isActive(LocketPatchFeature.DOODLE_BLUR_EDITOR)
                    );
                }
                if (feature == LocketPatchFeature.MEMORIES_CALENDAR_FAVORITES) {
                    LocketFavoritesStore.init(hostActivity);
                    TextView memSub = ui.addActionRow(
                            card,
                            "ic_sparkle",
                            LocketTheme.COLOR_GOLD,
                            LocketTheme.COLOR_GOLD_TINT,
                            LocketI18n.tr("Mở Lịch Ký Ức, Yêu Thích ★ & Giữ Chuỗi", "Open Memories Calendar, Favorites ★ & Streak"),
                            LocketI18n.tr(
                                    "Lịch nhiệt từng ngày, " + LocketFavoritesStore.getCount(hostActivity) + " ảnh Yêu thích ★ & nhắc giữ chuỗi lửa",
                                    "Daily heatmap calendar, " + LocketFavoritesStore.getCount(hostActivity) + " pinned ★ Favorites & Streak Guard"
                            ),
                            LocketTheme.COLOR_WHITE,
                            () -> new LocketMemoriesDialog(hostActivity, theme).show()
                    );
                    View memRow = (View) memSub.getParent().getParent();
                    registerSearchEntry(
                            memRow,
                            null,
                            LocketI18n.sectionHeader(section) + " " + featTitle + " lich ky uc memories calendar heatmap favorites yeu thich ghim streak guard giu chuoi",
                            "",
                            () -> LocketPatchesSettings.isApplied(LocketPatchFeature.MEMORIES_CALENDAR_FAVORITES)
                                    && LocketPatchesSettings.isActive(LocketPatchFeature.MEMORIES_CALENDAR_FAVORITES)
                    );
                }
                if (feature == LocketPatchFeature.VIP_WIDGET_STUDIO) {
                    vipWidgetStudioSubtitle = ui.addActionRow(
                            card,
                            "ic_gold_heart",
                            LocketTheme.COLOR_GOLD,
                            LocketTheme.COLOR_GOLD_TINT,
                            LocketI18n.tr("Mở Studio Widget VIP & Khung Viền", "Open VIP Home Widget & Frame Studio"),
                            buildVipWidgetStudioSubtitle(),
                            LocketTheme.COLOR_WHITE,
                            () -> new LocketVipWidgetDialog(hostActivity, theme, () -> {
                                if (vipWidgetStudioSubtitle != null) {
                                    vipWidgetStudioSubtitle.setText(buildVipWidgetStudioSubtitle());
                                }
                                updateFeatureOptionRowStates(LocketPatchFeature.VIP_WIDGET_STUDIO);
                            }).show()
                    );
                    View vwRow = (View) vipWidgetStudioSubtitle.getParent().getParent();
                    registerSearchEntry(
                            vwRow,
                            null,
                            LocketI18n.sectionHeader(section) + " " + featTitle + " vip widget slideshow khung vien gold glow neon cyber polaroid man hinh chinh",
                            "",
                            () -> LocketPatchesSettings.isApplied(LocketPatchFeature.VIP_WIDGET_STUDIO)
                                    && LocketPatchesSettings.isActive(LocketPatchFeature.VIP_WIDGET_STUDIO)
                    );
                }
                if (feature == LocketPatchFeature.CUSTOM_APP_FONT) {
                    TextView fontSub = ui.addActionRow(
                            card,
                            "ic_text",
                            LocketTheme.COLOR_GOLD,
                            LocketTheme.COLOR_GOLD_TINT,
                            LocketI18n.tr("Mở Studio Phông Chữ & Nạp .TTF/.OTF", "Open Global Font & .TTF/.OTF Studio"),
                            LocketI18n.tr(
                                    "Xem trước trực tiếp 6 kiểu chữ hệ thống hoặc nhập file .ttf / .otf riêng",
                                    "Live preview 6 curated typefaces or import your own .ttf / .otf font file"
                            ),
                            LocketTheme.COLOR_WHITE,
                            () -> new LocketFontStudioDialog(hostActivity, theme, () -> {
                                updateFeatureOptionRowStates(LocketPatchFeature.CUSTOM_APP_FONT);
                                showRestartBanner();
                            }).show()
                    );
                    View fontRow = (View) fontSub.getParent().getParent();
                    registerSearchEntry(
                            fontRow,
                            null,
                            LocketI18n.sectionHeader(section) + " " + featTitle + " font phong chu ttf otf serif monospace typeface studio",
                            "",
                            () -> LocketPatchesSettings.isApplied(LocketPatchFeature.CUSTOM_APP_FONT)
                                    && LocketPatchesSettings.isActive(LocketPatchFeature.CUSTOM_APP_FONT)
                    );
                }
                if (feature == LocketPatchFeature.CUSTOM_GOLD_COLOR) {
                    TextView accentSub = ui.addActionRow(
                            card,
                            "ic_sparkle",
                            LocketTheme.COLOR_GOLD,
                            LocketTheme.COLOR_GOLD_TINT,
                            LocketI18n.tr("Mở Bảng Màu Gold & Điểm Nhấn", "Open Gold Theme & Accent Studio"),
                            LocketI18n.tr(
                                    "Chọn 1 trong 8 màu chuẩn Locket (Vàng, Hồng Neon, Cyber Cyan, Lavender...) có xem trước",
                                    "Pick from 8 curated Locket palette colors (Gold, Hot Pink, Cyber Cyan, Lavender...) with live preview"
                            ),
                            LocketTheme.COLOR_WHITE,
                            () -> new LocketAccentColorStudioDialog(hostActivity, theme, () -> {
                                updateFeatureOptionRowStates(LocketPatchFeature.CUSTOM_GOLD_COLOR);
                            }).show()
                    );
                    View accRow = (View) accentSub.getParent().getParent();
                    registerSearchEntry(
                            accRow,
                            null,
                            LocketI18n.sectionHeader(section) + " " + featTitle + " gold color mau sac diem nhan accent pink cyan lavender palette",
                            "",
                            () -> LocketPatchesSettings.isApplied(LocketPatchFeature.CUSTOM_GOLD_COLOR)
                                    && LocketPatchesSettings.isActive(LocketPatchFeature.CUSTOM_GOLD_COLOR)
                    );
                }
                if (feature == LocketPatchFeature.NIGHT_BOOST_OPTICAL_PRO) {
                    TextView hwSub = ui.addActionRow(
                            card,
                            "ic_moon_stars",
                            LocketTheme.COLOR_GOLD,
                            LocketTheme.COLOR_GOLD_TINT,
                            LocketI18n.tr("Mở Studio Phần Cứng Pro & Zoom Nhanh", "Open Hardware Pro & Quick Zoom Studio"),
                            LocketI18n.tr(
                                    "Thông số ISO/Shutter trực tiếp, nút Zoom mượt, Night Boost, LED Dimmer 10–100% & Khóa AE/AF",
                                    "Live ISO/shutter telemetry, Smooth Zoom triggers, Night Boost, LED Torch dimmer & AE/AF Lock"
                            ),
                            LocketTheme.COLOR_WHITE,
                            () -> new LocketCameraHardwareDialog(hostActivity, theme, () -> {
                                updateFeatureOptionRowStates(LocketPatchFeature.NIGHT_BOOST_OPTICAL_PRO);
                            }).show()
                    );
                    View hwRow = (View) hwSub.getParent().getParent();
                    registerSearchEntry(
                            hwRow,
                            null,
                            LocketI18n.sectionHeader(section) + " " + featTitle + " hardware pro night low light boost torch dimmer ae af lock zoom studio iso",
                            "",
                            () -> LocketPatchesSettings.isApplied(LocketPatchFeature.NIGHT_BOOST_OPTICAL_PRO)
                                    && LocketPatchesSettings.isActive(LocketPatchFeature.NIGHT_BOOST_OPTICAL_PRO)
                    );
                }
                if (feature == LocketPatchFeature.DUAL_CAMERA_PIP) {
                    TextView dualSub = ui.addActionRow(
                            card,
                            "ic_camera_flip",
                            LocketTheme.COLOR_GOLD,
                            LocketTheme.COLOR_GOLD_TINT,
                            LocketI18n.tr("Mở Studio Camera Kép Dual-Cam PiP", "Open Dual-Camera PiP Studio (BeReal)"),
                            LocketI18n.tr(
                                    "Bật chụp Dual-Cam 2 bước, chọn góc/viền Gold Glow hoặc ghép 2 ảnh thư viện 1080×1080",
                                    "Arm 2-shot BeReal Dual-Cam capture, style PiP border/corner or merge 2 gallery photos"
                            ),
                            LocketTheme.COLOR_WHITE,
                            () -> new LocketDualCamStudioDialog(hostActivity, theme, () -> {
                                updateFeatureOptionRowStates(LocketPatchFeature.DUAL_CAMERA_PIP);
                            }).show()
                    );
                    View dualRow = (View) dualSub.getParent().getParent();
                    registerSearchEntry(
                            dualRow,
                            null,
                            LocketI18n.sectionHeader(section) + " " + featTitle + " dual cam pip bereal hai camera ghep anh selfie studio",
                            "",
                            () -> LocketPatchesSettings.isApplied(LocketPatchFeature.DUAL_CAMERA_PIP)
                                    && LocketPatchesSettings.isActive(LocketPatchFeature.DUAL_CAMERA_PIP)
                    );
                }
                if (feature == LocketPatchFeature.STORY_CARD_STUDIO) {
                    TextView stSub = ui.addActionRow(
                            card,
                            "ic_nav_share",
                            LocketTheme.COLOR_GOLD,
                            LocketTheme.COLOR_GOLD_TINT,
                            LocketI18n.tr("Mở Studio Thẻ Story IG / TikTok 9:16", "Open 9:16 IG / TikTok Story Card Studio"),
                            LocketI18n.tr(
                                    "Biến ảnh Locket thành thẻ Story 1080×1920 cực chất với 5 chủ đề Kính Mờ, AMOLED, Polaroid, Leica, Neon",
                                    "Turn any Locket photo into a watermark-free 1080×1920 Story card with 5 aesthetic themes"
                            ),
                            LocketTheme.COLOR_WHITE,
                            () -> new LocketStoryCardDialog(hostActivity, theme, () -> {
                                updateFeatureOptionRowStates(LocketPatchFeature.STORY_CARD_STUDIO);
                            }).show()
                    );
                    View stRow = (View) stSub.getParent().getParent();
                    registerSearchEntry(
                            stRow,
                            null,
                            LocketI18n.sectionHeader(section) + " " + featTitle + " story card 9:16 instagram tiktok ig share frosted glass polaroid export",
                            "",
                            () -> LocketPatchesSettings.isApplied(LocketPatchFeature.STORY_CARD_STUDIO)
                                    && LocketPatchesSettings.isActive(LocketPatchFeature.STORY_CARD_STUDIO)
                    );
                }
                if (feature == LocketPatchFeature.CAPTION_TEMPLATES_STUDIO) {
                    TextView tplSub = ui.addActionRow(
                            card,
                            "ic_text",
                            LocketTheme.COLOR_GOLD,
                            LocketTheme.COLOR_GOLD_TINT,
                            LocketI18n.tr("Mở Kho Mẫu Chú Thích & Kaomoji", "Open Caption Templates & Snippets Studio"),
                            LocketI18n.tr(
                                    "20+ mẫu chú thích trend, kaomoji & mẫu tự tạo — chạm 1 phát sao chép dán ngay",
                                    "20+ curated caption templates, aesthetic kaomojis & custom snippets with 1-tap copy"
                            ),
                            LocketTheme.COLOR_WHITE,
                            () -> new LocketCaptionTemplatesDialog(hostActivity, theme).show()
                    );
                    View tplRow = (View) tplSub.getParent().getParent();
                    registerSearchEntry(
                            tplRow,
                            null,
                            LocketI18n.sectionHeader(section) + " " + featTitle + " caption template snippet kaomoji mau chu thich sao chep copy",
                            "",
                            () -> LocketPatchesSettings.isApplied(LocketPatchFeature.CAPTION_TEMPLATES_STUDIO)
                                    && LocketPatchesSettings.isActive(LocketPatchFeature.CAPTION_TEMPLATES_STUDIO)
                    );
                }
                if (feature == LocketPatchFeature.MUSIC_CAPTION_SPOOFER) {
                    TextView musSub = ui.addActionRow(
                            card,
                            "ic_music_note",
                            LocketTheme.COLOR_GOLD,
                            LocketTheme.COLOR_GOLD_TINT,
                            LocketI18n.tr("Mở Studio Fake Nhạc Đang Phát", "Open Now Playing Music Studio"),
                            LocketI18n.tr(
                                    "Chọn 8 bài hit VN/US hoặc tự nhập tên bài hát, ca sĩ, ảnh bìa & Spotify/Apple Music",
                                    "Pick from 8 hit presets or type custom song title, artist, cover & Spotify/Apple Music badge"
                            ),
                            LocketTheme.COLOR_WHITE,
                            () -> new LocketMusicSpooferDialog(hostActivity, theme, () -> {
                                updateFeatureOptionRowStates(LocketPatchFeature.MUSIC_CAPTION_SPOOFER);
                            }).show()
                    );
                    View musRow = (View) musSub.getParent().getParent();
                    registerSearchEntry(
                            musRow,
                            null,
                            LocketI18n.sectionHeader(section) + " " + featTitle + " music spotify apple nhac fake song title spoofer studio",
                            "",
                            () -> LocketPatchesSettings.isApplied(LocketPatchFeature.MUSIC_CAPTION_SPOOFER)
                                    && LocketPatchesSettings.isActive(LocketPatchFeature.MUSIC_CAPTION_SPOOFER)
                    );
                }
                if (feature == LocketPatchFeature.LIVE_DYNAMIC_BADGES) {
                    TextView bdgSub = ui.addActionRow(
                            card,
                            "ic_sparkle",
                            LocketTheme.COLOR_GOLD,
                            LocketTheme.COLOR_GOLD_TINT,
                            LocketI18n.tr("Mở Studio Nhãn Động (Pin & Đếm Ngày Yêu)", "Open Live Photo Badges Studio"),
                            LocketI18n.tr(
                                    "Xem trước & chỉnh nhãn % Pin điện thoại, Đếm ngày yêu (D+) và Nhạc mini in trực tiếp lên ảnh",
                                    "Preview & customize live Battery %, Love/Anniversary counter (D+) and Mini Music pills"
                            ),
                            LocketTheme.COLOR_WHITE,
                            () -> new LocketDynamicBadgeDialog(hostActivity, theme, () -> {
                                updateFeatureOptionRowStates(LocketPatchFeature.LIVE_DYNAMIC_BADGES);
                            }).show()
                    );
                    View bdgRow = (View) bdgSub.getParent().getParent();
                    registerSearchEntry(
                            bdgRow,
                            null,
                            LocketI18n.sectionHeader(section) + " " + featTitle + " battery pin badge love counter ngay yeu dynamic pill studio",
                            "",
                            () -> LocketPatchesSettings.isApplied(LocketPatchFeature.LIVE_DYNAMIC_BADGES)
                                    && LocketPatchesSettings.isActive(LocketPatchFeature.LIVE_DYNAMIC_BADGES)
                    );
                }
                if (feature == LocketPatchFeature.SELFIE_SCREEN_FLASH) {
                    TextView rlSub = ui.addActionRow(
                            card,
                            "ic_flash_small",
                            LocketTheme.COLOR_GOLD,
                            LocketTheme.COLOR_GOLD_TINT,
                            LocketI18n.tr("Mở Studio Đèn Selfie RGB (12 màu + #HEX)", "Open Studio RGB Ring Light (12 tones + #HEX)"),
                            LocketI18n.tr(
                                    "Chọn 12 màu đèn trợ sáng Selfie, nhập mã màu #RRGGBB tùy chỉnh & thử nháy đèn trực tiếp",
                                    "Pick from 12 RGB fill-light tones, enter custom #RRGGBB hex & audition full-screen flash"
                            ),
                            LocketTheme.COLOR_WHITE,
                            () -> new LocketRingLightDialog(hostActivity, theme, () -> {
                                updateFeatureOptionRowStates(LocketPatchFeature.SELFIE_SCREEN_FLASH);
                                if (LocketPatchesSettings.isPendingRestart()) {
                                    showRestartBanner();
                                }
                            }).show()
                    );
                    View rlRow = (View) rlSub.getParent().getParent();
                    registerSearchEntry(
                            rlRow,
                            null,
                            LocketI18n.sectionHeader(section) + " " + featTitle + " ring light den selfie rgb hex studio flash color",
                            "",
                            () -> LocketPatchesSettings.isApplied(LocketPatchFeature.SELFIE_SCREEN_FLASH)
                                    && LocketPatchesSettings.isActive(LocketPatchFeature.SELFIE_SCREEN_FLASH)
                    );
                }
                if (feature == LocketPatchFeature.BURST_PHOTOBOOTH_LIVE) {
                    TextView bpSub = ui.addActionRow(
                            card,
                            "ic_photo_library",
                            LocketTheme.COLOR_GOLD,
                            LocketTheme.COLOR_GOLD_TINT,
                            LocketI18n.tr("Mở Studio Photobooth & Bật Live Burst 4 ảnh", "Open Photobooth Studio & Arm 4-Shot Burst"),
                            LocketI18n.tr(
                                    "Bật chế độ chụp liên tiếp 2/4 ảnh tự ghép trực tiếp trên camera hoặc ghép ảnh từ thư viện",
                                    "Arm sequential 2/4-shot live camera bursts or craft 1440px collages from gallery"
                            ),
                            LocketTheme.COLOR_WHITE,
                            () -> new LocketPhotoboothDialog(hostActivity, theme).show()
                    );
                    View bpRow = (View) bpSub.getParent().getParent();
                    registerSearchEntry(
                            bpRow,
                            null,
                            LocketI18n.sectionHeader(section) + " " + featTitle + " burst photobooth 4 shot collage chup lien tiep studio",
                            "",
                            () -> LocketPatchesSettings.isApplied(LocketPatchFeature.BURST_PHOTOBOOTH_LIVE)
                                    && LocketPatchesSettings.isActive(LocketPatchFeature.BURST_PHOTOBOOTH_LIVE)
                    );
                }
                if (feature == LocketPatchFeature.HALF_FRAME_DIPTYCH) {
                    TextView hfSub = ui.addActionRow(
                            card,
                            "ic_photo_camera",
                            LocketTheme.COLOR_GOLD,
                            LocketTheme.COLOR_GOLD_TINT,
                            LocketI18n.tr("Mở Studio Phim 35mm Half-Frame (2-in-1)", "Open 35mm Half-Frame Diptych Studio"),
                            LocketI18n.tr(
                                    "Bật chụp Half-Frame 2 bước kiểu Olympus Pen F hoặc ghép 2 ảnh thư viện 1080×1080 Kodak Sprocket",
                                    "Arm 2-shot Olympus Pen F Half-Frame capture or compose 2 gallery photos into a 1080×1080 film strip"
                            ),
                            LocketTheme.COLOR_WHITE,
                            () -> new LocketHalfFrameDialog(hostActivity, theme, () -> {
                                updateFeatureOptionRowStates(LocketPatchFeature.HALF_FRAME_DIPTYCH);
                            }).show()
                    );
                    View hfRow = (View) hfSub.getParent().getParent();
                    registerSearchEntry(
                            hfRow,
                            null,
                            LocketI18n.sectionHeader(section) + " " + featTitle + " half frame diptych 35mm olympus pen kodak sprocket studio",
                            "",
                            () -> LocketPatchesSettings.isApplied(LocketPatchFeature.HALF_FRAME_DIPTYCH)
                                    && LocketPatchesSettings.isActive(LocketPatchFeature.HALF_FRAME_DIPTYCH)
                    );
                }
                if (feature == LocketPatchFeature.MECHANICAL_SHUTTER_SOUND) {
                    TextView shSub = ui.addActionRow(
                            card,
                            "ic_music_note",
                            LocketTheme.COLOR_GOLD,
                            LocketTheme.COLOR_GOLD_TINT,
                            LocketI18n.tr("🔊 Nghe thử tiếng cò chụp cơ học", "🔊 Preview mechanical shutter sound"),
                            LocketI18n.tr(
                                    "Phát thử ngay âm thanh Leica M6 / Nikon F3 / Polaroid SX-70 đang chọn",
                                    "Audition the selected Leica M6, Nikon F3, or Polaroid SX-70 procedural shutter right now"
                            ),
                            LocketTheme.COLOR_WHITE,
                            () -> {
                                String prof = LocketPatchesSettings.getOptionString(LocketPatchOption.SHUTTER_SOUND_PROFILE);
                                int vol = LocketPatchesSettings.getOptionInt(LocketPatchOption.SHUTTER_SOUND_VOLUME_PCT);
                                LocketMechanicalShutter.playPreview(hostActivity, prof, vol);
                                Toast.makeText(hostActivity,
                                        LocketI18n.tr("🔊 Đang phát thử tiếng cò: " + prof, "🔊 Playing shutter preview: " + prof),
                                        Toast.LENGTH_SHORT).show();
                            }
                    );
                    View shRow = (View) shSub.getParent().getParent();
                    registerSearchEntry(
                            shRow,
                            null,
                            LocketI18n.sectionHeader(section) + " " + featTitle + " shutter sound leica nikon polaroid preview audio",
                            "",
                            () -> LocketPatchesSettings.isApplied(LocketPatchFeature.MECHANICAL_SHUTTER_SOUND)
                                    && LocketPatchesSettings.isActive(LocketPatchFeature.MECHANICAL_SHUTTER_SOUND)
                    );
                }
                if (feature == LocketPatchFeature.GHOST_FRIENDS_RADAR) {
                    TextView radSub = ui.addActionRow(
                            card,
                            "ic_search",
                            LocketTheme.COLOR_GOLD,
                            LocketTheme.COLOR_GOLD_TINT,
                            LocketI18n.tr("Mở Radar Bạn Bè Ngủ Đông (Offline)", "Open Ghost Friends & Activity Radar"),
                            LocketI18n.tr(
                                    "Soi top bạn bè lâu không đăng, bạn tích cực nhất, cú đêm & xuất thẻ PNG 1080×1080",
                                    "Inspect dormant Ghost friends, Top Active posters, Night Owls & export a 1080×1080 PNG card"
                            ),
                            LocketTheme.COLOR_WHITE,
                            () -> new LocketFriendRadarDialog(hostActivity, theme, () -> {
                                updateFeatureOptionRowStates(LocketPatchFeature.GHOST_FRIENDS_RADAR);
                            }).show()
                    );
                    View radRow = (View) radSub.getParent().getParent();
                    registerSearchEntry(
                            radRow,
                            null,
                            LocketI18n.sectionHeader(section) + " " + featTitle + " ghost friends radar ngu dong activity night owl studio",
                            "",
                            () -> LocketPatchesSettings.isApplied(LocketPatchFeature.GHOST_FRIENDS_RADAR)
                                    && LocketPatchesSettings.isActive(LocketPatchFeature.GHOST_FRIENDS_RADAR)
                    );
                }
                if (feature == LocketPatchFeature.PANIC_PRIVACY_SHIELD) {
                    TextView panSub = ui.addActionRow(
                            card,
                            "ic_eye_slash",
                            LocketTheme.COLOR_GOLD,
                            LocketTheme.COLOR_GOLD_TINT,
                            LocketI18n.tr("🛡️ Kích hoạt thử Khiên Ẩn Nhanh", "🛡️ Test Panic Privacy Shield now"),
                            LocketI18n.tr(
                                    "Bật ngay màn che Obsidian / Máy tính ngụy trang (giữ '=' trên Máy tính để mở lại)",
                                    "Engage the Obsidian Lock or Decoy Calculator curtain immediately (hold '=' on Calculator to unlock)"
                            ),
                            LocketTheme.COLOR_WHITE,
                            () -> {
                                dismiss();
                                LocketPanicShield.triggerPanicShield(hostActivity);
                            }
                    );
                    View panRow = (View) panSub.getParent().getParent();
                    registerSearchEntry(
                            panRow,
                            null,
                            LocketI18n.sectionHeader(section) + " " + featTitle + " panic shield privacy decoy calculator shake lock test",
                            "",
                            () -> LocketPatchesSettings.isApplied(LocketPatchFeature.PANIC_PRIVACY_SHIELD)
                                    && LocketPatchesSettings.isActive(LocketPatchFeature.PANIC_PRIVACY_SHIELD)
                    );
                }
            }
            if (card.getChildCount() > 0) {
                registerSearchSection(ui.addSection(content, LocketI18n.sectionHeader(section), card), card);
            }
        }

        // 3. Diagnostics & Utilities
        LinearLayout diagCard = ui.buildCard();
        TextView celebSubtitle = ui.addActionRow(
                diagCard,
                "ic_search",
                LocketTheme.COLOR_GOLD,
                LocketTheme.COLOR_GOLD_TINT,
                LocketI18n.tr("Tìm hồ sơ công khai / người nổi tiếng", "Find public profile / celebrity"),
                LocketI18n.tr(
                        "Tra cứu @username trên locket.cam và lấy link mời kết bạn",
                        "Look up any @username on locket.cam and extract its invite link"
                ),
                LocketTheme.COLOR_WHITE,
                this::showCelebrityLookupDialog
        );
        registerSearchEntry(
                (View) celebSubtitle.getParent().getParent(),
                null,
                "cong cu tim ho so nguoi noi tieng tools find public profile celebrity username lookup invite link locket.cam",
                ""
        );
        cacheManagerSubtitle = ui.addActionRow(
                diagCard,
                "ic_delete",
                LocketTheme.COLOR_GOLD,
                LocketTheme.COLOR_GOLD_TINT,
                LocketI18n.tr("Quản lý bộ nhớ đệm & dung lượng", "Storage & cache manager"),
                LocketI18n.tr(
                        "Xem dung lượng đệm ảnh Glide, video, tệp tạm camera và dọn sạch an toàn",
                        "Inspect Glide image cache, video cache, and camera temp files with 1-tap safe cleanup"
                ),
                LocketTheme.COLOR_WHITE,
                () -> new LocketCacheDialog(hostActivity, theme, null).show()
        );
        registerSearchEntry(
                (View) cacheManagerSubtitle.getParent().getParent(),
                null,
                "cong cu chan doan bo nho dem dung luong xoa cache storage cache manager glide image video temp clean",
                ""
        );
        logModeChip = ui.addModeChoiceRow(
                diagCard,
                "ic_text",
                LocketTheme.COLOR_GOLD,
                LocketTheme.COLOR_GOLD_TINT,
                LocketI18n.tr("Nhật ký chẩn đoán", "Diagnostic logging"),
                LocketI18n.tr(
                        "Tắt hoàn toàn nhật ký lỗi hoặc bật chế độ ghi chi tiết khi chạy",
                        "Turn off bug logs completely or enable detailed runtime traces"
                ),
                LocketPatchFeature.ToggleMode.LIVE,
                LocketI18n.logModeLabel(LocketPatchesSettings.getLogMode()),
                () -> LocketOptionPickerDialog.forLogMode(
                        hostActivity,
                        theme,
                        this::refreshLoggingUi
                ).show()
        );
        registerSearchEntry(
                (View) logModeChip.getParent(),
                null,
                "chan doan nhat ky diagnostics diagnostic logging bug logs detailed runtime traces live",
                ""
        );
        exportLogSubtitle = ui.addActionRow(
                diagCard,
                "ic_nav_share",
                LocketTheme.COLOR_WHITE,
                LocketTheme.COLOR_WHITE_08,
                LocketI18n.tr("Xuất nhật ký", "Export log"),
                buildExportLogSubtitle(),
                LocketTheme.COLOR_WHITE,
                () -> LocketPatchesLogger.exportLog(hostActivity)
        );
        exportLogRow = (View) exportLogSubtitle.getParent().getParent();
        registerSearchEntry(exportLogRow, null, "chan doan xuat nhat ky diagnostics export log share crash history logcat", "");
        clearLogsSubtitle = ui.addActionRow(
                diagCard,
                "ic_delete",
                LocketTheme.COLOR_WHITE,
                LocketTheme.COLOR_WHITE_08,
                LocketI18n.tr("Xóa nhật ký đã lưu", "Clear saved logs"),
                buildClearLogsSubtitle(),
                LocketTheme.COLOR_WHITE,
                this::clearSavedLogs
        );
        registerSearchEntry(
                (View) clearLogsSubtitle.getParent().getParent(),
                null,
                "chan doan xoa nhat ky diagnostics clear saved logs erase diagnostic history",
                ""
        );
        TextView copyDebugSubtitle = ui.addActionRow(
                diagCard,
                "ic_copy",
                LocketTheme.COLOR_WHITE,
                LocketTheme.COLOR_WHITE_08,
                LocketI18n.tr("Sao chép thông tin gỡ lỗi", "Copy debug info"),
                LocketI18n.tr(
                        "Chép phiên bản Locket, phiên bản bản vá và trạng thái công tắc để báo lỗi",
                        "Copy Locket version, patch version, and toggle states for issue reports"
                ),
                LocketTheme.COLOR_WHITE,
                this::copyDebugInfo
        );
        registerSearchEntry(
                (View) copyDebugSubtitle.getParent().getParent(),
                null,
                "chan doan sao chep thong tin go loi diagnostics copy debug info version toggle states issue reports",
                ""
        );
        registerSearchSection(ui.addSection(content, LocketI18n.tr("CHẨN ĐOÁN & TIỆN ÍCH", "DIAGNOSTICS & TOOLS"), diagCard), diagCard);
        refreshLoggingUi();

        // 4. Actions
        LinearLayout actionsCard = ui.buildCard();
        TextView backupSubtitle = ui.addActionRow(
                actionsCard,
                "ic_save",
                LocketTheme.COLOR_WHITE,
                LocketTheme.COLOR_WHITE_08,
                LocketI18n.tr("Sao lưu & khôi phục cài đặt", "Backup & restore settings"),
                LocketI18n.tr(
                        "Xuất hoặc nhập toàn bộ công tắc, tùy chọn, bạn đã ẩn và Remote Config dạng JSON",
                        "Export or import toggles, options, friend mutes, and Remote Config overrides as JSON"
                ),
                LocketTheme.COLOR_WHITE,
                () -> new LocketBackupDialog(hostActivity, () -> {
                    dismiss();
                    LocketPatchesEntry.show(hostActivity);
                }).show()
        );
        registerSearchEntry(
                (View) backupSubtitle.getParent().getParent(),
                null,
                "thao tac sao luu khoi phuc xuat nhap cai dat actions backup restore export import settings json file clipboard share unsent vault friend mutes",
                ""
        );
        TextView restartSubtitle = ui.addActionRow(
                actionsCard,
                "ic_refresh",
                LocketTheme.COLOR_GOLD,
                LocketTheme.COLOR_GOLD_TINT,
                LocketI18n.tr("Khởi động lại Locket", "Restart Locket"),
                LocketI18n.tr(
                        "Áp dụng ngay các thay đổi đang chờ khởi động lại",
                        "Apply pending JS toggle changes immediately"
                ),
                LocketTheme.COLOR_GOLD,
                this::restartApp
        );
        registerSearchEntry(
                (View) restartSubtitle.getParent().getParent(),
                null,
                "thao tac khoi dong lai actions restart locket apply pending toggle changes",
                ""
        );
        TextView resetSubtitle = ui.addActionRow(
                actionsCard,
                "ic_close_v2",
                LocketTheme.COLOR_DANGER,
                LocketTheme.COLOR_DANGER_TINT,
                LocketI18n.tr("Khôi phục mặc định", "Reset to defaults"),
                LocketI18n.tr(
                        "Đưa toàn bộ công tắc và tùy chọn về trạng thái mặc định ban đầu",
                        "Restore all switches and options back to their default state"
                ),
                LocketTheme.COLOR_DANGER,
                () -> {
                    if (hostActivity.isFinishing() || hostActivity.isDestroyed()) {
                        return;
                    }
                    LocketSheetComponents.showDarkConfirmDialog(
                            hostActivity,
                            theme,
                            LocketI18n.tr("Khôi phục mặc định?", "Reset to defaults?"),
                            LocketI18n.tr(
                                    "Toàn bộ công tắc và tùy chọn Locket X0R sẽ trở về trạng thái mặc định ban đầu.",
                                    "All Locket Patches toggles and options will be restored to their default state."
                            ),
                            LocketI18n.tr("Hủy", "Cancel"),
                            LocketI18n.tr("Khôi phục", "Reset"),
                            true,
                            () -> LocketAppLock.authenticateAction(
                                    hostActivity,
                                    LocketI18n.tr("Xác thực khôi phục mặc định", "Authenticate reset"),
                                    LocketI18n.tr("Xác nhận danh tính trước khi đặt lại toàn bộ cài đặt", "Verify identity before resetting all settings"),
                                    () -> {
                                        LocketPatchesSettings.resetToDefaults(hostActivity);
                                        dismiss();
                                        LocketPatchesEntry.show(hostActivity);
                                    }
                            )
                    );
                }
        );
        registerSearchEntry(
                (View) resetSubtitle.getParent().getParent(),
                null,
                "thao tac khoi phuc mac dinh actions reset to defaults restore switches options default",
                ""
        );
        registerSearchSection(ui.addSection(content, LocketI18n.tr("THAO TÁC", "ACTIONS"), actionsCard), actionsCard);

        // 5. GitHub Repository (KazeXor only in Settings UI; third-party notices remain in repo NOTICE)
        LinearLayout creditsCard = ui.buildCard();
        View zaxorRow = ui.addCreditRow(
                creditsCard,
                LocketBrandIcons.buildGitHubDrawable(LocketTheme.COLOR_GOLD),
                LocketTheme.COLOR_GOLD_TINT,
                "KazeXor Patches",
                GITHUB_ZAXOR_LABEL + LocketI18n.tr(" — kho mã nguồn & bản phát hành", " — source code, releases & issues"),
                "ic_chevron_right",
                () -> openExternalUrl(GITHUB_ZAXOR_URL, "KazeXor GitHub URL"),
                () -> copyTextWithToast("KazeXor Patches GitHub", GITHUB_ZAXOR_URL, LocketI18n.tr("Đã sao chép link GitHub", "Copied GitHub URL"))
        );
        registerSearchEntry(zaxorRow, null, "gioi thieu nguon kho ma nguon github zaxor kazexor-patches source code", "");
        registerSearchSection(ui.addSection(content, LocketI18n.tr("KHO MÃ NGUỒN GITHUB", "GITHUB REPOSITORY"), creditsCard), creditsCard);

        applyPausedVisualState(LocketPatchesSettings.isPaused());

        emptySearchView = buildEmptySearchState();
        emptySearchView.setVisibility(View.GONE);
        content.addView(emptySearchView);

        TextView legend = new TextView(hostActivity);
        legend.setText(LocketI18n.tr(
                "TỨC THÌ = hiệu lực ngay  •  KHỞI ĐỘNG LẠI = bấm Khởi động lại  •  KHI VÁ = cố định trong APK",
                "LIVE = instant  •  RESTART = tap Restart  •  PATCH-TIME = baked into APK"
        ));
        legend.setTextColor(LocketTheme.COLOR_WHITE_50);
        legend.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        legend.setTypeface(theme.fontMedium);
        legend.setGravity(Gravity.CENTER_HORIZONTAL);
        LinearLayout.LayoutParams legendLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        legendLp.topMargin = theme.dp(18);
        legend.setLayoutParams(legendLp);
        this.legendView = legend;
        content.addView(legend);

        TextView footer = new TextView(hostActivity);
        footer.setText(
                "Locket X0R v" + BuildConfig.BUNDLE_VERSION
                        + "  •  Locket " + LocketPatchesSettings.getLocketVersion(hostActivity)
                        + "  •  " + LocketPatchesSettings.getAppliedPatchCount()
                        + LocketI18n.tr(" bản vá", " patches")
        );
        footer.setTextColor(LocketTheme.COLOR_WHITE_50);
        footer.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        footer.setTypeface(theme.fontSemibold);
        footer.setGravity(Gravity.CENTER_HORIZONTAL);
        LinearLayout.LayoutParams footerLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        footerLp.topMargin = theme.dp(6);
        footer.setLayoutParams(footerLp);
        content.addView(footer);

        scrollView.addView(content);
        sheet.addView(scrollView);
        backdrop.addView(sheet);
        setContentView(backdrop);
    }

    private View buildSearchBar() {
        LinearLayout bar = new LinearLayout(hostActivity);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(theme.dp(12), theme.dp(2), theme.dp(8), theme.dp(2));
        final GradientDrawable barBg = new GradientDrawable();
        barBg.setColor(LocketTheme.COLOR_CARD_BG);
        barBg.setCornerRadius(theme.dp(14));
        barBg.setStroke(theme.dp(1), LocketTheme.COLOR_WHITE_08);
        bar.setBackground(barBg);

        LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        barLp.leftMargin = theme.dp(16);
        barLp.rightMargin = theme.dp(16);
        barLp.bottomMargin = theme.dp(10);
        bar.setLayoutParams(barLp);

        final ImageView searchIcon = ui.buildTintedIcon("ic_search", LocketTheme.COLOR_WHITE_50, theme.dp(16));
        if (searchIcon != null) {
            LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(theme.dp(16), theme.dp(16));
            iconLp.rightMargin = theme.dp(10);
            searchIcon.setLayoutParams(iconLp);
            bar.addView(searchIcon);
        }

        final EditText input = new EditText(hostActivity);
        input.setHint(LocketI18n.tr("Tìm bản vá, tùy chọn hoặc thao tác...", "Search patches, options, or actions..."));
        input.setHintTextColor(LocketTheme.COLOR_WHITE_50);
        input.setTextColor(LocketTheme.COLOR_WHITE);
        input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        input.setTypeface(theme.fontMedium);
        input.setSingleLine(true);
        input.setBackground(null);
        input.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        input.setPadding(0, theme.dp(9), theme.dp(6), theme.dp(9));
        input.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        input.setOnFocusChangeListener((v, hasFocus) -> {
            barBg.setStroke(theme.dp(1), hasFocus ? LocketTheme.COLOR_GOLD_STROKE : LocketTheme.COLOR_WHITE_08);
            if (searchIcon != null) {
                Drawable d = searchIcon.getDrawable();
                if (d != null) {
                    d.mutate().setColorFilter(
                            hasFocus ? LocketTheme.COLOR_GOLD : LocketTheme.COLOR_WHITE_50,
                            PorterDuff.Mode.SRC_IN
                    );
                }
            }
        });
        input.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH || actionId == EditorInfo.IME_ACTION_DONE) {
                hideSoftKeyboard(v);
                return true;
            }
            return false;
        });
        input.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                applySearchFilter(s == null ? "" : s.toString());
            }
        });
        this.searchInput = input;
        bar.addView(input);

        View clearBtn = ui.buildIconBadge(
                "ic_close_v2", LocketTheme.COLOR_WHITE_60, LocketTheme.COLOR_WHITE_08, theme.dp(24), theme.dp(11));
        clearBtn.setVisibility(View.GONE);
        clearBtn.setOnClickListener(v -> clearSearch(true));
        this.searchClearBtn = clearBtn;
        bar.addView(clearBtn);

        return bar;
    }

    private View buildEmptySearchState() {
        LinearLayout card = ui.buildCard();
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        card.setPadding(theme.dp(20), theme.dp(26), theme.dp(20), theme.dp(24));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = theme.dp(14);
        card.setLayoutParams(lp);

        View badge = ui.buildIconBadge(
                "ic_search", LocketTheme.COLOR_GOLD, LocketTheme.COLOR_GOLD_TINT, theme.dp(42), theme.dp(20));
        LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(theme.dp(42), theme.dp(42));
        badgeLp.bottomMargin = theme.dp(12);
        badge.setLayoutParams(badgeLp);
        card.addView(badge);

        TextView title = new TextView(hostActivity);
        title.setText(LocketI18n.tr("Không tìm thấy cài đặt phù hợp", "No matching settings"));
        title.setTextColor(LocketTheme.COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        title.setTypeface(theme.fontBold);
        title.setGravity(Gravity.CENTER_HORIZONTAL);
        card.addView(title);

        TextView subtitle = new TextView(hostActivity);
        subtitle.setText(LocketI18n.tr(
                "Thử tìm bằng từ khóa tiếng Việt (có/không dấu) hoặc tiếng Anh",
                "Try searching for another feature, option, or keyword"
        ));
        subtitle.setTextColor(LocketTheme.COLOR_WHITE_60);
        subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        subtitle.setTypeface(theme.fontMedium);
        subtitle.setGravity(Gravity.CENTER_HORIZONTAL);
        subtitle.setPadding(0, theme.dp(4), 0, theme.dp(14));
        card.addView(subtitle);

        TextView clearBtn = new TextView(hostActivity);
        clearBtn.setText(LocketI18n.tr("Xóa từ khóa", "Clear search"));
        clearBtn.setTextColor(LocketTheme.COLOR_SHEET_BG);
        clearBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        clearBtn.setTypeface(theme.fontBold);
        clearBtn.setPadding(theme.dp(18), theme.dp(8), theme.dp(18), theme.dp(8));
        GradientDrawable btnBg = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{LocketTheme.COLOR_GOLD_LIGHT, LocketTheme.COLOR_GOLD}
        );
        btnBg.setCornerRadius(theme.dp(18));
        clearBtn.setBackground(btnBg);
        clearBtn.setOnClickListener(v -> clearSearch(true));
        card.addView(clearBtn);

        return card;
    }

    private void registerSearchEntry(
            View rowView,
            LocketSheetComponents.OptionGroupViews optionGroup,
            String primaryText,
            String subOptionsText
    ) {
        registerSearchEntry(rowView, optionGroup, primaryText, subOptionsText, null);
    }

    private void registerSearchEntry(
            View rowView,
            LocketSheetComponents.OptionGroupViews optionGroup,
            String primaryText,
            String subOptionsText,
            RowGate gate
    ) {
        if (rowView == null) {
            return;
        }
        String normPrimary = LocketI18n.normalizeSearch(primaryText);
        String normSub = LocketI18n.normalizeSearch(subOptionsText);
        searchEntries.add(new SearchEntry(rowView, optionGroup, normPrimary, normSub, gate));
    }

    private void registerSearchSection(TextView headerView, LinearLayout card) {
        if (headerView != null && card != null) {
            searchSections.add(new SearchSection(headerView, card));
        }
    }

    private void clearSearch(boolean dismissKeyboard) {
        if (searchInput != null) {
            searchInput.setText("");
            searchInput.clearFocus();
            if (dismissKeyboard) {
                hideSoftKeyboard(searchInput);
            }
        }
        if (sheetContainer != null) {
            sheetContainer.requestFocus();
        }
    }

    private void hideSoftKeyboard(View view) {
        try {
            InputMethodManager imm = (InputMethodManager) hostActivity
                    .getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null && view != null) {
                imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
            }
        } catch (RuntimeException ignored) {
            // Soft keyboard unavailable.
        }
    }

    private void refreshConditionalActionRows() {
        String currentQuery = (searchInput != null && searchInput.getText() != null)
                ? searchInput.getText().toString()
                : "";
        applySearchFilter(currentQuery, false);
    }

    private void applySearchFilter(String rawQuery) {
        applySearchFilter(rawQuery, true);
    }

    private void applySearchFilter(String rawQuery, boolean resetScroll) {
        String trimmed = LocketI18n.normalizeSearch(rawQuery).trim();
        boolean filtering = !trimmed.isEmpty();
        if (searchClearBtn != null) {
            searchClearBtn.setVisibility(filtering ? View.VISIBLE : View.GONE);
        }

        String[] tokens = tokenizeQuery(trimmed);
        int visibleCount = 0;

        for (SearchEntry entry : searchEntries) {
            if (entry.gate != null && !entry.gate.isAllowed()) {
                entry.rowView.setVisibility(View.GONE);
                if (entry.optionGroup != null) {
                    entry.optionGroup.setSearchExpanded(false);
                    entry.optionGroup.setGroupVisible(false);
                }
                continue;
            }
            if (!filtering) {
                entry.rowView.setVisibility(View.VISIBLE);
                if (entry.optionGroup != null) {
                    entry.optionGroup.setSearchExpanded(false);
                    entry.optionGroup.setGroupVisible(true);
                }
                visibleCount++;
                continue;
            }
            boolean matchesCombined = matchesAllTokens(entry.primaryText, entry.subOptionsText, tokens);
            if (matchesCombined) {
                entry.rowView.setVisibility(View.VISIBLE);
                if (entry.optionGroup != null) {
                    boolean expandForSubOption = !entry.subOptionsText.isEmpty()
                            && matchesAnyToken(entry.subOptionsText, tokens);
                    entry.optionGroup.setGroupVisible(true);
                    entry.optionGroup.setSearchExpanded(expandForSubOption);
                }
                visibleCount++;
            } else {
                entry.rowView.setVisibility(View.GONE);
                if (entry.optionGroup != null) {
                    entry.optionGroup.setSearchExpanded(false);
                    entry.optionGroup.setGroupVisible(false);
                }
            }
        }

        for (SearchSection section : searchSections) {
            boolean hasVisible = ui.syncCardDividers(section.card);
            int vis = hasVisible ? View.VISIBLE : View.GONE;
            section.headerView.setVisibility(vis);
            section.card.setVisibility(vis);
        }

        if (emptySearchView != null) {
            emptySearchView.setVisibility(filtering && visibleCount == 0 ? View.VISIBLE : View.GONE);
        }
        if (legendView != null) {
            legendView.setVisibility(filtering ? View.GONE : View.VISIBLE);
        }
        if (resetScroll && contentScrollView != null) {
            contentScrollView.scrollTo(0, 0);
        }
    }

    /** Pure multi-token search matcher shared with deterministic JVM unit tests. */
    static String[] tokenizeQuery(String normalizedQuery) {
        if (normalizedQuery == null) {
            return new String[0];
        }
        String trimmed = normalizedQuery.trim();
        if (trimmed.isEmpty()) {
            return new String[0];
        }
        return trimmed.split("\\s+");
    }

    static boolean matchesAllTokens(String primaryText, String subOptionsText, String[] tokens) {
        if (tokens == null || tokens.length == 0) {
            return true;
        }
        String p = primaryText == null ? "" : primaryText;
        String s = subOptionsText == null ? "" : subOptionsText;
        for (String token : tokens) {
            if (!token.isEmpty() && !p.contains(token) && !s.contains(token)) {
                return false;
            }
        }
        return true;
    }

    static boolean matchesAnyToken(String text, String[] tokens) {
        if (text == null || text.isEmpty() || tokens == null || tokens.length == 0) {
            return false;
        }
        for (String token : tokens) {
            if (!token.isEmpty() && text.contains(token)) {
                return true;
            }
        }
        return false;
    }

    private View buildHeader() {
        LinearLayout header = new LinearLayout(hostActivity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(theme.dp(20), theme.dp(10), theme.dp(16), theme.dp(14));

        View logoBadge = ui.buildIconBadge(
                "ic_locket_logomark", LocketTheme.COLOR_GOLD, LocketTheme.COLOR_GOLD_TINT, theme.dp(34), theme.dp(19));
        LinearLayout.LayoutParams logoLp = new LinearLayout.LayoutParams(theme.dp(34), theme.dp(34));
        logoLp.rightMargin = theme.dp(12);
        logoBadge.setLayoutParams(logoLp);
        header.addView(logoBadge);

        TextView title = new TextView(hostActivity);
        title.setText(LocketI18n.tr("Cài đặt Locket X0R", "Locket X0R"));
        title.setTextColor(LocketTheme.COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 21);
        title.setTypeface(theme.fontBold);
        title.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        header.addView(title);

        headerPausedPill = ui.buildPill(
                LocketI18n.tr("TẠM DỪNG", "PAUSED"),
                LocketTheme.COLOR_GOLD_TINT,
                LocketTheme.COLOR_GOLD
        );
        LinearLayout.LayoutParams pausedLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pausedLp.rightMargin = theme.dp(10);
        headerPausedPill.setLayoutParams(pausedLp);
        headerPausedPill.setVisibility(LocketPatchesSettings.isPaused() ? View.VISIBLE : View.GONE);
        header.addView(headerPausedPill);

        View closeBtn = ui.buildIconBadge(
                "ic_close_v2", LocketTheme.COLOR_WHITE, LocketTheme.COLOR_WHITE_08, theme.dp(34), theme.dp(16));
        closeBtn.setOnClickListener(v -> dismiss());
        header.addView(closeBtn);

        return header;
    }

    private View buildRestartBanner() {
        LinearLayout banner = new LinearLayout(hostActivity);
        banner.setOrientation(LinearLayout.HORIZONTAL);
        banner.setGravity(Gravity.CENTER_VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(LocketTheme.COLOR_GOLD_BANNER);
        bg.setCornerRadius(theme.dp(16));
        bg.setStroke(theme.dp(1), LocketTheme.COLOR_GOLD_STROKE);
        banner.setBackground(bg);
        banner.setPadding(theme.dp(14), theme.dp(10), theme.dp(10), theme.dp(10));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.leftMargin = theme.dp(16);
        lp.rightMargin = theme.dp(16);
        lp.bottomMargin = theme.dp(8);
        banner.setLayoutParams(lp);

        TextView label = new TextView(hostActivity);
        label.setText(LocketI18n.tr("Khởi động lại Locket để áp dụng thay đổi", "Restart Locket to apply changes"));
        label.setTextColor(LocketTheme.COLOR_GOLD_LIGHT);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        label.setTypeface(theme.fontSemibold);
        label.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        banner.addView(label);

        TextView btn = new TextView(hostActivity);
        btn.setText(LocketI18n.tr("Khởi động lại", "Restart"));
        btn.setTextColor(LocketTheme.COLOR_SHEET_BG);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        btn.setTypeface(theme.fontBold);
        btn.setPadding(theme.dp(16), theme.dp(7), theme.dp(16), theme.dp(7));
        GradientDrawable btnBg = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{LocketTheme.COLOR_GOLD_LIGHT, LocketTheme.COLOR_GOLD}
        );
        btnBg.setCornerRadius(theme.dp(18));
        btn.setBackground(btnBg);
        btn.setOnClickListener(v -> restartApp());
        banner.addView(btn);

        return banner;
    }

    private void showRestartBanner() {
        LocketPatchesSettings.markPendingRestart();
        if (restartBanner != null) {
            restartBanner.setVisibility(View.VISIBLE);
        }
    }

    private void applyPausedVisualState(boolean paused) {
        if (headerPausedPill != null) {
            headerPausedPill.setVisibility(paused ? View.VISIBLE : View.GONE);
        }
        float targetAlpha = paused ? 0.45f : 1.0f;
        for (View row : pauseAffectedRows) {
            row.setAlpha(targetAlpha);
        }
        for (LocketPatchFeature feature : featureOptionGroups.keySet()) {
            updateFeatureOptionRowStates(feature);
        }
        refreshConditionalActionRows();
    }

    private boolean isFriendMuteLauncherActive() {
        return (LocketPatchesSettings.isApplied(LocketPatchFeature.LOCAL_FRIEND_MUTE)
                && LocketPatchesSettings.isActive(LocketPatchFeature.LOCAL_FRIEND_MUTE))
                || (LocketPatchesSettings.isApplied(LocketPatchFeature.FRIEND_NOTIF_MUTE)
                && LocketPatchesSettings.isActive(LocketPatchFeature.FRIEND_NOTIF_MUTE));
    }

    private boolean isBulkSaveLauncherActive() {
        return LocketPatchesSettings.isApplied(LocketPatchFeature.BULK_SAVE_MOMENTS)
                && LocketPatchesSettings.isActive(LocketPatchFeature.BULK_SAVE_MOMENTS);
    }

    private boolean isChatExportLauncherActive() {
        return LocketPatchesSettings.isApplied(LocketPatchFeature.CHAT_EXPORT)
                && LocketPatchesSettings.isActive(LocketPatchFeature.CHAT_EXPORT);
    }

    private boolean isCustomCaptionsLauncherActive() {
        return LocketPatchesSettings.isApplied(LocketPatchFeature.VIETNAMESE_CAPTION_PRESETS)
                && LocketPatchesSettings.isActive(LocketPatchFeature.VIETNAMESE_CAPTION_PRESETS);
    }

    private String buildAppIconStudioSubtitle() {
        String active = LocketAppIconManager.formatDisplayLabel(LocketAppIconManager.getActiveIconName(hostActivity));
        return LocketI18n.tr(
                "Biểu tượng hiện tại: " + active + " — chạm để đổi ngay trong 35 mẫu",
                "Current icon: " + active + " — tap to pick from 35 built-in icons"
        );
    }

    private String buildSpooferStudioSubtitle() {
        String loc = LocketPatchesSettings.getExtraString(LocketOverlaySpooferDialog.PREF_SPOOF_LOC_NAME, "Tokyo");
        return LocketI18n.tr(
                "Địa điểm tùy chỉnh: " + loc + " — chạm để sửa hoặc chọn nhanh thành phố",
                "Custom place: " + loc + " — tap to edit or pick a world city preset"
        );
    }

    private String buildVipAutoSaveSubtitle() {
        int vips = LocketVipStore.getVipCount();
        int saved = LocketVipStore.getSavedVipCount();
        return LocketI18n.tr(
                vips + " bạn VIP  •  Đã tự lưu " + saved + " khoảnh khắc",
                vips + " VIP friend(s)  •  " + saved + " moments archived"
        );
    }

    private String buildLutStudioSubtitle() {
        String p = LocketPatchesSettings.getOptionString(LocketPatchOption.LUT_3D_PRESET);
        int pct = LocketPatchesSettings.getOptionInt(LocketPatchOption.LUT_3D_INTENSITY_PCT);
        if (p == null || p.isEmpty() || LocketLutEngine.LUT_OFF.equals(p)) {
            return LocketI18n.tr("Đang tắt — chạm để xem trước 4 LUT điện ảnh hoặc nhập file .cube",
                    "Off — tap to preview 4 cinema LUTs or import a .cube file");
        }
        String label = LocketLutEngine.LUT_CUSTOM_CUBE.equals(p) && !LocketLutEngine.getCustomLutName().isEmpty()
                ? LocketLutEngine.getCustomLutName() : p;
        return LocketI18n.tr("Đang dùng: " + label + " (" + pct + "%)", "Active: " + label + " (" + pct + "%)");
    }

    private String buildSignatureStudioSubtitle() {
        String style = LocketPatchesSettings.getOptionString(LocketPatchOption.PHOTO_SIGNATURE_STYLE);
        String text = LocketExifMetadata.resolveSignatureDisplayText();
        return LocketI18n.tr(
                "Kiểu chữ ký: " + style + "  •  " + text,
                "Signature: " + style + "  •  " + text
        );
    }

    private String buildDraftsVaultSubtitle() {
        int count = LocketDraftsManager.getDraftCount(hostActivity);
        return LocketI18n.tr(
                count + " bản nháp cục bộ — chạm để xem, chỉnh vẽ hoặc xuất sang Thư viện",
                count + " local draft(s) — tap to browse, edit or export to Gallery"
        );
    }

    private String buildVipWidgetStudioSubtitle() {
        String mode = LocketPatchesSettings.getOptionString(LocketPatchOption.VIP_WIDGET_MODE);
        String frame = LocketPatchesSettings.getOptionString(LocketPatchOption.VIP_WIDGET_FRAME);
        return LocketI18n.tr(
                "Chế độ: " + mode + "  •  Khung: " + frame,
                "Mode: " + mode + "  •  Frame: " + frame
        );
    }

    private static void revertRowToggle(View row, boolean checked) {
        syncRowToggle(row, checked, true);
    }

    private static void syncRowToggle(View row, boolean checked) {
        syncRowToggle(row, checked, false);
    }

    private static void syncRowToggle(View row, boolean checked, boolean animate) {
        if (!(row instanceof ViewGroup)) {
            return;
        }
        ViewGroup vg = (ViewGroup) row;
        for (int i = vg.getChildCount() - 1; i >= 0; i--) {
            View child = vg.getChildAt(i);
            if (child instanceof LocketToggleView) {
                ((LocketToggleView) child).setChecked(checked, animate);
                return;
            }
        }
    }

    private String buildFriendMuteSubtitle() {
        int feedCount = LocketFriendMuteStore.getFeedMutedCount(hostActivity);
        int notifCount = LocketFriendMuteStore.getNotifMutedCount(hostActivity);
        if (feedCount == 0 && notifCount == 0) {
            return LocketI18n.tr(
                    "Chưa ẩn hoặc tắt thông báo ai — chạm để quản lý",
                    "No friends muted — tap to mute feed moments or notifications"
            );
        }
        return LocketI18n.isVietnamese()
                ? ("Ẩn bảng tin: " + feedCount + " · Tắt thông báo: " + notifCount + " — chạm để sửa")
                : (feedCount + " feed muted · " + notifCount + " notif muted — tap to manage");
    }

    private void openFriendMuteDialog() {
        final int prevFeedCount = LocketFriendMuteStore.getFeedMutedCount(hostActivity);
        final String prevFeedSnapshot = LocketFriendMuteStore.buildFeedMutedUidsStartupJson();
        LocketFriendMuteDialog.show(hostActivity, () -> {
            if (friendMuteSubtitle != null) {
                friendMuteSubtitle.setText(buildFriendMuteSubtitle());
            }
            int newFeedCount = LocketFriendMuteStore.getFeedMutedCount(hostActivity);
            String newFeedSnapshot = LocketFriendMuteStore.buildFeedMutedUidsStartupJson();
            boolean feedChanged = newFeedCount != prevFeedCount
                    || !String.valueOf(prevFeedSnapshot).equals(String.valueOf(newFeedSnapshot));
            if (LocketPatchesSettings.isPendingRestart()
                    || (feedChanged
                    && LocketPatchesSettings.isApplied(LocketPatchFeature.LOCAL_FRIEND_MUTE)
                    && LocketPatchesSettings.isActive(LocketPatchFeature.LOCAL_FRIEND_MUTE))) {
                showRestartBanner();
            }
        });
    }

    private String buildBulkSaveSubtitle() {
        int saved = LocketBulkSaveManager.getSavedCount(hostActivity);
        if (saved <= 0) {
            return LocketI18n.tr(
                    "Chưa tải khoảnh khắc nào — chạm để tải hàng loạt vào DCIM/Locket",
                    "No moments saved yet — tap to batch-download to DCIM/Locket"
            );
        }
        return LocketI18n.isVietnamese()
                ? ("Đã lưu " + saved + " khoảnh khắc — chạm để tải thêm")
                : (saved + (saved == 1 ? " saved moment" : " saved moments") + " in ledger — tap to batch-download");
    }

    private void updateFeatureOptionRowStates(LocketPatchFeature feature) {
        LocketSheetComponents.OptionGroupViews group = featureOptionGroups.get(feature);
        if (group == null) {
            return;
        }
        group.refreshSummary(LocketPatchesSettings.formatFeatureOptionsSummary(feature));
        List<Runnable> refreshers = featureOptionRefreshers.get(feature);
        if (refreshers != null) {
            for (Runnable refresher : refreshers) {
                refresher.run();
            }
        }
        // Camera grid & App/Chat lock sub-options stay interactive while unpaused so users can
        // configure layout/scope/timeout before arming the toggle.
        boolean active = !feature.isToggleable()
                || (!LocketPatchesSettings.isPaused()
                && (feature == LocketPatchFeature.CAMERA_GRID_OVERLAY
                || feature == LocketPatchFeature.APP_CHAT_LOCK
                || LocketPatchesSettings.isEnabled(feature)));
        group.setActive(active);
    }

    private String buildClearUnsentSubtitle() {
        LocketUnsentStore.Stats stats = LocketUnsentStore.getStats();
        if (stats.unsentCount == 0 && stats.cachedCount == 0) {
            return LocketI18n.tr(
                    "Chưa có tin nhắn thu hồi 1-1 nào được lưu trên máy",
                    "No saved 1-on-1 unsent messages on disk"
            );
        }
        String sizeStr;
        if (stats.fileBytes < 1024L) {
            sizeStr = stats.fileBytes + " B";
        } else {
            sizeStr = String.format(java.util.Locale.US, "%.1f KB", stats.fileBytes / 1024.0);
        }
        if (LocketI18n.isVietnamese()) {
            StringBuilder sb = new StringBuilder();
            sb.append(stats.unsentCount).append(" tin thu hồi");
            if (stats.convCount > 0) {
                sb.append(" trong ").append(stats.convCount).append(" cuộc trò chuyện");
            }
            if (stats.cachedCount > 0) {
                sb.append(" · ").append(stats.cachedCount).append(" bộ đệm");
            }
            sb.append(" (").append(sizeStr).append(") — chạm để xóa");
            return sb.toString();
        }
        StringBuilder sb = new StringBuilder();
        sb.append(stats.unsentCount).append(" unsent");
        if (stats.convCount > 0) {
            sb.append(" across ").append(stats.convCount)
                    .append(stats.convCount == 1 ? " chat" : " chats");
        }
        if (stats.cachedCount > 0) {
            sb.append(" · ").append(stats.cachedCount).append(" cached");
        }
        sb.append(" (").append(sizeStr).append(") — tap to erase");
        return sb.toString();
    }

    private void confirmClearSavedUnsent() {
        LocketUnsentStore.Stats stats = LocketUnsentStore.getStats();
        if (stats.unsentCount == 0 && stats.cachedCount == 0) {
            Toast.makeText(
                    hostActivity,
                    LocketI18n.tr("Không có tin nhắn thu hồi nào để xóa", "No saved unsent messages to clear"),
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }
        new AlertDialog.Builder(hostActivity, android.R.style.Theme_Material_Dialog_Alert)
                .setTitle(LocketI18n.tr("Xóa tin nhắn thu hồi đã lưu?", "Clear saved unsent messages?"))
                .setMessage(LocketI18n.tr(
                        "Thao tác này sẽ xóa toàn bộ tin nhắn thu hồi 1-1 và kho lưu tạm trên máy. Lịch sử nhóm không bị ảnh hưởng.",
                        "This erases all locally saved 1-on-1 DM unsent messages and vault cache from disk. Group chat history is unaffected."
                ))
                .setNegativeButton(LocketI18n.tr("Hủy", "Cancel"), null)
                .setPositiveButton(LocketI18n.tr("Xóa", "Clear"), (d, which) -> {
                    LocketUnsentStore.clearAll();
                    if (clearUnsentSubtitle != null) {
                        clearUnsentSubtitle.setText(buildClearUnsentSubtitle());
                    }
                    showRestartBanner();
                    Toast.makeText(
                            hostActivity,
                            LocketI18n.tr("Đã xóa tin nhắn thu hồi đã lưu", "Cleared saved unsent messages"),
                            Toast.LENGTH_SHORT
                    ).show();
                })
                .show();
    }

    private String buildCustomCaptionsSubtitle() {
        int count = LocketCaptionPresets.parseCustomCards(
                LocketPatchesSettings.getCustomCaptionsSpec()).size();
        if (count == 0) {
            return LocketI18n.tr(
                    "Tự thiết kế thẻ emoji & màu chuyển sắc riêng cho bộ chọn chú thích",
                    "Design your own emoji & gradient caption cards for the caption picker"
            );
        }
        return LocketI18n.tr(
                "Đang lưu " + count + " thẻ chú thích tự tạo — chạm để thêm hoặc xóa",
                count + " custom caption card(s) saved — tap to add or edit"
        );
    }

    private String buildRcExplorerSubtitle() {
        int count = LocketRemoteConfigStore.getOverrideCount();
        if (count == 0) {
            return LocketI18n.tr(
                    "Duyệt và ghi đè trực tiếp các khóa Firebase Remote Config",
                    "Browse & override live Firebase Remote Config keys"
            );
        }
        return LocketI18n.isVietnamese()
                ? (count + " khóa đang ghi đè — chạm để xem hoặc sửa")
                : (count + (count == 1 ? " active override" : " active overrides") + " — tap to browse or edit");
    }

    private String buildExportLogSubtitle() {
        LocketPatchesLogger.LogMode mode = LocketPatchesSettings.getLogMode();
        if (mode == LocketPatchesLogger.LogMode.OFF) {
            return LocketI18n.tr(
                    "Bật nhật ký chẩn đoán ở trên để ghi và xuất nhật ký",
                    "Enable diagnostic logging above to record & export logs"
            );
        }
        if (mode == LocketPatchesLogger.LogMode.DETAILED) {
            return LocketI18n.tr(
                    "Lưu và chia sẻ nhật ký chi tiết hook, bridge, video và lỗi",
                    "Save & share verbose hook, bridge, video & crash traces"
            );
        }
        return LocketI18n.tr(
                "Lưu và chia sẻ nhật ký chẩn đoán, trạng thái bản vá, lịch sử crash và logcat",
                "Save & share diagnostic log, toggle states, crash history, and recent logcat"
        );
    }

    private String buildClearLogsSubtitle() {
        if (LocketPatchesSettings.getLogMode() == LocketPatchesLogger.LogMode.OFF) {
            return LocketI18n.tr("Đã tắt nhật ký — không lưu log lỗi", "Logging disabled — no bug logs stored");
        }
        return LocketPatchesLogger.formatSavedLogSize()
                + LocketI18n.tr(" — xóa lịch sử chẩn đoán cục bộ", " — erase local diagnostic history");
    }

    private void refreshLoggingUi() {
        LocketPatchesLogger.LogMode mode = LocketPatchesSettings.getLogMode();
        if (logModeChip != null) {
            logModeChip.setText(LocketI18n.logModeLabel(mode));
        }
        if (exportLogSubtitle != null) {
            exportLogSubtitle.setText(buildExportLogSubtitle());
        }
        if (exportLogRow != null) {
            exportLogRow.setAlpha(mode == LocketPatchesLogger.LogMode.OFF ? 0.45f : 1.0f);
        }
        if (clearLogsSubtitle != null) {
            clearLogsSubtitle.setText(buildClearLogsSubtitle());
        }
    }

    private void clearSavedLogs() {
        LocketPatchesLogger.clearLogs(() -> hostActivity.runOnUiThread(() -> {
            if (hostActivity.isFinishing() || hostActivity.isDestroyed()) {
                return;
            }
            if (clearLogsSubtitle != null) {
                clearLogsSubtitle.setText(buildClearLogsSubtitle());
            }
            Toast.makeText(
                    hostActivity,
                    LocketI18n.tr("Đã xóa nhật ký đã lưu", "Cleared saved logs"),
                    Toast.LENGTH_SHORT
            ).show();
        }));
    }

    private void showCelebrityLookupDialog() {
        final EditText input = new EditText(hostActivity);
        input.setHint("@username");
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        int pad = theme.dp(16);
        FrameLayout wrap = new FrameLayout(hostActivity);
        wrap.setPadding(pad, theme.dp(8), pad, 0);
        wrap.addView(input);

        new AlertDialog.Builder(hostActivity, android.R.style.Theme_Material_Dialog_Alert)
                .setTitle(LocketI18n.tr("Tìm hồ sơ công khai / người nổi tiếng", "Find public profile / celebrity"))
                .setMessage(LocketI18n.tr(
                        "Nhập @username Locket để tra cứu trang công khai trên locket.cam và lấy link mời.",
                        "Enter a Locket username to fetch its public locket.cam invite link."
                ))
                .setView(wrap)
                .setNegativeButton(LocketI18n.tr("Hủy", "Cancel"), null)
                .setPositiveButton(LocketI18n.tr("Tìm kiếm", "Search"), (d, which) -> {
                    String query = input.getText() == null ? "" : input.getText().toString();
                    Toast.makeText(
                            hostActivity,
                            LocketI18n.tr("Đang tra cứu ", "Looking up ") + query.trim() + "...",
                            Toast.LENGTH_SHORT
                    ).show();
                    LocketCelebFinder.search(query, result -> {
                        if (hostActivity.isFinishing() || hostActivity.isDestroyed()) {
                            return;
                        }
                        if (!result.found || result.error != null) {
                            Toast.makeText(
                                    hostActivity,
                                    result.error != null
                                            ? result.error
                                            : LocketI18n.tr("Không tìm thấy hồ sơ", "Profile not found"),
                                    Toast.LENGTH_LONG
                            ).show();
                            return;
                        }
                        String badge = result.celebrity
                                ? LocketI18n.tr("Hồ sơ người nổi tiếng", "Celebrity profile")
                                : LocketI18n.tr("Hồ sơ công khai", "Public profile");
                        String body = result.name + " (@" + result.username + ")\n"
                                + badge + "\n\n" + result.inviteUrl;
                        new AlertDialog.Builder(hostActivity, android.R.style.Theme_Material_Dialog_Alert)
                                .setTitle(LocketI18n.tr("Đã tìm thấy trên Locket", "Found on Locket"))
                                .setMessage(body)
                                .setNeutralButton(LocketI18n.tr("Sao chép link", "Copy link"), (resDlg, btn) -> {
                                    try {
                                        ClipboardManager cm = (ClipboardManager) hostActivity
                                                .getSystemService(Context.CLIPBOARD_SERVICE);
                                        if (cm != null && result.inviteUrl != null) {
                                            cm.setPrimaryClip(ClipData.newPlainText("Locket Invite", result.inviteUrl));
                                            Toast.makeText(
                                                    hostActivity,
                                                    LocketI18n.tr("Đã sao chép link mời", "Copied invite link"),
                                                    Toast.LENGTH_SHORT
                                            ).show();
                                        }
                                    } catch (RuntimeException ignored) {
                                        // Clipboard unavailable.
                                    }
                                })
                                .setPositiveButton(LocketI18n.tr("Mở trong Locket", "Open in Locket"), (resDlg, btn) -> {
                                    if (result.inviteUrl != null) {
                                        try {
                                            Intent open = new Intent(Intent.ACTION_VIEW, Uri.parse(result.inviteUrl));
                                            hostActivity.startActivity(open);
                                        } catch (RuntimeException ex) {
                                            Toast.makeText(
                                                    hostActivity,
                                                    LocketI18n.tr("Không mở được link mời", "Could not open invite link"),
                                                    Toast.LENGTH_SHORT
                                            ).show();
                                        }
                                    }
                                })
                                .setNegativeButton(LocketI18n.tr("Đóng", "Close"), null)
                                .show();
                    });
                })
                .show();
    }

    private void copyDebugInfo() {
        copyTextWithToast(
                "Locket Patches Debug Info",
                LocketPatchesSettings.buildDebugSummary(hostActivity),
                LocketI18n.tr("Đã sao chép thông tin gỡ lỗi", "Copied debug info")
        );
    }

    private void copyTextWithToast(String clipLabel, String text, String toastMessage) {
        try {
            ClipboardManager clipboard = (ClipboardManager) hostActivity
                    .getSystemService(Context.CLIPBOARD_SERVICE);
            if (clipboard != null) {
                ClipData clip = ClipData.newPlainText(clipLabel, text);
                if (android.os.Build.VERSION.SDK_INT >= 24) {
                    android.os.PersistableBundle extras = new android.os.PersistableBundle();
                    extras.putBoolean("android.content.extra.IS_SENSITIVE", true);
                    clip.getDescription().setExtras(extras);
                }
                clipboard.setPrimaryClip(clip);
                if (toastMessage != null && !toastMessage.isEmpty()) {
                    Toast.makeText(hostActivity, toastMessage, Toast.LENGTH_SHORT).show();
                }
            }
        } catch (RuntimeException ignored) {
            // Clipboard unavailable in restricted context.
        }
    }

    private void openExternalUrl(String url, String fallbackLabel) {
        try {
            Intent viewIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            hostActivity.startActivity(viewIntent);
        } catch (RuntimeException ex) {
            LocketPatchesLogger.warn("Dialog", "Unable to open external URL (" + url + "): " + ex.getMessage());
            copyTextWithToast(
                    fallbackLabel,
                    url,
                    LocketI18n.tr("Không mở được trình duyệt — đã chép link", "No browser found — copied " + fallbackLabel)
            );
        }
    }

    private void restartApp() {
        LocketPatchesLogger.info("Dialog", "User triggered Restart Locket");
        LocketPatchesSettings.clearPendingRestart();
        dismiss();
        Intent launch = hostActivity.getPackageManager()
                .getLaunchIntentForPackage(hostActivity.getPackageName());
        if (launch != null) {
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            hostActivity.startActivity(launch);
        }
        hostActivity.finishAffinity();
        Process.killProcess(Process.myPid());
    }

    private void attachSwipeToDismiss(View handle) {
        final int dismissThreshold = theme.dp(110);
        handle.setOnTouchListener((v, event) -> {
            if (sheetContainer == null) {
                return false;
            }
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    dragStartRawY = event.getRawY();
                    isDraggingSheet = false;
                    return true;
                case MotionEvent.ACTION_MOVE: {
                    float dy = event.getRawY() - dragStartRawY;
                    if (dy > theme.dp(6)) {
                        isDraggingSheet = true;
                    }
                    if (isDraggingSheet) {
                        sheetContainer.setTranslationY(Math.max(0f, dy));
                    }
                    return true;
                }
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL: {
                    if (!isDraggingSheet) {
                        return false;
                    }
                    float dy = Math.max(0f, event.getRawY() - dragStartRawY);
                    isDraggingSheet = false;
                    if (dy >= dismissThreshold) {
                        sheetContainer.animate()
                                .translationY(sheetContainer.getHeight())
                                .alpha(0f)
                                .setDuration(180L)
                                .setInterpolator(new DecelerateInterpolator())
                                .withEndAction(this::dismiss)
                                .start();
                    } else {
                        sheetContainer.animate()
                                .translationY(0f)
                                .setDuration(180L)
                                .setInterpolator(new DecelerateInterpolator())
                                .start();
                    }
                    return true;
                }
                default:
                    return false;
            }
        });
    }
}
