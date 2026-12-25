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

    /**
     * When the average counts to: the last distance received, as Waze sends one every few seconds and a
     * clock running between two of them would make the average drop and jump back. Without news for
     * 10 s the car stands still, and the time counts again.
     */
    public static long averageUntil(long lastUpdate, long now) {
        return now - lastUpdate < 10_000L ? lastUpdate : now;
    }

    /**
     * False when the distance left did not just go down with the drive in [ms]: a route started, stopped or
     * recalculated inside the zone has Waze measure it to another end.
     */
    public static boolean continuous(int lastLeftM, int leftM, long ms) {
        return leftM <= lastLeftM + 150 && lastLeftM - leftM <= 100 + ms / 10;
    }

    /** True when a zone Waze reports as new is the one it dropped [ms] ago, well before its end. */
    public static boolean sameZone(int lastLeftM, long ms) {
        return lastLeftM > 300 && ms < 10_000L;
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
