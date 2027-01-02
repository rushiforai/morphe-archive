package tw.maps;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

import tw.maps.SpeedCameraData.Camera;

/**
 * Decides from one location after the other when to sound. No Android in here, so a drive can be simulated.
 *
 * What counts as "ahead" (on the line being driven, close enough for the speed, chiming once for a pair
 * at one junction) follows SpeedCameras.alert of Ungoogled Maps / Dutch App Patches (GPLv3).
 */
final class SpeedCameraAlerter {
    enum Sound { NONE, AHEAD, TOO_FAST, ENFORCEMENT, PASSED, ENTERED }

    static final double SECONDS_AHEAD = 20, MIN_REACH_M = 250, MAX_REACH_M = 1000;
    /** Technology enforcement is mostly at junctions in town, where 20 seconds are two junctions. */
    static final double TECH_SECONDS_AHEAD = 10, TECH_MIN_REACH_M = 100, TECH_MAX_REACH_M = 400;
    /** How far beside the line being driven a camera may be. */
    static final double ASIDE_M = 50;
    /** About 14 km/h: walking pace, or rolling up to the lights. */
    static final double MIN_SPEED = 4;
    /** Over the limit by this much is "clearly": more than the error of GPS speed. */
    static final double MARGIN_KMH = 5;
    /** A camera sounds again only this long after it was last ahead. */
    static final long COOLDOWN_MS = 5 * 60_000;
    /** From the start of one sound to that of the next, so that each is heard as one of its own. */
    static final long BETWEEN_MS = 2000;
    /** Two fixes in a row must agree; fixes further apart than this are not in a row. */
    private static final long IN_A_ROW_MS = 3500;
    private static final double SAME_PLACE_M = 50;
    /** Technology enforcement this close to what sounded is the same place: the other approaches of a junction. */
    private static final double TECH_SAME_PLACE_M = 100;
    /** As far from a speed camera as enforcement that measures no speed is still at the same junction. */
    private static final double OTHER_JUNCTION_M = 70;

    /** Which cameras are on the road above or beneath the one driven on: nothing is said of them. */
    volatile Predicate<String> elsewhere = id -> false;

    private static final class Seen {
        long last;
        boolean tooFast;
    }

    /**
     * The ids (Camera.id) of what Maps itself shows and announces. THE PLACE TO SKIP THEM: none of them sounds here,
     * and neither does technology enforcement at the same place. Set from any thread; never change the set itself.
     */
    volatile Set<String> shownNatively = Collections.emptySet();

    private final Map<String, Seen> seen = new HashMap<>();
    private Set<String> candidates = new HashSet<>();
    private long previous = Long.MIN_VALUE / 2, sounded = Long.MIN_VALUE / 2;
    /** The id of what at() last sounded for, for the log. */
    volatile String last = "";

    /**
     * Either list may be null, when it is switched off. [speed] in m/s, [heading] in degrees, [now] in
     * milliseconds of a clock that never goes back.
     */
    synchronized Sound at(SpeedCameraData cameras, SpeedCameraData tech, double lat, double lng, double speed,
                          double heading, long now) {
        if (Double.isNaN(heading) || !(speed >= MIN_SPEED)) return Sound.NONE;
        Set<String> before = now - previous <= IN_A_ROW_MS ? candidates : new HashSet<>(), natively = shownNatively;
        candidates = new HashSet<>();
        previous = now;
        seen.values().removeIf(s -> now - s.last > COOLDOWN_MS);

        // Speed cameras first. Both lists are in order of distance, so the nearest goes first; what has to
        // wait, for that or for the sound before to end, gets its turn with a later fix.
        List<Camera> ahead = ahead(cameras, lat, lng, heading, reach(speed, SECONDS_AHEAD, MIN_REACH_M, MAX_REACH_M));
        List<Camera> techAhead = ahead(tech, lat, lng, heading,
                reach(speed, TECH_SECONDS_AHEAD, TECH_MIN_REACH_M, TECH_MAX_REACH_M));
        for (Camera c : ahead) candidates.add(c.id);
        for (Camera c : techAhead) candidates.add(c.id);
        for (String id : candidates) if (seen.containsKey(id)) seen.get(id).last = now;
        // One place, one alert: the speed camera's.
        for (Camera c : ahead) {
            for (Camera t : techAhead) if (onePlace(c, t, apart(c, t))) see(t, now);
        }
        if (now - sounded < BETWEEN_MS) return Sound.NONE;

        for (Camera c : ahead) {
            if (natively.contains(c.id) || elsewhere.test(c.id)) continue;
            Seen s = seen.get(c.id);
            if (s == null && before.contains(c.id)) {
                for (Camera other : cameras.near(c.lat, c.lng)) {
                    if (other.watches(heading) && apart(c, other) <= SAME_PLACE_M) see(other, now);
                }
                sounded = now;
                last = c.id;
                return Sound.AHEAD;
            }
            if (s != null && !s.tooFast && c.limit > 0 && speed * 3.6 > c.limit + MARGIN_KMH) {
                for (Camera other : ahead) {
                    if (seen.containsKey(other.id) && apart(c, other) <= SAME_PLACE_M) seen.get(other.id).tooFast = true;
                }
                sounded = now;
                last = c.id;
                return Sound.TOO_FAST;
            }
        }
        for (Camera c : techAhead) {
            if (natively.contains(c.id) || seen.containsKey(c.id) || !before.contains(c.id) || elsewhere.test(c.id)) continue;
            for (Camera other : tech.near(c.lat, c.lng)) if (onePlace(c, other, apart(c, other))) see(other, now);
            sounded = now;
            last = c.id;
            return Sound.ENFORCEMENT;
        }
        return Sound.NONE;
    }

    /**
     * Whether two cameras so many metres apart are one place with one alert. The other list often has a speed camera
     * once more, up to 100 m off; where it has one without speed, that is the same only at the same junction, and never
     * when one is on the elevated road and the other beneath.
     */
    static boolean onePlace(Camera a, Camera b, double metres) {
        if (a.local == b.local || CameraPlace.measures(a.local ? a : b)) return metres <= TECH_SAME_PLACE_M;
        return metres <= OTHER_JUNCTION_M && !RoadLevels.apart(a, b);
    }

    /** Whether this camera, or one at its place, has sounded here a short while ago. */
    synchronized boolean sounded(String id) { return seen.containsKey(id); }

    private void see(Camera c, long now) {
        seen.computeIfAbsent(c.id, id -> new Seen()).last = now;
    }

    private static double reach(double speed, double seconds, double min, double max) {
        return Math.max(min, Math.min(max, speed * seconds));
    }

    /** Those on the line being driven that watch this direction, the nearest first. */
    static List<Camera> ahead(SpeedCameraData data, double lat, double lng, double heading, double reach) {
        List<Camera> out = new ArrayList<>();
        if (data == null) return out;
        double sin = Math.sin(Math.toRadians(heading)), cos = Math.cos(Math.toRadians(heading));
        Map<Camera, Double> distance = new HashMap<>();
        for (Camera c : data.near(lat, lng)) {
            double y = north(lat, c.lat), x = east(lat, lng, c.lng);
            double ahead = x * sin + y * cos, aside = Math.abs(x * cos - y * sin);
            if (ahead > reach || aside > ASIDE_M || ahead < aside || !c.watches(heading)) continue;
            distance.put(c, ahead);
            out.add(c);
        }
        out.sort((a, b) -> Double.compare(distance.get(a), distance.get(b)));
        return out;
    }

    /** The metres to [c] along the line being driven. */
    static double ahead(Camera c, double lat, double lng, double heading) {
        return east(lat, lng, c.lng) * Math.sin(Math.toRadians(heading)) + north(lat, c.lat) * Math.cos(Math.toRadians(heading));
    }

    static double metres(double lat, double lng, double toLat, double toLng) { return Math.hypot(north(lat, toLat), east(lat, lng, toLng)); }

    private static double apart(Camera a, Camera b) { return metres(a.lat, a.lng, b.lat, b.lng); }

    private static double north(double from, double to) { return (to - from) * 110_750; }

    private static double east(double lat, double from, double to) {
        return (to - from) * 111_320 * Math.cos(Math.toRadians(lat));
    }
}
