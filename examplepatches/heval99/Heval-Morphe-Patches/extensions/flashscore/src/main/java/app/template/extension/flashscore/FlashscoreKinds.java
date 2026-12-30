package app.template.extension.flashscore;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import app.template.extension.hevalcontrols.CompetitionKinds;

/**
 * The sports and kinds of Flashscore's competitions. The sport is the match's own; the kind goes by the header's
 * prefix ("ENGLAND", "WORLD", "ATP - SINGLES", in the app's language) and the name, as the app has no field for it.
 */
final class FlashscoreKinds extends CompetitionKinds {
    static final FlashscoreKinds INSTANCE = new FlashscoreKinds();

    /** The constants of the app's sport enum (26.12): slug, and its drawable {@code sport_<name>}. */
    private static final String[][] SPORTS = {
            {"SOCCER", "football", "soccer"}, {"TENNIS", "tennis", "tennis"}, {"BASKETBALL", "basketball", "basketball"},
            {"HOCKEY", "ice-hockey", "ice_hockey"}, {"AMERICAN_FOOTBALL", "american-football", "american_football"},
            {"BASEBALL", "baseball", "baseball"}, {"HANDBALL", "handball", "handball"}, {"RUGBY_UNION", "rugby-union", "rugby_union"},
            {"FLOORBALL", "floorball", "floorball"}, {"BANDY", "bandy", "bandy"}, {"FUTSAL", "futsal", "futsal"},
            {"VOLLEYBALL", "volleyball", "volleyball"}, {"CRICKET", "cricket", "cricket"}, {"DARTS", "darts", "darts"},
            {"SNOOKER", "snooker", "snooker"}, {"BOXING", "boxing", "boxing"}, {"BEACH_VOLLEYBALL", "beach-volley", "beach_volleyball"},
            {"AUSSIE_RULES", "aussie-rules", "aussie_rules"}, {"RUGBY_LEAGUE", "rugby-league", "rugby_league"},
            {"BADMINTON", "badminton", "badminton"}, {"WATER_POLO", "waterpolo", "water_polo"}, {"GOLF", "golf", "golf"},
            {"FIELD_HOCKEY", "field-hockey", "field_hockey"}, {"TABLE_TENNIS", "table-tennis", "table_tennis"},
            {"BEACH_SOCCER", "beach-soccer", "beach_football"}, {"MMA", "mma", "mma"}, {"NETBALL", "netball", "netball"},
            {"PESAPALLO", "pesapallo", "pesapallo"}, {"MOTORSPORT", "motorsport", "motorsport"},
            {"AUTORACING", "auto-racing", "motorsport"}, {"MOTORACING", "motorcycle-racing", "motorsport"},
            {"CYCLING", "cycling", "cycling"}, {"HORSE_RACING", "horse-racing", "horse_racing"}, {"ESPORTS", "esports", "esports"},
            {"WINTERSPORTS", "winter-sports", "winter_sports"}, {"SKI_JUMPING", "ski-jumping", "winter_sports"},
            {"ALPINE_SKIING", "alpine-skiing", "winter_sports"}, {"CROSS_COUNTRY", "cross-country", "winter_sports"},
            {"BIATHLON", "biathlon", "winter_sports"}, {"KABADDI", "kabaddi", "kabaddi"},
    };
    private static final Set<String> TOURS = new HashSet<>(Arrays.asList("tennis", "esports", "mma", "boxing", "golf", "motorsport",
            "auto-racing", "motorcycle-racing", "horse-racing", "cycling", "winter-sports", "ski-jumping", "alpine-skiing", "cross-country", "biathlon"));
    private static final Map<String, String> SLUGS = new HashMap<>();
    private static final Map<String, String> ICONS = new HashMap<>();

    static {
        for (String[] sport : SPORTS) {
            SLUGS.put(sport[0], sport[1]);
            ICONS.put(sport[1], "app:sport_" + sport[2]);
        }
    }

    private FlashscoreKinds() { }

    /** The sport of a match by its constant in the app's sport enum ("SOCCER" is football), or null. */
    static String sport(String constant) {
        return constant == null ? null : SLUGS.get(constant);
    }

    /** The kind of a competition by its header: "ENGLAND" and "FA Cup". */
    static Kind kind(String sport, String prefix, String title) {
        boolean region = !prefix.isEmpty() && isRegion(prefix);
        return kind(null, null, null, !region && !isTours(sport), prefix, title);
    }

    /** Sports whose headers name a tour, a game or a series, not a country. */
    static boolean isTours(String sport) {
        return sport != null && TOURS.contains(sport);
    }

    @Override
    protected String sportIcon(String sport) {
        return ICONS.get(sport);
    }
}
