package app.smartlife.extension.glass;

import android.os.Build;
import android.os.SystemClock;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.TabWidget;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Turns the stacked tab bar into a floating capsule: the tab content is stretched to the bottom
 * of the screen so it can be seen (and refracted) through the glass, and the scrolling lists of
 * each tab get extra bottom padding so their last items can still be scrolled above the bar.
 *
 * Tabs whose page has no vertical scrolling view (web tabs, for example) get the padding on the
 * page root instead, so nothing ends up hidden under the bar.
 */
final class GlassLayout implements ViewTreeObserver.OnGlobalLayoutListener {
    private static final float PADDING_DP = 4f;
    /** Capsule height, about the same as the Apple Music glass bar. */
    private static final float MIN_HEIGHT_DP = 64f;
    /** Upper bound for the height taken from the tab views, in case one measures oddly. */
    private static final float MAX_HEIGHT_DP = 112f;
    private static final float MAX_ITEM_WIDTH_DP = 96f;
    /** Views the app adds over the system navigation bar have at least this elevation. */
    private static final float SCRIM_MIN_ELEVATION = 1000f;
    /**
     * More consecutive layout passes than this in which something had to be set back to the
     * value this class already set before (the app undid it) means a fight with the app.
     */
    private static final int MAX_FIGHTING_PASSES = 20;
    /**
     * Safety net for changes that never settle without repeating a value. Far above any
     * animation the app runs (the AI entry, the keyboard), which are a few dozen frames.
     */
    private static final int MAX_CHANGING_PASSES = 600;
    /** How long to leave the layout alone after a fight before adjusting it again. */
    private static final long PAUSE_MS = 2000;
    /** The tab pages are scanned at most this often while nothing about them changes. */
    private static final long SCAN_INTERVAL_MS = 500;
    /** The class the home screen pads by the navigation bar height when drawn edge-to-edge. */
    private static final String FIT_SYSTEM_LAYOUT = "InterceptFitSystemFrameLayout";
    /** Id of the FrameLayout the app puts the AI entry in (HeyEntryHostController). */
    private static final String AI_ENTRY_HOST = "hometab_hey_entry_host";

    private final TabWidget navigation;
    private final GlassBackdropLayout content;
    private final View divider;
    private final float density;
    private final int sideMargin;
    private final int bottomGap;
    private final int[] location = new int[2];
    private final int[] rootLocation = new int[2];
    /** Original bottom padding and clipToPadding of each padded view. */
    private final Map<View, Original> padded = new WeakHashMap<>();
    /** The AI-entry padding listener removed from each list (see takeOverRetreatTarget). */
    private final Map<View, View.OnLayoutChangeListener> releasedRetreatTargets = new WeakHashMap<>();
    /** Resource id of the AI entry host; 0 before it is looked up, NO_ID if missing. */
    private int aiEntryId;
    private ViewTreeObserver observer;
    private boolean applied;
    private int changingPasses;
    private int fightingPasses;
    /** The value last set for each thing this class sets, to tell a fight from progress. */
    private final Map<String, Integer> written = new HashMap<>();
    /** Whether this pass set something back to the value it was already set to before. */
    private boolean undone;
    /** What the last layout pass changed, reported if the layout never settles. */
    private String lastChange;
    /** Set while the app keeps undoing our changes: pause adjusting instead of spinning. */
    private boolean paused;
    private final Runnable resume = () -> {
        paused = false;
        changingPasses = 0;
        fightingPasses = 0;
        written.clear();
        onGlobalLayout();
    };
    /** Key of what the tab pages looked like at the last scan, and when that was. */
    private int scanKey;
    private long scannedAt;
    private boolean scanScheduled;
    private boolean forceScan;
    private final Runnable deferredScan = () -> {
        scanScheduled = false;
        forceScan = true;
        onGlobalLayout();
    };
    /** Key of the tab views the natural height was measured for, and that height. */
    private int naturalKey;
    private int naturalHeight;

    GlassLayout(TabWidget navigation, GlassBackdropLayout content, View divider) {
        this.navigation = navigation;
        this.content = content;
        this.divider = divider;
        density = navigation.getResources().getDisplayMetrics().density;
        sideMargin = dp(LiquidGlass.sideMarginDp());
        bottomGap = dp(LiquidGlass.bottomMarginDp());
    }

    private int dp(float value) {
        return Math.round(value * density);
    }

    void apply() {
        if (applied) return;
        applied = true;
        if (content.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) content.getLayoutParams();
            if (params.bottomMargin != 0) {
                params.bottomMargin = 0;
                content.setLayoutParams(params);
            }
        }
        navigation.setStripEnabled(false);
        // The tab views may be taller than the padded area; let them draw into the padding
        // instead of cutting off their labels.
        navigation.setClipToPadding(false);
        ViewGroup.LayoutParams params = navigation.getLayoutParams();
        if (params instanceof FrameLayout.LayoutParams) {
            FrameLayout.LayoutParams frame = (FrameLayout.LayoutParams) params;
            frame.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
            frame.height = dp(MIN_HEIGHT_DP);
            frame.bottomMargin = bottomGap;
            navigation.setLayoutParams(frame);
        }
        hideDivider();
    }

    void attach() {
        if (observer != null) return;
        observer = content.getViewTreeObserver();
        observer.addOnGlobalLayoutListener(this);
    }

    void detach() {
        if (observer != null && observer.isAlive()) observer.removeOnGlobalLayoutListener(this);
        observer = null;
        navigation.removeCallbacks(resume);
        navigation.removeCallbacks(deferredScan);
        scanScheduled = false;
        // Reset the loop guard as resume would: a pause cut short by the detach must not leave
        // the counters past their limits, or the first change after re-attaching pauses again.
        paused = false;
        changingPasses = 0;
        fightingPasses = 0;
        written.clear();
    }

    private void hideDivider() {
        // INavBar.e() can recolor and resize the divider later, but never shows it again.
        if (divider != null && divider.getVisibility() != View.GONE) divider.setVisibility(View.GONE);
    }

    @Override public void onGlobalLayout() {
        try {
            if (paused) {
                hideDivider();
                return;
            }
            lastChange = null;
            undone = false;
            boolean changed = freeSystemBarArea();
            changed |= layoutCapsule();
            changed |= stackAiEntry();
            if (!changed && navigation.getHeight() > 0) {
                changed = scanPages(coveredHeight());
            }
            guardAgainstLoops(changed);
        } catch (Throwable t) {
            Log.e(LiquidGlass.TAG, "Liquid glass layout failed", t);
        }
    }

    /**
     * Records that {@code what} was set to {@code value}. Setting the same value again means
     * something undid it since, which is how a fight with the app shows up; a value that keeps
     * moving (an animation) is progress, not a fight.
     */
    private void changed(String what, int value) {
        if (lastChange == null) lastChange = what;
        Integer before = written.put(what, value);
        if (before != null && before == value) undone = true;
    }

    private static String key(String what, View view) {
        return what + " of " + name(view) + "@" + Integer.toHexString(System.identityHashCode(view));
    }

    /**
     * The "Hey Tuya" AI entry (shown on the home and smart tabs while "Hide AI assistant" is
     * off): a FrameLayout the app adds to fl_main with gravity bottom and a bottom margin of the
     * tab bar height, so it sits on top of the stock bar. Null when it is not shown.
     */
    private View aiEntry() {
        if (aiEntryId == 0) {
            aiEntryId = navigation.getResources().getIdentifier(
                    AI_ENTRY_HOST, "id", navigation.getContext().getPackageName());
            if (aiEntryId == 0) aiEntryId = View.NO_ID;
        }
        if (aiEntryId == View.NO_ID) return null;
        View entry = navigation.getRootView().findViewById(aiEntryId);
        return entry != null && entry.getVisibility() == View.VISIBLE ? entry : null;
    }

    /**
     * Stacks the AI entry right on top of the floating capsule, like Apple Music's mini player
     * above its glass tab bar. The app only knows the bar height, which leaves the entry
     * overlapping the lifted capsule. It puts its margin back when the tab bar is laid out
     * again; this just corrects it on the next pass.
     */
    private boolean stackAiEntry() {
        View entry = aiEntry();
        if (entry == null || navigation.getHeight() == 0
                || !(entry.getLayoutParams() instanceof FrameLayout.LayoutParams)
                || !(entry.getParent() instanceof View)
                || !(navigation.getParent() instanceof View)) return false;
        View parent = (View) entry.getParent();
        parent.getLocationInWindow(location);
        int parentBottom = location[1] + parent.getHeight() - parent.getPaddingBottom();
        // From the layout position, not the drawn one: the capsule may be scaled while pressed.
        ((View) navigation.getParent()).getLocationInWindow(rootLocation);
        int barTop = rootLocation[1] + navigation.getTop();
        int margin = Math.max(0, parentBottom - barTop);
        FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) entry.getLayoutParams();
        if (params.bottomMargin == margin) return false;
        params.bottomMargin = margin;
        entry.setLayoutParams(params);
        changed("AI entry position", margin);
        return true;
    }

    /**
     * How far the floating capsule, and the AI entry above it, reach into the tab content from
     * its bottom edge.
     */
    private int coveredHeight() {
        int covered = content.getBottom() - navigation.getTop();
        View entry = aiEntry();
        if (entry != null && entry.getHeight() > 0) {
            entry.getLocationInWindow(location);
            content.getLocationInWindow(rootLocation);
            covered = Math.max(covered, rootLocation[1] + content.getHeight() - location[1]);
        }
        return Math.max(0, covered);
    }

    /**
     * The app pads the lists it registers as "retreat targets" by the AI entry height itself,
     * and an OnLayoutChangeListener (stored as a tag under the entry host id) puts that value
     * back on every layout, which would fight the padding here. That listener is removed (the
     * tag stays, so the app does not add it again) and the list is padded from 0 instead: the
     * padding here already covers the entry. Returns true for such a list.
     *
     * The app's unregisterRetreatTarget clears the tag, and a later registerRetreatTarget
     * (leaving the tab and coming back) adds a new listener and tag to the same list, so the
     * listener removed is remembered per list and any other one found under the tag is removed.
     */
    private boolean takeOverRetreatTarget(View view) {
        if (aiEntryId == 0 || aiEntryId == View.NO_ID) return false;
        Object tag = view.getTag(aiEntryId);
        if (!(tag instanceof View.OnLayoutChangeListener)) return false;
        View.OnLayoutChangeListener listener = (View.OnLayoutChangeListener) tag;
        if (releasedRetreatTargets.get(view) != listener) {
            view.removeOnLayoutChangeListener(listener);
            releasedRetreatTargets.put(view, listener);
        }
        return true;
    }

    /**
     * Every change here requests another layout pass. If something in the app keeps undoing
     * the bar or page layout, that would never end: pause for a moment instead, and say once
     * what kept changing so it can be reported. Adjusting resumes after the pause, so a
     * rotation or a newly opened tab is still handled afterwards.
     */
    private void guardAgainstLoops(boolean changed) {
        changingPasses = changed ? changingPasses + 1 : 0;
        fightingPasses = changed && undone ? fightingPasses + 1 : 0;
        if (fightingPasses > MAX_FIGHTING_PASSES || changingPasses > MAX_CHANGING_PASSES) {
            paused = true;
            Log.w(LiquidGlass.TAG, "Layout keeps changing (" + lastChange
                    + "); paused adjusting the bar and tab pages");
            LiquidGlass.reportLayoutStopped(navigation.getContext(), lastChange);
            navigation.removeCallbacks(resume);
            navigation.postDelayed(resume, PAUSE_MS);
        }
    }

    /**
     * Lets the tab content reach the bottom of the screen, under the system navigation bar, so
     * the capsule really floats. On edge-to-edge devices the home screen pads its root by the
     * navigation bar height (InterceptFitSystemFrameLayout) and the activity covers that strip
     * with an opaque view of a very high elevation; both are undone here. The app sets them
     * again when insets change, which this simply undoes again.
     */
    private boolean freeSystemBarArea() {
        int inset = navigationBarInset(navigation);
        boolean changed = false;
        View contentRoot = navigation.getRootView().findViewById(android.R.id.content);
        if (contentRoot == null) return false;
        for (ViewParent parent = content.getParent(); parent instanceof View && parent != contentRoot;
                parent = parent.getParent()) {
            View view = (View) parent;
            // Only the home screen's own inset padding: other ancestors may have a bottom
            // padding that just happens to equal the navigation bar height.
            if (inset > 0 && view.getPaddingBottom() == inset && isFitSystemLayout(view)) {
                view.setPadding(view.getPaddingLeft(), view.getPaddingTop(), view.getPaddingRight(), 0);
                changed(key("root padding", view), 0);
                changed = true;
            }
        }
        if (contentRoot instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) contentRoot;
            for (int i = 0; i < group.getChildCount(); i++) {
                View child = group.getChildAt(i);
                if (child.getClass() == View.class && child.getElevation() >= SCRIM_MIN_ELEVATION
                        && child.getLayoutParams() instanceof FrameLayout.LayoutParams
                        && (((FrameLayout.LayoutParams) child.getLayoutParams()).gravity
                        & Gravity.VERTICAL_GRAVITY_MASK) == Gravity.BOTTOM
                        && child.getVisibility() != View.INVISIBLE) {
                    // INVISIBLE keeps its layout, which the app keeps resizing to the inset.
                    child.setVisibility(View.INVISIBLE);
                }
            }
        }
        return changed;
    }

    private static boolean isFitSystemLayout(View view) {
        for (Class<?> type = view.getClass(); type != null && type != View.class; type = type.getSuperclass()) {
            if (type.getSimpleName().equals(FIT_SYSTEM_LAYOUT)) return true;
        }
        return false;
    }

    /** Positions and sizes the capsule; returns true if anything changed. */
    private boolean layoutCapsule() {
        hideDivider();
        if (!(navigation.getLayoutParams() instanceof FrameLayout.LayoutParams)
                || !(navigation.getParent() instanceof View)) return false;
        View host = (View) navigation.getParent();
        FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) navigation.getLayoutParams();
        boolean changed = false;
        if (content.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
            // Theme code that bypasses the skipped registration may set it to the bar height again.
            ViewGroup.MarginLayoutParams contentParams = (ViewGroup.MarginLayoutParams) content.getLayoutParams();
            if (contentParams.bottomMargin != 0) {
                contentParams.bottomMargin = 0;
                content.setLayoutParams(contentParams);
                changed("tab content bottom margin", 0);
                changed = true;
            }
        }

        int tabs = 0;
        for (int i = 0; i < navigation.getChildCount(); i++) {
            if (navigation.getChildAt(i).getVisibility() != View.GONE) tabs++;
        }
        int width = Math.min(host.getWidth() - 2 * sideMargin,
                Math.max(1, tabs) * dp(MAX_ITEM_WIDTH_DP) + 2 * dp(PADDING_DP));
        int bottom = bottomGap + navigationBarOverlap(host);
        int natural = naturalItemHeight();
        int height = Math.min(dp(MAX_HEIGHT_DP), Math.max(dp(MIN_HEIGHT_DP), natural + 2 * dp(PADDING_DP)));
        // Center the tab views vertically in the capsule.
        int vertical = natural > 0 ? Math.max(dp(PADDING_DP), (height - natural) / 2) : dp(PADDING_DP);
        changed |= applyPadding(dp(PADDING_DP), vertical);
        if (width > 0 && params.width != width) {
            params.width = width;
            changed("bar width", width);
            changed = true;
        }
        if (params.height != height) {
            params.height = height;
            changed("bar height", height);
            changed = true;
        }
        if (params.bottomMargin != bottom) {
            params.bottomMargin = bottom;
            changed("bar bottom margin", bottom);
            changed = true;
        }
        if (changed) navigation.setLayoutParams(params);
        return changed;
    }

    /** Sets the capsule padding; returns true if it had changed (the app may reset it). */
    private boolean applyPadding(int horizontal, int vertical) {
        if (navigation.getPaddingLeft() == horizontal && navigation.getPaddingTop() == vertical
                && navigation.getPaddingRight() == horizontal && navigation.getPaddingBottom() == vertical) {
            return false;
        }
        navigation.setPadding(horizontal, vertical, horizontal, vertical);
        changed("bar padding", vertical * 31 + horizontal);
        return true;
    }

    /**
     * The tallest tab view's natural height: each is measured at its own width with no height
     * limit. 0 before the tabs are laid out. Measured again only when the tab views change
     * (other views, widths, or the sizes and visibility of their parts, such as the enlarged
     * icon or a hidden label), and each tab is measured back to its laid-out size afterwards,
     * so this does not leave it measured differently from how it is laid out.
     */
    private int naturalItemHeight() {
        if (tabsKey() == naturalKey) return naturalHeight;
        int natural = 0;
        for (int i = 0; i < navigation.getChildCount(); i++) {
            View item = navigation.getChildAt(i);
            if (item.getVisibility() == View.GONE || item.getWidth() <= 0) continue;
            int width = View.MeasureSpec.makeMeasureSpec(item.getWidth(), View.MeasureSpec.EXACTLY);
            item.measure(width, View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
            natural = Math.max(natural, item.getMeasuredHeight());
            if (item.getHeight() > 0) {
                item.measure(width, View.MeasureSpec.makeMeasureSpec(item.getHeight(), View.MeasureSpec.EXACTLY));
            }
        }
        // Keyed on the restored measurement, which is what the next pass compares with.
        naturalKey = tabsKey();
        naturalHeight = natural;
        return natural;
    }

    private int tabsKey() {
        int key = 17;
        for (int i = 0; i < navigation.getChildCount(); i++) {
            View item = navigation.getChildAt(i);
            if (item.getVisibility() == View.GONE || item.getWidth() <= 0) continue;
            key = 31 * key + System.identityHashCode(item);
            key = 31 * key + item.getWidth();
            if (item instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) item;
                for (int j = 0; j < group.getChildCount(); j++) {
                    View part = group.getChildAt(j);
                    key = 31 * key + part.getVisibility();
                    key = 31 * key + part.getMeasuredHeight();
                }
            }
        }
        return key;
    }

    private static String name(View view) {
        String type = view.getClass().getSimpleName();
        try {
            if (view.getId() != View.NO_ID) {
                return type + " " + view.getResources().getResourceEntryName(view.getId());
            }
        } catch (Throwable ignored) {
        }
        return type;
    }

    /**
     * How far the system navigation bar reaches into the host, when the app draws behind it.
     * Only the navigation bar is counted: the system window inset also holds the keyboard,
     * which would lift the capsule above an open keyboard.
     */
    private int navigationBarOverlap(View host) {
        int inset = navigationBarInset(host);
        if (inset <= 0) return 0;
        View root = host.getRootView();
        host.getLocationInWindow(location);
        root.getLocationInWindow(rootLocation);
        int below = (rootLocation[1] + root.getHeight()) - (location[1] + host.getHeight());
        return Math.max(0, inset - below);
    }

    /** The bottom navigation bar inset, without the keyboard. */
    @SuppressWarnings("deprecation")
    private static int navigationBarInset(View view) {
        WindowInsets insets = view.getRootWindowInsets();
        if (insets == null) return 0;
        return Build.VERSION.SDK_INT >= 30
                ? insets.getInsets(WindowInsets.Type.navigationBars()).bottom
                : insets.getStableInsetBottom();
    }

    /**
     * Pads the tab pages, but walks their view trees at most every {@link #SCAN_INTERVAL_MS}
     * while nothing obvious about them changed: a global layout fires for every layout in the
     * window (list binds, device status updates). A skipped scan runs once the interval has
     * passed, so the last state is always handled.
     */
    private boolean scanPages(int overlap) {
        int key = 31 * 17 + overlap;
        key = 31 * key + content.getWidth();
        key = 31 * key + content.getHeight();
        for (int i = 0; i < content.getChildCount(); i++) {
            View page = content.getChildAt(i);
            key = 31 * key + System.identityHashCode(page);
            key = 31 * key + page.getVisibility();
            key = 31 * key + page.getHeight();
        }
        long now = SystemClock.uptimeMillis();
        if (!forceScan && key == scanKey && now - scannedAt < SCAN_INTERVAL_MS) {
            if (!scanScheduled) {
                scanScheduled = true;
                navigation.postDelayed(deferredScan, SCAN_INTERVAL_MS - (now - scannedAt));
            }
            return false;
        }
        forceScan = false;
        scanKey = key;
        scannedAt = now;
        return updatePadding(overlap);
    }

    private boolean updatePadding(int overlap) {
        boolean changed = false;
        for (int i = 0; i < content.getChildCount(); i++) {
            View page = content.getChildAt(i);
            if (page.getVisibility() != View.VISIBLE || page.getHeight() == 0) continue;
            if (isVerticalScroller(page)) {
                // The page root is the scroller itself: it takes the padding directly, and the
                // root fallback below must not reset it on the same view.
                if (reachesBar(page, 0)) changed |= setPadding(page, overlap, true);
                continue;
            }
            // The page may already carry the fallback padding, which lifts its scrollers off
            // the bottom; still count them as reaching the bar so the padding moves to them.
            Original pageOriginal = padded.get(page);
            int lifted = pageOriginal == null ? 0 : pageOriginal.extra;
            boolean[] scrollerChanged = {false};
            boolean found = padScrollers(page, overlap, lifted, scrollerChanged);
            // Pad the page itself only while it has no scrolling view that takes the padding.
            changed |= setPadding(page, found ? 0 : overlap, false);
            changed |= scrollerChanged[0];
        }
        return changed;
    }

    private boolean padScrollers(View view, int overlap, int lifted, boolean[] changed) {
        if (view.getVisibility() != View.VISIBLE) return false;
        if (isVerticalScroller(view)) {
            if (reachesBar(view, lifted)) {
                changed[0] |= setPadding(view, overlap, true);
                return true;
            }
            return false;
        }
        if (!(view instanceof ViewGroup)) return false;
        ViewGroup group = (ViewGroup) view;
        boolean found = false;
        for (int i = 0; i < group.getChildCount(); i++) {
            found |= padScrollers(group.getChildAt(i), overlap, lifted, changed);
        }
        return found;
    }

    /** A scroller whose bottom edge reaches the bottom of the tab content (behind the bar). */
    private boolean reachesBar(View view, int lifted) {
        if (view.getWidth() < content.getWidth() / 2) return false;
        view.getLocationInWindow(location);
        int bottom = location[1] + view.getHeight();
        content.getLocationInWindow(rootLocation);
        int contentBottom = rootLocation[1] + content.getHeight();
        return bottom >= contentBottom - lifted - dp(2f);
    }

    /** Returns true if the padding or clipping of the view changed. */
    private boolean setPadding(View view, int extra, boolean clip) {
        boolean changed = false;
        Original original = padded.get(view);
        if (original == null && extra == 0) return false;
        // The app's own AI-entry padding is replaced, not added to: ours already covers it.
        boolean retreat = takeOverRetreatTarget(view);
        if (original == null) {
            original = new Original(retreat ? 0 : view.getPaddingBottom(),
                    view instanceof ViewGroup && ((ViewGroup) view).getClipToPadding());
            padded.put(view, original);
        }
        // Set the clipping even when the padding is already right: a view first padded as a
        // page root (clip unchanged) can later turn out to be a scroller.
        if (clip && view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            boolean clipToPadding = extra == 0 && original.clipToPadding;
            if (group.getClipToPadding() != clipToPadding) {
                group.setClipToPadding(clipToPadding);
                changed(key("clipToPadding", view), clipToPadding ? 1 : 0);
                changed = true;
            }
        }
        int expected = original.bottom + original.extra;
        if (view.getPaddingBottom() != expected) {
            // The app set its own bottom padding since; keep it as the base (but not the
            // AI-entry padding, which the app still sets when the entry changes size).
            if (!retreat) original.bottom = view.getPaddingBottom();
        } else if (original.extra == extra) {
            return changed;
        }
        original.extra = extra;
        view.setPadding(view.getPaddingLeft(), view.getPaddingTop(), view.getPaddingRight(),
                original.bottom + extra);
        changed(key("page padding", view), original.bottom + extra);
        return true;
    }

    private static final String RECYCLER_VIEW = "androidx.recyclerview.widget.RecyclerView";
    private static Method layoutManagerGetter;
    private static Method canScrollVertically;

    private static boolean isVerticalScroller(View view) {
        if (view instanceof android.widget.ScrollView || view instanceof android.widget.AbsListView) {
            return true;
        }
        for (Class<?> type = view.getClass(); type != null && type != View.class; type = type.getSuperclass()) {
            String name = type.getName();
            if (name.equals("androidx.core.widget.NestedScrollView")) return true;
            if (name.equals(RECYCLER_VIEW)) return isVerticalRecycler(type, view);
            if (name.startsWith("android.")) return false;
        }
        return false;
    }

    /**
     * Whether a RecyclerView ({@code recyclerType} is the androidx class itself) lays out
     * vertically. Both methods are looked up once on the public androidx classes and called
     * virtually: looking them up on the manager's own class fails for the package-private
     * managers R8 leaves behind (anonymous LinearLayoutManager subclasses and the like).
     */
    private static boolean isVerticalRecycler(Class<?> recyclerType, View recycler) {
        try {
            Method getter = layoutManagerGetter;
            Method vertical = canScrollVertically;
            if (getter == null || vertical == null || getter.getDeclaringClass() != recyclerType) {
                getter = recyclerType.getMethod("getLayoutManager");
                vertical = Class.forName(RECYCLER_VIEW + "$LayoutManager", false,
                        recyclerType.getClassLoader()).getMethod("canScrollVertically");
                layoutManagerGetter = getter;
                canScrollVertically = vertical;
            }
            Object manager = getter.invoke(recycler);
            return manager != null && (Boolean) vertical.invoke(manager);
        } catch (Throwable t) {
            return false;
        }
    }

    private static final class Original {
        int bottom;
        final boolean clipToPadding;
        int extra;

        Original(int bottom, boolean clipToPadding) {
            this.bottom = bottom;
            this.clipToPadding = clipToPadding;
        }
    }
}
