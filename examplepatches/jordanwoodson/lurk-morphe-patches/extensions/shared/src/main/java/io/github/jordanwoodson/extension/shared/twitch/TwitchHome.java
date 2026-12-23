package io.github.jordanwoodson.extension.shared.twitch;

import android.view.View;

import io.github.jordanwoodson.extension.shared.settings.Settings;

/**
 * Hide Home's tab row: the Following, Live and Clips tabs above Home's pages. The pages stay, so a swipe still
 * changes between them.
 *
 * Native Home shows its row only while it has more than one tab, so there only "Always" changes something. React
 * Native Home always draws the row; an edit of the bundle leaves it out (TwitchBundle asks here which one to load).
 */
@SuppressWarnings("unused")
public final class TwitchHome {
    static final String TAB_ROW = "hide_home_tabs";
    private static final int ONE_LEFT = 1;
    private static final int ALWAYS = 2;

    private TwitchHome() {
    }

    /** Injection point: native Home shows or hides its tab row, in place of View.setVisibility. */
    public static void showTabs(View row, int visibility) {
        row.setVisibility(Settings.getInt(TAB_ROW) == ALWAYS ? View.GONE : visibility);
    }

    /**
     * Whether React Native Home is loaded without its tab row. Its tabs are Following, Live and Clips, less the ones
     * the bundle is loaded without, so what is left is known when the app starts.
     */
    static boolean withoutTabRow() {
        int choice = Settings.getInt(TAB_ROW);
        return choice == ALWAYS
                || choice == ONE_LEFT && Settings.isEnabled("hide_clips") && Settings.isEnabled("hide_home_live");
    }
}
