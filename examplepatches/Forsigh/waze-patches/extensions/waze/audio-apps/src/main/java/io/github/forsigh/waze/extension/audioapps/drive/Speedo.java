package io.github.forsigh.waze.extension.audioapps.drive;


import io.github.forsigh.waze.extension.audioapps.radars.RadarApi;

/**
 * Waze's speedometer, as the native layer hands it to the phone and car screens
 * ({@code updateSpeedometerJNI}): the speed shown, the road's limit, the true speed in km/h.
 *
 * <ul>
 *   <li>Calibration: the speed shown gets the driver's offset (a car's own speedometer reads a few
 *   km/h high; this matches it). Alerts use the true GPS speed.</li>
 *   <li>Limit profile: a young driver, a trailer, a motorhome or a truck has a lower top speed than the
 *   road sign. The limit shown is capped to the profile's value.</li>
 *   <li>Single max overspeed threshold: either +X km/h (or mph) OR +X % over the limit. Only alerts
 *   once that threshold is crossed, avoiding redundant HUD pills since Waze already highlights its
 *   own speedometer in red for minor overspeeds. Silent: only speed cameras beep.</li>
 * </ul>
 */
public final class Speedo {
    private static volatile boolean metric = true;
    private static volatile int roadLimitShown;
    private static volatile int capLimitKmh;
    private static volatile int realKmh;
    private static boolean overActive;

    private Speedo() {
    }

    /** Hook, first thing in {@code updateSpeedometerJNI}: Waze's values before any change. Never throws. */
    public static void observe(int speed, String units, boolean isMetric, int maxSpeedRoad, double kph,
                               boolean hasAvgZone, int avgZone, boolean avgZoneOver) {
        try {
            metric = isMetric;
            roadLimitShown = maxSpeedRoad;
            realKmh = (int) Math.round(kph);
            int lim = limit(maxSpeedRoad);
            capLimitKmh = lim <= 0 ? 0 : (isMetric ? lim : (int) Math.round(lim * 1.609344));
            final int kmh = realKmh, limKmh = capLimitKmh;
            Drive.MAIN.post(new Runnable() {
                @Override
                public void run() {
                    Drive.guard("overspeed", new Runnable() {
                        @Override
                        public void run() {
                            overspeed(kmh, limKmh);
                        }
                    });
                }
            });
        } catch (Throwable ignored) {
        }
    }

    /** Hook: the speed Waze shows, in its unit, plus the driver's calibration. Never throws. */
    public static int speed(int shown) {
        try {
            int offset = DriveConfig.num(DriveConfig.SPEED_OFFSET);
            if (offset == 0 || shown <= 0) return shown;
            return Math.max(0, shown + offset);
        } catch (Throwable t) {
            return shown;
        }
    }

    /** Hook: the road's limit as Waze shows it (its unit), capped by the driver's profile. Never throws. */
    public static int limit(int shown) {
        try {
            int capKmh = profileCapKmh();
            if (capKmh <= 0 || shown <= 0) return shown;
            int cap = metric ? capKmh : (int) Math.round(capKmh / 1.609344);
            return Math.min(shown, cap);
        } catch (Throwable t) {
            return shown;
        }
    }

    /** The profile's top speed in km/h, 0 for none. */
    static int profileCapKmh() {
        int profile = DriveConfig.num(DriveConfig.PROFILE);
        if (profile == DriveConfig.PROFILE_NONE) return 0;
        int cap = DriveConfig.num(DriveConfig.PROFILE_CAP);
        return cap >= 30 && cap <= 200 ? cap : 0;
    }

    /** Preset top speed of a profile (km/h): the panel writes it when the driver picks the profile. */
    static int presetCap(int profile) {
        switch (profile) {
            case DriveConfig.PROFILE_YOUNG: return 110;
            case DriveConfig.PROFILE_TRAILER: return 90;
            case DriveConfig.PROFILE_MOTORHOME: return 100;
            case DriveConfig.PROFILE_TRUCK: return 90;
            default: return 110;
        }
    }

    /** The limit in force for the car now (km/h, profile included), 0 when Waze knows none. */
    public static int limitKmh() {
        return capLimitKmh;
    }

    /** Waze's true speed (km/h) from the last speedometer update. */
    static int realKmh() {
        return realKmh;
    }

    /**
     * True when {@code kmh} exceeds {@code limitKmh} by at least {@code val}
     * ({@code mode == 0}: +X km/h or mph; {@code mode == 1}: +X %). Pure, for tests.
     */
    static boolean exceeds(int kmh, int limitKmh, int mode, int val, boolean isMetric) {
        if (limitKmh <= 0 || val <= 0 || kmh <= limitKmh) return false;
        int over = kmh - limitKmh;
        if (mode == 1) return over * 100.0 / limitKmh >= val;
        double threshKmh = isMetric ? val : val * 1.609344;
        return over >= threshKmh;
    }

    private static void overspeed(int kmh, int limKmh) {
        if (!DriveConfig.on(DriveConfig.OVER_ON)) {
            if (overActive) Hud.clear("over");
            overActive = false;
            return;
        }
        int mode = DriveConfig.num(DriveConfig.OVER_MODE);
        int val = DriveConfig.num(DriveConfig.OVER_VAL);
        boolean active = exceeds(kmh, limKmh, mode, val, metric);
        // 1 km/h slack on exit so speed right on the line does not chatter; never hold at <= limit
        if (!active && overActive && kmh > limKmh && exceeds(kmh + 1, limKmh, mode, val, metric)) {
            active = true;
        }
        boolean entered = active && !overActive;
        overActive = active;
        if (!active) {
            Hud.clear("over");
            return;
        }
        int over = Math.max(0, kmh - limKmh);
        String unit = RadarApi.speedUnit();
        int overShown = RadarApi.speed(over);
        String text = T.f("+%1$d %2$s over the limit", overShown, unit);
        // the badge shows the excess big and the words under it, whatever the language's word order
        String big = "+" + overShown + " " + unit;
        Hud.set("over", text.startsWith(big) ? big + "\n" + text.substring(big.length()).trim() : text,
                Hud.RED, 85, 3000);
        // silent on purpose: a wrong community speed limit must not beep at the driver; only cameras beep
        if (entered) CarNotice.show(T.t("Overspeed alerts"), text, 5000);
    }
}
