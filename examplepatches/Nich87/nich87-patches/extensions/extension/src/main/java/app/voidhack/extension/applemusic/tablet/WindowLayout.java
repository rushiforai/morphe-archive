package app.voidhack.extension.applemusic.tablet;

import android.app.Activity;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Insets;
import android.graphics.Rect;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.view.WindowMetrics;

import java.util.ArrayList;
import java.util.List;

/** Keeps the activity's resource variants in sync with its own window, including freeform. */
public final class WindowLayout {
    private static boolean tabletLayout;
    private static float widthDp;
    // The patch binds these three methods to the same Compose runtime as AlbumPageFragment.
    private static final Object albumState = createAlbumState(null);
    private static Object createAlbumState(Object initial) { return initial; }
    private static Object readAlbumState(Object state) { return state; }
    private static void writeAlbumState(Object state, Object value) {}

    private static SplitControlsPolicy.HeaderFit album() {
        return (SplitControlsPolicy.HeaderFit) readAlbumState(albumState);
    }

    private WindowLayout() {}

    private static boolean updateWindow(Context context, int miniTop) {
        WindowMetrics metrics = context.getSystemService(WindowManager.class).getCurrentWindowMetrics();
        Rect bounds = metrics.getBounds();
        float density = context.getResources().getDisplayMetrics().density;
        tabletLayout = SplitControlsPolicy.useTabletLayout(bounds.width(), bounds.height());
        Insets safe = metrics.getWindowInsets().getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
        widthDp = (bounds.width() - safe.left - safe.right) / density;
        // AlbumPageFragment is Compose-only. Its list begins after the 64dp toolbar.
        int available = SplitControlsPolicy.headerViewportHeight(safe.top + Math.round(64 * density),
                bounds.height() - safe.bottom, 0, miniTop);
        writeAlbumState(albumState, tabletLayout
                ? new SplitControlsPolicy.HeaderFit(true, widthDp, available / density) : null);
        return tabletLayout;
    }

    static boolean wide(Context context) {
        Rect bounds = context.getSystemService(WindowManager.class).getCurrentWindowMetrics().getBounds();
        return SplitControlsPolicy.useTabletLayout(bounds.width(), bounds.height());
    }

    public static Context forWindow(Context base) {
        // Android derives orientation from rounded dp sizes. A one-pixel difference can
        // disappear there. Override just this activity's orientation in that case.
        boolean useTabletLayout = updateWindow(base, Integer.MAX_VALUE);
        int orientation = useTabletLayout
                ? Configuration.ORIENTATION_LANDSCAPE : Configuration.ORIENTATION_PORTRAIT;
        Configuration current = base.getResources().getConfiguration();
        if (orientation == current.orientation) return base;
        Configuration override = new Configuration();
        override.setTo(current);
        override.orientation = orientation;
        return base.createConfigurationContext(override);
    }

    // Keep the coordinate stream intact for other surfaces such as Library's New Playlist.
    // The option row tests its unscaled Compose bounds before the View fit can run.
    public static Object filterTopNavOverlap(Object overlap) {
        return tabletLayout ? Boolean.FALSE : overlap;
    }

    public static boolean filterTopNavOverlapState(boolean overlap) {
        return !tabletLayout && overlap;
    }

    public static float topNavPadding(float padding) {
        return tabletLayout ? SplitControlsPolicy.topNavPadding(widthDp, padding) : padding;
    }

    private static SplitControlsPolicy.HeaderFit compactAlbum() {
        SplitControlsPolicy.HeaderFit fit = album();
        return fit != null && fit.compact ? fit : null;
    }

    public static float albumArtwork(float dp) {
        var fit = compactAlbum();
        return fit == null ? dp : fit.artwork;
    }

    public static float albumEdge(float dp) {
        var fit = compactAlbum();
        return fit == null ? dp : fit.edge;
    }

    public static float albumTop(float dp) {
        var fit = compactAlbum();
        return fit == null ? dp : fit.top;
    }

    public static float albumBottom(float dp) {
        var fit = compactAlbum();
        return fit == null ? dp : fit.bottom;
    }

    public static float albumMetadataHeight(float dp) {
        var fit = compactAlbum();
        return fit == null ? dp : Math.min(dp, fit.metadata);
    }

    public static float albumHeightLimit(boolean metadata) {
        var fit = compactAlbum();
        if (fit == null || !fit.hideDescription) return 0;
        return metadata ? fit.metadata : fit.metadata + fit.actionSpacing + fit.button;
    }

    public static float albumButtonSize(float dp) {
        var fit = compactAlbum();
        return fit == null ? dp : fit.button;
    }

    public static float albumButtonGap(float dp) {
        var fit = compactAlbum();
        return fit == null ? dp : Math.min(dp, 2 * fit.gap);
    }

    public static float albumActionSpacing(float dp) {
        var fit = compactAlbum();
        return fit == null ? dp : fit.actionSpacing;
    }

    public static float albumPlayWidth(float dp) {
        var fit = compactAlbum();
        if (fit == null) return dp;
        // Leave one dp for rounding each button and spacer to individual pixels.
        float available = fit.column - 2 * fit.button - 2 * Math.min(12, 2 * fit.gap) - 1;
        return Math.min(dp, Math.max(1, available));
    }

    public static Object albumNotes(Object notes) {
        var fit = compactAlbum();
        return fit != null && fit.hideDescription ? null : notes;
    }

    public static boolean tightAlbumText() {
        var fit = compactAlbum();
        return fit != null && fit.tightText;
    }

    public static int albumMaxLines(int lines) { return compactAlbum() == null ? lines : 1; }

    public static void orderAlbumItems(Object[] items) {
        var fit = album();
        if (fit != null && fit.headerFirst && items.length == 2 && items[0] != null && items[1] != null) {
            Object banner = items[0];
            items[0] = items[1];
            items[1] = banner;
        }
    }

    public static void fitNavigation(View root) {
        String pkg = root.getContext().getPackageName();
        View bar = root.findViewById(root.getResources().getIdentifier("top_nav_blur", "id", pkg));
        if (bar == null || !(bar.getParent() instanceof View row) || row == root) return;
        View tabs = row.findViewById(root.getResources().getIdentifier("top_nav_tabs", "id", pkg));
        if (tabs == null) return;
        int toolbarId = root.getResources().getIdentifier("floating_app_bar_container", "id", pkg);
        int optionId = root.getResources().getIdentifier("option_button_blur", "id", pkg);
        // Interop views can be placed after global layout. Cache only page toolbars,
        // including those in sibling fragments, and inspect their small subtrees pre-draw.
        class Fit implements View.OnAttachStateChangeListener, ViewTreeObserver.OnGlobalLayoutListener,
                ViewTreeObserver.OnPreDrawListener {
            final List<View> toolbars = new ArrayList<>();
            final List<View> actions = new ArrayList<>();
            final int[] location = new int[2];
            boolean dirty;

            @Override public void onViewAttachedToWindow(View view) {
                view.getViewTreeObserver().addOnGlobalLayoutListener(this);
                view.getViewTreeObserver().addOnPreDrawListener(this);
                onGlobalLayout();
            }

            @Override public void onViewDetachedFromWindow(View view) {
                view.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                view.getViewTreeObserver().removeOnPreDrawListener(this);
                toolbars.clear();
                actions.clear();
            }

            @Override public void onGlobalLayout() {
                toolbars.clear();
                View content = root.getRootView().findViewById(android.R.id.content);
                if (toolbarId != 0) collectVisible(content == null ? root : content, toolbarId, toolbars);
                dirty = true;
            }

            @Override public boolean onPreDraw() {
                if ((!dirty && toolbars.isEmpty()) || !row.isShown() || bar.getWidth() <= 0
                        || bar.getHeight() <= 0 || tabs.getHeight() <= 0
                        || !(row.getParent() instanceof View parent)) return true;
                dirty = false;
                View window = root.getRootView();
                int width = window.getWidth();
                if (width <= 0) return true;
                WindowInsets insets = row.getRootWindowInsets();
                Insets safe = insets == null ? Insets.NONE
                        : insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                float density = row.getResources().getDisplayMetrics().density;
                SplitControlsPolicy.NavigationRegion region = new SplitControlsPolicy.NavigationRegion(
                        width, safe.left, safe.right, density, row.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL);
                boolean found = false;
                for (int i = toolbars.size() - 1; i >= 0 && !found; i--) {
                    View toolbar = toolbars.get(i);
                    if (optionId == 0 || !visible(toolbar)) continue;
                    actions.clear();
                    collectVisible(toolbar, optionId, actions);
                    for (View action : actions) {
                        int w = action.getWidth(), h = action.getHeight();
                        if (h < 24 * density || h > 56 * density || Math.abs(w - h) > Math.max(4, .15f * Math.min(w, h))
                                || !visible(action)) continue;
                        action.getLocationInWindow(location);
                        int x = location[0], y = location[1];
                        if (x < 0 || x + w > width || y < 0 || y + h > safe.top + 140 * density) continue;
                        region.includeAction(x, x + w, h);
                        found = true;
                    }
                }
                // Read layout offsets, excluding both our preceding fit and GlassTopNav's
                // animated child matrix. Neither needs resetting to measure the next frame.
                parent.getLocationInWindow(location);
                float pivotX = bar.getLeft() - row.getScrollX() + bar.getWidth() / 2f;
                float pivotY = bar.getTop() - row.getScrollY() + bar.getHeight() / 2f;
                int left = location[0] + row.getLeft() - parent.getScrollX() + bar.getLeft() - row.getScrollX();
                SplitControlsPolicy.NavigationFit fit = region.fit(
                        left, bar.getWidth(), bar.getHeight(), tabs.getHeight(), window.getHeight());
                if (Math.abs(row.getPivotX() - pivotX) > .25f) row.setPivotX(pivotX);
                if (Math.abs(row.getPivotY() - pivotY) > .25f) row.setPivotY(pivotY);
                if (Math.abs(row.getScaleX() - fit.scale) > .001f) row.setScaleX(fit.scale);
                if (Math.abs(row.getScaleY() - fit.scale) > .001f) row.setScaleY(fit.scale);
                if (Math.abs(row.getTranslationX() - fit.offset) > .25f) row.setTranslationX(fit.offset);
                if (Math.abs(row.getTranslationY() - fit.offsetY) > .25f) row.setTranslationY(fit.offsetY);
                return true;
            }
        }
        Fit fit = new Fit();
        root.addOnAttachStateChangeListener(fit);
        if (root.isAttachedToWindow()) fit.onViewAttachedToWindow(root);
    }

    static boolean visible(View view) {
        if (!view.isAttachedToWindow() || !view.isShown()) return false;
        while (true) {
            if (view.getAlpha() <= 0f) return false;
            if (!(view.getParent() instanceof View parent)) return true;
            view = parent;
        }
    }

    private static void collectVisible(View view, int id, List<View> result) {
        if (view.getVisibility() != View.VISIBLE) return;
        // A Compose interop parent can have zero bounds even with laid-out children.
        if (view.getId() == id) {
            result.add(view);
            return;
        }
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) collectVisible(group.getChildAt(i), id, result);
        }
    }

    static final class MiniPlayer {
        private final int contentId, blurId;
        private final int[] location = new int[2];

        MiniPlayer(Context context) {
            String pkg = context.getPackageName();
            contentId = context.getResources().getIdentifier("mini_player_content", "id", pkg);
            blurId = context.getResources().getIdentifier("mini_player_blur", "id", pkg);
        }

        int top(View root) {
            return Math.min(visibleTop(root, contentId), visibleTop(root, blurId));
        }

        private int visibleTop(View root, int id) {
            View view = id == 0 ? null : root.findViewById(id);
            if (view == null || !visible(view) || view.getHeight() <= 0) return Integer.MAX_VALUE;
            view.getLocationInWindow(location);
            return location[1];
        }
    }

    public static void watch(Activity activity) {
        View decor = activity.getWindow().getDecorView();
        // Apple's edge-to-edge top tabs and player draw underneath a desktop title bar.
        // Reserve just the caption and let the app handle the remaining system insets.
        View content = activity.findViewById(android.R.id.content);
        int top = content.getPaddingTop();
        content.setOnApplyWindowInsetsListener((view, insets) -> {
            int caption = insets.getInsets(WindowInsets.Type.captionBar()).top;
            view.setPadding(view.getPaddingLeft(), top + caption, view.getPaddingRight(), view.getPaddingBottom());
            return view.onApplyWindowInsets(insets.inset(0, caption, 0, 0));
        });
        boolean initial = wide(activity);
        MiniPlayer mini = new MiniPlayer(activity);
        if (initial) {
            // The sheet and the Compose album live in different fragments. Publish the
            // measured viewport to restart subscribed scopes when the sheet changes.
            decor.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
                private int previous = Integer.MAX_VALUE;

                @Override public void onGlobalLayout() {
                    int top = mini.top(decor);
                    if (top == previous || activity.isChangingConfigurations()) return;
                    previous = top;
                    updateWindow(activity, top);
                }
            });
        }
        // Most changes already recreate MainActivity. Catch retained windows without
        // rebuilding while dragging within the same layout, or when the IME opens.
        Runnable check = () -> {
            if (decor.isAttachedToWindow() && !activity.isFinishing() && !activity.isDestroyed()
                    && !activity.isChangingConfigurations() && wide(activity) != initial) {
                activity.recreate();
            }
        };
        decor.addOnLayoutChangeListener((v, l, t, r, b, oldL, oldT, oldR, oldB) -> {
            if (r - l == oldR - oldL && b - t == oldB - oldT) return;
            v.removeCallbacks(check);
            if (updateWindow(activity, mini.top(decor)) != initial) v.post(check);
        });
    }
}
