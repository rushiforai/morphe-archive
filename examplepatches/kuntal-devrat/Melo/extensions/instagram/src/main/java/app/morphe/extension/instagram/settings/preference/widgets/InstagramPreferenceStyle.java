/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.morphe.extension.instagram.settings.preference.widgets;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.preference.Preference;
import android.preference.PreferenceCategory;
import android.preference.PreferenceGroup;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.morphe.extension.instagram.constants.UI;
import app.morphe.extension.instagram.patches.customise.font.CustomFontContext;
import app.morphe.extension.instagram.settings.AccountRiskWarnings;
import app.morphe.extension.instagram.settings.ActivityHook;
import app.morphe.extension.shared.ResourceType;
import app.morphe.extension.shared.ResourceUtils;

public final class InstagramPreferenceStyle {
    static final long NAVIGATION_DRAG_DURATION_MS = 120L;
    private static final String TAG_TITLE = "piko_instagram_pref_title";
    public static final String TAG_RISK_ICON = "piko_instagram_pref_risk_icon";
    public static final String TAG_SUMMARY = "piko_instagram_pref_summary";
    private static final String TAG_TEXT_COLUMN = "piko_instagram_pref_text_column";
    private static final String TAG_RESULT_CATEGORY = "piko_instagram_search_result_category";
    private static final String TAG_RESULT_CATEGORY_ROW = "piko_instagram_search_result_category_row";
    private static final String TAG_RESULT_CATEGORY_ICON = "piko_instagram_search_result_category_icon";
    private static final String TAG_SWITCH = "piko_instagram_pref_switch";
    private static final String TAG_TRAILING = "piko_instagram_pref_trailing";

    public static final int TRAILING_NONE = 0;
    public static final int TRAILING_SWITCH = 1;
    public static final int TRAILING_CHEVRON = 2;
    private static final int TRAILING_CHECK = 3;

    private static final int CARD_MARGIN_DP = 16;
    private static final int CARD_PADDING_DP = 16;
    private static final int CARD_RADIUS_DP = 26;

    private InstagramPreferenceStyle() {
    }

    private static String chevronDrawableName(int layoutDirection) {
        return layoutDirection == View.LAYOUT_DIRECTION_RTL
                ? UI.DRAWABLE_CHEVRON_RIGHT_RTL
                : UI.DRAWABLE_CHEVRON_RIGHT;
    }

    public static int dp(Context context, float value) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                value,
                context.getResources().getDisplayMetrics()
        );
    }

    public static void applyToolbarLayout(
            Context context,
            LinearLayout toolbar,
            ImageView back,
            TextView title,
            boolean isRootSettings
    ) {
        toolbar.setOrientation(LinearLayout.HORIZONTAL);
        toolbar.setGravity(Gravity.CENTER_VERTICAL);
        toolbar.setPadding(dp(context, 16), dp(context, 8),
                dp(context, 16), dp(context, 8));
        toolbar.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(context, 60)));

        styleToolbarButton(context, back);
        LinearLayout.LayoutParams backParams = new LinearLayout.LayoutParams(
                dp(context, 44), dp(context, 44));
        backParams.gravity = Gravity.CENTER_VERTICAL;
        back.setLayoutParams(backParams);

        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        title.setIncludeFontPadding(false);
        title.setGravity(Gravity.CENTER);
        title.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        title.setMaxLines(1);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        titleParams.gravity = Gravity.CENTER_VERTICAL;
        title.setLayoutParams(titleParams);
    }

    /** Circular dark toolbar button matching the iOS settings chrome. */
    public static void styleToolbarButton(Context context, ImageView button) {
        button.setBackground(toolbarButtonBackground(context));
        button.setScaleType(ImageView.ScaleType.CENTER);
        int padding = dp(context, 10);
        button.setPadding(padding, padding, padding, padding);
    }

    public static Drawable toolbarButtonBackground(Context context) {
        GradientDrawable background = new GradientDrawable();
        background.setShape(GradientDrawable.OVAL);
        background.setColor(cardBackgroundColor());
        background.setStroke(dp(context, 1), separatorColor());
        return background;
    }

    /** Matches platform preference dialogs to Instagram's resolved theme. */
    public static Context dialogContext(Context context) {
        int themeRes = UI.isDarkMode()
                ? android.R.style.Theme_DeviceDefault
                : android.R.style.Theme_DeviceDefault_Light;
        return new CustomFontContext(context, themeRes);
    }

    private static boolean dark() {
        return UI.isDarkMode();
    }

    public static int backgroundColor() {
        return dark() ? 0xff000000 : 0xfff2f2f7;
    }

    public static int cardBackgroundColor() {
        return dark() ? 0xff1c1c1e : 0xffffffff;
    }

    public static int sectionHeaderColor() {
        return dark() ? 0xff8e8e93 : 0xff6c6c70;
    }

    public static int separatorColor() {
        return dark() ? 0xff38383a : 0xffd1d1d6;
    }

    public static int pressedBackgroundColor() {
        return dark() ? 0xff2c2c2e : 0xffe5e5ea;
    }

    public static int searchBackgroundColor() {
        return dark() ? 0xc2222428 : 0xdcf4f4f6;
    }

    public static int searchBorderColor() {
        return dark() ? 0x38ffffff : 0xb8ffffff;
    }

    public static int primaryTextColor() {
        return dark() ? 0xffffffff : 0xff000000;
    }

    public static int secondaryTextColor() {
        return dark() ? 0xff98989f : 0xff6c6c70;
    }

    public static int disabledTextColor() {
        return dark() ? 0xff636366 : 0xffaeaeb2;
    }

    public static int selectionColor() {
        return ResourceUtils.getColor("igds_primary_button", 0xff0095f6);
    }

    public static int destructiveActionColor() {
        return dark() ? 0xffff453a : 0xffff3b30;
    }

    private static ImageView createRiskIconView(Context context) {
        ImageView riskIcon = new ImageView(context);
        riskIcon.setTag(TAG_RISK_ICON);
        riskIcon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        riskIcon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        riskIcon.setVisibility(View.GONE);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                dp(context, 20),
                dp(context, 20)
        );
        params.setMarginEnd(dp(context, 8));
        riskIcon.setLayoutParams(params);
        return riskIcon;
    }

    private static TextView createTitleTextView(Context context) {
        TextView title = new TextView(context);
        title.setTag(TAG_TITLE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        title.setTextColor(primaryTextColor());
        title.setIncludeFontPadding(false);
        title.setSingleLine(false);
        alignTextToLocaleStart(title);
        return title;
    }

    private static void alignTextToLocaleStart(TextView textView) {
        textView.setTextDirection(View.TEXT_DIRECTION_LOCALE);
        textView.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
    }

    public static void applySystemBarStyle(Activity activity) {
        activity.getWindow().setStatusBarColor(backgroundColor());
        activity.getWindow().setNavigationBarColor(backgroundColor());

        int flags = activity.getWindow().getDecorView().getSystemUiVisibility();
        if (UI.isDarkMode()) {
            flags &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            flags &= ~View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        } else {
            flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        }
        activity.getWindow().getDecorView().setSystemUiVisibility(flags);
    }

    public static View createPreferenceView(Context context, int trailingType) {
        return createPreferenceView(context, trailingType, null);
    }

    public static View createPreferenceView(Context context, int trailingType, String iconResName) {
        PreferenceRow row = new PreferenceRow(context, trailingType);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        int horizontalPadding = dp(context, CARD_MARGIN_DP + CARD_PADDING_DP);
        int verticalPadding = dp(context, 12);
        row.setPadding(horizontalPadding, verticalPadding, horizontalPadding, verticalPadding);
        row.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        if (iconResName != null) {
            row.setIcon(iconResName);
        }

        LinearLayout textColumn = new LinearLayout(context);
        textColumn.setTag(TAG_TEXT_COLUMN);
        textColumn.setOrientation(LinearLayout.VERTICAL);
        textColumn.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
        );
        if (trailingType != TRAILING_NONE) {
            textParams.setMarginEnd(dp(context, 12));
        }
        row.addView(textColumn, textParams);

        LinearLayout titleRow = new LinearLayout(context);
        titleRow.setOrientation(LinearLayout.HORIZONTAL);
        titleRow.setGravity(Gravity.CENTER_VERTICAL);
        textColumn.addView(titleRow, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));

        titleRow.addView(createRiskIconView(context));

        TextView title = createTitleTextView(context);
        titleRow.addView(title, new LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
        ));

        TextView summary = new TextView(context);
        summary.setTag(TAG_SUMMARY);
        summary.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        summary.setTextColor(secondaryTextColor());
        summary.setIncludeFontPadding(false);
        summary.setLineSpacing(dp(context, 2), 1.0f);
        alignTextToLocaleStart(summary);
        summary.setPadding(0, dp(context, 4), 0, 0);
        textColumn.addView(summary, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));

        if (trailingType == TRAILING_SWITCH) {
            CompoundButton switchView = createNativeSwitch(context);
            switchView.setTag(TAG_SWITCH);
            row.addView(switchView, new LinearLayout.LayoutParams(
                    dp(context, 51), dp(context, 31)));
        } else if (trailingType == TRAILING_CHEVRON) {
            ImageView trailing = new ImageView(context);
            trailing.setTag(TAG_TRAILING);
            UI.setThemedIcon(
                    trailing,
                    chevronDrawableName(
                            context.getResources().getConfiguration().getLayoutDirection()
                    ),
                    "igds_color_secondary_icon"
            );
            trailing.setScaleType(ImageView.ScaleType.FIT_CENTER);
            row.addView(trailing, new LinearLayout.LayoutParams(dp(context, 20), dp(context, 28)));
        }

        return row;
    }

    public static View createSearchResultView(Context context) {
        View view = createPreferenceView(context, TRAILING_CHEVRON);

        TextView description = view.findViewWithTag(TAG_SUMMARY);
        if (description != null) {
            description.setMaxLines(2);
            description.setEllipsize(TextUtils.TruncateAt.END);
        }

        LinearLayout textColumn = view.findViewWithTag(TAG_TEXT_COLUMN);
        if (textColumn != null) {
            LinearLayout categoryRow = new LinearLayout(context);
            categoryRow.setTag(TAG_RESULT_CATEGORY_ROW);
            categoryRow.setOrientation(LinearLayout.HORIZONTAL);
            categoryRow.setGravity(Gravity.CENTER_VERTICAL);
            categoryRow.setVisibility(View.GONE);
            textColumn.addView(categoryRow, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            ));

            ImageView categoryIcon = new ImageView(context);
            categoryIcon.setTag(TAG_RESULT_CATEGORY_ICON);
            categoryIcon.setScaleType(ImageView.ScaleType.FIT_CENTER);
            categoryIcon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(
                    dp(context, 16),
                    dp(context, 16)
            );
            iconParams.setMarginEnd(dp(context, 6));
            categoryRow.addView(categoryIcon, iconParams);

            TextView category = new TextView(context);
            category.setTag(TAG_RESULT_CATEGORY);
            category.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            category.setTextColor(secondaryTextColor());
            category.setIncludeFontPadding(false);
            category.setLineSpacing(dp(context, 2), 1.0f);
            alignTextToLocaleStart(category);
            category.setMaxLines(1);
            category.setEllipsize(TextUtils.TruncateAt.END);
            categoryRow.addView(category, new LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1f
            ));
        }

        return view;
    }

    static boolean isFirstInGroup(Preference preference) {
        PreferenceGroup parent = preference.getParent();
        if (parent == null) return true;
        int index = indexIn(parent, preference);
        if (index <= 0) return true;
        return parent.getPreference(index - 1) instanceof PreferenceCategory;
    }

    static boolean isLastInGroup(Preference preference) {
        PreferenceGroup parent = preference.getParent();
        if (parent == null) return true;
        int index = indexIn(parent, preference);
        if (index < 0 || index >= parent.getPreferenceCount() - 1) return true;
        return parent.getPreference(index + 1) instanceof PreferenceCategory;
    }

    private static int indexIn(PreferenceGroup parent, Preference preference) {
        for (int i = 0; i < parent.getPreferenceCount(); i++) {
            if (parent.getPreference(i) == preference) return i;
        }
        return -1;
    }

    private static Drawable cardBackground(Context context, boolean first, boolean last) {
        float radius = dp(context, CARD_RADIUS_DP);
        float[] radii = new float[8];
        if (first) {
            radii[0] = radii[1] = radius;
            radii[2] = radii[3] = radius;
        }
        if (last) {
            radii[4] = radii[5] = radius;
            radii[6] = radii[7] = radius;
        }
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(cardBackgroundColor());
        shape.setCornerRadii(radii);
        int inset = dp(context, CARD_MARGIN_DP);
        return new InsetDrawable(shape, inset, 0, inset, 0) {
            @Override
            public boolean getPadding(Rect padding) {
                // Keep the row's own CARD_MARGIN_DP + CARD_PADDING_DP padding intact instead of
                // letting View.setBackground() collapse it down to the card inset (0dp inner padding).
                return false;
            }
        };
    }

    /** Applies the grouped card background to any preference row view. */
    public static void applyCardBackground(Preference preference, View view) {
        boolean first = isFirstInGroup(preference);
        boolean last = isLastInGroup(preference);
        if (view instanceof PreferenceRow) {
            ((PreferenceRow) view).applyCardGroup(first, last);
        } else {
            view.setBackground(cardBackground(view.getContext(), first, last));
        }
    }

    public static void bindText(Preference preference, View view) {
        Context context = view.getContext();
        boolean enabled = preference.isEnabled();
        boolean chevron = view instanceof PreferenceRow
                && ((PreferenceRow) view).trailingType == TRAILING_CHEVRON;
        boolean useNormalColors = enabled || chevron;

        if (view instanceof PreferenceRow) {
            PreferenceRow row = (PreferenceRow) view;
            row.actionColor = 0;
            row.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout textColumn = view.findViewWithTag(TAG_TEXT_COLUMN);
            if (textColumn != null) {
                textColumn.setGravity(Gravity.CENTER_VERTICAL);
                if (textColumn.getLayoutParams() instanceof LinearLayout.LayoutParams) {
                    LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) textColumn.getLayoutParams();
                    lp.setMarginEnd(row.trailingType != TRAILING_NONE ? dp(context, 12) : 0);
                    textColumn.setLayoutParams(lp);
                }
            }
        }

        applyCardBackground(preference, view);

        TextView title = view.findViewWithTag(TAG_TITLE);
        TextView summary = view.findViewWithTag(TAG_SUMMARY);
        View trailing = view.findViewWithTag(TAG_TRAILING);

        int actionColor = view instanceof PreferenceRow
                ? ((PreferenceRow) view).actionColor : 0;
        int titleColor = actionColor != 0
                ? actionColor
                : useNormalColors ? primaryTextColor() : disabledTextColor();
        int summaryColor = useNormalColors ? secondaryTextColor() : disabledTextColor();

        boolean risky = AccountRiskWarnings.isRisky(preference);
        int warningColor = AccountRiskWarnings.warningColor(UI.isDarkMode(), enabled);

        ImageView riskIcon = view.findViewWithTag(TAG_RISK_ICON);
        if (riskIcon != null) {
            if (riskIcon.getParent() instanceof LinearLayout) {
                ((LinearLayout) riskIcon.getParent()).setGravity(Gravity.CENTER_VERTICAL);
            }
            if (risky) {
                riskIcon.setImageDrawable(new AccountRiskWarnings.WarningBadgeDrawable(
                        warningColor,
                        dp(context, 20)
                ));
                riskIcon.setVisibility(View.VISIBLE);
            } else {
                riskIcon.setImageDrawable(null);
                riskIcon.setVisibility(View.GONE);
            }
        }

        if (title != null) {
            title.setText(preference.getTitle());
            title.setTextColor(titleColor);
            title.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
            alignTextToLocaleStart(title);
            title.setEnabled(enabled);
        }

        if (summary != null) {
            CharSequence summaryText = AccountRiskWarnings.formatSummary(
                    preference.getSummary(),
                    risky,
                    warningColor
            );
            boolean hasSummary = !TextUtils.isEmpty(summaryText);
            summary.setTextColor(summaryColor);
            summary.setText(hasSummary ? summaryText : "");
            summary.setVisibility(hasSummary ? View.VISIBLE : View.GONE);
            summary.setEnabled(enabled);
            if (view instanceof PreferenceRow) {
                ((PreferenceRow) view).setHasSummary(hasSummary);
            }
        }

        if (trailing != null) {
            trailing.setEnabled(enabled);
            if (trailing instanceof ImageView) {
                int trailingColor = useNormalColors
                        ? secondaryTextColor()
                        : disabledTextColor();
                ((ImageView) trailing).setColorFilter(new PorterDuffColorFilter(
                        trailingColor,
                        PorterDuff.Mode.SRC_ATOP
                ));
            }
            trailing.invalidate();
        }

        if (chevron) {
            view.setAlpha(enabled ? 1.0f : 0.5f);
        }
        view.setEnabled(enabled);
    }

    public static void styleActionRow(View view, int color) {
        if (!(view instanceof PreferenceRow)) return;
        PreferenceRow row = (PreferenceRow) view;
        row.actionColor = color;
        row.setGravity(Gravity.CENTER);
        LinearLayout textColumn = view.findViewWithTag(TAG_TEXT_COLUMN);
        if (textColumn != null) {
            textColumn.setGravity(Gravity.CENTER);
            if (textColumn.getLayoutParams() instanceof LinearLayout.LayoutParams) {
                LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) textColumn.getLayoutParams();
                lp.setMarginEnd(0);
                textColumn.setLayoutParams(lp);
            }
        }
        TextView title = view.findViewWithTag(TAG_TITLE);
        if (title != null) {
            if (title.getParent() instanceof LinearLayout) {
                ((LinearLayout) title.getParent()).setGravity(Gravity.CENTER);
            }
            title.setTextColor(color);
            title.setGravity(Gravity.CENTER);
            title.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
            title.setTextDirection(View.TEXT_DIRECTION_LOCALE);
        }
    }

    public static void bindSearchResult(
            Preference preference,
            View view,
            CharSequence categoryText,
            String categoryIconResourceName
    ) {
        bindText(preference, view);

        Context context = view.getContext();
        TextView description = view.findViewWithTag(TAG_SUMMARY);
        if (description != null) {
            description.setMaxLines(AccountRiskWarnings.isRisky(preference) ? 4 : 2);
        }
        View categoryRow = view.findViewWithTag(TAG_RESULT_CATEGORY_ROW);
        ImageView categoryIcon = view.findViewWithTag(TAG_RESULT_CATEGORY_ICON);
        TextView category = view.findViewWithTag(TAG_RESULT_CATEGORY);
        boolean hasDescription = description != null
                && description.getVisibility() == View.VISIBLE;
        boolean hasCategory = !TextUtils.isEmpty(categoryText);
        boolean hasCategoryIcon = hasCategory
                && !TextUtils.isEmpty(categoryIconResourceName);

        if (categoryRow != null) {
            categoryRow.setVisibility(hasCategory ? View.VISIBLE : View.GONE);
            categoryRow.setPaddingRelative(
                    0,
                    dp(context, hasDescription ? 4 : 0),
                    0,
                    0
            );
        }

        if (categoryIcon != null) {
            categoryIcon.setVisibility(hasCategoryIcon ? View.VISIBLE : View.GONE);
            if (hasCategoryIcon) {
                UI.setThemedIcon(categoryIcon, categoryIconResourceName);
            }
        }

        if (category != null) {
            category.setText(hasCategory ? categoryText : "");
            category.setTextColor(preference.isEnabled()
                    ? secondaryTextColor()
                    : disabledTextColor());
            category.setEnabled(preference.isEnabled());
        }

        if (view instanceof PreferenceRow) {
            ((PreferenceRow) view).setHasSummary(hasDescription || hasCategory);
        }
    }

    public static void setTrailingVisible(View view, boolean visible) {
        View trailing = view.findViewWithTag(TAG_TRAILING);
        if (trailing != null) {
            trailing.setVisibility(visible ? View.VISIBLE : View.GONE);
            trailing.invalidate();
        }
    }

    public static void bindIcon(View view, String iconResName) {
        if (view instanceof PreferenceRow) {
            ((PreferenceRow) view).setIcon(iconResName);
        }
    }

    public static void setPressedHighlightEnabled(View view, boolean enabled) {
        if (view instanceof PreferenceRow) {
            ((PreferenceRow) view).setPressedHighlightEnabled(enabled);
        }
    }

    public static CompoundButton findSwitch(View view) {
        return view.findViewWithTag(TAG_SWITCH);
    }

    public static View createNavigationCheckRow(
            Context context,
            CharSequence title,
            String iconName,
            boolean checked
    ) {
        PreferenceRow row = new PreferenceRow(context, TRAILING_CHECK);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(context, 56));
        row.setPadding(dp(context, 12), dp(context, 4), dp(context, 8), dp(context, 4));

        CheckBox checkBox = new CheckBox(context);
        checkBox.setClickable(false);
        checkBox.setFocusable(false);
        checkBox.setGravity(Gravity.CENTER);
        checkBox.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        checkBox.setChecked(checked);
        row.addView(checkBox, new LinearLayout.LayoutParams(dp(context, 32), dp(context, 48)));

        ImageView iconView = new ImageView(context);
        UI.setThemedIcon(iconView, iconName);
        iconView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(
                dp(context, 24),
                dp(context, 24)
        );
        iconParams.setMarginStart(dp(context, 8));
        iconParams.setMarginEnd(dp(context, 12));
        row.addView(iconView, iconParams);

        TextView titleView = new TextView(context);
        titleView.setText(title);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        titleView.setTextColor(primaryTextColor());
        titleView.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.MATCH_PARENT,
                1f
        );
        titleParams.setMarginEnd(dp(context, 8));
        row.addView(titleView, titleParams);

        FrameLayout dragTarget = new FrameLayout(context);
        dragTarget.setTag(TAG_TRAILING);
        dragTarget.setContentDescription(title);
        DragHandleView dragIcon = new DragHandleView(context);
        dragIcon.setAlpha(0.72f);
        FrameLayout.LayoutParams dragIconParams = new FrameLayout.LayoutParams(
                dp(context, 24),
                dp(context, 24),
                Gravity.CENTER
        );
        dragTarget.addView(dragIcon, dragIconParams);
        row.addView(dragTarget, new LinearLayout.LayoutParams(
                dp(context, 48),
                dp(context, 48)
        ));

        row.setSwitchAccessibilityChecked(checked);
        row.setContentDescription(title);

        return row;
    }

    public static boolean isNavigationDragHandleHit(View row, float rawX, float rawY) {
        View dragTarget = row.findViewWithTag(TAG_TRAILING);
        if (dragTarget == null || dragTarget.getVisibility() != View.VISIBLE) {
            return false;
        }
        int[] location = new int[2];
        dragTarget.getLocationOnScreen(location);
        return rawX >= location[0]
                && rawX < location[0] + dragTarget.getWidth()
                && rawY >= location[1]
                && rawY < location[1] + dragTarget.getHeight();
    }

    public static void setNavigationRowDragging(
            View view,
            boolean dragging,
            boolean animate
    ) {
        if (view instanceof PreferenceRow
                && ((PreferenceRow) view).trailingType == TRAILING_CHECK) {
            ((PreferenceRow) view).setDragState(dragging, animate);
        }
    }

    public static void setNativeSwitchChecked(
            CompoundButton switchView,
            boolean checked,
            boolean animate
    ) {
        if (switchView instanceof IosSwitch) {
            ((IosSwitch) switchView).setChecked(checked, animate);
            return;
        }
        if (!animate || switchView.isChecked() == checked) {
            switchView.setChecked(checked);
            return;
        }

        try {
            switchView.getClass()
                    .getMethod("setCheckedAnimated", boolean.class)
                    .invoke(switchView, checked);
        } catch (ReflectiveOperationException ignored) {
            switchView.setChecked(checked);
        }
    }

    public static boolean useMaterialSwitchStyle(View view, boolean original) {
        Context context = view.getContext();
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity && ActivityHook.isPiko((Activity) context)) {
                return true;
            }
            context = ((ContextWrapper) context).getBaseContext();
        }
        if (context instanceof Activity && ActivityHook.isPiko((Activity) context)) {
            return true;
        }
        return original;
    }

    private static CompoundButton createNativeSwitch(Context context) {
        return new IosSwitch(context);
    }

    public static void bindSwitchAccessibility(View view, boolean checked) {
        if (view instanceof PreferenceRow) {
            ((PreferenceRow) view).setSwitchAccessibilityChecked(checked);
        }
    }

    public static boolean consumeSwitchClickAllowed(View view) {
        if (view instanceof PreferenceRow) {
            return ((PreferenceRow) view).consumeSwitchClickAllowed();
        }
        return true;
    }

    /** iOS-style 51x31 switch with a white 27pt thumb. */
    private static final class IosSwitch extends CompoundButton {
        private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint thumbPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private float position;
        private ValueAnimator animator;

        IosSwitch(Context context) {
            super(context);
            setClickable(false);
            setFocusable(false);
            setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            setWillNotDraw(false);
        }

        @Override
        public void setChecked(boolean checked) {
            setChecked(checked, false);
        }

        public void setCheckedAnimated(boolean checked) {
            setChecked(checked, true);
        }

        void setChecked(boolean checked, boolean animate) {
            boolean changed = isChecked() != checked;
            if (changed) super.setChecked(checked);
            float target = checked ? 1f : 0f;
            if (!animate || !changed) {
                cancelAnimator();
                position = target;
                invalidate();
                return;
            }
            cancelAnimator();
            animator = ValueAnimator.ofFloat(position, target);
            animator.setDuration(180L);
            animator.addUpdateListener(animation -> {
                position = (float) animation.getAnimatedValue();
                invalidate();
            });
            animator.start();
        }

        private void cancelAnimator() {
            if (animator != null) {
                animator.cancel();
                animator = null;
            }
        }

        @Override
        public void onDetachedFromWindow() {
            cancelAnimator();
            super.onDetachedFromWindow();
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            setMeasuredDimension(
                    resolveSize(dp(getContext(), 51), widthMeasureSpec),
                    resolveSize(dp(getContext(), 31), heightMeasureSpec)
            );
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            Context context = getContext();
            float width = getWidth();
            float height = getHeight();
            float radius = height / 2f;
            trackPaint.setColor(isChecked()
                    ? selectionColor()
                    : dark() ? 0xff5a595f : 0xffd1d1d6);
            canvas.drawRoundRect(0f, 0f, width, height, radius, radius, trackPaint);

            float thumbDiameter = dp(context, 27);
            float inset = (height - thumbDiameter) / 2f;
            float travel = width - thumbDiameter - 2f * inset;
            float centerX = inset + thumbDiameter / 2f + position * travel;
            thumbPaint.setColor(0xffffffff);
            canvas.drawCircle(centerX, height / 2f, thumbDiameter / 2f, thumbPaint);
        }
    }

    private static class PreferenceRow extends LinearLayout {
        private final Paint pressedPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint separatorPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path highlightPath = new Path();
        private final RectF highlightRect = new RectF();
        private final Rect switchHitRect = new Rect();
        private final int trailingType;
        private boolean pressedHighlightEnabled;
        private boolean pressedHighlightAllowed;
        private boolean switchClickAllowed = true;
        private boolean drawPressedHighlight;
        private boolean drawDragHighlight;
        private int dragOverlayColor;
        private boolean switchAccessibilityChecked;
        private ImageView iconView;
        private boolean firstInGroup = true;
        private boolean lastInGroup = true;
        int actionColor;

        PreferenceRow(Context context, int trailingType) {
            super(context);
            this.trailingType = trailingType;
            setOrientation(LinearLayout.HORIZONTAL);
            setGravity(Gravity.CENTER_VERTICAL);
            setWillNotDraw(false);
            pressedHighlightEnabled = trailingType == TRAILING_SWITCH;
            if (trailingType == TRAILING_CHECK) {
                setOutlineProvider(ViewOutlineProvider.BOUNDS);
                setClipToOutline(false);
            }
        }

        private void initIconView(Context context) {
            iconView = new ImageView(context);

            int iconSize = dp(context, 24);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(iconSize, iconSize);

            params.setMarginStart(0);
            params.setMarginEnd(dp(context, 14));
            iconView.setLayoutParams(params);

            iconView.setScaleType(ImageView.ScaleType.FIT_CENTER);
            addView(iconView, 0);
        }

        void setIcon(String iconResName) {
            if (iconResName == null) {
                if (iconView != null) {
                    iconView.setImageDrawable(null);
                    iconView.setVisibility(View.GONE);
                }
                return;
            }
            if (iconView == null) {
                initIconView(getContext());
            }
            UI.setThemedIcon(iconView, iconResName);
            iconView.setVisibility(View.VISIBLE);
            invalidate();
        }

        void applyCardGroup(boolean first, boolean last) {
            firstInGroup = first;
            lastInGroup = last;
            setBackground(cardBackground(getContext(), first, last));
            invalidate();
        }

        void setPressedHighlightEnabled(boolean enabled) {
            pressedHighlightEnabled = enabled;
            if (!enabled) {
                pressedHighlightAllowed = false;
                setDrawPressedHighlight(false);
            }
        }

        void setSwitchAccessibilityChecked(boolean checked) {
            switchAccessibilityChecked = checked;
        }

        void setDragState(boolean dragging, boolean animateState) {
            drawDragHighlight = dragging;
            dragOverlayColor = dark() ? 0xff3f3f3f : 0x0d000000;
            if (dragging && !dark()) {
                TypedArray colors = getContext().obtainStyledAttributes(
                        new int[]{android.R.attr.colorBackgroundFloating}
                );
                setBackgroundColor(colors.getColor(0, backgroundColor()) | 0xff000000);
                colors.recycle();
            } else {
                setBackground(null);
            }
            invalidate();

            animate().cancel();
            float translationZ = dragging
                    ? dp(getContext(), 5f) : 0f;
            if (animateState) {
                animate()
                        .translationZ(translationZ)
                        .setDuration(NAVIGATION_DRAG_DURATION_MS)
                        .start();
            } else {
                setTranslationZ(translationZ);
            }
        }

        void setHasSummary(boolean hasSummary) {
            int verticalPadding = dp(getContext(), hasSummary ? 12 : 0);
            setMinimumHeight(dp(getContext(), hasSummary ? 63 : 54));
            setPadding(getPaddingLeft(), verticalPadding, getPaddingRight(), verticalPadding);
        }

        @Override
        public void onInitializeAccessibilityEvent(AccessibilityEvent event) {
            super.onInitializeAccessibilityEvent(event);
            if (trailingType == TRAILING_SWITCH || trailingType == TRAILING_CHECK) {
                event.setClassName(trailingType == TRAILING_SWITCH
                        ? "android.widget.Switch"
                        : "android.widget.CheckBox");
                event.setChecked(switchAccessibilityChecked);
            }
        }

        @Override
        public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
            super.onInitializeAccessibilityNodeInfo(info);
            if (trailingType == TRAILING_SWITCH || trailingType == TRAILING_CHECK) {
                info.setClassName(trailingType == TRAILING_SWITCH
                        ? "android.widget.Switch"
                        : "android.widget.CheckBox");
                info.setCheckable(true);
                info.setChecked(switchAccessibilityChecked);
            }
        }

        @Override
        public boolean dispatchTouchEvent(MotionEvent event) {
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                pressedHighlightAllowed = shouldDrawPressedHighlight(event.getX(), event.getY());
                switchClickAllowed = true;
            } else if (action == MotionEvent.ACTION_CANCEL) {
                pressedHighlightAllowed = false;
                setDrawPressedHighlight(false);
            }
            return super.dispatchTouchEvent(event);
        }

        @Override
        public void setPressed(boolean pressed) {
            super.setPressed(pressed);
            setDrawPressedHighlight(pressed && pressedHighlightAllowed);
            if (!pressed) {
                pressedHighlightAllowed = false;
            }
        }

        @Override
        protected void dispatchDraw(Canvas canvas) {
            if (drawPressedHighlight || drawDragHighlight) {
                pressedPaint.setStyle(Paint.Style.FILL);
                pressedPaint.setColor(
                        drawDragHighlight ? dragOverlayColor : pressedBackgroundColor()
                );
                drawHighlight(canvas);
            }
            super.dispatchDraw(canvas);
            if (!lastInGroup && trailingType != TRAILING_CHECK) {
                float left = getPaddingLeft()
                        + (iconView != null && iconView.getVisibility() == View.VISIBLE
                        ? dp(getContext(), 24 + 14) : 0);
                float right = getWidth() - dp(getContext(), CARD_MARGIN_DP);
                separatorPaint.setColor(separatorColor());
                separatorPaint.setStrokeWidth(Math.max(1f, dp(getContext(), 0.5f)));
                float y = getHeight() - 0.5f;
                canvas.drawLine(left, y, right, y, separatorPaint);
            }
        }

        private void drawHighlight(Canvas canvas) {
            Context context = getContext();
            float inset = dp(context, CARD_MARGIN_DP);
            float radius = dp(context, CARD_RADIUS_DP);
            float[] radii = new float[8];
            if (firstInGroup) {
                radii[0] = radii[1] = radius;
                radii[2] = radii[3] = radius;
            }
            if (lastInGroup) {
                radii[4] = radii[5] = radius;
                radii[6] = radii[7] = radius;
            }
            highlightRect.set(inset, 0f, getWidth() - inset, getHeight());
            highlightPath.reset();
            highlightPath.addRoundRect(highlightRect, radii, Path.Direction.CW);
            canvas.drawPath(highlightPath, pressedPaint);
        }

        private boolean shouldDrawPressedHighlight(float x, float y) {
            if (!pressedHighlightEnabled || !isEnabled()) {
                return false;
            }

            if (trailingType != TRAILING_SWITCH) {
                return true;
            }

            // Highlight the row when its text area is pressed, but never when the
            // switch itself is tapped; the switch provides its own touch feedback.
            View excludedView = findViewWithTag(TAG_SWITCH);
            if (excludedView == null) {
                return true;
            }

            int horizontalSlop = dp(getContext(), 10);
            int verticalSlop = dp(getContext(), 3);
            switchHitRect.set(0, 0, excludedView.getWidth(), excludedView.getHeight());
            offsetDescendantRectToMyCoords(excludedView, switchHitRect);
            switchHitRect.inset(-horizontalSlop, -verticalSlop);
            return !switchHitRect.contains(Math.round(x), Math.round(y));
        }

        private boolean consumeSwitchClickAllowed() {
            boolean allowed = switchClickAllowed;
            switchClickAllowed = true;
            return allowed;
        }

        private void setDrawPressedHighlight(boolean drawPressedHighlight) {
            if (this.drawPressedHighlight == drawPressedHighlight) {
                return;
            }
            this.drawPressedHighlight = drawPressedHighlight;
            invalidate();
        }
    }

    private static final class DragHandleView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        DragHandleView(Context context) {
            super(context);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);

            float lineWidth = dp(getContext(), 16f);
            float stroke = dp(getContext(), 2f);
            float left = (getWidth() - lineWidth) / 2.0f;
            float right = left + lineWidth;
            float radius = stroke / 2.0f;

            paint.setStyle(Paint.Style.FILL);
            paint.setColor(secondaryTextColor());
            for (int line = 0; line < 3; line++) {
                float centerY = dp(
                        getContext(),
                        8f + 4f * line
                );
                canvas.drawRoundRect(
                        left,
                        centerY - radius,
                        right,
                        centerY + radius,
                        radius,
                        radius,
                        paint
                );
            }
        }
    }
}
