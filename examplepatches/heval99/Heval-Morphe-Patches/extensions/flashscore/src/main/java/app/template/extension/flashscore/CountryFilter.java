package app.template.extension.flashscore;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import app.template.extension.hevalcontrols.CompetitionKinds;
import app.template.extension.hevalcontrols.Continents;
import app.template.extension.hevalcontrols.CountryPicks;
import app.template.extension.hevalcontrols.HevalSettings;
import app.template.extension.hevalcontrols.OptionIcons;

/**
 * "Hide countries" (2026-12-24): the lists {@value #LIST_ID} and {@value #SPORT_LIST_ID}, applied by
 * {@link CompetitionFilter} on its two hooks. The app only has the country's name, the first part of a league's header
 * ("ENGLAND"), in its own language, so a country's key is the ISO code of that name, or the name itself when it has none.
 * Tours and games ("ATP - SINGLES") are no countries and are not offered.
 */
final class CountryFilter {
    static final String LIST_ID = "flashscore.hidden_countries";
    static final String SPORT_LIST_ID = "flashscore.hidden_countries_sport";
    private static final String NAME = "name ";

    private static final Set<String> reported = new HashSet<>();

    private CountryFilter() { }

    static {
        HevalSettings.setOptionGroupProvider(LIST_ID, Countries.INSTANCE);
        HevalSettings.setOptionGroupProvider(SPORT_LIST_ID, Countries.INSTANCE);
        HevalSettings.setOptionIconProvider(LIST_ID, Countries.INSTANCE);
        HevalSettings.setOptionIconProvider(SPORT_LIST_ID, Countries.INSTANCE);
        if (HevalSettings.isPatchedIn(LIST_ID)) offerEveryCountry();
    }

    /**
     * The app has no list of countries and passes the hooks only once something is picked (SpoilerFree.legacyListsWanted),
     * so the pickers start with every country, in one sport for the ones most countries play. The rest comes once shown.
     */
    private static void offerEveryCountry() {
        Map<String, String> countries = Continents.countries(), inSport = new HashMap<>(2048);
        HevalSettings.registerOptions(LIST_ID, countries);
        for (String sport : new String[] {"football", "basketball", "ice-hockey", "handball", "volleyball"}) {
            for (Map.Entry<String, String> country : countries.entrySet()) inSport.put(Continents.sportKey(sport, country.getKey()), country.getValue());
        }
        HevalSettings.registerOptions(SPORT_LIST_ID, inSport);
    }

    static CountryPicks picks() {
        return CountryPicks.read(LIST_ID, SPORT_LIST_ID);
    }

    private static final Map<String, String> KEYS = new ConcurrentHashMap<>();

    /** The key of a header's first part in {@code sport}, or null when it is no country or region. */
    static String key(String sport, String prefix) {
        if (prefix == null || prefix.trim().isEmpty()) return null;
        // Asked for every match of a list; the names depend on the language.
        String asked = (FlashscoreKinds.isTours(sport) ? "tours " : "") + java.util.Locale.getDefault() + ' ' + prefix;
        String known = KEYS.get(asked);
        if (known == null) {
            String key = findKey(sport, prefix);
            known = key == null ? "" : key;
            if (KEYS.size() > 1000) KEYS.clear();
            KEYS.put(asked, known);
        }
        return known.isEmpty() ? null : known;
    }

    private static String findKey(String sport, String prefix) {
        if (CompetitionKinds.isRegion(prefix)) return NAME + prefix.trim().toLowerCase(java.util.Locale.ROOT);
        String iso = Continents.isoOf(prefix);
        if (iso != null) return iso;
        return FlashscoreKinds.isTours(sport) ? null : NAME + prefix.trim().toLowerCase(java.util.Locale.ROOT);
    }

    static String continent(String key) {
        if (key.startsWith(NAME)) return CompetitionKinds.isRegion(key.substring(NAME.length())) ? Continents.INTERNATIONAL : Continents.COUNTRY;
        String group = Continents.of(key);
        return group == null ? Continents.COUNTRY : group;
    }

    /** Whether the competitions of header {@code prefix} go. */
    static boolean hides(CountryPicks picks, String sport, String prefix) {
        if (picks.none()) return false;
        String key = key(sport, prefix);
        if (key == null) return false;
        String group = continent(key);
        // A header that is no known country may be "Europe" in a language nobody listed: "only show" must not take that away.
        if (key.startsWith(NAME) && group.equals(Continents.COUNTRY)) group = null;
        return picks.hides(key, group, sport);
    }

    /** Offers the country in the pickers, once per process and sport. */
    static void report(String sport, String prefix) {
        if (prefix == null) return;
        synchronized (reported) {
            if (!reported.add(sport + '\n' + prefix)) return;
        }
        String key = key(sport, prefix);
        if (key == null) return;
        HevalSettings.reportOptionsSeen(LIST_ID, key, title(prefix));
        if (sport != null && Continents.isCountry(continent(key))) {
            HevalSettings.reportOptionsSeen(SPORT_LIST_ID, Continents.sportKey(sport, key), title(prefix));
        }
    }

    /** "NORTH & CENTRAL AMERICA" as "North & Central America"; short ones ("USA") stay. */
    static String title(String prefix) {
        String text = prefix.trim();
        if (text.length() <= 3 || !text.equals(text.toUpperCase(Locale.ROOT))) return text;
        StringBuilder out = new StringBuilder(text.length());
        boolean start = true;
        for (char c : text.toLowerCase(Locale.ROOT).toCharArray()) {
            out.append(start ? Character.toUpperCase(c) : c);
            start = !Character.isLetterOrDigit(c) && c != '\'' && c != '\u2019';
        }
        return out.toString();
    }

    private static final class Countries extends Continents implements HevalSettings.OptionIconProvider {
        static final Countries INSTANCE = new Countries();

        private Countries() {
            super(FlashscoreKinds.INSTANCE);
        }

        @Override
        protected String continent(String key, String label) {
            return CountryFilter.continent(key);
        }

        @Override
        public String iconFor(String key) {
            switch (key.substring(key.indexOf(SPORT_END) + 1)) {
                case "GB-ENG":
                    return OptionIcons.ENGLAND;
                case "GB-SCT":
                    return OptionIcons.SCOTLAND;
                case "GB-WLS":
                    return OptionIcons.WALES;
                case "GB-NIR":
                    return OptionIcons.countryFlag("GB");
                default:
                    String flag = OptionIcons.countryFlag(key.substring(key.indexOf(SPORT_END) + 1));
                    return flag == null ? OptionIcons.GLOBE : flag;
            }
        }
    }
}
