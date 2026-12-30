package com.fotmob.models;

import java.util.Date;

/** Stand-in for FotMob's model in the filter tests. */
public final class Match {
    public enum MatchStatus { NotStarted, FirstHalf, Finished, AfterPenalties, Cancelled, Aborted, Postponed }

    public final Team HomeTeam;
    public final Team AwayTeam;
    public final MatchStatus StatusOfMatch;
    public final Date matchDate;

    public Match(Team home, Team away, MatchStatus status, Date date) {
        HomeTeam = home;
        AwayTeam = away;
        StatusOfMatch = status;
        matchDate = date;
    }
}
