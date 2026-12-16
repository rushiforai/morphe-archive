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
    private static WeakReference<View> glassSearchBoxRef = new WeakReference<>(null);
    private static WeakReference<View> stockSearchHiddenForGlassRef = new WeakReference<>(null);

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
        if (WIDE_SEARCHBAR_ENABLED && NavigationButton.SEARCH.ytEnumNames.contains(enumName)) {
            restoreStockSearchForGlass(parentView);
            searchButtonViewParentRef = new WeakReference<>(parentView);
            searchButtonViewRef = new WeakReference<>(imageView);
            hideSearchButton(parentView, NavigationButton.getSelectedNavigationButton());
        }
    }

    private static void hideSearchButton(@Nullable View searchParentView, @Nullable NavigationButton activeButton) {
        try {
            if (searchParentView == null) {
                return;
            }
            boolean wideSearchTab = activeButton == NavigationButton.HOME
                    || activeButton == NavigationButton.SUBSCRIPTIONS
                    || activeButton == NavigationButton.NOTIFICATIONS
                    || WIDE_SEARCHBAR_YOU_TAB_ENABLED && activeButton == NavigationButton.LIBRARY;
            if (!wideSearchTab || NavigationBar.isBackButtonVisible()) {
                restoreStockSearchForGlass(null);
                return;
            }

            if (WIDE_SEARCHBAR_GLASS_ENABLED) {
                View glassSearchBox = glassSearchBoxRef.get();
                if (glassSearchBox == null || !glassSearchBox.isAttachedToWindow()
                        || !glassSearchBox.isShown() || glassSearchBox.getWidth() == 0
                        || glassSearchBox.getRootView() != searchParentView.getRootView()
                        || containsSearchBox(searchParentView, glassSearchBox)) {
                    restoreStockSearchForGlass(null);
                    return;
                }

                // Don't claim a native button another toolbar setting has already hidden.
                if (searchParentView.getVisibility() == View.VISIBLE) {
                    stockSearchHiddenForGlassRef = new WeakReference<>(searchParentView);
                    searchParentView.setVisibility(View.GONE);
                }
            } else {
                searchParentView.setVisibility(View.GONE);
            }
        } catch (Exception ex) {
            Logger.printException(() -> "hideSearchButton failure", ex);
        }
    }

    private static boolean containsSearchBox(View stockSearch, View searchBox) {
        for (ViewParent parent = searchBox.getParent(); parent != null; parent = parent.getParent()) {
            if (parent == stockSearch) {
                return true;
            }
        }
        return false;
    }

    private static void restoreStockSearchForGlass(@Nullable View except) {
        View hiddenSearch = stockSearchHiddenForGlassRef.get();
        if (hiddenSearch != null && hiddenSearch != except) {
            stockSearchHiddenForGlassRef.clear();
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
            wideSearchBox.setPadding(Utils.dipToPixels(12), 0, Utils.dipToPixels(12), 0);
            wideSearchBox.setText(SEARCH_HINT);
            wideSearchBox.setTextSize(16);
            wideSearchBox.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
            wideSearchBox.setSingleLine(true);
            wideSearchBox.setEllipsize(TextUtils.TruncateAt.END);
            wideSearchBox.setFocusable(WIDE_SEARCHBAR_GLASS_ENABLED);
            wideSearchBox.setClickable(true);

            if (WIDE_SEARCHBAR_GLASS_ENABLED) {
                GlassWideSearchBar.style(wideSearchBox);
            } else {
                wideSearchBox.setTextColor(ThemeUtils.adjustColorBrightness(
                        ThemeUtils.getAppForegroundColor(), 1.60f, 0.67f));
                GradientDrawable searchBackground = new GradientDrawable();
                searchBackground.setCornerRadius(Utils.dipToPixels(24));
                searchBackground.setColor(ThemeUtils.getEditTextBackground());
                wideSearchBox.setBackground(searchBackground);
            }

            if (searchIconId == 0) {
                searchIconId = ResourceUtils.getIdentifier("revanced_settings_search_icon",
                        ResourceType.DRAWABLE, wideSearchBox.getContext());
            }
            Drawable searchIcon = searchIconId == 0 ? null : wideSearchBox.getContext().getDrawable(searchIconId);
            if (searchIcon != null) {
                searchIcon = searchIcon.mutate();
                searchIcon.setTint(wideSearchBox.getCurrentTextColor());

                if (WIDE_SEARCHBAR_GLASS_ENABLED) {
                    wideSearchBox.setCompoundDrawablesRelativeWithIntrinsicBounds(null, null, searchIcon, null);
                } else if (rightToLeftLocale) {
                    wideSearchBox.setCompoundDrawablesWithIntrinsicBounds(null, null, searchIcon, null);
                } else {
                    wideSearchBox.setCompoundDrawablesWithIntrinsicBounds(searchIcon, null, null, null);
                }
                wideSearchBox.setCompoundDrawablePadding(Utils.dipToPixels(8));
            }

            View logoView = toolbarViewGroup.findViewById(ID_YOUTUBE_LOGO);
            final int sideMargin = Utils.dipToPixels(10);
            final int searchBarHeight = Utils.dipToPixels(WIDE_SEARCHBAR_GLASS_ENABLED ? 48 : 32);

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

            wideSearchBox.setOnClickListener(WideSearchBarPatch::openSearch);

            int targetIndex = toolbarViewGroup.getChildCount();
            if (logoView != null) {
                final int logoIndex = toolbarViewGroup.indexOfChild(logoView);
                if (logoIndex >= 0) {
                    targetIndex = logoIndex + 1;
                }
            }

            toolbarViewGroup.addView(wideSearchBox, targetIndex);
            if (WIDE_SEARCHBAR_GLASS_ENABLED) {
                trackGlassSearchBox(wideSearchBox);
            }
            if (!WIDE_SEARCHBAR_WITH_HEADER_ENABLED && logoView != null) {
                logoView.setVisibility(View.GONE);
            }
        } catch (Exception ex) {
            Logger.printException(() -> "initializeContainer failure", ex);
        }
    }

    private static void trackGlassSearchBox(View searchBox) {
        // The toolbar button hook can run before the wide search box attaches and gets its size.
        searchBox.addOnLayoutChangeListener((view, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) ->
                onGlassSearchBoxReady(view));
        searchBox.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View view) {
                if (view.isLaidOut()) {
                    onGlassSearchBoxReady(view);
                }
            }

            @Override
            public void onViewDetachedFromWindow(View view) {
                if (glassSearchBoxRef.get() == view) {
                    glassSearchBoxRef.clear();
                    restoreStockSearchForGlass(null);
                }
            }
        });
    }

    private static void onGlassSearchBoxReady(View searchBox) {
        if (glassSearchBoxRef.get() != searchBox) {
            glassSearchBoxRef = new WeakReference<>(searchBox);
        }
        View searchParent = searchButtonViewParentRef.get();
        if (searchParent != null) {
            hideSearchButton(searchParent, NavigationButton.getSelectedNavigationButton());
        }
    }

    private static void openSearch(View searchBox) {
        View searchButton = searchButtonViewRef.get();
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
