// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketPatchesDialog.java
// Java / Android API 26+ / Data-driven Locket-native bottom-sheet Settings GUI

package io.github.ryuuseiakira.locket.extension;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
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

    private static final class SearchEntry {
        final View rowView;
        final LocketSheetComponents.OptionGroupViews optionGroup;
        final String primaryText;
        final String subOptionsText;

        SearchEntry(
                View rowView,
                LocketSheetComponents.OptionGroupViews optionGroup,
                String primaryText,
                String subOptionsText
        ) {
            this.rowView = rowView;
            this.optionGroup = optionGroup;
            this.primaryText = primaryText;
            this.subOptionsText = subOptionsText;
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
        View pauseRow = ui.addToggleRow(
                masterCard,
                "ic_settings",
                LocketTheme.COLOR_GOLD,
                LocketTheme.COLOR_GOLD_TINT,
                "Pause all patches",
                "Temporarily restore stock Locket behavior across toggleable patches",
                LocketPatchFeature.ToggleMode.RESTART,
                LocketPatchesSettings.isPaused(),
                checked -> {
                    LocketPatchesSettings.setPaused(hostActivity, checked);
                    applyPausedVisualState(checked);
                },
                this::showRestartBanner
        );
        registerSearchEntry(pauseRow, null, "master pause all patches stock restore restart", "");
        if (LocketPatchesSettings.hasAnyViewfinderIconFeatureApplied()) {
            View vfRow = ui.addToggleRow(
                    masterCard,
                    "ic_photo_camera",
                    LocketTheme.COLOR_WHITE,
                    LocketTheme.COLOR_WHITE_08,
                    "Viewfinder icons",
                    "Show overlay buttons on the camera viewfinder (grid, timer, etc.)",
                    LocketPatchFeature.ToggleMode.LIVE,
                    LocketPatchesSettings.isViewfinderIconsVisible(),
                    checked -> LocketPatchesSettings.setViewfinderIconsVisible(hostActivity, checked),
                    null
            );
            pauseAffectedRows.add(vfRow);
            registerSearchEntry(vfRow, null, "master viewfinder icons overlay buttons camera grid timer live", "");
        }
        registerSearchSection(ui.addSection(content, "MASTER", masterCard), masterCard);

        // 2. Data-driven feature sections from LocketPatchFeature registry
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
                LocketSheetComponents.ToggleListener listener = feature.isToggleable()
                        ? checked -> {
                            LocketPatchesSettings.setEnabled(hostActivity, currentFeature, checked);
                            updateFeatureOptionRowStates(currentFeature);
                        }
                        : null;

                View row = ui.addToggleRow(
                        card,
                        feature.iconDrawable,
                        iconTint,
                        iconBg,
                        feature.title,
                        feature.subtitle,
                        feature.mode,
                        LocketPatchesSettings.isEnabled(feature),
                        listener,
                        this::showRestartBanner
                );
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
                    for (final LocketPatchOption option : options) {
                        optionKeywords.append(' ').append(option.title).append(' ').append(option.subtitle);
                        Runnable restartHook = option.isLive() ? null : this::showRestartBanner;
                        if (option.type == LocketPatchOption.Type.BOOL) {
                            ui.addOptionToggleRow(
                                    createdGroup.trayContainer,
                                    option.title,
                                    option.subtitle,
                                    LocketPatchesSettings.getOptionBoolean(option),
                                    checked -> {
                                        LocketPatchesSettings.setOptionBoolean(hostActivity, option, checked);
                                        createdGroup.refreshSummary(LocketPatchesSettings.formatFeatureOptionsSummary(currentFeature));
                                    },
                                    restartHook
                            );
                        } else {
                            final TextView[] chipRef = new TextView[1];
                            boolean isEmoji = option.type == LocketPatchOption.Type.EMOJI_TEXT;
                            TextView chip = ui.addOptionValueRow(
                                    createdGroup.trayContainer,
                                    option.title,
                                    LocketPatchesSettings.formatOptionValue(option),
                                    isEmoji,
                                    () -> new LocketOptionPickerDialog(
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
                                    ).show()
                            );
                            chipRef[0] = chip;
                        }
                    }
                    featureOptionGroups.put(currentFeature, createdGroup);
                }

                registerSearchEntry(
                        row,
                        group,
                        section.header + " " + feature.title + " " + feature.subtitle + " " + feature.mode.label,
                        optionKeywords.toString()
                );

                if (feature == LocketPatchFeature.ANTI_UNSEND) {
                    clearUnsentSubtitle = ui.addActionRow(
                            card,
                            "ic_delete",
                            LocketTheme.COLOR_WHITE,
                            LocketTheme.COLOR_WHITE_08,
                            "Clear saved unsent messages",
                            buildClearUnsentSubtitle(),
                            LocketTheme.COLOR_WHITE,
                            this::confirmClearSavedUnsent
                    );
                    View clearUnsentRow = (View) clearUnsentSubtitle.getParent().getParent();
                    registerSearchEntry(
                            clearUnsentRow,
                            null,
                            section.header + " " + feature.title + " clear saved unsent messages erase disk vault",
                            ""
                    );
                }
                if (feature == LocketPatchFeature.REMOTE_CONFIG_EXPLORER) {
                    rcExplorerSubtitle = ui.addActionRow(
                            card,
                            "ic_admin_panel_settings",
                            LocketTheme.COLOR_GOLD,
                            LocketTheme.COLOR_GOLD_TINT,
                            "Open Remote Config explorer",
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
                            section.header + " " + feature.title + " open remote config explorer firebase override keys",
                            ""
                    );
                }
            }
            if (card.getChildCount() > 0) {
                registerSearchSection(ui.addSection(content, section.header, card), card);
            }
        }

        // 3. Diagnostics
        LinearLayout diagCard = ui.buildCard();
        logModeChip = ui.addModeChoiceRow(
                diagCard,
                "ic_text",
                LocketTheme.COLOR_GOLD,
                LocketTheme.COLOR_GOLD_TINT,
                "Diagnostic logging",
                "Turn off bug logs completely or enable detailed runtime traces",
                LocketPatchFeature.ToggleMode.LIVE,
                LocketPatchesSettings.getLogMode().label,
                () -> LocketOptionPickerDialog.forLogMode(
                        hostActivity,
                        theme,
                        this::refreshLoggingUi
                ).show()
        );
        registerSearchEntry(
                (View) logModeChip.getParent(),
                null,
                "diagnostics diagnostic logging bug logs detailed runtime traces live",
                ""
        );
        exportLogSubtitle = ui.addActionRow(
                diagCard,
                "ic_nav_share",
                LocketTheme.COLOR_WHITE,
                LocketTheme.COLOR_WHITE_08,
                "Export log",
                buildExportLogSubtitle(),
                LocketTheme.COLOR_WHITE,
                () -> LocketPatchesLogger.exportLog(hostActivity)
        );
        exportLogRow = (View) exportLogSubtitle.getParent().getParent();
        registerSearchEntry(exportLogRow, null, "diagnostics export log share crash history logcat", "");
        clearLogsSubtitle = ui.addActionRow(
                diagCard,
                "ic_delete",
                LocketTheme.COLOR_WHITE,
                LocketTheme.COLOR_WHITE_08,
                "Clear saved logs",
                buildClearLogsSubtitle(),
                LocketTheme.COLOR_WHITE,
                this::clearSavedLogs
        );
        registerSearchEntry(
                (View) clearLogsSubtitle.getParent().getParent(),
                null,
                "diagnostics clear saved logs erase diagnostic history",
                ""
        );
        TextView copyDebugSubtitle = ui.addActionRow(
                diagCard,
                "ic_copy",
                LocketTheme.COLOR_WHITE,
                LocketTheme.COLOR_WHITE_08,
                "Copy debug info",
                "Copy Locket version, patch version, and toggle states for issue reports",
                LocketTheme.COLOR_WHITE,
                this::copyDebugInfo
        );
        registerSearchEntry(
                (View) copyDebugSubtitle.getParent().getParent(),
                null,
                "diagnostics copy debug info version toggle states issue reports",
                ""
        );
        registerSearchSection(ui.addSection(content, "DIAGNOSTICS", diagCard), diagCard);
        refreshLoggingUi();

        // 4. Actions
        LinearLayout actionsCard = ui.buildCard();
        TextView restartSubtitle = ui.addActionRow(
                actionsCard,
                "ic_refresh",
                LocketTheme.COLOR_GOLD,
                LocketTheme.COLOR_GOLD_TINT,
                "Restart Locket",
                "Apply pending JS toggle changes immediately",
                LocketTheme.COLOR_GOLD,
                this::restartApp
        );
        registerSearchEntry(
                (View) restartSubtitle.getParent().getParent(),
                null,
                "actions restart locket apply pending toggle changes",
                ""
        );
        TextView resetSubtitle = ui.addActionRow(
                actionsCard,
                "ic_close_v2",
                LocketTheme.COLOR_DANGER,
                LocketTheme.COLOR_DANGER_TINT,
                "Reset to defaults",
                "Restore all switches and options back to their default state",
                LocketTheme.COLOR_DANGER,
                () -> {
                    LocketPatchesSettings.resetToDefaults(hostActivity);
                    dismiss();
                    LocketPatchesEntry.show(hostActivity);
                }
        );
        registerSearchEntry(
                (View) resetSubtitle.getParent().getParent(),
                null,
                "actions reset to defaults restore switches options default",
                ""
        );
        registerSearchSection(ui.addSection(content, "ACTIONS", actionsCard), actionsCard);

        applyPausedVisualState(LocketPatchesSettings.isPaused());

        emptySearchView = buildEmptySearchState();
        emptySearchView.setVisibility(View.GONE);
        content.addView(emptySearchView);

        TextView legend = new TextView(hostActivity);
        legend.setText("LIVE = instant  •  RESTART = tap Restart  •  PATCH-TIME = baked into APK");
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
                "Locket Patches v" + BuildConfig.BUNDLE_VERSION
                        + "  •  Locket " + LocketPatchesSettings.getLocketVersion(hostActivity)
                        + "  •  " + LocketPatchesSettings.getAppliedPatchCount() + " patches"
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
        input.setHint("Search patches, options, or actions...");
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
        title.setText("No matching settings");
        title.setTextColor(LocketTheme.COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        title.setTypeface(theme.fontBold);
        title.setGravity(Gravity.CENTER_HORIZONTAL);
        card.addView(title);

        TextView subtitle = new TextView(hostActivity);
        subtitle.setText("Try searching for another feature, option, or keyword");
        subtitle.setTextColor(LocketTheme.COLOR_WHITE_60);
        subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        subtitle.setTypeface(theme.fontMedium);
        subtitle.setGravity(Gravity.CENTER_HORIZONTAL);
        subtitle.setPadding(0, theme.dp(4), 0, theme.dp(14));
        card.addView(subtitle);

        TextView clearBtn = new TextView(hostActivity);
        clearBtn.setText("Clear search");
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
        if (rowView == null) {
            return;
        }
        String normPrimary = primaryText == null ? "" : primaryText.toLowerCase(Locale.US);
        String normSub = subOptionsText == null ? "" : subOptionsText.toLowerCase(Locale.US);
        searchEntries.add(new SearchEntry(rowView, optionGroup, normPrimary, normSub));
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

    private void applySearchFilter(String rawQuery) {
        String trimmed = rawQuery == null ? "" : rawQuery.trim().toLowerCase(Locale.US);
        boolean filtering = !trimmed.isEmpty();
        if (searchClearBtn != null) {
            searchClearBtn.setVisibility(filtering ? View.VISIBLE : View.GONE);
        }

        String[] tokens = tokenizeQuery(trimmed);
        int visibleCount = 0;

        for (SearchEntry entry : searchEntries) {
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
        if (contentScrollView != null) {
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
        title.setText("Locket Patches");
        title.setTextColor(LocketTheme.COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 21);
        title.setTypeface(theme.fontBold);
        title.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        header.addView(title);

        headerPausedPill = ui.buildPill("PAUSED", LocketTheme.COLOR_GOLD_TINT, LocketTheme.COLOR_GOLD);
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
        label.setText("Restart Locket to apply changes");
        label.setTextColor(LocketTheme.COLOR_GOLD_LIGHT);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        label.setTypeface(theme.fontSemibold);
        label.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        banner.addView(label);

        TextView btn = new TextView(hostActivity);
        btn.setText("Restart");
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
    }

    private void updateFeatureOptionRowStates(LocketPatchFeature feature) {
        LocketSheetComponents.OptionGroupViews group = featureOptionGroups.get(feature);
        if (group == null) {
            return;
        }
        // Camera grid sub-options stay interactive while unpaused so users can configure the
        // viewfinder quick-toggle button, layout, or opacity even when grid lines are currently OFF.
        boolean active = !feature.isToggleable()
                || (!LocketPatchesSettings.isPaused()
                && (feature == LocketPatchFeature.CAMERA_GRID_OVERLAY
                || LocketPatchesSettings.isEnabled(feature)));
        group.setActive(active);
    }

    private String buildClearUnsentSubtitle() {
        LocketUnsentStore.Stats stats = LocketUnsentStore.getStats();
        if (stats.unsentCount == 0 && stats.cachedCount == 0) {
            return "No saved 1-on-1 unsent messages on disk";
        }
        String sizeStr;
        if (stats.fileBytes < 1024L) {
            sizeStr = stats.fileBytes + " B";
        } else {
            sizeStr = String.format(java.util.Locale.US, "%.1f KB", stats.fileBytes / 1024.0);
        }
        StringBuilder sb = new StringBuilder();
        sb.append(stats.unsentCount).append(stats.unsentCount == 1 ? " unsent" : " unsent");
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
            Toast.makeText(hostActivity, "No saved unsent messages to clear", Toast.LENGTH_SHORT).show();
            return;
        }
        new AlertDialog.Builder(hostActivity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle("Clear saved unsent messages?")
                .setMessage("This erases all locally saved 1-on-1 DM unsent messages and vault cache from disk. Group chat history is unaffected.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Clear", (d, which) -> {
                    LocketUnsentStore.clearAll();
                    if (clearUnsentSubtitle != null) {
                        clearUnsentSubtitle.setText(buildClearUnsentSubtitle());
                    }
                    showRestartBanner();
                    Toast.makeText(hostActivity, "Cleared saved unsent messages", Toast.LENGTH_SHORT).show();
                })
                .show();
    }

    private String buildRcExplorerSubtitle() {
        int count = LocketRemoteConfigStore.getOverrideCount();
        if (count == 0) {
            return "Browse & override live Firebase Remote Config keys";
        }
        return count + (count == 1 ? " active override" : " active overrides")
                + " — tap to browse or edit";
    }

    private String buildExportLogSubtitle() {
        LocketPatchesLogger.LogMode mode = LocketPatchesSettings.getLogMode();
        if (mode == LocketPatchesLogger.LogMode.OFF) {
            return "Enable diagnostic logging above to record & export logs";
        }
        if (mode == LocketPatchesLogger.LogMode.DETAILED) {
            return "Save & share verbose hook, bridge, video & crash traces";
        }
        return "Save & share diagnostic log, toggle states, crash history, and recent logcat";
    }

    private String buildClearLogsSubtitle() {
        if (LocketPatchesSettings.getLogMode() == LocketPatchesLogger.LogMode.OFF) {
            return "Logging disabled — no bug logs stored";
        }
        return LocketPatchesLogger.formatSavedLogSize() + " — erase local diagnostic history";
    }

    private void refreshLoggingUi() {
        LocketPatchesLogger.LogMode mode = LocketPatchesSettings.getLogMode();
        if (logModeChip != null) {
            logModeChip.setText(mode.label);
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
            Toast.makeText(hostActivity, "Cleared saved logs", Toast.LENGTH_SHORT).show();
        }));
    }

    private void copyDebugInfo() {
        try {
            ClipboardManager clipboard = (ClipboardManager) hostActivity
                    .getSystemService(Context.CLIPBOARD_SERVICE);
            if (clipboard != null) {
                clipboard.setPrimaryClip(ClipData.newPlainText(
                        "Locket Patches Debug Info",
                        LocketPatchesSettings.buildDebugSummary(hostActivity)
                ));
                Toast.makeText(hostActivity, "Copied debug info", Toast.LENGTH_SHORT).show();
            }
        } catch (RuntimeException ignored) {
            // Clipboard unavailable in restricted context.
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
