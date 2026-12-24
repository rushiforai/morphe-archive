package semicoloncolonel.mobilestream.extension.walmart;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;

/**
 * View helpers shared by the Walmart list patches: finding a view by its
 * resource name, and collapsing a view so that it stays collapsed while the
 * app rebinds it, then restoring it when a recycled row needs it again.
 *
 * Adapted from Mlkem's Walmart Canada patches (GPL-3.0), AdCleaner.Hidden and
 * ToolUi.dp:
 * https://github.com/Mlkem/Morphe/tree/f12eeb8/extensions/canada/src/main/java/app/canada/walmart
 * Changed for Walmart US: split out of the ad cleaner into a general helper,
 * and resource IDs are looked up through the view's own package.
 */
@SuppressWarnings("unused")
public final class WalmartViews {
    // A View tag key must look like an app resource ID (top byte 0x02 or higher).
    private static final int STATE = 0x7e4d5301;

    private WalmartViews() {
    }

    /** The resource ID named [name] in the app's package, or 0 when there is none. */
    public static int id(Context context, String name) {
        if (context == null || name == null) return 0;
        return context.getResources().getIdentifier(name, "id", context.getPackageName());
    }

    /** The descendant of [root] with the resource ID named [name], or null. */
    public static View byName(View root, String name) {
        if (root == null) return null;
        int id = id(root.getContext(), name);
        return id == 0 ? null : root.findViewById(id);
    }

    /**
     * The row view of a RecyclerView view holder. The app's androidx is minified,
     * so the itemView field is found as the holder's only field of type View.
     * Adapted from Mlkem's ShoppingMode.itemView.
     */
    public static View itemView(Object holder) throws IllegalAccessException {
        if (holder == null) return null;
        for (Class<?> c = holder.getClass(); c != null; c = c.getSuperclass()) {
            for (java.lang.reflect.Field field : c.getDeclaredFields()) {
                if (field.getType() != View.class) continue;
                field.setAccessible(true);
                Object value = field.get(holder);
                if (value instanceof View) return (View) value;
            }
        }
        return null;
    }

    /** [dp] density-independent pixels in pixels for [context]. */
    public static int dp(Context context, int dp) {
        return Math.round(context.getResources().getDisplayMetrics().density * dp);
    }

    /** Collapses [view] to zero size and keeps it collapsed until [restore] is called. */
    public static void collapse(View view) {
        if (view == null) return;
        Object saved = view.getTag(STATE);
        if (saved instanceof Collapsed) {
            ((Collapsed) saved).apply();
            return;
        }
        Collapsed state = new Collapsed(view);
        view.setTag(STATE, state);
        view.addOnAttachStateChangeListener(state);
        if (view.isAttachedToWindow()) state.watch();
        state.apply();
    }

    /** Undoes [collapse]. Does nothing for a view that was never collapsed. */
    public static void restore(View view) {
        if (view == null) return;
        Object saved = view.getTag(STATE);
        if (saved instanceof Collapsed) ((Collapsed) saved).restore();
    }

    /** Whether [view] is collapsed by [collapse]. */
    public static boolean isCollapsed(View view) {
        return view != null && view.getTag(STATE) instanceof Collapsed;
    }

    /**
     * Holds a view's original size and visibility. The app may set them again
     * while it rebinds the row, so the view is collapsed again before each draw.
     */
    private static final class Collapsed
            implements View.OnAttachStateChangeListener, ViewTreeObserver.OnPreDrawListener {
        private final View view;
        private final int visibility;
        private final int minHeight;
        private final int minWidth;
        private int height;
        private int width;
        private boolean capturedLayout;
        private ViewTreeObserver observer;

        Collapsed(View view) {
            this.view = view;
            visibility = view.getVisibility();
            minHeight = view.getMinimumHeight();
            minWidth = view.getMinimumWidth();
            ViewGroup.LayoutParams lp = view.getLayoutParams();
            capturedLayout = lp != null;
            height = lp == null ? ViewGroup.LayoutParams.WRAP_CONTENT : lp.height;
            width = lp == null ? ViewGroup.LayoutParams.MATCH_PARENT : lp.width;
        }

        /** Collapses the view, and says whether anything had to change. */
        boolean apply() {
            boolean changed = false;
            if (view.getVisibility() != View.GONE) {
                view.setVisibility(View.GONE);
                changed = true;
            }
            if (view.getMinimumHeight() != 0) {
                view.setMinimumHeight(0);
                changed = true;
            }
            if (view.getMinimumWidth() != 0) {
                view.setMinimumWidth(0);
                changed = true;
            }
            ViewGroup.LayoutParams lp = view.getLayoutParams();
            if (lp != null && !capturedLayout) {
                height = lp.height;
                width = lp.width;
                capturedLayout = true;
            }
            if (lp != null && (lp.height != 0 || lp.width != 0)) {
                lp.height = 0;
                lp.width = 0;
                view.setLayoutParams(lp);
                changed = true;
            }
            return changed;
        }

        void watch() {
            unwatch();
            observer = view.getViewTreeObserver();
            if (observer.isAlive()) observer.addOnPreDrawListener(this);
        }

        void unwatch() {
            if (observer != null && observer.isAlive()) observer.removeOnPreDrawListener(this);
            observer = null;
        }

        void restore() {
            unwatch();
            view.removeOnAttachStateChangeListener(this);
            ViewGroup.LayoutParams lp = view.getLayoutParams();
            if (lp != null) {
                lp.height = height;
                lp.width = width;
                view.setLayoutParams(lp);
            }
            view.setMinimumHeight(minHeight);
            view.setMinimumWidth(minWidth);
            view.setVisibility(visibility);
            view.setTag(STATE, null);
        }

        @Override
        public boolean onPreDraw() {
            // Skip this frame when the view had to be collapsed again.
            return !apply();
        }

        @Override
        public void onViewAttachedToWindow(View v) {
            watch();
            apply();
        }

        @Override
        public void onViewDetachedFromWindow(View v) {
            unwatch();
        }
    }
}
