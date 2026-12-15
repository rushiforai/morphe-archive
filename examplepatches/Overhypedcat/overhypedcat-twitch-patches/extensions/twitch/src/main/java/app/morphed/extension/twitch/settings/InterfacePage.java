package app.morphed.extension.twitch.settings;

import android.app.Activity;
import android.widget.LinearLayout;

import java.lang.ref.WeakReference;

/** Changes to Twitch's own screens, each off until switched on: what's hidden, and the page the app opens on. */
public final class InterfacePage {
    /** The rows, in the order shown: each switch's setting, its title, and what it does. */
    static final String[][] ROWS = {
            {PatchSettings.HIDE_STORIES, "Hide stories", "Removes the row of stories at the top of Home."},
            {PatchSettings.OPEN_FOLLOWING, "Open on Following", "Home opens on the Following tab when the app starts."},
            {PatchSettings.HIDE_PLAYER_GIFTS, "Hide gift and subscribe beside full screen chat",
                    "Removes the Gift a Sub and Subscribe buttons over the video when chat sits beside it in full screen."},
            {PatchSettings.HIDE_CHAT_TOP, "Hide banners above chat",
                    "Removes top gifters, the hype train, predictions, polls and the pinned message above chat."},
            {PatchSettings.HIDE_CELEBRATIONS, "Hide on-screen celebrations",
                    "Removes celebration animations over the stream and the effects on power-up messages in chat."},
            {PatchSettings.HIDE_CHAT_MODE_MESSAGE, "Hide chat mode messages",
                    "Removes the message that names the chat layout when a double tap on the stream switches it."},
    };

    private static WeakReference<SettingsPage> open = new WeakReference<>(null);

    private InterfacePage() {
    }

    public static void show(Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        SettingsPage shown = open.get();
        if (shown != null && shown.dialog.isShowing()) return; // (a second tap while it opens: one page)
        SettingsPage page = new SettingsPage(activity, "Interface");
        LinearLayout card = page.card(activity);
        for (int i = 0; i < ROWS.length; i++) {
            if (i > 0) card.addView(page.divider(activity));
            android.widget.TextView what = PlayerOptionsSection.status(activity, page.theme);
            what.setMaxLines(Integer.MAX_VALUE); // (said in full: the page scrolls)
            PlayerOptionsSection.show(what, ROWS[i][2], false, page.theme);
            card.addView(PlayerOptionsSection.row(activity, page.theme, page.theme.dp(16), ROWS[i][1], ROWS[i][0],
                    what, null));
        }
        page.body.addView(card);
        page.dialog.setOnDismissListener(d -> {
            open = new WeakReference<>(null);
            app.morphed.extension.twitch.ui.InterfacePrelude.applyChanges(); // (what's left out before layout: Twitch's screens restart)
            app.morphed.extension.twitch.ui.Screens.refreshSettingsRows(); // (its row says how many are on)
        });
        open = new WeakReference<>(page);
        page.dialog.show();
    }

    /** The Settings row's second line: how many of the changes are on. */
    static String summary() {
        String problem = app.morphed.extension.twitch.ui.InterfacePrelude.problem();
        if (problem != null) return "Couldn't be applied: " + problem;
        int on = 0;
        for (String[] row : ROWS) {
            if (PatchSettings.get(row[0])) on++;
        }
        return on == 0 ? "All off" : on + " of " + ROWS.length + " on";
    }
}
