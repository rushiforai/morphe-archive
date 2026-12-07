package app.morphe.extension.yahoofantasy.settings;

import static java.lang.Boolean.FALSE;
import static java.lang.Boolean.TRUE;

import app.morphe.extension.shared.settings.BaseSettings;
import app.morphe.extension.shared.settings.BooleanSetting;
import app.morphe.extension.shared.settings.StringSetting;

public class Settings extends BaseSettings {
    // Ads
    public static final BooleanSetting HIDE_ADS = new BooleanSetting("morphe_yahoofantasy_hide_ads", TRUE);

    // Sports
    public static final BooleanSetting HIDE_NFL = new BooleanSetting("morphe_yahoofantasy_hide_nfl", FALSE);
    public static final BooleanSetting HIDE_NCAAF = new BooleanSetting("morphe_yahoofantasy_hide_ncaaf", FALSE);
    public static final BooleanSetting HIDE_MLB = new BooleanSetting("morphe_yahoofantasy_hide_mlb", FALSE);
    public static final BooleanSetting HIDE_NBA = new BooleanSetting("morphe_yahoofantasy_hide_nba", FALSE);
    public static final BooleanSetting HIDE_NHL = new BooleanSetting("morphe_yahoofantasy_hide_nhl", FALSE);

    // Home
    public static final BooleanSetting HIDE_PROMO_BANNERS = new BooleanSetting("morphe_yahoofantasy_hide_promo_banners", FALSE);
    public static final BooleanSetting HIDE_SHOP_BUTTON = new BooleanSetting("morphe_yahoofantasy_hide_shop_button", FALSE);

    // League
    public static final BooleanSetting DISABLE_LEAGUE_TAB_SWIPE = new BooleanSetting("morphe_yahoofantasy_disable_league_tab_swipe", TRUE);

    // Players
    public static final BooleanSetting CLASSIC_PLAYERS_LIST = new BooleanSetting("morphe_yahoofantasy_classic_players_list", TRUE);
    public static final BooleanSetting REMEMBER_PLAYERS_FILTERS = new BooleanSetting("morphe_yahoofantasy_remember_players_filters", TRUE);
    /** The last filters of the Players tab, by sport, as JSON. */
    public static final StringSetting PLAYERS_FILTERS = new StringSetting("morphe_yahoofantasy_players_filters", "{}");

    // Notifications
    public static final BooleanSetting GAME_REMINDER = new BooleanSetting("morphe_yahoofantasy_game_reminder", TRUE);
    public static final BooleanSetting GAME_REMINDER_ASKED = new BooleanSetting("morphe_yahoofantasy_game_reminder_asked", FALSE);
    /** The day the user last opened one of their teams, as yyyy-MM-dd. */
    public static final StringSetting GAME_REMINDER_LAST_OPENED = new StringSetting("morphe_yahoofantasy_game_reminder_last_opened", "");
    /** The result of the last check: when it ran, and the start and name of the first game, as JSON. */
    public static final StringSetting GAME_REMINDER_LAST_CHECK = new StringSetting("morphe_yahoofantasy_game_reminder_last_check", "{}");
    /** The pro teams of the players of the user's fantasy teams, by fantasy team key, as JSON. */
    public static final StringSetting GAME_REMINDER_ROSTERS = new StringSetting("morphe_yahoofantasy_game_reminder_rosters", "{}");
}
