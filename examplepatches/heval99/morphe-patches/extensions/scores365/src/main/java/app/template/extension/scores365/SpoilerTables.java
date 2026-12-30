package app.template.extension.scores365;

import android.content.SharedPreferences;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Date;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * "Hide standings during marked matches": a standings table must not show how a marked match goes. The app reads the
 * rows of every table through TableObj.getCompetitionTable(), which hands them to {@link #rows}; a hidden table is
 * empty until the app reads it again. Only the page of a table with groups still asks the real rows which groups
 * there are, so it shows their headers. The rule is {@link #hides}, the same one Sofascore has.
 *
 * <p>Next to a mark, {@link SpoilerFree#PREFS} keeps the match's teams, competition and kickoff ({@link Match}), as a
 * table names teams and not matches. It is written when the match is marked or, for an older mark, the first time
 * the app shows that match. The last state seen of a marked match stays in memory.
 */
@SuppressWarnings("unused")
public final class SpoilerTables {
    private static final String KEY_MATCH = "match.";
    /** A match last seen playing counts as over this long after kickoff, if the app never showed its end. */
    static final long LONGEST_MATCH_MS = 6 * 60 * 60 * 1000L;

    private static final Map<String, Match> MATCHES = new ConcurrentHashMap<>();
    private static final Map<String, Integer> STATES = new ConcurrentHashMap<>();

    private static volatile Field tableCompetition, rowTeam, rowLiveGame;

    private SpoilerTables() {
    }

    /** What a table needs to know of a marked match. */
    static final class Match {
        final int home, away, competition;
        final long kickoff;

        Match(int home, int away, int competition, long kickoff) {
            this.home = home;
            this.away = away;
            this.competition = competition;
            this.kickoff = kickoff;
        }

        /** The saved text, or null when it is not one. */
        static Match parse(String saved) {
            String[] parts = saved == null ? new String[0] : saved.split(",");
            if (parts.length != 4) return null;
            try {
                return new Match(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]), Integer.parseInt(parts[2]), Long.parseLong(parts[3]));
            } catch (NumberFormatException damaged) {
                return null;
            }
        }

        @Override
        public String toString() {
            return home + "," + away + "," + competition + "," + kickoff;
        }

        private boolean isIn(int table, int[] teams) {
            if (table > 0 && competition > 0 && table != competition) return false;
            for (int team : teams) {
                if (team > 0 && (team == home || team == away)) return true;
            }
            return false;
        }

        private boolean playing(Integer state, long now) {
            return state != null && (state == SpoilerFree.LIVE || state == SpoilerFree.UNKNOWN) && (kickoff <= 0 || now < kickoff + LONGEST_MATCH_MS);
        }

        private boolean started(Integer state, long now) {
            return state == null ? now >= kickoff : state != SpoilerFree.NOT_STARTED;
        }
    }

    /** Reads what is known of a marked match. */
    interface Known {
        Match match(String key);

        /** A {@link SpoilerFree} state, or null when the app has not shown the match yet. */
        Integer state(String key);
    }

    /**
     * Whether a table of {@code competition} (0 when unknown) that lists {@code teams} hides. {@code liveGames} are
     * the games its rows are playing now (0 for none). A marked competition hides its tables while one of its teams
     * plays, a marked match those of its competition with one of its two teams while it plays; with
     * {@code keepFinal} both stay hidden afterwards.
     */
    static boolean hides(int competition, int[] teams, int[] liveGames, boolean competitionMarked, Set<String> matches,
                         Known known, boolean keepFinal, long now) {
        if (competitionMarked && keepFinal) return true;
        for (int game : liveGames) {
            if (game > 0 && (competitionMarked || matches.contains(Integer.toString(game)))) return true;
        }
        for (String key : matches) {
            Match match = known.match(key);
            if (match == null || !match.isIn(competition, teams)) continue;
            Integer state = known.state(key);
            if (match.playing(state, now) || keepFinal && match.started(state, now)) return true;
        }
        return false;
    }

    /** Patched into TableObj.getCompetitionTable(): {@code real}, or no rows for a hidden table. */
    public static ArrayList<?> rows(Object table, ArrayList<?> real) {
        try {
            if (real == null || real.isEmpty() || !SpoilerFree.isSurfaceOn(SpoilerFree.SURFACE_STANDINGS) || !SpoilerFree.anyMarks()) return real;
            Field team = rowTeam, live = rowLiveGame, owner = tableCompetition;
            if (team == null || live == null || owner == null) {
                Class<?> row = Class.forName("com.scores365.entitys.TableRowObj", false, table.getClass().getClassLoader());
                rowTeam = team = row.getField("competitor");
                rowLiveGame = live = row.getField("liveGameId");
                tableCompetition = owner = table.getClass().getField("competitionId");
            }
            int[] teams = new int[real.size()], liveGames = new int[real.size()];
            for (int i = 0; i < teams.length; i++) {
                Object row = real.get(i);
                if (row == null) continue;
                teams[i] = SpoilerFree.idOf(team.get(row));
                liveGames[i] = live.getInt(row);
            }
            int competition = owner.getInt(table);
            boolean hidden = hides(competition, teams, liveGames, SpoilerFree.isSpoilerComp(competition), SpoilerFree.markedMatches(),
                    KNOWN, SpoilerFree.keepsFinal(), System.currentTimeMillis());
            return hidden ? new ArrayList<>() : real;
        } catch (Throwable failure) {
            SpoilerFailures.report("standings", SpoilerFree.SURFACE_FEATURES[SpoilerFree.SURFACE_STANDINGS], failure);
            return real;
        }
    }

    private static final Known KNOWN = new Known() {
        @Override
        public Match match(String key) {
            Match match = MATCHES.get(key);
            if (match != null) return match;
            SharedPreferences prefs = SpoilerFree.prefs();
            match = prefs == null ? null : Match.parse(prefs.getString(KEY_MATCH + key, null));
            if (match != null) MATCHES.put(key, match);
            return match;
        }

        @Override
        public Integer state(String key) {
            return STATES.get(key);
        }
    };

    /** The app shows marked match {@code key}. */
    static void seen(String key, Object game, int state) {
        try {
            STATES.put(key, state);
            if (KNOWN.match(key) == null) remember(key, game);
        } catch (Throwable failure) {
            SpoilerFailures.report("standings.seen", SpoilerFree.SURFACE_FEATURES[SpoilerFree.SURFACE_STANDINGS], failure);
        }
    }

    private static void remember(String key, Object game) throws Exception {
        Object[] teams = (Object[]) game.getClass().getMethod("getComps").invoke(game);
        if (teams == null || teams.length < 2) return;
        Date start = (Date) game.getClass().getMethod("getSTime").invoke(game);
        int competition = (Integer) game.getClass().getMethod("getCompetitionID").invoke(game);
        Match match = new Match(SpoilerFree.idOf(teams[0]), SpoilerFree.idOf(teams[1]), competition, start == null ? 0 : start.getTime());
        MATCHES.put(key, match);
        SharedPreferences prefs = SpoilerFree.prefs();
        if (prefs != null) prefs.edit().putString(KEY_MATCH + key, match.toString()).apply();
    }

    /** Match {@code key} is no longer marked. */
    static void forget(String key) {
        MATCHES.remove(key);
        STATES.remove(key);
        SharedPreferences prefs = SpoilerFree.prefs();
        if (prefs != null) prefs.edit().remove(KEY_MATCH + key).apply();
    }
}
