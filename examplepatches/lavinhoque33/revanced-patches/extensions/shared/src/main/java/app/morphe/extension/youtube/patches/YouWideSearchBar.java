/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-16.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches;

import android.graphics.Rect;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.util.WeakHashMap;

import app.morphe.extension.shared.utils.ResourceUtils;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.utils.ExtendedUtils;

/** A measured app-bar row that replaces only Search in the bound native You toolbar. */
final class YouWideSearchBar extends TextView implements ViewTreeObserver.OnPreDrawListener {
    private static final int TOOLBAR_CONTAINER_ID = ResourceUtils.getIdIdentifier("toolbar_container");
    private static final int APP_BAR_ID = ResourceUtils.getIdIdentifier("appbar_layout");
    private static final int COLLAPSING_HEADER_ID = ResourceUtils.getIdIdentifier("collapsing_header_container");

    // The action hook may run before the icon is added to its toolbar, or before the pane is bound.
    // Keep identities, not a last-seen Search reference shared by all panes.
    private static final WeakHashMap<ImageView, Boolean> SEARCH_ACTIONS = new WeakHashMap<>();

    private final View toolbar;
    @Nullable private final ViewGroup collapsingHeader;
    private final Rect visibleBounds = new Rect();
    private final int minWidth = Utils.dipToPixels(96);
    @Nullable private ImageView searchIcon;
    @Nullable private View hiddenSearch;
    private boolean searchAvailable;

    static void bindAction(ImageView icon, boolean isSearch) {
        if (isSearch) {
            SEARCH_ACTIONS.put(icon, Boolean.TRUE);
        } else {
            SEARCH_ACTIONS.remove(icon);
        }
    }

    static void bindToolbar(View toolbar, boolean isYou, boolean glass) {
        bindToolbar(toolbar, isYou, glass, !ExtendedUtils.IS_20_31_OR_GREATER,
                TOOLBAR_CONTAINER_ID, APP_BAR_ID, COLLAPSING_HEADER_ID);
    }

    static void bindToolbar(
            View toolbar, boolean isYou, boolean glass, boolean legacy, int containerId, int appBarId, int headerId) {
        View toolbarContainer = findAncestor(toolbar, containerId);
        if (toolbarContainer == null || appBarId == 0
                || (legacy && (!(toolbarContainer instanceof FrameLayout) || toolbar.getParent() != toolbarContainer))
                || !(toolbarContainer.getParent() instanceof LinearLayout appBar)
                || appBar.getId() != appBarId || appBar.getOrientation() != LinearLayout.VERTICAL) {
            return;
        }

        // Legacy You puts its account heading in the feed, not in the app bar.
        View header = legacy || headerId == 0 ? null : toolbarContainer.findViewById(headerId);
        boolean useRow = isYou && (legacy || header instanceof ViewGroup);
        for (int index = 0; index < appBar.getChildCount(); index++) {
            if (appBar.getChildAt(index) instanceof YouWideSearchBar row) {
                if (useRow && row.toolbar == toolbar && row.collapsingHeader == header) {
                    return;
                }
                appBar.removeViewAt(index);
                break;
            }
        }
        if (!useRow) {
            return;
        }

        var row = new YouWideSearchBar(toolbar, (ViewGroup) header, glass);
        var params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, WideSearchBarPatch.searchBoxHeight(glass));
        int margin = Utils.dipToPixels(10);
        params.setMarginStart(margin);
        params.setMarginEnd(margin);

        // Leave the stock collapsing child's scroll and pin configuration intact.
        appBar.addView(row, appBar.indexOfChild(toolbarContainer) + 1, params);
    }

    @Nullable
    static View findToolbarContainer(View view) {
        return findAncestor(view, TOOLBAR_CONTAINER_ID);
    }

    @Nullable
    private static View findAncestor(View child, int id) {
        if (id != 0) {
            for (ViewParent parent = child.getParent(); parent instanceof View view; parent = view.getParent()) {
                if (view.getId() == id) {
                    return view;
                }
            }
        }
        return null;
    }

    private YouWideSearchBar(View toolbar, @Nullable ViewGroup collapsingHeader, boolean glass) {
        super(toolbar.getContext());
        this.toolbar = toolbar;
        this.collapsingHeader = collapsingHeader;

        WideSearchBarPatch.styleSearchBox(this, glass, true);
        setOnClickListener(view -> {
            View action = findClickTarget(searchIcon);
            if (action != null) {
                WideSearchBarPatch.openSearch(view, action);
            }
        });
    }

    @Nullable
    private View findClickTarget(@Nullable ImageView icon) {
        if (icon == null || !SEARCH_ACTIONS.containsKey(icon)
                || (icon != hiddenSearch && icon.getVisibility() != VISIBLE)
                || !(icon.getParent() instanceof View parent) || !parent.isEnabled() || !isInActionStrip(parent)) {
            return null;
        }

        if (icon.isEnabled() && icon.hasOnClickListeners()) {
            return icon;
        }
        return parent != toolbar && parent.hasOnClickListeners() ? parent : null;
    }

    private boolean isInActionStrip(View parent) {
        for (View current = parent; ; ) {
            if (current == toolbar) {
                return true;
            }
            if (current != hiddenSearch && current.getVisibility() != VISIBLE
                    || !(current.getParent() instanceof View ancestor)) {
                return false;
            }
            current = ancestor;
        }
    }

    private boolean updateSearchAction() {
        if (toolbar.getVisibility() != VISIBLE || (collapsingHeader != null
                && (collapsingHeader.getParent() == null || collapsingHeader.getChildCount() == 0))) {
            searchIcon = null;
            return false;
        }

        if (findClickTarget(searchIcon) == null) {
            searchIcon = null;
            for (ImageView icon : SEARCH_ACTIONS.keySet()) {
                if (findClickTarget(icon) != null) {
                    searchIcon = icon;
                    break;
                }
            }
        }
        return searchIcon != null;
    }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        searchAvailable = updateSearchAction();
        if (MeasureSpec.getSize(widthSpec) < minWidth || !searchAvailable) {
            heightSpec = MeasureSpec.makeMeasureSpec(0, MeasureSpec.EXACTLY);
        }
        super.onMeasure(widthSpec, heightSpec);
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        getViewTreeObserver().addOnPreDrawListener(this);
    }

    @Override
    protected void onDetachedFromWindow() {
        getViewTreeObserver().removeOnPreDrawListener(this);
        restoreSearch();
        super.onDetachedFromWindow();
    }

    @Override
    public boolean onPreDraw() {
        boolean hasSearch = updateSearchAction();
        if (searchAvailable != hasSearch) {
            // A menu bind can finish after measurement. Request layout once for the change;
            // width and height are decided in onMeasure, not by a pre-draw feedback loop.
            searchAvailable = hasSearch;
            requestLayout();
        }

        // Scrolling moves/clips the app bar without necessarily laying out this child again.
        boolean usable = hasSearch && getWidth() >= minWidth && getHeight() > 0 && isShown() && toolbar.isShown()
                && getGlobalVisibleRect(visibleBounds) && visibleBounds.width() >= minWidth
                && visibleBounds.height() >= getHeight() && searchIcon != null && searchIcon.isAttachedToWindow();
        if (isFocusable() != usable) {
            setFocusable(usable);
        }
        if (!usable || searchIcon == null || !(searchIcon.getParent() instanceof View parent)) {
            restoreSearch();
            return true;
        }

        View stockSearch = parent == toolbar ? searchIcon : parent;
        if (stockSearch != hiddenSearch) {
            restoreSearch();
        }
        if (stockSearch.getVisibility() == VISIBLE) {
            hiddenSearch = stockSearch;
            stockSearch.setVisibility(GONE);
        }
        return true;
    }

    private void restoreSearch() {
        if (hiddenSearch != null && hiddenSearch.getVisibility() == GONE) {
            hiddenSearch.setVisibility(VISIBLE);
        }
        hiddenSearch = null;
    }
}
