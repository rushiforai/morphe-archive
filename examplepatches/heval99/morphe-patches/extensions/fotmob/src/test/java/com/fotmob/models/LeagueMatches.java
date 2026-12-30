package com.fotmob.models;

import java.text.Collator;
import java.util.List;

/** Stand-in for FotMob's model in the filter tests. */
public final class LeagueMatches {
    public final League league;
    public final List<Object> Matches;
    public final int sortPriority;

    public LeagueMatches(Collator collator, League league, List<Object> matches, int sortPriority) {
        this.league = league;
        Matches = matches;
        this.sortPriority = sortPriority;
    }
}
