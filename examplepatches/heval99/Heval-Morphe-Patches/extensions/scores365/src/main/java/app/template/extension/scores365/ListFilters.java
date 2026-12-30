package app.template.extension.scores365;

import android.util.Log;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

import app.template.extension.hevalcontrols.CompetitionGroups;
import app.template.extension.hevalcontrols.CompetitionKinds;
import app.template.extension.hevalcontrols.Continents;
import app.template.extension.hevalcontrols.CountryPicks;
import app.template.extension.hevalcontrols.HevalSettings;
import app.template.extension.hevalcontrols.NameRules;

/**
 * "Hidden competitions" and "Hidden countries" for 365Scores. The parsed games response
 * ({@code com.scores365.entitys.GamesObj}) has its {@code games} and {@code competitions} getters
 * patched to hand their map to {@link #filterGames(Object, Map)} and
 * {@link #filterCompetitions(Object, LinkedHashMap)}: a game of a hidden competition, or of a
 * competition whose country is hidden, is left out when the returned map is listed, and so is the
 * competition. Looking a game up by its id, and the updates the app writes into the map, go to the
 * response itself ({@link Listing}), so a match page opens and a followed match stays followed. An
 * empty pick is the stock behaviour.
 *
 * <p>"Hide competition types" and "Hide competitions by name" (2026-12-24) are further {@link Rules} of the
 * same two lists: women's by the app's own {@code CompetitionObj.isFemale()}, youth, reserves and the user's
 * words by the competition's name.
 *
 * <p>The picker is sorted by sport and kind ({@link Scores365Kinds}, 2026-12-24) from the competition's own fields: its
 * sport, {@code isFemale()}, whether national teams play in it and whether its country is one. A whole kind can be picked.
 *
 * <p>Keys: a competition by its id (as in {@code GameObj.getCompetitionID()} and the
 * {@code competitions} map), a country by its id ({@code CompetitionObj.getCid()}). The picker
 * learns its options from the responses the app loads: {@link #filterCompetitions} reports every
 * competition ("country · name") and country it sees. Because this is a getter of the shared
 * response type, a hidden competition is also gone from any team or competition page's match list;
 * standings, news, search and notifications are not filtered.
 *
 * <p>Every entry point fails open (returns its input) on any error.
 */
@SuppressWarnings("unused")
public final class ListFilters {
    private static final String TAG = "Morphe-365Filters";

    public static final String COMPETITIONS = "scores365.hidden_competitions";
    public static final String COUNTRIES = "scores365.hidden_countries";
    /** "Hide countries in one sport": keys are the sport's slug, ":" and the country's id. */
    public static final String SPORT_COUNTRIES = "scores365.hidden_countries_sport";
    public static final String WOMEN = "scores365.hide_women";
    public static final String YOUTH = "scores365.hide_youth";
    public static final String RESERVES = "scores365.hide_reserves";
    public static final String FRIENDLIES = "scores365.hide_friendlies";
    public static final String LOWER = "scores365.hide_lower";
    public static final String NAMES = "scores365.hide_names";

    private static final String SEPARATOR = " · ";

    /** Each competition's sport and kind. */
    static final CompetitionGroups GROUPS = new CompetitionGroups(COMPETITIONS);
    /** Country id to its Continents group, from every response. */
    static final Map<Integer, String> CONTINENTS = new ConcurrentHashMap<>();

    private ListFilters() { }

    // The first response the app loads names the picker's groups.
    static {
        HevalSettings.setOptionGroupProvider(COMPETITIONS, Scores365Kinds.INSTANCE);
        HevalSettings.setOptionGroupProvider(COUNTRIES, Scores365Countries.INSTANCE);
        HevalSettings.setOptionGroupProvider(SPORT_COUNTRIES, Scores365Countries.INSTANCE);
    }

    private static final Map<Object, Boolean> REPORTED = Collections.synchronizedMap(new WeakHashMap<Object, Boolean>());

    private static volatile boolean failed;
    private static volatile Method competitionIdOfGame;
    private static volatile Method countryIdOfCompetition;
    private static volatile Method womenOfCompetition;
    private static volatile Method sportIdOfCompetition;
    private static volatile Method nameMethod;
    private static volatile Field competitionsField;
    private static volatile Field countriesField;
    private static volatile Field gamesField;

    /** What the user hides, read once per list so one list never mixes two answers. */
    static final class Rules {
        final Set<String> competitions;
        final CountryPicks countries;
        final boolean women, youth, reserves, friendlies, lower, names;

        Rules(Set<String> competitions, CountryPicks countries, boolean women, boolean youth, boolean reserves,
              boolean friendlies, boolean lower, boolean names) {
            this.competitions = competitions;
            this.countries = countries;
            this.women = women;
            this.youth = youth;
            this.reserves = reserves;
            this.friendlies = friendlies;
            this.lower = lower;
            this.names = names;
        }

        static Rules read() {
            return new Rules(HevalSettings.getHidden(COMPETITIONS), CountryPicks.read(COUNTRIES, SPORT_COUNTRIES),
                    HevalSettings.isEnabled(WOMEN), HevalSettings.isEnabled(YOUTH), HevalSettings.isEnabled(RESERVES),
                    HevalSettings.isEnabled(FRIENDLIES), HevalSettings.isEnabled(LOWER),
                    !HevalSettings.getHidden(NAMES).isEmpty());
        }

        /** Nothing is hidden: the stock map is returned as it is. */
        boolean none() {
            return competitions.isEmpty() && countries.none() && !women && !youth && !reserves && !friendlies && !lower && !names;
        }
    }

    /** Patched into GamesObj.getGames()'s return: {@code games} without the hidden competitions' games. */
    public static Map filterGames(Object response, Map games) {
        try {
            if (response == null || games == null || games.isEmpty()) return games;
            Rules rules = Rules.read();
            if (rules.none()) return games;
            Map<?, ?> competitions = competitionsOf(response);
            // The groups must be known before the first game is asked about.
            if (competitions != null && (GROUPS.anyPicked(rules.competitions) || !rules.countries.none() || rules.lower)) report(response, competitions);
            return gamesView(games, competitions, rules);
        } catch (Throwable failure) {
            Log.w(TAG, "games filter failed open: " + failure);
            return games;
        }
    }

    /**
     * Patched into GamesObj.getCompetitions()'s return: reports the competitions and countries the
     * app shows (for the pickers), then returns {@code competitions} without the hidden ones.
     */
    public static LinkedHashMap filterCompetitions(Object response, LinkedHashMap competitions) {
        try {
            if (response == null || competitions == null) return competitions;
            report(response, competitions);
            Rules rules = Rules.read();
            if (rules.none() || competitions.isEmpty()) return competitions;
            return competitionsView(competitions, rules);
        } catch (Throwable failure) {
            Log.w(TAG, "competitions filter failed open: " + failure);
            return competitions;
        }
    }

    /**
     * Patched into GamesObj.getCountries()'s return: {@code countries} without the hidden ones, the rows of
     * "All scores". The app asks for it once per match to look a country up, so nothing is worked out until
     * the countries are listed.
     */
    public static LinkedHashMap filterCountries(Object response, LinkedHashMap countries) {
        try {
            if (response == null || countries == null || countries.isEmpty()) return countries;
            Rules rules = Rules.read();
            return rules.none() ? countries : countriesView(response, countries, competitionsOf(response), rules);
        } catch (Throwable failure) {
            Log.w(TAG, "countries filter failed open: " + failure);
            return countries;
        }
    }

    /**
     * Patched into the builder of "All scores": whether the response really has no games. It comes with the games of the
     * first country only, the others are loaded when their row is opened, and without games the app builds
     * no rows at all. So with that country hidden the screen said there are no games on this day (2026-12-24).
     */
    public static boolean noGames(List<?> games, Object response) {
        return noGames(games, response, null);
    }

    /** {@code rules} are the settings now when null. */
    static boolean noGames(List<?> games, Object response, Rules rules) {
        boolean none = games.isEmpty();
        try {
            return none && (response == null || (rules == null ? Rules.read() : rules).none() || gamesOf(response).isEmpty());
        } catch (Throwable failure) {
            Log.w(TAG, "games of a response not read: " + failure);
            return none;
        }
    }

    /** The response's raw {@code games}, the hidden ones included. */
    static Map<?, ?> gamesOf(Object response) throws Exception {
        Field field = gamesField;
        if (field == null) {
            field = fieldOf(response, "games");
            gamesField = field;
        }
        Map<?, ?> games = (Map<?, ?>) field.get(response);
        return games == null ? Collections.emptyMap() : games;
    }

    /** A country goes when all its competitions here are hidden, or without any, when it is picked itself. */
    static LinkedHashMap countriesView(final Object response, Map countries, final Map<?, ?> competitions, final Rules rules) {
        return new Listing.Linked(countries, new Listing.Hidden() {
            /** Country id to whether one of its competitions is shown. */
            private Map<Integer, Boolean> shown;

            @Override
            public boolean test(Object id, Object country) {
                try {
                    if (country == null) return false;
                    if (shown == null) {
                        // The continents must be known before the first competition is asked about.
                        if (response != null && competitions != null) report(response, competitions);
                        shown = shownCountries(competitions, rules);
                    }
                    Boolean known = shown.get(id);
                    return known != null ? !known : rules.countries.hides(String.valueOf(id), continentOf((Integer) id, country), null);
                } catch (Throwable failure) {
                    return shown(failure);
                }
            }
        });
    }

    private static Map<Integer, Boolean> shownCountries(Map<?, ?> competitions, Rules rules) throws Exception {
        Map<Integer, Boolean> shown = new HashMap<>();
        if (competitions == null) return shown;
        for (Object entry : competitions.entrySet().toArray()) {
            Map.Entry<?, ?> pair = (Map.Entry<?, ?>) entry;
            if (pair.getValue() == null) continue;
            int country = countryIdOf(pair.getValue());
            if (!Boolean.TRUE.equals(shown.get(country))) shown.put(country, !hiddenCompetition(pair.getKey(), pair.getValue(), rules));
        }
        return shown;
    }

    /** The {@link Continents} group of a country, also of one no competition has named yet. */
    private static String continentOf(int id, Object country) throws Exception {
        String group = CONTINENTS.get(id);
        if (group == null) {
            group = Scores365Countries.group(isTrue(country, "isInternational"), isTrue(country, "isCountryNotReal"), nameOf(country));
            if (group != null) CONTINENTS.put(id, group);
        }
        return group;
    }

    static Map gamesView(Map games, final Map<?, ?> competitions, final Rules rules) {
        // The app lists the games several times and a competition has many, so each competition is asked once.
        final Map<Integer, Boolean> answers = new ConcurrentHashMap<>();
        return new Listing(games, new Listing.Hidden() {
            @Override
            public boolean test(Object id, Object game) {
                try {
                    if (game == null) return false;
                    Method method = competitionIdOfGame;
                    if (method == null) {
                        method = game.getClass().getMethod("getCompetitionID");
                        competitionIdOfGame = method;
                    }
                    int competitionId = (Integer) method.invoke(game);
                    Boolean known = answers.get(competitionId);
                    if (known != null) return known;
                    Object competition = competitions == null ? null : competitions.get(competitionId);
                    boolean hidden = hiddenCompetition(competitionId, competition, rules);
                    // A competition the response has not got yet is asked again.
                    if (competition != null) answers.put(competitionId, hidden);
                    return hidden;
                } catch (Throwable failure) {
                    return shown(failure);
                }
            }
        });
    }

    static LinkedHashMap competitionsView(Map competitions, final Rules rules) {
        return new Listing.Linked(competitions, new Listing.Hidden() {
            @Override
            public boolean test(Object id, Object competition) {
                try {
                    return hiddenCompetition(id, competition, rules);
                } catch (Throwable failure) {
                    return shown(failure);
                }
            }
        });
    }

    /** An entry that can't be read is listed as in the stock app. */
    private static boolean shown(Throwable failure) {
        if (!failed) {
            failed = true;
            Log.w(TAG, "an entry could not be read: " + failure.getClass().getName());
        }
        return false;
    }

    private static boolean hiddenCompetition(Object id, Object competition, Rules rules) throws Exception {
        String key = String.valueOf(id);
        if (rules.competitions.contains(key) || GROUPS.isPicked(rules.competitions, key)) return true;
        if (competition == null) return false;
        if (!rules.countries.none()) {
            int country = countryIdOf(competition);
            if (rules.countries.hides(String.valueOf(country), CONTINENTS.get(country), sportOf(competition))) return true;
        }
        if (rules.women && isWomen(competition)) return true;
        if (rules.lower && isLower(key)) return true;
        if (!rules.youth && !rules.reserves && !rules.friendlies && !rules.names) return false;
        String name = nameOf(competition);
        return rules.youth && NameRules.isYouth(name) || rules.reserves && NameRules.isReserve(name)
                || rules.friendlies && NameRules.isFriendly(name)
                || rules.names && NameRules.matches(NAMES, name);
    }

    /** A second or lower league, which {@link #report} found out by its country and name. */
    private static boolean isLower(String key) {
        String group = GROUPS.of(key);
        return group != null && group.endsWith('/' + CompetitionKinds.LOWER);
    }

    /** The app's own mark; a failure shows the competition, is noted for the user and leaves the other rules working. */
    private static boolean isWomen(Object competition) {
        try {
            Method method = womenOfCompetition;
            if (method == null) {
                method = competition.getClass().getMethod("isFemale");
                womenOfCompetition = method;
            }
            return (Boolean) method.invoke(competition);
        } catch (Throwable failure) {
            HevalSettings.reportFailure(WOMEN, failure);
            return false;
        }
    }

    private static int countryIdOf(Object competition) throws Exception {
        Method method = countryIdOfCompetition;
        if (method == null) {
            method = competition.getClass().getMethod("getCid");
            countryIdOfCompetition = method;
        }
        return (Integer) method.invoke(competition);
    }

    /** The response's raw {@code competitions} map (the getter is patched, so the field is read). */
    private static Map<?, ?> competitionsOf(Object response) throws Exception {
        Field field = competitionsField;
        if (field == null) {
            field = fieldOf(response, "competitions");
            competitionsField = field;
        }
        return (Map<?, ?>) field.get(response);
    }

    private static Map<?, ?> countriesOf(Object response) throws Exception {
        Field field = countriesField;
        if (field == null) {
            field = fieldOf(response, "countries");
            countriesField = field;
        }
        return (Map<?, ?>) field.get(response);
    }

    /** A private field of the response type; the app also hands out subclasses of it. */
    static Field fieldOf(Object response, String name) throws NoSuchFieldException {
        for (Class<?> type = response.getClass(); type != null; type = type.getSuperclass()) {
            try {
                Field field = type.getDeclaredField(name);
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException inherited) {
                // Look in the class above.
            }
        }
        throw new NoSuchFieldException(name);
    }

    private static String nameOf(Object entity) throws Exception {
        Method method = nameMethod;
        if (method == null) {
            method = entity.getClass().getMethod("getName");
            nameMethod = method;
        }
        Object name = method.invoke(entity);
        return name == null ? "" : name.toString();
    }

    /** Notes the sport and kind of a competition; a failure leaves it unsorted. */
    private static void learnGroup(String key, Object competition, Object countryObj, String country, String name) {
        try {
            if (countryObj == null) return;
            String sport = sportOf(competition);
            boolean international = isTrue(countryObj, "isInternational"), notReal = isTrue(countryObj, "isCountryNotReal");
            String group = Scores365Countries.group(international, notReal, country);
            int id = countryIdOf(competition);
            CONTINENTS.put(id, group);
            HevalSettings.reportOptionGroup(COUNTRIES, String.valueOf(id), group);
            if (sport == null) return;
            if (Continents.isCountry(group) && !country.isEmpty()) {
                String sportKey = Continents.sportKey(sport, String.valueOf(id));
                HevalSettings.reportOptionsSeen(SPORT_COUNTRIES, sportKey, country);
                HevalSettings.reportOptionGroup(SPORT_COUNTRIES, sportKey, sport + '/' + group);
            }
            GROUPS.learn(key, sport, kind(isTrue(competition, "isFemale"), isTrue(competition, "isCompetitorTypeNational"),
                    international, notReal && group.equals(Continents.TOURS), country, name));
            GROUPS.report(key);
        } catch (Throwable failure) {
            HevalSettings.reportFailure(COMPETITIONS, failure);
        }
    }

    /** The sport's slug, or null for one without a name here. */
    private static String sportOf(Object competition) throws Exception {
        Method method = sportIdOfCompetition;
        if (method == null) {
            method = competition.getClass().getMethod("getSid");
            sportIdOfCompetition = method;
        }
        return Scores365Kinds.sport((Integer) method.invoke(competition));
    }

    private static boolean isTrue(Object model, String getter) throws Exception {
        return (Boolean) model.getClass().getMethod(getter).invoke(model);
    }

    /** A country that is not real is a tour or a region the app files competitions under. */
    static CompetitionKinds.Kind kind(boolean female, boolean nationalTeams, boolean international, boolean notReal, String country, String name) {
        return CompetitionKinds.kind(female ? Boolean.TRUE : null, null, international || notReal ? (Boolean) nationalTeams : null,
                !international && !notReal, international ? "international" : country, name);
    }

    /** Tells the pickers which competitions and countries this response shows (once per response). */
    private static void report(Object response, Map<?, ?> competitions) throws Exception {
        if (REPORTED.put(competitions, Boolean.TRUE) != null) return;
        Map<?, ?> countries = countriesOf(response);
        for (Object entry : competitions.entrySet()) {
            Map.Entry<?, ?> pair = (Map.Entry<?, ?>) entry;
            Object competition = pair.getValue();
            if (competition == null) continue;
            String name = nameOf(competition);
            if (name.isEmpty()) continue;
            String country = "";
            Object countryObj = countries == null ? null : countries.get(countryIdOf(competition));
            if (countryObj != null) country = nameOf(countryObj);
            String key = String.valueOf(pair.getKey());
            learnGroup(key, competition, countryObj, country, name);
            HevalSettings.reportOptionsSeen(COMPETITIONS, key, country.isEmpty() ? name : country + SEPARATOR + name);
        }
        if (countries != null) {
            for (Object entry : countries.entrySet()) {
                Map.Entry<?, ?> pair = (Map.Entry<?, ?>) entry;
                if (pair.getValue() == null) continue;
                String name = nameOf(pair.getValue());
                if (!name.isEmpty()) HevalSettings.reportOptionsSeen(COUNTRIES, String.valueOf(pair.getKey()), name);
            }
        }
    }
}
