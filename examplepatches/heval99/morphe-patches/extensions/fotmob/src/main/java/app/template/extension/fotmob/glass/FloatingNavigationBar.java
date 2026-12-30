package app.template.extension.fotmob.glass;

import android.annotation.TargetApi;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.Insets;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.os.Build;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.WindowInsets;
import android.widget.FrameLayout;

import app.template.extension.hevalcontrols.HevalSettings;

/**
 * "Floating navigation bar": FotMob's bottom tabs in a floating glass bar over the page (the glass
 * bar is ported from hxreborn, see FloatingNavigationView). Everything happens at run time on the
 * inflated main screen; no layout is edited.
 *
 * <p>In activity_main the bar is the last child of the list column (a vertical LinearLayout under
 * rootView), below main_fragment, and nothing is constrained to it by id. So the bar simply moves
 * into the glass wrapper, which becomes the last child of the screen's root FrameLayout, at the
 * bottom. main_fragment then fills the column and the page runs under the glass. The bar keeps its id
 * and stays VISIBLE, so findViewById, the Snackbar anchor and "Hide main tabs" keep finding it; no
 * placeholder is left behind. When FotMob hides the bar on a wide window (the navigation rail takes
 * over), the glass hides with it (FloatingNavigationView follows the bar's visibility).
 *
 * <p>Any failure leaves the stock bar as it was.
 */
@SuppressWarnings("unused")
public final class FloatingNavigationBar {
    static final String FEATURE = "fotmob.floating_navigation_bar";

    /** Oldest Android the bar runs on; NavigationBarPage says so below it. */
    static final int MIN_SDK = 32;

    static final String MIN_ANDROID = "12L";

    private static final String TAG = "Morphe-FotMob";

    /** The horizontal LinearLayout under the screen's root FrameLayout. */
    static final String ROOT_ID = "rootView";

    /** The page above the stock bar: blurred into the glass, its lists padded above the glass. */
    static final String CONTENT_ID = "main_fragment";

    static final String ICON_ID = "navigation_bar_item_icon_view";

    static final String LABEL_ID = "navigation_bar_item_labels_group";

    private FloatingNavigationBar() {
    }

    /**
     * Patched in right after MainActivity.onCreate stores the BottomNavigationView it found after
     * setContentView, with the bar as a plain View.
     */
    public static void install(View bar) {
        try {
            // The glass needs API 31+ (blur, Insets); never run it on an older system. The extension
            // itself keeps FotMob's lower minSdk, so this check is the only way into the glass code.
            if (Build.VERSION.SDK_INT < MIN_SDK || bar == null || !HevalSettings.isEnabled(FEATURE)) return;
            installChecked(bar);
        } catch (Throwable failure) {
            Log.e(TAG, "Floating navigation bar not installed", failure);
            HevalSettings.reportFailure(FEATURE, failure);
        }
    }

    @TargetApi(32)
    private static void installChecked(View bar) {
        if (!(bar.getParent() instanceof ViewGroup column) || column instanceof FloatingNavigationView) return;
        final Context context = bar.getContext();
        final Resources resources = bar.getResources();
        final String pkg = packageOf(resources, bar.getId(), context);

        final FrameLayout root = screenRoot(column, id(resources, ROOT_ID, pkg));
        final int contentId = id(resources, CONTENT_ID, pkg);
        final View content = (contentId != 0) ? column.findViewById(contentId) : null;
        final ViewGroup.LayoutParams barParams = bar.getLayoutParams();
        if (root == null || !(content instanceof ViewGroup page) || barParams == null) {
            Log.w(TAG, "Floating navigation bar not installed: the main screen layout has changed");
            return;
        }

        final FloatingNavigationView glass = new FloatingNavigationView(context,
                id(resources, ICON_ID, pkg), id(resources, LABEL_ID, pkg), contentId);
        glass.setId(View.generateViewId());

        final Drawable stockBackground = bar.getBackground();
        final Drawable fill = surfaceLayer(stockBackground, resources, context.getTheme());
        final int index = column.indexOfChild(bar);
        try {
            // The stock background is the surface colour plus a 1dp top divider; the glass takes the
            // surface colour as its tint, and a floating bar has no divider.
            if (fill != null) bar.setBackground(fill);
            column.removeViewAt(index);
            glass.addView(bar, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
            glass.clipNavigation();
            root.addView(glass, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM));
        } catch (Throwable failure) {
            restore(column, root, bar, glass, index, barParams, stockBackground);
            throw failure;
        }

        final BottomSpace space = new BottomSpace(glass, page, bar);
        final int gap = GlassUnits.dp(context, GlassConfig.SYSTEM_BAR_GAP_DP);
        glass.setOnApplyWindowInsetsListener((view, insets) -> placeAboveSystemBars(view, bar, insets, gap, space));
        root.getViewTreeObserver().addOnGlobalLayoutListener(space);
        glass.setPage(page);
        GlassPreview.remember(glass);
        glass.requestApplyInsets();
        root.requestLayout();
    }

    /**
     * Puts the floating bar above the system navigation bar (gesture handle or buttons) with its
     * margins, and hands the bar insets without the system bars. FotMob's own insets listener on
     * rootView runs first in the same pass (rootView comes before the glass in the root's child
     * order) and pads the bar by the system navigation bar; that padding is taken off again here, so
     * the inset is not counted twice.
     */
    @TargetApi(32)
    private static WindowInsets placeAboveSystemBars(View glass, View bar, WindowInsets insets, int gap,
            BottomSpace space) {
        try {
            final Insets bars = insets.getInsets(WindowInsets.Type.systemBars());
            space.setSystemBarBottom(bars.bottom);
            if (glass.getLayoutParams() instanceof ViewGroup.MarginLayoutParams margins) {
                final int bottom = GlassConfig.barMargin(bars.bottom, gap);
                if (margins.bottomMargin != bottom || margins.leftMargin != bars.left
                        || margins.rightMargin != bars.right) {
                    margins.bottomMargin = bottom;
                    margins.leftMargin = bars.left;
                    margins.rightMargin = bars.right;
                    glass.setLayoutParams(margins);
                }
            }
            if (bar.getParent() == glass && bar.getPaddingBottom() != 0) {
                bar.setPadding(bar.getPaddingLeft(), bar.getPaddingTop(), bar.getPaddingRight(), 0);
            }
            return insets.inset(bars.left, 0, bars.right, bars.bottom);
        } catch (Throwable failure) {
            // Switch the whole bar to its stock fallback (reported once) instead of reporting on
            // every insets dispatch while the glass keeps drawing.
            if (glass instanceof FloatingNavigationView floating) floating.fail(failure);
            else HevalSettings.reportFailure(FEATURE, failure);
            return insets;
        }
    }

    /** Puts the stock bar back where it was after a failed install. */
    private static void restore(ViewGroup column, ViewGroup root, View bar, ViewGroup glass, int index,
            ViewGroup.LayoutParams barParams, Drawable stockBackground) {
        try {
            root.removeView(glass);
            glass.removeView(bar);
            if (bar.getParent() == null) {
                column.addView(bar, Math.min(index, column.getChildCount()), barParams);
            }
            bar.setBackground(stockBackground);
        } catch (Throwable ignored) {
            // Nothing more can be done; the install failure is reported by the caller.
        }
    }

    /** The screen's root FrameLayout: the parent of rootView, found by walking up from the column. */
    private static FrameLayout screenRoot(ViewGroup column, int rootViewId) {
        if (rootViewId == 0) return null;
        ViewParent parent = column;
        while (parent instanceof View view) {
            if (view.getId() == rootViewId) {
                return (view.getParent() instanceof FrameLayout root) ? root : null;
            }
            parent = parent.getParent();
        }
        return null;
    }

    /**
     * A fresh copy of the first layer of the stock layer-list background (the surface colour), or
     * null when the background is not a layer list, so the stock background is kept as it is.
     */
    private static Drawable surfaceLayer(Drawable background, Resources resources, Resources.Theme theme) {
        if (!(background instanceof LayerDrawable layers) || layers.getNumberOfLayers() < 2) return null;
        final Drawable surface = layers.getDrawable(0);
        final Drawable.ConstantState state = (surface != null) ? surface.getConstantState() : null;
        return (state != null) ? state.newDrawable(resources, theme) : null;
    }

    private static String packageOf(Resources resources, int id, Context context) {
        try {
            return resources.getResourcePackageName(id);
        } catch (Resources.NotFoundException notFound) {
            return context.getPackageName();
        }
    }

    private static int id(Resources resources, String name, String pkg) {
        return resources.getIdentifier(name, "id", pkg);
    }
}
