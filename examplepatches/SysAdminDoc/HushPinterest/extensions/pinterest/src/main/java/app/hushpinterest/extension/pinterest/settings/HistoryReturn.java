/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.settings;

import android.app.Activity;
import android.content.Context;
import android.os.Bundle;
import android.os.SystemClock;
import android.preference.Preference;
import android.preference.PreferenceFragment;
import android.view.View;
import android.widget.ListView;

import androidx.annotation.Nullable;

import java.util.List;

import app.hushpinterest.extension.shared.Logger;
import app.hushpinterest.extension.shared.Utils;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;

/**
 * #48: Back from a pin opened out of Your likes and comments or Download history goes back to that
 * list, at the row it was left on. Pinterest shows the pin under the settings screen, so the list
 * and the screen close for it, and Back on the pin used to end on whatever Pinterest had open.
 *
 * <p>One pin is remembered at a time, as the id it was opened by. Pinterest keeps the screens of a
 * tab in a list and takes the last one off for Back, and {@link #closing} runs right before that.
 */
@SuppressWarnings("deprecation") // The settings page is a framework preference fragment.
public final class HistoryReturn {
    /** Which list to open again and where it was, inside the bundle that says where the page was. */
    static final String LIST = "hushpinterest_history_list";
    private static final String ROW = "row";
    private static final String POSITION = "position";
    private static final String OFFSET = "offset";
    /** After this long a pin is where the person is, not a look at something in the list. */
    static final long KEPT_MS = 30 * 60 * 1000L;

    private HistoryReturn() {}

    /** A settings row whose list can open again where it was. */
    interface Listed {
        void reopenAt(Bundle at);
    }

    /** What the rewritten stubs do, which tests stand in for because nothing rewrites them there. */
    interface Host {
        List<?> screens(Object manager);
        String pinOf(Object screen);
    }

    static volatile Host hostForTests;

    private static final class Spot {
        final String family;
        final String pin;
        final Bundle page;
        final long at = SystemClock.elapsedRealtime();

        Spot(String family, String pin, Bundle page) {
            this.family = family;
            this.pin = pin;
            this.page = page;
        }
    }

    /** The pin a list last opened, with where that list was. Null once Back used it or it's void. */
    @Nullable
    private static volatile Spot armed;

    /** Rewritten to answer the screens open in the tab on show, the one on top last. */
    private static List<?> screens(Object manager) { return null; }

    /** Rewritten to answer the id of the pin a screen was opened for, or null when it names none. */
    private static String pinOf(Object screen) { return null; }

    /**
     * Remembers the list behind [row] for Back from [pin], which it just opened. Called while the
     * settings screen over [context] is still up, since that says which page the row was on.
     *
     * @param list where the list was, from {@link #scrollOf}, with whatever else the row needs back.
     */
    static void arm(Context context, PatchFamily.Capability capability, String pin, String row, Bundle list) {
        armed = null;
        try {
            if (pin == null || pin.isEmpty() || !capability.installed()) return;
            Bundle page = SettingsDialog.spotOver(context);
            if (page == null) return;
            list.putString(ROW, row);
            page.putBundle(LIST, list);
            armed = new Spot(capability.family.patchName, pin, page);
        } catch (RuntimeException failure) {
            HookStatus.threw(capability.family.patchName, "remember the list a pin was opened from", failure);
        }
    }

    /** The settings were opened some other way, so Back on a pin is only Back again. */
    static void forget() {
        armed = null;
    }

    /**
     * Called right before Pinterest takes the top screen off for Back, the back arrow or a pin
     * swiped away. When that screen is the pin a list opened, the list comes back.
     */
    public static void closing(Object manager) {
        Spot spot = armed;
        if (spot == null) return;
        try {
            HookStatus.invoked(spot.family);
            if (SystemClock.elapsedRealtime() - spot.at > KEPT_MS) {
                armed = null;
                return;
            }
            Host host = hostForTests;
            List<?> screens = host != null ? host.screens(manager) : screens(manager);
            int top = screens == null ? -1 : screens.size() - 1;
            if (top < 0) return;
            if (!names(host, screens.get(top), spot.pin)) {
                // Another pin opened from this one, or its comments, still has the pin under it.
                // With no such screen the person went somewhere else, and a later visit to the
                // same pin has nothing to do with the list.
                for (int below = 0; below < top; below++) if (names(host, screens.get(below), spot.pin)) return;
                armed = null;
                return;
            }
            // Pinterest's comments are a screen of their own that can name the pin as well.
            if (top > 0 && names(host, screens.get(top - 1), spot.pin)) return;
            armed = null;
            HookStatus.counted(spot.family, "back from a pin to the list");
            // The pin is still on the way out here.
            Utils.runOnMainThread(() -> reopen(spot));
        } catch (Throwable failure) {
            armed = null;
            HookStatus.threw(spot.family, "go back from a pin to the list", failure);
        }
    }

    private static boolean names(@Nullable Host host, Object screen, String pin) {
        return pin.equals(host != null ? host.pinOf(screen) : pinOf(screen));
    }

    private static void reopen(Spot spot) {
        Activity activity = Utils.getActivity();
        if (activity == null || activity.isFinishing()) {
            Logger.printInfo(() -> "No Pinterest screen to put the list back over");
            return;
        }
        SettingsEntry.openAt(activity, spot.page);
    }

    /** Opens the list [spot] names over [page], the settings page that was just put back as it was. */
    static void openList(PreferenceFragment page, Bundle spot) {
        Bundle list = spot.getBundle(LIST);
        if (list == null) return;
        // After this pass the settings screen has its window, so the list's window goes over it.
        Utils.runOnMainThread(() -> {
            if (!page.isAdded()) return;
            Preference row = page.findPreference(list.getString(ROW));
            if (row instanceof Listed) ((Listed) row).reopenAt(list);
        });
    }

    /** Where [list] is scrolled to, for {@link #scrollTo}. */
    static Bundle scrollOf(ListView list) {
        Bundle at = new Bundle();
        View first = list.getChildAt(0);
        at.putInt(POSITION, list.getFirstVisiblePosition());
        at.putInt(OFFSET, first == null ? 0 : first.getTop() - list.getListPaddingTop());
        return at;
    }

    /** Scrolls [list] to where [at] says it was, or as far as it goes when it's shorter now. */
    static void scrollTo(ListView list, Bundle at) {
        int position = Math.min(at.getInt(POSITION), list.getCount() - 1);
        int offset = at.getInt(OFFSET);
        if (position < 0 || (position == 0 && offset >= 0)) return;
        list.setSelectionFromTop(position, offset);
    }
}
