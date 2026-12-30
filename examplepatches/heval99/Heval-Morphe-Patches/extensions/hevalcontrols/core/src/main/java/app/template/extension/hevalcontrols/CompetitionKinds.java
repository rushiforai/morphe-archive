package app.template.extension.hevalcontrols;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Set;

/**
 * The groups of a sports app's "Hide competitions" list (2026-12-24): {@code "<sport>/<kind>"}, for example
 * {@code football/women}, or only the kind in an app with one sport.
 *
 * <p>The app's own fields decide where it has them (gender, competition type, national teams); the region and the name
 * decide the rest. Women's, youth and friendly competitions have a kind of their own whatever else they are. A category
 * that is neither a country nor a region (ATP, Davis Cup, an esports game) is a kind of its own: {@code tennis/~atp}.
 * An app overrides {@link #sportIcon} and keeps what it found out in a {@link CompetitionGroups}.
 */
@SuppressWarnings("unused")
public class CompetitionKinds implements HevalSettings.OptionGroupProvider {
    public static final String LEAGUES = "leagues", LOWER = "lower", CUPS = "cups", CONTINENTAL = "continental", NATIONAL = "national",
            WOMEN = "women", YOUTH = "youth", RESERVES = "reserves", FRIENDLIES = "friendlies";
    /** What a kind named after its category starts with. */
    public static final String OWN = "~";

    /** Kind, name, and what comes after "All" in the row that picks the whole kind; in the picker's order. */
    private static final String[][] KINDS = {
            {LEAGUES, "National leagues", "national leagues"},
            {LOWER, "Lower leagues", "lower leagues"},
            {CUPS, "National cups", "national cups"},
            {CONTINENTAL, "Continental and world", "continental and world competitions"},
            {NATIONAL, "National teams", "national team competitions"},
            {WOMEN, "Women", "women's competitions"},
            {YOUTH, "Youth", "youth competitions"},
            {RESERVES, "Reserves and amateurs", "reserve and amateur competitions"},
            {FRIENDLIES, "Friendlies", "friendlies"},
    };

    /** The sports by slug, in the order the picker shows them. */
    private static final List<String> SPORTS = Arrays.asList("football", "tennis", "basketball", "ice-hockey", "volleyball",
            "handball", "esports", "mma", "baseball", "cricket", "motorsport", "american-football", "rugby", "badminton",
            "snooker", "darts", "futsal", "minifootball", "table-tennis", "beach-volley", "waterpolo", "cycling",
            "aussie-rules", "floorball", "bandy", "rugby-union", "rugby-league", "field-hockey", "beach-soccer", "boxing", "golf",
            "netball", "kabaddi", "pesapallo", "horse-racing", "winter-sports", "ski-jumping", "alpine-skiing", "cross-country", "biathlon",
            "auto-racing", "motorcycle-racing", "olympic-games");

    /** Categories that hold competitions between countries, not of one: Sofascore's slugs and the names other apps write. */
    private static final Set<String> REGIONS = new HashSet<>(Arrays.asList("world", "international", "international-clubs",
            "international-youth", "europe", "asia", "africa", "oceania", "america", "americas",
            // The same in the languages the apps are used in most, without accents.
            "welt", "monde", "mundo", "mondo", "verden", "varlden", "wereld", "swiat", "dunya", "svet", "maailma",
            "europa", "avrupa", "evropa", "eurooppa", "afrika", "afrique", "afryka", "asien", "asie", "azie", "azja", "asya", "azija",
            "ozeanien", "oceanie", "oceanien"));

    private static final Set<String> TOURS = new HashSet<>(Arrays.asList("atp", "wta", "itf", "utr", "ufc", "pdc", "wdf", "pga"));

    /**
     * Lower leagues by name, as no app has a field for the division: what second and lower leagues are called
     * anywhere, and names that are one only in some country: {@code "denmark:1st division"}, or with {@code =} the whole name, as the
     * County Championship is no lower league. "League 1" is the top league in South Korea and Vietnam, "Eerste divisie A" in Belgium,
     * and "Segunda fase" is a stage of a top league.
     */
    private static final String[] LOWER_PARTS = {"regionalliga", "oberliga", "verbandsliga", "landesliga", "bezirksliga", "kreisliga",
            "superettan", "segunda divis", "segunda rfef", "primera rfef", "segunda federaci", "segunda liga", "segunda b", "segunda categor", "tercera divis",
            "tercera rfef", "tercera federaci", "tercera categor", "terceira divis", "terceira liga", "second division", "third division", "lower division", "next pro",
            "tweede divisie", "derde divisie", "challenge league", "primera nacional", "primera federaci"};
    private static final String[] LOWER_WORDS = {"2. bundesliga", "3. liga", "2. liga", "liga 2", "liga 3", "ligue 2", "ligue 3", "serie b", "serie c",
            "serie d", "s\u00e9rie b", "s\u00e9rie c", "s\u00e9rie d", "league two", "league 2", "bundesliga 2", "primera b", "ettan", "2nd division",
            "3rd division", "4th division", "2. division", "3. division", "4. division", "2. lig", "3. lig", "ii liga", "iii liga", "ii lig", "division 2",
            "division 3", "laliga2", "laliga 2", "laliga hypermotion", "liga portugal 2", "j2 league", "j3 league", "k league 2", "usl championship",
            "usl league one", "usl league two", "isthmian league", "southern league", "northern premier league", "i-league 2", "1. lig", "nb ii", "2. hnl",
            "national 2", "national 3", "liga ii", "liga iii", "liga b", "pro b"};
    private static final String[] LOWER_IN = {"england:=championship", "england:=efl championship", "england:=sky bet championship",
            "england:=rfu championship", "england:=betfred championship", "scotland:=championship", "scotland:=scottish championship",
            "scotland:=william hill championship", "northern ireland:=championship", "northern ireland:=nifl championship", "england:national league",
            "england:league one", "england:league 1", "scotland:league one", "scotland:league 1", "denmark:1st division", "denmark:1. division",
            "denmark:betinia ligaen", "norway:1st division", "norway:1. division", "norway:obos-ligaen", "poland:i liga", "poland:1. liga",
            "germany:3. liga", "austria:2. liga", "france:national", "france:ligue 2", "finland:ykk\u00f6nen", "finland:ykk\u00f6sliiga",
            "netherlands:keuken kampioen divisie", "netherlands:eerste divisie", "nederland:eerste divisie", "japan:j2", "japan:j3", "china:league one", "russia:first league", "russia:fnl",
            "iran:azadegan league", "israel:liga leumit", "israel:leumit league", "belgium:challenger pro league", "greece:super league 2",
            "mexico:liga de expansi\u00f3n", "croatia:1. nl", "croatia:prva nl"};

    private static final String[] CUP_PARTS = {"pokal", "coppa", "coupe", "supercup", "super cup", "supercopa", "supercoppa", "beker", "trophy", "shield"};
    private static final String[] CUP_WORDS = {"cup", "copa", "ta\u00e7a", "taca", "cupa", "kupa", "kup", "puchar"};
    private static final String[] NATIONAL_PARTS = {"nations", "national team", "copa am\u00e9rica", "copa america", "asian cup", "gold cup",
            "world cup", "olympic", "world championship", "european championship", "eurobasket", "davis cup", "six nations"};
    private static final String[] NATIONAL_WORDS = {"euro", "afcon", "wbc"};
    private static final String[] CLUB_WORDS = {"club", "clubs"};

    /** The names without any icon. */
    static final CompetitionKinds PLAIN = new CompetitionKinds();

    protected CompetitionKinds() { }

    /** A kind, and whether the app's own field said so ({@code sure}) or its name or region. */
    public static final class Kind {
        public final String kind;
        public final boolean sure;

        public Kind(String kind, boolean sure) {
            this.kind = kind;
            this.sure = sure;
        }
    }

    /**
     * The kind of a competition from what is known about it.
     *
     * @param women the app's own mark: true or false, null when it has none (then the name decides)
     * @param own the kind the app's own competition type says, or null
     * @param nationalTeams whether national teams play in it, or null
     * @param country whether its category is one country
     * @param category the category's slug or name, or null
     * @param names its names, null and empty ones say nothing
     */
    public static Kind kind(Boolean women, String own, Boolean nationalTeams, boolean country, String category, String... names) {
        String region = category == null ? "" : category.trim().toLowerCase(Locale.ROOT);
        boolean amateur = region.contains("amateur");
        if (!country && !region.isEmpty() && !amateur && !isRegion(region)) return new Kind(OWN + region.replace('/', ' '), true);
        if (women == null) {
            for (String name : names) if (NameRules.isWomen(name)) return new Kind(WOMEN, false);
        } else if (women) {
            return new Kind(WOMEN, true);
        }
        if (region.contains("youth")) return new Kind(YOUTH, true);
        for (String name : names) if (NameRules.isYouth(name)) return new Kind(YOUTH, false);
        if (FRIENDLIES.equals(own)) return new Kind(FRIENDLIES, true);
        for (String name : names) if (NameRules.isFriendly(name)) return new Kind(FRIENDLIES, false);
        if (amateur) return new Kind(RESERVES, true);
        for (String name : names) if (NameRules.isReserve(name)) return new Kind(RESERVES, false);
        if (own != null && !own.equals(LEAGUES)) return new Kind(own, true);
        if (country) {
            if (own == null) for (String name : names) if (has(name, CUP_PARTS, CUP_WORDS)) return new Kind(CUPS, false);
            for (String name : names) if (isLower(region, name)) return new Kind(LOWER, true);
            if (own != null) return new Kind(own, true);
            return new Kind(LEAGUES, false);
        }
        if (nationalTeams != null) return new Kind(nationalTeams ? NATIONAL : CONTINENTAL, true);
        for (String name : names) if (has(name, new String[0], CLUB_WORDS)) return new Kind(CONTINENTAL, false);
        for (String name : names) if (has(name, NATIONAL_PARTS, NATIONAL_WORDS)) return new Kind(NATIONAL, false);
        return new Kind(CONTINENTAL, false);
    }

    /** Whether {@code category} (a slug or a name in any of the big languages) is the world or a part of it, not a country. */
    public static boolean isRegion(String category) {
        String plain = Normalizer.normalize(category.trim().toLowerCase(Locale.ROOT), Normalizer.Form.NFD).replaceAll("\\p{M}", "")
                .replace('\u0142', 'l').replace('\u0131', 'i');
        // "South America", "North & Central America", "Australia & Oceania"; not "American Samoa" or "South Africa".
        return REGIONS.contains(plain) || plain.contains("ameri") && !plain.contains("samoa") || plain.contains("ocean");
    }

    /** Whether {@code now} should replace the kind {@code before} that an earlier list gave the same competition. */
    static boolean better(String before, Kind now) {
        if (before == null) return true;
        if (before.equals(now.kind) || marked(before)) return false;
        return now.sure || marked(now.kind);
    }

    /** Women's, youth and friendly competitions stay that, whatever another list leaves out. */
    private static boolean marked(String kind) {
        return WOMEN.equals(kind) || YOUTH.equals(kind) || FRIENDLIES.equals(kind);
    }

    /** Whether {@code name} is a second or lower league of {@code country} (its English name or slug, may be empty). */
    static boolean isLower(String country, String name) {
        if (name == null || name.isEmpty()) return false;
        String text = name.trim().toLowerCase(Locale.ROOT);
        country = english(country);
        for (String lower : LOWER_IN) if (in(country, lower, text)) return true;
        return has(name, LOWER_PARTS, LOWER_WORDS);
    }

    private static boolean in(String country, String entry, String text) {
        int colon = entry.indexOf(':');
        if (country.length() != colon || !entry.startsWith(country)) return false;
        String name = entry.substring(colon + 1);
        return name.charAt(0) == '=' ? text.equals(name.substring(1)) : NameRules.isWord(text, name);
    }

    private static final Map<String, String> ENGLISH = new ConcurrentHashMap<>();

    /** The lower case English name of a country the app names in its own language, else the name as it is. */
    private static String english(String country) {
        if (country.isEmpty()) return country;
        String known = ENGLISH.get(country);
        if (known == null) {
            known = Continents.englishName(country);
            if (ENGLISH.size() > 1000) ENGLISH.clear();
            ENGLISH.put(country, known);
        }
        return known;
    }

    /**
     * For "Lower leagues" in "Hide competition types": whether {@code names} is a second or lower men's league of
     * {@code country}. Cups, women's, youth and reserve competitions are not, they have switches of their own.
     */
    public static boolean isLowerLeague(String country, String... names) {
        String region = country == null ? "" : country;
        return !isRegion(region) && LOWER.equals(kind(null, null, null, true, region, names).kind);
    }

    private static boolean has(String name, String[] parts, String[] words) {
        if (name == null || name.isEmpty()) return false;
        String text = name.toLowerCase(Locale.ROOT);
        for (String part : parts) if (text.contains(part)) return true;
        for (String word : words) if (NameRules.isWord(text, word)) return true;
        return false;
    }

    // ---------------------------------------------------------------------------------------
    // Names for the picker
    // ---------------------------------------------------------------------------------------

    /** The apps report every competition's group ({@link CompetitionGroups}); one without stays unsorted. */
    @Override
    public String groupOf(String key, String label) {
        return null;
    }

    static boolean isSport(String slug) {
        return SPORTS.contains(slug);
    }

    @Override
    public String groupLabel(String group) {
        String kind = kindOf(group);
        if (kind == null) return sportName(group);
        for (String[] known : KINDS) if (known[0].equals(kind)) return known[1];
        return kind.startsWith(OWN) ? words(kind.substring(OWN.length())) : null;
    }

    @Override
    public String wholeGroupLabel(String group) {
        String kind = kindOf(group);
        // A sport has a switch of its own.
        if (kind == null) return null;
        for (String[] known : KINDS) if (known[0].equals(kind)) return "All " + known[2];
        return "All of " + groupLabel(group);
    }

    @Override
    public String groupIcon(String group) {
        return kindOf(group) == null ? sportIcon(group) : null;
    }

    /** The app's icon of a sport ({@code app:<drawable>}) or one of the settings screen's own, null for none. */
    protected String sportIcon(String sport) {
        return null;
    }

    @Override
    public int groupOrder(String group) {
        String kind = kindOf(group);
        if (kind == null) {
            int at = SPORTS.indexOf(group);
            return at < 0 ? SPORTS.size() : at;
        }
        for (int i = 0; i < KINDS.length; i++) if (KINDS[i][0].equals(kind)) return i;
        return KINDS.length;
    }

    /** The kind in {@code group}, or null for a sport. */
    private static String kindOf(String group) {
        int slash = group.indexOf('/');
        if (slash >= 0) return group.substring(slash + 1);
        for (String[] known : KINDS) if (known[0].equals(group)) return group;
        return null;
    }

    private static String sportName(String slug) {
        switch (slug) {
            case "mma":
                return "MMA";
            case "beach-volley":
                return "Beach volleyball";
            case "waterpolo":
                return "Water polo";
            default:
                return words(slug);
        }
    }

    /** "davis-cup" as "Davis cup", "atp" as "ATP". */
    public static String words(String slug) {
        String text = (slug.indexOf(' ') < 0 ? slug.replace('-', ' ') : slug).trim();
        if (text.isEmpty()) return slug;
        int end = text.indexOf(' ');
        String first = end < 0 ? text : text.substring(0, end);
        String rest = end < 0 ? "" : text.substring(end);
        // An abbreviation: ATP, ITF women. "Ice hockey" is none.
        boolean abbreviation = first.length() <= 3 && (rest.isEmpty() || TOURS.contains(first));
        return (abbreviation ? first.toUpperCase(Locale.ROOT)
                : first.substring(0, 1).toUpperCase(Locale.ROOT) + first.substring(1)) + rest;
    }
}
