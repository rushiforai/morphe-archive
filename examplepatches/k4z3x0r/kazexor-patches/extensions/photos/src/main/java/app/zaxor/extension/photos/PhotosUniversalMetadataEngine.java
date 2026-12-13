/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosUniversalMetadataEngine.java
// Java / Android API 26+ / Clean-room 100% Pure-Java Lossless Capture Location & Metadata Engine (JPEG, MP4/MOV, GIF89a, PNG, WebP)

package app.zaxor.extension.photos;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.CRC32;

/**
 * Clean-room, zero-dependency, 100% lossless multi-format capture metadata &amp; GPS engine built
 * specifically so Google Photos Cloud reliably recognizes capture location, address, map pin,
 * capture timestamp, and original camera hardware across ALL common media formats:
 * <ul>
 *   <li><b>JPEG ({@code .jpg/.jpeg}):</b> Non-destructive TIFF IFD0 relocation preserving 100% of
 *       existing camera EXIF / optics / Orientation / MakerNote / ICC / Ultra HDR gainmaps while
 *       injecting full {@code GPSInfoIFD} (lat/lon/alt/UTC timestamp) + {@code APP1 XMP} (city/address/date).</li>
 *   <li><b>MP4 / MOV / M4V / 3GP:</b> Lossless ISO BMFF box rewriter injecting {@code moov/udta/©xyz}
 *       (ISO 6709), {@code ©mak}/{@code ©mod}/{@code ©day}, QuickTime {@code moov/meta/keys+ilst}
 *       ({@code com.apple.quicktime.location.ISO6709} + make/model/creationdate), and {@code mvhd}
 *       creation_time, with automatic {@code stco}/{@code co64} chunk-offset adjustment and streaming
 *       file support for multi-gigabyte 4K/60fps HDR videos.</li>
 *   <li><b>GIF89a ({@code .gif}):</b> Lossless Adobe XMP Specification Part 3 Application Extension
 *       ({@code 0x21 0xFF 0x0B "XMP DataXMP"} + UTF-8 RDF/XML + exact 258-byte Magic Trailer) plus
 *       optional GIF Comment Extension while keeping every LZW frame byte-for-byte untouched.</li>
 *   <li><b>PNG ({@code .png}):</b> Lossless PNG {@code eXIf} chunk (raw TIFF + CRC-32) and
 *       {@code iTXt} XMP chunk ({@code XML:com.adobe.xmp} + CRC-32).</li>
 *   <li><b>WebP ({@code .webp}):</b> Lossless RIFF container rewriter upgrading simple {@code VP8}/{@code VP8L}
 *       streams to {@code VP8X} (exact parsed bitstream canvas size + EXIF/XMP flags) and appending
 *       padded {@code EXIF} + {@code XMP } chunks.</li>
 * </ul>
 */
@SuppressWarnings("unused")
public final class PhotosUniversalMetadataEngine {

    public static final String FMT_JPEG = "JPEG";
    public static final String FMT_MP4 = "MP4";
    public static final String FMT_GIF = "GIF";
    public static final String FMT_PNG = "PNG";
    public static final String FMT_WEBP = "WEBP";
    public static final String FMT_UNKNOWN = "UNKNOWN";

    private static final long MAC_EPOCH_OFFSET_SEC = 2082844800L; // 1904-01-01 to 1970-01-01
    private static final int MAX_MOOV_BYTES = 48 * 1024 * 1024;
    private static final int MAX_IFD_ENTRIES = 96;
    private static final byte[] PNG_SIG = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A};
    private static final byte[] XMP_APP1_HEADER = "http://ns.adobe.com/xap/1.0/\0".getBytes(StandardCharsets.ISO_8859_1);
    private static final byte[] GIF_XMP_APP_ID = "XMP DataXMP".getBytes(StandardCharsets.ISO_8859_1);
    private static final byte[] GIF_XMP_MAGIC_TRAILER = buildGifXmpMagicTrailer();

    private static final Pattern ISO6709_PATTERN = Pattern.compile(
            "([+-]\\d{1,2}(?:\\.\\d+)?)([+-]\\d{1,3}(?:\\.\\d+)?)([+-]\\d+(?:\\.\\d+)?)?/?"
    );
    private static final Pattern XMP_GPS_LAT_PATTERN = Pattern.compile(
            "exif:GPSLatitude(?:=\"([^\"]+)\"|>([^<]+)<)"
    );
    private static final Pattern XMP_GPS_LON_PATTERN = Pattern.compile(
            "exif:GPSLongitude(?:=\"([^\"]+)\"|>([^<]+)<)"
    );
    private static final Pattern XMP_DATE_PATTERN = Pattern.compile(
            "(?:exif:DateTimeOriginal|xmp:CreateDate|photoshop:DateCreated)(?:=\"([^\"]+)\"|>([^<]+)<)"
    );
    private static final Pattern XMP_MODEL_PATTERN = Pattern.compile(
            "tiff:Model(?:=\"([^\"]+)\"|>([^<]+)<)"
    );
    private static final Pattern XMP_MAKE_PATTERN = Pattern.compile(
            "tiff:Make(?:=\"([^\"]+)\"|>([^<]+)<)"
    );
    private static final Pattern XMP_CITY_PATTERN = Pattern.compile(
            "(?:photoshop:City|Iptc4xmpCore:Location)(?:=\"([^\"]+)\"|>([^<]+)<)"
    );

    public static final class CaptureGeoMetadata {
        public final double latitude;
        public final double longitude;
        public final boolean hasAltitude;
        public final double altitudeMeters;
        public final long captureEpochMs;
        public final String tzOffset;
        public final String cameraMake;
        public final String cameraModel;
        public final String placeName;
        public final String city;
        public final String state;
        public final String country;
        public final String countryCode;

        public CaptureGeoMetadata(
                double latitude,
                double longitude,
                boolean hasAltitude,
                double altitudeMeters,
                long captureEpochMs,
                String tzOffset,
                String cameraMake,
                String cameraModel,
                String placeName,
                String city,
                String state,
                String country,
                String countryCode
        ) {
            this.latitude = latitude;
            this.longitude = longitude;
            this.hasAltitude = hasAltitude && !Double.isNaN(altitudeMeters) && !Double.isInfinite(altitudeMeters);
            this.altitudeMeters = this.hasAltitude ? altitudeMeters : 0.0;
            this.captureEpochMs = captureEpochMs > 0L ? captureEpochMs : System.currentTimeMillis();
            this.tzOffset = sanitizeTzOffset(tzOffset);
            this.cameraMake = sanitizeAsciiTag(cameraMake, 64);
            this.cameraModel = sanitizeAsciiTag(cameraModel, 64);
            this.placeName = placeName != null ? placeName.trim() : "";
            this.city = city != null ? city.trim() : "";
            this.state = state != null ? state.trim() : "";
            this.country = country != null ? country.trim() : "";
            this.countryCode = countryCode != null ? countryCode.trim().toUpperCase(Locale.ROOT) : "";
        }

        public boolean hasValidGps() {
            return !Double.isNaN(latitude) && !Double.isNaN(longitude)
                    && !Double.isInfinite(latitude) && !Double.isInfinite(longitude)
                    && Math.abs(latitude) <= 90.0 && Math.abs(longitude) <= 180.0
                    && (Math.abs(latitude) > 1e-6 || Math.abs(longitude) > 1e-6);
        }

        public static CaptureGeoMetadata simple(double lat, double lon, long epochMs,
                String make, String model, String placeName) {
            return new CaptureGeoMetadata(
                    lat, lon, false, 0.0, epochMs, currentLocalTzOffset(epochMs),
                    make, model, placeName, placeName, "", "", ""
            );
        }
    }

    public static final class ExtractedMetadata {
        public final String format;
        public final boolean hasGps;
        public final double latitude;
        public final double longitude;
        public final String captureDate;
        public final String cameraMake;
        public final String cameraModel;
        public final String placeLabel;
        public final boolean hasExifOrAtom;
        public final boolean hasXmp;

        public ExtractedMetadata(String format, boolean hasGps, double latitude, double longitude,
                String captureDate, String cameraMake, String cameraModel, String placeLabel,
                boolean hasExifOrAtom, boolean hasXmp) {
            this.format = format != null ? format : FMT_UNKNOWN;
            this.hasGps = hasGps;
            this.latitude = latitude;
            this.longitude = longitude;
            this.captureDate = captureDate != null ? captureDate : "";
            this.cameraMake = cameraMake != null ? cameraMake : "";
            this.cameraModel = cameraModel != null ? cameraModel : "";
            this.placeLabel = placeLabel != null ? placeLabel : "";
            this.hasExifOrAtom = hasExifOrAtom;
            this.hasXmp = hasXmp;
        }

        public boolean isCloudLocationReady() {
            return hasGps && (Math.abs(latitude) > 1e-6 || Math.abs(longitude) > 1e-6);
        }
    }

    private PhotosUniversalMetadataEngine() {
    }

    // -------------------------------------------------------------------------
    // 1. Format Detection & Unified Entry Points
    // -------------------------------------------------------------------------

    public static String detectFormat(byte[] data) {
        if (data == null || data.length < 12) return FMT_UNKNOWN;
        if ((data[0] & 0xFF) == 0xFF && (data[1] & 0xFF) == 0xD8) {
            return FMT_JPEG;
        }
        if (matchesPrefix(data, 0, PNG_SIG)) {
            return FMT_PNG;
        }
        if (data[0] == 'G' && data[1] == 'I' && data[2] == 'F' && data[3] == '8'
                && (data[4] == '7' || data[4] == '9') && data[5] == 'a') {
            return FMT_GIF;
        }
        if (data[0] == 'R' && data[1] == 'I' && data[2] == 'F' && data[3] == 'F'
                && data[8] == 'W' && data[9] == 'E' && data[10] == 'B' && data[11] == 'P') {
            return FMT_WEBP;
        }
        if (data[4] == 'f' && data[5] == 't' && data[6] == 'y' && data[7] == 'p') {
            return FMT_MP4;
        }
        if (data[4] == 'm' && data[5] == 'o' && data[6] == 'o' && data[7] == 'v') {
            return FMT_MP4;
        }
        if (data[4] == 'w' && data[5] == 'i' && data[6] == 'd' && data[7] == 'e') {
            return FMT_MP4;
        }
        return FMT_UNKNOWN;
    }

    /** Unified lossless metadata injector supporting JPEG, MP4/MOV, GIF89a, PNG, and WebP. */
    public static byte[] injectMetadataLossless(byte[] data, CaptureGeoMetadata meta) {
        if (data == null || meta == null || !meta.hasValidGps()) return null;
        String fmt = detectFormat(data);
        if (FMT_JPEG.equals(fmt)) return injectJpegMetadataLossless(data, meta);
        if (FMT_MP4.equals(fmt)) return injectMp4MetadataLossless(data, meta);
        if (FMT_GIF.equals(fmt)) return injectGifMetadataLossless(data, meta);
        if (FMT_PNG.equals(fmt)) return injectPngMetadataLossless(data, meta);
        if (FMT_WEBP.equals(fmt)) return injectWebpMetadataLossless(data, meta);
        return null;
    }

    /** Unified metadata reader supporting JPEG, MP4/MOV, GIF89a, PNG, and WebP. */
    public static ExtractedMetadata extractMetadata(byte[] data) {
        if (data == null || data.length < 12) {
            return new ExtractedMetadata(FMT_UNKNOWN, false, 0.0, 0.0, "", "", "", "", false, false);
        }
        String fmt = detectFormat(data);
        if (FMT_JPEG.equals(fmt)) return extractJpegMetadata(data);
        if (FMT_MP4.equals(fmt)) return extractMp4Metadata(data);
        if (FMT_GIF.equals(fmt)) return extractGifMetadata(data);
        if (FMT_PNG.equals(fmt)) return extractPngMetadata(data);
        if (FMT_WEBP.equals(fmt)) return extractWebpMetadata(data);
        return new ExtractedMetadata(FMT_UNKNOWN, false, 0.0, 0.0, "", "", "", "", false, false);
    }

    // -------------------------------------------------------------------------
    // 2. Shared ISO 6709, XMP RDF & Complete TIFF EXIF Payload Builders
    // -------------------------------------------------------------------------

    /** Formats coordinates per ISO 6709 / QuickTime {@code ©xyz} (e.g. {@code +10.7769+106.7009+012.500/}). */
    public static String formatIso6709(double lat, double lon, boolean hasAlt, double altMeters) {
        String latStr = String.format(Locale.US, "%+08.4f", lat);
        String lonStr = String.format(Locale.US, "%+09.4f", lon);
        if (hasAlt) {
            String altStr = String.format(Locale.US, "%+08.3f", altMeters);
            return latStr + lonStr + altStr + "/";
        }
        return latStr + lonStr + "/";
    }

    /** Parses ISO 6709 coordinate strings like {@code +10.7769+106.7009/} or {@code +10.7769+106.7009+012.5/}. */
    public static PhotosTakeoutAndGpsEngine.GpsCoord parseIso6709(String raw) {
        if (raw == null || raw.trim().isEmpty()) return null;
        Matcher m = ISO6709_PATTERN.matcher(raw.trim());
        if (!m.find()) return null;
        try {
            double lat = Double.parseDouble(m.group(1));
            double lon = Double.parseDouble(m.group(2));
            if (Math.abs(lat) > 90.0 || Math.abs(lon) > 180.0
                    || (Math.abs(lat) < 1e-6 && Math.abs(lon) < 1e-6)) {
                return null;
            }
            return new PhotosTakeoutAndGpsEngine.GpsCoord(lat, lon);
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    /** Formats a decimal degree into Adobe XMP GPSCoordinate format ({@code DDD,MM.mmmmN}). */
    public static String formatXmpGpsCoord(double value, boolean isLatitude) {
        char hemi = isLatitude ? (value >= 0.0 ? 'N' : 'S') : (value >= 0.0 ? 'E' : 'W');
        double abs = Math.abs(value);
        int deg = (int) Math.floor(abs);
        double min = (abs - deg) * 60.0;
        if (min >= 59.99995) {
            deg++;
            min = 0.0;
        }
        return String.format(Locale.US, "%d,%.4f%c", deg, min, hemi);
    }

    /** Parses Adobe XMP GPSCoordinate ({@code 10,46.6134N} or {@code 10,46,36.8N} or decimal {@code 10.7769}). */
    public static Double parseXmpGpsCoord(String raw) {
        if (raw == null) return null;
        String s = raw.trim();
        if (s.isEmpty()) return null;
        char last = s.charAt(s.length() - 1);
        double sign = 1.0;
        if (last == 'S' || last == 's' || last == 'W' || last == 'w') {
            sign = -1.0;
            s = s.substring(0, s.length() - 1).trim();
        } else if (last == 'N' || last == 'n' || last == 'E' || last == 'e') {
            s = s.substring(0, s.length() - 1).trim();
        }
        try {
            if (!s.contains(",")) {
                return sign * Double.parseDouble(s);
            }
            String[] parts = s.split(",");
            if (parts.length == 2) {
                double d = Double.parseDouble(parts[0].trim());
                double m = Double.parseDouble(parts[1].trim());
                return sign * (d + m / 60.0);
            }
            if (parts.length == 3) {
                double d = Double.parseDouble(parts[0].trim());
                double m = Double.parseDouble(parts[1].trim());
                double sec = Double.parseDouble(parts[2].trim());
                return sign * (d + m / 60.0 + sec / 3600.0);
            }
        } catch (NumberFormatException ignored) {
        }
        return null;
    }

    public static String formatExifDateTime(long epochMs, String tzOffset) {
        TimeZone tz = TimeZone.getTimeZone("GMT" + sanitizeTzOffset(tzOffset));
        Calendar cal = Calendar.getInstance(tz);
        cal.setTimeInMillis(epochMs);
        return String.format(Locale.US, "%04d:%02d:%02d %02d:%02d:%02d",
                cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH),
                cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), cal.get(Calendar.SECOND));
    }

    public static String formatIso8601DateTime(long epochMs, String tzOffset) {
        String off = sanitizeTzOffset(tzOffset);
        TimeZone tz = TimeZone.getTimeZone("GMT" + off);
        Calendar cal = Calendar.getInstance(tz);
        cal.setTimeInMillis(epochMs);
        return String.format(Locale.US, "%04d-%02d-%02dT%02d:%02d:%02d%s",
                cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH),
                cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), cal.get(Calendar.SECOND), off);
    }

    public static String formatUtcIso8601(long epochMs) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(epochMs);
        return String.format(Locale.US, "%04d-%02d-%02dT%02d:%02d:%02dZ",
                cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH),
                cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), cal.get(Calendar.SECOND));
    }

    public static String currentLocalTzOffset(long epochMs) {
        int offMs = TimeZone.getDefault().getOffset(epochMs);
        char sign = offMs >= 0 ? '+' : '-';
        int totalMin = Math.abs(offMs) / 60000;
        return String.format(Locale.US, "%c%02d:%02d", sign, totalMin / 60, totalMin % 60);
    }

    /** Builds a spec-compliant Adobe XMP RDF/XML packet parsed natively by Google Photos, ExifTool &amp; Adobe tools. */
    public static byte[] buildXmpPacketBytes(CaptureGeoMetadata meta) {
        StringBuilder sb = new StringBuilder(1024);
        sb.append("<?xpacket begin=\"\uFEFF\" id=\"W5M0MpCehiHzreSzNTczkc9d\"?>\n");
        sb.append("<x:xmpmeta xmlns:x=\"adobe:ns:meta/\" x:xmptk=\"KazeXor Photos Aurora\">\n");
        sb.append(" <rdf:RDF xmlns:rdf=\"http://www.w3.org/1999/02/22-rdf-syntax-ns#\">\n");
        sb.append("  <rdf:Description rdf:about=\"\"\n");
        sb.append("    xmlns:exif=\"http://ns.adobe.com/exif/1.0/\"\n");
        sb.append("    xmlns:tiff=\"http://ns.adobe.com/tiff/1.0/\"\n");
        sb.append("    xmlns:xmp=\"http://ns.adobe.com/xap/1.0/\"\n");
        sb.append("    xmlns:photoshop=\"http://ns.adobe.com/photoshop/1.0/\"\n");
        sb.append("    xmlns:Iptc4xmpCore=\"http://iptc.org/std/Iptc4xmpCore/1.0/xmlns/\"\n");
        sb.append("    exif:GPSVersionID=\"2.3.0.0\"\n");
        sb.append("    exif:GPSMapDatum=\"WGS-84\"\n");
        if (meta.hasValidGps()) {
            sb.append("    exif:GPSLatitude=\"").append(formatXmpGpsCoord(meta.latitude, true)).append("\"\n");
            sb.append("    exif:GPSLongitude=\"").append(formatXmpGpsCoord(meta.longitude, false)).append("\"\n");
            if (meta.hasAltitude) {
                int altRef = meta.altitudeMeters >= 0.0 ? 0 : 1;
                long altX10 = Math.round(Math.abs(meta.altitudeMeters) * 10.0);
                sb.append("    exif:GPSAltitudeRef=\"").append(altRef).append("\"\n");
                sb.append("    exif:GPSAltitude=\"").append(altX10).append("/10\"\n");
            }
            sb.append("    exif:GPSTimeStamp=\"").append(formatUtcIso8601(meta.captureEpochMs)).append("\"\n");
        }
        String isoLocal = formatIso8601DateTime(meta.captureEpochMs, meta.tzOffset);
        sb.append("    exif:DateTimeOriginal=\"").append(isoLocal).append("\"\n");
        sb.append("    xmp:CreateDate=\"").append(isoLocal).append("\"\n");
        sb.append("    photoshop:DateCreated=\"").append(isoLocal).append("\"\n");
        if (!meta.cameraMake.isEmpty()) {
            sb.append("    tiff:Make=\"").append(escapeXml(meta.cameraMake)).append("\"\n");
        }
        if (!meta.cameraModel.isEmpty()) {
            sb.append("    tiff:Model=\"").append(escapeXml(meta.cameraModel)).append("\"\n");
        }
        if (!meta.city.isEmpty()) {
            sb.append("    photoshop:City=\"").append(escapeXml(meta.city)).append("\"\n");
        }
        if (!meta.state.isEmpty()) {
            sb.append("    photoshop:State=\"").append(escapeXml(meta.state)).append("\"\n");
        }
        if (!meta.country.isEmpty()) {
            sb.append("    photoshop:Country=\"").append(escapeXml(meta.country)).append("\"\n");
        }
        if (!meta.countryCode.isEmpty()) {
            sb.append("    Iptc4xmpCore:CountryCode=\"").append(escapeXml(meta.countryCode)).append("\"\n");
        }
        if (!meta.placeName.isEmpty()) {
            sb.append("    Iptc4xmpCore:Location=\"").append(escapeXml(meta.placeName)).append("\"\n");
        }
        sb.append("    xmp:CreatorTool=\"KazeXor Photos Aurora\"/>\n");
        sb.append(" </rdf:RDF>\n");
        sb.append("</x:xmpmeta>\n");
        sb.append("<?xpacket end=\"w\"?>");
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    /**
     * Builds a rich, spec-compliant Little-Endian TIFF block containing IFD0 (Make, Model,
     * Orientation, DateTime, ExifIFD, GPSInfoIFD), ExifIFD (DateTimeOriginal, DateTimeDigitized,
     * OffsetTimeOriginal), and full GPSInfoIFD (Version, Lat, Lon, Alt, UTC TimeStamp, DateStamp).
     */
    public static byte[] buildFullTiffExifBytes(CaptureGeoMetadata meta, int orientation) {
        ByteArrayOutputStream tiff = new ByteArrayOutputStream(512);
        // Header (8B)
        tiff.write('I');
        tiff.write('I');
        writeU16LE(tiff, 0x002A);
        writeU32LE(tiff, 8);

        String exifDt = formatExifDateTime(meta.captureEpochMs, meta.tzOffset);
        String make = !meta.cameraMake.isEmpty() ? meta.cameraMake : "Android";
        String model = !meta.cameraModel.isEmpty() ? meta.cameraModel : "Camera";
        int orient = (orientation >= 1 && orientation <= 8) ? orientation : 1;

        List<TiffEntry> ifd0 = new ArrayList<>();
        ifd0.add(TiffEntry.ascii(0x010F, make));
        ifd0.add(TiffEntry.ascii(0x0110, model));
        ifd0.add(TiffEntry.shortVal(0x0112, orient));
        ifd0.add(TiffEntry.ascii(0x0132, exifDt));

        List<TiffEntry> exifIfd = new ArrayList<>();
        exifIfd.add(TiffEntry.ascii(0x9003, exifDt));          // DateTimeOriginal
        exifIfd.add(TiffEntry.ascii(0x9004, exifDt));          // DateTimeDigitized
        exifIfd.add(TiffEntry.ascii(0x9011, meta.tzOffset));   // OffsetTimeOriginal
        exifIfd.add(TiffEntry.ascii(0x9012, meta.tzOffset));   // OffsetTimeDigitized

        List<TiffEntry> gpsIfd = buildGpsIfdEntries(meta);

        // Reserve placeholders for ExifIFD (0x8769) and GPSInfoIFD (0x8825)
        int ifd0Count = ifd0.size() + 2;
        int ifd0Size = 2 + ifd0Count * 12 + 4;
        int exifIfdSize = 2 + exifIfd.size() * 12 + 4;
        int gpsIfdSize = 2 + gpsIfd.size() * 12 + 4;

        int ifd0Start = 8;
        int exifIfdStart = ifd0Start + ifd0Size;
        int gpsIfdStart = exifIfdStart + exifIfdSize;
        int dataStart = gpsIfdStart + gpsIfdSize;

        ifd0.add(TiffEntry.longVal(0x8769, exifIfdStart));
        ifd0.add(TiffEntry.longVal(0x8825, gpsIfdStart));

        ByteArrayOutputStream heap = new ByteArrayOutputStream(256);
        byte[] ifd0Bytes = serializeIfd(ifd0, dataStart, heap);
        byte[] exifBytes = serializeIfd(exifIfd, dataStart, heap);
        byte[] gpsBytes = serializeIfd(gpsIfd, dataStart, heap);

        writeBytes(tiff, ifd0Bytes);
        writeBytes(tiff, exifBytes);
        writeBytes(tiff, gpsBytes);
        writeBytes(tiff, heap.toByteArray());
        return tiff.toByteArray();
    }

    private static List<TiffEntry> buildGpsIfdEntries(CaptureGeoMetadata meta) {
        List<TiffEntry> gps = new ArrayList<>();
        // 0x0000 GPSVersionID = 2.3.0.0 (4 inline bytes)
        gps.add(TiffEntry.bytes4(0x0000, new byte[]{2, 3, 0, 0}));
        gps.add(TiffEntry.ascii(0x0001, meta.latitude >= 0.0 ? "N" : "S"));
        gps.add(TiffEntry.dmsRationals(0x0002, Math.abs(meta.latitude)));
        gps.add(TiffEntry.ascii(0x0003, meta.longitude >= 0.0 ? "E" : "W"));
        gps.add(TiffEntry.dmsRationals(0x0004, Math.abs(meta.longitude)));
        if (meta.hasAltitude) {
            gps.add(TiffEntry.byte1(0x0005, meta.altitudeMeters >= 0.0 ? 0 : 1));
            gps.add(TiffEntry.singleRational(0x0006, Math.round(Math.abs(meta.altitudeMeters) * 100.0), 100));
        }
        Calendar utc = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        utc.setTimeInMillis(meta.captureEpochMs);
        gps.add(TiffEntry.threeRationals(0x0007,
                utc.get(Calendar.HOUR_OF_DAY), 1,
                utc.get(Calendar.MINUTE), 1,
                utc.get(Calendar.SECOND), 1));
        String gpsDate = String.format(Locale.US, "%04d:%02d:%02d",
                utc.get(Calendar.YEAR), utc.get(Calendar.MONTH) + 1, utc.get(Calendar.DAY_OF_MONTH));
        gps.add(TiffEntry.ascii(0x001D, gpsDate));
        return gps;
    }

    // -------------------------------------------------------------------------
    // 3. JPEG Lossless Non-Destructive EXIF + XMP Injection & Extraction
    // -------------------------------------------------------------------------

    /**
     * Losslessly injects full GPS + Capture Info into a JPEG:
     * <ul>
     *   <li>If valid {@code APP1 Exif} already exists, relocates only {@code IFD0} to EOF of the
     *       TIFF block and appends {@code GPSInfoIFD} — preserving 100% of existing optics, ISO,
     *       MakerNotes, Orientation, and Thumbnail untouched.</li>
     *   <li>Also inserts/updates {@code APP1 XMP} (while leaving Ultra HDR {@code GContainer} XMP
     *       untouched so 10-bit gainmaps never break).</li>
     * </ul>
     */
    public static byte[] injectJpegMetadataLossless(byte[] jpeg, CaptureGeoMetadata meta) {
        if (jpeg == null || jpeg.length < 4 || meta == null || !meta.hasValidGps()) return null;
        if ((jpeg[0] & 0xFF) != 0xFF || (jpeg[1] & 0xFF) != 0xD8) return null;

        byte[] xmpBytes = buildXmpPacketBytes(meta);
        byte[] app1XmpPayload = concat(XMP_APP1_HEADER, xmpBytes);

        ByteArrayOutputStream out = new ByteArrayOutputStream(jpeg.length + 2048);
        out.write(0xFF);
        out.write(0xD8);

        int pos = 2;
        int len = jpeg.length;
        boolean exifWritten = false;
        boolean xmpWritten = false;

        while (pos < len) {
            if ((jpeg[pos] & 0xFF) != 0xFF) return null;
            int markerStart = pos;
            while (pos < len && (jpeg[pos] & 0xFF) == 0xFF) pos++;
            if (pos >= len) return null;
            int marker = jpeg[pos++] & 0xFF;
            if (marker == 0x00) return null;
            if (marker == 0xDA || marker == 0xD9) {
                if (!exifWritten) {
                    writeJpegApp1Exif(out, buildFullTiffExifBytes(meta, 1));
                    exifWritten = true;
                }
                if (!xmpWritten) {
                    writeJpegSegment(out, 0xE1, app1XmpPayload);
                    xmpWritten = true;
                }
                out.write(jpeg, markerStart, len - markerStart);
                PhotosHooks.recordHit("universal_meta_jpeg_stamped");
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

            boolean isApp1Exif = marker == 0xE1 && segLen >= 16
                    && jpeg[pos + 2] == 'E' && jpeg[pos + 3] == 'x'
                    && jpeg[pos + 4] == 'i' && jpeg[pos + 5] == 'f'
                    && jpeg[pos + 6] == 0 && jpeg[pos + 7] == 0;
            boolean isApp1Xmp = marker == 0xE1 && segLen > 2 + XMP_APP1_HEADER.length
                    && matchesPrefix(jpeg, pos + 2, XMP_APP1_HEADER);

            if (isApp1Exif) {
                if (!exifWritten) {
                    byte[] existingTiff = Arrays.copyOfRange(jpeg, pos + 8, pos + segLen);
                    byte[] patchedTiff = patchExistingTiffWithGps(existingTiff, meta);
                    if (patchedTiff == null || patchedTiff.length + 8 > 65533) {
                        patchedTiff = buildFullTiffExifBytes(meta, 1);
                    }
                    writeJpegApp1Exif(out, patchedTiff);
                    exifWritten = true;
                }
            } else if (isApp1Xmp) {
                String existingXmp = new String(jpeg, pos + 2 + XMP_APP1_HEADER.length,
                        segLen - 2 - XMP_APP1_HEADER.length, StandardCharsets.UTF_8);
                // Preserve Ultra HDR (hdrgm / GainMap / GContainer) & Motion Photo XMP packets intact
                if (existingXmp.contains("hdrgm:") || existingXmp.contains("hdr-gain-map")
                        || existingXmp.contains("GainMap") || existingXmp.contains("MotionPhoto")
                        || existingXmp.contains("GContainer")) {
                    out.write(0xFF);
                    out.write(marker);
                    out.write(jpeg, pos, segLen);
                    xmpWritten = true;
                } else if (!xmpWritten) {
                    writeJpegSegment(out, 0xE1, app1XmpPayload);
                    xmpWritten = true;
                }
            } else {
                if (!exifWritten && marker != 0xE0) {
                    writeJpegApp1Exif(out, buildFullTiffExifBytes(meta, 1));
                    exifWritten = true;
                }
                if (!xmpWritten && exifWritten && marker != 0xE0) {
                    writeJpegSegment(out, 0xE1, app1XmpPayload);
                    xmpWritten = true;
                }
                out.write(0xFF);
                out.write(marker);
                out.write(jpeg, pos, segLen);
            }
            pos += segLen;
        }
        return null;
    }

    /**
     * Non-destructively appends a fresh {@code GPSInfoIFD} + relocated {@code IFD0} at the tail of
     * an existing TIFF payload and redirects only the 4-byte IFD0 header pointer, keeping all
     * original ExifIFD/MakerNote/Thumbnail offsets 100% intact.
     */
    static byte[] patchExistingTiffWithGps(byte[] origTiff, CaptureGeoMetadata meta) {
        if (origTiff == null || origTiff.length < 16 || origTiff.length > 60000) return null;
        boolean le = origTiff[0] == 'I' && origTiff[1] == 'I';
        boolean be = origTiff[0] == 'M' && origTiff[1] == 'M';
        if (!le && !be) return null;
        if (readU16(origTiff, 2, le) != 0x002A) return null;
        long ifd0OffL = readU32(origTiff, 4, le) & 0xFFFFFFFFL;
        if (ifd0OffL < 8L || ifd0OffL + 2L > origTiff.length) return null;

        int ifd0Off = (int) ifd0OffL;
        int origCount = readU16(origTiff, ifd0Off, le);
        if (origCount < 0 || origCount > MAX_IFD_ENTRIES) return null;
        int entriesEnd = ifd0Off + 2 + origCount * 12;
        if (entriesEnd + 4 > origTiff.length) return null;
        int nextIfdPointer = readU32(origTiff, entriesEnd, le);

        List<byte[]> keptRawEntries = new ArrayList<>();
        boolean hasMake = false;
        boolean hasModel = false;
        boolean hasDateTime = false;
        for (int i = 0; i < origCount; i++) {
            int ep = ifd0Off + 2 + i * 12;
            int tag = readU16(origTiff, ep, le);
            if (tag == 0x8825) continue; // replace old GPSInfoIFD pointer
            if (tag == 0x010F) hasMake = true;
            if (tag == 0x0110) hasModel = true;
            if (tag == 0x0132) hasDateTime = true;
            keptRawEntries.add(Arrays.copyOfRange(origTiff, ep, ep + 12));
        }

        // Pad original TIFF to even boundary
        int baseLen = (origTiff.length + 1) & ~1;
        List<TiffEntry> extraIfd0 = new ArrayList<>();
        if (!hasMake && !meta.cameraMake.isEmpty()) extraIfd0.add(TiffEntry.ascii(0x010F, meta.cameraMake));
        if (!hasModel && !meta.cameraModel.isEmpty()) extraIfd0.add(TiffEntry.ascii(0x0110, meta.cameraModel));
        if (!hasDateTime) extraIfd0.add(TiffEntry.ascii(0x0132, formatExifDateTime(meta.captureEpochMs, meta.tzOffset)));

        List<TiffEntry> gpsEntries = buildGpsIfdEntries(meta);
        int newIfd0Count = keptRawEntries.size() + extraIfd0.size() + 1; // +1 for 0x8825
        int newIfd0Off = baseLen;
        int newIfd0Size = 2 + newIfd0Count * 12 + 4;
        int gpsIfdOff = newIfd0Off + newIfd0Size;
        int gpsIfdSize = 2 + gpsEntries.size() * 12 + 4;
        int heapBase = gpsIfdOff + gpsIfdSize;

        ByteArrayOutputStream heap = new ByteArrayOutputStream(256);
        List<byte[]> allIfd0Raw = new ArrayList<>(keptRawEntries);
        for (TiffEntry e : extraIfd0) {
            allIfd0Raw.add(encodeEntryRaw(e, heapBase, heap, le));
        }
        allIfd0Raw.add(encodeEntryRaw(TiffEntry.longVal(0x8825, gpsIfdOff), heapBase, heap, le));

        // TIFF 6.0 requires IFD entries sorted ascending by tag ID
        Collections.sort(allIfd0Raw, new Comparator<byte[]>() {
            @Override
            public int compare(byte[] a, byte[] b) {
                return Integer.compare(readU16(a, 0, le), readU16(b, 0, le));
            }
        });

        byte[] gpsIfdBytes = serializeIfdEndian(gpsEntries, heapBase, heap, le);

        ByteArrayOutputStream out = new ByteArrayOutputStream(heapBase + heap.size() + 16);
        out.write(origTiff, 0, origTiff.length);
        if ((origTiff.length & 1) != 0) out.write(0);
        writeU16(out, allIfd0Raw.size(), le);
        for (byte[] rawEntry : allIfd0Raw) {
            out.write(rawEntry, 0, 12);
        }
        writeU32(out, nextIfdPointer, le);
        writeBytes(out, gpsIfdBytes);
        writeBytes(out, heap.toByteArray());

        byte[] result = out.toByteArray();
        writeU32Arr(result, 4, newIfd0Off, le);
        return result;
    }

    private static ExtractedMetadata extractJpegMetadata(byte[] jpeg) {
        PhotosTakeoutAndGpsEngine.GpsCoord gps = PhotosTakeoutAndGpsEngine.extractGpsCoordinates(jpeg);
        PhotosExifScrubber.CameraMetadata cam = PhotosExifScrubber.extractCameraMetadata(jpeg);
        String xmp = extractJpegXmpString(jpeg);
        ExtractedMetadata fromXmp = parseXmpString(FMT_JPEG, xmp);

        boolean hasGps = gps != null || fromXmp.hasGps;
        double lat = gps != null ? gps.latitude : fromXmp.latitude;
        double lon = gps != null ? gps.longitude : fromXmp.longitude;
        String date = (cam != null && !cam.dateTimeOriginal.isEmpty()) ? cam.dateTimeOriginal : fromXmp.captureDate;
        String make = (cam != null && !cam.make.isEmpty()) ? cam.make : fromXmp.cameraMake;
        String model = (cam != null && !cam.model.isEmpty()) ? cam.model : fromXmp.cameraModel;
        return new ExtractedMetadata(FMT_JPEG, hasGps, lat, lon, date, make, model,
                fromXmp.placeLabel, cam != null && cam.hasExif, xmp != null && !xmp.isEmpty());
    }

    private static String extractJpegXmpString(byte[] d) {
        int pos = 2;
        int len = d.length;
        while (pos + 4 <= len) {
            if ((d[pos] & 0xFF) != 0xFF) break;
            while (pos < len && (d[pos] & 0xFF) == 0xFF) pos++;
            if (pos >= len) break;
            int marker = d[pos++] & 0xFF;
            if (marker == 0xDA || marker == 0xD9 || marker == 0x00) break;
            if (marker == 0x01 || (marker >= 0xD0 && marker <= 0xD8)) continue;
            if (pos + 2 > len) break;
            int segLen = ((d[pos] & 0xFF) << 8) | (d[pos + 1] & 0xFF);
            if (segLen < 2 || pos + segLen > len) break;
            if (marker == 0xE1 && segLen > 2 + XMP_APP1_HEADER.length
                    && matchesPrefix(d, pos + 2, XMP_APP1_HEADER)) {
                return new String(d, pos + 2 + XMP_APP1_HEADER.length,
                        segLen - 2 - XMP_APP1_HEADER.length, StandardCharsets.UTF_8);
            }
            pos += segLen;
        }
        return null;
    }

    // -------------------------------------------------------------------------
    // 4. MP4 / MOV / M4V / 3GP Lossless ISO BMFF Atom Rewriter (In-Memory + Streaming 4K File)
    // -------------------------------------------------------------------------

    /**
     * Losslessly injects ISO 6709 GPS ({@code moov/udta/©xyz} + {@code moov/meta/keys+ilst}),
     * capture timestamp ({@code mvhd} + {@code ©day}), and real device Make/Model ({@code ©mak}/{@code ©mod})
     * into an MP4/MOV/3GP byte buffer, automatically adjusting {@code stco}/{@code co64} chunk offsets.
     */
    public static byte[] injectMp4MetadataLossless(byte[] mp4, CaptureGeoMetadata meta) {
        if (mp4 == null || mp4.length < 16 || meta == null || !meta.hasValidGps()) return null;
        List<Mp4Box> top = parseBoxes(mp4, 0, mp4.length);
        Mp4Box moov = null;
        Mp4Box mdat = null;
        for (Mp4Box b : top) {
            if ("moov".equals(b.type) && moov == null) moov = b;
            if ("mdat".equals(b.type) && mdat == null) mdat = b;
        }
        if (moov == null) return null;

        byte[] newMoov = rebuildMoovWithMetadata(mp4, moov, meta);
        if (newMoov == null) return null;

        long delta = (long) newMoov.length - moov.size;
        boolean moovBeforeMdat = mdat != null && moov.offset < mdat.offset;
        if (moovBeforeMdat && delta != 0L) {
            if (!shiftChunkOffsetsInPlace(newMoov, 0, newMoov.length, delta)) {
                return null;
            }
        }

        ByteArrayOutputStream out = new ByteArrayOutputStream((int) Math.max(1024L, mp4.length + delta));
        out.write(mp4, 0, (int) moov.offset);
        writeBytes(out, newMoov);
        int tailOff = (int) (moov.offset + moov.size);
        if (tailOff < mp4.length) {
            out.write(mp4, tailOff, mp4.length - tailOff);
        }
        PhotosHooks.recordHit("universal_meta_mp4_stamped");
        return out.toByteArray();
    }

    /**
     * Streaming file-based lossless MP4/MOV metadata injector for arbitrarily large 4K/60fps HDR
     * videos (reads only the small {@code moov} box into RAM, streams {@code mdat} in 128 KB chunks).
     */
    public static boolean injectMp4MetadataFileLossless(File srcFile, File dstFile, CaptureGeoMetadata meta) {
        if (srcFile == null || dstFile == null || !srcFile.isFile() || meta == null || !meta.hasValidGps()) {
            return false;
        }
        try (RandomAccessFile raf = new RandomAccessFile(srcFile, "r")) {
            long fileLen = raf.length();
            if (fileLen < 16L) return false;

            long moovOff = -1L;
            long moovSize = -1L;
            long mdatOff = -1L;
            long pos = 0L;
            byte[] hdr = new byte[16];
            while (pos + 8L <= fileLen) {
                raf.seek(pos);
                raf.readFully(hdr, 0, 8);
                long size = readU32BE(hdr, 0) & 0xFFFFFFFFL;
                String type = new String(hdr, 4, 4, StandardCharsets.ISO_8859_1);
                if (size == 1L) {
                    if (pos + 16L > fileLen) break;
                    raf.readFully(hdr, 8, 8);
                    size = readU64BE(hdr, 8);
                } else if (size == 0L) {
                    size = fileLen - pos;
                }
                if (size < 8L || pos + size > fileLen) break;
                if ("moov".equals(type) && moovOff < 0L) {
                    moovOff = pos;
                    moovSize = size;
                } else if ("mdat".equals(type) && mdatOff < 0L) {
                    mdatOff = pos;
                }
                pos += size;
            }
            if (moovOff < 0L || moovSize <= 8L || moovSize > MAX_MOOV_BYTES) return false;

            byte[] moovBuf = new byte[(int) moovSize];
            raf.seek(moovOff);
            raf.readFully(moovBuf);
            Mp4Box moovBox = parseBoxes(moovBuf, 0, moovBuf.length).get(0);
            byte[] newMoov = rebuildMoovWithMetadata(moovBuf, moovBox, meta);
            if (newMoov == null) return false;

            long delta = (long) newMoov.length - moovSize;
            boolean moovBeforeMdat = mdatOff >= 0L && moovOff < mdatOff;
            if (moovBeforeMdat && delta != 0L) {
                if (!shiftChunkOffsetsInPlace(newMoov, 0, newMoov.length, delta)) {
                    return false;
                }
            }

            try (FileInputStream fis = new FileInputStream(srcFile);
                 FileOutputStream fos = new FileOutputStream(dstFile)) {
                copyExact(fis, fos, moovOff);
                fos.write(newMoov);
                skipExact(fis, moovSize);
                long remaining = fileLen - (moovOff + moovSize);
                if (remaining > 0L) {
                    copyExact(fis, fos, remaining);
                }
            }
            PhotosHooks.recordHit("universal_meta_mp4_stamped");
            return true;
        } catch (Throwable e) {
            PhotosLogger.warn("Streaming MP4 metadata inject failed", e);
            return false;
        }
    }

    private static byte[] rebuildMoovWithMetadata(byte[] src, Mp4Box moov, CaptureGeoMetadata meta) {
        int payloadStart = (int) (moov.offset + moov.headerSize);
        int payloadEnd = (int) (moov.offset + moov.size);
        List<Mp4Box> children = parseBoxes(src, payloadStart, payloadEnd);

        ByteArrayOutputStream moovBody = new ByteArrayOutputStream((int) moov.size + 1024);
        byte[] existingUdta = null;

        for (Mp4Box child : children) {
            if ("udta".equals(child.type)) {
                existingUdta = Arrays.copyOfRange(src, (int) child.offset, (int) (child.offset + child.size));
            } else if ("meta".equals(child.type)) {
                // Replace top-level moov/meta with fresh QuickTime mdta keys+ilst carrying location+device+date
            } else if ("mvhd".equals(child.type)) {
                byte[] mvhdCopy = Arrays.copyOfRange(src, (int) child.offset, (int) (child.offset + child.size));
                patchMvhdCreationTime(mvhdCopy, meta.captureEpochMs);
                writeBytes(moovBody, mvhdCopy);
            } else {
                moovBody.write(src, (int) child.offset, (int) child.size);
            }
        }

        // Rebuild udta preserving non-conflicting child atoms + injecting ©xyz, ©mak, ©mod, ©day
        writeBytes(moovBody, buildUpdatedUdtaBox(existingUdta, meta));
        // Append QuickTime mdta meta box (keys + ilst)
        writeBytes(moovBody, buildQuickTimeMetaBox(meta));

        return wrapBox("moov", moovBody.toByteArray());
    }

    private static void patchMvhdCreationTime(byte[] mvhd, long epochMs) {
        if (mvhd == null || mvhd.length < 24 || epochMs <= 0L) return;
        long macSec = (epochMs / 1000L) + MAC_EPOCH_OFFSET_SEC;
        int version = mvhd[8] & 0xFF;
        if (version == 0 && mvhd.length >= 20) {
            writeU32BEArr(mvhd, 12, (int) (macSec & 0xFFFFFFFFL));
            writeU32BEArr(mvhd, 16, (int) (macSec & 0xFFFFFFFFL));
        } else if (version == 1 && mvhd.length >= 28) {
            writeU64BEArr(mvhd, 12, macSec);
            writeU64BEArr(mvhd, 20, macSec);
        }
    }

    private static byte[] buildUpdatedUdtaBox(byte[] existingUdta, CaptureGeoMetadata meta) {
        ByteArrayOutputStream body = new ByteArrayOutputStream(512);
        if (existingUdta != null && existingUdta.length > 8) {
            List<Mp4Box> kids = parseBoxes(existingUdta, 8, existingUdta.length);
            for (Mp4Box k : kids) {
                if ("\u00A9xyz".equals(k.type) || "\u00A9mak".equals(k.type)
                        || "\u00A9mod".equals(k.type) || "\u00A9day".equals(k.type)) {
                    continue;
                }
                body.write(existingUdta, (int) k.offset, (int) k.size);
            }
        }
        String iso6709 = formatIso6709(meta.latitude, meta.longitude, meta.hasAltitude, meta.altitudeMeters);
        writeBytes(body, buildQuickTimeIntlStringBox("\u00A9xyz", iso6709));
        if (!meta.cameraMake.isEmpty()) {
            writeBytes(body, buildQuickTimeIntlStringBox("\u00A9mak", meta.cameraMake));
        }
        if (!meta.cameraModel.isEmpty()) {
            writeBytes(body, buildQuickTimeIntlStringBox("\u00A9mod", meta.cameraModel));
        }
        writeBytes(body, buildQuickTimeIntlStringBox("\u00A9day", formatIso8601DateTime(meta.captureEpochMs, meta.tzOffset)));
        return wrapBox("udta", body.toByteArray());
    }

    /** QuickTime international text atom ({@code ©xyz}, {@code ©mak}, {@code ©mod}, {@code ©day}). */
    private static byte[] buildQuickTimeIntlStringBox(String fourCc, String text) {
        byte[] utf8 = text.getBytes(StandardCharsets.UTF_8);
        ByteArrayOutputStream payload = new ByteArrayOutputStream(4 + utf8.length);
        writeU16BE(payload, utf8.length);
        writeU16BE(payload, 0x15C7); // ISO-639-2/T "und" packed language code
        writeBytes(payload, utf8);
        return wrapBox(fourCc, payload.toByteArray());
    }

    /** QuickTime {@code moov/meta} with {@code hdlr(mdta)} + {@code keys} + {@code ilst}. */
    private static byte[] buildQuickTimeMetaBox(CaptureGeoMetadata meta) {
        List<String> keys = new ArrayList<>();
        List<String> vals = new ArrayList<>();
        keys.add("com.apple.quicktime.location.ISO6709");
        vals.add(formatIso6709(meta.latitude, meta.longitude, meta.hasAltitude, meta.altitudeMeters));
        keys.add("com.apple.quicktime.creationdate");
        vals.add(formatIso8601DateTime(meta.captureEpochMs, meta.tzOffset));
        if (!meta.cameraMake.isEmpty()) {
            keys.add("com.apple.quicktime.make");
            vals.add(meta.cameraMake);
        }
        if (!meta.cameraModel.isEmpty()) {
            keys.add("com.apple.quicktime.model");
            vals.add(meta.cameraModel);
        }
        if (!meta.placeName.isEmpty()) {
            keys.add("com.apple.quicktime.location.name");
            vals.add(meta.placeName);
        }

        // hdlr box (FullBox, handler_type = "mdta")
        ByteArrayOutputStream hdlr = new ByteArrayOutputStream(32);
        writeU32BE(hdlr, 0); // version+flags
        writeU32BE(hdlr, 0); // pre_defined
        writeAscii4(hdlr, "mdta");
        writeU32BE(hdlr, 0);
        writeU32BE(hdlr, 0);
        writeU32BE(hdlr, 0);
        hdlr.write(0); // empty name
        byte[] hdlrBox = wrapBox("hdlr", hdlr.toByteArray());

        // keys box
        ByteArrayOutputStream keysBody = new ByteArrayOutputStream(256);
        writeU32BE(keysBody, 0); // version+flags
        writeU32BE(keysBody, keys.size());
        for (String k : keys) {
            byte[] kb = k.getBytes(StandardCharsets.UTF_8);
            writeU32BE(keysBody, 8 + kb.length);
            writeAscii4(keysBody, "mdta");
            writeBytes(keysBody, kb);
        }
        byte[] keysBox = wrapBox("keys", keysBody.toByteArray());

        // ilst box (1-based key index boxes containing "data" atom type=1 UTF-8)
        ByteArrayOutputStream ilstBody = new ByteArrayOutputStream(256);
        for (int i = 0; i < vals.size(); i++) {
            byte[] vb = vals.get(i).getBytes(StandardCharsets.UTF_8);
            ByteArrayOutputStream dataPayload = new ByteArrayOutputStream(8 + vb.length);
            writeU32BE(dataPayload, 1); // UTF-8 indicator
            writeU32BE(dataPayload, 0); // locale
            writeBytes(dataPayload, vb);
            byte[] dataBox = wrapBox("data", dataPayload.toByteArray());

            writeU32BE(ilstBody, 8 + dataBox.length);
            writeU32BE(ilstBody, i + 1); // 1-based index into keys
            writeBytes(ilstBody, dataBox);
        }
        byte[] ilstBox = wrapBox("ilst", ilstBody.toByteArray());

        ByteArrayOutputStream metaBody = new ByteArrayOutputStream(4 + hdlrBox.length + keysBox.length + ilstBox.length);
        writeU32BE(metaBody, 0); // FullBox version=0, flags=0
        writeBytes(metaBody, hdlrBox);
        writeBytes(metaBody, keysBox);
        writeBytes(metaBody, ilstBox);
        return wrapBox("meta", metaBody.toByteArray());
    }

    private static boolean shiftChunkOffsetsInPlace(byte[] buf, int start, int end, long delta) {
        List<Mp4Box> boxes = parseBoxes(buf, start, end);
        for (Mp4Box b : boxes) {
            int pStart = (int) (b.offset + b.headerSize);
            int pEnd = (int) (b.offset + b.size);
            if ("moov".equals(b.type) || "trak".equals(b.type) || "mdia".equals(b.type)
                    || "minf".equals(b.type) || "stbl".equals(b.type)) {
                if (!shiftChunkOffsetsInPlace(buf, pStart, pEnd, delta)) return false;
            } else if ("stco".equals(b.type) && pStart + 8 <= pEnd) {
                int entryCount = readU32BE(buf, pStart + 4);
                int off = pStart + 8;
                for (int i = 0; i < entryCount && off + 4 <= pEnd; i++, off += 4) {
                    long cur = readU32BE(buf, off) & 0xFFFFFFFFL;
                    long next = cur + delta;
                    if (next < 0L || next > 0xFFFFFFFFL) return false;
                    writeU32BEArr(buf, off, (int) next);
                }
            } else if ("co64".equals(b.type) && pStart + 8 <= pEnd) {
                int entryCount = readU32BE(buf, pStart + 4);
                int off = pStart + 8;
                for (int i = 0; i < entryCount && off + 8 <= pEnd; i++, off += 8) {
                    long cur = readU64BE(buf, off);
                    long next = cur + delta;
                    if (next < 0L) return false;
                    writeU64BEArr(buf, off, next);
                }
            }
        }
        return true;
    }

    private static ExtractedMetadata extractMp4Metadata(byte[] mp4) {
        List<Mp4Box> top = parseBoxes(mp4, 0, mp4.length);
        Mp4Box moov = null;
        for (Mp4Box b : top) {
            if ("moov".equals(b.type)) {
                moov = b;
                break;
            }
        }
        if (moov == null) {
            return new ExtractedMetadata(FMT_MP4, false, 0.0, 0.0, "", "", "", "", false, false);
        }
        PhotosTakeoutAndGpsEngine.GpsCoord gps = null;
        String date = "";
        String make = "";
        String model = "";
        String place = "";
        boolean hasAtom = false;

        List<Mp4Box> children = parseBoxes(mp4, (int) (moov.offset + moov.headerSize), (int) (moov.offset + moov.size));
        for (Mp4Box c : children) {
            int pStart = (int) (c.offset + c.headerSize);
            int pEnd = (int) (c.offset + c.size);
            if ("mvhd".equals(c.type) && pStart + 12 <= pEnd && date.isEmpty()) {
                int ver = mp4[pStart] & 0xFF;
                long macSec = ver == 1 && pStart + 12 <= pEnd
                        ? readU64BE(mp4, pStart + 4)
                        : (readU32BE(mp4, pStart + 4) & 0xFFFFFFFFL);
                if (macSec > MAC_EPOCH_OFFSET_SEC + 946684800L) {
                    date = formatUtcIso8601((macSec - MAC_EPOCH_OFFSET_SEC) * 1000L);
                }
            } else if ("udta".equals(c.type)) {
                for (Mp4Box u : parseBoxes(mp4, pStart, pEnd)) {
                    String val = readQuickTimeIntlString(mp4, u);
                    if (val == null || val.isEmpty()) continue;
                    if ("\u00A9xyz".equals(u.type)) {
                        PhotosTakeoutAndGpsEngine.GpsCoord parsed = parseIso6709(val);
                        if (parsed != null) {
                            gps = parsed;
                            hasAtom = true;
                        }
                    } else if ("\u00A9mak".equals(u.type) && make.isEmpty()) {
                        make = val;
                    } else if ("\u00A9mod".equals(u.type) && model.isEmpty()) {
                        model = val;
                    } else if ("\u00A9day".equals(u.type)) {
                        date = val;
                    }
                }
            } else if ("meta".equals(c.type) && pStart + 4 < pEnd) {
                int subStart = pStart + 4; // skip FullBox version+flags
                List<Mp4Box> mKids = parseBoxes(mp4, subStart, pEnd);
                List<String> keys = new ArrayList<>();
                Mp4Box ilst = null;
                for (Mp4Box mk : mKids) {
                    if ("keys".equals(mk.type)) {
                        keys = parseMetaKeys(mp4, (int) (mk.offset + mk.headerSize), (int) (mk.offset + mk.size));
                    } else if ("ilst".equals(mk.type)) {
                        ilst = mk;
                    }
                }
                if (ilst != null && !keys.isEmpty()) {
                    int ip = (int) (ilst.offset + ilst.headerSize);
                    int iEnd = (int) (ilst.offset + ilst.size);
                    while (ip + 8 <= iEnd) {
                        int sz = readU32BE(mp4, ip);
                        int keyIdx = readU32BE(mp4, ip + 4);
                        if (sz < 8 || ip + sz > iEnd) break;
                        if (keyIdx >= 1 && keyIdx <= keys.size()) {
                            String kName = keys.get(keyIdx - 1);
                            String val = extractIlstDataUtf8(mp4, ip + 8, ip + sz);
                            if (val != null && !val.isEmpty()) {
                                if ("com.apple.quicktime.location.ISO6709".equals(kName) && gps == null) {
                                    gps = parseIso6709(val);
                                    if (gps != null) hasAtom = true;
                                } else if ("com.apple.quicktime.make".equals(kName) && make.isEmpty()) {
                                    make = val;
                                } else if ("com.apple.quicktime.model".equals(kName) && model.isEmpty()) {
                                    model = val;
                                } else if ("com.apple.quicktime.creationdate".equals(kName)) {
                                    date = val;
                                } else if ("com.apple.quicktime.location.name".equals(kName)) {
                                    place = val;
                                }
                            }
                        }
                        ip += sz;
                    }
                }
            }
        }
        return new ExtractedMetadata(FMT_MP4, gps != null,
                gps != null ? gps.latitude : 0.0, gps != null ? gps.longitude : 0.0,
                date, make, model, place, hasAtom, false);
    }

    // -------------------------------------------------------------------------
    // 5. GIF89a Lossless Adobe XMP Application Extension + Comment Injection
    // -------------------------------------------------------------------------

    /**
     * Losslessly injects an official Adobe XMP Part 3 GIF89a Application Extension
     * ({@code 0x21 0xFF 0x0B "XMP DataXMP"} + UTF-8 RDF/XML + 258-byte Magic Trailer) into any
     * GIF87a/GIF89a animation without altering a single frame or LZW pixel.
     */
    public static byte[] injectGifMetadataLossless(byte[] gif, CaptureGeoMetadata meta) {
        if (gif == null || gif.length < 14 || meta == null || !meta.hasValidGps()) return null;
        if (!FMT_GIF.equals(detectFormat(gif))) return null;

        int pos = 13; // 6-byte header + 7-byte Logical Screen Descriptor
        int packed = gif[10] & 0xFF;
        if ((packed & 0x80) != 0) {
            int gctSize = 3 * (1 << ((packed & 0x07) + 1));
            pos += gctSize;
        }
        if (pos >= gif.length) return null;

        ByteArrayOutputStream out = new ByteArrayOutputStream(gif.length + 1600);
        // Always emit GIF89a header (required for Application Extensions)
        out.write('G'); out.write('I'); out.write('F');
        out.write('8'); out.write('9'); out.write('a');
        out.write(gif, 6, pos - 6);

        boolean xmpInjected = false;
        byte[] xmpPacket = buildXmpPacketBytes(meta);

        while (pos < gif.length) {
            int b = gif[pos] & 0xFF;
            if (b == 0x3B) {
                if (!xmpInjected) {
                    writeGifXmpExtension(out, xmpPacket);
                    writeGifCommentExtension(out, buildCompactGeoComment(meta));
                    xmpInjected = true;
                }
                out.write(0x3B);
                PhotosHooks.recordHit("universal_meta_gif_stamped");
                return out.toByteArray();
            } else if (b == 0x21) {
                if (pos + 2 >= gif.length) return null;
                int label = gif[pos + 1] & 0xFF;
                int blockStart = pos;
                if (label == 0xFF && pos + 14 <= gif.length && (gif[pos + 2] & 0xFF) == 11
                        && matchesPrefix(gif, pos + 3, GIF_XMP_APP_ID)) {
                    // Skip existing XMP DataXMP block cleanly (raw XMP + magic trailer)
                    pos = skipGifXmpBlock(gif, pos + 14);
                    continue;
                }
                if (label == 0xFE) {
                    int nextPos = skipGifSubBlocks(gif, pos + 2);
                    String comment = readGifSubBlocksAsAscii(gif, pos + 2);
                    if (comment.startsWith("PhotosX0R|GEO|")) {
                        pos = nextPos;
                        continue;
                    }
                    out.write(gif, blockStart, nextPos - blockStart);
                    pos = nextPos;
                    continue;
                }
                int nextPos = skipGifSubBlocks(gif, pos + 2);
                out.write(gif, blockStart, nextPos - blockStart);
                pos = nextPos;
            } else if (b == 0x2C) {
                if (pos + 10 > gif.length) return null;
                int imgStart = pos;
                int imgPacked = gif[pos + 9] & 0xFF;
                pos += 10;
                if ((imgPacked & 0x80) != 0) {
                    pos += 3 * (1 << ((imgPacked & 0x07) + 1));
                }
                if (pos >= gif.length) return null;
                pos++; // LZW minimum code size
                pos = skipGifSubBlocks(gif, pos);
                out.write(gif, imgStart, pos - imgStart);
            } else {
                // Unknown trailing byte: insert XMP & terminate cleanly
                if (!xmpInjected) {
                    writeGifXmpExtension(out, xmpPacket);
                    xmpInjected = true;
                }
                out.write(0x3B);
                PhotosHooks.recordHit("universal_meta_gif_stamped");
                return out.toByteArray();
            }
        }
        if (!xmpInjected) {
            writeGifXmpExtension(out, xmpPacket);
        }
        out.write(0x3B);
        PhotosHooks.recordHit("universal_meta_gif_stamped");
        return out.toByteArray();
    }

    private static void writeGifXmpExtension(ByteArrayOutputStream out, byte[] xmpUtf8) {
        out.write(0x21);
        out.write(0xFF);
        out.write(0x0B);
        writeBytes(out, GIF_XMP_APP_ID);
        writeBytes(out, xmpUtf8);
        writeBytes(out, GIF_XMP_MAGIC_TRAILER);
    }

    private static void writeGifCommentExtension(ByteArrayOutputStream out, String text) {
        if (text == null || text.isEmpty()) return;
        byte[] raw = text.getBytes(StandardCharsets.UTF_8);
        out.write(0x21);
        out.write(0xFE);
        int off = 0;
        while (off < raw.length) {
            int chunk = Math.min(255, raw.length - off);
            out.write(chunk);
            out.write(raw, off, chunk);
            off += chunk;
        }
        out.write(0x00);
    }

    private static ExtractedMetadata extractGifMetadata(byte[] gif) {
        int marker = indexOfBytes(gif, GIF_XMP_APP_ID, 13);
        if (marker > 0) {
            int start = marker + GIF_XMP_APP_ID.length;
            int end = indexOfBytes(gif, "<?xpacket end=".getBytes(StandardCharsets.ISO_8859_1), start);
            if (end > start) {
                int close = indexOfBytes(gif, "?>".getBytes(StandardCharsets.ISO_8859_1), end);
                int sliceEnd = close > end ? close + 2 : Math.min(gif.length, end + 24);
                String xmp = new String(gif, start, sliceEnd - start, StandardCharsets.UTF_8);
                return parseXmpString(FMT_GIF, xmp);
            }
        }
        return new ExtractedMetadata(FMT_GIF, false, 0.0, 0.0, "", "", "", "", false, false);
    }

    // -------------------------------------------------------------------------
    // 6. PNG Lossless eXIf + iTXt XMP Chunk Injector & Extractor
    // -------------------------------------------------------------------------

    public static byte[] injectPngMetadataLossless(byte[] png, CaptureGeoMetadata meta) {
        if (png == null || png.length < 33 || meta == null || !meta.hasValidGps()) return null;
        if (!matchesPrefix(png, 0, PNG_SIG)) return null;

        byte[] tiffExif = buildFullTiffExifBytes(meta, 1);
        byte[] xmpXml = buildXmpPacketBytes(meta);
        byte[] iTxtPrefix = "XML:com.adobe.xmp\0\0\0\0\0".getBytes(StandardCharsets.ISO_8859_1);
        byte[] iTxtPayload = concat(iTxtPrefix, xmpXml);

        ByteArrayOutputStream out = new ByteArrayOutputStream(png.length + tiffExif.length + iTxtPayload.length + 64);
        writeBytes(out, PNG_SIG);

        int pos = 8;
        boolean injected = false;
        while (pos + 12 <= png.length) {
            int chunkLen = readU32BE(png, pos);
            if (chunkLen < 0 || pos + 12L + chunkLen > png.length) return null;
            String type = new String(png, pos + 4, 4, StandardCharsets.ISO_8859_1);
            int total = 12 + chunkLen;

            boolean isOldExif = "eXIf".equals(type);
            boolean isOldXmp = "iTXt".equals(type) && chunkLen >= 18
                    && matchesPrefix(png, pos + 8, "XML:com.adobe.xmp\0".getBytes(StandardCharsets.ISO_8859_1));

            if (!isOldExif && !isOldXmp) {
                if (!injected && ("IDAT".equals(type) || "IEND".equals(type))) {
                    writePngChunk(out, "eXIf", tiffExif);
                    writePngChunk(out, "iTXt", iTxtPayload);
                    injected = true;
                }
                out.write(png, pos, total);
                if ("IHDR".equals(type) && !injected) {
                    writePngChunk(out, "eXIf", tiffExif);
                    writePngChunk(out, "iTXt", iTxtPayload);
                    injected = true;
                }
            }
            pos += total;
            if ("IEND".equals(type)) break;
        }
        PhotosHooks.recordHit("universal_meta_png_stamped");
        return out.toByteArray();
    }

    private static ExtractedMetadata extractPngMetadata(byte[] png) {
        PhotosTakeoutAndGpsEngine.GpsCoord exifGps = null;
        boolean hasExif = false;
        String xmp = null;
        int pos = 8;
        while (pos + 12 <= png.length) {
            int chunkLen = readU32BE(png, pos);
            if (chunkLen < 0 || pos + 12L + chunkLen > png.length) break;
            String type = new String(png, pos + 4, 4, StandardCharsets.ISO_8859_1);
            if ("eXIf".equals(type) && chunkLen >= 16) {
                hasExif = true;
                byte[] wrapJpeg = buildSyntheticJpegFromTiff(Arrays.copyOfRange(png, pos + 8, pos + 8 + chunkLen));
                exifGps = PhotosTakeoutAndGpsEngine.extractGpsCoordinates(wrapJpeg);
            } else if ("iTXt".equals(type) && chunkLen >= 22
                    && matchesPrefix(png, pos + 8, "XML:com.adobe.xmp\0".getBytes(StandardCharsets.ISO_8859_1))) {
                int xmpOff = pos + 8 + 22;
                int xmpLen = chunkLen - 22;
                if (xmpLen > 0) xmp = new String(png, xmpOff, xmpLen, StandardCharsets.UTF_8);
            }
            pos += 12 + chunkLen;
            if ("IEND".equals(type)) break;
        }
        ExtractedMetadata fromXmp = parseXmpString(FMT_PNG, xmp);
        boolean hasGps = exifGps != null || fromXmp.hasGps;
        double lat = exifGps != null ? exifGps.latitude : fromXmp.latitude;
        double lon = exifGps != null ? exifGps.longitude : fromXmp.longitude;
        return new ExtractedMetadata(FMT_PNG, hasGps, lat, lon, fromXmp.captureDate,
                fromXmp.cameraMake, fromXmp.cameraModel, fromXmp.placeLabel, hasExif, xmp != null);
    }

    // -------------------------------------------------------------------------
    // 7. WebP Lossless RIFF VP8X + EXIF + XMP Injector & Extractor
    // -------------------------------------------------------------------------

    public static byte[] injectWebpMetadataLossless(byte[] webp, CaptureGeoMetadata meta) {
        if (webp == null || webp.length < 20 || meta == null || !meta.hasValidGps()) return null;
        if (!FMT_WEBP.equals(detectFormat(webp))) return null;

        byte[] vp8xPayload = null;
        int canvasW = 0;
        int canvasH = 0;
        boolean hasAlpha = false;
        boolean hasIcc = false;
        boolean hasAnim = false;
        List<byte[]> keptChunks = new ArrayList<>();

        int pos = 12;
        while (pos + 8 <= webp.length) {
            String cc = new String(webp, pos, 4, StandardCharsets.ISO_8859_1);
            int sz = readU32LE(webp, pos + 4);
            if (sz < 0 || pos + 8L + sz > webp.length) return null;
            int padded = sz + (sz & 1);
            if ("VP8X".equals(cc) && sz >= 10) {
                vp8xPayload = Arrays.copyOfRange(webp, pos + 8, pos + 8 + sz);
            } else if ("EXIF".equals(cc) || "XMP ".equals(cc)) {
                // replace old EXIF / XMP
            } else {
                if ("ALPH".equals(cc)) hasAlpha = true;
                if ("ICCP".equals(cc)) hasIcc = true;
                if ("ANIM".equals(cc)) hasAnim = true;
                if ("VP8 ".equals(cc) && sz >= 10 && canvasW == 0) {
                    int[] wh = parseVp8Dims(webp, pos + 8, sz);
                    if (wh != null) {
                        canvasW = wh[0];
                        canvasH = wh[1];
                    }
                } else if ("VP8L".equals(cc) && sz >= 5 && canvasW == 0) {
                    int[] wh = parseVp8lDims(webp, pos + 8, sz);
                    if (wh != null) {
                        canvasW = wh[0];
                        canvasH = wh[1];
                        if ((webp[pos + 8 + 4] & 0x10) != 0) hasAlpha = true;
                    }
                }
                keptChunks.add(buildRiffChunk(cc, Arrays.copyOfRange(webp, pos + 8, pos + 8 + sz)));
            }
            pos += 8 + padded;
        }

        if (vp8xPayload == null) {
            if (canvasW <= 0 || canvasH <= 0) return null;
            vp8xPayload = new byte[10];
            int flags = 0x08 | 0x04; // EXIF | XMP
            if (hasIcc) flags |= 0x20;
            if (hasAlpha) flags |= 0x10;
            if (hasAnim) flags |= 0x02;
            vp8xPayload[0] = (byte) flags;
            int wm1 = canvasW - 1;
            int hm1 = canvasH - 1;
            vp8xPayload[4] = (byte) (wm1 & 0xFF);
            vp8xPayload[5] = (byte) ((wm1 >>> 8) & 0xFF);
            vp8xPayload[6] = (byte) ((wm1 >>> 16) & 0xFF);
            vp8xPayload[7] = (byte) (hm1 & 0xFF);
            vp8xPayload[8] = (byte) ((hm1 >>> 8) & 0xFF);
            vp8xPayload[9] = (byte) ((hm1 >>> 16) & 0xFF);
        } else {
            vp8xPayload[0] = (byte) ((vp8xPayload[0] & 0xFF) | 0x08 | 0x04);
        }

        byte[] exifChunk = buildRiffChunk("EXIF", buildFullTiffExifBytes(meta, 1));
        byte[] xmpChunk = buildRiffChunk("XMP ", buildXmpPacketBytes(meta));
        byte[] vp8xChunk = buildRiffChunk("VP8X", vp8xPayload);

        ByteArrayOutputStream body = new ByteArrayOutputStream(webp.length + exifChunk.length + xmpChunk.length + 32);
        writeAscii4(body, "WEBP");
        writeBytes(body, vp8xChunk);
        for (byte[] kc : keptChunks) {
            writeBytes(body, kc);
        }
        writeBytes(body, exifChunk);
        writeBytes(body, xmpChunk);

        byte[] riffBody = body.toByteArray();
        ByteArrayOutputStream out = new ByteArrayOutputStream(8 + riffBody.length);
        writeAscii4(out, "RIFF");
        writeU32LE(out, riffBody.length);
        writeBytes(out, riffBody);
        PhotosHooks.recordHit("universal_meta_webp_stamped");
        return out.toByteArray();
    }

    private static ExtractedMetadata extractWebpMetadata(byte[] webp) {
        PhotosTakeoutAndGpsEngine.GpsCoord exifGps = null;
        boolean hasExif = false;
        String xmp = null;
        int pos = 12;
        while (pos + 8 <= webp.length) {
            String cc = new String(webp, pos, 4, StandardCharsets.ISO_8859_1);
            int sz = readU32LE(webp, pos + 4);
            if (sz < 0 || pos + 8L + sz > webp.length) break;
            if ("EXIF".equals(cc) && sz >= 16) {
                hasExif = true;
                byte[] raw = Arrays.copyOfRange(webp, pos + 8, pos + 8 + sz);
                int tiffOff = (raw.length > 6 && raw[0] == 'E' && raw[1] == 'x' && raw[2] == 'i' && raw[3] == 'f') ? 6 : 0;
                byte[] wrapJpeg = buildSyntheticJpegFromTiff(Arrays.copyOfRange(raw, tiffOff, raw.length));
                exifGps = PhotosTakeoutAndGpsEngine.extractGpsCoordinates(wrapJpeg);
            } else if ("XMP ".equals(cc) && sz > 0) {
                xmp = new String(webp, pos + 8, sz, StandardCharsets.UTF_8);
            }
            pos += 8 + sz + (sz & 1);
        }
        ExtractedMetadata fromXmp = parseXmpString(FMT_WEBP, xmp);
        boolean hasGps = exifGps != null || fromXmp.hasGps;
        double lat = exifGps != null ? exifGps.latitude : fromXmp.latitude;
        double lon = exifGps != null ? exifGps.longitude : fromXmp.longitude;
        return new ExtractedMetadata(FMT_WEBP, hasGps, lat, lon, fromXmp.captureDate,
                fromXmp.cameraMake, fromXmp.cameraModel, fromXmp.placeLabel, hasExif, xmp != null);
    }

    // -------------------------------------------------------------------------
    // 8. Low-Level Parsers & Binary Utilities
    // -------------------------------------------------------------------------

    private static ExtractedMetadata parseXmpString(String fmt, String xmp) {
        if (xmp == null || xmp.isEmpty()) {
            return new ExtractedMetadata(fmt, false, 0.0, 0.0, "", "", "", "", false, false);
        }
        String latS = firstGroup(XMP_GPS_LAT_PATTERN, xmp);
        String lonS = firstGroup(XMP_GPS_LON_PATTERN, xmp);
        Double lat = parseXmpGpsCoord(latS);
        Double lon = parseXmpGpsCoord(lonS);
        boolean hasGps = lat != null && lon != null
                && Math.abs(lat) <= 90.0 && Math.abs(lon) <= 180.0
                && (Math.abs(lat) > 1e-6 || Math.abs(lon) > 1e-6);
        String date = firstGroup(XMP_DATE_PATTERN, xmp);
        String make = firstGroup(XMP_MAKE_PATTERN, xmp);
        String model = firstGroup(XMP_MODEL_PATTERN, xmp);
        String place = firstGroup(XMP_CITY_PATTERN, xmp);
        return new ExtractedMetadata(fmt, hasGps, hasGps ? lat : 0.0, hasGps ? lon : 0.0,
                date, make, model, place, false, true);
    }

    private static String firstGroup(Pattern p, String text) {
        Matcher m = p.matcher(text);
        if (!m.find()) return "";
        String g1 = m.group(1);
        if (g1 != null && !g1.isEmpty()) return unescapeXml(g1);
        String g2 = m.group(2);
        return g2 != null ? unescapeXml(g2.trim()) : "";
    }

    private static byte[] buildSyntheticJpegFromTiff(byte[] tiff) {
        ByteArrayOutputStream bos = new ByteArrayOutputStream(tiff.length + 16);
        bos.write(0xFF);
        bos.write(0xD8);
        writeJpegApp1Exif(bos, tiff);
        bos.write(0xFF);
        bos.write(0xD9);
        return bos.toByteArray();
    }

    private static final class Mp4Box {
        final String type;
        final long offset;
        final long size;
        final int headerSize;

        Mp4Box(String type, long offset, long size, int headerSize) {
            this.type = type;
            this.offset = offset;
            this.size = size;
            this.headerSize = headerSize;
        }
    }

    private static List<Mp4Box> parseBoxes(byte[] d, int start, int end) {
        List<Mp4Box> out = new ArrayList<>();
        int pos = start;
        while (pos + 8 <= end) {
            long size = readU32BE(d, pos) & 0xFFFFFFFFL;
            String type = new String(d, pos + 4, 4, StandardCharsets.ISO_8859_1);
            int hdr = 8;
            if (size == 1L) {
                if (pos + 16 > end) break;
                size = readU64BE(d, pos + 8);
                hdr = 16;
            } else if (size == 0L) {
                size = end - pos;
            }
            if (size < hdr || pos + size > end) break;
            out.add(new Mp4Box(type, pos, size, hdr));
            pos += (int) size;
        }
        return out;
    }

    private static String readQuickTimeIntlString(byte[] d, Mp4Box box) {
        int p = (int) (box.offset + box.headerSize);
        int end = (int) (box.offset + box.size);
        if (p + 4 > end) return null;
        int strLen = ((d[p] & 0xFF) << 8) | (d[p + 1] & 0xFF);
        if (strLen <= 0 || p + 4 + strLen > end) return null;
        return new String(d, p + 4, strLen, StandardCharsets.UTF_8);
    }

    private static List<String> parseMetaKeys(byte[] d, int start, int end) {
        List<String> keys = new ArrayList<>();
        if (start + 8 > end) return keys;
        int count = readU32BE(d, start + 4);
        int p = start + 8;
        for (int i = 0; i < count && p + 8 <= end; i++) {
            int sz = readU32BE(d, p);
            if (sz < 8 || p + sz > end) break;
            keys.add(new String(d, p + 8, sz - 8, StandardCharsets.UTF_8));
            p += sz;
        }
        return keys;
    }

    private static String extractIlstDataUtf8(byte[] d, int start, int end) {
        for (Mp4Box sub : parseBoxes(d, start, end)) {
            if ("data".equals(sub.type)) {
                int p = (int) (sub.offset + sub.headerSize);
                int e = (int) (sub.offset + sub.size);
                if (p + 8 <= e) {
                    return new String(d, p + 8, e - (p + 8), StandardCharsets.UTF_8);
                }
            }
        }
        return null;
    }

    private static int[] parseVp8Dims(byte[] d, int off, int len) {
        if (len < 10) return null;
        if ((d[off + 3] & 0xFF) != 0x9D || (d[off + 4] & 0xFF) != 0x01 || (d[off + 5] & 0xFF) != 0x2A) {
            return null;
        }
        int w = ((d[off + 6] & 0xFF) | ((d[off + 7] & 0xFF) << 8)) & 0x3FFF;
        int h = ((d[off + 8] & 0xFF) | ((d[off + 9] & 0xFF) << 8)) & 0x3FFF;
        return (w > 0 && h > 0) ? new int[]{w, h} : null;
    }

    private static int[] parseVp8lDims(byte[] d, int off, int len) {
        if (len < 5 || (d[off] & 0xFF) != 0x2F) return null;
        int bits = readU32LE(d, off + 1);
        int w = (bits & 0x3FFF) + 1;
        int h = ((bits >>> 14) & 0x3FFF) + 1;
        return (w > 0 && h > 0) ? new int[]{w, h} : null;
    }

    private static int skipGifSubBlocks(byte[] d, int pos) {
        while (pos < d.length) {
            int sz = d[pos++] & 0xFF;
            if (sz == 0) break;
            pos = Math.min(d.length, pos + sz);
        }
        return pos;
    }

    private static int skipGifXmpBlock(byte[] d, int pos) {
        int endMarker = indexOfBytes(d, GIF_XMP_MAGIC_TRAILER, pos);
        if (endMarker >= pos) {
            return endMarker + GIF_XMP_MAGIC_TRAILER.length;
        }
        // Fallback: find 0x00 0x00 or next GIF block introducer
        while (pos + 1 < d.length) {
            if (d[pos] == 0x00 && d[pos + 1] == 0x00) return pos + 2;
            pos++;
        }
        return d.length;
    }

    private static String readGifSubBlocksAsAscii(byte[] d, int pos) {
        ByteArrayOutputStream bos = new ByteArrayOutputStream(64);
        while (pos < d.length) {
            int sz = d[pos++] & 0xFF;
            if (sz == 0 || pos + sz > d.length) break;
            bos.write(d, pos, sz);
            pos += sz;
        }
        return new String(bos.toByteArray(), StandardCharsets.UTF_8);
    }

    private static byte[] buildGifXmpMagicTrailer() {
        // Adobe XMP Spec Part 3 Section 1.1.2: 258 bytes: 0x01, 0xFF, 0xFE, ..., 0x01, 0x00, 0x00
        byte[] t = new byte[258];
        t[0] = 0x01;
        for (int i = 1; i <= 255; i++) {
            t[i] = (byte) (256 - i);
        }
        t[256] = 0x00;
        t[257] = 0x00;
        return t;
    }

    private static String buildCompactGeoComment(CaptureGeoMetadata meta) {
        return "PhotosX0R|GEO|" + formatIso6709(meta.latitude, meta.longitude, meta.hasAltitude, meta.altitudeMeters)
                + "|" + formatIso8601DateTime(meta.captureEpochMs, meta.tzOffset)
                + "|" + meta.placeName;
    }

    private static final class TiffEntry {
        final int tag;
        final int type;
        final int count;
        final byte[] data; // null if inlineInt is used
        final int inlineInt;

        TiffEntry(int tag, int type, int count, byte[] data, int inlineInt) {
            this.tag = tag;
            this.type = type;
            this.count = count;
            this.data = data;
            this.inlineInt = inlineInt;
        }

        static TiffEntry ascii(int tag, String s) {
            byte[] b = ((s != null ? s : "") + "\0").getBytes(StandardCharsets.ISO_8859_1);
            return new TiffEntry(tag, 2, b.length, b, 0);
        }

        static TiffEntry shortVal(int tag, int v) {
            return new TiffEntry(tag, 3, 1, null, v & 0xFFFF);
        }

        static TiffEntry longVal(int tag, int v) {
            return new TiffEntry(tag, 4, 1, null, v);
        }

        static TiffEntry byte1(int tag, int v) {
            return new TiffEntry(tag, 1, 1, new byte[]{(byte) (v & 0xFF)}, 0);
        }

        static TiffEntry bytes4(int tag, byte[] b4) {
            return new TiffEntry(tag, 1, 4, b4, 0);
        }

        static TiffEntry singleRational(int tag, long num, long den) {
            byte[] b = new byte[8];
            writeU32Arr(b, 0, (int) num, true);
            writeU32Arr(b, 4, (int) den, true);
            return new TiffEntry(tag, 5, 1, b, 0);
        }

        static TiffEntry threeRationals(int tag, long n1, long d1, long n2, long d2, long n3, long d3) {
            byte[] b = new byte[24];
            writeU32Arr(b, 0, (int) n1, true);
            writeU32Arr(b, 4, (int) d1, true);
            writeU32Arr(b, 8, (int) n2, true);
            writeU32Arr(b, 12, (int) d2, true);
            writeU32Arr(b, 16, (int) n3, true);
            writeU32Arr(b, 20, (int) d3, true);
            return new TiffEntry(tag, 5, 3, b, 0);
        }

        static TiffEntry dmsRationals(int tag, double absDeg) {
            int deg = (int) Math.floor(absDeg);
            double remMin = (absDeg - deg) * 60.0;
            int min = (int) Math.floor(remMin);
            int secX10000 = (int) Math.round((remMin - min) * 60.0 * 10000.0);
            if (secX10000 >= 600000) {
                secX10000 = 0;
                min++;
            }
            if (min >= 60) {
                min = 0;
                deg++;
            }
            return threeRationals(tag, deg, 1, min, 1, secX10000, 10000);
        }
    }

    private static byte[] serializeIfd(List<TiffEntry> entries, int heapBase, ByteArrayOutputStream heap) {
        return serializeIfdEndian(entries, heapBase, heap, true);
    }

    private static byte[] serializeIfdEndian(List<TiffEntry> entries, int heapBase,
            ByteArrayOutputStream heap, boolean le) {
        List<TiffEntry> sorted = new ArrayList<>(entries);
        Collections.sort(sorted, new Comparator<TiffEntry>() {
            @Override
            public int compare(TiffEntry a, TiffEntry b) {
                return Integer.compare(a.tag, b.tag);
            }
        });
        ByteArrayOutputStream out = new ByteArrayOutputStream(2 + sorted.size() * 12 + 4);
        writeU16(out, sorted.size(), le);
        for (TiffEntry e : sorted) {
            byte[] raw = encodeEntryRaw(e, heapBase, heap, le);
            out.write(raw, 0, 12);
        }
        writeU32(out, 0, le);
        return out.toByteArray();
    }

    private static byte[] encodeEntryRaw(TiffEntry e, int heapBase, ByteArrayOutputStream heap, boolean le) {
        byte[] entry = new byte[12];
        writeU16Arr(entry, 0, e.tag, le);
        writeU16Arr(entry, 2, e.type, le);
        writeU32Arr(entry, 4, e.count, le);
        if (e.data == null) {
            if (e.type == 3) {
                writeU16Arr(entry, 8, e.inlineInt, le);
            } else {
                writeU32Arr(entry, 8, e.inlineInt, le);
            }
        } else if (e.data.length <= 4) {
            System.arraycopy(e.data, 0, entry, 8, e.data.length);
        } else {
            byte[] payload = e.data;
            if (!le && e.type == 5) {
                payload = swapRationalEndian(e.data);
            }
            int off = heapBase + heap.size();
            writeBytes(heap, payload);
            if ((payload.length & 1) != 0) heap.write(0);
            writeU32Arr(entry, 8, off, le);
        }
        return entry;
    }

    private static byte[] swapRationalEndian(byte[] leRationals) {
        byte[] be = new byte[leRationals.length];
        for (int i = 0; i + 3 < leRationals.length; i += 4) {
            be[i] = leRationals[i + 3];
            be[i + 1] = leRationals[i + 2];
            be[i + 2] = leRationals[i + 1];
            be[i + 3] = leRationals[i];
        }
        return be;
    }

    private static void writeJpegApp1Exif(ByteArrayOutputStream out, byte[] tiff) {
        byte[] payload = new byte[6 + tiff.length];
        payload[0] = 'E'; payload[1] = 'x'; payload[2] = 'i'; payload[3] = 'f';
        payload[4] = 0; payload[5] = 0;
        System.arraycopy(tiff, 0, payload, 6, tiff.length);
        writeJpegSegment(out, 0xE1, payload);
    }

    private static void writeJpegSegment(ByteArrayOutputStream out, int marker, byte[] payload) {
        int segLen = payload.length + 2;
        out.write(0xFF);
        out.write(marker);
        out.write((segLen >>> 8) & 0xFF);
        out.write(segLen & 0xFF);
        out.write(payload, 0, payload.length);
    }

    private static void writePngChunk(ByteArrayOutputStream out, String type, byte[] data) {
        byte[] typeBytes = type.getBytes(StandardCharsets.ISO_8859_1);
        writeU32BE(out, data.length);
        out.write(typeBytes, 0, 4);
        out.write(data, 0, data.length);
        CRC32 crc = new CRC32();
        crc.update(typeBytes, 0, 4);
        crc.update(data, 0, data.length);
        writeU32BE(out, (int) crc.getValue());
    }

    private static byte[] buildRiffChunk(String fourCc, byte[] data) {
        int pad = data.length & 1;
        ByteArrayOutputStream bos = new ByteArrayOutputStream(8 + data.length + pad);
        writeAscii4(bos, fourCc);
        writeU32LE(bos, data.length);
        writeBytes(bos, data);
        if (pad != 0) bos.write(0);
        return bos.toByteArray();
    }

    private static byte[] wrapBox(String fourCc, byte[] payload) {
        ByteArrayOutputStream bos = new ByteArrayOutputStream(8 + payload.length);
        writeU32BE(bos, 8 + payload.length);
        writeAscii4(bos, fourCc);
        writeBytes(bos, payload);
        return bos.toByteArray();
    }

    private static void copyExact(FileInputStream fis, FileOutputStream fos, long count) throws IOException {
        byte[] buf = new byte[128 * 1024];
        long rem = count;
        while (rem > 0L) {
            int n = fis.read(buf, 0, (int) Math.min(buf.length, rem));
            if (n <= 0) throw new IOException("Unexpected EOF during MP4 stream copy");
            fos.write(buf, 0, n);
            rem -= n;
        }
    }

    private static void skipExact(FileInputStream fis, long count) throws IOException {
        long rem = count;
        while (rem > 0L) {
            long skipped = fis.skip(rem);
            if (skipped <= 0L) {
                if (fis.read() < 0) throw new IOException("Unexpected EOF during MP4 skip");
                rem--;
            } else {
                rem -= skipped;
            }
        }
    }

    private static String sanitizeTzOffset(String raw) {
        if (raw != null && raw.matches("[+-]\\d{2}:\\d{2}")) return raw;
        return currentLocalTzOffset(System.currentTimeMillis());
    }

    private static String sanitizeAsciiTag(String raw, int maxLen) {
        if (raw == null) return "";
        String trimmed = raw.trim();
        StringBuilder sb = new StringBuilder(Math.min(trimmed.length(), maxLen));
        for (int i = 0; i < trimmed.length() && sb.length() < maxLen; i++) {
            char c = trimmed.charAt(i);
            if (c >= 0x20 && c <= 0x7E) sb.append(c);
        }
        return sb.toString().trim();
    }

    private static String escapeXml(String s) {
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }

    private static String unescapeXml(String s) {
        return s.replace("&quot;", "\"")
                .replace("&apos;", "'")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&amp;", "&");
    }

    private static boolean matchesPrefix(byte[] data, int off, byte[] prefix) {
        if (data == null || prefix == null || off < 0 || off + prefix.length > data.length) return false;
        for (int i = 0; i < prefix.length; i++) {
            if (data[off + i] != prefix[i]) return false;
        }
        return true;
    }

    private static int indexOfBytes(byte[] haystack, byte[] needle, int from) {
        if (haystack == null || needle == null || needle.length == 0 || from < 0) return -1;
        int lim = haystack.length - needle.length;
        for (int i = from; i <= lim; i++) {
            boolean ok = true;
            for (int j = 0; j < needle.length; j++) {
                if (haystack[i + j] != needle[j]) {
                    ok = false;
                    break;
                }
            }
            if (ok) return i;
        }
        return -1;
    }

    private static byte[] concat(byte[] a, byte[] b) {
        byte[] out = new byte[a.length + b.length];
        System.arraycopy(a, 0, out, 0, a.length);
        System.arraycopy(b, 0, out, a.length, b.length);
        return out;
    }

    private static void writeBytes(ByteArrayOutputStream out, byte[] data) {
        out.write(data, 0, data.length);
    }

    private static void writeAscii4(ByteArrayOutputStream out, String s) {
        for (int i = 0; i < 4; i++) {
            out.write(i < s.length() ? (s.charAt(i) & 0xFF) : ' ');
        }
    }

    private static int readU16(byte[] b, int off, boolean le) {
        int b0 = b[off] & 0xFF;
        int b1 = b[off + 1] & 0xFF;
        return le ? (b0 | (b1 << 8)) : ((b0 << 8) | b1);
    }

    private static int readU32(byte[] b, int off, boolean le) {
        return le ? readU32LE(b, off) : readU32BE(b, off);
    }

    private static int readU32LE(byte[] b, int off) {
        return (b[off] & 0xFF)
                | ((b[off + 1] & 0xFF) << 8)
                | ((b[off + 2] & 0xFF) << 16)
                | ((b[off + 3] & 0xFF) << 24);
    }

    private static int readU32BE(byte[] b, int off) {
        return ((b[off] & 0xFF) << 24)
                | ((b[off + 1] & 0xFF) << 16)
                | ((b[off + 2] & 0xFF) << 8)
                | (b[off + 3] & 0xFF);
    }

    private static long readU64BE(byte[] b, int off) {
        return ((readU32BE(b, off) & 0xFFFFFFFFL) << 32) | (readU32BE(b, off + 4) & 0xFFFFFFFFL);
    }

    private static void writeU16(ByteArrayOutputStream out, int v, boolean le) {
        if (le) writeU16LE(out, v);
        else writeU16BE(out, v);
    }

    private static void writeU32(ByteArrayOutputStream out, int v, boolean le) {
        if (le) writeU32LE(out, v);
        else writeU32BE(out, v);
    }

    private static void writeU16LE(ByteArrayOutputStream out, int v) {
        out.write(v & 0xFF);
        out.write((v >>> 8) & 0xFF);
    }

    private static void writeU16BE(ByteArrayOutputStream out, int v) {
        out.write((v >>> 8) & 0xFF);
        out.write(v & 0xFF);
    }

    private static void writeU32LE(ByteArrayOutputStream out, int v) {
        out.write(v & 0xFF);
        out.write((v >>> 8) & 0xFF);
        out.write((v >>> 16) & 0xFF);
        out.write((v >>> 24) & 0xFF);
    }

    private static void writeU32BE(ByteArrayOutputStream out, int v) {
        out.write((v >>> 24) & 0xFF);
        out.write((v >>> 16) & 0xFF);
        out.write((v >>> 8) & 0xFF);
        out.write(v & 0xFF);
    }

    private static void writeU16Arr(byte[] b, int off, int v, boolean le) {
        if (le) {
            b[off] = (byte) (v & 0xFF);
            b[off + 1] = (byte) ((v >>> 8) & 0xFF);
        } else {
            b[off] = (byte) ((v >>> 8) & 0xFF);
            b[off + 1] = (byte) (v & 0xFF);
        }
    }

    private static void writeU32Arr(byte[] b, int off, int v, boolean le) {
        if (le) {
            b[off] = (byte) (v & 0xFF);
            b[off + 1] = (byte) ((v >>> 8) & 0xFF);
            b[off + 2] = (byte) ((v >>> 16) & 0xFF);
            b[off + 3] = (byte) ((v >>> 24) & 0xFF);
        } else {
            writeU32BEArr(b, off, v);
        }
    }

    private static void writeU32BEArr(byte[] b, int off, int v) {
        b[off] = (byte) ((v >>> 24) & 0xFF);
        b[off + 1] = (byte) ((v >>> 16) & 0xFF);
        b[off + 2] = (byte) ((v >>> 8) & 0xFF);
        b[off + 3] = (byte) (v & 0xFF);
    }

    private static void writeU64BEArr(byte[] b, int off, long v) {
        writeU32BEArr(b, off, (int) (v >>> 32));
        writeU32BEArr(b, off + 4, (int) (v & 0xFFFFFFFFL));
    }
}
