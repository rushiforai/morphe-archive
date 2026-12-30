package app.template.extension.truecaller.glass;

import android.content.Context;
import android.content.res.Resources;
import android.content.res.XmlResourceParser;
import android.graphics.Insets;
import android.os.Build;
import android.os.Parcelable;
import android.util.Log;
import android.util.Xml;
import android.view.AbsSavedState;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.FrameLayout;

import org.xmlpull.v1.XmlPullParser;

import app.template.extension.hevalcontrols.HevalSettings;

/**
 * "Floating navigation bar": Truecaller's bottom tabs in a floating glass bar over the page (the
 * glass bar is ported from hxreborn, see FloatingNavigationView). Everything happens at run time on
 * the inflated main screen; no layout is edited. Before Android 12 the bar is solid (#278).
 *
 * <p>The stock bar is a direct child of the main ConstraintLayout, and the page, two barriers, the
 * divider and the toast are constrained to it by id. ConstraintLayout's own members are renamed by
 * R8 in Truecaller, so instead of rewriting constraints this keeps the ids working: the bar moves into
 * the glass wrapper (same index, the bar's own layout params), and a GONE placeholder that takes over
 * the bar's id and its stock layout params (read from the stock layout) is added as the last child.
 * The constraints and barriers then resolve to the placeholder, which sits at the bottom edge, so the
 * page runs to the bottom of the screen under the floating bar. findViewById still finds the real bar
 * first, because the wrapper comes before the placeholder in the child order.
 *
 * <p>Any failure leaves the stock bar as it was.
 */
@SuppressWarnings("unused")
public final class FloatingNavigationBar {
    static final String FEATURE = "truecaller.floating_navigation_bar";

    /**
     * Oldest Android the bar runs on: the lowest this extension is built for. Before Android 12, which has no
     * blur, it is drawn solid (GlassConfig.drawsSolid, #278).
     */
    static final int MIN_SDK = 23;

    static final String MIN_ANDROID = "6";

    private static final String TAG = "Morphe-Truecaller";

    private static final String ANDROID_NAMESPACE = "http://schemas.android.com/apk/res/android";

    /** The main screen layout (TruecallerInit) that holds the bar. */
    static final String MAIN_LAYOUT = "activity_truecaller_ui";

    static final String ICON_ID = "navigation_bar_item_icon_view";

    static final String LABEL_ID = "navigation_bar_item_labels_group";

    /** The page behind the bar, blurred into the glass; fragment_container is the fallback. */
    static final String SOURCE_ID = "main_coordinator_layout";

    static final String SOURCE_FALLBACK_ID = "fragment_container";

    /**
     * Views that sat above the stock bar and are lifted above the floating one by their bottom
     * margin. "container" (GONE in stock) was constrained to the top of the bar through
     * bottom_bar_barrier; that barrier now resolves to the screen bottom, so it is lifted too.
     */
    static final String[] LIFTED_IDS = {
            "floating_action_button", "toastTextView", "floatingToolbarGroup", "container" };

    /**
     * The stock bar's top divider line, which has no place on a floating bar, and the dark shade
     * (#262) at the bottom of floatingToolbarGroup (a FrameLayout lifted above the bar; the shade is a
     * plain View with background_floating_toolbar_gradient that sat over the stock bar's top edge).
     */
    static final String[] HIDDEN_IDS = { "bottom_bar_revamp_divider", "floatingToolbarGradient" };

    private FloatingNavigationBar() {
    }

    /**
     * Stands in for the stock bar in its old place, under the bar's own id, so both are handed the bar's saved
     * state when the screen is rebuilt. It saves nothing, or its empty state would overwrite the bar's selected
     * tab, and it takes nothing: a plain View throws on the state of Material's bar, which closed the app once
     * after Android had cleared it from memory (#304).
     */
    static final class PlaceholderView extends View {
        PlaceholderView(Context context) {
            super(context);
            setSaveEnabled(false);
        }

        @Override
        protected void onRestoreInstanceState(Parcelable state) {
            super.onRestoreInstanceState(AbsSavedState.EMPTY_STATE);
        }
    }

    /**
     * Patched in right after TruecallerInit.onCreate stores the BottomBarView (after setContentView),
     * with the bar as a plain View.
     */
    public static void install(View bar) {
        try {
            if (bar == null || !HevalSettings.isEnabled(FEATURE)) return;
            installChecked(bar);
        } catch (Throwable failure) {
            Log.e(TAG, "Floating navigation bar not installed", failure);
            HevalSettings.reportFailure(FEATURE, failure);
        }
    }

    private static void installChecked(View bar) {
        if (!(bar.getParent() instanceof ViewGroup parent) || parent instanceof FloatingNavigationView) return;
        final int barId = bar.getId();
        if (barId == View.NO_ID) {
            Log.w(TAG, "Floating navigation bar not installed: the bar has no id");
            return;
        }
        final Context context = bar.getContext();
        final Resources resources = bar.getResources();
        final String pkg = packageOf(resources, barId, context);

        final ViewGroup.LayoutParams barParams = bar.getLayoutParams();
        final ViewGroup.LayoutParams placeholderParams = stockParams(parent, resources, pkg, barId);
        if (barParams == null || placeholderParams == null || placeholderParams.getClass() != barParams.getClass()) {
            Log.w(TAG, "Floating navigation bar not installed: the bar's stock layout params were not found");
            return;
        }

        final FloatingNavigationView glass = new FloatingNavigationView(context,
                GlassConfig.firstFound(id(resources, ICON_ID, pkg)),
                GlassConfig.firstFound(id(resources, LABEL_ID, pkg)),
                GlassConfig.firstFound(id(resources, SOURCE_ID, pkg), id(resources, SOURCE_FALLBACK_ID, pkg)));
        glass.setId(View.generateViewId());
        final View placeholder = new PlaceholderView(context);
        placeholder.setId(barId);
        placeholder.setVisibility(View.GONE);

        final int index = parent.indexOfChild(bar);
        try {
            parent.removeViewAt(index);
            glass.addView(bar, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
            glass.clipNavigation();
            parent.addView(glass, index, barParams);
            parent.addView(placeholder, placeholderParams);
        } catch (Throwable failure) {
            restore(parent, bar, glass, placeholder, index, barParams);
            throw failure;
        }

        final BottomSpace space = new BottomSpace(glass, parent, placeholder, ids(resources, LIFTED_IDS, pkg),
                ids(resources, HIDDEN_IDS, pkg));
        final int gap = GlassUnits.dp(context, GlassConfig.SYSTEM_BAR_GAP_DP);
        glass.setOnApplyWindowInsetsListener((view, insets) -> placeAboveSystemBars(view, insets, gap, space));
        parent.getViewTreeObserver().addOnGlobalLayoutListener(space);
        glass.setPage(parent);
        GlassPreview.remember(glass);
        glass.requestApplyInsets();
        parent.requestLayout();
    }

    /**
     * Puts the floating bar above the system navigation bar (gesture handle or buttons) with its
     * margins, and hands the bar inside insets without the system bars, so the stock bar's own inset
     * padding drops to zero.
     */
    @SuppressWarnings("deprecation") // the insets without a type, before Android 11
    private static WindowInsets placeAboveSystemBars(View glass, WindowInsets insets, int gap, BottomSpace space) {
        try {
            final int left;
            final int right;
            final int bottomBar;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                final Insets bars = insets.getInsets(WindowInsets.Type.systemBars());
                left = bars.left;
                right = bars.right;
                bottomBar = bars.bottom;
            } else {
                left = GlassConfig.systemBarInset(insets.getSystemWindowInsetLeft(), insets.getStableInsetLeft());
                right = GlassConfig.systemBarInset(insets.getSystemWindowInsetRight(), insets.getStableInsetRight());
                bottomBar = GlassConfig.systemBarInset(insets.getSystemWindowInsetBottom(),
                        insets.getStableInsetBottom());
            }
            space.setSystemBarBottom(bottomBar);
            if (glass.getLayoutParams() instanceof ViewGroup.MarginLayoutParams margins) {
                final int bottom = GlassConfig.barMargin(bottomBar, gap);
                if (margins.bottomMargin != bottom || margins.leftMargin != left || margins.rightMargin != right) {
                    margins.bottomMargin = bottom;
                    margins.leftMargin = left;
                    margins.rightMargin = right;
                    glass.setLayoutParams(margins);
                }
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) return insets.inset(left, 0, right, bottomBar);
            return insets.replaceSystemWindowInsets(insets.getSystemWindowInsetLeft() - left,
                    insets.getSystemWindowInsetTop(), insets.getSystemWindowInsetRight() - right,
                    insets.getSystemWindowInsetBottom() - bottomBar);
        } catch (Throwable failure) {
            // Switch the whole bar to its stock fallback (reported once) instead of reporting on
            // every insets dispatch while the glass keeps drawing.
            if (glass instanceof FloatingNavigationView floating) floating.fail(failure);
            else HevalSettings.reportFailure(FEATURE, failure);
            return insets;
        }
    }

    /** Puts the stock bar back where it was after a failed install. */
    private static void restore(ViewGroup parent, View bar, ViewGroup glass, View placeholder, int index,
            ViewGroup.LayoutParams barParams) {
        try {
            parent.removeView(placeholder);
            parent.removeView(glass);
            glass.removeView(bar);
            if (bar.getParent() == null) {
                parent.addView(bar, Math.min(index, parent.getChildCount()), barParams);
            }
        } catch (Throwable ignored) {
            // Nothing more can be done; the install failure is reported by the caller.
        }
    }

    /**
     * Fresh layout params for the bar's element in the stock layout, made by the bar's parent, so the
     * placeholder gets the bar's constraints without touching ConstraintLayout's (renamed) members.
     */
    private static ViewGroup.LayoutParams stockParams(ViewGroup parent, Resources resources, String pkg, int barId) {
        final int layout = resources.getIdentifier(MAIN_LAYOUT, "layout", pkg);
        if (layout == 0) return null;
        try (XmlResourceParser parser = resources.getLayout(layout)) {
            int event;
            while ((event = parser.next()) != XmlPullParser.END_DOCUMENT) {
                if (event == XmlPullParser.START_TAG
                        && parser.getAttributeResourceValue(ANDROID_NAMESPACE, "id", 0) == barId) {
                    return parent.generateLayoutParams(Xml.asAttributeSet(parser));
                }
            }
        } catch (Exception failure) {
            Log.w(TAG, "Floating navigation bar: stock layout not readable", failure);
        }
        return null;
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

    private static int[] ids(Resources resources, String[] names, String pkg) {
        final int[] ids = new int[names.length];
        for (int i = 0; i < names.length; i++) {
            ids[i] = id(resources, names[i], pkg);
        }
        return ids;
    }
}
