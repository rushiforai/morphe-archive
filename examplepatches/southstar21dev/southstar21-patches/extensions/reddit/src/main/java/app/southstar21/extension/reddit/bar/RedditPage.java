package app.southstar21.extension.reddit.bar;

import android.app.Activity;
import android.app.Application;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;

import java.lang.ref.WeakReference;
import java.util.List;
import java.util.Objects;

import app.southstar21.extension.reddit.Bridge;
import app.southstar21.extension.reddit.RedditHooks;
import app.southstar21.extension.reddit.Res;
import app.southstar21.extension.shared.bar.BarTab;
import app.southstar21.extension.shared.bar.FloatingBar;
import app.southstar21.extension.shared.menu.PatchesMenu;

/**
 * The floating bar over Reddit's pages in the main window: an ordinary view in the layout around Reddit's
 * Compose view, under its drawers. Reddit's own bar goes on deciding everything: which tabs there are, which
 * is open, which pages have a bar. A tap on ours is a click on the tab in it.
 */
public final class RedditPage implements FloatingBar.Listener {
    /** After the last frame, one more look: a page can leave without another one being drawn. */
    private static final long LAST_LOOK_MS = 40;
    private static final long LONGEST_WAIT_MS = 2_000;
    private static final float NOTHING = 0.02f;

    private static WeakReference<RedditPage> shown = new WeakReference<>(null);

    private final Activity activity;
    private final TabIcons icons;
    private final float density;
    private View decor;
    private FrameLayout host;
    private View compose;
    private FloatingBar floating;
    private boolean stopped, waiting;
    private Boolean darkBefore;
    private BarHooks.Own own;

    private RedditPage(Activity activity) {
        this.activity = activity;
        this.icons = new TabIcons(activity);
        this.density = activity.getResources().getDisplayMetrics().density;
    }

    /** From the activity's onCreate, before it has views. */
    public static void follow(Activity activity) {
        RedditPage page = new RedditPage(activity);
        BarHooks.another();
        Application app = activity.getApplication();
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityPostCreated(Activity one, Bundle state) {
                if (one == activity) attempt("The page can't be followed", page::start); // i18n: skip
            }

            @Override
            public void onActivityDestroyed(Activity one) {
                if (one != activity) return;
                app.unregisterActivityLifecycleCallbacks(this);
                attempt("The page can't be left", page::stop); // i18n: skip
            }

            @Override
            public void onActivityCreated(Activity one, Bundle state) {
            }

            @Override
            public void onActivityStarted(Activity one) {
            }

            @Override
            public void onActivityResumed(Activity one) {
                if (one == activity) attempt("The page can't be gone back to", page::back); // i18n: skip
            }

            @Override
            public void onActivityPaused(Activity one) {
                if (one == activity) page.own = BarHooks.leave();
            }

            @Override
            public void onActivityStopped(Activity one) {
            }

            @Override
            public void onActivitySaveInstanceState(Activity one, Bundle state) {
            }
        });
    }

    private void start() {
        shown = new WeakReference<>(this);
        decor = activity.getWindow().getDecorView();
        // Not in its window yet; Android hands the listeners over to the window's observer.
        decor.getViewTreeObserver().addOnPreDrawListener(frame);
        attempt("Reddit's theme can't be read", () -> BarHooks.themed(activity)); // i18n: skip
        if (BarHooks.isOn()) Avatar.start(activity);
        PatchesMenu.afterRestart(activity, RedditApp.MENU);
    }

    private void back() {
        shown = new WeakReference<>(this);
        if (own != null) BarHooks.back(own);
    }

    private void stop() {
        stopped = true;
        if (decor != null) {
            decor.removeCallbacks(lastLook);
            decor.removeCallbacks(tooLate);
            decor.getViewTreeObserver().removeOnPreDrawListener(frame);
        }
        if (own != null) TopEdge.forget(own);
        dropBar();
    }

    /** Something changed that no frame may be drawn for. */
    static void look() {
        RedditPage page = shown.get();
        if (page != null && page.decor != null && !page.stopped) page.decor.post(page.lastLook);
    }

    // region Every frame

    private final Runnable lastLook = this::eachFrame;

    private final ViewTreeObserver.OnPreDrawListener frame = () -> {
        eachFrame();
        decor.removeCallbacks(lastLook);
        decor.postDelayed(lastLook, LAST_LOOK_MS);
        return true;
    };

    private void eachFrame() {
        // One that a link opened over this one has Reddit's bar now.
        if (stopped || shown.get() != this) return;
        // Reddit's bar is up, out of sight, and there's nothing in its place: that may only be for a moment.
        if (!waiting && floating == null && nobodysBar()) {
            waiting = true;
            decor.postDelayed(tooLate, LONGEST_WAIT_MS);
        }
        if (!findHost()) return;
        if (BarHooks.isOn()) {
            try {
                followBar();
            } catch (Throwable t) {
                fail("The floating bar stopped", t); // i18n: skip
            }
        } else if (floating != null) {
            takeDown();
        }
    }

    private boolean nobodysBar() {
        try {
            return BarHooks.isOn() && StockBar.isAway() && StockBar.isThere();
        } catch (Throwable t) {
            fail("Reddit's bar can't be followed", t); // i18n: skip
            return false;
        }
    }

    private final Runnable tooLate = () -> {
        waiting = false;
        if (!stopped && shown.get() == this && floating == null && nobodysBar()) fail("The floating bar didn't come up", null); // i18n: skip
    };

    /** Reddit puts its Compose view in some time after the activity is made. */
    private boolean findHost() {
        if (host != null) return host.isAttachedToWindow();
        int id = Res.id(activity, "main_activity_navhost", "id");
        View view = id == 0 ? null : activity.findViewById(id);
        if (view == null || !(view.getParent() instanceof FrameLayout)) return false;
        compose = view;
        host = (FrameLayout) view.getParent();
        return true;
    }

    private void followBar() {
        boolean changed = BarHooks.tabs.takeChanged() | Avatar.takeChanged();
        if (!BarHooks.tabs.complete()) return;
        // Morphe can leave Reddit's bar with a single tab, or seven: that one stays Reddit's.
        boolean ours = BarHooks.tabs.fit();
        StockBar.setAway(ours);
        if (!ours) {
            if (floating != null) {
                floating.setHidden(true);
                floating.setTopEdge(0);
            }
            TopEdge.end();
            return;
        }
        if (floating == null) {
            CrashGuard.standing(activity);
            floating = FloatingBar.attach(host, this);
            // It can fail right there, and has said so by now.
            if (floating == null || !BarHooks.isOn()) return;
            changed = true;
        }
        if (changed) showTabs();
        Boolean dark = BarHooks.dark();
        if (!Objects.equals(dark, darkBefore)) {
            darkBefore = dark;
            floating.refresh();
        }
        boolean there = StockBar.isThere();
        // Only a bar that's on the page has a place in it.
        float away = there ? away(StockBar.bottom(), StockBar.height(), compose.getHeight()) : 1f;
        // All the way out it is hidden, not only slid down: the blur at the bottom stays where it is while
        // the bar slides, and would lie there alone.
        boolean covered = covered(), hidden = !there || covered || away >= 1f;
        floating.setHidden(hidden);
        floating.setAway(hidden ? 0f : away);
        TopEdge.follow(floating, compose, covered);
    }

    private void showTabs() {
        List<BarTab> tabs = icons.of(BarHooks.tabs);
        floating.setTabs(tabs);
        for (Tabs.Tab tab : BarHooks.tabs.all()) if (tab.selected) floating.select(tab.id());
    }

    /** Whether a page or sheet lies over the one with the bar: a post, a community, an alert. */
    private boolean covered() {
        Object over = Bridge.stackOfActivity(activity);
        if (over != null && (Bridge.pages(over).size() > 1 || !Bridge.overlays(over).isEmpty())) return true;
        Object screen = BarHooks.screen();
        Object own = screen == null ? null : Bridge.stackOfScreen(screen);
        return own != null && !Bridge.overlays(own).isEmpty();
    }

    /** How far Reddit has slid its bar out: 0 at rest, where it ends at or above the screen's bottom, 1 out of it. */
    static float away(float bottom, int height, int screen) {
        if (height <= 0 || screen <= 0) return 0f;
        float out = (bottom - screen) / height;
        return out < NOTHING ? 0f : Math.min(1f, out);
    }

    // endregion

    // region From the floating bar

    @Override
    public void onTab(BarTab tab) {
        guarded(() -> {
            Tabs.Tab theirs = BarHooks.tabs.find(tab.id);
            if (theirs != null && theirs.click != null) theirs.click.invoke();
        });
    }

    /** Reddit's own where it has one (the accounts, on the profile). Home, where it has none, opens our menu. */
    @Override
    public boolean onHold(BarTab tab) {
        boolean[] did = new boolean[1];
        guarded(() -> {
            Tabs.Tab theirs = BarHooks.tabs.find(tab.id);
            if (theirs == null) return;
            if (theirs.hold != null) {
                theirs.hold.invoke();
                did[0] = true;
            } else if ("Home".equals(theirs.kind)) {
                PatchesMenu.open(activity, RedditApp.MENU, null);
                did[0] = true;
            }
        });
        return did[0];
    }

    @Override
    public void onReserve(int px, boolean floats) {
        // Out of the way the bar still keeps its room: a list that jumps each time is worse.
        if (px > 0) guarded(() -> StockBar.setHeightDp(FloatingBar.height(activity) / density));
    }

    /** Ours failed: Reddit's bar is back. */
    @Override
    public void onStopped() {
        BarHooks.giveUp("The floating bar took itself away", null); // i18n: skip
        floating = null;
        TopEdge.end();
    }

    // endregion

    private void guarded(Runnable what) {
        try {
            what.run();
        } catch (Throwable t) {
            fail("The floating bar stopped", t); // i18n: skip
        }
    }

    private void fail(String why, Throwable t) {
        BarHooks.giveUp(why, t);
        takeDown();
    }

    private void takeDown() {
        TopEdge.end();
        dropBar();
    }

    private void dropBar() {
        FloatingBar bar = floating;
        floating = null;
        if (bar != null) attempt("The floating bar can't be taken away", bar::detach); // i18n: skip
    }

    private static void attempt(String otherwise, Runnable what) {
        try {
            what.run();
        } catch (Throwable t) {
            Log.e(RedditHooks.TAG, otherwise, t);
        }
    }
}
