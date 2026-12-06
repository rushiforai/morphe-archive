// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketSheetComponents.java
// Java / Android API 26+ / Reusable Locket-styled bottom-sheet cards, icon badges, pills, and rows

package io.github.ryuuseiakira.locket.extension;

import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Composable Android View factories styled after Locket's {@code AccountManagementSheet}.
 */
final class LocketSheetComponents {

    private static final String TAG_CARD_DIVIDER = "lp_card_divider";

    interface ToggleListener {
        void onChanged(boolean checked);
    }

    /** Manages a collapsible nested sub-options tray and its live summary trigger beneath a feature row. */
    static final class OptionGroupViews {
        final View summaryTrigger;
        final TextView summaryLabel;
        final ImageView chevronIcon;
        final LinearLayout trayContainer;
        private final LocketTheme theme;
        private boolean userExpanded;
        private boolean searchForced;
        private boolean expanded;
        private boolean active = true;
        private boolean groupVisible = true;

        OptionGroupViews(
                LocketTheme theme,
                View summaryTrigger,
                TextView summaryLabel,
                ImageView chevronIcon,
                LinearLayout trayContainer
        ) {
            this.theme = theme;
            this.summaryTrigger = summaryTrigger;
            this.summaryLabel = summaryLabel;
            this.chevronIcon = chevronIcon;
            this.trayContainer = trayContainer;
        }

        void toggleExpanded() {
            if (!active) {
                return;
            }
            if (searchForced) {
                searchForced = false;
                userExpanded = !expanded;
            } else {
                userExpanded = !userExpanded;
            }
            applyExpansionState(true);
        }

        void setSearchExpanded(boolean forceOpen) {
            if (this.searchForced == forceOpen) {
                if (groupVisible) {
                    applyExpansionState(false);
                }
                return;
            }
            this.searchForced = forceOpen;
            if (groupVisible) {
                applyExpansionState(false);
            }
        }

        void setGroupVisible(boolean visible) {
            this.groupVisible = visible;
            if (!visible) {
                summaryTrigger.setVisibility(View.GONE);
                trayContainer.animate().cancel();
                trayContainer.setVisibility(View.GONE);
                return;
            }
            summaryTrigger.setVisibility(View.VISIBLE);
            applyExpansionState(false);
        }

        private void applyExpansionState(boolean animate) {
            boolean target = searchForced || (userExpanded && active);
            float targetTrayAlpha = active ? 1f : 0.45f;
            boolean alreadyMatches = expanded == target
                    && (target
                    ? trayContainer.getVisibility() == View.VISIBLE
                    : trayContainer.getVisibility() == View.GONE);
            if (alreadyMatches) {
                if (target) {
                    trayContainer.setAlpha(targetTrayAlpha);
                }
                return;
            }
            expanded = target;

            LinearLayout.LayoutParams triggerLp = (LinearLayout.LayoutParams) summaryTrigger.getLayoutParams();
            triggerLp.bottomMargin = theme.dp(expanded ? 6 : 12);
            summaryTrigger.setLayoutParams(triggerLp);

            if (chevronIcon != null) {
                float targetRot = expanded ? 180f : 0f;
                if (animate) {
                    chevronIcon.animate()
                            .rotation(targetRot)
                            .setDuration(180L)
                            .setInterpolator(new DecelerateInterpolator())
                            .start();
                } else {
                    chevronIcon.animate().cancel();
                    chevronIcon.setRotation(targetRot);
                }
            }

            if (expanded) {
                trayContainer.setVisibility(View.VISIBLE);
                if (animate) {
                    trayContainer.setAlpha(0f);
                    trayContainer.animate()
                            .alpha(targetTrayAlpha)
                            .setDuration(160L)
                            .setInterpolator(new DecelerateInterpolator())
                            .start();
                } else {
                    trayContainer.animate().cancel();
                    trayContainer.setAlpha(targetTrayAlpha);
                }
            } else {
                trayContainer.animate().cancel();
                trayContainer.setVisibility(View.GONE);
            }
        }

        void setActive(boolean isActive) {
            this.active = isActive;
            if (!isActive && userExpanded) {
                userExpanded = false;
            }
            summaryTrigger.setEnabled(isActive);
            summaryTrigger.setClickable(isActive);
            summaryTrigger.setAlpha(isActive ? 1.0f : 0.45f);
            setEnabledRecursive(trayContainer, isActive);
            if (groupVisible) {
                applyExpansionState(false);
            }
        }

        void refreshSummary(String text) {
            summaryLabel.setText(text);
        }

        private static void setEnabledRecursive(View view, boolean enabled) {
            view.setEnabled(enabled);
            if (view instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) view;
                for (int i = 0; i < group.getChildCount(); i++) {
                    setEnabledRecursive(group.getChildAt(i), enabled);
                }
            }
        }
    }

    private final LocketTheme theme;

    LocketSheetComponents(LocketTheme theme) {
        this.theme = theme;
    }

    View buildGrabber() {
        FrameLayout wrapper = new FrameLayout(theme.context);
        wrapper.setPadding(0, theme.dp(10), 0, theme.dp(4));
        View pill = new View(theme.context);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(LocketTheme.COLOR_WHITE_20);
        bg.setCornerRadius(theme.dp(3));
        pill.setBackground(bg);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(theme.dp(38), theme.dp(5));
        lp.gravity = Gravity.CENTER_HORIZONTAL;
        pill.setLayoutParams(lp);
        wrapper.addView(pill);
        return wrapper;
    }

    LinearLayout buildCard() {
        LinearLayout card = new LinearLayout(theme.context);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(theme.buildCardBackground());
        return card;
    }

    TextView addSection(LinearLayout parent, String titleText, LinearLayout card) {
        TextView label = new TextView(theme.context);
        label.setText(titleText);
        label.setTextColor(LocketTheme.COLOR_WHITE_50);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        label.setTypeface(theme.fontBold);
        label.setLetterSpacing(0.06f);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = theme.dp(16);
        lp.bottomMargin = theme.dp(8);
        lp.leftMargin = theme.dp(8);
        label.setLayoutParams(lp);
        parent.addView(label);
        parent.addView(card);
        return label;
    }

    /**
     * Synchronizes hairline divider visibility inside a filtered {@code card} so dividers appear
     * strictly between visible content rows (never at the top or bottom). Returns {@code true} if
     * the card has at least one visible non-divider child.
     */
    boolean syncCardDividers(LinearLayout card) {
        if (card == null) {
            return false;
        }
        int count = card.getChildCount();
        boolean[] hasVisibleBelow = new boolean[count];
        boolean seenBelow = false;
        for (int i = count - 1; i >= 0; i--) {
            hasVisibleBelow[i] = seenBelow;
            View child = card.getChildAt(i);
            if (!TAG_CARD_DIVIDER.equals(child.getTag()) && child.getVisibility() == View.VISIBLE) {
                seenBelow = true;
            }
        }
        boolean seenAbove = false;
        boolean anyVisible = false;
        for (int i = 0; i < count; i++) {
            View child = card.getChildAt(i);
            if (TAG_CARD_DIVIDER.equals(child.getTag())) {
                child.setVisibility(seenAbove && hasVisibleBelow[i] ? View.VISIBLE : View.GONE);
            } else if (child.getVisibility() == View.VISIBLE) {
                seenAbove = true;
                anyVisible = true;
            }
        }
        return anyVisible;
    }

    View buildIconBadge(String drawableName, int tintColor, int bgColor, int containerSize, int iconSize) {
        FrameLayout badge = new FrameLayout(theme.context);
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(bgColor);
        badge.setBackground(circle);
        badge.setLayoutParams(new LinearLayout.LayoutParams(containerSize, containerSize));

        Drawable drawable = theme.loadLocketDrawable(drawableName);
        if (drawable != null) {
            ImageView iv = new ImageView(theme.context);
            Drawable mutated = drawable.mutate();
            mutated.setColorFilter(tintColor, PorterDuff.Mode.SRC_IN);
            iv.setImageDrawable(mutated);
            iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            FrameLayout.LayoutParams ivLp = new FrameLayout.LayoutParams(iconSize, iconSize);
            ivLp.gravity = Gravity.CENTER;
            iv.setLayoutParams(ivLp);
            badge.addView(iv);
        } else {
            View dot = new View(theme.context);
            GradientDrawable dotBg = new GradientDrawable();
            dotBg.setShape(GradientDrawable.OVAL);
            dotBg.setColor(tintColor);
            dot.setBackground(dotBg);
            FrameLayout.LayoutParams dotLp = new FrameLayout.LayoutParams(theme.dp(8), theme.dp(8));
            dotLp.gravity = Gravity.CENTER;
            dot.setLayoutParams(dotLp);
            badge.addView(dot);
        }
        return badge;
    }

    TextView buildPill(String text, int bgColor, int textColor) {
        TextView pill = new TextView(theme.context);
        pill.setText(text);
        pill.setTextColor(textColor);
        pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 9);
        pill.setTypeface(theme.fontBold);
        pill.setLetterSpacing(0.05f);
        pill.setPadding(theme.dp(7), theme.dp(2), theme.dp(7), theme.dp(2));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgColor);
        bg.setCornerRadius(theme.dp(8));
        pill.setBackground(bg);
        return pill;
    }

    View addToggleRow(
            LinearLayout card,
            String iconName,
            int iconTint,
            int iconBg,
            String titleText,
            String subtitleText,
            LocketPatchFeature.ToggleMode mode,
            boolean initialChecked,
            ToggleListener listener,
            Runnable onRestartRequired
    ) {
        addDivider(card);

        LinearLayout row = new LinearLayout(theme.context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(theme.dp(14), theme.dp(13), theme.dp(14), theme.dp(13));
        if (listener != null) {
            row.setBackground(theme.buildRowRipple());
        }

        View badge = buildIconBadge(iconName, iconTint, iconBg, theme.dp(36), theme.dp(18));
        LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(theme.dp(36), theme.dp(36));
        badgeLp.rightMargin = theme.dp(14);
        badge.setLayoutParams(badgeLp);
        row.addView(badge);

        LinearLayout textCol = new LinearLayout(theme.context);
        textCol.setOrientation(LinearLayout.VERTICAL);
        textCol.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        textCol.setPadding(0, 0, theme.dp(10), 0);

        LinearLayout titleRow = new LinearLayout(theme.context);
        titleRow.setOrientation(LinearLayout.HORIZONTAL);
        titleRow.setGravity(Gravity.CENTER_VERTICAL);
        titleRow.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView title = new TextView(theme.context);
        title.setText(titleText);
        title.setTextColor(listener == null ? LocketTheme.COLOR_WHITE_60 : LocketTheme.COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        title.setTypeface(theme.fontSemibold);
        title.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        titleRow.addView(title);

        TextView modePill = buildPill(mode.label, mode.bgColor, mode.textColor);
        LinearLayout.LayoutParams pillLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pillLp.leftMargin = theme.dp(8);
        modePill.setLayoutParams(pillLp);
        titleRow.addView(modePill);
        textCol.addView(titleRow);

        TextView subtitle = new TextView(theme.context);
        subtitle.setText(subtitleText);
        subtitle.setTextColor(LocketTheme.COLOR_WHITE_60);
        subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        subtitle.setTypeface(theme.fontMedium);
        subtitle.setPadding(0, theme.dp(3), 0, 0);
        textCol.addView(subtitle);

        row.addView(textCol);

        LocketToggleView toggle = new LocketToggleView(theme.context, initialChecked);
        if (listener == null) {
            toggle.setEnabled(false);
            toggle.setAlpha(0.45f);
        } else {
            toggle.setOnToggleListener(isChecked -> {
                listener.onChanged(isChecked);
                if (mode.needsRestart && onRestartRequired != null) {
                    onRestartRequired.run();
                }
            });
            row.setOnClickListener(v -> toggle.toggle());
        }
        row.addView(toggle);
        card.addView(row);
        return row;
    }

    TextView addActionRow(
            LinearLayout card,
            String iconName,
            int iconTint,
            int iconBg,
            String titleText,
            String subtitleText,
            int titleColor,
            Runnable action
    ) {
        addDivider(card);

        LinearLayout row = new LinearLayout(theme.context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(theme.dp(14), theme.dp(13), theme.dp(14), theme.dp(13));
        row.setBackground(theme.buildRowRipple());
        row.setOnClickListener(v -> action.run());

        View badge = buildIconBadge(iconName, iconTint, iconBg, theme.dp(36), theme.dp(18));
        LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(theme.dp(36), theme.dp(36));
        badgeLp.rightMargin = theme.dp(14);
        badge.setLayoutParams(badgeLp);
        row.addView(badge);

        LinearLayout textCol = new LinearLayout(theme.context);
        textCol.setOrientation(LinearLayout.VERTICAL);
        textCol.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView title = new TextView(theme.context);
        title.setText(titleText);
        title.setTextColor(titleColor);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        title.setTypeface(theme.fontSemibold);
        textCol.addView(title);

        TextView subtitle = new TextView(theme.context);
        subtitle.setText(subtitleText);
        subtitle.setTextColor(LocketTheme.COLOR_WHITE_60);
        subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        subtitle.setTypeface(theme.fontMedium);
        subtitle.setPadding(0, theme.dp(2), 0, 0);
        textCol.addView(subtitle);

        row.addView(textCol);
        card.addView(row);
        return subtitle;
    }

    /**
     * Adds a top-level mode-choice row (icon badge + title + mode pill + subtitle + gold value chip),
     * returning the value chip so callers can update its text in place when the picker closes.
     */
    TextView addModeChoiceRow(
            LinearLayout card,
            String iconName,
            int iconTint,
            int iconBg,
            String titleText,
            String subtitleText,
            LocketPatchFeature.ToggleMode mode,
            String initialValueText,
            Runnable onClick
    ) {
        addDivider(card);

        LinearLayout row = new LinearLayout(theme.context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(theme.dp(14), theme.dp(13), theme.dp(14), theme.dp(13));
        row.setBackground(theme.buildRowRipple());
        row.setOnClickListener(v -> onClick.run());

        View badge = buildIconBadge(iconName, iconTint, iconBg, theme.dp(36), theme.dp(18));
        LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(theme.dp(36), theme.dp(36));
        badgeLp.rightMargin = theme.dp(14);
        badge.setLayoutParams(badgeLp);
        row.addView(badge);

        LinearLayout textCol = new LinearLayout(theme.context);
        textCol.setOrientation(LinearLayout.VERTICAL);
        textCol.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        textCol.setPadding(0, 0, theme.dp(10), 0);

        LinearLayout titleRow = new LinearLayout(theme.context);
        titleRow.setOrientation(LinearLayout.HORIZONTAL);
        titleRow.setGravity(Gravity.CENTER_VERTICAL);
        titleRow.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView title = new TextView(theme.context);
        title.setText(titleText);
        title.setTextColor(LocketTheme.COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        title.setTypeface(theme.fontSemibold);
        title.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        titleRow.addView(title);

        TextView modePill = buildPill(mode.label, mode.bgColor, mode.textColor);
        LinearLayout.LayoutParams pillLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pillLp.leftMargin = theme.dp(8);
        modePill.setLayoutParams(pillLp);
        titleRow.addView(modePill);
        textCol.addView(titleRow);

        TextView subtitle = new TextView(theme.context);
        subtitle.setText(subtitleText);
        subtitle.setTextColor(LocketTheme.COLOR_WHITE_60);
        subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        subtitle.setTypeface(theme.fontMedium);
        subtitle.setPadding(0, theme.dp(3), 0, 0);
        textCol.addView(subtitle);

        row.addView(textCol);

        TextView valueChip = new TextView(theme.context);
        valueChip.setText(initialValueText);
        valueChip.setTextColor(LocketTheme.COLOR_GOLD_LIGHT);
        valueChip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        valueChip.setTypeface(theme.fontBold);
        valueChip.setPadding(theme.dp(10), theme.dp(5), theme.dp(10), theme.dp(5));
        GradientDrawable chipBg = new GradientDrawable();
        chipBg.setColor(LocketTheme.COLOR_GOLD_TINT);
        chipBg.setCornerRadius(theme.dp(10));
        chipBg.setStroke(theme.dp(1), LocketTheme.COLOR_GOLD_STROKE);
        valueChip.setBackground(chipBg);
        row.addView(valueChip);

        card.addView(row);
        return valueChip;
    }

    /**
     * Adds a compact live summary trigger strip and a collapsed-by-default recessed sub-card
     * beneath its parent feature row.
     */
    OptionGroupViews addCollapsibleOptionGroup(
            LinearLayout card,
            String initialSummaryText
    ) {
        LinearLayout trigger = new LinearLayout(theme.context);
        trigger.setOrientation(LinearLayout.HORIZONTAL);
        trigger.setGravity(Gravity.CENTER_VERTICAL);
        trigger.setPadding(theme.dp(11), theme.dp(7), theme.dp(8), theme.dp(7));
        trigger.setBackground(theme.buildSummaryStripBackground());
        trigger.setForeground(theme.buildRowRipple());
        LinearLayout.LayoutParams triggerLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        triggerLp.leftMargin = theme.dp(64);
        triggerLp.rightMargin = theme.dp(14);
        triggerLp.bottomMargin = theme.dp(12);
        trigger.setLayoutParams(triggerLp);

        TextView summaryLabel = new TextView(theme.context);
        summaryLabel.setText(initialSummaryText);
        summaryLabel.setTextColor(LocketTheme.COLOR_WHITE_60);
        summaryLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        summaryLabel.setTypeface(theme.fontMedium);
        summaryLabel.setSingleLine(true);
        summaryLabel.setEllipsize(TextUtils.TruncateAt.END);
        summaryLabel.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        trigger.addView(summaryLabel);

        ImageView chevron = buildTintedIcon("ic_expand_more_22px", LocketTheme.COLOR_WHITE_50, theme.dp(16));
        if (chevron != null) {
            LinearLayout.LayoutParams chevLp = new LinearLayout.LayoutParams(theme.dp(16), theme.dp(16));
            chevLp.leftMargin = theme.dp(6);
            chevron.setLayoutParams(chevLp);
            trigger.addView(chevron);
        }

        card.addView(trigger);

        LinearLayout tray = new LinearLayout(theme.context);
        tray.setOrientation(LinearLayout.VERTICAL);
        tray.setBackground(theme.buildSubCardBackground());
        tray.setVisibility(View.GONE);
        LinearLayout.LayoutParams trayLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        trayLp.leftMargin = theme.dp(14);
        trayLp.rightMargin = theme.dp(14);
        trayLp.bottomMargin = theme.dp(12);
        tray.setLayoutParams(trayLp);
        card.addView(tray);

        final OptionGroupViews group = new OptionGroupViews(theme, trigger, summaryLabel, chevron, tray);
        trigger.setOnClickListener(v -> group.toggleExpanded());
        return group;
    }

    /**
     * Adds a compact choice or emoji-preview option row inside a recessed {@code trayContainer},
     * returning the value {@link TextView} so callers can refresh it in place.
     */
    TextView addOptionValueRow(
            LinearLayout tray,
            String titleText,
            String initialValueText,
            boolean isEmojiPreview,
            Runnable onClick
    ) {
        addSubDivider(tray);

        if (isEmojiPreview) {
            LinearLayout col = new LinearLayout(theme.context);
            col.setOrientation(LinearLayout.VERTICAL);
            col.setPadding(theme.dp(14), theme.dp(11), theme.dp(12), theme.dp(11));
            col.setBackground(theme.buildRowRipple());
            col.setOnClickListener(v -> onClick.run());

            LinearLayout header = new LinearLayout(theme.context);
            header.setOrientation(LinearLayout.HORIZONTAL);
            header.setGravity(Gravity.CENTER_VERTICAL);

            TextView title = new TextView(theme.context);
            title.setText(titleText);
            title.setTextColor(LocketTheme.COLOR_WHITE);
            title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            title.setTypeface(theme.fontSemibold);
            title.setLayoutParams(new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            header.addView(title);

            TextView editHint = new TextView(theme.context);
            editHint.setText("Edit");
            editHint.setTextColor(LocketTheme.COLOR_GOLD_LIGHT);
            editHint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            editHint.setTypeface(theme.fontSemibold);
            header.addView(editHint);

            ImageView chevron = buildTintedIcon("ic_chevron_right", LocketTheme.COLOR_WHITE_50, theme.dp(14));
            if (chevron != null) {
                LinearLayout.LayoutParams chevLp = new LinearLayout.LayoutParams(theme.dp(14), theme.dp(14));
                chevLp.leftMargin = theme.dp(4);
                chevron.setLayoutParams(chevLp);
                header.addView(chevron);
            }
            col.addView(header);

            TextView preview = new TextView(theme.context);
            preview.setText(initialValueText);
            preview.setTextColor(LocketTheme.COLOR_WHITE);
            preview.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            preview.setSingleLine(true);
            preview.setEllipsize(TextUtils.TruncateAt.END);
            preview.setPadding(theme.dp(10), theme.dp(6), theme.dp(10), theme.dp(6));
            preview.setBackground(theme.buildValueChipBackground());
            LinearLayout.LayoutParams prevLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            prevLp.topMargin = theme.dp(7);
            preview.setLayoutParams(prevLp);
            col.addView(preview);

            tray.addView(col);
            return preview;
        }

        LinearLayout row = new LinearLayout(theme.context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(theme.dp(14), theme.dp(11), theme.dp(12), theme.dp(11));
        row.setBackground(theme.buildRowRipple());
        row.setOnClickListener(v -> onClick.run());

        TextView title = new TextView(theme.context);
        title.setText(titleText);
        title.setTextColor(LocketTheme.COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        title.setTypeface(theme.fontSemibold);
        title.setSingleLine(true);
        title.setEllipsize(TextUtils.TruncateAt.END);
        title.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        title.setPadding(0, 0, theme.dp(10), 0);
        row.addView(title);

        TextView valueChip = new TextView(theme.context);
        valueChip.setText(initialValueText);
        valueChip.setTextColor(LocketTheme.COLOR_GOLD_LIGHT);
        valueChip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        valueChip.setTypeface(theme.fontBold);
        valueChip.setPadding(theme.dp(9), theme.dp(4), theme.dp(9), theme.dp(4));
        valueChip.setBackground(theme.buildValueChipBackground());
        row.addView(valueChip);

        ImageView chevron = buildTintedIcon("ic_chevron_right", LocketTheme.COLOR_WHITE_50, theme.dp(14));
        if (chevron != null) {
            LinearLayout.LayoutParams chevLp = new LinearLayout.LayoutParams(theme.dp(14), theme.dp(14));
            chevLp.leftMargin = theme.dp(5);
            chevron.setLayoutParams(chevLp);
            row.addView(chevron);
        }

        tray.addView(row);
        return valueChip;
    }

    /** Adds a compact boolean sub-option toggle row inside a recessed {@code trayContainer}. */
    View addOptionToggleRow(
            LinearLayout tray,
            String titleText,
            String subtitleText,
            boolean initialChecked,
            ToggleListener listener,
            Runnable onRestartRequired
    ) {
        addSubDivider(tray);

        LinearLayout row = new LinearLayout(theme.context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(theme.dp(14), theme.dp(10), theme.dp(12), theme.dp(10));
        row.setBackground(theme.buildRowRipple());

        LinearLayout textCol = new LinearLayout(theme.context);
        textCol.setOrientation(LinearLayout.VERTICAL);
        textCol.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        textCol.setPadding(0, 0, theme.dp(10), 0);

        TextView title = new TextView(theme.context);
        title.setText(titleText);
        title.setTextColor(LocketTheme.COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        title.setTypeface(theme.fontSemibold);
        textCol.addView(title);

        if (subtitleText != null && !subtitleText.isEmpty()) {
            TextView subtitle = new TextView(theme.context);
            subtitle.setText(subtitleText);
            subtitle.setTextColor(LocketTheme.COLOR_WHITE_50);
            subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            subtitle.setTypeface(theme.fontMedium);
            subtitle.setPadding(0, theme.dp(2), 0, 0);
            textCol.addView(subtitle);
        }

        row.addView(textCol);

        LocketToggleView toggle = new LocketToggleView(theme.context, initialChecked, true);
        toggle.setOnToggleListener(isChecked -> {
            listener.onChanged(isChecked);
            if (onRestartRequired != null) {
                onRestartRequired.run();
            }
        });
        row.setOnClickListener(v -> toggle.toggle());
        row.addView(toggle);

        tray.addView(row);
        return row;
    }

    ImageView buildTintedIcon(String drawableName, int tintColor, int sizePx) {
        Drawable drawable = theme.loadLocketDrawable(drawableName);
        if (drawable == null) {
            return null;
        }
        ImageView iv = new ImageView(theme.context);
        Drawable mutated = drawable.mutate();
        mutated.setColorFilter(tintColor, PorterDuff.Mode.SRC_IN);
        iv.setImageDrawable(mutated);
        iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
        iv.setLayoutParams(new LinearLayout.LayoutParams(sizePx, sizePx));
        return iv;
    }

    private void addSubDivider(LinearLayout tray) {
        if (tray.getChildCount() == 0) {
            return;
        }
        View divider = new View(theme.context);
        divider.setBackgroundColor(LocketTheme.COLOR_WHITE_06);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 1);
        lp.leftMargin = theme.dp(14);
        lp.rightMargin = theme.dp(14);
        divider.setLayoutParams(lp);
        tray.addView(divider);
    }

    private void addDivider(LinearLayout card) {
        if (card.getChildCount() == 0) {
            return;
        }
        View divider = new View(theme.context);
        divider.setTag(TAG_CARD_DIVIDER);
        divider.setBackgroundColor(LocketTheme.COLOR_WHITE_08);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 1);
        lp.leftMargin = theme.dp(64);
        lp.rightMargin = theme.dp(16);
        divider.setLayoutParams(lp);
        card.addView(divider);
    }
}
