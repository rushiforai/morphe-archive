/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * Copyright (C) 2026 RyuuseiAkira (https://github.com/RyuuseiAkira/locket-patches)
 * Copyright (C) 2026 toidicakhia
 * Modified by https://github.com/toidicakhia/morphe-app-patches
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
// Native dark bottom-sheet Custom Captions Studio with 2/3-stop HSV gradient builder.

package me.toidicakhia.extension.locket.captions;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import me.toidicakhia.extension.locket.LocketFonts;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.settings.LocketPreferences;
import me.toidicakhia.extension.locket.ui.LocketBottomSheetChrome;
import me.toidicakhia.extension.locket.ui.LocketUiKit;

/**
 * Native dark bottom-sheet studio allowing users to design, edit, reorder, and delete up to 16
 * custom emoji + 2/3-stop vertical gradient caption cards with WCAG auto-contrast or custom text
 * colors.
 *
 * <p>Adapted from {@code ryuuseiakira/locket-patches} / {@code k4z3x0r/kazexor-patches} (GPL-3.0).
 */
@SuppressWarnings("unused")
public final class LocketCustomCaptionsDialog extends Dialog {

    private static final String LOG_TAG = "LocketCustomCaptionsDialog";
    static final int MAX_CUSTOM_CARDS = LocketCaptionPresets.MAX_CUSTOM_CARDS;

    private static final int COLOR_SCRIM = LocketUiKit.COLOR_SCRIM;
    private static final int COLOR_SHEET_BG = LocketUiKit.COLOR_CARD;
    static final int COLOR_CARD_BG = 0xFF262629;
    static final int COLOR_SUBCARD_BG = LocketUiKit.COLOR_SURFACE;
    private static final int STAGE_BG_COLOR = 0xFF101114;
    static final int SEGMENT_TRACK_BG = LocketUiKit.COLOR_SURFACE;
    static final int COLOR_WHITE = LocketUiKit.COLOR_TEXT_PRIMARY;
    static final int COLOR_WHITE_60 = LocketUiKit.COLOR_TEXT_SECONDARY;
    static final int COLOR_WHITE_50 = LocketUiKit.COLOR_TEXT_TERTIARY;
    static final int COLOR_WHITE_20 = LocketUiKit.COLOR_STROKE;
    static final int COLOR_WHITE_12 = 0x1FFFFFFF;
    static final int COLOR_WHITE_08 = 0x14FFFFFF;
    static final int COLOR_GOLD = LocketUiKit.COLOR_ACCENT;
    static final int COLOR_GOLD_LIGHT = 0xFFF4CE6A;
    static final int COLOR_GOLD_TINT = LocketUiKit.COLOR_ACCENT_TINT;
    static final int COLOR_GOLD_STROKE = LocketUiKit.COLOR_ACCENT_STROKE;
    private static final int COLOR_GOLD_BANNER = 0x2EE8B84B;
    private static final int COLOR_ON_GOLD = LocketUiKit.COLOR_ACCENT_TEXT;
    static final int COLOR_DANGER = LocketUiKit.COLOR_DANGER;
    static final int COLOR_DANGER_TINT = LocketUiKit.COLOR_DANGER_TINT;
    static final int COLOR_DANGER_STROKE = LocketUiKit.COLOR_DANGER_STROKE;
    private static final int COLOR_LIVE_GREEN = 0xFF34C759;
    private static final int COLOR_LIVE_GREEN_TINT = 0x2634C759;
    private static final int COLOR_LIVE_GREEN_STROKE = 0x5534C759;

    static final int TAB_PRESETS = 0;
    static final int TAB_CUSTOM = 1;

    static final int TARGET_TOP = 0;
    static final int TARGET_MID = 1;
    static final int TARGET_BOTTOM = 2;
    static final int TARGET_TEXT = 3;

    static final int TEXT_MODE_AUTO = 0;
    static final int TEXT_MODE_WHITE = 1;
    static final int TEXT_MODE_DARK = 2;
    static final int TEXT_MODE_CUSTOM = 3;

    static final int SWIPE_ACTION_DISMISS_DIRECT = 0;
    static final int SWIPE_ACTION_RESTORE_AND_PROMPT = 1;

    private static final String[] QUICK_EMOJIS = {
        "\u2728", "\uD83D\uDD25", "\u2764\uFE0F", "\u2615",
        "\uD83E\uDDCB", "\uD83C\uDF19", "\uD83C\uDFA7", "\uD83E\uDEF6",
        "\uD83D\uDCF8", "\uD83D\uDC85", "\uD83C\uDF5C", "\uD83C\uDFAE",
        "\uD83C\uDF38", "\u26A1", "\uD83E\uDD42", "\uD83E\uDDF8",
    };

    private static WeakReference<LocketCustomCaptionsDialog> activeDialogRef = new WeakReference<>(null);

    final Activity hostActivity;
    final Runnable onChanged;
    final float density;
    final Typeface fontBold;
    final Typeface fontMedium;
    final List<LocketCaptionPresets.CustomCard> cards;
    final Random random = new Random();
    final LocketCustomCaptionsGradientControls gradientControls = new LocketCustomCaptionsGradientControls(this);
    final LocketCustomCaptionsLibrary library = new LocketCustomCaptionsLibrary(this);

    // Window / sheet refs
    private View backdropView;
    private View sheetContainer;
    ScrollView mainScrollView;
    private boolean dismissingAnimated;

    // Header & status views
    private TextView liveBadgePill;
    private TextView countBadgePill;
    private View disabledWarningBar;
    private TextView footerNoticeView;

    // Hero live preview stage views
    private LocketCustomCaptionsLibrary.AmbientGlowView stageGlowView;
    private TextView previewPill;
    private GradientDrawable previewPillBg;
    private View editingBannerPill;
    private TextView editingBannerLabel;
    private TextView stageStopBadge;

    // Input views
    EditText emojiInput;
    private GradientDrawable emojiInputBg;
    private LinearLayout captionBoxView;
    private GradientDrawable captionBoxBg;
    private TextView noEmojiChip;
    private Boolean lastNoEmojiChipActive;
    EditText textInput;
    private TextView charCountView;
    private TextView validationErrorView;
    private boolean hasValidationError;
    private boolean validationErrorIsDelimiter;
    private boolean emojiErrorHighlighted;
    private boolean textErrorHighlighted;

    // Segmented studio tabs
    TextView presetsTabBtn;
    TextView customTabBtn;
    View presetsPanel;
    View customPanel;
    final List<TextView> presetChipViews = new ArrayList<>();

    // Custom gradient controls
    LocketCustomCaptionsGradientControls.StopChipViews topStopChip;
    LocketCustomCaptionsGradientControls.StopChipViews midStopChip;
    LocketCustomCaptionsGradientControls.StopChipViews bottomStopChip;
    TextView toggleMidBtn;
    LocketHsvColorPickerView colorPicker;
    TextView textModeAutoBtn;
    GradientDrawable textModeAutoBg;
    TextView textModeWhiteBtn;
    GradientDrawable textModeWhiteBg;
    TextView textModeDarkBtn;
    GradientDrawable textModeDarkBg;
    LinearLayout textModeCustomBtn;
    GradientDrawable textModeCustomBg;
    View textModeCustomDot;
    GradientDrawable textModeCustomDotBg;
    TextView textModeCustomLabel;
    boolean textModeChipsInitialized;
    int lastStyledTextMode = -1;
    boolean lastStyledEditingTextColor;
    int lastStyledCustomTextColor;

    // CTA & saved library
    private TextView cancelEditBtn;
    private TextView primaryCtaBtn;
    private TextView savedSectionHeader;
    LinearLayout listContainer;
    private TextView clearAllBtn;

    // Mutable studio state
    int activeTab = TAB_PRESETS;
    int selectedPresetIndex = 0;
    int activeTarget = TARGET_TOP;
    boolean hasMidStop;
    int topColor = 0xFFFF512F;
    int midColor = 0xFF7B2FF7;
    int bottomColor = 0xFFF09819;
    int textMode = TEXT_MODE_AUTO;
    int customTextColor = 0xFFFFFFFF;
    int editingIndex = -1;

    public static Dialog show(Activity activity) {
        return show(activity, null);
    }

    public static Dialog show(Activity activity, Runnable onChanged) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return null;
        }
        if (Looper.myLooper() != Looper.getMainLooper()) {
            final WeakReference<Activity> ref = new WeakReference<>(activity);
            new Handler(Looper.getMainLooper()).post(() -> {
                Activity host = ref.get();
                if (host != null && !host.isFinishing() && !host.isDestroyed()) {
                    show(host, onChanged);
                }
            });
            return null;
        }
        LocketCustomCaptionsDialog existing = activeDialogRef.get();
        if (existing != null
                && existing.isShowing()
                && existing.hostActivity == activity
                && !existing.hostActivity.isFinishing()
                && !existing.hostActivity.isDestroyed()) {
            return existing;
        }
        if (existing != null) {
            existing.dismiss();
        }
        try {
            LocketPreferences.init(activity);
            LocketCustomCaptionsDialog dialog = new LocketCustomCaptionsDialog(activity, onChanged);
            activeDialogRef = new WeakReference<>(dialog);
            dialog.setOnDismissListener(ignored -> dialog.clearActiveRefIfSelf());
            dialog.show();
            return dialog.isShowing() ? dialog : null;
        } catch (RuntimeException ex) {
            LocketLogger.w(LOG_TAG, "Failed to open LocketCustomCaptionsDialog: " + ex.getMessage());
            return null;
        }
    }

    private LocketCustomCaptionsDialog(Activity activity, Runnable onChanged) {
        super(activity, android.R.style.Theme_Translucent_NoTitleBar);
        this.hostActivity = activity;
        this.onChanged = onChanged;
        DisplayMetrics dm = activity.getResources().getDisplayMetrics();
        this.density = dm.density > 0f ? dm.density : 1f;
        this.fontBold = resolveBoldFont(activity);
        this.fontMedium = resolveMediumFont(activity);
        this.cards = new ArrayList<>(LocketCaptionPresets.parseCustomCards(LocketSettings.CUSTOM_CAPTIONS_SPEC.get()));
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setCancelable(true);
        setCanceledOnTouchOutside(false);
        setContentView(buildContent());
    }

    int dp(float value) {
        return Math.round(value * density);
    }

    private static Typeface resolveBoldFont(Activity activity) {
        return LocketFonts.resolveUiTypeface(activity, LocketFonts.WEIGHT_BOLD);
    }

    private static Typeface resolveMediumFont(Activity activity) {
        return LocketFonts.resolveUiTypeface(activity, LocketFonts.WEIGHT_MEDIUM);
    }

    @Override
    protected void onStart() {
        super.onStart();
        dismissingAnimated = false;
        configureWindow();
        animateSheetEntrance();
    }

    @Override
    public void onBackPressed() {
        requestDismiss();
    }

    static boolean hasUnsavedCaptionInput(int editingIdx, String rawText) {
        if (editingIdx >= 0) {
            return true;
        }
        return rawText != null && !rawText.trim().isEmpty();
    }

    static int resolveSwipeDismissAction(int editingIdx, String rawText) {
        return hasUnsavedCaptionInput(editingIdx, rawText)
                ? SWIPE_ACTION_RESTORE_AND_PROMPT
                : SWIPE_ACTION_DISMISS_DIRECT;
    }

    private boolean hasUnsavedEdits() {
        String rawText = textInput != null && textInput.getText() != null ? textInput.getText().toString() : "";
        return hasUnsavedCaptionInput(editingIndex, rawText);
    }

    private void restoreSheetAfterCancelledSwipe() {
        if (sheetContainer != null) {
            sheetContainer.animate().cancel();
            sheetContainer.setAlpha(1f);
            sheetContainer.setTranslationY(0f);
        }
    }

    private boolean canDismissOnGrabberSwipe() {
        if (dismissingAnimated || !isShowing()) {
            return false;
        }
        String rawText = textInput != null && textInput.getText() != null ? textInput.getText().toString() : "";
        if (resolveSwipeDismissAction(editingIndex, rawText) == SWIPE_ACTION_RESTORE_AND_PROMPT) {
            restoreSheetAfterCancelledSwipe();
            requestDismiss();
            return false;
        }
        return true;
    }

    private void dismissDirectlyAfterSwipe() {
        if (dismissingAnimated || !isShowing()) {
            return;
        }
        dismissingAnimated = true;
        dismiss();
    }

    private void requestDismiss() {
        if (dismissingAnimated || !isShowing()) {
            return;
        }
        if (hasUnsavedEdits() && LocketUiKit.isActivityAlive(hostActivity)) {
            LocketUiKit.showConfirmDialog(hostActivity,
                    LocketStrings.t("locket.discard_unsaved_changes"),
                    LocketStrings.t("locket.your_current_caption_edits_have_not_been_saved_yet"),
                    LocketStrings.t("locket.discard"),
                    LocketStrings.t("locket.keep_editing"),
                    true, this::animateAndDismiss);
            return;
        }
        animateAndDismiss();
    }

    private void animateAndDismiss() {
        if (dismissingAnimated) {
            return;
        }
        dismissingAnimated = true;
        LocketBottomSheetChrome.animateDismiss(sheetContainer, density, this::dismiss);
    }

    @Override
    public void show() {
        if (hostActivity == null || hostActivity.isFinishing() || hostActivity.isDestroyed()) {
            return;
        }
        try {
            super.show();
            LocketUiKit.trackDialogForLifecycle(hostActivity, this);
        } catch (RuntimeException ex) {
            clearActiveRefIfSelf();
            LocketLogger.w(LOG_TAG, "Failed to show LocketCustomCaptionsDialog: " + ex.getMessage());
        }
    }

    @Override
    public void dismiss() {
        clearActiveRefIfSelf();
        try {
            if (isShowing()) {
                super.dismiss();
            }
        } catch (RuntimeException ignored) {
        }
    }

    private void clearActiveRefIfSelf() {
        WeakReference<LocketCustomCaptionsDialog> ref = activeDialogRef;
        if (ref != null && ref.get() == this) {
            activeDialogRef = new WeakReference<>(null);
        }
    }

    private void configureWindow() {
        LocketBottomSheetChrome.configureWindow(getWindow(), backdropView, sheetContainer, dp(32), dp(14), true);
        LocketBottomSheetChrome.applyTabletMaxWidth(sheetContainer);
    }

    private void animateSheetEntrance() {
        LocketBottomSheetChrome.animateEntrance(sheetContainer, density);
    }

    private View buildContent() {
        FrameLayout backdrop = new FrameLayout(getContext());
        backdrop.setBackgroundColor(COLOR_SCRIM);
        backdrop.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        backdrop.setLayoutParams(
                new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        backdrop.setOnClickListener(v -> requestDismiss());
        this.backdropView = backdrop;

        LinearLayout sheet = new LinearLayout(getContext());
        sheet.setOrientation(LinearLayout.VERTICAL);
        sheet.setClickable(true);
        sheet.setBackground(buildSheetBackground());
        sheet.setPaddingRelative(0, dp(10), 0, dp(14));
        FrameLayout.LayoutParams sheetLp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        sheetLp.topMargin = dp(32);
        sheet.setLayoutParams(sheetLp);
        this.sheetContainer = sheet;

        sheet.addView(buildGrabber());
        sheet.addView(buildHeader());

        disabledWarningBar = buildDisabledWarningBar();
        sheet.addView(disabledWarningBar);

        // Capped-height ScrollView so studio overflow never clips header or bottom footer notice.
        ScrollView scroll = new ScrollView(getContext()) {
            @Override
            protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
                DisplayMetrics dm = getResources().getDisplayMetrics();
                int maxScrollHeight = Math.max(dp(220), Math.round(dm.heightPixels * 0.72f));
                int cappedHeight = maxScrollHeight;
                if (MeasureSpec.getMode(heightMeasureSpec) != MeasureSpec.UNSPECIFIED) {
                    int available = MeasureSpec.getSize(heightMeasureSpec);
                    if (available > 0) {
                        boolean warningVisible =
                                disabledWarningBar != null && disabledWarningBar.getVisibility() == View.VISIBLE;
                        int chromeAllowance = dp(warningVisible ? 192 : 136);
                        int remaining =
                                available > chromeAllowance ? available - chromeAllowance : Math.max(1, available / 2);
                        cappedHeight = Math.min(maxScrollHeight, Math.max(1, remaining));
                    }
                }
                super.onMeasure(widthMeasureSpec, MeasureSpec.makeMeasureSpec(cappedHeight, MeasureSpec.AT_MOST));
            }
        };
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        this.mainScrollView = scroll;

        LinearLayout content = new LinearLayout(getContext());
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPaddingRelative(dp(16), dp(4), dp(16), dp(16));
        content.setLayoutParams(
                new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // 1. Hero Live Preview Stage
        content.addView(buildPreviewStage());

        // 2. Composer Card (Inputs + Validation + Emoji Strip + Segmented Gradient Studio + CTA)
        LinearLayout composer = buildCard();
        composer.setPaddingRelative(dp(14), dp(14), dp(14), dp(14));
        LinearLayout.LayoutParams composerLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        composerLp.topMargin = dp(12);
        composer.setLayoutParams(composerLp);

        composer.addView(buildInputRow());
        validationErrorView = buildValidationErrorView();
        composer.addView(validationErrorView);
        composer.addView(buildEmojiQuickStrip());
        composer.addView(gradientControls.buildSegmentedTabs());

        presetsPanel = gradientControls.buildPresetsPanel();
        composer.addView(presetsPanel);

        customPanel = gradientControls.buildCustomGradientPanel();
        composer.addView(customPanel);

        composer.addView(buildCtaRow());
        content.addView(composer);

        // 3. Saved Cards Library
        savedSectionHeader = buildSectionHeader(buildSavedHeaderText());
        content.addView(savedSectionHeader);

        listContainer = buildCard();
        listContainer.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        content.addView(listContainer);

        clearAllBtn = library.buildClearAllButton();
        content.addView(clearAllBtn);

        View patchPresetsSection = library.buildPatchPresetsSection();
        if (patchPresetsSection != null) {
            content.addView(patchPresetsSection);
        }

        scroll.addView(content);
        sheet.addView(scroll);

        // Pinned honest restart notice at bottom of sheet
        sheet.addView(buildFooterNotice());

        backdrop.addView(sheet);

        // Initialize state
        gradientControls.applyPresetSelection(0, false);
        refreshWarningBarVisibility();
        gradientControls.switchTab(TAB_PRESETS);
        updateEditingChrome();
        updateHeaderCounts();
        updatePreview();
        library.rebuildCardsList();

        return backdrop;
    }

    private GradientDrawable buildSheetBackground() {
        return LocketBottomSheetChrome.buildSheetBackground(density, COLOR_SHEET_BG, COLOR_WHITE_12);
    }

    LinearLayout buildCard() {
        return LocketBottomSheetChrome.buildCard(getContext(), density, COLOR_CARD_BG, COLOR_WHITE_08);
    }

    GradientDrawable buildSubCardBackground() {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(COLOR_SUBCARD_BG);
        bg.setCornerRadius(dp(12));
        bg.setStroke(dp(1), COLOR_WHITE_08);
        return bg;
    }

    private GradientDrawable buildChipBackground() {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(COLOR_WHITE_08);
        bg.setCornerRadius(dp(10));
        bg.setStroke(dp(1), COLOR_WHITE_12);
        return bg;
    }

    private View buildGrabber() {
        return LocketBottomSheetChrome.buildGrabber(getContext(), density, COLOR_WHITE_20, sheetContainer,
                this::canDismissOnGrabberSwipe, this::dismissDirectlyAfterSwipe);
    }

    private View buildHeader() {
        LinearLayout header = new LinearLayout(getContext());
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPaddingRelative(dp(20), dp(4), dp(12), dp(10));
        header.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView title = new TextView(getContext());
        title.setText(LocketStrings.t("locket.custom_captions_studio"));
        title.setTextColor(COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18.5f);
        title.setTypeface(fontBold);
        title.setSingleLine(true);
        title.setEllipsize(TextUtils.TruncateAt.END);
        title.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        LocketUiKit.setHeadingRole(title);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        titleLp.setMarginEnd(dp(8));
        title.setLayoutParams(titleLp);
        header.addView(title);

        liveBadgePill = buildLivePill();
        LinearLayout.LayoutParams liveLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        liveLp.setMarginEnd(dp(6));
        liveBadgePill.setLayoutParams(liveLp);
        liveBadgePill.setVisibility(LocketCaptionPresets.isLiveSyncAvailable() ? View.VISIBLE : View.GONE);
        header.addView(liveBadgePill);

        countBadgePill = buildGoldPill(cards.size() + " / " + MAX_CUSTOM_CARDS);
        LinearLayout.LayoutParams countLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        countLp.setMarginEnd(dp(8));
        countBadgePill.setLayoutParams(countLp);
        header.addView(countBadgePill);

        header.addView(buildCloseButton());
        return header;
    }

    private TextView buildLivePill() {
        TextView pill = new TextView(getContext());
        pill.setText(LocketStrings.t("locket.live_2"));
        pill.setTextColor(COLOR_LIVE_GREEN);
        pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
        pill.setTypeface(fontBold);
        pill.setPaddingRelative(dp(7), dp(3), dp(7), dp(3));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(COLOR_LIVE_GREEN_TINT);
        bg.setCornerRadius(dp(8));
        bg.setStroke(dp(1), COLOR_LIVE_GREEN_STROKE);
        pill.setBackground(bg);
        return pill;
    }

    private TextView buildGoldPill(String text) {
        TextView pill = new TextView(getContext());
        pill.setText(LocketStrings.t(text));
        pill.setTextColor(COLOR_GOLD);
        pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        pill.setTypeface(fontBold);
        pill.setPaddingRelative(dp(8), dp(3), dp(8), dp(3));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(COLOR_GOLD_TINT);
        bg.setCornerRadius(dp(8));
        bg.setStroke(dp(1), COLOR_GOLD_STROKE);
        pill.setBackground(bg);
        return pill;
    }

    private View buildCloseButton() {
        return LocketBottomSheetChrome.buildCloseButton(getContext(), density, COLOR_WHITE_60, COLOR_WHITE_08,
                LocketStrings.t("locket.close_custom_captions_studio"), this::requestDismiss);
    }

    private View buildDisabledWarningBar() {
        LinearLayout bar = new LinearLayout(getContext());
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPaddingRelative(dp(14), dp(8), dp(10), dp(8));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(COLOR_GOLD_BANNER);
        bg.setCornerRadius(dp(14));
        bg.setStroke(dp(1), COLOR_GOLD_STROKE);
        bar.setBackground(bg);

        LinearLayout.LayoutParams lp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMarginStart(dp(16));
        lp.setMarginEnd(dp(16));
        lp.bottomMargin = dp(8);
        bar.setLayoutParams(lp);

        TextView msg = new TextView(getContext());
        msg.setText(LocketStrings.t("locket.custom_captions_are_off"));
        msg.setTextColor(COLOR_GOLD_LIGHT);
        msg.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        msg.setTypeface(fontBold);
        msg.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        LinearLayout.LayoutParams msgLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        msgLp.setMarginEnd(dp(8));
        msg.setLayoutParams(msgLp);
        bar.addView(msg);

        TextView enableBtn = new TextView(getContext());
        enableBtn.setText(LocketStrings.t("locket.enable"));
        enableBtn.setGravity(Gravity.CENTER);
        enableBtn.setMinimumHeight(dp(LocketUiKit.TOUCH_TARGET_DP));
        enableBtn.setMinimumWidth(dp(64));
        enableBtn.setTextColor(COLOR_ON_GOLD);
        enableBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        enableBtn.setTypeface(fontBold);
        enableBtn.setPaddingRelative(dp(14), dp(10), dp(14), dp(10));
        int btnRadius = dp(12);
        GradientDrawable btnBg =
                new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, new int[] {COLOR_GOLD_LIGHT, COLOR_GOLD});
        btnBg.setCornerRadius(btnRadius);
        enableBtn.setBackground(LocketUiKit.rippleBackground(btnBg, btnRadius, LocketUiKit.COLOR_RIPPLE));
        enableBtn.setClickable(true);
        LocketUiKit.setButtonRole(enableBtn);
        enableBtn.setOnClickListener(v -> {
            LocketSettings.CUSTOM_CAPTIONS_STUDIO.set(hostActivity, true);
            boolean syncedLive = LocketCaptionPresets.pushLiveCustomCaptions();
            updateLiveSyncIndicators(syncedLive || LocketCaptionPresets.isLiveSyncAvailable());
            refreshWarningBarVisibility();
            if (onChanged != null) {
                onChanged.run();
            }
            Toast.makeText(
                            hostActivity,
                            syncedLive
                                    ? LocketStrings.t("locket.custom_captions_enabled_updated_live")
                                    : LocketStrings.t("locket.custom_captions_enabled_restart_locket_to_apply"),
                            Toast.LENGTH_SHORT)
                    .show();
        });
        bar.addView(enableBtn);
        return bar;
    }

    private View buildFooterNotice() {
        TextView notice = new TextView(getContext());
        notice.setTextColor(COLOR_WHITE_50);
        notice.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        notice.setTypeface(fontMedium);
        notice.setGravity(Gravity.CENTER);
        notice.setPaddingRelative(dp(16), dp(10), dp(16), dp(2));
        notice.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        this.footerNoticeView = notice;
        updateLiveSyncIndicators(LocketCaptionPresets.isLiveSyncAvailable());
        return notice;
    }

    void updateLiveSyncIndicators(boolean liveAvailable) {
        if (liveBadgePill != null) {
            liveBadgePill.setVisibility(liveAvailable ? View.VISIBLE : View.GONE);
        }
        if (footerNoticeView != null) {
            footerNoticeView.setText(
                    liveAvailable
                            ? LocketStrings.t("locket.updated_live_in_the_caption_picker")
                            : LocketStrings.t("locket.restart_locket_to_refresh_the_caption_picker"));
        }
    }

    TextView buildSectionHeader(String text) {
        TextView header = new TextView(getContext());
        header.setText(LocketStrings.t(text));
        header.setTextColor(COLOR_WHITE_50);
        header.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        header.setTypeface(fontBold);
        header.setLetterSpacing(0.08f);
        header.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        LocketUiKit.setHeadingRole(header);
        LinearLayout.LayoutParams lp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(16);
        lp.bottomMargin = dp(8);
        lp.setMarginStart(dp(4));
        header.setLayoutParams(lp);
        return header;
    }

    private View buildPreviewStage() {
        FrameLayout stage = new FrameLayout(getContext());
        stage.setMinimumHeight(dp(126));
        GradientDrawable stageBg = new GradientDrawable();
        stageBg.setColor(STAGE_BG_COLOR);
        stageBg.setCornerRadius(dp(20));
        stageBg.setStroke(dp(1), 0x1AFFFFFF);
        stage.setBackground(stageBg);
        stage.setClipToOutline(true);
        stage.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        stageGlowView = new LocketCustomCaptionsLibrary.AmbientGlowView(getContext());
        stageGlowView.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        stageGlowView.setLayoutParams(
                new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        stage.addView(stageGlowView);

        // Editing indicator pill (top-start of stage, visible only when editingIndex >= 0)
        LinearLayout editPill = new LinearLayout(getContext());
        editPill.setOrientation(LinearLayout.HORIZONTAL);
        editPill.setGravity(Gravity.CENTER_VERTICAL);
        editPill.setPaddingRelative(dp(10), dp(4), dp(10), dp(4));
        int editRadius = dp(12);
        GradientDrawable editBg = LocketUiKit.roundedRect(COLOR_GOLD_BANNER, editRadius, dp(1), COLOR_GOLD_STROKE);
        editPill.setBackground(LocketUiKit.rippleBackground(editBg, editRadius, LocketUiKit.COLOR_RIPPLE));
        editPill.setClickable(true);
        LocketUiKit.setButtonRole(editPill);
        FrameLayout.LayoutParams editLp =
                new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        editLp.gravity = Gravity.TOP | Gravity.START;
        editLp.setMarginStart(dp(12));
        editLp.topMargin = dp(10);
        editPill.setLayoutParams(editLp);
        editPill.setOnClickListener(v -> library.cancelEditMode());

        editingBannerLabel = new TextView(getContext());
        editingBannerLabel.setTextColor(COLOR_GOLD_LIGHT);
        editingBannerLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        editingBannerLabel.setTypeface(fontBold);
        editPill.addView(editingBannerLabel);
        editPill.setVisibility(View.GONE);
        editingBannerPill = editPill;
        stage.addView(editPill);

        // Centered Hero Live Caption Pill (WRAP_CONTENT stage grows cleanly at 1.5x+ font_scale)
        previewPill = new TextView(getContext());
        previewPill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        previewPill.setTypeface(fontBold);
        previewPill.setMaxLines(2);
        previewPill.setEllipsize(TextUtils.TruncateAt.END);
        previewPill.setGravity(Gravity.CENTER);
        previewPill.setMaxWidth(dp(290));
        previewPill.setPaddingRelative(dp(20), dp(10), dp(20), dp(10));
        previewPill.setElevation(dp(8));
        previewPillBg = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, resolveActiveGradientColors());
        previewPillBg.setCornerRadius(dp(24));
        previewPill.setBackground(previewPillBg);
        FrameLayout.LayoutParams pillLp =
                new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pillLp.gravity = Gravity.CENTER;
        pillLp.topMargin = dp(38);
        pillLp.bottomMargin = dp(30);
        pillLp.setMarginStart(dp(12));
        pillLp.setMarginEnd(dp(12));
        previewPill.setLayoutParams(pillLp);
        stage.addView(previewPill);

        // Subtle stop count badge (bottom-end)
        stageStopBadge = new TextView(getContext());
        stageStopBadge.setTextColor(COLOR_WHITE_60);
        stageStopBadge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        stageStopBadge.setTypeface(fontMedium);
        FrameLayout.LayoutParams badgeLp =
                new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        badgeLp.gravity = Gravity.BOTTOM | Gravity.END;
        badgeLp.setMarginEnd(dp(12));
        badgeLp.bottomMargin = dp(8);
        stageStopBadge.setLayoutParams(badgeLp);
        stage.addView(stageStopBadge);

        return stage;
    }

    private TextView buildValidationErrorView() {
        TextView error = new TextView(getContext());
        error.setTextColor(COLOR_DANGER);
        error.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        error.setTypeface(fontMedium);
        error.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        error.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        error.setVisibility(View.GONE);
        LinearLayout.LayoutParams lp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(6);
        error.setLayoutParams(lp);
        return error;
    }

    private View buildInputRow() {
        LinearLayout row = new LinearLayout(getContext());
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        emojiInput = buildInput("\u2014", LocketCaptionPresets.MAX_EMOJI_LENGTH);
        emojiInputBg = buildSubCardBackground();
        emojiInput.setBackground(emojiInputBg);
        emojiInput.setContentDescription(LocketStrings.t("locket.caption_emoji_optional_leave_blank_for_none"));
        emojiInput.setText("\u2728");
        emojiInput.setGravity(Gravity.CENTER);
        emojiInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        emojiInput.setImeOptions(EditorInfo.IME_ACTION_NEXT);
        emojiInput.setPaddingRelative(dp(6), dp(10), dp(6), dp(10));
        LinearLayout.LayoutParams emojiLp = new LinearLayout.LayoutParams(dp(54), ViewGroup.LayoutParams.WRAP_CONTENT);
        emojiLp.setMarginEnd(dp(8));
        emojiInput.setLayoutParams(emojiLp);
        row.addView(emojiInput);

        captionBoxView = new LinearLayout(getContext());
        captionBoxView.setOrientation(LinearLayout.HORIZONTAL);
        captionBoxView.setGravity(Gravity.CENTER_VERTICAL);
        captionBoxView.setMinimumHeight(dp(LocketUiKit.TOUCH_TARGET_DP));
        captionBoxBg = buildSubCardBackground();
        captionBoxView.setBackground(captionBoxBg);
        captionBoxView.setPaddingRelative(dp(12), 0, dp(10), 0);
        captionBoxView.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        textInput = buildInput(LocketStrings.t("locket.card_caption_e_g_coffee_date"), LocketCaptionPresets.MAX_TEXT_LENGTH);
        textInput.setContentDescription(LocketStrings.t("locket.caption_text"));
        textInput.setBackground(null);
        textInput.setImeOptions(EditorInfo.IME_ACTION_DONE);
        textInput.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        textInput.setPaddingRelative(0, dp(11), dp(6), dp(11));
        textInput.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        textInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE
                    || (event != null
                            && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                            && event.getAction() == KeyEvent.ACTION_UP)) {
                library.saveOrAddCurrentCard();
                return true;
            }
            return false;
        });
        captionBoxView.addView(textInput);

        charCountView = new TextView(getContext());
        charCountView.setText("0/" + LocketCaptionPresets.MAX_TEXT_LENGTH);
        charCountView.setTextColor(COLOR_WHITE_50);
        charCountView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        charCountView.setTypeface(fontMedium);
        captionBoxView.addView(charCountView);

        row.addView(captionBoxView);

        TextWatcher previewWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                updateCharCounter();
                updateLiveDelimiterValidation();
                updatePreview();
            }
        };
        emojiInput.addTextChangedListener(previewWatcher);
        textInput.addTextChangedListener(previewWatcher);

        return row;
    }

    private View buildEmojiQuickStrip() {
        HorizontalScrollView scroll = new HorizontalScrollView(getContext());
        scroll.setHorizontalScrollBarEnabled(false);
        LinearLayout.LayoutParams scrollLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        scrollLp.topMargin = dp(10);
        scroll.setLayoutParams(scrollLp);

        LinearLayout emojiRow = new LinearLayout(getContext());
        emojiRow.setOrientation(LinearLayout.HORIZONTAL);
        emojiRow.setLayoutParams(
                new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        int touchPx = dp(LocketUiKit.TOUCH_TARGET_DP);
        noEmojiChip = new TextView(getContext());
        noEmojiChip.setText(LocketStrings.t("locket.none"));
        noEmojiChip.setContentDescription(LocketStrings.t("locket.no_emoji_text_only"));
        noEmojiChip.setGravity(Gravity.CENTER);
        noEmojiChip.setMinimumWidth(dp(54));
        noEmojiChip.setMinimumHeight(touchPx);
        noEmojiChip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        noEmojiChip.setTypeface(fontBold);
        noEmojiChip.setPaddingRelative(dp(12), dp(8), dp(12), dp(8));
        noEmojiChip.setClickable(true);
        LocketUiKit.setButtonRole(noEmojiChip);
        LinearLayout.LayoutParams noneLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        noneLp.setMarginEnd(dp(6));
        noEmojiChip.setLayoutParams(noneLp);
        noEmojiChip.setOnClickListener(v -> emojiInput.setText(""));
        emojiRow.addView(noEmojiChip);

        for (int i = 0; i < QUICK_EMOJIS.length; i++) {
            final String em = QUICK_EMOJIS[i];
            TextView chip = new TextView(getContext());
            chip.setText(em);
            chip.setContentDescription(LocketStrings.t("locket.use_emoji_s", em));
            chip.setGravity(Gravity.CENTER);
            chip.setMinimumWidth(touchPx);
            chip.setMinimumHeight(touchPx);
            chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
            chip.setPaddingRelative(dp(10), dp(8), dp(10), dp(8));
            chip.setBackground(LocketUiKit.rippleBackground(buildChipBackground(), dp(10), LocketUiKit.COLOR_RIPPLE));
            chip.setClickable(true);
            LocketUiKit.setButtonRole(chip);
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            if (i < QUICK_EMOJIS.length - 1) {
                clp.setMarginEnd(dp(6));
            }
            chip.setLayoutParams(clp);
            chip.setOnClickListener(v -> {
                emojiInput.setText(em);
                emojiInput.setSelection(em.length());
            });
            emojiRow.addView(chip);
        }
        scroll.addView(emojiRow);
        return scroll;
    }

    private View buildCtaRow() {
        LinearLayout row = new LinearLayout(getContext());
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams rowLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rowLp.topMargin = dp(14);
        row.setLayoutParams(rowLp);

        int ctaRadius = dp(14);
        cancelEditBtn = new TextView(getContext());
        cancelEditBtn.setText(LocketStrings.t("locket.cancel"));
        cancelEditBtn.setMinimumHeight(dp(LocketUiKit.TOUCH_TARGET_DP));
        cancelEditBtn.setTextColor(COLOR_WHITE_60);
        cancelEditBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        cancelEditBtn.setTypeface(fontBold);
        cancelEditBtn.setGravity(Gravity.CENTER);
        cancelEditBtn.setPaddingRelative(dp(16), dp(12), dp(16), dp(12));
        GradientDrawable cancelBg = LocketUiKit.roundedRect(COLOR_SUBCARD_BG, ctaRadius, dp(1), COLOR_WHITE_08);
        cancelEditBtn.setBackground(LocketUiKit.rippleBackground(cancelBg, ctaRadius, LocketUiKit.COLOR_RIPPLE));
        cancelEditBtn.setClickable(true);
        LocketUiKit.setButtonRole(cancelEditBtn);
        LinearLayout.LayoutParams cancelLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cancelLp.setMarginEnd(dp(8));
        cancelEditBtn.setLayoutParams(cancelLp);
        cancelEditBtn.setVisibility(View.GONE);
        cancelEditBtn.setOnClickListener(v -> library.cancelEditMode());
        row.addView(cancelEditBtn);

        primaryCtaBtn = new TextView(getContext());
        primaryCtaBtn.setText(LocketStrings.t("locket.add_card"));
        primaryCtaBtn.setMinimumHeight(dp(LocketUiKit.TOUCH_TARGET_DP));
        primaryCtaBtn.setTextColor(COLOR_ON_GOLD);
        primaryCtaBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        primaryCtaBtn.setTypeface(fontBold);
        primaryCtaBtn.setGravity(Gravity.CENTER);
        primaryCtaBtn.setPaddingRelative(dp(16), dp(12), dp(16), dp(12));
        GradientDrawable addBg =
                new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, new int[] {COLOR_GOLD_LIGHT, COLOR_GOLD});
        addBg.setCornerRadius(ctaRadius);
        primaryCtaBtn.setBackground(LocketUiKit.rippleBackground(addBg, ctaRadius, LocketUiKit.COLOR_RIPPLE));
        primaryCtaBtn.setClickable(true);
        LocketUiKit.setButtonRole(primaryCtaBtn);
        primaryCtaBtn.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        primaryCtaBtn.setOnClickListener(v -> library.saveOrAddCurrentCard());
        row.addView(primaryCtaBtn);

        return row;
    }

    private EditText buildInput(String hint, int maxLength) {
        EditText et = new EditText(getContext());
        et.setHint(LocketStrings.t(hint));
        et.setMinimumHeight(dp(LocketUiKit.TOUCH_TARGET_DP));
        et.setHintTextColor(COLOR_WHITE_50);
        et.setTextColor(COLOR_WHITE);
        et.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        et.setTypeface(fontMedium);
        et.setSingleLine(true);
        et.setFilters(new InputFilter[] {new InputFilter.LengthFilter(maxLength)});
        et.setPaddingRelative(dp(12), dp(10), dp(12), dp(10));
        et.setBackground(buildSubCardBackground());
        return et;
    }

    void onColorPickedFromPicker(int color) {
        onColorPicked(color);
    }

    void refreshPresetChipsPackage() {
        refreshPresetChips();
    }

    private void onColorPicked(int color) {
        int opaque = 0xFF000000 | (color & 0x00FFFFFF);
        int previousPreset = selectedPresetIndex;
        if (activeTarget == TARGET_TOP) {
            topColor = opaque;
            selectedPresetIndex = -1;
        } else if (activeTarget == TARGET_MID) {
            midColor = opaque;
            selectedPresetIndex = -1;
        } else if (activeTarget == TARGET_BOTTOM) {
            bottomColor = opaque;
            selectedPresetIndex = -1;
        } else if (activeTarget == TARGET_TEXT) {
            customTextColor = opaque;
            textMode = TEXT_MODE_CUSTOM;
        }
        gradientControls.refreshStopChips();
        gradientControls.refreshTextModeChips();
        if (selectedPresetIndex != previousPreset
                && presetsPanel != null
                && presetsPanel.getVisibility() == View.VISIBLE) {
            refreshPresetChips();
        }
        updatePreview();
    }

    private void refreshPresetChips() {
        int radius = dp(14);
        for (int i = 0; i < presetChipViews.size(); i++) {
            LocketCustomCaptionsGradientControls.GradientPreset p = LocketCustomCaptionsGradientControls.PRESETS[i];
            int[] cols = p.midHex.isEmpty()
                    ? new int[] {
                        LocketCaptionPresets.parseCssColorInt(p.fromHex, 0xFF232526),
                        LocketCaptionPresets.parseCssColorInt(p.toHex, 0xFF414345)
                    }
                    : new int[] {
                        LocketCaptionPresets.parseCssColorInt(p.fromHex, 0xFF232526),
                        LocketCaptionPresets.parseCssColorInt(p.midHex, 0xFF7B2FF7),
                        LocketCaptionPresets.parseCssColorInt(p.toHex, 0xFF414345)
                    };
            boolean isSelected = (i == selectedPresetIndex);
            GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, cols);
            bg.setCornerRadius(radius);
            if (isSelected) {
                bg.setStroke(dp(2), COLOR_WHITE);
            } else {
                bg.setStroke(dp(1), 0x1AFFFFFF);
            }
            TextView chip = presetChipViews.get(i);
            chip.setBackground(LocketUiKit.rippleBackground(bg, radius, LocketUiKit.COLOR_RIPPLE));
            LocketUiKit.setSelectedState(chip, isSelected);
        }
    }

    private void refreshWarningBarVisibility() {
        if (disabledWarningBar == null) {
            return;
        }
        boolean enabled = LocketSettings.CUSTOM_CAPTIONS_STUDIO.get();
        disabledWarningBar.setVisibility(enabled ? View.GONE : View.VISIBLE);
    }

    private void updateCharCounter() {
        if (charCountView == null || textInput == null) {
            return;
        }
        int len = textInput.getText() == null ? 0 : textInput.getText().length();
        charCountView.setText(len + "/" + LocketCaptionPresets.MAX_TEXT_LENGTH);
        charCountView.setTextColor(len >= LocketCaptionPresets.MAX_TEXT_LENGTH - 6 ? COLOR_GOLD : COLOR_WHITE_50);
    }

    void updateHeaderCounts() {
        if (countBadgePill != null) {
            countBadgePill.setText(cards.size() + " / " + MAX_CUSTOM_CARDS);
        }
        if (savedSectionHeader != null) {
            savedSectionHeader.setText(buildSavedHeaderText());
        }
        if (clearAllBtn != null) {
            clearAllBtn.setVisibility(cards.isEmpty() ? View.GONE : View.VISIBLE);
        }
        updateCtaEnabledState();
    }

    private String buildSavedHeaderText() {
        return LocketStrings.t("locket.saved_cards_d_d", cards.size(), MAX_CUSTOM_CARDS);
    }

    void updateEditingChrome() {
        boolean isEditing = editingIndex >= 0 && editingIndex < cards.size();
        if (editingBannerPill != null) {
            editingBannerPill.setVisibility(isEditing ? View.VISIBLE : View.GONE);
        }
        if (editingBannerLabel != null && isEditing) {
            editingBannerLabel.setText(LocketStrings.t("locket.editing_d_cancel", editingIndex + 1));
        }
        if (cancelEditBtn != null) {
            cancelEditBtn.setVisibility(isEditing ? View.VISIBLE : View.GONE);
        }
        if (primaryCtaBtn != null) {
            primaryCtaBtn.setText(isEditing
                    ? LocketStrings.t("locket.save_changes")
                    : LocketStrings.t("locket.add_card"));
        }
        updateCtaEnabledState();
    }

    private void updateCtaEnabledState() {
        if (primaryCtaBtn == null) {
            return;
        }
        boolean atLimit = editingIndex < 0 && cards.size() >= MAX_CUSTOM_CARDS;
        primaryCtaBtn.setAlpha(atLimit ? 0.45f : 1.0f);
    }

    String resolveActiveTextColorHex() {
        String fromHex = LocketHsvColorPickerView.formatHexRgb(topColor);
        String midHex = hasMidStop ? LocketHsvColorPickerView.formatHexRgb(midColor) : "";
        String toHex = LocketHsvColorPickerView.formatHexRgb(bottomColor);
        if (textMode == TEXT_MODE_WHITE) {
            return LocketCaptionPresets.DEFAULT_TEXT_COLOR;
        }
        if (textMode == TEXT_MODE_DARK) {
            return LocketCaptionPresets.AUTO_DARK_TEXT_COLOR;
        }
        if (textMode == TEXT_MODE_CUSTOM) {
            return LocketHsvColorPickerView.formatHexRgb(customTextColor) + "E6";
        }
        return LocketCaptionPresets.pickAutoTextColor(fromHex, midHex, toHex);
    }

    private int[] resolveActiveGradientColors() {
        return hasMidStop ? new int[] {topColor, midColor, bottomColor} : new int[] {topColor, bottomColor};
    }

    private void refreshNoEmojiChipState(boolean active) {
        if (noEmojiChip == null || Boolean.valueOf(active).equals(lastNoEmojiChipActive)) {
            return;
        }
        lastNoEmojiChipActive = active;
        int radius = dp(10);
        if (active) {
            GradientDrawable bg = LocketUiKit.roundedRect(COLOR_GOLD_TINT, radius, dp(1), COLOR_GOLD_STROKE);
            noEmojiChip.setBackground(LocketUiKit.rippleBackground(bg, radius, LocketUiKit.COLOR_RIPPLE));
            noEmojiChip.setTextColor(COLOR_GOLD_LIGHT);
        } else {
            noEmojiChip.setBackground(
                    LocketUiKit.rippleBackground(buildChipBackground(), radius, LocketUiKit.COLOR_RIPPLE));
            noEmojiChip.setTextColor(COLOR_WHITE_60);
        }
        LocketUiKit.setSelectedState(noEmojiChip, active);
    }

    static boolean containsForbiddenDelimiter(String raw) {
        if (raw == null || raw.isEmpty()) {
            return false;
        }
        return raw.indexOf('|') >= 0 || raw.indexOf(';') >= 0;
    }

    static String validateCaptionFields(String emojiRaw, String textRaw) {
        if (containsForbiddenDelimiter(emojiRaw) || containsForbiddenDelimiter(textRaw)) {
            return "Characters '|' and ';' are not allowed in captions.";
        }
        String trimmedText = textRaw == null ? "" : textRaw.trim();
        if (trimmedText.isEmpty()) {
            return "Please enter caption text.";
        }
        return null;
    }

    static int resolveInputBorderColor(boolean highlighted) {
        return highlighted ? COLOR_DANGER : COLOR_WHITE_08;
    }

    void showValidationError(String error, boolean highlightEmoji, boolean highlightText) {
        showValidationError(error, highlightEmoji, highlightText, false);
    }

    private void showValidationError(String error, boolean highlightEmoji,
            boolean highlightText, boolean isDelimiterError) {
        hasValidationError = true;
        validationErrorIsDelimiter = isDelimiterError;
        if (validationErrorView != null) {
            validationErrorView.setText(LocketStrings.t(error));
            validationErrorView.setVisibility(View.VISIBLE);
        }
        if (emojiInputBg != null && emojiErrorHighlighted != highlightEmoji) {
            emojiInputBg.setStroke(dp(1), resolveInputBorderColor(highlightEmoji));
            if (emojiInput != null) {
                emojiInput.invalidate();
            }
            emojiErrorHighlighted = highlightEmoji;
        }
        if (captionBoxBg != null && textErrorHighlighted != highlightText) {
            captionBoxBg.setStroke(dp(1), resolveInputBorderColor(highlightText));
            if (captionBoxView != null) {
                captionBoxView.invalidate();
            }
            textErrorHighlighted = highlightText;
        }
    }

    void clearValidationError() {
        if (!hasValidationError) {
            return;
        }
        hasValidationError = false;
        validationErrorIsDelimiter = false;
        if (validationErrorView != null) {
            validationErrorView.setText("");
            validationErrorView.setVisibility(View.GONE);
        }
        if (emojiInputBg != null && emojiErrorHighlighted) {
            emojiInputBg.setStroke(dp(1), COLOR_WHITE_08);
            if (emojiInput != null) {
                emojiInput.invalidate();
            }
            emojiErrorHighlighted = false;
        }
        if (captionBoxBg != null && textErrorHighlighted) {
            captionBoxBg.setStroke(dp(1), COLOR_WHITE_08);
            if (captionBoxView != null) {
                captionBoxView.invalidate();
            }
            textErrorHighlighted = false;
        }
    }

    private void updateLiveDelimiterValidation() {
        String rawEmoji = emojiInput != null && emojiInput.getText() != null ? emojiInput.getText().toString() : "";
        String rawText = textInput != null && textInput.getText() != null ? textInput.getText().toString() : "";
        boolean badEmoji = containsForbiddenDelimiter(rawEmoji);
        boolean badText = containsForbiddenDelimiter(rawText);
        if (badEmoji || badText) {
            showValidationError("locket.characters_and_are_not_allowed_in_captions", badEmoji, badText, true);
        } else if (validationErrorIsDelimiter) {
            clearValidationError();
        } else if (hasValidationError && !rawText.trim().isEmpty()) {
            clearValidationError();
        }
    }

    static String formatCardPillText(String emoji, String text) {
        return (emoji == null || emoji.isEmpty()) ? text : (emoji + "  " + text);
    }

    void updatePreview() {
        String rawEmoji = emojiInput.getText() == null ? "" : emojiInput.getText().toString();
        String emoji = rawEmoji.trim();
        refreshNoEmojiChipState(emoji.isEmpty());
        String rawText = textInput.getText() == null ? "" : textInput.getText().toString();
        String text = rawText.trim();
        if (text.isEmpty()) {
            text = LocketStrings.t("locket.your_custom_caption");
        }
        int[] gradientColors = resolveActiveGradientColors();
        String textColorHex = resolveActiveTextColorHex();
        int textColorInt = LocketCaptionPresets.parseCssColorInt(textColorHex, COLOR_WHITE);

        previewPill.setText(formatCardPillText(emoji, text));
        previewPill.setTextColor(textColorInt);
        if (previewPillBg != null) {
            previewPillBg.setColors(gradientColors);
            previewPill.invalidate();
        }

        if (stageGlowView != null) {
            stageGlowView.setGlowColors(topColor, bottomColor);
        }
        if (stageStopBadge != null) {
            stageStopBadge.setText(hasMidStop
                ? LocketStrings.t("locket.3_stop_vertical")
                : LocketStrings.t("locket.2_stop_vertical"));
        }
    }
}
