package app.morphe.extension.syncforreddit.ui.nav;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import android.graphics.drawable.Drawable;
import android.text.TextUtils;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.syncforreddit.settings.ButtonsEditor;
import app.morphe.extension.syncforreddit.settings.SyncUpSettings;
import app.morphe.extension.syncforreddit.ui.actions.ActionChoices;
import app.morphe.extension.syncforreddit.ui.feedback.record.OnScreen;

/**
 * What the bottom bar and the side bar show, and in what order.
 *
 * <p>Each bar is a list of buttons in order. A button is one of Sync's own destinations —
 * Posts, Actions, Explore, Inbox, and on the side bar Settings — written as its name, or one of
 * the actions from Sync's actions sheet, written as its number. The side bar shows the bottom
 * bar's list, the bottom bar's list with more after it, or a list of its own.
 *
 * <p><b>The settings this replaced are still written.</b> Before the lists, each of Sync's four
 * buttons had a setting of its own saying whether it was shown, taken off, or given an action,
 * and a fifth setting gave the one added button an action. Those are worked out from the lists
 * and written whenever the lists change, so an older build, and a backup restored into one,
 * still sees the same buttons, in Sync's order. What was written is noted beside them. Where
 * they no longer say that, something that only knows them — Sync restoring an older backup, or
 * an older build — has written them since, and the lists are worked out again from them. That
 * is also how the lists are first made, from whatever a reader had chosen before.
 */
public final class NavButtons {
    private NavButtons() {}

    static final String POSTS = "posts";
    static final String ACTIONS = "actions";
    static final String EXPLORE = "explore";
    static final String INBOX = "inbox";
    static final String SETTINGS = "settings";

    /** Sync's four, in the order the bottom bar draws them, which is the order older builds kept. */
    private static final String[] SYNCS_FOUR = {POSTS, ACTIONS, EXPLORE, INBOX};

    static final String BAR = "sync_up_nav_buttons";
    static final String RAIL_MODE = "sync_up_nav_rail_mode";
    static final String RAIL_MORE = "sync_up_nav_rail_more";
    static final String RAIL_OWN = "sync_up_nav_rail_buttons";
    static final String RAIL_ROW = "sync_up_nav_rail";
    private static final String WRITTEN = "sync_up_nav_written";

    static final String SAME = "same";
    static final String MORE = "more";
    static final String OWN = "own";

    /** Material's limits: five items on the bottom bar, seven on the side bar. */
    static final int BAR_MOST = 5;
    static final int RAIL_MOST = 7;

    /** The settings older builds kept, one per button, in the order of {@link #SYNCS_FOUR}. */
    private static final String[] OLDER = {
            "sync_up_nav_posts", "sync_up_nav_actions", "sync_up_nav_explore", "sync_up_nav_inbox",
    };
    private static final String OLDER_EXTRA = "sync_up_nav_extra";
    private static final String OLDER_SETTINGS = "sync_up_nav_settings";
    private static final int SHOW = -2;
    private static final int HIDE = -1;

    /** Sync's own switch for its Actions button, which follows the bottom bar's list. */
    private static final String ITS_OWN_ACTIONS = "navigation_bottom_actions";

    /** @return Whether this button is one of Sync's destinations rather than an action. */
    static boolean destination(String button) {
        return POSTS.equals(button) || ACTIONS.equals(button) || EXPLORE.equals(button)
                || INBOX.equals(button) || SETTINGS.equals(button);
    }

    /** @return The action a button carries out, or -1 where it is a destination. */
    static int actionOf(String button) {
        try {
            return destination(button) ? -1 : Integer.parseInt(button);
        } catch (NumberFormatException ex) {
            return -1;
        }
    }

    /** The bottom bar's buttons, in order. Sync's Settings button is never among them. */
    static List<String> bar() {
        settle();
        return parse(SyncUpSettings.word(BAR, ""));
    }

    /** The side bar's buttons, in order. */
    static List<String> rail() {
        List<String> bar = bar();
        String mode = SyncUpSettings.word(RAIL_MODE, MORE);
        if (OWN.equals(mode)) {
            List<String> own = parse(SyncUpSettings.word(RAIL_OWN, ""));
            return own.isEmpty() ? bar : own;
        }
        if (MORE.equals(mode)) {
            List<String> all = new ArrayList<>(bar);
            for (String button : parse(SyncUpSettings.word(RAIL_MORE, SETTINGS))) {
                if (!all.contains(button)) all.add(button);
            }
            return all;
        }
        return bar;
    }

    /** Each known button once, in the order written. */
    private static List<String> parse(String written) {
        List<String> buttons = new ArrayList<>();
        for (String word : written.split(",")) {
            String button = word.trim();
            if (button.isEmpty() || buttons.contains(button)) continue;
            if (destination(button) || ActionChoices.known(actionOf(button))) buttons.add(button);
        }
        return buttons;
    }

    /**
     * Makes the lists from the older settings where there are none yet, or where something
     * that only knows those has changed them, and keeps Sync's own Actions switch saying what
     * the bottom bar's list says.
     */
    private static void settle() {
        SharedPreferences store = SyncUpSettings.store();
        if (store == null) return;
        try {
            String older = olderNow(store);
            boolean had = store.contains(BAR);
            if (!had || !older.equals(store.getString(WRITTEN, null))) {
                List<String> from = fromOlder(store);
                SharedPreferences.Editor edit = store.edit()
                        .putString(BAR, TextUtils.join(",", from))
                        .putString(WRITTEN, older);
                // What wrote those only knew one list, which both bars showed, and whether the
                // side bar had Sync's Settings button after it, which it does until told not to.
                if (number(store, OLDER_SETTINGS, SHOW) == SHOW) {
                    edit.putString(RAIL_MODE, MORE).putString(RAIL_MORE, SETTINGS);
                } else {
                    edit.putString(RAIL_MODE, SAME);
                }
                edit.apply();
                Logger.printInfo(() -> "nav: the bars' buttons " + (had ? "taken again" : "made")
                        + " from the older settings: " + from);
            }
            // A list made by a build that kept no choice for the side bar: whether Sync's Settings
            // button follows the bar is what the older setting for it said.
            if (!store.contains(RAIL_MODE)) {
                SharedPreferences.Editor edit = store.edit();
                if (number(store, OLDER_SETTINGS, SHOW) == SHOW
                        || parse(store.getString(BAR, "")).contains(SETTINGS)) {
                    edit.putString(RAIL_MODE, MORE).putString(RAIL_MORE, SETTINGS);
                } else {
                    edit.putString(RAIL_MODE, SAME);
                }
                edit.apply();
            }
            // Settings was once in the bottom bar's list, marked as the side bar's alone. It is
            // the side bar's to choose, so it is moved there.
            List<String> bar = parse(store.getString(BAR, ""));
            if (bar.remove(SETTINGS)) {
                SharedPreferences.Editor edit = store.edit().putString(BAR, TextUtils.join(",", bar));
                if (SAME.equals(store.getString(RAIL_MODE, MORE))) {
                    edit.putString(RAIL_MODE, MORE).putString(RAIL_MORE, SETTINGS);
                } else if (MORE.equals(store.getString(RAIL_MODE, MORE))) {
                    List<String> more = parse(store.getString(RAIL_MORE, ""));
                    if (!more.contains(SETTINGS)) more.add(0, SETTINGS);
                    edit.putString(RAIL_MORE, TextUtils.join(",", more));
                }
                edit.apply();
            }
            boolean actions = bar.contains(ACTIONS);
            if (store.getBoolean(ITS_OWN_ACTIONS, false) != actions) {
                store.edit().putBoolean(ITS_OWN_ACTIONS, actions).apply();
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "nav: could not settle the bars' buttons: " + ex);
        }
    }

    /** What the older settings say, each read as it was read before the lists, in one string. */
    private static String olderNow(SharedPreferences store) {
        StringBuilder said = new StringBuilder();
        for (int at = 0; at < OLDER.length; at++) {
            said.append(olderValue(store, at)).append(',');
        }
        said.append(number(store, OLDER_EXTRA, HIDE)).append(',');
        said.append(number(store, OLDER_SETTINGS, SHOW));
        return said.toString();
    }

    /**
     * One of the four older settings. Actions was the one with no default of its own: where it
     * had never been written, it followed Sync's own switch.
     */
    private static int olderValue(SharedPreferences store, int at) {
        if (at == 1 && !store.contains(OLDER[at])) {
            return store.getBoolean(ITS_OWN_ACTIONS, false) ? SHOW : HIDE;
        }
        return number(store, OLDER[at], SHOW);
    }

    private static int number(SharedPreferences store, String key, int fallback) {
        try {
            String value = store.getString(key, null);
            return value == null ? fallback : Integer.parseInt(value.trim());
        } catch (Exception ex) {
            return fallback;
        }
    }

    /** The bottom bar's list, as the older settings drew it: Sync's order, the added one last. */
    private static List<String> fromOlder(SharedPreferences store) {
        List<String> buttons = new ArrayList<>();
        for (int at = 0; at < OLDER.length; at++) {
            int chosen = olderValue(store, at);
            String button = chosen == SHOW ? SYNCS_FOUR[at]
                    : chosen >= 0 ? Integer.toString(chosen) : null;
            if (button != null && !buttons.contains(button)) buttons.add(button);
        }
        int extra = number(store, OLDER_EXTRA, HIDE);
        if (extra >= 0 && !buttons.contains(Integer.toString(extra))) {
            buttons.add(Integer.toString(extra));
        }
        return buttons;
    }

    /**
     * Writes the lists, and the older settings worked out from them, with a note of what those
     * were written as.
     *
     * <p>The older settings can only say what each of Sync's four buttons is and what the added
     * one carries, in Sync's order. So the bottom bar's buttons are given to Sync's four the
     * way the bar itself gives them — each destination to its own button, each action to the
     * first button whose destination is not shown, and then to the added one — and the order
     * is lost, which is all an older build can draw anyway.
     */
    private static void write(SharedPreferences store, SharedPreferences.Editor edit,
            List<String> bar) {
        List<String> drawn = new ArrayList<>();
        for (String button : bar) {
            if (SETTINGS.equals(button)) continue;
            if (drawn.size() < BAR_MOST) drawn.add(button);
        }
        int[] values = new int[OLDER.length];
        List<Integer> free = new ArrayList<>();
        for (int at = 0; at < SYNCS_FOUR.length; at++) {
            if (drawn.contains(SYNCS_FOUR[at])) {
                values[at] = SHOW;
            } else {
                values[at] = HIDE;
                free.add(at);
            }
        }
        int extra = HIDE;
        for (String button : drawn) {
            int action = actionOf(button);
            if (action < 0) continue;
            if (!free.isEmpty()) {
                values[free.remove(0)] = action;
            } else if (extra == HIDE) {
                extra = action;
            }
        }
        StringBuilder said = new StringBuilder();
        for (int at = 0; at < OLDER.length; at++) {
            edit.putString(OLDER[at], Integer.toString(values[at]));
            said.append(values[at]).append(',');
        }
        edit.putString(OLDER_EXTRA, Integer.toString(extra));
        said.append(extra).append(',');
        int settings = rail().contains(SETTINGS) ? SHOW : HIDE;
        edit.putString(OLDER_SETTINGS, Integer.toString(settings));
        said.append(settings);
        edit.putString(WRITTEN, said.toString());
        edit.putBoolean(ITS_OWN_ACTIONS, drawn.contains(ACTIONS));
    }

    // ---- The rows and the editors ----

    /** Wires the two rows as a settings screen loads, where the screen holds them. */
    public static void settle(pa.d screen) {
        try {
            androidx.preference.Preference bar = screen.y(BAR);
            if (bar != null) {
                bar.D0(said(bar()));
                bar.A0(tapped -> {
                    Activity activity = activityOf(tapped.k());
                    if (activity != null) editBar(activity, tapped, screen.y(RAIL_ROW));
                    return true;
                });
            }
            androidx.preference.Preference rail = screen.y(RAIL_ROW);
            if (rail != null) {
                rail.D0(railSaid());
                rail.A0(tapped -> {
                    Activity activity = activityOf(tapped.k());
                    if (activity != null) chooseRail(activity, tapped);
                    return true;
                });
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "nav: could not settle the buttons' rows: " + ex);
        }
    }

    private static String said(List<String> buttons) {
        List<String> names = new ArrayList<>();
        for (String button : buttons) names.add(nameOf(button));
        return names.isEmpty() ? "None" : TextUtils.join(", ", names);
    }

    private static String railSaid() {
        String mode = SyncUpSettings.word(RAIL_MODE, MORE);
        if (OWN.equals(mode)) return "Its own: " + said(rail());
        if (MORE.equals(mode)) {
            List<String> more = new ArrayList<>(rail());
            more.removeAll(bar());
            return "The bottom bar's, then " + said(more);
        }
        return "Same as the bottom bar";
    }

    static String nameOf(String button) {
        switch (button) {
            case POSTS: return "Posts";
            case ACTIONS: return "Actions";
            case EXPLORE: return "Explore";
            case INBOX: return "Inbox";
            case SETTINGS: return "Settings";
            default: return ActionChoices.nameOf(actionOf(button));
        }
    }

    /** Every button that could be shown: Sync's destinations, then every action. */
    private static List<ButtonsEditor.Choice> choices(Context context, boolean onTheBar) {
        List<ButtonsEditor.Choice> all = new ArrayList<>();
        for (String button : new String[] {POSTS, ACTIONS, EXPLORE, INBOX, SETTINGS}) {
            // Sync's Settings button is only ever on the side bar, so it is the side bar's to
            // choose. The Settings action is offered on both, with the rest of the actions.
            if (onTheBar && SETTINGS.equals(button)) continue;
            ButtonsEditor.Choice choice = new ButtonsEditor.Choice(button, nameOf(button),
                    destinationIcon(context, button));
            if (INBOX.equals(button)) {
                choice.note("Sync's own tab, shown while signed in");
            } else if (SETTINGS.equals(button)) {
                choice.note("Sync's own button");
            } else if (ACTIONS.equals(button)) {
                choice.note("Sync's own button, opening the actions sheet");
            } else {
                choice.note("Sync's own tab");
            }
            all.add(choice);
        }
        for (int action : ActionChoices.all()) {
            all.add(new ButtonsEditor.Choice(Integer.toString(action), ActionChoices.nameOf(action),
                    ActionChoices.iconOf(context, action)).note("Action"));
        }
        return all;
    }

    @Nullable
    private static Drawable destinationIcon(Context context, String button) {
        String name;
        switch (button) {
            case POSTS: name = "home_icon"; break;
            case ACTIONS: name = "ic_outline_sync_24"; break;
            case EXPLORE: name = "outline_explore_24"; break;
            case INBOX: name = "messaging_icon"; break;
            default: name = "outline_settings_24"; break;
        }
        try {
            int id = context.getResources().getIdentifier(name, "drawable",
                    context.getPackageName());
            return id == 0 ? null : context.getDrawable(id).mutate();
        } catch (Throwable ex) {
            return null;
        }
    }

    private static final List<String> DEFAULTS = Arrays.asList(POSTS, EXPLORE, INBOX);

    private static void editBar(Activity activity, androidx.preference.Preference row,
            @Nullable androidx.preference.Preference railRow) {
        ButtonsEditor.show(activity, new ButtonsEditor.Spec()
                        .title("Bottom bar buttons")
                        .note("Drag a button by its handle, and turn one on or off with its "
                                + "switch. Sync's own tabs open where they always have; an "
                                + "action does what it does in the actions sheet.")
                        .ends(Ends.bottomBar(activity).first, Ends.bottomBar(activity).last)
                        .most(BAR_MOST, "The bar holds five buttons")
                        .least(1),
                choices(activity, true), bar(), DEFAULTS, chosen -> {
                    SharedPreferences store = SyncUpSettings.store();
                    if (store == null) return;
                    SharedPreferences.Editor edit = store.edit();
                    edit.putString(BAR, TextUtils.join(",", chosen));
                    edit.apply();
                    SharedPreferences.Editor older = store.edit();
                    write(store, older, chosen);
                    older.apply();
                    row.D0(said(bar()));
                    if (railRow != null) railRow.D0(railSaid());
                });
    }

    private static void chooseRail(Activity activity, androidx.preference.Preference row) {
        String[] modes = {SAME, MORE, OWN};
        String[] words = {"Same as the bottom bar", "The bottom bar's, and more after them",
                "A list of its own"};
        int at = Arrays.asList(modes).indexOf(SyncUpSettings.word(RAIL_MODE, MORE));
        OnScreen.show(new AlertDialog.Builder(activity)
                .setTitle("Side bar buttons")
                .setSingleChoiceItems(words, Math.max(0, at), (dialog, which) -> {
                    dialog.dismiss();
                    String mode = modes[which];
                    if (SAME.equals(mode)) {
                        save(RAIL_MODE, SAME, row);
                    } else {
                        editRail(activity, row, mode);
                    }
                })
                .setNegativeButton("Cancel", null));
    }

    private static void editRail(Activity activity, androidx.preference.Preference row,
            String mode) {
        List<String> bar = bar();
        boolean more = MORE.equals(mode);
        List<ButtonsEditor.Choice> all = choices(activity, false);
        List<String> shown;
        int most;
        if (more) {
            List<ButtonsEditor.Choice> rest = new ArrayList<>();
            for (ButtonsEditor.Choice choice : all) {
                if (!bar.contains(choiceKey(choice))) rest.add(choice);
            }
            all = rest;
            // What was chosen last time, even where another way has been used since.
            shown = parse(SyncUpSettings.word(RAIL_MORE, SETTINGS));
            shown.removeAll(bar);
            most = Math.max(0, RAIL_MOST - bar.size());
        } else {
            shown = parse(SyncUpSettings.word(RAIL_OWN, ""));
            if (shown.isEmpty()) shown = new ArrayList<>(bar);
            most = RAIL_MOST;
        }
        ButtonsEditor.show(activity, new ButtonsEditor.Spec()
                        .title(more ? "After the bottom bar's buttons" : "Side bar buttons")
                        .note(more
                                ? "The side bar shows the bottom bar's buttons, then these. Drag "
                                        + "a button by its handle, and turn one on or off with "
                                        + "its switch."
                                : "The side bar shows these instead of the bottom bar's. Drag a "
                                        + "button by its handle, and turn one on or off with its "
                                        + "switch.")
                        .ends("Top", "Bottom")
                        .most(most, more ? "The side bar holds seven buttons in all"
                                : "The side bar holds seven buttons")
                        .least(more ? 0 : 1),
                all, shown, more ? Arrays.asList(SETTINGS)
                        : Arrays.asList(POSTS, EXPLORE, INBOX, SETTINGS), chosen -> {
                    SharedPreferences store = SyncUpSettings.store();
                    if (store == null) return;
                    store.edit()
                            .putString(more ? RAIL_MORE : RAIL_OWN, TextUtils.join(",", chosen))
                            .putString(RAIL_MODE, mode)
                            .apply();
                    // Settings on the side bar is one of the older settings too.
                    SharedPreferences.Editor older = store.edit();
                    write(store, older, bar());
                    older.apply();
                    row.D0(railSaid());
                });
    }

    private static String choiceKey(ButtonsEditor.Choice choice) {
        return choice.key();
    }

    private static void save(String key, String value, androidx.preference.Preference row) {
        SharedPreferences store = SyncUpSettings.store();
        if (store == null) return;
        store.edit().putString(key, value).apply();
        SharedPreferences.Editor older = store.edit();
        write(store, older, bar());
        older.apply();
        row.D0(railSaid());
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
