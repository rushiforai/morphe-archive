package app.template.extension.sofascore;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import app.template.extension.hevalcontrols.HevalSettings;

/**
 * Filters of the match page's Details modules and of the quick links, by enum constant name. The
 * modules are the constants of the Details module enum (the list EventDetailsFragment builds), the
 * quick links those of the quick link enum; both pass through here before the app adds them.
 * Every method answers its input unchanged when nothing is to be dropped or on any error.
 */
@SuppressWarnings("unused")
public final class DetailModules {

    static final String HIDE_TV = "sofascore.hide_tv_channels";
    static final String HIDE_PREDICTIONS = "sofascore.hide_predictions";

    /** Details modules that show how a match goes or ends (Spoiler-free mode drops them on a hidden page). */
    static final String[] SPOILER_MODULES = {
        "ATTACK_MOMENTUM", "FIRST_LEG_AGG", "TEAM_FORM", "PENALTY_SHOOTOUT", "STATISTICS_SUMMARY",
        "BEST_PLAYERS", "DUAL_BEST_PLAYERS", "GAME_STARS", "GAME_LEADERS", "TOP_RATED_PLAYERS",
        "BASEBALL_TOP_PERFORMERS", "PLAYER_OF_THE_MATCH_INFO", "ICE_HOCKEY_INCIDENTS",
        "AMERICAN_FOOTBALL_GRAPH", "CRICKET_RUNS_PER_OVER_GRAPH", "CRICKET_WHEEL_GRAPH", "VOLLEYBALL_GRAPH",
        "BASEBALL_WIN_PROBABILITY_GRAPH", "TENNIS_POWER",
        "LIVE_ACTION_WIDGET", "HIGHLIGHTED_MEDIA_ITEM", "STREAM_VIDEO", "FEATURED_PLAYERS", "FEATURED_ODDS", "ODDS_BUTTON",
        "MMA_POSTMATCH_VOTING", "MMA_STRIKE_ZONES", "PREMATCH_STANDINGS",
        // The period score table of every sport (baseball and ice hockey included).
        "TABLE_VIEW",
    };

    static final String TV_MODULE = "TV_CHANNELS";
    static final String PREDICTIONS_MODULE = "PREDICTIONS";
    static final String TV_QUICK_LINK = "TV_SCHEDULE";
    static final String PICKEM_QUICK_LINK = "PICKEM";

    /** "Hide match cards": the switch id prefix; each switch is {@code CARD_PREFIX + CARDS[i][0]}. */
    static final String CARD_PREFIX = "sofascore.hide_card_";

    /**
     * The "Hide match cards" switches: a key, then the Details module names it drops (the patch lists
     * the same ones and registers a switch only when the app's enum still has one of its names).
     * Matched by name, so a renamed module is simply kept.
     */
    static final String[][] CARDS = {
        {"compare_teams", "COMPARE_TEAMS", "COMPARE_TROPHIES", "TENNIS_COMPARE", "MMA_COMPARISON_INFO"},
        {"team_form", "TEAM_FORM", "MMA_PREMATCH_FORM"},
        {"head_to_head", "PREMATCH_H2H"},
        {"featured_players", "FEATURED_PLAYERS"},
        {"community_corner", "EDITOR_COMMUNITY_CORNER"},
        {"tennis_ranking", "TENNIS_RANKING"},
        {"offer_banners", "NBA_BANNER", "PROMOTION_BANNER", "TORNEO_BANNER", "OFFERS_BANNER"},
    };

    private static boolean in(String[] names, String name) {
        for (String candidate : names) {
            if (candidate.equals(name)) return true;
        }
        return false;
    }

    /** The module names of the cards whose switch is on (an empty set when none is). Pure apart from {@code on}. */
    static Set<String> hiddenCards(MatchTab.Check on) {
        Set<String> names = new HashSet<>();
        for (String[] card : CARDS) {
            if (!on.test(card[0])) continue;
            for (int i = 1; i < card.length; i++) names.add(card[i]);
        }
        return names;
    }

    /** Whether a module named {@code name} is dropped, given which reasons are on. Pure. */
    static boolean dropsModule(String name, boolean tv, boolean predictions, boolean spoiler) {
        return dropsModule(name, tv, predictions, spoiler, Collections.<String>emptySet());
    }

    /** {@link #dropsModule(String, boolean, boolean, boolean)} plus the hidden cards' module names. Pure. */
    static boolean dropsModule(String name, boolean tv, boolean predictions, boolean spoiler, Set<String> cards) {
        if (name == null) return false;
        return (tv && TV_MODULE.equals(name)) || (predictions && PREDICTIONS_MODULE.equals(name)) ||
            (spoiler && in(SPOILER_MODULES, name)) || cards.contains(name);
    }

    /** The modules without the dropped ones; the input list itself when none is dropped (never changed). Pure. */
    static List<Object> withoutModules(List<Object> modules, boolean tv, boolean predictions, boolean spoiler) {
        return withoutModules(modules, tv, predictions, spoiler, Collections.<String>emptySet());
    }

    /** {@link #withoutModules(List, boolean, boolean, boolean)} plus the hidden cards. Pure. */
    static List<Object> withoutModules(List<Object> modules, boolean tv, boolean predictions, boolean spoiler, Set<String> cards) {
        if (modules == null || !(tv || predictions || spoiler || !cards.isEmpty())) return modules;
        List<Object> kept = null;
        for (int i = 0; i < modules.size(); i++) {
            Object module = modules.get(i);
            boolean drop = module instanceof Enum && dropsModule(((Enum<?>) module).name(), tv, predictions, spoiler, cards);
            if (drop && kept == null) kept = new ArrayList<>(modules.subList(0, i));
            if (!drop && kept != null) kept.add(module);
        }
        return kept == null ? modules : kept;
    }

    private static final String EVENT_CLASS = "com.sofascore.model.mvvm.model.Event";

    /** The Activity of a fragment through its public getActivity(), or null (the patch checks the method exists). */
    private static Object activityOf(Object fragment) {
        try {
            return fragment.getClass().getMethod("getActivity").invoke(fragment);
        } catch (Throwable failure) {
            SpoilerFailures.report("detailModules.activity", SpoilerFree.MATCH_PAGE, failure);
            return null;
        }
    }

    /**
     * The Event the Details fragment shows: the one no-argument method of its class that returns the
     * (kept) Event model, found by type, not by its obfuscated name. Null when there is not exactly one.
     */
    private static Object eventOf(Object fragment) {
        try {
            java.lang.reflect.Method found = null;
            for (java.lang.reflect.Method method : fragment.getClass().getDeclaredMethods()) {
                if (method.getParameterTypes().length == 0 && EVENT_CLASS.equals(method.getReturnType().getName())) {
                    if (found != null) return null;
                    found = method;
                }
            }
            if (found == null) return null;
            found.setAccessible(true);
            return found.invoke(fragment);
        } catch (Throwable failure) {
            SpoilerFailures.report("detailModules.event", SpoilerFree.MATCH_PAGE, failure);
            return null;
        }
    }

    /**
     * Patched into EventDetailsFragment's module adder (it takes the module list): drops the TV
     * channels, the predictions and, for a marked match or competition (Spoiler-free mode, before kick-off
     * and while live; after full time only with final scores kept hidden), the modules that show how the
     * match goes, and the cards the user hid ("Hide match cards"). Read when the page builds its modules:
     * a page that was already open keeps its modules until it is reopened, so marking or un-marking a
     * match takes effect at the next page open. The match is the fragment's own, else the page subject.
     */
    public static List<Object> filterModules(Object fragment, List<Object> modules) {
        // The switch a failure is reported against: the first one that is on (TV channels when none is yet known).
        String[] owner = {HIDE_TV};
        try {
            if (modules == null) return null;
            boolean tv = HevalSettings.isEnabled(HIDE_TV);
            boolean predictions = HevalSettings.isEnabled(HIDE_PREDICTIONS);
            if (!tv && predictions) owner[0] = HIDE_PREDICTIONS;
            Set<String> cards = hiddenCards(card -> {
                boolean on = HevalSettings.isEnabled(CARD_PREFIX + card);
                if (on && !tv && !predictions && HIDE_TV.equals(owner[0])) owner[0] = CARD_PREFIX + card;
                return on;
            });
            boolean spoiler = false;
            for (Object module : modules) {
                if (module instanceof Enum && in(SPOILER_MODULES, ((Enum<?>) module).name())) {
                    spoiler = SpoilerFree.marksPage(eventOf(fragment), activityOf(fragment));
                    break;
                }
            }
            return withoutModules(modules, tv, predictions, spoiler, cards);
        } catch (Throwable failure) {
            HevalSettings.reportFailure(owner[0], failure);
            return modules;
        }
    }

    /**
     * Patched into EventDetailsFragment's state observer just before it binds and adds the media
     * highlight banner (goal clip thumbnails and their count, a link to the Media tab): true skips
     * both while the page hides the score (Spoiler-free mode, the match page rule: marked, started
     * and not over, or over with final scores kept hidden). The banner is added once and only when
     * its add runs (the adapter ignores a second add), so it appears at the next state after full
     * time. The match is the fragment's own, else the page subject. False (stock) on any failure.
     */
    public static boolean hidesMediaBanner(Object fragment) {
        try {
            Object event = eventOf(fragment);
            return event != null ? SpoilerFree.matchPageHides(event) : SpoilerFree.pageHides(activityOf(fragment));
        } catch (Throwable failure) {
            SpoilerFailures.report("detailModules.mediaBanner", SpoilerFree.MATCH_PAGE, failure);
            return false;
        }
    }

    /** Whether a quick link named {@code name} is dropped, given which reasons are on. Pure. */
    static boolean dropsQuickLink(String name, boolean tv, boolean predictions) {
        return name != null && ((tv && TV_QUICK_LINK.equals(name)) || (predictions && PICKEM_QUICK_LINK.equals(name)));
    }

    /**
     * Patched into the quick link builder: the quick link constants without the TV schedule and the
     * Pick'em links whose switch is on. A new list; never changes the input.
     */
    public static List<Object> filterQuickLinks(List<Object> links) {
        try {
            if (links == null) return null;
            boolean tv = HevalSettings.isEnabled(HIDE_TV);
            boolean predictions = HevalSettings.isEnabled(HIDE_PREDICTIONS);
            if (!tv && !predictions) return links;
            List<Object> kept = new ArrayList<>(links.size());
            for (Object link : links) {
                boolean drop = link instanceof Enum && dropsQuickLink(((Enum<?>) link).name(), tv, predictions);
                if (!drop) kept.add(link);
            }
            return kept.size() == links.size() ? links : kept;
        } catch (Throwable failure) {
            HevalSettings.reportFailure(HIDE_TV, failure);
            return links;
        }
    }

    private DetailModules() { }
}
