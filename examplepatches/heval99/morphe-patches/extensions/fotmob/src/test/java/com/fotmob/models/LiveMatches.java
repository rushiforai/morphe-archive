package com.fotmob.models;

import java.util.List;

/** Stand-in for FotMob's model in the filter tests. */
public final class LiveMatches {
    public final List<Object> leagueMatches;

    public LiveMatches(List<Object> leagueMatches) {
        this.leagueMatches = leagueMatches;
    }
}
