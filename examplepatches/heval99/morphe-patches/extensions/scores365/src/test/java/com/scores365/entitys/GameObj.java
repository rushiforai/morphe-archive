package com.scores365.entitys;

import java.util.Date;

/** A test stand-in for 365Scores' GameObj: the kept getters SpoilerFree reads by reflection. */
public class GameObj {
    private final boolean statusThrows;
    private final Status status;

    public GameObj(boolean statusThrows, boolean notStarted) {
        this(statusThrows, notStarted, false);
    }

    public GameObj(boolean statusThrows, boolean notStarted, boolean finished) {
        this.statusThrows = statusThrows;
        this.status = new Status(notStarted, finished, !notStarted && !finished, false, null);
    }

    /** A match with one of the app's abnormal statuses, by its server name. */
    public static GameObj abnormal(String alias, boolean notStarted, boolean finished, boolean active) {
        return new GameObj(new Status(notStarted, finished, active, true, alias));
    }

    private GameObj(Status status) {
        this.statusThrows = false;
        this.status = status;
    }

    public int getID() {
        return 1;
    }

    public int getCompetitionID() {
        return 2;
    }

    public Date getSTime() {
        return new Date(1000);
    }

    public Team[] getComps() {
        return new Team[]{new Team(10), new Team(20)};
    }

    public Status getStatusObj() {
        if (statusThrows) throw new IllegalStateException("model changed");
        return status;
    }

    public static class Team {
        private final int id;

        Team(int id) {
            this.id = id;
        }

        public int getID() {
            return id;
        }
    }

    public static class Status {
        private final boolean notStarted;
        private final boolean finished;
        private final boolean active;
        private final boolean abnormal;
        private final String alias;

        Status(boolean notStarted, boolean finished, boolean active, boolean abnormal, String alias) {
            this.notStarted = notStarted;
            this.finished = finished;
            this.active = active;
            this.abnormal = abnormal;
            this.alias = alias;
        }

        public boolean getIsActive() {
            return active;
        }

        public boolean getIsAbnormal() {
            return abnormal;
        }

        public String getAliasName() {
            return alias;
        }

        public boolean getIsNotStarted() {
            return notStarted;
        }

        public boolean getIsFinished() {
            return finished;
        }
    }
}
