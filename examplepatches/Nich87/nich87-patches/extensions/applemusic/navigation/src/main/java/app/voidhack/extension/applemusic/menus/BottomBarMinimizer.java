package app.voidhack.extension.applemusic.menus;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Rect;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.animation.PathInterpolator;

import app.voidhack.extension.applemusic.shared.CompactBottomBarRow;
import app.voidhack.extension.applemusic.shared.MusicReflection;
import app.voidhack.extension.applemusic.settings.PatchSettings;
import app.voidhack.extension.applemusic.settings.SettingsSection;

public final class BottomBarMinimizer implements View.OnAttachStateChangeListener,
        ViewTreeObserver.OnPreDrawListener, ViewTreeObserver.OnGlobalLayoutListener,
        SharedPreferences.OnSharedPreferenceChangeListener {
    public static void contributeSettings(SettingsSection section) {
        SharedPreferences preferences = PatchSettings.appearancePreferences(section.activity);
        section.addSwitch(
                PatchSettings.label(section.activity, "minimize_bottom_bar"),
                PatchSettings.label(section.activity, "minimize_bottom_bar_summary"),
                preferences.getBoolean(PatchSettings.MINIMIZE_BOTTOM_BAR, true),
                checked -> {
                    preferences.edit().putBoolean(PatchSettings.MINIMIZE_BOTTOM_BAR, checked).apply();
                    section.refresh.run();
                });
        if (preferences.getBoolean(PatchSettings.MINIMIZE_BOTTOM_BAR, true)) {
            MenuSettings.addMinimizedLeftTabRow(section.page, section.group, section.refresh);
        }
    }
    private static int tagKey = View.NO_ID;
    private final BottomBarMinimizePolicy<View> policy;
    private final Rect hit = new Rect();
    private final ViewGroup root;
    private final View sheet;
    private final View coordinator;
    private final ViewGroup navigation;
    private final SharedPreferences preferences;
    private final BottomBarScrollListener scrollListener;
    private final CompactBottomBarRow row;
    private final int searchId;
    private final int contentId;
    private final int backgroundId;
    private final float density;
    private View decor;
    private ViewTreeObserver observer;
    private View content;
    private View background;
    private int backgroundRetries;
    private boolean backgroundHidden;
    private View lyrics;
    private View minimizedFrom;
    private int fixedTabId;
    private ValueAnimator animator;
    private float progress;
    private boolean enabled;
    private boolean layoutPending;

    private BottomBarMinimizer(ViewGroup root, ViewGroup navigation, View sheet, View host, View coordinator) {
        this.root = root;
        policy = new BottomBarMinimizePolicy<>(this::postLyrics);
        this.navigation = navigation;
        this.sheet = sheet;
        this.coordinator = coordinator;
        preferences = PatchSettings.appearancePreferences(root.getContext());
        density = root.getResources().getDisplayMetrics().density;
        searchId = id(root, "top_level_search_page");
        contentId = id(root, "mini_player_content");
        backgroundId = id(root, "background_layers");
        scrollListener = new BottomBarScrollListener(this, host);
        row = createRow(root, navigation, coordinator);
    }

    private static int id(View root, String name) {
        return root.getResources().getIdentifier(name, "id", root.getContext().getPackageName());
    }

    public static void install(View view) {
        if (!(view instanceof ViewGroup root)
                || !(root.findViewById(id(root, "bottom_nav_view")) instanceof ViewGroup navigation)) return;
        View host = root.findViewById(id(root, "tab_navigation_host"));
        View sheet = root.findViewById(id(root, "player_sheet_container"));
        View coordinator = root.findViewById(id(root, "player_coordinator"));
        if (host == null || sheet == null || coordinator == null || sheet.getTag(host.getId()) != null) return;
        tagKey = host.getId();
        BottomBarMinimizer controller = new BottomBarMinimizer(root, navigation, sheet, host, coordinator);
        sheet.setTag(tagKey, controller);
        root.addOnAttachStateChangeListener(controller);
        if (root.isAttachedToWindow()) controller.onViewAttachedToWindow(root);
    }

    public static void afterTouch(Activity activity, MotionEvent event) {
        View decor = activity.getWindow().peekDecorView();
        if (tagKey != View.NO_ID && decor != null && decor.getTag(tagKey) instanceof BottomBarMinimizer controller
                && controller.policy.canMinimize()) controller.scrollListener.afterTouch(event);
    }

    static int settleDuration(View view, int dy) {
        if (tagKey == View.NO_ID || view == null || !(view.getTag(tagKey) instanceof BottomBarMinimizer bar)
                || view != bar.sheet || !bar.row.active() || !ValueAnimator.areAnimatorsEnabled()) return 0;
        return BottomBarMinimizePolicy.settleDuration(dy, bar.row.slideProgress());
    }

    public static void onSheetSlide(View sheet, float offset) {
        if (tagKey == View.NO_ID || !(sheet.getTag(tagKey) instanceof BottomBarMinimizer controller)) return;
        if (offset > 0f) controller.suspend();
        controller.row.slide(offset);
    }

    public static void onSheetState(View sheet, int state) {
        if (tagKey == View.NO_ID || !(sheet.getTag(tagKey) instanceof BottomBarMinimizer controller)) return;
        if (state == 4) {
            if (controller.policy.setSheetCollapsed(true)) {
                controller.row.slide(0f);
                if (controller.row.active()) controller.animate();
            }
        } else {
            controller.suspend();
            if (state == 3) controller.row.slide(1f);
            else if (state == 5) controller.reset();
        }
    }

    // Only defer the lyrics fragment's scheduled UI tick. Replaying it reads
    // the current playback position and schedules the next line normally.
    public static boolean deferLyrics(View view, Runnable tick) {
        if (tagKey == View.NO_ID || view == null || !view.isShown()) return false;
        for (ViewParent parent = view.getParent(); parent instanceof View ancestor; parent = parent.getParent()) {
            if (!(ancestor.getTag(tagKey) instanceof BottomBarMinimizer bar) || ancestor != bar.sheet) continue;
            if (!bar.policy.deferLyrics(tick)) return false;
            if (bar.lyrics != view) {
                if (bar.lyrics != null) bar.lyrics.removeOnAttachStateChangeListener(bar);
                bar.lyrics = view;
                view.addOnAttachStateChangeListener(bar);
            }
            return true;
        }
        return false;
    }

    private void postLyrics(Runnable runnable) {
        root.post(() -> {
            if (lyrics == null || !lyrics.isAttachedToWindow() || !lyrics.isShown()
                    || lyrics.getWindowVisibility() != View.VISIBLE) {
                policy.discardLyrics();
            }
            runnable.run();
        });
    }

    private void suspend() {
        if (!policy.setSheetCollapsed(false)) return;
        restoreBackground();
        scrollListener.reset();
        minimizedFrom = null;
        if (animator != null) animator.cancel();
    }

    public static boolean keepBackgroundPaused(View view) {
        if (tagKey == View.NO_ID || view.getVisibility() != View.INVISIBLE) return false;
        for (ViewParent parent = view.getParent(); parent instanceof View ancestor; parent = parent.getParent()) {
            if (ancestor.getTag(tagKey) instanceof BottomBarMinimizer bar && ancestor == bar.sheet) {
                return bar.background == view && bar.backgroundHidden;
            }
        }
        return false;
    }

    // Restoring visibility restarts the native artwork blur, even at zero alpha.
    // Keep it paused across tab changes and both sizes of the bottom bar.
    private void updateBackground() {
        if (background == null) return;
        if (!policy.shouldPauseBackground(background.getAlpha(), backgroundHidden)) {
            restoreBackground();
        } else if (background.getVisibility() == View.VISIBLE) {
            backgroundHidden = true;
            background.setVisibility(View.INVISIBLE);
        }
    }

    private void restoreBackground() {
        if (!backgroundHidden) return;
        backgroundHidden = false;
        if (background.getVisibility() == View.INVISIBLE) background.setVisibility(View.VISIBLE);
    }

    @Override public void onViewAttachedToWindow(View view) {
        if (view != root) return;
        decor = root.getRootView();
        decor.setTag(tagKey, this);
        observer = root.getViewTreeObserver();
        observer.addOnPreDrawListener(this);
        observer.addOnGlobalLayoutListener(this);
        preferences.registerOnSharedPreferenceChangeListener(this);
        onSharedPreferenceChanged(preferences, PatchSettings.MINIMIZE_BOTTOM_BAR);
    }

    @Override public void onViewDetachedFromWindow(View view) {
        if (lyrics != null) {
            lyrics.removeOnAttachStateChangeListener(this);
            lyrics = null;
            policy.discardLyrics();
        }
        if (view != root) return;
        preferences.unregisterOnSharedPreferenceChangeListener(this);
        if (observer.isAlive()) {
            observer.removeOnPreDrawListener(this);
            observer.removeOnGlobalLayoutListener(this);
        }
        observer = null;
        if (decor.getTag(tagKey) == this) decor.setTag(tagKey, null);
        decor = null;
        restoreBackground();
        background = null;
        reset();
        row.release();
        content = null;
        policy.updateTabs(null, null, null);
    }

    @Override public void onSharedPreferenceChanged(SharedPreferences store, String key) {
        if (key != null && !PatchSettings.MINIMIZED_LEFT_TAB.equals(key)
                && !PatchSettings.MINIMIZE_BOTTOM_BAR.equals(key)) return;
        String fixed = store.getString(PatchSettings.MINIMIZED_LEFT_TAB, "");
        fixedTabId = fixed.isEmpty() ? View.NO_ID : id(root, fixed);
        enabled = store.getBoolean(PatchSettings.MINIMIZE_BOTTOM_BAR, true);
        policy.setEnabled(enabled);
        if (!enabled) restoreBackground();
        reset();
        root.invalidate();
    }

    private void updateTabs() {
        View active = null;
        View fixed = null;
        View search = null;
        // Resolve the choice against the current menu. Storefront and visibility
        // changes can remove a destination or change its position at any time.
        if (navigation.getChildAt(0) instanceof ViewGroup menu) {
            for (int index = 0; index < menu.getChildCount(); index++) {
                View item = menu.getChildAt(index);
                if (!item.isEnabled() || item.getVisibility() != View.VISIBLE) continue;
                if (item.isSelected()) active = item;
                if (item.getId() == fixedTabId) fixed = item;
                if (item.getId() == searchId) search = item;
            }
        }
        if (policy.updateTabs(active, fixed, search)) reset();
    }

    @Override public void onGlobalLayout() {
        // The host can lay out the original full-width player again, e.g. on a track change.
        layoutPending = row.active();
        if (enabled && content != null && background == null && backgroundRetries > 0) {
            backgroundRetries--;
            background = sheet.findViewById(backgroundId);
        }
    }

    @Override public boolean onPreDraw() {
        if (!enabled) return true;
        View current = content == null || !content.isAttachedToWindow() ? sheet.findViewById(contentId) : content;
        if (current != content) {
            reset();
        } else if (minimizedFrom != null && !minimizedFrom.isShown()) {
            // Opening details replaces the list, but the compact row belongs to the tab.
            scrollListener.reset();
            minimizedFrom = null;
            policy.onScrollSourceHidden();
        }
        if (current != content || (background != null && !background.isAttachedToWindow())) {
            restoreBackground();
            content = current;
            background = current == null ? null : sheet.findViewById(backgroundId);
            backgroundRetries = 4;
        }
        updateTabs();
        boolean visible = content != null && content.isShown() && content.getAlpha() > 0f
                && coordinator.getAlpha() > 0f && content.getGlobalVisibleRect(hit)
                && navigation.getTranslationY() < 1f && navigation.getVisibility() != View.GONE
                && (row.active() || navigation.isShown());
        policy.setMiniPlayerVisible(visible);
        updateBackground();
        if (policy.sheetCollapsed() && !policy.canMinimize()) {
            if (row.active()) reset();
        } else if (row.active()) {
            row.updateColors();
            if (layoutPending) row.layout(progress);
            row.refreshGlass();
        }
        row.updateTransition(content);
        layoutPending = false;
        return true;
    }

    boolean excluded(int touchX, int touchY) {
        return (sheet.getGlobalVisibleRect(hit) && hit.contains(touchX, touchY))
                || (navigation.getGlobalVisibleRect(hit) && hit.contains(touchX, touchY))
                || row.hitButton(hit, touchX, touchY);
    }

    void scroll(View source, float delta, boolean atTop) {
        BottomBarMinimizePolicy.State before = policy.state();
        policy.onScroll(delta / density, atTop);
        minimizedFrom = policy.state() == BottomBarMinimizePolicy.State.MINIMIZED ? source : null;
        if (before != policy.state()) animate();
    }

    private void openTab(View item) {
        if (item != null && !item.isSelected() && item.isAttachedToWindow()
                && item.isEnabled() && item.getVisibility() == View.VISIBLE) {
            reset();
            item.performClick();
        } else {
            scrollListener.reset();
            minimizedFrom = null;
            policy.expand();
            animate();
        }
    }

    private void reset() {
        scrollListener.reset();
        minimizedFrom = null;
        policy.expand();
        if (animator != null) animator.cancel();
        progress = 0f;
        row.restore();
    }

    private void animate() {
        boolean minimizing = policy.state() == BottomBarMinimizePolicy.State.MINIMIZED;
        if (animator != null) animator.cancel();
        if (minimizing && !row.active() && !row.begin(content, policy.leftTab(), policy.rightTab())) {
            minimizedFrom = null;
            policy.expand();
            return;
        }
        float goal = minimizing ? 1f : 0f;
        if (!ValueAnimator.areAnimatorsEnabled() || goal == progress) {
            apply(goal);
            return;
        }
        animator = ValueAnimator.ofFloat(progress, goal);
        animator.setDuration(Math.round((minimizing ? 480 : 400) * Math.sqrt(Math.abs(goal - progress))));
        animator.setInterpolator(new PathInterpolator(0.24f, 0.7f, 0.24f, 1f));
        animator.addUpdateListener(value -> apply((float) value.getAnimatedValue()));
        animator.start();
    }

    private void apply(float value) {
        progress = value;
        if (value == 0f && policy.state() == BottomBarMinimizePolicy.State.EXPANDED) row.restore();
        else row.layout(value);
    }

    private CompactBottomBarRow createRow(ViewGroup root, View navigation, View coordinator) {
        try {
            return (CompactBottomBarRow) MusicReflection.create(
                    "app.voidhack.extension.applemusic.glass.CompactBottomBar", root, navigation, coordinator,
                    (Runnable) () -> openTab(policy.leftTab()), (Runnable) () -> openTab(policy.rightTab()));
        } catch (ReflectiveOperationException error) { throw new IllegalStateException(error); }
    }
}
