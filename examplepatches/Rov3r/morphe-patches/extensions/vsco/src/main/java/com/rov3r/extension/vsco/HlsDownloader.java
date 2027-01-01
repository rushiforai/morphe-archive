package com.rov3r.extension.vsco;

import android.content.Context;
import android.media.MediaCodec;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.media.MediaMuxer;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Downloads an HLS (.m3u8) video into a single local file.
 *
 * <p>VSCO video posts (VideoMediaModel, not DSCO) only expose an HLS playback URL.
 * The best variant (and a separate audio rendition, if any) is downloaded, then
 * remuxed into a regular MP4 with MediaMuxer. If remuxing fails, the raw video
 * stream is returned instead (.mp4 for fMP4 segments, .ts for MPEG-TS).</p>
 */
final class HlsDownloader {
    private static final Pattern ATTRIBUTE = Pattern.compile("([A-Z0-9-]+)=(\"[^\"]*\"|[^,]*)");

    private static final Pattern CONTENT_RANGE =
        Pattern.compile("bytes ([0-9]+)-([0-9]+)/(\\*|[0-9]+)", Pattern.CASE_INSENSITIVE);

    static final class Result {
        final File file;
        final String extension;
        final String mimeType;

        Result(File file, String extension, String mimeType) {
            this.file = file;
            this.extension = extension;
            this.mimeType = mimeType;
        }
    }

    /** Carries only the request kind and status, never the URL or response body. */
    static final class HttpStatusException extends IOException {
        final int status;
        final boolean playlist;

        HttpStatusException(int status, boolean playlist) {
            super("HLS HTTP " + status);
            this.status = status;
            this.playlist = playlist;
        }
    }

    private static final class PlaylistResponse {
        final String text;
        final String url;

        PlaylistResponse(String text, String url) {
            this.text = text;
            this.url = url;
        }
    }

    private static final class Segment {
        final String url;
        final long offset;
        final long length;

        Segment(String url, long offset, long length) {
            this.url = url;
            this.offset = offset;
            this.length = length;
        }
    }

    private static final class MediaPlaylist {
        Segment init;
        final List<Segment> segments = new ArrayList<>();
    }

    private HlsDownloader() {
    }

    static boolean isHls(String url) {
        if (url == null) {
            return false;
        }
        String lower = url.toLowerCase(Locale.US);
        int query = lower.indexOf('?');
        String path = query < 0 ? lower : lower.substring(0, query);
        return path.endsWith(".m3u8") || path.contains(".m3u8/");
    }

    /** Returns the finished file in the app cache, or null when the stream can't be saved. */
    static Result download(Context context, String url) throws IOException {
        File dir = new File(context.getCacheDir(), "morphe-vsco-hls");
        if (!dir.exists() && !dir.mkdirs()) {
            return null;
        }
        String stamp = String.valueOf(System.nanoTime());

        String audioUrl = null;
        PlaylistResponse response = fetchText(url);
        for (int depth = 0; depth < 3 && response.text.contains("#EXT-X-STREAM-INF"); depth++) {
            String[] chosen = chooseVariant(response.text, response.url);
            if (chosen == null) {
                return null;
            }
            if (chosen[1] != null) {
                audioUrl = chosen[1];
            }
            response = fetchText(chosen[0]);
        }

        MediaPlaylist video = parseMedia(response.text, response.url);
        if (video == null || video.segments.isEmpty()) {
            return null;
        }
        boolean fragmented = video.init != null;
        File videoFile = new File(dir, stamp + (fragmented ? "-v.mp4" : "-v.ts"));
        File audioFile = null;
        boolean audioComplete = false;
        File muxed = new File(dir, stamp + ".mp4");
        Result result = null;
        try {
            writeSegments(video, videoFile);

            if (audioUrl != null) {
                try {
                    PlaylistResponse audioResponse = fetchText(audioUrl);
                    MediaPlaylist audio = parseMedia(audioResponse.text, audioResponse.url);
                    if (audio != null && !audio.segments.isEmpty()) {
                        audioFile = new File(dir, stamp + (audio.init != null ? "-a.mp4" : "-a.ts"));
                        writeSegments(audio, audioFile);
                        audioComplete = true;
                    }
                } catch (IOException | RuntimeException ignored) {
                    // Keep the video even when its separate audio track can't be fetched.
                    // Retain the file reference for cleanup, but don't pass it to remux.
                }
            }

            File[] inputs = audioComplete
                ? new File[] {videoFile, audioFile}
                : new File[] {videoFile};
            if (remux(inputs, muxed)) {
                result = new Result(muxed, ".mp4", "video/mp4");
            } else {
                result = fragmented
                    ? new Result(videoFile, ".mp4", "video/mp4")
                    : new Result(videoFile, ".ts", "video/mp2t");
            }
            return result;
        } finally {
            // Only the returned file belongs to the caller. Remove every other
            // temporary file, including partially written segments on failure.
            if (result == null || result.file != videoFile) {
                videoFile.delete();
            }
            if (audioFile != null) {
                audioFile.delete();
            }
            if (result == null || result.file != muxed) {
                muxed.delete();
            }
        }
    }

    /** {variantUrl, audioRenditionUrl or null} for the highest-bandwidth variant. */
    private static String[] chooseVariant(String master, String baseUrl) {
        String[] lines = master.split("\r?\n");
        String bestUri = null;
        String bestAudioGroup = null;
        long bestBandwidth = -1;
        List<String[]> audioRenditions = new ArrayList<>();
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].trim();
            if (line.startsWith("#EXT-X-MEDIA:")) {
                String attrs = line.substring("#EXT-X-MEDIA:".length());
                if ("AUDIO".equals(attribute(attrs, "TYPE")) && attribute(attrs, "URI") != null) {
                    audioRenditions.add(new String[] {
                        attribute(attrs, "GROUP-ID"),
                        resolve(baseUrl, attribute(attrs, "URI")),
                        attribute(attrs, "DEFAULT")
                    });
                }
            } else if (line.startsWith("#EXT-X-STREAM-INF:")) {
                String attrs = line.substring("#EXT-X-STREAM-INF:".length());
                String uri = null;
                for (int j = i + 1; j < lines.length; j++) {
                    String next = lines[j].trim();
                    if (!next.isEmpty() && !next.startsWith("#")) {
                        uri = next;
                        break;
                    }
                }
                if (uri == null) {
                    continue;
                }
                long bandwidth = parseLong(attribute(attrs, "BANDWIDTH"), 0);
                if (bandwidth > bestBandwidth) {
                    bestBandwidth = bandwidth;
                    bestUri = resolve(baseUrl, uri);
                    bestAudioGroup = attribute(attrs, "AUDIO");
                }
            }
        }
        if (bestUri == null) {
            return null;
        }
        String audio = null;
        if (bestAudioGroup != null) {
            for (String[] rendition : audioRenditions) {
                if (!bestAudioGroup.equals(rendition[0])) {
                    continue;
                }
                if (audio == null || "YES".equals(rendition[2])) {
                    audio = rendition[1];
                }
            }
        }
        return new String[] {bestUri, audio};
    }

    private static MediaPlaylist parseMedia(String text, String baseUrl) {
        MediaPlaylist playlist = new MediaPlaylist();
        long pendingLength = -1;
        long pendingOffset = -1;
        String lastUrl = null;
        long lastEnd = 0;
        for (String raw : text.split("\r?\n")) {
            String line = raw.trim();
            if (line.isEmpty()) {
                continue;
            }
            if (line.startsWith("#EXT-X-KEY:")) {
                String method = attribute(line.substring("#EXT-X-KEY:".length()), "METHOD");
                if (method != null && !"NONE".equals(method)) {
                    return null; // Encrypted streams are not supported.
                }
            } else if (line.startsWith("#EXT-X-MAP:")) {
                String attrs = line.substring("#EXT-X-MAP:".length());
                String uri = attribute(attrs, "URI");
                if (uri != null) {
                    long[] range = byteRange(attribute(attrs, "BYTERANGE"), 0);
                    playlist.init = new Segment(resolve(baseUrl, uri), range[1], range[0]);
                }
            } else if (line.startsWith("#EXT-X-BYTERANGE:")) {
                String[] parts = line.substring("#EXT-X-BYTERANGE:".length()).split("@");
                pendingLength = parseLong(parts[0], -1);
                pendingOffset = parts.length > 1 ? parseLong(parts[1], -1) : -1;
            } else if (!line.startsWith("#")) {
                String url = resolve(baseUrl, line);
                if (pendingLength >= 0) {
                    long offset = pendingOffset >= 0
                        ? pendingOffset
                        : (url.equals(lastUrl) ? lastEnd : 0);
                    playlist.segments.add(new Segment(url, offset, pendingLength));
                    lastEnd = offset + pendingLength;
                } else {
                    playlist.segments.add(new Segment(url, -1, -1));
                    lastEnd = 0;
                }
                lastUrl = url;
                pendingLength = -1;
                pendingOffset = -1;
            }
        }
        return playlist;
    }

    /** {length, offset}; length -1 means the whole resource. */
    private static long[] byteRange(String value, long defaultOffset) {
        if (value == null) {
            return new long[] {-1, -1};
        }
        String[] parts = value.split("@");
        long length = parseLong(parts[0], -1);
        long offset = parts.length > 1 ? parseLong(parts[1], defaultOffset) : defaultOffset;
        return new long[] {length, length < 0 ? -1 : offset};
    }

    private static void writeSegments(MediaPlaylist playlist, File target) throws IOException {
        try (OutputStream output = new BufferedOutputStream(new FileOutputStream(target))) {
            if (playlist.init != null) {
                copy(playlist.init, output);
            }
            for (Segment segment : playlist.segments) {
                copy(segment, output);
            }
        }
    }

    private static void copy(Segment segment, OutputStream output) throws IOException {
        HttpURLConnection connection = open(segment.url);
        try {
            boolean ranged = segment.length >= 0;
            long end = -1;
            if (ranged) {
                if (segment.offset < 0 || segment.length == 0
                    || segment.length - 1 > Long.MAX_VALUE - segment.offset) {
                    throw new IOException("Invalid HLS byte range");
                }
                end = segment.offset + (segment.length - 1);
                connection.setRequestProperty("Range", "bytes=" + segment.offset + "-" + end);
                connection.setRequestProperty("Accept-Encoding", "identity");
            }
            int code = connection.getResponseCode();
            if (code < 200 || code >= 300) {
                throw new HttpStatusException(code, false);
            }
            if (ranged) {
                validateRange(connection, code, segment.offset, end);
            }
            try (InputStream input = new BufferedInputStream(connection.getInputStream())) {
                byte[] buffer = new byte[32768];
                if (ranged) {
                    long remaining = segment.length;
                    while (remaining > 0) {
                        int count = input.read(buffer, 0, (int) Math.min(buffer.length, remaining));
                        if (count == -1) {
                            throw new IOException("Truncated HLS byte range");
                        }
                        output.write(buffer, 0, count);
                        remaining -= count;
                    }
                    if (input.read() != -1) {
                        throw new IOException("Oversized HLS byte range");
                    }
                } else {
                    int count;
                    while ((count = input.read(buffer)) != -1) {
                        output.write(buffer, 0, count);
                    }
                }
            }
        } finally {
            connection.disconnect();
        }
    }

    private static void validateRange(HttpURLConnection connection, int code, long start, long end)
        throws IOException {
        String header = connection.getHeaderField("Content-Range");
        Matcher range = header == null ? null : CONTENT_RANGE.matcher(header.trim());
        if (code != HttpURLConnection.HTTP_PARTIAL || range == null || !range.matches()
            || parseLong(range.group(1), -1) != start || parseLong(range.group(2), -1) != end
            || (!"*".equals(range.group(3)) && parseLong(range.group(3), -1) <= end)) {
            throw new IOException("Unexpected HLS byte range response");
        }
    }

    private static PlaylistResponse fetchText(String url) throws IOException {
        HttpURLConnection connection = open(url);
        try {
            int code = connection.getResponseCode();
            if (code < 200 || code >= 300) {
                throw new HttpStatusException(code, true);
            }
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            try (InputStream input = new BufferedInputStream(connection.getInputStream())) {
                byte[] buffer = new byte[8192];
                int count;
                while ((count = input.read(buffer)) != -1) {
                    bytes.write(buffer, 0, count);
                }
            }
            return new PlaylistResponse(bytes.toString("UTF-8"), connection.getURL().toString());
        } finally {
            connection.disconnect();
        }
    }

    private static HttpURLConnection open(String url) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        connection.setConnectTimeout(20000);
        connection.setReadTimeout(60000);
        connection.setInstanceFollowRedirects(true);
        connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Android) VSCO");
        return connection;
    }

    /** Copies the first video track and the first audio track of the inputs into one MP4. */
    private static boolean remux(File[] inputs, File output) {
        MediaMuxer muxer = null;
        List<MediaExtractor> extractors = new ArrayList<>();
        boolean started = false;
        try {
            muxer = new MediaMuxer(output.getPath(), MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4);
            List<int[]> trackMaps = new ArrayList<>();
            boolean haveVideo = false;
            boolean haveAudio = false;
            for (File input : inputs) {
                MediaExtractor extractor = new MediaExtractor();
                extractor.setDataSource(input.getPath());
                extractors.add(extractor);
                int[] map = new int[extractor.getTrackCount()];
                java.util.Arrays.fill(map, -1);
                for (int track = 0; track < extractor.getTrackCount(); track++) {
                    MediaFormat format = extractor.getTrackFormat(track);
                    String mime = format.getString(MediaFormat.KEY_MIME);
                    if (mime == null) {
                        continue;
                    }
                    boolean isVideo = mime.startsWith("video/");
                    boolean isAudio = mime.startsWith("audio/");
                    if ((isVideo && !haveVideo) || (isAudio && !haveAudio)) {
                        map[track] = muxer.addTrack(format);
                        extractor.selectTrack(track);
                        haveVideo |= isVideo;
                        haveAudio |= isAudio;
                    }
                }
                trackMaps.add(map);
            }
            if (!haveVideo) {
                return false;
            }
            muxer.start();
            started = true;
            ByteBuffer buffer = ByteBuffer.allocate(4 * 1024 * 1024);
            MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
            for (int i = 0; i < extractors.size(); i++) {
                MediaExtractor extractor = extractors.get(i);
                int[] map = trackMaps.get(i);
                while (true) {
                    int track = extractor.getSampleTrackIndex();
                    if (track < 0) {
                        break;
                    }
                    int size = extractor.readSampleData(buffer, 0);
                    if (size < 0) {
                        break;
                    }
                    if (map[track] >= 0) {
                        info.offset = 0;
                        info.size = size;
                        info.presentationTimeUs = extractor.getSampleTime();
                        info.flags = (extractor.getSampleFlags() & MediaExtractor.SAMPLE_FLAG_SYNC) != 0
                            ? MediaCodec.BUFFER_FLAG_KEY_FRAME
                            : 0;
                        muxer.writeSampleData(map[track], buffer, info);
                    }
                    extractor.advance();
                }
            }
            muxer.stop();
            started = false;
            return output.length() > 0;
        } catch (Exception ignored) {
            return false;
        } finally {
            for (MediaExtractor extractor : extractors) {
                try {
                    extractor.release();
                } catch (Exception ignored) {
                    // Already released.
                }
            }
            if (muxer != null) {
                try {
                    if (started) {
                        muxer.stop();
                    }
                } catch (Exception ignored) {
                    // A failed mux is reported through the return value.
                }
                try {
                    muxer.release();
                } catch (Exception ignored) {
                    // Already released.
                }
            }
        }
    }

    private static String attribute(String attributes, String name) {
        Matcher matcher = ATTRIBUTE.matcher(attributes);
        while (matcher.find()) {
            if (matcher.group(1).equals(name)) {
                String value = matcher.group(2);
                if (value.length() >= 2 && value.startsWith("\"") && value.endsWith("\"")) {
                    value = value.substring(1, value.length() - 1);
                }
                return value;
            }
        }
        return null;
    }

    private static String resolve(String base, String reference) {
        try {
            return new URL(new URL(base), reference).toString();
        } catch (IOException | RuntimeException ignored) {
            return reference;
        }
    }

    private static long parseLong(String value, long fallback) {
        if (value == null) {
            return fallback;
        }
        try {
            return Long.parseLong(value.trim());
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }
}
