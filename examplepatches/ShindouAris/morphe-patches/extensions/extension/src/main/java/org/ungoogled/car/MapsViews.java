package org.ungoogled.car;

import android.content.res.Resources;
import android.graphics.Rect;
import android.os.Binder;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import java.lang.ref.Reference;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Looks into Maps' car UI, which runs in this process. Maps' classes are obfuscated, so their fields are found by
 * type, not by name.
 */
final class MapsViews {
    private MapsViews() {
    }

    /** The first non-null field of [owner] (or its superclasses below Binder) of the given type. */
    static <T> T field(Object owner, Class<T> type) {
        for (Class<?> c = owner.getClass(); c != null && c != Binder.class && c != Object.class; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                if (!type.isAssignableFrom(f.getType())) continue;
                try {
                    f.setAccessible(true);
                    Object value = f.get(owner);
                    if (value != null) return type.cast(value);
                } catch (ReflectiveOperationException | RuntimeException ignored) {
                }
            }
        }
        return null;
    }

    /**
     * The root view of the car UI's window. The projection binder holds (weakly) the car activity's host, which
     * holds the activity's content view.
     */
    static View root(Object projection) {
        Reference<?> reference = field(projection, Reference.class);
        Object host = reference == null ? null : reference.get();
        if (host == null) return null;
        for (Class<?> c = host.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                if (!View.class.isAssignableFrom(f.getType())) continue;
                try {
                    f.setAccessible(true);
                    View view = (View) f.get(host);
                    if (view != null && view.isAttachedToWindow()) return view.getRootView();
                } catch (ReflectiveOperationException | RuntimeException ignored) {
                }
            }
        }
        return null;
    }

    static View visibleControl(View root, String name) {
        int id = controlId(root, name);
        return id == 0 ? null : visibleControl(root, id, new Rect());
    }

    static View findControl(View root, String name) {
        int id = controlId(root, name);
        return id == 0 ? null : root.findViewById(id);
    }

    /** The projected status bar uses Gearhead's resources, whose IDs can overlap Maps' own IDs. */
    static View carMicrophone(View view) {
        if (!(view instanceof ViewGroup)) return null;
        ViewGroup group = (ViewGroup) view;
        if ("com.google.android.gearhead.appdecor.StatusBarView".equals(group.getClass().getName())) {
            for (int i = 0; i < group.getChildCount(); i++) {
                View child = group.getChildAt(i);
                if (child.getId() == View.NO_ID) continue;
                try {
                    if ("car_mic_button".equals(child.getResources().getResourceEntryName(child.getId()))) return child;
                } catch (Resources.NotFoundException ignored) {
                    // The bar can also contain dynamically assigned IDs.
                }
            }
            return null;
        }
        for (int i = group.getChildCount() - 1; i >= 0; i--) {
            View mic = carMicrophone(group.getChildAt(i));
            if (mic != null) return mic;
        }
        return null;
    }

    private static int controlId(View root, String name) {
        return root == null ? 0 : root.getResources().getIdentifier(name, "id", root.getContext().getPackageName());
    }

    private static View visibleControl(View view, int id, Rect bounds) {
        if (!view.isShown() || !view.getGlobalVisibleRect(bounds)) return null;
        if (view.getId() == id && view.isEnabled()) return view;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                View match = visibleControl(group.getChildAt(i), id, bounds);
                if (match != null) return match;
            }
        }
        return null;
    }

    /** The search button is the first clickable child of Maps' compact search bar. */
    static View compactSearchButton(View root) {
        View bar = visibleControl(root, "limited_maps_top_bar");
        return bar == null ? null : firstClickableControl(bar, new Rect());
    }

    private static View firstClickableControl(View view, Rect bounds) {
        if (!view.isShown() || !view.getGlobalVisibleRect(bounds)) return null;
        if (view.isEnabled() && view.hasOnClickListeners()) return view;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                View match = firstClickableControl(group.getChildAt(i), bounds);
                if (match != null) return match;
            }
        }
        return null;
    }

    /** Rows from the native autocomplete panel behind the Android Auto keyboard. */
    static List<SearchResult> searchResults(View root, int limit) {
        if (root == null || limit <= 0) return Collections.emptyList();
        int id = root.getResources().getIdentifier("destination_input_keyboard_search_results_view",
                "id", root.getContext().getPackageName());
        if (id == 0) return Collections.emptyList();
        View panel = root.findViewById(id);
        if (panel == null || !panel.isShown()) return Collections.emptyList();
        List<SearchResult> results = new ArrayList<>();
        if (panel instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) panel;
            for (int i = 0; i < group.getChildCount() && results.size() < limit; i++) {
                collectSearchResults(group.getChildAt(i), limit, results);
            }
        }
        return results;
    }

    private static void collectSearchResults(View view, int limit, List<SearchResult> results) {
        if (!view.isShown() || results.size() >= limit) return;
        if (view.isEnabled() && view.hasOnClickListeners()) {
            List<String> labels = new ArrayList<>(3);
            searchLabels(view, labels);
            if (!labels.isEmpty()) {
                results.add(new SearchResult(view, labels));
                return;
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount() && results.size() < limit; i++) {
                collectSearchResults(group.getChildAt(i), limit, results);
            }
        }
    }

    private static void searchLabels(View view, List<String> labels) {
        if (!view.isShown() || labels.size() >= 3) return;
        if (view instanceof TextView) {
            String text = ((TextView) view).getText().toString().trim();
            if (!text.isEmpty() && !labels.contains(text)) labels.add(text);
        } else if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount() && labels.size() < 3; i++) {
                searchLabels(group.getChildAt(i), labels);
            }
        }
    }

    static final class SearchResult {
        final View view;
        final List<String> labels;

        SearchResult(View view, List<String> labels) {
            this.view = view;
            this.labels = labels;
        }
    }

    /** The cards on screen. */
    static List<Rect> cards(View root) {
        return cards(root, null);
    }

    static List<Rect> cards(View root, View excluded) {
        if (root == null || root.getWidth() == 0 || root.getHeight() == 0) return Collections.emptyList();
        long rootArea = (long) root.getWidth() * root.getHeight();
        List<Rect> cards = new ArrayList<>();
        cards(root, excluded, rootArea / 200, rootArea * 98 / 100, cards);
        return cards;
    }

    private static void cards(View view, View excluded, long minArea, long maxArea, List<Rect> out) {
        if (view == excluded || !view.isShown() || view instanceof android.view.SurfaceView
                || view instanceof android.view.TextureView) {
            return;
        }
        Rect visible = new Rect();
        if (!view.getGlobalVisibleRect(visible)) return;
        long area = (long) visible.width() * visible.height();
        if (area >= minArea && area <= maxArea && painted(view)) {
            out.add(visible);
            return;   // what is inside a card goes with it
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) cards(group.getChildAt(i), excluded, minArea, maxArea, out);
        }
    }

    /** Whether [view] paints a background of its own (not a transparent colour). */
    private static boolean painted(View view) {
        android.graphics.drawable.Drawable background = view.getBackground();
        if (background == null || !background.isVisible()) return false;
        if (background instanceof android.graphics.drawable.ColorDrawable) {
            return ((android.graphics.drawable.ColorDrawable) background).getAlpha() > 0x40;
        }
        return background.getAlpha() > 0x40;
    }

    /**
     * The largest list on screen that can scroll up or down, in window coordinates; null if there is none. Views
     * that cover most of the window (the map's containers, which say they scroll) are not lists.
     */
    static Rect verticalList(View root) {
        if (root == null || root.getWidth() == 0 || root.getHeight() == 0) return null;
        Rect[] best = {null};
        find(root, (long) root.getWidth() * root.getHeight() * 7 / 10, best);
        return best[0];
    }

    private static void find(View view, long maxArea, Rect[] best) {
        if (!view.isShown()) return;
        Rect rect = new Rect();
        if (!view.getGlobalVisibleRect(rect)) return;
        long area = (long) rect.width() * rect.height();
        if (area <= maxArea && rect.width() > 50 && rect.height() > 100
                && (view.canScrollVertically(1) || view.canScrollVertically(-1))) {
            if (best[0] == null || area > (long) best[0].width() * best[0].height()) best[0] = rect;
            return;   // a list inside a list scrolls with it
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) find(group.getChildAt(i), maxArea, best);
        }
    }
}
