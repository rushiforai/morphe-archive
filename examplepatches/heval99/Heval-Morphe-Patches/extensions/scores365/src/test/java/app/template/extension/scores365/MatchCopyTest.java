package app.template.extension.scores365;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public class MatchCopyTest {
    public static final class Named {
        private final String name;

        Named(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }
    }

    public static final class Score {
        private final int score;

        Score(int score) {
            this.score = score;
        }

        public int getScore() {
            return score;
        }

        public String getStringScore() {
            return String.valueOf(score);
        }
    }

    public static final class Game {
        boolean notStarted;
        Score[] scores = {new Score(2), new Score(0)};
        Named[] teams = {new Named("Arsenal"), new Named("Chelsea")};
        String competition = "Premier League, Round 3";

        public boolean isNotStarted() {
            return notStarted;
        }

        public Score[] getScores() {
            return scores;
        }

        public Named[] getComps() {
            return teams;
        }

        public String getCompetitionDisplayNameTop() {
            return competition;
        }
    }

    private final Game game = new Game();

    @Test
    public void aStartedMatchHasItsScore() throws Exception {
        assertEquals("2-0", MatchCopy.score(game, false));
    }

    @Test
    public void noScoreWhileItIsHiddenOrThereIsNone() throws Exception {
        assertNull("Spoiler-free mode hides it", MatchCopy.score(game, true));
        game.notStarted = true;
        assertNull(MatchCopy.score(game, false));
        game.notStarted = false;
        game.scores = new Score[] {new Score(-1), new Score(-1)};
        assertNull(MatchCopy.score(game, false));
        game.scores = new Score[] {new Score(1), null};
        assertNull(MatchCopy.score(game, false));
        game.scores = new Score[] {new Score(1)};
        assertNull(MatchCopy.score(game, false));
        game.scores = null;
        assertNull(MatchCopy.score(game, false));
    }

    @Test
    public void namesComeFromTheMatch() throws Exception {
        assertEquals("Arsenal", MatchCopy.team(game, 0));
        assertEquals("Chelsea", MatchCopy.team(game, 1));
        assertEquals("Premier League, Round 3", MatchCopy.competitionName(game, new Named("Premier League")));
        game.competition = " ";
        assertEquals("the app falls back to the competition too", "Premier League", MatchCopy.competitionName(game, new Named("Premier League")));
        assertNull(MatchCopy.competitionName(game, null));
        game.teams = new Named[] {null};
        assertNull(MatchCopy.team(game, 0));
        assertNull(MatchCopy.team(game, 1));
    }
}
