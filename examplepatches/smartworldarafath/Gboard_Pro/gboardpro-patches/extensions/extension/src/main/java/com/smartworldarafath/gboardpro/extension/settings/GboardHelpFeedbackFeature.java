package com.smartworldarafath.gboardpro.extension.settings;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.net.Uri;
import android.os.Build;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.smartworldarafath.gboardpro.extension.BuildConfig;

import java.util.Collections;
import java.util.Locale;

/**
 * In-app Liquid Glass Help & Feedback screen that prepares and submits structured
 * feature requests, bug reports, or feedback directly to the GitHub repository issues page.
 */
public final class GboardHelpFeedbackFeature implements GboardPatchesSettingsContract.Feature {

    private static final String PREFS_NAME = "gboard_pro_feedback_prefs";
    private static final String KEY_SAVED_NAME = "reporter_name";
    private static final String GITHUB_ISSUES_NEW_URL =
            "https://github.com/smartworldarafath/Gboard_Pro/issues/new";

    private static final String[] CATEGORIES = {
            "Feature request",
            "Bug report",
            "Feedback"
    };

    private static final String[] GITHUB_LABELS = {
            "enhancement",
            "bug",
            "feedback"
    };

    private final Context context;

    public GboardHelpFeedbackFeature(Context context) {
        this.context = context;
    }

    @Override
    public String getEntryTitle() {
        return "Help & feedback";
    }

    @Override
    public String getEntrySummary() {
        return "Submit feature requests, bug reports & feedback";
    }

    @Override
    public boolean isAvailable(Context context) {
        return true;
    }

    @Override
    public void onVisible(GboardPatchesSettingsContract.FeatureHost host) {
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(GboardPatchesSettingsContract.FeatureHost host) {
        return new GboardPatchesSettingsContract.Screen(
                "Help & feedback",
                null,
                "Help & feedback",
                "Report bugs, request features, or share feedback directly to GitHub",
                Collections.emptyList(),
                Collections.emptyList(),
                GboardPatchesSettingsContract.RefreshPolicy.none(),
                GboardPatchesSettingsContract.PanelStyle.FLAT,
                null,
                false
        );
    }

    /**
     * Builds the full Liquid Glass form UI embedded inside GboardPatchesSettingsActivity.
     */
    public View buildFormView(final Activity activity, final GboardM3Helper.Palette palette) {
        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        boolean m3eClassic = GboardM3Helper.isM3EClassicUiEnabled(activity);
        SharedPreferences prefs = activity.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String savedName = prefs.getString(KEY_SAVED_NAME, "");
        String defaultDevice = buildDeviceSummary();

        // Card 1: Reporter Details & Report Type
        LinearLayout detailsCard = createGlassCard(activity, palette);
        detailsCard.addView(createSectionLabel(activity, palette, "DETAILS"));

        detailsCard.addView(createFieldLabel(activity, palette, "Name", m3eClassic ? 6 : 10));
        final EditText nameInput = createGlassEditText(
                activity, palette, "Enter your name", savedName, false);
        nameInput.setImeOptions(EditorInfo.IME_ACTION_NEXT);
        detailsCard.addView(m3eClassic
                ? wrapM3EInputRow(activity, palette, nameInput, 0, false, "Name", true)
                : nameInput);

        detailsCard.addView(createFieldLabel(activity, palette, "Device", m3eClassic ? 10 : 14));
        final EditText deviceInput = createGlassEditText(
                activity, palette, "Device model", defaultDevice, false);
        deviceInput.setImeOptions(EditorInfo.IME_ACTION_NEXT);
        detailsCard.addView(m3eClassic
                ? wrapM3EInputRow(activity, palette, deviceInput, 1, false, "Device", false)
                : deviceInput);

        detailsCard.addView(createFieldLabel(activity, palette, "Type", m3eClassic ? 10 : 16));
        final int[] selectedIndex = new int[]{0};
        final LinearLayout[] chipRows = new LinearLayout[CATEGORIES.length];
        final View[] radioDots = new View[CATEGORIES.length];
        final TextView[] chipLabels = new TextView[CATEGORIES.length];

        LinearLayout categoryList = new LinearLayout(activity);
        categoryList.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams catParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        catParams.topMargin = GboardM3Helper.dp(activity, m3eClassic ? 4 : 8);
        categoryList.setLayoutParams(catParams);

        for (int i = 0; i < CATEGORIES.length; i++) {
            final int idx = i;
            LinearLayout optionRow = new LinearLayout(activity);
            optionRow.setOrientation(LinearLayout.HORIZONTAL);
            optionRow.setGravity(Gravity.CENTER_VERTICAL);
            optionRow.setPadding(
                    GboardM3Helper.dp(activity, m3eClassic ? 12 : 14),
                    GboardM3Helper.dp(activity, m3eClassic ? 8 : 12),
                    GboardM3Helper.dp(activity, 14),
                    GboardM3Helper.dp(activity, m3eClassic ? 8 : 12));
            LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (i > 0) {
                rowParams.topMargin = GboardM3Helper.dp(activity, m3eClassic ? 6 : 8);
            }
            optionRow.setLayoutParams(rowParams);
            optionRow.setClickable(true);
            optionRow.setFocusable(true);

            int dotSize = GboardM3Helper.dp(activity, m3eClassic ? 20 : 18);
            View radioDot = new View(activity);
            LinearLayout.LayoutParams dotParams = new LinearLayout.LayoutParams(dotSize, dotSize);

            TextView labelView = new TextView(activity);
            labelView.setText(CATEGORIES[i]);
            labelView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
            labelView.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));

            if (m3eClassic) {
                View typeBadge = createM3EBadgeView(activity, palette, 2 + i);
                LinearLayout.LayoutParams badgeLp = (LinearLayout.LayoutParams) typeBadge.getLayoutParams();
                badgeLp.rightMargin = GboardM3Helper.dp(activity, 12);
                optionRow.addView(typeBadge);
                labelView.setLayoutParams(new LinearLayout.LayoutParams(
                        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                optionRow.addView(labelView);
                dotParams.leftMargin = GboardM3Helper.dp(activity, 12);
                radioDot.setLayoutParams(dotParams);
                optionRow.addView(radioDot);
            } else {
                dotParams.rightMargin = GboardM3Helper.dp(activity, 12);
                radioDot.setLayoutParams(dotParams);
                optionRow.addView(radioDot);
                optionRow.addView(labelView);
            }
            categoryList.addView(optionRow);

            chipRows[i] = optionRow;
            radioDots[i] = radioDot;
            chipLabels[i] = labelView;

            optionRow.setOnClickListener(v -> {
                selectedIndex[0] = idx;
                updateCategoryStyles(activity, palette, chipRows, radioDots, chipLabels, idx);
            });
        }
        updateCategoryStyles(activity, palette, chipRows, radioDots, chipLabels, 0);
        detailsCard.addView(categoryList);

        LinearLayout.LayoutParams detailsParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        detailsParams.bottomMargin = GboardM3Helper.dp(activity, m3eClassic ? 10 : 14);
        root.addView(detailsCard, detailsParams);

        // Card 2: Message Box
        LinearLayout messageCard = createGlassCard(activity, palette);
        messageCard.addView(createSectionLabel(activity, palette, "MESSAGE"));
        final EditText messageInput = createGlassEditText(
                activity, palette, "Write message .....", "", true);
        messageInput.setMinLines(m3eClassic ? 3 : 5);
        messageInput.setMaxLines(10);
        if (m3eClassic) {
            messageInput.setFilters(new InputFilter[]{new InputFilter.LengthFilter(500)});
            LinearLayout msgWrapper = wrapM3EInputRow(activity, palette, messageInput, 5, true, null, false);
            LinearLayout.LayoutParams msgWrapLp = (LinearLayout.LayoutParams) msgWrapper.getLayoutParams();
            msgWrapLp.topMargin = GboardM3Helper.dp(activity, 8);
            messageCard.addView(msgWrapper, msgWrapLp);

            View bottomAccentLine = new View(activity);
            bottomAccentLine.setBackgroundColor(GboardM3Helper.blendAlpha(palette.accent, 0.35f));
            LinearLayout.LayoutParams lineLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, GboardM3Helper.dp(activity, 1));
            lineLp.topMargin = GboardM3Helper.dp(activity, 8);
            messageCard.addView(bottomAccentLine, lineLp);

            final TextView counterView = new TextView(activity);
            counterView.setText("0 / 500");
            counterView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            counterView.setTextColor(palette.textSecondary);
            counterView.setGravity(Gravity.END);
            LinearLayout.LayoutParams cntLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            cntLp.topMargin = GboardM3Helper.dp(activity, 4);
            messageCard.addView(counterView, cntLp);

            messageInput.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) { }
                @Override
                public void afterTextChanged(Editable s) {
                    counterView.setText((s != null ? s.length() : 0) + " / 500");
                }
            });
        } else {
            LinearLayout.LayoutParams msgParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            msgParams.topMargin = GboardM3Helper.dp(activity, 10);
            messageCard.addView(messageInput, msgParams);
        }

        LinearLayout.LayoutParams messageCardParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        messageCardParams.bottomMargin = GboardM3Helper.dp(activity, m3eClassic ? 12 : 20);
        root.addView(messageCard, messageCardParams);

        // Submit Button (Nothing Red / Glassmorphism Accent / 3D Liquid Glass Pill / Material 3 Expressive Pill)
        boolean liquidGlassSubmit = GboardM3Helper.isLiquidGlassUiEnabled(activity);
        boolean nothingSubmit = GboardM3Helper.isNothingUiEnabled(activity);
        boolean glassSubmit = GboardM3Helper.isGlassmorphismUiEnabled(activity);
        View submitControl;
        if (m3eClassic) {
            final int btnInk = GboardM3Helper.colorLuminance(palette.accent) > 0.58f
                    ? 0xFF121810 : Color.WHITE;
            LinearLayout pill = new LinearLayout(activity);
            pill.setOrientation(LinearLayout.HORIZONTAL);
            pill.setGravity(Gravity.CENTER);
            pill.setBackground(GboardM3Helper.createClickableCardDrawable(
                    palette.accent, Color.TRANSPARENT, palette.ripple, GboardM3Helper.dp(activity, 999)));
            pill.setElevation(0f);
            pill.setClickable(true);
            pill.setFocusable(true);
            pill.setPadding(
                    GboardM3Helper.dp(activity, 28),
                    GboardM3Helper.dp(activity, 14),
                    GboardM3Helper.dp(activity, 28),
                    GboardM3Helper.dp(activity, 14));

            View sendIcon = createSubmitPlaneIconView(activity, btnInk);
            LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(
                    GboardM3Helper.dp(activity, 18), GboardM3Helper.dp(activity, 18));
            iconLp.rightMargin = GboardM3Helper.dp(activity, 10);
            pill.addView(sendIcon, iconLp);

            TextView submitLabel = new TextView(activity);
            submitLabel.setText("Submit");
            submitLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
            submitLabel.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            submitLabel.setTextColor(btnInk);
            pill.addView(submitLabel);

            LinearLayout.LayoutParams submitParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, GboardM3Helper.dp(activity, 54));
            submitParams.bottomMargin = GboardM3Helper.dp(activity, 8);
            root.addView(pill, submitParams);
            submitControl = pill;
        } else {
            TextView submitButton = new TextView(activity);
            submitButton.setText("Submit");
            submitButton.setGravity(Gravity.CENTER);
            submitButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
            submitButton.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            if (nothingSubmit) {
                submitButton.setTextColor(Color.WHITE);
                submitButton.setBackground(GboardM3Helper.createNothingPillButtonDrawable(activity, true));
                submitButton.setElevation(0f);
            } else if (glassSubmit) {
                submitButton.setTextColor(GboardM3Helper.colorLuminance(palette.accent) > 0.58f ? 0xFF121318 : Color.WHITE);
                submitButton.setBackground(GboardM3Helper.createGlassmorphismAccentPillDrawable(activity, palette));
                submitButton.setElevation(0f);
            } else if (liquidGlassSubmit) {
                submitButton.setTextColor(palette.isAmoled || palette.isNight ? 0xFFF5F7FF : 0xFF1A2236);
                submitButton.setBackground(GboardM3Helper.createLiquidGlassPillButtonDrawable(activity, palette));
                submitButton.setElevation(GboardM3Helper.dpF(activity, 4f));
            } else {
                float lum = (0.299f * Color.red(palette.accent)
                        + 0.587f * Color.green(palette.accent)
                        + 0.114f * Color.blue(palette.accent)) / 255f;
                submitButton.setTextColor(lum > 0.58f ? 0xFF121318 : Color.WHITE);
                submitButton.setBackground(GboardM3Helper.createClickableCardDrawable(
                        palette.accent, Color.TRANSPARENT, palette.ripple, GboardM3Helper.dp(activity, 999)));
                submitButton.setElevation(0f);
            }
            submitButton.setClickable(true);
            submitButton.setFocusable(true);
            submitButton.setPadding(
                    GboardM3Helper.dp(activity, 28),
                    GboardM3Helper.dp(activity, 14),
                    GboardM3Helper.dp(activity, 28),
                    GboardM3Helper.dp(activity, 14));

            LinearLayout.LayoutParams submitParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, GboardM3Helper.dp(activity, 52));
            submitParams.bottomMargin = GboardM3Helper.dp(activity, 8);
            root.addView(submitButton, submitParams);
            submitControl = submitButton;
        }

        submitControl.setOnClickListener(v -> submitToGitHub(
                activity,
                prefs,
                safeTrim(nameInput.getText()),
                safeTrim(deviceInput.getText()),
                selectedIndex[0],
                safeTrim(messageInput.getText()),
                messageInput));

        return root;
    }

    private static void submitToGitHub(
            Activity activity,
            SharedPreferences prefs,
            String name,
            String device,
            int categoryIdx,
            String message,
            EditText messageInput) {
        if (TextUtils.isEmpty(message)) {
            messageInput.setError("Please write a message");
            messageInput.requestFocus();
            Toast.makeText(activity, "Please write your message before submitting.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!TextUtils.isEmpty(name)) {
            prefs.edit().putString(KEY_SAVED_NAME, name).apply();
        }

        String category = CATEGORIES[Math.max(0, Math.min(categoryIdx, CATEGORIES.length - 1))];
        String label = GITHUB_LABELS[Math.max(0, Math.min(categoryIdx, GITHUB_LABELS.length - 1))];
        String resolvedName = TextUtils.isEmpty(name) ? "Anonymous User" : name;
        String resolvedDevice = TextUtils.isEmpty(device) ? buildDeviceSummary() : device;

        String firstLine = message.replace('\n', ' ').trim();
        if (firstLine.length() > 64) {
            firstLine = firstLine.substring(0, 61).trim() + "...";
        }
        String issueTitle = String.format(Locale.US, "[%s] %s", category, firstLine);

        StringBuilder body = new StringBuilder();
        body.append("## ").append(category).append('\n');
        body.append("- **Name:** ").append(resolvedName).append('\n');
        body.append("- **Device:** ").append(resolvedDevice).append('\n');
        body.append("- **App Version:** Gboard Pro v").append(BuildConfig.PATCH_VERSION)
                .append(" (18.6.3)\n");
        body.append("- **Android:** Android ").append(Build.VERSION.RELEASE)
                .append(" (SDK ").append(Build.VERSION.SDK_INT).append(")\n\n");
        body.append("### Message\n").append(message).append('\n');

        copyToClipboardQuietly(activity, body.toString());

        Uri issueUri = Uri.parse(GITHUB_ISSUES_NEW_URL)
                .buildUpon()
                .appendQueryParameter("title", issueTitle)
                .appendQueryParameter("body", body.toString())
                .appendQueryParameter("labels", label)
                .build();

        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, issueUri);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            activity.startActivity(intent);
            Toast.makeText(
                    activity,
                    "Opening GitHub with your " + category.toLowerCase(Locale.US) + "...",
                    Toast.LENGTH_LONG).show();
        } catch (Throwable err) {
            Toast.makeText(
                    activity,
                    "No browser available. Report copied to clipboard!",
                    Toast.LENGTH_LONG).show();
        }
    }

    private static void updateCategoryStyles(
            Context context,
            GboardM3Helper.Palette palette,
            LinearLayout[] chipRows,
            View[] radioDots,
            TextView[] chipLabels,
            int selectedIdx) {
        boolean liquidGlass = GboardM3Helper.isLiquidGlassUiEnabled(context);
        boolean nothingUi = GboardM3Helper.isNothingUiEnabled(context);
        boolean glassUi = GboardM3Helper.isGlassmorphismUiEnabled(context);
        boolean m3eClassic = GboardM3Helper.isM3EClassicUiEnabled(context);
        int radius = GboardM3Helper.dp(context, (liquidGlass || glassUi) ? 16 : (m3eClassic ? 14 : 12));
        for (int i = 0; i < chipRows.length; i++) {
            boolean selected = (i == selectedIdx);

            GradientDrawable rowBg = new GradientDrawable();
            rowBg.setCornerRadius(radius);
            if (nothingUi) {
                rowBg.setColor(0xFF1C1C1F);
                rowBg.setStroke(GboardM3Helper.dp(context, 1), selected ? 0xFF3A3A40 : 0xFF28282C);
            } else if (glassUi) {
                int fill = selected
                        ? GboardM3Helper.blendAlpha(palette.accent, 0.22f)
                        : (palette.isNight ? 0x1EFFFFFF : 0x78FFFFFF);
                int stroke = selected
                        ? palette.accent
                        : (palette.isNight ? 0x44FFFFFF : 0xD8FFFFFF);
                rowBg.setColor(fill);
                rowBg.setStroke(GboardM3Helper.dp(context, 1), stroke);
            } else if (m3eClassic) {
                if (selected) {
                    rowBg.setColor(GboardM3Helper.blendAlpha(palette.accent, 0.16f));
                    rowBg.setStroke(GboardM3Helper.dp(context, 2), palette.accent);
                } else {
                    rowBg.setColor(palette.surfaceAlt);
                    rowBg.setStroke(GboardM3Helper.dp(context, 1), palette.surfaceStroke);
                }
            } else if (selected) {
                int fill = liquidGlass
                        ? (palette.isAmoled ? 0x26A8C7FA : (palette.isNight ? 0x2E8AB4F8 : 0x1A283CF5))
                        : GboardM3Helper.blendAlpha(palette.accent, 0.14f);
                rowBg.setColor(fill);
                rowBg.setStroke(GboardM3Helper.dp(context, 1), palette.accent);
            } else {
                int fill = liquidGlass
                        ? (palette.isAmoled ? 0xFF10131C : (palette.isNight ? 0x1FFFFFFF : 0x66FFFFFF))
                        : palette.surfaceAlt;
                int stroke = liquidGlass
                        ? (palette.isAmoled ? 0x28FFFFFF : (palette.isNight ? 0x22FFFFFF : 0x99DCE2F4))
                        : palette.surfaceStroke;
                rowBg.setColor(fill);
                rowBg.setStroke(GboardM3Helper.dp(context, 1), stroke);
            }
            chipRows[i].setBackground(rowBg);

            if (m3eClassic) {
                View typeBadge = chipRows[i].getChildCount() > 0 ? chipRows[i].getChildAt(0) : null;
                if (typeBadge != null) {
                    if (selected) {
                        GradientDrawable selBadgeBg = new GradientDrawable();
                        selBadgeBg.setShape(GradientDrawable.OVAL);
                        selBadgeBg.setColor(GboardM3Helper.blendAlpha(palette.accent, 0.24f));
                        typeBadge.setBackground(selBadgeBg);
                        typeBadge.setTag(Boolean.TRUE);
                    } else {
                        typeBadge.setBackground(GboardM3Helper.createM3ETonalCircleDrawable(context, palette));
                        typeBadge.setTag(Boolean.FALSE);
                    }
                    typeBadge.invalidate();
                }
                if (selected) {
                    GradientDrawable outer = new GradientDrawable();
                    outer.setShape(GradientDrawable.OVAL);
                    outer.setColor(palette.surface);
                    outer.setStroke(GboardM3Helper.dp(context, 2), palette.accent);
                    GradientDrawable inner = new GradientDrawable();
                    inner.setShape(GradientDrawable.OVAL);
                    inner.setColor(palette.accent);
                    LayerDrawable ld = new LayerDrawable(new android.graphics.drawable.Drawable[]{outer, inner});
                    int inset = GboardM3Helper.dp(context, 5);
                    ld.setLayerInset(1, inset, inset, inset, inset);
                    radioDots[i].setBackground(ld);
                } else {
                    GradientDrawable dot = new GradientDrawable();
                    dot.setShape(GradientDrawable.OVAL);
                    dot.setColor(Color.TRANSPARENT);
                    dot.setStroke(GboardM3Helper.dp(context, 2), palette.textSecondary);
                    radioDots[i].setBackground(dot);
                }
                chipLabels[i].setTextColor(palette.textPrimary);
                chipLabels[i].setTypeface(Typeface.create(
                        "sans-serif-medium", selected ? Typeface.BOLD : Typeface.NORMAL));
            } else {
                GradientDrawable dot = new GradientDrawable();
                dot.setShape(GradientDrawable.OVAL);
                if (selected) {
                    dot.setColor(nothingUi ? 0xFFE82226 : palette.accent);
                    dot.setStroke(GboardM3Helper.dp(context, 3),
                            nothingUi
                                    ? 0xFF1C1C1F
                                    : (liquidGlass
                                            ? (palette.isAmoled || palette.isNight ? 0xFF0A0C12 : 0xFFFFFFFF)
                                            : palette.surface));
                } else {
                    dot.setColor(Color.TRANSPARENT);
                    dot.setStroke(GboardM3Helper.dp(context, 2), palette.textSecondary);
                }
                radioDots[i].setBackground(dot);

                chipLabels[i].setTextColor(nothingUi ? Color.WHITE : (selected ? palette.accent : palette.textPrimary));
                chipLabels[i].setTypeface(Typeface.create(
                        "sans-serif-medium", selected ? Typeface.BOLD : Typeface.NORMAL));
            }
        }
    }

    private static LinearLayout createGlassCard(Context context, GboardM3Helper.Palette palette) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(
                GboardM3Helper.dp(context, 18),
                GboardM3Helper.dp(context, 16),
                GboardM3Helper.dp(context, 18),
                GboardM3Helper.dp(context, 18));
        if (GboardM3Helper.isNothingUiEnabled(context)) {
            card.setBackground(GboardM3Helper.createNothingCardDrawable(context, 20));
            card.setElevation(0f);
        } else if (GboardM3Helper.isGlassmorphismUiEnabled(context)) {
            card.setBackground(GboardM3Helper.createGlassmorphismCardDrawable(context, palette, 22));
            card.setElevation(0f);
        } else if (GboardM3Helper.isLiquidGlassUiEnabled(context)) {
            card.setBackground(GboardM3Helper.createLiquidGlassCardDrawable(context, palette, 24, false));
            card.setElevation(GboardM3Helper.dpF(context, 2f));
        } else {
            int radiusDp = GboardM3Helper.isM3EClassicUiEnabled(context) ? 24 : 16;
            card.setBackground(GboardM3Helper.createCardDrawable(
                    palette.surface, palette.surfaceStroke, GboardM3Helper.dp(context, radiusDp)));
            card.setElevation(0f);
        }
        return card;
    }

    private static LinearLayout wrapM3EInputRow(
            final Context context, final GboardM3Helper.Palette palette,
            final EditText edit, int iconKind, boolean alignTop, String inlineLabel, boolean showClearBtn) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(alignTop ? (Gravity.TOP | Gravity.START) : Gravity.CENTER_VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(GboardM3Helper.dp(context, 14));
        bg.setColor(palette.surfaceAlt);
        row.setBackground(bg);
        row.setPadding(
                GboardM3Helper.dp(context, 12),
                GboardM3Helper.dp(context, alignTop ? 8 : 5),
                GboardM3Helper.dp(context, 12),
                GboardM3Helper.dp(context, alignTop ? 8 : 5));
        row.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        View badge = createM3EBadgeView(context, palette, iconKind);
        LinearLayout.LayoutParams bLp = (LinearLayout.LayoutParams) badge.getLayoutParams();
        bLp.rightMargin = GboardM3Helper.dp(context, 12);
        if (alignTop) {
            bLp.topMargin = GboardM3Helper.dp(context, 2);
        }
        row.addView(badge);

        edit.setBackground(null);
        if (inlineLabel != null && !inlineLabel.isEmpty()) {
            LinearLayout fieldCol = new LinearLayout(context);
            fieldCol.setOrientation(LinearLayout.VERTICAL);
            fieldCol.setLayoutParams(new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView lbl = new TextView(context);
            lbl.setText(inlineLabel);
            lbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            lbl.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            lbl.setTextColor(palette.accent);
            fieldCol.addView(lbl);

            edit.setPadding(0, GboardM3Helper.dp(context, 2), 0, GboardM3Helper.dp(context, 2));
            edit.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            fieldCol.addView(edit);
            row.addView(fieldCol);
        } else {
            edit.setPadding(0, GboardM3Helper.dp(context, 6), 0, GboardM3Helper.dp(context, 6));
            edit.setLayoutParams(new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            row.addView(edit);
        }

        if (showClearBtn) {
            TextView clearBtn = new TextView(context);
            clearBtn.setText("\u00d7");
            clearBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f);
            clearBtn.setTextColor(palette.textSecondary);
            clearBtn.setGravity(Gravity.CENTER);
            clearBtn.setClickable(true);
            clearBtn.setFocusable(true);
            clearBtn.setBackground(GboardM3Helper.createClickableCardDrawable(
                    Color.TRANSPARENT, Color.TRANSPARENT, palette.ripple, GboardM3Helper.dp(context, 999)));
            int btnPx = GboardM3Helper.dp(context, 32);
            clearBtn.setLayoutParams(new LinearLayout.LayoutParams(btnPx, btnPx));
            clearBtn.setOnClickListener(v -> edit.setText(""));
            row.addView(clearBtn);
        }
        return row;
    }

    private static View createM3EBadgeView(
            final Context context, final GboardM3Helper.Palette palette, final int kind) {
        final float u = context.getResources().getDisplayMetrics().density;
        View badge = new View(context) {
            private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Path path = new Path();
            private final RectF rect = new RectF();

            {
                paint.setStrokeCap(Paint.Cap.ROUND);
                paint.setStrokeJoin(Paint.Join.ROUND);
            }

            @Override
            protected void onDraw(Canvas canvas) {
                super.onDraw(canvas);
                float cx = getWidth() / 2f;
                float cy = getHeight() / 2f;
                boolean sel = Boolean.TRUE.equals(getTag());
                paint.setColor((kind == 0 || kind == 1 || sel) ? palette.accent : palette.textPrimary);
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(1.55f * u);
                switch (kind) {
                    case 0: // Name: person outline
                        canvas.drawCircle(cx, cy - 2.8f * u, 2.5f * u, paint);
                        rect.set(cx - 4.8f * u, cy + 1.0f * u, cx + 4.8f * u, cy + 7.4f * u);
                        canvas.drawArc(rect, 180f, 180f, false, paint);
                        break;
                    case 1: // Device: phone outline
                        rect.set(cx - 3.8f * u, cy - 6.0f * u, cx + 3.8f * u, cy + 6.0f * u);
                        canvas.drawRoundRect(rect, 1.4f * u, 1.4f * u, paint);
                        paint.setStyle(Paint.Style.FILL);
                        canvas.drawCircle(cx, cy + 4.0f * u, 0.75f * u, paint);
                        break;
                    case 2: // Feature request: sparkle
                        paint.setStyle(Paint.Style.FILL);
                        path.reset();
                        path.moveTo(cx, cy - 6.2f * u);
                        path.lineTo(cx + 1.6f * u, cy - 1.6f * u);
                        path.lineTo(cx + 6.2f * u, cy);
                        path.lineTo(cx + 1.6f * u, cy + 1.6f * u);
                        path.lineTo(cx, cy + 6.2f * u);
                        path.lineTo(cx - 1.6f * u, cy + 1.6f * u);
                        path.lineTo(cx - 6.2f * u, cy);
                        path.lineTo(cx - 1.6f * u, cy - 1.6f * u);
                        path.close();
                        canvas.drawPath(path, paint);
                        break;
                    case 3: // Bug report: beetle outline
                        rect.set(cx - 3.2f * u, cy - 3.6f * u, cx + 3.2f * u, cy + 5.2f * u);
                        canvas.drawOval(rect, paint);
                        canvas.drawLine(cx - 5.2f * u, cy - 1.0f * u, cx + 5.2f * u, cy - 1.0f * u, paint);
                        canvas.drawLine(cx - 5.2f * u, cy + 2.2f * u, cx + 5.2f * u, cy + 2.2f * u, paint);
                        canvas.drawLine(cx - 2.0f * u, cy - 5.4f * u, cx - 1.0f * u, cy - 3.6f * u, paint);
                        canvas.drawLine(cx + 2.0f * u, cy - 5.4f * u, cx + 1.0f * u, cy - 3.6f * u, paint);
                        break;
                    case 4: // Feedback: speech bubble with lines
                        rect.set(cx - 5.4f * u, cy - 4.6f * u, cx + 5.4f * u, cy + 3.4f * u);
                        canvas.drawRoundRect(rect, 1.5f * u, 1.5f * u, paint);
                        canvas.drawLine(cx - 2.8f * u, cy - 1.6f * u, cx + 2.8f * u, cy - 1.6f * u, paint);
                        canvas.drawLine(cx - 2.8f * u, cy + 0.8f * u, cx + 1.6f * u, cy + 0.8f * u, paint);
                        break;
                    default: // Message: chat bubble with pencil stroke
                        rect.set(cx - 5.4f * u, cy - 4.8f * u, cx + 5.4f * u, cy + 3.8f * u);
                        canvas.drawRoundRect(rect, 1.5f * u, 1.5f * u, paint);
                        canvas.drawLine(cx - 2.6f * u, cy + 1.2f * u, cx + 2.6f * u, cy - 2.4f * u, paint);
                        break;
                }
            }
        };
        int sizePx = GboardM3Helper.dp(context, 36);
        badge.setLayoutParams(new LinearLayout.LayoutParams(sizePx, sizePx));
        badge.setBackground(GboardM3Helper.createM3ETonalCircleDrawable(context, palette));
        return badge;
    }

    private static View createSubmitPlaneIconView(final Context context, final int tint) {
        final float u = context.getResources().getDisplayMetrics().density;
        return new View(context) {
            private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Path path = new Path();

            {
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(1.8f * u);
                paint.setStrokeCap(Paint.Cap.ROUND);
                paint.setStrokeJoin(Paint.Join.ROUND);
            }

            @Override
            protected void onDraw(Canvas canvas) {
                super.onDraw(canvas);
                float cx = getWidth() / 2f;
                float cy = getHeight() / 2f;
                paint.setColor(tint);
                path.reset();
                path.moveTo(cx - 6.6f * u, cy - 5.2f * u);
                path.lineTo(cx + 6.8f * u, cy);
                path.lineTo(cx - 6.6f * u, cy + 5.2f * u);
                path.lineTo(cx - 3.6f * u, cy);
                path.close();
                canvas.drawPath(path, paint);
                canvas.drawLine(cx - 3.6f * u, cy, cx + 1.6f * u, cy, paint);
            }
        };
    }

    private static TextView createSectionLabel(
            Context context, GboardM3Helper.Palette palette, String text) {
        TextView tv = new TextView(context);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        tv.setLetterSpacing(0.08f);
        boolean nothingUi = GboardM3Helper.isNothingUiEnabled(context);
        Typeface dotTf = nothingUi ? GboardM3Helper.getNothingDotTypeface(context) : null;
        tv.setTypeface(dotTf != null ? dotTf : Typeface.create("sans-serif-medium", Typeface.BOLD));
        tv.setTextColor(nothingUi ? 0xFFE0E0E5 : palette.accent);
        return tv;
    }

    private static TextView createFieldLabel(
            Context context, GboardM3Helper.Palette palette, String text, int topMarginDp) {
        TextView tv = new TextView(context);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        tv.setTextColor(palette.textSecondary);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = GboardM3Helper.dp(context, topMarginDp);
        lp.bottomMargin = GboardM3Helper.dp(context, 6);
        tv.setLayoutParams(lp);
        return tv;
    }

    private static EditText createGlassEditText(
            Context context,
            GboardM3Helper.Palette palette,
            String hint,
            String initialValue,
            boolean multiline) {
        EditText edit = new EditText(context);
        edit.setHint(hint);
        edit.setText(initialValue);
        edit.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        edit.setTextColor(palette.textPrimary);
        edit.setHintTextColor(GboardM3Helper.blendAlpha(palette.textSecondary, 0.72f));
        edit.setPadding(
                GboardM3Helper.dp(context, 14),
                GboardM3Helper.dp(context, 12),
                GboardM3Helper.dp(context, 14),
                GboardM3Helper.dp(context, 12));
        if (multiline) {
            edit.setSingleLine(false);
            edit.setGravity(Gravity.TOP | Gravity.START);
            edit.setInputType(InputType.TYPE_CLASS_TEXT
                    | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                    | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        } else {
            edit.setSingleLine(true);
            edit.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
            edit.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        }

        boolean liquidGlass = GboardM3Helper.isLiquidGlassUiEnabled(context);
        boolean glassUi = GboardM3Helper.isGlassmorphismUiEnabled(context);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(GboardM3Helper.dp(context, (liquidGlass || glassUi) ? 14 : 12));
        int fill = glassUi
                ? (palette.isNight ? 0x20FFFFFF : 0x86FFFFFF)
                : (liquidGlass
                        ? (palette.isAmoled ? 0xFF10131C : (palette.isNight ? 0xFF232736 : 0xB8FFFFFF))
                        : palette.surfaceAlt);
        int stroke = glassUi
                ? (palette.isNight ? 0x48FFFFFF : 0xD8FFFFFF)
                : (liquidGlass
                        ? (palette.isAmoled ? 0x33A8C7FA : (palette.isNight ? 0x30FFFFFF : 0xFFCFD6EC))
                        : palette.surfaceStroke);
        bg.setColor(fill);
        bg.setStroke(GboardM3Helper.dp(context, 1), stroke);
        edit.setBackground(bg);

        edit.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return edit;
    }

    private static String buildDeviceSummary() {
        String manufacturer = Build.MANUFACTURER != null ? Build.MANUFACTURER.trim() : "";
        String model = Build.MODEL != null ? Build.MODEL.trim() : "";
        String combined;
        if (!TextUtils.isEmpty(manufacturer)
                && !model.toLowerCase(Locale.US).startsWith(manufacturer.toLowerCase(Locale.US))) {
            combined = capitalize(manufacturer) + " " + model;
        } else {
            combined = !TextUtils.isEmpty(model) ? model : "Android Device";
        }
        return combined + " (Android " + Build.VERSION.RELEASE + ")";
    }

    private static String capitalize(String value) {
        if (TextUtils.isEmpty(value)) {
            return value;
        }
        return Character.toUpperCase(value.charAt(0)) + value.substring(1);
    }

    private static String safeTrim(CharSequence text) {
        return text == null ? "" : text.toString().trim();
    }

    private static void copyToClipboardQuietly(Context context, String text) {
        try {
            ClipboardManager cm = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText("Gboard Pro Feedback", text));
            }
        } catch (Throwable ignored) {
        }
    }
}
