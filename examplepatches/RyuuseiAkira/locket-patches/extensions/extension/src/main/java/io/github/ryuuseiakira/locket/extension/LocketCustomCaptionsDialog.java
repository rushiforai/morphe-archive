// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketCustomCaptionsDialog.java
// Java / Android API 26+ / Visual Custom Caption Card Studio with live gradient pill preview

package io.github.ryuuseiakira.locket.extension;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.animation.DecelerateInterpolator;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

/**
 * Native Locket-styled bottom sheet allowing users to create, preview, and delete up to 16 custom
 * emoji + gradient caption cards stored in {@code SharedPreferences} and injected into Locket's
 * {@code overlay_items} picker alongside Locket's live caption overlays.
 *
 * <p>Adapted from {@code k4z3x0r/kazexor-patches} (GPL-3.0).
 */
@SuppressWarnings("unused")
final class LocketCustomCaptionsDialog extends Dialog {

    private static final int MAX_CUSTOM_CARDS = LocketCaptionPresets.MAX_CUSTOM_CARDS;

    private static final String[][] PALETTES = {
            {"Sunset", "#FF512F", "#F09819"},
            {"Sakura", "#EC008C", "#FC6767"},
            {"Cyber", "#6A11CB", "#2575FC"},
            {"Royal Gold", "#B8860B", "#FFB800"},
            {"Ocean", "#134E5E", "#71B280"},
            {"Espresso", "#3E2723", "#795548"},
            {"Midnight", "#0B0F1A", "#243B55"},
            {"Flame", "#CB2D3E", "#EF473A"},
    };

    private static final String[] QUICK_EMOJIS = {
            "\u2728", "\uD83D\uDD25", "\u2764\uFE0F", "\u2615", "\uD83E\uDDCB", "\uD83C\uDF19",
            "\uD83C\uDFA7", "\uD83E\uDEF6", "\uD83D\uDCF8", "\uD83D\uDC85", "\uD83C\uDF5C", "\uD83C\uDFAE"
    };

    private final Activity hostActivity;
    private final LocketTheme theme;
    private final LocketSheetComponents ui;
    private final Runnable onChanged;
    private final List<LocketCaptionPresets.CustomCard> cards;

    private View backdropView;
    private View sheetContainer;
    private EditText emojiInput;
    private EditText textInput;
    private TextView previewPill;
    private LinearLayout listContainer;
    private int selectedPaletteIndex;
    private final List<View> paletteSwatches = new ArrayList<>();

    /** Static launcher without change callback. */
    public static void show(Activity activity) {
        show(activity, null);
    }

    /** Static launcher with optional change callback (e.g. to reveal the Settings restart banner). */
    public static void show(Activity activity, Runnable onChanged) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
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
        super.show();
        LocketLifecycle.registerDialog(this);
    }

    @Override
    public void dismiss() {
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
                backdropView, sheetContainer, theme.dp(40), theme.dp(12), true);
        if (sheetContainer != null) {
            sheetContainer.setTranslationY(theme.dp(48));
            sheetContainer.setAlpha(0f);
            sheetContainer.animate()
                    .translationY(0f)
                    .alpha(1f)
                    .setDuration(190L)
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
        }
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
        sheetLp.topMargin = theme.dp(72);
        sheet.setLayoutParams(sheetLp);
        this.sheetContainer = sheet;

        sheet.addView(ui.buildGrabber());

        // Header
        LinearLayout header = new LinearLayout(hostActivity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(theme.dp(20), theme.dp(8), theme.dp(16), theme.dp(10));

        TextView title = new TextView(hostActivity);
        title.setText("Custom caption card studio");
        title.setTextColor(LocketTheme.COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19);
        title.setTypeface(theme.fontBold);
        title.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        header.addView(title);

        View closeBtn = ui.buildIconBadge(
                "ic_close_v2", LocketTheme.COLOR_WHITE, LocketTheme.COLOR_WHITE_08, theme.dp(32), theme.dp(15));
        closeBtn.setOnClickListener(v -> dismiss());
        header.addView(closeBtn);
        sheet.addView(header);

        ScrollView scroll = new ScrollView(hostActivity);
        scroll.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        scroll.setVerticalScrollBarEnabled(false);

        LinearLayout content = new LinearLayout(hostActivity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(theme.dp(16), theme.dp(4), theme.dp(16), theme.dp(28));

        // Composer card
        LinearLayout composer = ui.buildCard();
        composer.setPadding(theme.dp(14), theme.dp(14), theme.dp(14), theme.dp(14));

        // Live preview pill container
        FrameLayout previewWrap = new FrameLayout(hostActivity);
        previewWrap.setPadding(0, theme.dp(6), 0, theme.dp(14));
        previewPill = new TextView(hostActivity);
        previewPill.setTextColor(LocketTheme.COLOR_WHITE);
        previewPill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        previewPill.setTypeface(theme.fontBold);
        previewPill.setPadding(theme.dp(18), theme.dp(9), theme.dp(18), theme.dp(9));
        FrameLayout.LayoutParams pillLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pillLp.gravity = Gravity.CENTER_HORIZONTAL;
        previewPill.setLayoutParams(pillLp);
        previewWrap.addView(previewPill);
        composer.addView(previewWrap);

        // Emoji + Text row
        LinearLayout inputRow = new LinearLayout(hostActivity);
        inputRow.setOrientation(LinearLayout.HORIZONTAL);
        inputRow.setGravity(Gravity.CENTER_VERTICAL);

        emojiInput = buildInput("\u2728", LocketCaptionPresets.MAX_EMOJI_LENGTH);
        emojiInput.setText("\u2728");
        emojiInput.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams emojiLp = new LinearLayout.LayoutParams(theme.dp(62), ViewGroup.LayoutParams.WRAP_CONTENT);
        emojiLp.rightMargin = theme.dp(8);
        emojiInput.setLayoutParams(emojiLp);
        inputRow.addView(emojiInput);

        textInput = buildInput(
                "Card caption (e.g. Coffee date)...",
                LocketCaptionPresets.MAX_TEXT_LENGTH
        );
        textInput.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        inputRow.addView(textInput);
        composer.addView(inputRow);

        TextWatcher previewWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                updatePreview();
            }
        };
        emojiInput.addTextChangedListener(previewWatcher);
        textInput.addTextChangedListener(previewWatcher);

        // Quick emoji chips
        HorizontalScrollView emojiScroll = new HorizontalScrollView(hostActivity);
        emojiScroll.setHorizontalScrollBarEnabled(false);
        emojiScroll.setPadding(0, theme.dp(10), 0, theme.dp(6));
        LinearLayout emojiRow = new LinearLayout(hostActivity);
        emojiRow.setOrientation(LinearLayout.HORIZONTAL);
        for (final String em : QUICK_EMOJIS) {
            TextView chip = new TextView(hostActivity);
            chip.setText(em);
            chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            chip.setPadding(theme.dp(10), theme.dp(6), theme.dp(10), theme.dp(6));
            chip.setBackground(theme.buildValueChipBackground());
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.rightMargin = theme.dp(6);
            chip.setLayoutParams(clp);
            chip.setOnClickListener(v -> emojiInput.setText(em));
            emojiRow.addView(chip);
        }
        emojiScroll.addView(emojiRow);
        composer.addView(emojiScroll);

        // Gradient palette swatches
        HorizontalScrollView palScroll = new HorizontalScrollView(hostActivity);
        palScroll.setHorizontalScrollBarEnabled(false);
        palScroll.setPadding(0, theme.dp(4), 0, theme.dp(12));
        LinearLayout palRow = new LinearLayout(hostActivity);
        palRow.setOrientation(LinearLayout.HORIZONTAL);
        for (int i = 0; i < PALETTES.length; i++) {
            final int idx = i;
            TextView swatch = new TextView(hostActivity);
            swatch.setText(PALETTES[i][0]);
            swatch.setTextColor(LocketTheme.COLOR_WHITE);
            swatch.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            swatch.setTypeface(theme.fontBold);
            swatch.setPadding(theme.dp(12), theme.dp(7), theme.dp(12), theme.dp(7));
            LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            slp.rightMargin = theme.dp(8);
            swatch.setLayoutParams(slp);
            swatch.setOnClickListener(v -> {
                selectedPaletteIndex = idx;
                updatePreview();
                refreshSwatches();
            });
            paletteSwatches.add(swatch);
            palRow.addView(swatch);
        }
        palScroll.addView(palRow);
        composer.addView(palScroll);

        // Add button
        TextView addBtn = new TextView(hostActivity);
        addBtn.setText("+ Add card to picker");
        addBtn.setTextColor(LocketTheme.COLOR_SHEET_BG);
        addBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        addBtn.setTypeface(theme.fontBold);
        addBtn.setGravity(Gravity.CENTER);
        addBtn.setPadding(theme.dp(16), theme.dp(11), theme.dp(16), theme.dp(11));
        GradientDrawable addBg = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{LocketTheme.COLOR_GOLD_LIGHT, LocketTheme.COLOR_GOLD}
        );
        addBg.setCornerRadius(theme.dp(14));
        addBtn.setBackground(addBg);
        addBtn.setOnClickListener(v -> addCurrentCard());
        composer.addView(addBtn);

        ui.addSection(content, "CREATE NEW CARD", composer);

        // Saved cards list
        listContainer = ui.buildCard();
        ui.addSection(
                content,
                "SAVED CARDS (RESTART TO APPLY)",
                listContainer
        );

        scroll.addView(content);
        sheet.addView(scroll);
        backdrop.addView(sheet);
        setContentView(backdrop);

        refreshSwatches();
        updatePreview();
        rebuildCardsList();
    }

    private EditText buildInput(String hint, int maxLength) {
        EditText et = new EditText(hostActivity);
        et.setHint(hint);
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

    private void refreshSwatches() {
        for (int i = 0; i < paletteSwatches.size(); i++) {
            String[] p = PALETTES[i];
            GradientDrawable bg = new GradientDrawable(
                    GradientDrawable.Orientation.LEFT_RIGHT,
                    new int[]{Color.parseColor(p[1]), Color.parseColor(p[2])}
            );
            bg.setCornerRadius(theme.dp(18));
            if (i == selectedPaletteIndex) {
                bg.setStroke(theme.dp(2), LocketTheme.COLOR_WHITE);
            }
            paletteSwatches.get(i).setBackground(bg);
        }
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
        String[] pal = PALETTES[selectedPaletteIndex];
        previewPill.setText(emoji + "  " + text);
        GradientDrawable bg = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{Color.parseColor(pal[1]), Color.parseColor(pal[2])}
        );
        bg.setCornerRadius(theme.dp(22));
        previewPill.setBackground(bg);
    }

    private void addCurrentCard() {
        if (cards.size() >= MAX_CUSTOM_CARDS) {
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
        String[] pal = PALETTES[selectedPaletteIndex];
        cards.add(new LocketCaptionPresets.CustomCard(emoji, text, pal[1], pal[2]));
        textInput.setText("");
        persistCards();
        rebuildCardsList();
    }

    private void persistCards() {
        String encoded = LocketCaptionPresets.serializeCustomCards(cards);
        LocketPatchesSettings.setCustomCaptionsSpec(hostActivity, encoded);
        LocketPatchesSettings.markPendingRestart();
        if (onChanged != null) {
            onChanged.run();
        }
    }

    private void rebuildCardsList() {
        listContainer.removeAllViews();
        if (cards.isEmpty()) {
            TextView empty = new TextView(hostActivity);
            empty.setText("No custom cards yet. Add one above and restart Locket.");
            empty.setTextColor(LocketTheme.COLOR_WHITE_50);
            empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            empty.setTypeface(theme.fontMedium);
            empty.setPadding(theme.dp(16), theme.dp(16), theme.dp(16), theme.dp(16));
            listContainer.addView(empty);
            return;
        }
        for (int i = 0; i < cards.size(); i++) {
            final int idx = i;
            LocketCaptionPresets.CustomCard card = cards.get(i);
            LinearLayout row = new LinearLayout(hostActivity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(theme.dp(14), theme.dp(10), theme.dp(12), theme.dp(10));

            FrameLayout pillHolder = new FrameLayout(hostActivity);
            LinearLayout.LayoutParams holderLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            holderLp.rightMargin = theme.dp(8);
            pillHolder.setLayoutParams(holderLp);

            TextView pill = new TextView(hostActivity);
            pill.setText(card.emoji + "  " + card.text);
            pill.setTextColor(LocketTheme.COLOR_WHITE);
            pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            pill.setTypeface(theme.fontBold);
            pill.setSingleLine(true);
            pill.setEllipsize(TextUtils.TruncateAt.END);
            pill.setPadding(theme.dp(14), theme.dp(7), theme.dp(14), theme.dp(7));
            pill.setLayoutParams(new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            try {
                GradientDrawable pbg = new GradientDrawable(
                        GradientDrawable.Orientation.LEFT_RIGHT,
                        new int[]{Color.parseColor(card.fromHex), Color.parseColor(card.toHex)}
                );
                pbg.setCornerRadius(theme.dp(18));
                pill.setBackground(pbg);
            } catch (IllegalArgumentException ignored) {
                pill.setBackground(theme.buildValueChipBackground());
            }
            pillHolder.addView(pill);
            row.addView(pillHolder);

            View delBtn = ui.buildIconBadge(
                    "ic_delete", LocketTheme.COLOR_DANGER, LocketTheme.COLOR_DANGER_TINT, theme.dp(30), theme.dp(14));
            delBtn.setOnClickListener(v -> {
                if (idx >= 0 && idx < cards.size()) {
                    cards.remove(idx);
                    persistCards();
                    rebuildCardsList();
                }
            });
            row.addView(delBtn);

            listContainer.addView(row);
        }
    }

    private static String sanitizeField(String raw) {
        if (raw == null) {
            return "";
        }
        return raw.replace("|", "").replace(";", "").trim();
    }
}
