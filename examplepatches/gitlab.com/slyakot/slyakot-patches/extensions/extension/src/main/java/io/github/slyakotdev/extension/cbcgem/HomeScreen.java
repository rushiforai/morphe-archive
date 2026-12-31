package io.github.slyakotdev.extension.cbcgem;

import android.app.Activity;
import android.content.Intent;
import android.content.res.Resources;
import android.view.View;
import android.view.ViewGroup;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Leaves out the parts of the CBC Gem home screen that the user hid, and can open the app on My Gem. */
@SuppressWarnings("unused")
public final class HomeScreen {
    private static boolean startPageOpened;

    /** The latest call that filled the home screen, kept so a changed choice shows straight away. */
    private static WeakReference<Object> adapter = new WeakReference<>(null);
    private static List<?> rows = Collections.emptyList();
    private static Object tier;
    private static List<?> scopes;
    private static Object adParameters;
    private static List<?> tvFiltered;

    private HomeScreen() {
    }

    // region Hooks

    /** Replaces the home screen's own call that shows its rows. */
    public static void show(Object newAdapter, List<?> newRows, Object newTier, List<?> newScopes,
                            Object newAdParameters) {
        adapter = new WeakReference<>(newAdapter);
        rows = newRows;
        tier = newTier;
        scopes = newScopes;
        adParameters = newAdParameters;
        submit(newAdapter, filter(newRows), newTier, newScopes, newAdParameters);
    }

    /** The TV home screen is about to show these rows. It asks again each time the user returns to it. */
    public static List<?> tvRows(List<?> newRows, View page) {
        if (newRows == tvFiltered) {
            // The app's coroutine carries on after a pause, with the rows it already got from here.
            return newRows;
        }
        rows = newRows;
        tvFiltered = filter(newRows);
        PlayerHooks.guard("home position", () -> leaveRoomForMenu(page));
        return tvFiltered;
    }

    /** The menu lies over the top of the carousel. Without it, the first row has to start below the menu. */
    private static void leaveRoomForMenu(View page) {
        boolean startsWithCarousel = !tvFiltered.isEmpty() && isCarousel(tvFiltered.get(0));
        Resources resources = page.getResources();
        String app = page.getContext().getPackageName();
        View list = page.findViewById(resources.getIdentifier("container_list", "id", app));
        // The app's own distance between the top and a page without a carousel, and some room for the title.
        int menu = resources.getDimensionPixelSize(resources.getIdentifier("my_account_top_margin", "dimen", app))
                + Math.round(12 * resources.getDisplayMetrics().density);
        ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) list.getLayoutParams();
        params.topMargin = startsWithCarousel ? 0 : menu;
        list.setLayoutParams(params);
        // The first row's title is just above the list.
        ((ViewGroup) list).setClipChildren(startsWithCarousel);
        ((ViewGroup) list).setClipToPadding(startsWithCarousel);
        ((ViewGroup) list.getParent()).setClipChildren(startsWithCarousel);
    }

    /** The bottom bar is ready. Links that open a programme keep their own destination. */
    public static void onBottomBar(Activity activity, View bottomBar) {
        PlayerHooks.guard("start page", () -> {
            Intent intent = activity.getIntent();
            if (startPageOpened || (intent != null && intent.getData() != null)
                    || !PatchPreferences.isOn(PatchPreferences.OPEN_MY_GEM)) {
                return;
            }
            bottomBar.post(() -> {
                int id = activity.getResources().getIdentifier("my_app", "id", activity.getPackageName());
                View tab = id == 0 ? null : bottomBar.findViewById(id);
                if (tab != null) {
                    tab.performClick();
                }
            });
        });
        // Also when it is off, so that turning it on does not move the user in the middle of a visit.
        startPageOpened = true;
    }

    // endregion

    /** Shows the rows again after the user changed what to hide. */
    static void refresh() {
        Object current = adapter.get();
        if (current != null) {
            submit(current, filter(rows), tier, scopes, adParameters);
        }
    }

    /** Titles of the rows that CBC currently offers, in order, whether or not they are hidden. */
    static Set<String> titles() {
        Set<String> titles = new LinkedHashSet<>();
        for (Object row : rows) {
            String title = titleOf(row);
            if (title != null) {
                titles.add(title);
            }
        }
        return titles;
    }

    private static List<?> filter(List<?> all) {
        try {
            boolean showCarousel = PatchPreferences.isOn(PatchPreferences.SHOW_CAROUSEL);
            Set<String> hidden = PatchPreferences.hiddenRows();
            List<Object> kept = new ArrayList<>(all.size());
            for (Object row : all) {
                if ((showCarousel || !isCarousel(row)) && !hidden.contains(titleOf(row))) {
                    kept.add(row);
                }
            }
            return kept;
        } catch (RuntimeException e) {
            return all;
        }
    }

    private static String titleOf(Object row) {
        String title = title(row);
        return title == null || title.trim().isEmpty() ? null : title.trim();
    }

    // region Stubs

    /** Body supplied by the patch: the app's own method that shows the rows. */
    private static void submit(Object adapter, List<?> rows, Object tier, List<?> scopes, Object adParameters) {
    }

    /** Body supplied by the patch. */
    private static boolean isCarousel(Object row) {
        return false;
    }

    /** Body supplied by the patch: null for a row without a title, such as an ad. */
    private static String title(Object row) {
        return null;
    }

    // endregion
}
