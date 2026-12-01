package me.toidicakhia.extension.patchesmenu;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;

/**
 * Builds the rows of a compact patches menu: sections, cards, switches, actions,
 * values and expandable descriptions.
 *
 * <p>Layout metrics follow hxreborn's patches menu so the screen feels like a
 * native extension of the host app rather than a separate settings app.
 */
public class SettingsRows {

    private static final int ROW_MIN_HEIGHT_DP = 64;
    private static final int ROW_VERTICAL_PADDING_DP = 14;
    private static final int ICON_MARGIN_DP = 16;
    private static final int DESCRIPTION_TOP_PADDING_DP = 2;
    private static final int SECTION_TOP_PADDING_DP = 24;
    private static final int SECTION_BOTTOM_PADDING_DP = 8;
    private static final int SECTION_START_PADDING_DP = 4;

    protected final Context context;
    protected final SettingsStyle style;

    public SettingsRows(Context context, SettingsStyle style) {
        this.context = context;
        this.style = style;
    }

    public TextView sectionHeader(String title) {
        TextView header = style.text(title, 14f, style.secondaryText, style.mediumTypeface);
        header.setPadding(
                style.dp(SECTION_START_PADDING_DP),
                style.dp(SECTION_TOP_PADDING_DP),
                0,
                style.dp(SECTION_BOTTOM_PADDING_DP)
        );
        SettingsStyle.markHeading(header);
        return header;
    }

    public LinearLayout card() {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(style.rounded(style.cardSurface, SettingsStyle.CARD_RADIUS_DP));
        card.setOutlineProvider(ViewOutlineProvider.BACKGROUND);
        card.setClipToOutline(true);
        return card;
    }

    /** Read-only row for a patch that was applied while patching. */
    public LinearLayout infoRow(LinearLayout card, int iconRes, String title, String description) {
        LinearLayout row = baseRow(card, iconRes);
        addTitleAndDescription(row, title, description);
        row.setContentDescription(title + (description.isEmpty() ? "" : ". " + description));
        return row;
    }

    public LinearLayout switchRow(LinearLayout card,
                                  int iconRes,
                                  String title,
                                  String description,
                                  boolean checked,
                                  OnSwitchChanged listener) {
        LinearLayout row = baseRow(card, iconRes);
        addTitleAndDescription(row, title, description);

        Switch toggle = new Switch(context);
        toggle.setShowText(false);
        toggle.setTextOn(null);
        toggle.setTextOff(null);
        toggle.setChecked(checked);
        toggle.setMinWidth(style.dp(SettingsStyle.BACK_TOUCH_TARGET_DP));
        toggle.setMinHeight(style.dp(SettingsStyle.BACK_TOUCH_TARGET_DP));
        toggle.setThumbTintList(new ColorStateList(
                new int[][]{new int[]{android.R.attr.state_checked}, new int[]{}},
                new int[]{style.accent, 0xFF8E8E93}
        ));
        toggle.setTrackTintList(new ColorStateList(
                new int[][]{new int[]{android.R.attr.state_checked}, new int[]{}},
                new int[]{SettingsStyle.withAlpha(style.accent, 0.55f), 0x33FFFFFF}
        ));
        toggle.setContentDescription(title + ". " + description);
        toggle.setOnCheckedChangeListener((button, isChecked) -> listener.onChanged(isChecked));

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        params.setMarginStart(style.dp(ICON_MARGIN_DP));
        row.addView(toggle, params);
        row.setBackground(style.ripple(0));
        row.setOnClickListener(view -> toggle.toggle());
        row.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        return row;
    }

    public LinearLayout actionRow(LinearLayout card,
                                  int iconRes,
                                  String title,
                                  String description,
                                  Runnable action) {
        LinearLayout row = baseRow(card, iconRes);
        addTitleAndDescription(row, title, description);
        addChevron(row);
        row.setBackground(style.ripple(0));
        row.setClickable(true);
        row.setFocusable(true);
        row.setContentDescription(title + (description.isEmpty() ? "" : ". " + description));
        row.setOnClickListener(view -> action.run());
        return row;
    }

    public LinearLayout valueRow(LinearLayout card, int iconRes, String label, String value) {
        LinearLayout row = baseRow(card, iconRes);
        TextView labelView = style.text(label, 14f, style.secondaryText, null);
        row.addView(labelView, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView valueView = style.text(value, 14f, style.primaryText, null);
        valueView.setGravity(Gravity.END);
        row.addView(valueView);
        row.setContentDescription(label + ". " + value);
        return row;
    }

    public LinearLayout expandableRow(LinearLayout card,
                                      int iconRes,
                                      String title,
                                      String description) {
        LinearLayout row = baseRow(card, iconRes);

        LinearLayout labels = new LinearLayout(context);
        labels.setOrientation(LinearLayout.VERTICAL);
        row.addView(labels, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        labels.addView(style.text(title, 17f, style.primaryText, style.mediumTypeface));

        TextView details = style.text(description, 14f, style.secondaryText, null);
        details.setPadding(0, style.dp(DESCRIPTION_TOP_PADDING_DP), 0, 0);
        details.setVisibility(View.GONE);
        labels.addView(details);

        TextView chevron = style.text("\u203A", 24f, style.secondaryText, null);
        chevron.setGravity(Gravity.CENTER);
        chevron.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout.LayoutParams chevronParams = new LinearLayout.LayoutParams(
                style.dp(SettingsStyle.ICON_DP),
                style.dp(SettingsStyle.ICON_DP)
        );
        chevronParams.setMarginStart(style.dp(ICON_MARGIN_DP));
        row.addView(chevron, chevronParams);

        boolean hasDescription = description != null && !description.isEmpty();
        row.setBackground(style.ripple(0));
        row.setClickable(hasDescription);
        row.setFocusable(hasDescription);
        row.setContentDescription(hasDescription ? title + ". Collapsed." : title);
        labels.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        chevron.setVisibility(hasDescription ? View.VISIBLE : View.GONE);
        if (hasDescription) {
            row.setOnClickListener(view -> {
                boolean expanding = details.getVisibility() == View.GONE;
                details.setVisibility(expanding ? View.VISIBLE : View.GONE);
                chevron.setRotation(expanding ? 90f : 0f);
                row.setContentDescription(expanding
                        ? title + ". Expanded. " + description
                        : title + ". Collapsed.");
            });
        }
        return row;
    }

    protected LinearLayout baseRow(LinearLayout card, int iconRes) {
        if (card.getChildCount() > 0) {
            addDivider(card);
        }

        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(style.dp(ROW_MIN_HEIGHT_DP));
        row.setPaddingRelative(
                style.dp(SettingsStyle.SCREEN_INSET_DP),
                style.dp(ROW_VERTICAL_PADDING_DP),
                style.dp(SettingsStyle.SCREEN_INSET_DP),
                style.dp(ROW_VERTICAL_PADDING_DP)
        );

        if (iconRes != 0) {
            ImageView icon = new ImageView(context);
            icon.setImageDrawable(style.icon(iconRes, style.primaryText));
            icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(
                    style.dp(SettingsStyle.ICON_DP),
                    style.dp(SettingsStyle.ICON_DP)
            );
            iconParams.setMarginEnd(style.dp(ICON_MARGIN_DP));
            row.addView(icon, iconParams);
        }

        card.addView(row, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        return row;
    }

    protected void addTitleAndDescription(LinearLayout row, String title, String description) {
        LinearLayout labels = new LinearLayout(context);
        labels.setOrientation(LinearLayout.VERTICAL);
        row.addView(labels, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        labels.addView(style.text(title, 17f, style.primaryText, style.mediumTypeface));

        if (description != null && !description.isEmpty()) {
            TextView body = style.text(description, 14f, style.secondaryText, null);
            body.setPadding(0, style.dp(DESCRIPTION_TOP_PADDING_DP), 0, 0);
            labels.addView(body);
        }
    }

    private void addChevron(LinearLayout row) {
        TextView chevron = style.text("\u203A", 24f, style.secondaryText, null);
        chevron.setGravity(Gravity.CENTER);
        chevron.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                style.dp(SettingsStyle.ICON_DP),
                style.dp(SettingsStyle.ICON_DP)
        );
        params.setMarginStart(style.dp(ICON_MARGIN_DP));
        row.addView(chevron, params);
    }

    private void addDivider(LinearLayout card) {
        View divider = new View(context);
        divider.setBackgroundColor(style.divider);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                1
        );
        params.setMarginStart(style.dp(
                SettingsStyle.SCREEN_INSET_DP + SettingsStyle.ICON_DP + ICON_MARGIN_DP
        ));
        card.addView(divider, params);
    }

    public interface OnSwitchChanged {
        void onChanged(boolean enabled);
    }
}
