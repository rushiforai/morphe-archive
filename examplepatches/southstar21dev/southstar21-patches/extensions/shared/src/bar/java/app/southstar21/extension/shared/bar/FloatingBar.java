package app.southstar21.extension.shared.bar;

import android.content.Context;
import android.graphics.Rect;
import android.graphics.RectF;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.WindowInsets;
import android.widget.FrameLayout;

import java.util.ArrayList;
import java.util.List;

import app.southstar21.extension.shared.settings.Dims;

/**
 * The navigation bar itself, over an app's pages, in the style and look that is set. It draws its own
 * tabs from the {@link BarTab}s it is given, so the app's own bar can be made of anything; the app
 * hides that one and does what a tap asks for.
 * <p>
 * All calls on the main thread.
 */
public final class FloatingBar {
    /** What the app does with the bar's touches. */
    public interface Listener {
        /**
         * A tab was picked, by a tap or by sliding to it, or a button in the bar was tapped. Open it,
         * then call {@link FloatingBar#select}: until then the bar waits, and goes back if nothing comes.
         */
        void onTab(BarTab tab);

        /** A tap on the open tab: most apps scroll to the top. */
        default void onReselect(BarTab tab) {
            onTab(tab);
        }

        /** Held; true if that did something. */
        default boolean onHold(BarTab tab) {
            return false;
        }

        /**
         * The bar covers {@code px} at the host's bottom, 0 while it is hidden. Give the pages' lists
         * that much bottom padding (without clipping to it), so their ends come out above the bar.
         *
         * @param floating false for the docked bar, which nothing shows through: pages may simply
         *                 end above it
         */
        default void onReserve(int px, boolean floating) {
        }

        /** A tap on the bar while {@link FloatingBar#setShrink} has it folded to its open tab: bring it back. */
        default void onUnfold() {
        }

        /** The bar failed and took itself away: show the app's own again. Told to {@link BarApp#report} too. */
        default void onStopped() {
        }
    }

    private static final long FADE_MS = 140;

    private FrameLayout host;
    private final Listener listener;
    private final BarView bar;
    private final BarController controller;
    private boolean hidden, keyboard, attached = true;
    private int reserved = -1;
    private boolean reservedFloating;

    /** Settings are heard as long as the bar is: the set of listeners is weak, this field isn't. */
    private final Runnable settingsChanged;

    private FloatingBar(FrameLayout host, Listener listener) {
        this.host = host;
        this.listener = listener;
        bar = new BarView(host.getContext(), new BarView.Taps() {
            @Override
            public void tap(BarView.Tab tab) {
                if (tab.model.opens && tab.isSelected()) listener.onReselect(tab.model);
                else listener.onTab(tab.model);
            }

            @Override
            public boolean hold(BarView.Tab tab) {
                return listener.onHold(tab.model);
            }
        });
        host.addView(bar, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                height(host.getContext()), Gravity.BOTTOM));
        controller = new BarController(bar);
        controller.onFailed = () -> {
            if (!attached) return;
            detach();
            listener.onStopped();
        };
        controller.lens().onUnfold = listener::onUnfold;
        settingsChanged = () -> {
            try {
                controller.refresh();
            } catch (Throwable t) {
                controller.guard.caught(t);
            }
        };
    }

    /**
     * Puts the bar at the bottom of {@code host}, on top of what is in it now.
     * <p>
     * It is first drawn once it is laid out, with its tabs and the selection in place; the kit skips the
     * frames on the way there. The one frame it can't is the one it is attached in, from a pre-draw listener:
     * return false from that one, or the page is drawn once without the bar.
     *
     * @param host holds the pages the bar floats over, edge to edge if they are, and is no part of
     *             them: what's in it below the bar is what shows through the glass. Or a container of the
     *             bar's own anywhere in the window, which it moves and hides with; then see {@link #setBackdrop}.
     *             One that is only as high as the bar has to let it draw above itself: see {@link #setEdgeBlur}
     */
    public static FloatingBar attach(FrameLayout host, Listener listener) {
        FloatingBar floating = new FloatingBar(host, listener);
        try {
            floating.controller.install(false);
        } catch (Throwable t) {
            floating.detach();
            throw t;
        }
        BarStyle.watch(floating.settingsChanged);
        if (floating.bar.isAttachedToWindow()) floating.watchFrames();
        floating.bar.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View v) {
                if (floating.attached) floating.watchFrames();
            }

            @Override
            public void onViewDetachedFromWindow(View v) {
                v.getViewTreeObserver().removeOnPreDrawListener(floating.frame);
            }
        });
        return floating;
    }

    // region What the app tells it

    /**
     * The tabs, left to right (mirrored in right to left languages): two to six. A new list whenever something
     * about them changed, their number and order included; tabs go by their id, and only what differs is drawn again.
     */
    public void setTabs(List<BarTab> tabs) {
        if (!attached) return;
        bar.setTabs(new ArrayList<>(tabs));
        controller.refresh();
    }

    /** The tab that is open now, whatever opened it. An id that isn't in the bar leaves it as it is. */
    public void select(String id) {
        BarView.Tab tab = attached ? bar.find(id) : null;
        if (tab == null || !tab.model.opens || tab.isSelected()) return;
        bar.select(tab);
        controller.refresh();
    }

    /** Takes the bar away where the app hides its own (a video in full screen, a viewer), and back. */
    public void setHidden(boolean hidden) {
        if (this.hidden == hidden) return;
        this.hidden = hidden;
        show(!hidden && !keyboard);
    }

    /** Dark or light whatever the app's theme is (a page of videos), or null to follow the theme. */
    public void setDark(Boolean dark) {
        controller.forceDark(dark);
    }

    /** Over a page of videos: clearer glass, as iOS has it there. */
    public void setOverVideo(boolean video) {
        controller.setOverMedia(video);
    }

    /** On pages where a swipe goes to the next video rather than down a list, the bar keeps its size. */
    public void setScrollLocked(boolean locked) {
        controller.lens().lockScroll(locked);
    }

    /**
     * A page scrolled by {@code dy} px, more than 0 towards its end. Only for pages that scroll in a
     * way the bar doesn't see by itself: it follows a finger over views and Compose alike.
     */
    public void onScroll(float dy) {
        if (dy != 0f) controller.lens().scrolled(-dy);
    }

    /**
     * Whether a finger scrolling the pages shrinks or hides the bar by itself, which is how it starts out.
     * Off, only {@link #onScroll} does: for an app that knows better when to.
     */
    public void setFollowsFinger(boolean follows) {
        controller.lens().followsFinger = follows;
    }

    /**
     * Slides the bar down and out, 0 in place to 1 gone, as far as the app says: every frame if need be. On
     * top of what scrolling does. The room it takes ({@link Listener#onReserve}) stays the same.
     */
    public void setAway(float amount) {
        if (attached) controller.lens().setAway(amount);
    }

    /**
     * Shrinks the bar as far as the app says, 0 whole to 1 shrunk, every frame if need be, instead of by
     * scrolling. {@link Float#NaN} hands it back. What it shrinks to is the user's (Shrunk size), or see
     * {@link #setFold}. With TalkBack exploring by touch it stays whole.
     */
    public void setShrink(float amount) {
        if (attached) controller.lens().setShrink(amount);
    }

    /**
     * Shrunk, the solid and the glass bar close over their open tab too, as the Expressive ones do, and none
     * is wider than {@code widthDp} then. 0 for the usual: a smaller bar with all its tabs. The docked bar
     * never shrinks.
     */
    public void setFold(int widthDp) {
        if (attached) controller.lens().setFolds(Dims.dp(bar.getResources().getDisplayMetrics().density, widthDp));
    }

    /**
     * What shows through the glass, when it isn't in the host below the bar: another view of the window, or
     * anything the app can draw. Null for the host's views again. It is needed with the solid and the
     * Expressive bars too: the frosted edge blurs it behind them. See {@link #showsBackdrop} for when not.
     */
    public void setBackdrop(BarBackdrop backdrop) {
        if (attached) controller.setBackdrop(backdrop);
    }

    /**
     * Whether what is behind the bar shows in anything it draws now: its glass, or the blur along the bottom
     * of the screen, which every style but the docked bar has. While not, {@link #setBackdrop}'s needs no
     * recording. It changes with the settings and the bar's visibility, without a word: ask each frame.
     */
    public boolean showsBackdrop() {
        return attached && controller.showsBackdrop();
    }

    /**
     * Whether the app has room for the pages to blur and fade towards the screen's bottom behind the bar, on
     * to begin with. It shows where the user wants it too ({@link BarSettings#FROSTED_EDGE}), in every style
     * but the docked bar. Off, nothing at rest is drawn outside the host but the bar's shadow, and no parent
     * of the host is changed; only the glass swelling under a finger still reaches {@link #spill} px above it.
     * <p>
     * It starts {@link #edgeBlur} px above the bar and goes down to the bottom of the screen. In a host that
     * is only as high as the bar it is drawn above the host, so nothing may cut that off: the kit turns off
     * clipping (clipChildren, clipToPadding) in the host and the parents that end below its top. What else
     * clips is the app's to undo: an outline (clipToOutline), a layer the size of the host, clip or
     * graphicsLayer(clip = true) in Compose; and what is drawn after the host lies on top of the blur.
     * <p>
     * The host has to be as wide as the window (the log tells when it isn't): the blur ends at its sides.
     * Where the page moves aside for a drawer, the host has to move with it and stay below the drawer, or
     * the blur lies over that. The blur takes no touches, and none reach a host outside its bounds: what is
     * under it works on. With the pages not in the host, it blurs what {@link #setBackdrop} gives it, which
     * is drawn that far up as well.
     */
    public void setEdgeBlur(boolean on) {
        if (attached) controller.setEdgeBlur(on);
    }

    /**
     * The same blur at the screen's top, behind the status bar, for an app whose pages go on up there: from
     * {@code statusBar} px, that one's height, and a little below, fading out downwards. 0 for none, as it is
     * to begin with. It follows the switches of the one at the bottom; where that is off the page only fades to
     * its color, so the status bar's icons stay readable. The host's top has to be the window's. It stays
     * while the bar is hidden: an app whose next page doesn't go up there takes it away again.
     */
    public void setTopEdge(int statusBar) {
        if (attached) controller.setTopEdge(statusBar);
    }

    /**
     * A round button beside the bar, at its end and as high as it is, in the bar's own glass or color, or in the
     * open tab's color beside an Expressive bar; the bar is that much narrower. It is pulled out of the bar's end like a drop, and
     * goes back into it with null, which is how it starts out. Another one while it's there changes in place.
     * <p>
     * The kit only draws it. It takes no touches: the app keeps its own button, unseen, over {@link #side}.
     * The docked bar has none, and neither has one whose tabs would get too narrow: see {@link #hasRoomForSide}.
     */
    public void setSide(BarSide button) {
        if (attached) controller.setSide(button, false);
    }

    /** Whether the bar as it is set and as wide as it is now would show a button beside it. */
    public boolean hasRoomForSide() {
        return attached && controller.hasRoomForSide();
    }

    /**
     * Where the button is now, in the host's coordinates, moving with the bar as {@link #bounds} does.
     *
     * @return false while there is none, or it's on its way back
     */
    public boolean side(RectF into) {
        return attached && controller.side(into);
    }

    /**
     * Goes over to another host in the same window, with its tabs and state: for an app that builds its
     * bar's place anew. A new activity needs a new bar.
     */
    public void moveTo(FrameLayout host) {
        if (!attached || host == this.host) return;
        this.host = host;
        controller.moveTo(host);
        reserved = -1;
    }

    /**
     * How high a bar is in the style that is set, its gap included, in px: before there is one, too. The
     * navigation bar comes on top for a host that reaches under it.
     */
    public static int height(Context context) {
        return BarController.restingHeight(BarStyle.get(), context.getResources().getDisplayMetrics().density, false);
    }

    /**
     * How much of the host's bottom the bar takes, in px: itself, its gap and the navigation bar under it.
     * Before the first frame, that is {@link #height(Context)}.
     */
    public int height() {
        return controller.reserved();
    }

    /** The bar's shape right now, in the host's coordinates: smaller while shrunk, further down while hidden. */
    public Rect bounds() {
        RectF at = new RectF();
        controller.bounds(at);
        Rect out = new Rect();
        at.round(out);
        return out;
    }

    /**
     * How far above {@link #height} the shadow and the glass that swells under a finger reach, in px. Not
     * part of the bar: a host as high as the bar must not clip it, or be this much higher.
     */
    public int spill() {
        return Math.round(controller.lens().spill());
    }

    /**
     * How far above {@link #height} the pages' blur towards the screen's bottom reaches, in px: it fades in from
     * there. 0 while there is none ({@link #setEdgeBlur} off, the docked bar, or the user's switch) and for the
     * thin lip of Edge only, which stays below the bar's top. Can change with the settings, without a word.
     */
    public int edgeBlur() {
        return controller.edgeBlurAbove();
    }

    /** Brings a shrunk or hidden bar back, e.g. as a page opens. */
    public void expand() {
        controller.lens().expand();
    }

    /** What changes about the app that no view shows (its theme, {@link BarApp#surface}): the bar looks again. */
    public void refresh() {
        controller.refresh();
    }

    /** The bar's view, e.g. to keep a compatibility check off it. */
    public View view() {
        return bar;
    }

    /** Takes the bar away for good. */
    public void detach() {
        if (!attached) return;
        attached = false;
        BarStyle.unwatch(settingsChanged);
        bar.animate().cancel();
        bar.getViewTreeObserver().removeOnPreDrawListener(frame);
        controller.uninstall();
        host.removeView(bar);
        reserve(0, true);
    }

    // endregion

    private void show(boolean shown) {
        if (!attached) return;
        bar.animate().cancel();
        if (shown) {
            // Whatever it was shrunk or slid away for is another page's.
            expand();
            if (bar.getVisibility() != View.VISIBLE) bar.setAlpha(0f);
            bar.setVisibility(View.VISIBLE);
            controller.refresh();
            bar.animate().alpha(1f).setDuration(FADE_MS).start();
        } else {
            bar.animate().alpha(0f).setDuration(FADE_MS).withEndAction(() -> bar.setVisibility(View.GONE)).start();
        }
    }

    private void watchFrames() {
        ViewTreeObserver tree = bar.getViewTreeObserver();
        tree.removeOnPreDrawListener(frame);
        tree.addOnPreDrawListener(frame);
    }

    private final ViewTreeObserver.OnPreDrawListener frame = this::beforeDraw;

    private boolean beforeDraw() {
        // Taken away by another listener of this very frame: this one is still told of it, once.
        if (!attached || controller.guard.broken()) return true;
        try {
            return follow();
        } catch (Throwable t) {
            controller.guard.caught(t);
            return true;
        }
    }

    private boolean follow() {
        boolean typing = keyboardShown();
        if (typing != keyboard) {
            keyboard = typing;
            if (!hidden) show(!typing);
        }
        // In the background everything counts as hidden: the lists keep their room for when it's back.
        if (bar.getRootView().getVisibility() != View.VISIBLE) return true;
        // With the room it takes changed, the lists' ends are laid out again: not drawn before that.
        bar.pollIcons();
        return !reserve(hidden || keyboard || !host.isShown() ? 0 : controller.reserved(), controller.floats());
    }

    private boolean reserve(int px, boolean floating) {
        if (px == reserved && floating == reservedFloating) return false;
        reserved = px;
        reservedFloating = floating;
        listener.onReserve(px, floating);
        return host.isLayoutRequested();
    }

    private boolean keyboardShown() {
        WindowInsets insets = bar.getRootWindowInsets();
        if (insets == null) return false;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) return insets.isVisible(WindowInsets.Type.ime());
        float density = bar.getResources().getDisplayMetrics().density;
        return insets.getSystemWindowInsetBottom() - insets.getStableInsetBottom() > 100 * density;
    }
}
