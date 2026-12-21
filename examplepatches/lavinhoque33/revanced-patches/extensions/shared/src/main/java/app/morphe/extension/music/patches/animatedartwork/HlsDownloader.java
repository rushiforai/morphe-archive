/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5082
 * https://github.com/MorpheApp/morphe-patches/pull/5858
 *
 * Modified by lavin33, 2026-12-04
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.extension.music.patches.animatedartwork;

import androidx.annotation.Nullable;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.morphe.extension.shared.requests.Requester;

/**
 * Downloads an artwork video into one local MP4 file. An HLS motion artwork is joined into one
 * file (init segment and media segments), as MediaPlayer is unreliable with the fragmented MP4
 * HLS streams of Apple Music.
 */
final class HlsDownloader {

    private static final long MAX_ARTWORK_BYTES = 48L * 1024 * 1024;

    private static final int CONNECT_TIMEOUT_MILLISECONDS = 10_000;
    private static final int READ_TIMEOUT_MILLISECONDS = 20_000;

    /**
     * Taller variants are not preferred, as the player artwork is never that large.
     */
    private static final int MAX_PREFERRED_HEIGHT = 1080;

    private static final String STREAM_INFO_TAG = "#EXT-X-STREAM-INF";
    private static final String SEGMENT_TAG = "#EXTINF";
    private static final String MAP_TAG = "#EXT-X-MAP:";
    private static final String BYTE_RANGE_TAG = "#EXT-X-BYTERANGE:";

    private static final Pattern RESOLUTION_HEIGHT_PATTERN = Pattern.compile("RESOLUTION=\\d+x(\\d+)");
    private static final Pattern CODECS_ATTRIBUTE_PATTERN = attributePattern("CODECS");
    private static final Pattern URI_ATTRIBUTE_PATTERN = attributePattern("URI");
    private static final Pattern BYTE_RANGE_ATTRIBUTE_PATTERN = attributePattern("BYTERANGE");

    private static final class Variant {
        final String url;
        /**
         * Rank of the variant, higher is better: H.264 before other codecs, then the largest.
         */
        final int rank;

        Variant(String url, boolean h264, int height) {
            this.url = url;
            this.rank = (h264 ? MAX_PREFERRED_HEIGHT + 1 : 0) + (height > MAX_PREFERRED_HEIGHT ? 0 : height);
        }
    }

    /**
     * Byte range of a resource, as length[@offset].
     */
    static final class ByteRange {
        final long length;
        final long offset;

        ByteRange(long length, long offset) {
            this.length = length;
            this.offset = offset;
        }

        String toHttpRange() {
            return offset + "-" + (offset + length - 1);
        }
    }

    private HlsDownloader() {
    }

    private static Pattern attributePattern(String name) {
        return Pattern.compile(name + "=(\"[^\"]*\"|[^,]*)");
    }

    /**
     * @return The media playlist urls of a playlist, best first.
     */
    static List<String> getVariantUrls(String playlistUrl) throws IOException {
        if (isDirectVideo(playlistUrl)) return List.of(playlistUrl);
        return parseVariantUrls(playlistUrl, AppleMusicCatalog.getString(playlistUrl));
    }

    static List<String> parseVariantUrls(String playlistUrl, String playlist) throws IOException {
        String[] lines = clearPlaylistLines(playlist);
        if (!playlist.contains(STREAM_INFO_TAG)) return List.of(playlistUrl);

        List<Variant> variants = new ArrayList<>();
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].trim();
            if (!line.startsWith(STREAM_INFO_TAG)) continue;

            Matcher heightMatcher = RESOLUTION_HEIGHT_PATTERN.matcher(line);
            final int height = heightMatcher.find() ? Integer.parseInt(heightMatcher.group(1)) : 0;
            String codecs = getAttribute(line, CODECS_ATTRIBUTE_PATTERN);
            final boolean h264 = codecs != null && codecs.contains("avc1");

            // The url is the next line that is not a tag.
            for (int j = i + 1; j < lines.length; j++) {
                String url = lines[j].trim();
                if (url.startsWith(STREAM_INFO_TAG)) break;
                if (url.isEmpty() || url.startsWith("#")) continue;

                variants.add(new Variant(resolveUrl(playlistUrl, url), h264, height));
                break;
            }
        }
        if (variants.isEmpty()) throw new IOException("No variants in artwork playlist");

        variants.sort(Comparator.comparingInt((Variant variant) -> variant.rank).reversed());
        List<String> urls = new ArrayList<>(variants.size());
        for (Variant variant : variants) {
            urls.add(variant.url);
        }
        return urls;
    }

    /**
     * Downloads all segments of a media playlist into one file.
     */
    static void download(String mediaPlaylistUrl, File file) throws IOException {
        if (isDirectVideo(mediaPlaylistUrl)) {
            downloadVideo(mediaPlaylistUrl, file);
            return;
        }
        String playlist = AppleMusicCatalog.getString(mediaPlaylistUrl);
        writeFile(file, output -> {
            long[] totalBytes = {0};
            parseSegments(mediaPlaylistUrl, playlist,
                    (url, range) -> totalBytes[0] = write(url, range, output, totalBytes[0]));
            if (totalBytes[0] == 0) throw new IOException("Empty artwork playlist");
        });
    }

    private static boolean isDirectVideo(String url) {
        return URI.create(url).getPath().endsWith(".mp4");
    }

    private static String[] clearPlaylistLines(String playlist) throws IOException {
        if (!playlist.startsWith("#EXTM3U")) throw new IOException("Invalid artwork playlist");
        String[] lines = playlist.split("\n");
        for (String rawLine : lines) {
            String line = rawLine.trim();
            if (line.startsWith("#EXT-X-SESSION-KEY:")
                    || line.startsWith("#EXT-X-KEY:") && !line.equals("#EXT-X-KEY:METHOD=NONE")) {
                throw new IOException("Encrypted artwork playlists are not supported");
            }
        }
        return lines;
    }

    /**
     * Downloads a video file that is not part of a playlist.
     */
    static void downloadVideo(String url, File file) throws IOException {
        writeFile(file, output -> {
            HttpURLConnection connection = Requester.openConnection(url);
            try {
                connection.setConnectTimeout(CONNECT_TIMEOUT_MILLISECONDS);
                connection.setReadTimeout(READ_TIMEOUT_MILLISECONDS);
                final int responseCode = connection.getResponseCode();
                if (responseCode / 100 != 2) {
                    throw new IOException("HTTP " + responseCode + ": " + url);
                }
                copy(connection, output, 0, url);
            } finally {
                connection.disconnect();
            }
        });
    }

    private interface OutputWriter {
        void write(OutputStream output) throws IOException;
    }

    /**
     * Writes to a temporary file, and renames it to the file once it is complete.
     */
    private static void writeFile(File file, OutputWriter writer) throws IOException {
        File partFile = new File(file.getPath() + ".part");
        try {
            try (OutputStream output = new FileOutputStream(partFile)) {
                writer.write(output);
            }

            if (!partFile.renameTo(file)) {
                throw new IOException("Could not rename: " + partFile);
            }
        } finally {
            AnimatedArtworkPatch.deleteCachedFile(partFile);
        }
    }

    @FunctionalInterface
    interface SegmentReader {
        void read(String url, @Nullable ByteRange range) throws IOException;
    }

    static void parseSegments(String playlistUrl, String playlist, SegmentReader reader) throws IOException {
        if (!playlist.contains(SEGMENT_TAG)) throw new IOException("Missing artwork segments");
        String previousSegmentUrl = null;
        long previousSegmentEnd = 0;
        ByteRange pendingRange = null;

        for (String rawLine : clearPlaylistLines(playlist)) {
            String line = rawLine.trim();
            if (line.isEmpty()) continue;

            if (line.startsWith(MAP_TAG)) {
                // Initialization segment.
                String uri = getAttribute(line, URI_ATTRIBUTE_PATTERN);
                if (uri == null) throw new IOException("Map without uri: " + line);
                String range = getAttribute(line, BYTE_RANGE_ATTRIBUTE_PATTERN);
                reader.read(resolveUrl(playlistUrl, uri), range == null ? null : parseByteRange(range, 0));
            } else if (line.startsWith(BYTE_RANGE_TAG)) {
                pendingRange = parseByteRange(line.substring(BYTE_RANGE_TAG.length()), -1);
            } else if (!line.startsWith("#")) {
                String segmentUrl = resolveUrl(playlistUrl, line);
                ByteRange range = null;
                if (pendingRange != null) {
                    // Without an offset, the range follows the previous range of the same resource.
                    if (pendingRange.offset < 0 && (!segmentUrl.equals(previousSegmentUrl) || previousSegmentEnd < 0)) {
                        throw new IOException("Implicit artwork byte range has no preceding range");
                    }
                    final long offset = pendingRange.offset >= 0 ? pendingRange.offset : previousSegmentEnd;
                    range = new ByteRange(pendingRange.length, offset);
                    previousSegmentEnd = offset + pendingRange.length;
                    pendingRange = null;
                } else {
                    previousSegmentEnd = -1;
                }
                previousSegmentUrl = segmentUrl;
                reader.read(segmentUrl, range);
            }
        }
    }

    /**
     * @return The total number of bytes written.
     */
    private static long write(String url, @Nullable ByteRange range, OutputStream output, long totalBytes)
            throws IOException {
        HttpURLConnection connection = AppleMusicCatalog.connect(url, range == null ? null : range.toHttpRange());
        try {
            return copy(connection, output, totalBytes, url);
        } finally {
            connection.disconnect();
        }
    }

    /**
     * @return The total number of bytes written.
     */
    private static long copy(HttpURLConnection connection, OutputStream output, long totalBytes, String url)
            throws IOException {
        try (InputStream input = connection.getInputStream()) {
            byte[] buffer = new byte[16384];
            int read;
            while ((read = input.read(buffer)) > 0) {
                totalBytes += read;
                if (totalBytes > MAX_ARTWORK_BYTES) {
                    throw new IOException("Artwork is too large: " + url);
                }
                output.write(buffer, 0, read);
            }
        }
        return totalBytes;
    }

    /**
     * @param defaultOffset Offset if the range has none.
     */
    private static ByteRange parseByteRange(String text, long defaultOffset) {
        String[] parts = text.trim().replace("\"", "").split("@");
        return new ByteRange(Long.parseLong(parts[0]),
                parts.length > 1 ? Long.parseLong(parts[1]) : defaultOffset);
    }

    @Nullable
    private static String getAttribute(String line, Pattern pattern) {
        Matcher matcher = pattern.matcher(line);
        return matcher.find() ? matcher.group(1).replace("\"", "") : null;
    }

    private static String resolveUrl(String baseUrl, String url) {
        return URI.create(baseUrl).resolve(url).toString();
    }
}
