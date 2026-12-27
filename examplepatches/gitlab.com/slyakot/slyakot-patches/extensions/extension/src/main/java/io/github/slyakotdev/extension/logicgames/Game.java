package io.github.slyakotdev.extension.logicgames;

import android.content.Context;

/** What differs between the seven apps. They otherwise share pages, preferences and file names. */
enum Game {
    // The backup format names the app and version whose boards it holds.
    LogicGames("LogicGames", "1.2.4.2", "logicgamestk-1242-v1", 116),
    LogicGames2("LogicGames 2", "1.0.6.8", "logicgames2tk-1068-v1", 50),
    LogicGames3("LogicGames 3", "1.0.4.1", "logicgames3tk-1041-v1", 33),
    LogicGames4("LogicGames 4", "1.0.4.1", "logicgames4tk-1041-v1", 25),
    LogicGames5("LogicGames 5", "1.0.3.9", "logicgames5tk-1039-v1", 41),
    ParksSeasons("Parks Seasons", "1.0.9.4", "parksseasons-1094-v1", 7),
    TownAndCountry("Town and Country", "1.6.0.9", "townandcountry-1609-v1", 7);

    final String title, version, backup;
    final int types;

    Game(String title, String version, String backup, int types) {
        this.title = title;
        this.version = version;
        this.backup = backup;
        this.types = types;
    }

    /** Xamarin names the Application class after the managed one. Package names can be changed. */
    static Game of(Context context) {
        String type = context.getApplicationContext().getClass().getSimpleName();
        return valueOf(type.substring(0, type.length() - "Application".length()));
    }

    String preferences() {
        return name().matches("LogicGames[2-5]") ? "LG2Preferences" : "LGPreferences";
    }

    /** IDs are "type-index", as used in the solved list and the board file names. */
    boolean isPuzzle(String id) {
        return id.matches("(?:0|[1-9][0-9]{0,2})-[0-9]{1,8}")
                && Integer.parseInt(id.substring(0, id.indexOf('-'))) < types;
    }
}
