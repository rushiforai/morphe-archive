package io.github.forsigh.waze.extension.audioapps.drive;

/**
 * Pure math for the Average speed zone bar. No Android types, so it runs in plain JVM checks.
 *
 * <p>Colour banding: at or under the limit is green; over the limit but inside the driver's
 * tolerance band is amber; beyond the tolerance is red.
 */
public final class ZoneBarLogic {
    public static final int GREEN_BAND = 0;
    public static final int AMBER_BAND = 1;
    public static final int RED_BAND = 2;

    private ZoneBarLogic() {
    }

    public static float clamp01(float v) {
        if (Float.isNaN(v) || v < 0f) return 0f;
        return Math.min(1f, v);
    }

    /** Progress from remaining metres against the remaining distance seen on zone entry. */
    public static float fromRemaining(int entryLeftM, int leftM) {
        if (entryLeftM <= 50 || leftM < 0) return -1f;
        float p = (entryLeftM - (float) leftM) / entryLeftM;
        return clamp01(p);
    }

    /** Average km/h over [doneM] metres in [ms], or -1 while too short to mean anything. */
    public static int averageKmh(int doneM, long ms) {
        if (doneM < 100 || ms < 5_000L) return -1;
        int kmh = Math.round(doneM * 3600f / ms);
        return kmh > 300 ? -1 : kmh;
    }

    /** True when a zone Waze reports as new is the one it dropped [ms] ago, well before its end. */
    public static boolean sameZone(int lastLeftM, long ms) {
        return lastLeftM > 300 && ms < 10_000L;
    }

    /**
     * Our own average: the distance done in the zone over the time since it was entered.
     *
     * <p>With another app in front or without GPS, Waze repeats an old distance or says nothing. Back again it
     * catches up in one or more steps, the first often a short one. Until the distance has settled, the
     * average from before is shown, and how far the car may be ahead of the distance tells such a step from
     * a route started, stopped or recalculated, after which Waze measures to another end.
     */
    public static final class Average {
        private static final long STALL_MS = 3_000L; // the distance normally moves every second
        private static final long SETTLE_MS = 5_000L;
        private static final long LOST_MS = 90_000L; // stalled for that long, the zone may be another one
        private static final double MAX_MS = 60; // m/s, for a car whose speed is unknown
        private static final double STANDING_KMH = 5; // GPS noise included

        private int entryLeftM = -1; // distance left when the zone was entered
        private long entryAt;
        private int leftM = -1;
        private long updatedAt; // last update, even with the same distance
        private long rightAt; // when [leftM] was last right: the time the average counts to
        private double kmh = -1;
        private long kmhAt;
        private double aheadM; // how far the car may be ahead of [leftM]
        private double earlyM; // how far the last step went beyond the car
        private long settledAt; // the distance stalled or catches up until then
        private int heldM; // done when it stalled, in [heldMs]
        private long heldMs;

        /** Waze's speedometer, negative without GPS. */
        public void speed(double speedKmh, long now) {
            boolean stood = standing();
            kmh = speedKmh;
            kmhAt = now;
            if (stood && !standing()) rightAt = Math.max(rightAt, now); // the stop counts to its end
        }

        private boolean standing() {
            return kmh >= 0 && kmh < STANDING_KMH;
        }

        /**
         * Takes a distance left; [entered]: Waze reports a new zone, [sameId]: it is surely the last one.
         * True when the average did not just go on: a new zone, or another end.
         */
        public boolean update(int left, boolean entered, boolean sameId, long now) {
            if (left < 0) return false;
            long since = now - updatedAt;
            long stalled = now - rightAt;
            boolean still = standing() && since < STALL_MS;
            if (stalled >= STALL_MS) {
                if (now >= settledAt) {
                    heldM = entryLeftM - leftM;
                    heldMs = rightAt - entryAt;
                }
                settledAt = now + SETTLE_MS;
            }
            boolean known = kmh >= 0 && now - kmhAt < STALL_MS && since < STALL_MS;
            double pace = still ? 0 : known ? kmh / 3.6 : MAX_MS;
            aheadM += pace * since / 1000;
            if (now >= settledAt) aheadM = Math.min(aheadM, pace * STALL_MS / 1000);

            int step = leftM - left;
            boolean fresh = leftM < 0 || !sameId
                    && (stalled >= LOST_MS && Math.abs(step) > 100 || entered && !sameZone(leftM, since));
            boolean other = !fresh && (step < -150 || step > 100 + aheadM);
            if (fresh) {
                entryLeftM = left;
                entryAt = now;
                settledAt = 0;
            } else if (other && now < settledAt) {
                // How far the car went since the stall is unknown: neither distance nor time counts.
                entryLeftM = left + heldM;
                entryAt = now - heldMs;
            } else if (other) {
                entryLeftM -= step;
                if (!still) entryAt += now - rightAt;
            }
            double least = known ? kmh / 3.6 / 2 : 3;
            if (fresh || other || still || step > least * since / 1000) {
                rightAt = now;
                earlyM = fresh || other ? 0 : Math.max(0, step - aheadM);
            } else if (known) {
                // A short step is late, not right (Waze slows down just before it stalls), unless the last one
                // was too long: only the time these metres take counts
                double done = Math.max(0, Math.min(step + earlyM, pace * since / 1000));
                rightAt += Math.round(done * 3600 / kmh);
                earlyM = Math.max(0, earlyM + step - done);
            }
            aheadM = fresh || other ? 0 : Math.max(0, aheadM - step);
            leftM = left;
            updatedAt = now;
            return fresh || other;
        }

        /**
         * The average, -1 while unknown. Without a new distance the time only runs on a stopped car: on a
         * moving one the distance is late, and the average would drop and jump back.
         */
        public int kmh(long now) {
            if (now < settledAt) return averageKmh(heldM, heldMs);
            return averageKmh(entryLeftM - leftM, (standing() ? now : rightAt) - entryAt);
        }

        public int entryLeftM() {
            return entryLeftM;
        }
    }

    /** Extra km/h a driver is allowed above the limit before red (max of percent and floor). */
    public static float allowanceKmh(int limitKmh, int tolPct, int tolMin) {
        if (limitKmh <= 0) return 0f;
        int p = Math.max(0, tolPct);
        int m = Math.max(0, tolMin);
        return Math.max(m, limitKmh * (p / 100f));
    }

    /** 0 = green (at/under limit), 1 = amber (inside tolerance), 2 = red (above tolerance). */
    public static int band(int avgKmh, int limitKmh, int tolPct, int tolMin) {
        if (avgKmh < 0 || limitKmh <= 0) return GREEN_BAND;
        if (avgKmh <= limitKmh) return GREEN_BAND;
        return avgKmh > limitKmh + allowanceKmh(limitKmh, tolPct, tolMin) ? RED_BAND : AMBER_BAND;
    }

    /** Converts a value delivered in Waze's speedometer unit into km/h. */
    public static int shownLimitToKmh(int shown, boolean metric) {
        if (shown <= 0) return -1;
        return metric ? shown : Math.round(shown * 1.609344f);
    }

    /**
     * Width of the car card: [wantedW], less where the car screen has not that much room between AA's side
     * cards and Waze's speedometer, never under [minW]. [areaW] is the map's stable area, 0 unknown.
     */
    public static int carBarWidth(int wantedW, int minW, int areaW, int speedoW, int gap) {
        if (areaW <= 0) return wantedW;
        int room = areaW - speedoW - 2 * gap;
        return Math.max(Math.min(minW, wantedW), Math.min(wantedW, room));
    }

    /**
     * Clear pixels to add on the right of the card. Waze centres its bottom pill in the stable area, without
     * minding the speedometer in the right corner: with these the drawn card ends before it.
     */
    public static int carBarPad(int barW, int areaW, int speedoW, int gap) {
        if (areaW <= 0 || speedoW <= 0) return 0;
        int over = areaW / 2 + barW / 2 - (areaW - speedoW - gap);
        int room = areaW / 2 - barW / 2 - gap; // moving further would put the bar under the side card
        return 2 * Math.max(0, Math.min(over, room));
    }

    /** Converts the speedometer callback's average-zone speed parameter into km/h (-1 unknown). */
    public static int avgParamToKmh(int avgParam, boolean metric) {
        if (avgParam < 0) return -1;
        return metric ? avgParam : Math.round(avgParam * 1.609344f);
    }
}
