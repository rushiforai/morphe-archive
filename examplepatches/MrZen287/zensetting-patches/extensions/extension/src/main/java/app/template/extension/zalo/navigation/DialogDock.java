package app.template.extension.zalo.navigation;

import android.app.Activity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import java.lang.ref.WeakReference;
import java.util.WeakHashMap;

/** Temporarily hosts the active Zalo dock in a Zen dialog. */
public final class DialogDock extends FrameLayout {
    private static final WeakHashMap<Activity, WeakReference<View>> docks = new WeakHashMap<>();

    private final View dock;
    private final Runnable onNavigate;
    private final ViewGroup content;
    private ViewGroup originalParent;
    private ViewGroup.LayoutParams originalParams;
    private int originalIndex;
    private boolean tabNavigationPending;
    private int pressedTab = -1;
    private float pressX;
    private float pressY;
    private java.util.function.Predicate<Runnable> beforeNativeTab;

    public static DialogDock create(Activity activity, Runnable onNavigate) {
        int id = activity.getResources().getIdentifier("sliding_tabs", "id", activity.getPackageName());
        View dock = id == 0 ? null : activity.findViewById(id);
        if (dock == null) {
            WeakReference<View> cached = docks.get(activity);
            dock = cached == null ? null : cached.get();
        }
        if (dock == null || !(dock.getParent() instanceof ViewGroup)) return null;
        docks.put(activity, new WeakReference<>(dock));
        return new DialogDock(activity, dock, onNavigate);
    }

    private DialogDock(Activity activity, View dock, Runnable onNavigate) {
        super(activity);
        this.dock = dock;
        this.onNavigate = onNavigate;
        int nativeHeight = dock.getHeight();
        if (nativeHeight <= 0 && dock.getLayoutParams() != null) nativeHeight = dock.getLayoutParams().height;
        if (nativeHeight <= 0) nativeHeight = Math.round(52 * getResources().getDisplayMetrics().density);
        content = ZenNavigationBar.createDialogDockSurface(activity, dock);
        boolean dark = app.template.extension.zalo.ui.ZaloUi.isDarkMode(activity);
        setBackgroundColor(app.template.extension.zalo.ui.ZaloUi.surface(activity, dark));
        setClipChildren(false);
        setClipToPadding(false);
        FrameLayout.LayoutParams placement = new FrameLayout.LayoutParams(-1, nativeHeight,
            android.view.Gravity.BOTTOM | android.view.Gravity.CENTER_HORIZONTAL);
        if (ZenLiquidGlass.isActive(activity)) {
            float d = getResources().getDisplayMetrics().density;
            int side = Math.round(16 * d);
            int bottom = Math.round(12 * d);
            if (dock.getParent() instanceof app.template.extension.zalo.navigation.liquidglass.LiquidGlassView src
                    && src.getLayoutParams() instanceof ViewGroup.MarginLayoutParams smp) {
                placement.leftMargin = smp.leftMargin > 0 ? smp.leftMargin : side;
                placement.rightMargin = smp.rightMargin > 0 ? smp.rightMargin : side;
                placement.bottomMargin = smp.bottomMargin > 0 ? smp.bottomMargin : bottom;
            } else {
                placement.leftMargin = side;
                placement.rightMargin = side;
                placement.bottomMargin = bottom;
            }
            setMinimumHeight(nativeHeight + placement.bottomMargin);
        } else {
            setMinimumHeight(nativeHeight);
        }
        addView(content, placement);
    }

    @Override protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
    }

    @Override protected void onVisibilityChanged(View changed, int visibility) {
        super.onVisibilityChanged(changed, visibility);
        if (dock != null && isAttachedToWindow()) syncDock();
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        syncDock();
    }

    @Override protected void onDetachedFromWindow() {
        // [Antigravity 2026-12-06] Clear pending tab navigation flag on detach
        tabNavigationPending = false;
        restoreDock();
        super.onDetachedFromWindow();
    }

    private void syncDock() {
        if (!isAttachedToWindow() || !isShown()) {
            restoreDock();
        } else if (!tabNavigationPending && originalParent == null
                && dock.getParent() instanceof ViewGroup && dock.getParent() != content) {
            originalParent = (ViewGroup) dock.getParent();
            originalIndex = originalParent.indexOfChild(dock);
            originalParams = dock.getLayoutParams();
            if (ZenLiquidGlass.isActive(getContext())
                    && originalParent instanceof app.template.extension.zalo.navigation.liquidglass.LiquidGlassView
                    && originalParent.getLayoutParams() instanceof ViewGroup.MarginLayoutParams smp
                    && content.getLayoutParams() instanceof FrameLayout.LayoutParams cp) {
                cp.height = originalParent.getHeight() > 0 ? originalParent.getHeight() : cp.height;
                if (smp.leftMargin > 0) cp.leftMargin = smp.leftMargin;
                if (smp.rightMargin > 0) cp.rightMargin = smp.rightMargin;
                if (smp.bottomMargin > 0) cp.bottomMargin = smp.bottomMargin;
                content.setLayoutParams(cp);
                setMinimumHeight(cp.height + cp.bottomMargin);
            }
            originalParent.removeView(dock);
            content.addView(dock, new FrameLayout.LayoutParams(-1, -1));
        }
    }

    private void restoreDock() {
        ViewGroup parent = originalParent;
        if (parent == null || dock.getParent() != content) return;
        originalParent = null;
        DialogDock previousHost = hostOf(parent);
        content.removeView(dock);
        parent.addView(dock, Math.min(originalIndex, parent.getChildCount()), originalParams);
        if (previousHost != null && (!previousHost.isAttachedToWindow() || !previousHost.isShown())) {
            previousHost.restoreDock();
        }
    }

    public static DialogDock hostOf(View view) {
        for (android.view.ViewParent parent = view.getParent(); parent instanceof View; parent = parent.getParent()) {
            if (parent instanceof DialogDock host) return host;
        }
        return null;
    }

    public void setBeforeNativeTab(java.util.function.Predicate<Runnable> transition) {
        beforeNativeTab = transition;
    }

    public boolean routeNativeTab(int index) {
        if (tabNavigationPending) return true;
        try {
            View[] nativeTabs = (View[]) dock.getClass().getField("b").get(dock);
            if (nativeTabs == null || index < 0 || index >= nativeTabs.length || nativeTabs[index] == null) return false;
            tabNavigationPending = true;
            post(() -> {
                if (!isAttachedToWindow()) {
                    tabNavigationPending = false;
                    return;
                }
                Runnable navigate = () -> navigateToNativeTab(index);
                if (beforeNativeTab == null || !beforeNativeTab.test(navigate)) navigate.run();
            });
            return true;
        } catch (ReflectiveOperationException | RuntimeException unavailable) {
            return false;
        }
    }

    private void navigateToNativeTab(int index) {
        if (!isAttachedToWindow()) {
            tabNavigationPending = false;
            return;
        }
        restoreDock();
        View gear = dock.findViewWithTag("zen_dock_settings");
        if (gear != null) gear.setSelected(false);
        try {
            app.template.extension.zalo.messages.FoldMessages.selectTabFromDialog((Activity) getContext(), dock, index);
        } finally {
            // [Antigravity 2026-12-06] Always reset pending state after tab navigation
            tabNavigationPending = false;
            onNavigate.run();
        }
    }

    private void leaveForDockTab() {
        View gear = dock.findViewWithTag("zen_dock_settings");
        if (gear != null) gear.setSelected(false);
        restoreDock();
        onNavigate.run();
    }

    public View messagesUnderlay() {
        Activity activity = (Activity) getContext();
        int id = getResources().getIdentifier("pager", "id", activity.getPackageName());
        View pager = activity.findViewById(id);
        return pager == null ? null : app.template.extension.zalo.messages.FoldMessages
            .visibleListColumn(pager, new android.graphics.Rect());
    }

    public void swipeToMessages() {
        swipeToMessages(false);
    }

    public void swipeToMessages(boolean alreadyRevealed) {
        Activity activity = (Activity) getContext();
        app.template.extension.zalo.messages.FoldMessages.showMessagesHome(activity, dock);
        leaveForDockTab();
        if (alreadyRevealed) return;
        int id = getResources().getIdentifier("pager", "id", activity.getPackageName());
        View pager = activity.findViewById(id);
        if (pager != null) pager.post(() ->
            app.template.extension.zalo.messages.FoldMessages.animateMessagesColumn(pager));
    }
    public boolean swipeToTab(int direction) {
        int id = getResources().getIdentifier("pager", "id", getContext().getPackageName());
        View pager = id == 0 ? null : ((Activity) getContext()).findViewById(id);
        int current = activeTab(pager);
        if (current < 0) return false;
        try {
            Object adapter = pager.getClass().getMethod("getAdapter").invoke(pager);
            if (adapter == null) return false;
            int count;
            try {
                count = (Integer) adapter.getClass().getMethod("getCount").invoke(adapter);
            } catch (NoSuchMethodException fallback) {
                count = (Integer) adapter.getClass().getMethod("e").invoke(adapter);
            }
            int target = current + direction;
            if (target < 0 || target >= count) return false;
            pager.getClass().getMethod("setCurrentItem", int.class, boolean.class).invoke(pager, target, false);
            leaveForDockTab();
            pager.post(() -> app.template.extension.zalo.messages.FoldMessages.animateDockFromSettings(pager));
            return true;
        } catch (ReflectiveOperationException | RuntimeException unavailable) {
            return false;
        }
    }
    private int activeTab(View pager) {
        if (pager == null) return -1;
        try {
            return (Integer) pager.getClass().getMethod("getCurrentItem").invoke(pager);
        } catch (ReflectiveOperationException | RuntimeException unavailable) {
            return -1;
        }
    }

    private int nativeTabAt(MotionEvent event) {
        if (dock.getParent() != content) return -1;
        try {
            View[] tabs = (View[]) dock.getClass().getField("b").get(dock);
            if (tabs == null) return -1;
            int[] position = new int[2];
            for (int index = 0; index < tabs.length; index++) {
                View tab = tabs[index];
                if (tab == null || !tab.isShown() || !tab.isEnabled()) continue;
                tab.getLocationOnScreen(position);
                float x = event.getRawX() - position[0];
                float y = event.getRawY() - position[1];
                if (x >= 0 && x < tab.getWidth() && y >= 0 && y < tab.getHeight()) return index;
            }
        } catch (ReflectiveOperationException | RuntimeException unavailable) {
            return -1;
        }
        return -1;
    }

    @Override public boolean dispatchTouchEvent(MotionEvent event) {
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            pressedTab = nativeTabAt(event);
            pressX = event.getRawX();
            pressY = event.getRawY();
        } else if (action == MotionEvent.ACTION_MOVE) {
            int slop = android.view.ViewConfiguration.get(getContext()).getScaledTouchSlop();
            if (Math.abs(event.getRawX() - pressX) > slop || Math.abs(event.getRawY() - pressY) > slop) {
                pressedTab = -1;
            }
        } else if (action == MotionEvent.ACTION_UP) {
            int index = pressedTab;
            pressedTab = -1;
            if (index >= 0 && index == nativeTabAt(event) && routeNativeTab(index)) {
                MotionEvent cancel = MotionEvent.obtain(event);
                cancel.setAction(MotionEvent.ACTION_CANCEL);
                super.dispatchTouchEvent(cancel);
                cancel.recycle();
                return true;
            }
        } else if (action == MotionEvent.ACTION_CANCEL || action == MotionEvent.ACTION_POINTER_DOWN) {
            pressedTab = -1;
        }
        return super.dispatchTouchEvent(event);
    }
}
