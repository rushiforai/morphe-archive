/*
 * Copyright (C) 2026 anddea
 * https://github.com/anddea/revanced-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 *
 * Modified by lavinhoque33, 2026-11-16.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches;

import static app.morphe.extension.shared.utils.ResourceUtils.getIdentifier;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;

import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.ResourceType;
import app.morphe.extension.shared.utils.ResourceUtils;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.shared.NavigationBar;
import app.morphe.extension.youtube.shared.NavigationBar.NavigationButton;
import app.morphe.extension.youtube.utils.ExtendedUtils;
import app.morphe.extension.youtube.utils.ThemeUtils;

@SuppressWarnings("unused")
public class WideSearchBarPatch {

    private static final boolean WIDE_SEARCHBAR_ENABLED = Settings.ENABLE_WIDE_SEARCH_BAR.get();
    private static final boolean WIDE_SEARCHBAR_WITH_HEADER_ENABLED =
            Settings.ENABLE_WIDE_SEARCH_BAR_WITH_HEADER.get();
    private static final boolean WIDE_SEARCHBAR_YOU_TAB_ENABLED =
            Settings.ENABLE_WIDE_SEARCH_BAR_IN_YOU_TAB.get();
    private static final boolean WIDE_SEARCHBAR_GLASS_ENABLED = Settings.ENABLE_WIDE_SEARCH_BAR_GLASS.get();
    private static final int ID_YOUTUBE_LOGO = getIdentifier("youtube_logo", ResourceType.ID);
    private static int searchIconId;
    private static final String SEARCH_HINT = ResourceUtils.getString("search_hint");
    private static final int DP115 = Utils.dipToPixels(115);

    private static WeakReference<View> searchButtonViewParentRef = new WeakReference<>(null);
    private static WeakReference<View> searchButtonViewRef = new WeakReference<>(null);
    private static WeakReference<View> genericSearchBoxRef = new WeakReference<>(null);
    private static WeakReference<View> stockSearchHiddenForGenericRef = new WeakReference<>(null);
    private static WeakReference<View> youToolbarRef = new WeakReference<>(null);

    private static final View.OnAttachStateChangeListener STOCK_SEARCH_ATTACHED = new View.OnAttachStateChangeListener() {
        @Override
        public void onViewAttachedToWindow(View view) {
            view.removeOnAttachStateChangeListener(this);
            if (searchButtonViewParentRef.get() == view) {
                hideSearchButton(view, NavigationButton.getSelectedNavigationButton());
            }
        }

        @Override
        public void onViewDetachedFromWindow(View view) {
        }
    };

    static {
        // Change listener is needed to handle YT hardware back button handler
        // that runs out of order with UI update code.
        NavigationBar.addOnNavigationButtonChangedListener(activeButton ->
                hideSearchButton(searchButtonViewParentRef.get(), activeButton)
        );
    }

    /**
     * Injection point.
     */
    public static void setSearchButtonView(String enumName, View parentView, ImageView imageView) {
        if (!WIDE_SEARCHBAR_ENABLED) {
            return;
        }

        boolean search = NavigationButton.SEARCH.ytEnumNames.contains(enumName);
        if (WIDE_SEARCHBAR_YOU_TAB_ENABLED) {
            YouWideSearchBar.bindAction(imageView, search);
        }

        // Legacy Home and Subscriptions use the stock wide search widget instead.
        if (!ExtendedUtils.IS_20_31_OR_GREATER) {
            return;
        }
        if (!search) {
            if (searchButtonViewRef.get() == imageView) {
                restoreStockSearchForGeneric(null);
                searchButtonViewParentRef.clear();
                searchButtonViewRef.clear();
            }
            return;
        }

        restoreStockSearchForGeneric(parentView);
        if (searchButtonViewParentRef.get() != parentView) {
            searchButtonViewParentRef = new WeakReference<>(parentView);
            if (!parentView.isAttachedToWindow()) {
                parentView.removeOnAttachStateChangeListener(STOCK_SEARCH_ATTACHED);
                parentView.addOnAttachStateChangeListener(STOCK_SEARCH_ATTACHED);
            }
        }
        if (searchButtonViewRef.get() != imageView) {
            searchButtonViewRef = new WeakReference<>(imageView);
        }
        hideSearchButton(parentView, NavigationButton.getSelectedNavigationButton());
    }

    /**
     * Injection point: the stock app bar has finished binding this pane.
     */
    public static void onYouToolbarBound(View toolbar, boolean isYou) {
        if (!WIDE_SEARCHBAR_ENABLED) {
            return;
        }
        if (isYou) {
            if (youToolbarRef.get() != toolbar) {
                youToolbarRef = new WeakReference<>(toolbar);
            }
            View hiddenSearch = stockSearchHiddenForGenericRef.get();
            if (hiddenSearch != null && (hiddenSearch == toolbar || isInside(hiddenSearch, toolbar))) {
                restoreStockSearchForGeneric(null);
            }
        } else if (youToolbarRef.get() == toolbar) {
            youToolbarRef.clear();
        }

        if (WIDE_SEARCHBAR_YOU_TAB_ENABLED) {
            YouWideSearchBar.bindToolbar(toolbar, isYou, WIDE_SEARCHBAR_GLASS_ENABLED);
        }
    }

    private static void hideSearchButton(@Nullable View searchParentView, @Nullable NavigationButton activeButton) {
        if (searchParentView == null) {
            return;
        }

        boolean wideSearchTab = activeButton == NavigationButton.HOME
                || activeButton == NavigationButton.SUBSCRIPTIONS
                || activeButton == NavigationButton.NOTIFICATIONS;
        View searchBox = genericSearchBoxRef.get();
        View searchToolbar = YouWideSearchBar.findToolbarContainer(searchParentView);
        View youToolbar = youToolbarRef.get();
        if (!wideSearchTab || NavigationBar.isBackButtonVisible()
                || searchBox == null || !searchBox.isAttachedToWindow() || !searchBox.isShown()
                || searchBox.getWidth() == 0 || searchBox.getRootView() != searchParentView.getRootView()
                || isInside(searchBox, searchParentView)
                || searchParentView == youToolbar || isInside(searchParentView, youToolbar)
                || searchToolbar != null && !isInside(searchBox, searchToolbar)) {
            restoreStockSearchForGeneric(null);
            return;
        }

        // Don't claim a native button another toolbar setting has already hidden.
        if (searchParentView.getVisibility() == View.VISIBLE) {
            stockSearchHiddenForGenericRef = new WeakReference<>(searchParentView);
            searchParentView.setVisibility(View.GONE);
        }
    }

    static boolean isInside(View view, @Nullable View ancestor) {
        if (ancestor == null) {
            return false;
        }

        for (ViewParent parent = view.getParent(); parent != null; parent = parent.getParent()) {
            if (parent == ancestor) {
                return true;
            }
        }
        return false;
    }

    private static void restoreStockSearchForGeneric(@Nullable View except) {
        View hiddenSearch = stockSearchHiddenForGenericRef.get();
        if (hiddenSearch != null && hiddenSearch != except) {
            stockSearchHiddenForGenericRef.clear();
            if (hiddenSearch.getVisibility() == View.GONE) {
                hiddenSearch.setVisibility(View.VISIBLE);
            }
        }
    }

    /**
     * Injection point.
     */
    public static void initializeWideSearchbar(View toolbar) {
        try {
            if (!WIDE_SEARCHBAR_ENABLED) {
                return;
            }

            if (!(toolbar instanceof ViewGroup toolbarViewGroup)) {
                return;
            }

            final boolean rightToLeftLocale = Utils.isRightToLeftLocale();

            TextView wideSearchBox = new TextView(toolbarViewGroup.getContext());
            styleSearchBox(wideSearchBox, WIDE_SEARCHBAR_GLASS_ENABLED, false);

            View logoView = toolbarViewGroup.findViewById(ID_YOUTUBE_LOGO);
            final int sideMargin = Utils.dipToPixels(10);
            final int searchBarHeight = searchBoxHeight(WIDE_SEARCHBAR_GLASS_ENABLED);

            ViewGroup.MarginLayoutParams currentViewGroupParams;
            if (toolbarViewGroup instanceof LinearLayout) {
                LinearLayout.LayoutParams linearParams = new LinearLayout.LayoutParams(
                        0, searchBarHeight
                );
                linearParams.weight = 1.0f;
                linearParams.gravity = Gravity.CENTER_VERTICAL;
                currentViewGroupParams = linearParams;
                currentViewGroupParams.setMargins(sideMargin, 0, sideMargin, 0);
            } else {
                currentViewGroupParams = new ViewGroup.MarginLayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, searchBarHeight
                );

                int leftMargin = sideMargin;
                int rightMargin = sideMargin;

                if (WIDE_SEARCHBAR_WITH_HEADER_ENABLED && logoView != null) {
                    final int measuredWidth = logoView.getMeasuredWidth();
                    final int logoWidth = measuredWidth > 0 ? measuredWidth : DP115;
                    final int logoMargin = logoWidth + Utils.dipToPixels(16);

                    if (rightToLeftLocale) {
                        rightMargin = logoMargin;
                    } else {
                        leftMargin = logoMargin;
                    }
                }

                currentViewGroupParams.setMargins(leftMargin, 0, rightMargin, 0);

                if (toolbarViewGroup instanceof FrameLayout) {
                    FrameLayout.LayoutParams frameParams = new FrameLayout.LayoutParams(
                            currentViewGroupParams);
                    frameParams.gravity = Gravity.CENTER_VERTICAL;
                    currentViewGroupParams = frameParams;
                }
            }
            wideSearchBox.setLayoutParams(currentViewGroupParams);

            wideSearchBox.setOnClickListener(view -> openSearch(view, searchButtonViewRef.get()));

            int targetIndex = toolbarViewGroup.getChildCount();
            if (logoView != null) {
                final int logoIndex = toolbarViewGroup.indexOfChild(logoView);
                if (logoIndex >= 0) {
                    targetIndex = logoIndex + 1;
                }
            }

            toolbarViewGroup.addView(wideSearchBox, targetIndex);
            trackGenericSearchBox(wideSearchBox);
            if (!WIDE_SEARCHBAR_WITH_HEADER_ENABLED && logoView != null) {
                logoView.setVisibility(View.GONE);
            }
        } catch (Exception ex) {
            Logger.printException(() -> "initializeContainer failure", ex);
        }
    }

    static int searchBoxHeight(boolean glass) {
        return Utils.dipToPixels(glass ? 48 : 32);
    }

    static void styleSearchBox(TextView searchBox, boolean glass, boolean nativeYou) {
        int padding = Utils.dipToPixels(12);
        searchBox.setPaddingRelative(padding, 0, padding, 0);
        searchBox.setText(SEARCH_HINT);
        searchBox.setTextSize(16);
        searchBox.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
        // A horizontally scrolling line can place right-aligned text beyond the visible pill.
        searchBox.setMaxLines(1);
        searchBox.setHorizontallyScrolling(false);
        searchBox.setEllipsize(TextUtils.TruncateAt.END);
        searchBox.setFocusable(glass && !nativeYou);
        searchBox.setClickable(true);

        if (glass) {
            GlassWideSearchBar.style(searchBox);
        } else {
            searchBox.setTextColor(ThemeUtils.adjustColorBrightness(
                    ThemeUtils.getAppForegroundColor(), 1.60f, 0.67f));
            GradientDrawable background = new GradientDrawable();
            background.setCornerRadius(Utils.dipToPixels(24));
            background.setColor(ThemeUtils.getEditTextBackground());
            searchBox.setBackground(background);
        }

        if (searchIconId == 0) {
            searchIconId = ResourceUtils.getIdentifier("revanced_settings_search_icon",
                    ResourceType.DRAWABLE, searchBox.getContext());
        }

        Drawable icon = searchIconId == 0 ? null : searchBox.getContext().getDrawable(searchIconId);
        if (icon != null) {
            icon = icon.mutate();
            icon.setTint(searchBox.getCurrentTextColor());
            if (glass) {
                searchBox.setCompoundDrawablesRelativeWithIntrinsicBounds(null, null, icon, null);
            } else if (nativeYou) {
                searchBox.setCompoundDrawablesRelativeWithIntrinsicBounds(icon, null, null, null);
            } else if (Utils.isRightToLeftLocale()) {
                searchBox.setCompoundDrawablesWithIntrinsicBounds(null, null, icon, null);
            } else {
                searchBox.setCompoundDrawablesWithIntrinsicBounds(icon, null, null, null);
            }
            searchBox.setCompoundDrawablePadding(Utils.dipToPixels(8));
        }
    }

    private static void trackGenericSearchBox(View searchBox) {
        // The toolbar button hook can run before the wide search box attaches and gets its size.
        searchBox.addOnLayoutChangeListener((view, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) ->
                onGenericSearchBoxReady(view));
        searchBox.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View view) {
                if (view.isLaidOut()) {
                    onGenericSearchBoxReady(view);
                }
            }

            @Override
            public void onViewDetachedFromWindow(View view) {
                if (genericSearchBoxRef.get() == view) {
                    genericSearchBoxRef.clear();
                    restoreStockSearchForGeneric(null);
                }
            }
        });
    }

    private static void onGenericSearchBoxReady(View searchBox) {
        if (genericSearchBoxRef.get() != searchBox) {
            genericSearchBoxRef = new WeakReference<>(searchBox);
        }
        hideSearchButton(searchButtonViewParentRef.get(), NavigationButton.getSelectedNavigationButton());
    }

    static void openSearch(View searchBox, @Nullable View searchButton) {
        if (searchButton != null && searchButton.isAttachedToWindow()
                && searchButton.getWindowToken() == searchBox.getWindowToken()
                && searchButton.callOnClick()) {
            return;
        }

        Activity activity = Utils.getActivity();
        if (activity != null) {
            Intent intent = new Intent("com.google.android.youtube.action.open.search")
                    .setPackage(activity.getPackageName());
            try {
                activity.startActivity(intent);
            } catch (ActivityNotFoundException ex) {
                Logger.printException(() -> "Search activity not found", ex);
            }
        }
    }
}
