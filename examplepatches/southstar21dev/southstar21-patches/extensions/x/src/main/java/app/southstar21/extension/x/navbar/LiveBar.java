package app.southstar21.extension.x.navbar;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.RectF;
import android.os.Handler;
import android.os.Looper;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import app.southstar21.extension.shared.bar.BarTab;
import app.southstar21.extension.shared.bar.FloatingBar;

/**
 * Our bar in one of X's activities. X takes the place it stands in away with every page that has no bar and makes
 * a new one after it; the bar itself moves along.
 */
final class LiveBar implements FloatingBar.Listener {
    final Activity activity;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private final Runnable dress = this::dress;
    private final TabLooks looks;
    private final PageBackdrop backdrop = new PageBackdrop();
    /** The preferences hold it weakly, so it's kept here. */
    private final SharedPreferences.OnSharedPreferenceChangeListener settings = (all, key) -> {
        hook("Reading the settings", this::readSettings);
        // Later: the bar's own look hears of the change by another listener, maybe after this one.
        MAIN.removeCallbacks(dress);
        MAIN.post(dress);
    };
    private FloatingBar bar;
    private BarPlace place;
    /** How far above the window's end X has the bar while its page is at rest, below 0 before that was seen. */
    int below = -1;
    private BarState state;
    private List<BarTab> tabs = Collections.emptyList();
    private String shown;

    /** The bar showed something of the page behind it, as of the last frame. */
    private boolean seesPage;

    private final PostButton.Look look = new PostButton.Look();
    private final PostButton.Follower follower = new PostButton.Follower();
    private final RectF buttonAt = new RectF();
    /** The user wants X's post button in the bar. */
    private boolean buttonWanted;

    LiveBar(Activity activity) {
        this.activity = activity;
        looks = new TabLooks(activity);
        readSettings();
        XApp.INSTANCE.settings(activity).registerOnSharedPreferenceChangeListener(settings);
    }

    /** A new place for the bar, with the bar in it. */
    BarPlace newPlace(Context context) {
        BarPlace next = new BarPlace(context, this);
        if (bar == null) {
            bar = FloatingBar.attach(next.host, this);
            bar.setBackdrop(backdrop);
        } else {
            bar.moveTo(next.host);
            // Whatever it was shrunk or slid away for is another page's.
            bar.expand();
        }
        place = next;
        return next;
    }

    void show(BarState now) {
        boolean recolored = XApp.INSTANCE.colors(now);
        state = now;
        String looksNow = looks.key(now.tabs);
        if (!looksNow.equals(shown)) {
            shown = looksNow;
            tabs = looks.of(now.tabs);
            bar.setTabs(tabs);
        }
        for (XTab tab : now.tabs) if (tab.tab.equals(now.selected)) bar.select(tab.id);
        if (recolored) {
            bar.refresh();
            PostButton.dress(activity);
        }
        if (place != null) place.strip.show(now.above);
        button();
        follow();
    }

    /** Other badges on the tabs that are there. */
    void badges(Map<?, ?> data, XTab.Data reader) {
        if (state == null || place == null || !place.isAttachedToWindow()) return;
        hook("Changing the badges", () -> show(state.with(XTab.again(state.tabs, data, reader))));
    }

    void detach() {
        XApp.INSTANCE.settings(activity).unregisterOnSharedPreferenceChangeListener(settings);
        MAIN.removeCallbacks(dress);
        backdrop.leave();
        follower.leave();
        if (bar != null) bar.detach();
    }

    // region Its place

    void standsIn(BarPlace here) {
        hook("Following the page", () -> {
            if (here != place) return;
            backdrop.standIn(here, here.host);
            follow();
        });
    }

    void left(BarPlace there) {
        hook("Leaving the page", () -> {
            if (there != place) return;
            backdrop.leave();
            // A page without a bar has its button where X puts it.
            follower.leave();
        });
    }

    /** On every frame of the app: compares, and does nothing while nothing changed. */
    void beforeFrame(BarPlace here, boolean own) {
        if (here != place || state == null) return;
        try {
            // Changes with the settings, live and without a word.
            if (bar.showsBackdrop() != seesPage) follow();
            backdrop.beforeFrame(own, here.moved);
            if (takesButton()) follower.follow(here, bar.side(buttonAt), buttonAt);
            else follower.leave();
        } catch (Throwable t) {
            NavBar.stopped("Following the page", t);
        }
    }

    // endregion

    /** X only records the page for a bar that shows it. */
    private void follow() {
        if (bar == null || place == null || !place.isAttachedToWindow()) return;
        Object recorded = state == null ? null : state.haze;
        // Without a recording there's nothing to blur, and the fade alone would lie over Grok's page.
        bar.setEdgeBlur(recorded != null);
        seesPage = bar.showsBackdrop();
        backdrop.follow(seesPage ? recorded : null);
    }

    /** Whether X's post button is in this bar, on the pages that have one. */
    boolean takesButton() {
        return buttonWanted && (bar == null || bar.hasRoomForSide());
    }

    /** X's post button is another one now, or it's gone. */
    void button() {
        if (bar == null) return;
        hook("Showing the post button", () -> bar.setSide(buttonWanted && state != null ? look.now(activity) : null));
    }

    private void dress() {
        hook("Coloring the post button", () -> PostButton.dress(activity));
    }

    private void readSettings() {
        buttonWanted = PostButton.IN_BAR.get();
        button();
        follow();
        // Shrunk for a setting that may be off now.
        if (bar != null) bar.expand();
    }

    // region Touches

    @Override
    public void onTab(BarTab tab) {
        hook("Opening a tab", () -> {
            XTab of = find(tab);
            if (of != null) state.click.invoke(of.tab);
        });
    }

    @Override
    public boolean onHold(BarTab tab) {
        XTab of = find(tab);
        if (of == null) return false;
        hook("Holding a tab", () -> state.longPress.invoke(of.tab));
        return true;
    }

    @Override
    public void onStopped() {
        NavBar.stopped("Our bar", new IllegalStateException("the bar stopped"));
    }

    private XTab find(BarTab tab) {
        if (state != null) for (XTab one : state.tabs) if (one.id.equals(tab.id)) return one;
        return null;
    }

    // endregion

    private static void hook(String what, Runnable work) {
        try {
            work.run();
        } catch (Throwable t) {
            NavBar.stopped(what, t);
        }
    }
}
