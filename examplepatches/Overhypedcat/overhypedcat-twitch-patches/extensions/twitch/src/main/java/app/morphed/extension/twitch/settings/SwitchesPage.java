package app.morphed.extension.twitch.settings;

import android.app.Activity;
import android.widget.LinearLayout;

import java.lang.ref.WeakReference;

/** A page of the Patch settings group that is a card of switches, each with a line saying what it does. */
final class SwitchesPage {
    private final String title;
    /** The rows, in the order shown: each switch's setting, its title, and what it does. */
    final String[][] rows;
    private WeakReference<SettingsPage> open = new WeakReference<>(null);

    SwitchesPage(String title, String[][] rows) {
        this.title = title;
        this.rows = rows;
    }

    void show(Activity activity, Runnable closed) {
        if (activity == null || activity.isFinishing()) return;
        SettingsPage shown = open.get();
        if (shown != null && shown.dialog.isShowing()) return; // (a second tap while it opens: one page)
        SettingsPage page = new SettingsPage(activity, title);
        LinearLayout card = page.card(activity);
        for (int i = 0; i < rows.length; i++) {
            if (i > 0) card.addView(page.divider(activity));
            android.widget.TextView what = PlayerOptionsSection.status(activity, page.theme);
            what.setMaxLines(Integer.MAX_VALUE); // (said in full: the page scrolls)
            PlayerOptionsSection.show(what, rows[i][2], false, page.theme);
            card.addView(PlayerOptionsSection.row(activity, page.theme, page.theme.dp(16), rows[i][1], rows[i][0],
                    what, null));
        }
        page.body.addView(card);
        page.dialog.setOnDismissListener(d -> {
            open = new WeakReference<>(null);
            if (closed != null) closed.run();
            app.morphed.extension.twitch.ui.Screens.refreshSettingsRows(); // (its row says how many are on)
        });
        open = new WeakReference<>(page);
        page.dialog.show();
    }

    /** The Settings row's second line: what went wrong, or how many of the switches are on. */
    String summary(String problem) {
        if (problem != null) return "Couldn't be applied: " + problem;
        int on = 0;
        for (String[] row : rows) {
            if (PatchSettings.get(row[0])) on++;
        }
        return on == 0 ? "All off" : on + " of " + rows.length + " on";
    }
}
