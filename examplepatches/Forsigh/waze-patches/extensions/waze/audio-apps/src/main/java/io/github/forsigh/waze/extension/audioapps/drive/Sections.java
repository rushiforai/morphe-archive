package io.github.forsigh.waze.extension.audioapps.drive;

import android.location.Location;
import android.media.ToneGenerator;

import io.github.forsigh.waze.extension.audioapps.radars.RadarApi;
import io.github.forsigh.waze.extension.audioapps.radars.RouteTracker;

import java.util.List;

/**
 * Average-speed sections, live: once the car passes a section's start (from the camera feed), the HUD
 * and the car screen show the average so far, the distance left and the highest steady speed that
 * still ends the section at or under its limit.
 *
 * <p>Average = distance driven since the start / time since the start (the GPS trace, not the straight
 * line). Distance left comes from Waze's route when the end lies on it, else the straight line to the
 * end. Advised speed = distance left / time left, where time left = (section length / limit) - elapsed:
 * keeping it, the average lands on the limit; it is never shown above the limit.
 */
final class Sections {
    private static final int START_RADIUS_M = 45;
    private static final int END_RADIUS_M = 60;
    private static final long MAX_MS = 45 * 60_000L;

    private static int[] active;
    private static long startedAt;
    private static double driven;
    private static Location lastFix;
    private static double bestRouteLeft;
    private static double bestStraightLeft;
    private static long carShownAt;
    private static boolean warnedOver;

    private Sections() {
    }

    static void onFix(Location f, RouteTracker.Route r, RouteTracker.Fit at, float sp, float bearing, boolean moving) {
        if (!DriveConfig.on(DriveConfig.SECTION)) {
            if (active != null) end(false);
            return;
        }
        if (active == null) {
            if (!moving || sp < 5) return;
            List<int[]> near = RadarApi.sectionsNear(f.getLatitude(), f.getLongitude(), START_RADIUS_M);
            for (int[] sc : near) {
                if (sc[4] <= 0) continue;
                if (sc[5] >= 0 && !Float.isNaN(bearing) && angle(sc[5], bearing) > 50) continue;
                start(sc, f);
                break;
            }
            return;
        }
        long now = Drive.now();
        if (lastFix != null) {
            float step = lastFix.distanceTo(f);
            long dt = f.getTime() - lastFix.getTime();
            if (validStep(step, dt)) driven += step;
        }
        lastFix = f;
        double routeLeft = routeLeftM(r, at);
        double straightLeft = straightLeftM(f);
        boolean onRoute = routeLeft >= 0;
        double left = onRoute ? routeLeft : straightLeft;
        if (onRoute) {
            if (routeLeft < bestRouteLeft) bestRouteLeft = routeLeft;
        } else {
            if (straightLeft < bestStraightLeft) bestStraightLeft = straightLeft;
        }
        long elapsed = now - startedAt;
        // the end: reached, left behind (going away in the same metric), or the car never got there
        boolean reached = left <= END_RADIUS_M;
        boolean goingAway = onRoute
                ? shouldAbortOnRoute(routeLeft, bestRouteLeft)
                : straightLeft > bestStraightLeft + 800;
        if (reached || goingAway || elapsed > MAX_MS) {
            double best = onRoute ? bestRouteLeft : Math.min(bestRouteLeft, bestStraightLeft);
            end(reached || (goingAway && best < 300));
            return;
        }
        int limit = active[4];
        double secs = Math.max(1, elapsed / 1000.0);
        int avg = (int) Math.round(driven / secs * 3.6);
        double total = driven + left;
        double allowedSecs = total / (limit / 3.6);
        double leftSecs = allowedSecs - secs;
        int advised = leftSecs <= 0 ? 0 : (int) Math.min(limit, Math.floor(left / leftSecs * 3.6));
        boolean over = elapsed > 20_000 && avg > limit;
        boolean nearLimit = !over && avg >= limit - 3;
        float progress = total > 10 ? (float) Math.max(0.0, Math.min(1.0, driven / total)) : 0f;
        String unit = RadarApi.speedUnit();
        String text = T.f("Avg %1$d / %2$d %3$s · %4$s", RadarApi.speed(avg), RadarApi.speed(limit), unit, RadarApi.distance((int) left))
                + "\n" + (advised > 0
                ? T.f("Keep at most %1$d %2$s", RadarApi.speed(advised), unit)
                : T.t("Average above the limit"));
        int color = over ? Hud.RED : nearLimit ? Hud.AMBER : Hud.GREEN;
        Hud.setProgress("section", text, color, 80, 5000, progress);
        if (over && !warnedOver) {
            warnedOver = true;
            if (DriveConfig.on(DriveConfig.CAM_BEEP)) Sound.tone(Sound.CAMERA, ToneGenerator.TONE_PROP_BEEP2, 300);
        } else if (!over) {
            warnedOver = false;
        }
        if (now - carShownAt > 20_000
                && CarNotice.show(T.f("Section: average %1$d %2$s", RadarApi.speed(avg), unit),
                        advised > 0 ? T.f("Keep at most %1$d %2$s", RadarApi.speed(advised), unit)
                                : T.t("Average above the limit"), 8000)) {
            carShownAt = now; // a car busy with another alert gets it at the next fix
        }
    }

    private static void start(int[] sc, Location f) {
        active = sc;
        startedAt = Drive.now();
        driven = 0;
        lastFix = f;
        bestRouteLeft = Double.MAX_VALUE;
        bestStraightLeft = Double.MAX_VALUE;
        warnedOver = false;
        carShownAt = 0;
        Drive.log("section: started, limit " + sc[4] + " km/h");
        if (DriveConfig.on(DriveConfig.CAM_BEEP)) {
            Sound.tone(Sound.CAMERA, ToneGenerator.TONE_PROP_BEEP, 220);
        }
        Hud.set("section", T.f("Section control: limit %1$d %2$s", RadarApi.speed(sc[4]), RadarApi.speedUnit()),
                Hud.AMBER, 80, 5000);
        CarNotice.show(T.t("Section control"), T.f("Limit %1$d %2$s", RadarApi.speed(sc[4]), RadarApi.speedUnit()), 6000);
    }

    private static void end(boolean finished) {
        int[] sc = active;
        active = null;
        if (sc == null) return;
        double secs = Math.max(1, (Drive.now() - startedAt) / 1000.0);
        int avg = (int) Math.round(driven / secs * 3.6);
        Drive.log("section: " + (finished ? "finished" : "left") + ", average " + avg + " km/h over "
                + Math.round(driven) + " m");
        if (finished && driven > 300) {
            Hud.set("section", T.f("Section finished: average %1$d %2$s", RadarApi.speed(avg), RadarApi.speedUnit()),
                    avg > sc[4] ? Hud.RED : Hud.GREEN, 80, 8000);
            Stats.onSection();
        } else {
            Hud.clear("section");
        }
    }

    /** Rejects impossible GPS jumps (e.g. > 80 m/s or > 2 km single step). Pure, for tests. */
    static boolean validStep(float distM, long dtMs) {
        if (distM < 0 || distM > 2000) return false;
        if (dtMs <= 0) return distM <= 120;
        return distM <= Math.max(120.0, dtMs / 1000.0 * 80.0);
    }

    /** True when route-based remaining distance grew > 800 m past the best on-route distance. Pure. */
    static boolean shouldAbortOnRoute(double routeLeft, double bestRoute) {
        return bestRoute < Double.MAX_VALUE && routeLeft > bestRoute + 800;
    }

    /** Metres to the section's end along Waze's route, or -1 when not on the route. */
    private static double routeLeftM(RouteTracker.Route r, RouteTracker.Fit at) {
        if (r != null && at != null) {
            double eLat = active[2] / 1e6, eLon = active[3] / 1e6;
            RouteTracker.Fit end = RouteTracker.ahead(r, at.segment, eLat, eLon, 0, 30_000, -1);
            if (end != null && end.lateral < 60) return Math.max(0, end.along - at.along);
        }
        return -1;
    }

    /** Straight-line metres to the section's end. */
    private static double straightLeftM(Location f) {
        double eLat = active[2] / 1e6, eLon = active[3] / 1e6;
        float[] out = new float[1];
        Location.distanceBetween(f.getLatitude(), f.getLongitude(), eLat, eLon, out);
        return out[0];
    }

    static boolean active() {
        return active != null;
    }

    private static double angle(double a, double b) {
        return Math.abs(((a - b) % 360 + 540) % 360 - 180);
    }
}
