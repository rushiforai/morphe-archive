package app.hushmessenger.extension;

import android.annotation.TargetApi;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RecordingCanvas;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.Shader;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Translucent chat bars (#162). An iPhone's bars let the content run under them and show it blurred through the bar,
 * which is what the chat's top bar and message box do here: the messages are given the bars' room to scroll through,
 * each bar draws the messages behind it blurred, and the bar's own colour goes on top of that blur, so dark mode and a
 * custom theme still look like themselves.
 *
 * The bars are found by where they sit rather than by name: walking out from the message list, a view the list shares
 * a parent with that spans the parent's width and sits wholly above or below it is that side's bar, and the walk goes
 * on until it has both sides. Only the message list's own view grows into the bars' room. Everything else in the chat
 * keeps its place, the views around the list still cut it off at the bars' edges (so the only messages a bar shows are
 * the blurred ones it draws), and anything Messenger floats over the messages (the button back to the newest message)
 * is moved back out from under the bars. Messenger's bars are Litho views, and Litho puts its own colour back on a bar
 * whenever it mounts the bar again, so each frame a bar that lost its blur gets it back. Messenger paints the status
 * bar's room with a strip of its own outside the chat, and when that strip sits right on the top bar it's frosted too,
 * under the bar's colour, with the messages given its room as well, so the bar runs up to the top of the screen (#252).
 *
 * Nothing is kept but what was changed, so turning the switch off puts the chat back as it was. Needs Android 12, the
 * first version with a blur that costs nothing on the CPU. Public, since the call comes from Messenger's own chat
 * fragment.
 */
public final class IosBars {
    static final String KEY = "ios_bars";
    /** How far the blur reaches, in dp. Wide enough to lose the text behind it, narrow enough to keep the colours. */
    static final int RADIUS_DP = 20;
    /** How much of the bar's own colour is kept over the blur, out of 255. */
    static final int TINT = 0xBF;
    /** A chat lays itself out constantly, so a walk waits at least this long after the last one. */
    static final long LOOK_MS = 400;
    /** Two views count as touching when their edges are this close, in pixels. */
    private static final int SLACK = 8;
    /** Of the parent's width, what a bar has to span. */
    private static final float WIDE = 0.9f;
    /** Of its parent's height, what a view floating over the messages may take before it counts as filling it. */
    private static final float TALL = 0.9f;
    /** How many quick times in a row the messages' room is given back before Messenger is left to have it (keepRoom). */
    static final int FIGHTS = 8;

    /** The chat views already watched, so one view gets one listener. */
    private static final Set<View> watched = Collections.newSetFromMap(new WeakHashMap<>());
    /** What each watched chat had before its bars were changed. */
    private static final Map<View, Install> installs = new WeakHashMap<>();
    private static final Map<View, Long> lastLook = new WeakHashMap<>();
    /** The chats with a walk waiting for the end of a burst of layouts the pacing passed over. */
    private static final Set<View> trailing = Collections.newSetFromMap(new WeakHashMap<>());
    /** The clock the walk paces itself by. Tests move it by hand. */
    static java.util.function.LongSupplier clock = android.os.SystemClock::uptimeMillis;
    /** Whether this phone can blur without the CPU. Tests answer for themselves. */
    static java.util.function.BooleanSupplier blurs = () -> Build.VERSION.SDK_INT >= Build.VERSION_CODES.S;

    private IosBars() { }

    static void resetForTests() {
        watched.clear();
        installs.clear();
        lastLook.clear();
        trailing.clear();
        clock = android.os.SystemClock::uptimeMillis;
        blurs = () -> Build.VERSION.SDK_INT >= Build.VERSION_CODES.S;
    }

    /** The chat fragment's view, on its way in. Called whether the switch is on or off. */
    public static void chatShown(Object fragment, View view) {
        try {
            if (view == null) return;
            if (watched.add(view)) {
                ViewTreeObserver.OnGlobalLayoutListener onLayout = () -> look(view, false);
                ViewTreeObserver.OnScrollChangedListener onScroll = () -> redraw(view);
                ViewTreeObserver.OnPreDrawListener onDraw = () -> {
                    upkeep(view);
                    return true;
                };
                view.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                    @Override public void onViewAttachedToWindow(View attached) {
                        listen(attached.getViewTreeObserver(), onLayout, onScroll, onDraw);
                        look(attached, true);
                    }

                    @Override public void onViewDetachedFromWindow(View detached) {
                        ViewTreeObserver observer = detached.getViewTreeObserver();
                        observer.removeOnGlobalLayoutListener(onLayout);
                        observer.removeOnScrollChangedListener(onScroll);
                        observer.removeOnPreDrawListener(onDraw);
                        restore(detached);
                    }
                });
                if (view.isAttachedToWindow()) listen(view.getViewTreeObserver(), onLayout, onScroll, onDraw);
            }
            if (view.isAttachedToWindow()) look(view, true);
        } catch (Throwable error) {
            Settings.hookFailed(KEY, "Can't look over the chat's bars", error);
        }
    }

    private static void listen(ViewTreeObserver observer, ViewTreeObserver.OnGlobalLayoutListener onLayout,
                               ViewTreeObserver.OnScrollChangedListener onScroll, ViewTreeObserver.OnPreDrawListener onDraw) {
        observer.addOnGlobalLayoutListener(onLayout);
        observer.addOnScrollChangedListener(onScroll);
        observer.addOnPreDrawListener(onDraw);
    }

    /**
     * Walks [chat] for its bars and gives them the blur, or puts them back when the switch is off. [now] walks whatever
     * the clock says, which is how a chat opening and a change in settings are answered at once.
     */
    static void look(View chat, boolean now) {
        try {
            if (chat == null) return;
            if (!blurs.getAsBoolean() || !Settings.wouldUse(KEY)) {
                restore(chat);
                return;
            }
            long at = clock.getAsLong();
            Long last = lastLook.get(chat);
            if (!now && last != null && at - last < LOOK_MS && installs.containsKey(chat)) {
                // The last layout of a burst still gets its walk once the pause is over, or a message box that took its
                // full height in that burst keeps the room it had before, over the newest message (#292).
                if (trailing.add(chat)) {
                    chat.postDelayed(() -> {
                        trailing.remove(chat);
                        look(chat, false);
                    }, Math.max(1, LOOK_MS - (at - last)));
                }
                return;
            }
            lastLook.put(chat, at);
            // A chat whose bars are already frosted keeps the ones it was given: once the list has grown into their
            // room it no longer sits below the top bar, so a second search would never find that bar again.
            Install had = installs.get(chat);
            Bars bars = had != null && had.alive() ? had.bars : barsIn(chat);
            if (bars == null) {
                restore(chat);
                return;
            }
            View above = bars.growsUp() ? stripAbove(chat, bars.top) : null;
            View below = bars.growsDown() ? stripBelow(bars.bottom) : null;
            if (install(chat, bars, above, below)) Settings.enabled(KEY);
        } catch (Throwable error) {
            Settings.hookFailedPrivately(KEY, "Can't look over the chat's bars", error);
        }
    }

    /**
     * Both bars and the strips over the top one and under the bottom one again, as the messages behind them move. A
     * strip sits outside the chat, so nothing else draws it again, and it kept the frame from before the list grew under
     * it: solid colour (#252).
     */
    static void redraw(View chat) {
        Install had = installs.get(chat);
        if (had == null) return;
        if (had.top != null) had.top.invalidate();
        if (had.bottom != null) had.bottom.invalidate();
        if (had.strip != null) had.strip.invalidate();
        if (had.below != null) had.below.invalidate();
    }

    /**
     * Before every frame. Litho can put its own colour back on a bar, or a new button over the messages, whenever it
     * likes, so each frame a bar that lost its blur gets it back and whatever floats over the messages is moved back out
     * from under the bars. Both are a few field reads once they're done.
     */
    static void upkeep(View chat) {
        Install had = installs.get(chat);
        if (had == null || had.broken) return;
        try {
            Set<View> activeTinted = Collections.newSetFromMap(new IdentityHashMap<>());
            frost(had.top, had.list, had.tinted, activeTinted);
            frost(had.bottom, had.list, had.tinted, activeTinted);
            pruneTinted(had.tinted, activeTinted);
            frostStrip(had.strip, had.band, false, had.top, had.list);
            frostStrip(had.below, had.bandBelow, true, had.bottom, had.list);
            keepRoom(had);
            ride(had);
            redrawBands(had);
        } catch (Throwable error) {
            had.broken = true;
            Settings.hookFailedPrivately(KEY, "Can't keep the chat's bars see-through", error);
        }
    }

    /**
     * The chat's message list, the bars, and how the list reaches them. [grown] is the view that grows into the bars'
     * room: the list itself, or the nearest view around it whose parent places it by its margins (the list Messenger
     * draws sits in Litho views, which place what they hold themselves). [topSide] and [bottomSide] are the views on the
     * way out from the list that each bar sits beside.
     */
    static final class Bars {
        final View list, grown, top, bottom, topSide, bottomSide;

        Bars(View list, View grown, View top, View bottom, View topSide, View bottomSide) {
            this.list = list;
            this.grown = grown;
            this.top = top;
            this.bottom = bottom;
            this.topSide = topSide;
            this.bottomSide = bottomSide;
        }

        /** Whether the list grows under the top bar: only when the grown view sits inside what the bar is beside. */
        boolean growsUp() {
            return top != null && grown != null && inside(grown, topSide);
        }

        boolean growsDown() {
            return bottom != null && grown != null && inside(grown, bottomSide);
        }
    }

    /**
     * The chat's bars, or null when the chat has neither. The walk starts at the message list and goes out: at each
     * parent, a sibling that spans the parent's width, is no taller than the list and sits wholly above or below it is
     * that side's bar. A side that's found stays found, and the walk carries on out for the other one, since Messenger
     * puts the message box right beside the messages and the top bar two levels further out.
     */
    static Bars barsIn(View chat) {
        View list = ChatJump.listIn(chat);
        if (list == null) return null;
        View grown = null, top = null, bottom = null, topSide = null, bottomSide = null;
        for (View node = list; node != null && node != chat && (top == null || bottom == null); ) {
            ViewParent parent = node.getParent();
            if (!(parent instanceof ViewGroup)) break;
            ViewGroup group = (ViewGroup) parent;
            if (grown == null && placesByMargins(group, node)) grown = node;
            Rect mine = bounds(node);
            View above = null, below = null;
            for (int i = 0; i < group.getChildCount(); i++) {
                View child = group.getChildAt(i);
                // The pinned message bar sits right under the chat's name, so it would read as the top bar.
                if (child == node || !child.isShown() || PinnedBar.isBar(child)) continue;
                Rect at = bounds(child);
                if (at.height() <= 0 || at.height() > mine.height() || at.width() < mine.width() * WIDE) continue;
                if (at.bottom <= mine.top + SLACK && (above == null || at.bottom > bounds(above).bottom)) above = child;
                if (at.top >= mine.bottom - SLACK && (below == null || at.top < bounds(below).top)) below = child;
            }
            if (top == null && above != null) {
                top = above;
                topSide = node;
            }
            if (bottom == null && below != null) {
                bottom = below;
                bottomSide = node;
            }
            node = group;
        }
        if (top == null && bottom == null) return null;
        return new Bars(list, grown, top, bottom, topSide, bottomSide);
    }

    /**
     * What paints the status bar's room right over the chat's top bar, or null (#252). Left alone it stays solid over a
     * see-through bar. It isn't in the chat. A chat opened on its own screen has Messenger's own strip there, a view
     * beside one of the chat's parents with nothing in it that spans the width, starts at the top of that parent and
     * ends where the top bar starts. A chat opened from the chat list has nothing there but the window, and then it's
     * the parent at the top of the window, whose background gets a band that high (see stripRoom).
     */
    static View stripAbove(View chat, View top) {
        if (chat == null || top == null) return null;
        Rect bar = bounds(top);
        if (bar.height() <= 0 || bar.width() <= 0) return null;
        int windowTop = bounds(chat.getRootView()).top;
        View inner = chat;
        for (ViewParent parent = chat.getParent(); parent instanceof ViewGroup; parent = parent.getParent()) {
            ViewGroup group = (ViewGroup) parent;
            Rect holder = bounds(group);
            boolean clear = true;
            for (int i = 0; i < group.getChildCount(); i++) {
                View child = group.getChildAt(i);
                if (child == inner || !child.isShown()) continue;
                Rect at = bounds(child);
                if (at.height() <= 0 || at.width() <= 0) continue;
                if (at.top < bar.top - SLACK && at.bottom > holder.top + SLACK) clear = false;
                if (child instanceof ViewGroup && ((ViewGroup) child).getChildCount() > 0) continue;
                if (at.height() > bar.height() || at.width() < bar.width() * WIDE) continue;
                if (at.top - holder.top <= SLACK && Math.abs(at.bottom - bar.top) <= SLACK) return child;
            }
            int band = bar.top - holder.top;
            if (holder.top - windowTop <= SLACK && band > SLACK) {
                return clear && band <= bar.height() && holder.width() >= bar.width() * WIDE ? group : null;
            }
            inner = group;
        }
        return null;
    }

    /** How much room [strip] adds over the top bar: its height, or for one of the chat's parents, the band over the bar. */
    static int stripRoom(View strip, View top) {
        if (strip == null || top == null) return 0;
        return inside(top, strip) ? bounds(top).top - bounds(strip).top : strip.getHeight();
    }

    /**
     * What paints the navigation bar's room right under the message box, or null (#251): stripAbove's twin at the
     * bottom, which stayed solid under a see-through message box. The walk goes out from the message box to the first
     * view around it that reaches further down. In there it's either a view with nothing in it that spans the width,
     * starts where the message box ends and ends at the bottom, or, when that view reaches the bottom of the window and
     * nothing else is in the band, the view itself, whose background gets the band (see stripRoomBelow).
     */
    static View stripBelow(View bottom) {
        if (bottom == null) return null;
        Rect bar = bounds(bottom);
        if (bar.height() <= 0 || bar.width() <= 0) return null;
        int windowBottom = bounds(bottom.getRootView()).bottom;
        View inner = bottom;
        for (ViewParent parent = bottom.getParent(); parent instanceof ViewGroup; parent = parent.getParent()) {
            ViewGroup group = (ViewGroup) parent;
            Rect holder = bounds(group);
            int band = holder.bottom - bar.bottom;
            if (band <= SLACK) {
                inner = group;
                continue;
            }
            boolean clear = true;
            for (int i = 0; i < group.getChildCount(); i++) {
                View child = group.getChildAt(i);
                if (child == inner || !child.isShown()) continue;
                Rect at = bounds(child);
                if (at.height() <= 0 || at.width() <= 0) continue;
                if (at.bottom > bar.bottom + SLACK && at.top < holder.bottom - SLACK) clear = false;
                if (child instanceof ViewGroup && ((ViewGroup) child).getChildCount() > 0) continue;
                if (at.height() > bar.height() || at.width() < bar.width() * WIDE) continue;
                if (holder.bottom - at.bottom <= SLACK && Math.abs(at.top - bar.bottom) <= SLACK) return child;
            }
            return clear && windowBottom - holder.bottom <= SLACK && band <= bar.height()
                && holder.width() >= bar.width() * WIDE ? group : null;
        }
        return null;
    }

    /** How much room [strip] adds under the message box: its height, or for a view around the box, the band under it. */
    static int stripRoomBelow(View strip, View bottom) {
        if (strip == null || bottom == null) return 0;
        return inside(bottom, strip) ? bounds(strip).bottom - bounds(bottom).bottom : strip.getHeight();
    }

    /** Whether [group] puts [child] where its margins say, so a negative margin lets the child reach past its edge. */
    private static boolean placesByMargins(ViewGroup group, View child) {
        if (!(child.getLayoutParams() instanceof ViewGroup.MarginLayoutParams)) return false;
        if (group instanceof FrameLayout || group instanceof LinearLayout || group instanceof RelativeLayout) return true;
        for (Class<?> type = group.getClass(); type != null; type = type.getSuperclass()) {
            String name = type.getName();
            if (name.equals("androidx.coordinatorlayout.widget.CoordinatorLayout") ||
                name.equals("androidx.constraintlayout.widget.ConstraintLayout")) return true;
        }
        return false;
    }

    /** Whether [view] is [outer] or sits somewhere inside it. */
    private static boolean inside(View view, View outer) {
        for (View at = view; at != null; ) {
            if (at == outer) return true;
            ViewParent parent = at.getParent();
            at = parent instanceof View ? (View) parent : null;
        }
        return false;
    }

    private static Rect bounds(View view) {
        int[] at = new int[2];
        view.getLocationOnScreen(at);
        return new Rect(at[0], at[1], at[0] + view.getWidth(), at[1] + view.getHeight());
    }

    /** What a chat had before its bars were changed, so every one of them can be given back exactly. */
    private static final class Install {
        final Bars bars;
        final View grown, list, top, bottom;
        /** The strip behind the status bar over the top bar, or null (see stripAbove). */
        final View strip;
        /** The strip behind the navigation bar under the message box, or null (see stripBelow). */
        final View below;
        final Float topZ, bottomZ;
        final ViewOutlineProvider topOutline, bottomOutline;
        /** Messenger's own margins and padding, taken again whenever Messenger sets new ones (see keepRoom). */
        int topMargin, bottomMargin, padTop, padBottom;
        /** When the room was last given back after Messenger took it, and how often in a row that came quickly. */
        long retookAt = Long.MIN_VALUE / 2;
        int fights;
        final boolean clipped;
        /**
         * The bars' and the strips' heights when this was built, and how far the list grew under each side, 0 for a
         * side it doesn't reach. On each side that's the bar and its strip together.
         */
        final int topHeight, bottomHeight, stripHeight, belowHeight, grewTop, grewBottom;
        /** Each strip's height when it's a view around its bar whose background frosts only that band, else 0. */
        final int band, bandBelow;
        /** Whether each bar showed on the last frame, so its band is drawn again the frame it comes or goes. */
        boolean topShown = true, bottomShown = true;
        /** What floats over the messages and was moved back out from under the bars: how far, and where it was left. */
        final Map<View, float[]> riders = new IdentityHashMap<>();
        /** Spanning opaque child views inside a bar whose background was faded so themed bars stay translucent (#364). */
        final Set<View> tinted = Collections.newSetFromMap(new IdentityHashMap<>());
        boolean broken;

        Install(Bars bars, View strip, View below) {
            this.bars = bars;
            this.grown = bars.grown;
            this.list = bars.list;
            this.top = bars.top;
            this.bottom = bars.bottom;
            this.topZ = top != null ? top.getZ() : null;
            this.bottomZ = bottom != null ? bottom.getZ() : null;
            this.topOutline = top != null ? top.getOutlineProvider() : null;
            this.bottomOutline = bottom != null ? bottom.getOutlineProvider() : null;
            ViewGroup.MarginLayoutParams margins = grown != null && grown.getLayoutParams() instanceof ViewGroup.MarginLayoutParams
                ? (ViewGroup.MarginLayoutParams) grown.getLayoutParams() : null;
            boolean grows = margins != null && list.getParent() != null;
            this.topMargin = margins != null ? margins.topMargin : 0;
            this.bottomMargin = margins != null ? margins.bottomMargin : 0;
            this.padTop = list.getPaddingTop();
            this.padBottom = list.getPaddingBottom();
            this.clipped = list instanceof ViewGroup && ((ViewGroup) list).getClipToPadding();
            this.topHeight = top != null ? top.getHeight() : 0;
            this.bottomHeight = bottom != null ? bottom.getHeight() : 0;
            boolean up = grows && bars.growsUp();
            // The strip only goes see-through when the messages reach under it too, or it would show nothing but colour.
            this.strip = up ? strip : null;
            this.stripHeight = stripRoom(this.strip, top);
            this.band = this.strip != null && inside(top, this.strip) ? stripHeight : 0;
            this.grewTop = up ? topHeight + stripHeight : 0;
            boolean down = grows && bars.growsDown();
            this.below = down ? below : null;
            this.belowHeight = stripRoomBelow(this.below, bottom);
            this.bandBelow = this.below != null && inside(bottom, this.below) ? belowHeight : 0;
            this.grewBottom = down ? bottomHeight + belowHeight : 0;
        }

        boolean holds(Bars other, View otherStrip, View otherBelow) {
            return grown == other.grown && list == other.list && top == other.top && bottom == other.bottom &&
                (top == null || top.getHeight() == topHeight) && (bottom == null || bottom.getHeight() == bottomHeight) &&
                (grewTop == 0 || (strip == otherStrip && stripRoom(strip, top) == stripHeight)) &&
                (grewBottom == 0 || (below == otherBelow && stripRoomBelow(below, bottom) == belowHeight));
        }

        /** Whether the views this was built on are still the chat's. A rebuilt chat gets a fresh search. */
        boolean alive() {
            return list.getParent() != null && (grown == null || grown.getParent() != null) &&
                (top == null || (top.getParent() != null && top.isShown())) &&
                (bottom == null || (bottom.getParent() != null && bottom.isShown())) &&
                (strip == null || (strip.getParent() != null && strip.isShown())) &&
                (below == null || (below.getParent() != null && below.isShown()));
        }
    }

    /**
     * Gives the bars their blur and the list their room. False when the chat already has exactly this, which is most
     * layouts, since a chat lays itself out again for every message. A bar whose height changed is done over, so the
     * list's room always matches what the bars take.
     */
    private static boolean install(View chat, Bars bars, View strip, View below) {
        Install had = installs.get(chat);
        if (had != null && had.holds(bars, strip, below)) return false;
        if (had != null) restore(chat);
        Install install = new Install(bars, strip, below);
        installs.put(chat, install);
        Set<View> activeTinted = Collections.newSetFromMap(new IdentityHashMap<>());
        frost(bars.top, bars.list, install.tinted, activeTinted);
        frost(bars.bottom, bars.list, install.tinted, activeTinted);
        frostStrip(install.strip, install.band, false, bars.top, bars.list);
        frostStrip(install.below, install.bandBelow, true, bars.bottom, bars.list);
        // Both bars draw over the messages that now run under them, and neither takes a shadow for being raised.
        raise(bars.top);
        raise(bars.bottom);
        if (install.grewTop > 0 || install.grewBottom > 0) {
            ViewGroup.MarginLayoutParams margins = (ViewGroup.MarginLayoutParams) bars.grown.getLayoutParams();
            margins.topMargin -= install.grewTop;
            margins.bottomMargin -= install.grewBottom;
            bars.list.setPadding(bars.list.getPaddingLeft(), install.padTop + install.grewTop,
                bars.list.getPaddingRight(), install.padBottom + install.grewBottom);
            if (bars.list instanceof ViewGroup) ((ViewGroup) bars.list).setClipToPadding(false);
            bars.grown.setLayoutParams(margins);
        }
        upkeep(chat);
        return true;
    }

    /**
     * [bar] draws the messages behind it blurred, with a see-through copy of its own colour over the blur. A bar that's
     * already frosted is left as it is, so this is also how a bar Litho gave its colour back to gets its blur again.
     * In themed chats (#364), Messenger can paint an opaque solid theme colour on a spanning child inside the bar; any
     * such spanning opaque child is cleared via ChildTint (preserving its own drawable for restore) and its visible
     * theme colour becomes the single tint layer on [bar]'s Frost and its adjacent strip, avoiding double-tinting or
     * stale strip colours across theme changes.
     */
    private static void frost(View bar, View list, Set<View> tinted, Set<View> activeTinted) {
        // The blur's render node needs Android 12; blurs says the same, but a test can swap blurs out.
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || bar == null) return;
        Drawable childOwn = clearOpaqueChildren(bar, tinted, activeTinted);
        Drawable now = bar.getBackground();
        Drawable own = now instanceof Frost ? ((Frost) now).own : now;
        Drawable tintSource = childOwn != null ? childOwn : own;
        if (now instanceof Frost && ((Frost) now).tint == tintSource) return;
        Drawable backdrop = new Backdrop(list, bar, bar.getResources().getDisplayMetrics().density * RADIUS_DP, solid(tintSource));
        bar.setBackground(new Frost(backdrop, own, faded(tintSource, bar), tintSource));
    }

    /** Clears spanning opaque solid children inside [bar] and returns the topmost visible theme drawable, if any (#364). */
    private static Drawable clearOpaqueChildren(View bar, Set<View> tinted, Set<View> activeTinted) {
        if (!(bar instanceof ViewGroup) || bar.getWidth() <= 0 || bar.getHeight() <= 0) return null;
        return clearOpaqueChildren((ViewGroup) bar, bar.getWidth(), bar.getHeight(), 0, tinted, activeTinted);
    }

    private static Drawable clearOpaqueChildren(ViewGroup group, int barWidth, int barHeight, int depth,
                                                Set<View> tinted, Set<View> activeTinted) {
        if (depth >= 2) return null;
        Drawable topmost = null;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (!child.isShown()) continue;
            if (child.getWidth() >= barWidth * WIDE && child.getHeight() >= barHeight * 0.8f) {
                Drawable bg = child.getBackground();
                if (bg instanceof ChildTint) {
                    topmost = ((ChildTint) bg).own;
                    tinted.add(child);
                    activeTinted.add(child);
                } else if (solid(bg) != null) {
                    topmost = bg;
                    child.setBackground(new ChildTint(bg));
                    tinted.add(child);
                    activeTinted.add(child);
                }
            }
            if (child instanceof ViewGroup) {
                Drawable nested = clearOpaqueChildren((ViewGroup) child, barWidth, barHeight, depth + 1, tinted, activeTinted);
                if (nested != null) topmost = nested;
            }
        }
        return topmost;
    }

    /** Restores and forgets any previously tinted child Litho detached or recycled out of the bars. */
    private static void pruneTinted(Set<View> tinted, Set<View> active) {
        for (Iterator<View> it = tinted.iterator(); it.hasNext(); ) {
            View child = it.next();
            if (active.contains(child)) continue;
            Drawable bg = child.getBackground();
            if (bg instanceof ChildTint) child.setBackground(((ChildTint) bg).own);
            it.remove();
        }
    }

    /**
     * [strip] draws the messages behind it blurred too, under a see-through copy of [bar]'s colour rather than its own,
     * so the bar looks like it runs on to the edge of the screen: the top bar up to the top (#252), the message box down
     * to the bottom when [low] (#251). A strip frosted from a colour the bar no longer has (a new chat theme) is done
     * again.
     */
    private static void frostStrip(View strip, int band, boolean low, View bar, View list) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || strip == null || bar == null) return;
        Drawable barOwn = bar.getBackground() instanceof Frost ? ((Frost) bar.getBackground()).tint : bar.getBackground();
        Drawable now = strip.getBackground();
        if (now instanceof StripFrost && ((StripFrost) now).from == barOwn) return;
        Drawable own = now instanceof Frost ? ((Frost) now).own : now;
        Integer fallback = solid(barOwn) != null ? solid(barOwn) : solid(own);
        Drawable backdrop = new Backdrop(list, strip, strip.getResources().getDisplayMetrics().density * RADIUS_DP, fallback);
        strip.setBackground(new StripFrost(backdrop, own, faded(barOwn != null ? barOwn : own, strip), barOwn, band, low, bar));
    }

    /** [drawable]'s colour when it's a colour nothing shows through, else null. */
    private static Integer solid(Drawable drawable) {
        if (!(drawable instanceof ColorDrawable)) return null;
        int color = ((ColorDrawable) drawable).getColor();
        return Color.alpha(color) == 0xFF ? color : null;
    }

    /**
     * What a bar's blur sits on (#251): the colour behind the messages, from the first view around the list with a
     * solid colour, up to the window's own. With none, [fallback], the bar's own colour. Where the list draws nothing
     * (no messages yet, the gap above the first one) the blur is see-through, and while the chat slides in over the
     * chat list that list showed through the bars.
     */
    static Integer baseColour(View list, Integer fallback) {
        for (ViewParent at = list.getParent(); at instanceof View; at = at.getParent()) {
            Integer color = solid(((View) at).getBackground());
            if (color != null) return color;
        }
        return fallback;
    }

    /**
     * [own] at the bar's see-through, as a copy, so the drawable Litho holds is never changed. One that can't be copied
     * is drawn through a see-through layer instead.
     */
    private static Drawable faded(Drawable own, View bar) {
        if (own == null) return null;
        Drawable.ConstantState state = own.getConstantState();
        Drawable copy = state != null ? state.newDrawable(bar.getResources()) : null;
        if (copy == null) return new Faded(own);
        copy = copy.mutate();
        copy.setAlpha(TINT);
        return copy;
    }

    /** A frosted bar's background: the blur, and the bar's colour over it. [own] is what the bar had, to give back. */
    static class Frost extends LayerDrawable {
        final Drawable own;
        /** The colour strips above/below match: [own], or a spanning opaque child's colour when [own] is null (#364). */
        final Drawable tint;

        Frost(Drawable backdrop, Drawable own, Drawable faded) {
            this(backdrop, own, faded, own);
        }

        Frost(Drawable backdrop, Drawable own, Drawable faded, Drawable tint) {
            super(faded == null ? new Drawable[] {backdrop} : new Drawable[] {backdrop, faded});
            this.own = own;
            this.tint = tint;
        }
    }

    /** A spanning opaque child inside a frosted bar, cleared so the bar's single Frost tint shows through, keeping [own] to restore. */
    static final class ChildTint extends LayerDrawable {
        final Drawable own;

        ChildTint(Drawable own) {
            super(new Drawable[] {new ColorDrawable(Color.TRANSPARENT)});
            this.own = own;
        }
    }

    /**
     * The frost over the status bar, or under the message box over the navigation bar when [low]. [from] is the bar's
     * colour it copies, so a new one is noticed. With a [band], it's the background of a whole view around the chat:
     * its own background is drawn as it was and the frost only in the band at the top (or the bottom), and only while
     * the bar shows, since that view holds the chat list's screen too.
     */
    static final class StripFrost extends Frost {
        final Drawable from;
        final int band;
        final boolean low;
        private final WeakReference<View> bar;

        StripFrost(Drawable backdrop, Drawable own, Drawable faded, Drawable from, int band, boolean low, View bar) {
            super(backdrop, own, faded);
            this.from = from;
            this.band = band;
            this.low = low;
            this.bar = new WeakReference<>(bar);
        }

        @Override protected void onBoundsChange(Rect bounds) {
            if (band <= 0) {
                super.onBoundsChange(bounds);
                return;
            }
            super.onBoundsChange(low
                ? new Rect(bounds.left, Math.max(bounds.top, bounds.bottom - band), bounds.right, bounds.bottom)
                : new Rect(bounds.left, bounds.top, bounds.right, Math.min(bounds.bottom, bounds.top + band)));
        }

        @Override public void draw(Canvas canvas) {
            if (band <= 0) {
                super.draw(canvas);
                return;
            }
            if (own != null) {
                own.setBounds(getBounds());
                own.draw(canvas);
            }
            View shown = bar.get();
            if (shown != null && shown.isShown()) super.draw(canvas);
        }
    }

    /**
     * A band is frosted only while its bar shows, and it belongs to a view around the chat. Back on the chat list the chat
     * goes out of sight without leaving the window, and that draws nothing above the chat's own parent again, so the band
     * kept the chat's colour over the status bar until the list scrolled (#279). It's drawn again the frame its bar
     * comes or goes.
     */
    private static void redrawBands(Install had) {
        boolean top = had.top != null && had.top.isShown();
        if (had.band > 0 && top != had.topShown) had.strip.invalidate();
        had.topShown = top;
        boolean bottom = had.bottom != null && had.bottom.isShown();
        if (had.bandBelow > 0 && bottom != had.bottomShown) had.below.invalidate();
        had.bottomShown = bottom;
    }

    /** A drawable with no copy to make, drawn see-through as it is. */
    static final class Faded extends Drawable {
        final Drawable own;

        Faded(Drawable own) {
            this.own = own;
        }

        @Override public void draw(Canvas canvas) {
            Rect at = getBounds();
            int saved = canvas.saveLayerAlpha(at.left, at.top, at.right, at.bottom, TINT);
            own.setBounds(at);
            own.draw(canvas);
            canvas.restoreToCount(saved);
        }

        @Override public void setAlpha(int alpha) { }

        @Override public void setColorFilter(android.graphics.ColorFilter filter) { }

        @Override public int getOpacity() {
            return android.graphics.PixelFormat.TRANSLUCENT;
        }
    }

    /**
     * Gives the messages their room under the bars back when Messenger set the list's padding or its view's margins
     * again after the bars were frosted: the newest message then sat behind the message box, out of reach of a scroll,
     * until the chat was opened again (#292, #298). What Messenger set becomes its own padding and margins, which is
     * what goes back when the switch goes off. A Messenger that sets them again on every frame wins after FIGHTS
     * frames in a row, so the two never lay the chat out forever.
     */
    private static void keepRoom(Install had) {
        if ((had.grewTop == 0 && had.grewBottom == 0) || had.fights >= FIGHTS) return;
        View list = had.list;
        int top = list.getPaddingTop(), bottom = list.getPaddingBottom();
        boolean padding = top != had.padTop + had.grewTop || bottom != had.padBottom + had.grewBottom;
        ViewGroup.LayoutParams params = had.grown.getLayoutParams();
        ViewGroup.MarginLayoutParams margins = params instanceof ViewGroup.MarginLayoutParams ? (ViewGroup.MarginLayoutParams) params : null;
        boolean moved = margins != null && (margins.topMargin != had.topMargin - had.grewTop
            || margins.bottomMargin != had.bottomMargin - had.grewBottom);
        if (!padding && !moved) return;
        long at = clock.getAsLong();
        had.fights = at - had.retookAt < LOOK_MS ? had.fights + 1 : 0;
        had.retookAt = at;
        android.util.Log.i("HushMessenger", "ios_bars: Messenger reset the list's room (padding " + top + "/" + bottom
            + "), gave the bars' " + had.grewTop + "/" + had.grewBottom + " back");
        if (padding) {
            if (top != had.padTop + had.grewTop) had.padTop = top;
            if (bottom != had.padBottom + had.grewBottom) had.padBottom = bottom;
            list.setPadding(list.getPaddingLeft(), had.padTop + had.grewTop, list.getPaddingRight(), had.padBottom + had.grewBottom);
        }
        if (moved) {
            if (margins.topMargin != had.topMargin - had.grewTop) had.topMargin = margins.topMargin;
            if (margins.bottomMargin != had.bottomMargin - had.grewBottom) had.bottomMargin = margins.bottomMargin;
            margins.topMargin = had.topMargin - had.grewTop;
            margins.bottomMargin = had.bottomMargin - had.grewBottom;
            had.grown.setLayoutParams(margins);
        }
    }

    /**
     * Whatever floats over the messages inside the grown view (Messenger's button back to the newest message, a strip
     * along the bottom) moved with it, so a bottom one would now sit under the message box. Each is moved back by
     * what the list grew on its side: the lower half down by the bottom bar, the upper half up by the top bar. Anything
     * that fills its parent grew with it and is left alone. Litho can move one itself, so each frame checks one is
     * still where it was left and moves it from wherever Litho put it.
     */
    private static void ride(Install install) {
        if (install.grown == null || install.grown == install.list) return;
        Set<View> seen = Collections.newSetFromMap(new IdentityHashMap<>());
        for (View node = install.list; node != install.grown; ) {
            ViewParent parent = node.getParent();
            if (!(parent instanceof ViewGroup)) break;
            ViewGroup group = (ViewGroup) parent;
            for (int i = 0; i < group.getChildCount(); i++) {
                View child = group.getChildAt(i);
                if (child == node || child == install.top || child == install.bottom) continue;
                float shift = shiftFor(install, group, child);
                if (shift == 0f) continue;
                seen.add(child);
                float[] had = install.riders.get(child);
                if (had != null && had[0] == shift && had[1] == child.getTranslationY()) continue;
                float base = had != null && had[1] == child.getTranslationY() ? child.getTranslationY() - had[0] : child.getTranslationY();
                child.setTranslationY(base + shift);
                install.riders.put(child, new float[] {shift, child.getTranslationY()});
            }
            node = group;
        }
        // One that left the list's views goes back to where it was, since Litho hands its views on to other screens.
        for (Iterator<Map.Entry<View, float[]>> it = install.riders.entrySet().iterator(); it.hasNext(); ) {
            Map.Entry<View, float[]> entry = it.next();
            if (seen.contains(entry.getKey())) continue;
            unride(entry.getKey(), entry.getValue());
            it.remove();
        }
    }

    private static float shiftFor(Install install, ViewGroup group, View child) {
        if (group.getHeight() <= 0 || child.getHeight() >= group.getHeight() * TALL) return 0f;
        boolean low = (child.getTop() + child.getBottom()) / 2f > group.getHeight() / 2f;
        return low ? -install.grewBottom : install.grewTop;
    }

    private static void unride(View rider, float[] had) {
        if (rider.getTranslationY() == had[1]) rider.setTranslationY(had[1] - had[0]);
    }

    /** A raised bar would cast a shadow onto the messages under it, and no outline means no shadow. */
    private static void raise(View bar) {
        if (bar == null) return;
        bar.setOutlineProvider(null);
        bar.setZ(bar.getZ() + 1f);
    }

    /** Puts [chat]'s bars and list back exactly as they were, for the ones this control changed. */
    static void restore(View chat) {
        Install had = installs.remove(chat);
        if (had == null) return;
        give(had.top, had.topZ, had.topOutline);
        give(had.bottom, had.bottomZ, had.bottomOutline);
        for (View child : had.tinted) {
            Drawable now = child.getBackground();
            if (now instanceof ChildTint) child.setBackground(((ChildTint) now).own);
        }
        if (had.strip != null && had.strip.getBackground() instanceof Frost) had.strip.setBackground(((Frost) had.strip.getBackground()).own);
        if (had.below != null && had.below.getBackground() instanceof Frost) had.below.setBackground(((Frost) had.below.getBackground()).own);
        for (Map.Entry<View, float[]> entry : had.riders.entrySet()) unride(entry.getKey(), entry.getValue());
        if (had.grewTop == 0 && had.grewBottom == 0) return;
        had.list.setPadding(had.list.getPaddingLeft(), had.padTop, had.list.getPaddingRight(), had.padBottom);
        if (had.list instanceof ViewGroup) ((ViewGroup) had.list).setClipToPadding(had.clipped);
        ViewGroup.LayoutParams params = had.grown.getLayoutParams();
        if (!(params instanceof ViewGroup.MarginLayoutParams)) return;
        ViewGroup.MarginLayoutParams margins = (ViewGroup.MarginLayoutParams) params;
        margins.topMargin = had.topMargin;
        margins.bottomMargin = had.bottomMargin;
        had.grown.setLayoutParams(params);
    }

    /** A bar still frosted gets back the colour it had last. One Litho has given its own colour since is already back. */
    private static void give(View bar, Float z, ViewOutlineProvider outline) {
        if (bar == null) return;
        Drawable now = bar.getBackground();
        if (now instanceof Frost) bar.setBackground(((Frost) now).own);
        bar.setOutlineProvider(outline);
        if (z != null) bar.setZ(z);
    }

    /**
     * The messages behind a bar, blurred. Each draw records the list's own drawing into a render node moved into the
     * bar's corner, hands the node the blur and draws it, so the blur is the GPU's work and the messages behind the
     * bar are the ones on screen. The list is no parent of the bar, so nothing draws itself here. The blur goes on the
     * chat's own solid colour, so nothing from behind the chat shows through the bar.
     */
    @TargetApi(Build.VERSION_CODES.S)
    static final class Backdrop extends Drawable {
        private final WeakReference<View> source, holder;
        private final RenderNode node = new RenderNode("hush-ios-bar");
        private final float radius;
        /** The bar's own colour when it's solid, for a chat with no solid colour around the list. */
        private final Integer fallback;
        private final Paint base = new Paint();

        Backdrop(View source, View holder, float radius, Integer fallback) {
            this.source = new WeakReference<>(source);
            this.holder = new WeakReference<>(holder);
            this.radius = radius;
            this.fallback = fallback;
        }

        @Override public void draw(Canvas canvas) {
            View list = source.get(), bar = holder.get();
            Rect at = getBounds();
            if (list == null || bar == null || at.isEmpty()) return;
            Integer color = baseColour(list, fallback);
            if (color != null) {
                base.setColor(color);
                canvas.drawRect(at, base);
            }
            if (!(canvas instanceof RecordingCanvas) || list.getWidth() <= 0 || list.getHeight() <= 0) return;
            try {
                node.setPosition(0, 0, at.width(), at.height());
                RecordingCanvas into = node.beginRecording();
                try {
                    int[] mine = new int[2], theirs = new int[2];
                    bar.getLocationOnScreen(mine);
                    View wallpaper = themeWallpaper(list, bar);
                    if (wallpaper != null && wallpaper.getWidth() > 0 && wallpaper.getHeight() > 0) {
                        wallpaper.getLocationOnScreen(theirs);
                        int dx = theirs[0] - mine[0] - at.left;
                        int dy = wallpaperOffsetY(theirs[1], wallpaper.getHeight(), mine[1] + at.top, at.height());
                        float alpha = wallpaper.getAlpha();
                        int saved = alpha < 1f
                            ? into.saveLayerAlpha(0, 0, at.width(), at.height(), Math.max(0, Math.min(255, Math.round(alpha * 255f))))
                            : into.save();
                        into.translate(dx, dy);
                        wallpaper.draw(into);
                        into.restoreToCount(saved);
                    }
                    list.getLocationOnScreen(theirs);
                    into.translate(theirs[0] - mine[0] - at.left, theirs[1] - mine[1] - at.top);
                    list.draw(into);
                } finally {
                    node.endRecording();
                }
                node.setRenderEffect(RenderEffect.createBlurEffect(radius, radius, Shader.TileMode.CLAMP));
                canvas.save();
                canvas.translate(at.left, at.top);
                ((RecordingCanvas) canvas).drawRenderNode(node);
                canvas.restore();
            } catch (Throwable error) {
                Settings.hookFailedPrivately(KEY, "Can't blur behind the chat's bar", error);
            }
        }

        @Override public void setAlpha(int alpha) { }

        @Override public void setColorFilter(android.graphics.ColorFilter filter) { }

        @Override public int getOpacity() {
            return android.graphics.PixelFormat.TRANSLUCENT;
        }
    }

    /**
     * Vertical draw offset for [wallpaper] inside a bar at [barTop]..[barTop+barHeight]. Uses exact screen alignment
     * when the wallpaper spans behind the bar, and edge-clamps to the wallpaper's nearest edge when the wallpaper is
     * framed between the top and bottom bars so it still contributes blurred theme pixels rather than clipping to 0.
     */
    static int wallpaperOffsetY(int wallTop, int wallHeight, int barTop, int barHeight) {
        int raw = wallTop - barTop;
        if (wallHeight <= barHeight) return 0;
        if (raw > 0) return 0;
        if (raw + wallHeight < barHeight) return barHeight - wallHeight;
        return raw;
    }

    /**
     * A full-chat wallpaper sibling behind [list] in a themed chat (#364), drawn under [list] into the blurred
     * RenderNode so translucent bars blur the theme background smoothly instead of showing a solid-colour split.
     */
    static View themeWallpaper(View list, View bar) {
        if (list == null) return null;
        View node = list;
        for (int depth = 0; depth < 4 && node.getParent() instanceof ViewGroup; depth++) {
            ViewGroup parent = (ViewGroup) node.getParent();
            int index = parent.indexOfChild(node);
            int width = parent.getWidth(), height = parent.getHeight();
            if (width > 0 && height > 0) {
                for (int i = index - 1; i >= 0; i--) {
                    View sibling = parent.getChildAt(i);
                    if (sibling == bar || !sibling.isShown()) continue;
                    if (sibling.getWidth() < width * WIDE || sibling.getHeight() < height * TALL) continue;
                    Drawable bg = sibling.getBackground();
                    if (bg != null && !(bg instanceof Frost) && !(bg instanceof ColorDrawable)) return sibling;
                    if (sibling instanceof android.widget.ImageView && ((android.widget.ImageView) sibling).getDrawable() != null) return sibling;
                }
            }
            node = parent;
        }
        return null;
    }
}
