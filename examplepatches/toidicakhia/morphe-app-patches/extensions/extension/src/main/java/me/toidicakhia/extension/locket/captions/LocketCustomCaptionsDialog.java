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
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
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
import android.widget.ImageView;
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
    private static final int MAX_CUSTOM_CARDS = LocketCaptionPresets.MAX_CUSTOM_CARDS;

    private static final int COLOR_SCRIM = LocketUiKit.COLOR_SCRIM;
    private static final int COLOR_SHEET_BG = LocketUiKit.COLOR_CARD;
    private static final int COLOR_CARD_BG = 0xFF262629;
    private static final int COLOR_SUBCARD_BG = LocketUiKit.COLOR_SURFACE;
    private static final int STAGE_BG_COLOR = 0xFF101114;
    private static final int SEGMENT_TRACK_BG = LocketUiKit.COLOR_SURFACE;
    private static final int COLOR_WHITE = LocketUiKit.COLOR_TEXT_PRIMARY;
    private static final int COLOR_WHITE_60 = LocketUiKit.COLOR_TEXT_SECONDARY;
    private static final int COLOR_WHITE_50 = LocketUiKit.COLOR_TEXT_TERTIARY;
    private static final int COLOR_WHITE_20 = LocketUiKit.COLOR_STROKE;
    private static final int COLOR_WHITE_12 = 0x1FFFFFFF;
    private static final int COLOR_WHITE_08 = 0x14FFFFFF;
    private static final int COLOR_GOLD = LocketUiKit.COLOR_ACCENT;
    private static final int COLOR_GOLD_LIGHT = 0xFFF4CE6A;
    private static final int COLOR_GOLD_TINT = LocketUiKit.COLOR_ACCENT_TINT;
    private static final int COLOR_GOLD_STROKE = LocketUiKit.COLOR_ACCENT_STROKE;
    private static final int COLOR_GOLD_BANNER = 0x2EE8B84B;
    private static final int COLOR_ON_GOLD = LocketUiKit.COLOR_ACCENT_TEXT;
    private static final int COLOR_DANGER = LocketUiKit.COLOR_DANGER;
    private static final int COLOR_DANGER_TINT = LocketUiKit.COLOR_DANGER_TINT;
    private static final int COLOR_DANGER_STROKE = LocketUiKit.COLOR_DANGER_STROKE;
    private static final int COLOR_LIVE_GREEN = 0xFF34C759;
    private static final int COLOR_LIVE_GREEN_TINT = 0x2634C759;
    private static final int COLOR_LIVE_GREEN_STROKE = 0x5534C759;

    private static final int TAB_PRESETS = 0;
    private static final int TAB_CUSTOM = 1;

    private static final int TARGET_TOP = 0;
    private static final int TARGET_MID = 1;
    private static final int TARGET_BOTTOM = 2;
    private static final int TARGET_TEXT = 3;

    private static final int TEXT_MODE_AUTO = 0;
    private static final int TEXT_MODE_WHITE = 1;
    private static final int TEXT_MODE_DARK = 2;
    private static final int TEXT_MODE_CUSTOM = 3;

    static final int SWIPE_ACTION_DISMISS_DIRECT = 0;
    static final int SWIPE_ACTION_RESTORE_AND_PROMPT = 1;

    private static final class GradientPreset {
        final String name;
        final String nameId;
        final String fromHex;
        final String midHex;
        final String toHex;

        GradientPreset(String name, String nameId, String fromHex, String midHex, String toHex) {
            this.name = name;
            this.nameId = nameId;
            this.fromHex = fromHex;
            this.midHex = midHex;
            this.toHex = toHex;
        }
    }

    private static final GradientPreset[] PRESETS = {
        new GradientPreset("Sunset", "locket.sunset", "#FF512F", "", "#F09819"),
        new GradientPreset("Aurora", "locket.aurora", "#00C6FF", "#7B2FF7", "#F107A3"),
        new GradientPreset("Sakura", "locket.sakura", "#EC008C", "", "#FC6767"),
        new GradientPreset("Cyber", "locket.cyber", "#6A11CB", "", "#2575FC"),
        new GradientPreset("Royal Gold", "locket.royal_gold", "#B8860B", "", "#FFB800"),
        new GradientPreset("Ocean", "locket.ocean", "#134E5E", "", "#71B280"),
        new GradientPreset("Cotton Candy", "locket.cotton_candy", "#FF9A9E", "#FAD0C4", "#A1C4FD"),
        new GradientPreset("Neon Lime", "locket.neon_lime", "#A8FF78", "", "#78FFD6"),
        new GradientPreset("Midnight", "locket.midnight", "#0B0F1A", "", "#243B55"),
        new GradientPreset("Espresso", "locket.espresso", "#3E2723", "", "#795548"),
        new GradientPreset("Peach Fuzz", "locket.peach_fuzz", "#FFECD2", "", "#FCB69F"),
        new GradientPreset("Flame", "locket.flame", "#CB2D3E", "", "#EF473A"),
    };

    private static final String[] QUICK_EMOJIS = {
        "\u2728", "\uD83D\uDD25", "\u2764\uFE0F", "\u2615",
        "\uD83E\uDDCB", "\uD83C\uDF19", "\uD83C\uDFA7", "\uD83E\uDEF6",
        "\uD83D\uDCF8", "\uD83D\uDC85", "\uD83C\uDF5C", "\uD83C\uDFAE",
        "\uD83C\uDF38", "\u26A1", "\uD83E\uDD42", "\uD83E\uDDF8",
    };

    private static WeakReference<LocketCustomCaptionsDialog> activeDialogRef = new WeakReference<>(null);

    private final Activity hostActivity;
    private final Runnable onChanged;
    private final float density;
    private final Typeface fontBold;
    private final Typeface fontMedium;
    private final List<LocketCaptionPresets.CustomCard> cards;
    private final Random random = new Random();

    // Window / sheet refs
    private View backdropView;
    private View sheetContainer;
    private ScrollView mainScrollView;
    private boolean dismissingAnimated;

    // Header & status views
    private TextView liveBadgePill;
    private TextView countBadgePill;
    private View disabledWarningBar;
    private TextView footerNoticeView;

    // Hero live preview stage views
    private AmbientGlowView stageGlowView;
    private TextView previewPill;
    private GradientDrawable previewPillBg;
    private View editingBannerPill;
    private TextView editingBannerLabel;
    private TextView stageStopBadge;

    // Input views
    private EditText emojiInput;
    private GradientDrawable emojiInputBg;
    private LinearLayout captionBoxView;
    private GradientDrawable captionBoxBg;
    private TextView noEmojiChip;
    private Boolean lastNoEmojiChipActive;
    private EditText textInput;
    private TextView charCountView;
    private TextView validationErrorView;
    private boolean hasValidationError;
    private boolean validationErrorIsDelimiter;
    private boolean emojiErrorHighlighted;
    private boolean textErrorHighlighted;

    // Segmented studio tabs
    private TextView presetsTabBtn;
    private TextView customTabBtn;
    private View presetsPanel;
    private View customPanel;
    private final List<TextView> presetChipViews = new ArrayList<>();

    // Custom gradient controls
    private StopChipViews topStopChip;
    private StopChipViews midStopChip;
    private StopChipViews bottomStopChip;
    private TextView toggleMidBtn;
    private LocketHsvColorPickerView colorPicker;
    private TextView textModeAutoBtn;
    private GradientDrawable textModeAutoBg;
    private TextView textModeWhiteBtn;
    private GradientDrawable textModeWhiteBg;
    private TextView textModeDarkBtn;
    private GradientDrawable textModeDarkBg;
    private LinearLayout textModeCustomBtn;
    private GradientDrawable textModeCustomBg;
    private View textModeCustomDot;
    private GradientDrawable textModeCustomDotBg;
    private TextView textModeCustomLabel;
    private boolean textModeChipsInitialized;
    private int lastStyledTextMode = -1;
    private boolean lastStyledEditingTextColor;
    private int lastStyledCustomTextColor;

    // CTA & saved library
    private TextView cancelEditBtn;
    private TextView primaryCtaBtn;
    private TextView savedSectionHeader;
    private LinearLayout listContainer;
    private TextView clearAllBtn;

    // Mutable studio state
    private int activeTab = TAB_PRESETS;
    private int selectedPresetIndex = 0;
    private int activeTarget = TARGET_TOP;
    private boolean hasMidStop;
    private int topColor = 0xFFFF512F;
    private int midColor = 0xFF7B2FF7;
    private int bottomColor = 0xFFF09819;
    private int textMode = TEXT_MODE_AUTO;
    private int customTextColor = 0xFFFFFFFF;
    private int editingIndex = -1;

    private static final class StopChipViews {
        final LinearLayout root;
        final GradientDrawable bgDrawable;
        final View colorDot;
        final GradientDrawable dotDrawable;
        final TextView titleView;
        final TextView hexView;
        boolean initialized;
        boolean lastActive;
        int lastColor;

        StopChipViews(LinearLayout root, GradientDrawable bgDrawable, View colorDot, GradientDrawable dotDrawable,
                TextView titleView, TextView hexView) {
            this.root = root;
            this.bgDrawable = bgDrawable;
            this.colorDot = colorDot;
            this.dotDrawable = dotDrawable;
            this.titleView = titleView;
            this.hexView = hexView;
        }
    }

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

    private int dp(float value) {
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
        composer.addView(buildSegmentedTabs());

        presetsPanel = buildPresetsPanel();
        composer.addView(presetsPanel);

        customPanel = buildCustomGradientPanel();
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

        clearAllBtn = buildClearAllButton();
        content.addView(clearAllBtn);

        View patchPresetsSection = buildPatchPresetsSection();
        if (patchPresetsSection != null) {
            content.addView(patchPresetsSection);
        }

        scroll.addView(content);
        sheet.addView(scroll);

        // Pinned honest restart notice at bottom of sheet
        sheet.addView(buildFooterNotice());

        backdrop.addView(sheet);

        // Initialize state
        applyPresetSelection(0, false);
        refreshWarningBarVisibility();
        switchTab(TAB_PRESETS);
        updateEditingChrome();
        updateHeaderCounts();
        updatePreview();
        rebuildCardsList();

        return backdrop;
    }

    private GradientDrawable buildSheetBackground() {
        return LocketBottomSheetChrome.buildSheetBackground(density, COLOR_SHEET_BG, COLOR_WHITE_12);
    }

    private LinearLayout buildCard() {
        return LocketBottomSheetChrome.buildCard(getContext(), density, COLOR_CARD_BG, COLOR_WHITE_08);
    }

    private GradientDrawable buildSubCardBackground() {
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

    private void updateLiveSyncIndicators(boolean liveAvailable) {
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

    private TextView buildSectionHeader(String text) {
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

    private TextView buildClearAllButton() {
        TextView btn = new TextView(getContext());
        btn.setText(LocketStrings.t("locket.clear_all_cards"));
        btn.setMinimumHeight(dp(LocketUiKit.TOUCH_TARGET_DP));
        btn.setTextColor(COLOR_DANGER);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        btn.setTypeface(fontBold);
        btn.setGravity(Gravity.CENTER);
        btn.setPaddingRelative(dp(16), dp(12), dp(16), dp(12));
        int radius = dp(14);
        GradientDrawable bg = LocketUiKit.roundedRect(COLOR_DANGER_TINT, radius, dp(1), COLOR_DANGER_STROKE);
        btn.setBackground(LocketUiKit.rippleBackground(bg, radius, LocketUiKit.COLOR_RIPPLE));
        btn.setClickable(true);
        LocketUiKit.setButtonRole(btn);
        LinearLayout.LayoutParams lp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(10);
        btn.setLayoutParams(lp);
        btn.setOnClickListener(v -> confirmClearAll());
        return btn;
    }

    private void confirmClearAll() {
        if (cards.isEmpty() || !LocketUiKit.isActivityAlive(hostActivity)) {
            return;
        }
        LocketUiKit.showConfirmDialog(
                hostActivity,
                LocketStrings.t("locket.clear_all_custom_captions"),
                LocketStrings.t("locket.remove_all_d_saved_custom_caption_cards", cards.size()),
                LocketStrings.t("locket.clear_all"),
                true,
                () -> {
                    cards.clear();
                    editingIndex = -1;
                    textInput.setText("");
                    clearValidationError();
                    updateEditingChrome();
                    updateHeaderCounts();
                    persistChanges(false);
                    rebuildCardsList();
                    updatePreview();
                });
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

        stageGlowView = new AmbientGlowView(getContext());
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
        editPill.setOnClickListener(v -> cancelEditMode());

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
                saveOrAddCurrentCard();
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

    private View buildSegmentedTabs() {
        LinearLayout track = new LinearLayout(getContext());
        track.setOrientation(LinearLayout.HORIZONTAL);
        track.setPaddingRelative(dp(3), dp(3), dp(3), dp(3));
        GradientDrawable trackBg = new GradientDrawable();
        trackBg.setColor(SEGMENT_TRACK_BG);
        trackBg.setCornerRadius(dp(13));
        trackBg.setStroke(dp(1), COLOR_WHITE_08);
        track.setBackground(trackBg);

        LinearLayout.LayoutParams trackLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        trackLp.topMargin = dp(12);
        track.setLayoutParams(trackLp);

        presetsTabBtn = buildSegmentTabButton(LocketStrings.t("locket.presets_2"), () -> switchTab(TAB_PRESETS));
        LinearLayout.LayoutParams leftLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        leftLp.setMarginEnd(dp(2));
        presetsTabBtn.setLayoutParams(leftLp);
        track.addView(presetsTabBtn);

        customTabBtn = buildSegmentTabButton(LocketStrings.t("locket.custom"), () -> switchTab(TAB_CUSTOM));
        LinearLayout.LayoutParams rightLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        rightLp.setMarginStart(dp(2));
        customTabBtn.setLayoutParams(rightLp);
        track.addView(customTabBtn);

        return track;
    }

    private TextView buildSegmentTabButton(String label, Runnable action) {
        TextView btn = new TextView(getContext());
        btn.setText(LocketStrings.t(label));
        btn.setMinimumHeight(dp(LocketUiKit.TOUCH_TARGET_DP));
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        btn.setTypeface(fontBold);
        btn.setGravity(Gravity.CENTER);
        btn.setPaddingRelative(dp(10), dp(10), dp(10), dp(10));
        btn.setClickable(true);
        btn.setFocusable(true);
        btn.setOnClickListener(v -> action.run());
        return btn;
    }

    private View buildPresetsPanel() {
        LinearLayout panel = new LinearLayout(getContext());
        panel.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams panelLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        panelLp.topMargin = dp(12);
        panel.setLayoutParams(panelLp);

        presetChipViews.clear();
        int cols = 3;
        int rows = (PRESETS.length + cols - 1) / cols;
        for (int r = 0; r < rows; r++) {
            LinearLayout rowLayout = new LinearLayout(getContext());
            rowLayout.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            if (r > 0) {
                rowLp.topMargin = dp(8);
            }
            rowLayout.setLayoutParams(rowLp);

            for (int c = 0; c < cols; c++) {
                int idx = r * cols + c;
                if (idx >= PRESETS.length) {
                    View spacer = new View(getContext());
                    spacer.setLayoutParams(new LinearLayout.LayoutParams(0, 1, 1f));
                    rowLayout.addView(spacer);
                    continue;
                }
                final int presetIndex = idx;
                GradientPreset p = PRESETS[idx];
                TextView chip = new TextView(getContext());
                chip.setText(LocketStrings.t(p.nameId));
                chip.setContentDescription(LocketStrings.t("locket.gradient_preset_s", LocketStrings.t(p.nameId)));
                chip.setMinimumHeight(dp(LocketUiKit.TOUCH_TARGET_DP));
                chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
                chip.setTypeface(fontBold);
                chip.setGravity(Gravity.CENTER);
                chip.setSingleLine(true);
                chip.setEllipsize(TextUtils.TruncateAt.END);
                chip.setPaddingRelative(dp(8), dp(10), dp(8), dp(10));
                chip.setClickable(true);
                chip.setFocusable(true);
                String autoTxt = LocketCaptionPresets.pickAutoTextColor(p.fromHex, p.midHex, p.toHex);
                chip.setTextColor(LocketCaptionPresets.parseCssColorInt(autoTxt, COLOR_WHITE));

                LinearLayout.LayoutParams clp =
                        new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                if (c < cols - 1) {
                    clp.setMarginEnd(dp(8));
                }
                chip.setLayoutParams(clp);
                chip.setOnClickListener(v -> applyPresetSelection(presetIndex, false));
                presetChipViews.add(chip);
                rowLayout.addView(chip);
            }
            panel.addView(rowLayout);
        }

        // Bottom bar: Randomize + Customize
        LinearLayout actionsRow = new LinearLayout(getContext());
        actionsRow.setOrientation(LinearLayout.HORIZONTAL);
        actionsRow.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams actionsLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        actionsLp.topMargin = dp(10);
        actionsRow.setLayoutParams(actionsLp);

        TextView randomizeBtn = buildToolbarButton(LocketStrings.t("locket.randomize"), this::shuffleHarmoniousGradient);
        LinearLayout.LayoutParams randLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        randLp.setMarginEnd(dp(8));
        randomizeBtn.setLayoutParams(randLp);
        actionsRow.addView(randomizeBtn);

        LinearLayout customizeBtn = new LinearLayout(getContext());
        customizeBtn.setOrientation(LinearLayout.HORIZONTAL);
        customizeBtn.setGravity(Gravity.CENTER);
        customizeBtn.setMinimumHeight(dp(LocketUiKit.TOUCH_TARGET_DP));
        customizeBtn.setPaddingRelative(dp(14), dp(10), dp(10), dp(10));
        int cRadius = dp(10);
        GradientDrawable cBg = LocketUiKit.roundedRect(COLOR_GOLD_TINT, cRadius, dp(1), COLOR_GOLD_STROKE);
        customizeBtn.setBackground(LocketUiKit.rippleBackground(cBg, cRadius, LocketUiKit.COLOR_RIPPLE));
        customizeBtn.setClickable(true);
        customizeBtn.setContentDescription(LocketStrings.t("locket.customize_gradient_colors"));
        LocketUiKit.setButtonRole(customizeBtn);

        TextView customizeLabel = new TextView(getContext());
        customizeLabel.setText(LocketStrings.t("locket.customize"));
        customizeLabel.setTextColor(COLOR_GOLD_LIGHT);
        customizeLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        customizeLabel.setTypeface(fontBold);
        customizeLabel.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        customizeBtn.addView(customizeLabel);

        ImageView customizeChevron = new ImageView(getContext());
        customizeChevron.setImageDrawable(LocketUiKit.chevronEndDrawable(getContext(), COLOR_GOLD_LIGHT));
        customizeChevron.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        customizeChevron.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout.LayoutParams chevLp = new LinearLayout.LayoutParams(dp(18), dp(18));
        chevLp.setMarginStart(dp(4));
        customizeBtn.addView(customizeChevron, chevLp);

        customizeBtn.setOnClickListener(v -> {
            if (activeTarget == TARGET_MID && !hasMidStop) {
                activeTarget = TARGET_TOP;
            }
            switchTab(TAB_CUSTOM);
        });
        actionsRow.addView(customizeBtn);
        panel.addView(actionsRow);

        return panel;
    }

    private View buildCustomGradientPanel() {
        LinearLayout panel = new LinearLayout(getContext());
        panel.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams panelLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        panelLp.topMargin = dp(12);
        panel.setLayoutParams(panelLp);

        // 1. Stop Selector Row (Top | optional Mid | Bottom)
        LinearLayout stopsRow = new LinearLayout(getContext());
        stopsRow.setOrientation(LinearLayout.HORIZONTAL);
        stopsRow.setGravity(Gravity.CENTER_VERTICAL);
        stopsRow.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        topStopChip = buildStopChip(LocketStrings.t("locket.top"), () -> selectColorTarget(TARGET_TOP));
        LinearLayout.LayoutParams topLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        topLp.setMarginEnd(dp(6));
        topStopChip.root.setLayoutParams(topLp);
        stopsRow.addView(topStopChip.root);

        midStopChip = buildStopChip(LocketStrings.t("locket.mid"), () -> selectColorTarget(TARGET_MID));
        LinearLayout.LayoutParams midLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        midLp.setMarginEnd(dp(6));
        midStopChip.root.setLayoutParams(midLp);
        stopsRow.addView(midStopChip.root);

        bottomStopChip = buildStopChip(LocketStrings.t("locket.bottom"), () -> selectColorTarget(TARGET_BOTTOM));
        bottomStopChip.root.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        stopsRow.addView(bottomStopChip.root);

        panel.addView(stopsRow);

        // 2. Gradient Toolbar (+ 3rd stop / Remove mid, Flip, Randomize)
        LinearLayout toolbar = new LinearLayout(getContext());
        toolbar.setOrientation(LinearLayout.HORIZONTAL);
        toolbar.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams tbLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tbLp.topMargin = dp(8);
        toolbar.setLayoutParams(tbLp);

        toggleMidBtn = buildToolbarButton(LocketStrings.t("locket.3rd_stop"), this::toggleMidStop);
        LinearLayout.LayoutParams tmLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.2f);
        tmLp.setMarginEnd(dp(6));
        toggleMidBtn.setLayoutParams(tmLp);
        toolbar.addView(toggleMidBtn);

        TextView flipBtn = buildToolbarButton(LocketStrings.t("locket.flip"), this::flipGradientStops);
        flipBtn.setContentDescription(LocketStrings.t("locket.flip_top_and_bottom_gradient_stops"));
        LinearLayout.LayoutParams flipLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.9f);
        flipLp.setMarginEnd(dp(6));
        flipBtn.setLayoutParams(flipLp);
        toolbar.addView(flipBtn);

        TextView shuffleBtn = buildToolbarButton(LocketStrings.t("locket.randomize"), this::shuffleHarmoniousGradient);
        shuffleBtn.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.9f));
        toolbar.addView(shuffleBtn);

        panel.addView(toolbar);

        // 3. Embedded Accessible 2D HSV Color Picker + Hue bar + Hex input + 10 anchor dots
        colorPicker = new LocketHsvColorPickerView(getContext(), density, fontBold);
        LinearLayout.LayoutParams cpLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cpLp.topMargin = dp(10);
        colorPicker.setLayoutParams(cpLp);
        colorPicker.setOnColorChangedListener(this::onColorPicked);
        panel.addView(colorPicker);

        // 4. Text Color Strip (Auto | White | Dark | Custom)
        TextView textColTitle = new TextView(getContext());
        textColTitle.setText(LocketStrings.t("locket.text_color"));
        textColTitle.setTextColor(COLOR_WHITE_50);
        textColTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        textColTitle.setTypeface(fontBold);
        textColTitle.setLetterSpacing(0.08f);
        textColTitle.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        LocketUiKit.setHeadingRole(textColTitle);
        LinearLayout.LayoutParams tcTitleLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tcTitleLp.topMargin = dp(12);
        tcTitleLp.bottomMargin = dp(6);
        textColTitle.setLayoutParams(tcTitleLp);
        panel.addView(textColTitle);

        LinearLayout textModeRow = new LinearLayout(getContext());
        textModeRow.setOrientation(LinearLayout.HORIZONTAL);
        textModeRow.setGravity(Gravity.CENTER_VERTICAL);
        textModeRow.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        int modeChipRadius = dp(10);
        textModeAutoBg = LocketUiKit.roundedRect(COLOR_SUBCARD_BG, modeChipRadius, dp(1), COLOR_WHITE_08);
        textModeAutoBtn = buildTextModeChip(LocketStrings.t("locket.auto"), textModeAutoBg, () -> selectTextMode(TEXT_MODE_AUTO));
        LinearLayout.LayoutParams autoLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        autoLp.setMarginEnd(dp(6));
        textModeAutoBtn.setLayoutParams(autoLp);
        textModeRow.addView(textModeAutoBtn);

        textModeWhiteBg = LocketUiKit.roundedRect(COLOR_SUBCARD_BG, modeChipRadius, dp(1), COLOR_WHITE_08);
        textModeWhiteBtn = buildTextModeChip(LocketStrings.t("locket.white"), textModeWhiteBg, () -> selectTextMode(TEXT_MODE_WHITE));
        LinearLayout.LayoutParams whiteLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        whiteLp.setMarginEnd(dp(6));
        textModeWhiteBtn.setLayoutParams(whiteLp);
        textModeRow.addView(textModeWhiteBtn);

        textModeDarkBg = LocketUiKit.roundedRect(COLOR_SUBCARD_BG, modeChipRadius, dp(1), COLOR_WHITE_08);
        textModeDarkBtn = buildTextModeChip(LocketStrings.t("locket.dark"), textModeDarkBg, () -> selectTextMode(TEXT_MODE_DARK));
        LinearLayout.LayoutParams darkLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        darkLp.setMarginEnd(dp(6));
        textModeDarkBtn.setLayoutParams(darkLp);
        textModeRow.addView(textModeDarkBtn);

        textModeCustomBtn = new LinearLayout(getContext());
        textModeCustomBtn.setOrientation(LinearLayout.HORIZONTAL);
        textModeCustomBtn.setGravity(Gravity.CENTER);
        textModeCustomBtn.setMinimumHeight(dp(LocketUiKit.TOUCH_TARGET_DP));
        textModeCustomBtn.setPaddingRelative(dp(8), dp(8), dp(8), dp(8));
        textModeCustomBg = LocketUiKit.roundedRect(COLOR_SUBCARD_BG, modeChipRadius, dp(1), COLOR_WHITE_08);
        textModeCustomBtn.setBackground(
                LocketUiKit.rippleBackground(textModeCustomBg, modeChipRadius, LocketUiKit.COLOR_RIPPLE));
        textModeCustomBtn.setClickable(true);
        textModeCustomBtn.setFocusable(true);
        textModeCustomBtn.setContentDescription(LocketStrings.t("locket.custom_text_color"));
        textModeCustomBtn.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.15f));
        textModeCustomBtn.setOnClickListener(v -> selectTextMode(TEXT_MODE_CUSTOM));

        textModeCustomDot = new View(getContext());
        textModeCustomDot.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        textModeCustomDotBg = new GradientDrawable();
        textModeCustomDotBg.setShape(GradientDrawable.OVAL);
        textModeCustomDotBg.setColor(customTextColor);
        textModeCustomDotBg.setStroke(dp(1), COLOR_WHITE_20);
        textModeCustomDot.setBackground(textModeCustomDotBg);
        LinearLayout.LayoutParams cDotLp = new LinearLayout.LayoutParams(dp(10), dp(10));
        cDotLp.setMarginEnd(dp(5));
        textModeCustomDot.setLayoutParams(cDotLp);
        textModeCustomBtn.addView(textModeCustomDot);

        textModeCustomLabel = new TextView(getContext());
        textModeCustomLabel.setText(LocketStrings.t("locket.custom"));
        textModeCustomLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        textModeCustomLabel.setTypeface(fontBold);
        textModeCustomLabel.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        textModeCustomBtn.addView(textModeCustomLabel);
        textModeRow.addView(textModeCustomBtn);

        panel.addView(textModeRow);
        return panel;
    }

    private StopChipViews buildStopChip(String label, Runnable onClick) {
        int radius = dp(12);
        LinearLayout chip = new LinearLayout(getContext());
        chip.setOrientation(LinearLayout.HORIZONTAL);
        chip.setGravity(Gravity.CENTER_VERTICAL);
        chip.setMinimumHeight(dp(LocketUiKit.TOUCH_TARGET_DP));
        chip.setContentDescription(LocketStrings.t("locket.s_gradient_color_stop", label));
        chip.setPaddingRelative(dp(9), dp(8), dp(9), dp(8));
        GradientDrawable bgDrawable = LocketUiKit.roundedRect(COLOR_SUBCARD_BG, radius, dp(1), COLOR_WHITE_08);
        chip.setBackground(LocketUiKit.rippleBackground(bgDrawable, radius, LocketUiKit.COLOR_RIPPLE));
        chip.setClickable(true);
        chip.setFocusable(true);
        chip.setOnClickListener(v -> onClick.run());

        View dot = new View(getContext());
        dot.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        GradientDrawable dotDrawable = new GradientDrawable();
        dotDrawable.setShape(GradientDrawable.OVAL);
        dotDrawable.setStroke(dp(1), COLOR_WHITE_20);
        dot.setBackground(dotDrawable);
        LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(dp(16), dp(16));
        dotLp.setMarginEnd(dp(7));
        dot.setLayoutParams(dotLp);
        chip.addView(dot);

        LinearLayout textCol = new LinearLayout(getContext());
        textCol.setOrientation(LinearLayout.VERTICAL);
        textCol.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        textCol.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView titleView = new TextView(getContext());
        titleView.setText(LocketStrings.t(label));
        titleView.setTextColor(COLOR_WHITE_60);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        titleView.setTypeface(fontBold);
        titleView.setSingleLine(true);
        titleView.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        textCol.addView(titleView);

        TextView hexView = new TextView(getContext());
        hexView.setTextColor(COLOR_WHITE);
        hexView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        hexView.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        hexView.setSingleLine(true);
        hexView.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        textCol.addView(hexView);

        chip.addView(textCol);
        return new StopChipViews(chip, bgDrawable, dot, dotDrawable, titleView, hexView);
    }

    private TextView buildToolbarButton(String label, Runnable action) {
        TextView btn = new TextView(getContext());
        btn.setText(LocketStrings.t(label));
        btn.setMinimumHeight(dp(LocketUiKit.TOUCH_TARGET_DP));
        btn.setTextColor(COLOR_WHITE);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        btn.setTypeface(fontMedium);
        btn.setGravity(Gravity.CENTER);
        btn.setSingleLine(true);
        btn.setPaddingRelative(dp(10), dp(10), dp(10), dp(10));
        btn.setBackground(LocketUiKit.rippleBackground(buildSubCardBackground(), dp(12), LocketUiKit.COLOR_RIPPLE));
        btn.setClickable(true);
        LocketUiKit.setButtonRole(btn);
        btn.setOnClickListener(v -> action.run());
        return btn;
    }

    private TextView buildTextModeChip(String label, GradientDrawable persistentBg, Runnable action) {
        TextView chip = new TextView(getContext());
        chip.setText(LocketStrings.t(label));
        chip.setMinimumHeight(dp(LocketUiKit.TOUCH_TARGET_DP));
        chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        chip.setTypeface(fontBold);
        chip.setGravity(Gravity.CENTER);
        chip.setSingleLine(true);
        chip.setPaddingRelative(dp(8), dp(10), dp(8), dp(10));
        chip.setBackground(LocketUiKit.rippleBackground(persistentBg, dp(10), LocketUiKit.COLOR_RIPPLE));
        chip.setClickable(true);
        chip.setFocusable(true);
        chip.setOnClickListener(v -> action.run());
        return chip;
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
        cancelEditBtn.setOnClickListener(v -> cancelEditMode());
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
        primaryCtaBtn.setOnClickListener(v -> saveOrAddCurrentCard());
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

    private void switchTab(int tab) {
        activeTab = tab;
        boolean presetsActive = (tab == TAB_PRESETS);

        styleSegmentButton(presetsTabBtn, presetsActive);
        styleSegmentButton(customTabBtn, !presetsActive);

        presetsPanel.setVisibility(presetsActive ? View.VISIBLE : View.GONE);
        customPanel.setVisibility(presetsActive ? View.GONE : View.VISIBLE);

        if (!presetsActive) {
            refreshCustomControls();
        } else {
            refreshPresetChips();
        }
    }

    private void styleSegmentButton(TextView btn, boolean active) {
        int radius = dp(10);
        if (active) {
            GradientDrawable bg = LocketUiKit.roundedRect(COLOR_CARD_BG, radius, dp(1), COLOR_GOLD_STROKE);
            btn.setBackground(LocketUiKit.rippleBackground(bg, radius, LocketUiKit.COLOR_RIPPLE));
            btn.setTextColor(COLOR_GOLD_LIGHT);
        } else {
            btn.setBackground(LocketUiKit.rippleBackground(null, radius, LocketUiKit.COLOR_RIPPLE));
            btn.setTextColor(COLOR_WHITE_60);
        }
        LocketUiKit.setSelectedState(btn, active);
    }

    private void applyPresetSelection(int index, boolean switchToCustom) {
        if (index < 0 || index >= PRESETS.length) {
            return;
        }
        selectedPresetIndex = index;
        GradientPreset p = PRESETS[index];
        topColor = LocketCaptionPresets.parseCssColorInt(p.fromHex, 0xFFFF512F);
        bottomColor = LocketCaptionPresets.parseCssColorInt(p.toHex, 0xFFF09819);
        hasMidStop = !p.midHex.isEmpty();
        if (hasMidStop) {
            midColor = LocketCaptionPresets.parseCssColorInt(p.midHex, interpolateColor(topColor, bottomColor));
        }
        if (!hasMidStop && activeTarget == TARGET_MID) {
            activeTarget = TARGET_TOP;
        }
        refreshPresetChips();
        refreshCustomControls();
        updatePreview();
        if (switchToCustom) {
            switchTab(TAB_CUSTOM);
        }
    }

    private void selectColorTarget(int target) {
        if (target == TARGET_MID && !hasMidStop) {
            return;
        }
        activeTarget = target;
        refreshCustomControls();
    }

    private void toggleMidStop() {
        if (hasMidStop) {
            hasMidStop = false;
            if (activeTarget == TARGET_MID) {
                activeTarget = TARGET_TOP;
            }
        } else {
            hasMidStop = true;
            midColor = interpolateColor(topColor, bottomColor);
            activeTarget = TARGET_MID;
        }
        selectedPresetIndex = -1;
        refreshPresetChips();
        refreshCustomControls();
        updatePreview();
    }

    private void flipGradientStops() {
        int tmp = topColor;
        topColor = bottomColor;
        bottomColor = tmp;
        selectedPresetIndex = -1;
        refreshPresetChips();
        refreshCustomControls();
        updatePreview();
    }

    private void shuffleHarmoniousGradient() {
        float baseHue = random.nextFloat() * 360f;
        float spread = 38f + random.nextFloat() * 44f;
        float dir = random.nextBoolean() ? 1f : -1f;
        float satA = 0.62f + random.nextFloat() * 0.30f;
        float valA = 0.72f + random.nextFloat() * 0.26f;
        float satB = 0.60f + random.nextFloat() * 0.32f;
        float valB = 0.66f + random.nextFloat() * 0.30f;

        topColor = Color.HSVToColor(0xFF, new float[] {baseHue, satA, valA});
        if (hasMidStop) {
            float midHue = wrapHue(baseHue + dir * spread);
            float botHue = wrapHue(baseHue + dir * spread * 2f);
            midColor = Color.HSVToColor(0xFF, new float[] {midHue, (satA + satB) * 0.5f, 0.85f});
            bottomColor = Color.HSVToColor(0xFF, new float[] {botHue, satB, valB});
        } else {
            float botHue = wrapHue(baseHue + dir * spread);
            bottomColor = Color.HSVToColor(0xFF, new float[] {botHue, satB, valB});
        }
        selectedPresetIndex = -1;
        refreshPresetChips();
        refreshCustomControls();
        updatePreview();
    }

    private void selectTextMode(int mode) {
        textMode = mode;
        if (mode == TEXT_MODE_CUSTOM) {
            activeTarget = TARGET_TEXT;
        } else if (activeTarget == TARGET_TEXT) {
            activeTarget = TARGET_TOP;
        }
        refreshCustomControls();
        updatePreview();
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
        refreshStopChips();
        refreshTextModeChips();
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
            GradientPreset p = PRESETS[i];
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

    private void refreshCustomControls() {
        midStopChip.root.setVisibility(hasMidStop ? View.VISIBLE : View.GONE);
        toggleMidBtn.setText(hasMidStop
                ? LocketStrings.t("locket.remove_mid")
                : LocketStrings.t("locket.3rd_stop"));
        refreshStopChips();
        refreshTextModeChips();
        if (colorPicker != null) {
            int pickerColor;
            if (activeTarget == TARGET_MID && hasMidStop) {
                pickerColor = midColor;
            } else if (activeTarget == TARGET_BOTTOM) {
                pickerColor = bottomColor;
            } else if (activeTarget == TARGET_TEXT) {
                pickerColor = customTextColor;
            } else {
                pickerColor = topColor;
            }
            colorPicker.setColor(pickerColor);
        }
    }

    private void refreshStopChips() {
        styleStopChip(topStopChip, topColor, activeTarget == TARGET_TOP);
        styleStopChip(midStopChip, midColor, hasMidStop && activeTarget == TARGET_MID);
        styleStopChip(bottomStopChip, bottomColor, activeTarget == TARGET_BOTTOM);
    }

    private void styleStopChip(StopChipViews chip, int color, boolean active) {
        if (!chip.initialized || chip.lastActive != active) {
            chip.bgDrawable.setColor(active ? COLOR_GOLD_TINT : COLOR_SUBCARD_BG);
            chip.bgDrawable.setStroke(dp(active ? 2 : 1), active ? COLOR_GOLD : COLOR_WHITE_08);
            chip.root.invalidate();
            chip.titleView.setTextColor(active ? COLOR_GOLD_LIGHT : COLOR_WHITE_60);
            LocketUiKit.setSelectedState(chip.root, active);
            chip.lastActive = active;
        }
        if (!chip.initialized || chip.lastColor != color) {
            chip.dotDrawable.setColor(color);
            chip.colorDot.invalidate();
            String hex = LocketHsvColorPickerView.formatHexRgb(color);
            chip.hexView.setText(hex);
            chip.root.setContentDescription(LocketStrings.t("locket.s_stop_s", chip.titleView.getText(), hex));
            chip.lastColor = color;
        }
        chip.initialized = true;
    }

    private void refreshTextModeChips() {
        boolean editingTextColor = (activeTarget == TARGET_TEXT);
        if (!textModeChipsInitialized
                || lastStyledTextMode != textMode
                || lastStyledEditingTextColor != editingTextColor) {
            styleTextModeChip(textModeAutoBtn, textModeAutoBg, textMode == TEXT_MODE_AUTO);
            styleTextModeChip(textModeWhiteBtn, textModeWhiteBg, textMode == TEXT_MODE_WHITE);
            styleTextModeChip(textModeDarkBtn, textModeDarkBg, textMode == TEXT_MODE_DARK);

            boolean customSelected = (textMode == TEXT_MODE_CUSTOM);
            textModeCustomBg.setColor(customSelected ? COLOR_GOLD_TINT : COLOR_SUBCARD_BG);
            textModeCustomBg.setStroke(dp(editingTextColor ? 2 : 1),
                    customSelected ? COLOR_GOLD_STROKE : COLOR_WHITE_08);
            textModeCustomBtn.invalidate();
            textModeCustomLabel.setTextColor(customSelected ? COLOR_GOLD_LIGHT : COLOR_WHITE_60);
            LocketUiKit.setSelectedState(textModeCustomBtn, customSelected);

            lastStyledTextMode = textMode;
            lastStyledEditingTextColor = editingTextColor;
        }
        if (!textModeChipsInitialized || lastStyledCustomTextColor != customTextColor) {
            textModeCustomDotBg.setColor(customTextColor);
            textModeCustomDot.invalidate();
            textModeCustomBtn.setContentDescription(
                    LocketStrings.t("locket.custom_text_color_s", LocketHsvColorPickerView.formatHexRgb(customTextColor)));
            lastStyledCustomTextColor = customTextColor;
        }
        textModeChipsInitialized = true;
    }

    private void styleTextModeChip(TextView chip, GradientDrawable bg, boolean active) {
        bg.setColor(active ? COLOR_GOLD_TINT : COLOR_SUBCARD_BG);
        bg.setStroke(dp(1), active ? COLOR_GOLD_STROKE : COLOR_WHITE_08);
        chip.invalidate();
        chip.setTextColor(active ? COLOR_GOLD_LIGHT : COLOR_WHITE_60);
        LocketUiKit.setSelectedState(chip, active);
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

    private void updateHeaderCounts() {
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

    private void updateEditingChrome() {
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

    private String resolveActiveTextColorHex() {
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

    private void showValidationError(String error, boolean highlightEmoji, boolean highlightText) {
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

    private void clearValidationError() {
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

    private static String formatCardPillText(String emoji, String text) {
        return (emoji == null || emoji.isEmpty()) ? text : (emoji + "  " + text);
    }

    private void updatePreview() {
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

    private void saveOrAddCurrentCard() {
        boolean isEditing = editingIndex >= 0 && editingIndex < cards.size();
        if (!isEditing && cards.size() >= MAX_CUSTOM_CARDS) {
            Toast.makeText(hostActivity, LocketStrings.t("locket.maximum_16_custom_caption_cards"), Toast.LENGTH_SHORT)
                    .show();
            return;
        }
        String rawEmoji = emojiInput.getText() == null ? "" : emojiInput.getText().toString();
        String rawText = textInput.getText() == null ? "" : textInput.getText().toString();
        String validationError = validateCaptionFields(rawEmoji, rawText);
        if (validationError != null) {
            boolean badEmoji = containsForbiddenDelimiter(rawEmoji);
            boolean badText = containsForbiddenDelimiter(rawText) || rawText.trim().isEmpty();
            String errorId = containsForbiddenDelimiter(rawEmoji) || containsForbiddenDelimiter(rawText)
                    ? "locket.characters_and_are_not_allowed_in_captions"
                    : "locket.please_enter_caption_text";
            showValidationError(errorId, badEmoji, badText);
            return;
        }
        clearValidationError();
        String emoji = rawEmoji.trim();
        String text = rawText.trim();
        String fromHex = LocketHsvColorPickerView.formatHexRgb(topColor);
        String midHex = hasMidStop ? LocketHsvColorPickerView.formatHexRgb(midColor) : "";
        String toHex = LocketHsvColorPickerView.formatHexRgb(bottomColor);
        String textColorHex = resolveActiveTextColorHex();

        LocketCaptionPresets.CustomCard built =
                new LocketCaptionPresets.CustomCard(emoji, text, fromHex, midHex, toHex, textColorHex);
        if (built.text.isEmpty()) {
            showValidationError("locket.please_enter_caption_text", false, true);
            return;
        }
        if (isEditing) {
            cards.set(editingIndex, built);
            editingIndex = -1;
        } else {
            cards.add(built);
        }
        textInput.setText("");
        clearValidationError();
        updateEditingChrome();
        updateHeaderCounts();
        persistChanges(true);
        rebuildCardsList();
        updatePreview();
    }

    private void startEditingCard(int idx) {
        if (idx < 0 || idx >= cards.size()) {
            return;
        }
        LocketCaptionPresets.CustomCard card = cards.get(idx);
        editingIndex = idx;
        emojiInput.setText(card.emoji);
        textInput.setText(card.text);
        textInput.setSelection(card.text.length());

        topColor = LocketCaptionPresets.parseCssColorInt(card.fromHex, 0xFFFF512F);
        bottomColor = LocketCaptionPresets.parseCssColorInt(card.toHex, 0xFFF09819);
        hasMidStop = card.midHex != null && !card.midHex.isEmpty();
        if (hasMidStop) {
            midColor = LocketCaptionPresets.parseCssColorInt(card.midHex, interpolateColor(topColor, bottomColor));
        }

        String autoHex = LocketCaptionPresets.pickAutoTextColor(card.fromHex, card.midHex, card.toHex);
        if (autoHex.equalsIgnoreCase(card.textColorHex)) {
            textMode = TEXT_MODE_AUTO;
        } else if (LocketCaptionPresets.DEFAULT_TEXT_COLOR.equalsIgnoreCase(card.textColorHex)) {
            textMode = TEXT_MODE_WHITE;
        } else if (LocketCaptionPresets.AUTO_DARK_TEXT_COLOR.equalsIgnoreCase(card.textColorHex)) {
            textMode = TEXT_MODE_DARK;
        } else {
            textMode = TEXT_MODE_CUSTOM;
            customTextColor = 0xFF000000 | (card.toTextColorInt() & 0x00FFFFFF);
        }

        selectedPresetIndex = matchPresetIndex(card);
        activeTarget = TARGET_TOP;
        updateEditingChrome();
        refreshPresetChips();
        refreshCustomControls();
        updatePreview();
        rebuildCardsList();
        if (mainScrollView != null) {
            mainScrollView.smoothScrollTo(0, 0);
        }
    }

    private void cancelEditMode() {
        editingIndex = -1;
        textInput.setText("");
        updateEditingChrome();
        rebuildCardsList();
        updatePreview();
    }

    private int matchPresetIndex(LocketCaptionPresets.CustomCard card) {
        for (int i = 0; i < PRESETS.length; i++) {
            GradientPreset p = PRESETS[i];
            if (p.fromHex.equalsIgnoreCase(card.fromHex)
                    && p.midHex.equalsIgnoreCase(card.midHex)
                    && p.toHex.equalsIgnoreCase(card.toHex)) {
                return i;
            }
        }
        return -1;
    }

    private void moveCard(int fromIdx, int toIdx) {
        if (fromIdx < 0 || fromIdx >= cards.size() || toIdx < 0 || toIdx >= cards.size() || fromIdx == toIdx) {
            return;
        }
        LocketCaptionPresets.CustomCard item = cards.remove(fromIdx);
        cards.add(toIdx, item);
        if (editingIndex == fromIdx) {
            editingIndex = toIdx;
            updateEditingChrome();
        } else if (editingIndex == toIdx) {
            editingIndex = fromIdx;
            updateEditingChrome();
        }
        persistChanges(false);
        rebuildCardsList();
    }

    private void confirmDeleteCard(int idx) {
        if (idx < 0 || idx >= cards.size() || !LocketUiKit.isActivityAlive(hostActivity)) {
            return;
        }
        final LocketCaptionPresets.CustomCard card = cards.get(idx);
        LocketUiKit.showConfirmDialog(
                hostActivity,
                LocketStrings.t("locket.delete_caption_card"),
                LocketStrings.t("locket.remove_s_from_your_custom_captions", card.text),
                LocketStrings.t("locket.delete"),
                true,
                () -> {
                    int currentIdx = -1;
                    for (int i = 0; i < cards.size(); i++) {
                        if (cards.get(i) == card) {
                            currentIdx = i;
                            break;
                        }
                    }
                    if (currentIdx >= 0) {
                        deleteCard(currentIdx);
                    }
                });
    }

    private void deleteCard(int idx) {
        if (idx < 0 || idx >= cards.size()) {
            return;
        }
        cards.remove(idx);
        if (editingIndex == idx) {
            editingIndex = -1;
            textInput.setText("");
            clearValidationError();
            updateEditingChrome();
        } else if (editingIndex > idx) {
            editingIndex--;
            updateEditingChrome();
        }
        updateHeaderCounts();
        persistChanges(false);
        rebuildCardsList();
        updatePreview();
    }

    private void persistChanges(boolean showConfirmation) {
        String encoded = LocketCaptionPresets.serializeCustomCards(cards);
        LocketSettings.CUSTOM_CAPTIONS_SPEC.set(hostActivity, encoded);
        boolean syncedLive = LocketCaptionPresets.pushLiveCustomCaptions();
        updateLiveSyncIndicators(syncedLive || LocketCaptionPresets.isLiveSyncAvailable());
        if (onChanged != null) {
            onChanged.run();
        }
        if (showConfirmation) {
            Toast.makeText(
                            hostActivity,
                            syncedLive
                            ? LocketStrings.t("locket.updated_live_in_the_caption_picker_2")
                            : LocketStrings.t("locket.saved_restart_locket_to_refresh_the_caption_picker"),
                            Toast.LENGTH_SHORT)
                    .show();
        }
    }

    private View buildPatchPresetsSection() {
        List<LocketCaptionPresets.CustomCard> patchPresets =
                LocketCaptionPresets.parseCustomCards(LocketCaptionPresets.getPatchCustomPresets());
        if (patchPresets.isEmpty()) {
            return null;
        }
        LinearLayout section = new LinearLayout(getContext());
        section.setOrientation(LinearLayout.VERTICAL);
        section.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        section.addView(buildSectionHeader(LocketStrings.t("locket.patch_presets_d", patchPresets.size())));

        LinearLayout card = buildCard();
        card.setPaddingRelative(dp(14), dp(12), dp(14), dp(12));
        card.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView note = new TextView(getContext());
        note.setText(LocketStrings.t("locket.preloaded_via_patch_option_read_only_merged_after_studio_car"));
        note.setTextColor(COLOR_WHITE_50);
        note.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        note.setTypeface(fontMedium);
        note.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        LinearLayout.LayoutParams noteLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        noteLp.bottomMargin = dp(10);
        note.setLayoutParams(noteLp);
        card.addView(note);

        for (int i = 0; i < patchPresets.size(); i++) {
            LocketCaptionPresets.CustomCard preset = patchPresets.get(i);
            TextView pill = new TextView(getContext());
            pill.setText(formatCardPillText(preset.emoji, preset.text));
            pill.setTextColor(preset.toTextColorInt());
            pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            pill.setTypeface(fontBold);
            pill.setSingleLine(true);
            pill.setEllipsize(TextUtils.TruncateAt.END);
            pill.setPaddingRelative(dp(14), dp(7), dp(14), dp(7));
            GradientDrawable pbg =
                    new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, preset.toGradientColors());
            pbg.setCornerRadius(dp(18));
            pill.setBackground(pbg);
            LinearLayout.LayoutParams pillLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            if (i > 0) {
                pillLp.topMargin = dp(8);
            }
            pill.setLayoutParams(pillLp);
            card.addView(pill);
        }

        section.addView(card);
        return section;
    }

    private void rebuildCardsList() {
        listContainer.removeAllViews();
        if (cards.isEmpty()) {
            TextView empty = new TextView(getContext());
            empty.setText(LocketStrings.t("locket.no_custom_cards_yet_design_one_above_and_tap_add_card"));
            empty.setTextColor(COLOR_WHITE_50);
            empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            empty.setTypeface(fontMedium);
            empty.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
            empty.setPaddingRelative(dp(16), dp(16), dp(16), dp(16));
            empty.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
            listContainer.addView(empty);
            return;
        }
        for (int i = 0; i < cards.size(); i++) {
            final int idx = i;
            LocketCaptionPresets.CustomCard card = cards.get(i);
            if (i > 0) {
                View divider = new View(getContext());
                divider.setBackgroundColor(COLOR_WHITE_08);
                LinearLayout.LayoutParams divLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1);
                divLp.setMarginStart(dp(14));
                divLp.setMarginEnd(dp(14));
                divider.setLayoutParams(divLp);
                listContainer.addView(divider);
            }

            LinearLayout row = new LinearLayout(getContext());
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPaddingRelative(dp(12), dp(6), dp(4), dp(6));
            row.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));

            FrameLayout pillHolder = new FrameLayout(getContext());
            pillHolder.setMinimumHeight(dp(LocketUiKit.TOUCH_TARGET_DP));
            LinearLayout.LayoutParams holderLp =
                    new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            holderLp.setMarginEnd(dp(4));
            pillHolder.setLayoutParams(holderLp);

            TextView pill = new TextView(getContext());
            pill.setText(formatCardPillText(card.emoji, card.text));
            pill.setTextColor(card.toTextColorInt());
            pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            pill.setTypeface(fontBold);
            pill.setSingleLine(true);
            pill.setEllipsize(TextUtils.TruncateAt.END);
            pill.setPaddingRelative(dp(14), dp(8), dp(14), dp(8));
            FrameLayout.LayoutParams pillLp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.START | Gravity.CENTER_VERTICAL);
            pill.setLayoutParams(pillLp);
            int pillRadius = dp(18);
            GradientDrawable pbg =
                    new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, card.toGradientColors());
            pbg.setCornerRadius(pillRadius);
            if (idx == editingIndex) {
                pbg.setStroke(dp(2), COLOR_GOLD);
            }
            pill.setBackground(LocketUiKit.rippleBackground(pbg, pillRadius, LocketUiKit.COLOR_RIPPLE));
            pill.setClickable(true);
            pill.setContentDescription(LocketStrings.t("locket.edit_caption_card_s", card.text));
            LocketUiKit.setButtonRole(pill);
            pill.setOnClickListener(v -> startEditingCard(idx));
            pillHolder.addView(pill);
            row.addView(pillHolder);

            View upBtn = buildCompactActionBtn(LocketUiKit.upDownChevronDrawable(getContext(), COLOR_WHITE, true),
                    COLOR_WHITE_08, LocketStrings.t("locket.move_s_up", card.text));
            if (idx == 0) {
                upBtn.setAlpha(0.28f);
                upBtn.setEnabled(false);
            } else {
                upBtn.setOnClickListener(v -> moveCard(idx, idx - 1));
            }
            row.addView(upBtn);

            View downBtn = buildCompactActionBtn(LocketUiKit.upDownChevronDrawable(getContext(), COLOR_WHITE, false),
                    COLOR_WHITE_08, LocketStrings.t("locket.move_s_down", card.text));
            if (idx == cards.size() - 1) {
                downBtn.setAlpha(0.28f);
                downBtn.setEnabled(false);
            } else {
                downBtn.setOnClickListener(v -> moveCard(idx, idx + 1));
            }
            row.addView(downBtn);

            View delBtn = buildCompactActionBtn(LocketUiKit.closeDrawable(getContext(), COLOR_DANGER, dp(16)),
                    COLOR_DANGER_TINT, LocketStrings.t("locket.delete_s", card.text));
            delBtn.setOnClickListener(v -> confirmDeleteCard(idx));
            row.addView(delBtn);

            listContainer.addView(row);
        }
    }

    private View buildCompactActionBtn(Drawable icon, int bgColor, String contentDesc) {
        int touchSize = dp(LocketUiKit.TOUCH_TARGET_DP);
        int visualSize = dp(32);

        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(bgColor);

        ImageView btn = new ImageView(getContext());
        btn.setImageDrawable(icon);
        btn.setScaleType(ImageView.ScaleType.CENTER);
        btn.setBackground(LocketUiKit.createInsetTouchTarget(circle, visualSize, touchSize));
        btn.setMinimumWidth(touchSize);
        btn.setMinimumHeight(touchSize);
        btn.setLayoutParams(new LinearLayout.LayoutParams(touchSize, touchSize));
        btn.setContentDescription(contentDesc);
        btn.setClickable(true);
        btn.setFocusable(true);
        LocketUiKit.setButtonRole(btn);
        return btn;
    }

    private static int interpolateColor(int colorA, int colorB) {
        int r = (((colorA >> 16) & 0xFF) + ((colorB >> 16) & 0xFF)) / 2;
        int g = (((colorA >> 8) & 0xFF) + ((colorB >> 8) & 0xFF)) / 2;
        int b = ((colorA & 0xFF) + (colorB & 0xFF)) / 2;
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    private static float wrapHue(float hue) {
        float wrapped = hue % 360f;
        return wrapped < 0f ? wrapped + 360f : wrapped;
    }

    /** Subtle ambient radial glow behind the preview caption pill derived from the active stops. */
    private static final class AmbientGlowView extends View {
        private final Paint topGlowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint bottomGlowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private int glowTop = 0xFFFF512F;
        private int glowBottom = 0xFFF09819;
        private int lastW = -1;
        private int lastH = -1;

        AmbientGlowView(Context context) {
            super(context);
        }

        void setGlowColors(int top, int bottom) {
            if (glowTop == top && glowBottom == bottom) {
                return;
            }
            glowTop = top;
            glowBottom = bottom;
            lastW = -1;
            invalidate();
        }

        private void ensureShaders(int w, int h) {
            if (w <= 0 || h <= 0 || (w == lastW && h == lastH)) {
                return;
            }
            float radius = Math.max(w * 0.55f, h * 0.95f);
            int topCenter = (0x30 << 24) | (glowTop & 0x00FFFFFF);
            int botCenter = (0x26 << 24) | (glowBottom & 0x00FFFFFF);
            topGlowPaint.setShader(
                    new RadialGradient(w * 0.36f, h * 0.25f, radius, topCenter, 0x00000000, Shader.TileMode.CLAMP));
            bottomGlowPaint.setShader(
                    new RadialGradient(w * 0.66f, h * 0.78f, radius, botCenter, 0x00000000, Shader.TileMode.CLAMP));
            lastW = w;
            lastH = h;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) {
                return;
            }
            ensureShaders(w, h);
            canvas.drawRect(0f, 0f, w, h, topGlowPaint);
            canvas.drawRect(0f, 0f, w, h, bottomGlowPaint);
        }
    }
}
