package io.github.forsigh.waze.extension.audioapps.drive;

import android.location.Location;

import io.github.forsigh.waze.extension.audioapps.radars.RadarApi;
import io.github.forsigh.waze.extension.audioapps.radars.RouteTracker;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * The reports on Waze's routes, from its routing answers ({@link Routes}):
 *
 * <ul>
 *   <li>Police reports: their age and their confirmations. Approaching one, the HUD reads "Police in
 *   800 m · reported 12 min ago · confirmed 3 min ago · 4 thumbs up", so the driver knows how fresh
 *   it is. This only describes Waze's own public report, which Waze itself announces.</li>
 *   <li>Traffic jams: their speed in figures, as labels on the map at each slowed stretch
 *   ("12 km/h"), and on the HUD for the next one ahead.</li>
 * </ul>
 */
final class Events {
    private static final int POLICE_AHEAD_M = 1500;
    private static final int JAM_AHEAD_M = 5000;
    /** Distance within which a Waze police alert is considered to match a known fixed camera. */
    static final int FIXED_CAM_MATCH_M = 300;
    static final int FIXED_CAM_ROUTE_MATCH_M = 450;
    static final int FIXED_CAM_RADIAL_MATCH_M = 300;
    private static final long LIVE_TTL_MS = 6000L;

    /** {lat, lon, firstMs, lastMs, thumbs, reports, id, mobile (1 = no fixed camera nearby)}. */
    private static final List<double[]> police = new ArrayList<>();
    /** {lat, lon, speedKmh, lengthM, delayS, id}. */
    private static final List<double[]> jams = new ArrayList<>();
    private static final long PREVIEW_TTL_MS = 2 * 60_000L;
    private static final Set<Long> shownPolice = new HashSet<>();
    private static long jamShownId;
    private static long loadedAt;
    private static int liveDistM;
    private static long liveReportId;
    private static int liveThumbs;
    private static boolean liveMobile;
    private static long liveSeenAt;
    private static long lastAnonPoliceNoticeAt;
    private static final long ANON_POLICE_COOLDOWN_MS = 60_000L;

    /**
     * Pure decision rule for whether a Waze police alert should be labelled as a likely mobile check.
     * Suppresses the flag when a fixed camera matches or while Radarbot is enabled but not loaded yet.
     */
    static boolean isMobileCheck(boolean camerasOn, boolean camerasLoaded, boolean fixedCamNearby, long subType) {
        if (fixedCamNearby) return false;
        if (camerasOn && !camerasLoaded) return false;
        return true;
    }

    private Events() {
    }

    /** New routing answer: the reports on all its alternatives (the driver may take any). */
    static void onRoutes(List<Routes.Alt> alts) {
        police.clear();
        jams.clear();
        Set<Long> seen = new HashSet<>();
        for (Routes.Alt a : alts) {
            for (Object ev : a.events) {
                long id = Routes.asLong(Routes.call(ev, "getAlertId"), 0);
                Object type = Routes.call(ev, "getAlertType");
                String t = type == null ? "" : String.valueOf(type).toUpperCase(Locale.ROOT);
                double[] at = point(Routes.call(ev, "getLocation"));
                if (at == null) at = point(Routes.call(ev, "getPosStart"));
                if (at == null) continue;
                long key = id != 0 ? id : (long) (at[0] * 1e6) * 31 + (long) (at[1] * 1e6);
                if (!seen.add(key)) continue;
                if (t.contains("POLICE")) {
                    long first = ms(Routes.asLong(Routes.call(ev, "getFirstReportedTimestamp"), 0));
                    long last = ms(Routes.asLong(Routes.call(ev, "getLastReportedTimestamp"), 0));
                    int thumbs = (int) Routes.asLong(Routes.call(ev, "getNumThumbsUp"), 0);
                    int reports = (int) Routes.asLong(Routes.call(ev, "getNumReported"), 0);
                    boolean camsOn = RadarApi.camerasOn(Drive.app());
                    boolean fixedNear = RadarApi.hasFixedCameraNearRoute(
                            RouteTracker.current(), at[0], at[1], FIXED_CAM_ROUTE_MATCH_M, FIXED_CAM_RADIAL_MATCH_M);
                    boolean mobile = isMobileCheck(camsOn, RadarApi.camerasLoaded(), fixedNear, 0);
                    police.add(new double[] {at[0], at[1], first, last, thumbs, reports, key, mobile ? 1 : 0});
                } else if (Routes.isTraffic(t)) {
                    long len = Routes.asLong(Routes.call(ev, "getTotalLengthMeters"), 0);
                    long secs = Routes.asLong(Routes.call(ev, "getTotalTimeSeconds"), 0);
                    long delay = Routes.asLong(Routes.call(ev, "getDelaySeconds"), 0);
                    if (len < 100 || secs <= 0) continue;
                    double kmh = len / (double) secs * 3.6;
                    if (kmh > 90) continue;
                    double[] mid = point(Routes.call(ev, "getLocation"));
                    if (mid == null) mid = at;
                    jams.add(new double[] {mid[0], mid[1], kmh, len, delay, key});
                }
            }
        }
        loadedAt = Drive.now();
        Drive.log("events: " + police.size() + " police, " + jams.size() + " jams on the routes");
        refreshMap();
    }

    /** Re-evaluates cached route police alerts after Radarbot cameras finish loading or rebuilding. */
    static void onCamerasUpdated() {
        boolean camsOn = RadarApi.camerasOn(Drive.app());
        boolean camsLoaded = RadarApi.camerasLoaded();
        RouteTracker.Route rt = RouteTracker.current();
        boolean changed = false;
        for (double[] p : police) {
            boolean fixedNear = RadarApi.hasFixedCameraNearRoute(
                    rt, p[0], p[1], FIXED_CAM_ROUTE_MATCH_M, FIXED_CAM_RADIAL_MATCH_M);
            double next = isMobileCheck(camsOn, camsLoaded, fixedNear, 0) ? 1 : 0;
            if (p[7] != next) {
                p[7] = next;
                changed = true;
            }
        }
        if (changed) refreshMap();
        if (liveSeenAt > 0 && Drive.now() - liveSeenAt <= LIVE_TTL_MS) {
            boolean fixedNear = RadarApi.hasFixedCameraAheadAt(liveDistM, 350);
            liveMobile = isMobileCheck(camsOn, camsLoaded, fixedNear, 0);
            showLivePoliceIfNeeded();
        }
    }

    /** Updates live police alert received from Waze's banner arbiter (works in free drive and on route). */
    static void onLivePolice(int distanceM, long reportId, long subType, int thumbsUp) {
        if (distanceM < 0 || distanceM > POLICE_AHEAD_M) return;
        if (reportId != 0) {
            for (double[] p : police) {
                if ((long) p[6] == reportId) {
                    if (thumbsUp > (int) p[4]) p[4] = thumbsUp;
                    return;
                }
            }
        }
        boolean camsOn = RadarApi.camerasOn(Drive.app());
        boolean fixedNear = RadarApi.hasFixedCameraAheadAt(distanceM, 350);
        liveDistM = distanceM;
        liveReportId = reportId;
        liveThumbs = Math.max(0, thumbsUp);
        liveMobile = isMobileCheck(camsOn, RadarApi.currentCountryLoaded(), fixedNear, subType);
        liveSeenAt = Drive.now();
        showLivePoliceIfNeeded();
    }

    /** Clears all route-scoped events and map labels when navigation ends. */
    static void clear() {
        police.clear();
        jams.clear();
        shownPolice.clear();
        jamShownId = 0;
        loadedAt = 0;
        liveSeenAt = 0;
        liveDistM = 0;
        lastAnonPoliceNoticeAt = 0;
        Hud.clear("police");
        Hud.clear("jam");
        RadarApi.mapLabels("jams", null);
        RadarApi.mapLabels("checks", null);
    }

    /** True when previewed route events should expire because the driver never started navigation. Pure. */
    static boolean isPreviewExpired(boolean hasRoute, long loadedAtMs, long nowMs) {
        return !hasRoute && loadedAtMs > 0 && nowMs - loadedAtMs > PREVIEW_TTL_MS;
    }

    /**
     * The jams worth a label: slowest first, dropping any within minMeters of one already kept, so a
     * town's many short jams don't pile up into unreadable labels. Spots in taken (other labels,
     * {lat, lon}) keep their room too. Pure.
     */
    static List<double[]> declutter(List<double[]> all, List<double[]> taken, double minMeters) {
        List<double[]> sorted = new ArrayList<>(all);
        sorted.sort((a, b) -> Double.compare(a[2], b[2]));
        List<double[]> kept = new ArrayList<>(taken);
        for (double[] j : sorted) {
            boolean near = false;
            for (double[] k : kept) {
                double dy = (j[0] - k[0]) * 111_320;
                double dx = (j[1] - k[1]) * 111_320 * Math.cos(Math.toRadians(j[0]));
                if (dx * dx + dy * dy < minMeters * minMeters) { near = true; break; }
            }
            if (!near) kept.add(j);
        }
        return kept.subList(taken.size(), kept.size());
    }

    /** The jam speed labels and likely police-check labels on Waze's map, or none (feature off). */
    static void refreshMap() {
        List<double[]> checkSpots = new ArrayList<>();
        if (DriveConfig.on(DriveConfig.POLICE_CHECK)) {
            for (double[] p : police) if (p[7] >= 0.5) checkSpots.add(p);
        }
        if (!DriveConfig.on(DriveConfig.JAM_SPEED) || jams.isEmpty()) {
            RadarApi.mapLabels("jams", null);
        } else {
            List<Object[]> labels = new ArrayList<>();
            for (double[] j : declutter(jams, checkSpots, 4000)) {
                int shown = RadarApi.speed((int) Math.round(j[2]));
                int color = j[2] < 20 ? 0xFFD32F2F : j[2] < 45 ? 0xFFF57C00 : 0xFFF9A825;
                labels.add(new Object[] {(int) Math.round(j[0] * 1e6), (int) Math.round(j[1] * 1e6), color,
                        shown + " " + RadarApi.speedUnit()});
            }
            RadarApi.mapLabels("jams", labels);
        }
        if (!DriveConfig.on(DriveConfig.POLICE_CHECK) || police.isEmpty()) {
            RadarApi.mapLabels("checks", null);
        } else {
            List<Object[]> checks = new ArrayList<>();
            String tag = T.t("Check?");
            for (double[] p : police) {
                if (p[7] < 0.5) continue;
                checks.add(new Object[] {(int) Math.round(p[0] * 1e6), (int) Math.round(p[1] * 1e6), 0xFFC62828, tag});
            }
            RadarApi.mapLabels("checks", checks.isEmpty() ? null : checks);
        }
    }

    static void onFix(RouteTracker.Route r, RouteTracker.Fit at) {
        if ((!police.isEmpty() || !jams.isEmpty()) && isPreviewExpired(r != null, loadedAt, Drive.now())) {
            clear();
            return;
        }
        Location f = Drive.fix;
        if (f == null) return;
        if (DriveConfig.on(DriveConfig.POLICE_INFO) || DriveConfig.on(DriveConfig.POLICE_CHECK)) policeAhead(r, at, f);
        if (DriveConfig.on(DriveConfig.JAM_SPEED)) jamAhead(r, at, f);
    }

    private static void policeAhead(RouteTracker.Route r, RouteTracker.Fit at, Location f) {
        boolean checksOn = DriveConfig.on(DriveConfig.POLICE_CHECK);
        boolean infoOn = DriveConfig.on(DriveConfig.POLICE_INFO);
        double[] best = null;
        double bestD = Double.MAX_VALUE;
        for (double[] p : police) {
            if (p[7] >= 0.5 && RadarApi.hasFixedCameraNear(p[0], p[1], FIXED_CAM_RADIAL_MATCH_M, Drive.bearing)) {
                p[7] = 0;
            }
            if (!infoOn && p[7] < 0.5) continue;
            double d = ahead(r, at, f, p[0], p[1], POLICE_AHEAD_M);
            if (d >= 0 && d < bestD) {
                bestD = d;
                best = p;
            }
        }
        if (best == null) {
            if (!showLivePoliceIfNeeded()) Hud.clear("police");
            return;
        }
        boolean mobile = checksOn && best[7] >= 0.5;
        long now = System.currentTimeMillis();
        String title = mobile ? T.f("Likely police check · %1$s", RadarApi.distance((int) bestD))
                : T.f("Police · %1$s", RadarApi.distance((int) bestD));
        StringBuilder meta = new StringBuilder();
        if (best[2] > 0) meta.append(age(now - (long) best[2]));
        if (best[3] > 0 && Math.abs((long) best[3] - (long) best[2]) >= 60_000) {
            if (meta.length() > 0) meta.append(" · ");
            meta.append("✓ ").append(age(now - (long) best[3]));
        }
        if (best[4] > 0) {
            if (meta.length() > 0) meta.append(" · ");
            meta.append((int) best[4]).append(" 👍");
        }
        String text = meta.length() > 0 ? title + "\n" + meta : title;
        Hud.set("police", text, mobile ? Hud.RED : Hud.BLUE, mobile ? 65 : 55, 3000);
        long id = (long) best[6];
        // marked only once on screen: a car busy with another alert gets it at the next fix
        if (!shownPolice.contains(id) && CarNotice.show(title, meta.toString(), 7000)) {
            shownPolice.add(id);
        }
    }

    private static boolean showLivePoliceIfNeeded() {
        boolean checksOn = DriveConfig.on(DriveConfig.POLICE_CHECK);
        boolean infoOn = DriveConfig.on(DriveConfig.POLICE_INFO);
        if (!checksOn && !infoOn) return false;
        long now = Drive.now();
        if (liveSeenAt <= 0 || now - liveSeenAt > LIVE_TTL_MS || liveDistM > POLICE_AHEAD_M) {
            if (liveSeenAt > 0 && now - liveSeenAt > LIVE_TTL_MS) {
                liveSeenAt = 0;
                liveDistM = 0;
            }
            return false;
        }
        if (!infoOn && !liveMobile) return false;
        boolean mobile = checksOn && liveMobile;
        String title = mobile ? T.f("Likely police check · %1$s", RadarApi.distance(liveDistM))
                : T.f("Police · %1$s", RadarApi.distance(liveDistM));
        String meta = liveThumbs > 0 ? liveThumbs + " 👍" : "";
        String text = meta.isEmpty() ? title : title + "\n" + meta;
        Hud.set("police", text, mobile ? Hud.RED : Hud.BLUE, mobile ? 65 : 55, 3000);
        if (liveReportId != 0) {
            if (!shownPolice.contains(liveReportId) && CarNotice.show(title, meta, 7000)) {
                shownPolice.add(liveReportId);
            }
        } else if (lastAnonPoliceNoticeAt == 0 || now - lastAnonPoliceNoticeAt >= ANON_POLICE_COOLDOWN_MS) {
            if (CarNotice.show(title, meta, 7000)) {
                lastAnonPoliceNoticeAt = now;
            }
        }
        return true;
    }

    private static void jamAhead(RouteTracker.Route r, RouteTracker.Fit at, Location f) {
        double[] best = null;
        double bestD = Double.MAX_VALUE;
        for (double[] j : jams) {
            double d = ahead(r, at, f, j[0], j[1], JAM_AHEAD_M);
            if (d >= 0 && d < bestD) {
                bestD = d;
                best = j;
            }
        }
        if (best == null) {
            Hud.clear("jam");
            return;
        }
        String text = T.f("Traffic %1$d %2$s over %3$s, in %4$s", RadarApi.speed((int) Math.round(best[2])),
                RadarApi.speedUnit(), RadarApi.distance((int) best[3]), RadarApi.distance((int) bestD));
        if (best[4] >= 60) text += " (+" + Math.round(best[4] / 60) + " min)";
        Hud.set("jam", text, Hud.AMBER, 30, 3000);
        if ((long) best[5] != jamShownId
                && CarNotice.show(T.f("Traffic %1$d %2$s", RadarApi.speed((int) Math.round(best[2])), RadarApi.speedUnit()),
                        T.f("over %1$s, in %2$s", RadarApi.distance((int) best[3]), RadarApi.distance((int) bestD)), 6000)) {
            jamShownId = (long) best[5];
        }
    }

    /**
     * Metres to a point ahead of the car: along Waze's route when the car is on it and the point lies on
     * it, else the straight line when the point is roughly ahead. -1 when behind or beyond {@code max}.
     */
    static double ahead(RouteTracker.Route r, RouteTracker.Fit at, Location f, double lat, double lon, int max) {
        if (r != null && at != null) {
            RouteTracker.Fit p = RouteTracker.ahead(r, at.segment, lat, lon, 0, max, -1);
            if (p != null && p.lateral < 80) {
                double d = p.along - at.along;
                return d >= -30 && d <= max ? Math.max(0, d) : -1;
            }
            return -1;
        }
        float[] out = new float[2];
        Location.distanceBetween(f.getLatitude(), f.getLongitude(), lat, lon, out);
        if (out[0] > max) return -1;
        float b = Drive.bearing;
        if (Float.isNaN(b) || out[0] < 50) return out[0];
        double off = Math.abs(((out[1] - b) % 360 + 540) % 360 - 180);
        return off <= 35 ? out[0] : -1;
    }

    /** "12 min", "2 h 05", "3 d". */
    static String age(long ms) {
        long min = Math.max(0, ms / 60_000);
        if (min < 1) return T.t("less than 1 min");
        if (min < 60) return min + " min";
        if (min < 48 * 60) return String.format(Locale.ROOT, "%d h %02d", min / 60, min % 60);
        return (min / 1440) + " d";
    }

    /** Epoch seconds or milliseconds to milliseconds. */
    static long ms(long ts) {
        if (ts <= 0) return 0;
        return ts < 100_000_000_000L ? ts * 1000 : ts;
    }

    private static double[] point(Object s) {
        if (s == null) return null;
        long la = Routes.asLong(Routes.call(s, "getLatTimes1000000"), 0);
        long lo = Routes.asLong(Routes.call(s, "getLonTimes1000000"), 0);
        if (la == 0 && lo == 0) return null;
        return new double[] {la / 1e6, lo / 1e6};
    }
}
