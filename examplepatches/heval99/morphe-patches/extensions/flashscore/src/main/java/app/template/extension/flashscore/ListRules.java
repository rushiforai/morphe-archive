package app.template.extension.flashscore;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.TimeZone;

import app.template.extension.hevalcontrols.HevalSettings;
import app.template.extension.hevalcontrols.NameRules;
import app.template.extension.hevalcontrols.QuietHours;

/**
 * The rules {@link CompetitionFilter} applies to a match list besides the picked competitions (2026-12-24): "Hide
 * finished matches", "Only show matches between two times" (2026-12-26), the "Hide competition types" options and "Hide competitions
 * by name". One instance per list rebuild: it reads the settings once and remembers the answer for each competition.
 *
 * <p>The app has no field for women's, youth, reserve or friendly football, so the types go by the competition's name (and, for
 * a mixed competition such as friendlies, by both teams' names).
 */
final class ListRules {
    static final String FINISHED = "flashscore.hide_finished";
    /** Two times ({@link QuietHours#of}); empty shows every match. */
    static final String START_TIMES = "flashscore.start_times";
    static final String WOMEN = "flashscore.hide_women";
    static final String YOUTH = "flashscore.hide_youth";
    static final String RESERVES = "flashscore.hide_reserves";
    static final String FRIENDLIES = "flashscore.hide_friendlies";
    static final String LOWER = "flashscore.hide_lower";
    static final String NAMES = "flashscore.hide_names";

    private final boolean finished;
    private final int[] times;
    private final boolean women;
    private final boolean youth;
    private final boolean reserves;
    private final boolean friendlies;
    private final boolean lower;
    private final boolean names;
    private final long now = System.currentTimeMillis();
    private final TimeZone zone = TimeZone.getDefault();
    private final Map<Object, Boolean> leagues = new IdentityHashMap<>();

    ListRules() {
        finished = HevalSettings.isEnabled(FINISHED);
        times = times();
        women = HevalSettings.isEnabled(WOMEN);
        youth = HevalSettings.isEnabled(YOUTH);
        reserves = HevalSettings.isEnabled(RESERVES);
        friendlies = HevalSettings.isEnabled(FRIENDLIES);
        lower = HevalSettings.isEnabled(LOWER);
        names = !HevalSettings.getHidden(NAMES).isEmpty();
    }

    /** The id of the first rule that is on, or null when every list is stock. */
    static String first() {
        for (String id : new String[] {FINISHED, WOMEN, YOUTH, RESERVES, FRIENDLIES, LOWER}) if (HevalSettings.isEnabled(id)) return id;
        if (!HevalSettings.getHidden(NAMES).isEmpty()) return NAMES;
        return times() == null ? null : START_TIMES;
    }

    private static int[] times() {
        return QuietHours.of(HevalSettings.getHidden(START_TIMES));
    }

    boolean any() {
        return finished || times != null || hidesLeagues();
    }

    private boolean hidesLeagues() {
        return women || youth || reserves || friendlies || lower || names;
    }

    /** Whether the match is over and was played today. */
    boolean hidesFinished(Object model) {
        return finished && MatchInfo.isPlayed(MatchInfo.stageType(model), MatchInfo.stage(model))
            && MatchInfo.sameDay(MatchInfo.startSeconds(model), now, zone);
    }

    /** Whether the match starts outside the two picked times. */
    boolean hidesStart(Object model) {
        return times != null && MatchInfo.startsOutside(times, MatchInfo.stageType(model), MatchInfo.stage(model), MatchInfo.startSeconds(model), zone);
    }

    /** Whether the match's competition (or both its teams) is of a hidden type or has a hidden name. */
    boolean hidesCompetition(Object model, Object league) {
        if (!hidesLeagues()) return false;
        if (league != null) {
            Boolean known = leagues.get(league);
            if (known == null) {
                known = hidesName(CompetitionFilter.label(league, null)) || lower && CompetitionFilter.isLower(league, CompetitionFilter.sportOf(model));
                leagues.put(league, known);
            }
            if (known) return true;
        }
        return (women || youth) && hidesTeams(MatchInfo.homeName(model), MatchInfo.awayName(model), women, youth);
    }

    private boolean hidesName(String label) {
        if (label == null) return false;
        return women && NameRules.isWomen(label) || youth && NameRules.isYouth(label) || reserves && NameRules.isReserve(label)
            || friendlies && NameRules.isFriendly(label) || names && NameRules.matches(NAMES, label);
    }

    /** Both teams must say so: a youth side may play a senior one in a normal cup. */
    static boolean hidesTeams(String home, String away, boolean women, boolean youth) {
        if (home == null || away == null) return false;
        return women && isWomenTeam(home) && isWomenTeam(away) || youth && NameRules.isAgeTeam(home) && NameRules.isAgeTeam(away);
    }

    /** The app writes women's teams as "Denmark W". */
    private static boolean isWomenTeam(String name) {
        return name.trim().endsWith(" W") || NameRules.isWomen(name);
    }
}
