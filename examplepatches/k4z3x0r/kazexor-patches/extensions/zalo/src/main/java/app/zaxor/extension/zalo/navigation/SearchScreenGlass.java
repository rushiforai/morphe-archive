/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.navigation;

import android.animation.ValueAnimator;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import java.lang.reflect.Method;

import app.zaxor.extension.zalo.navigation.liquidglass.LiquidGlassView;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Focused Global Search ({@code SearchGlobalView} & {@code GlobalSearchViewV3}) Liquid Glass:
 * floats a 3-piece {@link ChatScreenGlass.GlassStrip} (Back circle + Search input pill + QR circle)
 * and renders refractive pill tabs over the live search results list.
 */
public final class SearchScreenGlass {
    private static final String TAG_SEARCH_TABS_GLASS = "zaxor_search_tabs_glass";
    private static final String SEARCH_INPUT_LAYOUT =
        "com.zing.zalo.ui.searchglobal.widget.SearchGlobalTextInputLayout";

    private SearchScreenGlass() { }

    /**
     * Attaches the 3-piece live refractive glass header & tab strip to a focused Global Search
     * root view. Returns {@code true} if live strips were attached, {@code false} to allow callers
     * to fall back to a static specular surface.
     */
    public static boolean attach(View root) {
        if (root == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return false;
        if (!ChatScreenGlass.isChatScreenGlassEnabled(root.getContext())) return false;

        View header = ChatScreenGlass.find(root, "zds_action_bar");
        View content = ChatScreenGlass.find(root, "search_content");
        boolean v3 = content == null;
        if (v3) {
            content = ChatScreenGlass.find(root, "contentPager");
        }
        if (header == null || content == null) return false;

        ViewParent parent = header.getParent();
        if (!(parent instanceof RelativeLayout) && !(parent instanceof FrameLayout)) {
            return false;
        }
        ViewGroup host = (ViewGroup) parent;
        if (host == content) return false;

        View tabSection = ChatScreenGlass.find(content, "tab_section");
        View searchPager = ChatScreenGlass.find(content, "search_view_pager");
        if (tabSection instanceof FrameLayout && searchPager != null) {
            installTabs((FrameLayout) tabSection, searchPager);
        }
        if (v3) {
            installV3Tabs(root, content);
        }
        final View tabLabels = v3 ? ChatScreenGlass.find(root, "tabContainer") : tabSection;

        if (host.findViewWithTag(ChatScreenGlass.TAG_SEARCH_PAGE_GLASS) != null) {
            return true;
        }

        final ChatScreenGlass.GlassStrip strip = new ChatScreenGlass.GlassStrip(
            host, content, ChatScreenGlass.TAG_SEARCH_PAGE_GLASS);
        final boolean isV3 = v3;
        final View headerRef = header;

        final ViewTreeObserver.OnPreDrawListener preDraw = new ViewTreeObserver.OnPreDrawListener() {
            private View input;
            private View back;
            private View qr;
            private EditText editor;
            private Boolean dark;

            @Override
            public boolean onPreDraw() {
                if (!ChatScreenGlass.isChatScreenGlassEnabled(root.getContext())) {
                    strip.hide();
                    return true;
                }
                if (input == null || !input.isAttachedToWindow()) {
                    View editView = isV3 ? ChatScreenGlass.find(headerRef, "searchEditTxt") : null;
                    if (isV3) {
                        input = editView != null && editView.getParent() instanceof View
                            ? (View) editView.getParent() : null;
                    } else {
                        input = findInput(headerRef);
                    }
                    if (input != null) {
                        back = headerItem(headerRef, "getLeadingButton");
                        qr = headerItem(headerRef, "getTrailingButton");
                        View rawEditor = isV3 ? editView : headerItem(input, "getSearchEditText");
                        editor = rawEditor instanceof EditText ? (EditText) rawEditor : null;
                        dark = null;
                    }
                }
                if (input == null || !input.isShown() || input.getWidth() == 0 || input.getHeight() == 0) {
                    strip.hide();
                    return true;
                }

                ChatScreenGlass.clearBackground(headerRef);
                ChatScreenGlass.clearBackground(input);
                if (editor != null) ChatScreenGlass.clearBackground(editor);

                boolean isDark = ZaloUi.isDarkMode(root.getContext(), root);
                int accent = LiquidGlassNav.resolveAccentColor(isDark);
                if (dark == null || dark.booleanValue() != isDark) {
                    int fg = isDark ? 0xFFF2F5FA : LiquidGlassNav.LIGHT_HEADER_INK;
                    int iconFg = isDark ? 0xFFEAF2FF : accent;
                    if (editor != null) {
                        editor.setTextColor(fg);
                        editor.setHintTextColor(isDark ? 0xFFB8CCE6 : LiquidGlassNav.LIGHT_HEADER_HINT);
                    }
                    tintButton(back, iconFg);
                    tintButton(qr, iconFg);
                    dark = isDark;
                }
                if (!isDark) {
                    LiquidGlassNav.ensureAccentSearchIcons(headerRef, false);
                    if (editor != null && editor.getCurrentTextColor() != LiquidGlassNav.LIGHT_HEADER_INK) {
                        editor.setTextColor(LiquidGlassNav.LIGHT_HEADER_INK);
                    }
                    if (editor != null && editor.getCurrentHintTextColor() != LiquidGlassNav.LIGHT_HEADER_HINT) {
                        editor.setHintTextColor(LiquidGlassNav.LIGHT_HEADER_HINT);
                    }
                    tintTabLabels(tabLabels);
                }
                if (root.hasWindowFocus()) {
                    LiquidGlassNav.applySearchStatusBar(headerRef);
                }
                strip.search(back, input, qr);
                return true;
            }
        };

        root.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View v) {
                ViewTreeObserver vto = v.getViewTreeObserver();
                if (vto != null && vto.isAlive()) {
                    vto.removeOnPreDrawListener(preDraw);
                    vto.addOnPreDrawListener(preDraw);
                }
            }

            @Override public void onViewDetachedFromWindow(View v) {
                ViewTreeObserver vto = v.getViewTreeObserver();
                if (vto != null && vto.isAlive()) {
                    vto.removeOnPreDrawListener(preDraw);
                }
            }
        });
        if (root.isAttachedToWindow()) {
            ViewTreeObserver vto = root.getViewTreeObserver();
            if (vto != null && vto.isAlive()) {
                vto.addOnPreDrawListener(preDraw);
            }
        }
        return true;
    }

    static void tintButton(View button, int color) {
        if (!(button instanceof TextView)) return;
        ColorStateList list = ColorStateList.valueOf(color);
        ((TextView) button).setCompoundDrawableTintList(list);
        try {
            Method force = button.getClass().getMethod("setForceTintSupportiveIcon", boolean.class);
            force.invoke(button, Boolean.TRUE);
            Method tint = button.getClass().getMethod("setSupportiveIconTintColor", ColorStateList.class);
            tint.invoke(button, list);
        } catch (ReflectiveOperationException | RuntimeException ignored) { }
    }

    private static void tintTabLabels(View view) {
        if (view == null) return;
        if (view instanceof TextView) {
            TextView tv = (TextView) view;
            // Only darken unreadable pale/white tab text in Light Mode; preserve Zalo's active blue accent.
            int cur = tv.getCurrentTextColor();
            int lum = (((cur >> 16) & 0xFF) * 299 + ((cur >> 8) & 0xFF) * 587 + (cur & 0xFF) * 114) / 1000;
            if (lum > 180) {
                tv.setTextColor(LiquidGlassNav.LIGHT_HEADER_INK);
            }
        } else if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            for (int i = 0; i < vg.getChildCount(); i++) {
                tintTabLabels(vg.getChildAt(i));
            }
        }
    }

    private static void installV3Tabs(View root, View backdrop) {
        View tabBar = ChatScreenGlass.find(root, "tabBar");
        if (!(tabBar instanceof HorizontalScrollView)) return;

        View row = ChatScreenGlass.find(tabBar, "tabContainer");
        if (row == null) row = ChatScreenGlass.find(tabBar, "tabList");
        if (row == null) {
            View ind = ChatScreenGlass.find(tabBar, "indicator");
            if (ind != null && ind.getParent() instanceof FrameLayout) {
                FrameLayout holder = (FrameLayout) ind.getParent();
                for (int i = 0; i < holder.getChildCount(); i++) {
                    if (holder.getChildAt(i) instanceof LinearLayout) {
                        row = holder.getChildAt(i);
                        break;
                    }
                }
            }
        }
        if (!(row instanceof ViewGroup) || !(row.getParent() instanceof FrameLayout)) return;
        FrameLayout container = (FrameLayout) row.getParent();
        if (container.findViewWithTag(TAG_SEARCH_TABS_GLASS) != null) return;

        View indicator = ChatScreenGlass.find(tabBar, "indicator");
        if (indicator != null) indicator.setAlpha(0f);
        View divider = ChatScreenGlass.find(root, "divider");
        if (divider != null) divider.setAlpha(0f);

        ChatScreenGlass.clearBackground(tabBar);
        ChatScreenGlass.clearBackground(row);
        tabBar.setOverScrollMode(View.OVER_SCROLL_NEVER);
        setTabHeight(tabBar);
        setTabHeight(container);

        SearchTabPieces pieces = new SearchTabPieces((ViewGroup) row, backdrop);
        int marginH = Math.round(6f * tabBar.getResources().getDisplayMetrics().density);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        lp.setMargins(marginH, 0, marginH, 0);
        container.addView(pieces, 0, lp);
    }

    private static void installTabs(FrameLayout tabSection, View pager) {
        if (tabSection.findViewWithTag(TAG_SEARCH_TABS_GLASS) != null) return;
        try {
            Object rawLabels = tabSection.getClass().getField("c").get(tabSection);
            Object rawIndicator = tabSection.getClass().getField("k").get(tabSection);
            if (!(rawLabels instanceof TextView[]) || !(rawIndicator instanceof View)) return;

            ((View) rawIndicator).setAlpha(0f);
            Object bg = tabSection.getClass().getField("e").get(tabSection);
            ChatScreenGlass.clearBackground(tabSection);
            if (bg instanceof View) ChatScreenGlass.clearBackground((View) bg);
            Object scroll = tabSection.getClass().getField("d").get(tabSection);
            if (scroll instanceof View) {
                ChatScreenGlass.clearBackground((View) scroll);
                ((View) scroll).setOverScrollMode(View.OVER_SCROLL_NEVER);
            }
            setTabHeight(tabSection);

            SearchTabLens lens = new SearchTabLens(tabSection, pager, (TextView[]) rawLabels, null);
            int marginH = Math.round(6f * tabSection.getResources().getDisplayMetrics().density);
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            lp.setMargins(marginH, 0, marginH, 0);
            tabSection.addView(lens, 0, lp);
            LiquidGlassNav.registerHeader(lens);
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            // Obfuscated classic tab fields changed on a newer Zalo build — degrade silently.
        }
    }

    private static void setTabHeight(View view) {
        ViewGroup.LayoutParams lp = view.getLayoutParams();
        int height = Math.round(36f * view.getResources().getDisplayMetrics().density);
        if (lp != null && lp.height != height) {
            lp.height = height;
            view.setLayoutParams(lp);
        }
    }

    private static View findInput(View node) {
        if (node == null) return null;
        if (SEARCH_INPUT_LAYOUT.equals(node.getClass().getName())) return node;
        if (!(node instanceof ViewGroup)) return null;
        ViewGroup vg = (ViewGroup) node;
        for (int i = 0; i < vg.getChildCount(); i++) {
            View hit = findInput(vg.getChildAt(i));
            if (hit != null) return hit;
        }
        return null;
    }

    private static View headerItem(View view, String methodName) {
        return ChatScreenGlass.headerButton(view, methodName);
    }

    // ==================== V3 floating glass tab pills ====================

    private static final class SearchTabPieces extends FrameLayout implements ViewTreeObserver.OnPreDrawListener {
        private final ViewGroup row;
        private final LiquidGlassView[] pieces = new LiquidGlassView[2];
        private final GradientDrawable[] rims = new GradientDrawable[2];
        private final int[] origin = new int[2];
        private final int[] location = new int[2];
        private final int[] colors = new int[] { Integer.MIN_VALUE, Integer.MIN_VALUE };

        SearchTabPieces(ViewGroup row, View backdrop) {
            super(row.getContext());
            this.row = row;
            setTag(TAG_SEARCH_TABS_GLASS);
            setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
            for (int i = 0; i < pieces.length; i++) {
                LiquidGlassView piece = new LiquidGlassView(getContext());
                piece.setBackdropSource(backdrop);
                piece.setSampleBelowSource(false);
                piece.setSampleNearestSourceEdge(false);
                piece.setCornerRadius(999f);
                piece.setDynamicBackground(true);
                pieces[i] = piece;
                rims[i] = new GradientDrawable();
                piece.setForeground(rims[i]);
                addView(piece, new FrameLayout.LayoutParams(0, 0));
                LiquidGlassNav.registerHeader(piece);
            }
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            ViewTreeObserver vto = getViewTreeObserver();
            if (vto != null && vto.isAlive()) vto.addOnPreDrawListener(this);
        }

        @Override
        protected void onDetachedFromWindow() {
            ViewTreeObserver vto = getViewTreeObserver();
            if (vto != null && vto.isAlive()) vto.removeOnPreDrawListener(this);
            super.onDetachedFromWindow();
        }

        @Override
        protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
            // Positioned on pre-draw to stay aligned with scrollable tab items.
        }

        @Override
        public boolean onPreDraw() {
            if (getWidth() <= 0 || getHeight() <= 0) return true;
            getLocationInWindow(origin);
            boolean dark = ZaloUi.isDarkMode(getContext(), this);
            float density = getResources().getDisplayMetrics().density;
            int padH = Math.round(3f * density);
            int padV = Math.round(2f * density);
            int h = getHeight() - padV * 2;

            for (int i = 0; i < pieces.length; i++) {
                View tab = row.getChildAt(i);
                LiquidGlassView piece = pieces[i];
                if (tab == null || !tab.isShown() || tab.getWidth() <= padH * 2 || h <= 0) {
                    if (piece.getVisibility() != View.INVISIBLE) piece.setVisibility(View.INVISIBLE);
                    continue;
                }
                tab.getLocationInWindow(location);
                int left = Math.max(0, (location[0] - origin[0]) + padH);
                int right = Math.min(getWidth(), (location[0] - origin[0]) + tab.getWidth() - padH);
                if (right <= left) {
                    if (piece.getVisibility() != View.INVISIBLE) piece.setVisibility(View.INVISIBLE);
                    continue;
                }
                if (piece.getVisibility() != View.VISIBLE) piece.setVisibility(View.VISIBLE);

                int accent = LiquidGlassNav.resolveAccentColor(dark);
                int tint = tab.isSelected()
                    ? LiquidGlassNav.withAlpha(accent, dark ? 0xA8 : 0x28)
                    : (dark ? 0x16FFFFFF : 0x60EEF5FF);
                if (colors[i] != tint || piece.getHeight() != h) {
                    colors[i] = tint;
                    rims[i].setColor(tint);
                    rims[i].setCornerRadius(h / 2f);
                    rims[i].setStroke(Math.max(1, Math.round(density * (tab.isSelected() ? 1.2f : 0.9f))),
                        LiquidGlassNav.withAlpha(accent, tab.isSelected() ? (dark ? 0xC4 : 0x80) : (dark ? 0x42 : 0x36)));
                }
                int w = right - left;
                if (piece.getLeft() != left || piece.getRight() != right || piece.getHeight() != h
                        || piece.getMeasuredWidth() != w || piece.getMeasuredHeight() != h) {
                    piece.measure(
                        MeasureSpec.makeMeasureSpec(w, MeasureSpec.EXACTLY),
                        MeasureSpec.makeMeasureSpec(h, MeasureSpec.EXACTLY));
                    piece.layout(left, padV, right, padV + h);
                }
            }
            return true;
        }
    }

    // ==================== Classic search tab sliding lens ====================

    private static final class SearchTabLens extends LiquidGlassView {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int[] origin = new int[2];
        private final int[] position = new int[2];
        private final TextView[] labels;
        private final ViewGroup row;
        private float left;
        private float right;
        private long frameTime;

        SearchTabLens(View anchor, View backdrop, TextView[] labels, ViewGroup row) {
            super(anchor.getContext());
            this.labels = labels;
            this.row = row;
            setTag(TAG_SEARCH_TABS_GLASS);
            setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            setBackdropSource(backdrop);
            setSampleBelowSource(false);
            setSampleNearestSourceEdge(false);
            setDynamicBackground(true);
            setCornerRadius(999f);
        }

        private int itemCount() {
            return row != null ? row.getChildCount() : labels.length;
        }

        private View itemAt(int index) {
            return row != null ? row.getChildAt(index) : labels[index];
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            getLocationInWindow(origin);
            float density = getResources().getDisplayMetrics().density;
            float inset = 3f * density;
            float radius = Math.max(0f, getHeight() / 2f - inset);
            boolean dark = ZaloUi.isDarkMode(getContext(), this);

            int count = itemCount();
            for (int i = 0; i < count; i++) {
                View tab = itemAt(i);
                if (tab == null || !tab.isShown() || tab.getWidth() <= inset * 2f) continue;
                tab.getLocationInWindow(position);
                float l = (position[0] - origin[0]) + inset;
                float r = l + tab.getWidth() - inset * 2f;
                float b = getHeight() - inset;

                paint.setStyle(Paint.Style.FILL);
                paint.setColor(dark ? 0x255C708D : 0x235582B3);
                canvas.drawRoundRect(l, inset, r, b, radius, radius, paint);

                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(Math.max(1f, 0.65f * density));
                paint.setColor(dark ? 0x557D90AD : 0x554D76A3);
                canvas.drawRoundRect(l, inset, r, b, radius, radius, paint);
            }

            paint.setStyle(Paint.Style.FILL);
            for (int i = 0; i < count; i++) {
                View tab = itemAt(i);
                if (tab == null || !tab.isShown() || !tab.isSelected()) continue;
                tab.getLocationInWindow(position);
                float targetLeft = (position[0] - origin[0]) + inset;
                float targetRight = targetLeft + tab.getWidth() - inset * 2f;
                long now = SystemClock.uptimeMillis();
                boolean animatorsOn = Build.VERSION.SDK_INT < Build.VERSION_CODES.O
                    || ValueAnimator.areAnimatorsEnabled();
                if (frameTime == 0L || !animatorsOn) {
                    left = targetLeft;
                    right = targetRight;
                } else {
                    float dt = Math.max(1f, Math.min(48f, now - frameTime));
                    float alpha = 1f - (float) Math.exp(-dt / 75f);
                    left += (targetLeft - left) * alpha;
                    right += (targetRight - right) * alpha;
                }
                frameTime = now;

                paint.setColor(dark ? 0xB00755BE : 0x550068FF);
                canvas.drawRoundRect(left, inset, right, getHeight() - inset, radius, radius, paint);
                if (Math.abs(left - targetLeft) > 0.5f || Math.abs(right - targetRight) > 0.5f) {
                    postInvalidateOnAnimation();
                }
                break;
            }
        }
    }
}
