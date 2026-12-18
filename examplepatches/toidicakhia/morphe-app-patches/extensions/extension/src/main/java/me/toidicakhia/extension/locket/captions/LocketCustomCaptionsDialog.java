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
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.Window;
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
import java.util.Locale;
import java.util.Random;

import me.toidicakhia.extension.locket.LocketFonts;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.settings.LocketPreferences;
import me.toidicakhia.extension.locket.ui.LocketBottomSheetChrome;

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

    private static final int COLOR_SCRIM = 0x99000000;
    private static final int COLOR_SHEET_BG = 0xFF1C1C1E;
    private static final int COLOR_CARD_BG = 0xFF262629;
    private static final int COLOR_SUBCARD_BG = 0xFF121214;
    private static final int STAGE_BG_COLOR = 0xFF101114;
    private static final int SEGMENT_TRACK_BG = 0xFF141416;
    private static final int COLOR_WHITE = 0xFFFFFFFF;
    private static final int COLOR_WHITE_60 = 0xB3FFFFFF;
    private static final int COLOR_WHITE_50 = 0x80FFFFFF;
    private static final int COLOR_WHITE_20 = 0x33FFFFFF;
    private static final int COLOR_WHITE_12 = 0x1FFFFFFF;
    private static final int COLOR_WHITE_08 = 0x14FFFFFF;
    private static final int COLOR_GOLD = 0xFFE8B84B;
    private static final int COLOR_GOLD_LIGHT = 0xFFF4CE6A;
    private static final int COLOR_GOLD_TINT = 0x26E8B84B;
    private static final int COLOR_GOLD_STROKE = 0x55E8B84B;
    private static final int COLOR_GOLD_BANNER = 0x2EE8B84B;
    private static final int COLOR_ON_GOLD = 0xFF141414;
    private static final int COLOR_DANGER = 0xFFFF453A;
    private static final int COLOR_DANGER_TINT = 0x26FF453A;
    private static final int COLOR_DANGER_STROKE = 0x44FF453A;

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

    private static final class GradientPreset {
        final String name;
        final String fromHex;
        final String midHex;
        final String toHex;

        GradientPreset(String name, String fromHex, String midHex, String toHex) {
            this.name = name;
            this.fromHex = fromHex;
            this.midHex = midHex;
            this.toHex = toHex;
        }
    }

    private static final GradientPreset[] PRESETS = {
            new GradientPreset("Sunset", "#FF512F", "", "#F09819"),
            new GradientPreset("Aurora", "#00C6FF", "#7B2FF7", "#F107A3"),
            new GradientPreset("Sakura", "#EC008C", "", "#FC6767"),
            new GradientPreset("Cyber", "#6A11CB", "", "#2575FC"),
            new GradientPreset("Royal Gold", "#B8860B", "", "#FFB800"),
            new GradientPreset("Ocean", "#134E5E", "", "#71B280"),
            new GradientPreset("Cotton Candy", "#FF9A9E", "#FAD0C4", "#A1C4FD"),
            new GradientPreset("Neon Lime", "#A8FF78", "", "#78FFD6"),
            new GradientPreset("Midnight", "#0B0F1A", "", "#243B55"),
            new GradientPreset("Espresso", "#3E2723", "", "#795548"),
            new GradientPreset("Peach Fuzz", "#FFECD2", "", "#FCB69F"),
            new GradientPreset("Flame", "#CB2D3E", "", "#EF473A"),
    };

    private static final String[] QUICK_EMOJIS = {
            "\u2728", "\uD83D\uDD25", "\u2764\uFE0F", "\u2615",
            "\uD83E\uDDCB", "\uD83C\uDF19", "\uD83C\uDFA7", "\uD83E\uDEF6",
            "\uD83D\uDCF8", "\uD83D\uDC85", "\uD83C\uDF5C", "\uD83C\uDFAE",
            "\uD83C\uDF38", "\u26A1", "\uD83E\uDD42", "\uD83E\uDDF8",
    };

    private static volatile Typeface cachedRegularFont;
    private static volatile Typeface cachedMediumFont;
    private static volatile boolean fontsLoaded;

    private static WeakReference<LocketCustomCaptionsDialog> activeDialogRef =
            new WeakReference<>(null);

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

    // Header & status views
    private TextView countBadgePill;
    private View disabledWarningBar;

    // Hero live preview stage views
    private AmbientGlowView stageGlowView;
    private TextView previewPill;
    private View editingBannerPill;
    private TextView editingBannerLabel;
    private TextView stageStopBadge;

    // Input views
    private EditText emojiInput;
    private TextView noEmojiChip;
    private Boolean lastNoEmojiChipActive;
    private EditText textInput;
    private TextView charCountView;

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
    private HsvColorPickerView colorPicker;
    private TextView textModeAutoBtn;
    private TextView textModeWhiteBtn;
    private TextView textModeDarkBtn;
    private LinearLayout textModeCustomBtn;
    private View textModeCustomDot;
    private TextView textModeCustomLabel;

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
        final View colorDot;
        final TextView titleView;
        final TextView hexView;

        StopChipViews(LinearLayout root, View colorDot, TextView titleView, TextView hexView) {
            this.root = root;
            this.colorDot = colorDot;
            this.titleView = titleView;
            this.hexView = hexView;
        }
    }

    public static void show(Activity activity) {
        show(activity, null);
    }

    public static void show(Activity activity, Runnable onChanged) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        if (Looper.myLooper() != Looper.getMainLooper()) {
            final WeakReference<Activity> ref = new WeakReference<>(activity);
            new Handler(Looper.getMainLooper()).post(() -> {
                Activity host = ref.get();
                if (host != null && !host.isFinishing() && !host.isDestroyed()) {
                    show(host, onChanged);
                }
            });
            return;
        }
        LocketCustomCaptionsDialog existing = activeDialogRef.get();
        if (existing != null
                && existing.isShowing()
                && existing.hostActivity == activity
                && !existing.hostActivity.isFinishing()
                && !existing.hostActivity.isDestroyed()) {
            return;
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
        } catch (RuntimeException ex) {
            LocketLogger.w(LOG_TAG, "Failed to open LocketCustomCaptionsDialog: " + ex.getMessage());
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
        this.cards = new ArrayList<>(LocketCaptionPresets.parseCustomCards(
                LocketSettings.CUSTOM_CAPTIONS_SPEC.get()));
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setCancelable(true);
        setCanceledOnTouchOutside(true);
        setContentView(buildContent());
    }

    private int dp(float value) {
        return Math.round(value * density);
    }

    private static Typeface resolveBoldFont(Activity activity) {
        Typeface override = LocketFonts.override(Typeface.BOLD);
        if (override != null) {
            return override;
        }
        ensureAssetFontsLoaded(activity);
        if (cachedMediumFont != null) {
            return Typeface.create(cachedMediumFont, Typeface.BOLD);
        }
        return Typeface.create("sans-serif-medium", Typeface.BOLD);
    }

    private static Typeface resolveMediumFont(Activity activity) {
        Typeface override = LocketFonts.override(Typeface.NORMAL);
        if (override != null) {
            return override;
        }
        ensureAssetFontsLoaded(activity);
        if (cachedMediumFont != null) {
            return cachedMediumFont;
        }
        if (cachedRegularFont != null) {
            return cachedRegularFont;
        }
        return Typeface.create("sans-serif-medium", Typeface.NORMAL);
    }

    private static void ensureAssetFontsLoaded(Activity activity) {
        if (fontsLoaded || activity == null) {
            return;
        }
        synchronized (LocketCustomCaptionsDialog.class) {
            if (fontsLoaded) {
                return;
            }
            try {
                cachedRegularFont = Typeface.createFromAsset(
                        activity.getAssets(), "fonts/ProximaSoft.otf");
            } catch (RuntimeException ignored) {
            }
            try {
                cachedMediumFont = Typeface.createFromAsset(
                        activity.getAssets(), "fonts/ProximaSoftMedium.otf");
            } catch (RuntimeException ignored) {
            }
            fontsLoaded = true;
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        configureWindow();
        animateSheetEntrance();
    }

    @Override
    public void show() {
        if (hostActivity == null || hostActivity.isFinishing() || hostActivity.isDestroyed()) {
            return;
        }
        try {
            super.show();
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
        LocketBottomSheetChrome.configureWindow(
                getWindow(), backdropView, sheetContainer, dp(32), dp(14), true);
    }

    private void animateSheetEntrance() {
        LocketBottomSheetChrome.animateEntrance(sheetContainer, density);
    }

    private View buildContent() {
        FrameLayout backdrop = new FrameLayout(getContext());
        backdrop.setBackgroundColor(COLOR_SCRIM);
        backdrop.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        backdrop.setOnClickListener(v -> dismiss());
        this.backdropView = backdrop;

        LinearLayout sheet = new LinearLayout(getContext());
        sheet.setOrientation(LinearLayout.VERTICAL);
        sheet.setClickable(true);
        sheet.setBackground(buildSheetBackground());
        sheet.setPadding(0, dp(10), 0, dp(14));
        FrameLayout.LayoutParams sheetLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM
        );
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
                        boolean warningVisible = disabledWarningBar != null
                                && disabledWarningBar.getVisibility() == View.VISIBLE;
                        int chromeAllowance = dp(warningVisible ? 192 : 136);
                        int remaining = available > chromeAllowance
                                ? available - chromeAllowance
                                : Math.max(1, available / 2);
                        cappedHeight = Math.min(maxScrollHeight, Math.max(1, remaining));
                    }
                }
                super.onMeasure(
                        widthMeasureSpec,
                        MeasureSpec.makeMeasureSpec(cappedHeight, MeasureSpec.AT_MOST)
                );
            }
        };
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        this.mainScrollView = scroll;

        LinearLayout content = new LinearLayout(getContext());
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(16), dp(4), dp(16), dp(16));
        content.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // 1. Hero Live Preview Stage
        content.addView(buildPreviewStage());

        // 2. Composer Card (Inputs + Emoji Strip + Segmented Gradient Studio + CTA)
        LinearLayout composer = buildCard();
        composer.setPadding(dp(14), dp(14), dp(14), dp(14));
        LinearLayout.LayoutParams composerLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        composerLp.topMargin = dp(12);
        composer.setLayoutParams(composerLp);

        composer.addView(buildInputRow());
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
        listContainer.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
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
        return LocketBottomSheetChrome.buildCard(
                getContext(), density, COLOR_CARD_BG, COLOR_WHITE_08);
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
        return LocketBottomSheetChrome.buildGrabber(getContext(), density, COLOR_WHITE_20);
    }

    private View buildHeader() {
        LinearLayout header = new LinearLayout(getContext());
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(20), dp(4), dp(16), dp(10));
        header.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView title = new TextView(getContext());
        title.setText("Custom Captions Studio");
        title.setTextColor(COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18.5f);
        title.setTypeface(fontBold);
        title.setSingleLine(true);
        title.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        titleLp.rightMargin = dp(8);
        title.setLayoutParams(titleLp);
        header.addView(title);

        countBadgePill = buildGoldPill(cards.size() + " / " + MAX_CUSTOM_CARDS);
        LinearLayout.LayoutParams countLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        countLp.rightMargin = dp(8);
        countBadgePill.setLayoutParams(countLp);
        header.addView(countBadgePill);

        header.addView(buildCloseButton());
        return header;
    }

    private TextView buildGoldPill(String text) {
        TextView pill = new TextView(getContext());
        pill.setText(text);
        pill.setTextColor(COLOR_GOLD);
        pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        pill.setTypeface(fontBold);
        pill.setPadding(dp(8), dp(3), dp(8), dp(3));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(COLOR_GOLD_TINT);
        bg.setCornerRadius(dp(8));
        bg.setStroke(dp(1), COLOR_GOLD_STROKE);
        pill.setBackground(bg);
        return pill;
    }

    private View buildCloseButton() {
        return LocketBottomSheetChrome.buildCloseButton(
                getContext(), density, COLOR_WHITE_60, COLOR_WHITE_08,
                "Close Custom Captions Studio", this::dismiss);
    }

    private View buildDisabledWarningBar() {
        LinearLayout bar = new LinearLayout(getContext());
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(14), dp(8), dp(10), dp(8));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(COLOR_GOLD_BANNER);
        bg.setCornerRadius(dp(14));
        bg.setStroke(dp(1), COLOR_GOLD_STROKE);
        bar.setBackground(bg);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.leftMargin = dp(16);
        lp.rightMargin = dp(16);
        lp.bottomMargin = dp(8);
        bar.setLayoutParams(lp);

        TextView msg = new TextView(getContext());
        msg.setText("Custom captions are OFF");
        msg.setTextColor(COLOR_GOLD_LIGHT);
        msg.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        msg.setTypeface(fontBold);
        msg.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        bar.addView(msg);

        TextView enableBtn = new TextView(getContext());
        enableBtn.setText("Enable");
        enableBtn.setGravity(Gravity.CENTER);
        enableBtn.setMinimumHeight(dp(38));
        enableBtn.setTextColor(COLOR_ON_GOLD);
        enableBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        enableBtn.setTypeface(fontBold);
        enableBtn.setPadding(dp(14), dp(6), dp(14), dp(6));
        GradientDrawable btnBg = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{COLOR_GOLD_LIGHT, COLOR_GOLD}
        );
        btnBg.setCornerRadius(dp(12));
        enableBtn.setBackground(btnBg);
        enableBtn.setOnClickListener(v -> {
            LocketSettings.CUSTOM_CAPTIONS_STUDIO.set(hostActivity, true);
            LocketPreferences.flush(hostActivity);
            refreshWarningBarVisibility();
            if (onChanged != null) {
                onChanged.run();
            }
            Toast.makeText(
                    hostActivity,
                    "Custom captions enabled. Restart Locket to apply.",
                    Toast.LENGTH_SHORT
            ).show();
        });
        bar.addView(enableBtn);
        return bar;
    }

    private View buildFooterNotice() {
        TextView notice = new TextView(getContext());
        notice.setText("Restart Locket to refresh the caption picker");
        notice.setTextColor(COLOR_WHITE_50);
        notice.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        notice.setTypeface(fontMedium);
        notice.setGravity(Gravity.CENTER);
        notice.setPadding(dp(16), dp(10), dp(16), dp(2));
        notice.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return notice;
    }

    private TextView buildSectionHeader(String text) {
        TextView header = new TextView(getContext());
        header.setText(text);
        header.setTextColor(COLOR_WHITE_50);
        header.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        header.setTypeface(fontBold);
        header.setLetterSpacing(0.08f);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(16);
        lp.bottomMargin = dp(8);
        lp.leftMargin = dp(4);
        header.setLayoutParams(lp);
        return header;
    }

    private TextView buildClearAllButton() {
        TextView btn = new TextView(getContext());
        btn.setText("Clear all cards");
        btn.setMinimumHeight(dp(46));
        btn.setTextColor(COLOR_DANGER);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        btn.setTypeface(fontBold);
        btn.setGravity(Gravity.CENTER);
        btn.setPadding(dp(16), dp(10), dp(16), dp(10));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(COLOR_DANGER_TINT);
        bg.setCornerRadius(dp(14));
        bg.setStroke(dp(1), COLOR_DANGER_STROKE);
        btn.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(10);
        btn.setLayoutParams(lp);
        btn.setOnClickListener(v -> confirmClearAll());
        return btn;
    }

    private void confirmClearAll() {
        if (cards.isEmpty() || hostActivity.isFinishing() || hostActivity.isDestroyed()) {
            return;
        }
        try {
            new AlertDialog.Builder(hostActivity, android.R.style.Theme_Material_Dialog_Alert)
                    .setTitle("Clear all custom captions?")
                    .setMessage("Remove all " + cards.size() + " saved custom caption cards?")
                    .setPositiveButton("Clear all", (dialog, which) -> {
                        cards.clear();
                        editingIndex = -1;
                        textInput.setText("");
                        updateEditingChrome();
                        updateHeaderCounts();
                        persistChanges(false);
                        rebuildCardsList();
                        updatePreview();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        } catch (RuntimeException ex) {
            LocketLogger.w(LOG_TAG, "Failed to show clear-all confirmation: " + ex.getMessage());
        }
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
        stage.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(126)));

        stageGlowView = new AmbientGlowView(getContext());
        stageGlowView.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        stage.addView(stageGlowView);

        // Editing indicator pill (top-left of stage, visible only when editingIndex >= 0)
        LinearLayout editPill = new LinearLayout(getContext());
        editPill.setOrientation(LinearLayout.HORIZONTAL);
        editPill.setGravity(Gravity.CENTER_VERTICAL);
        editPill.setPadding(dp(10), dp(4), dp(10), dp(4));
        GradientDrawable editBg = new GradientDrawable();
        editBg.setColor(COLOR_GOLD_BANNER);
        editBg.setCornerRadius(dp(12));
        editBg.setStroke(dp(1), COLOR_GOLD_STROKE);
        editPill.setBackground(editBg);
        FrameLayout.LayoutParams editLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        editLp.gravity = Gravity.TOP | Gravity.START;
        editLp.leftMargin = dp(12);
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

        // Centered Hero Live Caption Pill
        previewPill = new TextView(getContext());
        previewPill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        previewPill.setTypeface(fontBold);
        previewPill.setSingleLine(true);
        previewPill.setEllipsize(TextUtils.TruncateAt.END);
        previewPill.setMaxWidth(dp(290));
        previewPill.setPadding(dp(20), dp(10), dp(20), dp(10));
        previewPill.setElevation(dp(8));
        FrameLayout.LayoutParams pillLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pillLp.gravity = Gravity.CENTER;
        previewPill.setLayoutParams(pillLp);
        stage.addView(previewPill);

        // Subtle stop count badge (bottom-right)
        stageStopBadge = new TextView(getContext());
        stageStopBadge.setTextColor(0x88FFFFFF);
        stageStopBadge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
        stageStopBadge.setTypeface(fontMedium);
        FrameLayout.LayoutParams badgeLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        badgeLp.gravity = Gravity.BOTTOM | Gravity.END;
        badgeLp.rightMargin = dp(12);
        badgeLp.bottomMargin = dp(9);
        stageStopBadge.setLayoutParams(badgeLp);
        stage.addView(stageStopBadge);

        return stage;
    }

    private View buildInputRow() {
        LinearLayout row = new LinearLayout(getContext());
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        emojiInput = buildInput("\u2014", LocketCaptionPresets.MAX_EMOJI_LENGTH);
        emojiInput.setContentDescription("Caption emoji (optional, leave blank for none)");
        emojiInput.setText("\u2728");
        emojiInput.setGravity(Gravity.CENTER);
        emojiInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        emojiInput.setPadding(dp(6), dp(10), dp(6), dp(10));
        LinearLayout.LayoutParams emojiLp = new LinearLayout.LayoutParams(
                dp(54), ViewGroup.LayoutParams.WRAP_CONTENT);
        emojiLp.rightMargin = dp(8);
        emojiInput.setLayoutParams(emojiLp);
        row.addView(emojiInput);

        LinearLayout captionBox = new LinearLayout(getContext());
        captionBox.setOrientation(LinearLayout.HORIZONTAL);
        captionBox.setGravity(Gravity.CENTER_VERTICAL);
        captionBox.setBackground(buildSubCardBackground());
        captionBox.setPadding(dp(12), 0, dp(10), 0);
        captionBox.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        textInput = buildInput(
                "Card caption (e.g. Coffee date)...",
                LocketCaptionPresets.MAX_TEXT_LENGTH
        );
        textInput.setContentDescription("Caption text");
        textInput.setBackground(null);
        textInput.setPadding(0, dp(11), dp(6), dp(11));
        textInput.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        captionBox.addView(textInput);

        charCountView = new TextView(getContext());
        charCountView.setText("0/" + LocketCaptionPresets.MAX_TEXT_LENGTH);
        charCountView.setTextColor(COLOR_WHITE_50);
        charCountView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        charCountView.setTypeface(fontMedium);
        captionBox.addView(charCountView);

        row.addView(captionBox);

        TextWatcher previewWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                updateCharCounter();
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
        LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        scrollLp.topMargin = dp(10);
        scroll.setLayoutParams(scrollLp);

        LinearLayout emojiRow = new LinearLayout(getContext());
        emojiRow.setOrientation(LinearLayout.HORIZONTAL);
        emojiRow.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        noEmojiChip = new TextView(getContext());
        noEmojiChip.setText("None");
        noEmojiChip.setContentDescription("No emoji (text only)");
        noEmojiChip.setGravity(Gravity.CENTER);
        noEmojiChip.setMinimumWidth(dp(54));
        noEmojiChip.setMinimumHeight(dp(42));
        noEmojiChip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        noEmojiChip.setTypeface(fontBold);
        noEmojiChip.setPadding(dp(12), dp(6), dp(12), dp(6));
        LinearLayout.LayoutParams noneLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        noneLp.rightMargin = dp(6);
        noEmojiChip.setLayoutParams(noneLp);
        noEmojiChip.setOnClickListener(v -> emojiInput.setText(""));
        emojiRow.addView(noEmojiChip);

        for (int i = 0; i < QUICK_EMOJIS.length; i++) {
            final String em = QUICK_EMOJIS[i];
            TextView chip = new TextView(getContext());
            chip.setText(em);
            chip.setContentDescription("Use emoji " + em);
            chip.setGravity(Gravity.CENTER);
            chip.setMinimumWidth(dp(42));
            chip.setMinimumHeight(dp(42));
            chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
            chip.setPadding(dp(10), dp(6), dp(10), dp(6));
            chip.setBackground(buildChipBackground());
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (i < QUICK_EMOJIS.length - 1) {
                clp.rightMargin = dp(6);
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
        track.setPadding(dp(3), dp(3), dp(3), dp(3));
        GradientDrawable trackBg = new GradientDrawable();
        trackBg.setColor(SEGMENT_TRACK_BG);
        trackBg.setCornerRadius(dp(13));
        trackBg.setStroke(dp(1), COLOR_WHITE_08);
        track.setBackground(trackBg);

        LinearLayout.LayoutParams trackLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        trackLp.topMargin = dp(12);
        track.setLayoutParams(trackLp);

        presetsTabBtn = buildSegmentTabButton("Presets", () -> switchTab(TAB_PRESETS));
        LinearLayout.LayoutParams leftLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        leftLp.rightMargin = dp(2);
        presetsTabBtn.setLayoutParams(leftLp);
        track.addView(presetsTabBtn);

        customTabBtn = buildSegmentTabButton("Custom", () -> switchTab(TAB_CUSTOM));
        LinearLayout.LayoutParams rightLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        rightLp.leftMargin = dp(2);
        customTabBtn.setLayoutParams(rightLp);
        track.addView(customTabBtn);

        return track;
    }

    private TextView buildSegmentTabButton(String label, Runnable action) {
        TextView btn = new TextView(getContext());
        btn.setText(label);
        btn.setMinimumHeight(dp(42));
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        btn.setTypeface(fontBold);
        btn.setGravity(Gravity.CENTER);
        btn.setPadding(dp(10), dp(8), dp(10), dp(8));
        btn.setOnClickListener(v -> action.run());
        return btn;
    }

    private View buildPresetsPanel() {
        LinearLayout panel = new LinearLayout(getContext());
        panel.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams panelLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        panelLp.topMargin = dp(12);
        panel.setLayoutParams(panelLp);

        presetChipViews.clear();
        int cols = 3;
        int rows = (PRESETS.length + cols - 1) / cols;
        for (int r = 0; r < rows; r++) {
            LinearLayout rowLayout = new LinearLayout(getContext());
            rowLayout.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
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
                chip.setText(p.name);
                chip.setContentDescription("Gradient preset " + p.name);
                chip.setMinimumHeight(dp(42));
                chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                chip.setTypeface(fontBold);
                chip.setGravity(Gravity.CENTER);
                chip.setSingleLine(true);
                chip.setEllipsize(TextUtils.TruncateAt.END);
                chip.setPadding(dp(8), dp(10), dp(8), dp(10));
                String autoTxt = LocketCaptionPresets.pickAutoTextColor(
                        p.fromHex, p.midHex, p.toHex);
                chip.setTextColor(LocketCaptionPresets.parseCssColorInt(autoTxt, COLOR_WHITE));

                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                if (c < cols - 1) {
                    clp.rightMargin = dp(8);
                }
                chip.setLayoutParams(clp);
                chip.setOnClickListener(v -> applyPresetSelection(presetIndex, false));
                presetChipViews.add(chip);
                rowLayout.addView(chip);
            }
            panel.addView(rowLayout);
        }

        // Bottom bar: Randomize + Customize ->
        LinearLayout actionsRow = new LinearLayout(getContext());
        actionsRow.setOrientation(LinearLayout.HORIZONTAL);
        actionsRow.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams actionsLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        actionsLp.topMargin = dp(10);
        actionsRow.setLayoutParams(actionsLp);

        TextView randomizeBtn = buildToolbarButton("Randomize", this::shuffleHarmoniousGradient);
        LinearLayout.LayoutParams randLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        randLp.rightMargin = dp(8);
        randomizeBtn.setLayoutParams(randLp);
        actionsRow.addView(randomizeBtn);

        TextView customizeBtn = new TextView(getContext());
        customizeBtn.setText("Customize \u2192");
        customizeBtn.setTextColor(COLOR_GOLD_LIGHT);
        customizeBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        customizeBtn.setTypeface(fontBold);
        customizeBtn.setMinimumHeight(dp(40));
        customizeBtn.setGravity(Gravity.CENTER);
        customizeBtn.setPadding(dp(12), dp(6), dp(12), dp(6));
        GradientDrawable cBg = new GradientDrawable();
        cBg.setColor(COLOR_GOLD_TINT);
        cBg.setCornerRadius(dp(10));
        cBg.setStroke(dp(1), COLOR_GOLD_STROKE);
        customizeBtn.setBackground(cBg);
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
        LinearLayout.LayoutParams panelLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        panelLp.topMargin = dp(12);
        panel.setLayoutParams(panelLp);

        // 1. Stop Selector Row (Top | optional Mid | Bottom)
        LinearLayout stopsRow = new LinearLayout(getContext());
        stopsRow.setOrientation(LinearLayout.HORIZONTAL);
        stopsRow.setGravity(Gravity.CENTER_VERTICAL);
        stopsRow.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        topStopChip = buildStopChip("Top", () -> selectColorTarget(TARGET_TOP));
        LinearLayout.LayoutParams topLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        topLp.rightMargin = dp(6);
        topStopChip.root.setLayoutParams(topLp);
        stopsRow.addView(topStopChip.root);

        midStopChip = buildStopChip("Mid", () -> selectColorTarget(TARGET_MID));
        LinearLayout.LayoutParams midLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        midLp.rightMargin = dp(6);
        midStopChip.root.setLayoutParams(midLp);
        stopsRow.addView(midStopChip.root);

        bottomStopChip = buildStopChip("Bottom", () -> selectColorTarget(TARGET_BOTTOM));
        bottomStopChip.root.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        stopsRow.addView(bottomStopChip.root);

        panel.addView(stopsRow);

        // 2. Gradient Toolbar (+ 3rd stop / Remove mid, Flip, Randomize)
        LinearLayout toolbar = new LinearLayout(getContext());
        toolbar.setOrientation(LinearLayout.HORIZONTAL);
        toolbar.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams tbLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tbLp.topMargin = dp(8);
        toolbar.setLayoutParams(tbLp);

        toggleMidBtn = buildToolbarButton("+ 3rd stop", this::toggleMidStop);
        LinearLayout.LayoutParams tmLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.2f);
        tmLp.rightMargin = dp(6);
        toggleMidBtn.setLayoutParams(tmLp);
        toolbar.addView(toggleMidBtn);

        TextView flipBtn = buildToolbarButton("\u21C5 Flip", this::flipGradientStops);
        LinearLayout.LayoutParams flipLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.9f);
        flipLp.rightMargin = dp(6);
        flipBtn.setLayoutParams(flipLp);
        toolbar.addView(flipBtn);

        TextView shuffleBtn = buildToolbarButton("Randomize", this::shuffleHarmoniousGradient);
        shuffleBtn.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.9f));
        toolbar.addView(shuffleBtn);

        panel.addView(toolbar);

        // 3. Embedded 2D HSV Color Picker + Hue bar + Hex input + 10 anchor dots
        colorPicker = new HsvColorPickerView(getContext(), density, fontBold);
        LinearLayout.LayoutParams cpLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cpLp.topMargin = dp(10);
        colorPicker.setLayoutParams(cpLp);
        colorPicker.setOnColorChangedListener(this::onColorPicked);
        panel.addView(colorPicker);

        // 4. Text Color Strip (Auto | White | Dark | Custom)
        TextView textColTitle = new TextView(getContext());
        textColTitle.setText("TEXT COLOR");
        textColTitle.setTextColor(COLOR_WHITE_50);
        textColTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
        textColTitle.setTypeface(fontBold);
        textColTitle.setLetterSpacing(0.08f);
        LinearLayout.LayoutParams tcTitleLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tcTitleLp.topMargin = dp(12);
        tcTitleLp.bottomMargin = dp(6);
        textColTitle.setLayoutParams(tcTitleLp);
        panel.addView(textColTitle);

        LinearLayout textModeRow = new LinearLayout(getContext());
        textModeRow.setOrientation(LinearLayout.HORIZONTAL);
        textModeRow.setGravity(Gravity.CENTER_VERTICAL);
        textModeRow.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        textModeAutoBtn = buildTextModeChip("Auto", () -> selectTextMode(TEXT_MODE_AUTO));
        LinearLayout.LayoutParams autoLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        autoLp.rightMargin = dp(6);
        textModeAutoBtn.setLayoutParams(autoLp);
        textModeRow.addView(textModeAutoBtn);

        textModeWhiteBtn = buildTextModeChip("White", () -> selectTextMode(TEXT_MODE_WHITE));
        LinearLayout.LayoutParams whiteLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        whiteLp.rightMargin = dp(6);
        textModeWhiteBtn.setLayoutParams(whiteLp);
        textModeRow.addView(textModeWhiteBtn);

        textModeDarkBtn = buildTextModeChip("Dark", () -> selectTextMode(TEXT_MODE_DARK));
        LinearLayout.LayoutParams darkLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        darkLp.rightMargin = dp(6);
        textModeDarkBtn.setLayoutParams(darkLp);
        textModeRow.addView(textModeDarkBtn);

        textModeCustomBtn = new LinearLayout(getContext());
        textModeCustomBtn.setOrientation(LinearLayout.HORIZONTAL);
        textModeCustomBtn.setGravity(Gravity.CENTER);
        textModeCustomBtn.setMinimumHeight(dp(42));
        textModeCustomBtn.setPadding(dp(8), dp(7), dp(8), dp(7));
        textModeCustomBtn.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.15f));
        textModeCustomBtn.setOnClickListener(v -> selectTextMode(TEXT_MODE_CUSTOM));

        textModeCustomDot = new View(getContext());
        LinearLayout.LayoutParams cDotLp = new LinearLayout.LayoutParams(dp(10), dp(10));
        cDotLp.rightMargin = dp(5);
        textModeCustomDot.setLayoutParams(cDotLp);
        textModeCustomBtn.addView(textModeCustomDot);

        textModeCustomLabel = new TextView(getContext());
        textModeCustomLabel.setText("Custom");
        textModeCustomLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        textModeCustomLabel.setTypeface(fontBold);
        textModeCustomBtn.addView(textModeCustomLabel);
        textModeRow.addView(textModeCustomBtn);

        panel.addView(textModeRow);
        return panel;
    }

    private StopChipViews buildStopChip(String label, Runnable onClick) {
        LinearLayout chip = new LinearLayout(getContext());
        chip.setOrientation(LinearLayout.HORIZONTAL);
        chip.setGravity(Gravity.CENTER_VERTICAL);
        chip.setMinimumHeight(dp(42));
        chip.setContentDescription(label + " gradient color stop");
        chip.setPadding(dp(9), dp(7), dp(9), dp(7));
        chip.setOnClickListener(v -> onClick.run());

        View dot = new View(getContext());
        LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(dp(16), dp(16));
        dotLp.rightMargin = dp(7);
        dot.setLayoutParams(dotLp);
        chip.addView(dot);

        LinearLayout textCol = new LinearLayout(getContext());
        textCol.setOrientation(LinearLayout.VERTICAL);
        textCol.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView titleView = new TextView(getContext());
        titleView.setText(label);
        titleView.setTextColor(COLOR_WHITE_60);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
        titleView.setTypeface(fontBold);
        titleView.setSingleLine(true);
        textCol.addView(titleView);

        TextView hexView = new TextView(getContext());
        hexView.setTextColor(COLOR_WHITE);
        hexView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        hexView.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        hexView.setSingleLine(true);
        textCol.addView(hexView);

        chip.addView(textCol);
        return new StopChipViews(chip, dot, titleView, hexView);
    }

    private TextView buildToolbarButton(String label, Runnable action) {
        TextView btn = new TextView(getContext());
        btn.setText(label);
        btn.setMinimumHeight(dp(40));
        btn.setTextColor(COLOR_WHITE);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        btn.setTypeface(fontMedium);
        btn.setGravity(Gravity.CENTER);
        btn.setSingleLine(true);
        btn.setPadding(dp(10), dp(7), dp(10), dp(7));
        btn.setBackground(buildSubCardBackground());
        btn.setOnClickListener(v -> action.run());
        return btn;
    }

    private TextView buildTextModeChip(String label, Runnable action) {
        TextView chip = new TextView(getContext());
        chip.setText(label);
        chip.setMinimumHeight(dp(42));
        chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        chip.setTypeface(fontBold);
        chip.setGravity(Gravity.CENTER);
        chip.setSingleLine(true);
        chip.setPadding(dp(8), dp(7), dp(8), dp(7));
        chip.setOnClickListener(v -> action.run());
        return chip;
    }

    private View buildCtaRow() {
        LinearLayout row = new LinearLayout(getContext());
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rowLp.topMargin = dp(14);
        row.setLayoutParams(rowLp);

        cancelEditBtn = new TextView(getContext());
        cancelEditBtn.setText("Cancel");
        cancelEditBtn.setMinimumHeight(dp(46));
        cancelEditBtn.setTextColor(COLOR_WHITE_60);
        cancelEditBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        cancelEditBtn.setTypeface(fontBold);
        cancelEditBtn.setGravity(Gravity.CENTER);
        cancelEditBtn.setPadding(dp(16), dp(11), dp(16), dp(11));
        GradientDrawable cancelBg = new GradientDrawable();
        cancelBg.setColor(COLOR_SUBCARD_BG);
        cancelBg.setCornerRadius(dp(14));
        cancelBg.setStroke(dp(1), COLOR_WHITE_08);
        cancelEditBtn.setBackground(cancelBg);
        LinearLayout.LayoutParams cancelLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cancelLp.rightMargin = dp(8);
        cancelEditBtn.setLayoutParams(cancelLp);
        cancelEditBtn.setVisibility(View.GONE);
        cancelEditBtn.setOnClickListener(v -> cancelEditMode());
        row.addView(cancelEditBtn);

        primaryCtaBtn = new TextView(getContext());
        primaryCtaBtn.setText("+ Add card");
        primaryCtaBtn.setMinimumHeight(dp(46));
        primaryCtaBtn.setTextColor(COLOR_ON_GOLD);
        primaryCtaBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        primaryCtaBtn.setTypeface(fontBold);
        primaryCtaBtn.setGravity(Gravity.CENTER);
        primaryCtaBtn.setPadding(dp(16), dp(11), dp(16), dp(11));
        GradientDrawable addBg = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{COLOR_GOLD_LIGHT, COLOR_GOLD}
        );
        addBg.setCornerRadius(dp(14));
        primaryCtaBtn.setBackground(addBg);
        primaryCtaBtn.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        primaryCtaBtn.setOnClickListener(v -> saveOrAddCurrentCard());
        row.addView(primaryCtaBtn);

        return row;
    }

    private EditText buildInput(String hint, int maxLength) {
        EditText et = new EditText(getContext());
        et.setHint(hint);
        et.setMinimumHeight(dp(42));
        et.setHintTextColor(COLOR_WHITE_50);
        et.setTextColor(COLOR_WHITE);
        et.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        et.setTypeface(fontMedium);
        et.setSingleLine(true);
        et.setFilters(new InputFilter[]{new InputFilter.LengthFilter(maxLength)});
        et.setPadding(dp(12), dp(10), dp(12), dp(10));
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
        if (active) {
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(COLOR_CARD_BG);
            bg.setCornerRadius(dp(10));
            bg.setStroke(dp(1), COLOR_GOLD_STROKE);
            btn.setBackground(bg);
            btn.setTextColor(COLOR_GOLD_LIGHT);
        } else {
            btn.setBackground(null);
            btn.setTextColor(COLOR_WHITE_60);
        }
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
            midColor = LocketCaptionPresets.parseCssColorInt(
                    p.midHex, interpolateColor(topColor, bottomColor));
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

        topColor = Color.HSVToColor(0xFF, new float[]{baseHue, satA, valA});
        if (hasMidStop) {
            float midHue = wrapHue(baseHue + dir * spread);
            float botHue = wrapHue(baseHue + dir * spread * 2f);
            midColor = Color.HSVToColor(0xFF, new float[]{midHue, (satA + satB) * 0.5f, 0.85f});
            bottomColor = Color.HSVToColor(0xFF, new float[]{botHue, satB, valB});
        } else {
            float botHue = wrapHue(baseHue + dir * spread);
            bottomColor = Color.HSVToColor(0xFF, new float[]{botHue, satB, valB});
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
        for (int i = 0; i < presetChipViews.size(); i++) {
            GradientPreset p = PRESETS[i];
            int[] cols = p.midHex.isEmpty()
                    ? new int[]{
                    LocketCaptionPresets.parseCssColorInt(p.fromHex, 0xFF232526),
                    LocketCaptionPresets.parseCssColorInt(p.toHex, 0xFF414345)
            }
                    : new int[]{
                    LocketCaptionPresets.parseCssColorInt(p.fromHex, 0xFF232526),
                    LocketCaptionPresets.parseCssColorInt(p.midHex, 0xFF7B2FF7),
                    LocketCaptionPresets.parseCssColorInt(p.toHex, 0xFF414345)
            };
            GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, cols);
            bg.setCornerRadius(dp(14));
            if (i == selectedPresetIndex) {
                bg.setStroke(dp(2), COLOR_WHITE);
            } else {
                bg.setStroke(dp(1), 0x1AFFFFFF);
            }
            presetChipViews.get(i).setBackground(bg);
        }
    }

    private void refreshCustomControls() {
        midStopChip.root.setVisibility(hasMidStop ? View.VISIBLE : View.GONE);
        toggleMidBtn.setText(hasMidStop ? "Remove mid" : "+ 3rd stop");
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
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(active ? COLOR_GOLD_TINT : COLOR_SUBCARD_BG);
        bg.setCornerRadius(dp(12));
        bg.setStroke(dp(active ? 2 : 1), active ? COLOR_GOLD : COLOR_WHITE_08);
        chip.root.setBackground(bg);

        GradientDrawable dotBg = new GradientDrawable();
        dotBg.setShape(GradientDrawable.OVAL);
        dotBg.setColor(color);
        dotBg.setStroke(dp(1), COLOR_WHITE_20);
        chip.colorDot.setBackground(dotBg);

        chip.titleView.setTextColor(active ? COLOR_GOLD_LIGHT : COLOR_WHITE_60);
        chip.hexView.setText(HsvColorPickerView.formatHexRgb(color));
    }

    private void refreshTextModeChips() {
        styleTextModeChip(textModeAutoBtn, textMode == TEXT_MODE_AUTO);
        styleTextModeChip(textModeWhiteBtn, textMode == TEXT_MODE_WHITE);
        styleTextModeChip(textModeDarkBtn, textMode == TEXT_MODE_DARK);

        boolean customSelected = (textMode == TEXT_MODE_CUSTOM);
        boolean editingTextColor = (activeTarget == TARGET_TEXT);
        GradientDrawable cBg = new GradientDrawable();
        cBg.setColor(customSelected ? COLOR_GOLD_TINT : COLOR_SUBCARD_BG);
        cBg.setCornerRadius(dp(10));
        cBg.setStroke(
                dp(editingTextColor ? 2 : 1),
                customSelected ? COLOR_GOLD_STROKE : COLOR_WHITE_08
        );
        textModeCustomBtn.setBackground(cBg);
        textModeCustomLabel.setTextColor(customSelected ? COLOR_GOLD_LIGHT : COLOR_WHITE_60);

        GradientDrawable dotBg = new GradientDrawable();
        dotBg.setShape(GradientDrawable.OVAL);
        dotBg.setColor(customTextColor);
        dotBg.setStroke(dp(1), COLOR_WHITE_20);
        textModeCustomDot.setBackground(dotBg);
    }

    private void styleTextModeChip(TextView chip, boolean active) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(active ? COLOR_GOLD_TINT : COLOR_SUBCARD_BG);
        bg.setCornerRadius(dp(10));
        bg.setStroke(dp(1), active ? COLOR_GOLD_STROKE : COLOR_WHITE_08);
        chip.setBackground(bg);
        chip.setTextColor(active ? COLOR_GOLD_LIGHT : COLOR_WHITE_60);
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
        charCountView.setTextColor(len >= LocketCaptionPresets.MAX_TEXT_LENGTH - 6
                ? COLOR_GOLD
                : COLOR_WHITE_50);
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
        return "SAVED CARDS \u00B7 " + cards.size() + " / " + MAX_CUSTOM_CARDS;
    }

    private void updateEditingChrome() {
        boolean isEditing = editingIndex >= 0 && editingIndex < cards.size();
        if (editingBannerPill != null) {
            editingBannerPill.setVisibility(isEditing ? View.VISIBLE : View.GONE);
        }
        if (editingBannerLabel != null && isEditing) {
            editingBannerLabel.setText("Editing #" + (editingIndex + 1) + " \u00B7 Cancel");
        }
        if (cancelEditBtn != null) {
            cancelEditBtn.setVisibility(isEditing ? View.VISIBLE : View.GONE);
        }
        if (primaryCtaBtn != null) {
            primaryCtaBtn.setText(isEditing ? "Save changes" : "+ Add card");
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
        String fromHex = HsvColorPickerView.formatHexRgb(topColor);
        String midHex = hasMidStop ? HsvColorPickerView.formatHexRgb(midColor) : "";
        String toHex = HsvColorPickerView.formatHexRgb(bottomColor);
        if (textMode == TEXT_MODE_WHITE) {
            return LocketCaptionPresets.DEFAULT_TEXT_COLOR;
        }
        if (textMode == TEXT_MODE_DARK) {
            return LocketCaptionPresets.AUTO_DARK_TEXT_COLOR;
        }
        if (textMode == TEXT_MODE_CUSTOM) {
            return HsvColorPickerView.formatHexRgb(customTextColor) + "E6";
        }
        return LocketCaptionPresets.pickAutoTextColor(fromHex, midHex, toHex);
    }

    private int[] resolveActiveGradientColors() {
        return hasMidStop
                ? new int[]{topColor, midColor, bottomColor}
                : new int[]{topColor, bottomColor};
    }

    private void refreshNoEmojiChipState(boolean active) {
        if (noEmojiChip == null || Boolean.valueOf(active).equals(lastNoEmojiChipActive)) {
            return;
        }
        lastNoEmojiChipActive = active;
        if (active) {
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(COLOR_GOLD_TINT);
            bg.setCornerRadius(dp(10));
            bg.setStroke(dp(1), COLOR_GOLD_STROKE);
            noEmojiChip.setBackground(bg);
            noEmojiChip.setTextColor(COLOR_GOLD_LIGHT);
        } else {
            noEmojiChip.setBackground(buildChipBackground());
            noEmojiChip.setTextColor(COLOR_WHITE_60);
        }
    }

    private static String formatCardPillText(String emoji, String text) {
        return (emoji == null || emoji.isEmpty()) ? text : (emoji + "  " + text);
    }

    private void updatePreview() {
        String emoji = sanitizeField(
                emojiInput.getText() == null ? "" : emojiInput.getText().toString());
        refreshNoEmojiChipState(emoji.isEmpty());
        String text = sanitizeField(
                textInput.getText() == null ? "" : textInput.getText().toString());
        if (text.isEmpty()) {
            text = "Your custom caption";
        }
        int[] gradientColors = resolveActiveGradientColors();
        String textColorHex = resolveActiveTextColorHex();
        int textColorInt = LocketCaptionPresets.parseCssColorInt(textColorHex, COLOR_WHITE);

        previewPill.setText(formatCardPillText(emoji, text));
        previewPill.setTextColor(textColorInt);
        GradientDrawable bg = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                gradientColors
        );
        bg.setCornerRadius(dp(24));
        previewPill.setBackground(bg);

        if (stageGlowView != null) {
            stageGlowView.setGlowColors(topColor, bottomColor);
        }
        if (stageStopBadge != null) {
            stageStopBadge.setText(hasMidStop ? "3-stop vertical" : "2-stop vertical");
        }
    }

    private void saveOrAddCurrentCard() {
        boolean isEditing = editingIndex >= 0 && editingIndex < cards.size();
        if (!isEditing && cards.size() >= MAX_CUSTOM_CARDS) {
            Toast.makeText(
                    hostActivity,
                    "Maximum 16 custom caption cards",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }
        String text = sanitizeField(
                textInput.getText() == null ? "" : textInput.getText().toString());
        if (text.isEmpty()) {
            Toast.makeText(
                    hostActivity,
                    "Please enter caption text",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }
        String emoji = sanitizeField(
                emojiInput.getText() == null ? "" : emojiInput.getText().toString());
        String fromHex = HsvColorPickerView.formatHexRgb(topColor);
        String midHex = hasMidStop ? HsvColorPickerView.formatHexRgb(midColor) : "";
        String toHex = HsvColorPickerView.formatHexRgb(bottomColor);
        String textColorHex = resolveActiveTextColorHex();

        LocketCaptionPresets.CustomCard built = new LocketCaptionPresets.CustomCard(
                emoji, text, fromHex, midHex, toHex, textColorHex);
        if (built.text.isEmpty()) {
            Toast.makeText(
                    hostActivity,
                    "Please enter caption text",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }
        if (isEditing) {
            cards.set(editingIndex, built);
            editingIndex = -1;
        } else {
            cards.add(built);
        }
        textInput.setText("");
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
            midColor = LocketCaptionPresets.parseCssColorInt(
                    card.midHex, interpolateColor(topColor, bottomColor));
        }

        String autoHex = LocketCaptionPresets.pickAutoTextColor(
                card.fromHex, card.midHex, card.toHex);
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
        if (fromIdx < 0 || fromIdx >= cards.size()
                || toIdx < 0 || toIdx >= cards.size() || fromIdx == toIdx) {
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

    private void deleteCard(int idx) {
        if (idx < 0 || idx >= cards.size()) {
            return;
        }
        cards.remove(idx);
        if (editingIndex == idx) {
            editingIndex = -1;
            textInput.setText("");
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
        LocketPreferences.flush(hostActivity);
        if (onChanged != null) {
            onChanged.run();
        }
        if (showConfirmation) {
            Toast.makeText(
                    hostActivity,
                    "Saved. Restart Locket to refresh the caption picker.",
                    Toast.LENGTH_SHORT
            ).show();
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
        section.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        section.addView(buildSectionHeader("PATCH PRESETS \u00B7 " + patchPresets.size()));

        LinearLayout card = buildCard();
        card.setPadding(dp(14), dp(12), dp(14), dp(12));
        card.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView note = new TextView(getContext());
        note.setText("Preloaded via patch option (read-only, merged after studio cards up to 16 total).");
        note.setTextColor(COLOR_WHITE_50);
        note.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        note.setTypeface(fontMedium);
        LinearLayout.LayoutParams noteLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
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
            pill.setPadding(dp(14), dp(7), dp(14), dp(7));
            GradientDrawable pbg = new GradientDrawable(
                    GradientDrawable.Orientation.TOP_BOTTOM,
                    preset.toGradientColors()
            );
            pbg.setCornerRadius(dp(18));
            pill.setBackground(pbg);
            LinearLayout.LayoutParams pillLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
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
            empty.setText("No custom cards yet. Design one above and tap + Add card.");
            empty.setTextColor(COLOR_WHITE_50);
            empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            empty.setTypeface(fontMedium);
            empty.setPadding(dp(16), dp(16), dp(16), dp(16));
            empty.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            listContainer.addView(empty);
            return;
        }
        for (int i = 0; i < cards.size(); i++) {
            final int idx = i;
            LocketCaptionPresets.CustomCard card = cards.get(i);
            if (i > 0) {
                View divider = new View(getContext());
                divider.setBackgroundColor(COLOR_WHITE_08);
                LinearLayout.LayoutParams divLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, 1);
                divLp.leftMargin = dp(14);
                divLp.rightMargin = dp(14);
                divider.setLayoutParams(divLp);
                listContainer.addView(divider);
            }

            LinearLayout row = new LinearLayout(getContext());
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(12), dp(8), dp(8), dp(8));
            row.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            FrameLayout pillHolder = new FrameLayout(getContext());
            LinearLayout.LayoutParams holderLp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            holderLp.rightMargin = dp(6);
            pillHolder.setLayoutParams(holderLp);

            TextView pill = new TextView(getContext());
            pill.setText(formatCardPillText(card.emoji, card.text));
            pill.setTextColor(card.toTextColorInt());
            pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            pill.setTypeface(fontBold);
            pill.setSingleLine(true);
            pill.setEllipsize(TextUtils.TruncateAt.END);
            pill.setPadding(dp(14), dp(7), dp(14), dp(7));
            pill.setLayoutParams(new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            GradientDrawable pbg = new GradientDrawable(
                    GradientDrawable.Orientation.TOP_BOTTOM,
                    card.toGradientColors()
            );
            pbg.setCornerRadius(dp(18));
            if (idx == editingIndex) {
                pbg.setStroke(dp(2), COLOR_GOLD);
            }
            pill.setBackground(pbg);
            pill.setOnClickListener(v -> startEditingCard(idx));
            pillHolder.addView(pill);
            row.addView(pillHolder);

            View upBtn = buildCompactActionBtn(
                    "\u2191", COLOR_WHITE, COLOR_WHITE_08,
                    "Move " + card.text + " up");
            if (idx == 0) {
                upBtn.setAlpha(0.28f);
                upBtn.setEnabled(false);
            } else {
                upBtn.setOnClickListener(v -> moveCard(idx, idx - 1));
            }
            row.addView(upBtn);

            View downBtn = buildCompactActionBtn(
                    "\u2193", COLOR_WHITE, COLOR_WHITE_08,
                    "Move " + card.text + " down");
            if (idx == cards.size() - 1) {
                downBtn.setAlpha(0.28f);
                downBtn.setEnabled(false);
            } else {
                downBtn.setOnClickListener(v -> moveCard(idx, idx + 1));
            }
            row.addView(downBtn);

            View delBtn = buildCompactActionBtn(
                    "\u00D7", COLOR_DANGER, COLOR_DANGER_TINT,
                    "Delete " + card.text);
            delBtn.setOnClickListener(v -> deleteCard(idx));
            row.addView(delBtn);

            listContainer.addView(row);
        }
    }

    private View buildCompactActionBtn(String glyph, int textColor, int bgColor, String contentDesc) {
        FrameLayout touchBox = new FrameLayout(getContext());
        int touchSize = dp(44);
        touchBox.setLayoutParams(new LinearLayout.LayoutParams(touchSize, touchSize));
        touchBox.setContentDescription(contentDesc);
        touchBox.setFocusable(true);
        touchBox.setClickable(true);

        TextView btn = new TextView(getContext());
        btn.setText(glyph);
        btn.setTextColor(textColor);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        btn.setTypeface(fontBold);
        btn.setGravity(Gravity.CENTER);
        btn.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(bgColor);
        btn.setBackground(bg);
        int visualSize = dp(30);
        touchBox.addView(btn, new FrameLayout.LayoutParams(visualSize, visualSize, Gravity.CENTER));
        return touchBox;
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

    private static String sanitizeField(String raw) {
        if (raw == null) {
            return "";
        }
        return raw.replace("|", "").replace(";", "").trim();
    }

    /**
     * Subtle ambient radial glow behind the preview caption pill derived from the active stops.
     */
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
            topGlowPaint.setShader(new RadialGradient(
                    w * 0.36f, h * 0.25f, radius,
                    topCenter, 0x00000000,
                    Shader.TileMode.CLAMP
            ));
            bottomGlowPaint.setShader(new RadialGradient(
                    w * 0.66f, h * 0.78f, radius,
                    botCenter, 0x00000000,
                    Shader.TileMode.CLAMP
            ));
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

    /**
     * Self-contained 2D HSV Color Pad, 360-degree Hue Slider, Hex Input & Quick Anchor Palette.
     */
    private static final class HsvColorPickerView extends LinearLayout {

        interface OnColorChangedListener {
            void onColorChanged(int color);
        }

        private static final int[] ANCHOR_COLORS = {
                0xFFFF453A,
                0xFFFF7A00,
                0xFFFFB800,
                0xFFA8FF78,
                0xFF00D2FF,
                0xFF2575FC,
                0xFF7B2FF7,
                0xFFFF2D87,
                0xFFFFFFFF,
                0xFF14161F,
        };

        private static final int[] HUE_SPECTRUM_COLORS = {
                0xFFFF0000,
                0xFFFFFF00,
                0xFF00FF00,
                0xFF00FFFF,
                0xFF0000FF,
                0xFFFF00FF,
                0xFFFF0000,
        };

        private final float density;
        private final float[] hsv = new float[]{14f, 0.82f, 1.0f};
        private final SvPadView svPadView;
        private final HueSliderView hueSliderView;
        private final View previewDot;
        private final EditText hexInput;
        private final View[] anchorDotViews = new View[ANCHOR_COLORS.length];

        private int currentColor = 0xFFFF512F;
        private boolean suppressHexWatcher;
        private OnColorChangedListener listener;

        HsvColorPickerView(Context context, float density, Typeface fontBold) {
            super(context);
            this.density = density;
            setOrientation(VERTICAL);

            svPadView = new SvPadView(context);
            svPadView.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(122)));
            addView(svPadView);

            hueSliderView = new HueSliderView(context);
            LinearLayout.LayoutParams hueLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(26));
            hueLp.topMargin = dp(10);
            hueSliderView.setLayoutParams(hueLp);
            addView(hueSliderView);

            LinearLayout hexRow = new LinearLayout(context);
            hexRow.setOrientation(HORIZONTAL);
            hexRow.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams hexRowLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            hexRowLp.topMargin = dp(10);
            hexRow.setLayoutParams(hexRowLp);

            previewDot = new View(context);
            LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(dp(28), dp(28));
            dotLp.rightMargin = dp(10);
            previewDot.setLayoutParams(dotLp);
            hexRow.addView(previewDot);

            TextView hexLabel = new TextView(context);
            hexLabel.setText("HEX");
            hexLabel.setTextColor(COLOR_WHITE_50);
            hexLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
            hexLabel.setTypeface(fontBold);
            hexLabel.setLetterSpacing(0.08f);
            LinearLayout.LayoutParams hexLabelLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            hexLabelLp.rightMargin = dp(8);
            hexLabel.setLayoutParams(hexLabelLp);
            hexRow.addView(hexLabel);

            hexInput = new EditText(context);
            hexInput.setHint("#FF512F");
            hexInput.setHintTextColor(COLOR_WHITE_50);
            hexInput.setTextColor(COLOR_WHITE);
            hexInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            hexInput.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
            hexInput.setSingleLine(true);
            hexInput.setInputType(InputType.TYPE_CLASS_TEXT
                    | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS
                    | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
            hexInput.setPadding(dp(12), dp(7), dp(12), dp(7));
            GradientDrawable hexBg = new GradientDrawable();
            hexBg.setColor(COLOR_SUBCARD_BG);
            hexBg.setCornerRadius(dp(12));
            hexBg.setStroke(dp(1), COLOR_WHITE_08);
            hexInput.setBackground(hexBg);
            hexInput.setFilters(new InputFilter[]{
                    new UppercaseHexFilter(),
                    new InputFilter.LengthFilter(7),
            });
            hexInput.setLayoutParams(new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            hexInput.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                }

                @Override
                public void afterTextChanged(Editable s) {
                    if (suppressHexWatcher || s == null) {
                        return;
                    }
                    String raw = s.toString().trim();
                    String normalized = raw.startsWith("#") ? raw : ("#" + raw);
                    if (normalized.length() == 7) {
                        int parsed = parseRgbHexOrZero(normalized);
                        if (parsed != 0) {
                            applyColorInternal(parsed, false, true);
                        }
                    }
                }
            });
            hexRow.addView(hexInput);
            addView(hexRow);

            LinearLayout anchorRow = new LinearLayout(context);
            anchorRow.setOrientation(HORIZONTAL);
            anchorRow.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams anchorRowLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            anchorRowLp.topMargin = dp(10);
            anchorRow.setLayoutParams(anchorRowLp);

            int dotSize = dp(24);
            for (int i = 0; i < ANCHOR_COLORS.length; i++) {
                final int anchorColor = ANCHOR_COLORS[i];
                FrameLayout cell = new FrameLayout(context);
                cell.setLayoutParams(new LinearLayout.LayoutParams(0, dp(30), 1f));
                View dot = new View(context);
                FrameLayout.LayoutParams dLp = new FrameLayout.LayoutParams(dotSize, dotSize);
                dLp.gravity = Gravity.CENTER;
                dot.setLayoutParams(dLp);
                cell.setOnClickListener(v -> applyColorInternal(anchorColor, true, true));
                cell.addView(dot);
                anchorDotViews[i] = dot;
                anchorRow.addView(cell);
            }
            addView(anchorRow);

            setColor(currentColor);
        }

        private int dp(float value) {
            return Math.round(value * density);
        }

        void setColor(int color) {
            applyColorInternal(0xFF000000 | (color & 0x00FFFFFF), true, false);
        }

        void setOnColorChangedListener(OnColorChangedListener listener) {
            this.listener = listener;
        }

        static String formatHexRgb(int color) {
            return String.format(Locale.US, "#%06X", color & 0x00FFFFFF);
        }

        private void applyColorInternal(
                int opaqueColor, boolean updateHexText, boolean notifyListener) {
            currentColor = 0xFF000000 | (opaqueColor & 0x00FFFFFF);
            float prevHue = hsv[0];
            Color.colorToHSV(currentColor, hsv);
            if (hsv[1] < 0.001f || hsv[2] < 0.001f) {
                hsv[0] = prevHue;
            }
            svPadView.onHueOrSvChanged();
            hueSliderView.invalidate();
            refreshPreviewDot();
            refreshAnchorDots();
            if (updateHexText) {
                syncHexInputText(formatHexRgb(currentColor));
            }
            if (notifyListener && listener != null) {
                listener.onColorChanged(currentColor);
            }
        }

        private void updateFromHsv(boolean hueChanged) {
            currentColor = Color.HSVToColor(0xFF, hsv);
            if (hueChanged) {
                svPadView.invalidateHueShader();
            }
            svPadView.invalidate();
            hueSliderView.invalidate();
            refreshPreviewDot();
            refreshAnchorDots();
            syncHexInputText(formatHexRgb(currentColor));
            if (listener != null) {
                listener.onColorChanged(currentColor);
            }
        }

        private void syncHexInputText(String hex) {
            if (hexInput == null) {
                return;
            }
            CharSequence existing = hexInput.getText();
            if (existing != null && hex.equals(existing.toString())) {
                return;
            }
            suppressHexWatcher = true;
            try {
                hexInput.setText(hex);
                hexInput.setSelection(hex.length());
            } finally {
                suppressHexWatcher = false;
            }
        }

        private void refreshPreviewDot() {
            GradientDrawable bg = new GradientDrawable();
            bg.setShape(GradientDrawable.OVAL);
            bg.setColor(currentColor);
            bg.setStroke(dp(1), COLOR_WHITE_20);
            previewDot.setBackground(bg);
        }

        private void refreshAnchorDots() {
            int activeRgb = currentColor & 0x00FFFFFF;
            for (int i = 0; i < ANCHOR_COLORS.length; i++) {
                int col = ANCHOR_COLORS[i];
                boolean selected = (col & 0x00FFFFFF) == activeRgb;
                GradientDrawable bg = new GradientDrawable();
                bg.setShape(GradientDrawable.OVAL);
                bg.setColor(col);
                if (selected) {
                    bg.setStroke(dp(2), COLOR_GOLD);
                } else {
                    int strokeColor = col == 0xFF14161F ? 0x4DFFFFFF : 0x26FFFFFF;
                    bg.setStroke(dp(1), strokeColor);
                }
                anchorDotViews[i].setBackground(bg);
            }
        }

        private static int parseRgbHexOrZero(String hex) {
            if (hex == null || hex.length() != 7 || hex.charAt(0) != '#') {
                return 0;
            }
            try {
                return 0xFF000000 | Integer.parseInt(hex.substring(1), 16);
            } catch (NumberFormatException ignored) {
                return 0;
            }
        }

        private static void setParentTouchLock(View view, boolean disallow) {
            ViewParent parent = view.getParent();
            if (parent != null) {
                parent.requestDisallowInterceptTouchEvent(disallow);
            }
        }

        private static final class UppercaseHexFilter implements InputFilter {
            @Override
            public CharSequence filter(
                    CharSequence source,
                    int start,
                    int end,
                    Spanned dest,
                    int dstart,
                    int dend
            ) {
                boolean destAlreadyHasHash = false;
                if (dest != null) {
                    for (int i = 0; i < dstart; i++) {
                        if (dest.charAt(i) == '#') {
                            destAlreadyHasHash = true;
                            break;
                        }
                    }
                    if (!destAlreadyHasHash) {
                        for (int i = dend; i < dest.length(); i++) {
                            if (dest.charAt(i) == '#') {
                                destAlreadyHasHash = true;
                                break;
                            }
                        }
                    }
                }
                StringBuilder out = new StringBuilder(end - start);
                for (int i = start; i < end; i++) {
                    char c = source.charAt(i);
                    if (c == '#' && dstart == 0 && !destAlreadyHasHash && out.length() == 0) {
                        out.append('#');
                    } else if ((c >= '0' && c <= '9')
                            || (c >= 'A' && c <= 'F')
                            || (c >= 'a' && c <= 'f')) {
                        out.append(Character.toUpperCase(c));
                    }
                }
                return out.toString();
            }
        }

        private final class SvPadView extends View {
            private final Paint satPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Paint valPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Paint reticleShadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Paint reticleFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Paint reticleRingPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final RectF padRect = new RectF();
            private final float cornerRadius;
            private final float insetPx;
            private final float reticleRadius;

            private float lastShaderHue = -1f;
            private int lastW = -1;
            private int lastH = -1;

            SvPadView(Context context) {
                super(context);
                this.cornerRadius = dp(14);
                this.insetPx = dp(2);
                this.reticleRadius = dp(9);

                borderPaint.setStyle(Paint.Style.STROKE);
                borderPaint.setStrokeWidth(dp(1));
                borderPaint.setColor(0x28FFFFFF);

                reticleShadowPaint.setStyle(Paint.Style.STROKE);
                reticleShadowPaint.setStrokeWidth(dp(4));
                reticleShadowPaint.setColor(0x80000000);

                reticleFillPaint.setStyle(Paint.Style.FILL);

                reticleRingPaint.setStyle(Paint.Style.STROKE);
                reticleRingPaint.setStrokeWidth(dp(2));
                reticleRingPaint.setColor(Color.WHITE);
            }

            void invalidateHueShader() {
                lastShaderHue = -1f;
            }

            void onHueOrSvChanged() {
                lastShaderHue = -1f;
                invalidate();
            }

            @Override
            protected void onSizeChanged(int w, int h, int oldw, int oldh) {
                super.onSizeChanged(w, h, oldw, oldh);
                padRect.set(
                        insetPx,
                        insetPx,
                        Math.max(insetPx, w - insetPx),
                        Math.max(insetPx, h - insetPx)
                );
                lastW = -1;
                lastH = -1;
                lastShaderHue = -1f;
            }

            private void ensureShaders() {
                int w = getWidth();
                int h = getHeight();
                if (w <= 0 || h <= 0) {
                    return;
                }
                if (w != lastW || h != lastH || Math.abs(hsv[0] - lastShaderHue) > 0.01f) {
                    int hueColor = Color.HSVToColor(0xFF, new float[]{hsv[0], 1f, 1f});
                    satPaint.setShader(new LinearGradient(
                            padRect.left, padRect.top,
                            padRect.right, padRect.top,
                            Color.WHITE, hueColor,
                            Shader.TileMode.CLAMP
                    ));
                    lastShaderHue = hsv[0];
                }
                if (w != lastW || h != lastH) {
                    valPaint.setShader(new LinearGradient(
                            padRect.left, padRect.top,
                            padRect.left, padRect.bottom,
                            Color.TRANSPARENT, Color.BLACK,
                            Shader.TileMode.CLAMP
                    ));
                    lastW = w;
                    lastH = h;
                }
            }

            @Override
            protected void onDraw(Canvas canvas) {
                super.onDraw(canvas);
                if (padRect.width() <= 0f || padRect.height() <= 0f) {
                    return;
                }
                ensureShaders();

                canvas.drawRoundRect(padRect, cornerRadius, cornerRadius, satPaint);
                canvas.drawRoundRect(padRect, cornerRadius, cornerRadius, valPaint);
                canvas.drawRoundRect(padRect, cornerRadius, cornerRadius, borderPaint);

                float cx = padRect.left + hsv[1] * padRect.width();
                float cy = padRect.top + (1f - hsv[2]) * padRect.height();
                float minX = padRect.left + reticleRadius * 0.65f;
                float maxX = padRect.right - reticleRadius * 0.65f;
                float minY = padRect.top + reticleRadius * 0.65f;
                float maxY = padRect.bottom - reticleRadius * 0.65f;
                float drawX = Math.max(minX, Math.min(maxX, cx));
                float drawY = Math.max(minY, Math.min(maxY, cy));

                reticleFillPaint.setColor(currentColor);
                canvas.drawCircle(drawX, drawY, reticleRadius, reticleShadowPaint);
                canvas.drawCircle(drawX, drawY, reticleRadius - dp(1), reticleFillPaint);
                canvas.drawCircle(drawX, drawY, reticleRadius - dp(1), reticleRingPaint);
            }

            @Override
            public boolean onTouchEvent(MotionEvent event) {
                if (event == null || padRect.width() <= 0f || padRect.height() <= 0f) {
                    return false;
                }
                int action = event.getActionMasked();
                if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_MOVE) {
                    setParentTouchLock(this, true);
                    float sat = (event.getX() - padRect.left) / padRect.width();
                    float val = 1f - ((event.getY() - padRect.top) / padRect.height());
                    hsv[1] = Math.max(0f, Math.min(1f, sat));
                    hsv[2] = Math.max(0f, Math.min(1f, val));
                    updateFromHsv(false);
                    return true;
                }
                if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    setParentTouchLock(this, false);
                    if (action == MotionEvent.ACTION_UP) {
                        performClick();
                    }
                    return true;
                }
                return super.onTouchEvent(event);
            }

            @Override
            public boolean performClick() {
                super.performClick();
                return true;
            }
        }

        private final class HueSliderView extends View {
            private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Paint thumbShadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Paint thumbFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Paint thumbRingPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final RectF trackRect = new RectF();
            private final float thumbRadius;
            private final float trackHeight;

            HueSliderView(Context context) {
                super(context);
                this.thumbRadius = dp(10);
                this.trackHeight = dp(14);

                borderPaint.setStyle(Paint.Style.STROKE);
                borderPaint.setStrokeWidth(dp(1));
                borderPaint.setColor(0x24FFFFFF);

                thumbShadowPaint.setStyle(Paint.Style.STROKE);
                thumbShadowPaint.setStrokeWidth(dp(3));
                thumbShadowPaint.setColor(0x70000000);

                thumbFillPaint.setStyle(Paint.Style.FILL);

                thumbRingPaint.setStyle(Paint.Style.STROKE);
                thumbRingPaint.setStrokeWidth(dp(2));
                thumbRingPaint.setColor(Color.WHITE);
            }

            @Override
            protected void onSizeChanged(int w, int h, int oldw, int oldh) {
                super.onSizeChanged(w, h, oldw, oldh);
                float left = thumbRadius;
                float right = Math.max(left + 1f, w - thumbRadius);
                float top = (h - trackHeight) * 0.5f;
                float bottom = top + trackHeight;
                trackRect.set(left, top, right, bottom);
                trackPaint.setShader(new LinearGradient(
                        left, top,
                        right, top,
                        HUE_SPECTRUM_COLORS,
                        null,
                        Shader.TileMode.CLAMP
                ));
            }

            @Override
            protected void onDraw(Canvas canvas) {
                super.onDraw(canvas);
                if (trackRect.width() <= 0f) {
                    return;
                }
                float radius = trackHeight * 0.5f;
                canvas.drawRoundRect(trackRect, radius, radius, trackPaint);
                canvas.drawRoundRect(trackRect, radius, radius, borderPaint);

                float frac = Math.max(0f, Math.min(1f, hsv[0] / 360f));
                float cx = trackRect.left + frac * trackRect.width();
                float cy = trackRect.centerY();
                int pureHue = Color.HSVToColor(0xFF, new float[]{hsv[0], 1f, 1f});

                thumbFillPaint.setColor(pureHue);
                canvas.drawCircle(cx, cy, thumbRadius, thumbShadowPaint);
                canvas.drawCircle(cx, cy, thumbRadius - dp(1), thumbFillPaint);
                canvas.drawCircle(cx, cy, thumbRadius - dp(1), thumbRingPaint);
            }

            @Override
            public boolean onTouchEvent(MotionEvent event) {
                if (event == null || trackRect.width() <= 0f) {
                    return false;
                }
                int action = event.getActionMasked();
                if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_MOVE) {
                    setParentTouchLock(this, true);
                    float frac = (event.getX() - trackRect.left) / trackRect.width();
                    float clamped = Math.max(0f, Math.min(1f, frac));
                    hsv[0] = clamped * 360f;
                    if (hsv[0] >= 360f) {
                        hsv[0] = 359.5f;
                    }
                    updateFromHsv(true);
                    return true;
                }
                if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    setParentTouchLock(this, false);
                    if (action == MotionEvent.ACTION_UP) {
                        performClick();
                    }
                    return true;
                }
                return super.onTouchEvent(event);
            }

            @Override
            public boolean performClick() {
                super.performClick();
                return true;
            }
        }
    }
}
