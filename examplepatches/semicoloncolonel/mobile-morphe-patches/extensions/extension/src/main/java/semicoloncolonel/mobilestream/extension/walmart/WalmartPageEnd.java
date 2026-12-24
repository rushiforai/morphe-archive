package semicoloncolonel.mobilestream.extension.walmart;

import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;

import java.lang.reflect.Method;

/**
 * Keeps the end of a short Walmart page above the bottom bar.
 *
 * The bottom bar covers the end of a page and slides away only when the page
 * scrolls. A page that the patches make shorter, by removing a module, can end
 * up just short enough not to scroll while its last part is still under the
 * bar, where it cannot be reached. Such a page gets bottom padding the size of
 * the bar. A page that is long enough to scroll is left as it is. A page is
 * either a Tempo list or a scroll view, such as the Lists tab.
 */
@SuppressWarnings("unused")
public final class WalmartPageEnd {
    private static final String TAG = "MSP-Walmart";
    // A View tag key must look like an app resource ID (top byte 0x02 or higher).
    private static final int ORIGINAL_PADDING = 0x7e4d5303;
    private static final int WATCHED = 0x7e4d5304;

    private WalmartPageEnd() {
    }

    /**
     * Injection point: the start of MyItemsFragment.onViewCreated. Each patch
     * that removes Tempo modules adds this call, so a page is watched once.
     */
    public static void watch(View root) {
        if (root == null || root.getTag(WATCHED) != null) return;
        root.setTag(WATCHED, Boolean.TRUE);
        ViewTreeObserver.OnGlobalLayoutListener listener = () -> {
            try {
                fit(root);
            } catch (Throwable t) {
                Log.w(TAG, "could not fit the page end: " + t);
            }
        };
        root.getViewTreeObserver().addOnGlobalLayoutListener(listener);
    }

    private static void fit(View root) throws Exception {
        View bar = WalmartViews.byName(root.getRootView(), "living_design_bottom_navigation_view");
        int page = WalmartViews.id(root.getContext(), "content_container_main_module");
        if (bar == null || page == 0 || bar.getHeight() == 0) return;
        int[] at = new int[2];
        bar.getLocationOnScreen(at);
        fitAll(root, page, bar.getHeight(), at[1]);
    }

    private static void fitAll(View view, int page, int barHeight, int barTop) throws Exception {
        // Only a page whose bottom edge reaches the bar can be covered by it.
        if (view.isShown() && reachesBar(view, barTop)) {
            if (view.getId() == page) {
                // RecyclerView makes this public; the range is the height of its items.
                fitPage(view, (Integer) method(view, "computeVerticalScrollRange").invoke(view), barHeight);
            } else if (isScrollView(view) && ((ViewGroup) view).getChildCount() == 1) {
                fitPage(view, ((ViewGroup) view).getChildAt(0).getHeight(), barHeight);
                // A list inside the scroll view grows with it, so it is not padded too.
                return;
            }
        }
        if (!(view instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) fitAll(group.getChildAt(i), page, barHeight, barTop);
    }

    private static boolean reachesBar(View view, int barTop) {
        int[] at = new int[2];
        view.getLocationOnScreen(at);
        return at[1] + view.getHeight() > barTop;
    }

    private static boolean isScrollView(View view) {
        return view instanceof android.widget.ScrollView
                || view.getClass().getName().endsWith("NestedScrollView");
    }

    private static void fitPage(View list, int content, int barHeight) {
        Object saved = list.getTag(ORIGINAL_PADDING);
        int original = saved instanceof Integer ? (Integer) saved : list.getPaddingBottom();
        if (!(saved instanceof Integer)) list.setTag(ORIGINAL_PADDING, original);

        int room = list.getHeight() - list.getPaddingTop() - original;
        boolean padded = list.getPaddingBottom() == original + barHeight;
        boolean scrollsByItself = content > room;
        // A scroll view that fills its viewport shrinks its content to fit the
        // padding, so padding once added is taken off only when the content
        // scrolls by itself. Otherwise the two checks would undo each other.
        boolean needsPadding = padded ? !scrollsByItself : content > room - barHeight && !scrollsByItself;
        int wanted = needsPadding ? original + barHeight : original;
        if (list.getPaddingBottom() == wanted) return;
        if (list instanceof ViewGroup) ((ViewGroup) list).setClipToPadding(false);
        list.setPadding(list.getPaddingLeft(), list.getPaddingTop(), list.getPaddingRight(), wanted);
    }

    private static Method method(View view, String name) throws NoSuchMethodException {
        Method m = view.getClass().getMethod(name);
        m.setAccessible(true);
        return m;
    }
}
