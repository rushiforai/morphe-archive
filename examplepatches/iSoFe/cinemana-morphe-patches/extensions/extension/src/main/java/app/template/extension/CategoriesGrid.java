package app.template.extension;

import android.content.res.Configuration;
import android.view.View;
import android.view.ViewGroup;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.WeakHashMap;

/** Layout-only change to the native CategoriesFragment recycler (Cinemana 5.3.3). */
public final class CategoriesGrid {
    private static final String GRID = "androidx.recyclerview.widget.GridLayoutManager";
    private static final String IMAGE = "com.facebook.drawee.view.SimpleDraweeView";
    private static final WeakHashMap<ViewGroup, State> STATES = new WeakHashMap<>();
    private CategoriesGrid() {}

    /** Called at the single native category binding's fo3.c(recycler, spanCount) call. */
    public static Integer configure(View view, Integer original) {
        if (!(view instanceof ViewGroup)) return original;
        try {
            ViewGroup list = (ViewGroup) view;
            Configuration config = list.getResources().getConfiguration();
            State state = STATES.get(list);
            if (state == null && config.smallestScreenWidthDp < 600) return original;
            if (state == null) {
                // Verify the existing native manager before installing any layout hooks.
                Object manager = manager(list);
                if (!isGrid(manager)) return original;
                state = new State();
                STATES.put(list, state);
                install(list, state);
            }
            state.nativeSpans = original == null ? 2 : original;
            final State saved = state;
            // Span count itself is handled by the original binding adapter immediately.
            // Recheck geometry after native layout and on any later inset/window changes.
            schedule(list, saved);
            return landscape(list) ? Integer.valueOf(4) : original;
        } catch (Throwable ignored) { return original; }
    }

    // Stage 59: separate, span-only change for the native category works list.
    // No card sizing, touch hooks, adapter replacement, padding or pagination changes.
    private static final WeakHashMap<View, WorksSpan> WORKS = new WeakHashMap<>();
    private static final class WorksSpan {
        int original;
        boolean wasLandscape;
        WorksSpan(int original, boolean wasLandscape) {
            this.original = original;
            this.wasLandscape = wasLandscape;
        }
    }

    /** ux.onViewCreated: resolve the category movies/TV recycler from its native binding. */
    public static void markWorks(Object fragment) {
        try {
            if (fragment == null || !fragment.getClass().getName().equals("com.shabakaty.downloader.ux")) return;
            try{Object page=fragment.getClass().getMethod("getView").invoke(fragment);
                if(page instanceof View)NativeAccent89.tabs((View)page);
            }catch(Throwable ignored){}
            Object binding = readField(fragment,"t");
            Object list = readField(readField(binding,"M"),"N");
            if (list instanceof ViewGroup) markWorksList((ViewGroup)list);
        } catch (Throwable ignored) {}
    }

    private static Object readField(Object object, String name) throws Exception {
        for (Class<?> c = object.getClass(); c != null; c = c.getSuperclass()) {
            try {
                Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f.get(object);
            } catch (NoSuchFieldException ignored) {}
        }
        throw new NoSuchFieldException(name);
    }

    static void markWorksList(ViewGroup list) {
        try {
            if (list.getResources().getConfiguration().smallestScreenWidthDp < 600 || WORKS.containsKey(list)) return;
            Object manager = manager(list);
            if (!isGrid(manager)) return;
            int original = ((Number)readField(manager,"X")).intValue();
            WorksSpan state = new WorksSpan(original,landscape(list));
            WORKS.put(list,state);
            if (state.wasLandscape) applyWorksSpan(list,Appearance85.get(Preferences84.Option.GRID));
            // Handles an in-place orientation change; no action on ordinary scrolling or layout.
            list.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob) -> {
                boolean now = landscape(v);
                if (now == state.wasLandscape) return;
                state.wasLandscape = now;
                applyWorksSpan((ViewGroup)v, now ? Appearance85.get(Preferences84.Option.GRID) : state.original);
            });
        } catch (Throwable ignored) {}
    }

    /** Only the marked recycler receives 5 instead of the native binding span. */
    public static Integer worksSpan(View view, Integer original) {
        try {
            WorksSpan state = WORKS.get(view);
            if (state != null) {
                // Native fo3.c uses 1 if the boxed span argument is null.
                state.original = original == null ? 1 : original;
                if (landscape(view)) return Integer.valueOf(Appearance85.get(Preferences84.Option.GRID));
            }
        } catch (Throwable ignored) {}
        return original;
    }

    private static void applyWorksSpan(ViewGroup list, int count) {
        try {
            Object manager = manager(list);
            if (isGrid(manager) && ((Number)readField(manager,"X")).intValue() != count)
                manager.getClass().getMethod("P1",int.class).invoke(manager,count);
        } catch (Throwable ignored) {}
    }

    private static boolean landscape(View view) {
        Configuration c = view.getResources().getConfiguration();
        return c.smallestScreenWidthDp >= 600 && c.orientation == Configuration.ORIENTATION_LANDSCAPE;
    }
    private static final class State {
        int nativeSpans = 2;
        boolean scheduled;
        final WeakHashMap<View, Original> cards = new WeakHashMap<>();
    }
    private static final class Original {
        final int cardHeight, imageHeight;
        final float aspect;
        Original(int height, int imageHeight, float aspect) {
            this.cardHeight = height;
            this.imageHeight = imageHeight;
            this.aspect = aspect;
        }
    }

    private static void install(ViewGroup list, State state) {
        // Native CategoriesFragment owns this recycler exclusively; its binding only
        // sets the category adapter/span count and does not use a hierarchy listener.
        // Keep the original adapter, manager, item click listeners, scrolling, etc.
        list.setOnHierarchyChangeListener(new ViewGroup.OnHierarchyChangeListener() {
            @Override public void onChildViewAdded(View parent, View child) {
                try { size((ViewGroup) parent, child, state); }
                catch (Throwable ignored) {}
            }
            @Override public void onChildViewRemoved(View parent, View child) {}
        });
        list.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
            if (r-l != or-ol || b-t != ob-ot) schedule((ViewGroup) v, state);
        });
    }

    private static void schedule(ViewGroup list, State state) {
        if (state.scheduled) return;
        state.scheduled = true;
        if (!list.post(() -> {
            state.scheduled = false;
            try {
                if (!list.isAttachedToWindow()) return;
                Object manager = manager(list);
                if (!isGrid(manager)) return;
                int wanted = landscape(list) ? 4 : state.nativeSpans;
                // P1 is native setSpanCount in the pinned APK; X is its stored count.
                Field spans = manager.getClass().getDeclaredField("X");
                spans.setAccessible(true);
                if (spans.getInt(manager) != wanted) {
                    manager.getClass().getMethod("P1", int.class).invoke(manager, wanted);
                }
                for (int i = 0; i < list.getChildCount(); i++) size(list, list.getChildAt(i), state);
            } catch (Throwable ignored) {}
        })) state.scheduled = false;
    }

    private static Object manager(ViewGroup list) throws Exception {
        return list.getClass().getMethod("getLayoutManager").invoke(list);
    }
    private static boolean isGrid(Object manager) {
        return manager != null && GRID.equals(manager.getClass().getName());
    }

    /** Integer rounding never cuts the second row: the spare pixel (if any) stays at the bottom. */
    static int cardHeight(int viewportHeight, int paddingTop, int paddingBottom, int marginTop, int marginBottom) {
        int usable = viewportHeight - paddingTop - paddingBottom;
        return Math.max(0, usable / 2 - marginTop - marginBottom);
    }

    private static void size(ViewGroup list, View card, State state) throws Exception {
        ViewGroup.LayoutParams cp = card.getLayoutParams();
        if (cp == null) return;
        Original original = state.cards.get(card);
        boolean enabled = landscape(list);
        if (!enabled && original == null) return;
        View picture = picture(card);
        if (picture == null || picture.getLayoutParams() == null) return;
        ViewGroup.LayoutParams ip = picture.getLayoutParams();
        Method getAspect = picture.getClass().getMethod("getAspectRatio");
        Method setAspect = picture.getClass().getMethod("setAspectRatio", float.class);
        float currentAspect = ((Number) getAspect.invoke(picture)).floatValue();
        if (!enabled) {
            // Also restore cached/recycled cards if Android keeps the same recycler on rotation.
            if (cp.height != original.cardHeight) {
                cp.height = original.cardHeight; card.setLayoutParams(cp);
            }
            if (ip.height != original.imageHeight) {
                ip.height = original.imageHeight; picture.setLayoutParams(ip);
            }
            if (currentAspect != original.aspect) setAspect.invoke(picture, original.aspect);
            state.cards.remove(card);
            return;
        }
        int mt = 0, mb = 0;
        if (cp instanceof ViewGroup.MarginLayoutParams) {
            mt = ((ViewGroup.MarginLayoutParams) cp).topMargin;
            mb = ((ViewGroup.MarginLayoutParams) cp).bottomMargin;
        }
        int height = cardHeight(list.getHeight(), list.getPaddingTop(), list.getPaddingBottom(), mt, mb);
        if (height <= 0) return;
        if (original == null) state.cards.put(card, new Original(cp.height, ip.height, currentAspect));
        // The original image is constrained to all four edges of its native card.
        // Disable its 1.6:1 measurement constraint, make it match those constraints,
        // and leave Fresco's existing image scale, overlay, corners and text untouched.
        if (currentAspect != 0f) setAspect.invoke(picture, 0f);
        if (ip.height != 0) { ip.height = 0; picture.setLayoutParams(ip); }
        if (cp.height != height) { cp.height = height; card.setLayoutParams(cp); }
    }
    private static View picture(View view) {
        if (IMAGE.equals(view.getClass().getName())) return view;
        if (view instanceof ViewGroup) {
            ViewGroup children = (ViewGroup) view;
            for (int i = 0; i < children.getChildCount(); i++) {
                View match = picture(children.getChildAt(i));
                if (match != null) return match;
            }
        }
        return null;
    }
}
