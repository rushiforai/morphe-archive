// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketCustomCaptionsDialog.java
// Java / Android API 26+ / Custom Caption Studio with 2/3-stop HSV Gradient Builder & Instant Live Reload

package io.github.ryuuseiakira.locket.extension;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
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
import java.util.Random;

/**
 * Native Locket-styled bottom-sheet Studio allowing users to design, edit, reorder, and delete
 * up to 16 custom emoji + 2/3-stop vertical gradient caption cards with WCAG auto-contrast or
 * custom text colors and instant zero-restart live apply into Locket's {@code useOverlays} hook.
 *
 * <p>Adapted from {@code k4z3x0r/kazexor-patches} (GPL-3.0).
 */
@SuppressWarnings("unused")
final class LocketCustomCaptionsDialog extends Dialog {

    private static final int MAX_CUSTOM_CARDS = LocketCaptionPresets.MAX_CUSTOM_CARDS;
    private static final int STAGE_BG_COLOR = 0xFF101114;
    private static final int SEGMENT_TRACK_BG = 0xFF141416;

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

    private static WeakReference<LocketCustomCaptionsDialog> activeDialogRef;

    private final Activity hostActivity;
    private final LocketTheme theme;
    private final LocketSheetComponents ui;
    private final Runnable onChanged;
    private final List<LocketCaptionPresets.CustomCard> cards;
    private final Random random = new Random();

    // Window / sheet refs
    private View backdropView;
    private View sheetContainer;
    private ScrollView mainScrollView;
    private float dragStartRawY;
    private boolean isDraggingSheet;

    // Header & status views
    private TextView liveBadgePill;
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
    private LocketColorPickerView colorPicker;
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

    /** Static launcher without change callback. */
    public static void show(Activity activity) {
        show(activity, null);
    }

    /** Static launcher with single-instance guard and optional change callback. */
    public static void show(Activity activity, Runnable onChanged) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        LocketCustomCaptionsDialog existing = activeDialogRef != null ? activeDialogRef.get() : null;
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
        new LocketCustomCaptionsDialog(activity, new LocketTheme(activity), onChanged).show();
    }

    LocketCustomCaptionsDialog(Activity activity, LocketTheme theme) {
        this(activity, theme, null);
    }

    LocketCustomCaptionsDialog(Activity activity, LocketTheme theme, Runnable onChanged) {
        super(activity, android.R.style.Theme_Translucent_NoTitleBar);
        this.hostActivity = activity;
        this.theme = theme != null ? theme : new LocketTheme(activity);
        this.ui = new LocketSheetComponents(this.theme);
        this.onChanged = onChanged;
        this.cards = new ArrayList<>(LocketCaptionPresets.parseCustomCards(
                LocketPatchesSettings.getCustomCaptionsSpec()));
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setCanceledOnTouchOutside(true);
        buildUi();
    }

    @Override
    public void show() {
        if (hostActivity == null || hostActivity.isFinishing() || hostActivity.isDestroyed()) {
            return;
        }
        try {
            super.show();
            activeDialogRef = new WeakReference<>(this);
            LocketLifecycle.registerDialog(this);
        } catch (RuntimeException ex) {
            LocketPatchesLogger.warn("Captions", "Failed to show Custom Caption Studio: " + ex.getMessage());
        }
    }

    @Override
    public void dismiss() {
        LocketCustomCaptionsDialog cur = activeDialogRef != null ? activeDialogRef.get() : null;
        if (cur == this) {
            activeDialogRef = null;
        }
        LocketLifecycle.unregisterDialog(this);
        try {
            if (isShowing()) {
                super.dismiss();
            }
        } catch (RuntimeException ignored) {
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        LocketSheetComponents.applyEdgeToEdgeDialogWindow(getWindow(), true);
        LocketSheetComponents.applyBottomSheetWindowInsets(
                backdropView, sheetContainer, theme.dp(36), theme.dp(12), true);
        LocketSheetComponents.animateSheetEntrance(sheetContainer, theme.dp(48), 190L);
    }

    private void buildUi() {
        FrameLayout backdrop = new FrameLayout(hostActivity);
        backdrop.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        backdrop.setOnClickListener(v -> dismiss());
        this.backdropView = backdrop;

        LinearLayout sheet = new LinearLayout(hostActivity);
        sheet.setOrientation(LinearLayout.VERTICAL);
        sheet.setClickable(true);
        sheet.setBackground(theme.buildSheetBackground());
        FrameLayout.LayoutParams sheetLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        sheetLp.gravity = Gravity.BOTTOM;
        sheetLp.topMargin = theme.dp(56);
        sheet.setLayoutParams(sheetLp);
        this.sheetContainer = sheet;

        // Drag handle (grabber + header)
        LinearLayout dragHandle = new LinearLayout(hostActivity);
        dragHandle.setOrientation(LinearLayout.VERTICAL);
        dragHandle.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        View grabber = ui.buildGrabber();
        grabber.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        dragHandle.addView(grabber);
        dragHandle.addView(buildHeader());
        attachSwipeToDismiss(dragHandle);
        sheet.addView(dragHandle);

        // Optional inline amber enable bar if UNLOCK_OVERLAYS or CUSTOM_CAPTION_PRESETS is OFF
        disabledWarningBar = buildDisabledWarningBar();
        sheet.addView(disabledWarningBar);

        // Main scroll content
        ScrollView scroll = new ScrollView(hostActivity);
        scroll.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        scroll.setVerticalScrollBarEnabled(false);
        this.mainScrollView = scroll;

        LinearLayout content = new LinearLayout(hostActivity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(theme.dp(16), theme.dp(4), theme.dp(16), theme.dp(28));
        content.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // 1. Hero Live Preview Stage
        content.addView(buildPreviewStage());

        // 2. Studio Composer Card (Inputs + Emoji Strip + Segmented Gradient Studio + CTA)
        LinearLayout composer = ui.buildCard();
        composer.setPadding(theme.dp(14), theme.dp(14), theme.dp(14), theme.dp(14));
        LinearLayout.LayoutParams composerLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        composerLp.topMargin = theme.dp(12);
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
        listContainer = ui.buildCard();
        listContainer.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        savedSectionHeader = ui.addSection(content, buildSavedHeaderText(), listContainer);

        scroll.addView(content);
        sheet.addView(scroll);
        backdrop.addView(sheet);
        setContentView(backdrop);

        // Initialize state
        applyPresetSelection(0, false);
        refreshWarningBarVisibility();
        switchTab(TAB_PRESETS);
        updateEditingChrome();
        updateHeaderCounts();
        updatePreview();
        rebuildCardsList();
    }

    private View buildHeader() {
        LinearLayout header = new LinearLayout(hostActivity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(theme.dp(20), theme.dp(8), theme.dp(16), theme.dp(10));
        header.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView title = new TextView(hostActivity);
        title.setText("Custom Caption Studio");
        title.setTextColor(LocketTheme.COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18.5f);
        title.setTypeface(theme.fontBold);
        title.setSingleLine(true);
        title.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        titleLp.rightMargin = theme.dp(8);
        title.setLayoutParams(titleLp);
        header.addView(title);

        boolean liveReady = LocketCaptionPresets.isLiveReloadAvailable();
        liveBadgePill = ui.buildPill(
                liveReady ? "\u25CF LIVE" : "SAVED",
                liveReady ? LocketTheme.COLOR_LIVE_BG : LocketTheme.COLOR_WHITE_08,
                liveReady ? LocketTheme.COLOR_LIVE_TEXT : LocketTheme.COLOR_WHITE_60
        );
        LinearLayout.LayoutParams liveLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        liveLp.rightMargin = theme.dp(6);
        liveBadgePill.setLayoutParams(liveLp);
        header.addView(liveBadgePill);

        countBadgePill = ui.buildPill(
                cards.size() + " / " + MAX_CUSTOM_CARDS,
                LocketTheme.COLOR_GOLD_TINT,
                LocketTheme.COLOR_GOLD
        );
        LinearLayout.LayoutParams countLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        countLp.rightMargin = theme.dp(8);
        countBadgePill.setLayoutParams(countLp);
        header.addView(countBadgePill);

        View closeBtn = ui.buildCloseButton("Close Custom Caption Studio", this::dismiss);
        header.addView(closeBtn);
        return header;
    }

    private View buildDisabledWarningBar() {
        LinearLayout bar = new LinearLayout(hostActivity);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(theme.dp(14), theme.dp(9), theme.dp(10), theme.dp(9));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(LocketTheme.COLOR_GOLD_BANNER);
        bg.setCornerRadius(theme.dp(14));
        bg.setStroke(theme.dp(1), LocketTheme.COLOR_GOLD_STROKE);
        bar.setBackground(bg);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.leftMargin = theme.dp(16);
        lp.rightMargin = theme.dp(16);
        lp.bottomMargin = theme.dp(8);
        bar.setLayoutParams(lp);
        bar.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);

        TextView msg = new TextView(hostActivity);
        msg.setText("Custom captions are OFF");
        msg.setTextColor(LocketTheme.COLOR_GOLD_LIGHT);
        msg.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        msg.setTypeface(theme.fontSemibold);
        msg.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        bar.addView(msg);

        TextView enableBtn = new TextView(hostActivity);
        enableBtn.setText("Enable");
        enableBtn.setGravity(Gravity.CENTER);
        enableBtn.setMinimumHeight(theme.dp(44));
        enableBtn.setTextColor(LocketTheme.COLOR_SHEET_BG);
        enableBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        enableBtn.setTypeface(theme.fontBold);
        enableBtn.setPadding(theme.dp(14), theme.dp(6), theme.dp(14), theme.dp(6));
        GradientDrawable btnBg = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{LocketTheme.COLOR_GOLD_LIGHT, LocketTheme.COLOR_GOLD}
        );
        btnBg.setCornerRadius(theme.dp(14));
        enableBtn.setBackground(btnBg);
        enableBtn.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        enableBtn.setOnClickListener(v -> {
            LocketPatchesSettings.setEnabled(hostActivity, LocketPatchFeature.UNLOCK_OVERLAYS, true);
            LocketPatchesSettings.setOptionBoolean(hostActivity, LocketPatchOption.CUSTOM_CAPTION_PRESETS, true);
            boolean live = LocketCaptionPresets.pushLiveOverlayItemsToJs();
            if (!live) {
                LocketPatchesSettings.markPendingRestart();
            }
            refreshWarningBarVisibility();
            if (onChanged != null) {
                onChanged.run();
            }
            Toast.makeText(
                    hostActivity,
                    live ? "Custom captions enabled live" : "Custom captions enabled",
                    Toast.LENGTH_SHORT
            ).show();
        });
        bar.addView(enableBtn);
        return bar;
    }

    private View buildPreviewStage() {
        FrameLayout stage = new FrameLayout(hostActivity);
        stage.setMinimumHeight(theme.dp(132));
        GradientDrawable stageBg = new GradientDrawable();
        stageBg.setColor(STAGE_BG_COLOR);
        stageBg.setCornerRadius(theme.dp(20));
        stageBg.setStroke(theme.dp(1), 0x1AFFFFFF);
        stage.setBackground(stageBg);
        stage.setClipToOutline(true);
        stage.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, theme.dp(132)));

        stageGlowView = new AmbientGlowView(hostActivity);
        stageGlowView.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        stage.addView(stageGlowView);

        // Editing indicator pill (top-left of stage, visible only when editingIndex >= 0)
        LinearLayout editPill = new LinearLayout(hostActivity);
        editPill.setOrientation(LinearLayout.HORIZONTAL);
        editPill.setGravity(Gravity.CENTER_VERTICAL);
        editPill.setPadding(theme.dp(10), theme.dp(4), theme.dp(10), theme.dp(4));
        GradientDrawable editBg = new GradientDrawable();
        editBg.setColor(LocketTheme.COLOR_GOLD_BANNER);
        editBg.setCornerRadius(theme.dp(12));
        editBg.setStroke(theme.dp(1), LocketTheme.COLOR_GOLD_STROKE);
        editPill.setBackground(editBg);
        FrameLayout.LayoutParams editLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        editLp.gravity = Gravity.TOP | Gravity.START;
        editLp.leftMargin = theme.dp(12);
        editLp.topMargin = theme.dp(10);
        editPill.setLayoutParams(editLp);
        editPill.setOnClickListener(v -> cancelEditMode());

        editingBannerLabel = new TextView(hostActivity);
        editingBannerLabel.setTextColor(LocketTheme.COLOR_GOLD_LIGHT);
        editingBannerLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        editingBannerLabel.setTypeface(theme.fontBold);
        editingBannerLabel.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        editPill.addView(editingBannerLabel);
        editPill.setVisibility(View.GONE);
        editingBannerPill = editPill;
        stage.addView(editPill);

        // Centered Hero Live Caption Pill (true TOP_BOTTOM 2/3-stop gradient + live textColorHex)
        previewPill = new TextView(hostActivity);
        previewPill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        previewPill.setTypeface(theme.fontBold);
        previewPill.setSingleLine(true);
        previewPill.setEllipsize(TextUtils.TruncateAt.END);
        previewPill.setMaxWidth(theme.dp(290));
        previewPill.setPadding(theme.dp(20), theme.dp(10), theme.dp(20), theme.dp(10));
        previewPill.setElevation(theme.dp(8));
        FrameLayout.LayoutParams pillLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pillLp.gravity = Gravity.CENTER;
        previewPill.setLayoutParams(pillLp);
        stage.addView(previewPill);

        // Subtle stop count badge (bottom-right)
        stageStopBadge = new TextView(hostActivity);
        stageStopBadge.setTextColor(0x88FFFFFF);
        stageStopBadge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
        stageStopBadge.setTypeface(theme.fontSemibold);
        FrameLayout.LayoutParams badgeLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        badgeLp.gravity = Gravity.BOTTOM | Gravity.END;
        badgeLp.rightMargin = theme.dp(12);
        badgeLp.bottomMargin = theme.dp(9);
        stageStopBadge.setLayoutParams(badgeLp);
        stage.addView(stageStopBadge);

        return stage;
    }

    private View buildInputRow() {
        LinearLayout row = new LinearLayout(hostActivity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        emojiInput = buildInput("\u2728", LocketCaptionPresets.MAX_EMOJI_LENGTH);
        emojiInput.setContentDescription("Caption emoji");
        emojiInput.setText("\u2728");
        emojiInput.setGravity(Gravity.CENTER);
        emojiInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        emojiInput.setPadding(theme.dp(6), theme.dp(10), theme.dp(6), theme.dp(10));
        LinearLayout.LayoutParams emojiLp = new LinearLayout.LayoutParams(
                theme.dp(54), ViewGroup.LayoutParams.WRAP_CONTENT);
        emojiLp.rightMargin = theme.dp(8);
        emojiInput.setLayoutParams(emojiLp);
        row.addView(emojiInput);

        // Caption input + live 0/48 counter inside recessed container
        LinearLayout captionBox = new LinearLayout(hostActivity);
        captionBox.setOrientation(LinearLayout.HORIZONTAL);
        captionBox.setGravity(Gravity.CENTER_VERTICAL);
        captionBox.setBackground(theme.buildSubCardBackground());
        captionBox.setPadding(theme.dp(12), 0, theme.dp(10), 0);
        captionBox.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        textInput = buildInput("Card caption (e.g. Coffee date)...", LocketCaptionPresets.MAX_TEXT_LENGTH);
        textInput.setContentDescription("Caption text");
        textInput.setBackground(null);
        textInput.setPadding(0, theme.dp(11), theme.dp(6), theme.dp(11));
        textInput.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        captionBox.addView(textInput);

        charCountView = new TextView(hostActivity);
        charCountView.setText("0/" + LocketCaptionPresets.MAX_TEXT_LENGTH);
        charCountView.setTextColor(LocketTheme.COLOR_WHITE_50);
        charCountView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        charCountView.setTypeface(theme.fontSemibold);
        charCountView.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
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
        HorizontalScrollView scroll = new HorizontalScrollView(hostActivity);
        scroll.setHorizontalScrollBarEnabled(false);
        LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        scrollLp.topMargin = theme.dp(10);
        scroll.setLayoutParams(scrollLp);

        LinearLayout emojiRow = new LinearLayout(hostActivity);
        emojiRow.setOrientation(LinearLayout.HORIZONTAL);
        emojiRow.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        for (int i = 0; i < QUICK_EMOJIS.length; i++) {
            final String em = QUICK_EMOJIS[i];
            TextView chip = new TextView(hostActivity);
            chip.setText(em);
            chip.setContentDescription("Use emoji " + em);
            chip.setGravity(Gravity.CENTER);
            chip.setMinimumWidth(theme.dp(44));
            chip.setMinimumHeight(theme.dp(44));
            chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
            chip.setPadding(theme.dp(10), theme.dp(6), theme.dp(10), theme.dp(6));
            chip.setBackground(theme.buildValueChipBackground());
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (i < QUICK_EMOJIS.length - 1) {
                clp.rightMargin = theme.dp(6);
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
        LinearLayout track = new LinearLayout(hostActivity);
        track.setOrientation(LinearLayout.HORIZONTAL);
        track.setPadding(theme.dp(3), theme.dp(3), theme.dp(3), theme.dp(3));
        GradientDrawable trackBg = new GradientDrawable();
        trackBg.setColor(SEGMENT_TRACK_BG);
        trackBg.setCornerRadius(theme.dp(13));
        trackBg.setStroke(theme.dp(1), LocketTheme.COLOR_WHITE_08);
        track.setBackground(trackBg);

        LinearLayout.LayoutParams trackLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        trackLp.topMargin = theme.dp(12);
        track.setLayoutParams(trackLp);

        presetsTabBtn = buildSegmentTabButton("Presets", () -> switchTab(TAB_PRESETS));
        LinearLayout.LayoutParams leftLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        leftLp.rightMargin = theme.dp(2);
        presetsTabBtn.setLayoutParams(leftLp);
        track.addView(presetsTabBtn);

        customTabBtn = buildSegmentTabButton("Custom Gradient", () -> switchTab(TAB_CUSTOM));
        LinearLayout.LayoutParams rightLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        rightLp.leftMargin = theme.dp(2);
        customTabBtn.setLayoutParams(rightLp);
        track.addView(customTabBtn);

        return track;
    }

    private TextView buildSegmentTabButton(String label, Runnable action) {
        TextView btn = new TextView(hostActivity);
        btn.setText(label);
        btn.setMinimumHeight(theme.dp(44));
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        btn.setTypeface(theme.fontBold);
        btn.setGravity(Gravity.CENTER);
        btn.setPadding(theme.dp(10), theme.dp(8), theme.dp(10), theme.dp(8));
        btn.setOnClickListener(v -> action.run());
        return btn;
    }

    private View buildPresetsPanel() {
        LinearLayout panel = new LinearLayout(hostActivity);
        panel.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams panelLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        panelLp.topMargin = theme.dp(12);
        panel.setLayoutParams(panelLp);

        presetChipViews.clear();
        int cols = 3;
        int rows = (PRESETS.length + cols - 1) / cols;
        for (int r = 0; r < rows; r++) {
            LinearLayout rowLayout = new LinearLayout(hostActivity);
            rowLayout.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (r > 0) {
                rowLp.topMargin = theme.dp(8);
            }
            rowLayout.setLayoutParams(rowLp);

            for (int c = 0; c < cols; c++) {
                int idx = r * cols + c;
                if (idx >= PRESETS.length) {
                    View spacer = new View(hostActivity);
                    spacer.setLayoutParams(new LinearLayout.LayoutParams(0, 1, 1f));
                    rowLayout.addView(spacer);
                    continue;
                }
                final int presetIndex = idx;
                GradientPreset p = PRESETS[idx];
                TextView chip = new TextView(hostActivity);
                chip.setText(p.name);
                chip.setContentDescription("Gradient preset " + p.name);
                chip.setMinimumHeight(theme.dp(44));
                chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                chip.setTypeface(theme.fontBold);
                chip.setGravity(Gravity.CENTER);
                chip.setSingleLine(true);
                chip.setEllipsize(TextUtils.TruncateAt.END);
                chip.setPadding(theme.dp(8), theme.dp(10), theme.dp(8), theme.dp(10));
                String autoTxt = LocketCaptionPresets.pickAutoTextColor(p.fromHex, p.midHex, p.toHex);
                chip.setTextColor(LocketCaptionPresets.parseCssColorInt(autoTxt, LocketTheme.COLOR_WHITE));

                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                if (c < cols - 1) {
                    clp.rightMargin = theme.dp(8);
                }
                chip.setLayoutParams(clp);
                chip.setOnClickListener(v -> applyPresetSelection(presetIndex, false));
                presetChipViews.add(chip);
                rowLayout.addView(chip);
            }
            panel.addView(rowLayout);
        }

        // "Customize ->" shortcut to jump straight to Custom Gradient with this preset loaded
        LinearLayout customLinkRow = new LinearLayout(hostActivity);
        customLinkRow.setOrientation(LinearLayout.HORIZONTAL);
        customLinkRow.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams linkRowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        linkRowLp.topMargin = theme.dp(10);
        customLinkRow.setLayoutParams(linkRowLp);

        TextView customizeBtn = new TextView(hostActivity);
        customizeBtn.setText("Customize \u2192");
        customizeBtn.setTextColor(LocketTheme.COLOR_GOLD_LIGHT);
        customizeBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        customizeBtn.setTypeface(theme.fontBold);
        customizeBtn.setPadding(theme.dp(12), theme.dp(6), theme.dp(12), theme.dp(6));
        GradientDrawable cBg = new GradientDrawable();
        cBg.setColor(LocketTheme.COLOR_GOLD_TINT);
        cBg.setCornerRadius(theme.dp(10));
        cBg.setStroke(theme.dp(1), LocketTheme.COLOR_GOLD_STROKE);
        customizeBtn.setBackground(cBg);
        customizeBtn.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        customizeBtn.setOnClickListener(v -> {
            if (activeTarget == TARGET_MID && !hasMidStop) {
                activeTarget = TARGET_TOP;
            }
            switchTab(TAB_CUSTOM);
        });
        customLinkRow.addView(customizeBtn);
        panel.addView(customLinkRow);

        return panel;
    }

    private View buildCustomGradientPanel() {
        LinearLayout panel = new LinearLayout(hostActivity);
        panel.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams panelLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        panelLp.topMargin = theme.dp(12);
        panel.setLayoutParams(panelLp);

        // 1. Stop Selector Row (Top | optional Mid | Bottom)
        LinearLayout stopsRow = new LinearLayout(hostActivity);
        stopsRow.setOrientation(LinearLayout.HORIZONTAL);
        stopsRow.setGravity(Gravity.CENTER_VERTICAL);
        stopsRow.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        topStopChip = buildStopChip("Top", () -> selectColorTarget(TARGET_TOP));
        LinearLayout.LayoutParams topLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        topLp.rightMargin = theme.dp(6);
        topStopChip.root.setLayoutParams(topLp);
        stopsRow.addView(topStopChip.root);

        midStopChip = buildStopChip("Mid", () -> selectColorTarget(TARGET_MID));
        LinearLayout.LayoutParams midLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        midLp.rightMargin = theme.dp(6);
        midStopChip.root.setLayoutParams(midLp);
        stopsRow.addView(midStopChip.root);

        bottomStopChip = buildStopChip("Bottom", () -> selectColorTarget(TARGET_BOTTOM));
        bottomStopChip.root.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        stopsRow.addView(bottomStopChip.root);

        panel.addView(stopsRow);

        // 2. Gradient Toolbar (+ 3rd stop / Remove mid, Flip, Shuffle)
        LinearLayout toolbar = new LinearLayout(hostActivity);
        toolbar.setOrientation(LinearLayout.HORIZONTAL);
        toolbar.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams tbLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tbLp.topMargin = theme.dp(8);
        toolbar.setLayoutParams(tbLp);

        toggleMidBtn = buildToolbarButton("+ 3rd stop", this::toggleMidStop);
        LinearLayout.LayoutParams tmLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.2f);
        tmLp.rightMargin = theme.dp(6);
        toggleMidBtn.setLayoutParams(tmLp);
        toolbar.addView(toggleMidBtn);

        TextView flipBtn = buildToolbarButton("\u21C5 Flip", this::flipGradientStops);
        LinearLayout.LayoutParams flipLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.9f);
        flipLp.rightMargin = theme.dp(6);
        flipBtn.setLayoutParams(flipLp);
        toolbar.addView(flipBtn);

        TextView shuffleBtn = buildToolbarButton("Shuffle", this::shuffleHarmoniousGradient);
        shuffleBtn.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.9f));
        toolbar.addView(shuffleBtn);

        panel.addView(toolbar);

        // 3. Embedded LocketColorPickerView (2-pass SV Pad + Hue bar + Hex + 10 anchor dots)
        colorPicker = new LocketColorPickerView(hostActivity, theme);
        LinearLayout.LayoutParams cpLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cpLp.topMargin = theme.dp(10);
        colorPicker.setLayoutParams(cpLp);
        colorPicker.setOnColorChangedListener(this::onColorPicked);
        panel.addView(colorPicker);

        // 4. Text Color Strip (Auto | White | Dark | Custom)
        TextView textColTitle = new TextView(hostActivity);
        textColTitle.setText("TEXT COLOR");
        textColTitle.setTextColor(LocketTheme.COLOR_WHITE_50);
        textColTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
        textColTitle.setTypeface(theme.fontBold);
        textColTitle.setLetterSpacing(0.08f);
        LinearLayout.LayoutParams tcTitleLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tcTitleLp.topMargin = theme.dp(12);
        tcTitleLp.bottomMargin = theme.dp(6);
        textColTitle.setLayoutParams(tcTitleLp);
        panel.addView(textColTitle);

        LinearLayout textModeRow = new LinearLayout(hostActivity);
        textModeRow.setOrientation(LinearLayout.HORIZONTAL);
        textModeRow.setGravity(Gravity.CENTER_VERTICAL);
        textModeRow.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        textModeAutoBtn = buildTextModeChip("Auto", () -> selectTextMode(TEXT_MODE_AUTO));
        LinearLayout.LayoutParams autoLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        autoLp.rightMargin = theme.dp(6);
        textModeAutoBtn.setLayoutParams(autoLp);
        textModeRow.addView(textModeAutoBtn);

        textModeWhiteBtn = buildTextModeChip("White", () -> selectTextMode(TEXT_MODE_WHITE));
        LinearLayout.LayoutParams whiteLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        whiteLp.rightMargin = theme.dp(6);
        textModeWhiteBtn.setLayoutParams(whiteLp);
        textModeRow.addView(textModeWhiteBtn);

        textModeDarkBtn = buildTextModeChip("Dark", () -> selectTextMode(TEXT_MODE_DARK));
        LinearLayout.LayoutParams darkLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        darkLp.rightMargin = theme.dp(6);
        textModeDarkBtn.setLayoutParams(darkLp);
        textModeRow.addView(textModeDarkBtn);

        // Custom text color chip with inline color swatch dot
        textModeCustomBtn = new LinearLayout(hostActivity);
        textModeCustomBtn.setOrientation(LinearLayout.HORIZONTAL);
        textModeCustomBtn.setGravity(Gravity.CENTER);
        textModeCustomBtn.setPadding(theme.dp(8), theme.dp(7), theme.dp(8), theme.dp(7));
        textModeCustomBtn.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.15f));
        textModeCustomBtn.setOnClickListener(v -> selectTextMode(TEXT_MODE_CUSTOM));

        textModeCustomDot = new View(hostActivity);
        LinearLayout.LayoutParams cDotLp = new LinearLayout.LayoutParams(theme.dp(10), theme.dp(10));
        cDotLp.rightMargin = theme.dp(5);
        textModeCustomDot.setLayoutParams(cDotLp);
        textModeCustomBtn.addView(textModeCustomDot);

        textModeCustomLabel = new TextView(hostActivity);
        textModeCustomLabel.setText("Custom");
        textModeCustomLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        textModeCustomLabel.setTypeface(theme.fontBold);
        textModeCustomLabel.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        textModeCustomBtn.addView(textModeCustomLabel);
        textModeRow.addView(textModeCustomBtn);

        panel.addView(textModeRow);
        return panel;
    }

    private StopChipViews buildStopChip(String label, Runnable onClick) {
        LinearLayout chip = new LinearLayout(hostActivity);
        chip.setOrientation(LinearLayout.HORIZONTAL);
        chip.setGravity(Gravity.CENTER_VERTICAL);
        chip.setMinimumHeight(theme.dp(44));
        chip.setContentDescription(label + " gradient color stop");
        chip.setPadding(theme.dp(9), theme.dp(7), theme.dp(9), theme.dp(7));
        chip.setOnClickListener(v -> onClick.run());

        View dot = new View(hostActivity);
        LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(theme.dp(16), theme.dp(16));
        dotLp.rightMargin = theme.dp(7);
        dot.setLayoutParams(dotLp);
        chip.addView(dot);

        LinearLayout textCol = new LinearLayout(hostActivity);
        textCol.setOrientation(LinearLayout.VERTICAL);
        textCol.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView titleView = new TextView(hostActivity);
        titleView.setText(label);
        titleView.setTextColor(LocketTheme.COLOR_WHITE_60);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
        titleView.setTypeface(theme.fontBold);
        titleView.setSingleLine(true);
        titleView.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        textCol.addView(titleView);

        TextView hexView = new TextView(hostActivity);
        hexView.setTextColor(LocketTheme.COLOR_WHITE);
        hexView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        hexView.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        hexView.setSingleLine(true);
        hexView.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        textCol.addView(hexView);

        chip.addView(textCol);
        return new StopChipViews(chip, dot, titleView, hexView);
    }

    private TextView buildToolbarButton(String label, Runnable action) {
        TextView btn = new TextView(hostActivity);
        btn.setText(label);
        btn.setMinimumHeight(theme.dp(44));
        btn.setTextColor(LocketTheme.COLOR_WHITE);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        btn.setTypeface(theme.fontSemibold);
        btn.setGravity(Gravity.CENTER);
        btn.setSingleLine(true);
        btn.setPadding(theme.dp(10), theme.dp(7), theme.dp(10), theme.dp(7));
        btn.setBackground(theme.buildSubCardBackground());
        btn.setOnClickListener(v -> action.run());
        return btn;
    }

    private TextView buildTextModeChip(String label, Runnable action) {
        TextView chip = new TextView(hostActivity);
        chip.setText(label);
        chip.setMinimumHeight(theme.dp(44));
        chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        chip.setTypeface(theme.fontBold);
        chip.setGravity(Gravity.CENTER);
        chip.setSingleLine(true);
        chip.setPadding(theme.dp(8), theme.dp(7), theme.dp(8), theme.dp(7));
        chip.setOnClickListener(v -> action.run());
        return chip;
    }

    private View buildCtaRow() {
        LinearLayout row = new LinearLayout(hostActivity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rowLp.topMargin = theme.dp(14);
        row.setLayoutParams(rowLp);

        cancelEditBtn = new TextView(hostActivity);
        cancelEditBtn.setText("Cancel");
        cancelEditBtn.setMinimumHeight(theme.dp(48));
        cancelEditBtn.setTextColor(LocketTheme.COLOR_WHITE_60);
        cancelEditBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        cancelEditBtn.setTypeface(theme.fontBold);
        cancelEditBtn.setGravity(Gravity.CENTER);
        cancelEditBtn.setPadding(theme.dp(16), theme.dp(12), theme.dp(16), theme.dp(12));
        GradientDrawable cancelBg = new GradientDrawable();
        cancelBg.setColor(LocketTheme.COLOR_SUBCARD_BG);
        cancelBg.setCornerRadius(theme.dp(14));
        cancelBg.setStroke(theme.dp(1), LocketTheme.COLOR_WHITE_08);
        cancelEditBtn.setBackground(cancelBg);
        LinearLayout.LayoutParams cancelLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cancelLp.rightMargin = theme.dp(8);
        cancelEditBtn.setLayoutParams(cancelLp);
        cancelEditBtn.setVisibility(View.GONE);
        cancelEditBtn.setOnClickListener(v -> cancelEditMode());
        row.addView(cancelEditBtn);

        primaryCtaBtn = new TextView(hostActivity);
        primaryCtaBtn.setText("+ Add card");
        primaryCtaBtn.setMinimumHeight(theme.dp(48));
        primaryCtaBtn.setTextColor(LocketTheme.COLOR_SHEET_BG);
        primaryCtaBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        primaryCtaBtn.setTypeface(theme.fontBold);
        primaryCtaBtn.setGravity(Gravity.CENTER);
        primaryCtaBtn.setPadding(theme.dp(16), theme.dp(12), theme.dp(16), theme.dp(12));
        GradientDrawable addBg = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{LocketTheme.COLOR_GOLD_LIGHT, LocketTheme.COLOR_GOLD}
        );
        addBg.setCornerRadius(theme.dp(14));
        primaryCtaBtn.setBackground(addBg);
        primaryCtaBtn.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        primaryCtaBtn.setOnClickListener(v -> saveOrAddCurrentCard());
        row.addView(primaryCtaBtn);

        return row;
    }

    private EditText buildInput(String hint, int maxLength) {
        EditText et = new EditText(hostActivity);
        et.setHint(hint);
        et.setMinimumHeight(theme.dp(44));
        et.setHintTextColor(LocketTheme.COLOR_WHITE_50);
        et.setTextColor(LocketTheme.COLOR_WHITE);
        et.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        et.setTypeface(theme.fontMedium);
        et.setSingleLine(true);
        et.setFilters(new InputFilter[]{new InputFilter.LengthFilter(maxLength)});
        et.setPadding(theme.dp(12), theme.dp(10), theme.dp(12), theme.dp(10));
        et.setBackground(theme.buildSubCardBackground());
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
            bg.setColor(LocketTheme.COLOR_CARD_BG);
            bg.setCornerRadius(theme.dp(10));
            bg.setStroke(theme.dp(1), LocketTheme.COLOR_GOLD_STROKE);
            btn.setBackground(bg);
            btn.setTextColor(LocketTheme.COLOR_GOLD_LIGHT);
        } else {
            btn.setBackground(null);
            btn.setTextColor(LocketTheme.COLOR_WHITE_60);
        }
    }

    private void applyPresetSelection(int index, boolean switchToCustom) {
        if (index < 0 || index >= PRESETS.length) {
            return;
        }
        selectedPresetIndex = index;
        GradientPreset p = PRESETS[index];
        topColor = LocketCaptionPresets.parseCssColorInt(p.fromHex, 0xFFFF512F);
        hasMidStop = !p.midHex.isEmpty();
        if (hasMidStop) {
            midColor = LocketCaptionPresets.parseCssColorInt(p.midHex, interpolateColor(topColor, bottomColor));
        }
        bottomColor = LocketCaptionPresets.parseCssColorInt(p.toHex, 0xFFF09819);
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
        boolean forward = random.nextBoolean();
        float dir = forward ? 1f : -1f;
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
        refreshPresetChips();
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
            bg.setCornerRadius(theme.dp(14));
            if (i == selectedPresetIndex) {
                bg.setStroke(theme.dp(2), LocketTheme.COLOR_WHITE);
            } else {
                bg.setStroke(theme.dp(1), 0x1AFFFFFF);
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
        bg.setColor(active ? LocketTheme.COLOR_GOLD_TINT : LocketTheme.COLOR_SUBCARD_BG);
        bg.setCornerRadius(theme.dp(12));
        bg.setStroke(theme.dp(active ? 2 : 1), active ? LocketTheme.COLOR_GOLD : LocketTheme.COLOR_WHITE_08);
        chip.root.setBackground(bg);

        GradientDrawable dotBg = new GradientDrawable();
        dotBg.setShape(GradientDrawable.OVAL);
        dotBg.setColor(color);
        dotBg.setStroke(theme.dp(1), LocketTheme.COLOR_WHITE_20);
        chip.colorDot.setBackground(dotBg);

        chip.titleView.setTextColor(active ? LocketTheme.COLOR_GOLD_LIGHT : LocketTheme.COLOR_WHITE_60);
        chip.hexView.setText(LocketColorPickerView.formatHexRgb(color));
    }

    private void refreshTextModeChips() {
        styleTextModeChip(textModeAutoBtn, textMode == TEXT_MODE_AUTO);
        styleTextModeChip(textModeWhiteBtn, textMode == TEXT_MODE_WHITE);
        styleTextModeChip(textModeDarkBtn, textMode == TEXT_MODE_DARK);

        boolean customSelected = (textMode == TEXT_MODE_CUSTOM);
        boolean editingTextColor = (activeTarget == TARGET_TEXT);
        GradientDrawable cBg = new GradientDrawable();
        cBg.setColor(customSelected ? LocketTheme.COLOR_GOLD_TINT : LocketTheme.COLOR_SUBCARD_BG);
        cBg.setCornerRadius(theme.dp(10));
        cBg.setStroke(
                theme.dp(editingTextColor ? 2 : 1),
                customSelected ? LocketTheme.COLOR_GOLD_STROKE : LocketTheme.COLOR_WHITE_08
        );
        textModeCustomBtn.setBackground(cBg);
        textModeCustomLabel.setTextColor(customSelected ? LocketTheme.COLOR_GOLD_LIGHT : LocketTheme.COLOR_WHITE_60);

        GradientDrawable dotBg = new GradientDrawable();
        dotBg.setShape(GradientDrawable.OVAL);
        dotBg.setColor(customTextColor);
        dotBg.setStroke(theme.dp(1), LocketTheme.COLOR_WHITE_20);
        textModeCustomDot.setBackground(dotBg);
    }

    private void styleTextModeChip(TextView chip, boolean active) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(active ? LocketTheme.COLOR_GOLD_TINT : LocketTheme.COLOR_SUBCARD_BG);
        bg.setCornerRadius(theme.dp(10));
        bg.setStroke(theme.dp(1), active ? LocketTheme.COLOR_GOLD_STROKE : LocketTheme.COLOR_WHITE_08);
        chip.setBackground(bg);
        chip.setTextColor(active ? LocketTheme.COLOR_GOLD_LIGHT : LocketTheme.COLOR_WHITE_60);
    }

    private void refreshWarningBarVisibility() {
        if (disabledWarningBar == null) {
            return;
        }
        boolean overlaysEnabled = LocketPatchesSettings.isEnabled(LocketPatchFeature.UNLOCK_OVERLAYS);
        boolean customEnabled = LocketPatchesSettings.getOptionBoolean(LocketPatchOption.CUSTOM_CAPTION_PRESETS);
        disabledWarningBar.setVisibility((!overlaysEnabled || !customEnabled) ? View.VISIBLE : View.GONE);
    }

    private void updateCharCounter() {
        if (charCountView == null || textInput == null) {
            return;
        }
        int len = textInput.getText() == null ? 0 : textInput.getText().length();
        charCountView.setText(len + "/" + LocketCaptionPresets.MAX_TEXT_LENGTH);
        charCountView.setTextColor(len >= LocketCaptionPresets.MAX_TEXT_LENGTH - 6
                ? LocketTheme.COLOR_GOLD
                : LocketTheme.COLOR_WHITE_50);
    }

    private void updateHeaderCounts() {
        if (countBadgePill != null) {
            countBadgePill.setText(cards.size() + " / " + MAX_CUSTOM_CARDS);
        }
        if (savedSectionHeader != null) {
            savedSectionHeader.setText(buildSavedHeaderText());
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
        String fromHex = LocketColorPickerView.formatHexRgb(topColor);
        String midHex = hasMidStop ? LocketColorPickerView.formatHexRgb(midColor) : "";
        String toHex = LocketColorPickerView.formatHexRgb(bottomColor);
        if (textMode == TEXT_MODE_WHITE) {
            return LocketCaptionPresets.DEFAULT_TEXT_COLOR;
        }
        if (textMode == TEXT_MODE_DARK) {
            return LocketCaptionPresets.AUTO_DARK_TEXT_COLOR;
        }
        if (textMode == TEXT_MODE_CUSTOM) {
            return LocketColorPickerView.formatHexRgb(customTextColor) + "E6";
        }
        return LocketCaptionPresets.pickAutoTextColor(fromHex, midHex, toHex);
    }

    private int[] resolveActiveGradientColors() {
        return hasMidStop
                ? new int[]{topColor, midColor, bottomColor}
                : new int[]{topColor, bottomColor};
    }

    private void updatePreview() {
        String emoji = sanitizeField(emojiInput.getText() == null ? "" : emojiInput.getText().toString());
        if (emoji.isEmpty()) {
            emoji = "\u2728";
        }
        String text = sanitizeField(textInput.getText() == null ? "" : textInput.getText().toString());
        if (text.isEmpty()) {
            text = "Your custom caption";
        }
        int[] gradientColors = resolveActiveGradientColors();
        String textColorHex = resolveActiveTextColorHex();
        int textColorInt = LocketCaptionPresets.parseCssColorInt(textColorHex, LocketTheme.COLOR_WHITE);

        previewPill.setText(emoji + "  " + text);
        previewPill.setTextColor(textColorInt);
        GradientDrawable bg = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                gradientColors
        );
        bg.setCornerRadius(theme.dp(24));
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
        String text = sanitizeField(textInput.getText() == null ? "" : textInput.getText().toString());
        if (text.isEmpty()) {
            Toast.makeText(
                    hostActivity,
                    "Please enter caption text",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }
        String emoji = sanitizeField(emojiInput.getText() == null ? "" : emojiInput.getText().toString());
        if (emoji.isEmpty()) {
            emoji = "\u2728";
        }
        String fromHex = LocketColorPickerView.formatHexRgb(topColor);
        String midHex = hasMidStop ? LocketColorPickerView.formatHexRgb(midColor) : "";
        String toHex = LocketColorPickerView.formatHexRgb(bottomColor);
        String textColorHex = resolveActiveTextColorHex();

        LocketCaptionPresets.CustomCard built = new LocketCaptionPresets.CustomCard(
                emoji, text, fromHex, midHex, toHex, textColorHex);
        if (isEditing) {
            cards.set(editingIndex, built);
            editingIndex = -1;
        } else {
            cards.add(built);
        }
        textInput.setText("");
        updateEditingChrome();
        updateHeaderCounts();
        persistAndPushLive(true);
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
        hasMidStop = card.midHex != null && !card.midHex.isEmpty();
        if (hasMidStop) {
            midColor = LocketCaptionPresets.parseCssColorInt(card.midHex, interpolateColor(topColor, bottomColor));
        }
        bottomColor = LocketCaptionPresets.parseCssColorInt(card.toHex, 0xFFF09819);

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
        persistAndPushLive(false);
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
        persistAndPushLive(false);
        rebuildCardsList();
        updatePreview();
    }

    private void persistAndPushLive(boolean showConfirmation) {
        String encoded = LocketCaptionPresets.serializeCustomCards(cards);
        LocketPatchesSettings.setCustomCaptionsSpec(hostActivity, encoded);
        boolean live = LocketCaptionPresets.pushLiveOverlayItemsToJs();
        if (!live) {
            LocketPatchesSettings.markPendingRestart();
        }
        if (liveBadgePill != null) {
            liveBadgePill.setText(live ? "\u25CF LIVE" : "SAVED");
            GradientDrawable pillBg = new GradientDrawable();
            pillBg.setColor(live ? LocketTheme.COLOR_LIVE_BG : LocketTheme.COLOR_WHITE_08);
            pillBg.setCornerRadius(theme.dp(8));
            liveBadgePill.setBackground(pillBg);
            liveBadgePill.setTextColor(live ? LocketTheme.COLOR_LIVE_TEXT : LocketTheme.COLOR_WHITE_60);
        }
        if (onChanged != null) {
            onChanged.run();
        } else if (showConfirmation) {
            Toast.makeText(
                    hostActivity,
                    live ? "Applied live" : "Saved \u2014 restart Locket to apply",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private void rebuildCardsList() {
        listContainer.removeAllViews();
        if (cards.isEmpty()) {
            TextView empty = new TextView(hostActivity);
            empty.setText("No custom cards yet. Design one above \u2014 changes apply live.");
            empty.setTextColor(LocketTheme.COLOR_WHITE_50);
            empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            empty.setTypeface(theme.fontMedium);
            empty.setPadding(theme.dp(16), theme.dp(16), theme.dp(16), theme.dp(16));
            empty.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            listContainer.addView(empty);
            return;
        }
        for (int i = 0; i < cards.size(); i++) {
            final int idx = i;
            LocketCaptionPresets.CustomCard card = cards.get(i);
            if (i > 0) {
                View divider = new View(hostActivity);
                divider.setBackgroundColor(LocketTheme.COLOR_WHITE_08);
                LinearLayout.LayoutParams divLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, 1);
                divLp.leftMargin = theme.dp(14);
                divLp.rightMargin = theme.dp(14);
                divider.setLayoutParams(divLp);
                listContainer.addView(divider);
            }

            LinearLayout row = new LinearLayout(hostActivity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(theme.dp(12), theme.dp(10), theme.dp(10), theme.dp(10));
            row.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            FrameLayout pillHolder = new FrameLayout(hostActivity);
            LinearLayout.LayoutParams holderLp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            holderLp.rightMargin = theme.dp(8);
            pillHolder.setLayoutParams(holderLp);

            TextView pill = new TextView(hostActivity);
            pill.setText(card.emoji + "  " + card.text);
            pill.setTextColor(card.toTextColorInt());
            pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            pill.setTypeface(theme.fontBold);
            pill.setSingleLine(true);
            pill.setEllipsize(TextUtils.TruncateAt.END);
            pill.setPadding(theme.dp(14), theme.dp(7), theme.dp(14), theme.dp(7));
            pill.setLayoutParams(new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            GradientDrawable pbg = new GradientDrawable(
                    GradientDrawable.Orientation.TOP_BOTTOM,
                    card.toGradientColors()
            );
            pbg.setCornerRadius(theme.dp(18));
            if (idx == editingIndex) {
                pbg.setStroke(theme.dp(2), LocketTheme.COLOR_GOLD);
            }
            pill.setBackground(pbg);
            pill.setOnClickListener(v -> startEditingCard(idx));
            pillHolder.addView(pill);
            row.addView(pillHolder);

            // Reorder Up button (48x48 dp touch container around 30 dp visual badge)
            View upBtn = buildCompactActionBtn(
                    "\u2191", LocketTheme.COLOR_WHITE, LocketTheme.COLOR_WHITE_08,
                    "Move " + card.text + " up");
            if (idx == 0) {
                upBtn.setAlpha(0.28f);
                upBtn.setEnabled(false);
            } else {
                upBtn.setOnClickListener(v -> moveCard(idx, idx - 1));
            }
            row.addView(upBtn);

            // Reorder Down button
            View downBtn = buildCompactActionBtn(
                    "\u2193", LocketTheme.COLOR_WHITE, LocketTheme.COLOR_WHITE_08,
                    "Move " + card.text + " down");
            if (idx == cards.size() - 1) {
                downBtn.setAlpha(0.28f);
                downBtn.setEnabled(false);
            } else {
                downBtn.setOnClickListener(v -> moveCard(idx, idx + 1));
            }
            row.addView(downBtn);

            // Delete button
            View delBtn = buildCompactActionBtn(
                    "\u00D7", LocketTheme.COLOR_DANGER, LocketTheme.COLOR_DANGER_TINT,
                    "Delete " + card.text);
            delBtn.setOnClickListener(v -> deleteCard(idx));
            row.addView(delBtn);

            listContainer.addView(row);
        }
    }

    private View buildCompactActionBtn(String glyph, int textColor, int bgColor, String contentDesc) {
        FrameLayout touchBox = new FrameLayout(hostActivity);
        int touchSize = theme.dp(48);
        touchBox.setLayoutParams(new LinearLayout.LayoutParams(touchSize, touchSize));
        touchBox.setContentDescription(contentDesc);
        touchBox.setFocusable(true);
        touchBox.setClickable(true);

        TextView btn = new TextView(hostActivity);
        btn.setText(glyph);
        btn.setTextColor(textColor);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        btn.setTypeface(theme.fontBold);
        btn.setGravity(Gravity.CENTER);
        btn.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(bgColor);
        btn.setBackground(bg);
        int visualSize = theme.dp(30);
        touchBox.addView(btn, new FrameLayout.LayoutParams(visualSize, visualSize, Gravity.CENTER));
        return touchBox;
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
                        LocketSheetComponents.animateSheetDismiss(sheetContainer, this::dismiss);
                    } else {
                        LocketSheetComponents.animateSheetSnapBack(sheetContainer);
                    }
                    return true;
                }
                default:
                    return false;
            }
        });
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

    /** Subtle ambient radial glow behind the preview caption pill derived from the active stops. */
    private static final class AmbientGlowView extends View {
        private final Paint topGlowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint bottomGlowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private int glowTop = 0xFFFF512F;
        private int glowBottom = 0xFFF09819;
        private int lastW = -1;
        private int lastH = -1;

        AmbientGlowView(Activity activity) {
            super(activity);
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
}
