/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketSheetComponents.java
// Java / Android API 26+ / Reusable Locket-styled bottom-sheet cards, icon badges, pills, and rows

package app.zaxor.extension.locket;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.zaxor.aurora.AuroraComponents;
import app.zaxor.aurora.AuroraGraphics;
import app.zaxor.aurora.AuroraMotion;
import app.zaxor.aurora.AuroraTokens;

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
        bg.setColor(AuroraTokens.withAlpha(theme.aurora.textMuted, 110));
        bg.setCornerRadius(theme.dp(3));
        pill.setBackground(bg);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(theme.dp(42), theme.dp(5));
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
        label.setTextColor(theme.aurora.accentInk);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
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

    View buildCustomIconBadge(Drawable iconDrawable, int bgColor, int containerSize, int iconSize) {
        FrameLayout badge = new FrameLayout(theme.context);
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(bgColor);
        badge.setBackground(circle);
        badge.setLayoutParams(new LinearLayout.LayoutParams(containerSize, containerSize));

        if (iconDrawable != null) {
            ImageView iv = new ImageView(theme.context);
            iv.setImageDrawable(iconDrawable);
            iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            FrameLayout.LayoutParams ivLp = new FrameLayout.LayoutParams(iconSize, iconSize);
            ivLp.gravity = Gravity.CENTER;
            iv.setLayoutParams(ivLp);
            badge.addView(iv);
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
        title.setTextColor(listener == null ? theme.aurora.textSecondary : theme.aurora.textPrimary);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        title.setTypeface(theme.fontSemibold);
        title.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        titleRow.addView(title);

        TextView modePill = buildPill(LocketI18n.toggleModeLabel(mode), mode.bgColor, mode.textColor);
        LinearLayout.LayoutParams pillLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pillLp.leftMargin = theme.dp(8);
        modePill.setLayoutParams(pillLp);
        titleRow.addView(modePill);
        textCol.addView(titleRow);

        TextView subtitle = new TextView(theme.context);
        subtitle.setText(subtitleText);
        subtitle.setTextColor(theme.aurora.textSecondary);
        subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        subtitle.setTypeface(theme.fontMedium);
        subtitle.setPadding(0, theme.dp(3), 0, 0);
        textCol.addView(subtitle);

        final LocketToggleView toggle = new LocketToggleView(theme.context, initialChecked);
        final String uiLang = app.zaxor.aurora.AuroraI18n.resolveForAurora(theme.context, LocketI18n.isVietnamese());
        final String whenOnDesc = (subtitleText != null && !subtitleText.trim().isEmpty())
                ? subtitleText.trim()
                : titleText;
        final String whenOffDesc = app.zaxor.aurora.AuroraI18n.defaultWhenOffFallback(uiLang, "Locket");

        // Compact interactive "ON / OFF" pill opening the futuristic Spatial Glass Dual Behavior Sheet
        LinearLayout metaRow = new LinearLayout(theme.context);
        metaRow.setOrientation(LinearLayout.HORIZONTAL);
        metaRow.setGravity(Gravity.CENTER_VERTICAL);
        metaRow.setPadding(0, theme.dp(5), 0, 0);
        TextView detailPill = AuroraComponents.makeMicroPill(
                theme.context, theme.aurora,
                app.zaxor.aurora.AuroraI18n.labelTapForOnOff(uiLang) + " \u25be",
                theme.aurora.accent, false);
        detailPill.setClickable(true);
        detailPill.setFocusable(true);
        detailPill.setOnClickListener(v -> {
            Activity act = unwrapActivity(theme.context);
            if (act != null) {
                AuroraMotion.hapticTick(v, theme.aurora);
                AuroraComponents.showFeatureBehaviorModal(
                        act, LocketTheme.brandSpec(theme.context),
                        titleText, toggle.isChecked(), !mode.needsRestart,
                        whenOnDesc, whenOffDesc,
                        listener != null ? toggle::toggle : null);
            }
        });
        metaRow.addView(detailPill);
        textCol.addView(metaRow);

        row.addView(textCol);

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

    private static Activity unwrapActivity(Context ctx) {
        Context c = ctx;
        while (c instanceof ContextWrapper) {
            if (c instanceof Activity) return (Activity) c;
            c = ((ContextWrapper) c).getBaseContext();
        }
        return c instanceof Activity ? (Activity) c : null;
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
        title.setTextColor(titleColor == LocketTheme.COLOR_WHITE ? theme.aurora.textPrimary : titleColor);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        title.setTypeface(theme.fontSemibold);
        textCol.addView(title);

        TextView subtitle = new TextView(theme.context);
        subtitle.setText(subtitleText);
        subtitle.setTextColor(theme.aurora.textSecondary);
        subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        subtitle.setTypeface(theme.fontMedium);
        subtitle.setPadding(0, theme.dp(2), 0, 0);
        textCol.addView(subtitle);

        row.addView(textCol);
        card.addView(row);
        return subtitle;
    }

    View addCreditRow(
            LinearLayout card,
            Drawable badgeDrawable,
            int iconBg,
            String titleText,
            String subtitleText,
            String trailingIconName,
            Runnable onClick,
            Runnable onLongClick
    ) {
        addDivider(card);

        LinearLayout row = new LinearLayout(theme.context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(theme.dp(14), theme.dp(13), theme.dp(14), theme.dp(13));
        row.setBackground(theme.buildRowRipple());
        if (onClick != null) {
            row.setOnClickListener(v -> onClick.run());
        }
        if (onLongClick != null) {
            row.setOnLongClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
                onLongClick.run();
                return true;
            });
        }

        View badge = buildCustomIconBadge(badgeDrawable, iconBg, theme.dp(36), theme.dp(18));
        LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(theme.dp(36), theme.dp(36));
        badgeLp.rightMargin = theme.dp(14);
        badge.setLayoutParams(badgeLp);
        row.addView(badge);

        LinearLayout textCol = new LinearLayout(theme.context);
        textCol.setOrientation(LinearLayout.VERTICAL);
        textCol.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        textCol.setPadding(0, 0, theme.dp(10), 0);

        TextView title = new TextView(theme.context);
        title.setText(titleText);
        title.setTextColor(theme.aurora.textPrimary);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        title.setTypeface(theme.fontSemibold);
        textCol.addView(title);

        TextView subtitle = new TextView(theme.context);
        subtitle.setText(subtitleText);
        subtitle.setTextColor(theme.aurora.textSecondary);
        subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        subtitle.setTypeface(theme.fontMedium);
        subtitle.setPadding(0, theme.dp(2), 0, 0);
        textCol.addView(subtitle);

        row.addView(textCol);

        if (trailingIconName != null && !trailingIconName.isEmpty()) {
            ImageView trailing = buildTintedIcon(trailingIconName, theme.aurora.textMuted, theme.dp(16));
            if (trailing != null) {
                row.addView(trailing);
            }
        }

        card.addView(row);
        return row;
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
        title.setTextColor(theme.aurora.textPrimary);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        title.setTypeface(theme.fontSemibold);
        title.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        titleRow.addView(title);

        TextView modePill = buildPill(LocketI18n.toggleModeLabel(mode), mode.bgColor, mode.textColor);
        LinearLayout.LayoutParams pillLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pillLp.leftMargin = theme.dp(8);
        modePill.setLayoutParams(pillLp);
        titleRow.addView(modePill);
        textCol.addView(titleRow);

        TextView subtitle = new TextView(theme.context);
        subtitle.setText(subtitleText);
        subtitle.setTextColor(theme.aurora.textSecondary);
        subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        subtitle.setTypeface(theme.fontMedium);
        subtitle.setPadding(0, theme.dp(3), 0, 0);
        textCol.addView(subtitle);

        row.addView(textCol);

        TextView valueChip = new TextView(theme.context);
        valueChip.setText(initialValueText);
        valueChip.setTextColor(theme.aurora.accentInk);
        valueChip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        valueChip.setTypeface(theme.fontBold);
        valueChip.setPadding(theme.dp(10), theme.dp(5), theme.dp(10), theme.dp(5));
        valueChip.setBackground(theme.buildValueChipBackground());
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
        summaryLabel.setTextColor(theme.aurora.textSecondary);
        summaryLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        summaryLabel.setTypeface(theme.fontMedium);
        summaryLabel.setSingleLine(true);
        summaryLabel.setEllipsize(TextUtils.TruncateAt.END);
        summaryLabel.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        trigger.addView(summaryLabel);

        ImageView chevron = buildTintedIcon("ic_expand_more_22px", theme.aurora.textMuted, theme.dp(16));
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
            title.setTextColor(theme.aurora.textPrimary);
            title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            title.setTypeface(theme.fontSemibold);
            title.setLayoutParams(new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            header.addView(title);

            TextView editHint = new TextView(theme.context);
            editHint.setText(LocketI18n.tr("Sửa", "Edit"));
            editHint.setTextColor(theme.aurora.accentInk);
            editHint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            editHint.setTypeface(theme.fontSemibold);
            header.addView(editHint);

            ImageView chevron = buildTintedIcon("ic_chevron_right", theme.aurora.textMuted, theme.dp(14));
            if (chevron != null) {
                LinearLayout.LayoutParams chevLp = new LinearLayout.LayoutParams(theme.dp(14), theme.dp(14));
                chevLp.leftMargin = theme.dp(4);
                chevron.setLayoutParams(chevLp);
                header.addView(chevron);
            }
            col.addView(header);

            TextView preview = new TextView(theme.context);
            preview.setText(initialValueText);
            preview.setTextColor(theme.aurora.textPrimary);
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
        title.setTextColor(theme.aurora.textPrimary);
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
        valueChip.setTextColor(theme.aurora.accentInk);
        valueChip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        valueChip.setTypeface(theme.fontBold);
        valueChip.setPadding(theme.dp(9), theme.dp(4), theme.dp(9), theme.dp(4));
        valueChip.setBackground(theme.buildValueChipBackground());
        row.addView(valueChip);

        ImageView chevron = buildTintedIcon("ic_chevron_right", theme.aurora.textMuted, theme.dp(14));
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
        title.setTextColor(theme.aurora.textPrimary);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        title.setTypeface(theme.fontSemibold);
        textCol.addView(title);

        if (subtitleText != null && !subtitleText.isEmpty()) {
            TextView subtitle = new TextView(theme.context);
            subtitle.setText(subtitleText);
            subtitle.setTextColor(theme.aurora.textSecondary);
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
        divider.setBackgroundColor(theme.aurora.divider);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 1);
        lp.leftMargin = theme.dp(14);
        lp.rightMargin = theme.dp(14);
        divider.setLayoutParams(lp);
        tray.addView(divider);
    }

    /**
     * Unified Android 8–15 edge-to-edge bottom-sheet window configurator:
     * registers the dialog with {@link LocketPatchesEntry} (so App Lock / Panic Shield dismiss it),
     * enforces {@code SHORT_EDGES} display cutout mode, initializes {@code DecorView} before
     * {@code getInsetsController()}, and enables {@code SOFT_INPUT_ADJUST_RESIZE} when needed.
     */
    @SuppressWarnings("deprecation")
    static void configureEdgeToEdgeWindow(android.app.Dialog dialog, boolean hasTextInput) {
        if (dialog == null) {
            return;
        }
        LocketPatchesEntry.registerDialog(dialog);
        android.view.Window window = dialog.getWindow();
        if (window == null) {
            return;
        }
        window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        window.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT));
        window.addFlags(android.view.WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        // Mirror FLAG_SECURE from owner Activity (or Recents Privacy Shield on API < 33) onto Dialog windows.
        boolean shouldSecure = LocketAppLock.isLocked() || LocketPanicShield.isShieldActive();
        if (!shouldSecure
                && android.os.Build.VERSION.SDK_INT < 33
                && LocketPatchesSettings.isApplied(LocketPatchFeature.RECENTS_PRIVACY_SHIELD)
                && LocketPatchesSettings.isActive(LocketPatchFeature.RECENTS_PRIVACY_SHIELD)) {
            shouldSecure = true;
        }
        if (!shouldSecure) {
            android.app.Activity owner = dialog.getOwnerActivity();
            if (owner == null) {
                owner = LocketPatchesEntry.getCurrentActivity();
            }
            if (owner != null && owner.getWindow() != null
                    && (owner.getWindow().getAttributes().flags
                            & android.view.WindowManager.LayoutParams.FLAG_SECURE) != 0) {
                shouldSecure = true;
            }
        }
        if (shouldSecure) {
            window.addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE);
        }
        window.setStatusBarColor(android.graphics.Color.TRANSPARENT);
        window.setNavigationBarColor(LocketTheme.COLOR_SHEET_BG);
        if (hasTextInput) {
            window.setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
            try {
                android.view.WindowManager.LayoutParams lp = window.getAttributes();
                if (lp != null) {
                    // Android 15-18 (API 35-38) enforced edge-to-edge rejects SHORT_EDGES on non-floating windows.
                    lp.layoutInDisplayCutoutMode = android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R
                            ? android.view.WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
                            : android.view.WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
                    window.setAttributes(lp);
                }
            } catch (Throwable ignored) { }
        }
        // Ensure DecorView is instantiated before querying WindowInsetsController (Android 15 safety).
        window.getDecorView();
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
            window.setDecorFitsSystemWindows(false);
            android.view.WindowInsetsController ctrl = window.getInsetsController();
            if (ctrl != null) {
                ctrl.setSystemBarsAppearance(
                        0,
                        android.view.WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                                | android.view.WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS
                );
            }
        }
    }

    /** Applies bottom navigation bar (and optional IME) WindowInsets safely across API 26–35. */
    @SuppressWarnings("deprecation")
    static void applyBottomInsets(
            View listenView,
            final View targetView,
            final int padLeft,
            final int padTop,
            final int padRight,
            final int minPadBottom,
            final boolean includeIme
    ) {
        if (listenView == null || targetView == null) {
            return;
        }
        listenView.setOnApplyWindowInsetsListener((v, insets) -> {
            int bottom;
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
                int mask = android.view.WindowInsets.Type.systemBars()
                        | android.view.WindowInsets.Type.displayCutout();
                if (includeIme) {
                    mask |= android.view.WindowInsets.Type.ime();
                }
                bottom = insets.getInsets(mask).bottom;
            } else {
                bottom = insets.getSystemWindowInsetBottom();
            }
            targetView.setPadding(padLeft, padTop, padRight, Math.max(minPadBottom, bottom + minPadBottom / 2));
            return insets;
        });
    }

    /**
     * Shows a high-contrast dark Locket-styled confirmation dialog immune to OEM AlertDialog theme bugs.
     */
    static void showDarkConfirmDialog(
            android.app.Activity hostActivity,
            LocketTheme theme,
            String title,
            String message,
            String cancelLabel,
            String confirmLabel,
            boolean destructive,
            Runnable onConfirm
    ) {
        if (!LocketTheme.isActivityAlive(hostActivity)) {
            return;
        }
        android.app.Dialog dlg = new android.app.Dialog(hostActivity, android.R.style.Theme_Translucent_NoTitleBar);
        dlg.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
        dlg.setCancelable(true);
        dlg.setCanceledOnTouchOutside(true);

        FrameLayout backdrop = new FrameLayout(hostActivity);
        backdrop.setBackgroundColor(0xB8000000);
        int padH = theme.dp(24);
        backdrop.setPadding(padH, padH, padH, padH);
        backdrop.setOnClickListener(v -> dlg.dismiss());

        LinearLayout card = new LinearLayout(hostActivity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setClickable(true);
        card.setBackground(AuroraGraphics.makeGlassCard(hostActivity, theme.aurora, true, false, 0));
        card.setPadding(theme.dp(22), theme.dp(22), theme.dp(22), theme.dp(18));

        TextView titleView = new TextView(hostActivity);
        titleView.setText(title);
        titleView.setTextColor(theme.aurora.textPrimary);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        titleView.setTypeface(theme.fontBold);
        card.addView(titleView);

        TextView msgView = new TextView(hostActivity);
        msgView.setText(message);
        msgView.setTextColor(theme.aurora.textSecondary);
        msgView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        msgView.setTypeface(theme.fontMedium);
        LinearLayout.LayoutParams msgLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        msgLp.topMargin = theme.dp(10);
        msgLp.bottomMargin = theme.dp(20);
        card.addView(msgView, msgLp);

        LinearLayout btnRow = new LinearLayout(hostActivity);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);

        TextView cancelBtn = AuroraComponents.makeButton(hostActivity, theme.aurora, cancelLabel, 1, v -> dlg.dismiss());
        LinearLayout.LayoutParams cancelLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        cancelLp.rightMargin = theme.dp(10);
        btnRow.addView(cancelBtn, cancelLp);

        TextView okBtn = AuroraComponents.makeButton(hostActivity, theme.aurora, confirmLabel, destructive ? 2 : 0, v -> {
            dlg.dismiss();
            if (onConfirm != null) {
                onConfirm.run();
            }
        });
        btnRow.addView(okBtn, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        card.addView(btnRow);
        AuroraMotion.animateEntrance(card, 0, theme.aurora);

        FrameLayout.LayoutParams cardLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER);
        backdrop.addView(card, cardLp);
        dlg.setContentView(backdrop);
        dlg.setOnDismissListener(d -> LocketPatchesEntry.unregisterDialog(dlg));
        configureEdgeToEdgeWindow(dlg, false);
        try {
            dlg.show();
        } catch (RuntimeException ignored) {
            LocketPatchesEntry.unregisterDialog(dlg);
        }
    }

    private void addDivider(LinearLayout card) {
        if (card.getChildCount() == 0) {
            return;
        }
        View divider = new View(theme.context);
        divider.setTag(TAG_CARD_DIVIDER);
        divider.setBackgroundColor(theme.aurora.divider);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 1);
        lp.leftMargin = theme.dp(64);
        lp.rightMargin = theme.dp(16);
        divider.setLayoutParams(lp);
        card.addView(divider);
    }
}
