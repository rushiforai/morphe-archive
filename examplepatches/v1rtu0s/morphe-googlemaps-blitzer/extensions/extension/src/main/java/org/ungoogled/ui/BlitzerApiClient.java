package org.ungoogled.ui;

import android.content.Context;
import android.os.SystemClock;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TimeZone;

/**
 * Blitzer.de live regional fetcher, 2-stage cluster drill-down client, Overpass OSM camera bridge,
 * Waze live merge, spatial coverage cache, and warm disk cache.
 */
final class BlitzerApiClient {
    private BlitzerApiClient() {}

    static final int MAX_CACHED_CAMERAS = 2400;
    static final int MAX_COVERED_REGIONS = 36;
    static final long CACHE_RETENTION_MS = 4L * 60 * 60 * 1000L; // 4h memory retention across regions
    static final long MIN_WARM_CACHE_MS = 45L * 60 * 1000L;      // 45m warm disk cache across restarts
    static final long MIN_MAP_REGION_TTL_MS = 15L * 60 * 1000L;  // 15m aggressive regional cache on main map
    static final double DEDUPE_METERS = 55.0;

    static final double REGIONAL_HALF_LAT = 0.140;
    static final double REGIONAL_MAX_HALF_LNG = 0.240;
    static final double DRILL_L1_HALF_LAT = 0.038;
    static final double DRILL_L1_MAX_HALF_LNG = 0.062;
    static final double DRILL_L2_HALF_LAT = 0.015;
    static final double DRILL_L2_MAX_HALF_LNG = 0.024;
    static final int MAX_L1_CLUSTER_DRILLS = 12;
    static final int MAX_L2_CLUSTER_DRILLS = 6;

    static String BLITZER_BASE = "https://www.blitzer.de";
    static String[] OVERPASS_SERVERS = {
            "https://lz4.overpass-api.de/api/interpreter",
            "https://z.overpass-api.de/api/interpreter",
            "https://overpass.private.coffee/api/interpreter",
            "https://overpass-api.de/api/interpreter",
    };

    static final long REST_ERR_MS = 45_000L;
    static final long REST_RATE_MS = 180_000L;
    static final String USER_AGENT =
            "Mozilla/5.0 (Linux; Android 16) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/135.0.0.0 Mobile Safari/537.36";
    static final String REFERER = "https://www.blitzer.de/karte/";
    static final String OSM_AGENT = "Ungoogled-Maps-speed-cameras/1.0";
    static final String CACHE_FILE = "mobile_cameras_cache_v3.json";

    static volatile long blitzerRestUntilMs;
    static volatile List<MobileSpeedCameras.MobileCamera> cached = Collections.emptyList();
    static volatile List<MobileSpeedCameras.FetchedRegion> coveredRegions = Collections.emptyList();
    static volatile double fetchedLat = Double.NaN, fetchedLng = Double.NaN;
    static volatile double fetchedHalfLat, fetchedHalfLng;
    static volatile long fetchedAtElapsed;
    static volatile long fetchedAtWall;
    static volatile String lastHost = "blitzer.de";
    static volatile String lastError;
    static volatile long retryAtElapsed;
    static int failures;

    static volatile long lastOsmFetchWallMs;
    static volatile double lastOsmLat = Double.NaN, lastOsmLng = Double.NaN;
    static volatile List<MobileSpeedCameras.MobileCamera> directOsmCached = Collections.emptyList();

    private static volatile List<MobileSpeedCameras.MobileCamera> extMergedBaseRef;
    private static volatile int extMergedWazeSize = -1;
    private static volatile String extMergedWazeHead = "";
    private static volatile int extMergedOsmSize = -1;
    private static volatile long extMergedQLat = Long.MIN_VALUE;
    private static volatile long extMergedQLng = Long.MIN_VALUE;
    private static volatile int extMergedSourceMode = -1;
    private static volatile boolean extMergedSpeedCamsOn = false;
    private static volatile long extMergedAtElapsed = 0L;
    private static volatile List<MobileSpeedCameras.MobileCamera> extMergedCached = Collections.emptyList();

    static final class ClusterPoint {
        final double lat, lng;
        final int count;

        ClusterPoint(double lat, double lng, int count) {
            this.lat = lat;
            this.lng = lng;
            this.count = count;
        }
    }

    static final class AtudoParseResult {
        final List<MobileSpeedCameras.MobileCamera> cameras;
        final List<ClusterPoint> clusters;
        final boolean poisNull;

        AtudoParseResult(List<MobileSpeedCameras.MobileCamera> cameras,
                         List<ClusterPoint> clusters,
                         boolean poisNull) {
            this.cameras = cameras;
            this.clusters = clusters;
            this.poisNull = poisNull;
        }
    }

    private static final class HttpStatusException extends Exception {
        final int code;
        HttpStatusException(int code) { super("HTTP " + code); this.code = code; }
    }

    private static final class ClusterDistanceComparator implements Comparator<ClusterPoint> {
        private final double lat, lng;
        ClusterDistanceComparator(double lat, double lng) { this.lat = lat; this.lng = lng; }
        @Override public int compare(ClusterPoint a, ClusterPoint b) {
            return Double.compare(sq(a.lat, a.lng, lat, lng), sq(b.lat, b.lng, lat, lng));
        }
    }

    private static final class CameraPriorityComparator implements Comparator<MobileSpeedCameras.MobileCamera> {
        static final CameraPriorityComparator INSTANCE = new CameraPriorityComparator();
        @Override public int compare(MobileSpeedCameras.MobileCamera a, MobileSpeedCameras.MobileCamera b) {
            int o = Integer.compare(a.origin, b.origin);
            if (o != 0) return o;
            int c = Integer.compare(b.confirmations, a.confirmations);
            if (c != 0) return c;
            return Long.compare(Math.max(b.createdAtMs, b.confirmedAtMs),
                    Math.max(a.createdAtMs, a.confirmedAtMs));
        }
    }

    static final class DistanceSqComparator implements Comparator<MobileSpeedCameras.MobileCamera> {
        private final double lat, lng;
        DistanceSqComparator(double lat, double lng) { this.lat = lat; this.lng = lng; }
        @Override public int compare(MobileSpeedCameras.MobileCamera a, MobileSpeedCameras.MobileCamera b) {
            return Double.compare(sq(a.lat, a.lng, lat, lng), sq(b.lat, b.lng, lat, lng));
        }
    }

    static long regionalCacheTtlMs() {
        return MobileSpeedCameras.isNavigatingSnapshot()
                ? MobileSpeedCameras.currentIntervalMs()
                : Math.max(MobileSpeedCameras.currentIntervalMs(), MIN_MAP_REGION_TTL_MS);
    }

    static boolean isPointCoveredByFreshRegion(double lat, double lng, long ttlMs) {
        if (Double.isNaN(lat) || Double.isNaN(lng)) return false;
        long now = SystemClock.elapsedRealtime();
        List<MobileSpeedCameras.FetchedRegion> regions = coveredRegions;
        if (regions.isEmpty()) return false;
        for (int i = 0; i < regions.size(); i++) {
            MobileSpeedCameras.FetchedRegion r = regions.get(i);
            long age = now - r.fetchedElapsed;
            if (age < 0L || age >= ttlMs) continue;
            if (Math.abs(lat - r.centerLat) <= r.halfLat * 0.78
                    && Math.abs(lng - r.centerLng) <= r.halfLng * 0.78) {
                return true;
            }
        }
        return false;
    }

    static boolean isViewportCoveredByCache(double centerLat, double centerLng,
                                            double visHalfLat, double visHalfLng) {
        return isViewportCoveredByCache(centerLat, centerLng, visHalfLat, visHalfLng, regionalCacheTtlMs());
    }

    static boolean isViewportCoveredByCache(double centerLat, double centerLng,
                                            double visHalfLat, double visHalfLng,
                                            long ttlMs) {
        if (Double.isNaN(centerLat) || Double.isNaN(centerLng)) return false;
        long now = SystemClock.elapsedRealtime();
        List<MobileSpeedCameras.FetchedRegion> regions = coveredRegions;
        if (regions.isEmpty()) return false;

        for (int i = 0; i < regions.size(); i++) {
            MobileSpeedCameras.FetchedRegion r = regions.get(i);
            long age = now - r.fetchedElapsed;
            if (age < 0L || age >= ttlMs) continue;
            if (Math.abs(centerLat - r.centerLat) <= r.halfLat * 0.78
                    && Math.abs(centerLng - r.centerLng) <= r.halfLng * 0.78) {
                return true;
            }
        }

        double checkLat = Math.max(0.015, Math.min(0.065, visHalfLat * 0.45));
        double checkLng = Math.max(0.020, Math.min(0.095, visHalfLng * 0.45));
        double[] sampleLats = {
                centerLat,
                centerLat - checkLat, centerLat - checkLat,
                centerLat + checkLat, centerLat + checkLat
        };
        double[] sampleLngs = {
                centerLng,
                centerLng - checkLng, centerLng + checkLng,
                centerLng - checkLng, centerLng + checkLng
        };
        for (int s = 0; s < sampleLats.length; s++) {
            double sLat = sampleLats[s], sLng = sampleLngs[s];
            boolean ptCovered = false;
            for (int i = 0; i < regions.size(); i++) {
                MobileSpeedCameras.FetchedRegion r = regions.get(i);
                long age = now - r.fetchedElapsed;
                if (age < 0L || age >= ttlMs) continue;
                if (Math.abs(sLat - r.centerLat) <= r.halfLat * 0.94
                        && Math.abs(sLng - r.centerLng) <= r.halfLng * 0.94) {
                    ptCovered = true;
                    break;
                }
            }
            if (!ptCovered) return false;
        }
        return true;
    }

    static void recordFetchedRegion(double centerLat, double centerLng,
                                    double halfLat, double halfLng,
                                    long elapsed, long wallMs) {
        double effHalfLat = Math.max(REGIONAL_HALF_LAT, halfLat);
        double effHalfLng = Math.max(REGIONAL_MAX_HALF_LNG, halfLng);
        List<MobileSpeedCameras.FetchedRegion> cur = coveredRegions;
        List<MobileSpeedCameras.FetchedRegion> next =
                new ArrayList<>(Math.min(MAX_COVERED_REGIONS, cur.size() + 1));
        next.add(new MobileSpeedCameras.FetchedRegion(
                centerLat, centerLng, effHalfLat, effHalfLng, elapsed, wallMs));
        for (int i = 0; i < cur.size() && next.size() < MAX_COVERED_REGIONS; i++) {
            MobileSpeedCameras.FetchedRegion old = cur.get(i);
            if (wallMs - old.fetchedWallMs > CACHE_RETENTION_MS) continue;
            if (MobileSpeedCameras.distMeters(centerLat, centerLng, old.centerLat, old.centerLng) <= 6_500.0
                    && old.halfLat <= effHalfLat * 1.05
                    && old.halfLng <= effHalfLng * 1.05) {
                continue;
            }
            next.add(old);
        }
        coveredRegions = Collections.unmodifiableList(next);
    }

    static void clearSpatialCoverageCache() {
        fetchedAtElapsed = 0L;
        coveredRegions = Collections.emptyList();
        MobileSpeedCameras.invalidateMemoizedLists();
    }

    static void executeViewportScan(double centerLat, double centerLng,
                                    double visHalfLat, double visHalfLng) {
        double cosLat = Math.max(0.25, Math.cos(Math.toRadians(centerLat)));
        List<double[]> overviewBoxes = new ArrayList<>(4);
        double covHalfLat = Math.max(REGIONAL_HALF_LAT, visHalfLat);
        double covHalfLng = Math.max(REGIONAL_MAX_HALF_LNG,
                Math.min(0.295, Math.max(visHalfLng, covHalfLat / cosLat)));

        if (visHalfLat <= 0.175 && visHalfLng <= 0.295) {
            overviewBoxes.add(new double[]{
                    centerLat - covHalfLat, centerLng - covHalfLng,
                    centerLat + covHalfLat, centerLng + covHalfLng
            });
        } else {
            double tileHalfLat = Math.min(0.155, visHalfLat * 0.52);
            double tileHalfLng = Math.min(0.265, visHalfLng * 0.52);
            double stepLat = tileHalfLat * 0.94;
            double stepLng = tileHalfLng * 0.94;
            covHalfLat = stepLat + tileHalfLat;
            covHalfLng = stepLng + tileHalfLng;
            for (int r = -1; r <= 1; r += 2) {
                for (int c = -1; c <= 1; c += 2) {
                    double tLat = centerLat + r * stepLat;
                    double tLng = centerLng + c * stepLng;
                    overviewBoxes.add(new double[]{
                            tLat - tileHalfLat, tLng - tileHalfLng,
                            tLat + tileHalfLat, tLng + tileHalfLng
                    });
                }
            }
        }

        List<MobileSpeedCameras.MobileCamera> collected = new ArrayList<>();
        List<ClusterPoint> allClusters = new ArrayList<>();
        List<double[]> cleanBoxes = new ArrayList<>();
        boolean anySuccess = false;

        for (int i = 0; i < overviewBoxes.size(); i++) {
            if (i > 0) sleepQuietly(55L);
            double[] bx = overviewBoxes.get(i);
            AtudoParseResult res = requestAndParseBox(bx[0], bx[1], bx[2], bx[3], 14, false, buildMobileTypeQuery());
            if (res != null) {
                anySuccess = true;
                collected.addAll(res.cameras);
                allClusters.addAll(res.clusters);
                if (!res.poisNull && res.clusters.isEmpty() && (!res.cameras.isEmpty() || cached.isEmpty())) {
                    cleanBoxes.add(bx);
                }
            }
        }

        if (!allClusters.isEmpty()) {
            drillDownClusters(allClusters, centerLat, centerLng, cosLat, false,
                    buildMobileTypeQuery(), collected, cleanBoxes, MAX_L1_CLUSTER_DRILLS + 4);
        }

        fetchFixedAndAdditionalSources(centerLat, centerLng, Math.min(0.14, covHalfLat),
                Math.min(0.24, covHalfLng), cosLat, collected);

        if (anySuccess || !collected.isEmpty()) {
            long nowElapsed = SystemClock.elapsedRealtime();
            long nowWall = System.currentTimeMillis();
            List<MobileSpeedCameras.MobileCamera> prevCached = cached;
            Set<String> prevIds = new HashSet<>(prevCached.size() + 8);
            for (int i = 0; i < prevCached.size(); i++) {
                prevIds.add(prevCached.get(i).id);
            }
            List<MobileSpeedCameras.MobileCamera> nextCached = mergeAndDedupe(
                    collected, prevCached, cleanBoxes, centerLat, centerLng);
            cached = nextCached;
            fetchedLat = centerLat;
            fetchedLng = centerLng;
            fetchedHalfLat = covHalfLat;
            fetchedHalfLng = covHalfLng;
            fetchedAtElapsed = nowElapsed;
            fetchedAtWall = nowWall;
            MobileSpeedCameras.lastScannedCenterLat = centerLat;
            MobileSpeedCameras.lastScannedCenterLng = centerLng;
            MobileSpeedCameras.lastScannedHalfLat = covHalfLat;
            MobileSpeedCameras.lastScannedHalfLng = covHalfLng;
            recordFetchedRegion(centerLat, centerLng, covHalfLat, covHalfLng, nowElapsed, nowWall);
            MobileSpeedCameras.invalidateMemoizedLists();
            saveWarmCache(centerLat, centerLng, covHalfLat, covHalfLng, nowWall, nextCached);
            SavedOnMap.refreshNow();
            MobileSpeedCameras.refreshMapIfNeeded(false);
            notifyAddedMapTraps(prevIds, nextCached);
        }
    }

    private static void notifyAddedMapTraps(Set<String> prevIds, List<MobileSpeedCameras.MobileCamera> nextCached) {
        Set<String> addedIds = new HashSet<>();
        for (int i = 0; i < nextCached.size(); i++) {
            MobileSpeedCameras.MobileCamera cam = nextCached.get(i);
            if (!prevIds.contains(cam.id) && MobileSpeedCameras.passesCurrentMapFilter(cam)) {
                addedIds.add(cam.id);
            }
        }
        if (!addedIds.isEmpty()) {
            MobileCameraOverlay.notifyNewlyFoundTraps(addedIds);
        }
    }

    static String buildMobileTypeQuery() {
        StringBuilder sb = new StringBuilder("ts,0,1,");
        if (!MobileSpeedCameras.FILTER_REDLIGHT) sb.append("2,");
        sb.append("3,4,5,6,7");
        if (MobileSpeedCameras.POLICE) sb.append(",vwd");
        return sb.toString();
    }

    private static String buildFixedTypeQuery() {
        if (MobileSpeedCameras.FILTER_REDLIGHT) {
            return "101,102,103,104,105,106,108,109,110,112,113,114,115";
        }
        return "101,102,103,104,105,106,107,108,109,110,111,112,113,114,115";
    }

    private static String requestBlitzerMarkers(double lat1, double lng1, double lat2, double lng2,
                                                int zoom, boolean nav, String types) {
        if (System.currentTimeMillis() < blitzerRestUntilMs) return null;
        String box = String.format(Locale.ROOT, "%.5f,%.5f,%.5f,%.5f", lat1, lng1, lat2, lng2);
        String url = BLITZER_BASE + "/karte/api/markers?type=" + types
                + "&z=" + zoom + "&box=" + box + (nav ? "&follow=1" : "");
        try {
            String body = get(url, 8_500, 10_500);
            lastHost = "blitzer.de";
            lastError = null;
            failures = 0;
            retryAtElapsed = 0L;
            blitzerRestUntilMs = 0L;
            return body;
        } catch (HttpStatusException hse) {
            lastError = "HTTP " + hse.code;
            if (hse.code == 429 || hse.code == 403) {
                blitzerRestUntilMs = System.currentTimeMillis() + REST_RATE_MS;
            } else {
                blitzerRestUntilMs = System.currentTimeMillis() + REST_ERR_MS;
            }
        } catch (SocketTimeoutException ste) {
            lastError = I18n.tr("Timeout", "Zeit\u00FCberschreitung");
        } catch (Throwable t) {
            lastError = t.getClass().getSimpleName();
        }
        return null;
    }

    private static AtudoParseResult requestAndParseBox(double lat1, double lng1, double lat2, double lng2,
                                                       int zoom, boolean nav, String types) {
        boolean includeAllFixed = MobileSpeedCameras.SOURCE_MODE >= MobileSpeedCameras.SOURCE_BLITZER_ALL;
        String body = requestBlitzerMarkers(lat1, lng1, lat2, lng2, zoom, nav, types);
        if (body == null) return null;
        try {
            return parseAtudoResponse(body, includeAllFixed);
        } catch (Throwable t) {
            lastError = t.getClass().getSimpleName();
            return null;
        }
    }

    private static void drillDownClusters(List<ClusterPoint> clusters, double refLat, double refLng,
                                          double cosLat, boolean nav, String types,
                                          List<MobileSpeedCameras.MobileCamera> collected,
                                          List<double[]> cleanBoxes, int maxL1) {
        if (clusters.isEmpty()) return;
        Collections.sort(clusters, new ClusterDistanceComparator(refLat, refLng));

        double l1HalfLat = DRILL_L1_HALF_LAT;
        double l1HalfLng = Math.min(DRILL_L1_MAX_HALF_LNG, l1HalfLat / cosLat);
        List<double[]> queriedL1 = new ArrayList<>();
        List<ClusterPoint> remainingL2 = new ArrayList<>();

        int drills = 0;
        for (int i = 0; i < clusters.size() && drills < maxL1; i++) {
            ClusterPoint cp = clusters.get(i);
            if (isCoveredByAnyBox(cp.lat, cp.lng, queriedL1, 0.30)) continue;

            if (drills > 0) sleepQuietly(45L);
            double[] box = new double[]{
                    cp.lat - l1HalfLat, cp.lng - l1HalfLng,
                    cp.lat + l1HalfLat, cp.lng + l1HalfLng
            };
            queriedL1.add(box);
            drills++;

            AtudoParseResult sub = requestAndParseBox(box[0], box[1], box[2], box[3], 15, nav, types);
            if (sub != null) {
                collected.addAll(sub.cameras);
                if (!sub.clusters.isEmpty()) {
                    remainingL2.addAll(sub.clusters);
                } else if (!sub.poisNull) {
                    cleanBoxes.add(box);
                }
            }
        }

        if (!remainingL2.isEmpty()) {
            Collections.sort(remainingL2, new ClusterDistanceComparator(refLat, refLng));
            double l2HalfLat = DRILL_L2_HALF_LAT;
            double l2HalfLng = Math.min(DRILL_L2_MAX_HALF_LNG, l2HalfLat / cosLat);
            List<double[]> queriedL2 = new ArrayList<>();
            int l2Drills = 0;
            for (int i = 0; i < remainingL2.size() && l2Drills < MAX_L2_CLUSTER_DRILLS; i++) {
                ClusterPoint cp = remainingL2.get(i);
                if (isCoveredByAnyBox(cp.lat, cp.lng, queriedL2, 0.25)) continue;

                sleepQuietly(40L);
                double[] box = new double[]{
                        cp.lat - l2HalfLat, cp.lng - l2HalfLng,
                        cp.lat + l2HalfLat, cp.lng + l2HalfLng
                };
                queriedL2.add(box);
                l2Drills++;

                AtudoParseResult sub2 = requestAndParseBox(box[0], box[1], box[2], box[3], 17, nav, types);
                if (sub2 != null) {
                    collected.addAll(sub2.cameras);
                    if (sub2.clusters.isEmpty() && !sub2.poisNull) {
                        cleanBoxes.add(box);
                    }
                }
            }
        }
    }

    private static boolean isCoveredByAnyBox(double lat, double lng, List<double[]> boxes, double marginFrac) {
        for (int i = 0; i < boxes.size(); i++) {
            double[] b = boxes.get(i);
            double padLat = (b[2] - b[0]) * 0.5 * marginFrac;
            double padLng = (b[3] - b[1]) * 0.5 * marginFrac;
            if (lat >= b[0] + padLat && lat <= b[2] - padLat
                    && lng >= b[1] + padLng && lng <= b[3] - padLng) {
                return true;
            }
        }
        return false;
    }

    static void fetchBlitzer(double lat, double lng, float heading, boolean nav) {
        double cosLat = Math.max(0.25, Math.cos(Math.toRadians(lat)));
        double regHalfLat = REGIONAL_HALF_LAT;
        double regHalfLng = Math.min(REGIONAL_MAX_HALF_LNG, regHalfLat / cosLat);

        double centerLat = lat;
        double centerLng = lng;
        if (nav && !Float.isNaN(heading)) {
            double rad = Math.toRadians(heading);
            centerLat += Math.cos(rad) * regHalfLat * 0.35;
            centerLng += Math.sin(rad) * regHalfLng * 0.35;
        }

        String mobileTypes = buildMobileTypeQuery();
        List<MobileSpeedCameras.MobileCamera> collected = new ArrayList<>();
        List<double[]> cleanBoxes = new ArrayList<>();
        boolean anyOk = false;

        double[] regBox = new double[]{
                centerLat - regHalfLat, centerLng - regHalfLng,
                centerLat + regHalfLat, centerLng + regHalfLng
        };
        AtudoParseResult regRes = requestAndParseBox(
                regBox[0], regBox[1], regBox[2], regBox[3], 14, nav, mobileTypes);

        if (regRes != null && !regRes.poisNull) {
            anyOk = true;
            collected.addAll(regRes.cameras);
            if (regRes.clusters.isEmpty()) {
                if (!regRes.cameras.isEmpty() || cached.isEmpty()) {
                    cleanBoxes.add(regBox);
                }
            } else {
                drillDownClusters(regRes.clusters, lat, lng, cosLat, nav,
                        mobileTypes, collected, cleanBoxes, MAX_L1_CLUSTER_DRILLS);
            }
        } else {
            double tightLat = DRILL_L1_HALF_LAT;
            double tightLng = Math.min(DRILL_L1_MAX_HALF_LNG, tightLat / cosLat);
            double[] localBox = new double[]{lat - tightLat, lng - tightLng, lat + tightLat, lng + tightLng};
            AtudoParseResult localRes = requestAndParseBox(
                    localBox[0], localBox[1], localBox[2], localBox[3], 15, nav, mobileTypes);
            if (localRes != null) {
                anyOk = true;
                collected.addAll(localRes.cameras);
                if (localRes.clusters.isEmpty() && !localRes.poisNull) {
                    if (!localRes.cameras.isEmpty() || cached.isEmpty()) {
                        cleanBoxes.add(localBox);
                    }
                } else if (!localRes.clusters.isEmpty()) {
                    drillDownClusters(localRes.clusters, lat, lng, cosLat, nav,
                            mobileTypes, collected, cleanBoxes, 6);
                }
            }
        }

        fetchFixedAndAdditionalSources(centerLat, centerLng, regHalfLat, regHalfLng, cosLat, collected);

        if (anyOk || !collected.isEmpty()) {
            long nowElapsed = SystemClock.elapsedRealtime();
            long nowWall = System.currentTimeMillis();
            List<MobileSpeedCameras.MobileCamera> prevCached = cached;
            Set<String> prevIds = new HashSet<>(prevCached.size() + 8);
            for (int i = 0; i < prevCached.size(); i++) {
                prevIds.add(prevCached.get(i).id);
            }
            List<MobileSpeedCameras.MobileCamera> nextCached = mergeAndDedupe(collected, prevCached, cleanBoxes, centerLat, centerLng);
            cached = nextCached;
            fetchedLat = centerLat;
            fetchedLng = centerLng;
            fetchedHalfLat = regHalfLat;
            fetchedHalfLng = regHalfLng;
            fetchedAtElapsed = nowElapsed;
            fetchedAtWall = nowWall;
            recordFetchedRegion(centerLat, centerLng, regHalfLat, regHalfLng, nowElapsed, nowWall);
            MobileSpeedCameras.invalidateMemoizedLists();
            MobileSpeedCameras.updateLastDrawnFromLastLocation();
            saveWarmCache(centerLat, centerLng, regHalfLat, regHalfLng, nowWall, nextCached);
            MobileSpeedCameras.refreshMapIfNeeded(nav);
            if (!nav) {
                notifyAddedMapTraps(prevIds, nextCached);
            }
            return;
        }

        failures = Math.min(failures + 1, 5);
        long backoff = Math.min(5 * 60 * 1000L, 20_000L << (failures - 1));
        retryAtElapsed = SystemClock.elapsedRealtime() + backoff;
    }

    private static void fetchFixedAndAdditionalSources(double centerLat, double centerLng,
                                                       double halfLat, double halfLng,
                                                       double cosLat,
                                                       List<MobileSpeedCameras.MobileCamera> out) {
        double fixHalfLat = Math.min(0.11, halfLat);
        double fixHalfLng = Math.min(0.18, fixHalfLat / cosLat);
        String fixedTypes = buildFixedTypeQuery();
        AtudoParseResult fixRes = requestAndParseBox(
                centerLat - fixHalfLat, centerLng - fixHalfLng,
                centerLat + fixHalfLat, centerLng + fixHalfLng,
                14, false, fixedTypes);
        if (fixRes != null) {
            out.addAll(fixRes.cameras);
            if (!fixRes.clusters.isEmpty()) {
                List<double[]> dummy = new ArrayList<>();
                drillDownClusters(fixRes.clusters, centerLat, centerLng, cosLat, false,
                        fixedTypes, out, dummy,
                        MobileSpeedCameras.SOURCE_MODE >= MobileSpeedCameras.SOURCE_BLITZER_ALL ? 4 : 3);
            }
        }

        if (MobileSpeedCameras.SOURCE_MODE == MobileSpeedCameras.SOURCE_MULTI_FUSION) {
            List<MobileSpeedCameras.MobileCamera> osm = collectOsmCameras(centerLat, centerLng, cosLat);
            if (!osm.isEmpty()) {
                out.addAll(osm);
                if (!lastHost.contains("OSM")) lastHost = "blitzer.de + OSM";
            }
        }
    }

    private static List<MobileSpeedCameras.MobileCamera> collectOsmCameras(double lat, double lng, double cosLat) {
        long nowWall = System.currentTimeMillis();
        try {
            List<SpeedCameras.Camera> existing = SpeedCameras.cachedCamerasNear(lat, lng);
            if (existing != null && !existing.isEmpty()) {
                List<MobileSpeedCameras.MobileCamera> mapped = new ArrayList<>(existing.size());
                for (int i = 0; i < existing.size(); i++) {
                    SpeedCameras.Camera sc = existing.get(i);
                    int kind = (sc.kind == SpeedCameras.RED_LIGHT)
                            ? MobileSpeedCameras.KIND_MOBILE_REDLIGHT
                            : MobileSpeedCameras.KIND_FIXED_SPEED;
                    int kmh = parseOsmSpeedKmh(sc.limit);
                    String vmax = kmh > 0 ? kmh + " km/h" : (sc.limit != null ? sc.limit : "");
                    mapped.add(new MobileSpeedCameras.MobileCamera(
                            "osm:" + sc.id, sc.lat, sc.lng, kind, vmax, kmh,
                            "OpenStreetMap", 3, nowWall, nowWall, "OSM verified",
                            MobileSpeedCameras.ORIGIN_OSM, nowWall));
                }
                return mapped;
            }
        } catch (Throwable ignored) {}

        if (!directOsmCached.isEmpty() && (nowWall - lastOsmFetchWallMs) < 15 * 60 * 1000L
                && !Double.isNaN(lastOsmLat)
                && MobileSpeedCameras.distMeters(lat, lng, lastOsmLat, lastOsmLng) < 12_000.0) {
            return directOsmCached;
        }

        double hLat = 0.12;
        double hLng = Math.min(0.20, hLat / cosLat);
        String q = String.format(Locale.ROOT,
                "[out:json][timeout:12];node[\"highway\"=\"speed_camera\"](%.4f,%.4f,%.4f,%.4f);out body 180;",
                lat - hLat, lng - hLng, lat + hLat, lng + hLng);

        for (int s = 0; s < OVERPASS_SERVERS.length; s++) {
            try {
                String resp = postForm(OVERPASS_SERVERS[s], "data=" + URLEncoder.encode(q, "UTF-8"), 6_500, 10_000);
                JSONObject root = new JSONObject(resp);
                JSONArray els = root.optJSONArray("elements");
                if (els == null) continue;
                List<MobileSpeedCameras.MobileCamera> parsed = new ArrayList<>(els.length());
                for (int i = 0; i < els.length(); i++) {
                    JSONObject el = els.optJSONObject(i);
                    if (el == null) continue;
                    double eLat = el.optDouble("lat", Double.NaN);
                    double eLng = el.optDouble("lon", Double.NaN);
                    if (Double.isNaN(eLat) || Double.isNaN(eLng)) continue;
                    long id = el.optLong("id", i);
                    JSONObject tags = el.optJSONObject("tags");
                    String maxspeed = tags != null ? optStr(tags, "maxspeed") : "";
                    String enf = tags != null ? optStr(tags, "enforcement").toLowerCase(Locale.ROOT) : "";
                    String street = tags != null ? optStr(tags, "name") : "";
                    if (street.isEmpty() && tags != null) street = optStr(tags, "ref");
                    boolean isRed = enf.contains("traffic_signals") || enf.contains("red_light");
                    int kind = isRed ? MobileSpeedCameras.KIND_MOBILE_REDLIGHT : MobileSpeedCameras.KIND_FIXED_SPEED;
                    int kmh = parseOsmSpeedKmh(maxspeed);
                    String vmax = kmh > 0 ? kmh + " km/h" : formatVmax(maxspeed);
                    parsed.add(new MobileSpeedCameras.MobileCamera(
                            "osm:" + id, eLat, eLng, kind, vmax, kmh,
                            street.isEmpty() ? "OpenStreetMap" : street,
                            3, nowWall, nowWall, "OSM",
                            MobileSpeedCameras.ORIGIN_OSM, nowWall));
                }
                directOsmCached = Collections.unmodifiableList(parsed);
                lastOsmFetchWallMs = nowWall;
                lastOsmLat = lat;
                lastOsmLng = lng;
                return directOsmCached;
            } catch (Throwable ignored) {}
        }
        return directOsmCached;
    }

    static List<MobileSpeedCameras.MobileCamera> withLiveExternalSources(
            List<MobileSpeedCameras.MobileCamera> base, double refLat, double refLng) {
        List<WazeAlerts.Alert> wazeList = WazeAlerts.activeAlertsSnapshot();
        boolean wantSpeedCamsBridge = (MobileSpeedCameras.SOURCE_MODE == MobileSpeedCameras.SOURCE_MULTI_FUSION)
                && Shapes.speedCamerasPatched() && SpeedCameras.ON;
        int wazeSize = wazeList != null ? wazeList.size() : 0;
        if (wazeSize == 0 && !wantSpeedCamsBridge) {
            return base;
        }

        String wazeHead = wazeSize > 0 ? String.valueOf(wazeList.get(0).id) : "";
        long qLat = Double.isNaN(refLat) ? Long.MIN_VALUE : Math.round(refLat * 10.0);
        long qLng = Double.isNaN(refLng) ? Long.MIN_VALUE : Math.round(refLng * 10.0);
        List<SpeedCameras.Camera> scList = (wantSpeedCamsBridge && !Double.isNaN(refLat))
                ? SpeedCameras.cachedCamerasNear(refLat, refLng)
                : null;
        int scSize = scList != null ? scList.size() : 0;
        long nowEl = SystemClock.elapsedRealtime();

        if (base == extMergedBaseRef
                && wazeSize == extMergedWazeSize
                && scSize == extMergedOsmSize
                && qLat == extMergedQLat
                && qLng == extMergedQLng
                && MobileSpeedCameras.SOURCE_MODE == extMergedSourceMode
                && wantSpeedCamsBridge == extMergedSpeedCamsOn
                && wazeHead.equals(extMergedWazeHead)
                && (nowEl - extMergedAtElapsed) < 2_500L) {
            return extMergedCached;
        }

        long now = System.currentTimeMillis();
        List<MobileSpeedCameras.MobileCamera> extra = new ArrayList<>(wazeSize + scSize);
        if (wazeSize > 0) {
            for (int i = 0; i < wazeSize; i++) {
                WazeAlerts.Alert wa = wazeList.get(i);
                int mappedKind;
                if (wa.kind == WazeAlerts.CAMERA) mappedKind = MobileSpeedCameras.KIND_MOBILE_SPEED;
                else if (wa.kind == WazeAlerts.POLICE) mappedKind = MobileSpeedCameras.KIND_POLICE;
                else continue;
                String street = wa.title != null && !wa.title.isEmpty() ? wa.title : "Waze live report";
                extra.add(new MobileSpeedCameras.MobileCamera(
                        "waze:" + wa.id, wa.lat, wa.lng, mappedKind, "", 0,
                        street, 2, now, now, "Waze", MobileSpeedCameras.ORIGIN_WAZE, now));
            }
        }
        if (scList != null && scSize > 0) {
            for (int i = 0; i < scSize; i++) {
                SpeedCameras.Camera sc = scList.get(i);
                int kind = (sc.kind == SpeedCameras.RED_LIGHT)
                        ? MobileSpeedCameras.KIND_MOBILE_REDLIGHT
                        : MobileSpeedCameras.KIND_FIXED_SPEED;
                int kmh = parseOsmSpeedKmh(sc.limit);
                String vmax = kmh > 0 ? kmh + " km/h" : (sc.limit != null ? sc.limit : "");
                extra.add(new MobileSpeedCameras.MobileCamera(
                        "osm:" + sc.id, sc.lat, sc.lng, kind, vmax, kmh,
                        "OpenStreetMap", 3, now, now, "OSM", MobileSpeedCameras.ORIGIN_OSM, now));
            }
        }
        List<MobileSpeedCameras.MobileCamera> result;
        if (extra.isEmpty()) {
            result = base;
        } else {
            List<MobileSpeedCameras.MobileCamera> merged = new ArrayList<>(base.size() + extra.size());
            Map<Long, List<MobileSpeedCameras.MobileCamera>> grid = new HashMap<>(Math.max(16, (base.size() + extra.size()) * 2));
            for (int i = 0; i < base.size(); i++) {
                MobileSpeedCameras.MobileCamera cam = base.get(i);
                merged.add(cam);
                addToSpatialGrid(grid, cam);
            }
            for (int i = 0; i < extra.size(); i++) {
                MobileSpeedCameras.MobileCamera cand = extra.get(i);
                if (!hasNearbyInGrid(grid, cand, DEDUPE_ANY)) {
                    merged.add(cand);
                    addToSpatialGrid(grid, cand);
                }
            }
            result = Collections.unmodifiableList(merged);
        }

        extMergedBaseRef = base;
        extMergedWazeSize = wazeSize;
        extMergedWazeHead = wazeHead;
        extMergedOsmSize = scSize;
        extMergedQLat = qLat;
        extMergedQLng = qLng;
        extMergedSourceMode = MobileSpeedCameras.SOURCE_MODE;
        extMergedSpeedCamsOn = wantSpeedCamsBridge;
        extMergedAtElapsed = nowEl;
        extMergedCached = result;
        return result;
    }

    static List<MobileSpeedCameras.MobileCamera> mergeAndDedupe(
            List<MobileSpeedCameras.MobileCamera> fresh,
            List<MobileSpeedCameras.MobileCamera> older,
            List<double[]> cleanBoxes, double refLat, double refLng) {
        Set<String> freshIds = new HashSet<>(fresh.size() * 2 + 1);
        int freshBlitzerInClean = 0;
        for (int i = 0; i < fresh.size(); i++) {
            MobileSpeedCameras.MobileCamera f = fresh.get(i);
            freshIds.add(f.id);
            if (f.origin == MobileSpeedCameras.ORIGIN_BLITZER && isInsideAnyCleanBox(f.lat, f.lng, cleanBoxes)) {
                freshBlitzerInClean++;
            }
        }
        int olderBlitzerInClean = 0;
        for (int i = 0; i < older.size(); i++) {
            MobileSpeedCameras.MobileCamera o = older.get(i);
            if (o.origin == MobileSpeedCameras.ORIGIN_BLITZER && isInsideAnyCleanBox(o.lat, o.lng, cleanBoxes)) {
                olderBlitzerInClean++;
            }
        }
        boolean allowCleanEviction = (lastError == null)
                && (freshBlitzerInClean > 0 || olderBlitzerInClean == 0);

        List<MobileSpeedCameras.MobileCamera> combined = new ArrayList<>(fresh.size() + older.size());
        combined.addAll(fresh);
        long now = System.currentTimeMillis();

        for (int i = 0; i < older.size(); i++) {
            MobileSpeedCameras.MobileCamera old = older.get(i);
            if (freshIds.contains(old.id)) continue;
            if (now - old.fetchedWallMs > CACHE_RETENTION_MS) continue;
            if (allowCleanEviction && old.origin == MobileSpeedCameras.ORIGIN_BLITZER
                    && isInsideAnyCleanBox(old.lat, old.lng, cleanBoxes)) {
                continue;
            }
            if (MobileSpeedCameras.distMeters(refLat, refLng, old.lat, old.lng) <= 250_000.0) {
                combined.add(old);
            }
        }

        Collections.sort(combined, CameraPriorityComparator.INSTANCE);
        List<MobileSpeedCameras.MobileCamera> deduped = dedupeWithGrid(combined, DEDUPE_CROSS_ORIGIN);
        if (deduped.size() > MAX_CACHED_CAMERAS) {
            Collections.sort(deduped, new DistanceSqComparator(refLat, refLng));
            deduped = new ArrayList<>(deduped.subList(0, MAX_CACHED_CAMERAS));
        }
        return Collections.unmodifiableList(deduped);
    }

    private static final int DEDUPE_ANY = 0;
    private static final int DEDUPE_EXACT_KIND = 1;
    private static final int DEDUPE_CROSS_ORIGIN = 2;
    // Grid step exceeds DEDUPE_METERS (~55m) even at high latitudes (+/-78 deg), so a 3x3 neighbor probe is complete.
    private static final double GRID_STEP_LAT = 0.0012;
    private static final double GRID_STEP_LNG = 0.0050;
    private static final double PRECHECK_LAT_DEG = (DEDUPE_METERS + 10.0) / 111_000.0;

    private static long spatialGridKey(int gx, int gy) {
        return (((long) gx) << 32) | (gy & 0xFFFFFFFFL);
    }

    private static int spatialGridX(double lat) {
        return (int) Math.floor(lat / GRID_STEP_LAT);
    }

    private static int spatialGridY(double lng) {
        return (int) Math.floor(lng / GRID_STEP_LNG);
    }

    private static void addToSpatialGrid(
            Map<Long, List<MobileSpeedCameras.MobileCamera>> grid,
            MobileSpeedCameras.MobileCamera cam) {
        Long key = spatialGridKey(spatialGridX(cam.lat), spatialGridY(cam.lng));
        List<MobileSpeedCameras.MobileCamera> bucket = grid.get(key);
        if (bucket == null) {
            bucket = new ArrayList<>(4);
            grid.put(key, bucket);
        }
        bucket.add(cam);
    }

    private static boolean hasNearbyInGrid(
            Map<Long, List<MobileSpeedCameras.MobileCamera>> grid,
            MobileSpeedCameras.MobileCamera cand,
            int categoryMode) {
        int gx = spatialGridX(cand.lat);
        int gy = spatialGridY(cand.lng);
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                List<MobileSpeedCameras.MobileCamera> bucket = grid.get(spatialGridKey(gx + dx, gy + dy));
                if (bucket == null) continue;
                for (int i = 0; i < bucket.size(); i++) {
                    MobileSpeedCameras.MobileCamera kept = bucket.get(i);
                    if (categoryMode == DEDUPE_EXACT_KIND) {
                        if (kept.kind != cand.kind) continue;
                    } else if (categoryMode == DEDUPE_CROSS_ORIGIN) {
                        boolean sameCategory = (kept.kind == cand.kind)
                                || (kept.origin != cand.origin
                                    && kept.kind != MobileSpeedCameras.KIND_POLICE
                                    && cand.kind != MobileSpeedCameras.KIND_POLICE);
                        if (!sameCategory) continue;
                    }
                    if (Math.abs(kept.lat - cand.lat) > PRECHECK_LAT_DEG) continue;
                    if (MobileSpeedCameras.distMeters(kept.lat, kept.lng, cand.lat, cand.lng) <= DEDUPE_METERS) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    static List<MobileSpeedCameras.MobileCamera> dedupeWithGrid(
            List<MobileSpeedCameras.MobileCamera> sortedCandidates,
            int categoryMode) {
        int n = sortedCandidates.size();
        if (n <= 1) return new ArrayList<>(sortedCandidates);
        List<MobileSpeedCameras.MobileCamera> deduped = new ArrayList<>(n);
        Map<Long, List<MobileSpeedCameras.MobileCamera>> grid = new HashMap<>(Math.max(16, n * 2));
        for (int i = 0; i < n; i++) {
            MobileSpeedCameras.MobileCamera cand = sortedCandidates.get(i);
            if (!hasNearbyInGrid(grid, cand, categoryMode)) {
                deduped.add(cand);
                addToSpatialGrid(grid, cand);
            }
        }
        return deduped;
    }

    private static boolean isInsideAnyCleanBox(double lat, double lng, List<double[]> cleanBoxes) {
        if (cleanBoxes == null || cleanBoxes.isEmpty()) return false;
        for (int i = 0; i < cleanBoxes.size(); i++) {
            double[] b = cleanBoxes.get(i);
            double insetLat = (b[2] - b[0]) * 0.04;
            double insetLng = (b[3] - b[1]) * 0.04;
            if (lat >= b[0] + insetLat && lat <= b[2] - insetLat
                    && lng >= b[1] + insetLng && lng <= b[3] - insetLng) {
                return true;
            }
        }
        return false;
    }

    static AtudoParseResult parseAtudoResponse(String json, boolean includeFixed) throws Exception {
        JSONObject root = new JSONObject(json);
        if (root.isNull("pois")) {
            return new AtudoParseResult(
                    Collections.<MobileSpeedCameras.MobileCamera>emptyList(),
                    Collections.<ClusterPoint>emptyList(),
                    true);
        }
        JSONArray pois = root.optJSONArray("pois");
        if (pois == null) {
            return new AtudoParseResult(
                    Collections.<MobileSpeedCameras.MobileCamera>emptyList(),
                    Collections.<ClusterPoint>emptyList(),
                    true);
        }

        long now = System.currentTimeMillis();
        TimeZone berlin = TimeZone.getTimeZone("Europe/Berlin");
        SimpleDateFormat fmtDateTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ROOT);
        fmtDateTime.setTimeZone(berlin);
        SimpleDateFormat fmtDateOnly = new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT);
        fmtDateOnly.setTimeZone(berlin);

        List<MobileSpeedCameras.MobileCamera> rawList = new ArrayList<>(pois.length());
        List<ClusterPoint> clusters = new ArrayList<>();

        for (int i = 0; i < pois.length(); i++) {
            JSONObject p = pois.optJSONObject(i);
            if (p == null) continue;

            double lat = p.optDouble("lat", Double.NaN);
            double lng = p.optDouble("lng", Double.NaN);
            if (Double.isNaN(lat) || Double.isNaN(lng) || (lat == 0.0 && lng == 0.0)) continue;

            String typeStr = optStr(p, "type").trim().toLowerCase(Locale.ROOT);
            int typeNum = parseInt(typeStr, -1);
            if (typeNum == 1000 || "1000".equals(typeStr)) {
                int count = Math.max(1, parseInt(optStr(p, "counter"), 2));
                clusters.add(new ClusterPoint(lat, lng, count));
                continue;
            }

            JSONObject infoObj = optJsonObj(p.opt("info"));
            boolean partlyFixed = infoObj != null
                    && ("1".equals(optStr(infoObj, "partly_fixed")) || infoObj.optInt("partly_fixed", 0) == 1);
            String rawVmax = optStr(p, "vmax");
            boolean redLightHint = "rot".equalsIgnoreCase(rawVmax)
                    || typeNum == 2
                    || typeNum == 107
                    || typeNum == 111;

            int kind;
            if ("vwd".equals(typeStr) || "vwda".equals(typeStr)) {
                kind = MobileSpeedCameras.KIND_POLICE;
            } else if ("ts".equals(typeStr) || typeNum == 7 || (partlyFixed && !redLightHint)) {
                kind = MobileSpeedCameras.KIND_TRAILER;
            } else if (redLightHint) {
                if (typeNum >= 100 && !partlyFixed && !includeFixed) continue;
                kind = MobileSpeedCameras.KIND_MOBILE_REDLIGHT;
            } else if (typeNum == 6) {
                kind = MobileSpeedCameras.KIND_MOBILE_DISTANCE;
            } else if (typeNum >= 0 && typeNum < 20) {
                kind = MobileSpeedCameras.KIND_MOBILE_SPEED;
            } else if (typeNum >= 101 && typeNum <= 115) {
                if (!includeFixed) continue;
                kind = (typeNum == 101 || typeNum == 102 || typeNum == 103)
                        ? MobileSpeedCameras.KIND_MOBILE_DISTANCE
                        : MobileSpeedCameras.KIND_FIXED_SPEED;
            } else {
                continue;
            }

            String id = optStr(p, "id");
            if (id.isEmpty()) id = optStr(p, "key");
            if (id.isEmpty()) id = String.format(Locale.ROOT, "%.5f,%.5f", lat, lng);
            id = "blz:" + id;

            boolean suppressVmax = (kind == MobileSpeedCameras.KIND_MOBILE_REDLIGHT
                    || kind == MobileSpeedCameras.KIND_MOBILE_DISTANCE
                    || kind == MobileSpeedCameras.KIND_POLICE);
            int speedLimitKmh = suppressVmax ? 0 : parseNumericSpeed(rawVmax);
            String vmax = suppressVmax ? "" : formatVmax(rawVmax);

            JSONObject addr = p.optJSONObject("address");
            String street = addr != null ? optStr(addr, "street") : "";
            if (street.isEmpty()) street = optStr(p, "street");
            if (street.isEmpty() && addr != null) street = optStr(addr, "city");

            int confirms = Math.max(0, parseInt(optStr(p, "counter"), 0));
            long created = parseDate(fmtDateTime, fmtDateOnly, optStr(p, "create_date"), now);
            long confirmed = parseDate(fmtDateTime, fmtDateOnly, optStr(p, "confirm_date"), created);

            String infoNote = buildInfoNote(p, infoObj, kind, typeNum);
            rawList.add(new MobileSpeedCameras.MobileCamera(
                    id, lat, lng, kind, vmax, speedLimitKmh,
                    street, confirms, created, confirmed, infoNote,
                    MobileSpeedCameras.ORIGIN_BLITZER, now));
        }

        Collections.sort(rawList, CameraPriorityComparator.INSTANCE);
        List<MobileSpeedCameras.MobileCamera> deduped = dedupeWithGrid(rawList, DEDUPE_EXACT_KIND);
        return new AtudoParseResult(Collections.unmodifiableList(deduped), clusters, false);
    }

    static String optStr(JSONObject o, String key) {
        if (o == null || o.isNull(key)) return "";
        Object v = o.opt(key);
        return v == null || v == JSONObject.NULL ? "" : String.valueOf(v).trim();
    }

    private static JSONObject optJsonObj(Object raw) {
        if (raw == null || raw == JSONObject.NULL) return null;
        if (raw instanceof JSONObject) return (JSONObject) raw;
        String s = String.valueOf(raw).trim();
        if (s.startsWith("{")) {
            try { return new JSONObject(s); } catch (Throwable ignored) {}
        }
        return null;
    }

    private static String buildInfoNote(JSONObject p, JSONObject infoObj, int kind, int typeNum) {
        if (kind == MobileSpeedCameras.KIND_POLICE) {
            String reason = optStr(p, "reason");
            if (reason.isEmpty() && infoObj != null) reason = optStr(infoObj, "reason");
            if (reason.isEmpty() && infoObj != null) reason = optStr(infoObj, "desc");
            if (!reason.isEmpty()) {
                String clean = reason.replaceAll("<[^>]+>", " ").replaceAll("\\s+", " ").trim();
                return clean.length() > 90 ? clean.substring(0, 87) + "..." : clean;
            }
        }
        if (typeNum == 112) return I18n.tr("Section Control", "Streckenkontrolle");
        if (typeNum == 114) return I18n.tr("Tunnel camera", "Tunnelblitzer");
        if (infoObj != null) {
            String lenKm = optStr(infoObj, "length_km");
            if (!lenKm.isEmpty() && !"0".equals(lenKm)) return lenKm + I18n.tr(" km section", " km Abschnitt");
            String c180 = optStr(infoObj, "count_180d");
            if (!c180.isEmpty() && !"0".equals(c180)) return c180 + I18n.tr("x in 180d", "x in 180 T.");
        }
        return "";
    }

    static void saveWarmCache(double lat, double lng, double halfLat, double halfLng,
                              long wallMs, List<MobileSpeedCameras.MobileCamera> items) {
        Context c = Shapes.appContext();
        if (c == null) return;
        try {
            JSONObject wrap = new JSONObject();
            wrap.put("lat", lat);
            wrap.put("lng", lng);
            wrap.put("halfLat", halfLat);
            wrap.put("halfLng", halfLng);
            wrap.put("wallMs", wallMs);
            wrap.put("sourceMode", MobileSpeedCameras.SOURCE_MODE);
            JSONArray regArr = new JSONArray();
            List<MobileSpeedCameras.FetchedRegion> regions = coveredRegions;
            int regLimit = Math.min(regions.size(), 24);
            for (int i = 0; i < regLimit; i++) {
                MobileSpeedCameras.FetchedRegion r = regions.get(i);
                JSONObject ro = new JSONObject();
                ro.put("lat", r.centerLat);
                ro.put("lng", r.centerLng);
                ro.put("hLat", r.halfLat);
                ro.put("hLng", r.halfLng);
                ro.put("wMs", r.fetchedWallMs);
                regArr.put(ro);
            }
            wrap.put("regions", regArr);
            JSONArray arr = new JSONArray();
            List<MobileSpeedCameras.MobileCamera> nearestItems = items;
            if (items.size() > 800) {
                nearestItems = new ArrayList<>(items);
                Collections.sort(nearestItems, new DistanceSqComparator(lat, lng));
            }
            int limit = Math.min(nearestItems.size(), 800);
            for (int i = 0; i < limit; i++) {
                MobileSpeedCameras.MobileCamera cam = nearestItems.get(i);
                JSONObject o = new JSONObject();
                o.put("id", cam.id);
                o.put("lat", cam.lat);
                o.put("lng", cam.lng);
                o.put("kind", cam.kind);
                o.put("vmax", cam.vmax);
                o.put("kmh", cam.speedLimitKmh);
                o.put("street", cam.street);
                o.put("conf", cam.confirmations);
                o.put("cMs", cam.createdAtMs);
                o.put("fMs", cam.confirmedAtMs);
                o.put("note", cam.infoNote);
                o.put("orig", cam.origin);
                arr.put(o);
            }
            wrap.put("items", arr);
            File f = new File(c.getCacheDir(), CACHE_FILE);
            try (OutputStream out = new FileOutputStream(f)) {
                out.write(wrap.toString().getBytes(StandardCharsets.UTF_8));
            }
        } catch (Throwable ignored) {}
    }

    static void loadWarmCache(Context c) {
        if (c == null) return;
        File f = new File(c.getCacheDir(), CACHE_FILE);
        if (!f.isFile()) return;
        try (InputStream is = new FileInputStream(f)) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = is.read(buf)) > 0) out.write(buf, 0, n);
            JSONObject wrap = new JSONObject(out.toString("UTF-8"));
            long maxAllowed = Math.max(MIN_WARM_CACHE_MS, MobileSpeedCameras.currentIntervalMs());
            long nowWall = System.currentTimeMillis();
            long nowElapsed = SystemClock.elapsedRealtime();
            long wallMs = wrap.optLong("wallMs", 0L);
            long age = nowWall - wallMs;
            if (age < 0 || age > maxAllowed) return;
            if (wrap.optInt("sourceMode", MobileSpeedCameras.SOURCE_BLITZER_MOBILE) != MobileSpeedCameras.SOURCE_MODE) {
                return;
            }

            JSONArray arr = wrap.optJSONArray("items");
            if (arr == null || arr.length() == 0) return;
            List<MobileSpeedCameras.MobileCamera> restored = new ArrayList<>(arr.length());
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                restored.add(new MobileSpeedCameras.MobileCamera(
                        optStr(o, "id"),
                        o.optDouble("lat", 0.0),
                        o.optDouble("lng", 0.0),
                        o.optInt("kind", MobileSpeedCameras.KIND_MOBILE_SPEED),
                        optStr(o, "vmax"),
                        o.optInt("kmh", 0),
                        optStr(o, "street"),
                        o.optInt("conf", 0),
                        o.optLong("cMs", wallMs),
                        o.optLong("fMs", wallMs),
                        optStr(o, "note"),
                        o.optInt("orig", MobileSpeedCameras.ORIGIN_BLITZER),
                        wallMs));
            }
            if (fetchedAtElapsed == 0L && !restored.isEmpty()) {
                cached = Collections.unmodifiableList(restored);
                fetchedLat = wrap.getDouble("lat");
                fetchedLng = wrap.getDouble("lng");
                fetchedHalfLat = wrap.getDouble("halfLat");
                fetchedHalfLng = wrap.getDouble("halfLng");
                fetchedAtWall = wallMs;
                long baseElapsed = Math.max(1L, nowElapsed - age);
                fetchedAtElapsed = baseElapsed;

                List<MobileSpeedCameras.FetchedRegion> restoredRegions = new ArrayList<>();
                JSONArray regArr = wrap.optJSONArray("regions");
                if (regArr != null && regArr.length() > 0) {
                    for (int i = 0; i < regArr.length(); i++) {
                        JSONObject ro = regArr.optJSONObject(i);
                        if (ro == null) continue;
                        long rwMs = ro.optLong("wMs", wallMs);
                        long rAge = Math.max(0L, nowWall - rwMs);
                        if (rAge <= maxAllowed) {
                            restoredRegions.add(new MobileSpeedCameras.FetchedRegion(
                                    ro.optDouble("lat", fetchedLat),
                                    ro.optDouble("lng", fetchedLng),
                                    ro.optDouble("hLat", Math.max(REGIONAL_HALF_LAT, fetchedHalfLat)),
                                    ro.optDouble("hLng", Math.max(REGIONAL_MAX_HALF_LNG, fetchedHalfLng)),
                                    Math.max(1L, nowElapsed - rAge),
                                    rwMs));
                        }
                    }
                }
                if (restoredRegions.isEmpty()) {
                    restoredRegions.add(new MobileSpeedCameras.FetchedRegion(
                            fetchedLat, fetchedLng,
                            Math.max(REGIONAL_HALF_LAT, fetchedHalfLat),
                            Math.max(REGIONAL_MAX_HALF_LNG, fetchedHalfLng),
                            baseElapsed, wallMs));
                }
                coveredRegions = Collections.unmodifiableList(restoredRegions);
                MobileSpeedCameras.invalidateMemoizedLists();
                SavedOnMap.refresh();
                MobileCameraOverlay.onSettingsOrStateChanged();
            }
        } catch (Throwable ignored) {}
    }

    private static int parseOsmSpeedKmh(String raw) {
        if (raw == null || raw.isEmpty()) return 0;
        String s = raw.trim().toLowerCase(Locale.ROOT);
        if (s.endsWith("mph")) {
            int mph = parseInt(s.replace("mph", "").trim(), 0);
            return mph > 0 ? (int) Math.round(mph * 1.60934) : 0;
        }
        String digits = s.replaceAll("[^0-9]", "");
        int n = parseInt(digits, 0);
        return (n >= 5 && n <= 250) ? n : 0;
    }

    private static int parseNumericSpeed(String raw) {
        if (raw == null) return 0;
        String v = raw.trim();
        if (v.matches("\\d+")) {
            int n = parseInt(v, 0);
            return (n >= 5 && n <= 250) ? n : 0;
        }
        return 0;
    }

    private static String formatVmax(String raw) {
        if (raw == null) return "";
        String v = raw.trim();
        if (v.isEmpty() || "0".equals(v) || "?".equals(v) || "/".equals(v) || "-".equals(v)) return "";
        if ("v".equalsIgnoreCase(v)) return "Variable";
        if (v.matches("\\d+")) {
            int n = parseInt(v, 0);
            return n > 0 ? n + " km/h" : "";
        }
        return v;
    }

    private static int parseInt(String s, int fallback) {
        if (s == null || s.isEmpty()) return fallback;
        try { return Integer.parseInt(s.trim()); } catch (Throwable t) { return fallback; }
    }

    private static long parseDate(SimpleDateFormat fmtDateTime, SimpleDateFormat fmtDateOnly, String s, long fallback) {
        if (s == null || s.isEmpty() || s.startsWith("0000")) return fallback;
        String trimmed = s.trim();
        try {
            if (trimmed.length() <= 10) return fmtDateOnly.parse(trimmed).getTime();
            return fmtDateTime.parse(trimmed).getTime();
        } catch (Throwable t) {
            return fallback;
        }
    }

    private static void sleepQuietly(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException ignored) {}
    }

    private static double sq(double aLat, double aLng, double bLat, double bLng) {
        double dy = aLat - bLat;
        double dx = (aLng - bLng) * Math.cos(Math.toRadians(bLat));
        return dx * dx + dy * dy;
    }

    static String get(String urlStr, int connTimeoutMs, int readTimeoutMs) throws Exception {
        HttpURLConnection http = (HttpURLConnection) new URL(urlStr).openConnection();
        try {
            http.setConnectTimeout(connTimeoutMs);
            http.setReadTimeout(readTimeoutMs);
            http.setRequestMethod("GET");
            http.setRequestProperty("User-Agent", USER_AGENT);
            http.setRequestProperty("Accept", "application/json");
            http.setRequestProperty("Referer", REFERER);
            int code = http.getResponseCode();
            if (code != 200) throw new HttpStatusException(code);
            try (InputStream is = http.getInputStream()) {
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] buf = new byte[8192];
                int n;
                while ((n = is.read(buf)) > 0) out.write(buf, 0, n);
                return out.toString("UTF-8");
            }
        } finally {
            http.disconnect();
        }
    }

    static String postForm(String urlStr, String formBody, int connTimeoutMs, int readTimeoutMs) throws Exception {
        HttpURLConnection http = (HttpURLConnection) new URL(urlStr).openConnection();
        try {
            http.setConnectTimeout(connTimeoutMs);
            http.setReadTimeout(readTimeoutMs);
            http.setRequestMethod("POST");
            http.setDoOutput(true);
            http.setRequestProperty("User-Agent", OSM_AGENT);
            http.setRequestProperty("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8");
            byte[] payload = formBody.getBytes(StandardCharsets.UTF_8);
            http.setFixedLengthStreamingMode(payload.length);
            try (OutputStream os = http.getOutputStream()) {
                os.write(payload);
            }
            int code = http.getResponseCode();
            if (code != 200) throw new HttpStatusException(code);
            try (InputStream is = http.getInputStream()) {
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] buf = new byte[8192];
                int n;
                while ((n = is.read(buf)) > 0) out.write(buf, 0, n);
                return out.toString("UTF-8");
            }
        } finally {
            http.disconnect();
        }
    }
}
