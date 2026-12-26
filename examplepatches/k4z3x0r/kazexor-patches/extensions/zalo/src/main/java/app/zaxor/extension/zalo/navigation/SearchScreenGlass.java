/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.navigation;

import android.animation.ValueAnimator;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.Drawable;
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
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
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
        final View backdrop = content;
        final View tabLabels = v3 ? ChatScreenGlass.find(root, "tabContainer") : tabSection;

        if (host.findViewWithTag(ChatScreenGlass.TAG_SEARCH_PAGE_GLASS) != null) {
            return true;
        }

        final ChatScreenGlass.GlassStrip strip = new ChatScreenGlass.GlassStrip(
            host, content, ChatScreenGlass.TAG_SEARCH_PAGE_GLASS);
        final boolean isV3 = v3;
        final View headerRef = header;

        final class SearchDraw implements ViewTreeObserver.OnPreDrawListener {
            private View input;
            private View back;
            private View qr;
            private EditText editor;
            private Boolean dark;
            private TabStyle tabs;
            private boolean triedTabs;
            private final SearchBackgrounds backgrounds = new SearchBackgrounds();
            private final SearchTextColors headerColors = new SearchTextColors();
            private final SearchTextColors tabColors = new SearchTextColors();
            private final ChatScreenGlass.HeaderGlassStyle buttonColors = new ChatScreenGlass.HeaderGlassStyle();

            private void resetHeader() {
                strip.hide();
                backgrounds.restore();
                headerColors.restore();
                tabColors.restore();
                buttonColors.restore();
                dark = null;
            }

            private void resetTabs() {
                if (tabs != null) tabs.restore();
                tabs = null;
                triedTabs = false;
            }

            @Override
            public boolean onPreDraw() {
                if (!ChatScreenGlass.isChatScreenGlassEnabled(root.getContext())) {
                    resetHeader();
                    resetTabs();
                    return true;
                }
                if (!triedTabs) {
                    triedTabs = true;
                    if (isV3) {
                        tabs = installV3Tabs(root, backdrop);
                    } else if (tabSection instanceof FrameLayout && searchPager != null) {
                        tabs = installTabs((FrameLayout) tabSection, searchPager);
                    }
                }
                if (input == null || !input.isAttachedToWindow()) {
                    resetHeader();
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
                    resetHeader();
                    return true;
                }

                backgrounds.clear(headerRef);
                backgrounds.clear(input);
                backgrounds.clear(editor);

                boolean isDark = ZaloUi.isDarkMode(root.getContext(), root);
                int accent = LiquidGlassNav.resolveAccentColor(isDark);
                if (dark == null || dark.booleanValue() != isDark) {
                    int fg = isDark ? 0xFFF2F5FA : LiquidGlassNav.LIGHT_HEADER_INK;
                    int iconFg = isDark ? 0xFFEAF2FF : accent;
                    if (editor != null) {
                        headerColors.setText(editor, fg);
                        headerColors.setHint(editor, isDark ? 0xFFB8CCE6 : LiquidGlassNav.LIGHT_HEADER_HINT);
                    }
                    if (isDark) tabColors.restore();
                    tintButton(back, iconFg, buttonColors);
                    tintButton(qr, iconFg, buttonColors);
                    dark = isDark;
                }
                if (!isDark) {
                    if (editor != null && editor.getCurrentTextColor() != LiquidGlassNav.LIGHT_HEADER_INK) {
                        headerColors.setText(editor, LiquidGlassNav.LIGHT_HEADER_INK);
                    }
                    if (editor != null && editor.getCurrentHintTextColor() != LiquidGlassNav.LIGHT_HEADER_HINT) {
                        headerColors.setHint(editor, LiquidGlassNav.LIGHT_HEADER_HINT);
                    }
                    tintTabLabels(tabLabels, tabColors);
                }
                if (root.hasWindowFocus()) {
                    LiquidGlassNav.applySearchStatusBar(headerRef);
                }
                strip.search(back, input, qr);
                return true;
            }
        }
        final SearchDraw preDraw = new SearchDraw();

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
                preDraw.resetTabs();
                preDraw.resetHeader();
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

    private static void tintButton(View button, int color, ChatScreenGlass.HeaderGlassStyle style) {
        if (button instanceof ImageView image) style.tint(image, color);
        else if (button instanceof TextView text) style.tint(text, color);
    }

    private static void tintTabLabels(View view, SearchTextColors colors) {
        if (view == null) return;
        if (view instanceof TextView) {
            TextView tv = (TextView) view;
            // Only darken unreadable pale/white tab text in Light Mode; preserve Zalo's active blue accent.
            int cur = tv.getCurrentTextColor();
            int lum = (((cur >> 16) & 0xFF) * 299 + ((cur >> 8) & 0xFF) * 587 + (cur & 0xFF) * 114) / 1000;
            if (lum > 180) {
                colors.setText(tv, LiquidGlassNav.LIGHT_HEADER_INK);
            }
        } else if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            for (int i = 0; i < vg.getChildCount(); i++) {
                tintTabLabels(vg.getChildAt(i), colors);
            }
        }
    }

    private static TabStyle installV3Tabs(View root, View backdrop) {
        View tabBar = ChatScreenGlass.find(root, "tabBar");
        if (!(tabBar instanceof HorizontalScrollView)) return null;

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
        if (!(row instanceof ViewGroup) || !(row.getParent() instanceof FrameLayout)) return null;
        FrameLayout container = (FrameLayout) row.getParent();
        if (container.findViewWithTag(TAG_SEARCH_TABS_GLASS) != null) return null;

        SearchTabPieces pieces = new SearchTabPieces((ViewGroup) row, backdrop);
        int marginH = Math.round(6f * tabBar.getResources().getDisplayMetrics().density);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        lp.setMargins(marginH, 0, marginH, 0);
        TabStyle style = new TabStyle(container, pieces);
        try {
            container.addView(pieces, 0, lp);
            // Keep the native selection indicator and sizing; account/search mode can add tabs.
            style.clearBackground(tabBar);
            style.clearBackground(row);
            return style;
        } catch (RuntimeException failure) {
            style.restore();
            return null;
        }
    }

    static TabStyle installTabs(FrameLayout tabSection, View pager) {
        if (tabSection.findViewWithTag(TAG_SEARCH_TABS_GLASS) != null) return null;
        TabStyle style = null;
        try {
            Object rawLabels = tabSection.getClass().getField("c").get(tabSection);
            Object rawIndicator = tabSection.getClass().getField("k").get(tabSection);
            Object bg = tabSection.getClass().getField("e").get(tabSection);
            Object scroll = tabSection.getClass().getField("d").get(tabSection);
            if (!(rawLabels instanceof TextView[]) || !(rawIndicator instanceof View)) return null;
            if ((bg != null && !(bg instanceof View)) || (scroll != null && !(scroll instanceof View))) return null;

            SearchTabLens lens = new SearchTabLens(tabSection, pager, (TextView[]) rawLabels, null);
            int marginH = Math.round(6f * tabSection.getResources().getDisplayMetrics().density);
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            lp.setMargins(marginH, 0, marginH, 0);
            style = new TabStyle(tabSection, lens);
            tabSection.addView(lens, 0, lp);
            style.hide((View) rawIndicator);
            style.clearBackground(tabSection);
            if (bg instanceof View) style.clearBackground((View) bg);
            if (scroll instanceof View) {
                style.clearBackground((View) scroll);
                style.disableOverscroll((View) scroll);
            }
            // Keep the host's tab row height and hit targets, including scaled labels.
            // The lens follows the native layout; it must not impose its own height.
            LiquidGlassNav.registerHeader(lens);
            ZaxorLog.i(Patch.CHAT_SCREEN_GLASS, "SearchScreenGlass", "classic search tab lens attached");
            return style;
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            if (style != null) style.restore();
            return null;
        }
    }

    static final class SearchTextColors {
        private final WeakHashMap<TextView, TextStyle> text = new WeakHashMap<>();
        private final WeakHashMap<TextView, TextStyle> hint = new WeakHashMap<>();

        private static final class TextStyle {
            final ColorStateList original;
            final ColorStateList applied;

            TextStyle(ColorStateList original, ColorStateList applied) {
                this.original = original;
                this.applied = applied;
            }
        }

        void setText(TextView view, int color) { apply(view, color, false, text); }
        void setHint(TextView view, int color) { apply(view, color, true, hint); }

        private static void apply(TextView view, int color, boolean isHint, Map<TextView, TextStyle> styles) {
            ColorStateList current = isHint ? view.getHintTextColors() : view.getTextColors();
            if (current == null) return; // No portable unset operation for an absent hint list.
            TextStyle previous = styles.get(view);
            boolean owned = previous != null && current == previous.applied;
            if (owned && current.getDefaultColor() == color) return;
            ColorStateList target = ColorStateList.valueOf(color);
            if (isHint) view.setHintTextColor(target);
            else view.setTextColor(target);
            styles.put(view, new TextStyle(owned ? previous.original : current,
                isHint ? view.getHintTextColors() : view.getTextColors()));
        }

        void restore() {
            restore(text, false);
            restore(hint, true);
        }

        private static void restore(Map<TextView, TextStyle> styles, boolean isHint) {
            for (Map.Entry<TextView, TextStyle> entry : styles.entrySet()) {
                TextView view = entry.getKey();
                if (view == null) continue;
                TextStyle style = entry.getValue();
                ColorStateList current = isHint ? view.getHintTextColors() : view.getTextColors();
                if (current != style.applied) continue;
                if (isHint) view.setHintTextColor(style.original);
                else view.setTextColor(style.original);
            }
            styles.clear();
        }
    }

    static final class SearchBackgrounds {
        private final WeakHashMap<View, Drawable> originals = new WeakHashMap<>();

        void clear(View view) {
            if (view == null) return;
            Drawable background = view.getBackground();
            if (background == null) return;
            // A new host background (for example after a theme update) supersedes the previous one.
            originals.put(view, background);
            setBackgroundPreservingPadding(view, null);
        }

        void restore() {
            for (Map.Entry<View, Drawable> entry : originals.entrySet()) {
                View view = entry.getKey();
                if (view != null && view.getBackground() == null) {
                    setBackgroundPreservingPadding(view, entry.getValue());
                }
            }
            originals.clear();
        }
    }

    static void setBackgroundPreservingPadding(View view, Drawable background) {
        boolean relative = view.isPaddingRelative();
        int first = relative ? view.getPaddingStart() : view.getPaddingLeft();
        int last = relative ? view.getPaddingEnd() : view.getPaddingRight();
        int top = view.getPaddingTop();
        int bottom = view.getPaddingBottom();
        view.setBackground(background);
        if (relative) view.setPaddingRelative(first, top, last, bottom);
        else view.setPadding(first, top, last, bottom);
    }

    static final class TabStyle {
        private final List<Runnable> undo = new ArrayList<>();

        TabStyle(ViewGroup parent, View overlay) {
            undo.add(() -> {
                if (overlay.getParent() == parent) parent.removeView(overlay);
            });
        }

        void hide(View view) {
            if (view == null || view.getAlpha() == 0f) return;
            float alpha = view.getAlpha();
            undo.add(() -> {
                if (view.getAlpha() == 0f) view.setAlpha(alpha);
            });
            view.setAlpha(0f);
        }

        void clearBackground(View view) {
            Drawable background = view.getBackground();
            if (background == null) return;
            undo.add(() -> {
                if (view.getBackground() != null) return;
                setBackgroundPreservingPadding(view, background);
            });
            setBackgroundPreservingPadding(view, null);
        }

        void disableOverscroll(View view) {
            int mode = view.getOverScrollMode();
            if (mode == View.OVER_SCROLL_NEVER) return;
            undo.add(() -> {
                if (view.getOverScrollMode() == View.OVER_SCROLL_NEVER) view.setOverScrollMode(mode);
            });
            view.setOverScrollMode(View.OVER_SCROLL_NEVER);
        }

        void restore() {
            for (int i = undo.size() - 1; i >= 0; i--) undo.get(i).run();
            undo.clear();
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

    static final class SearchTabPieces extends FrameLayout implements ViewTreeObserver.OnPreDrawListener {
        private static final class Piece {
            final LiquidGlassView view;
            final GradientDrawable rim = new GradientDrawable();
            int color = Integer.MIN_VALUE;

            Piece(LiquidGlassView view) {
                this.view = view;
                view.setForeground(rim);
            }
        }

        private final ViewGroup row;
        private final View backdrop;
        private final List<Piece> pieces = new ArrayList<>();
        private final int[] origin = new int[2];
        private final int[] location = new int[2];

        SearchTabPieces(ViewGroup row, View backdrop) {
            super(row.getContext());
            this.row = row;
            this.backdrop = backdrop;
            setTag(TAG_SEARCH_TABS_GLASS);
            setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
            syncPieces();
        }

        private void syncPieces() {
            final int count = row.getChildCount();
            for (int i = pieces.size() - 1; i >= count; i--) {
                removeView(pieces.remove(i).view);
            }
            while (pieces.size() < count) {
                LiquidGlassView piece = new LiquidGlassView(getContext());
                piece.setBackdropSource(backdrop);
                piece.setSampleBelowSource(false);
                piece.setSampleNearestSourceEdge(false);
                piece.setCornerRadius(999f);
                piece.setDynamicBackground(true);
                piece.setVisibility(View.INVISIBLE);
                pieces.add(new Piece(piece));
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
            syncPieces();
            getLocationInWindow(origin);
            boolean dark = ZaloUi.isDarkMode(getContext(), this);
            float density = getResources().getDisplayMetrics().density;
            int padH = Math.round(3f * density);
            int padV = Math.round(2f * density);
            int h = getHeight() - padV * 2;

            for (int i = 0; i < pieces.size(); i++) {
                View tab = row.getChildAt(i);
                Piece visual = pieces.get(i);
                LiquidGlassView piece = visual.view;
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
                if (visual.color != tint || piece.getHeight() != h) {
                    visual.color = tint;
                    visual.rim.setColor(tint);
                    visual.rim.setCornerRadius(h / 2f);
                    visual.rim.setStroke(Math.max(1, Math.round(density * (tab.isSelected() ? 1.2f : 0.9f))),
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
