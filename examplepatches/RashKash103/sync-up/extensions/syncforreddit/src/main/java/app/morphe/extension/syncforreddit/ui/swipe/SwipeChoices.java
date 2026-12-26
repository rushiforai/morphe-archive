package app.morphe.extension.syncforreddit.ui.swipe;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import android.graphics.drawable.Drawable;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.syncforreddit.settings.ButtonsEditor;
import app.morphe.extension.syncforreddit.settings.SyncUpSettings;

/**
 * Choosing the three actions a long swipe on a post or a comment steps through, in one sheet.
 *
 * <p>Sync asks for them as three separate lists, first, second, and third, each offering every
 * action. The sheet writes those same three settings, as the same values, so what it chooses is
 * exactly what Sync's lists would have chosen and travels in a backup the same way; it only
 * makes the three one choice, in order, with each action chosen once.
 */
public final class SwipeChoices {
    private SwipeChoices() {}

    public static final String POSTS_ROW = "sync_up_post_swipe_rows";
    public static final String COMMENTS_ROW = "sync_up_comment_swipe_rows";

    /** One of the two: the settings Sync keeps, what each value is, and its defaults. */
    private static final class Kind {
        final String title;
        final String[] keys;
        final String[] names;
        final String[] icons;
        final String[] defaults;

        Kind(String title, String prefix, String[] names, String[] icons, String[] defaults) {
            this.title = title;
            this.keys = new String[] {prefix + "_first", prefix + "_second", prefix + "_third"};
            this.names = names;
            this.icons = icons;
            this.defaults = defaults;
        }
    }

    private static final Kind POSTS = new Kind("Post swipe actions", "post_navigation",
            new String[] {"Upvote", "Downvote", "Save", "Profile", "Share", "Hide",
                    "Mark as read"},
            new String[] {"ic_arrow_upward_white_24dp", "ic_arrow_downward_white_24dp",
                    "outline_bookmark_border_24", "outline_account_circle_24", "outline_share_24",
                    "ic_close_white_24dp", "outline_check_24"},
            new String[] {"0", "1", "5"});

    private static final Kind COMMENTS = new Kind("Comment swipe actions", "comment_navigation",
            new String[] {"Reply", "Upvote", "Downvote", "Save", "Profile", "Share"},
            new String[] {"outline_reply", "ic_arrow_upward_white_24dp",
                    "ic_arrow_downward_white_24dp", "outline_bookmark_border_24",
                    "outline_account_circle_24", "outline_share_24"},
            new String[] {"1", "3", "0"});

    public static boolean isPatchIncluded() {
        return false;
    }

    /** Wires the two rows that open the sheet, where a settings screen holds them. */
    public static void settle(pa.d screen) {
        if (!isPatchIncluded()) return;
        wire(screen, POSTS_ROW, POSTS);
        wire(screen, COMMENTS_ROW, COMMENTS);
    }

    private static void wire(pa.d screen, String key, Kind kind) {
        try {
            androidx.preference.Preference row = screen.y(key);
            if (row == null) return;
            row.D0(summary(kind));
            row.A0(tapped -> {
                Activity activity = activityOf(tapped.k());
                if (activity != null) edit(activity, kind, tapped);
                return true;
            });
        } catch (Throwable ex) {
            Logger.printInfo(() -> "swipe actions: could not settle a row: " + ex);
        }
    }

    /** The three chosen now, as values, in order; any that is unreadable is its default. */
    private static List<String> chosen(Kind kind) {
        SharedPreferences store = SyncUpSettings.store();
        List<String> values = new ArrayList<>();
        for (int at = 0; at < kind.keys.length; at++) {
            String value = kind.defaults[at];
            try {
                if (store != null) value = store.getString(kind.keys[at], value);
            } catch (Throwable ignored) {
                // Its default.
            }
            if (value == null || !isValue(kind, value) || values.contains(value)) {
                value = firstFree(kind, values);
            }
            values.add(value);
        }
        return values;
    }

    private static boolean isValue(Kind kind, String value) {
        try {
            int index = Integer.parseInt(value);
            return index >= 0 && index < kind.names.length;
        } catch (NumberFormatException ex) {
            return false;
        }
    }

    private static String firstFree(Kind kind, List<String> taken) {
        for (int at = 0; at < kind.names.length; at++) {
            if (!taken.contains(String.valueOf(at))) return String.valueOf(at);
        }
        return "0";
    }

    private static String summary(Kind kind) {
        List<String> values = chosen(kind);
        StringBuilder said = new StringBuilder();
        for (String value : values) {
            if (said.length() > 0) said.append(", then ");
            said.append(kind.names[Integer.parseInt(value)]);
        }
        return said.toString();
    }

    private static void edit(Activity activity, Kind kind, androidx.preference.Preference row) {
        List<ButtonsEditor.Choice> all = new ArrayList<>();
        for (int at = 0; at < kind.names.length; at++) {
            all.add(new ButtonsEditor.Choice(String.valueOf(at), kind.names[at],
                    iconOf(activity, kind.icons[at])));
        }
        List<String> defaults = new ArrayList<>();
        for (String value : kind.defaults) defaults.add(value);
        ButtonsEditor.show(activity, new ButtonsEditor.Spec()
                        .title(kind.title)
                        .note("A long swipe steps through three actions. Drag one by its handle "
                                + "to change the order, and turn one off to make room for "
                                + "another. Fewer than three are made up from the rest.")
                        .ends("First", "Third")
                        .most(3, "A swipe steps through three"),
                all, chosen(kind), defaults, chosenNow -> {
                    List<String> picked = new ArrayList<>(chosenNow);
                    while (picked.size() < 3) picked.add(firstFree(kind, picked));
                    SharedPreferences store = SyncUpSettings.store();
                    if (store == null) return;
                    SharedPreferences.Editor edit = store.edit();
                    for (int at = 0; at < 3; at++) edit.putString(kind.keys[at], picked.get(at));
                    edit.apply();
                    row.D0(summary(kind));
                });
    }

    @Nullable
    private static Drawable iconOf(Context context, String name) {
        try {
            int id = context.getResources().getIdentifier(name, "drawable",
                    context.getPackageName());
            return id == 0 ? null : context.getDrawable(id).mutate();
        } catch (Throwable ex) {
            return null;
        }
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
