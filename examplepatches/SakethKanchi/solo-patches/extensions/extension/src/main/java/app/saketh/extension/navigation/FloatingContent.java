package app.saketh.extension.navigation;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import java.util.WeakHashMap;

/** Receives only MainActivity's tab fragments and leaves their stock layout intact without the pill. */
public final class FloatingContent extends FrameLayout
        implements ViewTreeObserver.OnGlobalLayoutListener, View.OnScrollChangeListener {
    private static final int SCROLLER = 1, FLUTTER = 2;

    private View bar;
    private int libraryGiftId;
    private boolean active;
    private WeakHashMap<ViewGroup, ScrollPadding> scrollPadding;
    private WeakHashMap<ViewGroup, Integer> flutterClearance;

    public FloatingContent(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    // These bodies are supplied by the patch so the Java extension has no AndroidX or Flutter dependency.
    private static native void setBottomAnchor(ViewGroup.LayoutParams params, int barId, boolean floating);
    private static native int viewKind(ViewGroup view);

    public static void updateAnchor(View view, ViewGroup.LayoutParams params) {
        FloatingContent content = (FloatingContent) view;
        if (content.bar == null) {
            content.bar = ((View) content.getParent()).findViewById(content.id("llBottomNav"));
            content.libraryGiftId = content.id("iconWelcomeGifts");
        }
        boolean floating = FloatingBar.isActive(content.bar);
        if (floating == content.active) return;

        setBottomAnchor(params, content.bar.getId(), floating);
        content.active = floating;
        if (content.isAttachedToWindow()) {
            if (floating) content.getViewTreeObserver().addOnGlobalLayoutListener(content);
            else content.getViewTreeObserver().removeOnGlobalLayoutListener(content);
        }
        if (!floating) content.restoreStockClearance();
    }

    public static int flutterBottomPadding(View view, int stockPadding, int keyboardInset) {
        if (keyboardInset != 0) return stockPadding;
        for (ViewParent parent = view.getParent(); parent instanceof View; parent = parent.getParent()) {
            if (parent instanceof FloatingContent) {
                // The pill's bottom margin already includes the system navigation inset.
                return Math.max(stockPadding, ((FloatingContent) parent).clearance());
            }
        }
        return stockPadding;
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (active) getViewTreeObserver().addOnGlobalLayoutListener(this);
    }

    @Override protected void onDetachedFromWindow() {
        if (active) getViewTreeObserver().removeOnGlobalLayoutListener(this);
        super.onDetachedFromWindow();
    }

    @Override public void onGlobalLayout() {
        int clearance = clearance();
        if (clearance > 0) applyClearance(this, clearance);
    }

    @Override public boolean dispatchTouchEvent(MotionEvent event) {
        if (active && event.getActionMasked() == MotionEvent.ACTION_DOWN) FloatingBar.contentTouch(bar);
        return super.dispatchTouchEvent(event);
    }

    @Override public void onScrollChange(View source, int x, int y, int oldX, int oldY) {
        if (active && source.isShown() && source.getWindowVisibility() == VISIBLE) {
            FloatingBar.contentScrolled(bar, source, y - oldY);
        }
    }

    private int clearance() {
        return active ? FloatingBar.clearance(bar) : 0;
    }

    private void applyClearance(ViewGroup group, int clearance) {
        if (group.getVisibility() != VISIBLE) return;
        switch (viewKind(group)) {
            case SCROLLER:
                if (scrollPadding == null) scrollPadding = new WeakHashMap<>();
                ScrollPadding padding = scrollPadding.get(group);
                if (padding == null) {
                    padding = new ScrollPadding(group);
                    // The host uses separate AndroidX listeners for its main-tab RecyclerViews and NestedScrollViews.
                    group.setOnScrollChangeListener(this);
                    scrollPadding.put(group, padding);
                }
                padding.apply(group, clearance);
                return;
            case FLUTTER:
                if (flutterClearance == null) flutterClearance = new WeakHashMap<>();
                Integer last = flutterClearance.get(group);
                if (last == null || last != clearance) {
                    flutterClearance.put(group, clearance);
                    group.requestApplyInsets();
                }
                return;
        }
        // Walk the pager wrappers, not the rows of vertical lists or Flutter's internal view tree.
        for (int index = 0; index < group.getChildCount(); index++) {
            View child = group.getChildAt(index);
            if (child.getId() == libraryGiftId) child.setTranslationY(-clearance);
            if (child instanceof ViewGroup) applyClearance((ViewGroup) child, clearance);
        }
    }

    private void restoreStockClearance() {
        if (scrollPadding != null) {
            scrollPadding.forEach((view, padding) -> {
                view.setOnScrollChangeListener(null);
                padding.apply(view, 0);
            });
            scrollPadding.clear();
        }
        if (flutterClearance != null && !flutterClearance.isEmpty()) {
            flutterClearance.clear();
            requestApplyInsets();
        }
        View gift = findViewById(libraryGiftId);
        if (gift != null) gift.setTranslationY(0f);
    }

    private int id(String name) {
        return getResources().getIdentifier(name, "id", getContext().getPackageName());
    }

    private static final class ScrollPadding {
        private int stockBottom, appliedBottom;
        private final boolean stockClip;

        ScrollPadding(ViewGroup view) {
            stockBottom = appliedBottom = view.getPaddingBottom();
            stockClip = view.getClipToPadding();
        }

        void apply(ViewGroup view, int clearance) {
            // A fragment can replace the XML padding when it rebinds its list.
            int actual = view.getPaddingBottom();
            if (actual != appliedBottom) stockBottom = actual;
            appliedBottom = stockBottom + clearance;
            if (actual != appliedBottom) {
                if (view.isPaddingRelative()) {
                    view.setPaddingRelative(view.getPaddingStart(), view.getPaddingTop(), view.getPaddingEnd(), appliedBottom);
                } else {
                    view.setPadding(view.getPaddingLeft(), view.getPaddingTop(), view.getPaddingRight(), appliedBottom);
                }
            }
            boolean clip = clearance == 0 && stockClip;
            if (view.getClipToPadding() != clip) view.setClipToPadding(clip);
        }
    }
}
