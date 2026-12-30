package app.template.extension.sofascore;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TimeZone;

import app.template.extension.hevalcontrols.CompetitionKinds;
import app.template.extension.hevalcontrols.HevalSettings;
import app.template.extension.hevalcontrols.NameRules;
import app.template.extension.hevalcontrols.QuietHours;

/**
 * "Hide finished matches" ({@value #FINISHED}) and "Hide competition types" ({@value #WOMEN}, {@value #YOUTH},
 * {@value #FRIENDLIES}), all off by default (2026-12-24): one rule per match, asked by the Matches tab's day check
 * ({@link #keeps}) and, for the types only, by the Live tab's answer ({@link #filterLive}). "Only show matches between
 * two times" ({@value #KICKOFF}, 2026-12-26) is a third rule of the day check, with the range of {@link QuietHours}.
 *
 * <p>Every rule reads the match's own data, never a remembered list of competitions, so a competition nobody has seen
 * yet is caught too. Sofascore's own fields come first (the tags of its Gender and Level filter sheet, the
 * competition's gender, the tournament's competition type) and names only count when those are missing. A mixed
 * competition stays, and so does a match a rule cannot read: a failing rule is reported and hides nothing.
 */
@SuppressWarnings({"unused", "rawtypes"})
public final class MatchFilter {
    static final String FINISHED = "sofascore.hide_finished";
    static final String KICKOFF = "sofascore.kickoff_hours";
    static final String WOMEN = "sofascore.hide_women";
    static final String YOUTH = "sofascore.hide_youth";
    static final String FRIENDLIES = "sofascore.hide_friendlies";
    static final String LOWER = "sofascore.hide_lower";

    /** The status types a start time says something about. A live match and a status nobody listed here stay. */
    private static final Set<String> TIMED = new HashSet<>(Arrays.asList(SpoilerFree.NOT_STARTED, SpoilerFree.FINISHED, "postponed", "canceled"));

    private MatchFilter() {
    }

    /** The switched-on types, read once per list or match. */
    static final class Types {
        final boolean women, youth, friendlies, lower;

        Types(boolean women, boolean youth, boolean friendlies, boolean lower) {
            this.women = women;
            this.youth = youth;
            this.friendlies = friendlies;
            this.lower = lower;
        }

        static Types current() {
            return new Types(HevalSettings.isEnabled(WOMEN), HevalSettings.isEnabled(YOUTH), HevalSettings.isEnabled(FRIENDLIES),
                    HevalSettings.isEnabled(LOWER));
        }

        boolean any() {
            return women || youth || friendlies || lower;
        }
    }

    /**
     * Whether the Matches tab still shows Sofascore's Event {@code event} on the day {@code day} (epoch seconds),
     * after the app's own day check said yes. Asked for the matches of an opened country, the popular matches and the
     * list by time.
     */
    public static boolean keeps(Object event, long day) {
        if (event == null) return true;
        try {
            return keepsPinned(event, day) && !hiddenType(event, Types.current());
        } catch (Throwable failure) {
            HevalSettings.reportFailure(FINISHED, failure);
            return true;
        }
    }

    /** The same for the matches of a pinned league: the user chose it, so its type does not matter. */
    public static boolean keepsPinned(Object event, long day) {
        if (event == null) return true;
        try {
            if (HevalSettings.isEnabled(FINISHED) && isFinished(event) && isToday(day, System.currentTimeMillis())) return false;
        } catch (Throwable failure) {
            HevalSettings.reportFailure(FINISHED, failure);
        }
        try {
            int[] hours = QuietHours.of(HevalSettings.getHidden(KICKOFF));
            return hours == null || startsWithin(event, hours);
        } catch (Throwable failure) {
            HevalSettings.reportFailure(KICKOFF, failure);
            return true;
        }
    }

    /**
     * The answer of the Live tab's request, without the matches of the hidden types. Everything else (the
     * coroutine's suspend marker, null, an answer without a hidden match) passes through unchanged.
     */
    public static Object filterLive(Object response) {
        Types types = null;
        try {
            if (!CountryFilter.isEventList(response)) return response;
            types = Types.current();
            if (!types.any()) return response;
            Object events = CountryFilter.call(response, "getEvents");
            if (!(events instanceof List) || ((List) events).isEmpty()) return response;
            Object[] all = ((List) events).toArray();
            List<Object> kept = new ArrayList<>(all.length);
            for (Object event : all) if (!hiddenType(event, types)) kept.add(event);
            return kept.size() == all.length ? response : CountryFilter.withEvents(response, kept);
        } catch (Throwable failure) {
            if (types == null || types.women) HevalSettings.reportFailure(WOMEN, failure);
            if (types == null || types.youth) HevalSettings.reportFailure(YOUTH, failure);
            if (types == null || types.friendlies) HevalSettings.reportFailure(FRIENDLIES, failure);
            if (types == null || types.lower) HevalSettings.reportFailure(LOWER, failure);
            return response;
        }
    }

    /** Whether one of the switched-on types matches; each rule fails on its own. */
    static boolean hiddenType(Object event, Types types) {
        if (event == null) return false;
        if (types.women) {
            try {
                if (isWomen(event)) return true;
            } catch (Throwable failure) {
                HevalSettings.reportFailure(WOMEN, failure);
            }
        }
        if (types.youth) {
            try {
                if (isYouth(event)) return true;
            } catch (Throwable failure) {
                HevalSettings.reportFailure(YOUTH, failure);
            }
        }
        if (types.friendlies) {
            try {
                if (isFriendly(event)) return true;
            } catch (Throwable failure) {
                HevalSettings.reportFailure(FRIENDLIES, failure);
            }
        }
        if (types.lower) {
            try {
                return isLower(event);
            } catch (Throwable failure) {
                HevalSettings.reportFailure(LOWER, failure);
            }
        }
        return false;
    }

    // ---------------------------------------------------------------------------------------
    // Rules
    // ---------------------------------------------------------------------------------------

    /** Over, with a result. Cancelled and postponed matches have a status type of their own and stay. */
    static boolean isFinished(Object event) throws Exception {
        return SpoilerFree.FINISHED.equals(CountryFilter.call(event, "getStatusType"));
    }

    /**
     * Whether the match starts between the two times of {@code hours} (see {@link QuietHours#contains}) on the phone's
     * clock. True for a match that is live, has a status outside {@link #TIMED} or has no start.
     */
    static boolean startsWithin(Object event, int[] hours) throws Exception {
        if (!TIMED.contains(CountryFilter.call(event, "getStatusType"))) return true;
        Object start = CountryFilter.call(event, "getStartTimestamp");
        if (!(start instanceof Long) || (Long) start <= 0) return true;
        long millis = (Long) start * 1000L;
        // Plain arithmetic: this runs for every match of a list.
        int minute = (int) ((millis + TimeZone.getDefault().getOffset(millis)) / 60_000 % (24 * 60));
        return QuietHours.contains(hours, minute);
    }

    /** Whether {@code day} (epoch seconds) is the phone's current date. */
    static boolean isToday(long day, long nowMillis) {
        Calendar shown = Calendar.getInstance(), now = Calendar.getInstance();
        shown.setTimeInMillis(day * 1000L);
        now.setTimeInMillis(nowMillis);
        return shown.get(Calendar.YEAR) == now.get(Calendar.YEAR) && shown.get(Calendar.DAY_OF_YEAR) == now.get(Calendar.DAY_OF_YEAR);
    }

    /** The gender tag, else the competition's gender, else the teams', else the competition's name. */
    static boolean isWomen(Object event) throws Exception {
        List tags = tags(event, "gender");
        if (tags != null) return tags.contains("F") && !tags.contains("M") && !tags.contains("X");
        Object competition = competition(event);
        int gender = competition == null ? 0 : gender(competition);
        if (gender != 0) return gender == FEMALE;
        int home = teamGender(event, "getHomeTeam"), away = teamGender(event, "getAwayTeam");
        if (home != 0 || away != 0) return home != MALE && away != MALE;
        for (String name : names(event)) if (NameRules.isWomen(name)) return true;
        return false;
    }

    /** The level tag or an age in the competition's name, else that name, else two teams of an age group ("Spain U19"). College is not youth. */
    static boolean isYouth(Object event) throws Exception {
        List tags = tags(event, "level");
        if (tags != null) {
            if (tags.contains("youth")) return true;
            for (String name : names(event)) if (NameRules.isAgeTeam(name)) return true;
            return false;
        }
        for (String name : names(event)) if (NameRules.isYouth(name)) return true;
        return isAgeTeam(event, "getHomeTeam") && isAgeTeam(event, "getAwayTeam");
    }

    /** The tournament's own type, else its name. A named pre-season cup that Sofascore files as a cup stays. */
    static boolean isFriendly(Object event) throws Exception {
        Object tournament = CountryFilter.call(event, "getTournament");
        if (tournament == null) return false;
        Object type = CountryFilter.call(tournament, "getCompetitionType");
        if (type instanceof Enum && "FRIENDLY".equals(((Enum) type).name())) return true;
        for (String name : names(event)) if (NameRules.isFriendly(name)) return true;
        return false;
    }

    /** A second or lower league of its country, by name: Sofascore has no field for the division. Cups stay. */
    static boolean isLower(Object event) throws Exception {
        Object tournament = CountryFilter.call(event, "getTournament"), competition = competition(event);
        Object category = tournament == null ? null : CountryFilter.call(tournament, "getCategory");
        return competition != null && category != null
                && CompetitionKinds.LOWER.equals(SofascoreKinds.kind(competition, category, event).kind);
    }

    // ---------------------------------------------------------------------------------------
    // The match's data
    // ---------------------------------------------------------------------------------------

    /** The match's tags of one row of the app's filter sheet, or null when it has none. */
    private static List tags(Object event, String row) throws Exception {
        Object filters = CountryFilter.call(event, "getEventFilters");
        Object tags = filters instanceof Map ? ((Map) filters).get(row) : null;
        return tags instanceof List && !((List) tags).isEmpty() ? (List) tags : null;
    }

    private static Object competition(Object event) throws Exception {
        Object tournament = CountryFilter.call(event, "getTournament");
        return tournament == null ? null : CountryFilter.call(tournament, "getUniqueTournament");
    }

    private static final int MALE = 1, FEMALE = 2;

    /** The getGender() of a competition or team, 0 when it has none. */
    private static int gender(Object subject) throws Exception {
        Object gender = CountryFilter.call(subject, "getGender");
        String name = gender instanceof Enum ? ((Enum) gender).name() : "";
        return name.startsWith("M") ? MALE : name.startsWith("F") ? FEMALE : 0;
    }

    private static int teamGender(Object event, String side) throws Exception {
        Object team = CountryFilter.call(event, side);
        return team == null ? 0 : gender(team);
    }

    private static boolean isAgeTeam(Object event, String side) throws Exception {
        Object team = CountryFilter.call(event, side);
        Object name = team == null ? null : CountryFilter.call(team, "getName");
        return name instanceof String && NameRules.isAgeTeam((String) name);
    }

    /** The names and slugs of the match's tournament and competition that it has. */
    private static List<String> names(Object event) throws Exception {
        List<String> names = new ArrayList<>(4);
        Object tournament = CountryFilter.call(event, "getTournament");
        if (tournament == null) return names;
        addNames(names, tournament);
        Object competition = CountryFilter.call(tournament, "getUniqueTournament");
        if (competition != null) addNames(names, competition);
        return names;
    }

    private static void addNames(List<String> names, Object subject) throws Exception {
        Object name = CountryFilter.call(subject, "getName"), slug = CountryFilter.call(subject, "getSlug");
        if (name instanceof String) names.add((String) name);
        if (slug instanceof String) names.add((String) slug);
    }
}
