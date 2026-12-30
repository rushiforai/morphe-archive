package app.template.extension.hevalcontrols;

import java.text.Normalizer;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * The groups of a sports app's country lists (2026-12-24): a continent, or in "Hide countries in one sport"
 * {@code "<sport>/<continent>"}. Israel, Turkey, Cyprus, Georgia, Armenia, Azerbaijan and Kazakhstan are in Europe, where
 * their teams play.
 *
 * <p>An app says which continent a key belongs to ({@link #continent}): {@link #of} knows the ISO codes, {@link #isoOf}
 * finds the code of a country's name in English or the phone's language.
 */
@SuppressWarnings("unused")
public abstract class Continents implements HevalSettings.OptionGroupProvider {
    public static final String INTERNATIONAL = "international";
    /** A country whose continent is unknown. */
    public static final String COUNTRY = "countries";
    /** Tennis tours, esports games and the like: no country. */
    public static final String TOURS = "tours";
    /** What stands between the sport and the country in a key of "Hide countries in one sport". */
    public static final char SPORT_END = ':';

    /** Group, name, and the row that picks it whole; in the picker's order. */
    private static final String[][] GROUPS = {
            {"europe", "Europe", "All of Europe"},
            {"south-america", "South America", "All of South America"},
            {"north-america", "North and Central America", "All of North and Central America"},
            {"africa", "Africa", "All of Africa"},
            {"asia", "Asia", "All of Asia"},
            {"oceania", "Oceania", "All of Oceania"},
            {COUNTRY, "Other countries", null},
            {INTERNATIONAL, "International", "All international competitions"},
            {TOURS, "Tours and events", null},
    };

    /**
     * The countries of each continent by the ranking of their football: Europe by UEFA's country coefficients of 17 December
     * 2026 (its leagues), the others by the FIFA men's ranking of 25 November 2026. Those in neither ranking come last.
     */
    private static final String[][] CODES = {
            {"europe", "GB-ENG IT ES DE FR PT BE NL TR GR CZ DK PL NO CY CH AT HU GB-SCT HR SE RO UA AZ IL SI BG SK RS RU IS IE "
                    + "AM LV BA XK FI KZ LI AL MD FO MK AD BY LT GI MT GE EE GB-NIR LU ME GB-WLS SM AX GB GG IM JE MC SJ VA"},
            {"south-america", "AR BR CO UY EC PY VE CL PE BO SR GY FK GF"},
            {"north-america", "MX US CA PA CR JM HN CW HT GT SV TT NI DO KN PR CU LC AG VC GD BM BB MS BZ AW DM KY TC VI BS VG AI BL BQ "
                    + "GL GP MF MQ PM SX"},
            {"africa", "MA SN EG CI NG DZ CD CM ML ZA BF TN GH CV GN AO BJ GA UG ZM MZ KM LY GM GQ MG TZ TG NE KE MR GW SD RW ZW "
                    + "NA MW SL CG BI BW LR ET LS CF SZ SS MU TD ER ST DJ SO SC EH RE SH YT"},
            {"asia", "JP IR KR SA UZ QA IQ AE JO OM SY TH PS CN BH VN TJ KG LB ID KP MY KW PH IN TM YE SG HK MM AF MV KH TW NP "
                    + "BD LK LA MN BT MO BN PK TL CC CX IO"},
            {"oceania", "AU NZ SB FJ NC PF VU PG CK WS AS TO GU FM KI MH MP NF NR NU PN PW TK TV WF"},
    };

    /** Names the system has no entry for or writes differently: the parts of the UK, and what sports apps write. */
    private static final String[] NAMES = {
            "GB-ENG:england,angleterre,inglaterra,inghilterra,engeland,anglia,ingiltere,englanti,engleska",
            "GB-SCT:scotland,schottland,ecosse,escocia,scozia,skotland,skottland,schotland,szkocja,iskocya,skotlanti,skotska",
            "GB-WLS:wales,pays de galles,gales,pais de gales,galles,walia,galler",
            "GB-NIR:northern ireland,nordirland,irlande du nord,irlanda del norte,irlanda do norte,irlanda del nord,noord ierland,"
                    + "irlandia polnocna,kuzey irlanda",
            "US:usa,united states of america", "GB:great britain,uk", "KR:south korea,korea republic,republic of korea", "KP:north korea,dpr korea",
            "CI:ivory coast,cote d'ivoire", "CZ:czech republic,czechia", "TR:turkey,turkiye", "DO:dominican rep", "BA:bosnia and herzegovina,bosnia herzegovina,bosnia",
            "MK:north macedonia,macedonia,fyr macedonia", "CD:dr congo,congo dr,democratic republic of the congo", "CG:congo,republic of the congo",
            "HK:hong kong,hong kong china", "MO:macau,macao", "TW:taiwan,chinese taipei", "PS:palestine", "SZ:eswatini,swaziland", "CV:cape verde,cabo verde",
            "MM:myanmar,burma", "TL:east timor,timor leste,timor leste east timor", "AE:united arab emirates,uae", "IE:republic of ireland,ireland", "CN:china pr,china",
            "KN:st kitts and nevis,saint kitts and nevis", "LC:st lucia,saint lucia", "VC:st vincent and the grenadines,saint vincent and the grenadines,st vincent grenadines",
            "TT:trinidad and tobago", "AG:antigua and barbuda", "ST:sao tome and principe", "VI:us virgin islands", "VG:british virgin islands",
            "PF:tahiti,french polynesia", "CW:curacao", "SX:sint maarten", "RU:russia", "SY:syria", "LA:laos", "BN:brunei", "GM:gambia,the gambia",
            "BS:bahamas,the bahamas", "VN:vietnam,viet nam", "XK:kosovo", "FO:faroe islands,faeroe islands", "NL:netherlands,holland",
    };

    private static final Map<String, String> CONTINENTS = new HashMap<>(512);
    /** Country code to its {@link #place}. */
    private static final Map<String, Integer> PLACES = new HashMap<>(512);
    /** The places of one continent; a country's place is its continent's number in GROUPS times this and its rank. */
    private static final int PLACES_EACH = 1000;
    private static Map<String, String> isoByName;
    private static Locale isoLocale;

    static {
        for (String[] continent : CODES) {
            int place = first(continent[0]);
            for (String code : continent[1].split(" ")) {
                CONTINENTS.put(code, continent[0]);
                PLACES.put(code, ++place);
            }
        }
    }

    private final CompetitionKinds sports;

    /** {@code sports} names the sports and their icons in "Hide countries in one sport". */
    protected Continents(CompetitionKinds sports) {
        this.sports = sports;
    }

    /** The continent group of an ISO alpha-2 code (or GB-ENG, GB-SCT, GB-WLS, GB-NIR), null for any other text. */
    public static String of(String iso) {
        return iso == null ? null : CONTINENTS.get(iso);
    }

    private static int first(String continent) {
        for (int i = 0; i < GROUPS.length; i++) if (GROUPS[i][0].equals(continent)) return (i + 1) * PLACES_EACH;
        return 0;
    }

    /** Whether the options of {@code group} are ranked: football's, and countries without a sport. */
    public static boolean isRanked(String group) {
        if (group == null || group.isEmpty() || group.startsWith(HevalSettings.GROUP_KEY)) return false;
        int slash = group.indexOf('/');
        String sport = slash < 0 ? group : group.substring(0, slash);
        return sport.equals("football") || !CompetitionKinds.isSport(sport);
    }

    /**
     * Where a country or region stands in a ranked list, by its name in English or the phone's language ("Spain", "Spain
     * Amateur", "Europe"): continent by continent, the best first.
     */
    public static int place(String country) {
        String iso = isoOf(country);
        String plain = iso == null && country != null ? plain(country) : "";
        if (plain.endsWith(" amateur")) iso = isoOf(plain.substring(0, plain.length() - 8));
        Integer place = iso == null ? null : PLACES.get(iso);
        if (place != null) return place;
        return first(plain.isEmpty() ? COUNTRY : region(plain));
    }

    private static final String[] SOUTH = {"south", "sud", "sul", "sur", "syd", "zuid", "poludn", "guney", "juzn", "jizn", "del amer"};

    /** The group of a part of the world by its {@link #plain} name in any of the big languages, {@link #COUNTRY} for another name. */
    private static String region(String plain) {
        if (plain.startsWith("international")) return INTERNATIONAL;
        if (!CompetitionKinds.isRegion(plain)) return COUNTRY;
        if (plain.contains("ameri") || plain.contains("amery")) {
            for (String south : SOUTH) if (plain.contains(south)) return "south-america";
            return "north-america";
        }
        if (plain.contains("ocean") || plain.contains("ozean")) return "oceania";
        if (plain.startsWith("euro") || plain.startsWith("evrop") || plain.startsWith("avrup")) return "europe";
        if (plain.startsWith("afr")) return "africa";
        return plain.startsWith("as") || plain.startsWith("az") ? "asia" : INTERNATIONAL;
    }

    /** Whether {@code group} ("asia", "basketball/asia") already is a continent or another group of this class. */
    public static boolean isPlaceGroup(String group) {
        return entry(group) != null;
    }

    /** The continent of a {@link #place}, a group of this class; and its name. */
    public static String continentAt(int place) {
        return GROUPS[place / PLACES_EACH - 1][0];
    }

    public static String continentName(int place) {
        return GROUPS[place / PLACES_EACH - 1][1];
    }

    /** Whether {@code group} is a country's: any continent or {@link #COUNTRY}. */
    public static boolean isCountry(String group) {
        return group != null && !group.equals(INTERNATIONAL) && !group.equals(TOURS);
    }

    /** The code of the country called {@code name} in English or the phone's language, or null. */
    public static String isoOf(String name) {
        if (name == null || name.trim().isEmpty()) return null;
        Locale locale = Locale.getDefault();
        Map<String, String> names;
        synchronized (CONTINENTS) {
            if (isoByName == null || !locale.equals(isoLocale)) {
                Map<String, String> fresh = new HashMap<>(1024);
                for (Locale language : new Locale[] {Locale.ENGLISH, locale}) {
                    for (String iso : Locale.getISOCountries()) fresh.put(plain(new Locale("", iso).getDisplayCountry(language)), iso);
                }
                for (String entry : NAMES) {
                    int colon = entry.indexOf(':');
                    for (String known : entry.substring(colon + 1).split(",")) fresh.put(plain(known), entry.substring(0, colon));
                }
                isoByName = fresh;
                isoLocale = locale;
            }
            names = isoByName;
        }
        return names.get(plain(name));
    }

    /** The lower case English name of the country called {@code name} in English or the phone's language, else {@code name}. */
    static String englishName(String name) {
        String iso = isoOf(name.replace('-', ' '));
        if (iso == null) return name;
        for (String entry : NAMES) {
            if (iso.length() > 2 && entry.startsWith(iso + ':')) return entry.substring(iso.length() + 1).split(",")[0];
        }
        return new Locale("", iso).getDisplayCountry(Locale.ENGLISH).toLowerCase(Locale.ROOT);
    }

    /** Every country's code with its name in the phone's language, for a list of countries the app has none of. */
    public static Map<String, String> countries() {
        Map<String, String> countries = new HashMap<>(512);
        for (String iso : Locale.getISOCountries()) {
            if (of(iso) != null) countries.put(iso, new Locale("", iso).getDisplayCountry());
        }
        countries.put("GB-ENG", "England");
        countries.put("GB-SCT", "Scotland");
        countries.put("GB-WLS", "Wales");
        countries.put("GB-NIR", "Northern Ireland");
        return countries;
    }

    /** Lower case without accents, "&" as "and", other marks as one space. */
    static String plain(String name) {
        return Normalizer.normalize(name.toLowerCase(Locale.ROOT), Normalizer.Form.NFD).replaceAll("\\p{M}", "")
                .replace('\u0142', 'l').replace('\u0131', 'i').replace("\u00f8", "o").replace("&", " and ")
                .replaceAll("[^\\p{L}\\p{N}]+", " ").trim();
    }

    /** The key of {@code country} in "Hide countries in one sport". */
    public static String sportKey(String sport, String country) {
        return sport + SPORT_END + country;
    }

    /** The group of country {@code key}, or null when it can't tell. {@code label} is its name in the picker. */
    protected abstract String continent(String key, String label);

    @Override
    public String groupOf(String key, String label) {
        int end = key.indexOf(SPORT_END);
        // "slug:world" is a key of Sofascore, "football:US" one of a sport.
        if (end <= 0 || !CompetitionKinds.isSport(key.substring(0, end))) return continent(key, label);
        String group = continent(key.substring(end + 1), label);
        return group == null ? null : key.substring(0, end) + '/' + group;
    }

    private static String[] entry(String group) {
        String last = group.substring(group.indexOf('/') + 1);
        for (String[] known : GROUPS) if (known[0].equals(last)) return known;
        return null;
    }

    @Override
    public String groupLabel(String group) {
        String[] known = entry(group);
        return known != null ? known[1] : sports.groupLabel(group);
    }

    @Override
    public String wholeGroupLabel(String group) {
        String[] known = entry(group);
        return known != null ? known[2] : null;
    }

    @Override
    public String groupIcon(String group) {
        return entry(group) != null ? null : sports.groupIcon(group);
    }

    @Override
    public int groupOrder(String group) {
        String last = group.substring(group.indexOf('/') + 1);
        for (int i = 0; i < GROUPS.length; i++) if (GROUPS[i][0].equals(last)) return i;
        return sports.groupOrder(group);
    }
}
