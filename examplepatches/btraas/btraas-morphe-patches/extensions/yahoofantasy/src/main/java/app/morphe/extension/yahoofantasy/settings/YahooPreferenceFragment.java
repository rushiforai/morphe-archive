package app.morphe.extension.yahoofantasy.settings;

import android.content.Context;
import android.os.Bundle;
import android.preference.Preference;
import android.preference.PreferenceCategory;
import android.preference.PreferenceFragment;
import android.preference.PreferenceScreen;
import android.preference.SwitchPreference;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.settings.BooleanSetting;
import app.morphe.extension.yahoofantasy.patches.HideAdsPatch;
import app.morphe.extension.yahoofantasy.patches.HideSportsPatch;
import app.morphe.extension.yahoofantasy.patches.ClassicPlayersListPatch;
import app.morphe.extension.yahoofantasy.patches.GameReminderPatch;
import app.morphe.extension.yahoofantasy.patches.HomeItemsPatch;
import app.morphe.extension.yahoofantasy.patches.LeagueTabSwipePatch;
import app.morphe.extension.yahoofantasy.patches.PlayersFiltersPatch;

/**
 * The Morphe settings of Yahoo Fantasy Sports.
 */
@SuppressWarnings("deprecation")
public class YahooPreferenceFragment extends PreferenceFragment {

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            Context context = getContext();
            PreferenceScreen screen = getPreferenceManager().createPreferenceScreen(context);
            setPreferenceScreen(screen);

            if (HideAdsPatch.isPatchIncluded()) {
                PreferenceCategory ads = category(context, screen, "Ads");
                ads.addPreference(switchFor(context, "Hide ads", "Hides ads, including video ads.",
                        Settings.HIDE_ADS));
            }

            if (HideSportsPatch.isPatchIncluded()) {
                addSportSwitches(category(context, screen, "Sports"), context);
            }

            if (HomeItemsPatch.isPatchIncluded()) {
                PreferenceCategory home = category(context, screen, "Home");
                home.addPreference(switchFor(context, "Hide promo banners",
                        "Removes the promotional banners at the top of the home screen.",
                        Settings.HIDE_PROMO_BANNERS));
                home.addPreference(switchFor(context, "Hide shop button",
                        "Removes the coin balance next to your profile picture at the top of the "
                                + "screen, which opens the shop.",
                        Settings.HIDE_SHOP_BUTTON));
            }

            if (LeagueTabSwipePatch.isPatchIncluded()) {
                PreferenceCategory league = category(context, screen, "League");
                league.addPreference(switchFor(context, "Disable tab swiping",
                        "Swiping no longer moves between the Team, Standings, Players and League tabs, "
                                + "so wide tables scroll sideways. Tap a tab to open it.",
                        Settings.DISABLE_LEAGUE_TAB_SWIPE));
            }

            if (GameReminderPatch.isPatchIncluded()) {
                PreferenceCategory notifications = category(context, screen, "Notifications");
                notifications.addPreference(switchFor(context, "Game start reminder",
                        "Notifies you 30 minutes before the first game of the day that your players play in, "
                                + "if you have not opened one of your teams yet that day. Game times come from ESPN.",
                        Settings.GAME_REMINDER));
                Preference status = new Preference(context);
                status.setTitle("Reminder status");
                status.setSummary(GameReminderPatch.status(context));
                status.setSelectable(false);
                notifications.addPreference(status);
            }

            if (ClassicPlayersListPatch.isPatchIncluded() || PlayersFiltersPatch.isPatchIncluded()) {
                addPlayersSwitches(category(context, screen, "Players"), context);
            }
        } catch (Exception ex) {
            Logger.printException(() -> "YahooPreferenceFragment failure", ex);
        }
    }

    private static void addPlayersSwitches(PreferenceCategory players, Context context) {
        if (ClassicPlayersListPatch.isPatchIncluded()) {
            players.addPreference(switchFor(context, "Classic players list",
                    "Shows the Players tab from before May 2026, with Top Available Players. "
                            + "Takes effect when you next open a league.",
                    Settings.CLASSIC_PLAYERS_LIST));
        }
        if (PlayersFiltersPatch.isPatchIncluded()) {
            players.addPreference(switchFor(context, "Remember filters",
                    "Opens the Players tab with the filters you last used for that sport. "
                            + "Reset filters goes back to the app's defaults.",
                    Settings.REMEMBER_PLAYERS_FILTERS));
        }
    }

    private static void addSportSwitches(PreferenceCategory sports, Context context) {
        sports.addPreference(switchFor(context, "Hide NFL",
                "Hides football leagues and teams from the app.", Settings.HIDE_NFL));
        sports.addPreference(switchFor(context, "Hide college football",
                "Hides college football from the app.", Settings.HIDE_NCAAF));
        sports.addPreference(switchFor(context, "Hide MLB",
                "Hides baseball leagues and teams from the app.", Settings.HIDE_MLB));
        sports.addPreference(switchFor(context, "Hide NBA",
                "Hides basketball leagues and teams from the app.", Settings.HIDE_NBA));
        sports.addPreference(switchFor(context, "Hide NHL",
                "Hides hockey leagues and teams from the app.", Settings.HIDE_NHL));
    }

    private static PreferenceCategory category(Context context, PreferenceScreen screen, String title) {
        PreferenceCategory category = new PreferenceCategory(context);
        category.setTitle(title);
        screen.addPreference(category);
        return category;
    }

    private static SwitchPreference switchFor(Context context, String title, String summary, BooleanSetting setting) {
        SwitchPreference pref = new SwitchPreference(context);
        pref.setTitle(title);
        pref.setSummary(summary);
        pref.setKey(setting.key);
        pref.setPersistent(false);
        pref.setChecked(setting.get());
        pref.setOnPreferenceChangeListener((preference, value) -> {
            setting.save((Boolean) value);
            return true;
        });
        return pref;
    }
}
