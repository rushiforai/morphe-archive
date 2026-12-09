package io.github.shreeyansb.extension.solidexplorer;

import android.content.Context;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.graphics.drawable.Drawable;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Adapter;

import androidx.coordinatorlayout.widget.CoordinatorLayout;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Moves the toolbar, or the toolbar and the path bar (breadcrumb), of the file panels to the bottom of the screen.
 * <p>
 * The views of a panel are children of a CoordinatorLayout. The bars are moved by changing
 * their gravity when they are added. The app then hides the path bar by sliding it down
 * when scrolling, as it decides the direction from the gravity. Other views at the bottom,
 * such as the floating action button, are moved above the bars.
 */
@SuppressWarnings("unused")
public final class BottomBarsPatch {
    private static final String TAG = "MorpheSolidExplorer";

    /**
     * Preference key of the setting, with one of the {@link Mode} values.
     */
    public static final String PREF_MODE = "morphe_bottom_bars_mode";

    /**
     * Preference key of the switch of the first version of the patch, which moved both bars.
     */
    private static final String PREF_LEGACY_ENABLED = "morphe_bottom_bars";

    /**
     * A setting of the app that recreates the main screen when changed, without other effects.
     */
    private static final String APP_PREF_RECREATING_SCREEN = "force_single_column";

    private static final int DEFAULT_TOOLBAR_HEIGHT_DP = 56;
    private static final int DEFAULT_PATH_BAR_HEIGHT_DP = 48;

    /**
     * Tag of the view added behind the toolbar.
     */
    private static final String BACKDROP_TAG = "morphe_bottom_bars_backdrop";

    private enum Mode {
        OFF("off"),
        TOOLBAR("toolbar"),
        TOOLBAR_AND_PATH_BAR("toolbar_and_path_bar");

        final String value;

        Mode(String value) {
            this.value = value;
        }

        boolean movesPathBar() {
            return this == TOOLBAR_AND_PATH_BAR;
        }
    }

    /**
     * Bottom margins added to views, to not add them twice when a view is added again.
     */
    private static final Map<View, Integer> addedBottomMargins = new WeakHashMap<>();

    private static final Map<String, Integer> ids = new HashMap<>();

    private static int toolbarHeight;
    private static int pathBarHeight;

    private static Mode getMode() {
        String value = Settings.getString(PREF_MODE);
        if (value == null) {
            // Keep the choice of the first version of the patch, so the settings screen shows it.
            if (Settings.getBoolean(PREF_LEGACY_ENABLED, false)) {
                Settings.migrate(PREF_LEGACY_ENABLED, PREF_MODE, Mode.TOOLBAR_AND_PATH_BAR.value);
                return Mode.TOOLBAR_AND_PATH_BAR;
            }
            return Mode.OFF;
        }
        for (Mode mode : Mode.values()) {
            if (mode.value.equals(value)) {
                return mode;
            }
        }
        return Mode.OFF;
    }

    /**
     * Injection point, at the start of the method called when a view is added to a panel.
     */
    public static void onPanelChildAdded(ViewGroup panel, View child) {
        try {
            if (child == null || BACKDROP_TAG.equals(child.getTag())) {
                return;
            }
            Mode mode = getMode();
            if (mode == Mode.OFF) {
                return;
            }
            if (!(child.getLayoutParams() instanceof CoordinatorLayout.LayoutParams)) {
                return;
            }
            CoordinatorLayout.LayoutParams params = (CoordinatorLayout.LayoutParams) child.getLayoutParams();

            int id = child.getId();
            if (id == View.NO_ID) {
                return;
            }

            Context context = child.getContext();
            if (id == getId(context, id, "smart_header")) {
                if (child instanceof ViewGroup) {
                    if (mode.movesPathBar()) {
                        movePathBar((ViewGroup) child, params);
                    } else {
                        keepPathBarAtTop(panel, (ViewGroup) child);
                    }
                }
            } else if (id == getId(context, id, "action_bar_panel")) {
                moveToolbar(child, params);
                addBackdrop(panel, child);
            } else if (id == getId(context, id, "list_container")) {
                moveTopMarginToBottom(params);
            } else if (id == getId(context, id, "empty_view")) {
                moveTopMarginToBottom(params);
                // The top padding is the space for the path bar.
                if (mode.movesPathBar()) {
                    moveTopPaddingToBottom(child);
                }
            } else if (isAtBottom(params.gravity)
                    && (params.dodgeInsetEdges & Gravity.BOTTOM) == Gravity.BOTTOM
                    && params.insetEdge == Gravity.NO_GRAVITY) {
                // Floating action button, filter field, search prompt and similar views.
                moveAboveBars(child, params, mode);
            }
        } catch (Throwable ex) {
            Log.e(TAG, "Could not move the bars to the bottom", ex);
        }
    }

    /**
     * Injection point, at the start of the constructor of the class that hides views when
     * scrolling. Views moved above the bars are hidden by sliding them down further.
     *
     * @param distance The distance the view is moved down to hide it.
     */
    public static int adjustOverlayDistance(View view, int distance) {
        if (view == null) {
            return distance;
        }
        Integer added = addedBottomMargins.get(view);
        return added == null ? distance : distance + added;
    }

    /**
     * Injection point, at the start of the method returning the item id of a position of the file list adapter.
     *
     * @return If the position is in the adapter.
     */
    public static boolean isValidPosition(Adapter adapter, int position) {
        return adapter != null && position >= 0 && position < adapter.getCount();
    }

    /**
     * Injection point, at the start of the preference listener of the main screen.
     * The screen is recreated when the setting changes, so the new layout is used.
     */
    public static String remapPreferenceKey(String key) {
        return PREF_MODE.equals(key) || PREF_LEGACY_ENABLED.equals(key) ? APP_PREF_RECREATING_SCREEN : key;
    }

    private static void moveToolbar(View toolbar, CoordinatorLayout.LayoutParams params) {
        params.gravity = withBottomGravity(params.gravity);
        // Above the navigation bar.
        params.dodgeInsetEdges |= Gravity.BOTTOM;
        if (params.height > 0) {
            toolbarHeight = params.height;
        }
    }

    /**
     * Adds an opaque view behind the toolbar, down to the bottom of the screen. Some themes draw the toolbar
     * with transparent space around it, and the navigation bar is transparent. At the top of the screen the
     * files are never behind them, but at the bottom the files and the hidden path bar would show through.
     */
    private static void addBackdrop(ViewGroup panel, View toolbar) {
        View backdrop = panel.findViewWithTag(BACKDROP_TAG);
        if (backdrop == null) {
            backdrop = new View(toolbar.getContext());
            backdrop.setTag(BACKDROP_TAG);
            // Takes the colors of the active panel, as the bars.
            backdrop.setDuplicateParentStateEnabled(true);
            // Taps on it should not open the files hidden behind it.
            backdrop.setClickable(true);
            backdrop.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);

            CoordinatorLayout.LayoutParams params = new CoordinatorLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, getToolbarHeight(toolbar.getContext()));
            params.gravity = Gravity.BOTTOM;
            backdrop.setLayoutParams(params);

            // Behind the toolbar, in front of the files and the path bar.
            panel.addView(backdrop, panel.indexOfChild(toolbar));

            View navigationBarSpace = findChild(panel, toolbar.getId(), "navigation_bar_inset_provider");
            if (navigationBarSpace != null) {
                View finalBackdrop = backdrop;
                navigationBarSpace.addOnLayoutChangeListener((v, left, top, right, bottom,
                                                              oldLeft, oldTop, oldRight, oldBottom) -> {
                    if (bottom - top != oldBottom - oldTop) {
                        v.post(() -> updateBackdropHeight(finalBackdrop, v.getHeight()));
                    }
                });
                updateBackdropHeight(backdrop, navigationBarSpace.getLayoutParams().height);
            }
        }

        Drawable background = getBarBackground(panel, toolbar.getId());
        if (background != null) {
            backdrop.setBackground(background);
        }
        // Same height as the toolbar, so they are drawn in the order of the views even if the toolbar has a shadow.
        backdrop.setElevation(toolbar.getElevation());
        backdrop.setOutlineProvider(null);
    }

    private static void updateBackdropHeight(View backdrop, int navigationBarHeight) {
        ViewGroup.LayoutParams params = backdrop.getLayoutParams();
        int height = getToolbarHeight(backdrop.getContext()) + Math.max(0, navigationBarHeight);
        if (params != null && params.height != height) {
            params.height = height;
            backdrop.setLayoutParams(params);
        }
    }

    /**
     * @return The background the app uses behind the status bar, the same as the path bar.
     */
    private static Drawable getBarBackground(ViewGroup panel, int appId) {
        View statusBarFill = findChild(panel, appId, "status_bar_fill");
        if (statusBarFill != null) {
            Drawable background = statusBarFill.getBackground();
            if (background != null && background.getConstantState() != null) {
                return background.getConstantState().newDrawable(panel.getResources()).mutate();
            }
        }

        TypedArray attributes = panel.getContext().obtainStyledAttributes(new int[]{android.R.attr.colorBackground});
        try {
            return attributes.getDrawable(0);
        } finally {
            attributes.recycle();
        }
    }

    private static void movePathBar(ViewGroup header, CoordinatorLayout.LayoutParams params) {
        Context context = header.getContext();
        View breadcrumb = findBreadcrumb(header);

        int spaceForToolbar = 0;
        if (breadcrumb != null && breadcrumb.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams breadcrumbParams =
                    (ViewGroup.MarginLayoutParams) breadcrumb.getLayoutParams();

            // The path bar has a top margin to be below the toolbar.
            spaceForToolbar = breadcrumbParams.topMargin;
            breadcrumbParams.topMargin = 0;
            breadcrumb.setLayoutParams(breadcrumbParams);
            if (breadcrumbParams.height > 0) {
                pathBarHeight = breadcrumbParams.height;
            }

            // Move the shadow below the path bar above it, and flip it so it casts upwards.
            int breadcrumbIndex = header.indexOfChild(breadcrumb);
            List<View> after = new ArrayList<>();
            for (int i = breadcrumbIndex + 1; i < header.getChildCount(); i++) {
                after.add(header.getChildAt(i));
            }
            for (View view : after) {
                header.removeView(view);
                header.addView(view, header.indexOfChild(breadcrumb));
                view.setScaleY(-view.getScaleY());
            }
        }

        if (spaceForToolbar <= 0) {
            spaceForToolbar = getToolbarHeight(context);
        }
        toolbarHeight = spaceForToolbar;

        params.gravity = withBottomGravity(params.gravity);
        params.topMargin = 0;
        params.bottomMargin = spaceForToolbar;
        params.dodgeInsetEdges |= Gravity.BOTTOM;
    }

    /**
     * The path bar stays at the top, without the space for the toolbar above it.
     */
    private static void keepPathBarAtTop(ViewGroup panel, ViewGroup header) {
        View breadcrumb = findBreadcrumb(header);
        if (breadcrumb != null && breadcrumb.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams breadcrumbParams =
                    (ViewGroup.MarginLayoutParams) breadcrumb.getLayoutParams();
            if (breadcrumbParams.topMargin > 0) {
                toolbarHeight = breadcrumbParams.topMargin;
            }
            breadcrumbParams.topMargin = 0;
            breadcrumb.setLayoutParams(breadcrumbParams);
            if (breadcrumbParams.height > 0) {
                pathBarHeight = breadcrumbParams.height;
            }
        }

        // The app hides the path bar by sliding it up, behind the toolbar. Without the toolbar
        // it would slide over the status bar, so the background of the status bar is moved in front of it.
        View statusBarFill = findChild(panel, header.getId(), "status_bar_fill");
        if (statusBarFill != null) {
            float z = Math.max(header.getElevation(), header.getTranslationZ()) + 1;
            for (int i = 0; i < header.getChildCount(); i++) {
                z = Math.max(z, header.getChildAt(i).getElevation() + 1);
            }
            statusBarFill.setTranslationZ(z);
            statusBarFill.setOutlineProvider(null);
        }
    }

    private static View findBreadcrumb(ViewGroup header) {
        int breadcrumbId = getId(header.getContext(), header.getId(), "breadcrumb");
        View breadcrumb = breadcrumbId == 0 ? null : header.findViewById(breadcrumbId);
        return breadcrumb != null && breadcrumb.getParent() == header ? breadcrumb : null;
    }

    private static void moveTopMarginToBottom(CoordinatorLayout.LayoutParams params) {
        if (params.topMargin > 0) {
            params.bottomMargin = params.topMargin;
            params.topMargin = 0;
        }
    }

    private static void moveTopPaddingToBottom(View view) {
        if (view.getPaddingTop() > 0) {
            view.setPadding(view.getPaddingLeft(), 0, view.getPaddingRight(), view.getPaddingTop());
        }
    }

    private static void moveAboveBars(View view, CoordinatorLayout.LayoutParams params, Mode mode) {
        Context context = view.getContext();
        int margin = getToolbarHeight(context);
        if (mode.movesPathBar()) {
            margin += pathBarHeight > 0 ? pathBarHeight : dpToPx(context, DEFAULT_PATH_BAR_HEIGHT_DP);
        }

        Integer previous = addedBottomMargins.get(view);
        if (previous != null) {
            params.bottomMargin -= previous;
        }
        params.bottomMargin += margin;
        addedBottomMargins.put(view, margin);
    }

    private static int getToolbarHeight(Context context) {
        return toolbarHeight > 0 ? toolbarHeight : dpToPx(context, DEFAULT_TOOLBAR_HEIGHT_DP);
    }

    /**
     * @param appId An id of the app, see {@link #getId(Context, int, String)}.
     */
    private static View findChild(ViewGroup panel, int appId, String name) {
        int id = getId(panel.getContext(), appId, name);
        return id == 0 ? null : panel.findViewById(id);
    }

    private static boolean isAtBottom(int gravity) {
        return gravity != Gravity.NO_GRAVITY && (gravity & Gravity.VERTICAL_GRAVITY_MASK) == Gravity.BOTTOM;
    }

    private static int withBottomGravity(int gravity) {
        if (gravity == Gravity.NO_GRAVITY) {
            return Gravity.BOTTOM;
        }
        return (gravity & ~Gravity.VERTICAL_GRAVITY_MASK) | Gravity.BOTTOM;
    }

    /**
     * @param appId An id of the app, to find the resource package of the app. It is not the
     *              package name if the app was patched with a different package name.
     */
    private static int getId(Context context, int appId, String name) {
        Integer cached = ids.get(name);
        if (cached != null) {
            return cached;
        }
        if (appId == View.NO_ID) {
            return 0;
        }

        Resources resources = context.getResources();
        String resourcePackage;
        try {
            resourcePackage = resources.getResourcePackageName(appId);
        } catch (Resources.NotFoundException ex) {
            return 0;
        }
        if ("android".equals(resourcePackage)) {
            // Not a view of the app.
            return 0;
        }

        int id = resources.getIdentifier(name, "id", resourcePackage);
        ids.put(name, id);
        return id;
    }

    private static int dpToPx(Context context, int dp) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp,
                context.getResources().getDisplayMetrics());
    }
}
