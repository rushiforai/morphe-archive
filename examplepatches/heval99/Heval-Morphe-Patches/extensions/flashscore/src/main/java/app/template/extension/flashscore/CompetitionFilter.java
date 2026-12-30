package app.template.extension.flashscore;

import android.content.Context;
import android.view.View;

import java.util.ArrayList;
import java.util.Set;

import app.template.extension.hevalcontrols.CompetitionGroups;
import app.template.extension.hevalcontrols.CompetitionKinds;
import app.template.extension.hevalcontrols.CountryPicks;
import app.template.extension.hevalcontrols.HevalSettings;

/**
 * "Hide competitions" (Patch settings switch {@value #FEATURE_ID}, list {@value #LIST_ID}): the
 * user long-presses a match row and picks "Hide this competition"; the matches of that competition
 * then leave every match list that reads its events through the app's event filter (Today, Live,
 * sports, custom lists) and, since 2026-12-24, the list of competitions on the main screen, which the app
 * builds from the unfiltered events. The Favourites list ({@value #FAVOURITES_FILTER}) is never filtered,
 * so a starred match stays there. The same two hooks apply {@link ListRules}.
 *
 * <p>While the switch is on, the lists also report the competitions they show, so Patch settings offers them sorted by
 * sport and kind ({@link FlashscoreKinds}, 2026-12-24); there a whole kind can be picked too.
 *
 * <p>The key of a competition is its template id (the id Flashscore keeps pinned leagues under, for
 * example "1_8bP2bXmH", where the number is the country or region, not the sport): the app's LeagueRowModel calls it tournamentTemplateId,
 * next to the season's tournamentId and the stage's tournamentStageId, so it stays the same across
 * seasons and stages. When an event carries no template id the full league id is used instead. The
 * label is the league header's prefix and name, "AFRICA · Africa Cup of Nations - Qualification"
 * (NAME_PART_1 and NAME_PART_2; the feed's NAME is not sent for list leagues). The user can remove
 * entries or clear the list in Patch settings.
 *
 * <p>The list is read on every rebuild of a match list, so a change applies when the list reloads;
 * no restart is needed. Only the event list changes: a league's header disappears with its events.
 *
 * <p>The methods marked "patched" are stubs: the patch rewrites their bodies with the app's R8
 * names (the event entity, its model, the league holder, the league and its fields, the list's
 * filter type).
 */
@SuppressWarnings("unused")
public final class CompetitionFilter {
    static final String FEATURE_ID = "flashscore.hide_competitions";
    static final String LIST_ID = "flashscore.hidden_competitions";
    /** The filter type (an enum constant name) of the Favourites list. */
    static final String FAVOURITES_FILTER = "FILTER_MYFS";

    /** Each competition's sport and kind. */
    static final CompetitionGroups GROUPS = new CompetitionGroups(LIST_ID);

    private CompetitionFilter() {
    }

    // The first list the app loads names the picker's groups.
    static {
        HevalSettings.setOptionGroupProvider(LIST_ID, FlashscoreKinds.INSTANCE);
    }

    // ---------------------------------------------------------------------------------------
    // Patched accessors (stubs; the patch writes their bodies)
    // ---------------------------------------------------------------------------------------

    /** Patched: whether {@code item} is an event entity (the elements of the filtered list). */
    public static boolean isEvent(Object item) {
        return false;
    }

    /** Patched: the event model of event entity {@code event}. */
    public static Object eventModel(Object event) {
        return null;
    }

    /** Patched: the sport of event model {@code model} (an enum constant). */
    public static Object eventSport(Object model) {
        return null;
    }

    /** Patched: the league holder of event model {@code model}. */
    public static Object leagueHolder(Object model) {
        return null;
    }

    /** Patched: the league model of league holder {@code holder}. */
    public static Object league(Object holder) {
        return null;
    }

    /** Patched: the league's id (sport and header, may name a stage). */
    public static String leagueId(Object league) {
        return null;
    }

    /** Patched: the league's template id (the competition across seasons and stages). */
    public static String leagueTemplateId(Object league) {
        return null;
    }

    /** Patched: the league's feed NAME (not sent for list leagues; a fallback only). */
    public static String leagueName(Object league) {
        return null;
    }

    /** Patched: the league's NAME_PART_1, the header's prefix ("AFRICA"). */
    public static String leaguePrefix(Object league) {
        return null;
    }

    /** Patched: the league's NAME_PART_2, the header's league name ("Africa Cup of Nations - Qualification"). */
    public static String leagueTitle(Object league) {
        return null;
    }

    /** Patched: the filter type of list filter {@code filter} (an enum constant). */
    public static Object filterType(Object filter) {
        return null;
    }

    /** Patched: the tab of list filter {@code filter} (an enum constant), or null. */
    public static Object filterTab(Object filter) {
        return null;
    }

    /** Patched: whether list filter {@code filter} is for one competition's own page. */
    public static boolean filterOneLeague(Object filter) {
        return false;
    }

    // ---------------------------------------------------------------------------------------
    // Keys
    // ---------------------------------------------------------------------------------------

    /** The league of event model {@code model}, or null. */
    static Object leagueOfModel(Object model) {
        if (model == null) return null;
        Object holder = leagueHolder(model);
        return holder == null ? null : league(holder);
    }

    /** The sport of event model {@code model} ("football"), or null. */
    static String sportOf(Object model) {
        return model == null ? null : FlashscoreKinds.sport(name(eventSport(model)));
    }

    /** The key of {@code league}: its template id, else its league id, else null. */
    static String key(Object league) {
        if (league == null) return null;
        String template = leagueTemplateId(league);
        if (template != null && !template.isEmpty()) return template;
        String id = leagueId(league);
        return id == null || id.isEmpty() ? null : id;
    }

    /** Whether {@code league} is in {@code hidden} by its template id or its league id. */
    static boolean isHidden(Object league, Set<String> hidden) {
        if (league == null || hidden.isEmpty()) return false;
        String template = leagueTemplateId(league);
        if (template != null && hidden.contains(template)) return true;
        String id = leagueId(league);
        return id != null && hidden.contains(id);
    }

    private static String trimmed(String text) {
        return text == null ? "" : text.trim();
    }

    /** The league name the header shows ("Africa Cup of Nations - Qualification"), else the feed name, else null. */
    static String title(Object league) {
        if (league == null) return null;
        String title = trimmed(leagueTitle(league));
        if (title.isEmpty()) title = trimmed(leagueName(league));
        return title.isEmpty() ? null : title;
    }

    /** The picker label: "prefix · name" ("AFRICA · Africa Cup of Nations - Qualification"), else the key. */
    static String label(Object league, String key) {
        String title = title(league);
        if (title == null) return key;
        String prefix = trimmed(leaguePrefix(league));
        return prefix.isEmpty() ? title : prefix + SEPARATOR + title;
    }

    static final String SEPARATOR = " · ";

    /** Keys whose label and group were reported in this process (this also keeps a saved label fresh). */
    private static final Set<String> labelled = new java.util.HashSet<>();

    /** Offers {@code league} in the picker, once per process. */
    private static void remember(Object league, String sport) {
        String key = key(league);
        if (key == null) return;
        synchronized (labelled) {
            if (!labelled.add(key)) return;
        }
        report(league, key, sport);
    }

    private static void report(Object league, String key, String sport) {
        String label = label(league, key), title = title(league);
        if (!label.equals(key)) HevalSettings.reportOptionsSeen(LIST_ID, key, label);
        if (sport == null || title == null) return;
        GROUPS.learn(key, sport, FlashscoreKinds.kind(sport, trimmed(leaguePrefix(league)), title));
        GROUPS.report(key);
    }

    static boolean isFavourites(Object filter) {
        if (filter == null) return false;
        Object type = filterType(filter);
        return type instanceof Enum && FAVOURITES_FILTER.equals(((Enum<?>) type).name());
    }

    // ---------------------------------------------------------------------------------------
    // The hook
    // ---------------------------------------------------------------------------------------

    /** The tabs the {@link ListRules} apply to; other lists (team pages, a competition's results) have none of them. */
    private static final String TAB_MATCHES = "MATCHES", TAB_LIVE = "LIVE_MATCHES";

    /**
     * Patched into the app's event filter (the method that logs "FILTER_EVENTS: "), after its own
     * filters ran and before the list is sorted: removes the events of hidden competitions from the
     * fresh list {@code events}, except in the Favourites list. {@code filter} is the list's filter.
     */
    public static void filterEvents(Object filter, ArrayList<Object> events) {
        try {
            if (events == null || events.isEmpty()) return;
            // Empty while the switch is off (the list depends on it), paused or in safe mode.
            Set<String> hidden = HevalSettings.getHidden(LIST_ID);
            ListRules rules = new ListRules();
            CountryPicks countries = CountryFilter.picks();
            if (hidden.isEmpty() && !rules.any() && countries.none() && !offers() || isFavourites(filter)) return;
            String tab = (rules.any() || !countries.none()) && !filterOneLeague(filter) ? name(filterTab(filter)) : null;
            boolean main = TAB_MATCHES.equals(tab) || TAB_LIVE.equals(tab);
            remove(events, hidden, main && rules.any() ? rules : null, main ? countries : CountryPicks.NONE, false);
        } catch (Throwable failure) {
            HevalSettings.reportFailure(failureId(), failure);
        }
    }

    /**
     * Patched where the app turns all events of a sport and day into the main screen's list of competitions:
     * {@code events} is its fresh copy of the unfiltered events. An empty list would take the whole screen
     * content away (the "All competitions" row included), so a list that would lose everything stays as it is.
     */
    public static void filterIndex(ArrayList<Object> events) {
        try {
            if (events == null || events.isEmpty()) return;
            Set<String> hidden = HevalSettings.getHidden(LIST_ID);
            ListRules rules = new ListRules();
            CountryPicks countries = CountryFilter.picks();
            if (hidden.isEmpty() && !rules.any() && countries.none() && !offers()) return;
            remove(events, hidden, rules, countries, true);
        } catch (Throwable failure) {
            HevalSettings.reportFailure(failureId(), failure);
        }
    }

    /** A second or lower league, by the country and name of its header. */
    static boolean isLower(Object league, String sport) {
        String title = leagueTitle(league);
        return title != null && !FlashscoreKinds.isTours(sport) && CompetitionKinds.isLowerLeague(leaguePrefix(league), title);
    }

    /** Whether the lists tell a picker what they show. */
    private static boolean offers() {
        return HevalSettings.isEnabled(FEATURE_ID) || HevalSettings.isPatchedIn(CountryFilter.LIST_ID);
    }

    private static String failureId() {
        String rule = ListRules.first();
        if (rule == null && !HevalSettings.isEnabled(FEATURE_ID) && !CountryFilter.picks().none()) return CountryFilter.LIST_ID;
        return rule == null || HevalSettings.isEnabled(FEATURE_ID) ? FEATURE_ID : rule;
    }

    private static String name(Object constant) {
        return constant instanceof Enum ? ((Enum<?>) constant).name() : null;
    }

    /** A match's verdict. A list that would be empty gets the matches with the lowest one back ({@link #apply}). */
    static final byte KEEP = 0, FINISHED = 1, OTHER_TIME = 2, HIDDEN = 3;

    private static void remove(ArrayList<Object> events, Set<String> hidden, ListRules rules, CountryPicks countries, boolean neverEmpty) {
        int size = events.size();
        byte[] verdicts = new byte[size];
        boolean offer = HevalSettings.isEnabled(FEATURE_ID), offerCountries = HevalSettings.isPatchedIn(CountryFilter.LIST_ID);
        for (int i = 0; i < size; i++) {
            try {
                Object event = events.get(i);
                if (!isEvent(event)) continue;
                Object model = eventModel(event);
                Object league = leagueOfModel(model);
                String sport = sportOf(model);
                if (offer) remember(league, sport);
                if (offerCountries && league != null) CountryFilter.report(sport, leaguePrefix(league));
                if (isHidden(league, hidden) || GROUPS.isPicked(hidden, key(league))
                        || league != null && !countries.none() && CountryFilter.hides(countries, sport, leaguePrefix(league))) {
                    verdicts[i] = HIDDEN;
                } else if (rules != null && model != null) {
                    if (rules.hidesCompetition(model, league)) {
                        verdicts[i] = HIDDEN;
                    } else if (rules.hidesStart(model)) {
                        verdicts[i] = OTHER_TIME;
                    } else if (rules.hidesFinished(model)) {
                        verdicts[i] = FINISHED;
                    }
                }
            } catch (Throwable failure) {
                HevalSettings.reportFailure(failureId(), failure);
            }
        }
        apply(events, verdicts, neverEmpty);
    }

    /**
     * Drops the events whose verdict is not {@link #KEEP}, in place. When nothing would be left, the finished matches
     * stay, and without any of those the matches at other times; when that is not enough and {@code neverEmpty} is set,
     * everything stays.
     */
    static void apply(ArrayList<Object> events, byte[] verdicts, boolean neverEmpty) {
        byte lowest = HIDDEN;
        for (byte verdict : verdicts) if (verdict < lowest) lowest = verdict;
        if (lowest == HIDDEN && neverEmpty) return;
        int next = 0;
        for (int i = 0; i < verdicts.length; i++) {
            if (verdicts[i] == lowest && lowest != HIDDEN) {
                if (next != i) events.set(next, events.get(i));
                next++;
            }
        }
        events.subList(next, events.size()).clear();
    }

    // ---------------------------------------------------------------------------------------
    // The long-press entry
    // ---------------------------------------------------------------------------------------

    /** The event model of a bound row, or null. */
    private static Object rowEvent(SpoilerFree.Row row) {
        Object rowModel = row.model;
        return rowModel == null ? null : SpoilerFree.eventModel(rowModel);
    }

    /** Whether {@code league} is hidden through a whole group ("All youth competitions"), which only Patch settings undoes. */
    private static boolean inHiddenGroup(Object league) {
        return GROUPS.isPicked(picked(), key(league));
    }

    /** What the menu entry is about: the user's picks, also while Patch settings shows hidden matches for now. */
    private static Set<String> picked() {
        return HevalSettings.isShowingHidden() ? HevalSettings.pickedHidden(LIST_ID) : HevalSettings.getHidden(LIST_ID);
    }

    static String menuTitle(boolean inHiddenGroup, boolean hidden) {
        if (inHiddenGroup) return "Competition hidden with its group";
        return hidden ? "Show this competition" : "Hide this competition";
    }

    /** "Hide this competition" / "Show this competition" in the row's long-press dialog. */
    static final SpoilerFree.Action TOGGLE = new SpoilerFree.Action() {
        @Override
        public String title(SpoilerFree.Row row, String eventId) {
            try {
                Object league = leagueOfModel(rowEvent(row));
                return menuTitle(inHiddenGroup(league), isHidden(league, picked()));
            } catch (Throwable ignored) {
                return menuTitle(false, false);
            }
        }

        @Override
        public void run(Context context, View root, SpoilerFree.Row row, String eventId) {
            Object model = rowEvent(row), league = leagueOfModel(model);
            String key = key(league);
            if (key == null) {
                SpoilerFree.toast(context, "Could not find this match's competition");
                return;
            }
            if (inHiddenGroup(league)) {
                SpoilerFree.toast(context, "Change it in Patch settings, Match filters, Hidden competitions.");
                return;
            }
            boolean hide = !isHidden(league, picked());
            if (hide && HevalSettings.pickedHidden(LIST_ID).size() >= HevalSettings.MAX_HIDDEN) {
                SpoilerFree.toast(context, "The hidden competitions list is full (" + HevalSettings.MAX_HIDDEN
                    + "). Remove some or clear it in Patch settings, Match filters, Hidden competitions.");
                return;
            }
            boolean saved;
            if (hide) {
                saved = HevalSettings.setHidden(LIST_ID, key, true);
            } else {
                // Take both forms out, so a competition hidden by either key comes back.
                saved = HevalSettings.setHidden(LIST_ID, key, false);
                String id = leagueId(league);
                if (saved && id != null && !id.equals(key)) saved = HevalSettings.setHidden(LIST_ID, id, false);
            }
            if (!saved) {
                SpoilerFree.toast(context, "Could not save the change");
                return;
            }
            if (hide) report(league, key, sportOf(model));
            String title = CompetitionFilter.title(league);
            // The match lists cache their filtered events until they reload.
            SpoilerFree.toast(context, (hide ? "Hidden: " : "Removed from Hidden competitions: ") + (title == null ? key : title)
                + (hide && HevalSettings.isShowingHidden() ? ". It shows until you hide matches again in Patch settings."
                    : ". Applies when the list reloads."));
        }
    };
}
