package dev.abotmaker.ramblerenhancements;

import android.animation.LayoutTransition;
import android.animation.ValueAnimator;
import android.app.ActionBar;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
import android.widget.Button;
import android.widget.Checkable;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.List;

/**
 * Material 3 Expressive &amp; Material You UI primitives for Rambler Enhancements:
 * grouped cards, animated pill switches, procedural vector icons, edge-to-edge top bar,
 * segmented controls, inline choice chips, and starter template chips.
 */
final class RamblerUiKit {
    static final String NEW_LABEL_TAG = "new_label";
    static final Typeface FONT_REGULAR = Typeface.create("sans-serif", Typeface.NORMAL);
    static final Typeface FONT_MEDIUM = Typeface.create("sans-serif-medium", Typeface.NORMAL);

    enum CardPosition {
        SINGLE,
        TOP,
        MIDDLE,
        BOTTOM
    }

    enum IconType {
        WAVEFORM,
        LIVE_PREVIEW,
        LOCAL_VOICE,
        INSTRUCTIONS,
        AI_REWRITE,
        AI_ACTIONS,
        LLM_API,
        BEHAVIOR,
        PRODUCTIVITY,
        DICTIONARY,
        HISTORY,
        BACKUP,
        SANDBOX,
        SEARCH,
        SEARCH_AI,
        SPARKLE,
        BACK,
        CHEVRON,
        CLEAR,
        EXPAND_DOWN,
        EXPAND_UP,
        GITHUB,
        X_SOCIAL,
        LANGUAGE,
        PALETTE,
        HELP,
        STAR_FILLED,
        STAR_OUTLINE,
        ARROW_UP,
        ARROW_DOWN,
        EDIT,
        DELETE,
        PLAY
    }

    interface BooleanConsumer {
        void onChanged(boolean checked);
    }

    interface IntSelectionConsumer {
        void onSelected(int index);
    }

    interface StringSelectionConsumer {
        void onSelected(String value);
    }

    static final class TemplateChip {
        final String label;
        final String value;

        TemplateChip(String label, String value) {
            this.label = label;
            this.value = value;
        }
    }

    static final class TopBarScaffold {
        final LinearLayout root;
        final LinearLayout topBar;
        final LinearLayout barInner;
        final TextView titleView;
        final View divider;
        final ScrollView scrollView;
        final LinearLayout contentContainer;

        TopBarScaffold(
                LinearLayout root,
                LinearLayout topBar,
                LinearLayout barInner,
                TextView titleView,
                View divider,
                ScrollView scrollView,
                LinearLayout contentContainer) {
            this.root = root;
            this.topBar = topBar;
            this.barInner = barInner;
            this.titleView = titleView;
            this.divider = divider;
            this.scrollView = scrollView;
            this.contentContainer = contentContainer;
        }

        /** Adds a compact pill action button to the right side of the top bar. */
        LinearLayout addActionPill(
                Context context,
                String label,
                IconType iconType,
                String tag,
                Runnable onClick) {
            RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(context);
            LinearLayout pill = new LinearLayout(context);
            pill.setTag(tag);
            pill.setOrientation(LinearLayout.HORIZONTAL);
            pill.setGravity(Gravity.CENTER_VERTICAL);
            pill.setPadding(dp(context, 11), dp(context, 6), dp(context, 13), dp(context, 6));
            pill.setMinimumHeight(dp(context, 34));
            pill.setClickable(true);
            pill.setFocusable(true);
            pill.setContentDescription(label);
            pill.setBackground(pillBackground(
                    context,
                    pal.selected,
                    Color.TRANSPARENT,
                    0,
                    pal.pressed));

            if (iconType != null) {
                VectorIconView icon = new VectorIconView(context, iconType, pal.accent);
                LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(
                        dp(context, 15), dp(context, 15));
                iconLp.rightMargin = dp(context, 5);
                pill.addView(icon, iconLp);
            }

            TextView tv = new TextView(context);
            tv.setText(label);
            tv.setSingleLine(true);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            tv.setTypeface(FONT_MEDIUM);
            tv.setTextColor(pal.accent);
            pill.addView(tv);

            if (onClick != null) {
                pill.setOnClickListener(v -> onClick.run());
            }

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.leftMargin = dp(context, 8);
            barInner.addView(pill, lp);
            return pill;
        }
    }

    private RamblerUiKit() {
    }

    static int dp(Context context, int value) {
        return RamblerWaveformDialogs.dp(context, value);
    }

    static float dpf(Context context, float value) {
        return value * context.getResources().getDisplayMetrics().density;
    }

    /**
     * Configures edge-to-edge system bars, hides the legacy ActionBar, and returns a clean
     * Material 3 top bar + ScrollView scaffold with WindowInsets handling.
     */
    static TopBarScaffold createEdgeToEdgeScaffold(
            Activity activity,
            String title,
            Runnable onNavigateUp) {
        return createEdgeToEdgeScaffold(activity, title, null, onNavigateUp);
    }

    @SuppressWarnings("deprecation")
    static TopBarScaffold createEdgeToEdgeScaffold(
            Activity activity,
            String title,
            String subtitle,
            Runnable onNavigateUp) {
        try {
            activity.requestWindowFeature(Window.FEATURE_NO_TITLE);
        } catch (Throwable ignored) {
            // Theme may already have initialized window features.
        }
        ActionBar actionBar = activity.getActionBar();
        if (actionBar != null) {
            actionBar.hide();
        }

        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(activity);
        Window window = activity.getWindow();
        if (window != null) {
            try {
                window.setSoftInputMode(
                        WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN
                                | WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
                window.setStatusBarColor(Color.TRANSPARENT);
                window.setNavigationBarColor(Color.TRANSPARENT);
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    window.setDecorFitsSystemWindows(false);
                    WindowInsetsController controller = window.getInsetsController();
                    if (controller != null) {
                        int lightFlags = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                                | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                        controller.setSystemBarsAppearance(pal.isDark ? 0 : lightFlags, lightFlags);
                    }
                } else {
                    View decor = window.getDecorView();
                    if (decor != null) {
                        int flags = View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN;
                        if (!pal.isDark) {
                            flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
                                    | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
                        }
                        decor.setSystemUiVisibility(flags);
                    }
                }
            } catch (Throwable ignored) {
                // Safe in Robolectric or restricted window hosts.
            }
        }

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(pal.background);

        LinearLayout topBar = new LinearLayout(activity);
        topBar.setOrientation(LinearLayout.VERTICAL);
        topBar.setBackgroundColor(pal.background);

        LinearLayout barInner = new LinearLayout(activity);
        barInner.setOrientation(LinearLayout.HORIZONTAL);
        barInner.setGravity(Gravity.CENTER_VERTICAL);
        barInner.setPadding(dp(activity, 8), dp(activity, 6), dp(activity, 16), dp(activity, 6));
        barInner.setMinimumHeight(dp(activity, 56));

        FrameLayout backBtn = new FrameLayout(activity);
        backBtn.setClickable(true);
        backBtn.setFocusable(true);
        backBtn.setContentDescription(RamblerText.get(activity, R.string.rambler_uikit_navigate_up));
        backBtn.setBackground(ovalRipple(activity, Color.TRANSPARENT, pal.pressed));
        backBtn.setOnClickListener(v -> {
            if (onNavigateUp != null) {
                onNavigateUp.run();
            } else {
                activity.finish();
            }
        });
        VectorIconView backIcon = new VectorIconView(activity, IconType.BACK, pal.primary);
        FrameLayout.LayoutParams iconLp = new FrameLayout.LayoutParams(
                dp(activity, 22), dp(activity, 22), Gravity.CENTER);
        backBtn.addView(backIcon, iconLp);
        barInner.addView(backBtn, new LinearLayout.LayoutParams(
                dp(activity, 44), dp(activity, 44)));

        TextView titleView = new TextView(activity);
        titleView.setText(title == null ? "" : title);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        titleView.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        titleView.setTextColor(pal.primary);
        titleView.setSingleLine(true);
        titleView.setEllipsize(TextUtils.TruncateAt.END);

        if (subtitle != null && !subtitle.trim().isEmpty()) {
            LinearLayout titleStack = new LinearLayout(activity);
            titleStack.setOrientation(LinearLayout.VERTICAL);
            titleStack.addView(titleView);

            TextView subtitleView = new TextView(activity);
            subtitleView.setTag("topbar_subtitle");
            subtitleView.setText(subtitle.trim());
            subtitleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            subtitleView.setTypeface(FONT_REGULAR);
            subtitleView.setTextColor(pal.secondary);
            subtitleView.setSingleLine(true);
            subtitleView.setEllipsize(TextUtils.TruncateAt.END);
            titleStack.addView(subtitleView);

            LinearLayout.LayoutParams stackLp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
            stackLp.leftMargin = dp(activity, 8);
            barInner.addView(titleStack, stackLp);
        } else {
            LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
            titleLp.leftMargin = dp(activity, 8);
            barInner.addView(titleView, titleLp);
        }

        topBar.addView(barInner, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        View divider = new View(activity);
        divider.setBackgroundColor(pal.stroke);
        divider.setAlpha(0f);
        topBar.addView(divider, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(activity, 1))));

        root.addView(topBar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        ScrollView scrollView = new ScrollView(activity);
        scrollView.setFillViewport(true);
        scrollView.setClipToPadding(false);
        scrollView.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);

        LinearLayout contentContainer = new LinearLayout(activity);
        contentContainer.setOrientation(LinearLayout.VERTICAL);
        contentContainer.setFocusableInTouchMode(true);
        contentContainer.setDescendantFocusability(ViewGroup.FOCUS_BEFORE_DESCENDANTS);
        contentContainer.setPadding(dp(activity, 16), dp(activity, 10), dp(activity, 16), dp(activity, 28));
        scrollView.addView(contentContainer, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        root.addView(scrollView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1.0f));

        final int elevatedBarColor = RamblerWaveformDialogs.blendColors(pal.background, pal.surfaceAlt, 0.72f);
        final boolean[] lifted = {false};
        scrollView.setOnScrollChangeListener((v, scrollX, scrollY, oldScrollX, oldScrollY) -> {
            boolean shouldLift = scrollY > dp(activity, 4);
            if (shouldLift != lifted[0]) {
                lifted[0] = shouldLift;
                topBar.setBackgroundColor(shouldLift ? elevatedBarColor : pal.background);
                divider.setAlpha(shouldLift ? 1f : 0f);
            }
        });

        final int basePadH = dp(activity, 16);
        final int basePadTop = dp(activity, 10);
        final int basePadBottom = dp(activity, 28);
        root.setOnApplyWindowInsetsListener((v, insets) -> {
            if (insets == null) {
                return null;
            }
            int top;
            int bottom;
            int left;
            int right;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                android.graphics.Insets sys = insets.getInsets(
                        WindowInsets.Type.systemBars()
                                | WindowInsets.Type.ime()
                                | WindowInsets.Type.displayCutout());
                top = sys.top;
                bottom = sys.bottom;
                left = sys.left;
                right = sys.right;
                topBar.setPadding(left, top, right, 0);
                contentContainer.setPadding(
                        basePadH + left,
                        basePadTop,
                        basePadH + right,
                        basePadBottom + bottom);
                return WindowInsets.CONSUMED;
            } else {
                top = insets.getSystemWindowInsetTop();
                bottom = insets.getSystemWindowInsetBottom();
                left = insets.getSystemWindowInsetLeft();
                right = insets.getSystemWindowInsetRight();
                topBar.setPadding(left, top, right, 0);
                contentContainer.setPadding(
                        basePadH + left,
                        basePadTop,
                        basePadH + right,
                        basePadBottom + bottom);
                return insets.consumeSystemWindowInsets();
            }
        });

        return new TopBarScaffold(
                root, topBar, barInner, titleView, divider, scrollView, contentContainer);
    }

    static LayoutTransition createSmoothLayoutTransition() {
        LayoutTransition transition = new LayoutTransition();
        transition.setDuration(180L);
        transition.enableTransitionType(LayoutTransition.CHANGING);
        transition.setAnimateParentHierarchy(false);
        return transition;
    }

    static Drawable groupedCardBackground(
            Context context, CardPosition pos, boolean selected) {
        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(context);
        float outer = dpf(context, 20f);
        float inner = dpf(context, 5f);
        float[] radii = radiiForPosition(pos, outer, inner);

        GradientDrawable content = new GradientDrawable();
        content.setShape(GradientDrawable.RECTANGLE);
        content.setCornerRadii(radii);
        content.setColor(selected ? pal.selected : pal.surface);
        if (selected) {
            content.setStroke(Math.max(1, dp(context, 2)), pal.accent);
        }

        GradientDrawable mask = new GradientDrawable();
        mask.setShape(GradientDrawable.RECTANGLE);
        mask.setCornerRadii(radii);
        mask.setColor(Color.WHITE);

        return new RippleDrawable(ColorStateList.valueOf(pal.pressed), content, mask);
    }

    static float[] radiiForPosition(CardPosition pos, float outer, float inner) {
        if (pos == CardPosition.TOP) {
            return new float[]{outer, outer, outer, outer, inner, inner, inner, inner};
        }
        if (pos == CardPosition.MIDDLE) {
            return new float[]{inner, inner, inner, inner, inner, inner, inner, inner};
        }
        if (pos == CardPosition.BOTTOM) {
            return new float[]{inner, inner, inner, inner, outer, outer, outer, outer};
        }
        return new float[]{outer, outer, outer, outer, outer, outer, outer, outer};
    }

    /**
     * Creates a vertical container for a Material 3 Expressive grouped stack of cards.
     */
    static LinearLayout createCardGroup(Context context, boolean animateChanges) {
        LinearLayout group = new LinearLayout(context);
        group.setTag(R_TAG_CARD_GROUP, true);
        group.setOrientation(LinearLayout.VERTICAL);
        if (animateChanges) {
            group.setLayoutTransition(createSmoothLayoutTransition());
        }
        return group;
    }

    /**
     * Recomputes Material 3 Expressive outer/inner corner radii and 2dp inter-card gaps
     * across all currently VISIBLE cards in {@code group}.
     */
    static void updateGroupCorners(Context context, ViewGroup group) {
        if (group == null) {
            return;
        }
        int visibleCount = 0;
        for (int i = 0; i < group.getChildCount(); i++) {
            if (group.getChildAt(i).getVisibility() == View.VISIBLE) {
                visibleCount++;
            }
        }
        int gapPx = dp(context, 2);
        int seen = 0;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child.getVisibility() != View.VISIBLE) {
                continue;
            }
            CardPosition pos;
            if (visibleCount == 1) {
                pos = CardPosition.SINGLE;
            } else if (seen == 0) {
                pos = CardPosition.TOP;
            } else if (seen == visibleCount - 1) {
                pos = CardPosition.BOTTOM;
            } else {
                pos = CardPosition.MIDDLE;
            }
            boolean isSelected = child.isSelected();
            child.setBackground(groupedCardBackground(context, pos, isSelected));
            child.setTag(R_TAG_CARD_POSITION, pos);
            ViewGroup.LayoutParams rawLp = child.getLayoutParams();
            if (rawLp instanceof LinearLayout.LayoutParams) {
                LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) rawLp;
                int desiredBottom = (seen == visibleCount - 1) ? 0 : gapPx;
                if (lp.bottomMargin != desiredBottom) {
                    lp.bottomMargin = desiredBottom;
                    child.setLayoutParams(lp);
                }
            }
            seen++;
        }
    }

    private static final int R_TAG_CARD_POSITION = 0x52414D01;
    private static final int R_TAG_CARD_GROUP = 0x52414D02;
    private static final int R_TAG_SEARCH_TEXT = 0x52414D03;

    static boolean isCardGroup(View view) {
        return view != null && Boolean.TRUE.equals(view.getTag(R_TAG_CARD_GROUP));
    }

    /** Text the settings search should find a row by although the row doesn't show it. */
    static void setSearchText(View row, String text) {
        row.setTag(R_TAG_SEARCH_TEXT, text);
    }

    static String readSearchText(View row) {
        return (String) row.getTag(R_TAG_SEARCH_TEXT);
    }

    static CardPosition getCardPosition(View card) {
        if (card == null) {
            return CardPosition.SINGLE;
        }
        Object tag = card.getTag(R_TAG_CARD_POSITION);
        return tag instanceof CardPosition ? (CardPosition) tag : CardPosition.SINGLE;
    }

    /** The title with a small "New" after it, or the title itself. */
    static View withNewLabel(TextView title, boolean isNew, RamblerWaveformDialogs.Palette pal) {
        if (!isNew) {
            return title;
        }
        Context context = title.getContext();
        TextView label = new TextView(context);
        label.setTag(NEW_LABEL_TAG);
        label.setText(RamblerText.get(context, R.string.rambler_new_label));
        label.setSingleLine(true);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        label.setTypeface(FONT_MEDIUM);
        label.setTextColor(pal.surface);
        label.setIncludeFontPadding(false);
        label.setPadding(dp(context, 7), dp(context, 3), dp(context, 7), dp(context, 3));
        label.setBackground(roundedBackground(context, 99, pal.accent, 0, 0));

        // Only as wide as its text, so the label follows the title and a long title wraps.
        LinearLayout line = new LinearLayout(context);
        line.setOrientation(LinearLayout.HORIZONTAL);
        line.setGravity(Gravity.CENTER_VERTICAL);
        line.addView(title, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout.LayoutParams labelLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        labelLp.setMarginStart(dp(context, 8));
        line.addView(label, labelLp);
        FrameLayout holder = new FrameLayout(context);
        holder.addView(line, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return holder;
    }

    static Drawable pillBackground(
            Context context, int fillColor, int strokeColor, int strokeDp, int rippleColor) {
        float radius = dpf(context, 999f);
        GradientDrawable content = new GradientDrawable();
        content.setShape(GradientDrawable.RECTANGLE);
        content.setCornerRadius(radius);
        content.setColor(fillColor);
        if (strokeDp > 0) {
            content.setStroke(Math.max(1, dp(context, strokeDp)), strokeColor);
        }
        GradientDrawable mask = new GradientDrawable();
        mask.setShape(GradientDrawable.RECTANGLE);
        mask.setCornerRadius(radius);
        mask.setColor(Color.WHITE);
        return new RippleDrawable(ColorStateList.valueOf(rippleColor), content, mask);
    }

    static Drawable roundedBackground(
            Context context, int radiusDp, int fillColor, int strokeColor, int strokeDp) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.RECTANGLE);
        d.setCornerRadius(dpf(context, radiusDp));
        d.setColor(fillColor);
        if (strokeDp > 0) {
            d.setStroke(Math.max(1, dp(context, strokeDp)), strokeColor);
        }
        return d;
    }

    static Drawable ovalRipple(Context context, int fillColor, int rippleColor) {
        GradientDrawable content = new GradientDrawable();
        content.setShape(GradientDrawable.OVAL);
        content.setColor(fillColor);
        GradientDrawable mask = new GradientDrawable();
        mask.setShape(GradientDrawable.OVAL);
        mask.setColor(Color.WHITE);
        return new RippleDrawable(ColorStateList.valueOf(rippleColor), content, mask);
    }

    /**
     * Builds a clean unboxed monochrome 22dp vector icon container (native Pixel / Gboard style).
     */
    static FrameLayout createCategoryIconBadge(
            Context context, IconType iconType, RamblerWaveformDialogs.Palette pal) {
        FrameLayout badge = new FrameLayout(context);
        VectorIconView icon = new VectorIconView(context, iconType, pal.secondary);
        FrameLayout.LayoutParams iconLp = new FrameLayout.LayoutParams(
                dp(context, 22), dp(context, 22), Gravity.CENTER);
        badge.addView(icon, iconLp);
        return badge;
    }

    /**
     * Builds an inline segmented pill control (e.g. Listening | Processing | Commit).
     * Updates active selection in place with zero view recreation.
     */
    static SegmentedControl createSegmentedControl(
            Context context,
            String[] labels,
            int initialIndex,
            IntSelectionConsumer onSelected) {
        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(context);
        LinearLayout bar = new LinearLayout(context);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setPadding(dp(context, 3), dp(context, 3), dp(context, 3), dp(context, 3));
        bar.setBackground(roundedBackground(context, 999, pal.surfaceAlt, 0, 0));

        TextView[] items = new TextView[labels.length];
        SegmentedControl control = new SegmentedControl(context, bar, items, pal, initialIndex);

        for (int i = 0; i < labels.length; i++) {
            final int idx = i;
            TextView seg = new TextView(context);
            seg.setText(labels[i]);
            seg.setGravity(Gravity.CENTER);
            seg.setSingleLine(true);
            seg.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            seg.setPadding(dp(context, 10), dp(context, 7), dp(context, 10), dp(context, 7));
            seg.setMinimumHeight(dp(context, 34));
            seg.setClickable(true);
            seg.setFocusable(true);
            seg.setOnClickListener(v -> {
                if (!seg.isEnabled()) {
                    return;
                }
                control.setSelectedIndex(idx);
                if (onSelected != null) {
                    onSelected.onSelected(idx);
                }
            });
            items[i] = seg;
            bar.addView(seg, new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));
        }
        control.applyVisuals();
        return control;
    }

    static final class SegmentedControl {
        final LinearLayout view;
        private final Context context;
        private final TextView[] items;
        private final RamblerWaveformDialogs.Palette pal;
        private int selectedIndex;

        SegmentedControl(
                Context context,
                LinearLayout view,
                TextView[] items,
                RamblerWaveformDialogs.Palette pal,
                int selectedIndex) {
            this.context = context;
            this.view = view;
            this.items = items;
            this.pal = pal;
            this.selectedIndex = Math.max(0, Math.min(selectedIndex, Math.max(0, items.length - 1)));
        }

        int getSelectedIndex() {
            return selectedIndex;
        }

        void setSelectedIndex(int index) {
            if (index < 0 || index >= items.length) {
                return;
            }
            selectedIndex = index;
            applyVisuals();
        }

        void setSegmentEnabled(int index, boolean enabled) {
            if (index < 0 || index >= items.length) {
                return;
            }
            items[index].setEnabled(enabled);
            items[index].setClickable(enabled);
            items[index].setAlpha(enabled ? 1.0f : 0.38f);
        }

        void applyVisuals() {
            for (int i = 0; i < items.length; i++) {
                boolean active = (i == selectedIndex);
                TextView seg = items[i];
                seg.setSelected(active);
                seg.setTypeface(active ? FONT_MEDIUM : FONT_REGULAR);
                seg.setTextColor(active ? pal.accent : pal.secondary);
                seg.setBackground(active
                        ? pillBackground(context, pal.selected, Color.TRANSPARENT, 0, pal.pressed)
                        : pillBackground(context, Color.TRANSPARENT, Color.TRANSPARENT, 0, pal.pressed));
            }
        }
    }

    /**
     * Builds a wrapping row of inline 1-tap selectable pill chips (optional swatch dot per chip).
     */
    static InlineChipGroup createInlineChoiceChips(
            Context context,
            String[] values,
            String[] labels,
            int[] optionalDotColors,
            String initialValue,
            StringSelectionConsumer onSelected) {
        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(context);
        FlowRowLayout flow = new FlowRowLayout(context, dp(context, 8), dp(context, 8));
        LinearLayout[] chips = new LinearLayout[values.length];
        TextView[] textViews = new TextView[values.length];
        InlineChipGroup group = new InlineChipGroup(
                context, flow, values, chips, textViews, pal, initialValue);

        for (int i = 0; i < values.length; i++) {
            final String optionValue = values[i];
            LinearLayout chip = new LinearLayout(context);
            chip.setOrientation(LinearLayout.HORIZONTAL);
            chip.setGravity(Gravity.CENTER_VERTICAL);
            chip.setPadding(dp(context, 13), dp(context, 7), dp(context, 13), dp(context, 7));
            chip.setMinimumHeight(dp(context, 36));
            chip.setClickable(true);
            chip.setFocusable(true);

            if (optionalDotColors != null && i < optionalDotColors.length && optionalDotColors[i] != 0) {
                View dot = new View(context);
                GradientDrawable dotBg = new GradientDrawable();
                dotBg.setShape(GradientDrawable.OVAL);
                dotBg.setColor(optionalDotColors[i]);
                dotBg.setStroke(Math.max(1, dp(context, 1)), pal.stroke);
                dot.setBackground(dotBg);
                LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(
                        dp(context, 9), dp(context, 9));
                dotLp.rightMargin = dp(context, 7);
                chip.addView(dot, dotLp);
            }

            TextView labelView = new TextView(context);
            labelView.setText(labels[i]);
            labelView.setSingleLine(true);
            labelView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            chip.addView(labelView);

            chip.setOnClickListener(v -> {
                group.setSelectedValue(optionValue);
                if (onSelected != null) {
                    onSelected.onSelected(optionValue);
                }
            });

            chips[i] = chip;
            textViews[i] = labelView;
            flow.addView(chip);
        }
        group.applyVisuals();
        return group;
    }

    static final class InlineChipGroup {
        final FlowRowLayout view;
        private final Context context;
        private final String[] values;
        private final LinearLayout[] chips;
        private final TextView[] textViews;
        private final RamblerWaveformDialogs.Palette pal;
        private String selectedValue;

        InlineChipGroup(
                Context context,
                FlowRowLayout view,
                String[] values,
                LinearLayout[] chips,
                TextView[] textViews,
                RamblerWaveformDialogs.Palette pal,
                String selectedValue) {
            this.context = context;
            this.view = view;
            this.values = values;
            this.chips = chips;
            this.textViews = textViews;
            this.pal = pal;
            this.selectedValue = selectedValue;
        }

        String getSelectedValue() {
            return selectedValue;
        }

        void setSelectedValue(String value) {
            this.selectedValue = value;
            applyVisuals();
        }

        void applyVisuals() {
            for (int i = 0; i < values.length; i++) {
                boolean active = selectedValue != null && selectedValue.equals(values[i]);
                chips[i].setSelected(active);
                chips[i].setBackground(pillBackground(
                        context,
                        active ? pal.selected : pal.surfaceAlt,
                        Color.TRANSPARENT,
                        0,
                        pal.pressed));
                textViews[i].setTypeface(active ? FONT_MEDIUM : FONT_REGULAR);
                textViews[i].setTextColor(active ? pal.accent : pal.primary);
            }
        }
    }

    /**
     * Adds a compact "Starter templates" chip strip into any dialog or form container,
     * with clear active/inactive visual state matching {@link InlineChipGroup}.
     */
    static TemplateChipStrip addStarterTemplateStrip(
            Context context,
            LinearLayout parent,
            String headerText,
            List<TemplateChip> templates,
            TemplateChipConsumer onPicked) {
        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(context);
        LinearLayout wrap = new LinearLayout(context);
        wrap.setOrientation(LinearLayout.VERTICAL);

        TextView header = new TextView(context);
        header.setText(headerText == null ? RamblerText.get(context, R.string.rambler_prod_starter_templates_header) : headerText);
        header.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        header.setTypeface(FONT_MEDIUM);
        header.setTextColor(pal.secondary);
        LinearLayout.LayoutParams hLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hLp.bottomMargin = dp(context, 6);
        wrap.addView(header, hLp);

        FlowRowLayout flow = new FlowRowLayout(context, dp(context, 7), dp(context, 7));
        TextView[] chipViews = new TextView[templates.size()];
        String[] labels = new String[templates.size()];
        TemplateChipStrip strip = new TemplateChipStrip(context, wrap, labels, chipViews, pal);

        for (int i = 0; i < templates.size(); i++) {
            final TemplateChip template = templates.get(i);
            TextView chip = new TextView(context);
            chip.setText(template.label);
            chip.setSingleLine(true);
            chip.setGravity(Gravity.CENTER);
            chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            chip.setPadding(dp(context, 12), dp(context, 7), dp(context, 12), dp(context, 7));
            chip.setMinimumHeight(dp(context, 36));
            chip.setClickable(true);
            chip.setFocusable(true);
            chip.setOnClickListener(v -> {
                strip.setSelectedLabel(template.label);
                if (onPicked != null) {
                    onPicked.onTemplatePicked(template);
                }
            });
            labels[i] = template.label;
            chipViews[i] = chip;
            flow.addView(chip);
        }
        strip.applyVisuals();
        wrap.addView(flow, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout.LayoutParams wrapLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        wrapLp.topMargin = dp(context, 8);
        wrapLp.bottomMargin = dp(context, 4);
        parent.addView(wrap, wrapLp);
        return strip;
    }

    static final class TemplateChipStrip {
        final LinearLayout view;
        private final Context context;
        private final String[] labels;
        private final TextView[] chips;
        private final RamblerWaveformDialogs.Palette pal;
        private String selectedLabel;

        TemplateChipStrip(
                Context context,
                LinearLayout view,
                String[] labels,
                TextView[] chips,
                RamblerWaveformDialogs.Palette pal) {
            this.context = context;
            this.view = view;
            this.labels = labels;
            this.chips = chips;
            this.pal = pal;
        }

        String getSelectedLabel() {
            return selectedLabel;
        }

        void setSelectedLabel(String label) {
            this.selectedLabel = label;
            applyVisuals();
        }

        void clearSelection() {
            if (selectedLabel != null) {
                selectedLabel = null;
                applyVisuals();
            }
        }

        void applyVisuals() {
            for (int i = 0; i < labels.length; i++) {
                boolean active = selectedLabel != null && selectedLabel.equals(labels[i]);
                chips[i].setSelected(active);
                chips[i].setTypeface(active ? FONT_MEDIUM : FONT_REGULAR);
                chips[i].setTextColor(active ? pal.accent : pal.primary);
                chips[i].setBackground(pillBackground(
                        context,
                        active ? pal.selected : pal.surfaceAlt,
                        Color.TRANSPARENT,
                        0,
                        pal.pressed));
            }
        }
    }

    interface TemplateChipConsumer {
        void onTemplatePicked(TemplateChip chip);
    }

    /**
     * Builds an accessible pill action button (>= 36dp tall) with ripple feedback.
     */
    static void stylePillButton(
            Context context,
            TextView btn,
            boolean accented,
            RamblerWaveformDialogs.Palette pal) {
        btn.setTextColor(accented ? pal.accent : pal.secondary);
        btn.setBackground(pillBackground(
                context,
                accented ? pal.selected : pal.surfaceAlt,
                Color.TRANSPARENT,
                0,
                pal.pressed));
    }

    static TextView createPillButton(
            Context context,
            String label,
            boolean accented,
            RamblerWaveformDialogs.Palette pal,
            Runnable onClick) {
        TextView btn = new TextView(context);
        btn.setText(label);
        btn.setGravity(Gravity.CENTER);
        btn.setSingleLine(true);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        btn.setTypeface(FONT_MEDIUM);
        btn.setPadding(dp(context, 14), dp(context, 8), dp(context, 14), dp(context, 8));
        btn.setMinimumHeight(dp(context, 36));
        stylePillButton(context, btn, accented, pal);
        btn.setClickable(onClick != null);
        btn.setFocusable(onClick != null);
        if (onClick != null) {
            btn.setOnClickListener(v -> onClick.run());
        }
        return btn;
    }

    /**
     * Builds a compact 36dp circular/rounded icon button with ripple feedback.
     */
    static FrameLayout createIconButton(
            Context context,
            IconType iconType,
            String contentDescription,
            boolean accented,
            RamblerWaveformDialogs.Palette pal,
            Runnable onClick) {
        FrameLayout btn = new FrameLayout(context);
        btn.setClickable(onClick != null);
        btn.setFocusable(onClick != null);
        if (contentDescription != null) {
            btn.setContentDescription(contentDescription);
        }
        int iconColor = accented ? pal.accent : pal.secondary;
        int fillColor = accented ? pal.selected : pal.surfaceAlt;
        btn.setBackground(pillBackground(context, fillColor, Color.TRANSPARENT, 0, pal.pressed));

        VectorIconView icon = new VectorIconView(context, iconType, iconColor);
        btn.addView(icon, new FrameLayout.LayoutParams(
                dp(context, 17), dp(context, 17), Gravity.CENTER));
        if (onClick != null) {
            btn.setOnClickListener(v -> onClick.run());
        }
        return btn;
    }

    /**
     * Applies unified Material 3 outlined input styling (rounded 14dp container with focus border)
     * directly to an existing {@link EditText} without changing its text, hint, or tag.
     */
    static EditText styleInput(Context context, EditText input) {
        if (context == null || input == null) {
            return input;
        }
        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(context);
        input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        input.setTextColor(pal.primary);
        input.setHintTextColor(pal.secondary);
        input.setPadding(dp(context, 14), dp(context, 11), dp(context, 14), dp(context, 11));
        input.setMinimumHeight(dp(context, 46));
        Drawable unfocusedBg = roundedBackground(context, 14, pal.surfaceAlt, pal.stroke, 1);
        Drawable focusedBg = roundedBackground(context, 14, pal.surfaceAlt, pal.accent, 2);
        input.setBackground(input.hasFocus() ? focusedBg : unfocusedBg);
        View.OnFocusChangeListener prev = input.getOnFocusChangeListener();
        input.setOnFocusChangeListener((v, hasFocus) -> {
            input.setBackground(hasFocus ? focusedBg : unfocusedBg);
            if (prev != null) {
                prev.onFocusChange(v, hasFocus);
            }
        });
        return input;
    }

    /**
     * M3 card row with a {@link PillSwitchView} for dialogs (replaces raw stock {@code CheckBox}).
     */
    static final class DialogSwitchRow {
        final LinearLayout view;
        final TextView labelView;
        final PillSwitchView switchView;

        DialogSwitchRow(LinearLayout view, TextView labelView, PillSwitchView switchView) {
            this.view = view;
            this.labelView = labelView;
            this.switchView = switchView;
        }

        boolean isChecked() {
            return switchView.isChecked();
        }

        void setChecked(boolean checked) {
            switchView.setChecked(checked, false);
        }

        void setVisibility(int visibility) {
            view.setVisibility(visibility);
        }
    }

    static DialogSwitchRow createDialogSwitchRow(
            Context context,
            String label,
            boolean initialChecked,
            BooleanConsumer onChanged) {
        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(context);
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(context, 14), dp(context, 10), dp(context, 12), dp(context, 10));
        row.setMinimumHeight(dp(context, 48));
        row.setClickable(true);
        row.setFocusable(true);
        GradientDrawable content = new GradientDrawable();
        content.setShape(GradientDrawable.RECTANGLE);
        content.setCornerRadius(dpf(context, 14f));
        content.setColor(pal.surfaceAlt);
        GradientDrawable mask = new GradientDrawable();
        mask.setShape(GradientDrawable.RECTANGLE);
        mask.setCornerRadius(dpf(context, 14f));
        mask.setColor(Color.WHITE);
        row.setBackground(new RippleDrawable(ColorStateList.valueOf(pal.pressed), content, mask));

        TextView labelView = new TextView(context);
        labelView.setText(label == null ? "" : label);
        labelView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        labelView.setTypeface(FONT_REGULAR);
        labelView.setTextColor(pal.primary);
        LinearLayout.LayoutParams lblLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        lblLp.rightMargin = dp(context, 10);
        row.addView(labelView, lblLp);

        PillSwitchView sw = new PillSwitchView(context);
        sw.setCheckedSilent(initialChecked);
        sw.setClickable(false);
        sw.setFocusable(false);
        row.addView(sw);

        row.setOnClickListener(v -> {
            boolean next = !sw.isChecked();
            sw.setChecked(next, true);
            if (onChanged != null) {
                onChanged.onChanged(next);
            }
        });
        return new DialogSwitchRow(row, labelView, sw);
    }

    /**
     * Applies unified Material 3 rounded dialog surface and pill action buttons to a shown
     * {@link AlertDialog}, preserving standard {@link AlertDialog} button IDs for full
     * accessibility and Robolectric compatibility.
     */
    static AlertDialog showM3Dialog(AlertDialog dialog) {
        if (dialog == null) {
            return null;
        }
        dialog.show();
        styleDialog(dialog);
        return dialog;
    }

    static void styleDialog(AlertDialog dialog) {
        if (dialog == null) {
            return;
        }
        try {
            Context context = dialog.getContext();
            RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(context);

            Window window = dialog.getWindow();
            if (window != null) {
                GradientDrawable bg = new GradientDrawable();
                bg.setShape(GradientDrawable.RECTANGLE);
                bg.setCornerRadius(dpf(context, 28f));
                bg.setColor(pal.surface);
                int inset = dp(context, 14);
                window.setBackgroundDrawable(new InsetDrawable(bg, inset, inset, inset, inset));
            }

            styleDialogButton(context, dialog.getButton(AlertDialog.BUTTON_POSITIVE), true, false, pal);
            styleDialogButton(context, dialog.getButton(AlertDialog.BUTTON_NEGATIVE), false, false, pal);
            Button neutral = dialog.getButton(AlertDialog.BUTTON_NEUTRAL);
            if (neutral != null) {
                CharSequence txt = neutral.getText();
                String deleteWord = RamblerText.get(context, R.string.rambler_common_delete);
                String resetWord = RamblerText.get(context, R.string.rambler_common_reset);
                boolean removes = txt != null
                        && (txt.toString().equalsIgnoreCase(deleteWord)
                                || txt.toString().equalsIgnoreCase(resetWord));
                styleDialogButton(context, neutral, false, removes, pal);
            }
        } catch (Throwable ignored) {
            // Safe in Robolectric or custom host themes.
        }
    }

    private static void styleDialogButton(
            Context context,
            Button button,
            boolean primary,
            boolean removes,
            RamblerWaveformDialogs.Palette pal) {
        if (button == null || button.getVisibility() != View.VISIBLE) {
            return;
        }
        int btnHeight = dp(context, 40);
        button.setAllCaps(false);
        button.setTypeface(FONT_MEDIUM);
        button.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        button.setGravity(Gravity.CENTER);
        button.setSingleLine(true);
        button.setMinHeight(0);
        button.setMinimumHeight(btnHeight);
        button.setMinWidth(dp(context, 64));
        button.setMinimumWidth(dp(context, 64));
        button.setPadding(dp(context, 20), dp(context, 8), dp(context, 20), dp(context, 8));
        if (primary) {
            button.setTextColor(pal.onAccent);
            button.setBackground(pillBackground(context, pal.accent, Color.TRANSPARENT, 0, pal.pressed));
        } else if (removes) {
            // Plain, like the delete buttons on the pages, but set apart from Cancel.
            button.setTextColor(pal.primary);
            button.setBackground(pillBackground(
                    context, pal.surfaceAlt, Color.TRANSPARENT, 0, pal.pressed));
        } else {
            button.setTextColor(pal.accent);
            button.setBackground(pillBackground(
                    context, Color.TRANSPARENT, Color.TRANSPARENT, 0, pal.pressed));
        }
        ViewGroup.LayoutParams rawLp = button.getLayoutParams();
        if (rawLp instanceof LinearLayout.LayoutParams) {
            LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) rawLp;
            lp.height = btnHeight;
            lp.gravity = Gravity.CENTER_VERTICAL;
            lp.setMarginStart(dp(context, 8));
            button.setLayoutParams(lp);
        }
    }

    /**
     * Lightweight horizontal wrapping layout for chips.
     */
    static final class FlowRowLayout extends ViewGroup {
        private final int hGap;
        private final int vGap;

        FlowRowLayout(Context context, int hGapPx, int vGapPx) {
            super(context);
            this.hGap = hGapPx;
            this.vGap = vGapPx;
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int maxWidth = MeasureSpec.getMode(widthMeasureSpec) == MeasureSpec.UNSPECIFIED
                    ? Integer.MAX_VALUE
                    : MeasureSpec.getSize(widthMeasureSpec);
            int availWidth = Math.max(0, maxWidth - getPaddingLeft() - getPaddingRight());

            int lineWidth = 0;
            int lineHeight = 0;
            int totalHeight = getPaddingTop() + getPaddingBottom();
            int usedMaxWidth = 0;

            for (int i = 0; i < getChildCount(); i++) {
                View child = getChildAt(i);
                if (child.getVisibility() == GONE) {
                    continue;
                }
                measureChild(child, widthMeasureSpec, heightMeasureSpec);
                int cw = child.getMeasuredWidth();
                int ch = child.getMeasuredHeight();
                if (lineWidth > 0 && lineWidth + hGap + cw > availWidth) {
                    usedMaxWidth = Math.max(usedMaxWidth, lineWidth);
                    totalHeight += lineHeight + vGap;
                    lineWidth = cw;
                    lineHeight = ch;
                } else {
                    lineWidth = (lineWidth == 0) ? cw : (lineWidth + hGap + cw);
                    lineHeight = Math.max(lineHeight, ch);
                }
            }
            if (lineHeight > 0) {
                usedMaxWidth = Math.max(usedMaxWidth, lineWidth);
                totalHeight += lineHeight;
            }
            int finalWidth = MeasureSpec.getMode(widthMeasureSpec) == MeasureSpec.EXACTLY
                    ? MeasureSpec.getSize(widthMeasureSpec)
                    : resolveSize(usedMaxWidth + getPaddingLeft() + getPaddingRight(), widthMeasureSpec);
            setMeasuredDimension(finalWidth, resolveSize(totalHeight, heightMeasureSpec));
        }

        @Override
        protected void onLayout(boolean changed, int l, int t, int r, int b) {
            int availWidth = (r - l) - getPaddingLeft() - getPaddingRight();
            int x = getPaddingLeft();
            int y = getPaddingTop();
            int lineHeight = 0;

            for (int i = 0; i < getChildCount(); i++) {
                View child = getChildAt(i);
                if (child.getVisibility() == GONE) {
                    continue;
                }
                int cw = child.getMeasuredWidth();
                int ch = child.getMeasuredHeight();
                if (x > getPaddingLeft() && (x - getPaddingLeft()) + cw > availWidth) {
                    x = getPaddingLeft();
                    y += lineHeight + vGap;
                    lineHeight = 0;
                }
                child.layout(x, y, x + cw, y + ch);
                x += cw + hGap;
                lineHeight = Math.max(lineHeight, ch);
            }
        }
    }

    /**
     * Custom Material 3 Expressive animated pill switch with smooth thumb &amp; track interpolation.
     */
    static final class PillSwitchView extends View implements Checkable {
        interface OnCheckedChangeListener {
            void onCheckedChanged(PillSwitchView switchView, boolean isChecked);
        }

        private final float density;
        private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint thumbPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint checkPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF trackRect = new RectF();
        private final RamblerWaveformDialogs.Palette pal;

        private boolean checked;
        private float progress;
        private ValueAnimator animator;
        private OnCheckedChangeListener listener;

        PillSwitchView(Context context) {
            super(context);
            this.density = context.getResources().getDisplayMetrics().density;
            this.pal = RamblerWaveformDialogs.palette(context);

            trackPaint.setStyle(Paint.Style.FILL);
            strokePaint.setStyle(Paint.Style.STROKE);
            strokePaint.setStrokeWidth(1.6f * density);
            thumbPaint.setStyle(Paint.Style.FILL);
            checkPaint.setStyle(Paint.Style.STROKE);
            checkPaint.setStrokeWidth(1.8f * density);
            checkPaint.setStrokeCap(Paint.Cap.ROUND);
            checkPaint.setStrokeJoin(Paint.Join.ROUND);

            setClickable(true);
            setFocusable(true);
        }

        void setOnCheckedChangeListener(OnCheckedChangeListener listener) {
            this.listener = listener;
        }

        void setCheckedSilent(boolean checked) {
            if (animator != null) {
                animator.cancel();
                animator = null;
            }
            this.checked = checked;
            this.progress = checked ? 1f : 0f;
            invalidate();
        }

        @Override
        public void setChecked(boolean checked) {
            setChecked(checked, true);
        }

        void setChecked(boolean nextChecked, boolean animate) {
            if (this.checked == nextChecked) {
                return;
            }
            this.checked = nextChecked;
            animateTo(nextChecked ? 1f : 0f, animate);
            if (listener != null) {
                listener.onCheckedChanged(this, nextChecked);
            }
        }

        @Override
        public boolean isChecked() {
            return checked;
        }

        @Override
        public void toggle() {
            setChecked(!checked, true);
        }

        @Override
        public boolean performClick() {
            toggle();
            return super.performClick();
        }

        private void animateTo(float target, boolean animate) {
            if (animator != null) {
                animator.cancel();
                animator = null;
            }
            if (!animate || !isAttachedToWindow()) {
                this.progress = target;
                invalidate();
                return;
            }
            animator = ValueAnimator.ofFloat(progress, target);
            animator.setDuration(180L);
            animator.setInterpolator(new DecelerateInterpolator());
            animator.addUpdateListener(a -> {
                progress = (Float) a.getAnimatedValue();
                invalidate();
            });
            animator.start();
        }

        @Override
        protected void onDetachedFromWindow() {
            if (animator != null) {
                animator.cancel();
                animator = null;
            }
            super.onDetachedFromWindow();
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int w = Math.round(52f * density);
            int h = Math.round(30f * density);
            setMeasuredDimension(resolveSize(w, widthMeasureSpec), resolveSize(h, heightMeasureSpec));
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) {
                return;
            }
            float pad = 1.2f * density;
            trackRect.set(pad, pad, w - pad, h - pad);
            float radius = trackRect.height() * 0.5f;

            int trackColor = RamblerWaveformDialogs.blendColors(pal.surfaceAlt, pal.accent, progress);
            trackPaint.setColor(trackColor);
            canvas.drawRoundRect(trackRect, radius, radius, trackPaint);

            if (progress < 0.99f) {
                int borderAlpha = Math.round((1f - progress) * 140f);
                strokePaint.setColor(RamblerWaveformDialogs.withAlpha(pal.secondary, borderAlpha));
                canvas.drawRoundRect(trackRect, radius, radius, strokePaint);
            }

            float thumbRadiusOff = 7.5f * density;
            float thumbRadiusOn = 11f * density;
            float thumbRadius = thumbRadiusOff + (thumbRadiusOn - thumbRadiusOff) * progress;

            float cxOff = trackRect.left + radius;
            float cxOn = trackRect.right - radius;
            float cx = cxOff + (cxOn - cxOff) * progress;
            float cy = trackRect.centerY();

            int thumbColor = RamblerWaveformDialogs.blendColors(pal.secondary, pal.onAccent, progress);
            thumbPaint.setColor(thumbColor);
            canvas.drawCircle(cx, cy, thumbRadius, thumbPaint);

            if (progress > 0.55f) {
                float checkAlpha = (progress - 0.55f) / 0.45f;
                checkPaint.setColor(RamblerWaveformDialogs.withAlpha(
                        pal.accent, Math.round(checkAlpha * 255f)));
                float s = 4.0f * density;
                canvas.drawLine(cx - s * 0.85f, cy + s * 0.05f, cx - s * 0.15f, cy + s * 0.72f, checkPaint);
                canvas.drawLine(cx - s * 0.15f, cy + s * 0.72f, cx + s * 0.92f, cy - s * 0.58f, checkPaint);
            }
        }
    }

    /**
     * Lightweight Canvas-drawn procedural icon view (zero drawable XML dependencies).
     */
    static final class VectorIconView extends View {
        private final IconType iconType;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final RectF rect = new RectF();
        private int color;

        VectorIconView(Context context, IconType iconType, int color) {
            super(context);
            this.iconType = iconType;
            this.color = color;
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
            paint.setColor(color);
            fillPaint.setStyle(Paint.Style.FILL);
            fillPaint.setColor(color);
        }

        IconType getIconType() {
            return iconType;
        }

        void setIconColor(int nextColor) {
            this.color = nextColor;
            paint.setColor(nextColor);
            fillPaint.setColor(nextColor);
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) {
                return;
            }
            float s = Math.min(w, h);
            float ox = (w - s) * 0.5f;
            float oy = (h - s) * 0.5f;
            paint.setStrokeWidth(Math.max(1.5f, s * 0.095f));

            switch (iconType) {
                case WAVEFORM: {
                    float[] heights = {0.28f, 0.56f, 0.82f, 0.52f, 0.30f};
                    float barW = s * 0.105f;
                    float gap = (s * 0.84f - barW * 5f) / 4f;
                    float x = ox + s * 0.08f;
                    for (float frac : heights) {
                        float bh = s * frac;
                        float top = oy + (s - bh) * 0.5f;
                        rect.set(x, top, x + barW, top + bh);
                        canvas.drawRoundRect(rect, barW * 0.5f, barW * 0.5f, fillPaint);
                        x += barW + gap;
                    }
                    break;
                }
                case LIVE_PREVIEW: {
                    // Floating live-captions pill with a live dot and streaming text lines
                    rect.set(ox + s * 0.08f, oy + s * 0.22f, ox + s * 0.92f, oy + s * 0.78f);
                    float r = s * 0.24f;
                    canvas.drawRoundRect(rect, r, r, paint);
                    canvas.drawCircle(ox + s * 0.27f, oy + s * 0.50f, s * 0.085f, fillPaint);
                    canvas.drawLine(ox + s * 0.44f, oy + s * 0.42f, ox + s * 0.76f, oy + s * 0.42f, paint);
                    canvas.drawLine(ox + s * 0.44f, oy + s * 0.58f, ox + s * 0.66f, oy + s * 0.58f, paint);
                    break;
                }
                case INSTRUCTIONS: {
                    // Sparkle + prompt lines
                    canvas.drawLine(ox + s * 0.14f, oy + s * 0.30f, ox + s * 0.54f, oy + s * 0.30f, paint);
                    canvas.drawLine(ox + s * 0.14f, oy + s * 0.54f, ox + s * 0.72f, oy + s * 0.54f, paint);
                    canvas.drawLine(ox + s * 0.14f, oy + s * 0.78f, ox + s * 0.56f, oy + s * 0.78f, paint);
                    // 4-point sparkle top-right
                    float sx = ox + s * 0.78f;
                    float sy = oy + s * 0.24f;
                    float sr = s * 0.15f;
                    path.reset();
                    path.moveTo(sx, sy - sr);
                    path.quadTo(sx, sy, sx + sr, sy);
                    path.quadTo(sx, sy, sx, sy + sr);
                    path.quadTo(sx, sy, sx - sr, sy);
                    path.quadTo(sx, sy, sx, sy - sr);
                    path.close();
                    canvas.drawPath(path, fillPaint);
                    break;
                }
                case AI_REWRITE: {
                    // Primary 4-point AI sparkle + secondary accent sparkle
                    float cx1 = ox + s * 0.44f;
                    float cy1 = oy + s * 0.54f;
                    float r1 = s * 0.34f;
                    path.reset();
                    path.moveTo(cx1, cy1 - r1);
                    path.quadTo(cx1, cy1, cx1 + r1, cy1);
                    path.quadTo(cx1, cy1, cx1, cy1 + r1);
                    path.quadTo(cx1, cy1, cx1 - r1, cy1);
                    path.quadTo(cx1, cy1, cx1, cy1 - r1);
                    path.close();
                    canvas.drawPath(path, fillPaint);

                    float cx2 = ox + s * 0.77f;
                    float cy2 = oy + s * 0.24f;
                    float r2 = s * 0.16f;
                    path.reset();
                    path.moveTo(cx2, cy2 - r2);
                    path.quadTo(cx2, cy2, cx2 + r2, cy2);
                    path.quadTo(cx2, cy2, cx2, cy2 + r2);
                    path.quadTo(cx2, cy2, cx2 - r2, cy2);
                    path.quadTo(cx2, cy2, cx2, cy2 - r2);
                    path.close();
                    canvas.drawPath(path, fillPaint);
                    break;
                }
                case AI_ACTIONS: {
                    // Speech bubble with a sparkle: what you said, changed by AI
                    float l = ox + s * 0.10f;
                    float t = oy + s * 0.14f;
                    float r = ox + s * 0.90f;
                    float b = oy + s * 0.72f;
                    float c = s * 0.16f;
                    path.reset();
                    path.moveTo(l + c, t);
                    path.lineTo(r - c, t);
                    path.quadTo(r, t, r, t + c);
                    path.lineTo(r, b - c);
                    path.quadTo(r, b, r - c, b);
                    path.lineTo(ox + s * 0.46f, b);
                    path.lineTo(ox + s * 0.26f, oy + s * 0.90f);
                    path.lineTo(ox + s * 0.26f, b);
                    path.quadTo(l, b, l, b - c);
                    path.lineTo(l, t + c);
                    path.quadTo(l, t, l + c, t);
                    path.close();
                    canvas.drawPath(path, paint);

                    float cx = ox + s * 0.50f;
                    float cy = oy + s * 0.43f;
                    float sr = s * 0.20f;
                    path.reset();
                    path.moveTo(cx, cy - sr);
                    path.quadTo(cx, cy, cx + sr, cy);
                    path.quadTo(cx, cy, cx, cy + sr);
                    path.quadTo(cx, cy, cx - sr, cy);
                    path.quadTo(cx, cy, cx, cy - sr);
                    path.close();
                    canvas.drawPath(path, fillPaint);
                    break;
                }
                case LLM_API: {
                    // Clean key icon for BYOK API settings
                    float ringCx = ox + s * 0.34f;
                    float ringCy = oy + s * 0.50f;
                    float ringR = s * 0.20f;
                    canvas.drawCircle(ringCx, ringCy, ringR, paint);
                    canvas.drawLine(ringCx + ringR, ringCy, ox + s * 0.88f, ringCy, paint);
                    canvas.drawLine(ox + s * 0.72f, ringCy, ox + s * 0.72f, ringCy + s * 0.16f, paint);
                    canvas.drawLine(ox + s * 0.86f, ringCy, ox + s * 0.86f, ringCy + s * 0.13f, paint);
                    break;
                }
                case BEHAVIOR: {
                    // Equalizer / sliders
                    float y1 = oy + s * 0.32f;
                    float y2 = oy + s * 0.68f;
                    canvas.drawLine(ox + s * 0.12f, y1, ox + s * 0.88f, y1, paint);
                    canvas.drawLine(ox + s * 0.12f, y2, ox + s * 0.88f, y2, paint);
                    canvas.drawCircle(ox + s * 0.35f, y1, s * 0.11f, fillPaint);
                    canvas.drawCircle(ox + s * 0.66f, y2, s * 0.11f, fillPaint);
                    break;
                }
                case PRODUCTIVITY: {
                    // Lightning bolt
                    path.reset();
                    path.moveTo(ox + s * 0.56f, oy + s * 0.10f);
                    path.lineTo(ox + s * 0.24f, oy + s * 0.54f);
                    path.lineTo(ox + s * 0.50f, oy + s * 0.54f);
                    path.lineTo(ox + s * 0.44f, oy + s * 0.90f);
                    path.lineTo(ox + s * 0.76f, oy + s * 0.46f);
                    path.lineTo(ox + s * 0.50f, oy + s * 0.46f);
                    path.close();
                    canvas.drawPath(path, fillPaint);
                    break;
                }
                case DICTIONARY: {
                    // Open book
                    path.reset();
                    path.moveTo(ox + s * 0.50f, oy + s * 0.28f);
                    path.quadTo(ox + s * 0.32f, oy + s * 0.18f, ox + s * 0.12f, oy + s * 0.24f);
                    path.lineTo(ox + s * 0.12f, oy + s * 0.76f);
                    path.quadTo(ox + s * 0.32f, oy + s * 0.70f, ox + s * 0.50f, oy + s * 0.80f);
                    path.quadTo(ox + s * 0.68f, oy + s * 0.70f, ox + s * 0.88f, oy + s * 0.76f);
                    path.lineTo(ox + s * 0.88f, oy + s * 0.24f);
                    path.quadTo(ox + s * 0.68f, oy + s * 0.18f, ox + s * 0.50f, oy + s * 0.28f);
                    canvas.drawPath(path, paint);
                    canvas.drawLine(ox + s * 0.50f, oy + s * 0.28f, ox + s * 0.50f, oy + s * 0.80f, paint);
                    break;
                }
                case HISTORY: {
                    // Clock circle + hands
                    float cx = ox + s * 0.50f;
                    float cy = oy + s * 0.50f;
                    canvas.drawCircle(cx, cy, s * 0.36f, paint);
                    canvas.drawLine(cx, cy, cx, cy - s * 0.20f, paint);
                    canvas.drawLine(cx, cy, cx + s * 0.16f, cy + s * 0.10f, paint);
                    break;
                }
                case BACKUP: {
                    // Transfer / export-import box with arrow
                    rect.set(ox + s * 0.16f, oy + s * 0.54f, ox + s * 0.84f, oy + s * 0.84f);
                    path.reset();
                    path.moveTo(rect.left, rect.top);
                    path.lineTo(rect.left, rect.bottom);
                    path.lineTo(rect.right, rect.bottom);
                    path.lineTo(rect.right, rect.top);
                    canvas.drawPath(path, paint);
                    float cx = ox + s * 0.50f;
                    canvas.drawLine(cx, oy + s * 0.16f, cx, oy + s * 0.64f, paint);
                    canvas.drawLine(cx - s * 0.16f, oy + s * 0.34f, cx, oy + s * 0.16f, paint);
                    canvas.drawLine(cx + s * 0.16f, oy + s * 0.34f, cx, oy + s * 0.16f, paint);
                    break;
                }
                case SANDBOX: {
                    // Microphone icon
                    float cx = ox + s * 0.50f;
                    rect.set(cx - s * 0.15f, oy + s * 0.14f, cx + s * 0.15f, oy + s * 0.56f);
                    canvas.drawRoundRect(rect, s * 0.15f, s * 0.15f, fillPaint);
                    rect.set(cx - s * 0.28f, oy + s * 0.26f, cx + s * 0.28f, oy + s * 0.68f);
                    canvas.drawArc(rect, 0f, 180f, false, paint);
                    canvas.drawLine(cx, oy + s * 0.68f, cx, oy + s * 0.86f, paint);
                    canvas.drawLine(cx - s * 0.16f, oy + s * 0.86f, cx + s * 0.16f, oy + s * 0.86f, paint);
                    break;
                }
                case SEARCH: {
                    float cx = ox + s * 0.44f;
                    float cy = oy + s * 0.44f;
                    float r = s * 0.27f;
                    canvas.drawCircle(cx, cy, r, paint);
                    canvas.drawLine(cx + r * 0.72f, cy + r * 0.72f, ox + s * 0.84f, oy + s * 0.84f, paint);
                    break;
                }
                case SEARCH_AI: {
                    // Magnifying glass with a crisp 4-point sparkle at upper-right
                    float cx = ox + s * 0.42f;
                    float cy = oy + s * 0.48f;
                    float r = s * 0.25f;
                    canvas.drawCircle(cx, cy, r, paint);
                    canvas.drawLine(cx + r * 0.72f, cy + r * 0.72f, ox + s * 0.80f, oy + s * 0.86f, paint);
                    float sx = ox + s * 0.76f;
                    float sy = oy + s * 0.22f;
                    float sr = s * 0.16f;
                    path.reset();
                    path.moveTo(sx, sy - sr);
                    path.quadTo(sx, sy, sx + sr, sy);
                    path.quadTo(sx, sy, sx, sy + sr);
                    path.quadTo(sx, sy, sx - sr, sy);
                    path.quadTo(sx, sy, sx, sy - sr);
                    path.close();
                    canvas.drawPath(path, fillPaint);
                    break;
                }
                case SPARKLE: {
                    // Clean single 4-point sparkle for smart search tip & AI search
                    float cx = ox + s * 0.50f;
                    float cy = oy + s * 0.50f;
                    float r = s * 0.40f;
                    path.reset();
                    path.moveTo(cx, cy - r);
                    path.quadTo(cx, cy, cx + r, cy);
                    path.quadTo(cx, cy, cx, cy + r);
                    path.quadTo(cx, cy, cx - r, cy);
                    path.quadTo(cx, cy, cx, cy - r);
                    path.close();
                    canvas.drawPath(path, fillPaint);
                    break;
                }
                case BACK: {
                    float cy = oy + s * 0.50f;
                    canvas.drawLine(ox + s * 0.80f, cy, ox + s * 0.22f, cy, paint);
                    canvas.drawLine(ox + s * 0.46f, oy + s * 0.24f, ox + s * 0.20f, cy, paint);
                    canvas.drawLine(ox + s * 0.46f, oy + s * 0.76f, ox + s * 0.20f, cy, paint);
                    break;
                }
                case CHEVRON: {
                    canvas.drawLine(ox + s * 0.36f, oy + s * 0.24f, ox + s * 0.64f, oy + s * 0.50f, paint);
                    canvas.drawLine(ox + s * 0.64f, oy + s * 0.50f, ox + s * 0.36f, oy + s * 0.76f, paint);
                    break;
                }
                case CLEAR: {
                    canvas.drawLine(ox + s * 0.26f, oy + s * 0.26f, ox + s * 0.74f, oy + s * 0.74f, paint);
                    canvas.drawLine(ox + s * 0.74f, oy + s * 0.26f, ox + s * 0.26f, oy + s * 0.74f, paint);
                    break;
                }
                case EXPAND_DOWN: {
                    canvas.drawLine(ox + s * 0.24f, oy + s * 0.38f, ox + s * 0.50f, oy + s * 0.64f, paint);
                    canvas.drawLine(ox + s * 0.50f, oy + s * 0.64f, ox + s * 0.76f, oy + s * 0.38f, paint);
                    break;
                }
                case EXPAND_UP: {
                    canvas.drawLine(ox + s * 0.24f, oy + s * 0.62f, ox + s * 0.50f, oy + s * 0.36f, paint);
                    canvas.drawLine(ox + s * 0.50f, oy + s * 0.36f, ox + s * 0.76f, oy + s * 0.62f, paint);
                    break;
                }
                case GITHUB: {
                    // Clean issue / GitHub-style circle with centered dot (GitHub Issues mark)
                    float cx = ox + s * 0.50f;
                    float cy = oy + s * 0.50f;
                    canvas.drawCircle(cx, cy, s * 0.36f, paint);
                    canvas.drawCircle(cx, cy, s * 0.10f, fillPaint);
                    break;
                }
                case X_SOCIAL: {
                    // Crisp X social glyph matching the official X brand proportions
                    path.reset();
                    path.moveTo(ox + s * 0.14f, oy + s * 0.14f);
                    path.lineTo(ox + s * 0.36f, oy + s * 0.14f);
                    path.lineTo(ox + s * 0.86f, oy + s * 0.86f);
                    path.lineTo(ox + s * 0.64f, oy + s * 0.86f);
                    path.close();
                    canvas.drawPath(path, paint);
                    canvas.drawLine(ox + s * 0.84f, oy + s * 0.14f, ox + s * 0.16f, oy + s * 0.86f, paint);
                    break;
                }
                case HELP: {
                    // Question mark, without a circle so it differs from its neighbours
                    float cx = ox + s * 0.50f;
                    rect.set(cx - s * 0.21f, oy + s * 0.10f, cx + s * 0.21f, oy + s * 0.52f);
                    path.reset();
                    path.arcTo(rect, 180f, 225f, true);
                    path.quadTo(cx, oy + s * 0.54f, cx, oy + s * 0.66f);
                    canvas.drawPath(path, paint);
                    canvas.drawCircle(cx, oy + s * 0.86f, s * 0.07f, fillPaint);
                    break;
                }
                case LANGUAGE: {
                    // Clean globe outline with equator and meridian oval
                    float cx = ox + s * 0.50f;
                    float cy = oy + s * 0.50f;
                    float r = s * 0.38f;
                    canvas.drawCircle(cx, cy, r, paint);
                    canvas.drawLine(cx - r, cy, cx + r, cy, paint);
                    rect.set(cx - r * 0.48f, cy - r, cx + r * 0.48f, cy + r);
                    canvas.drawOval(rect, paint);
                    break;
                }
                case PALETTE: {
                    // Minimal swatch circle with 3 pigment dots
                    float cx = ox + s * 0.50f;
                    float cy = oy + s * 0.50f;
                    float r = s * 0.38f;
                    canvas.drawCircle(cx, cy, r, paint);
                    float dotR = s * 0.068f;
                    canvas.drawCircle(cx - s * 0.14f, cy - s * 0.08f, dotR, fillPaint);
                    canvas.drawCircle(cx + s * 0.14f, cy - s * 0.08f, dotR, fillPaint);
                    canvas.drawCircle(cx, cy + s * 0.16f, dotR, fillPaint);
                    break;
                }
                case STAR_FILLED:
                case STAR_OUTLINE: {
                    float cx = ox + s * 0.50f;
                    float cy = oy + s * 0.52f;
                    float outerR = s * 0.40f;
                    float innerR = s * 0.18f;
                    path.reset();
                    for (int i = 0; i < 10; i++) {
                        double angle = Math.toRadians(-90.0 + i * 36.0);
                        float rad = (i % 2 == 0) ? outerR : innerR;
                        float px = cx + (float) (Math.cos(angle) * rad);
                        float py = cy + (float) (Math.sin(angle) * rad);
                        if (i == 0) {
                            path.moveTo(px, py);
                        } else {
                            path.lineTo(px, py);
                        }
                    }
                    path.close();
                    canvas.drawPath(path, iconType == IconType.STAR_FILLED ? fillPaint : paint);
                    break;
                }
                case ARROW_UP: {
                    float cx = ox + s * 0.50f;
                    canvas.drawLine(cx, oy + s * 0.78f, cx, oy + s * 0.22f, paint);
                    canvas.drawLine(ox + s * 0.26f, oy + s * 0.44f, cx, oy + s * 0.22f, paint);
                    canvas.drawLine(ox + s * 0.74f, oy + s * 0.44f, cx, oy + s * 0.22f, paint);
                    break;
                }
                case ARROW_DOWN: {
                    float cx = ox + s * 0.50f;
                    canvas.drawLine(cx, oy + s * 0.22f, cx, oy + s * 0.78f, paint);
                    canvas.drawLine(ox + s * 0.26f, oy + s * 0.56f, cx, oy + s * 0.78f, paint);
                    canvas.drawLine(ox + s * 0.74f, oy + s * 0.56f, cx, oy + s * 0.78f, paint);
                    break;
                }
                case EDIT: {
                    // Angled pencil glyph
                    path.reset();
                    path.moveTo(ox + s * 0.20f, oy + s * 0.80f);
                    path.lineTo(ox + s * 0.26f, oy + s * 0.58f);
                    path.lineTo(ox + s * 0.66f, oy + s * 0.18f);
                    path.lineTo(ox + s * 0.82f, oy + s * 0.34f);
                    path.lineTo(ox + s * 0.42f, oy + s * 0.74f);
                    path.close();
                    canvas.drawPath(path, paint);
                    break;
                }
                case DELETE: {
                    // Crisp trash can glyph
                    canvas.drawLine(ox + s * 0.20f, oy + s * 0.28f, ox + s * 0.80f, oy + s * 0.28f, paint);
                    canvas.drawLine(ox + s * 0.38f, oy + s * 0.18f, ox + s * 0.62f, oy + s * 0.18f, paint);
                    path.reset();
                    path.moveTo(ox + s * 0.28f, oy + s * 0.28f);
                    path.lineTo(ox + s * 0.32f, oy + s * 0.82f);
                    path.lineTo(ox + s * 0.68f, oy + s * 0.82f);
                    path.lineTo(ox + s * 0.72f, oy + s * 0.28f);
                    canvas.drawPath(path, paint);
                    canvas.drawLine(ox + s * 0.44f, oy + s * 0.44f, ox + s * 0.44f, oy + s * 0.68f, paint);
                    canvas.drawLine(ox + s * 0.56f, oy + s * 0.44f, ox + s * 0.56f, oy + s * 0.68f, paint);
                    break;
                }
                case PLAY: {
                    path.reset();
                    path.moveTo(ox + s * 0.30f, oy + s * 0.20f);
                    path.lineTo(ox + s * 0.80f, oy + s * 0.50f);
                    path.lineTo(ox + s * 0.30f, oy + s * 0.80f);
                    path.close();
                    canvas.drawPath(path, fillPaint);
                    break;
                }
                case LOCAL_VOICE: {
                    // Compact microphone capsule + stand.
                    rect.set(ox + s * 0.36f, oy + s * 0.14f, ox + s * 0.64f, oy + s * 0.58f);
                    canvas.drawRoundRect(rect, s * 0.14f, s * 0.14f, paint);
                    rect.set(ox + s * 0.24f, oy + s * 0.36f, ox + s * 0.76f, oy + s * 0.72f);
                    canvas.drawArc(rect, 0f, 180f, false, paint);
                    canvas.drawLine(ox + s * 0.50f, oy + s * 0.72f, ox + s * 0.50f, oy + s * 0.86f, paint);
                    canvas.drawLine(ox + s * 0.34f, oy + s * 0.86f, ox + s * 0.66f, oy + s * 0.86f, paint);
                    break;
                }
            }
        }
    }
}
