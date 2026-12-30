package app.template.extension.fotmob;

import android.app.Application;
import android.content.Context;
import android.util.Log;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.text.Collator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import app.template.extension.hevalcontrols.AppContext;
import app.template.extension.hevalcontrols.CountryPicks;
import app.template.extension.hevalcontrols.HevalSettings;

/**
 * "Hide countries" (Patch settings list {@code fotmob.hidden_countries}): drops the leagues of the
 * picked countries from the match lists, the leagues list and search. Keys are FotMob's league
 * country codes (FIFA three-letter codes; "INT" national-team competitions, "INT-2" club
 * competitions). Favourite leagues, and matches of favourite teams, always stay.
 *
 * <p>These are also the hooks of "Hide competitions" ({@code fotmob.hidden_competitions}, keys and
 * checks in CompetitionFilter): both patches share the hook sites, and each hook runs the list of
 * every patch that is in ({@link #patched()}, CompetitionFilter.patched()). A league goes when its
 * country or its competition is picked; favourites win over both. Since 2026-12-24 the hooks also ask
 * CompetitionRules ("Hide competition types", "Hide competitions by name", "Hide finished matches").
 *
 * <p>Every hook returns its argument unchanged while nothing is picked, and on any failure (stock
 * behaviour, the feature shows as failed). FotMob's models keep their field names (Gson and
 * kotlinx models; their methods are R8-renamed), so they are read by field name through
 * reflection. The hooks never change the app's objects: they build new lists and holders.
 */
@SuppressWarnings({"unused", "rawtypes", "unchecked"})
public final class CountryFilter {
    static final String LIST_ID = "fotmob.hidden_countries";
    private static final String TAG = "Morphe-FotMob";

    private static final String LIVE_MATCHES = "com.fotmob.models.LiveMatches";
    private static final String LEAGUE_MATCHES = "com.fotmob.models.LeagueMatches";
    private static final String LEAGUE = "com.fotmob.models.League";
    private static final String MATCH = "com.fotmob.models.Match";
    private static final String TEAM = "com.fotmob.models.Team";
    private static final String SEARCH = "com.fotmob.models.search.";

    /** League.FAVORITE_LEAGUE_ID and the pseudo codes League uses for favourites and staff picks. */
    private static final int FAVOURITE_LEAGUE_ID = -99;

    private static volatile Context context;
    private static final ConcurrentHashMap<String, Field> fields = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, Constructor<?>> constructors = new ConcurrentHashMap<>();

    /** The leagues offerCompetitions has offered. */
    private static final Set<Integer> offered = new HashSet<>();

    private CountryFilter() {
    }

    /**
     * Whether "Hide countries" is patched in. The patch rewrites this to return true; while it is
     * false the hooks skip countries (only "Hide competitions" is patched).
     */
    public static boolean patched() {
        return false;
    }

    /**
     * From ActivityHooks.register (FotMobApp.onCreate): the country picker's list and flags, and the
     * competition picker's logos and seeds (CompetitionFilter.init), for the patches that are in.
     */
    public static void init(Application application) {
        try {
            if (application != null) context = application.getApplicationContext();
            if (patched()) {
                HevalSettings.registerOptions(LIST_ID, CountrySeeds.NAMES);
                // The picker's flags (never saved, never used for filtering).
                HevalSettings.setOptionIconProvider(LIST_ID, CountryIcons.INSTANCE);
                HevalSettings.setOptionGroupProvider(LIST_ID, FotMobCountries.INSTANCE);
            }
        } catch (Throwable failure) {
            Log.w(TAG, "Country seeds not registered: " + failure.getClass().getName());
        }
        try {
            CompetitionFilter.init(context);
        } catch (Throwable failure) {
            Log.w(TAG, "Competition seeds not registered: " + failure.getClass().getName());
        }
    }

    /**
     * From the two favourites indexes FotMob builds (their constructors, right before the id set is
     * stored): the leagues and teams that always stay. FotMob's own set is only read.
     */
    public static void followedLeagues(Set ids) {
        try {
            if (ids != null) CountryData.followedLeagues(context(), ids);
        } catch (Throwable failure) {
            Log.w(TAG, "Favourite leagues not taken over: " + failure.getClass().getName());
        }
    }

    public static void followedTeams(Set ids) {
        try {
            if (ids != null) CountryData.followedTeams(context(), ids);
        } catch (Throwable failure) {
            Log.w(TAG, "Favourite teams not taken over: " + failure.getClass().getName());
        }
    }

    /** The picked countries right now; empty when "Hide countries" is not patched in. */
    private static CountryPicks countries() {
        return patched() ? CountryPicks.read(LIST_ID, null) : CountryPicks.NONE;
    }

    /** The same for a search, where "Only show picked countries" hides nothing. */
    private static CountryPicks searched() {
        CountryPicks picks = countries();
        return picks.only ? CountryPicks.NONE : picks;
    }

    // ---------------------------------------------------------------------------------------
    // Hook 1: match lists (LiveMatchesAndLeagueRank.<init>, the LiveMatches it stores)
    // ---------------------------------------------------------------------------------------

    /** A new LiveMatches without the hidden leagues; the cached original stays untouched. */
    public static Object filterLiveMatches(Object liveMatches) {
        if (liveMatches == null) return null;
        if (CompetitionFilter.patched()) offerCompetitions(liveMatches);
        CountryPicks hidden = countries();
        Set<String> competitions = CompetitionFilter.hidden();
        CompetitionRules rules = CompetitionRules.current();
        if (hidden.none() && competitions.isEmpty() && !rules.any() && !rules.finished) return liveMatches;
        try {
            Context app = context();
            return filterLiveMatches(app, liveMatches, hidden, competitions, rules, CountryData.favourites(app), System.currentTimeMillis());
        } catch (Throwable failure) {
            fail(failure);
            rules.failNames(failure);
            rules.failFinished(failure);
            return liveMatches;
        }
    }

    /** Offers the competitions of a match list in the picker, each league once per process. */
    private static void offerCompetitions(Object liveMatches) {
        try {
            List leagues = (List) field(LIVE_MATCHES, "leagueMatches").get(liveMatches);
            if (leagues == null) return;
            Context app = context();
            Map<String, String> seen = new HashMap<>();
            for (Object leagueMatches : leagues.toArray()) {
                Object league = leagueMatches == null ? null : field(LEAGUE_MATCHES, "league").get(leagueMatches);
                if (league == null) continue;
                int id = field(LEAGUE, "id").getInt(league);
                String code = (String) field(LEAGUE, "rawCountryCode").get(league);
                if (id == FAVOURITE_LEAGUE_ID || code == null || code.isEmpty() || isPseudoCode(code)) continue;
                synchronized (offered) {
                    if (!offered.add(id)) continue;
                }
                int parentId = field(LEAGUE, "parentId").getInt(league);
                Object matches = field(LEAGUE_MATCHES, "Matches").get(leagueMatches);
                learnKind(app, league, id, parentId, code, matches instanceof List ? ((List) matches).toArray() : new Object[0]);
                String name = (String) field(LEAGUE, "nameNoLocalization").get(league);
                String parent = parentId > 0 ? (String) field(LEAGUE, "parentName").get(league) : null;
                String label = CompetitionFilter.label(countryLabel(app, code, id, parentId), competitionName(parent, name));
                String key = CompetitionFilter.key(id, parentId);
                if (key != null && label != null) seen.put(key, label);
            }
            CompetitionFilter.reportSeen(app, seen);
        } catch (Throwable failure) {
            // Only the picker misses them; the leagues list offers them too.
            Log.w(TAG, "Competitions of a match list not offered: " + failure.getClass().getName());
        }
    }

    static Object filterLiveMatches(Context app, Object liveMatches, CountryPicks hidden, Set<String> competitions,
                                    CompetitionRules rules, CountryData.Favourites favourites, long now) throws Exception {
        List leagues = (List) field(LIVE_MATCHES, "leagueMatches").get(liveMatches);
        if (leagues == null || leagues.isEmpty()) return liveMatches;
        List<Object> kept = new ArrayList<>(leagues.size());
        boolean changed = false;
        for (Object leagueMatches : leagues.toArray()) {
            Object result = filterLeagueMatches(app, leagueMatches, hidden, competitions, rules, favourites, now);
            if (result != leagueMatches) changed = true;
            if (result != null) kept.add(result);
        }
        if (!changed) return liveMatches;
        return constructor(LIVE_MATCHES, List.class).newInstance(kept);
    }

    /**
     * The LeagueMatches itself, null to drop it, or a copy: with only the favourite teams' matches when the
     * competition is hidden, else without the finished ones of the other teams.
     */
    private static Object filterLeagueMatches(Context app, Object leagueMatches, CountryPicks hidden, Set<String> competitions,
                                              CompetitionRules rules, CountryData.Favourites favourites, long now) throws Exception {
        if (leagueMatches == null) return null;
        Object league = field(LEAGUE_MATCHES, "league").get(leagueMatches);
        if (league == null) return leagueMatches;
        String code = (String) field(LEAGUE, "rawCountryCode").get(league);
        int id = field(LEAGUE, "id").getInt(league);
        int parentId = field(LEAGUE, "parentId").getInt(league);
        CountryData.learn(id, code);
        CompetitionFilter.learnParent(id, parentId);
        if (favourites.league(id, parentId)) return leagueMatches;
        Object matches = field(LEAGUE_MATCHES, "Matches").get(leagueMatches);
        Object[] all = matches instanceof List ? ((List) matches).toArray() : new Object[0];
        if (CompetitionFilter.GROUPS.anyPicked(competitions)) learnKind(app, league, id, parentId, code, all);
        boolean drop = CompetitionFilter.isHidden(competitions, id, parentId) || isHidden(app, hidden, code, id, parentId)
                || isHiddenByRules(rules, league, id, all);
        if (!drop && !rules.finished) return leagueMatches;
        List<Object> kept = new ArrayList<>(all.length);
        for (Object match : all) {
            if (match != null && (favourites.team(teamId(field(MATCH, "HomeTeam").get(match)))
                    || favourites.team(teamId(field(MATCH, "AwayTeam").get(match)))
                    || !drop && !isFinishedToday(rules, match, now))) {
                kept.add(match);
            }
        }
        if (!drop && all.length == 0) return leagueMatches;
        if (kept.isEmpty()) return null;
        if (kept.size() == all.length) return leagueMatches;
        // 242 made LeagueMatches a Kotlin class with final fields: (Collator, League, List, int sortPriority).
        return constructor(LEAGUE_MATCHES, Collator.class, league.getClass(), List.class, int.class)
                .newInstance(Collator.getInstance(), league, new ArrayList<>(kept),
                        field(LEAGUE_MATCHES, "sortPriority").getInt(leagueMatches));
    }

    /** Notes the kind of a league of the leagues list or of a match list ({@code matches}); a failure leaves it unsorted. */
    private static void learnKind(Context app, Object league, int id, int parentId, String code, Object[] matches) {
        try {
            // A stage counts for its competition, whose name decides: "Super League Relegation Cup" is no cup.
            String parent = parentId > 0 ? (String) field(LEAGUE, "parentName").get(league) : null;
            CompetitionFilter.learnKind(app, id, parentId, code, field(LEAGUE, "female").getBoolean(league) || areWomensTeams(matches),
                    competitionName(parent, (String) field(LEAGUE, "nameNoLocalization").get(league)));
        } catch (Throwable failure) {
            HevalSettings.reportFailure(CompetitionFilter.LIST_ID, failure);
        }
    }

    /** The name of the competition a stage belongs to, else its own. */
    static String competitionName(String parent, String name) {
        return parent == null || parent.isEmpty() ? name : parent;
    }

    private static int teamId(Object team) throws Exception {
        return team == null ? 0 : field(TEAM, "id").getInt(team);
    }

    /** "Hide finished matches"; a match that cannot be read stays. */
    private static boolean isFinishedToday(CompetitionRules rules, Object match, long now) {
        try {
            Object status = field(MATCH, "StatusOfMatch").get(match);
            Date kickoff = (Date) field(MATCH, "matchDate").get(match);
            return status instanceof Enum && kickoff != null
                    && CompetitionRules.finishedToday(((Enum) status).name(), kickoff.getTime(), now);
        } catch (Throwable failure) {
            rules.failFinished(failure);
            return false;
        }
    }

    /**
     * Whether the competition rules hide this league. The leagues list marks women's leagues; a match list
     * marks the teams of its matches instead ({@code matches}, empty in the leagues list). A failure is the
     * rules' own: the league stays and the picked countries and competitions still work.
     */
    private static boolean isHiddenByRules(CompetitionRules rules, Object league, int id, Object[] matches) {
        if (!rules.any() || id == FAVOURITE_LEAGUE_ID) return false;
        try {
            boolean female = (rules.women || rules.lower) && (field(LEAGUE, "female").getBoolean(league) || areWomensTeams(matches));
            String[] names = {(String) field(LEAGUE, "nameNoLocalization").get(league), (String) field(LEAGUE, "parentName").get(league)};
            String[] shown = rules.words == null ? new String[0] : new String[] {
                    (String) FotMobModels.method(league.getClass(), "League.shownName").invoke(league),
                    (String) FotMobModels.method(league.getClass(), "League.shownParentName").invoke(league)};
            return rules.hides(female, (String) field(LEAGUE, "rawCountryCode").get(league), names, shown);
        } catch (Throwable failure) {
            rules.failNames(failure);
            return false;
        }
    }

    /** The parser gives every team of a match list its league's gender, so the first team answers for all. */
    private static boolean areWomensTeams(Object[] matches) throws Exception {
        for (Object match : matches) {
            Object team = match == null ? null : field(MATCH, "HomeTeam").get(match);
            if (team != null) return "female".equalsIgnoreCase((String) field(TEAM, "gender").get(team));
        }
        return false;
    }

    /** The same for a search hit: {@code owner.translated} is the LocalizedName of the league {@code name}. */
    private static boolean isHiddenByRules(CompetitionRules rules, String code, String name, String className, String translated, Object owner) {
        if (!rules.any()) return false;
        try {
            Object localized = rules.words == null ? null : field(className, translated).get(owner);
            String shown = localized == null ? null
                    : (String) FotMobModels.method(localized.getClass(), "LocalizedName.shown").invoke(localized);
            return rules.hides(false, code, new String[] {name}, new String[] {shown});
        } catch (Throwable failure) {
            rules.failNames(failure);
            return false;
        }
    }

    // ---------------------------------------------------------------------------------------
    // Hook 2: the leagues list (LeagueConverter.convert): the Leagues tab and onboarding
    // ---------------------------------------------------------------------------------------

    /**
     * Reports every country and competition of the list to the pickers and remembers each league's
     * country, then drops the hidden ones (favourites stay). If that would leave nothing, the full
     * list stays, so the Leagues tab is never empty.
     */
    public static List filterLeagues(List leagues) {
        if (leagues == null || leagues.isEmpty()) return leagues;
        boolean reportCountries = patched();
        boolean reportCompetitions = CompetitionFilter.patched();
        CompetitionRules rules = CompetitionRules.current();
        if (!reportCountries && !reportCompetitions && !rules.any()) return leagues;
        try {
            Context app = context();
            Object[] all = leagues.toArray();
            Map<Integer, String> fresh = new HashMap<>(all.length * 2);
            Map<String, String> seen = new HashMap<>();
            Map<String, String> seenCompetitions = new HashMap<>(all.length * 2);
            for (Object league : all) {
                if (league == null) continue;
                String code = (String) field(LEAGUE, "rawCountryCode").get(league);
                // Staff picks are copies of leagues listed under their own country too, and carry the
                // picks group's name, not their country's.
                if (code == null || code.isEmpty() || isPseudoCode(code) || field(LEAGUE, "isSuggested").getBoolean(league)) continue;
                int id = field(LEAGUE, "id").getInt(league);
                if (id > 0) fresh.put(id, code);
                String countryName = (String) field(LEAGUE, "countryName").get(league);
                if (!seen.containsKey(code)) {
                    String label = CountrySeeds.NAMES.get(code);
                    if (label == null) label = countryName;
                    seen.put(code, label);
                }
                String key = CompetitionFilter.key(id, field(LEAGUE, "parentId").getInt(league));
                String label = CompetitionFilter.label(CompetitionFilter.countryLabel(code, countryName),
                        (String) field(LEAGUE, "nameNoLocalization").get(league));
                if (key != null && label != null) seenCompetitions.put(key, label);
            }
            CountryData.remember(app, fresh);
            if (reportCompetitions) {
                for (Object league : all) {
                    if (league == null) continue;
                    learnKind(app, league, field(LEAGUE, "id").getInt(league), field(LEAGUE, "parentId").getInt(league),
                            (String) field(LEAGUE, "rawCountryCode").get(league), new Object[0]);
                }
            }
            if (reportCountries) HevalSettings.reportOptionsSeen(LIST_ID, seen);
            if (reportCompetitions) CompetitionFilter.reportSeen(app, seenCompetitions);

            CountryPicks hidden = countries();
            Set<String> competitions = CompetitionFilter.hidden();
            if (hidden.none() && competitions.isEmpty() && !rules.any()) return leagues;
            return filterLeagues(app, leagues, hidden, competitions, rules, CountryData.favourites(app));
        } catch (Throwable failure) {
            fail(failure);
            rules.failNames(failure);
            return leagues;
        }
    }

    static List filterLeagues(Context app, List leagues, CountryPicks hidden, Set<String> competitions,
                              CompetitionRules rules, CountryData.Favourites favourites) throws Exception {
        Object[] all = leagues.toArray();
        List<Object> kept = new ArrayList<>(all.length);
        for (Object league : all) {
            if (league == null) continue;
            String code = (String) field(LEAGUE, "rawCountryCode").get(league);
            int id = field(LEAGUE, "id").getInt(league);
            int parentId = field(LEAGUE, "parentId").getInt(league);
            boolean drop = CompetitionFilter.isHidden(competitions, id, parentId) || isHidden(app, hidden, code, id, parentId)
                    || isHiddenByRules(rules, league, id, new Object[0]);
            if (!drop || favourites.league(id, parentId)) kept.add(league);
        }
        return kept.size() == all.length || kept.isEmpty() ? leagues : kept;
    }

    // ---------------------------------------------------------------------------------------
    // Hook 3: search (the Suggestion constructors' leagueSuggestions/teamSuggestions/matchesSuggestions)
    // ---------------------------------------------------------------------------------------

    private interface Keep {
        boolean keep(Object item) throws Exception;
    }

    /**
     * List<LeagueSuggestions>: drops league hits of hidden countries (their payload's countryCode)
     * and of hidden competitions (their id); every league hit is offered in the competition picker.
     */
    public static List filterLeagueSuggestions(List groups) {
        final CountryPicks hidden = searched();
        final Set<String> competitions = CompetitionFilter.hidden();
        final boolean report = CompetitionFilter.patched();
        final CompetitionRules rules = CompetitionRules.current();
        final boolean hides = !hidden.none() || !competitions.isEmpty() || rules.any();
        if (!hides && !report || groups == null || groups.isEmpty()) return groups;
        try {
            final Context app = context();
            final Map<String, String> seen = new HashMap<>();
            final CountryData.Favourites favourites = hides ? CountryData.favourites(app) : CountryData.Favourites.NONE;
            List result = filterGroups(groups, "LeagueSuggestions", "leagues", new Keep() {
                @Override
                public boolean keep(Object hit) throws Exception {
                    String nameAndId = (String) field(SEARCH + "LeagueSuggestion", "nameAndId").get(hit);
                    int id = idOf(nameAndId);
                    Object payload = field(SEARCH + "LeagueSuggestion", "payload").get(hit);
                    String code = payload == null ? null : (String) field(SEARCH + "LeagueSuggestionPayload", "countryCode").get(payload);
                    CountryData.learn(id, code);
                    if (report && id > 0) {
                        CompetitionFilter.learnKind(app, id, 0, code, false, nameOf(nameAndId));
                        String label = CompetitionFilter.label(countryLabel(app, code, id, 0), nameOf(nameAndId));
                        if (label != null) seen.put(Integer.toString(id), label);
                    }
                    boolean drop = CompetitionFilter.isHidden(competitions, id, 0) || isHidden(app, hidden, code, id, 0)
                            || isHiddenByRules(rules, code, nameOf(nameAndId), SEARCH + "LeagueSuggestion", "translatedName", hit);
                    return !drop || favourites.league(id, 0);
                }
            });
            if (report) CompetitionFilter.reportSeen(app, seen);
            return result;
        } catch (Throwable failure) {
            fail(failure);
            rules.failNames(failure);
            return groups;
        }
    }

    /** List<TeamSuggestions>: drops teams whose league is hidden or of a hidden country (favourites stay). */
    public static List filterTeamSuggestions(List groups) {
        final CountryPicks hidden = searched();
        final Set<String> competitions = CompetitionFilter.hidden();
        final CompetitionRules rules = CompetitionRules.current();
        if (hidden.none() && competitions.isEmpty() && !rules.any() || groups == null || groups.isEmpty()) return groups;
        try {
            final Context app = context();
            final CountryData.Favourites favourites = CountryData.favourites(app);
            return filterGroups(groups, "TeamSuggestions", "teams", new Keep() {
                @Override
                public boolean keep(Object hit) throws Exception {
                    if (favourites.team(idOf((String) field(SEARCH + "TeamSuggestion", "nameAndId").get(hit)))) return true;
                    Object payload = field(SEARCH + "TeamSuggestion", "payload").get(hit);
                    if (payload == null) return true;
                    int league = CountryData.parseInt((String) field(SEARCH + "TeamSuggestionPayload", "leagueId").get(payload));
                    if (CompetitionFilter.GROUPS.anyPicked(competitions)) {
                        CompetitionFilter.learnKind(app, league, 0, null, false, (String) field(SEARCH + "TeamSuggestionPayload", "leagueName").get(payload));
                    }
                    boolean drop = CompetitionFilter.isHidden(competitions, league, 0) || isLeagueIdHidden(app, hidden, league)
                            || isHiddenByRules(rules, CountryData.code(app, league), (String) field(SEARCH + "TeamSuggestionPayload", "leagueName").get(payload),
                            SEARCH + "TeamSuggestion", "translatedLeagueName", hit);
                    return !drop || favourites.league(league, 0);
                }
            });
        } catch (Throwable failure) {
            fail(failure);
            rules.failNames(failure);
            return groups;
        }
    }

    /** List<MatchSuggestions>: drops matches of hidden leagues and countries unless a favourite team plays. */
    public static List filterMatchSuggestions(List groups) {
        final CountryPicks hidden = searched();
        final Set<String> competitions = CompetitionFilter.hidden();
        final CompetitionRules rules = CompetitionRules.current();
        if (hidden.none() && competitions.isEmpty() && !rules.any() || groups == null || groups.isEmpty()) return groups;
        try {
            final Context app = context();
            final CountryData.Favourites favourites = CountryData.favourites(app);
            final String payloadClass = SEARCH + "MatchSuggestionPayload";
            return filterGroups(groups, "MatchSuggestions", "matches", new Keep() {
                @Override
                public boolean keep(Object hit) throws Exception {
                    Object payload = field(SEARCH + "MatchSuggestion", "payload").get(hit);
                    if (payload == null) return true;
                    int league = CountryData.parseInt((String) field(payloadClass, "leagueId").get(payload));
                    if (CompetitionFilter.GROUPS.anyPicked(competitions)) {
                        CompetitionFilter.learnKind(app, league, 0, null, false, (String) field(payloadClass, "leagueName").get(payload));
                    }
                    boolean drop = CompetitionFilter.isHidden(competitions, league, 0) || isLeagueIdHidden(app, hidden, league)
                            || isHiddenByRules(rules, CountryData.code(app, league), (String) field(payloadClass, "leagueName").get(payload),
                            payloadClass, "translatedLeagueName", payload);
                    if (!drop || favourites.league(league, 0)) return true;
                    return favourites.team(CountryData.parseInt((String) field(payloadClass, "homeTeamId").get(payload)))
                            || favourites.team(CountryData.parseInt((String) field(payloadClass, "awayTeamId").get(payload)));
                }
            });
        } catch (Throwable failure) {
            fail(failure);
            rules.failNames(failure);
            return groups;
        }
    }

    /** Rebuilds each group holder (constructor(List)) whose hit list lost an item. */
    private static List filterGroups(List groups, String holder, String listField, Keep keep) throws Exception {
        String holderClass = SEARCH + holder;
        Object[] all = groups.toArray();
        List<Object> result = new ArrayList<>(all.length);
        boolean changed = false;
        for (Object group : all) {
            List hits = group == null ? null : (List) field(holderClass, listField).get(group);
            if (hits == null || hits.isEmpty()) {
                result.add(group);
                continue;
            }
            Object[] items = hits.toArray();
            List<Object> kept = new ArrayList<>(items.length);
            for (Object item : items) {
                if (item == null || keep.keep(item)) kept.add(item);
            }
            if (kept.size() == items.length) {
                result.add(group);
            } else {
                changed = true;
                result.add(newHolder(holderClass, kept));
            }
        }
        return changed ? result : groups;
    }

    /** "Name|123" -> 123. */
    private static int idOf(String nameAndId) {
        if (nameAndId == null) return 0;
        int bar = nameAndId.lastIndexOf('|');
        return bar < 0 ? 0 : CountryData.parseInt(nameAndId.substring(bar + 1));
    }

    /** "Name|123" -> "Name". */
    static String nameOf(String nameAndId) {
        if (nameAndId == null) return null;
        int bar = nameAndId.lastIndexOf('|');
        return bar < 0 ? nameAndId : nameAndId.substring(0, bar);
    }

    /**
     * The country part of a league's label. Search and match lists call every International league "INT",
     * so it is resolved by league id (then parent id); while that is unknown it is just "International".
     */
    static String countryLabel(Context app, String code, int id, int parentId) {
        if (code == null || code.isEmpty() || isPseudoCode(code)) return null;
        if (!CountrySeeds.INTERNATIONAL.equalsIgnoreCase(code)) return CompetitionFilter.countryLabel(code, null);
        String resolved = international(CountryData.code(app, id));
        if (resolved == null) resolved = international(CountryData.code(app, parentId));
        return resolved == null ? CompetitionFilter.INTERNATIONAL_LABEL : CompetitionFilter.countryLabel(resolved, null);
    }

    // ---------------------------------------------------------------------------------------
    // Decisions
    // ---------------------------------------------------------------------------------------

    /** The favourites group and the staff picks group are not countries. */
    static boolean isPseudoCode(String code) {
        return "AAA".equals(code) || "SELECTED".equals(code);
    }

    /**
     * Whether a league with this raw country code is hidden. A raw "INT" is resolved to "INT" or
     * "INT-2" by league id (then parent id); while that is unknown it is hidden only when both are.
     */
    private static boolean isHidden(Context app, CountryPicks hidden, String code, int id, int parentId) {
        if (code == null || code.isEmpty() || id == FAVOURITE_LEAGUE_ID || isPseudoCode(code)) return false;
        if (!CountrySeeds.INTERNATIONAL.equalsIgnoreCase(code)) return hides(hidden, code);
        String resolved = international(CountryData.code(app, id));
        if (resolved == null) resolved = international(CountryData.code(app, parentId));
        if (resolved == null) {
            return hides(hidden, CountrySeeds.INTERNATIONAL) && hides(hidden, CountrySeeds.INTERNATIONAL_CLUBS);
        }
        return hides(hidden, resolved);
    }

    private static boolean hides(CountryPicks hidden, String code) {
        return hidden.hides(code, FotMobCountries.continent(code), null);
    }

    private static String international(String code) {
        return CountrySeeds.INTERNATIONAL.equals(code) || CountrySeeds.INTERNATIONAL_CLUBS.equals(code) ? code : null;
    }

    /** Search names only the league id: hidden when its known country is (unknown leagues stay). */
    private static boolean isLeagueIdHidden(Context app, CountryPicks hidden, int league) {
        String code = CountryData.code(app, league);
        return code != null && !isPseudoCode(code) && hides(hidden, code);
    }

    // ---------------------------------------------------------------------------------------
    // Reflection and plumbing
    // ---------------------------------------------------------------------------------------

    static Context context() {
        Context current = context;
        if (current == null) {
            current = AppContext.currentApplication();
            if (current != null) context = current;
        }
        return current;
    }

    /**
     * The field {@code name} (its pre-R8 name, "rawCountryCode") of {@code className}. R8 renames the
     * model fields (243), so the real name is the one the patch resolved ({@link FotMobModels}).
     */
    private static Field field(String className, String name) throws Exception {
        String key = className + '#' + name;
        Field field = fields.get(key);
        if (field == null) {
            Class<?> owner = Class.forName(className, false, CountryFilter.class.getClassLoader());
            field = FotMobModels.field(owner, className.substring(className.lastIndexOf('.') + 1) + '.' + name);
            fields.put(key, field);
        }
        return field;
    }

    /**
     * A search group holder with {@code items}: 242 builds it from (List); 243 only keeps the kotlinx
     * constructor (int seen-bits, List), where bit 0 set means the list was given.
     */
    private static Object newHolder(String className, List<Object> items) throws Exception {
        try {
            return constructor(className, List.class).newInstance(items);
        } catch (NoSuchMethodException legacy) {
            return constructor(className, int.class, List.class).newInstance(1, items);
        }
    }

    private static Constructor<?> constructor(String className, Class<?>... parameters) throws Exception {
        StringBuilder name = new StringBuilder(className);
        for (Class<?> parameter : parameters) name.append('#').append(parameter.getName());
        String key = name.toString();
        Constructor<?> constructor = constructors.get(key);
        if (constructor == null) {
            constructor = Class.forName(className, false, CountryFilter.class.getClassLoader()).getDeclaredConstructor(parameters);
            constructor.setAccessible(true);
            constructors.put(key, constructor);
        }
        return constructor;
    }

    /** Reports the failure for every list whose patch is in (both share these hooks). */
    private static void fail(Throwable failure) {
        if (patched()) HevalSettings.reportFailure(LIST_ID, failure);
        if (CompetitionFilter.patched()) HevalSettings.reportFailure(CompetitionFilter.LIST_ID, failure);
    }
}
