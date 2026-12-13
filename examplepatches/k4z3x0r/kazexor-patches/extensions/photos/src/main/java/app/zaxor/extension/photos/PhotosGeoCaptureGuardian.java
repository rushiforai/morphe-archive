/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosGeoCaptureGuardian.java
// Java / Android API 26+ / Auto-Save Capture Location Guardian, Live GPS + Geocoder Resolver,
// API 30+ In-Place MediaStore Batch Stamping & Universal Multi-Format Studio (JPG/MP4/GIF/PNG/WebP)

package app.zaxor.extension.photos;

import android.Manifest;
import android.app.Activity;
import android.app.PendingIntent;
import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.Context;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationManager;
import android.media.MediaMetadataRetriever;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Build;
import android.os.ParcelFileDescriptor;
import android.os.SystemClock;
import android.provider.MediaStore;
import android.provider.OpenableColumns;
import android.widget.Toast;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * End-to-end "Capture Location Guardian" ("Chụp ở đâu lưu hết thông tin ở đó") coordinating:
 * <ul>
 *   <li><b>4-Tier Capture Location Resolution:</b> Live Android {@link LocationManager} +
 *       {@link Geocoder} reverse-geocoded address -> Temporal MediaStore Camera Neighbor GPS
 *       inheritance (±30 min window) -> User's Active Place Pin -> Real Unspoofed Camera Hardware
 *       ({@code Build.MANUFACTURER}/{@code Build.MODEL}) + Capture Date/Timezone.</li>
 *   <li><b>Background Auto-Geo Guardian:</b> Debounced scan on app resume refreshes the live GPS
 *       cache, auto-stamps directly writable recent media in-place, and tracks cross-app missing-GPS
 *       items for 1-tap official Android API 30+ {@code MediaStore.createWriteRequest} in-place
 *       stamping (zero duplicates, zero invasive permissions).</li>
 *   <li><b>Universal Multi-Format Stamping &amp; Inspection:</b> Losslessly tags &amp; inspects
 *       <b>JPEG, MP4/MOV/M4V/3GP (streaming for 4K HDR), Animated GIF89a, PNG, and WebP</b> via
 *       {@link PhotosUniversalMetadataEngine} so Google Photos Cloud recognizes address, map pin,
 *       date, and original camera seamlessly.</li>
 * </ul>
 */
@SuppressWarnings("unused")
public final class PhotosGeoCaptureGuardian {

    public static final int REQ_PICK_UNIVERSAL_GEO_INSPECT = 7432;
    public static final int REQ_MEDIA_WRITE_GEO = 7433;
    public static final int REQ_PERM_LOCATION = 7434;

    private static final long RESUME_DEBOUNCE_MS = 90_000L;
    private static final long LIVE_FIX_FRESH_MS = 30 * 60_000L;
    private static final long CACHED_FIX_FRESH_MS = 2 * 60 * 60_000L;
    private static final long NEIGHBOR_WINDOW_MS = 30 * 60_000L;
    private static final long RECENT_SCAN_WINDOW_MS = 48 * 60 * 60_000L;
    private static final int MAX_IN_MEMORY_MEDIA_BYTES = 32 * 1024 * 1024;
    private static final int MAX_BATCH_STAMP = 40;

    private static final AtomicLong LAST_RESUME_SCAN_ELAPSED = new AtomicLong(0L);
    private static final AtomicBoolean BG_SCAN_BUSY = new AtomicBoolean(false);
    private static final AtomicInteger LAST_MISSING_GEO_COUNT = new AtomicInteger(0);

    private static volatile List<PendingStampItem> pendingInPlaceBatch = new ArrayList<>();
    private static volatile PhotosUniversalMetadataEngine.CaptureGeoMetadata pendingInPlaceMeta;

    public static final class ResolvedPlace {
        public final double latitude;
        public final double longitude;
        public final boolean hasAltitude;
        public final double altitudeMeters;
        public final String placeName;
        public final String city;
        public final String state;
        public final String country;
        public final String countryCode;
        public final long resolvedEpochMs;
        public final String sourceTag;

        public ResolvedPlace(double latitude, double longitude, boolean hasAltitude, double altitudeMeters,
                String placeName, String city, String state, String country, String countryCode,
                long resolvedEpochMs, String sourceTag) {
            this.latitude = latitude;
            this.longitude = longitude;
            this.hasAltitude = hasAltitude;
            this.altitudeMeters = altitudeMeters;
            this.placeName = placeName != null ? placeName.trim() : "";
            this.city = city != null ? city.trim() : "";
            this.state = state != null ? state.trim() : "";
            this.country = country != null ? country.trim() : "";
            this.countryCode = countryCode != null ? countryCode.trim().toUpperCase(Locale.ROOT) : "";
            this.resolvedEpochMs = resolvedEpochMs;
            this.sourceTag = sourceTag != null ? sourceTag : "unknown";
        }

        public boolean isValid() {
            return !Double.isNaN(latitude) && !Double.isNaN(longitude)
                    && Math.abs(latitude) <= 90.0 && Math.abs(longitude) <= 180.0
                    && (Math.abs(latitude) > 1e-6 || Math.abs(longitude) > 1e-6);
        }

        public String summaryLine() {
            StringBuilder sb = new StringBuilder();
            if (!placeName.isEmpty()) {
                sb.append(placeName);
            } else if (!city.isEmpty()) {
                sb.append(city);
                if (!country.isEmpty()) sb.append(", ").append(country);
            } else {
                sb.append(String.format(Locale.US, "%.5f, %.5f", latitude, longitude));
            }
            return sb.toString();
        }
    }

    public static final class PendingStampItem {
        public final Uri uri;
        public final String displayName;
        public final String mimeType;
        public final boolean isVideo;
        public final long dateTakenMs;
        public final String format;

        public PendingStampItem(Uri uri, String displayName, String mimeType, boolean isVideo,
                long dateTakenMs, String format) {
            this.uri = uri;
            this.displayName = displayName != null ? displayName : "media";
            this.mimeType = mimeType != null ? mimeType : "";
            this.isVideo = isVideo;
            this.dateTakenMs = dateTakenMs;
            this.format = format != null ? format : PhotosUniversalMetadataEngine.FMT_UNKNOWN;
        }
    }

    private PhotosGeoCaptureGuardian() {
    }

    // -------------------------------------------------------------------------
    // 1. Real Unspoofed Device Hardware & Live GPS + Reverse Geocoder
    // -------------------------------------------------------------------------

    /**
     * Returns real unspoofed camera manufacturer (because {@code Lapp/zaxor/extension/} is strictly
     * excluded from Pixel XL backup spoofing by {@code PhotosPatchKernel}).
     */
    public static String getRealDeviceMake() {
        String m = Build.MANUFACTURER != null ? Build.MANUFACTURER.trim() : "";
        return m.isEmpty() ? "Android" : m;
    }

    /** Returns real unspoofed phone model (e.g. {@code 22081212G}) for authentic EXIF/MP4 tags. */
    public static String getRealDeviceModel() {
        String m = Build.MODEL != null ? Build.MODEL.trim() : "";
        return m.isEmpty() ? "Camera" : m;
    }

    public static boolean hasLocationPermission(Context ctx) {
        if (ctx == null) return false;
        try {
            return ctx.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                    || ctx.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static int getLastMissingGeoCount() {
        return LAST_MISSING_GEO_COUNT.get();
    }

    /**
     * Queries Android's {@link LocationManager} across Fused (API 31+), GPS, Network, and Passive
     * providers without throwing if location permission has not yet been granted, picking the
     * freshest/most accurate fix, reverse-geocoding via {@link Geocoder}, and caching locally.
     */
    @SuppressWarnings("MissingPermission")
    public static ResolvedPlace captureLiveLocationAndAddress(Context ctx) {
        if (ctx == null || !hasLocationPermission(ctx)) return null;
        try {
            LocationManager lm = (LocationManager) ctx.getSystemService(Context.LOCATION_SERVICE);
            if (lm == null) return null;
            Location best = null;
            String[] providers = {
                    "fused",
                    LocationManager.NETWORK_PROVIDER,
                    LocationManager.GPS_PROVIDER,
                    LocationManager.PASSIVE_PROVIDER
            };
            for (String p : providers) {
                try {
                    Location loc = lm.getLastKnownLocation(p);
                    if (loc == null) continue;
                    if (Math.abs(loc.getLatitude()) < 1e-6 && Math.abs(loc.getLongitude()) < 1e-6) continue;
                    if (best == null || isBetterLocation(loc, best)) {
                        best = loc;
                    }
                } catch (Throwable ignored) {
                }
            }
            if (best == null) return null;

            double lat = best.getLatitude();
            double lon = best.getLongitude();
            boolean hasAlt = best.hasAltitude() && !Double.isNaN(best.getAltitude());
            double alt = hasAlt ? best.getAltitude() : 0.0;
            long fixTime = best.getTime() > 946684800000L ? best.getTime() : System.currentTimeMillis();

            ResolvedPlace place = reverseGeocodeOfflineSafe(ctx, lat, lon, hasAlt, alt, fixTime, "live_gps");
            saveCachedLivePlace(place);
            return place;
        } catch (Throwable e) {
            PhotosLogger.warn("Live GPS lookup failed", e);
            return null;
        }
    }

    private static boolean isBetterLocation(Location cand, Location current) {
        long candElapsed = cand.getElapsedRealtimeNanos();
        long curElapsed = current.getElapsedRealtimeNanos();
        if (candElapsed > 0L && curElapsed > 0L) {
            long ageDeltaMs = (candElapsed - curElapsed) / 1_000_000L;
            if (ageDeltaMs > 2 * 60_000L) return true;
            if (ageDeltaMs < -2 * 60_000L) return false;
        }
        long delta = cand.getTime() - current.getTime();
        if (delta > 2 * 60_000L) return true;
        if (delta < -2 * 60_000L) return false;
        float accDelta = cand.getAccuracy() - current.getAccuracy();
        if (accDelta < -15f) return true;
        return delta > 0 && accDelta <= 30f;
    }

    @SuppressWarnings("deprecation")
    public static ResolvedPlace reverseGeocodeOfflineSafe(
            Context ctx, double lat, double lon, boolean hasAlt, double alt, long epochMs, String sourceTag) {
        String placeName = "";
        String city = "";
        String state = "";
        String country = "";
        String cc = "";
        if (ctx != null && Geocoder.isPresent()) {
            try {
                Geocoder geo = new Geocoder(ctx, Locale.getDefault());
                List<Address> list = geo.getFromLocation(lat, lon, 1);
                if (list != null && !list.isEmpty()) {
                    Address a = list.get(0);
                    String subLoc = safeStr(a.getSubLocality());
                    String locality = safeStr(a.getLocality());
                    String subAdmin = safeStr(a.getSubAdminArea());
                    String admin = safeStr(a.getAdminArea());
                    String thoroughfare = safeStr(a.getThoroughfare());
                    country = safeStr(a.getCountryName());
                    cc = safeStr(a.getCountryCode());
                    state = !admin.isEmpty() ? admin : subAdmin;
                    city = !locality.isEmpty() ? locality : (!subAdmin.isEmpty() ? subAdmin : admin);

                    List<String> parts = new ArrayList<>(4);
                    if (!thoroughfare.isEmpty()) parts.add(thoroughfare);
                    if (!subLoc.isEmpty() && !parts.contains(subLoc)) parts.add(subLoc);
                    if (!city.isEmpty() && !parts.contains(city)) parts.add(city);
                    if (!state.isEmpty() && !state.equalsIgnoreCase(city) && !parts.contains(state)) parts.add(state);
                    if (!country.isEmpty() && !parts.contains(country)) parts.add(country);
                    if (!parts.isEmpty()) {
                        placeName = joinWithComma(parts);
                    } else if (a.getMaxAddressLineIndex() >= 0) {
                        placeName = safeStr(a.getAddressLine(0));
                    }
                }
            } catch (Throwable ignored) {
                // Offline or geocoder unavailable: still return valid lat/lon cleanly
            }
        }
        return new ResolvedPlace(lat, lon, hasAlt, alt, placeName, city, state, country, cc, epochMs, sourceTag);
    }

    public static String serializeResolvedPlaceJson(ResolvedPlace p) {
        if (p == null || !p.isValid()) return "";
        try {
            JSONObject o = new JSONObject();
            o.put("lat", p.latitude);
            o.put("lon", p.longitude);
            o.put("hasAlt", p.hasAltitude);
            o.put("alt", p.altitudeMeters);
            o.put("place", p.placeName);
            o.put("city", p.city);
            o.put("state", p.state);
            o.put("country", p.country);
            o.put("cc", p.countryCode);
            o.put("ts", p.resolvedEpochMs);
            o.put("src", p.sourceTag);
            return o.toString();
        } catch (Throwable ignored) {
            return "";
        }
    }

    public static ResolvedPlace parseResolvedPlaceJson(String raw) {
        if (raw == null || raw.trim().isEmpty()) return null;
        try {
            JSONObject o = new JSONObject(raw);
            double lat = o.optDouble("lat", Double.NaN);
            double lon = o.optDouble("lon", Double.NaN);
            ResolvedPlace p = new ResolvedPlace(
                    lat, lon,
                    o.optBoolean("hasAlt", false),
                    o.optDouble("alt", 0.0),
                    o.optString("place", ""),
                    o.optString("city", ""),
                    o.optString("state", ""),
                    o.optString("country", ""),
                    o.optString("cc", ""),
                    o.optLong("ts", 0L),
                    o.optString("src", "cache")
            );
            return p.isValid() ? p : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void saveCachedLivePlace(ResolvedPlace p) {
        String json = serializeResolvedPlaceJson(p);
        if (!json.isEmpty()) {
            PhotosSettings.setGeoLastLiveJson(json);
        }
    }

    public static ResolvedPlace getPinnedPlace() {
        String latStr = PhotosSettings.getGeoPinLat();
        String lonStr = PhotosSettings.getGeoPinLon();
        if (latStr == null || latStr.isEmpty() || lonStr == null || lonStr.isEmpty()) return null;
        try {
            double lat = Double.parseDouble(latStr);
            double lon = Double.parseDouble(lonStr);
            String label = PhotosSettings.getGeoPinPlace();
            ResolvedPlace p = new ResolvedPlace(lat, lon, false, 0.0,
                    label, label, "", "", "", System.currentTimeMillis(), "pinned");
            return p.isValid() ? p : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    /**
     * 4-Tier Capture Metadata Resolver:
     * <ol>
     *   <li>Live device GPS (if fresh within 30 min) or cached live GPS (within 2 hours)</li>
     *   <li>Temporal Camera Neighbor EXIF/MP4 GPS captured within ±30 min of {@code captureEpochMs}</li>
     *   <li>User's Saved Active Place Pin</li>
     *   <li>Falls back to {@code null} if no valid coordinate source exists</li>
     * </ol>
     */
    public static PhotosUniversalMetadataEngine.CaptureGeoMetadata resolveBestCaptureMetadata(
            Context ctx, long captureEpochMs) {
        long ts = captureEpochMs > 946684800000L ? captureEpochMs : System.currentTimeMillis();
        long now = System.currentTimeMillis();

        // Tier 1a: Live GPS
        ResolvedPlace chosen = captureLiveLocationAndAddress(ctx);
        if (chosen != null && Math.abs(now - chosen.resolvedEpochMs) > LIVE_FIX_FRESH_MS) {
            // Keep as fallback if neighbor or pin is fresher
            ResolvedPlace staleLive = chosen;
            chosen = null;
            // Tier 2: Temporal neighbor camera photo/video within ±30 min
            ResolvedPlace neighbor = findTemporalNeighborPlace(ctx, ts, NEIGHBOR_WINDOW_MS);
            if (neighbor != null) {
                chosen = neighbor;
            } else {
                ResolvedPlace pin = getPinnedPlace();
                chosen = pin != null ? pin : staleLive;
            }
        }
        // Tier 1b: Recent cached live GPS
        if (chosen == null) {
            ResolvedPlace cached = parseResolvedPlaceJson(PhotosSettings.getGeoLastLiveJson());
            if (cached != null && Math.abs(now - cached.resolvedEpochMs) <= CACHED_FIX_FRESH_MS) {
                chosen = cached;
            }
        }
        // Tier 2: Temporal neighbor camera EXIF/MP4
        if (chosen == null && ctx != null) {
            chosen = findTemporalNeighborPlace(ctx, ts, NEIGHBOR_WINDOW_MS);
        }
        // Tier 3: User Saved Place Pin
        if (chosen == null) {
            chosen = getPinnedPlace();
        }
        // Tier 3b: Older cached live fix if available
        if (chosen == null) {
            chosen = parseResolvedPlaceJson(PhotosSettings.getGeoLastLiveJson());
        }
        if (chosen == null || !chosen.isValid()) return null;

        return toCaptureMeta(chosen, ts);
    }

    public static PhotosUniversalMetadataEngine.CaptureGeoMetadata toCaptureMeta(ResolvedPlace p, long captureEpochMs) {
        long ts = captureEpochMs > 946684800000L ? captureEpochMs : System.currentTimeMillis();
        return new PhotosUniversalMetadataEngine.CaptureGeoMetadata(
                p.latitude, p.longitude, p.hasAltitude, p.altitudeMeters,
                ts, PhotosUniversalMetadataEngine.currentLocalTzOffset(ts),
                getRealDeviceMake(), getRealDeviceModel(),
                p.placeName, p.city, p.state, p.country, p.countryCode
        );
    }

    /**
     * Searches recent MediaStore camera JPEGs within {@code ±windowMs} of {@code targetEpochMs}
     * to inherit the exact shoot location automatically when a sibling video, GIF, or screenshot
     * lacks embedded GPS.
     */
    private static ResolvedPlace findTemporalNeighborPlace(Context ctx, long targetEpochMs, long windowMs) {
        if (ctx == null) return null;
        ContentResolver cr = ctx.getContentResolver();
        if (cr == null) return null;
        String[] proj = {
                MediaStore.Images.Media._ID,
                MediaStore.Images.Media.DATE_TAKEN,
                MediaStore.Images.Media.DATE_MODIFIED
        };
        long minMs = targetEpochMs - windowMs;
        long maxMs = targetEpochMs + windowMs;
        try (Cursor c = cr.query(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                proj,
                MediaStore.Images.Media.MIME_TYPE + "=?",
                new String[]{"image/jpeg"},
                MediaStore.Images.Media.DATE_MODIFIED + " DESC"
        )) {
            if (c == null) return null;
            int idCol = c.getColumnIndex(MediaStore.Images.Media._ID);
            int takenCol = c.getColumnIndex(MediaStore.Images.Media.DATE_TAKEN);
            int modCol = c.getColumnIndex(MediaStore.Images.Media.DATE_MODIFIED);
            int scanned = 0;
            PhotosTakeoutAndGpsEngine.GpsCoord bestCoord = null;
            long bestDiff = Long.MAX_VALUE;
            while (c.moveToNext() && scanned < 45) {
                if (idCol < 0) break;
                scanned++;
                long taken = takenCol >= 0 ? c.getLong(takenCol) : 0L;
                long mod = modCol >= 0 ? c.getLong(modCol) * 1000L : 0L;
                long itemTs = taken > 946684800000L ? taken : mod;
                if (itemTs < minMs || itemTs > maxMs) continue;
                long diff = Math.abs(itemTs - targetEpochMs);
                if (diff >= bestDiff) continue;

                Uri u = ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, c.getLong(idCol));
                byte[] head = readBoundedHead(cr, u, 128 * 1024);
                PhotosTakeoutAndGpsEngine.GpsCoord coord = PhotosTakeoutAndGpsEngine.extractGpsCoordinates(head);
                if (coord != null) {
                    bestCoord = coord;
                    bestDiff = diff;
                    if (diff < 60_000L) break; // Within 1 minute — exact match!
                }
            }
            if (bestCoord != null) {
                return reverseGeocodeOfflineSafe(ctx, bestCoord.latitude, bestCoord.longitude,
                        false, 0.0, targetEpochMs, "neighbor_camera");
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    // -------------------------------------------------------------------------
    // 2. Background Auto-Geo Guardian (Triggered on HomeActivity Resume)
    // -------------------------------------------------------------------------

    /**
     * Debounced background hook invoked from {@link PhotosRuntime} when the app resumes.
     * Refreshes the live GPS cache, silently auto-stamps any directly writable recent media
     * missing GPS (e.g. Photos X0R exports), and updates the pending cross-app missing-GPS counter.
     */
    public static void onAppResumed(Activity activity) {
        if (activity == null || !PhotosSettings.isGeoAutoStampEnabled()) return;
        if (PhotosSettings.isMasterPaused() || PhotosLogger.isSafeModeActive()) return;
        long now = SystemClock.elapsedRealtime();
        long prev = LAST_RESUME_SCAN_ELAPSED.get();
        if (prev > 0L && (now - prev) < RESUME_DEBOUNCE_MS) return;
        if (!LAST_RESUME_SCAN_ELAPSED.compareAndSet(prev, now)) return;
        if (!BG_SCAN_BUSY.compareAndSet(false, true)) return;

        final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
        Thread worker = new Thread(() -> {
            try {
                PhotosUniversalMetadataEngine.CaptureGeoMetadata liveMeta =
                        resolveBestCaptureMetadata(appCtx, System.currentTimeMillis());
                List<PendingStampItem> missing = scanRecentUngeotaggedMedia(appCtx, RECENT_SCAN_WINDOW_MS, MAX_BATCH_STAMP);
                int stillMissing = 0;
                int autoStamped = 0;
                for (PendingStampItem item : missing) {
                    PhotosUniversalMetadataEngine.CaptureGeoMetadata itemMeta =
                            liveMeta != null ? withTimestamp(liveMeta, item.dateTakenMs) : null;
                    if (itemMeta != null && tryDirectInPlaceStamp(appCtx, item, itemMeta)) {
                        autoStamped++;
                    } else {
                        stillMissing++;
                    }
                }
                LAST_MISSING_GEO_COUNT.set(stillMissing);
                if (autoStamped > 0) {
                    PhotosHooks.recordHit("auto_geo_guardian_stamped");
                }
            } catch (Throwable e) {
                PhotosLogger.warn("Auto-Geo Guardian background scan skipped", e);
            } finally {
                BG_SCAN_BUSY.set(false);
            }
        }, "PhotosX0R-AutoGeo");
        worker.setDaemon(true);
        worker.start();
    }

    private static PhotosUniversalMetadataEngine.CaptureGeoMetadata withTimestamp(
            PhotosUniversalMetadataEngine.CaptureGeoMetadata base, long epochMs) {
        long ts = epochMs > 946684800000L ? epochMs : base.captureEpochMs;
        return new PhotosUniversalMetadataEngine.CaptureGeoMetadata(
                base.latitude, base.longitude, base.hasAltitude, base.altitudeMeters,
                ts, PhotosUniversalMetadataEngine.currentLocalTzOffset(ts),
                base.cameraMake, base.cameraModel,
                base.placeName, base.city, base.state, base.country, base.countryCode
        );
    }

    // -------------------------------------------------------------------------
    // 2B. Real-Time Upload-Stream Geo Interceptor (Zero-Tap Auto-Backup Hook)
    // -------------------------------------------------------------------------

    private static final String UPLOAD_GEO_CACHE_DIR = "photos_x0r_geo_upload";
    private static final long UPLOAD_RECENT_LIVE_WINDOW_MS = 2 * 60 * 60_000L; // 2 hours
    private static final int MAX_UPLOAD_CACHE_FILES = 10;
    private static final long MAX_UPLOAD_CACHE_BYTES = 128L * 1024L * 1024L;

    /**
     * Bytecode hook invoked inside Google Photos's cloud Uploader constructor BEFORE payload length,
     * SHA-1, and CRC-32C are computed.
     * <ul>
     *   <li>100% fail-open: returns original {@code uploadUri} on any error or when disabled.</li>
     *   <li>Never touches files that already contain genuine embedded GPS coordinates.</li>
     *   <li>When a newly captured photo/video/PNG/WebP is missing GPS (e.g., Xiaomi/stock camera
     *       snapped before GPS lock, screen recording, screenshot), automatically injects the
     *       phone's real live GPS + reverse-geocoded address + authentic camera hardware into a
     *       cached upload file so Google Photos Cloud recognizes the real address &amp; map pin
     *       with zero prompts and zero Scoped Storage write dialogs.</li>
     *   <li>Never stamps current location onto old unrelated files (&gt;2h without a temporal
     *       neighbor or explicit user pin).</li>
     * </ul>
     */
    public static Uri prepareGeoStampedUploadUri(Context ctx, Uri uploadUri) {
        if (ctx == null || uploadUri == null) return uploadUri;
        try {
            PhotosSettings.init(ctx);
            if (!PhotosSettings.isGeoAutoStampEnabled()) return uploadUri;
            if (PhotosSettings.isMasterPaused() || PhotosLogger.isSafeModeActive()) return uploadUri;

            String scheme = uploadUri.getScheme();
            if (!"content".equalsIgnoreCase(scheme) && !"file".equalsIgnoreCase(scheme)) {
                return uploadUri;
            }
            String uriStr = uploadUri.toString();
            if (uriStr.contains(UPLOAD_GEO_CACHE_DIR)) {
                return uploadUri;
            }

            ContentResolver cr = ctx.getContentResolver();
            if (cr == null) return uploadUri;
            byte[] head = readBoundedHead(cr, uploadUri, 128 * 1024);
            if (head == null || head.length < 12) return uploadUri;
            String fmt = PhotosUniversalMetadataEngine.detectFormat(head);
            boolean isVideo = PhotosUniversalMetadataEngine.FMT_MP4.equals(fmt);
            boolean isSupportedImage = PhotosUniversalMetadataEngine.FMT_JPEG.equals(fmt)
                    || PhotosUniversalMetadataEngine.FMT_PNG.equals(fmt)
                    || PhotosUniversalMetadataEngine.FMT_WEBP.equals(fmt);
            if (!isVideo && !isSupportedImage) {
                return uploadUri;
            }

            // 1. If the file ALREADY has genuine embedded GPS, keep 100% untouched!
            PhotosUniversalMetadataEngine.ExtractedMetadata existing = inspectAnyUri(ctx, uploadUri);
            if (existing != null && existing.hasGps) {
                return uploadUri;
            }

            // 2. Determine authentic capture time & resolve ONLY genuine location (never fake!)
            long fileTs = queryDateTakenOrModifiedMs(ctx, uploadUri);
            if (existing != null && !existing.captureDate.isEmpty()) {
                long parsedTs = parseVideoDateEpochMs(existing.captureDate);
                if (parsedTs > 946684800000L) fileTs = parsedTs;
            }
            long now = System.currentTimeMillis();
            if (fileTs <= 946684800000L) fileTs = now;

            ResolvedPlace resolved = resolveAccurateUploadPlace(ctx, fileTs, now);
            if (resolved == null || !resolved.isValid()) {
                return uploadUri;
            }

            PhotosUniversalMetadataEngine.CaptureGeoMetadata meta = toCaptureMeta(resolved, fileTs);
            File cacheDir = new File(ctx.getCacheDir(), UPLOAD_GEO_CACHE_DIR);
            if (!cacheDir.exists() && !cacheDir.mkdirs()) return uploadUri;
            pruneUploadGeoCache(cacheDir);

            String hashKey = Integer.toHexString(uriStr.hashCode()) + "_" + (fileTs / 1000L);
            if (isVideo) {
                File tmpIn = new File(cacheDir, "in_" + hashKey + ".mp4");
                File outMp4 = new File(cacheDir, "geo_" + hashKey + ".mp4");
                try {
                    if (!copyUriToFile(cr, uploadUri, tmpIn)) return uploadUri;
                    if (!PhotosUniversalMetadataEngine.injectMp4MetadataFileLossless(tmpIn, outMp4, meta)) {
                        deleteQuiet(outMp4);
                        return uploadUri;
                    }
                    if (!outMp4.isFile() || outMp4.length() <= 0L) return uploadUri;
                    PhotosHooks.recordHit("upload_geo_auto_stamped");
                    PhotosLogger.info("Auto-Geo Upload Interceptor stamped MP4 (src=" + resolved.sourceTag + ")");
                    return Uri.fromFile(outMp4);
                } finally {
                    deleteQuiet(tmpIn);
                }
            } else {
                byte[] origBytes = readBoundedHead(cr, uploadUri, MAX_IN_MEMORY_MEDIA_BYTES);
                if (origBytes == null || origBytes.length < 12) return uploadUri;
                byte[] stamped = PhotosUniversalMetadataEngine.injectMetadataLossless(origBytes, meta);
                if (stamped == null || stamped.length < 12) return uploadUri;
                String ext = PhotosUniversalMetadataEngine.FMT_PNG.equals(fmt) ? ".png"
                        : (PhotosUniversalMetadataEngine.FMT_WEBP.equals(fmt) ? ".webp" : ".jpg");
                File outImg = new File(cacheDir, "geo_" + hashKey + ext);
                try (FileOutputStream fos = new FileOutputStream(outImg)) {
                    fos.write(stamped);
                    fos.flush();
                }
                if (!outImg.isFile() || outImg.length() <= 0L) return uploadUri;
                PhotosHooks.recordHit("upload_geo_auto_stamped");
                PhotosLogger.info("Auto-Geo Upload Interceptor stamped " + fmt + " (src=" + resolved.sourceTag + ")");
                return Uri.fromFile(outImg);
            }
        } catch (Throwable e) {
            PhotosLogger.warn("Auto-Geo upload intercept skipped (fail-open)", e);
            return uploadUri;
        }
    }

    /**
     * Strict location resolver for automatic uploads: never stamps current city onto old unrelated
     * media; prefers fresh live device GPS for recently captured items (&lt;= 2h), temporal camera
     * neighbor GPS (±30 min) for older items shot alongside a geotagged camera photo, and user's
     * explicit Place Pin only if explicitly pinned.
     */
    private static ResolvedPlace resolveAccurateUploadPlace(Context ctx, long fileEpochMs, long nowMs) {
        boolean isRecent = Math.abs(nowMs - fileEpochMs) <= UPLOAD_RECENT_LIVE_WINDOW_MS;
        if (isRecent) {
            ResolvedPlace live = captureLiveLocationAndAddress(ctx);
            if (live != null && live.isValid() && Math.abs(nowMs - live.resolvedEpochMs) <= UPLOAD_RECENT_LIVE_WINDOW_MS) {
                return live;
            }
            ResolvedPlace cached = parseResolvedPlaceJson(PhotosSettings.getGeoLastLiveJson());
            if (cached != null && cached.isValid() && Math.abs(nowMs - cached.resolvedEpochMs) <= UPLOAD_RECENT_LIVE_WINDOW_MS) {
                return cached;
            }
        }
        // Temporal neighbor camera EXIF within ±30 min of file's actual capture timestamp
        ResolvedPlace neighbor = findTemporalNeighborPlace(ctx, fileEpochMs, NEIGHBOR_WINDOW_MS);
        if (neighbor != null && neighbor.isValid()) {
            return neighbor;
        }
        // Explicit user Place Pin (only if user deliberately set one)
        return getPinnedPlace();
    }

    private static void pruneUploadGeoCache(File dir) {
        try {
            File[] files = dir.listFiles();
            if (files == null || files.length <= MAX_UPLOAD_CACHE_FILES) return;
            java.util.Arrays.sort(files, (a, b) -> Long.compare(b.lastModified(), a.lastModified()));
            long total = 0L;
            for (int i = 0; i < files.length; i++) {
                File f = files[i];
                if (i >= MAX_UPLOAD_CACHE_FILES || total > MAX_UPLOAD_CACHE_BYTES) {
                    deleteQuiet(f);
                } else {
                    total += f.length();
                }
            }
        } catch (Throwable ignored) {
        }
    }

    // -------------------------------------------------------------------------
    // 3. Universal Media Extraction & Stamping (JPG, MP4/MOV, GIF, PNG, WebP)
    // -------------------------------------------------------------------------

    /**
     * Reads metadata from ANY supported media URI (JPEG, MP4/MOV/M4V/3GP, GIF89a, PNG, WebP),
     * combining our pure-Java binary parser with Android's {@link MediaMetadataRetriever} for videos.
     */
    public static PhotosUniversalMetadataEngine.ExtractedMetadata inspectAnyUri(Context ctx, Uri uri) {
        if (ctx == null || uri == null) {
            return new PhotosUniversalMetadataEngine.ExtractedMetadata(
                    PhotosUniversalMetadataEngine.FMT_UNKNOWN, false, 0, 0, "", "", "", "", false, false);
        }
        ContentResolver cr = ctx.getContentResolver();
        String mime = safeStr(cr.getType(uri)).toLowerCase(Locale.ROOT);
        String name = queryDisplayName(ctx, uri).toLowerCase(Locale.ROOT);

        // Quick header sniff to choose streaming MP4 inspection vs full binary inspection
        byte[] head = readBoundedHead(cr, uri, 64 * 1024);
        String fmt = PhotosUniversalMetadataEngine.detectFormat(head);
        if (PhotosUniversalMetadataEngine.FMT_MP4.equals(fmt)
                || mime.startsWith("video/")
                || name.endsWith(".mp4") || name.endsWith(".mov") || name.endsWith(".m4v") || name.endsWith(".3gp")) {
            return inspectVideoUri(ctx, uri);
        }

        // Images (JPG / GIF / PNG / WebP)
        byte[] full = readBoundedHead(cr, uri, MAX_IN_MEMORY_MEDIA_BYTES);
        if (full == null || full.length < 12) {
            return new PhotosUniversalMetadataEngine.ExtractedMetadata(
                    PhotosUniversalMetadataEngine.FMT_UNKNOWN, false, 0, 0, "", "", "", "", false, false);
        }
        return PhotosUniversalMetadataEngine.extractMetadata(full);
    }

    private static PhotosUniversalMetadataEngine.ExtractedMetadata inspectVideoUri(Context ctx, Uri uri) {
        boolean hasGps = false;
        double lat = 0.0;
        double lon = 0.0;
        String date = "";
        String make = "";
        String model = "";
        String place = "";
        boolean hasAtom = false;

        // 1. Android MediaMetadataRetriever (handles multi-GB files without loading into RAM)
        MediaMetadataRetriever mmr = new MediaMetadataRetriever();
        try {
            mmr.setDataSource(ctx, uri);
            String loc = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_LOCATION);
            if (loc != null && !loc.trim().isEmpty()) {
                PhotosTakeoutAndGpsEngine.GpsCoord c = PhotosUniversalMetadataEngine.parseIso6709(loc);
                if (c != null) {
                    hasGps = true;
                    lat = c.latitude;
                    lon = c.longitude;
                    hasAtom = true;
                }
            }
            String d = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DATE);
            if (d != null && !d.trim().isEmpty()) {
                date = d.trim();
            }
        } catch (Throwable ignored) {
        } finally {
            try {
                mmr.release();
            } catch (Throwable ignored) {
            }
        }

        // 2. If file <= 32 MB, also parse QuickTime meta/keys+ilst + ©mak/©mod/location.name
        try {
            long len = queryFileSize(ctx, uri);
            if (len > 0 && len <= MAX_IN_MEMORY_MEDIA_BYTES) {
                byte[] full = readBoundedHead(ctx.getContentResolver(), uri, MAX_IN_MEMORY_MEDIA_BYTES);
                if (full != null) {
                    PhotosUniversalMetadataEngine.ExtractedMetadata bin =
                            PhotosUniversalMetadataEngine.extractMetadata(full);
                    if (!hasGps && bin.hasGps) {
                        hasGps = true;
                        lat = bin.latitude;
                        lon = bin.longitude;
                    }
                    if (!bin.cameraMake.isEmpty()) make = bin.cameraMake;
                    if (!bin.cameraModel.isEmpty()) model = bin.cameraModel;
                    if (!bin.placeLabel.isEmpty()) place = bin.placeLabel;
                    if (date.isEmpty() && !bin.captureDate.isEmpty()) date = bin.captureDate;
                    if (bin.hasExifOrAtom) hasAtom = true;
                }
            }
        } catch (Throwable ignored) {
        }

        return new PhotosUniversalMetadataEngine.ExtractedMetadata(
                PhotosUniversalMetadataEngine.FMT_MP4, hasGps, lat, lon, date, make, model, place, hasAtom, false);
    }

    /**
     * Extracts {@link PhotosUniversalMetadataEngine.CaptureGeoMetadata} from a source video URI
     * (used by GIF Maker, Video Trimmer/Muter, Storyboard Sheet, and 4K Frame Grabber so exports
     * never lose their capture location or capture date).
     */
    public static PhotosUniversalMetadataEngine.CaptureGeoMetadata extractOrResolveVideoCaptureMeta(
            Context ctx, Uri videoUri) {
        if (ctx == null) return null;
        PhotosUniversalMetadataEngine.ExtractedMetadata ex =
                videoUri != null ? inspectVideoUri(ctx, videoUri) : null;
        long captureMs = parseVideoDateEpochMs(ex != null ? ex.captureDate : "");
        if (captureMs <= 0L && videoUri != null) {
            captureMs = queryDateTakenOrModifiedMs(ctx, videoUri);
        }
        if (captureMs <= 0L) captureMs = System.currentTimeMillis();

        if (ex != null && ex.hasGps) {
            ResolvedPlace place = reverseGeocodeOfflineSafe(ctx, ex.latitude, ex.longitude,
                    false, 0.0, captureMs, "source_video");
            String make = !ex.cameraMake.isEmpty() ? ex.cameraMake : getRealDeviceMake();
            String model = !ex.cameraModel.isEmpty() ? ex.cameraModel : getRealDeviceModel();
            String label = !ex.placeLabel.isEmpty() ? ex.placeLabel : place.placeName;
            return new PhotosUniversalMetadataEngine.CaptureGeoMetadata(
                    ex.latitude, ex.longitude, false, 0.0, captureMs,
                    PhotosUniversalMetadataEngine.currentLocalTzOffset(captureMs),
                    make, model, label, place.city, place.state, place.country, place.countryCode);
        }
        return resolveBestCaptureMetadata(ctx, captureMs);
    }

    /**
     * Scans recent local Photos, Videos, GIFs, PNGs, and WebPs within {@code windowMs} that are
     * missing embedded binary GPS coordinates.
     */
    public static List<PendingStampItem> scanRecentUngeotaggedMedia(Context ctx, long windowMs, int maxItems) {
        if (ctx == null) return Collections.emptyList();
        ContentResolver cr = ctx.getContentResolver();
        if (cr == null) return Collections.emptyList();

        List<PendingStampItem> missing = new ArrayList<>();
        long cutoffSec = (System.currentTimeMillis() - windowMs) / 1000L;

        // 1. Scan recent Images (JPEG, GIF, PNG, WebP)
        scanCollectionMissingGps(ctx, cr, MediaStore.Images.Media.EXTERNAL_CONTENT_URI, false, cutoffSec, maxItems, missing);
        // 2. Scan recent Videos (MP4, MOV, 3GP)
        if (missing.size() < maxItems) {
            scanCollectionMissingGps(ctx, cr, MediaStore.Video.Media.EXTERNAL_CONTENT_URI, true, cutoffSec, maxItems, missing);
        }
        return missing;
    }

    private static void scanCollectionMissingGps(
            Context ctx, ContentResolver cr, Uri collection, boolean isVideo,
            long cutoffSec, int maxItems, List<PendingStampItem> out) {
        String[] proj = {
                MediaStore.MediaColumns._ID,
                MediaStore.MediaColumns.DISPLAY_NAME,
                MediaStore.MediaColumns.MIME_TYPE,
                MediaStore.MediaColumns.DATE_MODIFIED
        };
        try (Cursor c = cr.query(
                collection,
                proj,
                MediaStore.MediaColumns.DATE_MODIFIED + ">=?",
                new String[]{String.valueOf(Math.max(0L, cutoffSec))},
                MediaStore.MediaColumns.DATE_MODIFIED + " DESC"
        )) {
            if (c == null) return;
            int idCol = c.getColumnIndex(MediaStore.MediaColumns._ID);
            int nameCol = c.getColumnIndex(MediaStore.MediaColumns.DISPLAY_NAME);
            int mimeCol = c.getColumnIndex(MediaStore.MediaColumns.MIME_TYPE);
            int modCol = c.getColumnIndex(MediaStore.MediaColumns.DATE_MODIFIED);
            int checked = 0;
            while (c.moveToNext() && checked < 50 && out.size() < maxItems) {
                if (idCol < 0) break;
                checked++;
                long id = c.getLong(idCol);
                String name = nameCol >= 0 ? safeStr(c.getString(nameCol)) : ("media_" + id);
                String mime = mimeCol >= 0 ? safeStr(c.getString(mimeCol)).toLowerCase(Locale.ROOT) : "";
                long modMs = modCol >= 0 ? c.getLong(modCol) * 1000L : System.currentTimeMillis();
                String lower = name.toLowerCase(Locale.ROOT);

                boolean supported = isVideo
                        ? (mime.contains("mp4") || mime.contains("quicktime") || mime.contains("3gpp")
                        || lower.endsWith(".mp4") || lower.endsWith(".mov") || lower.endsWith(".m4v") || lower.endsWith(".3gp"))
                        : (mime.equals("image/jpeg") || mime.equals("image/gif")
                        || mime.equals("image/png") || mime.equals("image/webp")
                        || lower.endsWith(".jpg") || lower.endsWith(".jpeg") || lower.endsWith(".gif")
                        || lower.endsWith(".png") || lower.endsWith(".webp"));
                if (!supported) continue;

                Uri uri = ContentUris.withAppendedId(collection, id);
                PhotosUniversalMetadataEngine.ExtractedMetadata ex = inspectAnyUri(ctx, uri);
                if (!ex.hasGps && !PhotosUniversalMetadataEngine.FMT_UNKNOWN.equals(ex.format)) {
                    out.add(new PendingStampItem(uri, name, mime, isVideo, modMs, ex.format));
                }
            }
        } catch (Throwable e) {
            PhotosLogger.warn("Recent ungeotagged media scan failed", e);
        }
    }

    /**
     * Attempts lossless in-place stamping onto an existing MediaStore {@link Uri}.
     * Succeeds immediately for app-owned files and for cross-app files after Android API 30+
     * {@code MediaStore.createWriteRequest} user approval.
     */
    public static boolean tryDirectInPlaceStamp(
            Context ctx, PendingStampItem item, PhotosUniversalMetadataEngine.CaptureGeoMetadata meta) {
        if (ctx == null || item == null || item.uri == null || meta == null || !meta.hasValidGps()) return false;
        ContentResolver cr = ctx.getContentResolver();
        if (cr == null) return false;

        if (item.isVideo || PhotosUniversalMetadataEngine.FMT_MP4.equals(item.format)) {
            File tmpIn = null;
            File tmpOut = null;
            try {
                tmpIn = new File(ctx.getCacheDir(), "geo_in_" + System.nanoTime() + ".mp4");
                tmpOut = new File(ctx.getCacheDir(), "geo_out_" + System.nanoTime() + ".mp4");
                if (!copyUriToFile(cr, item.uri, tmpIn)) return false;
                if (!PhotosUniversalMetadataEngine.injectMp4MetadataFileLossless(tmpIn, tmpOut, meta)) return false;
                if (!writeFileToMediaUri(cr, item.uri, tmpOut)) return false;
                touchMediaDateTaken(cr, item.uri, meta.captureEpochMs);
                return true;
            } catch (SecurityException se) {
                return false;
            } catch (Throwable e) {
                PhotosLogger.warn("In-place MP4 geo stamp failed", e);
                return false;
            } finally {
                deleteQuiet(tmpIn);
                deleteQuiet(tmpOut);
            }
        } else {
            try {
                byte[] orig = readBoundedHead(cr, item.uri, MAX_IN_MEMORY_MEDIA_BYTES);
                if (orig == null || orig.length < 12) return false;
                byte[] stamped = PhotosUniversalMetadataEngine.injectMetadataLossless(orig, meta);
                if (stamped == null || stamped.length < 12) return false;
                try (OutputStream out = cr.openOutputStream(item.uri, "wt")) {
                    if (out == null) return false;
                    out.write(stamped);
                    out.flush();
                }
                touchMediaDateTaken(cr, item.uri, meta.captureEpochMs);
                return true;
            } catch (SecurityException se) {
                return false;
            } catch (Throwable e) {
                PhotosLogger.warn("In-place image geo stamp failed", e);
                return false;
            }
        }
    }

    /**
     * Stamps ANY supported picked media URI (JPG, MP4/MOV/3GP, GIF, PNG, WebP) and saves the
     * stamped copy into Gallery ({@code Pictures/PhotosX0R} or {@code Movies/PhotosX0R}) with
     * preserved {@code DATE_TAKEN} and real device camera tags.
     */
    public static Uri stampAnyUriToGalleryCopy(
            Context ctx, Uri srcUri, PhotosUniversalMetadataEngine.CaptureGeoMetadata baseMeta) {
        if (ctx == null || srcUri == null || baseMeta == null || !baseMeta.hasValidGps()) return null;
        ContentResolver cr = ctx.getContentResolver();
        String origName = queryDisplayName(ctx, srcUri);
        String mime = safeStr(cr.getType(srcUri)).toLowerCase(Locale.ROOT);
        long dateTaken = queryDateTakenOrModifiedMs(ctx, srcUri);
        PhotosUniversalMetadataEngine.CaptureGeoMetadata meta =
                dateTaken > 946684800000L ? withTimestamp(baseMeta, dateTaken) : baseMeta;

        byte[] head = readBoundedHead(cr, srcUri, 64 * 1024);
        String fmt = PhotosUniversalMetadataEngine.detectFormat(head);
        boolean isVideo = PhotosUniversalMetadataEngine.FMT_MP4.equals(fmt) || mime.startsWith("video/");

        if (isVideo) {
            File tmpIn = null;
            File tmpOut = null;
            try {
                tmpIn = new File(ctx.getCacheDir(), "geo_copy_in_" + System.nanoTime() + ".mp4");
                tmpOut = new File(ctx.getCacheDir(), "geo_copy_out_" + System.nanoTime() + ".mp4");
                if (!copyUriToFile(cr, srcUri, tmpIn)) return null;
                if (!PhotosUniversalMetadataEngine.injectMp4MetadataFileLossless(tmpIn, tmpOut, meta)) return null;
                String outName = buildGeoCopyName(origName, ".mp4");
                return PhotosMotionPhotoEngine.saveFileToPublicMediaStore(
                        ctx, tmpOut, "video/mp4", outName, true, meta.captureEpochMs);
            } catch (Throwable e) {
                PhotosLogger.warn("Video geo copy stamp failed", e);
                return null;
            } finally {
                deleteQuiet(tmpIn);
                deleteQuiet(tmpOut);
            }
        } else {
            byte[] raw = readBoundedHead(cr, srcUri, MAX_IN_MEMORY_MEDIA_BYTES);
            if (raw == null) return null;
            String detected = PhotosUniversalMetadataEngine.detectFormat(raw);
            byte[] stamped = PhotosUniversalMetadataEngine.injectMetadataLossless(raw, meta);
            if (stamped == null) return null;

            String outMime;
            String ext;
            if (PhotosUniversalMetadataEngine.FMT_GIF.equals(detected)) {
                outMime = "image/gif";
                ext = ".gif";
            } else if (PhotosUniversalMetadataEngine.FMT_PNG.equals(detected)) {
                outMime = "image/png";
                ext = ".png";
            } else if (PhotosUniversalMetadataEngine.FMT_WEBP.equals(detected)) {
                outMime = "image/webp";
                ext = ".webp";
            } else {
                outMime = "image/jpeg";
                ext = ".jpg";
            }
            String outName = buildGeoCopyName(origName, ext);
            return PhotosMotionPhotoEngine.saveToPublicMediaStore(
                    ctx, stamped, outMime, outName, false, meta.captureEpochMs);
        }
    }

    // -------------------------------------------------------------------------
    // 4. Interactive Capture Location Studio UI ("Chụp ở đâu lưu đó")
    // -------------------------------------------------------------------------

    public static void openCaptureLocationStudio(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        boolean vi = PhotosI18n.isVietnamese();
        boolean autoOn = PhotosSettings.isGeoAutoStampEnabled();
        boolean preserveOn = PhotosSettings.isGeoPreserveOnExportEnabled();
        ResolvedPlace pin = getPinnedPlace();
        ResolvedPlace live = parseResolvedPlaceJson(PhotosSettings.getGeoLastLiveJson());
        int missingCnt = LAST_MISSING_GEO_COUNT.get();

        String activeLocLabel;
        if (live != null) {
            activeLocLabel = live.summaryLine() + (vi ? " (GPS thật)" : " (Live GPS)");
        } else if (pin != null) {
            activeLocLabel = pin.summaryLine() + (vi ? " (Ghim)" : " (Pinned)");
        } else {
            activeLocLabel = vi ? "Chưa khóa tọa độ — Bấm mục 3 để lấy GPS thật"
                    : "Not locked yet — Tap #3 for Live GPS";
        }

        String[] items = {
                PhotosI18n.t(
                        "1. Auto-Save Capture Location: " + (autoOn ? "ON" : "OFF"),
                        "1. Tự động lưu vị trí khi chụp: " + (autoOn ? "ĐANG BẬT" : "ĐANG TẮT")),
                PhotosI18n.t(
                        "2. Auto-Embed GPS on GIF / Video Trim / 4K Frame: " + (preserveOn ? "ON" : "OFF"),
                        "2. Tự giữ GPS & ngày khi xuất GIF / Cắt Video / Khung 4K: " + (preserveOn ? "BẬT" : "TẮT")),
                PhotosI18n.t(
                        "3. Capture Real Current GPS & Address Now",
                        "3. Lấy GPS thật & Địa chỉ hiện tại ngay lúc này"),
                PhotosI18n.t(
                        "4. Scan & Stamp Missing-GPS Media In-Place (" + missingCnt + " pending · JPG/MP4/GIF/PNG/WebP)",
                        "4. Quét & gắn vị trí TRỰC TIẾP cho Ảnh/Video/GIF thiếu GPS (" + missingCnt + " chờ xử lý)"),
                PhotosI18n.t(
                        "5. Tag Any Photos / Videos / GIFs / PNG / WebP (Live GPS / City / Custom)",
                        "5. Chọn bất kỳ Ảnh / Video / GIF / PNG / WebP -> Gắn vị trí & địa chỉ"),
                PhotosI18n.t(
                        "6. Copy Location From Any Photo / Video / GIF -> Batch Apply",
                        "6. Chép tọa độ từ 1 Ảnh/Video/GIF mẫu -> Gắn hàng loạt"),
                PhotosI18n.t(
                        "7. Inspect Binary Cloud-Ready Metadata (JPG / MP4 / GIF / PNG / WebP)",
                        "7. Soi chi tiết GPS, Ngày chụp & Chuẩn lên Google Photos Cloud")
        };

        PhotosAuroraModal.showActions(activity,
                PhotosI18n.t("Capture Location Studio (All Formats)", "Lưu Vị Trí Chụp (Ảnh · Video · GIF)"),
                activeLocLabel + "  •  " + getRealDeviceMake() + " " + getRealDeviceModel(),
                items, which -> {
                    if (which == 0) {
                        boolean next = !autoOn;
                        PhotosSettings.setGeoAutoStampEnabled(next);
                        Toast.makeText(activity,
                                next ? PhotosI18n.t("Auto-Save Capture Location enabled", "Đã BẬT Tự động lưu vị trí khi chụp")
                                        : PhotosI18n.t("Auto-Save Capture Location disabled", "Đã TẮT Tự động lưu vị trí"),
                                Toast.LENGTH_SHORT).show();
                        openCaptureLocationStudio(activity);
                    } else if (which == 1) {
                        boolean next = !preserveOn;
                        PhotosSettings.setGeoPreserveOnExportEnabled(next);
                        Toast.makeText(activity,
                                next ? PhotosI18n.t("GIF & Video exports will keep capture GPS/Date",
                                        "Xuất GIF / Cắt Video sẽ tự giữ GPS & ngày chụp")
                                        : PhotosI18n.t("Export GPS preservation paused",
                                        "Đã tạm tắt tự giữ GPS khi xuất"),
                                Toast.LENGTH_SHORT).show();
                        openCaptureLocationStudio(activity);
                    } else if (which == 2) {
                        captureAndShowLiveLocationAsync(activity);
                    } else if (which == 3) {
                        scanAndOfferInPlaceBatchStampAsync(activity);
                    } else if (which == 4) {
                        PhotosTakeoutAndGpsEngine.openUniversalBatchLocationPicker(activity);
                    } else if (which == 5 && activity instanceof PhotosSettingsActivity) {
                        ((PhotosSettingsActivity) activity).launchSafPickGpsTemplatePhoto();
                    } else if (which == 6 && activity instanceof PhotosSettingsActivity) {
                        ((PhotosSettingsActivity) activity).launchSafPickUniversalGeoInspect();
                    }
                });
    }

    public static void captureAndShowLiveLocationAsync(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (!hasLocationPermission(activity)) {
            try {
                activity.requestPermissions(new String[]{
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                }, REQ_PERM_LOCATION);
            } catch (Throwable e) {
                Toast.makeText(activity,
                        PhotosI18n.t("Grant Location permission in App Info to lock live GPS",
                                "Hãy cấp quyền Vị trí cho Photos Aurora trong Cài đặt để lấy GPS thật"),
                        Toast.LENGTH_LONG).show();
            }
            return;
        }
        final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
        Toast.makeText(activity,
                PhotosI18n.t("Locking live GPS & resolving address…", "Đang khóa GPS thật & tra cứu địa chỉ…"),
                Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            ResolvedPlace place = captureLiveLocationAndAddress(appCtx);
            activity.runOnUiThread(() -> {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                if (place == null || !place.isValid()) {
                    Toast.makeText(activity,
                            PhotosI18n.t("No GPS fix yet — ensure Location/GPS is enabled on phone",
                                    "Chưa nhận được tín hiệu GPS — hãy bật Vị trí trên điện thoại rồi thử lại"),
                            Toast.LENGTH_LONG).show();
                    return;
                }
                PhotosSettings.setGeoPin(place.latitude, place.longitude, place.summaryLine());
                PhotosHooks.recordHit("live_gps_address_locked");
                String body = PhotosI18n.t(
                        String.format(Locale.US,
                                "Coordinates: %.6f, %.6f\nAltitude: %s\nAddress: %s\nReal Camera: %s %s\n\nPinned as active capture location for Photos, Videos, GIFs, PNG & WebP.",
                                place.latitude, place.longitude,
                                place.hasAltitude ? String.format(Locale.US, "%.1f m", place.altitudeMeters) : "—",
                                place.placeName.isEmpty() ? "(Offline — coordinates saved)" : place.placeName,
                                getRealDeviceMake(), getRealDeviceModel()),
                        String.format(Locale.US,
                                "Tọa độ GPS: %.6f, %.6f\nĐộ cao: %s\nĐịa chỉ nhận diện: %s\nMáy ảnh gốc: %s %s\n\nĐã khóa làm vị trí chụp mặc định cho Ảnh, Video, GIF, PNG & WebP!",
                                place.latitude, place.longitude,
                                place.hasAltitude ? String.format(Locale.US, "%.1f m", place.altitudeMeters) : "—",
                                place.placeName.isEmpty() ? "(Ngoại tuyến — đã lưu tọa độ GPS)" : place.placeName,
                                getRealDeviceMake(), getRealDeviceModel()));
                PhotosAuroraModal.showMessage(activity,
                        PhotosI18n.t("Live Capture Location Locked", "Đã Khóa Vị Trí Chụp Thật"),
                        place.summaryLine(),
                        body, false,
                        PhotosI18n.t("Scan Missing Media", "Quét tệp thiếu GPS"),
                        () -> scanAndOfferInPlaceBatchStampAsync(activity),
                        PhotosI18n.t("Close", "Đóng"), null, null, null);
            });
        }, "PhotosX0R-LiveGps").start();
    }

    public static void scanAndOfferInPlaceBatchStampAsync(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
        Toast.makeText(activity,
                PhotosI18n.t("Scanning recent Photos, Videos, GIFs, PNG & WebP missing GPS…",
                        "Đang quét Ảnh, Video, GIF, PNG & WebP 48 giờ qua bị thiếu GPS…"),
                Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            PhotosUniversalMetadataEngine.CaptureGeoMetadata meta =
                    resolveBestCaptureMetadata(appCtx, System.currentTimeMillis());
            List<PendingStampItem> missing = scanRecentUngeotaggedMedia(appCtx, RECENT_SCAN_WINDOW_MS, MAX_BATCH_STAMP);
            LAST_MISSING_GEO_COUNT.set(missing.size());
            activity.runOnUiThread(() -> showMissingGeoScanDialog(activity, missing, meta));
        }, "PhotosX0R-GeoScan").start();
    }

    private static void showMissingGeoScanDialog(
            Activity activity,
            List<PendingStampItem> missing,
            PhotosUniversalMetadataEngine.CaptureGeoMetadata meta) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (missing.isEmpty()) {
            PhotosAuroraModal.showMessage(activity,
                    PhotosI18n.t("All Recent Media Have GPS", "Toàn bộ tệp gần đây đã có GPS"),
                    PhotosI18n.t("Photos · Videos · GIF · PNG · WebP", "Ảnh · Video · GIF · PNG · WebP"),
                    PhotosI18n.t("Every scanned media file from the last 48 hours already has embedded capture GPS ready for Google Photos Cloud.",
                            "Tất cả Ảnh, Video, GIF, PNG & WebP trong 48 giờ qua đều đã nhúng tọa độ GPS sẵn sàng nhận địa chỉ trên Google Photos Cloud!"),
                    false, PhotosI18n.t("Close", "Đóng"), null, null, null, null, null);
            return;
        }
        if (meta == null || !meta.hasValidGps()) {
            PhotosAuroraModal.showMessage(activity,
                    PhotosI18n.t(missing.size() + " Media Missing GPS", missing.size() + " tệp chưa có tọa độ GPS"),
                    PhotosI18n.t("Lock Live GPS or Pick a City first", "Cần lấy GPS thật hoặc chọn địa điểm trước"),
                    PhotosI18n.t("Found " + missing.size() + " recent files without GPS, but no live GPS or pinned place is active yet.",
                            "Phát hiện " + missing.size() + " tệp gần đây thiếu tọa độ GPS, nhưng chưa có tọa độ GPS thật hoặc điểm ghim."),
                    false,
                    PhotosI18n.t("Get Live GPS", "Lấy GPS thật"), () -> captureAndShowLiveLocationAsync(activity),
                    PhotosI18n.t("Pick City", "Chọn địa điểm"), () -> PhotosTakeoutAndGpsEngine.openUniversalBatchLocationPicker(activity),
                    PhotosI18n.t("Close", "Đóng"), null);
            return;
        }

        String[] labels = new String[missing.size()];
        boolean[] checked = new boolean[missing.size()];
        for (int i = 0; i < missing.size(); i++) {
            PendingStampItem it = missing.get(i);
            labels[i] = "[" + it.format + "] " + it.displayName;
            checked[i] = true;
        }
        String locDesc = !meta.placeName.isEmpty()
                ? meta.placeName
                : String.format(Locale.US, "%.4f, %.4f", meta.latitude, meta.longitude);

        PhotosAuroraModal.showMultiChoice(activity,
                PhotosI18n.t("Stamp " + missing.size() + " Files In-Place",
                        "Gắn vị trí TRỰC TIẾP (" + missing.size() + " tệp)"),
                PhotosI18n.t("Location: " + locDesc + " (zero duplicates on Android 11+)",
                        "Địa chỉ: " + locDesc + " (ghi trực tiếp vào file gốc, không nhân đôi)"),
                labels, checked,
                PhotosI18n.t("Stamp Now", "Gắn ngay"),
                selected -> {
                    List<PendingStampItem> chosen = new ArrayList<>();
                    List<Uri> uris = new ArrayList<>();
                    for (int i = 0; i < missing.size(); i++) {
                        if (selected[i]) {
                            chosen.add(missing.get(i));
                            uris.add(missing.get(i).uri);
                        }
                    }
                    if (chosen.isEmpty()) return;
                    pendingInPlaceBatch = chosen;
                    pendingInPlaceMeta = meta;
                    if (Build.VERSION.SDK_INT >= 30) {
                        if (!Api30GeoWriteHelper.launch(activity, uris)) {
                            applyPendingInPlaceStampAsync(activity, true);
                        }
                    } else {
                        applyPendingInPlaceStampAsync(activity, true);
                    }
                });
    }

    /** Called by {@link PhotosSettingsActivity} after API 30+ {@code MediaStore.createWriteRequest} succeeds. */
    public static void applyPendingInPlaceStampAsync(Activity activity, boolean fallbackToCopy) {
        final List<PendingStampItem> batch = pendingInPlaceBatch;
        final PhotosUniversalMetadataEngine.CaptureGeoMetadata baseMeta = pendingInPlaceMeta;
        pendingInPlaceBatch = new ArrayList<>();
        pendingInPlaceMeta = null;
        if (activity == null || batch == null || batch.isEmpty() || baseMeta == null) return;

        final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
        Toast.makeText(activity,
                PhotosI18n.t("Losslessly embedding capture GPS & metadata into " + batch.size() + " file(s)…",
                        "Đang ghi tọa độ GPS & thông tin chụp không suy hao cho " + batch.size() + " tệp…"),
                Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            int inPlaceOk = 0;
            int copyOk = 0;
            for (PendingStampItem item : batch) {
                PhotosUniversalMetadataEngine.CaptureGeoMetadata m = withTimestamp(baseMeta, item.dateTakenMs);
                if (tryDirectInPlaceStamp(appCtx, item, m)) {
                    inPlaceOk++;
                } else if (fallbackToCopy && stampAnyUriToGalleryCopy(appCtx, item.uri, m) != null) {
                    copyOk++;
                }
            }
            int totalOk = inPlaceOk + copyOk;
            LAST_MISSING_GEO_COUNT.set(Math.max(0, LAST_MISSING_GEO_COUNT.get() - totalOk));
            PhotosHooks.recordHit("universal_geo_batch_stamped");
            final int fInPlace = inPlaceOk;
            final int fCopy = copyOk;
            activity.runOnUiThread(() -> {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                String msg = fCopy == 0
                        ? PhotosI18n.t("Stamped " + fInPlace + " file(s) IN-PLACE (ready for Google Photos Cloud!)",
                        "Đã gắn vị trí TRỰC TIẾP cho " + fInPlace + " tệp (sẵn sàng lên Google Photos Cloud!)")
                        : PhotosI18n.t("Stamped " + fInPlace + " in-place + " + fCopy + " copies in PhotosX0R",
                        "Đã gắn " + fInPlace + " tệp trực tiếp + " + fCopy + " bản sao trong PhotosX0R");
                Toast.makeText(activity, msg, Toast.LENGTH_LONG).show();
            });
        }, "PhotosX0R-GeoInPlace").start();
    }

    /** Universal binary metadata inspector modal for any picked JPG/MP4/GIF/PNG/WebP. */
    public static void inspectPickedUriAndShowDialog(Activity activity, Uri uri) {
        if (activity == null || uri == null) return;
        final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
        new Thread(() -> {
            String name = queryDisplayName(appCtx, uri);
            PhotosUniversalMetadataEngine.ExtractedMetadata ex = inspectAnyUri(appCtx, uri);
            ResolvedPlace geocoded = ex.hasGps
                    ? reverseGeocodeOfflineSafe(appCtx, ex.latitude, ex.longitude, false, 0.0,
                    System.currentTimeMillis(), "inspect")
                    : null;
            activity.runOnUiThread(() -> {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                boolean vi = PhotosI18n.isVietnamese();
                StringBuilder sb = new StringBuilder();
                sb.append(vi ? "Định dạng nhị phân: " : "Binary Format: ").append(ex.format).append('\n');
                sb.append(vi ? "Chuẩn Google Photos Cloud: " : "Google Photos Cloud GPS: ")
                        .append(ex.isCloudLocationReady()
                                ? (vi ? "✓ SẴN SÀNG NHẬN ĐỊA CHỈ" : "✓ READY FOR CLOUD ADDRESS")
                                : (vi ? "✗ CHƯA CÓ TỌA ĐỘ GPS" : "✗ MISSING GPS"))
                        .append('\n');
                if (ex.hasGps) {
                    sb.append(String.format(Locale.US, vi ? "Tọa độ GPS: %.6f, %.6f\n" : "GPS Coords: %.6f, %.6f\n",
                            ex.latitude, ex.longitude));
                    String addr = !ex.placeLabel.isEmpty() ? ex.placeLabel
                            : (geocoded != null && !geocoded.placeName.isEmpty() ? geocoded.placeName : "");
                    if (!addr.isEmpty()) {
                        sb.append(vi ? "Địa chỉ: " : "Address: ").append(addr).append('\n');
                    }
                }
                if (!ex.captureDate.isEmpty()) {
                    sb.append(vi ? "Thời gian chụp: " : "Captured: ").append(ex.captureDate).append('\n');
                }
                String cam = (ex.cameraMake + " " + ex.cameraModel).trim();
                if (!cam.isEmpty()) {
                    sb.append(vi ? "Thiết bị chụp: " : "Camera: ").append(cam).append('\n');
                }
                sb.append("EXIF / ISO Atom: ").append(ex.hasExifOrAtom ? "YES" : "NO")
                        .append("  ·  XMP: ").append(ex.hasXmp ? "YES" : "NO");

                PhotosAuroraModal.showMessage(activity,
                        PhotosI18n.t("Universal Capture Metadata", "Soi Siêu Dữ Liệu Vị Trí & Chụp"),
                        name,
                        sb.toString().trim(),
                        false,
                        PhotosI18n.t("Stamp Live GPS", "Gắn GPS lúc này"),
                        () -> stampSingleUriWithLiveOrPinnedAsync(activity, uri),
                        PhotosI18n.t("Close", "Đóng"), null, null, null);
            });
        }, "PhotosX0R-GeoInspect").start();
    }

    public static void stampSingleUriWithLiveOrPinnedAsync(Activity activity, Uri uri) {
        if (activity == null || uri == null) return;
        final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
        new Thread(() -> {
            long ts = queryDateTakenOrModifiedMs(appCtx, uri);
            PhotosUniversalMetadataEngine.CaptureGeoMetadata meta = resolveBestCaptureMetadata(appCtx, ts);
            if (meta == null) {
                activity.runOnUiThread(() -> captureAndShowLiveLocationAsync(activity));
                return;
            }
            Uri saved = stampAnyUriToGalleryCopy(appCtx, uri, meta);
            activity.runOnUiThread(() -> {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                Toast.makeText(activity,
                        saved != null
                                ? PhotosI18n.t("Stamped GPS & metadata cleanly -> PhotosX0R!",
                                "Đã gắn đầy đủ vị trí & thông tin chụp -> PhotosX0R!")
                                : PhotosI18n.t("Unsupported or unreadable file", "Tệp không hỗ trợ hoặc không đọc được"),
                        Toast.LENGTH_LONG).show();
            });
        }, "PhotosX0R-GeoStampOne").start();
    }

    // -------------------------------------------------------------------------
    // 5. Internal Helpers & Outlined API 30+ Write Request
    // -------------------------------------------------------------------------

    private static final class Api30GeoWriteHelper {
        static boolean launch(Activity activity, List<Uri> uris) {
            try {
                PendingIntent pi = MediaStore.createWriteRequest(activity.getContentResolver(), uris);
                if (pi == null) return false;
                activity.startIntentSenderForResult(
                        pi.getIntentSender(),
                        REQ_MEDIA_WRITE_GEO,
                        null, 0, 0, 0
                );
                return true;
            } catch (Throwable e) {
                PhotosLogger.warn("API 30 MediaStore geo createWriteRequest failed", e);
                return false;
            }
        }
    }

    private static void touchMediaDateTaken(ContentResolver cr, Uri uri, long epochMs) {
        if (cr == null || uri == null) return;
        try {
            ContentValues cv = new ContentValues();
            cv.put(MediaStore.MediaColumns.DATE_MODIFIED, System.currentTimeMillis() / 1000L);
            if (Build.VERSION.SDK_INT >= 29 && epochMs > 946684800000L) {
                Api29DateSetter.putDateTaken(cv, epochMs);
            }
            cr.update(uri, cv, null, null);
        } catch (Throwable ignored) {
        }
    }

    private static final class Api29DateSetter {
        static void putDateTaken(ContentValues cv, long epochMs) {
            cv.put(MediaStore.MediaColumns.DATE_TAKEN, epochMs);
        }
    }

    private static boolean copyUriToFile(ContentResolver cr, Uri uri, File dst) {
        try (InputStream in = cr.openInputStream(uri);
             FileOutputStream fos = new FileOutputStream(dst)) {
            if (in == null) return false;
            byte[] buf = new byte[128 * 1024];
            int n;
            while ((n = in.read(buf)) != -1) {
                fos.write(buf, 0, n);
            }
            return dst.length() > 0L;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean writeFileToMediaUri(ContentResolver cr, Uri uri, File src) throws Exception {
        try (FileInputStream fis = new FileInputStream(src);
             OutputStream out = cr.openOutputStream(uri, "wt")) {
            if (out == null) return false;
            byte[] buf = new byte[128 * 1024];
            int n;
            while ((n = fis.read(buf)) != -1) {
                out.write(buf, 0, n);
            }
            out.flush();
            return true;
        }
    }

    private static byte[] readBoundedHead(ContentResolver cr, Uri uri, int maxBytes) {
        if (cr == null || uri == null) return null;
        try (InputStream in = cr.openInputStream(uri);
             ByteArrayOutputStream bos = new ByteArrayOutputStream(Math.min(maxBytes, 65536))) {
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

    private static long queryFileSize(Context ctx, Uri uri) {
        try (Cursor c = ctx.getContentResolver().query(uri, new String[]{OpenableColumns.SIZE}, null, null, null)) {
            if (c != null && c.moveToFirst() && !c.isNull(0)) return c.getLong(0);
        } catch (Throwable ignored) {
        }
        try (ParcelFileDescriptor pfd = ctx.getContentResolver().openFileDescriptor(uri, "r")) {
            if (pfd != null) return pfd.getStatSize();
        } catch (Throwable ignored) {
        }
        return -1L;
    }

    private static long queryDateTakenOrModifiedMs(Context ctx, Uri uri) {
        if (ctx == null || uri == null) return 0L;
        try (Cursor c = ctx.getContentResolver().query(uri,
                new String[]{MediaStore.MediaColumns.DATE_MODIFIED}, null, null, null)) {
            if (c != null && c.moveToFirst() && !c.isNull(0)) {
                long sec = c.getLong(0);
                if (sec > 946684800L) return sec * 1000L;
            }
        } catch (Throwable ignored) {
        }
        return System.currentTimeMillis();
    }

    private static String queryDisplayName(Context ctx, Uri uri) {
        try (Cursor c = ctx.getContentResolver().query(uri, new String[]{OpenableColumns.DISPLAY_NAME}, null, null, null)) {
            if (c != null && c.moveToFirst()) {
                String s = c.getString(0);
                if (s != null && !s.trim().isEmpty()) return s.trim();
            }
        } catch (Throwable ignored) {
        }
        String last = uri != null ? uri.getLastPathSegment() : null;
        return last != null ? last : "media";
    }

    private static String buildGeoCopyName(String origName, String ext) {
        String base = origName != null ? origName.trim() : "media";
        int slash = Math.max(base.lastIndexOf('/'), base.lastIndexOf('\\'));
        if (slash >= 0) base = base.substring(slash + 1);
        int dot = base.lastIndexOf('.');
        if (dot > 0) base = base.substring(0, dot);
        base = base.replaceAll("[^A-Za-z0-9._-]", "_");
        if (base.isEmpty()) base = "Media";
        if (base.length() > 36) base = base.substring(0, 36);
        return "GEO_" + base + "_" + (System.currentTimeMillis() % 100000L) + ext;
    }

    public static long parseVideoDateEpochMs(String raw) {
        if (raw == null || raw.trim().isEmpty()) return 0L;
        String s = raw.trim();
        String[] patterns = {
                "yyyyMMdd'T'HHmmss.SSS'Z'",
                "yyyyMMdd'T'HHmmss'Z'",
                "yyyy-MM-dd'T'HH:mm:ssXXX",
                "yyyy-MM-dd'T'HH:mm:ss'Z'",
                "yyyy:MM:dd HH:mm:ss"
        };
        for (String pat : patterns) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat(pat, Locale.US);
                if (pat.endsWith("'Z'")) sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
                Date d = sdf.parse(s);
                if (d != null && d.getTime() > 946684800000L) return d.getTime();
            } catch (Throwable ignored) {
            }
        }
        return 0L;
    }

    private static String joinWithComma(List<String> parts) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(parts.get(i));
        }
        return sb.toString();
    }

    private static String safeStr(String s) {
        return s != null ? s.trim() : "";
    }

    private static void deleteQuiet(File f) {
        if (f != null) {
            try {
                f.delete();
            } catch (Throwable ignored) {
            }
        }
    }
}
