package app.template.extension;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.animation.Interpolator;
import android.widget.ImageView;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.util.ArrayList;

/**
 * Details page, tablet landscape only:
 * - the page's own top bar (the toolbar that turns into a solid rectangle while scrolling) is hidden;
 * - every other bar of the window (Toolbar or AppBarLayout: title and back arrow of the section the page was opened from)
 *   is made invisible while the page shows and comes back when the last details page is left. Invisible, not gone, so the
 *   layout stays exactly as it is;
 * - the old top area is held out of the way (see DetailsFrame), and its scroll curve is removed in case it is still used.
 */
final class DetailsBars {

    private static int pages;
    private static final ArrayList<WeakReference<View>> HIDDEN = new ArrayList<WeakReference<View>>();
    private static boolean loggedLinear;
    private static boolean loggedBars;

    private DetailsBars() {
    }

    /** Called every time the details page is bound; safe to call again and again. */
    static void apply(View root) {
        try {
            Context context = root.getContext();
            View own = byName(root, "video_info_toolbar");
            if (own != null && own.getVisibility() != View.GONE) own.setVisibility(View.GONE);
            View collapsing = byName(root, "video_info_collapsing_toolbar");
            if (collapsing != null) makeLinear(context, collapsing);

            int key = idOf(context, "video_info_appbar");
            if (key == 0) return;
            Object known = root.getTag(key);
            if (known instanceof Watcher) {
                ((Watcher) known).sweep();
                return;
            }
            if (known != null) return;
            Watcher watcher = new Watcher(root, own, byName(root, "video_info_appbar"),
                    byName(root, "root_scroll_view"));
            root.setTag(key, watcher);
            watcher.start();
        } catch (Throwable t) {
            DebugLog.log(root.getContext(), "DetailsBars apply: " + t);
        }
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

    private static final class Watcher implements View.OnAttachStateChangeListener, ViewTreeObserver.OnPreDrawListener {
        private final View root;
        private final View own;
        private final View area;
        private final View scroll;
        private boolean active;
        private boolean reported;
        private int frames;
        private ViewTreeObserver observer;

        Watcher(View root, View own, View area, View scroll) {
            this.root = root;
            this.own = own;
            this.area = area;
            this.scroll = scroll;
        }

        void start() {
            root.addOnAttachStateChangeListener(this);
            if (root.isAttachedToWindow()) onViewAttachedToWindow(root);
        }

        @Override
        public void onViewAttachedToWindow(View v) {
            if (active) return;
            active = true;
            try {
                pages++;
                sweep();
                observer = root.getViewTreeObserver();
                observer.addOnPreDrawListener(this);
            } catch (Throwable t) {
                DebugLog.log(root.getContext(), "DetailsBars attach: " + t);
            }
        }

        @Override
        public void onViewDetachedFromWindow(View v) {
            if (!active) return;
            active = false;
            try {
                if (observer != null && observer.isAlive()) observer.removeOnPreDrawListener(this);
                observer = null;
                pages--;
                if (pages <= 0) {
                    pages = 0;
                    restoreAll();
                }
            } catch (Throwable t) {
                DebugLog.log(root.getContext(), "DetailsBars detach: " + t);
            }
        }

        /** Looks for bars outside this page that are showing and makes them invisible. */
        void sweep() {
            try {
                ArrayList<View> found = new ArrayList<View>();
                collect(root.getRootView(), root, found);
                StringBuilder names = new StringBuilder();
                for (View bar : found) {
                    if (bar.getVisibility() != View.VISIBLE) continue;
                    bar.setVisibility(View.INVISIBLE);
                    HIDDEN.add(new WeakReference<View>(bar));
                    if (names.length() > 0) names.append(", ");
                    names.append(nameOf(bar));
                }
                sweepNamed(names);
                sweepTop(names);
                if (names.length() > 0 && !reported) {
                    reported = true;
                    DebugLog.log(root.getContext(), "DetailsBars: bars hidden while this page shows: " + names);
                }
            } catch (Throwable t) {
                DebugLog.log(root.getContext(), "DetailsBars sweep: " + t);
            }
        }

        /**
         * Whatever still draws a title or an icon over the top of the page (found by position, not by class):
         * the text and image views outside the page that sit in the top 100dp of it. They are made invisible too.
         */
        private void sweepTop(StringBuilder names) {
            float density = root.getResources().getDisplayMetrics().density;
            int[] at = new int[2];
            root.getLocationOnScreen(at);
            int pageTop = at[1];
            int bandBottom = pageTop + Math.round(100f * density);
            int maxHeight = Math.round(72f * density);
            ArrayList<View> leaves = new ArrayList<View>();
            collectLeaves(root.getRootView(), root, leaves);
            int[] pos = new int[2];
            for (View leaf : leaves) {
                if (!leaf.isShown() || leaf.getWidth() <= 0 || leaf.getHeight() <= 0) continue;
                if (leaf.getHeight() > maxHeight || inList(leaf)) continue;
                leaf.getLocationOnScreen(pos);
                if (pos[1] + leaf.getHeight() <= pageTop || pos[1] >= bandBottom) continue;
                leaf.setVisibility(View.INVISIBLE);
                HIDDEN.add(new WeakReference<View>(leaf));
                if (names.length() > 0) names.append(", ");
                names.append(leafName(leaf));
            }
        }

        /**
         * The section bar by its name: AppBarLayout main_app_bar (it holds main_nav_toolbar, which draws the title and the back
         * arrow). The debug dump of stage 27 showed exactly these two views over the details page.
         */
        private void sweepNamed(StringBuilder names) {
            int id = idOf(root.getContext(), "main_app_bar");
            if (id == 0) return;
            ArrayList<View> bars = new ArrayList<View>();
            collectById(root.getRootView(), id, bars);
            for (View bar : bars) {
                if (bar.getVisibility() != View.VISIBLE || contains(bar, root)) continue;
                bar.setVisibility(View.INVISIBLE);
                HIDDEN.add(new WeakReference<View>(bar));
                if (names.length() > 0) names.append(", ");
                names.append(nameOf(bar));
            }
        }

        /** One report per page: every text or image that draws in the top 180dp of the screen, with its parents. */
        private void dumpTop() {
            try {
                float density = root.getResources().getDisplayMetrics().density;
                int band = Math.round(180f * density);
                int maxHeight = Math.round(80f * density);
                ArrayList<View> all = new ArrayList<View>();
                collectAll(root.getRootView(), all);
                int[] pos = new int[2];
                int shown = 0;
                for (View leaf : all) {
                    if (!leaf.isShown() || leaf.getWidth() <= 0 || leaf.getHeight() <= 0) continue;
                    if (leaf.getHeight() > maxHeight || inList(leaf)) continue;
                    leaf.getLocationOnScreen(pos);
                    if (pos[1] >= band || pos[1] + leaf.getHeight() <= 0) continue;
                    StringBuilder path = new StringBuilder();
                    ViewParent parent = leaf.getParent();
                    for (int depth = 0; depth < 7 && parent instanceof View; depth++) {
                        if (path.length() > 0) path.append(" < ");
                        path.append(nameOf((View) parent));
                        parent = parent.getParent();
                    }
                    DebugLog.log(root.getContext(), "TOP " + leafName(leaf) + " y=" + Math.round(pos[1] / density)
                            + " h=" + Math.round(leaf.getHeight() / density) + " alpha=" + leaf.getAlpha()
                            + " in " + path);
                    if (++shown >= 14) break;
                }
                DebugLog.log(root.getContext(), "TOP: " + shown + " views draw in the top 180dp");
            } catch (Throwable t) {
                DebugLog.log(root.getContext(), "DetailsBars dump: " + t);
            }
        }

        /** The app may show a bar again (animations, destination changes): keep them hidden while the page shows. */
        @Override
        public boolean onPreDraw() {
            try {
                if (own != null && own.getVisibility() != View.GONE) own.setVisibility(View.GONE);
                if (area != null && DetailsFrame.isFlat(scroll) && area.getVisibility() != View.GONE) {
                    area.setVisibility(View.GONE);
                }
                for (int i = 0; i < HIDDEN.size(); i++) {
                    View bar = HIDDEN.get(i).get();
                    if (bar != null && bar.getVisibility() == View.VISIBLE) bar.setVisibility(View.INVISIBLE);
                }
                if (++frames % 15 == 0) sweep();
                if (frames == 25) dumpTop();
            } catch (Throwable ignored) {
            }
            return true;
        }
    }

    private static void restoreAll() {
        for (int i = 0; i < HIDDEN.size(); i++) {
            View bar = HIDDEN.get(i).get();
            if (bar != null && bar.getVisibility() == View.INVISIBLE) bar.setVisibility(View.VISIBLE);
        }
        HIDDEN.clear();
    }

    /** Outermost bars of the window that are not this page and do not contain it. */
    private static void collect(View view, View page, ArrayList<View> out) {
        if (view == null || view == page) return;
        if (isBar(view)) {
            if (!contains(view, page)) out.add(view);
            return;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) collect(group.getChildAt(i), page, out);
        }
    }

    /** Text and image views that are showing and are not part of the page. */
    private static void collectLeaves(View view, View page, ArrayList<View> out) {
        if (view == null || view == page || view.getVisibility() != View.VISIBLE) return;
        if (view instanceof TextView || view instanceof ImageView) {
            out.add(view);
            return;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) collectLeaves(group.getChildAt(i), page, out);
        }
    }

    /** Every view with this id, in the whole window (each section screen has its own main_app_bar). */
    private static void collectById(View view, int id, ArrayList<View> out) {
        if (view == null) return;
        if (view.getId() == id) out.add(view);
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) collectById(group.getChildAt(i), id, out);
        }
    }

    /** Every showing text or image view of the window, inside the page too. */
    private static void collectAll(View view, ArrayList<View> out) {
        if (view == null || view.getVisibility() != View.VISIBLE) return;
        if (view instanceof TextView || view instanceof ImageView) {
            out.add(view);
            return;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) collectAll(group.getChildAt(i), out);
        }
    }

    /** List rows are recycled by the app: they are never touched. */
    private static boolean inList(View view) {
        ViewParent parent = view.getParent();
        while (parent instanceof View) {
            String name = parent.getClass().getName();
            if (name.endsWith("RecyclerView") || name.endsWith("ListView") || name.endsWith("ViewPager")
                    || name.endsWith("ViewPager2")) {
                return true;
            }
            parent = parent.getParent();
        }
        return false;
    }

    private static String leafName(View view) {
        String name = nameOf(view);
        if (view instanceof TextView) {
            CharSequence text = ((TextView) view).getText();
            if (text != null && text.length() > 0) {
                String shown = text.length() > 24 ? text.subSequence(0, 24).toString() : text.toString();
                name += "(" + shown + ")";
            }
        }
        return name;
    }

    private static boolean isBar(View view) {
        for (Class<?> c = view.getClass(); c != null && c != View.class && c != Object.class; c = c.getSuperclass()) {
            String name = c.getName();
            if (name.endsWith("Toolbar") || name.endsWith("AppBarLayout")) return true;
        }
        return false;
    }

    private static boolean contains(View outer, View inner) {
        ViewParent parent = inner.getParent();
        while (parent instanceof View) {
            if (parent == outer) return true;
            parent = parent.getParent();
        }
        return false;
    }

    private static String nameOf(View view) {
        String name = view.getClass().getSimpleName();
        try {
            if (view.getId() != View.NO_ID) name += "#" + view.getResources().getResourceEntryName(view.getId());
        } catch (Throwable ignored) {
        }
        return name;
    }

    private static View byName(View root, String name) {
        int id = idOf(root.getContext(), name);
        return id == 0 ? null : root.findViewById(id);
    }

    private static int idOf(Context context, String name) {
        return context.getResources().getIdentifier(name, "id", context.getPackageName());
    }
}
