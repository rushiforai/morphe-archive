package app.template.extension.zalo.navigation;

import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.EditText;
import android.widget.RelativeLayout;

import app.template.extension.zalo.settings.NezumiPrefs;
import app.template.extension.zalo.ui.ZaloUi;

public final class SearchScreenGlass {
    private SearchScreenGlass() {}

    public static void attach(View root) {
        if (root == null || !NezumiPrefs.glassEnabled(root.getContext(), NezumiPrefs.LIQUID_GLASS_MESSAGES)) return;
        View header = ChatScreenGlass.find(root, "zds_action_bar");
        View legacy = ChatScreenGlass.find(root, "search_content");
        boolean v3 = legacy == null;
        View results = v3 ? ChatScreenGlass.find(root, "contentPager") : legacy;
        if (header == null || results == null || !(header.getParent() instanceof RelativeLayout)) return;
        RelativeLayout host = (RelativeLayout) header.getParent();
        View tabs = ChatScreenGlass.find(results, "tab_section");
        View pages = ChatScreenGlass.find(results, "search_view_pager");
        if (tabs instanceof android.widget.FrameLayout && pages != null) installTabs((android.widget.FrameLayout) tabs, pages);
        if (v3) installV3Tabs(root, results);
        View tabLabels = v3 ? ChatScreenGlass.find(root, "tabContainer") : tabs;
        if (host.findViewWithTag("zen_search_page_glass") != null) return;
        ChatScreenGlass.GlassStrip glass = new ChatScreenGlass.GlassStrip(host, results, "zen_search_page_glass");
        ViewTreeObserver.OnPreDrawListener sync = new ViewTreeObserver.OnPreDrawListener() {
            private View input;
            private View back;
            private View qr;
            private EditText editor;
            private Boolean dark;

            @Override public boolean onPreDraw() {
                if (input == null || !input.isAttachedToWindow()) {
                    View searchEdit = v3 ? ChatScreenGlass.find(header, "searchEditTxt") : null;
                    input = v3 ? searchEdit != null && searchEdit.getParent() instanceof View
                        ? (View) searchEdit.getParent() : null : findInput(header);
                    if (input != null) {
                        back = headerItem(header, "getLeadingButton");
                        qr = headerItem(header, "getTrailingButton");
                        View edit = v3 ? searchEdit : headerItem(input, "getSearchEditText");
                        editor = edit instanceof EditText ? (EditText) edit : null;
                        dark = null;
                    }
                }
                if (input == null || !input.isShown() || input.getWidth() == 0 || input.getHeight() == 0) {
                    glass.hide();
                    return true;
                }
                ChatScreenGlass.clearBackground(header);
                ChatScreenGlass.clearBackground(input);
                if (editor != null) ChatScreenGlass.clearBackground(editor);
                boolean darkMode = ZaloUi.isDarkMode(root.getContext());
                if (dark == null || dark != darkMode) {
                    int color = darkMode ? 0xFFF2F5FA : android.graphics.Color.BLACK;
                    if (editor != null) {
                        editor.setTextColor(color);
                        editor.setHintTextColor(darkMode ? 0xFFB4BECC : color);
                    }
                    tintButton(back, color);
                    tintButton(qr, color);
                    dark = darkMode;
                }
                if (!darkMode) {
                    LiquidGlassNav.ensureDarkSearchIcons(header);
                    tintTabLabels(tabLabels);
                }
                if (root.hasWindowFocus()) LiquidGlassNav.applySearchStatusBar(header);
                glass.search(back, input, qr);
                return true;
            }
        };
        root.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View view) {
                view.getViewTreeObserver().addOnPreDrawListener(sync);
            }

            @Override public void onViewDetachedFromWindow(View view) {
                ViewTreeObserver observer = view.getViewTreeObserver();
                if (observer.isAlive()) observer.removeOnPreDrawListener(sync);
            }
        });
        if (root.isAttachedToWindow()) root.getViewTreeObserver().addOnPreDrawListener(sync);
    }

    static void tintButton(View button, int color) {
        if (!(button instanceof android.widget.TextView)) return;
        android.content.res.ColorStateList tint = android.content.res.ColorStateList.valueOf(color);
        ((android.widget.TextView) button).setCompoundDrawableTintList(tint);
        try {
            button.getClass().getMethod("setForceTintSupportiveIcon", boolean.class).invoke(button, true);
            button.getClass().getMethod("setSupportiveIconTintColor", android.content.res.ColorStateList.class)
                .invoke(button, tint);
        } catch (ReflectiveOperationException | RuntimeException ignored) { }
    }

    private static void tintTabLabels(View node) {
        if (node instanceof android.widget.TextView) {
            android.widget.TextView text = (android.widget.TextView) node;
            if (text.getCurrentTextColor() != android.graphics.Color.BLACK) {
                text.setTextColor(android.graphics.Color.BLACK);
            }
        } else if (node instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) node;
            for (int index = 0; index < group.getChildCount(); index++) tintTabLabels(group.getChildAt(index));
        }
    }

    private static void installV3Tabs(View root, View pages) {
        View tabs = ChatScreenGlass.find(root, "tabBar");
        if (!(tabs instanceof android.widget.HorizontalScrollView)) return;
        View row = ChatScreenGlass.find(tabs, "tabContainer");
        if (row == null) row = ChatScreenGlass.find(tabs, "tabList");
        if (row == null) {
            View indicator = ChatScreenGlass.find(tabs, "indicator");
            if (indicator != null && indicator.getParent() instanceof android.widget.FrameLayout) {
                android.widget.FrameLayout frame = (android.widget.FrameLayout) indicator.getParent();
                for (int index = 0; index < frame.getChildCount(); index++) {
                    if (frame.getChildAt(index) instanceof android.widget.LinearLayout) {
                        row = frame.getChildAt(index);
                        break;
                    }
                }
            }
        }
        if (!(row instanceof ViewGroup) || !(row.getParent() instanceof android.widget.FrameLayout)) return;
        android.widget.FrameLayout frame = (android.widget.FrameLayout) row.getParent();
        if (frame.findViewWithTag("zen_search_tabs_glass") != null) return;
        View indicator = ChatScreenGlass.find(tabs, "indicator");
        if (indicator != null) indicator.setAlpha(0f);
        View divider = ChatScreenGlass.find(root, "divider");
        if (divider != null) divider.setAlpha(0f);
        ChatScreenGlass.clearBackground(tabs);
        ChatScreenGlass.clearBackground(row);
        tabs.setOverScrollMode(View.OVER_SCROLL_NEVER);
        setTabHeight(tabs);
        setTabHeight(frame);
        SearchTabPieces lens = new SearchTabPieces((ViewGroup) row, pages);
        int margin = Math.round(6 * tabs.getResources().getDisplayMetrics().density);
        android.widget.FrameLayout.LayoutParams placement = new android.widget.FrameLayout.LayoutParams(-1, -1);
        placement.setMargins(margin, 0, margin, 0);
        frame.addView(lens, 0, placement);
    }

    private static final class SearchTabPieces extends android.widget.FrameLayout
            implements ViewTreeObserver.OnPreDrawListener {
        private final ViewGroup row;
        private final app.template.extension.zalo.navigation.liquidglass.LiquidGlassView[] pieces =
            new app.template.extension.zalo.navigation.liquidglass.LiquidGlassView[2];
        private final android.graphics.drawable.GradientDrawable[] rims = new android.graphics.drawable.GradientDrawable[2];
        private final int[] origin = new int[2];
        private final int[] location = new int[2];
        private final int[] colors = {Integer.MIN_VALUE, Integer.MIN_VALUE};

        SearchTabPieces(ViewGroup row, View pages) {
            super(row.getContext());
            this.row = row;
            setTag("zen_search_tabs_glass");
            setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
            for (int index = 0; index < pieces.length; index++) {
                app.template.extension.zalo.navigation.liquidglass.LiquidGlassView glass =
                    new app.template.extension.zalo.navigation.liquidglass.LiquidGlassView(getContext());
                glass.setBackdropSource(pages);
                glass.setSampleNearestSourceEdge(true);
                glass.setCornerRadius(999f);
                glass.setDynamicBackground(true);
                pieces[index] = glass;
                rims[index] = new android.graphics.drawable.GradientDrawable();
                glass.setForeground(rims[index]);
                addView(glass, new LayoutParams(0, 0));
                LiquidGlassNav.registerHeader(glass);
            }
        }

        @Override protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            getViewTreeObserver().addOnPreDrawListener(this);
        }

        @Override protected void onDetachedFromWindow() {
            getViewTreeObserver().removeOnPreDrawListener(this);
            super.onDetachedFromWindow();
        }

        @Override protected void onLayout(boolean changed, int left, int top, int right, int bottom) { }

        @Override public boolean onPreDraw() {
            if (getWidth() <= 0 || getHeight() <= 0) return true;
            getLocationInWindow(origin);
            boolean dark = ZaloUi.isDarkMode(getContext());
            int gap = Math.round(3 * getResources().getDisplayMetrics().density);
            int top = Math.round(2 * getResources().getDisplayMetrics().density);
            int height = getHeight() - 2 * top;
            for (int index = 0; index < pieces.length; index++) {
                View label = row.getChildAt(index);
                View piece = pieces[index];
                if (label == null || !label.isShown() || label.getWidth() <= 2 * gap || height <= 0) {
                    if (piece.getVisibility() != INVISIBLE) piece.setVisibility(INVISIBLE);
                    continue;
                }
                label.getLocationInWindow(location);
                int left = Math.max(0, location[0] - origin[0] + gap);
                int right = Math.min(getWidth(), location[0] - origin[0] + label.getWidth() - gap);
                if (right <= left) {
                    if (piece.getVisibility() != INVISIBLE) piece.setVisibility(INVISIBLE);
                    continue;
                }
                if (piece.getVisibility() != VISIBLE) piece.setVisibility(VISIBLE);
                int fill = label.isSelected() ? (dark ? 0xB00755BE : 0x440068FF) : 0;
                if (colors[index] != fill || piece.getHeight() != height) {
                    colors[index] = fill;
                    rims[index].setColor(fill);
                    rims[index].setCornerRadius(height / 2f);
                    rims[index].setStroke(1, dark ? 0x66FFFFFF : 0x59000000);
                }
                if (piece.getLeft() != left || piece.getRight() != right || piece.getHeight() != height
                        || piece.getMeasuredWidth() != right - left || piece.getMeasuredHeight() != height) {
                    piece.measure(MeasureSpec.makeMeasureSpec(right - left, MeasureSpec.EXACTLY),
                        MeasureSpec.makeMeasureSpec(height, MeasureSpec.EXACTLY));
                    piece.layout(left, top, right, top + height);
                }
            }
            return true;
        }
    }

    private static void installTabs(android.widget.FrameLayout tabs, View pages) {
        if (tabs.findViewWithTag("zen_search_tabs_glass") != null) return;
        try {
            Object labels = tabs.getClass().getField("c").get(tabs);
            Object indicator = tabs.getClass().getField("k").get(tabs);
            if (!(labels instanceof android.widget.TextView[]) || !(indicator instanceof View)) return;
            ((View) indicator).setAlpha(0f);
            View row = (View) tabs.getClass().getField("e").get(tabs);
            ChatScreenGlass.clearBackground(tabs);
            ChatScreenGlass.clearBackground(row);
            View scroll = (View) tabs.getClass().getField("d").get(tabs);
            ChatScreenGlass.clearBackground(scroll);
            scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
            setTabHeight(tabs);
            SearchTabLens lens = new SearchTabLens(tabs, pages, (android.widget.TextView[]) labels, null);
            int margin = Math.round(6 * tabs.getResources().getDisplayMetrics().density);
            android.widget.FrameLayout.LayoutParams placement = new android.widget.FrameLayout.LayoutParams(-1, -1);
            placement.setMargins(margin, 0, margin, 0);
            tabs.addView(lens, 0, placement);
            LiquidGlassNav.registerHeader(lens);
        } catch (ReflectiveOperationException | RuntimeException ignored) { }
    }

    private static void setTabHeight(View view) {
        ViewGroup.LayoutParams params = view.getLayoutParams();
        int height = Math.round(36 * view.getResources().getDisplayMetrics().density);
        if (params == null || params.height == height) return;
        params.height = height;
        view.setLayoutParams(params);
    }

    private static final class SearchTabLens extends app.template.extension.zalo.navigation.liquidglass.LiquidGlassView {
        private final android.widget.TextView[] labels;
        private final ViewGroup row;
        private final android.graphics.Paint paint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        private final int[] origin = new int[2];
        private final int[] position = new int[2];
        private float left, right;
        private long frameTime;

        SearchTabLens(View tabs, View pages, android.widget.TextView[] labels, ViewGroup row) {
            super(tabs.getContext());
            this.labels = labels;
            this.row = row;
            setTag("zen_search_tabs_glass");
            setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            setBackdropSource(pages);
            setSampleBelowSource(true);
            setDynamicBackground(true);
            setCornerRadius(999f);
        }

        @Override protected void onDraw(android.graphics.Canvas canvas) {
            super.onDraw(canvas);
            getLocationInWindow(origin);
            float density = getResources().getDisplayMetrics().density;
            float inset = 3f * density;
            float radius = Math.max(0, getHeight() / 2f - inset);
            boolean dark = ZaloUi.isDarkMode(getContext());
            for (int index = 0; index < (row == null ? labels.length : row.getChildCount()); index++) {
                View label = row == null ? labels[index] : row.getChildAt(index);
                if (label == null || !label.isShown() || label.getWidth() <= 2 * inset) continue;
                label.getLocationInWindow(position);
                float start = position[0] - origin[0] + inset;
                float end = start + label.getWidth() - 2 * inset;
                paint.setStyle(android.graphics.Paint.Style.FILL);
                paint.setColor(dark ? 0x255C708D : 0x235582B3);
                canvas.drawRoundRect(start, inset, end, getHeight() - inset, radius, radius, paint);
                paint.setStyle(android.graphics.Paint.Style.STROKE);
                paint.setStrokeWidth(Math.max(1f, density * .65f));
                paint.setColor(dark ? 0x557D90AD : 0x554D76A3);
                canvas.drawRoundRect(start, inset, end, getHeight() - inset, radius, radius, paint);
            }
            paint.setStyle(android.graphics.Paint.Style.FILL);
            for (int index = 0; index < (row == null ? labels.length : row.getChildCount()); index++) {
                View label = row == null ? labels[index] : row.getChildAt(index);
                if (label == null || !label.isShown() || !label.isSelected()) continue;
                label.getLocationInWindow(position);
                float targetLeft = position[0] - origin[0] + inset;
                float targetRight = targetLeft + label.getWidth() - 2 * inset;
                long now = android.os.SystemClock.uptimeMillis();
                if (frameTime == 0L || !android.animation.ValueAnimator.areAnimatorsEnabled()) {
                    left = targetLeft;
                    right = targetRight;
                } else {
                    float dt = Math.max(1f, Math.min(48f, now - frameTime));
                    float blend = 1f - (float) Math.exp(-dt / GlassTabIndicator.SETTLE_TAU_MS);
                    left += (targetLeft - left) * blend;
                    right += (targetRight - right) * blend;
                }
                frameTime = now;
                paint.setColor(dark ? 0xB00755BE : 0x550068FF);
                canvas.drawRoundRect(left, inset, right, getHeight() - inset, radius, radius, paint);
                if (Math.abs(left - targetLeft) > .5f || Math.abs(right - targetRight) > .5f) postInvalidateOnAnimation();
                return;
            }
        }
    }

    private static View findInput(View view) {
        if (view.getClass().getName().equals("com.zing.zalo.ui.searchglobal.widget.SearchGlobalTextInputLayout")) return view;
        if (!(view instanceof ViewGroup)) return null;
        ViewGroup group = (ViewGroup) view;
        for (int index = 0; index < group.getChildCount(); index++) {
            View found = findInput(group.getChildAt(index));
            if (found != null) return found;
        }
        return null;
    }

    private static View headerItem(View owner, String getter) {
        try {
            Object item = owner.getClass().getMethod(getter).invoke(owner);
            return item instanceof View ? (View) item : null;
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return null;
        }
    }
}
