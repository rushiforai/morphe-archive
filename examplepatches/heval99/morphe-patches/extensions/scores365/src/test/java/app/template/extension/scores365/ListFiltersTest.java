package app.template.extension.scores365;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import app.template.extension.hevalcontrols.CountryPicks;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

public class ListFiltersTest {
    public static final class Game {
        private final int competition;

        Game(int competition) {
            this.competition = competition;
        }

        public int getCompetitionID() {
            return competition;
        }
    }

    /** The app declares getName on the base class of its models. */
    public static class Entity {
        private final String name;
        int asked;

        Entity(String name) {
            this.name = name;
        }

        public String getName() {
            asked++;
            return name;
        }
    }

    public static final class Competition extends Entity {
        private final int country;
        private final boolean female;

        Competition(int country) {
            this(country, "League", false);
        }

        Competition(int country, String name, boolean female) {
            super(name);
            this.country = country;
            this.female = female;
        }

        public boolean isFemale() {
            return female;
        }

        public int getSid() {
            return 1;
        }

        public int getCid() {
            return country;
        }
    }

    private static final Set<String> NONE = Collections.emptySet();

    private final Map<Object, Object> competitions = new LinkedHashMap<>();
    private final Map<Object, Object> games = new LinkedHashMap<>();
    private final Game hidden = new Game(7);

    public ListFiltersTest() {
        competitions.put(7, new Competition(1));
        competitions.put(8, new Competition(2));
        games.put(100, new Game(8));
        games.put(101, hidden);
        games.put(102, new Game(8));
    }

    private static ListFilters.Rules rules(Set<String> competitions, Set<String> countries) {
        return new ListFilters.Rules(competitions, picks(countries), false, false, false, false, false, false);
    }

    private static CountryPicks picks(Set<String> countries) {
        return new CountryPicks(countries, false, NONE);
    }

    private static Set<String> set(String... values) {
        return new HashSet<>(Arrays.asList(values));
    }

    @Test
    public void listsLeaveHiddenGamesOut() {
        for (Map<?, ?> view : Arrays.asList(ListFilters.gamesView(games, competitions, rules(set("7"), NONE)),
                ListFilters.gamesView(games, competitions, rules(NONE, set("1"))))) {
            assertEquals(Arrays.<Object>asList(100, 102), new ArrayList<Object>(view.keySet()));
            assertEquals(2, view.size());
            assertEquals(2, view.values().size());
            assertFalse(view.containsValue(hidden));
            // The app copies the map before it builds "My scores".
            assertEquals(2, new LinkedHashMap<Object, Object>(view).size());
        }
        assertTrue(ListFilters.gamesView(games, competitions, rules(set("7", "8"), NONE)).isEmpty());
    }

    public static class GamesResponse {
        private LinkedHashMap<Object, Object> games = new LinkedHashMap<>();
    }

    /** "All scores" skips its rows without games, so games that are only hidden must count. */
    @Test
    public void hiddenGamesAreStillGames() throws Exception {
        GamesResponse response = new GamesResponse();
        assertTrue(ListFilters.gamesOf(response).isEmpty());
        response.games.put(101, hidden);
        assertEquals(1, ListFilters.gamesOf(response).size());
        response.games = null;
        assertTrue(ListFilters.gamesOf(response).isEmpty());
        assertFalse(ListFilters.noGames(Arrays.asList(hidden), response));
        ListFilters.Rules picked = rules(set("7"), NONE);
        assertTrue("truly empty", ListFilters.noGames(Collections.emptyList(), response, picked));
        response.games = new java.util.LinkedHashMap<>();
        response.games.put(101, hidden);
        assertFalse("all hidden", ListFilters.noGames(Collections.emptyList(), response, picked));
        // Nothing is hidden here (no picks in a unit test): the stock answer.
        assertTrue(ListFilters.noGames(Collections.emptyList(), response));
    }

    /** The daily check unfollows every match whose id is not in the map; the match page asks by id. */
    @Test
    public void aHiddenGameIsStillFoundByItsId() {
        Map view = ListFilters.gamesView(games, competitions, rules(set("7"), NONE));
        assertTrue(view.containsKey(101));
        assertTrue(view.keySet().contains(101));
        assertSame(hidden, view.get(101));
        assertFalse(view.containsKey(999));
        assertNull(view.get(999));
    }

    /** The app takes the match out of a one-match response without asking whether there is one. */
    @Test
    public void theOnlyMatchOfAResponseIsGivenToACallerThatExpectsIt() {
        Map view = ListFilters.gamesView(new LinkedHashMap<Object, Object>(Collections.singletonMap(101, hidden)), competitions, rules(set("7"), NONE));
        assertSame(hidden, ((Map.Entry<?, ?>) view.entrySet().iterator().next()).getValue());
        assertSame(hidden, view.values().iterator().next());
        // A list or an update that asks first gets nothing.
        for (Object game : view.values()) throw new AssertionError("listed " + game);
        assertTrue(view.isEmpty());
        // With a match to show, that one comes first.
        assertSame(games.get(100), ListFilters.gamesView(games, competitions, rules(set("7"), NONE)).values().iterator().next());
        Iterator<?> none = view.entrySet().iterator();
        none.next();
        try {
            none.next();
            throw new AssertionError("a second match");
        } catch (java.util.NoSuchElementException expected) {
            // One entry at most.
        }
    }

    @Test
    public void updatesReachTheAppsOwnMap() {
        Map view = ListFilters.gamesView(games, competitions, rules(set("7"), NONE));
        Game added = new Game(8);
        view.put(103, added);
        view.putAll(Collections.singletonMap(104, new Game(7)));
        view.remove(100);
        assertSame(added, games.get(103));
        assertTrue(games.containsKey(104));
        assertFalse(games.containsKey(100));
        assertEquals("the view is live", Arrays.<Object>asList(102, 103), new ArrayList<Object>(view.keySet()));
        Iterator<?> each = view.entrySet().iterator();
        each.next();
        each.remove();
        assertFalse(games.containsKey(102));
        assertTrue(games.containsKey(101));
    }

    @Test
    public void hiddenCompetitionsAreFoundButNotListed() {
        LinkedHashMap view = ListFilters.competitionsView(competitions, rules(NONE, set("1")));
        ArrayList<Object> walked = new ArrayList<>();
        ((LinkedHashMap<Object, Object>) view).forEach((id, competition) -> walked.add(id));
        assertEquals(Collections.<Object>singletonList(8), walked);
        assertEquals(Collections.<Object>singletonList(8), new ArrayList<Object>(view.keySet()));
        assertEquals(1, view.size());
        assertFalse(view.isEmpty());
        assertSame(competitions.get(7), view.get(7));
        assertTrue(view.containsKey(7));
        LinkedHashMap<Object, Object> copy = new LinkedHashMap<>();
        copy.putAll(view);
        assertEquals(1, copy.size());
        view.put(9, new Competition(3));
        view.putAll(Collections.singletonMap(10, new Competition(1)));
        assertTrue(competitions.containsKey(9) && competitions.containsKey(10));
        assertEquals(2, view.values().size());
    }

    public static final class Country extends Entity {
        Country(String name) {
            super(name);
        }

        public boolean isInternational() {
            return false;
        }

        public boolean isCountryNotReal() {
            return false;
        }
    }

    private ArrayList<Object> countries(ListFilters.Rules rules) {
        Map<Object, Object> countries = new LinkedHashMap<>();
        countries.put(1, new Country("Denmark"));
        countries.put(2, new Country("Brazil"));
        countries.put(3, new Country("Sweden"));
        LinkedHashMap view = ListFilters.countriesView(null, countries, competitions, rules);
        assertSame("a hidden country is still found by its id", countries.get(1), view.get(1));
        return new ArrayList<Object>(view.keySet());
    }

    @Test
    public void aCountryRowGoesWithItsPickOrItsLastCompetition() {
        assertEquals(Arrays.<Object>asList(2, 3), countries(rules(NONE, set("1"))));
        assertEquals("without competitions the pick decides", Arrays.<Object>asList(1, 2), countries(rules(NONE, set("3"))));
        assertEquals("so does its continent", Arrays.<Object>asList(1, 2), countries(rules(NONE, set("@europe"))));
        assertEquals("its only competition is hidden", Arrays.<Object>asList(2, 3), countries(rules(set("7"), NONE)));
        competitions.put(9, new Competition(1));
        assertEquals("another one is shown", Arrays.<Object>asList(1, 2, 3), countries(rules(set("7"), NONE)));
        assertEquals("one sport's pick hides its only sport", Arrays.<Object>asList(2, 3),
                countries(new ListFilters.Rules(NONE, new CountryPicks(NONE, false, set("football:1")), false, false, false, false, false, false)));
    }

    private static class Response {
        private final Map<Object, Object> countries = new LinkedHashMap<>();
    }

    private static final class PagedResponse extends Response { }

    @Test
    public void theResponsesFieldsAreFoundFromASubclass() throws Exception {
        PagedResponse response = new PagedResponse();
        assertSame(((Response) response).countries, ListFilters.fieldOf(response, "countries").get(response));
        try {
            ListFilters.fieldOf(response, "missing");
            throw new AssertionError("found a field that is not there");
        } catch (NoSuchFieldException expected) {
            // Reported by the caller.
        }
    }

    @Test
    public void anUnreadableGameStaysListed() {
        games.put(105, null);
        assertEquals(3, ListFilters.gamesView(games, competitions, rules(set("7"), NONE)).size());
    }

    @Test
    public void typesAreHiddenByTheAppsMarkOrTheName() {
        competitions.clear();
        competitions.put(1, new Competition(1, "Premier League", false));
        competitions.put(2, new Competition(1, "Super League", true));
        competitions.put(3, new Competition(1, "EURO U19", false));
        competitions.put(4, new Competition(1, "Reserve League", false));
        competitions.put(5, new Competition(1, "International Friendly", false));
        assertEquals(Arrays.<Object>asList(1, 3, 4, 5), listed(true, false, false, false));
        assertEquals(Arrays.<Object>asList(1, 2, 4, 5), listed(false, true, false, false));
        assertEquals(Arrays.<Object>asList(1, 2, 3, 5), listed(false, false, true, false));
        assertEquals(Arrays.<Object>asList(1, 2, 3, 4), listed(false, false, false, true));
        assertEquals(Collections.<Object>singletonList(1), listed(true, true, true, true));
    }

    private ArrayList<Object> listed(boolean women, boolean youth, boolean reserves, boolean friendlies) {
        ListFilters.Rules types = new ListFilters.Rules(NONE, CountryPicks.NONE, women, youth, reserves, friendlies, false, false);
        ArrayList<Object> ids = new ArrayList<Object>(ListFilters.competitionsView(competitions, types).keySet());
        games.clear();
        for (Object id : competitions.keySet()) games.put(id, new Game((Integer) id));
        assertEquals("the matches follow their competitions", ids, new ArrayList<Object>(ListFilters.gamesView(games, competitions, types).keySet()));
        return ids;
    }

    @Test
    public void everyRuleCountsAsSomethingToHide() {
        assertTrue(rules(NONE, NONE).none());
        assertFalse(rules(set("7"), NONE).none());
        assertFalse(rules(NONE, set("1")).none());
        for (int rule = 0; rule < 6; rule++) {
            assertFalse(new ListFilters.Rules(NONE, CountryPicks.NONE, rule == 0, rule == 1, rule == 2, rule == 3, rule == 4, rule == 5).none());
        }
    }

    @Test
    public void aCompetitionIsAskedOnceAndAMissingOneAgain() {
        Competition youth = new Competition(1, "Youth League", false);
        competitions.put(8, youth);
        competitions.remove(7);
        Map view = ListFilters.gamesView(games, competitions, new ListFilters.Rules(NONE, CountryPicks.NONE, false, true, false, false, false, false));
        assertEquals("a match without its competition stays", Collections.<Object>singletonList(101), new ArrayList<Object>(view.keySet()));
        assertEquals(1, view.size());
        assertEquals(1, youth.asked);
        competitions.put(7, new Competition(1, "Youth Cup", false));
        assertTrue(view.isEmpty());
    }

    @Test
    public void theCompetitionsOwnFieldsSortIt() {
        assertEquals("women", ListFilters.kind(true, false, false, false, "England", "Super League").kind);
        assertEquals("leagues", ListFilters.kind(false, false, false, false, "England", "Premier League").kind);
        assertEquals("cups", ListFilters.kind(false, false, false, false, "England", "FA Cup").kind);
        assertEquals("national", ListFilters.kind(false, true, true, false, "International", "Baltic games").kind);
        assertEquals("continental", ListFilters.kind(false, false, true, false, "International", "Champions League").kind);
        assertEquals("~atp", ListFilters.kind(false, false, false, true, "ATP", "Paris").kind);
        assertEquals("football", Scores365Kinds.sport(1));
        assertEquals("esports", Scores365Kinds.sport(13));
        assertNull(Scores365Kinds.sport(14));
        assertEquals("app:ic_all_scores_football_unselected", Scores365Kinds.INSTANCE.groupIcon("football"));
        assertEquals("ball", Scores365Kinds.INSTANCE.groupIcon("handball"));
    }

    @Test
    public void aWholeKindHidesItsGames() {
        ListFilters.GROUPS.learn("7", "football", new app.template.extension.hevalcontrols.CompetitionKinds.Kind("women", true));
        Map view = ListFilters.gamesView(games, competitions, rules(set("@football/women"), NONE));
        assertEquals(Arrays.<Object>asList(100, 102), new ArrayList<Object>(view.keySet()));
    }
}
