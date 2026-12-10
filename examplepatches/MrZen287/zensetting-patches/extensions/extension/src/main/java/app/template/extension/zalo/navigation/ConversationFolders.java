package app.template.extension.zalo.navigation;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.view.View;
import android.view.MotionEvent;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.HorizontalScrollView;
import android.widget.ScrollView;
import android.widget.TextView;
import android.graphics.drawable.GradientDrawable;
import android.view.Window;

import app.template.extension.zalo.ui.ZaloUi;
import app.template.extension.zalo.appearance.CustomFont;

import app.template.extension.zalo.shared.ZaloEnv;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class ConversationFolders {
    private static final String TAB_STRIP = "zen_folders";
    private static final String ADD_TAB = "zen_add_folder";
    private static final String CLEAR_FILTER_TAB = "zen_clear_filter";
    static final int ACTION_MODE_FILTER = 0;
    static final int ACTION_MODE_ADD = 1;
    static final int ACTION_MODE_CLEAR = 2;

    private static final int ALL = -2;
    private static final int COUNT = 8;
    private static final java.util.WeakHashMap<Object, Integer> ACTIVE = new java.util.WeakHashMap<>();
    private static java.lang.ref.WeakReference<Object> messageScreen = new java.lang.ref.WeakReference<>(null);

    private ConversationFolders() {}

    private static SharedPreferences prefs(Context context) {
        app.template.extension.zalo.settings.NezumiPrefs.of(context);
        return context.getSharedPreferences("zen_conversation_folders", Context.MODE_PRIVATE);
    }

    private static synchronized SharedPreferences prefs(Context context) {
        String account = ZaloEnv.currentAccount(app.template.extension.zalo.buglog.Patch.CORE);
        boolean signedIn = account != null && account.matches("[1-9][0-9]*");
        SharedPreferences scoped = context.getSharedPreferences(
            signedIn ? "zen_conversation_folders_" + account : "zen_conversation_folders_signed_out",
            Context.MODE_PRIVATE);
        if (!signedIn || scoped.getBoolean("migration_complete", false)) return scoped;
        SharedPreferences legacy = globalPrefs(context);
        String owner = legacy.getString("migration_owner", null);
        if (owner == null && legacy.edit().putString("migration_owner", account).commit()) owner = account;
        SharedPreferences.Editor target = scoped.edit();
        if (account.equals(owner)) {
            for (java.util.Map.Entry<String, ?> entry : legacy.getAll().entrySet()) {
                String key = entry.getKey();
                if (key.equals("migration_owner") || key.equals(ENABLED_KEY) || scoped.contains(key)) continue;
                Object value = entry.getValue();
                if (value instanceof String) target.putString(key, (String) value);
                else if (value instanceof Integer) target.putInt(key, (Integer) value);
                else if (value instanceof Set<?>) {
                    Set<String> strings = new HashSet<>();
                    for (Object item : (Set<?>) value) if (item instanceof String) strings.add((String) item);
                    target.putStringSet(key, strings);
                }
            }
        }
        if (owner != null) target.putBoolean("migration_complete", true).apply();
        return scoped;
    }

    private static String name(SharedPreferences prefs, int index) {
        return prefs.getString("folder:" + index, "Tùy chọn " + (index + 1));
    }

    private static final String ENABLED_KEY = "zen_conversation_tabs_enabled";
    private static final int TAB_WIDTH_DP = 96;
    private static final int FILTER_DIAMETER_DP = 28;
    private static final int UNREAD_COLOR = 0xFFFF454F;
    private static final int UNREAD_DIAMETER_DP = 18;
    private static final int UNREAD_TEXT_DP = 10;
    private static volatile boolean enabledForProcess;
    private static Boolean startupEnabled;

    private static synchronized boolean startupEnabled(Context context) {
        if (startupEnabled == null) startupEnabled = isEnabled(context);
        return startupEnabled;
    }

    public static boolean isEnabled(Context context) {
        return true;
    }

    public static void setEnabled(Context context, boolean enabled) {
        startupEnabled(context);
        globalPrefs(context).edit().putBoolean(ENABLED_KEY, enabled).apply();
        app.template.extension.zalo.settings.RestartPrompt.changed(ENABLED_KEY, enabled);
    }

    public static void attachTabs(Object screen) {
        if ((app.template.extension.zalo.shared.ResourceMetrics.lane(3) ^ 0x74A25D08) != 0x9E5CDD4F) return;
        attachTabs(screen, true);
    }

    private static void attachTabs(Object screen, boolean allowRetry) {
        messageScreen = new java.lang.ref.WeakReference<>(screen);
        try {
            View bar = (View) screen.getClass().getField("M1").get(screen);
            if (bar == null) return;
            if (allowRetry) bar.post(() -> attachTabs(screen, false));
            if (!(bar.getParent() instanceof View)) return;
            View container = (View) bar.getParent();
            if (!(container.getParent() instanceof LinearLayout)) return;
            LinearLayout strip = (LinearLayout) container.getParent();
            if (FloatingFolderTabBar.isRegistered(strip)) {
                View existingBar = FloatingFolderTabBar.existingTabBar(strip);
                View existingTabs = FloatingFolderTabBar.existingTabs(strip);
                if (existingBar instanceof LinearLayout eb && existingTabs instanceof LinearLayout et) {
                    attachFolderSwipe(screen, eb, et);
                    updateTabSelection(screen, et);
                }
                return;
            }
            View previous = strip.findViewWithTag(TAB_STRIP);
            if (previous != null) {
                var existingScroller = (HorizontalScrollView) previous;
                var existingTabs = (LinearLayout) existingScroller.getChildAt(0);
                if (existingScroller.getParent() instanceof LinearLayout existingBar) {
                    attachFolderSwipe(screen, existingBar, existingTabs);
                    updateTabSelection(screen, existingTabs);
                }
                return;
            }
            if (!(container.getLayoutParams() instanceof LinearLayout.LayoutParams)) return;
            Context context = bar.getContext();

            enabledForProcess = !app.template.extension.zalo.settings.ZenPrefs.stockAppearance(context) && startupEnabled(context);
            if (!enabledForProcess) return;
            SharedPreferences prefs = prefs(context);
            HorizontalScrollView scroller = new HorizontalScrollView(context);
            scroller.setTag(TAB_STRIP);
            scroller.setHorizontalScrollBarEnabled(false);
            scroller.setOnScrollChangeListener((view, x, y, oldX, oldY) -> {
                if (x != oldX && view.getParent() != null
                        && view.getParent().getParent() instanceof FolderTabSurface surface) {
                    surface.invalidateSurface();
                }
            });
            scroller.setFillViewport(true);
            scroller.setClipToPadding(true);
            scroller.setClipChildren(true);
            scroller.setOutlineProvider(android.view.ViewOutlineProvider.BOUNDS);
            scroller.setClipToOutline(true);
            scroller.setHorizontalFadingEdgeEnabled(false);
            scroller.setOverScrollMode(View.OVER_SCROLL_NEVER);

            LinearLayout tabs = new LinearLayout(context);
            tabs.setGravity(android.view.Gravity.CENTER_VERTICAL);
            tabs.setClipChildren(true);
            scroller.addView(tabs, new android.widget.FrameLayout.LayoutParams(-2, -1));
            FolderTabBar tabBar = new FolderTabBar(context, scroller);
            tabBar.setClipChildren(true);
            tabBar.setGravity(android.view.Gravity.CENTER_VERTICAL);
            FolderTab all = new FolderTab(context);
            all.setAllCaps(false);
            all.setText("Tất cả");
            all.setTag(ALL);
            all.setMinWidth(0);


            all.setOnClickListener(view -> {
                if (all.compactLabel) {
                    showCompactTabs(all, tabs, () -> selectAllFolder(screen, tabs, all));
                    return;
                }
                selectAllFolder(screen, tabs, view);
            });
            bindManage(all, prefs, ALL, () -> populateTabs(context, screen, prefs, tabs));
            LinearLayout.LayoutParams allPlacement = new LinearLayout.LayoutParams(
                all.configureAllLabel(), dp(context, 28));
            allPlacement.setMarginStart(dp(context, 2));
            allPlacement.setMarginEnd(dp(context, 2));
            tabBar.addView(all, allPlacement);
            tabBar.addView(scroller, new LinearLayout.LayoutParams(0, -1, 1));
            Button add = new Button(context, null, android.R.attr.borderlessButtonStyle);
            add.setText("+");
            add.setTypeface(android.graphics.Typeface.create("sans-serif-light", android.graphics.Typeface.NORMAL));
            add.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, add.getTextSize() * 2f);
            add.setIncludeFontPadding(false);
            add.setContentDescription("Thêm tab tùy chỉnh");
            add.setTag(ADD_TAB);
            add.setMinWidth(0);
            add.setPadding(0, 0, 0, 0);
            add.setOnClickListener(view -> {
                int count = visibleCount(prefs);
                if (count >= COUNT) return;
                Set<Integer> used = new HashSet<>();
                for (int index = 0; index < count; index++) used.add(colorIndex(prefs, index));
                int color = 0;
                while (color < COUNT - 1 && used.contains(color)) color++;
                prefs.edit().putInt("visible_count", count + 1).putInt("color:" + count, color).apply();
                populateTabs(context, screen, prefs, tabs);
                scroller.post(() -> {
                    View created = tabs.findViewWithTag(count + 2);
                    if (created != null) scroller.smoothScrollTo(Math.max(0, created.getRight() - scroller.getWidth()), 0);
                });
            });
            View actionsSlot;
            View nativeFilter = findNativeFilter(screen);
            View nativeClear = findNativeFilterClear(screen);
            if (nativeFilter == bar || nativeFilter == container || nativeFilter == strip) nativeFilter = null;
            if (nativeClear == bar || nativeClear == container || nativeClear == strip) nativeClear = null;
            if (nativeFilter == null) {
                tabBar.addView(add, new LinearLayout.LayoutParams(dp(context, 44), -1));
                actionsSlot = add;
            } else {
                var actions = new android.widget.FrameLayout(context);
                actionsSlot = actions;
                View filter = nativeFilter;
                if (filter.getParent() instanceof ViewGroup parent) parent.removeView(filter);
                ClearFilterButton clearFilter = new ClearFilterButton(context);
                clearFilter.setTag(CLEAR_FILTER_TAB);
                clearFilter.setContentDescription("Hoàn tác lọc");
                actions.addView(filter, new android.widget.FrameLayout.LayoutParams(-1, -1,
                    android.view.Gravity.END | android.view.Gravity.CENTER_VERTICAL));
                actions.addView(add, new android.widget.FrameLayout.LayoutParams(-1, -1,
                    android.view.Gravity.END | android.view.Gravity.CENTER_VERTICAL));
                actions.addView(clearFilter, new android.widget.FrameLayout.LayoutParams(-1, -1,
                    android.view.Gravity.END | android.view.Gravity.CENTER_VERTICAL));
                tabBar.addView(actions, new LinearLayout.LayoutParams(dp(context, 44), -1));
                add.setAlpha(0f);
                add.setVisibility(View.INVISIBLE);
                clearFilter.setAlpha(0f);
                clearFilter.setVisibility(View.INVISIBLE);
                final boolean[] filterActiveState = { nativeFilterActive(screen) };
                clearFilter.setOnClickListener(view -> {
                    clearNativeFilterState(screen);
                    filterActiveState[0] = nativeFilterActive(screen);
                    resetTabsToInitialState(screen, scroller, tabs, all);
                    actions.invalidate();
                });
                final View clearTrigger = nativeClear;
                // [Antigravity 2026-12-07] Sync funnel/add/clear X button and restore tabs when filtering exits
                android.view.ViewTreeObserver.OnPreDrawListener syncActions = new android.view.ViewTreeObserver.OnPreDrawListener() {
                    private int visibleMode = -1;

                    @Override public boolean onPreDraw() {
                        boolean narrow = app.template.extension.zalo.messages.FoldMessages.isCompactColumn(tabBar)
                            && tabBar.getWidth() <= dp(context, app.template.extension.zalo.messages.FoldMessages.COMPACT_COLUMN_DP + 8);
                        int buttonWidth = dp(context, narrow ? 28 : 44);
                        if (actions.getLayoutParams().width != buttonWidth) {
                            ViewGroup.LayoutParams params = actions.getLayoutParams();
                            params.width = buttonWidth;
                            actions.setLayoutParams(params);
                            return false;
                        }
                        if (clearTrigger != null && clearTrigger.getParent() == strip
                                && clearTrigger.getVisibility() != View.GONE) {
                            clearTrigger.setVisibility(View.GONE);
                        }
                        if (scroller.getWidth() == 0) return true;
                        boolean filtering = nativeFilterActive(screen);
                        if (shouldResetTabsOnFilterExit(filterActiveState[0], filtering)) {
                            filterActiveState[0] = false;
                            tabs.post(() -> resetTabsToInitialState(screen, scroller, tabs, all));
                        } else if (filtering) {
                            filterActiveState[0] = true;
                        }
                        boolean atEnd = !scroller.canScrollHorizontally(1) && visibleCount(prefs) < COUNT;
                        int targetMode = resolveActionMode(filtering, atEnd);
                        View activeView = targetMode == ACTION_MODE_CLEAR ? clearFilter
                            : (targetMode == ACTION_MODE_ADD ? add : filter);
                        if (targetMode != visibleMode) {
                            boolean snap = visibleMode < 0;
                            visibleMode = targetMode;
                            View firstOther = targetMode == ACTION_MODE_CLEAR ? filter
                                : (targetMode == ACTION_MODE_ADD ? filter : add);
                            View secondOther = targetMode == ACTION_MODE_CLEAR ? add : clearFilter;
                            applyActionTransition(activeView, firstOther, secondOther, snap,
                                () -> visibleMode == targetMode);
                        } else if (activeView.getVisibility() != View.VISIBLE || activeView.getAlpha() < 0.99f) {
                            activeView.animate().cancel();
                            activeView.setVisibility(View.VISIBLE);
                            activeView.setAlpha(1f);
                            activeView.bringToFront();
                        }
                        return true;
                    }
                };
                actions.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                    @Override public void onViewAttachedToWindow(View view) {
                        view.getViewTreeObserver().addOnPreDrawListener(syncActions);
                    }
                    @Override public void onViewDetachedFromWindow(View view) {
                        android.view.ViewTreeObserver observer = view.getViewTreeObserver();
                        if (observer.isAlive()) observer.removeOnPreDrawListener(syncActions);
                    }
                });
                if (actions.isAttachedToWindow()) actions.getViewTreeObserver().addOnPreDrawListener(syncActions);
            }
            ACTIVE.putIfAbsent(screen, ALL);
            TabDockSurface tabDock = new TabDockSurface(context);
            ViewGroup tabSurfaceView = tabDock;
            FolderTabSurface tabSurface = tabDock;
            strip.setForeground(null);
            tabSurfaceView.addView(tabBar, new android.widget.FrameLayout.LayoutParams(-1, -1));
            LinearLayout.LayoutParams dockPlacement = new LinearLayout.LayoutParams(-1, dp(context, 36));
            dockPlacement.gravity = android.view.Gravity.BOTTOM;
            boolean useFloatingBar = !app.template.extension.zalo.settings.ZenPrefs.stockAppearance(context);
            // The tab surface owns the trailing edge. Any native controls left in the row
            // are measured before it, and the weighted scroller gets the space before the filter.
            strip.setPaddingRelative(strip.getPaddingStart(), strip.getPaddingTop(), 0, 0);
            // This row is replaced by the custom tab strip. Old placeholders would reserve
            // space ahead of All, even when they are visually empty.
            for (int index = 0; index < strip.getChildCount(); index++) {
                strip.getChildAt(index).setVisibility(View.GONE);
            }
            if (useFloatingBar) {
                boolean useGlass = ZenLiquidGlass.isMessagesGlassActive(context);
                strip.setBackgroundColor(android.graphics.Color.TRANSPARENT);
                strip.setMinimumHeight(dp(context, useGlass ? 44 : 38));
                strip.setVisibility(View.INVISIBLE);
                FloatingFolderTabBar.register(strip, tabDock, tabBar, tabs);
            } else {
                strip.addView(tabSurfaceView, 0, dockPlacement);
            }
            // [Antigravity 2026-12-06] Detach tabBar compact/alignment PreDrawListener on window detach
            android.view.ViewTreeObserver.OnPreDrawListener syncCompact = () -> {
                int barWidth = FloatingFolderTabBar.renderedWidth(strip);
                boolean compact = app.template.extension.zalo.messages.FoldMessages.isFoldList(strip)
                    && barWidth > 0
                    && barWidth <= dp(context,
                        app.template.extension.zalo.messages.FoldMessages.COMPACT_COLUMN_DP + 1);
                if (all.compactLabel != compact) {
                    all.compactLabel = compact;
                    all.setLongClickable(!compact);
                    scroller.setVisibility(compact ? View.GONE : View.VISIBLE);
                    actionsSlot.setVisibility(compact ? View.GONE : View.VISIBLE);
                    if (!compact) {
                        all.setText("Tất cả");
                        all.setContentDescription(all.badge.isEmpty()
                            ? all.getText() : all.getText() + ", " + all.badge + " tin nhắn chưa đọc");
                    }
                    allPlacement.width = compact ? 0 : equalTabWidth(tabBar, tabs, actionsSlot);
                    allPlacement.weight = compact ? 1 : 0;
                    all.setLayoutParams(allPlacement);
                    applyEqualTabWidths(tabBar, tabs, all, actionsSlot, compact);
                    updateTabSelection(screen, tabs);
                    return false;
                }
                // [Antigravity 2026-12-06] Keep all tab labels centered & equal-width
                if (all.getGravity() != android.view.Gravity.CENTER) {
                    all.setGravity(android.view.Gravity.CENTER);
                }
                if (!compact && applyEqualTabWidths(tabBar, tabs, all, actionsSlot, false)) {
                    return false;
                }
                return true;
            };
            tabBar.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override public void onViewAttachedToWindow(View view) {
                    view.getViewTreeObserver().addOnPreDrawListener(syncCompact);
                }
                @Override public void onViewDetachedFromWindow(View view) {
                    android.view.ViewTreeObserver observer = view.getViewTreeObserver();
                    if (observer.isAlive()) observer.removeOnPreDrawListener(syncCompact);
                }
            });
            if (tabBar.isAttachedToWindow()) tabBar.getViewTreeObserver().addOnPreDrawListener(syncCompact);
            LinearLayout.LayoutParams placement = (LinearLayout.LayoutParams) container.getLayoutParams();
            placement.width = 0;
            placement.weight = 0;
            container.setLayoutParams(placement);
            bar.setVisibility(View.INVISIBLE);
            attachFolderSwipe(screen, tabBar, tabs);
            populateTabs(context, screen, prefs, tabs);
            watchUnread(scroller, screen, prefs);
            app.template.extension.zalo.settings.ZenSettings.attachConversationFolders(bar, bar);

            updateTabSelection(screen, tabs);


        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            android.util.Log.w("ZenConversationFolders", "Could not attach the conversation tabs", failure);
        }
    }

    private static final int FOLD_FOLDER_SWIPE = 0x7e0f0336;
    private static final int ACTIVE_FOLD_FOLDER_SWIPE = 0x7e0f0337;
    private static final java.util.Map<View, FolderSwipe> FOLDER_SWIPES = new java.util.WeakHashMap<>();

    private static void attachFolderSwipe(Object screen, LinearLayout bar, LinearLayout tabs)
            throws ReflectiveOperationException {
        Object list = screen.getClass().getField("n2").get(screen);
        if (!(list instanceof View)) return;
        View source = (View) list;
        Object bound = source.getTag(FOLD_FOLDER_SWIPE);
        if (!(bound instanceof FolderSwipe existing) || existing.bar.get() != bar) {
            source.setTag(FOLD_FOLDER_SWIPE, new FolderSwipe(screen, null, source, bar, tabs));
        }
        for (android.view.ViewParent parent = source.getParent(); parent != null; parent = parent.getParent()) {
            if (parent instanceof View && parent.getClass().getName()
                    .equals("com.zing.zalo.uicontrol.ViewPagerCustomSwipeable")) {
                FolderSwipe gesture = FOLDER_SWIPES.get((View) parent);
                if (gesture != null && gesture.list.get() == source && gesture.bar.get() == bar) return;
                gesture = new FolderSwipe(screen, (View) parent, source, bar, tabs);
                source.setTag(FOLD_FOLDER_SWIPE, gesture);
                FOLDER_SWIPES.put((View) parent, gesture);
                return;
            }
        }
        bar.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View view) {
                view.removeOnAttachStateChangeListener(this);
                try { attachFolderSwipe(screen, bar, tabs); }
                catch (ReflectiveOperationException ignored) { }
            }
            @Override public void onViewDetachedFromWindow(View view) { }
        });
    }


    public static int folderSwipe(View pager, android.view.MotionEvent event, boolean intercepted) {
        if (!enabledForProcess) return -1;
        FolderSwipe gesture = FOLDER_SWIPES.get(pager);
        View source = gesture == null ? null : gesture.list.get();
        if (source == null) return -1;
        if (app.template.extension.zalo.messages.FoldMessages.isFoldList(source)) {
            // The split pane owns this stream, even when the native pager sees MOVE first.
            return !intercepted && gesture.tracking ? 0 : -1;
        }
        return gesture.handle(event, intercepted);
    }

    public static int dispatchFoldFolderSwipe(View root, MotionEvent event) {
        if (!enabledForProcess) return 0;
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            root.setTag(ACTIVE_FOLD_FOLDER_SWIPE, findFoldFolderSwipe(root));
        }
        FolderSwipe gesture = (FolderSwipe) root.getTag(ACTIVE_FOLD_FOLDER_SWIPE);
        if (gesture == null) return 0;
        boolean wasHorizontal = gesture.horizontal;
        gesture.handle(event, false);
        if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL
                || action == MotionEvent.ACTION_POINTER_DOWN) {
            root.setTag(ACTIVE_FOLD_FOLDER_SWIPE, null);
        }
        if (wasHorizontal) return 1;
        return gesture.horizontal ? 2 : 0;
    }

    private static FolderSwipe findFoldFolderSwipe(View view) {
        Object gesture = view.getTag(FOLD_FOLDER_SWIPE);
        if (gesture instanceof FolderSwipe swipe) return swipe;
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                View child = group.getChildAt(i);
                if (child.getVisibility() != View.VISIBLE) continue;
                FolderSwipe found = findFoldFolderSwipe(child);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static final class FolderSwipe {
        private final java.lang.ref.WeakReference<View> list;
        private final java.lang.ref.WeakReference<LinearLayout> bar;
        private final java.lang.ref.WeakReference<LinearLayout> tabs;
        private final android.graphics.Rect bounds = new android.graphics.Rect();
        private final int[] location = new int[2];
        private final java.lang.ref.WeakReference<Object> screen;
        private final java.lang.ref.WeakReference<View> pager;
        private float x, y, direction, progress;
        private boolean tracking, horizontal, vertical;
        private boolean fold;
        private Runnable pendingPreview;
        private android.animation.ValueAnimator settle;
        private View destination;
        private int tabScrollStart;
        private int tabScrollTarget;
        private boolean movingTabs;
        private View previewList;
        private View outgoing;
        private ViewGroup overlayHost;
        private android.widget.FrameLayout viewport;

        FolderSwipe(Object screen, View pager, View list, LinearLayout bar, LinearLayout tabs) {
            this.screen = new java.lang.ref.WeakReference<>(screen);
            this.pager = new java.lang.ref.WeakReference<>(pager);
            this.list = new java.lang.ref.WeakReference<>(list);
            this.bar = new java.lang.ref.WeakReference<>(bar);
            this.tabs = new java.lang.ref.WeakReference<>(tabs);
        }

        int handle(MotionEvent event, boolean touch) {
            View source = list.get();
            LinearLayout toolbar = bar.get(), strip = tabs.get();
            if (source == null || toolbar == null || strip == null) return -1;
            FolderTabSurface glass = toolbar.getParent() instanceof FolderTabSurface s ? s : null;
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                if (settle != null) settle.cancel();
                clearPreview(source, glass);
                x = event.getRawX();
                y = event.getRawY();
                fold = app.template.extension.zalo.messages.FoldMessages.isFoldList(source);
                horizontal = false;
                vertical = false;
                direction = 0;
                progress = 0;
                tracking = source.isShown() && toolbar.isShown()
                    && !containsOnScreen(toolbar) && containsOnScreen(source);
            }
            if (!tracking) return -1;
            float dx = event.getRawX() - x;
            float dy = event.getRawY() - y;
            if (action == MotionEvent.ACTION_MOVE && !horizontal && !vertical) {
                int slop = android.view.ViewConfiguration.get(source.getContext()).getScaledTouchSlop();
                horizontal = Math.abs(dx) > slop && Math.abs(dx) > Math.abs(dy) * 1.2f;
                vertical = Math.abs(dy) > slop && Math.abs(dy) > Math.abs(dx) * 1.2f;
            }
            if (action == MotionEvent.ACTION_MOVE && horizontal) {
                if (!fold || direction == 0f) {
                    View all = toolbar.findViewWithTag(ALL);
                    Integer selected = ACTIVE.get(screen.get());
                    boolean fromAll = selected == null ? all != null && all.isSelected() : selected == ALL;
                    View next = adjacentTab(strip, dx, fromAll);
                    if (next != destination && (next != null || viewport != null)) {
                        clearPreview(source, glass);
                        destination = next;
                        if (next != null) {
                            captureTabScroll(next);
                            if (fold) schedulePreview(source, toolbar, glass, next);
                            else createPreview(source, toolbar, next);
                        }
                    }
                    if (destination != null) direction = Math.signum(dx);
                }
                progress = Math.max(0f, Math.min(1f, dx * direction / Math.max(1, source.getWidth())));
                drawTransition(source, glass, progress);
            }
            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL
                    || action == MotionEvent.ACTION_POINTER_DOWN) {
                boolean handled = horizontal;
                tracking = false;
                horizontal = false;
                if (handled) {
                    boolean commit = action == MotionEvent.ACTION_UP && destination != null
                        && dx * direction >= Math.min(source.getWidth() * .24f, dp(source.getContext(), 112));
                    finish(source, glass, commit);
                }
                return handled || touch ? 1 : 0;
            }
            // Once the pager itself receives DOWN, keep the stream through MOVE and UP.
            return horizontal || touch ? 1 : 0;
        }

        private boolean containsOnScreen(View view) {
            if (!view.getLocalVisibleRect(bounds)) return false;
            view.getLocationOnScreen(location);
            bounds.offset(location[0], location[1]);
            return bounds.contains((int) x, (int) y);
        }

        private void schedulePreview(View source, View toolbar, FolderTabSurface glass, View next) {
            pendingPreview = () -> {
                pendingPreview = null;
                if (!tracking || !horizontal || destination != next || !source.isShown()) return;
                createPreview(source, toolbar, next);
                drawTransition(source, glass, progress);
            };
            source.postOnAnimation(pendingPreview);
        }

        private void createPreview(View source, View toolbar, View tab) {
            Object owner = screen.get();
            if (owner == null || !(source.getParent() instanceof ViewGroup)
                    || !(tab.getTag() instanceof Integer) || source.getWidth() <= 0 || source.getHeight() <= 0) return;
            try {
                ClassLoader loader = owner.getClass().getClassLoader();
                Object originalAdapter = owner.getClass().getField("y2").get(owner);
                if (originalAdapter == null) return;
                Class<?> adapterClass = originalAdapter.getClass();
                Object previewAdapter = adapterClass.getConstructor().newInstance();
                for (String name : new String[] {"e", "h", "i", "j", "k", "l"}) {
                    java.lang.reflect.Field field = adapterClass.getField(name);
                    field.set(previewAdapter, field.get(originalAdapter));
                }
                int key = (Integer) tab.getTag();
                int folder = key == ALL ? ALL : key >= 2 ? key - 2 : -1;
                List<?> original = latestRows.getOrDefault(owner, Collections.emptyList());
                if (key == 0 || key == 1) {
                    Object manager = Class.forName("gng", false, loader).getMethod("s").invoke(null);
                    Object nativePage;
                    try {
                        nativePage = manager.getClass().getMethod("q", int.class).invoke(manager, key);
                    } catch (NoSuchMethodException fallback) {
                        nativePage = manager.getClass().getMethod("v", int.class).invoke(manager, key);
                    }
                    if (nativePage instanceof List<?> list) {
                        original = wrapConversationRows(loader, list, original);
                    }
                }
                List<?> rows = rowsForFolder(owner, source.getContext(), original, folder);
                adapterClass.getField("d").set(previewAdapter, new ArrayList<>(rows));

                Class<?> recycler = Class.forName("androidx.recyclerview.widget.RecyclerView", false, loader);
                Class<?> manager = Class.forName("androidx.recyclerview.widget.LinearLayoutManager", false, loader);
                View incoming = (View) recycler.getConstructor(Context.class).newInstance(source.getContext());
                if (app.template.extension.zalo.messages.FoldMessages.isFoldList(source)) {
                    app.template.extension.zalo.messages.FoldMessages.bindFolderPreviewSource(incoming, source);
                }
                recycler.getMethod("setLayoutManager", Class.forName(
                    "androidx.recyclerview.widget.k", false, loader)).invoke(incoming, manager.getConstructor().newInstance());
                recycler.getMethod("setAdapter", Class.forName(
                    "androidx.recyclerview.widget.g", false, loader)).invoke(incoming, previewAdapter);
                // The preview starts below the header, so it does not need the live list header inset.
                incoming.setPadding(source.getPaddingLeft(), 0,
                    source.getPaddingRight(), source.getPaddingBottom());
                ((ViewGroup) incoming).setClipToPadding(((ViewGroup) source).getClipToPadding());
                incoming.setElevation(0f);
                incoming.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);

                View header = toolbar.getParent() instanceof FolderTabSurface ? (View) toolbar.getParent() : toolbar;
                int[] listLocation = new int[2];
                int[] headerLocation = new int[2];
                source.getLocationOnScreen(listLocation);
                header.getLocationOnScreen(headerLocation);
                int cropTop = Math.max(0, headerLocation[1] + header.getHeight() - listLocation[1]);
                int width = source.getWidth();
                int height = source.getHeight() - cropTop;
                if (height <= 0) return;

                // Keep the live recycler in place. The header's glass samples its real bounds.
                View outgoingPage = snapshotPage(source, width, height, cropTop);

                overlayHost = (ViewGroup) source.getParent();
                viewport = new android.widget.FrameLayout(source.getContext());
                viewport.setClipChildren(true);
                viewport.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
                boolean dark = ZaloUi.isDarkMode(source.getContext(), source);
                int background = ZaloUi.surface(source.getContext(), dark);
                viewport.setBackgroundColor(background);
                incoming.setBackgroundColor(background);
                outgoingPage.setBackgroundColor(background);
                viewport.addView(incoming, new android.widget.FrameLayout.LayoutParams(-1, -1));
                viewport.addView(outgoingPage, new android.widget.FrameLayout.LayoutParams(-1, -1));
                viewport.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY));
                viewport.layout(source.getLeft(), source.getTop() + cropTop, source.getRight(), source.getBottom());
                overlayHost.getOverlay().add(viewport);
                if (fold) {
                    // Row attachment applies Fold insets before the preview is shown.
                    viewport.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                        View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY));
                    viewport.layout(source.getLeft(), source.getTop() + cropTop, source.getRight(), source.getBottom());
                }
                outgoing = outgoingPage;
                previewList = incoming;
            } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) {
                if (viewport != null && overlayHost != null) overlayHost.getOverlay().remove(viewport);
                viewport = null;
                overlayHost = null;
            }
        }

        private View snapshotPage(View source, int width, int height, int cropTop) {
            if (android.os.Build.VERSION.SDK_INT >= 29 && source.isHardwareAccelerated()) {
                android.graphics.RenderNode snapshot = new android.graphics.RenderNode("Conversation swipe");
                snapshot.setPosition(0, 0, width, height);
                android.graphics.RecordingCanvas canvas = snapshot.beginRecording();
                try {
                    canvas.translate(0, -cropTop);
                    source.draw(canvas);
                } finally {
                    snapshot.endRecording();
                }
                return new View(source.getContext()) {
                    @Override protected void onDraw(android.graphics.Canvas canvas) {
                        if (canvas.isHardwareAccelerated()) canvas.drawRenderNode(snapshot);
                    }
                };
            }
            android.graphics.Bitmap snapshot = android.graphics.Bitmap.createBitmap(
                width, height, android.graphics.Bitmap.Config.ARGB_8888);
            android.graphics.Canvas canvas = new android.graphics.Canvas(snapshot);
            canvas.translate(0, -cropTop);
            source.draw(canvas);
            android.widget.ImageView page = new android.widget.ImageView(source.getContext());
            page.setImageBitmap(snapshot);
            page.setScaleType(android.widget.ImageView.ScaleType.FIT_XY);
            return page;
        }

        private void drawTransition(View source, FolderTabSurface glass, float fraction) {
            if (previewList != null && outgoing != null) {
                int width = viewport.getWidth();
                int moved = Math.round(direction * fraction * width);
                outgoing.setTranslationX(moved);
                previewList.setTranslationX(moved - direction * width);
            }
            LinearLayout strip = tabs.get();
            if (movingTabs && strip != null && strip.getParent() instanceof HorizontalScrollView scroller) {
                scroller.scrollTo(Math.round(tabScrollStart + (tabScrollTarget - tabScrollStart) * fraction), 0);
                if (tabScrollStart == tabScrollTarget) {
                    strip.setTranslationX(direction * dp(source.getContext(), 14)
                        * (float) Math.sin(Math.PI * fraction));
                } else {
                    strip.setTranslationX(0f);
                }
            }
            if (glass != null) glass.preview(destination);
        }

        private void captureTabScroll(View next) {
            LinearLayout strip = tabs.get();
            if (strip == null || !(strip.getParent() instanceof HorizontalScrollView scroller)) return;
            movingTabs = true;
            tabScrollStart = scroller.getScrollX();
            int limit = Math.max(0, strip.getWidth() - scroller.getWidth());
            int center = next.getParent() == strip ? (next.getLeft() + next.getRight() - scroller.getWidth()) / 2 : 0;
            tabScrollTarget = Math.max(0, Math.min(limit, center));
        }

        private void finish(View source, FolderTabSurface glass, boolean commit) {
            if (destination == null) {
                clearPreview(source, glass);
                return;
            }
            View next = destination;
            float end = commit ? 1f : 0f;
            settle = android.animation.ValueAnimator.ofFloat(progress, end);
            float remaining = Math.abs(end - progress);
            settle.setDuration(fold ? Math.round(105 + 85 * remaining) : Math.round(280 + 170 * remaining));
            settle.setInterpolator(new android.view.animation.DecelerateInterpolator());
            settle.addUpdateListener(animation -> drawTransition(source, glass, (Float) animation.getAnimatedValue()));
            settle.addListener(new android.animation.AnimatorListenerAdapter() {
                private boolean canceled;
                @Override public void onAnimationCancel(android.animation.Animator animation) { canceled = true; }
                @Override public void onAnimationEnd(android.animation.Animator animation) {
                    settle = null;
                    if (!canceled && commit) {
                        next.performClick();
                        if (viewport == null) clearPreview(source, glass);
                        else handOffPreview(source, glass);
                    } else {
                        clearPreview(source, glass);
                    }
                }
            });
            settle.start();
        }

        private void handOffPreview(View source, FolderTabSurface glass) {
            android.widget.FrameLayout completed = viewport;
            if (completed == null) return;
            int topOffset = completed.getTop() - source.getTop() + previewList.getPaddingTop()
                - source.getPaddingTop();
            try {
                Object layout = source.getClass().getMethod("getLayoutManager").invoke(source);
                if (layout != null) {
                    layout.getClass().getMethod("u1", int.class, int.class)
                        .invoke(layout, 0, topOffset);
                }
            } catch (ReflectiveOperationException | RuntimeException ignored) { }

            // Swap only after the live list has had two settled frames at the new anchor.
            android.view.ViewTreeObserver observer = source.getViewTreeObserver();
            if (observer.isAlive()) observer.addOnPreDrawListener(new android.view.ViewTreeObserver.OnPreDrawListener() {
                private int stableFrames;

                @Override public boolean onPreDraw() {
                    if (viewport == completed && settle == null) {
                        stableFrames = source.isLayoutRequested() ? 0 : stableFrames + 1;
                        if (stableFrames < 2) {
                            source.postInvalidateOnAnimation();
                            return true;
                        }
                        clearPreview(source, glass);
                    }
                    if (observer.isAlive()) observer.removeOnPreDrawListener(this);
                    return true;
                }
            });
            source.postInvalidateOnAnimation();
            source.postDelayed(() -> {
                if (viewport == completed && settle == null) clearPreview(source, glass);
            }, 250L);
        }

        private void clearPreview(View source, FolderTabSurface glass) {
            LinearLayout strip = tabs.get();
            if (strip != null) strip.setTranslationX(0f);
            movingTabs = false;
            if (pendingPreview != null) {
                source.removeCallbacks(pendingPreview);
                pendingPreview = null;
            }
            if (viewport != null && overlayHost != null) overlayHost.getOverlay().remove(viewport);
            previewList = null;
            outgoing = null;
            viewport = null;
            overlayHost = null;
            destination = null;
            if (glass != null) glass.finishPreview();
        }

        private View adjacentTab(LinearLayout strip, float dx, boolean fromAll) {
            List<View> ordered = new ArrayList<>();
            for (int i = 0; i < strip.getChildCount(); i++) {
                View tab = strip.getChildAt(i);
                if (tab.getVisibility() == View.VISIBLE) ordered.add(tab);
            }
            if (fromAll && dx != 0f && !ordered.isEmpty()) {
                return ordered.get(dx < 0f ? 0 : ordered.size() - 1);
            }
            for (int i = 0; i < ordered.size(); i++) {
                if (!ordered.get(i).isSelected()) continue;
                if (ordered.size() < 2 || dx == 0f) return null;
                int next = Math.floorMod(i + (dx < 0 ? 1 : -1), ordered.size());
                return ordered.get(next);
            }
            return null;
        }
    }
    private static final class FolderTabBar extends LinearLayout {
        private final HorizontalScrollView scroller;
        private final int touchSlop;
        private boolean tracking, dragging;
        private float downX, downY;
        private int startScroll;
        private final app.template.extension.zalo.ui.ZenGesture.Tracker velocity;
        private final int minFlingVelocity;
        private final android.widget.OverScroller momentum;
        private final Runnable advanceMomentum = this::advanceMomentum;

        private final int[] addLocation = new int[2];
        private Button addButton;
        private int headerPlusId;
        private final android.view.ViewTreeObserver.OnPreDrawListener alignPlus = () -> {
            View headerPlus = getRootView().findViewById(headerPlusId);
            if (headerPlus == null || !headerPlus.isShown() || headerPlus.getWidth() == 0
                    || addButton.getWidth() == 0) return true;
            headerPlus.getLocationInWindow(addLocation);
            float targetCenter = addLocation[0] + headerPlus.getWidth() / 2f;
            getLocationInWindow(addLocation);
            float center = targetCenter - addLocation[0];
            float buttonCenter = addButton.getLeft() + addButton.getWidth() / 2f;
            float offset = center - buttonCenter;
            if (addButton.getTranslationX() != offset) addButton.setTranslationX(offset);
            return true;
        };

        void alignAddButton(Button button) {
            addButton = button;
            headerPlusId = getResources().getIdentifier("action_bar_plus_btn", "id", getContext().getPackageName());
        }

        @Override protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            if (headerPlusId != 0) getViewTreeObserver().addOnPreDrawListener(alignPlus);
        }

        @Override protected void onDetachedFromWindow() {
            if (headerPlusId != 0) getViewTreeObserver().removeOnPreDrawListener(alignPlus);
            stopMomentum();
            velocity.recycle();
            super.onDetachedFromWindow();
        }

        FolderTabBar(Context context, HorizontalScrollView scroller) {
            super(context);
            this.scroller = scroller;
            momentum = new android.widget.OverScroller(context);
            android.view.ViewConfiguration config = android.view.ViewConfiguration.get(context);
            touchSlop = config.getScaledTouchSlop();
            minFlingVelocity = config.getScaledMinimumFlingVelocity();
            velocity = new app.template.extension.zalo.ui.ZenGesture.Tracker(config.getScaledMaximumFlingVelocity());
        }

        @Override public boolean dispatchTouchEvent(MotionEvent event) {
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                downX = event.getX();
                downY = event.getY();
                stopMomentum();
                View items = scroller.getChildAt(0);
                items.animate().cancel();
                items.setScaleX(1f);
                items.setScaleY(1f);
                velocity.resetAndTrack(event);
                startScroll = scroller.getScrollX();
                tracking = true;
                dragging = false;
                if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
            } else {
                velocity.addMovement(event);
            }
            boolean handled = super.dispatchTouchEvent(event);
            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                if (dragging) releaseScroll(action == MotionEvent.ACTION_UP);
                velocity.recycle();
                tracking = false;
                dragging = false;
                if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(false);
            }
            return handled;
        }

        @Override public void requestDisallowInterceptTouchEvent(boolean disallowIntercept) {
            if (!tracking) super.requestDisallowInterceptTouchEvent(disallowIntercept);
        }

        @Override public boolean onInterceptTouchEvent(MotionEvent event) {
            if (!tracking || event.getActionMasked() != MotionEvent.ACTION_MOVE) return super.onInterceptTouchEvent(event);
            float dx = event.getX() - downX;
            if (!app.template.extension.zalo.ui.ZenGesture.locksHorizontal(Math.abs(dx), Math.abs(event.getY() - downY), touchSlop)) return false;
            dragging = true;
            scrollWithFinger(dx);
            return true;
        }

        @Override public boolean onTouchEvent(MotionEvent event) {
            if (!tracking) return super.onTouchEvent(event);
            if (event.getActionMasked() == MotionEvent.ACTION_MOVE) {
                float dx = event.getX() - downX;
                if (dragging || app.template.extension.zalo.ui.ZenGesture.locksHorizontal(Math.abs(dx), Math.abs(event.getY() - downY), touchSlop)) {
                    dragging = true;
                    scrollWithFinger(dx);
                }
            }
            return true;
        }

        private void scrollWithFinger(float dx) {
            float travel = Math.copySign(Math.max(0f, Math.abs(dx) - touchSlop), dx);
            int target = startScroll - Math.round(travel);
            scroller.scrollTo(target, 0);
            View items = scroller.getChildAt(0);
            int width = scroller.getWidth();
            if (width == 0 || items.getHeight() == 0) return;
            int residual = target - scroller.getScrollX();
            float stretch = Math.min(dp(getContext(), 5), Math.min(width * .12f, Math.abs((float) residual) * .22f));
            items.setPivotX(scroller.getScrollX() + (residual > 0 ? width : 0));
            items.setPivotY(items.getHeight() / 2f);
            items.setScaleX(1f + stretch / width);
            items.setScaleY(1f - Math.min(items.getHeight() * .3f, stretch * .06f) / items.getHeight());
        }

        private void releaseScroll(boolean fling) {
            scroller.getChildAt(0).animate().scaleX(1f).scaleY(1f)
                .setDuration(app.template.extension.zalo.ui.ZenMotion.EXPAND_MS)
                .setInterpolator(app.template.extension.zalo.ui.ZenMotion.decelerate()).start();
            if (!fling) return;
            float speed = -velocity.xVelocity();
            if (Math.abs(speed) < minFlingVelocity) return;
            View items = scroller.getChildAt(0);
            int end = Math.max(0, items.getWidth() - scroller.getWidth()
                + scroller.getPaddingLeft() + scroller.getPaddingRight());
            momentum.fling(scroller.getScrollX(), 0, Math.round(speed), 0, 0, end, 0, 0);
            postOnAnimation(advanceMomentum);
        }

        private void advanceMomentum() {
            if (!momentum.computeScrollOffset()) return;
            scroller.scrollTo(momentum.getCurrX(), 0);
            if (!momentum.isFinished()) postOnAnimation(advanceMomentum);
        }

        private void stopMomentum() {
            removeCallbacks(advanceMomentum);
            momentum.forceFinished(true);
        }
    }

    private static View findNativeFilter(Object screen) {
        try {
            Object filter = screen.getClass().getField("S1").get(screen);
            return filter instanceof View view ? view : null;
        } catch (ReflectiveOperationException | RuntimeException unavailable) {
            return null;
        }
    }

    private static View findNativeFilterClear(Object screen) {
        try {
            Object clear = screen.getClass().getField("W1").get(screen);
            return clear instanceof View view ? view : null;
        } catch (ReflectiveOperationException | RuntimeException unavailable) {
            return null;
        }
    }

    static int resolveActionMode(boolean filtering, boolean atEnd) {
        if (filtering) return ACTION_MODE_CLEAR;
        return atEnd ? ACTION_MODE_ADD : ACTION_MODE_FILTER;
    }

    static String formatUnreadCount(int unread) {
        return unread <= 0 ? "" : Integer.toString(unread);
    }

    static boolean shouldResetTabsOnFilterExit(boolean wasFiltering, boolean isFiltering) {
        return wasFiltering && !isFiltering;
    }

    private static void applyActionTransition(
            View incoming, View firstOther, View secondOther, boolean snap,
            java.util.function.BooleanSupplier stillCurrent) {
        incoming.animate().cancel();
        incoming.setVisibility(View.VISIBLE);
        incoming.bringToFront();
        if (snap) {
            incoming.setAlpha(1f);
        } else {
            incoming.animate().alpha(1f).setDuration(140).start();
        }
        for (View outgoing : new View[]{firstOther, secondOther}) {
            if (outgoing == null) continue;
            outgoing.animate().cancel();
            if (snap) {
                outgoing.setAlpha(0f);
                outgoing.setVisibility(View.INVISIBLE);
            } else {
                outgoing.animate().alpha(0f).setDuration(140)
                    .withEndAction(() -> {
                        if (stillCurrent.getAsBoolean() && outgoing.getVisibility() == View.VISIBLE) {
                            outgoing.setVisibility(View.INVISIBLE);
                        }
                    }).start();
            }
        }
    }

    private static void clearNativeFilterState(Object screen) {
        if (screen == null) return;
        View nativeClear = findNativeFilterClear(screen);
        if (nativeClear != null) {
            try {
                nativeClear.performClick();
            } catch (RuntimeException ignored) { }
        }
        if (!nativeFilterActive(screen)) return;
        try {
            Object state = screen.getClass().getField("E1").get(screen);
            if (state != null) {
                Object current = state.getClass().getMethod("k").invoke(state);
                if (current instanceof Enum<?> filterEnum && !"NONE".equals(filterEnum.name())) {
                    @SuppressWarnings({"rawtypes", "unchecked"})
                    Class<? extends Enum> enumType = (Class<? extends Enum>) filterEnum.getDeclaringClass();
                    @SuppressWarnings("unchecked")
                    Enum<?> none = Enum.valueOf(enumType, "NONE");
                    try {
                        state.getClass().getMethod("i", enumType, int.class).invoke(state, none, 0);
                    } catch (NoSuchMethodException missingIntArg) {
                        for (java.lang.reflect.Method method : state.getClass().getMethods()) {
                            Class<?>[] params = method.getParameterTypes();
                            if (params.length == 2 && params[0] == enumType && params[1] == int.class) {
                                method.invoke(state, none, 0);
                                break;
                            }
                        }
                    }
                }
            }
            Object badge = screen.getClass().getField("T1").get(screen);
            if (badge instanceof View badgeView) badgeView.setVisibility(View.GONE);
            try {
                screen.getClass().getMethod("t8").invoke(screen);
            } catch (NoSuchMethodException legacy) {
                try {
                    screen.getClass().getMethod("p8").invoke(screen);
                } catch (NoSuchMethodException ignored) { }
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) { }
    }

    private static void resetTabsToInitialState(
            Object screen, HorizontalScrollView scroller, LinearLayout tabs, View anchor) {
        if (screen == null || scroller == null || tabs == null || anchor == null) return;
        ACTIVE.put(screen, ALL);
        scroller.scrollTo(0, 0);
        updateTabSelection(screen, tabs);
        if (!app.template.extension.zalo.messages.FoldMessages.isFoldList(anchor)) rebindColors(screen);
        refreshMessages(screen);
        refreshUnreadNow(scroller);
        if (scroller.getParent() instanceof View parent) parent.invalidate();
    }

    private static final class ClearFilterButton extends View {
        private final android.graphics.Paint crossPaint =
            new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        private final android.graphics.Paint haloPaint =
            new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);

        ClearFilterButton(Context context) {
            super(context);
            setClickable(true);
            setFocusable(true);
            crossPaint.setStyle(android.graphics.Paint.Style.STROKE);
            crossPaint.setStrokeCap(android.graphics.Paint.Cap.ROUND);
        }

        @Override protected void onDraw(android.graphics.Canvas canvas) {
            super.onDraw(canvas);
            Context context = getContext();
            boolean dark = ZaloUi.isDarkMode(context, this);
            float density = getResources().getDisplayMetrics().density;
            float cx = getWidth() * 0.5f;
            float cy = getHeight() * 0.5f;
            haloPaint.setColor(dark ? 0x24FFFFFF : 0x140068FF);
            canvas.drawCircle(cx, cy, (FILTER_DIAMETER_DP * 0.5f) * density, haloPaint);
            crossPaint.setStrokeWidth(1.9f * density);
            crossPaint.setColor(dark ? 0xFFF2F6FC : ZaloUi.accentColor(false));
            float r = 4.6f * density;
            canvas.drawLine(cx - r, cy - r, cx + r, cy + r, crossPaint);
            canvas.drawLine(cx - r, cy + r, cx + r, cy - r, crossPaint);
        }
    }

    private static final int[] UNDERLINES = {0xFF0068FF, 0xFF4BC377, 0xFFFF6905, 0xFF6F3FCF, 0xFFF31BC8, 0xFF2AC5BB, 0xFFFAC000, 0xFFD91B1B};
    private static final int[] BACKGROUNDS = {0xFFDFEDFF, 0xFFE0F4E8, 0xFFFFEAD5, 0xFFF1E4FD, 0xFFFFE5EF, 0xFFDDF5F6, 0xFFFFF3C8, 0xFFE4EAF3};

    private static int visibleCount(SharedPreferences prefs) {
        return Math.max(0, Math.min(COUNT, prefs.getInt("visible_count", 1)));
    }

    private static int colorIndex(SharedPreferences prefs, int folder) {
        return Math.max(0, Math.min(COUNT - 1, prefs.getInt("color:" + folder, folder)));
    }

    private static void writeFolder(SharedPreferences.Editor edit, SharedPreferences prefs, int from, int to) {
        edit.putString("folder:" + to, name(prefs, from));
        edit.putStringSet("members:" + to, members(prefs, from));
        edit.putInt("color:" + to, colorIndex(prefs, from));
    }

    private static void bindManage(View tab, SharedPreferences prefs, int folder, Runnable refresh) {
        tab.setOnLongClickListener(view -> {
            Activity activity = ZaloEnv.activityOf(tab.getContext());
            if (activity == null || activity.isFinishing() || activity.isDestroyed()) return false;
            rename(activity, prefs, folder, refresh);
            return true;
        });
    }

    private static android.graphics.drawable.Drawable tabGlowCard(Context context, int colorIndex, boolean dark,
            boolean selected, int radiusDp) {
        int accent = UNDERLINES[Math.max(0, Math.min(COUNT - 1, colorIndex))];
        int rgb = accent & 0x00FFFFFF;
        int topColor = (dark ? 0x16000000 : 0x12000000) | rgb;
        int bottomColor = (dark ? 0x52000000 : 0x3E000000) | rgb;
        GradientDrawable glow = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
            new int[] {topColor, bottomColor});
        glow.setCornerRadius(dp(context, radiusDp));
        if (selected) {
            glow.setStroke(dp(context, 1), accent);
        } else {
            glow.setStroke(Math.max(1, dp(context, 1) / 2), (dark ? 0x38000000 : 0x30000000) | rgb);
        }
        GradientDrawable bottomBloom = new GradientDrawable(
            GradientDrawable.Orientation.BOTTOM_TOP,
            new int[] { (dark ? 0x7A000000 : 0x62000000) | rgb, 0x00000000 | rgb });
        float r = dp(context, Math.max(4, radiusDp / 2));
        bottomBloom.setCornerRadii(new float[] {0, 0, 0, 0, r, r, r, r});
        android.graphics.drawable.LayerDrawable layers = new android.graphics.drawable.LayerDrawable(
            new android.graphics.drawable.Drawable[] {glow, bottomBloom});
        layers.setLayerGravity(1, android.view.Gravity.BOTTOM | android.view.Gravity.FILL_HORIZONTAL);
        layers.setLayerHeight(1, dp(context, 8));
        int insetH = dp(context, Math.max(4, radiusDp / 2));
        layers.setLayerInsetStart(1, insetH);
        layers.setLayerInsetEnd(1, insetH);
        return layers;
    }

    private static final class TabNameEditText extends EditText {
        private final android.graphics.Paint cursorPaint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        private final android.graphics.Paint dotsPaint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        private boolean cursorOn = true;
        private final Runnable blink = new Runnable() {
            @Override public void run() {
                if (!isAttachedToWindow()) return;
                cursorOn = !cursorOn;
                invalidate();
                postDelayed(this, 530L);
            }
        };

        TabNameEditText(Context context, boolean dark, int accentColor) {
            super(context);
            cursorPaint.setColor(accentColor);
            dotsPaint.setColor(dark ? 0x58DCE9FA : 0x58354457);
            setCursorVisible(true);
            addTextChangedListener(new android.text.TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                    cursorOn = true;
                    invalidate();
                }
                @Override public void afterTextChanged(android.text.Editable s) { }
            });
        }

        void setAccentColor(int accentColor) {
            cursorPaint.setColor(accentColor);
            invalidate();
        }

        @Override protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            cursorOn = true;
            removeCallbacks(blink);
            postDelayed(blink, 530L);
        }

        @Override protected void onDetachedFromWindow() {
            removeCallbacks(blink);
            super.onDetachedFromWindow();
        }

        @Override protected void onFocusChanged(boolean focused, int direction, android.graphics.Rect previouslyFocusedRect) {
            super.onFocusChanged(focused, direction, previouslyFocusedRect);
            if (focused && getText() != null) {
                setSelection(getText().length());
            }
            cursorOn = true;
            invalidate();
        }

        @Override protected void onDraw(android.graphics.Canvas canvas) {
            super.onDraw(canvas);
            if (!isEnabled()) return;
            CharSequence raw = getText();
            String value = raw == null ? "" : raw.toString();
            android.graphics.Paint textPaint = getPaint();
            float textWidth = value.isEmpty() ? 0f : textPaint.measureText(value);
            float endX = getPaddingLeft() + textWidth - getScrollX();
            float rightLimit = getWidth() - getPaddingRight();
            float density = getResources().getDisplayMetrics().density;

            android.graphics.Paint.FontMetrics fm = textPaint.getFontMetrics();
            float baseline = getBaseline();
            if (baseline <= 0f) {
                baseline = (getHeight() - (fm.ascent + fm.descent)) * 0.5f;
            }

            // Show blinking caret at end of text even before tapping so editability is immediately clear
            if (!isFocused() && cursorOn && endX < rightLimit) {
                float caretX = Math.max(getPaddingLeft() + 1f, endX + 2f * density);
                float caretW = Math.max(2f, 1.8f * density);
                float top = baseline + fm.ascent * 0.92f;
                float bottom = baseline + fm.descent * 0.85f;
                canvas.drawRoundRect(caretX, top, caretX + caretW, bottom, caretW * 0.5f, caretW * 0.5f, cursorPaint);
            }

            // Draw faded trailing dots "........" right after the caret/text; deleting pulls them back toward start
            float dotsStart = endX + 7f * density;
            if (dotsStart < rightLimit - 4f * density) {
                dotsPaint.setTextSize(textPaint.getTextSize());
                dotsPaint.setTypeface(textPaint.getTypeface());
                dotsPaint.setLetterSpacing(0.10f);
                canvas.save();
                canvas.clipRect(dotsStart, 0, rightLimit, getHeight());
                canvas.drawText("........", dotsStart, baseline, dotsPaint);
                canvas.restore();
            }
        }
    }

    private static void populateSortRows(Activity activity, SharedPreferences prefs, Runnable refresh,
                                         ScrollView scroll, LinearLayout rows, Set<Integer> selected,
                                         android.widget.CheckBox selectAll, Button delete, int[] editing,
                                         TabNameEditText nameInput) {
        selectAll.setVisibility(selected.isEmpty() ? View.GONE : View.VISIBLE);
        selectAll.setChecked(!selected.isEmpty() && selected.size() == visibleCount(prefs));
        app.template.extension.zalo.call.RecordingLibrary.styleSelectionBox(selectAll, 0xFFFFFFFF, selectAll.isChecked());
        delete.setVisibility(selected.isEmpty() ? View.GONE : View.VISIBLE);

        rows.removeAllViews();
        int count = visibleCount(prefs);
        for (int index = 0; index < count; index++) {
            final int folder = index;
            LinearLayout row = new LinearLayout(activity);
            row.setGravity(android.view.Gravity.CENTER_VERTICAL);
            boolean dark = ZaloUi.isDarkMode(activity);
            int color = colorIndex(prefs, folder);
            boolean isEditing = editing[0] == folder;
            row.setBackground(tabGlowCard(activity, color, dark, selected.contains(folder) || isEditing, 12));
            TextView label = new TextView(activity);
            label.setText(name(prefs, folder));
            label.setTextSize(15);
            label.setTextColor(dark ? 0xFFF2F6FC : 0xFF1C2A3E);
            label.setSingleLine(true);
            label.setEllipsize(android.text.TextUtils.TruncateAt.END);
            label.setPadding(dp(activity, 12), 0, 0, 0);
            TextView handle = new TextView(activity);
            handle.setText("☰");
            handle.setTextColor(dark ? 0xFFDCE9FA : 0xFF354457);
            handle.setTextSize(22);
            handle.setGravity(android.view.Gravity.CENTER);
            handle.setContentDescription("Kéo để sắp xếp " + name(prefs, folder));
            row.addView(handle, new LinearLayout.LayoutParams(dp(activity, 48), -1));
            LinearLayout.LayoutParams placement = new LinearLayout.LayoutParams(-1, dp(activity, 48));
            placement.bottomMargin = dp(activity, 4);
            row.addView(label, new LinearLayout.LayoutParams(0, -2, 1));
            rows.addView(row, placement);
            if (!selected.isEmpty()) {
                android.widget.CheckBox tick = new android.widget.CheckBox(activity);
                tick.setContentDescription("Chọn " + name(prefs, folder));
                tick.setChecked(selected.contains(folder));
                app.template.extension.zalo.call.RecordingLibrary.styleSelectionBox(
                    tick, dark ? 0xFFAABAD1 : 0xFF526782, tick.isChecked());
                row.addView(tick, new LinearLayout.LayoutParams(dp(activity, 48), -1));
                tick.setOnClickListener(view -> {
                    if (tick.isChecked()) selected.add(folder); else selected.remove(folder);
                    rows.post(() -> populateSortRows(activity, prefs, refresh, scroll, rows, selected, selectAll, delete, editing, nameInput));
                });
                continue;
            }
            label.setOnClickListener(view -> {
                if (nameInput == null || editing[0] == folder) return;
                String prev = nameInput.getText().toString().trim();
                if (editing[0] >= 0 && !prev.isEmpty() && !prev.equals(name(prefs, editing[0]))) {
                    prefs.edit().putString("folder:" + editing[0], prev).apply();
                    refresh.run();
                }
                editing[0] = folder;
                int nextColor = colorIndex(prefs, folder);
                nameInput.setEnabled(true);
                nameInput.setText(name(prefs, folder));
                nameInput.setSelection(nameInput.length());
                nameInput.setAccentColor(UNDERLINES[nextColor]);
                nameInput.setBackground(tabGlowCard(activity, nextColor, dark, true, 10));
                rows.post(() -> populateSortRows(activity, prefs, refresh, scroll, rows, selected, selectAll, delete, editing, nameInput));
            });
            label.setOnLongClickListener(view -> {
                selected.add(folder);
                rows.post(() -> populateSortRows(activity, prefs, refresh, scroll, rows, selected, selectAll, delete, editing, nameInput));
                return true;
            });

            handle.setOnTouchListener(new View.OnTouchListener() {
                float startY;
                int target;
                int startScroll;

                @Override public boolean onTouch(View view, MotionEvent event) {
                    switch (event.getActionMasked()) {
                        case MotionEvent.ACTION_DOWN:
                            scroll.requestDisallowInterceptTouchEvent(true);
                            startY = event.getRawY();
                            startScroll = scroll.getScrollY();
                            target = folder;
                            row.setTranslationZ(dp(activity, 8));
                            return true;
                        case MotionEvent.ACTION_MOVE:
                            int[] bounds = new int[2];
                            scroll.getLocationOnScreen(bounds);
                            int edge = dp(activity, 24);
                            if (event.getRawY() < bounds[1] + edge) scroll.scrollBy(0, -edge);
                            else if (event.getRawY() > bounds[1] + scroll.getHeight() - edge) {
                                scroll.scrollBy(0, edge);
                            }
                            float shift = event.getRawY() - startY + scroll.getScrollY() - startScroll;
                            int stride = dp(activity, 48) + dp(activity, 4);
                            target = Math.max(0, Math.min(count - 1, folder + Math.round(shift / stride)));
                            row.setTranslationY(Math.max(-folder * stride, Math.min((count - 1 - folder) * stride, shift)));
                            for (int i = 0; i < count; i++) {
                                if (i == folder) continue;
                                int offset = i > folder && i <= target ? -stride : i < folder && i >= target ? stride : 0;
                                rows.getChildAt(i).setTranslationY(offset);
                            }
                            return true;
                        case MotionEvent.ACTION_CANCEL:
                        case MotionEvent.ACTION_UP:
                            scroll.requestDisallowInterceptTouchEvent(false);
                            row.setTranslationZ(0);
                            for (int i = 0; i < rows.getChildCount(); i++) {
                                rows.getChildAt(i).setTranslationY(0);
                            }
                            if (event.getActionMasked() == MotionEvent.ACTION_UP && target != folder) {
                                if (editing[0] == folder) editing[0] = target;
                                else if (editing[0] >= Math.min(folder, target) && editing[0] <= Math.max(folder, target)) {
                                    editing[0] += target > folder ? -1 : 1;
                                }
                                moveFolder(prefs, folder, target, refresh);
                                // Removing the touched row can dispatch ACTION_CANCEL inside ACTION_UP.
                                rows.post(() -> {
                                    if (rows.isAttachedToWindow()) {
                                        populateSortRows(activity, prefs, refresh, scroll, rows, selected, selectAll, delete, editing, nameInput);
                                    }
                                });
                            }
                            return true;
                        default:
                            return true;
                    }
                }
            });
        }
    }

    private static void moveFolder(SharedPreferences prefs, int folder, int target, Runnable refresh) {
        if (target == folder) return;
        int step = target > folder ? 1 : -1;
        SharedPreferences.Editor edit = prefs.edit();
        for (int index = folder; index != target; index += step) {
            writeFolder(edit, prefs, index + step, index);
        }
        writeFolder(edit, prefs, folder, target);
        edit.apply();

        Object screen = messageScreen.get();
        Integer active = ACTIVE.get(screen);
        if (active != null && active == folder) {
            ACTIVE.put(screen, target);
        } else if (active != null && active >= Math.min(folder, target)
                && active <= Math.max(folder, target)) {
            ACTIVE.put(screen, active - step);
        }
        refresh.run();
    }

    private static void populateTabs(Context context, Object screen, SharedPreferences prefs, LinearLayout tabs) {
        tabs.removeAllViews();
        int count = visibleCount(prefs);
        float density = context.getResources().getDisplayMetrics().density;
        for (int index = 0; index < count; index++) {
            final int folder = index;
            FolderTab tab = new FolderTab(context);
            tab.setAllCaps(false);
            tab.setMinWidth(0);
            tab.setMaxLines(1);
            tab.setHorizontallyScrolling(false);
            // [Antigravity 2026-12-06] Use END ellipsis and content-measured width so labels don't clip both sides
            tab.setEllipsize(android.text.TextUtils.TruncateAt.END);
            tab.setContentDescription(name(prefs, folder));

            tab.setTextColor(0xFF22334A);
            tab.setText(name(prefs, folder));
            tab.setTag(folder + 2);
            tab.setOnClickListener(view -> {
                Activity activity = ZaloEnv.activityOf(context);
                if (activity != null && !activity.isFinishing()) {
                    if (ACTIVE.getOrDefault(screen, ALL) == folder) {
                        showFolderColors(view, prefs, folder, () -> {
                            updateTabSelection(screen, tabs);
                            rebindColors(screen);
                        });
                        return;
                    }
                    selectFolder(screen, folder);
                    if (!app.template.extension.zalo.messages.FoldMessages.isFoldList(view)) rebindColors(screen);
                    updateTabSelection(screen, tabs);
                }
            });
            bindManage(tab, prefs, folder, () -> populateTabs(context, screen, prefs, tabs));
            // [Antigravity 2026-12-06] Measure folder tab width dynamically (min 64dp, max 136dp)
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                tab.preferredTabWidth(), dp(context, 28));
            params.setMargins(dp(context, 2), Math.round(5 * density),
                dp(context, 2), Math.round(5 * density));
            tabs.addView(tab, params);
        }
            // [Antigravity 2026-12-06] Hide native "Ưu tiên" and "Khác" tabs; "Tất cả" merges both.
            if (tabs.getParent() instanceof HorizontalScrollView
                    && tabs.getParent().getParent() instanceof LinearLayout bar) {
                Button add = bar.findViewWithTag(ADD_TAB);
                if (add != null) {
                    if (add.getParent() == bar) add.setVisibility(count < COUNT ? View.VISIBLE : View.GONE);
                    add.setTextColor(ZaloUi.isDarkMode(context, bar) ? 0xFF9098A1 : 0xFF707982);
                }
            }
            updateTabSelection(screen, tabs);
            if (tabs.getParent() instanceof HorizontalScrollView scroller) {
                refreshUnreadNow(scroller);
            }
            tabs.post(() -> refreshMessages(screen));
        }

        // [Antigravity 2026-12-06] Compute equal width across "Tất cả" + custom folder tabs
        private static int equalTabWidth(View tabBar, LinearLayout tabs, View actionsSlot) {
            Context context = tabBar.getContext();
            int total = 1 + tabs.getChildCount();
            int barWidth = tabBar.getWidth();
            if (barWidth <= 0) return dp(context, TAB_WIDTH_DP);
            int actionsWidth = actionsSlot != null && actionsSlot.getVisibility() != View.GONE
                ? Math.max(actionsSlot.getWidth(), dp(context, 44)) : 0;
            int marginTotal = dp(context, 4) * total + dp(context, 4);
            int avail = Math.max(0, barWidth - actionsWidth - marginTotal);
            int minWidth = dp(context, 72);
            return Math.max(minWidth, avail / Math.max(1, total));
        }

        private static boolean applyEqualTabWidths(View tabBar, LinearLayout tabs, FolderTab all,
                View actionsSlot, boolean compact) {
            if (compact) return false;
            int w = equalTabWidth(tabBar, tabs, actionsSlot);
            boolean changed = false;
            int allWidth = Math.max(w, all.preferredTabWidth());
            if (all.getLayoutParams() instanceof LinearLayout.LayoutParams lp && lp.width != allWidth) {
                lp.width = allWidth;
                lp.weight = 0;
                all.setLayoutParams(lp);
                changed = true;
            }
            for (int i = 0; i < tabs.getChildCount(); i++) {
                View child = tabs.getChildAt(i);
                int childWidth = child instanceof FolderTab ft ? Math.max(w, ft.preferredTabWidth()) : w;
                if (child.getLayoutParams() instanceof LinearLayout.LayoutParams lp && lp.width != childWidth) {
                    lp.width = childWidth;
                    child.setLayoutParams(lp);
                    changed = true;
                }
            }
            return changed;
        }

    private static void addNativeTab(Context context, Object screen, LinearLayout tabs, String name, int index) {
        FolderTab tab = new FolderTab(context);
        tab.setAllCaps(false);
        tab.setMinWidth(0);
        tab.setMaxLines(1);
        tab.setHorizontallyScrolling(false);

        tab.setText(name);
        tab.setTag(index);
        tab.setOnClickListener(view -> {
            try {
                View bar = (View) screen.getClass().getField("M1").get(screen);
                if (!bar.isEnabled()) return;
                java.lang.reflect.Method select;
                try {
                    select = screen.getClass().getMethod("K7", int.class);
                } catch (NoSuchMethodException fallback) {
                    select = screen.getClass().getMethod("H7", int.class);
                }
                boolean wasInFolder = ACTIVE.remove(screen) != null;
                select.invoke(screen, index);
                if (wasInFolder) {
                    refreshMessages(screen);
                    rebindColors(screen);
                }
                updateTabSelection(screen, tabs);
            } catch (ReflectiveOperationException | RuntimeException ignored) { }
        });
        LinearLayout.LayoutParams placement = new LinearLayout.LayoutParams(
            dp(context, TAB_WIDTH_DP), dp(context, 28));
        placement.setMargins(dp(context, 2), 0, dp(context, 2), 0);
        tabs.addView(tab, placement);
    }

    private static void selectAllFolder(Object screen, LinearLayout tabs, View anchor) {
        selectFolder(screen, ALL);
        updateTabSelection(screen, tabs);
        if (!app.template.extension.zalo.messages.FoldMessages.isFoldList(anchor)) rebindColors(screen);
    }

    private static void showCompactTabs(FolderTab anchor, LinearLayout tabs, Runnable selectAll) {
        Context context = anchor.getContext();
        boolean dark = ZaloUi.isDarkMode(context);
        AnchoredPopover popup = new AnchoredPopover(anchor, true);
        addCompactChoice(popup, anchor, "Tất cả", dark, anchor.displayedKey == ALL, selectAll);
        for (int i = 0; i < tabs.getChildCount(); i++) {
            if (!(tabs.getChildAt(i) instanceof FolderTab tab)) continue;
            boolean selected = tab.isSelected();
            addCompactChoice(popup, anchor, tab.getText().toString(), dark, selected, () -> {
                if (!selected) tab.performClick();
            });
        }
        popup.show(212);
    }

    private static void addCompactChoice(AnchoredPopover popup, View anchor, String label,
            boolean dark, boolean selected, Runnable action) {
        View row = ZaloUi.row(anchor.getContext(), label, null, false, dark, null);
        row.setSelected(selected);
        if (selected) ZaloUi.rowTitle(row).setTextColor(ZaloUi.accentColor(dark));
        row.setOnClickListener(view -> {
            popup.dismiss();
            action.run();
        });
        popup.addRow(row, 48);
    }

    private static void updateTabSelection(Object screen, LinearLayout tabs) {
        Integer folder = ACTIVE.get(screen);
        int selected = folder == null ? 0 : folder == ALL ? ALL : folder + 2;
        if (folder == null) {
            try {
                try {
                    selected = (Integer) screen.getClass().getMethod("o7").invoke(screen);
                } catch (NoSuchMethodException legacy) {
                    selected = (Integer) screen.getClass().getMethod("m7").invoke(screen);
                }
            } catch (ReflectiveOperationException | RuntimeException ignored) { }
        }
        boolean dark = ZaloUi.isDarkMode(tabs.getContext());
        for (int index = -1; index < tabs.getChildCount(); index++) {
            if (index == -1 && (!(tabs.getParent() instanceof View)
                    || !(((View) tabs.getParent()).getParent() instanceof LinearLayout))) continue;
            Button tab = index == -1 ? (Button) ((LinearLayout) ((View) tabs.getParent()).getParent()).findViewWithTag(ALL)
                : (Button) tabs.getChildAt(index);
            if (!(tab.getTag() instanceof Integer)) continue;
            int key = (Integer) tab.getTag();
            boolean compact = index == -1 && ((FolderTab) tab).compactLabel;
            if (compact) {
                ((FolderTab) tab).displayedKey = selected;
                View current = tabs.findViewWithTag(selected);
                CharSequence label = current instanceof Button ? ((Button) current).getText() : "Tất cả";
                if (!android.text.TextUtils.equals(tab.getText(), label)) tab.setText(label);
                tab.setContentDescription(label + ", đổi tab hội thoại");
            }
            boolean active = key == selected || compact;
            tab.setSelected(active);
            ((FolderTab) tab).applySelectedTypography(active);
            boolean compactBar = tabs.getParent() instanceof View scroller && scroller.getVisibility() == View.GONE;
            if (active && (!compactBar || compact) && tabs.getParent() != null && tabs.getParent().getParent() != null
                    && tabs.getParent().getParent().getParent() instanceof FolderTabSurface s) {
                s.select(tab);
            }
            tab.setBackgroundColor(android.graphics.Color.TRANSPARENT);
            ((FolderTab) tab).centerLabel();
            tab.setForeground(null);
            tab.setTextColor(active ? ZaloUi.accentColor(dark) : dark ? 0xFFE3E9F2 : 0xFF354457);
        }
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    private static GradientDrawable rounded(Context context, int color, int radius) {
        GradientDrawable background = new GradientDrawable();
        background.setColor(color);
        background.setCornerRadius(dp(context, radius));
        return background;
    }

    private static void rename(Activity activity, SharedPreferences prefs, int folder, Runnable refresh) {
        Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        boolean dark = ZaloUi.isDarkMode(activity);
        int foreground = dark ? 0xFFE8EFFA : 0xFF14243C;
        int card = dark ? 0xFF273448 : 0xFFF1F6FE;

        LinearLayout panel = folderDialogPanel(activity, "Tuỳ chọn", dark);

        LinearLayout options = new LinearLayout(activity);
        options.setOrientation(LinearLayout.VERTICAL);
        options.setPadding(dp(activity, 16), dp(activity, 14), dp(activity, 16), dp(activity, 12));
        options.setFocusableInTouchMode(true);
        int editColor = folder >= 0 ? colorIndex(prefs, folder) : 0;
        int accent = folder >= 0 ? UNDERLINES[editColor] : ZaloUi.accentColor(dark);
        TabNameEditText nameInput = new TabNameEditText(activity, dark, accent);
        nameInput.setSingleLine(true);
        nameInput.setSelectAllOnFocus(false);
        nameInput.setFilters(new android.text.InputFilter[] {new android.text.InputFilter.LengthFilter(24)});
        int[] editing = {folder};
        nameInput.setText(folder >= 0 ? name(prefs, folder) : "Tất cả");
        if (nameInput.getText() != null) nameInput.setSelection(nameInput.getText().length());
        nameInput.setEnabled(folder >= 0);
        nameInput.setHint("");
        nameInput.setTextColor(foreground);
        nameInput.setHintTextColor(dark ? 0x58DCE9FA : 0x58354457);
        nameInput.setTextSize(16);
        nameInput.setMinHeight(dp(activity, 48));
        nameInput.setPadding(dp(activity, 12), dp(activity, 8), dp(activity, 12), dp(activity, 8));
        nameInput.setBackground(folder >= 0
            ? tabGlowCard(activity, editColor, dark, true, 10)
            : rounded(activity, card, 10));
        options.addView(nameInput, new LinearLayout.LayoutParams(-1, -2));

        LinearLayout rows = new LinearLayout(activity);
        rows.setOrientation(LinearLayout.VERTICAL);
        rows.setPadding(0, dp(activity, 8), 0, 0);
        options.addView(rows);
        ScrollView scroll = new ScrollView(activity);
        scroll.addView(options);
        panel.addView(scroll, new LinearLayout.LayoutParams(-1, -2, 1));

        LinearLayout header = (LinearLayout) panel.getChildAt(0);
        header.setPadding(dp(activity, 14), 0, dp(activity, 10), 0);
        Set<Integer> selected = new HashSet<>();
        Button delete = dialogAction(activity, "", 0xFFFFFFFF);
        delete.setContentDescription("Xóa các tab đã chọn");
        android.graphics.drawable.Drawable trash = ZaloUi.zdsIcon(activity, "delete", dark);
        if (trash == null) trash = activity.getDrawable(android.R.drawable.ic_menu_delete);
        if (trash != null) {
            trash = trash.mutate();
            trash.setTint(0xFFFFFFFF);
            delete.setForeground(new android.graphics.drawable.InsetDrawable(trash, dp(activity, 12)));
        }
        delete.setBackground(app.template.extension.zalo.call.RecordingLibrary.roundButton(
            activity, 0x22FFFFFF, 0x99FFFFFF));
        android.widget.CheckBox selectAll = new android.widget.CheckBox(activity);
        selectAll.setContentDescription("Chọn tất cả");
        header.addView(delete, new LinearLayout.LayoutParams(dp(activity, 48), -1));
        header.addView(selectAll, new LinearLayout.LayoutParams(dp(activity, 48), -1));
        header.getLayoutParams().height = dp(activity, 52);
        boolean[] deleted = {false};
        populateSortRows(activity, prefs, refresh, scroll, rows, selected, selectAll, delete, editing, nameInput);
        selectAll.setOnClickListener(view -> {
            if (selected.size() == visibleCount(prefs)) selected.clear();
            else for (int index = 0; index < visibleCount(prefs); index++) selected.add(index);
            populateSortRows(activity, prefs, refresh, scroll, rows, selected, selectAll, delete, editing, nameInput);
        });
        delete.setOnClickListener(view -> new AlertDialog.Builder(activity).setTitle("Xóa các tab đã chọn?")
            .setMessage("Hội thoại vẫn hiện trong Tất cả.")
            .setNegativeButton("Hủy", null).setPositiveButton("Xóa", (confirm, which) -> {
                int count = visibleCount(prefs);
                int destination = 0;
                SharedPreferences.Editor changes = prefs.edit();
                for (int index = 0; index < count; index++) {
                    if (!selected.contains(index)) writeFolder(changes, prefs, index, destination++);
                }
                for (int index = destination; index < count; index++) {
                    changes.remove("folder:" + index).remove("members:" + index).remove("color:" + index);
                }
                changes.putInt("visible_count", destination).apply();
                deleted[0] = true;
                ACTIVE.put(messageScreen.get(), ALL);
                refresh.run();
                rebindColors(messageScreen.get());
                dialog.dismiss();
            }).show());
        dialog.setOnDismissListener(closed -> {
            String value = nameInput.getText().toString().trim();
            if (deleted[0] || editing[0] < 0 || value.isEmpty() || value.equals(name(prefs, editing[0]))) return;
            prefs.edit().putString("folder:" + editing[0], value).apply();
            refresh.run();
        });
        dialog.setContentView(panel);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawableResource(android.R.color.transparent);
            window.setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
                | android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
        }
        options.requestFocus();
        dialog.show();
        sizeFolderDialog(activity, window);
    }

    private static java.lang.ref.WeakReference<AnchoredPopover> folderColorPopup =
        new java.lang.ref.WeakReference<>(null);

    public static void dismissFolderColors() {
        AnchoredPopover popup = folderColorPopup.get();
        folderColorPopup.clear();
        if (popup != null) popup.dismiss();
    }

    private static void showFolderColors(View anchor, SharedPreferences prefs, int folder, Runnable changed) {
        String[] names = {"Xanh dương", "Xanh lá", "Cam", "Tím", "Hồng", "Xanh ngọc", "Vàng", "Đỏ"};
        Context context = anchor.getContext();
        boolean dark = ZaloUi.isDarkMode(context, anchor);
        AnchoredPopover popup = new AnchoredPopover(anchor);
        int currentColor = colorIndex(prefs, folder);
        for (int index : new int[]{7, 4, 2, 6, 1, 5, 0, 3}) {
            int color = index;
            android.widget.FrameLayout choice = new android.widget.FrameLayout(context);
            boolean selected = index == currentColor;
            choice.setSelected(selected);
            choice.setContentDescription(selected ? names[index] + " · Đang chọn" : names[index]);
            View stripe = new View(context);
            stripe.setBackground(tabGlowCard(context, index, dark, selected, 6));
            android.widget.FrameLayout.LayoutParams stripeSize =
                new android.widget.FrameLayout.LayoutParams(-1, dp(context, 22), android.view.Gravity.CENTER_VERTICAL);
            stripeSize.setMargins(dp(context, 10), 0, dp(context, 10), 0);
            choice.addView(stripe, stripeSize);
            popup.content.addView(choice, new LinearLayout.LayoutParams(-1, dp(context, 34)));
            choice.setOnClickListener(view -> {
                popup.dismiss();
                prefs.edit().putInt("color:" + folder, color).apply();
                changed.run();
            });
        }
        dismissFolderColors();
        folderColorPopup = new java.lang.ref.WeakReference<>(popup);
        popup.show(136);
    }

    private static LinearLayout folderDialogPanel(Activity activity, String heading, boolean dark) {
        LinearLayout panel = new LinearLayout(activity);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setBackground(rounded(activity, dark ? 0xFF20262E : 0xFFFFFFFF, 16));
        panel.setClipToOutline(true);
        LinearLayout header = new LinearLayout(activity);
        header.setGravity(android.view.Gravity.CENTER_VERTICAL);
        header.setPadding(dp(activity, 14), 0, dp(activity, 14), 0);
        header.setBackgroundColor(ZaloUi.foldHeaderColor(activity, dark));
        View avatar = HeaderAvatarGif.createSettingsAvatar(activity, dp(activity, 28));
        if (avatar != null) {
            LinearLayout.LayoutParams avatarParams = new LinearLayout.LayoutParams(dp(activity, 28), dp(activity, 28));
            avatarParams.setMarginEnd(dp(activity, 10));
            header.addView(avatar, avatarParams);
        }
        TextView title = new TextView(activity);
        title.setText(heading);
        title.setTextSize(16);
        title.setTextColor(0xFFFFFFFF);
        title.setGravity(android.view.Gravity.CENTER_VERTICAL);
        title.setSingleLine(true);
        title.setEllipsize(android.text.TextUtils.TruncateAt.END);
        header.addView(title, new LinearLayout.LayoutParams(0, -1, 1));
        panel.addView(header, new LinearLayout.LayoutParams(-1, dp(activity, 52)));
        return panel;
    }

    private static void sizeFolderDialog(Activity activity, Window window) {
        if (window == null) return;
        int available = activity.getWindow().getDecorView().getWidth();
        if (available <= 0) available = activity.getResources().getDisplayMetrics().widthPixels;
        window.setLayout(Math.min(available - dp(activity, 32), dp(activity, 390)), -2);
    }

    private static Button dialogAction(Context context, String label, int color) {
        Button button = new Button(context, null, android.R.attr.borderlessButtonStyle);
        button.setAllCaps(false);
        button.setText(label);
        button.setTextColor(color);
        button.setMinHeight(dp(context, 48));
        return button;
    }

    private static final class SortIcon extends android.graphics.drawable.Drawable {
        private final android.graphics.Paint paint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        private final int size;

        SortIcon(Context context, int color) {
            size = dp(context, 20);
            paint.setColor(color);
            paint.setStrokeWidth(1.8f);
            paint.setStrokeCap(android.graphics.Paint.Cap.ROUND);
        }

        @Override public void draw(android.graphics.Canvas canvas) {
            android.graphics.Rect box = getBounds();
            int save = canvas.save();
            canvas.translate(box.left, box.top);
            canvas.scale(box.width() / 24f, box.height() / 24f);
            canvas.drawLine(4, 6, 20, 6, paint);
            canvas.drawLine(4, 12, 16, 12, paint);
            canvas.drawLine(4, 18, 12, 18, paint);
            canvas.restoreToCount(save);
        }

        @Override public int getIntrinsicWidth() { return size; }
        @Override public int getIntrinsicHeight() { return size; }
        @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); }
        @Override public void setColorFilter(android.graphics.ColorFilter filter) { paint.setColorFilter(filter); }
        @Override public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
    }

    private static final class FolderIcon extends android.graphics.drawable.Drawable {
        private final android.graphics.Paint paint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        private final int size;

        FolderIcon(Context context) {
            size = dp(context, 22);
            paint.setColor(ZaloUi.isDarkMode(context) ? 0xFFE3E9F2 : 0xFF354457);
            paint.setStyle(android.graphics.Paint.Style.STROKE);
            paint.setStrokeWidth(1.7f);
            paint.setStrokeCap(android.graphics.Paint.Cap.ROUND);
            paint.setStrokeJoin(android.graphics.Paint.Join.ROUND);
        }

        @Override public void draw(android.graphics.Canvas canvas) {
            android.graphics.Rect box = getBounds();
            int save = canvas.save();
            canvas.translate(box.left, box.top);
            canvas.scale(box.width() / 24f, box.height() / 24f);
            android.graphics.Path path = new android.graphics.Path();
            path.moveTo(3, 7);
            path.lineTo(9, 7);
            path.lineTo(11.5f, 9.5f);
            path.lineTo(21, 9.5f);
            path.lineTo(21, 19.5f);
            path.lineTo(3, 19.5f);
            path.close();
            canvas.drawPath(path, paint);
            canvas.drawLine(10, 14.5f, 15, 14.5f, paint);
            canvas.drawLine(12.5f, 12, 12.5f, 17, paint);
            canvas.restoreToCount(save);
        }

        @Override public int getIntrinsicWidth() { return size; }
        @Override public int getIntrinsicHeight() { return size; }
        @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); }
        @Override public void setColorFilter(android.graphics.ColorFilter filter) { paint.setColorFilter(filter); }
        @Override public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
    }

    private static final String MENU_ACTION = "zen_conversation_folders";

    @SuppressWarnings("unchecked")
    public static java.util.List<?> addMenuAction(java.util.List<?> items, Object screen, Object model) {
        if (!enabledForProcess || items == null || model == null || !screen.getClass().getName().equals(
                "com.zing.zalo.ui.maintab.msg.TabMsgContextMenuView")) return items;
        try {
            ClassLoader loader = screen.getClass().getClassLoader();
            Object view = screen.getClass().getField("M1").get(screen);
            Object owner = messageScreen.get();
            if (!(view instanceof View) && owner != null) view = owner.getClass().getField("M1").get(owner);
            FolderIcon icon = view instanceof View ? new FolderIcon(((View) view).getContext()) : null;
            Object action = createMenuItem(loader, icon);
            if (action == null) return items;
            java.util.List<Object> result = new ArrayList<>(items);
            result.add(0, action);
            return result;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) {
            return items;
        }
    }

    private static Object createMenuItem(ClassLoader loader, FolderIcon icon) throws ReflectiveOperationException {
        try {
            Class<?> type = Class.forName("knj", false, loader);
            Class<?> badge = Class.forName("v91", false, loader);
            Class<?> details = Class.forName("x69", false, loader);
            Class<?> item = Class.forName("hnj", false, loader);
            return item.getConstructor(int.class, android.graphics.drawable.Drawable.class,
                    CharSequence.class, CharSequence.class, boolean.class, badge, type, String.class, details)
                .newInstance(-1, icon, "Chuyển sang tab…", "", false, null,
                    type.getField("NORMAL").get(null), MENU_ACTION, null);
        } catch (ClassNotFoundException legacy) {
            Class<?> type = Class.forName("o7j", false, loader);
            Class<?> details = Class.forName("ly8", false, loader);
            Class<?> item = Class.forName("l7j", false, loader);
            return item.getConstructor(int.class, android.graphics.drawable.Drawable.class,
                    CharSequence.class, CharSequence.class, boolean.class, type, String.class, details)
                .newInstance(-1, icon, "Chuyển sang tab…", "", false,
                    type.getField("NORMAL").get(null), MENU_ACTION, null);
        }
    }

    public static boolean handleMenuAction(Object screen) {
        if (!enabledForProcess) return false;
        try {
            Object item = screen.getClass().getField("I1").get(screen);
            if (item == null || !MENU_ACTION.equals(readMenuTag(item))) return false;
            Object model = screen.getClass().getField("E1").get(screen);
            if (model == null) return false;
            String contact = (String) model.getClass().getMethod("e").invoke(model);
            long thread = (Long) model.getClass().getMethod("f").invoke(model);
            String id = conversationId(model);
            if (id.isEmpty()) id = contact != null && !contact.isEmpty() ? contact : thread > 0 ? Long.toString(thread) : "";
            final String conversation = id;
            Object popup = screen.getClass().getField("M1").get(screen);
            if (id == null || id.isEmpty() || !(popup instanceof View)) return false;
            Activity activity = ZaloEnv.activityOf(((View) popup).getContext());
            if (activity == null || activity.isFinishing() || activity.isDestroyed()) return false;
            classify(activity, (View) popup, screen, conversation);
            return true;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) {
            return false;
        }
    }

    private static Object readMenuTag(Object item) throws ReflectiveOperationException {
        try {
            return item.getClass().getField("h").get(item);
        } catch (NoSuchFieldException legacy) {
            return item.getClass().getMethod("b").invoke(item);
        }
    }

    public static boolean hideNativeMoveAction() {
        return enabledForProcess;
    }

    private static void classify(Activity activity, View anchor, Object menu, String id) {
        SharedPreferences prefs = prefs(activity);
        int count = visibleCount(prefs);
        boolean dark = ZaloUi.isDarkMode(activity);
        LinearLayout panel = folderDialogPanel(activity, "Chuyển sang tab…", dark);
        LinearLayout choices = new LinearLayout(activity);
        choices.setOrientation(LinearLayout.VERTICAL);
        choices.setPadding(dp(activity, 12), dp(activity, 10), dp(activity, 12), dp(activity, 8));
        ScrollView scroll = new ScrollView(activity);
        scroll.addView(choices);
        panel.addView(scroll, new LinearLayout.LayoutParams(-1, -2, 1));

        View decor = activity.getWindow().getDecorView();
        android.graphics.Rect usable = new android.graphics.Rect();
        decor.getWindowVisibleDisplayFrame(usable);
        int margin = dp(activity, 8);
        View foldColumn = app.template.extension.zalo.messages.FoldMessages.foldListColumn(activity);
        int[] columnPosition = new int[2];
        if (foldColumn != null) {
            app.template.extension.zalo.messages.FoldMessages.fitConversationContextMenuPreview(menu, foldColumn);
            foldColumn.getLocationOnScreen(columnPosition);
            usable.left = Math.max(usable.left, columnPosition[0]);
            usable.right = Math.min(usable.right, columnPosition[0] + foldColumn.getWidth());
        }
        int width = foldColumn != null ? usable.width() - 2 * margin
            : Math.min(dp(activity, 250), usable.width() - 2 * margin);
        int height = Math.min(dp(activity, 66 + 54 * Math.max(1, count)), usable.height() - 2 * margin);
        if (width <= 0 || height <= 0) return;
        FolderPopup popup = new FolderPopup(panel, choices, width, height);
        popup.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT));
        popup.setElevation(dp(activity, 10));
        popup.setOutsideTouchable(true);
        if (android.os.Build.VERSION.SDK_INT >= 29) popup.setTouchModal(true);
        popup.setOnDismissListener(() -> {
            try {
                try {
                    menu.getClass().getMethod("K4").invoke(menu);
                } catch (NoSuchMethodException fallback) {
                    menu.getClass().getMethod("J4").invoke(menu);
                }
            } catch (ReflectiveOperationException | RuntimeException ignored) { }
            if (popup.changedFolder) {
                Object screen = messageScreen.get();
                refreshMessages(screen);
                rebindColors(screen);
            }
        });
        int current = assignedFolder(prefs, id);
        for (int index = 0; index < count; index++) {
            final int destination = index;
            int color = colorIndex(prefs, index);
            Button choice = dialogAction(activity, name(prefs, index), dark ? BACKGROUNDS[color] : 0xFF22334A);
            choice.setGravity(android.view.Gravity.START | android.view.Gravity.CENTER_VERTICAL);
            choice.setPadding(dp(activity, 12), 0, dp(activity, 12), 0);
            choice.setSingleLine(true);
            choice.setEllipsize(android.text.TextUtils.TruncateAt.END);
            choice.setSelected(index == current);
            choice.setBackground(frostedGlass(activity, UNDERLINES[color], index == current, dark, false));
            choice.setCompoundDrawablesRelativeWithIntrinsicBounds(new FolderIcon(activity), null, null, null);
            choice.setCompoundDrawablePadding(dp(activity, 8));
            LinearLayout.LayoutParams row = new LinearLayout.LayoutParams(-1, dp(activity, 48));
            row.bottomMargin = dp(activity, 6);
            choices.addView(choice, row);
            choice.setOnClickListener(view -> {
                if (popup.closing) return;
                SharedPreferences.Editor edit = prefs.edit();
                for (int folder = 0; folder < visibleCount(prefs); folder++) {
                    Set<String> members = members(prefs, folder);
                    if (folder == destination) members.add(id); else members.remove(id);
                    edit.putStringSet("members:" + folder, members);
                }
                edit.apply();
                popup.changedFolder = true;
                popup.dismiss();
            });
        }
        if (count == 0) {
            TextView empty = new TextView(activity);
            empty.setText("Chưa có tab tùy chỉnh");
            empty.setTextColor(dark ? 0xFFE8EFFA : 0xFF14243C);
            empty.setPadding(dp(activity, 8), dp(activity, 10), dp(activity, 8), 0);
            choices.addView(empty);
        }

        int[] position = new int[2];
        anchor.getLocationOnScreen(position);
        int right = position[0] + anchor.getWidth() + margin;
        int x = foldColumn != null ? usable.left + margin
            : Math.max(usable.left + margin, Math.min(right, usable.right - width - margin));
        int y = Math.max(usable.top + margin, Math.min(position[1], usable.bottom - height - margin));
        int[] root = new int[2];
        decor.getLocationOnScreen(root);
        popup.open(decor, x - root[0], y - root[1]);
        if (foldColumn != null) {
            panel.postOnAnimation(() -> {
                if (popup.isShowing()) {
                    app.template.extension.zalo.messages.FoldMessages.fitConversationContextMenuPreview(
                        menu, foldColumn);
                }
            });
        }
    }

    private static final class FolderPopup extends android.widget.PopupWindow {
        private final View panel;
        private final LinearLayout choices;
        private final boolean animate;
        private boolean closing;
        private boolean changedFolder;
        private final Runnable finishDismiss = () -> FolderPopup.super.dismiss();

        FolderPopup(View panel, LinearLayout choices, int width, int height) {
            super(panel, width, height, true);
            this.panel = panel;
            this.choices = choices;
            animate = android.animation.ValueAnimator.areAnimatorsEnabled();
            setAnimationStyle(0);
            setEnterTransition(null);
            setExitTransition(null);
        }

        void open(View decor, int x, int y) {
            float offset = dp(panel.getContext(), 12);
            if (animate) {
                panel.setAlpha(0f);
                panel.setTranslationX(-offset);
                panel.setScaleX(.96f);
                panel.setScaleY(.96f);
                for (int index = 0; index < choices.getChildCount(); index++) {
                    View row = choices.getChildAt(index);
                    row.setAlpha(0f);
                    row.setTranslationX(-offset * .55f);
                }
            }
            showAtLocation(decor, android.view.Gravity.TOP | android.view.Gravity.LEFT, x, y);
            if (!animate) return;
            panel.post(() -> {
                if (closing || !isShowing()) return;
                panel.setPivotX(0);
                panel.setPivotY(panel.getHeight() * .22f);
                panel.animate().alpha(1f).translationX(0f).scaleX(1f).scaleY(1f)
                    .setDuration(240).setInterpolator(new android.view.animation.DecelerateInterpolator()).start();
                for (int index = 0; index < choices.getChildCount(); index++) {
                    View row = choices.getChildAt(index);
                    row.animate().alpha(1f).translationX(0f).setStartDelay(Math.min(index, 5) * 26L)
                        .setDuration(170).setInterpolator(new android.view.animation.DecelerateInterpolator()).start();
                }
            });
        }

        @Override public void dismiss() {
            if (closing || !isShowing()) return;
            closing = true;
            if (!animate || !panel.isAttachedToWindow()) {
                super.dismiss();
                return;
            }
            for (int index = 0; index < choices.getChildCount(); index++) {
                choices.getChildAt(index).animate().cancel();
            }
            panel.animate().cancel();
            panel.animate().alpha(0f).translationX(-dp(panel.getContext(), 10)).scaleX(.97f).scaleY(.97f)
                .setDuration(155).setInterpolator(new android.view.animation.AccelerateInterpolator())
                .withEndAction(finishDismiss).start();
        }
    }

    private static Set<String> members(SharedPreferences prefs, int folder) {
        return new HashSet<>(prefs.getStringSet("members:" + folder, Collections.emptySet()));
    }

    private static int assignedFolder(SharedPreferences prefs, String id) {
        for (int index = 0; index < visibleCount(prefs); index++) {
            if (members(prefs, index).contains(id)) return index;
        }
        return -1;
    }

    private static void selectFolder(Object screen, int folder) {
        ACTIVE.put(screen, folder);
        refreshMessages(screen);
    }

    private static void refreshMessages(Object screen) {
        if (screen == null) return;
        try {
            screen.getClass().getMethod("V6").invoke(screen);
        } catch (ReflectiveOperationException | RuntimeException ignored) { }
    }

    public static List<?> filterRows(Object adapter, List<?> original) {
        if (!enabledForProcess) return original;
        try {
            Object screen = adapter.getClass().getField("i").get(adapter);
            if (screen == null || screen != messageScreen.get()) return original;
            Context context = (Context) screen.getClass().getMethod("M4").invoke(screen);
            if (context == null) return original;
            latestRows.put(screen, new ArrayList<>(original));
            return rowsForFolder(screen, context, original, ACTIVE.getOrDefault(screen, ALL));
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) {
            return original;
        }
    }

    private static final java.util.WeakHashMap<Object, List<?>> latestRows = new java.util.WeakHashMap<>();

    private static boolean nativeFilterActive(Object screen) {
        try {
            Object state = screen.getClass().getField("E1").get(screen);
            if (state == null) return false;
            Object filter = state.getClass().getMethod("k").invoke(state);
            return filter instanceof Enum<?> && !((Enum<?>) filter).name().equals("NONE");
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return false;
        }
    }

    private static List<?> rowsForFolder(Object screen, Context context, List<?> original, int active) {
        boolean nativeFilter = nativeFilterActive(screen);
        if (nativeFilter && active < 0) {
            if (active == ALL) return original;
            List<Object> filtered = new ArrayList<>(original);
            filtered.removeIf(ConversationFolders::isStrangerBox);
            return filtered;
        }
        SharedPreferences prefs = prefs(context);

        java.util.Map<String, Integer> assignments = folderAssignments(prefs);
        if (active == ALL) {
            List<Object> merged = new ArrayList<>(original.size());
            Set<String> seen = new HashSet<>();
            boolean strangerBoxAdded = false;
            boolean appendedExtra = false;
            for (Object row : original) {
                if (isStrangerBox(row)) {
                    if (!strangerBoxAdded) merged.add(row);
                    strangerBoxAdded = true;
                    continue;
                }
                String id = conversationId(row);
                if (id.isEmpty() || seen.add(id)) merged.add(row);
            }
            for (Object row : allRows(screen)) {
                String id = conversationId(row);
                if (!id.isEmpty() && seen.add(id)) {
                    merged.add(row);
                    appendedExtra = true;
                }
            }
            return appendedExtra ? sortFolderRows(screen.getClass().getClassLoader(), merged) : merged;
        }
        if (active < 0) {
            List<Object> result = new ArrayList<>(original.size());
            for (Object row : original) {
                if (!isStrangerBox(row) && !assignments.containsKey(conversationId(row))) result.add(row);
            }
            return result;
        }
        java.util.LinkedHashMap<String, Object> matching = new java.util.LinkedHashMap<>();
        for (Object row : original) addMatching(row, active, assignments, matching);
        if (!nativeFilter && !assignments.isEmpty()) {
            for (Object row : allRows(screen)) addMatching(row, active, assignments, matching);
        }
        // [Antigravity 2026-12-07] Keep folder tabs sorted pinned-first, newest message first
        return sortFolderRows(screen.getClass().getClassLoader(), new ArrayList<>(matching.values()));
    }

    private static List<Object> sortFolderRows(ClassLoader loader, List<?> rows) {
        if (rows.size() <= 1) return new ArrayList<>(rows);
        int count = rows.size();
        List<Integer> sortablePositions = new ArrayList<>(count);
        List<Integer> sortedIndices = new ArrayList<>(count);
        boolean[] pinned = new boolean[count];
        long[] timestamps = new long[count];
        Object pinStore = resolvePinStore(loader);
        for (int index = 0; index < count; index++) {
            Object row = rows.get(index);
            if (!isConversationEntry(row)) continue;
            sortablePositions.add(index);
            sortedIndices.add(index);
            pinned[index] = isRowPinned(row, pinStore);
            timestamps[index] = rowTimestamp(row);
        }
        if (sortedIndices.size() <= 1) return new ArrayList<>(rows);
        sortedIndices.sort((a, b) -> compareRowEntries(pinned[a], timestamps[a], a, pinned[b], timestamps[b], b));
        List<Object> ordered = new ArrayList<>(rows);
        for (int i = 0; i < sortablePositions.size(); i++) {
            ordered.set(sortablePositions.get(i), rows.get(sortedIndices.get(i)));
        }
        return ordered;
    }

    /** Compares two conversation entries: pinned first, then newest timestamp first, then original index. */
    public static int compareRowEntries(boolean aPinned, long aTimestamp, int aIndex,
                                        boolean bPinned, long bTimestamp, int bIndex) {
        if (aPinned != bPinned) return aPinned ? -1 : 1;
        int byTime = Long.compare(bTimestamp, aTimestamp);
        return byTime != 0 ? byTime : Integer.compare(aIndex, bIndex);
    }

    private static boolean isConversationEntry(Object row) {
        if (row == null) return false;
        String name = row.getClass().getName();
        return name.endsWith(".Conversation") || name.equals("g74") || name.equals("r24");
    }

    private static Object resolvePinStore(ClassLoader loader) {
        try {
            Class<?> storeClass = Class.forName("vfj", false, loader);
            Object companion = storeClass.getField("Companion").get(null);
            return companion.getClass().getMethod("a").invoke(companion);
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return null;
        }
    }

    private static boolean isRowPinned(Object row, Object pinStore) {
        if (row == null) return false;
        try {
            if (row.getClass().getName().equals("g74")) {
                if (row.getClass().getField("e").getBoolean(row)) return true;
                if (Boolean.TRUE.equals(row.getClass().getMethod("r").invoke(row))) return true;
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) { }
        if (pinStore != null) {
            String id = conversationId(row);
            if (!id.isEmpty()) {
                try {
                    return Boolean.TRUE.equals(pinStore.getClass().getMethod("c", String.class).invoke(pinStore, id));
                } catch (ReflectiveOperationException | RuntimeException ignored) { }
            }
        }
        return false;
    }

    private static long rowTimestamp(Object row) {
        if (row == null) return 0L;
        String name = row.getClass().getName();
        try {
            if (name.endsWith(".Conversation")) {
                Object ts = row.getClass().getMethod("A").invoke(row);
                return ts instanceof Long ? (Long) ts : 0L;
            }
            if (name.equals("g74")) {
                long t = row.getClass().getField("t").getLong(row);
                if (t > 0L) return t;
                Object conv = row.getClass().getField("f").get(row);
                if (conv != null) {
                    Object ts = conv.getClass().getMethod("A").invoke(conv);
                    if (ts instanceof Long) return (Long) ts;
                }
            }
            Object ts = row.getClass().getMethod("f").invoke(row);
            return ts instanceof Long ? (Long) ts : 0L;
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return 0L;
        }
    }

    private static List<?> allRows(Object screen) {
        return allRows(screen.getClass().getClassLoader(), latestRows.getOrDefault(screen, Collections.emptyList()));
    }

    private static List<?> allRows(ClassLoader loader, List<?> existing) {
        try {
            Object manager = Class.forName("gng", false, loader).getMethod("s").invoke(null);
            Object all = manager.getClass().getMethod("Q").invoke(manager);
            List<Object> rows = new ArrayList<>();
            try {
                // Zalo builds native tab rows from this store, separately from its raw conversation cache.
                Object store = Class.forName("fd6", false, loader).getMethod("a").invoke(null);
                Object tabRows = store.getClass().getMethod("m").invoke(store);
                if (tabRows instanceof List<?> list) rows.addAll(list);
            } catch (ReflectiveOperationException | RuntimeException ignored) { }
            if (all instanceof List<?> list) rows.addAll(wrapConversationRows(loader, list, existing));
            return rows;
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            try {
                Object repository = Class.forName("m8g", false, loader).getMethod("a").invoke(null);
                Object all = repository.getClass().getMethod("y", ArrayList.class).invoke(repository, new ArrayList<>());
                return all instanceof List<?> ? (List<?>) all : Collections.emptyList();
            } catch (ReflectiveOperationException | RuntimeException ignoredLegacy) { }
        }
        return Collections.emptyList();
    }

    private static List<?> wrapConversationRows(ClassLoader loader, List<?> raw, List<?> existing) {
        if (raw == null || raw.isEmpty()) return Collections.emptyList();
        java.util.Map<String, Object> reused = new java.util.HashMap<>();
        if (existing != null) {
            for (Object item : existing) {
                String id = conversationId(item);
                if (!id.isEmpty()) reused.putIfAbsent(id, item);
            }
        }
        Class<?> rowClass = null;
        java.lang.reflect.Method factory = null;
        java.lang.reflect.Constructor<?> ctor = null;
        try {
            Class<?> convClass = Class.forName("com.zing.zalo.data.chat.model.tabmessage.Conversation", false, loader);
            try {
                factory = Class.forName("h74", false, loader).getMethod("a", convClass);
            } catch (ReflectiveOperationException | RuntimeException ignoredFactory) { }
            rowClass = Class.forName("g74", false, loader);
            ctor = rowClass.getConstructor(convClass);
        } catch (ReflectiveOperationException | RuntimeException ignored) { }
        List<Object> wrapped = new ArrayList<>(raw.size());
        for (Object item : raw) {
            if (item == null) continue;
            if (!item.getClass().getName().endsWith(".Conversation")) {
                wrapped.add(item);
                continue;
            }
            String id = conversationId(item);
            Object reuse = id.isEmpty() ? null : reused.get(id);
            if (reuse != null) {
                wrapped.add(reuse);
                continue;
            }
            Object built = null;
            if (factory != null) {
                try {
                    built = factory.invoke(null, item);
                } catch (ReflectiveOperationException | RuntimeException ignored) { }
            }
            if (built == null && ctor != null) {
                try {
                    built = ctor.newInstance(item);
                } catch (ReflectiveOperationException | RuntimeException ignored) { }
            }
            if (built != null) wrapped.add(built);
        }
        return wrapped;
    }

    private static final java.util.WeakHashMap<HorizontalScrollView, Runnable> unreadRefreshers = new java.util.WeakHashMap<>();

    private static void refreshUnreadNow(HorizontalScrollView strip) {
        if (strip == null) return;
        Runnable task = unreadRefreshers.get(strip);
        if (task == null) return;
        strip.removeCallbacks(task);
        strip.post(task);
    }

    private static void watchUnread(HorizontalScrollView strip, Object screen, SharedPreferences prefs) {
        Runnable update = new Runnable() {
            @Override public void run() {
                if (!strip.isAttachedToWindow()) return;
                if (strip.isShown() && strip.getWindowVisibility() == View.VISIBLE) {
                    try {
                        applyUnreadCounts(strip, unreadTotals(screen.getClass().getClassLoader(), folderAssignments(prefs)));
                    } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) { }
                }
                strip.postDelayed(this, 1600);
            }
        };
        unreadRefreshers.put(strip, update);
        strip.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View view) { strip.post(update); }
            @Override public void onViewDetachedFromWindow(View view) { strip.removeCallbacks(update); }
        });
        // [Antigravity 2026-12-07] Start polling immediately when strip is attached prior to watchUnread()
        if (strip.isAttachedToWindow()) strip.post(update);
    }

    static CharSequence folderCaption(Context context, String id) {
        if (app.template.extension.zalo.settings.ZenPrefs.stockAppearance(context) || !startupEnabled(context)) return "";
        SharedPreferences settings = prefs(context);
        Integer folder = folderAssignments(settings).get(id);
        return folder == null ? "" : withFolderLabel(context, UNDERLINES[colorIndex(settings, folder)], name(settings, folder));
    }

    public static java.util.Map<String, CharSequence> assignedCaptions(Context context) {
        SharedPreferences settings = prefs(context);
        java.util.Map<String, CharSequence> captions = new java.util.HashMap<>();
        folderAssignments(settings).forEach((id, folder) -> captions.put(id,
            withFolderLabel(context, UNDERLINES[colorIndex(settings, folder)], name(settings, folder))));
        return captions;
    }

    public static java.util.Map<String, Integer> assignedColors(Context context) {
        SharedPreferences settings = prefs(context);
        java.util.Map<String, Integer> colors = folderAssignments(settings);
        colors.replaceAll((id, folder) -> UNDERLINES[colorIndex(settings, folder)]);
        return colors;
    }

    private static java.util.Map<String, Integer> folderAssignments(SharedPreferences prefs) {
        java.util.Map<String, Integer> assignments = new java.util.HashMap<>();
        for (int index = 0; index < visibleCount(prefs); index++) {
            for (String id : members(prefs, index)) assignments.putIfAbsent(id, index);
        }
        return assignments;
    }

    private static void applyUnreadCounts(HorizontalScrollView strip, int[] totals) {
        LinearLayout tabs = (LinearLayout) strip.getChildAt(0);
        LinearLayout bar = (LinearLayout) strip.getParent();
        ((FolderTab) bar.findViewWithTag(ALL)).setUnread(totals[COUNT + 2]);
        for (int index = 0; index < tabs.getChildCount(); index++) {
            if (!(tabs.getChildAt(index) instanceof FolderTab)) continue;
            FolderTab tab = (FolderTab) tabs.getChildAt(index);
            Object tag = tab.getTag();
            if (!(tag instanceof Integer)) continue;
            int key = (Integer) tag;
            if (key >= 0 && key < COUNT + 2) tab.setUnread(totals[key < 2 ? COUNT + key : key - 2]);
        }
    }

    private static android.graphics.drawable.Drawable frostedGlass(
            Context context, int color, boolean selected, boolean dark, boolean brightBlue) {
        int rgb = color & 0x00FFFFFF;
        int[] shade;
        if (brightBlue) {
            shade = dark ? new int[] {0xFF18365C, 0xFF102640}
                : new int[] {0xE60057D7, 0xF2004DBE};
        } else {
            int bottom = selected ? (dark ? 0x52000000 : 0x40000000) : (dark ? 0x36000000 : 0x26000000);
            shade = new int[] {(dark ? 0x1A000000 : 0x0C000000) | rgb, bottom | rgb};
        }
        GradientDrawable glass = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, shade);
        glass.setCornerRadius(dp(context, 18));
        glass.setStroke(dp(context, 1), dark ? (brightBlue ? 0x406EAAEF : 0x38000000 | rgb)
            : brightBlue ? 0x42FFFFFF : 0x39000000 | rgb);
        return new android.graphics.drawable.RippleDrawable(
            android.content.res.ColorStateList.valueOf(dark || brightBlue ? 0x26FFFFFF : 0x19000000),
            glass, null);
    }

    private interface FolderTabSurface {
        void select(View tab);
        void preview(View tab);
        void finishPreview();
        void invalidateSurface();
    }

    private static final class FolderTabGlowDrawer {
        private final View host;
        private final android.graphics.Paint lens = new android.graphics.Paint(3);
        private final android.graphics.PorterDuffXfermode glowMask =
            new android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.DST_IN);
        private final android.graphics.Rect target = new android.graphics.Rect();
        private final android.graphics.Rect viewportBounds = new android.graphics.Rect();
        private final int[] dockPosition = new int[2];
        private final int[] childPosition = new int[2];
        private View selected;
        private View previewTab;

        FolderTabGlowDrawer(View host) {
            this.host = host;
        }

        private void locate(View child, android.graphics.Rect bounds) {
            host.getLocationInWindow(dockPosition);
            child.getLocationInWindow(childPosition);
            int left = childPosition[0] - dockPosition[0];
            int top = childPosition[1] - dockPosition[1];
            bounds.set(left, top, left + child.getWidth(), top + child.getHeight());
        }

        void preview(View tab) {
            previewTab = tab;
            host.invalidate();
        }

        void finishPreview() {
            previewTab = null;
            host.invalidate();
        }

        void select(View tab) {
            if (selected != tab) {
                selected = tab;
                if (previewTab == null && tab.getParent() != null
                        && tab.getParent().getParent() instanceof HorizontalScrollView) {
                    tab.requestRectangleOnScreen(new android.graphics.Rect(0, 0, tab.getWidth(), tab.getHeight()), false);
                }
            }
            host.invalidate();
        }

        void draw(android.graphics.Canvas canvas) {
            if (previewTab != null || selected == null || selected.getWidth() == 0 || !selected.isShown()) return;
            Context context = host.getContext();
            boolean dark = ZaloUi.isDarkMode(context);
            int key = selected instanceof FolderTab tab && tab.compactLabel
                ? tab.displayedKey : (Integer) selected.getTag();
            int color = key >= 2 ? UNDERLINES[colorIndex(prefs(context), key - 2)] : ZaloUi.accentColor(dark);
            locate(selected, target);
            int clip = canvas.save();
            if (selected.getParent() != null
                    && selected.getParent().getParent() instanceof HorizontalScrollView viewport) {
                locate(viewport, viewportBounds);
                canvas.clipRect(viewportBounds);
            }
            boolean glassActive = ZenLiquidGlass.isMessagesGlassActive(context);
            float bottom = Math.min(host.getHeight(), target.bottom + dp(context, 2));
            if (!glassActive) {
                int barH = dp(context, 3);
                lens.setShader(null);
                lens.setXfermode(null);
                lens.setColor(color);
                canvas.drawRect(target.left, bottom - barH, target.right, bottom, lens);
                canvas.restoreToCount(clip);
                return;
            }
            int rgb = color & 0x00FFFFFF;
            int glow = canvas.saveLayer(target.left, target.top, target.right, bottom, null);
            lens.setColor(android.graphics.Color.WHITE);
            lens.setShader(new android.graphics.LinearGradient(0, target.top, 0, bottom,
                rgb, rgb | 0x74000000, android.graphics.Shader.TileMode.CLAMP));
            canvas.drawRect(target.left, target.top, target.right, bottom, lens);
            lens.setShader(new android.graphics.LinearGradient(target.left, 0, target.right, 0,
                new int[] {0, android.graphics.Color.WHITE, android.graphics.Color.WHITE, 0}, new float[] {0f, .16f, .84f, 1f},
                android.graphics.Shader.TileMode.CLAMP));
            lens.setXfermode(glowMask);
            canvas.drawRect(target.left, target.top, target.right, bottom, lens);
            lens.setXfermode(null);
            lens.setShader(null);
            canvas.restoreToCount(glow);
            canvas.restoreToCount(clip);
        }
    }

    private static final class TabDockSurface extends android.widget.FrameLayout
            implements FolderTabSurface {
        private final FolderTabGlowDrawer drawer = new FolderTabGlowDrawer(this);

        TabDockSurface(Context context) {
            super(context);
            setWillNotDraw(false);
        }

        @Override public void preview(View tab) { drawer.preview(tab); }
        @Override public void finishPreview() { drawer.finishPreview(); }
        @Override public void select(View tab) { drawer.select(tab); }
        @Override public void invalidateSurface() { invalidate(); }

        @Override protected void onDraw(android.graphics.Canvas canvas) {
            super.onDraw(canvas);
            drawer.draw(canvas);
        }
    }

    private static final class FolderTab extends Button {
        private static final int LABEL_PADDING_DP = 6;
        private final android.graphics.Paint paint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        private String badge = "";
        private boolean compactLabel;
        private int displayedKey = ALL;
        private int labelLeftInset;

        private final float baseTextSize;
        private final float selectedTextSize;
        private final Typeface baseTypeface;
        private final Typeface selectedTypeface;

        FolderTab(Context context) {
            super(context, null, android.R.attr.borderlessButtonStyle);
            setBackgroundTintList(null);
            setStateListAnimator(null);
            setGravity(android.view.Gravity.CENTER);
            setIncludeFontPadding(false);
            setSingleLine(true);
            setEllipsize(android.text.TextUtils.TruncateAt.END);
            int contactSize = context.getResources().getIdentifier("f5", "dimen", context.getPackageName());
            if (contactSize != 0) setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX,
                context.getResources().getDimension(contactSize));
            else setTextSize(13);
            baseTextSize = getTextSize();
            selectedTextSize = baseTextSize + android.util.TypedValue.applyDimension(
                android.util.TypedValue.COMPLEX_UNIT_SP, 1f, getResources().getDisplayMetrics());
            baseTypeface = CustomFont.forMessageModule(context, Typeface.SANS_SERIF);
            selectedTypeface = CustomFont.forMessageModule(context, Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
            labelLeftInset = dp(context, LABEL_PADDING_DP);
            centerLabel();
        }

        int configureAllLabel() {
            return Math.max(dp(getContext(), TAB_WIDTH_DP), measuredLabelWidth());
        }

        // [Antigravity 2026-12-06] Content-fitted width for custom folder tabs (accounts for bold selected size & badge)
        int preferredTabWidth() {
            int minWidth = dp(getContext(), 64);
            int maxWidth = dp(getContext(), 136);
            return Math.max(minWidth, Math.min(maxWidth, measuredLabelWidth()));
        }

        private int measuredLabelWidth() {
            android.text.TextPaint labelPaint = new android.text.TextPaint(getPaint());
            String label = getText().toString();
            labelPaint.setTypeface(baseTypeface);
            labelPaint.setTextSize(baseTextSize);
            float normalWidth = labelPaint.measureText(label);
            labelPaint.setTypeface(selectedTypeface);
            labelPaint.setTextSize(selectedTextSize);
            int width = (int) Math.ceil(Math.max(normalWidth, labelPaint.measureText(label)));
            return labelLeftInset + width + rightBadgeInset() + dp(getContext(), 4);
        }

        private int badgePillWidth() {
            if (compactLabel || badge.isEmpty()) return 0;
            int diameter = dp(getContext(), UNREAD_DIAMETER_DP);
            paint.setTextSize(dp(getContext(), UNREAD_TEXT_DP));
            int textWidth = (int) Math.ceil(paint.measureText(badge));
            return Math.max(diameter, textWidth + dp(getContext(), 8));
        }

        private int rightBadgeInset() {
            int pill = badgePillWidth();
            return pill == 0 ? labelLeftInset : pill + dp(getContext(), 8);
        }

        void applySelectedTypography(boolean selected) {
            float size = selected ? selectedTextSize : baseTextSize;
            if (getTextSize() != size) setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, size);
            Typeface typeface = selected ? selectedTypeface : baseTypeface;
            if (getTypeface() != typeface) setTypeface(typeface);
        }

        void setUnread(int unread) {
            String value = formatUnreadCount(unread);
            if (badge.equals(value)) return;
            badge = value;
            if (!compactLabel) {
                setContentDescription(unread <= 0 ? getText() : getText() + ", " + unread + " tin nhắn chưa đọc");
            }
            centerLabel();
            // [Antigravity 2026-12-06] Refit folder tab width when unread badge appears/disappears
            if (!compactLabel && getLayoutParams() != null) {
                int targetWidth = Integer.valueOf(ALL).equals(getTag()) ? configureAllLabel() : preferredTabWidth();
                if (getLayoutParams().width < targetWidth) {
                    getLayoutParams().width = targetWidth;
                    requestLayout();
                }
            }
            invalidate();
        }

        void centerLabel() {
            int rightPad = rightBadgeInset();
            if (getPaddingLeft() != labelLeftInset || getPaddingRight() != rightPad) {
                setPadding(labelLeftInset, 0, rightPad, 0);
            }
        }

        @Override protected void onDraw(android.graphics.Canvas canvas) {
            super.onDraw(canvas);
            int state = canvas.save();
            canvas.translate(getScrollX(), getScrollY());
            if (compactLabel || badge.isEmpty()) {
                canvas.restoreToCount(state);
                return;
            }
            float pillHeight = dp(getContext(), UNREAD_DIAMETER_DP);
            float radius = pillHeight / 2f;
            float pillWidth = badgePillWidth();
            float right = getWidth() - dp(getContext(), 4);
            float left = right - pillWidth;
            float cx = (left + right) / 2f;
            float cy = getHeight() / 2f;
            float pulse = app.template.extension.zalo.ui.UnreadGlow.pulse();
            float glowRadius = Math.max(pillWidth, pillHeight) / 2f * (1.35f + .25f * pulse);
            paint.setShader(new android.graphics.RadialGradient(cx, cy, glowRadius,
                new int[]{0x80FF454F, 0x36FF454F, 0x00FF454F}, new float[]{0f, .48f, 1f},
                android.graphics.Shader.TileMode.CLAMP));
            paint.setAlpha(Math.round(34f + 221f * pulse));
            canvas.drawCircle(cx, cy, glowRadius, paint);
            paint.setShader(null);
            if (isShown() && hasWindowFocus() && android.animation.ValueAnimator.areAnimatorsEnabled()) {
                postInvalidateDelayed(32L);
            }
            paint.setColor(UNREAD_COLOR);
            canvas.drawRoundRect(left, cy - radius, right, cy + radius, radius, radius, paint);
            paint.setColor(0xFFFFFFFF);
            paint.setTextAlign(android.graphics.Paint.Align.CENTER);
            paint.setTextSize(dp(getContext(), UNREAD_TEXT_DP));
            canvas.drawText(badge, cx, cy - (paint.ascent() + paint.descent()) / 2f, paint);
            canvas.restoreToCount(state);
        }
    }

    private static void rebindColors(Object screen) {
        if (screen == null) return;
        try {
            Object adapter = screen.getClass().getField("y2").get(screen);
            if (adapter != null) adapter.getClass().getMethod("s").invoke(adapter);
        } catch (ReflectiveOperationException | RuntimeException ignored) { }
    }

    private static final java.util.WeakHashMap<Object, FolderLabel> FOLDER_LABELS = new java.util.WeakHashMap<>();

    public static void bindFolderColor(View row, Object model) {
        String id = conversationId(model);
        SharedPreferences prefs = prefs(row.getContext());
        int folder = id.isEmpty() ? -1 : assignedFolder(prefs, id);
        Integer folderColor = folder < 0 ? null : UNDERLINES[colorIndex(prefs, folder)];
        app.template.extension.zalo.messages.FoldMessages.bindSelectionRow(row, id, folderColor);
        Object module;
        try {
            Object item = row.getClass().getMethod("getMListItemModule").invoke(row);
            if (item == null) return;
            module = item.getClass().getField("Q1").get(item);
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return;
        }
        if (module == null) return;
        FolderLabel previous = FOLDER_LABELS.remove(module);
        FolderLabel label = messageScreen.get() == null || folderColor == null
            ? null : new FolderLabel(row.getContext(), folderColor);
        if (label != null) FOLDER_LABELS.put(module, label);
        if (previous == null ? label != null : label == null || previous.color != label.color) {
            DIRTY_FOLDER_LABELS.add(module);
        }
        if (folder >= 0) hideDuplicateNativeTags(row, model);
    }

    /** Hides Zalo's native Phân loại tag pill row (mChatTagContainer / h1) when the chat belongs to a Zen tab. */
    public static void hideDuplicateNativeTags(View row, Object model) {
        if (row == null || model == null || !enabledForProcess) return;
        if (app.template.extension.zalo.settings.ZenPrefs.stockAppearance(row.getContext())) return;
        String id = conversationId(model);
        if (id.isEmpty()) return;
        SharedPreferences prefs = prefs(row.getContext());
        if (assignedFolder(prefs, id) < 0) return;
        try {
            Object tagContainer = row.getClass().getField("h1").get(row);
            if (tagContainer != null) {
                tagContainer.getClass().getMethod("o0", int.class).invoke(tagContainer, View.GONE);
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) { }
    }

    private static final Set<Object> DIRTY_FOLDER_LABELS =
        Collections.newSetFromMap(new java.util.WeakHashMap<>());

    public static boolean previewUnchanged(Object module, boolean sameText) {
        return !DIRTY_FOLDER_LABELS.remove(module) && sameText;
    }

    private static final class FolderLabel {
        final int color, width, height, gap;

        FolderLabel(Context context, int color) {
            this.color = color;
            width = dp(context, 12) + 3;
            height = dp(context, 8) + 1;
            gap = dp(context, 5);
        }
    }

    public static android.graphics.drawable.Drawable styleUnreadBadge(Object state,
            android.graphics.drawable.Drawable original) {
        if (state == null || original == null || !enabledForProcess) return original;
        final String count;
        try {
            java.lang.reflect.Field configField = state.getClass().getDeclaredField("m");
            configField.setAccessible(true);
            Object config = configField.get(state);
            if (config == null) return original;
            java.lang.reflect.Field textField = config.getClass().getDeclaredField("e");
            textField.setAccessible(true);
            Object text = textField.get(config);
            if (!(text instanceof CharSequence) || !text.toString().matches("[0-9]+[+]?")) return original;
            count = text.toString();
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return original;
        }
        Context context = ZaloEnv.appContext(app.template.extension.zalo.buglog.Patch.CORE);
        if (context == null) return original;
        boolean avatarBadge = app.template.extension.zalo.messages.ConversationRowLayout.isAvatarBadgeState(state);
        float density = context.getResources().getDisplayMetrics().density;
        int strokePx = avatarBadge ? Math.max(1, Math.round(1.5f * density)) : 0;
        int diameter = dp(context, UNREAD_DIAMETER_DP) + strokePx;
        android.graphics.Paint textPaint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        textPaint.setTextSize(dp(context, UNREAD_TEXT_DP));
        int desiredWidth = Math.max(diameter,
            (int) Math.ceil(textPaint.measureText(count)) + dp(context, 8) + strokePx);
        int ringColor = avatarBadge ? ZaloUi.surface(context, ZaloUi.isDarkMode(context)) : 0;
        return new android.graphics.drawable.GradientDrawable() {
            private final android.graphics.Paint badgePaint = new android.graphics.Paint(3);
            private final android.graphics.Paint strokePaint =
                new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);

            @Override public int getIntrinsicWidth() { return desiredWidth; }
            @Override public int getIntrinsicHeight() { return diameter; }
            @Override public boolean getPadding(android.graphics.Rect padding) { return original.getPadding(padding); }

            @Override public void draw(android.graphics.Canvas canvas) {
                android.graphics.Rect bounds = getBounds();
                badgePaint.setColor(UNREAD_COLOR);
                float halfHeight = Math.min(diameter, bounds.height()) / 2f;
                float halfWidth = Math.min(desiredWidth, bounds.width()) / 2f;
                if (halfWidth <= 0 || halfHeight <= 0) return;
                if (count.length() == 1) halfHeight = halfWidth = Math.min(halfWidth, halfHeight);
                float cx = bounds.exactCenterX();
                float cy = bounds.exactCenterY();
                float fillHalfW = Math.max(0f, halfWidth - strokePx);
                float fillHalfH = Math.max(0f, halfHeight - strokePx);
                float fillRadius = Math.min(fillHalfW, fillHalfH);
                canvas.drawRoundRect(cx - fillHalfW, cy - fillHalfH, cx + fillHalfW, cy + fillHalfH,
                    fillRadius, fillRadius, badgePaint);
                if (strokePx > 0) {
                    strokePaint.setStyle(android.graphics.Paint.Style.STROKE);
                    strokePaint.setStrokeWidth(strokePx);
                    strokePaint.setColor(ringColor);
                    float ringHalf = strokePx / 2f;
                    float strokeHalfW = Math.max(0f, halfWidth - ringHalf);
                    float strokeHalfH = Math.max(0f, halfHeight - ringHalf);
                    float strokeRadius = Math.min(strokeHalfW, strokeHalfH);
                    canvas.drawRoundRect(cx - strokeHalfW, cy - strokeHalfH,
                        cx + strokeHalfW, cy + strokeHalfH, strokeRadius, strokeRadius, strokePaint);
                }
            }
        };
    }

    public static void styleUnreadBadgeText(Object badge) {
        if (!enabledForProcess) return;
        try {
            Class<?> type = badge.getClass();
            java.lang.reflect.Field stateField = type.getDeclaredField("I1");
            stateField.setAccessible(true);
            Object state = stateField.get(badge);
            if (state == null) return;
            java.lang.reflect.Field configField = state.getClass().getDeclaredField("m");
            configField.setAccessible(true);
            Object config = configField.get(state);
            if (config == null) return;
            java.lang.reflect.Field labelField = config.getClass().getDeclaredField("e");
            labelField.setAccessible(true);
            Object label = labelField.get(config);
            if (!(label instanceof CharSequence) || !label.toString().matches("[0-9]+[+]?")) return;
            java.lang.reflect.Field textField = type.getDeclaredField("K1");
            textField.setAccessible(true);
            Object text = textField.get(badge);
            Context context = ZaloEnv.appContext(app.template.extension.zalo.buglog.Patch.CORE);
            if (text != null && context != null) {
                text.getClass().getMethod("K0", float.class).invoke(text,
                    (float) dp(context, UNREAD_TEXT_DP));
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) { }
    }

    public static CharSequence withFolderLabel(Object module, CharSequence preview) {
        FolderLabel label = FOLDER_LABELS.get(module);
        return label == null ? preview : withFolderLabel(label, preview);
    }

    public static CharSequence withFolderLabel(Context context, int color, CharSequence text) {
        return color == 0 ? text : withFolderLabel(new FolderLabel(context, color), text);
    }

    private static final class FolderLabelSpan extends android.text.style.ReplacementSpan {
        private final int width, height, gap, color;
        private final android.graphics.Path tag = new android.graphics.Path();

        FolderLabelSpan(int width, int height, int gap, int color) {
            this.width = width;
            this.height = height;
            this.gap = gap;
            this.color = color;
        }

        @Override public int getSize(android.graphics.Paint paint, CharSequence text, int start, int end,
                                     android.graphics.Paint.FontMetricsInt metrics) {
            return width + gap;
        }

        @Override public void draw(android.graphics.Canvas canvas, CharSequence text, int start, int end,
                                   float x, int top, int baseline, int bottom, android.graphics.Paint paint) {
            float center = baseline + (paint.ascent() + paint.descent()) / 2f;
            float half = height / 2f;
            tag.rewind();
            tag.moveTo(x, center - half);
            tag.lineTo(x + width - half, center - half);
            tag.lineTo(x + width, center);
            tag.lineTo(x + width - half, center + half);
            tag.lineTo(x, center + half);
            tag.close();
            int original = paint.getColor();
            paint.setColor(color);
            canvas.drawPath(tag, paint);
            paint.setColor(original);
        }
    }

    private static CharSequence withFolderLabel(FolderLabel label, CharSequence preview) {
        if (android.text.TextUtils.isEmpty(preview)) return preview;
        // Strip any existing Zen FolderLabelSpan prefix so repeated preview binds never double-stamp the tag stick
        CharSequence clean = preview;
        if (preview instanceof android.text.Spanned spanned) {
            FolderLabelSpan[] existing = spanned.getSpans(0, Math.min(2, spanned.length()), FolderLabelSpan.class);
            if (existing != null && existing.length > 0 && spanned.length() > 0 && spanned.charAt(0) == '\uFFFC') {
                clean = spanned.subSequence(1, spanned.length());
            }
        }
        if (android.text.TextUtils.isEmpty(clean)) return clean;
        android.text.SpannableStringBuilder text = new android.text.SpannableStringBuilder("\uFFFC");
        text.append(clean);
        text.setSpan(new FolderLabelSpan(label.width, label.height, label.gap, label.color),
            0, 1, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return text;
    }

    static int allUnreadCount(Context context) {
        try {
            return unreadTotals(context.getClassLoader(), folderAssignments(prefs(context)))[COUNT + 2];
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) {
            return -1;
        }
    }

    private static int[] unreadTotals(ClassLoader loader, java.util.Map<String, Integer> assignments)
            throws ReflectiveOperationException {
        int[] totals = new int[COUNT + 3];
        totals[COUNT + 2] = strangerBoxUnreadCount(loader);
        java.util.Map<String, Integer> unread = readUnreadCounts(loader);
        if (unread.isEmpty()) return totals;

        java.lang.reflect.Method nativeRows = null;
        Object manager = null;
        try {
            manager = Class.forName("gng", false, loader).getMethod("s").invoke(null);
            nativeRows = manager.getClass().getMethod("q", int.class);
        } catch (ReflectiveOperationException | RuntimeException legacy) {
            manager = Class.forName("s76", false, loader).getMethod("a").invoke(null);
            nativeRows = manager.getClass().getMethod("v", int.class);
        }
        java.util.Map<String, Integer> groups = new java.util.HashMap<>(assignments);
        for (int nativeIndex = 0; nativeIndex < 2; nativeIndex++) {
            Object result = nativeRows.invoke(manager, nativeIndex);
            if (!(result instanceof List<?>)) continue;
            for (Object row : (List<?>) result) {
                String id = conversationId(row);
                if (!id.isEmpty()) groups.putIfAbsent(id, COUNT + nativeIndex);
            }
        }

        for (java.util.Map.Entry<String, Integer> entry : unread.entrySet()) {
            int count = entry.getValue();
            if (count <= 0) continue;
            Integer tab = groups.get(entry.getKey());
            if (tab == null || tab < 0 || tab >= COUNT + 2) continue;
            totals[tab] = (int) Math.min(Integer.MAX_VALUE, (long) totals[tab] + count);
            totals[COUNT + 2] = (int) Math.min(Integer.MAX_VALUE, (long) totals[COUNT + 2] + count);
        }
        return totals;
    }

    private static java.util.Map<String, Integer> readUnreadCounts(ClassLoader loader) throws ReflectiveOperationException {
        Object unreadStore;
        try {
            unreadStore = Class.forName("yvr", false, loader).getMethod("j").invoke(null);
        } catch (ClassNotFoundException | NoSuchMethodException legacy) {
            unreadStore = Class.forName("war", false, loader).getMethod("b").invoke(null);
        }
        java.util.Map<String, Integer> snapshot = new java.util.HashMap<>();
        Object countsObj = unreadStore.getClass().getField("e").get(unreadStore);
        if (countsObj instanceof java.util.Map<?, ?> countsMap) {
            synchronized (countsMap) {
                for (java.util.Map.Entry<?, ?> entry : countsMap.entrySet()) {
                    if (entry.getKey() instanceof String id && entry.getValue() instanceof Integer count && count > 0) {
                        snapshot.put(id, count);
                    }
                }
            }
        }
        try {
            Object markedObj = unreadStore.getClass().getField("f").get(unreadStore);
            if (markedObj instanceof java.util.Map<?, ?> markedMap) {
                synchronized (markedMap) {
                    for (java.util.Map.Entry<?, ?> entry : markedMap.entrySet()) {
                        if (entry.getKey() instanceof String id && entry.getValue() instanceof Integer state
                                && state == 0 && !snapshot.containsKey(id)) {
                            snapshot.put(id, 1);
                        }
                    }
                }
            }
        } catch (NoSuchFieldException | SecurityException ignored) { }
        return snapshot;
    }

    private static boolean isStrangerBox(Object row) {
        if (row == null) return false;
        String name = row.getClass().getName();
        return name.equals("enp") || name.equals("n3p");
    }

    private static int strangerBoxUnreadCount(ClassLoader loader) {
        try {
            for (List<?> rows : latestRows.values()) {
                for (Object row : rows) {
                    if (isStrangerBox(row)) return readStrangerUnreadFromRow(loader, row);
                }
            }
            for (Object row : allRows(loader, Collections.emptyList())) {
                if (isStrangerBox(row)) return readStrangerUnreadFromRow(loader, row);
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            // Other unread counts remain available if Zalo's box counter cannot be read.
        }
        return 0;
    }

    private static int readStrangerUnreadFromRow(ClassLoader loader, Object row) throws ReflectiveOperationException {
        Object lazyCounter = row.getClass().getField("h").get(row);
        Object counter = lazyCounter.getClass().getMethod("getValue").invoke(lazyCounter);
        if (row.getClass().getName().equals("enp")) {
            Object store = counter.getClass().getField("d").get(counter);
            return store == null ? 0 : Math.max(0, store.getClass().getField("c").getInt(store));
        }
        Class<?> boxType = Class.forName("kf2", false, loader);
        Object request = Class.forName("g6b", false, loader).getConstructor(boxType)
            .newInstance(boxType.getField("StrangerBox").get(null));
        Object count = counter.getClass().getMethod("p1", Object.class).invoke(counter, request);
        return count == null ? 0 : Math.max(0, count.getClass().getField("a").getInt(count));
    }

    private static void addMatching(Object row, int active, java.util.Map<String, Integer> assignments,
                                    java.util.Map<String, Object> result) {
        String id = conversationId(row);
        if (assignments.getOrDefault(id, -1) == active) result.putIfAbsent(id, row);
    }

    private static String conversationId(Object row) {
        if (row == null) return "";
        String name = row.getClass().getName();
        try {
            if (name.endsWith(".Conversation")) {
                String key = (String) row.getClass().getField("b").get(row);
                return key == null ? "" : key;
            }
            if (!name.equals("g74") && !name.equals("r24")) {
                Object key = row.getClass().getMethod("e").invoke(row);
                return key instanceof String ? (String) key : "";
            }
            Object item = row.getClass().getField("f").get(row);
            if (item != null) {
                String key = (String) item.getClass().getField("b").get(item);
                if (key != null && !key.isEmpty()) return key;
            }
            String profile = (String) row.getClass().getMethod("e").invoke(row);
            return profile == null ? "" : profile;
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return "";
        }
    }
}
