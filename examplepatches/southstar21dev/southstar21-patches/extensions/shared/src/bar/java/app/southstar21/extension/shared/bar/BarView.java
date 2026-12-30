package app.southstar21.extension.shared.bar;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import java.util.ArrayList;
import java.util.List;

import app.southstar21.extension.shared.settings.Dims;
import app.southstar21.extension.shared.settings.SystemColors;
import app.southstar21.extension.shared.settings.Tr;

/**
 * The row of tabs the kit draws itself, whatever the app's own bar is made of. The bar behind them
 * is its background ({@link GlassDrawable}), and the selection moves over it ({@link GlassLens}).
 */
@SuppressLint("ViewConstructor")
final class BarView extends LinearLayout {
    /** How tall it is before the controller grows it to the chosen height. */
    static final int HEIGHT_DP = 48;
    private static final int ICON_DP = 26;
    /** The icon's view: room around the icon for its badge. */
    private static final int ICON_VIEW_DP = 48;

    /** What a tab does; the bar only shows it. */
    interface Taps {
        void tap(Tab tab);

        boolean hold(Tab tab);
    }

    private final Taps taps;
    /** The controller's, once it has the bar. */
    Guard guard = new Guard(t -> BarKit.report("Floating bar", t));
    private final float density;
    private boolean dark;

    BarView(Context context, Taps taps) {
        super(context);
        this.taps = taps;
        density = context.getResources().getDisplayMetrics().density;
        setOrientation(HORIZONTAL);
        setClipChildren(false);
        setClipToPadding(false);
    }

    // region Tabs

    /** Shows {@code tabs}, keeping the views (and so the selection's place) of those already there. */
    void setTabs(List<BarTab> tabs) {
        boolean same = tabs.size() == getChildCount();
        for (int i = 0; same && i < tabs.size(); i++) same = tab(i).model.id.equals(tabs.get(i).id);
        if (same) {
            for (int i = 0; i < tabs.size(); i++) tab(i).show(tabs.get(i));
            return;
        }
        List<Tab> old = new ArrayList<>();
        for (int i = 0; i < getChildCount(); i++) old.add(tab(i));
        removeAllViews();
        for (BarTab model : tabs) {
            Tab view = null;
            for (Tab t : old) if (t.model.id.equals(model.id)) view = t;
            if (view == null) view = new Tab(getContext());
            else old.remove(view);
            view.show(model);
            addView(view, new LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        }
    }

    Tab tab(int i) {
        return (Tab) getChildAt(i);
    }

    Tab find(String id) {
        for (int i = 0; i < getChildCount(); i++) if (tab(i).model.id.equals(id)) return tab(i);
        return null;
    }

    /** Selects one tab, or none with null. */
    void select(Tab selected) {
        for (int i = 0; i < getChildCount(); i++) {
            Tab t = tab(i);
            boolean on = t == selected;
            if (t.isSelected() == on) continue;
            t.setSelected(on);
            t.icon.invalidate();
        }
    }

    /** Which tab is open is the bar's own affair: a picked tile it stands in doesn't pick them all. */
    @Override
    public void dispatchSetSelected(boolean selected) {
    }

    /** Before a frame: draws the icons again that changed without a word. */
    void pollIcons() {
        for (int i = 0; i < getChildCount(); i++) {
            Tab t = tab(i);
            if (t.art != null && t.art.poll()) t.icon.invalidate();
        }
    }

    int selectedIndex() {
        for (int i = 0; i < getChildCount(); i++) if (tab(i).isSelected()) return i;
        return -1;
    }

    void setDark(boolean dark) {
        if (this.dark == dark) return;
        this.dark = dark;
        redraw();
    }

    /** What the app gives the icons and badges changed: their color, or what one shows. */
    void redraw() {
        for (int i = 0; i < getChildCount(); i++) tab(i).icon.invalidate();
    }

    // endregion

    // region Guarded, see Guard

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        try {
            super.onMeasure(widthSpec, heightSpec);
        } catch (Throwable t) {
            guard.caught(t);
            setMeasuredDimension(getDefaultSize(0, widthSpec), getDefaultSize(0, heightSpec));
        }
    }

    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        try {
            super.onLayout(changed, left, top, right, bottom);
        } catch (Throwable t) {
            guard.caught(t);
        }
    }

    @Override
    public void draw(Canvas canvas) {
        // Put up in the middle of a frame, it has no size yet: its icons would all lie in one corner.
        if (guard.broken() || getWidth() == 0 || getHeight() == 0) return;
        int depth = canvas.getSaveCount();
        try {
            super.draw(canvas);
        } catch (Throwable t) {
            guard.caught(t, canvas, depth);
        }
    }

    // endregion

    /** A touch on the bar beside its tabs is the bar's, not the page's under it. */
    @SuppressLint("ClickableViewAccessibility")
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (!(getBackground() instanceof GlassDrawable)) return super.onTouchEvent(event);
        RectF pill = ((GlassDrawable) getBackground()).getPill();
        boolean inside = pill.contains(event.getX(), event.getY());
        if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
            return inside || ((GlassDrawable) getBackground()).inGap(event.getX(), event.getY());
        }
        if (event.getActionMasked() == MotionEvent.ACTION_UP && inside && beside != null) {
            View tab = beside.tabFor(event.getX());
            if (tab != null) tab.performClick();
        }
        return true;
    }

    /** Which tab a tap above or below the tabs, still on the bar, is for. */
    interface Beside {
        View tabFor(float x);
    }

    Beside beside;

    @Override
    public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
        super.onInitializeAccessibilityNodeInfo(info);
        info.setCollectionInfo(AccessibilityNodeInfo.CollectionInfo.obtain(1, getChildCount(), false,
                AccessibilityNodeInfo.CollectionInfo.SELECTION_MODE_SINGLE));
    }

    /** One tab: its icon in the middle of its share of the bar. */
    final class Tab extends FrameLayout {
        BarTab model;
        /** The icon that shows: the last one while the app has none. */
        BarIcon art;
        final Icon icon;

        Tab(Context context) {
            super(context);
            setClipChildren(false);
            setClipToPadding(false);
            icon = new Icon(context);
            // Wider than a narrow tab's share when it must be: nothing here clips.
            int size = Dims.dp(density, ICON_VIEW_DP);
            addView(icon, new LayoutParams(size, size, Gravity.CENTER));
            setOnClickListener(v -> taps.tap(this));
            setOnLongClickListener(v -> taps.hold(this));
        }

        void show(BarTab model) {
            if (this.model != null && this.model.sameAs(model)) return;
            this.model = model;
            if (model.icon != null && model.icon != art) {
                if (art != null) art.leave(icon);
                art = model.icon;
                art.showIn(icon);
            }
            String badge = BarTab.badgeText(model.badge);
            setContentDescription(model.badge == 0 ? model.spoken
                    : badge.isEmpty() ? Tr.f("%s, something new", model.spoken)
                    : Tr.f("%1$s, %2$s new", model.spoken, badge));
            icon.invalidate();
        }

        @Override
        public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
            super.onInitializeAccessibilityNodeInfo(info);
            info.setClassName("android.widget.Button");
            if (model.opens) {
                info.getExtras().putCharSequence("AccessibilityNodeInfo.roleDescription", Tr.t("Tab")); // i18n: skip
                info.setCollectionItemInfo(AccessibilityNodeInfo.CollectionItemInfo.obtain(0, 1,
                        BarView.this.indexOfChild(this), 1, false, isSelected()));
            }
        }
    }

    /** The icon and its badge, in the color the bar gives it. */
    final class Icon extends View implements ExpressiveBar.Icon {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        /** The Expressive bar's color for it, or 0 for the bar's own. */
        private int ink;

        Icon(Context context) {
            super(context);
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        @Override
        public void ink(int color) {
            if (ink == color) return;
            ink = color;
            invalidate();
        }

        @Override
        public CharSequence label() {
            return ((Tab) getParent()).model.label;
        }

        @Override
        public void draw(Canvas canvas) {
            if (guard.broken()) return;
            int depth = canvas.getSaveCount();
            try {
                super.draw(canvas);
            } catch (Throwable t) {
                guard.caught(t, canvas, depth);
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            Tab tab = (Tab) getParent();
            int own = ink != 0 ? ink : BarKit.app().ink(dark, tab.isSelected());
            int color = own != 0 ? own : dark ? Color.WHITE : SystemColors.INK_ON_LIGHT;
            int size = Dims.dp(density, ICON_DP);
            float left = (getWidth() - size) / 2f, top = (getHeight() - size) / 2f;
            int save = canvas.save();
            canvas.translate(left, top);
            try {
                if (tab.art != null) tab.art.draw(canvas, size, color, tab.isSelected());
            } catch (RuntimeException e) {
                // The app's own picture (a recycled bitmap, say): never the reason it closes.
            }
            canvas.restoreToCount(save);
            ring(canvas, tab.model.progress, color);
            badge(canvas, tab.model.badge, left, top, size);
        }

        /** An upload's progress, around the icon. */
        private void ring(Canvas canvas, float progress, int color) {
            if (progress < 0f) return;
            float r = 17.5f * density, cx = getWidth() / 2f, cy = getHeight() / 2f;
            rect.set(cx - r, cy - r, cx + r, cy + r);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(2 * density);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setColor(color);
            paint.setAlpha(0x40);
            canvas.drawOval(rect, paint);
            paint.setAlpha(255);
            canvas.drawArc(rect, -90, 360 * Math.min(1f, progress), false, paint);
            paint.setStyle(Paint.Style.FILL);
        }

        private void badge(Canvas canvas, int badge, float left, float top, int size) {
            if (badge == 0) return;
            // On the icon's upper end corner: the left one in right to left languages.
            boolean rtl = getLayoutDirection() == LAYOUT_DIRECTION_RTL;
            float cx = rtl ? left + 3 * density : left + size - 3 * density, cy = top + 3 * density;
            paint.setColor(BarKit.app().badgeColor(dark));
            String words = BarTab.badgeText(badge);
            if (words.isEmpty()) {
                canvas.drawCircle(cx, cy, 4 * density, paint);
                return;
            }
            paint.setTextSize(10.5f * density);
            paint.setTypeface(Typeface.DEFAULT_BOLD);
            paint.setTextAlign(Paint.Align.CENTER);
            float r = 8 * density, half = Math.max(r, paint.measureText(words) / 2f + 4 * density);
            // Longer ones grow away from the icon, but stay in the view.
            float grow = Math.min(half - r, 5 * density);
            cx += rtl ? -grow : grow;
            rect.set(cx - half, cy - r, cx + half, cy + r);
            canvas.drawRoundRect(rect, r, r, paint);
            paint.setColor(Color.WHITE);
            Paint.FontMetrics fm = paint.getFontMetrics();
            canvas.drawText(words, cx, cy - (fm.ascent + fm.descent) / 2f, paint);
        }
    }
}
