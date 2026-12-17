/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosTakeoutAndGpsEngine.java
// Java / Android API 26+ / Google Takeout JSON->EXIF Restorer, Offline GPS Home Leak Auditor, Lossless GPS-Only Strip & GPX/GeoJSON Exporter

package app.zaxor.extension.photos;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.provider.DocumentsContract;
import android.provider.MediaStore;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TimeZone;

/**
 * Clean-room offline metadata restoration &amp; GPS privacy forensics engine:
 * <ol>
 *   <li><b>Google Takeout JSON -> Lossless EXIF Restorer:</b> Pairs JPEGs inside a user-picked
 *       SAF Takeout folder with {@code .supplemental-metadata.json} / {@code .json} sidecars
 *       (including Google's 46-char filename truncation rule), injects {@code DateTimeOriginal}
 *       plus optional GPS IFD ({@code 0x8825}) without re-encoding a single pixel, and writes
 *       clean copies with exact {@code DATE_TAKEN}.</li>
 *   <li><b>Offline GPS Privacy Audit ("Home Leak Detector"):</b> Extracts exact decimal lat/lon
 *       from TIFF GPS IFDs completely offline, clusters locations within ~500m cells to highlight
 *       exposed Home/Office coordinates, supports <b>Lossless GPS-Only Stripping</b> (keeps camera
 *       EXIF, dates, orientation &amp; ICC), and exports offline {@code .gpx} / {@code .geojson} trip logs.</li>
 * </ol>
 */
@SuppressWarnings("unused")
public final class PhotosTakeoutAndGpsEngine {

    private static final int MAX_IFD_ENTRIES = 64;
    private static final int MAX_GPS_SCAN_ITEMS = 600;
    private static final int GPS_HEAD_BYTES = 65_536;

    public static final class TakeoutMetadata {
        public final long photoTakenEpochSec;
        public final String exifDateTime;
        public final boolean hasValidGps;
        public final double latitude;
        public final double longitude;

        public TakeoutMetadata(long photoTakenEpochSec, String exifDateTime, boolean hasValidGps, double latitude, double longitude) {
            this.photoTakenEpochSec = photoTakenEpochSec;
            this.exifDateTime = exifDateTime != null ? exifDateTime : "";
            this.hasValidGps = hasValidGps;
            this.latitude = latitude;
            this.longitude = longitude;
        }
    }

    public static final class GpsCoord {
        public final double latitude;
        public final double longitude;

        public GpsCoord(double latitude, double longitude) {
            this.latitude = latitude;
            this.longitude = longitude;
        }
    }

    public static final class GpsPhotoPoint {
        public final Uri uri;
        public final String displayName;
        public final double latitude;
        public final double longitude;
        public final long epochMs;

        public GpsPhotoPoint(Uri uri, String displayName, double latitude, double longitude, long epochMs) {
            this.uri = uri;
            this.displayName = displayName != null ? displayName : "";
            this.latitude = latitude;
            this.longitude = longitude;
            this.epochMs = epochMs;
        }
    }

    public static final class GpsLocationCluster {
        public final String cellKey;
        public final double centerLat;
        public final double centerLon;
        public final List<GpsPhotoPoint> points;

        public GpsLocationCluster(String cellKey, double centerLat, double centerLon, List<GpsPhotoPoint> points) {
            this.cellKey = cellKey;
            this.centerLat = centerLat;
            this.centerLon = centerLon;
            this.points = Collections.unmodifiableList(new ArrayList<>(points));
        }
    }

    private PhotosTakeoutAndGpsEngine() {
    }

    // ---- 1. Pure Google Takeout JSON Sidecar Parser & Matcher ----

    public static TakeoutMetadata parseTakeoutSidecarJson(String rawJson) {
        if (rawJson == null || rawJson.trim().isEmpty()) return null;
        try {
            JSONObject root = new JSONObject(rawJson);
            long tsSec = 0L;
            JSONObject taken = root.optJSONObject("photoTakenTime");
            if (taken != null) {
                tsSec = parseLongFlexible(taken.opt("timestamp"));
            }
            if (tsSec <= 0L) {
                JSONObject created = root.optJSONObject("creationTime");
                if (created != null) tsSec = parseLongFlexible(created.opt("timestamp"));
            }
            if (tsSec < 946684800L || tsSec > 4102444800L) return null;

            Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
            cal.setTimeInMillis(tsSec * 1000L);
            String dt = String.format(Locale.US, "%04d:%02d:%02d %02d:%02d:%02d",
                    cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH),
                    cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), cal.get(Calendar.SECOND));

            double lat = 0.0;
            double lon = 0.0;
            boolean validGps = false;
            JSONObject geo = root.optJSONObject("geoDataExif");
            if (geo == null || isZeroGeo(geo)) {
                geo = root.optJSONObject("geoData");
            }
            if (geo != null && !isZeroGeo(geo)) {
                lat = geo.optDouble("latitude", 0.0);
                lon = geo.optDouble("longitude", 0.0);
                validGps = !Double.isNaN(lat) && !Double.isNaN(lon)
                        && Math.abs(lat) <= 90.0 && Math.abs(lon) <= 180.0
                        && (Math.abs(lat) > 1e-6 || Math.abs(lon) > 1e-6);
            }
            return new TakeoutMetadata(tsSec, dt, validGps, lat, lon);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /**
     * Matches a Google Takeout photo filename against sidecar JSON filenames, covering:
     * <ul>
     *   <li>{@code photo.jpg.supplemental-metadata.json}</li>
     *   <li>{@code photo.jpg.json}</li>
     *   <li>46-character Takeout truncation (e.g. {@code <46chars>.json} / {@code <46chars>.supplemental-meta.json})</li>
     * </ul>
     */
    public static String matchTakeoutJsonForPhoto(String photoName, Set<String> jsonNames) {
        if (photoName == null || photoName.isEmpty() || jsonNames == null || jsonNames.isEmpty()) return null;
        String exact1 = photoName + ".supplemental-metadata.json";
        if (jsonNames.contains(exact1)) return exact1;
        String exact2 = photoName + ".json";
        if (jsonNames.contains(exact2)) return exact2;

        String lowerPhoto = photoName.toLowerCase(Locale.ROOT);
        String prefix46 = lowerPhoto.length() > 46 ? lowerPhoto.substring(0, 46) : lowerPhoto;
        for (String cand : jsonNames) {
            if (cand == null) continue;
            String lc = cand.toLowerCase(Locale.ROOT);
            if (!lc.endsWith(".json")) continue;
            if (lc.equals(lowerPhoto + ".supplemental-metadata.json")
                    || lc.equals(lowerPhoto + ".json")
                    || (prefix46.length() >= 24 && lc.startsWith(prefix46))) {
                return cand;
            }
        }
        return null;
    }

    /**
     * Losslessly injects ITU-T T.81 APP1 EXIF containing {@code DateTimeOriginal} + optional valid
     * GPS IFD ({@code 0x8825}) without re-encoding JPEG pixels.
     */
    public static byte[] injectExifDateAndOptionalGps(byte[] jpeg, String exifDateTime, Double lat, Double lon) {
        if (jpeg == null || jpeg.length < 4 || exifDateTime == null
                || !exifDateTime.matches("\\d{4}:\\d{2}:\\d{2} \\d{2}:\\d{2}:\\d{2}")) {
            return null;
        }
        if ((jpeg[0] & 0xFF) != 0xFF || (jpeg[1] & 0xFF) != 0xD8) return null;

        boolean includeGps = lat != null && lon != null
                && Math.abs(lat) <= 90.0 && Math.abs(lon) <= 180.0
                && (Math.abs(lat) > 1e-6 || Math.abs(lon) > 1e-6);
        if (!includeGps) {
            return PhotosTimestampAndFrameEngine.injectExifDateTimeOriginal(jpeg, exifDateTime);
        }

        byte[] app1Payload = buildExifDateAndGpsPayload(exifDateTime, lat, lon);
        ByteArrayOutputStream out = new ByteArrayOutputStream(jpeg.length + app1Payload.length + 16);
        out.write(0xFF);
        out.write(0xD8);
        int pos = 2;
        int len = jpeg.length;
        boolean inserted = false;
        while (pos < len) {
            if ((jpeg[pos] & 0xFF) != 0xFF) return null;
            int markerStart = pos;
            while (pos < len && (jpeg[pos] & 0xFF) == 0xFF) pos++;
            if (pos >= len) return null;
            int marker = jpeg[pos++] & 0xFF;
            if (marker == 0x00) return null;
            if (marker == 0xDA || marker == 0xD9) {
                if (!inserted) {
                    writeSegment(out, 0xE1, app1Payload);
                    inserted = true;
                }
                out.write(jpeg, markerStart, len - markerStart);
                return out.toByteArray();
            }
            if (marker == 0x01 || (marker >= 0xD0 && marker <= 0xD8)) {
                out.write(0xFF);
                out.write(marker);
                continue;
            }
            if (pos + 2 > len) return null;
            int segLen = ((jpeg[pos] & 0xFF) << 8) | (jpeg[pos + 1] & 0xFF);
            if (segLen < 2 || pos + segLen > len) return null;
            if (marker == 0xE1 && segLen >= 8
                    && jpeg[pos + 2] == 'E' && jpeg[pos + 3] == 'x'
                    && jpeg[pos + 4] == 'i' && jpeg[pos + 5] == 'f'
                    && jpeg[pos + 6] == 0 && jpeg[pos + 7] == 0) {
                if (!inserted) {
                    writeSegment(out, 0xE1, app1Payload);
                    inserted = true;
                }
            } else {
                if (!inserted && marker != 0xE0) {
                    writeSegment(out, 0xE1, app1Payload);
                    inserted = true;
                }
                out.write(0xFF);
                out.write(marker);
                out.write(jpeg, pos, segLen);
            }
            pos += segLen;
        }
        return null;
    }

    private static byte[] buildExifDateAndGpsPayload(String dt, double lat, double lon) {
        // Little-endian TIFF layout:
        // 0..7:     TIFF header ("II", 0x002A, ifd0=8)
        // 8..49:    IFD0: count=3 (2B) + 3*12B (36B) + next=0 (4B) => ends at 50
        // 50..79:   ExifIFD: count=2 (2B) + 2*12B (24B) + next=0 (4B) => ends at 80
        // 80..133:  GpsIFD: count=4 (2B) + 4*12B (48B) + next=0 (4B) => ends at 134
        // 134..153: ASCII DateTime (20B)
        // 154..177: GPSLatitude 3*RATIONAL (24B)
        // 178..201: GPSLongitude 3*RATIONAL (24B)
        byte[] tiff = new byte[202];
        tiff[0] = 'I';
        tiff[1] = 'I';
        putU16LE(tiff, 2, 0x002A);
        putU32LE(tiff, 4, 8);

        // IFD0 (3 tags sorted ascending: 0x0132, 0x8769, 0x8825)
        putU16LE(tiff, 8, 3);
        putIfdLE(tiff, 10, 0x0132, 2, 20, 134);  // DateTime
        putIfdLE(tiff, 22, 0x8769, 4, 1, 50);    // ExifIFD
        putIfdLE(tiff, 34, 0x8825, 4, 1, 80);    // GPSInfoIFD
        putU32LE(tiff, 46, 0);

        // ExifIFD
        putU16LE(tiff, 50, 2);
        putIfdLE(tiff, 52, 0x9003, 2, 20, 134);  // DateTimeOriginal
        putIfdLE(tiff, 64, 0x9004, 2, 20, 134);  // DateTimeDigitized
        putU32LE(tiff, 76, 0);

        // GPS IFD (tags 1, 2, 3, 4)
        putU16LE(tiff, 80, 4);
        int latRefVal = (lat >= 0.0 ? 'N' : 'S');
        int lonRefVal = (lon >= 0.0 ? 'E' : 'W');
        putIfdLE(tiff, 82, 0x0001, 2, 2, latRefVal);  // GPSLatitudeRef ("N\0" / "S\0" inline LE)
        putIfdLE(tiff, 94, 0x0002, 5, 3, 154);        // GPSLatitude
        putIfdLE(tiff, 106, 0x0003, 2, 2, lonRefVal); // GPSLongitudeRef ("E\0" / "W\0" inline LE)
        putIfdLE(tiff, 118, 0x0004, 5, 3, 178);       // GPSLongitude
        putU32LE(tiff, 130, 0);

        byte[] dtBytes = (dt + "\0").getBytes(StandardCharsets.ISO_8859_1);
        System.arraycopy(dtBytes, 0, tiff, 134, Math.min(20, dtBytes.length));
        writeDmsRationals(tiff, 154, Math.abs(lat));
        writeDmsRationals(tiff, 178, Math.abs(lon));

        byte[] payload = new byte[6 + tiff.length];
        payload[0] = 'E';
        payload[1] = 'x';
        payload[2] = 'i';
        payload[3] = 'f';
        payload[4] = 0;
        payload[5] = 0;
        System.arraycopy(tiff, 0, payload, 6, tiff.length);
        return payload;
    }

    private static void writeDmsRationals(byte[] tiff, int off, double absDeg) {
        int deg = (int) Math.floor(absDeg);
        double remMin = (absDeg - deg) * 60.0;
        int min = (int) Math.floor(remMin);
        int secX10000 = (int) Math.round((remMin - min) * 60.0 * 10000.0);
        putU32LE(tiff, off, deg);
        putU32LE(tiff, off + 4, 1);
        putU32LE(tiff, off + 8, min);
        putU32LE(tiff, off + 12, 1);
        putU32LE(tiff, off + 16, secX10000);
        putU32LE(tiff, off + 20, 10000);
    }

    // ---- 2. Pure Offline GPS Decoder, Spatial Leak Clustering, Lossless GPS-Only Strip & GPX/GeoJSON ----

    /**
     * Extracts signed decimal {@code (latitude, longitude)} from a JPEG's TIFF GPS IFD ({@code 0x8825}).
     */
    public static GpsCoord extractGpsCoordinates(byte[] data) {
        if (data == null || data.length < 32 || (data[0] & 0xFF) != 0xFF || (data[1] & 0xFF) != 0xD8) {
            return null;
        }
        int pos = 2;
        int len = data.length;
        while (pos + 4 <= len) {
            if ((data[pos] & 0xFF) != 0xFF) break;
            while (pos < len && (data[pos] & 0xFF) == 0xFF) pos++;
            if (pos >= len) break;
            int marker = data[pos++] & 0xFF;
            if (marker == 0xDA || marker == 0xD9 || marker == 0x00) break;
            if (marker == 0x01 || (marker >= 0xD0 && marker <= 0xD8)) continue;
            if (pos + 2 > len) break;
            int segLen = ((data[pos] & 0xFF) << 8) | (data[pos + 1] & 0xFF);
            if (segLen < 2 || pos + segLen > len) break;
            if (marker == 0xE1 && segLen >= 22
                    && data[pos + 2] == 'E' && data[pos + 3] == 'x'
                    && data[pos + 4] == 'i' && data[pos + 5] == 'f'
                    && data[pos + 6] == 0 && data[pos + 7] == 0) {
                GpsCoord coord = parseGpsFromTiff(data, pos + 8, segLen - 8);
                if (coord != null) return coord;
            }
            pos += segLen;
        }
        return null;
    }

    private static GpsCoord parseGpsFromTiff(byte[] d, int tiffStart, int tiffLen) {
        if (tiffStart < 0 || tiffLen < 14 || tiffStart > d.length - tiffLen) return null;
        boolean le = d[tiffStart] == 'I' && d[tiffStart + 1] == 'I';
        boolean be = d[tiffStart] == 'M' && d[tiffStart + 1] == 'M';
        if (!le && !be) return null;
        if (readU16(d, tiffStart + 2, le) != 0x002A) return null;
        long ifd0 = readU32(d, tiffStart + 4, le) & 0xFFFFFFFFL;
        if (ifd0 < 8L || ifd0 > (long) tiffLen - 2L) return null;

        int tiffEnd = tiffStart + tiffLen;
        int p = tiffStart + (int) ifd0;
        int count = Math.min(MAX_IFD_ENTRIES, readU16(d, p, le));
        p += 2;
        long gpsOff = -1L;
        for (int i = 0; i < count && p <= tiffEnd - 12; i++, p += 12) {
            int tag = readU16(d, p, le);
            int type = readU16(d, p + 2, le);
            if (tag == 0x8825 && (type == 4 || type == 3)) {
                gpsOff = type == 4 ? (readU32(d, p + 8, le) & 0xFFFFFFFFL) : (readU16(d, p + 8, le) & 0xFFFFL);
                break;
            }
        }
        if (gpsOff < 8L || gpsOff > (long) tiffLen - 2L) return null;

        int gp = tiffStart + (int) gpsOff;
        int gCount = Math.min(MAX_IFD_ENTRIES, readU16(d, gp, le));
        gp += 2;
        char latRef = 'N';
        char lonRef = 'E';
        Double latVal = null;
        Double lonVal = null;

        for (int i = 0; i < gCount && gp <= tiffEnd - 12; i++, gp += 12) {
            int tag = readU16(d, gp, le);
            int type = readU16(d, gp + 2, le);
            long cnt = readU32(d, gp + 4, le) & 0xFFFFFFFFL;
            if (tag == 0x0001 && type == 2) {
                char c = (char) (d[gp + 8] & 0xFF);
                if (c == 'S' || c == 's') latRef = 'S';
            } else if (tag == 0x0003 && type == 2) {
                char c = (char) (d[gp + 8] & 0xFF);
                if (c == 'W' || c == 'w') lonRef = 'W';
            } else if (tag == 0x0002 && type == 5 && cnt >= 3) {
                latVal = readDmsRational(d, tiffStart, tiffEnd, gp + 8, le);
            } else if (tag == 0x0004 && type == 5 && cnt >= 3) {
                lonVal = readDmsRational(d, tiffStart, tiffEnd, gp + 8, le);
            }
        }
        if (latVal == null || lonVal == null) return null;
        double lat = latRef == 'S' ? -latVal : latVal;
        double lon = lonRef == 'W' ? -lonVal : lonVal;
        if (Math.abs(lat) > 90.0 || Math.abs(lon) > 180.0 || (Math.abs(lat) < 1e-6 && Math.abs(lon) < 1e-6)) {
            return null;
        }
        return new GpsCoord(lat, lon);
    }

    private static Double readDmsRational(byte[] d, int tiffStart, int tiffEnd, int valFieldPos, boolean le) {
        long off = readU32(d, valFieldPos, le) & 0xFFFFFFFFL;
        if (off < 8L || tiffStart + off + 24L > tiffEnd) return null;
        int p = tiffStart + (int) off;
        double deg = readRationalVal(d, p, le);
        double min = readRationalVal(d, p + 8, le);
        double sec = readRationalVal(d, p + 16, le);
        if (Double.isNaN(deg) || Double.isNaN(min) || Double.isNaN(sec)) return null;
        return deg + (min / 60.0) + (sec / 3600.0);
    }

    private static double readRationalVal(byte[] d, int p, boolean le) {
        long num = readU32(d, p, le) & 0xFFFFFFFFL;
        long den = readU32(d, p + 4, le) & 0xFFFFFFFFL;
        if (den == 0L) return Double.NaN;
        return (double) num / (double) den;
    }

    /**
     * Surgically removes ONLY the GPS IFD pointer ({@code 0x8825}) and zeroes GPS rational payloads
     * inside APP1 EXIF while keeping {@code DateTimeOriginal}, camera Make/Model, optics, Orientation,
     * ICC profile, and every single compressed pixel 100% intact.
     */
    public static byte[] stripGpsOnlyLossless(byte[] jpegBytes) {
        if (jpegBytes == null || jpegBytes.length < 32
                || (jpegBytes[0] & 0xFF) != 0xFF || (jpegBytes[1] & 0xFF) != 0xD8) {
            return null;
        }
        byte[] copy = new byte[jpegBytes.length];
        System.arraycopy(jpegBytes, 0, copy, 0, jpegBytes.length);

        int pos = 2;
        int len = copy.length;
        boolean modified = false;
        while (pos + 4 <= len) {
            if ((copy[pos] & 0xFF) != 0xFF) break;
            while (pos < len && (copy[pos] & 0xFF) == 0xFF) pos++;
            if (pos >= len) break;
            int marker = copy[pos++] & 0xFF;
            if (marker == 0xDA || marker == 0xD9 || marker == 0x00) break;
            if (marker == 0x01 || (marker >= 0xD0 && marker <= 0xD8)) continue;
            if (pos + 2 > len) break;
            int segLen = ((copy[pos] & 0xFF) << 8) | (copy[pos + 1] & 0xFF);
            if (segLen < 2 || pos + segLen > len) break;
            if (marker == 0xE1 && segLen >= 22
                    && copy[pos + 2] == 'E' && copy[pos + 3] == 'x'
                    && copy[pos + 4] == 'i' && copy[pos + 5] == 'f'
                    && copy[pos + 6] == 0 && copy[pos + 7] == 0) {
                if (scrubGpsIfdInPlace(copy, pos + 8, segLen - 8)) {
                    modified = true;
                }
            }
            pos += segLen;
        }
        if (modified) {
            PhotosHooks.recordHit("gps_only_lossless_stripped");
        }
        return copy;
    }

    private static boolean scrubGpsIfdInPlace(byte[] d, int tiffStart, int tiffLen) {
        if (tiffStart < 0 || tiffLen < 14 || tiffStart > d.length - tiffLen) return false;
        boolean le = d[tiffStart] == 'I' && d[tiffStart + 1] == 'I';
        boolean be = d[tiffStart] == 'M' && d[tiffStart + 1] == 'M';
        if (!le && !be) return false;
        if (readU16(d, tiffStart + 2, le) != 0x002A) return false;
        long ifd0 = readU32(d, tiffStart + 4, le) & 0xFFFFFFFFL;
        if (ifd0 < 8L || ifd0 > (long) tiffLen - 2L) return false;

        int tiffEnd = tiffStart + tiffLen;
        int countPos = tiffStart + (int) ifd0;
        int count = Math.min(MAX_IFD_ENTRIES, readU16(d, countPos, le));
        int entriesStart = countPos + 2;
        int gpsEntryIdx = -1;
        long gpsOff = -1L;
        for (int i = 0; i < count; i++) {
            int ep = entriesStart + i * 12;
            if (ep > tiffEnd - 12) break;
            int tag = readU16(d, ep, le);
            if (tag == 0x8825) {
                int type = readU16(d, ep + 2, le);
                gpsOff = type == 4 ? (readU32(d, ep + 8, le) & 0xFFFFFFFFL) : (readU16(d, ep + 8, le) & 0xFFFFL);
                gpsEntryIdx = i;
                break;
            }
        }
        if (gpsEntryIdx < 0) return false;

        // Zero out GPS IFD body + rational arrays to prevent forensic recovery
        if (gpsOff >= 8L && gpsOff <= (long) tiffLen - 2L) {
            int gp = tiffStart + (int) gpsOff;
            int gCount = Math.min(MAX_IFD_ENTRIES, readU16(d, gp, le));
            for (int i = 0; i < gCount; i++) {
                int ep = gp + 2 + i * 12;
                if (ep > tiffEnd - 12) break;
                int type = readU16(d, ep + 2, le);
                long cnt = readU32(d, ep + 4, le) & 0xFFFFFFFFL;
                if (type == 5 && cnt > 0 && cnt <= 8) {
                    long valOff = readU32(d, ep + 8, le) & 0xFFFFFFFFL;
                    long byteLen = cnt * 8L;
                    if (valOff >= 8L && tiffStart + valOff + byteLen <= tiffEnd) {
                        int start = tiffStart + (int) valOff;
                        java.util.Arrays.fill(d, start, start + (int) byteLen, (byte) 0);
                    }
                }
                for (int b = 0; b < 12; b++) d[ep + b] = 0;
            }
            d[gp] = 0;
            d[gp + 1] = 0;
        }

        // Compact IFD0 entry list removing tag 0x8825 and decrementing entry count cleanly
        int nextIfdPos = entriesStart + count * 12;
        if (nextIfdPos + 4 <= tiffEnd) {
            int nextIfdVal = readU32(d, nextIfdPos, le);
            for (int i = gpsEntryIdx; i < count - 1; i++) {
                System.arraycopy(d, entriesStart + (i + 1) * 12, d, entriesStart + i * 12, 12);
            }
            int newNextPos = entriesStart + (count - 1) * 12;
            writeU32(d, newNextPos, nextIfdVal, le);
            for (int b = newNextPos + 4; b < nextIfdPos + 4; b++) d[b] = 0;
            writeU16(d, countPos, count - 1, le);
        }
        return true;
    }

    /**
     * Spatial ~500m grid clustering ({@code cellDeg = 0.0045}) identifying top repeated GPS
     * locations (Home / Office leak clusters).
     */
    public static List<GpsLocationCluster> clusterGpsLocations(List<GpsPhotoPoint> points, double cellDeg) {
        if (points == null || points.isEmpty()) return Collections.emptyList();
        double cell = Math.max(0.0005, cellDeg);
        Map<String, List<GpsPhotoPoint>> buckets = new HashMap<>();
        for (GpsPhotoPoint pt : points) {
            if (pt == null) continue;
            long gx = Math.round(Math.floor(pt.latitude / cell));
            long gy = Math.round(Math.floor(pt.longitude / cell));
            String key = gx + ":" + gy;
            List<GpsPhotoPoint> list = buckets.get(key);
            if (list == null) {
                list = new ArrayList<>();
                buckets.put(key, list);
            }
            list.add(pt);
        }
        List<GpsLocationCluster> clusters = new ArrayList<>();
        for (Map.Entry<String, List<GpsPhotoPoint>> e : buckets.entrySet()) {
            List<GpsPhotoPoint> grp = e.getValue();
            double sumLat = 0.0;
            double sumLon = 0.0;
            for (GpsPhotoPoint p : grp) {
                sumLat += p.latitude;
                sumLon += p.longitude;
            }
            clusters.add(new GpsLocationCluster(e.getKey(), sumLat / grp.size(), sumLon / grp.size(), grp));
        }
        Collections.sort(clusters, new Comparator<GpsLocationCluster>() {
            @Override
            public int compare(GpsLocationCluster a, GpsLocationCluster b) {
                return Integer.compare(b.points.size(), a.points.size());
            }
        });
        PhotosHooks.recordHit("gps_privacy_home_audit");
        return clusters;
    }

    public static String exportGpxXml(List<GpsPhotoPoint> points) {
        StringBuilder sb = new StringBuilder();
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        sb.append("<gpx version=\"1.1\" creator=\"KazeXor Photos Aurora Offline\">\n");
        SimpleDateFormat iso = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US);
        iso.setTimeZone(TimeZone.getTimeZone("UTC"));
        if (points != null) {
            for (GpsPhotoPoint pt : points) {
                if (pt == null) continue;
                String safeName = pt.displayName.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
                sb.append(String.format(Locale.US, "  <wpt lat=\"%.6f\" lon=\"%.6f\"><name>%s</name>",
                        pt.latitude, pt.longitude, safeName));
                if (pt.epochMs > 0L) {
                    sb.append("<time>").append(iso.format(new Date(pt.epochMs))).append("</time>");
                }
                sb.append("</wpt>\n");
            }
        }
        sb.append("</gpx>\n");
        return sb.toString();
    }

    public static String exportGeoJson(List<GpsPhotoPoint> points) {
        try {
            JSONObject fc = new JSONObject();
            fc.put("type", "FeatureCollection");
            JSONArray features = new JSONArray();
            if (points != null) {
                for (GpsPhotoPoint pt : points) {
                    if (pt == null) continue;
                    JSONObject feat = new JSONObject();
                    feat.put("type", "Feature");
                    JSONObject geom = new JSONObject();
                    geom.put("type", "Point");
                    JSONArray coords = new JSONArray();
                    coords.put(pt.longitude);
                    coords.put(pt.latitude);
                    geom.put("coordinates", coords);
                    feat.put("geometry", geom);
                    JSONObject props = new JSONObject();
                    props.put("name", pt.displayName);
                    props.put("epochMs", pt.epochMs);
                    feat.put("properties", props);
                    features.put(feat);
                }
            }
            fc.put("features", features);
            return fc.toString(2);
        } catch (Throwable ignored) {
            return "{\"type\":\"FeatureCollection\",\"features\":[]}";
        }
    }

    // ---- #17 Batch GPS Location Tagger (12 City Presets, Custom Lat/Lon & Copy-From-Photo) ----

    public static final class GpsPreset {
        public final String labelEn;
        public final String labelVi;
        public final double lat;
        public final double lon;

        public GpsPreset(String labelEn, String labelVi, double lat, double lon) {
            this.labelEn = labelEn;
            this.labelVi = labelVi;
            this.lat = lat;
            this.lon = lon;
        }
    }

    public static final GpsPreset[] CURATED_GPS_PRESETS = {
            new GpsPreset("Hanoi, Vietnam", "Hà Nội, Việt Nam", 21.0285, 105.8542),
            new GpsPreset("Ho Chi Minh City, Vietnam", "TP. Hồ Chí Minh, Việt Nam", 10.7769, 106.7009),
            new GpsPreset("Da Nang, Vietnam", "Đà Nẵng, Việt Nam", 16.0544, 108.2022),
            new GpsPreset("Da Lat, Vietnam", "Đà Lạt, Lâm Đồng", 11.9404, 108.4583),
            new GpsPreset("Phu Quoc Island, Vietnam", "Đảo Phú Quốc, Kiên Giang", 10.2899, 103.9840),
            new GpsPreset("Hoi An Ancient Town, Vietnam", "Phố cổ Hội An, Quảng Nam", 15.8801, 108.3380),
            new GpsPreset("Nha Trang, Vietnam", "Nha Trang, Khánh Hòa", 12.2388, 109.1967),
            new GpsPreset("Sa Pa, Vietnam", "Sa Pa, Lào Cai", 22.3364, 103.8438),
            new GpsPreset("Tokyo, Japan", "Tokyo, Nhật Bản", 35.6762, 139.6503),
            new GpsPreset("Seoul, South Korea", "Seoul, Hàn Quốc", 37.5665, 126.9780),
            new GpsPreset("Singapore", "Singapore", 1.3521, 103.8198),
            new GpsPreset("Paris, France", "Paris, Pháp", 48.8566, 2.3522)
    };

    /** Parses a user-entered coordinate string like {@code "21.0285, 105.8542"} cleanly. */
    public static GpsCoord parseLatLonInput(String raw) {
        if (raw == null || raw.trim().isEmpty()) return null;
        String cleaned = raw.trim().replace(';', ',');
        String[] parts = cleaned.contains(",")
                ? cleaned.split(",")
                : cleaned.split("\\s+");
        if (parts.length != 2) return null;
        try {
            double lat = Double.parseDouble(parts[0].trim());
            double lon = Double.parseDouble(parts[1].trim());
            if (Double.isNaN(lat) || Double.isNaN(lon)
                    || Math.abs(lat) > 90.0 || Math.abs(lon) > 180.0
                    || (Math.abs(lat) < 1e-6 && Math.abs(lon) < 1e-6)) {
                return null;
            }
            return new GpsCoord(lat, lon);
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    // ---- Interactive UI Studios ----

    public static void openTakeoutAndGpsMenu(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        String[] items = {
                PhotosI18n.t("1. Capture Location Studio (Auto-Save · JPG · MP4 · GIF · PNG · WebP)",
                        "1. Lưu Vị Trí Chụp Tự Động (Ảnh · Video · GIF · PNG · WebP)"),
                PhotosI18n.t("2. Offline GPS Home-Leak Audit, GPS-Only Strip & GPX",
                        "2. Soi ảnh lộ tọa độ nhà riêng, xóa riêng GPS & xuất GPX"),
                PhotosI18n.t("3. Google Takeout JSON \u2192 Lossless EXIF/GPS Restorer",
                        "3. Khôi phục ngày chụp & GPS từ Google Takeout (.json)"),
                PhotosI18n.t("4. Batch Location Tagger (JPG · MP4 · GIF · PNG · WebP)",
                        "4. Gắn tọa độ & địa chỉ hàng loạt (Ảnh · Video · GIF · PNG · WebP)"),
                PhotosI18n.t("5. Copy Location From Any Photo / Video / GIF -> Batch Apply",
                        "5. Chép tọa độ từ 1 Ảnh / Video / GIF mẫu -> Gắn hàng loạt")
        };
        PhotosAuroraModal.showActions(activity,
                PhotosI18n.t("Capture Location, GPS Audit & Takeout", "Lưu Vị Trí Chụp, GPS & Takeout"),
                PhotosI18n.t("Auto-save capture GPS/address for Google Photos Cloud across all formats",
                        "Lưu đầy đủ GPS & địa chỉ chụp cho Ảnh/Video/GIF/PNG/WebP lên Google Photos"),
                items, which -> {
                    if (which == 0) {
                        PhotosGeoCaptureGuardian.openCaptureLocationStudio(activity);
                    } else if (which == 1) {
                        runGpsLeakAuditAsync(activity);
                    } else if (which == 2 && activity instanceof PhotosSettingsActivity) {
                        ((PhotosSettingsActivity) activity).launchSafPickTakeoutTree();
                    } else if (which == 3) {
                        openUniversalBatchLocationPicker(activity);
                    } else if (which == 4 && activity instanceof PhotosSettingsActivity) {
                        ((PhotosSettingsActivity) activity).launchSafPickGpsTemplatePhoto();
                    }
                });
    }

    public static void openUniversalBatchLocationPicker(Activity activity) {
        openBatchGpsLocationPicker(activity);
    }

    private static void openBatchGpsLocationPicker(Activity activity) {
        String[] labels = new String[CURATED_GPS_PRESETS.length + 2];
        labels[0] = PhotosI18n.t("Use Real Live GPS / Active Pinned Place (Auto Address)",
                "Dùng GPS thật hiện tại / Địa điểm đã ghim (Tự nhận địa chỉ)");
        labels[1] = PhotosI18n.t("Custom Latitude, Longitude (Manual Entry)",
                "Nhập tay tọa độ Vĩ độ, Kinh độ (Lat, Lon)");
        for (int i = 0; i < CURATED_GPS_PRESETS.length; i++) {
            GpsPreset p = CURATED_GPS_PRESETS[i];
            labels[i + 2] = String.format(Locale.US, "%s (%.4f, %.4f)",
                    PhotosI18n.t(p.labelEn, p.labelVi), p.lat, p.lon);
        }
        PhotosAuroraModal.showActions(activity,
                PhotosI18n.t("Choose Capture Location (All Formats)", "Chọn địa điểm gắn cho Ảnh / Video / GIF"),
                PhotosI18n.t("Losslessly injects EXIF/XMP/MP4 ©xyz/GIF XMP/PNG eXIf/WebP VP8X",
                        "Ghi trực tiếp không nén lại (JPG · MP4 · GIF · PNG · WebP)"),
                labels, which -> {
                    if (which == 0) {
                        final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
                        new Thread(() -> {
                            PhotosUniversalMetadataEngine.CaptureGeoMetadata live =
                                    PhotosGeoCaptureGuardian.resolveBestCaptureMetadata(appCtx, System.currentTimeMillis());
                            activity.runOnUiThread(() -> {
                                if (live == null || !live.hasValidGps()) {
                                    PhotosGeoCaptureGuardian.captureAndShowLiveLocationAsync(activity);
                                    return;
                                }
                                String label = !live.placeName.isEmpty() ? live.placeName : "LiveGPS";
                                if (activity instanceof PhotosSettingsActivity) {
                                    ((PhotosSettingsActivity) activity).launchSafPickBatchGpsPhotos(
                                            live.latitude, live.longitude, label);
                                }
                            });
                        }, "PhotosX0R-LivePick").start();
                    } else if (which == 1) {
                        PhotosAuroraModal.showInput(activity,
                                PhotosI18n.t("Enter Lat, Lon", "Nhập tọa độ Lat, Lon"),
                                PhotosI18n.t("Decimal degrees (e.g. 21.0285, 105.8542)",
                                        "Độ thập phân (ví dụ: 21.0285, 105.8542)"),
                                "21.0285, 105.8542",
                                "",
                                android.text.InputType.TYPE_CLASS_TEXT,
                                48,
                                PhotosI18n.t("Pick Media", "Chọn Ảnh/Video/GIF"),
                                raw -> {
                                    GpsCoord c = parseLatLonInput(raw);
                                    if (c == null) {
                                        Toast.makeText(activity,
                                                PhotosI18n.t("Invalid coordinates", "Tọa độ không hợp lệ"),
                                                Toast.LENGTH_SHORT).show();
                                        return;
                                    }
                                    if (activity instanceof PhotosSettingsActivity) {
                                        ((PhotosSettingsActivity) activity).launchSafPickBatchGpsPhotos(
                                                c.latitude, c.longitude, "Custom");
                                    }
                                });
                    } else {
                        GpsPreset p = CURATED_GPS_PRESETS[which - 2];
                        if (activity instanceof PhotosSettingsActivity) {
                            ((PhotosSettingsActivity) activity).launchSafPickBatchGpsPhotos(
                                    p.lat, p.lon, p.labelEn);
                        }
                    }
                });
    }

    public static void handlePickedGpsTemplatePhoto(Activity activity, Uri templateUri) {
        if (activity == null || templateUri == null) return;
        final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
        new Thread(() -> {
            PhotosUniversalMetadataEngine.ExtractedMetadata ex =
                    PhotosGeoCaptureGuardian.inspectAnyUri(appCtx, templateUri);
            GpsCoord coord = (ex != null && ex.hasGps) ? new GpsCoord(ex.latitude, ex.longitude) : null;
            if (coord == null) {
                byte[] head = readBoundedBytes(appCtx.getContentResolver(), templateUri, GPS_HEAD_BYTES);
                coord = extractGpsCoordinates(head);
            }
            final GpsCoord found = coord;
            final String label = (ex != null && !ex.placeLabel.isEmpty()) ? ex.placeLabel : "CopiedGPS";
            activity.runOnUiThread(() -> {
                if (found == null) {
                    Toast.makeText(activity,
                            PhotosI18n.t("Selected reference media has no embedded GPS tag",
                                    "Tệp mẫu không chứa tọa độ GPS"),
                            Toast.LENGTH_LONG).show();
                    return;
                }
                Toast.makeText(activity,
                        String.format(Locale.US,
                                PhotosI18n.t("Copied GPS %.4f, %.4f — now pick target Photos/Videos/GIFs",
                                        "Đã lấy GPS %.4f, %.4f — chọn Ảnh / Video / GIF cần gắn"),
                                found.latitude, found.longitude),
                        Toast.LENGTH_LONG).show();
                if (activity instanceof PhotosSettingsActivity) {
                    ((PhotosSettingsActivity) activity).launchSafPickBatchGpsPhotos(
                            found.latitude, found.longitude, label);
                }
            });
        }, "PhotosX0R-GpsTemplate").start();
    }

    public static void injectGpsToPickedUrisAsync(Activity activity, List<Uri> uris,
            double lat, double lon, String locationLabel) {
        if (activity == null || uris == null || uris.isEmpty()) return;
        final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
        Toast.makeText(activity,
                PhotosI18n.t("Losslessly tagging capture GPS onto " + uris.size() + " file(s)…",
                        "Đang gắn GPS & địa chỉ không suy hao cho " + uris.size() + " tệp…"),
                Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            int ok = 0;
            PhotosGeoCaptureGuardian.ResolvedPlace place = PhotosGeoCaptureGuardian.reverseGeocodeOfflineSafe(
                    appCtx, lat, lon, false, 0.0, System.currentTimeMillis(), "batch_tag");
            String finalPlace = !place.placeName.isEmpty() ? place.placeName
                    : (locationLabel != null ? locationLabel : "");
            PhotosUniversalMetadataEngine.CaptureGeoMetadata baseMeta =
                    new PhotosUniversalMetadataEngine.CaptureGeoMetadata(
                            lat, lon, false, 0.0, System.currentTimeMillis(),
                            PhotosUniversalMetadataEngine.currentLocalTzOffset(System.currentTimeMillis()),
                            PhotosGeoCaptureGuardian.getRealDeviceMake(),
                            PhotosGeoCaptureGuardian.getRealDeviceModel(),
                            finalPlace,
                            !place.city.isEmpty() ? place.city : finalPlace,
                            place.state, place.country, place.countryCode);

            for (int i = 0; i < Math.min(uris.size(), 50); i++) {
                if (PhotosGeoCaptureGuardian.stampAnyUriToGalleryCopy(appCtx, uris.get(i), baseMeta) != null) {
                    ok++;
                }
            }
            final int count = ok;
            final String displayLoc = !finalPlace.isEmpty() ? finalPlace
                    : String.format(Locale.US, "%.4f, %.4f", lat, lon);
            PhotosHooks.recordHit("batch_gps_tagged");
            activity.runOnUiThread(() -> Toast.makeText(activity,
                    PhotosI18n.t("Tagged " + count + " file(s) (" + displayLoc + ") -> PhotosX0R",
                            "Đã gắn vị trí cho " + count + " tệp (" + displayLoc + ") -> PhotosX0R"),
                    Toast.LENGTH_LONG).show());
        }, "PhotosX0R-BatchGps").start();
    }

    private static void runGpsLeakAuditAsync(Activity activity) {
        final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
        Toast.makeText(activity,
                PhotosI18n.t("Scanning local JPEGs for embedded GPS coordinates…",
                        "Đang quét tọa độ GPS nhúng trong ảnh cục bộ…"),
                Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            List<GpsPhotoPoint> pts = scanLocalGpsPoints(appCtx);
            List<GpsLocationCluster> clusters = clusterGpsLocations(pts, 0.0045);
            activity.runOnUiThread(() -> showGpsAuditDialog(activity, pts, clusters));
        }, "PhotosX0R-GpsAudit").start();
    }

    private static List<GpsPhotoPoint> scanLocalGpsPoints(Context ctx) {
        ContentResolver cr = ctx.getContentResolver();
        if (cr == null) return Collections.emptyList();
        List<GpsPhotoPoint> out = new ArrayList<>();
        String[] proj = {
                MediaStore.Images.Media._ID,
                MediaStore.Images.Media.DISPLAY_NAME,
                MediaStore.Images.Media.DATE_TAKEN,
                MediaStore.Images.Media.DATE_MODIFIED
        };
        try (Cursor c = cr.query(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                proj,
                MediaStore.Images.Media.MIME_TYPE + "=?",
                new String[]{"image/jpeg"},
                MediaStore.Images.Media.DATE_MODIFIED + " DESC"
        )) {
            if (c != null) {
                int idCol = c.getColumnIndex(MediaStore.Images.Media._ID);
                int nameCol = c.getColumnIndex(MediaStore.Images.Media.DISPLAY_NAME);
                int takenCol = c.getColumnIndex(MediaStore.Images.Media.DATE_TAKEN);
                int modCol = c.getColumnIndex(MediaStore.Images.Media.DATE_MODIFIED);
                int scanned = 0;
                while (c.moveToNext() && scanned < MAX_GPS_SCAN_ITEMS) {
                    if (idCol < 0) break;
                    scanned++;
                    long id = c.getLong(idCol);
                    Uri uri = ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id);
                    byte[] head = readBoundedBytes(cr, uri, GPS_HEAD_BYTES);
                    GpsCoord coord = extractGpsCoordinates(head);
                    if (coord != null) {
                        String name = nameCol >= 0 ? c.getString(nameCol) : ("IMG_" + id + ".jpg");
                        long ts = takenCol >= 0 && c.getLong(takenCol) > 0L
                                ? c.getLong(takenCol)
                                : (modCol >= 0 ? c.getLong(modCol) * 1000L : 0L);
                        out.add(new GpsPhotoPoint(uri, name, coord.latitude, coord.longitude, ts));
                    }
                }
            }
        } catch (Throwable e) {
            PhotosLogger.warn("Local GPS scan failed", e);
        }
        return out;
    }

    private static void showGpsAuditDialog(Activity activity, List<GpsPhotoPoint> pts, List<GpsLocationCluster> clusters) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        boolean vi = PhotosI18n.isVietnamese();
        StringBuilder sb = new StringBuilder();
        sb.append(vi ? "📍 TỔNG ẢNH CHỨA TỌA ĐỘ GPS: " : "📍 PHOTOS CONTAINING GPS: ")
                .append(pts.size()).append('\n');
        sb.append(vi ? "Cụm địa điểm phát hiện (~500m): " : "Detected location clusters (~500m): ")
                .append(clusters.size()).append("\n\n");
        if (clusters.isEmpty()) {
            sb.append(vi ? "✓ Sạch bóng! Không phát hiện tọa độ GPS trong 600 ảnh JPEG gần nhất."
                    : "✓ Clean! No GPS tags found in your 600 most recent JPEGs.");
        } else {
            int lim = Math.min(clusters.size(), 6);
            for (int i = 0; i < lim; i++) {
                GpsLocationCluster cl = clusters.get(i);
                String tag = (i == 0 && cl.points.size() >= 3)
                        ? (vi ? " ⚠️ [Rủi ro lộ Nhà Riêng / Cơ Quan]" : " ⚠️ [Likely Home/Work Leak]")
                        : "";
                sb.append(String.format(Locale.US, "#%d · %.4f, %.4f — %d %s%s\n",
                        i + 1, cl.centerLat, cl.centerLon, cl.points.size(),
                        vi ? "ảnh" : "photos", tag));
            }
        }

        if (pts.isEmpty()) {
            PhotosAuroraModal.showMessage(activity,
                    PhotosI18n.t("Offline GPS Leak Audit", "Kiểm toán lộ tọa độ GPS"),
                    PhotosI18n.t("0 GPS leaks detected", "Không phát hiện lộ tọa độ GPS"),
                    sb.toString().trim(), false,
                    PhotosI18n.t("Close", "Đóng"), null, null, null, null, null);
            return;
        }
        PhotosAuroraModal.showMessage(activity,
                PhotosI18n.t("Offline GPS Leak Audit", "Kiểm toán lộ tọa độ GPS"),
                PhotosI18n.t(pts.size() + " photos with GPS \u2022 " + clusters.size() + " clusters",
                        pts.size() + " ảnh chứa GPS \u2022 " + clusters.size() + " cụm địa điểm"),
                sb.toString().trim(), false,
                PhotosI18n.t("Strip GPS", "Xóa riêng GPS"), () -> exportGpsStrippedCopiesAsync(activity, pts),
                PhotosI18n.t("Close", "Đóng"), null,
                PhotosI18n.t("Export GPX", "Xuất .GPX"), () -> {
                    final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
                    new Thread(() -> {
                        byte[] gpx = exportGpxXml(pts).getBytes(StandardCharsets.UTF_8);
                        String name = "PhotosX0R_Trip_" + System.currentTimeMillis() + ".gpx";
                        Uri saved = PhotosDocumentPdfEngine.saveDocumentToDownloads(appCtx, gpx, "application/gpx+xml", name);
                        activity.runOnUiThread(() -> Toast.makeText(activity,
                                saved != null
                                        ? PhotosI18n.t("Exported GPX to Downloads/PhotosX0R: " + name,
                                                "Đã xuất tệp .gpx vào Downloads/PhotosX0R: " + name)
                                        : PhotosI18n.t("GPX export failed", "Xuất .gpx thất bại"),
                                Toast.LENGTH_LONG).show());
                    }, "PhotosX0R-GpxExport").start();
                });
    }

    private static void exportGpsStrippedCopiesAsync(Activity activity, List<GpsPhotoPoint> pts) {
        final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
        Toast.makeText(activity,
                PhotosI18n.t("Stripping GPS tags losslessly (preserving camera EXIF)…",
                        "Đang tẩy riêng GPS không suy hao (giữ nguyên ngày & thông số máy)…"),
                Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            int ok = 0;
            int lim = Math.min(pts.size(), 40);
            ContentResolver cr = appCtx.getContentResolver();
            for (int i = 0; i < lim; i++) {
                GpsPhotoPoint p = pts.get(i);
                byte[] full = readBoundedBytes(cr, p.uri, PhotosExifScrubber.MAX_JPEG_BYTES);
                if (full == null) continue;
                byte[] stripped = stripGpsOnlyLossless(full);
                if (stripped != null) {
                    Uri saved = PhotosMotionPhotoEngine.saveToPublicMediaStore(
                            appCtx, stripped, "image/jpeg", "NoGPS_" + p.displayName, false);
                    if (saved != null) ok++;
                }
            }
            final int count = ok;
            activity.runOnUiThread(() -> Toast.makeText(activity,
                    PhotosI18n.t("Saved " + count + " GPS-free copies (camera EXIF preserved) in Pictures/PhotosX0R",
                            "Đã lưu " + count + " ảnh sạch GPS (giữ nguyên ngày & EXIF máy) tại Pictures/PhotosX0R"),
                    Toast.LENGTH_LONG).show());
        }, "PhotosX0R-StripGps").start();
    }

    public static void restoreTakeoutTreeAsync(Activity activity, Uri treeUri) {
        if (activity == null || treeUri == null) return;
        final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
        Toast.makeText(activity,
                PhotosI18n.t("Matching Google Takeout JSON sidecars & injecting EXIF…",
                        "Đang ghép tệp .json Google Takeout & nạp lại EXIF không suy hao…"),
                Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            int restored = 0;
            int matched = 0;
            try {
                ContentResolver cr = appCtx.getContentResolver();
                String docId = DocumentsContract.getTreeDocumentId(treeUri);
                Uri childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, docId);
                Map<String, Uri> jsonFiles = new HashMap<>();
                Map<String, Uri> mediaFiles = new HashMap<>();
                String[] cols = {
                        DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                        DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                        DocumentsContract.Document.COLUMN_MIME_TYPE
                };
                try (Cursor c = cr.query(childrenUri, cols, null, null, null)) {
                    if (c != null) {
                        while (c.moveToNext()) {
                            String cid = c.getString(0);
                            String name = c.getString(1);
                            String mime = c.getString(2);
                            if (cid == null || name == null) continue;
                            Uri itemUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, cid);
                            String lower = name.toLowerCase(Locale.ROOT);
                            if (lower.endsWith(".json")) {
                                jsonFiles.put(name, itemUri);
                            } else if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")
                                    || lower.endsWith(".mp4") || lower.endsWith(".mov") || lower.endsWith(".3gp")
                                    || lower.endsWith(".gif") || lower.endsWith(".png") || lower.endsWith(".webp")
                                    || "image/jpeg".equalsIgnoreCase(mime) || "video/mp4".equalsIgnoreCase(mime)
                                    || "image/gif".equalsIgnoreCase(mime) || "image/png".equalsIgnoreCase(mime)
                                    || "image/webp".equalsIgnoreCase(mime)) {
                                mediaFiles.put(name, itemUri);
                            }
                        }
                    }
                }

                for (Map.Entry<String, Uri> entry : mediaFiles.entrySet()) {
                    if (restored >= 120) break;
                    String matchJsonName = matchTakeoutJsonForPhoto(entry.getKey(), jsonFiles.keySet());
                    if (matchJsonName == null) continue;
                    matched++;
                    byte[] jsonRaw = readBoundedBytes(cr, jsonFiles.get(matchJsonName), 64 * 1024);
                    if (jsonRaw == null) continue;
                    TakeoutMetadata meta = parseTakeoutSidecarJson(new String(jsonRaw, StandardCharsets.UTF_8));
                    if (meta == null) continue;
                    String lower = entry.getKey().toLowerCase(Locale.ROOT);
                    if (meta.hasValidGps) {
                        long epochMs = meta.photoTakenEpochSec > 946684800L ? meta.photoTakenEpochSec * 1000L : System.currentTimeMillis();
                        PhotosUniversalMetadataEngine.CaptureGeoMetadata geoMeta =
                                PhotosUniversalMetadataEngine.CaptureGeoMetadata.simple(
                                        meta.latitude, meta.longitude, epochMs,
                                        PhotosGeoCaptureGuardian.getRealDeviceMake(),
                                        PhotosGeoCaptureGuardian.getRealDeviceModel(), "");
                        if (PhotosGeoCaptureGuardian.stampAnyUriToGalleryCopy(appCtx, entry.getValue(), geoMeta) != null) {
                            restored++;
                            continue;
                        }
                    }
                    if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) {
                        byte[] jpeg = readBoundedBytes(cr, entry.getValue(), PhotosExifScrubber.MAX_JPEG_BYTES);
                        if (jpeg == null) continue;
                        byte[] fixed = injectExifDateAndOptionalGps(
                                jpeg,
                                meta.exifDateTime,
                                meta.hasValidGps ? meta.latitude : null,
                                meta.hasValidGps ? meta.longitude : null
                        );
                        long epochMs = meta.photoTakenEpochSec > 946684800L ? meta.photoTakenEpochSec * 1000L : 0L;
                        if (fixed != null && PhotosMotionPhotoEngine.saveToPublicMediaStore(
                                appCtx, fixed, "image/jpeg", "Takeout_" + entry.getKey(), false, epochMs) != null) {
                            restored++;
                        }
                    }
                }
                PhotosHooks.recordHit("takeout_json_restored");
            } catch (Throwable e) {
                PhotosLogger.warn("Takeout SAF restore failed", e);
            }
            final int finalMatched = matched;
            final int finalRestored = restored;
            activity.runOnUiThread(() -> {
                if (!activity.isFinishing() && !activity.isDestroyed()) {
                    Toast.makeText(activity,
                            PhotosI18n.t("Takeout restore: matched " + finalMatched + ", restored " + finalRestored + " media files to PhotosX0R",
                                    "Khôi phục Takeout: khớp " + finalMatched + ", đã khôi phục " + finalRestored + " Ảnh/Video/GIF vào PhotosX0R"),
                            Toast.LENGTH_LONG).show();
                }
            });
        }, "PhotosX0R-TakeoutRestore").start();
    }

    private static boolean isZeroGeo(JSONObject geo) {
        return Math.abs(geo.optDouble("latitude", 0.0)) < 1e-6 && Math.abs(geo.optDouble("longitude", 0.0)) < 1e-6;
    }

    private static long parseLongFlexible(Object raw) {
        if (raw instanceof Number) return ((Number) raw).longValue();
        if (raw instanceof String) {
            try {
                return Long.parseLong(((String) raw).trim());
            } catch (NumberFormatException ignored) {
            }
        }
        return 0L;
    }

    private static byte[] readBoundedBytes(ContentResolver cr, Uri uri, int maxBytes) {
        if (cr == null || uri == null) return null;
        try (InputStream in = cr.openInputStream(uri);
             ByteArrayOutputStream bos = new ByteArrayOutputStream(Math.min(maxBytes, 16384))) {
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

    private static void writeSegment(ByteArrayOutputStream out, int marker, byte[] payload) {
        int segLen = payload.length + 2;
        out.write(0xFF);
        out.write(marker);
        out.write((segLen >> 8) & 0xFF);
        out.write(segLen & 0xFF);
        out.write(payload, 0, payload.length);
    }

    private static int readU16(byte[] b, int off, boolean le) {
        int b0 = b[off] & 0xFF;
        int b1 = b[off + 1] & 0xFF;
        return le ? (b0 | (b1 << 8)) : ((b0 << 8) | b1);
    }

    private static int readU32(byte[] b, int off, boolean le) {
        int b0 = b[off] & 0xFF;
        int b1 = b[off + 1] & 0xFF;
        int b2 = b[off + 2] & 0xFF;
        int b3 = b[off + 3] & 0xFF;
        return le ? (b0 | (b1 << 8) | (b2 << 16) | (b3 << 24))
                : ((b0 << 24) | (b1 << 16) | (b2 << 8) | b3);
    }

    private static void writeU16(byte[] b, int off, int v, boolean le) {
        if (le) {
            b[off] = (byte) (v & 0xFF);
            b[off + 1] = (byte) ((v >>> 8) & 0xFF);
        } else {
            b[off] = (byte) ((v >>> 8) & 0xFF);
            b[off + 1] = (byte) (v & 0xFF);
        }
    }

    private static void writeU32(byte[] b, int off, int v, boolean le) {
        if (le) {
            b[off] = (byte) (v & 0xFF);
            b[off + 1] = (byte) ((v >>> 8) & 0xFF);
            b[off + 2] = (byte) ((v >>> 16) & 0xFF);
            b[off + 3] = (byte) ((v >>> 24) & 0xFF);
        } else {
            b[off] = (byte) ((v >>> 24) & 0xFF);
            b[off + 1] = (byte) ((v >>> 16) & 0xFF);
            b[off + 2] = (byte) ((v >>> 8) & 0xFF);
            b[off + 3] = (byte) (v & 0xFF);
        }
    }

    private static void putU16LE(byte[] b, int off, int v) {
        writeU16(b, off, v, true);
    }

    private static void putU32LE(byte[] b, int off, int v) {
        writeU32(b, off, v, true);
    }

    private static void putIfdLE(byte[] b, int off, int tag, int type, int count, int valOrOff) {
        putU16LE(b, off, tag);
        putU16LE(b, off + 2, type);
        putU32LE(b, off + 4, count);
        putU32LE(b, off + 8, valOrOff);
    }
}
