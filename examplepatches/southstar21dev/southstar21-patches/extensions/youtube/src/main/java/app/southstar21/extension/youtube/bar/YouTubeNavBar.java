package app.southstar21.extension.youtube.bar;

import android.app.Activity;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.ImageView;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import app.southstar21.extension.shared.bar.BarBackdrop;
import app.southstar21.extension.shared.bar.BarIcon;
import app.southstar21.extension.shared.bar.BarSettings;
import app.southstar21.extension.shared.bar.BarTab;
import app.southstar21.extension.shared.bar.FloatingBar;
import app.southstar21.extension.shared.menu.PatchesMenu;
import app.southstar21.extension.youtube.Res;
import app.southstar21.extension.youtube.YouTubeApp;
import app.southstar21.extension.youtube.YouTubeHooks;

/**
 * The floating bar in place of YouTube's. It stands in YouTube's own container, over YouTube's bar, so it
 * slides and hides with it, whoever moves it. YouTube's bar stays there unseen and goes on deciding
 * everything: which tabs there are, which is open, how high the room for it is. A tap on ours is a click on
 * the tab under it. If ours fails, YouTube's is there again as it was.
 */
final class YouTubeNavBar implements FloatingBar.Listener {
    /** The one that is up. A new activity gets a new one. */
    private static WeakReference<YouTubeNavBar> shown = new WeakReference<>(null);
    /** The screen whose bar is waited for. */
    private static WeakReference<View> waiting = new WeakReference<>(null);

    /** How far above the bar the pages start to fade, in px, as last told: the kit says 0 while they don't. */
    private int fade;

    private final Activity activity;
    private final YouTubeBar stock;
    private final FrameLayout host;
    private FloatingBar floating;
    private boolean stopped;
    /** The pages, for the glass to show. */
    private BarBackdrop behind;
    /** Whether the page on screen ends above the bar, as Shorts does. */
    private boolean onStrip;
    private View player;
    private final int[] at = new int[2];
    /** The background YouTube gave its bar, while it isn't shown. */
    private Drawable background;
    /** The icons in the bar, by the view each one shows. */
    private Map<ImageView, BarIcon> icons = new HashMap<>();
    /** The tabs changed since the bar was last told. */
    private boolean untold = true;
    /** The open tab the bar was last told. */
    private YouTubeBar.Tab toldOpen;
    /** Something in the window was laid out since the player was last searched. */
    private boolean laidOut = true;
    private final ViewTreeObserver.OnGlobalLayoutListener layouts = () -> laidOut = true;
    /** How far down the bar was a frame ago, in px. */
    private float down;
    /** The list of the page on screen, once it scrolled. */
    private WeakReference<View> page;

    private YouTubeNavBar(Activity activity, YouTubeBar stock) {
        this.activity = activity;
        this.stock = stock;
        host = new FrameLayout(activity);
        host.setClipChildren(false);
        host.setClipToPadding(false);
    }

    /** Puts the bar up on YouTube's main screen, unless it is, once YouTube has its own there. */
    static void putUp(Activity activity) {
        if (tryPutUp(activity)) return;
        View screen = activity.getWindow().getDecorView();
        if (waiting.get() == screen) return;
        waiting = new WeakReference<>(screen);
        screen.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                if (!tryPutUp(activity) && !activity.isDestroyed()) return;
                screen.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                waiting.clear();
            }
        });
    }

    /** False while YouTube has no bar yet. */
    private static boolean tryPutUp(Activity activity) {
        YouTubeNavBar up = shown.get();
        if (up != null && up.activity == activity && up.stock.bar.isAttachedToWindow()) return true;
        YouTubeBar stock = YouTubeBar.of(activity);
        if (stock == null) return false;
        if (up != null) up.stop();
        YouTubeNavBar bar = new YouTubeNavBar(activity, stock);
        shown = new WeakReference<>(bar);
        bar.start();
        return true;
    }

    /** Whether ours is there instead of this bar of YouTube's. */
    static boolean replaces(View bar) {
        YouTubeNavBar up = shown.get();
        return up != null && up.floating != null && up.stock.bar == bar;
    }

    /** Whether the bar is there: not before YouTube's has tabs, nor while it has too many of them. */
    static boolean isUp() {
        YouTubeNavBar up = shown.get();
        return up != null && up.floating != null;
    }

    /** Whether YouTube's container is out of its place, and ours with it. */
    static boolean isSlidAway() {
        YouTubeNavBar up = shown.get();
        if (up == null) return false;
        View container = up.stock.container;
        return container.getVisibility() != View.VISIBLE || container.getTranslationY() != 0f;
    }

    // region Up and down

    private void start() {
        listen(stock.bar, true);
        stock.bar.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View v) {
                if (stopped) return;
                listen(v, false);
                listen(v, true);
            }

            @Override
            public void onViewDetachedFromWindow(View v) {
                listen(v, false);
            }
        });
        // The frame it is put up on is drawn right after.
        beforeDraw();
        stock.bar.invalidate();
    }

    private void listen(View bar, boolean on) {
        ViewTreeObserver tree = bar.getViewTreeObserver();
        if (on) {
            tree.addOnPreDrawListener(frame);
            tree.addOnGlobalLayoutListener(layouts);
        } else {
            tree.removeOnPreDrawListener(frame);
            tree.removeOnGlobalLayoutListener(layouts);
        }
    }

    /** Once YouTube's bar has its tabs. The kit's bar takes two to six; with any other number YouTube's own stays. */
    private void attach(List<YouTubeBar.Tab> tabs) {
        if (tabs.size() < 2 || tabs.size() > 6 || stock.bar.getHeight() == 0) return;
        // YouTube has several layouts for the pages and the player, named differently: always the lowest one
        // of what the bar is in.
        ViewGroup screen = (ViewGroup) stock.container.getParent();
        View pages = screen.getChildAt(0);
        if (pages == stock.container) throw new IllegalStateException("No pages under the bar");
        stock.container.addView(host, place(stock.bar.getHeight()));
        // The glass that swells under a finger, and its shadow, reach out of the container.
        for (ViewGroup g = stock.container; g != null; g = g.getParent() instanceof ViewGroup ? (ViewGroup) g.getParent() : null) {
            g.setClipChildren(false);
            if (g != stock.container) break;
        }
        floating = FloatingBar.attach(host, this);
        if (stopped) return;
        behind = BarBackdrop.of(pages);
        floating.setBackdrop(behind);
    }

    /** At the bottom of the container and as high as YouTube's bar, without making it any higher: it's a column on some screens. */
    private ViewGroup.LayoutParams place(int height) {
        ViewGroup.MarginLayoutParams at;
        if (stock.container instanceof FrameLayout) {
            at = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, height, Gravity.BOTTOM);
        } else {
            at = new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, height);
            at.topMargin = -height;
        }
        return at;
    }

    @Override
    public void onStopped() {
        stop();
        NavigationBarPatch.onStopped();
    }

    private void stop() {
        if (stopped) return;
        stopped = true;
        FloatingBar bar = floating;
        floating = null;
        if (shown.get() == this) shown.clear();
        listen(stock.bar, false);
        NavigationBarPatch.setAway(false);
        if (bar == null) return;
        bar.detach();
        stock.container.removeView(host);
        show(1f, View.IMPORTANT_FOR_ACCESSIBILITY_AUTO);
        if (stock.bar.getBackground() == null && background != null) stock.bar.setBackground(background);
    }

    // endregion

    // region Every frame

    private final ViewTreeObserver.OnPreDrawListener frame = this::settled;

    /** The frame it is put up on would show the page once with no bar at all. The kit has the ones after it. */
    private boolean settled() {
        boolean was = floating != null;
        beforeDraw();
        return was || floating == null;
    }

    private void beforeDraw() {
        if (stopped || !stock.container.isShown()) return;
        try {
            if (stock.changed()) untold = true;
            List<YouTubeBar.Tab> tabs = stock.tabs();
            if (floating == null) attach(tabs);
            if (floating == null) return;
            follow(tabs);
            keepAway();
            followHiding();
            followPage();
        } catch (Throwable t) {
            Log.e(YouTubeHooks.TAG, "The floating bar stopped", t);
            onStopped();
        }
    }

    private void follow(List<YouTubeBar.Tab> tabs) {
        int height = stock.bar.getHeight();
        if (height > 0 && host.getLayoutParams().height != height) host.setLayoutParams(place(height));
        floating.setHidden(stock.bar.getVisibility() != View.VISIBLE);

        // Shorts ends above the bar, on a dark strip, and a swipe there goes to the next one.
        boolean strip = !NavigationBarPatch.pagesBehind();
        floating.setDark(strip ? YouTubeBar.dark(tabs) : null);
        floating.setOverVideo(strip);
        floating.setScrollLocked(strip);
        // Nothing goes on behind the bar there, and the strip has one color to the bottom. The mini player
        // stands right above the bar, where the pages fade already: it would lose its lower edge.
        // Edge only stays below the bar's top.
        int above = floating.edgeBlur();
        if (above > 0) fade = above;
        floating.setEdgeBlur(!strip && !playerAbove(BarSettings.EDGE_ONLY.get() ? 0 : fade));
        if (strip != onStrip) {
            onStrip = strip;
            floating.setBackdrop(strip ? new Strip() : behind);
        }

        // While YouTube fills its bar again there are none for a moment.
        if (tabs.size() < 2 || tabs.size() > 6) return;
        if (untold) {
            untold = false;
            toldOpen = null;
            floating.setTabs(translate(tabs));
        }
        for (int i = 0; i < tabs.size(); i++) {
            YouTubeBar.Tab tab = tabs.get(i);
            if (tab == toldOpen || !tab.selected()) continue;
            toldOpen = tab;
            floating.select(tab.id);
        }
    }

    /** The mini player and messages go down as the bar starts to slide off, and up as it starts to come back. */
    private void followHiding() {
        float now = floating.view().getTranslationY();
        if (now == down) return;
        boolean away = now > down || now >= floating.view().getHeight();
        down = now;
        NavigationBarPatch.setAway(away && now > 0f);
    }

    static void onListScrolled(View list, int dy) {
        YouTubeNavBar up = shown.get();
        if (up != null && up.floating != null) up.scrolled(list, dy);
    }

    /** The kit has the bar follow the finger. This is only to know the page by its list, for when it's gone. */
    private void scrolled(View list, int dy) {
        View known = page == null ? null : page.get();
        if (list == known) return;
        // Rows that scroll sideways tell of themselves too, with nothing up or down.
        if (dy == 0 && known != null && known.isShown() || !reachesBar(list) || inSheet(list)) return;
        page = new WeakReference<>(list);
    }

    /** Scrolling a sheet's list moves the sheet, not the page. */
    private static boolean inSheet(View list) {
        for (View v = list; v != null; v = v.getParent() instanceof View ? (View) v.getParent() : null) {
            if (YouTubeApp.INSTANCE.isSheet(v)) return true;
        }
        return false;
    }

    /** With its list gone it's another page, which may have nothing to scroll the bar back with. */
    private void followPage() {
        if (page == null) return;
        View list = page.get();
        if (list != null && list.isShown()) return;
        page = null;
        floating.expand();
    }

    private int y(View view) {
        view.getLocationInWindow(at);
        return at[1];
    }

    /** Whether {@code list} is a page the bar stands on: not one in another window, or one that ends above the bar. */
    private boolean reachesBar(View list) {
        return stock.container.isShown() && list.isShown() && list.getRootView() == host.getRootView()
                && y(list) + list.getHeight() > y(host);
    }

    private final Rect seen = new Rect();

    /** Whether the player is open, or small and where the pages fade towards the bar. */
    private boolean playerAbove(int fade) {
        if (player == null || !player.isAttachedToWindow()) {
            // The whole window is searched for it: not on every frame.
            if (!laidOut) return false;
            laidOut = false;
            player = activity.findViewById(Res.id(activity, "watch_player"));
        }
        if (player == null || !player.isShown() || !player.getGlobalVisibleRect(seen)) return false;
        // Open, it has the page around it, and YouTube's bar only goes away a moment later.
        if (player.getWidth() >= host.getWidth()) return true;
        player.getLocationInWindow(at);
        int bottom = at[1] + player.getHeight();
        host.getLocationInWindow(at);
        return bottom > at[1] - fade;
    }

    /** YouTube's bar is see-through whatever it sets itself to, but for the strip under Shorts. Costs nothing while it is. */
    private void keepAway() {
        show(0f, View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        Drawable now = stock.bar.getBackground();
        if (NavigationBarPatch.pagesBehind()) {
            if (now == null) return;
            background = now;
            stock.bar.setBackground(null);
        } else if (now == null && background != null) {
            stock.bar.setBackground(background);
        }
    }

    private void show(float alpha, int accessibility) {
        for (int i = 0; i < stock.bar.getChildCount(); i++) {
            View child = stock.bar.getChildAt(i);
            if (child.getTransitionAlpha() != alpha) child.setTransitionAlpha(alpha);
            if (child.getImportantForAccessibility() != accessibility) child.setImportantForAccessibility(accessibility);
        }
    }

    // endregion

    /** What the glass shows on Shorts: the strip it stands on. The pages have nothing there. */
    private final class Strip extends BarBackdrop {
        @Override
        public boolean draw(Canvas canvas) {
            Drawable strip = stock.bar.getBackground();
            canvas.drawColor(strip instanceof ColorDrawable ? ((ColorDrawable) strip).getColor() : 0xFF0F0F0F);
            return true;
        }
    }

    // region Tabs

    private List<BarTab> translate(List<YouTubeBar.Tab> tabs) {
        Map<ImageView, BarIcon> now = new HashMap<>();
        boolean named = false;
        for (YouTubeBar.Tab tab : tabs) if (tab.label != null) named = true;
        List<BarTab> out = new ArrayList<>();
        for (YouTubeBar.Tab tab : tabs) {
            BarIcon icon = tab.icon == null ? null : icons.get(tab.icon);
            if (icon == null && tab.icon != null) icon = BarIcon.live(tab.icon, tab.avatar);
            if (icon != null) now.put(tab.icon, icon);
            int count = YouTubeBar.count(tab.count);
            BarTab one = new BarTab(tab.id, tab.name(), icon).spoken(tab.spoken())
                    .badge(count > 0 ? count : tab.dot || tab.count != null ? BarTab.DOT : 0);
            // Create is the one without a name between others that have one. It opens a sheet, never a page.
            out.add(named && tab.label == null ? one.button() : one);
        }
        icons = now;
        return out;
    }

    private YouTubeBar.Tab find(BarTab tab) {
        for (YouTubeBar.Tab one : stock.tabs()) if (one.id.equals(tab.id)) return one;
        return null;
    }

    // endregion

    // region From the floating bar

    @Override
    public void onTab(BarTab tab) {
        YouTubeBar.Tab theirs = find(tab);
        if (theirs != null) theirs.view.performClick();
    }

    /** What YouTube (or Morphe Patches) has on the tab; with nothing on it, Home opens our menu. */
    @Override
    public boolean onHold(BarTab tab) {
        YouTubeBar.Tab theirs = find(tab);
        if (theirs == null) return false;
        if (theirs.view.isLongClickable()) return theirs.view.performLongClick();
        if (theirs.index != 0) return false;
        PatchesMenu.open(activity, YouTubeApp.MENU, null);
        return true;
    }

    /** The height or the gap was changed: YouTube's bar goes with it, and with that all it keeps free. */
    @Override
    public void onReserve(int px, boolean floats) {
        if (px <= 0 || stopped || floating == null) return;
        int want = NavigationBarPatch.barHeight(0);
        int has = stock.bar.getHeight() - stock.bar.getPaddingBottom();
        if (want > 0 && want != has) NavigationBarPatch.setBarHeight(stock.bar, want);
    }

    // endregion
}
