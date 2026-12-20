package app.template.extension;

import android.content.Context;
import android.content.res.Configuration;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.animation.Interpolator;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.WeakHashMap;

/** Hide only the verified native chrome of the foreground tablet details page. */
final class DetailsBars {
    private static boolean loggedLinear;
    // One owner per window. A new details page releases the previous owner's bars first.
    private static final WeakHashMap<View, WeakReference<Watcher>> ACTIVE = new WeakHashMap<>();

    private DetailsBars() {}

    static void apply(View root) {
        try {
            if (!tablet(root)) return;
            Context context = root.getContext();
            View own = byName(root, "video_info_toolbar");
            if (own != null && own.getVisibility() != View.GONE) own.setVisibility(View.GONE);
            View collapsing = byName(root, "video_info_collapsing_toolbar");
            if (collapsing != null) makeLinear(context, collapsing);
            int key = idOf(context, "video_info_appbar");
            if (key == 0) return;
            Object known = root.getTag(key);
            if (known instanceof Watcher) {
                ((Watcher) known).sync();
                return;
            }
            if (known != null) return;
            Watcher watcher = new Watcher(root, own, byName(root, "video_info_appbar"),
                    byName(root, "root_scroll_view"));
            root.setTag(key, watcher);
            root.addOnAttachStateChangeListener(watcher);
            if (root.isAttachedToWindow()) watcher.onViewAttachedToWindow(root);
        } catch (Throwable t) {
            DebugLog.log(root.getContext(), "DetailsBars apply: " + t.getClass().getSimpleName());
        }
    }

    // Stage 97 deferred UI action must share the selected-tab ownership check.
    static boolean foreground97(View root){
        try{
            int key=idOf(root.getContext(),"video_info_appbar");
            Object known=key==0?null:root.getTag(key);
            return known instanceof Watcher&&((Watcher)known).foreground();
        }catch(Throwable ignored){return false;}
    }

    private static boolean tablet(View root) {
        Configuration c = root.getResources().getConfiguration();
        return c.smallestScreenWidthDp >= 600 && c.orientation == Configuration.ORIENTATION_LANDSCAPE;
    }

    /** Remove the scroll curve of the collapsing top area (a field of type Interpolator in its layout params). */
    private static void makeLinear(Context context, View collapsing) {
        ViewGroup.LayoutParams params = collapsing.getLayoutParams();
        if (params == null) return;
        boolean changed = false;
        for (Class<?> c = params.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                try {
                    if (f.getType() != Interpolator.class) continue;
                    f.setAccessible(true);
                    if (f.get(params) != null) {
                        f.set(params, null);
                        changed = true;
                    }
                } catch (Throwable ignored) {
                }
            }
        }
        if (changed) {
            collapsing.requestLayout();
            if (!loggedLinear) {
                loggedLinear = true;
                DebugLog.log(context, "DetailsBars: the top area now collapses one to one with the finger");
            }
        }
    }

    private static final class Watcher implements View.OnAttachStateChangeListener,
            ViewTreeObserver.OnGlobalLayoutListener, ViewTreeObserver.OnPreDrawListener {
        final View root, own, area, scroll;
        final int hostId, fragmentTag, navId, mainBarId, searchBarId;
        final ArrayList<View> hidden = new ArrayList<>();
        ViewTreeObserver observer;
        View window, tab, nav;
        Method selection;
        int tabId;
        boolean active, busy;

        Watcher(View root, View own, View area, View scroll) {
            this.root = root;
            this.own = own;
            this.area = area;
            this.scroll = scroll;
            Context c = root.getContext();
            hostId = idOf(c, "fragment_container");
            fragmentTag = idOf(c, "fragment_container_view_tag");
            navId = idOf(c, "home_bottom_nav");
            mainBarId = idOf(c, "main_app_bar");
            searchBarId = idOf(c, "search_app_bar_layout");
        }

        @Override public void onViewAttachedToWindow(View v) {
            if (observer != null) return;
            observer = root.getViewTreeObserver();
            observer.addOnGlobalLayoutListener(this);
            sync();
        }

        @Override public void onViewDetachedFromWindow(View v) {
            deactivate();
            if (observer != null && observer.isAlive()) observer.removeOnGlobalLayoutListener(this);
            ViewTreeObserver current = root.getViewTreeObserver();
            if (current != observer && current.isAlive()) current.removeOnGlobalLayoutListener(this);
            observer = null;
            window = tab = nav = null;
            selection = null;
            tabId = 0;
        }

        /** Native hx2.q0 attaches the selected fragment with its numeric menu id as tag.
         * Find that actual tab's view, never infer it from the page title or position. */
        boolean foreground() throws Exception {
            if (!root.isAttachedToWindow() || !root.isShown() || root.getWindowVisibility() != View.VISIBLE
                    || !tablet(root) || hostId == 0 || fragmentTag == 0 || navId == 0) return false;
            View actualTab = null;
            for (View v = root; v.getParent() instanceof View; v = (View) v.getParent()) {
                View parent = (View) v.getParent();
                if (parent.getId() == hostId) {
                    actualTab = v;
                    break;
                }
            }
            if (actualTab == null || !actualTab.isShown()) return false;
            if (tab != actualTab || window != root.getRootView() || selection == null) {
                Object fragment = actualTab.getTag(fragmentTag);
                if (fragment == null) return false;
                String tag = (String) fragment.getClass().getMethod("getTag").invoke(fragment);
                if (tag == null) return false;
                int id = Integer.parseInt(tag);
                View actualWindow = root.getRootView();
                View actualNav = actualWindow.findViewById(navId);
                if (actualNav == null || id == 0) return false;
                Method method = actualNav.getClass().getMethod("getSelectedItemId");
                if (active) deactivate();
                window = actualWindow;
                tab = actualTab;
                nav = actualNav;
                selection = method;
                tabId = id;
            }
            // Visibility alone is insufficient during hide/show transitions.
            return ((Number) selection.invoke(nav)).intValue() == tabId;
        }

        @Override public void onGlobalLayout() { sync(); }

        void sync() {
            if (busy) return;
            busy = true;
            try {
                if (!foreground()) {
                    deactivate();
                    return;
                }
                if (!active) {
                    WeakReference<Watcher> previous = ACTIVE.get(window);
                    Watcher old = previous == null ? null : previous.get();
                    if (old != null && old != this) old.deactivate();
                    ACTIVE.put(window, new WeakReference<>(this));
                    active = true;
                    ViewTreeObserver live = root.getViewTreeObserver();
                    live.addOnPreDrawListener(this);
                    DebugLog.log(root.getContext(), "Stage95 details bars active");
                }
                keepOwn();
                maintainHidden();
                // Only this tab's verified bars. Skip the details subtree and recycled content.
                hideBars(tab);
            } catch (Throwable t) {
                deactivate(); // fail open; never leave unrelated pages hidden
            } finally {
                busy = false;
            }
        }

        private void keepOwn() {
            if (own != null && own.getVisibility() != View.GONE) own.setVisibility(View.GONE);
            if (area != null && DetailsFrame.isFlat(scroll) && area.getVisibility() != View.GONE)
                area.setVisibility(View.GONE);
        }

        private void hideBars(View v) {
            if (v == root || v.getVisibility() != View.VISIBLE) return;
            int id = v.getId();
            if ((mainBarId != 0 && id == mainBarId) || (searchBarId != 0 && id == searchBarId)) {
                if (!contains(v, root)) {
                    if (!hidden.contains(v)) hidden.add(v);
                    v.setVisibility(View.INVISIBLE);
                }
                return;
            }
            if (!(v instanceof ViewGroup)) return;
            String name = v.getClass().getName();
            if (name.endsWith("RecyclerView") || name.endsWith("ListView")
                    || name.endsWith("ViewPager") || name.endsWith("ViewPager2")) return;
            ViewGroup group = (ViewGroup)v;
            for (int i = 0; i < group.getChildCount(); i++) hideBars(group.getChildAt(i));
        }

        /** No window-wide scanning per frame. Only the active page has a draw guard. */
        @Override public boolean onPreDraw() {
            if (!active) return true;
            try {
                if (!foreground()) {
                    deactivate();
                } else {
                    keepOwn();
                    maintainHidden();
                }
            } catch (Throwable t) {
                deactivate();
            }
            return true;
        }

        private void maintainHidden() {
            for (int i = hidden.size() - 1; i >= 0; i--) {
                View bar = hidden.get(i);
                if (bar.getVisibility() == View.GONE) {
                    // Native code now owns visibility; do not later resurrect this bar.
                    hidden.remove(i);
                } else if (!contains(tab, bar)) {
                    if (bar.getVisibility() == View.INVISIBLE) bar.setVisibility(View.VISIBLE);
                    hidden.remove(i);
                } else if (bar.getVisibility() == View.VISIBLE) {
                    bar.setVisibility(View.INVISIBLE);
                }
            }
        }

        void deactivate() {
            if (!active && hidden.isEmpty()) return;
            active = false;
            ViewTreeObserver current = root.getViewTreeObserver();
            if (observer != null && observer.isAlive()) observer.removeOnPreDrawListener(this);
            if (current != observer && current.isAlive()) current.removeOnPreDrawListener(this);
            if (window != null) {
                WeakReference<Watcher> owner = ACTIVE.get(window);
                if (owner != null && owner.get() == this) ACTIVE.remove(window);
            }
            for (View bar : hidden) {
                if (bar.getVisibility() == View.INVISIBLE) bar.setVisibility(View.VISIBLE);
            }
            hidden.clear();
            DebugLog.log(root.getContext(), "Stage95 details bars released");
        }
    }

    private static boolean contains(View outer, View inner) {
        if (outer == null) return false;
        for (ViewParent parent = inner.getParent(); parent instanceof View;
                parent = ((View) parent).getParent()) {
            if (parent == outer) return true;
        }
        return false;
    }

    private static View byName(View root, String name) {
        int id = idOf(root.getContext(), name);
        return id == 0 ? null : root.findViewById(id);
    }

    private static int idOf(Context context, String name) {
        return context.getResources().getIdentifier(name, "id", context.getPackageName());
    }
}
