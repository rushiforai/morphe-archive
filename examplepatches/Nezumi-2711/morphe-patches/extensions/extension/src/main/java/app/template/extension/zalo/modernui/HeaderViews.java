package app.template.extension.zalo.modernui;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
import android.widget.ScrollView;
import android.widget.TextView;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;

/** Static view-tree helpers of the modern header: scroller detection, tab labels, wordmark trimming and id lookup. */
final class HeaderViews {
    private HeaderViews() { }

    private static final String TAG = "ModernHeader";
    private static Method scrollOffsetGetter;
    private static boolean scrollOffsetFailed;

    private static final Map<Class<?>, Boolean> SCROLLER_CLASSES = new HashMap<>();
    private static final Map<Class<?>, Boolean> REFRESH_CLASSES = new HashMap<>();

    /** ListView/GridView, ScrollView, and (by class name) RecyclerView and NestedScrollView. */
    static boolean isScroller(View view) {
        if (view instanceof AbsListView || view instanceof ScrollView) return true;
        return extendsAny(view, SCROLLER_CLASSES,
            "androidx.recyclerview.widget.RecyclerView", "androidx.core.widget.NestedScrollView");
    }

    /** Pull-to-refresh: its spinner is moved below the header with the overlays. */
    static boolean isSwipeRefresh(View view) {
        return extendsAny(view, REFRESH_CLASSES, "androidx.swiperefreshlayout.widget.SwipeRefreshLayout");
    }

    /** Whether the view's class or a superclass has one of {@code names}; cached per class (main thread only). */
    private static boolean extendsAny(View view, Map<Class<?>, Boolean> cache, String... names) {
        Class<?> type = view.getClass();
        Boolean known = cache.get(type);
        if (known != null) return known;
        boolean found = false;
        for (Class<?> current = type; current != null && current != View.class && !found; current = current.getSuperclass()) {
            for (String name : names) found |= name.equals(current.getName());
        }
        cache.put(type, found);
        return found;
    }

    static void collectTabViews(View view, List<View> out, int depth) {
        if (depth > 8) return;
        if (view.getClass().getName().endsWith("$TabMainView")) {
            out.add(view);
            return;
        }
        if (!(view instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) view;
        for (int index = 0; index < group.getChildCount(); index++) collectTabViews(group.getChildAt(index), out, depth + 1);
    }

    static String firstText(View view, int skipId, int depth) {
        if (depth > 8 || (skipId != 0 && view.getId() == skipId)) return null;
        if (view instanceof TextView) {
            CharSequence text = ((TextView) view).getText();
            return text == null || text.length() == 0 ? null : text.toString();
        }
        if (!(view instanceof ViewGroup)) return null;
        ViewGroup group = (ViewGroup) view;
        for (int index = 0; index < group.getChildCount(); index++) {
            String text = firstText(group.getChildAt(index), skipId, depth + 1);
            if (text != null) return text;
        }
        return null;
    }

    /**
     * The drawable cropped to its opaque pixels: on Android 12+ logo_zalo is a 130dp square
     * (launch-screen variant) with the wordmark small in the middle.
     */
    static Drawable trimmed(Context context, Drawable source, int height) {
        int intrinsicWidth = source.getIntrinsicWidth();
        int intrinsicHeight = source.getIntrinsicHeight();
        if (intrinsicWidth <= 0 || intrinsicHeight <= 0) return source;
        // Render large enough that the cropped wordmark is still at least `height` tall.
        float scale = Math.max(1f, height * 4f / intrinsicHeight);
        int width = Math.round(intrinsicWidth * scale);
        int tall = Math.round(intrinsicHeight * scale);
        Bitmap bitmap = Bitmap.createBitmap(width, tall, Bitmap.Config.ARGB_8888);
        source.setBounds(0, 0, width, tall);
        source.draw(new Canvas(bitmap));
        int left = width, top = tall, right = -1, bottom = -1;
        int[] row = new int[width];
        for (int y = 0; y < tall; y++) {
            bitmap.getPixels(row, 0, width, 0, y, width, 1);
            for (int x = 0; x < width; x++) {
                if ((row[x] >>> 24) < 16) continue;
                if (x < left) left = x;
                if (x > right) right = x;
                if (y < top) top = y;
                bottom = y;
            }
        }
        if (right < left || bottom < top) return source;
        Bitmap cropped = Bitmap.createBitmap(bitmap, left, top, right - left + 1, bottom - top + 1);
        return new BitmapDrawable(context.getResources(), cropped);
    }

    /** View.computeVerticalScrollOffset (protected; RecyclerView's estimate near the top is exact). */
    static int scrollOffset(View view) {
        if (!scrollOffsetFailed) {
            try {
                if (scrollOffsetGetter == null) {
                    Method method = View.class.getDeclaredMethod("computeVerticalScrollOffset");
                    method.setAccessible(true);
                    scrollOffsetGetter = method;
                }
                return (Integer) scrollOffsetGetter.invoke(view);
            } catch (ReflectiveOperationException | RuntimeException failure) {
                scrollOffsetFailed = true;
                NezumiLog.swallowedOnce(Patch.MODERN_UI, TAG, "scroll offset unavailable, folding at any scroll", failure);
            }
        }
        return view.canScrollVertically(-1) ? Integer.MAX_VALUE : 0;
    }

    static void setVisibility(View view, int visibility) {
        if (view.getVisibility() != visibility) view.setVisibility(visibility);
    }

    static View directChild(ViewGroup parent, int childId) {
        if (childId == 0) return null;
        for (int index = 0; index < parent.getChildCount(); index++) {
            View child = parent.getChildAt(index);
            if (child.getId() == childId) return child;
        }
        return null;
    }

    static int id(View view, String name) {
        Context context = view.getContext();
        return context.getResources().getIdentifier(name, "id", context.getPackageName());
    }
}
