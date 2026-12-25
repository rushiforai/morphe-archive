package org.ungoogled.ui;

import android.os.SystemClock;

import org.json.JSONArray;
import org.json.JSONObject;

import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;

/**
 * Driven-road OSM Overpass RoadTile graph builder, recent GPS breadcrumb matcher,
 * directed graph lookahead trap search, and opposite-carriageway / cross-street validator.
 */
final class OsmRoadMatcher {
    private OsmRoadMatcher() {}

    static final int DRIVE_TRACK_CAP = 14;
    static final TrackFix[] driveTrack = new TrackFix[DRIVE_TRACK_CAP];
    static int driveTrackHead = 0;
    static int driveTrackCount = 0;

    static volatile RoadTile cachedRoadTile;
    static volatile boolean roadTileBusy = false;
    static volatile long lastRoadTileAttemptElapsed = 0L;

    private static final ExecutorService ROAD_NET =
            Executors.newSingleThreadExecutor(new RoadThreadFactory());

    static final class TrackFix {
        final double lat, lng;
        final float speedMs, bearingDeg;
        final long elapsedMs;

        TrackFix(double lat, double lng, float speedMs, float bearingDeg, long elapsedMs) {
            this.lat = lat;
            this.lng = lng;
            this.speedMs = speedMs;
            this.bearingDeg = bearingDeg;
            this.elapsedMs = elapsedMs;
        }
    }

    static final class RoadWay {
        final long id;
        final String name, ref;
        final int oneway;
        final boolean isLink;
        final int roadClass;
        final double[] pts;
        final int n;
        final double minLat, maxLat, minLng, maxLng;

        RoadWay(long id, String name, String ref, int oneway, boolean isLink, int roadClass,
                double[] pts, int n, double minLat, double maxLat, double minLng, double maxLng) {
            this.id = id;
            this.name = name;
            this.ref = ref;
            this.oneway = oneway;
            this.isLink = isLink;
            this.roadClass = roadClass;
            this.pts = pts;
            this.n = n;
            this.minLat = minLat;
            this.maxLat = maxLat;
            this.minLng = minLng;
            this.maxLng = maxLng;
        }
    }

    static final class RoadVertex {
        final RoadWay way;
        final int vIdx;

        RoadVertex(RoadWay way, int vIdx) {
            this.way = way;
            this.vIdx = vIdx;
        }
    }

    static final class RoadTile {
        final double centerLat, centerLng, cosLat;
        final long fetchedWallMs;
        final List<RoadWay> ways;
        final Map<Long, List<RoadVertex>> adj;

        RoadTile(double centerLat, double centerLng, double cosLat, long fetchedWallMs,
                 List<RoadWay> ways, Map<Long, List<RoadVertex>> adj) {
            this.centerLat = centerLat;
            this.centerLng = centerLng;
            this.cosLat = cosLat;
            this.fetchedWallMs = fetchedWallMs;
            this.ways = ways;
            this.adj = adj;
        }
    }

    static final class SegProj {
        final int segIdx;
        final double t, crossM;

        SegProj(int segIdx, double t, double crossM) {
            this.segIdx = segIdx;
            this.t = t;
            this.crossM = crossM;
        }
    }

    static final class DriverWayLock {
        final RoadWay way;
        final int segIdx, dir;
        final double projT, crossM, segFwdBrg;

        DriverWayLock(RoadWay way, int segIdx, double projT, double crossM, double segFwdBrg, int dir) {
            this.way = way;
            this.segIdx = segIdx;
            this.projT = projT;
            this.crossM = crossM;
            this.segFwdBrg = segFwdBrg;
            this.dir = dir;
        }
    }

    static final class RoadCursor {
        final RoadWay way;
        final int segIdx, dir;
        final double firstProjT, cumDistM, lastBrg;
        final boolean firstSeg;
        final int branchDepth;

        RoadCursor(RoadWay way, int segIdx, int dir, double firstProjT,
                   double cumDistM, double lastBrg, boolean firstSeg, int branchDepth) {
            this.way = way;
            this.segIdx = segIdx;
            this.dir = dir;
            this.firstProjT = firstProjT;
            this.cumDistM = cumDistM;
            this.lastBrg = lastBrg;
            this.firstSeg = firstSeg;
            this.branchDepth = branchDepth;
        }
    }

    static final class RoadMatchedCandidate {
        final MobileSpeedCameras.MobileCamera cam;
        final double roadDistM;

        RoadMatchedCandidate(MobileSpeedCameras.MobileCamera cam, double roadDistM) {
            this.cam = cam;
            this.roadDistM = roadDistM;
        }
    }

    private static final class RoadMatchedComparator implements Comparator<RoadMatchedCandidate> {
        static final RoadMatchedComparator INSTANCE = new RoadMatchedComparator();
        @Override public int compare(RoadMatchedCandidate a, RoadMatchedCandidate b) {
            return Double.compare(a.roadDistM, b.roadDistM);
        }
    }

    private static final class RoadThreadFactory implements ThreadFactory {
        @Override public Thread newThread(Runnable r) {
            Thread t = new Thread(r, "ua-watcher-roads");
            t.setDaemon(true);
            return t;
        }
    }

    private static final class RoadFetchTask implements Runnable {
        private final double lat, lng;
        RoadFetchTask(double lat, double lng) { this.lat = lat; this.lng = lng; }
        @Override public void run() {
            try {
                RoadTile tile = fetchOverpassRoadTile(lat, lng);
                if (tile != null) {
                    cachedRoadTile = tile;
                    MobileSpeedCameras.invalidateMemoizedLists();
                }
            } catch (Throwable ignored) {
            } finally {
                roadTileBusy = false;
            }
        }
    }

    static synchronized void recordDriveBreadcrumb(double lat, double lng, float speedMs,
                                                  float headingDeg, long nowElapsed) {
        if (!MapsCameraBridge.isValidNonZeroLatLng(lat, lng)) return;
        if (driveTrackCount > 0) {
            int lastIdx = (driveTrackHead - 1 + DRIVE_TRACK_CAP) % DRIVE_TRACK_CAP;
            TrackFix prev = driveTrack[lastIdx];
            if (prev != null) {
                double movedM = MobileSpeedCameras.distMeters(prev.lat, prev.lng, lat, lng);
                long dtMs = nowElapsed - prev.elapsedMs;
                if (movedM < 8.0 && (dtMs < 1_500L || speedMs < 1.8f)) {
                    return;
                }
                if (movedM > 5_000.0) {
                    driveTrackCount = 0;
                    driveTrackHead = 0;
                }
            }
        }
        driveTrack[driveTrackHead] = new TrackFix(lat, lng, speedMs, headingDeg, nowElapsed);
        driveTrackHead = (driveTrackHead + 1) % DRIVE_TRACK_CAP;
        if (driveTrackCount < DRIVE_TRACK_CAP) driveTrackCount++;
    }

    static synchronized List<TrackFix> snapshotRecentDriveTrack(long nowElapsed) {
        if (driveTrackCount == 0) return Collections.emptyList();
        List<TrackFix> out = new ArrayList<>(driveTrackCount);
        int start = (driveTrackHead - driveTrackCount + DRIVE_TRACK_CAP) % DRIVE_TRACK_CAP;
        for (int i = 0; i < driveTrackCount; i++) {
            TrackFix tf = driveTrack[(start + i) % DRIVE_TRACK_CAP];
            if (tf != null && (nowElapsed - tf.elapsedMs) <= 45_000L) {
                out.add(tf);
            }
        }
        return out;
    }

    static double computeSmoothedDrivenHeading(double curLat, double curLng,
                                               float speedMs, float gpsHeadingDeg,
                                               List<TrackFix> track) {
        double trackBrg = Double.NaN;
        if (!track.isEmpty()) {
            for (int i = track.size() - 1; i >= 0; i--) {
                TrackFix tf = track.get(i);
                double d = MobileSpeedCameras.distMeters(tf.lat, tf.lng, curLat, curLng);
                if (d >= 22.0 && d <= 160.0) {
                    trackBrg = MobileSpeedCameras.bearingDeg(tf.lat, tf.lng, curLat, curLng);
                    break;
                }
            }
        }
        if (!Double.isNaN(trackBrg) && !Float.isNaN(gpsHeadingDeg) && speedMs >= 2.8f) {
            double diff = MobileSpeedCameras.signedAngleDiff(gpsHeadingDeg, trackBrg);
            if (Math.abs(diff) <= 35.0) {
                return (trackBrg + diff * 0.55 + 360.0) % 360.0;
            }
            return gpsHeadingDeg;
        }
        if (!Float.isNaN(gpsHeadingDeg) && speedMs >= 2.2f) return gpsHeadingDeg;
        if (!Double.isNaN(trackBrg)) return trackBrg;
        return Float.isNaN(gpsHeadingDeg) ? Double.NaN : (double) gpsHeadingDeg;
    }

    static void maybeFetchRoadTileAsync(double lat, double lng) {
        if (MobileSpeedCameras.BATTERY_SAVER) return;
        long nowWall = System.currentTimeMillis();
        long nowElapsed = SystemClock.elapsedRealtime();

        double targetLat = lat, targetLng = lng;
        if (MobileSpeedCameras.isNavigatingSnapshot()) {
            double[] ahead = MobileSpeedCameras.aheadTargetForRoadTile(lat, lng);
            if (ahead != null) {
                targetLat = ahead[0];
                targetLng = ahead[1];
            }
        }

        RoadTile cur = cachedRoadTile;
        if (cur != null
                && MobileSpeedCameras.distMeters(targetLat, targetLng, cur.centerLat, cur.centerLng) <= 1_450.0
                && (nowWall - cur.fetchedWallMs) < 20 * 60 * 1000L) {
            return;
        }
        if (roadTileBusy) return;
        if (lastRoadTileAttemptElapsed > 0L && (nowElapsed - lastRoadTileAttemptElapsed) < 25_000L) {
            return;
        }
        roadTileBusy = true;
        lastRoadTileAttemptElapsed = nowElapsed;
        ROAD_NET.execute(new RoadFetchTask(targetLat, targetLng));
    }

    static RoadTile fetchOverpassRoadTile(double lat, double lng) {
        String q = String.format(Locale.ROOT,
                "[out:json][timeout:10];way[\"highway\"~\"^(motorway|trunk|primary|secondary|tertiary|unclassified|residential|motorway_link|trunk_link|primary_link|secondary_link)$\"](around:2600,%.5f,%.5f);out body geom;",
                lat, lng);
        long nowWall = System.currentTimeMillis();
        double cosLat = Math.max(0.20, Math.cos(Math.toRadians(lat)));

        for (int s = 0; s < BlitzerApiClient.OVERPASS_SERVERS.length; s++) {
            try {
                String resp = BlitzerApiClient.postForm(
                        BlitzerApiClient.OVERPASS_SERVERS[s],
                        "data=" + URLEncoder.encode(q, "UTF-8"),
                        5_500, 9_500);
                JSONObject root = new JSONObject(resp);
                JSONArray els = root.optJSONArray("elements");
                if (els == null) continue;

                List<RoadWay> ways = new ArrayList<>(els.length());
                Map<Long, List<RoadVertex>> adj = new HashMap<>(els.length() * 3);

                for (int i = 0; i < els.length(); i++) {
                    JSONObject el = els.optJSONObject(i);
                    if (el == null || !"way".equals(el.optString("type"))) continue;
                    JSONArray geom = el.optJSONArray("geometry");
                    if (geom == null || geom.length() < 2) continue;

                    int n = geom.length();
                    double[] pts = new double[n * 2];
                    double minLat = 90.0, maxLat = -90.0, minLng = 180.0, maxLng = -180.0;
                    boolean valid = true;
                    for (int k = 0; k < n; k++) {
                        JSONObject pt = geom.optJSONObject(k);
                        if (pt == null) { valid = false; break; }
                        double pLat = pt.optDouble("lat", Double.NaN);
                        double pLng = pt.optDouble("lon", Double.NaN);
                        if (Double.isNaN(pLat) || Double.isNaN(pLng)) { valid = false; break; }
                        pts[k * 2] = pLat;
                        pts[k * 2 + 1] = pLng;
                        if (pLat < minLat) minLat = pLat;
                        if (pLat > maxLat) maxLat = pLat;
                        if (pLng < minLng) minLng = pLng;
                        if (pLng > maxLng) maxLng = pLng;
                    }
                    if (!valid) continue;

                    JSONObject tags = el.optJSONObject("tags");
                    String highway = tags != null ? BlitzerApiClient.optStr(tags, "highway") : "";
                    String name = tags != null ? BlitzerApiClient.optStr(tags, "name") : "";
                    String ref = tags != null ? BlitzerApiClient.optStr(tags, "ref") : "";
                    String onewayTag = tags != null ? BlitzerApiClient.optStr(tags, "oneway").toLowerCase(Locale.ROOT) : "";
                    String junctionTag = tags != null ? BlitzerApiClient.optStr(tags, "junction").toLowerCase(Locale.ROOT) : "";

                    int oneway = 0;
                    if ("yes".equals(onewayTag) || "1".equals(onewayTag) || "true".equals(onewayTag)) {
                        oneway = 1;
                    } else if ("-1".equals(onewayTag) || "reverse".equals(onewayTag)) {
                        oneway = -1;
                    } else if (!"no".equals(onewayTag)
                            && ("motorway".equals(highway) || "motorway_link".equals(highway)
                                || "roundabout".equals(junctionTag))) {
                        oneway = 1;
                    }

                    boolean isLink = highway.endsWith("_link");
                    int roadClass = classifyHighway(highway);
                    long wayId = el.optLong("id", i + 1L);
                    RoadWay way = new RoadWay(wayId, name, ref, oneway, isLink, roadClass, pts, n,
                            minLat, maxLat, minLng, maxLng);
                    ways.add(way);

                    for (int k = 0; k < n; k++) {
                        long qk = quantGeoKey(pts[k * 2], pts[k * 2 + 1]);
                        List<RoadVertex> list = adj.get(qk);
                        if (list == null) {
                            list = new ArrayList<>(3);
                            adj.put(qk, list);
                        }
                        list.add(new RoadVertex(way, k));
                    }
                }
                return new RoadTile(lat, lng, cosLat, nowWall,
                        Collections.unmodifiableList(ways), adj);
            } catch (Throwable ignored) {}
        }
        return null;
    }

    private static long quantGeoKey(double lat, double lng) {
        long qLat = Math.round(lat * 100_000.0);
        long qLng = Math.round(lng * 100_000.0);
        return (qLat << 32) ^ (qLng & 0xFFFFFFFFL);
    }

    static DriverWayLock lockDriverOntoRoadWay(RoadTile tile, double lat, double lng,
                                               double drivenHeading, List<TrackFix> track) {
        double degLatMargin = 55.0 / 111_000.0;
        double degLngMargin = degLatMargin / tile.cosLat;

        DriverWayLock best = null;
        double bestScore = Double.MAX_VALUE;

        for (int i = 0; i < tile.ways.size(); i++) {
            RoadWay w = tile.ways.get(i);
            if (lat < w.minLat - degLatMargin || lat > w.maxLat + degLatMargin
                    || lng < w.minLng - degLngMargin || lng > w.maxLng + degLngMargin) {
                continue;
            }
            SegProj sp = closestPointOnWay(w, lat, lng, tile.cosLat);
            if (sp == null || sp.crossM > 38.0) continue;

            double aLat = w.pts[sp.segIdx * 2], aLng = w.pts[sp.segIdx * 2 + 1];
            double bLat = w.pts[(sp.segIdx + 1) * 2], bLng = w.pts[(sp.segIdx + 1) * 2 + 1];
            double segFwdBrg = MobileSpeedCameras.bearingDeg(aLat, aLng, bLat, bLng);
            double diffFwd = MobileSpeedCameras.angleDiff(drivenHeading, segFwdBrg);
            double diffRev = MobileSpeedCameras.angleDiff(drivenHeading, (segFwdBrg + 180.0) % 360.0);

            int dir = 0;
            double headingErr = 180.0;
            if (w.oneway >= 0 && diffFwd <= 58.0) {
                dir = 1;
                headingErr = diffFwd;
            }
            if (w.oneway <= 0 && diffRev <= 58.0 && diffRev < headingErr) {
                dir = -1;
                headingErr = diffRev;
            }
            if (dir == 0) continue;

            double trackPenalty = 0.0;
            int samples = Math.min(4, track.size());
            if (samples > 0) {
                double sumTrackCross = 0.0;
                for (int t = track.size() - samples; t < track.size(); t++) {
                    TrackFix tf = track.get(t);
                    SegProj tsp = closestPointOnWay(w, tf.lat, tf.lng, tile.cosLat);
                    sumTrackCross += (tsp != null) ? Math.min(60.0, tsp.crossM) : 60.0;
                }
                trackPenalty = (sumTrackCross / samples) * 0.65;
            }

            double score = sp.crossM + headingErr * 0.45 + trackPenalty;
            if (score < bestScore) {
                bestScore = score;
                best = new DriverWayLock(w, sp.segIdx, sp.t, sp.crossM, segFwdBrg, dir);
            }
        }
        return best;
    }

    static SegProj closestPointOnWay(RoadWay w, double lat, double lng, double cosLat) {
        int bestSeg = -1;
        double bestT = 0.0;
        double bestCross = Double.MAX_VALUE;
        double mPerLat = 111_195.0;
        double mPerLng = 111_195.0 * cosLat;

        for (int s = 0; s < w.n - 1; s++) {
            double aLat = w.pts[s * 2], aLng = w.pts[s * 2 + 1];
            double bLat = w.pts[(s + 1) * 2], bLng = w.pts[(s + 1) * 2 + 1];
            double bx = (bLng - aLng) * mPerLng;
            double by = (bLat - aLat) * mPerLat;
            double px = (lng - aLng) * mPerLng;
            double py = (lat - aLat) * mPerLat;
            double lenSq = bx * bx + by * by;
            double t = lenSq > 0.04 ? Math.max(0.0, Math.min(1.0, (px * bx + py * by) / lenSq)) : 0.0;
            double cross = Math.hypot(px - t * bx, py - t * by);
            if (cross < bestCross) {
                bestCross = cross;
                bestSeg = s;
                bestT = t;
            }
        }
        return bestSeg >= 0 ? new SegProj(bestSeg, bestT, bestCross) : null;
    }

    static RoadMatchedCandidate findClosestTrapAlongRoadGraph(
            RoadTile tile, DriverWayLock lock, double lookaheadM,
            List<MobileSpeedCameras.MobileCamera> candidates) {
        List<RoadMatchedCandidate> matches = new ArrayList<>(4);
        collectTrapsAlongRoadGraph(tile, lock, lookaheadM, candidates, matches);
        return matches.isEmpty() ? null : matches.get(0);
    }

    private static int classifyHighway(String highway) {
        if (highway == null) return 0;
        if ("motorway".equals(highway) || "motorway_link".equals(highway)) return 5;
        if ("trunk".equals(highway) || "trunk_link".equals(highway)) return 4;
        if ("primary".equals(highway) || "primary_link".equals(highway)) return 3;
        if ("secondary".equals(highway) || "secondary_link".equals(highway)) return 2;
        if ("tertiary".equals(highway)) return 1;
        return 0;
    }

    static String formatMatchedRoadReason(RoadWay w) {
        if (w == null) return "ROAD AHEAD";
        String id = !w.ref.isEmpty() ? w.ref : w.name;
        if (id == null) return "ROAD AHEAD";
        id = id.trim();
        if (id.isEmpty()) return "ROAD AHEAD";
        if (id.length() > 16) id = id.substring(0, 16).trim();
        return "ON " + id.toUpperCase(Locale.ROOT);
    }

    static void collectTrapsAlongRoadGraph(
            RoadTile tile, DriverWayLock lock, double lookaheadM,
            List<MobileSpeedCameras.MobileCamera> candidates, List<RoadMatchedCandidate> out) {
        double mPerLat = 111_195.0;
        double mPerLng = 111_195.0 * tile.cosLat;

        List<RoadCursor> queue = new ArrayList<>(64);
        Set<Long> visitedEdges = new HashSet<>(96);
        queue.add(new RoadCursor(lock.way, lock.segIdx, lock.dir, lock.projT, 0.0, lock.segFwdBrg, true, 0));

        Map<String, RoadMatchedCandidate> bestById = new HashMap<>();

        int qIdx = 0;
        int expansions = 0;
        while (qIdx < queue.size() && expansions < 240) {
            RoadCursor cur = queue.get(qIdx++);
            RoadWay w = cur.way;
            int s = cur.segIdx;
            if (s < 0 || s >= w.n - 1) continue;

            long edgeKey = (w.id * 1315423911L) ^ ((long) s << 3) ^ (cur.dir > 0 ? 1L : 2L);
            if (!visitedEdges.add(edgeKey)) continue;
            expansions++;

            double startLat, startLng, endLat, endLng;
            if (cur.dir > 0) {
                double aLat = w.pts[s * 2], aLng = w.pts[s * 2 + 1];
                double bLat = w.pts[(s + 1) * 2], bLng = w.pts[(s + 1) * 2 + 1];
                double t0 = cur.firstSeg ? cur.firstProjT : 0.0;
                startLat = aLat + t0 * (bLat - aLat);
                startLng = aLng + t0 * (bLng - aLng);
                endLat = bLat;
                endLng = bLng;
            } else {
                double aLat = w.pts[s * 2], aLng = w.pts[s * 2 + 1];
                double bLat = w.pts[(s + 1) * 2], bLng = w.pts[(s + 1) * 2 + 1];
                double t0 = cur.firstSeg ? cur.firstProjT : 1.0;
                startLat = aLat + t0 * (bLat - aLat);
                startLng = aLng + t0 * (bLng - aLng);
                endLat = aLat;
                endLng = aLng;
            }

            double segDx = (endLng - startLng) * mPerLng;
            double segDy = (endLat - startLat) * mPerLat;
            double segLenSq = segDx * segDx + segDy * segDy;
            double segLenM = Math.sqrt(segLenSq);
            double edgeBrg = segLenM >= 0.8
                    ? MobileSpeedCameras.bearingDeg(startLat, startLng, endLat, endLng)
                    : cur.lastBrg;

            if (segLenM >= 0.5) {
                for (int i = 0; i < candidates.size(); i++) {
                    MobileSpeedCameras.MobileCamera cam = candidates.get(i);
                    double cx = (cam.lng - startLng) * mPerLng;
                    double cy = (cam.lat - startLat) * mPerLat;
                    double t = Math.max(0.0, Math.min(1.0, (cx * segDx + cy * segDy) / segLenSq));
                    double crossM = Math.hypot(cx - t * segDx, cy - t * segDy);
                    double maxCross = MobileSpeedCameras.isExactStationaryCamera(cam) ? 18.0 : 26.0;
                    if (crossM > maxCross) continue;

                    double roadDistM = cur.cumDistM + t * segLenM;
                    if (roadDistM < -5.0 || roadDistM > lookaheadM) {
                        continue;
                    }
                    RoadMatchedCandidate prev = bestById.get(cam.id);
                    double clampedDist = Math.max(0.0, roadDistM);
                    if (prev != null && clampedDist >= prev.roadDistM) {
                        continue;
                    }
                    if (!isCameraClosestToConflictingWay(tile, w, edgeBrg, crossM, cam)) {
                        bestById.put(cam.id, new RoadMatchedCandidate(cam, clampedDist));
                    }
                }
            }

            double nextCumDist = cur.cumDistM + segLenM;
            if (nextCumDist > lookaheadM) continue;

            long qk = quantGeoKey(endLat, endLng);
            List<RoadVertex> links = tile.adj.get(qk);
            if (links != null) {
                boolean hasStraightCont = false;
                for (int li = 0; li < links.size() && !hasStraightCont; li++) {
                    RoadVertex rv = links.get(li);
                    RoadWay nw = rv.way;
                    boolean sameWay = (nw.id == w.id);
                    boolean nameMatch = sameWay || sharesRoadIdentity(w, nw);
                    if (nw.oneway != -1 && rv.vIdx < nw.n - 1) {
                        boolean sameSegLoop = sameWay && (rv.vIdx == s);
                        if (!sameSegLoop && (cur.dir > 0 || !sameWay)) {
                            double nBrg = MobileSpeedCameras.bearingDeg(
                                    nw.pts[rv.vIdx * 2], nw.pts[rv.vIdx * 2 + 1],
                                    nw.pts[(rv.vIdx + 1) * 2], nw.pts[(rv.vIdx + 1) * 2 + 1]);
                            double turn = MobileSpeedCameras.angleDiff(edgeBrg, nBrg);
                            if (sameWay || (nameMatch && turn <= 50.0)
                                    || (!w.isLink && !nw.isLink && nw.roadClass >= w.roadClass && turn <= 22.0)) {
                                hasStraightCont = true;
                            }
                        }
                    }
                    if (!hasStraightCont && nw.oneway != 1 && rv.vIdx > 0) {
                        int nSeg = rv.vIdx - 1;
                        boolean sameSegLoop = sameWay && (nSeg == s);
                        if (!sameSegLoop && (cur.dir < 0 || !sameWay)) {
                            double nBrg = MobileSpeedCameras.bearingDeg(
                                    nw.pts[rv.vIdx * 2], nw.pts[rv.vIdx * 2 + 1],
                                    nw.pts[nSeg * 2], nw.pts[nSeg * 2 + 1]);
                            double turn = MobileSpeedCameras.angleDiff(edgeBrg, nBrg);
                            if (sameWay || (nameMatch && turn <= 50.0)
                                    || (!w.isLink && !nw.isLink && nw.roadClass >= w.roadClass && turn <= 22.0)) {
                                hasStraightCont = true;
                            }
                        }
                    }
                }

                for (int li = 0; li < links.size(); li++) {
                    RoadVertex rv = links.get(li);
                    RoadWay nw = rv.way;
                    boolean sameWay = (nw.id == w.id);
                    boolean nameMatch = sameWay || sharesRoadIdentity(w, nw);
                    if (!w.isLink && nw.isLink && hasStraightCont) continue;
                    if (!nameMatch && hasStraightCont && nw.roadClass < w.roadClass) continue;
                    if (!nameMatch && cur.branchDepth >= 1) continue;

                    double maxTurn = nameMatch ? 68.0 : (hasStraightCont ? 24.0 : 35.0);
                    int nextBranch = nameMatch ? cur.branchDepth : (cur.branchDepth + (hasStraightCont ? 1 : 0));

                    if (nw.oneway != -1 && rv.vIdx < nw.n - 1) {
                        boolean sameSegLoop = sameWay && (rv.vIdx == s);
                        if (!sameSegLoop && (cur.dir > 0 || !sameWay)) {
                            double nBrg = MobileSpeedCameras.bearingDeg(
                                    nw.pts[rv.vIdx * 2], nw.pts[rv.vIdx * 2 + 1],
                                    nw.pts[(rv.vIdx + 1) * 2], nw.pts[(rv.vIdx + 1) * 2 + 1]);
                            if (MobileSpeedCameras.angleDiff(edgeBrg, nBrg) <= maxTurn) {
                                queue.add(new RoadCursor(nw, rv.vIdx, 1, 0.0, nextCumDist, nBrg, false, nextBranch));
                            }
                        }
                    }
                    if (nw.oneway != 1 && rv.vIdx > 0) {
                        int nSeg = rv.vIdx - 1;
                        boolean sameSegLoop = sameWay && (nSeg == s);
                        if (!sameSegLoop && (cur.dir < 0 || !sameWay)) {
                            double nBrg = MobileSpeedCameras.bearingDeg(
                                    nw.pts[rv.vIdx * 2], nw.pts[rv.vIdx * 2 + 1],
                                    nw.pts[nSeg * 2], nw.pts[nSeg * 2 + 1]);
                            if (MobileSpeedCameras.angleDiff(edgeBrg, nBrg) <= maxTurn) {
                                queue.add(new RoadCursor(nw, nSeg, -1, 1.0, nextCumDist, nBrg, false, nextBranch));
                            }
                        }
                    }
                }
            } else {
                int nextSeg = cur.dir > 0 ? s + 1 : s - 1;
                if (nextSeg >= 0 && nextSeg < w.n - 1) {
                    queue.add(new RoadCursor(w, nextSeg, cur.dir, cur.dir > 0 ? 0.0 : 1.0,
                            nextCumDist, edgeBrg, false, cur.branchDepth));
                }
            }
        }

        if (!bestById.isEmpty()) {
            out.addAll(bestById.values());
            Collections.sort(out, RoadMatchedComparator.INSTANCE);
        }
    }

    static boolean isTrapConflictingWithRouteDirection(double camLat, double camLng,
                                                       double routeLat, double routeLng,
                                                       double expectedBrg, double routeCrossM,
                                                       boolean exactFixed) {
        return isTrapConflictingWithRouteDirection(
                camLat, camLng, routeLat, routeLng, expectedBrg, routeCrossM, exactFixed, null);
    }

    static boolean isTrapConflictingWithRouteDirection(double camLat, double camLng,
                                                       double routeLat, double routeLng,
                                                       double expectedBrg, double routeCrossM,
                                                       boolean exactFixed, String camStreet) {
        RoadTile tile = cachedRoadTile;
        if (tile == null || tile.ways.isEmpty()) return false;
        if (MobileSpeedCameras.distMeters(camLat, camLng, tile.centerLat, tile.centerLng) > 2_400.0) return false;

        double degLatMargin = 45.0 / 111_000.0;
        double degLngMargin = degLatMargin / tile.cosLat;

        RoadWay routeWay = null;
        double bestRouteWayCross = Double.MAX_VALUE;
        if (!Double.isNaN(routeLat) && !Double.isNaN(routeLng)) {
            for (int i = 0; i < tile.ways.size(); i++) {
                RoadWay w = tile.ways.get(i);
                if (routeLat < w.minLat - degLatMargin || routeLat > w.maxLat + degLatMargin
                        || routeLng < w.minLng - degLngMargin || routeLng > w.maxLng + degLngMargin) {
                    continue;
                }
                SegProj sp = closestPointOnWay(w, routeLat, routeLng, tile.cosLat);
                if (sp == null || sp.crossM > 18.0) continue;
                double wBrg = MobileSpeedCameras.bearingDeg(
                        w.pts[sp.segIdx * 2], w.pts[sp.segIdx * 2 + 1],
                        w.pts[(sp.segIdx + 1) * 2], w.pts[(sp.segIdx + 1) * 2 + 1]);
                boolean aligned;
                if (w.oneway != 0) {
                    double oDirBrg = w.oneway > 0 ? wBrg : (wBrg + 180.0) % 360.0;
                    aligned = MobileSpeedCameras.angleDiff(expectedBrg, oDirBrg) <= 45.0;
                } else {
                    double minAng = Math.min(
                            MobileSpeedCameras.angleDiff(expectedBrg, wBrg),
                            MobileSpeedCameras.angleDiff(expectedBrg, (wBrg + 180.0) % 360.0));
                    aligned = minAng <= 42.0;
                }
                if (aligned && sp.crossM < bestRouteWayCross) {
                    bestRouteWayCross = sp.crossM;
                    routeWay = w;
                }
            }
        }

        double camToRouteWayCross = Double.MAX_VALUE;
        if (routeWay != null) {
            SegProj csp = closestPointOnWay(routeWay, camLat, camLng, tile.cosLat);
            if (csp != null) camToRouteWayCross = csp.crossM;
        }

        double bestAlignedCross = Double.MAX_VALUE;
        RoadWay bestAlignedWay = null;
        double bestDiffParallelCross = Double.MAX_VALUE;
        RoadWay bestDiffParallelWay = null;
        double bestOppCross = Double.MAX_VALUE;
        double bestCrossStreetCross = Double.MAX_VALUE;
        RoadWay bestCrossStreetWay = null;

        for (int i = 0; i < tile.ways.size(); i++) {
            RoadWay w = tile.ways.get(i);
            if (camLat < w.minLat - degLatMargin || camLat > w.maxLat + degLatMargin
                    || camLng < w.minLng - degLngMargin || camLng > w.maxLng + degLngMargin) {
                continue;
            }
            SegProj sp = closestPointOnWay(w, camLat, camLng, tile.cosLat);
            if (sp == null || sp.crossM > 36.0) continue;

            double wBrg = MobileSpeedCameras.bearingDeg(
                    w.pts[sp.segIdx * 2], w.pts[sp.segIdx * 2 + 1],
                    w.pts[(sp.segIdx + 1) * 2], w.pts[(sp.segIdx + 1) * 2 + 1]);
            boolean aligned;
            boolean oppOneway = false;
            if (w.oneway != 0) {
                double oDirBrg = w.oneway > 0 ? wBrg : (wBrg + 180.0) % 360.0;
                double diff = MobileSpeedCameras.angleDiff(expectedBrg, oDirBrg);
                aligned = diff <= 48.0;
                oppOneway = diff >= 120.0;
            } else {
                double minAng = Math.min(
                        MobileSpeedCameras.angleDiff(expectedBrg, wBrg),
                        MobileSpeedCameras.angleDiff(expectedBrg, (wBrg + 180.0) % 360.0));
                aligned = minAng <= 44.0;
            }
            if (aligned) {
                if (sp.crossM < bestAlignedCross) {
                    bestAlignedCross = sp.crossM;
                    bestAlignedWay = w;
                }
                if (routeWay != null && w.id != routeWay.id && !sharesRoadIdentity(routeWay, w)) {
                    if (sp.crossM < bestDiffParallelCross) {
                        bestDiffParallelCross = sp.crossM;
                        bestDiffParallelWay = w;
                    }
                }
            } else if (oppOneway) {
                if (sp.crossM < bestOppCross) bestOppCross = sp.crossM;
            } else {
                double minAng = Math.min(
                        MobileSpeedCameras.angleDiff(expectedBrg, wBrg),
                        MobileSpeedCameras.angleDiff(expectedBrg, (wBrg + 180.0) % 360.0));
                if (minAng >= 52.0 && sp.crossM < bestCrossStreetCross) {
                    bestCrossStreetCross = sp.crossM;
                    bestCrossStreetWay = w;
                }
            }
        }

        double refAlignedCross = routeWay != null
                ? Math.min(camToRouteWayCross, routeCrossM)
                : Math.min(bestAlignedCross, routeCrossM);

        String normCamStreet = normalizeRoadToken(camStreet);
        if (!normCamStreet.isEmpty() && routeWay != null && hasRoadIdentity(routeWay)
                && !streetMatchesWay(normCamStreet, routeWay)) {
            if (bestDiffParallelWay != null && bestDiffParallelCross <= 14.0
                    && streetMatchesWay(normCamStreet, bestDiffParallelWay)) {
                return true;
            }
            if (bestCrossStreetWay != null && bestCrossStreetCross <= 14.0
                    && streetMatchesWay(normCamStreet, bestCrossStreetWay)) {
                return true;
            }
        }

        double maxOpp = exactFixed ? 13.0 : 12.0;
        double oppLead = exactFixed ? 4.0 : 5.5;
        if (bestOppCross <= maxOpp && (bestOppCross + oppLead) < Math.max(11.0, refAlignedCross)) {
            return true;
        }
        if (routeWay != null && bestDiffParallelCross <= 11.0
                && (bestDiffParallelCross + 6.5) < Math.min(camToRouteWayCross, routeCrossM)) {
            return true;
        }
        RoadWay refWay = routeWay != null ? routeWay : bestAlignedWay;
        if (bestCrossStreetCross <= 11.0) {
            boolean sameNamedRoad = refWay != null && bestCrossStreetWay != null
                    && sharesRoadIdentity(refWay, bestCrossStreetWay);
            if (!sameNamedRoad && (bestCrossStreetCross + 5.5) < refAlignedCross) {
                return true;
            }
        }
        return false;
    }

    private static boolean isCameraClosestToConflictingWay(RoadTile tile, RoadWay matchedWay,
                                                           double matchedBrg, double matchedCrossM,
                                                           MobileSpeedCameras.MobileCamera cam) {
        double degLatMargin = 45.0 / 111_000.0;
        double degLngMargin = degLatMargin / tile.cosLat;
        double bestOtherCross = Double.MAX_VALUE;
        RoadWay bestOtherWay = null;
        double bestOtherBrg = 0.0;

        for (int i = 0; i < tile.ways.size(); i++) {
            RoadWay other = tile.ways.get(i);
            if (other.id == matchedWay.id) continue;
            if (cam.lat < other.minLat - degLatMargin || cam.lat > other.maxLat + degLatMargin
                    || cam.lng < other.minLng - degLngMargin || cam.lng > other.maxLng + degLngMargin) {
                continue;
            }
            SegProj sp = closestPointOnWay(other, cam.lat, cam.lng, tile.cosLat);
            if (sp != null && sp.crossM < bestOtherCross) {
                bestOtherCross = sp.crossM;
                bestOtherWay = other;
                bestOtherBrg = MobileSpeedCameras.bearingDeg(
                        other.pts[sp.segIdx * 2], other.pts[sp.segIdx * 2 + 1],
                        other.pts[(sp.segIdx + 1) * 2], other.pts[(sp.segIdx + 1) * 2 + 1]);
            }
        }
        if (bestOtherWay == null) return false;
        boolean exactFixed = MobileSpeedCameras.isExactStationaryCamera(cam);
        boolean sameIdentity = sharesRoadIdentity(matchedWay, bestOtherWay);
        if (sameIdentity && bestOtherWay.oneway == 0) return false;

        String normCamStreet = normalizeRoadToken(cam.street);
        if (!normCamStreet.isEmpty() && hasRoadIdentity(matchedWay)
                && !streetMatchesWay(normCamStreet, matchedWay)
                && bestOtherCross <= 14.0 && streetMatchesWay(normCamStreet, bestOtherWay)) {
            return true;
        }

        if (bestOtherWay.oneway != 0) {
            double oDirBrg = bestOtherWay.oneway > 0 ? bestOtherBrg : (bestOtherBrg + 180.0) % 360.0;
            if (MobileSpeedCameras.angleDiff(matchedBrg, oDirBrg) >= 120.0) {
                double maxOpp = exactFixed ? 13.0 : 12.0;
                double oppLead = exactFixed ? 4.0 : 5.5;
                return bestOtherCross <= maxOpp && (bestOtherCross + oppLead) < Math.max(11.0, matchedCrossM);
            }
        }
        if (!sameIdentity && bestOtherCross <= 11.0 && (bestOtherCross + 6.5) < matchedCrossM) {
            return true;
        }
        double minCrossAng = Math.min(
                MobileSpeedCameras.angleDiff(matchedBrg, bestOtherBrg),
                MobileSpeedCameras.angleDiff(matchedBrg, (bestOtherBrg + 180.0) % 360.0));
        return minCrossAng >= 52.0
                && !sameIdentity
                && bestOtherCross <= 11.0
                && (bestOtherCross + 5.5) < matchedCrossM;
    }

    private static boolean hasRoadIdentity(RoadWay w) {
        return w != null && (!w.ref.isEmpty() || !w.name.isEmpty());
    }

    private static String normalizeRoadToken(String s) {
        if (s == null || s.isEmpty()) return "";
        StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char ch = Character.toLowerCase(s.charAt(i));
            if (ch == 'ß') {
                sb.append("ss");
            } else if ((ch >= 'a' && ch <= 'z') || (ch >= '0' && ch <= '9')) {
                sb.append(ch);
            }
        }
        String out = sb.toString();
        if (out.endsWith("strasse")) {
            out = out.substring(0, out.length() - 7) + "str";
        }
        return out;
    }

    private static boolean streetMatchesWay(String normCamStreet, RoadWay w) {
        if (normCamStreet == null || normCamStreet.isEmpty() || w == null) return false;
        String wRef = normalizeRoadToken(w.ref);
        if (!wRef.isEmpty() && (normCamStreet.equals(wRef)
                || (wRef.length() >= 2 && normCamStreet.startsWith(wRef) && normCamStreet.length() <= wRef.length() + 4))) {
            return true;
        }
        String wName = normalizeRoadToken(w.name);
        if (!wName.isEmpty() && (normCamStreet.equals(wName)
                || (wName.length() >= 5 && (normCamStreet.contains(wName) || wName.contains(normCamStreet))))) {
            return true;
        }
        return false;
    }

    private static boolean sharesRoadIdentity(RoadWay a, RoadWay b) {
        if (!a.ref.isEmpty() && a.ref.equalsIgnoreCase(b.ref)) return true;
        return !a.name.isEmpty() && a.name.equalsIgnoreCase(b.name);
    }
}
