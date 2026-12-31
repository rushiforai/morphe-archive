package app.hushmessenger.extension;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Picture;
import android.os.SystemClock;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Changing tab with a sideways swipe on the home screen. Messenger swaps one tab's page in and out of the same
 * fragment instead of holding them in a pager, so there is nothing there to swipe. The home screen's view goes inside
 * a frame that watches for a sideways drag and then makes the same call a tab button makes, for the tab next to the
 * open one in the bar's own order. Hidden tabs are skipped, so a swipe lands where a tap would.
 */
public final class TabSwipe {
    static final String KEY = "tab_swipe";
    /** How far sideways, as a share of the screen's width, commits the swipe. */
    private static final float COMMIT_WIDTH = 0.15f;
    /** The floor under that share, in dp, so a short screen still needs a real drag. */
    private static final float COMMIT_DP = 56f;
    /** Slops before the drag counts, which leaves a list that scrolls sideways time to claim the gesture first. */
    private static final int TAKE_SLOPS = 3;
    /** How much more sideways than up and down the drag has to be. */
    private static final float SIDEWAYS = 1.5f;

    private TabSwipe() {}

    /**
     * The patched view builder calls this with the view it was about to hand back and the fragment that built it. The
     * frame goes on only while the switch is on, or Your own Chats background is (#326), whose picture it carries, or
     * Mark all as read is (#433), whose long press on Chats it watches for, so with all of them off Messenger keeps the
     * view hierarchy it always had.
     */
    public static View wrap(View root, Object home) {
        return wrap(root, home, HostScreens.tabSwipeRoute());
    }

    /** The same work against a route given to it, which is how a test drives it without a patched stub. */
    static View wrap(View root, Object home, String route) {
        try {
            if (root == null || home == null || root.getParent() != null
                || !(Settings.tabSwipe() || TabSlide.on() || ChatsBackground.on() || MarkAllRead.on())) return root;
            // The extension alone, or a patch that didn't prove the route, leaves the home screen stock.
            if (route == null || route.isEmpty()) return root;
            Route target = Route.of(route, home.getClass());
            SwipeFrame frame = new SwipeFrame(root.getContext(), target, home);
            ViewGroup.LayoutParams params = root.getLayoutParams();
            if (params != null) {
                frame.setLayoutParams(params);
                root.setLayoutParams(new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            }
            frame.addView(root);
            frame.background = ChatsBackground.dress(frame, root, () -> target.current(home));
            return frame;
        } catch (Throwable error) {
            Settings.hookFailedPrivately(KEY, "Can't watch the home screen for a swipe", error);
            return root;
        }
    }

    /**
     * The frame around the home screen. Every touch goes straight through until a drag is clearly sideways. One that
     * starts on the tab bar with Slide along the tab bar on slides along it instead ([TabSlide]).
     */
    static final class SwipeFrame extends FrameLayout {
        private final Route route;
        private final Object home;
        private final int slop;
        private float downX;
        private float downY;
        private boolean taken;
        /** The bar the finger went down on, with Slide along the tab bar on, or null. */
        private TabSlide.Bar bar;
        private boolean sliding;
        /** The tab that was open when the slide first opened another, which a cancelled slide goes back to, or null. */
        private Object slidFrom;
        /** The page following the finger, with Page follows your finger on, or null. */
        private TabFollow.Drag follow;
        private boolean tabAfter;
        private boolean tabBefore;
        /** Which tab each page Messenger built belongs to, learnt as each one shows when a swipe or a tab tap starts. */
        private final Map<View, Object> pagesBuilt = new WeakHashMap<>();
        /** A picture of each tab's page the last time it was left, for Page follows your finger. */
        private final Map<Object, TabFollow.Shot> pictures = new HashMap<>();
        /** Set when this touch went down on a swipe still changing the tab, so the page on screen may not be its own. */
        private boolean cutShort;
        /** Whether this touch went down on a row that scrolls sideways, once [sideChecked] says it was asked (#258). */
        private boolean sideList;
        private boolean sideChecked;
        private final Matrix inverse = new Matrix();
        private final float[] point = new float[2];
        /** Your own Chats background's keeper, or null when it's off or has no picture. */
        ChatsBackground.Keeper background;
        /** Mark all as read's long press on Chats: waiting while a finger rests on Chats, and held once it fired. */
        private final Runnable chatsHeld = this::chatsHeld;
        private boolean holdWaiting;
        private boolean held;
        private float holdX;
        private float holdY;

        SwipeFrame(Context context, Route route, Object home) {
            super(context);
            this.route = route;
            this.home = home;
            this.slop = ViewConfiguration.get(context).getScaledTouchSlop();
        }

        /**
         * Watches every touch for Mark all as read's long press, ahead of the swipe and the slide, which only see what
         * reaches the intercept. Once the press fired, the rest of that touch goes nowhere.
         */
        @Override
        public boolean dispatchTouchEvent(MotionEvent event) {
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                held = false;
                waitForHold(event);
            } else if (held) {
                if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) held = false;
                return true;
            } else if (holdWaiting && (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL
                    || action == MotionEvent.ACTION_POINTER_DOWN
                    || (action == MotionEvent.ACTION_MOVE && Math.hypot(event.getRawX() - holdX, event.getRawY() - holdY) > slop))) {
                stopWaiting();
            }
            return super.dispatchTouchEvent(event);
        }

        /** A finger going down on Chats in the bar starts the long press's wait, with Mark all as read on. */
        private void waitForHold(MotionEvent event) {
            stopWaiting();
            if (!MarkAllRead.on()) return;
            try {
                TabSlide.Bar under = barAt(Math.round(event.getRawX()), Math.round(event.getRawY()));
                if (under == null) return;
                int index = under.indexUnder(event.getRawX(), event.getRawY());
                if (index < 0 || !MarkAllRead.isChats(under.tabs.get(index))) return;
                holdX = event.getRawX();
                holdY = event.getRawY();
                holdWaiting = true;
                postDelayed(chatsHeld, ViewConfiguration.getLongPressTimeout());
            } catch (Throwable error) {
                Settings.hookFailedPrivately(MarkAllRead.KEY, "Can't watch Chats for a long press", error);
            }
        }

        private void stopWaiting() {
            if (holdWaiting) removeCallbacks(chatsHeld);
            holdWaiting = false;
        }

        /**
         * The finger stayed on Chats: whatever the press started underneath, the tab button's own press included, is
         * called off the way a long press calls it off, and Mark all as read's menu opens over the finger.
         */
        private void chatsHeld() {
            holdWaiting = false;
            if (!MarkAllRead.on()) return;
            held = true;
            performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
            long now = SystemClock.uptimeMillis();
            MotionEvent cancel = MotionEvent.obtain(now, now, MotionEvent.ACTION_CANCEL, 0, 0, 0);
            try {
                super.dispatchTouchEvent(cancel);
                MarkAllRead.showMenu(this, Math.round(holdX), Math.round(holdY), home);
            } catch (Throwable error) {
                Settings.hookFailedPrivately(MarkAllRead.KEY, "Can't open Mark all as read", error);
            } finally {
                cancel.recycle();
            }
        }

        @Override
        public boolean onInterceptTouchEvent(MotionEvent event) {
            try {
                int action = event.getActionMasked();
                if (action == MotionEvent.ACTION_DOWN) {
                    downX = event.getX();
                    downY = event.getY();
                    taken = false;
                    sideList = sideChecked = false;
                    cutShort = endFollow(true);
                    endSlide();
                    bar = TabSlide.on() ? barAt(Math.round(event.getRawX()), Math.round(event.getRawY())) : null;
                    onTabBar(event);
                } else if (action == MotionEvent.ACTION_MOVE && !taken && event.getPointerCount() == 1 && bar != null) {
                    float sideways = Math.abs(event.getX() - downX);
                    // Nothing on the bar scrolls, so a slop is enough to tell a slide from a tap.
                    if (TabSlide.on() && sideways >= slop && sideways > Math.abs(event.getY() - downY)) {
                        taken = sliding = true;
                        bar.slideTo(event.getRawX());
                        Settings.activeAt.put(TabSlide.KEY, System.currentTimeMillis());
                    }
                } else if (action == MotionEvent.ACTION_MOVE && !taken && event.getPointerCount() == 1
                        && Settings.enabled(KEY)) {
                    float sideways = Math.abs(event.getX() - downX);
                    boolean wouldTake = sideways >= (long) slop * TAKE_SLOPS
                        && sideways > Math.abs(event.getY() - downY) * SIDEWAYS;
                    // A list that scrolls sideways asks to keep the gesture only once a move of it scrolled, which
                    // never happens at its start or on a quick first move (People's story cards, #258). So a touch
                    // that went down on one is left to it. This asks here rather than at the down because Compose
                    // answers for the spot its last finger went down on, which it has seen by now.
                    if (wouldTake && !sideChecked) {
                        sideChecked = true;
                        sideList = scrollsSideways(this, downX, downY, 0);
                    }
                    taken = wouldTake && !sideList;
                    if (taken) startFollow();
                }
            } catch (Throwable error) {
                Settings.hookFailedPrivately(sliding || bar != null ? TabSlide.KEY : KEY, "Can't read the swipe", error);
                taken = false;
                endSlide();
            }
            return taken || super.onInterceptTouchEvent(event);
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            if (sliding) return slide(event);
            if (!taken) return super.onTouchEvent(event);
            int action = event.getActionMasked();
            float moved = event.getX() - downX;
            if (action == MotionEvent.ACTION_MOVE) {
                if (follow != null) followTo(moved);
            } else if (action == MotionEvent.ACTION_POINTER_DOWN && follow != null) {
                // A second finger isn't a swipe between tabs any more, so the page goes back and the gesture is let be.
                taken = false;
                letGo(false, 0);
            } else if (action == MotionEvent.ACTION_UP) {
                taken = false;
                float floor = COMMIT_DP * getResources().getDisplayMetrics().density;
                boolean commits = Math.abs(moved) >= Math.max(getWidth() * COMMIT_WIDTH, floor);
                int direction = moved < 0 ? 1 : -1;
                if (follow == null) {
                    if (commits) step(direction);
                } else {
                    letGo(commits && (direction > 0 ? tabAfter : tabBefore), direction);
                }
            } else if (action == MotionEvent.ACTION_CANCEL) {
                taken = false;
                if (follow != null) letGo(false, 0);
            }
            return true;
        }

        /**
         * Whether a shown view group under [x],[y] (in [group]'s own coordinates) can scroll sideways either way. Only
         * groups count: a line of text too long for its view says it scrolls too, and a row's name isn't a list.
         */
        private boolean scrollsSideways(ViewGroup group, float x, float y, int depth) {
            for (int index = group.getChildCount() - 1; index >= 0; index--) {
                View child = group.getChildAt(index);
                if (child == null || child.getVisibility() != View.VISIBLE) continue;
                // Where a touch lands in the child, the way ViewGroup works it out: scrolled, placed, then moved.
                point[0] = x + group.getScrollX() - child.getLeft();
                point[1] = y + group.getScrollY() - child.getTop();
                Matrix matrix = child.getMatrix();
                if (!matrix.isIdentity() && matrix.invert(inverse)) inverse.mapPoints(point);
                float localX = point[0];
                float localY = point[1];
                if (localX < 0 || localY < 0 || localX >= child.getWidth() || localY >= child.getHeight()) continue;
                if (!(child instanceof ViewGroup)) continue;
                if (child.canScrollHorizontally(1) || child.canScrollHorizontally(-1)) return true;
                if (depth < 48 && scrollsSideways((ViewGroup) child, localX, localY, depth + 1)) return true;
            }
            return false;
        }

        @Override
        protected void onDetachedFromWindow() {
            endFollow(false);
            super.onDetachedFromWindow();
        }

        /** The side beside the moving page goes over everything the home screen drew, the tab bar left out. */
        @Override
        protected void dispatchDraw(Canvas canvas) {
            super.dispatchDraw(canvas);
            TabFollow.Drag drag = follow;
            if (drag != null) drag.draw(canvas);
        }

        /** A tab's page comes or goes with a layout, so Your own Chats background looks again at what covers it. */
        @Override
        protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
            super.onLayout(changed, left, top, right, bottom);
            if (background != null) background.laidOut();
        }

        /** Pictures taken at another size don't fit any more. */
        @Override
        protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
            super.onSizeChanged(width, height, oldWidth, oldHeight);
            pictures.clear();
        }

        /** Nor do ones taken with another theme. */
        @Override
        protected void onConfigurationChanged(Configuration configuration) {
            super.onConfigurationChanged(configuration);
            pictures.clear();
        }

        /** With Page follows your finger on, the views that move along with this swipe, and which ways a tab is left. */
        private void startFollow() {
            try {
                if (!TabFollow.on()) {
                    pictures.clear();
                    return;
                }
                List<View> moving = TabFollow.pages(this);
                if (moving.isEmpty()) return;
                Object after = next(1);
                Object before = next(-1);
                tabAfter = after != null;
                tabBefore = before != null;
                // The page this swipe may leave, still at rest, for the next time a swipe heads back to its tab.
                if (!cutShort) keepPicture(moving);
                follow = new TabFollow.Drag(this, moving, pagesBuilt, pictures, route.current(home), before, after);
            } catch (Throwable error) {
                Settings.hookFailedPrivately(TabFollow.KEY, "Can't move the page with the finger", error);
                follow = null;
            }
        }

        /** A finger going down on the tab bar may be about to leave the open tab, so its page's picture is taken now. */
        private void onTabBar(MotionEvent event) {
            if (!TabFollow.on()) {
                pictures.clear();
                return;
            }
            if (cutShort) return;
            try {
                View tabBar = TabFollow.bar(this);
                if (tabBar == null || !TabFollow.box(this, tabBar).contains(Math.round(event.getX()), Math.round(event.getY()))) {
                    return;
                }
                keepPicture(TabFollow.pages(this));
            } catch (Throwable error) {
                Settings.hookFailedPrivately(TabFollow.KEY, "Can't take a picture of the page", error);
            }
        }

        /** Takes the open tab's picture from [moving], and learns which of Messenger's pages is that tab's. */
        private void keepPicture(List<View> moving) {
            try {
                Object tab = route.current(home);
                if (tab == null || moving.isEmpty()) return;
                View page = TabFollow.openPage(this, moving);
                if (page != null) pagesBuilt.put(page, tab);
                TabFollow.Shot shot = TabFollow.Shot.of(this, moving);
                if (shot == null) return;
                pictures.put(tab, shot);
                TabFollow.keepPictures(this, pictures);
            } catch (Throwable error) {
                // The swipe still works without it: the tab's page or colour comes in beside instead.
                Settings.hookFailedPrivately(TabFollow.KEY, "Can't take a picture of the page", error);
            }
        }

        /** A picture kept for [tab], or null. Tests read it. */
        Picture pictureOf(Object tab) {
            TabFollow.Shot shot = pictures.get(tab);
            return shot == null ? null : shot.picture;
        }

        private void followTo(float moved) {
            try {
                // Switched off mid-swipe: everything goes back, and the swipe ends the plain way.
                if (!TabFollow.on()) {
                    pictures.clear();
                    endFollow(false);
                    return;
                }
                follow.follow(moved, moved < 0 ? tabAfter : tabBefore);
            } catch (Throwable error) {
                Settings.hookFailedPrivately(TabFollow.KEY, "Can't move the page with the finger", error);
                endFollow(false);
            }
        }

        /** The finger came up: the page goes on to the next tab when the swipe committed and there is one, or springs back. */
        private void letGo(boolean commits, int direction) {
            try {
                if (commits) follow.commit(direction, () -> step(direction));
                else follow.back();
            } catch (Throwable error) {
                Settings.hookFailedPrivately(TabFollow.KEY, "Can't move the page with the finger", error);
                endFollow(false);
            }
        }

        /**
         * Ends a page still sliding with every view back in place, and with [changeTab] the tab it was changing to. True
         * when that tab was still changing.
         */
        private boolean endFollow(boolean changeTab) {
            TabFollow.Drag was = follow;
            follow = null;
            if (was == null) return false;
            invalidate();
            try {
                return was.finish(changeTab);
            } catch (Throwable error) {
                Settings.hookFailedPrivately(TabFollow.KEY, "Can't put the page back", error);
                return true;
            }
        }

        /** The page following the finger, or null. Tests read it. */
        TabFollow.Drag following() {
            return follow;
        }

        /**
         * A slide along the bar: the highlight follows the finger and each tab opens as the highlight gets to it, so
         * Messenger's own highlight on the open tab keeps up with it (#285). Letting go leaves the tab under it open, and
         * a cancelled slide goes back to the tab it started on.
         */
        private boolean slide(MotionEvent event) {
            int action = event.getActionMasked();
            try {
                if (action == MotionEvent.ACTION_MOVE) {
                    bar.slideTo(event.getRawX());
                    openUnder(event.getRawX());
                } else if (action == MotionEvent.ACTION_UP) {
                    Object tab = bar.tabs.get(bar.indexAt(event.getRawX()));
                    endSlide();
                    if (route.current(home) != tab) route.select(home, tab);
                } else if (action == MotionEvent.ACTION_CANCEL) {
                    Object from = slidFrom;
                    endSlide();
                    if (from != null && route.current(home) != from) route.select(home, from);
                }
            } catch (Throwable error) {
                Settings.hookFailedPrivately(TabSlide.KEY, "Can't change the tab", error);
                endSlide();
            }
            return true;
        }

        /** The bar under the point on screen, matched to the tabs the home screen has. */
        private TabSlide.Bar barAt(int x, int y) throws Throwable {
            List<?> all = route.tabs(home);
            if (all == null || all.isEmpty()) return null;
            List<Object> every = new ArrayList<Object>(all);
            return TabSlide.barAt(this, x, y, Settings.visibleTabs(new ArrayList<Object>(all)), every);
        }

        /** Opens the tab under the finger at [x] when it isn't the open one, the way a tap on its button would. */
        private void openUnder(float x) throws Throwable {
            Object tab = bar.tabs.get(bar.indexAt(x));
            Object open = route.current(home);
            // Search's button opens the search screen, which a finger sliding past it doesn't mean to do.
            if (open == tab || Settings.opensSearch(tab)) return;
            if (slidFrom == null) slidFrom = open;
            route.select(home, tab);
        }

        private void endSlide() {
            if (bar != null) bar.end();
            bar = null;
            slidFrom = null;
            if (sliding) taken = false;
            sliding = false;
        }

        /** The slide's bar while a finger slides along it, or null. Tests read it. */
        TabSlide.Bar sliding() {
            return sliding ? bar : null;
        }

        /** One tab along the bar, or nothing at either end. */
        private void step(int direction) {
            try {
                Object tab = next(direction);
                if (tab != null) route.select(home, tab);
            } catch (Throwable error) {
                Settings.hookFailedPrivately(KEY, "Can't change the tab", error);
            }
        }

        /** The tab one along the bar from the open one, or null at that end. */
        private Object next(int direction) throws Throwable {
            Object open = route.current(home);
            List<?> all = route.tabs(home);
            if (open == null || all == null || all.isEmpty()) return null;
            // The bar leaves out the tabs Hush hides, and a swipe should land where a tap can.
            List<Object> shown = Settings.visibleTabs(new ArrayList<Object>(all));
            int at = at(shown, open);
            if (at < 0) {
                shown = new ArrayList<Object>(all);
                at = at(shown, open);
            }
            if (at < 0) return null;
            int next = at + direction;
            // Search has no page to swipe to: its button opens the search screen, so the swipe goes on to the tab past it.
            while (next >= 0 && next < shown.size() && Settings.opensSearch(shown.get(next))) next += direction;
            if (next < 0 || next >= shown.size()) return null;
            return shown.get(next);
        }

        private static int at(List<?> tabs, Object open) {
            for (int i = 0; i < tabs.size(); i++) if (tabs.get(i) == open) return i;
            return -1;
        }
    }

    /**
     * The patch's proof, "Lhome;->open()LTab;|Lhome;->config:LConfig;|LConfig;->tabs:Ljava/util/List;|Lhome;->select(LTab;)V",
     * bound to the fragment's own class and checked against it again here.
     */
    static final class Route {
        private final Method current;
        private final Field config;
        private final Field tabs;
        private final Method select;

        private Route(Method current, Field config, Field tabs, Method select) {
            this.current = current;
            this.config = config;
            this.tabs = tabs;
            this.select = select;
        }

        static Route of(String route, Class<?> owner) throws ReflectiveOperationException {
            String[] parts = route.split("\\|", -1);
            if (parts.length != 4) throw new IllegalStateException("The tab route doesn't name four members");
            String[] open = member(parts[0]), held = member(parts[1]), list = member(parts[2]), pick = member(parts[3]);
            String type = descriptor(owner);
            if (!type.equals(open[0]) || !type.equals(held[0]) || !type.equals(pick[0])) {
                throw new IllegalStateException("The tab route doesn't name this home screen");
            }
            Method current = owner.getDeclaredMethod(open[1]);
            Field config = owner.getDeclaredField(held[1]);
            Class<?> tab = current.getReturnType();
            Method select = owner.getDeclaredMethod(pick[1], tab);
            Field tabs = config.getType().getDeclaredField(list[1]);
            if (!open[2].equals("()" + descriptor(tab)) || !held[2].equals(":" + descriptor(config.getType()))
                    || !list[0].equals(descriptor(config.getType())) || !list[2].equals(":Ljava/util/List;")
                    || !pick[2].equals("(" + descriptor(tab) + ")V") || tabs.getType() != List.class
                    || Modifier.isStatic(current.getModifiers()) || Modifier.isStatic(select.getModifiers())
                    || Modifier.isStatic(config.getModifiers()) || Modifier.isStatic(tabs.getModifiers())) {
                throw new IllegalStateException("The tab route has the wrong shape");
            }
            current.setAccessible(true);
            select.setAccessible(true);
            config.setAccessible(true);
            tabs.setAccessible(true);
            return new Route(current, config, tabs, select);
        }

        /** A member descriptor split into its owner, its name and the rest: ":Ltype;" or "(arguments)answer". */
        private static String[] member(String part) {
            int arrow = part.indexOf("->");
            String rest = arrow < 0 ? "" : part.substring(arrow + 2);
            int field = rest.indexOf(':'), call = rest.indexOf('(');
            int cut = field < 0 ? call : call < 0 ? field : Math.min(field, call);
            if (arrow <= 0 || cut <= 0) throw new IllegalStateException("The tab route isn't made of members");
            return new String[] {part.substring(0, arrow), rest.substring(0, cut), rest.substring(cut)};
        }

        private static String descriptor(Class<?> type) {
            return "L" + type.getName().replace('.', '/') + ";";
        }

        Object current(Object home) throws Throwable {
            return call(current, home);
        }

        List<?> tabs(Object home) throws IllegalAccessException {
            Object held = config.get(home);
            return held == null ? null : (List<?>) tabs.get(held);
        }

        void select(Object home, Object tab) throws Throwable {
            call(select, home, tab);
        }

        private static Object call(Method method, Object on, Object... arguments) throws Throwable {
            try {
                return method.invoke(on, arguments);
            } catch (InvocationTargetException error) {
                throw error.getCause() != null ? error.getCause() : error;
            }
        }
    }
}
