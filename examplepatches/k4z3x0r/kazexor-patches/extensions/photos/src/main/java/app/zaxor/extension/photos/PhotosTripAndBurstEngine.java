/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosTripAndBurstEngine.java
// Java / Android API 26+ / Offline ST-DBSCAN Trip Story Explorer (Haversine + GPX/KML/ZIP) & Smart Burst Best-Shot Sharpness Picker

package app.zaxor.extension.photos;

import android.app.Activity;
import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.Context;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.provider.MediaStore;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

/**
 * 100% pure-Java, offline memories &amp; burst-curation suite:
 * <ul>
 *   <li><b>#1 Offline Trip Story Timeline &amp; ST-DBSCAN Explorer:</b> Extracts embedded GPS &amp;
 *       timestamps from local Photos &amp; Videos, clusters journeys chronologically using Haversine
 *       distance (&gt;15 km) and time gap (&gt;6h), computes total route distance (km), reverse-geocodes
 *       each trip's primary destination, and exports <b>.KML (Google Earth)</b>, <b>.GPX</b>, or
 *       <b>Clean-EXIF Trip Album .ZIP</b>.</li>
 *   <li><b>#2 Smart Burst Best-Shot Sharpness Picker:</b> Groups consecutive burst captures
 *       (&lt;= 15s + perceptual {@code dHash} Hamming &lt;= 12), scores each shot using
 *       center-weighted Laplacian sharpness minus highlight/shadow clipping penalty, crowns the
 *       sharpest keeper ({@code Best Shot}), and moves redundant blurry frames to official Android
 *       API 30+ System Trash in 1 tap.</li>
 * </ul>
 */
@SuppressWarnings("unused")
public final class PhotosTripAndBurstEngine {

    private static final double EARTH_RADIUS_KM = 6371.0088;
    public static final double DEFAULT_TRIP_SPLIT_KM = 15.0;
    public static final long DEFAULT_TRIP_SPLIT_MS = 6L * 60L * 60_000L; // 6 hours
    public static final long DEFAULT_BURST_MAX_GAP_MS = 15_000L; // 15 seconds
    public static final int DEFAULT_BURST_MAX_HAMMING = 12;
    private static final int MAX_TRIP_SCAN = 450;
    private static final int MAX_BURST_SCAN = 260;

    public static final class GeoMediaItem {
        public final Uri uri;
        public final String displayName;
        public final boolean isVideo;
        public final long sizeBytes;
        public final long epochMs;
        public final double latitude;
        public final double longitude;

        public GeoMediaItem(Uri uri, String displayName, boolean isVideo, long sizeBytes,
                long epochMs, double latitude, double longitude) {
            this.uri = uri;
            this.displayName = displayName != null ? displayName : "";
            this.isVideo = isVideo;
            this.sizeBytes = Math.max(0L, sizeBytes);
            this.epochMs = epochMs;
            this.latitude = latitude;
            this.longitude = longitude;
        }
    }

    public static final class TripCluster {
        public final List<GeoMediaItem> items;
        public final long startEpochMs;
        public final long endEpochMs;
        public final double centerLat;
        public final double centerLon;
        public final double totalDistanceKm;
        public final int photoCount;
        public final int videoCount;
        public final long totalBytes;
        public String destinationLabel;

        public TripCluster(List<GeoMediaItem> items, long startEpochMs, long endEpochMs,
                double centerLat, double centerLon, double totalDistanceKm,
                int photoCount, int videoCount, long totalBytes, String destinationLabel) {
            this.items = items;
            this.startEpochMs = startEpochMs;
            this.endEpochMs = endEpochMs;
            this.centerLat = centerLat;
            this.centerLon = centerLon;
            this.totalDistanceKm = totalDistanceKm;
            this.photoCount = photoCount;
            this.videoCount = videoCount;
            this.totalBytes = totalBytes;
            this.destinationLabel = destinationLabel != null ? destinationLabel : "";
        }
    }

    public static final class BurstShot {
        public final Uri uri;
        public final String displayName;
        public final long sizeBytes;
        public final long epochMs;
        public final long dHash;
        public final double centerSharpness;
        public final double clipPenalty;
        public final double compositeScore;

        public BurstShot(Uri uri, String displayName, long sizeBytes, long epochMs, long dHash,
                double centerSharpness, double clipPenalty) {
            this.uri = uri;
            this.displayName = displayName != null ? displayName : "";
            this.sizeBytes = Math.max(0L, sizeBytes);
            this.epochMs = epochMs;
            this.dHash = dHash;
            this.centerSharpness = centerSharpness;
            this.clipPenalty = clipPenalty;
            this.compositeScore = computeBurstCompositeScore(centerSharpness, clipPenalty);
        }
    }

    public static final class BurstGroup {
        public final BurstShot bestShot;
        public final List<BurstShot> redundantShots;
        public final long reclaimableBytes;

        public BurstGroup(BurstShot bestShot, List<BurstShot> redundantShots, long reclaimableBytes) {
            this.bestShot = bestShot;
            this.redundantShots = redundantShots;
            this.reclaimableBytes = reclaimableBytes;
        }
    }

    private PhotosTripAndBurstEngine() {
    }

    // -------------------------------------------------------------------------
    // 1. Pure Deterministic Algorithms (Haversine, ST-DBSCAN Trips, KML, Burst)
    // -------------------------------------------------------------------------

    /** Computes great-circle Haversine distance in kilometers between two WGS-84 coordinates. */
    public static double haversineKm(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2.0) * Math.sin(dLat / 2.0)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2.0) * Math.sin(dLon / 2.0);
        double c = 2.0 * Math.atan2(Math.sqrt(a), Math.sqrt(Math.max(0.0, 1.0 - a)));
        return EARTH_RADIUS_KM * c;
    }

    /**
     * Chronological spatiotemporal trip clusterer: splits geotagged media into distinct journeys
     * whenever the time gap exceeds {@code maxTimeGapMs} OR the hop distance exceeds {@code maxHopKm}.
     * Returns trips sorted newest-first.
     */
    public static List<TripCluster> clusterTripsStDbscan(
            List<GeoMediaItem> rawItems, double maxHopKm, long maxTimeGapMs) {
        if (rawItems == null || rawItems.isEmpty()) return Collections.emptyList();
        List<GeoMediaItem> sorted = new ArrayList<>();
        for (GeoMediaItem it : rawItems) {
            if (it == null) continue;
            if (Math.abs(it.latitude) > 90.0 || Math.abs(it.longitude) > 180.0) continue;
            if (Math.abs(it.latitude) < 1e-6 && Math.abs(it.longitude) < 1e-6) continue;
            sorted.add(it);
        }
        if (sorted.isEmpty()) return Collections.emptyList();
        Collections.sort(sorted, new Comparator<GeoMediaItem>() {
            @Override
            public int compare(GeoMediaItem a, GeoMediaItem b) {
                return Long.compare(a.epochMs, b.epochMs);
            }
        });

        List<List<GeoMediaItem>> buckets = new ArrayList<>();
        List<GeoMediaItem> current = new ArrayList<>();
        current.add(sorted.get(0));
        for (int i = 1; i < sorted.size(); i++) {
            GeoMediaItem prev = sorted.get(i - 1);
            GeoMediaItem cur = sorted.get(i);
            long dt = Math.abs(cur.epochMs - prev.epochMs);
            double km = haversineKm(prev.latitude, prev.longitude, cur.latitude, cur.longitude);
            if (dt > maxTimeGapMs || km > maxHopKm) {
                buckets.add(current);
                current = new ArrayList<>();
            }
            current.add(cur);
        }
        buckets.add(current);

        List<TripCluster> out = new ArrayList<>(buckets.size());
        for (List<GeoMediaItem> b : buckets) {
            double sumLat = 0.0;
            double sumLon = 0.0;
            double distKm = 0.0;
            int photos = 0;
            int videos = 0;
            long totalBytes = 0L;
            for (int i = 0; i < b.size(); i++) {
                GeoMediaItem it = b.get(i);
                sumLat += it.latitude;
                sumLon += it.longitude;
                if (it.isVideo) videos++;
                else photos++;
                totalBytes += it.sizeBytes;
                if (i > 0) {
                    GeoMediaItem p = b.get(i - 1);
                    double step = haversineKm(p.latitude, p.longitude, it.latitude, it.longitude);
                    if (step > 0.03) distKm += step; // Ignore GPS jitter < 30m
                }
            }
            out.add(new TripCluster(
                    b,
                    b.get(0).epochMs,
                    b.get(b.size() - 1).epochMs,
                    sumLat / b.size(),
                    sumLon / b.size(),
                    distKm,
                    photos,
                    videos,
                    totalBytes,
                    ""
            ));
        }
        // Sort newest trip first
        Collections.sort(out, new Comparator<TripCluster>() {
            @Override
            public int compare(TripCluster a, TripCluster b) {
                return Long.compare(b.endEpochMs, a.endEpochMs);
            }
        });
        return out;
    }

    /** Generates a standard Google Earth {@code .kml} XML route &amp; photo placemark document. */
    public static String exportTripKmlXml(TripCluster trip) {
        StringBuilder sb = new StringBuilder(2048);
        String name = (trip != null && !trip.destinationLabel.isEmpty())
                ? escapeXml(trip.destinationLabel)
                : "Photos Aurora Trip";
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        sb.append("<kml xmlns=\"http://www.opengis.net/kml/2.2\">\n");
        sb.append(" <Document>\n");
        sb.append("  <name>").append(name).append("</name>\n");
        if (trip != null && trip.items != null && !trip.items.isEmpty()) {
            sb.append("  <Placemark>\n");
            sb.append("   <name>").append(name).append(" Route</name>\n");
            sb.append("   <LineString><tessellate>1</tessellate><coordinates>\n");
            for (GeoMediaItem it : trip.items) {
                sb.append(String.format(Locale.US, "    %.6f,%.6f,0\n", it.longitude, it.latitude));
            }
            sb.append("   </coordinates></LineString>\n");
            sb.append("  </Placemark>\n");
            for (GeoMediaItem it : trip.items) {
                sb.append("  <Placemark><name>").append(escapeXml(it.displayName)).append("</name>");
                sb.append(String.format(Locale.US, "<Point><coordinates>%.6f,%.6f,0</coordinates></Point>",
                        it.longitude, it.latitude));
                sb.append("</Placemark>\n");
            }
        }
        sb.append(" </Document>\n</kml>\n");
        return sb.toString();
    }

    /**
     * Computes center-weighted Laplacian sharpness (weights central 60% subject region 2× higher
     * than peripheral background bokeh so portrait shots are scored accurately).
     */
    public static double computeCenterWeightedLaplacian(int[] gray, int width, int height) {
        if (gray == null || width < 4 || height < 4 || gray.length < width * height) return 0.0;
        int x0 = Math.max(1, width / 5);
        int x1 = Math.min(width - 2, width - width / 5);
        int y0 = Math.max(1, height / 5);
        int y1 = Math.min(height - 2, height - height / 5);

        double sumW = 0.0;
        double sumVal = 0.0;
        double sumSq = 0.0;
        for (int y = 1; y < height - 1; y++) {
            int row = y * width;
            for (int x = 1; x < width - 1; x++) {
                int c = gray[row + x];
                int lap = (gray[row + x - 1] + gray[row + x + 1]
                        + gray[row - width + x] + gray[row + width + x]) - (c << 2);
                double w = (x >= x0 && x <= x1 && y >= y0 && y <= y1) ? 2.0 : 0.6;
                sumW += w;
                sumVal += w * lap;
                sumSq += w * lap * lap;
            }
        }
        if (sumW <= 0.0) return 0.0;
        double mean = sumVal / sumW;
        return Math.max(0.0, (sumSq / sumW) - (mean * mean));
    }

    /** Combines center sharpness with an exposure highlight/shadow clipping penalty. */
    public static double computeBurstCompositeScore(double centerSharpness, double clipPenaltyPct) {
        double penaltyFactor = Math.max(0.25, 1.0 - Math.min(60.0, Math.max(0.0, clipPenaltyPct)) * 0.01);
        return Math.max(0.0, centerSharpness) * penaltyFactor;
    }

    /**
     * Groups burst sequences (&lt;= {@code maxGapMs} apart &amp; perceptual dHash Hamming &lt;=
     * {@code maxHamming}) and crowns the highest-scoring {@link BurstShot} in each sequence.
     */
    public static List<BurstGroup> groupBurstSequences(
            List<BurstShot> rawShots, long maxGapMs, int maxHamming) {
        if (rawShots == null || rawShots.size() < 2) return Collections.emptyList();
        List<BurstShot> sorted = new ArrayList<>(rawShots);
        Collections.sort(sorted, new Comparator<BurstShot>() {
            @Override
            public int compare(BurstShot a, BurstShot b) {
                return Long.compare(a.epochMs, b.epochMs);
            }
        });

        List<BurstGroup> groups = new ArrayList<>();
        List<BurstShot> cur = new ArrayList<>();
        cur.add(sorted.get(0));
        for (int i = 1; i < sorted.size(); i++) {
            BurstShot prev = cur.get(cur.size() - 1);
            BurstShot next = sorted.get(i);
            long dt = Math.abs(next.epochMs - prev.epochMs);
            int ham = PhotosPerceptualHygieneEngine.hammingDistance(prev.dHash, next.dHash);
            if (dt <= maxGapMs && ham <= maxHamming) {
                cur.add(next);
            } else {
                addBurstGroupIfMulti(groups, cur);
                cur = new ArrayList<>();
                cur.add(next);
            }
        }
        addBurstGroupIfMulti(groups, cur);
        // Sort largest reclaimable space first
        Collections.sort(groups, new Comparator<BurstGroup>() {
            @Override
            public int compare(BurstGroup a, BurstGroup b) {
                return Long.compare(b.reclaimableBytes, a.reclaimableBytes);
            }
        });
        return groups;
    }

    private static void addBurstGroupIfMulti(List<BurstGroup> out, List<BurstShot> seq) {
        if (seq.size() < 2) return;
        BurstShot best = seq.get(0);
        for (int i = 1; i < seq.size(); i++) {
            if (seq.get(i).compositeScore > best.compositeScore) {
                best = seq.get(i);
            }
        }
        List<BurstShot> redundant = new ArrayList<>(seq.size() - 1);
        long reclaim = 0L;
        for (BurstShot s : seq) {
            if (s != best) {
                redundant.add(s);
                reclaim += s.sizeBytes;
            }
        }
        out.add(new BurstGroup(best, redundant, reclaim));
    }

    // -------------------------------------------------------------------------
    // 2. Interactive Studios UI
    // -------------------------------------------------------------------------

    public static void openTripAndBurstStudio(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        String[] items = {
                PhotosI18n.t("1. Offline Trip Story Timeline (ST-DBSCAN Auto-Group · KML / GPX / ZIP)",
                        "1. Bản Đồ Hành Trình & Tự Gom Chuyến Du Lịch (Xuất KML / GPX / ZIP)"),
                PhotosI18n.t("2. Smart Burst Best-Shot Picker (Crown Sharpest · Trash Blurry Copies)",
                        "2. Chọn 1 Tấm Nét Nhất Chuỗi Chụp Liên Thanh (Xóa mớ rung/nhòe 1 chạm)")
        };
        PhotosAuroraModal.showActions(activity,
                PhotosI18n.t("Trip Timeline & Burst Best-Shot", "Nhật Ký Hành Trình & Chọn Ảnh Nét Nhất"),
                PhotosI18n.t("100% offline GPS journey clustering & center-weighted sharpness scoring",
                        "Tự gom chuyến đi theo GPS/thời gian & chấm điểm độ nét Laplacian"),
                items, which -> {
                    if (which == 0) {
                        runTripTimelineScanAsync(activity);
                    } else if (which == 1) {
                        runBurstBestShotScanAsync(activity);
                    }
                });
    }

    private static void runTripTimelineScanAsync(Activity activity) {
        final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
        Toast.makeText(activity,
                PhotosI18n.t("Scanning Photos & Videos GPS to group trips offline…",
                        "Đang quét tọa độ GPS Ảnh & Video để tự gom chuyến đi…"),
                Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            List<GeoMediaItem> media = scanGeotaggedMedia(appCtx, MAX_TRIP_SCAN);
            List<TripCluster> trips = clusterTripsStDbscan(media, DEFAULT_TRIP_SPLIT_KM, DEFAULT_TRIP_SPLIT_MS);
            for (int i = 0; i < Math.min(trips.size(), 15); i++) {
                TripCluster t = trips.get(i);
                PhotosGeoCaptureGuardian.ResolvedPlace place = PhotosGeoCaptureGuardian.reverseGeocodeOfflineSafe(
                        appCtx, t.centerLat, t.centerLon, false, 0.0, t.startEpochMs, "trip");
                t.destinationLabel = place != null && !place.summaryLine().isEmpty()
                        ? place.summaryLine()
                        : String.format(Locale.US, "%.3f, %.3f", t.centerLat, t.centerLon);
            }
            PhotosHooks.recordHit("trip_timeline_scanned");
            activity.runOnUiThread(() -> showTripListDialog(activity, trips));
        }, "PhotosX0R-TripScan").start();
    }

    private static void showTripListDialog(Activity activity, List<TripCluster> trips) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (trips.isEmpty()) {
            PhotosAuroraModal.showMessage(activity,
                    PhotosI18n.t("No Geotagged Trips Found", "Chưa tìm thấy chuyến đi nào có GPS"),
                    PhotosI18n.t("Offline Trip Story Explorer", "Bản đồ hành trình ngoại tuyến"),
                    PhotosI18n.t("No local photos or videos with embedded GPS were found. Enable Auto-Save Capture Location in Capture Location Studio!",
                            "Chưa phát hiện ảnh/video cục bộ nào có gắn tọa độ GPS. Hãy bật Tự động lưu vị trí trong mục Vị Trí Chụp & GPS!"),
                    false, PhotosI18n.t("Close", "Đóng"), null, null, null, null, null);
            return;
        }
        int lim = Math.min(trips.size(), 15);
        SimpleDateFormat df = new SimpleDateFormat("dd/MM/yyyy", Locale.US);
        String[] labels = new String[lim];
        for (int i = 0; i < lim; i++) {
            TripCluster t = trips.get(i);
            String dStart = df.format(new Date(t.startEpochMs));
            String dEnd = df.format(new Date(t.endEpochMs));
            String span = dStart.equals(dEnd) ? dStart : (dStart + " – " + dEnd);
            labels[i] = String.format(Locale.US, "%s • %s (%d ảnh/%d vid • %.1f km • %s)",
                    t.destinationLabel, span, t.photoCount, t.videoCount,
                    t.totalDistanceKm, PhotosStorageHygieneEngine.formatBytes(t.totalBytes));
        }
        PhotosAuroraModal.showActions(activity,
                PhotosI18n.t("Detected Journeys (" + trips.size() + " trips)",
                        "Hành Trình Đã Gom (" + trips.size() + " chuyến)"),
                PhotosI18n.t("Tap any trip to export .KML, .GPX, or Clean-EXIF Album .ZIP",
                        "Chạm vào 1 chuyến đi để xuất tuyến đường .KML / .GPX hoặc đóng gói .ZIP"),
                labels, which -> showTripActionsDialog(activity, trips.get(which)));
    }

    private static void showTripActionsDialog(Activity activity, TripCluster trip) {
        String[] ops = {
                PhotosI18n.t("1. Export Google Earth Route (.KML)", "1. Xuất bản đồ hành trình Google Earth (.KML)"),
                PhotosI18n.t("2. Export GPS Track (.GPX)", "2. Xuất tuyến đường tọa độ (.GPX)"),
                PhotosI18n.t("3. Pack Clean-EXIF Trip Album (.ZIP)", "3. Đóng gói toàn bộ ảnh chuyến đi thành .ZIP sạch EXIF")
        };
        final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
        PhotosAuroraModal.showActions(activity, trip.destinationLabel,
                String.format(Locale.US, "%d items • %.1f km • %s",
                        trip.items.size(), trip.totalDistanceKm,
                        PhotosStorageHygieneEngine.formatBytes(trip.totalBytes)),
                ops, which -> {
                    if (which == 0) {
                        new Thread(() -> {
                            byte[] kml = exportTripKmlXml(trip).getBytes(StandardCharsets.UTF_8);
                            String name = "PhotosX0R_Trip_" + System.currentTimeMillis() + ".kml";
                            Uri saved = PhotosDocumentPdfEngine.saveDocumentToDownloads(
                                    appCtx, kml, "application/vnd.google-earth.kml+xml", name);
                            activity.runOnUiThread(() -> Toast.makeText(activity,
                                    saved != null
                                            ? PhotosI18n.t("Exported KML -> Downloads/PhotosX0R/" + name,
                                                    "Đã xuất .KML -> Downloads/PhotosX0R/" + name)
                                            : PhotosI18n.t("KML export failed", "Xuất .KML thất bại"),
                                    Toast.LENGTH_LONG).show());
                        }, "PhotosX0R-KmlExport").start();
                    } else if (which == 1) {
                        new Thread(() -> {
                            List<PhotosTakeoutAndGpsEngine.GpsPhotoPoint> pts = new ArrayList<>(trip.items.size());
                            for (GeoMediaItem it : trip.items) {
                                pts.add(new PhotosTakeoutAndGpsEngine.GpsPhotoPoint(
                                        it.uri, it.displayName, it.latitude, it.longitude, it.epochMs));
                            }
                            byte[] gpx = PhotosTakeoutAndGpsEngine.exportGpxXml(pts).getBytes(StandardCharsets.UTF_8);
                            String name = "PhotosX0R_Trip_" + System.currentTimeMillis() + ".gpx";
                            Uri saved = PhotosDocumentPdfEngine.saveDocumentToDownloads(
                                    appCtx, gpx, "application/gpx+xml", name);
                            activity.runOnUiThread(() -> Toast.makeText(activity,
                                    saved != null
                                            ? PhotosI18n.t("Exported GPX -> Downloads/PhotosX0R/" + name,
                                                    "Đã xuất .GPX -> Downloads/PhotosX0R/" + name)
                                            : PhotosI18n.t("GPX export failed", "Xuất .GPX thất bại"),
                                    Toast.LENGTH_LONG).show());
                        }, "PhotosX0R-TripGpx").start();
                    } else if (which == 2) {
                        List<Uri> photoUris = new ArrayList<>();
                        for (GeoMediaItem it : trip.items) {
                            if (!it.isVideo && it.uri != null) photoUris.add(it.uri);
                        }
                        if (photoUris.isEmpty()) {
                            Toast.makeText(activity, PhotosI18n.t("No photos in this trip", "Chuyến đi này không có ảnh"),
                                    Toast.LENGTH_SHORT).show();
                        } else {
                            PhotosGifAndZipEngine.handlePickedZipPhotos(activity, photoUris);
                        }
                    }
                });
    }

    private static void runBurstBestShotScanAsync(Activity activity) {
        final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
        Toast.makeText(activity,
                PhotosI18n.t("Analyzing burst sequences & scoring center sharpness…",
                        "Đang gom chuỗi chụp liên thanh & chấm điểm độ sắc nét…"),
                Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            List<BurstShot> shots = scanRecentBurstCandidates(appCtx, MAX_BURST_SCAN);
            List<BurstGroup> groups = groupBurstSequences(shots, DEFAULT_BURST_MAX_GAP_MS, DEFAULT_BURST_MAX_HAMMING);
            PhotosHooks.recordHit("burst_best_shot_scanned");
            activity.runOnUiThread(() -> showBurstResultsDialog(activity, groups));
        }, "PhotosX0R-BurstScan").start();
    }

    private static void showBurstResultsDialog(Activity activity, List<BurstGroup> groups) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (groups.isEmpty()) {
            PhotosAuroraModal.showMessage(activity,
                    PhotosI18n.t("No Redundant Bursts Found", "Không phát hiện chuỗi chụp liên thanh dư thừa"),
                    PhotosI18n.t("Smart Burst Best-Shot Picker", "Chọn tấm nét nhất chụp liên thanh"),
                    PhotosI18n.t("Scanned recent photos: no consecutive burst shots (<=15s, similar framing) need cleanup.",
                            "Đã quét thư viện gần đây: không có nhóm ảnh chụp liên thanh sát giờ (<=15 giây) nào cần lọc."),
                    false, PhotosI18n.t("Close", "Đóng"), null, null, null, null, null);
            return;
        }
        int totalRedundant = 0;
        long totalReclaim = 0L;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < Math.min(groups.size(), 8); i++) {
            BurstGroup g = groups.get(i);
            totalRedundant += g.redundantShots.size();
            totalReclaim += g.reclaimableBytes;
            sb.append(String.format(Locale.US, "#%d 👑 %s (Score %.0f)\n   ↳ %d %s (%s)\n",
                    i + 1, g.bestShot.displayName, g.bestShot.compositeScore,
                    g.redundantShots.size(),
                    PhotosI18n.t("blurry/redundant siblings", "ảnh mờ/trùng góc đề xuất dọn"),
                    PhotosStorageHygieneEngine.formatBytes(g.reclaimableBytes)));
        }
        final List<Uri> toTrash = new ArrayList<>();
        for (BurstGroup g : groups) {
            for (BurstShot r : g.redundantShots) {
                if (r.uri != null) toTrash.add(r.uri);
            }
        }
        PhotosAuroraModal.showMessage(activity,
                PhotosI18n.t("Burst Best-Shot Picker (" + groups.size() + " bursts)",
                        "Chọn Ảnh Nét Nhất (" + groups.size() + " chuỗi liên thanh)"),
                PhotosI18n.t("Keep " + groups.size() + " sharpest · Reclaim " + PhotosStorageHygieneEngine.formatBytes(totalReclaim),
                        "Giữ " + groups.size() + " tấm nét nhất · Dọn " + totalRedundant + " tấm (" + PhotosStorageHygieneEngine.formatBytes(totalReclaim) + ")"),
                sb.toString().trim(),
                false,
                PhotosI18n.t("Trash Blurry Copies", "Đẩy ảnh mờ vào Thùng rác"),
                () -> PhotosStorageHygieneEngine.requestSystemTrash(activity, toTrash),
                PhotosI18n.t("Close", "Đóng"), null, null, null);
    }

    // -------------------------------------------------------------------------
    // 3. Local MediaStore Scanners
    // -------------------------------------------------------------------------

    private static List<GeoMediaItem> scanGeotaggedMedia(Context ctx, int maxItems) {
        ContentResolver cr = ctx.getContentResolver();
        if (cr == null) return Collections.emptyList();
        List<GeoMediaItem> out = new ArrayList<>();
        // Images (JPEG / PNG / WebP)
        String[] imgProj = {
                MediaStore.Images.Media._ID,
                MediaStore.Images.Media.DISPLAY_NAME,
                MediaStore.Images.Media.SIZE,
                MediaStore.Images.Media.DATE_TAKEN,
                MediaStore.Images.Media.DATE_MODIFIED
        };
        try (Cursor c = cr.query(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, imgProj, null, null,
                MediaStore.Images.Media.DATE_MODIFIED + " DESC")) {
            if (c != null) {
                int idC = c.getColumnIndex(MediaStore.Images.Media._ID);
                int nC = c.getColumnIndex(MediaStore.Images.Media.DISPLAY_NAME);
                int sC = c.getColumnIndex(MediaStore.Images.Media.SIZE);
                int tC = c.getColumnIndex(MediaStore.Images.Media.DATE_TAKEN);
                int mC = c.getColumnIndex(MediaStore.Images.Media.DATE_MODIFIED);
                int scanned = 0;
                while (c.moveToNext() && scanned < maxItems) {
                    if (idC < 0) break;
                    scanned++;
                    Uri u = ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, c.getLong(idC));
                    byte[] head = readHead(cr, u, 128 * 1024);
                    PhotosUniversalMetadataEngine.ExtractedMetadata ex =
                            head != null ? PhotosUniversalMetadataEngine.extractMetadata(head) : null;
                    if (ex != null && ex.hasGps) {
                        long ts = (tC >= 0 && c.getLong(tC) > 946684800000L) ? c.getLong(tC)
                                : (mC >= 0 ? c.getLong(mC) * 1000L : System.currentTimeMillis());
                        out.add(new GeoMediaItem(u, nC >= 0 ? c.getString(nC) : "photo.jpg",
                                false, sC >= 0 ? c.getLong(sC) : 0L, ts, ex.latitude, ex.longitude));
                    }
                }
            }
        } catch (Throwable e) {
            PhotosLogger.warn("Trip image GPS scan failed", e);
        }

        // Videos (MP4/MOV) via MediaMetadataRetriever
        String[] vidProj = {
                MediaStore.Video.Media._ID,
                MediaStore.Video.Media.DISPLAY_NAME,
                MediaStore.Video.Media.SIZE,
                MediaStore.Video.Media.DATE_TAKEN,
                MediaStore.Video.Media.DATE_MODIFIED
        };
        try (Cursor c = cr.query(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, vidProj, null, null,
                MediaStore.Video.Media.DATE_MODIFIED + " DESC")) {
            if (c != null) {
                int idC = c.getColumnIndex(MediaStore.Video.Media._ID);
                int nC = c.getColumnIndex(MediaStore.Video.Media.DISPLAY_NAME);
                int sC = c.getColumnIndex(MediaStore.Video.Media.SIZE);
                int tC = c.getColumnIndex(MediaStore.Video.Media.DATE_TAKEN);
                int mC = c.getColumnIndex(MediaStore.Video.Media.DATE_MODIFIED);
                int scanned = 0;
                while (c.moveToNext() && scanned < 60) {
                    if (idC < 0) break;
                    scanned++;
                    Uri u = ContentUris.withAppendedId(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, c.getLong(idC));
                    MediaMetadataRetriever mmr = new MediaMetadataRetriever();
                    try {
                        mmr.setDataSource(ctx, u);
                        String loc = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_LOCATION);
                        PhotosTakeoutAndGpsEngine.GpsCoord coord = PhotosUniversalMetadataEngine.parseIso6709(loc);
                        if (coord != null) {
                            long ts = (tC >= 0 && c.getLong(tC) > 946684800000L) ? c.getLong(tC)
                                    : (mC >= 0 ? c.getLong(mC) * 1000L : System.currentTimeMillis());
                            out.add(new GeoMediaItem(u, nC >= 0 ? c.getString(nC) : "video.mp4",
                                    true, sC >= 0 ? c.getLong(sC) : 0L, ts, coord.latitude, coord.longitude));
                        }
                    } catch (Throwable ignored) {
                    } finally {
                        try {
                            mmr.release();
                        } catch (Throwable ignored) {
                        }
                    }
                }
            }
        } catch (Throwable e) {
            PhotosLogger.warn("Trip video GPS scan failed", e);
        }
        return out;
    }

    private static List<BurstShot> scanRecentBurstCandidates(Context ctx, int maxItems) {
        ContentResolver cr = ctx.getContentResolver();
        if (cr == null) return Collections.emptyList();
        List<BurstShot> shots = new ArrayList<>();
        String[] proj = {
                MediaStore.Images.Media._ID,
                MediaStore.Images.Media.DISPLAY_NAME,
                MediaStore.Images.Media.SIZE,
                MediaStore.Images.Media.DATE_TAKEN,
                MediaStore.Images.Media.DATE_MODIFIED
        };
        try (Cursor c = cr.query(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, proj,
                MediaStore.Images.Media.MIME_TYPE + "=?", new String[]{"image/jpeg"},
                MediaStore.Images.Media.DATE_MODIFIED + " DESC")) {
            if (c == null) return shots;
            int idC = c.getColumnIndex(MediaStore.Images.Media._ID);
            int nC = c.getColumnIndex(MediaStore.Images.Media.DISPLAY_NAME);
            int sC = c.getColumnIndex(MediaStore.Images.Media.SIZE);
            int tC = c.getColumnIndex(MediaStore.Images.Media.DATE_TAKEN);
            int mC = c.getColumnIndex(MediaStore.Images.Media.DATE_MODIFIED);

            // Fast first pass: read timestamps & only decode bitmaps for items that have a temporal neighbor <= 15s!
            List<long[]> metaRows = new ArrayList<>();
            List<String> names = new ArrayList<>();
            int scanned = 0;
            while (c.moveToNext() && scanned < maxItems) {
                if (idC < 0) break;
                scanned++;
                long id = c.getLong(idC);
                long sz = sC >= 0 ? c.getLong(sC) : 0L;
                long ts = (tC >= 0 && c.getLong(tC) > 946684800000L) ? c.getLong(tC)
                        : (mC >= 0 ? c.getLong(mC) * 1000L : 0L);
                metaRows.add(new long[]{id, sz, ts});
                names.add(nC >= 0 ? c.getString(nC) : ("IMG_" + id + ".jpg"));
            }
            for (int i = 0; i < metaRows.size(); i++) {
                long ts = metaRows.get(i)[2];
                boolean hasNeighbor = (i > 0 && Math.abs(metaRows.get(i - 1)[2] - ts) <= DEFAULT_BURST_MAX_GAP_MS)
                        || (i + 1 < metaRows.size() && Math.abs(metaRows.get(i + 1)[2] - ts) <= DEFAULT_BURST_MAX_GAP_MS);
                if (!hasNeighbor) continue;
                Uri uri = ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, metaRows.get(i)[0]);
                BurstShot scored = scoreBurstShot(cr, uri, names.get(i), metaRows.get(i)[1], ts);
                if (scored != null) shots.add(scored);
            }
        } catch (Throwable e) {
            PhotosLogger.warn("Burst scan failed", e);
        }
        return shots;
    }

    private static BurstShot scoreBurstShot(ContentResolver cr, Uri uri, String name, long sizeBytes, long epochMs) {
        Bitmap bmp = null;
        Bitmap small = null;
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            try (InputStream in = cr.openInputStream(uri)) {
                if (in == null) return null;
                BitmapFactory.decodeStream(in, null, bounds);
            }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null;
            int sample = 1;
            int maxDim = Math.max(bounds.outWidth, bounds.outHeight);
            while ((maxDim / (sample * 2)) >= 192) sample *= 2;
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = sample;
            opts.inPreferredConfig = Bitmap.Config.ARGB_8888;
            try (InputStream in = cr.openInputStream(uri)) {
                if (in == null) return null;
                bmp = BitmapFactory.decodeStream(in, null, opts);
            }
            if (bmp == null) return null;

            int w = bmp.getWidth();
            int h = bmp.getHeight();
            int[] px = new int[w * h];
            bmp.getPixels(px, 0, w, 0, 0, w, h);
            int[] gray = new int[px.length];
            for (int i = 0; i < px.length; i++) {
                int p = px[i];
                gray[i] = (((p >> 16) & 0xFF) * 77 + ((p >> 8) & 0xFF) * 150 + (p & 0xFF) * 29) >> 8;
            }
            double sharp = computeCenterWeightedLaplacian(gray, w, h);
            PhotosExifHudController.HistogramStats hist = PhotosExifHudController.computeRgbLumaHistogram(px);
            double clip = hist.clippedHighlightPct + hist.crushedShadowPct;

            small = Bitmap.createScaledBitmap(bmp, 9, 8, true);
            int[] sPx = new int[72];
            small.getPixels(sPx, 0, 9, 0, 0, 9, 8);
            int[] sGray = new int[72];
            for (int i = 0; i < 72; i++) {
                int p = sPx[i];
                sGray[i] = (((p >> 16) & 0xFF) * 77 + ((p >> 8) & 0xFF) * 150 + (p & 0xFF) * 29) >> 8;
            }
            long dHash = PhotosPerceptualHygieneEngine.computeDHash64(sGray);
            return new BurstShot(uri, name, sizeBytes, epochMs, dHash, sharp, clip);
        } catch (Throwable ignored) {
            return null;
        } finally {
            if (small != null && !small.isRecycled()) small.recycle();
            if (bmp != null && !bmp.isRecycled()) bmp.recycle();
        }
    }

    private static byte[] readHead(ContentResolver cr, Uri uri, int maxBytes) {
        try (InputStream in = cr.openInputStream(uri);
             ByteArrayOutputStream bos = new ByteArrayOutputStream(Math.min(maxBytes, 32768))) {
            if (in == null) return null;
            byte[] buf = new byte[16384];
            int total = 0;
            int n;
            while (total < maxBytes && (n = in.read(buf, 0, Math.min(buf.length, maxBytes - total))) != -1) {
                if (n == 0) continue;
                bos.write(buf, 0, n);
                total += n;
            }
            return bos.toByteArray();
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String escapeXml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&apos;");
    }
}
