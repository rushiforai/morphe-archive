package app.southstar21.extension.pinterest.bar;

import android.annotation.TargetApi;
import android.app.Activity;
import android.graphics.Outline;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.ViewTreeObserver;

import app.southstar21.extension.pinterest.PinterestHooks;
import app.southstar21.extension.pinterest.Res;
import app.southstar21.extension.shared.bar.BarKit;
import app.southstar21.extension.shared.bar.BarSettings;
import app.southstar21.extension.shared.bar.BarTab;
import app.southstar21.extension.shared.bar.FloatingBar;
import app.southstar21.extension.shared.menu.PatchesMenu;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

/**
 * The floating bar in place of Pinterest's. Pinterest's own stays where it is, see-through and out of
 * touches' way, and goes on deciding everything: which tabs there are, which is open, when the bar is out
 * of the way. A tap on ours is a click on the tab under it. The upload strip in it stays visible, moved
 * over the floating bar. If ours fails, Pinterest's is there again as it was.
 *
 * Pinterest makes its bar only once the first page has been up for a while. Ours is there with that page,
 * with the tabs of the last start, and takes over from Pinterest's when it comes.
 */
@TargetApi(29) // The oldest Android this Pinterest runs on.
public final class PinterestNavBar implements FloatingBar.Listener {
    /** {@link #touch}: what becomes of a touch on Pinterest's bar. */
    public static final int THEIRS = -1, PASS_ON = 0;
    /** The upload strip's room at the sides and its corners, as a card over the floating bar. */
    private static final int UPLOAD_SIDE_DP = 14, UPLOAD_RADIUS_DP = 16, UPLOAD_GAP_DP = 4;

    /** Set once per start: turning the bar off in the menu takes a restart. */
    private static Boolean on;
    /** It failed once: Pinterest's own bar stays until the app starts again. */
    private static boolean gaveUp;

    /**
     * Ours stands without Pinterest's: that one follows a moment after the page is up, not in its first frames.
     * It never coming means there's nothing to open tabs with, and ours goes.
     */
    private static final long STOCK_DELAY_MS = 300, STOCK_LIMIT_MS = 10_000;
    /** At a start Pinterest can take its new bar away for a moment before it settles: ours stays through that. */
    private static final long SETTLE_MS = 500;

    private final PageHost host;
    /** Null until Pinterest has made it. */
    private PinterestBar stock;
    private final TabIcons icons;
    private final float density;
    private FloatingBar floating;
    private boolean stopped;
    /** The background Pinterest gave its bar, for when it's back. */
    private Drawable background;
    /** Which touch on the upload strip is under way. */
    private boolean touchingUpload;
    private int reserved;
    private float away;
    /** Pinterest's bar isn't on this page, so neither is ours. */
    private boolean hidden;
    private View upload;
    private int uploadSide, uploadBottom;
    /** A tab tapped before there was one to click. */
    private BarTab waiting;
    private boolean drawn;
    private long settledAt;
    /** The pages up to the screen's edges, while ours is up. */
    private FullPage full;

    private PinterestNavBar(PageHost host) {
        this.host = host;
        this.icons = new TabIcons(host.getContext());
        this.density = host.getResources().getDisplayMetrics().density;
    }

    // region From Pinterest

    /** The main activity's layout is set. */
    public static void onPageSet(Activity activity) {
        BarKit.init(activity, PinterestApp.INSTANCE);
        if (on == null) on = BarSettings.ON.get();
        PinterestApp.readPage(activity);
        PageHost host = on ? PageHost.wrap(activity) : null;
        if (host != null && !gaveUp) {
            host.bar = new PinterestNavBar(host);
            host.bar.startEarly();
        }
        PatchesMenu.afterRestart(activity, PinterestApp.MENU);
    }

    /** Pinterest puts its bar off by up to {@code delay} ms. With ours in its place it's wanted sooner. */
    public static long barDelay(long delay) {
        if (on == null || !on || gaveUp) return delay;
        PinterestNavBar own = shown.get();
        return Math.min(delay, own != null && own.floating != null ? STOCK_DELAY_MS : 0);
    }

    /** Pinterest's bar is in a window, for the first time or again. */
    public static void onAttached(ViewGroup bar) {
        PageHost host = gaveUp ? null : PageHost.of(bar);
        if (host == null) return;
        PinterestNavBar own = host.bar;
        if (own != null && own.stock != null) {
            if (own.stock.view == bar) return;
            own.stop();
            own = null;
        }
        if (own == null) own = host.bar = new PinterestNavBar(host);
        own.stock = new PinterestBar(bar);
        // The theme may be another by now than as the page was set.
        if (PinterestApp.readPage(bar.getContext()) && own.floating != null) own.floating.refresh();
        own.start();
    }

    private static PinterestNavBar of(View bar) {
        PageHost host = PageHost.of(bar);
        PinterestNavBar own = host == null ? null : host.bar;
        return own != null && own.floating != null && own.stock != null && own.stock.view == bar ? own : null;
    }

    public static void onSelected(ViewGroup bar) {
        PinterestNavBar own = of(bar);
        if (own != null) own.showSelected();
    }

    /** {@link #PASS_ON} for what is behind Pinterest's bar, now that nobody sees it. */
    public static int touch(ViewGroup bar, MotionEvent event) {
        PinterestNavBar own = of(bar);
        if (own == null) return THEIRS;
        if (event.getActionMasked() == MotionEvent.ACTION_DOWN) own.touchingUpload = own.onUpload(event);
        return own.touchingUpload ? THEIRS : PASS_ON;
    }

    /** True if the bar may not show a background: it's kept for later. */
    public static boolean keepBackground(View view, Drawable background) {
        if (!(view instanceof ViewGroup)) return false;
        PinterestNavBar own = of(view);
        if (own == null) return false;
        own.background = background;
        return true;
    }

    /**
     * Whether scrolling is up to ours: it's there, and Shrink while scrolling is on, so it does what's picked
     * there. Off, Pinterest hides its bar as it likes, and ours follows.
     */
    public static boolean scrollIsOurs() {
        PinterestNavBar own = shown.get();
        return own != null && own.floating != null && BarSettings.SHRINK_ON_SCROLL.get();
    }

    /** The height pages keep free, for the {@code height} Pinterest's bar has. */
    public static int reserved(int height) {
        PinterestNavBar own = shown.get();
        View strip = own == null ? null : own.upload;
        return ListRoom.reserved(height, strip != null && strip.getVisibility() == View.VISIBLE ? strip.getHeight() : 0);
    }

    /** The one last put up, for the calls that don't say which window they're from. */
    private static WeakReference<PinterestNavBar> shown = new WeakReference<>(null);

    // endregion

    // region Up and down

    /** At the page's side before it's first drawn, if the last start left its tabs. */
    private void startEarly() {
        guarded(() -> {
            List<BarTab> tabs = PinterestApp.lastTabs(host.getContext());
            if (tabs.isEmpty() || !putUp(tabs)) return;
            // Every start opens on Home. One that doesn't has Pinterest's bar before the first frame.
            floating.select(PinterestBar.Kind.HOME.name());
            host.getViewTreeObserver().addOnPreDrawListener(frame);
            host.postDelayed(() -> {
                if (stopped || stock != null && !stock.tabs().isEmpty()) return;
                Log.w(PinterestHooks.TAG, "Pinterest has no tabs: ours go too");
                stop();
            }, STOCK_LIMIT_MS);
        });
    }

    private void start() {
        host.getViewTreeObserver().removeOnPreDrawListener(frame);
        stock.view.getViewTreeObserver().addOnPreDrawListener(frame);
        stock.view.addOnLayoutChangeListener(laidOut);
        stock.view.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View v) {
                if (stopped) return;
                ViewTreeObserver tree = v.getViewTreeObserver();
                tree.removeOnPreDrawListener(frame);
                tree.addOnPreDrawListener(frame);
            }

            @Override
            public void onViewDetachedFromWindow(View v) {
                v.getViewTreeObserver().removeOnPreDrawListener(frame);
                // Taken out of a page that stays: ours has nothing to follow until it's back.
                guarded(() -> {
                    if (floating == null || !host.isAttachedToWindow()) return;
                    hidden = true;
                    floating.setHidden(true);
                    // No frame of its own comes here any more.
                    if (full != null) full.frame(floating, false);
                });
            }
        });
        guarded(this::takeOver);
    }

    /** Pinterest's bar is there: ours, if it's up already, goes on with that one's tabs and does as it does. */
    private void takeOver() {
        if (floating == null) {
            putUp();
            return;
        }
        settledAt = SystemClock.uptimeMillis() + SETTLE_MS;
        host.postDelayed(host::invalidate, SETTLE_MS);
        background = stock.view.getBackground();
        keepAway();
        syncTabs();
    }

    /** Puts the floating bar up once Pinterest's has its tabs, and is there itself. */
    private void putUp() {
        if (floating != null || stopped || stock.gone()) return;
        List<BarTab> tabs = readTabs();
        if (!fits(tabs) || !putUp(tabs)) return;
        showSelected();
        follow();
        background = stock.view.getBackground();
        keepAway();
    }

    /** The kit's bar takes two to six; with any other number Pinterest's own stays. */
    private static boolean fits(List<BarTab> tabs) {
        return tabs.size() >= 2 && tabs.size() <= 6;
    }

    private boolean putUp(List<BarTab> tabs) {
        FloatingBar bar = FloatingBar.attach(host, this);
        // It can fail right there, and has said so by now.
        if (stopped) return false;
        floating = bar;
        shown = new WeakReference<>(this);
        floating.setTabs(tabs);
        full = new FullPage(host);
        return true;
    }

    /** Ours failed: Pinterest's bar is back, with its room. */
    @Override
    public void onStopped() {
        gaveUp = true;
        stop();
    }

    /** Runs {@code what}; whatever goes wrong in it, Error or not, costs the floating bar and never the app. */
    private void guarded(Runnable what) {
        try {
            what.run();
        } catch (Throwable t) {
            Log.e(PinterestHooks.TAG, "The floating bar stopped", t);
            onStopped();
        }
    }

    /** One step that others follow, whatever comes of it. */
    private static void attempt(Runnable step) {
        try {
            step.run();
        } catch (Throwable t) {
            Log.e(PinterestHooks.TAG, "A step for Pinterest's bar failed", t);
        }
    }

    private void stop() {
        if (stopped) return;
        stopped = true;
        FloatingBar bar = floating;
        floating = null;
        if (shown.get() == this) shown.clear();
        if (host.bar == this) host.bar = null;
        attempt(() -> host.getViewTreeObserver().removeOnPreDrawListener(frame));
        attempt(this::endFull);
        if (stock != null) attempt(() -> stock.view.removeOnLayoutChangeListener(laidOut));
        attempt(bar == null ? host::clear : bar::detach);
        if (bar != null && stock != null) {
            attempt(() -> show(stock.view, 1f, View.IMPORTANT_FOR_ACCESSIBILITY_AUTO));
            attempt(() -> stock.view.setBackground(background));
            attempt(this::putUploadBack);
        }
        attempt(() -> {
            if (ListRoom.set(0)) askAgain();
        });
    }

    private void endFull() {
        if (full != null) full.stop();
        full = null;
    }

    // endregion

    // region Every frame

    private final ViewTreeObserver.OnPreDrawListener frame = this::beforeDraw;

    private boolean beforeDraw() {
        boolean there = floating != null;
        guarded(eachFrame);
        // Put up in this very frame it has no place in it yet. The kit leaves out the ones it isn't ready in after that.
        if (floating != null && !there) {
            host.invalidate();
            return false;
        }
        if (there && !drawn && floating != null && floating.view().isLaidOut() && host.isShown()) {
            drawn = true;
        }
        return full == null || !full.frame(floating, !hidden);
    }

    /** Kept, so a frame makes no new object. */
    private final Runnable eachFrame = () -> {
        if (stock == null) return;
        if (floating != null && !drawn && stock.gone()) {
            // A start on a page without a bar: nobody has seen ours, and nobody should. It goes up with Pinterest's.
            // Not already as that one comes in: the window is still going through these views then.
            FloatingBar bar = floating;
            floating = null;
            endFull();
            bar.detach();
            return;
        }
        if (floating == null) putUp();
        if (floating == null) return;
        keepAway();
        follow();
    };

    /** Out of the way as far as Pinterest's is, every frame of its slide. */
    private void follow() {
        if (settledAt != 0) {
            if (SystemClock.uptimeMillis() < settledAt) return;
            settledAt = 0;
        }
        hidden = stock.gone();
        floating.setHidden(hidden);
        float now = stock.slid();
        if (now == away) return;
        away = now;
        floating.setAway(now);
    }

    /** Pinterest's bar is see-through, whatever it sets itself to; costs nothing while it is. */
    private void keepAway() {
        ViewGroup bar = stock.view;
        if (upload == null || upload.getParent() != bar) upload = stock.upload();
        show(bar, 0f, View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        if (bar.getBackground() != null) {
            background = bar.getBackground();
            bar.setBackground(null);
        }
        placeUpload();
    }

    /** Pinterest's own alpha stays its own: that's how it slides its bar away, and what we follow. */
    private void show(ViewGroup bar, float alpha, int accessibility) {
        for (int i = 0; i < bar.getChildCount(); i++) {
            View child = bar.getChildAt(i);
            if (child == upload) continue;
            if (child.getTransitionAlpha() != alpha) child.setTransitionAlpha(alpha);
            if (child.getImportantForAccessibility() != accessibility) child.setImportantForAccessibility(accessibility);
        }
    }

    // endregion

    // region The upload strip

    /** Over the floating bar, as a card with its sides in. Set before it shows, so it never jumps. */
    private void placeUpload() {
        if (upload == null || !(upload.getLayoutParams() instanceof ViewGroup.MarginLayoutParams)) return;
        ViewGroup bar = stock.view;
        // What's under it in Pinterest's bar already keeps it that much up.
        int under = bar.getPaddingBottom();
        for (int i = bar.indexOfChild(upload) + 1; i < bar.getChildCount(); i++) {
            if (bar.getChildAt(i).getVisibility() != View.GONE) under += bar.getChildAt(i).getHeight();
        }
        int bottom = Math.max(0, reserved + dp(UPLOAD_GAP_DP) - under), side = dp(UPLOAD_SIDE_DP);
        if (bottom == uploadBottom && side == uploadSide) return;
        if (uploadSide == 0) {
            upload.setClipToOutline(true);
            upload.setOutlineProvider(new ViewOutlineProvider() {
                @Override
                public void getOutline(View view, Outline outline) {
                    outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), dp(UPLOAD_RADIUS_DP));
                }
            });
        }
        setUploadMargins(side, bottom);
    }

    private void setUploadMargins(int side, int bottom) {
        uploadSide = side;
        uploadBottom = bottom;
        ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) upload.getLayoutParams();
        lp.setMarginStart(side);
        lp.setMarginEnd(side);
        lp.bottomMargin = bottom;
        upload.setLayoutParams(lp);
    }

    private void putUploadBack() {
        if (upload == null || uploadSide == 0) return;
        upload.setClipToOutline(false);
        upload.setOutlineProvider(ViewOutlineProvider.BACKGROUND);
        setUploadMargins(0, 0);
    }

    private boolean onUpload(MotionEvent event) {
        return upload != null && upload.getVisibility() == View.VISIBLE
                && event.getX() >= upload.getLeft() && event.getX() < upload.getRight()
                && event.getY() >= upload.getTop() && event.getY() < upload.getBottom();
    }

    // endregion

    // region Tabs

    /** Pinterest fills its bar, swaps a tab or renames one: the floating bar is told once that's laid out. */
    private final View.OnLayoutChangeListener laidOut = (v, l, t, r, b, ol, ot, or, ob) -> v.post(this::syncTabs);

    private List<BarTab> readTabs() {
        List<PinterestBar.Tab> tabs = stock.tabs();
        List<PinterestBar.Kind> kinds = new ArrayList<>();
        boolean inbox = false;
        for (PinterestBar.Tab tab : tabs) {
            if (tab.kind != null) kinds.add(tab.kind);
            inbox |= tab.kind == PinterestBar.Kind.NOTIFICATIONS && TabIcons.isInbox(host.getContext(), tab.label());
        }
        if (kinds.size() >= 2) {
            PinterestApp.kinds = kinds;
            PinterestApp.keep(host.getContext(), kinds.size() == tabs.size() ? kinds : null, inbox);
        }
        return icons.of(tabs);
    }

    private void syncTabs() {
        if (stopped || floating == null || stock == null) return;
        guarded(() -> {
            List<BarTab> tabs = readTabs();
            if (tabs.size() > 6) {
                stop();
                return;
            }
            // Halfway through filling its bar again Pinterest has none for a moment.
            if (!fits(tabs)) return;
            floating.setTabs(tabs);
            showSelected();
            BarTab tapped = waiting;
            waiting = null;
            if (tapped != null) onTab(tapped);
        });
    }

    private void showSelected() {
        for (PinterestBar.Tab tab : stock.tabs()) if (tab.selected()) floating.select(tab.id());
    }

    private PinterestBar.Tab find(BarTab tab) {
        if (stock == null) return null;
        for (PinterestBar.Tab one : stock.tabs()) if (one.id().equals(tab.id)) return one;
        return null;
    }

    // endregion

    // region From the floating bar

    @Override
    public void onTab(BarTab tab) {
        guarded(() -> {
            PinterestBar.Tab theirs = find(tab);
            if (theirs != null) theirs.view.performClick();
            // Home is what's open until Pinterest's bar is there: any other tab opens as soon as it is.
            else if (stock == null || stock.tabs().isEmpty()) waiting = tab.id.equals(PinterestBar.Kind.HOME.name()) ? null : tab;
        });
    }

    /** Home opens our menu: Pinterest has nothing on it. Its own on the others (the accounts, on Profile). */
    @Override
    public boolean onHold(BarTab tab) {
        boolean[] did = new boolean[1];
        guarded(() -> did[0] = hold(tab));
        return did[0];
    }

    private boolean hold(BarTab tab) {
        if (!tab.id.equals(PinterestBar.Kind.HOME.name())) {
            PinterestBar.Tab theirs = find(tab);
            return theirs != null && theirs.view.performLongClick();
        }
        Activity activity = Res.activity(host.getContext());
        if (activity == null) return false;
        PatchesMenu.open(activity, PinterestApp.MENU, null);
        return true;
    }

    @Override
    public void onReserve(int px, boolean floats) {
        // Out of the way the bar still keeps its room, as Pinterest's does: a list that jumps each time is worse.
        if (px <= 0 || stopped) return;
        guarded(() -> {
            reserved = px;
            if (ListRoom.set(px)) askAgain();
        });
    }

    /** Pages hear the bar's height again. Pinterest tells them each time its window comes back to the front. */
    private void askAgain() {
        // Without Pinterest's bar no page has asked yet: the first answer is right.
        if (stock == null) return;
        ViewGroup bar = stock.view;
        bar.post(() -> attempt(() -> {
            if (bar.isAttachedToWindow() && bar.hasWindowFocus()) bar.onWindowFocusChanged(true);
        }));
    }

    // endregion

    private int dp(float value) {
        return Math.round(value * density);
    }
}
