package app.template.extension.zalo.modernui;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.WindowInsetsController;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.navigation.LiquidGlassNav;
import app.template.extension.zalo.navigation.liquidglass.LiquidGlassView;
import app.template.extension.zalo.shared.ZaloEnv;
import app.template.extension.zalo.ui.ZaloUi;

import static app.template.extension.zalo.modernui.HeaderViews.collectTabViews;
import static app.template.extension.zalo.modernui.HeaderViews.firstText;
import static app.template.extension.zalo.modernui.HeaderViews.id;
import static app.template.extension.zalo.modernui.HeaderViews.scrollOffset;
import static app.template.extension.zalo.modernui.HeaderViews.setVisibility;
import static app.template.extension.zalo.modernui.HeaderViews.trimmed;
import static app.template.extension.zalo.modernui.ModernHeader.KIND_MESSAGES;
import static app.template.extension.zalo.modernui.ModernHeader.headerHeight;
import static app.template.extension.zalo.modernui.ModernHeader.showPill;
import static app.template.extension.zalo.modernui.ModernHeader.surfaceColor;

/** Per-screen state of the modern main-screen header: its views, collapse animation and title row. */
final class ModernHeaderScreen implements ViewTreeObserver.OnGlobalLayoutListener,
        ViewTreeObserver.OnScrollChangedListener {
    private static final String TAG = "ModernHeader";
    private static final int PILL_ROW_DP = 52;
    private static final int PILL_HEIGHT_DP = 36;
    private static final int TITLE_SIDE_DP = 16;
    private static final int LOGO_HEIGHT_DP = 20;
    private static final int ANIMATION_MS = 200;
    private static Method currentItemGetter;

    private final ViewGroup frame;
    final ViewGroup bar;
    final View pager;
    private final boolean glass;
    private final boolean dark;
    final int pillRow;
    private final int searchButtonId;
    final int messagesListId;
    final int contactsListId;
    private final int textColor;

    private View background;
    private View divider;
    private FrameLayout searchRow;
    private ImageView logo;
    private TextView title;
    private View searchButton;
    private View stockSearchBar;
    private ViewTreeObserver observer;
    private ValueAnimator animator;
    float shown = -1f;
    private float target = -1f;
    private View lastPage;
    private final int[] location = new int[2];
    /** Page padding and overlay lifting. */
    final HeaderPages pages = new HeaderPages(this);

    ModernHeaderScreen(ViewGroup frame, ViewGroup bar, View pager, boolean glass) {
        this.frame = frame;
        this.bar = bar;
        this.pager = pager;
        this.glass = glass;
        Context themed = bar.getContext();
        dark = ZaloUi.isDarkMode(themed);
        pillRow = LiquidGlassNav.dp(frame, PILL_ROW_DP);
        searchButtonId = id(frame, "action_bar_search_btn");
        messagesListId = id(frame, "recycler_view_msgList");
        contactsListId = id(frame, "recycler_contacts");
        textColor = ZaloUi.attrColor(themed, "TextColor1", dark ? 0xFFE9EAEC : 0xFF081B3A);
    }

    void install() {
        Context context = bar.getContext();
        int index = frame.indexOfChild(bar);
        background = glass ? glassBackground(context) : flatBackground(context);
        FrameLayout.LayoutParams backgroundParams = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, Gravity.TOP);
        searchRow = searchRow(context);
        FrameLayout.LayoutParams rowParams = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, pillRow, Gravity.TOP);
        frame.addView(background, index, backgroundParams);
        frame.addView(searchRow, index + 2, rowParams);
        bar.setBackground(null);
        frame.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View attached) {
                ViewTreeObserver current = frame.getViewTreeObserver();
                if (observer != current && current.isAlive()) {
                    current.addOnGlobalLayoutListener(ModernHeaderScreen.this);
                    current.addOnScrollChangedListener(ModernHeaderScreen.this);
                    observer = current;
                }
                applyStatusBar();
            }

            @Override
            public void onViewDetachedFromWindow(View detached) {
                if (observer != null && observer.isAlive()) {
                    observer.removeOnGlobalLayoutListener(ModernHeaderScreen.this);
                    observer.removeOnScrollChangedListener(ModernHeaderScreen.this);
                }
                observer = null;
            }
        });
    }

    private View flatBackground(Context context) {
        FrameLayout view = new FrameLayout(context);
        view.setBackgroundColor(surfaceColor(context, dark));
        addDivider(view, context);
        return view;
    }

    private View glassBackground(Context context) {
        LiquidGlassView view = new LiquidGlassView(context);
        view.setElevation(0f);
        view.setCornerRadius(0f);
        view.setBackdropSource(pager);
        view.setBackdropBaseColor(LiquidGlassNav.baseColor(frame, context));
        view.setDynamicBackground(true);
        LiquidGlassNav.applyLook(view, context, LiquidGlassNav.GlassConfig.fromPrefs(context), dark);
        // The whole header is not a button.
        view.setPressEffect(false);
        addDivider(view, context);
        return view;
    }

    private void addDivider(FrameLayout parent, Context context) {
        divider = new View(context);
        divider.setBackgroundColor(ZaloUi.divider(context, dark));
        parent.addView(divider, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
            Math.max(1, LiquidGlassNav.dp(frame, 1) / 2), Gravity.BOTTOM));
    }

    private FrameLayout searchRow(Context context) {
        FrameLayout row = new FrameLayout(context);
        LinearLayout pill = new LinearLayout(context);
        pill.setOrientation(LinearLayout.HORIZONTAL);
        pill.setGravity(Gravity.CENTER_VERTICAL);
        int side = LiquidGlassNav.dp(frame, 12);
        pill.setPadding(side, 0, side, 0);
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(dark ? 0x1FFFFFFF : 0xFFF1F3F5);
        shape.setCornerRadius(LiquidGlassNav.dp(frame, PILL_HEIGHT_DP) / 2f);
        pill.setBackground(new RippleDrawable(ColorStateList.valueOf(dark ? 0x33FFFFFF : 0x1F000000), shape, shape));
        int hint = ZaloUi.secondaryText(dark);
        Drawable icon = ZaloUi.zdsIcon(context, "search", dark);
        if (icon != null) {
            icon.setTint(hint);
            ImageView image = new ImageView(context);
            image.setImageDrawable(icon);
            int size = LiquidGlassNav.dp(frame, 20);
            LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(size, size);
            iconParams.rightMargin = LiquidGlassNav.dp(frame, 8);
            pill.addView(image, iconParams);
        }
        TextView text = new TextView(context);
        text.setText(ZaloEnv.isVietnamese(Patch.MODERN_UI, context) ? "Tìm kiếm" : "Search");
        text.setTextColor(hint);
        text.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        text.setSingleLine(true);
        pill.addView(text, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        pill.setOnClickListener(view -> openSearch());
        FrameLayout.LayoutParams pillParams = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
            LiquidGlassNav.dp(frame, PILL_HEIGHT_DP), Gravity.CENTER_VERTICAL);
        pillParams.leftMargin = side;
        pillParams.rightMargin = side;
        row.addView(pill, pillParams);
        return row;
    }

    /** Same click as Zalo's own search button: MainTabView.onClick opens global search. */
    private void openSearch() {
        View button = searchButton != null ? searchButton : bar.findViewById(searchButtonId);
        if (button != null) button.performClick();
    }

    int pagerExtra() {
        return bar.getVisibility() == View.GONE ? 0 : bar.getMeasuredHeight();
    }

    boolean wantsLightStatusBar() {
        return !dark && frame.isAttachedToWindow() && bar.getVisibility() == View.VISIBLE;
    }

    @SuppressWarnings("deprecation")
    private void applyStatusBar() {
        try {
            if (!wantsLightStatusBar()) return;
            Activity activity = ZaloEnv.activityOf(frame.getContext());
            if (activity == null || activity.getWindow() == null) return;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                WindowInsetsController controller = activity.getWindow().getInsetsController();
                int light = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS;
                if (controller != null) controller.setSystemBarsAppearance(light, light);
            } else {
                View decor = activity.getWindow().getDecorView();
                decor.setSystemUiVisibility(decor.getSystemUiVisibility() | View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
            }
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.MODERN_UI, TAG, "status bar update failed", failure);
        }
    }

    @Override
    public void onGlobalLayout() {
        try {
            if (searchButton == null) buildTitleRow();
            syncFrame();
            pages.walkPages();
            update(shown < 0f);
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.MODERN_UI, TAG, "layout sync failed", failure);
        }
    }

    @Override
    public void onScrollChanged() {
        try {
            update(false);
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.MODERN_UI, TAG, "scroll update failed", failure);
        }
    }

    /**
     * Title row: [wordmark or tab name][search button] instead of [search button][rotating search bar],
     * once Zalo has built it. The stock bar stays in the tree, hidden, so MainTabView keeps its references.
     */
    private void buildTitleRow() {
        View button = searchButtonId == 0 ? null : bar.findViewById(searchButtonId);
        if (button == null || !(button.getParent() instanceof LinearLayout)) return;
        LinearLayout row = (LinearLayout) button.getParent();
        for (int index = 0; index < row.getChildCount(); index++) {
            View child = row.getChildAt(index);
            if (child != button && child.getClass().getName().endsWith("MainTabSearchBar")) stockSearchBar = child;
        }
        Context context = bar.getContext();
        FrameLayout titleBox = new FrameLayout(context);
        int logoId = context.getResources().getIdentifier("logo_zalo", "drawable", context.getPackageName());
        logo = new ImageView(context);
        if (logoId != 0) {
            Drawable wordmark = context.getDrawable(logoId);
            if (wordmark != null) {
                wordmark = wordmark.mutate();
                wordmark.setTint(ZaloUi.accentColor(dark));
                logo.setImageDrawable(trimmed(context, wordmark, LiquidGlassNav.dp(frame, LOGO_HEIGHT_DP)));
            }
        }
        logo.setScaleType(ImageView.ScaleType.FIT_START);
        // Sized from the wordmark's aspect ratio: wrap_content measured it as a square here.
        int logoHeight = LiquidGlassNav.dp(frame, LOGO_HEIGHT_DP);
        Drawable mark = logo.getDrawable();
        int logoWidth = mark != null && mark.getIntrinsicHeight() > 0
            ? Math.round(logoHeight * mark.getIntrinsicWidth() / (float) mark.getIntrinsicHeight()) : logoHeight * 3;
        titleBox.addView(logo, new FrameLayout.LayoutParams(logoWidth, logoHeight,
            Gravity.CENTER_VERTICAL | Gravity.START));
        title = new TextView(context);
        title.setTextColor(textColor);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setSingleLine(true);
        title.setEllipsize(TextUtils.TruncateAt.END);
        title.setVisibility(View.GONE);
        titleBox.addView(title, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER_VERTICAL | Gravity.START));
        LinearLayout.LayoutParams boxParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
        boxParams.leftMargin = LiquidGlassNav.dp(frame, TITLE_SIDE_DP);
        row.removeView(button);
        row.addView(titleBox, 0, boxParams);
        row.addView(button);
        searchButton = button;
        lastPage = null;
    }

    /** Re-applied every layout pass: Zalo may reset the bar's background, the stock search bar or icon colours. */
    private void syncFrame() {
        boolean visible = bar.getVisibility() == View.VISIBLE;
        int barHeight = bar.getHeight();
        setVisibility(background, visible ? View.VISIBLE : View.GONE);
        if (!visible) setVisibility(searchRow, View.GONE);
        if (bar.getBackground() != null) bar.setBackground(null);
        if (stockSearchBar != null) setVisibility(stockSearchBar, View.GONE);
        ViewGroup.MarginLayoutParams rowParams = (ViewGroup.MarginLayoutParams) searchRow.getLayoutParams();
        if (rowParams.topMargin != barHeight) {
            rowParams.topMargin = barHeight;
            searchRow.setLayoutParams(rowParams);
        }
        float translation = visible ? -pager.getTop() : 0f;
        if (pager.getTranslationY() != translation) pager.setTranslationY(translation);
        tintIcons(bar);
        if (shown >= 0f) applyShown(shown);
    }

    private void tintIcons(View view) {
        if (view == logo) return;
        if (view instanceof ImageView) {
            ImageView image = (ImageView) view;
            ColorStateList tint = image.getImageTintList();
            if (tint == null || tint.getDefaultColor() != textColor) image.setImageTintList(ColorStateList.valueOf(textColor));
            return;
        }
        if (!(view instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) view;
        for (int index = 0; index < group.getChildCount(); index++) tintIcons(group.getChildAt(index));
    }

    // ==================== collapse ====================

    private void update(boolean immediate) {
        View page = pages.currentPage();
        if (page == null) return;
        int kind = pages.kindOf(page);
        if (page != lastPage) {
            lastPage = page;
            updateTitle(kind);
        }
        View padTarget = pages.padTargets.get(page);
        // Folded only once the list has scrolled past the pill, so no gap opens where it was.
        boolean atTop = padTarget == null || padTarget == page || scrollOffset(padTarget) < pillRow;
        boolean visible = bar.getVisibility() == View.VISIBLE;
        float wanted = visible && showPill(kind, atTop) ? 1f : 0f;
        animateTo(wanted, immediate || shown < 0f);
    }

    private void updateTitle(int kind) {
        if (logo == null || title == null) return;
        boolean wordmark = kind == KIND_MESSAGES && logo.getDrawable() != null;
        String label = wordmark ? null : tabLabel();
        if (!wordmark && label == null && logo.getDrawable() != null) wordmark = true;
        logo.setVisibility(wordmark ? View.VISIBLE : View.GONE);
        title.setVisibility(wordmark ? View.GONE : View.VISIBLE);
        if (!wordmark) title.setText(label);
    }

    private void animateTo(float wanted, boolean immediate) {
        if (wanted == target && (animator != null || shown == wanted)) return;
        target = wanted;
        if (animator != null) animator.cancel();
        animator = null;
        if (immediate || shown < 0f) {
            applyShown(wanted);
            return;
        }
        ValueAnimator next = ValueAnimator.ofFloat(shown, wanted);
        next.setDuration(ANIMATION_MS);
        next.addUpdateListener(animation -> applyShown((Float) animation.getAnimatedValue()));
        animator = next;
        next.start();
    }

    private void applyShown(float value) {
        if (animator != null && value == target) animator = null;
        shown = value;
        int barHeight = bar.getHeight();
        ViewGroup.LayoutParams params = background.getLayoutParams();
        int height = headerHeight(barHeight, pillRow, value);
        if (params.height != height) {
            params.height = height;
            background.setLayoutParams(params);
        }
        boolean visible = bar.getVisibility() == View.VISIBLE;
        searchRow.setAlpha(value);
        searchRow.setTranslationY(-(1f - value) * pillRow / 2f);
        setVisibility(searchRow, visible && value > 0f ? View.VISIBLE : View.INVISIBLE);
        if (divider != null) divider.setAlpha(1f - value);
        pages.liftOverlays();
        if (searchButton != null) {
            searchButton.setAlpha(1f - value);
            setVisibility(searchButton, value < 1f ? View.VISIBLE : View.INVISIBLE);
        }
    }

    /** Name of the selected tab from the tab bar's labels, or null. */
    private String tabLabel() {
        View tabs = frame.findViewById(id(frame, "sliding_tabs"));
        int item = currentItem();
        if (tabs == null || item < 0) return null;
        List<View> tabViews = new ArrayList<>();
        collectTabViews(tabs, tabViews, 0);
        if (item >= tabViews.size()) return null;
        tabViews.sort((left, right) -> {
            left.getLocationOnScreen(location);
            int leftX = location[0];
            right.getLocationOnScreen(location);
            return Integer.compare(leftX, location[0]);
        });
        return firstText(tabViews.get(item), id(frame, "numnotification"), 0);
    }

    private int currentItem() {
        try {
            if (currentItemGetter == null) currentItemGetter = pager.getClass().getMethod("getCurrentItem");
            return (Integer) currentItemGetter.invoke(pager);
        } catch (ReflectiveOperationException | RuntimeException failure) {
            NezumiLog.swallowedOnce(Patch.MODERN_UI, TAG, "pager position unavailable", failure);
            return -1;
        }
    }
}
