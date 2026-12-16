package app.saketh.extension.navigation;

import android.animation.ValueAnimator;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.TextView;
import java.lang.ref.WeakReference;

/** Shapes the existing phone bar after WebNovel sets its layout for the current window. */
public final class FloatingBar {
    private static final int SIDE = 16, GAP = 8, TAB_WIDTH = 76, INNER = 4;
    private static final float COMPACT_SCALE = 0.83f;

    private FloatingBar() {}

    public static boolean isActive(View bar) { return pill(bar) != null; }

    /** Current collapse animation progress, from 0 (expanded) to 1 (compact). */
    public static float collapse(View bar) {
        Pill pill = pill(bar);
        return pill == null ? 0f : pill.progress;
    }

    static int clearance(View bar) {
        if (bar.getHeight() == 0) return 0;
        // Reserve the full height in transit so list padding only changes at the ends.
        float scale = collapse(bar) == 1f ? bar.getScaleY() : 1f;
        return Math.round(bar.getHeight() * scale)
                + ((ViewGroup.MarginLayoutParams) bar.getLayoutParams()).bottomMargin;
    }

    /** Called after the bar, backgrounds, tabs and operation artwork have their stock geometry. */
    public static void apply(View operation) {
        View root = (View) operation.getParent();
        ViewGroup bar = root.findViewById(BottomBarStyle.barId(root));
        if (bar == null) return;
        Pill pill = pill(bar);
        boolean floating = bar.getVisibility() == View.VISIBLE && BottomBarStyle.floating()
                && find(bar, "ivBg").getVisibility() != View.VISIBLE;
        if (!floating && pill == null) return;

        ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) bar.getLayoutParams();
        if (!floating) {
            pill.detach();
            params.width = ViewGroup.LayoutParams.MATCH_PARENT;
            params.setMargins(0, params.topMargin, 0, params.bottomMargin);
            bar.setLayoutParams(params);
            setElevation(root, bar, operation, 0f);
            return;
        }

        View surface = find(bar, "ivNavCommonBg");
        ViewGroup content = (ViewGroup) find(root, "main_container");
        if (pill == null) pill = new Pill(root, bar, surface, operation, content);
        int inset = removeTabBottomInset(bar);
        int side = pill.dp(SIDE);
        params.setMargins(side, params.topMargin, side, params.bottomMargin + inset + pill.dp(GAP));
        params.width = pill.width();
        params.height = Math.max(params.height - inset, pill.minimumHeight());
        bar.setLayoutParams(params);

        ViewGroup.LayoutParams surfaceParams = surface.getLayoutParams();
        surfaceParams.height = params.height;
        surface.setLayoutParams(surfaceParams);
        ViewGroup.MarginLayoutParams artwork = (ViewGroup.MarginLayoutParams) operation.getLayoutParams();
        artwork.bottomMargin = (params.height - artwork.height) / 2;
        operation.setLayoutParams(artwork);
        setElevation(root, bar, operation, pill.dp(6));
        if (LiquidGlass.enabled()) LiquidGlass.attach(bar, surface, content);
    }

    static void tabUpdated(View tab, TextView label) {
        Pill pill = pill((View) tab.getParent());
        if (pill != null) pill.tabUpdated(tab, label);
    }

    /** Let the stock click run as usual, including a click on the selected Go-to-top tab. */
    public static void tabClicked(View tab) {
        if (!(tab.getParent() instanceof View)) return;
        Pill pill = pill((View) tab.getParent());
        if (pill != null) pill.expandFromTap();
    }

    static void contentTouch(View bar) {
        Pill pill = pill(bar);
        if (pill != null && pill.shrink) {
            pill.holdCollapse = false;
            pill.scrollDistance = 0;
        }
    }

    static void contentScrolled(View bar, View source, int dy) {
        Pill pill = pill(bar);
        if (pill != null && pill.shrink) pill.scroll(source, dy);
    }

    private static Pill pill(View bar) {
        if (bar == null) return null;
        ViewOutlineProvider outline = bar.getOutlineProvider();
        return outline instanceof Pill && ((Pill) outline).bar == bar ? (Pill) outline : null;
    }

    private static int removeTabBottomInset(ViewGroup bar) {
        int inset = 0;
        for (int i = 0; i < bar.getChildCount(); i++) {
            View tab = bar.getChildAt(i);
            // Only the five tabs are ViewGroups. WebNovel gave each the same bottom inset.
            if (!(tab instanceof ViewGroup) || tab.getPaddingBottom() == 0) continue;
            inset = tab.getPaddingBottom();
            tab.setPadding(tab.getPaddingLeft(), tab.getPaddingTop(), tab.getPaddingRight(), 0);
        }
        return inset;
    }

    private static void setElevation(View root, View bar, View operation, float elevation) {
        float offset = elevation - bar.getElevation();
        if (offset == 0) return;
        bar.setElevation(elevation);
        // Keep the artwork, level tip and daily tip mask above the pill in native draw order.
        offsetZ(operation, offset);
        offsetZ(find(root, "levelFl"), offset);
        offsetZ(find(root, "llDailyTipMask"), offset);
    }

    private static void offsetZ(View view, float offset) {
        view.setTranslationZ(view.getTranslationZ() + offset);
    }

    private static View find(View root, String name) {
        return root.findViewById(id(root, name));
    }

    private static int id(View view, String name) {
        return view.getResources().getIdentifier(name, "id", view.getContext().getPackageName());
    }

    private static final class Pill extends ViewOutlineProvider implements View.OnLayoutChangeListener {
        final View root, surface, operation;
        final ViewGroup bar, content;
        final float density;
        final int iconId, dotId, badgeId, minTouch, downThreshold, upThreshold;
        final boolean shrink = BottomBarStyle.shrinkWhileScrolling();
        final boolean stockClipToPadding;
        final ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
        View selectedTab;
        WeakReference<View> scroller;
        long lastScroll;
        int scrollDistance;
        boolean minimized, holdCollapse;
        float progress, start, compactX = 1f, compactY = 1f;

        Pill(View root, ViewGroup bar, View surface, View operation, ViewGroup content) {
            this.root = root;
            this.bar = bar;
            this.surface = surface;
            this.operation = operation;
            this.content = content;
            density = bar.getResources().getDisplayMetrics().density;
            iconId = id(bar, "iv");
            dotId = id(bar, "ivRedDot");
            badgeId = id(bar, "tvRedDot");
            minTouch = dp(BottomBarStyle.MIN_TOUCH);
            downThreshold = dp(24);
            upThreshold = dp(12);

            bar.setOutlineProvider(this);
            stockClipToPadding = bar.getClipToPadding();
            bar.setClipToPadding(false);
            surface.setOutlineProvider(this);
            // Clip the surface only, so tab badges can draw outside the outline.
            surface.setClipToOutline(true);
            bar.addOnLayoutChangeListener(this);
            operation.addOnLayoutChangeListener(this);
            if (shrink) {
                bar.setOnClickListener(view -> expandFromTap());
                bar.setClickable(false);
                bar.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            }
            animator.setDuration(200);
            animator.addUpdateListener(animation -> {
                float target = minimized ? 1f : 0f;
                float fraction = animation.getAnimatedFraction();
                render(fraction == 1f ? target : start + (target - start) * fraction);
            });
        }

        int dp(int value) { return Math.round(value * density); }

        @Override public void getOutline(View view, Outline outline) {
            outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), view.getHeight() / 2f);
        }

        private void setInnerPadding(int inner) {
            if (bar.getPaddingLeft() == inner) return;
            bar.setPadding(inner, bar.getPaddingTop(), inner, bar.getPaddingBottom());
            // The surface spans the whole pill while the tab chain stays inset.
            ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) surface.getLayoutParams();
            params.leftMargin = params.rightMargin = -inner;
            surface.setLayoutParams(params);
        }

        int width() {
            int slots = 0;
            for (int i = 0; i < bar.getChildCount(); i++) {
                View tab = bar.getChildAt(i);
                // Native Writing artwork uses the invisible tab's slot.
                if (tab instanceof ViewGroup && tab.getVisibility() != View.GONE) slots++;
            }
            int available = root.getWidth() - root.getPaddingLeft() - root.getPaddingRight() - 2 * dp(SIDE);
            int width = Math.max(1, Math.min(available, slots * dp(TAB_WIDTH) + 2 * dp(INNER)));
            setInnerPadding(Math.min(dp(INNER), Math.max(0, width - slots * minTouch) / 2));
            return width;
        }

        int minimumHeight() {
            int height = minTouch;
            String mode = BottomBarStyle.labels();
            for (int i = 0; i < bar.getChildCount(); i++) {
                View tab = bar.getChildAt(i);
                if (!(tab instanceof ViewGroup)) continue;
                TextView label = BottomBarStyle.label(tab);
                BottomBarStyle.applyLabel(tab, label, mode);
                tabUpdated(tab, label);
                if (BottomBarStyle.NEVER.equals(mode) || tab.getVisibility() == View.GONE) continue;
                // Budget for the packed icon + label chain, using the actual font and line height.
                label.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED);
                ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) label.getLayoutParams();
                int icon = tab.findViewById(iconId).getLayoutParams().height;
                height = Math.max(height, tab.getPaddingTop() + icon + params.topMargin
                        + label.getMeasuredHeight() + params.bottomMargin + dp(4));
            }
            return height;
        }

        void tabUpdated(View tab, TextView label) {
            Drawable foreground = tab.getForeground();
            if (!(foreground instanceof TabRipple)) {
                tab.setForeground(new TabRipple(tab.findViewById(iconId), foreground, label.getCurrentTextColor(), dp(16)));
            }
            if (tab.isSelected() && tab != selectedTab) {
                selectedTab = tab;
                expandFromTap();
            }
        }

        @Override public void onLayoutChange(View view, int left, int top, int right, int bottom,
                int oldLeft, int oldTop, int oldRight, int oldBottom) {
            if (view == bar) {
                int width = width();
                ViewGroup.LayoutParams params = bar.getLayoutParams();
                if (params.width != width) {
                    params.width = width;
                    bar.setLayoutParams(params);
                }

                int narrowest = bar.getWidth();
                for (int i = 0; i < bar.getChildCount(); i++) {
                    View tab = bar.getChildAt(i);
                    if (tab instanceof ViewGroup && tab.getVisibility() != View.GONE && tab.getWidth() > 0) {
                        narrowest = Math.min(narrowest, tab.getWidth());
                    }
                }
                compactX = compactScale(narrowest);
                compactY = compactScale(bar.getHeight());
                bar.setPivotX(bar.getWidth() / 2f);
                bar.setPivotY(bar.getHeight());
            }
            render(progress);
        }

        private float compactScale(int size) {
            return Math.min(1f, Math.max(COMPACT_SCALE, (float) minTouch / size));
        }

        void expandFromTap() {
            scrollDistance = 0;
            holdCollapse = true;
            setMinimized(false);
        }

        void scroll(View source, int dy) {
            if (!bar.isShown()) return;
            boolean same = scroller != null && scroller.get() == source;
            if (dy <= 0 && (dy < 0 || same) && !source.canScrollVertically(-1)) {
                scrollDistance = 0;
                setMinimized(false);
                return;
            }
            if (dy == 0) return;
            long now = SystemClock.uptimeMillis();
            boolean newScroll = !same || now - lastScroll > 160;
            if (!same) scroller = new WeakReference<>(source);
            lastScroll = now;
            // A tap expands even if the old list is still flinging.
            if (newScroll) holdCollapse = false;
            if (holdCollapse) return;
            if (newScroll || (scrollDistance < 0) != (dy < 0)) scrollDistance = 0;
            scrollDistance += dy;
            if (scrollDistance >= downThreshold || scrollDistance <= -upThreshold) {
                setMinimized(dy > 0);
                scrollDistance = 0;
            }
        }

        private void setMinimized(boolean next) {
            if (!shrink || minimized == next) return;
            animator.cancel();
            minimized = next;
            start = progress;
            animator.start();
        }

        private void render(float value) {
            boolean clearanceChanged = (progress == 1f) != (value == 1f);
            progress = value;
            float sx = 1f + (compactX - 1f) * value;
            float sy = 1f + (compactY - 1f) * value;
            bar.setScaleX(sx);
            bar.setScaleY(sy);
            if (shrink) bar.setClickable(value > 0f);
            if (operation.getVisibility() == View.VISIBLE || value == 0f) {
                // Its sibling uses the same pivot in parent coordinates, even if Writing was reordered.
                operation.setPivotX(bar.getLeft() + bar.getWidth() / 2f - operation.getX());
                operation.setPivotY(bar.getBottom() - operation.getY());
                operation.setScaleX(sx);
                operation.setScaleY(sy);
            }
            for (int i = 0; i < bar.getChildCount(); i++) {
                View tab = bar.getChildAt(i);
                if (!(tab instanceof ViewGroup)) continue;
                View icon = tab.findViewById(iconId);
                TextView label = BottomBarStyle.label(tab);
                label.setAlpha(1f - value);
                float offset = label.getVisibility() == View.VISIBLE
                        ? value * ((tab.getHeight() - icon.getHeight()) / 2f - icon.getTop()) : 0f;
                icon.setTranslationY(offset);
                tab.findViewById(dotId).setTranslationY(offset);
                tab.findViewById(badgeId).setTranslationY(offset);
            }
            if (clearanceChanged) content.requestLayout();
        }

        void detach() {
            animator.cancel();
            bar.removeOnLayoutChangeListener(this);
            operation.removeOnLayoutChangeListener(this);
            render(0f);
            if (shrink) {
                bar.setOnClickListener(null);
                bar.setClickable(false);
                bar.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_AUTO);
            }
            setInnerPadding(0);
            bar.setClipToPadding(stockClipToPadding);
            bar.setOutlineProvider(ViewOutlineProvider.BACKGROUND);
            surface.setOutlineProvider(ViewOutlineProvider.BACKGROUND);
            surface.setClipToOutline(false);
            for (int i = 0; i < bar.getChildCount(); i++) {
                View tab = bar.getChildAt(i);
                Drawable foreground = tab.getForeground();
                if (foreground instanceof TabRipple) tab.setForeground(((TabRipple) foreground).stock);
            }
        }
    }

    private static final class TabRipple extends RippleDrawable {
        final View icon;
        final Drawable stock;

        TabRipple(View icon, Drawable stock, int ink, float radius) {
            super(ColorStateList.valueOf((ink & 0x00ffffff) | 0x22000000), null, mask(radius));
            this.icon = icon;
            this.stock = stock;
        }

        private static Drawable mask(float radius) {
            GradientDrawable shape = new GradientDrawable();
            shape.setCornerRadius(radius);
            shape.setColor(Color.WHITE);
            return shape;
        }

        @Override public void draw(Canvas canvas) {
            // The adaptive indicator is the icon's background. Use its live bounds, including motion.
            int left = Math.round(icon.getX()), top = Math.round(icon.getY());
            int right = left + icon.getWidth(), bottom = top + icon.getHeight();
            Rect maskBounds = getDrawable(0).getBounds();
            if (maskBounds.left != left || maskBounds.top != top || maskBounds.right != right || maskBounds.bottom != bottom) {
                Rect bounds = getBounds();
                setLayerInset(0, left - bounds.left, top - bounds.top, bounds.right - right, bounds.bottom - bottom);
                onBoundsChange(bounds);
                setHotspotBounds(left, top, right, bottom);
            }
            super.draw(canvas);
        }
    }
}
