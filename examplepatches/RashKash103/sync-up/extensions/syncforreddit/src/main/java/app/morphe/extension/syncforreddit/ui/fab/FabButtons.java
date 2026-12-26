package app.morphe.extension.syncforreddit.ui.fab;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import android.text.TextUtils;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.syncforreddit.settings.ButtonsEditor;
import app.morphe.extension.syncforreddit.settings.SyncUpSettings;
import app.morphe.extension.syncforreddit.ui.actions.ActionChoices;

/**
 * The floating button's actions, as one list: the first is what the button itself does, and
 * the rest stand beside it, nearest first. With nothing in the list there is no button.
 *
 * <p>What the button itself does is Sync's own setting, {@code main_fab_action}, and whether
 * there is a button at all is Sync's {@code main_fab_display}. Both are still written, and still
 * read, so Sync draws its button as it always has and a backup restores either way. Their rows
 * are hidden where they stand rather than taken out, since Sync looks them up by name.
 *
 * <p>They are kept where they always were, one setting per place, so an older build reads the
 * first three of a newer build's five and a backup made by either restores into the other.
 * The editor writes the places in order and empties the rest.
 *
 * <p>Only the first three places existed before, so a writer that knows nothing of the last two
 * — Sync's restore of an older backup, or an older build of this — leaves whatever the last two
 * held standing beside actions it never chose. What this last wrote into the first three is
 * noted beside them, and where the first three no longer say that, something else has written
 * them and the last two are let go of.
 */
public final class FabButtons {
    private FabButtons() {}

    /** How many actions can stand beside the button. */
    public static final int MOST = 5;

    /** How many places an older build knew. */
    private static final int OLDER = 3;

    static final String SLOT = "sync_up_fab_slot_";

    /** The row, which holds no setting of its own. */
    static final String ROW = "sync_up_fab_buttons";

    /** Sync's own settings for the button: whether it is shown, and what it does. */
    private static final String SHOWN = "main_fab_display";
    private static final String MAIN = "main_fab_action";

    /**
     * Sync's own three things for the button, before the actions: Submit, Hide read, and More
     * actions, at 0, 1, and 2 in its setting, and the actions after them in the order
     * {@link ActionChoices#all()} lists them. All three are offered as actions, which are the same
     * things, and written back as Sync's own where they stand first, so Sync draws its button as
     * it always has, long press and all.
     */
    private static final int OURS_START_AT = 3;
    private static final String HIDE_READ =
            Integer.toString(app.morphe.extension.syncforreddit.ui.actions.SyncUpActions.HIDE_READ);
    private static final String MORE_ACTIONS =
            Integer.toString(app.morphe.extension.syncforreddit.ui.actions.SyncUpActions.MORE_ACTIONS);
    private static final int SUBMIT = 3;

    /** The first three places as this last wrote them. */
    private static final String WRITTEN = "sync_up_fab_slots_written";

    private static final int NOTHING = -1;

    /** The actions chosen, in the order their places are set in, each once. */
    public static List<Integer> chosen() {
        List<Integer> actions = new ArrayList<>();
        try {
            int most = MOST;
            SharedPreferences store = SyncUpSettings.store();
            if (store != null && store.contains(WRITTEN)
                    && !firstThree().equals(store.getString(WRITTEN, ""))) {
                // Written by something that only knows three places. The last two go, so the
                // button carries what that writer chose and nothing left from before it.
                store.edit()
                        .putString(SLOT + 4, Integer.toString(NOTHING))
                        .putString(SLOT + 5, Integer.toString(NOTHING))
                        .putString(WRITTEN, firstThree())
                        .apply();
                Logger.printInfo(() -> "fab: the first three places were written elsewhere, "
                        + "so the last two are emptied");
                most = OLDER;
            }
            for (int slot = 1; slot <= most; slot++) {
                int action = SyncUpSettings.number(SLOT + slot, NOTHING);
                if (action == NOTHING || actions.contains(action)) continue;
                actions.add(action);
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "fab: could not read the extra actions: " + ex);
        }
        return actions;
    }

    private static String firstThree() {
        StringBuilder said = new StringBuilder();
        for (int slot = 1; slot <= OLDER; slot++) {
            if (slot > 1) said.append(',');
            said.append(SyncUpSettings.number(SLOT + slot, NOTHING));
        }
        return said.toString();
    }

    /** What the button itself does, as a key of the list, or null where it does nothing known. */
    @Nullable
    private static String mainKey() {
        int held = SyncUpSettings.number(MAIN, 2);
        if (held == 0) return Integer.toString(SUBMIT);
        if (held == 1) return HIDE_READ;
        if (held == 2) return MORE_ACTIONS;
        List<Integer> all = ActionChoices.all();
        int at = held - OURS_START_AT;
        return at >= 0 && at < all.size() ? Integer.toString(all.get(at)) : MORE_ACTIONS;
    }

    /**
     * @return The action Sync's setting for the button gives it, or -1 where it is one of Sync's
     *         own three, which Sync carries out itself.
     */
    public static int mainAction() {
        int held = SyncUpSettings.number(MAIN, 2);
        List<Integer> all = ActionChoices.all();
        int at = held - OURS_START_AT;
        return at >= 0 && at < all.size() ? all.get(at) : NOTHING;
    }

    /** The whole list: the button's own first, then the actions beside it. Empty with no button. */
    private static List<String> buttons() {
        List<String> buttons = new ArrayList<>();
        if (!SyncUpSettings.flag(SHOWN, true)) return buttons;
        String main = mainKey();
        if (main != null) buttons.add(main);
        for (int action : chosen()) {
            String key = Integer.toString(action);
            if (!buttons.contains(key)) buttons.add(key);
        }
        return buttons;
    }

    /** Wires the row as a settings screen loads, where the screen holds it. */
    public static void settle(pa.d screen) {
        try {
            androidx.preference.Preference row = screen.y(ROW);
            if (row == null) return;
            row.D0(summary());
            row.A0(tapped -> {
                Activity activity = activityOf(tapped.k());
                if (activity != null) edit(activity, tapped);
                return true;
            });
        } catch (Throwable ex) {
            Logger.printInfo(() -> "fab: could not settle the extra actions' row: " + ex);
        }
    }

    private static String summary() {
        List<String> buttons = buttons();
        if (buttons.isEmpty()) return "None, so there is no floating button";
        List<String> names = new ArrayList<>();
        for (String key : buttons.subList(1, buttons.size())) names.add(nameOf(key));
        return nameOf(buttons.get(0)) + (names.isEmpty() ? ""
                : ", with " + TextUtils.join(", ", names) + " beside it");
    }

    private static String nameOf(String key) {
        if (HIDE_READ.equals(key)) return "Hide read";
        if (MORE_ACTIONS.equals(key)) return "More actions";
        try {
            return ActionChoices.nameOf(Integer.parseInt(key));
        } catch (NumberFormatException ex) {
            return key;
        }
    }

    private static void edit(Activity activity, androidx.preference.Preference row) {
        List<ButtonsEditor.Choice> all = new ArrayList<>();
        for (int action : ActionChoices.all()) {
            all.add(new ButtonsEditor.Choice(Integer.toString(action),
                    ActionChoices.nameOf(action), ActionChoices.iconOf(activity, action)));
        }
        app.morphe.extension.syncforreddit.ui.nav.Ends.Said ends =
                app.morphe.extension.syncforreddit.ui.nav.Ends.floatingButton(activity);
        ButtonsEditor.show(activity, new ButtonsEditor.Spec()
                        .title("Floating button")
                        .note("Drag one by its handle, and turn one on or off with its switch. "
                                + "Turn them all off and there is no button.")
                        .ends(ends.first, ends.last)
                        .most(MOST + 1, "The button holds itself and five more"),
                all, buttons(), java.util.Collections.singletonList(MORE_ACTIONS), chosen -> {
                    SharedPreferences store = SyncUpSettings.store();
                    if (store == null) return;
                    save(store, chosen);
                    row.D0(summary());
                });
    }

    /** Writes the list: the first as Sync's own setting for the button, the rest as places. */
    private static void save(SharedPreferences store, List<String> chosen) {
        List<String> list = new ArrayList<>(chosen);

        SharedPreferences.Editor edit = store.edit();
        if (list.isEmpty()) {
            // No button. What it did and what stood beside it are kept, for when one is turned
            // on again; only Sync's own switch for the button is turned off.
            edit.putBoolean(SHOWN, false).apply();
            return;
        }
        edit.putBoolean(SHOWN, true);
        String first = list.get(0);
        int main;
        if (MORE_ACTIONS.equals(first)) main = 2;
        else if (HIDE_READ.equals(first)) main = 1;
        else if (Integer.toString(SUBMIT).equals(first)) main = 0;
        else main = OURS_START_AT + ActionChoices.all().indexOf(Integer.parseInt(first));
        edit.putString(MAIN, Integer.toString(main));
        List<String> beside = list.subList(1, list.size());
        for (int slot = 1; slot <= MOST; slot++) {
            edit.putString(SLOT + slot, slot <= beside.size() ? beside.get(slot - 1)
                    : Integer.toString(NOTHING));
        }
        edit.apply();
        store.edit().putString(WRITTEN, firstThree()).apply();
    }

    @Nullable
    private static Activity activityOf(Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) return (Activity) context;
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
    }
}
