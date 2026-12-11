/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5697
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavinhoque33, 2026-12-11.
 */

package app.morphe.extension.youtube.patches;

import static app.morphe.extension.shared.utils.StringRef.str;

import android.app.Activity;
import android.graphics.drawable.Drawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.annotation.Nullable;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

import kotlin.Unit;

import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.ResourceUtils;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.utils.ThemeUtils;
import app.morphe.extension.shared.ui.Dim;
import app.morphe.extension.youtube.patches.components.WatchedVideoFilter;
import app.morphe.extension.youtube.patches.components.WatchedVideoFilter.Screen;
import app.morphe.extension.youtube.patches.utils.CastButtonPatch;
import app.morphe.extension.youtube.patches.utils.PatchStatus;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.shared.NavigationBar;
import app.morphe.extension.youtube.shared.PlayerType;
import app.morphe.extension.youtube.shared.SectionList;
import app.morphe.extension.youtube.shared.ShortsPlayerState;

/**
 * Toolbar button that turns "Hide watched videos" on and off, shown on the screens
 * where the videos are filtered.
 */
@SuppressWarnings("unused")
public final class UnwatchedVideosButton {

    private static final String BUTTON_TAG = "morphe_unwatched_videos_button";

    /**
     * Voice search button of the toolbar of the search results.
     */
    private static int voiceSearchId;

    private static int mediaRouteButtonId;

    private static int toolbarId;

    /**
     * Window layout listener that waits for the menu of the search toolbar. Only used on the main thread.
     */
    @Nullable
    private static ViewTreeObserver.OnGlobalLayoutListener searchToolbarWaiter;

    @Nullable
    private static ViewTreeObserver searchToolbarObserver;

    private static boolean searchToolbarLogged;

    /**
     * Buttons that were added. Only used on the main thread.
     */
    private static final Set<View> buttons = Collections.newSetFromMap(new WeakHashMap<>());

    private static boolean listenersRegistered;

    private UnwatchedVideosButton() {
    }

    /**
     * Injection point.
     * Called when the icon of a toolbar menu item is set, which can be before the item is in the toolbar.
     */
    public static void onToolbarIcon(String enumName, View parentView, ImageView imageView) {
        if (!Settings.UNWATCHED_VIDEOS_BUTTON.get()) {
            return;
        }

        try {
            if (!listenersRegistered) {
                listenersRegistered = true;
                NavigationBar.addOnNavigationButtonChangedListener(button -> refresh());
                ShortsPlayerState.getOnChange().addObserver(state -> refreshAfterChange());
                PlayerType.getOnChange().addObserver(type -> refreshAfterChange());
            }

            parentView.post(() -> addBeforeMenuItem(parentView));
        } catch (Exception ex) {
            Logger.printException(() -> "onToolbarIcon failure", ex);
        }
    }

    /**
     * Adds the button before the menu item of the view, if the view is in a toolbar menu item.
     */
    private static void addBeforeMenuItem(View view) {
        try {
            View item = view;
            while (item.getParent() instanceof ViewGroup menu) {
                if (isMenuItem(item)) {
                    addButton(menu, menu.indexOfChild(item), item);
                    return;
                }
                item = menu;
            }
        } catch (Exception ex) {
            Logger.printException(() -> "addBeforeMenuItem failure", ex);
        }
    }

    private static boolean isMenuItem(View view) {
        final int id = view.getId();
        // Generated ids, such as of Litho views, have no resource name.
        return id != View.NO_ID && (id >>> 24) != 0
                && view.getResources().getResourceEntryName(id).startsWith("menu_item_");
    }

    /**
     * The toolbar of the search results has no menu item icons that call {@link #onToolbarIcon},
     * so the button is added after its Cast button,
     * or at the start of the menu next to the search box if the Cast button is hidden.
     * The menu is filled, and the toolbar can be replaced, after the search results are shown,
     * so the window layouts are watched until the button is added or the search results are left.
     */
    private static void addToSearchToolbar() {
        Activity activity = Utils.getActivity();
        if (activity == null) {
            return;
        }

        if (voiceSearchId == 0) {
            voiceSearchId = ResourceUtils.getIdIdentifier("voice_search");
            mediaRouteButtonId = ResourceUtils.getIdIdentifier("media_route_button");
            toolbarId = ResourceUtils.getIdIdentifier("toolbar");
        }

        if (tryAddToSearchToolbar(activity) || searchToolbarWaiter != null) {
            return;
        }

        ViewTreeObserver observer = activity.getWindow().getDecorView().getViewTreeObserver();
        searchToolbarWaiter = () -> {
            try {
                // The screen can change to the search results after the toolbar is shown,
                // so the toolbar is waited for while the search box is shown.
                if (tryAddToSearchToolbar(activity) || (WatchedVideoFilter.getCurrentScreen() != Screen.SEARCH
                        && activity.findViewById(voiceSearchId) == null)) {
                    stopWaitingForSearchToolbar();
                }
            } catch (Exception ex) {
                Logger.printException(() -> "Search toolbar layout failure", ex);
                stopWaitingForSearchToolbar();
            }
        };
        searchToolbarObserver = observer;
        observer.addOnGlobalLayoutListener(searchToolbarWaiter);
    }

    private static void stopWaitingForSearchToolbar() {
        if (searchToolbarObserver != null && searchToolbarObserver.isAlive()) {
            searchToolbarObserver.removeOnGlobalLayoutListener(searchToolbarWaiter);
        }
        searchToolbarObserver = null;
        searchToolbarWaiter = null;
    }

    /**
     * @return If the button is in the toolbar of the search results that is shown now.
     */
    private static boolean tryAddToSearchToolbar(Activity activity) {
        View voiceSearch = activity.findViewById(voiceSearchId);
        ViewGroup toolbar = voiceSearch == null ? null : findToolbar(voiceSearch);
        if (toolbar == null) {
            return false;
        }
        if (addToSearchToolbarMenu(toolbar)) {
            return true;
        }

        if (!searchToolbarLogged) {
            searchToolbarLogged = true;
            Logger.printDebug(() -> "Search toolbar menu is not shown yet: " + describeChildren(toolbar));
        }
        return false;
    }

    private static String describeChildren(ViewGroup group) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0, count = group.getChildCount(); i < count; i++) {
            View child = group.getChildAt(i);
            builder.append(child.getClass().getSimpleName()).append(" visibility=").append(child.getVisibility());
            if (child instanceof ViewGroup childGroup) {
                builder.append(" children=").append(childGroup.getChildCount());
            }
            builder.append("; ");
        }
        return builder.toString();
    }

    /**
     * @return If the button is in the menu of the search toolbar.
     */
    private static boolean addToSearchToolbarMenu(ViewGroup toolbar) {
        View voiceSearch = toolbar.findViewById(voiceSearchId);
        if (voiceSearch == null || voiceSearch.getParent() == null) {
            return false;
        }

        View castButton = toolbar.findViewById(mediaRouteButtonId);
        if (castButton != null && castButton.getParent() instanceof ViewGroup menu) {
            addButton(menu, menu.indexOfChild(castButton) + 1, voiceSearch);
            return true;
        }

        // The Cast button is not in the toolbar when it is hidden, so the button is the first of the menu.
        // When it is shown, the menu is not complete until the Cast button is added.
        if (!CastButtonPatch.showToolbarCastButton() && PatchStatus.ToolBarComponents()) {
            ViewGroup menu = findToolbarMenu(toolbar, voiceSearch);
            if (menu != null) {
                addButton(menu, 0, voiceSearch);
                return true;
            }
        }

        return false;
    }

    /**
     * @return The toolbar that holds the view, or null if the view is not in a toolbar.
     */
    @Nullable
    private static ViewGroup findToolbar(View view) {
        View child = view;
        while (child.getParent() instanceof ViewGroup parent) {
            if (parent.getId() == toolbarId) {
                return parent;
            }
            child = parent;
        }
        return null;
    }

    /**
     * The menu of the toolbar is the only filled view group of the toolbar besides the one of the search box.
     * It is not after the search box in the child order of the toolbar, as the toolbar adds it first.
     *
     * @return The menu of the toolbar, or null if it is not filled yet.
     */
    @Nullable
    private static ViewGroup findToolbarMenu(ViewGroup toolbar, View voiceSearch) {
        for (int i = 0, count = toolbar.getChildCount(); i < count; i++) {
            if (toolbar.getChildAt(i) instanceof ViewGroup menu && menu.getVisibility() == View.VISIBLE
                    && menu.getChildCount() > 0 && !isAncestor(menu, voiceSearch)) {
                return menu;
            }
        }
        return null;
    }

    private static boolean isAncestor(ViewGroup group, View view) {
        for (ViewParent parent = view.getParent(); parent != null; parent = parent.getParent()) {
            if (parent == group) {
                return true;
            }
        }
        return false;
    }

    /**
     * @param sizeTemplate View whose layout parameters are copied, so the button has the height of the others.
     */
    private static void addButton(ViewGroup menu, int index, View sizeTemplate) {
        FrameLayout button = menu.findViewWithTag(BUTTON_TAG);
        if (button == null) {
            Drawable drawable = ResourceUtils.getDrawable("morphe_unwatched_videos_button");
            if (drawable == null) {
                return;
            }
            drawable.setTint(ThemeUtils.getAppForegroundColor());

            ImageView icon = new ImageView(menu.getContext());
            icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
            icon.setImageDrawable(drawable);

            button = new FrameLayout(menu.getContext());
            button.setTag(BUTTON_TAG);
            button.setClickable(true);
            button.setFocusable(true);
            button.setOnClickListener(UnwatchedVideosButton::toggle);
            button.addView(icon, new FrameLayout.LayoutParams(Dim.dp24, Dim.dp24, Gravity.CENTER));

            menu.addView(button, index, createLayoutParams(sizeTemplate.getLayoutParams()));
            buttons.add(button);
        }

        update(button);
    }

    private static ViewGroup.LayoutParams createLayoutParams(@Nullable ViewGroup.LayoutParams template) {
        if (template instanceof LinearLayout.LayoutParams linear) {
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(linear);
            params.width = Dim.dp48;
            params.weight = 0;
            if (params.height <= 0) {
                params.height = Dim.dp48;
            }
            return params;
        }

        return new ViewGroup.LayoutParams(Dim.dp48, Dim.dp48);
    }

    private static Unit refreshAfterChange() {
        refresh();
        return Unit.INSTANCE;
    }

    /**
     * Updates the buttons after the shown screen or the setting changed.
     */
    public static void refresh() {
        if (!Settings.UNWATCHED_VIDEOS_BUTTON.get()) {
            return;
        }

        Utils.runOnMainThread(() -> {
            try {
                if (WatchedVideoFilter.getCurrentScreen() == Screen.SEARCH) {
                    addToSearchToolbar();
                }

                for (View button : buttons) {
                    update(button);
                }
                UnwatchedChannelButton.refresh();
            } catch (Exception ex) {
                Logger.printException(() -> "refresh failure", ex);
            }
        });
    }

    private static void update(View button) {
        final boolean active = Settings.HIDE_WATCHED_VIDEOS.get();
        // On a channel page that has the "Unwatched" chip, the chip is used instead.
        final boolean show = WatchedVideoFilter.isEnabledOn(WatchedVideoFilter.getCurrentScreen())
                && !UnwatchedChannelButton.isChipShown();

        button.setVisibility(show ? View.VISIBLE : View.GONE);
        button.setSelected(active);
        button.setAlpha(active ? 1 : 0.5f);
        button.setContentDescription(str(active
                ? "morphe_unwatched_videos_show_all"
                : "morphe_unwatched_videos_show_unwatched"));
    }

    /**
     * Turns the filter on or off, and reloads the list of the screen so the videos are filtered again.
     */
    static void toggle(View button) {
        try {
            Settings.HIDE_WATCHED_VIDEOS.save(!Settings.HIDE_WATCHED_VIDEOS.get());
            refresh();

            // The list is loaded again, so the videos are filtered again.
            if (!SectionList.refreshClosest(button)) {
                Utils.showToastLong(str("morphe_unwatched_videos_refresh"));
            }
        } catch (Exception ex) {
            Logger.printException(() -> "toggle failure", ex);
        }
    }
}
