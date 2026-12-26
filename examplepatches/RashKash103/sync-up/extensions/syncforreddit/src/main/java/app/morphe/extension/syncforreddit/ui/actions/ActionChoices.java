package app.morphe.extension.syncforreddit.ui.actions;

import android.content.Context;
import android.graphics.drawable.Drawable;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

import app.morphe.extension.shared.Logger;

/**
 * Every action a button of ours can be given, Sync's and ours, with the name and icon Sync's
 * own actions sheet gives each. The same list the settings offered when each button had a row
 * of its own, so nothing that could be chosen before is missing now.
 */
public final class ActionChoices {
    private ActionChoices() {}

    /**
     * Sync's own, in the order its actions sheet numbers them. Sort (14) is left out: it has a
     * name and an icon and is never carried out, so a button given it did nothing.
     */
    private static final int[] SYNCS = {
            1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24,
    };

    /** Every action, Sync's first and then ours. */
    public static List<Integer> all() {
        List<Integer> all = new ArrayList<>();
        for (int action : SYNCS) all.add(action);
        all.add(SyncUpActions.REPORT_A_PROBLEM);
        all.add(SyncUpActions.SORT_POSTS);
        all.add(SyncUpActions.MORE_ACTIONS);
        all.add(SyncUpActions.HIDE_READ);
        return all;
    }

    /** @return Whether this number is one a button can be given. */
    public static boolean known(int action) {
        return all().contains(action);
    }

    /** What the action is called, on one line. */
    public static String nameOf(int action) {
        try {
            String name = t7.b.h(action);
            if (name != null) return name.replace('\n', ' ');
        } catch (Throwable ex) {
            Logger.printInfo(() -> "actions: no name for " + action + ": " + ex);
        }
        return "Action " + action;
    }

    /** What the action is drawn with, or nothing. */
    @Nullable
    public static Drawable iconOf(Context context, int action) {
        try {
            int id = t7.b.d(action);
            return id == 0 ? null : context.getDrawable(id).mutate();
        } catch (Throwable ex) {
            return null;
        }
    }
}
