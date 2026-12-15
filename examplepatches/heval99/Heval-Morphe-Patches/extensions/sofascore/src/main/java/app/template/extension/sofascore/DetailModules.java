package app.template.extension.sofascore;

import java.util.ArrayList;
import java.util.List;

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

    private static boolean in(String[] names, String name) {
        for (String candidate : names) {
            if (candidate.equals(name)) return true;
        }
        return false;
    }

    /** Whether a module named {@code name} is dropped, given which reasons are on. Pure. */
    static boolean dropsModule(String name, boolean tv, boolean predictions, boolean spoiler) {
        if (name == null) return false;
        return (tv && TV_MODULE.equals(name)) || (predictions && PREDICTIONS_MODULE.equals(name)) ||
            (spoiler && in(SPOILER_MODULES, name));
    }

    /** The modules without the dropped ones; the input list itself when none is dropped (never changed). Pure. */
    static List<Object> withoutModules(List<Object> modules, boolean tv, boolean predictions, boolean spoiler) {
        if (modules == null || !(tv || predictions || spoiler)) return modules;
        List<Object> kept = null;
        for (int i = 0; i < modules.size(); i++) {
            Object module = modules.get(i);
            boolean drop = module instanceof Enum && dropsModule(((Enum<?>) module).name(), tv, predictions, spoiler);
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
     * match goes. Read when the page builds its modules:
     * a page that was already open keeps its modules until it is reopened, so marking or un-marking a
     * match takes effect at the next page open. The match is the fragment's own, else the page subject.
     */
    public static List<Object> filterModules(Object fragment, List<Object> modules) {
        boolean tv = false;
        boolean predictions = false;
        try {
            if (modules == null) return null;
            tv = HevalSettings.isEnabled(HIDE_TV);
            predictions = HevalSettings.isEnabled(HIDE_PREDICTIONS);
            boolean spoiler = false;
            for (Object module : modules) {
                if (module instanceof Enum && in(SPOILER_MODULES, ((Enum<?>) module).name())) {
                    spoiler = SpoilerFree.marksPage(eventOf(fragment), activityOf(fragment));
                    break;
                }
            }
            return withoutModules(modules, tv, predictions, spoiler);
        } catch (Throwable failure) {
            HevalSettings.reportFailure(HIDE_TV, failure);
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
